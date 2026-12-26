#!/usr/bin/env bash
# Independent Java 17 check, using a local Gson from Minecraft or Gradle.
set -euo pipefail
cd "$(dirname "$0")/.."
: "${GSON_JAR:?Set GSON_JAR to an existing Gson 2.10 jar}"
classes=$(mktemp -d)
trap 'rm -rf -- "$classes"' EXIT
pkg=com/dylan59991/starling/battlepass/core
javac --release 17 -encoding UTF-8 -cp "$GSON_JAR" -d "$classes" src/{main,test}/java/"$pkg"/*.java
java -ea -cp "$GSON_JAR:$classes:src/main/resources" com.dylan59991.starling.battlepass.core.PassTest
