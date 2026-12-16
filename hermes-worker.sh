#!/bin/bash
# Hermes worker driver for ~/nova/build.sh (owner order 2026-12-14)
# Secrets: injected ONLY into this child process env (never written to files/logs).
# Signing: lineage debug keystore (default in build.sh) — same cert as installed 218 (350/c213).
set -u
cd ~/nova
# injected by parent (Powers) at spawn time
: "${NOVA_BAKED_KEY_OPENROUTER:?router key missing from build env}"
# lineage signing values = build.sh documented defaults (debug.keystore / android / androiddebugkey)
export NOVA_KEYSTORE="$HOME/workspace/nova-apk/debug.keystore"
export NOVA_KS_PASS="android"
export NOVA_KEY_PASS="android"
export NOVA_KEY_ALIAS="androiddebugkey"
export JAVA_HOME="$HOME/workspace/nova-apk/toolchain/jdk17"
export PATH="$JAVA_HOME/bin:$PATH"
rm -f build/Nova-parity-dev.apk.tmp-ok
SITE_KEY_WRITTEN=0
if [ -f project/assets/keys.html ] || grep -rq "NOVA_SITE" project/ 2>/dev/null; then
  SITE_KEY_WRITTEN=1
fi
echo "=== hermes worker: full foreground build ==="
echo "started: $(date -Is)"
time ./build.sh > build-out/hermes-build.log 2>&1
RC=$?
echo "build_rc=$RC"
if [ $RC -eq 0 ] && [ -f build/Nova-parity-dev.apk ]; then
  "$JAVA_HOME/bin/java" -version 2>&1 | head -1
  TC="$HOME/workspace/nova-apk/toolchain"
  AS="$TC/build-tools-35/android-15/apksigner"
  BT="$TC/build-tools-extract/android-14"
  echo "--- apksigner verify ---"
  "$AS" verify --verbose --print-certs build/Nova-parity-dev.apk 2>&1 | grep -i -E "Verified|SHA-256|signer" | head -8
  echo "--- badging ---"
  "$BT/aapt2" dump badging build/Nova-parity-dev.apk 2>&1 | grep -E "package:|launchable-activity" | head -3
  ls -lh build/Nova-parity-dev.apk
  echo "BUILD OK"
  exit 0
else
  echo "=== last 60 lines of build log ==="
  tail -60 build-out/hermes-build.log
  echo "BUILD FAILED rc=$RC"
  exit $RC
fi
