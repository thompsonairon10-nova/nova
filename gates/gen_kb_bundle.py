#!/usr/bin/env python3
# vc136: generate assets/nova-kb.zip — her coding & debugging
# database, carried inside her and consulted at her debugging
# loop's cause-ranking step (INSPECTION-AND-DESIGN.md §§3-6).
# The bundle is generated from the tree at build time, like
# vc125's source bundle: checked-in JSONL entry files under
# kb/entries/ (one per stack) are validated against the design
# §4 schema, indexed, and zipped; the bundle's SHA-256 is
# stamped by build.sh into the generated NovaKbPin.
#
# This generator IS the scan gate: any schema violation, any
# name-rule hit, or a bundle over the §6 budget exits 1 and
# build.sh stops. Validation is whole-set, no sampling.
#
# Bundle layout: every entry is prefixed "kb/" (the extraction
# leg's prefix rule, NovaLinuxCore.isSafeKbPath): the five
# stack files at kb/<stack>.jsonl, kb/INDEX.md (her map of the
# database: per-stack tables + the token map), kb/MANIFEST.json
# (counts per stack/kind, generator version, content hash).
# MANIFEST's content_sha256 is the SHA-256 over the five entry
# files' bytes in stack order plus INDEX.md's bytes — the
# bundle zip's own SHA cannot ride inside the bundle (the
# vc125 fixed-point doctrine); it rides the generated pin.
#
# The zip is byte-deterministic (sorted entries, fixed
# 1980-01-01 timestamps, fixed attrs, deflate -9): the same
# tree produces the same bundle, so the pin is stable across
# rebuilds of an unchanged tree.
#
# Usage: gen_kb_bundle.py <kb-dir> <versionCode> <out.zip>
# Writes <out.zip> and <out.zip>.sha256 (the pin sidecar).
# Prints the census. Exit 1 on any violation.
import hashlib
import json
import os
import re
import sys
import zipfile

FIXED_DATE = (1980, 1, 1, 0, 0, 0)
GENERATOR_VERSION = "vc136-gen-1"
STACKS = ["android-kotlin", "python", "js-ts-node",
          "bash-linux-git", "network-http"]
KINDS = ("error", "pattern", "reference")
BUDGET_RAW = 4 * 1024 * 1024
CAP_LONG = 2400    # error / pattern serialized cap (design §4)
CAP_REF = 1600     # reference serialized cap
ID_RE = re.compile(r"^kb-([a-z0-9-]+)-(error|pattern|reference)-(\d{4})$")
NAME_RULE = re.compile(r"Muse", re.IGNORECASE)

COMMON_FIELDS = {"id", "kind", "stack", "title", "match_tokens",
                 "verified", "verified_note"}
KIND_FIELDS = {
    "error": {"signatures", "causes", "cheapest_check", "fix", "verify"},
    "pattern": {"presents", "cheapest_checks", "separates", "common_causes"},
    "reference": {"facts", "example"},
}


def sha256(b: bytes) -> str:
    return hashlib.sha256(b).hexdigest()


def fail(msg: str) -> int:
    print(f"FATAL: {msg}")
    return 1


def no_dupes(pairs):
    obj = {}
    for k, v in pairs:
        if k in obj:
            raise ValueError(f"duplicate key {k!r}")
        obj[k] = v
    return obj


