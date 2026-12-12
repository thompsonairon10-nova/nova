#!/usr/bin/env python3
"""Nova repo UI server (stdlib only, loopback). Serves ui/index.html plus:
  GET  /api/status       agent info + ADB devices + local service health
  POST /api/signed-url   mint an ElevenLabs signed URL server-side (key stays here)
  POST /api/webhook/tool ElevenLabs webhook-tool receiver: executes the same
                         local handlers as the voice loop's client tools
                         (memory/skills/files). Token-gated (Bearer, file
                         ~/.nova-cli/voice-webhook-token.txt); shell commands
                         are refused here (spoken confirmation only).
Run: python3 ui/server.py   (binds 127.0.0.1:17661)
"""
import hmac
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
import nova_client_tools as nct  # noqa: E402

WEBHOOK_TOKEN_FILE = os.path.expanduser("~/.nova-cli/voice-webhook-token.txt")


def webhook_token():
    try:
        return open(WEBHOOK_TOKEN_FILE).read().strip()
    except Exception:
        return ""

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
        if self.path == "/api/webhook/tool":
            token = webhook_token()
            auth = self.headers.get("Authorization", "")
            if not token or not hmac.compare_digest(auth, f"Bearer {token}"):
                self.send_json({"error": "unauthorized"}, 401)
                return
            try:
                length = int(self.headers.get("Content-Length") or 0)
                body = json.loads(self.rfile.read(length).decode() or "{}") if length else {}
            except Exception:
                self.send_json({"result": "invalid JSON body"}, 400)
                return
            # ElevenLabs webhook format: {tool_name, parameters, conversation_id};
            # also accept friendly {tool/name, args/parameters} shapes.
            tool = str(body.get("tool_name") or body.get("tool") or body.get("name") or "").strip()
            # webhook-tool names are prefixed (nova_memory_search) to differ from
            # the agent's client tools; strip the prefix to reuse local handlers.
            local_tool = tool[len("nova_"):] if tool.startswith("nova_") else tool
            params = body.get("parameters") or body.get("args") or body.get("arguments") or {}
            if not isinstance(params, dict):
                params = {}
            if local_tool == "run_local_command":
                self.send_json({"result": "run_local_command is refused on the webhook path: it requires Harlem's spoken confirmation in the live client-tool path."})
                return
            try:
                if local_tool == "run_sister_tool":
                    # webhook path: read-only inner tools only (enforced in handler)
                    result = nct.run_sister_tool_webhook(params)
                else:
                    result = nct.run_client_tool(local_tool, params)
                self.send_json({"result": str(result)[:8000]})
            except Exception as e:
                self.send_json({"result": f"tool error: {str(e)[:300]}"})
            return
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
