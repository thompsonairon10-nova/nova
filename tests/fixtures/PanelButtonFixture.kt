package com.nova.agent

import java.io.File

/**
 * PanelButtonFixture — vc213 §MENU (owner order
 * 2026-12-01 10:01 EST: "The 3 line on the top right
 * needs to go cus it double was to open i just want one
 * way which is me side of me pull it"): host proof that
 *  - the three-line panel BUTTON is absent from the
 *    render path: no construction, no glyph load, no
 *    header addView, no toggle listener for it stands
 *    in NovaMainActivity (the removal note's comments
 *    may name it — the assertions are code-shaped, so a
 *    comment cannot pass or fail them);
 *  - the PANEL itself stands whole (openPanel + the
 *    panel's own builders untouched);
 *  - his side pull stands untouched and still opens
 *    the panel: the swipe listener still judges by
 *    NovaPanelLogic.panelOpenSwipe and fires openPanel,
 *    and the swipe rule itself behaves (a clear
 *    rightward pull opens; a vertical scroll, a
 *    leftward drag and a short nudge never do).
 *
 * Usage: PanelButtonFixture <tempdir> <laneRoot>
 */
object PanelButtonFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val lane = File(args[1])
        val act = File(lane, "project/src/com/nova/agent/NovaMainActivity.kt").readText()
        val screens = File(lane, "project/src/com/nova/agent/NovaScreens.kt").readText()

        // ---------- the button is absent from the render path ----------
        check("no panel-button construction (menuBtn)", !act.contains("val menuBtn") && !act.contains("addView(menuBtn"))
        check("no dots-and-lines glyph load", !act.contains("lineIcon(this, \"ic_panel_dots_lines\""))
        check("no Toggle-left-panel description set", !act.contains("contentDescription = \"Toggle left panel\""))
        check("no menuButton field write", !act.contains("menuButton ="))
        check("no dock toggle on a button tap", !act.contains("toggleDockPanel(NovaLayoutState.LEFT) else openPanel()"))

        // ---------- the panel stands whole ----------
        check("openPanel still stands", act.contains("fun openPanel("))
        check("the panel's own builders stand", screens.contains("fun panelTabRow"))

        // ---------- his pull stands and still opens the panel ----------
        val swipeIdx = act.indexOf("NovaPanelLogic.panelOpenSwipe(")
        check("the swipe listener still judges by panelOpenSwipe", swipeIdx >= 0)
        check(
            "the swipe still fires openPanel",
            swipeIdx >= 0 && act.substring(swipeIdx, minOf(swipeIdx + 600, act.length)).contains("openPanel()")
        )
        val min = 96f // 48dp at 2x — the rule is density-free
        check("a clear rightward pull opens", NovaPanelLogic.panelOpenSwipe(200f, 40f, min))
        check("a vertical scroll never opens", !NovaPanelLogic.panelOpenSwipe(200f, 150f, min))
        check("a leftward drag never opens", !NovaPanelLogic.panelOpenSwipe(-200f, 0f, min))
        check("a short nudge never opens", !NovaPanelLogic.panelOpenSwipe(50f, 0f, min))

        if (failures > 0) {
            println("PanelButtonFixture: $failures FAILURE(S)")
            kotlin.system.exitProcess(1)
        }
        println("PanelButtonFixture: ALL PASS")
    }
}