def validate_entry(e, stack: str, line: str, where: str):
    """Return an error string, or None when the entry is valid."""
    if not isinstance(e, dict):
        return f"{where}: not a JSON object"
    kind = e.get("kind")
    if kind not in KINDS:
        return f"{where}: kind {kind!r} not one of {KINDS}"
    allowed = COMMON_FIELDS | KIND_FIELDS[kind]
    extra = set(e) - allowed
    if extra:
        return f"{where}: unexpected fields {sorted(extra)}"
    missing = allowed - set(e) - ({"example"} if kind == "reference" else set())
    if missing:
        return f"{where}: missing fields {sorted(missing)}"
    m = ID_RE.match(str(e.get("id", "")))
    if not m:
        return f"{where}: id {e.get('id')!r} malformed"
    if m.group(1) != stack or m.group(2) != kind:
        return f"{where}: id {e['id']} disagrees with file stack/kind"
    if e.get("stack") != stack:
        return f"{where}: stack field {e.get('stack')!r} != file stack {stack!r}"
    title = e.get("title")
    if not isinstance(title, str) or not title.strip() or len(title) > 90:
        return f"{where}: title empty or over 90 chars"
    toks = e.get("match_tokens")
    if not isinstance(toks, list) or not (3 <= len(toks) <= 10):
        return f"{where}: match_tokens must carry 3-10 tokens"
    for t in toks:
        if not isinstance(t, str) or not t or t != t.lower() or " " in t:
            return f"{where}: bad match_token {t!r} (lowercase, no spaces)"
    if e.get("verified") not in ("reproduced", "documented"):
        return f"{where}: verified must be reproduced|documented"
    note = e.get("verified_note")
    if not isinstance(note, str) or not note.strip():
        return f"{where}: verified_note empty"
    cap = CAP_REF if kind == "reference" else CAP_LONG
    if len(line) > cap:
        return f"{where}: serialized entry {len(line)} chars over the {cap} cap"
    if kind == "error":
        sigs = e["signatures"]
        if not isinstance(sigs, list) or not sigs or \
                any(not isinstance(s, str) or not s.strip() for s in sigs):
            return f"{where}: signatures must be a non-empty list of strings"
        causes = e["causes"]
        if not isinstance(causes, list) or not (1 <= len(causes) <= 4):
            return f"{where}: causes must carry 1-4 entries"
        for c in causes:
            if not isinstance(c, dict) or set(c) != {"cause", "likelihood", "predicts"}:
                return f"{where}: cause objects carry exactly cause/likelihood/predicts"
            if not str(c["cause"]).strip() or not str(c["predicts"]).strip():
                return f"{where}: cause/predicts must be non-empty"
            if c["likelihood"] not in ("high", "medium", "low"):
                return f"{where}: likelihood {c['likelihood']!r} invalid"
        if not str(e["cheapest_check"]).strip():
            return f"{where}: cheapest_check empty"
        fix = e["fix"]
        if not isinstance(fix, list) or not fix or \
                any(not isinstance(s, str) or not s.strip() for s in fix):
            return f"{where}: fix must be a non-empty list of steps"
        if not str(e["verify"]).strip():
            return f"{where}: verify empty"
    elif kind == "pattern":
        if not str(e["presents"]).strip():
            return f"{where}: presents empty"
        checks = e["cheapest_checks"]
        if not isinstance(checks, list) or not checks or \
                any(not isinstance(s, str) or not s.strip() for s in checks):
            return f"{where}: cheapest_checks must be a non-empty list"
        if not str(e["separates"]).strip():
            return f"{where}: separates empty"
        cc = e["common_causes"]
        if not isinstance(cc, list) or not cc or \
                any(not isinstance(s, str) or not s.strip() for s in cc):
            return f"{where}: common_causes must be a non-empty list"
    else:  # reference
        facts = e["facts"]
        if not isinstance(facts, list) or not (2 <= len(facts) <= 8) or \
                any(not isinstance(s, str) or not s.strip() for s in facts):
            return f"{where}: facts must carry 2-8 non-empty lines"
        ex = e.get("example")
        if ex is not None and (not isinstance(ex, str) or len(ex) > 300):
            return f"{where}: example over 300 chars"
    return None


