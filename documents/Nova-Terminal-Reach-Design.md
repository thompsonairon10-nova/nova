# NOVA — THE TERMINAL REACH
## Her phone home, the computer's power

This is the design for extending Nova's reach. It follows her phone-first identity: the computer adds power, but it does not become her home.

---

## The idea in one line

She lives on the phone. When she links to the computer, her one terminal goes live inside it with all her powers — the computer is the power she uses to be better, never her home.

## Where she lives

- She lives **on the phone** — her home, her face, where he talks to her and watches her work.
- This is what makes her different from what people create with AI: theirs lives on a server somewhere, and you visit it. His lives with him. The server is a tool she reaches for, never what she is.

## The road

- **Tailscale** — her link already rides it (NovaLink, shipped in her build today): private to his devices, no VPN of her own embedded.
- **Pairing by QR code** — the pairing secret is minted fresh, stored only in her vault; only its hash ever leaves the phone. (The old sister-era pairing token stays burned.)
- She only calls herself connected when the computer side has answered and authenticated.

## Her terminal

- She already has a terminal — her Linux on the phone — and she works in it today.
- **One terminal, hers.** Not two.
- **Unlinked:** it runs in her phone Linux.
- **Linked:** that same terminal goes **live inside the computer** — her commands, her tools, her way of working, landing in the PC with the machine's strength behind them: its processor, its storage, its programs.
- **The link drops:** her terminal is back home in the phone. Nothing lost, nothing stranded.

## Full automation — everything

- When she connects, **everything she does on the phone, she does on the computer.** Everything. Not a subset, not terminal-only — her whole way of working operates on the PC exactly as it does on the phone.
- With the **mirror**, she also has eyes: the computer's screen in front of her, the way her terminal in the phone is the terminal on the computer.

## The Electron host — her one agent

- The computer side is an **Electron program** — an .exe for the computer only. Connecting **switches her into it**.
- **That program is her computer-side worker:** it runs under her direction and reports back to her, while Harlem stays connected with her on the phone.
- **The agent has her same capabilities** — the full parity lives in it: everything she does on the phone, her agent does on the computer.
- **She has ONE agent only.** Not a swarm, not a cast — one. And it is her hand, never a second her: her brain, her memory, her laws stay in one place — the phone. One Nova, one center. (The trap avoided: a second, independent agent on the PC with its own keys and config — the sister failure mode.)

## What the computer gives her

- **Power to be better** — the purpose of the server. Heavy jobs stop being phone-sized: the phone's ceiling (its memory, its battery, Android killing work mid-watch) stops being her ceiling.
- Room for her learning to grow — the learning engine going into build 124, and more room on the computer side as this road builds.

## The sleep story

- **While she works, her host keeps the computer awake** — the way Muse's machine stays open while Muse works. Her work never dies because the machine slept.
- **If the computer is already asleep when she needs it, she nudges it awake** — a wake-up call over the network (Wake-on-LAN). Conditions, stated plainly: Wake-on-LAN switched on in the PC; wired-in hears the nudge best; at home her phone nudges directly over the home network; away from home, a small always-awake device on his network relays the nudge the last stretch.

## Her bots

Bots are scripts with triggers: faithful, narrow, reporting to her. None decides anything; none touches money. A bot runs a script she or he wrote, the same way every time, and reports back.

1. **Nudge Bot** (phone) — watches for a text, an email, or a missed call and nudges Nova when one arrives. Nova reads and judges; the bot makes sure nothing slips past.
2. **Storage Bot** (phone + computer) — when storage crosses the size line he sets, cleans the approved list (caches, temp, regenerable junk) and reports what it freed.
3. **Fetch Bot** (phone + computer) — goes out on schedule or her orders, pulls pages and sources, brings the raw material home. She reads, cross-checks, keeps what's true.
4. **Backup Bot** (phone) — keeps her recovery file and Everything export fresh on a schedule.
5. **Wake Bot** (the computer road) — holds the PC awake while she works; sends the wake-up nudge when she calls for it asleep.
6. **Checks Bot** (phone + computer) — runs builds and test batteries on her orders or a trigger, captures crashes and their logs the moment they happen, brings her the exact error text. Debugging itself is hers; the bot gathers and verifies.

Rule over all of them: **bots gather and verify; she figures out.**

## Her bots — the roster

