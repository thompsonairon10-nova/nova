package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * AppearanceIconFixture — host proof for the Appearance build
 * (owner orders 2026-11-24 13:41–13:51 EST):
 *
 *  - THE CLARIFICATION ITEM (13:46, the headline defect): his
 *    colour pick is stored once and READ by the chat face.
 *    Legs drive the shipped read sequence the message view
 *    runs (account record → NovaLoginLogic.avatarColorOf →
 *    the fill his bubble wears → NovaUserIconLogic.inkOn for
 *    the ink) for all eight picks, prove a change at the
 *    account layer (NovaLoginLogic.setAvatarColor — the
 *    Appearance card's own write) moves the read value, and
 *    pin the message view's source to that read path. A
 *    serialize → reload round-trip is the restart leg at the
 *    record layer.
 *  - THE CHARTER ITEM (13:41): his photo as his icon — the
 *    kind rule (photo stands only when the record names it
 *    AND its file stands in his account's store; a missing
 *    file falls back to the letter), the centre-crop math
 *    the stored copy is made with, and removal driven on a
 *    real temp store (file deleted, field cleared).
 *  - THE PER-MESSAGE PICTURE ITEM (13:47, placement
 *    corrected 13:49 — "it goes where the H at"): the
 *    selection the message circle reads
 *    (NovaAttach.imageRecordsOf) over single, multi and
 *    non-image attachment records, and source pins that the
 *    circle beside his message holds the message's picture
 *    (tap → enlarge) and falls back to his standing icon.
 *  - THE AMENDMENT ITEM (13:42): the Create account button's
 *    invisible label — contrast ratios COMPUTED FROM THE
 *    SHIPPED CONSTANTS (NovaTheme token bodies parsed from
 *    the shipped source, the Vc67ThemeFixture form): the
 *    primary face/ink pairing in both modes, the account
 *    screen's other control pairings (field ink on field
 *    face, alt-button ink on its face), and a source pin
 *    that the gate's primary button takes the theme's
 *    onPrimary ink and never a hardcoded white.
 *  - THE CREATION DOOR (13:51): source pins — the create
 *    screen's circle routes its tap to the photo pick, the
 *    activity's result leg hands a no-session pick to the
 *    form's pending icon, the create leg lands the pending
 *    icon on the new account, and the Appearance preview
 *    icon carries the same door. The letter default is
 *    asserted at the record layer (no photo field → LETTER).
 *  - THE FADE ITEM (owner's phone report, 2026-11-25 —
 *    monitor Episode 31; added at this lane's resume): on
 *    his white theme the top zone washed out — the step
 *    line's words and kind icon stood in the DARK face's
 *    absolute inks (#C9C9C9 at 1.55:1, #8AB6FF at 1.92:1 on
 *    the light bubble ground). Legs drive the shipped seam
 *    behaviourally: in dark, NovaUnderLogo's inks are the
 *    settled values byte-for-byte; in light, they take
 *    their light steps and stand at or above the stated
 *    floor — 4.5:1, the house text floor — on both light
 *    grounds the zone sits on (page white and the bubble's
 *    own ground). The message action-row / stamp ink
 *    (the theme's muted) is pinned to the same floor in
 *    light: it already followed the theme, and the leg
 *    proves it stands.
 *  - THE BUBBLE ITEM (owner, 2026-11-25 23:05 EST — the
 *    clearer Episode 31 capture): the pill wrapped only
 *    the word "Thinking"; the rest of the line ("— flip
 *    the theme") trailed outside the bubble, unboxed.
 *    The thinking feeder's synthetic step carried the
 *    bare phase word as its whole line, so the bubble —
 *    which wraps the zone's line — wrapped the word and
 *    nothing else. Legs (RE-PINNED at the Episode 39 fix,
 *    owner order 2026-11-26 07:17 EST — the name leg this
 *    paragraph first described is removed, because the
 *    name was his own ask standing as her headline): the
 *    composition seam (NovaUnderLogo.thinkingLineFor)
 *    returns the phase word alone and takes no name; the
 *    feeder composes through it with no text input; the
 *    tick's text swap re-lays the zone in the same step;
 *    the settled geometry (radius, padding) is pinned
 *    unchanged.
 *  - NEGATIVE SPACE: her message branch (and the note
 *    branch) of the shipped message view carry no reference
 *    to his icon or his colour — her face is untouched.
 *
 * Usage: AppearanceIconFixture <tempdir> [<tree-root>]
 */
object AppearanceIconFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    /** Resolve one NovaTheme token's ARGB from its shipped
     *  body for the requested mode: the body form is
     *  `if (dark) X else Y` where X/Y are Color.rgb(r, g, b),
     *  Color.WHITE or Color.BLACK literals. */
    private fun themeColor(src: String, fn: String, darkMode: Boolean): Int? {
        val start = src.indexOf("fun $fn()")
        if (start < 0) return null
        val body = src.substring(start, minOf(start + 220, src.length))
        // Both literal forms, in the order they are written in
        // the body (dark first, light second) — a body may mix
        // them (onPrimary is rgb in dark, Color.WHITE in light).
        val found = mutableListOf<Pair<Int, Int>>()
        Regex("""Color\.rgb\((\d+),\s*(\d+),\s*(\d+)\)""").findAll(body).forEach {
            found.add(
                it.range.first to
                    ((0xFF shl 24) or (it.groupValues[1].toInt() shl 16) or
                        (it.groupValues[2].toInt() shl 8) or it.groupValues[3].toInt())
            )
        }
        Regex("""Color\.(WHITE|BLACK)""").findAll(body).forEach {
            found.add(it.range.first to if (it.groupValues[1] == "WHITE") 0xFFFFFFFF.toInt() else 0xFF000000.toInt())
        }
        val values = found.sortedBy { it.first }.map { it.second }
        if (values.isEmpty()) return null
        return if (darkMode) values[0] else values.getOrElse(1) { values[0] }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        val filesDir = File(dir, "files")
        filesDir.mkdirs()

        // ---------- centre-crop math (the stored copy's cut) ----------
        check(
            "centreCrop: landscape 400x200 → centred 200 square at x=100",
            NovaUserIconLogic.centerCrop(400, 200).contentEquals(intArrayOf(100, 0, 200))
        )
        check(
            "centreCrop: portrait 200x400 → centred 200 square at y=100",
            NovaUserIconLogic.centerCrop(200, 400).contentEquals(intArrayOf(0, 100, 200))
        )
        check(
            "centreCrop: square stays whole; degenerate sizes are safe",
            NovaUserIconLogic.centerCrop(256, 256).contentEquals(intArrayOf(0, 0, 256)) &&
                NovaUserIconLogic.centerCrop(0, 10).contentEquals(intArrayOf(0, 0, 0))
        )

        // ---------- the clarification item: colour, end to end ----------
        val reg = NovaLoginLogic.freshRegistry()
        val acct = NovaLoginLogic.createAccount(
            reg, "Harlem Test", "harlem@example.com", "1234", 2, false, 1700000000000L, "fxapp1"
        )!!
        val acctId = acct.optString("id")
        check(
            "creation pick is stored on the account record (green, index 2)",
            acct.optInt("avatarColor", -1) == 2
        )
        check(
            "READ proof: the message view's read of the record yields the picked colour",
            NovaLoginLogic.avatarColorOf(acct) == NovaLoginLogic.AVATAR_COLORS[2]
        )
        // Restart leg at the record layer: serialize the whole
        // registry, reload it, the pick stands and reads back.
        val reloaded = JSONObject(reg.toString())
        val reloadedAcct = NovaLoginLogic.accounts(reloaded).let {
            var found: JSONObject? = null
            for (i in 0 until it.length()) {
                val a = it.optJSONObject(i)
                if (a != null && a.optString("id") == acctId) found = a
            }
            found
        }
        check(
            "restart: the pick survives a serialize → reload round-trip and still reads",
            reloadedAcct != null && NovaLoginLogic.avatarColorOf(reloadedAcct) == NovaLoginLogic.AVATAR_COLORS[2]
        )
        // A change at the account layer (the Appearance card's
        // write) moves the value the message path reads.
        check(
            "Appearance change writes the same field (setAvatarColor)",
            NovaLoginLogic.setAvatarColor(reg, acctId, 5) &&
                NovaLoginLogic.avatarColorOf(acct) == NovaLoginLogic.AVATAR_COLORS[5]
        )
        check(
            "setAvatarColor coerces an out-of-range pick into the palette",
            NovaLoginLogic.setAvatarColor(reg, acctId, 99) &&
                NovaLoginLogic.avatarColorOf(acct) == NovaLoginLogic.AVATAR_COLORS[NovaLoginLogic.AVATAR_COLORS.size - 1]
        )
        // Every pick: the fill is the palette colour itself and
        // the ink the message body wears on it (inkOn) reads at
        // full text contrast.
        var allPicks = true
        for (idx in NovaLoginLogic.AVATAR_COLORS.indices) {
            NovaLoginLogic.setAvatarColor(reg, acctId, idx)
            val fill = NovaLoginLogic.avatarColorOf(acct)
            val ink = NovaUserIconLogic.inkOn(fill)
            if (fill != NovaLoginLogic.AVATAR_COLORS[idx]) allPicks = false
            if (NovaUserIconLogic.contrastRatio(ink, fill) < 4.5) allPicks = false
        }
        check("all eight picks: fill == the palette colour and inkOn reads at ≥ 4.5:1 on it", allPicks)

        // ---------- the charter item: photo icon kind + removal ----------
        check(
            "letter default: no photo field → the icon kind is LETTER",
            NovaUserIconLogic.kindOf(filesDir, acct) == NovaUserIconLogic.Kind.LETTER &&
                !NovaUserIconLogic.hasPhoto(filesDir, acct)
        )
        acct.put("avatarPhoto", NovaUserIconLogic.ICON_NAME)
        check(
            "field set but file missing → LETTER fallback (never a broken photo)",
            NovaUserIconLogic.kindOf(filesDir, acct) == NovaUserIconLogic.Kind.LETTER
        )
        val iconFile = NovaUserIconLogic.iconFile(filesDir, acctId)
        iconFile.parentFile?.mkdirs()
        iconFile.writeBytes(byteArrayOf(1, 2, 3, 4))
        check(
            "field set + file stands in his account's store → PHOTO",
            NovaUserIconLogic.kindOf(filesDir, acct) == NovaUserIconLogic.Kind.PHOTO &&
                NovaUserIconLogic.hasPhoto(filesDir, acct) &&
                iconFile.path.replace('\\', '/').contains("nova_store/accounts/")
        )
        check(
            "removePhoto deletes the stored copy and clears the field — letter returns",
            NovaUserIcon.removePhoto(filesDir, acct) &&
                !iconFile.exists() &&
                NovaUserIconLogic.photoName(acct).isEmpty() &&
                NovaUserIconLogic.kindOf(filesDir, acct) == NovaUserIconLogic.Kind.LETTER
        )

        // ---------- the per-message picture item: record selection ----------
        val single = JSONObject()
            .put("id", "att1").put("mime", "image/png").put("name", "shot.png")
        check(
            "single image attachment → the record itself is the picture",
            NovaAttach.imageRecordsOf(single).size == 1 &&
                NovaAttach.imageRecordsOf(single)[0].optString("id") == "att1"
        )
        val multi = JSONObject().put(
            "files",
            JSONArray()
                .put(JSONObject().put("id", "f1").put("mime", "image/jpeg").put("name", "a.jpg"))
                .put(JSONObject().put("id", "f2").put("mime", "application/pdf").put("name", "b.pdf"))
                .put(JSONObject().put("id", "f3").put("mime", "image/png").put("name", "c.png"))
        )
        val multiPics = NovaAttach.imageRecordsOf(multi)
        check(
            "multi-pick: only the image records, in order (the pdf is not a picture)",
            multiPics.size == 2 && multiPics[0].optString("id") == "f1" && multiPics[1].optString("id") == "f3"
        )
        check(
            "non-image attachment and empty record → no picture (the message renders as today)",
            NovaAttach.imageRecordsOf(JSONObject().put("mime", "text/plain")).isEmpty() &&
                NovaAttach.imageRecordsOf(JSONObject()).isEmpty() &&
                NovaAttach.imageRecordsOf(
                    JSONObject().put(
                        "files",
                        JSONArray().put(JSONObject().put("id", "x").put("mime", "audio/mpeg"))
                    )
                ).isEmpty()
        )

        // ---------- source-driven legs (contrast + pins) ----------
        val srcDir = listOfNotNull(
            if (args.size > 1) File(args[1], "project/src") else null,
            File("project/src"),
            File("tree/project/src")
        ).firstOrNull { it.isDirectory }
        check("production source tree located for the source legs", srcDir != null)
        if (srcDir != null) {
            println("INFO production source tree under test: ${srcDir.path}")
            val themeSrc = File(srcDir, "com/nova/agent/NovaTheme.kt").readText()
            val mainSrc = File(srcDir, "com/nova/agent/NovaMainActivity.kt").readText()
            val loginSrc = File(srcDir, "com/nova/agent/NovaLogin.kt").readText()
            val lookSrc = File(srcDir, "com/nova/agent/NovaSettingsLook.kt").readText()

            // ----- amendment item: contrast from shipped constants -----
            for (darkMode in listOf(true, false)) {
                val modeName = if (darkMode) "dark" else "light"
                val primary = themeColor(themeSrc, "primary", darkMode)
                val onPrimary = themeColor(themeSrc, "onPrimary", darkMode)
                check(
                    "amendment: Create account face/ink contrast ≥ 4.5 in $modeName mode (computed from the shipped tokens)",
                    primary != null && onPrimary != null &&
                        NovaUserIconLogic.contrastRatio(onPrimary, primary) >= 4.5
                )
                val text = themeColor(themeSrc, "text", darkMode)
                val surfaceAlt = themeColor(themeSrc, "surfaceAlt", darkMode)
                val inputBg = themeColor(themeSrc, "inputBg", darkMode)
                check(
                    "amendment: the account screen's other pairings read in $modeName mode (ink on alt face, ink on field face ≥ 4.5)",
                    text != null && surfaceAlt != null && inputBg != null &&
                        NovaUserIconLogic.contrastRatio(text, surfaceAlt) >= 4.5 &&
                        NovaUserIconLogic.contrastRatio(text, inputBg) >= 4.5
                )
            }
            // RE-PIN (2026-11-26, palette-bw lane — the
            // owner's black + white append): the glyph's
            // ink is measured as it is actually worn,
            // through NovaLoginLogic.glyphInk — the
            // standing white on the eight shipped colours
            // (this leg's original measurement, unchanged)
            // and the readable ink on the two appended
            // neutrals. A white tile cannot carry a white
            // letter; the 3:1 floor stands on every colour.
            var glyphOk = true
            for (c in NovaLoginLogic.AVATAR_COLORS) {
                val ink = NovaLoginLogic.glyphInk(c, 0xFFFFFFFF.toInt())
                if (NovaUserIconLogic.contrastRatio(ink, c) < 3.0) glyphOk = false
            }
            check("the letter glyph reads at ≥ 3:1 on every palette colour (standing white on the shipped eight; the readable ink on black and white)", glyphOk)

            // ----- the fade item (Episode 31): the zone's ink follows the theme -----
            // Stated floor: 4.5:1 (the house text floor) on
            // every ground the surface sits on.
            val underLogoSrc = File(srcDir, "com/nova/agent/NovaUnderLogo.kt").readText()
            check(
                "fade pin: the zone's seam reads the theme's mode-following door (no absolute ink at the seam)",
                underLogoSrc.contains("val TEXT_ARGB: Int get() = NovaTheme.stepText()") &&
                    underLogoSrc.contains("val ICON_ARGB: Int get() = NovaTheme.stepIcon()")
            )
            val lightBg = themeColor(themeSrc, "bg", false)
            val lightBubble = themeColor(themeSrc, "surfaceAlt", false)
            val darkBubble = themeColor(themeSrc, "surfaceAlt", true)
            val lightMuted = themeColor(themeSrc, "muted", false)
            // Behavioural: the shipped seam, driven in both
            // modes on the compiled classes.
            NovaTheme.dark = true
            val darkText = NovaUnderLogo.TEXT_ARGB
            val darkIcon = NovaUnderLogo.ICON_ARGB
            check(
                "fade: in dark the zone's words are the settled silver, byte-for-byte (#C9C9C9)",
                darkText == 0xFFC9C9C9.toInt() && NovaTheme.stepText() == NovaTheme.stepTextArgb
            )
            check(
                "fade: in dark the zone's icon is the settled blue, byte-for-byte (#8AB6FF)",
                darkIcon == 0xFF8AB6FF.toInt() && NovaTheme.stepIcon() == NovaTheme.stepIconArgb
            )
            check(
                "fade: the dark dress stands readable on its own ground (≥ 4.5:1, as approved)",
                darkBubble != null &&
                    NovaUserIconLogic.contrastRatio(darkText, darkBubble) >= 4.5 &&
                    NovaUserIconLogic.contrastRatio(darkIcon, darkBubble) >= 4.5
            )
            NovaTheme.dark = false
            val lightText = NovaUnderLogo.TEXT_ARGB
            val lightIcon = NovaUnderLogo.ICON_ARGB
            println(
                "INFO fade light ratios: words " +
                    "${NovaUserIconLogic.contrastRatio(lightText, lightBg ?: 0)}:1 on white, " +
                    "${NovaUserIconLogic.contrastRatio(lightText, lightBubble ?: 0)}:1 on the bubble ground; icon " +
                    "${NovaUserIconLogic.contrastRatio(lightIcon, lightBg ?: 0)}:1 on white, " +
                    "${NovaUserIconLogic.contrastRatio(lightIcon, lightBubble ?: 0)}:1 on the bubble ground"
            )
            check(
                "fade: in light the zone's words take a readable dark ink (≥ 4.5:1 on white and on the bubble ground)",
                lightBg != null && lightBubble != null && lightText != 0xFFC9C9C9.toInt() &&
                    NovaUserIconLogic.contrastRatio(lightText, lightBg) >= 4.5 &&
                    NovaUserIconLogic.contrastRatio(lightText, lightBubble) >= 4.5
            )
            check(
                "fade: in light the zone's icon takes the light face's blue step (≥ 4.5:1 on white and on the bubble ground)",
                lightBg != null && lightBubble != null && lightIcon != 0xFF8AB6FF.toInt() &&
                    NovaUserIconLogic.contrastRatio(lightIcon, lightBg) >= 4.5 &&
                    NovaUserIconLogic.contrastRatio(lightIcon, lightBubble) >= 4.5
            )
            check(
                "fade: the action-row and stamp ink (muted) already follows the theme and stands in light (≥ 4.5:1 on both grounds)",
                lightMuted != null && lightBg != null && lightBubble != null &&
                    NovaUserIconLogic.contrastRatio(lightMuted, lightBg) >= 4.5 &&
                    NovaUserIconLogic.contrastRatio(lightMuted, lightBubble) >= 4.5
            )
            NovaTheme.dark = true

            // ----- THE BUBBLE ITEM (owner, 2026-11-25 23:05 EST),
            // RE-PINNED at the Episode 39 fix (owner order,
            // 2026-11-26 07:17 EST): the pill is ONE bubble around
            // the ENTIRE line — that part stands. The bubble
            // item's NAME leg does not: the line it composed was
            // the phase word and the job's name, and the name was
            // the turn's own ask — so the bubble wore his whole
            // sentence, and for a document-length message the
            // entire text, as her headline (Episode 39, his
            // screenshots: "This the steps its writing what I
            // wrote"). The name leg is REMOVED; the thinking
            // line is the phase word alone, and the deed takes
            // the line through the same bubble when a step runs.
            // Behavioural legs over the composition seam, then
            // the source pins for the feeder and the swap.
            check(
                "bubble: a thinking job's line is the phase word alone — her own word, never his sentence (Episode 39 re-pin)",
                NovaUnderLogo.thinkingLineFor() == "Thinking"
            )
            check(
                "bubble: the seam takes no name at all — no ask of any length can enter the line (Episode 39 re-pin)",
                !File(srcDir, "com/nova/agent/NovaUnderLogo.kt").readText().contains("fun thinkingLineFor(jobName")
            )
            check(
                "bubble: the composed line rides the zone's chain whole (lineFor returns it untouched)",
                NovaUnderLogo.lineFor("", NovaUnderLogo.thinkingLineFor(), "brain", "brain") ==
                    "Thinking"
            )
            val chatSrc = File(srcDir, "com/nova/agent/NovaChat.kt").readText()
            check(
                "bubble: the thinking feeder composes its synthetic step through the no-text seam, never over the turn's ask (Episode 39 re-pin)",
                chatSrc.contains("NovaUnderLogo.thinkingLineFor()") &&
                    !chatSrc.contains("thinkingLineFor(turn.userText)")
            )
            check(
                "bubble: the tick's swap re-lays the zone in the same step (the pill is the box of the current sentence)",
                mainSrc.contains("zone.requestLayout()")
            )
            check(
                "bubble: the settled geometry is unchanged (radius 24dp, padding 14/7dp — the dark form exactly as approved)",
                NovaUnderLogo.BUBBLE_RADIUS_DP == 24 &&
                    NovaUnderLogo.BUBBLE_PAD_H_DP == 14 &&
                    NovaUnderLogo.BUBBLE_PAD_V_DP == 7
            )

            val lockPrimaryBody = loginSrc.substringAfter("private fun lockPrimary")
                .substringBefore("private fun lockAlt")
            check(
                "amendment root pin: the gate's primary button takes the theme's onPrimary ink, never a hardcoded white",
                lockPrimaryBody.contains("setTextColor(NovaTheme.onPrimary())") &&
                    !lockPrimaryBody.contains("Color.WHITE")
            )

            // ----- clarification item: the message view reads the pick -----
            val mvStart = mainSrc.indexOf("private fun messageView")
            val mvEnd = mainSrc.indexOf("private fun addStampRow", mvStart)
            val mv = if (mvStart >= 0 && mvEnd > mvStart) mainSrc.substring(mvStart, mvEnd) else ""
            val userBranch = mv.substringAfter("kind == \"user\" ->").substringBefore("kind == \"note\" ->")
            check(
                "clarification pin: his bubble is built from the account record's colour (avatarColorOf → bubbleMe fill)",
                userBranch.contains("NovaLoginLogic.avatarColorOf(it)") &&
                    userBranch.contains("NovaUi.bubbleMe(this, hisFill)")
            )
            check(
                "clarification pin: his words' ink is chosen for readability on his colour (inkOn)",
                userBranch.contains("NovaUserIconLogic.inkOn(hisFill)")
            )
            // Episode 34 re-pin (2026-11-26, the owner's
            // fold-in order of 04:29 EST): since the fix
            // lane's bound measure, the circle's size at this
            // call is read from the NovaHisRow seam — the pin
            // follows the call's new literal. The circle, its
            // 28dp and its place stand unchanged; no production
            // line moved for this pin.
            check(
                "charter pin: the circle beside his message is hisMessageCircle (icon or message picture)",
                userBranch.contains("hisRow.addView(hisMessageCircle(hisAcct, att, NovaHisRow.CIRCLE_DP), iconLp)")
            )
            val herBranches = mv.substringAfter("kind == \"note\" ->")
            check(
                "negative space: her + note branches carry no reference to his icon or his colour",
                mv.isNotEmpty() && !herBranches.contains("NovaUserIcon") &&
                    !herBranches.contains("avatarColorOf") && !herBranches.contains("hisMessageCircle")
            )

            // ----- per-message picture item: the circle holds the picture -----
            val circleBody = mainSrc.substringAfter("private fun hisMessageCircle")
                .substringBefore("private fun enlargeThreadImage")
            check(
                "per-message picture pin: the circle reads the message's image records and enlarges on tap",
                circleBody.contains("NovaAttach.imageRecordsOf(it)") &&
                    circleBody.contains("enlargeThreadImage(rec)") &&
                    circleBody.contains("setOnClickListener")
            )
            check(
                "per-message picture pin: no picture (or an undecoded one) falls back to his standing icon",
                circleBody.contains("return NovaUserIcon.iconView(this, acct, sizeDp)")
            )

            // ----- the creation door (13:51) -----
            val createBody = loginSrc.substringAfter("private fun renderCreate")
                .substringBefore("\n    private fun renderSignIn")
                .ifEmpty { loginSrc.substringAfter("private fun renderCreate") }
            check(
                "creation door pin: the create screen's circle routes its tap to the photo pick",
                createBody.contains("avatarBox.setOnClickListener { act.startAvatarIconPick() }")
            )
            check(
                "creation door pin: the create leg lands the pending icon on the new account",
                createBody.contains("pendingIcon?.let { NovaAccounts.setIconPhoto(it) }")
            )
            check(
                "creation door pin: a no-session pick becomes the form's pending icon (the activity's result leg)",
                mainSrc.contains("NovaLoginUi.setPendingIcon(bmp)")
            )
            check(
                "Appearance door pin: tapping the icon preview opens the same upload",
                lookSrc.contains("previewIcon.setOnClickListener { act.startAvatarIconPick() }")
            )
            check(
                // PIN REPAIR (first run of this fixture, 2026-11-25):
                // the pin's literal named a local (acctId) the shipped
                // row does not use — the shipped call reads the id off
                // the account record itself. The substance is unchanged
                // and is also proven behaviourally above (the Appearance
                // change writes the same field the creation pick reads).
                "Appearance seat pin: the colour row writes through the same account field (setAvatarColor)",
                lookSrc.contains("NovaAccounts.setAvatarColor(acct.optString(\"id\"), idx)")
            )
        }

        // ---------- the regular-opening item (13:56 + 14:03 refinement) ----------
        // The greeting reads the account record's name — driven
        // here with a fixture account, asserted exactly.
        val greetReg = NovaLoginLogic.freshRegistry()
        val greetAcct = NovaLoginLogic.createAccount(
            greetReg, "Fixture Person", "fixture@example.com", "1234", 0, false, 1700000000000L, "fxgrt1"
        )!!
        check(
            "opening greeting: the account record's name stands in the greeting, exactly",
            NovaUserIconLogic.greetingFor(greetAcct.optString("name", "")) == "What can I help with, Fixture Person?"
        )
        check(
            "opening greeting: no name on the account → the plain greeting, never a guessed name",
            NovaUserIconLogic.greetingFor("") == "What can I help with?" &&
                NovaUserIconLogic.greetingFor("   ") == "What can I help with?"
        )
        // The opening state at the model layer: an empty chat
        // builds NO items (no greeting line, no hint, nothing
        // in the thread); a chat with a message builds exactly
        // its message (negative space — conversations run the
        // regular way).
        fun openingInput(msgs: List<NovaChatListModel.MsgSnap>) = NovaChatListModel.Input(
            "chat-open", msgs, emptyList(), emptyList(), null, null, 0L, false, 0L, 0L, 0L
        )
        check(
            "opening model: an empty chat builds an empty item list — nothing comes up in the chat",
            NovaChatListModel.buildItems(openingInput(emptyList())).isEmpty()
        )
        check(
            "opening model: the first message ends the opening — the list is exactly that message",
            NovaChatListModel.buildItems(openingInput(listOf(NovaChatListModel.MsgSnap("m1", 1L)))).let {
                it.size == 1 && it[0].kind == NovaChatListModel.Kind.MESSAGE
            }
        )
        if (srcDir != null) {
            val firstRunSrc = File(srcDir, "com/nova/agent/NovaFirstRun.kt").readText()
            val mainSrc = File(srcDir, "com/nova/agent/NovaMainActivity.kt").readText()
            check(
                // PIN REPAIR (first run of this fixture, 2026-11-25):
                // the "Setting up Nova" term matched only the words
                // in NovaFirstRun's own header doc, where they stand
                // as the removal's record — the pin's substance is
                // CODE: the driver makes no chat call of any kind.
                // The repaired term is stronger than the one it
                // replaces (any NovaChat. call at all fails it).
                "opening removal pin: the first-run driver posts nothing into any chat (no setup chat, no walk-through posts, no chat call at all)",
                !firstRunSrc.contains("postToSetupChat") && !firstRunSrc.contains("NovaChat.") &&
                    !firstRunSrc.contains("WELCOME_TEXT") && !firstRunSrc.contains("doorPrompt")
            )
            check(
                "opening removal pin: no AgentMail card is fired from the first-run driver (the connector itself untouched)",
                !firstRunSrc.contains("NovaAgentMailDoor.postCard()")
            )
            check(
                "opening face pin: the render funnel drives the opening state off the model's emptiness",
                mainSrc.contains("refreshOpeningFace(newItems.isEmpty())")
            )
            check(
                "opening face pin: banner, greeting-by-name and top-right icon are wired in the face",
                mainSrc.contains("openingBanner") && mainSrc.contains("openingSpacer") &&
                    mainSrc.contains("NovaUserIconLogic.greetingFor") &&
                    mainSrc.contains("openingIconHost")
            )
            check(
                "opening face pin: leaving the chat retires the opening state",
                mainSrc.contains("if (name != \"chat\") refreshOpeningFace(false)")
            )
        }

        if (failures == 0) {
            println("APPEARANCE ICON FIXTURE: ALL PASS")
        } else {
            println("APPEARANCE ICON FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
