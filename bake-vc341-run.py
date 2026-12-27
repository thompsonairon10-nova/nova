#!/usr/bin/env python3
"""Sealed vc341 bake driver. All secrets stay in process env only.
Prints gate lines only: lengths, HTTP status, JSON key names, BUILD OK/FATAL.
"""
import base64, json, os, re, subprocess, sys, time

NOVA=os.path.expanduser("~/nova")
HOME=os.path.expanduser("~")
VAULT_JSON=f"{HOME}/.nova-cli/memory/vault.json"
VAULT_KEY=f"{HOME}/.nova-cli/.vault-key"
PAIR_CODE=f"{HOME}/.nova-cli/pair-code.txt"
KEYSTORE=f"{HOME}/workspace/nova-apk/debug.keystore"
FINAL=f"{NOVA}/build/Nova-parity-dev.apk"
TOOLCHAIN=f"{HOME}/workspace/nova-apk/toolchain"
AAPT2=f"{TOOLCHAIN}/build-tools-extract/android-14/aapt2"
APKSIGNER=f"{TOOLCHAIN}/build-tools-35/android-15/apksigner"
ADB="adb"
LOGDIR=f"{NOVA}/build-out"; os.makedirs(LOGDIR, exist_ok=True)
LOG=f"{LOGDIR}/bake-vc341-run.log"
logf=open(LOG,"a",buffering=1)
def note(m):
    line=f"[{time.strftime('%H:%M:%S')}] {m}"; print(line,flush=True); logf.write(line+"\n")
def vault_get(name):
    # Node AES-256-GCM (same route as nova-mind.mjs vaultRecall); value stays in-process
    js = (
        "const fs=require('fs'),c=require('crypto');"
        f"const k=Buffer.from(fs.readFileSync('{VAULT_KEY}','utf8').trim(),'base64');"
        f"const v=JSON.parse(fs.readFileSync('{VAULT_JSON}','utf8'));const e=v.entries['{name}'];"
        "const d=c.createDecipheriv('aes-256-gcm',k,Buffer.from(e.iv,'base64'));"
        f"d.setAAD(Buffer.from('{name}','utf8'));".replace('{name}', name)
        +"d.setAuthTag(Buffer.from(e.tag,'base64'));"
        +"process.stdout.write(Buffer.concat([d.update(Buffer.from(e.data,'base64')),d.final()]).toString('utf8'));"
    )
    r=subprocess.run(["node","-e",js],capture_output=True,text=True,timeout=30)
    if r.returncode!=0: raise RuntimeError("vault decrypt failed")
    return r.stdout
def fatal(m):
    note("FATAL: "+m); sys.exit(3)

