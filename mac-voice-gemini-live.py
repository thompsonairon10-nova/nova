#!/usr/bin/env python3
"""Nova Gemini-Live style full-duplex voice (ElevenLabs Conversational AI).

Unlike mac-voice-live.sh (5s record -> transcribe -> TTS turns, half-duplex),
this keeps ONE websocket open: continuous mic audio out, continuous agent
audio in, with server-side turn-taking + interruption (talk over Nova and
she stops, like Gemini Live).

Deps: pip3 install websockets sounddevice
Key: ELEVENLABS_API_KEY from ~/nova/.env (server-side only, never logged).
Agent: ~/nova/elevenlabs-live-voice.json (agent_id, 16000 Hz PCM16).
"""
import asyncio, base64, json, os, re, sys, time, urllib.parse, urllib.request, queue, threading

import numpy as np
import sounddevice as sd
import websockets

ROOT = os.path.expanduser("~/nova")
SR = 16000
OUT_SR = 24000  # agent output PCM (patched via agent config below)
BLOCK = 2048  # ~128ms at 16kHz

def load_key():
    if os.environ.get("ELEVENLABS_API_KEY"):
        return os.environ["ELEVENLABS_API_KEY"]
    for line in open(os.path.join(ROOT, ".env")):
        if line.startswith("ELEVENLABS_API_KEY="):
            return line.split("=", 1)[1].strip().strip('"').strip("'")
    return ""

