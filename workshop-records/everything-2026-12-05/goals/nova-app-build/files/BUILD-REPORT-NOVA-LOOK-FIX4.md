# BUILD REPORT — vc61 / v15.2.4 (lane nova-muse-look-fix4)

Coordinator report, 2026-11-16. Owner order 2026-11-16 16:02 EST:
"Start the vc61 build now." Base: the FROZEN vc60 tree
(`~/workspace/nova-muse-look-fix3/`), copied into this lane and
never edited in place. Scope: H1–H5 in one build. **FROZEN.
Not delivered — delivery is the parent's job.**

## Freeze record

- **File:** `~/workspace/nova-muse-look-fix4/build/Nova-v15.2.4.apk`
  (byte-identical copy of the freeze build's `Nova-parity-dev.apk`,
  the vc60 lane pattern)
- **Bytes:** 45,778,725
- **MD5:** `19f6d53b6df255b4ac487fd17a76c529`
- **SHA-256:** `7857c75e5192d78f4597578d296256dcfdef6d639711949b216217edfc67a81c`
- **Package / version:** com.nova.agent, versionCode 61,
  versionName 15.2.4 (build.sh asserts badging == manifest;
  panel gates seat independently confirmed badging by aapt2)
- **Signer:** lineage keystore, cert SHA-256
  `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6`
  — same cert as the shipped vc60 APK (panel-verified). Installs
  over vc60.

## Gates (final frozen tree)

- **Build:** GREEN — `logs/build-freeze.log`: BUILD OK vc=61
  vn=15.2.4; bridge census PASS 161/161 (32,650 method names in
  dex, missing: []); dex census PASS; self-knowledge bundle in
  APK, hash == manifest
  `e573491c9d5682630a3a6c3b43d87eb6dd1f94a834ef06e2cda7b80d9d6f9cd3`.
- **Fixture battery:** ALL PASS, exit 0 — `logs/fixtures-freeze.log`:
  **1,213 checks PASS / 0 FAIL** (baseline on the untouched copy:
  1,212 / 0; the +1 is fence correction F4-D1 splitting one check
  into two — no check dropped, verified by check-name diff).
- **Goldfish delta panel (pre-freeze, 3 seats, original-ten
  personas pool):** unanimous **SHIP-WITH-NAMED-RESIDUALS, no
  blockers** — face seat, H1+regression seat, gates+H3 seat.
  Panel notes: lane `work/panel-face.md`, `work/panel-h1.md`,
  `work/panel-gates.md`.

## Per-item verdicts

### H1 — No model lines over her messages — **FIXED**
Owner order 2026-11-16 15:33 EST ("It should be just the
messages / Nothing over top of it"). Both per-message brain
steps removed from `NovaChat.kt`: the local route's
"Answering on my local brain" emit (+ its done/fail settles)
and the cloud route's "Deciding with …" emit (+ all four
brainStep settles, including the turnPhaseLine terminal call).
Zero `emit("brain", …)`, zero `brainStep`, zero `turnPhaseLine`
calls remain in NovaChat.kt (panel-verified tree-wide). Every
`NovaJournal.write` on both routes is byte-identical to vc60 —
the journal stays the record. The thinking episode still opens
before the engine call on the local route (ensurePick →
beginThinking → engineAnswer), typing dots / tool steps /
setOnLocal / fbSwitchBackText untouched. Disclosure survives
only as the D9 once-per-change quiet line (NovaBrains.onBrainNote
path untouched, md5-identical).
Named residuals (panel-judged, both STAND under their own law,
neither is a per-message step): (R1) `fallbackPath`'s
fbLocalLabel message-body prefix — the §3.4.5 no-silent-downgrade
say-so, fires only when a cloud turn failed and the local brain
answered; removing it would need its own owner decision
overriding §3.4.5. (R2) `surfaceResult`'s "From your PC: "
in-body attribution — names no provider/model. (R3)
`NovaSteps.emitRemote` is a pass-through for PC frames; nothing
phone-side generates or requests a brain line, NovaSteps.kt is
byte-identical to vc60, and the PC sender is outside this build —
panel judged this acceptable as-is, NOT a PARTIAL (a hypothetical
payload from another codebase is not a present shortfall).

### H2 — MotionSites face — **PARTIAL (device gates named)**
Implemented in both themes per the spec of record
(`~/workspace/your_files/nova-motionsites-face/`, incl. the
16:04 amendment): deep-space gradient ground + top aurora,
glass composer pill and glass model bar (gradient + hairline +
inset sheen), the living halo around his logo (pre-rendered
blurred conic-spectrum bitmap #2979FF→#00C2FF→#8A3FFC, 36 s/rev
spin, ~6 s breathe, brightens/quickens on the same
busy condition as the existing hue cycle), gradient user bubble
#2E6BFF→#7A4CFF→#8A3FFC with white text in both themes, menu
button's circle bubble removed. All vc60 pins verified intact
by the panel (G1/G2 logo strings, G5, G8 call-glyph literal,
G12, F3c string verbatim, no island).
**Deciding device gates:** DG1 — the halo animation must be
seen running on the owner's device (AnimatorSet with infinite
children is a runtime behaviour source cannot prove); DG3 —
eyeball comparison of the installed face against
dark-flat.png / light-flat.png in both themes.
Named native gaps (panel-accepted residuals): no backdrop blur
for glass (Android has no per-view backdrop blur at minSdk 26 —
glass is gradient + stroke + sheen); halo blur falloff differs
slightly from the CSS reference; bubble drop/inset shadows not
reproduced (shape/padding kept); modelBar's glass pill shifts
the model label ~12dp off the composer text line (F10 strings
and function intact); system-bar colours still flat theme.bg
against the gradient ground.

