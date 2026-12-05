# Era B extraction — vc95 (Nova AI) and vc100–vc109

Scope and method

- Primary verification: the lane records on disk for each lane
  (`FENCE-RECORD*.md`, `FINAL-REPORT.md`, `FULL-BUILD-REPORT.md`,
  `PROOF-REPORT.md` where present) under `~/workspace/nova-vc95/`
  (track-b) and `~/workspace/nova-vc100/` … `~/workspace/nova-vc109/`,
  plus the per-lane build reports in
  `~/workspace/goals/nova-app-build/files/BUILD-REPORT-VC*.md`.
- Daily logs read as instructed: `~/memory/2026-11-14.md`,
  `~/memory/2026-11-15.md`, `~/memory/2026-11-16.md`. Finding of
  record: those three files contain **no entries for vc95 or
  vc100–vc109 at all** — they cover the v12/v13/v14 line, PC builds,
  and (in the 2026-11-16 file's later flushes) vc90–vc93. The
  delivery confirmations for this era are in the 2026-11-19 /
  2026-11-20 daily logs; where an entry below says DELIVERED, the
  date and time are from those logs, and the lane fence itself
  uniformly says "FROZEN — not uploaded; the parent verifies from
  the binary and delivers."
- Worst-honest rule applied throughout: where two battery runs
  differ, the worse number is given first in the attempts line and
  the battery-of-record number is labelled as such.
- Common to every file in this era unless an entry says otherwise:
  package `com.nova.agent`, minSdk 26, lineage signer certificate
  SHA-256 `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6`,
  verified from the shipped binary by the coordinator.
- "DEVICE PROOF PENDING" was the standing status at every fence in
  this era: fixture/code-level proof only, the owner's phone the
  final gate. It is not repeated in full under every entry.

---

## vc95 — Nova AI v15.5.8 (a separate app with her own Linux inside)

- **What it was:** A SEPARATE app, package `com.nova.ai`, label
  "Nova AI", installing beside Nova (Nova's own line untouched).
  Owner orders 2026-11-19 08:43–09:11 EST: Way 2 only — build at
  targetSdk 28 (the level Termux ships at) with a Termux-style
  Linux inside her as her ONLY builder engine; the old
  Termux-bridge builder out entire; a carry-over door importing
  her memory/chats from the current Nova's exported backup file,
  verified whole before applying, bad/foreign files refused
  plainly. Base of record changed in-lane (see Contradictions):
  chartered on the frozen vc93 tree, actually built on the
  v15.5.7 source (the frozen vc94 tree's sources, copied read-only;
  1,584 files in the staging verification per STEERING.md).
- **Proof stage first:** proof APK `NovaAI-15.5.8-proof.apk`,
  29,966,982 B, MD5 `1506c3514446b8c3b47801ab92e6701c`, SHA-256
  `4c17ee846f3346e73245bfb265cc8a5230af081ee9e206b183fa77c5a631dcaf`,
  versionCode 95 / versionName 15.5.8-proof, targetSdk 28.
  Payload: 20 packages, SHA-256-verified 20/20 against the
  official Termux repo index; SONAME census PASS (174 ELFs).
  DEVICE PROOF PASSED 2026-11-19 09:11 EST (owner screenshot,
  A16): busybox `uname -a` exit 0, busybox shell exit 0,
  `python3 --version` → Python 3.14.10 exit 0, python stdlib
  exercise exit 0 (OpenSSL 3.6.5, sqlite 3.54.1), all from inside
  `/data/user/0/com.nova.ai/files/linuxproof/`. That proof ungated
  the full build.
- **Attempts:** 4 builds. Build 1 failed the badging gate
  (relative component names would have resolved under
  `com.nova.ai` to nothing — fixed at root with fully qualified
  names). Build 2 failed at aapt2 (a manifest comment placed
  inside an element, invalid XML — moved). Build 3: the new
  payload gate died silently under `set -e` on a two-line
  constant — gate repaired to fail loudly. Build 4 is the build
  of record (BUILD OK, payload-hash gate + negative census PASS).
  Payload iterations: v1 20 packages; v2 70 packages verified
  70/70 with census FAIL on `libmount.so` / `bin/lsns` only; v3
  72 packages, census PASS.
  Battery run 1: **4,992 PASS / 13 FAIL**. Battery run 2 (of
  record): **5,010 PASS / 0 FAIL**.
- **PASS numbers of record:** Battery of record (run 2):
  89 suites, 89 ok, 0 failed; **5,010 PASS / 0 FAIL**; grudge gate
  11/11 CHECKED-PASS or RETIRED. New suites: vc95-linux-check
  (120 checks), vc95-carryover-check (27), vc95-removal-census
  (21 + APK legs). Payload dependency census: PASS — 868 ELFs,
  51 distinct DT_NEEDED, 0 unresolved; packages SHA-256-verified
  72/72; payload zip `assets/linux-payload.zip` 236,528,030 B,
  SHA-256 `409cad4737e14605347a3595233accb30cb2d0080c68d7784088fc167740efa8`,
  pinned in code and gated in build.sh.
- **FAILs that mattered:** Run 1's 13 FAILs, all pre-freeze, all
  triaged in `tree/tests/FIXTURE-REWORK-VC95.md`, no production
  code changed after build 4, no gate weakened: 2 were a harness
  invocation fault (battery must run from the tree root;
  LoginFixture fell back to a stale vc6x lane), 2 lane records
  placed beside the lane, 2 fixtures hardcoding the old APK name
  (one had read a stale base-copy APK; the stale file was
  deleted), 3 fully-qualified-name re-pins, 1 tickChrome locator
  whose landmark was the deleted Termux permission override,
  1 docs-set growth (linux.md), 1 AttachFixture leg whose
  whole-read premise the 280 MB APK outgrew (byte-exactness
  re-proven through the ranged door, past the 64 MB in-memory
  limit), 1 binary-manifest decoding fix (string pool is
  UTF-16LE).
- **Final outcome: DELIVERED.** Frozen file:
  `~/workspace/nova-vc95/track-b/NovaAI-v15.5.8.apk`,
  280,499,347 B, MD5 `1898c85954fcd2d90282e405d7cf4c0a`, SHA-256
  `5363347447079a5a10c71a22060be6d082830c15d73937c2eb954dcfcb8b2fdc`,
  versionCode **95**, versionName **15.5.8**, targetSdk 28.
  Fence status: FROZEN GREEN. Delivered 2026-11-19 10:20–10:31 EST
  per the daily log (parent re-verified from the binary; GoFile
  size + MD5 matched). DEVICE PROOF PENDING for the full app at
  the fence (install beside Nova, first-run Linux setup,
  terminal/shell, a real build job, carry-over, Gradle refusal).

## vc100 — Nova v15.5.13 (documents only: her IDE face enters her documents)

- **What it was:** A documents-only build (owner order
  2026-11-19 15:26 EST). Base: the vc99 frozen tree (689 files,
  file-list diff clean). Tree diff vs base is exactly six files:
  manifest version bump, new `assets/docs/ide.md`, index,
  updates record, one gate correction, battery harness lane-path
  re-point (128 references). No behaviour, UI, theme or tool
  change. Shipped documents 29 → 30 (ide.md, 10,369 B, among them).
- **Attempts:** One build (build-1). Battery-1:
  **6,027 PASS / 3 FAIL** + grudge gate blocked. Battery-2 (of
  record, identical tree): **6,037 PASS / 0 FAIL**.
- **PASS numbers of record:** Battery-2: 104 recorded suites,
  ALL PASS — **6,037 PASS / 0 FAIL**; grudge gate green (11
  grudges CHECKED-PASS or RETIRED); bridge + NEEDED censuses PASS;
  documents census PASS; the vc98 documentation validation gate
  green on source and inside the APK (535 PASS lines for the gate
  in battery-1's identical run, no FAIL).
- **FAILs that mattered:** Battery-1's 3 FAILs + blocked grudge
  gate were all coordinator lane-staging omissions, not product
  or gate failures: the harness reads GRUDGES-VC75.md,
  DISPOSITIONS.md, `workers/track2/API.md` +
  `manifest-additions.xml` from the lane root and this lane had
  staged only the charter. All four files copied verbatim from
  the vc99 lane (cmp-verified byte-identical); no tree file
  changed between battery-1 and battery-2. One pre-freeze
  gate-expectation correction: docs census `expectedDocs`
  29 → 30 (chartered growth, ide.md), no assertion relaxed.
- **Final outcome: DELIVERED.** `~/workspace/Nova-v15.5.13.apk`,
  44,094,971 B, MD5 `03b743bafcadf6788fb775d9c53a3035`, SHA-256
  `1adf822e28ca9c2da09457a886a4a829e892fe6b1ca33783fb3547302f73ee97`,
  versionCode **100**, versionName **15.5.13**, targetSdk 35.
  Delivered 2026-11-19 15:45 EST per the daily log.

## vc101 — Nova v15.5.14 (the Nova router)

- **What it was:** One router entry on her provider list, named
  "Nova", over one stored OpenRouter key in a new separate vault
  slot. Four seats: Planning → `xiaomi/mimo-v2.6-flash`;
  Coding/debugging/tool calling + everything unnamed →
  `meta/muse-ember`; Phone automation → `openai/gpt-6-sol`;
  Call/voice (dictation-originated and spoken turns) →
  `meta/muse-spark-1.3`, standard tier only. The contributor id
  `meta/muse-spark-1.3-contributor` is barred (fixture negative
  pin proves its absence). Fallback: one exact error naming the
  seat, then her existing local-model fallback; no seat ever
  substitutes for another; router legs bypass the generic
  provider chain. No key: picker refuses plainly, nothing
  dispatched (`routerCanRun()` is the one predicate). Base:
  vc100 frozen tree. New document `router.md`; shipped set 31.
  Capabilities master §8 vault row corrected 23 → 14 slots in
  the same build (the "23" was stale since vc94).
- **Attempts:** Build-1 + build-2. Battery-1:
  **6,074 PASS / 3 FAIL** (105 recorded suites, 102 ok).
  Battery-2 (of record): **6,077 PASS / 0 FAIL**.
- **PASS numbers of record:** Battery-2: **6,077 PASS / 0 FAIL**;
  105 recorded suites, all ok; grudge gate green; new
  `Vc101RouterFixture` **35/35 PASS**; documentation validation
  gate green on source and inside the APK (coordinator
  re-verified the APK scan: 0 hits); 31 documents in the APK.
- **FAILs that mattered:** Battery-1's 3 FAILs were all
  chartered-change collisions in pre-existing pins, each
  corrected pre-freeze with a live mutation control (mutant copy
  FAILs, real tree PASSes), no production file edited to satisfy
  a gate: (1) Vc88StopFixture stop-predicate census 10 → 11 (the
  router's sync leg is the 11th); (2) Vc88StreamFixture
  `sendUser` region window 320 → 640 chars (dictation-marker
  block pushed the landmark to offset 523); (3)
  Vc94PickerFixture `windowCaps` call-site census 9 → 10 (the
  new Nova picker group). Plus docs census 30 → 31 (router.md).
- **Final outcome: DELIVERED.** `~/workspace/Nova-v15.5.14.apk`,
  44,095,038 B, MD5 `375f1b6f12b767497da11125f415bf6f`, SHA-256
  `5034702350f5858e6c1609f0000355c28e738ef8c728ab4aa23a6056bd99ee54`,
  versionCode **101**, versionName **15.5.14**, targetSdk 35.
  Delivered 2026-11-19 16:55 EST per the daily log.

## vc102 — Nova v15.5.15 (the Tailscale connection + Scope B + Scope C)

- **What it was:** The phone↔PC connection restored by owner
  order (reversing the vc73 removal): rides the phone's official
  Tailscale app (no embedded VPN); discovery by the PC's tailnet
  name of record, `desktop-tsl2l30` — no IP burned in (fixture-
  pinned), confirmed by reaching, never by resolving alone;
  pairing by QR scan of the `NOVA1-` payload (byte-for-byte the
  IDE record's format), secret stored only as an `enc1:` token
  in a new `pc-link` vault slot, only its SHA-256 presented at
  WebSocket upgrade; hand-rolled RFC 6455 WebSocket client;
  "connected" rendered only after the authed upgrade + server
  `hello`; new Settings Connection page. Channel scope in this
  build: pairing, discovery, state, presence only — PC jobs,
  Monitor, takeover, PC terminal named NOT IMPLEMENTED.
  Scope B: `NovaPermDoor` — the Termux permission step diagnoses
  GRANTED / UNDEFINED / PERMANENT / REQUESTABLE before speaking;
  every ask site routes through the one door. Scope C:
  `NovaPending` + `NovaPendingCard` — a single stored pending
  owner-action card over the chat bar; first tenant the Scope B
  permission ask. Base: vc101 frozen tree. New document
  `connection.md`, `link.md` rewritten; shipped set 32.
- **Attempts:** Battery-1 failed 6 suites. Battery-2 (of
  record): **6,118 PASS / 4 FAIL**, 108 recorded suites.
- **PASS numbers of record:** Battery-2: **6,118 PASS / 4 FAIL**;
  grudge gate green; bridge census PASS (95 methods of record);
  NEEDED census PASS; 32 documents in the APK; shipped-docs name
  scan 0.
- **FAILs that mattered:**
  - Battery-1's 6 failing suites, all disposed before battery-2:
    the same lane-staging omission as vc100 (four standing lane
    records not staged; copied verbatim from vc101, cmp-verified,
    no tree file changed); the Scope B gate-expectation
    corrections (5 listed in the fence, all pre-freeze, incl.
    settings census 21 → 22 and docs census recorded as 32 — see
    Contradictions); and one root code fix (next bullet).
  - Root fix, not a gate edit: the theme census caught 2
    executable colour literals (`Color.BLACK` / `Color.WHITE`)
    in the new scan overlay — fixed at root to theme colours.
  - **The 4 FAILs in the battery of record** — all in one suite,
    `vc102-link-check` at **18/22**: (1) probeHealth against the
    fixture /health endpoint; (2) probeHealth on an unresolvable
    host, stage naming resolution; (3) WebSocket connect with the
    correct hash; (4) WebSocket hello frame received. Cause:
    environment, not code — this VM denies Java TCP
    (`other_tcp=Deny`, the documented gate in TOOLS.md), so the
    fixture's live-socket legs cannot execute here; VM DNS also
    resolves `.invalid` to a synthetic proxy address.
    Cross-evidence of record: the fixture server half was proven
    end-to-end by a Python client (health 200; correct hash →
    101 + hello frame; wrong hash → 403); the production
    dead-port check passes genuinely; the pure layer is fully
    green. The two wrong-hash checks pass in this VM because the
    gate itself refuses the connection and are explicitly NOT
    counted as 403 evidence. Disposition: recorded as FAIL at
    the worst honest number, named NOT-RUN by environment in the
    fence; the owner was offered flip-the-gate-and-rerun vs
    deliver-with-the-gap and said "Send it" — this becomes the
    **owner's named exception**, carried by every later build in
    this era. If `other_tcp` is flipped to Ask, the 4 legs rerun
    on the frozen tree with no code change.
- **Final outcome: DELIVERED under the named exception.**
  `~/workspace/Nova-v15.5.15.apk`, 44,390,021 B, MD5
  `3815b007eec408cd159c7568db7384c5`, SHA-256
  `6fe787514f92c249f5e315eeb301c6b6b99f46a0ed157f152ce056d74b32e73e`,
  versionCode **102**, versionName **15.5.15**, targetSdk 35.
  Delivered 2026-11-19 17:31 EST per the daily log. The pair had
  never run live at the fence; DEVICE PROOF PENDING.

## vc103 — Nova v15.5.16 (her own direct route + the tapping perception fix)

- **What it was:** Scope A (owner order 2026-11-19 17:08 EST;
  phone-only pin 17:10 EST): her own privileged helper —
  app_process at shell identity, started through her own ADB
  leg (mDNS discovery of adbd's connect endpoint, never a
  hardcoded loopback), a token-guarded hand-rolled Binder API
  (PING / TOGGLE / STATE / GRANT_WSS / EXIT, no general transact
  proxy), SPAKE2 pairing. Route order: direct route first when
  the helper is up (success text names it) → fixed tapping
  routes → honest BLOCKED, every route verified by her own
  re-read. Kinds on the direct route: bluetooth, wifi, data,
  nfc, airplane. Scope B: the tapping perception fix — after a
  tap she reads the screen and works a detail panel's own switch
  (`clickSwitchNear`); data's dead settings action corrected.
  Base: vc102 frozen tree; link subsystem byte-identical to the
  vc102 freeze (cmp-verified). New documents `phone-settings.md`
  + `direct-route.md`; shipped set 32 → 34.
- **Attempts:** L2 spike ran first and PASSED (split trigger did
  not fire; payload shape = dedicated payload dex,
  `assets/nova-direct-payload.jar`, 6,798 B in the frozen APK,
  exactly 5 subsystem classes, self-containment dexdump-proven).
  Battery numbers: one battery of record is recorded in the
  fence; an earlier full-battery count for this lane is
  **not in the records** sampled.
- **PASS numbers of record:** 109 suites — **6,155 PASS / 4
  FAIL**; new `vc103-toggle-check` 28 checks ALL PASS; bridge
  census PASS (with the L4 correction below); NEEDED census
  PASS. Pairing proof: spike 5/5 + stream-level pairing test
  9/9 (a Bob harness decrypts her PeerInfo and recovers the
  exact RSA modulus; wrong code fails).
- **FAILs that mattered:**
  - The 4 FAILs are the same `vc102-link-check` live-socket legs
    as vc102, on code byte-identical to the vc102 freeze —
    environment-blocked, carried under the owner's named
    exception, recorded at the worst honest number and flagged
    for the parent's judgment in the fence.
  - **Hotspot is NOT on the direct route** (held, L7):
    `cmd wifi start-softap` is denied at shell identity on
    Android 16+ and the raw-binder tethering leg did not verify
    in-build, so the server replies the pinned refusal
    `"unverified"` and hotspot stays on tapping; location
    likewise has no shell route in evidence and refuses on the
    direct route. Both fall through to tapping with the evidence
    carried (fixture-pinned).
  - Licence verdict that shaped the build: the spake2-java
    library is LGPL-3.0 and does not ship — SPAKE2 was written
    fresh from Apache-2.0 AOSP/BoringSSL sources. libadb-android
    ships under its Apache-2.0 election, connect/shell leg only.
  - L4 gate correction, PRE-FREEZE, sign-off = the owner's
    17:08 EST Scope A order: the bridge census removed `libadb`
    / `AbsAdbConnectionManager` from the forbidden list and added
    a positive census requiring the 9 direct-route classes in
    the shipped dexes + the server class in the payload dex.
    Result on the frozen binary: PASS.
  - Restart leg (L6) shipped best-effort and documented
    UNVERIFIED on Android 17 / One UI 9 — never claimed.
- **Final outcome: DELIVERED.** `~/workspace/Nova-v15.5.16.apk`,
  44,636,005 B, MD5 `1e358ef5478388574666c0d3523c1b9b`, SHA-256
  `b2864f12eb98d28b6876c8a0df00861e943c496f44272c89ed97797ca909af04`,
  versionCode **103**, versionName **15.5.16**, targetSdk 35.
  Delivered 2026-11-19 ~18:07 EST per the daily log.

## vc104 — Nova v15.5.17 (the terminal's command line + commands from chat + the left panel regular)

- **What it was:** Scope A: the terminal command line is always
  there — root cause found in Phase 1 (see Debugging episodes):
  in landscape the dock was fitted to ~64–97dp against ~151dp of
  fixed rows, so the input row clipped off and output rendered
  into a 0-height viewport. Fix at the cause: one constant
  `BOTTOM_USABLE_MIN_DP = 200`; `fit()` floors an open bottom
  dock at it; `BOTTOM_MIN` raised to the same floor so persisted
  small sizes heal on decode. Two forced decisions, both
  fixture-pinned: the dock no longer hides under the IME while
  the terminal's own input holds focus; the vc102 pending card
  stands down while the dock is open. Scope B: `/term <command>`
  in chat runs in her terminal through the panel's own session
  door (never stored as a chat message, never reaches the brain;
  unmarked lines fall through byte-identical; gated by the
  permission door only, no second gate; refused, never queued,
  while a job runs). Scope C: the left panel's stored pre-vc94
  dragged width is normalised to `LEFT_DEFAULT` (272) on decode
  — the drag handle itself had already been removed in vc94.
  Base: vc103 frozen tree. New document `terminal.md`; set 35.
- **Attempts:** Battery-1: **6,230 PASS / 7 FAIL**. Battery-2
  (of record): **6,233 PASS / 4 FAIL**, 110 recorded suites.
- **PASS numbers of record:** Battery-2: **6,233 PASS / 4 FAIL**;
  grudge gate green; bridge census PASS (95 methods); NEEDED
  census PASS; new `vc104-chat-terminal-check` 64 checks green
  (matcher both directions + door source-shape pins);
  LayoutFixture green with the new pins; 35 documents in the APK.
- **FAILs that mattered:** Battery-1's 3 FAILs beyond the 4 link
  legs, all disposed pre-freeze: 6 gate-expectation corrections
  are listed in the fence in total (LayoutFixture floor pins,
  the fit-at-exactly-minimum re-pin, the decode/round-trip
  re-pins for Scope C, docs census 34 → 35, UiFlatFixture K-4
  IME-leg re-pin, Vc66ShellFixture `BOTTOM_MIN` pin) — sign-off
  = the owner's 2026-11-19 18:22–18:24 EST orders; plus one root
  fix that was NOT a gate edit: the self-heal census flagged
  `NovaLayout.kt` because a comment used the word "self-heals",
  which its regex reads as surface wiring — the comment was
  reworded at root and the census passes unedited. The 4 FAILs
  of record are the `vc102-link-check` legs, byte-identical
  code, under the named exception.
- **Final outcome: DELIVERED.** `~/workspace/Nova-v15.5.17.apk`,
  44,636,074 B, MD5 `7d5f2e1dd11fea3cd583a3dac754eef7`, SHA-256
  `d57ee076aba912c478a332b2b13604aa3bf0de12370f3b0018ab20b54646766e`,
  versionCode **104**, versionName **15.5.17**, targetSdk 35.
  Delivered 2026-11-19 19:17 EST per the daily log.

## vc105 — Nova v15.5.18 (the steps form, amended)

- **What it was:** The owner's five changes to the steps form
  (approved preview, his word "That's it", 2026-11-19 19:10
  EST): (1) the header names exactly what she is doing — the
  fixed header word deleted root-and-branch; every step carries
  a required `doing` phrase (no default — an unphrased caller
  is a compile error); census: 33 direct emit sites + 46
  helper-door callers, over Kotlin AND Java sources; 5
  never-rendered sites exempt by name. (2) Steps fade (450 ms
  hold, 800 ms cosine fade, alpha + height — the space closes)
  on persisted settle timestamps stamped through ONE settle
  door. (3) Thinking fades with them; her answer does not wait
  for the sequence. (4) The header is the record's door — tap →
  the full record returns (blue files bar + working diff index,
  Thinking as its slim tab); tap again → clean; record data
  permanent, door open-state per-activity-instance (named).
  (5) No separator lines (pin asserts no divider returns).
  Thinking-only turns get a door too ("Answering"); notes ride
  the same door. Flagged NOT changed (§4.5): the diff index
  still shows a file's LATEST episode diff (pre-existing vc91
  behaviour). Base: vc104 frozen tree. New document
  `steps-and-thinking.md`; shipped set 35 → 36.
- **Attempts:** Battery-1: **6,303 PASS / 10 FAIL**. Battery-2
  (of record, coordinator-run on the final tree):
  **6,313 PASS / 4 FAIL**, 111 recorded suites.
- **PASS numbers of record:** Battery-2: **6,313 PASS / 4 FAIL**;
  grudge gate green 11/11; bridge census PASS; new
  `vc105-fade-check` 69 checks green; `vc91-stepslaw-check`
  green (59) re-pinned to the amended form; 36 documents in
  the APK.
- **FAILs that mattered:** Battery-1's 6 FAILs beyond the link
  legs, disposed pre-freeze: 2 lane-paperwork stagings (the
  standing lane records, verbatim copy, cmp-verified); 4
  ordering-pin corrections (Vc88StreamFixture ×3 +
  Vc89StepsEverywhereFixture ×1 — the chartered `doing =`
  insertions moved source shapes while the ordering held,
  proven per pin by character offsets; one corrected pin is
  strictly stronger than the original); and the build-blocking
  defect they exposed, fixed at root in source: the lane's
  first full-source compile failed at javac with exactly 1
  error — the tree's only Java emit caller
  (`NovaWorkService.java:547`, scheduled jobs) called emit with
  5 arguments after the phrase parameter became required. The
  Java call gained its phrase ("Running your scheduled job");
  no overload escape hatch was added, and the census fixture
  gained its Java leg in the same motion. Eleven gate
  corrections G1–G11 are listed in the fence in total, all
  pre-freeze, sign-off = the owner's 19:10 EST approval.
  Seam reconciliation: two workers had each implemented the
  pure seams; the model's set was kept as the single
  implementation (11 duplicate definitions deleted, 12 call
  sites re-pointed, defined-once grep-verified). The 4 FAILs
  of record are the `vc102-link-check` legs, under the named
  exception; vc105 touched nothing in the link subsystem.
- **Final outcome: DELIVERED.** `~/workspace/Nova-v15.5.18.apk`,
  44,652,537 B, MD5 `af9f869fd6a1e318953fcfe0485bc967`, SHA-256
  `597a733bcad41817613c5b6c0bafced964b76cbfb8b5157c81a24ab01b13a5e7`,
  versionCode **105**, versionName **15.5.18**, targetSdk 35.
  Delivered 2026-11-19 20:20 EST per the daily log. (The IDE
  whole app carrying the same form was delivered separately
  the same evening, 19:31 EST.)

## vc106 — Nova v15.5.19 (when she's blocked, she pivots + four riders)

- **What it was:** The pivot: at every owner-facing wall in the
  named set, her answer now has three parts — (1) the wall in
  one line, verbatim where diagnosed; (2) she reads what he
  gave her (a bounded pure reader naming only what the string
  shows); (3) real alternatives as one question, or the plain
  no-alternative form where the reality table says NONE. One new
  pure component holds the read + reality table + composition;
  wired on both the door road (code-composed, no brain) and the
  model road (pivot-once per turn per kind; APPROVAL_REFUSED
  excluded by design). F2 correction at root: the turn-wall
  report no longer promises a permission pop-up — the canned
  sentence is deleted from the code; where a diagnosis is
  carried, that line IS the report's wall part, verbatim.
  RIDER 1: planner seat → `z-ai/glm-5.3-flash` (replacing
  `xiaomi/mimo-v2.6-flash`). RIDER 2: prompt caching on router
  calls — one `cache_control {"type":"ephemeral"}` marker on the
  stable prefix only, router legs only; cached tokens parsed
  from usage and journalled per seat only when > 0. RIDER 3:
  the compressor prepares at a pure 35% of the active model's
  window (`windowTokens * 35 / 100`), independent of the fold
  fraction. RIDER 4: MEMORY.md's prompt ride is newest-kept
  (last 1,500 chars, line-boundary aligned, cut marker when
  cut); SOUL/IDENTITY/USER keep head-kept rides in this build
  by coordinator ruling (owner prose; vc108's scope). Base:
  vc105 frozen tree (722 files, checksums verified identical).
  Shipped set unchanged at 36 documents.
- **Attempts:** Battery-1: **6,373 PASS / 6 FAIL**. Battery-2
  (of record): **6,379 PASS / 4 FAIL**, 112 recorded suites.
  No code changed between battery-1 and battery-2.
- **PASS numbers of record:** Battery-2: **6,379 PASS / 4 FAIL**;
  grudge gate green 11/11; bridge census PASS; new
  `vc106-pivot-check` 56 checks green; `vc101-router-check`
  green with Rider 1 seat pins + Rider 2's 7 caching pins;
  `vc90-chat-compact` green with Rider 3's extensions (trigger
  pinned at two window sizes: 2,000 → 700; 600,000 → 210,000).
- **FAILs that mattered:** Battery-1's 2 FAILs beyond the link
  legs were lane-paperwork stagings (`workers/track2/API.md` +
  `manifest-additions.xml`), disposed by verbatim copy from the
  vc105 lane, cmp-verified. Root fixes in production code found
  by the tracks (not gate edits): the toggle-door pivot keyed
  only one wall row and filtered for an entry that row does not
  carry, so the helper-down offer could never surface — the
  BLOCKED string's evidence now selects the row; the pivot
  directive's duty line now speaks three-way instead of ordering
  offers that do not exist; the reader's named-file vocabulary
  gained `py`. Lane history named in the fence: the original
  core worker ended without filing its report; its code was
  recovered and audited hunk-by-hunk by a finisher before
  anything was taken on trust. Five pre-freeze gate corrections
  are listed (one is a deliberate NON-correction, recorded with
  its reason). The 4 FAILs of record are the `vc102-link-check`
  legs, under the named exception.
- **Final outcome: DELIVERED.** `~/workspace/Nova-v15.5.19.apk`,
  44,668,921 B, MD5 `c5f3ae07c54e02001d14c891c6b956e3`, SHA-256
  `2be14cee135760fb25b8db09646a84732538db3456349ee8e3c5e4654cbc95b6`,
  versionCode **106**, versionName **15.5.19**, targetSdk 35.
  Delivered 2026-11-19 21:10 EST per the daily log.

## vc107 — Nova v15.5.20 (NovaLinux inside Nova; Termux out; target 35 → 28)

- **What it was:** The vc95 engine ported into Nova herself
  (`com.nova.agent`): one file (pure core + glue), hash-pinned
  payload extracted to `files/linux/{usr,home,jobs,tmp}` on
  first run with zero owner taps, prefix rewrite of text files
  only, 290-entry dedupe index recreated as hard links, marker
  written last, direct exec on her own bash (no proot). JVM seed
  (Amendment 2): OpenJDK 17.0.21.1 in the closure; JAVA_HOME in
  the 15-key env contract; self-test gained a JVM hard gate
  (java -version, javac compiles a hello class, the class runs).
  Build ladder build.sh → make → npm; Gradle-only projects get
  the honest refusal (no Android SDK in this build, never
  claimed). Removed entire: the Termux bridge, the permission
  door component, the terminal panel (Amendment 1: its
  transcript, last 200 lines, is archived on first run and the
  stored cwd re-rooted), the manifest Termux query +
  RUN_COMMAND permission, the bottom dock seat, the pending
  card's Termux tenant; the pivot's Termux wall rows deleted,
  succeeded by three Linux walls. Target 35 → 28 with its named
  pins closed in code (C-1 notifications, C-2 photos, C-9
  system-bottom inset). Documents: `linux.md` created,
  `terminal.md` retired — shipped set stays 36. Base: vc106
  frozen tree.
- **Attempts — all three runs reported in the fence:**
  Run 1 (first build): **6,342 PASS / 15 FAIL**.
  Run 2 (after the fix round): **6,353 PASS / 8 FAIL**.
  Run 3 (of record): **6,356 PASS / 4 FAIL**.
  Suites: 110 (vc106's 112 − 5 retired with their deleted
  subjects + 3 new vc107 suites).
- **PASS numbers of record:** Run 3: **6,356 PASS / 4 FAIL**
  (exception legs only); new suites `vc107-linux-check`
  **141/141**, `vc107-removal-check` **22/22**,
  `vc107-target-check` **66/66**; grudge gate 11/11; build gates
  NEEDED census PASS, bridge census PASS (95 methods).
  Payload: closure **103 packages** (vc95's 72 reproduced + 31
  from the JVM seed's Depends chain; 0 drops), every .deb
  SHA-256-verified against the live index; payload zip
  372,991,594 B, SHA-256
  `d37c5431f27a3710e3f71b317462515041ab18885635f62f0264a70d427200b1`,
  byte-identical to the intake zip and to the pin in code;
  extracted tree 19,303 files / 2,004,206,380 B; first-run setup
  needs ≳ 2.5 GB free — stated in the fence, not buried.
- **FAILs that mattered:**
  - Run 1's 11 real FAILs (beyond the 4 exception legs), every
    one root-caused: 2 production defects (a steps emit missing
    its `doing` phrase; the shell killed-result not carrying
    the ladder's canonical line); the rest stale or mis-derived
    pins against this build's chartered changes; one fixture
    census that read the 373 MB payload asset as text and
    crashed its suite with OOM (Vc88ApprovalCardFixture); and
    one by-design null (read-back over the 64 MB in-memory
    limit) the fixture had not been re-derived for.
  - Run 2's extra 4 FAILs: SelfHealFixture's "unrepairable"
    checks, which passed in run 1 — proven environmental (the
    suite passes standalone on identical classes/invocation and
    passes in run 3; run 2 executed on a hot, throttled VM
    immediately after the rebuild; the scenario's drain/journal
    seam is timing-sensitive under load). No code changed for it.
  - SONAME census, both runs kept: with vc95's exact system set
    the census FAILs on exactly one name, `libaaudio.so`
    (needed only by a PulseAudio module; no Termux package
    provides it; it is an Android OS system library, AAudio,
    API 26+ = this app's minSdk). Coordinator's recorded
    pre-freeze call: recognised as OS-provided; the census
    PASSes with zero unresolved (1,203 ELF files, 160 distinct
    DT_NEEDED). Raw FAIL and extended PASS outputs are both
    preserved in the lane.
  - Proof level stated honestly: aarch64 bionic binaries cannot
    execute on this VM, so the JVM legs here are
    census/metadata-level; execution proof is the on-device
    self-test — DEVICE PROOF PENDING.
  - Flags carried: ffmpeg is not in the 103-package closure yet
    a shipped skill's procedure names it (its false install
    claim was removed in this build; closure not expanded
    mid-build; awaiting the owner's word); a pre-existing stale
    "no PC link" sentence in the contract text outside this
    build's passages (the vc102 connection exists).
- **Final outcome: DELIVERED.** `~/workspace/Nova-v15.5.20.apk`,
  417,667,132 B, MD5 `622ec753de1d6ffff57507a03fbf70b4`, SHA-256
  `8b35039bd043c05d9554e8829b5c6fccd479215c3426155651ff16a4d0f91c01`,
  versionCode **107**, versionName **15.5.20**, targetSdk **28**
  (down from 35). Delivered 2026-11-19 23:04 EST per the daily
  log (owner told plainly: 417 MB download, ≳2.5 GB free needed
  for first-run setup).

## vc108 — Nova v15.5.21 (memory limits, session search, tool pruning, tool loading, 30-message fold)

- **What it was:** Three Hermes mechanisms + Leg 4 + a rider, on
  the vc107 frozen tree. Leg 1 — memory limits: the permanent
  part of her context is measured at the one assembly point and
  held under `PERMANENT_BUDGET_CHARS = 78,000` (coordinator
  ruling, in the open: the design derived 72,000 from the vc105
  census; re-measurement of the vc107 tree — fixed pool ≈57,784,
  fresh install ≈61,400, all-caps worst case ≈70,045 — left
  ≈1,955 headroom at 72,000, below the design's own 4,000-char
  demotable floor; 78,000 restores ≈7,200 standing room).
  Over-budget material is demoted by a `standing:false` flag —
  never deleted, never text-edited — undone goals oldest-first,
  then memories oldest-first, newest 10 memories and pinned
  records never demoted; a demoted item surfaced by retrieval is
  re-promoted. Leg 2 — session search coverage completed inside
  the archive stage (conversations scan + tool-results scan over
  a new record store; every hit's detail capped at 300 chars —
  memory hits leaked full text before). Leg 3 — tool-result
  pruning at a pure round-boundary seam: a stale-round result
  over 1,200 chars in a turn carrying over 8,000 chars of tool
  content is replaced by a one-line marker, and only if its full
  record write succeeded first (new archive store, 64 MB cap).
  Leg 4 — tool loading: the 18 schemas are no longer sent whole
  on every call (measured 22,066 chars as sent before); a
  per-seat selector sends relevant tools + the universal core
  under `TOOLS_BUDGET_CHARS = 14,000` (as built: PLANNING 11,658
  / WORKING 11,829 / PHONE 12,301 / VOICE 9,904 / LOCAL 2,487 /
  WORKER 8,738); schema descriptions trimmed 14,138 → 11,024
  chars; safety valve — a call naming a known-but-unsent tool is
  never executed blind, the full set rides the rest of the turn.
  The Linux-overlap cull: **zero deletions, as an evidence
  result** — the inventory of all 18 tools / 95 bridge methods
  found no tool whose whole job had a named Linux replacement
  (her Linux is sandboxed to `files/linux/`; the coverable tools
  were already deleted in vc73/vc81/vc90/vc94); bridge census
  stands at 95. Rider: a chat's carried history also folds at
  **30 messages**, whichever trigger fires first (fixture pair:
  29 no fold, 30 folds). Documents rider: all 9 sweep
  corrections (F1–F9) applied in-build, grep-verified 0
  surviving hits for every removed claim. Shipped set 36.
- **Attempts:** Run 1: **6,643 PASS / 5 FAIL** (115 suites,
  113 ok). Run 2 (of record): **6,648 PASS / 4 FAIL**
  (114/115 suites ok).
- **PASS numbers of record:** Run 2: **6,648 PASS / 4 FAIL**;
  grudge gate 11/11; NEEDED + bridge censuses PASS; new suites
  all green — `vc108-permanent-budget-check` 54,
  `vc108-session-search-check` 41, `vc108-tool-prune-check` 46,
  `vc108-fold-count-check` 27, `vc108-tool-loading-check` 100.
- **FAILs that mattered:** Run 1's one FAIL beyond the exception
  legs (`vc92-skills-check` on a missing DISPOSITIONS.md) plus
  the grudge gate unable to run (GRUDGES-VC75.md not staged) —
  both lane-staging gaps, not code or fixture defects; run 1's
  harness APK argument also still named v15.5.20. Run 2 staged
  the two records verbatim (cmp-proven), re-pointed the harness
  to the v15.5.21 APK, and re-ran clean outside the exception.
  Gate corrections, all pre-freeze: one session-search excerpt
  expectation corrected to the design's newest-first matching
  (production already conformed); the documents-sweep pins
  updated to assert the corrected passages (3 pins replacing 2,
  widened, not relaxed); Leg 4 pins re-pinned to the chartered
  per-seat shapes at equal strength — no check deleted, no gate
  relaxed. Flags carried: ffmpeg still absent (documents rider
  leaves it awaiting the owner's word); two further stale
  standalone-wording passages in phone-core (Law 8, Area 8) were
  outside the sweep's findings and were not expanded past them.
  The 4 FAILs of record are the `vc102-link-check` legs, under
  the named exception.
- **Final outcome: DELIVERED.** `~/workspace/Nova-v15.5.21.apk`,
  417,699,900 B, MD5 `e20004a1c99572267f9e88b91239ea83`, SHA-256
  `b0871a15a494350fded5b009e0d346077e5754dc79a388c4417aca6021437b78`,
  versionCode **108**, versionName **15.5.21**, targetSdk 28.
  Delivered 2026-11-20 00:57 EST per the daily log.

## vc109 (lane) — Nova v15.5.24, versionCode 116 (the image door)

- **Naming of record — read this first:** the lane is vc109 but
  the shipped stamp is **versionCode 116 / versionName
  15.5.24**. Parent ruling 2026-11-20 02:38 EST: versionCode
  follows FREEZE/DELIVERY order, never lane number — the
  lane-112 build stamped 112 could not install over the
  already-delivered vc114 build; v15.5.23 was re-stamped 115;
  this build freezes at 116, exceeding the highest delivered
  code (115). **Base of record is the vc112 frozen tree** (copy
  verified diff-clean before work began), not the vc108 tree.
- **What it was:** The image door. `generate_image` — the 19th
  tool, WORKING seat only under Leg 4 (WORKING set re-measured
  at 12,842 chars with the new tool; 19-tool description total
  11,531 chars; the new tool's description = 507 chars). New
  executor file: roads over OpenRouter on the router's one key
  behind `routerCanRun()` — FIRST
  `recraft/recraft-v4.1-flash-v2:free`, FALLBACK
  `meta/muse-image`; any road-1 failure → road 2 once, the
  switch visible in the step and the result, the maker always
  named; edits/variations skip road 1 straight to the fallback;
  both roads failing → both failures named exactly, no image
  claimed, never a placeholder or faked image (negative-pinned).
  Saving: MediaStore pending-dance into Pictures/Nova + a
  working copy in the attachments store; the thread record
  carries the record by reference (URI + attachId), never
  inline base64; format from the response's media_type.
  Thread rendering: sampled thumbnail, tap → view, Share pill →
  send; decode failure falls back to the artifact chip. Walls:
  no key → the new IMAGE_NO_ROUTE pivot row (pivot table now
  17 rows); local brain → plain refusal, no provider call.
  Documents: new `image-generation.md` — shipped set 36 → 37.
- **Opening-move deviation, on the design's own delegation:**
  the design assumed the chat/completions endpoint and flagged
  that assumption UNVERIFIED, delegating the pin to this lane.
  The pin found both models are image-output models whose own
  pages + the provider's image-generation documentation
  prescribe the **dedicated Image API**
  (`POST https://openrouter.ai/api/v1/images`); the build rides
  the Image API. The free first road was re-checked live at
  lane open (2026-11-20 ~02:36 EST): still listed, $0,
  generation-only — the successor ruling was NOT triggered.
- **Attempts — five battery runs, all logged in the lane:**
  Run 1: red beyond the exception on exactly two pins (see
  FAILs). Run 2: new reds on disk legs. Run 3: SelfHeal legs
  red. Run 4: disk legs red again, SelfHeal green again.
  Run 5 (freeze run, of record): **6,936 PASS / 4 FAIL**, 119
  recorded suites. Exact PASS/FAIL totals for runs 1–4 are
  **not in the records** sampled (the fence gives their red
  legs, not their totals). Build-run count is likewise
  **not in the records** sampled; the fence records BUILD OK
  with bridge census PASS (95 methods).
- **PASS numbers of record:** Freeze run (run 5):
  **6,936 PASS / 4 FAIL** — 119 suites, the only not-ok suite
  is `vc102-link-check`; `vc109-image-check` **51 passed /
  0 failed**; grudge gate 11/11 CHECKED-PASS or RETIRED;
  shipped-docs name scan 0 non-functional hits (all 10 tokens
  in the shipped docs are the functional names in
  `meta/muse-image` and its display form); 37 documents in
  the APK.
- **FAILs that mattered:**
  - Run 1: `vc88-stop` (1) + the vc105 emit-census pin (1),
    both traced to chartered vc109 changes and corrected
    PRE-FREEZE (the stop fixture's locator followed the
    chartered `private` → `internal` widening of the HTTP
    helper; the emit census went 41 → 42 for exactly the new
    tool's step site). Seven gate corrections in total are
    listed in the fence, all pre-freeze, each with its reason.
  - Runs 2 + 4: the vc112-linux-setup giant legs (2) + a vc68
    store leg (1) red. Root cause in run 2's own log:
    `java.io.IOException: No space left on device` — this VM's
    /tmp is a 512 MB tmpfs and the battery's own suites leave
    ~500 MB of temp debris during a run (measured after run 4:
    /tmp 100% full, 291 MB + 210 MB debris dirs). Both legs PASS
    in run 1 on the same tree.
  - Run 3: SelfHealFixture's unrepairable legs (4) red on a
    production tree byte-identical to runs 1, 2 and 4, where
    they pass — recorded as a nondeterministic pre-existing
    fixture in a subsystem this lane did not touch.
  - Run 5's correction was environmental and disclosed: the
    identical battery with TMPDIR pointed at the workspace
    disk; no check, fixture or production file changed. No
    production code was changed after run 1. The flapping legs'
    production sources are byte-identical to the vc112 frozen
    tree, whose own freeze battery recorded them green.
  - The 4 FAILs of record are the `vc102-link-check` legs,
    under the named exception, unchanged since the owner's
    2026-11-19 "Send it".
  - Finding recorded, not excepted: a pre-existing shipped
    document (`memory-import.md:19`) carries a standalone name
    of another assistant as an export-format name; it never
    matches the name gate's token (simulation-verified), predates
    this lane, and is flagged in the fence for the parent's
    disposition.
- **Final outcome: DELIVERED.** Lane status: FROZEN
  2026-11-20 ~03:31 EST, not uploaded by the lane. File:
  `~/workspace/Nova-v15.5.24.apk`, 417,749,129 B, MD5
  `480b45d9608e7e425794b081a267e2d0`, SHA-256
  `d61835231c78ce9ff66ea65f739207b2843f6d686f8c10f7adce410e0f295edf`,
  versionCode **116**, versionName **15.5.24**, targetSdk 28.
  Delivered 2026-11-20 05:37 EST per the daily log. DEVICE
  PROOF PENDING: a real picture from a chat ask saved +
  re-opened; an edit on the fallback road; the no-key pivot;
  the fallback switch named on device.

---

# Pure debugging episodes — from the 2026-11-14 / 15 / 16 daily logs

These are diagnosis episodes, not build lanes. Dates are the
dates in the log text. Numbers are given only where the log
gives them; otherwise "not in the records".

1. **Linux setup fails at `extract_data`; the panel never opens;
   raw tool-call markup in chat** (device session, v12.6,
   2026-11-13; diagnosis same day).
   Symptom: native xz decompression of the data payload failed
   (exit 1); needs_repair; terminal unpacked: no; disk used by
   Linux 0 B; the work panel never opened for a chat build
   request (it DID show for her own machinery); DSML /
   `ernie:tool_call` markup rendered as text in chat + the
   Thought block on the free-router route.
   Cause (two roots): (a) the libstore alignment defect — all
   23 versioned-SONAME entries in the native store sit at
   non-page-aligned offsets in the APK (zipalign -P aligns only
   names ending in .so; the zipalign -c gate is blind); the
   system linker refuses them, and "exit 1" is the linker's —
   every exec-store binary with a versioned dependency never
   runs. Payload itself clean (SHA-256 tree = APK = pin =
   phone). (b) The page had NO tool-call parser at all; the
   model's text format rendered verbatim (Thought bypasses the
   no-code filter); the panel was innocent — no execution → no
   step → no panel.
   Fix/rule: repair on v12.6 can NEVER succeed — do not tell the
   owner to plug in and wait; aligner for the native store at
   16384 + a hard gate on the signed APK + stderr capture;
   strip function at every render funnel + a bounded parser for
   that dialect; the general multi-turn tool loop went to the
   next build. All steered into v12.7 the same hour.

2. **"Check Terminal" button throws on tap** (cleanup audit,
   2026-11-13, shipped v12.6).
   Symptom: the button calls five helper functions that do not
   exist anywhere, so it throws the moment it is tapped.
   Cause: dead call sites to never-written helpers (plus one
   smaller latent fault of the same kind).
   Fix: steered into the then-running v12.7 build. The same
   audit's proven-dead total was ~0.45 MB — a correctness gain,
   not a size gain; a suspect ~64 MB in the terminal pack was
   unproven and NOT put on the cut list.

3. **v12.7 "App not installed" on the phone** (2026-11-13
   16:48–18:19 EST).
   Symptom: the downloaded APK (855 MB shown) gives Samsung's
   generic "App not installed"; re-downloads fail the same way
   all day; the owner uninstalled the old app anyway (its
   on-phone memory/settings/keys gone; source and builds on
   this side intact) and ended the day back on v12.6.
   Cause: NOT established — ruled out from this side: signer
   identical to v12.6, the server copy byte-perfect (its MD5 ==
   local MD5), apksigner/zipalign/badging PASS. Leading suspect
   in the log: his phone downloads landing short/truncated (a
   slightly truncated APK gives exactly this generic error), or
   low free storage (~2.5 GB needed).
   Fix/rule: the reliable route offered and later adopted —
   download on PC + install over USB, bypassing phone
   downloads; quick check = exact byte size 855,311,878 in the
   file details.

4. **Her voice: claims ahead of proof + raw file links as text**
   (owner screenshot 2026-11-13 ~19:03 EST; audit same day).
   Symptom: building a calculator, she claimed "successfully
   built, tested, and installed" in stiff phrasing and printed
   a raw `sandbox://` link as text instead of a tappable file
   card.
   Cause: per chat turn she was fed 89,802 chars of system text,
   ~75 KB of it a near-verbatim copy of another product's
   consumer system prompt teaching the wrong product — its
   identity, its tool names, VM paths, and `sandbox://` delivery
   syntax (the raw-link failure came straight from that text;
   it occurs in the page only inside that seed). Her actual talk
   rules were ~1.15 KB buried mid-chain; the prompt had no
   install-state/evidence vocabulary and nothing to catch an
   unproven completion claim.
   Fix (v12.9, delivered 2026-11-13 20:36 EST): rules seed
   73,803 → 5,037 chars (her own rulebook + the full
   state/evidence vocabulary; bundled success sentences banned);
   composed context 89,802 → 24,038 chars; an unproven
   completion claim is rewritten at the funnel to the
   evidence-state sentence and journalled. Battery worst-honest
   for that build: main JS 2155/2165 (10 reds: 5 carried, 5
   new-in-form; one flake passed on re-run — the manifest keeps
   the worst).

5. **A link she never read, answered with a guessed title**
   (2026-11-13 evening).
   Symptom: she named a sent video link as a specific song,
   saying she had checked it; the owner flagged her wrong.
   Cause: verification found the video ID she quoted does not
   resolve to any public video that could be verified — she had
   not read it and guessed a plausible title.
   Rule pinned from this episode: a link she cannot read gets
   "I couldn't read that one" — never a title; uploads are
   actually opened and read before a word is said about them.

6. **`nova` on the PC: PATH first, then the real cause**
   (2026-11-13 evening; correction 2026-11-14 16:34 EST).
   Symptom 1: `nova` in PowerShell returned "not recognized".
   First reading: the command was not on PATH (installer not yet
   run in the extracted folder, and/or the terminal predated the
   PATH change — Windows hands updated PATH only to new
   terminals).
   Symptom 2 (after the one-file installer succeeded end to end:
   Desktop shortcut, install folder, keys loaded): typing
   `nova` still failed, and an OpenRouter 401 appeared.
   Causes, corrected in the open: (a) Windows DOES find her —
   `nova` resolves to the installed `Nova.ps1` (the folder IS on
   PATH) — but PowerShell refuses to run it: "cannot be loaded
   because running scripts is disabled on this system"
   (PSSecurityException) — the machine's ExecutionPolicy is the
   default Restricted. The desktop icon works because its
   launcher invokes PowerShell with a per-process bypass. The
   earlier "PATH/shim gap" reading was wrong and was corrected
   to the owner. Owner fix, once, CurrentUser scope:
   `Set-ExecutionPolicy -Scope CurrentUser …`. (b) The 401 was
   a stale saved key from his very first test run — later builds
   only fill empty slots, so it was never replaced; the fresh
   key tested fine from this side (the healing later fired in
   the wild, recorded 2026-11-14).

7. **Bare "pc" not routed + an unexecuted tool call printed as
   the answer** (owner screenshot 2026-11-14 00:25 EST; the
   routing miss first seen 2026-11-13 night).
   Symptom: he typed "Pc open youtube" — (1) again NOT routed to
   the PC; (2) her whole answer was the raw text
   `browser.open("https://www.youtube.com")`.
   Causes: (1) her link trigger listened only for `pc:` with a
   colon; his rule uses a bare leading `pc`. (2) The model in
   the picker (an NVIDIA Nemotron-class model) speaks a
   tool-call dialect her harness does not parse, so the call
   leaked as text instead of running or being refused.
   Fix/rule: triggers accept a bare leading `pc`,
   case-insensitive (built in v13.0 Lane C); and the rule owed
   to the phone line — an unparseable tool call must never be
   printed as an answer: parse common dialects or refuse
   honestly in words.

8. **WebView WebSocket cannot set custom headers** (handshake
   reconciliation, 2026-11-14).
   Symptom: the PC server's secret-hash-only-in-a-header
   contract is unimplementable by the phone — a WebView
   WebSocket cannot set custom headers, so the live stream
   could not connect to the installed PC build (header-only).
   Cause: contract mismatch between the two ends, not a defect
   in either end alone.
   Fix/rule: contract of record — upgrade-time auth accepting
   the link-secret SHA-256 via header OR Sec-WebSocket-Protocol
   OR `?h=` query; the phone module switches to subprotocol; a
   PC-side server patch was owed and shipped in the PC v1.10.1
   one-file installer (live-tested 18/18 over real sockets in
   that build's record); the mailbox fallback covers the gap
   honestly until then.

9. **v13.1 on device: the panel never appears, she talks around
   the work** (owner report 2026-11-14 05:42 EST).
   Symptom: "I never see the work panel" — steps never show, the
   app she supposedly made never shows, "it always talk around
   it" — she narrates instead of executing.
   Cause: not closed in these logs. The log's reasoning: the
   panel can't show steps for work that never starts, which
   points at the chat→tool-funnel path on device — the standing
   named suspect since v12.7 (the API leg never feeding the work
   panel), never ruled on, never closed. VM gates had exercised
   the panel's own machinery (8/8 in that build's gate set) —
   the break is upstream of the panel.
   Disposition: the owner ordered it as its OWN build (2026-11-14
   05:43 EST: "No this going to be separate") — root-cause the
   funnel break on the shipped page, fix to the bar "a plain
   work request in chat executes → steps stream → panel opens →
   the artefact shows", end-to-end harness proof over the real
   send path; it holds integration priority for the next phone
   slot.

10. **PC model calls fail 402; slash commands held hostage by
    the model** (2026-11-14 16:32 EST; owner defect report
    2026-11-15 04:42–04:45 EST).
    Symptom: on the first live PC proof (v1.11.7 running from
    the desktop icon), model calls fail with 402 Payment
    Required; days later, "/ commands not coming up when I do
    it" — he sees NOTHING, then "It's 402".
    Cause: the account behind his OpenRouter key is out of
    credit — account-side, not a code defect.
    Rule pinned: slash commands must NOT need a working model —
    changing provider/models and everything in the slash set
    works with no funded model behind it. His moves for the 402
    itself: add credit or switch model to a funded provider.

11. **Link rot: a delivered download link dies on the host's
    side** (2026-11-15 18:30 EST).
    Symptom: the v14.0.0 download link returned "not found"
    (owner: "It say not found"); a framework archive's morning
    link rotted the same day.
    Cause: the file host's side — the local files were intact.
    Fix/rule: re-upload and verify byte-perfect (size + MD5 ==
    local) before handing the new link out; the dead links are
    recorded as never to be handed out again.

12. **The vc102 live-socket failures (the era's standing red)**
    (first recorded at the vc102 freeze, 2026-11-19; the owner's
    named exception from its delivery, 17:31 EST).
    Symptom: 4 checks in `vc102-link-check` FAIL in every battery
    from vc102 through vc109 — the suite sits at 18/22 while
    every other suite is green: probeHealth reachable;
    probeHealth on an unresolvable host (stage must name
    resolution); WebSocket connect with the correct hash;
    WebSocket hello frame received.
    Cause: this VM's permission gate denies Java TCP
    (`other_tcp=Deny` — the same gate documented in TOOLS.md as
    blocking every TCP connection from a Java process, including
    Gradle's daemon socket and HTTPS via the egress proxy, whose
    symptoms masquerade as SSL failures). The fixture's legs open
    localhost sockets from a Java process and are intercepted;
    VM DNS additionally resolves `.invalid` to a synthetic proxy
    address, defeating the unresolvable-host leg's premise.
    Evidence the code is not the cause: the fixture server was
    proven end-to-end by a Python client (health 200; correct
    hash → 101 + the record's hello frame; wrong hash → 403);
    the production dead-port path passes genuinely (not-reachable
    with the stage named, no fake green); the pure layer (parser,
    hash vectors, health/hello shapes, ZXing round-trip,
    no-burned-in-address scan) is fully green; and the link code
    stayed byte-identical across vc103/vc104 freezes
    (cmp-verified) while the same 4 legs failed identically.
    The two wrong-hash checks are NOT evidence either way in
    this VM — they pass because the gate itself refuses the
    connection.
    Fix/rule: no code fix exists or is needed; the legs rerun
    for real on the frozen trees, unchanged, if the owner flips
    `other_tcp` to Ask and approves the connections. Until then
    every battery in the era records them at the worst honest
    number (4 FAIL) under the owner's named exception — they
    were never edited away, and "no build on red" was applied
    as: the only red of record is these 4, named with their
    evidence in every fence.

13. **He installed the wrong of two builds; three face defects
    named from the screenshot** (2026-11-16 00:13–00:24 EST).
    Symptom: the screenshot is the merge-fix build (v14.1.0 /
    vc55, WebView face) — "I wanted my ui and your framework
    with out the webview I wanted the other way": the build he
    wants is the native framework rebuild (v15.1.0 / vc56),
    which installs forward over vc55 (same app/signer, data
    carries). The two downloads had landed 12 minutes apart.
    Defects named from his screenshot of the installed build:
    (1) the bottom tab bar renders as a light grey strip against
    the dark app, labels washed out, stray glyphs overlapping
    the labels; (2) the composer carries two microphone icons
    side by side; (3) the header is crowded (menu, pairing text
    and logo competing).
    Disposition in these logs: the three defects are named as
    evidence; a fix build for them is **not in the records** in
    the 2026-11-14…16 logs.

14. **Smaller episodes, one line each (symptom → cause → fix):**
    - The curated memory file was truncated to 0 bytes by a
      parent edit and then refused further writes (2026-11-13)
      → the memory index + dated logs hold the full record;
      restore the curated file from those sources.
    - Her browser on his PC could not start (2026-11-13/14
      screenshots) → Node.js is not installed on the PC → the
      one-time browser-setup step is owed; the same shots show
      mojibake in her replies ("Iâm" for "I'm") → a
      text-encoding cleanup owed.
    - A pasted bare tunnel address (in the 100.64.0.0/10 range)
      was met with "what do I do with it" → she did not
      recognise it on sight → working instruction given ("that's
      my phone's tunnel address — save it") + a fix filed so a
      pasted tunnel address is recognised and saved without
      being told (shipped in PC v1.10.1: 15/15 logic cases in
      that build's record).
    - First upload attempt for one delivery returned an empty
      server reply (no link) → reported to the owner as-is; the
      retry verified byte-perfect (size exact, server MD5 ==
      local MD5).

---

# Contradictions and record conflicts found

1. vc95's base: STEERING.md charters the frozen vc93 tree, then
   records the parent's own correction — that tree had been
   deleted by the post-vc94 cleanup before the lane staged its
   copy, and the build actually ran on the v15.5.7 (vc94) source.
   Both statements stand in the same steering file; the later
   one governs.
2. vc102's docs census: the correction is recorded as
   30 → 31 → 32 in one motion — the vc101-frozen base already
   carried router.md, so the first step of the pin's own
   arithmetic was stale when the correction was written. The
   fence records both steps rather than smoothing them.
3. vc109's identity: lane number 109, shipped versionCode 116,
   base tree vc112 — three different numbers for one build, all
   correct under the freeze-order versionCode ruling, and a
   standing trap for any reader who assumes lane = code.
4. The battery results header reads `"build": "vc99"` in every
   lane from vc100 through vc106 (inherited harness string,
   named cosmetic in every fence; no fixture reads it). The
   recorded suite counts and PASS/FAIL numbers are unaffected,
   but the header alone would misattribute every battery in
   the era.
5. vc107's SONAME census exists in both forms on disk: a raw
   FAIL (one name, `libaaudio.so`) and an extended PASS (the
   name recognised as OS-provided). Both outputs are preserved;
   the PASS is a coordinator judgment call recorded pre-freeze,
   not a re-run that came back green on its own.
6. vc108's budget: the design of record derives 72,000 chars;
   the shipped constant is 78,000 by coordinator ruling on a
   re-measured census. The fence states the ruling and its
   arithmetic; a reader of the design alone would cite the
   wrong number.
7. vc101's vault census: the capabilities master said 23 slots
   while the shipped truth was 13 + 1 new = 14 (stale since
   vc94). Corrected in vc101's own build, with the drift named
   in the row.
8. vc109's wire shape: the design (and the lane's dispatch
   brief) assumed the chat/completions endpoint; the live pin
   taken at lane open prescribes the dedicated Image API, and
   the build follows the pin. The fence supersedes the brief's
   wording explicitly.
9. Delivery status wording: every lane fence in this era says
   "not uploaded / not delivered" (the coordinator never
   uploads), while the 2026-11-19/20 daily logs record each of
   these builds as delivered by the parent afterwards. Both are
   true at their timestamps; the fence alone understates the
   final outcome.
10. The 2026-11-14…16 logs contain no vc95/vc100–vc109 entries
    at all, despite being the dates named for this era — this
    era's builds all froze on 2026-11-19/20. Any citation of
    these lanes to a Nov 14–16 log would be fabricated; the
    lane records are the source of record.
