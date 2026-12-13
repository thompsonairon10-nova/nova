#!/bin/zsh
# Nova phone ADB wireless pairing helper (owner-run; the pairing code and
# port only appear on the phone screen, so this step is yours).
# 1) Phone: Settings > System > Developer options > Wireless debugging ON
# 2) Tap "Pair device with pairing code" and KEEP that dialog open.
# 3) Run this script and enter exactly what the phone shows.
ADB="$HOME/platform-tools/adb"
echo "== Nova phone ADB pairing =="
echo "Phone: open Wireless debugging > Pair device with pairing code (keep it open)."
read "PAIR_ADDR?Pairing address IP:port shown on phone: "
read "CODE?6-digit pairing code shown on phone: "
"$ADB" pair "$PAIR_ADDR" "$CODE"
echo "--- discovered connect services (optional): ---"
"$ADB" mdns services || true
read "CONNECT_ADDR?Connect address IP:port (from pair success or mdns; Enter to skip): "
if [[ -n "$CONNECT_ADDR" ]]; then
  "$ADB" connect "$CONNECT_ADDR"
fi
echo "--- devices ---"
"$ADB" devices -l
echo "Paired/connected devices above with 'device' status = phone debugging LIVE."
