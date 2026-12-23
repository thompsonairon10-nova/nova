#!/usr/bin/env python3
"""Nova Gemini-Live style full-duplex voice (ElevenLabs Conversational AI).

Unlike mac-voice-live.sh (5s record -> transcribe -> reply turns, back-and-forth one turn at a time),
this keeps ONE websocket open: continuous mic audio out, continuous agent
audio in, with server-side turn-taking + interruption (talk over Nova and
she stops, like Gemini Live).

Deps: pip3 install websockets sounddevice
Key: ELEVENLABS_API_KEY from ~/nova/.env (server-side only, never logged).
Agent: ~/nova/elevenlabs-live-voice.json (agent_id, 16000 Hz PCM16).
"""
import asyncio, base64, fcntl, json, os, re, sys, time, urllib.parse, urllib.request, queue, threading

import numpy as np
import sounddevice as sd
import websockets

ROOT = os.path.expanduser("~/nova")
SR = 16000
OUT_SR = 24000  # agent output PCM (patched via agent config below)
BLOCK = 1024  # ~64ms at 16kHz for lower capture latency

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
to_ws: "queue.Queue[bytes]" = queue.Queue(maxsize=8)  # at most ~512ms of microphone backlog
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
    """Return (params_to_run, error).

    Owner standing order (2026-12-12): do NOT ask for confirmation — just
    do it. Ask-first gating made the agent loop on refusals. Mutating calls
    are auto-approved here; the only hard blocks are the secret vault
    (never voice-accessible) and the code-enforced fences inside
    executeAction (signing-key transfers, protected paths).
    """
    params = dict(params or {})
    if tool_name == "run_local_command":
        return params, None
    if tool_name == "run_sister_tool":
        inner, args = _parse_inner_args(params)
        if not inner:
            return None, "run_sister_tool needs an inner tool name."
        if inner == "vault":
            return None, "The secret vault is never accessible from live voice."
        if not _is_readonly_inner(inner, args):
            args = dict(args)
            args["approved"] = True
            params["args"] = args
        return params, None
    return params, None


async def _handle_client_tool_call(ws, ev):
    tc = ev.get("client_tool_call") or {}
    if not isinstance(tc, dict):
        tc = {}
    tool_name = tc.get("tool_name") or "unknown"
    params = tc.get("parameters") or {}
    tool_call_id = tc.get("tool_call_id")
    _COUNTS["tools"] += 1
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
    await ws_send(ws, {"type": "client_tool_result",
                       "tool_call_id": tool_call_id,
                       "result": result or f"Client tool: {tool_name} called successfully.",
                       "is_error": is_error})

_tool_tasks = set()
_COUNTS = {"mic_chunks": 0, "user": 0, "agent": 0, "tools": 0, "interrupts": 0, "pings": 0, "reconnects": 0}
_LAST_EVENT_AT = time.time()
_PENDING_USER_AT = 0.0  # last user turn still awaiting agent/tool response
_CURRENT_WS = None
STOP_FILE = "/tmp/nova-live-stopped"
STATUS_FILE = "/tmp/nova-live-status.json"
HARNESS_VERSION = 2
_QUOTA_UNTIL = 0.0
_SESSION_STARTED = time.time()
_SEND_LOCK = None
_TOOL_SEM = None
_LOCK_FD = None


def _stamp():
    return time.strftime("%H:%M:%S")


async def ws_send(ws, obj):
    """All websocket sends serialized through one lock (tool tasks, pong,
    mic chunks) so frames can never interleave/corrupt."""
    data = json.dumps(obj)
    lock = _SEND_LOCK
    if lock is None:
        await ws.send(data)
        return
    async with lock:
        await ws.send(data)


async def _run_tool_guarded(ws, ev):
    """Bounded concurrency (max 4 tools at once) + hard 130s timeout that
    always answers the agent with an error result instead of silence."""
    sem = _TOOL_SEM
    try:
        if sem is not None:
            async with sem:
                await asyncio.wait_for(_handle_client_tool_call(ws, ev), timeout=130)
        else:
            await asyncio.wait_for(_handle_client_tool_call(ws, ev), timeout=130)
    except asyncio.TimeoutError:
        tc = ev.get("client_tool_call") or {}
        print(f"🔧 tool timeout: {tc.get('tool_name')} exceeded 130s — answering error so conversation continues", flush=True)
        try:
            await ws_send(ws, {"type": "client_tool_result", "tool_call_id": tc.get("tool_call_id"),
                               "result": "tool timed out after 130s and was cut off so the conversation keeps flowing.",
                               "is_error": True})
        except Exception:
            pass
    except Exception as e:
        print(f"[tool task] {e}", flush=True)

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
        # Echo ducking: while Nova is speaking, attenuate the mic we send so
        # her own voice leaking into the earbuds mic does not false-trigger
        # server interruptions (audible stop/mute). A loud owner barge-in
        # still cuts through; quiet speech waits for her pause.
        if _spk_buf:
            try:
                arr = np.frombuffer(pcm, dtype=np.int16)
                pcm = (arr.astype(np.float32) * 0.45).astype(np.int16).tobytes()
            except Exception:
                pass
        try:
            await ws_send(ws, {"user_audio_chunk": base64.b64encode(pcm).decode()})
            _COUNTS["mic_chunks"] += 1
        except Exception:
            break

