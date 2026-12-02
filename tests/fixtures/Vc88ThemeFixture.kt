package com.nova.agent

import java.io.File

/**
 * Vc88ThemeFixture — the theme-values fixture, REWRITTEN for
 * vc99 (gate-expectation correction, PRE-FREEZE, recorded
 * here as the fence requires).
 *
 * CORRECTION (owner's premium-themes spec, 2026-11-19,
 * supersedes the pinned palette): this fixture's whole
 * subject was the vc88 White Professional LIGHT palette
 * (owner order 2026-11-18 14:09 + 14:16 EST). The owner's
 * premium-themes spec of 2026-11-19 supersedes BOTH
 * Professional palettes token for token — light #FFFFFF /
 * #F7F7F8 / #E5E5E5, dark #212121 / #2F2F2F / #303030 /
 * #424242, primary charcoal #252B35 in light flipping to
 * the near-white step in dark, the user bubble a subtle
 * grey surface in both modes. Every value pin below is
 * therefore re-pinned to the SPEC values, in BOTH modes
 * (the vc88 light-only scope is superseded with its
 * palette). The fixture's STRUCTURAL assertions stand
 * unchanged: panel and chat resolve to the same theme
 * (Tokens delegates to the same functions), the three-way
 * Appearance (Dark / Light / System — the middle row's
 * name follows the spec's Light naming) with the System
 * leg on the pure systemDark seam, and the
 * recreate-on-change root fix. Values the spec does not
 * name and the old fixture already pinned (primaryPressed
 * light #111827, secondaryText, muted, the badge grounds)
 * are KEPT at their pinned values. Three unnamed steps
 * were re-based by the token lane against the new
 * grounds, and their pins follow the landed values with
 * the reason stated at the pin: faint and the light
 * ok/warn inks (nudged so their pairings clear 4.5 — the
 * spec's contrast-proper requirement) and borderStrong
 * (re-based on the new divider step).
 *
 * Form (unchanged from the vc88 Change 16 rewrite): every
 * value check evaluates the SHIPPED SOURCE textually,
 * Vc73LookFixture-style (funBodies extraction + evalToken +
 * rgbOf) — no Android runtime call.
 *
 * Usage: Vc88ThemeFixture <tempdir> <lane-root>
 */
object Vc88ThemeFixture {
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
        val tree = File(args[1])
        fun src(rel: String) = File(tree, rel).readText()
        val themeSrc = src("project/src/com/nova/agent/NovaTheme.kt")

        // ---------- token resolver (Vc73LookFixture pattern) ----------
        val funBodies = HashMap<String, String>()
        for (m in Regex("""fun (\w+)\(\): Int = (.+)""").findAll(themeSrc)) {
            funBodies[m.groupValues[1]] = m.groupValues[2].trim()
        }
        fun rgbOf(r: Int, g: Int, b: Int): Int = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
        fun evalToken(name: String, dark: Boolean, depth: Int = 0): Int {
            if (depth > 6) return Int.MIN_VALUE
            var body = funBodies[name] ?: return Int.MIN_VALUE
            val ifM = Regex("""if \(dark\) (.+) else (.+)""").find(body)
            if (ifM != null) body = if (dark) ifM.groupValues[1].trim() else ifM.groupValues[2].trim()
            val rgbM = Regex("""Color\.rgb\((\d+), (\d+), (\d+)\)""").find(body)
            if (rgbM != null) return rgbOf(rgbM.groupValues[1].toInt(), rgbM.groupValues[2].toInt(), rgbM.groupValues[3].toInt())
            val argbM = Regex("""Color\.argb\((\d+), (\d+), (\d+), (\d+)\)""").find(body)
            if (argbM != null) return (argbM.groupValues[1].toInt() shl 24) or (argbM.groupValues[2].toInt() shl 16) or (argbM.groupValues[3].toInt() shl 8) or argbM.groupValues[4].toInt()
            if (body.startsWith("Color.WHITE")) return -1
            if (body.startsWith("Color.BLACK")) return -16777216
            val delM = Regex("""(\w+)\(\)""").find(body)
            if (delM != null) return evalToken(delM.groupValues[1], dark, depth + 1)
            return Int.MIN_VALUE
        }
        fun light(name: String) = evalToken(name, false)
        fun dark(name: String) = evalToken(name, true)

