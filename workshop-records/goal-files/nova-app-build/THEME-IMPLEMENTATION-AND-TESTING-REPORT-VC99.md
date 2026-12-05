# Theme Implementation and Testing Report — vc99 / Nova v15.5.12

Owner's required separate record for the premium themes build.
Spec of record: `NOVA-PREMIUM-THEMES-SPEC.md` (owner, 2026-11-19 13:59 EST).
Charter: `~/workspace/nova-vc99/STEERING.md`. Base: the vc98 frozen tree.
Frozen file of record: `~/workspace/Nova-v15.5.12.apk` — 44,078,523 B,
MD5 `5990ec1f9568b94ec74a6c99eaeecc7e`,
SHA-256 `b0a1302ecfb135428f9f4ec1bb76196e40532342c2843a9b0ab0bb6df0b46971`,
package `com.nova.agent`, versionCode 99, versionName 15.5.12,
minSdk 26, targetSdk 35, lineage signer
`0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6`,
`extractNativeLibs=false` in the shipped manifest, 29 documents in the
APK including `themes.md`, 0 hits for the vc98 documentation gate's
prohibited word in the shipped documents.

Battery of record: battery-2 — 104 recorded suites, all ok,
6,032 PASS / 0 FAIL, grudge gate green. Build-1 green (bridge +
NEEDED censuses PASS).

Reading rule for this whole report: in this VM nothing renders on a
real screen. No line below claims visual proof. "Proven" means a
fixture computed or pinned the value, or the construction path was
read and traced to the token source. Everything visual is closed by
the final line of this report: DEVICE PROOF PENDING.

---

## 1. What shipped

### 1.1 The two themes — full token value sets

One token source, `NovaTheme.kt`. Every token function branches on
the single flag `NovaTheme.dark`. Values below are the landed values
(W5 token-core report, §1; pinned by Vc99ThemeFixture and the
corrected ThemeFixture / Vc88ThemeFixture / Vc73LookFixture /
Vc66ThemeFixture / Vc67ThemeFixture).

**Grounds, surfaces, dividers**

| Token | Light | Dark |
|---|---|---|
| `bg()` | #FFFFFF | #212121 |
| `surface()` | #FFFFFF | #212121 |
| `surfaceAlt()` (secondary surface) | #F7F7F8 | #2F2F2F |
| `surfaceElevated()` — NEW in vc99 | #FFFFFF | #303030 |
| `card()` = `surfaceElevated()` | #FFFFFF | #303030 |
| `hairline()` | #E5E5E5 | #424242 |
| `borderStrong()` | #D5D5D5 | #525252 |
| `inputBg()` / `composerFill()` | #F7F7F8 | #2F2F2F |
| `secondaryFill()` | #F7F7F8 | #2F2F2F |
| `tile()` = `surfaceAlt()` | #F7F7F8 | #2F2F2F |
| `panelTile()` = `surfaceAlt()` | #F7F7F8 | #2F2F2F |
| `panelCard()` = `surface()` | #FFFFFF | #212121 |
| `tabBarBg()` = `surface()` | #FFFFFF | #212121 |
| `groundTop/Bottom`, `spaceTop/Mid/Bottom`, `chatStripGround()` = `bg()` | #FFFFFF | #212121 |
| `herSheetGround()` = `surface()` | #FFFFFF | #212121 |
| `segTrack()` = `surfaceAlt()` | #F7F7F8 | #2F2F2F |
| `scrimStrong()` — NEW token | black at alpha 120 (constant) | same |
| `scrimSoft()` — NEW token | black at alpha 70 (constant) | same |

**Inks**

| Token | Light | Dark |
|---|---|---|
| `text()` / `chatInk()` | #171B22 | #ECEEF0 |
| `muted()` | #667085 | #9AA3AB |
| `faint()` (adjusted for contrast, §4) | #687287 | #8F98A0 |
| `secondaryText()` | #273142 | = `text()` #ECEEF0 |
| `hisInk()` (ink on his bubble) | #171B22 (= `text()`) | #FFFFFF |
| `herSheetMuted()` = `muted()` | #667085 | #9AA3AB |
| `sendInk()` (after the §2 fix) | #171B22 (= `text()`) | #FFFFFF |

**Primary, accent, selection**

| Token | Light | Dark |
|---|---|---|
| `primary()` | #252B35 | #ECEEF0 |
| `primaryPressed()` | #111827 | #FFFFFF |
| `onPrimary()` | #FFFFFF | #171B22 |
| `accent()` | #252B35 | #ECEEF0 |
| `accentDeep()` | #171B22 | #FFFFFF |
| `tabActive()` = `accent()` | #252B35 | #ECEEF0 |
| `tabInactive()` = `muted()` | #667085 | #9AA3AB |
| `tabGlow()` (selected-row ground, §3) | #E5E5E5 | #424242 |
| `tabIconLight()` = `text()` | #171B22 | #ECEEF0 |
| `tabIconShade()` = `accent()` | #252B35 | #ECEEF0 |
| `ice()` = `accent()` | #252B35 | #ECEEF0 |
| `tileText()` = `accent()` | #252B35 | #ECEEF0 |
| `segOn()` = `primary()` | #252B35 | #ECEEF0 |
| `optChipBg()` = `surface()`; `optChipInk()` = `text()` | #FFFFFF / #171B22 | #212121 / #ECEEF0 |
| `optChipBorder()` = `accent()` | #252B35 | #ECEEF0 |

**Chat bubbles**

| Token | Light | Dark |
|---|---|---|
| `userBubble()` / `hisBubble()` | #F7F7F8 | #2F2F2F |
| `herBubble()` | #FFFFFF | #212121 |

**Semantic / status (inks and badge grounds)**

| Token | Light | Dark |
|---|---|---|
| `ok()` | #157D56 (adjusted, §4) | #43B98B |
| `warn()` / `careAmber()` | #9F6108 (adjusted, §4) | #E6B65F |
| `danger()` | #B42318 | #FF7A6B |
| `info()` | #315D9C | #7FA8E0 |
| `okBg()` | #E8F7EF | #1B3032 |
| `warnBg()` | #FFF5DF | #322F2B |
| `dangerBg()` | #FEECEB | #35272D |
| `infoBg()` | #EAF2FF | #232D3E |
| `statusDot()` = `ok()`; `diffAdd()` = `ok()`; `diffDel()` = `danger()` | follows | follows |

**Syntax and flat step inks (mode-following)**

| Token | Light | Dark |
|---|---|---|
| `syntaxKw()` | #6D28D9 | #C4B5FD |
| `syntaxStr()` | #B45309 | #FCD34D |
| `syntaxFn()` | #0369A1 | #7DD3FC |
| `syntaxNum()` | #BE123C | #FDA4AF |
| `vsTell()` | #1E4FA3 | #A9C6E8 |
| `vsTool()` | #156534 (new light value) | #4EC9B0 |
| `vsLink()` | #0B57D0 | #3794FF |

Geometry did not change: radius scale (10 / 16 / 22 / 28 / pill) and
spacing scale (4 / 8 / 12 / 16 / 24 / 32) are the same in both themes,
per the spec's identical-layout rule. Layout, dimensions, typography,
spacing, radii, navigation behaviour and animations are shared; only
appearance changes.

### 1.2 The one-token-source architecture

The architecture the spec asks for already existed and was kept
(W1 inspection, §0): her face is 100% programmatic native Android
views — no layout XML, no `colors.xml`, no `styles.xml`, no
`themes.xml`. Colour comes from one file:

- `NovaTheme.kt` — the only primary token source. Token functions
  read the single `@Volatile var dark` flag at call time.
- `NovaTheme.Tokens` (via `NovaTheme.of(ctx)`, held as `act.theme`) —
  every property is a live getter delegating to those functions; a
  `Tokens` handle caches nothing and cannot go stale by itself.
  vc99 added live-getter properties `surfaceElevated`, `scrimStrong`,
  `scrimSoft` in the same idiom.
- `NovaUi.kt` — the shape toolkit (`rounded`, `flatCard`,
  `flatPanel`, `flatInput`, `flatPrimary`, `flatSheet`,
  `panelGround`, `bubbleMe`, `bubbleNova`, `tabGlowHalo`, …). Each
  factory reads `NovaTheme` tokens when called.
- No Android theme machinery carries colour: the manifest applies
  the platform `Theme.Material.NoActionBar` to the application, and
  platform-rendered controls that would leak the platform accent are
  explicitly re-tinted in app code (see §2, platform-leakage closures).

vc99 was therefore a re-valuation + completion job, not a
re-architecture job: change the values in the one source, close the
enumerable remainder outside it (§2), and prove the switch
propagates (§1.3).

### 1.3 The switching mechanism

- **Options:** Dark / Light / System — her existing Appearance rows,
  relabelled in vc99 (the middle row is "Light"; it was "White").
  The page writes only `"dark" | "light" | "system"`; a legacy stored
  `"white"` still reads as Light at the resolution point.