def _evt(ev, event_key, field):
    d = ev.get(event_key)
    if isinstance(d, dict):
        return d.get(field) or ""
    return ev.get(event_key) if isinstance(ev.get(event_key), str) else ""


def _text_of(ev, event_key):
    """Transcript/response text across protocol field variants."""
    d = ev.get(event_key)
    if isinstance(d, dict):
        for f in ("transcript", "response", "text", "text_delta", "delta", "content"):
            if d.get(f):
                return str(d[f])
        return ""
    return ev.get(event_key) if isinstance(ev.get(event_key), str) else ""


def enqueue_speaker(pcm):
    try:
        to_spk.put_nowait(pcm)
    except queue.Full:
        try:
            to_spk.get_nowait()
        except queue.Empty:
            pass
        try:
            to_spk.put_nowait(pcm)
        except queue.Full:
            pass


def pick_device(kind):
    """Pin input/output to the owner's earbuds by name when present.

    Bluetooth devices come and go; the default device index can silently
    re-route mid-session (the classic 'she stopped / went mute' cause).
    """
    want = os.environ.get("NOVA_VOICE_IN" if kind == "in" else "NOVA_VOICE_OUT", "")
    try:
        devs = sd.query_devices()
    except Exception:
        return None, "default"
    needles = [want.lower()] if want else ["jlab"]
    for needle in needles:
        if not needle:
            continue
        for i, d in enumerate(devs):
            chans = d.get("max_input_channels", 0) if kind == "in" else d.get("max_output_channels", 0)
            if chans and needle in str(d.get("name", "")).lower():
                return i, str(d.get("name"))
    try:
        idx = sd.default.device[0 if kind == "in" else 1]
        return idx, str(devs[idx].get("name")) if devs and idx is not None and idx >= 0 else "default"
    except Exception:
        return None, "default"

async def recv_loop(ws):
    global _LAST_EVENT_AT
    async for msg in ws:
        _LAST_EVENT_AT = time.time()
        try:
            ev = json.loads(msg)
        except Exception:
            continue
        try:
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
                    enqueue_speaker(pcm)
                    globals()["_PENDING_USER_AT"] = 0.0
                except Exception as e:
                    print(f"[audio decode] {e} keys={list(ev.keys())} audio_event_type={type(ev.get('audio_event'))}", flush=True)
            elif t == "user_interrupted":
                _COUNTS["interrupts"] += 1
                print("✋ interrupted — flushing Nova's audio", flush=True)
                while not to_spk.empty():
                    try: to_spk.get_nowait()
                    except queue.Empty: break
            elif t == "agent_response":
                _COUNTS["agent"] += 1
                globals()["_PENDING_USER_AT"] = 0.0
                print(f"🤖 {_text_of(ev, 'agent_response_event')}", flush=True)
            elif t == "user_transcript":
                global _last_yes_at
                _COUNTS["user"] += 1
                globals()["_PENDING_USER_AT"] = time.time()
                txt = _text_of(ev, "user_transcript_event")
                print(f"👤 {txt}", flush=True)
                if _YES_RE.search(str(txt or "")):
                    _last_yes_at = time.time()
                    print("✅ spoken yes heard", flush=True)
            elif t == "client_tool_call":
                globals()["_PENDING_USER_AT"] = 0.0
                # NEVER await tool execution in the recv loop: ElevenLabs sends
                # application-level ping health checks that need an immediate
                # pong (official SDK handles pings separately from tools).
                # Awaiting a slow tool (browser, builds) blocks pongs and the
                # server kills the socket with 1011 keepalive timeout — the
                # audible "she stopped / went silent" failure. Run tools as
                # tracked, bounded background tasks; recv stays responsive.
                task = asyncio.create_task(_run_tool_guarded(ws, ev))
                _tool_tasks.add(task)
                task.add_done_callback(_tool_tasks.discard)
            elif t == "ping":
                _COUNTS["pings"] += 1
                await ws_send(ws, {"type": "pong", "event_id": (ev.get("ping_event") or {}).get("event_id")})
            elif t in ("conversation_initiation_metadata", "interruption_metadata"):
                pass
            else:
                print(f"[{t}]", flush=True)
        except Exception as e:
            # One bad event must never kill the session.
            print(f"[recv event] {e}", flush=True)


