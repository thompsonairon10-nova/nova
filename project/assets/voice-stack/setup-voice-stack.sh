#!/usr/bin/env bash
# Nova talk-back stack setup — runs in her Linux, from
# ~/nova-voice/ (deployed there by the app from
# assets/voice-stack/). Idempotent: safe to re-run; each leg
# checks before it downloads.
#
# What it installs (sizes stated before anything downloads):
#   - a Python venv with the pinned requirements
#     (faster-whisper, chatterbox-tts, kokoro — a few hundred
#     MB of wheels)
#   - the Whisper hearing model (faster-whisper "small",
#     ~460 MB) into models/whisper/
#   - the Chatterbox-Nano speaking weights (~440 MB) into
#     models/chatterbox-nano/ when the package exposes them;
#     Kokoro's weights (~330 MB) download on first use of the
#     fallback leg.
# Total first-run download: roughly 1.2 GB. Offline after.
#
# It writes the readiness record (stack.json) LAST, and only
# with the legs it actually verified — a leg that failed is
# recorded not-ready, never wished ready.
set -u
cd "$(dirname "$0")"
STACK="$PWD"
mkdir -p "$STACK/models"
LOG="$STACK/setup.log"
exec >>"$LOG" 2>&1
echo "=== voice stack setup $(date -u +%FT%TZ) ==="

HEAR_READY=false
SPEAK_READY=false
SPEAK_ENGINE="none"
HEAR_MODEL=""

# A failed ensurepip can leave a working interpreter without pip. Repair
# it in place. Never install packages into the phone's system interpreter.
PY="$STACK/venv/bin/python"
prepare_env() {
  if ! "$PY" -c 'import sys; assert sys.prefix != sys.base_prefix'; then
    python3 -m venv --without-pip "$STACK/venv" || return 1
    "$PY" -c 'import sys; assert sys.prefix != sys.base_prefix' || return 1
  fi
  "$PY" -m pip --version && return 0
  "$PY" -m ensurepip --upgrade || {
    echo "ensurepip failed; trying system pip targeted at the private venv"
    python3 -m pip --python "$PY" install --disable-pip-version-check pip || return 1
  }
  "$PY" -m pip --version
}

if prepare_env; then
  # A speaker dependency conflict must not prevent installing Whisper.
  grep -E '^(faster-whisper|ctranslate2|numpy|soundfile)[=<>]' "$STACK/requirements.txt" > "$STACK/hearing-requirements.txt"
  "$PY" -m pip install --quiet -r "$STACK/hearing-requirements.txt" || echo "hearing package install FAILED"
  "$PY" -m pip install --quiet -r "$STACK/requirements.txt" || echo "full voice package install FAILED"
else
  echo "venv bootstrap failed; checking existing local runtimes only"
fi

model_complete() {
  local file
  for file in model.bin tokenizer.json vocabulary.txt config.json; do
    [ -s "$STACK/models/whisper/$file" ] || return 1
  done
}

# --- bundled hearing model (payload v11+, ear lane): when the
# Whisper model already rides inside her Linux payload (usr/share/
# nova-voice/models/whisper/), seed it from there — the phone then
# never depends on a mid-setup download for her ear. The download
# leg below stands untouched for payloads without the bundled copy.
BUNDLED_MODEL=""
if [ -n "${HOME:-}" ]; then
  BUNDLED_MODEL="$(cd "$HOME/.." 2>/dev/null && pwd)/usr/share/nova-voice/models/whisper"
fi
if ! model_complete && [ -n "$BUNDLED_MODEL" ] && [ -f "$BUNDLED_MODEL/model.bin" ]; then
  echo "seeding the Whisper hearing model from the bundled copy in her Linux…"
  mkdir -p "$STACK/models/whisper"
  cp "$BUNDLED_MODEL/model.bin" "$BUNDLED_MODEL/tokenizer.json" "$BUNDLED_MODEL/vocabulary.txt" "$BUNDLED_MODEL/config.json" "$STACK/models/whisper/" \
    && echo "bundled hearing model seeded" || echo "bundled model seed FAILED"
fi

# --- hearing model (faster-whisper small, ~460 MB) ---
if ! model_complete; then
  echo "downloading the Whisper hearing model (~460 MB)…"
  "$PY" - <<'EOF' || echo "whisper download FAILED"
from huggingface_hub import snapshot_download
snapshot_download("Systran/faster-whisper-small", local_dir="models/whisper")
EOF
fi
# Exercise the same CPU/int8 model and VAD path as nova_hear.py, offline.
if model_complete && HF_HUB_OFFLINE=1 "$PY" - <<'EOF'
import numpy as np
from faster_whisper import WhisperModel
model = WhisperModel("models/whisper", device="cpu", compute_type="int8", local_files_only=True)
segments, _ = model.transcribe(np.zeros(16000, dtype=np.float32), beam_size=1, vad_filter=True)
list(segments)
EOF
then
  HEAR_READY=true
  HEAR_MODEL="faster-whisper small (local)"
fi

# --- speaking weights (Chatterbox-Nano, ~440 MB) ---
if [ ! -d "$STACK/models/chatterbox-nano" ]; then
  echo "downloading the Chatterbox-Nano speaking weights (~440 MB)…"
  "$PY" - <<'EOF' || echo "chatterbox download FAILED"
from huggingface_hub import snapshot_download
snapshot_download("ResembleAI/chatterbox-nano", local_dir="models/chatterbox-nano")
EOF
fi
if [ -d "$STACK/models/chatterbox-nano" ] && "$PY" - <<'EOF'
from pathlib import Path
import chatterbox.tts
assert any(p.stat().st_size > 0 for p in Path("models/chatterbox-nano").rglob("*")
           if p.suffix in (".safetensors", ".pt", ".pth") and p.is_file())
EOF
then
  SPEAK_READY=true
  SPEAK_ENGINE="chatterbox-nano"
fi

# --- readiness record (the app side's one truth) ---
python3 - "$HEAR_READY" "$SPEAK_READY" "$SPEAK_ENGINE" "$HEAR_MODEL" <<'EOF'
import json, sys, os
hear, speak, engine, model = sys.argv[1] == "true", sys.argv[2] == "true", sys.argv[3], sys.argv[4]
rec = {
    "installed": True,
    "hearReady": hear,
    "speakReady": speak,
    "speakEngine": engine,
    "hearModel": model,
    "note": "set up by setup-voice-stack.sh",
}
tmp = "stack.json.tmp." + str(os.getpid())
with open(tmp, "w", encoding="utf-8") as fh:
    json.dump(rec, fh)
os.replace(tmp, "stack.json")
print("readiness record written:", rec)
EOF
record_status=$?
echo "=== setup done ==="
[ "$record_status" -eq 0 ] && [ "$HEAR_READY" = true ]
