# ERA C — EXTRACTION: vc110–vc125 era + PC IDE (2026-11-17 → 2026-11-20)

Sources: daily logs `~/memory/2026-11-17.md`, `2026-11-18.md`, `2026-11-19.md`
(plus the 2026-11-20 log where a lane's outcome only landed there), lane
records under `~/workspace/nova-vcNNN/` (FENCE / FINAL / BUILD reports),
and `NOVA-LINE-OF-RECORD.md`. Worst-honest numbers only: where a battery
ran several times, the run of record is named and the worst complete run
is kept beside it. "Not in the records" is written where a number is absent.
No credential value appears anywhere in this extraction.

STANDING EXCEPTION (recurs in almost every battery below): the
vc102-link-check suite has 4 live-socket legs that cannot run in this VM —
a Java process's TCP connections are intercepted by the VM's
`other_tcp=Deny` permission gate (root-caused 2026-11-12). From vc102 on,
those 4 FAILs are carried as the owner's NAMED EXCEPTION in every battery.
The fixture server itself was proven end-to-end by a Python client
(health 200; correct hash → 101 + hello; wrong hash → 403).

---

## LEAD-IN ENTRIES (the chain vc110 descends from; all 2026-11-19)

### vc102 / v15.5.15 — Tailscale connection + Termux-permission diagnosis + pull-up pending card
- What: a real Tailscale connection built into Nova (transport = the phone's
  own official Tailscale app; pairing by QR code per owner order), Scope B
  (diagnosis of the Termux permission pop-up that never appears), Scope C
  (a pending owner-action ask survives app close as a pull-up card above
  the chat bar).
- Attempts: Phase 1 found the IDE record defines NO QR code (pairing of
  record there was a text code) — design corrected to the owner's QR order.
- Battery of record: 108 suites, **6,118 PASS / 4 FAIL** — the 4 are its own
  link-check live-socket legs, environment-blocked (see standing exception).
- Outcome: **DELIVERED** 2026-11-19 17:31 EST — 44,390,021 B,
  MD5 `3815b007eec408cd159c7568db7384c5`, vc=102 / vn=15.5.15 / targetSdk 35,
  lineage signer. The owner was offered the choice (flip the VM gate and
  rerun for real, or deliver with the named gap) and said "Send it".

### vc103 / v15.5.16 — her own direct route (privileged helper) + Bluetooth toggle fix
- What: chartered from a device defect — "turn Bluetooth off" ran her tile
  route (3 bounded attempts) and her Settings route and the state still
  read ON. Fix: her OWN privileged helper process (app_process + Binder
  door at shell/ADB identity, modelled on the Shizuku mechanism as
  reference architecture; the owner declined the separate Shizuku app).
  Phone-only build by owner pin.
- Battery of record: 109 suites, **6,155 PASS / 4 FAIL** — the same 4
  exception legs (byte-identical code to the vc102 freeze). Own suite
  vc103-toggle-check 28/28 PASS.
- Outcome: **DELIVERED** 2026-11-19 ~18:07 EST — 44,636,005 B,
  MD5 `1e358ef5478388574666c0d3523c1b9b`, vc=103 / vn=15.5.16 / targetSdk 35.

### vc104 / v15.5.17 — terminal command line invisible + commands from chat + panel handle out
- What: device report on v15.5.16 — the terminal panel opened with NO
  command input line anywhere. Root cause (see debugging list): landscape
  dock capped at ~64–97dp while the panel's fixed rows total ~151dp.
  Also: commands typed in chat run in her terminal; left panel's adjustable
  handle removed (Scope C amendment).
- Battery of record: 110 suites, **6,233 PASS / 4 FAIL** (exception only).
- Outcome: **DELIVERED** 2026-11-19 19:17 EST — 44,636,074 B,
  MD5 `7d5f2e1dd11fea3cd583a3dac754eef7`, vc=104 / vn=15.5.17 / targetSdk 35.

### vc105 / v15.5.18 — steps-form amendment (fade-all; header names the exact action)
- What: the owner-shaped amendment to the vc91 steps law — every step fades
  and its space closes up, the header never says "Working" (it names
  exactly what she is doing), nothing stays but what the step did, no
  separator lines. Applied to phone AND IDE face identically.
- Battery of record: 111 suites, **6,313 PASS / 4 FAIL** (exception only).
- Outcome: **DELIVERED** 2026-11-19 20:20 EST — 44,652,537 B,
  MD5 `af9f869fd6a1e318953fcfe0485bc967`, vc=105 / vn=15.5.18 / targetSdk 35.
  Its PC IDE whole-app twin was delivered the same evening (see PC IDE entry).

### vc106 / v15.5.19 — when she's blocked, she pivots (+ riders)
- What: chartered from a device complaint — handed an install command, Nova
  reported the Termux wall correctly and stopped, instead of reading /
  searching what she was given and coming back with suggestions + the next
  move. Phase 1 proved TWO independent causes: the photographed road
  (/term + panel + deterministic doors) never reaches a brain, and the
  model road's wall seam discarded the diagnosis. Riders: planner seat →
  `z-ai/glm-5.3-flash`; prompt caching on the stable preamble; compressor
  preparation trigger at 35% of the window; the memory-ride inversion fix
  pulled forward from vc108.
- Battery of record: 112 suites, **6,379 PASS / 4 FAIL** (exception only).
- Outcome: **DELIVERED** 2026-11-19 21:10 EST — 44,668,921 B,
  MD5 `c5f3ae07c54e02001d14c891c6b956e3`, vc=106 / vn=15.5.19 / targetSdk 35.

### vc107 / v15.5.20 — Nova AI's builder moves into Nova (inside Linux + JVM); Termux bridge and terminal panel out
- What: main Nova takes Nova AI's exact builder setup — the inside Linux
  (72-package closure at charter; 103 packages with the OpenJDK 17 seed
  added by amendment), the Termux bridge REMOVED entire, the terminal
  panel REMOVED entire (builds/commands show in chat only; /term survives
  on the inside engine), targetSdk 35 → 28.
- Battery of record (run 3): 110 suites, **6,356 PASS / 4 FAIL** (exception
  only); new suites vc107-linux-check 141/141, removal 22/22, target 66/66.
- Outcome: **FROZEN + DELIVERED** 2026-11-19 ~23:00–23:04 EST —
  417,667,132 B, MD5 `622ec753de1d6ffff57507a03fbf70b4`, vc=107 /
  vn=15.5.20 / targetSdk 28, lineage signer.

### vc108 / v15.5.21 — the memory build (limits, session search, tool-result pruning, bounded tool cull)
- What: the three Hermes mechanisms not already hers + Leg 4 (the Linux
  overlap cull — dedicated tools whose whole job her inside Linux does are
  deleted with replacements named; phone-native tools stay, by the owner's
  bounded-cull ruling) + the 30-message fold rider.
- Battery of record: 115 suites, **6,648 PASS / 4 FAIL** (exception only)
  (BUILD-REPORT-VC108.md).
- Outcome: **FROZEN + DELIVERED** as v15.5.21, code 108 (line of record:
  "v15.5.21 (108)"). Delivery link/MD5: not in the records sampled.

### vc109 / v15.5.24 — the image door (freeze code 116; see the numbering note)
- What: a real `generate_image` tool (19th tool, WORKING seat only) —
  FIRST road `recraft/recraft-v4.1-flash-v2:free`, FALLBACK
  `meta/muse-image`, both via OpenRouter; pictures saved to Pictures/Nova
  and shown in the thread. Charter originally named this build v15.5.22;
  the sequence changed twice on 2026-11-20 (vc114 took v15.5.22, vc112
  took v15.5.23), so vc109 froze as v15.5.24 with **versionCode 116** by
  the freeze-order rule (exceeds the highest delivered code, 115).
  Wire-shape deviation, on the design's own delegation: the dedicated
  Image API (`/api/v1/images`) was pinned by live evidence instead of the
  assumed chat/completions shape.
- Battery (freeze run): 119 suites, **6,936 PASS / 4 FAIL** (exception
  only); vc109-image-check 51/51. Honest road in the fence: five runs
  total; three pre-existing legs flapped across runs from this VM's
  512 MB /tmp filling with the battery's own debris ("No space left on
  device" captured in a log) and one nondeterministic SelfHeal section —
  all in subsystems this lane never touched; production tree byte-identical
  across runs 2–5.
- Outcome: **FROZEN** (FINAL-REPORT: "Not uploaded, not delivered —
  parent's step") — `~/workspace/Nova-v15.5.24.apk`, 417,749,129 B,
  MD5 `480b45d9608e7e425794b081a267e2d0`, vc=116 / vn=15.5.24 /
  targetSdk 28. The line of record lists v15.5.24 (116) among delivered
  codes 87–116; the delivery link itself is not in the records sampled.

---

## THE vc110–vc125 ERA PROPER

### vc110 — talk-vs-work auto-routing (ERNIE talks; the router works)
- What: just chatting runs on ERNIE 5.5 Flash (`baidu/ernie-5.5-flash-preview:free`);
  build/code/debug turns route to the Nova router; everything automatic.
  Amendments landed in-lane: spoken/dictated chat = TALK (saying "Nova"
  opens a chat); the chat-bar picker label shows the model actually
  serving the turn; VOICE seat → ERNIE and `meta/muse-spark-1.3` removed
  from the router's seat map entire (owner order 2026-11-20 09:34 EST);
  a sixth seat, REASONING → `meta/muse-ember` (09:43 EST) — with the
  honest limit recorded in its own final report: the deliberation latch
  has no shipped setter yet.
- Attempts: builds 6–8 were environment casualties, no code failures
  (service restart during d8; kotlinc OOM-killed under multi-lane memory
  pressure; one kill after d8 pass 3). The proof APK was also deleted
  once by a service-restart window and restored byte-identically by
  re-running build.sh's own sign step on the surviving aligned.apk.
- Battery 1: **7,158 PASS / 11 FAIL** — the 4 exception legs + 7 triaged
  (2 environmental, ran during the APK-deletion gap; 1 cronparity pin
  satisfied at the root by moving `turnClassFor`, pin NOT re-pinned;
  1 chartered damping re-pin; 3 name-rule gate hits in shipped prose,
  rewritten).
- Battery of record (battery 2): **7,182 PASS / 4 FAIL** (exception only).
  VC110-TALK-ROUTING ALL PASS (70 checks); grudge gate 11/11.
- Outcome: **PREPARED** — battery-run tree on vc118-A's frozen tree
  (base stamp vc=117 / vn=15.5.25), proof binary 417,781,897 B,
  SHA-256 `142758d11cc5cbaa7df74afc11e336f65e80b49a75c8b06f095c9ed8a3242717`.
  NOT a freeze, NOT a version stamp; its freeze slot follows vc118-B.

### vc111 — no queue prison (stop is a command; steering; parallel by default)
- What: chartered from a device defect on v15.5.19 — every message sent
  while she worked got "I'm still working on your last message — this
  one's queued…", including the message meant to stop the work; and the
  Stop button didn't work either. Phase 1 proved the mechanism: the
  "queue" was ONE overwriting slot (`@Volatile queuedText`) — a second
  busy-time message silently destroyed the first; a typed "stop" was
  appended as an ordinary message; `requestStop()` only set a flag with
  no thread handle to the running work. Build: a pure stop matcher at
  the head of send; steering (a message on a busy chat joins its turn);
  parallel by default with nine named per-resource exceptions (E1–E9).
- Attempts (fence run table): C (pre-fix) 0 suites ran — production
  uncompilable; F1 run 1 **7,085 PASS / 42 FAIL** (worst honest complete
  run); F1 run 4 7,093 / 41; F2 run 2 6,803 / 16 (PASS delta = suite
  starvation: the workspace reference APK was absent for that run only).
- Battery of record (F3 run 2): 125 suites, **7,148 PASS / 6 FAIL** —
  all 6 expected, none a defect: the 4 exception legs + 2 checks that
  need the final stamped app, which clear at its freeze. Grudge gate
  all CHECKED-PASS/RETIRED; Vc111TurnFixture 48 pins ALL PASS.
- Outcome: **PREPARED** — battery-run tree on vc118-A's frozen tree.
  NOT frozen, NOT delivered; freeze slot follows vc110.

### vc112 / v15.5.23 — steps one at a time + the Linux setup fix — AND THE versionCode COLLISION
- What: the shipped steps still showed a list that faded (owner, on his
  phone: "no list just one at a time fading to the next step"); the
  approved form shows ONE step at a time and leaves the dropdown FOLDED
  at the end. Phase 1 root cause: every step collected into one dropdown
  and the render loop built every not-yet-GONE step with no cap; each
  step's fade clock (450 ms hold + 800 ms fade) started at its own
  completion while its successor was already fully visible — at 100 ms
  between completions ~13 rows were on screen. Fix is display-only
  (a pure seam, `liveStepIndex`). Rider: the Linux setup fix (streamed
  extraction, a `Throwable` setup boundary, deterministic handling of
  the partial tree the proven on-device OOM failure left behind).
- Attempts: the Phase 2 coordinator's log stops after step-5 with
  battery run 2 abandoned after two log lines — no freeze, fence, or
  final report (silent ending). A finisher recovered the lane from
  disk; its first full-battery attempt was killed by a service restart
  mid-compile and relaunched detached to completion.
- Battery of record (finisher run 2): 118 suites, **6,866 PASS / 4 FAIL**
  (exception only); grudge gate 11/11; vc112-steps-check 38/38;
  vc112-linux-setup-check 125/125 (including the child-JVM giant case:
  a 140 MB entry extracted under a 256 MB heap — the exact case that
  killed her on-device setup). Four fixture pins corrected PRE-FREEZE
  at equal strength, reasons in the lane register (G3, N4, N5, L4a).
- THE COLLISION: vc114 shipped BEFORE vc112 (see vc114 entry), so the
  first vc112 delivery (2026-11-20 02:34 EST, code **112**) would NOT
  install over v15.5.22 (code **114**) — Android refuses a lower
  versionCode over a higher one. Owner report 02:37 EST: "It won't let
  me update over top from the last update." PERMANENT RULING from the
  defect: versionCode follows FREEZE/DELIVERY order, never lane number;
  v15.5.23 was re-stamped **115**, and every later verification checks
  the new code EXCEEDS the highest delivered code.
- Outcome: **DELIVERED** as v15.5.23 — first at code 112 (the defective
  delivery above), then re-stamped to code **115** (line of record:
  "v15.5.23 (115, re-stamped from 112)"). Frozen file 417,732,668 B,
  MD5 `13d5fbcbb510969cb8c58dacb888d411` (the code-112 file of record;
  the re-stamped file's MD5 is not in the records sampled).

### vc113 — the relay — REMOVED, never went live
- What: the Nova-to-workshop build relay — he tells Nova in her chat to
  build an app; she sends the commission out her own mail door; the
  workshop builds it; the finished app's link comes back into her chat.
  Design completed on Nova's existing mail door (workshop checks for
  commissions every 15 minutes; mail-paced, not instant). Named
  foundation gap: her mail door had never been switched on on his
  phone — the Settings email verify step (a step only the owner can
  do) was never run.
- Attempts: Phase 1 design completed; the lane was dispatched under the
  2026-11-20 build-everything order to build its machinery only. It
  could not take a real commission without the owner's written
  go-ahead, which was never given.
- Battery: not in the records (no fence or final report exists in the
  lane — only STEERING, INSPECTION-AND-DESIGN, dispositions, and track
  papers).
- Outcome: **REMOVED** (owner order, 2026-11-20) — the lane was stopped
  mid-build, the relay was struck from the line of record, and nothing
  of it ever went live. Its design papers stay in `~/workspace/nova-vc113/`
  as a dead record.

### vc114 / v15.5.22 — the helper handles it (privileged helper expanded; contacts root fix)
- What: the owner ordered the privileged helper expanded to the entire
  phone and her entire framework, built AHEAD of vc112 because his
  contacts were broken that day. Ships: enumerated helper transactions
  6–15 (indices into server-side tables — PERMISSIONS 28 / OPS 8 /
  SETTINGS 7 / PACKAGES 2; no wire string is ever a command;
  DEVICEIDLE_ADD=15 completed in the open as ruling R1), GRANT_WSS
  retired into the permission table, the two-witness NovaPermState,
  and the contacts root fix (W1 wrong-app world named by a pinned
  sentence; W2 op-ignored; W3 the swallowed exception removed).
- Attempts: battery run 1 aborted at the fixture stage; run 2:
  116 suites, **6,699 PASS / 8 FAIL** (the 4 exception legs + 4 real
  failures, each fixed at the root). One build wave (W1's server half)
  was blocked mid-session and re-dispatched as W1b, completing clean.
- Battery of record (run 3): 116 suites, **6,703 PASS / 4 FAIL**
  (exception only); grudge gate 11/11; vc114-helper-check 55/55.
- Outcome: **FROZEN + DELIVERED** 2026-11-20 01:45 EST as v15.5.22,
  **versionCode 114** — 417,732,668 B, MD5 `bd42304d3b60aff196ecf99f5190205f`,
  targetSdk 28, lineage signer. Shipping at code 114 before vc112 is
  what created the vc112 collision above. DEVICE PROOF PENDING at
  delivery: helper start with the new Stage 8; contacts replayed end
  to end; the deviceidle leg read→repair→re-read.

### vc115 — the review stays backstage
- What: the "My review — automatic:" paragraph can no longer render.
  The review pass still runs on every reply — backstage: findings go
  to her journal and to the settled message's record (inert; the render
  path never reads it); a flagged eligible answer gets exactly ONE
  quiet rewrite before display. One coordinator ruling of record: the
  fallback-local landing was EXCLUDED from rewrite eligibility (its
  text is chartered verbatim failure-telling that a prose rewrite must
  not rewrite); its flags are still journalled.
- Battery of record (battery-4): **7,099 PASS / 4 FAIL** (exception
  only); new suite vc115-review-check 32 checks, 0 failures; grudge
  gate all 11 CHECKED-PASS or RETIRED. Two pre-freeze gate corrections,
  reasoned at their pins (fence §5).
- Outcome: **PREPARED** — battery-run tree on vc118-A's frozen tree.
  NOT frozen, NOT delivered; last in the line, freeze slot after vc117.

### vc116 — the cabinet (tiered memory labels, scan-then-read retrieval, session-end self-filing)
- What: her memory/archive/records reorganized as a cabinet — tiered
  labels (L0 ≤120 / L1 ≤600 / L2), scan-then-read retrieval in the
  UNCHANGED lookup order, the demoted label ride (one block ≤2,000
  chars), chatSummaryRead, header-only tool-record scan, and
  session-end self-filing (facts AND decisions, deduped).
- Attempts — the roughest battery road in the era: proof build took
  three builds of the identical tree (overlay/tmpfs filling, an OOM
  kill at kotlinc, two service-restart kills). Battery run #1
  (complete): **7,132 PASS / 7 FAIL lines; 122 ok / 5 failed suites of
  127** — vc73-panelout, vc92-selfrecovery, vc94-branch, vc97-chatsummary,
  vc102-link. Arbitration: one lane copy omission (the base's
  tree/work/ qwen-pins restored verbatim; standalone 219 checks,
  0 failures); two load-starvation falses (standalone ALL PASS); one
  REAL chartered-change collision (chat conversion now files decisions
  too, so the chat legitimately holds 3 memories, not 2 — gate
  correction, pre-freeze); one REAL DEFECT (next line). Battery run #2
  was killed by a service restart at 98 of 127 suites; the lane
  completed the battery from the runner's own lines; an external
  deletion event then removed the compiled app classes and 15 suites
  recorded NoClassDefFoundError falses — after rebuild, all 15 re-ran ok.
- REAL DEFECT found by the battery, fixed at the root: Vc94BranchFixture
  crashed with UninitializedPropertyAccessException (lateinit) at a
  Track C seam.
- Merged results of record: **127 suites, 125 ok / 2 false** —
  vc84-skills-check (a load flake; standalone 134/134 PASS; its
  in-battery false STANDS in the merged results under the
  worst-honest-number rule) and vc102-link-check (the named exception).
  Grudge gate PASS (all 11). Casualty outside the suite table: the
  bare Vc69LegacyFaceFixture passed in run #1 but cannot run now —
  its input, the delivered `~/workspace/Nova-v15.5.24.apk`, was deleted
  in the same external event.
- Outcome: **PREPARED** — proof binary 417,798,281 B, SHA-256
  `14af856bdab6b3f0262fb8f08160fd7e00d23cc74c5fda896afab6a11fcd8ea3`,
  badging vc=117 / vn=15.5.25 (base stamp, unstamped by design).
  NOT frozen, NOT delivered; freeze slot follows vc126 in the order
  recorded in its final report.

### vc117 — repo links (clone + read-only review, verdict without asking)
- What: a repo link sent to Nova is matched by a closed whole-message
  grammar, cloned without asking into her Linux intake (ls-remote
  pre-flight, depth-1 single-branch, 2 GB cap), indexed in her archive,
  and reviewed read-only by a normal turn closing USE IT / TAKE THE
  KNOW / REJECT. Nothing from a clone is ever executed automatically.
  The old metadata-only repo read is deleted entire.
- Battery: run 1 printed **7,137 PASS / 9 FAIL** — the 9 itemised in
  the fence: the 4 exception legs, and 5 others plus a vc97-journal
  timeout, all resolved and re-run green standalone (Charter 48/48,
  vc91 census ALL PASS, vc92 skills ALL PASS, vc97 journal 31/31,
  vc105 fade 69/69, vc106 pivot 62/62). New suite vc117-repo-check
  60/60. Final state: every suite green except the named exception.
  Grudge gate 11/11.
- Outcome: **PREPARED** — battery-run tree on vc118-A's frozen tree.
  NOT frozen, NOT delivered; freeze follows vc116.

### vc118-A / v15.5.25 (freeze code 117) — baked keys, full mail, creator credit, ERNIE start
- What: (1) provider keys baked in at build time so she works on first
  open (build-time env injection; the generated key data is split +
  XOR-masked with a build-random mask and lives under build-out/ only;
  a keyless build fails its own gate); every API-key entry door in
  Settings REMOVED — the only choice surface is Settings › Provider &
  model (two-fold picker). (2) AgentMail verify-only → full read /
  write / draft / send (real server drafts via the Drafts API; tools
  19 → 25). (3) Creator credit "Airon D Thompson" + the de-owner pass.
  (4) She STARTS on ERNIE at first open.
- Attempts: battery run 1 (pre-re-pin tree) 7,088 PASS / 23 FAIL
  (19 chartered-text reds + the 4 exception legs); run 2 (final tree)
  7,110 / 4.
- Battery of record (run 3): 124 suites, **7,110 PASS / 4 FAIL**
  (exception only); grudge gate all 11 CHECKED-PASS or RETIRED.
- The key gate: the tree FROZE 2026-11-20 ~07:17 EST, but the proof
  binary in the tree carried a FIXTURE key and was explicitly NOT to
  be delivered. The deliverable existed only after the parent's secure
  key staging and a rebuild (see key episodes below). The first
  battery run on the baked binary failed for harness reasons (the
  harness's staged copy of the just-built app was missing, plus files
  lost in a deletion window) — not app failures; the copy was staged
  and the full battery re-ran.
- Outcome: **FROZEN + DELIVERED** 2026-11-20 as v15.5.25, **versionCode
  117** — battery on the delivered binary: 7,110 PASS with only the 4
  named exceptions. File size/MD5: not in the records sampled.

### vc118-B — connector platform + eight connectors
- What: a connector platform (door-state tri-state, refresh discipline,
  secret-less PKCE OAuth, one generic setup card, connected-only seat
  inclusion) + five API doors — GitHub (32 ops), Plaid (20 ops, ZERO
  money movement, absence-scan pinned, bring-your-own dev account),
  Spotify (36 ops), Dropbox (21 ops), Zoom (13 ops) — + three
  app-driving doors (Instagram, Facebook, Messenger). Tools 25 → 32;
  Settings tiles 1 → 9; vault slots 6 → 11.
- Attempts: four battery runs — the environment killed long runs
  repeatedly under parallel-lane contention; each run's numbers stand
  as they fell: run 3 (107 of 131 suites before the kill) 6,141 PASS /
  14 FAIL; completion run 1,478 / 6; INT-6 re-run 373 / 3; Vc108 final
  run ALL PASS (113 checks).
- Final verdict: every one of the 131 suites + every direct fixture
  holds a GREEN verdict on the final tree, except vc102-link-check
  (4 FAILs, the named exception). No other reds, no NOT-RUN items.
- Outcome: **PREPARED** — battery-run tree (`tree-b/`) on vc118-A's
  frozen tree. NOT frozen, NOT stamped; its freeze slot is after vc125.

### vc119–vc123
- Not in the records. No lane directories, charters, fences, or daily-log
  entries exist for vc119, vc120, vc121, vc122, or vc123 in this era.
  The line jumps from vc118 to vc124/vc125 (lanes chartered from side
  chats); later numbers (vc126+) belong to the next era.

### vc124 / v15.5.26 (freeze code 118) — the APK kit in her Linux (+ the SDK merge)
- What: packaging tools inside her Linux so she builds installable APKs
  for OTHER apps she writes (plain Kotlin/Java + XML; a separate
  per-app key in her Linux home, which survives payload updates; her
  own package name hard-refused; Nova herself is never built on the
  phone). Owner's pre-freeze addition (2026-11-20 08:10 EST): the ARM64
  Android SDK merged in — build-tools 37.0.0 (statically linked ARM64
  aapt/aapt2/zipalign; 37.0.0 d8/apksigner jars), adb + fastboot, the
  API 35 platform jar beside API 34, script selects the platform jar
  by the project's targetSdk; kotlinc 2.2.21 unchanged. Payload delta
  +41,102,839 B by measurement. Compose is out of v1 (named refusal;
  designed as v2). Also found in-lane: her shipped Linux payload
  contains no npm/npx despite her documents claiming "Node.js and npm".
- Attempts: Phase 2 closed PARTIAL (all six tracks complete; freeze
  staged behind vc118-A). The freeze coordinator ended silently at
  ~08:22 EST with no completion report; a finisher recovered the lane
  from disk. The rebuild window was hostile: a shared-VM disk quota
  and memory contention killed five build attempts, and three large
  files vanished unexplained, including the v6 payload — the freeze
  closed on a verified reconstruction (payload v7: 532,059,729 B,
  SHA-256 `8b8f70c6623d7cf4c921df5b8a35e2b57ac38e964ce0f5d5cfe031d62f22d625`,
  verified 152/152 SHA-identical to the pre-loss manifest per the
  lane's incident record). The freeze battery's one red leg at fr6 was
  a FIXTURE defect (the landing seam pins looked up unmangled Kotlin
  names), completed at its root by the finisher. Under the lane-close
  sweep rule the coordinator purged ≈50.6 GB of regenerable scratch
  from five CLOSED delivered lanes (vc107/vc108/vc109/vc112/vc114)
  after build runs 1–2 died at packaging on account disk quota (the
  volume had 45 GB free).
- Battery of record (one unbroken run, final tree + proof binary):
  **zero failed checks in the entire battery** — vc107-linux-check
  163/0/0; vc124-apk-check 48 passed / 0 failed / 8 NOT-RUN; vc108
  ALL PASS (111); vc124-docs-gate 6/0 with 2 waiting (adjudicated);
  vc124-tool-proofs 5/0 with 4 not-run (STAND-IN tier); vc124-host-e2e
  4/0. Stated unsmoothed in the fence: the battery script's own
  headline reads RED, because the apk-check fixture exits 1 whenever
  not-run exceeds zero — on a tally of 48/0/0. The 8 NOT-RUN legs are
  delegated by name to their covering harnesses, which ran in the same
  battery; four of them are AArch64-execution legs this VM cannot
  perform and ride DEVICE PROOF PENDING.
- Outcome: **FROZEN** 2026-11-20 as **versionCode 118 / v15.5.26** —
  proof binary 576,854,153 B, SHA-256
  `1a6fc4a67255381844a0737b3d1d9362704f68bf2b473e9ed19dba9c6a7e9556`.
  The DELIVERABLE binary does not exist: held at the KEY GATE (the
  parent stages the real key, then rebuild + battery + verify +
  deliver). DEVICE PROOF PENDING (the Nova Counter legs + the AArch64
  legs).

### vc125 / v15.5.27 (freeze code 119) — she carries her source, for failure diagnosis
- What: Nova ships with her complete app source inside her
  (`assets/nova-source.zip`, generated by build.sh from the frozen
  tree), readable/searchable/quotable at runtime and wired into her
  debugging loop — a failure maps to the failing system's real source.
  Carriage + consultation only: no lineage signer, no generated
  baked-key data (mechanism code only; scan gate fails the freeze),
  no build outputs; NOT self-rebuild. The readability flag (source
  inside an APK is readable by anyone holding the file) was stated
  once and accepted by the owner. This build also corrects the record
  on the 2026-11-18 "verified" self-knowledge claims: the parent
  checked the shipped v15.5.24 binary at code-text level — 0 .kt/.java
  files in the APK; her 37 documents were 2,666 lines with 0 lines of
  code — description-level only until this build.
- Bundle of record: 218 entries (154 source files, 62 resource XML,
  the manifest, a generated INDEX), 4,966,230 B raw → 1,438,725 B
  zipped; pin `5a264be1…` in the generated NovaSourcePin (never a tree
  file). Scan gates G1–G4 ALL PASS (6 false positives carried as named
  shape-keyed exemptions in the checked-in gate input; planted
  negatives proven caught).
- Battery (worst honest): parity **125 recorded suites / 123 ok**;
  7,167 PASS lines in the run log; grudge gate all 11 CHECKED-PASS or
  RETIRED. Named exceptions: vc102-link-check — exactly 4 FAILs (the
  standing exception); vc78-removal-check — died with OutOfMemoryError
  in the full run (it loads the whole 532 MB payload asset into heap
  strings; a harness capacity limit, not a shipped-code defect),
  standalone rerun at -Xmx3g, assertions unchanged: ALL PASS (53 PASS
  lines) — both numbers stand; SelfHealFixture — 1 FAIL in the full
  run, corrected pre-freeze as CORRECTION 7 at the pin, standalone
  rerun ALL PASS. The vc125 gates battery: ALL 7 GATES PASS (source
  fixture 52/52; the diagnosis walk produced a verified verbatim
  citation). Six gate-expectation corrections total, all pre-freeze
  with reasons.
- Outcome: **FROZEN** 2026-11-20 ~19:15 EST as **versionCode 119 /
  v15.5.27** — proof binary 578,296,013 B, SHA-256
  `dcc212d1d6cc192e0215598b0c6ed6c8dd94e3e7fa47ada646858c562b6f4d25`,
  lineage signer, vc124's v7 payload pin untouched inside. The
  DELIVERABLE does not exist: held at the same KEY GATE as vc124.
  DEVICE PROOF PENDING (the design's 3 legs).

---

## PC IDE — the FIX line and the whole-app deliveries (2026-11-17 → 2026-11-19)

### Base freeze (2026-11-17)
- The IDE S2–S9 build froze green on disk (stage reports S2…S9 in
  `~/workspace/nova-ide-pc/reports/`): full battery GREEN with no reds;
  P4 learning gates PASS as named freeze gates. The installer was
  DELIVERED 2026-11-17 09:53 EST: **300 checks / 0 failures**, both
  learning gates passing, all 139 files the installer expects present
  with matching hashes. Live proofs (her real terminal, the 9B brain
  serving, pairing with his phone) named as provable only on his PC.
- The IDE source error sweep (2026-11-19, over the hash-pinned tree of
  record): **103 findings — 10 BLOCKER / 37 MAJOR / 37 MINOR / 19 NOTE**.
  Headline blocker: the tree installer's `param()` binding is broken —
  an executable statement at Install-Core-IDE.ps1:1 precedes `param()`
  at line 29 (the same defect class as FIX4/FIX5 below).
- The IDE capability sweep (2026-11-19): `NOVA-IDE-CAPABILITIES.md`,
  75,362 B, MD5 `7a9a11d5c4f463645dfc8918a8edea19` — 130 entries, each
  with exactly one disposition (CARRIES OVER 90 / COMPUTER FORM 5 /
  remainder excluded or noted; the full split beyond those two counts
  is truncated in the daily log — not in the records sampled in full).

### FIX1 (v1.0.1) — DELIVERED 2026-11-17
- Battery **357 PASS / 0 FAIL**, no carve-outs. Fixed the shipped IDE's
  panel FAIL items (PC brain wired for real, vault can no longer break
  her keys, Monitor picture road, model pick sync, caller starts as
  shipped; fake Mac chrome removed).
- Its panel review then returned FAIL 4/10 (better than the base's
  7/10): the brain still could not complete its run — nothing delivered
  the local server program itself; IDE and engine kept models in two
  different stores (a restart would re-download gigabytes); the offline
  trigger watched the wrong signal. Those findings chartered FIX2.

### FIX2 — DELIVERED 2026-11-17
- Battery green, no carve-outs (exact PASS count: not in the records
  sampled). Answers the FIX1 panel: the local server program is
  provisioned like the models; one shared model store; the offline
  trigger watches cloud reachability. The WireGuard tunnel remained
  unbuilt on the PC side in FIX2. Its panel review returned PASS WITH
  FINDINGS — all ten, zero blockers; six smaller findings (mostly stale
  documents; one real defect — two writers with no lock in the shared
  model store; the zip extractor never fed the real 25 MB runtime
  file) folded into FIX3.

### FIX3 (v1.0.3) — DELIVERED 2026-11-17
- **383 checks / 0 failures**; 6,380,287 B, MD5 `48c2b59b…` (truncated
  in the log). Carries the PC WireGuard endpoint folded in (the tunnel
  gained its PC end; the PC tunnel machinery itself passed 71/71 gates
  in its own run), the stream fix so the phone can reach the PC over
  the tunnel, the extractor proven on the real 25 MB runtime file, and
  the model store's two-writer lock. Gate G-9 (live phone↔PC tunnel
  handshake) remained unproven on his machines.
- Named residual that became a blocker: FIX3 still pins node-pty at
  exactly 1.0.0, which failed to compile on his PC — he was told NOT
  to rerun the FIX3 installer, because it could overwrite the
  dependency fix his PC already carries. FIX3's panel returned PASS
  WITH FINDINGS (all ten, zero blockers in the package itself) but
  moved node-pty to its block-list; all of it became FIX4.

### FIX4 — installed on his PC; stopped during dependency setup
- Device evidence: FIX4 copied the files into NovaCLI but stopped
  during dependency setup with an EPERM lock (npm could not remove
  conpty.node because a terminal smoke-test process was still holding
  it open); `app\node_modules` was incomplete, there was no Electron
  executable; the working terminal component was preserved in the
  backup at `.nova-preserved\node-pty`; his data was reported safe.
- FIX4's panel review returned PASS WITH FINDINGS on all ten (the
  node-pty 1.1.0 fix verified closed first-hand by five reviewers);
  its non-blocking findings folded into FIX5.
- FIX4 carries the launch defect below — he was told not to rerun it.

### FIX5 (v1.0.5) — DELIVERED 2026-11-17, never the install of record
- 6,722,102 B, MD5 `47cc38bfff25a776bd8894e50f1b3119`; battery **403/0**
  (FIX4's 391 + 12). Answered FIX4's panel block-list.
- Its panel review came back **FAIL on all ten** — the first unanimous
  fail on the PC line — decided by the installer launch defect: the
  script's first line runs a command and its `param` block sits at
  line 45, while PowerShell demands the param block be first, so the
  script cannot launch at all. (FIX4 carries the same defect.)
- The same panel caught a live tunnel-key arbitration issue (fact
  level, no values): the phone re-sends its key on every reconnect and
  the PC stamps it fresh each time, so a hand-pasted key can be
  silently overridden by the older one on the next reconnect.

### FIX6 (v1.0.6) — BUILT + FROZEN, HELD, never delivered
- 6,731,346 B, MD5 `45a3bf8fab655e7dbf077f159326b2ca`; battery **418/0**.
  Real fixes: param-first + the security-module import, lock
  pre-flight, vault-crypto single-sourcing — all carried forward into
  FIX7/FIX8. Its upload did not complete (the approval card timed out,
  nothing was sent); the parent then held it deliberately once the
  FIX5 panel's wider list arrived.
- Durable lesson recorded in-lane: a real PowerShell Parser.ParseFile
  run reports ZERO parse errors on the broken FIX5 installer, because
  the misplaced `param(...)` parses as a command invocation — a .ps1
  gate's teeth are AST assertions (paramBlock present /
  paramAsCommand = 0), which reject the FIX5 file and pass FIX6+.

### FIX7 (v1.0.7) — DELIVERED 2026-11-17, superseded before ever being installed
- 6,746,051 B, MD5 `5a50247fb8333e46838073d5219afb92`; battery **440/0**.
- Its panel returned PASS WITH FINDINGS 8/10, with two FAILs aimed at
  one soft spot: the key memory FIX7 added remembers only the last key
  seen, so with his two phones, a second phone connecting after a key
  paste for the first can let the first phone's next reconnect earn a
  fresh stamp and quietly take the peer back — the pasted key loses.
  Companion findings: the upgrade path for old pastes invented a
  "just now" timestamp; the backup step could delete the good preserved
  terminal component before its replacement was proven.

### FIX8 (v1.0.8) — DELIVERED 2026-11-17; the install of record for his PC
- 6,757,331 B, MD5 `ac089ccc…` (truncated in the log). Brings per-key
  tunnel memory (his two phones no longer interfere), a backup that
  cannot destroy the preserved terminal component, and hash coverage
  of the whole launch chain. A key pasted under an older version
  yields once to the first phone arrival after the upgrade, so
  re-paste to overrule.
- Its panel returned PASS WITH FINDINGS — all ten — the strongest
  verdict the PC line earned; both reviewers who failed FIX7 closed
  their own blockers against the shipped bytes. Panel steer, accepted:
  STOP BUILDING AND HOLD THE SITTING — no FIX9 until device evidence
  exists. (The sitting — close Nova + her terminal, install FIX8 over
  the half-installed FIX4, pair/connect/Set up with both phones — had
  not produced device evidence in these records.)
- Superseded FIX7, which was never installed.

### FIX9 — BUILT, NOT FROZEN; the lane then closed on the workshop side
- Built in parallel with the v15.3.7/v15.3.8 phone builds (link and
  tunnel machinery). Final checks passed **383 to 0 where they ran**,
  but the longest final check was killed three times by memory
  starvation on the crowded machine; it needed one full final run in
  a quiet window. Verdict of record: "PC IDE FIX9 is built but NOT
  frozen — do not install it yet; FIX8 is never to be installed (FIX9
  replaces it)."
- Superseding disposition (2026-11-18): the workshop builds and
  delivers no PC builds — the owner covers the PC build himself; the
  PC build lane (including the FIX9 finishing run) is closed on the
  workshop side. FIX9's charter list itself had already been declared
  moot unless device evidence or the owner's word revived items from
  it (the review panel was stood down permanently the same morning).

### PC IDE whole app — vc105 steps-form build (2026-11-19)
- First application of the owner's whole-app rule for the IDE ("don't
  give me updates, just give me the whole app with the update inside"):
  **DELIVERED** 2026-11-19 19:31 EST — Nova-IDE-vc105.zip, 950,339 B,
  MD5 `cce0747d4a81bc15af22a16f2ad7190f`; verified from the archive:
  175 entries; manifest census **138/138**; the lane's gate ran 16/16
  PASS on the work tree, on the assembled dist/, and on the extracted
  archive; the original IDE tree re-verified 392/392 unmodified. One
  named check failure inside the lane's fence: a `check.cjs` run at
  **11 PASS / 1 FAIL** — the single failure's cause is stated in the
  fence beyond the sampled span; not in the records sampled in full.

---

## KEY / TOKEN EPISODES (fact level only — no credential values anywhere)

1. **AgentMail key (2026-11-18).** The owner entered his AgentMail API
   key through the secure connector page; the value never passed
   through chat and is not recorded. First real calls verified the
   connection (one inbox, already receiving mail). Correction of
   record: the inbox ID the owner supplied returned not-found under
   the connected key — it was NOT that account's inbox; the verified
   inbox was used and the vc74 lane was told to charter against it.
2. **OpenAI key rejected on device (2026-11-19).** The owner's OpenAI
   key on his phone was being rejected (invalid_api_key); phone Nova
   fell back to her local brain and heavy work queued for full power.
   The fix offered: re-paste the key to her in chat (she saves it to
   her secure store) or enter it in Settings › Secure credentials.
   No resolution is recorded in these dates.
3. **Hidden privileged shell found in shipped v15.5.1 (2026-11-18).**
   A hidden-code sweep found a complete privileged shell compiled into
   the installed build (Shizuku + wireless-debugging/ADB reach), named
   nowhere in the build record or her rulebook. Fact recorded in the
   sweep: it appeared asleep (nothing called it, no connection
   attempted) and carried **no secret keys baked in**. Removal at the
   root was ordered into the next build, with a standing sweep check.
4. **GitHub token pasted in chat (2026-11-20 06:09 EST).** A GitHub
   token was pasted with the order to bake it into Nova's files. The
   value was NOT recorded, NOT used, NOT stored, and NOT passed to any
   lane; it was treated as exposed/burned on sight, and the owner was
   told to revoke it. The flag stated with the refusal: a token baked
   into a shipped APK is extractable and acts as him on his repos.
5. **Dedicated OpenRouter key — the vc118-A bake (2026-11-20).** The
   owner pasted his dedicated OpenRouter key in chat for the bake; the
   value is recorded nowhere. It was verified live before the bake and
   matched the dedicated capped key of record ($100 cap; $0.33 spent
   at the check in the daily log; the long-term record gives $0.33241195
   spent at last check). An uncapped, unused key he pasted first was
   refused and NOT baked. In the baked binary the key is sealed in
   masked pieces and a search of the built file for the key finds
   nothing. The first bake launch failed instantly ("Permission
   denied" — the script was not executable in that invocation) and was
   relaunched via bash with the key in the exec environment only.
   Standing rule from the episode: the same dedicated key is used for
   every bake in the line, retrieved from the owner's own message at
   bake time, never written into any file, memory, or log, and
   verified live before each bake.
6. **Fixture keys in proof binaries (vc118-A / vc124 / vc125).** Each
   frozen proof binary carries a clearly-fake fixture key of record
   (e.g. vc110's lane used an env-only fixture value, never written to
   its tree; build.sh's own key-leak scan passed on every run). The
   deliverable binary in each case waits on the parent's secure
   staging of the real key — never a dummy-key or keyless shipment;
   build.sh's baked-key gate fails closed without a key in the
   environment.
7. **PC tunnel-key arbitration (FIX5 → FIX8).** See the FIX5/FIX7/FIX8
   entries: the phone re-sending its key on every reconnect could
   silently override a hand-pasted key (FIX5 panel); FIX7's
   last-key-only memory let one phone's reconnect take the peer back
   from the other phone's paste; FIX8's per-key memory closed it,
   with one named legacy-yield: a key pasted under an older version
   yields once to the first phone arrival after the upgrade.

---

## PURE DEBUGGING EPISODES (symptom → cause → fix/rule)

1. **Emergency builder never turns ready (v15.3.3–v15.3.5, four
   consecutive on-device failures).** Symptom: Settings › Emergency
   builder › Build the sample app stays DOWN. Causes, layer by layer:
   execve refused (Android W^X); termux-exec/linker routes died on an
   argv construction fault (`expected absolute path: "-version"`);
   the proot route could not find the JDK inside the rootfs; and a
   binary-analysis pass found the builder's core library needs two
   helper libraries that are not in the app at all, so it physically
   cannot load. The vc72 JNI route (a 10 KB in-APK launcher dlopens
   the downloaded JDK's libjvm in-process) passed its host simulation
   21/21 to a signed sample APK and STILL failed on device. Disposition:
   the owner ordered the emergency builder OUT and the Termux route IN
   (vc73); the line later closed the whole question with the inside
   Linux at targetSdk 28 (vc95 Nova AI proof, then vc107). Rule kept:
   host simulation passing is not device proof; his phone report is
   the final gate.
2. **vc70 warm-build failure after the library fix.** Symptom: proot
   now loads and runs on his phone, but inside the guest system Java
   cannot be found. Cause: the guest was handed the phone's outside
   address for Java and the guest has no PATH set; the host test had
   passed because it ran where those addresses exist. Gate G-1 stayed
   open; the builder stayed DOWN.
3. **Tab glow stuck on the first tab (three rounds).** Symptom: the
   side-panel glow never follows the selected tab. Round 1: the vc88
   fix did not take on device. Round 2 (vc93, root cause found): in
   the docked panel, tab rows render under a render-once flag whose
   only invalidation input was dock visibility — the selected tab was
   never an input, so the active treatment stayed on the
   first-rendered row; a cancellable 280 ms animation settle made it
   intermittent under rapid switching. The battery was green while
   the device was wrong because no fixture could see a rendered row.
   Round 3: the owner confirmed on v15.5.7 (installed, version read
   back) that the glow STILL did not follow — vc96's verdict: the
   dock is visible only while the live screen is "chat" and the panel
   derived its tab from that screen, so vc93's comparison could never
   fire; fixed by reading the actually selected tab. Device proof
   pending for the vc96 fix in these records.
4. **Scroll never stays at the bottom (vc94 Order 7 → vc96 Defect A).**
   Symptom on v15.5.7 (confirmed installed): messages don't stay
   pinned at the bottom despite the shipped bottom-pinned scroll.
   Cause: vc94's settle predicate died on the first plateau while her
   message grows in place for up to ~5 s, and the dock's 280 ms height
   animation shrank the view unpinned. Fix: following as a standing
   state — persistent layout listeners re-pin on ANY height change
   while following, no cap/window.
5. **Counted-crash loop / app kicking him out (vc94 Defect 3, raised).**
   Symptom: repeated "did not shut down cleanly" counts (13 times
   inside 10 minutes in one report), safe-recovery restores, Samsung
   Device Care flagging "Nova is crashing frequently", and finally
   the app kicking him out both on open and while using her. Cause
   (code-verified): the crash-loop detector counts a start "unclean"
   whenever the previous run's marker still says "running", and the
   clean-exit mark is written only from one specific door
   (Activity.onDestroy) that Android does not promise to use — an
   install itself kills the app without that door, so installing then
   opening/closing a few times stacks three "unclean" starts in ten
   minutes with no real crash at all. The detector cannot tell a
   crash from a normal close.
6. **Self-heal restoring over a healthy file (MANIFEST_MISMATCH).**
   Symptom: her self-heal reported a checksum mismatch on her state
   file and restored from backup — repeatedly, in ordinary use.
   Cause (vc96 code check, correcting an earlier assurance that it
   could not happen): one repair path restored without the guard the
   other path has, and a repair pass could read a file mid-save and
   mistake it for damage; her own normal writes may have tripped it.
   Fix in v15.5.9: one shared rule for when a restore is allowed, and
   a file is read twice, settled, before anything touches it.
7. **Self-watch flood.** Symptom: the chat flooded with repeated
   OCCLUDING_OVERLAY posts, one per message. Cause (code-verified in
   the shipped tree): one Fault is emitted per (overlay × message)
   pair and each becomes its own chat post — one defect, six-plus
   identical posts. Fix chartered in vc94: report each distinct
   defect once, with the count, once when it clears, silent while
   nothing changes.
8. **Floating logo occluding messages.** Symptom: the floating logo's
   overlay bounds measured 550×550 px (half the screen width),
   intersecting message after message. Cause: the overlay box was
   vastly larger than the mark. Owner's settled correction: messages
   going underneath the logo is INTENDED — the fix is size only (the
   mark shrinks to avatar size, ~40dp class; box == mark), not
   layout clearance. A pre-freeze implementation conflict (a landed
   viewport-reserve disposition contradicting that order) was caught
   and steered out before freeze.
9. **Model catalogue counts disagree (vc94 Defect 4).** Symptom: the
   Gemini section header read "65 catalogued · 28 for chat" while the
   page's own probe line said "65 returned, 50 can chat", and
   OpenRouter showed "list refreshed (480 models)" with none of the
   480 in view. Cause (code-verified suspects in the picker): one
   MAX_ROWS=200 cap shared across ALL provider groups, and a chat
   classification that disagreed with the probe. Owner's fix order:
   one "can chat" classification driven by what the key/provider
   actually returns; no silent caps; shut-down models shown as shut down.
10. **Queue prison + dead Stop button (→ vc111).** See the vc111
    entry: one overwriting queue slot; a typed stop delivered later
    as a fresh turn about the word "stop"; the stop flag had no
    thread handle to act on; the button itself existed only when the
    input field was empty.
11. **Steps rendering as a stacking list (→ vc112).** See the vc112
    entry: no cap on not-yet-GONE steps; per-step fade clocks
    overlapping successors (~13 rows visible at 100 ms spacing).
12. **Terminal command line invisible (→ vc104).** Symptom: the
    terminal panel opens with no input line anywhere. Cause:
    summoning the terminal forces landscape, where fit() capped the
    dock at ~64–97dp while the panel's fixed rows total ~151dp — the
    weighted output collapsed to 0 and the input row clipped below
    the dock's edge; BOTTOM_MIN=120 was itself below the rows' total
    and was never re-derived after vc70/vc93 grew them. Fix:
    BOTTOM_USABLE_MIN_DP=200; fit() floors an open dock at the usable
    minimum; persisted small sizes heal.
13. **Bluetooth toggle fails on device (→ vc103).** Symptom: "turn
    Bluetooth off" ran the tile route (3 bounded attempts, state
    re-read before each tap) and the Settings route; the state still
    read ON; she stopped and reported with evidence. Disposition: the
    stopping/honesty/re-read behaviour was ruled CORRECT and not to
    be weakened; the fix was a different road entirely — her own
    direct route at system-service level (vc103).
14. **Termux permission pop-up never appears (vc102 Scope B).**
    Symptom: the builder status flow promises she is raising the
    pop-up "now — tap Allow when it appears"; no pop-up ever appears
    and the flow loops the same promise. Diagnosis from the tree: the
    request path is correctly built (manifest declaration, queries
    entry, request wired to the flow) — and the device verdict
    (v15.5.17 screenshot, 2026-11-19 19:36 EST) proved the UNDEFINED
    branch: his installed Termux build does not define the RUN_COMMAND
    permission at all, so there is no door to ask through and no
    Settings listing to grant. (The permission also does not appear
    anywhere in Samsung Settings — it exists only via a pop-up the
    app itself requests.) Real cures named: a Termux build that
    offers the permission, or Nova AI / the inside builder, which
    never needs it.
15. **"null" thinking.** The full audit of shipped v15.5.4 (58
    findings: 6 Blockers, 18 Majors, 16 Minors, 6 Nits, + 12 dead-code
    findings carrying 399,439 proven dead bytes) root-caused the
    "null" thinking text: JSON-null reasoning content was becoming
    the literal string "null".
16. **The turn loop with no wall-stop (vc92 charter).** Code check of
    the shipped tree: the turn loop runs `while (rounds < 8)` (8
    rounds / 300 s) and its canned stop line is "I went back and forth
    with my tools too many times…" — there is NO wall-stop inside it:
    a blocked tool result feeds back and she retries until rounds
    exhaust, and each round can open its own thinking episode (the
    tab pile-up in his screenshots). Also from the same window: the
    nine defect screenshots he sent were taken on v15.5.2 — the build
    already on his phone — not on the newer builds, so vc92 was
    ordered to verify EACH defect against the current base first and
    record already-dead-verified instead of re-fixing blindly.
17. **vc92 battery red on stale expectations.** The finisher's full
    battery came back red on about a dozen checks — nearly all of
    them old test expectations still looking for things the owner had
    ordered removed (the in-chat call, the logo glow, the
    self-knowledge bundle). Disposition: a second finisher cleared
    them the proper way, every correction named with its reason;
    nothing ships unless the whole battery goes green. (vc92 then
    froze green: 4,859 PASS / 0 FAIL, and v15.5.5 was delivered.)
18. **PC installer cannot launch (FIX4/FIX5).** Symptom: the
    installer script cannot launch at all. Cause: the script's first
    line runs a command and its `param` block sits at line 45;
    PowerShell demands the param block be first. Gate lesson: parse
    errors do NOT catch it (the misplaced param parses as a command
    invocation) — AST assertions are the teeth. The same defect class
    was found again in the IDE tree installer by the 2026-11-19
    source sweep (executable statement at line 1, `param()` at line 29).
19. **FIX4 EPERM lock.** Symptom: dependency setup stopped with an
    EPERM lock. Cause: npm could not remove conpty.node because a
    terminal smoke-test process was still holding it open. Standing
    sitting guidance from the episode: close Nova + her terminal
    first, then install (the install copies files before its lock
    check, so a running Nova can trip it).
20. **FIX9's longest check killed three times.** Symptom: the final
    check never completed. Cause: memory starvation on the crowded
    shared machine — not a code failure. Disposition: one full final
    run in a quiet window was required; the lane closed on the
    workshop side before that run is recorded.
21. **vc116 battery finds a real crash.** Vc94BranchFixture crashed
    with UninitializedPropertyAccessException (a lateinit seam) — a
    real defect in the cabinet lane's Track C seam, found by the
    battery and fixed at the root (see vc116 entry). The same battery
    arbitrated a real chartered-change collision (chat conversion
    filing decisions changed a memory count a gate pinned at 2 → 3;
    gate corrected pre-freeze with the reason at the pin).
22. **vc124 freeze battery's one red leg.** Cause: a fixture defect —
    the landing seam-value pins looked up unmangled Kotlin names; the
    seams exist under their mangled names. Fixed at the fixture; no
    gate edited, no expectation lowered.
23. **Build-environment casualties (era-wide pattern).** Service
    restarts in the VM reap ALL processes, including detached ones;
    kotlinc OOM-kills under multi-lane memory pressure; an account
    disk quota killed vc124's packaging runs with 45 GB free on the
    volume; files vanished in deletion windows (vc110's proof APK,
    vc116's compiled classes and the delivered v15.5.24 reference
    APK, vc124's v6 payload, three large vc124 files). Standing
    responses recorded: safeguard copies of proof binaries, snapshot
    at every step, the report-to-disk rule (three coordinators ended
    silently in this era — vc94's first coordinator, vc112's, and
    vc124's freeze coordinator — each recovered from disk by a
    finisher, none taken as success).

---

## CONTRADICTIONS / TENSIONS BETWEEN RECORDS

1. **Two builds recorded as v15.5.26 with code 118.** vc124 froze as
   vc=118 / vn=15.5.26 (its fence, 2026-11-20), and the long-term
   record ALSO carries a later build (vc128, outside this era)
   "FROZEN + DELIVERED as v15.5.26 (code 118)" — a version-and-code
   collision the alignment record itself flags as unresolved. The
   vc125 fence's freeze-time survey states the opposite for its
   moment: "vc128 stands prepared unstamped" and 118 (vc124) was the
   highest frozen code. Both records stand as written; the collision
   is real in the records.
2. **vc112 vs vc114 file size.** The vc112 frozen file and the vc114
   delivered file are both recorded at exactly 417,732,668 B with
   different MD5s and different trees (vc112 descends from vc114).
   Recorded as written in both lanes' reports; not explained in
   either record.
3. **vc109's version name.** Chartered as v15.5.22 (2026-11-19 log),
   listed in the 2026-11-20 early build line as v15.5.23 (picture
   making), and frozen as v15.5.24 / code 116. The shifts are each
   documented as owner-ordered sequence changes, but a reader of any
   single record gets a different name for the same lane.
4. **vc117 battery headline.** The 2026-11-20 log summary says
   "7,137 checks passing with only the 4 exception legs failing";
   the lane's own final report records run 1 as 7,137 PASS / **9**
   FAIL, with the other 5 (plus a journal timeout) resolved by
   standalone green re-runs. The summary is the final state; the
   fence number is the worst honest run. Both are kept above.
5. **vc116 battery headline.** Its final report's summary line reads
   "125 ok / 2 false"; the fence's run #1 was 122 ok / 5 failed, and
   the merged-of-record figure depends on completion-harness and
   re-run entries after a service-restart kill and a deletion event.
   The merged figure is the lane's stated result; the run-1 figure
   is the worst complete single run. Both are kept above.
6. **Highest-delivered-code statements.** vc124's fence (freeze time)
   records the highest DELIVERED code as 115 (vc112 re-stamped);
   vc109's final report records its own code 116 as exceeding "the
   highest delivered code, 115" while itself being only FROZEN, not
   delivered; the line of record lists codes 87–116 as delivered.
   The three records are reconcilable only if vc109's delivery
   happened after its final report was written — that delivery is
   not in the records sampled.
