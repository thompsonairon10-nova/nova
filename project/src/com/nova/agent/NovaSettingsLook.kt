package com.nova.agent

import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.SeekBar

/**
 * NovaSettingsLook — Settings > Appearance (vc80, owner
 * order 2026-11-18 08:27 EST; charter item 1(e)).
 *
 * The Appearance page of the restored Settings: the NovaSettings
 * index dispatches the key "appearance" to [appearancePage].
 * Every control on this page changes rendering for real:
 *
 *  - Mode: the three-way pick of record — Dark / Light /
 *    System. The pick writes the settings key "theme"
 *    ("dark" | "light" | "system"; a legacy stored "white"
 *    still reads as Light at the theme's own resolution
 *    point), saves, and re-applies through
 *    NovaTheme.applyFromStore() — the single point where a
 *    stored pick has ever been applied — then RECREATES
 *    the activity so every surface rebuilds in the new
 *    mode at once (the mixed-theme root fix; see setTheme).
 *    Dark wears the deep charcoal surfaces with soft white
 *    text; Light wears white surfaces with charcoal text.
 *  - Her picture size: Small 36 / Standard 44 / Large 56
 *    (dp), written to the settings key "avatarSize" and
 *    read back through [avatarDp] — the Her page's logo
 *    render site passes avatarDp() to NovaScreens'
 *    logo-mark renderer, so the size he picks here is the
 *    size her page draws.
 *
 * vc99: the old "Chat colours" accent-preset rows are
 * retired — the premium themes carry one palette per mode,
 * with no preset layer over it. The stored "chatAccent"
 * key itself is left in the store, untouched; this page
 * simply no longer writes or offers it.
 *
 * Appearance build (owner order 2026-11-24): the "Your
 * icon" card (see iconCard) — his photo as his icon plus
 * HIS colour row. Not the retired chatAccent: this colour
 * is his account identity colour (the account record's
 * `avatarColor`, the account-creation palette), and it
 * drives his message bubble + icon in the chat — the wire
 * the owner's 13:46 clarification ordered ("the different
 * colors I can choose for my messages, it doesn't work"
 * — the pick was stored and never read by the chat face;
 * messageView reads it now).
 *
 * Message colours (owner orders 2026-11-26 06:43–06:44
 * EST): the "Message colours" card (see
 * messageColoursCard) — four picks: his background (the
 * shipped `avatarColor` itself, offered here beside the
 * other three), his text, her background, her text. The
 * three new picks store palette indexes on the same
 * account record (NovaBubbleColourLogic's fields); a
 * font pick is used exactly as picked, and no font pick
 * means the automatic readable ink serves.
 *
 * The Terminal stays dark in both modes
 * (the standing stay-dark exception); the page says so
 * plainly instead of offering a control that would lie.
 */
object NovaSettingsLook {

    /**
     * Her-page avatar size in dp, from the settings key
     * "avatarSize" (default 44 — the size her page has
     * always drawn). Only the page's three offered values
     * are honoured; anything else in the key falls back
     * to the standard 44 rather than drawing an unpicked
     * size.
     */
    fun avatarDp(): Int {
        val v = try {
            NovaStore.settings().optInt("avatarSize", 44)
        } catch (e: Exception) {
            44
        }
        return if (v == 36 || v == 56) v else 44
    }

