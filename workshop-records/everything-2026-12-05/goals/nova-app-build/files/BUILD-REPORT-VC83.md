# BUILD REPORT — Nova v15.4.6 (vc83) — ASSISTANT DUTIES

Status: PENDING FREEZE (compile queue #8 — awaiting GO; all code, law text
and fixtures are landed in the lane).

Base: the frozen vc73 tree (Nova v15.3.6), honestly stated — sibling builds
vc75–vc82 run in parallel on the same base; no sibling changes are merged
into this build.

## What this build is

Five charter items, all about how Nova assists:

1. **Notifications only when he's out of the app.** While Nova is open (any
   screen), she posts nothing to the shade: turn replies, reminder fires
   and bridge notifications are all gated on one foreground truth (an
   in-process flag plus a cross-process marker file the reminder receiver
   reads). Anything already posted comes down when he enters the app. A
   reminder that fires while he's in the app is delivered IN the app
   instead — it appears in the thread, exactly once, and is never lost.
   One named exception: Android requires a running foreground service to
   hold a visible notification, so the work-service entry can be present
   while background work runs — that is the platform's rule, not a leak.
2. **Her own calendar.** A built-in calendar that is NOT a tab — it is her
   knowledge: a store array she holds, reads, adds to and deletes from,
   shows as a card in the conversation when asked, digests into her own
   prompt every turn, and pings him from (30 minutes ahead by default)
   through the same verified reminder machinery. The AgentMail inbox
   calendar was evaluated as the engine and REJECTED (server-hosted,
   owned by the email inbox, no reminder primitive, scopes never verified
   live) — verdict and reasoning in the fence record.
3. **Reminders for everything.** The reminder record now carries where it
   came from — a notification, a text, a call, an email, a goal, a task,
   an idea, her calendar — and dated goals/tasks/ideas get their reminder
   automatically (09:00 on the due day, planned quietly, never duplicated,
   a cancelled plan stays cancelled). Ideas gained due dates to match.
   Two shipped defects fixed on the way: fired reminders are now actually
   marked fired (they used to be reclassified "missed"), and the fire
   notification shows the full text instead of one truncated line.
4. **A suggestion closes every report.** Standing law in her rulebook
   (both placements), the fallback brain's floor and the contract's CORE:
   every finished job/action/report closes with the one useful next step,
   offered for his yes/no, never started without his word — plus her
   standing watch: what comes in is checked against his open goals and
   ideas, and the connection is brought to him unasked.
5. **She tells him what to say.** Wherever something waits on his answer,
   she brings the actual words — a complete reply, ready to send or say
   as-is. The words ride the reminder, appear when it fires, and are
   offered in chat once; "send it" sends them through the source's own
   gated road (notification reply, Gmail send), a call's words are his
   script, and nothing is ever sent without his word. Notification relays
   themselves stay PLAIN — who it's from, how long ago, what it says; the
   old relay's closing offer line was struck to keep that boundary exact.

## The binary (filled at freeze)

- File: `~/workspace/Nova-v15.4.6.apk` — PENDING
- Package / badging: com.nova.agent, versionCode 83, versionName 15.4.6,
  minSdk 26, targetSdk 35 — PENDING verification from the binary
- Signer: the unchanged debug keystore (androiddebugkey, SHA-256
  `0c18ffe6…e60e6`) — PENDING verification from the binary
- Size / MD5 / SHA-256: PENDING

## Gates (filled at freeze — worst honest number is the number of record)

- Bridge census: PENDING (no new bridge methods by design)
- Fixture battery: PENDING
- Grudges: PENDING
- No-build-on-red: PENDING

Full per-item evidence, the calendar-engine verdict, the pre-freeze
gate-expectation corrections and the snapshot register:
`~/workspace/nova-vc83/FENCE-RECORD-VC83.md`.
