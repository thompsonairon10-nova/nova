#!/bin/bash
# BUILD 67 SCOPE RUNNER (2026-11-24): the 67 lane's standalone
# host runner for the scope fixtures, in the freeze battery's
# form (fixtures compile against the shipped build's classes —
# build-out/build/classes-kotlin + classes, shims first on the
# classpath, exactly as the freeze runner orders them). It
# runs ONLY the build 67 scope suites: the five new vc159
# suites (wallform / stepwords / optionscard / showme /
# clipdelivery), vc131-header (item 5's re-pin under sign-off
# 6), the reportFor/failure-tell consumers the item 1 form
# change touches (vc92-behaviour with its build-67 re-pins,
# vc106-pivot, appbuild, hands-state, vc128-chat-edit), the
# step/thinking render neighbours of item 2 (steps, vc91
# steps law, vc112 steps, think-bullets), the record-law
# neighbour of the carried item (videowatch), vc88 pending
# cards (the options adjacency), vc108 (the prompt budget —
# the prompt grew by OPTIONS_PROMPT) and the suite-map
# fixture (the vc159 registration). The full battery is the
# parent's freeze run.
#
# Requires a prior build.sh run in this tree (the proof build).
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
T=$(cd "$(dirname "$0")" && pwd)
TREE=$(cd "$T/.." && pwd)
B=$TREE/build-out/build
OUT=$T/out-vc159scope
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
  $T/fixtures/Vc159WallFormFixture.kt $T/fixtures/Vc159StepWordsFixture.kt $T/fixtures/Vc159OptionsCardFixture.kt $T/fixtures/Vc159ShowMeFixture.kt $T/fixtures/Vc159ClipDeliveryFixture.kt $T/fixtures/Vc131HeaderFixture.kt $T/fixtures/Vc92BehaviourFixture.kt $T/fixtures/Vc106PivotFixture.kt $T/fixtures/AppBuildFixture.kt $T/fixtures/HandsStateFixture.kt $T/fixtures/Vc128ChatEditFixture.kt $T/fixtures/StepsFixture.kt $T/fixtures/Vc91StepsLawFixture.kt $T/fixtures/Vc112StepsFixture.kt $T/fixtures/Vc105FadeFixture.kt $T/fixtures/VcLoopFixture.kt $T/fixtures/VcUnderLogoFixture.kt $T/fixtures/ThinkBulletsFixture.kt $T/fixtures/VideoWatchFixture.kt $T/fixtures/Vc88PendingCardsFixture.kt $T/fixtures/Vc108PermanentBudgetFixture.kt $T/fixtures/Vc139SuiteMapFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$TREE/project/libs/zxing-core-3.5.3.jar"

run_suite() {
  echo "=== $1 ==="
  timeout 180 $J -cp "$CP" "$2" "$(mktemp -d)" "$TREE" || FAIL=1
}

run_suite vc159-wallform-check com.nova.agent.Vc159WallFormFixture
run_suite vc159-stepwords-check com.nova.agent.Vc159StepWordsFixture
run_suite vc159-optionscard-check com.nova.agent.Vc159OptionsCardFixture
run_suite vc159-showme-check com.nova.agent.Vc159ShowMeFixture
run_suite vc159-clipdelivery-check com.nova.agent.Vc159ClipDeliveryFixture
run_suite vc92-behaviour-check com.nova.agent.Vc92BehaviourFixture
run_suite vc106-pivot-check com.nova.agent.Vc106PivotFixture
run_suite appbuild-check com.nova.agent.AppBuildFixture
run_suite hands-state-check com.nova.agent.HandsStateFixture
run_suite vc128-chat-edit-check com.nova.agent.Vc128ChatEditFixture
run_suite steps-check com.nova.agent.StepsFixture
run_suite vc91-steps-law-check com.nova.agent.Vc91StepsLawFixture
run_suite vc112-steps-check com.nova.agent.Vc112StepsFixture
run_suite vc105-fade-check com.nova.agent.Vc105FadeFixture
run_suite vc-loop-check com.nova.agent.VcLoopFixture
run_suite vc-underlogo-check com.nova.agent.VcUnderLogoFixture
run_suite think-bullets-check com.nova.agent.ThinkBulletsFixture
run_suite videowatch-check com.nova.agent.VideoWatchFixture
run_suite vc88-pendingcards-check com.nova.agent.Vc88PendingCardsFixture
run_suite vc108-permanent-budget-check com.nova.agent.Vc108PermanentBudgetFixture
run_suite vc139-suite-map-check com.nova.agent.Vc139SuiteMapFixture

# BUILD 67 LANE NOTE (2026-11-24): aligned.apk could not be produced in this
# environment (zipalign died at 333MB of 588MB, EDQUOT on the shared storage
# pool); this leg runs against the byte-complete with-dex.apk (identical
# entries, pre-alignment). The freeze runner keeps aligned.apk.
echo "=== vc131-header-check ==="
timeout 180 $J -cp "$CP" com.nova.agent.Vc131HeaderFixture "$(mktemp -d)" "$TREE" "$B/with-dex.apk" || FAIL=1

if [ "$FAIL" = "0" ]; then echo "VC159 SCOPE FIXTURES: ALL PASS"; else echo "VC159 SCOPE FIXTURES: FAILURES PRESENT"; exit 1; fi
