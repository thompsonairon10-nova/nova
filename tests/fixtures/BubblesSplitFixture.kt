package com.nova.agent

import java.io.File

/**
 * BubblesSplitFixture — vc223 §BUBBLES-SPLIT (owner order
 * 2026-12-03 04:13 EST: "you got take off bubble for both
 * at one time no each one should be able to do the ..like
 * I can get my bubble on and turn off novas").
 *
 * Host proof of the split seams: the migration decision
 * (a side's own value wins; the legacy switch's last
 * value serves until a side is first picked; nothing
 * stored reads as on), the four on/off combinations
 * standing independently per side, and the source shape:
 * two cards on the Appearance page, two keys, and the
 * message render reading each side's own switch at its
 * own branch.
 *
 * Usage: BubblesSplitFixture <tempdir> <laneRoot>
 */
object BubblesSplitFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }

        println("== migration: both sides start at the old switch's last value ==")
        check("nothing stored anywhere reads on", NovaSettingsLook.bubblesSideShown(null, null))
        check("legacy off serves a side never picked", !NovaSettingsLook.bubblesSideShown(null, "off"))
        check("legacy on serves a side never picked", NovaSettingsLook.bubblesSideShown(null, "on"))
        check("a side's own off beats legacy on", !NovaSettingsLook.bubblesSideShown("off", "on"))
        check("a side's own on beats legacy off", NovaSettingsLook.bubblesSideShown("on", "off"))
        check("only \"off\" hides — a corrupt value reads on", NovaSettingsLook.bubblesSideShown("banana", null))

        println("== the four combinations stand independently ==")
        fun pair(his: String?, her: String?): Pair<Boolean, Boolean> =
            NovaSettingsLook.bubblesSideShown(his, null) to NovaSettingsLook.bubblesSideShown(her, null)
        check("his on, hers on", pair("on", "on") == (true to true))
        check("his on, hers OFF (his words' case)", pair("on", "off") == (true to false))
        check("his off, hers on", pair("off", "on") == (false to true))
        check("his off, hers off", pair("off", "off") == (false to false))

        println("== source shape: two switches, two render reads ==")
        val look = src("NovaSettingsLook.kt")
        check("two keys stand", look.contains("YOUR_BUBBLES_KEY = \"yourBubbles\"") && look.contains("HER_BUBBLES_KEY = \"novaBubbles\""))
        check("two cards stand", look.contains("\"Your bubbles\"") && look.contains("\"Nova's bubbles\""))
        check("both live seams stand", look.contains("fun hisBubblesShown()") && look.contains("fun herBubblesShown()"))
        val main = src("NovaMainActivity.kt")
        check("the render reads his switch", main.contains("NovaSettingsLook.hisBubblesShown()"))
        check("the render reads her switch", main.contains("NovaSettingsLook.herBubblesShown()"))
        check("his branch wears his switch", main.contains("if (hisBubblesShown) {"))
        check("her branch wears her switch", main.contains("if (herBubblesShown) {"))
        check("the one-switch render read is gone", !main.contains("NovaSettingsLook.bubblesShown()"))

        println("BubblesSplitFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
