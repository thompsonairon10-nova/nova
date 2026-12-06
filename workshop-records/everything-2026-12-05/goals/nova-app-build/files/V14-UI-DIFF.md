# V14 UI DIFF — Nova v14.0.0's furniture vs the current shipped face (v15.2.6)

**Task:** INTAKE + UI DIFF, owner order 2026-11-16 22:15 EST (supersedes the
struck v15.2.0 task). The owner uploaded the correct reference APK and ruled:
this build's UI is how Nova should look — "everything, all the tabs and
icons" — scope = the FURNITURE only (tabs, icons, layout, look, how the
insides present themselves); the framework/machinery stays the current
build's. Analysis only; no Nova source was edited.

## Sources and verification

- **Reference APK (ground truth):** `~/workspace/user/files/Nova-v14.0.0_3_2o3i.apk`
  — re-verified in this lane: 7,953,217 B, MD5
  `2030600892dd0323fc4cba325d7eee8c`, SHA-256
  `051309317605fa1fbb7a1f314ee752261e205252a14c43ebb0db83a2167220c8`
  (matches the parent's verification). Package `com.nova.agent`, vc47 /
  14.0.0. Extracted to scratch; the inventory below is taken from the APK
  itself.
- **What surface the APK presents:** v14.0.0 is the WebView build. The APK
  carries exactly one face: `assets/index.html` (18,765 lines; base `<style>`
  at lines 7–574) + `assets/panel-ui.css` + `assets/panel-ui.js`, presented
  in a WebView. There are no native layouts/drawables in the APK beyond the
  launcher icon and two XML service descriptors. panel-ui.css loads AFTER
  the base style, so where they collide at equal specificity the panel
  sheet wins — the shipped face is the composite of the two sheets, and
  the inventory describes that composite.
- **Source lane check:** no surviving on-disk lane ships a file matching
  the uploaded APK's hash. `~/workspace/nova-v14-display/` ships
  v14.2.0 (MD5 `519d39bc6c757c080396a81fc4932cf2` — a different, later
  build). The vc47 lane itself does not survive (the 2026-11-16 storage
  sweep is the likely cause). The APK is therefore the sole ground truth,
  as the task anticipated.
- **Trash check:** the 2026-11-15 UI package (which contained a copy of
  the v14 WebView face) was not located in `~/.local/share/Trash/hatch/`
  with targeted probes. It is not needed: the APK carries the complete
  face itself.
- **Current side:** v15.2.6 (the "UI" build) — tree
  `~/workspace/nova-ui-build/`, records `BUILD-REPORT-UI.md` and
  `UI-BUILD-SPEC.md` in this folder, plus first-hand checks of the shipped
  tab drawables (`project/res/drawable/ic_tab_*`).
- **Tonight's law (for Part 3):** the reference app of record — owner
  screenshots `4689_0_xafz.jpg`, `4700_1_k5ec.jpg`, `4702_2_iemv.jpg`,
  `4708_1_h4of.jpg`, `4706_2_canz.jpg` — and the orders they carried:
  flat, no 3D/glass/gradient/elevation, the reference's exact colours light and
  dark, the reference's behaviour, the dock rules (keyboard up → tab row hidden,
  composer flush; down → tight stack), the her-page structure ruling, the
  Monitor-bubble ruling, dots removed, real thinking in the box, the R-1
  call-pill ruling, NO MODEL LINES.

---

## Part 1 — v14.0.0's UI, inventoried from the APK

### 1.1 Form factor

A single WebView page. Fixed floating header over a full-bleed transcript;
footer (composer) and tab bar in flow at the bottom; a left drawer; a
full-page "her page" sheet; a full-screen work panel and a full-screen
Monitor screen as overlays. System font stack
(`-apple-system, "Segoe UI", Roboto, Arial`). A PIN lock screen
(`#lockscreen`: "N" avatar disc, "Nova is locked", numeric PIN field)
gates the face.

### 1.2 Tabs — set, icons, labels

Exactly **four tabs** (`TABS=['chat','ideas','goals','library']`; a saved
order from an older build is kept, minus the removed Feed tab). The tab
bar shows **icons only — no text labels** (labels exist in `TAB_META`
for the drawer). Icons are 26px, stroke 1.8, round caps:

| Tab | Glyph | Style |
|---|---|---|
| Chat | Speech bubble (path `M21 11.5a8.38…`) | Outline; **fills** white (dark) / `#16181D` (light) when active |
| Ideas | Light bulb (`M12 2a7 7 0 0 0-3.6 13.3…`, base lines at y18/y22) | Outline |
| Goals | Rounded square (rx4) with a check (`m8.2 12.4 2.6 2.6 5.2-6.2`) | Outline |
| Library | Cluster of filled shapes — circle + rounded rect + triangle + diamond | **Filled** (`fill=currentColor`) in both states |

