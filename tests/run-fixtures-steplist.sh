#!/bin/bash
# STEP LIST lane runner (2026-11-29): compiles the lane's
# fixture (StepListFixture) + the neighbouring standing suites
# (VcUnderLogo — the pill's own law and census; StepsFeed —
# the zone feeders over the same record; VcLoop — the loop
# the funnel serves; Concurrent — the multi-owner reads;
# ThinkingOut — the thinking surfaces) against the production
# classes build.sh produced in THIS tree, with the tree's
# shims first on the classpath — the blockersay lane runner
# idiom, cut to this lane. Requires a prior build.sh run in
# this tree. TMPDIR is forced to the lane tmpdir by the
# caller (mktemp must not land on the 512 MB /tmp tmpfs).
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=$(cd "$(dirname "$0")/.." && pwd)
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-steplist
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc StepListFixture + neighbours ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/StepListFixture.kt $T/fixtures/VcUnderLogoFixture.kt $T/fixtures/StepsFeedFixture.kt $T/fixtures/VcLoopFixture.kt $T/fixtures/ConcurrentFixture.kt $T/fixtures/ThinkingOutFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
echo "=== steplist-check ==="
timeout 300 $J -cp "$CP" com.nova.agent.StepListFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== underlogo-check (neighbour) ==="
timeout 180 $J -cp "$CP" com.nova.agent.VcUnderLogoFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== stepsfeed-check (neighbour) ==="
timeout 300 $J -cp "$CP" com.nova.agent.StepsFeedFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== vcloop-check (neighbour) ==="
timeout 300 $J -cp "$CP" com.nova.agent.VcLoopFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== concurrent-check (neighbour) ==="
timeout 300 $J -cp "$CP" com.nova.agent.ConcurrentFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== thinkingout-check (neighbour) ==="
timeout 180 $J -cp "$CP" com.nova.agent.ThinkingOutFixture "$(mktemp -d)" "$LANE" || FAIL=1

if [ $FAIL -eq 0 ]; then
  echo "STEPLIST LANE RUNNER: ALL PASS"
else
  echo "STEPLIST LANE RUNNER: FAILURES"
  exit 1
fi
