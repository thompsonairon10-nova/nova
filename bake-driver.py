import sys, json, urllib.request, subprocess, os
key = sys.stdin.read().strip()
if not key:
    print("ABORT: no key"); sys.exit(2)
req = urllib.request.Request("https://openrouter.ai/api/v1/auth/key",
    headers={"Authorization": "Bearer " + key})
try:
    with urllib.request.urlopen(req, timeout=30) as r:
        d = json.load(r)["data"]
    print("KEY LIVE: limit=%s usage=%s remaining=%s" % (d.get("limit"), d.get("usage"), (d.get("limit") or 0) - (d.get("usage") or 0)))
except Exception as e:
    print("KEY VERIFY FAILED:", type(e).__name__, str(e)[:120]); sys.exit(3)
p = subprocess.run(["python3", os.path.expanduser("~/workspace/nova-vc231/bake-launcher.py")],
                   input=key, capture_output=True, text=True)
print(p.stdout[-1200:])
if p.stderr: print("STDERR:", p.stderr[-300:])
print("LAUNCHER EXIT:", p.returncode)
