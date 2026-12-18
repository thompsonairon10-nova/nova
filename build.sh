#!/bin/bash
# Nova NATIVE build (v15 line) — adapted from the frozen v14.0.0
# build.sh: same toolchain, same fences (kotlinc BEFORE javac, AAR
# classes extracted, generated library R classes before d8,
# hollow-jar guard, multi-dex packaging, .so STORED + zipalign
# -P 16, build-tools-35 signer ONLY, post-build badging ==
# manifest). Differences for the native build, each fenced in
# ~/workspace/nova-native/FENCE-RECORD.md:
#  - F-1: kotlinc runs by DIRECT java invocation of the compiler
#    main (daemon disabled, in-process) — the route the Step-0
#    spike proved in this VM.
#  - vc73 (owner order 2026-11-18): xz-1.10.jar's only consumer
#    was the emergency builder; with the builder removed the jar
#    leaves the javac classpath and the d8 inputs (it stays in
#    libs/ on disk, unused — no gate may claim it ships).
#  - The native-libs allowlist adds libnova_llama.so (local-models
#    engine) beside the two kept libs; INV-390 adds
#    liblitertlm_jni.so (LiteRT-LM engine for the .litertlm Gemma
#    pins, arm64-v8a only — the AAR's x86_64 .so is not shipped)
#    plus the litertlm-android AAR classes and its gson dependency.
#    vc212 (owner order 2026-12-01): BOTH local-brain engines leave
#    with the local brain — libnova_llama.so, liblitertlm_jni.so,
#    the litertlm-android AAR and NovaLitertBrain.java are removed
#    whole; libconscrypt_jni.so is the one native lib that ships.
#  - Page gates: vc73 (owner order 2026-11-18) RETIRES the
#    index.html byte-identity gate — the asset itself is
#    removed (NovaMigration's localStorage fallback no-ops
#    safely without it; every device of record migrated
#    natively through vc69–vc72). In place of the old page
#    gates: (b) a dex census over the 132-method bridge
#    inventory of record + the LM/F-6 delta (the EB delta is
#    retired in gates/bridge_census.py), (c) native face
#    assertions (launcher is NovaMainActivity; the brain and
#    chat classes are in the dex).
#  - vc73 (owner orders 2026-11-18): the emergency builder,
#    the embedded tunnel and the SSH stack are REMOVED. The
#    vc70 EB-FIX carrier set (proot + termux-exec + libtalloc
#    + libandroid-shmem + the vc72 libnova_eb_jvm launcher)
#    and the WireGuard carriers leave the native-libs
#    staging and the FATAL allowlist below; the tunnel AAR
#    and the sshj jar stack leave the library unions. The
#    needed_census gate itself STAYS for the remaining .so
#    set (conscrypt / llama / litertlm). (vc212: the set is
#    conscrypt alone — see the vc212 note above.)
#  - vc89 Change 2 (owner order 2026-11-18): the privileged-shell
#    subsystem (the shell-privilege pair and its self-host pairing
#    leg) is REMOVED at the root — its classes, its NovaBridge
#    doors, its manifest provider, and its four jars (including
#    the sun-security jar, whose only consumers were the deleted
#    pairing-leg classes) leave the javac classpath and the d8
#    inputs. gates/bridge_census.py carries a standing NEGATIVE
#    check for this subsystem so it cannot return silently.
#  - vc90 (owner orders 2026-11-18): Change 1 — builder-setup
#    narration reads the bridge's LIVE state and names only the
#    missing step (no F-Droid errand, no phantom Settings toggle;
#    the RUN_COMMAND grant is requested by Nova's own runtime
#    pop-up). Change 2 — the floating logo's working colour-cycle
#    / glow animation is REMOVED; the logo sits in its own
#    colours in every state. Change 3a — the in-chat voice call
#    is REMOVED entire (NovaCall + NovaCallReadout + wiring).
#    Change 3b — the self-knowledge corpus is REMOVED entire
#    (bundle, generator, NovaSelf consult machinery). Change 4 —
#    the AppFlow live preview is REMOVED entire (NovaAppFlow +
#    host + entry points); the work panel it once fed was
#    already removed in vc73 Amendment 9 and is censused absent.
set -eu
# vc96 (owner orders 2026-11-19): path-portable. The tree is
# located from this script's own path, so the delivered source
# builds from any checkout; the toolchain comes from
# NOVA_TOOLCHAIN (default: this workshop's layout); signing
# reads NOVA_KEYSTORE / NOVA_KS_PASS / NOVA_KEY_PASS /
# NOVA_KEY_ALIAS with the lineage debug values as documented
# defaults — same keystore, same certificate, installs over
# every shipped build unchanged. No release machinery: the
# public release is deleted by owner order (2026-11-19).
TREE=$(cd "$(dirname "$0")" && pwd)
# Refresh generated knowledge in a source checkout before packaging.
if [ -d "$TREE/.git" ] || [ -f "$TREE/.git" ]; then
  if command -v graphify >/dev/null 2>&1 || [ -x "$HOME/.local/bin/graphify" ]; then
    bash "$TREE/tools/refresh-repository-knowledge.sh"
  else
    echo "Graphify unavailable; refreshing document catalogs only. Refresh the graph before delivery." >&2
    (cd "$TREE" && python3 tools/build-document-index.py)
  fi
fi
python3 "$TREE/tests/test_phone_terminal_history_contract.py" || exit 1
TOOLCHAIN=${NOVA_TOOLCHAIN:-$HOME/workspace/nova-apk/toolchain}
export JAVA_HOME=$TOOLCHAIN/jdk17
export PATH=$JAVA_HOME/bin:$PATH
BT=$TOOLCHAIN/build-tools-extract/android-14
export PATH=$BT:$PATH
ZA=$TOOLCHAIN/build-tools-35/android-15/zipalign
AS35=$TOOLCHAIN/build-tools-35/android-15/apksigner
D8BT35=$TOOLCHAIN/build-tools-35/android-15/d8
ANDROID_JAR=$TOOLCHAIN/platform-extract/android-35/android.jar
KOTLIN_JAR=$TOOLCHAIN/kotlin-2.4.21/lib/kotlin-compiler.jar
PROJ=$TREE/project
OUT=$TREE/build-out/build
FINAL=$TREE/build/Nova-parity-dev.apk
chmod -R u+w "$OUT" 2>/dev/null || true
rm -rf "$OUT" || { echo "FATAL: could not clean $OUT (root-owned artifacts?) — remove build-out manually and rebuild." >&2; exit 1; }
mkdir -p "$OUT/classes" "$OUT/classes-kotlin" "$OUT/dex" "$OUT/gen" "$OUT/res-compiled" "$OUT/aar-classes" "$OUT/r-classes" "$OUT/r-src" "$(dirname "$FINAL")"

# vc118-A (Track A §3 + F10): the baked provider keys. The
# real key values reach the build ONLY through the
# environment (NOVA_BAKED_KEY_*), are turned into a generated
# Kotlin source under build-out/ ONLY (never the tree, never
# a log), and a build with no router key injected FAILS
# here — a keyless "baked" build never ships by accident.
# NOVA_BAKED_KEY_OPENROUTER is required (it backs both the
# nova-router and openrouter slots); NOVA_BAKED_KEY_GOOGLE
# bakes the Gemini section when supplied; NOVA_BAKED_KEY_OPENCODE
# separately bakes the OpenCode Console model key (not the paired-session token);
# NOVA_BAKED_KEY_OPENROUTER_PEER optionally gives the
# router slot a distinct OpenRouter key;
# NOVA_BAKED_KEY_ELEVENLABS optionally bakes her ElevenLabs
# voice key (the "elevenlabs" slot — NovaElevenLabs reads
# "" and falls back honestly in a build without it). (vc130: the
# OpenAI / Anthropic / Abliteration bake doors are REMOVED
# with those providers — no env name can bake a slot the
# build no longer carries.)
if [ -z "${NOVA_BAKED_KEY_OPENROUTER:-}" ]; then
  echo "FATAL: NOVA_BAKED_KEY_OPENROUTER is not set in the build environment — vc118-A bakes the provider keys in at build time, and a build with no router key injected must fail here rather than ship a keyless 'baked' build (Track A F10). Inject the key through the build environment (never the tree) and rebuild."
  exit 1
