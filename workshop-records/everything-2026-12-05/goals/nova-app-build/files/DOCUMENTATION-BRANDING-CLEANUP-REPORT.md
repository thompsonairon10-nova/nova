# DOCUMENTATION BRANDING CLEANUP REPORT — records side

**Order:** owner directive, 2026-11-19 13:47 EST — Nova's documentation and
build records carry no reference to the prohibited product name ("Muse",
case-insensitive). Replace with Nova where appropriate; rewrite where a direct
swap would be inaccurate; preserve the actual technical meaning of every
document. Functional provider/API/package/identifier names are NOT renamed —
they are listed as exceptions with locations and reasons.

**This report covers the RECORDS side:** the goal workspace
(`~/workspace/goals/nova-app-build/`, all files) and the past lane records
(lane-root records of nova-vc90, nova-vc92, nova-vc94; nova-vc95 root +
track-b records; nova-vc96 and nova-vc97 root records). The in-app documents
are covered by the vc98 build lane — see the reserved section at the end.

**Method:** full scan (`grep -rniE '\bmuse\b'`), then corrections applied as
explicit literal phrase replacements only — no blanket find-and-replace, so
identifiers (paths, lane names, file names, skill IDs) could not be hit
accidentally. Quoted owner-order text inside steering/fence records was
normalized the same way, meaning preserved. A final substring rescan
(case-insensitive, no word boundaries) verified the result and classified
every remaining hit.

**Totals:** 175 corrections in 23 files, plus 2 file renames. Every remaining
occurrence in scope sits inside the functional-exceptions list in §3.

**Terminology used in the corrections:** the product Nova's UI and skill set
were originally conformed to is referred to in her own records as "the
reference" / "the reference set" / "the reference platform" / "the … of
record". No sentence's technical claim was changed: sizes, counts, verdicts,
dates and dispositions are exactly as they were.

## 1. Corrections by file

### goals/nova-app-build/GOAL.md

- L7 — `Muse-like native app` → `native app in the approved reference style` (rewritten)

### goals/nova-app-build/files/BUILD-REPORT-LFM3-ROUTER.md

- L232 — `whole-UI Muse conformance pass` → `whole-UI conformance pass of record` (rewritten)

### goals/nova-app-build/files/BUILD-REPORT-VC82.md

- L18 — `("like Muse")` → `(the approved reference design)` (rewritten)

### goals/nova-app-build/files/BUILD-REPORT-VC92.md

- L70 — `Muse's 58 dispositioned` → `the reference set's 58 dispositioned` (rewritten)
- L105 — `Muse's hosted surfaces` → `Hosted surfaces` (replaced)

### goals/nova-app-build/files/NOVA-CAPABILITIES-MASTER.md

- L38 — `Muse's Feed form` → `the Feed card form of record` (rewritten)
- L48 — `Muse-avatar` → `reference-avatar` (replaced)
- L121 — `Muse's way` → `the reference way` (replaced)
- L142 — `Muse's 58:` → `the reference set's 58:` (rewritten)
- L151 — `Automatic Muse-way memory` → `Automatic memory (the way of record)` (rewritten)
- L293 — `Muse's hosted surfaces` → `Hosted surfaces` (replaced)

### goals/nova-app-build/files/BUILD-REPORT-VC66-FIX.md

- L5 — `your Muse app` → `your reference app` (replaced)
- L63 — `your own Muse app screenshots` → `your own reference screenshots` (replaced)
- L113 — `your Muse reference` → `your reference` (replaced)

### goals/nova-app-build/files/BUILD-REPORT-V14-FACE.md

- L211 — `the flat/no-3D Muse face law` → `the flat/no-3D face law of record` (rewritten)
- L212 — `Muse-screenshot dock rules` → `reference-screenshot dock rules` (replaced)
- L215 — `the UI build's Muse conformance` → `the UI build's conformance pass` (replaced)

### goals/nova-app-build/files/DOCUMENTATION-AUDIT-REPORT.md

- L103 — `Muse hosted surfaces` → `hosted surfaces` (replaced)
- L112 — `zero-of-Muse` → `zero from the reference set` (rewritten)
- L113 — `Muse 33 in / 25 out` → `the reference set: 33 in / 25 out` (rewritten)
- L134 — `zero-of-Muse's-58` → `zero of the reference 58` (replaced)
- L198 — `a living Muse-side programme` → `a living programme on this side` (replaced)
- L199 — `Muse builds no PC builds` → `no PC builds are built on this side` (replaced)
- L271 — `Muse's hosted surfaces` → `Hosted surfaces` (replaced)

### goals/nova-app-build/files/BUILD-REPORT-MUSE-LOOK-FIX5.md

- L135 — `Muse-exact` → `reference-exact` (replaced)
- L149 — `flat Muse` → `flat reference` (replaced)
- L184 — `not a sheet in Muse` → `not a sheet in the reference app` (rewritten)

### goals/nova-app-build/files/V14-UI-DIFF.md

