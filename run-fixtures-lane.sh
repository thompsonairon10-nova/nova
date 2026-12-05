#!/bin/bash
# VC224 LANE runner (build 29 combine: vc222's runner + OpenCodeLinkFixture) — the vc219-final lane runner with paths
# re-pointed at the vc222 tree and build 29 leg 1's own
# CameraFixFixture (§CAMERA-FIX) added to the compile + run
# lists. Everything else is the inherited battery, unchanged.
# VC215 LANE runner — adapted from the vc214 lane runner (same
# fixture set: the standing neighbours of the carried line) +
# vc215's own StepsVscodeFixture (§STEPS-VSCODE + §ICON, with
# the vc214-amend base tree as its args[2]) and the two direct
# neighbours of the edited NovaStepsView.kt whose pins this
# build re-formed (StarFixture, Vc93UiFixture — the ring's
# gate-expectation corrections).
# Compiled against the production classes build.sh produced
# in THIS tree, shims first on the classpath — the lane-runner
# idiom of record. Lives OUTSIDE the tree. Caller forces
# TMPDIR to the freeze tmpdir. Requires a prior build.sh run.
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
export PATH=$JAVA_HOME/bin:$PATH
J=$JAVA_HOME/bin/java
LANE=$HOME/workspace/nova-vc231
T=$LANE/tests
B=$LANE/build-out/build
OUT=$HOME/workspace/nova-vc231/scratch/fixture-out-lane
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
  $T/fixtures/StepsCodexFixture.kt $T/fixtures/StepsStayFixture.kt $T/fixtures/StepsStayRealFixture.kt $T/fixtures/TabsIconsFixture.kt $T/fixtures/BubblesSplitFixture.kt $T/fixtures/AppearancePickFixture.kt $T/fixtures/PaletteBwFixture.kt $T/fixtures/StarFixture.kt \
  $T/fixtures/Vc93UiFixture.kt $T/fixtures/StopFixFixture.kt \
  $T/fixtures/HomeGateFixture.kt $T/fixtures/OverlayFixture.kt \
  $T/fixtures/LoopRecoveryFixture.kt \
  $T/fixtures/LearnLoopFixture.kt $T/fixtures/StepsInfoFixture.kt \
  $T/fixtures/OptionsLeakFixture.kt $T/fixtures/CloneTellFixture.kt \
  $T/fixtures/FacePackageFixture.kt $T/fixtures/EnginesFixture.kt \
  $T/fixtures/EnginesWiringFixture.kt $T/fixtures/GroupChatFixture.kt \
  $T/fixtures/CameraFixFixture.kt $T/fixtures/OpenCodeLinkFixture.kt $T/fixtures/OpenCodeProviderFixture.kt $T/fixtures/GroupDmFixture.kt $T/fixtures/PcMessageOutFixture.kt $T/fixtures/GroupBubbleFixture.kt $T/fixtures/RoomAdditionsFixture.kt $T/fixtures/TabsOutFixture.kt $T/fixtures/LogoFlowFixture.kt $T/fixtures/ShellPermissionFixture.kt $T/fixtures/GatesToPermissionsFixture.kt $T/fixtures/FaceFixFixture.kt $T/fixtures/FoldTapFixture.kt $T/fixtures/ConnectionPageFixture.kt $T/fixtures/EmbeddedLinkFixture.kt \
  $T/fixtures/BusSyncFixture.kt $T/fixtures/Vc102LinkFixture.kt $T/fixtures/CardsFixture.kt $T/fixtures/MotionFixture.kt $T/fixtures/MotionFenceFixture.kt \
  $T/fixtures/TextStreamFixture.kt $T/fixtures/LiveVoiceFixture.kt $T/fixtures/ToolDispatchFixture.kt $T/fixtures/PersistentJobsFixture.kt $T/fixtures/LiveCaptureFixture.kt $T/fixtures/PanelPhoneFixture.kt $T/fixtures/CallBothWaysFixture.kt $T/fixtures/CallSettingsFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
