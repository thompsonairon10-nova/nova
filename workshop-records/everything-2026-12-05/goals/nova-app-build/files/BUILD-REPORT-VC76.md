# BUILD REPORT — vc76 / Nova v15.3.9 — the SCHEDULER build

**Verdict: FROZEN 2026-11-18.** Recovered and finished by a
finisher after the original coordinator ended without a report
(report-to-disk rule). Base: the frozen vc73 tree (v15.3.6) only —
no vc74/vc75 changes merged; install order across the separate
builds is the owner's call, settled by the parent.

## The file

- `~/workspace/Nova-v15.3.9.apk` — 43,873,657 bytes
- MD5 `16f0bf683977fc654fd7ef23029a854c`
- SHA-256 `92afbb281e1b451cf31ea21af927daba613242a5575e64908e62af963ad6428a`
- com.nova.agent, versionCode 76, versionName 15.3.9, minSdk 26,
  targetSdk 35 (badging read from the binary)
- Signer UNCHANGED: debug certificate
  `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6`

## What it does (one system: Scheduled Tasks & Hooks)

- Jobs set by clock/cron terms or natural language ("every
  morning at 7, check my email and tell me what matters"), each
  with an owner-visible name, schedule, work, and delivery into
  its chat — plus a notification only when he is NOT in the app.
- Jobs run on-device via AlarmManager (exact when the grant
  allows, inexact-and-said-so otherwise; registration read back
  and recorded on the job), re-registered on boot, reconciled at
  every app open. Runs execute as ordinary turns under the
  foreground work service; his approval rules apply inside the
  turn untouched.
- Missed runs are counted, journalled, and reported — never
  faked, never silently re-run late. Late fires and refused
  foreground starts are on the record as such.
- Hooks on lifecycle events (job started/finished/failed, any
  error, pre-action): LOG to the journal, ALERT under the same
  visibility rule, or GUARD (hold to a window's end, hold for his
  OK, or stop). A hook can only add a hold — his approval rules
  always win.
- No new tab: jobs and hooks live in her knowledge, listed and
  managed (pause / change / run now / approve / delete) in plain
  words in chat.

## Proof

- build.sh: BUILD OK with every internal gate PASS — badging ==
  manifest, manifest + permission censuses (incl.
  NovaCronReceiver, SCHEDULE_EXACT_ALARM, RECEIVE_BOOT_COMPLETED),
  dex census incl. the cron markers, self-bundle hash ==
  manifest, NEEDED census PASS, bridge census PASS (141/141).
- Battery: **2,388 PASS / 0 FAIL** (47 fixtures); all 13 recorded
  suites ok, including the new vc76-cron-check — Vc76CronFixture
  40/40 over the schedule math, the natural-language parser, and
  the guard evaluation. Grudges: 10/10 accounted (5 CHECKED-PASS,
  5 RETIRED). Full record: `~/workspace/nova-vc76/FENCE-RECORD-VC76.md`.

## The honest road (details in the fence, §4)

- One real code red was found and fixed at the root pre-freeze:
  two `when` expressions branched on GuardKind over a
  GuardDecision subject (8 compile errors, NovaCron.kt +
  NovaCronDoor.kt) — this, not the environment, is why the
  original lane's builds never produced an APK; its attempts
  also died to parallel-lane contention and the 13:57 VM reboot.
- One build attempt was OOM-killed at d8 under ~9-lane
  contention; the freeze build ran clean under the owner's
  compile-serialization order (vc76 first).
- Battery run 1 showed 3 reds — all lane-setup causes (a
  wrong-working-directory harness launch; two vc73-lane paperwork
  files the lane copy omitted), fixed at the root and re-run; no
  gate was edited. One harness completion fix is recorded: the
  chartered cron fixture was registered but missing from the
  battery's compile list (a NOT-RUN gate) — added pre-freeze.
- The knowledge doc's scheduler section was staged but never
  landed by the original lane; the finisher applied it pre-freeze
  and verified it in the shipped APK (the stale "no
  run-while-closed scheduling" claim is gone).

## Open / not proven on device

Everything above is code- and host-proven. The on-device proofs —
a job firing with the app closed on his A16, boot re-register,
Doze behaviour under Samsung's battery killer — are owed from his
handset, one plain sentence from the parent. A job whose turn
finds no working brain records "failed — the turn produced no
reply"; it does not fake a result. Delivery (upload) is the
parent's job and has NOT been done by this lane.
