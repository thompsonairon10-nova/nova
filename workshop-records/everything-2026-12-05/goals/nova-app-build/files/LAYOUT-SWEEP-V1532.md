# LAYOUT DEFECT SWEEP — Nova phone v15.3.2 (vc69)

**Owner order:** 2026-11-17 15:26 EST ("go through the whole layout for defects… make sure everywhere is perfect"), after he spotted the Emergency builder page's stacked blue buttons pinching on his A16. **Fold-in order** 15:27 EST: "Lighten up the blue" — per-surface BLUE WEIGHT (primary-fill census) + BLUE SHADE (token vs hardcode) recorded throughout.
**Subject:** shipped `~/workspace/Nova-v15.3.2.apk` + tree `~/workspace/nova-vc69/tree/`. **Review only — nothing was changed.** This ledger is the layout fix spec for vc70.
**Method:** static evidence from the shipped tree's layout code, every surface enumerated from the manifest + `NovaMainActivity.show()` dispatch. Classes provable only on-device are named as device checks (§7). **Blockers: 0** — nothing is unrenderable. The disease is consistency: one spacing mechanism missing, primary fill over-used, and machine text leaking onto four surfaces.

**Totals: 82 surfaces enumerated · 105 distinct defects — 0 Blocker / 39 Major / 56 Minor / 10 Cosmetic.**

---

## 1. SURFACE CENSUS (the whole map)

**Entry points (manifest):** exactly 2 activities — `.NovaMainActivity` (every surface below lives inside it) and `.MainActivity` (vc69 T9 OAuth trampoline — no layout surface of its own; its old WebView face is deleted). Voice-session surface = system assistant UI (no in-app layout; nothing to sweep).

**Face & panels (13):** chat face (thread + composer + model bar + files pill + tab strip + floating logo), work panel (right/left dock), preview panel (right dock), terminal panel (bottom dock), AppFlow preview overlay, sign-in / account / app-lock gate (NovaLogin), model picker sheet, slash-command surfaces, briefing card, step box (in-chat), SSH sessions page, SSH profile editor, SSH terminal page.

**Settings (28):** index + brains, localModels, credentials (keys + login form), pairing (Link), permissions (approvals), appearance, memory, rollback, account, appLock, voice, assistant, notifications, homeScreen, wallet, report, help, updates, legal, shellPriv, deepening, appAccess, connectors (→ connector screens), health, **emergency (EB)**, devices, data, about.

**Screens & connectors (41):** chatsList (left panel: drawer + docked forms), herPage chrome, herMonitorPane, herIdentityPane, herProfileEdit, library, furniture (ideas/tasks/goals/people/tracked lists), connectors (legacy keys/notes), monitor shell, monitorSessionsInto, monitorInto, monitorScreen, autoLive, spacesList, spacePage, spaceNotesView, spaceFilesView, spaceMenu, searchPage, notificationsInbox, libraryHome, todayPage, projectPage, mdDocsPage, personPage, goalPage, trackedPage, goalsPage, peoplePage, languagesPage, sitesPage, sitePage, Connectors home, Connectors detail, googleConnectCard, gmailPage, gmailOAuthPage, plaidPage, googleCalendarPage, googleDrivePage, googleSheetsPage, googleDocsPage.

**Unenumerated: none.** Every `show()` key and every settings key resolves to a surface above.

---

## 2. THE SHARED LAYER — verified clean at the root, one mechanism missing

