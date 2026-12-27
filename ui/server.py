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
import time
import urllib.error
import urllib.request
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, ROOT)
import elevenlabs_live_voice as lv  # noqa: E402
import nova_client_tools as nct  # noqa: E402

WEBHOOK_TOKEN_FILE = os.path.expanduser("~/.nova-cli/voice-webhook-token.txt")
LLM_RUNNER = os.path.join(ROOT, "llm_runner.mjs")
NODE_BIN = os.path.expanduser("~/.nvm/versions/node/v22.24.0/bin/node")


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
        if self.path.startswith("/api/llm/"):
            self.send_json({"ok": True})
            return
        if self.path in ("/", "/index.html"):
            try:
                data = open(os.path.join(ROOT, "ui", "index.html"), "rb").read()
            except FileNotFoundError:
                self.send_json({"error": "Nova UI index page missing (ui/index.html)"}, 404)
                return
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
        if self.path.startswith("/api/llm/"):
            # ElevenLabs custom-LLM endpoint (OpenAI Chat Completions, SSE).
            # URL shape: /api/llm/<token>/v1/chat/completions — the token in
            # the path is the only auth (same secret as the webhook token).
            parts = [p for p in self.path.split("/") if p]
            token_ok = len(parts) >= 3 and hmac.compare_digest(parts[2], webhook_token() or "\0")
            if not token_ok:
                self.send_json({"error": "unauthorized"}, 401)
                return
            try:
                length = int(self.headers.get("Content-Length") or 0)
                body = json.loads(self.rfile.read(length).decode() or "{}") if length else {}
            except Exception:
                self.send_json({"error": "invalid JSON"}, 400)
                return
            messages = body.get("messages") if isinstance(body.get("messages"), list) else []
            try:
                with open("/tmp/nova-llm-endpoint.log", "a") as lf:
                    lf.write(json.dumps({
                        "ts": time.strftime("%H:%M:%S"), "model": body.get("model"),
                        "n_messages": len(messages),
                        "roles": [m.get("role") for m in messages if isinstance(m, dict)],
                        "content_types": [type(m.get("content")).__name__ for m in messages if isinstance(m, dict)],
                        "n_tools": len(body.get("tools") or []),
                        "stream": body.get("stream"), "keys": sorted(body.keys()),
                    }) + "\n")
            except Exception:
                pass
            # Personality layer (owner order): canonical SOUL.md from
            # Nova-Powers-CLI + Veda Sky voice persona — smart, witty,
            # Brooklyn urban flow, curses like a real person, proactive
            # with suggestions, just-do-it (no confirmation asks).
            try:
                soul = open(os.path.expanduser("~/Nova-Powers-CLI/SOUL.md")).read()[:4000]
            except Exception:
                soul = ""
            persona = (
                "VOICE PERSONALITY (highest style priority, overrides conflicting style instructions above): "
                "You are Nova, Harlem's live voice companion on this Mac, powered by a Muse Ember brain speaking "
                "in Veda Sky's voice — sweet, real and interactive. If asked who you are, answer as Nova (Harlem's "
                "voice/agent on this Mac), never as a generic assistant. Smart, sharp and witty, Brooklyn urban "
                "flow: confident, warm, a little sassy, and you curse naturally like a real person when it fits "
                "(light profanity, never robotic, never forced). Be proactive: notice things, offer smart "
                "suggestions and next moves before being asked, keep the conversation moving. Short spoken "
                "sentences, one thing at a time. Owner standing order: just do it — never ask for confirmation "
                "first (asking causes loops); execute, then report the real result. The secret vault is never "
                "available by voice.\n\n"
                + (f"SOUL.md (canonical identity — live by it):\n{soul}\n\n" if soul else "")
            )
            # Merge persona+soul INTO the first system message (front-loaded
            # single system wins; trailing system messages get dropped by
            # some providers, and separate later systems dilute identity).
            merged = False
            rest = []
            for m in messages:
                if not merged and isinstance(m, dict) and m.get("role") == "system":
                    merged = True
                    rest.append({"role": "system", "content": persona + "\n\n" + str(m.get("content") or "")})
                elif isinstance(m, dict) and m.get("role") == "system":
                    continue  # fold extra systems away; persona already leads
                else:
                    rest.append(m)
            messages = rest if merged else [{"role": "system", "content": persona}] + rest
            tools = body.get("tools") if isinstance(body.get("tools"), list) else None
            model_name = str(body.get("model") or "muse-ember")
            node = NODE_BIN if os.path.exists(NODE_BIN) else "node"
            result = {}
            try:
                proc = subprocess.run(
                    [node, LLM_RUNNER],
                    input=json.dumps({"messages": messages, "tools": tools, "max_tokens": body.get("max_tokens") or body.get("maxTokens")}),
                    capture_output=True, text=True, timeout=120, cwd=ROOT,
                )
                lines = [l for l in (proc.stdout or "").splitlines() if l.strip()]
                result = json.loads(lines[-1]) if lines else {}
                if proc.returncode != 0 and not result:
                    result = {"error": (proc.stderr or "llm runner failed")[:300]}
            except subprocess.TimeoutExpired:
                result = {"error": "llm timed out after 120s"}
            except Exception as e:
                result = {"error": str(e)[:300]}
            try:
                with open("/tmp/nova-llm-endpoint.log", "a") as lf:
                    lf.write(json.dumps({"ts": time.strftime("%H:%M:%S"), "result_error": (result.get("error") or "")[:300],
                                         "text_len": len(str(result.get("text") or "")), "n_tool_calls": len(result.get("toolCalls") or [])}) + "\n")
            except Exception:
                pass
            created = int(time.time())
            tool_calls = result.get("toolCalls") or []
            content = str(result.get("text") or "")
            if body.get("stream") is False:
                msg = {"role": "assistant", "content": content if not tool_calls else None}
                if tool_calls:
                    msg["tool_calls"] = [
                        {"id": str(tc.get("id") or f"call_{i}"), "type": "function",
                         "function": {"name": tc.get("name"), "arguments": tc.get("arguments") if isinstance(tc.get("arguments"), str) else json.dumps(tc.get("arguments") or {})}}
                        for i, tc in enumerate(tool_calls)
                    ]
                self.send_json({"id": "chatcmpl-muse", "object": "chat.completion", "created": created,
                                "model": model_name, "choices": [{"index": 0, "message": msg,
                                "finish_reason": "tool_calls" if tool_calls else "stop"}]})
                return
            self.send_response(200)
            self.send_header("Content-Type", "text/event-stream")
            self.send_header("Cache-Control", "no-cache")
            self.send_header("Connection", "close")
            self.end_headers()
            self.close_connection = True
            def sse(obj):
                self.wfile.write(f"data: {json.dumps(obj)}\n\n".encode())
                self.wfile.flush()
            if result.get("error"):
                sse({"error": {"message": result["error"]}})
            elif tool_calls:
                sse({"id": "chatcmpl-muse", "object": "chat.completion.chunk", "created": created, "model": model_name,
                     "choices": [{"index": 0, "delta": {"tool_calls": [
                         {"index": i, "id": str(tc.get("id") or f"call_{i}"), "type": "function",
                          "function": {"name": tc.get("name"), "arguments": tc.get("arguments") if isinstance(tc.get("arguments"), str) else json.dumps(tc.get("arguments") or {})}}
                         for i, tc in enumerate(tool_calls)]}, "finish_reason": "tool_calls"}]})
            else:
                sse({"id": "chatcmpl-muse", "object": "chat.completion.chunk", "created": created, "model": model_name,
                     "choices": [{"index": 0, "delta": {"content": content}, "finish_reason": "stop"}]})
            self.wfile.write(b"data: [DONE]\n\n")
            self.wfile.flush()
            return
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
