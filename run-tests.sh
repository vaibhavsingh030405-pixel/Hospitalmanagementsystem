#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
mkdir -p test-out
javac --release 11 -encoding UTF-8 -d test-out src/*.java tests/*.java
java -Djava.awt.headless=true -cp test-out HospitalServiceTest
