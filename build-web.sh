#!/bin/sh
set -eu

classes=.web-classes
rm -rf "$classes"
mkdir -p "$classes" web
trap 'rm -rf "$classes"' 0

find src -path 'src/towerdefense/test' -prune -o -name '*.java' -print > "$classes/sources.txt"
javac --release 21 -d "$classes" @"$classes/sources.txt"
jar --create --file web/game.jar --date=2000-01-01T00:00:00Z --main-class towerdefense.Main -C "$classes" towerdefense

rm -rf web/data web/assets
cp -R data assets web/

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
printf 'web: %s bytes\n' "$(size_bytes web)"
