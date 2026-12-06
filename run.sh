#!/usr/bin/env bash
# Compiles everything and starts SDAMS. Needs a JDK (javac) 17 or newer.
# Run it from the project folder: the data files are read from ./data
set -e
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out sdams.Main
