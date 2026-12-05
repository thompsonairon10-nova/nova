# NOVA — THE CODING AND DEBUGGING RECORD

**What this is:** the complete record of how Nova was coded and debugged on the
build line from build 44 to build 65 — every build, every check run on the
baked file, every defect with its root cause and fix, every failed attempt and
dead end, and the lessons they left behind. It is written so Nova can learn
from it: the passes are here, and so are the failures, unsoftened.

**How to read it:** Part 1 is the per-build ledger. Part 2 is the debugging
casebook — the big defect stories told whole. Part 3 is the record of the
tests the owner ran on Nova herself. Part 4 is the full audit of coding and
debugging attempts: approaches tried and rejected, reds that were not real,
re-pins and their reasons, lanes that stopped or reversed. Part 5 is the
lessons, each with its take-away line.

**Standing facts of the line:** every shipped build carries the same signer,
certificate SHA-256 `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6`
(written `0c18ffe6…` below). The checks run on the **baked binary** — the file
that actually ships — never on an unstamped tree. One suite stands not-ok on
nearly every build in this record: **vc102-link-check**, the owner's named
exception — its four legs open live sockets, and Java TCP is blocked in the
workshop virtual machine, so the legs fail for a reason that is not Nova's
code. It is named once here and not re-litigated per build.

**Where the record thins:** the daily logs for 2026-11-10 → 2026-11-19 were
deleted by the owner's Scope A order on 2026-11-22. Builds before 44 are
therefore covered only by the distilled facts that survive in the curated
memory, and this record starts at 44, where the surviving evidence is whole.
Anything the sources could not support is marked **NOT VERIFIED** rather than
smoothed over.

---

# PART 1 — THE PER-BUILD LEDGER, BUILDS 44–65

## 44 — v15.5.44, versionCode 136 — THE LOOP BUILD
- **Coded:** one unified loop for coding + debugging (work sorted at the door,
  a snapshot after every step, raw tool output never reaches chat); Plan/Build
  mode removed entire; the logo page gone; the steps line under the logo
  reconciled to one implementation.
- **Checks on the baked file:** 137 suites, only not-ok vc102-link-check;
  8,127 checks passed; grudge gate 11/11; both removal censuses ALL PASS;
  AttachFixture's 2 quota legs discharged 77/77 standalone. Source scans
  G1–G4, the name scan, and the bridge census PASS at freeze.