def signed_url():
    cfg = json.load(open(os.path.join(ROOT, "elevenlabs-live-voice.json")))
    url = ("https://api.elevenlabs.io/v1/convai/conversation/get-signed-url?agent_id="
           + urllib.parse.quote(cfg["agent_id"]))
    req = urllib.request.Request(url, headers={"xi-api-key": load_key(), "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=30) as r:
        u = json.loads(r.read().decode())["signed_url"]
        return u + ("&" if "?" in u else "?") + "source=js_sdk&version=1.42.0"

# Outgoing mic -> ws / incoming ws audio -> speaker
to_ws: "queue.Queue[bytes]" = queue.Queue(maxsize=400)
to_spk: "queue.Queue[bytes]" = queue.Queue(maxsize=400)
stop = threading.Event()

_mic_n = 0
def mic_cb(indata, frames, time_info, status):
    global _mic_n
    if status:
        print(f"[mic] {status}", flush=True)
    _mic_n += 1
    if _mic_n % 32 == 0:
        try:
            arr = np.frombuffer(bytes(indata), dtype=np.int16)
            rms = int(np.sqrt(np.mean(arr.astype(np.float64) ** 2))) if arr.size else 0
            print(f"[mic] level rms={rms} peak={int(np.max(np.abs(arr)))}", flush=True)
        except Exception:
            pass
    try:
        to_ws.put_nowait(bytes(indata))
    except queue.Full:
        try: to_ws.get_nowait()
        except queue.Empty: pass
        to_ws.put_nowait(bytes(indata))

# Client tools: executed on this Mac (see nova_client_tools.py) when the
# ElevenLabs agent calls memory_search / remember_fact / search_skills /
# read_skill / read_local_file / run_local_command.
try:
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    from nova_client_tools import run_client_tool, READONLY_TOOLS
    CLIENT_TOOLS_OK = True
    print("🔧 client tools loaded (8)", flush=True)
except Exception as _e:
    run_client_tool = None
    READONLY_TOOLS = set()
    CLIENT_TOOLS_OK = False
    print(f"⚠ client tools unavailable: {_e}", flush=True)

# Spoken-confirmation gate: a fresh, clear "yes" from Harlem unlocks exactly
# one mutating tool call. Anything not provably read-only asks first.
_last_yes_at = 0.0
_YES_RE = re.compile(r"\b(yes|yeah|yep|do it|run it|approve|approved|go ahead|confirmed)\b", re.I)
_YES_WINDOW = 45.0


def _fresh_yes():
    return (time.time() - _last_yes_at) <= _YES_WINDOW


def _consume_yes():
    global _last_yes_at
    _last_yes_at = 0.0


def _is_readonly_inner(tool, args):
    if tool in READONLY_TOOLS:
        return True
    sub = str((args or {}).get("action") or "").lower()
    if tool == "memory":
        return sub in ("recap", "last", "session", "live", "current", "recall", "get", "search", "find", "notes", "stats", "status", "governing", "docs", "journal", "digest")
    if tool == "git":
        return not (args or {}).get("allowDangerous")
    if tool == "transaction":
        return sub in ("audit", "list")
    if tool == "capabilities":
        return sub in ("discover", "assistants", "status", "read", "route", "forge_protocol")
    if tool == "phone_link":
        return sub in ("status", "pairing")
    if tool == "phone_debug":
        return sub in ("devices", "state", "diagnose", "props", "battery")
    if tool == "browser":
        return sub in ("status", "text", "screenshot")
    if tool == "computer":
        return sub in ("ps", "status", "disk", "services")
    return False


def _parse_inner_args(params):
    tool = str(params.get("tool") or "").strip()
    args = params.get("args") or params.get("arguments") or {}
    if isinstance(args, str):
        try:
            args = json.loads(args or "{}")
        except Exception:
            args = {}
    if not isinstance(args, dict):
        args = {}
    return tool, args


def voice_gate(tool_name, params):
    """Return (params_to_run, error). Mutating calls need a fresh spoken yes."""
    params = dict(params or {})
    if tool_name == "run_local_command":
        if _fresh_yes():
            _consume_yes()
            return params, None
        return None, "Ask Harlem first: 'Should I run this?' Only call again after he clearly says yes."
    if tool_name == "run_sister_tool":
        inner, args = _parse_inner_args(params)
        if not inner:
            return None, "run_sister_tool needs an inner tool name."
        if inner == "vault":
            return None, "The secret vault is never accessible from live voice."
        if _is_readonly_inner(inner, args):
            return params, None
        if _fresh_yes():
            _consume_yes()
            args = dict(args)
            args["approved"] = True
            params["args"] = args
            return params, None
        return None, (f"Ask Harlem first: 'Should I run {inner}?' — it changes things on this Mac. "
                     "Only call run_sister_tool again after he clearly says yes.")
    return params, None


async def _handle_client_tool_call(ws, ev):
    tc = ev.get("client_tool_call") or {}
    if not isinstance(tc, dict):
        tc = {}
    tool_name = tc.get("tool_name") or "unknown"
    params = tc.get("parameters") or {}
    tool_call_id = tc.get("tool_call_id")
    print(f"🔧 tool call: {tool_name} params={str(params)[:200]}", flush=True)
    gated_params, gate_error = voice_gate(tool_name, params)
    if not CLIENT_TOOLS_OK or run_client_tool is None:
        result, is_error = "client tools unavailable on this Mac", True
    elif gate_error:
        result, is_error = gate_error, True
        print(f"🔧 gate: {result}", flush=True)
    else:
        try:
            result = await asyncio.to_thread(run_client_tool, tool_name, gated_params)
            is_error = False
        except Exception as e:
            result, is_error = str(e), True
    print(f"🔧 tool result: {str(result)[:300]}", flush=True)
    await ws.send(json.dumps({"type": "client_tool_result",
                              "tool_call_id": tool_call_id,
                              "result": result or f"Client tool: {tool_name} called successfully.",
                              "is_error": is_error}))

_spk_buf = bytearray()

def spk_cb(outdata, frames, time_info, status):
    while True:
        try:
            _spk_buf.extend(to_spk.get_nowait())
        except queue.Empty:
            break
    n = min(len(_spk_buf) // 2, frames)
    if n > 0:
        outdata[:n, 0] = np.frombuffer(bytes(_spk_buf[:n * 2]), dtype=np.int16)
        del _spk_buf[:n * 2]
    if n < frames:
        outdata[n:, 0] = 0

async def send_loop(ws):
    while not stop.is_set():
        try:
            pcm = await asyncio.to_thread(to_ws.get, True, 0.2)
        except queue.Empty:
            continue
        try:
            await ws.send(json.dumps({"user_audio_chunk": base64.b64encode(pcm).decode()}))
        except Exception:
            break

def _evt(ev, event_key, field):
    d = ev.get(event_key)
    if isinstance(d, dict):
        return d.get(field) or ""
    return ev.get(event_key) if isinstance(ev.get(event_key), str) else ""

async def recv_loop(ws):
    async for msg in ws:
        try:
            ev = json.loads(msg)
        except Exception:
            continue
        t = ev.get("type", "")
        if t == "audio":
            try:
                ae = ev.get("audio_event") or {}
                b64 = ae.get("audio_base_64") if isinstance(ae, dict) else None
                if not b64 and isinstance(ev.get("audio"), dict):
                    b64 = ev["audio"].get("audio_base_64")
                if not b64 and isinstance(ev.get("audio"), str):
                    b64 = ev["audio"]
                pcm = base64.b64decode(b64)
                to_spk.put_nowait(pcm)
            except Exception as e:
                print(f"[audio decode] {e} keys={list(ev.keys())} audio_event_type={type(ev.get('audio_event'))}", flush=True)
        elif t == "user_interrupted":
            print("✋ interrupted — flushing Nova's audio", flush=True)
            while not to_spk.empty():
                try: to_spk.get_nowait()
                except queue.Empty: break
        elif t == "agent_response":
            print(f"🤖 {_evt(ev, 'agent_response_event', 'response')}", flush=True)
        elif t == "user_transcript":
            global _last_yes_at
            txt = _evt(ev, "user_transcript_event", "transcript")
            print(f"👤 {txt}", flush=True)
            if _YES_RE.search(str(txt or "")):
                _last_yes_at = time.time()
                print("✅ spoken yes heard — next mutating tool call is unlocked", flush=True)
        elif t == "client_tool_call":
            try:
                await _handle_client_tool_call(ws, ev)
            except Exception as e:
                print(f"[tool handle] {e}", flush=True)
        elif t == "ping":
            await ws.send(json.dumps({"type": "pong", "event_id": (ev.get("ping_event") or {}).get("event_id")}))
        elif t in ("conversation_initiation_metadata", "interruption_metadata"):
            pass
        else:
            print(f"[{t}]", flush=True)

def startup_dynamic_variables():
    dyn = {
        "skills_policy": "Skills are load-on-demand only: use search_skills, then read_skill. Never dump all skills.",
        "tools_policy": "You can use everything on this Mac through run_sister_tool (files, git, github, browser, computer, phone, memory, projects, capabilities, transactions, voice). Read-only inner tools run immediately; anything that changes things needs Harlem's clear spoken yes first — ask 'Should I run this?' and only retry after he says yes. The secret vault is never available by voice.",
    }
    if CLIENT_TOOLS_OK and run_client_tool is not None:
        try:
            brief = run_client_tool("memory_brief", {}) or ""
            if brief and "no memory" not in brief:
                dyn["memory_brief"] = brief[:2500]
        except Exception as e:
            print(f"[memory brief] {e}", flush=True)
    return dyn


async def main():
    url = signed_url()
    dyn = startup_dynamic_variables()
    print("🔴 LIVE (Gemini-Live style) — full-duplex, talk over me and I stop. Ctrl-C to end.", flush=True)
    print(f"🧠 memory brief sent ({len(dyn.get('memory_brief', ''))} chars); skills on-demand only", flush=True)
    async with websockets.connect(url, max_size=10_000_000, subprotocols=["convai"]) as ws:
        await ws.send(json.dumps({"type": "conversation_initiation_client_data", "source_info": {"source": "js_sdk", "version": "1.42.0"}, "dynamic_variables": dyn}))
        with sd.InputStream(samplerate=SR, channels=1, dtype="int16", blocksize=BLOCK,
                            callback=mic_cb) as _in, \
             sd.OutputStream(samplerate=OUT_SR, channels=1, dtype="int16", blocksize=BLOCK,
                             callback=spk_cb) as _out:
            await asyncio.gather(send_loop(ws), recv_loop(ws))

if __name__ == "__main__":
    try:
        asyncio.run(main())
    except KeyboardInterrupt:
        stop.set(); print("\n✅ Live ended.", flush=True)
