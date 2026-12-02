#!/bin/bash
# vc83 battery: retargeted from the vc73 lane's
# run-fixtures-parity.sh (paths vc73 → vc83; APK arguments point
# at this build's signed FINAL, ~/workspace/Nova-v15.4.6.apk —
# this lane's build.sh stages no tree/build copy). Two suites
# are NEW (vc83-calendar-check, vc83-reminder-suggest-check);
# NotifyFixture and NotifyInFixture carry vc83's pre-freeze
# gate-expectation corrections (owner laws 2026-11-18, listed
# in FENCE-RECORD-VC83). The grudge register of record stays
# the base's (~/workspace/nova-vc73/GRUDGES-VC73.md) — vc83
# amends no grudge.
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
T=$HOME/workspace/nova-vc83/tree/tests
B=$HOME/workspace/nova-vc83/tree/build-out/build
OUT=$T/out
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc fixtures (against the shipped build's classes) ==="
$J -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar" \
  -d "$OUT/classes" \
  $T/fixtures/StepsFixture.kt $T/fixtures/PanelFixture.kt $T/fixtures/ThemeFixture.kt $T/fixtures/LoginFixture.kt $T/fixtures/ChatMsgFixture.kt $T/fixtures/AttachFixture.kt $T/fixtures/SelfKnowFixture.kt $T/fixtures/SelfHealFixture.kt $T/fixtures/ActSeamsFixture.kt $T/fixtures/ChatSeamsFixture.kt $T/fixtures/Vc69RemovalCensusFixture.kt $T/fixtures/CallFixture.kt $T/fixtures/NotifyFixture.kt $T/fixtures/MemoryFixture.kt $T/fixtures/Vc68WriteBackFixture.kt $T/fixtures/RoleFixture.kt $T/fixtures/BatchFixture.kt $T/fixtures/NotifyInFixture.kt $T/fixtures/LinkifyFixture.kt $T/fixtures/LayoutFixture.kt $T/fixtures/StarFixture.kt $T/fixtures/ThinkingFixture.kt $T/fixtures/UiFlatFixture.kt $T/fixtures/Lfm3Fixture.kt $T/fixtures/Vc66InsetsFixture.kt $T/fixtures/Vc66ThemeFixture.kt $T/fixtures/Vc66ShellFixture.kt $T/fixtures/LocationFixture.kt $T/fixtures/BriefingFixture.kt $T/fixtures/Vc68LegacyFixture.kt $T/fixtures/Vc67ThemeFixture.kt $T/fixtures/Vc67ChatBarFixture.kt $T/fixtures/WeatherFixture.kt $T/fixtures/Vc73CleanupFixture.kt $T/fixtures/CharterFixture.kt $T/fixtures/Vc68DueDateFixture.kt $T/fixtures/Vc69LegacyFaceFixture.kt $T/fixtures/Vc73TermuxFixture.kt $T/fixtures/Vc73RosterFixture.kt $T/fixtures/Vc73LookFixture.kt $T/fixtures/Vc73DimOutFixture.kt $T/fixtures/Vc73PanelOutFixture.kt $T/fixtures/Vc73SettingsOutFixture.kt $T/fixtures/Vc73TerminalUprightFixture.kt $T/fixtures/Vc73StaleTextFixture.kt $T/fixtures/NovaCalendarFixture.kt $T/fixtures/Vc83ReminderSuggestFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar"
# vc68 P4: machine-readable suite results for the named freeze gates.
RESULTS="$OUT/battery-results.json"
RESULTS_TMP="$OUT/.battery-results.tmp"; : > "$RESULTS_TMP"
record_suite() { printf '"%s": {"ok": %s},\n' "$1" "$([ "$2" = "0" ] && echo true || echo false)" >> "$RESULTS_TMP"; }
run_suite() { local key=$1; shift; if timeout 180 "$@"; then record_suite "$key" 0; else record_suite "$key" 1; FAIL=1; fi; }

timeout 180 $J -cp "$CP" com.nova.agent.StepsFixture || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.ThinkingFixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree" || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.PanelFixture "$(mktemp -d)" || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.ThemeFixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree" || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.UiFlatFixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree" || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.LayoutFixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree" || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.StarFixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree" || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.LoginFixture "$(mktemp -d)" || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.ChatMsgFixture "$(mktemp -d)" || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.AttachFixture "$(mktemp -d "$HOME/workspace/nova-vc83/tree/build-out/fx.XXXXXX")" "$HOME/workspace/Nova-v15.4.6.apk" "$TC/build-tools-35/android-15/aapt2" || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.SelfKnowFixture "$HOME/workspace/nova-vc83/tree" || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.SelfHealFixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree/project/src" || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.ActSeamsFixture "$HOME/workspace/nova-vc83/tree" || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.Vc69RemovalCensusFixture "$HOME/workspace/Nova-v15.4.6.apk" || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.ChatSeamsFixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree" || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.CallFixture || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.NotifyFixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree" || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.MemoryFixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree/project/src" || FAIL=1
run_suite vc68-writeback-check $J -cp "$CP" com.nova.agent.Vc68WriteBackFixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree/project/src"
timeout 180 $J -cp "$CP" com.nova.agent.RoleFixture || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.BatchFixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree" || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.NotifyInFixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree" || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.LinkifyFixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree" || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.Lfm3Fixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree" || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.Vc66InsetsFixture "$HOME/workspace/nova-vc83/tree/project/src" || FAIL=1
# vc73 (owner order 2026-11-18): the EB suites (vc66-eb-check,
# vc71-eb-check, vc72-eb-check) are RETIRED with the emergency
# builder — their fixtures are deleted and grudges P3/P9/P10
# are retired in GRUDGES-VC73.md. No EB suite is recorded.
timeout 180 $J -cp "$CP" com.nova.agent.Vc66ThemeFixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree" || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.Vc67ThemeFixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree" || FAIL=1
run_suite vc67-chatbar-check $J -cp "$CP" com.nova.agent.Vc67ChatBarFixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree"
timeout 180 $J -cp "$CP" com.nova.agent.Vc66ShellFixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree" || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.LocationFixture "$HOME/workspace/nova-vc83/tree/project" || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.BriefingFixture "$HOME/workspace/nova-vc83/tree/project" || FAIL=1
# vc73 Amendment 12: vc71-glass-check RETIRED with the glass finish (Amendment 8 standard look) — Vc71GlassFixture deleted; the flat successor pins live in Vc73LookFixture (vc73-look-check).
# vc73 Amendment 12: vc66-preview-check RETIRED with the preview panel (Amendment 9) — Vc66PreviewFixture deleted; grudge P4's gate re-mapped in GRUDGES-VC73.md.
run_suite vc68-legacy-check $J -cp "$CP" com.nova.agent.Vc68LegacyFixture "$HOME/workspace/nova-vc83/tree/tests/legacy-samples"
timeout 180 $J -cp "$CP" com.nova.agent.WeatherFixture "$T/openmeteo-live-sample-us.json" "$T/openmeteo-live-sample-metric.json" || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.CharterFixture "$HOME/workspace/nova-vc83/tree" || FAIL=1
timeout 180 $J -cp "$CP" com.nova.agent.Vc73CleanupFixture "$(mktemp -d)" || FAIL=1
run_suite vc73-termux-check $J -cp "$CP" com.nova.agent.Vc73TermuxFixture all "$HOME/workspace/nova-vc83"
run_suite vc73-roster-check $J -cp "$CP" com.nova.agent.Vc73RosterFixture "$HOME/workspace/nova-vc83/tree/project"
run_suite vc73-look-check $J -cp "$CP" com.nova.agent.Vc73LookFixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree"
run_suite vc73-dimout-check $J -cp "$CP" com.nova.agent.Vc73DimOutFixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree"
run_suite vc73-panelout-check $J -cp "$CP" com.nova.agent.Vc73PanelOutFixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree"
run_suite vc73-settingsout-check $J -cp "$CP" com.nova.agent.Vc73SettingsOutFixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree"
run_suite vc73-terminalupright-check $J -cp "$CP" com.nova.agent.Vc73TerminalUprightFixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree"
run_suite stale-text-check $J -cp "$CP" com.nova.agent.Vc73StaleTextFixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree"
timeout 180 $J -cp "$CP" com.nova.agent.Vc68DueDateFixture "$HOME/workspace/nova-vc83/tree/project" || FAIL=1
# vc83 (ASSISTANT DUTIES): the two new suites — her own calendar's
# pure core, and the reminder source/planner/law-placement pins.
run_suite vc83-calendar-check $J -cp "$CP" com.nova.agent.NovaCalendarFixture "$HOME/workspace/nova-vc83/tree"
run_suite vc83-reminder-suggest-check $J -cp "$CP" com.nova.agent.Vc83ReminderSuggestFixture "$(mktemp -d)" "$HOME/workspace/nova-vc83/tree"
# vc73: stale-text-check is carried by the Vc73 successor fixture (Vc73StaleTextFixture, registered with the vc73 suites below) — grudge P8's gate, see GRUDGES-VC73.md.
FXTMP="$HOME/workspace/nova-vc83/tree/build-out/fx-legacyface"; mkdir -p "$FXTMP"
timeout 300 $J -cp "$CP" com.nova.agent.Vc69LegacyFaceFixture "$FXTMP" "$HOME/workspace/nova-vc83/tree" "$HOME/workspace/Nova-v15.4.6.apk" "$TC/build-tools-35/android-15/aapt2" || FAIL=1

# vc73: the LinkFixture section runs (ws/pairing/contract/protocol/ttl/store/vault) are retired with the link layer.

# vc69 T7 (Goldfish F-1/F-2/F-6): shipped-file census gates, recorded
# like every other gated suite. They inspect the APK build.sh produced
# (build/Nova-parity-dev.apk) — claims ABOUT the shipped file.
APK="$HOME/workspace/Nova-v15.4.6.apk"
AAPT="$TC/build-tools-35/android-15/aapt"
# vc73: tunnel-presence-check is RETIRED with the tunnel
# (owner order 2026-11-18) — no suite is recorded for it.
ABS_FAIL=0
unzip -p "$APK" 'classes*.dex' 2>/dev/null | grep -a -q "Lcom/nova/agent/IslandStore;" && ABS_FAIL=1
unzip -p "$APK" 'classes*.dex' 2>/dev/null | grep -a -q "Lcom/nova/agent/PillIsland;" && ABS_FAIL=1
unzip -p "$APK" assets/index.html 2>/dev/null | grep -q "FEED-01" && ABS_FAIL=1
unzip -p "$APK" assets/index.html 2>/dev/null | grep -q "feedHash" && ABS_FAIL=1
record_suite island-feed-absence-check $ABS_FAIL; [ "$ABS_FAIL" = "0" ] || FAIL=1
# vc73: eb-needed-census-check and eb-asset-needed-census-check
# are RETIRED with the emergency builder (grudge P9 retired in
# GRUDGES-VC73.md). The LIB-scope needed census itself still
# runs as a plain build gate inside build.sh for the remaining
# .so set; the asset payload it extended over no longer ships.
{ printf '{\n"build": "vc83",\n"suites": {\n'; sed '$ s/,$//' "$RESULTS_TMP"; printf '}\n}\n'; } > "$RESULTS"
bash "$T/verify-grudges-vc73.sh" "$HOME/workspace/nova-vc73/GRUDGES-VC73.md" "$RESULTS" || FAIL=1
if [ "$FAIL" = "0" ]; then echo "FIXTURES: ALL PASS"; else echo "FIXTURES: FAILURES PRESENT"; exit 1; fi
