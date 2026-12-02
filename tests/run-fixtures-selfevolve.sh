#!/bin/bash
# SELF-EVOLUTION lane runner (Level 5, 2026-11-29): compiles
# the lane's fixture (SelfEvolveFixture) + the neighbouring
# SelfMaintainFixture against the production classes build.sh
# produced in THIS tree, runs the fixture's compose leg, then
# exercises the REAL road: the desk's own treehash.py
# cross-checks the composed hashes, the REAL desk worker
# (~/workspace/nova-rebuild-activation/desk/) builds the
# composed submission unsigned in a scratch desk, the
# toolchain signs the result with a THROWAWAY test key, and
# the fixture's verify leg judges the real packages. The
# test key is generated in scratch for this run only — it is
# not the lineage key, not her per-app key, and never leaves
# the scratch dir. Requires a prior build.sh run in this
# tree. TMPDIR is forced to the lane tmpdir by the caller.
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=$(cd "$(dirname "$0")/.." && pwd)
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-selfevolve
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc SelfEvolveFixture + SelfMaintainFixture ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/SelfEvolveFixture.kt $T/fixtures/SelfMaintainFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
SCRATCH=$OUT/scratch
rm -rf "$SCRATCH"; mkdir -p "$SCRATCH"

echo "=== selfevolve-check (compose leg) ==="
timeout 300 $J -cp "$CP" com.nova.agent.SelfEvolveFixture "$SCRATCH" "$LANE" || FAIL=1

SUB=$SCRATCH/submission
BASEPROJ=$SCRATCH/base-projection
if [ -f "$SUB/request.json" ] && [ -f "$SUB/source-package.zip" ]; then
  echo "=== desk treehash cross-check (the desk's own treehash.py) ==="
  python3 - "$SUB" "$BASEPROJ" <<'PYEOF' || FAIL=1
import json, os, sys, zipfile, tempfile
sys.path.insert(0, os.path.expanduser("~/workspace/nova-rebuild-activation/desk/worker"))
from treehash import tree_hash, sha256_file
sub, baseproj = sys.argv[1], sys.argv[2]
req = json.load(open(os.path.join(sub, "request.json")))
ok = True
with tempfile.TemporaryDirectory() as td:
    with zipfile.ZipFile(os.path.join(sub, "source-package.zip")) as z:
        z.extractall(td)
    got = tree_hash(td)
    want = req["source_package"]["tree_sha256"]
    print("tree_sha256:", "PASS" if got == want else "FAIL %s != %s" % (got, want))
    ok = ok and got == want
