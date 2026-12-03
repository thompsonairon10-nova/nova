#!/bin/bash
# VC219 FREEZE runner — build 127 (engine wiring + bot
# registry + group room). The vc217-final lane + freeze
# runners' standing sets (the carried line's neighbours +
# the census/budget carriers), path-re-pointed to this
# tree, PLUS vc219's own three fixtures (EngineWiring,
# BotRegistry, GroupRoom) and the group room's standing
# neighbours (BusSync + SwarmGate via the tree's own
# runners where they exist). Compiled against the
# production classes build.sh produced in THIS tree, shims
# first on the classpath — the lane-runner idiom of
# record. Lives OUTSIDE the tree. Requires a prior
# build.sh run in this tree.
set -u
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
  $T/fixtures/BotRegistryFixture.kt $T/fixtures/GroupRoomFixture.kt \
  $T/fixtures/EnginesFixture.kt $T/fixtures/GroupChatFixture.kt \
  $T/fixtures/McpMarketplaceFixture.kt $T/fixtures/SubAgentsFixture.kt $T/fixtures/AgentPermsFixture.kt \
  $T/fixtures/Vc108ToolLoadingFixture.kt $T/fixtures/Vc108ToolPruneFixture.kt $T/fixtures/Vc124ApkFixture.kt \
  $T/fixtures/SystemResetFixture.kt $T/fixtures/VcPresenceFixture.kt \
  $T/fixtures/ScreenStepSettleFixture.kt $T/fixtures/StepsAgentsFeedFixture.kt \
  $T/fixtures/Vc135CoverageFixture.kt $T/fixtures/Vc92BehaviourFixture.kt \
  $T/fixtures/Vc92SkillsFixture.kt $T/fixtures/Vc92RosterSpawnFixture.kt \
  $T/fixtures/ExportDownloadsFixture.kt $T/fixtures/InHandFilesFixture.kt \
  $T/fixtures/RecentRecordFixture.kt $T/fixtures/SourceWorkFixture.kt \
  $T/fixtures/EmojiMannerFixture.kt \
  $T/fixtures/DaemonBackFixture.kt $T/fixtures/DaemonMatchFixture.kt \
  $T/fixtures/UploadFixture.kt \
  $T/fixtures/SearchOrderFixture.kt $T/fixtures/StudyRoadsFixture.kt \
  $T/fixtures/StepsRailFixture.kt $T/fixtures/CabinetOrderFixture.kt \
  $T/fixtures/PanelButtonFixture.kt $T/fixtures/HeaderIconsFixture.kt \
  $T/fixtures/OomStreamFixture.kt \
  $T/fixtures/LocalBrainAbsenceFixture.kt $T/fixtures/TalkBackFixture.kt \
  $T/fixtures/ThinkingSettleFixture.kt $T/fixtures/RestoreAllFixture.kt \
  $T/fixtures/ExportAllFixture.kt $T/fixtures/InHandCabinetFixture.kt \
  $T/fixtures/Vc108PermanentBudgetFixture.kt $T/fixtures/SelfKnowledgeFixture.kt \
  $T/fixtures/SettingsTabsFixture.kt $T/fixtures/ConnectorsFixture.kt \
  $T/fixtures/MasterBootFixture.kt $T/fixtures/TabsRestoreFixture.kt \
  $T/fixtures/BlockersTabOutFixture.kt $T/fixtures/GrantSectionFixture.kt \
  $T/fixtures/SlashCommandsGFixture.kt $T/fixtures/MarketingAbsenceFixture.kt \
  $T/fixtures/StepsCodexFixture.kt $T/fixtures/StepsStayFixture.kt $T/fixtures/TabsIconsFixture.kt $T/fixtures/BubblesSplitFixture.kt $T/fixtures/AppearancePickFixture.kt $T/fixtures/PaletteBwFixture.kt $T/fixtures/StarFixture.kt \
  $T/fixtures/Vc93UiFixture.kt $T/fixtures/StopFixFixture.kt \
  $T/fixtures/HomeGateFixture.kt $T/fixtures/OverlayFixture.kt \
  $T/fixtures/LoopRecoveryFixture.kt \
  $T/fixtures/LearnLoopFixture.kt $T/fixtures/StepsInfoFixture.kt \
  $T/fixtures/OptionsLeakFixture.kt $T/fixtures/CloneTellFixture.kt \
  $T/fixtures/FacePackageFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
run() { echo "=== $1 ==="; timeout 600 $J -cp "$CP" "com.nova.agent.$1" "$(mktemp -d)" "$LANE" || FAIL=1; }

# vc219's own fixtures first — the legs under freeze.
run BotRegistryFixture
run GroupRoomFixture
run EnginesFixture
run GroupChatFixture

# The standing neighbours of the edited files (daemon,
# chat, brains, group chat, sub-agents, census carriers).
run DaemonBackFixture
run DaemonMatchFixture
# vc222 NAMED CORRECTION (the 126-final prep's, carried): the bare
# 2-arg invocations of LearnLoopFixture/LoopRecoveryFixture crash on
# args[2]; both fixtures run in their dedicated 3-arg sections below.
# (The two bare `run` lines stood here in the vc219 runner.)
run SubAgentsFixture
run McpMarketplaceFixture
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

