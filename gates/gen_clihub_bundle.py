#!/usr/bin/env python3
# CLI-Anything lane: generate assets/nova-clihub.zip — the
# CLI-Hub + first-set harness bundle she carries into her
# Linux (INSPECTION-AND-DESIGN.md §4 in the lane record).
# The bundle is generated from the tree's checked-in clihub/
# cargo at build time, like vc137's indexes bundle: the
# cargo is the staged site tree + registry snapshots +
# harnesses.json manifest, byte-copied unchanged (the
# generator validates shape and scans, it never edits a
# cargo byte). The bundle's SHA-256 is stamped by build.sh
# into the generated NovaCliHubPin.
#
# This generator IS a scan gate (the indexes mould): the
# secret-shape detectors below run over EVERY member — a
# hit exits 1 and build.sh stops. The cargo is third-party
# code of record + Nova-authored furniture; credentials of
# any kind never ride it (the lane bakes, stores and passes
# NO key — design §5.3).
#
# Bundle layout: every member is prefixed "clihub/" (the
# extraction leg's prefix rule, NovaLinuxCore
# .isSafeCliHubPath): clihub/site/<packages>, clihub/
# registry.json, clihub/public_registry.json, clihub/
# harnesses.json, clihub/DEPS.json, clihub/VERSION.
#
# The zip is byte-deterministic (sorted entries, fixed
# 1980-01-01 timestamps, fixed attrs, deflate -9): the same
# tree produces the same bundle, so the pin is stable
# across rebuilds of an unchanged tree.
#
# Usage: gen_clihub_bundle.py <clihub-dir> <versionCode> <out.zip>
# Writes <out.zip> and <out.zip>.sha256 (the pin sidecar).
import hashlib
import json
import os
import re
import sys
import zipfile

# Secret-shape detectors (G1/G2/G4 in spirit, transcribed
# for this cargo): provider key shapes, private keys, and
# her lineage signer fingerprint. Any hit refuses the bundle.
DETECTORS = [
    ("openai-style key", re.compile(rb"sk-[A-Za-z0-9_-]{20,}")),
    ("github token", re.compile(rb"gh[pousr]_[A-Za-z0-9]{20,}")),
    ("aws access key", re.compile(rb"AKIA[0-9A-Z]{16}")),
    ("private key block", re.compile(rb"-----BEGIN (RSA |EC |OPENSSH )?PRIVATE KEY-----")),
    ("bearer token literal", re.compile(rb"Bearer [A-Za-z0-9._-]{24,}")),
    ("lineage signer sha256", re.compile(rb"0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6")),
]

REQUIRED_TOP = {"site", "registry.json", "public_registry.json",
                "harnesses.json", "DEPS.json", "VERSION"}
FIRST_SET = {"mermaid", "live2d", "intelwatch"}


def main():
    src, _vc, out_zip = sys.argv[1], sys.argv[2], sys.argv[3]
    members = []
    for root, dirs, files in os.walk(src):
        dirs.sort()
        for f in sorted(files):
            full = os.path.join(root, f)
            rel = os.path.relpath(full, src).replace(os.sep, "/")
            members.append(("clihub/" + rel, full))
    if not members:
        print("FATAL: clihub cargo is empty")
        return 1
    top = {m.split("/")[1] for m, _ in members}
    missing = REQUIRED_TOP - top
    if missing:
        print(f"FATAL: clihub cargo missing top-level members: {sorted(missing)}")
        return 1
    # The manifest must name exactly the first set, and each
    # named module must exist in the site tree.
    manifest = json.load(open(os.path.join(src, "harnesses.json")))
    names = {h["name"] for h in manifest.get("harnesses", [])}
    if names != FIRST_SET:
        print(f"FATAL: harnesses.json names {sorted(names)}, expected the first set {sorted(FIRST_SET)}")
        return 1
    member_set = {m for m, _ in members}
    for h in manifest["harnesses"]:
        mod_path = "clihub/site/" + h["module"].replace(".", "/") + ".py"
        if mod_path not in member_set:
            print(f"FATAL: harness {h['name']} module {mod_path} not in cargo")
            return 1
    # Scan every member.
    for arc, full in members:
        with open(full, "rb") as fh:
            data = fh.read()
        for label, rx in DETECTORS:
            if rx.search(data):
                print(f"FATAL: secret scan hit ({label}) in {arc} — bundle refused")
                return 1
    # Deterministic zip.
    with zipfile.ZipFile(out_zip, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        for arc, full in members:
            info = zipfile.ZipInfo(arc, date_time=(1980, 1, 1, 0, 0, 0))
            info.external_attr = 0o644 << 16
            info.create_system = 3
            with open(full, "rb") as fh:
                z.writestr(info, fh.read())
    sha = hashlib.sha256(open(out_zip, "rb").read()).hexdigest()
    with open(out_zip + ".sha256", "w") as fh:
        fh.write(sha + "\n")
    print(f"clihub bundle: {len(members)} members, sha256 {sha}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
