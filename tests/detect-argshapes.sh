#!/bin/bash
# Detect each fixture's arg shape from its own source.
# Writes tests/out/fixture-argshape.txt ("SHAPE name" per line).
set -u
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
OUT="$ROOT/tests/out"
python3 - "$ROOT/tests/fixtures" "$OUT/fixture-argshape.txt" << 'PYEOF'
import re, os, sys
fd, outp = sys.argv[1], sys.argv[2]
os.makedirs(os.path.dirname(outp), exist_ok=True)
rows = []
for f in sorted(os.listdir(fd)):
    if not f.endswith('.kt'):
        continue
    s = open(os.path.join(fd, f)).read()
    has1 = re.search(r'args\[1\]|args\.getOrElse\(1\)|args\.getOrNull\(1\)', s) is not None
    has2 = re.search(r'args\[2\]|args\.getOrElse\(2\)|args\.getOrNull\(2\)', s) is not None
    name = f[:-3]
    shape = 'MULTI' if has2 else ('STD' if has1 else 'TREE0')
    if shape == 'STD':
        if re.search(r'Usage:[^\n]*<srcdir>|Usage:[^\n]*srcdir', s) or \
           re.search(r'args\[1\][^\n]{0,40}src', s) or \
           re.search(r'srcDir = File\(args\[1\]\)', s):
            shape = 'SRC1'
    if shape == 'TREE0' and re.search(r'Usage:[^\n]*(ProjectRoot|projectRoot|project root)', s):
        shape = 'PROJ0'
    if shape == 'STD' and re.search(r'File\(args\[0\],\s*"assets/|File\(args\[0\]\)\s*;|project\s*=\s*File\(args\[0\]\)', s):
        shape = 'PROJ1'
    if shape == 'STD' and re.search(r'args\[1\][^\n]{0,30}apk|apk[^\n]{0,30}args\[1\]', s):
        shape = 'PROJ_APK'
    if shape == 'MULTI' and re.search(r'args\[3\]', s):
        shape = 'SRC_APK'
    rows.append((shape, name))
with open(outp, 'w') as o:
    for tag, name in rows:
        o.write(f'{tag} {name}\n')
print(f"shapes detected: {len(rows)}")
PYEOF