fi
# Signing preflight (fix-all): fail in seconds on a bad/missing
# keystore instead of after a full compile. Vars defined here
# once and reused at the sign step.
KEYSTORE=${NOVA_KEYSTORE:-$HOME/workspace/nova-apk/debug.keystore}
KS_PASS=${NOVA_KS_PASS:-android}
KEY_PASS=${NOVA_KEY_PASS:-android}
KEY_ALIAS=${NOVA_KEY_ALIAS:-androiddebugkey}
if [ ! -f "$KEYSTORE" ]; then
  if [ -z "${NOVA_ALLOW_NEW_KEYSTORE:-}" ]; then
    echo "FATAL: signing keystore not found at $KEYSTORE — refusing to silently generate a new signer (an install over any existing build would fail). Set NOVA_ALLOW_NEW_KEYSTORE=1 only for a fresh debug-signed install." >&2
    exit 1
  fi
  mkdir -p "$(dirname "$KEYSTORE")"
  keytool -genkeypair -v -keystore "$KEYSTORE" -storepass "$KS_PASS" -alias "$KEY_ALIAS" -keypass "$KEY_PASS" -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US" >/dev/null 2>&1 || { echo "FATAL: could not generate the explicitly-allowed new keystore." >&2; exit 1; }
fi
keytool -list -keystore "$KEYSTORE" -storepass "$KS_PASS" -alias "$KEY_ALIAS" >/dev/null 2>&1 || { echo "FATAL: keystore preflight failed (password/alias mismatch for $KEYSTORE) — fix the signing env before building." >&2; exit 1; }
# NovaLink's existing pairing remains required. OpenCode's optional
# auto-seed can be omitted explicitly when no valid saved OpenCode token
# exists; the app's normal OpenCode link flow remains available.
if [ -z "${NOVA_BAKED_PAIR_HOST:-}" ] || [ -z "${NOVA_BAKED_LINK_SECRET:-}" ]; then
  echo "FATAL: NovaLink baked pairing env incomplete (NOVA_BAKED_PAIR_HOST and NOVA_BAKED_LINK_SECRET are required)." >&2
  exit 1
fi
if [ -z "${NOVA_BAKED_OPENCODE_ORIGIN:-}" ] && [ -z "${NOVA_BAKED_OPENCODE_TOKEN:-}" ]; then
  if [ "${NOVA_SKIP_OPENCODE_BAKE:-}" != "1" ]; then
    echo "FATAL: OpenCode auto-seed is absent. Set NOVA_SKIP_OPENCODE_BAKE=1 to intentionally build without pre-seeding OpenCode; the phone can still pair through its normal link flow." >&2
    exit 1
  fi
  echo "OpenCode auto-seed: intentionally omitted; normal in-app link flow remains available."
elif [ -z "${NOVA_BAKED_OPENCODE_ORIGIN:-}" ] || [ -z "${NOVA_BAKED_OPENCODE_TOKEN:-}" ]; then
  echo "FATAL: partial OpenCode auto-seed; provide both origin and token or omit both with NOVA_SKIP_OPENCODE_BAKE=1." >&2
  exit 1
fi
if [ "${#NOVA_BAKED_LINK_SECRET}" -lt 16 ]; then
  echo "FATAL: NOVA_BAKED_LINK_SECRET is shorter than 16 chars — the app would silently never seed." >&2
  exit 1
fi
echo "=== baked keys: generate NovaBakedKeyData under build-out/ only ==="
# Value scan first: an injected value must never already sit
# in the shipped sources — values live in the environment
# and the generated build-out source, nowhere else.
for envname in NOVA_BAKED_KEY_OPENROUTER NOVA_BAKED_KEY_OPENROUTER_PEER NOVA_BAKED_KEY_GOOGLE NOVA_BAKED_KEY_OPENCODE NOVA_BAKED_KEY_ELEVENLABS NOVA_BAKED_PAIR_HOST NOVA_BAKED_LINK_SECRET NOVA_BAKED_OPENCODE_ORIGIN NOVA_BAKED_OPENCODE_TOKEN; do
  eval "bakedval=\${$envname:-}"
  if [ -n "$bakedval" ]; then
    if grep -rqF -e "$bakedval" "$PROJ/src" "$PROJ/assets"; then
      echo "FATAL: an injected baked-key value ($envname) appears under project/src or project/assets — key values live only in the build environment and the generated build-out source (Track A F10)"
      exit 1
    fi
  fi
done
echo "baked-key value scan: no injected value under project/src or project/assets: PASS"
# The mask is build-random (fresh every build); each value is
# XOR-masked with it and split into three fragments. Slot
# NAMES are printed below — never a value.
NOVA_BAKED_MASK_HEX=$(head -c 16 /dev/urandom | od -An -tx1 | tr -d ' \n')
export NOVA_BAKED_MASK_HEX
python3 - "$OUT/gen/NovaBakedKeyData.kt" <<'PYEOF'
import os, sys
out_path = sys.argv[1]
mask = bytes.fromhex(os.environ["NOVA_BAKED_MASK_HEX"])
def barr(bs):
    return "byteArrayOf(" + ", ".join(str(b if b < 128 else b - 256) for b in bs) + ")"
