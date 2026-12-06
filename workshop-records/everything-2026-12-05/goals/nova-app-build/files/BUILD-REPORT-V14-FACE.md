# BUILD REPORT — V14 FACE + LAYOUT build

**Status: FROZEN on the folded tree. Delivery is the parent's job; nothing was uploaded or sent.**

Owner rulings implemented: 2026-11-16 22:26 EST ("the whole face" —
v14.0.0's furniture governs, all 23 DPs v14-side), 22:30–22:49 EST
(the VS Code layout family L1–L7; build order "build it by itself"),
22:52 EST (L8 — the preview panel comes out automatically when she
produces something). Machinery (brain, router, link, memory,
connectors, capabilities) stays current; the only machinery-adjacent
additions are the two the charter authorized (workTurn persistence;
the "…" menu naming).

## Freeze artifact

- **File:** `~/workspace/nova-v14-face-fold/build/Nova-parity-dev.apk`
- **Size:** 48,744,875 B
- **MD5:** `712e99bd7bd82a83c8052710d31e1adf`
- **SHA-256:** `55c7a65f409ac949f6af954fbfba703ad791e58ebcdfb2cfe2130e3d5ff4d61b`
- **Signer cert SHA-256:** `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6` (the lineage signer — installs over v15.2.6 and v15.2.7)
- **Package:** com.nova.agent; manifest carries the vc64 / 15.2.7 placeholder — **the version number is assigned by the parent at landing.**

## Landing protocol (executed as chartered)

Built on the frozen v15.2.6 tree in `~/workspace/nova-v14-face-build/`,
then folded onto vc64's frozen tree in a fresh fold lane
(`~/workspace/nova-v14-face-fold/`); neither the UI lane nor the vc64
lane was modified. The overlay: 16 source files + 15 drawable entries
+ 6 fixture files. **NovaChat.kt was a hand transplant, never a copy**
(the panel's binding condition): the 4-hunk patch (base → this build)
applied cleanly onto vc64's file; the merged file carries both this
build's workTurn sink and vc64's LFM3 router code.

**Gates on the folded tree:** build GREEN (bridge census PASS —
161 methods of record, 33,559 dex names); fixture battery
**1,739 PASS / 0 FAIL** (vc64's 1,676 + 63 net new pins from this
build). On the base lane before the fold: build OK, battery
**1,516 PASS / 0 FAIL**. NO BUILD ON RED held throughout: every red
encountered was either fixed at the root or adjudicated as a
ruling-driven expectation correction, pre-freeze, in the fence
record (`~/workspace/nova-v14-face-build/FENCE-RECORD-V14-FACE.md`,
items 1–62).

## Per-DP verdicts (DP-1…DP-23, all resolved v14-side)

- **DP-1 Bubbles — FIXED.** No bubbles: plain text rows, his ink
  #C9DBF6, hers #E8F1FF, 16sp/1.5, full-width, on the space ground.
- **DP-2 Space treatment — FIXED.** Nebula ground as a cached
  pre-rendered bitmap (NovaUi.spaceGround; ramp #060A18→#04060F→
  #03040A + three radials, panel/chat strengths), glow and glass
  restored where v14 has them.
- **DP-3 Four tabs — FIXED (as amended by L2).** The tab set is four
  (TAB_IDS = chat/ideas/goals/library; the activity's order agrees);
  the bottom tab BAR itself is removed by the layout ruling —
  navigation lives in the left panel. Her page is logo-tap only.
- **DP-4 Glyphs — FIXED.** v14's exact paths ported: Ideas bulb
  (7-radius), Goals rounded-square + check, Library filled shapes.
  Chat glyph was byte-identical, untouched.
- **DP-5 Active state — FIXED.** Colour-only active state in the
  panel's tab rows; the filled/outline drawable swap is gone.
- **DP-6 Keyboard dock — FIXED.** K-4 struck: no tab-row hide, no
  composer flush; the composer stack rides above the IME as a block
  (the bottom dock hides while the IME is up; its state is untouched).
- **DP-7 Model picker — FIXED.** The picker's named grey sub-pill
  sits INSIDE the composer bar; the sheet is v14's #modelsheet
  (#1C1C1E, r18 top, chips #2C2C2E, selected #0A84FF). The "Local ▾"
  row above the composer is gone.
- **DP-8 The blue — FIXED.** #0A84FF is the app-wide primary
  (accent() both modes): primaries, send, checks, links.
- **DP-9 Steps surface — FIXED with one PARTIAL.** Steps live only
  on the new space work panel (nebula ground, melted-edge logo,
  pulsing teal status dot, 40dp icon tiles, spinning ring on the
  running step, terminal card); the panel auto-opens on
  panel-classified step events only, gated so it never covers a
  pending gate ask, never fights the terminal, opens at most once
  per turn, and stays closed if he closes it mid-turn. Finished
  turns keep the strip "Working — tap to view · N steps · elapsed"
  (v14's exact label and elapsed format), replaying on tap.
  **PARTIAL:** diff pills show counts only (+N / −N) — the native
  step record carries counts and no diff lines exist to render;
  none were invented.
- **DP-10 Working signal — FIXED.** In chat: v14's three animated
  dots + the 45% work-dim. Thinking lives in the panel's Thinking
  dropdown; a thinking-only turn leaves v14's muted fold row in her
  message (tap → panel replay). NO MODEL LINES still governs.
- **DP-11 Her page form — FIXED.** A full-page sheet rising from
  the bottom (#05070F, translateY 103%→0, .34s), ✕ top-left +
  share top-right per the standing logo-page law.
- **DP-12 Her page contents — FIXED.** v14's inline contents: glass
  Monitor/Identity pills (Identity keeps the SOUL heart glyph),
  sessions library rendered ON the Monitor pane, inline name/SOUL
  editors, the memory surface inline, amber ACCESS WITH CARE tags,
  and the chats list on the page in glass rows.
- **DP-13 "is ready" — FIXED.** Restored as herStatus()'s resting
  state, per the 22:26 ruling (it returns as part of v14's page).
- **DP-14 Monitor — FIXED.** Black full-screen, glass chrome (exit
  circle, status pill, control pill with #0A84FF driving state);
  the status pill again shows ALL machinery notes (MON-1's
  connection-only closed set is struck); sessions on the pane
  (DP-12). Stream/takeover machinery untouched.
- **DP-15 Drawer — FIXED.** Black/white ground, 84% max 340dp both
  directions, her name 30sp/700 head, row names hidden at rest
  revealing on ~240ms hold, selected #26262B/#ECEEF2, "Create a
  space" in #0A84FF, 52dp circles + Search pill bottom row.
- **DP-16 Header controls — FIXED + the authorized naming.** Filled
  30dp small-unified controls (#26262B dark / #ECEEF2 light). The
  call pill's "…" opens a v14 chip-form chat menu naming the three
  existing doors: **Share chat, Search, Settings** (authorization b).
- **DP-17 Title — FIXED.** "Nova" 19sp/700 on non-chat screens,
  invisible on Chat.
- **DP-18 Centre mark — FIXED.** The logo leaves the header: a
  large floating N (34vw, max 150dp) over the chat, full 360°
  hue-cycle 3.5s WITH drop-shadow glow while she works, on a black
  r18 chip in light mode; the thread inset clears it.
- **DP-19 Light theme — FIXED.** v14's hybrid: light pages
  (#F4F5F7, white cards, #DFE3EA hairlines), chat + panels
  space-dark in BOTH modes (chat/panel tokens are constants).
- **DP-20 Palette — FIXED.** v14's token contract in NovaTheme
  (+ Tokens mirror): space stops, chat inks, ice family, panel
  tile/card, glass set, terminal set, status dot #5EEAD4, diff
  add/del, syntax set, care amber #FFB454, opt-chip set, seg set.
- **DP-21 Connectors segmented — FIXED.** v14's track (#26262B,
  ON #3A3A3C; light #E9EBEF / white).
- **DP-22 Message actions — FIXED.** Bordered pill tool buttons,
  v14 reaction chips (his own #0B3D91/white), opt-chips
  (#12325E/#2F7BFF/#EAF2FF, chosen #2F7BFF); the badge keeps its
  below-the-row placement.
- **DP-23 Login gate — FIXED (form), machinery note recorded.**
  v14's lock screen: black ground, 64dp #26262B disc with white
  "N", "Nova is locked", centred numeric PIN field (maxlength from
  the machinery's own 4..6 format), error #FF453A, full-width
  #0A84FF Unlock. Accounts/PIN/biometric machinery untouched
  (diff-verified); because v14's screen is single-account, a
  **"Switch account" row** sits under Unlock when >1 account
  exists — the machinery-preserving addition, recorded here as
  chartered.

## Layout verdicts (L1–L8)

- **L1 VS Code docked arrangement — FIXED.** Left chats panel,
  chat centre, right preview panel, bottom terminal panel — all
  docked; the layout adjusts (chat narrows); all three out at once
  is a first-class state. fit() guarantees the chat ≥140dp wide /
  ≥160dp tall on any phone width (proportional scale-down of the
  panels; stored sizes never mutated by fitting) — pinned by
  fixtures at 360dp and 411dp.
- **L2 Bottom icons removed — FIXED.** No tab row anywhere in the
  chat shell; the composer carries ONE small (28dp) terminal icon.
- **L3 Small unified icons — FIXED.** Every control icon shares
  the small look (30dp filled circles, 15dp glyphs; the terminal's
  own bar glyph is a tiny bare `>_`).
- **L4 Panel in/out icons — FIXED.** Each panel carries its own
  small collapse icon (‹ left, › right, ˅ terminal); the header
  icons summon them back.
- **L5 Drag handles — FIXED.** SMALL dotted grips on every divider
  (8dp vertical pills, 40×8dp on the terminal's top edge); dragging
  resizes live, clamped by NovaLayoutState.
- **L6 Preview panel internals — FIXED.** Preview/Source switch at
  the TOP; Preview renders the artifact (html in a sandboxed
  WebView replicating NovaAppFlow's containment; code
  syntax-coloured; images downsampled; project directories →
  file list → per-file code); Source is the full source,
  syntax-coloured in the editor, EDITABLE — saves are guarded
  (a truncated >512KB load is read-only; writes are atomic with
  an mtime/size re-check; dirty edits are stashed per file and a
  chat-directed update never silently destroys them — a conflict
  row offers "Use Nova's version"); the download/save icon saves
  whichever view is showing (artifact via the tree's MediaStore
  route; source via the guarded write).
- **L7 Terminal panel — FIXED with one PARTIAL.** A full terminal
  surface docked at the bottom: PC leg sends the command through
  NovaChat.dispatchPcTask and appends the real returned output
  (cursor-based consumption; Clear never breaks a pending run);
  PC-dark leg is her sandbox via the bridge's sanctioned argv
  route, labelled honestly ("Nova's sandbox — one program at a
  time, no pipes"; prompts "PC ›" / "sandbox ›"). **PARTIAL:**
  output attribution on the PC leg is "the next PC result after
  this dispatch" (the result landing carries no job-id; panel
  runs are serialised to mitigate — an unrelated PC job settling
  in the same window could be misattributed), and neither leg is
  an interactive TTY (no session cwd, exit codes, or streaming
  stdin — the PC leg runs through PC Nova by design of the
  current link machinery).
- **L8 Auto-open on produce — FIXED.** offer() docks the preview
  panel out, Preview first, when she produces something: wired to
  file records landing on her messages (downloads/produce paths),
  to AppFlow app previews at their open seam, to the files-changed
  pill (origin-aware: PC files are offered as PC artifacts, never
  as fake local paths), and to the existing message chips. His
  in/out icons and handles govern it afterward.

## Authorized additions — verdicts

- **(a) workTurn persistence — FIXED.** finishTurn() builds
  {steps, thinking, ms, ts} when a turn produced ≥1 step or any
  thinking; the sink is a closure over the exact reply-message
  object (no chat scan, no time window — the panel's M1 cure);
  wire-owned step ids are excluded so a turn's steps are recorded
  exactly once. Pre-v14 transcripts keep their work history via
  read-time legacy conversion (no migration, stored messages
  never mutated).
- **(b) DP-16 "…" naming — FIXED** (see DP-16).

**UNPLACED: none.** Every current capability has a home; the two
surfaces with no v14 counterpart (files-changed pill, gate
ask-cards) were kept and repainted rather than dropped.

## Struck-rulings record (a record, not a request)

Struck by the owner's 2026-11-16 22:26 EST order, as implemented:
the flat/no-3D face law of record (17:29), bubbles, the
reference-screenshot dock rules (20:29–20:32), the doors-only her
page (20:47), the Monitor connection-only fading bubble (20:44),
the dots ban in chat (20:40), the "is ready" strike (20:47 —
returns with v14's page), and the UI build's conformance pass
as governing reference. Struck by the 22:30 layout ruling: v14's
own four-tab bar (navigation moved to the left panel). Each is
implemented as struck; the fence record carries the full list.

## Review panel (delta, pre-freeze — original ten Goldfish roster)

Three seats ran cold on the build packet. All three returned
NO-SHIP; every blocker was cured at the root and re-gated before
the freeze (this is why the freeze waited):

- **G5 implementation_readiness — NO-SHIP → cured.** One blocker:
  the new pure cores (NovaLayoutState, panel classification,
  workTurn shape) were host-runnable but unpinned. Cured with 62
  new behavioural pins (LayoutFixture 22, StepsFixture 40). Its
  fence audit sampled 8 of the 58 corrections and found no quiet
  strictness relaxation; its landing condition (hand transplant
  of NovaChat.kt, never a copy) was adopted verbatim.
- **G4 design_critic — NO-SHIP → cured.** Four blockers: fit()
  could squeeze the chat to 0dp (redesigned with reserved chat
  minimums, fixture-pinned); preview Save could write a
  512KB-truncated text back over a real file (now read-only +
  atomic write + on-disk-change re-check); pre-v14 transcripts'
  work records were silently orphaned (read-time legacy
  conversion); L8 was wired only to taps (produce paths wired).
  Eight majors cured the same way (sink identity binding,
  auto-open gating, terminal cursor consumption, persistence
  symmetry, PC-origin files, dirty-edit protection, thinking-only
  turns) — except M4's ceiling, which stands as the L7 PARTIAL
  above: within the current link machinery there is no TTY to
  give him, and the report says so rather than dressing the
  command/response leg as one.
- **G2 codebase_details — NO-SHIP → cured.** The packet's claim
  that literal colours were "verified identical to the tokens"
  was false at 3 sites (an opaque panel-card literal; an invented
  #090D20 panel ground; off-spec muted/hairline in the new
  panels). Cured by repaint, not by rewording: the activity calls
  NovaTheme.panelCard(); both panels now paint v14's sheet values
  / tokens; the work-panel logo takes v14's min(37vw, 190px)
  sizing; the Source editor is syntax-coloured as the approved
  picture shows; model-sheet and lock-geometry values corrected;
  five stale comments fixed. This report makes no unverified
  identity claim: where literals remain, they are the sheet's own
  values, cited in the track files.

## Named residuals (complete list)

1. DP-9 diff pills are counts-only (no diff lines exist in the
   native step record).
2. L7 terminal: attribution heuristic + no TTY on either leg
   (above).
3. herStatus() also consults the machinery's busy/remote-active
   states, which v14's page JS did not — a deviation in the
   owner's favour (the line tells the truth about the link),
   named per G2-N4.
4. Layout state persists per device (NovaStore key
   layout.panels.v1), not per account; accounts share panel
   geometry.
5. The work panel is an activity overlay: it does not survive
   rotation mid-turn (its live hook re-wires on rebuild; the
   panel must be re-opened — the turn's strip remains in the
   thread either way).
6. NovaMonitor's MON-1 pure functions remain in the tree marked
   STRUCK/INERT because UiFlatFixture compiles against them; no
   view reads them.
7. The panels' segmented-control colours stay literals equal to
   v14's dark values (the panels are constant-dark under DP-19;
   the seg tokens are mode-dependent).
8. The self-bundle (her in-app source copy) regenerated at build
   time from the folded tree, as in every build of this line.

## Device gates owed (the owner's A16 eyeball is the deciding gate)

Nothing on this list was host-runnable; all of it is honestly
device-owed: the face in light + dark on the A16 (v14's light-mode
compositing is a cascade outcome only a device certifies); the
docked layout at real width with all panels out + thumb-dragging
the handles; the work panel live during a real turn and its
replay from a persisted transcript after an app restart; the
preview panel on a real produced artifact (page render, source
edit → save → re-render round-trip, download); the terminal's PC
round-trip and the sandbox leg on device; the Monitor's notes
pill against a live PC; her page's inline editors + memory
surface; the login gate against real accounts + biometric; the
LFM3/router device gates vc64 already owed (this build's face
rides that tree unchanged in the machinery).

## Records

- Fence record (62 gate-correction items, panel outcomes, fold +
  freeze record): `~/workspace/nova-v14-face-build/FENCE-RECORD-V14-FACE.md`
- Interface contract: `~/workspace/nova-v14-face-build/work/INTERFACE-V14.md`
- DP mapping study: `~/workspace/nova-v14-face-build/work/DP-MAPPING-STUDY.md`
- Worker/panel/fix track files: `~/workspace/nova-v14-face-build/work/track-V14-*.md`, `panel-V14-G2/G4/G5.md`
- Logs: build lane `logs/build-v14face-2.log`, `logs/fixtures-v14face-5.log`;
  fold lane `logs/build-fold-1.log`, `logs/fixtures-fold-1.log`

## LANDING ADDENDUM — renumbered vc65 / v15.2.8 (finisher pass, 2026-11-17)

Per the landing order, this build is **vc65 / v15.2.8**. The freeze
artifact above carried the vc64 placeholder (versionCode 64 /
versionName 15.2.7); a stamp-only finisher pass in the fold lane
(`~/workspace/nova-v14-face-fold/`) corrected it and re-gated.

- **Stamp change:** `project/AndroidManifest.xml` —
  `android:versionCode` 64 → **65**, `android:versionName`
  15.2.7 → **15.2.8**. That manifest line pair is the only version
  stamp the lane's build reads (build.sh derives VC/VN from it;
  the runtime `appVersion()` reads PackageManager, so it follows
  automatically). No source file was changed. The self-knowledge
  bundle pair under `project/assets/self/` was regenerated by
  build.sh itself, as on every build of this lane.
- **Rebuild:** `bash build.sh` in the fold lane — **BUILD OK
  (vc=65 vn=15.2.8)**; build gates all green: bridge census PASS
  (161 methods of record, 33,559 dex names, missing: []), dex
  census PASS, shipped self-bundle hash == its manifest
  (`61e8069e1f5e417f42df658edb2a2f106313282dbaf645090e86842b32f27acb`),
  carried page byte-identical to frozen v14.0.0. Log:
  fold lane `logs/build-landing.log`.
- **Re-gate (full fixture battery):** `tests/run-fixtures-parity.sh`
  on the rebuilt tree — **1,739 PASS / 0 FAIL, FIXTURES: ALL PASS**,
  exactly matching the freeze numbers. Log: fold lane
  `logs/fixtures-landing.log`.
- **Final artifact** (verified first-hand by the finisher):
  - **Path:** `~/workspace/nova-v14-face-fold/build/Nova-parity-dev.apk`
  - **Size:** 48,744,875 B
  - **MD5:** `f1946b4bd0ce237d1af768f9e5f5bef2`
  - **SHA-256:** `b02f6e289c81ee428eef30d09544ff579e8804f71e3948f25fa0de191570513b`
  - **Signer cert SHA-256:** `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6` (the lineage signer — installs over v15.2.6 and v15.2.7)
  - **Badging (aapt2):** package `com.nova.agent`, versionCode
    `65`, versionName `15.2.8`, minSdk 26, targetSdk 35.
- The pre-stamp freeze artifact is preserved in the fold lane at
  `build/Nova-parity-dev.freeze-pre-stamp.apk` (48,744,875 B, MD5
  `712e99bd7bd82a83c8052710d31e1adf` — the freeze record above).
  Delivery remains the parent's job; nothing was uploaded.
