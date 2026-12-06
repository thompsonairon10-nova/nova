# DOCUMENTATION AUDIT REPORT — Nova documentation reconciliation, Phase 2

**Charter:** the owner's master instruction (2026-11-19 00:52 EST) + the
MANDATORY ADDITION (2026-11-19 01:09 EST): *live app inspection before
documentation updates — the current application is the source of truth;
documentation adapts to the application, never the other way around.*
**Phase:** 2 of 2 (compare → update/synchronize → test + final report),
run against the **frozen vc92 app**. Phase 1 (inventory) is
`~/workspace/nova-vc92/audit/DOCUMENTATION-INVENTORY.md` + its three annexes.
**Frozen app of record:** Nova v15.5.5 / vc92 — `~/workspace/Nova-v15.5.5.apk`,
43,652,763 B, MD5 `32459902b99e93fdae8497188945dc30`, SHA-256
`84f22dadb3c1bdc5e734180d78f0356b3a0dbb92d65f06de48007d247899e2e4`,
versionCode 92 / versionName 15.5.5 / targetSdk 35, lineage signer
`0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6`;
battery ALL PASS (75 suites, 4,859 PASS check lines, 0 not-ok).
**Preservation rule held throughout:** no deleted feature was restored
because an old document mentioned it; no newly added feature was deleted;
the app, her personality, identity, conversations, databases, screens and
user data were not modified. Documents only.

---

## 1. The frozen-app inspection (steps 1–2) — summary

Inspection of record: `~/workspace/nova-vc92/audit/APP-INSPECTION-V1555.md`
+ four part files in `~/workspace/nova-vc92/audit/inspection-vc92-parts/`
(screens/settings · tools/skills/roster · manifest/data/self-heal ·
documents). Method: four parallel read-only scouts over the frozen tree +
coordinator checks against the shipped binary (MD5/SHA/size re-read from
the file; asset census 379 == tree; `nova-systems.md` and
`optional-skills/` absent from the binary). The v15.5.4 inspection's
method was reused and its findings corrected where the frozen app differs.

**What the frozen app is (verified):** 19 tools, all wired on every
provider route (16 + `web_search`, `web_fetch`, `speak`); a real browser
leg (keyless DuckDuckGo HTML search, 12,000-char fetch cap); a standalone
TTS engine; roster spawn that **executes** (bounded pool, ≥2 concurrent
fixture-proven, read-only worker subset with named gate refusals);
**131 skills**, all runnable as hers, both indexes in exact agreement
with the tree; 100 roster documents rewritten, index ↔ files 1:1;
Settings **21 categories**, 21/21 real pages; connectors 120 docs /
125 tiles; product docs 19, wired into the documents page; Memory
export/import; PayPal in a 23-slot vault; the six-component self-healing
& self-recovery system + management layer + self-observation, verified
against the code (boundary lists exact in `NovaRecovery.kt`: 4 approved
procedures / 6 ask-first actions; lifecycle wiring at
NovaMainActivity.kt:538 / :578 / :2099); Monitor deleted entire (0 hits
in tree and dex); the PC rulebook asset deleted; permissions 40 and
components 14 unchanged (manifest diff = version only).

**Removed / added / modified vs v15.5.4:** the full table is §3 of the
inspection. Headlines — REMOVED: Monitor entire, the "Deciding" step,
per-round thinking episodes, wall-less tool looping, the bottom tab bar
machinery, `assets/nova-systems.md` (283,386 B), the EGM panel machinery,
the legacy Office spike, 30 dead bridge methods, 50 definition-only
functions, `assets/optional-skills/`, 85 skills + 967 companion files,
the roster persona ride, the partial healer. ADDED: the 3 tools, the
executor, the self-heal system, import/export, `/systems`, the wall-stop,
10 Settings categories, PayPal, 10 product docs, 91 connector docs,
24 authored skills. MODIFIED: phone-core rewritten entire, contract
re-stamped, the "null" root cause killed, the greeting, the logo
clearance, failure telling everywhere. Byte accounting: of 399,439
proven dead bytes — 349,973 deleted outright, 52,672 wired instead of
deleted, the rest net source reduction (fence §5).

## 2. Documents inspected

