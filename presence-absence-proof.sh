#!/bin/bash
# VC231 presence + absence proof — BUILD 34 (v15.5.133, vc225).
# Sections 1-7 are the standing base proof carried from the
# vc228 script (the base is byte-identical outside the delta);
# the share/login pins still read against the build-32 frozen
# tree of record (~/workspace/nova-vc227/tree) and the APK is
# this lane's proof build (~/workspace/nova-vc231/build/Nova-parity-dev.apk).
# Section 8 carries the build 30/31 checks that still stand
# (Maus out whole) and build 33's legs, and adds build 34's own:
# carried 391 -> 400 (+9 named: NovaLiveStream.kt,
# NovaRealtimeClient.kt, NovaLiveService.kt, NovaToolRegistry.kt,
# NovaJobs.kt, NovaLiveCapture.kt, NovaCallRecords.kt,
# NovaCallSession.kt, NovaCallHandling.kt; the fixtures do not
# ride), the seven legs' substance greps, stamps 225 / 15.5.133,
# share byte-identical to build 32, Login untouched.
set -u
APK=$HOME/workspace/nova-vc231/scratch/proof/Nova-parity-dev.apk
TREE=$HOME/workspace/nova-vc231
BASE=$HOME/workspace/nova-vc227/tree
FAIL=0
chk() { if [ "$2" -eq 0 ]; then echo "PASS: $1"; else echo "FAIL: $1"; FAIL=1; fi; }

LIST=$(unzip -Z1 "$APK" | grep '^assets/' | grep -v '/$' | sort)
TOTAL=$(echo "$LIST" | grep -c .)
echo "--- shipped asset entries: $TOTAL ---"

# 1. The kept strip-era set (vc206's 19) still ships.
KEPT=$(cat <<'EOF'
assets/device-survival.json
assets/docs/prompts/soul.md
assets/linux-payload.zip
assets/nova-clihub.zip
assets/nova-contract.txt
assets/nova-header-mark.png
assets/nova-indexes.zip
assets/nova-kb.zip
assets/nova-logo.png
assets/nova-snaga.zip
assets/nova-source.zip
assets/phone-core.txt
assets/promotion-gate.zip
assets/vault-library-facts.json
assets/voice-stack/nova_eleven.py
assets/voice-stack/nova_hear.py
assets/voice-stack/nova_speak.py
assets/voice-stack/requirements.txt
assets/voice-stack/setup-voice-stack.sh
EOF
)
MISSING=0
for e in $KEPT; do echo "$LIST" | grep -qx "$e" || { echo "missing kept entry: $e"; MISSING=1; }; done
[ $MISSING -eq 0 ]; chk "kept strip-era set (19 entries) all present" $?

# 2. Restored set: every vc227-base file present, byte-identical.
MISS=0; DIFF=0; N=0
cd "$BASE/project/assets"
for f in $(find skills roster marketplace -type f) nova-skills-index.json model-catalogs.json; do
  N=$((N+1))
  if ! echo "$LIST" | grep -qx "assets/$f"; then echo "missing restored entry: assets/$f"; MISS=1; continue; fi
  unzip -p "$APK" "assets/$f" | cmp -s - "$BASE/project/assets/$f" || { echo "restored entry differs: assets/$f"; DIFF=1; }
done
[ $MISS -eq 0 ]; chk "restored set complete in APK ($N files)" $?
[ $DIFF -eq 0 ]; chk "restored set byte-identical to the vc227 base tree" $?

# 3. Asset total unchanged (no new asset rides this lane).
echo "$LIST" | grep -qx 'assets/docs/master-record.md'; chk "master record present (assets/docs/master-record.md)" $?
[ "$TOTAL" -eq 254 ]; chk "asset entry total is exactly 254 (unchanged — this build adds no asset)" $?
echo "$LIST" | grep -qx 'assets/nova-direct-payload.jar'; [ $? -ne 0 ]; chk "direct-payload jar absent" $?

# 4. Absence: documents library, knowledge bundle, law book.
DOCS_EXTRA=$(echo "$LIST" | grep '^assets/docs/' | grep -vx 'assets/docs/prompts/soul.md' | grep -vx 'assets/docs/master-record.md' | grep -c .)
[ "$DOCS_EXTRA" -eq 0 ]; chk "documents library absent (docs/ carries only prompts/soul.md + master-record.md)" $?
echo "$LIST" | grep -qi 'sister'; [ $? -ne 0 ]; chk "knowledge bundle absent (no sister entry)" $?
echo "$LIST" | grep -qi 'master-law-book\|lawbook'; [ $? -ne 0 ]; chk "law book absent (no master-law-book / lawbook entry)" $?

