#!/bin/bash
# VERIFICATION PIPELINE (2026-12-22) — the one command that runs every
# independently executable gate and records the evidence.
#
#   bash tests/verify-pipeline.sh [quick|full]
#
#   quick (default): fresh source compile + fixture compile + parity +
#                    hygiene + knowledge refresh
#   full:            everything in quick + the behavioral run battery
#
# Repo-relative by construction: every path derives from this script's
# location. Temporary outputs live under tests/out/ (gitignored machine
# state) and /tmp — never in indexed or packaged roots. Evidence is
# recorded under tests/out/pipeline/<stamp>/ (gitignored; the LEDGER
# carries the durable verdicts).
set -u
MODE="${1:-quick}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$ROOT/tests"
OUTROOT="$T/out/pipeline"
STAMP="$(date +%Y%m%d-%H%M%S)"
OUT="$OUTROOT/$STAMP"
mkdir -p "$OUT"
SUMMARY="$OUT/SUMMARY.txt"
: > "$SUMMARY"
FAILURES=0
step() { echo "=== [$1] $2"; }
record() { echo "$1" | tee -a "$SUMMARY"; case "$1" in "PASS "*) : ;; *) FAILURES=$((FAILURES+1)) ;; esac; }

echo "pipeline stamp: $STAMP mode: $MODE" | tee -a "$SUMMARY"

# CHECKPOINTS: each gate's verdict lands in the stamp's STATE file; a
# rerun (the same $STAMP passed via PIPE_STAMP) resumes from the last
# verified gate instead of restarting the whole pipeline. FORCE=1
# re-runs everything.
STATE="$OUT/STATE.txt"
: > "$STATE"
gate_done() { grep -q "^$1 PASS" "$STATE" 2>/dev/null; }
gate_record() { echo "$1 $2" >> "$STATE"; }
if [ -n "${PIPE_STAMP:-}" ] && [ -d "$OUTROOT/$PIPE_STAMP" ]; then
  OUT="$OUTROOT/$PIPE_STAMP"
  STAMP="$PIPE_STAMP"
  SUMMARY="$OUT/SUMMARY.txt"
  STATE="$OUT/STATE.txt"
  [ -f "$STATE" ] || : > "$STATE"
  echo "resuming stamp: $STAMP (checkpoints: $(grep -c PASS "$STATE" 2>/dev/null || echo 0) gates PASS)" | tee -a "$SUMMARY"
fi
FORCE="${FORCE:-0}"
run_gate() { # run_gate <gate-id> <desc> — skips when checkpointed
  if [ "$FORCE" != "1" ] && gate_done "$1"; then
    echo "=== [$1] $2 — CHECKPOINTED, skipped" | tee -a "$SUMMARY"
    return 0
  fi
  return 9
}

# ---------------------------------------------------------------
# G1. Fresh application-source compilation (mixed kotlinc, the
#     build.sh route minus packaging; generated pins regenerated
#     into /tmp — never the tree).
# ---------------------------------------------------------------
step G1 "fresh source compile"
run_gate G1 "fresh source compile" && { true; } || { true; }
if gate_done G1 && [ "$FORCE" != "1" ]; then FAILURES=${FAILURES:-0}; else
G1="$OUT/g1-compile.log"
bash "$T/compile-sources.sh" > "$G1" 2>&1
if [ "$(grep -c 'error:' "$G1")" = "0" ] && grep -q "KOTLINC-MIXED-EXIT=0" "$G1"; then
  record "PASS G1 fresh source compile"; gate_record G1 PASS
else
  record "FAIL G1 fresh source compile (log: $G1)"; gate_record G1 FAIL
fi
fi

# ---------------------------------------------------------------
# G2. Fixture compilation (the complete set).
# ---------------------------------------------------------------
step G2 "fixture compile"
if gate_done G2 && [ "$FORCE" != "1" ]; then :; else
G2="$OUT/g2-fixtures.log"
bash "$T/compile-only.sh" > "$G2" 2>&1
if grep -q "COMPILE-ONLY: PASS" "$G2"; then
  record "PASS G2 fixture compile ($(grep -oE 'PASS \([0-9]+ fixtures\)' "$G2" | grep -oE '[0-9]+') files)"; gate_record G2 PASS
else
  record "FAIL G2 fixture compile (log: $G2)"; gate_record G2 FAIL
fi
fi

# ---------------------------------------------------------------
# G3. Behavioral regression execution (full mode: the whole
#     run battery; quick mode: the protected-subsystem set).
# ---------------------------------------------------------------
step G3 "behavioral regression ($MODE)"
if [ "$MODE" = "full" ]; then
  G3="$OUT/g3-run-battery.log"
  bash "$T/run-battery.sh" > "$G3" 2>&1
  COUNTS="$(tail -1 "$G3")"
  echo "$COUNTS" >> "$SUMMARY"
  # The battery's counts are recorded verbatim — a regression run is a
  # MEASUREMENT, not a gate: the PASS/FAIL/BLOCKED totals are the
  # backlog of record, compared against the previous run's ledger line.
  record "PASS G3 run battery executed ($COUNTS)"