- L41, L407 — `the real-Muse-app reference` → `the reference app of record` (rewritten)
- L44, L512 — `Muse's exact` → `the reference's exact` (replaced)
- L45 — `Muse's behaviour` → `the reference's behaviour` (replaced)
- L394, L522 — `Muse's grey track` → `the reference's grey track` (replaced)
- L399 — `Uniform Muse light ramp` → `Uniform reference light ramp` (replaced)
- L404 — `tonight's Muse law` → `tonight's reference law` (replaced)
- L440 — `owner's own Muse screenshots` → `owner's own reference screenshots` (replaced)
- L502 — `The Muse reference shows` → `The reference shows` (replaced)
- L517 — `Muse's sampled ramp` → `the reference's sampled ramp` (replaced)
- L524 — `is Muse's,` → `is the reference's,` (replaced)
- L528 — `Muse-styled` → `reference-styled` (replaced)

### goals/nova-app-build/files/BUILD-REPORT-UI.md

- L1 — `becomes straight Muse)` → `becomes the reference design)` (replaced)
- L4 — `straight Muse, element by element` → `straight reference, element by element` (replaced)
- L4 — `Muse's exact` → `the reference's exact` (replaced)
- L5 — `Muse's behavior` → `the reference's behavior` (replaced)
- L13 — `matches Muse in` → `matches the reference in` (replaced)
- L72 — `the real Muse app` → `the real reference app` (replaced)
- L78 — `Muse's ink-in-pill` → `the reference's ink-in-pill` (replaced)
- L153 — `already Muse's` → `already the reference's` (replaced)
- L160 — `for Muse too` → `for the reference too` (replaced)
- L176 — `real-Muse screenshots` → `reference screenshots` (replaced)
- L273, L341 — `Muse's way` → `the reference way` (replaced)
- L309 — `Muse reference:` → `the reference:` (replaced)
- L332 — `Muse's five icons` → `the reference's five icons` (replaced)
- L337 — `Muse's design language` → `the reference's design language` (replaced)
- L340 — `Muse exactly` → `the reference exactly` (replaced)
- L367 — `to the Muse
  reference structure` → `to the reference
  structure` (replaced)
- L378 — `Muse's field language` → `the reference's field language` (replaced)
- L386 — `as in Muse)` → `as in the reference)` (replaced)
- L491 — `the real Muse
   app` → `the real reference
   app` (replaced)
- L500 — `rather than Muse's` → `rather than the reference's` (replaced)
- L551 — `reads as Muse's` → `reads as the reference's` (replaced)
- L582 — `flat Muse` → `flat reference` (replaced)

### goals/nova-app-build/files/UI-BUILD-SPEC.md

- L4 — `straight muse UI` → `straight reference UI` (replaced)
- L15, L501 — `BUILD-REPORT-MUSE-LOOK-FIX5.md` → `BUILD-REPORT-NOVA-LOOK-FIX5.md` (reference updated to the renamed file)
- L20 — `of the real Muse` → `of the real reference` (replaced)
- L41 — `Real Muse app (screenshot)` → `Reference app (screenshot)` (replaced)
- L50 — `Muse-styled` → `reference-styled` (replaced)
- L71 — `Muse-exact` → `reference-exact` (replaced)
- L80 — `sampled Muse grey` → `sampled reference grey` (replaced)
- L81, L104 — `in Muse language` → `in reference language` (replaced)
- L82 — `not Muse` → `not the reference` (replaced)
- L88 — `no Muse analog` → `no analog` (replaced)
- L89 — `Muse-family` → `reference-family` (replaced)
- L146 — `the least Muse surface` → `the least reference-like surface` (replaced)
- L169 — `neutral Muse ground` → `neutral reference ground` (replaced)
- L172 — `Muse page-for-page` → `reference page-for-page` (replaced)
- L176 — `the Muse grey pill` → `the reference grey pill` (replaced)
- L178 — `Muse's wordmark` → `The reference's wordmark` (replaced)
- L205 — `## 4. Muse's way` → `## 4. The reference way` (replaced)
- L223, L228 — `(Muse language` → `(reference language` (replaced)
- L232 — `(Muse behaviour` → `(reference behaviour` (replaced)
- L239 — `no Muse counterpart` → `no reference counterpart` (replaced)
- L240 — `Muse's language applied` → `the reference's language applied` (replaced)
- L252, L268 — `(Muse's →` → `(the reference's →` (replaced)
- L300 — `Muse search-field` → `reference search-field` (replaced)
- L303 — `already Muse (J6` → `already the reference (J6` (replaced)
- L306 — `for Muse too` → `for the reference too` (replaced)
- L350 — `Real-Muse form` → `Reference form` (replaced)
- L353 — `straight Muse, element by element` → `straight reference, element by element` (replaced)
- L356 — `Strict Muse:` → `Strict reference:` (replaced)
- L376 — `Muse monochrome` → `Reference monochrome` (replaced)
- L383 — `a real Muse dark screenshot` → `a real reference dark screenshot` (replaced)
- L402 — `shippable Muse font` → `shippable reference font` (replaced)
- L469 — `the real Muse screenshot` → `the real reference screenshot` (replaced)
- L476 — `against Muse's grey` → `against the reference's grey` (replaced)
- L502 — `(real Muse app, light)` → `(reference app, light)` (replaced)

### nova-vc92/ADDENDA.md

- L77 — `Muse-parity set` → `Reference-parity set` (replaced)
- L77 — `a Muse skill whose job` → `a reference-platform skill whose job` (rewritten)

### nova-vc92/FULL-WORK-LIST.md

