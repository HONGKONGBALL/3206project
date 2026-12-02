#!/bin/sh
# Run in a clean clone of the simulator base. Supply balance/pack-d4 from the
# commit tagged climb-report-r5 and a fresh results directory.
set -eu
e=$(cd "$1" && pwd)
w=$2
handoff=$(cd "$e/../.." && pwd)
checkpoint=balance/pack-d-v2.7-checkpoint.zip
copy_checkpoint() {
    cp "$handoff/$checkpoint" "$checkpoint"
    shasum -a 256 "$checkpoint"
    shasum -a 256 -c <<'CHECKPOINT'
40ca4e56d3dbf6f4fba74d3d7559803cfcd7b16cf23dd2a6bd2c47a134df5fdf  balance/pack-d-v2.7-checkpoint.zip
CHECKPOINT
}

# Exercise the copy in a fresh destination containing an empty balance directory.
if [ "$w" = --checkpoint-only ]; then
    copy_checkpoint
    exit 0
fi

test "$(git rev-parse HEAD)" = d20acb67a74a46913911dae2270ecb1cb9efa5f6
handoff_commit=$(git -C "$handoff" rev-parse --verify 'refs/tags/climb-report-r5^{commit}')
test "$(git -C "$handoff" rev-parse HEAD)" = "$handoff_commit"
copy_checkpoint
(cd "$e" && shasum -a 256 -c bundle.sha256)
unzip -oq "$e/served-bundle.zip"
shasum -a 256 -c "$e/web-files.sha256" >/dev/null
patch -p1 < "$e/simulator.patch"
shasum -a 256 -c "$e/source-files.sha256" >/dev/null
(cd "$e" && sed 's@  balance/pack-d4/@  @' registration.sha256 | shasum -a 256 -c -)
mkdir -p "$w/classes" "$w/helpers" "$w/forks" "$w/combat" "$w/assertions"
r=balance/pack-d3/release
sh build-web.sh
find src -name '*.java' | LC_ALL=C sort > "$w/sources"
javac --release 21 -d "$w/classes" @"$w/sources"
python3 "$r/bundle.py" "$w/identity" "$w/classes"
for name in served-bundle.zip source-files.sha256 web-files.sha256; do cmp "$e/$name" "$w/identity/$name"; done
javap -cp web/game.jar -c -p towerdefense.climb.run.Difficulty > "$w/difficulty.txt"
cmp "$w/difficulty.txt" "$r/difficulty-bytecode.txt"
node "$e/launcher-check.mjs" > "$w/launcher.tsv"
cp_run="web/game.jar:$w/classes"
for suite in HeadlessSimulation ClimbSimulation ClimbUiChecks ClimbJourney; do
  java -ea -Djava.awt.headless=true -cp "$cp_run" "towerdefense.test.$suite" > "$w/assertions/$suite.log" 2>&1
done
run() { java -Xmx1200m -ea -Djava.awt.headless=true -cp "$cp_run" "$@"; }
run towerdefense.climb.sim.BalanceRun all all 0 199 8 > "$w/main.tsv" 2> "$w/main.log"
gzip -dc balance/pack-d3/main.tsv.gz | cmp - "$w/main.tsv"
run towerdefense.climb.sim.BalanceRun competent knight 200 6199 8 > "$w/supplemental.tsv" 2> "$w/supplemental.log"
gzip -dc balance/pack-d3/supplemental.tsv.gz | cmp - "$w/supplemental.tsv"
time -p java -Xmx1200m -ea -cp "$cp_run" towerdefense.climb.sim.PairedRuns "$w/main.tsv" "$w/supplemental.tsv" "$w/forks/pairs.tsv" 8 "$(cat "$e/suspects.txt")" 2> "$w/pairs.log"
gzip -dc "$e/pairs.tsv.gz" | cmp - "$w/forks/pairs.tsv"
cmp "$e/paired-summary.tsv" "$w/forks/summary.tsv"
python3 "$r/screens.py" "$w/main.tsv" "$w/supplemental.tsv" "$w/screens"
for s in acceptance-screen extended-screen; do cmp "$r/$s.tsv" "$w/screens/$s.tsv"; done
javac --release 21 -cp "$w/classes" -d "$w/helpers" "$r/MillReplay.java" "$r/MasteryEncounters.java"
cp_fixture="$cp_run:$w/helpers"
java -ea -cp "$cp_fixture" towerdefense.climb.sim.MillReplay "$w/mill"
for name in mill-commands mill-headless mill-game-loop mill-replay; do cmp "$w/mill/$name.tsv" "$r/$name.tsv"; done
for driver in ReplayChecks BoundaryEvidence SummitReplay; do run "towerdefense.test.$driver" "$w/combat"; done
run towerdefense.climb.sim.FixedMapChecks "$w/maps"
run towerdefense.climb.sim.WinnerSummit "$w/main.tsv" "$w/winner"
run towerdefense.climb.sim.ChampionDoorCheck "$w/doors"
python3 "$e/verify-ledgers.py" "$w" > "$w/fixture-rerun.tsv"
java -ea -cp "$cp_fixture" towerdefense.climb.sim.MasteryEncounters "$w/roles"
mkdir -p "$w/v29/classes"
git archive 8b39739 src | tar -xf - -C "$w/v29"
find "$w/v29/src" -name '*.java' | LC_ALL=C sort > "$w/v29/sources"
javac --release 21 -d "$w/v29/classes" @"$w/v29/sources"
java -ea -cp "$w/v29/classes:$w/helpers" towerdefense.climb.sim.MasteryEncounters "$w/v29/roles"
for s in role-events role-scores; do
  cmp "$w/roles/$s.tsv" "$r/selected/$s.tsv"
  cmp "$w/v29/roles/$s.tsv" "$r/v2.9/$s.tsv"
done
echo 'Clean reproduction passed.'
python3 "$e/audit-pairs.py" "$w/forks" "$w/screens" "$w/audit"
for s in pair-changes acceptance-screen extended-screen; do cmp "$e/$s.tsv" "$w/audit/$s.tsv"; done
echo 'Corrected screen and receipt audit passed.'
cmp "$e/launcher.tsv" "$w/launcher.tsv"
cmp "$e/fixture-rerun.tsv" "$w/fixture-rerun.tsv"
for suite in HeadlessSimulation ClimbSimulation ClimbUiChecks ClimbJourney; do
  cmp "$e/assertions/$suite.log" "$w/assertions/$suite.log"
done
echo 'Launcher arguments, 29 ledger checks and four assertion transcripts matched.'
git show 621fafb:docs/climb-design.md > "$w/design-v2.9.md"
shasum -a 256 -c <<HASHES
1b56e5f29a645904901d46ef11d22bdb0645dcf0a8cb2dba55c84ae8a31e77c0  $w/design-v2.9.md
4bce7c024063dd05a60f1fa10ef4773699ad86585057866425fe184fec5c15de  docs/climb-design.md
94baf19972675a98221d6588b98610635563b165df10d874643db1823ba6a123  balance/pack-d3/stat-manifests/release-candidate.tsv
4f2062b38d6fda4f629a2eb0fe482675639c84215248c69e0b4b424bd833ab10  web/game.jar
HASHES
