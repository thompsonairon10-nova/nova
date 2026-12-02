#!/bin/bash
# AUTOMATION ENGINE lane runner (restored 2026-11-29): compiles
# the lane's fixture (AutomationEngineFixture) plus its named
# neighbours (VcPresenceFixture — the fire seam edited;
# Vc88CronCasesFixture — the cron finish seam's house;
# AutoReplyFixture — the message road's neighbour;
# SystemResetFixture — the reset key list edited) against the
# production classes build.sh produced in THIS tree, with the
# tree's shims first on the classpath — the standing lane-runner
# idiom (see run-fixtures-blockersay.sh). Requires a prior
# build.sh run in this tree. Each fixture runs against the tree
# root passed as its second argument; pass a pristine tree root
# as BASE_ROOT to re-run the source-pin legs against base
# sources (red-on-base: the new legs fail there — for this lane
# the fixture does not compile against base at all, since the
# engine's classes are new; that compile failure IS the
# red-on-base for new machinery).
# TMPDIR is forced to the lane tmpdir by the caller (mktemp must
# not land on the 512 MB /tmp tmpfs).
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=$(cd "$(dirname "$0")/.." && pwd)
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-automationengine
FIXTURES="AutomationEngineFixture VcPresenceFixture Vc88CronCasesFixture AutoReplyFixture SystemResetFixture"
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc fixtures (against the build's classes) ==="
SRCS=""
for f in $FIXTURES; do SRCS="$SRCS $T/fixtures/$f.kt"; done
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $SRCS || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
echo "=== automationengine-check ==="
timeout 180 $J -cp "$CP" com.nova.agent.AutomationEngineFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== presence-check (neighbour) ==="
timeout 180 $J -cp "$CP" com.nova.agent.VcPresenceFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== vc88croncases-check (neighbour) ==="
timeout 180 $J -cp "$CP" com.nova.agent.Vc88CronCasesFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== autoreply-check (neighbour) ==="
timeout 180 $J -cp "$CP" com.nova.agent.AutoReplyFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== systemreset-check (neighbour) ==="
timeout 180 $J -cp "$CP" com.nova.agent.SystemResetFixture "$(mktemp -d)" "$LANE" || FAIL=1

if [ $FAIL -eq 0 ]; then
  echo "AUTOMATION ENGINE LANE RUNNER: ALL PASS"
else
  echo "AUTOMATION ENGINE LANE RUNNER: FAILURES"
  exit 1
fi
