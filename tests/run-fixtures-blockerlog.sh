#!/bin/bash
# BLOCKER LOG lane runner (2026-11-27): compiles the lane's
# fixture (BlockerLogFixture) + the neighbouring standing
# suites (WallMechanics, SystemReset, Vc106Pivot, Vc88Stream)
# against the production classes build.sh produced, with the
# tree's shims first on the classpath — the wallmechanics
# runner idiom, cut to this lane. Requires a prior build.sh
# run in this tree.
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=$(cd "$(dirname "$0")/.." && pwd)
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-blockerlog
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc BlockerLogFixture + neighbours ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/BlockerLogFixture.kt $T/fixtures/WallMechanicsFixture.kt $T/fixtures/SystemResetFixture.kt $T/fixtures/Vc106PivotFixture.kt $T/fixtures/Vc88StreamFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
echo "=== blockerlog-check ==="
timeout 180 $J -cp "$CP" com.nova.agent.BlockerLogFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== wallmechanics-check (neighbour) ==="
timeout 180 $J -cp "$CP" com.nova.agent.WallMechanicsFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== systemreset-check (neighbour) ==="
timeout 180 $J -cp "$CP" com.nova.agent.SystemResetFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== vc106-pivot-check (neighbour) ==="
timeout 180 $J -cp "$CP" com.nova.agent.Vc106PivotFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== vc88-stream-check (neighbour) ==="
timeout 180 $J -cp "$CP" com.nova.agent.Vc88StreamFixture "$(mktemp -d)" "$LANE" || FAIL=1
exit $FAIL
