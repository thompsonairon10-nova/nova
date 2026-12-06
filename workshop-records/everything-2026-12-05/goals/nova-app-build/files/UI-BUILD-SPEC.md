# UI BUILD SPEC — "UI" (owner-named build)

**Orders of record:** owner, 2026-11-16 19:40 EST ("Take out
motionsite from the UI make straight reference UI element by element" +
"No 3d"), 19:41 EST ("It have to be the same color light and dark
..same behavior"), 19:41 EST (this work is its OWN build, named
"UI"). This spec supersedes the vc63 Track-2 amendment: the UI work
does NOT ride the LFM3 build. Sequencing against vc63 is the
parent's call; the base of record is the frozen vc62 tree, and if
vc63 freezes first this build rebases onto it (every site named
below is a token or chrome site that vc63 does not move).

**Base of record:** frozen vc62 tree
`~/workspace/nova-muse-look-fix5/` + its report
`BUILD-REPORT-NOVA-LOOK-FIX5.md`. J5's nine named divergences are
the starting list (§8 dispositions each); this spec's audit goes
past them — vc62 flattened the CHAT FACE only. This build flattens
**the whole UI**: every screen, sheet, dialog and overlay.

**Reference of record:** the owner's screenshot of the real reference
app, `~/workspace/user/files/4689_0_xafz.jpg` (light theme), and
the approved flat previews `~/workspace/your_files/nova-muse-face/`
(`index.html` = values, `light.png` / `dark.png`). **Where the
previews and the real app differ, the REAL APP governs** — every
such difference is named in §1. Where the owner's standing law
(no 3D; his logo; his survivor orders) and the reference differ,
the LAW governs — also named in §1. Colours sampled from the
screenshot are JPEG samples (± a few units per channel); they are
marked *(sampled)*.

**Scope:** colours (light + dark), geometry where it carries
treatment (radius, elevation, stroke), and behaviour (states,
transitions, dismissal, growth, scrolling, keyboard interplay) of
existing elements. NO function changes, NO bridge/link changes,
NO new surfaces. B-EB-1 / B-EB-3 untouched.

---

## 1. Preview vs real app — every difference found, and what governs

