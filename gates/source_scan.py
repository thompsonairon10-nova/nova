#!/usr/bin/env python3
# vc125: the source-bundle scan gate (INSPECTION-AND-DESIGN.md
# §3.2, legs G1-G4 — ALL freeze-blocking). Run by build.sh at
# bundle generation (fail = build stops) and by the lane
# battery against the frozen APK's staged asset (fail = no
# freeze).
#
#   G1 pattern scan — the detector set of her own shipped
#      scanner, NovaSecrets.kt (INV-451), transcribed below:
#      provider-key shapes, private-key blocks, assigned
#      secrets, and the high-entropy token test (Shannon
#      >= 4.5, URL/hex/hash/UUID shapes exempt, exactly the
#      shipped scanner's exemptions). ONE fenced exemption
#      class built in: lines of NovaSecrets.kt itself that are
#      detector definitions (the match sits inside a
#      Regex("""...""") literal) — a definition is a character
#      class and a quantifier; a value is a concrete token.
#      Beyond that class, the only exemptions are the NAMED
#      entries in gates/source_scan_exemptions.txt (design
#      §3.2: a checked-in gate input) — each keyed to one
#      entry, one detector, and the matched text's own shape,
#      so a different value at the same site still fails.
#      Any other hit fails.
#   G2 injected-value scan — no NOVA_BAKED_KEY_* environment
#      value (read from this process's environment, never
#      printed) appears in any bundle entry.
#   G3 structural — no NovaBakedKeyData.* entry; no build-out/
#      path; no binary extension; every entry under source/
#      com/, source/res/, or exactly source/AndroidManifest
#      .xml / source/INDEX.md; NovaBakedKeys.kt (mechanism)
#      PRESENT; its data twin absent.
#   G4 signer scan — zero exemptions: no keystore/PEM/PKCS
#      entry names, no concrete private-key body anywhere
#      (a BEGIN line with no regex brackets, followed by a
#      base64 body), no workshop signing identifiers.
#
# Usage: source_scan.py <bundle.zip> <project-dir>
# Exit 0 = all four legs PASS. Hit lines name file:line and
# the detector — never a matched value.
import math
import os
import re
import sys
import zipfile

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

SECRETS_ENTRY = "source/com/nova/agent/NovaSecrets.kt"
BINARY_EXTS = (".dex", ".class", ".jar", ".zip", ".png", ".so", ".orig",
               ".keystore", ".jks", ".p12", ".pem", ".apk")
SIGNER_NAMES = (".keystore", ".jks", ".p12", ".pem")
SIGNER_STRINGS = ("debug.keystore", "androiddebugkey")
CONCRETE_KEY = re.compile(r"-----BEGIN [A-Z ]*PRIVATE KEY-----\s*\n\s*[A-Za-z0-9+/=]{20,}")


def shannon(s: str) -> float:
    freq = {}
    for c in s:
        freq[c] = freq.get(c, 0) + 1
    e = 0.0
    for n in freq.values():
        p = n / len(s)
        e -= p * (math.log(p) / math.log(2))
    return e


def in_detector_literal(line: str, start: int, end: int) -> bool:
    """True when the span [start,end) sits inside a Regex(\"\"\"...\"\"\")
    literal on this line — the one fenced G1 exemption shape."""
    i = line.find('Regex("""')
    if i < 0:
        return False
    lit_start = i + len('Regex("""')
    lit_end = line.find('""")', lit_start)
    if lit_end < 0:
        lit_end = len(line)
    return start >= lit_start and end <= lit_end


def g1_scan(name: str, text: str):
    """Yield (line_no, detector, matched_text) hits for one
    entry's text. The Regex-literal exemption class of
    NovaSecrets.kt is applied here; named exemptions from
    gates/source_scan_exemptions.txt are applied by main()."""
    lines = text.splitlines()
    hits = []

    def in_def(lineno: int, start: int, end: int) -> bool:
        if name != SECRETS_ENTRY:
            return False
        return in_detector_literal(lines[lineno - 1], start, end)

    for lineno, line in enumerate(lines, 1):
        for dname, rx in DETECTORS:
            for m in rx.finditer(line):
                if not in_def(lineno, m.start(), m.end()):
                    hits.append((lineno, dname, m.group(0)))
        for m in ASSIGNED.finditer(line):
            if m.group(2).startswith("•"):
                continue
            if not in_def(lineno, m.start(), m.end()):
                hits.append((lineno, f"Assigned secret ({m.group(1).lower()})",
                             m.group(2)))
    # Private-key blocks + entropy run over the whole text
    # (the shipped scanner's own order and scope).
    for m in PRIVATE_KEY.finditer(text):
        lineno = text.count("\n", 0, m.start()) + 1
        ls = text.rfind("\n", 0, m.start()) + 1
        if not in_def(lineno, m.start() - ls, m.end() - ls):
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
        ls = text.rfind("\n", 0, m.start()) + 1
        if not in_def(lineno, m.start() - ls, m.end() - ls):
            hits.append((lineno, "High-entropy token", v))
    return hits


