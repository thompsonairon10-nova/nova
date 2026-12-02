#!/usr/bin/env python3
# vc137: generate assets/nova-indexes.zip — her eleven
# failure index shelves, carried inside her and filed in
# her memory system beside her source library
# (INSPECTION-AND-DESIGN.md §§2-3, §8; STEERING Amendment 1:
# the cargo is EVERY verified index set — eleven shelves,
# 185 files). The bundle is generated from the tree at build
# time, like vc125's source bundle: the checked-in shelf
# files under indexes/<shelf>/ are byte-copied UNCHANGED
# (the cargo is finished documents of record — the generator
# validates set-shape and scans, it never edits, normalises
# or re-writes a cargo byte, design D1), two furniture files
# are generated (a master INDEX.md + MANIFEST.json), and the
# bundle's SHA-256 is stamped by build.sh into the generated
# NovaIndexesPin.
#
# This generator IS the scan gate (design §2.2): G1 pattern
# scan + G2 injected-value scan + G4 signer scan ride with
# the detector set transcribed from vc125's gates/
# source_scan.py (itself a transcription of her shipped
# scanner, NovaSecrets.kt); G3 is the indexes-specific
# structural rewrite (design D4 — the source bundle's G3
# asserts source roots and fails this cargo by construction);
# the name-rule scan implements the standing rule with the
# functional-identifier exemption (design D3 — functional
# muse-* model identifiers are exempt by shape; the cargo is
# never edited to please a scanner). Any violation exits 1
# and build.sh stops. Validation is whole-set, no sampling.
# G1 exemptions exist only as NAMED entries in
# gates/indexes_scan_exemptions.txt (entry TAB detector TAB
# matched-shape TAB dated reason — the source gate's
# adjudication format); none are exercised by this cargo.
#
# Bundle layout: every member is prefixed "indexes/" (the
# extraction leg's prefix rule, NovaLinuxCore
# .isSafeIndexesPath): the eleven shelves verbatim under
# indexes/<shelf>/, plus indexes/INDEX.md (GENERATED master
# index — the shelf picker) and indexes/MANIFEST.json
# (GENERATED — per-shelf counts/bytes, the full per-file
# SHA-256 table, a content hash). MANIFEST's content_sha256
# is the SHA-256 over the 185 verbatim files' bytes in
# sorted-path order — the bundle zip's own SHA cannot ride
# inside the bundle (the vc125 fixed-point doctrine); it
# rides the generated pin. Generated furniture is exempt
# from the byte-diff leg and the documents census, exactly
# as vc125's bundle furniture is.
#
# The zip is byte-deterministic (sorted entries, fixed
# 1980-01-01 timestamps, fixed attrs, deflate -9): the same
# tree produces the same bundle, so the pin is stable across
# rebuilds of an unchanged tree.
#
# Usage: gen_indexes_bundle.py <indexes-dir> <versionCode> <out.zip>
# Writes <out.zip> and <out.zip>.sha256 (the pin sidecar).
# Prints the census + the gate lines. Exit 1 on any violation.
import hashlib
import json
import math
import os
import re
import sys
import zipfile

FIXED_DATE = (1980, 1, 1, 0, 0, 0)
GENERATOR_VERSION = "vc137-gen-2"
BUDGET_RAW = 1 * 1024 * 1024     # design §8: 1 MB hard cap