slots = []
def emit(slot, env_name):
    v = os.environ.get(env_name, "")
    if not v:
        return
    raw = v.encode("utf-8")
    masked = bytes(b ^ mask[i % len(mask)] for i, b in enumerate(raw))
    n = len(masked)
    cuts = [0, (n + 2) // 3, (2 * n + 2) // 3, n]
    frags = [masked[cuts[i]:cuts[i + 1]] for i in range(3)]
    slots.append('        "%s" to arrayOf(%s)' % (slot, ", ".join(barr(f) for f in frags)))
    print("baked slot generated: " + slot)
emit("openrouter", "NOVA_BAKED_KEY_OPENROUTER")
emit("nova-router", "NOVA_BAKED_KEY_OPENROUTER_PEER")
emit("google", "NOVA_BAKED_KEY_GOOGLE")
emit("opencode", "NOVA_BAKED_KEY_OPENCODE")
emit("elevenlabs", "NOVA_BAKED_KEY_ELEVENLABS")
emit("pair-host", "NOVA_BAKED_PAIR_HOST")
emit("link-secret", "NOVA_BAKED_LINK_SECRET")
emit("opencode-origin", "NOVA_BAKED_OPENCODE_ORIGIN")
emit("opencode-token", "NOVA_BAKED_OPENCODE_TOKEN")
body = """package com.nova.agent

/**
 * GENERATED by build.sh from the build environment - this
 * file exists only under build-out/ and is never part of
 * the tree. Each baked value is stored XOR-masked with a
 * build-random mask, split into fragments; NovaBakedKeys
 * reassembles a value only at call time. No value is
 * printed or logged anywhere.
 */
internal object NovaBakedKeyData {
    val MASK: ByteArray = %s
    val SLOTS: Map<String, Array<ByteArray>> = mapOf(
%s
    )
}
""" % (barr(mask), ",\n".join(slots))
with open(out_path, "w") as f:
    f.write(body)
PYEOF
[ -f "$OUT/gen/NovaBakedKeyData.kt" ] || { echo "FATAL: baked-key generation produced no NovaBakedKeyData.kt"; exit 1; }
if [ -e "$PROJ/src/com/nova/agent/NovaBakedKeyData.kt" ]; then
  echo "FATAL: NovaBakedKeyData.kt exists under project/src — the generated key source lives only under build-out/ (Track A F10)"
  exit 1
fi

# vc118-B (Track C0): the baked PUBLIC client identifiers for
# the connector OAuth/device legs — GitHub's OAuth client_id,
# Spotify's client_id, Dropbox's app key, Zoom's public client
# ID (NOVA_BAKED_CLIENT_GITHUB / _SPOTIFY / _DROPBOX / _ZOOM).
# These are public identifiers, NOT secrets: they name the app
# registration and authorise nothing alone, so the generated
# source holds them as plain constants (no masking — masking a
# public identifier would be theatre). Same discipline as the
# keys otherwise: values reach the build ONLY through the
# environment, the generated source lives ONLY under
# build-out/, an injected value must not appear under
# project/src or project/assets, and no value is printed.
# Absent = the entry is omitted and that connector's
# OAuth/device leg reads NOT_CONFIGURED honestly.
echo "=== baked clients: generate NovaBakedClientData under build-out/ only ==="
for envname in NOVA_BAKED_CLIENT_GITHUB NOVA_BAKED_CLIENT_SPOTIFY NOVA_BAKED_CLIENT_DROPBOX NOVA_BAKED_CLIENT_ZOOM NOVA_BAKED_CLIENT_YOUTUBE NOVA_BAKED_CLIENT_X; do
  eval "clientval=\${$envname:-}"
  if [ -n "$clientval" ]; then
    if grep -rqF -e "$clientval" "$PROJ/src" "$PROJ/assets"; then
      echo "FATAL: an injected baked-client value ($envname) appears under project/src or project/assets — client identifiers live only in the build environment and the generated build-out source"
      exit 1
    fi
  fi
done
echo "baked-client value scan: no injected value under project/src or project/assets: PASS"
python3 - "$OUT/gen/NovaBakedClientData.kt" <<'PYEOF'
import json, os, sys
out_path = sys.argv[1]
slots = []
def emit(cid, env_name):
    v = os.environ.get(env_name, "")
    if not v:
        return
    slots.append('        "%s" to %s' % (cid, json.dumps(v).replace("$", "\\$")))
    print("baked client generated: " + cid)
emit("github", "NOVA_BAKED_CLIENT_GITHUB")
emit("spotify", "NOVA_BAKED_CLIENT_SPOTIFY")
emit("dropbox", "NOVA_BAKED_CLIENT_DROPBOX")
emit("zoom", "NOVA_BAKED_CLIENT_ZOOM")
emit("youtube", "NOVA_BAKED_CLIENT_YOUTUBE")
emit("x", "NOVA_BAKED_CLIENT_X")
body = """package com.nova.agent

/**
 * GENERATED by build.sh from the build environment - this
 * file exists only under build-out/ and is never part of
 * the tree. The four PUBLIC client identifiers for the
 * connector OAuth/device legs, as plain constants: they
 * identify the app registration and authorise nothing on
 * their own. NovaBakedClients is the only reader.
 */
internal object NovaBakedClientData {
    val CLIENTS: Map<String, String> = mapOf(
%s
    )
}
""" % (",\n".join(slots))
with open(out_path, "w") as f:
    f.write(body)
PYEOF
[ -f "$OUT/gen/NovaBakedClientData.kt" ] || { echo "FATAL: baked-client generation produced no NovaBakedClientData.kt"; exit 1; }
if [ -e "$PROJ/src/com/nova/agent/NovaBakedClientData.kt" ]; then
  echo "FATAL: NovaBakedClientData.kt exists under project/src — the generated client source lives only under build-out/ (vc118-B Track C0)"
  exit 1
fi

echo "=== libraries: extract AAR classes ==="
# LD-2 freeze (build 56, 2026-11-23) — LAUNCH-DEFECT FIX: build 54
# vendored recyclerview-1.3.2 WITHOUT its transitive dependency
# androidx.customview:customview-poolingcontainer:1.0.0 (declared in
# recyclerview's own POM); RecyclerView's constructor calls
# PoolingContainer.setPoolingContainer, the class was defined
# nowhere in the baked dex, and builds 54+55 flash-closed on launch
# (NoClassDefFoundError at the first chat render). The official
# customview-poolingcontainer-1.0.0.aar (SHA-256 3584102f...e752,
# verified against Google's Maven) joins the union below; the
# Vc148DexClosureFixture gate now checks referenced-vs-defined
# closure over the baked dex in every battery. Investigation:
# nova-launch-defect/INVESTIGATION.md.
# Scrollfix lane (Stage B, 2026-11-22): recyclerview-1.3.2.aar and its one
# new transitive customview-1.0.0.aar join the AAR union — the virtualized
# chat list's artifact, vendored deliberately (the census impact is named
# in the lane's DESIGN.md §D1). Their R classes are NOT generated by the
# toolchain's gen-r-classes.py (its PKG map doesn't know them); the
# tree-local gates/gen_vendored_r.py generates them at build time into
# build-out's r-src, by the same road as the other ten (generated, never
# checked in, never carried in the vc125 source bundle — an in-src stub
# fails that bundle's G3 root law, as this lane's first proof build
# proved).
LIB_CP=""
LIB_DEX=""
for aar in "$PROJ/libs/activity-1.9.2.aar" "$PROJ/libs/connect-client-1.1.0.aar" "$PROJ/libs/core-1.19.1.aar" "$PROJ/libs/core-runtime-2.2.0.aar" "$PROJ/libs/lifecycle-livedata-core-2.6.1.aar" "$PROJ/libs/lifecycle-runtime-2.6.1.aar" "$PROJ/libs/lifecycle-viewmodel-2.6.1.aar" "$PROJ/libs/lifecycle-viewmodel-savedstate-2.6.1.aar" "$PROJ/libs/savedstate-1.2.1.aar" "$PROJ/libs/recyclerview-1.3.2.aar" "$PROJ/libs/customview-1.0.0.aar" "$PROJ/libs/customview-poolingcontainer-1.0.0.aar"; do
  name=$(basename "$aar" .aar)
  mkdir -p "$OUT/aar-classes/$name"
  unzip -o -q "$aar" -d "$OUT/aar-classes/$name" classes.jar
  LIB_CP="$LIB_CP:$OUT/aar-classes/$name/classes.jar"
  LIB_DEX="$LIB_DEX $OUT/aar-classes/$name/classes.jar"
done
# vc102 (v15.5.15): zxing-core-3.5.3.jar joins the plain-jar
# union — ZXing core (pure Java, zero deps) is the QR decoder
# for the PC link's pairing scan; it is compiled against AND
# dexed, like every other jar in this loop.
# vc103 (v15.5.16, owner Scope A order 2026-11-19 17:08 EST):
# libadb-android-3.1.1.jar and sun-security-android-1.1.jar
# RE-ENTER the plain-jar union for her OWN direct route (the
# ADB client leg that starts her privileged helper). libadb is
# vendored under its Apache-2.0 election (dual GPL-3.0/Apache-2.0;
# licence verified in the vc103 SPIKE-RECORD). This supersedes
# the vc89 removal below for these two jars only — the subsystem
# that returns is hers, written fresh in her own names; no
# third-party privileged-app integration returns with it.
for jar in collection-jvm-1.4.2.jar concurrent-futures-1.1.0.jar connect-client-external-protobuf-1.1.0.jar connect-client-proto-1.1.0.jar core-common-2.2.0.jar failureaccess-1.0.1.jar gson-2.14.0.jar guava-31.1-jre.jar kotlin-stdlib.jar kotlinx-coroutines-android-1.6.4.jar kotlinx-coroutines-core-jvm-1.6.4.jar lifecycle-common-2.6.1.jar zxing-core-3.5.3.jar libadb-android-3.1.1.jar sun-security-android-1.1.jar; do
  LIB_CP="$LIB_CP:$PROJ/libs/$jar"
  LIB_DEX="$LIB_DEX $PROJ/libs/$jar"
done
for jar in $LIB_DEX; do
  case "$jar" in
    *listenablefuture-9999.0-empty.jar) continue ;;
    "$OUT"/aar-classes/*) continue ;;
  esac
  class_count=$(unzip -l "$jar" 2>/dev/null | grep -c '\.class$' || true)
  if [ "$class_count" = "0" ]; then echo "FATAL: hollow jar passed to d8: $jar"; exit 1; fi
done
echo "hollow-jar guard: every dexed plain jar contributes >= 1 class"

# vc90 Change 3b (owner order 2026-11-18 20:45 EST): the
# self-knowledge bundle generation step is REMOVED with the
# corpus entire — no assets/self/ is generated or shipped, and
# gates/gen_self_bundle.py is deleted with it. Her standalone
# start texts (assets/phone-core.txt, assets/nova-contract.txt,
# read directly by NovaContext) are NOT the bundle and stay.
# vc125 AMENDMENT (owner order 2026-11-20 06:20 EST, accepted
# 06:24): the removal above still stands — no assets/self/,
# no description corpus, the negative census below still
# runs and still fails the build. What vc125 adds is a
# different thing under a different name: assets/
# nova-source.zip, her ACTUAL SOURCE generated from this
# tree at build time (gates/gen_source_bundle.py, scanned by
# gates/source_scan.py G1-G4), carried for FAILURE DIAGNOSIS
# and extracted read-only to files/linux/source/ by
# NovaLinux's source leg. The vc90 corpus described her; the
# vc125 bundle IS her code.

echo "=== aapt2 compile + link ==="
aapt2 compile --dir "$PROJ/res" -o "$OUT/res-compiled/res.zip"
VC=$(grep -m1 -o 'android:versionCode="[0-9]*"' "$PROJ/AndroidManifest.xml" | grep -o '[0-9]*')
VN=$(grep -m1 -o 'android:versionName="[^"]*"' "$PROJ/AndroidManifest.xml" | sed 's/.*="//; s/"$//')
MINSDK=$(grep -m1 -o 'android:minSdkVersion="[0-9]*"' "$PROJ/AndroidManifest.xml" | grep -o '[0-9]*')
TGSDK=$(grep -m1 -o 'android:targetSdkVersion="[0-9]*"' "$PROJ/AndroidManifest.xml" | grep -o '[0-9]*')
[ -n "$VC" ] && [ -n "$VN" ] && [ -n "$MINSDK" ] && [ -n "$TGSDK" ] || { echo "FATAL: could not read version/SDK from AndroidManifest.xml"; exit 1; }
echo "building versionCode=$VC versionName=$VN minSdk=$MINSDK targetSdk=$TGSDK"
if find "$PROJ/assets" \( -name '*.pyc' -o -name '__pycache__' \) | grep -q .; then
  echo "FATAL: *.pyc/__pycache__ present under assets/"; exit 1
fi
echo "=== vc125: source bundle (her own source, carried for failure diagnosis) ==="
# INSPECTION-AND-DESIGN (vc125) §§1-3: the bundle is generated
# from THIS tree at build time, so it is the shipped code by
# construction. gates/source_scan.py runs G1-G4 over it (any
# failure stops the build). The bundle's SHA-256 is stamped
# into a GENERATED source compiled with the tree below
# (NovaSourcePin) — the pin never sits in a bundled file: the
# bundle contains NovaLinux.kt, and a literal pin inside it
# would be a fixed-point impossibility (design §1.4).
python3 "$TREE/gates/gen_source_bundle.py" "$PROJ" "$VC" "$OUT/nova-source.zip" || { echo "FATAL: source bundle generation failed"; exit 1; }
python3 "$TREE/gates/source_scan.py" "$OUT/nova-source.zip" "$PROJ" || { echo "FATAL: source scan gate (G1-G4) failed — build stops"; exit 1; }
SOURCE_SHA=$(cat "$OUT/nova-source.zip.sha256")
cat > "$OUT/gen/NovaSourcePin.kt" <<EOF
package com.nova.agent

/* GENERATED by build.sh (vc125) — the source bundle's pin,
 * stamped from the bundle this build just generated and
 * scanned. Never checked in; never bundled (it lives in
 * build-out/gen, outside project/src). NovaLinuxCore's
 * SOURCE_SHA256 delegates here. */