- L33 — `Muse's skills as the reference, renamed to Nova` → `the reference skill set as the starting point, renamed to Nova` (rewritten)

### nova-vc92/FENCE-RECORD-VC92.md

- L120 — `Muse's own 58 skills` → `the reference set's own 58 skills` (rewritten)
- L127 — `Muse's hosted surface` → `the hosted surface set of record` (rewritten)
- L152, L459 — `32-doc Muse map` → `32-doc reference map` (replaced)
- L159 — `not Muse's` → `not the reference's` (replaced)
- L514 — `Muse's own 58 dispositioned` → `the reference set's own 58 dispositioned` (rewritten)
- L665 — `Muse's hosted surfaces with no` → `Hosted surfaces with no` (replaced)

### nova-vc94/FENCE-RECORD-VC94.md

- L97, L540, L630 — `Muse-avatar` → `reference-avatar` (replaced)
- L437 — `Muse's way` → `the reference way` (replaced)
- L456 — `Muse's Feed card form` → `the Feed card form of record` (rewritten)
- L458 — `his Muse Feed screenshot` → `his reference Feed screenshot` (replaced)

### nova-vc94/STEERING.md

- L161 — `like Muse's` → `like the reference's` (replaced)
- L165 — `the way Muse's` → `the way the reference's` (replaced)
- L178 — `Muse's chat lands` → `The reference's chat lands` (replaced)
- L415 — `same ones muse has` → `same ones the reference has` (replaced)
- L418 — `the way Muse presents` → `the way the reference presents` (replaced)
- L426 — `Muse's; the voices themselves` → `the reference's; the voices themselves` (replaced)
- L435 — `changed to Muse's Feed, the exact way` → `changed to the Feed of record, the exact way` (rewritten)
- L437 — `Muse's Feed as` → `the reference Feed as` (replaced)
- L438 — `like muse exact way` → `like the reference exact way` (replaced)
- L439 — `The Muse screenshot is the reference of record` → `The reference screenshot is the screenshot of record` (rewritten)
- L441 — `Muse's Feed form` → `the Feed card form of record` (rewritten)
- L468 — `the size of muse avartar` → `the size of the reference avatar` (replaced)
- L469 — `MUSE-AVATAR SIZE` → `REFERENCE-AVATAR SIZE` (replaced)
- L469 — `in the Muse app` → `in the reference app` (replaced)
- L482 — `Muse avatar size` → `reference avatar size` (replaced)

### nova-vc92/DISPOSITIONS.md

- L205 — `## Muse parity set` → `## Reference parity set` (replaced)
- L209 — `Muse's avatar tools` → `the reference platform's avatar tools` (rewritten)
- L211 — `Muse's secure connection flow` → `the reference platform's secure connection flow` (rewritten)
- L239 — `Muse's own early-access program` → `the reference platform's own early-access program` (rewritten)
- L240 — `Muse's product pipeline` → `the reference platform's product pipeline` (rewritten)
- L241 — `Muse's internal database` → `the reference platform's internal database` (rewritten)
- L247 — `Muse's self-knowledge corpus` → `the reference platform's self-knowledge corpus` (rewritten)
- L256 — `Muse subscription/plan accounting` → `the reference platform's subscription/plan accounting` (rewritten)

### nova-vc94/DISPOSITIONS.md

- L205 — `## Muse parity set` → `## Reference parity set` (replaced)
- L209 — `Muse's avatar tools` → `the reference platform's avatar tools` (rewritten)
- L211 — `Muse's secure connection flow` → `the reference platform's secure connection flow` (rewritten)
- L239 — `Muse's own early-access program` → `the reference platform's own early-access program` (rewritten)
- L240 — `Muse's product pipeline` → `the reference platform's product pipeline` (rewritten)
- L241 — `Muse's internal database` → `the reference platform's internal database` (rewritten)
- L247 — `Muse's self-knowledge corpus` → `the reference platform's self-knowledge corpus` (rewritten)
- L256 — `Muse subscription/plan accounting` → `the reference platform's subscription/plan accounting` (rewritten)

### nova-vc95/track-b/DISPOSITIONS.md

- L205 — `## Muse parity set` → `## Reference parity set` (replaced)
- L209 — `Muse's avatar tools` → `the reference platform's avatar tools` (rewritten)
- L211 — `Muse's secure connection flow` → `the reference platform's secure connection flow` (rewritten)
- L239 — `Muse's own early-access program` → `the reference platform's own early-access program` (rewritten)
- L240 — `Muse's product pipeline` → `the reference platform's product pipeline` (rewritten)
- L241 — `Muse's internal database` → `the reference platform's internal database` (rewritten)
- L247 — `Muse's self-knowledge corpus` → `the reference platform's self-knowledge corpus` (rewritten)
- L256 — `Muse subscription/plan accounting` → `the reference platform's subscription/plan accounting` (rewritten)

### nova-vc96/DISPOSITIONS.md

- L205 — `## Muse parity set` → `## Reference parity set` (replaced)
- L209 — `Muse's avatar tools` → `the reference platform's avatar tools` (rewritten)
- L211 — `Muse's secure connection flow` → `the reference platform's secure connection flow` (rewritten)
- L239 — `Muse's own early-access program` → `the reference platform's own early-access program` (rewritten)
- L240 — `Muse's product pipeline` → `the reference platform's product pipeline` (rewritten)
- L241 — `Muse's internal database` → `the reference platform's internal database` (rewritten)
- L247 — `Muse's self-knowledge corpus` → `the reference platform's self-knowledge corpus` (rewritten)
- L256 — `Muse subscription/plan accounting` → `the reference platform's subscription/plan accounting` (rewritten)

