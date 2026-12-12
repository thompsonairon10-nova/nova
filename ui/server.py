#!/usr/bin/env python3
"""Nova repo UI server (stdlib only, loopback). Serves ui/index.html plus:
  GET  /api/status       agent info + ADB devices + local service health
  POST /api/signed-url   mint an ElevenLabs signed URL server-side (key stays here)
Run: python3 ui/server.py   (binds 127.0.0.1:17661)
"""
import json
import os
import subprocess
import sys
import urllib.error
import urllib.request
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, ROOT)
import elevenlabs_live_voice as lv  # noqa: E402

ADB = os.environ.get("ADB_PATH") or os.path.expanduser("~/platform-tools/adb")


def adb_devices():
    devs = []
    try:
        r = subprocess.run([ADB, "devices", "-l"], capture_output=True, text=True, timeout=15)
        for line in (r.stdout or "").splitlines()[1:]:
            parts = line.split()
            if len(parts) >= 2:
                devs.append({"serial": parts[0], "state": parts[1]})
    except Exception as e:
        return {"error": str(e)[:200], "devices": devs}
    return {"devices": devs}


def health(url):
    try:
        with urllib.request.urlopen(url, timeout=5) as r:
            return r.status
    except Exception:
        return None


class Handler(BaseHTTPRequestHandler):
    def log_message(self, fmt, *args):
        pass

    def send_json(self, obj, code=200):
        body = json.dumps(obj).encode()
        self.send_response(code)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def do_GET(self):
        if self.path in ("/", "/index.html"):
            data = open(os.path.join(ROOT, "ui", "index.html"), "rb").read()
            self.send_response(200)
            self.send_header("Content-Type", "text/html; charset=utf-8")
            self.send_header("Content-Length", str(len(data)))
            self.end_headers()
            self.wfile.write(data)
            return
        if self.path == "/api/status":
            cfg = {}
            try:
                cfg = json.load(open(os.path.join(ROOT, "elevenlabs-live-voice.json")))
            except Exception:
                pass
            self.send_json({
                "agent_id": cfg.get("agent_id", ""),
                "agent_name": cfg.get("agent_name", ""),
                "voice_name": cfg.get("voice_name", ""),
                "voice_id": cfg.get("voice_id", ""),
                "adb": adb_devices(),
                "services": {
                    "mcp17658": health("http://127.0.0.1:17658/health"),
                    "ui17660": health("http://127.0.0.1:17660/"),
                    "stream17655": health("http://127.0.0.1:17655/health"),
                },
            })
            return
        self.send_json({"error": "not found"}, 404)

    def do_POST(self):
        if self.path == "/api/signed-url":
            try:
                url = lv.get_signed_url()
                self.send_json({"signedUrl": url})
            except urllib.error.HTTPError as e:
                self.send_json({"error": f"ElevenLabs HTTP {e.code}"}, 502)
            except Exception as e:
                self.send_json({"error": str(e)[:300]}, 500)
            return
        self.send_json({"error": "not found"}, 404)


if __name__ == "__main__":
    print("Nova UI on http://127.0.0.1:17661/", flush=True)
    ThreadingHTTPServer(("127.0.0.1", 17661), Handler).serve_forever()
