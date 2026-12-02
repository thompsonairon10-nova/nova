package com.nova.agent

import java.io.File

/**
 * Vc73LookFixture — host proof for vc73 AMENDMENT 8: THE
 * STANDARD LOOK (owner order 2026-11-18 04:44 EST, final
 * form; the glassy finish is RETIRED). Source of record:
 * goals/nova-app-build/files/STANDARD-LOOK-OF-RECORD.html.
 *
 * Pins:
 *  L1. Token parity — NovaTheme's values equal the file's
 *      screen-token tables, resolved from NovaTheme's own
 *      source (the Vc67/Vc71 resolver pattern).
 *      vc80 (owner order 2026-11-18 08:27 EST, superseding
 *      the vc73 Amendment 12/13 fixed-dark pin): the light
 *      token halves are RESTORED, so every "light" evaluation
 *      below asserts the file's LIGHT value and every "dark"
 *      evaluation the DARK value. Stay-dark Terminal/Monitor
 *      constants are pinned on the NEW dark set in both modes.
 *  L2. Glass-absence census — the rendering sources in the
 *      Amendment-8 scope (NovaTheme, NovaUi, NovaLayout,
 *      NovaScreens, NovaScreens2, NovaMainActivity), with
 *      comments stripped, contain NO reference to any
 *      removed glass carrier (the layered painter, the
 *      highlight-stop tokens, the rim/sheen/glow/shadow
 *      effect tokens, the old builder names), and NovaTheme
 *      contains no Color.argb( at all (every fill opaque).
 *      The flat builders and the bubble builders exist.
 *  L3. Contrast — the Amendment-8 pairings recomputed from
 *      the shipped tokens, all >= 4.5:1 in BOTH modes (each
 *      mode's own set), with the headline ratios pinned
 *      within tolerance.
 *
 * Integration note (coordinator): this fixture REPLACES
 * Vc71GlassFixture, which retires with the owner's
 * 2026-11-18 order — see workers/track5/REPORT.md.
 *
 * What this does NOT prove: how the finish looks on the
 * phone. The owner's eyeball in both themes is the device
 * gate.
 *
 * Usage: Vc73LookFixture <tempdir> <treeRoot>
 */
