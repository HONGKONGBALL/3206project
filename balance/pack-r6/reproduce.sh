#!/bin/sh
# Run from the repository root with an empty, absolute scratch directory.
set -eu
w=${1:?supply an empty scratch directory}
test -d "$w" && test -z "$(ls -A "$w")"
case "$w" in /*) ;; *) exit 2 ;; esac
e=$(cd "$(dirname "$0")" && pwd)
commit=719ad271ff04b57295f4fe5cbda7cd3d563e03e3
mkdir "$w/tree" "$w/classes" "$w/helpers" "$w/assertions" "$w/combat"
git archive --output="$w/tree.tar" "$commit" src balance/pack-d3 balance/pack-d4/verify-ledgers.py assets data web build-web.sh
tar -xf "$w/tree.tar" -C "$w/tree"
cd "$w/tree"
sh build-web.sh > "$w/build.log"
find src -name '*.java' | LC_ALL=C sort > "$w/sources"
javac --release 21 -d "$w/classes" @"$w/sources"
python3 balance/pack-d3/release/bundle.py "$w/identity" "$w/classes" >> "$w/build.log"
cp_run="$w/tree/web/game.jar:$w/classes"
run() { java -Xmx1200m -ea -Djava.awt.headless=true -cp "$cp_run" "$@"; }
run towerdefense.climb.sim.BalanceRun all all 0 199 8 > "$w/main.tsv" 2> "$w/main.log"
gzip -dc balance/pack-d3/main.tsv.gz | cmp - "$w/main.tsv"
javac --release 21 -cp "$w/classes" -d "$w/helpers" balance/pack-d3/release/MillReplay.java
java -ea -Djava.awt.headless=true -cp "$cp_run:$w/helpers" towerdefense.climb.sim.MillReplay "$w/mill"
for name in mill-commands mill-replay mill-game-loop mill-headless; do
    cmp "$w/mill/$name.tsv" "balance/pack-d3/release/$name.tsv"
done
for driver in ReplayChecks BoundaryEvidence SummitReplay; do run "towerdefense.test.$driver" "$w/combat"; done
run towerdefense.climb.sim.FixedMapChecks "$w/maps"
run towerdefense.climb.sim.WinnerSummit "$w/main.tsv" "$w/winner" > "$w/winner.log"
run towerdefense.climb.sim.ChampionDoorCheck "$w/doors"
python3 balance/pack-d4/verify-ledgers.py "$w" > "$w/fixture-rerun.tsv"
for suite in HeadlessSimulation ClimbSimulation ClimbUiChecks ClimbJourney; do
    run "towerdefense.test.$suite" > "$w/assertions/$suite.log" 2>&1
done
node "$e/page-check.mjs" > "$w/page-check.log"
python3 "$e/check-values.py" "$w/main.tsv" > "$w/measurements.txt"
javap -cp web/game.jar -c -p towerdefense.climb.run.Difficulty > "$w/difficulty.txt"
cmp "$w/difficulty.txt" balance/pack-d3/release/difficulty-bytecode.txt
for name in served-bundle.zip source-files.sha256 web-files.sha256; do
    cmp "$w/identity/$name" "$e/$name"
done
for name in page-check.log measurements.txt fixture-rerun.tsv; do cmp "$w/$name" "$e/$name"; done
for suite in HeadlessSimulation ClimbSimulation ClimbUiChecks ClimbJourney; do
    cmp "$w/assertions/$suite.log" "$e/assertions/$suite.log"
done
sh "$e/bundle-paths.sh" > "$w/bundle-paths.log"
cmp "$w/bundle-paths.log" "$e/bundle-paths.log"