# The set of record: shelf dir -> (expected file count,
# what-it-holds line for the generated master index). Counts
# and verdict tallies were verified firsthand against each
# shelf's own INDEX.md at the freeze (2026-11-21).
SHELVES = {
    "aiml-failure-index": (11,
        "the AI/ML failure index — 10 AI/ML failure sources with "
        "verdicts (eight TAKE THE KNOW, two REJECT; no source "
        "earned USE IT)"),
    "android-failure-index": (11,
        "the Android failure index — 10 phone-side failure sources, "
        "each with its verdict (seven TAKE THE KNOW, three REJECT; "
        "no phone-side source earned USE IT)"),
    "bugsinpy-index": (19,
        "the BugsInPy index — 501 real Python bug records across 17 "
        "projects, one line per bug: its catching test, its "
        "buggy-to-fixed revisions, and the files its fix touches"),
    "cs-failure-index": (11,
        "the CS failure index — 10 computer-science failure sources "
        "with verdicts (QuixBugs the one USE IT)"),
    "databases-failure-index": (11,
        "the databases failure index — 10 DBMS and data-layer "
        "failure sources with verdicts (seven TAKE THE KNOW, three "
        "REJECT; no source earned USE IT)"),
    "embedded-failure-index": (11,
        "the embedded / IoT failure index — 10 embedded and IoT "
        "failure sources with verdicts (four TAKE THE KNOW, six "
        "REJECT; no source earned USE IT)"),
    "ios-failure-index": (10,
        "the iOS failure index — 9 iOS and Swift failure sources "
        "with verdicts (four TAKE THE KNOW, five REJECT; no source "
        "earned USE IT — no fail-to-pass dataset of native iOS app "
        "bugs exists)"),
    "networking-failure-index": (11,
        "the networking failure index — 10 networking failure "
        "sources with verdicts (five TAKE THE KNOW, five REJECT; "
        "no source earned USE IT)"),
    "nova-work-index": (68,
        "her own work index — her build history: one line per build, "
        "per debugging episode, and per place the records disagree "
        "(27, carried unresolved)"),
    "security-failure-index": (11,
        "the security failure index — 10 vulnerability and "
        "security-bug sources with verdicts (Vul4J the one USE IT, "
        "eight TAKE THE KNOW, one REJECT)"),
    "web-failure-index": (11,
        "the web failure index — 10 web-development failure sources "
        "with verdicts (seven TAKE THE KNOW, three REJECT; no web "
        "source earned USE IT)"),
}

# ---- G1 detector set (transcribed from vc125's
# gates/source_scan.py, which transcribes NovaSecrets.kt) ----
DETECTORS = [
    ("Google API key", re.compile(r"AIza[0-9A-Za-z_\-]{35}")),
    ("OpenRouter API key", re.compile(r"sk-or-[A-Za-z0-9_\-]{16,}")),
    ("GitHub token", re.compile(r"gh[pousr]_[A-Za-z0-9]{30,}")),
    ("GitHub fine-grained token", re.compile(r"github_pat_[A-Za-z0-9_]{20,}")),
    ("Slack token", re.compile(r"xox[baprs]-[A-Za-z0-9\-]{10,}")),
    ("AWS access key", re.compile(r"\b(?:AKIA|ASIA)[0-9A-Z]{16}\b")),
    ("Generic API key (sk-)", re.compile(r"\bsk-[A-Za-z0-9_\-]{20,}\b")),
    ("API key (ak_)", re.compile(r"\bak_[A-Za-z0-9_\-]{8,}")),
]
PRIVATE_KEY = re.compile(r"-----BEGIN [A-Z ]*PRIVATE KEY-----[\s\S]*?-----END [A-Z ]*PRIVATE KEY-----")
ASSIGNED = re.compile(r"\b(api[_-]?key|secret|password|passwd|auth[_-]?token|access[_-]?token)\s*[:=]\s*[\"']?([A-Za-z0-9_\-./+=]{8,})[\"']?", re.IGNORECASE)
URL_RE = re.compile(r"https?://[^\s\"'<>]+")
TOKEN_RE = re.compile(r"[A-Za-z0-9+/=_-]{32,}")
HEX_RE = re.compile(r"^[0-9a-fA-F\-]+$")

# ---- G4 signer scan (zero exemptions, as always) ----
BINARY_EXTS = (".dex", ".class", ".jar", ".zip", ".png", ".so", ".orig",
               ".keystore", ".jks", ".p12", ".pem", ".apk")
SIGNER_NAMES = (".keystore", ".jks", ".p12", ".pem")
SIGNER_STRINGS = ("debug.keystore", "androiddebugkey")
CONCRETE_KEY = re.compile(r"-----BEGIN [A-Z ]*PRIVATE KEY-----\s*\n\s*[A-Za-z0-9+/=]{20,}")

# ---- Name-rule scan (design D3): the banned name as a
# word, with functional muse-* model identifiers exempt by
# shape (the standing rule never renames functional
# provider/API/package identifiers) and the shipped display
# name "Muse Image" dispositioned, as the documents gate
# dispositions it. ----
NAME_TOKEN = re.compile(r"\bmuse\b", re.IGNORECASE)
FUNCTIONAL_ID = re.compile(r"muse-[a-z0-9]+(?:[.\-][a-z0-9]+)*")


