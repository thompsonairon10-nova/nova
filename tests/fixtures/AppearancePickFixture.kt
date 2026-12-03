package com.nova.agent

import java.io.File

/**
 * AppearancePickFixture — vc223 §APPEARANCE-PICK (owner
 * defect report 2026-12-03 04:13 EST: in the Appearance
 * tab he "can't see that it's really changing the color —
 * it doesn't show I selected that color"; the standing
 * defect behind it: message colours not applying until
 * a theme switch).
 *
 * Host proof of the two root fixes:
 *  (a) the SELECTED STATE shows: the picked swatch's ring
 *      is the heavy 3.5f (the shipped 2f read as part of
 *      the dot's own edge), and both Appearance dot rows
 *      draw a check over the picked dot (source shape).
 *  (b) the pick APPLIES on tap: the appearance render
 *      stamp (NovaSettingsLook.appearanceStampOf) moves
 *      when ANY single render input moves — the account's
 *      colour picks included — and the activity folds it
 *      into every message's version (source shape), so a
 *      pick rebinds the thread's rows on the next render
 *      instead of waiting for a recreate.
 *
 * Usage: AppearancePickFixture <tempdir> <laneRoot>
 */
object AppearancePickFixture {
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

        println("== (a) the picked swatch shows its ring ==")
        val ring = 0xFFE8EAF2.toInt()
        val shipped = NovaLoginLogic.AVATAR_COLORS[2]
        val black = NovaLoginLogic.AVATAR_COLORS[8]
        val white = NovaLoginLogic.AVATAR_COLORS[9]
        check("a picked colour carries the heavy ring", NovaLoginLogic.swatchEdge(shipped, true, ring) == (ring to 3.5f))
        check("an unpicked colour carries no ring", NovaLoginLogic.swatchEdge(shipped, false, ring) == null)
        check("picked black keeps its light edge, heavy", NovaLoginLogic.swatchEdge(black, true, ring) == (NovaUserIconLogic.INK_LIGHT to 3.5f))
        check("picked white keeps its dark edge, heavy", NovaLoginLogic.swatchEdge(white, true, ring) == (NovaUserIconLogic.INK_DARK to 3.5f))
        check("unpicked neutrals keep the hair edge", NovaLoginLogic.swatchEdge(black, false, ring) == (NovaUserIconLogic.INK_LIGHT to 1f))

        println("== (a) source shape: the check rides both dot rows ==")
        val look = src("NovaSettingsLook.kt")
        check("two check overlays stand (icon row + colours rows)", look.split("\"✓\"").size - 1 == 2)
        check("the check wears the ink that reads on the fill", look.contains("NovaUserIconLogic.inkOn(color)") && look.contains("idx == cur"))

        println("== (b) the stamp moves with every render input ==")
        val base = NovaSettingsLook.appearanceStampOf(
            theme = "dark", fontPct = 100, spacing = "regular", roundPct = 100,
            hisBubbles = true, herBubbles = true,
            avatarColor = 0, herBgPick = -1, hisFontPick = -1, herFontPick = -1
        )
        fun stamp(
            theme: String = "dark", fontPct: Int = 100, spacing: String = "regular", roundPct: Int = 100,
            hisBubbles: Boolean = true, herBubbles: Boolean = true,
            avatarColor: Int = 0, herBgPick: Int = -1, hisFontPick: Int = -1, herFontPick: Int = -1
        ): Long = NovaSettingsLook.appearanceStampOf(
            theme, fontPct, spacing, roundPct, hisBubbles, herBubbles,
            avatarColor, herBgPick, hisFontPick, herFontPick
        )
        check("same inputs, same stamp", stamp() == base)
        check("his colour pick moves the stamp", stamp(avatarColor = 3) != base)
        check("her background pick moves the stamp", stamp(herBgPick = 2) != base)
        check("his font pick moves the stamp", stamp(hisFontPick = 5) != base)
        check("her font pick moves the stamp", stamp(herFontPick = 1) != base)
        check("clearing a pick moves the stamp back", stamp(herBgPick = 2) != stamp() && stamp() == base)
        check("theme moves the stamp", stamp(theme = "light") != base)
        check("font size moves the stamp", stamp(fontPct = 110) != base)
        check("spacing moves the stamp", stamp(spacing = "roomy") != base)
        check("roundness moves the stamp", stamp(roundPct = 150) != base)
        check("his bubbles switch moves the stamp", stamp(hisBubbles = false) != base)
        check("her bubbles switch moves the stamp", stamp(herBubbles = false) != base)

        println("== (b) source shape: the fold stands in messageVersion ==")
        val main = src("NovaMainActivity.kt")
        check("messageVersion folds the appearance stamp", main.contains("NovaSettingsLook.appearanceRenderStamp()"))
        val lookSrc = src("NovaSettingsLook.kt")
        check("the live stamp reads the account's picks", lookSrc.contains("NovaBubbleColourLogic.pickOf(acct, NovaBubbleColourLogic.KEY_HER_BG)"))

        println("AppearancePickFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
