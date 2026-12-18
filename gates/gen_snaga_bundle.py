#!/usr/bin/env python3
# Snaga (build 63 freeze): generate assets/nova-snaga.zip —
# the Snaga registry she carries into her Linux (DESIGN-Q3.md
# + Q3-IMPL-PLAN.md in the lane record). The bundle is
# generated from the tree's checked-in snaga/ cargo at build
# time, like the CLI-Hub bundle (gen_clihub_bundle.py): the
# cargo is byte-copied unchanged (the generator validates
# shape and scans, it never edits a cargo byte). The bundle's
# SHA-256 is stamped by build.sh into the generated
# NovaSnagaPin.
#
# Cargo of record: runtime/nova_snaga.py (the registry CLI,
# self-locating), runtime/tool.wit, templates/rust_tool, and
# registry.json seeded EMPTY ({"version": 1, "tools": {}}) —
# the workshop registry names staged tools with workshop
# absolute paths in their manifests; none of that may leak
# on-device, so the shipped registry starts empty and her
# tools are created on the phone, in her own storage. The
# tools/ directory itself is created by the extraction leg.
#
# This generator IS a scan gate (the clihub mould): the
# secret-shape detectors run over EVERY member, plus a
# workshop-path detector (no absolute workshop path may ride
# the bundle) — any hit exits 1 and build.sh stops.
#
# Bundle layout: every member is prefixed "nova-snaga/" (the
# extraction leg's prefix rule, NovaLinuxCore
# .isSafeSnagaPath): nova-snaga/runtime/nova_snaga.py,
# nova-snaga/runtime/tool.wit, nova-snaga/templates/
# rust_tool, nova-snaga/registry.json.
#
# The zip is byte-deterministic (sorted entries, fixed
# 1980-01-01 timestamps, fixed attrs, deflate -9): the same
# tree produces the same bundle, so the pin is stable across
# rebuilds of an unchanged tree.
#
# Usage: gen_snaga_bundle.py <snaga-dir> <versionCode> <out.zip>
# Writes <out.zip> and <out.zip>.sha256 (the pin sidecar).
import hashlib
import json
import os
import re
import sys
import zipfile

# Secret-shape detectors (the clihub bundle's set, verbatim)
# plus the workshop-path detector this cargo adds.
DETECTORS = [
    ("openai-style key", re.compile(rb"sk-[A-Za-z0-9_-]{20,}")),
    ("github token", re.compile(rb"gh[pousr]_[A-Za-z0-9]{20,}")),
    ("aws access key", re.compile(rb"AKIA[0-9A-Z]{16}")),
    ("private key block", re.compile(rb"-----BEGIN (RSA |EC |OPENSSH )?PRIVATE KEY-----")),
    ("bearer <redacted> literal", re.compile(rb"Bearer [A-Za-z0-9._-]{24,}")),
    ("lineage signer sha256", re.compile(rb"0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6")),
    ("workshop absolute path", re.compile(rb"/home/hatch")),
]

REQUIRED_MEMBERS = {
    "nova-snaga/runtime/nova_snaga.py",
    "nova-snaga/runtime/tool.wit",
    "nova-snaga/templates/rust_tool",
    "nova-snaga/registry.json",
}


def main():
    src, _vc, out_zip = sys.argv[1], sys.argv[2], sys.argv[3]
    members = []
    for root, dirs, files in os.walk(src):
        # Python may create these while the build runs its earlier
        # documentation and verification tools. They are cache output,
        # not cargo, and must never make the deterministic bundle fail.
        dirs[:] = sorted(d for d in dirs if d != "__pycache__")
        for f in sorted(files):
            if f.endswith((".pyc", ".pyo")):
                continue
            full = os.path.join(root, f)
            rel = os.path.relpath(full, src).replace(os.sep, "/")
            members.append(("nova-snaga/" + rel, full))
    if not members:
        print("FATAL: snaga cargo is empty")
        return 1
    member_set = {m for m, _ in members}
    missing = REQUIRED_MEMBERS - member_set
    if missing:
        print(f"FATAL: snaga cargo missing members: {sorted(missing)}")
        return 1
    extra = member_set - REQUIRED_MEMBERS
    if extra:
        print(f"FATAL: snaga cargo carries unexpected members: {sorted(extra)}")
        return 1
    # The seed registry must be exactly the empty registry —
    # a staged tool (or a workshop path in a manifest) riding
    # the bundle is the leak this gate exists to stop.
    seed = json.load(open(os.path.join(src, "registry.json")))
    if seed.get("version") != 1 or seed.get("tools") != {}:
        print(f"FATAL: seed registry.json is not the empty registry: {seed!r}")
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
    print(f"snaga bundle: {len(members)} members, sha256 {sha}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
