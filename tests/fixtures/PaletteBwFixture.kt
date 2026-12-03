package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * PaletteBwFixture — host proof for the black + white
 * palette append (owner order 2026-11-26 18:04 EST:
 * "It's working but I still want black and white added
 * to the rest of the colors I have").
 *
 * THE APPEND: NovaLoginLogic.AVATAR_COLORS gains TWO
 * entries AT THE END — index 8 black (0xFF000000), index
 * 9 white (0xFFFFFFFF). Nothing is inserted or reordered:
 * picks are stored on account records as palette indexes
 * (avatarColor / hisFontColor / novaBubbleColor /
 * novaFontColor), so every pick saved before this build
 * must keep naming the same colour after it.
 *
 * Legs prove: the palette is ten; the eight shipped
 * entries stand byte-identical in their shipped order;
 * the two appended entries are black and white; a saved
 * pick at EVERY old index renders the same colour it
 * rendered on vc171; picks at 8 and 9 save, persist
 * across a serialize -> reload round-trip, and resolve
 * exactly; the readable-ink road serves black and white
 * fills; the swatch-edge seam keeps the shipped dots'
 * form and gives the two neutrals an always-on
 * opposite-ink edge (and a visible ring on white); the
 * holder seam steps down so ten dots fit.
 *
 * Usage: PaletteBwFixture <tempdir> [<tree-root>]
 */
object PaletteBwFixture {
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
        val dir = File(args[0])
        dir.mkdirs()

        val colors = NovaLoginLogic.AVATAR_COLORS
        // The vc171 palette, of record — the eight shipped
        // identity colours in their shipped order.
        val shipped = listOf(
            0xFF426FD1.toInt(), 0xFF0A1B3D.toInt(), 0xFF2F7D4F.toInt(), 0xFF5E7A7C.toInt(),
            0xFF7A4E8C.toInt(), 0xFFA97114.toInt(), 0xFF4A5568.toInt(), 0xFFB03A5B.toInt()
        )
        val black = 0xFF000000.toInt()
        val white = 0xFFFFFFFF.toInt()

        // ---------- the palette itself ----------
        check("palette: ten entries stand", colors.size == 10)
        check(
            "palette: the eight shipped entries are byte-identical, in their shipped order",
            colors.subList(0, 8) == shipped
        )
        check(
            "palette: index 8 is black and index 9 is white, appended at the end",
            colors.size == 10 && colors[8] == black && colors[9] == white
        )

        // ---------- a record to drive ----------
        val reg = NovaLoginLogic.freshRegistry()
        val acct = NovaLoginLogic.createAccount(
            reg, "Harlem Test", "harlem@example.com", "1234", 2, false, 1700000000000L, "fxpal1"
        )!!
        val acctId = acct.optString("id")
        val keys = listOf(
            NovaBubbleColourLogic.KEY_HER_BG,
            NovaBubbleColourLogic.KEY_HIS_FONT,
            NovaBubbleColourLogic.KEY_HER_FONT
        )

        // ---------- every old pick renders the same colour ----------
        var oldOk = true
        for (i in shipped.indices) {
            NovaLoginLogic.setAvatarColor(reg, acctId, i)
            if (NovaLoginLogic.avatarColorOf(acct) != shipped[i]) oldOk = false
            if (acct.optInt("avatarColor", -1) != i) oldOk = false
            for (k in keys) {
                NovaLoginLogic.setBubblePick(reg, acctId, k, i)
                if (NovaBubbleColourLogic.pickOf(acct, k) != i) oldOk = false
                if (NovaBubbleColourLogic.colourOf(i) != shipped[i]) oldOk = false
            }
        }
        check("old picks: a saved pick at every shipped index still names its vc171 colour, on all four fields", oldOk)

        // ---------- the new picks: save, persist, resolve ----------
        var newOk = true
        for (idx in listOf(8, 9)) {
            val want = colors[idx]
            NovaLoginLogic.setAvatarColor(reg, acctId, idx)
            if (NovaLoginLogic.avatarColorOf(acct) != want) newOk = false
            for (k in keys) NovaLoginLogic.setBubblePick(reg, acctId, k, idx)
            // Restart leg at the record layer: serialize -> reload.
            val reloaded = JSONObject(reg.toString())
            var ra: JSONObject? = null
            val arr = NovaLoginLogic.accounts(reloaded)
            for (j in 0 until arr.length()) {
                val a = arr.optJSONObject(j)
                if (a != null && a.optString("id") == acctId) ra = a
            }
            if (ra == null) { newOk = false; continue }
            if (NovaLoginLogic.avatarColorOf(ra) != want) newOk = false
            for (k in keys) {
                if (NovaBubbleColourLogic.pickOf(ra, k) != idx) newOk = false
            }
            if (NovaBubbleColourLogic.herFill(ra, 0xFF123456.toInt()) != want) newOk = false
            if (NovaBubbleColourLogic.fontOf(ra, NovaBubbleColourLogic.KEY_HIS_FONT) != want) newOk = false
            if (NovaBubbleColourLogic.fontOf(ra, NovaBubbleColourLogic.KEY_HER_FONT) != want) newOk = false
        }
        check("new picks: black and white save on all four fields, survive a restart round-trip, and resolve exactly", newOk)

        // ---------- readable ink over black and white fills ----------
        check(
            "ink: a black fill takes the light ink, a white fill takes the dark ink, both at full contrast",
            NovaUserIconLogic.inkOn(black) == NovaUserIconLogic.INK_LIGHT &&
                NovaUserIconLogic.inkOn(white) == NovaUserIconLogic.INK_DARK &&
                NovaUserIconLogic.contrastRatio(NovaUserIconLogic.inkOn(black), black) >= 4.5 &&
                NovaUserIconLogic.contrastRatio(NovaUserIconLogic.inkOn(white), white) >= 4.5
        )
        // (her font pick cleared first — the automatic road
        // is the no-font-pick road; a standing font pick
        // would serve instead, by the font rule)
        NovaLoginLogic.setBubblePick(reg, acctId, NovaBubbleColourLogic.KEY_HER_FONT, NovaBubbleColourLogic.NO_PICK)
        check(
            "ink: her automatic ink over a picked black background is white; over a picked white background is black",
            NovaLoginLogic.setBubblePick(reg, acctId, NovaBubbleColourLogic.KEY_HER_BG, 8) &&
                NovaBubbleColourLogic.herInk(acct, black, 0xFF654321.toInt()) == white &&
                NovaLoginLogic.setBubblePick(reg, acctId, NovaBubbleColourLogic.KEY_HER_BG, 9) &&
                NovaBubbleColourLogic.herInk(acct, white, 0xFF654321.toInt()) == black
        )

        // ---------- the letter glyph on his tiles ----------
        val standingInk = 0xFFABCDEF.toInt()
        var glyphOk = true
        for (c in shipped) {
            if (NovaLoginLogic.glyphInk(c, standingInk) != standingInk) glyphOk = false
        }
        check("glyph: on every shipped colour the tile letter keeps the caller's standing ink, byte-identical", glyphOk)
        check(
            "glyph: on the appended neutrals the readable ink serves — dark on white, light on black",
            NovaLoginLogic.glyphInk(white, standingInk) == NovaUserIconLogic.INK_DARK &&
                NovaLoginLogic.glyphInk(black, standingInk) == NovaUserIconLogic.INK_LIGHT
        )

        // ---------- the swatch edge seam ----------
        val ring = 0xFF111111.toInt()
        check(
            "edge: a shipped colour keeps the shipped form — no edge unpicked, the caller's ring at 3.5dp picked",
            NovaLoginLogic.swatchEdge(shipped[2], false, ring) == null &&
                NovaLoginLogic.swatchEdge(shipped[2], true, ring) == (ring to 3.5f)
        )
        check(
            "edge: black always carries the light ink's edge — 1dp standing, 3.5dp picked",
            NovaLoginLogic.swatchEdge(black, false, ring) == (NovaUserIconLogic.INK_LIGHT to 1f) &&
                NovaLoginLogic.swatchEdge(black, true, ring) == (NovaUserIconLogic.INK_LIGHT to 3.5f)
        )
        check(
            "edge: white always carries the dark ink's edge — 1dp standing, the 3.5dp ring visible on white in both themes",
            NovaLoginLogic.swatchEdge(white, false, ring) == (NovaUserIconLogic.INK_DARK to 1f) &&
                NovaLoginLogic.swatchEdge(white, true, ring) == (NovaUserIconLogic.INK_DARK to 3.5f)
        )
        check(
            "holder: the row's holder steps down so ten dots fit the shipped box (34dp at ten)",
            NovaLoginLogic.swatchHolderDp() == 34
        )

        // ---------- source pins ----------
        val srcDir = listOfNotNull(
            if (args.size > 1) File(args[1], "project/src") else null,
            File("project/src"),
            File("tree/project/src")
        ).firstOrNull { it.isDirectory }
        check("production source tree located for the source legs", srcDir != null)
        if (srcDir != null) {
            val loginSrc = File(srcDir, "com/nova/agent/NovaLogin.kt").readText()
            val lookSrc = File(srcDir, "com/nova/agent/NovaSettingsLook.kt").readText()
            val roseAt = loginSrc.indexOf("0xFFB03A5B.toInt(), // rose")
            val blackAt = loginSrc.indexOf("0xFF000000.toInt(), // black — appended 2026-11-26")
            val whiteAt = loginSrc.indexOf("0xFFFFFFFF.toInt()  // white — appended 2026-11-26")
            check(
                "source pin: black and white stand appended AFTER rose in the palette, in that order",
                roseAt >= 0 && blackAt > roseAt && whiteAt > blackAt
            )
            check(
                "source pin: the create-screen dots draw through the edge + holder seams",
                loginSrc.contains("NovaLoginLogic.swatchEdge(dc, di == colorIdx, LOCK_TEXT)") &&
                    loginSrc.contains("NovaLoginLogic.swatchHolderDp()")
            )
            check(
                "source pin: both Appearance dot rows draw through the edge + holder seams",
                lookSrc.split("NovaLoginLogic.swatchEdge(color, idx == cur, act.theme.text)").size - 1 == 2 &&
                    lookSrc.split("NovaLoginLogic.swatchHolderDp()").size - 1 == 4
            )
            val iconSrc = File(srcDir, "com/nova/agent/NovaUserIcon.kt").readText()
            val screensSrc = File(srcDir, "com/nova/agent/NovaScreens.kt").readText()
            check(
                "source pin: every letter-on-his-colour site resolves through the glyph-ink seam",
                iconSrc.contains("NovaLoginLogic.glyphInk(NovaLoginLogic.avatarColorOf(acct), NovaTheme.onPrimary())") &&
                    screensSrc.contains("NovaLoginLogic.glyphInk(NovaLoginLogic.avatarColorOf(acct), NovaTheme.onPrimary())") &&
                    loginSrc.contains("NovaLoginLogic.glyphInk(NovaLoginLogic.avatarColorOf(acct), Color.WHITE)") &&
                    loginSrc.contains("preview.setTextColor(NovaLoginLogic.glyphInk(color, previewInk))")
            )
        }

        if (failures == 0) {
            println("PALETTE BW FIXTURE: ALL PASS")
        } else {
            println("PALETTE BW FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