- **Truth sources:** `FENCE-RECORD-VC92.md`, `BUILD-REPORT-VC92.md`,
  `SELF-HEAL-REPORT.md`, `DISPOSITIONS.md` — all read in full and
  cross-checked against the code and binary, not taken on faith (§6
  lists the three places their wording drifts from the code).
- **The frozen app itself:** tree + binary, four territories (§1).
- **Phase 1 inventory + annexes** (the document map: 47 in-app grouped
  rows over 1,319 v15.5.4 asset files; 51 goal-tree/root documents;
  374 rulebook files + ~44 grouped rows) and the **v15.5.4 inspection**
  + its five part files (baseline).
- **Living documents compared against the frozen app:**
  `~/workspace/NOVA-EVERYTHING.md` (the dossier, 91,278 B at inspection);
  `~/workspace/goals/nova-app-build/GOAL.md`;
  `files/NOVA-PERSONALITY-OF-RECORD.md`; `files/LFM3-ROUTER-SPEC.md`;
  `files/UI-BUILD-SPEC.md`; `~/workspace/agency-agents-best-100.md`;
  `~/workspace/nova-fallback-brain-build/PINNED-MODEL-MANIFEST.json`;
  and, read-only by instruction, the tab line in `~/MEMORY.md` (§5.3).
- **Bundled documents (inside the frozen app):** `phone-core.txt`,
  `nova-contract.txt`, `updates.md`, all 19 product docs, all 120
  connector docs, all 131 SKILL.md (census + samples), all 100 roster
  documents (census) — verified claim-by-claim in the inspection; the
  vc92 build's own per-document change list (fence §7) was held against
  every Phase 1 Part A row: **every row is disposed of** — revised,
  removed, wired, or named not-done with its reason. No undisposed row
  remains.

## 3. Documents updated in this phase

### 3.1 NEW — `NOVA-CAPABILITIES-MASTER.md` (this folder)
The master capability document for the application as it exists today.
Every capability statused IMPLEMENTED+TESTED / IMPLEMENTED, DEVICE PROOF
PENDING / PARTIAL / NOT IMPLEMENTED / UNVERIFIED — including the
self-healing section with the six components, the code-verified
autonomous-vs-authorization boundary (4 approved / 6 ask-first), the
three CANNOT-IMPLEMENT items with their implemented alternatives, and
the complete named NOT-IMPLEMENTED register (payment charging from the
phone; hosted surfaces with no phone runtime; the rest).