        // ---------- LIGHT: the premium-themes spec values ----------
        // CORRECTION (premium-themes spec, 2026-11-19): page
        // ground #F4F6F8 -> #FFFFFF; secondary #EEF1F5 ->
        // #F7F7F8; input #F8FAFC -> #F7F7F8 (the secondary
        // surface); hairline #E1E5EB -> #E5E5E5.
        check("vc99 premium light: page ground is #FFFFFF", light("bg") == rgbOf(255, 255, 255))
        check("vc99 premium light: cards/panel surface is #FFFFFF", light("surface") == rgbOf(255, 255, 255))
        check("vc99 premium light: secondary surface is #F7F7F8", light("surfaceAlt") == rgbOf(247, 247, 248))
        check("vc99 premium light: elevated surface is #FFFFFF", light("surfaceElevated") == rgbOf(255, 255, 255))
        check("vc99 premium light: input ground is #F7F7F8 (the secondary surface)", light("inputBg") == rgbOf(247, 247, 248))
        check("vc99 premium light: composer wears the input ground", light("composerFill") == light("inputBg"))
        check("vc99 premium light: primary is charcoal #252B35", light("primary") == rgbOf(37, 43, 53))
        check("vc99 premium light: primary pressed is #111827 (kept — the spec does not move it)", light("primaryPressed") == rgbOf(17, 24, 39))
        check("vc99 premium light: ink on primary is white", light("onPrimary") == rgbOf(255, 255, 255))
        check("vc99 premium light: secondary fill is #F7F7F8 with ink #273142 (ink kept)",
            light("secondaryFill") == rgbOf(247, 247, 248) && light("secondaryText") == rgbOf(39, 49, 66))
        check("vc99 premium light: text #171B22 and muted #667085 (kept — the spec does not name them); faint #687287 (nudged by the token lane so the faint pairs clear 4.5 on the new grounds — contrast proper)",
            light("text") == rgbOf(23, 27, 34) && light("muted") == rgbOf(102, 112, 133) &&
                light("faint") == rgbOf(104, 114, 135))
        check("vc99 premium light: divider #E5E5E5, strong border #D5D5D5 (the strong step re-based on the new divider)",
            light("hairline") == rgbOf(229, 229, 229) && light("borderStrong") == rgbOf(213, 213, 213))
        check("vc99 premium light: accent follows the primary pair — charcoal #252B35", light("accent") == rgbOf(37, 43, 53))
        check("vc99 premium light: user bubble is the subtle grey #F7F7F8 with charcoal ink #171B22",
            light("userBubble") == rgbOf(247, 247, 248) && light("hisBubble") == rgbOf(247, 247, 248) &&
                light("hisInk") == rgbOf(23, 27, 34))
        check("vc99 premium light: her bubble is the primary surface #FFFFFF", light("herBubble") == rgbOf(255, 255, 255))
        check("vc99 premium light: tab glow is the divider grey #E5E5E5 (mode-following, no teal)", light("tabGlow") == rgbOf(229, 229, 229))
        check("vc99 premium light: status inks — success #157D56 and warning #9F6108 (nudged so their badge pairings clear 4.5 on the new grounds — contrast proper), danger #B42318, info #315D9C (kept)",
            light("ok") == rgbOf(21, 125, 86) && light("warn") == rgbOf(159, 97, 8) &&
                light("danger") == rgbOf(180, 35, 24) && light("info") == rgbOf(49, 93, 156))
        check("vc99 premium light: soft status badge grounds — #E8F7EF / #FFF5DF / #FEECEB / #EAF2FF (kept)",
            light("okBg") == rgbOf(232, 247, 239) && light("warnBg") == rgbOf(255, 245, 223) &&
                light("dangerBg") == rgbOf(254, 236, 235) && light("infoBg") == rgbOf(234, 242, 255))
        check("vc99 premium light: tab bar + her sheet wear the card surface",
            light("tabBarBg") == light("surface") && light("herSheetGround") == light("surface"))
        check("vc99 premium light: radius scale is the standing 10/16/22/28/pill (Radius consts in source — geometry does not change with the palette)",
            themeSrc.contains("const val SMALL: Int = 10") && themeSrc.contains("const val MEDIUM: Int = 16") &&
                themeSrc.contains("const val LARGE: Int = 22") && themeSrc.contains("const val XLARGE: Int = 28"))