internal object NovaSourcePin {
    const val SHA256: String = "$SOURCE_SHA"
    const val VERSION_CODE: Int = $VC
}
EOF
echo "source pin stamped: sha256 $SOURCE_SHA (versionCode $VC)"
echo "=== vc137: indexes bundle (her reference indexes, carried for consultation) ==="
# INSPECTION-AND-DESIGN (vc137) §2: the bundle is generated
# from the tree's indexes/ cargo (the eleven verified
# shelves, contents as-is) at build time, so the shipped
# shelves are the verified shelves by construction. The
# generator IS the scan gate (its header carries the
# design): G1 pattern scan + G2 injected-value scan + G4
# signer scan + the name-rule scan run over every member
# inside it, and any violation exits 1 and stops the
# build. The bundle's SHA-256 is stamped into a GENERATED
# source compiled with the tree below (NovaIndexesPin) —
# the pin never sits in a bundled file, the same
# fixed-point discipline as the source pin.
python3 "$TREE/gates/gen_indexes_bundle.py" "$TREE/indexes" "$VC" "$OUT/nova-indexes.zip" || { echo "FATAL: indexes bundle generation failed (generator is the G1-G4 + name gate)"; exit 1; }
INDEXES_SHA=$(cat "$OUT/nova-indexes.zip.sha256")
cat > "$OUT/gen/NovaIndexesPin.kt" <<EOF
package com.nova.agent

/* GENERATED by build.sh (vc137) — the indexes bundle's pin,
 * stamped from the bundle this build just generated and
 * scanned. Never checked in; never bundled (it lives in
 * build-out/gen, outside project/src). NovaLinuxCore's
 * INDEXES_SHA256 delegates here. */
internal object NovaIndexesPin {
    const val SHA256: String = "$INDEXES_SHA"
    const val VERSION_CODE: Int = $VC
}
EOF
echo "indexes pin stamped: sha256 $INDEXES_SHA (versionCode $VC)"
echo "=== clihub: CLI-Hub bundle (her agent-native CLIs, carried into her Linux) ==="
# CLI-Anything (build 61 freeze): the bundle is generated
# from the tree's checked-in clihub/ cargo (the staged site
# tree + registry snapshots + first-set manifest) at build
# time. The generator IS the scan gate (secret-shape
# detectors over every member; any hit stops the build).
# The bundle's SHA-256 is stamped into a GENERATED source
# compiled with the tree below (NovaCliHubPin) — the pin
# never sits in a bundled file, the same fixed-point
# discipline as the source/indexes pins.
python3 "$TREE/gates/gen_clihub_bundle.py" "$TREE/clihub" "$VC" "$OUT/nova-clihub.zip" || { echo "FATAL: clihub bundle generation failed (generator is the secret-scan gate)"; exit 1; }
CLIHUB_SHA=$(cat "$OUT/nova-clihub.zip.sha256")
cat > "$OUT/gen/NovaCliHubPin.kt" <<EOF
package com.nova.agent

/* GENERATED by build.sh (CLI-Anything, build 61 freeze) —
 * the CLI-Hub bundle's pin, stamped from the bundle this
 * build just generated and scanned. Never checked in; never
 * bundled (it lives in build-out/gen, outside project/src).
 * NovaLinuxCore's CLIHUB_SHA256 delegates here. */
internal object NovaCliHubPin {
    const val SHA256: String = "$CLIHUB_SHA"
    const val VERSION_CODE: Int = $VC
}
EOF
echo "clihub pin stamped: sha256 $CLIHUB_SHA (versionCode $VC)"
echo "=== snaga: Snaga bundle (her runtime-tool registry, carried into her Linux) ==="
# Snaga (build 63 freeze): the bundle is generated from the
# tree's checked-in snaga/ cargo (the registry CLI + WIT +
# template + the EMPTY seed registry) at build time. The
# generator IS the scan gate (secret-shape + workshop-path
# detectors over every member; any hit stops the build).
# The bundle's SHA-256 is stamped into a GENERATED source
# compiled with the tree below (NovaSnagaPin) — the pin
# never sits in a bundled file, the same fixed-point
# discipline as the source/indexes/clihub pins.
python3 "$TREE/gates/gen_snaga_bundle.py" "$TREE/snaga" "$VC" "$OUT/nova-snaga.zip" || { echo "FATAL: snaga bundle generation failed (generator is the secret-scan gate)"; exit 1; }
SNAGA_SHA=$(cat "$OUT/nova-snaga.zip.sha256")
cat > "$OUT/gen/NovaSnagaPin.kt" <<EOF
package com.nova.agent

/* GENERATED by build.sh (Snaga, build 63 freeze) —
 * the Snaga bundle's pin, stamped from the bundle this
 * build just generated and scanned. Never checked in; never
 * bundled (it lives in build-out/gen, outside project/src).
 * NovaLinuxCore's SNAGA_SHA256 delegates here. */