### H3 — MotionSites inside Nova — **capability FIXED; standard PARTIAL (PC placement)**
(1) CAPABILITY — **FIXED, placement verified in the shipped
artifact** (manifest below): Nova's own playbook
`assets/skills/motionsites-web-builder.md` (generated from the
adapted skill; 7 steps, rubric bar average 8+ / nothing under 7,
fix three weakest, up to 3 rounds; shoot.py replaced by her own
screenshot routes with a never-fake-a-check rule; NO sponsored
ad block — grep-verified), the upstream references/examples/
media index copied VERBATIM (55 files, 725,896 B, diff-identical
to upstream commit faa30d512e3973e58675c72101a7ef42ed37ae83),
INDEX.md entry added. (2) STANDARD — recorded in
`assets/nova-systems.md` ("The MotionSites standard — her
standard whenever she builds anything (owner order,
2026-11-16)") with the reciprocal pointer in the playbook:
**phone placement FIXED** (rides in APK assets and in the
self-knowledge bundle, bundle hash == manifest). **PC placement
PARTIAL** — by charter it rides the next PC build; it is not in
this artifact and nothing in the lane claims otherwise.

### H4 — Touch light-up, AS AMENDED — **PARTIAL (device gate named)**
Implemented exactly as amended (see Amendment, below): tab bar
transparent at birth and on every repaint, hairline above it
deleted, cells bare (no background/stroke/elevation), filled
Material glyphs, selected/touched glyph = tabLit()
rgb(41,121,255) with a blurred cyan glow copy behind the glyph
only (RenderEffect blur API 31+; unblurred larger copy below),
touch flash inside the existing 240 ms / 550 ms drawer-gesture
grammar, selected state persists after release. Panel-verified
against source, incl. correct z-order and restore on sub-240 ms
taps. **Deciding device gate:** DG3 — the lit glyph + glow and
the touch flash must be seen on the owner's device in both
themes (runtime visual proof).

### H5 — Keyboard fix — **PARTIAL (device gate named)**
Root cause (verified in source): the buildFace insets listener
read only `WindowInsets.Type.systemBars()`; IME insets were
never captured, and with targetSdk 35 edge-to-edge the window
does not resize for the keyboard. Fix: the SDK ≥30 branch now
also reads `WindowInsets.Type.ime()` into `imeBottom`;
`applyWindowInsetsToChrome()` drives the face column's bottom
padding to max(0, imeBottom) so modelBar + composer + tabBar
ride above the keyboard; `composerStackHeight()` carries the
lift into the thread's bottom padding and the jump-pill margin;
a posted scroll-to-bottom fires only under the existing
chatWasAtBottom discipline. Manifest `adjustResize` kept; the
F3c tabBar padding string is byte-identical. Kinship to vc60
G7 stated plainly: same listener family, different root cause —
G7's chatHost composition stands untouched; this completes the
listener G7's fix could not. Pre-30 devices keep the legacy
path (imeBottom stays 0), named as chartered.
**Deciding device gate:** DG2 — the lift must be proven on the
owner's A16: no `setDecorFitsSystemWindows(false)` exists in
the tree, so if adjustResize also resizes on an API 30–34 OS
build the lift could double-count (the Android 16 path is
sound in source). DG4 — IME inset shape during the keyboard
animation, same device pass.

### Regression fence — HELD
vc60 FIXED items G1–G6, G8, G12–G16, G21, G23 verified
unregressed (G15 only as amended by the 16:04 order — see
below). **Link layer untouched:** NovaLink.kt md5
`09e3d2781c150dd691ff4a92cac03975`, NovaWsClient.kt md5
`baffcfacb8a3ed70b65f9d9b02893680` — byte-identical in both
lanes (panel-verified); NovaSteps / NovaBrains / NovaFallback /
NovaLinkify / NovaStepBox also byte-identical. **Emergency
builder honesty stands: B-EB-1 (dexed tool set unprovisioned)
and B-EB-3 (device warm-build acceptance) are unchanged by
this build and are not claimed moved.**

## Spec amendment recorded (owner order 2026-11-16 16:04 EST, pre-freeze)

"The box around whole icon list at the bottom remove it and
the bubble from the icons and tabs." Applied to H2/H4: the
bottom tab bar carries NO container (no panel, glass
background, border-top or strip); no bubble/key capsule behind
any tab icon; no circle bubble behind the top-left menu
button; H4's light-up lives on the glyph itself (#2979FF +
soft blue→cyan glow, never a box or ring). This supersedes the
tab-key half of vc60 G15 and the charter's original "tabs as
five raised 3D keys" line (newest owner order wins); the six
G15 theme tokens remain DEFINED (G15a still pins them). Spec
of record updated on disk (SPEC.md AMENDMENT + index.html;
dark-flat.png / light-flat.png are the tab-bar authority).
Panel face-seat residual R3, named for the owner's eye: the
vc60 G5 back button keeps its disc on non-chat screens — the
panel judged this NOT an amendment violation (the amendment
names the menu button; the G5 pin protects the back button).

