#!/bin/bash
# Phase 4 physical-device benchmarks for NovaPhone (read-only: restarts the app to measure; changes no app data).
# Usage: bash tests/device-benchmarks.sh [adb-serial]
set -u
SERIAL="${1:-$(adb devices | awk 'NR>1 && $2=="device"{print $1; exit}')}"
if [ -z "$SERIAL" ]; then echo "NO-DEVICE: adb has no device online" >&2; exit 2; fi
A=(adb -s "$SERIAL")
PKG=com.nova.agent
ACT="$PKG/.NovaMainActivity"

total_of() { grep -oE "TotalTime: [0-9]+" | awk '{print $2}'; }
avg() { awk '{s+=$1; n++} END {if(n) printf "%.0f", s/n}'; }

echo "== device: $SERIAL =="
"${A[@]}" shell getprop ro.product.model 2>/dev/null | tr -d '\r'
echo -n "installed: "; "${A[@]}" shell dumpsys package "$PKG" 2>/dev/null | grep -m1 versionCode | tr -d '\r'
echo

echo "== cold start (force-stop -> am start -W), 3 runs =="
cold=()
for i in 1 2 3; do
  "${A[@]}" shell am force-stop "$PKG" >/dev/null 2>&1
  sleep 1
  t=$("${A[@]}" shell am start -W -n "$ACT" 2>/dev/null | total_of | head -1)
  [ -n "${t:-}" ] && cold+=("$t")
  echo "  run $i: ${t:-n/a} ms"
done
printf "  cold avg: "; printf "%s\n" "${cold[@]}" | avg; echo " ms"

echo "== warm start (HOME -> am start -W), 3 runs =="
warm=()
for i in 1 2 3; do
  "${A[@]}" shell input keyevent KEYCODE_HOME >/dev/null 2>&1
  sleep 1
  t=$("${A[@]}" shell am start -W -n "$ACT" 2>/dev/null | total_of | head -1)
  [ -n "${t:-}" ] && warm+=("$t")
  echo "  run $i: ${t:-n/a} ms"
done
printf "  warm avg: "; printf "%s\n" "${warm[@]}" | avg; echo " ms"

echo "== memory after launch (dumpsys meminfo) =="
sleep 2
pid=$("${A[@]}" shell pidof "$PKG" 2>/dev/null | tr -d '\r' | awk '{print $1}')
echo "  pid: ${pid:-none}"
"${A[@]}" shell dumpsys meminfo "$PKG" 2>/dev/null | grep -E "TOTAL PSS|TOTAL RSS" | head -2 | sed 's/^/  /'

echo "== battery =="
"${A[@]}" shell dumpsys battery 2>/dev/null | grep -E "^  (level|status):" | tr '\n' ' ' | sed 's/^/  /'; echo

echo "== crash markers in current log buffer =="
echo -n "  FATAL EXCEPTION lines: "
"${A[@]}" logcat -d -t 4000 2>/dev/null | grep -c "FATAL EXCEPTION" || true
echo "done"