    fun appearancePage(act: NovaMainActivity, inner: LinearLayout, refresh: () -> Unit) {
        // Appearance build (owner order 2026-11-24): a
        // fourth card joins the form — "Your icon", FIRST:
        // his photo as his icon + the colour row, living
        // here from now on (account creation keeps its row
        // as the first pick only).
        iconCard(act, inner, refresh)
        // Message colours (owner orders 2026-11-26): the
        // four bubble/text colour picks, beside the icon
        // card whose colour row is the first of them.
        messageColoursCard(act, inner, refresh)
        // vc130 (the approved Appearance form): three cards —
        // Mode, Her picture size, and the Terminal exception.
        // The current choice in each card carries the ON pill;
        // every control changes rendering for real, exactly
        // as shipped (setTheme recreates the face;
        // setAvatarSize is read back by her page's renderer).
        // ---------- Mode ----------
        val modeCard = NovaScreens.v14Card(act, inner)
        NovaScreens.bodyText(act, modeCard, "Mode", 15f)
        NovaScreens.mutedText(
            act, modeCard,
            "Dark, Light or System — the pick is yours and it sticks, and it covers every surface: chat, panel, settings, cards, composer. System follows your phone's own dark/light setting."
        )
        val cur = NovaStore.settings().optString("theme", "dark")
        optionRow(
            act, modeCard, "Dark",
            if (cur == "dark") "On now" else "Deep charcoal surfaces, soft white text",
            on = cur == "dark"
        ) {
            setTheme("dark", act)
        }
        optionRow(
            act, modeCard, "Light",
            if (cur == "light" || cur == "white") "On now" else "White surfaces, charcoal text",
            on = cur == "light" || cur == "white"
        ) {
            setTheme("light", act)
        }
        optionRow(
            act, modeCard, "System",
            if (cur == "system") "On now — follows your phone" else "Follows your phone",
            on = cur == "system"
        ) {
            setTheme("system", act)
        }

        // ---------- Her picture size ----------
        val sizeCard = NovaScreens.v14Card(act, inner)
        NovaScreens.bodyText(act, sizeCard, "Her picture size", 15f)
        NovaScreens.mutedText(
            act, sizeCard,
            "How big Nova's picture is at the top of her page."
        )
        val size = avatarDp()
        optionRow(
            act, sizeCard, "Small",
            if (size == 36) "On now · 36" else "36",
            on = size == 36
        ) {
            setAvatarSize(36, refresh)
        }
        optionRow(
            act, sizeCard, "Standard",
            if (size == 44) "On now · 44" else "44",
            on = size == 44
        ) {
            setAvatarSize(44, refresh)
        }
        optionRow(
            act, sizeCard, "Large",
            if (size == 56) "On now · 56" else "56",
            on = size == 56
        ) {
            setAvatarSize(56, refresh)
        }

        // ---------- vc206 Section D: more controls ----------
        // (owner order 2026-11-30 06:35 EST): four new cards —
        // fade level, font size, message spacing, bubble
        // roundness. Every control rules a seam she already
        // draws (named on each card); every default reproduces
        // today's rendering exactly. NO bubble-background
        // control (his explicit exclusion), no new colour
        // controls, the font FACE pick untouched.
        fadeCard(act, inner, refresh)
        fontSizeCard(act, inner, refresh)
        spacingCard(act, inner, refresh)
        roundnessCard(act, inner, refresh)
        // vc217 §FACE-PACKAGE item 4: the bubbles ON/OFF
        // card, beside the standing sliders (his explicit
        // order, 2026-12-02 05:33 EST).
        bubblesCard(act, inner, refresh)

        // ---------- The honest exception ----------
        val termCard = NovaScreens.v14Card(act, inner)
        NovaScreens.bodyText(act, termCard, "Always dark", 15f)
        NovaScreens.mutedText(
            act, termCard,
            "The Terminal stays dark in both modes — it never follows the mode pick."
        )
    }

