#!/bin/bash
# LANE C — FULL APK ROAD runner (owner order 2026-11-29):
# compiles the lane's fixture (ApkRoadFixture) + the
# neighbouring standing suites the road touches (Vc124Apk —
# the shipped pipeline's pins, Vc107Linux — the Linux job
# machinery, Vc108ToolLoading — the tool census) against the
# production classes build.sh produced in THIS tree, with
# the tree's shims first on the classpath — the standing
# lane runner idiom. Requires a prior build.sh run in this
# tree. TMPDIR is forced to the lane tmpdir by the caller
# (mktemp must not land on the 512 MB /tmp tmpfs).
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=$(cd "$(dirname "$0")/.." && pwd)
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-apkroad
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc ApkRoadFixture + neighbours ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/ApkRoadFixture.kt $T/fixtures/Vc124ApkFixture.kt $T/fixtures/Vc107LinuxFixture.kt $T/fixtures/Vc108ToolLoadingFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
echo "=== apkroad-check ==="
timeout 180 $J -cp "$CP" com.nova.agent.ApkRoadFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== vc124apk-check (neighbour) ==="
timeout 300 $J -cp "$CP" com.nova.agent.Vc124ApkFixture all "$LANE" || FAIL=1
echo "=== vc107linux-check (neighbour) ==="
timeout 300 $J -cp "$CP" com.nova.agent.Vc107LinuxFixture all "$LANE" || FAIL=1
echo "=== vc108toolloading-check (neighbour) ==="
timeout 300 $J -cp "$CP" com.nova.agent.Vc108ToolLoadingFixture "$(mktemp -d)" "$LANE" || FAIL=1

if [ $FAIL -eq 0 ]; then
  echo "APKROAD LANE RUNNER: ALL PASS"
else
  echo "APKROAD LANE RUNNER: FAILURES"
  exit 1
fi
