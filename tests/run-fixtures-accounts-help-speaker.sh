#!/bin/bash
# ACCOUNTS + HELP + SPEAKER lane runner (build 94): compiles
# the lane's new fixture plus the touched neighbourhood
# against the production classes build.sh produced, with
# the tree's shims first on the classpath — the
# read-messages runner's ordering.
#   AccountsHelpSpeakerFixture (the lane's proof: the pair,
#                          the code lifecycle, the migration
#                          leg, the support payload + chat
#                          seam, the speaker legs)
#   LoginFixture           (the standing account gate —
#                          must stay green under the pair)
#   ReadMessagesFixture    (the speaker row's standing
#                          pins, re-read under the fix)
#   Vc118MailFixture       (the mail road's standing pins)
#   ElevenLabsVoiceFixture (the speak road)
#   Vc88OpenMenuFixture    (the Open menu census)
#   LiveSwitchFixture      (the Settings pages' pins)
#   Vc139ContractsFixture  (the tool contracts)
#   Vc141DocsSweepFixture  (the docs sweep)
#   Vc92DocsCensusFixture  (the docs census)
#   Vc98NoMuseDocsFixture (the name-rule scan over docs)
# Requires a prior build.sh run in this tree (fictional key).
# Usage: run-fixtures-accounts-help-speaker.sh [tree]  (default: this tree)
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=${1:-$HOME/workspace/nova-accounts-help-speaker/tree}
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-accounts-help-speaker
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc accounts-help-speaker fixtures (against the build's classes) ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/AccountsHelpSpeakerFixture.kt \
  $T/fixtures/LoginFixture.kt \
  $T/fixtures/ReadMessagesFixture.kt \
  $T/fixtures/Vc118MailFixture.kt \
  $T/fixtures/ElevenLabsVoiceFixture.kt \
  $T/fixtures/Vc88OpenMenuFixture.kt \
  $T/fixtures/LiveSwitchFixture.kt \
  $T/fixtures/Vc139ContractsFixture.kt \
  $T/fixtures/Vc141DocsSweepFixture.kt \
  $T/fixtures/Vc92DocsCensusFixture.kt \
  $T/fixtures/Vc98NoMuseDocsFixture.kt \
  $T/fixtures/CharterFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
for suite in AccountsHelpSpeakerFixture LoginFixture ReadMessagesFixture Vc118MailFixture ElevenLabsVoiceFixture Vc88OpenMenuFixture LiveSwitchFixture Vc139ContractsFixture Vc141DocsSweepFixture Vc92DocsCensusFixture Vc98NoMuseDocsFixture; do
  echo "=== $suite ==="
  timeout 300 $J -cp "$CP" com.nova.agent.$suite "$(mktemp -d)" "$LANE" || FAIL=1
done
# CharterFixture takes the tree root as its ONLY argument
# (the freeze runner's form).
echo "=== CharterFixture ==="
timeout 300 $J -cp "$CP" com.nova.agent.CharterFixture "$LANE" || FAIL=1
exit $FAIL