    /**
     * The "Your icon" card (Appearance build, owner order
     * 2026-11-24 13:41 EST + the 13:46 clarification): his
     * photo as his icon, and the colour row — both living
     * here. Everything on this card reads and writes the
     * signed-in account's ONE record (NovaAccounts): the
     * preview at the top is rendered by NovaUserIcon from
     * that record, the colour dots write the same
     * `avatarColor` field account creation wrote, and his
     * messages + account tiles read the same record — a
     * change here changes everywhere, because there is only
     * one value to change.
     */
    private fun iconCard(act: NovaMainActivity, inner: LinearLayout, refresh: () -> Unit) {
        val card = NovaScreens.v14Card(act, inner)
        NovaScreens.bodyText(act, card, "Your icon", 15f)
        val acct = NovaAccounts.sessionAccount()
        if (acct == null) {
            NovaScreens.mutedText(act, card, "Sign in to set your icon.")
            return
        }
        val hasPhoto = NovaUserIconLogic.hasPhoto(act.filesDir, acct)
        NovaScreens.mutedText(
            act, card,
            if (hasPhoto) "Your photo — it stands beside your messages and on your account. Tap your icon to change it."
            else "Your letter on your colour — it stands beside your messages and on your account. Tap your icon to upload your photo."
        )
        // The preview: the icon itself, rendered from the
        // record by the same renderer his messages use.
        val previewRow = LinearLayout(act)
        previewRow.orientation = LinearLayout.HORIZONTAL
        previewRow.gravity = Gravity.CENTER_VERTICAL
        previewRow.setPadding(0, NovaUi.dp(act, 10), 0, NovaUi.dp(act, 2))
        // The icon itself is the door (owner, 2026-11-24
        // 13:51 EST: "if u want to change it just tap the
        // icon and u can upload one") — tapping the preview
        // opens the same upload the rows below name.
        val previewIcon = NovaUserIcon.iconView(act, acct, 52)
        previewIcon.setOnClickListener { act.startAvatarIconPick() }
        previewRow.addView(previewIcon)
        val who = LinearLayout(act)
        who.orientation = LinearLayout.VERTICAL
        val whoLp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        whoLp.leftMargin = NovaUi.dp(act, 12)
        who.addView(NovaUi.text(act, acct.optString("name", ""), 15f, act.theme.text, bold = true))
        who.addView(
            NovaUi.text(
                act,
                if (hasPhoto) "Photo icon" else "Letter icon · ${NovaLoginLogic.initialOf(acct.optString("name", ""))}",
                12.5f, act.theme.muted
            )
        )
        previewRow.addView(who, whoLp)
        card.addView(previewRow)
        optionRow(
            act, card, if (hasPhoto) "Change photo" else "Choose a photo",
            "Pick from your photos — a copy is kept in Nova, so it stays even if the original moves",
            false
        ) {
            act.startAvatarIconPick()
        }
        if (hasPhoto) {
            optionRow(act, card, "Remove photo", "Back to your letter on your colour, everywhere", false) {
                if (NovaAccounts.removeIconPhoto()) refresh()
            }
        }
        // The colour row — the same palette as
        // account creation, writing the same field. The
        // ring rides the picked dot, as on the create
        // screen (the UI S-5 discipline: every dot repainted
        // on a pick — here the page refresh repaints all).
        NovaScreens.bodyText(act, card, "Your colour", 14.5f)
        NovaScreens.mutedText(
            act, card,
            "The colour your messages wear — and the circle behind your letter when no photo is set."
        )
        val cur = acct.optInt("avatarColor", 0).coerceIn(0, NovaLoginLogic.AVATAR_COLORS.size - 1)
        val dots = LinearLayout(act)
        dots.orientation = LinearLayout.HORIZONTAL
        dots.gravity = Gravity.CENTER
        dots.setPadding(0, NovaUi.dp(act, 8), 0, NovaUi.dp(act, 4))
        for ((idx, color) in NovaLoginLogic.AVATAR_COLORS.withIndex()) {
            val dot = View(act)
            // 2026-11-26: the edge comes from
            // NovaLoginLogic.swatchEdge — the shipped ring
            // form for the eight, an always-on opposite-ink
            // edge for black and white.
            val edge = NovaLoginLogic.swatchEdge(color, idx == cur, act.theme.text)
            dot.background = NovaUi.circle(act, color, edge?.first, edge?.second ?: 2f)
            val holder = FrameLayout(act)
            val dotLp = FrameLayout.LayoutParams(NovaUi.dp(act, 30), NovaUi.dp(act, 30))
            dotLp.gravity = Gravity.CENTER
            holder.addView(dot, dotLp)
            holder.setOnClickListener {
                if (NovaAccounts.setAvatarColor(acct.optString("id"), idx)) refresh()
            }
            dots.addView(holder, LinearLayout.LayoutParams(NovaUi.dp(act, NovaLoginLogic.swatchHolderDp()), NovaUi.dp(act, NovaLoginLogic.swatchHolderDp())))
        }
        card.addView(dots)
    }

