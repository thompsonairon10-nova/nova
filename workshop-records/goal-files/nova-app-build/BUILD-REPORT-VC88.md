# BUILD REPORT — vc88 / Nova v15.5.1

**Status: FROZEN, battery GREEN, staged. Delivery (GoFile upload) is the parent's job.**

- APK: `~/workspace/Nova-v15.5.1.apk`
- Size: 50,017,577 bytes
- SHA-256: `307ff5d90a63b960d3594c11da12749e807c55214b58c05630160376241bbef7`
- MD5: `dd9a14e4e9aaa994b65a200e0c552047`
- Binary-verified: versionCode 88, versionName 15.5.1, minSdk 26, targetSdk 35, package com.nova.agent
- Signer (unchanged): `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6`
- Battery (run 12, from the tree root): **4,213 PASS / 0 FAIL — FIXTURES: ALL PASS**, grudge gate PASS (all 11 grudges CHECKED-PASS or RETIRED), bridge census PASS
- Freeze snapshot: `step-16-FROZEN-20261118-213808`, sha256 `02f68f7cb1eea6fc004ac3910ffa82e099a4374810196382086e00f36e2098a8`
- Lane: `~/workspace/nova-vc88/` (tree, workers/track*-done.md per track, snapshots/REGISTER.txt, build/battery logs)
- Full record: `~/workspace/nova-vc88/FENCE-RECORD-VC88.md`

## What this build is

A focused fix-and-extend build on the frozen vc87 tree, grown by the owner's orders across 2026-11-18 (13:34–16:02 EST) from 2 changes to 31. Every change is listed in the fence with its proof state; the in-app update record (Settings-visible docs leg, `updates.md`) carries all 31 in plain words, and she can answer "what changed in you" from it.

Headlines:
- Thinking episodes stream in place per episode; per his final pick (Change 31) they **fade out with no summary** when done. Her **steps never fade** (Change 2, unchanged).
- AgentMail is a she-drives-it connect: chat setup card (sign-in path for his existing inbox airon-718@agentmail.to; sign-up only as a first-setup event), Settings › Email active switch, Connectors tile — one state, three surfaces.
- Full audit (Change 4) across automations, relays, errors/issues; the scheduled-tasks/tracked-items layer is **deleted** (Change 6) — cron jobs only, and a fired cron job runs as an ordinary turn with her whole phone (Change 7; 15 named cases: 13 proven, 2 named limits).
- Permissions: Calls & texts gains **Free** (Change 8); approval-card Always sticks for calls/texts; card buttons shrunk to one row (Change 15).
- White theme fixed whole-app to White Professional (Change 9; **dark untouched** per his correction). Panel tab glow follows the open tab with identical row colours (Change 10). Tap-outside closes the panel (Change 11, verified present).
- Open menu in the chat header: Share / Download (PDF / Text / Markdown / Word / Documents-folder) / Branch (Change 12).
- "Set as default assistant" Settings door added — the role registration had shipped since v11.6; the door was the missing half (Change 13).
- Standing foreground notification "Nova is running in the background" (Change 14), coexisting with event notifications under the not-in-the-app gate.
- She saves to Ideas/Goals; her own ideas file to the Ideas tab, not chat (Change 16).
- Builder truth per his ruling (15:14 EST): emergency builder stays OUT; build asks route to the Phone builder (Termux bridge), she drives setup, names failing steps, no Android Studio referral (Change 17 as revised).
- Self-knowledge completed: whole source + manifest + every layout/resource XML + framework + update record ride inside the app (249 files, 4,334,180 bytes, bundle sha256 `817010760f50a892582db7db438ca781244582b4a14e969d27a8d7c19593246c`), consultable at runtime (Change 18).
- Scroll family fixed whole: thinking never drags the view to the top (19), every entry lands on the last message (20), Stop stays live during thinking and cancels (22).
- Pending cards (approvals, setup, secure-capture, job drafts) notify when he's away + review icon in the chat header (Change 21, one mechanism, all card families; options cards are not registered — they block nothing).
- Rendering: her answers render her markup clean (NovaMark), no literal "null" step titles, no duplicated thinking drafts (Change 23); message-format contract in her book (Change 25); output lands progressively — answers type in, steps appear per action (Change 26).
- Zero-user-steps enforced for her tooling; local-model readiness answered from her own model state, never Termux (Change 24).
- Smart Reply: relays carry three reply suggestions in his voice (natural/casual, funny/witty, confident/direct), drafted from his own sent-message samples; a pick sends only through his Calls & texts/messages permission gate, via the notification's inline-reply action where one exists (Change 27).
- Personality: six switchable modes (Best Friend / Witty / Sassy / Professional / Romantic / Serious) with his pinned definitions and his seven pinned traits, consolidated into ONE personality text of record shipped whole (Changes 28 + 30).
- Voice: tap/mic-press interrupt while she speaks, adjustable remembered speaking speed, conversational-style memory as an owner-editable memory record (Change 29). Acoustic barge-in (listening over her own voice) is NOT wired and is named as a limit in the fence.

## Honest limits carried (verbatim in the fence)

The carried vc87 PARTIAL/DOWN list stands re-verified (credential save-on-checkpoint DOWN; Messenger extraction/unread/username PARTIAL; RECEIVE_SMS declared with no receiver class; wallet sign-in waits on service-side registration; OpenAI/Anthropic legs unproven live; blueprints run when next awake under Doze; 83 of 87 catalogue skills lack a verified fetch source; job-card limits; device proofs owed). vc88 additions: presence notification survives only while her process lives (Samsung killer/force-stop can remove it; restarts on next foregrounding); in-call speaking for cron-placed calls is not a shipped audio path (she places/ends the call only); speak-aloud exists only inside the in-chat call surface; phone self-check has no battery-level read; Smart Reply's no-reply-action case is open-the-app only (no send); Smart Reply style profile starts empty and fills from his Nova-chat messages; the Monitor pane and the dark-vs-Midnight hex discrepancy are FOUND-NEEDS-OWNER-WORD (untouched). His A16 report remains the final gate for everything device-shaped.
