package com.nova.agent

import java.io.File

/**
 * VcDefectIconsFixture — host proof for the defect-fix lane's
 * Track 5 (icon glitch, defect 5; owner reports 2026-11-22
 * 14:58–14:59 EST: icons look touched when he isn't touching
 * them, and NOTHING acts on the press — "No its a glitch").
 *
 * Workshop-provable legs (Track 5 §5):
 *  P-1 Census pin: every clickable icon/row construction
 *      site on the §4 list routes through NovaUi.pressClean —
 *      NovaScreens.row / radioRow / panelTabRow (incl. its
 *      reorder buttons — vc205: panelTabRow is deleted with the
 *      panel's TABS section, owner order 2026-11-30; its P-1 legs
 *      are re-pinned to the absence truth, RP-113-8),
 *      NovaConnectors.connectorRow /
 *      featuredRow, NovaSettingsLook.optionRow,
 *      NovaSettingsPicker.pickRow, NovaCalendarCard.dayCell,
 *      NovaStepsView.doorHeaderView, NovaUi.button itself,
 *      and NovaCards' two local btn builders (which do NOT
 *      come from NovaUi.button in the real source — see the
 *      P-1 NovaCards leg).
 *      The NovaMainActivity buildFace sites (menu, backHit,
 *      Open, attach, mic, sendBtn, dock close) are the
 *      coordinator's edits in the same pass — named in the
 *      lane's IMPL-45-DRAFT-ICONS note; this census covers
 *      the files this track owns.
 *  P-2 Helper pin: pressClean sets
 *      defaultFocusHighlightEnabled = false and registers
 *      the detach listener clearing isPressed +
 *      jumpDrawablesToCurrentState().
 *  P-3 Button pin: NovaUi.button clears stateListAnimator
 *      (the vc82 Send treatment) and routes through
 *      pressClean.
 *  P-4 Regression pins: rowPress's state-list form is
 *      unchanged (pressed entry first, transparent default);
 *      no WindowManager is introduced anywhere in the
 *      production sources — with the one named read-only
 *      exception of SO-182-4 road (a) (build 90, granted
 *      2026-11-27): NovaCallSight's display-rotation read,
 *      pinned at the check below.
 *      (BUILD 93 RE-PIN, 2026-11-27: the voice strip deletes
 *      NovaCallSight.kt entire with the live call, so the
 *      SO-182-4 exception's subject is GONE — the exception
 *      leg re-pins to the unexceptioned form: no
 *      WindowManager anywhere in the production sources,
 *      full stop. Build 93 / the voice strip is the
 *      authority for this re-pin.)
 *
 * NOT proven here (Track 5 §5, device-only): the phantom
 * highlight itself on his Galaxy S23 / One UI (D-1), real
 * presses still reading as presses (D-2), the RC-3
 * discrimination (D-3), and the stuck-state repro (D-4).
 * His phone report is the final gate, as always.
 *
 * Usage: VcDefectIconsFixture [laneRoot]
 *   laneRoot = the tree root containing
 *   project/src/com/nova/agent/… (a source-root arg of the
 *   form …/project/src is also accepted). Source pins are
 *   the whole fixture: with no resolvable root every leg
 *   fails closed rather than skipping green.
 */
object VcDefectIconsFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) { passes++; println("PASS $name") }
        else { failures++; println("FAIL $name") }
    }

    private fun laneRoot(args: Array<String>): File? {
        for (a in args) {
            val f = File(a)
            if (File(f, "project/src/com/nova/agent/NovaUi.kt").isFile) return f
            if (File(f, "com/nova/agent/NovaUi.kt").isFile) return File(f, "../..").canonicalFile
        }
        val d = File("/home/hatch/workspace/nova-defectfix/tree")
        return if (File(d, "project/src/com/nova/agent/NovaUi.kt").isFile) d else null
    }

    private fun src(lane: File, name: String): String {
        val a = File(lane, "project/src/com/nova/agent/$name")
        if (a.isFile) return a.readText()
        val b = File(lane, "com/nova/agent/$name")
        return if (b.isFile) b.readText() else ""
    }

    /** The body of the function whose declaration contains
     *  [decl], up to the next member declaration at the same
     *  or shallower indent. */
    private fun funRegion(text: String, decl: String): String {
        val a = text.indexOf(decl)
        if (a < 0) return ""
        val rest = text.substring(a)
        val next = Regex("""\n    (private |internal |public )?fun |\n    (private |internal )?val |\n    object |\n    class """).find(rest, decl.length)
        return if (next != null) rest.substring(0, next.range.first) else rest
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val lane = laneRoot(args)
        check("P-0: a lane root resolves (source pins fail closed without one)", lane != null)
        if (lane == null) {
            println("VC DEFECT ICONS FIXTURE: $failures FAILURES ($passes passed)")
            kotlin.system.exitProcess(1)
        }

        val ui = src(lane, "NovaUi.kt")
        val screens = src(lane, "NovaScreens.kt")
        val connectors = src(lane, "NovaConnectors.kt")
        val look = src(lane, "NovaSettingsLook.kt")
        val picker = src(lane, "NovaSettingsPicker.kt")
        val calendar = src(lane, "NovaCalendarCard.kt")
        val steps = src(lane, "NovaStepsView.kt")
        check("P-0: NovaUi.kt is readable", ui.isNotEmpty())
        check("P-0: NovaScreens.kt is readable", screens.isNotEmpty())
        check("P-0: NovaConnectors.kt is readable", connectors.isNotEmpty())
        check("P-0: NovaSettingsLook.kt is readable", look.isNotEmpty())
        check("P-0: NovaSettingsPicker.kt is readable", picker.isNotEmpty())
        check("P-0: NovaCalendarCard.kt is readable", calendar.isNotEmpty())
        check("P-0: NovaStepsView.kt is readable", steps.isNotEmpty())

        // ---------- P-2 helper pin ----------
        val helper = funRegion(ui, "fun pressClean(v: View): View")
        check("P-2: NovaUi.pressClean exists with the (View): View shape", helper.isNotEmpty())
        check(
            "P-2: pressClean disables the platform default focus highlight (RC-1 channel closed)",
            helper.contains("defaultFocusHighlightEnabled = false")
        )
        check(
            "P-2: pressClean registers an OnAttachStateChangeListener",
            helper.contains("addOnAttachStateChangeListener") && helper.contains("onViewDetachedFromWindow")
        )
        check(
            "P-2: the detach leg clears the pressed state",
            helper.contains("isPressed = false")
        )
        check(
            "P-2: the detach leg jumps drawables to their current state",
            helper.contains("jumpDrawablesToCurrentState()")
        )
        check(
            "P-2: pressClean does NOT remove focus itself (TalkBack/keyboard focus is a different axis)",
            !helper.contains("isFocusable = false")
        )

        // ---------- P-3 button pin ----------
        val button = funRegion(ui, "fun button(")
        check("P-3: NovaUi.button is found", button.isNotEmpty())
        check(
            "P-3: NovaUi.button clears stateListAnimator (the vc82 Send treatment)",
            button.contains("stateListAnimator = null")
        )
        check(
            "P-3: NovaUi.button routes through pressClean",
            button.contains("pressClean(b)")
        )

        // ---------- P-1 census pin ----------
        check(
            "P-1 NovaScreens.row: the rowPress row routes through pressClean",
            funRegion(screens, "fun row(act: NovaMainActivity").contains("NovaUi.pressClean(r)")
        )
        check(
            "P-1 NovaScreens radio row: the enabled rowPress row routes through pressClean",
            funRegion(screens, "checked: Boolean, enabled: Boolean").contains("NovaUi.pressClean(r)")
        )
        val tabRow = funRegion(screens, "fun panelTabRow(")
        // vc205 (RP-113-8 pre-freeze re-pin, 2026-11-30): the
        // three P-1 panelTabRow legs that stood here are re-pinned
        // to the absence truth — panelTabRow is DELETED with the
        // panel's TABS section (owner order), so no tab row stands
        // to route (or fail to route) through pressClean; the
        // census intent (no panel row escapes the press treatment)
        // is carried by the absence itself. Every other P-1 leg
        // stands untouched.
        check(
            "P-1 NovaScreens.panelTabRow (vc205 form): the tab row is deleted with the TABS section — no panelTabRow stands in NovaScreens",
            tabRow.isEmpty() && !screens.contains("fun panelTabRow")
        )
        check(
            "P-1 NovaConnectors.connectorRow: routes through pressClean",
            funRegion(connectors, "fun connectorRow(").contains("NovaUi.pressClean(r)")
        )
        check(
            "P-1 NovaConnectors.featuredRow: routes through pressClean",
            funRegion(connectors, "fun featuredRow(").contains("NovaUi.pressClean(r)")
        )
        check(
            "P-1 NovaSettingsLook.optionRow: routes through pressClean",
            funRegion(look, "fun optionRow(").contains("NovaUi.pressClean(r)")
        )
        check(
            "P-1 NovaSettingsPicker.pickRow: routes through pressClean",
            funRegion(picker, "fun pickRow(").contains("NovaUi.pressClean(r)")
        )
        check(
            "P-1 NovaCalendarCard.dayCell: routes through pressClean",
            funRegion(calendar, "fun dayCell(").contains("NovaUi.pressClean(col)")
        )
        check(
            "P-1 NovaStepsView.doorHeaderView: routes through pressClean",
            funRegion(steps, "fun doorHeaderView(").contains("NovaUi.pressClean(header)")
        )
        val cards = src(lane, "NovaCards.kt")
        check(
            // Track 5 §4 expected NovaCards' buttons to come from
            // NovaUi.button; the real source has TWO local btn
            // builders constructing platform Buttons directly
            // (approval card, secure-tab card) — verified at
            // integration, treated at their own sites, pinned here.
            "P-1 NovaCards: both local btn builders route through pressClean with the animator cleared",
            cards.split("NovaUi.pressClean(b)").size - 1 >= 2 &&
                cards.split("stateListAnimator = null").size - 1 >= 2
        )

        // ---------- P-4 regression pins ----------
        val rowPress = funRegion(ui, "fun rowPress(")
        check("P-4: NovaUi.rowPress is found", rowPress.isNotEmpty())
        val pressedAt = rowPress.indexOf("intArrayOf(android.R.attr.state_pressed)")
        val defaultAt = rowPress.indexOf("intArrayOf(), normal")
        check(
            "P-4: rowPress state-list form unchanged — the pressed entry is added FIRST",
            pressedAt >= 0 && defaultAt > pressedAt
        )
        check(
            "P-4: rowPress default state is still the transparent fill",
            rowPress.contains("android.graphics.Color.TRANSPARENT")
        )
        val srcDir = File(lane, "project/src/com/nova/agent")
        val prodFiles = if (srcDir.isDirectory) {
            srcDir.listFiles()?.filter { it.isFile } ?: emptyList()
        } else emptyList()
        fun prodText(f: File): String =
            try { f.readText() } catch (e: Exception) { "" }
        // RE-PIN (parent sign-off SO-182-4, road (a), granted
        // 2026-11-27 at the vc182 bake): WindowManager is
        // allowed for display-rotation reads in NovaCallSight
        // only — the sight lane's frame source (built on her
        // proven NovaLinkScan Camera2 core) reads the LIVE
        // DISPLAY ROTATION for its upright-frame math
        // (windowManager?.defaultDisplay?.rotation). It adds
        // no view, no overlay, no LayoutParams — a read-only
        // use. The no-overlay substance is pinned separately
        // below: no WindowManager.LayoutParams and no
        // window-manager addView anywhere in the production
        // sources, and no WindowManager at all outside
        // NovaCallSight.kt.
        // BUILD 93 RE-PIN (2026-11-27): the voice strip
        // deletes NovaCallSight.kt entire with the live call,
        // so the SO-182-4 exception has no subject left — the
        // exception leg re-pins to the unexceptioned form:
        // NovaCallSight.kt is absent AND no WindowManager
        // stands anywhere in the production sources. The
        // no-overlay pin below stands exactly as it was.
        // Build 93 / the voice strip is the authority for
        // this re-pin.
        check(
            "P-4 (build 93 form): NovaCallSight.kt is absent — the SO-182-4 exception's subject left with the live call in the voice strip",
            prodFiles.none { it.name == "NovaCallSight.kt" }
        )
        val windowManagerAnywhere = prodFiles.any { f ->
            prodText(f).contains("WindowManager")
        }
        check(
            "P-4 (build 93 form): no WindowManager is introduced anywhere in the production sources — the named exception is gone with its file, no exceptions remain",
            !windowManagerAnywhere
        )
        check(
            "P-4: no overlay code anywhere — no WindowManager.LayoutParams and no window-manager addView in the production sources",
            prodFiles.none { f ->
                val t = prodText(f)
                t.contains("WindowManager.LayoutParams") || t.contains("windowManager.addView")
            }
        )

        if (failures == 0) {
            println("VC DEFECT ICONS FIXTURE: ALL PASS ($passes)")
        } else {
            println("VC DEFECT ICONS FIXTURE: $failures FAILURES ($passes passed)")
            kotlin.system.exitProcess(1)
        }
    }
}
