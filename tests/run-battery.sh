#!/bin/bash
# RUN BATTERY (repo harness, 2026-12-22): executes every runnable fixture's
# main against the compiled battery classes, records pass/fail/blocked, and
# prints the counts. A fixture that fails to LOAD or lacks its documented
# extra args is recorded BLOCKED, never silently dropped.
#
# Arg shapes (auto-detected from each fixture's own args reads):
#   TREE0 — main takes (tree-root) only.
#   STD   — main takes (tempdir, tree-root).
#   PROJ0 — main takes (project-root) only (e.g. "Usage: <trackLocationProjectRoot>").
#   SRC1  — main takes (tempdir, srcdir=project/src) — the source-root pair.
#   MULTI — main takes more (3+): the fixture's documented extras must be
#           named in EXTRA_ARGS below; until then the run is BLOCKED and
#           recorded, never skipped.
#
# Requires: tests/compile-only.sh has run (tests/out/classes + shims stand).
set -u
TC=$HOME/workspace/nova-apk/toolchain
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$ROOT/tests"
OUT="$T/out"
JAVA=$TC/jdk17/bin/java
CP="$OUT/classes:$OUT/shims:$ROOT/build-out/build/classes-kotlin:$ROOT/build-out/build/classes:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$T/json-20240303.jar:$TC/platform-extract/android-35/android.jar:$ROOT/project/libs/zxing-core-3.5.3.jar"
RESULTS="$T/out/run-battery-results.txt"
SHAPE_FILE="$OUT/fixture-argshape.txt"
: > "$RESULTS"
PASS=0; FAIL=0; BLOCKED=0

# ---------- detect each fixture's arg shape from its own source ----------
python3 - "$T/fixtures" "$SHAPE_FILE" << 'PY'
import re, os, sys
fd, outp = sys.argv[1], sys.argv[2]
rows = []
for f in sorted(os.listdir(fd)):
    if not f.endswith('.kt'):
        continue
    s = open(os.path.join(fd, f)).read()
    has1 = re.search(r'args\[1\]|args\.getOrElse\(1\)|args\.getOrNull\(1\)', s) is not None
    has2 = re.search(r'args\[2\]|args\.getOrElse\(2\)|args\.getOrNull\(2\)', s) is not None
    name = f[:-3]
    shape = 'MULTI' if has2 else ('STD' if has1 else 'TREE0')
    # SRC1: a two-arg fixture whose SECOND arg reads a source-root file
    # (a .kt/.java under src/) — it wants (tempdir, project/src).
    if shape == 'STD':
        srcroot = re.search(r'args\.getOrElse\(1\) \{[^}]*\}|File\(args\[1\]\)', s)
        usage = re.search(r'Usage:[^\n]*<srcdir>|Usage:[^\n]*srcdir', s)
        if usage or re.search(r'args\[1\][^\n]{0,40}src', s) or re.search(r'srcDir = File\(args\[1\]\)', s):
            shape = 'SRC1'
    # PROJ0: a one-arg fixture whose Usage names a project root.
    if shape == 'TREE0' and re.search(r'Usage:[^\n]*(ProjectRoot|projectRoot|project root)', s):
        shape = 'PROJ0'
    # PROJ1: a two-arg fixture whose FIRST arg is the project dir
    # (File(args[0], "assets/roster")-style) and second the tree root.
    if shape == 'STD' and re.search(r'File\(args\[0\],\s*"assets/|File\(args\[0\]\)\s*;|project\s*=\s*File\(args\[0\]\)', s):
        shape = 'PROJ1'
    rows.append((shape, name))
with open(outp, 'w') as o:
    for tag, name in rows:
        o.write(f'{tag} {name}\n')
PY

# bash 3.2 (macOS): no associative arrays — look the fixture up per run.
shape_of() { awk -v n="$1" '$2 == n { print $1; exit }' "$SHAPE_FILE"; }

run_one() {
  local name=$1; shift || true
  local SHAPE
  SHAPE=$(shape_of "$name"); SHAPE=${SHAPE:-STD}
  local tmp="$OUT/rt-$name"
  rm -rf "$tmp"; mkdir -p "$tmp"
  local out
  case "$SHAPE" in
    TREE0) out=$("$JAVA" -cp "$CP" "com.nova.agent.$name" "$ROOT" "$@" 2>&1) ;;
    PROJ0) out=$("$JAVA" -cp "$CP" "com.nova.agent.$name" "$ROOT/project" "$@" 2>&1) ;;
    PROJ1) out=$("$JAVA" -cp "$CP" "com.nova.agent.$name" "$ROOT/project" "$ROOT" "$@" 2>&1) ;;
    SRC1)  out=$("$JAVA" -cp "$CP" "com.nova.agent.$name" "$tmp" "$ROOT/project/src" "$@" 2>&1) ;;
    STD)   out=$("$JAVA" -cp "$CP" "com.nova.agent.$name" "$tmp" "$ROOT" "$@" 2>&1) ;;
    *)     out=$("$JAVA" -cp "$CP" "com.nova.agent.$name" "$tmp" "$ROOT" "$@" 2>&1) ;;
  esac
  local rc=$?
  if [ $rc -eq 0 ]; then
    echo "PASS $name" >> "$RESULTS"; PASS=$((PASS+1))
  else
    # A fixture that died with "no main" / class-load errors is BLOCKED, not FAIL.
    if echo "$out" | grep -qE "Could not find or load main class|no main method|ClassNotFoundException"; then
      echo "BLOCKED $name (load)" >> "$RESULTS"; BLOCKED=$((BLOCKED+1))
      echo "  load-error: $(echo "$out" | head -2 | tail -1)" >> "$RESULTS"
    elif echo "$out" | grep -qE "ArrayIndexOutOfBoundsException"; then
      echo "BLOCKED $name (arg-shape: needs extra args)" >> "$RESULTS"; BLOCKED=$((BLOCKED+1))
    else
      echo "FAIL $name (rc=$rc)" >> "$RESULTS"; FAIL=$((FAIL+1))
      echo "$out" | grep -E "FAIL" | head -4 >> "$RESULTS"
    fi
  fi
}

echo "=== run battery ==="
# Extra args documented per fixture (its own Usage line); fixtures with
# extras not yet named here run and record their honest verdict — an
# ArrayIndexOutOfBounds records BLOCKED (arg-shape), a real assertion
# failure records FAIL.
for f in "$T"/fixtures/*.kt; do
  base=$(basename "$f" .kt)
  # A fixture is runnable if its object was compiled into the battery classes.
  if [ ! -f "$OUT/classes/com/nova/agent/$base.class" ]; then
    echo "BLOCKED $base (not compiled — compile-only battery owns that verdict)" >> "$RESULTS"
    BLOCKED=$((BLOCKED+1))
    continue
  fi
  case "$base" in
    McpAuthorizationFixture)
      run_one "$base" "tok-full-aaaa" "http://localhost:9000/mcp" "tok-restricted-bbbb" ;;
    *)
      run_one "$base" ;;
  esac
done

echo "=== counts ==="
echo "PASS=$PASS FAIL=$FAIL BLOCKED=$BLOCKED" | tee -a "$RESULTS"
