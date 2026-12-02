#!/bin/bash
# SISTER SET Lane B runner (MCP client + marketplace search,
# 2026-11-29): compiles the lane's fixture
# (McpMarketplaceFixture) + the neighbouring standing suites
# (Vc108ToolLoading, Vc108ToolPrune — the tool-census pins
# this lane's four new tools move; SystemReset — the
# non-interference neighbour) against the production classes
# build.sh produced in THIS tree, with the tree's shims first
# on the classpath — the blockersay lane runner idiom, cut to
# this lane. Requires a prior build.sh run in this tree.
# TMPDIR is forced to the lane tmpdir by the caller (mktemp
# must not land on the 512 MB /tmp tmpfs).
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=$(cd "$(dirname "$0")/.." && pwd)
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-mcp-marketplace
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc McpMarketplaceFixture + neighbours ==="
$J -Xmx1536m -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/McpMarketplaceFixture.kt $T/fixtures/Vc108ToolLoadingFixture.kt $T/fixtures/Vc108ToolPruneFixture.kt $T/fixtures/SystemResetFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
echo "=== mcp-marketplace-check ==="
timeout 180 $J -cp "$CP" com.nova.agent.McpMarketplaceFixture "$(mktemp -d)" "$LANE"
echo "mcp-marketplace exit: $?"
echo "=== vc108-toolloading-check (neighbour — census pins) ==="
timeout 300 $J -cp "$CP" com.nova.agent.Vc108ToolLoadingFixture "$(mktemp -d)" "$LANE"
echo "vc108-toolloading exit: $?"
echo "=== vc108-toolprune-check (neighbour — census pins) ==="
timeout 300 $J -cp "$CP" com.nova.agent.Vc108ToolPruneFixture "$(mktemp -d)" "$LANE"
echo "vc108-toolprune exit: $?"
echo "=== systemreset-check (neighbour — non-interference) ==="
timeout 180 $J -cp "$CP" com.nova.agent.SystemResetFixture "$(mktemp -d)" "$LANE"
echo "systemreset exit: $?"
echo "MCP-MARKETPLACE LANE RUNNER: DONE (verdicts above, per suite)"
