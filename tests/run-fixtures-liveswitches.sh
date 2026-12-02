#!/usr/bin/env bash
# LIVE-SWITCHES LANE BATTERY (2026-11-26, corrected build
# v2). Modelled on the vc171 freeze runner's fixture leg
# (run-fixtures-vc171freeze.sh) and the selfview lane
# runner: ALL fixtures compile in ONE kotlinc run against
# the lane tree's build classes (freeze idiom), then the
# neighbourhood set runs — every fixture touching
# NovaSettings*, NovaSettingsVoice, NovaSettingsLook,
# NovaPhoneHands, NovaSelfDrive, NovaSelfView, manner or
# permissions — plus the lane's new LiveSwitchFixture.
#
# Usage: run-fixtures-liveswitches.sh [tree-root]
#   The tree root defaults to this lane's tree. Point it at
#   the vc171 frozen tree to take the RED-ON-BASE run (its
#   build-out must be present; the fixture compile then
#   binds the base classes and the base sources).
set -u
LANE_ROOT="${1:-$HOME/workspace/nova-live-switches/tree}"
# Fixture + shim SOURCES always come from this lane's tests
# (the new fixture and the re-pinned neighbourhood set);
# the BUILD CLASSES and the run-arg tree come from the
# target — so the red-on-base run compiles this lane's
# fixtures against the vc171 classes and sources.
SRC_TESTS=$HOME/workspace/nova-live-switches/tree/tests
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
ANDROID_JAR=$TC/platform-extract/android-35/android.jar
JSON=$SRC_TESTS/json-20240303.jar
ZXING=$LANE_ROOT/project/libs/zxing-core-3.5.3.jar
B=$LANE_ROOT/build-out/build
FIXTURES=$SRC_TESTS/fixtures
SHIMS=$SRC_TESTS/shims
OUT=$SRC_TESTS/out-liveswitches
SLOT=$HOME/workspace/Nova-v15.5.24.apk
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "== compiling java shims =="
$JAVA_HOME/bin/javac -cp "$ANDROID_JAR" -d "$OUT/shims" $(find "$SHIMS" -name '*.java') || { echo "SHIM COMPILE FAILED"; exit 1; }

COMPILE=(
  "$FIXTURES/LiveSwitchFixture.kt"
  "$FIXTURES/SelfViewFixture.kt"
  "$FIXTURES/PhoneHandsFixture.kt"
  "$FIXTURES/SelfDriveFixture.kt"
  "$FIXTURES/SecureSettingsFixture.kt"
  "$FIXTURES/HandsStateFixture.kt"
  "$FIXTURES/ElevenLabsVoiceFixture.kt"
  "$FIXTURES/AgentPermsFixture.kt"
  "$FIXTURES/HelperBestFixture.kt"
  "$FIXTURES/UiFlatFixture.kt"
  "$FIXTURES/AssistFaceFixture.kt"
  "$FIXTURES/Vc103ToggleFixture.kt"
  "$FIXTURES/Vc80SettingsFixture.kt"
  "$FIXTURES/Vc90SettingsPagesFixture.kt"
  "$FIXTURES/Vc141DocsSweepFixture.kt"
  "$FIXTURES/Vc92DocsCensusFixture.kt"
  "$FIXTURES/ThemeFixture.kt"
  "$FIXTURES/Vc99ThemeCensusFixture.kt"
)
echo "== compiling ${#COMPILE[@]} sources (one kotlinc run, freeze idiom) =="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$ANDROID_JAR:$JSON:$ZXING" \
  -d "$OUT/classes" "${COMPILE[@]}" || { echo "COMPILE FAILED"; exit 1; }

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$JSON:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$ANDROID_JAR:$ZXING"
FAIL=0
run_one() {
  local key=$1; shift
  local log="$OUT/.run-$key.log"
  echo "== $key =="
  if timeout 300 "$@" > "$log" 2>&1; then
    grep -E "SUMMARY" "$log" || true
    echo "PASS $key"
  else
    grep -E "SUMMARY|FAIL " "$log" || tail -5 "$log"
    echo "FAIL $key"
    FAIL=1
  fi
}

run_one liveswitches-check $J -cp "$CP" com.nova.agent.LiveSwitchFixture "$(mktemp -d)" "$LANE_ROOT"
run_one selfview-check $J -cp "$CP" com.nova.agent.SelfViewFixture "$(mktemp -d)" "$LANE_ROOT"
run_one phonehands-check $J -cp "$CP" com.nova.agent.PhoneHandsFixture "$(mktemp -d)" "$LANE_ROOT"
run_one selfdrive-check $J -cp "$CP" com.nova.agent.SelfDriveFixture "$(mktemp -d)" "$LANE_ROOT"
run_one securesettings-check $J -cp "$CP" com.nova.agent.SecureSettingsFixture "$(mktemp -d)" "$LANE_ROOT"
run_one handsstate-check $J -cp "$CP" com.nova.agent.HandsStateFixture "$(mktemp -d)" "$LANE_ROOT"
run_one elevenlabsvoice-check $J -cp "$CP" com.nova.agent.ElevenLabsVoiceFixture "$(mktemp -d)" "$LANE_ROOT"
run_one agentperms-check $J -cp "$CP" com.nova.agent.AgentPermsFixture "$(mktemp -d)" "$LANE_ROOT"
run_one helperbest-check $J -cp "$CP" com.nova.agent.HelperBestFixture "$(mktemp -d)" "$LANE_ROOT"
run_one uiflat-check $J -cp "$CP" com.nova.agent.UiFlatFixture "$(mktemp -d)" "$LANE_ROOT"
run_one assistface-check $J -cp "$CP" com.nova.agent.AssistFaceFixture "$(mktemp -d)" "$LANE_ROOT" "$SLOT"
run_one vc103toggle-check $J -cp "$CP" com.nova.agent.Vc103ToggleFixture "$(mktemp -d)" "$LANE_ROOT"
run_one vc80settings-check $J -cp "$CP" com.nova.agent.Vc80SettingsFixture "$(mktemp -d)" "$LANE_ROOT"
run_one vc90settingspages-check $J -cp "$CP" com.nova.agent.Vc90SettingsPagesFixture "$(mktemp -d)" "$LANE_ROOT"
run_one vc141docssweep-check $J -cp "$CP" com.nova.agent.Vc141DocsSweepFixture "$(mktemp -d)" "$LANE_ROOT"
run_one vc92docscensus-check $J -cp "$CP" com.nova.agent.Vc92DocsCensusFixture "$(mktemp -d)" "$LANE_ROOT"
run_one theme-check $J -cp "$CP" com.nova.agent.ThemeFixture "$(mktemp -d)" "$LANE_ROOT"
run_one vc99themecensus-check $J -cp "$CP" com.nova.agent.Vc99ThemeCensusFixture "$(mktemp -d)" "$LANE_ROOT"

echo
if [ "$FAIL" = 0 ]; then echo "LIVESWITCHES BATTERY: ALL PASS"; else echo "LIVESWITCHES BATTERY: FAILURES ABOVE"; exit 1; fi
