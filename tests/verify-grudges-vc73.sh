#!/bin/bash
# verify-grudges-vc73.sh — GRUDGE GATE, vc73 semantics (Goldfish
# F-9). Reads GRUDGES-VC73.md + the battery's battery-results.json
# and derives exactly one state word per grudge:
#
#   CHECKED-PASS — the past failure was CHECKED against a passing
#                  gate; it says nothing about whether the feature
#                  works on a device.
#   CHECKED-FAIL — the mapped gate ran in this battery and was red.
#   UNMAPPED     — the grudge names no gate, its gate key lacks
#                  the mandatory -check suffix, or its gate did
#                  not run in this battery (no result recorded).
#
# CHECKED-FAIL and UNMAPPED both FAIL the gate (exit 1) — a build
# does not freeze over either (NO BUILD ON RED; same strictness
# as vc68's verify-grudges-vc68.sh — vc73 relabels the semantics,
# it does not relax them).
#
# Battery-results keys MUST carry the -check suffix
# (e.g. vc66-eb-check) so a fixture result can never be read as a
# feature verdict. A key without the suffix is UNMAPPED here even
# if a same-stem key exists in the results.
#
# Run as the FINAL step of tests/run-fixtures-parity.sh, after
# battery-results.json is written. Also runnable standalone
# against any results file.
#
# Usage: verify-grudges-vc73.sh [grudges-file] [results-file]
#   defaults: GRUDGES-VC73.md at the vc73 lane root, and
#   $HOME/workspace/nova-vc73/tree/tests/out/battery-results.json
set -u
GRUDGES=${1:-$HOME/workspace/nova-vc73/GRUDGES-VC73.md}
RESULTS=${2:-$HOME/workspace/nova-vc73/tree/tests/out/battery-results.json}

if [ ! -f "$GRUDGES" ]; then
  echo "GRUDGE GATE FAIL — GRUDGES-VC73.md not found at $GRUDGES" >&2
  echo "GRUDGE GATE: FREEZE BLOCKED" >&2
  exit 1
fi

echo "GRUDGE GATE SEMANTICS — CHECKED-PASS means the past failure was CHECKED against a passing gate; it says nothing about whether the feature works on a device."

# Extract "P<n> heading|gate-key" pairs (key empty when unmapped).
# vc73 addition: a gate line reading "gate: RETIRED :: ..." is a
# RECORDED RETIREMENT under the 2026-11-18 owner orders (the
# grudge's subject system was removed by order; the retirement
# and its order are written in GRUDGES-VC73.md itself). It pairs
# as key RETIRED and is reported, never failed as UNMAPPED.
PAIRS=$(awk '
  /^## P[0-9]+ / { head=$0; sub(/^## /, "", head); print head "|" ""; next }
  /^(- )?gate:[[:space:]]*RETIRED[[:space:]]*::/ { print "GATE|RETIRED"; next }
  /^(- )?gate:[[:space:]]*[a-z0-9-]+[[:space:]]*::/ {
    line=$0; sub(/^(- )?gate:[[:space:]]*/, "", line); sub(/[[:space:]]*::.*/, "", line);
    print "GATE|" line
  }
' "$GRUDGES" | awk -F'|' '
  /\|$/ { head=$1; key=""; have=1; next }
  /^GATE\|/ { if (have) { print head "|" $2; have=0 } }
  END { if (have) print head "|" }
')

COUNT=$(printf '%s\n' "$PAIRS" | grep -c '|' || true)
if [ "$COUNT" = "0" ]; then
  echo "GRUDGE GATE FAIL — no grudge entries (## P<n>) found in $GRUDGES" >&2
  echo "GRUDGE GATE: FREEZE BLOCKED" >&2
  exit 1
fi

FAILED=0
while IFS='|' read -r HEAD KEY; do
  [ -n "$HEAD" ] || continue
  if [ "$KEY" = "RETIRED" ]; then
    echo "GRUDGE $HEAD: RETIRED — recorded in GRUDGES-VC73.md under the 2026-11-18 owner orders"
    continue
  fi
  if [ -z "$KEY" ]; then
    echo "GRUDGE $HEAD: UNMAPPED — no gate mapping" >&2
    FAILED=$((FAILED + 1))
    continue
  fi
  case "$KEY" in
    *-check) ;;
    *)
      echo "GRUDGE $HEAD: UNMAPPED — gate key '$KEY' lacks the mandatory -check suffix (vc73 semantics)" >&2
      FAILED=$((FAILED + 1))
      continue ;;
  esac
  if [ ! -f "$RESULTS" ]; then
    echo "GRUDGE $HEAD: UNMAPPED — gate '$KEY' did not run (no battery-results.json at $RESULTS)" >&2
    FAILED=$((FAILED + 1))
    continue
  fi
  STATE=$(python3 -c '
import json, sys
try:
    d = json.load(open(sys.argv[1]))
except Exception:
    print("unreadable"); sys.exit(0)
s = (d.get("suites") or {}).get(sys.argv[2])
if s is None: print("missing")
elif s.get("ok"): print("green")
else: print("red")
' "$RESULTS" "$KEY")
  case "$STATE" in
    green) echo "GRUDGE $HEAD: CHECKED-PASS — $KEY" ;;
    missing)
      echo "GRUDGE $HEAD: UNMAPPED — gate '$KEY' did not run in this battery" >&2
      FAILED=$((FAILED + 1)) ;;
    red)
      echo "GRUDGE $HEAD: CHECKED-FAIL — gate '$KEY' is red in this battery" >&2
      FAILED=$((FAILED + 1)) ;;
    *)
      echo "GRUDGE $HEAD: UNMAPPED — battery-results.json unreadable at $RESULTS" >&2
      FAILED=$((FAILED + 1)) ;;
  esac
done <<EOF
$PAIRS
EOF

if [ "$FAILED" != "0" ]; then
  echo "GRUDGE GATE: $FAILED grudge(s) CHECKED-FAIL or UNMAPPED — FREEZE BLOCKED" >&2
  exit 1
fi
echo "GRUDGE GATE: all $COUNT grudges CHECKED-PASS or RETIRED (recorded)"