def main():
    note("=== vc341 sealed bake start (secrets in-env only) ===")
    # 1) vault secrets in-process
    try:
        router=vault_get("openrouter_api_key")
        lineage_pass=vault_get("nova-lineage-keystore")
    except Exception as ex:
        fatal(f"vault decrypt failed: {type(ex).__name__}")
    note(f"vault: openrouter len={len(router)} lineage-pass len={len(lineage_pass)}")
    try:
        el=vault_get("elevenlabs_api_key")
    except Exception:
        el=""
    note(f"vault: elevenlabs len={len(el)}")
    # 2) pair-code INNER secret
    code=open(PAIR_CODE).read().strip()
    if not code.startswith("NOVA1-"): fatal("pair-code prefix mismatch")
    payload=code[len("NOVA1-"):].rstrip("=")
    padded=payload+"="*((4-len(payload)%4)%4)
    rec=json.loads(base64.urlsafe_b64decode(padded))
    if rec.get("v")!=1: fatal("pair-code version != 1")
    inner=rec.get("s",""); inner_host=rec.get("h","")
    note(f"pair-code: v=1 host_field_len={len(inner_host)} port={rec.get('p')} inner_len={len(inner)}")
    if len(inner)<16: fatal("INNER secret too short")
    pair_host="100.109.8.46"
    # 3) OpenCode auto-seed intentionally skipped (vc339 pattern): no mint/redeem, no pairing changes.
    note("opencode auto-seed: intentionally omitted; no pairing/token changes")
    # 4) signing preflight (keytool list)
    jdkbin=f"{TOOLCHAIN}/jdk17/bin"
    env=dict(os.environ)
    env.update({
        "PATH": f"{HOME}/platform-tools:{HOME}/bin:{jdkbin}:"+env.get("PATH",""),
        "JAVA_HOME": f"{TOOLCHAIN}/jdk17",
        "NOVA_BAKED_KEY_OPENROUTER": router,
        "NOVA_BAKED_KEY_ELEVENLABS": el,
        "NOVA_BAKED_PAIR_HOST": pair_host,
        "NOVA_BAKED_LINK_SECRET": inner,
        "NOVA_SKIP_OPENCODE_BAKE": "1",
        "NOVA_KEYSTORE": KEYSTORE,
        "NOVA_KEY_ALIAS": "nova-lineage",
        "NOVA_KS_PASS": lineage_pass,
        "NOVA_KEY_PASS": lineage_pass,
    })
    kt=subprocess.run([f"{jdkbin}/keytool","-list","-keystore",KEYSTORE,"-storepass",lineage_pass,"-alias","nova-lineage"],capture_output=True,text=True,env=env)
    if kt.returncode!=0: fatal("keystore preflight failed (alias/password mismatch)")
    note("signing preflight: PASS (alias nova-lineage)")
    # 5) full build foreground
    note("build: starting bash build.sh full (foreground)...")
    t0=time.time()
    br=subprocess.run(["bash","build.sh"],cwd=NOVA,env=env,capture_output=True,text=True)
    open(f"{LOGDIR}/bake-vc341-build-stdout.txt","w").write(br.stdout or "")
    open(f"{LOGDIR}/bake-vc341-build-stderr.txt","w").write(br.stderr or "")
    tail=((br.stdout or "")+"\n"+(br.stderr or ""))[-2500:]
    for line in tail.splitlines()[-25:]: note("build-tail: "+line[:200])
    note(f"build: exit={br.returncode} elapsed={int(time.time()-t0)}s")
    if br.returncode!=0:
        fat=[l for l in ((br.stdout or "")+(br.stderr or "")).splitlines() if "FATAL" in l]
        for l in fat[:5]: note("GATE: "+l[:240])
        fatal("build.sh failed")
    if not os.path.exists(FINAL): fatal("FINAL apk missing after BUILD")
    note("BUILD OK")
    # 6) badging
    b=subprocess.run([AAPT2,"dump","badging",FINAL],capture_output=True,text=True)
    bl=b.stdout or ""
    m=re.search(r"versionCode='(\d+)' versionName='([^']+)'", bl)
    note(f"badging: {m.group(0) if m else 'UNPARSED'+str(b.returncode)}")
    # 7) signer digest
    def signer(apk):
        s=subprocess.run([APKSIGNER,"verify","--print-certs",apk],capture_output=True,text=True)
        mm=re.search(r"SHA-256 digest:\s*([0-9A-Fa-f:]+)", s.stdout)
        return mm.group(1).replace(":","").lower() if mm else ""
    new_sig=signer(FINAL)
    note(f"signer new: sha256_len={len(new_sig)} prefix={new_sig[:8]}")
    ref=f"{HOME}/workshop/installed-218.apk"
    if os.path.exists(ref):
        ref_sig=signer(ref)
        note(f"signer match vs installed-218 lineage: {'MATCH' if new_sig and new_sig==ref_sig else 'MISMATCH'}")
    sz=os.path.getsize(FINAL); note(f"apk: size_mb={sz//1000000}")
    # 8) HELD for owner OK — no install/launch
    note('adb: HELD — BUILD OK + install-pending-owner-OK')
    note('=== vc341 sealed bake COMPLETE ===')
if __name__=="__main__": main()