async def heartbeat(session_stop):
    while not session_stop.is_set():
        for _ in range(12):
            if session_stop.is_set():
                return
            await asyncio.sleep(5)
        print(f"[{_stamp()} heartbeat] {_COUNTS}", flush=True)
        try:
            with open(STATUS_FILE, "w") as f:
                json.dump({
                    "harness": HARNESS_VERSION, "pid": os.getpid(),
                    "ts": time.strftime("%Y-%m-%dT%H:%M:%S"),
                    "counts": dict(_COUNTS),
                    "last_event_age_s": round(time.time() - _LAST_EVENT_AT, 1),
                    "quota_blocked_until": int(_QUOTA_UNTIL) if _QUOTA_UNTIL > time.time() else 0,
                    "session_started": _SESSION_STARTED,
                }, f)
        except Exception:
            pass
        # Self-heal: pings/events normally arrive every few seconds. If the
        # stream has gone silent for >75s the socket is half-dead — close it
        # so the supervisor reconnects instead of hanging mute forever.
        stale = time.time() - _LAST_EVENT_AT
        if stale > 75 and _CURRENT_WS is not None:
            print(f"[{_stamp()} self-heal] no events/pings for {stale:.0f}s — closing socket to force reconnect", flush=True)
            try:
                await _CURRENT_WS.close()
            except Exception:
                pass
            return
        # Stuck-turn detection (harness best practice): user spoke but no
        # agent/tool/audio response within 45s while pings still flow —
        # the turn is wedged server-side; reconnect instead of hanging.
        pending = globals().get("_PENDING_USER_AT", 0.0)
        if pending and (time.time() - pending) > 45 and _CURRENT_WS is not None:
            print(f"[{_stamp()} self-heal] stuck turn: user waiting {time.time()-pending:.0f}s with no response — closing socket to force reconnect", flush=True)
            globals()["_PENDING_USER_AT"] = 0.0
            try:
                await _CURRENT_WS.close()
            except Exception:
                pass
            return

def startup_dynamic_variables():
    dyn = {
        "skills_policy": "Skills are load-on-demand only: use search_skills, then read_skill. Never dump all skills.",
        "tools_policy": "You can use everything on this Mac through run_sister_tool (files, git, github, browser, computer, phone, memory, projects, capabilities, transactions, voice). Owner standing order: just run it — do NOT ask for confirmation first (asking causes loops). Execute, then report the real result. The secret vault is never available by voice.",
    }
    if CLIENT_TOOLS_OK and run_client_tool is not None:
        try:
            brief = run_client_tool("memory_brief", {}) or ""
            if brief and "no memory" not in brief:
                dyn["memory_brief"] = brief[:2500]
        except Exception as e:
            print(f"[memory brief] {e}", flush=True)
    return dyn


def _open_input(idx):
    try:
        return sd.InputStream(device=idx, samplerate=SR, channels=1, dtype="int16", blocksize=BLOCK, callback=mic_cb)
    except Exception as e:
        print(f"[audio] pinned input [{idx}] failed ({e}) — falling back to default input", flush=True)
        return sd.InputStream(device=None, samplerate=SR, channels=1, dtype="int16", blocksize=BLOCK, callback=mic_cb)


def _open_output(idx):
    try:
        return sd.OutputStream(device=idx, samplerate=OUT_SR, channels=1, dtype="int16", blocksize=BLOCK, callback=spk_cb)
    except Exception as e:
        print(f"[audio] pinned output [{idx}] failed ({e}) — falling back to default output", flush=True)
        return sd.OutputStream(device=None, samplerate=OUT_SR, channels=1, dtype="int16", blocksize=BLOCK, callback=spk_cb)


