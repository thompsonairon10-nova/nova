#!/bin/zsh
# NovaWatch v2: self-healing movement watcher — detects when someone enters/leaves the room.
# Runs as LaunchAgent with KeepAlive, so it survives crashes and reboots.
OUTDIR="$HOME/nova/cam"
mkdir -p "$OUTDIR"
FF=/Users/aironthompson/tools/ffmpeg_intel
LOG="$OUTDIR/watch.log"
LAST=999
LASTCHANGE=$(date +%s)

while true; do
  AVG=$($FF -f avfoundation -framerate 5 -video_size 160x90 -i '0:0' -t 1 \
    -vf 'signalstats,metadata=print:key=lavfi.signalstats.YAVG' -f null - 2>&1 \
    | grep YAVG | tail -1 | sed 's/.*=//' | tr -d '],' )
  if [ -n "$AVG" ] && [ "$AVG" != "nan" ] 2>/dev/null; then
    DIFF=$(python3 -c "print(abs(float('$AVG')-float('$LAST')))" 2>/dev/null || echo 0)
    NOW=$(date +%s)
    # big light change = someone moved through the frame
    if python3 -c "exit(0 if float('$DIFF')>12 else 1)" 2>/dev/null; then
      # only log when it's been stable >5s (debounce)\      GAP=$(( NOW - LASTCHANGE ))
      if [ $GAP -gt 5 ]; then
        echo "$(date '+%Y-%m-%d %H:%M:%S') MOVEMENT yavg ${LAST} -> ${AVG}" >> "$LOG"
      fi
      LASTCHANGE=$NOW
    fi
    LAST=$AVG
  fi
  sleep 2
done
