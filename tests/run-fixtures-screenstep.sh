#!/bin/bash
# SCREEN-STEP SETTLE lane runner (build 87, Episode 51):
# compiles the lane's fixture (ScreenStepSettleFixture) plus
# its neighbours (VcUnderLogoFixture, StepsFeedFixture,
# StepsAgentsFeedFixture, HungStepFixture, Vc88StopFixture)
# against the production classes build.sh produced in THIS
# tree, with the tree's shims first on the classpath — the
# selfview runner idiom, widened to the neighbour set.
# Requires a prior build.sh run in this tree.
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=$HOME/workspace/nova-vc179/tree
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-screenstep
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc fixtures (against the build's classes) ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/ScreenStepSettleFixture.kt \
  $T/fixtures/VcUnderLogoFixture.kt \
  $T/fixtures/StepsFeedFixture.kt \
  $T/fixtures/StepsAgentsFeedFixture.kt \
  $T/fixtures/HungStepFixture.kt \
  $T/fixtures/Vc88StopFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
echo "=== screenstep-check ==="
timeout 180 $J -cp "$CP" com.nova.agent.ScreenStepSettleFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== underlogo-check ==="
timeout 180 $J -cp "$CP" com.nova.agent.VcUnderLogoFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== stepsfeed-check ==="
timeout 180 $J -cp "$CP" com.nova.agent.StepsFeedFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== stepsagentsfeed-check ==="
timeout 180 $J -cp "$CP" com.nova.agent.StepsAgentsFeedFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== hungstep-check ==="
timeout 180 $J -cp "$CP" com.nova.agent.HungStepFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== vc88stop-check ==="
timeout 180 $J -cp "$CP" com.nova.agent.Vc88StopFixture "$(mktemp -d)" "$LANE" || FAIL=1
exit $FAIL
