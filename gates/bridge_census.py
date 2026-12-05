#!/usr/bin/env python3
"""Bridge-method census gate: every method in the census of record
(Phone-1's 132) plus the native union's delta must exist as a
method in the SIGNED APK's dex (dexdump name table)."""
import io
import re
import subprocess
import sys
import zipfile
import os
import tempfile

apk = sys.argv[1]
home = os.path.expanduser("~")
base_path = os.environ.get(
    "NOVA_BRIDGE_BASE", f"{home}/workspace/nova-fw-phone1/work/bridge-methods.txt"
)
delta_path = os.environ.get(
    "NOVA_BRIDGE_DELTA", f"{home}/workspace/nova-native/work/bridge-delta.txt"
)
dexdump = os.environ.get(
    "NOVA_DEXDUMP", f"{home}/workspace/nova-apk/toolchain/build-tools-extract/android-14/dexdump"
)
for label, path in (("base bridge census", base_path), ("native bridge delta", delta_path), ("dexdump", dexdump)):
    if not os.path.isfile(path):
        print(
            f"FATAL: {label} is missing: {path}. Set the corresponding "
            "NOVA_BRIDGE_BASE, NOVA_BRIDGE_DELTA, or NOVA_DEXDUMP environment variable.",
            file=sys.stderr,
        )
        sys.exit(2)
base = open(base_path, encoding="utf-8").read().split()
delta = [
    line.strip()
    for line in open(delta_path, encoding="utf-8")
    if line.strip() and not line.startswith("#")
]
# vc73 (owner order 2026-11-18, emergency builder removed): the
# delta's 20 eb* bridge methods no longer exist — NovaEmergencyBridge
# and its NovaBridge eb route are deleted — so they are retired from
# the census of record here. The local-models delta and the base 132
# are untouched; no other expectation is relaxed.
delta = [m for m in delta if not m.startswith("eb")]
# vc89 Change 2 (owner order 2026-11-18, privileged shell
# REMOVED at the root): the base 132 carries the nine shellPriv*
# doors of the v12.4 shell-privilege pair (bridge-methods.txt
# lines 102-110). NovaShellPriv, its doors and both its legs are
# deleted in vc89, so the nine are retired from the census of
# record here — the same in-script retirement vc73 applied to
# the eb* delta above; the frozen base file itself is not
# edited. The standing NEGATIVE check below (same change) fails
# any future build whose dex or manifest carries the subsystem
# again. No other expectation is relaxed.
base = [m for m in base if not m.startswith("shellPriv")]
# vc92 (owner fix-everything order 2026-11-19 + audit D-7): the 30
# @JavascriptInterface methods below are DELETED from NovaBridge —
# their only caller was the WebView page (assets/index.html),
# removed in vc73, and each had zero references in src/tests/gates/
# assets. They are retired from the census of record here — the
# same in-script retirement vc73/vc89 applied above; the frozen
# base/delta files themselves are not edited. No other expectation
# is relaxed.
VC92_D7_RETIRED = [
    "enableAccessibility", "attachmentSha256", "addHomeScreenShortcut",
    "localModelsStatus", "localModelDownloadStart", "localModelDownloadStatus",
    "localModelVerify", "appVersion", "exportHtml", "loadAttachment",
    "secretVaultStatus", "workServiceStart", "workServiceStop",
    "setAutoRotate", "setScreenTimeout", "setFontScale",
    "openDeveloperOptions", "requestPermissionFor",
    "openNotificationAccessSettings", "dismissAllNotifications",
    "getClipboard", "googleOAuthCancel", "shareText", "copyText",
    "isSecureStoreAvailable", "saveKey", "deleteKey", "getHealthStatus",
    "openHealthConnectStore", "requestHealthPermissions",
]
base = [m for m in base if m not in VC92_D7_RETIRED]
delta = [m for m in delta if m not in VC92_D7_RETIRED]
# vc94 (owner Order 12, 2026-11-19, "Build everything"): ALL
# connectors are REMOVED except AgentMail. NovaBridge's Gmail
# stack and the Google sign-in OAuth loopback are DELETED with
# the Google connector, so their seven bridge methods are
# retired from the census of record here — the same in-script
# retirement vc73/vc89/vc92 applied above; the frozen
# base/delta files themselves are not edited. The Wallet OAuth
# door (deliverOAuthResult) is NOT among them and stands. No
# other expectation is relaxed.
VC94_ORDER12_RETIRED = [
    "gmailList", "gmailProbe", "gmailRead", "gmailSearch",
    "gmailSend", "googleOAuthBegin", "googleOAuthOpen",
]
base = [m for m in base if m not in VC94_ORDER12_RETIRED]
delta = [m for m in delta if m not in VC94_ORDER12_RETIRED]
# vc212 (owner order 2026-12-01, "take out the whole local
# brain"): NovaBridge's local-brain pair — localBrainStart
# and localBrainPoll, the WebView bridge doors onto the
# on-device engine — are DELETED with the local brain entire,
# so the two are retired from the census of record here — the
# same in-script retirement vc73/vc89/vc92/vc94 applied above;
# the frozen base/delta files themselves are not edited. The
# census of record moves 95 -> 93. No other expectation is
# relaxed. (Registered as RP-212-1 in the lane DISPOSITIONS.md.)
VC212_RETIRED = [
    "localBrainStart", "localBrainPoll",
]
base = [m for m in base if m not in VC212_RETIRED]
delta = [m for m in delta if m not in VC212_RETIRED]
want = sorted(set(base) | set(delta))
names = set()
dex_blobs = []
manifest_blob = b""
with zipfile.ZipFile(apk) as z:
    dexes = [n for n in z.namelist() if re.fullmatch(r"classes\d*\.dex", n)]
    assert dexes, "no dex in APK"
    if "AndroidManifest.xml" in z.namelist():
        manifest_blob = z.read("AndroidManifest.xml")
    for d in dexes:
        blob = z.read(d)
        dex_blobs.append((d, blob))
        # Temp dir honours TMPDIR: this VM's /tmp is a 512 MB tmpfs
        # that parallel workers can fill (hit 2026-11-16).
        path = os.path.join(tempfile.gettempdir(), f"census-{os.path.basename(d)}")
        with open(path, "wb") as f:
            f.write(blob)
        out = subprocess.run([dexdump, path], capture_output=True).stdout.decode("utf-8", "replace")
        names |= set(re.findall(r"name\s+: '([^']+)'", out))
