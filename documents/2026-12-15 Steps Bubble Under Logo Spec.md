# Steps Bubble Underneath the Logo — Spec Clone (owner-ordered 2026-12-15)

Source of record: owner's teach-back doc pasted 2026-12-15 ("For the Coder — How Nova's Steps Bubble Underneath the Logo Was Made").
Right path on this Mac: `~/nova/project/src/com/nova/agent/` (the doc's
`~/workspace/combine/apps/phone-android/...` path does not exist here).
Creator credit: Airon D Thompson. Aka harlem — 2026-12-15.
Bounds: do NOT touch connection pairing (17655) or fonts in this work.

## Settled form (exact numbers)
- Bubble top edge **6 dp below word bottom** (`NovaUnderLogo.ZONE_WORD_GAP_DP=6`); no connector/neck; emblem+word fully visible.
- Pill: `surfaceAlt` fill, hairline edge, radius **24dp**, padding **14dp H / 7dp V**.
- Words alone: no spinner/dot/icon in bubble (`doingLineDress()` = bubble=true, dot=false); icon host GONE.
- Text: 13sp centred single-line ellipsised; ink `NovaTheme.stepText()` (dark `#C9C9C9`, light `rgb(69,79,99)`). In-chat line ink is near-white `t.text` — do not conflate.
- Glow: radial wash 300×170dp behind bubble, stands/clears with it.
- Steady hard cuts, no fade. Hold **3000ms** (`MIN_HOLD_MS` = `RAIL_CHAT_PACE_MS`, move together).
- Same string both seats via `NovaStepsView.stepLineText(record)`. Max 4 words.
- Holds whole job across gaps (`gapLine`); clears entire on finish. Tap opens full step list.
- Stand-downs: chat screen only, logo seat standing, no overlay open, never while "Show her work live" ON (`NovaPhoneHands.savedLive()` gate).

## Architecture
Pure seam decides, dumb view obeys. `NovaUnderLogo.kt` pure (no Android UI deps);
`NovaMainActivity` owns views + 150ms `chromeTick`→`tickChrome` drive.

## Build order (clone checklist)
1. Seat: `MARK_TOP_DP=8`, `MARK_DP=68`, word bottom row 205/256, `wordBottomDp()=8+(68*205)/256`, `zoneSeatDp()=wordBottomDp()+6`; inset added at drive.
2. Bubble view GONE at build, gravity TOP|CENTER_HORIZONTAL, margin `dp(zoneSeatDp())`; dress from seam (`NovaUi.rounded(surfaceAlt)`, paddings); 15dp icon host GONE; line 13sp single-line; glow View before zone; float over thread (no reserved space); tap→`toggleStepList()`; refs `underLogoZone/IconHost/Line/Glow` + stamps.
3. Producer contract: `NovaSteps.Step` stamps kind+target (`emit`/`emitTool`/`emitOwned`/`emitRemote`); `NovaStepEngine.closeCall` adopts or emits (never duplicates/throws); `argTargetOf` first non-blank of path/url/query/title (gap: `command` missing — widen only as named change).
4. Registry composition (`NovaStepsView.stepLineText`/`stepKindOf`): SEEK/SEARCH/FETCH/READ/LIST/TERMINAL/EDIT legs + widened kinds via deed phrase (`steadyDoingLine`/`steadyCompressPhrase` 4-word cap, joiners yield first) else bare deed; OTHER fallback target-only; `Working` only when no kind/deeed/target. Failed → `railStepText` failure form first.
5. Timing: 150ms tick; `gapLine` order (running step → standing line while job open → feeder); `shouldShow`; `swapDue`/`holdExpired` hard cut + `requestLayout` same tick; clear GONE entire.
6. Chat sync: one live line, 3s pace, braille spinner LEFT only while running, same `stepLineText` string, near-white ink all states, bold running.
7. Dropdown: ONE Details row, no preview copy; detail lines once (path/query/command/findings/tell); bubble tap→`rebuildStepList` over `NovaStepEngine.rows(record)`, freezes on settle (`stepListFreezes`).
8. Finish: bubble+glow GONE; chat step lines cleared; closing words + files-changed pill stand; record behind pill tap (`RAIL_RECORD_KEY`).
9. Housekeeping: consume at paint seam (`NovaContext.consumeDemotionLine()`), keep journal; never renders.

## Known gaps (named, do not silently fix beyond owner word)
- Engine-emitted steps generic by construction (doingFor family phrase).
- `argTargetOf` lacks `command`.
- Step-list settled dimming `alpha=0.55f` (Close 0.7f) unfixed as shipped.
- Stale drive comments describing superseded forms — correct comment you stand in.
- SPEC-ONLY: Powers-face right-panel step form (PC HTML road); fixture files not read.

## Verify (14 checks)
Seat/gap/no-cover; first line immediate (≤"Thinking"); 4-word specific lines, "Working" only truly empty; identical top/bottom strings; steady no fade, bubble holds job, 3s clock both; spinner discipline; ink rules; one Details row full detail once; bubble tap list + freeze; finish clears + pill record; stand-downs (overlay/live-switch/screen); housekeeping silent in thread; failure form + danger icon, title not red; float/no padding jump.