got = tree_hash(baseproj)
want = req["base"]["library_tree_sha256"]
print("library_tree_sha256:", "PASS" if got == want else "FAIL %s != %s" % (got, want))
ok = ok and got == want
got = sha256_file(os.path.join(sub, "source-package.zip"))
want = req["source_package"]["sha256"]
print("package sha256:", "PASS" if got == want else "FAIL")
ok = ok and got == want
sys.exit(0 if ok else 1)
PYEOF

  echo "=== HER self-build: the core-composed script over the shared toolchain layout ==="
  # A tools home in Lane C's kit layout (bin/, lib/,
  # platforms/, kotlin/lib) assembled from the workshop
  # toolchain — the same env contract (APK_TOOLS_HOME /
  # APK_TOOLS_BIN / JAVA_HOME) her road resolves on the
  # phone. The script under test is the fixture-emitted
  # NovaSelfEvolve.selfBuildScript text, byte for byte.
  KIT=$OUT/kit
  mkdir -p "$KIT/bin" "$KIT/lib" "$KIT/platforms/android-35" "$KIT/kotlin"
  BT0=$TC/build-tools-35/android-15
  ln -sf "$BT0/aapt2" "$KIT/bin/aapt2"
  ln -sf "$BT0/zipalign" "$KIT/bin/zipalign"
  ln -sf "$BT0/lib/d8.jar" "$KIT/lib/d8.jar"
  ln -sf "$TC/platform-extract/android-35/android.jar" "$KIT/platforms/android-35/android.jar"
  ln -sfn "$TC/kotlin-2.4.21/lib" "$KIT/kotlin/lib"
  SBLOG=$OUT/self-build.log
  (cd "$SCRATCH" && APK_TOOLS_HOME="$KIT" JAVA_HOME="$TC/jdk17" bash self-build.sh selfbuild-project) > "$SBLOG" 2>&1
  SBRES=$?
  SBAPK=$SCRATCH/selfbuild-project/dist/Nova-UNSIGNED.apk
  if [ $SBRES -eq 0 ] && grep -q "DONE exit=0" "$SBLOG" && [ -f "$SBAPK" ]; then
    echo "PASS selfbuild.done (her road compiled the package end to end)"
  else
    echo "FAIL selfbuild.done (exit $SBRES; see $SBLOG)"
    FAIL=1
  fi
  if [ -f "$SBAPK" ]; then
    if $BT0/apksigner verify "$SBAPK" >/dev/null 2>&1; then
      echo "FAIL selfbuild.unsigned (the package verifies as signed — it must be signed by no one)"
      FAIL=1
    else
      echo "PASS selfbuild.unsigned (signed by no one)"
    fi
    SBBADGE=$($BT0/aapt2 dump badging "$SBAPK" 2>/dev/null | head -1)
    echo "self-build badging: $SBBADGE"
    case "$SBBADGE" in
      *"name='com.nova.agent'"*"versionCode='189'"*"versionName='15.5.96+rb.001'"*) echo "PASS selfbuild.badging" ;;
      *) echo "FAIL selfbuild.badging"; FAIL=1 ;;
    esac
    python3 - "$SBAPK" "$SCRATCH/selfbuild-project/dist/handoff-facts.txt" <<'PYEOF' || FAIL=1
import hashlib, sys, zipfile
apk, facts_path = sys.argv[1], sys.argv[2]
facts = dict(l.split("=", 1) for l in open(facts_path).read().splitlines() if "=" in l)
data = open(apk, "rb").read()
ok = True
sha = hashlib.sha256(data).hexdigest()
print("selfbuild.facts.sha:", "PASS" if facts.get("sha256") == sha else "FAIL")
ok = ok and facts.get("sha256") == sha
print("selfbuild.facts.bytes:", "PASS" if facts.get("bytes") == str(len(data)) else "FAIL")
ok = ok and facts.get("bytes") == str(len(data))
with zipfile.ZipFile(apk) as z:
    arsc = z.read("resources.arsc")
    dex = z.read("classes.dex")
ui = b"Nova Evolved" in arsc or "Nova Evolved".encode("utf-16-le") in arsc
print("selfbuild.uiChange (Nova Evolved in resources.arsc):", "PASS" if ui else "FAIL")
ok = ok and ui
src = b"evolved value" in dex
print("selfbuild.sourceChange (evolved value in classes.dex):", "PASS" if src else "FAIL")
ok = ok and src
sys.exit(0 if ok else 1)
PYEOF
  fi

  echo "=== the real desk worker builds her submission ==="
  DESK=$OUT/desk
  mkdir -p "$DESK/worker" "$DESK/registry"
  cp ~/workspace/nova-rebuild-activation/desk/worker/nova-build-worker.py ~/workspace/nova-rebuild-activation/desk/worker/treehash.py "$DESK/worker/"
  cp ~/workspace/nova-rebuild-activation/desk/registry/registry.py "$DESK/registry/"
  printf '{"allocations":[],"highest_delivered":188}' > "$DESK/registry/allocations.json"
  python3 - "$DESK" "$BASEPROJ" <<'PYEOF'
import json, os, sys
desk, baseproj = sys.argv[1], sys.argv[2]
tc = os.path.expanduser("~/workspace/nova-apk/toolchain")
cfg = {
  "base_trees": {"188": baseproj},
  "host_id": "lane-g-fixture-worker",
  "registry_dir": os.path.join(desk, "registry"),
  "registry_py": os.path.join(desk, "registry", "registry.py"),
  "toolchain": {
    "android_jar": tc + "/platform-extract/android-35/android.jar",
    "build_tools": tc + "/build-tools-35/android-15",
    "javac": tc + "/jdk17/bin/javac",
    "jdk_bin": tc + "/jdk17/bin",
    "kotlinc": tc + "/kotlin-2.4.21/bin/kotlinc"
  }
}
with open(os.path.join(desk, "worker-config.json"), "w") as f:
    json.dump(cfg, f, indent=2)
