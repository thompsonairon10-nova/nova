#!/bin/bash
# MARKETING ENGINE lane runner (2026-11-29): compiles the
# lane fixture (MarketingEngineFixture) + the neighbouring
# standing suites (SystemReset — the non-interference
# neighbour for a new root store key; Vc108ToolLoading —
# the tool-census/budget pins this lane's one new tool
# moves, run to ENUMERATE the packeted re-pins, whose
# failures are expected and listed in the lane report)
# against the production classes build.sh produced in THIS
# tree, with the tree's shims first on the classpath — the
# blockersay lane runner idiom, cut to this lane. Requires
# a prior build.sh run in this tree. TMPDIR is forced to
# the lane tmpdir by the caller (mktemp must not land on
# the 512 MB /tmp tmpfs).
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=$(cd "$(dirname "$0")/.." && pwd)
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-marketing
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc MarketingEngineFixture + neighbours ==="
$J -Xmx1536m -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/MarketingEngineFixture.kt $T/fixtures/SystemResetFixture.kt $T/fixtures/Vc108ToolLoadingFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
echo "=== marketing-engine-check ==="
timeout 180 $J -cp "$CP" com.nova.agent.MarketingEngineFixture "$(mktemp -d)" "$LANE"
echo "marketing-engine exit: $?"
echo "=== systemreset-check (neighbour — non-interference) ==="
timeout 180 $J -cp "$CP" com.nova.agent.SystemResetFixture "$(mktemp -d)" "$LANE"
echo "systemreset exit: $?"
echo "=== vc108-toolloading-check (neighbour — census pins, failures enumerated for the packet) ==="
timeout 300 $J -cp "$CP" com.nova.agent.Vc108ToolLoadingFixture "$(mktemp -d)" "$LANE"
echo "vc108-toolloading exit: $?"
echo "MARKETING LANE RUNNER: DONE (verdicts above, per suite)"