Active state: the tab's colour goes `#8E8E93` → white (dark) / `#16181D`
(light); only the Chat glyph additionally fills. The bar itself: black
ground (dark) / white (light) in the base sheet — but panel-ui.css
overrides it to translucent space-navy `rgba(4,6,15,.92)` in **both**
modes (see §1.9). Tabs are reorderable: long-press (550 ms) a drawer row
enters reorder mode (tap-target or drag). There is **no Her tab** — her
page opens by tapping the floating logo (§1.4).

### 1.3 Header

Floating, transparent, `pointer-events:none` except its two controls;
message text scrolls underneath behind a fade scrim (`#hdr-scrim`:
solid ground colour across the header height, fading to transparent).

- **Left:** the menu (burger) button — a **filled `#26262B` circle**,
  42px, holding a two-line glyph (two horizontal strokes). Light:
  `#ECEEF2` fill, ink glyph.
- **Centre-left:** an `h1` text title "Nova" (19px, 700) — **hidden on
  the Chat tab** (`body.tab-chat header h1{visibility:hidden}`), visible
  on the other tabs.
- **Right:** `#callpill` — one **filled pill** (`#26262B`; light
  `#ECEEF2`), 42px tall, holding two bare glyph buttons: a phone glyph
  (aria "Talk to Nova (voice input)") and a "…" chat-menu glyph.
- **Centre (chat only):** the floating logo (§1.4) occupies the middle;
  the transcript's top padding (`--hdrH + --logoH + --ovH + 22px`) keeps
  the first message below the stack.

### 1.4 The logo element

`#nova-logo`: the owner's N mark (`nova-n-top.png`, 512×420, transparent),
fixed top-centre, width 34vw capped at 150px, shown on the Chat tab only.
While Nova works, the image **hue-cycles** (`ovHue` 3.5 s) — and the
keyframe carries a **`drop-shadow` glow** (`rgba(80,150,255,.6)`). In the
light theme the mark sits on a **black rounded-rectangle chip**
(`background:#000; border-radius:18px; padding:8px 10px`). Tapping it
opens her page (§1.8). Launcher icon: a standard adaptive icon
(foreground artwork + themed background).

### 1.5 Composer and dock

Footer (in flow, directly above the tab bar) holds one pill:

- **Pill:** `#26262B` (dark) / `#E9EBEF` (light), radius 999, padding 5px.
- **`+` button:** a bare text "+" glyph, 27px, light weight, no circle,
  no ring.
- **Model button — INSIDE the pill:** `#modelbtn`, a translucent grey
  sub-pill (`rgba(127,127,127,.16)`, radius 999, 12px text, max-width
  110px) showing the **current model's name** + a chevron.
- **Input:** transparent, 16px, placeholder **"Message Nova…"**.
- **Mic:** bare glyph button, 21px, no container.
- **Send:** a **filled `#0A84FF` circle**, 42px, white up-arrow.
- Above the footer, transient furniture: a reply chip (quoted-reply
  preview with ✕) and a quickbar of suggestion **chips** (`#1C1C1E`,
  hairline border, radius 999). A floating **"new messages" pill**
  (radius 999, `#26262B`, **with a drop shadow** `0 8px 24px
  rgba(0,0,0,.5)`) centres over the chat's bottom edge.
- **Keyboard behaviour:** the footer + tab bar are in normal flow; no
  rule hides the tab bar or re-anchors the composer when the keyboard
  opens (the WebView viewport shrinks; both bars stay stacked below the
  composer).

### 1.6 Messages

**No bubbles on either side** (the v13.4 "bubbles OFF" state, owner
2026-11-14 13:49, restated and enforced by panel-ui.css §2):

- **His messages:** plain text rows, no background/border/radius,
  full-width under the panel sheet (base sheet: right-aligned column,
  max-width 82%). Ink: pale blue **`#C9DBF6`** on the space ground.
- **Her messages:** plain text rows (`.nova-card` flattened to
  transparent, no padding), ink **`#E8F1FF`**. Her name label is not
  rendered (`.nova .name{display:none}`).
- Rows: 16px text, line-height 1.5, 16px side padding, 16px between
  messages; the transcript is full-bleed edge-to-edge and scrolls under
  the floating header/logo.
- **Per-message furniture:** a tools row (`.msg-tools`), reaction chips
  and a reaction palette on `#26262B` chips, in-chat option rows
  (`.opt-row`, tappable option cards), attachment chips, image "shots"
  (radius 12, hairline border).