def load_exemptions():
    """gates/source_scan_exemptions.txt, beside this script:
    entry <TAB> detector <TAB> matched-shape <TAB> reason."""
    path = os.path.join(os.path.dirname(os.path.abspath(__file__)),
                        "source_scan_exemptions.txt")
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
    bundle_path, _proj = sys.argv[1], sys.argv[2]
    z = zipfile.ZipFile(bundle_path)
    names = z.namelist()
    entries = {n: z.read(n) for n in names}
    failures = []

    # ---- G1: pattern scan
    exemptions = load_exemptions()
    g1_hits = []
    g1_exempted = []
    for name in names:
        text = entries[name].decode("utf-8", errors="replace")
        for ln, d, matched in g1_scan(name, text):
            def shape_ok(shape: str, value: str) -> bool:
                # "=x" in the exemptions file means the matched
                # text must EQUAL x; a bare shape is a substring.
                return value == shape[1:] if shape.startswith("=") else shape in value
            ex = next((e for e in exemptions
                       if e[0] == name and e[1] == d and shape_ok(e[2], matched)), None)
            if ex:
                g1_exempted.append((name, ln, d, ex[3]))
            else:
                g1_hits.append((name, ln, d))
    if g1_hits:
        for name, ln, d in g1_hits[:20]:
            failures.append(f"G1: {name}:{ln}: {d}")
    print(f"G1 pattern scan: {'FAIL' if g1_hits else 'PASS'} "
          f"({len(g1_hits)} hits; {len(g1_exempted)} named exemptions exercised)")
    for name, ln, d, reason in g1_exempted:
        print(f"    exempted: {name}:{ln}: {d} — {reason}")

    # ---- G2: injected-value scan (values never printed)
    g2_hits = []
    for env_name, value in sorted(os.environ.items()):
        if not env_name.startswith("NOVA_BAKED_KEY_") or not value:
            continue
        vb = value.encode("utf-8")
        for name in names:
            if vb in entries[name]:
                g2_hits.append((env_name, name))
    if g2_hits:
        for env_name, name in g2_hits:
            failures.append(f"G2: injected value of {env_name} present in {name}")
    print(f"G2 injected-value scan: {'FAIL' if g2_hits else 'PASS'} "
          f"({len(g2_hits)} hits)")

    # ---- G3: structural assertions
    g3 = []
    native = ("source/native/recovery.rs", "source/native/build.sh")
    for path in native:
        if names.count(path) != 1:
            g3.append(f"expected one native input: {path}")
        elif entries[path] != open(os.path.join(_proj, "..", path[7:]), "rb").read():
            g3.append(f"native input differs from source: {path}")
    for name in names:
        base = os.path.basename(name)
        if base.startswith("NovaBakedKeyData."):
            g3.append(f"generated key-data file rides: {name}")
        if "build-out/" in name:
            g3.append(f"build-out path rides: {name}")
        if name.lower().endswith(BINARY_EXTS):
            g3.append(f"binary-extension entry rides: {name}")
        if not (name.startswith("source/com/") or name.startswith("source/res/")
                or name in native or name in ("source/AndroidManifest.xml", "source/INDEX.md")):
            g3.append(f"entry outside the bundle's roots: {name}")
    if "source/com/nova/agent/NovaBakedKeys.kt" not in names:
        g3.append("NovaBakedKeys.kt (mechanism) ABSENT — bundle is not the shipped code")
    if g3:
        failures += [f"G3: {g}" for g in g3]
    print(f"G3 structural: {'FAIL' if g3 else 'PASS'} ({len(g3)} violations)")

    # ---- G4: signer scan, zero exemptions
    g4 = []
    for name in names:
        if any(s in name.lower() for s in SIGNER_NAMES):
            g4.append(f"signer-material entry name: {name}")
        text = entries[name].decode("utf-8", errors="replace")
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
        failures += [f"G4: {g}" for g in g4]
    print(f"G4 signer scan: {'FAIL' if g4 else 'PASS'} ({len(g4)} hits)")

    if failures:
        print("SOURCE SCAN GATE: FAIL")
        for f in failures:
            print("  " + f)
        return 1
    print("SOURCE SCAN GATE: PASS (G1-G4)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
