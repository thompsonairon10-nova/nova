#!/bin/bash
# VOICE-STRIP lane runner (build 93, 2026-11-27): compiles
# the lane's new fixture plus the re-pinned native-libs
# fixture and the chat neighbours against the production
# classes build.sh produced, with the tree's shims first
# on the classpath — the thirdear / micfix runner's exact
# compile/run form, minus the sherpa-onnx jar (cut with
# the built-in ear; it no longer stands in project/libs).
#   VoiceStripFixture       (the lane's proof: the new
#                            shape — absent call/wake/ear/
#                            platform files, no platform
#                            TTS, Whisper-or-none ear,
#                            ElevenLabs via her Linux,
#                            manifest, Settings Voice, libs)
#   Vc96NativeLibsFixture   (the shipped-lib set, re-pinned
#                            5 → 3 by this lane; run against
#                            the proof build's APK, its
#                            third argument)
#   ChatSeamsFixture        (neighbour — collateral proof)
#   MessageDeleteFixture    (neighbour — collateral proof)
#   MessageActionsFixture   (neighbour — collateral proof)
# Requires a prior build.sh run in this tree (fictional key).
# TMPDIR is pointed at the lane tmpdir: the 512 MB /tmp
# tmpfs fills and kills runs.
# Usage: run-fixtures-voicestrip.sh [tree]   (default: this tree)
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
export TMPDIR=$HOME/workspace/nova-voice-strip/tmpdir
mkdir -p "$TMPDIR"
LANE=${1:-$HOME/workspace/nova-voice-strip/tree}
T=$LANE/tests
B=$LANE/build-out/build
APK=$LANE/build/Nova-parity-dev.apk
OUT=$T/out-voicestrip
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc voice-strip fixtures (against the build's classes) ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/VoiceStripFixture.kt \
  $T/fixtures/Vc96NativeLibsFixture.kt \
  $T/fixtures/ChatSeamsFixture.kt \
  $T/fixtures/MessageDeleteFixture.kt \
  $T/fixtures/MessageActionsFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
for suite in VoiceStripFixture ChatSeamsFixture MessageDeleteFixture MessageActionsFixture; do
  echo "=== $suite ==="
  timeout 300 $J -cp "$CP" com.nova.agent.$suite "$(mktemp -d)" "$LANE" || FAIL=1
done
echo "=== Vc96NativeLibsFixture ==="
timeout 300 $J -cp "$CP" com.nova.agent.Vc96NativeLibsFixture "$(mktemp -d)" "$LANE" "$APK" || FAIL=1
exit $FAIL
