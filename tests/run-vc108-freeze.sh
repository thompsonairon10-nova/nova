#!/bin/bash
# vc118-B FREEZE BATTERY (2026-11-21): derived from the vc125 freeze
# runner (run-fixtures-vc125freeze.sh) by path re-point (every
# per-lane path nova-vc125/tree-freeze -> nova-vc118/tree-freeze;
# the GRUDGES-VC75.md lane-root argument -> the vc118 lane root, its
# GRUDGES-VC75.md and DISPOSITIONS.md cmp-identical to vc127's) plus
# the vc118-B registrations: the seven Vc118B fixtures join the
# compile list and their seven suites (vc118b-platform/github/
# plaid/spotify/dropbox/zoom/meta-check) are registered after the
# vc133 suite, carried from tree-b's parity-b runner with their
# comments. No inherited suite, check or expectation added,
# removed or relaxed. The tree it runs against is vc125's frozen
# tree (122/15.5.30) + the vc118-B change set, stamped 123/15.5.31.
# vc127 FREEZE BATTERY (2026-11-20): derived from vc133's freeze runner
# (run-fixtures-vc133.sh) by path re-point only — every per-lane path
# nova-vc133/tree -> nova-vc118/tree-freeze, and the GRUDGES-VC75.md
# lane-root argument -> the vc127 lane root (its GRUDGES-VC75.md and
# DISPOSITIONS.md are cmp-identical to vc133's). No suite, check or
# expectation added, removed or relaxed. The tree it runs against is
# vc133's frozen tree + the vc127 merge (payload v8 + NovaLinux
# packaging road + Track DOC surfaces), stamped 121/15.5.29.
# Host fixture battery for the native parity build.
#
# PARITY-LANE HARNESS NOTE (2026-11-15): the frozen lane's script
# compiled a curated source subset (14 files). The parity tree's
# new cross-references (NovaBrains -> NovaChat.StreamSink /
# NovaFallback, NovaLink -> NovaMonitor, the new workstream files)
# make that subset uncompilable — the subset no longer exists as
# a closed set. This script therefore compiles ONLY the fixture
# sources, against the full production classes build.sh produced
# (build-out/build/classes-kotlin + classes), with the shims
# first on the classpath exactly as the frozen script ordered
# them (the NovaBridge shim shadows the real bridge, Looper /
# Handler / Base64 shims shadow android.jar). The fixture
# assertions themselves are byte-identical to the frozen lane's —
# no check was added, removed, or relaxed. Requires a prior
# build.sh run.
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
T=$HOME/workspace/nova-vc118/tree-freeze/tests
B=$HOME/workspace/nova-vc118/tree-freeze/build-out/build
OUT=$T/out
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

