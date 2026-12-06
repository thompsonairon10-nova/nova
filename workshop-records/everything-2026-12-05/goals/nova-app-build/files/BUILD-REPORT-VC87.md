# BUILD REPORT — Nova vc87 / v15.5.0 — THE COMBINED BUILD

**Status: FROZEN.** One build carrying all twelve pieces, per the
owner's order of 2026-11-18 11:45–11:47 EST. No single-piece
deliveries were made from this line after the pivot; vc78/v15.4.1
was frozen but never delivered, as ordered.

## The binary

- File: `~/workspace/Nova-v15.5.0.apk`
- 49,869,822 bytes · MD5 `d6d34c4d27b33db0b940695a7ae21010` ·
  SHA-256 `8dbec76662fc2bedd22d450e0ec4cc9e9f0c31a22f31b0b1850e94809ac01e8e`
- Verified from the binary: package `com.nova.agent`,
  versionCode **87**, versionName **15.5.0**, targetSdk 35,
  minSdk 26, signer SHA-256
  `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6`
  (unchanged — installs over v15.4.0 as an update).
- Gates: build.sh BUILD OK (dex census incl. all union markers,
  NEEDED census, bridge census 141 methods — all PASS).
  **Union battery: 3,528 PASS / 0 FAIL, 31/31 suites, grudge gate
  clean.** Full record: `~/workspace/nova-vc87/FENCE-RECORD-VC87.md`.

## What's inside (the twelve pieces)

1. **Scheduler (vc76)** — jobs and hooks on a clock or in plain
   words; missed runs counted and reported, never faked.
2. **Skills (vc77)** — the 185-skill Hermes library inside the app,
   the shelf, and blueprints (a blueprint is a suggestion until
   Airon arms it).
3. **Removals (vc78)** — Library, Spaces and SSH are out.
4. **Feeds (vc79)** — the Feeds tab: AI-gathered news that fills
   itself. Tabs are now **Chat / Ideas / Goals / Feeds**.
5. **Settings (vc80)** — Settings is back in full: an index of
   categories, each its own page (Permissions, Wallet — Stripe /
   Link / Shop Pay, Credentials, Notifications, Appearance, API
   keys & provider, Email = the AgentMail door), first-run setup
   she drives herself, and the pasted-secrets law (a pasted secret
   is burned on sight; a secure tab rises in chat instead).
6. **Terminal (vc81)** — a real terminal panel with the sandbox
   shell and the `nova` command, the terminal icon on the chat
   bar, and a `shell` tool she can use in chat (every command past
   his OK).
7. **Face (vc82)** — the chat bar of record (+ / mic / bare Send
   and Stop), the dots-and-lines panel icon, the tab glow at its
   FINAL value, reactions attached to his message.
8. **Assistant duties (vc83)** — her own built-in calendar and
   reminders across everything, suggestions on everything, she
   tells him what to say (offered, never sent without his word),
   and notifications only when he is NOT in the app.
9. **Learning (vc84)** — the learning loop built the Hermes way,
   the Top 100 roster learning through it, project-files auto-read
   (.hermes.md, AGENTS.md, CLAUDE.md, .cursorrules, SOUL.md), and
   7 Nova-authored skills joining the library (192 skills total).
10. **Thinking fixes (vc85)** — the thinking box appears once, at
    the top, folds shut and stays; the thread opens at the newest
    end and follows new messages.
11. **Full phone access (vc86)** — Messenger as a first-class tool,
    plus sms / call / contacts / device calendar / notifications /
    phone settings / apps / device files, and automatic credential
    population where a door exists (see limits).
12. **Job cards (NEW)** — he asks for a job in plain words and she
    answers with the card fitted to that job (email-check ≠
    reminder ≠ message ≠ generic), pre-filled from his ask, every
    field editable in place, nothing armed until he taps Set —
    which arms it on the vc76 scheduler in this same app, under
    the same delivery rules. "Change in words" hands the ask back
    to the plain-words path.

## What the merge itself caught (fixed at the root, not papered)

- A dead "Spaces" door inside Settings pointing at a screen the
  removals piece deleted — removed.
- Her own rulebook (nova-contract) still claimed she had no shell
  tool and a backend-less terminal — false since vc81; rewritten
  to the shipped truth, with the calendar and phone tools named.
- vc83's calendar-card call sites named a function that doesn't
  exist (that lane never compiled standalone) — fixed.
- The notification gate now carries all three truth tables (vc73
  original, vc83's app-foreground, vc80's six-arg) as overloads;
  the live posting path uses only the app-foreground rule.
- The skill store learned to see the whole library (both asset
  roots — 192 skills, not 51).
- 15 gate corrections, all pre-freeze, each with its reason in the
  fence — mostly expectations the union genuinely changed (tab
  set, vault growing 16 → 22 slots, the retired Settings-out
  suite), plus two in-lane miscounts that had never run (vc86's
  gmail_send count, vc84's truncation wording).

## Honest limits (from the fence, unsmoothed)

- Credential **save-on-checkpoint is DOWN** (the accessibility
  collector masks reserved fields in every read surface); the
  Google pair's population door is live; non-Google auto-fill
  awaits an approved capture door. Messenger extraction, unread,
  and username fill are PARTIAL until proven on his A16;
  RECEIVE_SMS is declared with no receiver.
- Wallet sign-in completion waits on service-side registration;
  the OpenAI/Anthropic legs are unproven against live APIs;
  blueprints run when Nova is next awake (Doze lateness named).
- Job cards: the GUARD toggle sets a **global** ask-before-any-job
  hook (no per-job guard exists); "what counts as important" is an
  instruction to her judgement, not a filter; IF I MISS IT shows
  the one real missed-run behaviour; no Monthly chip (the
  scheduler is DAILY/WEEKLY — monthly rides a raw cron line);
  cards fire only on asks the shipped grammar can read.
- **Device proof is still owed** — this build has never run on his
  A16. The proofs that matter, one per piece, are listed in the
  fence; his on-device report is the final gate.

## Snapshots

step-0 base → step-1 exclusives → step-2 merges → step-3 manual
files → step-4 first green build → step-5 battery adjudications →
step-6 job cards → step-7 battery green → step-8 frozen.
Register: `~/workspace/nova-vc87/snapshots/REGISTER.txt`.
Lane: `~/workspace/nova-vc87/` (tree/, workers/, merge/, jobcards/).