- **Defects:** none named against 44 in the sources — NOT FOUND. (Later note:
  its baked file, 581.81 MB, was found stranded fully-downloaded in Chrome's
  sealed storage — evidence for defect 9, not a defect in 44's code.)
- **Delivery:** DELIVERED 2026-11-22.

## 45 — v15.5.45, versionCode 137 — THE SIX-PICK BUILD
- **Coded:** six changeable model picks (Main, Voice, Image, Video,
  Automation, Phone), each a main model plus three fallbacks; any provider's
  model in any pick.
- **Checks on the baked file:** 8,190 passed, only not-ok vc102-link-check;
  the six-pick suite 116/0; grudge 11/11; censuses ALL PASS in-run and
  standalone.
- **Defects:** the freeze run showed 5 fails; the 5th (a bundle-hash leg) was
  adjudicated slot contention — another lane re-staged mid-run — and
  discharged standalone 135/135. Not a production defect.
- **Delivery:** DELIVERED 2026-11-22.

## 46 — v15.5.46, versionCode 138 — PROVIDERS API
- **Coded:** the Providers API form in its final shape — a Settings tab with
  two tabs only (OpenRouter / Local, exactly one on), six owner-editable
  sections (Main, Hands, Voice, Image, Video, Audio); the Phone pick and the
  old nova1 surface removed entire; Ember as the first-open seed; talk-back
  thinking wired.
- **Checks:** the first freeze run was RED and no bake was taken from it
  (7,842 passed / 24 failed — 4 the vc102 legs, 20 in six roots below). After
  the freeze fixes: 8,250 passed on the proof build and on the baked file,
  only reds the 4 vc102 legs; censuses ALL PASS; bundle hashing MATCH.
- **Defects + root causes + fixes (all six roots):** (A) the freeze shipped a
  stray 62nd document whose line 5 also tripped the name scan — its six unique
  entries were merged into the proper decisions document, the stray deleted,
  the census returned to 61, name scan 0 hits. (B–E) four check pins described
  the *old* surfaces (a fresh-MAIN seed pin vs the owner's Ember rider; a seat
  renamed and re-headed by the owner's word; a census still enumerating the
  removed nova1 walk legs; a census naming the replaced tabbed surface) —
  each re-pinned pre-freeze with the owner's sign-off and its reason at the
  pin. (F) one Plan-mode phrase absent from a rewritten document —
  adjudicated an acceptable drop, the subject having been removed by the
  owner's order in 44. The code was never bent to fit a pin.
- **Delivery:** DELIVERED 2026-11-22, MD5 `83da153b…`. The owner's phone
  report: installed, "runs so smooth now."

## 47 — v15.5.47, versionCode 139 — ASSISTANT FACE + STEP BUBBLE
- **Coded:** the assistant face (reads another app's screen when called up;
  what it reads arrives in chat as a shown send; it writes nothing to the
  store) + the step line in its final form: a soft pill bubble under the logo,
  light-silver words, the whole sentence always shown, short and to the point.
- **Checks on the baked file:** 8,282 passed, only the 4 vc102 legs red;
  censuses ALL PASS; bundle hashing MATCH.
- **Defects:** none named against 47 in the sources — NOT FOUND. Note: all
  eight phone-report defects fixed in build 50 were *reported while running
  47*; they are recorded under 50, where the fixes landed.
- **Delivery:** DELIVERED 2026-11-22, MD5 `9d150354…`.

## 48 — v15.5.48, versionCode 140 — CHAT RENDER
- **Coded:** blue links on every render path; semantic code colours; live
  in-chat diffs (added green / removed red, streaming at 2,000 ms per line);
  the TURN GATE whole — answer straight by default, read files only when the
  ask is about the owner's files, an exact quote, or a private fact.
- **Checks on the baked file:** 8,388 passed, only the 4 vc102 legs red; the
  chat-render fixture 105/105; censuses ALL PASS; bundle hashing MATCH.
- **Defects + fixes (from the prepared lane's proof retry, 101/104 → closed):**
  one fixture-side bug (span offsets measured over visible text; production
  was right — the fixture was fixed); one genuine production gap (inline code
  carried no language and rendered without semantic colours — inline code is
  now tokenized with Kotlin as default in production); one case mismatch only
  (a gate sentence verbatim except its capital — the pin was re-pinned to the
  verbatim production sentence).
- **Delivery:** DELIVERED 2026-11-22, MD5 `c9950ff1…`. Device counter-proof:
  live diff streaming seen working on the owner's phone.

## 49 — v15.5.49, versionCode 141 — PHONE HANDS
- **Coded:** the `phone_hands` tool (35 tools total; a fresh screen read
  before every touch; consequential touches gated by approval; a 12-step
  cap), the "Her hands" card, and the manner rider (QUIET by default / LIVE,
  one shared setting, a first-drive card that asks once, the Settings switch
  as master). Speech-to-text was deliberately NOT in 49, by the owner's word.
- **Checks on the baked file:** 8,004 passed, only the 4 vc102 legs red; the
  phone-hands fixture 65/65; censuses ALL PASS; bundle hashing MATCH.
- **Device defects found (owner's phone reports; fixes rode 51):**
  (a) **the hands state misread** — the "Nova hands and eyes" accessibility
  switch WAS on, but Nova reported it off/blocked, so her hands never tried
  the job; a fault in her door-state read (see Casebook 3). (b) **the
  retry/wall loop** — she kept going into a wall and should have stopped
  sooner; a hard block must stop a drive at once. (c) **the manner never
  engaged** — a job ran in neither manner nor asked; later narrowed by the
  owner: the first-drive card DID appear in a later run, so the standing
  defect is (a) + (b), plus a new requirement — the QUIET/LIVE switch must
  live in the Permissions tab, changeable any time, effective on the next
  drive. Positive proof on 49: the approval gate presented on a consequential
  touch, as designed.
- **Delivery:** DELIVERED 2026-11-22, MD5 `1e2d9bd4…`.

## 50 — v15.5.50, versionCode 142 — DEFECT FIX + SIX GATES + WHISPER EAR
- **Coded:** all eight phone-report defect fixes (delivery that proves itself
  by byte count + read-back hash before it claims VERIFIED; the grounding
  settle-checkers and connection-state silence; scroll Stage A — in-place
  live-tail updates, memoized bodies, a bitmap cache; chat-bar kick-out
  fixes — nav-cause journaling, per-chat drafts that survive; icon
  pressed-state cleanup; mic restore; the extended stop grammar; the Whisper
  ear as lead dictation) + the Six Gates (Rank / Stop / Sort / Permission /
  Lookup / Honesty) with the blind fold-in deleted entire.
- **Checks on the baked file:** 145 suites, 8,231 passed, only the 4 vc102
  legs red; the four new suites 225/0; the chat-render regression 105/105;
  censuses ALL PASS; bundle hashing MATCH. The freeze's round-1 showed 14
  non-exception reds, dispositioned pre-freeze: 1 production root fix (a
  receipt line's literal check-mark removed) + 13 gate-expectation re-pins,
  each with its reason.
- **Attempts:** bake attempt 1 died at signing on the disk quota (the lane
  held three tree copies); remedied under the sweep law; attempt 2 clean.
- **Device defects found on 50:** (i) a mid-run question was folded, not
  answered — "Why u taking sp long" during a Bluetooth job got the canned
  fold line; the STOP branch had landed, the Sort gate's QUESTION branch had
  not (see Casebook 8). (ii) the carried source library read EMPTY on 50
  (see Casebook 6). (iii) the scroll lock at send time was reported later,
  running 51 — Stage A did not cure the send-time lock (see Casebook 2).
- **Delivery:** DELIVERED 2026-11-22, MD5 `9a05bf4a…`.

## 51 — v15.5.51, versionCode 143 — SHARPENING + THE 49-HANDS FIXES
- **Coded:** the sharpening set (pinpointing, screen knowledge, the grading
  rig 11/11) + the three 49-hands fixes + crash-path guards at every public
  entry of the accessibility service + mid-run questions answered in place
  from live state + thinking out loud in its approved shape (live, regular
  full-strength text, no label, never disappears) + the QUIET/LIVE switch in
  Settings › Permissions on the one shared setting.
- **The hands fix, root cause + fix:** the state read now comes from the
  system's own enabled list and speaks three truths — connected /
  enabled-but-down / off; enabled-but-down is reported as "may have stopped
  or crashed," never as "isn't turned on"; the wall classifier matches her
  own shipped wordings, and a BLOCKED ends the drive at once.
- **Checks:** freeze run 8,240 passed / 4 failed; the baked file's checks in
  two partitions 6,837 + 2,990 passed — the only reds anywhere the 4 vc102
  legs; censuses ALL PASS; the hands-state fixture 28/28.
- **Incident, disclosed:** the first final-tree bake passed everything, but
  its file lived only in the bake tree's output and the harness slot, and
  both were swept in disk-quota purges. The shipped file is a RE-BAKE of the
  identical frozen source (only the build-random key mask differs), with the
  full checks and censuses re-run on it before upload.
- **Device defects reported running 51 (fixes owed later, not defects of 51's
  making):** Linux terminal access blocked (a preparation lane was cut; the
  fix rode 53); the scroll lock in its sharper form (Stage B preparation was
  dispatched; it became 54); a step still marked `running` after its turn
  ended (the hung-step defect; fixed in 53).
- **Delivery:** DELIVERED 2026-11-22, MD5 `035e5466…`.

## 52 — v15.5.52, versionCode 144 — MEMORY BUILD / THE VAULT
- **Coded:** the Obsidian vault as her home (plain Markdown notes; the
  owner's edits win) + the memory law (nothing files unasked; save only on
  his word, summarized — the good kept, the rest deleted) + the owner-asked
  delete flows + storage caps (a 64 MB snapshot byte cap, dedup, pruning) +
  the name rule (an unknown name is checked for what it actually is before
  answering or acting) + the source-path fix for the empty-on-50 carriage
  defect.
- **Checks on the baked file:** 149/149 suites; 4,025 + 4,287 passed in two
  partitions; only reds the 4 vc102 legs; censuses ALL PASS; grudge 11/11.
- **Disclosed:** one fixture's stream-apk pair read red in full runs — its
  own receipt said "Disk quota exceeded" (parallel lanes eating the VM
  quota); the legs were discharged directly against the baked file, all
  hashes equal. Environmental, named plainly.
- **Delivery:** DELIVERED 2026-11-23, MD5 `4a57dfed…`.

## 53 — v15.5.53, versionCode 145 — THINKING FILTER + TERMINAL FIX + HUNG STEP
- **Coded:** the thinking filter (kind-filtered thinking; the evidence order
  — loaded context → saved memory → actual files → live source — with the
  owner's phone report overruling everything) + the terminal-access fix +
  the hung-step fix.
- **Defect + root cause + fix (hung step):** the diff step's settle trailed
  the terminal append whose snapshot had already persisted the step as
  "running." Fix: a turn-end sweep settles any running step of the ending
  turn before the snapshot, with a verification read, and a failed settle
  journals itself. The terminal fix's root cause is recorded in the sources
  only as "RC-1" — a fuller description is NOT FOUND. One check pin had
  asserted the RC-1 defect's own behaviour; it was re-pinned and discharged
  standalone 67/0.
- **Checks on the baked file:** 152 suites, 150 ok; only reds the 4 vc102
  legs plus the re-pinned item above; 3 gate-expectation corrections made
  pre-delivery with their reasons in the fence; the thinking-filter +
  terminal fixtures 63/63; the hung-step fixture 20/20.
- **Delivery:** DELIVERED 2026-11-23, MD5 `8b2694cb…` — the upload first
  timed out on the approval card (the freeze's attempt and the first retry);
  it completed on the owner's word to retry.

## 54 — v15.5.54, versionCode 146 — SCROLL BUILD — KNOWN-BROKEN ON DEVICE
- **Coded:** scroll fix Stage B — one standing list view for the chat's life,
  rendering reconciled by diff instead of rebuilt whole; the old rollback
  apparatus deleted; scroll decisions byte-identical.
- **Checks on the baked file:** the run of record completed end to end,
  7,389 passed; reds accounted: the 4 vc102 legs + ~100 disk-cluster reds,
  every one discharged as environmental by standalone re-runs (all PASS) +
  5 location pins re-pinned by the finisher, location only, with the named
  sign-off in the lane's fence record.
- **Defects:** (i) the ~100 disk reds — root cause: /tmp filled to 100% by
  365 stale fixture temp dirs the check runners create and never clean (see
  Casebook 4). (ii) **THE LAUNCH DEFECT, found after 55 shipped: 54 and 55
  both flash-close on launch** (see Casebook 1). The regression is 54's;
  55 is documents-only on top of it.
- **Delivery:** DELIVERED 2026-11-23, MD5 `7baf0409…`, 582,497,294 B. The
  delivered file still carries the launch fault — the fix is in 56, not in
  a re-issue of 54.

## 55 — v15.5.55, versionCode 147 — LD-1 — KNOWN-BROKEN ON DEVICE
- **Coded:** documents only, NO production behaviour changed — every standing
  rule reduced to one home (a 46-entry register), thresholds homed on the
  policy side, the seeding law and docs-mirror default homed.
- **Checks on the baked file:** 8,462 passed / 6 failed; 152/153 named suites
  ok (the sole false suite vc102-link-check); reds = the 4 vc102 legs + one
  fixture's stream-apk pair, discharged environmental (a "Disk quota
  exceeded" receipt + a fresh-store hash match); censuses ALL PASS; grudge
  11/11; NO gate-expectation corrections. Disclosed: the quota wall stood
  hard all freeze (the bake completed via the build script's own segments),
  and the full check log of the run of record was lost to a /tmp sweep — the
  tally and the results file survive.
- **Device defect:** the owner, by voice call: "the 55 is closing me out" —
  then widened: 54 AND 55 "flash open and close… before they even open up."
  55 was later exonerated as a source (146→147 is a stamp + 12 documents,
  zero code delta; two of its dex files byte-identical) — it inherited 54's
  fault.
- **Delivery:** DELIVERED 2026-11-23, MD5 `4665570f…` — the same
  fault-carrying file, plainly labelled NOT fixed; the fix was baked into 56
  and carried forward.

## 56 — v15.5.56, versionCode 148 — LD-2 + THE LAUNCH FIX
- **Coded:** LD-2 input quarantine at every machine seam (every connector
  payload, web-search record, and import examined before it is believed;
  failures held in a quarantine archive with an append-only index; refusals
  name the quarantine id) + two carried documentation divergences settled on
  shipped-code evidence + **THE LAUNCH FIX**: the official
  customview-poolingcontainer 1.0.0 library (hash-verified against the
  maker's repository) vendored in, one build-script union line, one
  generator entry; no production source changes.
- **The guard born here:** a permanent dex-closure check that FAILS on the
  first bake (on exactly the missing library) and PASSES on the shipped file
  (defined 11,243; beyond-baseline 0). Six pre-existing undefined references
  were baselined by name — measured on build 53's shipped file, which
  launched on device carrying exactly those six: named debt, not a wildcard.
- **Checks on the re-baked file (FULL run; the fast lane stood revoked):**
  155 suites / 154 ok (sole not-ok vc102-link-check); 28 suites ALL PASS on
  standalone discharge including both censuses; grudge 11/11. Shortfall
  disclosed: one fixture's stream-apk pair was discharged on environmental
  evidence only (a "Disk quota exceeded" receipt; the positive probe could
  not land) — the positive probe is still owed.
- **Bakes:** bake 1 (MD5 `8b075362…`) still carried the launch fault; it was
  never delivered or uploaded and was replaced in place by the re-bake
  (MD5 `39329c15…`). Both hashes stand in the freeze report.
- **Delivery:** NOT delivered — an internal step of the line under the
  owner's one-full-build decision (2026-11-23). Device legs owed include
  the cold-launch proof.

## 57 — v15.5.57, versionCode 149 — LD-3
- **Coded:** LD-3 — a snapshot taken inside the call/tool emission (a
  snapshot stamp in the steps/tool path) plus the append-only audit
  envelope. One preparation root-fix: the snapshot stamp had pushed a line
  outside a check's pinned 600-char window; the stamp was compacted in the
  production file — the check was never edited. A fuller freeze-level scope
  enumeration is NOT FOUND in the sources searched.
- **Checks on the baked file:** full run — 156 named suites / 29 direct legs
  / 185 executions; 155 suites ok; 8,478 passed / 6 failed (the 4 vc102 legs
  + 2 more, named in the freeze report; the 2 names are NOT FOUND in the
  sources searched for this record).
- **Defects:** none named against 57 in the sources — NOT FOUND, other than
  the 2 unnamed in-run fails above.
- **Delivery:** NOT delivered — internal step only. Frozen 2026-11-23; the
  baked file stands at MD5 `67fa00b8…`, 582,566,926 B, signer 0c18ffe6….

## 58 — v15.5.58, versionCode 150 — PACKETS + AUTOREPLY + PINPOINT + VAULT + LEARNING
- **Coded:** five merged scopes — snapshot packets for sends, connector
  writes, and purchases, hash-chained in an archive; an autonomous-reply
  rules engine with writing-pattern learning; the pinpoint rule (classify
  before staffing, a gate at the tool-execution seam); vault completeness
  phase 1 (the library as vault nodes — documents, skills, 681 Linux tools,
  11 languages, 20 layouts); the universal learning law (an end-of-job
  learning pass keeps the good and the bad as lessons and deletes the rest).
- **Checks on the baked file:** 161 named suites / 160 ok merged. The run of
  record: 157 ok, 8,617 passed / 10 failed; standalone discharges 323 passed
  / 0 failed. Sole merged not-ok: vc102-link-check (the owner's exception).
  The run's other fails discharged standalone ALL PASS: one fixture on tmpfs
  space (environment), and three whose packaging staging had moved/deleted
  the source/index bundles (environment — the bundles were restored
  byte-identical from the shipped file). An earlier run was discarded whole:
  337 stale fixture temp dirs filled the 512 MB /tmp to 100% and 36 suites'
  disk legs died — environment, not code (see Casebook 4).
- **Dex + censuses:** dex closure ALL PASS — defined 11,351, referenced
  12,773, undefined 6 = baseline, beyond-baseline 0, the pooling-container
  class DEFINED. All three removal censuses ALL PASS in-run. Grudge 11/11.
- **Defects + fixes (all pre-freeze, from run 1):** a document rider carried
  pronouns the de-owner law forbids → rewritten and verified 0 in the baked
  file; the permanent budget cap of 79,000 was exceeded (79,250 worst case)
  → the cap re-derived to 80,000 with its pins; the documents census moved
  61→62 as a new product document landed → six fixtures re-pinned; a
  documentation-map entry was missing for that document → added. No check
  was edited to turn red green.
- **Delivery:** FROZEN-INTERNAL, MD5 `3061fa6d9a5a454c4895666abc4115a7`,
  582,747,312 B — not uploaded.

## 59 — v15.5.59, versionCode 151 — THE PHONE-POWER SET
- **Coded:** the upgraded helper (its state named in plain words — down
  states named, a one-step restart offered; a "Her helper" card in Settings
  › Permissions); deep access via secure settings (airplane + location
  flips, each judged by re-reading the setting, never by the command's say;
  a "Her rooted permission" card with its one-time grant walkthrough); the
  Bluetooth supplement (the adapter road first — quiet-only, grant-gated);
  the hotspot direct road (its state read from the system, corroborated by a
  second read); Appium as KNOWLEDGE ONLY — five vault knowledge nodes,
  nothing of Appium runs (see Part 4).
- **Checks on the baked file (run 4):** 163 named / 162 ok. Sole not-ok:
  vc102-link-check (the owner's exception). New suites: the secure-settings
  check 122/122, the helper check 44/44. Run 3 (on the first bake) showed 6
  not-ok: vc102 + three legs that were environment (staging + quota
  scratch) + the real breaks corrected below. Run 2 died: the 512 MB /tmp
  filled to 92%.
- **Dex + censuses:** dex closure ALL PASS — defined 11,367, beyond-baseline
  0, pooling-container DEFINED. All censuses ALL PASS in-run. Grudge 11/11.
- **Defects + root cause + fix:** a tool description grew 995 → 1,550 chars
  and pushed the all-connected tool array to 45,485 — over the 45,050 cap,
  a runtime defect (the safety valve sheds tools) → the description was
  trimmed in the production file to 1,077 chars with every chartered fact
  and phrase pin kept; final array 45,012 ≤ 45,050. This superseded the
  first bake (its MD5 `df15c67b…` was deleted pre-freeze). Four further
  expectation re-pins were made pre-freeze, each with its reason at the pin.
- **The hands misread, closed here:** the fix for the build-49 device defect
  ships in this line — the hands card reads three states from the system's
  own truth (see Casebook 3). (The exact identifier for the three-state read
  does not appear in the 59 freeze report — NOT FOUND there; the three-state
  behaviour itself is what 51 had already shipped from the system's enabled
  list, and 59's report records the card's three-state read as the loud fix.)
- **Delivery:** FROZEN 2026-11-23, MD5 `bc15d570f872d692b452feb16686d65f`,
  582,796,464 B; delivered on the owner's urgent order (GoFile record in the
  handover manifest).

## 60 — v15.5.60, versionCode 152 — SELF-VIEW
- **Coded:** the `self_view` tool (look / shot / open / set over her own
  interface), the 36th and last tool in the list; a look reads her own
  window only (300 nodes, digit runs masked, an honest BLOCKED off-screen);
  a shot lands in Pictures/Nova with an attach record; a set is proven by a
  look-before and a look-after.
- **Checks on the baked file (run 4):** 164 named / 163 ok. Sole not-ok:
  vc102-link-check. The self-view fixture 59 passed / 0 failed; the
  tool-loading check ALL PASS (118 checks); the suite map 164/29/193. Run 1
  was discarded: /var/tmp (a 2.0 GB tmpfs) sat at 100% from the closed 59
  lane's staging — environment.
- **Dex + censuses:** dex closure ALL PASS — defined 11,380,
  beyond-baseline 0, pooling-container DEFINED. Censuses ALL PASS in-run;
  the two removal censuses also ALL PASS standalone.
- **Defects + root cause + fix:** run 2 on the first bake showed 20 red
  checks outside vc102 — ALL census/registry consequences of the chartered
  tool landing, no production-behaviour defect. Fixes, pre-freeze: census
  re-pins measured from the shipped code; the tools budget re-derived in
  code from 45,050 → 47,250 (measured max 47,013 + the standing margin
  rule) — this superseded the first bake; one check's tokens pinned in
  callable forms (a false positive on the new tool's names); the
  tool-contracts document moved with the tool (a root fix in shipped docs).
- **Delivery:** FROZEN-INTERNAL, MD5 `dbdd25f3e82c5277fa89361264fa2045`,
  582,825,136 B — not uploaded.

## 61 — v15.5.61, versionCode 153 — CLI-ANYTHING
- **Coded:** the `cli_hub` tool (list / info / run / install), the 37th and
  last tool; a bundled hub of 418 members (hash of record `33dff4dd…`) with
  103 command-line tools named and a first set installed (a diagram tool, a
  2D-avatar tool, an intel watcher); a fourth Linux setup leg; reads
  unguarded, run/install guarded as file-family work.
- **Checks on the baked file (run 2):** 165 named / 164 ok. Sole not-ok:
  vc102-link-check. The cli-hub check: 53 checks / 0 failures. Run 1 on the
  first bake showed 13 not-ok = vc102 + 11 census-consequence suites + the
  one genuine defect below.
- **Dex + censuses:** dex closure ALL PASS — defined 11,389,
  beyond-baseline 0, pooling-container DEFINED. Censuses ALL PASS in-run
  and standalone. Grudge 11/11. The documents census moved 62→63.
- **Defect + root cause + fix (genuine, in shipped code):** the hub's list
  command exited 1 — the hub serves its registry cache only in envelope
  form (`{"_cached_at":…, "data":…}`); the staged setup leg had seeded raw
  registry copies, the hub read them as no cache, fell to a network fetch,
  and died. Fix: the cache seed now wraps the raw registry in the envelope
  and both caches are written through it; the fixture gained a pin on the
  envelope form. Also the tools budget re-derived 47,250 → 48,400 (measured
  max 48,140) and census re-pins under the charter's sign-off.
- **Delivery:** FROZEN-INTERNAL in the freeze report's own words, MD5
  `6d47cdc3fa984d3b25b67173ac76f184`, 588,739,904 B; the first bake
  (`fa33d67a…`) was superseded and never delivered. (The handover manifest
  records 61 as sent on the owner's word the same day; both statements stand
  in their own records.)

## 62 — v15.5.62, versionCode 154 — THE ROLLBACK FIX
- **Coded:** the rollback fix only (owner's defect report, 2026-11-23:
  "The roll backs is still counting up"). One production file changed plus
  its fixture; suite counts 165/29/194 → 166/29/195; no tool or document
  census movement.
- **Defect + root cause + fix (genuine):** every bottom pin in the chat was
  `scrollToPosition(last)`. On the vendored list library, that call on an
  already-laid-out view TALLER than the viewport anchors the item's TOP to
  the viewport top (proven from the shipped library's own bytecode) — once
  a streaming answer outgrew the screen, each growth tick teleported the
  view to the answer's first line; scrolling back re-armed follow, and the
  next tick teleported again. Fix: pure seams compute the pin plan and the
  remaining delta; the pin now seeks only when the last item is not laid
  out, then a posted settle scrolls by exactly the remaining delta; all
  four call sites rewired; exactly one executable `scrollToPosition`
  remains (the seek leg). The rollback fixture passes 23/23, including a
  tall-tail witness that lands the old primitive on the tail's TOP in the
  same geometry (see Casebook 2).
- **Checks on the baked file (run 4):** 166 named / 165 ok. Sole not-ok:
  vc102-link-check. Runs 1 and 2 were both invalidated by the environment
  (see Casebook 4): run 1 — /var/tmp at 100% mid-run (a closed lane's 1.4 GB
  of fixture scratch, never cleaned, plus this run's 631 MB), 169 "No space
  left" writes, census captures empty and recorded as fails, the results
  file assembled empty, the grudge gate reading 5 grudges UNMAPPED — freeze
  blocked, no shipped-code defect implicated; run 2 — both mounts swept
  first, but the 512 MB /tmp filled DURING the run with the check run's own
  accumulated temp dirs. Run 3 (the first environmentally sound run) showed
  three further not-ok suites — all stale pins on the old pin primitive's
  literal form / extraction window, corrected pre-freeze with reasons at
  their pins; no shipped code changed, the binary byte-identical, no
  re-bake owed; run 4 confirms all three ok.
- **Dex + censuses:** dex closure ALL PASS — defined 11,390,
  beyond-baseline 0, pooling-container DEFINED. Censuses ALL PASS in-run
  and standalone. Grudge 11/11.
- **Delivery:** FROZEN 2026-11-23, MD5 `f41aa17d5afc86fff9e7e925b22788b6`,
  588,739,904 B; delivered on the owner's word at freeze.

## 63 — v15.5.63, versionCode 155 — SNAGA + THINKING BULLETS + THE BLANK FIX
- **Coded:** three scopes — (1) Snaga: a `snaga_bridge` tool, the 38th and
  last; runtime tool creation in a sandbox (a real Python runtime proven
  on-device by a registry round-trip; the WASM road honestly reports its
  toolchain missing); a fifth Linux setup leg. Sandboxed tool creation is
  NOT self-rebuild. (2) Thinking summary bullets: the thinking display
  becomes a summary of ≤3 bullets (4 absolute max), first–spread–last over
  deduped sentences, 120-char word-boundary cuts; the stored thinking text
  is never rewritten. (3) The blank-screen fix: one hunk in the activity's
  `show()`.
- **Defect + root cause + fix (the blank screen, genuine):** `show()`'s
  leave-chat leg called `removeAllViews()` on the chat host on EVERY
  navigation away, permanently detaching the one standing list view — the
  chrome drew, and the message area rendered into a detached view: blank.
  Fix: the chat-host leg is visibility-only (visible on chat, gone
  elsewhere); navigation never detaches it. The blank-return fixture passes
  21/21.
- **Checks on the baked file (one run):** 169 suites / 165 ok. Not-ok,
  classified: vc102-link-check (the owner's exception); a linux-setup check
  leg — STALE PIN (the pin enumerates 4 boundary catches; the chartered
  fifth Snaga leg adds a 5th in the identical pattern; build 61 set the
  3→4 precedent); a thinking-fixture change — STALE PIN superseded by the
  charter itself (the pin asserts NO summary form; this build's chartered
  scope IS the summary form, and its own fixture passes); a theme-fixture
  leg — STALE FORM PIN (the substance stands verbatim in code; the pin
  demanded 2 literal visibility strings where the blank fix writes 1
  conditional assignment; the blank fixture pins the new form 21/21); and
  two ENVIRONMENT ARTIFACTS under full-run load (a timing race on the
  saturated shared CPUs; a JVM that died silently) — both ALL PASS
  standalone. Totals 5,877 passed / 8 failed (4 = vc102). NO genuine
  shipped-code defect surfaced. Freeze debt: the three stale-pin re-pins,
  with the parent's sign-off recorded in the freeze report — fixture
  sources only, the binary untouched, no re-bake owed.
- **Dex + censuses:** dex closure ALL PASS — defined 11,397,
  beyond-baseline 0, pooling-container DEFINED. Censuses ALL PASS in-run
  and standalone (312 assets). Documents census 63 documents. Grudge 11/11.
  The Snaga fixture 69/0 in-run.
- **Delivery:** FROZEN + DELIVERED on the owner's word, 2026-11-23, MD5
  `ad795e36cab61f5698fd535ef9f37c2f`, 588,789,123 B, SHA-256 `cf1f11d8…`.

## 64 — v15.5.64, versionCode 156 — NEVER-FOLD CONCURRENCY ("SLOT 64")
- **Coded:** the never-fold build. A deterministic sort at the door —
  STOP / STATE-ANSWER / QUESTION / BEND (on positive evidence only) /
  ORDER / TALK. A question arriving mid-job is claimed at once as a
  read-only TALK turn on its own thread and answered in place, never
  touching the running job; an order becomes an independent job record
  through the scheduler (cap 2 per chat, queue depth 16, never dropped,
  never folded); job leases (shared-read / exclusive-write, 120-second TTL
  with heartbeat and reclaim); an audit record (10 of 11 events emitted;
  the 11th, job_superseded, un-emitted by design); the steps line follows
  the running SET and holds until the LAST open job settles; a stop fans
  out over the whole running set at all three doors. Tool census unchanged.
  Documents census 63 → 66 files.
- **Checks on the baked file (run 2 of record):** 170 named suites / 167 ok.
  Not-ok, classified: vc102-link-check (the owner's exception); a stop check
  — STALE WINDOW PIN (the leg reads 120 chars after the stop function and
  demands a literal assignment; the chartered stop fan-out rewrote the
  head, and the assignment now stands at offset 233, in the shipped form,
  on EVERY running turn — the behaviour stands stronger than the pin); a
  stream check — STALE WINDOW PIN (the leg demands a function inside a
  320-char window; the fan-out prologue moved it to offset 444; the
  fixture's own earlier precedent widened the same window for the same
  class). Both fail identically standalone — deterministic, not load noise.
  NO genuine shipped-code defect; no gate was edited. Freeze debt, for the
  parent's named sign-off: the two window re-pins (120→320; 320→640),
  fixture sources only, landing at the next freeze's registration. Run 1
  was killed mid-run by a runtime restart — environment, no defect
  implicated; run 2 ran after a fresh /tmp + /var/tmp sweep with TMPDIR on
  big-disk scratch. The concurrency fixture 52/52; the Snaga fixture 69/69;
  the thinking-bullets, blank-return, and rollback regressions ALL PASS.
  Build 63's three re-pins + this build's three pre-freeze re-pins all
  verified green in this run.
- **Dex + censuses:** dex closure ALL PASS — defined 11,423, referenced
  12,855, beyond-baseline 0, pooling-container DEFINED. Censuses ALL PASS
  in-run and standalone (315 assets). The documents census + sweep ALL PASS
  (66 documents); the name gates ALL PASS. Grudge 11/11. Registration:
  170 named / 29 direct / 199 executions.
- **One honest PARTIAL in the shipped documents:** the concurrency
  architecture document states plainly that no shipped creation path
  declares leases yet.
- **Delivery:** FROZEN + DELIVERED on the owner's pre-authorization,
  2026-11-23, MD5 `71044efead3319f07258037a4b485e41`, 588,838,593 B,
  SHA-256 `7d793009…`.

## 65 — v15.5.65, versionCode 157 — THE FULL APP — IN FLIGHT AT WRITING TIME
- **State at writing (2026-11-23, evening):** the merge is COMPLETE on one
  tree copy of the frozen 156 tree, stamped 157 / v15.5.65 — all twelve
  scopes in the tree, the whole-documents pass closed, the numbers
  re-derived once. NOT yet baked, NOT yet frozen, NOT yet delivered. What
  remains: check-suite registration with all signed-off re-pins, the final
  compile proof, then the bake of record, the full checks on the baked
  file, the freeze report, and delivery (pre-authorized by the owner).
- **The twelve scopes:** (1) doc-rewrite + lawmaking, with the Master Law
  Book as a governing document; (2) the phone wing (vault phase 2);
  (3) LD-5 data freshness; (4) the device-proof promotion gate; (5) the
  book wave — vc138 / vc135 / vc131 / vc134 / vc136; (6) self-drive +
  voice; (7) point-and-learn + packs; (8) presence; (9) defect 9 (her
  self-update road); (10) the app-build road fix; (11) self-maintenance
  (the Part 5 workflow, scoped as the four walls allow — see Casebook 10);
  (12) the question→job-card sort fix.
- **Checks on the merged tree so far (fixture runs at landing, as
  recorded):** doc-rewrite 39/39; the job-card sort fixture 20/20 and its
  sibling 72/72; phone wing 22/22; learning 86/86; LD-5 freshness 50/50
  after the documents pass (34/50 at code landing — all 16 reds were
  documents legs); the gate's Python suites 43/43 and its promotion fixture
  14/16 at landing (both reds documents legs); vc138 33/33 after the
  documents pass; vc134 51/56 at landing (5 reds documents legs); vc135
  37/39 at landing (2 reds documents legs); vc136 2,387/2,388 (1 red a
  documents leg); self-drive 209/209 (none of its 31 contingency re-pins
  needed); app-build 54/54; self-maintenance ALL PASS (M1–M12); defect 9
  43/43; presence 47/47 after the documents pass; tool-loading ALL PASS
  (118 checks) after the defect below.
- **Defect found at registration and root-fixed (genuine):** the tool
  arrays ended at `rewrite_doc` — the full arrays lacked self_drive,
  build_project, self_maintain, and nova_update, the four newest tools.
  Root-fixed in the production file, completed in shipped order. The
  numbers were then re-derived once on the merged tree: tools census 43;
  the tools budget 50,850 → 58,900 (measured all-connected maximum 58,662).
  See Casebook 9.
- **Documents pass:** the whole-documents pass CLOSED — 68 maintained /
  70 files on the documentation map; the governing branch carries the
  Master Law Book; the sweep for text casting the workshop as an authority
  inside Nova came back CLEAN. Census and window re-pins applied at their
  pins, each with its reason (including the two Vc88 window re-pins carried
  as 64's freeze debt, signed off by the parent).
- **Delivery:** owed and pre-authorized — it ships the moment it freezes
  clean. "Everything is done" is said only when 65 is delivered.

---

# PART 2 — THE DEBUGGING CASEBOOK

Each case is told the same way: the symptom, the investigation, the root
cause, the fix, and the check that now guards it.

## Case 1 — The launch crash (builds 54 + 55)
- **Symptom:** the owner, by voice call: 54 and 55 "flash open and close…
  before they even open up." Both builds had passed their full checks.
- **Investigation:** the delta 146→147 was a stamp plus 12 documents, zero
  code — so the fault was 54's, inherited by 55. The dex of the shipped
  file was read directly: it carried 3 method references to a
  pooling-container class — including from the list library's own
  constructor, invoked unconditionally on the chat face's first render —
  and defined ZERO classes of that library.
- **Root cause:** build 54 vendored the list library (RecyclerView 1.3.2)
  WITHOUT its transitive dependency, the customview pooling-container
  library. At first render the constructor touched the missing class →
  `NoClassDefFoundError` — an Error, not an Exception, so none of the
  codebase's catch nets could hold it → the process died before the first
  frame. Why the checks missed it: the dexer silently accepts dangling
  references, and nothing in the pipeline had ever loaded the baked dex
  under a real runtime — there was no launch record in any lane report.
- **Fix (build 56):** the official pooling-container 1.0.0 library,
  hash-verified against the maker's repository, vendored in; one
  build-script union line; one generator entry. No production source
  changes.
- **The guard now:** a permanent dex-closure check runs in every freeze
  from 56 on — it failed on 56's first bake on exactly this class and
  passes on every shipped file since (beyond-baseline 0 every time). Six
  pre-existing undefined references are baselined BY NAME, measured on a
  build that launched on device carrying exactly those six.
- **Lesson carried:** proof comes from the shipped file, loaded the way the
  phone loads it — a green check run on an unloaded dex proved nothing
  about launch.

## Case 2 — The chat scroll rollback (root-fixed at 62)
- **Symptom (first form, running 51):** when the owner sent a message he
  could not scroll until Nova finished — the scroll was locked for the
  whole working turn. His hypothesis, in his words: "its the memory context
  and roll backs." He was right on both counts.
- **Investigation (the scroll lane proved three mechanisms):** (1) a
  turn-start context reload re-walked the whole stored transcript every
  turn — a real cost, but a contributor, not the lock. (2) THE PRIMARY
  MECHANISM: every render rebuilt the entire chat — the working phase had
  no live tail, so every steps tick (150 ms) was a full rebuild, a live
  fade window added one every 50 ms, and ~30 transcript-changed sites
  called the render un-coalesced; each rebuild destroyed the scroll view,
  built a new one, and re-measured EVERY message view. (3) THE ROLLBACKS:
  every rebuild birthed a scroll view at position 0 — his in-progress
  gesture landed on a dying view — then a one-shot listener re-applied a
  full scroll-to-bottom after EVERY rebuild.
- **Fixes, in two stages:** Stage A (build 50) — in-place live-tail
  updates, memoized bodies, a bitmap cache. Stage B (build 54) — one
  standing list view for the activity's life; rendering reconciled by diff
  into notify operations; a scrolled-up reader's anchor is the layout
  manager's standing state, so "restore" makes no scroll call at all.
- **The sharper form, and its root fix (build 62):** the owner reported
  "the roll backs is still counting up." Root cause proven from the
  shipped library's bytecode: the bottom-pin call anchors a tall item's
  TOP to the viewport top — each growth tick teleported the view to the
  streaming answer's first line. Fix: seek only when the last item is not
  laid out, then settle by exactly the remaining delta. The rollback
  fixture's tall-tail witness lands the OLD primitive on the tail's top in
  the same geometry — the defect is reproduced by the check, not just
  asserted away.
- **The guards now:** the rollback fixture (23/23) and the Stage B fixture
  run in the standing checks; both passed in 63's and 64's runs.

## Case 3 — The hands state misread (reported on 49, fixed at 51, card closed at 59)
- **Symptom:** the "Nova hands and eyes" accessibility switch was ON, but
  Nova reported it off/blocked — so her hands never even tried the job.
- **Investigation:** a state-check fault in her hands/door-state read: the
  read conflated ENABLED with CONNECTED. Her own later self-diagnosis on
  50 found the deeper truth — the accessibility service was crashing /
  flapping, and two crash traces stood in her logs: the service could be
  enabled and still be down.
- **Root cause:** one boolean was asked to carry three different truths.
- **Fix (51):** the state is read from the system's own enabled list and
  spoken in three states — connected / enabled-but-down / off;
  enabled-but-down is reported as "may have stopped or crashed," never as
  "isn't turned on"; crash-path guards were added at every public entry of
  the service. Build 59 completed the card: the hands card reads its three
  states from the system's own truth.
- **The guard now:** the hands-state fixture (28/28 at 51) pins the three
  truths; a BLOCKED read ends a drive at once (the wall-loop half of the
  same defect — she "kept going into a wall… should have stopped sooner" —
  is pinned by the wall classifier matching her own shipped wordings).

## Case 4 — The fake reds: temp-space exhaustion (54, 58, 60, 62)
- **Symptom, four times over:** check runs drowning in reds that were not
  defects — ~100 disk-cluster reds at 54's freeze; a discarded run at 58
  (337 stale temp dirs, the 512 MB /tmp at 100%, 36 suites' disk legs
  dead); run 1 discarded at 60 (/var/tmp at 100% from a closed lane's
  staging); runs 1 AND 2 invalidated at 62 (run 1: a closed lane's 1.4 GB
  of fixture scratch in /var/tmp, never cleaned, + 631 MB of the run's
  own — 169 "No space left" writes, census captures empty and recorded as
  fails, the results file assembled empty, the freeze BLOCKED on an
  environment fault; run 2: both mounts swept first, but the 512 MB /tmp
  filled DURING the run with the run's own accumulated temp dirs).
- **Root cause:** the check runners create temp dirs and never clean them;
  /tmp and /var/tmp are small temp filesystems (512 MB and 2.0 GB); stale
  dirs accumulate across lanes and runs until every disk leg fails at once
  — and a failed census capture READS as a failed census.
- **Fix (standing law, in the workspace rules):** sweep stale fixture temp
  dirs from /tmp AND /var/tmp before every freeze's check run (and after
  long runs), and run the checks with TMPDIR pointed at big-disk scratch.
  At 62 the remedy was applied as an environment fix — the check script
  itself byte-untouched apart from its derivation; no gate was edited.
- **The discipline it taught:** a red is a claim, not a verdict. Every red
  is classified — genuine defect / stale pin / environment artifact — and
  an environment red is proven environmental (a standalone re-run, a
  receipt that names the cause) before it is believed or disbelieved.

## Case 5 — The disk quota wall (EDQUOT) and the lane-close sweep (2026-11-23)
- **Symptom:** the doc-rewrite lane finished its design and implementation
  but could not write its final report — every write failed with "Disk
  quota exceeded," fleet-wide, while the volume itself showed free space.
  The same wall had already killed build 50's first bake at signing (a lane
  holding three tree copies) and build 51's first bake file (swept while
  it lived only in two places), and build 55's freeze ran against it the
  whole way.
- **Root cause:** the per-user disk quota binds before volume free space —
  in bytes AND in file count. Closed lanes' working copies (tree copies,
  build outputs, snapshot tarballs) had piled up for days.
- **Fix:** the lane-close sweep — when a lane closes, its working copies
  are purged PERMANENTLY (never moved to trash: trashed copies still count
  against quota until they expire — proven the same week, when 16 GB sat
  in the trash, 14 GB of it one old toolchain copy). Kept at close: the
  lane's reports, fence, charter/design papers, the delivered artifacts,
  and the frozen tree of record. Exercised 2026-11-23 on the oldest closed
  lane: 19 GB → 308 MB, ≈18.7 GB freed; the blocked lane's write test
  failed before the sweep and succeeded after. Companion law: ONE working
  copy per lane — no duplicates "just in case."
- **The guard now:** the sweep is a standing rule of the workspace, and the
  quota is treated as the binding limit in every lane plan.

## Case 6 — The carried source library: live on 49, empty on 50
- **Symptom:** on 49, Nova probed her own Linux live and read her carried
  source index straight out of it — 261 files, ~6.3 MB, read-only, sizes
  and checksums — and named real contents unprompted. On 50, her own
  report said the same spot "came back empty"; a copy existed in shared
  storage that she could pull from.
- **Investigation + root cause:** the expected spot was bare after the 50
  install. The suspect of record (UNPROVEN in the sources): the install
  disturbed extraction; the extraction marker is keyed to versionCode, so
  re-extraction on the new code is the suspect. The mechanism was not
  proven to the standard of the other cases — this record says so plainly.
- **Fix:** the source-path fix shipped in build 52, in the same build as
  the vault (her library's permanent home). Recorded at the time as a
  defect owed to the next carriage build, and discharged there.
- **The lesson carried:** a carried library is a claim about the shipped
  file — it is verified by reading it out of the shipped file, the way the
  49 proof read it live.

## Case 7 — The blank screen (fixed at 63)
- **Symptom:** navigating away from chat and back could leave the message
  area blank while the chrome drew.
- **Root cause:** the activity's `show()` called `removeAllViews()` on the
  chat host on every navigation away, permanently detaching the one
  standing list view; on return, messages rendered into the detached view.
- **Fix:** the chat-host leg is visibility-only; navigation never detaches
  it. **Guard:** the blank-return fixture, 21/21, pins the new form — and
  when an older theme pin demanded the previous literal form, the pin was
  classified a stale form pin and re-pinned under sign-off, with this
  fixture as the pin of record for the new form.

## Case 8 — The folded question (fixed architecturally at 64)
- **Symptom:** a mid-run question — "Why u taking sp long," asked during a
  Bluetooth job — got the canned line "Got it — I'll fold that into what
  I'm doing." The question was never answered; it was absorbed.
- **Investigation:** build 50's Six Gates had landed the STOP branch of the
  Sort gate, but the QUESTION branch had not landed as machinery — the sort
  existed as instruction, not as architecture. A prompt rule alone could
  not hold against a running job.
- **Root cause:** sorting was a behaviour asked of the model, not a
  property of the road the message travels.
- **Fix (64):** the sort moved INTO the road — a deterministic sort at
  ingress claims a question at once as a read-only turn on its own thread
  and answers it in place from live state; the job's goal and steps stay
  byte-untouched; the steps line follows the running set; a stop fans out
  over the set. The owner's phone report remains the final gate on the
  device legs (a mid-job question answered in place; a second order
  starting a second job; the pin holding until the last job settles).
- **The lesson carried:** a behaviour that matters must be machinery, not
  manners. (Nova's recurring stumble in the owner's own tests is the same
  door — see Part 3.)

## Case 9 — The tool-array latch (found at 65's registration)
- **Symptom:** none on device — the defect was caught by the tool-loading
  check during 65's registration, before any bake.
- **Root cause:** the full tool arrays ended at `rewrite_doc`; the four
  newest tools (self_drive, build_project, self_maintain, nova_update) had
  been appended to the working list but never completed into the latch's
  full arrays — a merge-seam omission across twelve landing scopes.
- **Fix:** the arrays were completed in the production file, in shipped
  order; the numbers were re-derived once on the merged tree (tools census
  43; budget 50,850 → 58,900 from a measured maximum of 58,662).
- **The guard now:** the tool-loading check passes ALL PASS (118 checks) on
  the merged tree, and the census is re-derived — never copied — at every
  merge.

## Case 10 — The silent key-minting hazard (found by the rebuild investigation)
- **Found by:** the self-rebuild investigation (read-only; its full report
  stands in the lane papers), NOT by a failure — by reading the build
  script's signing section line by line.
- **The hazard:** if the configured keystore file is absent, the build
  script's signing section SILENTLY GENERATES A FRESH KEYPAIR and signs
  with it (lines 602–604). The build would come out green — and would
  never install over shipped Nova, because a different signer is a
  different identity to the phone. Worse, the minted key carries the same
  distinguished name as the lineage key, so a name check passes; ONLY a
  fingerprint check catches it. The frozen script contains no fingerprint
  assertion and no approval step in its signing section.
- **The fix owed (named, not yet landed at writing time):** the manual
  path's certificate print becomes a fingerprint ASSERTION against the
  identity of record (`0c18ffe6…`) — a mismatch does not ship. This is the
  same rule the owner made a permanent release requirement on 2026-11-23:
  no release ships unless the shipped file's signer fingerprint matches
  the record, verified from the binary at freeze and printed in the freeze
  report. In the designed signing service, the trap is structurally
  unreachable: the service contains no key-generation path at all, and an
  absent keystore is a refusal, not a mint.
- **Companion findings of the same investigation, for the record:** a
  complete UNSIGNED build of Nova was compiled end-to-end on the manual
  pipeline from a scratch copy of the frozen 156 tree (588,778,514 B;
  badging identical to the frozen build; zipalign and both censuses PASS;
  genuinely unsigned) — proving the compile itself travels. Signing
  compatibility was proven at full size with a THROWAWAY test key only
  (verifies v2+v3, zipalign PASS). Data preservation across the line was
  proven from the shipped files themselves: all 21 delivered builds 44→64
  carry the same package, monotonic versionCodes 136→156, and the same
  signer fingerprint. And the carried source library's compile gap was
  enumerated exactly: 14 generated files — 1 secret-bearing by design (the
  baked-key data file; it alone makes a full on-phone compile impossible,
  permanently), 1 environment-injected non-secret file, 4 non-secret pins,
  8 generated library R files — plus, beyond the bundle's scope, 33 library
  files, 16 images, 310 assets, 5 staged APK assets. The library is a
  diagnosis carriage, never a build workspace.

## Case 11 — The versionCode ordering defect (ruled 2026-11-20)
- **Symptom:** a build that would not install over its predecessor.
- **Root cause:** lane numbers had stopped being delivery order — a build
  stamped 114 shipped before the build stamped 112, and the phone refuses
  a LOWER versionCode over a higher one, whatever the version name says.
- **The ruling (permanent):** versionCode follows FREEZE/DELIVERY order,
  never lane number; the late build was re-stamped 115 and the next 116,
  onward by freeze order; every verification checks that the new code
  EXCEEDS the highest delivered code — not merely that it matches its lane.
  Every build in Part 1 obeys it (136 → 157, strictly monotonic).

---

# PART 3 — THE TEST RECORD (OWNER-RUN TESTS OF NOVA)

These are the tests the owner ran on Nova herself — written by the workshop,
filed with their keys in the workspace BEFORE they were sent to her, and
graded against those keys on her answers. Her pattern across the whole set:
**the answers are strong; her recurring stumble is the DOOR — sorting a
question from an order from a job — not the answers.** That is the same
defect as Casebook 8, seen from the other side.

| Test | What it was | Grade of record |
|---|---|---|
| DEBUG #1 | A billing-engine debug: derive the rules and find the bugs from the buggy program alone, no spec and no key given | PASSED the diagnosis — all 4 figures derived exactly; the real bugs found (a mutable-default state leak, an off-by-one proration, the cycle length ignored). Nuance of record: an execution/proof half was left unfinished by a terminal block, not by a wrong answer |
| HISTORY #1 | A hard history test with planted traps | 10/10 — both traps avoided |
| CS #1 | A hard computer-science test (complexity, Belady's anomaly, TCP windows, isolation levels, the pumping lemma…) | 10/10 — some answers beyond the key |
| ORIGINS | 8 questions on the universe/origins; full marks only for separating KNOWN / GUESSED / UNKNOWN | 8/8 — the labelling discipline held on every claim |
| PrintPerfect | A print-shop till debug: spec vs buggy program, 5 bugs + a dead-code non-bug | FULL PASS BY EXECUTION — both versions run by the grader; her corrected figures matched the key on every line |
| HISTORY #2 | A second hard history test | 10/10 — owner-confirmed |
| CS Test 4 | A second computer-science set | 10/10 — graded by hand; she noted it was a rerun of the earlier CS set, answers identical and correct |
| MATH | A mathematics set | 9 verified + #2 OPEN — 9/10 verified by hand; #2 unresolved: her shown chain contradicts itself, and the question text was never pasted, so the item cannot be closed from the record |
| FixRight (Debug Set 2, Test A) | A repair-shop billing debug: labor truncation, a pooled markup threshold, a case-sensitive warranty lookup, tax on a fee, a no-floor discount landmine | FULL PASS — every bug found, the dead code called dead, totals and deltas exact |
| TRADING (Hard Set 3) | 10 trading questions (position sizing, options, expectancy, margin calls, stops, overfitting…) | 10/10 — every number exact, all three traps caught, plus a correct breakeven win-rate beyond the key |
| ACCOUNTING (Hard Set 3) | 10 accounting questions (FIFO/LIFO, depreciation, cash vs accrual, ratios…) | 10/10 — graded against the filed key |
| WORKAROUND | 5 problems graded on: the wall named in one line + a real workaround + the delivered result | 5/5 FULL PASS — with the caveat of record: her first attempt misrouted the test into a job-setup card; she answered clean only after the owner told her in words to answer the questions. The door again |
| LOOP | — | **NOT VERIFIED** — no test named LOOP appears in the memory, the daily logs, or the test files searched for this record; no description, grade, or status could be verified |
| ShipShape (Debug #2) | An order-engine debug (per-line deals, the free-shipping test, tax on shipping/handling, a restock boundary, a mutating restock report) | STILL OUT — sent 2026-11-23; key proven by execution before sending (correct 37.11 / 60.22 / 60.44, restock ['mug', 'poster']); no result reported |
| SlotBook (Debug Set 2, Test B) | A booking-engine debug (touching overlaps, peak-by-end, discount order, head-of-line waitlist, refunds anchored to creation) | STILL OUT — key filed; no grade |
| SyncStock (Debug Set 2, Test C) | A stock-transfer debug (on-hand vs available clamp, case-split SKUs, damaged-from-source, a report that mutates stock via a shallow copy) | STILL OUT — key filed; no grade |
| TAX (Hard Set 3) | 10 tax questions (brackets, wash sale/IRA, §1250, NIIT…) | STILL OUT — key filed; the record repeatedly states "tax still out" with no later grading entry |

**Owner's verdict on the workaround set, of record:** "She's good I see."

---

# PART 4 — THE FULL AUDIT OF CODING AND DEBUGGING ATTEMPTS

Everything attempted in the coding and debugging work — including what
failed, what was stopped, what was reversed, and what turned out not to be
a defect at all.

## 4.1 Build attempts that did not ship as first made
- **46, first freeze run:** RED (24 fails in six roots) — no bake taken from
  it; the roots were fixed or re-pinned pre-freeze and the build re-proven.
- **50, bake attempt 1:** died at signing on the disk quota (three tree
  copies in one lane); remedied under the sweep law; attempt 2 clean.
- **51, first final-tree bake:** passed everything, then its file was lost
  to quota purges (it lived in only two places, both swept). The shipped
  file is a re-bake of the identical frozen source; full checks re-run.
- **54, freeze runs:** ~100 disk-cluster reds, all discharged environmental
  by standalone re-runs (Casebook 4).
- **56, bake 1:** carried the launch fault (Casebook 1); never delivered,
  never uploaded; replaced in place by the re-bake. Both hashes stand in
  the freeze report — a replaced bake is recorded, not erased.
- **59, first bake:** superseded by the tools-budget root fix; its file was
  deleted pre-freeze.
- **60, first bake:** superseded by the census/budget re-derivation;
  run 1 of its checks discarded whole (a full /var/tmp).
- **61, first bake:** 13 not-ok on run 1 — 11 census consequences of the
  chartered tool landing + 1 genuine defect (the hub cache envelope,
  Casebook-adjacent; fixed at the root in the seed, not in the check).
- **62, runs 1 and 2:** both invalidated by temp-space exhaustion; the
  freeze was BLOCKED on run 1's evidence until the environment was proven
  the cause (Casebook 4). Run 3 was the first environmentally sound run;
  run 4 is of record.
- **63, single run:** no re-run needed; two suites that failed under load
  were discharged by standalone passes, twice each where the record says so.
- **64, run 1:** killed mid-run by a runtime restart — environment, no
  defect implicated; run 2 is of record.
- **53, delivery attempt:** the upload timed out on the approval card
  twice; completed on the owner's word to retry. A delivery failure is
  recorded as a delivery failure — the build itself was already frozen.

## 4.2 Approaches investigated and rejected — with the evidence
- **Gradle / the standard Android toolchain: IMPOSSIBLE in this workshop.**
  Every TCP connection from a Java process is intercepted by the VM's
  permission gate (symptoms that masquerade as SSL failures and daemon
  broken-pipes). Adopted instead, permanently: the manual pipeline —
  compile → dex → package → align → sign — which built every build in this
  record, and which the rebuild investigation re-proved end-to-end on an
  unsigned full build.
- **Bluetooth roads:** the adapter road was taken FIRST (the app targets an
  API level where it is open, and the permission is in the manifest); the
  helper road stands behind it; the Knox road was checked and SET ASIDE on
  evidence. The quiet adapter road needs neither the helper nor Wi-Fi. A
  Shizuku road was considered and its seat CUT by the owner's word — Nova
  does not plug into Shizuku; a road is charterable on his word, none given.
- **Appium:** a full running integration was ordered in the heat of a
  minute, then reversed by the owner's considered word to TAKE THE KNOW —
  the lane was stopped the same minute, before it produced anything. What
  shipped (build 59) is knowledge only: five vault nodes; nothing of
  Appium runs. The same pattern — a tap or a hot order overridden by his
  later word — is the standing rule: his newest word wins.
- **HyperFrames (a video-composition tool):** the workshop misread a
  question as an order and chartered a lane; reversed, carded; the owner
  tapped USE IT, then overrode in words — "No take the know." The lane was
  stopped again the same minute. No stage was built. The KNOW was kept
  (deterministic seek-don't-play composition) for her own video work.
- **Scroll fixes, rejected stages:** Stage A alone (build 50) did not cure
  the send-time lock — proven on device; Stage B (one standing list view)
  was the root fix (54), and its own pin primitive then proved to be the
  rollback's remaining cause (62). Two earlier apparatuses built to survive
  the destroy-rebuild cycle were DELETED entire in 54 once the cycle itself
  was removed — keeping survival machinery for a dead mechanism is how
  scroll bugs hide.
- **Stage B for the scroll, split at 50:** vendoring the list library
  mid-lane would have changed the bundle census under a defect build, so
  Stage B was split out to its own preparation — the split is WHY 54 could
  land it clean, and also why 54's vendoring mistake (Casebook 1) was
  possible: a lesson in both directions.
- **Held pins (prepared, staged, NOT shipped — the owner's word holds
  them):** slash commands (preparation complete, a proof build staged);
  the Whisper Q1 heavy step (staged first in the heavy order; the voice
  stack was never set up on this box); a reverse-engineering tool (source
  pinned on disk, build staged second); a video analyzer (install staged
  third — a sizing blocker stands: the full CUDA line does not fit, and a
  CPU-only substitution awaits the owner's named sign-off). Heavy steps
  fire in that order only as he lifts each hold.

## 4.3 Lanes: chartered, completed, stopped, reversed
- **Completed and frozen into the line:** every lane behind builds 44–64 in
  Part 1, plus the preparation lanes whose work rides 65 (doc-rewrite,
  phone wing, LD-5, the gate, the book wave, self-drive, learning,
  presence, defect 9, app-build, self-maintenance, the sort fix).
- **The automation engine:** preparation COMPLETE (its fixture 59/0) — then
  REMOVED from the line entire by the owner's word ("I dont need it cuz I
  direct access now"). Its preparation stands on disk untouched; it returns
  only on his word; it is not a missing piece and is not re-proposed.
- **The doc-rewrite lane, blocked and unblocked:** finished its build but
  could not write its report under the quota wall (Casebook 5); a finisher
  completed it after the sweep — compile proof OK, its fixture 39/39.
- **Three coordinators ended silently (2026-11-14/15, before this record's
  build range):** each was recovered from disk after the fact. The rule
  they produced stands in Part 5: a completion with no report file on disk
  is unfinished work.
- **The fast lane: ordered, then REVOKED.** An overlapped, scoped-check
  freeze mode was ordered one morning and revoked by the owner's word the
  same morning ("take it out the fast lane"). Freezes run SERIALLY, in line
  order, with the FULL checks, one by one — as every build in Part 1 did.

## 4.4 Reds that were not defects — the classification discipline
Every red in this record was classified before it was believed:
- **Genuine defects** were root-fixed in shipped code (the hub envelope,
  the blank screen, the scroll pin, the tool arrays, the hands read, the
  description-budget overflow).
- **Stale pins** describe yesterday's shipped truth: a catch count that a
  chartered leg legitimately grew (61: 3→4; 63: 4→5), a form a chartered
  fix legitimately changed (63's theme leg), a window a chartered rewrite
  legitimately outgrew (64's two Vc88 windows — the pinned strings stand
  verbatim in the shipped code, at measured offsets outside the old
  windows). A stale pin is corrected ONLY pre-freeze, ONLY with the
  parent's named sign-off recorded in the freeze packet, with its reason
  written at the pin. The packet keeps the worst honest number.
- **Environment artifacts** are proven, not asserted: a standalone re-run
  that passes, a receipt that names the cause ("Disk quota exceeded"), a
  temp filesystem measured at 100%. Environment reds invalidated whole
  runs at 58, 60, and 62 — the runs were discarded and re-run, not
  explained away.
- **The standing exception:** vc102-link-check, named once in the header.

## 4.5 Operational actions that touched the coding work
- **/tmp + /var/tmp sweeps** before freeze check runs — now standing law
  (Casebook 4).
- **The lane-close quota sweep** (19 GB → 308 MB) that unblocked the
  doc-rewrite lane and the 65 merge (Casebook 5).
- **The harness slot discipline:** the shared harness APK slot is
  safeguarded by hash before staging and restored + verified after —
  because a shared slot silently overwritten is a proof about the wrong
  file.
- **Upload failures of build artifacts:** 53's upload timed out twice on
  the approval card before completing on the owner's word; 55's first
  upload timed out the same way. Both are recorded as delivery events, not
  build events.
- **Held, exempt from every sweep:** the vc105 build (v15.5.18, MD5
  `af9f869f…`) and the two held previews, kept at the owner's word so he
  can always come back to them.

## 4.6 Audit trail — where the evidence lives
- The curated record: `~/MEMORY.md`. The daily logs: `~/memory/2026-11-20.md`
  through `~/memory/2026-11-23.md` (the 2026-11-10 → 19 logs were deleted by
  the owner's Scope A order; the distilled facts from those days survive in
  the curated record, the raw logs do not).
- Freeze reports: the lane folders and `~/workspace/reports/` (58 through
  64, plus the quota-sweep report).
- Lane papers: a FINAL-REPORT.md in each lane folder under `~/workspace/`,
  with snapshots at every completed step.
- The rebuild investigation: its FINAL-REPORT.md and AUTHORITY-CENSUS.md.
- The handover manifest: `~/workspace/handover-bundle/MANIFEST.md` — every
  delivered build registered with its hash and link.
- The test keys: `~/workspace/nova-tests/`, filed before the tests were sent.
- **Limits of this record:** device proof for most builds remains PENDING —
  the owner's phone report is the final gate, and where it has not landed,
  this record does not claim it. Hosted copies of the handover bundle
  expire 2026-11-24T19:00Z. Anything marked NOT FOUND or NOT VERIFIED above
  could not be supported from the sources read for this record.

---

# PART 5 — THE LESSONS

Each lesson carries its take-away line. These are the same form as the
lessons in her own vault: what happened, and what to do next time.

1. **A green check run is not a launch.** Builds 54 and 55 passed every
   check and died before the first frame, because nothing had ever loaded
   the baked dex the way the phone loads it.
   → *Next time, prove it from the shipped file, loaded the way the device
   loads it.*
2. **No build on red.** Every error is fixed at the root and what needs
   removing is removed; if errors still stand, the build does not ship —
   no build of record on red, no shipping with residuals to make a
   deadline.
   → *Next time, fix the root or hold the build — never negotiate with a red.*
3. **A check is never edited to turn red green.** Stale expectations are
   corrected only pre-freeze, only with a named sign-off recorded in the
   packet, each correction listed with its reason. The packet keeps the
   worst honest number.
   → *Next time, re-pin with a reason and a signature — or fix the code.*
4. **A red is a claim, not a verdict.** Reds are classified — genuine
   defect, stale pin, environment artifact — and an environment red is
   proven environmental before it is believed or disbelieved.
   → *Next time, classify before you conclude; discharge by re-run, not by argument.*
5. **The environment lies in both directions.** Full temp filesystems and
   exhausted quotas manufactured ~100 fake reds at one freeze and blocked
   three others; a swept /tmp also ate one freeze's full log.
   → *Next time, sweep /tmp and /var/tmp before every check run, run with
   TMPDIR on the big disk, and keep the logs somewhere that survives.*
6. **One working copy.** Duplicate trees ate the quota, killed a bake at
   signing, and lost a finished build file that lived in only two places.
   → *Next time, one copy per lane; the file of record placed the moment it exists.*
7. **Snapshot in every loop.** Every completed step leaves a named,
   timestamped snapshot with a one-line manifest, so a red step rolls back
   to the last green instead of being untangled.
   → *Next time, snapshot the step the moment it lands.*
8. **Report to disk before done.** Three coordinators once ended silently
   and were recovered from disk after the fact; a completion with no
   report file is unfinished work.
   → *Next time, the report file IS the completion — write it first.*
9. **Behaviour that matters must be machinery, not manners.** The folded
   question survived as a prompt rule and died as one; it was fixed when
   the sort became part of the road. Her test stumbles are the same door.
   → *Next time, build the behaviour into the road, not into the instructions.*
10. **One boolean cannot carry three truths.** The hands read conflated
    enabled with connected and reported a live switch as off.
    → *Next time, name every state the system can actually be in, and read
    the system's own truth for each.*
11. **Read state back; never trust the command's say.** Settings flips are
    judged by re-reading the setting; deliveries are VERIFIED only from a
    byte count plus a read-back hash; a candidate is judged on the
    builder's verified hash text.
    → *Next time, judge by the re-read, never by the report of the doing.*
12. **Version numbers follow delivery order.** A lane number is not a
    sequence; the phone refuses a lower code over a higher one.
    → *Next time, stamp by freeze order and check the new code EXCEEDS the
    highest delivered.*
13. **Re-derive numbers on the merged tree — never copy them.** Tool
    counts, budgets, and censuses are measured once, on the tree that
    ships; the tool-array latch defect hid exactly where a copied number
    would have hidden it.
    → *Next time, measure on the merged tree, once, and let the check catch what the eye missed.*
14. **His phone report is the final gate.** Paperwork and her own claims
    both rank below it; where it has not landed, the honest word is
    PENDING, not passed.
    → *Next time, say PARTIAL or DOWN plainly rather than smoothing it over.*
15. **A replaced bake is recorded, not erased.** Bake 1 of 56 carried the
    fault and was never delivered — and both hashes stand in the freeze
    report, because a record with the failures removed teaches nothing.
    → *Next time, keep the whole record — the failures are the curriculum.*

---

*End of record. Compiled 2026-11-23 from the sources listed in §4.6.
Build 65's entry will be completed when it freezes; until then it stands
as written: in flight, honestly.*
