#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")/.."
dest=$(mktemp -d)
trap 'rm -rf "$dest"' EXIT
javac --release 17 -d "$dest" src/main/java/com/dylan59991/starling/citadel/{Atlas,CitadelPlan,Journey}.java tools/CitadelTest.java
java -ea -cp "$dest" CitadelTest
