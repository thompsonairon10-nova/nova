#!/bin/bash
# LEVEL 5 Lane F runner (2026-11-29): compiles the lane's
# fixtures (SwarmGateFixture + BusSyncFixture) against the
# production classes build.sh produced in THIS tree, with
# the tree's shims first on the classpath — the standing
# lane runner idiom. Requires a prior build.sh run in
# this tree. TMPDIR is forced to the lane tmpdir by the
# caller (mktemp must not land on the 512 MB /tmp tmpfs).
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=$(cd "$(dirname "$0")/.." && pwd)
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-swarmbus
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc SwarmGateFixture + BusSyncFixture ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/SwarmGateFixture.kt $T/fixtures/BusSyncFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
echo "=== swarmgate-check ==="
timeout 180 $J -cp "$CP" com.nova.agent.SwarmGateFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== bussync-check ==="
timeout 180 $J -cp "$CP" com.nova.agent.BusSyncFixture "$(mktemp -d)" "$LANE" || FAIL=1

if [ $FAIL -eq 0 ]; then
  echo "SWARMBUS LANE RUNNER: ALL PASS"
else
  echo "SWARMBUS LANE RUNNER: FAILURES"
  exit 1
fi
