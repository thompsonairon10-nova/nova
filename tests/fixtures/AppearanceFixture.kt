// AppearanceFixture — vc206 (Section D): the four new
// Appearance controls proven at their seams.
//   Defaults reproduce today's rendering EXACTLY: fade
//     identity at 100 (the colour comes back byte-
//     identical), font scale 1.0 at 100, roundness 1.0 at
//     100, spacing "regular" = 8dp (today's hard value).
//   The ruled surfaces are the real seams (source): the
//     header scrim, the panel scrim, the chat-menu scrim,
//     the chat-body text seam, the message wrap padding,
//     the two bubble bodies' corner radii.
//   HARD EDGE: no bubble-background control anywhere —
//     no key, no card, no seam (grep over the whole
//     production source); no new colour control; the
//     font FACE pick stands untouched.
// Run: AppearanceFixture <tempdir> <treeRoot>

package com.nova.agent

import java.io.File

private var failures = 0
private var checks = 0

private fun ok(cond: Boolean, label: String) {
    checks++
    if (cond) println("  PASS  $label")
    else { failures++; println("  FAIL  $label") }
}

object AppearanceFixture {
    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }

        println("== defaults reproduce today exactly ==")
        val colour = 0xFF336699.toInt()
        ok(NovaSettingsLook.fadeScale(100) == 1.0f, "fade scale is 1.0 at the default 100")
        ok(NovaSettingsLook.fadeColor(colour, NovaSettingsLook.fadeScale(100)) == colour, "fade at default returns the colour BYTE-IDENTICAL")
        ok(NovaSettingsLook.fadeColor(colour, 0.5f) != colour, "fade below default actually fades (the control is live)")
        ok(NovaSettingsLook.fontScale(100) == 1.0f, "font scale is 1.0 at the default 100")
        ok(NovaSettingsLook.roundScale(100) == 1.0f, "roundness scale is 1.0 at the default 100")
        ok(NovaSettingsLook.gapDpFor("regular") == 8, "spacing Regular = 8dp — today's exact per-side padding")
        ok(NovaSettingsLook.gapDpFor("tight") == 4 && NovaSettingsLook.gapDpFor("roomy") == 14, "Tight/Roomy stand either side of Regular")
        ok(NovaSettingsLook.gapDpFor("anything-else") == 8, "an unknown spacing mode falls back to today's value")

        println("== the four cards + seams (source) ==")
        val look = src("NovaSettingsLook.kt")
        ok(look.contains("fadeCard") && look.contains("fontSizeCard") && look.contains("spacingCard") && look.contains("roundnessCard"), "the four cards stand on the Appearance page")
        ok(look.contains("FADE_KEY = \"fadeLevelPct\"") && look.contains("FONT_KEY = \"chatFontScalePct\"") && look.contains("SPACING_KEY = \"messageSpacing\"") && look.contains("ROUND_KEY = \"bubbleRoundnessPct\""), "the four settings keys stand as named")
        val main = src("NovaMainActivity.kt")
        ok(main.contains("NovaSettingsLook.fadeColor(NovaTheme.spaceTop())"), "the header scrim's top colour is ruled by the fade")
        ok(main.contains("NovaSettingsLook.fadeColor(NovaTheme.scrimStrong())"), "the panel scrim is ruled by the fade")
        ok(main.contains("NovaSettingsLook.fadeColor(NovaTheme.scrimSoft())"), "the chat-menu scrim is ruled by the fade")
        ok(main.contains("NovaSettingsLook.fontScale()"), "chat body text rides the font scale at the selectableBody seam")
        ok(main.contains("NovaSettingsLook.messageGapDp()"), "message wrap padding rides the spacing seam")
        val ui = src("NovaUi.kt")
        ok(ui.contains("NovaSettingsLook.roundScale()"), "the bubble bodies' radii ride the roundness seam")

        println("== hard edges ==")
        var bubbleBgHits = 0
        srcDir.walkTopDown().filter { it.isFile && (it.extension == "kt" || it.extension == "java") }.forEach { f ->
            val t = f.readText()
            if (t.contains("bubbleBackground") || t.contains("bubbleBg") || t.contains("Bubble background")) bubbleBgHits++
        }
        ok(bubbleBgHits == 0, "NO bubble-background key/control/seam anywhere in production source")
        ok(look.contains("Message colours"), "the standing Message colours card stands untouched")
        ok(!look.contains("bubbleBackground"), "the Appearance page itself carries no bubble-background control")

        println("APPEARANCE: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
