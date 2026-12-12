#!/usr/bin/env python3
"""Nova live voice: mint a short-lived ElevenLabs signed URL server-side.

Key: ELEVENLABS_API_KEY from nova/.env (or the process environment).
Agent: elevenlabs-live-voice.json next to this file.
Usage: python3 elevenlabs_live_voice.py [--check]
  default: prints JSON {"signedUrl": "..."} for a backend caller (phone bridge)
           to hand to the client. Never expose the API key to the client.
  --check: prints only status/host/path/token-length summary (safe for logs).
"""
import json
import os
import sys
import urllib.parse
import urllib.request

ROOT = os.path.dirname(os.path.abspath(__file__))


def load_key():
    if os.environ.get("ELEVENLABS_API_KEY"):
        return os.environ["ELEVENLABS_API_KEY"]
    env_path = os.path.join(ROOT, ".env")
    if os.path.exists(env_path):
        for line in open(env_path):
            if line.startswith("ELEVENLABS_API_KEY="):
                return line.split("=", 1)[1].strip().strip('"').strip("'")
    return ""


def get_signed_url():
    key = load_key()
    cfg = json.load(open(os.path.join(ROOT, "elevenlabs-live-voice.json")))
    agent_id = cfg.get("agent_id", "")
    url = (
        "https://api.elevenlabs.io/v1/convai/conversation/get-signed-url?agent_id="
        + urllib.parse.quote(agent_id)
    )
    req = urllib.request.Request(
        url, headers={"xi-api-key": key, "Accept": "application/json"}
    )
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.loads(r.read().decode()).get("signed_url", "")


if __name__ == "__main__":
    signed = get_signed_url()
    if "--check" in sys.argv:
        p = urllib.parse.urlparse(signed)
        print(f"signedUrl OK host={p.netloc} path={p.path} query_len={len(p.query)}")
    else:
        print(json.dumps({"signedUrl": signed}))
