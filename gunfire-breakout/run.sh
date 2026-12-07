#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"

if [ ! -f build/GunfireBreakout.jar ]; then
    ./build.sh
fi

exec java -jar build/GunfireBreakout.jar
