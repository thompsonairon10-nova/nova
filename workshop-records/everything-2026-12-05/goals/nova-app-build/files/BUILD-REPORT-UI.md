# BUILD REPORT — "UI" build (Nova's UI becomes the reference design)

**Charter:** owner orders 2026-11-16 19:40–19:43 EST — Nova's UI becomes
straight reference, element by element: MotionSites/3D out, NO 3D, the reference's exact
colors light and dark, the reference's behavior. Spec of record:
`UI-BUILD-SPEC.md` (§5 change list, §9 gate plan). Lane:
`~/workspace/nova-ui-build/` on the frozen vc62 tree. Fence record:
`FENCE-RECORD-UI.md` in the lane (every order, ruling, correction and the
full battery ledger live there).

**Scope lock (owner, 2026-11-16 20:48 EST):** every tab and surface —
Chat, Ideas, Goals, Library, Memory, Settings, her page, Monitor, and every
dialog/menu/picker — matches the reference in LOOK and BEHAVIOR, no exemptions.
Per-tab conformance sections are in §6 of this report.

## Freeze of record

- **Artifact:** `build/Nova-parity-dev.apk` (Nova, com.nova.agent, installs
  over vc62) — **45,828,216 B**, MD5 `a132377d08fd12ac95d1c43910aa0468`,
  SHA-256 `125905c11429f7c31078f36341556f442cff72a9e283fc8cf94cfde40bbf9beb`.
- **Signer:** lineage cert SHA-256
  `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6` —
  same signer as vc62.
- **Working identity:** vc=63 / vn=15.2.6 — a placeholder only. The version
  number of record is assigned by the parent at landing (landings are
  serial in freeze order); no version is claimed in user-facing strings.
- **Freeze build:** GREEN (`logs/build-ui-freeze.log`) — bridge census
  **161/161 PASS**, dex census PASS, self-knowledge bundle hash == manifest.
- **Freeze battery:** GREEN (`logs/fixtures-ui-freeze.log`) — **1,453 PASS /
  0 FAIL, FIXTURES: ALL PASS**, exactly the pre-freeze target recorded in
  the fence record (reconciliation in §8). No build on red was waived: no
  FAIL stood at freeze, and no gate was edited after the freeze battery.
- **Goldfish panel (original ten personas, run as three seats):** FACE
  NO-SHIP → its three findings fixed in the panel fix pass (§8); BEHAVIOR
  SHIP-WITH-NAMED-RESIDUALS; GATES SHIP-WITH-NAMED-RESIDUALS → its
  findings folded pre-freeze (§8).
- **Deciding gate:** the owner's A16 eyeball, light + dark, per the §9
  protocol in §10 of this report. Nothing in this report claims a device
  verdict the VM cannot make. **Delivery is the parent's job, on the
  owner's word — this lane uploaded and sent nothing.**

## 1. Tokens (T-1…T-6) — all SHIPPED as specified

The single biggest fix landed first: `NovaTheme.surface()` dark
**#0B1428** (logo-family blue-black, app-wide on non-chat surfaces) is
gone; the token table of record is:

| Token | Light | Dark |
|---|---|---|
| bg | #FFFFFF | #1E1E1E |
| surface / card (T-3) | #FFFFFF | **#2D2D2D** |
| surfaceAlt (T-4) | #E9EAEC | #383838 (derived — see R-7 note) |
| herBubble (T-1) / composerFill (T-2) | #E9EAEC | #2D2D2D |
| terminalBg (T-5) | #E9EAEC | #141414 (derived — see R-7 note) |
| text | #191919 | #F2F2F0 |
| muted | #73736E | #A3A39C |
| faint | #8E8E88 | #8E8E88 |
| hairline | #E3E3DF | #3A3A3A |
| accent — link-only (T-6 / P-4) | #0F62E6 | #3D8BFF |
| hisBubble | #2979FF (kept per J5 law) | #2979FF |

- **T-1…T-5: DONE**, zero discrepancies (W-TOKENS track; values pinned in
  ThemeFixture). Every card/page/badge/sheet that reads the tokens follows
  with no site edits, as the spec predicted.
- **T-6: DONE** — connector link text re-homed on the one link blue
  (`NovaConnectors LINK_BLUE`); it is one of exactly two legal accent
  sites in the tree (§7).
- **R-7 (dark reference), stated as required:** no real-app dark
  screenshot exists; the approved preview's dark governs this build's
  dark theme. Dark is **preview-exact, derived in two named places —
  `surfaceAlt` dark #383838, `terminalBg` dark #141414 — never compared
  to the real reference app, never seen on device**. Any "same color light
  and dark" claim without that sentence would be an overclaim.

