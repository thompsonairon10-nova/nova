#!/bin/bash
# THINKING-ICON LANE RUNNER (2026-11-26): the fixtures whose
# pins this set touches (StepsFeedFixture SF8 re-pin,
# Episode34Fixture D2c re-pin + D2e) plus the neighbourhood
# battery of record for the set (AppearanceIconFixture,
# UiFlatFixture, ThinkingEchoFixture) and StarFixture (the
# retired-star exclusion standing over the same seam).
# Mechanics mirror the freeze runner of record: fixtures
# compile against the tree's own build classes (run
# build.sh first), friend-paths, shims first. TMPDIR is
# pinned to the lane's big-disk tmp by the caller.
set -u
LANE=$HOME/workspace/nova-thinking-icon
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
T=$LANE/tree/tests
B=$LANE/tree/build-out/build
OUT=$T/out-thinkingicon
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0
if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi
echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1
echo "=== kotlinc fixtures (against the lane build's classes) ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/tree/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/StepsFeedFixture.kt $T/fixtures/Episode34Fixture.kt $T/fixtures/AppearanceIconFixture.kt $T/fixtures/UiFlatFixture.kt $T/fixtures/ThinkingEchoFixture.kt $T/fixtures/StarFixture.kt || exit 1
CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/tree/project/libs/zxing-core-3.5.3.jar"
TREE=$LANE/tree
run() { echo "--- $1 ---"; shift; timeout 300 $J -cp "$CP" "$@" || FAIL=1; }
run stepsfeed com.nova.agent.StepsFeedFixture "$(mktemp -d)" "$TREE"
run episode34 com.nova.agent.Episode34Fixture "$(mktemp -d)" "$TREE"
run appearanceicon com.nova.agent.AppearanceIconFixture "$(mktemp -d)" "$TREE"
run uiflat com.nova.agent.UiFlatFixture "$(mktemp -d)" "$TREE"
run thinkingecho com.nova.agent.ThinkingEchoFixture "$(mktemp -d)" "$TREE"
run star com.nova.agent.StarFixture "$(mktemp -d)" "$TREE"
if [ "$FAIL" = "0" ]; then echo "THINKING-ICON LANE BATTERY: ALL PASS"; else echo "THINKING-ICON LANE BATTERY: FAILURES PRESENT"; exit 1; fi
