#!/bin/bash
# BUILD 95 lane runner (2026-11-28): compiles the lane's
# fixture (ProgramBlockersFixture) + the neighbouring
# standing suites that touch the changed seams
# (BlockerLog, WallMechanics, SystemReset, Vc106Pivot,
# VcPresence, Vc159WallForm) against the production
# classes build.sh produced, with the tree's shims first
# on the classpath — the blockerlog runner idiom, cut to
# this lane. Requires a prior build.sh run in this tree.
#
# EXPECTED REDS in-lane (packeted for the freeze, NOT
# applied here): BlockerLogFixture leg 1.1 (the census
# count 23 -> 43) and WallMechanicsFixture leg C2 (the
# +4 canned offset -> +24). Every other leg of every
# suite in this runner must be green.
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=$(cd "$(dirname "$0")/.." && pwd)
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-programblockers
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc ProgramBlockersFixture + neighbours ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/ProgramBlockersFixture.kt $T/fixtures/BlockerLogFixture.kt $T/fixtures/WallMechanicsFixture.kt $T/fixtures/SystemResetFixture.kt $T/fixtures/Vc106PivotFixture.kt $T/fixtures/VcPresenceFixture.kt $T/fixtures/Vc159WallFormFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
echo "=== programblockers-check ==="
timeout 180 $J -cp "$CP" com.nova.agent.ProgramBlockersFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== blockerlog-check (neighbour; leg 1.1 EXPECTED RED — packeted re-pin) ==="
timeout 180 $J -cp "$CP" com.nova.agent.BlockerLogFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== wallmechanics-check (neighbour; leg C2 EXPECTED RED — packeted re-pin) ==="
timeout 180 $J -cp "$CP" com.nova.agent.WallMechanicsFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== systemreset-check (neighbour) ==="
timeout 180 $J -cp "$CP" com.nova.agent.SystemResetFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== vc106-pivot-check (neighbour) ==="
timeout 180 $J -cp "$CP" com.nova.agent.Vc106PivotFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== vcpresence-check (neighbour) ==="
timeout 180 $J -cp "$CP" com.nova.agent.VcPresenceFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== vc159-wallform-check (neighbour) ==="
timeout 180 $J -cp "$CP" com.nova.agent.Vc159WallFormFixture "$(mktemp -d)" "$LANE" || FAIL=1
exit $FAIL