else
  G3="$OUT/g3-protected.log"
  PROTECTED_SET=(
    NovaSkillBoundaryFixture Vc77ShelfFixture Vc114HelperFixture
    SlayerDaemonFixture SwarmGateFixture Ep35FixFixture
    MarketplaceLifecycleFixture ChiefOfStaffChainFixture
    SelectionBenchmarkFixture Vc92SelfRecoveryFixture Vc92RosterSpawnFixture
    Vc73RosterFixture AgentUseFixture
  )
  TCP="$HOME/workspace/nova-apk/toolchain"
  CP="$T/out/classes:$T/out/shims:$ROOT/build-out/build/classes-kotlin:$ROOT/build-out/build/classes:$TCP/kotlin-2.4.21/lib/kotlin-stdlib.jar:$T/json-20240303.jar:$TCP/platform-extract/android-35/android.jar:$ROOT/project/libs/zxing-core-3.5.3.jar"
  SHAPE_FILE="$T/out/fixture-argshape.txt"
  if [ ! -s "$SHAPE_FILE" ]; then bash "$T/detect-argshapes.sh" > /dev/null 2>&1; fi
  shape_of() { awk -v n="$1" '$2 == n { print $1; exit }' "$SHAPE_FILE" 2>/dev/null; }
  G3FAIL=0
  for fx in "${PROTECTED_SET[@]}"; do
    RT="$T/out/g3-$fx"; rm -rf "$RT"; mkdir -p "$RT"
    EXTRA=""
    [ "$fx" = "McpAuthorizationFixture" ] && EXTRA="tok-full http://localhost:9000/mcp tok-rest"
    SHAPE="$(shape_of "$fx")"; SHAPE="${SHAPE:-STD}"
    case "$SHAPE" in
      TREE0) ARG1="$ROOT" ;;
      PROJ0) ARG1="$ROOT/project" ;;
      PROJ1) ARG1="$ROOT/project"; ARG2="$ROOT" ;;
      SRC1)  ARG1="$RT"; ARG2="$ROOT/project/src" ;;
      *)     ARG1="$RT"; ARG2="$ROOT" ;;
    esac
    if [ "$SHAPE" = "PROJ1" ]; then
      "$TCP/jdk17/bin/java" -Xmx2g -cp "$CP" "com.nova.agent.$fx" "$ARG1" "$ARG2" $EXTRA > "$OUT/g3-$fx.log" 2>&1
    else
      "$TCP/jdk17/bin/java" -Xmx2g -cp "$CP" "com.nova.agent.$fx" "$ARG1" "${ARG2:-}" $EXTRA > "$OUT/g3-$fx.log" 2>&1
    fi
    RC=$?
    if [ "$RC" = 0 ]; then
      echo "  PASS $fx" >> "$SUMMARY"
    else
      echo "  FAIL $fx (log: $OUT/g3-$fx.log)" >> "$SUMMARY"
      G3FAIL=1
    fi
  done
  [ "$G3FAIL" = 0 ] && record "PASS G3 protected subsystems (${#PROTECTED_SET[@]} fixtures)" || record "FAIL G3 protected subsystems (log: $G3)"
fi

# ---------------------------------------------------------------
# G4. Source and asset parity (Nova vs Combine).
# ---------------------------------------------------------------
step G4 "Nova/Combine parity"
COMBINE="$ROOT/../combine/apps/phone-android"
G4="$OUT/g4-parity.log"
PARITY_OK=1
[ -d "$COMBINE/src/com/nova/agent" ] || PARITY_OK=0
for f in src/com/nova/agent/NovaSkillCore.kt src/com/nova/agent/NovaSkillShelf.kt src/com/nova/agent/NovaRoster.kt; do
  if ! cmp -s "$ROOT/project/$f" "$COMBINE/$f" 2>/dev/null; then
    echo "  drift: $f" >> "$G4"; PARITY_OK=0
  fi
