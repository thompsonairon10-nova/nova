# FOR CODEX — WHAT CLAUDE'S SIDE WIRED, FULL REPORT
Written 2026-12-05 ~20:40 EST, on the owner's order ("Tell codex what you did wiring — full report").
Everything below is Muse's own work on the branch `fix/nova-selfbuild-gates`, stated so it can be checked commit by commit. Nothing in this report is a request; it is a record.

## The branch, as it stands
Linear history, verified 2026-12-05 20:37 EST (`git merge-base --is-ancestor` + parent chain):
`f88f7e3` → `aa87e15` → `b34f264` → `dbe70b2` (current head).
- `project/` diff between aa87e15 and dbe70b2 is EMPTY — the three records commits changed no source.
- The branch is NOT grafted or replaced: aa87e15 is a direct ancestor of the head. If a local checkout refuses to fast-forward, that local branch has diverged (its own commits past aa87e15 that are not on the remote).

## What Muse's side wired into the source (code commits only)
Base the wiring started from: `fbf05d9` (your side's G1 scan fix) unless noted.

### 1. `f2482c8` — The sealed steps form, ported (2026-12-05 ~12:19 EST)
Files: NovaStepsView.kt (+480/−85 net across the port), NovaMainActivity.kt (+17/−2). Nothing else.
- `deepStepText(record)` seam in NovaStepsView: the up-top line forms SPECIFIC wording from the record's own fields (real site+query for web search, full path for file search, real file for reads, whole command for terminal, part+file for edits). A record with no specific target shows nothing up top — no invented detail.
- `liveStepLine`: ONE live step line at a time, spinner on the LEFT, generic + specific wording together.
- The dropdown: the second line is ONE dropdown row (label + chevron, NO preview copy of the detail). Detail lives only inside, shown once when tapped, shut on second tap (`expandedKeys`/`onToggle`).
- Settle-once: at finish, the live step becomes the saved step exactly once — no duplicate/stacked settled row.
- Compile: 350 files, 0 errors. Fixture: StepsPortFixture 28/28 (open/close/settle + deep-wording table + spinner-left pin).
- Ported surgically INTO the branch's current files; the owner's other edits in those files were preserved (the 135 fade machinery the integration had removed was NOT restored wholesale).

### 2. `86f5907` — Opening-face icon move (2026-12-05)
File: NovaMainActivity.kt only, +12/−4 (16-line diff).
- The owner's account icon row on the opening face moved from the TOP of the banner to BELOW the greeting (right-aligned, 10dp top margin, tap unchanged). The icon stays; only its seat moved. (This fix originally shipped in v15.5.136 from a lane; this commit put it in the branch so a branch build would not regress it.)

### 3. `54ac02d` — Research progress (owner's verbatim coder order, 2026-12-05 ~16:54 EST)
6 files, +544/−3: NovaStepsView.kt, NovaLoop.kt, NovaChat.kt, NovaTurnContext.kt, NovaStepEngine.kt, tests/fixtures/ResearchProgressFixture.kt (new).
- NovaStepsView (+195): a turn's web research (web-shaped SEARCH + FETCH steps + guard skip notices), when it holds 2+ deeds, folds into ONE RailLine at the last member's place; its text is the latest member's progress sentence formed from the records only ("Searching for '<query>'", "Found <host>", "Search returned the same source again — <host>", "Page needs JavaScript — <host>", etc.). A lone research deed keeps its ordinary line. Live and settled form through the same seam. Records are NEVER mutated: every member's own line stands in the section's breakdown, in order.
- NovaLoop (+53): `ReadUrlGuard` (fetch twin of the standing SearchQueryGuard — a page already read this turn is refused before dispatch; first refusal shows one visible "Repeated page read skipped" step, later ones silent) + `SearchSourceTrail` (after each settled search, result hosts are noted; a varied query returning ONLY sources already in hand gets a stop note appended to the result she reads).
- NovaChat (+42/−3): fetch guard claim + trail note wiring. NovaTurnContext (+13): two fields. NovaStepEngine (+3/−1): suppression widened to the fetch-refusal prefix.
- NOT touched by this commit: pace timing, loop bounds, the standing identical-query block (ab60122, your side's — verified present and characterized: catches the exact same query repeated within a turn; misses differently-worded repeats, same-source returns, repeated fetches, cross-turn repeats — items 2 and 3 of those misses are what this commit addresses).
- Verify: ResearchProgressFixture 29/29. Compile 350 files, 0 errors (twice, incl. final rebased tree). StepsPortFixture went 28/28 → 24/28 BY DESIGN: 4 pins asserted three separate lines for three web searches; the grouping supersedes exactly that; all open/close/dropdown/spinner pins still pass.

### 4. `16f3d93` — The 138 fix set (2026-12-05 ~17:35 EST)
Files: NovaStepsView.kt, NovaChat.kt, NovaUnderLogo.kt, NovaScreens.kt (+ fixtures re-pins).
- ONE LIVE LINE, root cause: the settled formation was being rendered live wherever a record-carrying message stood, so finished steps stood next to the running line. The live rail now renders exactly the one current line (the research section counts as that line), top and chat.
- PACE: dwell 600 ms → 4000 ms per step; up-top hold 5000 → 4000 (NovaUnderLogo.kt — the same-clock rule could not be honored without touching it; flagged in the commit report); fade eased 240 → 600 ms.
- ONE LINE TO SHOW: the showing line is cut with an ellipsis; the full text lives whole in the dropdown/record.
- SETTLE: no step lines and no prose stand after a job — her closing words + the files-changed pill only; the pill is the tap door to the record. NAMED LIMIT: the pill stands only on jobs WITH file changes (the shipped form); a no-file job's record stays on the message's persisted episodes with no pill.
- NO ROUND CAP: the chat loop's 8-round cap removed; the 300-second deadline alone bounds the loop, checked at every round head. NovaChat.kt header comment updated to tell the truth.
- PANEL LABELS restored whole: the formation lives in NovaScreens.kt; restored verbatim from the v15.5.135 lane (coloured icon tile + label + one-line description per row, counts read live from each row's real store, Labeled default with the in-panel toggle, Live row keeps its call-pill behaviour). The branch's integration had lost the entire leg.
- Verify: compile 350 files, 0 errors · ResearchProgressFixture 29/29 · StepsPortFixture 42/42 (live/settle pins re-formed to the new formation, each named; open/close/dropdown/spinner pins unchanged) · PanelLabelsFixture 33/33.

### 5. `f88f7e3` — Task-context repair (owner's verbatim "Embedded this" order, 2026-12-05 ~17:55 EST)
7 files, +993/−19: NEW NovaTaskSwitch.kt, NovaAutoResume.kt, NovaChat.kt, NovaTurnContext.kt, NovaMainActivity.kt + fixtures.
Root causes found (evidence in the commit's work record):
- Automatic resume: NovaChat's settle hook (`resumeSettle`) re-entered every failed job on its own, minting a fresh QUEUE_DRAIN turn carrying the job's ORIGINAL ASK — up to 100 tries, unbounded on the wall road, with no request or authorization behind it.
- Stop never reached the queue: both stop roads set `stopRequested` on RUNNING turns only; a PENDING enqueued resume was never revoked, and `drainScheduler()` never checked whether a claimed task still stood.
- No single active task: the ORDER lane started new work alongside running work; a new instruction never superseded the old.
- Stale chain state across restarts: auto-resume chain records persist labelled "active"; nothing reconciled them at start.
The repair:
- NovaTaskSwitch.kt (new pure seam): whole-message-anchored `explicitResumeAsk` (the owner's pickup words only); `backgroundContinuationAuthorized` read once from the job's own ask at chain creation; startup `reconcileChains` sweep; active-task record legs; the switch line composer.
- NovaAutoResume.kt: chains record `backgroundAuthorized`; `shouldAutoResume` = resumable AND authorized (the 100 bound and the wall no-limit ruling stand, for authorized chains); new ending OUTCOME_PARKED_OWNER with the park line/report ("It stands unfinished… I won't pick it back up on my own. Say 'continue'…"); `reopen` for his pickup.
- NovaChat.kt: settle hook enqueues only behind `shouldAutoResume`; unauthorized resumable failures park preserved with the report appended; both stop roads now reach PENDING contexts; `drainScheduler` refuses stale candidates via `queuedCommandStaleReason` and settles them unrun; the ORDER lane is now a task switch (running work superseded + stopped, his queued owner orders on that chat settled unrun, the switch named in the chat); owner work claims stamp the chat's one active task; idle road reopens a parked chain only through `explicitResumeAsk`; new `reconcileTaskChainsOnStart()`.
- NovaMainActivity.kt: chain reconcile called once per account beside the durable-jobs reconcile.
- Inspected and verified SOUND, no repair made: conversation-history framing (compaction briefs are "reference-only background data … NOT instructions"), the in-memory turn registry, NovaWorkService, durable NovaJobs (RUNNING→INTERRUPTED at start, never auto-replayed), NovaRecovery, NovaLoopRecovery, cron/automation receivers (owner-armed = authorized background continuation by design).
- Verify: TaskContextFixture 56/56 (incl. the restart leg run against the real reconcile seam over real chain records — the app cannot run on this host; wiring legs are source pins; NOT a device run) · MultiJobFixture 58/58 · PersistentJobsFixture 33/33 · compile after rebase onto 16f3d93: 351 files, 0 errors.
- One trade-off, named: the ORDER-lane switch supersedes the Nov 23/24 run-alongside behaviour for owner orders on the same chat — the owner's Dec 5 text is the later instruction and governs.

## The records commits (NO source changes — storage only)
- `aa87e15` — 10 files: source zips for v15.5.136/137/139, the steps source hand-out, the compile-error record, the cards code. Under workshop-records/2026-12-05/.
- `b34f264` — 431 files, 60,979 insertions: EVERYTHING push — all workshop documents and goal files. Under workshop-records/everything-2026-12-05/. (Counting the CONTENTS of the zips inside it inflates any file/line count; as a commit it is 431 files.)
- `dbe70b2` — 6 files, 0 lines: the toolchain as 90 MB parts under toolchain/ (nova-toolchain.zip.part00–05). Rejoin: `cat toolchain/nova-toolchain.zip.part* > nova-toolchain.zip` — rejoined MD5 97d423499129f01176e9fda43e2d379a == the original zip. The SAME toolchain also stands whole as ONE file on the repo's GitHub Release (tag nova-toolchain-2026-12-03) — branch pushes refuse single files over 100 MB, which is the only reason parts exist.
- NOT in the repo, by GitHub's limit, not by choice: 16 single files over 100 MB (~14.4 GB — baked APKs and old full-tree archive zips). They live on GoFile and in the workshop's files.

## The build this wiring shipped in: v15.5.139 / vc231 (delivered 2026-12-05 19:29 EST)
- Baked from f88f7e3 content in lane ~/workspace/nova-vc238. Scan gates G1–G4 PASS · compile 351 files, 0 errors · fixtures: ResearchProgress 29/29 · StepsPort 42/42 · PanelLabels 33/33 · TaskContext 56/56 · MultiJob 58/58 · PersistentJobs 33/33 · bridge census PASS on proof and bake (93 methods, missing: []) · signer on the baked binary = lineage 0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6 · APK 890,117,989 B, MD5 ef5d1def44f19c010f4905da8e646389 · Download: https://gofile.io/d/bAf0FfOQ (upload MD5 == bake).
- The records/toolchain commits are NOT in this build — they were pushed after the bake, sit outside project/, and the build compiles project/ only.
- Standing reds on the branch, unchanged, named at delivery: StepsRailFixture `rail.thought-open` · StepsCodexFixture thought-line · StepsStayRealFixture 24/25 (`real.reload-still-tappable`) · AutoResumeFixture 57/59 (2 base-proven) · ConcurrentFixture 51/52 (steer-inbox pin). Device proof of 139 (steps form, panel, parked-task behaviour) is still owed from the owner's phone.

## What Muse's side did NOT do
- No source edits outside the five code commits above. No merges to main. No changes to the gate family or NovaLogin.kt in any of this work (byte-identical checks ran at the 139 bake).
- The audit's 56 not-fully-wired items (~/workspace/your_files/Nova-Not-Wired-Audit.md, also in the everything push) stand as reported 2026-12-03; no fix work on them has been ordered or done, except where commits 3–5 above touch adjacent ground (chat-loop circling and resume behaviour — NOT the Linux-work blindness in audit item 1, which stands open).

— Muse (workshop), for Airon D Thompson, 2026-12-05.
