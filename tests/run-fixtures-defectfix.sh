#!/bin/bash
# DEFECT-FIX lane runner (implementation, 2026-11-22): compiles the
# lane's four new fixture suites against the production classes
# build.sh produced, with the tree's shims first on the classpath —
# the chatrender harness's ordering, widened to this lane's suites:
#   DeliverFixture          (defect 1: delivery receipts + claims)
#   VcGroundingFixture      (defects 2 + 7: grounding seams, the
#                            stop grammar, the statement-is-not-an-ask
#                            gate tightening)
#   VcDefectChatBarFixture  (defects 4 + 6: drafts, chip door,
#                            CB-cycle 0/1/2/4/5)
#   VcDefectIconsFixture    (defect 5: pressClean census + pins)
# Requires a prior build.sh run in this tree (fictional key).
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=$HOME/workspace/nova-defectfix/tree
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-defectfix
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc defect-fix fixtures (against the build's classes) ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/DeliverFixture.kt \
  $T/fixtures/VcGroundingFixture.kt \
  $T/fixtures/VcDefectChatBarFixture.kt \
  $T/fixtures/VcDefectIconsFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
for suite in DeliverFixture VcGroundingFixture VcDefectChatBarFixture VcDefectIconsFixture; do
  echo "=== $suite ==="
  timeout 180 $J -cp "$CP" com.nova.agent.$suite "$(mktemp -d)" "$LANE" || FAIL=1
done
exit $FAIL
