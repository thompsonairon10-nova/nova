package com.nova.agent

import java.io.File

/**
 * Vc99ThemeFixture — host proof for vc99 / v15.5.12: the
 * owner's PREMIUM THEMES (spec of record 2026-11-19,
 * superseding the White Professional / Midnight
 * Professional palettes). Light: bg/surface #FFFFFF,
 * secondary #F7F7F8, divider #E5E5E5, primary charcoal
 * #252B35 with white ink, user bubble the subtle grey
 * secondary with charcoal ink. Dark: bg/primary surface
 * #212121, secondary #2F2F2F, elevated #303030, divider
 * #424242, primary the near-white step #ECEEF0 with
 * charcoal ink, user bubble #2F2F2F with white ink.
 *
 * Asserts:
 *  - the mode seam (ThemeFixture's pattern): the stored
 *    pick drives NovaTheme.dark through applyFromStore;
 *  - every mode-following token equals its SPEC value in
 *    BOTH modes (values resolved from the shipped
 *    NovaTheme SOURCE, the Vc66/Vc73 resolver pattern —
 *    the host android.jar's Color is a stub);
 *  - NO-RESIDUE: no mode-following token returns any
 *    old-palette value in either mode (stay-dark and
 *    identity tokens are out of scope — this fixture only
 *    calls mode-following tokens);
 *  - pairing contrast computed in-fixture >= 4.5 (the
 *    spec's contrast-proper requirement);
 *  - the selectedTab regression pin (the vc96 derivation,
 *    untouched by the theme work);
 *  - preset retirement: a stored chatAccent pick of
 *    "pine"/"lagoon" no longer moves primary()/userBubble()
 *    — both return the spec values regardless;
 *  - tokens the spec does NOT name are pinned by
 *    RELATIONSHIP, not invented literals (muted's contrast
 *    on bg, borderStrong != hairline, primaryPressed !=
 *    primary, faint a distinct step, the semantic set
 *    pairwise distinct).
 *
 * Usage: Vc99ThemeFixture <tempdir> <lane-root>
 */
