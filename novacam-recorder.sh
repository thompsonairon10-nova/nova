#!/bin/zsh
# NovaCam v2: continuous camera recording via chunk loop (rotation by prune)
OUTDIR="$HOME/nova/cam"
mkdir -p "$OUTDIR"
FF=~/tools/ffmpeg_intel
MAX_SEGS=20

# stop any prior recorder
if [ -f "$OUTDIR/recorder.pid" ]; then kill $(cat "$OUTDIR/recorder.pid") 2>/dev/null; fi

nohup zsh -c '
OUTDIR="$HOME/nova/cam"; FF=~/tools/ffmpeg_intel; MAX_SEGS=20
while true; do
  STAMP=$(date +%Y%m%d_%H%M%S)
  "$FF" -f avfoundation -framerate 30 -video_size 1280x720 -i "0:0" \
    -t 1800 -c:v libx264 -preset veryfast -crf 28 -c:a aac -b:a 64k \
    "$OUTDIR/seg_${STAMP}.mp4" -y >> "$OUTDIR/recorder.log" 2>&1
  ls -t "$OUTDIR"/seg_*.mp4 2>/dev/null | tail -n +$((MAX_SEGS+1)) | while read f; do rm -f "$f"; done
  sleep 1
done
' > /dev/null 2>&1 &

echo $! > "$OUTDIR/recorder.pid"
echo "recorder loop started pid $(cat "$OUTDIR/recorder.pid")"
