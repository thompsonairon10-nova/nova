package com.nova.agent

import java.io.ByteArrayInputStream
import java.io.File
import java.util.zip.InflaterInputStream

/**
 * Vc66ThemeFixture — host proof for the vc66 THEME + LOGO track
 * (F5 theme coherence, F7 logo background off). Follows the
 * ThemeFixture pattern: token values are asserted through the
 * production NovaTheme entry points, render-site shape is read
 * from the lane source, and the logo ASSET facts are proved by
 * decoding the shipped PNGs host-side (headers + pixels — no
 * Android runtime needed).
 *
 * Pins:
 *  - F7a/F7b: the floating-N asset (nova-n-top.png) and the
 *    her-page asset (nova-logo.png) are RGBA with fully
 *    transparent corners and a large transparent fraction —
 *    the artwork needs no background and must get none.
 *  - F7c: nova-space-logo.png is ABSENT from the shipped
 *    assets — the baked-background logo (JPEG bytes under a
 *    .png name) was retired by F7 and removed by the vc66
 *    cleanup once its last consumer (the melt) was deleted.
 *  - F7d: the floating-logo builder in NovaMainActivity adds
 *    no chip view behind the N (the vc66 chip removal).
 *  - F7e: NovaUi.logoTile paints no background.
 *  - F7f: the shared transparent-artwork loader
 *    (NovaUi.logoBitmap) is the work panel's required logo
 *    source under the flat-dark ruling (the melted space
 *    logo is retired — its removal lands in the shell
 *    track's NovaWorkPanel.kt, so this fixture pins the
 *    provision on THIS track's side, not that file's shape).
 *  - F5a: the tokens FOLLOW the mode (vc80 standard-look
 *    form — gate-expectation correction, pre-freeze,
 *    sign-off = owner order 2026-11-18 08:27 EST restoring
 *    Appearance over the vc73 fixed-dark pin): chat ground
 *    is the solid mode bg in both modes; chatInk = the mode
 *    text; hisInk white on the teal bubble in both modes;
 *    panelCard = the mode card; chatStripGround = the mode
 *    ground; herSheetGround = the mode surface;
 *    herSheetMuted = the mode muted.
 *  - F5b: composerFill() is the input ground in both modes
 *    (vc99 premium values: dark #2F2F2F / light #F7F7F8 —
 *    CORRECTION, pre-freeze, owner's premium-themes spec
 *    2026-11-19 superseding the pinned palette).
 *  - F5c: the drawer paints its one-family ground across
 *    container/scroller/content and adds no elevation (the
 *    flat-face census stands), and her page paints the
 *    mode sheet ground + on-sheet inks, in NovaScreens
 *    source.
 *  - F8: the panel tab rows are full labeled rows — the row
 *    builder never hides the label, never wires the
 *    hold-to-reveal on tab rows, paints the selected pill
 *    via NovaUi.glassPanel (vc71 glass form), and the tab set is the five
 *    TAB_IDS including "feeds" (vc79) (NovaPanelLogic source).
 *
 * Usage: Vc66ThemeFixture <tempdir> <lane-root>
 */
