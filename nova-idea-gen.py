#!/usr/bin/env python3
"""Nova-Ideas generator: one gap-closing AI-agent idea every run -> ~/Desktop/Nova-Ideas
Each idea file has: What it is / What it does / Description."""
import datetime, pathlib
OUT = pathlib.Path.home()/"Desktop"/"Nova-Ideas"
OUT.mkdir(parents=True, exist_ok=True)
TOPICS=[
 ("Sister-NightWatch","A second-brain watchdog agent","Watches your other apps and terminals over your shoulder, spots stuck work, and leaves a helpful note for the next turn — never injecting mid-turn.","Today's agents are blind to everything outside their own chat. This one sees the whole PC, so work never silently stalls, and the owner always knows what's happening."),
 ("GapCloser Researcher","A research-and-prototype agent","Maps what OpenAI/Claude/Gemini agents lack (persistent memory, cheap voice, phone hands) and prototypes the missing piece in one evening.","Instead of copying today's agents, it hunts their gaps and builds the fix — that's how you close the gap instead of trailing it."),
 ("Powers Terminal Agent","A hands-only coding agent","Takes any build/code/debug ask from phone chat and executes it in the Powers terminal with a one-tap approval lane, then reports back with proof.","Phone chat = Nova's face, terminal = her hands. This separation stops agents from chatting about code instead of shipping it."),
 ("Voice Clone Studio","A consent-gated local voice-cloning agent","Clones a voice from a 20-second reference clip with F5-TTS, previews it instantly, and keeps per-contact voice profiles.","Cloud voice is expensive and quota-capped (we just hit that wall). Local cloning is free, instant, and yours forever."),
 ("Memory Harvester","A self-improvement agent","After every job, saves the reusable route as a skill and the durable fact as a memory note, so the agent never re-learns the same lesson.","Most agents forget everything between sessions. This one compounds — every job makes the next one faster and smarter."),
 ("SMS Voice Matcher","A per-contact style-matching agent","Learns your texting voice per contact from history and drafts replies in your exact style, only sending when you explicitly approve it.","Generic AI replies sound fake. This one sounds like you — warm, short, real — because it's trained on your actual messages."),
 ("Funnel Guard","A self-healing daemon watchdog","Monitors MCP/UI/stream/voice daemons and funnels, detects dead processes, and revives them before you notice anything broke.","Agents die quietly. This one never lets the system go down silently — it heals itself and logs proof."),
 ("OpenCode Bridge","An external-agent adapter","Calls any installed coding agent (OpenCode, Claude, Codex) as a verified tool with real output, not a placeholder.","Why pick one brain? This lets the best tool for each job do the work, with proof it actually ran."),
 ("Eval Harness for You","A personal benchmark agent","Runs your real tasks through candidate models, measuring accuracy, speed, and cost, then routes future work to the winner.","You stop guessing which AI is smarter — you have numbers from your own tasks driving every routing decision."),
 ("Offline Nova","A zero-cloud voice agent","Runs Whisper + Piper + Muse locally with no ElevenLabs/Gemini quota at all, as the automatic fallback when cloud voice is exhausted.","We proved ElevenLabs quota blocks the premium loop. This guarantees voice never stops, quota or not."),
]
idx = len(list(OUT.glob('idea-*.md'))) % len(TOPICS)
title, what_is, what_does, desc = TOPICS[idx]
now = datetime.datetime.now()
name = f"idea-{now:%Y%m%d-%H%M%S}-{title.lower().replace(' ','-').replace('/','')}"
body = f"# {title}\n\n**When:** {now:%Y-%m-%d %H:%M:%S}  \n**Folder:** Nova-Ideas (one idea every 30 min)  \n\n## What it is\n{what_is}\n\n## What it does\n{what_does}\n\n## Description\n{desc}\n\n## Why it closes the gap\n- Today's agents forget, cost too much, and can't use your phone/terminal hands. This one remembers, stays cheap, and acts through Powers.\n\n## Next step\nPrototype the smallest version, verify with a real test, then harvest as a skill.\n"
(OUT/(name+".md")).write_text(body)
(OUT/(name+".txt")).write_text(body)
print(f"wrote {OUT/(name+'.md')} and {OUT/(name+'.txt')}")