missing = [m for m in want if m not in names]
print(f"bridge census: {len(want)} methods of record, {len(names)} method names in dex, missing: {missing}")
if missing:
    sys.exit(1)
# vc89 Change 2 (owner order 2026-11-18) — standing NEGATIVE check:
# the privileged-shell subsystem removed in vc89 must never ship
# again silently (its absence from this census is how it slipped
# through vc88). FAIL if any trace of it appears in any shipped dex
# or in the shipped (binary) AndroidManifest.xml: its class names,
# its library package in either separator form, its provider and
# remote-process classes, its pairing-library names, or any of its
# shellPriv* bridge doors (the bare "shellPriv" prefix covers every
# door name). Dex strings are plain MUTF-8, so a raw byte scan sees
# class descriptors, method names and string literals alike; the
# binary manifest's string pool is scanned in both UTF-8 and
# UTF-16LE form.
forbidden = [
    "NovaShellPriv",
    "NovaAdbManager",
    "NovaAdbCert",
    "rikka/shizuku",
    "rikka.shizuku",
    "ShizukuProvider",
    "Shizuku",
    "RemoteProcess",
    "shellPriv",
]
# vc103 L4 correction, PRE-FREEZE (gate-expectation fence;
# sign-off = the owner's Scope A order, 2026-11-19 17:08 EST —
# "take Shizuku's way and make own to do it"): exactly two
# tokens leave the forbidden list above — "libadb" and
# "AbsAdbConnectionManager" — because vc103's own direct route
# vendors libadb-android under its Apache-2.0 election for the
# TLS-connect/shell leg (the pairing leg is written fresh; see
# the lane's SPIKE-RECORD). Every other vc89 negative stands
# untouched: the removed subsystem's own class names
# (NovaShellPriv, NovaAdbManager, NovaAdbCert), the third-party
# Shizuku traces in both separator forms, ShizukuProvider,
# Shizuku, RemoteProcess and the shellPriv door prefix all
# remain forbidden. In their place the POSITIVE census below
# requires vc103's own-named direct-route subsystem to be
# present — the new component ships under its own names or
# the build fails.
violations = []
for dex_name, blob in dex_blobs:
    for token in forbidden:
        if token.encode("utf-8") in blob:
            violations.append(f"{token} in {dex_name}")
for token in forbidden:
    if token.encode("utf-8") in manifest_blob or token.encode("utf-16-le") in manifest_blob:
        violations.append(f"{token} in AndroidManifest.xml")
print(f"bridge census negative check (vc89 Change 2): forbidden traces found: {violations}")
if violations:
    sys.exit(1)
# vc206 (Section B1 — owner order 2026-11-30 06:27 EST,
# "her helper out whole"): the vc103 L4 POSITIVE census
# below-the-line is RETIRED with the subsystem it proved.
# The helper (the direct route) is removed entire, so its
# presence requirement inverts, exactly as the vc89
# negative census above guards the subsystem vc89 removed:
# the helper's own class names are FORBIDDEN in the shipped
# dexes and the binary manifest, and the payload asset is
# forbidden in the APK. ONE name is deliberately NOT
# forbidden: NovaDirectApi — that file stands in the app
# for its tables (PERMISSIONS / PERMISSION_OPS / OPS /
# DIRECT_KINDS / OWN_PACKAGE), which serve standing roads
# (NovaPermState, NovaSecureSettings, NovaPhoneHands' doc);
# only the helper's machinery names are barred.
helper_forbidden = [
    "NovaDirectServer",
    "NovaDirectProvider",
    "NovaDirectLink",
    "NovaDirectAdb",
    "NovaDirectCert",
    "NovaDirectPair",
    "NovaSpake2",
    "NovaDirectBoot",
]
helper_violations = []
for dex_name, blob in dex_blobs:
    for token in helper_forbidden:
        if token.encode("utf-8") in blob:
            helper_violations.append(f"{token} in {dex_name}")
for token in helper_forbidden:
    if token.encode("utf-8") in manifest_blob or token.encode("utf-16-le") in manifest_blob:
        helper_violations.append(f"{token} in AndroidManifest.xml")
with zipfile.ZipFile(apk) as z:
    if "assets/nova-direct-payload.jar" in z.namelist():
        helper_violations.append("assets/nova-direct-payload.jar in APK")
print(f"bridge census vc206 check (Section B1): helper traces found: {helper_violations}")
if helper_violations:
    sys.exit(1)
print("bridge census: PASS")
