# Nova — Everything-Fix List

Owner's order, 2026-12-06: "Go on github that help my app fix everything thats wrong with it to the way it supposed to be"

Base: branch `fix/nova-selfbuild-gates` at its current head. This list is the work order for build v15.5.142 / vc234. Every item is reported FIXED with evidence, or STILL OPEN with the plain reason. No fluff, all real runtime — nothing ships claiming what it does not do.

## The list

1. **§NO-RAW GUARD** — Raw HTML must never print in her chat. The guard seam `paintSafePrefix` (built in the 135 line) was never ported into the branch; the settled-message paint site in NovaMainActivity.kt (~line 8266 in the 140 tree) paints unguarded, and NovaMark treats a markup block in her prose as a code block. Port the guard from the 135 source (Nova-FULL-Source-v15.5.135.zip) in front of every paint site it covered. Done = a settled message containing raw HTML never paints as markup or a code dump, fixture-pinned.

2. **§NO-HOUSEKEEPING** — Owner's order 2026-12-06: "I dont want no house keeping notes in the chat." System housekeeping notes (the memory-limit filing note family — "Filed some standing memory — my permanent context passed its limit…", memory moves, context housekeeping) must not render in the chat thread. The work still happens and still records in the cabinet/logs; only the in-chat painting stops. Done = a housekeeping event produces no chat item, fixture-pinned.

3. **LOOP RECOVERY SEES LINUX WORK** (audit item 1) — The streak tracker has one recording call in NovaChat and never sees Linux sub-steps (NovaLinux.kt has zero LoopRecovery references); a whole Linux job collapses into a single call, so the pivot never trips — the traced root cause of the 8-times back-and-forth on device. Wire Linux job steps into the same streak/pivot machinery (streak 2 → pivot, one pivot only). Done = fixture evidence that repeated Linux sub-steps trip the pivot.

4. **BOTS EXECUTE, TRIGGERS FIRE** (audit item 2, residue) — Founders file on first use and the lifecycle has callers, but NovaBotSeat has no launcher and routeForTrigger only classifies. Give the seat a real launcher for script bots (Python/JavaScript through her existing interpreter/Linux roads, 32 KB cap, placeholder refused) and make triggers dispatch. MONEY LOCK STANDS: no bot step moves money, ever. Done = a defined bot with a trigger runs its script and files its record, fixture-evidenced.

5. **LIVE + CALL, IN-APP HALF** (audit item 3) — Wire what is in-app: the `liveBackendUrl` settings key gets a real writer (Settings › Connection / call settings), `storeDeviceToken` gets its caller, call records get a producer/consumer. `nativeEngine()` returning null is the engine itself: if a real engine cannot be completed honestly in this build, ship the wiring and report the engine as the named remaining gap. Never presented as running when it is not.

6. **HER ON-PHONE COMPILE ROAD** — The self-maintain/self-evolve closed-set compile test dies at FAILED_COMPILE on device (runs sm-20261205-002, sm-20261205-004, and older) with NO compiler diagnostic stored. Leading hypothesis: the staged source for the compile comes up empty while the compile list expects the full tree (her carried library stands intact, 405 files; the test change itself was one XML resource, which cannot fail a Kotlin compile). Trace the staging, fix the root cause, and make a failed compile store its diagnostic — the missing log is itself a defect.

7. **THE FINISH GAP (from 141)** — The up-top bubble settling to her closing words has no formation in the app; the owner-approved look shows closing words standing in the bubble. Form the closing line from the turn's real settle (her actual closing message for the turn, first line, sensibly capped) and stand it in the bubble at settle, clearing with the turn's end. No invented text: a turn with no closing message just clears.

8. **SPOT ITEMS** (deep dive, 2026-12-05) — A5/A7/A8/A14/A15 still caller-less; E8 (PC link discards work frames both directions); E9 (video jobs born parked at awaiting_gpu_seat, presented as work). Fix what is honestly fixable in-app; each item reported FIXED with evidence or STILL OPEN with the plain reason.

9. **NO FAKE "CONNECTED"** (audit) — TikTok and WhatsApp tiles show "Connected" with no driver behind them. A connection is claimed only when a real driver answers; otherwise the tile says what is actually true. Done = no tile in the app claims a connection that does not answer, verified against the shipped source.

10. **"SHOW HER WORK LIVE" HOLDS ITS STATE** (owner's phone, 2026-12-04) — The toggle read ON in one chat and OFF in a fresh chat on the same install. The switch's state is one stored fact, read the same in every chat. Done = flip it in one chat, open a fresh chat, it reads the same — pinned in source and fixture.

## Standing rules for this build

- Gate family + NovaLogin.kt byte-identical to base. Money lock and account lock untouched.
- The steady steps form of 141 untouched except item 7's settle addition. Panel labels, task-context, research trail untouched.
- versionCode/versionName are lane-only stamps (vc234 / 15.5.142) — never pushed. GitHub holds source only.
- A bare checkout cannot build alone: linux-payload.zip (868 MB, sha == pinned v11) never lives in the repo; every build stages it and verifies the pin.
- Standing fixture reds are reported, never silently fixed or grown: StepsRail `rail.thought-open` · StepsCodex thought-line · StepsStayReal 24/25 · AutoResume 57/59 · Concurrent 51/52.

Sources: ~/workspace/your_files/Nova-Not-Wired-Audit.md (56 items) · the deep-dive report of 2026-12-05 · the 141 delivery report (finish gap).
