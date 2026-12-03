#!/bin/sh
# Read the relative state paths from the served bytecode.
set -eu
for entry in 'towerdefense.ui.GameContent data/climb-scores.txt' 'towerdefense.audio.MusicPlayer music-state.txt'; do
    class=${entry% *}
    path=${entry#* }
    javap -cp web/game.jar -c -p "$class" | grep -F "// String $path"
done
