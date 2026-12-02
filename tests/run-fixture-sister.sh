#!/bin/bash
# LEVEL 5 Lane F runner — Sister panel piece (2026-11-29):
# compiles SisterPanelFixture together with the NovaSister
# production source against the classes build.sh produced
# in THIS tree (the source rides along so the fixture can
# run before a rebuild; after a rebuild the same source is
# what stands in classes-kotlin), tree shims first — the
# standing lane runner idiom. TMPDIR is forced to the
# lane tmpdir by the caller.
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=$(cd "$(dirname "$0")/.." && pwd)
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-sister
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc NovaSister + SisterPanelFixture ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $LANE/project/src/com/nova/agent/NovaSister.kt $T/fixtures/SisterPanelFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
echo "=== sisterpanel-check ==="
timeout 180 $J -cp "$CP" com.nova.agent.SisterPanelFixture "$(mktemp -d)" "$LANE" || FAIL=1

if [ $FAIL -eq 0 ]; then
  echo "SISTER LANE RUNNER: ALL PASS"
else
  echo "SISTER LANE RUNNER: FAILURES"
  exit 1
fi
