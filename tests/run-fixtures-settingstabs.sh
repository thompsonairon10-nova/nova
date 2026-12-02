#!/bin/bash
# SETTINGS-TABS lane runner (BUILD 94, 2026-11-28): compiles
# the lane's fixture (SettingsTabsFixture, always taken from
# the LANE tree so the same file runs against both trees) +
# the neighbouring standing suites (WallMechanics,
# BlockerLog, SystemReset, Vc106Pivot, Vc88Stream — taken
# from the TARGET tree) against the TARGET tree's production
# classes, with the tree's shims first on the classpath —
# the blockerlog runner idiom.
#
# Usage: run-fixtures-settingstabs.sh [target-tree]
#   target-tree defaults to this lane tree. For the
#   red-on-base run, pass the pristine vc185 tree: the
#   fixture's legs fail there at runtime (its new pure
#   seams are reached by reflection, so it still compiles).
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=$(cd "$(dirname "$0")/.." && pwd)
TARGET=${1:-$LANE}
T=$TARGET/tests
B=$TARGET/build-out/build
OUT=$LANE/tests/out-settingstabs
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing in $TARGET — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims (target: $TARGET) ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc SettingsTabsFixture + neighbours ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$TARGET/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $LANE/tests/fixtures/SettingsTabsFixture.kt $T/fixtures/WallMechanicsFixture.kt $T/fixtures/BlockerLogFixture.kt $T/fixtures/SystemResetFixture.kt $T/fixtures/Vc106PivotFixture.kt $T/fixtures/Vc88StreamFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$TARGET/project/libs/zxing-core-3.5.3.jar"
echo "=== settingstabs-check ==="
timeout 180 $J -cp "$CP" com.nova.agent.SettingsTabsFixture "$(mktemp -d)" "$TARGET" || FAIL=1
if [ "$TARGET" = "$LANE" ]; then
  echo "=== wallmechanics-check (neighbour) ==="
  timeout 180 $J -cp "$CP" com.nova.agent.WallMechanicsFixture "$(mktemp -d)" "$TARGET" || FAIL=1
  echo "=== blockerlog-check (neighbour) ==="
  timeout 180 $J -cp "$CP" com.nova.agent.BlockerLogFixture "$(mktemp -d)" "$TARGET" || FAIL=1
  echo "=== systemreset-check (neighbour) ==="
  timeout 180 $J -cp "$CP" com.nova.agent.SystemResetFixture "$(mktemp -d)" "$TARGET" || FAIL=1
  echo "=== vc106-pivot-check (neighbour) ==="
  timeout 180 $J -cp "$CP" com.nova.agent.Vc106PivotFixture "$(mktemp -d)" "$TARGET" || FAIL=1
  echo "=== vc88-stream-check (neighbour) ==="
  timeout 180 $J -cp "$CP" com.nova.agent.Vc88StreamFixture "$(mktemp -d)" "$TARGET" || FAIL=1
fi
exit $FAIL
