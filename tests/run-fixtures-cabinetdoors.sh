#!/bin/bash
# BUILD 94 CABINET lane runner (2026-11-28): compiles the
# lane's fixtures (CabinetDoorsFixture — the new core;
# CabinetDoorsBaseFixture — the base-compilable door legs)
# + the neighbouring standing suites (Cabinet, Rollback-
# Restore, SystemReset) against the production classes
# build.sh produced, with the tree's shims first on the
# classpath — the blockerlog runner idiom, cut to this
# lane. Requires a prior build.sh run in this tree.
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=$(cd "$(dirname "$0")/.." && pwd)
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-cabinetdoors
export TMPDIR=${TMPDIR:-$HOME/workspace/nova-cabinet-doors/tmpdir}
mkdir -p "$TMPDIR"
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc CabinetDoors fixtures + neighbours ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/CabinetDoorsFixture.kt $T/fixtures/CabinetDoorsBaseFixture.kt $T/fixtures/CabinetFixture.kt $T/fixtures/RollbackRestoreFixture.kt $T/fixtures/SystemResetFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
echo "=== cabinetdoors-check ==="
timeout 300 $J -cp "$CP" com.nova.agent.CabinetDoorsFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== cabinetdoors-base-check ==="
timeout 300 $J -cp "$CP" com.nova.agent.CabinetDoorsBaseFixture "$(mktemp -d)" || FAIL=1
echo "=== cabinet-check (neighbour) ==="
timeout 300 $J -cp "$CP" com.nova.agent.CabinetFixture "$(mktemp -d)" || FAIL=1
echo "=== rollbackrestore-check (neighbour) ==="
timeout 300 $J -cp "$CP" com.nova.agent.RollbackRestoreFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== systemreset-check (neighbour) ==="
timeout 300 $J -cp "$CP" com.nova.agent.SystemResetFixture "$(mktemp -d)" "$LANE" || FAIL=1
exit $FAIL