PYEOF
  python3 "$DESK/worker/nova-build-worker.py" build "$SUB" --config "$DESK/worker-config.json" > "$OUT/worker-run.log" 2>&1
  WRES=$?
  JOB=$DESK/worker/jobs/rb-20261129-001
  if [ $WRES -eq 0 ] && [ -f "$JOB/unsigned.apk" ]; then
    echo "PASS worker.build (unsigned.apk built by the real desk worker)"
  else
    echo "FAIL worker.build (exit $WRES; see $OUT/worker-run.log and $JOB)"
    FAIL=1
  fi

  if [ -f "$JOB/unsigned.apk" ]; then
    BT=$TC/build-tools-35/android-15
    BADGE=$($BT/aapt2 dump badging "$JOB/unsigned.apk" 2>/dev/null | head -1)
    echo "worker badging: $BADGE"
    case "$BADGE" in
      *"name='com.nova.agent'"*"versionCode='189'"*"versionName='15.5.96+rb.001'"*) echo "PASS worker.badging" ;;
      *) echo "FAIL worker.badging"; FAIL=1 ;;
    esac
  fi

  if [ -f "$SBAPK" ]; then
    echo "=== test-sign HER self-built package (throwaway keys, scratch only) ==="
    BT=$TC/build-tools-35/android-15
    KT=$JAVA_HOME/bin/keytool
    SG=$OUT/signing; mkdir -p "$SG"
    $KT -genkeypair -keystore "$SG/test.jks" -alias testkey -keyalg RSA -keysize 2048 -validity 365 -storepass testpass -keypass testpass -dname "CN=Lane G Fixture Test" >/dev/null 2>&1
    $KT -genkeypair -keystore "$SG/wrong.jks" -alias wrongkey -keyalg RSA -keysize 2048 -validity 365 -storepass testpass -keypass testpass -dname "CN=Lane G Fixture Wrong" >/dev/null 2>&1
    $BT/apksigner sign --ks "$SG/test.jks" --ks-pass pass:testpass --key-pass pass:testpass --out "$SG/signed.apk" "$SBAPK" || FAIL=1
    $BT/apksigner sign --ks "$SG/wrong.jks" --ks-pass pass:testpass --key-pass pass:testpass --out "$SG/wrong.apk" "$SBAPK" || FAIL=1
    $BT/apksigner sign --v1-signing-enabled true --v2-signing-enabled false --v3-signing-enabled false --ks "$SG/test.jks" --ks-pass pass:testpass --key-pass pass:testpass --out "$SG/v1.apk" "$SBAPK" || FAIL=1
    FP=$($BT/apksigner verify --print-certs "$SG/signed.apk" 2>/dev/null | sed -n 's/.*Signer #1 certificate SHA-256 digest: *//p' | tr -d ' \r')
    echo "test signer fingerprint: $FP"
    if [ -n "$FP" ]; then
      echo "=== selfevolve-check (verify leg over the real packages) ==="
      timeout 300 $J -cp "$CP" com.nova.agent.SelfEvolveFixture "$SCRATCH" "$LANE" "$SG/signed.apk" "$FP" "$SG/wrong.apk" "$SG/v1.apk" || FAIL=1
    else
      echo "FAIL could not measure the test signer fingerprint"
      FAIL=1
    fi
  fi
else
  echo "FAIL submission missing — the compose leg did not produce it"
  FAIL=1
fi

echo "=== selfmaintain-check (neighbour) ==="
timeout 600 $J -cp "$CP" com.nova.agent.SelfMaintainFixture "$(mktemp -d)" "$LANE" || FAIL=1

exit $FAIL
