#!/bin/bash
# FIREFOX lane runner (2026-11-27): compiles the lane's new
# fixture plus its neighbourhood against the production
# classes build.sh produced, with the tree's shims first on
# the classpath — the slot65scope / read-messages runners'
# ordering. The owner's word: Firefox sits alongside Chrome
# and she uses the one he names, never a silent swap.
#   BrowserPickFixture       (the lane's proof: B1–B8 — the
#                             unnamed-is-Chrome pin, the
#                             Firefox pick, the foreground
#                             gate, the hands-off and
#                             missing-browser lines, the tool
#                             schema, name resolution, and
#                             the no-silent-swap sweep)
#   Slot65BrowserFixture     (the browser job's standing
#                             legs — the drive, leases, the
#                             commitment gate, redaction, OTP)
#   ConcurrentFixture        (registry, leases, audit
#                             validator — the Slot 64 base)
#   Vc108ToolLoadingFixture  (the tool census and budget)
#   Vc139ContractsFixture    (the tool contracts)
#   Vc141DocsSweepFixture    (the docs sweep)
#   Vc92DocsCensusFixture    (the docs census)
#   Vc98NoMuseDocsFixture  (the name-rule scan over docs)
#   CharterFixture           (charter pins over the docs set)
# Requires a prior build.sh run in this tree (fictional key).
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
T=$(cd "$(dirname "$0")" && pwd)
LANE=$(cd "$T/.." && pwd)
B=$LANE/build-out/build
OUT=$T/out-firefox
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first (the proof build)" >&2
  exit 1
fi

rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc firefox fixtures (against the build's classes) ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/BrowserPickFixture.kt \
  $T/fixtures/Slot65BrowserFixture.kt \
  $T/fixtures/ConcurrentFixture.kt \
  $T/fixtures/Vc108ToolLoadingFixture.kt \
  $T/fixtures/Vc139ContractsFixture.kt \
  $T/fixtures/Vc141DocsSweepFixture.kt \
  $T/fixtures/Vc92DocsCensusFixture.kt \
  $T/fixtures/Vc98NoMuseDocsFixture.kt \
  $T/fixtures/CharterFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
for suite in BrowserPickFixture Slot65BrowserFixture ConcurrentFixture Vc108ToolLoadingFixture Vc139ContractsFixture Vc141DocsSweepFixture Vc92DocsCensusFixture Vc98NoMuseDocsFixture; do
  echo "=== $suite ==="
  timeout 300 $J -cp "$CP" com.nova.agent.$suite "$(mktemp -d)" "$LANE" || FAIL=1
done
# CharterFixture takes the tree root as its ONLY argument
# (the freeze runner's form).
echo "=== CharterFixture ==="
timeout 300 $J -cp "$CP" com.nova.agent.CharterFixture "$LANE" || FAIL=1

if [ "$FAIL" = "0" ]; then echo "FIREFOX FIXTURES: ALL PASS"; else echo "FIREFOX FIXTURES: FAILURES PRESENT"; exit 1; fi
