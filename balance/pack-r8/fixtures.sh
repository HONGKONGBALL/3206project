#!/bin/sh
set -eu
recipe=$(cd "$(dirname "$0")" && pwd)
w=$1
cd "$w/tree"
o="$w/out"
cp_run="$w/tree/web/game.jar:$w/classes"
run() { java -Xmx1200m -ea -Djava.awt.headless=true -cp "$cp_run" "$@"; }
for suite in HeadlessSimulation ClimbSimulation ClimbUiChecks ClimbJourney; do
    run "towerdefense.test.$suite" > "$o/assertions/$suite.log" 2>&1
done
javac --release 21 -cp "$w/classes" -d "$w/helpers" balance/pack-d3/release/MillReplay.java
java -ea -Djava.awt.headless=true -cp "$cp_run:$w/helpers" towerdefense.climb.sim.MillReplay "$o/mill"
for driver in ReplayChecks BoundaryEvidence SummitReplay; do run "towerdefense.test.$driver" "$o/combat"; done
run towerdefense.climb.sim.FixedMapChecks "$o/maps"
run towerdefense.climb.sim.WinnerSummit "$o/main.tsv" "$o/winner" > "$o/winner.log"
run towerdefense.climb.sim.ChampionDoorCheck "$o/doors"
node balance/pack-r6/page-check.mjs > "$o/page-check.log"
python3 balance/pack-r6/check-values.py "$o/main.tsv" > "$o/measurements.txt"
run towerdefense.climb.sim.BalanceRun all all 0 199 8 > "$w/main-repeat.tsv" 2> "$o/main-repeat.log"
cmp "$o/main.tsv" "$w/main-repeat.tsv"
(cd "$w" && shasum -a 256 out/main.tsv main-repeat.tsv) > "$o/main-repeat.sha256"
javac --release 21 -cp "$w/classes" -d "$w/helpers" "$recipe/RaySettlement.java"
java -ea -Djava.awt.headless=true -cp "$cp_run:$w/helpers" towerdefense.entity.RaySettlement > "$o/ray-settlement.tsv"
python3 balance/pack-d4/verify-ledgers.py "$o" > "$o/fixture-rerun.tsv"
for name in mill-commands mill-replay mill-game-loop mill-headless; do
    cmp "$o/mill/$name.tsv" "balance/pack-d3/release/$name.tsv"
done
sh balance/pack-r6/bundle-paths.sh > "$o/bundle-paths.log"
javac --release 21 -cp "$w/classes" -d "$w/helpers" "$recipe/CommandDrains.java"
java -ea -Djava.awt.headless=true -cp "$cp_run:$w/helpers" towerdefense.climb.sim.CommandDrains > "$o/command-drains.tsv"
javap -cp web/game.jar -c -p towerdefense.climb.run.Difficulty > "$o/difficulty-bytecode.txt"
cmp "$o/difficulty-bytecode.txt" balance/pack-d3/release/difficulty-bytecode.txt
