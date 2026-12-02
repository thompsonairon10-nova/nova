#!/bin/bash
# MIC FIX lane runner (2026-11-27): compiles the lane's
# extended fixture plus the mic/hearing neighbourhood
# against the production classes build.sh produced, with
# the tree's shims first on the classpath — the voicefree
# runner's ordering.
#   WhisperHearFixture      (the lane's proof: the B
#                            bridge-poll legs — the term
#                            witnesses, the 120 s hear
#                            bound, the ear-service record
#                            — over the standing C/E/K/G/N/S)
#   MicFixFixture           (the 2026-11-26 lane's pins:
#                            the tap verdict, the stand-in
#                            naming, the shared resolver —
#                            regression guard for this lane)
#   VoiceCallRestoreFixture (the talk-back call road)
#   ElevenLabsVoiceFixture  (the voice neighbourhood)
#   Vc94VoicesFixture       (the Settings voices list)
# Requires a prior build.sh run in this tree (fictional key).
# Usage: run-fixtures-micfix.sh [tree]   (default: this tree)
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=${1:-$HOME/workspace/nova-mic-fix/tree}
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-micfix
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc mic-fix fixtures (against the build's classes) ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/WhisperHearFixture.kt \
  $T/fixtures/MicFixFixture.kt \
  $T/fixtures/VoiceCallRestoreFixture.kt \
  $T/fixtures/ElevenLabsVoiceFixture.kt \
  $T/fixtures/Vc94VoicesFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
for suite in WhisperHearFixture MicFixFixture VoiceCallRestoreFixture ElevenLabsVoiceFixture Vc94VoicesFixture; do
  echo "=== $suite ==="
  timeout 300 $J -cp "$CP" com.nova.agent.$suite "$(mktemp -d)" "$LANE" || FAIL=1
done
exit $FAIL
