package com.nova.agent

import java.io.File
import kotlin.math.roundToInt

/**
 * Vc96PanelLayoutFixture — host proof for vc96 Defect D (owner
 * screenshot, 2026-11-19 09:14 EST, v15.5.7): in the left panel's
 * bottom action row, the Search pill's label wrapped stacked on
 * three lines ("Se / arc / h") while the pencil and wrench round
 * buttons beside it rendered correctly.
 *
 * Root cause (workers/D-ROOTCAUSE.md §1): the pill and its label
 * were both built as 0dp + weight 1f leftovers behind 220dp of
 * fixed overhead, and the label — uniquely among the panel's
 * weighted labels — carried no maxLines / isSingleLine /
 * ellipsize guard, so at the docked panel's own default width
 * (272dp stored, 271dp fitted on the owner's A16) the word
 * word-broke mid-word instead of holding one line.
 *
 * The landed fix (deliberate fence variant of D §5): the pill
 * KEEPS its weight-1 stretch (the shipped look); the label went
 * WRAP_CONTENT + maxLines 1 + isSingleLine + ellipsize END, so
 * it takes its intrinsic width and any deficit lands in the
 * pill's empty right side; the double-counted insets were
 * reclaimed exactly as §5 (pill left margin 12 -> 0, right
 * margin 12 -> 8, pill right padding 16 -> 12), dropping the
 * fixed overhead 220 -> 200dp, exposed as the pure seam
 * NovaPanelLogic.SEARCH_PILL_OVERHEAD_DP /
 * NovaPanelLogic.searchLabelBudgetDp. The dock header "Chats"
 * caption in NovaMainActivity.renderLeftDockContent gained the
 * companion guard (maxLines 1 + ellipsize END).
 *
 * This fixture pins (a) the source shape of the fixed row,
 * (b) the width budget over the host x font-scale matrix driven
 * by the REAL production seam, (c) the pre-fix geometry failing
 * the same assertion (falsifiability — the battery permanently
 * documents the defect's shape), (d) the out-of-envelope case
 * where only the single-line guard stands, and (e) the sibling
 * labels' guards against regression.
 *
 * Usage: Vc96PanelLayoutFixture <tempdir> <lane-root>
 */