### nova-vc97/DISPOSITIONS.md

- L205 — `## Muse parity set` → `## Reference parity set` (replaced)
- L209 — `Muse's avatar tools` → `the reference platform's avatar tools` (rewritten)
- L211 — `Muse's secure connection flow` → `the reference platform's secure connection flow` (rewritten)
- L239 — `Muse's own early-access program` → `the reference platform's own early-access program` (rewritten)
- L240 — `Muse's product pipeline` → `the reference platform's product pipeline` (rewritten)
- L241 — `Muse's internal database` → `the reference platform's internal database` (rewritten)
- L247 — `Muse's self-knowledge corpus` → `the reference platform's self-knowledge corpus` (rewritten)
- L256 — `Muse subscription/plan accounting` → `the reference platform's subscription/plan accounting` (rewritten)

### goals/nova-app-build/files/BUILD-REPORT-VC94.md

- L36 — `Muse-avatar` → `reference-avatar` (replaced)
- L111 — `Muse's Feed form` → `the Feed card form of record` (rewritten)
### goals/nova-app-build/files/BUILD-REPORT-NOVA-LOOK-FIX4.md (renamed — see §2)
- No prose corrections: every occurrence in this file is an identifier of
  record (lane name and paths in the title and file lines, and the lane's
  fence-record filename) — listed in §3, exceptions X6–X9.

## 2. File renames

- `goals/nova-app-build/files/BUILD-REPORT-MUSE-LOOK-FIX4.md` →
  `goals/nova-app-build/files/BUILD-REPORT-NOVA-LOOK-FIX4.md`
- `goals/nova-app-build/files/BUILD-REPORT-MUSE-LOOK-FIX5.md` →
  `goals/nova-app-build/files/BUILD-REPORT-NOVA-LOOK-FIX5.md`
- References to the old names inside the swept set were updated
  (UI-BUILD-SPEC.md L15 and L501, listed in §1). A scope-wide search for the
  old names returns no remaining references.

## 3. Functional exceptions — occurrences left in place, with reasons

Renaming any of these would break a path, falsify which artifact or provider
a record names, or misidentify the very items a disposition decided on. All
are identifiers, not prose references.

- **X1 — Provider label.** `goals/nova-app-build/files/BUILD-REPORT-VC80.md`
  L27: "Muse AI/Anthropic" in the build's provider-door roster (Gemini,
  OpenRouter, OpenAI, Muse AI/Anthropic, Local). It is a third-party
  provider's real product name in a factual list of which providers that
  build offered; renaming it would falsify the roster.
- **X2 — Lane directory paths (frozen vc61 lane).**
  `goals/nova-app-build/files/LFM3-ROUTER-SPEC.md` L81:
  `~/workspace/nova-muse-look-fix4/` and `~/workspace/nova-muse-look-fix5/`
  — the actual directories on disk, named in a verified path/MD5 statement.
- **X3 — Lane directory path.** `goals/nova-app-build/files/V1520-UI-DIFF.md`
  L25: `~/workspace/nova-muse-look/` — the actual directory holding the
  F-AO freeze record the line cites.
- **X4 — Lane paths + preview directory.**
  `goals/nova-app-build/files/UI-BUILD-SPEC.md` L14
  (`~/workspace/nova-muse-look-fix5/`), L22 and L502
  (`~/workspace/your_files/nova-muse-face/`) — real directories cited as the
  spec's sources.
- **X5 — Lane name.** `nova-vc90/FENCE-RECORD-VC90.md` L193: "the STALE
  nova-muse-look lane" — the lane's directory name of record.