## Fence record summary (lane FENCE-RECORD-MUSE-LOOK-FIX4.md)

- F4-A plumbing: build.sh / fixture runner / three fixture
  no-arg fallbacks re-pointed fix3→fix4 (path strings only);
  copy verified 352/352 files, tree identical.
- F4-B version roll: versionCode 60→61, versionName
  15.2.3→15.2.4 (parent allocation).
- F4-C baseline: untouched copy built GREEN + battery ALL PASS
  before any H-item edit; baseline logs are the adjudication
  reference.
- Amendment entry: the 16:04 order, its supersession of G15's
  tab-key half, recorded pre-freeze.
- **Three expectation corrections, all pre-freeze, each with
  the owner's dated order as sign-off** (first integrated
  battery run named exactly these three reds and no others):
  F4-D1 ChatSeams F9 → vc61 H1 checks (owner H1 order
  2026-11-16 15:33 EST) — pins the absence of every per-message
  brain line + the F9 ordering substance re-anchored on the
  pick; panel-audited STRICTLY STRONGER than the original.
  F4-D2 ThemeFixture G15b and F4-D3 ThemeFixture G15c (owner
  amendment 2026-11-16 16:04 EST) — pin the amended bare-cell /
  filled-glyph behaviour; panel-audited as same-or-stricter.
  No other fixture, gate or build file changed (panel diffed
  tests/, gates/ — byte-identical — and build.sh against vc60).
  No product code was edited to satisfy a gate.

## H3 placement manifest (verified in the shipped APK)

| Asset (APK path) | Bytes | Ride |
|---|---|---|
| assets/skills/motionsites-web-builder.md | 9,070 | APK assets + self-bundle `framework/skills/motionsites-web-builder.md` |
| assets/skills/motionsites/references/** (13 files) | — | APK assets + self-bundle `framework/skills/motionsites/references/**` |
| assets/skills/motionsites/examples/** (41 files) | — | APK assets + self-bundle `framework/skills/motionsites/examples/**` |
| assets/skills/motionsites/media/MEDIA.md | 27,829 | APK assets + self-bundle (links only; no media binaries) |
| assets/skills/INDEX.md (edited) | 2,731 | APK assets + self-bundle; index of record |
| assets/nova-systems.md (standard section, line 592) | 265,835 | APK assets + self-bundle `framework/nova-systems.md` |

Self-bundle inside the frozen APK: 191 files, bundle SHA-256
== manifest.json `e573491c…` == build log claim (panel
independently extracted and verified). Deliberately NOT
bundled, with reasons: upstream `scripts/shoot.py` (host
Python/Playwright; Nova uses her own screenshot routes),
contact-sheet JPGs and all shelf videos/images (binaries stay
online links per licence), the upstream sponsored upgrade
block + UTM links (standing no-ads exclusion — the exclusion
applies to and is satisfied by the playbook; verbatim upstream
example files retain their own upstream links, byte-identical
by design). **UNPLACED: the MotionSites standard's PC-face
placement — rides the next PC build (H3 standard PARTIAL,
above). Nothing else unplaced.**

## Workers (all named, per the parallel-agents rule)

- **W-H1** (agent d2e7828f-46f9-488c-8996-49b15b0cf098) — H1,
  NovaChat.kt only; note `work/track-H1.md`.
- **W-FACE** (agent 94c98091-2242-46ca-8aaf-82ee16ace1da) —
  H2 / H4-as-amended / H5, NovaMainActivity.kt + NovaTheme.kt +
  NovaUi.kt + 4 new drawables; note `work/track-FACE.md`.
- **W-H3** (agent eb63bf73-c4a1-4b67-a08c-91b45a8f6af6) — H3,
  project/assets only; note `work/track-H3.md`.
- **Goldfish panel:** face seat (e7c3cde2-b62e-45b4-9bba-0817144b83ce),
  H1+regression seat (652d877f-3a24-43e3-88f7-e80f4b77679c),
  gates+H3 seat (c16ec7f8-f3be-4a16-a3d2-2a7e98e47c0b) —
  `work/panel-face.md`, `work/panel-h1.md`, `work/panel-gates.md`.

## Open device gates carried to the owner (his phone is the final gate)

DG1 halo animation running on device · DG2 keyboard lift on
the A16 (possible adjustResize double-count on API 30–34) ·
DG3 face eyeball vs dark-flat.png / light-flat.png, both
themes, incl. H4 lit glyph + touch flash · DG4 IME inset shape
during keyboard animation. Plus vc60's still-open device gates
(G10 first live call, G22 notification grant + first relay,
B-EB-3 warm build, and the rest) — unchanged by this build.