- **Tokens are the law, exactly.** `NovaTheme.kt`: both Professional palettes match MEMORY.md token-for-token (Midnight primary rgb(66,111,209) = #426FD1; White primary charcoal #252B35). `Radius` = 10/16/22/28/999, `Spacing` = 4/8/12/16/24/32 — both objects exact. Dark danger rgb(255,122,107) is a derived value (the dark danger token is defined by its bg in the spec) — recorded, not a defect. Terminal/Monitor stay-dark constants exact.
- **`NovaUi.button/input`** conform (primary fill + Radius.MEDIUM 16; secondary outlined; inputs Radius.MEDIUM, 12dp padding). **`NovaLayout.fit()`** reserves the chat minimum (140dp) and shrinks panels first; **`workPanelWidthDp`** can never return full width (Expand is capped at the lawful dock width). **`NovaInsets`** — one pure bottom-clearance decision, wired to every root. **Chat-bar invariant:** geometry computed once, panels resize around it (fixture-proven 42/42 in the vc69 battery).
- **THE MISSING MECHANISM (root of the owner's defect):** the button helpers — `NovaScreens.actionButton/secondaryButton/dangerButton` (NovaScreens.kt:244/268/285) and the settings copies — add buttons to their parent with **no layout params and no margins**. Spacing between stacked controls is entirely each caller's job, and most callers don't do it. **~28 named button pairs across the app touch with zero gap** (§4–§6). **Root fix for vc70: give the three helpers a default `bottomMargin = 8dp`** (one change closes most pairs at once); the per-site fixes in the ledgers remain as the checklist.

---

## 3. FACE & SHARED-LAYER LEDGER (chat face, NovaMainActivity / NovaUi / NovaLayout)

| # | Surface | Location | Class | Evidence | Sev | Exact fix |
|---|---|---|---|---|---|---|
| F-1 | Chat face — floating logo working glow | NovaMainActivity.kt:1561-1564 | BLUE SHADE (hardcode) | Glow tinted `Color.argb(153, 80, 150, 255)` — rgb(80,150,255) is brighter/more saturated than the token rgb(66,111,209), hardcoded. NovaUi.haloBitmap (NovaUi.kt:175-196) also paints the retired bright spectrum (argb(110,41,121,255), argb(46,0,194,255)). | Major | Tint from the token: `Color.argb(153, 66, 111, 209)` (or `NovaTheme.primary()` with alpha 153); halo gradient stops → token family (primary alpha 110 → transparent; drop the cyan stop or map to accent). |
| F-2 | Chat face chrome | NovaMainActivity.kt:857/1711, 1109, 1166, 3425/3444, 3531; const :2915 | SPACING (class) | Off-scale micro-paddings: top bar bottom 6dp; files pill inner 13/7; composer card 10/8/18/8; link/send chips 14/7; option chips 11/8; `MESSAGE_BLOCK_GAP_DP = 26`. Cosmetic individually; collectively the face drifts off the grid its own panels use. | Minor | Snap: top bar bottom 6→8; pill 13/7→12/8; composer card → (12,8,16,8); chips 14/7→12/8; option chips 11/8→12/8; MESSAGE_BLOCK_GAP_DP 26→24. |
| F-3 | NovaUi dead paint | NovaUi.kt (userBubbleGradient), NovaTheme.kt (tabLit, tabGlow, haloBlue, haloCyan, bubbleStart) | BLUE SHADE (hygiene) | `userBubbleGradient` (bright spectrum rgb(46,107,255)→rgb(138,63,252)) has **zero call sites**; tabLit/halo tokens defined, never rendered. Dead bright-blue paint is how a retired shade comes back. | Cosmetic | Delete userBubbleGradient + bubbleStart/bubbleEnd; delete or wire tabLit/tabGlow/halo tokens (they duplicate accent/success). |

**Face clean bills:** summons icons 32dp ✓; terminal button 28dp ✓; tab strip = 5 flat 26dp glyph cells, labels only as content descriptions ✓ (owner-approved form); floating logo **cannot** overlay any non-chat page in v15.3.2 (visibility predicate requires screen == "chat", no overlay, no side panel — NovaLayout.kt:158-166) and hides the moment a panel opens ✓ — **the logo-over-EB-text class from his v15.3.1 screenshot is closed in the shipped file** (on chat it sits top-centre over the thread by design, DP-18, with the thread's top inset as its clearance — device check §7). Work-dim (argb(115,0,0,0) ≈ 45% black over the chat column while she works) is DP-10 by design — census note, not a defect. Menu button is a filled composerFill circle per current code (an older comment block quotes a superseded hairline spec — comment drift only).

---

## 4. SETTINGS LEDGER (NovaSettings.kt + NovaSettings2.kt; EB page is §6)

**Global for both files: ZERO hardcoded colours** — every colour call is `act.theme.*` / `NovaTheme.*` (grep-verified). BLUE SHADE clean; THEME PARITY clean. "Primary" below = `actionButton`.

| # | Surface | Location | Class | Evidence | Sev | Exact fix |
|---|---|---|---|---|---|---|
| S-1 (=A-1) | ALL settings pages | NovaSettings.kt:138; NovaSettings2.kt:33 | SPACING | Shared `scrollBox` pads `14/10/14/16` — 14 and 10 off-scale; every settings page inherits it. | Major | Both copies → `setPadding(16, 12, 16, 16)`. |
| S-2 | Settings index | NovaSettings.kt:160-161,178,184 | SPACING | Card margins 6/6; row padding 14/13/12/13; hairline indent 52 — all off-scale. | Minor | Margins 8/8; row padding 16/12/16/12; hairline indent = 16+22+16 = 54 from named constants. |
| S-3 | Index — logout confirm | NovaSettings.kt:251,255,260 | SPACING (pinch) | `dangerButton("Log out")` then `actionButton("Cancel")` back-to-back in the card — the two full-width buttons touch. | Major | "Cancel" `topMargin = 8dp`. |
| S-4 | localModelsPage | NovaSettings.kt:473-499,508-526 | SPACING (pinch, horizontal) | "Verify checksum"+"Use as my local brain" (and the download-branch pair) added to one row with no margin/weight — touch, and can overflow a narrow phone. | Major | Second button `leftMargin = 8dp`; both buttons weight 1f. |
| S-5 | keysPage | NovaSettings.kt:652,664 | SPACING (pinch) | Per key slot (×8): "Save (encrypted)" then "Remove this key", nothing between. | Major | "Remove this key" `topMargin = 8dp`. |
| S-6 | keysPage | NovaSettings.kt:684,717 | SPACING (pinch) | "Test GitHub connection" then "Test connection (current provider)" — consecutive, touch. | Major | 8dp spacer/margin before the second. |
| S-7 | keysPage logins | NovaSettings.kt:724-738 | SPACING (pinch, horizontal) | "Edit"+"Remove" in one row, no margin. | Minor | "Remove" `leftMargin = 8dp`. |
| S-8 | **keysPage** | NovaSettings.kt:652,741,783 | **BLUE WEIGHT** | **9 static primaries** — "Save (encrypted)" ×8 slots + "Add a login" — plus a 10th ("Save login") when the form opens. The wall-of-blue champion of the app. Per-section count is 1; per-page 9–10. | Major | Demote per-slot "Save (encrypted)" to secondary; keep primary on "Add a login" only → page total ≤2. |
| S-9 | keysPage login form | NovaSettings.kt:770,775,780 | SPACING (pinch) | Site/user/pass inputs back-to-back; `styledInput` adds no margins — the three boxes touch. | Minor | 8dp top margin on user + pass inputs. |
| S-10 | pairingPage (Link) | NovaSettings.kt:846,901,919,936,955 | BLUE WEIGHT | Up to **5 primaries on one page** (Connect to PC / Connect — tunnel / Pair / Check the phone book / Save phone book), one per section. | Major | Primary on "Pair" only (+ "Connect to PC" when paired-but-offline); demote the other three to secondary → ≤2. |
| S-11 | pairingPage | NovaSettings.kt:884-901,919-929,955-960 | SPACING (pinch ×3) | Save-tunnel-key → Disconnect/Connect; Pair → Unpair; Save phone book → Use automatic. All touch. | Major | 8dp top margin on each second button. |
| S-12 | pairingPage | NovaSettings.kt:819-840,859-875 | TEXT | Status renders raw transport state: `Last connection error: $linkError` (raw stream error string), tunnel `detail`/`endpoint`/`road` concatenated raw; the 44-char base64 tunnel public key rendered as one unbroken string. | Minor | Map errors/details to fixed plain sentences; chunk the key in 4-char groups or a selectable field. |
| S-13 | healthPage | NovaSettings.kt:1128,1137,1154 | BLUE WEIGHT + pinch | 2 primaries in one unnamed block ("Install Health Connect" + "Connect Health Connect"), consecutive so they also touch; below, the read loop adds **9 secondary buttons back-to-back** (8 touching pairs). | Major | Demote Install → secondary + 8dp margin; in the loop, every button after the first gets `topMargin = 8dp` (or render as rows). |
| S-14 | healthPage | NovaSettings.kt:1157 (also 1133,1143) | TEXT (raw JSON) | `out.text = "$label: $json"` — the raw HealthBridge JSON payload rendered verbatim; `e.message` reaches the UI in two error lines. | Major | Parse and render named plain fields ("Steps: 8,214 over the last 7 days"); fixed error sentences. |
| S-15 | dataPage | NovaSettings.kt:1351-1408,1430-1456,1472-1485 | BLUE WEIGHT + pinch | "Recovery file" section holds 2 primaries ("Save a recovery file" + "Restore…"), consecutive = touching; "Export my data (plain)" → "Clear chat & action history" touch; confirm row Yes/No touch. | Major | Demote "Restore…" → secondary; 8dp margins on Restore / Clear / confirm-row Cancel. |
| S-16 | dataPage | NovaSettings.kt:1389-1401,1439-1449,1477-1478 | GEOMETRY + TEXT | Async "Share…" buttons are appended at the **very bottom of the page** (below "Forget everything"), not under their own sections; `status.text = r` renders the bridge's `clearAllData()` return verbatim; two `e.message` leaks. | Minor | Insert Share directly after its action button; map bridge returns to fixed sentences; drop `e.message`. |
| S-17 | devices / about / deepening rows | NovaSettings.kt:1338,1520-1521; NovaSettings2.kt:1001 | GEOMETRY (touch target) | `NovaScreens.row` with empty sub ≈ 37–38dp tall — under the 40dp floor (root: row's 9dp vertical padding, see A-2). | Minor | Row vertical padding 9→12dp (title-only ≈44dp) or give the rows real sub-lines. |
| S-18 | appAccessPage | NovaSettings.kt:1056-1058 | TEXT / GEOMETRY | Every app is a bare `bodyText("label — packageName")` — no row/card construction like sibling list pages; long dotted package names untruncated. | Cosmetic | Render via `NovaScreens.row` with the package name as the muted sub-line. |
| S-19 | memoryPage | NovaSettings2.kt:70-201 | SPACING (pinch, horizontal ×4 rows) | Edit+Delete; Save+Cancel; Yes-delete+Cancel; Yes-forget+Cancel — second button in every row touches the first. (Blue weight OK: 1 primary.) | Major | `leftMargin = 8dp` on the second button in all four rows. |
| S-20 | rollbackPage | NovaSettings2.kt:238-290 | SPACING + grouping | Both confirm rows' buttons touch; each snapshot's full-width "Delete this save" sits ungrouped between snapshot N and N+1 and reads as belonging to either. | Major | 8dp left margins on both Cancels; wrap each snapshot (row + buttons) in one card, Delete inside its own snapshot's group. |
| S-21 | accountPage | NovaSettings2.kt:347-408 | BLUE WEIGHT + pinch | **3 primaries** (Save Firebase override / Save timezone / Save profile); the last two are **both in the "Timezone" section** and consecutive = touching; the two Firebase inputs also touch. ("Save profile" already saves the timezone — "Save timezone" is a duplicate commit.) | Major | Delete "Save timezone" (or demote to secondary); 8dp top margin on the second Firebase input. |
| S-22 | appLockPage | NovaSettings2.kt:499,504 | SPACING (pinch) | Current-PIN and new-PIN inputs back-to-back, touch. | Minor | 8dp top margin on the new-PIN input. |
| S-23 | voicePage | NovaSettings2.kt:564-604 | TEXT + placement | Voice rows are titled with the **raw system voice identifier** (`v.name`); rows land at the **bottom of the page** (async callback appends after the synchronously-added "Picked voice:" line), not under the button that produced them. | Minor | Title rows with locale display name + quality (keep `v.name` as stored value only); insert rows immediately after the status view. |
| S-24 | assistantPage | NovaSettings2.kt:610,623 | SPACING (pinch) | "Request the role" (primary) then "Open Android's assistant settings" — touch. | Major | 8dp top margin on the secondary. |
| S-25 | notificationsPage | NovaSettings2.kt:672-706 | BLUE WEIGHT + pinch | Two test-notification secondaries touch; primaries are dynamic — "Allow notifications" + **one primary "Cancel this reminder" per scheduled reminder** in a single section (≥2 reminders = >1 primary in the section, page >2). Bridge return rendered verbatim in the test note. | Major | 8dp margin on the second test button; demote per-reminder Cancel → secondary; fixed sentence for the bridge return. |
| S-26 | homePage | NovaSettings2.kt:754,762 | GEOMETRY + TEXT | Pinned shortcut uses the platform `ic_dialog_info` icon instead of Nova's own icon; failure line renders `e.message`. | Cosmetic | Use Nova's launcher/logo drawable; fixed failure sentence (keep the fallback wording). |
| S-27 | reportPage | NovaSettings2.kt:819,825,842 | SPACING + TEXT | Two inputs touch; saved reports render `take(140)` — **truncated at 140 chars with no ellipsis** and no way to see the rest on the page. | Minor | 8dp margin on the second input; append "…" when truncated. |
| S-28 | updatesPage | NovaSettings2.kt:916,925-926 | TEXT (overflow) | The signer SHA-256 renders as a **64-char unbroken hex string, twice** (body + muted), non-selectable; the fallback value embeds `e.message`. | Minor | Body shows the short form only; full hash chunked in 4-char groups in a selectable field or behind a tap; fallback = "(unreadable)". |
| S-29 | shellPrivPage | NovaSettings2.kt:945-991 | BLUE WEIGHT + pinch + TEXT | **3 primaries** (Pair with Shizuku / Pair with port + code / Begin a session); **three buttons stack with zero gap** in "Session" (Begin → End → Revoke); port/code inputs touch; every action assigns the **raw bridge return string** to the UI (8 sites) + one `e.message` fallback. | Major | Demote "Pair with port + code" → secondary (≤2); 8dp margins on the three Session buttons + code input; map bridge returns to fixed plain sentences. |
| S-30 | deepeningPage | NovaSettings2.kt:1013-1039 | BLUE WEIGHT + truncation | The Reflection loop adds **one primary "Approve into AGENTS.md" per journal candidate, up to 8 — all in one section**. Candidate text `take(200)` / bodies `take(300)`, truncated with no ellipsis. | Major | "Approve…" → secondary (0 primaries on the page; approval is not the page's main commit); append "…" on truncation. |

**Settings clean bills:** appearancePage (the model page — all spacing via `NovaTheme.Spacing` tokens, Radius.MEDIUM; 0 primaries), brainsPage, approvalsPage, walletPage, helpPage, legalPage — no page-local defect; all still inherit S-1.

---

## 5. SCREENS & CONNECTORS LEDGER (NovaScreens.kt / NovaScreens2.kt / NovaConnectors.kt)

Full per-site evidence: the sweep working file `layout-sweep-screens-connectors.md` (agent workspace). "Primary" = actionButton fills (+ custom primary fills marked *).

### 5a. Spacing — off-scale values
| # | Surface | Location | Evidence | Sev | Exact fix |
|---|---|---|---|---|---|
| A-1 (=S-1) | ALL scrollBox surfaces in all three files | NovaScreens.kt:206; NovaScreens2.kt:30; NovaConnectors.kt:37 | Same `14/10/14/16` padding, triplicated (with the two settings copies = **five sites, one defect**). | Major | All → `16/12/16/16`. |
| A-2 | Shared helpers section/row/bodyText/mutedText | NovaScreens.kt:214,221,234,240 | section top 14; row vertical 9; bodyText vertical 3; mutedText vertical 2. | Major | 14→16; 9→8; 3→4; 2→4. |
| A-3 | chatsList panelCaption | NovaScreens.kt:464 | top 14. | Minor | 14→16. |
| A-4 | chatsList create-space row/explainer | NovaScreens.kt:594,643,667 | vertical 6; top 10; spacer 10. | Minor | 6→8; 10→12; 10→8. |
| A-5 | chatsList panel rows (tab/action/space/side-chat) | NovaScreens.kt:707,783,808,866; 730,792,840,883; 737 | rows pad 13 vertical; label leftMargin 14; reorder button padding 9/7. | Minor | 13→12; 14→12; reorder → (8,8,8,8). |
| A-6 | chatsList panelBottomRow | NovaScreens.kt:981,987,991 | row 14 horizontal; Search pill 18 horizontal; label margin 9. | Minor | 14→16; 18→16; 9→8. |
| A-7 | Monitor chrome helpers | NovaScreens.kt:1222,1249 | status vertical 6; pill button vertical 9. | Minor | 6→8; 9→8. |
| A-8 | herPage two-view pill segments | NovaScreens.kt:1368 | segment vertical 10. | Minor | 10→8. |
| A-9 | herPage herChatsList rows + careTag | NovaScreens.kt:1522,1563,1583 | rows 14 horizontal; wrap bottom 10; careTag 7/2. | Minor | 14→16; 10→12; careTag → (8,4,8,4). |
| A-10 | herMonitorPane frame/status/pill | NovaScreens.kt:1612-1715 | frame top 14; centre 20; status margins 10; pill padding 7; pill margins 10. | Minor | 14→16; 20→24; 10→12; 7→8; 10→12. |
| A-11 | furniture toggle/delete glyphs; spaceNotes delete glyph | NovaScreens.kt:2172,2181,2921 | glyph padding vertical 6 (also touch-target H-2). | Minor | → (12,12) padding (fixes A-11 + H-2 together). |
| A-12 | monitorScreen control pill | NovaScreens.kt:2569,2598,2599,2606 | pill padding 7; button margins 3; pill bottom 20. (Status bottom 84 / paste-card bottom 150 are derived clearances — restate as pillHeight+Spacing.XL; Cosmetic.) | Minor | 7→8; 3→4; 20→24. |
| A-13 | spaceMenu icon-picker cells | NovaScreens.kt:3014 | cell horizontal 6. | Cosmetic | 6→8. |
| A-14 | Connectors home | NovaConnectors.kt:247-398 | row vertical 11; featuredRow horizontal 14; card bottom 14; searchRow 14/0/6/0; search input vertical 10; seg padding 3; group head 10/6. | Minor | 11→12; 14→16; 14→12; searchRow → (16,0,8,0); 10→8; 3→4; head → 12/8. |

### 5b. Zero-gap button pairs (pinch) — all fix = 8dp margin/spacer on the second control
| # | Surface | Location | Pair | Sev |
|---|---|---|---|---|
| B-1 | chatsList create-space form | NovaScreens.kt:613,627 | Create space \| Cancel (horizontal) | Major |
| B-2 | herMonitorPane control pill | NovaScreens.kt:1679-1715 | **Take over \| Copy \| Paste — all three touch inside the pill** | Major |
| B-3 | herMonitorPane + monitorScreen paste cards | NovaScreens.kt:1653ff,2536ff | Send \| Use phone clipboard | Minor |
| B-4 | furniture due-date row | NovaScreens.kt:2210,2231 | Save due date \| Clear | Minor |
| B-5 | monitorSessionsInto rows | NovaScreens.kt:2318,2341 | Rename \| Delete (per session) | Minor |
| B-6 | monitorInto | NovaScreens.kt:2394,2408 | Connect now \| Disconnect | Minor |
| B-7 | spacePage view switch | NovaScreens.kt:2862-2878 | **Notes \| Files \| Media — three buttons, all touch** | Major |
| B-8 | spacePage footer | NovaScreens.kt:2881,2885 | Ask Nova about this in Chat (primary) \| ← All spaces | Minor |
| B-9 | spaceMenu icon grids | NovaScreens.kt:2993ff,3010ff | Emoji buttons + rows touch both directions; line-icon cells likewise | Minor |
| B-10 | spaceMenu delete confirm | NovaScreens.kt:3079,3088 | Yes, delete \| Cancel | Minor |
| B-11 | libraryHome tile grid | NovaScreens2.kt:61-90 | Two tiles per row touch; the three rows stack with zero vertical gap | Major |
| B-12 | personPage forget confirm | NovaScreens2.kt:331,340 | Yes, forget \| Cancel | Minor |
| B-13 | trackedPage item rows | NovaScreens2.kt:501,510 | Next status \| Delete (per item) | Minor |
| B-14 | goalsPage goal rows | NovaScreens2.kt:555,563 | Mark done/Reopen \| Delete (per goal) | Minor |
| B-15 | googleConnectCard | NovaConnectors.kt:606,609 | Connect via browser \| Connect via Android (vertical; also D-1) | Major |
| B-16 | Connectors detail (provider) | NovaConnectors.kt:477,490 | Connect/Replace the key (primary) \| Disconnect (danger) | Minor |
| B-17 | Connectors detail (google seam) | NovaConnectors.kt:664 → 508-511 | Card's primary … then Load events / List files / Open Sheets / Open Docs immediately — touch across the function seam | Minor |

### 5c. Radius off-scale
| # | Surface | Location | Evidence | Sev | Fix |
|---|---|---|---|---|---|
| C-1 | chatsList selected rows | NovaScreens.kt:708,870 | rounded radius 14 | Minor | 14→16 |
| C-2 | herPage chat rows | NovaScreens.kt:1521,1551 | radius 14 | Minor | 14→16 |
| C-3 | Monitor paste cards | NovaScreens.kt:1653,2536 | radius 14 | Minor | 14→16 |
| C-4 | spacePage active view tab | NovaScreens.kt:2868 | radius 20 | Minor | 20→16 |
| C-5 | spaceMenu line-icon cells | NovaScreens.kt:3015 | radius 12 | Cosmetic | 12→10 |
| C-6 | herIdentityPane careTag | NovaScreens.kt:1577 | radius 6 | Cosmetic | 6→10 |
| C-7 | libraryHome tiles | NovaScreens2.kt:65-67 | radius 14 | Minor | 14→16 |
| C-8 | Connectors home group cards | NovaConnectors.kt:303 | radius 24 (a spacing value, not a radius) | Minor | 24→22 |

### 5d. Blue weight violations
| # | Surface | Location | Evidence | Sev | Exact fix |
|---|---|---|---|---|---|
| D-1 | Connectors detail → googleConnectCard | NovaConnectors.kt:606,609,634,664 | **4 primaries on one surface**, two of them back-to-back **in the same section** (Connect via browser + Connect via Android), plus "Save the drive sign-in" and "Drive the one-time Google setup…". In White mode: four charcoal blocks — same weight problem. | Major | Keep ONE primary (Connect via browser); demote the other three to secondary. |
| D-2 | goalPage | NovaScreens2.kt:379,412,431,448 | **4 primaries** (Save due date / Save notes / Add sub-goal / Add entry), one per section. | Major | Keep one primary; demote the other three to secondary. |
| D-3 | herProfileEdit | NovaScreens.kt:1989,2024,2051 | **3 primaries** (Save profile / Change PIN / Link Google sign-in). | Major | Keep Save profile; demote Change PIN + Link Google to secondary. |
| D-4 | herIdentityPane | NovaScreens.kt:1786,1876,1826 | 2 primaries (Save / Save SOUL, editor-conditional) **plus** a third primary fill: the selected Appearance segment wears a full primary fill (:1826). Total primary fills = 3. | Minor | Appearance active segment → secondaryFill + primary-coloured text/border (a selected state, not a primary action). |
| D-5 | spacePage + spaceNotesView (one screen) | NovaScreens.kt:2868*,2881,2890,2897 | Active view tab wears a primary fill*, plus primaries "Ask Nova about this in Chat", "＋ Add a note", and "Save the note" = up to 4 primary elements on one screen. | Major | Add-a-note → secondary; view-switch active state → segOn-style token treatment; keep Save the note as the notes view's sole primary. |
| D-6 | projectPage | NovaScreens2.kt:203,213 | 2 primaries (Save the plan / Run-build) — within limits, separate blocks; recorded ambiguity only. | Cosmetic | Optional: demote Save the plan → secondary. |

Within limits (recorded): monitorSessionsInto 2 (separate sections); gmailPage max 1 simultaneous (branches exclusive); detail provider branch 1; spacePage error branch 1.

### 5e. Hardcoded colour / blue shade
| # | Surface | Location | Evidence + verdict | Sev | Exact fix |
|---|---|---|---|---|---|
| E-1 | herPage pills + herChatsList rows | NovaScreens.kt:413,416 | `pillGlassFill/glassStroke` = argb(46/140, **66,111,209**) — literal Midnight blue in **both modes**. In White mode the tint/stroke should follow the White accent rgb(49,93,156) (#315D9C). Hardcode + mode-flip defect. | Major | Build from the token: argb(46, red/green/blue of `NovaTheme.accent()`), alpha 140 likewise (careTag :1577 already does this pattern from warn()). |
| E-2 | herMonitorPane + monitorScreen driving state | NovaScreens.kt:1432,2633 | Takeover-while-driving fill = `NovaTheme.primary()` — correct blue in Midnight, but in **White mode it becomes charcoal #252B35 on the stay-dark stream** (near-invisible). Monitor chrome is the stay-dark exception; its driving blue must not mode-flip. | Major | Driving fill → constant rgb(66,111,209) as a new mon* constant, both call sites. |
| E-3 | Monitor paste-input hint (both surfaces) | NovaScreens.kt:1659,2542 | `setHintTextColor(Color.rgb(169,198,242))` — literal duplicate of the stay-dark pale-blue token. Substance right, form hardcode. | Minor | `NovaTheme.termAccent()`. |
| E-4 | monitorScreen centre text + ground | NovaScreens.kt:2490; 2469-2476 | Centre rgb(215,227,248) = literal duplicate of monStatusInk; ground `Color.BLACK` ×3 ≠ Midnight bg #090B10. | Cosmetic | Centre → monStatusInk(); ground → `NovaTheme.termBg()`. |
| E-5 | White-ink literals on primary fills (×5) | NovaScreens.kt:956,1433,2634,2869; NovaConnectors.kt:213 | `0xFFFFFFFF` literals where the onPrimary token exists. Substance correct in both modes. | Cosmetic | `NovaTheme.onPrimary()` at all five sites. |
| E-6 | Connectors brand tiles — CENSUS | NovaConnectors.kt:160-172, 205-218 | 13 brand rgb literals (gmail 196,69,47; instagram 193,53,132; googlecalendar/googledocs 37,99,235; googledrive 21,128,61; googlesheets 22,163,74; plaid 17,24,39; github 31,41,55; provider-google 66,133,244; provider-openrouter 100,116,139; provider-abliteration 124,58,237; provider-parasail 14,116,144; provider-bailian 255,106,0). **Verdict: legitimate brand marks** — small initial tiles only (40dp list / 52dp featured+detail), flat fill + white initials, never buttons, never primary fills; the row action is accent-coloured TEXT via the token (clean). Mode-invariance correct for brand identity. Blues (37,99,235) and (66,133,244) ≠ primary (66,111,209) — acceptable on tiles, must never be reused as UI blue. **One real defect:** branded tiles get no hairline stroke, so the near-black plaid/github tiles have no visible edge on Midnight cards #141923. | Minor (edge only) | brandTile: `NovaUi.rounded(brand, 10, act, act.theme.hairline)` for branded tiles too. |

Sanctioned exception, CLEAN: the mon* Monitor set (NovaScreens.kt:422-428) — constant Midnight glass per the stay-dark exception. NovaScreens2.kt has **zero** Color literals. All other colour in scope flows from tokens.

### 5f. Overlap / occlusion
| # | Surface | Location | Evidence | Sev | Fix |
|---|---|---|---|---|---|
| F-1s | herMonitorPane stream overlays | NovaScreens.kt:1640-1646,1677-1715 | Status pill (bottom-left, unbounded width) and control pill (bottom-right) share the stream frame's bottom band — a long status line runs **under/behind the control pill**; text occluded by chrome. | Minor | Constrain status width (frame − pill − 24dp) + ellipsize, or stack it above the pill as monitorScreen does (bottom 84). |
| — | monitorScreen overlays | NovaScreens.kt:2527,2557,2606 | CLEAN by construction: status centred at bottom 84 (above the pill), paste card at bottom 150, exit circle top-left — no two chrome elements share a band. | — | — |
| — | herMonitorPane paste card | NovaScreens.kt:1653ff | CLEAN: the card is in the scroll column here, not over the stream. | — | — |
| — | chatsList drawer | NovaScreens.kt:489ff; NovaMainActivity.kt:2373,2391 | CLEAN: slide-over = scrim argb(120,0,0,0) + width min(84%, 340dp) — partial width, dock law complies; docked form has no scrim/takeover; the panel bottom row is a sibling under the ScrollView, never floats over list content. | — | — |

### 5g. Text — raw internals, truncation, empty states
| # | Surface | Location | Evidence | Sev | Exact fix |
|---|---|---|---|---|---|
| G-1 | sitePage | NovaScreens2.kt:684 | `bodyText("QA rubric: ${qa}")` — `qa` is a JSONObject: **raw JSON rendered as UI text**. | Major | Render named fields (score/verdict lines) or omit; never interpolate a JSONObject. |
| G-2 | gmailPage (app-password branch) | NovaConnectors.kt:751,768,783,805,847 | `r.optString("error", r.toString())` ×5 — with no "error" key, the **entire raw JSON result object** (potentially including message data) becomes the status/inbox text. | Major | Fallback → fixed plain sentence at all five sites (gmailOAuthPage already does this correctly). |
| G-3 | monitorInto | NovaScreens.kt:2388-2455 | Internal strings as UI: "State: ${state} · transport ${transport} · auth ${auth}", "road: …", Recent-PC-jobs rows expose raw job **ids** + raw state enums. | Minor | Map state/transport/auth to plain words; drop the raw job id (or label it "Job <short ref>"). |
| G-4 | Shared row() → library, search results, people, detail rows, sessions, Screens2 rows | NovaScreens.kt:218-230 | Title/sub TextViews have **no maxLines and no ellipsize anywhere in the chain** — long titles/names wrap to unbounded multi-line rows; row heights vary wildly. | Minor | row(): title maxLines=1 ellipsize END; sub maxLines=2 ellipsize END. |
| G-5 | chatsList panelSpaceRow/panelTabRow/panelActionRow | NovaScreens.kt:837,728,790 | `maxLines = 1` set but **ellipsize never set** — long names hard-clip mid-glyph, no ellipsis (panelSideChatRow sets both — visible inconsistency within one panel). | Minor | Add `ellipsize = TruncateAt.END` at all three sites. |
| G-6 | Connectors home connectorRow | NovaConnectors.kt:247-266 | Name TextView (weight 1f) no maxLines/ellipsize; a long name wraps and compresses the "Connect/View" action. | Minor | Name maxLines=1, ellipsize END. |
| G-7 | Empty-state microcopy | NovaConnectors.kt:731; NovaScreens2.kt:120 | "Bridge unavailable." (terse/technical); an internal slash-command syntax exposed in the designs empty state. Every other empty state in scope is plain and honest. | Cosmetic | Plain sentences: bridge → "Nova's bridge is not running on this phone, so Gmail cannot be reached."; designs → "No designs yet — ask Nova to brainstorm an idea in Chat." |

### 5h. Geometry / parity / her-page structure
| # | Surface | Location | Evidence | Sev | Fix |
|---|---|---|---|---|---|
| H-1 | chatsList reorder ↑/↓ buttons | NovaScreens.kt:737 | Padding (9,7) + 18dp icon ≈ 36×32dp target, **< 40dp**. | Minor | Padding → (12,12,12,12). |
| H-2 | furniture ✓/✕ + spaceNotes ✕ glyphs | NovaScreens.kt:2172,2181,2921 | ≈32×28dp targets, **< 40dp** (see A-11). | Minor | Padding → (12,12,12,12). |
| H-3 | monitorScreen exit circle | NovaScreens.kt:2511 | 38×38dp, **< 40dp** (glyph 17dp vs Her's 19dp-in-46dp ✕). | Minor | 38→46dp (matches the Her chrome family). |
| H-4 | Connectors home seg tabs + See all/Show less | NovaConnectors.kt:365,405ff | Seg labels ≈37dp tall (borderline); "See all ›"/"Show less ›" are bare 14sp TextViews ≈20dp tall targets. | Minor | Seg vertical padding 8→12; See-all/less get padding (8,12,8,12). |
| H-5 | Her page structure vs law | NovaScreens.kt:1253-1381 | COMPLIANT: avatar/logo 44dp + name + live status ✓; ✕ top-left 46dp ✓; share top-right 46dp ✓; pill has **exactly two** views ✓; Monitor pane full-bleed with only the control pill (+ status pill, F-1s) ✓. One note: the two pill segments are **icon-only** (20dp glyphs; names exist only as contentDescriptions); height = exactly 40dp (at the floor). | Cosmetic | Owner's call: add "Monitor"/"Identity" text labels beside the glyphs, or accept icon-only as the DP-11 form. |
| H-6 | Icon sizes — otherwise clean | — | Panel family uniform: 26dp glyphs in all panel rows, 24dp in 52dp bottom-row circles, 20dp search; connectors tiles 40/52 two-tier. No other scatter. | — | — |
| H-7 | Mode parity — otherwise clean | — | Apart from E-1/E-2, every surface reads tokens and flips correctly. | — | — |

---

## 6. EMERGENCY BUILDER PAGE + PANELS LEDGER

### 6a. Emergency builder page (NovaSettings.kt emergencyPage ~:1170-1252) — the type specimen from his screenshot
| # | Class | Evidence | Sev | Exact fix |
|---|---|---|---|---|
| EB-1 | TEXT (raw JSON) | The readiness line renders the probe object itself: `` `probe.v.toString().take(400)` `` as muted text (~:1189) — the raw JSON blob in his screenshot (`{"jdkDir":true,…}`). The page's own state strings (NovaEmergency.stateText/readinessString, NovaEmergency.kt:166) are plain language — clean. | Major | Render the probe as named labelled rows (JDK / Gradle / Android platform / D8 / APK signer / Keystore / Warm build / Sample app — Ready / Not yet), or drop the probe line; never render the object. |
| EB-2 | BLUE WEIGHT + pinch | **Three primaries on one page** ("Prepare the toolchain" / "Build the sample app" / "Install the sample app"); Build + Install are added consecutively with zero gap — the pinched seam in his screenshot. | Major | Prepare stays primary; Build + Install → secondary; 8dp gap between Build and Install (or the §2 helper-margin root fix). |
| — | Clean parts | Workspace file list renders as plain rows; the DOWN/readiness wording is honest plain language; page inherits S-1's scrollBox padding. | — | — |

### 6b. Panels, pickers, login, briefing, step box, SSH (hand-built surfaces)
| # | Surface | Location | Class | Evidence | Sev | Exact fix |
|---|---|---|---|---|---|---|
| P-1 | Preview panel | NovaPreviewPanel.kt:159-183 | THEME PARITY | Token capture inconsistency: PANEL_CARD / PANEL_TILE / INK / ACCENT / WARN / SYN_KW / SYN_STR / SYN_FN / SYN_NUM are `private val` **snapshots** of NovaTheme values taken at class load, while HAIRLINE / MUTED / FAINT / SYN_COM in the same block are getters. After any in-process appearance change, the vals keep the old mode's values — the panel renders a stale theme mix. | Major | Convert all nine vals to getters (`get() = NovaTheme.…`), matching their siblings. |
| P-2 | Sign-in / lock gate | NovaLogin.kt:767-774 | LOGO LAW | `lockDisc()` renders her mark as a **64dp disc with a white text "N"** — a hand-lettered substitute mark on a disc. The law: her mark is the cleared transparent logo artwork, never redrawn, never substituted, never on a disc/tile (cf. NovaUi.logoTile's own doc). | Major | Replace with `NovaUi.logoTile(act, 64, 0)` — the real artwork, transparent, no disc. |
| P-3 | Sign-in / lock gate | NovaLogin.kt:757-765, 781-790, 866 | COLOUR + radius | The gate ground is `Color.BLACK` (:866) ≠ Midnight bg #090B10; the LOCK_* constants are literal duplicates of the Midnight tokens (stay-dark substance correct — the lock screen is a stay-dark surface — but they will silently drift from the tokens); lockInput radius 12 (off-scale) with a white-alpha stroke literal argb(41,255,255,255) instead of the border token rgb(48,57,74). | Minor | Ground → `NovaTheme.termBg()`; LOCK_* → token reads (termText/muted/primary/danger/card/input/border/secondaryFill — all constant-correct for a stay-dark surface); input radius 12→16; stroke → border token. |
| P-4 | Work / Preview / Terminal panels + Model picker + Step box + AppFlow overlay | NovaWorkPanel.kt:506,559,781,840,877,958; NovaPreviewPanel.kt:330,414,428,1080,1100,1406,1506,1904,1928; NovaTerminalPanel.kt:266,290,329,341,347,378,394,441; NovaModelPicker.kt:125,132,151,162,175,186,219,299,319,330,397; NovaStepBox.kt:347,358,417,538-583,601; NovaAppFlow.kt:492 | SPACING (class) | Panel-internal gutters are off-scale **and mutually inconsistent**: work panel column 20/10/20; preview panel column 10/8/10/8 with inner cards at 14; terminal output 12/10, control buttons 9/5, run button 14/6; model picker column 12/10/12/12, close wrap 9, rows 9/5 verticals; step-box card 12/10, diff text indents 5; AppFlow column repeats the 14/10 pair. No two panels share a gutter. | Minor | One panel gutter: content columns → 16dp horizontal (12 for the model picker sheet is acceptable if uniform); snap every listed micro-padding to the scale (10→12 or 8, 9→8, 7→8, 5→4, 14→16, 20→16). |
| P-5 | Model picker sheet | NovaModelPicker.kt:341,394,225 | COLOUR (hardcode) | Divider = `Color.argb(36,127,127,127)` literal (a grey-alpha that renders differently over White vs Midnight grounds); selected-chip text and the manual-entry Go button use `Color.WHITE` literals where onPrimary exists. | Minor | Divider → `NovaTheme.hairline()`; both whites → `NovaTheme.onPrimary()`. |
| P-6 | Preview panel (media) | NovaPreviewPanel.kt:1157 | TEXT | Playback status renders exception text: `"Playback stopped — ${e.message …}"`. | Minor | Fixed sentence ("Playback stopped — the player refused."). |
| P-7 | SSH sessions page | NovaSsh.kt:56,78-95,129-140 | SPACING (pinch) + BLUE WEIGHT | Per session card: primary "Open" → secondary "Rename" → danger "Delete" stacked consecutively, zero gap (×2 pinches per card); per profile card the same stack ("Connect" → "Edit" → "Delete"). Page primaries = "Add a computer" + one "Open" per session + one "Connect" per profile (per-card count is 1 = section-compliant; page total exceeds 2 with any saved items). | Major (pinch) / Minor (weight) | Card stacks get 8dp gaps (or the §2 helper-margin root fix); demote per-session "Open" → secondary (the profile card's "Connect" is the real commit). |
| P-8 | Step box (in-chat) | NovaStepBox.kt:382-386 | BLUE WEIGHT | Step-option buttons wear the **full primary fill** (t.primary, Radius.MEDIUM) — every option in a step box is a blue block, while the chat face's own option chips wear the secondary style. Inconsistent treatment of the same element. | Minor | Step options → secondary style like the chat chips; reserve the primary fill for at most one recommended option, if any. |

**Panels clean bills:** resize grips are chartered exactly (preview: 4×44dp pill centred in the 26dp touch strip; terminal: 44×4dp pill in the 24dp strip) ✓; work-panel Expand capped at the lawful dock width ✓; terminal panel is stay-dark with token-derived chrome ✓ (one nit: TERM_CMD is pure `Color.WHITE` where the terminal text token is rgb(215,227,248) — Cosmetic, use termText()); NovaMonitor.kt (stream machinery) builds no layout of its own — its surfaces are the §5 Monitor entries ✓; briefing card is text-only, plain language, no controls ✓; AppFlow overlay's Close is a secondary NovaUi.button ✓; SSH terminal page's only primary is its error-state "Back to SSH" ✓; SSH fingerprint line ("Fingerprint pinned: …") is a labelled, owner-meaningful security value — intentional, not machine-text leakage ✓.

---

## 7. BLUE CENSUS (the "lighten up the blue" fold-in)

### 7a. Blue weight — worst pages (primary-filled actions per page)
| Page | Primaries | Where |
|---|---|---|
| **keysPage** | **9–10** | S-8 |
| pairingPage | 5 | S-10 |
| deepeningPage | up to 8 (one section) | S-30 |
| googleConnectCard (in Connectors detail) | 4 (2 in one section) | D-1 |
| goalPage | 4 | D-2 |
| accountPage | 3 (2 in one section) | S-21 |
| shellPrivPage | 3 | S-29 |
| herProfileEdit | 3 | D-3 |
| EB page | 3 | EB-2 |
| spacePage composite | up to 4 primary elements (incl. active-tab fill) | D-5 |
| healthPage / dataPage | 2 (both in one section/block) | S-13, S-15 |
| notificationsPage | 1 + 1 per reminder (one section) | S-25 |
| SSH sessions page | 1 + 1 per card | P-7 |

Every other enumerated surface carries 0–2 primaries with ≤1 per section — compliant. Note for vc70's token lightening: in **White mode the primary fill is charcoal**, so "wall of blue" pages render as walls of charcoal there — the weight defect is mode-independent; lightening the Midnight token does not fix coverage. The coverage fixes above are the cure; the token change is the shade cure.

### 7b. Blue shade — every rendered blue that is NOT the token rgb(66,111,209)
| Site | Value | Verdict |
|---|---|---|
| Floating-logo working glow tint (NovaMainActivity.kt:1561-1564) | argb(153, **80,150,255**) | **Hardcode defect (F-1)** — brighter than token; the one place the app's blue visibly out-shines #426FD1. |
| herPage pill tint/stroke (NovaScreens.kt:413,416) | argb(46/140, 66,111,209) | Token's rgb but **hardcoded + wrong in White mode** (E-1) — should be built from accent() per mode. |
| NovaUi halo bitmap stops | (41,121,255), (0,194,255) | Retired bright spectrum, painted into the halo bitmap (F-1/F-3). At the glow site the SRC_IN tint overrides hue; the bitmap's own colours remain the bright family wherever the untinted halo renders. |
| NovaTheme definitions: bubbleStart (46,107,255), tabLit (41,121,255), haloBlue (41,121,255), haloCyan (0,194,255) | brighter than token | **Defined but never rendered** (userBubbleGradient has zero call sites) — dead paint, hygiene (F-3). |
| Monitor mon* glass (NovaScreens.kt:422-428) | argb(64,66,111,209) etc. | Sanctioned stay-dark constants — clean. |
| Connector brand tiles (NovaConnectors.kt:160-172) | (37,99,235), (66,133,244) + 11 non-blue brands | Brand marks on 40/52dp tiles only — clean (E-6); never to be reused as UI blue. |
| Settings files (both) | — | **Zero hardcoded colour anywhere** — clean. |
| NovaLogin LOCK_PRIMARY | rgb(66,111,209) | Token value, literal form (P-3). |
| Terminal TERM_ACCENT / syntax tokens | rgb(169,198,242), (125,211,252)… | Stay-dark terminal family by design — clean. |

---

## 8. CLEAN BILLS (surfaces with no surface-local defect)

Inheriting only the shared scrollBox/helper fixes (S-1/A-1/A-2, §2): appearancePage (model page), brainsPage, approvalsPage, walletPage, helpPage, legalPage, autoLive, spacesList, spaceFilesView, notificationsInbox, library, connectors (legacy page), searchPage (own code clean), todayPage, mdDocsPage, peoplePage, languagesPage, sitesPage, plaidPage, googleCalendarPage, googleDrivePage, googleSheetsPage, googleDocsPage, gmailOAuthPage, monitorScreen overlays (construction clean; its spacing/colour nits are A-7/A-12/E-2/E-3/E-4), chatsList drawer mechanics, briefing card, SSH terminal page, NovaLayout/NovaInsets/NovaTheme token layer.

Fully clean including shared helpers: **none** — every scroll surface inherits S-1/A-1 until the five scrollBox copies are fixed; that single fix plus the §2 helper margins clears the shared debt app-wide.

---

## 9. DEVICE-ONLY CHECKS (classes static evidence cannot settle — exact screenshots owed on the A16)

1. **Chat face, keyboard up + panel open:** composer rect byte-identical (chat-bar invariant) and the floating logo's clearance over the thread top (thread top inset vs the ~225dp-max glow box).
2. **herMonitorPane with a long PC status line:** confirm/refute F-1s occlusion under the control pill with real status text.
3. **White mode pass over the five worst pages** (keysPage, pairingPage, Connectors detail/Google card, herPage, Monitor driving state): confirm the E-1/E-2/D-1 rendering (charcoal wall, charcoal driving fill on the dark stream, Midnight-blue pill tint on White).
4. **Narrow-width pass (A16, 360dp):** localModelsPage button rows (S-4) and any WRAP_CONTENT button row for edge overflow.
5. **EB page after vc70's EB-1/EB-2 fix:** readiness rows readable, Build/Install separated — the owner's original screenshot, re-taken.

---

## 10. SUMMARY FOR THE PARENT

- **Surfaces counted: 82** (13 face/panels + 28 settings incl. EB + 41 screens/connectors). Unenumerated: none. Entry points: 2 activities; `.MainActivity` carries no layout surface post-T9.
- **Defects by severity: 0 Blocker / 39 Major / 56 Minor / 10 Cosmetic (105 distinct).** Dominant classes: zero-gap stacked buttons (~28 pairs), primary-fill overweight (13 pages over the line), off-scale spacing (5 scrollBox copies + helper micros + panel gutters), raw machine text (4 surfaces), hardcoded/mode-wrong blue (4 sites).
- **Worst three:**
  1. **keysPage — 9–10 primary buttons on one page** (S-8), with four separate zero-gap pinches on the same page (S-5/S-6/S-7/S-9). The wall-of-blue champion.
  2. **The missing margin mechanism** (§2): the button helpers add no margins, so the owner's EB pinch repeats ~28 times app-wide — EB Build/Install, Monitor's Take over/Copy/Paste pill, spacePage's Notes/Files/Media switch, SSH cards, memory/rollback confirm rows. One helper change (default 8dp bottom margin) is the root fix.
  3. **Raw machine text as UI** — the EB readiness JSON (EB-1, the blob in his screenshot), healthPage's raw JSON dump (S-14), sitePage's QA JSON (G-1), and gmailPage's whole-JSON error fallback ×5 (G-2).
- **Blue census:** coverage is §7a (13 pages over); shade is §7b — the only rendered blue brighter than the token is the floating logo's working glow (F-1) plus the herPage pill hardcode that wears Midnight blue in White mode (E-1) and the Monitor driving fill that turns charcoal on the dark stream in White mode (E-2). Settings files are 100% token-clean. vc70's token lightening + this ledger's coverage/hardcode fixes together answer "lighten up the blue."
- **His screenshot, closed out:** the logo-over-EB-text overlap **cannot recur in v15.3.2** (the logo renders only on the chat face and hides when any panel opens); the EB pinch and the raw-JSON blob are real in the shipped file and specified at EB-1/EB-2.

---

## ADDENDUM (reconciliation of the full panels + re-run ledgers, received after first write)

The panels sweep and the two re-run screens sweeps delivered fuller ledgers than the versions merged above. Items below are **new, upgraded, or disputed** relative to §§3–6; everything above stands unless an item here says otherwise. Corrected totals follow.

### A. Login gate — UPGRADED (was P-3, Minor)
| # | Surface | Location | Class | Evidence | Sev | Exact fix |
|---|---|---|---|---|---|---|
| AD-1 | Sign-in / account / app-lock gate | NovaLogin.kt:757-765, 866 | THEME PARITY | The whole gate is painted with literal Midnight values in **both** modes (LOCK_PRIMARY rgb(66,111,209), LOCK_TEXT, LOCK_MUTED, LOCK_ERR, LOCK_DISC, LOCK_FIELD, LOCK_ALT, LOCK_CARD_STROKE, white-alpha field stroke) and its ground is `Color.BLACK`. The chartered stay-dark set in the owner's law is **Terminal + Monitor only** — the gate is not in it. In White mode the first screen a user sees stays black with a blue primary instead of flipping to the White palette (charcoal primary #252B35). The panels reviewer rated this **Blocker**; reconciled rating **Major**, becoming Blocker-class if the owner confirms the gate is not a stay-dark surface — and dropping back to Minor (form-only token duplication) if he charters it stay-dark. | Major (reviewer: Blocker) | Re-point every LOCK_* at the NovaTheme tokens (primary/text/muted/danger/surface/inputBg/secondaryFill/hairline) and the ground at `NovaTheme.bg()` — or obtain the owner's stay-dark charter for the gate and keep the values as token reads of the Midnight set. |
| AD-2 | Sign-in / lock gate mark | NovaLogin.kt:767-774 (= P-2) | LOGO LAW | The panels reviewer also rated the `lockDisc()` "N"-on-a-disc **Blocker**; reconciled **Major** (branding law, function unaffected). The correct artwork helper already exists and is used by the Work panel and Her page (`NovaScreens.novaLogoMark` / `NovaUi.logoBitmap`). | Major (reviewer: Blocker) | As P-2: `NovaScreens.novaLogoMark(act, 64)`, transparent, no disc. |
| AD-3 | Login gate — additional sites | NovaLogin.kt:785, 942-1314, 110-117 | RADIUS / SPACING / TOUCH / SHADE | lockInput radius 12 (→16, cf. P-3); ~19 off-scale spacing sites across picker/sign-in/create (14→16, 10→12, 18→16, 6→8); create-form avatar colour dots are 30×30dp targets (<40 — hit area →40×40, visual dot may stay 30); `AVATAR_COLORS[0] = 0xFF0F62E6` is an off-token blue (15,98,230) in an account-identity colour set (→ 0xFF426FD1; the other seven colours are identity colours, not UI blue — census only). Gate primary counts are CLEAN per section (picker 0, PIN sign-in 1, Firebase sign-in 1, create 1) — the gate's defect is shade/mode, not weight. | Minor ×3 + Cosmetic ×1 | As stated per site. |

### B. Panels — new items
| # | Surface | Location | Class | Evidence | Sev | Exact fix |
|---|---|---|---|---|---|---|
| AD-4 | Work panel header | NovaWorkPanel.kt:562-575 | TOUCH TARGET | Expand and Close hit areas are 36dp-class (close exactly 36×36dp) — under the 40dp floor on the panel's two most-used controls. | Major | Both hit areas → 48×48dp (glyph size unchanged). |
| AD-5 | Preview panel header | NovaPreviewPanel.kt:367-368, 383-384 | TOUCH TARGET | Download holder 28×28dp; in/out chevrons 17×17dp — far under the floor. | Major | Hit areas → 40×40dp minimum (chevrons preferably 48). |
| AD-6 | Terminal panel header | NovaTerminalPanel.kt:290, 317-320 | TOUCH TARGET | In/out chevrons 17×17dp; Clear ≈28dp tall; header itself 36dp. | Major | Chevrons → 40×40dp; Clear padding → 8/8 + minHeight 40dp. |
| AD-7 | Preview panel — ALL body cards | NovaPreviewPanel.kt:951,975,1057,1079,1345,1386,1405,1572,1905 | RADIUS (systematic) | Every text/image/video/audio/office/file/source/note card uses `rounded(PANEL_CARD, 14, …)` — radius 14 at nine sites (the file's own PDF/project/conflict cards correctly use 10). | Major | Every 14→16 (Radius.MEDIUM). |
| AD-8 | Preview panel — Source view | NovaPreviewPanel.kt:391,427,448,521-527 | BLUE WEIGHT | Two co-visible primary fills in one header section: the seg-ON fill (SEG_ON = primary) **plus** the Save pill (ACCENT = primary, radius 999). Preview view likewise pairs seg-ON with the audio Play / file actionRow primary. | Major | Seg-ON → neutral segOn treatment (surfaceAlt family); Save stays the Source view's sole primary; in Preview view keep Play/actionRow as sole primary. |
| AD-9 | Preview panel — file/project text | NovaPreviewPanel.kt:1405-1413, 1506 | TEXT | File-card title TextView has **no maxLines/ellipsize** (the header name correctly has both); project rows `"$rel · $size"` unellipsized — long paths flood the card. | Minor | Title maxLines=1 ellipsize END; project rows maxLines=1 ellipsize MIDDLE. |
| AD-10 | Terminal panel | NovaTerminalPanel.kt (whole file) | KEYBOARD / INSETS | No `NovaInsets`/imeBottom reference anywhere in the file — the input row is the dock's last row, so its keyboard clearance depends entirely on shell code (NovaWorkPanel wires `workBottomPadding` explicitly; the terminal doesn't). | Minor | Wire the input row's bottom padding through `NovaInsets.bottomPadding(sysBottom, imeBottom, 8)` as NovaWorkPanel.kt:476 does, or verify + document the shell leg. |
| AD-11 | Step box — permission ask card | NovaStepBox.kt:~400-410 | SPACING (pinch) | **Four buttons in one row touch**: Yes \| Always \| No \| Never added with no margins. (Blue weight here is CLEAN: Yes = the sole primary, the rest secondary — P-8's fill concern applies to the option buttons at :386, not this row.) | Major | `leftMargin = 8dp` on buttons 2–4. |
| AD-12 | Step box — thinking-box header | NovaStepBox.kt:~310-345 | TOUCH TARGET | The collapsible header row is clickable but ≈20dp tall (14sp title, no padding/minHeight). | Minor | Header minimumHeight 40dp or 12dp vertical padding. |
| AD-13 | AppFlow preview overlay | NovaAppFlow.kt:~340-420, ~490 | OVERLAP | The contained pane is a full-face overlay (sanctioned, Fence F-H) **and** the same content is simultaneously offered to the right dock, which auto-opens — on Close, the owner lands on a face whose preview dock is already open behind where the overlay was. | Minor | Suppress the dock auto-open for AppFlow previews, or defer the dock offer until the overlay closes. |
| AD-14 | Model picker — Abliteration block | NovaModelPicker.kt:~560-575 | TEXT | `"The live catalogue probe failed (${abl.probeError})"` — the raw probe error string interpolated into UI text (two sites). | Minor | Fixed plain cause ("couldn't reach Abliteration"); journal the raw error. |
| AD-15 | SSH profile card + editor — DISPUTED | NovaSsh.kt:117-125, 214-217 | TEXT | The full OpenSSH fingerprint (`"SHA256:" + base64`) renders as ordinary muted UI text on the profile card and in the editor. The panels reviewer rates this Major (fingerprint belongs only in the first-use gate dialog + behind an explicit "Show fingerprint" tap). §6b's first census called it intentional (a labelled, owner-meaningful security value; the host-key law gates first use on his OK, which happens in the dialog at NovaSsh.kt:370-385 either way). **Both readings recorded; builder's call in vc70.** | Minor (disputed; reviewer: Major) | Reviewer's fix: card/editor show "Fingerprint: pinned" only; full string stays in the gate dialog + an explicit editor reveal. |

### C. Screens — new items from the re-run ledgers
| # | Surface | Location | Class | Evidence | Sev | Exact fix |
|---|---|---|---|---|---|---|
| AD-16 | herMonitorPane vs the Monitor law | NovaScreens.kt:1599-1745 | OVERLAP / LAW TENSION | The Monitor pane lives **inside the padded scrollBox** (14dp side padding), its frame is 62% of screen height, and the sessions library + chats list render below it in the same scroll. The owner's Monitor text says "the ACTUAL PC SCREEN streamed live, **full page**, no Nova header/card frame." Counter-reading: the same law places the session library on this view, so a full-bleed stream + library below may be the intended composite. Recorded as a genuine tension between two owner texts — owner's call; the standalone monitorScreen (full-screen) already satisfies the strict reading. | Major (reviewer) | If the strict reading wins: frame out of the padded scroll, MATCH_PARENT width, no side/top margin; sessions/chats below a full-height frame outside the stream area. |
| AD-17 | libraryHome — New project form | NovaScreens2.kt:94-103 | LAYOUT ORDER | The "New project" button sits mid-page, but its form (name/plan inputs + "Create the project") is appended at the **very bottom of the page**, below Saved designs / Memories / Action history / Sites / Book & papers — off-screen from the tap. Same disease as S-16/S-23, worst instance. | Major | Insert the form at the index directly after the button, or re-render the page with the form inline in the Projects section. |
| AD-18 | gmailPage + gmailOAuthPage — inbox rows | NovaConnectors.kt:762-790, 873-900 | LAYOUT ORDER | "Load inbox" rows append at the **end of the page**, below the Search / Write / Disconnect sections, detached from the Inbox heading that produced them (the "tap one to read it" hint sits at the top). | Major | Dedicated results container directly under the Inbox section; refill it in the callback. |
| AD-19 | googleDocsPage / googleSheetsPage | NovaConnectors.kt:1296-1325, 1243-1278 | LAYOUT ORDER | Docs list rows append below the Create section; Sheets' append-row input+button append at the page bottom and **duplicate on every row tap** (a new pair each time, never cleared). | Minor | Dedicated containers under their sections; Sheets: one reusable append container, children replaced per tap. |
| AD-20 | personPage | NovaScreens2.kt:308-316 | TEXT | The page loops **all** store keys printing `"$k: $v"` — raw internal key names as UI labels; `notes` prints here **and** again in the Notes field below; non-String values silently never show. | Minor | Whitelist + pretty labels; skip `notes` in the loop; stringify all value types. |
| AD-21 | plaidPage | NovaConnectors.kt:975 | TEXT | `"connected (last probe ${plaidProbeWhen})"` — a raw epoch-milliseconds number (or 0) as UI text. | Minor | Format as a date; 0 → "never probed". |
| AD-22 | googleSheets/Docs lists | NovaConnectors.kt:1243, 1311 | TEXT | Row subtitles are raw Drive file IDs (opaque 40+-char strings). | Minor | Subtitle = formatted modifiedTime, or omit. |
| AD-23 | googleDrivePage | NovaConnectors.kt:1216 | TEXT | File list renders raw API MIME strings (`application/vnd.google-apps.document`). | Minor | Map known MIME types to plain words (Document / Spreadsheet / Folder); else extension only. |
| AD-24 | googleCalendarPage | NovaConnectors.kt:1176-1193 | TEXT | Event times render as raw ISO strings (`2026-11-20T14:00:00-05:00`). | Cosmetic | Parse → local `yyyy-MM-dd HH:mm`; plain date for all-day events. |
| AD-25 | Google connector pages (×4) | NovaConnectors.kt:1188,1211,1240,1308 | TEXT (empty states) | Zero results render `"0 spreadsheet(s) — tap one to read its values:"` — instructing a tap on nothing. | Minor | On 0: plain "No spreadsheets found." etc., no tap instruction. |
| AD-26 | sitePage | NovaScreens2.kt:667-677 | OVERLAP / SCROLL | A fixed 420dp WebView sits inside the page ScrollView and captures vertical scroll gestures over its whole region — a scroll trap mid-page. | Minor | Non-scrollable preview treatment (or move the preview to its own screen). |
| AD-27 | library page subtitles | NovaScreens.kt:2074-2091 | TEXT | Library row subtitles are raw asset paths ("nova-systems.md", "connectors/…") shown as UI. | Minor | Human subtitles ("Book", "Folder", …) or empty sub; paths stay internal. |
| AD-28 | spaceMenu shortcut failure | NovaScreens.kt:3061-3068 | TEXT | The failure line surfaces the bridge result tail: `"The shortcut could not be requested: ${r.removePrefix("BLOCKED:")}"`, where `r` can carry `e.message`. | Minor | Fixed plain sentence; log the detail. |
| AD-29 | monitorScreen paste/status bands | NovaScreens.kt:2520-2607 | OVERLAP (risk) | The paste card (bottom 150, variable height) and the status pill (bottom 84) both float over the stream; a tall paste card overlaps the status pill's band. (Extends §5f: the construction is clean for fixed heights only.) | Minor | While the paste card is visible, move the status pill above it (bottomMargin = paste height + 12) or hide the status. |
| AD-30 | herPage pill tint — fix divergence | NovaScreens.kt:413,416 (= E-1) | COLOUR | Both screens ledgers agree E-1 is a hardcode + mode defect; they diverge on the White-mode target: §5e says build from `accent()` (White info blue #315D9C, as a *tint*), the re-run says derive from `primary()` (charcoal family in White). Builder's call in vc70 — a glass tint over White cards reads better as the accent; a selected-state fill reads better as primary. The defect and severity are unchanged. | Major (unchanged) | Pick one token and build both alpha variants from it. |

### D. Corrected totals
- **Defects: 105 → 135 distinct** (30 addendum items, several multi-site). **Severity (reconciled): 0 Blocker / ~52 Major / ~68 Minor / ~15 Cosmetic.** Two items (AD-1, AD-2) carry a reviewer's Blocker rating, reconciled to Major above with the deciding question named (is the login gate a chartered stay-dark surface?).
- **Worst three — revised:** (1) keysPage's 9–10 primaries stands. (2) The zero-gap mechanism stands (~28 pairs, now incl. the StepBox ask row's four touching buttons, AD-11). (3) Raw machine text **widens**: beyond EB/health/sitePage/gmail-JSON, add monitorInto's state dump (already G-3), personPage's raw store keys (AD-20), plaidPage's epoch number (AD-21), Drive file IDs (AD-22), MIME strings (AD-23), and the model picker's probe error (AD-14) — the class is app-wide, not four surfaces. The login gate (AD-1/AD-2) joins as the worst *single surface*: the app's front door ignores the White theme entirely and wears a hand-lettered "N" instead of her cleared artwork.
- **New class surfaced by the re-runs — LAYOUT ORDER:** async results and summoned forms landing at the bottom of the page, detached from their controls (libraryHome form AD-17, gmail inboxes AD-18, Docs/Sheets AD-19; with S-16/S-23 from the first write). Five surfaces; the fix pattern is one dedicated container per results/form region.
