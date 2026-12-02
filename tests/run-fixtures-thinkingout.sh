#!/bin/bash
# THINKING-OUT lane runner (2026-11-27): compiles the lane's
# three edited production files with build.sh's own
# classpath shape (android.jar + the AAR classes + the
# project libs — NO test shims, which are a fixture-host
# device only), then the lane's new fixture plus the
# chat-render neighbourhood, and runs them.
#   ThinkingOutFixture    (the lane's proof: the thinking
#                          box is out of the chat messages —
#                          no THINKING list item, zero
#                          thinkingRecordView call sites —
#                          while the record and the
#                          under-logo step line's thinking
#                          tier stand; owner order
#                          2026-11-27 02:58 EST)
#   ScrollStageBFixture   (the list model — carries the
#                          dated THINKING-out re-pin of the
#                          live-tail order leg)
#   ThinkBulletsFixture   (the bullet-summary record seams —
#                          carries the dated re-pin of the
#                          wiring leg to zero call sites)
#   ThinkFilterFixture    (the thinking filter — carries the
#                          dated re-pin of the preserved-
#                          shape leg's wording)
#   ThinkingFixture       (the episode render-state seams —
#                          untouched)
#   Vc90ThinkingBoxFixture (the vc90 box seams — untouched)
#   StepsFeedFixture      (the step-line feed — the
#                          untouched neighbouring surface)
#
# HARNESS: the lane's edited production files compile
# against the frozen vc174 base's own build classes and
# run with the lane classes FIRST on the classpath — the
# rollback-restore lane's form, with the production
# classpath corrected to build.sh's (the rollback lane's
# two files needed no AAR classes; NovaMainActivity does).
# The lane's full build.sh proof build was attempted
# twice and its kotlinc stage died both times under the
# box's concurrent-build contention (three sibling builds
# running; see BUILD-REPORT) — the freeze's own proof
# build on the merged tree remains the packaging proof of
# record, as at every freeze.
# Usage: run-fixtures-thinkingout.sh [tree] [base-classes-tree]
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=${1:-$HOME/workspace/nova-thinking-out/tree}
BASE=${2:-$HOME/workspace/nova-vc174/tree}
T=$LANE/tests
B=$BASE/build-out/build
OUT=$T/out-thinkingout
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/prod" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "base build classes missing at $B" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

SRC=$LANE/project/src/com/nova/agent
AARCP=$(ls $B/aar-classes/*/classes.jar | tr '\n' ':')
LIBCP=$(ls $LANE/project/libs/*.jar | tr '\n' ':')
echo "=== kotlinc lane production files (build.sh classpath, against the base build's classes) ==="
$J -Xmx2g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$TC/platform-extract/android-35/android.jar:${AARCP}${LIBCP}$B/classes-kotlin:$B/classes" \
  -d "$OUT/prod" \
  $SRC/NovaChatListModel.kt \
  $SRC/NovaStepsView.kt \
  $SRC/NovaMainActivity.kt || exit 1

echo "=== kotlinc thinking-out fixtures ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/prod:$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/ThinkingOutFixture.kt \
  $T/fixtures/ScrollStageBFixture.kt \
  $T/fixtures/ThinkBulletsFixture.kt \
  $T/fixtures/ThinkFilterFixture.kt \
  $T/fixtures/ThinkingFixture.kt \
  $T/fixtures/Vc90ThinkingBoxFixture.kt \
  $T/fixtures/StepsFeedFixture.kt || exit 1

CP="$OUT/classes:$OUT/prod:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
for suite in ThinkingOutFixture ScrollStageBFixture ThinkBulletsFixture ThinkFilterFixture ThinkingFixture Vc90ThinkingBoxFixture StepsFeedFixture; do
  echo "=== $suite ==="
  timeout 300 $J -cp "$CP" com.nova.agent.$suite "$(mktemp -d)" "$LANE" || FAIL=1
done
exit $FAIL
