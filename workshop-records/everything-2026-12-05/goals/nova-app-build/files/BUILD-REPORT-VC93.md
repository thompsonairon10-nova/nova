# BUILD REPORT — vc93 / Nova v15.5.6 — THE UI AUDIT BUILD

Date: 2026-11-19. Charter: the owner's URGENT UI audit order
of 2026-11-19 05:12 EST, plus the three bundled-document
corrections carried from the vc92 audit, plus the AAA-GRADE
ENGINEERING STANDARD (owner order 2026-11-19 05:39 EST) —
applied to this build and shipped inside it. Base: frozen
vc92 (v15.5.5). The separate UI AUDIT REPORT
(`UI-AUDIT-REPORT.md`, same folder) carries every issue, root
cause, repair and test; the fence record
(`~/workspace/nova-vc93/FENCE-RECORD-VC93.md`) carries the
gate register and document register.

## Shipped binary (verified from the file)

- `~/workspace/Nova-v15.5.6.apk` — 43,669,228 bytes
- MD5 `84b20d8669440defc896776ba1fc6eb7`
- SHA-256 `2bbf3475dabd1d0001f0b396b87929230daa8cc39b9032d45500448d9e46ee52`
- versionCode 93 / versionName 15.5.6 / targetSdk 35,
  lineage signer (0c18ffe6…) — installs over v15.5.5, data
  preserved.

## Battery

77 recorded suites, **77 ok, 0 not-ok** — FIXTURES: ALL PASS
on the shipped build's classes; grudge gate: all 11 CHECKED-
PASS or RETIRED. Two suites are new in this build
(vc93-panel-lifecycle-check, vc93-ui-check). 15 gate-
expectation corrections, all pre-freeze, each with a dated
reason in the fence; no value pin was weakened.

## What the audit found and what was repaired

76 findings across four inspection lanes. The headline:

- **The stuck tab glow (Blocker) — root-caused and
  repaired.** In the docked panel the tab rows rendered
  under a render-once flag that only dock visibility could
  invalidate; selection was never an input, so the active
  treatment stayed on the first-rendered row (and a second
  leg — a cancellable animation settle — made it
  intermittent under rapid switching). The render policy is
  now a seam that re-renders when the selected tab differs
  from the tab the rows were rendered for. A new lifecycle
  fixture proves the policy through return-to-tab, rapid
  switching, animator supersede and cold start. The old
  battery was green while the phone was wrong because no
  fixture could see a rendered row — that gate gap is
  repaired too, and the final acceptance is the Tier-2
  device script in the UI Audit Report (DEVICE PROOF
  PENDING, as the owner's order requires).
- **Panel correctness:** dock-internal chat-list actions no
  longer tear the dock into full-page navigation; opening
  the panel from Her page no longer poisons the remembered
  tab (it recorded a value the tab system can never select,
  so the panel forgot the real tab); a closing drawer no
  longer takes taps.
- **Chat and the steps/thinking form:** settled thinking
  episodes can no longer sit truncated; the spinner, the
  thinking dot and the working dots all draw their phase
  from the clock, so re-renders no longer restart them;
  per-render costs cut (icon-id cache, counter-based growth,
  in-place reveal); the secure-entry card moved to a stable
  host so re-renders can't kill its focus/keyboard; the
  White theme's flat step inks were deepened from ~1.9:1 to
  readable values (dark values untouched; the boxed editor
  pieces stay dark in both themes, as the form specifies);
  touch targets raised (48dp hit containers at header/
  composer/panel sites; the steps form's own sizes set to
  preserve the approved form exactly); option chips wrap
  instead of clipping; the files-changed bar now counts
  files, not steps; the diff index shows full paths; the
  stray checkmark glyph is gone; the vc92 logo-clearance fix
  was re-verified as holding, and its hidden-logo dead band
  now stands down.
- **Screens and Settings:** the calendar's weekday header
  now follows the grid's own locale (on a US phone every
  date sat under the wrong weekday) and its day math goes
  through the calendar (the November fall-back week no
  longer duplicates a date) — both fixture-proven; Plaid and
  Voice test verdicts no longer erase themselves; the Wallet
  page can no longer hijack navigation after an OAuth
  return; Goals/Ideas delete is armed, not instant; exports
  gained the Share door that makes the round trip possible;
  Settings self-refreshes keep scroll position; rows across
  the app gained press feedback and 48dp floors; the signed-
  out gate now honours the owner's theme pick (it hard-coded
  dark); App lock OFF verifies the PIN in-page; assorted
  copy, radius, sizing and dead-end repairs per the audit
  report.
- **The three bundled-document corrections** (from the vc92
  audit) landed, every claim re-verified against the shipped
  code: browser.md (one keyless DuckDuckGo endpoint, results
  capped at 10, fetch returns no links), voice.md (no
  auto-speak switch exists — she speaks through the `speak`
  tool; no stored voice pick), workers-and-roster.md (pool
  at most 3, at most 4 rounds, the read-only worker subset
  and its named refusal). A fourth document, help-and-
  support.md, carried the same voice error and was corrected
  with them.
- **The AAA standard shipped as her document:**
  `engineering-standard.md` now sits in her bundled
  documents, indexed in her documents home like her other
  core documents — the shipped Nova works under the standard
  herself. Her updates page carries the vc93 entry.

## Named NOT-DONEs (owner decisions and recorded limits)

- **Dark palette vs Midnight Professional (A4-1):** the
  shipped dark diverges on 8 of 10 values — but the shipped
  set is the owner's own later Standard Look (vc73
  Amendment 8) and he ordered his dark mode untouched in
  vc88. No value was changed; his word settles which set is
  of record. (Light matches White Professional exactly.)
- **Five doorless pages (A3-3):** Today, Project detail,
  Languages, Sites, People are built and routed with no
  inbound door. Door, delete, or keep — his call; the
  cheapest dooring is specced in the audit report.
- **No return-to-tab after process death (A1-6)** — owner's
  call; cold-start behaviour is consistent today.
- **Logo band in landscape (A2-8 residue)** — shrinking his
  mark is his call.
- **A2-3** shipped at the specced minimum; full incremental
  thread rendering is named as a build-sized limitation in
  the fence. One accepted 8dp margin inconsistency (A3-26)
  and one named calendar residual are recorded the same way.

## Device proof owed (not claimed)

Install over v15.5.5, then the UI Audit Report §6 list — the
Tier-2 glow script first (every door × every tab, rapid
switching, state restore, one rotation), then animation
steadiness, secure-card focus, Settings scroll, armed
delete, Wallet return, export round trip, Feeds offline
line, and the signed-out gate in White and System.