- **Thinking (in-chat):** `.nova-think`, the first child of her message
  block — a muted fold row: header "Thinking"-style label at 13px
  `#9AA0AD`, body 13.5px beneath, separated by a hairline bottom border
  (`#26262B`); folds shut by class. (Light: `#6B7280` text, `#DFE3EA`
  hairline — before the panel sheet re-tones it, §1.9.)
- **Working indicator (in-chat):** `.nova-dots` — **three animated
  dots** (7px, `#9AA0AD`, pulsing 1.2 s), plain in the transcript: no
  background, border, radius or shadow on the element. While work runs
  the chat also **dims** (`#work-dim`, 45% black).

### 1.7 The work panel (the space panel — v14's work surface)

Steps do **not** render in the thread. Work presents on `#nova-panel`,
a full-screen overlay built by panel-ui.js (the v13.2 steps-overlay DOM
was removed as clutter; its feed functions drive this panel):

- **Ground:** the **space theme** — three radial nebula gradients
  (violet `rgba(109,72,220,…)`, blue `rgba(38,110,230,…)`, deep violet)
  over a near-black navy ramp (`#060A18 → #04060F → #03040A`).
- **Logo:** his uploaded picture (`nova-space-logo.png`, 1254×1254,
  background kept) at ~37vw, its edges **melted into the ground by a
  radial mask**; while she works it carries a **soft glow**
  (`box-shadow` in ice/violet), settling back at rest.
- **Status row:** a **pulsing teal dot** (`#5EEAD4`, glow shadow,
  1.6 s pulse) + status text (16.5px, 600) + a ✕ close button.
- **Thinking:** a plain **dropdown row** — ice-blue label "Thinking"
  (`#8FC9F5`) + chevron; the open text sits beneath, unboxed, 15.5px
  soft ink. No bubble, no frame (owner 2026-11-14 18:05).
- **Steps:** plain rows — a 40px **icon tile** (translucent
  `rgba(20,28,52,.85)`, ice hairline border, radius 11) with a
  **spinning progress ring** around the live step's tile; step title
  15.5px/600 bright ink, detail 13px muted beneath, elapsed time
  right-aligned; queued steps at 48% opacity; failed steps in soft red.
- **Diff card:** inside a step — translucent card (`rgba(13,18,38,.92)`,
  hairline border, radius 14), mono filename + counts, and each diff
  line as a **pill** (radius 999) tinted green/red with syntax colours.
- **Terminal card:** near-black `#04060C`, radius 14, mono 12.5px,
  command line in ice blue.
- A legacy split-view work panel (`#workpanel`, white, right 60%) exists
  in CSS only — no DOM in the shipped page; the space panel supersedes
  it. Noted so nobody inventories it as live furniture.

### 1.8 Drawer and her page

**Drawer** (burger): slides in from the left over a 40% scrim
(translateX, .25 s), width 84% (max 340px), black ground (light: white).

- Title: her name at **30px/700**.
- **TABS section:** one row per tab (26px icon + name) — **names are
  hidden at rest** and reveal beside the icon on press-and-hold (~240 ms)
  or hover; selected row fills `#26262B`. User spaces follow (custom
  icon or the Library glyph, 📌 if pinned).
- **"Create a space"** button (plus-in-square glyph) + explanatory text.
- **SIDE CHATS section:** one row per side chat (same hidden-name idiom).
- **Bottom row:** Settings gear in a circle button, a **Search pill**
  (magnifier + "Search"), and a compose (new chat) circle button.

**Her page** (`#view-chats`): a **full-page sheet that rises from the
bottom** (translateY 103% → 0, .34 s) when the logo is tapped; ground
`#05070F` (blue-black). It is also the chats list page.

- **Header:** her logo image (44px) + name (19px/700) + a **live status
  line** — `herStatus()` returns **"is working" / "is connecting" /
  "is ready"**.
- **Pill:** exactly two views — **Monitor** (monitor glyph) and
  **Identity** (heart glyph) — as **translucent glass pills**
  (`rgba(255,255,255,.04)` fill, `rgba(255,255,255,.14)` border,
  radius 999); the active pill is **blue-tinted**
  (`rgba(120,170,255,.18)` fill, blue border).