    /**
     * The "Message colours" card (owner orders 2026-11-26
     * 06:43–06:44 EST): the four picks for the chat's
     * bubbles — his background, his text, her background,
     * her text. His background is the shipped pick itself
     * (the record's `avatarColor`, the same write the icon
     * card's colour row makes — one value, read by his
     * icon circle and his bubbles alike). The other three
     * are palette indexes on the same record, each with an
     * Automatic row: no pick stands, and the automatic
     * choice serves (her theme bubble for her background;
     * the readable ink for a text). Every write persists
     * through NovaAccounts and the page refresh repaints,
     * exactly as the icon card's row does; the chat reads
     * the record at every render, so a pick here is the
     * pick the next message wears.
     */
    private fun messageColoursCard(act: NovaMainActivity, inner: LinearLayout, refresh: () -> Unit) {
        val card = NovaScreens.v14Card(act, inner)
        NovaScreens.bodyText(act, card, "Message colours", 15f)
        val acct = NovaAccounts.sessionAccount()
        if (acct == null) {
            NovaScreens.mutedText(act, card, "Sign in to set message colours.")
            return
        }
        NovaScreens.mutedText(
            act, card,
            "The colours your messages and Nova's messages wear in the chat. A text colour you pick is used exactly as you picked it; on Automatic, the words take the ink that reads best on the background."
        )
        // His background — the shipped colour pick itself.
        NovaScreens.bodyText(act, card, "Your background", 14.5f)
        NovaScreens.mutedText(
            act, card,
            "The fill of your message bubbles — your colour, the same one your icon circle wears."
        )
        val hisCur = acct.optInt("avatarColor", 0).coerceIn(0, NovaLoginLogic.AVATAR_COLORS.size - 1)
        colourDots(act, card, hisCur) { idx ->
            if (NovaAccounts.setAvatarColor(acct.optString("id"), idx)) refresh()
        }
        // His text — a font pick, or Automatic.
        pickRow(
            act, card, "Your text",
            "The words in your messages. Automatic picks the readable ink for your background.",
            NovaBubbleColourLogic.pickOf(acct, NovaBubbleColourLogic.KEY_HIS_FONT)
        ) { idx ->
            if (NovaAccounts.setHisFontColor(acct.optString("id"), idx)) refresh()
        }
        // Her background — a fill pick, or Automatic (her theme bubble).
        pickRow(
            act, card, "Nova's background",
            "The fill of Nova's message bubbles. Automatic is her theme bubble.",
            NovaBubbleColourLogic.pickOf(acct, NovaBubbleColourLogic.KEY_HER_BG)
        ) { idx ->
            if (NovaAccounts.setNovaBubbleColor(acct.optString("id"), idx)) refresh()
        }
        // Her text — a font pick, or Automatic.
        pickRow(
            act, card, "Nova's text",
            "The words in Nova's messages. Automatic picks the readable ink for her background.",
            NovaBubbleColourLogic.pickOf(acct, NovaBubbleColourLogic.KEY_HER_FONT)
        ) { idx ->
            if (NovaAccounts.setNovaFontColor(acct.optString("id"), idx)) refresh()
        }
    }

    /** One pick row of the Message colours card: the
     *  label, its plain-words sub, the Automatic row (the
     *  ON pill while no pick stands; a tap clears the
     *  pick), and the colour dots — the icon card's dot
     *  form, the ring riding the picked dot. [onPick]
     *  receives a palette index, or
     *  NovaBubbleColourLogic.NO_PICK for Automatic. */
    private fun pickRow(
        act: NovaMainActivity, parent: LinearLayout,
        label: String, sub: String, cur: Int,
        onPick: (Int) -> Unit
    ) {
        NovaScreens.bodyText(act, parent, label, 14.5f)
        NovaScreens.mutedText(act, parent, sub)
        optionRow(
            act, parent, "Automatic",
            if (cur == NovaBubbleColourLogic.NO_PICK) "On now" else "Clear the pick — the automatic choice serves",
            on = cur == NovaBubbleColourLogic.NO_PICK
        ) {
            onPick(NovaBubbleColourLogic.NO_PICK)
        }
        colourDots(act, parent, cur, onPick)
    }

    /** A row of colour dots over the account palette —
     *  the icon card's form exactly (30dp dot in a 40dp
     *  holder, the ring in the face's text ink riding the
     *  picked dot; a pick repaints the whole page through
     *  the caller's refresh, so the ring moves at once). */
    private fun colourDots(
        act: NovaMainActivity, parent: LinearLayout,
        cur: Int, onPick: (Int) -> Unit
    ) {
        val dots = LinearLayout(act)
        dots.orientation = LinearLayout.HORIZONTAL
        dots.gravity = Gravity.CENTER
        dots.setPadding(0, NovaUi.dp(act, 8), 0, NovaUi.dp(act, 4))
        for ((idx, color) in NovaLoginLogic.AVATAR_COLORS.withIndex()) {
            val dot = View(act)
            // 2026-11-26: the edge comes from
            // NovaLoginLogic.swatchEdge — the shipped ring
            // form for the eight, an always-on opposite-ink
            // edge for black and white.
            val edge = NovaLoginLogic.swatchEdge(color, idx == cur, act.theme.text)
            dot.background = NovaUi.circle(act, color, edge?.first, edge?.second ?: 2f)
            val holder = FrameLayout(act)
            val dotLp = FrameLayout.LayoutParams(NovaUi.dp(act, 30), NovaUi.dp(act, 30))
            dotLp.gravity = Gravity.CENTER
            holder.addView(dot, dotLp)
            holder.setOnClickListener { onPick(idx) }
            dots.addView(holder, LinearLayout.LayoutParams(NovaUi.dp(act, NovaLoginLogic.swatchHolderDp()), NovaUi.dp(act, NovaLoginLogic.swatchHolderDp())))
        }
        parent.addView(dots)
    }

