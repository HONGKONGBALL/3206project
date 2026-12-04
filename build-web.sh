#!/bin/sh
set -eu

classes=.web-classes
bundle=.web-bundle
rm -rf "$classes" "$bundle"
mkdir -p "$classes" web
trap 'rm -rf "$classes" "$bundle"' 0

javac --release 21 -sourcepath src -d "$classes" src/towerdefense/Main.java src/towerdefense/audio/MusicDecoder.java
jar --create --file web/game.jar --date=2000-01-01T00:00:00Z --main-class towerdefense.Main -C "$classes" towerdefense

# Everything Java reads (art and maps) in one uncompressed zip. index.html downloads it in a single
# request alongside the Java runtime and hands it to the game in memory.
mkdir -p "$bundle/data/maps"
cp -R data/maps/climb "$bundle/data/maps/"
cp -R assets "$bundle/"
rm -rf "$bundle/assets/music"
rm -f web/files.zip web/preload.txt
jar --create --file web/files.zip --no-manifest --no-compress --date=2000-01-01T00:00:00Z -C "$bundle" .

# The page plays the music itself and browsers cannot read the game's .tda tracks: decode them to WAV.
rm -rf web/data web/assets
mkdir -p web/assets/music
for track in assets/music/*.tda; do
    java -cp "$classes" towerdefense.audio.MusicDecoder "$track" "web/assets/music/$(basename "$track" .tda).wav"
done

# Sum the byte-size column from find's long listing.
size_bytes() {
    find "$1" -type f -ls | (
        total=0
        while read -r inode blocks mode links owner group bytes rest; do
            total=$((total + bytes))
        done
        printf '%s' "$total"
    )
}

printf 'web/game.jar: %s bytes\n' "$(size_bytes web/game.jar)"
printf 'web/files.zip: %s bytes\n' "$(size_bytes web/files.zip)"
printf 'web: %s bytes\n' "$(size_bytes web)"