A bot follows a script — one narrow job, the same way every time, no deciding. An agent pursues an outcome. Bots are the right shape for faithful jobs precisely because they cannot decide — a bot with no money step in its script can never spend. The rule over all of them: **a bot runs a script she or he wrote, does it the same way every time, and reports back. Anything that needs a mind — reading, judging, spending, deciding — is never a bot's job.**

1. **The Nudge Bot** (phone) — watches for a text, an email, a missed call, and pokes her the moment one lands. She reads and judges. (This answers the open defect of texts not being caught.)
2. **The Storage Bot** (phone and computer) — when storage crosses the size line he sets, it cleans the pre-approved list only (caches, temp, regenerable junk) and reports what it freed. His files are never on a bot's list.
3. **The Fetch Bot** (phone and computer) — goes out on schedule or on her orders, pulls the pages and sources she watches, brings the raw material home. She reads, cross-checks, keeps what's true.
4. **The Backup Bot** (phone) — keeps her recovery file and her Everything export fresh on a schedule.
5. **The Wake Bot** (the computer road) — holds the PC awake while she works in it; sends the wake-up nudge when she calls for it asleep.
6. **The Checks Bot** (phone and computer) — runs builds and test batteries on her orders or a trigger, captures crashes and logs the moment they happen, brings her the exact error text whole. Debugging itself is NOT bot work — debugging is the deciding, and that is her loop. Bots gather and verify; she figures out.

## The group message — her bots and her parallels

- **She can create bots** — hers to make, on top of the standing roster: script-shaped workers she authors for a job.
- **The group message is their room.** There is a group chat whose members are her bots and her parallels — she talks to them there, directs them, coordinates the work in the open, where he can watch it happen.
- **Her parallels are created on the fly** — parallel workers of herself, spun up for a job and stood down when it's done. They are creations, not standing agents: the ONE-agent ruling stands untouched for her standing computer agent; bots and parallels are things she *makes*.
- **Her bots can group-message or message the PC** — a bot's word can go to the group, or across the link to her agent on the computer.
- **Maus sits in the group:** the OpenMausBot host she is paired to is a member of her group message — one seat among the crew. What she says to the group reaches the computer side, and the host's word lands in the room with her bots and her parallels.

## The Creative Bot Engine — she invents bots

His direction: not a shelf of fixed templates — a general-purpose **bot creation engine**. She invents original bots from what he asks, in whatever language and shape the job wants, and the six standing bots are its founding citizens in the group room.

**Already part of Nova's design** (each capability must be confirmed against the shipped source before being described as available): reasoning, planning, code generation, debugging, execution, browser, screen, API, memory, learning, scheduling, model routing, and tool creation are assigned to her own engines and work loop. A design description alone is not proof that a capability shipped. Bot-building follows the same evidence rule; signing uses her workshop key and its authorized process.

**Genuinely new, taken**: a bot as a first-class citizen — (1) a **bot registry** in her cabinet: every created bot with its definition, its own memory and configuration, its project home; (2) **lifecycle doors**: start, pause, resume, stop, update, export, delete; (3) **version history + rollback** per bot project; (4) a lightweight sandboxed script seat for small bots (QuickJS-class), so a small bot doesn't need a full Linux job. Completion law from the blueprint, adopted whole: a bot is not complete until implemented, executed, tested and verified — no mock, no placeholder, no simulated success.

**Where the blueprint fights his settled law — his law stands**: Room/SQLite is named in its table; her home is the plain-Markdown vault/cabinet he settled — bots file there. "Unlimited" runs inside his fences, as the blueprint's own tail concedes: her permissions, his authorization, isolated execution, scoped credentials, resource budgets, STOP preserved — and the money lock binds bots exactly as it binds her: a bot with no money step can never spend.

## Current rulings — these supersede any conflicting design notes above

- **NO PC:** the Electron host is a design only; it is not the current computer connection or a claim about what ships.
- **Maus is the computer-side counterpart described here.** The pairing uses the Maus phone app; Nova's group room treats Maus as a member, and "message the PC" means messaging Maus.
- **Design and build status stay distinct.** This document describes intended behavior. Current shipped state must be checked against source and device evidence before it is reported as built.

## Authority

- He is the authority on both ends. Her STOP, her permissions, her locks stand the same wherever her terminal lands.
- Nothing on this road builds without his word. The charter runs first, from exactly this design.

## What already stands today

- The phone half of the road is shipped: her link, its Tailscale transport, QR pairing, and her terminal in her Linux are all in the build on his phone now.
- The missing half is the computer's: the Electron host. That is the build this design orders when he says the word.