run() { echo "=== $1 ==="; timeout 600 $J -cp "$CP" "com.nova.agent.$1" "$(mktemp -d)" "$LANE" || FAIL=1; }
run ExportDownloadsFixture
run InHandFilesFixture
run RecentRecordFixture
run SourceWorkFixture
run DaemonBackFixture
run DaemonMatchFixture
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
echo "=== StepsStayRealFixture (vc232 STEPS-STAY-REAL; this tree) ==="
timeout 600 $J -cp "$CP" com.nova.agent.StepsStayRealFixture "$(mktemp -d)" "$LANE" || FAIL=1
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
echo "=== HomeGateFixture (vc216 amendment 1 §HOME-GATE; vc227 base of record as args[2] (vc216 before-tree deleted)) ==="
timeout 600 $J -cp "$CP" com.nova.agent.HomeGateFixture "$(mktemp -d)" "$LANE" "$HOME/workspace/nova-vc227/tree" || FAIL=1
echo "=== OverlayFixture (vc216 amendment 3 §OVERLAY + §TOP-BUBBLE + vc217 §OVERLAY-FIX; vc227 base of record as args[2] (vc216/124-final before-trees deleted; args[3] check skipped)) ==="
timeout 600 $J -cp "$CP" com.nova.agent.OverlayFixture "$(mktemp -d)" "$LANE" "$HOME/workspace/nova-vc227/tree" || FAIL=1
echo "=== LoopRecoveryFixture (vc216 amendment 2 §LOOP-RECOVERY; vc227 base of record as args[2] (vc216 before-tree deleted)) ==="
timeout 600 $J -cp "$CP" com.nova.agent.LoopRecoveryFixture "$(mktemp -d)" "$LANE" "$HOME/workspace/nova-vc227/tree" || FAIL=1
echo "=== LearnLoopFixture (vc216 final cut 1 §LEARN-LOOP; vc227 base of record as args[2] (vc216-combined before-tree deleted)) ==="
timeout 600 $J -cp "$CP" com.nova.agent.LearnLoopFixture "$(mktemp -d)" "$LANE" "$HOME/workspace/nova-vc227/tree" || FAIL=1
echo "=== StepsInfoFixture (vc216 final cut 2 §STEPS-INFORMATION; vc227 base of record as args[2] (vc216-combined before-tree deleted)) ==="
timeout 600 $J -cp "$CP" com.nova.agent.StepsInfoFixture "$(mktemp -d)" "$LANE" "$HOME/workspace/nova-vc227/tree" || FAIL=1
echo "=== OptionsLeakFixture (vc216 final cut 2 §STEPS-INFORMATION; vc227 base of record as args[2] (vc216-combined before-tree deleted)) ==="
timeout 600 $J -cp "$CP" com.nova.agent.OptionsLeakFixture "$(mktemp -d)" "$LANE" "$HOME/workspace/nova-vc227/tree" || FAIL=1
echo "=== CloneTellFixture (vc217 leg 2 §CLONE-TELL; vc227 base of record as args[2] (124-final before-tree deleted)) ==="
timeout 600 $J -cp "$CP" com.nova.agent.CloneTellFixture "$(mktemp -d)" "$LANE" "$HOME/workspace/nova-vc227/tree" || FAIL=1
echo "=== FacePackageFixture (vc217 leg 3 §FACE-PACKAGE + item 5; vc227 base of record as args[2] (124-final before-tree deleted)) ==="
timeout 600 $J -cp "$CP" com.nova.agent.FacePackageFixture "$(mktemp -d)" "$LANE" "$HOME/workspace/nova-vc227/tree" || FAIL=1
echo "=== EnginesFixture (vc218 REAL ENGINES delta; this combined tree as args[1]) ==="
timeout 600 $J -cp "$CP" com.nova.agent.EnginesFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== EnginesWiringFixture (vc218 §ENGINE-WIRING F1+F2; this tree as args[1]) ==="
timeout 600 $J -cp "$CP" com.nova.agent.EnginesWiringFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== CameraFixFixture (build 29 leg 1 §CAMERA-FIX; this tree as args[1]) ==="
timeout 600 $J -cp "$CP" com.nova.agent.CameraFixFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== OpenCodeLinkFixture (build 29 leg 2 OPENCODE; this tree as args[1]) ==="
timeout 600 $J -cp "$CP" com.nova.agent.OpenCodeLinkFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== OpenCodeProviderFixture (build 31 §OPENCODE-PROVIDER; this tree as args[1]) ==="
timeout 600 $J -cp "$CP" com.nova.agent.OpenCodeProviderFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== GroupDmFixture (build 31 §GROUP-DM + §ROOM-MENTIONS reads; this tree as args[1]) ==="
timeout 600 $J -cp "$CP" com.nova.agent.GroupDmFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== PcMessageOutFixture (build 31 §PC-MESSAGE-OUT; vc227 base of record as args[2] (vc225 before-tree deleted)) ==="
timeout 600 $J -cp "$CP" com.nova.agent.PcMessageOutFixture "$(mktemp -d)" "$LANE" "$HOME/workspace/nova-vc227/tree" || FAIL=1
echo "=== GroupBubbleFixture (build 33 leg B §GROUP-BUBBLE + §GROUP-ICON; vc227 base tree as args[2]) ==="
timeout 600 $J -cp "$CP" com.nova.agent.GroupBubbleFixture "$(mktemp -d)" "$LANE" "$HOME/workspace/nova-vc227/tree" || FAIL=1
echo "=== CardsFixture (build 33 leg C §EVERY-CARD; vc227 base tree as args[2]) ==="
timeout 600 $J -cp "$CP" com.nova.agent.CardsFixture "$(mktemp -d)" "$LANE" "$HOME/workspace/nova-vc227/tree" || FAIL=1
echo "=== MotionFixture (build 33 leg D §MOTIONSITES; this tree) ==="
timeout 600 $J -cp "$CP" com.nova.agent.MotionFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== MotionFenceFixture (build 33 leg D fence; vc227 base tree as args[2]) ==="
timeout 600 $J -cp "$CP" com.nova.agent.MotionFenceFixture "$(mktemp -d)" "$LANE" "$HOME/workspace/nova-vc227/tree" || FAIL=1
echo "=== RoomAdditionsFixture (build 31 §ROOM-APPROVALS + §ROOM-JOBBOARD + §ROOM-MUTE; this tree as args[1]) ==="
timeout 600 $J -cp "$CP" com.nova.agent.RoomAdditionsFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== TabsOutFixture (build 31 §TABS-OUT; this tree as args[1]) ==="
timeout 600 $J -cp "$CP" com.nova.agent.TabsOutFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== LogoFlowFixture (build 31 §LOGO-OVER-FLOW; this tree as args[1]) ==="
timeout 600 $J -cp "$CP" com.nova.agent.LogoFlowFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== ShellPermissionFixture (build 31 §SHELL-PERMISSION; this tree as args[1]) ==="
timeout 600 $J -cp "$CP" com.nova.agent.ShellPermissionFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== GatesToPermissionsFixture (build 31 §GATES-TO-PERMISSIONS; this tree as args[1], vc227 base of record as args[2] (vc225 before-tree deleted)) ==="
timeout 600 $J -cp "$CP" com.nova.agent.GatesToPermissionsFixture "$(mktemp -d)" "$LANE" "$HOME/workspace/nova-vc227/tree" || FAIL=1
echo "=== FaceFixFixture (build 29 leg 3 FACE FIX; this tree as args[1]) ==="
timeout 600 $J -cp "$CP" com.nova.agent.FaceFixFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== FoldTapFixture (build 29 leg 4 FOLD TAP FIX; this tree as args[1]) ==="
timeout 600 $J -cp "$CP" com.nova.agent.FoldTapFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== ConnectionPageFixture (build 29 leg 5 CONNECTION PAGE; this tree as args[1]) ==="
timeout 600 $J -cp "$CP" com.nova.agent.ConnectionPageFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== EmbeddedLinkFixture (build 29 leg 6 EMBEDDED LINKS; this tree as args[1]) ==="
timeout 600 $J -cp "$CP" com.nova.agent.EmbeddedLinkFixture "$(mktemp -d)" "$LANE" || FAIL=1
run GroupChatFixture
run BusSyncFixture
run Vc102LinkFixture
echo "=== TextStreamFixture (build 34 leg 1 TEXT STREAMING; this tree) ==="
timeout 600 $J -cp "$CP" com.nova.agent.TextStreamFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== LiveVoiceFixture (build 34 leg 2 WEBRTC VOICE; this tree) ==="
timeout 600 $J -cp "$CP" com.nova.agent.LiveVoiceFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== ToolDispatchFixture (build 34 leg 3 TOOL DISPATCH; this tree) ==="
timeout 600 $J -cp "$CP" com.nova.agent.ToolDispatchFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== PersistentJobsFixture (build 34 leg 4 PERSISTENT JOBS; this tree) ==="
timeout 600 $J -cp "$CP" com.nova.agent.PersistentJobsFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== LiveCaptureFixture (build 34 leg 5 CAMERA/SCREEN consent; this tree) ==="
timeout 600 $J -cp "$CP" com.nova.agent.LiveCaptureFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== PanelPhoneFixture (build 34 leg 6 §PANEL-PHONE-ICON; this tree) ==="
timeout 600 $J -cp "$CP" com.nova.agent.PanelPhoneFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== CallBothWaysFixture (build 34 leg 7 CALL RECORDS BOTH WAYS; this tree) ==="
timeout 600 $J -cp "$CP" com.nova.agent.CallBothWaysFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== CallSettingsFixture (build 34 leg 6 call settings modes; this tree) ==="
timeout 600 $J -cp "$CP" com.nova.agent.CallSettingsFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== MasterBootFixture ==="
timeout 600 $J -cp "$CP" com.nova.agent.MasterBootFixture "$(mktemp -d)" "$LANE" "$HOME/workspace/your_files/Nova-Master-Heart-and-Knowledge-Record.md" || FAIL=1

if [ $FAIL -eq 0 ]; then
  echo "VC215 LANE RUNNER: ALL PASS"
else
  echo "VC215 LANE RUNNER: FAILURES PRESENT"
  exit 1
fi
