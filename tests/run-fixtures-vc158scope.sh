#!/bin/bash
# BUILD 66 SCOPE RUNNER (2026-11-23): the 66 lane's standalone
# host runner for the scope fixtures, in the freeze battery's
# form (fixtures compile against the shipped build's classes —
# build-out/build/classes-kotlin + classes, shims first on the
# classpath, exactly as the freeze runner orders them). It
# runs ONLY the build 66 scope suites: slash-commands-check,
# videowatch-check, selfdrive-check (the judged V1 re-pin),
# vc108 (the BUDGET_CHARS re-derivation), the suite-map
# fixture (the vc158 registration) and vc90-settings-pages
# (item 4's judged stampLine re-pin). The full battery is
# the parent's freeze run.
#
# Requires a prior build.sh run in this tree (the proof build).
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
T=$(cd "$(dirname "$0")" && pwd)
TREE=$(cd "$T/.." && pwd)
B=$TREE/build-out/build
OUT=$T/out-vc158scope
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
  $T/fixtures/SlashCommandsFixture.kt $T/fixtures/VideoWatchFixture.kt $T/fixtures/SelfDriveFixture.kt $T/fixtures/Vc108PermanentBudgetFixture.kt $T/fixtures/Vc139SuiteMapFixture.kt $T/fixtures/Vc90SettingsPagesFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$TREE/project/libs/zxing-core-3.5.3.jar"

run_suite() {
  echo "=== $1 ==="
  timeout 180 $J -cp "$CP" "$2" "$(mktemp -d)" "$TREE" || FAIL=1
}

run_suite slash-commands-check com.nova.agent.SlashCommandsFixture
run_suite videowatch-check com.nova.agent.VideoWatchFixture
run_suite selfdrive-check com.nova.agent.SelfDriveFixture
run_suite vc108-permanent-budget-check com.nova.agent.Vc108PermanentBudgetFixture
run_suite vc139-suite-map-check com.nova.agent.Vc139SuiteMapFixture
run_suite vc90-settings-pages-check com.nova.agent.Vc90SettingsPagesFixture

if [ "$FAIL" = "0" ]; then echo "VC158 SCOPE FIXTURES: ALL PASS"; else echo "VC158 SCOPE FIXTURES: FAILURES PRESENT"; exit 1; fi