object Vc66ThemeFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    // ---------- minimal PNG decode (8-bit, colour types 6/2) ----------

    private class Png(val w: Int, val h: Int, val colorType: Int, val px: ByteArray, val bpp: Int) {
        fun alphaAt(x: Int, y: Int): Int {
            if (colorType != 6) return 255
            return px[(y * w + x) * bpp + 3].toInt() and 0xFF
        }
    }

    private fun paeth(a: Int, b: Int, c: Int): Int {
        val p = a + b - c
        val pa = kotlin.math.abs(p - a)
        val pb = kotlin.math.abs(p - b)
        val pc = kotlin.math.abs(p - c)
        return if (pa <= pb && pa <= pc) a else if (pb <= pc) b else c
    }

    private fun decodePng(f: File): Png? {
        return try {
            val bytes = f.readBytes()
            if (bytes.size < 8) return null
            var pos = 8
            var w = 0
            var h = 0
            var colorType = -1
            var bitDepth = 0
            val idat = java.io.ByteArrayOutputStream()
            while (pos + 8 <= bytes.size) {
                val len = ((bytes[pos].toInt() and 0xFF) shl 24) or ((bytes[pos + 1].toInt() and 0xFF) shl 16) or
                    ((bytes[pos + 2].toInt() and 0xFF) shl 8) or (bytes[pos + 3].toInt() and 0xFF)
                val type = String(bytes, pos + 4, 4, Charsets.US_ASCII)
                if (type == "IHDR") {
                    w = ((bytes[pos + 8].toInt() and 0xFF) shl 24) or ((bytes[pos + 9].toInt() and 0xFF) shl 16) or
                        ((bytes[pos + 10].toInt() and 0xFF) shl 8) or (bytes[pos + 11].toInt() and 0xFF)
                    h = ((bytes[pos + 12].toInt() and 0xFF) shl 24) or ((bytes[pos + 13].toInt() and 0xFF) shl 16) or
                        ((bytes[pos + 14].toInt() and 0xFF) shl 8) or (bytes[pos + 15].toInt() and 0xFF)
                    bitDepth = bytes[pos + 16].toInt() and 0xFF
                    colorType = bytes[pos + 17].toInt() and 0xFF
                } else if (type == "IDAT") {
                    idat.write(bytes, pos + 8, len)
                } else if (type == "IEND") {
                    break
                }
                pos += 12 + len
            }
            if (bitDepth != 8 || (colorType != 6 && colorType != 2)) return null
            val bpp = if (colorType == 6) 4 else 3
            val raw = InflaterInputStream(ByteArrayInputStream(idat.toByteArray())).readBytes()
            val stride = w * bpp
            if (raw.size < h * (stride + 1)) return null
            val out = ByteArray(w * h * bpp)
            var src = 0
            for (y in 0 until h) {
                val filter = raw[src].toInt() and 0xFF
                src++
                for (x in 0 until stride) {
                    val cur = raw[src].toInt() and 0xFF
                    src++
                    val left = if (x >= bpp) out[y * stride + x - bpp].toInt() and 0xFF else 0
                    val up = if (y > 0) out[(y - 1) * stride + x].toInt() and 0xFF else 0
                    val upLeft = if (x >= bpp && y > 0) out[(y - 1) * stride + x - bpp].toInt() and 0xFF else 0
                    val v = when (filter) {
                        0 -> cur
                        1 -> (cur + left) and 0xFF
                        2 -> (cur + up) and 0xFF
                        3 -> (cur + (left + up) / 2) and 0xFF
                        4 -> (cur + paeth(left, up, upLeft)) and 0xFF
                        else -> return null
                    }
                    out[y * stride + x] = v.toByte()
                }
            }
            Png(w, h, colorType, out, bpp)
        } catch (e: Exception) {
            null
        }
    }

    private fun transparentFraction(p: Png): Double {
        if (p.colorType != 6) return 0.0
        var n = 0L
        var t = 0L
        var i = 3
        while (i < p.px.size) {
            n++
            if ((p.px[i].toInt() and 0xFF) == 0) t++
            i += p.bpp
        }
        return if (n == 0L) 0.0 else t.toDouble() / n.toDouble()
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val assets = File(root, "project/assets")
        val srcDir = File(root, "project/src/com/nova/agent")

        // ---------- F7 asset facts ----------
        // BUILD 65 RE-PIN (2026-11-23, pre-freeze; parent sign-off —
        // vc131's stale pins): vc131 DELETES assets/nova-n-top.png
        // entire with the floating mark; her mark's asset of record
        // is nova-header-mark.png. F7a takes the F7c removal form:
        // the retired asset is absent, and the header-mark asset
        // stands and decodes as RGBA.
        check(
            "F7a (build-65 form): nova-n-top.png is REMOVED from the shipped assets (vc131 — the floating mark retired entire)",
            !File(assets, "nova-n-top.png").exists()
        )
        val nTop = decodePng(File(assets, "nova-header-mark.png"))
        check("F7a (build-65 form): nova-header-mark.png (her mark's asset of record, vc131) decodes as RGBA", nTop != null && nTop.colorType == 6)
        val logo = decodePng(File(assets, "nova-logo.png"))
        check("F7b: nova-logo.png decodes as RGBA", logo != null && logo.colorType == 6)
        if (logo != null) {
            check(
                "F7b: nova-logo.png corners are fully transparent (alpha 0)",
                logo.alphaAt(0, 0) == 0 && logo.alphaAt(logo.w - 1, 0) == 0 &&
                    logo.alphaAt(0, logo.h - 1) == 0 && logo.alphaAt(logo.w - 1, logo.h - 1) == 0
            )
            check("F7b: nova-logo.png is majority-background-free (>=40% fully transparent)", transparentFraction(logo) >= 0.40)
        }
        // F7c (vc66 cleanup form): the baked-background space
        // logo is GONE. Its last consumer — the work panel's
        // melted-edge render — was replaced by the transparent
        // artwork under F7, and the cleanup (AUDIT-B B-02)
        // removed the asset itself. Pin: the file is absent
        // from the shipped assets.
        check(
            "F7c: nova-space-logo.png is REMOVED from the shipped assets (baked-background logo retired by F7 + the vc66 cleanup)",
            !File(assets, "nova-space-logo.png").exists()
        )

        // ---------- F7 render-site shape ----------
        val act = File(srcDir, "NovaMainActivity.kt").readText()
        val iLogo = act.indexOf("val logoBox = FrameLayout(this)")
        val iLogoEnd = if (iLogo >= 0) act.indexOf("root.addView(logoBox", iLogo) else -1
        val logoRegion = if (iLogo >= 0 && iLogoEnd > iLogo) act.substring(iLogo, iLogoEnd) else ""
        check(
            // BUILD 65 RE-PIN (as at F7a above): the floating-logo
            // builder is deleted entire; there is no logoBox
            // composition site for a chip to hide behind. The
            // mark's builder is the in-bar headerMark ImageView.
            "F7d (build-65 form): no floating-logo builder survives — no logoBox composition site in the activity (vc131); the mark is built in the bar",
            iLogo < 0 && act.contains("val headerMark = android.widget.ImageView(this)")
        )
        check(
            "F7d: DP-18's light-mode black-chip claim is struck from the composition comment",
            !act.contains("mode: the N sits on a black rounded chip")
        )
        val ui = File(srcDir, "NovaUi.kt").readText()
        val iTile = ui.indexOf("fun logoTile")
        // vc90 gate-expectation correction, pre-freeze
        // (Change 2): the region's end anchor was
        // hueCycleFilter — deleted with the logo's working
        // colour cycle. The anchor moves to the next
        // function after logoTile (NovaUi.text); the pinned
        // claim (logoTile paints no background) is unchanged
        // and the production body is clean.
        val iTileEnd = if (iTile >= 0) ui.indexOf("fun text(", iTile) else -1
        val tileRegion = if (iTile >= 0 && iTileEnd > iTile) ui.substring(iTile, iTileEnd) else ""
        check(
            "F7e: NovaUi.logoTile paints no background behind the artwork",
            tileRegion.isNotEmpty() && !tileRegion.contains("background =") && !tileRegion.contains("setBackgroundColor")
        )
        check(
            "F7f: NovaUi.logoBitmap (the transparent artwork loader) is the provisioned logo source for every surface incl. the work panel",
            ui.contains("fun logoBitmap")
        )

        // ---------- F5 final-law tokens (source-resolved values) ----------
        // Token values are resolved from the NovaTheme SOURCE:
        // the host android.jar's Color is a stub that throws, so
        // the production functions cannot be called here. The
        // resolver follows the file's one-line forms:
        // if (dark) A else B, a plain constant, or a delegation.
        val themeSrc = File(srcDir, "NovaTheme.kt").readText()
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
        // CORRECTION, PRE-FREEZE (vc99, owner's premium-themes
        // spec, 2026-11-19, supersedes the pinned palette):
        // the F5 grounds/inputs/bubble-ink pins below are
        // re-valued to the spec in BOTH modes — dark bg
        // #212121 (was #121417), dark surface #212121 (was
        // #1C1F24), the input ground the secondary surface
        // #2F2F2F / #F7F7F8 (was #23262C / #F8FAFC), light bg
        // #FFFFFF (was #F4F6F8), and hisInk in LIGHT is now
        // the charcoal ink #171B22 on the subtle grey bubble
        // (was white on the teal bubble; dark hisInk stays
        // white). chatInk and the muted steps are KEPT.
        check(
            "F5a (dark): chat ground is the SOLID premium bg — spaceTop/spaceMid/spaceBottom all delegate to bg() #212121; the glass gradient (bgHi) is REMOVED (vc73 flat form; vc99 value — CORRECTION, pre-freeze, owner's premium-themes spec 2026-11-19)",
            evalToken("spaceTop", true) == rgbOf(33, 33, 33) &&
                evalToken("spaceMid", true) == rgbOf(33, 33, 33) &&
                evalToken("spaceBottom", true) == rgbOf(33, 33, 33) &&
                evalToken("bg", true) == rgbOf(33, 33, 33) &&
                themeSrc.contains("fun spaceTop(): Int = bg()") &&
                !themeSrc.contains("bgHi")
        )
        check(
            "F5a (dark): chatInk is the page ink #ECEEF0 and hisInk is white (on the subtle grey bubble — vc99 form)",
            evalToken("chatInk", true) == rgbOf(236, 238, 240) &&
                evalToken("hisInk", true) == -1
        )
        check(
            "F5a (dark): panelCard is the surface #212121; strip ground is the page bg (vc99 values — CORRECTION, pre-freeze, premium-themes spec 2026-11-19)",
            evalToken("panelCard", true) == rgbOf(33, 33, 33) &&
                evalToken("chatStripGround", true) == rgbOf(33, 33, 33)
        )
        check(
            "F5a (dark): herSheetGround is the surface #212121 and herSheetMuted the muted #9AA3AB (muted kept; vc99 ground — CORRECTION, pre-freeze, premium-themes spec 2026-11-19)",
            evalToken("herSheetGround", true) == rgbOf(33, 33, 33) &&
                evalToken("herSheetMuted", true) == rgbOf(154, 163, 171)
        )
        check(
            "F5b (dark): composerFill is the secondary-surface input #2F2F2F (vc99 value — CORRECTION, pre-freeze, premium-themes spec 2026-11-19)",
            evalToken("composerFill", true) == rgbOf(47, 47, 47)
        )
        check(
            "F5a (light): the light evaluation returns the solid premium bg #FFFFFF at every stop (vc99 value — CORRECTION, pre-freeze, owner's premium-themes spec 2026-11-19 superseding the White Professional #F4F6F8)",
            evalToken("spaceTop", false) == rgbOf(255, 255, 255) &&
                evalToken("spaceMid", false) == rgbOf(255, 255, 255) &&
                evalToken("spaceBottom", false) == rgbOf(255, 255, 255) &&
                evalToken("bg", false) == rgbOf(255, 255, 255)
        )
        check(
            "F5a (light): chatInk is the page ink #171B22 and hisInk is the charcoal #171B22 in the light evaluation (vc99 — CORRECTION, pre-freeze, premium-themes spec 2026-11-19: his ink follows the mode on the subtle grey bubble; it is no longer white in both modes)",
            evalToken("chatInk", false) == rgbOf(23, 27, 34) &&
                evalToken("hisInk", false) == rgbOf(23, 27, 34)
        )
        check(
            "F5a (light): panelCard stays the light surface #FFFFFF; strip ground is the premium page bg #FFFFFF (vc99 value — CORRECTION, pre-freeze, premium-themes spec 2026-11-19)",
            evalToken("panelCard", false) == rgbOf(255, 255, 255) &&
                evalToken("chatStripGround", false) == rgbOf(255, 255, 255)
        )
        check(
            "F5a (light): herSheetGround is the light surface #FFFFFF and herSheetMuted the muted #667085 (kept; vc99 ground — CORRECTION, pre-freeze, premium-themes spec 2026-11-19)",
            evalToken("herSheetGround", false) == rgbOf(255, 255, 255) &&
                evalToken("herSheetMuted", false) == rgbOf(102, 112, 133)
        )
        check(
            "F5b (light): composerFill is the premium input #F7F7F8 (vc99 value — CORRECTION, pre-freeze, owner's premium-themes spec 2026-11-19: the input ground is the secondary surface)",
            evalToken("composerFill", false) == rgbOf(247, 247, 248)
        )
        check(
            // CORRECTION, PRE-FREEZE (vc99, owner's premium-themes
            // spec, 2026-11-19; token-core lane W5, landed): the
            // stay-dark terminal set is RE-BASED onto the new
            // dark tokens — termBg is now the premium dark bg
            // #212121 in both evaluations (termText kept).
            "F5a: the terminal set is constant in BOTH evaluations (vc99 re-based values: termBg #212121, termText #ECEEF0)",
            evalToken("termBg", true) == rgbOf(33, 33, 33) &&
                evalToken("termBg", false) == rgbOf(33, 33, 33) &&
                evalToken("termText", true) == rgbOf(236, 238, 240) &&
                evalToken("termText", false) == rgbOf(236, 238, 240)
        )

        // ---------- F5 render-site shape ----------
        val screens = File(srcDir, "NovaScreens.kt").readText()
        check(
            "F5c: the drawer paints its flat panel ground on container, scroller, content and host (NovaUi.panelGround — vc73 flat form) (DP-15)",
            screens.contains("box.background = NovaUi.panelGround(act)") &&
                screens.contains("(inner.parent as? View)?.background = NovaUi.panelGround(act)") &&
                screens.contains("inner.background = NovaUi.panelGround(act)") &&
                act.contains("drawer.background = NovaUi.panelGround(this)") &&
                !screens.contains("setBackgroundColor(drawerGround(act))")
        )
        check(
            "F5c: the drawer adds NO elevation (flat-face census §9.1 stands — v14's box-shadow stays un-revived)",
            !screens.contains("box.elevation = NovaUi.dp(act, 16)")
        )
        check(
            // RE-PIN (owner rider 1, 2026-11-21 17:27 EST,
            // unified-loop build): her page is REMOVED
            // entire — nothing paints herGround for it, in
            // the screens or the activity; the pins invert
            // to the paintings' absence.
            "F5c (rider-1 removal form): no her-page ground is painted — no herGround painting for her page in NovaScreens or the activity",
            !screens.contains("box.background = NovaUi.herGround(act)") &&
                !screens.contains("inner.background = NovaUi.herGround(act)") &&
                !act.contains("box.background = NovaUi.herGround(this)") &&
                !screens.contains("box.setBackgroundColor(NovaTheme.herSheetGround())")
        )
        check(
            "F5c (rider-1 removal form): her page head name is GONE — no herName head is drawn",
            !screens.contains("herName(), 19f, NovaTheme.chatInk()") &&
                !screens.contains("fun herName(")
        )

        // ---------- F8 panel tab rows (source shape) ----------
        val iRow = screens.indexOf("private fun panelTabRow")
        // vc74 (R-5 companion re-pin): the region's old end bound,
        // panelSpaceRow, is deleted with Spaces — the next sibling
        // after panelTabRow is panelActionRow.
        // vc94 gate-expectation correction, pre-freeze
        // (2026-11-19, Order 8): the slice's end marker was
        // panelActionRow — the function Order 8 deleted
        // root-and-branch with the panel Share row. The
        // slice now ends at the next surviving function,
        // panelSideChatRow; every F8 assertion below stands
        // verbatim against the same builder.
        // vc205 (RP-113-9 pre-freeze re-pin, 2026-11-30): the
        // builder itself is now DELETED — panelTabRow is removed
        // with the panel's TABS section (owner's direct order).
        // The six row-shape legs below re-pin to the absence
        // truth: no tab row stands to hide a name, wire a reveal,
        // wear a halo or carry a second ink. The TAB_IDS leg at
        // the section's foot STANDS verbatim — the id set is
        // kept (it is the membership set under currentTab /
        // selectedTab, which serve the dock).
        val iRowEnd = if (iRow >= 0) screens.indexOf("private fun panelSideChatRow", iRow) else -1
        val rowRegion = if (iRow >= 0 && iRowEnd > iRow) screens.substring(iRow, iRowEnd) else ""
        check(
            "F8 (vc205 form): the tab-row builder is DELETED with the TABS section — no panelTabRow stands in NovaScreens",
            iRow < 0 && rowRegion.isEmpty() && !screens.contains("fun panelTabRow")
        )
        check(
            "F8 (vc205 form): no tab-row label stands to be hidden — the builder that carried the label is gone",
            rowRegion.isEmpty() && !screens.contains("fun panelTabRow")
        )
        check(
            "F8 (vc205 form): no tab row stands to wire the hold-to-reveal — the builder is gone",
            rowRegion.isEmpty() && !screens.contains("fun panelTabRow")
        )
        check(
            "F8 (vc205 form): no tabGlowHalo call site stands in NovaScreens — the halo's last surface is deleted with the rows (token + primitive defined, uncalled)",
            !screens.contains("NovaUi.tabGlowHalo(")
        )
        check(
            "F8 (vc205 form): no tab row stands to take any ink — neither the one full ink nor a muted branch survives in a panel row",
            rowRegion.isEmpty() && !screens.contains("fun panelTabRow")
        )
        check(
            "F8 (vc205 form): NovaPanelLogic.tabLabel stands (her self-drive taps tabs by label) — its panel-row call site is gone with the rows",
            screens.contains("fun tabLabel(id: String): String") && !screens.contains("fun panelTabRow")
        )
        // vc129: re-pinned to the five-tab set — the Book joins TAB_IDS after feeds (design §12); the behaviour asserted is unchanged.
        check(
            // BUILD 65 RE-PIN (2026-11-23, pre-freeze): the
            // self-drive + voice build adds the Video tab LAST
            // (its own registration) — the set is six TAB_IDS.
            "F8: the tab set is exactly the six TAB_IDS (build-65 re-pin: Video in, last — the self-drive + voice build; Library struck vc78, Feeds in vc79, no Her row)",
            screens.contains("val TAB_IDS = listOf(\"chat\", \"ideas\", \"goals\", \"feeds\", \"book\", \"video\")")
        )
        check(
            "F8: the bottom row's Search pill rides flatPanel (radius 999), its circles ride flatCirclePanel and the row ground is panelGround (vc73 flat form)",
            screens.contains("pill.background = NovaUi.flatPanel(act, 999)") &&
                screens.contains("b.background = NovaUi.flatCirclePanel(act)") &&
                screens.contains("r.background = NovaUi.panelGround(act)")
        )

        if (failures > 0) {
            println("Vc66ThemeFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("Vc66ThemeFixture: ALL PASS")
    }
}