| # | Element | Approved preview (index.html) | Reference app (screenshot) | Governs |
|---|---|---|---|---|
| D-1 | Her bubble + composer grey (light) | `#F0F0EE` (warm, lighter) | `#E9EAEC` *(sampled, two points agree)* — cooler, a touch darker | **Real app** → §2 changes light `herBubble()`/`composerFill()` to `#E9EAEC` |
| D-2 | Composer `+` button | 34px circle, 1.5px `--line` border, muted glyph | **Bare `+`, no circle**, larger glyph, ink-dark | **Real app** → circle removed (§5 C-3) |
| D-3 | Header right element | One bare call glyph, ink | **Thin-outlined pill** holding phone + gift glyphs, ink, white interior *(sampled #FFFFFF)* | **Real app** for shape → Ruling R-1 (Nova has no gift function) |
| D-4 | Composer placeholder | "Message Nova" | "Message" | Ruling R-3 (recommend: preview — her name is the approved Nova substitution) |
| D-5 | Identity card (her-page analog) | No her-page render exists in the previews | Floating **white card, rounded, soft shadow**, name + status line | Shape adopted; **shadow struck by owner law** (no 3D outranks the reference) → §5 H-2 |
| D-6 | Tab strip ground (light) | Strip itself unstyled; a separate `--navbg #F6F6F4` tints the *system* nav strip | Tab strip = page ground `#FCFCFC` *(sampled)*, no tint step | **Real app** — vc62 already matches (tab ground = `bg()`); the preview's `#F6F6F4` was never the tab bar. Closed, no work |
| D-7 | His (user) bubble | Solid `#2979FF`, white text, radius 22px | **No user bubble is visible in the screenshot** — unverifiable from the real reference | Preview stands (`#2979FF`), named unverified-by-real |
| D-8 | Her-message actions row (Copy/Share/Reply) | Present, muted text row under her bubble | Not visible in the reference (the real app's actions are not a standing row in the shot) | Ruling R-4 (recommend: keep the row, reference-styled) |
| D-9 | Dark theme, all values | Full dark CSS ramp (`#1E1E1E` family) | **No dark reference exists** — the screenshot is light only | Ruling R-7 (recommend: preview dark governs until/unless the owner supplies a real dark shot) |
| D-10 | Typeface | System stack | The real app's proprietary font | Neither is available to ship; Android system font stands, weight gap carried (§8 item 6). Named, no work possible |
| D-11 | Header centre mark size | Logo 58px in a 64px wrap | Avatar ≈ 64px class, centred | Owner law (68dp) governs over both → §6 |
| D-12 | Her bubble geometry | max-width 88%, radius 22px | Bubble reads wider (~92%) and rounder at screenshot scale; JPEG cannot fix radius/width precisely | Preview geometry stands; named approximation, eyeball decides |

**Net effect of §1:** vc62's J5 built the chat face to the
*preview*. This build re-points the three places the real app
measurably disagrees (D-1 grey, D-2 bare `+`, D-3 header pill),
disposes the rest by ruling or law, and then goes on to the whole
non-chat UI that J5 never touched (§3–§5).

---

## 2. The palette of record (exact values)

Tokens are `NovaTheme.kt` names. "vc62" = the value frozen in
v15.2.5. Only rows marked CHANGE move.

| Token | Light (vc62 → UI) | Dark (vc62 → UI) | Note |
|---|---|---|---|
| `bg()` | `#FFFFFF` keep | `#1E1E1E` keep | reference-exact since vc62 |
| `text()` (ink) | `#191919` keep | `#F2F2F0` keep | |
| `muted()` | `#73736E` keep | `#A3A39C` keep | |
| `faint()` | `#8E8E88` keep | `#8E8E88` keep | placeholder + inactive grey |
| `hairline()` | `#E3E3DF` keep | `#3A3A3A` keep | |
| `herBubble()` | `#F0F0EE` → **`#E9EAEC`** | `#2D2D2D` keep | D-1: real app governs light; dark has no real sample (R-7) |
| `composerFill()` | `#F0F0EE` → **`#E9EAEC`** | `#2D2D2D` keep | D-1, same sample (composer pill sampled `#E9EAEC`) |
| `hisBubble()` / `userBubble()` | `#2979FF` keep | `#2979FF` keep | D-7 |
| `surface()` / `card()` | `#FFFFFF` keep | `#0B1428` → **`#2D2D2D`** | **The big re-base.** vc62 divergence (8): the blue-black card colour survives on every non-face card + in-thread badges. `#2D2D2D` = the spec's dark raised grey (bubble/composer family) |
| `surfaceAlt()` | `#EAF1FE` → **`#E9EAEC`** | `#081020` → **`#383838`** | Light: the sampled reference grey. Dark `#383838` is a DERIVED one-step lift over surface `#2D2D2D` (no reference value exists; named derived, eyeball may adjust) |
| `terminalBg()` | `#EAF1FE` → **`#E9EAEC`** | `#02040A` → **`#141414`** | Nova-only surface in reference language: monochrome. Dark value derived (near-black under the `#1E1E1E` ground) |
| `terminalText()` | `#123B6E` → **`#191919`** | `#7FE7FF` → **`#F2F2F0`** | Cyan terminal text is logo-family, not the reference |
| `tabActive()` | `#191919` keep | `#F2F2F0` keep | = ink |
| `tabInactive()` | `#8E8E88` keep | `#8E8E88` keep | R-5 may change the GLYPH STYLE, not this colour |
| `accent()` | `#0F62E6` **restricted** | `#3D8BFF` **restricted** | R-6: survives ONLY as the text-link blue. All button/toggle/chrome call sites re-point to ink (§5) |
| `accentDeep()` | `#5B21B6` **retired from UI** | `#8B5CF6` **retired from UI** | Violet working/pressed emphasis is logo-family. Token stays DEFINED (C5 precedent), zero UI call sites |
| `tileText()` | `#7DD3FC` → re-home on `accent()` | same | NovaConnectors' dark link blue joins the one link blue |
| `ok()` / `danger()` / `warn()` | keep | keep | Semantic; flat already; no analog in the reference. Hangup red `rgb(192,69,47)` (NovaCall) also keeps |
| Drawer scrim | `argb(120,0,0,0)` keep | same | ≈47% black dim — flat, reference-family; exact % unverifiable from the reference, named |
| Call scrim | theme `bg()` at alpha 115 keep | same | Mechanism unchanged |

**Defined-but-uncalled after this build** (kept per the vc62 C5
precedent — deletion buys nothing and risks the SelfKnow bundle):
the H2 family (`groundTop/Bottom`, `aurora*`, `glass*`,
`bubbleStart/Mid/End`, `halo*`, `tabGlow`, `tabLit`), the G15
`tabCell*` six, `accentDeep()`, `tile()`. The gate asserts zero
CALL SITES, not zero definitions (§7).

---

## 3. Element inventory — current state in vc62 (v15.2.5)

Sites are `project/src/com/nova/agent/` unless noted. "Flat ✓"
means vc62 already ships it in reference language.

### 3.1 Chat face (vc62 J5 territory — mostly flat, four leftovers)

| # | Element | Current state |
|---|---|---|
| 1 | Ground | Flat `bg()` ✓ (gradient ground struck, S1) |
| 2 | Header bar | Floating over the thread (messages slide under, G7) ✓; side padding 16dp ✓ |
| 3 | Menu button | 40×40dp circle, 1.5dp `hairline` stroke, two-line glyph in ink ✓ (added by vc62 #13) |
| 4 | Logo | 68dp bitmap, hue-cycle on the image while working, NO halo ✓ (§6). Tap → her page overlay (J6) ✓ |
| 5 | Call glyph | **Bare, bright-blue `rgb(41,121,255)`, 19dp, no container** (NovaMainActivity buildFace ~L838) — vc62 survivor per G8/Amendment 2. The one chat-face element that is neither preview nor real-app |
| 6 | Her bubble | Flat `#F0F0EE`/`#2D2D2D`, radius 22dp, padding (17,13,17,14), max-width 88%, body 16.5sp/1.5 ✓ except the light grey is the PREVIEW value (D-1) |
| 7 | His bubble | Flat solid `#2979FF`, radius 22dp, padding (17,11,17,12), max-width 74%, white 16.5sp/1.4 ✓ |
| 8 | Message rhythm | Wrap padding (0,9,0,9) ≈ **18dp between blocks** vs spec 26px (vc62 divergence 7, named approximation) |
| 9 | Her actions row | Copy/Share/Reply, 14sp weight-500-intent (renders 400), `muted`, gap 28dp, below the bubble ✓ (existence = D-8) |
| 10 | Thinking box | Bare "Thinking" title + chevron, title blink as the working signal ✓ (J3/J4); body text via the J4 render seam |
| 11 | Step box / episode cards | Card = `rounded(t.surface, hairline, 16dp)` (NovaStepBox L312) — **dark fill is the blue-black `surface()`**; step rows with line icons (`ic_step_brain/model/wrench`), no star ✓ |
| 12 | Step-box buttons | Primary = `rounded(t.accent, 20)` (L339) — **logo-blue**; secondary = `surfaceAlt` pill + hairline (L343) — **blue-tinted in both themes** |
| 13 | Terminal card (in step box / shell views) | `terminalBg` + hairline, radius 12 (L553) — dark near-black-blue, **cyan text** in dark |
| 14 | Gate approval cards (in-thread) | Rendered by NovaStepBox in the thread; buttons follow #12's accent pattern — **logo-blue primaries** |
| 15 | Reaction badges / in-thread option buttons | Read `NovaTheme.surface()` (vc62 divergence 8, panel correction) — **blue-black in dark** |
| 16 | Files-changed pill | `rounded(theme.surface, 999, hairline)`, elevation 0 ✓ (S9); dark fill blue-black via `surface()`; passive (no menu — J6 K verified) |
| 17 | Jump-to-latest pill | Flat since the vc62 panel-fix (last shadow removed); fill = surface family — blue-black in dark via `surface()` |
| 18 | Model row ("Local ▾") | Bare text 14.5sp `muted` at 22dp from edge, chevron 13dp `muted` ✓ (J2 + vc62 #10) |
| 19 | Model picker sheet | `android.app.Dialog`, bottom gravity, `Animation_InputMethod`; ground = `t.surface` — **blue-black in dark**; rows + check state in theme tokens |
| 20 | Composer pill | Flat `composerFill()`, radius 29dp, elevation 0 ✓; light fill is the PREVIEW grey (D-1) |
| 21 | Composer `+` | **34×34dp circle, 1.5dp hairline stroke, 20sp muted glyph** (vc62 #9) — preview-faithful, real-app-wrong (D-2) |
| 22 | Composer input + placeholder | Hint = `faint()` `#8E8E88` ✓; text ink; grows with content (G12) ✓; IME lift (H5) composes with the J1 bound ✓ |
| 23 | Mic glyph | 22dp, `muted` ✓ (vc62 #11) |
| 24 | Send button | Circle filled **`hisBubble()` blue**, white ↑/■ glyph ✓ (vc62 #12 re-pointed it off the logo accent) — R-8 |
| 25 | Tab bar | Bare glyphs 26dp, NO labels ✓, NO container/glow/elevation ✓; bar padding (10,10,10,6+inset); ground = `bg()` ✓ (D-6 closed); glyphs are FILLED style, tinted `tabActive`/`tabInactive` — real app inactives are OUTLINE style (R-5); 550ms hold → reorder dialog (Nova-only function, keep) |
| 26 | System bars | `statusBarColor`/`navigationBarColor` = `bg()` ✓ |

### 3.2 Drawer (chats panel — J6 mechanism ✓, feel + furniture left)

| # | Element | Current state |
|---|---|---|
| 27 | Scrim | `argb(120,0,0,0)` flat dim ✓ (NovaMainActivity L1669) |
| 28 | Drawer ground | `NovaTheme.bg()` ✓ (L1674); width ≈86%, left-anchored, slides in |
| 29 | Drawer motion | **Opens animated, closes INSTANT** (vc62 Face R5 carried residual — also true of #31/#35 overlays) |
| 30 | Drawer furniture | Rows on `bg()`; in-panel chevron disc carries **elevation 3dp** (NovaScreens L339 `panelBack.elevation`); TABS rows, spaces, side chats (icon/title/status/time per the 2026-11-14 chats-row law), bottom row (gear / Search pill / pencil) |

### 3.3 Her page (overlay since J6 ✓ — the least reference-like surface in the app)

| # | Element | Current state |
|---|---|---|
| 31 | Page form | Full-size overlay over the current page, ✕/Back dismiss to the exact underlying page ✓ (J6); opens/closes per #29's motion asymmetry |
| 32 | Header | Avatar + name + live status line; ✕ top-left, share top-right (circles) |
| 33 | MONITOR/IDENTITY pill | Two-view pill (Monitor / Identity), SOUL-heart icon on Identity ✓ (2026-11-14 law) |
| 34 | **Identity cards (SOUL / MEMORY)** | **`herGradient(top, bottom, 20)` GRADIENT fills with WHITE text** (NovaScreens L854 def, L1391 call) — "ACCESS WITH CARE", date bottom-left, line-icon glyph bottom-right. The only live gradient on any surface in vc62 |
| 35 | Monitor pane | PC stream full-bleed ✓ + floating Take over/Copy/Paste pill: `rounded(surface, 999, hairline)` with **elevation 4dp** (NovaScreens L1204) — dark fill blue-black via `surface()` |

### 3.4 Monitor (stream overlay + info page)

| # | Element | Current state |
|---|---|---|
| 36 | Stream overlay | Full-size overlay (J6) ✓; stream full-bleed, no frame ✓ (2026-11-14 Monitor ruling) |
| 37 | Floating chrome | Back chevron disc **elevation 4dp** (NovaScreens L1978 `monBack`); Take over/Copy/Paste pill `rounded(surface,999,hairline)` **elevation 4dp** (L2029) |
| 38 | Monitor info page (`monitor`) | Standard page furniture (presence, link state, sessions list) on `bg()`; rows/cards read `surface()` — blue-black in dark |

### 3.5 Pages & furniture (Settings, Memory, Goals, Ideas, Library, Spaces, Search, People, Connectors…)

| # | Element | Current state |
|---|---|---|
| 39 | Page ground | No screen paints its own ground (grep-verified: zero `setBackgroundColor` in NovaScreens/Screens2/Settings/Settings2) — all inherit the flat root `bg()` ✓ |
| 40 | Cards / rows | Read `surface()` (12 sites in NovaScreens alone) + `surfaceAlt()` — **dark cards blue-black `#0B1428`, light alt-ground blue-tinted `#EAF1FE`** on the neutral reference ground. This is vc62 divergence (8) at app scale |
| 41 | Primary buttons / toggles / links on pages | `accent()` logo-blue (light `#0F62E6` / dark `#3D8BFF`); pressed/working emphasis `accentDeep()` **violet**; connectors link blue = `tileText()` cyan `#7DD3FC` (dark) |
| 42 | Settings rows with spark glyph | `ic_set_spark` (a stroked spark drawable, NOT the J3 star) labels **two Settings rows** (disclosed in the vc62 J3 record, out of that charter) |
| 43 | Settings + ~25 sub-pages | In-place stack pages with back chevron ✓ (J6 E/A2 — reference page-for-page); content follows #40/#41 |
| 44 | Memory surfaces | Memory tab content + `setpage "memory"` + rollback pages: furniture per #40/#41; snapshot rows/cards on `surface()` |
| 45 | Goals / Ideas / Library homes | `NovaScreens.furniture` / `NovaScreens2` pages on `bg()`; cards per #40; action buttons per #41 |
| 46 | Spaces pages + space zones | Page furniture per #40/#41; the **owner-pickable Space icon catalogue (⭐ etc.) is owner-chosen CONTENT, not chrome** — J3 judged it non-message-adjacent; it renders only if the owner picks it |
| 47 | Search page | Stack page ✓ (J6 A4); furniture per #40; input field is a plain field, not the reference grey pill |
| 48 | Page back chevron (non-chat pages) | Disc with **elevation 3dp** (NovaMainActivity L717) |
| 49 | Serif titles | `NovaUi.serifText` at the login gate ("Nova", 26sp, NovaLogin L743) and AppFlow preview title (18sp, NovaAppFlow L455). The reference's wordmark/titles are sans; serif is a Nova flourish. (Grep-verified: no other serif call sites; the chats panel title is sans) |

### 3.6 Sheets, dialogs, pickers

| # | Element | Current state |
|---|---|---|
| 50 | Attach menu | Bottom Dialog, transparent window, **18dp rounded `surface` card** (blue-black in dark via `surface()`); rows Camera/Photos/Videos/Files ✓ mechanism |
| 51 | Step detail sheet | Bottom Dialog, `Animation_InputMethod` ✓; content per #11–#13 |
| 52 | AlertDialogs | Platform-styled (device theme, not NovaTheme): tab reorder, chat rename/share/delete, session/space actions. Modal ✓ |
| 53 | Toasts | **None exist** — grep-verified zero `Toast` call sites in the whole tree. All transient feedback is in-thread or in-page. Nothing to restyle; a toast would be a NEW element (out of scope) |

### 3.7 Call surfaces

| # | Element | Current state |
|---|---|---|
| 54 | Call overlay | Scrim FrameLayout over `root`, fill = theme `bg()` at alpha 115 ✓ mechanism (J6 M); Back = hang up ✓ |
| 55 | Call centre + controls | Her mark centred (logo law applies); control pills **elevation 3dp** (NovaCall L1016, L1044); hangup `rgb(192,69,47)` semantic red ✓ |

### 3.8 Login gate + AppFlow preview

| # | Element | Current state |
|---|---|---|
| 56 | Login gate | Pre-face `setContentView` gate ✓ (J6 L); ground `bg()` ✓ (NovaLogin L724); account rows `rounded(surface, 16, hairline)` (L843) — blue-black in dark; per-account avatar colour circles (flat, identity function, Nova-only); serif title per #49; PIN dots follow theme text |
| 57 | AppFlow preview | Full-size overlay ✓ (J6 A5); chrome per #41/#49 |

---

## 4. The reference way — per element (from the reference of record)

Only elements that differ from §3 are spelled out; "as vc62" means
the shipped state already matches and §5 carries no work.

- **Header right (real app):** a thin-outlined pill (white
  interior in light) grouping the header actions, glyphs in ink.
  One grouped container, not bare glyphs. → R-1.
- **Composer `+` (real app):** bare glyph, no ring, ink-dark,
  ≈24px. The attach action reads as part of the field, not a
  button on it.
- **Greys (real app, sampled):** her bubble and the composer pill
  wear the SAME grey `#E9EAEC` on a `#FCFCFC`-white ground; the
  tab strip is the ground colour itself. One grey, one ground.
- **Identity card (real app):** white rounded card, name in ink,
  status line in grey, floating over the page. (Its soft shadow
  is the one place the reference and the owner's no-3D law part
  ways — law wins, §5 H-2.)
- **Cards generally (reference language, applied per the charter to
  Nova-only surfaces):** flat fill one step off the ground,
  hairline edge where an edge is needed, ink text, muted
  secondary text, NO gradient, NO shadow, NO elevation. In dark:
  ground `#1E1E1E`, raised `#2D2D2D`.
- **Buttons/toggles (reference language):** primary = ink fill,
  ground-coloured text; secondary = raised-grey fill + hairline;
  links in text keep a blue (the tappable affordance). No second
  accent family, no violet. → R-6.
- **Motion (reference behaviour family):** drawers and overlays
  animate BOTH ways (in and out) with a scrim fade; sheets rise
  and settle; tabs swap in place with no page transition; the
  composer rides the keyboard. vc62 already does all of this
  EXCEPT overlay/drawer close, which is instant (Face R5).
- **Nova-only surfaces** (Monitor stream + chrome, her page,
  model picker, terminal, login gate, step/thinking boxes, call
  overlay): no reference counterpart exists. The rule per the
  charter: **the reference's language applied** — the §2 palette, flat,
  hairlines instead of shadows, ink/muted text hierarchy, the
  same motion family — named per element in §5.

---

## 5. The change list — executable, element by element

Action verbs: **keep** (no work) · **recolor** (token/value only)
· **flatten** (remove treatment) · **replace** (swap the element)
· **remove**. The conformance table the build report MUST carry
is this table's last four columns, with "shipped" filled from the
frozen file: **element → light → dark → behaviour (the reference's →
shipped)**.

### 5.1 Tokens (do first — most of the UI follows automatically)

| ID | Element | Action | Light → | Dark → | Behaviour |
|---|---|---|---|---|---|
| T-1 | `herBubble()` | recolor | `#E9EAEC` | `#2D2D2D` | — |
| T-2 | `composerFill()` | recolor | `#E9EAEC` | `#2D2D2D` | — |
| T-3 | `surface()` + `card()` | recolor | `#FFFFFF` | `#2D2D2D` | Every card/page/badge/sheet in §3 #11,15,16,17,19,35,38,40,44,45,50,56 follows with NO site edits |
| T-4 | `surfaceAlt()` | recolor | `#E9EAEC` | `#383838` (derived) | Secondary pills/alt grounds follow |
| T-5 | `terminalBg()` / `terminalText()` | recolor | `#E9EAEC` / `#191919` | `#141414` (derived) / `#F2F2F0` | — |
| T-6 | `tileText()` | recolor | re-home on `accent()` | re-home on `accent()` | Connectors links join the one link blue (R-6) |

### 5.2 Chat face

| ID | Element | Action | Light | Dark | Behaviour (the reference's → target) |
|---|---|---|---|---|---|
| C-1 | Call glyph (#5) | replace per R-1 | ink glyph in outlined pill, white interior | ink glyph in outlined pill, `#2D2D2D` interior | Pill = header action cluster; tap = call, as today. **Default if unruled: R-1(b)** |
| C-2 | Her bubble (#6) | keep (T-1 lands it) | `#E9EAEC` | `#2D2D2D` | — |
| C-3 | Composer `+` (#21) | flatten | bare glyph, ink, 24dp, NO circle drawable at the site | same | Tap = attach menu, as today |
| C-4 | Message rhythm (#8) | replace value | — | — | Inter-block gap 18dp → **26dp** at the bubble blocks (his + her); step/episode stacks keep their internal rhythm. Fixture-pin the constant |
| C-5 | Mic (#23) | keep | `muted` 22dp | `muted` 22dp | Real-app mic tint unverifiable at JPEG scale — named |
| C-6 | Send (#24) | keep per R-8 | `#2979FF` circle | `#2979FF` circle | F11 mic↔send swap unchanged |
| C-7 | Tab glyphs (#25) | replace per R-5 | active filled ink / inactive OUTLINE `#8E8E88` | active filled `#F2F2F0` / inactive OUTLINE `#8E8E88` | Needs 5 outline assets in the existing line-icon style. **Default if unruled: build outline set; if an asset can't be drawn in-style, that tab keeps the tint and is named** |
| C-8 | Everything else §3.1 | keep | as vc62 | as vc62 | J1 bound, J2 picker row, G12 growth, H5 lift, J3/J4 boxes' chrome — untouched |

### 5.3 Drawer, her page, Monitor

| ID | Element | Action | Light | Dark | Behaviour |
|---|---|---|---|---|---|
| H-1 | Identity cards (#34) | flatten | fill `surface()` `#FFFFFF`, hairline stroke, radius 20dp, title ink, sub `muted`, glyph ink | fill `#2D2D2D`, hairline, title `#F2F2F0`, sub `muted` | `herGradient` call site DELETED (helper stays defined, C5 precedent). Tap doors unchanged. **R-2 default (a)** |
| H-2 | Her-page floating form (#31/#32) | keep + flatten | page = `bg()`; ✕/share = flat circles: `surface` fill + hairline, ink glyphs, elevation 0 | same in dark tokens | The real app's identity card floats with a shadow; owner law → hairline instead of shadow. Named in the report |
| H-3 | Monitor pane pill (#35) | flatten | `rounded(surface,999,hairline)`, **elevation 4→0** | same | Take over/Copy/Paste behaviour unchanged |
| H-4 | Monitor stream chrome (#37) | flatten | back disc + pill: elevation **4→0**; discs gain hairline stroke (edge against the moving stream) | same | Close runs `NovaMonitor.close()` exactly as today (J6) |
| H-5 | Drawer chevron disc (#30) | flatten | elevation **3→0**, hairline stroke added | same | — |
| H-6 | **Overlay motion symmetry** (#29/#31/#36) | replace behaviour | — | — | Drawer, her page, Monitor overlay: close animates with the SAME mechanism as open (slide + scrim fade, ~250ms ease — derived duration, named). Fixes vc62 Face R5. Mechanism fixture-pinned (§7); feel rides the eyeball |
| H-7 | Page back disc (#48) | flatten | elevation **3→0**, hairline stroke added | same | — |

### 5.4 Pages, sheets, call, gate

| ID | Element | Action | Light | Dark | Behaviour |
|---|---|---|---|---|---|
| P-1 | Page cards/rows (#40) | keep (T-3/T-4 land it) | `#FFFFFF` / `#E9EAEC` | `#2D2D2D` / `#383838` | No site edits beyond the token flip; the report's census lists the reader sites |
| P-2 | Primary buttons + toggle-ON (#41) | recolor per R-6 | fill ink `#191919`, text `#FFFFFF` | fill `#F2F2F0`, text `#191919` | `accent()` call sites at buttons/toggles re-point to ink tokens. **Default if unruled: R-6(b)** |
| P-3 | Working/pressed emphasis (#41) | recolor per R-6 | ink (no violet) | ink (no violet) | `accentDeep()` → zero UI call sites; "working" is carried by the logo hue-cycle + step states, as on the chat face |
| P-4 | Text links (#41) | keep blue | `accent()` `#0F62E6` | `accent()` `#3D8BFF` | The ONLY surviving accent use (tappable affordance, G23 law) |
| P-5 | Settings spark rows (#42) | replace | neutral line icon (existing `ic_set_*` family), ink/muted as neighbouring rows | same | `ic_set_spark` → zero hits in the tree |
| P-6 | Search input (#47) | recolor | pill fill `composerFill()` `#E9EAEC`, radius 999 | `#2D2D2D` | reference search-field language; behaviour unchanged |
| P-7 | Serif titles (#49) | replace | default sans, bold, ink — login gate 26sp, AppFlow 18sp | same | `serifText` loses both call sites (helper stays defined) |
| P-8 | Attach menu card (#50) | keep (T-3 lands it) | `surface()` flat, radius 18dp | `#2D2D2D` | Sheet mechanism unchanged |
| P-9 | Model picker sheet (#19) | keep (T-3 lands it) | `surface()` | `#2D2D2D` | Bottom-sheet behaviour already the reference (J6 H) |
| P-10 | Call control pills (#55) | flatten | elevation **3→0**, hairline stroke added | same | Hangup red keeps; scrim mechanism keeps |
| P-11 | Login gate rows (#56) | keep (T-3 lands it) | `surface()` + hairline | `#2D2D2D` + hairline | Avatar colour circles KEEP (flat, account identity, Nova-only) |
| P-12 | AlertDialogs (#52) | keep | platform | platform | System-styled modals; outside app theme on Android for the reference too. Named, no work |
| P-13 | Space icon catalogue (#46) | keep | owner-picked content | — | NOT chrome; J3 judgement stands |
| P-14 | Semantic colours | keep | `ok/danger/warn` as vc62 | as vc62 | Flat already |

---

## 6. The logo element — settled by law (not a ruling)

Two standing laws meet on this element: **his logo + its
colour-change-while-working** (logo law) and **no 3D treatment**
(17:29 + 19:40 orders). vc62 already struck the halo. Under this
build the logo element is, exactly:

- The owner's logo bitmap (`nova-logo.png` via `NovaUi.logoBitmap`
  / `logoTile`), **68dp**, centred in the header (size law stands
  over the preview's 58px and the real app's avatar — D-11).
- **Bare on the flat ground:** no halo, no glow, no ring, no
  disc, no tile behind it, no shadow, no elevation — nothing
  around the image at all.
- **The one animation is the hue-cycle ON THE IMAGE ITSELF**
  (`tickChrome()` logoPhase + `NovaUi.hueCycleFilter`, −25°…+50°)
  while she works; at rest the image is unfiltered. A colour
  change is not 3D treatment; it stays because the logo law says
  it stays.
- Tap → her page as an overlay (J6), matching the real app's
  avatar-tap-opens-identity behaviour family.
- The same form holds wherever the mark appears (her page
  header, call centre, login gate mark): image + hue-cycle only.

If the owner wants the hue-cycle gone too, that is a one-line
strike he can order — this build does NOT remove it unruled, and
the build report names it as the face's one surviving animation.

---

## 7. Rulings needed — owner decides; defaults build if unruled

Each ruling lists the two readings and the prep lane's
recommendation. **If a ruling is still open at freeze, the build
ships the recommended reading and the report names it as
built-on-default.**

- **R-1 — Header call element.** (a) Keep the vc62 survivor:
  bare bright-blue glyph (owner's G8 order + vc62 Amendment 2).
  (b) Reference form: ink glyph inside a thin-outlined pill
  (phone only — Nova has no gift function; a dead gift icon
  would be costume, not behaviour). **Recommend (b):** the
  19:40/19:41 law ("straight reference, element by element, same
  color") is newer than G8 and explicitly element-level; (a)
  survives only if the owner re-states it against this spec.
- **R-2 — Identity cards' flat form.** (a) Strict reference: flat
  `surface` fill, ink text (H-1 as written). (b) Flat SOLID
  `#2979FF` fill, white text — keeps her page's one colour
  moment while staying zero-3D. **Recommend (a).**
- **R-3 — Composer placeholder.** (a) "Message Nova" (approved
  preview). (b) "Message" (real app). **Recommend (a)** — her
  name is the one Nova substitution the owner approved in the
  face previews themselves.
- **R-4 — Her-message actions row.** (a) Keep Copy/Share/Reply
  as a standing muted row (preview + vc62). (b) Remove the row;
  actions move behind long-press (closer to the real app's
  behaviour family, but a behaviour change with function risk).
  **Recommend (a).**
- **R-5 — Inactive tab glyph style.** (a) Filled glyphs, tinted
  (vc62). (b) Outline glyphs for inactive, filled for active
  (real app). **Recommend (b)** with the C-7 fallback: any tab
  whose outline asset can't be drawn in the line-icon style
  keeps the tint and is named.
- **R-6 — The accent system.** (a) Keep logo-blue buttons/
  toggles + violet working accents on non-chat surfaces.
  (b) Reference monochrome: primaries + toggle-ON = ink; violet
  retired from the UI; `accent()` survives only as the
  text-link blue. **Recommend (b)** — "same color light and
  dark" leaves no room for a second accent family; links keep
  blue because the tappable affordance is functional (G23).
- **R-7 — Dark reference.** (a) The approved preview's dark
  CSS governs dark (no real-app dark reference exists).
  (b) Owner supplies a real reference dark screenshot before the
  build; it supersedes. **Recommend (a) now**, (b) whenever
  supplied — including mid-build, as a fence correction.
- **R-8 — Send button.** (a) Keep the `#2979FF` filled circle
  (vc62). (b) Ink circle. The reference cannot settle it (the
  shot's field is empty; mic showing). **Recommend (a)** — it
  pairs with his bubble as the face's one blue.

---

## 8. vc62's nine named divergences — disposition under this build

| # | vc62 divergence | Disposition |
|---|---|---|
| 1 | Call glyph bright-blue vs render's dark | **Closed by R-1** (recommend: ink-in-pill; the survivor law is put to the owner explicitly, not silently carried a third build) |
| 2 | Her bubble exists (vs older his-only reading) | Settled — and the real app confirms it (its assistant wears the grey bubble). No work |
| 3 | Logo 68dp vs render ~58px | Settled by size law → §6. No work |
| 4 | Thread bottom gap 8dp (J1) vs ~10px | Keep 8dp — J1's settle gap is mechanism, not styling. Named, no work |
| 5 | Tab-bar ground = `bg()`; preview `--navbg #F6F6F4` not adopted | **Closed by the real app** (D-6): sampled tab strip = page ground. vc62 was right; no work |
| 6 | Weight-500 text renders at Android 400 | Carried, named — no shippable reference font exists (D-10). No work possible |
| 7 | Message rhythm ≈18dp vs spec 26px | **Fixed by C-4** (26dp at the bubble blocks) |
| 8 | `surface()` blue-black on non-face cards + in-thread badges | **Fixed by T-3** — the centre of this build |
| 9 | Monitor auto-open order disabled in code | NOT a UI-look item (behaviour/function, observed in vc62). Out of this build's scope; stays named for whichever build owns the link behaviour |

---

## 9. Gate plan

### 9.1 Fixtures (extend the parity battery; baseline 1,348 PASS)

New/changed checks, in the existing fixture style (ThemeFixture
extensions + a new UiFlatFixture), each pinning a §5 row:

- **Token pins:** every §2 value, light AND dark, asserted
  numerically — including `surface()` dark == `#2D2D2D` and
  `surface()` dark != `#0B1428` (regression tripwire),
  `herBubble()`/`composerFill()` light == `#E9EAEC`.
- **Call-site strikes (source assertions, vc62 style):**
  `herGradient(` — zero call sites outside its definition;
  `accentDeep()` — zero UI call sites; `accent()` call sites ⊆
  the report's allowed set (link sites + named survivors);
  `ic_set_spark` — zero hits tree-wide; `serifText(` — zero
  call sites; composer `+` site carries NO circle/rounded
  background; call-glyph site tint == ink token (if R-1(b)
  builds) and its pill stroke == `hairline` at 1.5dp;
  identity-card site background == `rounded(surface, 20,
  hairline)` family.
- **Elevation census:** a fixture greps `elevation = NovaUi.dp(`
  across `project/src` and asserts the remaining hit list ==
  the report's named list (target: the six struck chrome sites
  — NovaMainActivity L717 back disc, NovaScreens L339
  panelBack, L1204 + L2029 Monitor pills, L1978 monBack,
  NovaCall L1016/L1044 — all at 0 or gone; any other hit must
  be individually named in the report).
- **Motion mechanism (N4-style):** drawer / her page / Monitor
  overlay close paths invoke the same animator entry as open
  (H-6) — mechanism pinned, feel left to the eyeball.
- **Glyph assets (if R-5(b) builds):** tab render pins
  filled-asset-when-active / outline-asset-when-inactive per
  tab; any tint-fallback tab named.
- **Unchanged fences:** bridge census 161/161; link layer
  byte-identical (this build touches no link file); J1–J4,
  J6, J7 fixtures pass unmodified. Gate-expectation
  corrections, if any, are pre-freeze only, each listed with
  its reason and the owner's 19:40–19:41 orders as sign-off
  (gate-expectation fence).

### 9.2 Independent greps (panel-style strike verification)

Run on the frozen tree by a seat that did not write the code,
results quoted in the build report:

- `GradientDrawable` constructions reachable from UI files —
  enumerated whitelist: NovaUi helper definitions
  (defined-but-uncalled per C5) + solid `rounded`/`circle`
  helpers. `herGradient` must not appear on the reachable list.
- `RadialGradient` / `SweepGradient` — only inside NovaUi's
  halo/logo helper definitions, with zero call sites.
- `elevation` — full hit list printed; every hit is either 0
  or named in the report with its reason.
- `glass` / `aurora` / `halo` callables — zero call sites
  (definitions may stand).

### 9.3 Device eyeball protocol (the deciding gate)

Owner installs on the A16 and compares, per group, against
**light.png / dark.png AND the real reference screenshot** (light)
side-by-side. Verdict per group; the face is FIXED only when
every group passes; a failed group is PARTIAL, named, with the
element cited.

1. **Header** — menu circle, logo bare (tilt the phone: no
   shadow, no glow at any angle), call element per R-1.
2. **Thread** — her grey against the reference's grey (D-1), his blue,
   26dp rhythm, actions row, thinking/steps chrome.
3. **Composer cluster** — bare `+` (C-3), pill grey = bubble
   grey, picker row, mic/send swap, growth + keyboard lift.
4. **Tabs** — ground = page ground, glyph style per R-5, no
   labels, no container.
5. **Drawer** — slides over the live chat; **closes
   animated** (H-6); scrim feel.
6. **Her page** — identity cards FLAT (H-1: no gradient at any
   angle), pill, overlay dismiss to the exact page beneath.
7. **Monitor** — stream full-bleed; chrome pills flat against
   the moving picture (H-3/H-4).
8. **Pages** — Settings + Memory + Goals/Ideas/Library in
   BOTH themes: dark cards read as the `#2D2D2D` family, NOT
   blue-black (T-3 — the single most visible check in this
   build); buttons/toggles per R-6; no violet anywhere.
9. **Sheets + dialogs** — picker, attach, step detail rise
   flat; step-box buttons per P-2/P-3.
10. **Call** — overlay, flat control pills, hangup red.
11. **Dark pass** — groups 1–10 repeated in dark against
    dark.png (R-7: preview governs dark).

---

*Prep lane deliverable — no Nova source was edited. Base:
frozen vc62 tree + BUILD-REPORT-NOVA-LOOK-FIX5.md; references:
4689_0_xafz.jpg (reference app, light) + nova-muse-face/
(index.html values, light.png, dark.png). All current-state
claims are grep- or read-verified against the frozen tree;
sampled colours are marked (sampled); derived values are
marked (derived).*