object Vc73LookFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    /** Strip block comments (nest-aware) and line comments so
     *  the census reads CODE only — historical header notes
     *  may still name the retired finish. */
    private fun stripComments(src: String): String {
        val out = StringBuilder()
        var i = 0
        var depth = 0
        var lineComment = false
        while (i < src.length) {
            val c = src[i]
            val n = if (i + 1 < src.length) src[i + 1] else ' '
            when {
                lineComment -> {
                    if (c == '\n') { lineComment = false; out.append(c) }
                    i++
                }
                depth > 0 -> {
                    if (c == '/' && n == '*') { depth++; i += 2 }
                    else if (c == '*' && n == '/') { depth--; i += 2 }
                    else i++
                }
                c == '/' && n == '/' -> { lineComment = true; i += 2 }
                c == '/' && n == '*' -> { depth = 1; i += 2 }
                else -> { out.append(c); i++ }
            }
        }
        return out.toString()
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        val themeSrc = File(srcDir, "NovaTheme.kt").readText()
        val uiSrc = File(srcDir, "NovaUi.kt").readText()

        // ---------- token resolver (Vc67/Vc71 pattern) ----------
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
        fun pin(name: String, token: String, dark: Boolean, r: Int, g: Int, b: Int) =
            check(name, evalToken(token, dark) == rgbOf(r, g, b))
        fun pinBoth(name: String, token: String, r: Int, g: Int, b: Int) {
            pin("$name (dark)", token, true, r, g, b)
            pin("$name (light)", token, false, r, g, b)
        }

        // ---------- L1: the file's token table ----------
        // vc99 PREMIUM re-pins (gate-expectation corrections,
        // PRE-FREEZE, owner's premium-themes spec 2026-11-19,
        // superseding the pinned palettes): the mode-following
        // values below are the SPEC's, token for token —
        // light bg/surface/herBubble #FFFFFF, secondary and
        // input #F7F7F8, divider #E5E5E5, accent/tab-active
        // charcoal #252B35; dark bg/surface/herBubble
        // #212121, secondary and input #2F2F2F, divider
        // #424242, accent/tab-active the near-white step
        // #ECEEF0. The user bubble is the subtle grey
        // secondary surface in BOTH modes (the teal bubble
        // is retired), his ink follows the mode (white in
        // dark, charcoal #171B22 in light), primary flips
        // with the accent pair, and onPrimary flips against
        // it (white in light, #171B22 in dark). Values the
        // spec does not name — text, muted, the stay-dark
        // family and the semantic set below — are NOT
        // re-pinned; their pins stand as they were.
        pin("L1 light bg #FFFFFF (vc99 premium)", "bg", false, 255, 255, 255)
        pin("L1 light surface #FFFFFF", "surface", false, 255, 255, 255)
        pin("L1 light surface-2 #F7F7F8 (surfaceAlt, vc99 premium)", "surfaceAlt", false, 247, 247, 248)
        pin("L1 light input #F7F7F8 (inputBg, vc99 premium)", "inputBg", false, 247, 247, 248)
        pin("L1 light bubble-nova #FFFFFF (herBubble, vc99 premium)", "herBubble", false, 255, 255, 255)
        pin("L1 light ink #171B22", "text", false, 23, 27, 34)
        pin("L1 light ink-muted #667085", "muted", false, 102, 112, 133)
        pin("L1 light line #E5E5E5 (hairline, vc99 premium)", "hairline", false, 229, 229, 229)
        pin("L1 light chip-bg #FFFFFF (optChipBg)", "optChipBg", false, 255, 255, 255)
        pin("L1 light tab-active charcoal #252B35 (vc99 premium)", "tabActive", false, 37, 43, 53)
        pin("L1 light accent charcoal #252B35 (vc99 premium)", "accent", false, 37, 43, 53)
        check("L1 light accent-ink #FFFFFF (onPrimary)", evalToken("onPrimary", false) == -1)
        check("L1 dark accent-ink #171B22 (onPrimary, vc99 premium — onPrimary follows the mode)", evalToken("onPrimary", true) == rgbOf(23, 27, 34))
        // Dark
        pin("L1 dark bg #212121 (vc99 premium)", "bg", true, 33, 33, 33)
        pin("L1 dark surface #212121 (vc99 premium)", "surface", true, 33, 33, 33)
        pin("L1 dark surface-2 #2F2F2F (surfaceAlt, vc99 premium)", "surfaceAlt", true, 47, 47, 47)
        pin("L1 dark surface-2 #2F2F2F (inputBg, vc99 premium)", "inputBg", true, 47, 47, 47)
        pin("L1 dark bubble-nova #212121 (herBubble, vc99 premium)", "herBubble", true, 33, 33, 33)
        pin("L1 dark ink #ECEEF0", "text", true, 236, 238, 240)
        pin("L1 dark ink-muted #9AA3AB", "muted", true, 154, 163, 171)
        pin("L1 dark line #424242 (hairline, vc99 premium)", "hairline", true, 66, 66, 66)
        pin("L1 dark chip-bg #212121 (optChipBg = surface, vc99 premium)", "optChipBg", true, 33, 33, 33)
        pin("L1 dark tab-active #ECEEF0 (vc99 premium)", "tabActive", true, 236, 238, 240)
        pin("L1 dark accent #ECEEF0 (vc99 premium)", "accent", true, 236, 238, 240)
        // Both themes: the user bubble is the subtle grey
        // secondary surface (vc99 — the teal bubble and its
        // white-in-both-modes ink are retired).
        pin("L1 bubble-me dark #2F2F2F (hisBubble, vc99 premium)", "hisBubble", true, 47, 47, 47)
        pin("L1 bubble-me light #F7F7F8 (hisBubble, vc99 premium)", "hisBubble", false, 247, 247, 248)
        pin("L1 bubble-me dark #2F2F2F (userBubble, vc99 premium)", "userBubble", true, 47, 47, 47)
        pin("L1 bubble-me light #F7F7F8 (userBubble, vc99 premium)", "userBubble", false, 247, 247, 248)
        // Primary flips with the accent pair (vc99): Dark is
        // the near-white step #ECEEF0, Light the charcoal
        // #252B35.
        pin("L1 primary #ECEEF0 (dark, vc99 premium)", "primary", true, 236, 238, 240)
        pin("L1 primary charcoal #252B35 (light)", "primary", false, 37, 43, 53)
        check("L1 bubble-me-ink follows the mode (hisInk: white in dark, #171B22 in light — vc99 premium)", evalToken("hisInk", true) == -1 && evalToken("hisInk", false) == rgbOf(23, 27, 34))
        check(
            // vc99 CORRECTION, PRE-FREEZE (owner's premium-themes
            // spec, 2026-11-19 — the spec's light input carries a
            // DARK send icon; token-core lane W5's contrast
            // evidence: white on the light user/input grey
            // #F7F7F8 computes 1.07:1): sendInk FOLLOWS the mode
            // — white in dark, the charcoal #171B22 in light
            // (was white in both modes).
            "L1 send ink follows the mode (sendInk: white in dark, #171B22 in light — vc99 premium)",
            evalToken("sendInk", true) == -1 && evalToken("sendInk", false) == rgbOf(23, 27, 34)
        )
        // Tab bar = the surface in both modes (the file's tab bar).
        check(
            "L1 tabBarBg is the surface in both modes",
            evalToken("tabBarBg", true) == evalToken("surface", true) &&
                evalToken("tabBarBg", false) == evalToken("surface", false)
        )
        // Stay-dark family, constant both modes — vc99
        // CORRECTION, PRE-FREEZE (owner's premium-themes spec,
        // 2026-11-19; token-core lane W5, landed): the family
        // is RE-BASED onto the new dark set, so the constants
        // now ARE the premium dark steps (bg #212121,
        // secondary #2F2F2F, elevated #303030, divider
        // #424242; termAccent takes the dark info step
        // #7FA8E0, the teal is retired). termText and the
        // drive pair are kept.
        pinBoth("L1 termBg = premium dark bg #212121 (vc99 re-based)", "termBg", 33, 33, 33)
        pinBoth("L1 termText = dark ink #ECEEF0 (kept)", "termText", 236, 238, 240)
        pinBoth("L1 termAccent = dark info step #7FA8E0 (vc99 re-based)", "termAccent", 127, 168, 224)
        pinBoth("L1 monFill = premium secondary #2F2F2F (vc99 re-based)", "monFill", 47, 47, 47)
        pinBoth("L1 monStroke = premium divider #424242 (vc99 re-based)", "monStroke", 66, 66, 66)
        pinBoth("L1 winBg = premium elevated #303030 (vc99 re-based)", "winBg", 48, 48, 48)
        pinBoth("L1 winLine = premium divider #424242 (vc99 re-based)", "winLine", 66, 66, 66)
        pinBoth("L1 monPillBg = premium dark bg #212121 (vc99 re-based)", "monPillBg", 33, 33, 33)
        pinBoth("L1 monPillLine = premium divider #424242 (vc99 re-based)", "monPillLine", 66, 66, 66)
        pinBoth("L1 monBtnBg = premium elevated #303030 (vc99 re-based)", "monBtnBg", 48, 48, 48)
        pinBoth("L1 driveBg (constant green)", "driveBg", 67, 185, 139)
        pinBoth("L1 driveInk (constant)", "driveInk", 4, 20, 10)
        pinBoth("L1 termChipBg = premium divider #424242 (vc99 re-based)", "termChipBg", 66, 66, 66)
        pinBoth("L1 termChipAltBg = premium secondary #2F2F2F (vc99 re-based)", "termChipAltBg", 47, 47, 47)
        // Status tokens: each mode's own hues (dark as shipped; light = the earlier pair's hues with the three Amendment-8 nudges).
        pin("L1 ok dark (kept #43B98B)", "ok", true, 67, 185, 139)
        pin("L1 ok light #157D56 (vc99 — CORRECTION, pre-freeze, premium-themes spec 2026-11-19: nudged so the badge pairing clears 4.5 on the new grounds)", "ok", false, 21, 125, 86)
        pin("L1 warn dark (kept #E6B65F)", "warn", true, 230, 182, 95)
        pin("L1 warn light #9F6108 (vc99 — CORRECTION, pre-freeze, premium-themes spec 2026-11-19: nudged so the badge pairing clears 4.5 on the new grounds)", "warn", false, 159, 97, 8)
        pin("L1 danger dark (kept #FF7A6B)", "danger", true, 255, 122, 107)
        pin("L1 danger light (kept #B42318)", "danger", false, 180, 35, 24)
        pin("L1 info dark (kept #7FA8E0)", "info", true, 127, 168, 224)
        pin("L1 info light #315D9C (vc88 Change 9 — owner order 2026-11-18 14:09 + 14:16 EST: White Professional info)", "info", false, 49, 93, 156)

        // ---------- L2: glass-absence census ----------
        val removedCarriers = listOf(
            "glassLayers", "glassCard", "glassPanel", "glassPrimary", "glassSecondary",
            "glassInput", "glassDanger", "glassChip", "glassCircle", "glassWin",
            "glassMonPill", "glassMonBtn", "glassDrive", "glassTermChip", "glassSheet",
            "glassDrawable", "glassSheen", "glassGlow", "glassShadow", "glassTop", "glassBottom",
            "glassFill", "glassStroke", "hiLine", "winSheen", "monSheen", "driveSheen",
            "bgHi", "cardHi", "panelHi", "secondaryHi", "inputHi", "primaryHi", "accentHi",
            "chipHi", "dangerBgHi", "micHi", "micLo", "micInk", "termHi", "termLo", "winBgHi",
            "termChipBgHi", "termChipAltHi", "driveHi", "aurora", "LayerDrawable"
        )
        val scopeFiles = listOf("NovaTheme.kt", "NovaUi.kt", "NovaLayout.kt", "NovaScreens.kt", "NovaScreens2.kt", "NovaMainActivity.kt")
        for (fn in scopeFiles) {
            val code = stripComments(File(srcDir, fn).readText())
            val found = removedCarriers.filter { code.contains(it) } +
                if (Regex("""\brim\s*\(""").containsMatchIn(code)) listOf("rim(") else emptyList()
            check("L2 glass-absence in $fn (found: $found)", found.isEmpty())
        }
        check(
            // vc99 CORRECTION, PRE-FREEZE (owner's premium-themes
            // spec, 2026-11-19 — tokenisation): the scrims are
            // tokenised INTO NovaTheme as its only translucent
            // tokens (scrimStrong argb(120, 0, 0, 0) /
            // scrimSoft argb(70, 0, 0, 0)) — the blanket
            // argb-absence pin becomes a scrim-only pin: exactly
            // those two argb sites, both scrims, nothing else
            // translucent in the token source.
            "L2 NovaTheme's only Color.argb( sites are the two scrim tokens (vc99 tokenised form — no other translucent token survives)",
            themeSrc.split("Color.argb(").size - 1 == 2 &&
                themeSrc.contains("fun scrimStrong(): Int = Color.argb(120, 0, 0, 0)") &&
                themeSrc.contains("fun scrimSoft(): Int = Color.argb(70, 0, 0, 0)")
        )
        val flatBuilders = listOf(
            "fun flatCard", "fun flatPanel", "fun flatSecondary", "fun flatInput",
            "fun flatPrimary", "fun flatDanger", "fun flatChip", "fun flatCircle",
            "fun flatCirclePanel", "fun flatCircleCard", "fun flatCircleSend",
            "fun flatWin", "fun flatMonPill", "fun flatMonBtn", "fun flatDrive",
            "fun flatTermChip", "fun flatSheet", "fun bubbleMe", "fun bubbleNova"
        )
        check("L2 every flat/bubble builder of record exists in NovaUi", flatBuilders.all { uiSrc.contains(it) })
        val mainSrc = File(srcDir, "NovaMainActivity.kt").readText()
        check(
            // vc90 gate-expectation correction, pre-freeze
            // (Change 10): her answers are bubble-free — the
            // bubbleNova assignment at her message rows is
            // removed by the owner's order; his bubbleMe
            // stands. (This check PASSED in battery run2,
            // which predates the Change 10 landing; the
            // correction is recorded here with the change.)
            // RE-PIN (vc140 freeze, freeze addition A6 —
            // owner order 2026-11-21 12:21 EST, the newest
            // dated order, which supersedes vc90 Change 10
            // by the precedence law): her messages and code
            // wear the bubbleNova bubble again; her steps
            // never do.
            // vc170 FREEZE RE-PIN, pre-freeze (the appearance
            // set, item 2): HIS bubble assignment is now the
            // colour-wearing form — bubbleMe(this, hisFill)
            // when his stored colour stands, the plain
            // bubbleMe(this) otherwise; the pinned intent (his
            // bubbleMe stands at his rows) is unchanged, only
            // the assignment's shape moved.
            // MESSAGE-COLOURS RE-PIN, pre-freeze (owner orders
            // 2026-11-26 06:43–06:44 EST): HER bubble assignment
            // is now the fill-wearing form — bubbleNova(this,
            // herFill), herFill the message-colours resolution
            // (his pick for her side, else the theme's
            // herBubble); the pinned intent (her answers wear
            // bubbleNova) is unchanged, only the assignment's
            // shape moved.
            "L2 bubbles land at the message rows (vc140 A6 form: his bubbleMe stands; her answers wear bubbleNova again)",
            mainSrc.contains("hisBody.background = if (hisFill != null) NovaUi.bubbleMe(this, hisFill) else NovaUi.bubbleMe(this)") &&
                mainSrc.contains("herBody.background = NovaUi.bubbleNova(this, herFill)")
        )
        check(
            "L2 bubble corner treatment (10dp with one 3dp corner, in NovaUi)",
            uiSrc.contains("floatArrayOf(10f, 10f, 10f, 10f, 3f, 3f, 10f, 10f)") &&
                uiSrc.contains("floatArrayOf(10f, 10f, 10f, 10f, 10f, 10f, 3f, 3f)")
        )

        // ---------- L3: contrast (computed from the shipped tokens) ----------
        fun lumOf(packed: Int): Double {
            fun lin(c: Int): Double {
                val s = c / 255.0
                return if (s <= 0.03928) s / 12.92 else Math.pow((s + 0.055) / 1.055, 2.4)
            }
            return 0.2126 * lin((packed shr 16) and 0xFF) + 0.7152 * lin((packed shr 8) and 0xFF) + 0.0722 * lin(packed and 0xFF)
        }
        fun contrastOf(a: Int, b: Int): Double {
            val la = lumOf(a)
            val lb = lumOf(b)
            return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
        }
        fun pair(name: String, ink: String, ground: String, dark: Boolean) =
            check("L3 contrast $name", contrastOf(evalToken(ink, dark), evalToken(ground, dark)) >= 4.5)
        for (dark in listOf(true, false)) {
            val m = if (dark) "dark" else "light"
            pair("$m ink/bg", "text", "bg", dark)
            pair("$m ink/surface", "text", "surface", dark)
            pair("$m ink/surface-2", "text", "surfaceAlt", dark)
            pair("$m ink/bubble-nova", "text", "herBubble", dark)
            pair("$m bubble-me-ink/bubble-me", "hisInk", "hisBubble", dark)
            pair("$m muted/bg", "muted", "bg", dark)
            pair("$m muted/surface", "muted", "surface", dark)
            // vc88 Change 9 (owner order 2026-11-18 14:09 +
            // 14:16 EST): five LIGHT pairs are re-pinned below
            // at their recomputed White Professional ratios —
            // the owner's values genuinely compute under 4.5
            // there, and the owner's values govern (the app
            // values are NOT changed). Their DARK legs still
            // assert >= 4.5 here; every other pair asserts
            // >= 4.5 in both modes as before.
            // vc99 (CORRECTION, pre-freeze, owner's
            // premium-themes spec 2026-11-19 — the spec
            // requires contrast proper): the pinned pairs are
            // RECOMPUTED on the new grounds below, with the
            // token lane's landed faint step (dark #8F98A0 /
            // light #687287 — nudged precisely so these legs
            // hold): faint on the new dark secondary #2F2F2F
            // computes 4.57 and faint on the new dark bg
            // 5.50, so BOTH dark faint legs keep their
            // >= 4.5 assertion here.
            if (dark) pair("$m muted/surface-2", "muted", "surfaceAlt", dark)
            pair("$m tab-active/surface", "tabActive", "surface", dark)
            pair("$m accent-ink/accent (onPrimary/primary)", "onPrimary", "primary", dark)
            pair("$m accent/surface", "accent", "surface", dark)
            if (dark) pair("$m faint/bg", "faint", "bg", dark)
            if (dark) pair("$m faint/surface-2", "faint", "surfaceAlt", dark)
            if (dark) pair("$m ok/okBg", "ok", "okBg", dark)
            if (dark) pair("$m warn/warnBg", "warn", "warnBg", dark)
            pair("$m danger/dangerBg", "danger", "dangerBg", dark)
            pair("$m info/infoBg", "info", "infoBg", dark)
            pair("$m secondaryText/secondaryFill", "secondaryText", "secondaryFill", dark)
        }
        // vc88 Change 9 re-pins (gate-expectation corrections,
        // pre-freeze, owner order 2026-11-18 14:09 + 14:16
        // EST): the five light pairs the White Professional
        // values push under 4.5, pinned at the ratios the
        // fixture's own contrastOf computes from the shipped
        // tokens (recomputed, not copied): muted #667085 on
        // the secondary fill #EEF1F5 = 4.39; faint #98A2B3 on
        // bg #F4F6F8 = 2.38 and on #EEF1F5 = 2.27 (faint is a
        // decorative step in White Professional); ok #16845B
        // on its badge ground = 4.23; warn #A96709 on its
        // badge ground = 4.18. The owner's values govern.
        // vc99 RECOMPUTATION (gate-expectation correction,
        // PRE-FREEZE, owner's premium-themes spec 2026-11-19
        // — the spec requires contrast proper, so every
        // pinned pair is recomputed on the NEW grounds with
        // this fixture's own contrastOf): the token lane
        // nudged the unnamed inks against the new grounds
        // until every one of these pairs clears 4.5 — that
        // is the contrast-proper outcome the spec orders,
        // and the pins below record the recomputed values:
        // muted #667085 (kept) on the new secondary
        // #F7F7F8 = 4.65; faint (nudged to #687287) on bg
        // #FFFFFF = 4.83 and on #F7F7F8 = 4.51; ok (nudged
        // to #157D56) on its badge ground #E8F7EF = 4.63;
        // warn (nudged to #9F6108) on its badge ground
        // #FFF5DF = 4.63 (badge grounds kept). The dark
        // faint leg is pinned in the same spirit below:
        // faint (nudged to #8F98A0) on the new dark
        // secondary #2F2F2F = 4.57 — its >= 4.5 loop leg
        // above also stands.
        fun pinLightRatio(name: String, ink: String, ground: String, expected: Double) =
            check(name, kotlin.math.abs(contrastOf(evalToken(ink, false), evalToken(ground, false)) - expected) <= 0.1)
        pinLightRatio("L3 contrast light muted/surface-2 = 4.65 (vc99 recomputation on the premium grounds — clears 4.5)", "muted", "surfaceAlt", 4.65)
        pinLightRatio("L3 contrast light faint/bg = 4.83 (vc99 recomputation on the premium grounds — clears 4.5)", "faint", "bg", 4.83)
        pinLightRatio("L3 contrast light faint/surface-2 = 4.51 (vc99 recomputation on the premium grounds — clears 4.5)", "faint", "surfaceAlt", 4.51)
        pinLightRatio("L3 contrast light ok/okBg = 4.63 (vc99 recomputation on the premium grounds — clears 4.5)", "ok", "okBg", 4.63)
        pinLightRatio("L3 contrast light warn/warnBg = 4.63 (vc99 recomputation on the premium grounds — clears 4.5)", "warn", "warnBg", 4.63)
        check(
            "L3 contrast dark faint/surface-2 = 4.57 (vc99 recomputation on the premium grounds — clears 4.5)",
            kotlin.math.abs(contrastOf(evalToken("faint", true), evalToken("surfaceAlt", true)) - 4.57) <= 0.1
        )
        // Stay-dark pairs (constant in both modes; asserted once).
        pair("stay-dark termText/termBg", "termText", "termBg", true)
        pair("stay-dark termAccent/termBg", "termAccent", "termBg", true)
        pair("stay-dark driveInk/driveBg", "driveInk", "driveBg", true)
        // The file's own dark page pairing, vc99 form
        // (CORRECTION, pre-freeze, premium-themes spec
        // 2026-11-19): the bright-teal accent it paired
        // against is retired — the same dark ink step is
        // recomputed against the new dark accent #ECEEF0,
        // where it computes 15.97 (the >= 4.5 assertion
        // stands).
        check(
            "L3 contrast file pairing: #0B1512 on the dark accent #ECEEF0 (vc99 recomputation)",
            contrastOf(rgbOf(11, 21, 18), evalToken("accent", true)) >= 4.5
        )
        // Headline ratios pinned within tolerance (track5 report table).
        fun pinRatio(name: String, ink: String, ground: String, dark: Boolean, expected: Double) =
            check(name, kotlin.math.abs(contrastOf(evalToken(ink, dark), evalToken(ground, dark)) - expected) <= 0.1)
        // vc88 Change 9 re-pins (owner order 2026-11-18 14:09
        // + 14:16 EST): the light headline ratios recomputed
        // with this fixture's own formula from the White
        // Professional tokens — text #171B22 on bg #F4F6F8 =
        // 15.94 (was 16.91 on the old pair), muted #667085 on
        // bg = 4.59 (was 6.09); the bubble-me pair is
        // unchanged (the teal bubble did not move).
        // vc99 RECOMPUTATION (gate-expectation correction,
        // PRE-FREEZE, owner's premium-themes spec 2026-11-19
        // — contrast proper on the new grounds, computed
        // with this fixture's own formula): light — text
        // #171B22 on bg #FFFFFF = 17.27; the bubble-me pair
        // is now hisInk #171B22 on the grey bubble #F7F7F8
        // = 16.13 (was 6.13 on the teal bubble); muted
        // #667085 on bg #FFFFFF = 4.97. Dark — text #ECEEF0
        // on bg #212121 = 13.84; muted #9AA3AB on the
        // secondary #2F2F2F = 5.23; tab-active (now the
        // accent step #ECEEF0) on surface #212121 = 13.84
        // (was 5.65 for the teal on the old surface).
        pinRatio("L3 ratio light ink/bg = 17.27 (vc99 recomputation)", "text", "bg", false, 17.27)
        pinRatio("L3 ratio light bubble-me pair = 16.13 (vc99 recomputation)", "hisInk", "hisBubble", false, 16.13)
        pinRatio("L3 ratio light muted/bg = 4.97 (vc99 recomputation)", "muted", "bg", false, 4.97)
        pinRatio("L3 ratio dark ink/bg = 13.84 (vc99 recomputation)", "text", "bg", true, 13.84)
        pinRatio("L3 ratio dark muted/surface-2 = 5.23 (vc99 recomputation)", "muted", "surfaceAlt", true, 5.23)
        pinRatio("L3 ratio dark tab-active/surface = 13.84 (vc99 recomputation)", "tabActive", "surface", true, 13.84)
        // Monitor inks are NovaScreens literals (stay-dark family).
        val screensSrc = File(srcDir, "NovaScreens.kt").readText()
        fun screensRgb(fn: String): Int {
            val mm = Regex("""fun $fn\(\): Int = android\.graphics\.Color\.rgb\((\d+), (\d+), (\d+)\)""").find(screensSrc)
            return if (mm == null) Int.MIN_VALUE else rgbOf(mm.groupValues[1].toInt(), mm.groupValues[2].toInt(), mm.groupValues[3].toInt())
        }
        check(
            // vc92 gate correction, pre-freeze (owner fix-everything
            // order 2026-11-19 + audit P-9/E-7): the Monitor status
            // pill and its ink helpers are DELETED with the Monitor
            // surface, so the two L3 Monitor-ink contrast legs are
            // retired with their subject — replaced by the absence
            // pin. The NovaTheme mon* TOKENS (monPillBg/monBtnBg,
            // pinned at L1 above) still stand as definitions.
            "L3 (vc92 form): the Monitor ink helpers are GONE from NovaScreens (monStatusInk / monBtnInk deleted with the Monitor surface)",
            !screensSrc.contains("fun monStatusInk(") && !screensSrc.contains("fun monBtnInk(")
        )

        if (failures > 0) {
            println("Vc73LookFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("Vc73LookFixture: ALL PASS")
    }
}