# vc90: CallFixture.kt is RETIRED pre-freeze (owner order 2026-11-18 20:45 EST, Change 3a) — it pinned NovaCallLogic, the in-chat voice call's pure seam, which Change 3a removes root-and-branch; the fixture file is deleted with the surface. Replaced by the vc90 removal census (Vc90RemovalCensusFixture) against the shipped APK.
echo "=== kotlinc fixtures (against the shipped build's classes) ===" 
$J -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$HOME/workspace/nova-vc118/tree-freeze/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/ActSeamsFixture.kt $T/fixtures/AttachFixture.kt $T/fixtures/BatchFixture.kt $T/fixtures/CharterFixture.kt $T/fixtures/ChatMsgFixture.kt $T/fixtures/ChatSeamsFixture.kt $T/fixtures/LayoutFixture.kt $T/fixtures/Lfm3Fixture.kt $T/fixtures/LinkifyFixture.kt $T/fixtures/LocationFixture.kt $T/fixtures/LoginFixture.kt $T/fixtures/MemoryFixture.kt $T/fixtures/NotifyFixture.kt $T/fixtures/NotifyInFixture.kt $T/fixtures/NovaCalendarFixture.kt $T/fixtures/PanelFixture.kt $T/fixtures/RoleFixture.kt $T/fixtures/SelfHealFixture.kt $T/fixtures/StarFixture.kt $T/fixtures/StepsFixture.kt $T/fixtures/ThemeFixture.kt $T/fixtures/ThinkingFixture.kt $T/fixtures/UiFlatFixture.kt $T/fixtures/Vc66InsetsFixture.kt $T/fixtures/Vc66ShellFixture.kt $T/fixtures/Vc66ThemeFixture.kt $T/fixtures/Vc67ChatBarFixture.kt $T/fixtures/Vc67ThemeFixture.kt $T/fixtures/Vc68DueDateFixture.kt $T/fixtures/Vc68WriteBackFixture.kt $T/fixtures/Vc69LegacyFaceFixture.kt $T/fixtures/Vc69RemovalCensusFixture.kt $T/fixtures/Vc69StaleTextFixture.kt $T/fixtures/Vc70StaleTextFixture.kt $T/fixtures/Vc71StaleTextFixture.kt $T/fixtures/Vc73CleanupFixture.kt $T/fixtures/Vc73DimOutFixture.kt $T/fixtures/Vc73LookFixture.kt $T/fixtures/Vc73PanelOutFixture.kt $T/fixtures/Vc73RosterFixture.kt $T/fixtures/Vc73StaleTextFixture.kt $T/fixtures/Vc74FeedsFixture.kt $T/fixtures/Vc75DisplayFixture.kt $T/fixtures/Vc76CronFixture.kt $T/fixtures/Vc77ShelfFixture.kt $T/fixtures/Vc78RemovalCensusFixture.kt $T/fixtures/Vc80SettingsFixture.kt $T/fixtures/Vc81ShellToolFixture.kt $T/fixtures/Vc81TerminalFixture.kt $T/fixtures/Vc83ReminderSuggestFixture.kt $T/fixtures/Vc84SkillsFixture.kt $T/fixtures/Vc85ScrollFixture.kt $T/fixtures/Vc85SettleFixture.kt $T/fixtures/Vc86CredFixture.kt $T/fixtures/Vc86MessengerFixture.kt $T/fixtures/Vc86OfferedFixture.kt $T/fixtures/Vc86PhoneToolsFixture.kt $T/fixtures/WeatherFixture.kt $T/fixtures/Vc87JobCardFixture.kt $T/fixtures/Vc88DisplayFixture.kt $T/fixtures/Vc88AgentMailFixture.kt $T/fixtures/Vc88CronParityFixture.kt $T/fixtures/Vc88CallsTextsFixture.kt $T/fixtures/Vc88CronCasesFixture.kt $T/fixtures/Vc88RelayGateFixture.kt $T/fixtures/Vc88RemovalFixture.kt $T/fixtures/Vc88ThemeFixture.kt $T/fixtures/Vc88PanelTabFixture.kt $T/fixtures/Vc88OpenMenuFixture.kt $T/fixtures/Vc88AssistantFixture.kt $T/fixtures/Vc88PresenceFixture.kt $T/fixtures/Vc88ApprovalCardFixture.kt $T/fixtures/Vc88TabsFixture.kt $T/fixtures/Vc88PendingCardsFixture.kt $T/fixtures/Vc88StopFixture.kt $T/fixtures/Vc88RenderFixture.kt $T/fixtures/Vc88StreamFixture.kt $T/fixtures/Vc88SmartReplyFixture.kt $T/fixtures/Vc88VoiceFixture.kt $T/fixtures/Vc89LocalGuardFixture.kt $T/fixtures/Vc89CatalogFixture.kt $T/fixtures/Vc89PickerFixture.kt $T/fixtures/Vc89ThinkingFadeFixture.kt $T/fixtures/Vc89NotifyIconFixture.kt $T/fixtures/Vc89BriefVoiceFixture.kt $T/fixtures/Vc89StepsEverywhereFixture.kt $T/fixtures/Vc89VoiceFixture.kt $T/fixtures/Vc90SettingsPagesFixture.kt $T/fixtures/Vc90PersonaBlendFixture.kt $T/fixtures/Vc90ChatCompactFixture.kt $T/fixtures/Vc90BuilderNarrationFixture.kt $T/fixtures/Vc90RemovalCensusFixture.kt $T/fixtures/Vc90ThinkingBoxFixture.kt $T/fixtures/Vc91StepsLawFixture.kt $T/fixtures/Vc91RemovalCensusFixture.kt $T/fixtures/Vc92RenderFixture.kt $T/fixtures/Vc92BehaviourFixture.kt $T/fixtures/Vc92DocsCensusFixture.kt $T/fixtures/Vc92SelfWatchFixture.kt $T/fixtures/Vc92SelfRecoveryFixture.kt $T/fixtures/Vc92SkillsFixture.kt $T/fixtures/Vc92LaneHFixture.kt $T/fixtures/Vc92RosterSpawnFixture.kt $T/fixtures/Vc92WebVoiceFixture.kt $T/fixtures/Vc93PanelLifecycleFixture.kt $T/fixtures/Vc93UiFixture.kt $T/fixtures/Vc94Fixture.kt $T/fixtures/Vc94Defect3Fixture.kt $T/fixtures/Vc94PickerFixture.kt $T/fixtures/Vc94LocalPersonalityFixture.kt $T/fixtures/Vc94ScrollFixture.kt $T/fixtures/Vc94BranchFixture.kt $T/fixtures/Vc94HerPageFixture.kt $T/fixtures/Vc94ConnectorsFixture.kt $T/fixtures/Vc94VoicesFixture.kt $T/fixtures/Vc94FeedsFixture.kt $T/fixtures/Vc96ScrollFixture.kt $T/fixtures/Vc96PanelGlowFixture.kt $T/fixtures/Vc96SelfHealFixture.kt $T/fixtures/Vc96PanelLayoutFixture.kt $T/fixtures/Vc96NativeLibsFixture.kt $T/fixtures/Vc97JournalFixture.kt $T/fixtures/Vc97SnapshotFixture.kt $T/fixtures/Vc97ArchiveFixture.kt $T/fixtures/Vc97RetrievalFixture.kt $T/fixtures/Vc97ChatSummaryFixture.kt $T/fixtures/Vc98NoMuseDocsFixture.kt $T/fixtures/Vc98DiagnoseFixture.kt $T/fixtures/Vc98BuildLoopFixture.kt $T/fixtures/Vc98ChatExportWireFixture.kt $T/fixtures/Vc99ThemeFixture.kt $T/fixtures/Vc99ThemeCensusFixture.kt $T/fixtures/Vc101RouterFixture.kt $T/fixtures/Vc102LinkFixture.kt $T/fixtures/Vc102ScopeCFixture.kt $T/fixtures/Vc103ToggleFixture.kt $T/fixtures/Vc104ChatTerminalFixture.kt $T/fixtures/Vc105FadeFixture.kt $T/fixtures/Vc106PivotFixture.kt $T/fixtures/Vc107LinuxFixture.kt $T/fixtures/Vc107RemovalFixture.kt $T/fixtures/Vc107TargetFixture.kt $T/fixtures/Vc108PermanentBudgetFixture.kt $T/fixtures/Vc108SessionSearchFixture.kt $T/fixtures/Vc108ToolPruneFixture.kt $T/fixtures/Vc108FoldCountFixture.kt $T/fixtures/Vc108ToolLoadingFixture.kt $T/fixtures/Vc114HelperFixture.kt $T/fixtures/Vc112StepsFixture.kt $T/fixtures/Vc112LinuxSetupFixture.kt $T/fixtures/Vc109ImageFixture.kt $T/fixtures/Vc118StartFixture.kt $T/fixtures/Vc118PickerFixture.kt $T/fixtures/Vc118CreatorFixture.kt $T/fixtures/Vc118KeysFixture.kt $T/fixtures/Vc118MailFixture.kt $T/fixtures/Vc128ChatEditFixture.kt $T/fixtures/Vc129BookFixture.kt $T/fixtures/Vc133BriefingRemovalFixture.kt $T/fixtures/Vc118BPlatformFixture.kt $T/fixtures/Vc118BGithubFixture.kt $T/fixtures/Vc118BPlaidFixture.kt $T/fixtures/Vc118BSpotifyFixture.kt $T/fixtures/Vc118BDropboxFixture.kt $T/fixtures/Vc118BZoomFixture.kt $T/fixtures/Vc118BMetaFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$HOME/workspace/nova-vc118/tree-freeze/project/libs/zxing-core-3.5.3.jar"
# vc68 P4: machine-readable suite results for the named freeze gates.
RESULTS="$OUT/battery-results.json"
RESULTS_TMP="$OUT/.battery-results.tmp"; : > "$RESULTS_TMP"
record_suite() { printf '"%s": {"ok": %s},\n' "$1" "$([ "$2" = "0" ] && echo true || echo false)" >> "$RESULTS_TMP"; }
run_suite() { local key=$1; shift; if timeout 180 "$@"; then record_suite "$key" 0; else record_suite "$key" 1; FAIL=1; fi; }
OUT=$T/out
CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$HOME/workspace/nova-vc118/tree-freeze/project/libs/zxing-core-3.5.3.jar"
echo "=== Vc108 standalone (freeze measurement) ==="
timeout 600 $J -cp "$CP" com.nova.agent.Vc108ToolLoadingFixture "$(mktemp -d)" "$HOME/workspace/nova-vc118/tree-freeze"
echo "VC108 EXIT: $?"