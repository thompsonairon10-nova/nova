#!/bin/bash
# VOICES + PICKERS lane runner (build 94, 2026-11-28):
# compiles the lane's new fixture plus the voice/settings
# neighbours against the production classes build.sh
# produced, with the tree's shims first on the classpath —
# the voicestrip runner's exact compile/run form.
#   VoicesPickersFixture    (the lane's proof: the Voices
#                            tab, per-category search, full
#                            capabilities, five-word note,
#                            prices stay)
#   ElevenLabsVoiceFixture  (neighbour — its W15 leg pins
#                            the shelf on the Voice page;
#                            build 94 moves the shelf to the
#                            Voices tab: re-pin RP-94-3)
#   VoiceStripFixture       (neighbour — its shelf leg pins
#                            the shelf in NovaSettingsVoice;
#                            re-pin RP-94-4)
#   Vc80SettingsFixture     (neighbour — categories-order
#                            pin gains "voices": RP-94-1)
#   Vc92LaneHFixture        (neighbour — category count
#                            23 -> 24: RP-94-2)
# Requires a prior build.sh run in this tree (fictional
# key). TMPDIR is pointed at the lane tmpdir: the 512 MB
# /tmp tmpfs fills and kills runs.
# Usage: run-fixtures-voicespickers.sh [tree]  (default: this tree)
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
export TMPDIR=$HOME/workspace/nova-voices-pickers/tmp
mkdir -p "$TMPDIR"
LANE=${1:-$HOME/workspace/nova-voices-pickers/tree}
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-voicespickers
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc voices-pickers fixtures (against the build's classes) ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/VoicesPickersFixture.kt \
  $T/fixtures/ElevenLabsVoiceFixture.kt \
  $T/fixtures/VoiceStripFixture.kt \
  $T/fixtures/Vc80SettingsFixture.kt \
  $T/fixtures/Vc92LaneHFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
for suite in VoicesPickersFixture ElevenLabsVoiceFixture VoiceStripFixture Vc80SettingsFixture Vc92LaneHFixture; do
  echo "=== $suite ==="
  timeout 300 $J -cp "$CP" com.nova.agent.$suite "$(mktemp -d)" "$LANE" || FAIL=1
done
exit $FAIL
