#!/bin/bash
# VC211 FREEZE fixture runner (build 107: Lane F — swarm
# gate + bus + Sister panel). Compiles the standing
# census/budget carriers (Vc108ToolLoading, Vc108ToolPrune,
# Vc124Apk) + the direct neighbours of this delta's edited
# files (SubAgents + McpMarketplace + AgentPerms for
# NovaChat/NovaBrains; ScreenStepSettle + StepsAgentsFeed
# for the chat face; Vc135Coverage + Vc92Behaviour; Vc92Skills
# + Vc92RosterSpawn for the restored cargo) + the standing
# neighbours (SystemReset, VcPresence) against the production
# classes build.sh produced in THIS tree, shims first on the
# classpath — the lane-runner idiom of record. Lane F's own
# suites (SwarmGate, BusSync, SisterPanel) run under the
# tree's own run-fixtures-swarmbus.sh + run-fixture-sister.sh.
# Lives OUTSIDE the tree so the tree's delta stays exactly
# the lane's + stamps + the granted re-pins. Caller forces
# TMPDIR to the freeze tmpdir. Requires a prior build.sh run.
# run-fixtures-steplist.sh. Lives OUTSIDE the tree so the
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
export PATH=$JAVA_HOME/bin:$PATH
J=$JAVA_HOME/bin/java
LANE=$HOME/workspace/nova-vc231
T=$LANE/tests
B=$LANE/build-out/build
OUT=$HOME/workspace/nova-vc231/scratch/fixture-out
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc fixtures ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/McpMarketplaceFixture.kt $T/fixtures/SubAgentsFixture.kt $T/fixtures/AgentPermsFixture.kt \
  $T/fixtures/Vc108ToolLoadingFixture.kt $T/fixtures/Vc108ToolPruneFixture.kt $T/fixtures/Vc124ApkFixture.kt \
  $T/fixtures/SystemResetFixture.kt $T/fixtures/VcPresenceFixture.kt \
  $T/fixtures/ScreenStepSettleFixture.kt $T/fixtures/StepsAgentsFeedFixture.kt \
  $T/fixtures/Vc135CoverageFixture.kt $T/fixtures/Vc92BehaviourFixture.kt \
  $T/fixtures/Vc92SkillsFixture.kt $T/fixtures/Vc92RosterSpawnFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
run() { echo "=== $1 ==="; timeout 600 $J -cp "$CP" "com.nova.agent.$1" "$(mktemp -d)" "$LANE" || FAIL=1; }
run McpMarketplaceFixture
run SubAgentsFixture
run AgentPermsFixture
run Vc108ToolLoadingFixture
run Vc108ToolPruneFixture
echo "=== Vc124ApkFixture (budget mirror pin carrier) ==="
timeout 300 $J -cp "$CP" com.nova.agent.Vc124ApkFixture all "$LANE" > "$OUT/vc124.log" 2>&1
cat "$OUT/vc124.log"
grep -qE "VC124-APK\[all\]: [0-9]+ passed, 0 failed" "$OUT/vc124.log" || FAIL=1
run SystemResetFixture
run VcPresenceFixture
run ScreenStepSettleFixture
run StepsAgentsFeedFixture
run Vc135CoverageFixture
run Vc92BehaviourFixture
echo "=== Vc92SkillsFixture (restored cargo; tree root only) ==="
timeout 600 $J -cp "$CP" com.nova.agent.Vc92SkillsFixture "$LANE" || FAIL=1
echo "=== Vc92RosterSpawnFixture (restored cargo; project + tree) ==="
timeout 600 $J -cp "$CP" com.nova.agent.Vc92RosterSpawnFixture "$LANE/project" "$LANE" || FAIL=1

if [ $FAIL -eq 0 ]; then
  echo "VC215 FREEZE RUNNER: ALL PASS"
else
  echo "VC215 FREEZE RUNNER: FAILURES PRESENT"
  exit 1
fi
