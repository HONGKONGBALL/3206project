#!/bin/sh
# From repository root: sh balance/pack-r8/reproduce.sh "$(mktemp -d)"
set -eu
w=${1:?empty absolute scratch directory}
case "$w" in /*) ;; *) exit 2;; esac
test -d "$w"
test -z "$(ls -A "$w")"
commit=d0e3b135bf09a7c8ff89095206d9770f128d120c
recipe=$(cd "$(dirname "$0")" && pwd)
mkdir -p "$w/tree" "$w/classes" "$w/helpers" "$w/out/forks" "$w/out/assertions" "$w/out/combat"
git archive --output="$w/tree.tar" "$commit" src assets data web build-web.sh docs/climb-design.md balance/pack-d3 balance/pack-d4 balance/pack-r6/check-values.py balance/pack-r6/page-check.mjs balance/pack-r6/bundle-paths.sh
tar -xf "$w/tree.tar" -C "$w/tree"
cd "$w/tree"
o="$w/out"
sh build-web.sh > "$o/build.log"
find src -name '*.java' | LC_ALL=C sort > "$w/sources"
javac --release 21 -d "$w/classes" @"$w/sources"
python3 balance/pack-d3/release/bundle.py "$o/identity" "$w/classes" >> "$o/build.log"
shasum -a 256 docs/climb-design.md > "$o/design.sha256"
(cd "$o/identity" && shasum -a 256 served-bundle.zip > bundle.sha256)
cp_run="$w/tree/web/game.jar:$w/classes"
run() { java -Xmx1200m -ea -Djava.awt.headless=true -cp "$cp_run" "$@"; }
run towerdefense.climb.sim.BalanceRun all all 0 199 8 > "$o/main.tsv" 2> "$o/main.log"
run towerdefense.climb.sim.BalanceRun competent knight 200 6199 8 > "$o/supplemental.tsv" 2> "$o/supplemental.log"
python3 "$recipe/referrals.py" "$o" > "$o/suspects.txt"
/usr/bin/time -p java -Xmx1200m -ea -Djava.awt.headless=true -cp "$cp_run" towerdefense.climb.sim.PairedRuns "$o/main.tsv" "$o/supplemental.tsv" "$o/forks/pairs.tsv" 8 "$(cat "$o/suspects.txt")" 2> "$o/pairs.log"
sh "$recipe/fixtures.sh" "$w"
python3 "$recipe/analyse.py" "$o"
(cd "$o" && shasum -a 256 -c "$recipe/results.sha256")
