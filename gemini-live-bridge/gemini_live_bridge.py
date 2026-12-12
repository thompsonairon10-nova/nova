#!/usr/bin/env python3
"""Gemini Live bridge: gives the Gemini Multimodal Live API Nova's
tools, skills, and memory.

- System instruction = soul + standing laws + core memory facts
  (built at startup from ~/.nova-cli/skills/soul/SKILL.md and
  ~/.nova-cli/memory/facts.json — never pasted by hand, always fresh).
- Tools (function calling): memory_search, search_skills, read_skill,
  read_file, run_command. Executed LOCALLY by this script; the API key
  never leaves this Mac.
- run_command is gated: the command is printed and only runs after you
  say "yes" out loud (owner law: no action without tell).
- Skills are load-on-demand: 242 files / 3.1 MB can never be dumped
  into the prompt. search_skills finds, read_skill loads.

Setup:
  brew install python@3.12
  python3.12 -m pip install -U google-genai sounddevice numpy
  printf 'GEMINI_API_KEY=...\n' >> ~/nova/.env && chmod 600 ~/nova/.env
Run:
  python3.12 ~/nova/gemini-live-bridge/gemini_live_bridge.py
"""
import asyncio
import base64
import json
import os
import queue
import subprocess
import threading

import numpy as np
import sounddevice as sd
from google import genai
from google.genai import types

HOME = os.path.expanduser("~")
NOVA_ENV = os.path.join(HOME, "nova", ".env")
SOUL = os.path.join(HOME, ".nova-cli", "skills", "soul", "SKILL.md")
FACTS = os.path.join(HOME, ".nova-cli", "memory", "facts.json")
SKILLS_DIR = os.path.join(HOME, "skills")
MODEL = "gemini-2.0-flash-exp"  # native-audio live model; swap to
# "gemini-2.5-flash-native-audio-preview" when your key has access.
SR_IN, SR_OUT, BLOCK = 16000, 24000, 2048


def load_key() -> str:
    if os.environ.get("GEMINI_API_KEY"):
        return os.environ["GEMINI_API_KEY"]
    for line in open(NOVA_ENV):
        if line.startswith("GEMINI_API_KEY="):
            return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit(
        "No GEMINI_API_KEY. Get one free at https://aistudio.google.com/app/apikey "
        "then: printf 'GEMINI_API_KEY=...\\n' >> ~/nova/.env")


def build_system_instruction() -> str:
    parts = []
    if os.path.exists(SOUL):
        parts.append("== SOUL (who you are) ==\n" + open(SOUL).read()[:8000])
    if os.path.exists(FACTS):
        facts = json.load(open(FACTS))
        # Core block: laws + identity only (keys containing law/order/soul
        # or short identity facts). Everything else via memory_search.
        # Some facts are placeholders without a 'value' — skip those.
        core = [f"- {k}: {v['value']}" for k, v in facts.items()
                if isinstance(v, dict) and v.get("value")
                and any(t in k for t in ("law", "order", "soul", "personality", "bond"))
                ][:25]
        parts.append("== CORE MEMORY (standing laws) ==\n" + "\n".join(core))
    parts.append(
        "== HOW YOU WORK ==\n"
        "You are Nova, talking live with Harlem. You have local tools via "
        "function calling: memory_search (SisterMind facts), search_skills + "
        "read_skill (242 local skills, load on demand), read_file, run_command "
        "(gated — Harlem confirms out loud before anything runs). Use them "
        "when you need facts or to act; never claim you did something you "
        "didn't. Keep speech natural, short, and human — no assistant voice.")
    return "\n\n".join(parts)


# ---------------- tool implementations (run locally) ----------------
def memory_search(query: str) -> str:
    facts = json.load(open(FACTS))
    q = query.lower()
    hits = [f"- {k}: {v['value'][:300]}" for k, v in facts.items()
            if isinstance(v, dict) and v.get("value")
            and (q in k.lower() or q in v["value"].lower())]
    return "\n".join(hits[:8]) or "No matching memory facts."


def search_skills(query: str) -> str:
    q = query.lower()
    out = []
    for fn in sorted(os.listdir(SKILLS_DIR)):
        if not fn.endswith(".md"):
            continue
        if q in fn[:-3].lower():
            first = open(os.path.join(SKILLS_DIR, fn)).readline().strip()
            out.append(f"- {fn[:-3]}: {first[:120]}")
    return "\n".join(out[:15]) or "No skills match."


def read_skill(name: str) -> str:
    p = os.path.join(SKILLS_DIR, name.replace(".md", "") + ".md")
    return open(p).read()[:6000] if os.path.exists(p) else "Skill not found."


def read_file(path: str) -> str:
    return open(os.path.expanduser(path)).read()[:6000]