    /** One Appearance option row: name + sub, the ON pill
     *  when it is the standing choice, the whole row tappable. */
    private fun optionRow(
        act: NovaMainActivity, parent: LinearLayout,
        name: String, sub: String, on: Boolean,
        onTap: () -> Unit
    ) {
        val r = LinearLayout(act)
        r.orientation = LinearLayout.HORIZONTAL
        r.gravity = android.view.Gravity.CENTER_VERTICAL
        r.setPadding(NovaUi.dp(act, 4), NovaUi.dp(act, 8), NovaUi.dp(act, 4), NovaUi.dp(act, 8))
        r.minimumHeight = NovaUi.dp(act, 48)
        r.background = NovaUi.rowPress(act, NovaTheme.Radius.SMALL, act.theme.surfaceAlt)
        // Defect-fix lane, Track 5 §3 (2026-11-22): pressClean — no phantom pressed/focus visual on an untouched row.
        NovaUi.pressClean(r)
        val texts = LinearLayout(act)
        texts.orientation = LinearLayout.VERTICAL
        texts.addView(NovaUi.text(act, name, 14.5f, act.theme.text, bold = on))
        if (sub.isNotEmpty()) texts.addView(NovaUi.text(act, sub, 12f, act.theme.muted))
        r.addView(texts, LinearLayout.LayoutParams(0, android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        if (on) r.addView(NovaScreens.pillView(act, "ON", NovaScreens.PillTone.ON))
        r.setOnClickListener { onTap() }
        parent.addView(r)
    }

    /** vc88 CHANGE 9 root fix (owner's mixed-theme report,
     *  2026-11-18 14:04 EST: the side panel rendered white
     *  while the chat behind it stayed dark): a mode change
     *  used to re-render only this Settings page, leaving
     *  every already-built surface — the chat under the
     *  panel included — painted in the old mode until it
     *  happened to rebuild. A mode change now RECREATES the
     *  activity, so the whole face rebuilds in the new mode
     *  at once and no surface can be left behind. */
    private fun setTheme(value: String, act: NovaMainActivity) {
        NovaStore.settings().put("theme", value)
        NovaStore.saveNow()
        NovaTheme.applyFromStore()
        NovaJournal.logAction(
            when (value) {
                "light" -> "Appearance: Light theme"
                "system" -> "Appearance: System theme"
                else -> "Appearance: Dark theme"
            },
            "done"
        )
        act.recreate()
    }

    private fun setAvatarSize(dp: Int, refresh: () -> Unit) {
        NovaStore.settings().put("avatarSize", dp)
        NovaStore.saveNow()
        NovaJournal.logAction("Her picture size: $dp", "done")
        refresh()
    }


    // ================================================================
    // vc206 Section D — the four controls' seams (pure where the
    // house keeps pure seams; the live reads ride the settings
    // leg of her store, guarded like every read on this page).
    // ================================================================

    const val FADE_KEY = "fadeLevelPct"
    const val FONT_KEY = "chatFontScalePct"
    const val SPACING_KEY = "messageSpacing"
    const val ROUND_KEY = "bubbleRoundnessPct"

    /** Fade level: percent 10..100, default 100 — at 100 the
     *  ruled surfaces draw at exactly today's alphas. */
    fun fadeScale(pct: Int): Float = pct.coerceIn(10, 100) / 100f

    fun fadeScale(): Float = fadeScale(
        try { NovaStore.settings().optInt(FADE_KEY, 100) } catch (e: Exception) { 100 }
    )

    /** A colour with its alpha ruled by the fade level: at
     *  the default the colour comes back byte-identical. */
    fun fadeColor(color: Int, scale: Float): Int {
        if (scale >= 1f) return color
        val a = (android.graphics.Color.alpha(color) * scale).toInt().coerceIn(0, 255)
        return android.graphics.Color.argb(
            a,
            android.graphics.Color.red(color),
            android.graphics.Color.green(color),
            android.graphics.Color.blue(color)
        )
    }

    fun fadeColor(color: Int): Int = fadeColor(color, fadeScale())

    /** Chat font size: percent 80..130, default 100 — the
     *  scale selectableBody applies to every chat body size
     *  through the NovaUi text seam. At 100, sizes are
     *  byte-identical to today's. */
    fun fontScale(pct: Int): Float = pct.coerceIn(80, 130) / 100f

    fun fontScale(): Float = fontScale(
        try { NovaStore.settings().optInt(FONT_KEY, 100) } catch (e: Exception) { 100 }
    )

    /** Message spacing: the message wrap's vertical padding
     *  (dp, per side) per mode. "regular" = 8 — today's exact
     *  measure (the 16dp inter-block gap of record). */
    fun gapDpFor(mode: String): Int = when (mode) {
        "tight" -> 4
        "roomy" -> 14
        else -> 8
    }

    fun messageGapDp(): Int = gapDpFor(
        try { NovaStore.settings().optString(SPACING_KEY, "regular") } catch (e: Exception) { "regular" }
    )

    /** Bubble roundness: percent 20..200, default 100 — the
     *  scale NovaUi's bubble builders apply to their corner
     *  radii. At 100 the radii are exactly today's (10dp /
     *  3dp corners). */
    fun roundScale(pct: Int): Float = pct.coerceIn(20, 200) / 100f

    fun roundScale(): Float = roundScale(
        try { NovaStore.settings().optInt(ROUND_KEY, 100) } catch (e: Exception) { 100 }
    )

    const val BUBBLES_KEY = "messageBubbles"

    /** vc217 §FACE-PACKAGE item 4 (owner order 2026-12-02
     *  05:33 EST): message bubbles ON/OFF — his explicit
     *  order for this control (the vc206 "no bubble-
     *  background control" exclusion governed a colour
     *  control, not this switch). Stored "on"/"off",
     *  default ON: today's look is the default, and any
     *  value but "off" shows the bubbles. OFF renders his
     *  messages and Nova's as plain text on the chat
     *  ground — no bubble background, no bubble padding
     *  box; the name/time/actions rows keep their places.
     *  The render reads this seam live at message-build
     *  time, so the open thread re-renders in the new form
     *  on return, like every other pick on this page. */
    fun bubblesShown(stored: String?): Boolean = stored != "off"

    fun bubblesShown(): Boolean = bubblesShown(
        try { NovaStore.settings().optString(BUBBLES_KEY, "on") } catch (e: Exception) { "on" }
    )

    private fun setSetting(key: String, value: Any) {
        try {
            val st = NovaStore.settings()
            when (value) {
                is Int -> st.put(key, value)
                is String -> st.put(key, value)
            }
            NovaStore.saveNow()
        } catch (e: Exception) {
            // A failed write never displays as a success: the
            // refresh below re-reads the stored value.
        }
    }

    /** One slider row in a card: label + live value, the
     *  slider under it. The value writes on every change
     *  (saveNow); the page refreshes when the drag ends, so
     *  the row re-reads the stored truth. */
    private fun sliderRow(
        act: NovaMainActivity, card: LinearLayout,
        label: String, valueText: (Int) -> String,
        min: Int, max: Int, current: Int,
        refresh: () -> Unit, onSet: (Int) -> Unit
    ) {
        val head = LinearLayout(act)
        head.orientation = LinearLayout.HORIZONTAL
        head.gravity = Gravity.CENTER_VERTICAL
        head.addView(NovaUi.text(act, label, 14.5f, act.theme.text, bold = true),
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val valTv = NovaUi.text(act, valueText(current), 13f, act.theme.muted)
        head.addView(valTv)
        card.addView(head)
        val bar = SeekBar(act)
        bar.min = min
        bar.max = max
        bar.progress = current.coerceIn(min, max)
        bar.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        bar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                valTv.text = valueText(progress)
                if (fromUser) onSet(progress)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) { refresh() }
        })
        card.addView(bar)
    }

