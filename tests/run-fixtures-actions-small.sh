#!/bin/bash
# MESSAGE-ACTIONS-SMALL lane runner (2026-11-27): compiles the
# lane's fixture (MessageActionsFixture) + the neighbouring
# standing suites for this surface (Vc93Ui, ChatSeams,
# MessageDelete) against the production classes build.sh
# produced, with the tree's shims first on the classpath —
# the blockerlog runner idiom, cut to this lane. Requires a
# prior build.sh run in this tree.
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=$(cd "$(dirname "$0")/.." && pwd)
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-actions-small
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc MessageActionsFixture + neighbours ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/MessageActionsFixture.kt $T/fixtures/Vc93UiFixture.kt $T/fixtures/ChatSeamsFixture.kt $T/fixtures/MessageDeleteFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
echo "=== message-actions-check ==="
timeout 180 $J -cp "$CP" com.nova.agent.MessageActionsFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== vc93-ui-check (neighbour) ==="
timeout 180 $J -cp "$CP" com.nova.agent.Vc93UiFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== chat-seams-check (neighbour) ==="
timeout 180 $J -cp "$CP" com.nova.agent.ChatSeamsFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== message-delete-check (neighbour) ==="
timeout 180 $J -cp "$CP" com.nova.agent.MessageDeleteFixture "$(mktemp -d)" "$LANE" || FAIL=1
exit $FAIL