# The carried line (125's lane set).
run ExportDownloadsFixture
run InHandFilesFixture
run RecentRecordFixture
run SourceWorkFixture
run OomStreamFixture
run LocalBrainAbsenceFixture
run TalkBackFixture
run ThinkingSettleFixture
run RestoreAllFixture
run UploadFixture
run SearchOrderFixture
run StepsRailFixture
run CabinetOrderFixture
run StudyRoadsFixture
run PanelButtonFixture
run HeaderIconsFixture
run EmojiMannerFixture
run ExportAllFixture
run InHandCabinetFixture
run Vc108PermanentBudgetFixture
run SelfKnowledgeFixture
run SettingsTabsFixture
run ConnectorsFixture
run TabsRestoreFixture
run BlockersTabOutFixture
run GrantSectionFixture
run SlashCommandsGFixture
run MarketingAbsenceFixture
run StarFixture
run Vc93UiFixture
echo "=== StepsStayFixture (vc224 §STEPS-STAY; this tree) ==="
timeout 600 $J -cp "$CP" com.nova.agent.StepsStayFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== TabsIconsFixture (vc224 §TABS-ICONS; this tree) ==="
timeout 600 $J -cp "$CP" com.nova.agent.TabsIconsFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== StepsCodexFixture (vc223 §CODEX-STEPS; this tree) ==="
timeout 600 $J -cp "$CP" com.nova.agent.StepsCodexFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== BubblesSplitFixture (vc223 §BUBBLES-SPLIT; this tree) ==="
timeout 600 $J -cp "$CP" com.nova.agent.BubblesSplitFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== AppearancePickFixture (vc223 §APPEARANCE-PICK; this tree) ==="
timeout 600 $J -cp "$CP" com.nova.agent.AppearancePickFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== PaletteBwFixture (ring pin re-formed 2f -> 3.5f by §APPEARANCE-PICK) ==="
timeout 600 $J -cp "$CP" com.nova.agent.PaletteBwFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== StopFixFixture (vc216's own; vc227 base of record as args[2] (vc215 before-tree deleted)) ==="
timeout 600 $J -cp "$CP" com.nova.agent.StopFixFixture "$(mktemp -d)" "$LANE" "$HOME/workspace/nova-vc227/tree" || FAIL=1
echo "=== HomeGateFixture (vc216 amendment 1; vc227 base of record as args[2] (vc216 before-tree deleted)) ==="
timeout 600 $J -cp "$CP" com.nova.agent.HomeGateFixture "$(mktemp -d)" "$LANE" "$HOME/workspace/nova-vc227/tree" || FAIL=1
echo "=== OverlayFixture (vc216 amendment 3 + vc217 overlay-fix; vc227 base of record as args (vc216/124-final before-trees deleted; args[3] check skipped)) ==="
timeout 600 $J -cp "$CP" com.nova.agent.OverlayFixture "$(mktemp -d)" "$LANE" "$HOME/workspace/nova-vc227/tree" || FAIL=1
echo "=== LoopRecoveryFixture (vc216 amendment 2; vc227 base of record as args[2] (vc216 before-tree deleted)) ==="
timeout 600 $J -cp "$CP" com.nova.agent.LoopRecoveryFixture "$(mktemp -d)" "$LANE" "$HOME/workspace/nova-vc227/tree" || FAIL=1
echo "=== LearnLoopFixture (vc216 final cut 1; vc227 base of record as args[2] (vc216-combined before-tree deleted)) ==="
timeout 600 $J -cp "$CP" com.nova.agent.LearnLoopFixture "$(mktemp -d)" "$LANE" "$HOME/workspace/nova-vc227/tree" || FAIL=1
echo "=== StepsInfoFixture (vc216 final cut 2; vc227 base of record as args[2] (vc216-combined before-tree deleted)) ==="
timeout 600 $J -cp "$CP" com.nova.agent.StepsInfoFixture "$(mktemp -d)" "$LANE" "$HOME/workspace/nova-vc227/tree" || FAIL=1
echo "=== OptionsLeakFixture (vc216 final cut 2; vc227 base of record as args[2] (vc216-combined before-tree deleted)) ==="
timeout 600 $J -cp "$CP" com.nova.agent.OptionsLeakFixture "$(mktemp -d)" "$LANE" "$HOME/workspace/nova-vc227/tree" || FAIL=1
echo "=== CloneTellFixture (vc217 leg 2; vc227 base of record as args[2] (124-final before-tree deleted)) ==="
timeout 600 $J -cp "$CP" com.nova.agent.CloneTellFixture "$(mktemp -d)" "$LANE" "$HOME/workspace/nova-vc227/tree" || FAIL=1
echo "=== FacePackageFixture (vc217 leg 3; vc227 base of record as args[2] (124-final before-tree deleted)) ==="
timeout 600 $J -cp "$CP" com.nova.agent.FacePackageFixture "$(mktemp -d)" "$LANE" "$HOME/workspace/nova-vc227/tree" || FAIL=1
echo "=== MasterBootFixture ==="
timeout 600 $J -cp "$CP" com.nova.agent.MasterBootFixture "$(mktemp -d)" "$LANE" "$HOME/workspace/your_files/Nova-Master-Heart-and-Knowledge-Record.md" || FAIL=1

if [ $FAIL -eq 0 ]; then
  echo "VC219 FREEZE RUNNER: ALL PASS"
else
  echo "VC219 FREEZE RUNNER: FAILURES PRESENT"
  exit 1
fi
