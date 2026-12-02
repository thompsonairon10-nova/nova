#!/bin/bash
# verify-grudges-vc68.sh — P4 GRUDGE GATE, passing half (phone
# line; pattern: nova-ide-pc app/test/battery/verify-grudges.mjs,
# S9-REPORT.md §4). Reads GRUDGES-VC68.md + the battery's
# battery-results.json: every grudge of record (## P<n> entry)
# must name a gate key, and that key must be present in the
# battery results AND green. An unmapped, missing (NOT RUN) or
# red gate FAILS the gate (exit 1) — a build does not freeze
# over it (P4; NO BUILD ON RED).
#
# Run as the FINAL step of tests/run-fixtures-parity.sh, after
# battery-results.json is written (see INTEGRATION.md). It is
# also runnable standalone against any results file.
#
# Usage: verify-grudges-vc68.sh [grudges-file] [results-file]
#   defaults: GRUDGES-VC68.md beside the landed script's lane
#   root (argument supplied by the battery; standalone default
#   below assumes the vc68 lane layout), and
#   $HOME/workspace/nova-vc71/tree/tests/out/battery-results.json
set -u
GRUDGES=${1:-$HOME/workspace/nova-vc69/GRUDGES-VC68.md}
RESULTS=${2:-$HOME/workspace/nova-vc71/tree/tests/out/battery-results.json}

if [ ! -f "$GRUDGES" ]; then
  echo "GRUDGE GATE FAIL — GRUDGES-VC68.md not found at $GRUDGES" >&2
  echo "GRUDGE GATE: FREEZE BLOCKED" >&2
  exit 1
fi

# Extract "P<n> heading|gate-key" pairs (key empty when unmapped).
PAIRS=$(awk '
  /^## P[0-9]+ / { head=$0; sub(/^## /, "", head); getline_rest=1; print head "|" ""; next }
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
  if [ -z "$KEY" ]; then
    echo "GRUDGE GATE FAIL — $HEAD: no gate mapping (unmapped grudge)" >&2
    FAILED=$((FAILED + 1))
    continue
  fi
  if [ ! -f "$RESULTS" ]; then
    echo "GRUDGE GATE FAIL — $HEAD: gate '$KEY' NOT RUN (no battery-results.json at $RESULTS)" >&2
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
    green) echo "GRUDGE GATE PASS — $HEAD -> $KEY (green)" ;;
    missing)
      echo "GRUDGE GATE FAIL — $HEAD: gate '$KEY' NOT RUN in this battery" >&2
      FAILED=$((FAILED + 1)) ;;
    red)
      echo "GRUDGE GATE FAIL — $HEAD: gate '$KEY' is RED in this battery" >&2
      FAILED=$((FAILED + 1)) ;;
    *)
      echo "GRUDGE GATE FAIL — $HEAD: battery-results.json unreadable at $RESULTS" >&2
      FAILED=$((FAILED + 1)) ;;
  esac
done <<EOF
$PAIRS
EOF

if [ "$FAILED" != "0" ]; then
  echo "GRUDGE GATE: $FAILED grudge(s) unmapped or failing — FREEZE BLOCKED" >&2
  exit 1
fi
echo "GRUDGE GATE: all $COUNT grudges mapped to passing gates"