### 3.2 UPDATED — `~/workspace/NOVA-EVERYTHING.md` (the dossier)
Brought current against the frozen vc92 app in place: **22 stale
statements corrected** (the docs scout's S-1…S-22, each quoted with its
location in `inspection-vc92-parts/PART-DOCS-VC92.md`). By cluster:
build status (§6.1 said vc92 "BUILDING", vc91 "current" — now FROZEN
with the artefact identity and battery); "text-only / speech engine
unbuilt" (the `speak` engine shipped); the tool set (16 → 19, stated);
skills (192 Hermes / zero from the reference set → the sharpened 131, 85 out,
the reference set: 33 in / 25 out, single root, `metadata.nova` blueprint key);
roster spawn ("unverified, vc92 must prove" → executes, fixture-proven,
100 documents rewritten); Monitor (future-tense removal → deleted
entire, Her page one pane); Settings (~10 categories → 21, with the 10
new pages described); Wallet (PayPal door, 23 vault slots, the
no-charge statement); Memory (Export / Import memory / Import chats);
connectors (120 docs / 125 tiles); product docs (9 → 19, wired into her
documents page); `assets/nova-systems.md` (deleted; `/systems` + `/rules`
open her live core text); self-heal ("data-integrity only, full system
not shipped yet" → the six-component agent-managed system +
self-observation, 4/6 boundary, three cannot-implements); the nine
defects + Fix 10 (open charter → fixed at the root, each named); the
device-proofs list (TTS question closed; vc92's legs added). One
further correction beyond the scout's list: the Appearance line said
"Light and Dark only" — the shipped app carries Dark / White / System,
and the app won. Header and closing now date the vc92 correction.
**Rank named (inventory conflict C-14):** the dossier's header now
states it — *a compiled dossier, subordinate to the owner's dated
orders and to the build records it compiles* (fences, build reports,
the self-heal report, and the master capability document). Dossier size
after correction: 99,546 B. A residual-claims grep (BUILDING /
not-shipped-yet / cannot-run-as-shipped / zero of the reference 58 /
vc92-must-prove) returns zero hits; the only "text-only" left is the
corrected historical wording for v15.5.3–v15.5.4.

### 3.3 NEW — the inspection of record
`~/workspace/nova-vc92/audit/APP-INSPECTION-V1555.md` + the four
`inspection-vc92-parts/` files — steps 1–2 of the mandate for the frozen
app, so the next reconciliation starts from evidence, not memory.

## 4. Corrections made (beyond the dossier)

- **To the v15.5.4 inspection's record** (in APP-INSPECTION-V1555 §6):
  its "8 services" was wrong (7 then, 7 now; total 14 correct); the
  bridge census arithmetic explained (105 raw grep hits − 3 comments =
  exactly 102 annotated methods); the compressor's affirmation located
  precisely (contract + system prompt + capability answer; phone-core
  itself is silent).
- **To the audit's framing, confirmed by the fence and carried here:**
  the old Hermes index was accurate for its set — the defect was
  set-labelling, and the shipped index now *is* the shipped set.
- **No record was rewritten.** Build reports, fences, lane reports and
  the Phase 1 inventory stand as written; where they drift from the
  frozen app, §6 names the drift instead of editing history.

## 5. Documents NOT updated — compared, named, left as they stand

Per this phase's charter, only the master document, this report and the
dossier were written. The remaining living documents were compared
against the frozen app; their state is named here so nothing silently
disagrees:

### 5.1 Flagged for a follow-up pass (outside this charter)
- **`GOAL.md`** — LIVING, badly stale: describes v15.2.2, lists the
  removed Library as a surface, calls the removed emergency builder
  "PARTIAL", omits Feeds. It is the first text read for this goal and
  describes a product ~70 version codes out of date. **Must be edited
  in a follow-up pass** (one paragraph; low risk).
- **`NOVA-PERSONALITY-OF-RECORD.md`** — LIVING; its "HER MODES" section
  (six switchable modes) was superseded by the owner's 2026-11-18
  20:57 EST order (blend only, vc90 change 7) and vc92's phone-core
  confirms the shipped truth (blend voice, no modes text). The rest of
  the file stands. **Must be edited in a follow-up pass** — a dated
  strike-through of the modes section under the precedence law.

### 5.2 Named, no edit needed
- **`LFM3-ROUTER-SPEC.md`** — LIVING spec, accurate as labelled ("PREP
  ONLY" is still true; vc92 changed no LFM3 item — fence P-27 ships the
  layer as-is, named). Its vc62-era tree references are evidence
  citations, not current-state claims.
- **`UI-BUILD-SPEC.md`** — functionally a **RECORD** (a vc62-base prep
  spec; its "current state" — Monitor, in-chat call, Library/Spaces,
  logo hue-cycle — is all history). Not edited: editing a prep spec
  after the fact would falsify the build record. This report carries
  the supersession pointer instead: current face truth =
  `STANDARD-LOOK-OF-RECORD.html` + the vc90/vc92 records.
- **`agency-agents-best-100.md`** — LIVING, the list still accurate
  (vc92 rewrote all 100 in-app documents against it). It does not
  record that vc92 made the roster executable — an omission of context,
  not a stale claim.
- **`PINNED-MODEL-MANIFEST.json`** — RECORD of record for the pins;
  still accurate. vc92 changed no pin (E-S4 added in-code SHA-256
  pinning downstream of it).
- **The PC line's paper** (FIX9 folder charters, CAPABILITY-MAP) —
  RECORD since the owner's 2026-11-18 takeover of the PC line; the
  charters still *read* as a living programme on this side. Annotated
  here by supersession, never edited: no PC builds are built on this side; the
  PC line is the owner's.

### 5.3 For the parent (explicitly not this phase's to touch)
- **`~/MEMORY.md`, line 21** (the FEED TAB REMOVED entry, owner orders
  2026-11-14): *"Nova's tabs going forward: Chat, Ideas, Goals, Library
  (+ Memory and Settings surfaces)."* The shipped app — vc92 and every
  build since the combined build — carries **Chat · Ideas · Goals ·
  Feeds**: Library is OUT (vc78) and Feeds is IN in its new vc79 form
  (owner, 2026-11-18 05:45 EST; newest order wins). The line preserves
  the 2026-11-14 position without its 2026-11-18 supersession, so a
  reader treating MEMORY.md as current state gets both tabs exactly
  backwards. Recorded verbatim here; **MEMORY.md was not edited.**

## 6. Disagreements the inspection found (frozen app vs its own paper)

The app is the truth in every case. Items 1–3 ship **inside the APK**
and can only be corrected by a new build — they are the one place the
documentation system still disagrees with the application, named here
and in the master document (§11) so no reader takes them as truth:

1. **`assets/docs/browser.md`** contradicts `NovaWeb.kt` 3×: a
   lite-endpoint fallback that does not exist; results "capped at 8"
   (code: 10); web_fetch returning "up to 40 resolved links" (it
   returns none). The connector doc `assets/connectors/browser.md` is
   correct.
2. **`assets/docs/voice.md`** describes an unbuilt auto-speak feature:
   a spoken-replies switch (default OFF), auto-spoken replies/relays,
   the engine applying the stored voice pick, markdown/link
   ear-shaping. None exists; shipped speech = the `speak` tool +
   "Hear her voice".
3. **`assets/docs/workers-and-roster.md`** misstates execution 4×:
   "at most 4 workers" (code: ≤ 3); "one brain call" per worker (code:
   ≤ 4 rounds); workers "share her tool set and gates" (opposite:
   read-only subset, gates refused); splitting/planning credited to
   the executor (done by `rosterStaffingBlock`).
4. **Fence wording drifts (no code shortfall):** §3 item 9's logo
   mechanism is a recomputed thread clearance + `clipToPadding`, not a
   moved layout box; §5 D-3's documents section is on the `mddocs`
   page, not Her page; §4 P-17 places the Settings index in
   `NovaSettingsMore.kt` — the index lives in `NovaSettings.kt` (the
   10 new pages are in NovaSettingsMore). Count and substance exact in
   all three.
5. **Fence P-16's "zero Hermes/Nous census" is off by one benign hit:**
   Hermes = 0 exactly; "Nous" occurs once as a phonetic respelling
   (`"Nous" -> "Noose"`, songwriting skill) — not a brand reference.
6. **Cannot-implement naming lives in the reports, not the tree:**
   "Play Integrity" and "watchdog" appear 0 times in code and bundled
   docs; the restrictions and their alternatives are implemented and
   stated in plain words in-tree — the labels are report-side only.

## 7. Missing documentation

- **A standalone privacy-policy file** under `~/workspace/goals/` does
  not exist — named as a gap by the bundled `legal.md` itself; the
  policy of record governs and `legal.md` states the facts. Creating
  the file is a separate, owner-visible act, not a reconciliation edit.
- **vc74, vc79, vc84 fence/delivery records** (Phase 1, C-16): no
  FENCE-RECORD and no delivery BUILD-REPORT exist for these versions;
  their freeze evidence, if any, lives outside the version folders.
  Records are not back-filled by this phase — the gap is named.
- **No other gap:** every capability in the frozen app now has a
  document that describes it truly (the master document + the bundled
  set as corrected by vc92), and every Phase 1 C-19 absence is either
  built in vc92 (browser, voice, import, `/systems`, roster execution,
  self-observation + the six-component system) or carried in the master
  document's NOT IMPLEMENTED register (hosted surfaces, media
  generation, booking engines as tools, payment charging).

