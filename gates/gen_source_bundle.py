#!/usr/bin/env python3
# vc125: generate assets/nova-source.zip — Nova's own source,
# carried inside her for failure diagnosis (INSPECTION-AND-
# DESIGN.md §§1-2). The bundle is generated from the tree at
# build time, so the shipped bundle is the shipped code by
# construction. Contents: project/src (Kotlin + Java, the two
# stale .orig editor backups excluded), AndroidManifest.xml,
# res/**/*.xml (the PNG artwork is not source text and does
# not ride), native/recovery.rs, native/build.sh and one generated INDEX.md (her map of the
# library: per-file bytes/lines/SHA-256/header + a system-
# family table).
#
# Entry layout: every entry is prefixed "source/" (the
# extraction leg's prefix rule, NovaLinuxCore.isSafeSourcePath);
# src/ is re-rooted to the package path, so the extracted
# library at files/linux/source/ holds com/nova/agent/...,
# res/..., AndroidManifest.xml, INDEX.md.
#
# The zip is byte-deterministic (sorted entries, fixed
# 1980-01-01 timestamps, fixed attrs, deflate -9): the same
# tree produces the same bundle, so the SHA-256 build.sh
# stamps into the generated NovaSourcePin is stable across
# rebuilds of an unchanged tree.
#
# Usage: gen_source_bundle.py <project-dir> <versionCode> <out.zip>
# Writes <out.zip> and <out.zip>.sha256 (the pin sidecar).
# Prints the census. Exit 1 on any shape violation (a binary
# file type under src, a missing part) — the bundle's shape
# is a gate, not a hope (design §2.2).
import hashlib
import os
import sys
import zipfile

FIXED_DATE = (1980, 1, 1, 0, 0, 0)
BINARY_EXTS = {".dex", ".class", ".jar", ".zip", ".png", ".so",
               ".orig", ".keystore", ".jks", ".p12", ".pem", ".apk"}


def sha256(b: bytes) -> str:
    return hashlib.sha256(b).hexdigest()


def header_line(text: str) -> str:
    """The file's own first header line: the first content line
    of its leading block comment (KDoc/Javadoc), else its first
    declaration line, else its first non-blank line."""
    lines = text.splitlines()
    in_block = False
    for ln in lines:
        s = ln.strip()
        if not in_block and s.startswith("/*"):
            in_block = True
            s = s[2:].strip()
            if s.endswith("*/"):
                return s[:-2].strip()[:110]
            if s:
                return s[:110]
            continue
        if in_block:
            if "*/" in s:
                break
            s = s.lstrip("*").strip()
            if s:
                return s[:110]
    for ln in lines:
        s = ln.strip()
        if s.startswith(("class ", "object ", "interface ", "enum class ", "data class ", "sealed class ")):
            return s[:110]
    for ln in lines:
        if ln.strip():
            return ln.strip()[:110]
    return ""


def family_of(rel: str) -> str:
    """System family from the file's own name (design §1.5):
    CamelCase words — 'Nova' + the next word (NovaChatDoors ->
    NovaChat), else the first word."""
    import re
    name = os.path.basename(rel)
    stem = name.rsplit(".", 1)[0]
    words = re.findall(r"[A-Z]+(?![a-z])|[A-Z][a-z0-9]*|[a-z]+", stem)
    if not words:
        return stem
    if words[0] == "Nova" and len(words) > 1:
        return "Nova" + words[1]
    return words[0]


