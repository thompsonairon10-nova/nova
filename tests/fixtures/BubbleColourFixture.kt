package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * BubbleColourFixture — host proof for the message-colours
 * set (owner orders 2026-11-26 06:43–06:44 EST: "add to
 * appearance i can get to choose my own background color
 * for Nova and user messages" + "And color to Nova and
 * user message font").
 *
 * FOUR picks on Settings > Appearance, all stored on the
 * signed-in account's record — the same store the shipped
 * colour pick (avatarColor) rides:
 *
 *  - HIS BACKGROUND: the shipped pick itself (avatarColor,
 *    read by NovaLoginLogic.avatarColorOf) — no new field,
 *    no parallel system. Its legs ride AppearanceIconFixture;
 *    here it is driven only as the isolation control.
 *  - HER BACKGROUND (novaBubbleColor): a palette index on
 *    the record; absent = no pick, her bubble wears the
 *    theme's herBubble exactly as shipped.
 *  - HIS FONT (hisFontColor) and HER FONT (novaFontColor):
 *    a palette index; absent = no pick. A stored font pick
 *    is used EXACTLY as picked (his hand wins). With no
 *    font pick, the automatic ink serves: on his side the
 *    shipped inkOn read; on her side inkOn over a picked
 *    background, else the standing chatInk.
 *
 * Legs drive the shipped resolution seam
 * (NovaBubbleColourLogic) over real account records built
 * through NovaLoginLogic — defaults byte-identical to the
 * shipped form, side isolation, restart round-trip,
 * coercion/clear/corruption discipline — and pin the
 * render sites and the Appearance card to that seam.
 *
 * Usage: BubbleColourFixture <tempdir> [<tree-root>]
 */
object BubbleColourFixture {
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
        val sentFill = 0xFF123456.toInt() // a stand-in "theme default" fill
        val sentInk = 0xFF654321.toInt() // a stand-in "standing ink"

        // ---------- defaults: nothing picked, shipped form ----------
        val reg = NovaLoginLogic.freshRegistry()
        val acct = NovaLoginLogic.createAccount(
            reg, "Harlem Test", "harlem@example.com", "1234", 2, false, 1700000000000L, "fxbub1"
        )!!
        val acctId = acct.optString("id")
        check(
            "defaults: no pick stands on a fresh record for any of the three new fields",
            NovaBubbleColourLogic.pickOf(acct, NovaBubbleColourLogic.KEY_HER_BG) == NovaBubbleColourLogic.NO_PICK &&
                NovaBubbleColourLogic.pickOf(acct, NovaBubbleColourLogic.KEY_HIS_FONT) == NovaBubbleColourLogic.NO_PICK &&
                NovaBubbleColourLogic.pickOf(acct, NovaBubbleColourLogic.KEY_HER_FONT) == NovaBubbleColourLogic.NO_PICK &&
                NovaBubbleColourLogic.fontOf(acct, NovaBubbleColourLogic.KEY_HIS_FONT) == null &&
                NovaBubbleColourLogic.fontOf(acct, NovaBubbleColourLogic.KEY_HER_FONT) == null
        )
        check(
            "defaults: her fill resolves to the caller's shipped default, her ink to the standing ink",
            NovaBubbleColourLogic.herFill(acct, sentFill) == sentFill &&
                NovaBubbleColourLogic.herInk(acct, sentFill, sentInk) == sentInk
        )
        check(
            "defaults: his ink resolves to the caller's standing read, untouched",
            NovaBubbleColourLogic.hisInk(acct, sentInk) == sentInk
        )
        check(
            "no account: every resolution is the caller's default (the shipped no-account form)",
            NovaBubbleColourLogic.herFill(null, sentFill) == sentFill &&
                NovaBubbleColourLogic.herInk(null, sentFill, sentInk) == sentInk &&
                NovaBubbleColourLogic.hisInk(null, sentInk) == sentInk &&
                NovaBubbleColourLogic.pickOf(null, NovaBubbleColourLogic.KEY_HER_BG) == NovaBubbleColourLogic.NO_PICK
        )

        // ---------- her background pick ----------
        // His colour is first moved off its creation value, so
        // the isolation leg below can prove her write never
        // touches his field.
        NovaLoginLogic.setAvatarColor(reg, acctId, 3)
        check(
            "her background: the Appearance write lands on the record (setBubblePick)",
            NovaLoginLogic.setBubblePick(reg, acctId, NovaBubbleColourLogic.KEY_HER_BG, 2)
        )
        check(
            "her background: her fill is now the picked palette colour",
            NovaBubbleColourLogic.herFill(acct, sentFill) == colors[2]
        )
        check(
            "isolation: her background pick moves nothing of his — his fill is still his own pick (index 3), his ink still the standing read",
            NovaLoginLogic.avatarColorOf(acct) == colors[3] &&
                acct.optInt("avatarColor", -1) == 3 &&
                NovaBubbleColourLogic.hisInk(acct, sentInk) == sentInk
        )
        // Restart leg at the record layer: serialize -> reload.
        val reloaded = JSONObject(reg.toString())
        var reloadedAcct: JSONObject? = null
        val arr = NovaLoginLogic.accounts(reloaded)
        for (i in 0 until arr.length()) {
            val a = arr.optJSONObject(i)
            if (a != null && a.optString("id") == acctId) reloadedAcct = a
        }
        check(
            "restart: her background pick survives a serialize -> reload round-trip and still reads",
            reloadedAcct != null &&
                NovaBubbleColourLogic.herFill(reloadedAcct, sentFill) == colors[2]
        )

        // ---------- automatic ink over a picked background ----------
        var autoOk = true
        for (idx in colors.indices) {
            NovaLoginLogic.setBubblePick(reg, acctId, NovaBubbleColourLogic.KEY_HER_BG, idx)
            val fill = NovaBubbleColourLogic.herFill(acct, sentFill)
            val ink = NovaBubbleColourLogic.herInk(acct, fill, sentInk)
            if (ink != NovaUserIconLogic.inkOn(fill)) autoOk = false
            if (NovaUserIconLogic.contrastRatio(ink, fill) < 4.5) autoOk = false
        }
        check("automatic ink: over every picked background her ink is inkOn and reads at >= 4.5:1", autoOk)

        // ---------- font picks: exact, his hand wins ----------
        check(
            "his font: the write lands and his ink is the picked colour EXACTLY (the standing read is not consulted)",
            NovaLoginLogic.setBubblePick(reg, acctId, NovaBubbleColourLogic.KEY_HIS_FONT, 5) &&
                NovaBubbleColourLogic.hisInk(acct, sentInk) == colors[5] &&
                NovaBubbleColourLogic.hisInk(acct, 0xFF000000.toInt()) == colors[5]
        )
        check(
            "her font: the write lands and her ink is the picked colour EXACTLY, over a picked background too",
            NovaLoginLogic.setBubblePick(reg, acctId, NovaBubbleColourLogic.KEY_HER_BG, 1) &&
                NovaLoginLogic.setBubblePick(reg, acctId, NovaBubbleColourLogic.KEY_HER_FONT, 0) &&
                NovaBubbleColourLogic.herInk(acct, colors[1], sentInk) == colors[0]
        )
        check(
            "isolation: the font picks never bleed across sides (his font does not move her ink; hers does not move his)",
            NovaBubbleColourLogic.herInk(acct, colors[1], sentInk) == colors[0] &&
                NovaBubbleColourLogic.hisInk(acct, sentInk) == colors[5]
        )

        // ---------- his automatic road, untouched ----------
        var hisAutoOk = true
        for (idx in colors.indices) {
            NovaLoginLogic.setAvatarColor(reg, acctId, idx)
            val fill = NovaLoginLogic.avatarColorOf(acct)
            val standing = NovaUserIconLogic.inkOn(fill)
            // (his font pick cleared first — the automatic road is the no-font-pick road)
            NovaLoginLogic.setBubblePick(reg, acctId, NovaBubbleColourLogic.KEY_HIS_FONT, -1)
            if (NovaBubbleColourLogic.hisInk(acct, standing) != standing) hisAutoOk = false
        }
        check("his automatic ink: with no font pick, the shipped inkOn read stands for every one of his colours", hisAutoOk)

        // ---------- clear, coerce, corrupt ----------
        check(
            "clear: a negative write removes the field and the default returns",
            NovaLoginLogic.setBubblePick(reg, acctId, NovaBubbleColourLogic.KEY_HER_BG, -1) &&
                !acct.has(NovaBubbleColourLogic.KEY_HER_BG) &&
                NovaBubbleColourLogic.herFill(acct, sentFill) == sentFill
        )
        check(
            "coerce: an out-of-range write is coerced into the palette, as the shipped colour write is",
            NovaLoginLogic.setBubblePick(reg, acctId, NovaBubbleColourLogic.KEY_HER_FONT, 99) &&
                NovaBubbleColourLogic.fontOf(acct, NovaBubbleColourLogic.KEY_HER_FONT) == colors[colors.size - 1]
        )
        acct.put(NovaBubbleColourLogic.KEY_HER_BG, 99)
        check(
            "corrupt: an out-of-range stored value reads as NO pick, never a crash and never a wrong colour",
            NovaBubbleColourLogic.pickOf(acct, NovaBubbleColourLogic.KEY_HER_BG) == NovaBubbleColourLogic.NO_PICK &&
                NovaBubbleColourLogic.herFill(acct, sentFill) == sentFill
        )
        acct.remove(NovaBubbleColourLogic.KEY_HER_BG)
        check(
            "unknown account: the write refuses",
            !NovaLoginLogic.setBubblePick(reg, "no-such-id", NovaBubbleColourLogic.KEY_HER_BG, 1)
        )

        // ---------- source pins ----------
        val srcDir = listOfNotNull(
            if (args.size > 1) File(args[1], "project/src") else null,
            File("project/src"),
            File("tree/project/src")
        ).firstOrNull { it.isDirectory }
        check("production source tree located for the source legs", srcDir != null)
        if (srcDir != null) {
            val mainSrc = File(srcDir, "com/nova/agent/NovaMainActivity.kt").readText()
            val uiSrc = File(srcDir, "com/nova/agent/NovaUi.kt").readText()
            val loginSrc = File(srcDir, "com/nova/agent/NovaLogin.kt").readText()
            val lookSrc = File(srcDir, "com/nova/agent/NovaSettingsLook.kt").readText()

            val mvStart = mainSrc.indexOf("private fun messageView")
            val mvEnd = mainSrc.indexOf("private fun addStampRow", mvStart)
            val mv = if (mvStart >= 0 && mvEnd > mvStart) mainSrc.substring(mvStart, mvEnd) else ""
            val userBranch = mv.substringAfter("kind == \"user\" ->").substringBefore("kind == \"note\" ->")
            check(
                "his site pin: his ink resolves through the seam over the shipped inkOn read",
                userBranch.contains("NovaBubbleColourLogic.hisInk(hisAcct,") &&
                    userBranch.contains("NovaUserIconLogic.inkOn(hisFill)") &&
                    userBranch.contains("NovaUi.bubbleMe(this, hisFill)")
            )
            val herRegion = mv.substringAfter("kind == \"note\" ->")
            check(
                "her site pin: her fill and ink resolve through the seam, off the shipped default tokens",
                herRegion.contains("NovaBubbleColourLogic.herFill(herAcct, NovaTheme.herBubble())") &&
                    herRegion.contains("NovaBubbleColourLogic.herInk(herAcct, herFill, NovaTheme.chatInk())") &&
                    herRegion.contains("herBody.background = NovaUi.bubbleNova(this, herFill)")
            )
            check(
                "negative space stands: her region never reads his colour field or his icon",
                mv.isNotEmpty() && !herRegion.contains("avatarColorOf") &&
                    !herRegion.contains("NovaUserIcon") && !herRegion.contains("hisMessageCircle")
            )
            check(
                "bubble pin: the fill overload stands beside the shipped no-arg bubble (whose token body is untouched)",
                uiSrc.contains("fun bubbleNova(ctx: Context, fill: Int)") &&
                    uiSrc.contains("d.setColor(NovaTheme.herBubble())")
            )
            check(
                "store pin: the record write and the three persisting wrappers stand",
                loginSrc.contains("fun setBubblePick(reg: JSONObject, id: String, key: String, idx: Int)") &&
                    loginSrc.contains("fun setNovaBubbleColor(id: String, idx: Int)") &&
                    loginSrc.contains("fun setHisFontColor(id: String, idx: Int)") &&
                    loginSrc.contains("fun setNovaFontColor(id: String, idx: Int)")
            )
            check(
                "page pin: the Message colours card stands on the Appearance page with all four rows",
                lookSrc.contains("messageColoursCard(act, inner, refresh)") &&
                    lookSrc.contains("\"Message colours\"") &&
                    lookSrc.contains("\"Your background\"") &&
                    lookSrc.contains("\"Your text\"") &&
                    lookSrc.contains("\"Nova's background\"") &&
                    lookSrc.contains("\"Nova's text\"") &&
                    lookSrc.contains("\"Automatic\"")
            )
            check(
                "page pin: the card writes through the account wrappers (one stored value per pick)",
                lookSrc.contains("NovaAccounts.setNovaBubbleColor(acct.optString(\"id\"), idx)") &&
                    lookSrc.contains("NovaAccounts.setHisFontColor(acct.optString(\"id\"), idx)") &&
                    lookSrc.contains("NovaAccounts.setNovaFontColor(acct.optString(\"id\"), idx)")
            )
        }

        if (failures == 0) {
            println("BUBBLE COLOUR FIXTURE: ALL PASS")
        } else {
            println("BUBBLE COLOUR FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