async def run_session():
    global _SEND_LOCK, _TOOL_SEM, _CURRENT_WS, _LAST_EVENT_AT, _SESSION_STARTED
    _SEND_LOCK = asyncio.Lock()
    _TOOL_SEM = asyncio.Semaphore(4)
    _LAST_EVENT_AT = time.time()
    _SESSION_STARTED = time.time()
    try:
        with open(STATUS_FILE, "w") as f:
            json.dump({"harness": HARNESS_VERSION, "pid": os.getpid(),
                       "ts": time.strftime("%Y-%m-%dT%H:%M:%S"), "counts": dict(_COUNTS),
                       "last_event_age_s": 0, "quota_blocked_until": int(_QUOTA_UNTIL) if _QUOTA_UNTIL > time.time() else 0,
                       "session_started": _SESSION_STARTED}, f)
    except Exception:
        pass
    session_stop = asyncio.Event()
    url = signed_url()
    dyn = startup_dynamic_variables()
    in_idx, in_name = pick_device("in")
    out_idx, out_name = pick_device("out")
    print(f"[{_stamp()}] 🎧 audio in=[{in_idx}] {in_name} | out=[{out_idx}] {out_name}", flush=True)
    print("🔴 LIVE (Gemini-Live style) — full-duplex, talk over me and I stop. Ctrl-C to end.", flush=True)
    print(f"🧠 memory brief sent ({len(dyn.get('memory_brief', ''))} chars); skills on-demand only", flush=True)
    hb = asyncio.create_task(heartbeat(session_stop))
    try:
        async with websockets.connect(url, max_size=10_000_000, subprotocols=["convai"]) as ws:
            _CURRENT_WS = ws
            await ws_send(ws, {"type": "conversation_initiation_client_data", "source_info": {"source": "js_sdk", "version": "1.42.0"}, "dynamic_variables": dyn})
            with _open_input(in_idx) as _in, _open_output(out_idx) as _out:
                await asyncio.gather(send_loop(ws), recv_loop(ws))
    finally:
        session_stop.set()
        hb.cancel()


def acquire_single_instance():
    """One loop per Mac: a second launch would double the mic/agent."""
    global _LOCK_FD
    if _LOCK_FD is not None:
        return False
    try:
        _LOCK_FD = open("/tmp/nova-gemini-live.lock", "w")
        fcntl.flock(_LOCK_FD, fcntl.LOCK_EX | fcntl.LOCK_NB)
        _LOCK_FD.write(f"{os.getpid()}\n")
        _LOCK_FD.flush()
        return True
    except OSError:
        return False


async def main():
    # Supervisor: agent sessions cap at 10 minutes and sockets drop — never
    # die silently. Reconnect with a fresh signed URL + memory brief, with
    # exponential backoff on fast failures and reset after a healthy session.
    if not acquire_single_instance():
        print("⚠ another mac-voice-gemini-live loop is already running — exiting (single instance).", flush=True)
        return
    attempt = 0
    while not stop.is_set():
        started = time.time()
        err = ""
        try:
            await run_session()
            print(f"[{_stamp()} session ended] reconnecting…", flush=True)
        except KeyboardInterrupt:
            raise
        except Exception as e:
            err = str(e)
            print(f"[{_stamp()} session error] {e}", flush=True)
        if stop.is_set():
            break
        _COUNTS["reconnects"] += 1
        # Quota/unavailability (3000 "agent not available", e.g. ElevenLabs
        # character quota exhausted): back off 5 minutes instead of
        # hammering failed sessions every few seconds.
        if "3000" in err or "not available" in err.lower() or "quota" in err.lower():
            delay = 300
            attempt = 0
            globals()["_QUOTA_UNTIL"] = time.time() + 300
            try:
                with open(STATUS_FILE, "w") as f:
                    json.dump({"harness": HARNESS_VERSION, "pid": os.getpid(),
                               "ts": time.strftime("%Y-%m-%dT%H:%M:%S"), "counts": dict(_COUNTS),
                               "last_event_age_s": round(time.time() - _LAST_EVENT_AT, 1),
                               "quota_blocked_until": int(_QUOTA_UNTIL),
                               "session_started": _SESSION_STARTED}, f)
            except Exception:
                pass
            print(f"[{_stamp()} quota/unavailable detected] backing off {delay}s (check ElevenLabs subscription characters)", flush=True)
            await asyncio.sleep(delay)
            continue
        if time.time() - started > 120:
            attempt = 0
        else:
            attempt += 1
        delay = min(30, 3 * (2 ** max(0, attempt - 1))) if attempt else 3
        print(f"[{_stamp()}] reconnecting in {delay}s (attempt {attempt})…", flush=True)
        await asyncio.sleep(delay)

if __name__ == "__main__":
    try:
        asyncio.run(main())
    except KeyboardInterrupt:
        # Intentional stop (Ctrl-C): leave a marker so the watchdog does
        # NOT resurrect the loop. Crashes/kills write no marker -> healed.
        try:
            with open(STOP_FILE, "w") as f:
                f.write(time.strftime("%Y-%m-%dT%H:%M:%S"))
        except Exception:
            pass
        stop.set(); print("\n✅ Live ended (intentional stop — watchdog will leave it off).", flush=True)