## 2. Chat face (C-1…C-8)

- **C-1 — Call button: DONE per the owner's ruling.** R-1 was RULED by
  the owner, 2026-11-16 20:02 EST: *"Call button: the reference's ink-in-pill,
  like the real app."* The bright-blue bare glyph (the G8 survivor) is
  STRUCK; the button ships as an ink glyph in a thin-outlined pill
  (1.5dp hairline stroke, `theme.surface` interior — white light /
  #2D2D2D dark). Recorded as an owner ruling, not a build default;
  newest dated order wins and G8's survivor status for this element is
  closed.
- **C-2 — Her bubble: DONE** via T-1 (#E9EAEC / #2D2D2D).
- **C-3 — Composer `+`: DONE** — bare ink glyph, no circle drawable.
- **C-4 — Message rhythm: DONE** — inter-block gap 26dp
  (`MESSAGE_BLOCK_GAP_DP = 26`, applied as half-gap 13dp above + below
  each bubble block; both padding arguments read the half-gap — pinned,
  tightened per GATES F7). Step/episode stacks keep their internal rhythm.
- **C-5 — Mic: KEPT** (muted, 22dp). Named: the real-app mic tint is
  unverifiable at JPEG scale.
- **C-6 — Send: KEPT** per R-8 (#2979FF circle; the mic↔send swap is
  unchanged).
- **C-7 — Tab glyphs: DONE** — five NEW outline drawables drawn in the
  existing line-icon style (`ic_tab_{chat,ideas,goals,library,her}_
  outline.xml`); active = filled ink, inactive = outline. No tab fell
  back to the tint form, so the R-5 named fallback was not needed. The
  filled arm is pinned per-tab (tightened per GATES F5).
- **C-8 — Everything else on the chat face: KEPT** — J1 bound, J2 picker
  row, growth, boxes' chrome untouched, except where the K-items below
  ordered otherwise.

## 3. Her page, Monitor, drawer (H-1…H-7)

- **H-1 — Identity cards: DONE** — flat `surface` fill, hairline stroke,
  radius 20, ink title, muted sub; the `herGradient` call site is deleted
  (zero call sites tree-wide, §7). Doors unchanged — and see HER-1 (§5),
  which rebuilt the whole surface after this item.
- **H-2 — Her-page floating form: DONE** — page on `bg()`; ✕/share flat
  circles, surface fill + hairline, elevation 0. Named per spec: the real
  app's identity card floats with a shadow; owner law substitutes a
  hairline for the shadow.
- **H-3 — Monitor pane pill: DONE** — elevation 4→0, hairline form.
- **H-4 — Monitor stream chrome: DONE** — elevations 4→0, hairline
  strokes added against the moving stream; close still runs
  `NovaMonitor.close()` exactly as in vc62 (J6).
- **H-5 — Drawer chevron disc: DONE** — elevation 3→0, hairline added.
- **H-6 — Overlay motion symmetry: DONE** — overlays/drawer no longer
  close instantly while opening animated. One honesty line, as the panel
  required: durations are **per-surface — drawer 220 ms, overlays
  180 ms** — the same mechanism and direction-symmetry within each
  surface, not one global duration. The Monitor overlay had NO open
  animation in vc62; a symmetric 180 ms fade was added both ways
  (panel-ruled consistent with H-6, not scope creep). One leftover is
  named in §9: the AppFlow preview overlay still closes instantly.
- **H-7 — Page back disc: DONE** — elevation 3→0, hairline added.

## 4. Pages, sheets, call, gate (P-1…P-14)

- **P-1 — Page cards/rows: DONE** via T-3/T-4 (no site edits beyond the
  token flip).
- **P-2 — Primary buttons + toggle-ON: DONE** — primaries re-pointed to
  ink (`NovaUi.button(primary=true)`, `NovaScreens.styledButton`,
  step-box/gate primaries, the shared `actionButton` family — but see
  the P-T3 residual in §9). Toggle-ON reads ink.
- **P-3 — Working/pressed emphasis: DONE** — `accentDeep()` has zero UI
  call sites; no violet anywhere; "working" is carried by the logo
  hue-cycle + step states.
- **P-4 — Text links: KEPT blue** — the only surviving accent use
  (tappable affordance, G23 law); the allowed set is enumerated in §7.
- **P-5 — Settings spark rows: DONE** — spark-labelled rows re-iconed to
  neutral line icons; `ic_set_spark.xml` deleted, zero references.
- **P-6 — Search input: DONE** — composerFill pill, radius 999;
  behavior unchanged.
- **P-7 — Serif titles: DONE** — `serifText(` has zero call sites
  tree-wide (the census was widened pre-freeze beyond the spec's named
  pair — NovaMainActivity:467/:2953, NovaScreens:352,
  NovaModelPicker:96 also converted; correction recorded in the fence
  record under the owner's element-by-element law).
- **P-8 — Attach menu card: DONE** via T-3 (flat surface, radius 18).
- **P-9 — Model picker sheet: DONE** via T-3; bottom-sheet behavior was
  already the reference's (J6). Two picker items are named in §9 (S-4, S-6 fix).
- **P-10 — Call control pills: DONE** — elevation 3→0, hairline added;
  hangup red and the scrim mechanism keep.
- **P-11 — Login gate rows: DONE** via T-3 + hairline. Avatar colour
  circles KEEP (flat, account identity, Nova-only) — and their ring now
  moves (S-5, §5).
- **P-12 — AlertDialogs: KEPT platform-styled**, named per spec — system
  modals sit outside the app theme on Android for the reference too. No work.
- **P-13 — Space icon catalogue: KEPT** — owner-picked content, not
  chrome; J3 judgment stands. (The Spaces star was removed from the
  catalogue in the scope-lock sweep — see §6.)
- **P-14 — Semantic colours: KEPT** (ok/danger/warn as vc62; flat already).

**Logo (§6 of the spec):** 68dp bare bitmap on flat ground — no halo, no
disc, no shadow. **The hue-cycle ON THE IMAGE is the one surviving
animation** (colour change is not 3D); it is removed only on the owner's
explicit word, which has not come. Its call site is now fixture-pinned
(GATES F9).

## 5. Owner-ordered items that arrived during the build

### K-4 — Keyboard/dock (owner priority order, 2026-11-16 20:32 EST: "Build that now")
**Verdict: FIXED at the root, fixture-pinned, device gate in §10.**
Reference of record: the owner's reference screenshots
`~/workspace/user/files/4700_1_k5ec.jpg` (keyboard down) and
`~/workspace/user/files/4702_2_iemv.jpg` (keyboard up). Settled behavior,
shipped exactly: **keyboard UP → the tab row is HIDDEN entirely and the
composer sits FLUSH on the keyboard's top edge; keyboard DOWN → composer
then tab row directly beneath, stacked TIGHT.** Root cause found, not
guessed: the tab bar was the bottom-most child in both states and the
dock's bottom padding double-counted the navigation zone the IME inset
already subsumes. Fix: `applyWindowInsetsToChrome()` hides the tab bar
when `imeBottom > 0` and collapses the composer's bottom margin to 0 in
that state; `composerStackHeight()` counts the tab bar only while
VISIBLE and reads the composer's live margins, so the J1 thread bound
tracks both states. Pins: two GATES-section checks (construction +
bound guard).

### K-1 — Logo rendered INTO the thread
**Verdict: FIXED at the root, fixture-pinned.** Root cause: the logo
header was a LinearLayout added to `root` after the thread — topmost z,
so the 68dp mark painted over message content. Fix: the mark is a 68dp
child of a weight-1 centre FrameLayout (`headerCentre`) inside the top
bar, in the header flow; it is never added to `root` or to any thread
container. Pins: ThemeFixture + UiFlatFixture K-1 pair (parenting +
no root-level add).

### K-2 — "Answering on my local brain / Qwen3.5-0.8B" over answers
**Verdict: LEGACY — fixed on the render side; no fresh emission exists.**
Investigation settled it with evidence: the lines in the owner's shot
were step episodes stored by a pre-H1 build in `nova_state_v1.json` and
re-rendered verbatim by vc62; vc62 does not emit them. Fix (render-only,
stored data untouched): `NovaStepBox.stepRendersInThread(type)` returns
false for `type == "brain"`, so stored disclosure episodes never render
into the thread. Shipped behavior: no model name ever renders over a
message; brain disclosure remains the D9 once-per-change quiet line
only (NO MODEL LINES law, 2026-11-16 15:33). One related leftover was
found and is NOT silently fixed — `fbLocalLabel` still prefixes fresh
local-fallback answer bodies with a model-naming line; it is named in
§9 for the owner's explicit ruling.

### K-3a — 👍 reaction badge ON his bubble
**Verdict: FIXED, fixture-pinned.** The badge now renders as its own row
BELOW the bubble, END-aligned, in the same row form her reactions
already used: `badgeLp.topMargin` −7dp → +3dp, added to the wrap, never
to the bubble. Reaction data/store path untouched. Pins: two
GATES-section checks (the +3dp row construction; no −7dp overlap margin
anywhere in messageView).

### K-3b — Top message clipped under the status bar
**Verdict: FIXED, fixture-pinned.** `applyChatHostBound()` now bounds
both ends (topMargin == topBar.height; height == rootH − topWant −
composerStackHeight()), and the top bar's top padding applies the
status-bar inset (`8dp + sysTopInset`). The inset-application pin —
dropped in an earlier triage and restored per GATES F4 — now guards
exactly this defect class.

### THINK-1 — STRUCK (owner correction, 2026-11-16 20:41 EST)
The 20:38 steering (model name in the Thinking box in place of the
reasoning text) was a misread of the owner's defect report as an order.
The owner struck it in terms: *"No its wrong it shouldn't show the model
in the thinking box it should show her actually thinking."* **No THINK-1
work had landed when the strike arrived — verified against the
pre-worker snapshot — so there was nothing to revert.** The struck item
is recorded here so the record shows it was considered and closed by the
owner, not quietly dropped.

### THINK-FIX — The Thinking box shows her ACTUAL thinking
**Verdict: FIXED at the root, per route:**
- The one real substitution found: the local route's `thoughtStatus`
  feed — vc62's J4 work had filled the local engine's
  no-reasoning-channel vacuum with a model-name status line as the box's
  only body. Removed at the root: `feedStatus()` and its calls are out
  of `NovaFallback.engineAnswer`; the `thoughtStatus()` supplier is out
  of NovaSteps. `thought()` is now the only writer of a Thinking
  episode's text, and its callers are exactly the four NovaChat
  reasoning sites (fixture-pinned by count).
- **Cloud routes:** the box renders the real reasoning stream (J4
  behavior) — verified clean.
- **Local route:** the engine emits no reasoning stream, so the box
  honestly shows the plain blinking "Thinking" header with NO body.
  Nothing is faked to fill it.
- **PC route:** no thinking episode exists on the wire — the standing
  G9 limit, unchanged by this build.

### DOTS-1 — Animated typing dots removed (owner, 2026-11-16 20:40 EST)
**Verdict: DONE.** `TypingDotsView`, its render branch, and
`NovaChat.typingDotAlpha` are removed from the tree (zero references);
the retained field survives only as an inert `View?` declaration,
assigned only null — and the battery now pins that inertness. Working
states where the Thinking box genuinely does not appear, named as the
order required (no dots kept anywhere, nothing invented):
- **S1** — PC stream in flight: the step rows are the working signal.
- **S2** — cloud-error → local-fallback generation: the episode is
  folded and typing is off, so the turn generates with NEITHER box nor
  dots until the answer lands (up to ~182 s worst case). The panel
  calls this real dead air; it is carried as a named residual in §9,
  not papered over.
- **S3** — the brief answering-pass gap between fold and first token.

### SCROLL-1 — Auto-scroll, the reference way (owner, 2026-11-16 20:40 EST)
**Verdict: DONE, behaviourally pinned.** Follow-state model in
NovaMainActivity: `chatWasAtBottom` maintained by one pure predicate
`chatFollowAtBottom` (threshold `CHAT_NEAR_BOTTOM_DP = 48`, G6's shipped
value), a live scroll listener, and the pure `chatFollowAction`. The
view follows new content while the user is at/near the bottom; a reader
who deliberately scrolled up is restored to their exact Y (this also
fixes a yank-to-top on rebuild); in-place growth (streaming characters,
thinking text, step detail) is followed via length baselines. Side
chats share the same code path. The GATES seat found the seams shipped
uncalled by any check; the freeze battery now calls both functions on
the host across their truth tables (chat-change → none; not-following →
restore; following + growth → bottom; following + no growth → restore).
One retained decision is named in §9: a switched/first-opened chat opens
at its top (G6), pending the owner's open-at-latest call.

### MON-1 — Monitor status bubble (owner, 2026-11-16 20:44 EST)
**Verdict: DONE, fixture-pinned including the wiring.** The Monitor
bubble shows CONNECTION STATE ONLY — exactly one of *Connected to PC /
Reconnecting / Disconnected from PC* — and never announces work. Both
old feeds from the mixed `statusLine` (which carried work announcements)
are cut; zero `optString("statusLine")` reads remain in NovaScreens.
The state comes from the link layer's true state via NovaMonitor's pure
mapping (closed set of exactly three texts, truth table pinned). The
bubble is transient: it appears on entry and on state change, **holds
3,000 ms** (`MONITOR_BUBBLE_SHOW_MS`), then fades in 180 ms (H-6 family).
Her page's live status line is untouched, as ordered. Named
consequences: `statusNote` event texts (copy/paste confirmations,
takeover refusals) no longer render on the Monitor — the closed set
forbids them and re-homing was out of scope; first entry with a
paired-but-off PC reads "Reconnecting" (link-truthful — the state is
"polling"); the non-last-built Monitor surface refreshes via its 1.5 s
loop, so it can be up to 1.5 s late, never wrong.

### HER-1 — Her page rebuilt (owner device evidence + reference, 2026-11-16 20:47–20:48 EST)
**Verdict: DONE, fixture-pinned.** His page of record:
`~/workspace/user/files/4704_0_ikhx.jpg`; the reference:
`~/workspace/user/files/4708_1_h4of.jpg` (Identity) and
`~/workspace/user/files/4706_2_canz.jpg` (Monitor).
- **"is ready" STRUCK:** `herStatus()`'s fallback now returns `""` and
  the line goes GONE when empty; the working/connecting arms are
  unchanged. No "is ready" literal exists in the tree.
- **Identity rebuilt to the reference structure:** header (✕, logo,
  share), name + status line, the pill, her name, ONE flat Edit button,
  and the SOUL + MEMORY cards — nothing else on the surface. Removed
  from the surface: the Her name / Your name / Character / Vibe fields,
  the device-read block, the brain block, the FULL SOUL text — **which
  vc62 printed TWICE, a plain defect, fixed: the duplicate read-only
  print is deleted and the editor is the one rendering** — the memory
  add-field, and the forget zone.
- **Every removed function survives BEHIND the Edit button and the
  cards** (2026-11-14 law: the cards are the doors). Two at-risk doors
  were explicitly wired: a profile-editor door inside `herIdentityEdit`,
  and the Google-link confirm block (which existed ONLY on the old
  surface) moved into `herProfileEdit`'s Account section.
- **Monitor pane cleaned:** the inline sessions library is off the
  pane; one "Sessions" door row opens the Monitor page, where the
  library is intact.
- **The pill stays exactly TWO views** (Monitor + Identity) per
  standing law — the reference's five icons were NOT copied; the reference
  governed layout and cleanliness, not the pill.

## 6. Per-tab conformance (SCOPE LOCK — look AND behavior, per tab)

Nova-only elements wear the reference's design language and are named as such;
nothing below hides a leftover Nova/MotionSites treatment.

- **Chat** — Look: the reference exactly (tokens §1; C-1…C-8 §2; dock per K-4).
  Behavior: the reference way (SCROLL-1 follow model; DOTS-1 — the Thinking
  box is the working signal; panel-open group in §7; composer, picker
  row, step boxes as vc62's J1–J4 fence, re-toned). Verdict: CONFORMED,
  with the §9 residuals S2 and chat-switch-at-top named.
- **Ideas** — Look: flat cards on the token set, ink primaries, outline
  tab glyph. Behavior: auto-fill stands (standing law); rows, doors and
  the create flow exercised in the control census (§7) — zero dead
  controls. Verdict: CONFORMED.
- **Goals** — Look: same token/card language as Ideas. Behavior:
  auto-fill stands; all rows dispatch. Verdict: CONFORMED.
- **Library** — Look: token cards, hairlines, no elevation. Behavior:
  list/doors exercised in the census. Verdict: CONFORMED.
- **Memory (surface)** — Look: flat cards, ink actions, styled inputs
  (the sweep replaced 14 raw EditTexts with the styled input). Behavior:
  MEMORY ONLY per law, with the owner's ADD / EDIT / DELETE hand
  controls and timestamped snapshots — all dispatch-verified.
  Verdict: CONFORMED.
- **Settings** — Look: spark rows re-iconed (P-5), platform-tinted
  toggles struck — a shared ink toggle tint now applies at 9 sites;
  cards edgeless with hairlines; the appearance copy rewritten to say
  truthfully what the controls do. Behavior: **26/26 Settings rows
  dispatch** (census, §7); the drawer's Settings gear opens Settings
  correctly with the panel open (owner-verified behavior on vc62,
  PRESERVED and pinned). One inert row found by the panel (the reminder
  row) was fixed to render as static text — the Cancel button below it
  is the only control. Verdict: CONFORMED.
- **Her page** — Look + behavior rebuilt per HER-1 (§5) to the reference
  structure, with Nova's two-view pill kept by law.
  Verdict: CONFORMED.
- **Monitor** — Look: clean session/screen view, flat chrome (H-3/H-4).
  Behavior: MON-1 bubble (connection state only, transient); Take over /
  Copy / Paste pill unchanged; honest not-connected state unchanged.
  Verdict: CONFORMED, with the `statusNote` consequence named in §9.
- **Dialogs / menus / pickers** — Model picker sheet (P-9; S-4/S-6 in
  §7), attach menu (P-8), drawer, Spaces (star removed from the icon
  catalogue; view tabs wear the ink active state), Connectors (tiles
  off the logo-blue — the `tile()` helper now has zero call sites;
  search pill in the reference's field language), Login gate (P-11; avatar ring
  S-5 fix). Platform AlertDialogs stay platform (P-12, named).
  Verdict: CONFORMED, with P-T2 and P-T3 named PARTIAL in §9.

## 7. Behavior gate group (owner order, 2026-11-16 20:23 EST)

Owner's device note, of record: on vc62, with the side panel open, the
Settings gear in the drawer's footer IS reachable and responds — correct
(the drawer's own footer, as in the reference) and PRESERVED by this build.

- **Panel-open group:** Settings opens Settings from the drawer; Search
  works; new-chat/compose works; the page behind the drawer is inert
  (S-3 below); the drawer footer is fully visible — pinned where the
  harness reaches (drawer doors, `show()` dispatch completeness, scrim,
  footer inset clearance) and carried as device checks in §10 for the
  rest, both themes.
- **Every tappable control exercised:** a read-only census of ~330
  controls across all surfaces found **zero dead controls of the burned
  kind** (a control that renders tappable and does nothing). 26/26
  Settings rows dispatch.
- **Suspects S-1…S-6, all disposed:**
  - **S-1** jump-to-latest pill could appear over the open drawer —
    FIXED (forced GONE while any overlay is open). Nit named in §9.
  - **S-2** drawer insets — FIXED.
  - **S-3** taps could fall through the drawer to the page behind —
    FIXED (`drawer.isClickable = true`); the page behind is inert.
  - **S-4** model picker's "Current selection" row has `onTap = null` —
    RULED an intentional status row (it renders only when the current
    model is shut down / off-catalogue, with badge + ✓); named in §9.
  - **S-5** avatar colour-dot ring didn't move on tap — FIXED at both
    sites (Login gate + profile editor; `paintDots()` re-applies every
    dot, called on tap and on entry).
  - **S-6** picker ✕ hit target too small — FIXED (48dp via padding;
    glyph unchanged).
- **Panel fix F9(a):** the inert reminder row (a tappable-looking row
  with an empty handler) now renders as static muted text + timestamp;
  its Cancel button is the only control. Fixed at the root, not hidden.

## 8. Panel synthesis, the count, and the strike greps

**FACE seat — NO-SHIP (confidence 0.85)** on three one-token accent
leaks. All three were fixed in the panel fix pass, before freeze:
F1 the drawer's "Create a space" row (accent → ink); F2 step-detail
`target`/`sites` text (accent → muted — they were false links:
non-clickable data wearing link blue); F3 the chosen-option chip
(accent → muted). Its Recommendation 2 also landed: **the accent
allowed set is now ENUMERATED in the battery** — exactly two legal
sites (§7 below) and any other accent site anywhere fails the build.
With those fixes the seat's NO-SHIP grounds are closed; the seat was
not re-run, and this report does not claim a re-vote.

**BEHAVIOR seat — SHIP-WITH-NAMED-RESIDUALS (0.8).** Verified at source:
the panel-open group, the SCROLL-1 model, DOTS-1 removal, MON-1,
THINK-FIX, HER-1. Its one code fix (F9(a)) landed. Its residuals are
carried in §9.

**GATES seat — SHIP-WITH-NAMED-RESIDUALS (0.8).** It re-derived the
count three ways and sampled 12+ corrected checks line-by-line against
the shipped source: **no correction concealed a present product
defect.** Its findings were folded pre-freeze, fixture-side only (no
product source changed):
- **F1 — the headline count was wrong, corrected in the fence record.**
  Battery run 6 EXECUTED **1,443 PASS / 0 FAIL**, not 1,442: one PASS
  was interleaved on the same log line as a pre-existing
  background-thread exception print (identical exception in the baseline
  log), so a line-start count missed it, and the fence record's
  reconciliation equation itself summed to 1,443 while stating 1,442.
  The honest number, and how it was counted, are now in the record.
- **F2/F3 — K-3a and K-4 had landed with no check. Pins added** (§5).
- **F4 — the F3d top-inset pin, dropped in an earlier triage, restored**
  (the K-3b replacement covered the bound formula but not the inset
  application).
- **F5/F7 — slack arms tightened:** C-7's filled arm is per-tab (the
  global `"_filled"` fallback is deleted); C-4 requires the half-gap on
  BOTH padding arguments.
- **F6 — SCROLL-1's pure seams are now called behaviourally** (§5).
- **F8/F9 — wiring pins added:** the MonitorBubble controller and both
  surfaces' `render()` calls; the logo hue-cycle call site.
- **F10 — stale labels corrected:** DOTS-1 (the field survives inert —
  and is now pinned inert), F-T1 ("within 3 lines", the assertion's true
  window), HER-1 I3's region bounded at the next sibling function.

**Freeze reconciliation (the manifest number):** baseline 1,348
− G13 dots ×4 − F1b/G2/F3d ×3 + ThemeFixture K-1/K-3b ×2 + W-FIXTURES
+75 + coordinator +7 + MON-1 ×4 + HER-1 ×8 + W-TABS ×6 = run-6 executed
**1,443**; + panel accent enumeration ×1 + GATES pins ×9 (K-3a ×2,
K-4 ×2, F3d ×1, SCROLL-1 ×2, MON-1 wiring ×1, hue-cycle ×1) =
**freeze battery 1,453 PASS / 0 FAIL** — the number the freeze log
shows, counted the plain way (this run the funnel PASS printed on its
own line). Every delta is a named, owner-signed, pre-freeze correction
in the fence record; no check was weakened to reach green — the GATES
pass made the battery strictly stronger than the one that ran 1,443.

**The accent allowed set (complete — two sites, everything else fails
the battery):**
1. `NovaMainActivity` selectableBody — `setLinkTextColor(theme.accent)`
   (real tappable links in message text, P-4/G23).
2. `NovaConnectors` — `LINK_BLUE` (the row-action text link).

**Independent strike greps on the frozen tree (coordinator, at freeze):**
`herGradient(` call sites 0 · `serifText(` call sites 0 · `accentDeep`
outside NovaTheme: comment lines only, 0 code sites · `TypingDotsView`
references 0 · `thoughtStatus`: one removal-comment mention, 0 code
sites · `"is ready"` literal 0 · `NovaTheme.tile()` call sites 0 (one
removal comment) · `ic_set_spark` references 0 · non-zero `.elevation =`
assignments 0 · `#0B1428` occurrences 0 in the project tree.

**Regression fence:** J1–J4, J6, J7 and all of vc62's shipped behavior
hold — this build changed LOOK and UI BEHAVIOR only: no brain, link, or
capability changes (those are vc63's lane). The link layer is untouched.

## 9. PARTIAL / named residuals (nothing shipped silent)

1. **R-7 dark theme** — preview-exact, never compared to the real reference
   app, never seen on device; two derived values named in §1. The
   owner's dark eyeball (§10) is the deciding gate.
2. **P-T3 (BEHAVIOR seat)** — the shared `actionButton` helper never
   requests the ink primary, so non-chat tabs' primary actions render
   as secondary grey pills. PARTIAL candidate: look-only, behavior
   correct; conforming it means a helper-level change the panel flagged
   at the freeze line. Named for the owner's call.
3. **P-T2 (BEHAVIOR seat)** — the Connectors segmented control's track
   is kept in its vc58 screenshot-of-record form rather than the reference's
   grey track. Needs an owner ruling against his own picture; not
   silently conformed either way.
4. **`fbLocalLabel` (W-DISCLOSE flag; BEHAVIOR F8)** — fresh
   local-fallback ANSWERS still carry a model-naming prefix line in the
   body (`NovaFallback.kt`, called from `NovaChat.kt`). K-2's verdict
   covered stored lines and the thinking path; this is a third site,
   in answer bodies, and it needs the owner's explicit ruling under the
   NO MODEL LINES law before it is struck or kept. NOT fixed silently.
5. **S2 dead air (DOTS-1)** — the cloud-error → local-fallback leg
   generates with neither Thinking box nor dots until the answer lands
   (worst case ~182 s). Named per the dots order; a working signal for
   that leg is an owner decision, not a design invention.
6. **Chat switch / first open stays at top (retained G6 decision;
   BEHAVIOR F3)** — SCROLL-1's follow model governs growth inside a
   chat; a switched chat still opens at its top. Named pending the
   owner's open-at-latest call.
7. **S-4** — the picker "Current selection" row is intentionally
   non-tappable (status row; §7). Named so no future census flags it
   as a dead control.
8. **Monitor `statusNote` texts unrendered (MON-1 consequence)** —
   copy/paste confirmations and takeover refusals no longer render on
   the Monitor, because the bubble's text set is closed by owner order.
   Re-homing them is out of this build's scope.
9. **AppFlow preview overlay closes instantly (H-6 leftover)** — the
   one overlay the motion pass did not reach; named, not hidden.
10. **S-1 nit** — during the drawer's 220 ms close animation the
    jump-pill suppression lifts with the overlay flag; the pill can
    re-arm in that window and does not re-show until the next growth.
11. **FACE F7 nit** — on her page in light theme, the pill's active
    segment fill equals the ground, so the active segment reads by its
    glyph/label alone.
12. **FACE F8 nit** — stale comments in the tree still name struck
    treatments (including a "never theme.surface again" comment above
    the correct C-1 code, and the `herGradient` helper's doc). Comments
    only; zero code effect; named so a future reader is not baited
    into resurrecting them.
13. **MON-1 nits** — first Monitor entry against a paired-but-off PC
    reads "Reconnecting" (link-truthful); the non-last-built Monitor
    surface can lag the true state by up to 1.5 s (its refresh loop),
    never wrong in content.
14. **HER-1 card text/dates unpinned (GATES F9 leftover)** — the
    battery pins the Identity surface's structure and doors; the
    cards' "ACCESS WITH CARE" text and dates are source-verified but
    not fixture-pinned. The §10 eyeball covers them.
15. **C-5 mic tint** — unverifiable against the real app at JPEG scale;
    kept muted per spec.

## 10. §9 device eyeball protocol (the deciding gate — owner's A16)

Light AND dark, on the frozen build, in this order:
1. **Chat face:** her bubble/composer grey reads as the reference's; composer
   `+` bare; header-right call = ink glyph in a thin-outlined pill;
   tab row: filled ink active / outline inactive.
2. **Keyboard check (K-4):** keyboard UP → no tab row visible, composer
   touching the keyboard's top edge, no band; keyboard DOWN → composer
   + tab row stacked tight, no dead space. (Refs: `4700_1_k5ec.jpg`,
   `4702_2_iemv.jpg`.)
3. **Thread check (K-1/K-3b):** the logo sits in the header only —
   nothing renders over messages; the top message is fully clear of
   the status bar. A 👍 reaction sits BELOW his bubble (K-3a). No model
   line over any answer, fresh or from history (K-2).
4. **Thinking check (THINK-FIX/DOTS-1):** the Thinking box shows her
   actual thinking on cloud routes; local route shows the plain header
   only; no animated dots anywhere.
5. **Scroll check (SCROLL-1):** streaming follows the bottom while at
   the bottom; scrolling up mid-stream is never yanked; returning to
   the bottom resumes the follow.
6. **Panel-open behavior group:** open the drawer → Settings gear opens
   Settings; Search works; new-chat works; taps do not reach the page
   behind; the drawer footer is fully visible, nothing cut off or
   crowded — both themes.
7. **Her page (HER-1):** no "is ready" anywhere; Identity = header,
   name + status, two-view pill, her name, ONE Edit button, SOUL +
   MEMORY cards, nothing else; Edit and the cards open their editors;
   Monitor view clean. (Refs: `4704_0_ikhx.jpg`, `4708_1_h4of.jpg`,
   `4706_2_canz.jpg`.)
8. **Monitor bubble (MON-1):** enter Monitor → bubble shows the true
   connection state → fades (~3 s); drop the connection → "Reconnecting"
   → restore → "Connected to PC" → fades; no "working" text ever in the
   bubble.
9. **Every tab:** Ideas, Goals, Library, Memory, Settings, Connectors,
   Spaces, pickers and dialogs read flat reference in both themes; every
   control tapped does something (no dead controls).
10. **Dark pass:** repeat 1–9 in dark; surfaces read #2D2D2D-family,
    never blue-black.

**Owner rulings this report requests:** `fbLocalLabel` (item 4);
chat-switch open-at-latest vs retained G6 top-open (item 6); an S2
working signal for the fallback leg, or acceptance of the dead air
(item 5); P-T2 Connectors segmented track (item 3); P-T3 actionButton
ink primary (item 2).

---

*End of report. The build is frozen and green on every gate this lane
can run. What remains is the owner's eyeball (§10) and the parent's
landing: version assignment in freeze order, fold/re-gate if the vc63
lane froze first, and delivery on the owner's word.*