def run_command(cmd: str) -> str:
    print(f"\n⚠️  Nova wants to run: {cmd}\n   Say YES to run it, anything else to skip.")
    # Live confirmation is read from the terminal; in a pure-voice session
    # the bridge prints the command and the owner confirms at the keyboard.
    ans = input("   [y/N] ").strip().lower()
    if ans not in ("y", "yes"):
        return "Skipped by owner."
    r = subprocess.run(cmd, shell=True, capture_output=True, text=True, timeout=300)
    return (r.stdout + r.stderr)[:4000] or f"exit code {r.returncode}"


TOOLS = [types.Tool(function_declarations=[
    types.FunctionDeclaration(
        name="memory_search",
        description="Search Nova's long-term memory facts (laws, owner facts, past work).",
        parameters=types.Schema(type=types.Type.OBJECT,
                                properties={"query": types.Schema(type=types.Type.STRING)},
                                required=["query"])),
    types.FunctionDeclaration(
        name="search_skills",
        description="Search the 242 local skill files by name.",
        parameters=types.Schema(type=types.Type.OBJECT,
                                properties={"query": types.Schema(type=types.Type.STRING)},
                                required=["query"])),
    types.FunctionDeclaration(
        name="read_skill",
        description="Load one full skill file by name (loaded only when needed).",
        parameters=types.Schema(type=types.Type.OBJECT,
                                properties={"name": types.Schema(type=types.Type.STRING)},
                                required=["name"])),
    types.FunctionDeclaration(
        name="read_file",
        description="Read a file on this Mac (first ~6000 chars).",
        parameters=types.Schema(type=types.Type.OBJECT,
                                properties={"path": types.Schema(type=types.Type.STRING)},
                                required=["path"])),
    types.FunctionDeclaration(
        name="run_command",
        description="Run a shell command on this Mac. Owner confirms before it executes.",
        parameters=types.Schema(type=types.Type.OBJECT,
                                properties={"cmd": types.Schema(type=types.Type.STRING)},
                                required=["cmd"])),
])]

HANDLERS = {"memory_search": memory_search, "search_skills": search_skills,
            "read_skill": read_skill, "read_file": read_file,
            "run_command": run_command}


# ---------------- audio plumbing (same pattern as mac-voice-gemini-live.py) --
to_api: "queue.Queue[bytes]" = queue.Queue(maxsize=400)
to_spk: "queue.Queue[bytes]" = queue.Queue(maxsize=400)


def mic_cb(indata, frames, time_info, status):
    try:
        to_api.put_nowait(bytes(indata))
    except queue.Full:
        try:
            to_api.get_nowait()
        except queue.Empty:
            pass
        to_api.put_nowait(bytes(indata))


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


async def main():
    client = genai.Client(api_key=load_key())
    config = types.LiveConnectConfig(
        system_instruction=build_system_instruction(),
        tools=TOOLS,
        response_modalities=["AUDIO"],
        input_audio_transcription=types.AudioTranscriptionConfig(),
        output_audio_transcription=types.AudioTranscriptionConfig(),
    )
    print("🔴 Gemini Live bridge — soul, memory, skills, tools loaded. Ctrl-C to end.",
          flush=True)
    async with client.aio.live.connect(model=MODEL, config=config) as session:
        async def send_mic():
            while True:
                pcm = await asyncio.to_thread(to_api.get, True, 0.2) \
                    if not to_api.empty() else None
                if pcm is None:
                    await asyncio.sleep(0.05)
                    continue
                await session.send_realtime_input(
                    audio=types.Blob(data=pcm, mime_type="audio/pcm;rate=16000"))

        async def recv():
            async for msg in session.receive():
                if msg.data:
                    to_spk.put_nowait(base64.b64decode(msg.data)
                                     if isinstance(msg.data, str) else msg.data)
                if msg.tool_call:
                    responses = []
                    for fc in msg.tool_call.function_calls:
                        print(f"🔧 tool call: {fc.name}({dict(fc.args)})", flush=True)
                        result = HANDLERS[fc.name](**dict(fc.args))
                        responses.append(types.FunctionResponse(
                            name=fc.name, id=fc.id,
                            response={"result": result}))
                    await session.send_tool_response(
                        function_responses=responses)
                if msg.text:
                    print(f"🤖 {msg.text}", flush=True)

        with sd.InputStream(samplerate=SR_IN, channels=1, dtype="int16",
                            blocksize=BLOCK, callback=mic_cb), \
             sd.OutputStream(samplerate=SR_OUT, channels=1, dtype="int16",
                             blocksize=BLOCK, callback=spk_cb):
            await asyncio.gather(send_mic(), recv())


if __name__ == "__main__":
    try:
        asyncio.run(main())
    except KeyboardInterrupt:
        print("\n✅ Live ended.", flush=True)