internal object NovaSnagaPin {
    const val SHA256: String = "$SNAGA_SHA"
    const val VERSION_CODE: Int = $VC
}
EOF
echo "snaga pin stamped: sha256 $SNAGA_SHA (versionCode $VC)"
echo "=== gate build: promotion-gate tool bundle (her device-proof gate tool) ==="
# GATE BUILD (device-proof gate design section 3.1): the Nova
# Promotion Gate tool package (tools/promotion-gate/) is
# packaged at build time as its own small pinned bundle,
# SEPARATE from the Linux payload closure and from her
# source-library bundle, so the shipped tool is the tree's
# tool by construction. The generator is a gate (no sent
# reference scripts inside, no oracle code, the name-rule
# scan, the required member set) and any violation stops
# the build. The bundle's SHA-256 and the tool version are
# stamped into a GENERATED source compiled with the tree
# below (NovaGateToolPin) — the pin never sits in a bundled
# file, the same fixed-point discipline as the source and
# indexes pins.
python3 "$TREE/gates/gen_gate_bundle.py" "$TREE/tools/promotion-gate" "$OUT/promotion-gate.zip" || { echo "FATAL: gate tool bundle generation failed (generator is the gate)"; exit 1; }
GATE_TOOL_SHA=$(cat "$OUT/promotion-gate.zip.sha256")
GATE_TOOL_VERSION=$(tr -d '[:space:]' < "$TREE/tools/promotion-gate/VERSION")
[ -n "$GATE_TOOL_VERSION" ] || { echo "FATAL: gate tool VERSION is empty"; exit 1; }
cat > "$OUT/gen/NovaGateToolPin.kt" <<EOF
package com.nova.agent

/* GENERATED by build.sh (gate build) — the promotion-gate
 * tool bundle's pin, stamped from the bundle this build
 * just generated and scanned. Never checked in; never
 * bundled (it lives in build-out/gen, outside project/src).
 * NovaLinuxCore's GATE_TOOL_SHA256 / GATE_TOOL_VERSION
 * delegate here. */
internal object NovaGateToolPin {
    const val SHA256: String = "$GATE_TOOL_SHA"
    const val VERSION: String = "$GATE_TOOL_VERSION"
}
EOF
echo "gate tool pin stamped: sha256 $GATE_TOOL_SHA (tool version $GATE_TOOL_VERSION)"
echo "=== vc136: kb bundle (her coding & debugging database, carried) ==="
# INSPECTION-AND-DESIGN (vc136) sections 3-6: the bundle is generated
# from THIS tree's checked-in kb/entries at build time.
# gates/gen_kb_bundle.py IS the scan gate: it validates every
# entry against the schema (whole set, no sampling), runs
# the name-rule scan, enforces the 4 MB raw budget, builds
# INDEX.md + MANIFEST.json and zips deterministically - any
# violation exits 1 and stops the build here. The bundle's
# SHA-256 is stamped into a GENERATED source compiled with
# the tree below (NovaKbPin) - the pin never sits in a
# bundled file (the vc125 fixed-point doctrine).
python3 "$TREE/gates/gen_kb_bundle.py" "$TREE/kb" "$VC" "$OUT/nova-kb.zip" || { echo "FATAL: kb bundle generation/scan gate failed - build stops"; exit 1; }
KB_SHA=$(cat "$OUT/nova-kb.zip.sha256")
cat > "$OUT/gen/NovaKbPin.kt" <<EOF
package com.nova.agent

/* GENERATED by build.sh (vc136) - the kb bundle's pin,
 * stamped from the bundle this build just generated and
 * validated. Never checked in; never bundled (it lives in
 * build-out/gen, outside project/src). NovaLinuxCore's
 * KB_SHA256 delegates here. */
internal object NovaKbPin {
    const val SHA256: String = "$KB_SHA"
    const val VERSION_CODE: Int = $VC
}
EOF
echo "kb pin stamped: sha256 $KB_SHA (versionCode $VC)"
aapt2 link -o "$OUT/unsigned.apk" -I "$ANDROID_JAR" --manifest "$PROJ/AndroidManifest.xml" -A "$PROJ/assets" "$OUT/res-compiled/res.zip" --min-sdk-version "$MINSDK" --target-sdk-version "$TGSDK" --version-code "$VC" --version-name "$VN"
ls -lh "$OUT/unsigned.apk"

echo "=== kotlinc (DIRECT java route, fence F-1; BEFORE javac) ==="
# Mixed compilation: the .java sources ride along so kotlinc can
# resolve the carried Java classes (NovaBridge & friends) that the
# Kotlin face calls; kotlinc emits classes only for the .kt files,
# javac below emits the Java ones (the v14 order, generalized).
find "$PROJ/src" \( -name '*.kt' -o -name '*.java' \) > "$OUT/kt-list.txt"
# vc118-A: the generated baked-key source (build-out/gen,
# produced above from the build environment) compiles with
# the tree's sources, the way the generated R classes join
# below — it is a compile input, never a tree file.
echo "$OUT/gen/NovaBakedKeyData.kt" >> "$OUT/kt-list.txt"
# vc125: the generated source pin compiles with the tree's
# sources the same way (a compile input, never a tree file).
echo "$OUT/gen/NovaSourcePin.kt" >> "$OUT/kt-list.txt"
# vc137: the generated indexes pin compiles with the tree's
# sources the same way (a compile input, never a tree file).
echo "$OUT/gen/NovaIndexesPin.kt" >> "$OUT/kt-list.txt"
# CLI-Anything (build 61 freeze): the generated CLI-Hub pin
# compiles with the tree's sources the same way (a compile
# input, never a tree file).
echo "$OUT/gen/NovaCliHubPin.kt" >> "$OUT/kt-list.txt"
# Snaga (build 63 freeze): the generated Snaga pin compiles
# with the tree's sources the same way (a compile input,
# never a tree file).
echo "$OUT/gen/NovaSnagaPin.kt" >> "$OUT/kt-list.txt"
# gate build: the generated gate tool pin compiles the
# same way.
echo "$OUT/gen/NovaGateToolPin.kt" >> "$OUT/kt-list.txt"
# vc136: the generated kb pin compiles with the tree's
# sources (NovaLinuxCore.KB_SHA256 delegates to it).
echo "$OUT/gen/NovaKbPin.kt" >> "$OUT/kt-list.txt"
# vc118-B (Track C0): the generated baked-client source
# (build-out/gen, produced above) compiles the same way.
echo "$OUT/gen/NovaBakedClientData.kt" >> "$OUT/kt-list.txt"
"$JAVA_HOME/bin/java" -Dkotlin.daemon.enabled=false -cp "$KOTLIN_JAR" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -cp "$ANDROID_JAR$LIB_CP" -d "$OUT/classes-kotlin" @"$OUT/kt-list.txt"
find "$OUT/classes-kotlin" -name '*.class' | wc -l

echo "=== javac ==="
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$ANDROID_JAR" -cp "$ANDROID_JAR:$PROJ/libs/conscrypt-android-2.5.3.jar$LIB_CP:$OUT/classes-kotlin" -d "$OUT/classes" $(find "$PROJ/src" -name '*.java')
find "$OUT/classes" -name '*.class' | wc -l

echo "=== generated library R classes ==="
python3 "$TOOLCHAIN/../gen-r-classes.py" "$PROJ/libs" "$OUT/r-src"
# Scrollfix lane: the two vendored AARs' R classes, generated by the
# tree-local script into the same r-src (see the vendoring note at
# the AAR union above and gates/gen_vendored_r.py).
python3 "$TREE/gates/gen_vendored_r.py" "$PROJ/libs" "$OUT/r-src" || { echo "FATAL: vendored R generation failed"; exit 1; }
find "$OUT/r-src" -name "R.java" > "$OUT/r-list.txt"
javac -encoding UTF-8 -source 8 -target 8 -d "$OUT/r-classes" @"$OUT/r-list.txt"
(cd "$OUT/r-classes" && jar cf ../r-classes.jar .)
ls -lh "$OUT/r-classes.jar"

echo "=== d8 (two passes — vc77 memory accommodation) ==="
# vc77 lane note (recorded in FENCE-RECORD-VC77): the stock
# single-pass d8 step (wrapper default -Xmx2G) was OOM-killed by
# the kernel three times on 2026-11-18 while ~8 build lanes
# shared this 8 GB VM. Same D8 main, flags and inputs — split
# into two passes (app
# classes, then library jars) at a capped heap, outputs numbered
# into one multidex set, the same shape d8 itself emits when a
# dex fills. R8 9.1.57 reads Kotlin 2.4 metadata. No input is
# added, dropped or altered.
# Kotlin 2.4.21 emits metadata newer than the D8 bundled in the
# Android 35 SDK. Keep the compatible R8 tool versioned beside the
# local toolchain rather than replacing the SDK's bundled D8.
D8JAR=${NOVA_R8_JAR:-$TOOLCHAIN/r8-9.1.57.jar}
if [ ! -f "$D8JAR" ]; then
  echo "FATAL: R8 9.1.57 is required for Kotlin 2.4.21. Install it at $TOOLCHAIN/r8-9.1.57.jar or set NOVA_R8_JAR." >&2
  exit 1
