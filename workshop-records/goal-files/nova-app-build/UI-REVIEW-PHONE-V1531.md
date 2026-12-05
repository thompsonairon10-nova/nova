# UI REVIEW — Nova PHONE, the shipped face (v15.3.1 / vc68)

**Review date:** 2026-11-17. **Subject:** the shipped file
`~/workspace/Nova-v15.3.1.apk` (49,072,034 B, com.nova.agent
vc68 / 15.3.1, minSdk 26 — badging verified with aapt against
the BUILD-REPORT-VC68 vitals). **Judged against:** (a) the
approved touchable prototype `~/workspace/layout-preview/
nova-touch.html`, (b) the owner's standing phone UI laws in
`~/MEMORY.md`, (c) BUILD-REPORT-VC68.md's UI-relevant claims.
**Method:** static evidence from the shipped APK (aapt
manifest dump, dex string census, asset census) + the frozen
vc68 tree's production source and fixture code where they
prove behaviour. Review only — nothing was changed. Where a
behaviour can only be proven on-device, this review names the
exact device check and claims nothing.

**Architecture fact the whole review turns on:** the shipped
launcher face is NATIVE. The APK's manifest (aapt xmltree)
declares `.NovaMainActivity` as MAIN/LAUNCHER, and its class
header states the face "carries no WebView." The 1.5 MB
`assets/index.html` face is the RETIRED WebView face, still
shipped and still reachable — see Finding 6.1, the review's
largest item. Every axis below judges the native face unless
it says otherwise.

## Verdict summary

**PASS WITH FINDINGS.** No Blocker on the live face. The
native face obeys the bare-face, panels, themes, her-page
and honest-states laws on static evidence. Two Major defects
(a live door into the retired face; a Firebase settings
label that overclaims), one Minor panel divergence, one
Minor theme-token divergence, a set of stale in-file texts,
and dead-renderer notes.

| # | Finding | Axis | Severity | Verdict |
|---|---|---|---|---|
| 6.1 | Voice-assistant door opens the retired WebView face; that activity is exported | 6/7 | Major | DEFECT |
| 6.2 | Settings wording: "Sign in with Google is available" — stronger than the shipped file supports | 6/7 | Major | DEFECT |
| 3.1 | Work panel's Expand reaches full width — the one full-page panel path | 3 | Minor | DIVERGENCE-FROM-APPROVED |
| 1.1 | White-mode send circle wears info blue, not the charcoal primary | 1/4 | Minor | DIVERGENCE-FROM-APPROVED |
| 7.3 | Stale in-file texts: nova-contract.txt, CURRENT STATE page, briefing header | 6/7 | Minor (contract: Major-adjacent) | DEFECT |
| 6.3 | Dead tab renderer + stale "pill overlay" class header ship in the activity | 6 | Cosmetic | COSMETIC |
| 5.1 | Her page carries a chats list under the panes; openHer host paints a covered constant | 5 | Cosmetic | COSMETIC |

---

## Axis 1 — Bare face law

**PASS, with one Minor divergence (1.1) and two notes.**

Census of the resting chat face, from `NovaMainActivity
.buildFace()` (frozen vc68 tree, the code the shipped dex was
built from):

- **Two panel summons, nothing else at the sides.** Left:
  a 32dp round chip (mode chip fill, line-menu glyph) —
  on chat it toggles the LEFT dock; on other screens it
  opens the slide-over drawer. Right: a 32dp round chip
  (panel glyph) toggling the RIGHT dock. These are the
  prototype's two `.hbtn` summons (prototype census: exactly
  2 `class="hbtn"`).
- **The call pill is GONE from the face** (vc66 F9 bare-face
  ruling, buildFace comment at the panelBtn site): the
  F-V phone + "…" pill that stood header-right in earlier
  builds is removed; `startCall()`/`showChatMenu()` survive
  as machinery, re-homed as labelled rows in the left panel.
- **Boxless logo.** The floating N (`nova-n-top.png`,
  512×420 RGBA — transparent artwork, no tile) floats over
  the chat; the top bar's own "Nova" title stands down
  (INVISIBLE) on chat. Tap opens her page (Axis 5).
- **Small terminal button.** A 28dp ">_" / terminal-glyph
  button inside the composer row toggles the bottom
  (terminal) dock (`NovaMainActivity.kt:1320–1334`).
