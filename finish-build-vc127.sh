#!/bin/bash
# vc127 FREEZE BUILD FINISHER (2026-11-20): build.sh lines 339-EOF, verbatim,
# run against build.sh's own verified intermediates after the first build
# died at line 339 on a transient disk-quota write error (zip exit 14).
# Variable setup below is build.sh lines 61-84 + 218-222, verbatim.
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
VC=$(grep -o 'android:versionCode="[0-9]*"' "$PROJ/AndroidManifest.xml" | grep -o '[0-9]*')
VN=$(grep -o 'android:versionName="[^"]*"' "$PROJ/AndroidManifest.xml" | sed 's/.*="//; s/"$//')
MINSDK=$(grep -o 'android:minSdkVersion="[0-9]*"' "$PROJ/AndroidManifest.xml" | grep -o '[0-9]*')
TGSDK=$(grep -o 'android:targetSdkVersion="[0-9]*"' "$PROJ/AndroidManifest.xml" | grep -o '[0-9]*')
[ -n "$VC" ] && [ -n "$VN" ] && [ -n "$MINSDK" ] && [ -n "$TGSDK" ] || { echo "FATAL: could not read version/SDK from AndroidManifest.xml"; exit 1; }
# --- build.sh line 339 to EOF, verbatim ---
cd "$OUT/mailstage" && zip -X -r "$OUT/with-dex.apk" META-INF
cd -
unzip -l "$OUT/with-dex.apk" | grep -q 'META-INF/mailcap' || { echo "FATAL: META-INF/mailcap missing"; exit 1; }

echo "=== zipalign + sign (AS35 only) ==="
"$ZA" -f -P 16 4 "$OUT/with-dex.apk" "$OUT/aligned.apk"
KEYSTORE=${NOVA_KEYSTORE:-$HOME/workspace/nova-apk/debug.keystore}
KS_PASS=${NOVA_KS_PASS:-android}
KEY_PASS=${NOVA_KEY_PASS:-android}
KEY_ALIAS=${NOVA_KEY_ALIAS:-androiddebugkey}
if [ ! -f "$KEYSTORE" ]; then
  keytool -genkeypair -v -keystore "$KEYSTORE" -storepass "$KS_PASS" -alias "$KEY_ALIAS" -keypass "$KEY_PASS" -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
fi
"$AS35" sign --alignment-preserved true --ks "$KEYSTORE" --ks-pass "pass:$KS_PASS" --key-pass "pass:$KEY_PASS" --ks-key-alias "$KEY_ALIAS" --out "$FINAL" "$OUT/aligned.apk"
ls -lh "$FINAL"

echo "=== verify + post-build gates ==="
"$BT/apksigner" verify --verbose --print-certs "$FINAL"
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
if echo "$XMLTREE" | grep -Eq 'NovaAccessibilityService|BIND_ACCESSIBILITY_SERVICE'; then echo "FATAL: Android Accessibility service wiring must not ship." >&2; exit 1; fi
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
for s in NovaMainActivity NovaBrains NovaChat NovaFallback NovaStore NovaGate NovaLinux nova_state_v1 libnova_llama NovaEbCleanup NovaBlueprintReceiver NovaSkillShelf NovaCronReceiver NovaCron NovaCronDoor WORK_CRON_RUN cronJobs cronHooks NovaFeeds NovaJobCard jobCard; do grep -a -q "$s" "$OUT/dexcheck"/classes*.dex || { echo "FATAL: shipped dex missing native marker $s"; exit 1; }; done
echo "dex census (carried surface + native markers): PASS"
# vc90 Change 3b: the W-SELFKNOW bundle hash gate is RETIRED
# with the corpus (owner order 2026-11-18 20:45 EST). In its
# place, a NEGATIVE census: no self-bundle segment may ship.
if zipinfo -1 "$FINAL" | grep -q '^assets/self/'; then echo "FATAL: assets/self/** shipped — the self-knowledge corpus is removed (vc90 Change 3b)"; exit 1; fi
echo "negative census: no assets/self/** in the shipped APK: PASS"
# vc103 Scope A: the direct-route payload asset must actually
# ship — a missing asset would leave the helper unstartable while
# every other gate stayed green.
zipinfo -1 "$FINAL" | grep -q '^assets/nova-direct-payload.jar$' || { echo "FATAL: assets/nova-direct-payload.jar missing from signed APK"; exit 1; }
echo "direct-route payload asset present in the shipped APK: PASS"
# vc73 (owner order 2026-11-18): the vc69 T1 tunnel census is
# RETIRED — the tunnel (GoBackend VpnService, NovaTunnelManager,
# wireguard markers) is removed from the manifest and the dex;
# a presence gate for a removed system would fail by design.
python3 "$TREE/gates/needed_census.py" "$FINAL" || { echo "FATAL: NEEDED census failed — a shipped .so has an unresolvable DT_NEEDED (vc69 REA F3)"; exit 1; }
# Bridge-method census (132 of record + LM/F-6 delta; the EB delta retired in vc73) via dexdump.
python3 "$TREE/gates/bridge_census.py" "$FINAL" || { echo "FATAL: bridge-method census failed"; exit 1; }
echo "BUILD OK: $FINAL (vc=$VC vn=$VN)"
sha256sum "$FINAL"