object Vc99ThemeFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0]); dir.mkdirs()
        File(dir, "nova_store").mkdirs()
        val themeSrc = File(args[1], "project/src/com/nova/agent/NovaTheme.kt").readText()

        // ---------- token resolver (Vc66/Vc73 pattern) ----------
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

        // ---------- the mode seam (ThemeFixture's pattern) ----------
        NovaStore.initForAccount(dir, "vc99-theme-fixture")
        NovaStore.settings().put("theme", "dark")
        NovaTheme.applyFromStore()
        check("vc99 mode seam: stored pick \"dark\" applies DARK through applyFromStore", NovaTheme.dark)
        NovaStore.settings().put("theme", "light")
        NovaTheme.applyFromStore()
        check("vc99 mode seam: stored pick \"light\" applies LIGHT through applyFromStore", !NovaTheme.dark)

        // ---------- spec values, both modes ----------
        // token -> (dark rgb, light rgb), the spec's values.
        val spec = listOf(
            Triple("bg", rgbOf(33, 33, 33), rgbOf(255, 255, 255)),
            Triple("surface", rgbOf(33, 33, 33), rgbOf(255, 255, 255)),
            Triple("surfaceAlt", rgbOf(47, 47, 47), rgbOf(247, 247, 248)),
            Triple("surfaceElevated", rgbOf(48, 48, 48), rgbOf(255, 255, 255)),
            Triple("hairline", rgbOf(66, 66, 66), rgbOf(229, 229, 229)),
            Triple("inputBg", rgbOf(47, 47, 47), rgbOf(247, 247, 248)),
            Triple("primary", rgbOf(236, 238, 240), rgbOf(37, 43, 53)),
            Triple("onPrimary", rgbOf(23, 27, 34), rgbOf(255, 255, 255)),
            Triple("accent", rgbOf(236, 238, 240), rgbOf(37, 43, 53)),
            Triple("userBubble", rgbOf(47, 47, 47), rgbOf(247, 247, 248)),
            Triple("hisBubble", rgbOf(47, 47, 47), rgbOf(247, 247, 248)),
            Triple("herBubble", rgbOf(33, 33, 33), rgbOf(255, 255, 255)),
            Triple("hisInk", rgbOf(255, 255, 255), rgbOf(23, 27, 34)),
            Triple("tabGlow", rgbOf(66, 66, 66), rgbOf(229, 229, 229))
        )
        for ((token, darkVal, lightVal) in spec) {
            check("vc99 spec value: $token (dark)", evalToken(token, true) == darkVal)
            check("vc99 spec value: $token (light)", evalToken(token, false) == lightVal)
        }

        // ---------- no residue of the old palettes ----------
        val oldPalette = setOf(
            rgbOf(18, 20, 23), rgbOf(28, 31, 36), rgbOf(35, 38, 44), rgbOf(51, 55, 62),
            rgbOf(244, 246, 248), rgbOf(238, 241, 245), rgbOf(225, 229, 235),
            rgbOf(11, 110, 99), rgbOf(46, 168, 154)
        )
        for ((token, _, _) in spec) {
            check(
                "vc99 no-residue: $token returns no old-palette value in either mode",
                evalToken(token, true) !in oldPalette && evalToken(token, false) !in oldPalette
            )
        }

        // ---------- pairing contrast, computed in-fixture ----------
        fun lumOf(packed: Int): Double {
            fun lin(c: Int): Double {
                val s = c / 255.0
                return if (s <= 0.03928) s / 12.92 else Math.pow((s + 0.055) / 1.055, 2.4)
            }
            return 0.2126 * lin((packed shr 16) and 0xFF) + 0.7152 * lin((packed shr 8) and 0xFF) + 0.0722 * lin(packed and 0xFF)
        }
        fun contrastOf(a: Int, b: Int): Double {
            val la = lumOf(a); val lb = lumOf(b)
            return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
        }
        fun pair(name: String, ink: String, ground: String, dark: Boolean) =
            check("vc99 contrast >= 4.5: $name", contrastOf(evalToken(ink, dark), evalToken(ground, dark)) >= 4.5)
        for (dark in listOf(true, false)) {
            val m = if (dark) "dark" else "light"
            for (ground in listOf("bg", "surface", "surfaceAlt", "surfaceElevated")) {
                pair("$m text/$ground", "text", ground, dark)
            }
            pair("$m muted/bg", "muted", "bg", dark)
            pair("$m hisInk/userBubble", "hisInk", "userBubble", dark)
            pair("$m onPrimary/primary", "onPrimary", "primary", dark)
        }

        // ---------- relationships for the unnamed tokens ----------
        check(
            "vc99 relationship: borderStrong is a distinct step from hairline in both modes (the spec does not name it)",
            evalToken("borderStrong", true) != evalToken("hairline", true) &&
                evalToken("borderStrong", false) != evalToken("hairline", false)
        )
        check(
            "vc99 relationship: primaryPressed differs from primary in both modes (a real pressed state, unnamed by the spec)",
            evalToken("primaryPressed", true) != evalToken("primary", true) &&
                evalToken("primaryPressed", false) != evalToken("primary", false)
        )
        check(
            "vc99 relationship: faint is a distinct step — neither text nor muted — in both modes (unnamed by the spec)",
            listOf(true, false).all { d ->
                evalToken("faint", d) != evalToken("text", d) && evalToken("faint", d) != evalToken("muted", d)
            }
        )
        check(
            "vc99 relationship: the semantic set stays pairwise distinct in both modes (the spec: errors/warnings/success distinct)",
            listOf(true, false).all { d ->
                val s = listOf(evalToken("ok", d), evalToken("warn", d), evalToken("danger", d), evalToken("info", d))
                s.distinct().size == s.size
            }
        )

        // ---------- selectedTab regression pin (vc96, untouched) ----------
        for (id in listOf("chat", "ideas", "goals", "feeds")) {
            check("vc99 selectedTab regression: remembered \"$id\" stands", NovaPanelLogic.selectedTab(id) == id)
        }
        check("vc99 selectedTab regression: garbage falls back to \"chat\"", NovaPanelLogic.selectedTab("bogus") == "chat")
        check("vc99 selectedTab regression: empty falls back to \"chat\"", NovaPanelLogic.selectedTab("") == "chat")

        // ---------- preset retirement ----------
        check(
            "vc99 preset retirement (source): primary/accent/userBubble/hisBubble no longer pass through the preset seam",
            listOf("primary", "accent", "userBubble", "hisBubble").all { !(funBodies[it] ?: "").contains("chatAccentOr") }
        )
        for (pick in listOf("pine", "lagoon")) {
            NovaStore.settings().put("chatAccent", pick)
            NovaTheme.applyFromStore()
            check("vc99 preset retirement: the stored pick \"$pick\" reaches the seam (chatAccentPick)", NovaTheme.chatAccentPick == pick)
            check(
                "vc99 preset retirement: with pick \"$pick\", primary() still returns the spec pair",
                evalToken("primary", true) == rgbOf(236, 238, 240) && evalToken("primary", false) == rgbOf(37, 43, 53)
            )
            check(
                "vc99 preset retirement: with pick \"$pick\", userBubble() still returns the spec pair",
                evalToken("userBubble", true) == rgbOf(47, 47, 47) && evalToken("userBubble", false) == rgbOf(247, 247, 248)
            )
        }
        NovaStore.settings().put("chatAccent", "")

        println("Vc99ThemeFixture: $checks checks, $failures FAILURES")
        if (failures > 0) {
            println("Vc99ThemeFixture: FAILURES PRESENT")
            kotlin.system.exitProcess(1)
        }
        println("Vc99ThemeFixture: ALL PASS")
    }
}