        // ---------- DARK: the premium-themes spec values ----------
        // CORRECTION (premium-themes spec, 2026-11-19): the
        // dark grounds leave the #121417 family entirely —
        // bg/primary surface #212121, secondary #2F2F2F,
        // elevated #303030, divider #424242; primary flips
        // to the near-white step with charcoal ink.
        check("vc99 premium dark: page ground is #212121", dark("bg") == rgbOf(33, 33, 33))
        check("vc99 premium dark: primary surface is #212121", dark("surface") == rgbOf(33, 33, 33))
        check("vc99 premium dark: secondary surface is #2F2F2F", dark("surfaceAlt") == rgbOf(47, 47, 47))
        check("vc99 premium dark: elevated surface is #303030 (the new distinct step)", dark("surfaceElevated") == rgbOf(48, 48, 48))
        check("vc99 premium dark: input ground is #2F2F2F (the secondary surface)", dark("inputBg") == rgbOf(47, 47, 47))
        check("vc99 premium dark: primary is the near-white step #ECEEF0 with charcoal ink #171B22",
            dark("primary") == rgbOf(236, 238, 240) && dark("onPrimary") == rgbOf(23, 27, 34))
        check("vc99 premium dark: accent follows the primary pair — #ECEEF0", dark("accent") == rgbOf(236, 238, 240))
        check("vc99 premium dark: divider is #424242", dark("hairline") == rgbOf(66, 66, 66))
        check("vc99 premium dark: text is #ECEEF0 (kept — the spec's white/soft-grey step)", dark("text") == rgbOf(236, 238, 240))
        check("vc99 premium dark: user bubble is the subtle grey #2F2F2F with white ink",
            dark("userBubble") == rgbOf(47, 47, 47) && dark("hisBubble") == rgbOf(47, 47, 47) &&
                dark("hisInk") == rgbOf(255, 255, 255))
        check("vc99 premium dark: her bubble is the primary surface #212121", dark("herBubble") == rgbOf(33, 33, 33))
        check("vc99 premium dark: tab glow is the divider grey #424242 (mode-following, no teal)", dark("tabGlow") == rgbOf(66, 66, 66))

        // Panel and chat resolve to the SAME theme: the
        // Tokens dialect (act.theme, the panel's handle)
        // delegates to the same functions the chat reads —
        // pinned on the shipped delegation shape, with the
        // values themselves proven by the evalToken checks
        // above (one source of truth, both surfaces).
        check(
            "vc88 change9 (structural, stands): panel tokens and chat tokens are one theme (Tokens delegates to the same functions — no mixed render is possible from the token layer)",
            themeSrc.contains("val bg: Int get() = bg()") &&
                themeSrc.contains("val surface: Int get() = surface()") &&
                themeSrc.contains("val text: Int get() = text()") &&
                themeSrc.contains("val primary: Int get() = NovaTheme.primary()") &&
                themeSrc.contains("val inputBg: Int get() = NovaTheme.inputBg()")
        )

        // System leg: the pure night-bits seam, pinned on its
        // shipped body (NovaTheme.kt: systemDark is
        // `(uiMode and 0x30) == 0x20` — UI_MODE_NIGHT_YES
        // under the night mask).
        check(
            "vc88 change9 (structural, stands): System follows the device night mode (UI_MODE_NIGHT_YES=0x20 under mask 0x30 — systemDark's shipped body)",
            themeSrc.contains("fun systemDark(uiMode: Int): Boolean") &&
                themeSrc.contains("(uiMode and 0x30) == 0x20")
        )
        check(
            "vc88 change9 (structural, stands): applyFromStore routes the \"system\" pick to the device-night read",
            themeSrc.contains("\"system\" -> deviceNight()")
        )

        // The Appearance page: three rows + the recreate fix.
        // CORRECTION (premium-themes spec, 2026-11-19): the
        // middle row's name follows the spec's naming — the
        // pick is Dark / Light / System (was Dark / White /
        // System under White Professional).
        val look = src("project/src/com/nova/agent/NovaSettingsLook.kt")
        check(
            "vc99 premium: the Appearance page offers Dark / Light / System (the three-way pick of record, spec naming)",
            look.contains("\"Light\"") && look.contains("\"Dark\"") && look.contains("\"System\"") &&
                look.contains("setTheme(\"system\", act)")
        )
        check(
            "vc88 change9 (structural, stands): a mode change RECREATES the activity — every already-built surface rebuilds in the new mode (the mixed-theme root fix)",
            look.contains("act.recreate()")
        )
        check(
            "vc88 change9 (structural, stands): the page no longer denies System exists",
            !look.contains("There is no System mode")
        )

        if (failures > 0) {
            println("VC88-THEME: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC88-THEME: ALL PASS")
    }
}