def sha256(b: bytes) -> str:
    return hashlib.sha256(b).hexdigest()


def fail(msg: str) -> int:
    print(f"FATAL: {msg}")
    return 1


def shannon(s: str) -> float:
    freq = {}
    for c in s:
        freq[c] = freq.get(c, 0) + 1
    e = 0.0
    for n in freq.values():
        p = n / len(s)
        e -= p * (math.log(p) / math.log(2))
    return e


def g1_scan(text: str):
    """Yield (line_no, detector, matched_text) hits for one
    member's text — vc125's g1_scan minus its NovaSecrets.kt
    Regex-literal exemption class (that entry never rides
    this bundle; named exemptions are applied by main())."""
    hits = []
    for lineno, line in enumerate(text.splitlines(), 1):
        for dname, rx in DETECTORS:
            for m in rx.finditer(line):
                hits.append((lineno, dname, m.group(0)))
        for m in ASSIGNED.finditer(line):
            if m.group(2).startswith("•"):
                continue
            hits.append((lineno, f"Assigned secret ({m.group(1).lower()})",
                         m.group(2)))
    for m in PRIVATE_KEY.finditer(text):
        lineno = text.count("\n", 0, m.start()) + 1
        hits.append((lineno, "Private key block", m.group(0)[:40]))
    spans = [(m.start(), m.end()) for m in URL_RE.finditer(text)]
    for m in TOKEN_RE.finditer(text):
        v = m.group(0)
        if any(m.start() >= a and m.start() < b for a, b in spans):
            continue
        if HEX_RE.match(v):
            continue
        if not (any(c.islower() for c in v) and any(c.isupper() for c in v)
                and any(c.isdigit() for c in v)):
            continue
        if shannon(v) < 4.5:
            continue
        lineno = text.count("\n", 0, m.start()) + 1
        hits.append((lineno, "High-entropy token", v))
    return hits


def name_scan(text: str) -> int:
    """Count banned-name hits in one member's text, the D3
    shape: functional muse-* identifiers and the "Muse
    Image" display name are stripped first; what remains is
    matched by the word rule."""
    stripped = FUNCTIONAL_ID.sub("", text).replace("Muse Image", "")
    return len(NAME_TOKEN.findall(stripped))


def load_exemptions():
    """gates/indexes_scan_exemptions.txt, beside this script:
    entry <TAB> detector <TAB> matched-shape <TAB> reason."""
    path = os.path.join(os.path.dirname(os.path.abspath(__file__)),
                        "indexes_scan_exemptions.txt")
    out = []
    if not os.path.exists(path):
        return out
    for line in open(path, encoding="utf-8"):
        line = line.rstrip("\n")
        if not line or line.startswith("#"):
            continue
        parts = line.split("\t")
        if len(parts) == 4:
            out.append(tuple(parts))
    return out