fi
D8_SHA256=$(shasum -a 256 "$D8JAR" | awk '{print $1}')
if [ "$D8_SHA256" != "2c21870df0294bba3d5597a3de8f79e385650ea309d6dc55ffbeaa700bad18a5" ]; then
  echo "FATAL: the configured R8 jar does not match the pinned 9.1.57 artifact." >&2
  exit 1
fi
D8_VERSION=$("$JAVA_HOME/bin/java" -cp "$D8JAR" com.android.tools.r8.D8 --version 2>&1)
case "$D8_VERSION" in
  "D8 9.1.57"*) ;;
  *) echo "FATAL: expected D8 9.1.57, found: $D8_VERSION" >&2; exit 1 ;;
esac
echo "Using $D8_VERSION (pinned SHA-256 $D8_SHA256)"
rm -rf "$OUT/dex-libs" && mkdir -p "$OUT/dex-libs"
"$JAVA_HOME/bin/java" -Xmx768M -cp "$D8JAR" com.android.tools.r8.D8 --lib "$ANDROID_JAR" --min-api 26 --output "$OUT/dex" $(find "$OUT/classes" -name '*.class') $(find "$OUT/classes-kotlin" -name '*.class') "$OUT/r-classes.jar"
echo "=== d8 pass 3: direct-route payload — REMOVED (vc206, Section B1) ==="
# vc206 (owner order 2026-11-30 06:27 EST — her helper out
# whole): the pass that dexed NovaDirectServer + NovaDirectApi
# into assets/nova-direct-payload.jar stood here. The helper
# is deleted whole, NovaDirectServer with it, so the payload
# cannot be built and the jar no longer ships — the asset
# leaves the embed set with its road (254 -> 253 asset
# entries; the five of record are untouched). NovaDirectApi
# itself stands in the app for its tables, which serve
# standing roads.
"$JAVA_HOME/bin/java" -Xmx768M -cp "$D8JAR" com.android.tools.r8.D8 --lib "$ANDROID_JAR" --min-api 26 --output "$OUT/dex-libs" "$PROJ/libs/conscrypt-android-2.5.3.jar" $LIB_DEX
python3 - "$OUT" <<'PYEOF'
import os, re, shutil, sys
out = sys.argv[1]
dex = os.path.join(out, "dex")
libs = os.path.join(out, "dex-libs")
def num(name):
    m = re.fullmatch(r"classes(\d*)\.dex", name)
    return int(m.group(1)) if m and m.group(1) else 1
app = sorted((f for f in os.listdir(dex) if f.endswith(".dex")), key=num)
lib = sorted((f for f in os.listdir(libs) if f.endswith(".dex")), key=num)
n = len(app)
for i, f in enumerate(lib):
    shutil.move(os.path.join(libs, f), os.path.join(dex, "classes%d.dex" % (n + 1 + i)))
print("multidex set:", sorted(os.listdir(dex)))
PYEOF
ls -lh "$OUT/dex"

echo "=== package dex + native libs ==="
cp "$OUT/unsigned.apk" "$OUT/with-dex.apk"
cd "$OUT/dex" && zip -X "$OUT/with-dex.apk" classes*.dex
cd -
# vc206 (Section B1): the payload-jar staging stood here —
# removed with the helper whole (see d8 pass 3 above). Its
# mkdir owned the assetstage the bundle steps below reuse,
# so the mkdir stands here on its own now.
mkdir -p "$OUT/assetstage/assets"
# The Android packaging script is a small separately pinned
# overlay: Nova installs it over the copy in linux-payload.zip
# without downloading or re-extracting the large userland.
APK_BUILD_SCRIPT_SHA="c46725d564419b6224ee1f7c88863c420ac9ae4d896a79b0a50aeab4d7319d88"
[ -f "$PROJ/assets/apk-build.sh" ] || { echo "FATAL: project/assets/apk-build.sh missing"; exit 1; }
LOCAL_APK_SCRIPT_SHA=$(sha256sum "$PROJ/assets/apk-build.sh" | cut -d' ' -f1)
[ "$LOCAL_APK_SCRIPT_SHA" = "$APK_BUILD_SCRIPT_SHA" ] || { echo "FATAL: project/assets/apk-build.sh sha256 differs from the pinned runtime script"; exit 1; }
cp "$PROJ/assets/apk-build.sh" "$OUT/assetstage/assets/apk-build.sh"
cd "$OUT/assetstage" && zip -0 -X "$OUT/with-dex.apk" assets/apk-build.sh
cd -
# vc125: the source bundle rides beside the payload jar,
# STORED (zip -0): it is already deflated inside, and the
# extraction leg streams it (design §1.2).
[ -f "$OUT/nova-source.zip" ] || { echo "FATAL: nova-source.zip missing at packaging"; exit 1; }
cp "$OUT/nova-source.zip" "$OUT/assetstage/assets/nova-source.zip"
cd "$OUT/assetstage" && zip -0 -X "$OUT/with-dex.apk" assets/nova-source.zip
cd -
# vc137: the indexes bundle rides beside the source bundle,
# STORED (zip -0) the same way: it is already deflated
# inside, and the extraction leg streams it.
[ -f "$OUT/nova-indexes.zip" ] || { echo "FATAL: nova-indexes.zip missing at packaging"; exit 1; }
cp "$OUT/nova-indexes.zip" "$OUT/assetstage/assets/nova-indexes.zip"
cd "$OUT/assetstage" && zip -0 -X "$OUT/with-dex.apk" assets/nova-indexes.zip
# CLI-Anything (build 61 freeze): the CLI-Hub bundle rides
# beside the indexes bundle, STORED (zip -0) the same way:
# it is already deflated inside, and the extraction leg
# streams it.
[ -f "$OUT/nova-clihub.zip" ] || { echo "FATAL: nova-clihub.zip missing at packaging"; exit 1; }
cp "$OUT/nova-clihub.zip" "$OUT/assetstage/assets/nova-clihub.zip"
cd "$OUT/assetstage" && zip -0 -X "$OUT/with-dex.apk" assets/nova-clihub.zip
# Snaga (build 63 freeze): the Snaga bundle rides beside
# the CLI-Hub bundle, STORED (zip -0) the same way: it is
# already deflated inside, and the extraction leg streams
# it.
[ -f "$OUT/nova-snaga.zip" ] || { echo "FATAL: nova-snaga.zip missing at packaging"; exit 1; }
cp "$OUT/nova-snaga.zip" "$OUT/assetstage/assets/nova-snaga.zip"
cd "$OUT/assetstage" && zip -0 -X "$OUT/with-dex.apk" assets/nova-snaga.zip
# gate build: the promotion-gate tool bundle rides beside
# the indexes bundle, STORED (zip -0) the same way — it is
# already deflated inside, and the asset's bytes must hash
# to NovaGateToolPin exactly (post-build gate below).
[ -f "$OUT/promotion-gate.zip" ] || { echo "FATAL: promotion-gate.zip missing at packaging"; exit 1; }
cp "$OUT/promotion-gate.zip" "$OUT/assetstage/assets/promotion-gate.zip"
cd "$OUT/assetstage" && zip -0 -X "$OUT/with-dex.apk" assets/promotion-gate.zip
# vc136: the kb bundle rides beside the payload jar, STORED
# (it is already compressed; the runtime streams and hashes
# it whole before unpacking).
[ -f "$OUT/nova-kb.zip" ] || { echo "FATAL: nova-kb.zip missing at packaging"; exit 1; }
cp "$OUT/nova-kb.zip" "$OUT/assetstage/assets/nova-kb.zip"
cd "$OUT/assetstage" && zip -0 -X "$OUT/with-dex.apk" assets/nova-kb.zip
cd -
if [ -e "$PROJ/nativelibstore" ]; then echo "FATAL: nativelibstore/ present (removal build)"; exit 1; fi
mkdir -p "$OUT/libstage/lib/arm64-v8a"
cp "$PROJ/jniLibs/arm64-v8a/libconscrypt_jni.so" "$OUT/libstage/lib/arm64-v8a/"
cd "$OUT/libstage" && zip -0 -X -r "$OUT/with-dex.apk" lib
cd -
# vc73 (owner orders 2026-11-18): the vc70 EB-FIX carrier set
# and the vc72 JNI launcher are RETIRED with the emergency
# builder, and the WireGuard carriers with the tunnel. The
# allowlist below names exactly the shipped libraries
# (FATAL if absent) — the three of record from vc73
# (libconscrypt_jni.so, libnova_llama.so, liblitertlm_jni.so),
# of which vc212 ships libconscrypt_jni.so alone (the two
# local-brain engines are removed with the local brain);
# the built-in ear's libsherpa-onnx-jni.so and libonnxruntime.so
# are CUT with it (build 93 voice strip);
# liblandlock-apply.so stays REFUSED (dead native code
# does not ship).
[ "$(unzip -l "$OUT/with-dex.apk" | grep -c 'lib/arm64-v8a/libnova_x_.*\.so')" = "0" ] || { echo "FATAL: libnova_x_* libs packaged"; exit 1; }
for so in libconscrypt_jni.so; do
  unzip -l "$OUT/with-dex.apk" | grep -q "lib/arm64-v8a/$so" || { echo "FATAL: $so missing from with-dex.apk"; exit 1; }
