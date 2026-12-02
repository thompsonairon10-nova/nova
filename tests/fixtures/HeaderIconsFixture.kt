package com.nova.agent

import java.io.File

/**
 * HeaderIconsFixture — vc213 §ICONS (owner orders
 * 2026-12-01 10:01–10:02 EST: "The icons group and
 * message needs to go inside the shared icon" + "With
 * the speaker."): host proof that
 *  - the standalone GROUP tab and MESSAGE (Sister) icon
 *    are absent from the header's render path (no
 *    construction, no rightZone addView for either);
 *  - the SHARE icon stands (its tap still opens the
 *    share menu);
 *  - inside the share menu, the Group row and the
 *    Message row stand, wired to the same toggles the
 *    removed icons carried (toggleGroupPanelDoor /
 *    toggleSisterPanelDoor — the panels' own machinery);
 *  - the SPEAKER stands in there with them: both
 *    speaker rows (read-aloud toggle + the §TALK
 *    talk-back toggle) still stand in the menu, wired
 *    to NovaMessageRead exactly as before.
 *
 * Usage: HeaderIconsFixture <tempdir> <laneRoot>
 */
object HeaderIconsFixture {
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
        val export = File(lane, "project/src/com/nova/agent/NovaChatExport.kt").readText()

        // ---------- the standalone icons are gone from the header ----------
        check("no Group tab construction", !act.contains("val groupTabView"))
        check("no Group tab in the header row", !act.contains("rightZone.addView(groupTabView"))
        check("no Sister icon construction", !act.contains("val sisterHost = FrameLayout"))
        check("no Sister icon in the header row", !act.contains("rightZone.addView(sisterHost"))

        // ---------- the share icon stands ----------
        check("the share (Open) button still opens the menu", act.contains("NovaChatExport.showOpenMenu(this)"))

        // ---------- group + message stand inside the shared icon ----------
        check("the Group row stands in the menu", export.contains("\"Group\""))
        check("the Group row carries the tab's own toggle", export.contains("act.toggleGroupPanelDoor()"))
        check("the Message row stands in the menu", export.contains("\"Message\""))
        check("the Message row carries the icon's own toggle", export.contains("act.toggleSisterPanelDoor()"))
        check("the toggle doors stand on the activity", act.contains("fun toggleGroupPanelDoor()") && act.contains("fun toggleSisterPanelDoor()"))
        check(
            "the toggles reach the panels' own machinery",
            act.contains("if (groupPanelOpen) closeGroupPanel() else openGroupPanelDoor()") &&
                act.contains("if (sisterPanelOpen) closeSisterPanel() else openSisterPanelDoor()")
        )

        // ---------- the speaker stands in there with them ----------
        check("the speaker row stands in the menu", export.contains("NovaMessageRead.toggle(act)"))
        check("the talk-back row stands in the menu (§TALK unchanged)", export.contains("NovaMessageRead.toggleTalkBack(act)"))

        if (failures > 0) {
            println("HeaderIconsFixture: $failures FAILURE(S)")
            kotlin.system.exitProcess(1)
        }
        println("HeaderIconsFixture: ALL PASS")
    }
}