def main() -> int:
    proj, vc, out_zip = sys.argv[1], sys.argv[2], sys.argv[3]
    src_root = os.path.join(proj, "src")
    res_root = os.path.join(proj, "res")

    # (bundle-rel-path, disk-path) — bundle rel is relative to source/
    parts = []
    for root, _dirs, files in os.walk(src_root):
        for f in sorted(files):
            disk = os.path.join(root, f)
            ext = os.path.splitext(f)[1]
            if f.endswith(".orig"):
                continue
            if ext not in (".kt", ".java"):
                print(f"FATAL: unexpected file type under src: {disk}")
                return 1
            rel = os.path.relpath(disk, src_root).replace(os.sep, "/")
            parts.append((rel, disk))
    man = os.path.join(proj, "AndroidManifest.xml")
    parts.append(("AndroidManifest.xml", man))
    for root, _dirs, files in os.walk(res_root):
        for f in sorted(files):
            if not f.endswith(".xml"):
                continue
            disk = os.path.join(root, f)
            rel = "res/" + os.path.relpath(disk, res_root).replace(os.sep, "/")
            parts.append((rel, disk))
    native = os.path.join(os.path.abspath(proj), os.pardir, "native")
    for name in ("recovery.rs", "build.sh"):
        disk = os.path.join(native, name)
        if os.path.islink(native) or os.path.islink(disk) or not os.path.isfile(disk):
            raise ValueError(f"Missing or linked native source: {name}")
        parts.append((f"native/{name}", disk))
    parts.sort(key=lambda p: p[0])

    rows = []
    total_raw = 0
    for rel, disk in parts:
        data = open(disk, "rb").read()
        text = data.decode("utf-8", errors="replace")
        nlines = text.count("\n") + (0 if text.endswith("\n") or not text else 1)
        rows.append((rel, len(data), nlines, sha256(data), header_line(text)))
        total_raw += len(data)

    fams = {}
    for rel, _b, _l, _h, _hd in rows:
        if rel.startswith("com/"):
            fams.setdefault(family_of(rel), []).append(rel)

    def render(index_len: int, index_lines: int) -> str:
        idx = []
        idx.append("# Nova — her own source, carried for failure diagnosis")
        idx.append("")
        idx.append(f"versionCode: {vc}")
        idx.append(f"files: {len(rows) + 1}")
        idx.append(f"total-bytes: {total_raw + index_len}")
        idx.append("")
        idx.append("This library is the exact source the running build was")
        idx.append("compiled from — the build generates it from the shipped")
        idx.append("tree. It is read-only text for diagnosis: when a test")
        idx.append("fails, a build fails, or a fault is self-diagnosed, the")
        idx.append("failing system's file below is the code that ran. Quote")
        idx.append("it by path and line range; never describe code unread.")
        idx.append("One line cannot carry its own value: NovaLinux.kt's")
        idx.append("source-pin delegation (NovaSourcePin) is stamped by the")
        idx.append("build into a generated file outside this library; the")
        idx.append("running pin is this bundle's own SHA-256.")
        idx.append("")
        idx.append("## Files")
        idx.append("")
        idx.append("path | bytes | lines | sha256 | header")
        for rel, b, l, h, hd in rows:
            hd = hd.replace("|", "/")
            idx.append(f"{rel} | {b} | {l} | {h} | {hd}")
        idx.append(f"INDEX.md | {index_len} | {index_lines} | - | "
                   "this index (its own hash rides the bundle pin)")
        idx.append("")
        idx.append("## System families")
        idx.append("")
        for fam in sorted(fams):
            idx.append(f"- {fam}: {', '.join(sorted(os.path.basename(p) for p in fams[fam]))}")
        idx.append("")
        return "\n".join(idx) + "\n"

    # INDEX's own row states INDEX's true size; the size depends
    # on the row's own digits, so render to a fixed point (the
    # hash field is the one value that cannot be self-carried —
    # it rides the bundle pin instead, and says so in its row).
    guess_len, guess_lines = 0, 0
    for _ in range(6):
        text = render(guess_len, guess_lines)
        raw = text.encode("utf-8")
        if len(raw) == guess_len and text.count("\n") == guess_lines:
            break
        guess_len, guess_lines = len(raw), text.count("\n")
    index_bytes = render(guess_len, guess_lines).encode("utf-8")

    entries = [(f"source/{rel}", open(disk, "rb").read()) for rel, disk in parts]
    entries.append(("source/INDEX.md", index_bytes))
    entries.sort(key=lambda e: e[0])

    with zipfile.ZipFile(out_zip, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        for name, data in entries:
            info = zipfile.ZipInfo(name, date_time=FIXED_DATE)
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o644 << 16
            info.create_system = 3
            z.writestr(info, data, compress_type=zipfile.ZIP_DEFLATED, compresslevel=9)

    zbytes = open(out_zip, "rb").read()
    zsha = sha256(zbytes)
    with open(out_zip + ".sha256", "w") as f:
        f.write(zsha + "\n")
    print(f"source bundle: {len(entries)} entries, {total_raw} B raw, "
          f"{len(zbytes)} B zipped, sha256 {zsha}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