# 5. Soul + master byte-identical to the owner's files.
SOUL_SHA=$(unzip -p "$APK" assets/docs/prompts/soul.md | sha256sum | cut -d' ' -f1)
[ "$SOUL_SHA" = "5f8372a2d978bcf40c98506a6c2c503efb9934318d612e654e702e551e8b2df0" ]
chk "soul.md byte-identical (sha256 5f8372a2...)" $?
MASTER_SHA=$(unzip -p "$APK" assets/docs/master-record.md | sha256sum | cut -d' ' -f1)
[ "$MASTER_SHA" = "1d8caecc27701e18602e6a1bf8bf02fc5c769c308015c91ebfbe9961325fe8a2" ]
chk "master-record.md byte-identical to the owner's file (sha256 1d8caecc...)" $?

# 6. Core + contract + Linux present; payload at its pin.
for a in phone-core.txt nova-contract.txt linux-payload.zip; do
  SZ=$(unzip -l "$APK" "assets/$a" | awk 'NR==4{print $1}')
  [ -n "$SZ" ] && [ "$SZ" -gt 1000 ]; chk "present, >1KB: assets/$a ($SZ B)" $?
done
PAYLOAD_SHA=$(unzip -p "$APK" assets/linux-payload.zip | sha256sum | cut -d' ' -f1)
[ "$PAYLOAD_SHA" = "f4c1f97358e6a6344e8f7031e005f9ad13963c8a70f19cbede560ac75e58f6a2" ]
chk "linux-payload.zip at its pin of record (sha256 f4c1f973... (payload v11, the ear aboard))" $?

# 7. Native libs match the tree; the local-brain engines stay OUT.
TMPD=$(mktemp -d)
for so in libconscrypt_jni.so; do
  unzip -p "$APK" "lib/arm64-v8a/$so" > "$TMPD/$so"
  cmp -s "$TMPD/$so" "$TREE/project/jniLibs/arm64-v8a/$so"
  chk "shipped $so == tree" $?
done
for so in libnova_llama.so liblitertlm_jni.so; do
  unzip -l "$APK" "lib/arm64-v8a/$so" | grep -q "$so"; [ $? -ne 0 ]
  chk "shipped $so ABSENT (local brain out)" $?
  [ ! -e "$TREE/project/jniLibs/arm64-v8a/$so" ]
  chk "tree $so ABSENT (local brain out)" $?
done

# 8. BUILD 34 delta: carried source 391 -> 400; legs' substance; Maus still out.
unzip -p "$APK" assets/nova-source.zip > "$TMPD/nova-source.zip"
SRC_LIST=$(unzip -Z1 "$TMPD/nova-source.zip" | sort)
SRC_COUNT=$(echo "$SRC_LIST" | grep -c .)
[ "$SRC_COUNT" -eq 400 ]; chk "nova-source.zip carries 400 entries (build 33's 391 + 9 leg files; fixtures do not ride)" $?
unzip -p "$TMPD/nova-source.zip" "source/AndroidManifest.xml" > "$TMPD/AndroidManifest.xml"
cmp -s "$TMPD/AndroidManifest.xml" "$TREE/project/AndroidManifest.xml"
chk "carried AndroidManifest.xml == tree (stamps 225 / 15.5.133 ride)" $?
grep -q 'versionCode="225"' "$TREE/project/AndroidManifest.xml"; chk "tree manifest stamps versionCode 225" $?
grep -q 'versionName="15.5.133"' "$TREE/project/AndroidManifest.xml"; chk "tree manifest stamps versionName 15.5.133" $?
for f in NovaMainActivity.kt NovaScreens.kt NovaUnderLogo.kt NovaGroupChat.kt NovaSettingsLook.kt NovaCardRegistry.kt NovaMotion.kt NovaLiveStream.kt NovaRealtimeClient.kt NovaLiveService.kt NovaToolRegistry.kt NovaJobs.kt NovaLiveCapture.kt NovaCallRecords.kt NovaCallSession.kt NovaCallHandling.kt; do
  echo "$SRC_LIST" | grep -q "^source/com/nova/agent/$f$"; chk "carried $f present" $?
  unzip -p "$TMPD/nova-source.zip" "source/com/nova/agent/$f" > "$TMPD/$f"
  cmp -s "$TMPD/$f" "$TREE/project/src/com/nova/agent/$f"
  chk "carried $f == tree" $?
