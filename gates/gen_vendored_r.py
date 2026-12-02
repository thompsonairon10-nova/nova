#!/usr/bin/env python3
# Scrollfix lane (Stage B, 2026-11-22): generate the R classes
# for the two vendored AARs the shared toolchain's
# gen-r-classes.py does not know — recyclerview-1.3.2 and
# customview-1.0.0 — into build-out's r-src, beside the ten it
# generates, so all library R classes arrive by the same road
# (generated at build time, never checked in, never carried in
# the vc125 source bundle — whose G3 root law admits only the
# app's own source roots; an in-src stub fails that gate, as
# this lane's first proof build proved).
#
# The field algorithm is the toolchain generator's own
# (sequential values from 0x7FF00001 — the values only need to
# be stable within a run; the library is only ever constructed
# in code, never inflated from XML). ONE deviation, deliberate:
# the styleable classes are emitted aapt2-faithful — the int[]
# arrays with their true contents and the index constants at
# their true positions — because the plain algorithm omits the
# int[] fields entirely, and RecyclerView's constructor
# references R.styleable.RecyclerView (a missing field is a
# NoSuchFieldError on device). The array's library-own slots
# point at this stub's own attr constants so the array is
# self-consistent.
#
# Usage: gen_vendored_r.py <libs-dir> <out-dir>
import re
import sys
import zipfile
from pathlib import Path

AARS = {
    "recyclerview-1.3.2.aar": "androidx.recyclerview",
    "customview-1.0.0.aar": "androidx.customview",
    # LD-2 freeze (build 56, 2026-11-23): the launch-defect fix —
    # recyclerview 1.3.2's declared transitive, vendored after
    # builds 54+55 flash-closed on its absence (see build.sh).
    "customview-poolingcontainer-1.0.0.aar": "androidx.customview.poolingcontainer",
}

HEADER = """// Generated at build time by gates/gen_vendored_r.py from this
// AAR's own R.txt (scrollfix lane, Stage B vendoring) — the same
// road the toolchain's gen-r-classes.py generates the other
// library R classes by. Never checked in; never bundled.
"""


def parse_rtxt(text):
    fields = {}  # nested class -> [(name, value)]
    arrays = {}  # styleable array name -> [raw values]
    indices = {}  # styleable array name -> [(field, pos)]
    for line in text.splitlines():
        m = re.match(r"int\[\] styleable (\w+) \{ ([^}]*) \}", line)
        if m:
            arrays[m.group(1)] = [v.strip() for v in m.group(2).split(",")]
            continue
        m = re.match(r"int styleable (\w+?)_(\w+) (\d+)$", line)
        if m:
            indices.setdefault(m.group(1), []).append(
                (f"{m.group(1)}_{m.group(2)}", int(m.group(3)))
            )
            continue
        parts = line.split()
        if len(parts) == 4 and parts[0] == "int":
            fields.setdefault(parts[1], []).append(parts[2])
    return fields, arrays, indices


def generate(aar_path: Path, package: str) -> str:
    with zipfile.ZipFile(aar_path) as zf:
        rtxt = zf.read("R.txt").decode()
    fields, arrays, indices = parse_rtxt(rtxt)
    counter = [0x7FF00000]
    values = {}  # (nested, name) -> assigned hex string

    def assign(nested, name):
        counter[0] += 1
        v = f"0x{counter[0]:x}"
        values[(nested, name)] = v
        return v

    # Assign in R.txt order for every non-styleable field, then
    # the styleable index fields keep their TRUE positions
    # (aapt2 form) instead of sequential values.
    body = {}
    for nested, names in fields.items():
        if nested == "styleable":
            continue
        body[nested] = [(name, assign(nested, name)) for name in names]
    out = [HEADER, f"package {package};", "", "public final class R {"]
    for nested in sorted(body):
        out.append(f"    public static final class {nested} {{")
        for name, v in body[nested]:
            out.append(f"        public static final int {name} = {v};")
        out.append("    }")
    if arrays:
        out.append("    public static final class styleable {")
        for name, vals in arrays.items():
            pos2field = {pos: field for field, pos in indices.get(name, [])}
            entries = []
            for i, raw in enumerate(vals):
                if raw == "0x0":
                    field = pos2field.get(i, "")
                    attr_name = field[len(name) + 1:] if field.startswith(name + "_") else ""
                    entries.append(values.get(("attr", attr_name), "0x0"))
                else:
                    entries.append(raw)
            out.append(
                f"        public static final int[] {name} = new int[] {{ {', '.join(entries)} }};"
            )
            for field, pos in sorted(indices.get(name, []), key=lambda x: x[1]):
                out.append(f"        public static final int {field} = {pos};")
        out.append("    }")
    out.append("}")
    return "\n".join(out) + "\n"


def main():
    libs = Path(sys.argv[1])
    out_dir = Path(sys.argv[2])
    for aar_name, package in AARS.items():
        aar = libs / aar_name
        if not aar.exists():
            print(f"FATAL: vendored AAR missing: {aar}", file=sys.stderr)
            return 1
        dest = out_dir.joinpath(*package.split(".")) / "R.java"
        dest.parent.mkdir(parents=True, exist_ok=True)
        dest.write_text(generate(aar, package))
        print(f"vendored R: {package} <- {aar_name}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
