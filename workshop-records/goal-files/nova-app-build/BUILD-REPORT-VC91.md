# BUILD REPORT — vc91 / Nova v15.5.4

Frozen green 2026-11-19 ~04:20 UTC. One change of record: the
steps + thinking form the owner shaped across the 2026-11-18
evening previews and approved at 22:23 EST ("Perfect build it
now"), escalated the same minute to LAW ("This is law exact
way") — the shipped form matches the preview of record exactly.
Full record: ~/workspace/nova-vc91/FENCE-RECORD-VC91.md.

## THE BUILD OF RECORD

- File: `~/workspace/Nova-v15.5.4.apk`
- Size: **49,575,223 bytes**
- MD5: `063ea20438932dc4182eb13ad5de0dd0`
- SHA-256: `b328083a58a1444660a7bac2cb587d5520c2c3269245a84efa69a53152f91030`
- Badging (from the binary): package `com.nova.agent`,
  **versionCode 91, versionName 15.5.4, targetSdkVersion 35**,
  minSdk 26, compileSdk 35.
- Signer (from the binary): lineage cert SHA-256
  `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6`.
- **Battery run4 (freeze run): 4,431 PASS / 0 FAIL,
  BATTERY-EXIT=0, FIXTURES: ALL PASS, grudge gate: all 11
  grudges CHECKED-PASS or RETIRED.** Logs:
  `build-vc91-run3.log`, `battery-vc91-run4.log` in
  ~/workspace/nova-vc91/. No production source changed between
  the freeze build and the freeze (mtime-verified). NOT
  uploaded — the parent verifies from the binary and delivers.

## WHAT SHIPPED

- **The dropdown:** all of a turn's steps live in one dropdown
  in the chat thread under a header that says "Working" the
  whole way through (ring spinner while she works, stops at
  the end; tap the header folds/unfolds it). Flat on the chat
  — no bubble around the whole thing; boxes only on the
  terminal block, the editor blocks and the blue status bar.
- **VS Code look:** an icon for everything (tool icons +
  file-type badges — purple K, blue MD, green APK); code
  steps open an editor block with a file tab and line
  numbers; diff rows tinted green/red; code wrapped.
- **Every tool named + telling:** each step carries its
  tool's NAME (TERMINAL, WEB SEARCH, READ, DOWNLOAD, EDIT,
  MEMORY, PACKAGE, …) and one plain sentence in her voice
  saying what she's doing — wired at all 38 emit sites plus
  every helper caller and the Java scheduled-job site (the
  model gained a persisted `tell`).
- **Steps never disappear;** no word "done" and no
  checkmarks anywhere in the steps surface (dep bars strip
  the word; the detail sheet no longer prints the settled
  state). Dependency installs are live progress bars inside
  the terminal step. Diffs land live in the edit step's
  editor block; the blue status bar is the files-changed bar
  and the diff index (tap → every changed file → tap → its
  full diff). Tap any step → the full-detail bottom sheet.
- **Thinking:** header only "Thinking", plain real reasoning,
  typewriter at the fast pace (10 ms/char), folds to the slim
  "Thinking ›" tab that stays and reopens on tap.
- **The old presentation is DELETED root-and-branch**
  (owner's order): `NovaStepBox.kt` (985 lines — the old
  renderers, blink dot, inline counts, timestamps) is gone;
  the new `NovaStepsView.kt` is the only steps surface.
  `askCard`/`secureTabCard` survive verbatim in the new
  `NovaCards.kt` (they are gate cards, not steps
  presentation). Removal census in the battery
  (`vc91-removal-check`): zero hits for the old renderer in
  source and in the shipped dex.

## GATE WORK (all pre-freeze, reasons in the fence record)

Two new fixtures (Vc91StepsLawFixture, Vc91RemovalCensusFixture);
15 fixtures re-pointed to the new object; 2 source-shape checks
excised with dated reasons; the vc90 typewriter pins re-set to
the law's fast pace; run1/run3 stale literals corrected in 8
fixtures after their behaviours were verified standing in the
production source. Two root fixes in production: the Java emit
site's tell, and the renderer's palette constants (Color.rgb
in class-init crashed host fixtures — now hex literals, same
values). Battery run3 was killed by a service restart and is
recorded invalid, not red.

## NAMED NON-EQUIVALENTS

Named in full in the fence record: the sites line renders the
model's site name + entries (the preview hard-codes one site);
dep-bar state text follows the seam's full string at
wrap-content width; editor line numbers count from 1 with
dual counters (the preview's 41–45 were mock content); the
thinking pulse is the preview's dot (vc90 pulsed the title
text); header/title ink follows the theme while the fixed VS
Code palette holds inside the boxed pieces.