done
# Leg A substance in the carried source.
unzip -p "$TMPD/nova-source.zip" "source/com/nova/agent/NovaUnderLogo.kt" > "$TMPD/NovaUnderLogo.kt"
grep -q 'fun stepListFreezes(' "$TMPD/NovaUnderLogo.kt"; chk "carried NovaUnderLogo carries stepListFreezes (§STEPS-STAY)" $?
unzip -p "$TMPD/nova-source.zip" "source/com/nova/agent/NovaScreens.kt" > "$TMPD/NovaScreens.kt"
grep -q 'NovaUi.tabGlowHalo(act)' "$TMPD/NovaScreens.kt"; [ $? -ne 0 ]; chk "carried NovaScreens carries NO tabGlowHalo in panelTabRow (§TABS-ICONS bare icons)" $?
# Leg B substance in the carried source.
unzip -p "$TMPD/nova-source.zip" "source/com/nova/agent/NovaGroupChat.kt" > "$TMPD/NovaGroupChat.kt"
grep -q 'fun memberArrivalPops(' "$TMPD/NovaGroupChat.kt"; chk "carried NovaGroupChat carries memberArrivalPops (§GROUP-BUBBLE)" $?
grep -q 'fun newestArrival(' "$TMPD/NovaGroupChat.kt"; chk "carried NovaGroupChat carries newestArrival (§GROUP-BUBBLE)" $?
grep -q 'SPEAKER_MAUS' "$TMPD/NovaGroupChat.kt"; [ $? -ne 0 ]; chk "carried NovaGroupChat carries NO SPEAKER_MAUS (build 30: Maus out)" $?
unzip -p "$TMPD/nova-source.zip" "source/com/nova/agent/NovaMainActivity.kt" > "$TMPD/NovaMainActivity.kt"
grep -q 'groupScrim' "$TMPD/NovaMainActivity.kt"; chk "carried NovaMainActivity carries groupScrim (§GROUP-BUBBLE)" $?
grep -q 'refreshGroupBtn(' "$TMPD/NovaMainActivity.kt"; chk "carried NovaMainActivity carries refreshGroupBtn (§GROUP-ICON badge)" $?
grep -q 'buildGroupTabRow(' "$TMPD/NovaMainActivity.kt"; chk "carried NovaMainActivity carries buildGroupTabRow (§GROUP-BUBBLE tab row)" $?
# Leg C substance in the carried source.
unzip -p "$TMPD/nova-source.zip" "source/com/nova/agent/NovaCardRegistry.kt" > "$TMPD/NovaCardRegistry.kt"
for kind in decision day list preview live schedule secure approval map product flight-hotel; do
  grep -q "\"$kind\"" "$TMPD/NovaCardRegistry.kt"; chk "carried NovaCardRegistry registers kind \"$kind\"" $?
done
grep -q 'fun render(' "$TMPD/NovaCardRegistry.kt"; chk "carried NovaCardRegistry carries render (one renderer)" $?
grep -q 'NovaVault.storeKey' "$TMPD/NovaCardRegistry.kt"; chk "carried NovaCardRegistry writes secure entries to the vault only" $?
# Leg D substance in the carried source.
unzip -p "$TMPD/nova-source.zip" "source/com/nova/agent/NovaMotion.kt" > "$TMPD/NovaMotion.kt"
grep -q 'STAGGER' "$TMPD/NovaMotion.kt"; chk "carried NovaMotion carries the stagger token (§MOTIONSITES)" $?
grep -q 'fun staggerPage(' "$TMPD/NovaMotion.kt"; chk "carried NovaMotion carries staggerPage (§MOTIONSITES)" $?
grep -q 'NovaMotion' "$TMPD/NovaMainActivity.kt"; chk "carried NovaMainActivity rides NovaMotion (§MOTIONSITES)" $?
# Share byte-identical to build 32.
unzip -p "$TMPD/nova-source.zip" "source/com/nova/agent/NovaChatExport.kt" > "$TMPD/NovaChatExport.kt"
cmp -s "$TMPD/NovaChatExport.kt" "$BASE/project/src/com/nova/agent/NovaChatExport.kt"
chk "carried NovaChatExport.kt == build-32 base (NO SHARE CHANGES)" $?
# Login untouched.
unzip -p "$TMPD/nova-source.zip" "source/com/nova/agent/NovaLogin.kt" > "$TMPD/NovaLogin.kt"
cmp -s "$TMPD/NovaLogin.kt" "$BASE/project/src/com/nova/agent/NovaLogin.kt"
chk "carried NovaLogin.kt == build-32 base (untouched)" $?
# Maus still out whole (build 30, carried forward).
for f in NovaMausSeat.kt NovaMausLink.kt NovaSettingsMaus.kt NovaMausWork.kt NovaMausRoomWork.kt NovaMausBinding.kt; do
  echo "$SRC_LIST" | grep -q "^source/com/nova/agent/$f$"; [ $? -ne 0 ]; chk "carried $f ABSENT (build 30: Maus out)" $?
  [ ! -e "$TREE/project/src/com/nova/agent/$f" ]; chk "tree $f ABSENT (build 30: Maus out)" $?
done
grep -q 'openmausbot' "$TREE/project/AndroidManifest.xml"; [ $? -ne 0 ]; chk "the manifest carries NO openmausbot scheme (build 30: the intake is out)" $?

rm -rf "$TMPD"
if [ $FAIL -eq 0 ]; then
  echo "PRESENCE+ABSENCE (BUILD 34): ALL PASS"
else
  echo "PRESENCE+ABSENCE (BUILD 34): FAILURES PRESENT"
  exit 1
fi