def main() -> int:
    kb_dir, vc, out_zip = sys.argv[1], sys.argv[2], sys.argv[3]
    entries_dir = os.path.join(kb_dir, "entries")
    if not os.path.isdir(entries_dir):
        return fail(f"entries dir missing: {entries_dir}")
    present = sorted(os.listdir(entries_dir))
    expected = sorted(f"{s}.jsonl" for s in STACKS)
    if present != expected:
        return fail(f"entries dir must hold exactly {expected}, found {present}")

    all_entries = []          # (stack, entry-dict)
    raw_by_stack = {}
    ids = set()
    counts = {}
    for stack in STACKS:
        path = os.path.join(entries_dir, f"{stack}.jsonl")
        data = open(path, "rb").read()
        raw_by_stack[stack] = data
        text = data.decode("utf-8")
        if NAME_RULE.search(text):
            return fail(f"name-rule hit in {path} (the carried database "
                        f"carries no 'Muse' outside functional names)")
        counts[stack] = {k: 0 for k in KINDS}
        for i, line in enumerate(text.splitlines(), 1):
            if not line.strip():
                return fail(f"{path}:{i}: blank line (one entry per line, no gaps)")
            try:
                e = json.loads(line, object_pairs_hook=no_dupes)
            except Exception as ex:
                return fail(f"{path}:{i}: invalid JSON: {ex}")
            err = validate_entry(e, stack, line.strip(), f"{stack}.jsonl:{i}")
            if err:
                return fail(err)
            if e["id"] in ids:
                return fail(f"duplicate entry id {e['id']}")
            ids.add(e["id"])
            counts[stack][e["kind"]] += 1
            all_entries.append((stack, e))

    # ---- INDEX.md (generated; exempt from the documents census,
    # exactly as vc125's bundle INDEX is) ----
    token_map = {}
    for stack, e in all_entries:
        for t in e["match_tokens"]:
            token_map.setdefault(t, []).append(e["id"])

    def render(index_len: int) -> str:
        idx = []
        idx.append("# Nova — her coding & debugging database")
        idx.append("")
        idx.append(f"versionCode: {vc}")
        idx.append(f"entries: {len(all_entries)}")
        idx.append(f"index-bytes: {index_len}")
        idx.append("")
        idx.append("This is her carried database of coding and debugging")
        idx.append("knowledge: error signatures with their likely causes and")
        idx.append("fixes, debugging patterns, and quick references, in five")
        idx.append("stacks. At the debugging loop's cause-ranking step she")
        idx.append("takes tokens from the exact error text and greps the")
        idx.append("stack's file in this directory; what an entry gives her")
        idx.append("is database knowledge and she names it as such, never as")
        idx.append("her own experience. Entries carry verbatim error")
        idx.append("signatures; each is marked reproduced (the error was")
        idx.append("produced with the real tool) or documented (checked")
        idx.append("against the tool's own documentation or source).")
        idx.append("")
        for stack in STACKS:
            idx.append(f"## {stack} ({stack}.jsonl)")
            idx.append("")
            idx.append("id | kind | title")
            for s2, e in all_entries:
                if s2 == stack:
                    idx.append(f"{e['id']} | {e['kind']} | "
                               f"{e['title'].replace('|', '/')}")
            idx.append("")
        idx.append("## Token map")
        idx.append("")
        idx.append("token | entry ids")
        for t in sorted(token_map):
            idx.append(f"{t} | {', '.join(sorted(token_map[t]))}")
        idx.append("")
        return "\n".join(idx) + "\n"

    guess = 0
    for _ in range(6):
        text = render(guess)
        raw = text.encode("utf-8")
        if len(raw) == guess:
            break
        guess = len(raw)
    index_bytes = render(guess).encode("utf-8")

    # ---- MANIFEST.json ----
    content_hash = hashlib.sha256()
    for stack in STACKS:
        content_hash.update(raw_by_stack[stack])
    content_hash.update(index_bytes)
    manifest = {
        "database": "nova coding & debugging database",
        "versionCode": int(vc),
        "generator": GENERATOR_VERSION,
        "entries_total": len(all_entries),
        "counts": counts,
        "content_sha256": content_hash.hexdigest(),
    }
    manifest_bytes = (json.dumps(manifest, indent=1, sort_keys=True) + "\n").encode("utf-8")

    members = [(f"kb/{s}.jsonl", raw_by_stack[s]) for s in STACKS]
    members.append(("kb/INDEX.md", index_bytes))
    members.append(("kb/MANIFEST.json", manifest_bytes))
    members.sort(key=lambda m: m[0])
    total_raw = sum(len(d) for _n, d in members)
    if total_raw > BUDGET_RAW:
        return fail(f"bundle raw size {total_raw} B over the 4 MB budget "
                    f"(design §6)")

    with zipfile.ZipFile(out_zip, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        for name, data in members:
            info = zipfile.ZipInfo(name, date_time=FIXED_DATE)
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o644 << 16
            info.create_system = 3
            z.writestr(info, data, compress_type=zipfile.ZIP_DEFLATED, compresslevel=9)

    zbytes = open(out_zip, "rb").read()
    zsha = sha256(zbytes)
    with open(out_zip + ".sha256", "w") as f:
        f.write(zsha + "\n")
    per = ", ".join(
        f"{s}: {counts[s]['error']}e/{counts[s]['pattern']}p/{counts[s]['reference']}r"
        for s in STACKS)
    print(f"kb bundle: {len(all_entries)} entries ({per}), "
          f"{total_raw} B raw, {len(zbytes)} B zipped, sha256 {zsha}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
