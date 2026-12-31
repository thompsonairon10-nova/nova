#!/usr/bin/env python3
"""One-command Nova APK build (owner setup, 2026-12-20).

Usage:
  ./build-apk              build + verify only (install HELD)
  ./build-apk --install    build + verify + install -r on the connected phone

Everything secret stays in-process: vault values are decrypted here and
passed to build.sh via environment only. Nothing is printed. Pairing is
never touched (OpenCode auto-seed intentionally skipped; phone pairs via
its normal link flow). Signing uses the lineage keystore matching the
installed app. This replaces the per-version bake-vcNNN-run.py copies.
"""
import base64
import json
import os
import re
import shutil
import subprocess
import sys
import time

HOME = os.path.expanduser("~")
NOVA = os.path.dirname(os.path.abspath(__file__))
TOOLCHAIN = f"{HOME}/workspace/nova-apk/toolchain"
MANIFEST = f"{NOVA}/project/AndroidManifest.xml"
FINAL = f"{NOVA}/build/Nova-parity-dev.apk"
VAULT_JSON = f"{HOME}/.nova-cli/memory/vault.json"
VAULT_KEY = f"{HOME}/.nova-cli/.vault-key"
PAIR_CODE = f"{HOME}/.nova-cli/pair-code.txt"
KEYSTORE = f"{HOME}/workspace/nova-apk/debug.keystore"
JDKBIN = f"{TOOLCHAIN}/jdk17/bin"
AAPT2 = f"{TOOLCHAIN}/build-tools-35/android-15/aapt2"
APKSIGNER = f"{TOOLCHAIN}/build-tools-35/android-15/apksigner"
ADB = shutil.which("adb") or f"{HOME}/platform-tools/adb"
LOGDIR = f"{NOVA}/build-out"
os.makedirs(LOGDIR, exist_ok=True)

LOG = None


def note(m):
    line = f"[{time.strftime('%H:%M:%S')}] {m}"
    print(line, flush=True)
    if LOG:
        LOG.write(line + "\n")


def fatal(m):
    note(f"FATAL: {m}")
    sys.exit(1)


def vault_get(name):
    # Same in-process route as the sealed bake drivers (Node AES-256-GCM).
    js = (
        "const fs=require('fs'),c=require('crypto');"
        f"const k=Buffer.from(fs.readFileSync('{VAULT_KEY}','utf8').trim(),'base64');"
        f"const v=JSON.parse(fs.readFileSync('{VAULT_JSON}','utf8'));const e=v.entries['{name}'];"
        "const d=c.createDecipheriv('aes-256-gcm',k,Buffer.from(e.iv,'base64'));"
        f"d.setAAD(Buffer.from('{name}','utf8'));"
        "d.setAuthTag(Buffer.from(e.tag,'base64'));"
        "process.stdout.write(Buffer.concat([d.update(Buffer.from(e.data,'base64')),d.final()]).toString('utf8'));"
    )
    r = subprocess.run(["node", "-e", js], capture_output=True, text=True, timeout=30)
    if r.returncode != 0:
        raise RuntimeError("vault decrypt failed")
    return r.stdout


def signer_digest(apk):
    # apksigner is a shell launcher.  Keep certificate inspection on the
    # same JDK17 route as build.sh; the build child gets this env explicitly,
    # but the parent process does not necessarily have `java` on PATH.
    signer_env = os.environ.copy()
    signer_env.update({
        "JAVA_HOME": f"{TOOLCHAIN}/jdk17",
        "PATH": f"{JDKBIN}:" + signer_env.get("PATH", ""),
    })
    r = subprocess.run([APKSIGNER, "verify", "--print-certs", apk],
                       capture_output=True, text=True, env=signer_env, timeout=180)
    if r.returncode != 0:
        detail = ((r.stderr or "") + (r.stdout or "")).strip().splitlines()
        raise RuntimeError("apksigner verify failed: " + (detail[-1][:200] if detail else "no diagnostic"))
    m = re.search(r"SHA-256 digest:\s*([0-9A-Fa-f:]+)", (r.stdout or "") + (r.stderr or ""))
    if not m:
        raise RuntimeError("apksigner returned no SHA-256 certificate digest")
    return m.group(1).replace(":", "").lower()


