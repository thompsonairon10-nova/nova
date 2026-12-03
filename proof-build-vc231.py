#!/usr/bin/env python3
"""vc231 proof-build launcher (build 34, v15.5.133).
Dummy baked values only (proofdummy-sd119-*), the freeze
fictional keystore (build.sh generates it, CN=Android Debug),
TMPDIR on the freeze tmpdir. No real key is read or handled
by this freeze."""
import os
import subprocess
import sys

TREE = os.path.expanduser("~/workspace/nova-vc231")
LOG = os.path.expanduser("~/workspace/nova-vc231/logs/build-proof.log")
TMPDIR = "/home/hatch/workspace/nova-vc231/tmpdir"

os.makedirs(TMPDIR, exist_ok=True)
env = dict(os.environ)
env["TMPDIR"] = TMPDIR
env["NOVA_KEYSTORE"] = "/home/hatch/workspace/nova-vc231/proof.keystore"
env["NOVA_BAKED_KEY_OPENROUTER"] = "proofdummy-sd119-openrouter"
env["NOVA_BAKED_KEY_GOOGLE"] = "proofdummy-sd119-google"
env["NOVA_BAKED_KEY_ELEVENLABS"] = "proofdummy-sd119-elevenlabs"
env["NOVA_BAKED_CLIENT_GITHUB"] = "proofdummy-sd119-github"
env["NOVA_BAKED_CLIENT_SPOTIFY"] = "proofdummy-sd119-spotify"
env["NOVA_BAKED_CLIENT_DROPBOX"] = "proofdummy-sd119-dropbox"
env["NOVA_BAKED_CLIENT_ZOOM"] = "proofdummy-sd119-zoom"
env["NOVA_BAKED_CLIENT_YOUTUBE"] = "proofdummy-sd119-youtube"
env["NOVA_BAKED_CLIENT_X"] = "proofdummy-sd119-x"

print("PROOF BUILD START: dummy values only, fictional keystore; log ->", LOG)
with open(LOG, "w") as log:
    proc = subprocess.run(
        ["bash", "build.sh"], cwd=TREE, env=env,
        stdout=log, stderr=subprocess.STDOUT,
    )
print("PROOF BUILD EXIT CODE:", proc.returncode)
with open(LOG) as f:
    tail = f.read().splitlines()[-15:]
print("--- build-proof.log tail ---")
for line in tail:
    print(line)
sys.exit(proc.returncode)