done
if unzip -l "$OUT/with-dex.apk" | grep -q "lib/arm64-v8a/liblandlock-apply.so"; then echo "FATAL: liblandlock-apply.so packaged (vc69 REA F4 — dead native code, referenced by nothing; removed)"; exit 1; fi
# cleanup Class 6 (2026-11-24): the android-mail / android-
# activation jars are CUT (dex-closure census: a closed island,
# zero external referrers — her mail runs through the AgentMail
# API, never javax.mail). The META-INF mail-resource staging
# and its FATAL check that stood here are removed with them.

echo "=== zipalign + sign (AS35 only) ==="
"$ZA" -f -P 16 4 "$OUT/with-dex.apk" "$OUT/aligned.apk"
# Keystore vars + preflight run up front (see baked-key gate).
rm -f "$FINAL"
"$AS35" sign --alignment-preserved true --ks "$KEYSTORE" --ks-pass "pass:$KS_PASS" --key-pass "pass:$KEY_PASS" --ks-key-alias "$KEY_ALIAS" --out "$FINAL" "$OUT/aligned.apk"
ls -lh "$FINAL"

echo "=== verify + post-build gates ==="
"$AS35" verify --verbose --print-certs "$FINAL"
"$ZA" -c -P 16 -v 4 "$FINAL" > /dev/null || { echo "FATAL: signed APK fails zipalign -c -P 16"; exit 1; }
if zipinfo -1 "$FINAL" | grep -q '^nova-native/'; then echo "FATAL: nova-native/** entries in signed APK"; exit 1; fi
BADGE=$("$BT/aapt2" dump badging "$FINAL")
echo "$BADGE" | grep -q "versionCode='$VC'" || { echo "FATAL: badging versionCode != manifest"; exit 1; }
echo "$BADGE" | grep -q "versionName='$VN'" || { echo "FATAL: badging versionName != manifest"; exit 1; }
echo "$BADGE" | grep -q "sdkVersion:'$MINSDK'" || { echo "FATAL: badging minSdk != manifest"; exit 1; }
echo "$BADGE" | grep -q "targetSdkVersion:'$TGSDK'" || { echo "FATAL: badging targetSdk != manifest"; exit 1; }
echo "$BADGE" | grep -q "launchable-activity: name='com.nova.agent.NovaMainActivity'" || { echo "FATAL: launcher is not NovaMainActivity"; exit 1; }
XMLTREE=$("$BT/aapt2" dump xmltree "$FINAL" --file AndroidManifest.xml)
echo "$XMLTREE" | grep -q 'E: queries' || { echo "FATAL: <queries> missing from shipped manifest"; exit 1; }
QBLOCK=$(printf '%s\n' "$XMLTREE" | awk '/E: queries/{f=1} f{print} /E: application/{if(f) exit}')
echo "$QBLOCK" | grep -q 'android.intent.action.MAIN' || { echo "FATAL: <queries> MAIN missing"; exit 1; }
echo "$QBLOCK" | grep -q 'android.intent.category.LAUNCHER' || { echo "FATAL: <queries> LAUNCHER missing"; exit 1; }
echo "$QBLOCK" | grep -q 'android.intent.action.VIEW' || { echo "FATAL: <queries> VIEW missing"; exit 1; }
echo "$XMLTREE" | grep -q 'NovaReminderReceiver' || { echo "FATAL: NovaReminderReceiver missing"; exit 1; }
echo "$XMLTREE" | grep -q 'NovaNotificationListener' || { echo "FATAL: NovaNotificationListener missing"; exit 1; }
if echo "$XMLTREE" | grep -Eq 'NovaAccessibilityService|BIND_ACCESSIBILITY_SERVICE'; then
  echo "FATAL: Android Accessibility service wiring must not ship." >&2
  exit 1
