#!/bin/sh
set -eu

classes=.web-classes
rm -rf "$classes"
mkdir -p "$classes" web
trap 'rm -rf "$classes"' 0

javac --release 21 -sourcepath src -d "$classes" src/towerdefense/Main.java
jar --create --file web/game.jar --date=2000-01-01T00:00:00Z --main-class towerdefense.Main -C "$classes" towerdefense

rm -rf web/data web/assets
mkdir -p web/data/maps
cp -R data/maps/climb web/data/maps/
cp -R assets web/

# Everything Java reads (art and maps, not the music the page plays itself) in one uncompressed zip.
# index.html downloads it in a single request alongside the Java runtime and hands it to the game
# in memory; the loose copies above stay as the fallback when that download fails.
bundle=.web-bundle
rm -rf "$bundle"
mkdir -p "$bundle/data/maps"
trap 'rm -rf "$classes" "$bundle"' 0
cp -R data/maps/climb "$bundle/data/maps/"
cp -R assets "$bundle/"
rm -rf "$bundle/assets/music"
rm -f web/files.zip web/preload.txt
jar --create --file web/files.zip --no-manifest --no-compress --date=2000-01-01T00:00:00Z -C "$bundle" .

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
