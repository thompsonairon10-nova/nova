# Gemini Live Bridge — give Gemini Live Nova's tools, skills & memory

## Truth check (verified 2026-12-12)
- `~/nova/mac-voice-gemini-live.py` is **ElevenLabs Conversational AI**, not Gemini.
  It opens `api.elevenlabs.io/v1/convai/conversation/get-signed-url` with your
  ElevenLabs agent. The filename is aspirational ("Gemini-Live style").
- Only key on this Mac: `ELEVENLABS_API_KEY` in `~/nova/.env`.
  **No `GEMINI_API_KEY` / `GOOGLE_API_KEY` found.**
- `google-genai` SDK is **not installed** (`ModuleNotFoundError: No module named 'google'`).
- You have: 242 skills in `~/skills` (~61k lines, 3.1 MB), 95 memory facts in
  `~/.nova-cli/memory/facts.json` (376 KB), 70+ local tools (run_command,
  read_file, write_file, browser, computer, github, memory, phone_link, ...).

Gemini Live (the Gemini app / gemini.google.com) **cannot** be pointed at your
local tools. Only the **Gemini Multimodal Live API** (Google AI Studio key,
WebSocket `gemini-2.0-flash-exp` / `gemini-2.5-flash-native-audio`) accepts:
1. A system instruction (your soul + memory)
2. Function/tool declarations (your tools) — **your local code runs them**
   and sends back `FunctionResponse`s
3. Skills are **not** injectable wholesale — 3.1 MB blows the context.
   Expose them via a `search_skills` tool and load-on-demand.

## Architecture
```
Mic (16kHz PCM16) ──► Gemini Live API (WebSocket, native audio)
Speaker (24kHz PCM16) ◄── Gemini Live API
                            │  function_call
                            ▼
              gemini_live_bridge.py  (THIS Mac, holds the key)
                            │  run locally, return FunctionResponse
   ┌─────────────┬────────┴─────────┬──────────────┐
   ▼             ▼                  ▼              ▼
 systemInstruction  memory_search  search_skills  run_command/read_file/
 (soul+facts)       (facts.json)   (~/skills/)    github/browser/...
```

## Setup (3 steps, needs your key)
```bash
# 1. Get a free key: https://aistudio.google.com/app/apikey
# 2. Install (need python >=3.10 for google-genai; system is 3.9)
brew install python@3.12
python3.12 -m pip install -U google-genai sounddevice numpy
# 3. Save the key (never commit, never paste in chat)
printf 'GEMINI_API_KEY=your-key-here\n' >> ~/nova/.env
chmod 600 ~/nova/.env
# 4. Run
python3.12 ~/nova/gemini-live-bridge/gemini_live_bridge.py
```

## What to give it, in what order
1. **Soul + laws** → `systemInstruction` (always, ~4-8k tokens). Source:
   `~/.nova-cli/skills/soul/SKILL.md` + standing laws. This is her personality.
2. **Memory** → `memory_search` tool (query → top facts from `facts.json`)
   + a compact "core facts" block in the system instruction. NOT all 95 facts
   pasted — she retrieves on demand, and new facts auto-appear.
3. **Skills** → `search_skills` tool (query → skill name + summary) +
   `read_skill` tool (loads the full .md only when needed). Never dump 242 files.
4. **Tools** → function declarations only for what you want her to actually do
   hands-free (start with: memory_search, search_skills, read_skill, run_command,
   read_file, write_file, web_search). Each is executed by this bridge and
   gated: destructive tools (`run_command`, writes) should require your verbal
   "yes" — the bridge prints the command and only runs it after you confirm,
   matching your standing law "no action without tell".

## Cost/limits debunked
- Gemini app "Gems"/extensions CANNOT run local tools or read your memory.
- ElevenLabs agent CANNOT call your tools either — it only talks.
- Only the Live API bridge (this folder) works, and the key never leaves this Mac.