- **X6–X9 — BUILD-REPORT-NOVA-LOOK-FIX4.md identifiers.** L1 (lane name
  `nova-muse-look-fix4` in the title), L5 (`~/workspace/nova-muse-look-fix3/`),
  L11 (`~/workspace/nova-muse-look-fix4/build/…`), L188
  (`FENCE-RECORD-MUSE-LOOK-FIX4.md` — the filename of the vc61 lane's own
  fence record, an artifact outside this sweep's rename set).
- **X10–X14 — BUILD-REPORT-NOVA-LOOK-FIX5.md identifiers.** L1 (the lane
  codename `MUSE-LOOK-FIX5` in the title — the lane's identifier of record),
  L4 and L10 (`~/workspace/nova-muse-look-fix5/…` paths), L136
  (`~/workspace/your_files/nova-muse-face/`), L243
  (`FENCE-RECORD-MUSE-LOOK-FIX5.md` — the vc62 lane's fence-record
  filename, outside this sweep's rename set).
- **X15 — Platform path.** `nova-vc92/DISPOSITIONS.md`,
  `nova-vc94/DISPOSITIONS.md`, `nova-vc95/track-b/DISPOSITIONS.md`,
  `nova-vc96/DISPOSITIONS.md`, `nova-vc97/DISPOSITIONS.md` — each at L205:
  `/opt/muse/skills` — the real filesystem path of the reference platform's
  skill catalogue that the dispositions enumerate.
- **X16 — Skill identifiers.** The same five DISPOSITIONS.md files, each at
  L239 (`muse-early-access`), L240 (`muse-feedback`), L241 (`muse_db`) —
  the exact skill IDs in that catalogue; the disposition entries decide the
  fate of those named skills, so renaming them would falsify the record of
  what was dispositioned. (Their prose explanations were corrected — see §1.)

**Not an occurrence:** `goals/nova-app-build/files/BUILD-REPORT-VC69.md`
L626 contains the letter sequence inside "neo-museum.md" (a motionsites
example filename in a file listing) — the word "museum", not the product
name. Left as-is.

## 4. Final verification rescan

Command (run 2026-11-19, after all corrections and renames):

```
cd ~/workspace && grep -rni 'Muse' goals/nova-app-build/ \
  nova-vc90/*.md nova-vc92/*.md nova-vc94/*.md nova-vc95/*.md \
  nova-vc95/track-b/*.md nova-vc96/*.md nova-vc97/*.md
```

Result: **37 lines / 38 substring occurrences.** Classification of every hit:

- 37 occurrences are the product name inside identifiers — **all of them
  listed in §3** (X1–X16): lane/directory paths and filenames of record
  (16), the provider label (1), the platform path (5), and the three skill
  identifiers across five DISPOSITIONS copies (15) — of which the five
  `muse_db` hits are why a word-boundary count (32) reads lower than the
  substring count: the underscore is a word character.
- 1 occurrence is the letter sequence inside "museum" (BUILD-REPORT-VC69.md
  L626) — not the product name.
- **Occurrences outside the listed exceptions: 0.**

Note on this report itself: it necessarily quotes the prohibited name in
old-text citations (§1) and exception listings (§3) — it is the cleanup's
record, not a Nova product document, and the rescan above was run before it
was written. Any future rescan should exclude this file by name.

Spot verification: rewritten passages were re-read in place (GOAL.md,
BUILD-REPORT-UI.md charter lines, UI-BUILD-SPEC.md §4, NOVA-CAPABILITIES-
MASTER.md, vc94 STEERING Orders 13/15, DOCUMENTATION-AUDIT-REPORT.md) —
sentences remain technically accurate; sizes, counts, verdicts and dates
unchanged. One sentence (vc94 STEERING, Order 15) keeps a slightly redundant
phrasing ("the reference Feed as the reference") because smoothing it would
have changed what the sentence records.

**Out of scope and untouched, as ordered:** the vc98 lane
(`~/workspace/nova-vc98/`), the in-app documents inside any build tree,
source code, `~/MEMORY.md`, `~/AGENTS.md`, lane working subdirectories
(workers/, audit/, snapshots/, build trees, logs). `nova-vc96/
EXTERNAL-PATCH-2026-11-19.diff` was scanned — zero occurrences; untouched.

## 5. In-app documents (vc98 build)

**COMPLETED at the vc98 freeze (2026-11-19).** The in-app side of the cleanup landed in Nova v15.5.11: 16 occurrences in 4 document files renamed/reworded, the doc map rewritten in her own terms, and the permanent validation gate runs in the build battery twice — on the source tree and inside the shipped APK — both green at freeze, both proven red on scratch copies. Parent verification from the shipped file: the word occurs 0 times in the shipped documents (28 documents, including the three new loop documents). The lane's full corrections record follows verbatim.

# CLEANUP-CORRECTIONS — vc98 / Nova v15.5.11 (Lane W10 sweep + Lane W11F gate finish)

My side's corrections file for the parent's master cleanup report. Owner directive of record (2026-11-19 13:47 EST): Nova's documentation AND build records carry no "Muse" at all — replaced with Nova where appropriate, rewritten where a swap would be inaccurate; an automated documentation validation test joins the build pipeline permanently (scans source AND generated/shipped docs, case-insensitive, fails + blocks release, reports exact file+line); functional provider/API/package names are NOT renamed — listed separately with locations + reasons.

Lane sources: `workers/W10-NOMUSE.md` (the sweep) and `workers/W11-NAMEGATE.md` (the gate finish, proofs and dispositions). Device proof pending for everything.

## (a) In-app document changes made by the sweep (W10)

16 occurrences on 12 lines, in 4 files, all under `project/assets/docs/`; zero in `project/assets/connectors/`. End state: `grep -Rin "muse" project/assets/docs project/assets/connectors` → zero matches.

| File : line | Before → after |
|---|---|
| docs/connectors.md:29 | "the 113-entry Muse-mirror catalogue" → "the 113-entry mirrored catalogue" (count and claim unchanged) |
| docs/feeds.md:21 | "Every story is a card, in Muse's Feed form:" → "in her Feed card form:" |
| docs/index.md:35 | "the Feeds tab in Muse's Feed card form (the card form since vc94)" → "in her Feed card form (the card form since vc94)" |
| docs/index.md:39 | Heading "## The Muse doc map (vc92, P-7)" → "## The doc map (vc92, P-7)" |
| docs/index.md:41 | "Muse's doc set (32 files) against this set, of record:" → "The counterpart doc set (32 files) this set was mapped against at vc92, described in her own terms, of record:" |
| docs/index.md:43 (2 occ.) | "muse.md → book-skills-docs.md + this index" → "the counterpart set's own index document → book-skills-docs.md + this index"; "Muse's self-improvement programme as such has no phone counterpart" → "the counterpart's self-improvement programme as such has no phone counterpart" (every other counterpart filename/mapping on the line stands verbatim) |
| docs/index.md:44 (4 occ.) | "Muse's other clients (… not Muse's)" → "the counterpart's other clients (… not the counterpart product's)"; "feed.md — Muse's agent-authored Feed is a different product…" → "the counterpart's agent-authored Feed…"; "devices/ (7 files: …) — Muse's companion-device surfaces" → "the counterpart's companion-device surfaces" (all named-not-applicable items, reasons and dates stand verbatim) |
| docs/updates.md:43 (vc94 item 1) | "the size her owner set by eye against his Muse app" → "against his reference app" (the wording updates.md itself already uses for the same app at vc94 items 8, 15, 16; historical claim unchanged) |
| docs/updates.md:80 (vc92 item 11) | "every shipped skill and every Muse skill got an individual disposition" → "every shipped skill and every skill in the counterpart library got an individual disposition" (the dispositions did cover both sets — 192 shipped + 58 counterpart, per Vc92SkillsFixture) |
| docs/updates.md:84 (vc92 item 15) | "every Muse connector covered" → "every connector in the counterpart catalogue covered" |
| docs/updates.md:109 (vc89 item 3) | "all Muse models" → "all Anthropic models" (in this build the provider is the anthropic provider — NovaBrains.providerLabel: `"anthropic" -> "Anthropic (Muse AI)"`; Anthropic is the provider's own name, so the catalogue claim stays true) |
| docs/updates.md:114 (vc89 item 8) | "switch provider right there (Gemini, OpenRouter, OpenAI, Muse, Local)" → "(Gemini, OpenRouter, OpenAI, Anthropic, Local)" — same provider set, named by its own name. NOTE: the on-screen picker chip for this provider still reads "Muse" in code — see F-3/F-7 below; the UI label is the owner's call. |

No gate pinned any of the removed text; no gate was edited by the sweep (W10 §4: the Vc92LaneH `p7.index-has-muse-map` assertion substrings, Vc92DocsCensusFixture, Vc94ConnectorsFixture and Vc92WebVoiceFixture pins all preserved verbatim and re-verified by grep after the edits).

## (b) The validation gate

- **Fixture:** `tests/fixtures/Vc98NoMuseDocsFixture.kt` (`com.nova.agent.Vc98NoMuseDocsFixture`), registered in `tests/run-fixtures-parity.sh` as suite `vc98-nomuse-docs-check` (compile list + run line, added by W10; the script itself was not edited by W11F).
- **Match rule:** word-boundary regex `\bmuse\b`, case-insensitive. Catches the standalone word in every swept form — plain, possessive ("Muse's": the apostrophe is a boundary), hyphenated compounds ("Muse-mirror": the hyphen is a boundary), filename stems ("muse.md"). Does NOT catch words that merely contain the letters: "museum"/"Museum" stay green (the letter after the token is a word character, so no boundary) — `project/assets/skills/productivity/maps/SKILL.md` carries both legitimately.
- **Scope (documentation only):** every `.md` and `.txt` file under `project/assets/` — docs/, connectors/, roster/, skills/, third-party/ and the root `.txt` files (nova-contract.txt, phone-core.txt). Data files are not documentation prose and are out of scope (see (c)/(d)).
- **Reporting:** line-precise — every failure names file, 1-based line number and the full matched line; exit 1 on any failure.
- **Two modes, one rule:** SOURCE mode (the battery's invocation; arg = tree root) walks `<tree>/project/assets`. APK mode (arg = an `.apk`/`.zip` file) opens the archive as a zip and scans the same documentation entries inside it (`assets/**` `.md`/`.txt`) — the shipped-file half of the directive: a green tree with a stale shipped file still fails.
- **Positive controls (anti-vacuity):** assets scope exists; documentation set non-empty; docs/index.md and connectors/agentmail.md are among the files searched; source mode additionally requires every documentation area (docs, connectors, roster, skills, root .txt) represented; >10,000 chars of document text read.

**Four proofs (Lane W11F, standalone compile against the toolchain's kotlin-compiler 2.4.21 — the way W10 compiled it; logs under /tmp/w11f/ at run time):**

1. **Source mode GREEN on the real tree** — exit 0, 266 PASS / 0 FAIL, `Vc98NoMuseDocsFixture: ALL PASS`.
2. **Source mode RED on a scratch copy** — the assets set copied to /tmp, one line planted as line 31 of the scratch `docs/feeds.md` → exit 1, exactly one failure, naming the exact file + line: `FAIL vc98-nomuse: project/assets/docs/feeds.md:31: Planted for the red proof: Muse`; `1 FAILURES`. Scratch deleted after; the word was never planted in the real tree (real feeds.md still 30 lines).
3. **APK mode GREEN on the existing `build/Nova-parity-dev.apk`** — exit 0, 265 PASS / 0 FAIL, `ALL PASS`.
4. **APK mode RED on a scratch ZIP** — a /tmp zip rebuilt from the real APK's entries with one line planted as line 31 of the `assets/docs/feeds.md` entry → exit 1, exactly one failure, naming the exact entry + line: `FAIL vc98-nomuse: assets/docs/feeds.md:31: Planted for the red proof: Muse`; `1 FAILURES`. Scratch deleted after; the real APK was never modified.

**Fixture defect found and fixed by W11F (the reason the original W11 lane's extension never ran):** as extended, the fixture did not compile — `error: syntax error: Unclosed comment` at end of file. The KDoc phrase `(assets/**.md/.txt)` contains the sequence `/*`, which opens a *nested* block comment in Kotlin, so the KDoc's own closing delimiter only closed the nested comment. One-line fix, comment text only: `(assets/**.md/.txt)` → `(the .md and .txt entries under assets/)`. No code, rule, scope or battery-invocation change; after the fix the standalone compile is clean and all four proofs above were run against the fixed fixture.

## (c) FUNCTIONAL EXCEPTIONS — occurrences that must remain (exact file + line + why)

Renaming any of these would break function (provider routing, key-capture aliases, model-id lookups) or falsify data (another maker's actual product/model names presented as catalogue fact). None were edited. From W10's census (F-1…F-20 in substance), plus the exact catalogue count from W11F's wider scan.

### project/src — provider / picker UI labels and mappings

- **F-1** `project/src/com/nova/agent/NovaBrains.kt:1614` — `"anthropic" -> "Anthropic (Muse AI)"` — providerLabel() display name for the anthropic provider; the provider's own product name.
- **F-2** `project/src/com/nova/agent/NovaBrains.kt:2162` — `ModelEntry("anthropic", "claude-sonnet-4-5", "Muse", 200000, …)` — picker display name paired with the functional model id `claude-sonnet-4-5`.
- **F-3** `project/src/com/nova/agent/NovaBrains.kt:2163` — `ModelEntry("anthropic", "claude-haiku-4-5", "Muse", 200000, …)` — same, id `claude-haiku-4-5`.
- **F-4** `project/src/com/nova/agent/NovaBrains.kt:2164` — `ModelEntry("anthropic", "claude-opus-4-1", "Muse", 200000, …)` — same, id `claude-opus-4-1`.
- **F-5** `project/src/com/nova/agent/NovaBrains.kt:2165` — `ModelEntry("anthropic", "claude-sonnet-4-20250514", "Muse", 200000, …)` — same, id `claude-sonnet-4-20250514`.
- **F-6** `project/src/com/nova/agent/NovaChatDoors.kt:172` — `"anthropic", "anthropic key", "Muse", "Muse ai", "Muse key" -> "anthropic"` — /key capture input aliases: the words the owner may actually type to file an Anthropic key; removing them breaks the capture for those phrasings. Functional, never displayed.
- **F-7** `project/src/com/nova/agent/NovaModelPicker.kt:168` — `"anthropic" to "Muse",` — SWITCHER_CHIPS picker chip label (owner-facing; renaming the provider's product label is the owner's call, flagged at updates.md:114 above).
- **F-8** `project/src/com/nova/agent/NovaModelPicker.kt:324` — `"anthropic" -> "Choose a Muse AI model"` — picker title.
- **F-9** `project/src/com/nova/agent/NovaModelPicker.kt:610` — `"anthropic" -> "Choose a Muse AI model"` — picker title, second render site.
- **F-10** `project/src/com/nova/agent/NovaModelPicker.kt:1038` — `groupHeader("Muse AI (Anthropic)", …)` — picker group header.
- **F-11** `project/src/com/nova/agent/NovaModelPicker.kt:1043` — "Couldn't reach Anthropic — showing the built-in list of Muse models instead. It is a built-in list, not a live result." — truthful fallback notice; the built-in list is Anthropic's models.
- **F-12** `project/src/com/nova/agent/NovaModelPicker.kt:1046` — "Showing the built-in list of Muse models — save your Anthropic key and reopen this picker to refresh it live." — same.
- **F-13** `project/src/com/nova/agent/NovaModelPicker.kt:1052` — "List: live probe from api.anthropic.com · Muse models only." — truthful provenance line for the live probe.
- **F-14** `project/src/com/nova/agent/NovaSettingsKeys.kt:68` — `Provider("anthropic", "Muse AI (Anthropic)", "anthropic", "anthropicModel", "claude-sonnet-4-20250514", "anthropic", "anthropic")` — Brain & keys provider label + functional default model id.
- **F-15** `project/src/com/nova/agent/NovaAutoRun.kt:2409` — `.put("note", "Basic facts read on-phone. A full reverse-engineering read is done on the PC/Muse side, not on this phone.")` — tool-result note string; functional output text, not a provider/UI label; listed for completeness.

All other project/src occurrences (54 of 69 grep lines) are comments/KDoc only (e.g. "Muse-look", "Muse-avatar size") — never displayed, never executed; the `.orig` backups (NovaMainActivity.kt.orig, NovaBridge.java.orig) duplicate comment lines only. One substring false positive in src: "museum" in the TLD list at `project/src/com/nova/agent/NovaLinkify.kt:69` — not the word, and the gate's word-boundary rule does not match it.

### project/assets/model-catalogs.json — bundled model catalogue (picker display data; a .json data file, outside the documentation gate's scope)

- **F-16** `model-catalogs.json:8332` — `"name": "Muse"` (anthropic list, id `claude-sonnet-4-5` at :8331)
- **F-17** `model-catalogs.json:8337` — `"name": "Muse"` (id `claude-haiku-4-5` at :8336)
- **F-18** `model-catalogs.json:8342` — `"name": "Muse"` (id `claude-opus-4-1` at :8341)
- **F-19** `model-catalogs.json:8347` — `"name": "Muse"` (id `claude-sonnet-4-20250514` at :8346)
- **F-20 — Meta's own model names in the OpenRouter list: exactly 10 id/name pairs (20 lines).** These are a different maker's actual product names and functional OpenRouter model ids — renaming an id breaks the API lookup; renaming a name falsifies the catalogue:
  - :443 `"id": "meta/muse-ember"` / :444 `"name": "Meta: Muse Ember"`
  - :884 `"id": "meta/muse-spark-open"` / :885 `"name": "Meta: Muse Spark Open"`
  - :1072 `"id": "meta/muse-wonder"` / :1073 `"name": "Meta: Muse Wonder"`
  - :2090 `"id": "meta/muse-spark-1.3-contributor"` / :2091 `"name": "Meta: Muse Spark 1.3 Contributor"`
  - :2108 `"id": "meta/muse-spark-1.3"` / :2109 `"name": "Meta: Muse Spark 1.3"`
  - :2296 `"id": "meta/muse-spark-1.2-contributor"` / :2297 `"name": "Meta: Muse Spark 1.2 Contributor"`
  - :2651 `"id": "meta/muse-glimmer-30b"` / :2652 `"name": "Meta: Muse Glimmer 30B"`
  - :2667 `"id": "meta/muse-glimmer-30b:batch"` / :2668 `"name": "Meta: Muse Glimmer 30B (batch)"`
  - :2698 `"id": "meta/muse-spark-1.2"` / :2699 `"name": "Meta: Muse Spark 1.2"`
  - :3003 `"id": "meta/muse-spark-1.1"` / :3004 `"name": "Meta: Muse Spark 1.1"`

Exact total for the file (W11F, `grep -c -i muse`): **24 matching lines** = F-16…F-19 (4) + F-20's 10 pairs (20). No other line in the file matches.

### Wider scan (W11F) — nothing else found

- Recursive word-boundary scan of ALL files under `project/assets/` (every extension): zero hits outside model-catalogs.json.
- Recursive substring scan (text files) under `project/assets/`, excluding model-catalogs.json: only the two "museum" false positives — `skills/productivity/maps/SKILL.md:88` ("museum" in a place-type list) and `:114` ("Louvre Museum") — legitimate prose, correctly outside the word-boundary rule, no change.

## (d) Root-assets disposition (the one file directly under project/assets/)

Checked with `grep -I` (text files only, so the binary images cannot confuse the result): exactly **one** file directly under `project/assets/` matches a case-insensitive "muse" search — **`project/assets/model-catalogs.json`**. The other root files (nova-contract.txt, phone-core.txt, device-survival.json, nova-skills-index.json) do not match.

Disposition: **functional exception — no change.** It is a `.json` data file (the bundled model catalogue the picker reads), not documentation prose, so it is outside the gate's documentation scope by design. Every one of its 24 matching lines is catalogue data dispositioned at F-16…F-20 above: Anthropic's own model display names paired with functional model ids, and Meta's own model ids/names. Rewriting them would break model-id lookups and falsify the catalogue. The root `.txt` documentation files are inside the gate's scope and are green (proof 1 covers them).

## (e) Closing notes

- vc98's own lane records — W10's report (`workers/W10-NOMUSE.md`), this file, and W11F's lane report (`workers/W11-NAMEGATE.md`) — quote the removed word only as documentation OF the sweep (before→after pairs, exception lists, proof lines). They are build records, not shipped documentation; they are flagged here for the parent's master cleanup report, which owns the records-side disposition under the same directive.
- The gate's own source (`tests/fixtures/Vc98NoMuseDocsFixture.kt`) and its battery registration necessarily name the token they scan for; that is the test doing its job, not documentation prose.
- **Completion statement:** final completion of the no-"Muse" name rule is claimed only when the scan + validation pass on the frozen tree AND the shipped APK. Lane W11F has proven both modes both ways against the current tree and the existing dev APK (proofs 1–4 above); the coordinator appends the frozen-tree and shipped-APK gate results at freeze, and only those results close the claim.

## Freeze verification (coordinator, 2026-11-19 — appended at freeze)

The cleanup is complete on the frozen tree and the shipped file:

- Source-mode validation on the frozen tree (battery suite
  vc98-nomuse-docs-check, battery-1 of record): PASS — the
  word-boundary case-insensitive scan over every .md/.txt
  under project/assets/ finds no occurrence.
- APK-mode validation on the shipped file (battery suite
  vc98-nomuse-apk-check, same battery, against
  build/Nova-parity-dev.apk = ~/workspace/Nova-v15.5.11.apk,
  SHA-256 e677f55b184f0aca651922a77a9cc89f8cf0e8e1c428a6475fcef2a4acdb33ce):
  PASS — the documentation entries inside the shipped APK
  scan clean, line-precise, zero occurrences.
- The frozen battery as a whole: 102 recorded suites, ALL
  PASS (6,024 PASS check lines), grudge gate green.
- The functional exceptions listed above (F-1…F-20 and the
  model-catalogue pairs) stand as listed, untouched, for the
  owner's word.
