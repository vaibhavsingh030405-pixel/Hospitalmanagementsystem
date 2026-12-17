#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
mkdir -p out
javac --release 11 -encoding UTF-8 -d out src/*.java
jar cfe CareDesk.jar Main -C out .
echo "Build complete: CareDesk.jar"
