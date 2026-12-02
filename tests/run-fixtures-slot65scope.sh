#!/bin/bash
# SLOT 65 SCOPE RUNNER (2026-11-24): the Slot 65 lane's standalone
# host runner, in the freeze battery's form (fixtures compile
# against the shipped build's classes — build-out/build/
# classes-kotlin + classes, shims first on the classpath,
# exactly as the freeze runner orders them). It runs ONLY the
# Slot 65 scope suites: the new slot65-browser-check
# (Slot65BrowserFixture legs L1–L5), the Slot 64 neighbour it
# stands on (ConcurrentFixture — registry, leases, audit
# validator), and the tool-loading neighbour the browser_job
# registration touches (Vc108ToolLoadingFixture — the tool
# census and the tools budget). Registration of the new named
# check into the freeze battery + suite-map is a freeze-time
# delta (derived in the lane's BUILD-REPORT); the full battery
# is the parent's freeze run.
#
# Requires a prior build.sh run in this tree (the proof build).
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
T=$(cd "$(dirname "$0")" && pwd)
TREE=$(cd "$T/.." && pwd)
B=$TREE/build-out/build
OUT=$T/out-slot65scope
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first (the proof build)" >&2
  exit 1
fi

rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc scope fixtures (against the shipped build's classes) ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$TREE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/Slot65BrowserFixture.kt $T/fixtures/ConcurrentFixture.kt $T/fixtures/Vc108ToolLoadingFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$TREE/project/libs/zxing-core-3.5.3.jar"

run_suite() {
  echo "=== $1 ==="
  timeout 180 $J -cp "$CP" "$2" "$(mktemp -d)" "$TREE" || FAIL=1
}

run_suite slot65-browser-check com.nova.agent.Slot65BrowserFixture
run_suite concurrent-check com.nova.agent.ConcurrentFixture
run_suite vc108-tool-loading-check com.nova.agent.Vc108ToolLoadingFixture

if [ "$FAIL" = "0" ]; then echo "SLOT65 SCOPE FIXTURES: ALL PASS"; else echo "SLOT65 SCOPE FIXTURES: FAILURES PRESENT"; exit 1; fi