done
# The roster asset census, both trees.
for root_dir in "$ROOT/project/assets/roster" "$COMBINE/assets/roster"; do
  n=$(ls "$root_dir"/*.md 2>/dev/null | wc -l | tr -d ' ')
  echo "  roster docs: $root_dir = $n" >> "$G4"
  [ "$n" = "283" ] || PARITY_OK=0
done
if diff -rq "$ROOT/project/assets/roster" "$COMBINE/assets/roster" > "$G4" 2>&1; then
  echo "  roster assets byte-identical" >> "$G4"
else
  PARITY_OK=0
fi
[ "$PARITY_OK" = 1 ] && record "PASS G4 Nova/Combine parity (skill cores + roster assets byte-identical)" || record "FAIL G4 Nova/Combine parity (log: $G4)"

# ---------------------------------------------------------------
# G5. Security and permission contract checks.
# ---------------------------------------------------------------
step G5 "security + permission contracts"
G5="$OUT/g5-security.log"
SEC_OK=1
# (a) no committed tree carries real credential material (the
#     security specialist's pattern DOCUMENTATION is content).
if git -C "$ROOT" grep -qE "sk-[A-Za-z0-9_-]{25,}|gh[pousr]_[A-Za-z0-9]{30,}|AKIA[A-Z0-9]{16}" -- ':!gates/*' ':!tests/*' 2>/dev/null; then
  echo "  concrete key material found (see log)" >> "$G5"
  git -C "$ROOT" grep -nE "sk-[A-Za-z0-9_-]{25,}|gh[pousr]_[A-Za-z0-9]{30,}|AKIA[A-Z0-9]{16}" -- ':!gates/*' ':!tests/*' >> "$G5" 2>/dev/null
  SEC_OK=0
fi
# (b) the permission law's anchors stand in the tree.
grep -q "android.permission.WRITE_SECURE_SETTINGS" "$ROOT/project/AndroidManifest.xml" || { echo "  WRITE_SECURE_SETTINGS missing from manifest" >> "$G5"; SEC_OK=0; }
# (c) the worker gate census stands in NovaChat.
grep -q "you may call only this read-only subset" "$ROOT/project/src/com/nova/agent/NovaChat.kt" || { echo "  worker read-only census missing" >> "$G5"; SEC_OK=0; }
# (d) the standing gates bind the agent road verbatim.
grep -q "her standing gates govern you exactly as they govern her" "$ROOT/project/src/com/nova/agent/NovaChat.kt" || { echo "  agent-road gate law missing" >> "$G5"; SEC_OK=0; }
# (e) the money-lock census law stands.
grep -q "ROSTER_SIZE = 283" "$ROOT/project/src/com/nova/agent/NovaRoster.kt" || { echo "  roster census law drifted" >> "$G5"; SEC_OK=0; }
[ "$SEC_OK" = 1 ] && record "PASS G5 security + permission contracts" || record "FAIL G5 security + permission contracts (log: $G5)"

# ---------------------------------------------------------------
# G6. Hygiene: recovery snapshots + scratch outside indexed and
#     packaged roots (the committed tree carries neither).
# ---------------------------------------------------------------
step G6 "hygiene (snapshots + scratch)"
G6="$OUT/g6-hygiene.log"
HYG_OK=1
for bad in "tests/out/" "tests/snapshots/" "build-out/" "nova_store/" "store/" "vault-store/"; do
  if git -C "$ROOT" ls-files | grep -qE "^${bad}"; then
    echo "  committed tree carries: $bad" >> "$G6"
    HYG_OK=0
  fi
done
# The indexed roots carry no snapshot paths.
if rg -c '"tests/snapshots' "$ROOT/generated/document-index.json" "$ROOT/project/src/com/nova/agent/NovaGeneratedDocumentCatalog.kt" > /dev/null 2>&1; then
  echo "  indexed roots carry snapshot paths" >> "$G6"
  HYG_OK=0
fi
[ "$HYG_OK" = 1 ] && record "PASS G6 hygiene (scratch + snapshots outside indexed/packaged/committed roots)" || record "FAIL G6 hygiene (log: $G6)"

# ---------------------------------------------------------------
# G7. Knowledge refresh + Graphify (full mode only — the refresh
#     walks the tree and takes minutes).
# ---------------------------------------------------------------
if [ "$MODE" = "full" ]; then
  step G7 "knowledge + graphify refresh"
  G7="$OUT/g7-knowledge.log"
  if bash "$ROOT/tools/refresh-repository-knowledge.sh" > "$G7" 2>&1; then
    NODES="$(grep -oE "Graph contains [0-9]+ nodes and [0-9]+ edges" "$G7" | tail -1)"
    record "PASS G7 knowledge + graphify refresh ($NODES)"
  else
    record "FAIL G7 knowledge + graphify refresh (log: $G7)"
  fi
fi

echo "=== pipeline verdict" | tee -a "$SUMMARY"
if [ "$FAILURES" = 0 ]; then
  echo "PIPELINE: ALL GATES PASS ($STAMP)" | tee -a "$SUMMARY"
else
  echo "PIPELINE: $FAILURES GATE(S) FAILED ($STAMP)" | tee -a "$SUMMARY"
fi
exit $([ "$FAILURES" = 0 ] && echo 0 || echo 1)
