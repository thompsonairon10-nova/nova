# BUILD REPORT — Nova v15.2.5 (vc62) — MUSE-LOOK-FIX5 (J1–J7)

Owner orders 2026-11-16 17:21–17:55 EST (charter + Amendments 1–6, all
pre-freeze). Lane: `~/workspace/nova-muse-look-fix5/`, base = the frozen
vc61 tree copied untouched. Coordinator-run: parallel tracks, serial
gates, pre-freeze Goldfish delta panel, panel-fix pass, freeze.

## FREEZE RECORD

- **File:** `~/workspace/nova-muse-look-fix5/build/Nova-v15.2.5.apk`
- **Bytes:** 45,795,109
- **MD5:** `f783a93b16b84b2ad74618479c26b85b`
- **SHA-256:** `1185a3f81e52ce68961c934c51496c58b35f423b170c034444fc8619fbb66f25`
- **Badging:** package `com.nova.agent`, versionCode **62**,
  versionName **15.2.5** (aapt2-verified by the panel gates seat).
- **Signer:** lineage cert SHA-256
  `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6`
  (apksigner-verified on the frozen file by the coordinator) —
  installs over vc61.
- **Gates on the frozen tree (coordinator's own serial runs):**
  `bash build.sh` → BUILD OK (bridge census PASS 161/161, dex census
  PASS, self-bundle hash == manifest); `tests/run-fixtures-parity.sh`
  → **1,348 PASS / 0 FAIL** (`logs/build-freeze2.log`,
  `logs/fixtures-freeze2.log`).
- **Panel:** Goldfish delta panel, 3 seats from the original-ten pool
  (face / function / gates), pre-freeze — **unanimous
  SHIP-WITH-NAMED-RESIDUALS**, zero blockers (`work/panel62-face.md`,
  `work/panel62-func.md`, `work/panel62-gates.md`). Seven panel
  findings were fixed at the root in a chartered fix pass
  (W-PANEL-FIX) and re-gated before this freeze; the rest are named
  below as carried residuals.
- **Delivery is the parent's job** — this report freezes and records;
  nothing was uploaded or sent.

## GATE COUNT WALK (re-derived by the panel gates seat, set-level)

1,213 (vc61 baseline, anchored by `logs/fixtures-vc61-3.log`,
byte-identical to the vc61 freeze battery) → **1,275** (+62/−0:
LayoutFixture 39, StarFixture 23) → **1,282** (+7 J7R NotifyIn)
→ **1,328** (+46 J4: StepsFixture 18, ThinkingFixture 28)
→ **1,339** (+15/−4: the −4 are exactly the C1–C4 renames, +11 are
N1–N4) → **1,348** (+9 panel-fix: dedupe 5, local-snapshot 4; C6
rename count-neutral). No check was ever dropped to reach green.

## PER-ITEM VERDICTS

### J1 — Thread bounded above the dock — **FIXED** (fixture-proved)
Root cause: the message list was never independently bounded — its
bottom was expressed only as bottom-padding (156dp) over a full-height
host, and insets handling actively zeroed the padding while the
keyboard was up, so items painted the full screen height behind the
dock. Fix: `chatHost` height is set directly to
`root.height − composerStackHeight()` (`applyChatHostBound()`,
NovaMainActivity.kt:2303), re-applied on every layout pass,
renderChat, and insets change; both padding sites now write only the
8dp settle gap; the top is unchanged (messages still slide under the
floating header per G7). Proof: new LayoutFixture — 39 checks
including a 32-state geometric matrix (2 themes × keyboard up/down ×
IME heights × composer growth × tab-bar presence) asserting no list
item can render below the bound. Composes with H5's IME lift: when
the composer rides up, the bound rides with it.
*Device confirmation outstanding (not a deciding gate — the charter's
proof was the harness): the A16 eyeball that the last message sits
above the bar, keyboard up and down.*

### J2 — Model-picker bubble removed — **FIXED**
The glass pill drawable is deleted (not hidden); the bare "Local ▾"
label now sits at 22dp from the screen edge (bar margin 14 + the
button's own 8dp), matching the approved previews; picker tap target,
menu, and selection behaviour untouched (fixture-pinned).

### J3 — Star beside messages — **FIXED** (bytecode-proved)
**Which path was still emitting it, and why G4/H1 missed it:** G4
(vc60) and H1 (vc61) both worked the TEXT path — message strings and
the "Answering…" line. The surviving star lived on the **DRAWABLE
icon path** neither fix touched: `NovaStepBox.thinkingOpen`
hard-coded a blinking `ic_step_spark` ImageView beside the word
"Thinking"; `NovaStepBox.stepIconRes` mapped the brain/model/flash
step kinds to the same star drawable; and NovaScreens' message-list
fallback icon defaulted to it. Fix: thinking header is bare title +
chevron (the blink moved onto the title text — the working signal is
kept, the glyph is gone); brain → `ic_step_brain`, model →
`ic_step_model`, flashlight door step → `ic_step_wrench`; the
NovaScreens catch-all is now no-icon. Proof: StarFixture 23/23, and
the built `NovaStepBox`/`NovaPanelLogic` classes contain **zero**
`ic_step_spark` constants (verified by the worker and independently
by the panel function seat). Surviving references, judged
non-message-adjacent by both: comments, and the user-facing "Change
icon" catalogue (`SPACE_LINE_ICONS`/`SPACE_ICONS` ⭐) which renders
only inside a Space's icon menu, beside a Space's name, only if the
owner picks it. Disclosed by the panel: `ic_set_spark` (a different,
stroked drawable) labels two Settings rows — outside this charter.

### J4 — Thinking + steps — **PARTIAL** (phone-side fixed; device gates named)
Investigation verdict: thinking was **ABSENT**, steps **MIXED,
primarily ABSENT** — not the owner's stacking lead (recorded as
hypothesis H-HIDDEN; the J1 geometry could hide at most a bottom
sliver). Causes, all fixed at the root (W-J4-FIX, +46 fixture checks,
G9 expectations byte-unchanged):
- Thinking toggle was wired to an empty lambda (`expandedKeys`
  ignored, `expandedThinking` write-only) → episodesView now forwards
  the real toggle; body renders via a pure seam
  (`thinkingRenderState`: BODY / HEADER_ONLY / NONE).
- Thinking text was folded by the 150 ms-coalesced render before it
  could paint → a dedicated ~120 ms leading-edge channel with a
  guaranteed trailing paint on a separate Handler the fold render
  cannot cancel.
- The local brain never called `thought()` at all → honest status
  text ("Local brain · <label> — working on-device · <elapsed>s"),
  worded as status, never fabricated reasoning; it cannot create or
  reopen an episode.
- PC steps were stranded/wiped by three races (the `remoteActive`
  latch race, `beginTurn()` wiping in-flight streams, result-bundled
  steps ignored) → ownership is content-keyed, the drain is
  unconditional-but-selective (a phone turn's own steps are never
  stealable, fixture-pinned), `beginTurn()` snapshots wire steps into
  a protected stash landing exactly once, and bundled result steps
  are ingested. A per-job NovaJournal line now records frames
  received / frozen / bundled so attribution is decidable on device.
Panel-fix additions: streamed-vs-bundled duplicate collapse (settled
state wins, +5 checks); journal frame count read before ingest
(+exact DG-1 attribution); two local snapshot callers
(screenshot/approve) given a non-draining snapshot so they cannot
mis-attach wire steps (+4 checks).
**Device gates (deciding): DG-1** — did the PC emit step frames at
all for his job (the journal line now answers this; if never, the
remaining work is the PC build's emitter, outside this lane);
**DG-2** — which race fired on his reports (both paths fixed
phone-side; journal attributes it); **DG-3** — whether his picked
provider emits a reasoning channel at all (if not, header + status is
the box's honest state); **DG-4** — on-device geometry of the last
step row. **The PC route still carries no thinking signal on the
wire — vc60 G9's named limit stands, unchanged.**

### J5 — reference-exact flat face — **PARTIAL** (host-proved; owner eyeball is the gate)
Built to the spec of record (`~/workspace/your_files/nova-muse-face/`
— index.html values govern; the panel confirmed the implementation
follows the CSS where the fence paraphrase differed). Struck from the
chat face, verified by independent grep (panel face seat): gradient
ground, aurora view, halo (fields, creation, both animators, insets
wiring, renderChat homing), composer glass + elevation, tabGlow
underlay, spectrum bubble, tab labels (label survives only as
contentDescription), and — in the panel-fix pass — the jump pill's
6dp elevation, the last shadow on the surface. Flat values are
spec-exact (NovaTheme.kt): light bg #FFFFFF / ink #191919 / muted
#73736E / her bubble + composer #F0F0EE / line #E3E3DF; dark bg
#1E1E1E / ink #F2F2F0 / muted #A3A39C / bubble + composer #2D2D2D /
line #3A3A3A; his bubble flat solid #2979FF. Her messages GAIN the
flat reference bubble per Amendment 3's renders (supersedes the older
bubbles-only-on-his reading; the bubble wraps only the message body —
steps/episodes above and badge/attachments/actions below stay
outside). Survivors per his standing law: 68dp logo with its working
hue-cycle on the image itself (no halo), bare bright-blue call glyph
rgb(41,121,255), J2's bare picker, J1's bound.
**Named divergences from the renders (9):** (1) call glyph stays
bright-blue though the render draws it dark — his G8/Amendment-2
survivor law governs; (2) her bubble exists per the renders vs the
older his-only reading — newest order wins; (3) logo 68dp vs the
render's ~58px mark — standing size law; (4) thread bottom gap 8dp
(J1) vs ~10px; (5) tab-bar ground = theme bg (bar and ground read as
one flat surface) — the spec's separate light nav tint #F6F6F4 NOT
adopted; (6) spec weight-500 text renders at Android's default 400;
(7) message rhythm ≈18dp vs spec 26px (named approximation);
(8) NovaTheme.surface() keeps its pre-J5 blue-black — it colours
non-face cards AND in-thread reaction badges/option buttons (panel
face R4 correction: the worker's "non-face only" framing was narrow);
(9) the standing Monitor auto-open order remains disabled in code
(observed, not J6 scope).
**Deciding gate: the owner's A16 eyeball** — the shipped face
side-by-side against light.png/dark.png. Until that pass the face is
PARTIAL; no other J5 element is outstanding.

### J6 — Panel/navigation law — **FIXED** (mechanism fixture-pinned, N4)
| Surface | Before | After |
|---|---|---|
| Chats panel | `show("chats")` full-page swap — chatHost emptied, stack push, top bar gone (its comment falsely called it "an overlay") | TRUE drawer (`openPanel`): scrim + 86%-width drawer over the MOUNTED chat; thread/scroll untouched; NO stack entry; dismiss = scrim, chevron, row navigation, or Back |
| Her page (logo tap / panel row) | `show("her")` full-page rise | Overlay (`openHer`) over the current page; ✕/Back dismiss to the EXACT underlying page (panel-fix: ✕ now routes via `closeHer()` in overlay form, legacy page fallback kept) |
| Her page (Her TAB) | in-place tab swap | UNCHANGED in-place swap (ambiguity A1 reading) |
| Monitor | `show("monitorScreen")` page | Full-size overlay (`openMonitorScreen`); stream stays full-bleed inside the overlay (A3); dismiss runs `NovaMonitor.close()` exactly as page-leaving did |
| Back | call → preview → goBack stack | call → preview → **overlay tier (monitor → her → panel, dismiss only)** → goBack stack |
| Panel-internal re-renders | n/a | `show()` for an open overlay's name rebuilds INSIDE the overlay; any real navigation calls `closeOverlays()` first |

Unchanged as already lawful: the five tabs' in-place swap, Settings +
~25 sub-pages (A2: a tab's content, not a sheet in the reference app), model
picker (already a bottom Dialog sheet), attach menu, step-detail
sheet, call overlay, AppFlow preview (A5), AlertDialogs, login gate;
the files pill has no menu (passive status bar). Ambiguities A1–A5
were all resolved to the overlay reading and are named in
`work/track-J5J6.md` §2.3. **A4 stated correctly** (panel face R3
correction): panel search does NOT stay inside the drawer — the
drawer closes and search opens as a stack page, per Phase 1's
reading; Phase 2's summary line misdescribed it, the code is as
chartered. *Feel (slide/dismiss motion) rides the J5 device eyeball;
overlay close is instant while open animates (panel face R5).*

### J7 — Her voice, role, pace, notifications, ideas (standing law) — **PARTIAL** (phone placed + verified; PC UNPLACED)
All five elements are written as STANDING LAW in §VOICE & AGENCY of
the master rulebook `project/assets/nova-systems.md`, mirrored
byte-identically into `assets/phone-core.txt` (section bodies
verified programmatically equal; no generator script exists in the
lane — hand mirror, disclosed), regenerated into the self-knowledge
bundle, and **grep-verified by the coordinator and independently by
the panel gates seat inside the frozen APK** (all 13 signature
patterns: bundle ×2, phone-core ×1, nova-systems ×1):
- (1) VOICE — "Classy and urban — her standing voice" / "natural
  urban rhythm" / "Never a slang caricature" / "Never stiff
  corporate" — all her speech.
- (2) ROLE — "Her role — his employee, his assistant" / "assistant
  duties are her job" / "owns the follow-through".
- (3) PACE — "Two steps ahead" / "she prepares ahead, she does not
  run ahead".
- (4) NOTIFICATIONS — "Notifications — she assists, not just relays"
  / "her assistant read is the relay".
- (5) IDEAS — "Ideas — she loves to come with them" / "ready for his
  one-tap yes or no, never as commitments made for him".
- Standing-law closing: "standing law: always in force, on every
  surface and in every build, not a flavour for one release".
The relay composer was aligned to element (4) in code (W-J7R): the
deterministic closing now offers her action on his word by derivable
affordance (reply → clear → open; the open branch's wording was
narrowed in the panel-fix pass — fence C6 — because openApp cannot
deep-link). No importance/intent is ever invented; exactly-once and
caps untouched (+7 fixture checks). *Device gate: acting on a relay
live (his word → the shade action) is unproven until the A16 pass.*
**J7-PC: UNPLACED in this artifact** — no PC persona asset ships in
the phone APK; the same text rides the next PC build, per Amendment 4.

## CARRIED RESIDUALS (panel-accepted, named, none blocking)

- **Func R1 (behaviour edge):** a streaming reasoning chunk landing
  inside the 120 ms throttle window can fold unpainted; first paint
  and the single-shot legs always paint, so the empty box does not
  recur. The code comment now states this truly (panel-fix item 6).
- **Func R5 (inherited):** the step drain is not job-scoped —
  overlapping jobs or late frames attach to the next drain. True
  job-scoping needs wire job IDs end-to-end (PC side); outside this
  lane.
- **Face R5 (feel):** overlays animate in but close instantly; the
  jump pill z-sits above the overlay host. Device-eyeball items.
- **B-EB-1 / B-EB-3: unchanged** — nothing in this build claims them
  moved.

## FENCE RECORD SUMMARY (`FENCE-RECORD-MUSE-LOOK-FIX5.md`)

- **Lane incident + repair (disclosed):** during lane setup a tar
  ownership error bumped fix4's manifest to 62/15.2.5 and one
  misdirected build overwrote fix4's `Nova-parity-dev.apk`.
  Repaired and checksum-verified: fix4 manifest restored to
  61/15.2.4; fix4's dev APK restored byte-identical from the freeze
  APK (MD5 `19f6d53b6df255b4ac487fd17a76c529` == the vc61 freeze
  record; the shipped `Nova-v15.2.4.apk` was never touched). The
  panel gates seat re-verified the fix4 lane whole.
- **Corrections C1–C4** (pre-freeze, owner's 17:29/17:32 EST orders
  as sign-off; panel-verified same-or-stricter): C1 ThemeFixture G15c
  → flat tab treatment + absence of tabLit/tabGlow; C2 F3c tab
  padding → adopted spec padding; C3 LayoutFixture J1f list padding
  20→16dp; C4 ChatMsgFixture bubble asymmetry → user+nova bubble
  (production half: `NovaChat.isBubbleKind` wired through
  messageView). **C5: NO correction** — struck tokens/drawables stay
  DEFINED for out-of-face users; only chat-face call sites struck.
  **C6** (panel-fix): relay open-branch wording narrowed + its
  pinning check updated.
- **ERRATUM (panel gates R1, coordinator-owned):** the fence's
  baseline citation pointed at the incident artifacts; the 1,213
  baseline is anchored by `fixtures-vc61-3.log` + the set-level walk
  (substance proven; citation corrected in the record).
- **Anticipated glass/halo presence checks did not exist** in this
  tree — no fixture ever asserted them; N1–N4 were added as new
  checks instead (approved as additions).

## REGRESSION FENCE

- Link layer byte-identical to vc61: NovaLink.kt MD5
  `09e3d2781c150dd691ff4a92cac03975`, NovaWsClient.kt MD5
  `baffcfacb8a3ed70b65f9d9b02893680` (NovaLinkOne.kt also untouched —
  the J4 loss was entirely in the result path). All other link files
  untouched.
- H1 holds (panel-verified: zero brain-emit hits in NovaChat.kt);
  H3 holds (56 MotionSites entries in the frozen APK); H5's IME lift
  present and composed with J1's bound; the 16:04 de-box amendment
  holds and is extended by J5 (labels now gone entirely per the
  Amendment-3 renders); G9's wire limit named, not moved.

## WORKERS (all named, per standing rule)

W-IMPL-J1J2 (J1+J2 implementation) · W-J3 (star root-cause + fix;
its agent shell hung after its track note was complete and verified
on disk — the coordinator closed the shell and accepted the note as
the record, per report-to-disk) · W-J4-INV (thinking/steps
investigation) · W-J4-FIX (thinking/steps fix) · W-J5J6 (J5+J6
two-phase: spec/inventory, then implementation) · W-J7 (persona law
placement) · W-J7R (relay alignment) · Goldfish panel seats ×3
(face / function / gates) · W-PANEL-FIX (7-item panel fix pass).
Coordinator: lane setup, fence record, serial freeze gates ×2,
freeze, this report.
