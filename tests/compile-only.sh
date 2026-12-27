#!/bin/bash
# COMPILE-ONLY BATTERY (repo harness, 2026-12-22)
#
# Repairs over the previous lane-runner form (the machine-path
# re-points to ~/workspace/nova-phonehands/tree):
#  - ROOT is derived from THIS script's location, so the battery
#    runs against the repository it stands in — no hardcoded
#    machine paths.
#  - B (the fixture classpath) is the CURRENT build's outputs at
#    $ROOT/build-out/build (classes-kotlin + classes) — fresh
#    build.sh outputs, not a frozen tree's.
#  - The compile list is GENERATED from the tree: every *.kt in
#    tests/fixtures that exists compiles (complete fixture
#    compilation, 341-of-record at this writing). Nothing is
#    silently excluded; a fixture that fails to compile fails
#    the battery.
#  - Missing sources named by an old curated list are a tree
#    fact, not a harness error — the generated list cannot name
#    an absent file.
#
# Requires: one prior build.sh run (build-out/build populated),
# the toolchain at ~/workspace/nova-apk/toolchain (jdk17 +
# kotlin-compiler + android-35 platform extract).
set -u
TC=$HOME/workspace/nova-apk/toolchain
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$ROOT/tests"
B="$ROOT/build-out/build"
OUT="$T/out"
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
# Clear only THIS battery's subdirs — tests/out also carries the
# verification pipeline's evidence (tests/out/pipeline) and the run
# battery's runtime scratch; a wholesale wipe would destroy them
# mid-round.
rm -rf "$OUT/classes" "$OUT/shims" "$OUT/fixture-argshape.txt"
mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "ROOT=$ROOT"
echo "=== compile shims ==="
# shellcheck disable=SC2046
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find "$T/shims" -name '*.java') || exit 1

echo "=== kotlinc fixtures ($(find "$T/fixtures" -name '*.kt' | wc -l | tr -d ' ') files) against the shipped build's classes ==="
# shellcheck disable=SC2046
$J -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$ROOT/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $(find "$T/fixtures" -name '*.kt') || FAIL=1

if [ "$FAIL" = 0 ]; then
  echo "COMPILE-ONLY: PASS ($(find "$T/fixtures" -name '*.kt' | wc -l | tr -d ' ') fixtures)"
else
  echo "COMPILE-ONLY: FAIL (see errors above)"
fi
exit $FAIL