object Vc96PanelLayoutFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    /** Extract one top-level member function of a 4-space-indented
     *  class/object body: from its declaration to the next sibling
     *  `private fun` (or end of file). */
    private fun funRegion(src: String, startMarker: String): String {
        val i = src.indexOf(startMarker)
        if (i < 0) return ""
        val j = src.indexOf("\n    private fun ", i + startMarker.length)
        return if (j > i) src.substring(i, j) else src.substring(i)
    }

    /** The Search label's intrinsic need at 17sp: ≈53dp at
     *  fontScale 1.0 (D §3, per-glyph advance model ≈3.03em x
     *  17sp, conservative end of the 50–56dp range), scaling
     *  linearly with fontScale — the text is sized in sp while
     *  every geometry term in the row is dp. */
    private fun labelNeedDp(fontScale: Double): Int = (53.0 * fontScale).roundToInt()

    /** Fixture-local pre-fix overhead (D §1 table): row padding
     *  32 + pill margins 24 + circles 104 + pill padding 32 +
     *  icon 20 + label margin 8 = 220dp. Deliberately NOT read
     *  from production — production no longer carries it; this
     *  constant is what makes the falsifiability leg (c) able to
     *  reproduce the shipped defect's arithmetic. */
    private const val PRE_FIX_OVERHEAD_DP = 220

    private fun preFixBudgetDp(panelWidthDp: Int): Int = panelWidthDp - PRE_FIX_OVERHEAD_DP

    @JvmStatic
    fun main(args: Array<String>) {
        val screens = File(args[1], "project/src/com/nova/agent/NovaScreens.kt").readText()
        val act = File(args[1], "project/src/com/nova/agent/NovaMainActivity.kt").readText()

        // ---------- regions ----------
        val row = funRegion(screens, "private fun panelBottomRow")
        check("D96 region: panelBottomRow located in NovaScreens.kt", row.isNotEmpty())

        val dock = funRegion(act, "private fun renderLeftDockContent()")
        check("D96 region: renderLeftDockContent located in NovaMainActivity.kt", dock.isNotEmpty())

        val circles = funRegion(screens, "private fun panelCircleButton")
        val tabRow = funRegion(screens, "private fun panelTabRow")
        val sideRow = funRegion(screens, "private fun panelSideChatRow")

        // ---------- (a) source shape: the fixed bottom row ----------
        // The guard trio on the label itself — stacking is
        // impossible at any width or font scale.
        val labelGuarded = row.contains("searchLabel.maxLines = 1") &&
            row.contains("searchLabel.isSingleLine = true") &&
            row.contains("searchLabel.ellipsize = android.text.TextUtils.TruncateAt.END")
        check(
            "D96-A1: the Search label carries the single-line guard trio (maxLines = 1, isSingleLine = true, ellipsize END)",
            labelGuarded
        )
        check(
            "D96-A2: the label's LayoutParams at the searchLp site are WRAP_CONTENT / WRAP_CONTENT (intrinsic width, no weight)",
            row.contains("val searchLp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)")
        )
        check(
            "D96-A3: the pre-fix weighted label form is gone from the row (no LayoutParams(0, WRAP_CONTENT, 1f) leftover squeeze)",
            !row.contains("LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)")
        )
        check(
            "D96-A4: the pill KEEPS its shipped weight-1 stretch at 52dp height (LinearLayout.LayoutParams(0, NovaUi.dp(act, 52), 1f))",
            row.contains("LinearLayout.LayoutParams(0, NovaUi.dp(act, 52), 1f)")
        )
        check(
            "D96-A5: inset reclaim — pill left margin 12 -> 0 (the row's own 16dp padding already insets it)",
            row.contains("pillLp.leftMargin = 0")
        )
        check(
            "D96-A6: inset reclaim — pill right margin 12 -> 8",
            row.contains("pillLp.rightMargin = NovaUi.dp(act, 8)")
        )
        check(
            "D96-A7: inset reclaim — pill right padding 16 -> 12, left padding stays 16 (icon position unchanged)",
            row.contains("pill.setPadding(NovaUi.dp(act, 16), 0, NovaUi.dp(act, 12), 0)")
        )
        // Companion guard: the dock header strip caption.
        check(
            "D96-A8: companion guard — the dock strip \"Chats\" caption carries maxLines = 1 in renderLeftDockContent",
            dock.contains("cap.maxLines = 1")
        )
        check(
            "D96-A9: companion guard — the dock strip \"Chats\" caption ellipsizes at END in renderLeftDockContent",
            dock.contains("cap.ellipsize = android.text.TextUtils.TruncateAt.END")
        )

        // ---------- (b) the budget model, driven by the real seam ----------
        check(
            "D96-B0: the production seam constant is the post-fix overhead (SEARCH_PILL_OVERHEAD_DP == 200)",
            NovaPanelLogic.SEARCH_PILL_OVERHEAD_DP == 200
        )
        // Drawer hosts: slide-over widths across the density range.
        for (w in listOf(302, 320, 340)) {
            for (fs in listOf(1.0, 1.15, 1.3)) {
                val budget = NovaPanelLogic.searchLabelBudgetDp(w)
                val need = labelNeedDp(fs)
                check(
                    "D96-B drawer ${w}dp x fontScale $fs: label budget ${budget}dp >= intrinsic need ${need}dp (full text, one line)",
                    budget >= need
                )
            }
        }
        // Docked hosts: the fitted widths the shell actually produces.
        for (w in listOf(271, 272)) {
            for (fs in listOf(1.0, 1.15, 1.3)) {
                val budget = NovaPanelLogic.searchLabelBudgetDp(w)
                val need = labelNeedDp(fs)
                check(
                    "D96-B fitted dock ${w}dp x fontScale $fs: label budget ${budget}dp >= intrinsic need ${need}dp (full text, one line)",
                    budget >= need
                )
            }
        }
        // The owner's exact failing case, at the stored default.
        check(
            "D96-B owner case: stored dock 272dp x fontScale 1.0 -> budget 72dp >= need 53dp, 19dp to spare (pre-fix this failed by 1dp)",
            NovaPanelLogic.searchLabelBudgetDp(272) == 72 &&
                labelNeedDp(1.0) == 53 &&
                NovaPanelLogic.searchLabelBudgetDp(272) - labelNeedDp(1.0) == 19
        )

        // ---------- (c) falsifiability: the pre-fix geometry fails ----------
        check(
            "D96-C1: PRE-FIX arithmetic reproduces the defect — fitted dock 271dp with the old 220dp overhead yields budget 51dp < need 53dp at fontScale 1.0",
            preFixBudgetDp(271) == 51 && preFixBudgetDp(271) < labelNeedDp(1.0)
        )
        check(
            "D96-C2: PRE-FIX arithmetic at the stored dock — 272dp with the old overhead yields budget 52dp < need 53dp (fails by 1dp at its own default size)",
            preFixBudgetDp(272) == 52 && preFixBudgetDp(272) < labelNeedDp(1.0)
        )
        check(
            "D96-C3: the same owner case flips sign across the fix — pre-fix budget 51dp fails, the production seam's 71dp passes, at 271dp x fontScale 1.0",
            preFixBudgetDp(271) < labelNeedDp(1.0) &&
                NovaPanelLogic.searchLabelBudgetDp(271) == 71 &&
                NovaPanelLogic.searchLabelBudgetDp(271) >= labelNeedDp(1.0)
        )

        // ---------- (d) out of envelope: the guard is what stands ----------
        check(
            "D96-D1: out-of-envelope arithmetic is named, not hidden — fitted dock 271dp x fontScale 1.5: budget 71dp < need 80dp (the model says the full word does not fit)",
            NovaPanelLogic.searchLabelBudgetDp(271) == 71 &&
                labelNeedDp(1.5) == 80 &&
                NovaPanelLogic.searchLabelBudgetDp(271) < labelNeedDp(1.5)
        )
        check(
            "D96-D2: where the budget runs out, the source guard stands — the label can ellipsize but can never stack (maxLines 1 + isSingleLine + ellipsize END, pinned in D96-A1)",
            labelGuarded
        )
        check(
            "D96-D3: the circles are untouched by the fix — panelCircleButton still builds its size from NovaUi.dp(act, 52)",
            circles.isNotEmpty() && circles.contains("val size = NovaUi.dp(act, 52)")
        )

        // ---------- (e) sibling audit: the panel's other weighted labels ----------
        check(
            // vc205 (RP-113-7 pre-freeze re-pin, 2026-11-30): the
            // D96-E1 sibling's subject — panelTabRow — is DELETED
            // with the panel's TABS section (owner order); its
            // label guard is moot with no row standing. The leg
            // re-pins to the absence truth: no tab row exists in
            // NovaScreens to carry an unguarded label. E2's
            // side-chat guard below stands untouched.
            "D96-E1 (vc205 form): the tab row is deleted with the TABS section — no panelTabRow stands in NovaScreens",
            !screens.contains("fun panelTabRow")
        )
        check(
            "D96-E2: sibling guard intact — the side-chat title (panelSideChatRow) still carries maxLines = 1 + ellipsize END",
            sideRow.isNotEmpty() &&
                sideRow.contains("title.maxLines = 1") &&
                sideRow.contains("title.ellipsize = android.text.TextUtils.TruncateAt.END")
        )

        if (failures == 0) {
            println("VC96-PANEL-LAYOUT: ALL PASS")
        } else {
            println("VC96-PANEL-LAYOUT: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
