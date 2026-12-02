#!/bin/bash
# READ-MESSAGES lane runner (2026-11-27): compiles the lane's
# new fixture plus the voice/menu neighbourhood against the
# production classes build.sh produced, with the tree's
# shims first on the classpath — the voicefree runner's
# ordering.
#   ReadMessagesFixture    (the lane's proof: the share-menu
#                          speaker row + its speak-all routing,
#                          the gate, the stop pair, the
#                          separate-from-the-call pins)
#   Vc88OpenMenuFixture    (the Open menu census — re-pinned
#                          3 -> 4 rows by this lane, dated)
#   ElevenLabsVoiceFixture (the speak road the reader rides)
#   VoiceCallRestoreFixture (the talk-back call road —
#                          untouched, still green)
#   Vc94VoicesFixture      (the Settings voices surfaces)
#   LiveSwitchFixture      (the Settings pages' standing pins)
#   Vc139ContractsFixture  (the tool contracts)
#   Vc141DocsSweepFixture  (the docs sweep)
#   Vc92DocsCensusFixture  (the docs census)
#   Vc98NoMuseDocsFixture  (the name-rule scan over docs)
#   CharterFixture         (charter pins over the docs set)
# Requires a prior build.sh run in this tree (fictional key).
# Usage: run-fixtures-readmessages.sh [tree]   (default: this tree)
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=${1:-$HOME/workspace/nova-read-messages/tree}
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-readmessages
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc read-messages fixtures (against the build's classes) ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/ReadMessagesFixture.kt \
  $T/fixtures/Vc88OpenMenuFixture.kt \
  $T/fixtures/ElevenLabsVoiceFixture.kt \
  $T/fixtures/VoiceCallRestoreFixture.kt \
  $T/fixtures/Vc94VoicesFixture.kt \
  $T/fixtures/LiveSwitchFixture.kt \
  $T/fixtures/Vc139ContractsFixture.kt \
  $T/fixtures/Vc141DocsSweepFixture.kt \
  $T/fixtures/Vc92DocsCensusFixture.kt \
  $T/fixtures/Vc98NoMuseDocsFixture.kt \
  $T/fixtures/CharterFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
for suite in ReadMessagesFixture Vc88OpenMenuFixture ElevenLabsVoiceFixture VoiceCallRestoreFixture Vc94VoicesFixture LiveSwitchFixture Vc139ContractsFixture Vc141DocsSweepFixture Vc92DocsCensusFixture Vc98NoMuseDocsFixture; do
  echo "=== $suite ==="
  timeout 300 $J -cp "$CP" com.nova.agent.$suite "$(mktemp -d)" "$LANE" || FAIL=1
done
# CharterFixture takes the tree root as its ONLY argument
# (the freeze runner's form).
echo "=== CharterFixture ==="
timeout 300 $J -cp "$CP" com.nova.agent.CharterFixture "$LANE" || FAIL=1
exit $FAIL