    private fun fadeCard(act: NovaMainActivity, inner: LinearLayout, refresh: () -> Unit) {
        val card = NovaScreens.v14Card(act, inner)
        NovaScreens.bodyText(act, card, "Fade level", 15f)
        NovaScreens.mutedText(
            act, card,
            "How strong her fades draw: the dim behind the side panel, the softer dim behind the chat menu, and the fade at the top of the chat under her mark. At 100% they draw exactly as they do today; lower makes them lighter."
        )
        val cur = try { NovaStore.settings().optInt(FADE_KEY, 100) } catch (e: Exception) { 100 }
        sliderRow(act, card, "Fade", { "$it%" }, 10, 100, cur, refresh) { setSetting(FADE_KEY, it) }
    }

    private fun fontSizeCard(act: NovaMainActivity, inner: LinearLayout, refresh: () -> Unit) {
        val card = NovaScreens.v14Card(act, inner)
        NovaScreens.bodyText(act, card, "Font size", 15f)
        NovaScreens.mutedText(
            act, card,
            "The size of the words in the chat — hers and yours. At 100% the chat reads exactly as it does today."
        )
        val cur = try { NovaStore.settings().optInt(FONT_KEY, 100) } catch (e: Exception) { 100 }
        sliderRow(act, card, "Chat text", { "$it%" }, 80, 130, cur, refresh) { setSetting(FONT_KEY, it) }
    }