def main() -> int:
    indexes_dir, vc, out_zip = sys.argv[1], sys.argv[2], sys.argv[3]
    if not os.path.isdir(indexes_dir):
        return fail(f"indexes dir missing: {indexes_dir}")
    present = sorted(os.listdir(indexes_dir))
    if present != sorted(SHELVES):
        return fail(f"indexes dir must hold exactly the eleven shelf dirs "
                    f"{sorted(SHELVES)}, found {present}")

    # ---- enumerate the verbatim set (set-shape only; the
    # cargo's bytes are never touched) ----
    verbatim = {}             # bundle name -> bytes
    per_shelf = {}            # shelf -> (count, raw bytes)
    for shelf, (want_count, _holds) in SHELVES.items():
        sdir = os.path.join(indexes_dir, shelf)
        if not os.path.isdir(sdir):
            return fail(f"shelf dir missing: {sdir}")
        names = sorted(os.listdir(sdir))
        for n in names:
            if not os.path.isfile(os.path.join(sdir, n)):
                return fail(f"shelf {shelf} carries a non-file entry: {n}")
            if not n.endswith(".md"):
                return fail(f"shelf {shelf} carries a non-markdown file: {n} "
                            f"(the set of record is .md text only)")
        if len(names) != want_count:
            return fail(f"shelf {shelf} holds {len(names)} files, the set "
                        f"of record holds {want_count} — a missing, extra "
                        f"or renamed file fails the build (design §2.1)")
        raw = 0
        for n in names:
            data = open(os.path.join(sdir, n), "rb").read()
            if b"\x00" in data:
                return fail(f"{shelf}/{n}: NUL byte — not text")
            try:
                data.decode("utf-8")
            except UnicodeDecodeError as ex:
                return fail(f"{shelf}/{n}: not UTF-8 text: {ex}")
            verbatim[f"indexes/{shelf}/{n}"] = data
            raw += len(data)
        per_shelf[shelf] = (len(names), raw)
    total_files = sum(c for c, _r in per_shelf.values())
    total_raw_verbatim = sum(r for _c, r in per_shelf.values())

    # ---- generated furniture ----
    idx = []
    idx.append("# Nova — her failure indexes")
    idx.append("")
    idx.append(f"versionCode: {vc}")
    idx.append("shelves: 11")
    idx.append(f"files: {total_files}")
    idx.append("")
    idx.append("Eleven index shelves ride in this bundle, filed in her memory")
    idx.append("system beside her source library. Each shelf is scanned, never")
    idx.append("loaded: grep the shelf's INDEX.md for the words in front of")
    idx.append("you, pick the one line that matches, then open only that entry")
    idx.append("file and read only that entry. For the BugsInPy shelf, slice")
    idx.append("the project file at its ## heading. What an index gives her is")
    idx.append("index knowledge, and she names it as such; she never cites an")
    idx.append("entry she did not read.")
    idx.append("")
    idx.append("shelf | files | what it holds | scan")
    for shelf in sorted(SHELVES):
        count, holds = SHELVES[shelf][0], SHELVES[shelf][1]
        idx.append(f"{shelf} | {count} | {holds} | {shelf}/INDEX.md")
    idx.append("")
    master_index = ("\n".join(idx) + "\n").encode("utf-8")

    content_hash = hashlib.sha256()
    for name in sorted(verbatim):
        content_hash.update(verbatim[name])
    manifest = {
        "indexes": "nova failure indexes",
        "versionCode": int(vc),
        "generator": GENERATOR_VERSION,
        "shelves": {s: {"files": per_shelf[s][0], "raw_bytes": per_shelf[s][1]}
                    for s in sorted(SHELVES)},
        "files_total": total_files,
        "raw_total": total_raw_verbatim,
        "sha256": {name: sha256(verbatim[name]) for name in sorted(verbatim)},
        "content_sha256": content_hash.hexdigest(),
    }
    manifest_bytes = (json.dumps(manifest, indent=1, sort_keys=True) + "\n").encode("utf-8")

    members = dict(verbatim)
    members["indexes/INDEX.md"] = master_index
    members["indexes/MANIFEST.json"] = manifest_bytes
    member_names = sorted(members)
    total_raw = sum(len(d) for d in members.values())
    if total_raw > BUDGET_RAW:
        return fail(f"bundle raw size {total_raw} B over the 1 MB budget "
                    f"(design §8)")

    # ---- G3 (indexes rewrite, design §2.2/D4): bundle-true
    # structural assertions over the member set ----
    g3 = []
    expected = set(verbatim) | {"indexes/INDEX.md", "indexes/MANIFEST.json"}
    if set(member_names) != expected:
        g3.append("member set differs from the generator's expected set")
    for name in member_names:
        if "build-out/" in name:
            g3.append(f"build-out path rides: {name}")
        if name.lower().endswith(BINARY_EXTS):
            g3.append(f"binary-extension entry rides: {name}")
        if name in ("indexes/INDEX.md", "indexes/MANIFEST.json"):
            continue
        parts = name.split("/")
        if len(parts) != 3 or parts[0] != "indexes" or parts[1] not in SHELVES:
            g3.append(f"entry outside the bundle's roots: {name}")
        elif not name.endswith(".md"):
            g3.append(f"verbatim member is not .md: {name}")
    if g3:
        for g in g3:
            print(f"G3: {g}")
        return fail(f"G3 structural: FAIL ({len(g3)} violations)")
    print("G3 structural: PASS (0 violations)")

    # ---- G1 pattern scan over every member (verbatim +
    # furniture), named exemptions applied ----
    exemptions = load_exemptions()
    g1_hits, g1_exempted = [], []
    for name in member_names:
        text = members[name].decode("utf-8", errors="replace")
        for ln, d, matched in g1_scan(text):
            def shape_ok(shape: str, value: str) -> bool:
                return value == shape[1:] if shape.startswith("=") else shape in value
            ex = next((e for e in exemptions
                       if e[0] == name and e[1] == d and shape_ok(e[2], matched)), None)
            if ex:
                g1_exempted.append((name, ln, d, ex[3]))
            else:
                g1_hits.append((name, ln, d))
    if g1_hits:
        for name, ln, d in g1_hits[:20]:
            print(f"G1: {name}:{ln}: {d}")
        return fail(f"G1 pattern scan: FAIL ({len(g1_hits)} hits)")
    print(f"G1 pattern scan: PASS (0 hits; {len(g1_exempted)} named exemptions exercised)")
    for name, ln, d, reason in g1_exempted:
        print(f"    exempted: {name}:{ln}: {d} — {reason}")

    # ---- G2 injected-value scan (values never printed) ----
    g2_hits = []
    for env_name, value in sorted(os.environ.items()):
        if not env_name.startswith("NOVA_BAKED_KEY_") or not value:
            continue
        vb = value.encode("utf-8")
        for name in member_names:
            if vb in members[name]:
                g2_hits.append((env_name, name))
    if g2_hits:
        for env_name, name in g2_hits:
            print(f"G2: injected value of {env_name} present in {name}")
        return fail(f"G2 injected-value scan: FAIL ({len(g2_hits)} hits)")
    print("G2 injected-value scan: PASS (0 hits)")

    # ---- G4 signer scan, zero exemptions ----
    g4 = []
    for name in member_names:
        if any(s in name.lower() for s in SIGNER_NAMES):
            g4.append(f"signer-material entry name: {name}")
        text = members[name].decode("utf-8", errors="replace")
        for m in CONCRETE_KEY.finditer(text):
            begin_line = m.group(0).split("\n")[0]
            if "[" not in begin_line:
                ln = text.count("\n", 0, m.start()) + 1
                g4.append(f"concrete private-key body at {name}:{ln}")
        for s in SIGNER_STRINGS:
            if s in text:
                ln = text[:text.find(s)].count("\n") + 1
                g4.append(f"workshop signing identifier '{s}' at {name}:{ln}")
    if g4:
        for g in g4:
            print(f"G4: {g}")
        return fail(f"G4 signer scan: FAIL ({len(g4)} hits)")
    print("G4 signer scan: PASS (0 hits)")

    # ---- name-rule scan (D3 shape) over every member ----
    name_hits = []
    for name in member_names:
        n = name_scan(members[name].decode("utf-8", errors="replace"))
        if n:
            name_hits.append((name, n))
    if name_hits:
        for name, n in name_hits:
            print(f"name scan: {name}: {n} hit(s)")
        return fail("name-rule scan: FAIL (the carried indexes carry no "
                    "banned name outside functional identifiers)")
    print("name-rule scan: PASS (0 hits; functional muse-* identifiers exempt by shape)")

    # ---- write the deterministic zip ----
    with zipfile.ZipFile(out_zip, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        for name in member_names:
            info = zipfile.ZipInfo(name, date_time=FIXED_DATE)
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o644 << 16
            info.create_system = 3
            z.writestr(info, members[name], compress_type=zipfile.ZIP_DEFLATED, compresslevel=9)

    zbytes = open(out_zip, "rb").read()
    zsha = sha256(zbytes)
    with open(out_zip + ".sha256", "w") as f:
        f.write(zsha + "\n")
    per = ", ".join(f"{s}: {per_shelf[s][0]} files/{per_shelf[s][1]} B"
                    for s in sorted(SHELVES))
    print(f"indexes bundle: {total_files} verbatim files + 2 generated "
          f"({per}), {total_raw} B raw, {len(zbytes)} B zipped, sha256 {zsha}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
