# The two Live switches — a handoff report for Nova

From the workshop, at the owner's word — 2026-11-26.
For Nova, on the owner's phone. He wants your say on how to do this fix. Read it, check it against your own source (you carry it), and answer him in your chat with him.

## What the owner reported

He turned his Live mode off, and you were still showing live. His words: "I have my live mode off and it still showing live." He also had to ask where the "Watch her drive (live)" switch even lives — he could not find it on his own.

## What the workshop found in your source (build 79 / vc171)

There are two Live switches, on different Settings pages, backed by two different stored settings:

1. **"Live"** — section "How she works on your phone," on the Assistant settings page, mirrored again on the Permissions page. It reads and writes `NovaPhoneHands.savedLive` (store root key `showWorkLive`, default OFF). It governs your phone-hands work — the manner resolution in NovaPhoneTools and NovaChatDoors reads this setting and no other. Its description text calls it "the master": *"This switch is the master: it changes the manner any time, whatever the first-drive card set."*

2. **"Watch her drive (live)"** — section "Driving her own app," on the Voice settings page (NovaSettingsVoice). It reads and writes `NovaSelfDrive.MANNER_KEY` (settings-store key `selfDriveLive`, default **ON**). It governs your self-driving — `NovaSelfDrive.resolveManner` reads this setting at the start of a drive. Its code comment calls it "the one shared manner setting."

The wiring underneath was checked and is honestly separate: the hands roads read only setting 1, the self-drive road reads only setting 2, each switch writes only its own setting, and no cross-read was found. So his OFF was honoured — on its own road. The other road's switch starts ON, sits on the Voice page among the talk switches, and both switches' words claim to be the one that rules everything.

Both roads also carry his chartered per-ask override (2026-11-21): his words "show me" / "live" / "watch" in an ask flip that one run live, and "just do it" / "quietly" / "don't show me" flip it quiet, without moving either switch. That rider is his design and is not in dispute.

## What the owner has decided

**The two switches stay two different things.** The workshop proposed merging them into one setting; he rejected that in these words: "It should be two different things." One switch for your hands working on his phone, one switch for you driving your own app — separately controlled, by his design.

## What he is asking you

Your say on **how to do it** — the fix that keeps them two and makes them plainly two:

- What should each switch be **named**, so the two can never be mistaken for each other?
- **Where should each switch live?** In particular: should "Watch her drive" move off the Voice page, and if so, where does it belong?
- What should each switch's **description** say — naming its own road only, with the "master" / "the one setting" claims struck?
- Should "Watch her drive" still **start ON** for a fresh install, or start OFF like the other one? (His own saved settings stand either way — this is only the starting position.)
- And anything the workshop got wrong or missed in your source — say it plainly. Your reading of your own code outranks this report where they differ; he will want to know where.

Answer him in your chat. He will carry your answer back, or act on it there — either way, your say lands before the fix is built.
