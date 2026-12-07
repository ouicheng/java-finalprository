#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"

if ! command -v javac >/dev/null 2>&1; then
    echo "JDK not found. Please install JDK 17 or newer." >&2
    exit 1
fi

rm -rf out
mkdir -p out
find src/main/java -name '*.java' -print > out/sources.txt

javac --release 17 -encoding UTF-8 -d out @out/sources.txt
rm -f out/sources.txt
rm -rf build
mkdir -p build
jar --create --file build/GunfireBreakout.jar --main-class com.gunfire.Main -C out .

echo "Build complete: build/GunfireBreakout.jar"
