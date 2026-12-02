#!/bin/bash
# ROLLBACK lane runner (preparation, 2026-11-23): compiles ONLY the
# lane's own fixture (RollbackFixture) against the production
# classes build.sh produced, with the tree's shims first on the
# classpath — the scrollfix runner's ordering, cut to this lane's
# one suite. At the freeze rebase the fixture registers into the
# line's full battery in the standing way. Requires a prior
# build.sh run in this tree. Scratch lives under
# tests/out-rollback (never /tmp — the 512 MB tmpfs trap).
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=$HOME/workspace/nova-rollback/tree
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-rollback
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims" "$OUT/tmp"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc RollbackFixture (against the build's classes) ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/RollbackFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
echo "=== rollback-check ==="
timeout 180 $J -cp "$CP" com.nova.agent.RollbackFixture "$OUT/tmp" "$LANE" || FAIL=1
exit $FAIL