## 8. Unimplemented features (the honest register)

From the master document §13, complete: payment charging from the
phone; Hosted surfaces with no phone runtime (artifacts/spaces
UI, media generation, booking engines as tools); interactive browser
automation; auto-speak of replies; the in-chat voice call; other
assistants' ZIP import formats; in-app update delivery; bundled-asset /
code self-repair; binary self-recompilation/re-signing (out of scope by
the owner's standing line); the Library tab; the singular Feed;
switchable personality modes; the self-knowledge corpus; the PC link /
Monitor; the NovaBridge `String?` protocol change (a future build-level
decision); the standalone privacy-policy file (§7). **Nothing on this
list is presented as a capability anywhere in the synchronized
documentation.**

## 9. Platform restrictions, with their permitted alternatives

1. **No silent binary self-downgrade / self-reinstall** — Android
   requires the user's install interaction and refuses downgrades.
   *Implemented alternative:* data/settings rollback to the verified
   pre-update snapshot; the prior build kept ready; the install tap
   stays the owner's — named in the rollback report line itself.
2. **No watchdog for a process that never starts** — nothing in-app
   runs before process start. *Implemented alternative:* next-start
   detection (clean-exit marker + crash record) → safe recovery +
   exact report on the next successful start. If no start ever
   succeeds, no in-app report is possible — stated plainly.
3. **No Play Integrity** for a sideloaded, lineage-signed build.
   *Implemented alternative:* the PackageManager signing-certificate
   check against the lineage cert of record.
4. **Device-only proofs cannot be inspected from here** — the
   inspection is static (tree + binary + fixtures). Everything whose
   settler is the owner's phone is statused DEVICE PROOF PENDING or
   UNVERIFIED in the master document, with the settler named: builder
   end-to-end (Allow pop-up + Termux switch; her first completed
   on-phone build still unproven), live multi-worker behaviour, live
   DuckDuckGo shape, audible TTS, `/systems` rendering, self-watch /
   self-heal on the real lifecycle, and the carried scheduler-firing
   (vc76) + AgentMail in-app Connect proofs.
5. **Store JSON is plaintext** in app-private storage (sandbox +
   `allowBackup="false"`); only credentials are AES-256-GCM encrypted.
   Stated plainly in the master document because older documents
   implied more.

## 10. Final synchronization check

Every living document was held against the frozen vc92 app. Result:

| Document | Agrees with the frozen app? |
|---|---|
| `NOVA-CAPABILITIES-MASTER.md` (new) | **YES** — written from the inspection; statuses carry their evidence class |
| `~/workspace/NOVA-EVERYTHING.md` (updated) | **YES** — 22 corrections + rank named; residual-claims grep clean |
| Bundled in-app documents (core, contract, updates, 19 product docs, 120 connector docs, 131 skills, 100 roster docs) | **YES, with 3 named exceptions** — `assets/docs/browser.md`, `voice.md`, `workers-and-roster.md` contradict the code (§6 items 1–3); they ship inside the frozen APK and are correctable only by a new build. The master document states the code truth for all three areas |
| `GOAL.md` | **NO — named** (§5.1): v15.2.2 state, Library listed, emergency builder "PARTIAL". Follow-up edit flagged; not edited under this charter |
| `NOVA-PERSONALITY-OF-RECORD.md` | **NO — named in one section** (§5.1): the superseded modes section. Follow-up edit flagged |
| `LFM3-ROUTER-SPEC.md` · `agency-agents-best-100.md` · `PINNED-MODEL-MANIFEST.json` | **YES** (as labelled; §5.2) |
| `UI-BUILD-SPEC.md` · the PC-line paper | **RECORD** — superseded/historical; supersession pointers carried here (§5.2), records unedited |
| `~/MEMORY.md` tab line | **NO — named for the parent** (§5.3): states Library in / Feeds out; the app is the inverse. Not edited under this charter |
| Fence / build report / self-heal report (truth sources) | **YES in substance** — 3 wording drifts + 1 off-by-one census named in §6; records unedited |

**Verdict:** the documentation system is synchronized with the frozen
vc92 application everywhere it was this phase's charter to write. The
remaining disagreements are exactly five, all named above with their
owners: three bundled docs frozen inside the APK (§6.1–6.3 — a future
build's fix), GOAL.md and the personality record's modes section
(§5.1 — a follow-up editing pass), and the MEMORY.md tab line (§5.3 —
the parent's). Nothing else disagrees silently.

**Phase 2 status: COMPLETE** — inspection, master capability document,
dossier correction, and this report are all on disk. No app file, no
personality, no identity, no conversation, no database, no screen and
no user data was modified at any point in this reconciliation.