fi
echo "$XMLTREE" | grep -q 'NovaMainActivity' || { echo "FATAL: NovaMainActivity missing from manifest"; exit 1; }
for p in android.permission.BLUETOOTH_CONNECT android.permission.ANSWER_PHONE_CALLS android.permission.READ_PHONE_STATE android.permission.READ_CALENDAR android.permission.WRITE_CALENDAR android.permission.SCHEDULE_EXACT_ALARM android.permission.RECEIVE_BOOT_COMPLETED android.permission.ACCESS_WIFI_STATE android.permission.ACCESS_NETWORK_STATE com.android.alarm.permission.SET_ALARM android.permission.REQUEST_INSTALL_PACKAGES; do echo "$BADGE" | grep -q "$p" || { echo "FATAL: badging missing permission $p"; exit 1; }; done
# vc73 (owner order 2026-11-18): the carried-page byte-identity
# gate is RETIRED — assets/index.html no longer ships at all
# (NovaMigration's fallback no-ops on its absence; see the
# Track-1 report for the decision evidence). An absent asset
# needs no hash pin; if the asset ever returns, a new pin lands
# pre-freeze with its reason recorded.
# Dex census over ALL packaged dex parts.
# Dex census scratch lives under $OUT, not /tmp: this VM's /tmp is
# a 512 MB tmpfs that parallel workers can fill (hit 2026-11-16,
# W-SELFKNOW build: jar/kotlinc died with "No space left on
# device" while /tmp sat at 100%).
rm -rf "$OUT/dexcheck" && mkdir "$OUT/dexcheck" && (cd "$OUT/dexcheck" && unzip -q "$FINAL" 'classes*.dex')
# vc92 gate-expectation correction (pre-freeze; owner
# fix-everything order 2026-11-19 00:27 EST, audit D-7):
# setAutoRotate, requestPermissionFor, secretVaultStatus and
# appVersion were @JavascriptInterface methods deleted as
# proven dead (zero callers; the only JS caller surface is
# assets/index.html) and retired in gates/bridge_census.py
# (VC92_D7_RETIRED). They leave this presence list so the
# gate asserts the shipped bridge surface as it now is;
# every other symbol below stands unmodified.
for s in openApp tryLaunchPackage tryLaunchByLabel ambiguousMessage canLaunchPackage 'more than one app matching' "Reply with 'open'" phoneState toggleWifi toggleBluetooth toggleAirplaneMode toggleMobileData setDnd answerCall endCall listNotifications dismissNotification replyToNotification calendarEvents addCalendarEventDirect deleteCalendarEvent forceStopApp clearCacheApp scheduleReminder cancelReminder saveAttachment startDictation startVoiceNote permState NovaNotificationListener AppNameResolver PhoneControlSpec isScheduled openExactAlarmSettings encryptSecret decryptSecret NovaKeyVault; do grep -a -q "$s" "$OUT/dexcheck"/classes*.dex || { echo "FATAL: shipped dex missing $s"; exit 1; }; done
# vc90 (owner orders 2026-11-18 20:45 EST): the NovaCallReadout
# marker (Change 3a — the in-chat voice call is removed entire)
# and the NovaSelf marker (Change 3b — the self-knowledge corpus
# is removed entire) are RETIRED from this presence census; the
# vc90 negative censuses in the battery guard their absence.
# vc73 Amendment 12: the sendToPC dex marker is RETIRED with the tool itself
# (owner order 2026-11-18, everything remote out); NovaTermuxBridge takes its
# place as the shipped-machinery marker.
# vc107: NovaLinux takes NovaTermuxBridge's place in turn — the Termux
# bridge is removed entire and NovaLinux is the shipped builder machinery.
for s in NovaMainActivity NovaBrains NovaChat NovaStore NovaGate NovaLinux nova_state_v1 NovaEbCleanup NovaBlueprintReceiver NovaSkillShelf NovaCronReceiver NovaCron NovaCronDoor WORK_CRON_RUN cronJobs cronHooks NovaFeeds NovaJobCard jobCard; do grep -a -q "$s" "$OUT/dexcheck"/classes*.dex || { echo "FATAL: shipped dex missing native marker $s"; exit 1; }; done
echo "dex census (carried surface + native markers): PASS"
# vc90 Change 3b: the W-SELFKNOW bundle hash gate is RETIRED
# with the corpus (owner order 2026-11-18 20:45 EST). In its
# place, a NEGATIVE census: no self-bundle segment may ship.
if zipinfo -1 "$FINAL" | grep -q '^assets/self/'; then echo "FATAL: assets/self/** shipped — the self-knowledge corpus is removed (vc90 Change 3b)"; exit 1; fi
echo "negative census: no assets/self/** in the shipped APK: PASS"
# vc206 (Section B1): the payload asset must actually be
# ABSENT — it was the helper's, and the helper is out whole.
zipinfo -1 "$FINAL" | grep -q '^assets/nova-direct-payload.jar$' && { echo "FATAL: assets/nova-direct-payload.jar still ships — the helper's payload must not ride"; exit 1; }
echo "direct-route payload asset absent from the shipped APK: PASS"
# The runtime's independent Android packaging script overlay
# must be present byte-for-byte at its source pin.
zipinfo -1 "$FINAL" | grep -q '^assets/apk-build.sh$' || { echo "FATAL: assets/apk-build.sh missing from signed APK"; exit 1; }
SHIP_APK_SCRIPT_SHA=$(unzip -p "$FINAL" assets/apk-build.sh | sha256sum | cut -d' ' -f1)
[ "$SHIP_APK_SCRIPT_SHA" = "$APK_BUILD_SCRIPT_SHA" ] || { echo "FATAL: shipped apk-build.sh sha256 != its runtime pin"; exit 1; }
echo "assets/apk-build.sh present in the shipped APK; sha256 == pin: PASS"
# vc125: the source bundle must actually ship, and the shipped
# bytes must hash to the pin the code carries — a missing or
# drifted bundle would leave diagnosis at description level
# while every other gate stayed green.
zipinfo -1 "$FINAL" | grep -q '^assets/nova-source.zip$' || { echo "FATAL: assets/nova-source.zip missing from signed APK"; exit 1; }
SHIP_SRC_SHA=$(unzip -p "$FINAL" assets/nova-source.zip | sha256sum | cut -d' ' -f1)
[ "$SHIP_SRC_SHA" = "$SOURCE_SHA" ] || { echo "FATAL: shipped source bundle sha256 != NovaSourcePin"; exit 1; }
echo "assets/nova-source.zip present in the shipped APK; sha256 == pin: PASS"
# vc137: the indexes bundle must actually ship, and the
# shipped bytes must hash to the pin the code carries — a
# missing or drifted bundle would leave her shelves absent
# while every other gate stayed green.
zipinfo -1 "$FINAL" | grep -q '^assets/nova-indexes.zip$' || { echo "FATAL: assets/nova-indexes.zip missing from signed APK"; exit 1; }
SHIP_IDX_SHA=$(unzip -p "$FINAL" assets/nova-indexes.zip | sha256sum | cut -d' ' -f1)
[ "$SHIP_IDX_SHA" = "$INDEXES_SHA" ] || { echo "FATAL: shipped indexes bundle sha256 != NovaIndexesPin"; exit 1; }
echo "assets/nova-indexes.zip present in the shipped APK; sha256 == pin: PASS"
# CLI-Anything (build 61 freeze): the CLI-Hub bundle must
# actually ship, and the shipped bytes must hash to the pin
# the code carries — a missing or drifted bundle would
# leave her hub absent while every other gate stayed green.
zipinfo -1 "$FINAL" | grep -q '^assets/nova-clihub.zip$' || { echo "FATAL: assets/nova-clihub.zip missing from signed APK"; exit 1; }
SHIP_CLIHUB_SHA=$(unzip -p "$FINAL" assets/nova-clihub.zip | sha256sum | cut -d' ' -f1)
[ "$SHIP_CLIHUB_SHA" = "$CLIHUB_SHA" ] || { echo "FATAL: shipped clihub bundle sha256 != NovaCliHubPin"; exit 1; }
echo "assets/nova-clihub.zip present in the shipped APK; sha256 == pin: PASS"
# Snaga (build 63 freeze): the Snaga bundle must actually
# ship, and the shipped bytes must hash to the pin the code
# carries — a missing or drifted bundle would leave her
# registry absent while every other gate stayed green.
zipinfo -1 "$FINAL" | grep -q '^assets/nova-snaga.zip$' || { echo "FATAL: assets/nova-snaga.zip missing from signed APK"; exit 1; }
SHIP_SNAGA_SHA=$(unzip -p "$FINAL" assets/nova-snaga.zip | sha256sum | cut -d' ' -f1)
[ "$SHIP_SNAGA_SHA" = "$SNAGA_SHA" ] || { echo "FATAL: shipped snaga bundle sha256 != NovaSnagaPin"; exit 1; }
echo "assets/nova-snaga.zip present in the shipped APK; sha256 == pin: PASS"
# gate build: the promotion-gate tool bundle must actually
# ship, and the shipped bytes must hash to the pin the code
# carries — a missing or drifted bundle would leave the
# gate tool unavailable while every other gate stayed
# green (its setup leg would read GATE_TOOL_UNAVAILABLE).
zipinfo -1 "$FINAL" | grep -q '^assets/promotion-gate.zip$' || { echo "FATAL: assets/promotion-gate.zip missing from signed APK"; exit 1; }
SHIP_GATE_SHA=$(unzip -p "$FINAL" assets/promotion-gate.zip | sha256sum | cut -d' ' -f1)
[ "$SHIP_GATE_SHA" = "$GATE_TOOL_SHA" ] || { echo "FATAL: shipped gate tool bundle sha256 != NovaGateToolPin"; exit 1; }
echo "assets/promotion-gate.zip present in the shipped APK; sha256 == pin: PASS"
# vc136: the kb bundle must actually ship, and the shipped
# bytes must hash to the pin the code carries — a missing or
# drifted bundle would leave her debugging at memory level
# while every other gate stayed green.
zipinfo -1 "$FINAL" | grep -q '^assets/nova-kb.zip$' || { echo "FATAL: assets/nova-kb.zip missing from signed APK"; exit 1; }
SHIP_KB_SHA=$(unzip -p "$FINAL" assets/nova-kb.zip | sha256sum | cut -d' ' -f1)
[ "$SHIP_KB_SHA" = "$KB_SHA" ] || { echo "FATAL: shipped kb bundle sha256 != NovaKbPin"; exit 1; }
echo "assets/nova-kb.zip present in the shipped APK; sha256 == pin: PASS"
for s in NovaDeviceProofs NovaPromotionGate device-proofs nova-promotion-gate; do grep -a -q "$s" "$OUT/dexcheck"/classes*.dex || { echo "FATAL: shipped dex missing gate marker $s"; exit 1; }; done
echo "gate machinery present in the shipped dex: PASS"
# vc73 (owner order 2026-11-18): the vc69 T1 tunnel census is
# RETIRED — the tunnel (GoBackend VpnService, NovaTunnelManager,
# wireguard markers) is removed from the manifest and the dex;
# a presence gate for a removed system would fail by design.
python3 "$TREE/gates/needed_census.py" "$FINAL" || { echo "FATAL: NEEDED census failed — a shipped .so has an unresolvable DT_NEEDED (vc69 REA F3)"; exit 1; }
# Bridge-method census (132 of record + LM/F-6 delta; the EB delta retired in vc73) via dexdump.
python3 "$TREE/gates/bridge_census.py" "$FINAL" || { echo "FATAL: bridge-method census failed"; exit 1; }
echo "BUILD OK: $FINAL (vc=$VC vn=$VN)"
sha256sum "$FINAL"