    private fun spacingCard(act: NovaMainActivity, inner: LinearLayout, refresh: () -> Unit) {
        val card = NovaScreens.v14Card(act, inner)
        NovaScreens.bodyText(act, card, "Message spacing", 15f)
        NovaScreens.mutedText(
            act, card,
            "How much air stands between messages in the chat. Regular is today's spacing."
        )
        val cur = try { NovaStore.settings().optString(SPACING_KEY, "regular") } catch (e: Exception) { "regular" }
        optionRow(act, card, "Tight", "Messages sit closer together", cur == "tight") {
            setSetting(SPACING_KEY, "tight"); refresh()
        }
        optionRow(act, card, "Regular", if (cur == "regular") "On now" else "Today's spacing", cur == "regular") {
            setSetting(SPACING_KEY, "regular"); refresh()
        }
        optionRow(act, card, "Roomy", "More air between messages", cur == "roomy") {
            setSetting(SPACING_KEY, "roomy"); refresh()
        }
    }

    private fun roundnessCard(act: NovaMainActivity, inner: LinearLayout, refresh: () -> Unit) {
        val card = NovaScreens.v14Card(act, inner)
        NovaScreens.bodyText(act, card, "Bubble roundness", 15f)
        NovaScreens.mutedText(
            act, card,
            "How round the corners of the message bubbles are. At 100% they are exactly today's corners."
        )
        val cur = try { NovaStore.settings().optInt(ROUND_KEY, 100) } catch (e: Exception) { 100 }
        sliderRow(act, card, "Roundness", { "$it%" }, 20, 200, cur, refresh) { setSetting(ROUND_KEY, it) }
    }

    /** vc217 §FACE-PACKAGE item 4: the Message bubbles
     *  ON/OFF card — the page's own optionRow idiom; the
     *  pick writes the one stored value the message render
     *  reads live (bubblesShown), and the page refreshes so
     *  the rows re-read the stored truth. Default ON. */
    private fun bubblesCard(act: NovaMainActivity, inner: LinearLayout, refresh: () -> Unit) {
        val card = NovaScreens.v14Card(act, inner)
        NovaScreens.bodyText(act, card, "Message bubbles", 15f)
        NovaScreens.mutedText(
            act, card,
            "On, messages wear their bubbles, as they do today. Off, your messages and Nova's read as plain text on the chat — no bubble around them. The name, time and action rows stay where they are."
        )
        val on = bubblesShown()
        optionRow(
            act, card, "On",
            if (on) "On now — messages wear their bubbles" else "Messages wear their bubbles",
            on = on
        ) {
            setSetting(BUBBLES_KEY, "on")
            NovaJournal.logAction("Appearance: Message bubbles on", "done")
            refresh()
        }
        optionRow(
            act, card, "Off",
            if (!on) "On now — plain text, no bubbles" else "Plain text, no bubbles",
            on = !on
        ) {
            setSetting(BUBBLES_KEY, "off")
            NovaJournal.logAction("Appearance: Message bubbles off", "done")
            refresh()
        }
    }
}