- **Storage:** the pick is stored **per account** in
  `NovaStore.settings()`, key `"theme"`, default `"dark"`, written by
  `NovaSettingsLook.setTheme()` with `saveNow()`. It is saved and
  restored on reopen. Because the store loads only after the account
  gate, a device-level mirror (`filesDir/nova_gate_theme.json`) is
  written after sign-in and read by `resolveGateTheme()` so the
  signed-out and app-lock gate faces wear the same pick, including
  System.
- **Resolution — one point:** `NovaTheme.applyFromStore()` maps
  `"light"`/`"white"` to Light, `"system"` to `deviceNight()`, and
  everything else (including `"dark"` and any unknown value) to Dark.
  `deviceNight()` reads the device configuration's night flag through
  the pure seam `systemDark(uiMode)`; an unreadable context falls
  back to Dark — System never guesses Light. vc99 added the public
  wrapper `systemDarkNow()` with identical semantics for the resume
  leg below. The gate path's `resolveGateTheme()` duplicates the same
  mapping for the pre-store faces (W1 §2.2 — both readers must move
  together; in vc99 neither mapping changed, only the values behind
  them).
- **Propagation — whole-face rebuild:** token colours are baked into
  views at construction time; there is no invalidation bus. A switch
  therefore runs: write key → `saveNow()` → `applyFromStore()` →
  journal → `act.recreate()`. The whole face rebuilds at once, so no
  component can remain in the previous theme. This is the vc88 root
  fix for the owner's earlier mixed-theme report, and vc99 kept it.
  Dialogs and sheets are built on demand at open time, so they pick
  up the current mode; a dialog cannot be open across a switch
  because the switch recreates the activity.
- **System = live device-night read + the new onResume re-apply:**
  vc99 closed the System leg's live-update gap named in W1 §2.4.
  `NovaMainActivity.onResume()` now opens with a guarded leg: if the
  stored pick is `"system"` and `NovaTheme.dark` differs from
  `NovaTheme.systemDarkNow()`, it calls `applyFromStore()` and
  `recreate()` and returns. It is loop-safe by construction (after
  the re-apply the two agree, so the recreated activity's own
  `onResume()` cannot re-fire it), and it sits before the app-lock
  leg, which the recreated instance re-runs in `onCreate`, so it
  cannot bypass the lock. At the signed-out gate the leg cannot fire
  (no store is loaded there, so the pick cannot read `"system"`);
  gate faces resolve System at build time through
  `resolveGateTheme()` as before. The OS-flip behaviour on a real
  device is still a named residual (§7) — the code path is written
  and fixture-pinned at the seam; the phone has not shown it yet.

---

## 2. What was tokenised — the sweep

### 2.1 Token re-valuation

All mode-following tokens were re-valued to the spec's sets (§1.1).
The substantive moves, beyond the ground steps themselves:

