#!/usr/bin/env python3
# Gate build (device-proof gate, 2026-11-22): generate
# assets/promotion-gate.zip — the Nova Promotion Gate tool
# bundle, packaged from the tree's tools/promotion-gate/
# source at build time, so the shipped tool is the tree's
# tool by construction. The bundle is SEPARATE from the
# Linux payload closure and from her source-library bundle
# (gate design section 3.1): it extracts at setup to
# files/linux/tools/promotion-gate/<tool-version>/ under its
# own pin and marker.
#
# Entry layout: every entry is prefixed "promotion-gate/",
# so the extraction leg lands the package, VERSION, README
# and bundle-manifest.json under the version directory.
# bundle-manifest.json is generated here: the tool version
# plus every member's path, byte count and SHA-256 — the
# manifest the fixture and the report name.
#
# The zip is byte-deterministic (sorted entries, fixed
# 1980-01-01 timestamps, fixed attrs, deflate -9): the same
# tree produces the same bundle, so the SHA-256 build.sh
# stamps into the generated NovaGateToolPin is stable across
# rebuilds of an unchanged tree.
#
# The generator IS a gate (exit 1 stops the build):
#  - no copy of the sent reference scripts: no member named
#    verify_promotion_gate.py or generate_device_report.py,
#    and no member carrying the oracle's own code (its
#    verify_audit_log / GateReport definitions) — the sent
#    scripts are provenance and a conformance oracle in the
#    workshop, never shipped code;
#  - the name-rule scan over every text member (no forbidden
#    name in the tool's source or docs; functional names are
#    not present here at all);
#  - shape: VERSION present and non-empty, the package's six
#    modules present, no binary member types.
#
# Usage: gen_gate_bundle.py <tool-dir> <out.zip>
# Writes <out.zip> and <out.zip>.sha256 (the pin sidecar).
import hashlib
import json
import os
import sys
import zipfile

FIXED_DATE = (1980, 1, 1, 0, 0, 0)
BINARY_EXTS = {".dex", ".class", ".jar", ".zip", ".png", ".so",
               ".orig", ".keystore", ".jks", ".p12", ".pem", ".apk", ".pyc"}
FORBIDDEN_MEMBER_NAMES = {"verify_promotion_gate.py", "generate_device_report.py"}
ORACLE_CODE_MARKERS = (b"def verify_audit_log", b"class GateReport", b"def run_gate")
REQUIRED_MEMBERS = {
    "promotion-gate/VERSION",
    "promotion-gate/README.md",
    "promotion-gate/nova_promotion_gate/__init__.py",
    "promotion-gate/nova_promotion_gate/__main__.py",
    "promotion-gate/nova_promotion_gate/envelope.py",
    "promotion-gate/nova_promotion_gate/verifier.py",
    "promotion-gate/nova_promotion_gate/report.py",
    "promotion-gate/nova_promotion_gate/casefile.py",
    "promotion-gate/nova_promotion_gate/ledger.py",
}


def sha256(b: bytes) -> str:
    return hashlib.sha256(b).hexdigest()


def main() -> int:
    tool_dir, out_zip = sys.argv[1], sys.argv[2]
    members: dict[str, bytes] = {}
    for root, dirs, files in os.walk(tool_dir):
        dirs[:] = sorted(d for d in dirs if d != "__pycache__")
        for name in sorted(files):
            path = os.path.join(root, name)
            rel = os.path.relpath(path, tool_dir).replace(os.sep, "/")
            ext = os.path.splitext(name)[1].lower()
            if ext in BINARY_EXTS:
                print(f"FATAL: binary member type in the gate tool source: {rel}")
                return 1
            if name in FORBIDDEN_MEMBER_NAMES:
                print(f"FATAL: a sent reference script sits in the tool source: {rel}")
                return 1
            members[f"promotion-gate/{rel}"] = open(path, "rb").read()

    missing = REQUIRED_MEMBERS - set(members)
    if missing:
        print(f"FATAL: gate tool bundle is missing members: {sorted(missing)}")
        return 1

    version = members["promotion-gate/VERSION"].decode("utf-8").strip()
    if not version:
        print("FATAL: gate tool VERSION is empty")
        return 1

    for arc, data in members.items():
        for marker in ORACLE_CODE_MARKERS:
            if marker in data:
                print(f"FATAL: oracle code marker {marker!r} found in {arc} — "
                      "the reference scripts are an oracle, not shipped code")
                return 1
        if b"Muse" in data:
            # Name-rule scan, plain form: the forbidden name
            # must not appear in the tool's source or docs.
            # (No legitimate occurrence exists in this
            # package; functional provider names do not
            # occur here.)
            print(f"FATAL: forbidden name found in {arc} (name-rule scan)")
            return 1

    manifest = {
        "tool": "nova-promotion-gate",
        "version": version,
        "members": [
            {"path": arc, "bytes": len(data), "sha256": sha256(data)}
            for arc, data in sorted(members.items())
        ],
    }
    members["promotion-gate/bundle-manifest.json"] = (
        json.dumps(manifest, indent=2, ensure_ascii=False) + "\n"
    ).encode("utf-8")

    with zipfile.ZipFile(out_zip, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        for arc in sorted(members):
            info = zipfile.ZipInfo(arc, date_time=FIXED_DATE)
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o644 << 16
            z.writestr(info, members[arc])

    digest = sha256(open(out_zip, "rb").read())
    with open(out_zip + ".sha256", "w") as fh:
        fh.write(digest + "\n")
    print(f"gate tool bundle: {len(members)} members, version {version}, sha256 {digest}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
