#!/bin/bash
# MESSAGE-DELETE FIX lane runner (2026-11-26): compiles the lane's
# fixture plus the chat/deliver/transcript neighbourhood against
# the production classes build.sh produced, with the tree's shims
# first on the classpath — the defectfix runner's ordering.
#   MessageDeleteFixture  (the lane's proof: identity repair at
#                          load + the face delete road end to end
#                          + no-silent-refusal + busy form)
#   DeliverFixture        (the §3.2 pure helpers this road
#                          delegates to — eligibility + removal)
#   ChatMsgFixture        (the message model + actions gate)
#   ChatSeamsFixture      (chat seams over a hosted store)
#   ContextStripFixture   (source pins, deleteMessage among them)
#   VcChatRenderFixture   (the render model the face reconciles)
#   Vc128ChatEditFixture  (the edit road — shares the row/id road)
#   ScrollStageBFixture   (the list-model diff: removal ops)
# Requires a prior build.sh run in this tree (fictional key).
# Usage: run-fixtures-deletefix.sh [tree]   (default: this tree)
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=${1:-$HOME/workspace/nova-delete-fix/tree}
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-deletefix
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc delete-fix fixtures (against the build's classes) ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/MessageDeleteFixture.kt \
  $T/fixtures/DeliverFixture.kt \
  $T/fixtures/ChatMsgFixture.kt \
  $T/fixtures/ChatSeamsFixture.kt \
  $T/fixtures/ContextStripFixture.kt \
  $T/fixtures/VcChatRenderFixture.kt \
  $T/fixtures/Vc128ChatEditFixture.kt \
  $T/fixtures/ScrollStageBFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
for suite in MessageDeleteFixture DeliverFixture ChatMsgFixture ChatSeamsFixture ContextStripFixture VcChatRenderFixture Vc128ChatEditFixture ScrollStageBFixture; do
  echo "=== $suite ==="
  timeout 300 $J -cp "$CP" com.nova.agent.$suite "$(mktemp -d)" "$LANE" || FAIL=1
done
exit $FAIL