- A **new distinct elevated step** the old token set did not have:
  `surfaceElevated()` (#FFFFFF light / #303030 dark). `card()` now
  delegates to it. `NovaUi.flatSheet()` and `NovaUi.panelGround()`
  were re-grounded on it (W6, Job 4): a sheet or dialog column sits
  over the page, and in Dark the old `card()` ground was the page
  ground itself (#212121), which would have left an overlay with no
  ground separation from the page beneath it. `flatPanel()`,
  `flatCard()`, `herGround()`, `groundDrawable()` and the circle
  factories were checked and deliberately left on their existing
  tokens — inline panels wear the secondary surface; page grounds
  wear `bg()`.
- `primary()` / `accent()` became the spec pair unconditionally
  (light charcoal #252B35 / dark near-white #ECEEF0), and
  `onPrimary()` became mode-following (white on the light primary,
  #171B22 on the dark primary). `userBubble()` / `hisBubble()` became
  the subtle grey surface in both modes. `hisInk()` became
  mode-following with them (dark ink on the light grey bubble, white
  on the dark grey bubble).
- `borderStrong()` was re-based inside the neutral family (the old
  values were blue-grey): one 16-per-channel step from the divider —
  #D5D5D5 light, #525252 dark (W5 decision D2).
- The four `tabCell*` tokens were found to have **no call sites
  anywhere in `src/`** (definitions, `Tokens` properties and a
  fixture name list only). They already delegate to `surface()` /
  `surfaceAlt()` / `hairline()`, so they carry the new family as they
  stand; the finding is recorded in their in-file comment (W5, §4).

### 2.2 The 42-literal remainder — where each class went

W1's census (§4.3) counted **42 executable colour literals outside
the token source**. Their vc99 dispositions, class by class:

| Class (W1 count) | Disposition |
|---|---|
| `NovaTermEmu` ANSI palette + `DEFAULT_FG/BG` (18) | Palette kept as a listed exception (protocol colours, §6). `DEFAULT_FG` / `DEFAULT_BG` **re-pointed**: the by-value hex copies of the terminal tokens are gone; both are now getters delegating to `NovaTheme.termText()` / `NovaTheme.termBg()`, so a future re-valuation cannot desynchronise the emulator (W1 landmine 4, closed). |
| `NovaLogin` avatar identity colours (8) | Kept as a listed exception (§6). Persisted per account by index; re-valuing would recolour existing accounts. Verified at exactly 8 (W7, Job 7). |
| `NovaUi.tabGlowHalo` argb alphas (4) | Kept as derived values (§6): alpha steps computed over `NovaTheme.tabGlow()`'s own red/green/blue at call time, not independent colours. The factory itself is byte-identical to baseline (W6, Job 4); the colour moved upstream into the token. |
| Scrims in `NovaMainActivity` (2) + `NovaChatExport` (1) | **Tokenised.** New tokens `scrimStrong()` = `argb(120,0,0,0)` and `scrimSoft()` = `argb(70,0,0,0)` in `NovaTheme`; all three use sites now call the tokens (panel drawer scrim, chat-menu scrim, chat-export scrim). Strengths byte-identical; only their home moved. Post-edit executable rgb/argb count in `NovaMainActivity.kt`: 0. |
| `NovaConnectors` brand teal + white initial ink (2) | Kept as listed exceptions (§6): 1 brand entry + 1 white-ink constant, verified exactly (W7, Job 7). |
| `NovaStepsView` files-bar ink `argb(217,255,255,255)` (1) | **Tokenised.** New constant `NovaTheme.VsCode.STATUS_INK = 0xD9FFFFFF` (white at 85%, the exact prescribed value); the use site now reads the constant. Post-edit executable rgb/argb count in `NovaStepsView.kt`: 0. |
| Non-colour `0x` values (ZIP signatures, hash masks, Unicode bound, uiMode masks; ~6 by the 8-digit pattern) | Not colours. The census gate excludes them by construction (colour-shaped patterns only, §2.5). |
| `Color.<CONST>` outside the token source (14 of 17) | Each site dispositioned in §6: white ink on coloured fills (steps badges/status bar, avatar initials, terminal Run button) kept as exceptions with reasons; `Color.TRANSPARENT` window/gradient/press-state constants kept (they clear, they do not colour); PDF `Color.BLACK` kept as the export exception. |

### 2.3 New tokens

- `surfaceElevated()` — the spec's elevated-panel step (§2.1).
- `scrimStrong()` / `scrimSoft()` — the two scrim strengths (§2.2).
- `VsCode.STATUS_INK` — the files-changed bar's secondary ink (§2.2).
- `systemDarkNow()` — a named public seam over the existing device-
  night read, added for the onResume System leg (§1.3). Semantics
  identical to the read it wraps, including the Dark fallback.

### 2.4 Cached-at-init closures

Token functions are live reads, but holders that snapshot them are
not. vc99 closed the two holder classes W1 named (landmine 2):

- **`NovaTerminalPanel` alias block:** every alias is now a custom
  getter — `TERM_BG, TERM_TEXT, TERM_ACCENT, TERM_ERR, TERM_CMD,
  STATUS_DOT, PANEL_BG, INK, CHIP_BG, CHIP_ON` converted from plain
  `val`s evaluated once at object initialisation (`TERM_SYS`,
  `HAIRLINE`, `MUTED` were already getters). The mode-following
  members (`TERM_ERR` from the danger token, `PANEL_BG` from the
  page ground, `INK` from the chat ink, `STATUS_DOT` from the ok
  token) were frozen at first touch of the object before this fix.
  A vc99 note at the block records why. The battery-1 failure in
  Vc93UiFixture A4-5 was this same conversion seen from the gate
  side; its pin was corrected pre-freeze to the getter form at the
  same strength (W10, Group 3).
- **`NovaTermEmu` delegation:** `DEFAULT_FG` / `DEFAULT_BG` (§2.2).
- Steps custom-drawn views (`RingSpinnerView`, `PulsingDotView`)
  capture only stay-dark editor-palette constants, so a mode switch
  cannot strand them; they are rebuilt on every thread rebuild in
  any case (W1 §5.3). The working-dots view re-reads the muted token
  in its draw pass. Every already-built view's baked colours are
  covered by the whole-face rebuild (§1.3) — the one survivor class
  that rebuild does not reach, the terminal panel held open across a
  switch, is named in §7.

### 2.5 Platform-leakage closures

Four leakage points from W1 §7 (landmine 7), plus the dialog chrome:

- **System bars (was: never coloured anywhere).** New single helper
  `applySystemBars()` in `NovaMainActivity`: both the status bar and
  the navigation bar take `NovaTheme.bg()`, and the light-bar flags
  are set in Light mode and cleared in Dark (navigation flag guarded
  to API 27+; the rest is safe at minSdk 26). It is called on every
  face-build path — both gate legs in `onCreate`, the
  `proceedSignedIn()` gate leg, and the top of `buildFace()` — and a
  manual switch re-enters those paths through `recreate()`, so the
  bars follow a switch with no extra wiring (W6, Job 2). The
  transient splash moment is the named exception (§7).
- **AlertDialog chrome (was: content token-painted, chrome not).**
  New helper `NovaScreens.paintDialog(...)`: after `show()`, the
  dialog window's background becomes a rounded drawable in
  `surfaceElevated()` with a `hairline()` stroke, and the buttons are
  coloured — positive in `text()`, negative/neutral in `muted()`,
  and a site's destructive action in `danger()`. All 5 sites in the
  chat long-press chain are painted (list, rename, clear-messages,
  compact, delete); the two destructive positives (Clear messages,
  Delete) carry the danger ink by a judged reading recorded in W7,
  Job 2. Title/message/item text inside those dialogs is still
  platform-rendered — named in §7, not hidden.
- **Markdown links (was: platform link colour).** `NovaMark.apply()`
  now overlays every link span — markup links and linkified bare
  URLs, phone numbers and emails alike — with a
  `ForegroundColorSpan(NovaTheme.accent())` over its exact range,
  after both span passes complete (W7, Job 4). Parser behaviour is
  untouched. The same accent reaches selectable-body link text
  through `setLinkTextColor(theme.accent)` at the chat render sites.
  This new accent consumer is enumerated in the UiFlatFixture accent
  census by its exact construction (W10, Group 1) — any other new
  accent site still fails that gate.
- **Site-preview ground (was: WebView default white in both modes).**
  `NovaScreens2.sitePage()` now calls
  `wv.setBackgroundColor(NovaTheme.bg())` immediately before loading
  the preview (W7, Job 3). The previewed HTML/CSS is the site's own
  content and is untouched; only the ground behind it follows her
  theme.

### 2.6 The sendInk fix — with its evidence

The token lane flagged this pairing and did not silently change it
(W5, decision D5); the coordinator then dispositioned the fix and
the fixture pin followed it pre-freeze (W8, §2.3):

- Evidence: since vc82 the send glyph renders **bare** on the
  composer card — no filled circle behind it. White ink on the light
  composer ground computes **1.07:1** (white on #F7F7F8). The dark leg
  was never a problem (white on #2F2F2F = 13.39:1). The defect
  predates vc99 (the old light input ground was #F8FAFC), and the
  spec's light-input line calls for a dark send icon.
- Fix: `sendInk()` is now mode-following — `if (dark) Color.WHITE
  else text()`. Light send ink is therefore #171B22 on #F7F7F8
  (16.13:1 class, the text-on-secondary pairing); dark is unchanged.
  Vc73LookFixture's sendInk pin was corrected pre-freeze to the
  per-mode pair with the reason recorded in-fixture.

### 2.7 Census gate — before vs after

Gate metric (W1 §4.4, adopted): executable patterns only, in
`.kt`/`.java` excluding the two `*.orig` backups, comments stripped —
`Color.(rgb|argb|parseColor)` calls, colour-shaped `0xFF……` literals,
and `Color.WHITE`/`Color.BLACK` (`Color.TRANSPARENT` excluded: it
clears, it does not colour). Hex strings in comments and vector-icon
placeholder fills are not gated (they are archaeology and tint
shapes respectively, not display colours).

**Before (W1 baseline, vc98 frozen tree):**

| Pattern | Total | In `NovaTheme.kt` | Outside |
|---|---|---|---|
| `Color.rgb(` / `Color.argb(` | 85 | 76 | 9 |
| `0x` 8-digit literals | 58 | 25 | 33 |
| `Color.parseColor(` | 0 | 0 | 0 |
| `Color.<CONST>` (all) | 17 | 3 | 14 |
| Gate-relevant remainder outside the token source | — | — | **42** (§2.2) |

For scale: `#hex` in `src/` was 190 hits (overwhelmingly comments)
and in `res/` 117 hits (vector placeholders plus the one launcher
background colour) — neither is a gate metric, for the reasons above.

**After (Vc99ThemeCensusFixture's measured caps, battery-2):**
33 checks, all pass. The token source itself is asserted present and
carrying the literals (87 rgb/argb call sites measured in
`NovaTheme.kt`). Outside it, measured totals are **5 calls, 25 hex
literals, 8 white/black constants — exactly the exception table in
§6**, file by file:

| File | Calls | Hex | W/B | What the cap covers |
|---|---|---|---|---|
| `NovaTermEmu.kt` | 0 | 16 | 0 | ANSI protocol palette; delegation asserted by name |
| `NovaLogin.kt` | 0 | 8 | 3 | Avatar identity colours + white initial-ink sites |
| `NovaConnectors.kt` | 1 | 1 | 0 | One brand colour + its white initial ink |
| `NovaStepsView.kt` | 0 | 0 | 3 | Steps white-ink sites; rgb/argb = 0 asserted by name |
| `NovaChatExport.kt` | 0 | 0 | 1 | PDF black, once; scrims tokenised (0 asserted) |
| `NovaUi.kt` | 4 | 0 | 0 | `tabGlowHalo` derived alpha steps |
| `NovaTerminalPanel.kt` | 0 | 0 | 1 | Run-button white ink (§6) |
| `NovaMainActivity.kt` | 0 | — | — | Zero calls after scrim tokenisation, asserted by name |
| Every other file | 0 | 0 | 0 | One combined check naming any offender |

Anti-vacuity controls in the fixture's own idiom: the scope exists,
at least 100 files are scanned (135 found), the `*.orig` backups are
excluded by extension, and three synthetic files prove the patterns
catch what they claim and count token calls, comments and
`Color.TRANSPARENT` as zero.

---

## 3. Dispositions of record

Four things were not plain tokens. Each got a named disposition;
none was silently re-valued or silently kept.

### 3.1 tabGlow — mechanism kept, colour superseded

- **Mechanism kept, entire:** the selected panel row's only
  differences remain the `NovaUi.tabGlowHalo()` background plus the
  filled icon variants for the chat/ideas rows; glyph and label ink
  are the text token on every row, selected or not. The selection
  derivation is untouched — `NovaPanelLogic.selectedTab(remembered)`:
  the remembered tab alone, falling back to "chat"; the live screen
  is deliberately not an input (the vc96 root fix for the owner's
  "glow still stuck" verdict). Rows, dock render policy and render
  record all read the same derivation. `tabGlowHalo()` itself is
  byte-identical to baseline, and the keep-green panel fixtures
  (Vc96PanelGlow, Vc93PanelLifecycle, Vc88PanelTab) pin behaviour
  only — they carried no value pins and needed no edits (W8, §1.10).
  Vc99ThemeFixture re-pins the derivation as a regression leg
  (4 tab ids stand; garbage and empty fall back to "chat").
- **Colour superseded:** the unconditional bright teal
  (#2EA89A in both modes, the vc82/vc87 ruling) directly conflicts
  with the spec's navigation language — light-grey selected in
  Light, subtle grey selected in Dark, no glow/gradients on the dark
  toolbar. Per the owner's spec of 2026-11-19, `tabGlow()` is now
  mode-following in the spec's grey selected-state language:
  **#E5E5E5 light / #424242 dark** (the divider steps). The token's
  own comment records this as the vc99 disposition of record,
  superseding the earlier unconditional-teal ruling. The halo's
  graded-alpha construction over the token is unchanged — what the
  owner sees change is the colour family, not the selected-state
  mechanism his earlier verdicts settled.

### 3.2 Chat-accent presets — override retired, key preserved

- The Appearance "Chat colours" presets (the default deep teal,
  "pine", "lagoon") layered a second, user-facing palette over
  `primary()` / `accent()` / `userBubble()` / `hisBubble()` through
  the `chatAccentOr()` seam. Under the spec that layer is wrong in
  both modes: the user bubble is a subtle grey surface, and in Light
  the preset overrode the spec's charcoal primary outright.
- **Disposition: the override is retired.** The four token functions
  no longer consult the seam and return the spec values
  unconditionally (grep-verified: the only remaining `chatAccentOr(`
  in `NovaTheme.kt` is its own definition). The Appearance rows are
  removed entire — section, preset rows, row builder and its tap
  plumbing (W7, Job 1). Chat colours now come from the theme alone,
  and the shipped `themes.md` says so.
- **The stored key is preserved:** `"chatAccent"` stays in the
  per-account store, `applyFromStore()` still reads it into
  `chatAccentPick`, and the `chatAccentOr` / `chatAccentSwatch` code
  stays in place for store compatibility with retirement comments.
  Nothing is migrated or deleted from anyone's store. The deep-teal
  literal survives only as the default swatch value on that
  store-compatibility surface — it is not a token and paints nothing.
- **Gate:** Vc99ThemeFixture's retirement leg (7 checks) drives
  "pine" and "lagoon" through the store seam and asserts the pick
  reaches the seam while `primary()` and `userBubble()` still return
  the spec pair in both modes, plus a source leg asserting no preset
  seam remains in the four token bodies.

### 3.3 Stay-dark families — neutrals re-based, editor palette kept

Terminal, Monitor chrome and the steps editor boxes are dark in both
modes by standing owner orders, and the Appearance page still tells
the user so ("The Terminal stays dark in both modes — it never
follows the mode pick", wording unchanged; it names no palette).

- **Neutrals re-based onto the new dark family** (constant in both
  modes, as before): `termBg` #121417 → **#212121**; `monFill`
  #1C1F24 → **#2F2F2F**; `winBg` / `monBtnBg` #23262C → **#303030**;
  `monPillBg` → **#212121**; `termChipAltBg` → **#2F2F2F**; `monStroke`,
  `winLine`, `monPillLine`, `termChipBg` #33373E → **#424242**.
  `termText` #ECEEF0 unchanged (it is the dark text step).
  `termAccent` #2EA89A → **#7FA8E0**, the dark value of `info()` held
  constant — the teal leaves the terminal with the rest of the old
  accent family. Terminal pairings on the re-based grounds:
  `termText` on `termBg` 13.84:1, `termAccent` on `termBg` 6.58:1.
- **The steps editor palette is kept as the real-editor palette:**
  all 19 `VsCode` values are unchanged (editor #1E1E1E, tab/square
  #252526, terminal #0C0C0C, ink #CCCCCC, accent #007ACC, and the
  diff/badge/track set). It resembles the dark family but is not it,
  and that is the recorded position: the boxed editor wears the
  editor it depicts, in both modes. The one vc99 change inside the
  set is additive — `STATUS_INK` (§2.2). The three flat step inks
  that sit directly on the chat ground (`vsTell`, `vsTool`,
  `vsLink`) do follow the mode and were handled as mode tokens
  (§1.1); only `vsTool`'s light value moved (#0B6E63 → #156534, the
  teal replaced by a deep green at 7.14:1 on white).

### 3.4 Historical updates.md sections — old palette names kept

The per-version sections of `updates.md` for older builds still name
the palettes those builds shipped (three mentions: the vc88 section's
theme line, the vc92 section's first-run door wording, and a lowercase
descriptive phrase in the vc93 section). They are a truthful record
of those builds and were left untouched by the documents lane (W9,
§5). What changed is every **current** claim: the docs index
Appearance line, the capabilities master themes row, and the new
vc99 section at the top of `updates.md` all carry the new themes in
her own terms, and `themes.md` was created as the component document
of record (W9, §§1–4).

---

## 4. Contrast results

**Standard applied: 4.5:1 for every text-bearing pair**, computed
with the WCAG relative-luminance formula against the NEW grounds.
Ratios below were computed in the token lane's run (W5, §2), then
recomputed independently inside the fixtures (§4.3). A pair that
failed on the new grounds was adjusted — the ink moved, never the
spec's ground.

### 4.1 Headline pairs (W5 computed table)

**Light — grounds #FFFFFF / #F7F7F8**

| Pair | Ratio | Verdict |
|---|---|---|
| text #171B22 on #FFFFFF / #F7F7F8 | 17.27 / 16.13 | pass |
| muted #667085 on #FFFFFF / #F7F7F8 | 4.97 / 4.65 | pass |
| onPrimary #FFFFFF on primary #252B35 | 14.23 | pass |
| onPrimary #FFFFFF on primaryPressed #111827 | 17.74 | pass |
| hisInk (text) on hisBubble #F7F7F8 | 16.13 | pass |
| chatInk (text) on herBubble #FFFFFF | 17.27 | pass |
| accent #252B35 as ink on #FFFFFF / #F7F7F8 (tile) | 14.23 / 13.29 | pass |
| secondaryText #273142 on secondaryFill #F7F7F8 | 12.23 | pass |
| danger #B42318 on #FFFFFF / #F7F7F8 / dangerBg | 6.57 / 6.14 / 5.76 | pass, kept |
| info #315D9C on #FFFFFF / #F7F7F8 / infoBg | 6.61 / 6.18 / 5.87 | pass, kept |
| syntax set on #FFFFFF / #F7F7F8 | 7.10 / 5.02 / 5.93 / 6.29 (worst legs 6.64 / 4.69 / 5.54 / 5.87) | pass, kept |
| vsTell / vsTool (new) / vsLink on #FFFFFF | 7.77 / 7.14 / 6.39 | pass |

**Dark — grounds #212121 / #2F2F2F / #303030**

| Pair | Ratio | Verdict |
|---|---|---|
| text #ECEEF0 on the three grounds | 13.84 / 11.51 / 11.35 | pass |
| muted #9AA3AB on the three grounds | 6.29 / 5.23 / 5.15 | pass |
| onPrimary #171B22 on primary #ECEEF0 | 14.84 | pass |
| onPrimary #171B22 on primaryPressed #FFFFFF | 17.27 | pass |
| hisInk #FFFFFF on hisBubble #2F2F2F | 13.39 | pass |
| chatInk #ECEEF0 on herBubble #212121 | 13.84 | pass |
| accent #ECEEF0 as ink on #212121 / #2F2F2F | 13.84 / 11.51 | pass |
| ok / warn / danger / info on grounds and own badge grounds | 6.56 / 8.60 / 6.32 / 6.58 class; badge legs 5.64 / 7.11 / 5.58 / 5.66 | pass, kept |
| syntax set on #212121; worst leg (Num on #303030) | 8.72 / 11.17 / 9.66 / 8.52; worst 6.98 | pass, kept |
| vsTell / vsTool / vsLink on #212121 | 9.15 / 7.90 / 5.25 | pass, kept |
| sendInk #FFFFFF on composerFill #2F2F2F | 13.39 | pass |
| termText on termBg; termAccent (new) on termBg | 13.84; 6.58 | pass |
| driveInk on driveBg (unchanged pair) | 7.71 | pass, kept |

Follow-definition pairings verified at the same strength (W5, §2.3):
tabActive = accent as ink on the tab bar (14.23 light / 13.84 dark);
tabInactive = muted on the tab bar (4.97 / 6.29); tileText = accent on
tile = surfaceAlt (13.29 / 11.51); segOn = primary worn with onPrimary
(14.23 / 14.84); the chosen option chip's live construction
(flatPrimary + onPrimary, 14.23 / 14.84 — the `optChipOn` name itself
has no live consumer; the actual sites were found and verified);
composerFill = inputBg at the spec steps in both modes.

### 4.2 The adjustments — four inks moved, no ground moved

| Ink | Old | New | Evidence |
|---|---|---|---|
| `faint()` light | #98A2B3 | **#687287** | Old: 2.58 on white, 2.41 on #F7F7F8 — fail. New: 4.83 / 4.51 — pass. Faint is text-bearing (it is the composer hint colour and the steps chevrons' text-glyph fallback), so it had to clear 4.5. Method: smallest step toward muted that clears every ground of the mode; one step lighter computes 4.4493 on #F7F7F8 and fails. Recorded consequence: in Light, faint now sits very close to muted — no lighter faint can clear the hint pairing on #F7F7F8. |
| `faint()` dark | #868E96 | **#8F98A0** | Old: 4.85 / 4.03 / 3.97 across the three dark grounds — fail on two. New: 5.50 / 4.57 / 4.50 — pass. One step back computes 4.4480 on #303030 and fails. |
| `ok()` light | #16845B | **#157D56** | Old: 4.68 / 4.37 / 4.23 (white / secondary / badge ground) — fail on two. New: 5.12 / 4.78 / 4.63 — pass. The new value is the step the vc80-era header already recorded but the code never carried; adopting it closed a prose/code drift as well (W5, D3). |
| `warn()` light | #A96709 | **#9F6108** | Old: 4.53 / 4.24 / 4.18 — fail on two. New: 5.01 / 4.68 / 4.63 — pass. Same recorded-step history as `ok()`. |

Dark `ok`/`warn`/`danger`/`info`, light `danger`/`info`, and both
syntax sets needed no move and were kept. One noted non-adjustment:
`VsCode.STATUS_INK` composites to 3.69:1 on the editor accent status
bar (the solid-white primary ink beside it is 4.51:1). It is a
tokenisation of a pre-existing literal at its exact prior value, not
a re-valuation, and the bar's primary text is the white ink; the
number is recorded here for the owner's awareness (W5, D6).

### 4.3 Fixture recomputation — the numbers pinned in the battery

**Vc73LookFixture L3** recomputes every pinned pair with its own
WCAG arithmetic on the new grounds (W8, §5). Headlines:

| Pair | Old pin (old grounds) | Recomputed (new grounds) |
|---|---|---|
| light text / bg | 15.94 | **17.27** |
| light hisInk / hisBubble | 6.13 | **16.13** |
| light muted / bg | 4.59 | **4.97** |
| light muted / surfaceAlt | 4.39 | **4.65** |
| light faint / bg | 2.38 | **4.83** |
| light faint / surfaceAlt | 2.27 | **4.51** |
| light ok / okBg | 4.23 | **4.63** |
| light warn / warnBg | 4.18 | **4.63** |
| dark text / bg | 15.86 | **13.84** |
| dark muted / surfaceAlt | 5.92 | **5.23** |
| dark tabActive / surface | 5.65 | **13.84** |
| dark faint / surfaceAlt | ≥ 4.5 asserted | **4.57** (pin added) |

No L3 assertion was weakened: the five formerly sub-4.5 light pins
now pin higher recomputed values that clear 4.5, each with a
correction comment naming the spec's contrast-proper requirement.
All other L3 legs were recomputed and still hold, including the
stay-dark legs (13.84 / 6.58 / 7.71) and the file-pairing check
against the new dark accent (15.97).

**Vc99ThemeFixture in-fixture pairing checks:** 14 contrast checks
computed inside the fixture — text on bg / surface / surfaceAlt /
surfaceElevated, muted on bg, hisInk on userBubble, onPrimary on
primary, each in both modes — all ≥ 4.5, all passing in battery-2,
alongside its 28 spec-literal pins, 14 no-residue checks (no listed
token returns any of the 9 old-palette values in either mode), the
selectedTab regression (6) and the preset-retirement leg (7).

---

## 5. Per-screen both-themes test record

### 5.0 How to read this record — evidence classes

The checklist of record is W2's surface inventory: **134 surfaces in
7 groups**. Every surface below carries exactly one class:

- **(a) Fixture-proven** — a named battery-2 suite/check pins this
  surface's token values, pairing contrast, or selection/switch
  behaviour directly.
- **(b) Mechanism-covered** — the surface is constructed from
  `NovaTheme` tokens / `act.theme` / `NovaUi` factories at build
  time, and a switch rebuilds the whole face (§1.3), so it wears
  whichever mode is resolved. The token path is named. Both themes
  are addressed by the same fact in every (a) and (b) row: the token
  functions are mode-branched, and Vc99ThemeFixture pins **both
  modes' values** for the tokens those paths read — that pinning is
  the both-themes evidence at this level.
- **(c) Device-proof-pending only** — no in-app fixture or token
  mechanism can prove this surface: it is rendered by the system, or
  its content is not hers. Its only proof is the phone.

**Accounting: (a) 34 + (b) 90 + (c) 10 = 134.** No surface is
unaccounted for. Class (c) surfaces and every residual in §7 remain
under the closing line of this report. Counting follows W2's own
lines: the chat header overflow menu appears as a line in both W2
§2 (as a cross-reference) and W2 §4 (in full), and is counted in
both groups, exactly as W2 lists it — that is how the groups sum
to W2's 134.

### 5.1 Group 1 — The four tabs + app shell / navigation (19)

| Surfaces (W2 §1) | Class | Evidence / token path |
|---|---|---|
| App shell: top bar, screen container ground | (a) | ThemeFixture N2a pins bg/hairline/text/muted in both modes; ground path `bg()`, bars via `applySystemBars()` (§2.5) |
| Left panel / chats drawer + scrim | (a) | Scrim: Vc73DimOut D5 pins the `scrimStrong()` call site + token value; ground: `panelGround()` → `surfaceElevated()` |
| Panel tab rows incl. selected state | (a) | Vc99ThemeFixture selectedTab regression (6 checks); Vc96PanelGlow / Vc93PanelLifecycle / Vc88PanelTab behaviour pins; Vc99/Vc88 pins for `tabGlow()` both modes; halo-only difference preserved |
| Panel search pill | (a) | Panel-layout fixtures pin the pill's label budget (truncates, never resizes the chat bar); ground/ink via `NovaUi` input factory → `inputBg()` / `text()` |
| Chat tab (thread screen) | (a) | Vc99ThemeFixture bg/surface pins both modes; thread ground `bg()` / `chatStripGround()` |
| Ideas tab list; Goals tab list; Today page; Feeds tab digest page | (b) | `NovaScreens` / `NovaScreens2` / `NovaFeedsPage` builders on `section/row/v14Card` → `surface()` / `surfaceAlt()` / `text()` / `muted()`; whole-face rebuild on switch |
| Ideas: add-item input + Add button | (b) | `styledInput` → `inputBg()`; `actionButton` → `flatPrimary` + `onPrimary()` |
| Ideas: item rows incl. done/undone toggle | (b) | Row builders → `text()` / `muted()`; toggle glyph re-pointed to ink (UiFlat furniture-toggle pin covers the construction) |
| Ideas: empty state | (b) | `mutedText` → `muted()` (4.97 / 6.29 on bg) |
| Goal detail page; Project page | (b) | `NovaScreens2` page builders → surface/text/muted token set |
| Feeds: story card | (b) | `storyCard` → `flatCard` → `card()` = `surfaceElevated()`; header/summary ink `text()` / `muted()` |
| Feeds: Refreshing state; empty/down state; stale/cached header; unranked state | (b) | Same page builder; state lines in `muted()` / `text()`; no separate colour path exists for any state |

### 5.2 Group 2 — Chat surface details (34)

| Surfaces (W2 §2) | Class | Evidence / token path |
|---|---|---|
| User message bubble | (a) | Vc99ThemeFixture pins `userBubble()`/`hisBubble()` + `hisInk()` both modes + hisInk-on-bubble contrast (14 pairing checks include this pair) |
| Assistant message body incl. Markdown rendering | (a) | Vc99 pins `herBubble()` + `chatInk()` both modes; link ink: UiFlat accent census enumerates the `NovaMark` overlay + `setLinkTextColor` sites by exact construction |
| Her avatar / logo beside messages | (b) | Artwork (§6) on a transparent ground, no tile; the 40dp size of record is a construction pin (ThemeFixture G1) — colour-wise there is nothing to theme, and nothing behind it but the thread ground |
| System / note lines in the thread | (b) | Rendered in `renderChat` from the thread's ink set (`text()` / semantic inks on `bg()`); their delivery leg is fixture-pinned under self-heal (§5.6) |
| Thinking block, live; Thinking block, folded | (a) | Thinking fixtures pin the render-state machine (live BODY / folded tab / none) in the battery; inks `text()` / `muted()` / `faint()` via `act.theme`, faint pairing recomputed in §4 |
| Working / steps dropdown header | (a) | Steps/thinking fixtures pin the header form of record; ink `text()`, chevron `faint()` |
| Individual step row | (a) | Flat step inks pinned as tokens: `vsTell()` / `vsTool()` / `vsLink()` values + contrast legs (§4.1); title/detail inks `text()` / `muted()` / `danger()` |
| Step detail: terminal lines inside a step | (b) | Stay-dark terminal tokens (§3.3) inside the steps box; mode-independent by law — both-themes evidence is the stay-dark pin set |
| Step detail: live diff / editor rows | (a) | `diffAdd()` / `diffDel()` follow the pinned semantic pair; editor ground/ink from the kept editor palette (§3.3); Vc73 L3 diff-pair legs hold |
| Step detail: download/dependency progress bar | (b) | Editor-palette track/accent constants (§6 exception family); no mode branch by design |
| Files-changed bar (status bar + diff-index entry) | (a) | Census asserts `NovaStepsView` rgb/argb = 0 and the bar's secondary ink is `VsCode.STATUS_INK`; primary ink is the white exception (§6) on the editor accent |
| Working-dots indicator | (b) | Custom view re-reads `muted()` in its draw pass — cannot hold a stale mode |
| Jump-to-latest pill | (a) | UiFlat pins its construction: `flatCircle(primary())` + `onPrimary()` ink; pairing 14.23 / 14.84 |
| Composer strip ground + composer card | (a) | Vc99/Vc66/Vc67 pins for `composerFill()` = `inputBg()` both modes |
| Composer text input + hint | (a) | Hint ink is `faint()` — the adjusted pairing (§4.2) was computed on exactly this ground; input ink `text()` |
| Composer: send state | (a) | Vc73 S3 pins the bare send construction wearing `sendInk()`; §2.6 fix + corrected pin both modes |
| Composer: stop state | (b) | Same bare button, same `sendInk()` path as the send state |
| Composer: mic idle; mic recording state; voice-note ready state | (b) | Line icon tinted at the use site from `text()`; state labels in `text()` / `muted()`; icon XML carries placeholder fills only |
| Composer: attach (+) button | (b) | Bare ink construction (UiFlat C-3 pins: no background construction, glyph in the text token) |
| Composer: staged-attachment chip; reply/quote chip | (b) | Chip factories → `surfaceAlt()` fill, `text()` ink, `hairline()` stroke |
| Model bar + model button | (b) | Bar ground `bg()` family; label `text()`; opens the Group 4 picker |
| Option chips, unchosen | (a) | `optChipBg/Border/Ink` follow the pinned surface/accent/text tokens (§4.1 follow pairings) |
| Option chip, chosen | (a) | Live construction is `flatPrimary` + `onPrimary()` (verified in W5 §2.3); pairing 14.23 / 14.84 |
| Ask / permission card | (a) | UiFlat pins the card's primary site (`flatPrimary` at the scale radius); card ground via `flatCard` → `surfaceElevated()` |
| Secure-entry tab card | (b) | `NovaCards` card construction → `surfaceElevated()` ground, `text()` ink; hosted above the composer in the chat column |
| Job card in the thread | (b) | `NovaJobCardView` on the screens' card/row builders → surface/text/muted tokens |
| Calendar card in the thread | (b) | Card builders → tokens; its count dots read `accent()` — an enumerated site in the UiFlat accent census |
| AgentMail setup/connect card | (b) | Card builders → tokens; brand identity lives on the Group 7 tile, not this card |
| Queued / task notice steps | (a) | Steps fixtures pin notice-step ingestion/rendering; rendered through the step-row path above |
| Chat header overflow menu | (a) | W2 §2 lists this line as a cross-reference to §4; it is counted here as this group's 34th line, and its full evidence row is in §5.4, where W2 lists it again in full |

### 5.3 Group 3 — Settings: hub and every page (24)

| Surfaces (W2 §3) | Class | Evidence / token path |
|---|---|---|
| Appearance page | (a) | Vc88ThemeFixture (rewritten) pins the three rows Dark / Light / System, the stored-value set, and recreate-on-change; ThemeFixture pins the `applyFromStore()` call-site distribution (3 total, incl. this page's one) |
| Settings hub | (b) | `NovaSettings.index` rows → `v14Card` → `flatCard` → `surfaceElevated()`; ink `text()`, chevrons `muted()`; Log-out row in `danger()` by design |
| Permissions page | (b) | Rows + segmented Free/Ask/Never → `segTrack()` / `segOn()` = pinned surfaceAlt/primary pair; platform toggles re-tinted by `inkToggleTint()` (`text()` checked / `muted()` unchecked; UiFlat F-T1 pins the tint's presence at every platform control) |
| Wallet page; Secure credentials list; Add-a-login form | (b) | `NovaSettingsWallet` on screens' card/input/button builders → surface/input/primary tokens |
| Notifications page | (b) | Settings row builders → tokens; toggle tint as Permissions |
| API keys & provider page | (b) | `NovaSettingsKeys` → tokens throughout (section headers `muted()`, fields `inputBg()`, ink `text()`) |
| Email (AgentMail) page | (b) | `NovaSettingsEmail` → tokens; state lines `muted()` / semantic inks |
| Set-as-default-assistant page | (b) | Page text/buttons → tokens. The role-grant screen the door opens is system-rendered (§7) |
| Voice and Avatar page (incl. the voice picker rows — there is no separate voice-picker dialog) | (b) | `NovaSettingsVoice` rows → tokens; selected row via the primary pair |
| Memory page | (b) | `NovaSettingsMemory` → tokens (list ink `text()`, secondary `muted()`) |
| Rollback page | (b) | `NovaSettingsRollback` → tokens; destructive actions in `danger()` |
| Logs & snapshots (Settings entry) | (b) | Same page as Group 7's archive entry; counted there in full — this line is its Settings door, same builder (`archivePage`) |
| Connectors (settings-side catalogue) | (b) | `NovaSettingsMore.connectorsPage` → tokens; distinct from the Group 7 connectors home |
| Devices page; Data controls page; Report an issue; Help & support; Legal info; Your account; Add to home screen (page); App lock page; Log out page | (b) | `NovaSettingsMore` pages on the shared builders → surface/text/muted tokens; Legal renders through `docText` → `text()`; Log out in `danger()` by design. The home-screen pin confirmation itself is system-rendered (§7) |

### 5.4 Group 4 — Panel, sheets, drawers, menus, dialogs, pickers (18)

| Surfaces (W2 §4) | Class | Evidence / token path |
|---|---|---|
| Chat header overflow menu card + scrim | (a) | Scrim: Vc73DimOut D5 pins the `scrimSoft()` call site + token value; card ground `flatCard` → `surfaceElevated()` (see the named watch item in §7 — this card wears `card()`, dispositioned in W6 Job 4) |
| Diff index sheet | (a) | Sheet column on `panelGround()` → `surfaceElevated()`; header ink path as the files bar (§5.2) |
| Model picker dialog | (a) | Sheet ground is `flatSheet()` → `surfaceElevated()` (the factory's one consumer); Vc94 picker fixtures pin the picker's behaviour; field/group/row inks via its delegating sheet helpers → `NovaTheme` |
| Chats list screen (full-screen panel form) | (b) | `chatsList` → panel builders; tab-row leg is Group 1's (a) evidence; search pill as §5.1 |
| Attach menu (bottom dialog) | (b) | Dialog column → tokens; window cleared to transparent so the column is the only ground. The Camera app and pickers it launches are system-rendered (§7) |
| Step-detail bottom sheet | (b) | Column on `panelGround()` → `surfaceElevated()`, built at open time in the current mode. Window chrome behind the column: §7 |
| File-diff view inside the diff index | (b) | Editor rows as §5.2's diff evidence, inside the (a) sheet above |
| Job-card edit dialog; Job-card "when" dialog | (b) | Columns on `panelGround()` → `surfaceElevated()`; chips via the seg/opt token pairs. Window chrome: §7 |
| Systems sheet | (b) | `NovaSystemsDoor` column → tokens on `panelGround()` |
| Chat export preview/share sheet (in-app part) | (b) | Scrim tokenised to `scrimSoft()` (census asserts `NovaChatExport` rgb/argb = 0); sheet → tokens. The hand-off share sheet is system-rendered (§7) |
| Chat long-press context menu (item list) | (c) | Window background + (buttonless) chrome painted by `paintDialog` (§2.5), but the item-row text is platform list rendering with no in-app renderer — the surface as listed can only be proven on the phone |
| Rename chat dialog | (b) | Window + buttons painted (§2.5); input is her `styledInput` → `inputBg()`. Title/message text: §7 residual |
| Clear-messages confirmation | (b) | Window + buttons painted; destructive positive in `danger()` (§2.5). Title/message text: §7 |
| Compact-chat confirmation | (b) | Window + buttons painted; positive in `text()`. Title/message text: §7 |
| Delete-chat confirmation | (b) | Window + buttons painted; destructive positive in `danger()`. Title/message text: §7 |
| Share flow (system hand-off) | (c) | In-app part is the overflow-menu row (§5.4 first row); the share sheet itself is system-rendered, no in-app renderer |
| Voice picker | (b) | No separate dialog exists (W2 §4 note); it is the Voice and Avatar rows in §5.3 |

### 5.5 Group 5 — Coding / debugging workspace (9)

| Surfaces (W2 §5) | Class | Evidence / token path |
|---|---|---|
| Terminal panel (header, output area, grip, resize) | (a) | Stay-dark pins: ThemeFixture T-5 + Vc66/Vc67/Vc73 pins for `termBg()` = #212121 / `termText()` both modes; alias getters (§2.4) mean the panel reads live values. Grip/header strips ride `panelGround()` — the §7 watch item. Both-themes evidence is the stay-dark law itself: it must NOT flip, and the pins assert the same values in both modes |
| Terminal output lines by kind | (a) | ANSI palette is the §6 exception, asserted at its cap (16) by the census; `DEFAULT_FG/BG` delegation asserted by name; panel classification spans read the now-getter aliases (§2.4); error leg follows `diffDel()` |
| Code / diff rendering in steps | (a) | As §5.2's diff/editor row |
| File rows / file badges in steps and diff index | (a) | Badge fills from the kept editor badge family; badge letters are the §6 white-ink exception, capped at 3 white/black sites in `NovaStepsView` by the census |
| Terminal input line + control-key buttons | (b) | Stay-dark chip tokens (`termChipBg` #424242 / `termChipAltBg` #2F2F2F, re-based §3.3) via getter aliases; Run-button white ink is the §6 exception |
| Terminal-mode chat behaviour | (b) | Surface is the terminal panel + chat thread (both accounted above); routing logic carries no colours |
| Documents viewer (bundled Markdown docs as pages) | (b) | `docText` / `mdDocsPage` → `text()` body, headings `text()` bold; `themes.md` itself ships in this set (29 docs, Vc92LaneH pins the set incl. `themes.md`) |
| Sites list page | (b) | `NovaScreens2.sitesPage` → screens' builders → tokens |
| Site detail / preview page | (c) | Chrome (title, frame) is (b)-class token construction and the ground now follows `bg()` (§2.5) — but the previewed content is the site's own HTML/CSS, not her palette; the surface as listed is provable only on the phone |

### 5.6 Group 6 — Notifications, self-healing, error / empty / loading (13)

| Surfaces (W2 §6) | Class | Evidence / token path |
|---|---|---|
| Self-heal / recovery reports (in-thread note lines) | (a) | Vc96SelfHeal fixtures pin report delivery into the thread; the visible surface is the note-line path (`text()` / semantic inks on the thread ground) |
| Error states in-thread (failed step, error notes) | (a) | `danger()` / `dangerBg()` pairings recomputed and pinned (§4); step fail state reads those tokens |
| Android notification: turn reply; reply acknowledgement; "wasn't sent" notice; "A card is waiting" notice; quick-reply input | (c) ×5 | Content is hers (title, text, small icon — the white notification icon exception, §6); rendering is the system shade / RemoteInput. No in-app renderer exists (W2 §9) |
| Notifications inbox page (in-app list) | (b) | `notificationsInbox` → screens' builders → tokens |
| Diagnosis UI | (b) | No separate screen exists (W2 §6 note): sessions report through chat note lines + the Logs & snapshots page, both accounted; logic carries no colours |
| Live view (auto-run live screen) | (b) | `autoLive` → screens' builders → tokens |
| Snapshot-restore confirmation (inline, archive page) | (b) | Inline expansion on `archivePage` → tokens; destructive wording in `danger()` |
| Generic empty states | (b) | One construction: `mutedText` → `muted()`; per-surface instances are accounted in their own groups |
| Generic loading states | (b) | Working dots (§5.2), Feeds refreshing (§5.1), attach-loading and picker refresh all read the same token set at build time |

### 5.7 Group 7 — Other screens (17)

| Surfaces (W2 §7) | Class | Evidence / token path |
|---|---|---|
| Account gate / login shell | (a) | ThemeFixture gate legs pin `resolveGateTheme()` following the pick (incl. System) with no literal mode assignment remaining; gate colours are getters over `NovaTheme` (`LOCK_*` aliases, W1 §1.3); system bars painted on both gate legs (§2.5) |
| Connectors home (tile grid + search) | (a) | UiFlat pins: tiles off the old blue (fallback is neutral `surfaceAlt` + `hairline` + `text()`), and the accent census enumerates this file's `LINK_BLUE` getter; brand tiles are the §6 exception (1 + 1, census-capped) |
| Account picker (avatar disc + name/email) | (b) | Gate getters → tokens; the disc fill is the §6 identity palette (data-driven by account index) |
| PIN entry | (b) | Gate getters → `text()` / `muted()` / `primary()` / `danger()` / `inputBg()` / `hairline()` |
| Create-account form | (b) | Gate getters as PIN entry; primary/alt buttons via the same aliases |
| Vault-down gate state | (b) | Gate getters → tokens; honesty line in `text()` / `muted()` |
| First-run setup flow | (b) | No dedicated screens exist (W2 §7 note): doors/prompts render inside the chat thread — Group 2 surfaces |
| Search page | (b) | `searchPage` → screens' builders → tokens |
| Her page | (b) | `herPage` → `herGround()` = `bg()` (a page ground, deliberately not elevated, W6 Job 4); cards via `flatCard`; avatar is artwork (§6) |
| People page; Person detail page; Languages page | (b) | `NovaScreens2` page builders → tokens |
| Connector detail page | (b) | `NovaConnectors.detail` → tokens (brand tile leg as home) |
| Logs & snapshots page | (b) | `archivePage` → tokens; near-cap warning in `warn()`; Restore/Export rows via screens' builders. (Its Settings door is §5.3) |
| Unknown-route fallback | (b) | Falls back to a chat note line — Group 2 note-line path |
| Biometric unlock prompt | (c) | System BiometricPrompt; no in-app renderer (W2 §9) |
| Launcher icon / app identity | (c) | OS canvas + artwork; does not theme-flip by design (§6) |

### 5.8 Totals

| Group | Surfaces | (a) | (b) | (c) |
|---|---|---|---|---|
| 1 — Tabs + shell | 19 | 5 | 14 | 0 |
| 2 — Chat details | 34 | 17 | 17 | 0 |
| 3 — Settings | 24 | 1 | 23 | 0 |
| 4 — Panel / sheets / dialogs | 18 | 3 | 13 | 2 |
| 5 — Coding / debugging | 9 | 4 | 4 | 1 |
| 6 — Notifications / healing / states | 13 | 2 | 6 | 5 |
| 7 — Other screens | 17 | 2 | 13 | 2 |
| **Total** | **134** | **34** | **90** | **10** |

Counting follows W2's lines (§5.0): the overflow menu's two W2
lines are counted in their own groups (Group 2's cross-reference
line and Group 4's full line, both class (a) on the same evidence),
and Group 3's Logs & snapshots door and Group 7's archive page are
two checklist lines for one builder, counted as listed, one in
each group, both class (b).

---

## 6. Exceptions list

Every entry in the census gate's exception table, with its reason,
plus the stay-dark families. Measured caps are the battery-2 census
values (§2.7). Nothing outside this list carries an executable
colour literal outside the token source.

| Exception | Where / cap | Reason |
|---|---|---|
| ANSI terminal palette (16 colours) + computed 256-colour cube/grey ramp | `NovaTermEmu.kt` — hex 16, calls 0 | A protocol palette: the values are what terminal programs ask for, not her theme. Mode-independent by design. Its default foreground/background are NOT exceptions — they delegate to the terminal tokens (§2.2). |
| Avatar identity colours (8) | `NovaLogin.kt` — hex 8 | Per-account identity colours, persisted by index in existing accounts. Re-valuing or reordering would recolour real users' tiles. Not theme tokens (stated in-file). |
| Avatar / brand initial ink (white) | `NovaLogin.kt` — W/B 3; `NovaConnectors.kt` — hex 1 (the white initial ink constant) | White initials on saturated identity/brand fills; the pairing is with the fill, not with a theme ground. |
| Connector brand colour (1 entry: the AgentMail tile) | `NovaConnectors.kt` — calls 1, hex 1 | Brand identity fill, worn with white initials. Unbranded tiles fall back to the neutral token set. The entry still carries the old teal value because it is that service's brand colour of record, not her accent — her accent no longer reads it. |
| Editor (VsCode) palette set (19 values + `STATUS_INK`) | Inside `NovaTheme.kt` (the token source; not census-capped) | The real-editor palette the steps boxes depict (§3.3). Stay-dark in both modes by the steps form of record. |
| Steps white inks (3 sites: badge letters ×2, files-bar primary text) | `NovaStepsView.kt` — W/B 3, calls 0 | White text on the editor badge fills and on the editor-accent status bar — pairings with stay-dark fills, kept with the steps form of record (W6, Job 5). |
| PDF export black | `NovaChatExport.kt` — W/B 1 | Black text drawn on the exported PDF page canvas. A print/export surface, not an in-app surface. |
| tabGlowHalo derived alphas (4 argb steps) | `NovaUi.kt` — calls 4 | Alpha steps (graded 0x59 → 0x1A → 0x00; flat 0x2E fallback) computed over `tabGlow()`'s own channels at call time. Derived from the token, not independent colours. |
| Terminal Run-button white ink (1 site) | `NovaTerminalPanel.kt` — W/B 1 | White ink on the stay-dark terminal accent button inside the always-dark panel. Capped at its measured count of 1 by the census fixture, with the reason recorded there (W8, §4B note): no lane was chartered to tokenise this one site; if a future lane does, the cap drops to 0. |
| Launcher background (#000000) | `res/values/ic_launcher_background.xml` — the only `<color>` resource | The adaptive launcher icon's OS canvas. Artwork, not a surface; does not theme-flip. |
| Vector placeholder fills (#FF000000 / #FFFFFF in `res/drawable/*.xml`) | 57 vector files; not gated | Tint shapes, not display colours: every in-app icon is tinted at its use site. Two by-design exceptions inside the family: the notification small icon (white on transparent; the system tints its alpha) and the GitHub mark's white fill in steps. |
| Stay-dark families (terminal / Monitor / chip neutrals) | `NovaTheme.kt` stay-dark tokens | Dark in both modes by standing owner orders; neutrals re-based onto the new dark family in vc99 (§3.3). Listed here so the exception is explicit, not discovered. |
| Logo / halo artwork values (`haloBlue`, `haloViolet`, logo PNGs) | `NovaTheme.kt` constants + assets | The pre-rendered logo artwork's own spectrum. Paints no surface (no live halo renderer exists); brand artwork the spec does not address. |
| Monitor driving pair (`driveBg` / `driveInk`) | `NovaTheme.kt` constants | A constant driving state with its own contrast record (7.71:1), unchanged per charter. |
| `Color.TRANSPARENT` sites | Panel/header gradient stop, dialog window clearing, press-state unpressed fill, steps tag fill | Clearing constants, excluded from the gate by construction: they remove colour rather than choose it. Each site was read and reasoned individually (W6, Jobs 1/4/5). |

---

## 7. Named residuals / untested

Everything in this section is unproven in this VM. None of it is
smoothed over, and none of it is covered by a fixture pass.

1. **Platform Dialog window chrome behind her content columns** —
   the dialog sites in `NovaMainActivity` (step detail, job-card
   edit, job-card when) and `NovaStepsView` (diff index): the
   columns wear the elevated ground, but the platform window's own
   background behind/around a column is not token-painted there
   (the attach dialog clears it to transparent; the others rely on
   the column filling the window). Pre-existing seam, unchanged by
   vc99 except that the columns now wear the new ground. Needs one
   both-themes look on device.
2. **AlertDialog title/message platform-rendered text** — the five
   painted dialogs (§2.5) have token-painted windows and buttons;
   their title, message and list-item text is still rendered by the
   platform in the phone's own theme colours. On a phone whose theme
   matches hers this reads correctly; on a mismatched phone it is
   the visible seam. The long-press item list is counted class (c)
   in §5 for exactly this reason.
3. **Transient splash-moment system bars** — `proceedSignedIn()`
   shows a brief splash before `buildFace()` applies the bars, so
   during that moment the bars wear whatever the previous face (or,
   on cold start, the platform default) left. Momentary; named, not
   fixed, to keep the lane's diff to its charter (W6, Risk 4).
4. **System-rendered surfaces with no in-app renderer** (W2 §9):
   the notification shade, the share sheet, photo/video/file
   pickers, the Camera app, permission dialogs, BiometricPrompt,
   the default-assistant role screen, and the home-screen pin
   confirmation. She controls only the content and icons she hands
   them. There is no Toast or Snackbar anywhere in the tree — all
   transient feedback is the in-thread note line — so no transient
   surface is missing from this list.
5. **Terminal panel open across a switch** — the panel object
   survives as a long-lived holder. Its aliases are now live getters
   (§2.4), which removes the known freeze mechanism, but a panel
   already open at the moment of a switch has not been exercised
   anywhere; the switch recreates the activity, and what the panel
   shows across that recreation is a device question.
6. **System pick + OS flip on device** — pick = System, then flip
   the phone's dark mode with Nova open and with Nova backgrounded
   (§1.3's new resume leg is written for exactly this). The seam is
   fixture-pinned; the flip itself has never been observed on a
   phone. The gate faces' System resolution under a flip is part of
   the same untested item.
7. **The `panelGround` elevated-tone blast radius — watch on
   device:** re-grounding that one factory moved every consumer at
   once. All are mechanism-covered (§5), but these specific surfaces
   should be looked at first on the phone, in both modes: the
   slide-over panel, the docked panel's outer frame, the chats
   panel's bottom row, the step-detail sheet, the diff index, the
   systems door, and the terminal panel's grip strip + header strip
   (those two strips follow the mode via `panelGround` today; only
   the terminal output area wears the stay-dark tokens).
8. **The chat overflow menu's card ground** — that one card wears
   `flatCard` (hence `card()` = the elevated step's token, reached
   by delegation) while neighbouring sheets name the elevated
   factory directly; the outcome is the same token today, but the
   construction difference is recorded (W6, Job 4) so a future
   `flatCard` change does not silently move a menu.
9. **Markdown link rendering on device** — the accent overlay's
   colour is proven at the span level; tap behaviour and underline
   rendering under the overlay are platform TextView behaviour and
   are unobserved (W7, Risk 3).
10. **Animations, clipping, touch targets in both themes** — the
    spec's test list includes navigation, animations, dialogs,
    inputs, code blocks and error states on real screens. Fixtures
    pin values and derivations; no animation, clipping or target
    size has been seen in either theme. The panel search pill's
    truncation behaviour is pinned as a layout budget, not observed
    as rendered text.

**DEVICE PROOF PENDING — both themes are proven only when his phone
shows them.** Every (c) surface, every item above, and the visual
truth of every (a) and (b) row in §5 stands under this line.

---

## 8. Gates

### 8.1 Battery of record (battery-2)

- **104 recorded suites, all ok — 6,032 PASS / 0 FAIL.** Grudge gate
  green (all 11 grudges CHECKED-PASS or RETIRED, recorded). Build-1
  green before it (bridge + NEEDED censuses PASS).
- Recorded suites went 102 → 104 with the two new vc99 suites (§8.2).
- The frozen APK was verified from the binary: identity, signer,
  manifest flag, document set and hashes as stated at the head of
  this report.

### 8.2 The two new suites

| Suite | Checks | Result (standalone and in battery-2) |
|---|---|---|
| `vc99-theme-check` (Vc99ThemeFixture) | **75** — mode seam (2), spec literals 14 tokens × 2 modes (28), no old-palette residue (14), in-fixture contrast pairings ×2 modes (14), unnamed-token relationships (4), selectedTab regression (6), preset retirement (7) | ALL PASS |
| `vc99-theme-census-check` (Vc99ThemeCensusFixture) | **33** — scope/anti-vacuity controls, per-file measured caps (§2.7), delegation and zero-literal assertions by name, synthetic-pattern controls | ALL PASS |

### 8.3 Pre-freeze corrections — count and record

All gate-expectation changes landed **pre-freeze**, each with its
reason recorded in-fixture in the lane's correction idiom. No gate
was edited after the freeze, and no correction weakened a check —
each re-pins the landed vc99 truth at the same strength, and the
W10 corrections carry mutation controls proving the corrected checks
still fail on a regressed copy.

- **W8 (fixtures lane): 8 fixtures corrected + 2 fixtures created**
  (the two new suites above) + the runner's compile/run lists
  extended. The corrected eight: ThemeFixture, Vc88ThemeFixture
  (rewritten — its whole subject was the old light palette),
  Vc66ThemeFixture, Vc67ThemeFixture, Vc73LookFixture,
  Vc69LegacyFaceFixture, Vc92LaneHFixture (expected documents
  28 → 29 for `themes.md`), Vc92LaneH's companion pins — plus four
  absorbed vc99-caused collisions found by running the corrected
  fixtures against the assembled tree (applyFromStore call-site
  distribution 1+2 → 2+1; the drawer-scrim pin moved to the token
  seam; the `card()` delegation pin moved to `surfaceElevated()`;
  the Vc73 argb pin corrected to exactly the two scrim tokens).
  Full record: `~/workspace/nova-vc99/workers/W8-FIXTURES.md`.
- **W10 (finisher, battery-1 failures): 4 failing groups
  dispositioned at the root — 5 files changed, 0 production files.**
  (1) UiFlatFixture: the accent census enumeration extended by the
  one chartered new site (the Markdown link overlay), by its exact
  construction. (2) Vc73DimOutFixture D5 ×2: scrim pins moved from
  the literal sites to the token seam, values byte-identical.
  (3) Vc93UiFixture A4-5: pin corrected to the getter form of the
  terminal chip aliases (the cached-at-init fix). (4) LoginFixture
  ×2: root-caused to the harness, not production — the fixture could
  silently read a stale lane's sources when launched outside the
  tree root; the stale fallback was removed entire and the runner
  now passes the tree explicitly. Every asserted string in group 4
  is unchanged. Full record, including the standalone reproductions
  and all four mutation controls:
  `~/workspace/nova-vc99/workers/W10-FIXES.md`. The lane fence
  carries the same list.
- Battery-1's remaining red was therefore: 1 + 2 + 1 + 2 failing
  checks across those four groups, all gate/harness-side, all
  closed pre-freeze. Battery-2 on the frozen tree is the green of
  record (§8.1).

### 8.4 Documentation validation gate

The vc98 documentation validation gate ran in battery-2 in **both
of its modes — source tree and inside the shipped APK — and both
are green** (`vc98-nomuse-docs-check` ok, `vc98-nomuse-apk-check`
ok). The shipped document set is 29 documents including the new
`themes.md`, with 0 hits for the gate's prohibited word in the
shipped documents. The documents lane's own pre-delivery grep of
its four owned files (themes.md, index.md, updates.md, and the
capabilities master) likewise returned 0 (W9, §6). Her documents
describe her two themes in her own terms throughout — her light
theme, her dark theme — with the full value sets, the one token
source, the switching behaviour, the stay-dark surfaces and the
preset retirement all stated in `themes.md`.

---

*End of report. Companion records: W1 inspection, W2 surface
checklist, W5 token core, W6 chat/panel, W7 settings/dialogs,
W8 fixtures, W9 documents, W10 finisher — all in
`~/workspace/nova-vc99/workers/`. DEVICE PROOF PENDING for
everything visual, per §7.*