- **Identity pane:** cards ON the page — a name card ("Her name and
  character" + an Edit expander that opens inline name editing), a
  **SOUL card** and a **MEMORY card**, each headed with an amber
  **"ACCESS WITH CARE" tag** (`#FFB454` text, amber outline, radius 6);
  SOUL opens an inline textarea editor; the MEMORY card hosts the full
  memory surface inline on the page.
- **Chats list:** rows on the same page — translucent glass rows
  (`rgba(255,255,255,.04)`, hairline border, radius 14): 26px icon,
  title 16px/600, status line 13px, time 12px. Tapping a chat opens it
  full-page (the chat view rises too).

### 1.9 Monitor (v14)

- **Monitor pane** (her page): presence + link state + the **sessions
  library rendered on the pane** (session rows; tapping one opens the
  screen).
- **Screen** (`#nova-screen`): full-screen black overlay; the PC frame
  letterboxed (`object-fit:contain`); an exit circle top-left
  (dark-glass, blue hairline border).
- **Status bubble** (`#mons-status`): a dark-glass pill
  (`rgba(8,11,20,.72)`) centred near the bottom showing **status notes**
  — connection states and action confirmations alike (e.g. "Sent to
  your PC's screen.", "The connection dropped — nothing was typed.").
  It is positioned furniture, not a fading transient.
- **Control pill** (`#mons-pill`): Take over / Copy / Paste in a
  dark-glass pill with a **blue border** (`rgba(140,170,255,.4)`);
  buttons translucent blue (`rgba(64,100,190,.25)`); the driving state
  fills **`#0A84FF`**. A paste card (dark glass, radius ~14) appears
  above the pill for typing into the PC.

### 1.10 Pages and furniture (Ideas, Goals, Library, Settings, Connectors)

Views scroll under the floating header (top padding `--hdrH + 18px`),
`h2` 20px titles, muted 13px subs.

- **Cards:** `#1C1C1E` fill, `#26262B` border, radius 14, 14px padding.
  **Rows:** same fill/border, radius 12. **Tiles:** 2-column grid,
  radius 14, centred, 26px icon over a 14px label.
- **Primary buttons:** filled **`#0A84FF`** pills, white 700 text
  (`.abtn`, `.setbtn`); secondary = `#1C1C1E` pills; danger = dark red
  fill. **Back buttons are `#0A84FF` text.** Checkbox accent `#0A84FF`.
- **Settings:** `.setrow` cards (as rows above), `.setin` inputs
  (`#1C1C1E`, radius 10), `.setlab` muted labels; the identity page
  carries a "Save name & character" primary button.
- **Connectors:** a pill **search field** (`#26262B`, radius 999); a
  **segmented control** — track `#26262B` radius 999, the ON segment a
  `#3A3A3C` pill with white text; connector cards radius 16 with 40px
  icon tiles (radius 11, `#26262B`); row action text in `#0A84FF`.
- **Light theme (base sheet):** ground `#F4F5F7`, ink `#16181D`, cards/
  rows white with `#DFE3EA` borders, composer `#E9EBEF`, tab bar/footer/
  header white, muted `#5B6270`, small text `#7A8194`, her name in
  violet `#5A48D7` where shown.
- **The light composite (panel sheet):** panel-ui.css deliberately
  re-tones the chat-adjacent surfaces under `body.light` "so the light
  appearance cannot resurrect the bubbles": the **body ground, chat,
  tab bar and footer take the space theme in light mode too** (dark
  navy), bubbles stay flat, thinking takes the space hairlines. Non-chat
  pages (cards, settings, connectors) keep the base light ramp above.
  Net: v14's light mode is a **light-pages / dark-chat hybrid**. (Exact
  per-element compositing is a cascade outcome; a device eyeball would
  be needed to certify any single pixel.)

### 1.11 Treatments summary (v14)

Present: nebula **gradients** (panel + chat ground), **glow** (working
logo, panel logo, status dot), glass **translucency** (her pills, chat
rows, Monitor chrome, diff cards), **shadows** (new-messages pill,
steps-overlay legacy CSS), a spinning ring, hue-cycle animation.
Absent: bubbles (both sides), text labels on the tab bar, elevation on
cards/rows (they use hairline borders instead).

---

## Part 2 — Element-by-element diff: v14.0.0 vs v15.2.6 (current shipped)

"Current" = v15.2.6 as frozen and reported in `BUILD-REPORT-UI.md`.
Counts: **15 SAME / 41 DIFFERENT** across the 56 elements compared.
(The launcher icon was not compared — no current-side evidence in the
records used — and is excluded from the counts.)

### Tabs & navigation

| # | Element | v14.0.0 | v15.2.6 | Verdict |
|---|---|---|---|---|
| 1 | Tab set | 4 tabs: Chat, Ideas, Goals, Library. Her page via logo tap | 5 tabs: Chat, Ideas, Goals, Library, **Her** | DIFFERENT |
| 2 | Tab labels | Icons only, no text labels | Icons only, no text labels | SAME |
| 3 | Chat glyph artwork | Speech-bubble outline path `M21 11.5a8.38…` | Identical path data (`ic_tab_chat_outline.xml`) | SAME |
| 4 | Ideas glyph artwork | Bulb, 7-radius bowl, base lines y18/y22 | Redrawn bulb (6.5-radius bowl, base lines y18/y21), same design | DIFFERENT (redraw) |
| 5 | Goals glyph artwork | Rounded square + check | **Target** (concentric circles + centre dot) | DIFFERENT |
| 6 | Library glyph artwork | Filled shapes cluster (circle/rect/triangle/diamond) | **Book** glyph (outline/filled pair) | DIFFERENT |
| 7 | Her glyph / access | None — logo tap opens her page | Person glyph as the 5th tab | DIFFERENT |
| 8 | Tab active state | Colour change only (grey → white/ink); only Chat fills | Every tab swaps outline → **filled** drawable; ink/grey tints | DIFFERENT |
| 9 | Tab bar ground | Space-navy translucent `rgba(4,6,15,.92)` in both modes (base: black/white) | Page ground `bg()` — white / `#1E1E1E`, flat | DIFFERENT |
| 10 | Tab reorder | Long-press (550 ms) a drawer row → tap-target/drag in the drawer | 550 ms hold → reorder dialog | SAME (function; surface differs) |

### Header & logo

| # | Element | v14.0.0 | v15.2.6 | Verdict |
|---|---|---|---|---|
| 11 | Menu button | Filled `#26262B` circle 42px, two-line glyph | 40dp circle, 1.5dp hairline **outline**, two-line glyph in ink | DIFFERENT |
| 12 | Header title | "Nova" text `h1`, visible on non-chat tabs, hidden on Chat | No text title; the logo sits in the header | DIFFERENT |
| 13 | Centre mark | Floating N image **over** the chat, 34vw ≤150px, top-centre | 68dp logo **inside** the header bar's centre, in flow | DIFFERENT |
| 14 | Logo working signal | Hue-cycle **with drop-shadow glow**; panel logo glows too | Hue-cycle on the image only; **no glow** | DIFFERENT |
| 15 | Header-right element | Filled pill (`#26262B` / `#ECEEF2`) holding phone glyph + "…" menu | Thin-**outlined** pill, surface interior, ink phone glyph (R-1 ruled) | DIFFERENT |
| 16 | Header form | Floating overlay; thread scrolls under behind a fade scrim | Floating over the thread (G7) | SAME |

### Composer & dock

| # | Element | v14.0.0 | v15.2.6 | Verdict |
|---|---|---|---|---|
| 17 | Composer pill fill | `#26262B` dark / `#E9EBEF` light, radius 999 | `#2D2D2D` dark / `#E9EAEC` light, radius 29dp | DIFFERENT (one-step values) |
| 18 | `+` button | Bare text glyph, no circle | Bare ink glyph, no circle | SAME |
| 19 | Model picker | **Inside** the pill: grey sub-pill with the model's **name** + chevron | Bare text row **above** the composer: "Local ▾", muted | DIFFERENT |
| 20 | Mic | Bare glyph in the bar, 21px | Bare glyph in the bar, muted 22dp | SAME |
| 21 | Send button | `#0A84FF` circle, white ↑ | `#2979FF` circle, white ↑ | DIFFERENT (shade) |
| 22 | Placeholder | "Message Nova…" | "Message Nova" | SAME |
| 23 | Keyboard-up dock | Tab bar stays under the composer; no hide/flush rule | Tab row **hidden**, composer **flush** on the keyboard (K-4) | DIFFERENT |

### Messages & working presentation

| # | Element | v14.0.0 | v15.2.6 | Verdict |
|---|---|---|---|---|
| 24 | Her messages | **No bubble** — plain text rows, ink `#E8F1FF` on space ground | Flat grey **bubble** `#E9EAEC` / `#2D2D2D`, radius 22dp | DIFFERENT |
| 25 | His messages | **No bubble** — plain text rows, pale-blue ink `#C9DBF6` | Solid **`#2979FF` bubble**, white text, radius 22dp | DIFFERENT |
| 26 | Message actions | Tools row + reaction chips/palette on `#26262B` chips | Copy/Share/Reply muted text row below her bubble; reaction badge as its own row below his bubble | DIFFERENT |
| 27 | Thinking in chat | Muted 13px fold row inside her block, hairline under; grey text | "Thinking" box: bare header + chevron, real reasoning as body (local route: header only) | DIFFERENT |
| 28 | Working signal in chat | **Three animated dots**, plain in the thread; chat dims | Thinking box is the signal; **dots removed**; no dim | DIFFERENT |
| 29 | Steps presentation | **Separate full-screen space panel**; steps never in the thread | Steps **in the thread** (step boxes with line icons) | DIFFERENT |
| 30 | Jump-to-latest pill | Floating pill **with drop shadow** | Flat pill, elevation 0 | DIFFERENT |
| 31 | Work panel surface | Space panel exists (nebula ground, melted logo, glow, tiles, diff pills) | No equivalent surface; terminal/diff live inside in-thread step boxes, monochrome | DIFFERENT |

### Drawer

| # | Element | v14.0.0 | v15.2.6 | Verdict |
|---|---|---|---|---|
| 32 | Drawer mechanism | Slides over from left, scrim, dismiss | Slides over from left, scrim, dismiss | SAME |
| 33 | Drawer ground/width | 84% (max 340px), black / white | ≈86%, `bg()` | SAME (2% width differs) |
| 34 | Drawer head | Her name at 30px/700 + "TABS" section + reorder hint text | Chats-panel layout: TABS rows, spaces, side chats, bottom row | DIFFERENT |
| 35 | Drawer row labels | Names **hidden at rest**, reveal on hold/hover | Rows show icon/title/status/time at rest | DIFFERENT |
| 36 | Drawer bottom row | Gear circle / Search pill / compose circle | Gear / Search pill / pencil | SAME |

### Her page

| # | Element | v14.0.0 | v15.2.6 | Verdict |
|---|---|---|---|---|
| 37 | Page form | **Full-page sheet rising from the bottom** | Overlay over the current page; dismiss returns to the exact page beneath | DIFFERENT |
| 38 | Page ground | `#05070F` blue-black | `bg()` — white / `#1E1E1E` | DIFFERENT |
| 39 | Status line | "is working" / "is connecting" / **"is ready"** | "is working" / "is connecting" / blank ("is ready" struck) | DIFFERENT |
| 40 | Monitor/Identity pill | Two **glass** pills, icons only, **blue-tinted** active state | Two-view flat pill (Monitor / Identity), hairline form | DIFFERENT |
| 41 | Identity surface | Name card + SOUL + MEMORY cards **with editors and the memory surface inline on the page**; amber ACCESS WITH CARE tags | Name, ONE flat Edit button, SOUL + MEMORY cards as **doors**; nothing else on the surface | DIFFERENT |
| 42 | Chats list placement | **On her page** (glass rows: icon/title/status/time) | In the **drawer**; her page's Monitor pane has a Sessions door instead | DIFFERENT |

### Monitor

| # | Element | v14.0.0 | v15.2.6 | Verdict |
|---|---|---|---|---|
| 43 | Screen form | Full-screen black overlay, frame letterboxed, exit circle | Stream full-bleed overlay, flat chrome | SAME (in kind) |
| 44 | Monitor chrome | Dark-**glass** pill, blue border, translucent-blue buttons, driving = `#0A84FF` | Flat hairline pill on surface tokens, elevation 0 | DIFFERENT |
| 45 | Monitor status bubble | Dark-glass pill showing **status notes** (connection + action confirmations), persistent position | **Connection state only** (Connected / Reconnecting / Disconnected), appears then **fades** (MON-1) | DIFFERENT |
| 46 | Sessions library | Rendered **on the Monitor pane** | Behind a "Sessions" door row → Monitor page | DIFFERENT |

### Pages, furniture, themes

| # | Element | v14.0.0 | v15.2.6 | Verdict |
|---|---|---|---|---|
| 47 | Card/row fill + border | `#1C1C1E` + `#26262B` border, r14/r12, on black ground | White / `#2D2D2D` surface + hairline, on white / `#1E1E1E` | DIFFERENT |
| 48 | Page ground (non-chat) | `#000` dark / `#F4F5F7` light | `#FFFFFF` dark-side `#1E1E1E` | DIFFERENT |
| 49 | Primary buttons | **`#0A84FF` filled** pills everywhere; back = blue text; checkbox accent blue | **Ink** primaries; blue survives only as text-link colour | DIFFERENT |
| 50 | Connectors segmented | Track `#26262B`, ON = `#3A3A3C` pill, white text | Retained vc58 form (itself a named PARTIAL vs the reference's grey track — P-T2) | DIFFERENT |
| 51 | Settings rows | Card rows `#1C1C1E`, blue checkbox accent | Flat rows, shared ink toggle tint | DIFFERENT |
| 52 | Search field | Pill field `#26262B` r999 (Connectors); Search pill in drawer | Composer-fill pill r999 (P-6); Search pill in drawer | SAME (in kind) |
| 53 | Lock / login gate | PIN lock screen: "N" avatar disc, "Nova is locked", numeric field | Login gate: account rows, PIN dots, flat tokens | DIFFERENT |
| 54 | Dark ground (chat) | **Space nebula** over `#060A18→#03040A` navy ramp | Flat `#1E1E1E` | DIFFERENT |
| 55 | Light theme shape | **Hybrid**: light pages, space-dark chat/tab bar/footer | Uniform reference light ramp on every surface | DIFFERENT |
| 56 | Typeface / serif | System stack, all sans | System stack, all sans (serif struck) | SAME |

---

## Part 3 — Decision points: where v14's furniture disagrees with tonight's reference law

Listed neutrally, both sides described, nothing resolved here. "Tonight's
law" = the reference app of record and the orders of 2026-11-16
(17:29–20:48 EST). Where the owner has already ruled on the exact point
tonight, that is noted as fact. **[M]** = the point touches machinery
adjacency; everything unmarked is pure furniture.

- **DP-1 — Bubbles vs no bubbles** (elements 24, 25). *v14:* no bubbles
  on either side — plain text rows; his in pale blue `#C9DBF6`, hers in
  pale ink `#E8F1FF`, on the space ground. (This was itself an owner
  order of 2026-11-14 13:49.) *Tonight:* her flat grey bubble
  (`#E9EAEC`/`#2D2D2D`) and his solid `#2979FF` bubble, per the approved
  face spec and the sampled real app.
- **DP-2 — Space treatment vs flat** (elements 9, 14, 30, 31, 40, 44,
  54). *v14:* nebula gradients on the chat and panel grounds, a glowing
  logo (working state) and glowing status dot, glass translucency on
  her pills / chat rows / Monitor chrome / diff cards, a shadowed
  jump-to-latest pill, a spinning progress ring. *Tonight:* the NO 3D
  order (17:29) struck glass, gradients, aurora, shadows, elevation,
  depth, glow and halo with zero exceptions; the logo's hue-cycle alone
  survives, as colour change on the image.
- **DP-3 — Four tabs vs five** (elements 1, 7). *v14:* Chat, Ideas,
  Goals, Library; her page opens from the logo. *Current:* a fifth tab,
  Her (person glyph). Tonight's every-tab law was applied to the
  five-tab set; no order tonight addressed the tab count itself.
- **DP-4 — Tab glyph artwork** (elements 4, 5, 6). *v14:* Goals =
  rounded square + check; Library = filled shapes cluster; Ideas = bulb
  (7-radius form). *Current:* Goals = target; Library = book; Ideas =
  redrawn bulb. (Chat's glyph is byte-identical on both sides — no
  decision needed there.)
- **DP-5 — Tab active state** (element 8). *v14:* colour change only;
  only the Chat glyph fills. *Current:* every tab swaps an outline
  drawable for a filled one when active.
- **DP-6 — Keyboard dock** (element 23). *v14:* the tab bar stays
  stacked under the composer when the keyboard is up; no hide/flush
  behaviour. *Tonight:* the owner's own reference screenshots settle it —
  keyboard up → tab row hidden, composer flush on the keyboard;
  keyboard down → tight stack (ordered 20:31, "Build that now" 20:32;
  shipped as K-4).
- **DP-7 — Model picker** (element 19). *v14:* inside the composer
  pill, a grey sub-pill naming the current model + chevron. *Current:*
  a bare muted text row above the composer ("Local ▾") — the J2 form,
  itself the product of an owner screenshot complaint against the
  picker bubble in vc61.
- **DP-8 — The blue** (elements 21, 49). *v14:* `#0A84FF` is the
  app-wide primary — filled buttons, send circle, back-button text,
  checkbox accent, connector actions. *Tonight:* primaries are ink;
  blue survives only as the text-link colour; the send circle keeps a
  blue, but `#2979FF` (R-8), not `#0A84FF`.
- **DP-9 — Where steps live [M]** (elements 29, 31). *v14:* a separate
  full-screen work panel (space theme; §1.7) fed by the step feed;
  steps never appear in the thread; the panel also carries the Thinking
  dropdown. *Current:* steps render in the thread as step boxes; no
  separate work surface. Presentation-layer on both sides — the step
  feed machinery exists in each — but adopting either form means the
  other surface is built or retired.
- **DP-10 — The working signal** (elements 27, 28). *v14:* three
  animated dots, plain in the thread, plus a dimmed chat; thinking is a
  small muted fold row inside her message. *Tonight:* the dots are
  removed (order 20:40) — the Thinking box is the working signal, and
  per the owner's correction (20:41) it shows her actual thinking.
  The two builds' signal systems differ as systems, not just in parts.
- **DP-11 — Her page form** (element 37). *v14:* a full-page sheet
  rising from the bottom, covering the app. *Tonight:* the side-panel
  law (17:32) — panels and her page slide **over** the current page and
  dismiss back to it; the full-page-rise design was superseded by that
  law, and the current her page is an overlay.
- **DP-12 — Her page contents** (elements 41, 42). *v14:* the Identity
  pane carries its editors and the full memory surface inline, under
  amber ACCESS WITH CARE tags; the chats list lives on the same page.
  *Tonight:* ruled at 20:47–20:48 on the owner's own device evidence —
  the surface carries name, ONE Edit button, and the SOUL + MEMORY
  cards as doors, nothing else; the chats list lives in the drawer.
- **DP-13 — "is ready"** (element 39). *v14:* the status line's resting
  text is "is ready". *Tonight:* struck by the owner in terms (20:47,
  "You see the ready it shouldn't show that"); the line is blank when
  no live state applies. A ruling exists; listed for completeness.
- **DP-14 — Monitor chrome and bubble; sessions placement** (elements
  44, 45, 46). *v14:* dark-glass control pill with a blue border and
  translucent-blue buttons; a status pill that shows notes of all
  kinds (connection and action confirmations), persistently placed;
  the sessions library rendered on the Monitor pane. *Tonight:*
  ruled at 20:44 — the bubble shows connection state only and fades
  away; chrome is flat hairline; the library sits behind a Sessions
  door (HER-1).
- **DP-15 — Drawer rows and head** (elements 34, 35). *v14:* her name
  at 30px over a TABS section; row names hidden at rest, revealing on
  hold/hover. *Current:* rows show icon/title/status/time at rest, per
  the 2026-11-14 chats-row law; no name-reveal idiom. No order tonight
  addressed drawer-row label visibility directly.
- **DP-16 — Header controls' fill** (elements 11, 15). *v14:* the menu
  button and the call pill are filled dark (`#26262B`) shapes.
  *Tonight:* hairline-outline forms — the call pill's form was ruled
  at 20:02 (R-1: ink glyph in a thin-outlined pill, like the real app),
  and the menu button ships as an outline circle per the reference.
- **DP-17 — Header title text** (element 12). *v14:* a "Nova" text
  title shows on non-chat tabs (hidden on Chat, where the logo sits).
  *Current:* no text title on any tab. The reference shows no
  text title; no order tonight named this element either way.
- **DP-18 — The centre mark** (element 13). *v14:* a large N (34vw,
  ≤150px) floating over the chat at top-centre. *Current:* a 68dp logo
  inside the header bar (the owner's 68dp logo law), after the owner
  flagged the logo rendering over message content as a defect tonight
  (20:24; fixed as K-1).
- **DP-19 — Light theme shape** (element 55). *v14:* a hybrid — light
  pages over a space-dark chat, tab bar and footer, in both modes the
  chat keeps the nebula ground. *Tonight:* "same color light and dark"
  (19:40) = the reference's exact light values in light, exact dark values in
  dark, uniformly on every surface.
- **DP-20 — The palette of record** (elements 17, 47, 48, 54).
  *v14:* a black-ground ramp — cards `#1C1C1E`, borders/composer
  `#26262B`, segmented ON `#3A3A3C` — with the space navy behind chat.
  *Current:* the reference's sampled ramp — ground white/`#1E1E1E`, surfaces
  white/`#2D2D2D`, bubble/composer `#E9EAEC`/`#2D2D2D`, hairlines
  `#E3E3DF`/`#3A3A3A`. Most single-element colour differences in
  Part 2 are this one disagreement wearing different clothes.
- **DP-21 — Connectors segmented control** (element 50). *v14:* dark
  track `#26262B`, ON segment `#3A3A3C`. *Tonight:* the reference's grey track
  governs; the current build itself carries this as a named PARTIAL
  (P-T2 — it kept a vc58 form), so neither shipped form is the reference's,
  and the two shipped forms differ from each other.
- **DP-22 — Message actions form** (element 26). *v14:* tools row plus
  reaction chips/palette on filled `#26262B` chips. *Current:* a muted
  Copy/Share/Reply text row (kept and reference-styled per R-4) and the
  reaction badge as its own row below his bubble (K-3a).
- **DP-23 — Login gate form [M]** (element 53). *v14:* a PIN lock
  screen ("N" disc, "Nova is locked", one numeric field) in front of
  the single face. *Current:* a login gate with per-account rows and
  PIN dots on flat tokens. The gate's furniture is the decision point;
  the multi-account machinery behind the current gate is machinery and
  out of this diff's scope.

**No decision needed** where the two references already agree: icons-only
tab bar (no labels), the bare `+`, the bare mic in the bar, the
"Message Nova" placeholder, the slide-over drawer mechanism and its
bottom row (gear / Search / compose), the floating header the thread
scrolls under, and an all-sans system typeface.

---

## Method note

Every v14 value above was read from the shipped APK's own sheets
(`index.html` base `<style>`, `panel-ui.css`, `panel-ui.js`, and the
static body HTML), not from any later description of v14. Where the two
sheets collide, the composite is described and the collision is named
(§1.9/§1.10). Exact on-device compositing of the light theme, and the
user-row alignment under the panel sheet's `.user{display:block}`
override, are cascade outcomes a device eyeball would be needed to
certify; both are flagged in place rather than asserted.
