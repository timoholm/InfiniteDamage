#!/usr/bin/env bash
# Baut InfiniteDamage auf der VM gegen die Paper-API und alle Server-Bibliotheken.
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BUILD_DIR="$ROOT_DIR/build/classes"
DIST_DIR="$ROOT_DIR/dist"

rm -rf "$BUILD_DIR"
mkdir -p "$BUILD_DIR" "$DIST_DIR"

find "$ROOT_DIR/src/main/java" -name '*.java' > "$ROOT_DIR/build/sources.txt"

CP="$(find /opt/minecraft/server/libraries -name '*.jar' | paste -sd:)"
if [[ -f /tmp/annotations-24.1.0.jar ]]; then
  CP="$CP:/tmp/annotations-24.1.0.jar"
fi

javac --release 21 -cp "$CP" -d "$BUILD_DIR" @"$ROOT_DIR/build/sources.txt"
cp -R "$ROOT_DIR/src/main/resources/." "$BUILD_DIR/"
jar --create --file "$DIST_DIR/InfiniteDamage.jar" -C "$BUILD_DIR" .

echo "Gebaut: $DIST_DIR/InfiniteDamage.jar"
