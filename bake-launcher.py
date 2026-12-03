#!/usr/bin/env python3
"""vc219 FINAL BAKE launcher (parent only). Reads the OpenRouter key from stdin,
parses the ElevenLabs key from the project env file itself, injects both
via environment only, and runs the tree's build.sh with the full log
captured. No key value is written to any file or printed."""
import os
import subprocess
import sys

TREE = os.path.expanduser("~/workspace/nova-vc230")
LOG = os.path.expanduser("~/workspace/nova-vc230/logs/bake.log")
ENV_FILE = os.path.expanduser("~/workspace/elevenlabs-project/.env.local")
TMPDIR = os.path.expanduser("~/workspace/nova-vc230/tmpdir")

openrouter_key = sys.stdin.read().strip()
if not openrouter_key:
    print("BAKE ABORT: no OpenRouter key on stdin")
    sys.exit(2)

elevenlabs_key = None
with open(ENV_FILE) as f:
    for line in f:
        line = line.strip()
        if line.startswith("ELEVENLABS_API_KEY="):
            elevenlabs_key = line.split("=", 1)[1].strip().strip('"').strip("'")
            break
if not elevenlabs_key:
    print("BAKE ABORT: ElevenLabs key not found in env file")
    sys.exit(2)

os.makedirs(TMPDIR, exist_ok=True)
os.makedirs(os.path.dirname(LOG), exist_ok=True)
env = dict(os.environ)
env["NOVA_BAKED_KEY_OPENROUTER"] = openrouter_key
env["NOVA_BAKED_KEY_ELEVENLABS"] = elevenlabs_key
env["TMPDIR"] = TMPDIR

print("BAKE START: keys injected via environment (OpenRouter + ElevenLabs); log ->", LOG)
with open(LOG, "w") as log:
    proc = subprocess.run(
        ["bash", "build.sh"], cwd=TREE, env=env,
        stdout=log, stderr=subprocess.STDOUT,
    )
print("BAKE EXIT CODE:", proc.returncode)
with open(LOG) as f:
    tail = f.read().splitlines()[-15:]
print("--- bake.log tail ---")
for line in tail:
    print(line)
