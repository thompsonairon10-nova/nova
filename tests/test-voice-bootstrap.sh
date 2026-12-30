#!/usr/bin/env bash
# Offline setup regression tests. No phone, credentials or downloads.
set -eu
src="$(cd "$(dirname "$0")/../project/assets/voice-stack" && pwd)"
root=$(mktemp -d)
trap 'rm -rf "$root"' EXIT
export HOME="$root/home"
mkdir -p "$HOME" "$root/bin" "$root/venv/bin" "$root/models/whisper" "$root/models/chatterbox-nano"
cp "$src/setup-voice-stack.sh" "$src/requirements.txt" "$root/"
cd "$root"
export REAL_PYTHON="$(command -v python3)"
export PATH="$root/bin:$PATH"
cat >bin/python3 <<'SH'
#!/bin/bash
if [ "$1" = -m ]; then
  [ "$2" = pip ] && [ "$3" = --python ] && [ "$4" = "$PWD/venv/bin/python" ] || exit 2
  touch bootstrapped
  exit 0
fi
exec "$REAL_PYTHON" "$@"
SH
cat >venv/bin/python <<'SH'
#!/bin/bash
case "$1:$2" in
  -c:*) exit 0 ;;
  -m:ensurepip) exit 1 ;;
  -m:pip)
    [ -f bootstrapped ] || exit 1
    case "$*" in
      *hearing-requirements.txt) grep -q faster-whisper hearing-requirements.txt && touch installed; exit $? ;;
      *requirements.txt) exit 1 ;;
    esac
    exit 0 ;;
esac
code=$(cat)
case "$code" in
  *model.transcribe*) [ -f installed ] && [ ! -f broken ]; exit $? ;;
  *) exit 1 ;;
esac
SH
chmod +x bin/python3 venv/bin/python
for f in model.bin tokenizer.json vocabulary.txt config.json; do echo data > "models/whisper/$f"; done
touch venv/preserve
bash setup-voice-stack.sh
test -f venv/preserve
"$REAL_PYTHON" -c 'import json; r=json.load(open("stack.json")); assert r["hearReady"] and not r["speakReady"]'
touch broken
if bash setup-voice-stack.sh; then exit 1; fi
"$REAL_PYTHON" -c 'import json; assert not json.load(open("stack.json"))["hearReady"]'
rm broken models/whisper/config.json
if bash setup-voice-stack.sh; then exit 1; fi
"$REAL_PYTHON" -c 'import json; assert not json.load(open("stack.json"))["hearReady"]'
echo "voice setup regression tests passed"
