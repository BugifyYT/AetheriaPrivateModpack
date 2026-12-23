#!/bin/sh
# Offline build (no Loom): compiles against declaration stubs and remaps to intermediary with Yarn mappings.
# Usage: build.sh <project dir> <yarn checkout, branch 1.21.11> <output jar>
set -e
T=$(cd "$(dirname "$0")" && pwd); W=$(mktemp -d)
python3 -I "$T/gen_stubs.py" "$W/stubsrc"
javac --release 21 -nowarn -d "$W/stubs" $(find "$W/stubsrc" -name '*.java')
javac --release 21 -g -parameters -cp "$W/stubs" -d "$W/mod" $(find "$1/src/main/java" -name '*.java')
X="--add-exports java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED --add-exports java.base/jdk.internal.org.objectweb.asm.commons=ALL-UNNAMED --add-exports java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED"
javac $X -d "$W/remap" "$T/Remap.java"
java $X -cp "$W/remap" Remap "$2/mappings" "$W/stubs" "$W/mod" "$1/src/main/resources" "$3"
