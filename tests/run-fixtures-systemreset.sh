#!/bin/bash
# SYSTEM RESET lane runner (2026-11-27, merged-tree form): compiles
# the lane's fixture (SystemResetFixture, incl. the Part 4 merge
# leg for the wallMechanics sentinel) + the rollback neighbour
# against the production classes build.sh produced, with the
# tree's shims first on the classpath — the wallmechanics runner
# idiom, cut to this part. Requires a prior build.sh run in this
# tree.
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=$HOME/workspace/nova-vc179/tree
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-systemreset
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc SystemResetFixture + RollbackRestoreFixture ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/SystemResetFixture.kt $T/fixtures/RollbackRestoreFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
echo "=== systemreset-check ==="
timeout 180 $J -cp "$CP" com.nova.agent.SystemResetFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== rollback-restore-check (neighbour) ==="
timeout 180 $J -cp "$CP" com.nova.agent.RollbackRestoreFixture "$(mktemp -d)" "$LANE" || FAIL=1
exit $FAIL