def main():
    global LOG
    install_flag = "--install" in sys.argv[1:]

    manifest = open(MANIFEST, encoding="utf-8").read()
    vc = re.search(r'android:versionCode="(\d+)"', manifest)
    vn = re.search(r'android:versionName="([^"]+)"', manifest)
    if not vc or not vn:
        fatal("could not read version from AndroidManifest.xml")
    VC, VN = vc.group(1), vn.group(1)

    LOG = open(f"{LOGDIR}/build-apk-vc{VC}.log", "a", buffering=1)
    note(f"=== build-apk start vc{VC} ({VN}) install={'yes' if install_flag else 'HELD'} ===")

    # Terminal-history contract test when the terminal file changed (AGENTS.md).
    st = subprocess.run(["git", "-C", NOVA, "status", "--porcelain"],
                        capture_output=True, text=True).stdout
    if "NovaMainActivity.kt" in st:
        t = subprocess.run(["python3", "tests/test_phone_terminal_history_contract.py"],
                           cwd=NOVA, capture_output=True, text=True, timeout=300)
        if t.returncode != 0:
            fatal("phone terminal history contract test FAILED (see output above run manually)")
        note("terminal history contract test: PASS")
    else:
        note("terminal history contract test: skipped (NovaMainActivity.kt unchanged)")

    checks = subprocess.run([sys.executable, "tests/release-recovery.py"], cwd=NOVA)
    if checks.returncode:
        fatal("Recovery regressions failed before signing")
    note("Recovery regression checks passed")
    # 1) Vault secrets in-process (values never printed).
    try:
        router = vault_get("openrouter_api_key")
        lineage_pass = vault_get("nova-lineage-keystore")
    except Exception as ex:
        fatal(f"vault decrypt failed: {type(ex).__name__}")
    if not router:
        fatal("vault entry openrouter_api_key is empty")
    try:
        el = vault_get("elevenlabs_api_key")
    except Exception:
        el = ""
    try:
        nvidia = vault_get("nvidia_api_key")
    except Exception:
        nvidia = ""
    note(f"vault: openrouter loaded=yes lineage loaded=yes elevenlabs={'yes' if el else 'no'} nvidia={'yes' if nvidia else 'no'}")

    # 2) Pair-code inner secret (never the whole code string).
    code = open(PAIR_CODE, encoding="utf-8").read().strip()
    if not code.startswith("NOVA1-"):
        fatal("pair-code prefix mismatch")
    payload = code[len("NOVA1-"):].rstrip("=")
    payload += "=" * ((4 - len(payload) % 4) % 4)
    try:
        rec = json.loads(base64.urlsafe_b64decode(payload))
    except Exception:
        fatal("pair-code decode failed")
    if rec.get("v") != 1:
        fatal("pair-code version != 1")
    inner = rec.get("s", "")
    if len(inner) < 16:
        fatal("INNER secret too short")
    note("pair-code: v=1 inner_len>=16 OK")

    # 3) OpenCode auto-seed intentionally skipped: no mint, no pairing/token changes.
    note("opencode auto-seed: intentionally omitted; no pairing/token changes")

    # 4) Child environment for build.sh (values in env only).
    env = dict(os.environ)
    env.update({
        "PATH": f"{HOME}/platform-tools:{HOME}/bin:{JDKBIN}:" + env.get("PATH", ""),
        "JAVA_HOME": f"{TOOLCHAIN}/jdk17",
        "NOVA_BAKED_KEY_OPENROUTER": router,
        "NOVA_BAKED_KEY_ELEVENLABS": el,
        **({"NOVA_BAKED_KEY_NVIDIA": nvidia} if nvidia else {}),
        "NOVA_BAKED_PAIR_HOST": "100.109.8.46",
        "NOVA_BAKED_LINK_SECRET": inner,
        "NOVA_SKIP_OPENCODE_BAKE": "1",
        "NOVA_KEYSTORE": KEYSTORE,
        "NOVA_KEY_ALIAS": "nova-lineage",
        "NOVA_KS_PASS": lineage_pass,
        "NOVA_KEY_PASS": lineage_pass,
    })

    # 5) Signing preflight (fail in seconds on a bad password).
    kt = subprocess.run([f"{JDKBIN}/keytool", "-list", "-keystore", KEYSTORE,
                         "-storepass", lineage_pass, "-alias", "nova-lineage"],
                        capture_output=True, text=True, env=env, timeout=60)
    if kt.returncode != 0:
        fatal("signing preflight failed (keystore/password/alias mismatch)")
    note("signing preflight: PASS (alias nova-lineage)")

    # 6) Full build via build.sh with the injected env.
    note("build: starting bash build.sh (foreground, ~7 min)...")
    t0 = time.time()
    br = subprocess.run(["bash", "build.sh"], cwd=NOVA, env=env,
                        capture_output=True, text=True)
    open(f"{LOGDIR}/build-apk-vc{VC}-build-stdout.txt", "w").write(br.stdout or "")
    open(f"{LOGDIR}/build-apk-vc{VC}-build-stderr.txt", "w").write(br.stderr or "")
    note(f"build: exit={br.returncode} elapsed={int(time.time() - t0)}s")
    if br.returncode != 0:
        fat = [l for l in ((br.stdout or "") + (br.stderr or "")).splitlines() if "FATAL" in l]
        for l in fat[:5]:
            note("GATE: " + l[:240])
        fatal("build.sh failed (full output in build-out/build-apk-vc%s-build-*.txt)" % VC)
    if not os.path.exists(FINAL):
        fatal("FINAL apk missing after build")
    note("BUILD OK")

    # 7) Badging must equal manifest.
    b = subprocess.run([AAPT2, "dump", "badging", FINAL], capture_output=True, text=True)
    m = re.search(r"versionCode='(\d+)' versionName='([^']+)'", b.stdout or "")
    if not m or m.group(1) != VC or m.group(2) != VN:
        fatal(f"badging mismatch vs manifest (got {m.group(0) if m else 'UNPARSED'})")
    note(f"badging: PASS versionCode='{VC}' versionName='{VN}'")

    # 8) Signer must match the installed lineage cert.
    new_sig = signer_digest(FINAL)
    ref = f"{HOME}/workshop/installed-218.apk"
    ref_sig = signer_digest(ref) if os.path.exists(ref) else ""
    match = bool(new_sig) and (not ref_sig or new_sig == ref_sig)
    note(f"signer: prefix={new_sig[:8]} match={'MATCH' if match else 'MISMATCH'}")
    if not match:
        fatal("signer does not match installed lineage cert - do not install")
    note(f"apk: {FINAL} size_mb={os.path.getsize(FINAL) // 1000000}")

    # 9) Install only when explicitly requested with --install.
    if install_flag:
        devs = subprocess.run([ADB, "devices"], capture_output=True, text=True, timeout=30).stdout
        serials = [l.split()[0] for l in devs.splitlines()[1:] if l.strip().endswith("device")]
        if not serials:
            fatal("no adb device connected - connect the phone, then rerun with --install")
        serial = serials[0]
        note(f"install: adb -s {serial} install -r (same signer, data preserved)...")
        ins = subprocess.run([ADB, "-s", serial, "install", "-r", FINAL],
                             capture_output=True, text=True, timeout=900)
        out = ((ins.stdout or "") + (ins.stderr or "")).strip().splitlines()
        note(f"install: rc={ins.returncode} {out[-1][:160] if out else ''}")
        if ins.returncode != 0:
            fatal("adb install failed")
        d = subprocess.run([ADB, "-s", serial, "shell", "dumpsys", "package", "com.nova.agent"],
                           capture_output=True, text=True, timeout=60).stdout
        vm = re.search(r"versionCode=(\d+)", d)
        note(f"phone: versionCode={vm.group(1) if vm else 'UNPARSED'} (expected {VC})")
        if not vm or vm.group(1) != VC:
            fatal("phone version after install does not match manifest")
        note("INSTALL OK")
    else:
        note("adb: HELD - BUILD OK + install pending owner OK (rerun with --install to install)")

    note(f"=== build-apk COMPLETE vc{VC} ===")


if __name__ == "__main__":
    main()