- **Composer.** One flat pill: bare "+" glyph · the field
  (hint "Message Nova" — matches the prototype's
  placeholder exactly) · ONE mic (tap = dictation,
  long-press = voice note, state text beside it) · the
  send/stop circle. The field is explicitly multiline,
  capped at 6 lines, scrolling past the cap (vc60 G12).
- **No tab bar on the face.** At the build site
  (~line 1396): "the bottom tab bar is REMOVED from the
  chat shell entirely — no tab row is built or added here."
  `tabBar` is never built, so `renderTabs()` no-ops.
  Navigation lives in the LEFT PANEL's rows — Main chat /
  Ideas / Goals / Library (the owner's tab freeze of
  2026-11-17 06:28 keeps those rows; there is NO Feed row —
  `NovaScreens.kt:33–34, 684`). The prototype likewise has
  no tab bar (0 `tabbar` hits) — face and prototype agree.
- **Resting-state discipline.** The files-changed pill is
  GONE at rest and appears only during live work; the reply
  and attach chips are GONE until armed.

*Note (law-backed furniture, not a defect):* the model bar —
a bare pick label + chevron — rides above the composer on
the resting face. It is not in the bare-face list, but the
per-side pick law keeps the pick visible on the bar, and
prior build reports name it. Recorded so the census is
complete, not as a violation.

**Finding 1.1 — White-mode send circle colour.**
Location: `NovaMainActivity.kt` sendBtn site
(`sendBtn.background = NovaUi.circle(this, NovaTheme
.accent())`) + `NovaTheme.accent()`. In Midnight,
accent = primary #426FD1 ✓ (blue reserved for important
actions). In White, accent() = info blue #315D9C, so the
send circle — the face's primary action — renders blue
where White Professional names CHARCOAL #252B35 as the
primary fill (pressed #111827). Severity Minor,
DIVERGENCE-FROM-APPROVED.

## Axis 2 — Chat-bar invariant

**PASS on host proof; the on-device pixel proof is still
owed and is named below, not claimed.**

Audit of the vc67 claim (42/42, carried into vc68's battery
via the grudge gate's `vc67-chatbar` entry):

- **The count closes.** Recounting `Vc67ChatBarFixture.kt`:
  CB0 ×2 + CB1 ×1 + CB2 11 per theme ×2 + CB3 ×4 + CB4 ×9
  (6 activity panel paths + 3 panel files) + CB5 ×2 +
  CB6 ×2 = **42**. The report's 42/42 is arithmetically
  exact.
- **What it proves is real.** The fixture executes the
  PRODUCTION `NovaComposerLock.stripRect` (pure arithmetic
  in `NovaLayout.kt`: rect = face geometry + strip height
  + clearance; panel state is not a parameter) across
  scripted `NovaLayoutState` sequences in BOTH themes,
  including the exact v15.2.9 state (left dock open at
  partial width), and asserts the sequence is not vacuous —
  `fit()` verifiably narrows the chat (chat = 360dp minus
  open docks) while the rect never moves. It then audits
  the activity source: the strip (files pill + model bar +
  composer) is parented to the FACE column below the dock
  row; `composerLp.setMargins` occurs exactly once (at
  build); no panel path (applyLayoutState, toggleDockPanel,
  drag wiring, insets, her-page open/close, the three panel
  files) names the strip's layout params; every post-build
  strip reference is classified and is a read (visibility /
  measured height / paint). `NovaTheme` carries no layout
  types, so a theme flip cannot move the bar.
- **What it does not prove.** Anything on a device. The
  fixture is host-side: it proves the shipped code cannot
  express the .9 defect (the tall stretched composer),
  because panel state is not an input to the geometry.
  It does not measure the shipped APK's rendered rect on
  the A16 — strip height, system-bar clearance, and IME
  behaviour on the real phone are unmeasured.
- **Device check (named, owed):** on the A16 with v15.3.1,
  screenshot the resting chat; open the left panel at
  partial width (the .9 state) and screenshot again; the
  composer's height and bottom edge must be pixel-identical
  across the pair. Repeat with the terminal dock open, and
  once after a Dark↔White flip.

## Axis 3 — Panels law

**PASS, with one Minor divergence (3.1).**

- **The side panel (drawer)** — the 2026-11-16 17:32 law's
  subject: width `min(84% of screen, 340dp)`
  (`openPanel()`, NovaMainActivity.kt:2397), slides in over
  the current page (translationX −width → 0, 220ms),
  dismisses back to the EXACT page underneath
  (`closeOverlays()` / `closeHer()` routing). Never full
  page. ✓
- **The docks** (left/right/bottom on the chat screen) are
  the prototype's resize model, not overlays:
  `NovaLayoutState.fit()` reserves CHAT_MIN_W = 140dp of
  chat width whenever the screen can hold it, scales open
  side docks down proportionally (never right-first), caps
  the bottom dock so the chat column keeps 160dp, and
  never mutates the stored state. A dock cannot take the
  full width through fit, drag (clamps: left ≤340dp,
  right ≤420dp, bottom ≤430dp), or auto-open. The work
  panel's docked width (`workPanelWidthDp`) guarantees
  the chat keeps ≥40% and ≥140dp. ✓
- **Floating chrome never renders over open panels.** ✓
  `NovaLayoutState.floatingLogoVisible` + `tickChrome()`'s
  mirror: the floating logo shows only on chat with no
  overlay up, no side panel open, the work panel neither
  docked-open nor expanded, and no AppFlow preview hosted.
  The jump-to-latest pill gets the same stand-down (UI S-1
  note in tickChrome: a GONE view takes no taps, and
  renderChat's pill logic carries the same guard). The
  bottom dock does NOT hide the logo — it docks below the
  chat column, never over the logo's band; that is the
  prototype's form.

**Finding 3.1 — Work panel Expand reaches full width.**
Location: `NovaWorkPanel.kt` header + `hostPanel()` /
`setExpanded`. The retired MATCH_PARENT overlay form is
gone as a default — auto-open always docks, close resets
to docked — but the status row's Expand button, a
deliberate owner tap, parents the panel on the face root
at MATCH_PARENT. It is the single path by which any panel
takes the full page, against the standing "never full
page" wording. It is documented in-code as a deliberate
exception, never automatic. Severity Minor,
DIVERGENCE-FROM-APPROVED — flagged for the owner, not
hidden.

## Axis 4 — Themes

**PASS — token-for-token on every owner-named value, both
palettes.** Verified value-by-value from `NovaTheme.kt`
against the palettes of record:

- **Midnight:** bg #090B10 ✓, cards #141923 ✓, inputs
  #0C1018 ✓, primary #426FD1 ✓, secondary fill #222B3A ✓,
  borders #30394A ✓, text #F1F4FA ✓, secondary #929DB1 ✓
  (muted), success #43B98B ✓, warning #E6B65F ✓. Grounds
  are FLAT (spaceTop/Mid/spaceBottom all = bg; aurora
  alpha 0 — the vc66 nebula is retired in code, not just
  in prose).
- **White:** bg #F4F6F8 ✓, cards #FFFFFF ✓, inputs
  #F8FAFC ✓, primary charcoal #252B35 ✓, pressed #111827
  ✓, secondary #EEF1F5 ✓ with text #273142 ✓, borders
  #E1E5EB ✓ / strong #C8CFD8 ✓, text #171B22 ✓,
  secondary #667085 ✓, muted #98A2B3 ✓, success #16845B ✓
  on #E8F7EF ✓, warning #A96709 ✓ on #FFF5DF ✓, danger
  #B42318 ✓ on #FEECEB ✓, info #315D9C ✓ on #EAF2FF ✓.
- **Scales:** Radius 10/16/22/28/pill ✓; Spacing
  4/8/12/16/24/32 ✓ — carried as named objects and used
  by surfaces (e.g. the Appearance card).
- **Three-way Appearance** ✓: Settings → Appearance is a
  radio page — "Dark — Midnight Professional" / "White —
  White Professional" / "System — follows this phone"
  (`NovaSettings.appearancePage`), persisting
  `settings.theme`, applied by recreate; the same control
  lives on her Identity page. `NovaTheme.resolveDark` is
  pure and host-pinned: dark always Midnight; system
  follows the device night flag; legacy "light" and an
  absent pick resolve to White. The manifest declares no
  configChanges for the activity, so a real device flip
  recreates and re-resolves (documented in NovaTheme's
  header).
- **Stay-dark exception** ✓: `termBg()` is the constant
  #090B10 in both modes; the Monitor glass fill/stroke
  are Midnight-tinted constants in both modes. The
  Appearance page's own explainer says the same to the
  user.

*Derived-token notes (all disclosed in the vc67 themes
record; none contradicts a named value):* White
`surfaceAlt` #F1F3F6 is a raised step not in the palette
(the palette's secondary #EEF1F5 is carried correctly by
`secondaryFill()`); Midnight danger #FF7A6B and info
#7FA8E0 are derived (Midnight names neither); Midnight
status backgrounds are alpha-36 composites where White's
are the exact named solids; `tabBarBg` is the mode ground
at ~92% alpha (the record names no tab-bar ground — and
no tab bar is mounted anyway). Fresh-install default with
no pick stored is White.

*Device gates (carried, not re-claimed):* the theme
eyeball on the A16 and a real System flip remain owed
exactly as vc67/vc68 named them.

## Axis 5 — Her page

**PASS, with cosmetic notes (5.1).**

- **Door:** logo tap → `openHer()` — a full-page sheet
  rising from the bottom (translateY 103% → 0, 340ms),
  closing back to the EXACT page underneath (never a
  forced show("chat")); leaving from the Monitor pane
  closes the monitor session (hand-back semantics,
  INV-288).
- **Head:** ✕ top-left, share top-right (her identity
  card as text through the system share sheet), her logo
  at 44dp with NO tile behind it, her name at 19sp/700,
  and the live status line under it — `herStatus()` reads
  real state: "is working" (chat busy / PC steps live /
  monitor jobs running), "is connecting" (link state),
  else "is ready" (`NovaScreens.kt:1077–1081`), refreshed
  in place.
- **The pill: exactly two views** ✓ — Monitor and
  Identity, glass fill + stroke, icons only (20dp) with
  the names as accessibility labels; Monitor is the
  default pane.
- **Monitor pane:** the actual PC screen, full-bleed —
  `openMonitorScreen()` hosts the stream MATCH_PARENT
  with "no card, no frame"; the only chrome is the
  floating pill with Take over / Hand back, Copy, Paste
  (Copy always copies the phone's current clipboard text
  from the PC side's answer; Paste types into the PC;
  driving requires the approved takeover session —
  `NovaMonitor.kt` header + INV-281). The sessions
  LIBRARY stands with it: his named PC sessions, add /
  rename / delete / re-enter to resume.
- **Identity pane:** name with Edit, and the SOUL +
  MEMORY cards carrying the amber "ACCESS WITH CARE"
  tag (`NovaScreens.kt:1583ff`), editable by him; the
  MEMORY card is the same store as the Settings Memory
  tab.

**Finding 5.1 (Cosmetic).** Two notes: (a) a chats list
stands under whichever pane is open (V14 DP-12) —
furniture beyond the law's description of the page,
owner-design lineage, recorded for completeness; (b)
`openHer()`'s host still paints a constant #05070F under
the sheet — `herPage()` repaints box + scroller + content
with `herSheetGround()` in both modes, so the constant
never reaches the screen; stale host paint, invisible.

*Device gate (named):* the Monitor stream and takeover
have never run live end-to-end (the PC S6 host is built;
the pair has not run). Check: pair the A16 with the PC,
open her page → Monitor, watch the stream, Take over
from the pill, Hand back.

## Axis 6 — Completeness + honest states

**Finding 6.1 (Major, DEFECT) — the assistant door opens
the retired face.** `NovaVoiceSessionService.java:33`:
when the voice-interaction session shows, it starts
`.MainActivity` with FLAG_ACTIVITY_CLEAR_TOP.
`MainActivity.java:239` loads
`file:///android_asset/index.html` in a WebView — the
retired HTML face (1,515,993 B in the shipped APK), with
its title bar, call pill, icon tab bar, v9–v13.4.3
changelog, and Feed-era machinery (Axis 7). The shipped
manifest confirms `.MainActivity` is `exported=true`
(aapt xmltree), so the retired face is also launchable
by any installed app, not only by the assistant path.
The launcher face is native and correct; this is a
second, live door onto a superseded surface whose
chrome contradicts every current face law. A user who
invokes Nova as the device assistant meets the old app.

**Finding 6.2 (Major, DEFECT) — Firebase settings
wording overclaims.** In the shipped dex, the Settings ›
Account text reads: "Sign in with Google is available
on the sign-in surface. Nova ships with the Firebase
config for your project (nova-70858) built in, so there
is nothing to paste." Against the shipped file: my parse
of the shipped `assets/google-services.json` shows
exactly ONE `oauth_client` entry, `client_type: 3`, no
type-1 Android client — and BUILD-REPORT-VC68 itself
names end-to-end sign-in an unproven device gate with
the client_type-1 console step outstanding. "Is
available" asserts the proven state the report declines
to claim. The honest state exists in the same surface
for the unconfigured case ("Sign in with Google isn't
set up yet"); the configured case needs the same
honesty ("configured — not yet proven on this phone").
This confirms the Goldfish panel's most-corroborated
finding from the UI side. (Server-side, the SHA-1 was
registered and a type-1 client created after this build
froze; the shipped file and its wording are what is
judged here.)

**Thinking box — PASS.** The header is the bare word
"Thinking" + chevron, no card, no glyph
(`NovaStepBox.kt:287–308`; work panel
`NovaWorkPanel.kt:584`); the body is her real reasoning
text from NovaSteps. The work panel's Thinking dropdown
"is collapsed away when there is no thinking text" —
the box exists only on genuine thinking. No model name
appears in or on the box. (The steps and journal name
provider · model · role as the router law requires —
that is the disclosure channel, not the thinking box.)

**Local-brain disclosure — PASS.** `NovaFallback.kt:911`:
"I'm running on my local brain right now — {model}. My
full brain isn't reachable, so I can still chat,
summarise, draft, and answer questions from my memory
and files — but bigger jobs will wait." Switch-back
announces with the queued count (lines 916–920); a
queued job's line refuses to pretend (925); the
both-brains-down line is equally plain (933). She says
she is on the local brain, by name, every time.

**Briefing — PASS, one stale text (7.3c).**
`NovaBriefing` composes "Here's your day." from agenda,
attention items, open loops and goals, and vc68's dated
forms are in the code (`Overdue — X (due Nov 15)` /
`Due today — X` / `Due Nov 20 — X`; undated items
unchanged). The weather slot is a three-state honest
machine — LIVE / DOWN_NO_SOURCE / DOWN_NO_FIX — whose
DOWN lines refuse to guess ("Weather is DOWN: no weather
source is wired on this phone yet, so I won't guess at
it." / "…I don't have a usable location fix to ground
it…"). The LIVE source IS bound in the shipped code:
`NovaContext.kt:367` sets `NovaBriefingDoor.weatherSource
= NovaWeatherDevice.source(ctx)` (cache-first, never
network on the briefing path). The on-device fetch smoke
remains the owed device gate, as vc67/vc68 named it.

**Finding 6.3 (Cosmetic) — dead renderer + stale header.**
`renderTabs()` and the five-icon tab renderer (including
a "her" cell) ship in NovaMainActivity but the bar is
never built — dead code on the face's host. The activity's
own class header still lists "the live-activity pill
overlay" among the face's parts, although vc58 removed
all pill rendering and the Appearance page itself tells
the user "the pill is off Nova's face entirely." Neither
reaches the screen; both belong in a cleanup pass.

**No other dead or placeholder surface was found on the
live face.** Every resting-face control is wired:
summons → docks/drawer, terminal button → bottom dock,
mic → dictation/voice note with spoken failure notes
("Dictation did not work: …" surfaces in chat — never a
dead button), model label → the one native picker
(disabled mid-turn with a spoken reason), + → attach
menu, send/stop → the chat loop. Panel rows exist only
because real steps exist (NovaWorkPanel truthfulness
rule). The AppFlow preview WebView is a contained,
closable overlay — the only WebView in the face's
hierarchy, and not part of its chrome.

## Axis 7 — The Goldfish vc68 findings, UI extent confirmed

- **Island — UI extent: NONE.** The live face renders
  nothing from the island machinery: the shipped
  `index.html` contains zero "island" strings, and in
  the native tree `NovaPillCenter`'s own header records
  the vc58 D11 COMPLETE REMOVAL (owner order 2026-11-16
  08:46): NovaPillView deleted, announcement polls
  deleted, "NOTHING renders this store." What remains
  is a passive activity ledger (call readout source +
  activity record), its `IslandStore`/`PillIsland`
  classes compiled in dex, plus the 25,881 B
  `assets/builder-kit/island/IslandPill.kt` source in
  her self-corpus. The Goldfish either/or resolves:
  not a live surface, not a UI breach — a retained data
  model whose retention the vc68 report never names.
  On the UI axis: COSMETIC. The honesty-of-record point
  (the report's silence) stands for the fisheye.
- **Feed — UI extent: NONE.** No Feed row exists in the
  panel's tab rows (the four TAB_IDS only), and no Feed
  tab exists in the retired face's tab bar either (its
  `data-tab` set is chat/ideas/goals/library). The
  residue is confined to the retired face's internals —
  a dead `feed:` icon/label registry entry
  (index.html:4882), FEED-01 comments, a `feedKey`
  schema comment, and brain-facing prompt text at
  index.html:2009 still listing Feed among "the user's
  tabs (Feed, Ideas, Goals, Library)" — plus the same
  claim family in the brain corpus. A user meets it
  only through the legacy-face door (Finding 6.1) or
  through her answers.
- **Firebase label** — confirmed as Finding 6.2.
- **Stale in-file texts (Finding 7.3):**
  (a) `assets/nova-contract.txt` — the brain-facing
  contract still asserts "You have exactly ONE tool,
  sendToPC… you have no shell or terminal here," inside
  an app that ships a terminal panel and an emergency
  builder. She would deny her own surfaces if asked.
  Severity Minor on the UI axis, Major-adjacent in
  effect (it steers her spoken claims) — Goldfish
  style persona rated it Major.
  (b) `assets/nova-systems.md` — the CURRENT STATE page
  is dated 2026-11-15 and describes the phone base as
  "v13.4.5, vc43"; no vc68 state. Her self-knowledge is
  two generations stale in the shipped file.
  (c) `NovaBriefing.kt`'s header (lines 48–54) claims
  "NO weather fetch exists anywhere in this tree" —
  contradicted by the vc67 NovaWeather landing bound
  at NovaContext.kt:367. Behaviour is correct; the
  text is stale.
  (d) The retired index.html carries its v9–v13.4.3
  changelog and old prompt seeds — meetable only via
  Finding 6.1's door.
  Also confirmed: the panel's one unanimous nit —
  `phone-core.txt` is 17,899 B on disk (this review's
  own `wc -c`), not the report's 17,898. The digest
  byte-identity claim itself holds.

---

## Device checks named by this review (none claimed)

1. **Chat-bar pixel pair** (Axis 2): resting vs
   left-panel-open screenshots on the A16; composer
   height/bottom edge identical; repeat with terminal
   dock open and after a theme flip.
2. **Assistant invocation** (Finding 6.1): invoke Nova
   as the device voice assistant on the A16 and record
   which face opens — this confirms or bounds 6.1
   end-to-end.
3. **Theme eyeball + real System flip** (carried from
   vc67/vc68).
4. **Monitor stream + takeover** from her page (Axis 5).
5. **Briefing first turn of the day** with weather LIVE
   on-device (carried smoke), and a due-dated goal
   showing in the briefing (vc68 gate 4).

## For the vc69 fisheye — look hardest at

1. **The legacy face's doors.** Whether vc69 closes or
   re-points the voice-session door and the exported
   `.MainActivity`, and whether `assets/index.html`
   still ships at all. Census the vc69 manifest +
   voice service in the file — do not take the report's
   word for a removal (that is exactly the claim class
   that failed in vc68).
2. **The tunnel, in the file.** Goldfish F-1 carries
   into vc69's T1: census the vc69 APK for a declared
   VpnService / wireguard presence and read the in-app
   connection-state wording. If the fix lands as
   honest DOWN-naming, the naming must be present in
   the shipped strings; if it lands as a build, the
   component must be in the manifest.
3. **Honesty strings, diffed.** The Firebase/Account
   wording (6.2), the contract text and the CURRENT
   STATE page (7.3): diff vc69's dex/asset strings
   against vc68's and confirm each overclaim is gone
   from the file — wording fixes are precisely the
   claims a build report can overstate.
