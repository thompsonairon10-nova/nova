package com.nova.agent

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextUtils
import android.text.style.ForegroundColorSpan
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.os.SystemClock
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.ceil

/**
 * NovaStepsView — the ONLY steps/thinking presentation
 * (vc91 / v15.5.4, owner LAW 2026-11-18 22:23 EST — the steps
 * + thinking form, exact way; look of record:
 * thinking-and-steps-preview.html, the final flat version).
 * It replaces the deleted renderer root-and-branch:
 *
 *  - THINKING episodes render at their own positions: open
 *    while she thinks (header only "Thinking" + her real
 *    reasoning as plain text, fast typewriter), finished
 *    with words folds to the slim "Thinking ›" tab,
 *    tappable to reopen (the vc90 table). vc105 (owner
 *    amendment 2026-11-19 19:00–19:10 EST): at the run's
 *    end the folded tab FADES after the steps and the blue
 *    bar and is not built after its window; the record
 *    reopens it whole from the steps header (below).
 *  - ALL step episodes of a block collect into ONE dropdown
 *    placed at the first step's position, FLAT on the chat —
 *    no outer background, border or card. Its header NAMES
 *    EXACTLY WHAT SHE IS DOING — the current step's own
 *    short phrase ([NovaSteps.headerPhraseFor], vc105 amended form;
 *    never a fixed word) — with a small ring spinner only
 *    while a step in the block is running.
 *  - Every step carries its tool's NAME tag and its tell
 *    line; boxes live only on the inside pieces (terminal
 *    block, editor blocks, the blue status bar), in the
 *    preview's VS Code palette. vc105: every finished step
 *    FADES (450 ms hold, then an 800 ms fade whose space
 *    closes), the blue bar fades after the last step, and
 *    the Thinking tab fades last; at rest the thread holds
 *    her answer and the steps header only. The header is
 *    the RECORD'S DOOR: tap it and the whole record returns
 *    (every step, every diff, the Thinking as its folded
 *    tab), tap again and it closes back to clean. The word
 *    "done" and checkmarks appear nowhere in this surface.
 *  - The blue status bar is the files-changed bar and the
 *    DIFF INDEX: tap → every changed file → tap a file →
 *    its full diff in the editor-block style.
 *
 * The model is NovaSteps (unchanged); the ask / secure-tab
 * cards that used to live beside this renderer now live in
 * NovaCards — they are not steps presentation.
 */
object NovaStepsView {

    // vc105: the vc91 header const is DELETED — the header
    // renders NovaSteps.headerPhraseFor(steps), the current step's own
    // deed phrase (see the seams below). The header never
    // carries a fixed word.

    // ---------- the preview's VS Code palette ----------
    // vc93 A4-4: the boxed palette now lives in NovaTheme as
    // the named stay-dark set NovaTheme.VsCode (values
    // byte-identical, dark in both themes per the steps
    // law); this file references that set. The three FLAT
    // inks worn on the chat ground (tell / tool tag / site
    // link) are NOT in the set — they resolve per theme
    // through NovaTheme.vsTell() / vsTool() / vsLink()
    // (vc93 A2-5).

    /** The shipped GitHub mark (res/drawable/ic_github.xml), resolved by name — this build route generates no app R class. */
    @Volatile private var githubMarkId: Int = -1
    fun githubMark(act: NovaMainActivity): Int {
        if (githubMarkId == -1) {
            githubMarkId = act.resources.getIdentifier("ic_github", "drawable", act.packageName)
        }
        return githubMarkId
    }

    // ---------- pure seams: thinking (the vc90 table, verbatim) ----------

    /**
     * The ONE render decision for a SINGLE thinking episode:
     *  - "BODY" — header + her words shown (open episode only,
     *    or a finished episode the owner tapped open);
     *  - "HEADER_ONLY" — the header (and its chevron) only,
     *    while the episode is open: either no words have
     *    arrived yet, or the owner has toggled the body shut;
     *  - "FOLDED" — a FINISHED episode with words folds to
     *    the slim "Thinking ›" tab (the render DECISION;
     *    whether the tab is built at rest is the vc105 block
     *    mode's call — it fades at the run's end and returns
     *    in RECORD, see [NovaSteps.blockMode] / [NovaSteps.thinkingFadePhase]);
     *  - "NONE" — nothing renders: a finished episode with
     *    no words (there is nothing to reopen).
     * [open] = THIS episode is open (she is thinking it now);
     * [hasText] = this episode carries words; [expanded] =
     * effective body visibility, resolved per episode by
     * [thinkingEpisodeExpanded].
     */
    fun thinkingBoxState(open: Boolean, hasText: Boolean, expanded: Boolean): String = when {
        open -> if (hasText && expanded) "BODY" else "HEADER_ONLY"
        !hasText -> "NONE"
        expanded -> "BODY"
        else -> "FOLDED"
    }

    /**
     * The LIVE BOX gate: the open thinking box renders only
     * as the live feed's currently-open episode (live &&
     * open). A FINISHED episode renders as the slim folded
     * tab through [thinkingBoxState]'s FOLDED leg (see
     * [thinkingRenderState]); this predicate keeps its one
     * meaning, whether the live box itself is on screen.
     * Steps are NOT gated by this predicate —
     * [stepRendersInThread] decides whether a step belongs
     * to the block at all, and the vc105 fade seams
     * ([NovaSteps.stepFadePhase] / [NovaSteps.blockMode]) decide whether it
     * renders in this block's current state.
     */
    fun thinkingEpisodeRenders(live: Boolean, open: Boolean): Boolean = live && open

    /**
     * Expansion resolution, PER EPISODE: [toggled] is
     * membership of the episode's own id in the activity's
     * toggle set. An OPEN episode defaults to expanded (her
     * thinking streams in the open) and a tap shuts it; a
     * finished episode's expanded value is exactly its
     * reopen state (toggled membership = the owner tapped
     * its tab open).
     */
    fun thinkingEpisodeExpanded(open: Boolean, toggled: Boolean): Boolean =
        if (open) !toggled else toggled

    /**
     * The render state for one thinking episode:
     *  - an OPEN episode renders only in the live feed (a
     *    settled record never shows a live box): BODY /
     *    HEADER_ONLY through [thinkingBoxState];
     *  - a FINISHED episode with words renders in ANY feed
     *    as the slim "Thinking ›" tab ("FOLDED"), or its
     *    body ("BODY") when the owner has tapped it open;
     *  - a finished episode with no words renders nothing.
     */
    fun thinkingRenderState(live: Boolean, open: Boolean, hasText: Boolean, expanded: Boolean): String =
        if (open && !live) "NONE"
        else thinkingBoxState(open = open, hasText = hasText, expanded = expanded)

    /**
     * vc92 fix 3 (owner screenshots, 2026-11-19): the words
     * a thinking episode renders — its recorded text when
     * that text CARRIES reasoning, "" otherwise. A record
     * whose text is missing, blank, a JSON null or the
     * literal word "null" (an older build's brain leg could
     * persist exactly that) has NO words: it can never fold
     * to a tab, never reopen, and the word "null" never
     * stringifies into the view. The one read both the
     * render-state seam and [thinkingOpen] go through.
     */
    fun thinkingWordsFor(e: JSONObject): String {
        val raw = e.optString("text")
        return if (NovaSteps.thinkingTextCounts(raw)) raw else ""
    }

    /**
     * The kept thinking record's texts (sharpening freeze,
     * 2026-11-22 — OWNER REVERSAL, 17:49 EST: "Listen I want
     * the thinking box out loud"): every thinking episode's
     * words from a turn's episode record, in the order they
     * happened. The record a settled message carries IS the
     * narration — the loop diverts every work round's prose
     * into the thinking episodes — so this reads back the
     * whole of what she thought while she worked. Pure.
     */
    fun thinkingTexts(episodes: JSONArray): List<String> {
        val out = ArrayList<String>()
        for (i in 0 until episodes.length()) {
            val e = episodes.optJSONObject(i) ?: continue
            if (e.optString("kind") != "thinking") continue
            val w = thinkingWordsFor(e)
            if (w.isNotEmpty()) out.add(w)
        }
        return out
    }

    /**
     * THINKING BULLETS (owner, 2026-11-23 13:34 EST — the
     * thinking display made bullet points; AMENDED the same
     * day, 13:37 EST — the display is a SUMMARY in bullet
     * form, not the whole stream bulleted): the bullet glyph
     * of record for one summary item — a plain round bullet,
     * drawn in the same full-strength chat ink as the words
     * it introduces. Pure.
     */
    fun thinkingBulletGlyph(): String = "•"

    /** The display caps of record: three summary bullets
     * stand for a turn's thinking; four is the absolute
     * most, reached only by a long record. */
    fun thinkingSummarySoftCap(): Int = 3
    fun thinkingSummaryHardCap(): Int = 4

    /** One summary bullet is ONE short line: past this many
     * characters a sentence is cut at its last word
     * boundary and closed with an ellipsis. */
    fun thinkingBulletMaxChars(): Int = 120

    /**
     * The candidate lines of a turn's thinking record: the
     * kept thoughts split into sentences (newlines first,
     * then sentence enders), trimmed, empties dropped, and
     * DEDUPED on a normalized key (case folded, whitespace
     * collapsed, trailing ender removed) — streamed thinking
     * repeats itself, and a summary never shows the same
     * move twice. First occurrence wins; the order is the
     * order she thought them. Pure.
     */
    fun thinkingSentences(episodes: JSONArray): List<String> {
        val out = ArrayList<String>()
        val seen = HashSet<String>()
        for (t in thinkingTexts(episodes)) {
            for (line in t.split('\n')) {
                for (piece in line.split(Regex("(?<=[.!?])\\s+"))) {
                    val s = piece.trim()
                    if (s.isEmpty()) continue
                    val key = s.lowercase().replace(Regex("\\s+"), " ").trimEnd('.', '!', '?')
                    if (seen.add(key)) out.add(s)
                }
            }
        }
        return out
    }

    /**
     * The summary bullets a turn's thinking record renders
     * (owner amendment, 2026-11-23 13:37 EST: "its still
     * giving alot of lines i just want the summary of it").
     * Her reasoning is NOT cut — the full record stands in
     * storage and in [thinkingTexts]; only the DISPLAY
     * condenses, here, by the FIRST–SPREAD–LAST rule:
     *  - at most [thinkingSummarySoftCap] candidates: all
     *    of them, as-is — a short stream is never padded;
     *  - 4–9 candidates: three bullets — the first (the
     *    move she opened with), the middle (the key turn
     *    in the road), the last (what she is heading for);
     *  - 10 or more: four bullets — first, one-third,
     *    two-thirds, last; the same spread, one step wider,
     *    and never past [thinkingSummaryHardCap].
     * Each picked sentence is then held to one short line
     * by [thinkingBulletLine]. The stored record is never
     * rewritten: the summary exists only in the built view.
     * Pure.
     */
    fun thinkingBulletItems(episodes: JSONArray): List<String> {
        val c = thinkingSentences(episodes)
        val picked = when {
            c.size <= thinkingSummarySoftCap() -> c
            c.size <= 9 -> listOf(c.first(), c[c.size / 2], c.last())
            else -> listOf(c.first(), c[c.size / 3], c[(2 * c.size) / 3], c.last())
        }
        return picked.map { thinkingBulletLine(it) }
    }

    /** One summary bullet held to one short line: cut at
     * the last word boundary inside the cap, closed with
     * an ellipsis. A sentence inside the cap stands whole.
     * BUILD 67: the identity scrub rides this seam — a
     * bullet never renders an agent/tool identity token
     * (NovaSteps.scrubIdentityInText); the stored record is
     * untouched, the scrub is display-only like the summary
     * itself. Pure. */
    fun thinkingBulletLine(sentence: String): String {
        val scrubbed = NovaSteps.scrubIdentityInText(sentence)
        val max = thinkingBulletMaxChars()
        if (scrubbed.length <= max) return scrubbed
        val cut = scrubbed.substring(0, max)
        val at = cut.lastIndexOf(' ')
        return (if (at > 0) cut.substring(0, at) else cut).trimEnd() + "…"
    }

    /**
     * THINKING-BOX REMOVAL (owner order 2026-11-27 02:58
     * EST: "Now take out the thinking box from the chat
     * messages"): this builder has NO chat call sites from
     * that order on — neither the live list position nor
     * the settled message builds it. It stands as the kept
     * record's machinery (the bullet seams below still read
     * the record whole); the box it built is out of the
     * chat messages, during and after her turn. The form
     * it built, of record:
     *
     * A settled turn's thinking, standing in the chat as
     * part of the turn (the same reversal): the kept
     * record's texts as REGULAR text — and NO label: no
     * header, no caption, no announcement of any kind on
     * the surface (owner, 2026-11-22 18:07 EST: "Don't show
     * thinking out load" — read as: no "thinking out loud"
     * label; the thinking simply appears). It NEVER fades:
     * no hold clock, no fade window, no end sequence
     * retires it. (The vc105 fade machinery that dissolved
     * the old block at settle is not consulted here — his
     * complaint of record was "it disappears fast",
     * 2026-11-22 17:47 EST.) The record itself is the
     * message's own persisted data, so the texts survive
     * restarts exactly as the answer does.
     *
     * FORM AMENDMENT (owner, 2026-11-23 13:34 EST; summary
     * amendment 13:37 EST): the texts render as a SUMMARY
     * BULLET LIST — a small number of summary bullets
     * through [thinkingBulletItems], never the whole
     * stream. Every other term of the form stands: regular
     * full-strength text, no label, never fades, answers
     * untouched.
     */
    fun thinkingRecordView(
        act: NovaMainActivity,
        episodes: JSONArray
    ): View {
        val col = LinearLayout(act)
        col.orientation = LinearLayout.VERTICAL
        for (t in thinkingBulletItems(episodes)) {
            // THINKING BULLETS (owner, 2026-11-23 13:34
            // EST; summary amendment 13:37 EST): each
            // SUMMARY item renders as ONE bullet — the
            // bullet glyph in the same full-strength ink,
            // then the line beside it in a weighted column,
            // so a long line wraps under its own words (a
            // hanging indent), never under the bullet. Live
            // and settled alike: the live position and the
            // settled record both build through this one
            // function, so the summary she streams is the
            // summary that stays.
            val row = LinearLayout(act)
            row.orientation = LinearLayout.HORIZONTAL
            val bullet = NovaUi.text(act, thinkingBulletGlyph(), 16f, NovaTheme.chatInk())
            bullet.setPadding(NovaUi.dp(act, 2), NovaUi.dp(act, 2), NovaUi.dp(act, 6), NovaUi.dp(act, 6))
            row.addView(bullet)
            // OWNER STYLING WORD (2026-11-22 18:03 EST):
            // the thinking renders in REGULAR text —
            // full-strength colour, normal style, the same
            // readability as an ordinary message. Not
            // muted, not dimmed, not italic-faded, not
            // greyed — while it streams and after it
            // settles alike.
            val tv = NovaUi.text(act, t, 16f, NovaTheme.chatInk())
            tv.setLineSpacing(0f, 1.5f)
            tv.setPadding(0, NovaUi.dp(act, 2), NovaUi.dp(act, 2), NovaUi.dp(act, 6))
            row.addView(
                tv,
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            )
            col.addView(row)
        }
        return col
    }

    /**
     * The episode-level form: [expandedKeys] is the activity's
     * toggle set; effective expanded resolves through
     * [thinkingEpisodeExpanded].
     */
    fun thinkingRenderState(e: JSONObject, live: Boolean, expandedKeys: Set<String>): String {
        val expanded = thinkingEpisodeExpanded(
            e.optBoolean("open", false), expandedKeys.contains(e.optString("id"))
        )
        return thinkingRenderState(
            live, e.optBoolean("open", false),
            thinkingWordsFor(e).isNotEmpty(), expanded
        )
    }

    // ---------- pure seams: steps ----------

    /**
     * Whether a step episode renders in the thread at all.
     * A "brain" step is the REMOVED per-answer disclosure
     * line (model name / phase line) — it never renders,
     * from any source, and no model name may ever appear.
     * vc92 fix 1 (owner screenshots, 2026-11-19): the
     * planner/model step is removed from thread rendering
     * ENTIRELY — the deciding dispatch emitted its step with
     * type "model" (icon "brain"), which slipped past the
     * brain-only exclusion and rendered per turn wearing the
     * MODEL tag. Both spellings of the planner/model step
     * are excluded here, at the render gate, so no emitted
     * or persisted planner/model step — deciding, answering,
     * local-brain or router — can render in the thread from
     * any source. Every other step type renders.
     */
    fun stepRendersInThread(type: String): Boolean = type != "brain" && type != "model"

    /**
     * Whether a step row wears an icon at all. A brain/model
     * step is a status step, not a tool step — it wears NO
     * icon. Every other type shows its icon. (This gate is
     * the THREAD row's; the under-logo pill resolves its
     * icon through stepIconResFor instead, where the
     * thinking step wears ic_step_think on the owner's
     * 2026-11-26 18:06 EST order — see stepIconRes.)
     */
    fun stepShowsIcon(type: String, icon: String): Boolean = type != "brain" && type != "model"

    /**
     * The step row's title read — a persisted episode from
     * an older build may already carry the literal title
     * "null" (or a blank) in the record, so the renderer
     * applies the same word NovaSteps stamps at construction
     * ([NovaSteps.cleanStepTitle]): "null"/blank reads as
     * "Working", every real title passes through untouched.
     */
    fun stepDisplayTitle(raw: String): String = NovaSteps.scrubStepTitle(raw)

    /**
     * The icon resource a step row actually wears — the
     * step's icon name first, then its TYPE name, then the
     * "generic" placeholder's per-type home (a voice note's
     * tool is the mic, an option pick is a tap, any other
     * generic step falls back to the wrench rather than to
     * no icon at all). A genuinely unmapped non-generic name
     * still returns null here, so the row's emoji-glyph
     * fallback keeps working exactly as before.
     */
    fun stepIconResFor(type: String, icon: String): String? {
        stepIconRes(icon)?.let { return it }
        if (icon != type) stepIconRes(type)?.let { return it }
        if (icon == "generic") {
            return when (type) {
                "voicenote" -> "ic_line_mic"
                "option" -> "ic_step_tap"
                else -> "ic_step_wrench"
            }
        }
        return null
    }

    private fun stepIconRes(iconName: String): String? = when (iconName) {
        "folder" -> "ic_step_folder"
        "file", "code" -> "ic_step_file"
        "book" -> "ic_step_book"
        "terminal", "shell", "keyboard", "typeText" -> "ic_step_terminal"
        "package", "build" -> "ic_step_package"
        "photo", "image" -> "ic_step_image"
        "mail" -> "ic_step_mail"
        "download" -> "ic_step_download"
        "upload" -> "ic_step_upload"
        "monitor", "screen" -> "ic_step_monitor"
        "search", "web" -> "ic_step_search"
        "clock", "wait", "job" -> "ic_step_clock"
        "wrench", "tool", "automation" -> "ic_step_wrench"
        "shield", "gate", "lock" -> "ic_step_shield"
        "link", "pc" -> "ic_step_link"
        "phone" -> "ic_step_phone"
        "tap", "clickText" -> "ic_step_tap"
        "swipe" -> "ic_step_swipe"
        "eye", "readScreen" -> "ic_step_eye"
        "apps", "openApp" -> "ic_step_grid"
        "call" -> "ic_line_phone"
        "calendar" -> "ic_step_calendar"
        "location", "pin" -> "ic_step_pin"
        "video" -> "ic_step_video"
        "edit", "write" -> "ic_line_pencil"
        // THINKING ICON (owner order, 2026-11-26 18:06 EST —
        // "The thinking needs a icon where it shows up top
        // underneath the logo"): "brain"/"model" resolve to
        // the thought mark, ic_step_think. The seam's zone
        // caller (the under-logo pill's runningIcon read in
        // NovaMainActivity) is the surface that wears it:
        // in the THREAD a brain/model step still renders
        // nothing at all (stepRendersInThread) and its badge
        // still shows no icon (stepShowsIcon) — both gates
        // stand untouched, so the icon lands in the pill and
        // nowhere else. "flash"/"flashlight" still map to NO
        // drawable (never the retired star): they fall to
        // null like any unmapped name — stepIconResFor then
        // tries the step's TYPE.
        "brain", "model" -> "ic_step_think"
        else -> null
    }

    /**
     * The tool's NAME as shown on the step tag — every tool
     * she uses gets its own step with its name on it
     * (TERMINAL, WEB SEARCH, READ, DOWNLOAD, EDIT, MEMORY,
     * PACKAGE, and every other tool she has). Resolved over
     * BOTH the step's type and its icon (emitters mix the
     * two: a folder read is type "tool" / icon "folder"; a
     * reminder is type "reminder" / icon "clock" and reads
     * REMINDER, not WAIT). Never returns empty: an unmapped
     * pair falls back to the uppercased type (or icon), and
     * a blank pair to "TOOL".
     */
    fun toolNameFor(type: String, icon: String): String {
        val t = type.lowercase()
        val i = icon.lowercase()
        fun has(vararg keys: String): Boolean = keys.any { it == t || it == i }
        return when {
            has("reminder") -> "REMINDER"
            // vc118-B (Track C0): the seven connector tools'
            // labels, keyed on the tool name itself.
            has("github") -> "GitHub"
            has("plaid") -> "Plaid"
            has("spotify") -> "Spotify"
            has("dropbox") -> "Dropbox"
            has("zoom") -> "Zoom"
            has("instagram") -> "Instagram"
            has("facebook") -> "Facebook"
            // vc211 §J: the marketing tool's step label is
            // OUT with the tool (RP-211-8).
            // SISTER SET Lane B (2026-11-29): her MCP
            // client's and marketplace search's labels,
            // keyed on the tool name itself (the connector
            // precedent above) — additive only.
            has("call_mcp_tool") -> "MCP TOOL"
            has("read_resource") -> "MCP READ"
            has("list_resources") -> "MCP LIST"
            has("search_marketplace") -> "MARKETPLACE"
            has("voicenote") -> "VOICE NOTE"
            has("terminal", "shell", "keyboard", "typeText") -> "TERMINAL"
            // vc92 Lane F (audit P-3): the web_fetch tool's
            // label, added beside the standing WEB SEARCH —
            // additive only; every existing mapping stands.
            has("fetch", "webfetch", "web_fetch") -> "WEB FETCH"
            has("search", "web") -> "WEB SEARCH"
            has("download") -> "DOWNLOAD"
            has("upload") -> "UPLOAD"
            has("edit", "write", "code") -> "EDIT"
            has("memory", "save") -> "MEMORY"
            has("package", "build") -> "PACKAGE"
            has("folder", "book", "file", "read") -> "READ"
            has("photo", "image") -> "PHOTO"
            has("mail") -> "MAIL"
            has("call") -> "CALL"
            has("phone") -> "PHONE"
            has("tap", "clickText") -> "TAP"
            has("swipe") -> "SWIPE"
            has("eye", "readScreen") -> "VIEW"
            has("apps", "openApp") -> "APPS"
            has("calendar") -> "CALENDAR"
            has("location", "pin") -> "LOCATION"
            has("video") -> "VIDEO"
            has("shield", "gate", "lock") -> "SHIELD"
            has("monitor", "screen") -> "SCREEN"
            has("link") -> "LINK"
            has("pc") -> "PC"
            has("automation") -> "AUTOMATION"
            has("flash", "flashlight") -> "FLASHLIGHT"
            has("clock", "wait") -> "WAIT"
            has("option") -> "OPTION"
            // vc92 fix 1: there is NO model tag — a
            // brain/model pair names no tool, and its steps
            // never render in the thread at all
            // (stepRendersInThread). The pair falls to the
            // generic TOOL name so the never-empty rule
            // stands without resurrecting the tag.
            has("wrench", "tool", "brain", "model") -> "TOOL"
            has("step") -> "STEP"
            else -> {
                val raw = type.ifBlank { icon }.trim()
                if (raw.isEmpty()) {
                    "TOOL"
                } else {
                    raw.uppercase()
                        .replace(Regex("[^A-Z0-9 ]"), " ")
                        .replace(Regex("\\s+"), " ")
                        .trim()
                        .ifEmpty { "TOOL" }
                }
            }
        }
    }

    /** Her one plain sentence for this step, as persisted on it ("" when none was wired).
     *  vc92 Lane B2 (audit E-1 kin): read through NovaSteps.cleanStepText — a record
     *  carrying a JSON null (or the literal "null") in tell renders as no tell, never
     *  as the word "null". The detail and target reads in the row renderer below go
     *  through the same seam, as do the target reads feeding file names. */
    fun stepTell(s: JSONObject): String = NovaSteps.cleanStepText(s.optString("tell"))

    // ---------- vc105 amended form (fade + door): the seams live in the MODEL ----------
    // Reconciliation (vc105 Phase 2): the pure fade/door seams
    // — STEP_FADE_HOLD_MS / FADE_MS, stepDoing, headerStepFor,
    // headerPhraseFor, stepFadePhase, fadeProgress,
    // BlockSequence / blockSequence, thinkingFadePhase,
    // blockMode, fadePending — are defined ONCE, in NovaSteps
    // (the model); this view consumes them as NovaSteps.<name>
    // and defines no copies. The renderer reads
    // System.currentTimeMillis() once per episodesView build
    // and passes nowMs down; fixtures call the model seams
    // with synthetic clocks. Model fields consumed
    // (NovaSteps, Track B §0.1/§2.5): each step JSON may carry
    // "doing" (its short deed phrase) and "settledTs" (its
    // settle instant); each settled message may carry
    // "runSettledTs".

    /** The coined header phrase for a settled thinking-only block's door (Track B §1.7b/§4.6). */
    const val THINKING_ONLY_PHRASE = "Answering"

    // ---------- pure seams: dependency bars ----------

    /** One dependency-install bar: the package name, its fill, and its state text (never the word "done"). */
    data class DepBar(val name: String, val pct: Int, val stateText: String)

    private val DEP_DOWNLOADING = Regex("""downloading\s+(\d+)%""")
    private val DEP_SIZE = Regex("""^\d+(\.\d+)?\s*(B|KB|MB|GB)$""", RegexOption.IGNORE_CASE)
    private val DEP_DONE_WORD = Regex("""\bdone\b""")

    /**
     * Parse a terminal line into a dependency bar, or null
     * when the line has no dep shape. Segments split on
     * " · ": the first segment is the package name.
     *  - a segment matching "downloading N%" → pct N, and
     *    the state text is the remaining segments joined,
     *    with any "done" word removed (e.g. the line
     *    "appcompat · downloading 62% · 1.2 MB" reads
     *    stateText "downloading 62% · 1.2 MB");
     *  - a segment exactly "queued" → pct 0, "queued";
     *  - a segment exactly "done", or a lone size segment
     *    ("1.4 MB") as the only state → pct 100, the state
     *    text the size segment (or "" when there is none).
     * The word "done" NEVER appears in a state text. A
     * single-segment line (no " · ") is never a dep line.
     */
    fun depBarFor(line: String): DepBar? {
        if (!line.contains(" · ")) return null
        val segments = line.split(" · ").map { it.trim() }
        if (segments.size < 2) return null
        val name = segments[0]
        for (seg in segments) {
            val m = DEP_DOWNLOADING.find(seg) ?: continue
            val pct = m.groupValues[1].toIntOrNull() ?: continue
            val rest = segments.drop(1)
                .map { it.replace(DEP_DONE_WORD, "").replace(Regex("\\s+"), " ").trim() }
                .filter { it.isNotEmpty() }
            return DepBar(name, pct.coerceIn(0, 100), rest.joinToString(" · "))
        }
        if (segments.any { it == "queued" }) return DepBar(name, 0, "queued")
        val sizeSeg = segments.drop(1).firstOrNull { DEP_SIZE.matches(it) }
        if (segments.any { it == "done" }) return DepBar(name, 100, sizeSeg ?: "")
        if (sizeSeg != null && segments.size == 2) return DepBar(name, 100, sizeSeg)
        return null
    }

    // ---------- pure seams: editor rows / files bar ----------

    /** One editor line: its gutter number, its kind ("add" | "del" | "ctx"), and its text (prefix stripped). */
    data class EditorRow(val num: Int, val kind: String, val text: String)

    /**
     * Number a step's diff for the editor block. Entries are
     * prefixed "+ ", "- " or "  ": context and add lines
     * take the next NEW-file line number, del lines take
     * the OLD-file number; both counters start at 1 (ctx
     * increments both, add the new counter only, del the
     * old counter only). [EditorRow.text] is the line
     * without its 2-char prefix.
     */
    fun editorRows(diff: JSONArray): List<EditorRow> {
        val out = ArrayList<EditorRow>()
        var newLine = 1
        var oldLine = 1
        for (idx in 0 until diff.length()) {
            val raw = diff.optString(idx)
            when {
                raw.startsWith("+ ") -> {
                    out.add(EditorRow(newLine, "add", raw.substring(2)))
                    newLine++
                }
                raw.startsWith("- ") -> {
                    out.add(EditorRow(oldLine, "del", raw.substring(2)))
                    oldLine++
                }
                raw.startsWith("  ") -> {
                    out.add(EditorRow(newLine, "ctx", raw.substring(2)))
                    newLine++
                    oldLine++
                }
                raw.startsWith("+") -> {
                    out.add(EditorRow(newLine, "add", raw.substring(1)))
                    newLine++
                }
                raw.startsWith("-") -> {
                    out.add(EditorRow(oldLine, "del", raw.substring(1)))
                    oldLine++
                }
                else -> {
                    out.add(EditorRow(newLine, "ctx", raw))
                    newLine++
                    oldLine++
                }
            }
        }
        return out
    }

    /** The status bar's files-changed line: "1 file changed +A −D" / "N files changed +A −D" (minus is U+2212). */
    fun filesBarText(files: Int, adds: Int, dels: Int): String =
        if (files == 1) "1 file changed +$adds −$dels"
        else "$files files changed +$adds −$dels"

    /**
     * Files/adds/dels summed over the episodes carrying
     * adds/dels — the same rule as NovaSteps.liveFilesSummary,
     * over a persisted episode array. vc93 A2-9: deduped by
     * cleaned target — repeated edits to one file count as
     * ONE file, with adds/dels summed across that file's
     * episodes; an episode with an empty target counts once
     * each, as before.
     */
    fun filesSummaryFor(episodes: JSONArray): Triple<Int, Int, Int> {
        var files = 0
        var adds = 0
        var dels = 0
        val seen = HashSet<String>()
        for (idx in 0 until episodes.length()) {
            val e = episodes.optJSONObject(idx) ?: continue
            if (e.has("adds") || e.has("dels")) {
                val key = NovaSteps.cleanStepText(e.optString("target"))
                if (key.isEmpty() || seen.add(key)) files++
                adds += e.optInt("adds", 0)
                dels += e.optInt("dels", 0)
            }
        }
        return Triple(files, adds, dels)
    }

    /**
     * A file's type badge: extension → (badge letters,
     * colour key). kt/kts → ("K", "kotlin"), md → ("MD",
     * "md"), apk → ("APK", "apk"), json → ("JSON", "json"),
     * xml → ("XML", "xml"), txt → ("TXT", "txt"), zip →
     * ("ZIP", "zip"); anything else → null (the step wears
     * its line icon instead).
     */
    fun fileBadgeFor(fileName: String): Pair<String, String>? {
        val dot = fileName.lastIndexOf('.')
        if (dot < 0 || dot == fileName.length - 1) return null
        return when (fileName.substring(dot + 1).lowercase()) {
            "kt", "kts" -> "K" to "kotlin"
            "md" -> "MD" to "md"
            "apk" -> "APK" to "apk"
            "json" -> "JSON" to "json"
            "xml" -> "XML" to "xml"
            "txt" -> "TXT" to "txt"
            "zip" -> "ZIP" to "zip"
            else -> null
        }
    }

    private fun badgeColor(colourKey: String): Int = when (colourKey) {
        "kotlin" -> NovaTheme.VsCode.BADGE_KOTLIN
        "md" -> NovaTheme.VsCode.BADGE_MD
        "apk" -> NovaTheme.VsCode.BADGE_APK
        else -> NovaTheme.VsCode.SQUARE_BG
    }

    private fun fileNameOf(path: String): String =
        path.substringAfterLast('/').substringAfterLast('\\')

    /** The display name of a named search site (the step's `site` field): github → "GitHub", and its kin. */
    private fun siteDisplayName(site: String): String = when (site.lowercase()) {
        "github" -> "GitHub"
        "google" -> "Google"
        "youtube" -> "YouTube"
        "stackoverflow" -> "Stack Overflow"
        "wikipedia" -> "Wikipedia"
        "duckduckgo" -> "DuckDuckGo"
        "bing" -> "Bing"
        else -> if (site.isEmpty()) site else site.substring(0, 1).uppercase() + site.substring(1)
    }

    // ---------- views ----------

    /**
     * vc92 fix 2 (owner screenshots, 2026-11-19): the width
     * spec of the episodes column and of the thinking body —
     * MATCH_PARENT, so the thinking text takes the FULL
     * thread width and wraps normally. Before this fix the
     * column carried no layout params and the body was added
     * with the WRAP_CONTENT default: its width was whatever
     * the measure pass happened to leave it, not the thread
     * width by construction. Pure values (the
     * ViewGroup.LayoutParams constants), so the fixture
     * shares them.
     */
    fun episodesColumnWidthSpec(): Int = ViewGroup.LayoutParams.MATCH_PARENT
    fun thinkingBodyWidthSpec(): Int = ViewGroup.LayoutParams.MATCH_PARENT

    /**
     * The in-thread episode feed: episodes in the order they
     * happened, inside the chat itself. Thinking episodes
     * render at their OWN positions (open box while she
     * thinks; the slim folded tab once finished with words);
     * ALL step episodes of the block collect into ONE
     * dropdown placed at the first step's position (brain
     * steps excluded via [stepRendersInThread]). The
     * dropdown's key is its first step's id.
     *
     * vc105 (amended form): the block renders through the
     * [NovaSteps.blockMode] door state machine. LIVE / LIVE_ORPHAN
     * (the live feed) keep the vc91 fold through
     * [foldedDropdowns] / [onToggleDropdown]; settled blocks
     * play their end sequence in TRANSITIONAL, rest CLEAN
     * (header only) and reopen RECORD through [recordOpenKeys]
     * / [onToggleRecord], keyed by the same first-step id.
     * A settled block with a word-carrying thinking episode
     * and NO renderable step gets the door header too
     * (Track B §4.6), keyed by the thinking episode's id.
     * [runSettledTs] is the settled message's own settle
     * instant (0 for the live feed, notes and older records);
     * [settled] marks the settled feeds.
     */
    fun episodesView(
        act: NovaMainActivity,
        episodes: JSONArray,
        live: Boolean,
        expandedKeys: Set<String>,
        onToggle: (String) -> Unit,
        foldedDropdowns: Set<String>,
        onToggleDropdown: (String) -> Unit,
        recordOpenKeys: Set<String> = emptySet(),
        onToggleRecord: (String) -> Unit = {},
        runSettledTs: Long = 0L,
        settled: Boolean = false
    ): View {
        val nowMs = System.currentTimeMillis()
        val col = LinearLayout(act)
        col.orientation = LinearLayout.VERTICAL
        // vc92 fix 2: the column spans the thread's full
        // width by construction (see episodesColumnWidthSpec).
        col.layoutParams = LinearLayout.LayoutParams(
            episodesColumnWidthSpec(), LinearLayout.LayoutParams.WRAP_CONTENT
        )
        // vc132 (owner display rules, 2026-11-20 20:44–20:46
        // EST): steps render whenever she works. The Thinking
        // display is removed entire: thinking
        // episodes are never collected and never built here
        // (their data stays in the record as the narration
        // sink — tool-round prose is diverted into them so it
        // never pollutes an answer; only the display is gone).
        val steps = ArrayList<JSONObject>()
        var firstThinkingWithWords: JSONObject? = null
        for (i in 0 until episodes.length()) {
            val e = episodes.optJSONObject(i) ?: continue
            if (e.optString("kind") == "step" && stepRendersInThread(e.optString("type"))) {
                steps.add(e)
            }
            // vc132: no thinking collection — see the note above.
        }
        val seq = NovaSteps.blockSequence(episodes, runSettledTs)
        // The block's door key: the first renderable step's
        // id (the existing keying, shared with the live fold).
        // (Before vc132 a thinking-only block keyed on its
        // thinking episode; thinking-only blocks now build
        // nothing and need no key.)
        val blockKey = when {
            steps.isNotEmpty() -> steps.first().optString("id")
            firstThinkingWithWords != null -> firstThinkingWithWords!!.optString("id")
            else -> ""
        }
        val mode = NovaSteps.blockMode(
            live, settled,
            blockKey.isNotEmpty() && recordOpenKeys.contains(blockKey),
            runSettledTs, seq.thinkingGoneAt, nowMs
        )
        val thinkingOnlyDoor = settled && !live && steps.isEmpty() && firstThinkingWithWords != null
        var dropdownAdded = false
        var doorAdded = false
        for (i in 0 until episodes.length()) {
            val e = episodes.optJSONObject(i) ?: continue
            when (e.optString("kind")) {
                "thinking" -> {
                    // vc132: the Thinking display is removed
                    // entire (owner, 2026-11-20 20:46 EST) —
                    // a thinking episode is never built here.
                    // The episode stays in the record as data
                    // (the narration sink); the
                    // LIVE / RECORD / TRANSITIONAL thinking
                    // legs and the thinking-only door that
                    // stood here are removed with the display.
                    Unit
                }
                "step" -> {
                    if (!dropdownAdded && steps.isNotEmpty() &&
                        stepRendersInThread(e.optString("type"))
                    ) {
                        col.addView(
                            dropdownView(
                                act, episodes, steps, foldedDropdowns, onToggleDropdown,
                                mode, nowMs, seq, onToggleRecord
                            )
                        )
                        dropdownAdded = true
                    }
                }
            }
        }
        return col
    }

    /**
     * The block header's ONE construction (Track B §4.1/§4.6):
     * flat on the chat, at least 44dp tall, the braille
     * spinner only while [anyRunning] (vc215 §ICON — it was
     * the ring until this build), the phrase in the header's
     * standing all-caps styling, and the chevron following
     * the visible state (down when the block stands open,
     * right when it rests shut). Used by the steps dropdown
     * and by the thinking-only door alike.
     */
    private fun doorHeaderView(
        act: NovaMainActivity,
        phrase: String,
        anyRunning: Boolean,
        chevronDown: Boolean,
        onTap: () -> Unit
    ): View {
        val t = act.theme
        val header = LinearLayout(act)
        header.orientation = LinearLayout.HORIZONTAL
        header.gravity = Gravity.CENTER_VERTICAL
        header.setPadding(NovaUi.dp(act, 2), NovaUi.dp(act, 9), NovaUi.dp(act, 2), NovaUi.dp(act, 9))
        // vc93 A2-6 (coordinator touch ruling): the dropdown
        // header's hit area is at least 44dp tall; glyphs unchanged.
        header.minimumHeight = NovaUi.dp(act, 44)
        if (anyRunning) {
            // vc215 §ICON: the braille spinner — the ONE
            // working icon — stands where the ring stood.
            header.addView(
                BrailleSpinnerView(act),
                LinearLayout.LayoutParams(NovaUi.dp(act, 13), NovaUi.dp(act, 13))
            )
        }
        val title = NovaUi.text(act, phrase, 12f, t.text)
        title.isAllCaps = true
        title.letterSpacing = 0.12f
        val titleLp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        if (anyRunning) titleLp.leftMargin = NovaUi.dp(act, 9)
        header.addView(title, titleLp)
        val chevron: View = (if (!chevronDown) {
            NovaUi.lineIcon(act, "ic_line_chevron_right", 14, t.faint)
                ?: NovaUi.text(act, "▸", 16f, t.faint)
        } else {
            NovaUi.lineIcon(act, "ic_line_chevron_down", 14, t.faint)
                ?: NovaUi.text(act, "▾", 16f, t.faint)
        })
        header.addView(chevron)
        header.setOnClickListener { onTap() }
        // Defect-fix lane, Track 5 §3 (2026-11-22): pressClean — the header is background-less, so the focus highlight was its only phantom pressed channel.
        NovaUi.pressClean(header)
        return header
    }

    /**
     * The steps dropdown: FLAT on the chat — no outer
     * background, border or card around the whole thing.
     * vc105 (amended form): the header NAMES what she is
     * doing ([NovaSteps.headerPhraseFor] over the block's steps; the
     * spinner rides only while any step runs) and the header
     * is the record's door — in the LIVE modes its tap folds /
     * unfolds through [onToggleDropdown] exactly as vc91 had
     * it; in the settled modes its tap opens / closes the
     * record through [onToggleRecord]. CLEAN builds the
     * header only; TRANSITIONAL plays the per-step fades and
     * the blue bar's fade from the persisted stamps; RECORD
     * builds every step bare through the existing builders,
     * fade bypassed. Boxes stay on the inside pieces only:
     * each step's terminal block, its editor blocks, and the
     * blue status bar at the bottom. The live zone builds
     * exactly one step — the one she is on
     * ([NovaSteps.liveStepIndex]); superseded steps are not
     * built live and live complete in the record behind the
     * door.
     */
    private fun dropdownView(
        act: NovaMainActivity,
        episodes: JSONArray,
        steps: List<JSONObject>,
        foldedDropdowns: Set<String>,
        onToggleDropdown: (String) -> Unit,
        mode: String,
        nowMs: Long,
        seq: NovaSteps.BlockSequence,
        onToggleRecord: (String) -> Unit
    ): View {
        val key = steps.first().optString("id")
        val liveMode = mode == "LIVE" || mode == "LIVE_ORPHAN"
        // OWNER SETTLEMENT — STEPS FORM CORRECTED (2026-11-21
        // 19:35–19:41 EST, over his own phone screenshots and
        // the Nov-19 fade preview, his 👍): INSIDE THE CHAT
        // the steps render in the vc105 FADE FORM — the
        // shipped form below, standing exactly as built: the
        // headline naming what she wants to do (caps, blue
        // ring, record-door chevron), every tool its own step
        // with its name + one plain sentence + full direct
        // paths, edit steps showing the diff live in the coder
        // style, steps fading one by one as they finish with
        // their space closing, edit steps fading down to the
        // diff that stays, the blue files-changed bar as the
        // diff index, the model line under the steps. The
        // "Nova is working" single-line form settled at 18:41
        // EST is SUPERSEDED and is not built; the conflict it
        // raised is resolved by his word — BOTH surfaces
        // stand: the under-logo doing-line (NovaMainActivity's
        // under-logo zone and its pure seam) AND the detailed in-chat steps.
        // OWNER RIDER 2 (2026-11-22 04:20–04:24 EST, at the
        // tab build's freeze) SUPERSEDES that settlement
        // wherever they conflict: the detailed blocks this
        // builder renders are OUT of the chat message flow
        // entire (NovaMainActivity no longer calls
        // episodesView anywhere in the transcript), the chat
        // shows only the "Nova is working" line while she
        // works, and the under-logo line stands untouched.
        // This builder and the whole NovaStepsView /
        // NovaSteps machinery stand as her internal record —
        // the loop's episodes and the record door — simply
        // never rendered into the chat messages.
        // There is deliberately NO live-mode early return:
        // the live modes build the one step she is on, below.
        val folded = liveMode && foldedDropdowns.contains(key)
        val anyRunning = steps.any { it.optString("state") == "running" }
        val wrap = LinearLayout(act)
        wrap.orientation = LinearLayout.VERTICAL
        val chevronDown = when (mode) {
            "RECORD", "TRANSITIONAL" -> true
            "CLEAN" -> false
            else -> !folded
        }
        wrap.addView(
            doorHeaderView(act, NovaSteps.headerPhraseFor(steps), anyRunning, chevronDown) {
                if (liveMode) onToggleDropdown(key) else onToggleRecord(key)
            }
        )
        if (mode == "CLEAN" || folded) return wrap
        val gateLive = mode == "LIVE" || mode == "LIVE_ORPHAN" || mode == "TRANSITIONAL"
        val liveIdx = if (gateLive) NovaSteps.liveStepIndex(steps, nowMs) else -1
        for ((idx, s) in steps.withIndex()) {
            if (mode == "RECORD") {
                wrap.addView(stepRowView(act, s))
                continue
            }
            if (gateLive && idx != liveIdx) continue
            val settledTs = s.optLong("settledTs")
            when (NovaSteps.stepFadePhase(s.optString("state"), settledTs, nowMs)) {
                "GONE" -> Unit // not built — its space is closed
                "FADING" -> {
                    val scale = 1f - NovaSteps.fadeProgress(settledTs + NovaSteps.STEP_FADE_HOLD_MS, nowMs)
                    val host = FadeHost(act, scale)
                    host.alpha = scale
                    host.addView(
                        stepRowView(act, s),
                        FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.WRAP_CONTENT
                        )
                    )
                    wrap.addView(
                        host,
                        LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                    )
                }
                else -> wrap.addView(stepRowView(act, s)) // VISIBLE / HOLD: bare, full strength
            }
        }
        val summary = filesSummaryFor(episodes)
        if (summary.first > 0) {
            val bar = statusBarView(act, episodes, summary.first, summary.second, summary.third)
            when {
                mode == "RECORD" -> wrap.addView(bar)
                anyRunning -> wrap.addView(bar)
                nowMs < seq.lastStepGoneAt -> wrap.addView(bar)
                nowMs < seq.barGoneAt -> {
                    // The bar's fade (Track B §2.5/§2.7b): opacity
                    // AND height collapse through the same
                    // FadeHost, its 10dp top margin scaled onto
                    // the host — an opacity-only fade would snap
                    // the already-visible answer up at the end.
                    val scale = 1f - NovaSteps.fadeProgress(seq.lastStepGoneAt, nowMs)
                    val origTop = (bar.layoutParams as? ViewGroup.MarginLayoutParams)?.topMargin
                        ?: NovaUi.dp(act, 10)
                    (bar.layoutParams as? ViewGroup.MarginLayoutParams)?.let { mlp ->
                        mlp.topMargin = 0
                        bar.layoutParams = mlp
                    }
                    val host = FadeHost(act, scale)
                    host.alpha = scale
                    host.addView(
                        bar,
                        FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.WRAP_CONTENT
                        )
                    )
                    val hostLp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    hostLp.topMargin = (origTop * scale).toInt()
                    wrap.addView(host, hostLp)
                }
                // else: the bar is gone — not built.
            }
        }
        return wrap
    }

    /**
     * One step row: flat, with NO divider under it (vc94
     * Order 6 — the steps read as one continuous list).
     * A 22dp rounded-square icon badge (a coloured file
     * badge when the step's target names such a file, else
     * the step's line icon — the GitHub mark for github site
     * steps — inside the dark editor square), the title, the
     * tool-name tag at the right, a small ring spinner on
     * the RUNNING step only (no blink dot, no checkmarks —
     * finished steps just go muted), the tell line under
     * the title, then the sub lines in monospace muted:
     * the detail (command/query — full, wrapped, never
     * ellipsised), the target's full path, the sites, and
     * the documents. A tap opens the step's full detail
     * sheet (NovaMainActivity.showStepDetail).
     */
    private fun stepRowView(act: NovaMainActivity, s: JSONObject): View {
        val t = act.theme
        val type = s.optString("type")
        val state = s.optString("state", "done")
        val iconName = s.optString("icon", type).ifEmpty { type }
        val wrap = LinearLayout(act)
        wrap.orientation = LinearLayout.VERTICAL
        wrap.setPadding(NovaUi.dp(act, 2), NovaUi.dp(act, 10), NovaUi.dp(act, 2), NovaUi.dp(act, 10))
        val row = LinearLayout(act)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.TOP
        row.addView(
            stepBadgeView(act, s, type, iconName),
            LinearLayout.LayoutParams(NovaUi.dp(act, 22), NovaUi.dp(act, 22))
        )
        val texts = LinearLayout(act)
        texts.orientation = LinearLayout.VERTICAL
        val textsLp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        textsLp.leftMargin = NovaUi.dp(act, 10)
        val titleRow = LinearLayout(act)
        titleRow.orientation = LinearLayout.HORIZONTAL
        titleRow.gravity = Gravity.CENTER_VERTICAL
        val titleColor = if (state == "done") t.muted else t.text
        titleRow.addView(
            NovaUi.text(act, stepDisplayTitle(s.optString("title")), 13.5f, titleColor, bold = state == "running"),
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )
        if (state == "running") {
            val ringLp = LinearLayout.LayoutParams(NovaUi.dp(act, 11), NovaUi.dp(act, 11))
            ringLp.leftMargin = NovaUi.dp(act, 8)
            // vc215 §ICON: the braille spinner, not the ring.
            titleRow.addView(BrailleSpinnerView(act), ringLp)
        }
        // BUILD 67: the tool-name tag that stood here (a
        // monospace chip naming the dispatched tool —
        // "TERMINAL", "WEB SEARCH") is REMOVED: the owner's
        // report of 2026-11-24 00:04 EST ("why its always
        // showing the agent name in the steps all the time")
        // — a step row speaks her doing-words (the title and
        // the tell), never the identity of what was
        // dispatched. toolNameFor itself stands for the
        // badge's glyph fallback, which renders a letter,
        // not a name.
        texts.addView(titleRow)
        val tell = stepTell(s)
        if (tell.isNotEmpty()) {
            val tv = NovaUi.text(act, tell, 13f, NovaTheme.vsTell())
            tv.setPadding(0, NovaUi.dp(act, 2), 0, 0)
            texts.addView(tv)
        }
        val detail = NovaSteps.cleanStepText(s.optString("detail"))
        if (detail.isNotEmpty()) {
            val dv = NovaUi.text(act, detail, 11.5f, if (state == "fail") t.danger else t.muted)
            dv.typeface = Typeface.MONOSPACE
            dv.setSingleLine(false)
            dv.setPadding(0, NovaUi.dp(act, 2), 0, 0)
            texts.addView(dv)
        }
        val target = NovaSteps.cleanStepText(s.optString("target"))
        if (target.isNotEmpty()) {
            val pv = NovaUi.text(act, target, 11.5f, t.muted)
            pv.typeface = Typeface.MONOSPACE
            pv.setSingleLine(false)
            pv.setPadding(0, NovaUi.dp(act, 2), 0, 0)
            texts.addView(pv)
        }
        val siteKey = s.optString("site")
        val sites = s.optJSONArray("sites")
        if (sites != null) {
            for (idx in 0 until sites.length()) {
                val line = LinearLayout(act)
                line.orientation = LinearLayout.HORIZONTAL
                line.gravity = Gravity.CENTER_VERTICAL
                line.setPadding(0, NovaUi.dp(act, 2), 0, 0)
                if (siteKey.isNotEmpty()) {
                    val nameTv = NovaUi.text(act, siteDisplayName(siteKey) + " · ", 11.5f, t.muted)
                    nameTv.typeface = Typeface.MONOSPACE
                    line.addView(nameTv)
                }
                val entryTv = NovaUi.text(act, sites.optString(idx), 11.5f, NovaTheme.vsLink())
                entryTv.typeface = Typeface.MONOSPACE
                entryTv.setSingleLine(false)
                line.addView(entryTv)
                texts.addView(line)
            }
        }
        val docs = s.optJSONArray("docs")
        if (docs != null) {
            for (idx in 0 until docs.length()) {
                val line = LinearLayout(act)
                line.orientation = LinearLayout.HORIZONTAL
                line.gravity = Gravity.CENTER_VERTICAL
                line.setPadding(0, NovaUi.dp(act, 2), 0, 0)
                val fileIcon = NovaUi.lineIcon(act, "ic_step_file", 12, t.faint)
                if (fileIcon != null) {
                    line.addView(fileIcon)
                    val txt = NovaUi.text(act, docs.optString(idx), 11.5f, t.muted)
                    txt.typeface = Typeface.MONOSPACE
                    txt.setPadding(NovaUi.dp(act, 4), 0, 0, 0)
                    line.addView(txt)
                } else {
                    line.addView(NovaUi.text(act, "📄 ${docs.optString(idx)}", 11.5f, t.muted))
                }
                texts.addView(line)
            }
        }
        row.addView(texts, textsLp)
        wrap.addView(row)
        val term = s.optJSONArray("termLines")
        if (term != null && term.length() > 0) {
            val blockLp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            blockLp.leftMargin = NovaUi.dp(act, 32)
            blockLp.topMargin = NovaUi.dp(act, 9)
            wrap.addView(terminalBlockView(act, term), blockLp)
        }
        val diff = s.optJSONArray("diff")
        if (diff != null && diff.length() > 0) {
            val blockLp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            blockLp.leftMargin = NovaUi.dp(act, 32)
            blockLp.topMargin = NovaUi.dp(act, 9)
            wrap.addView(editorBlockView(act, s), blockLp)
        }
        // vc94 Order 6 (owner, 2026-11-19 07:33 EST — "You
        // see the lines that separate remove the lines so it
        // won't look separated"): the hairline divider that
        // stood under every step row is REMOVED — the steps
        // read as one continuous flat list. The LAW form
        // otherwise stands exactly: flat on the chat, boxes
        // only on the inside pieces (the terminal / editor
        // blocks above keep theirs); only the row-separator
        // hairlines went.
        // Tapping a step opens its full detail in a sheet from
        // the bottom — detail-on-tap only.
        wrap.setOnClickListener { act.showStepDetail(s) }
        return wrap
    }

    /** The step's 22dp badge: a coloured file badge when the target names a badged file, else the line icon in the dark editor square. */
    private fun stepBadgeView(act: NovaMainActivity, s: JSONObject, type: String, iconName: String): View {
        val target = NovaSteps.cleanStepText(s.optString("target"))
        val badge = if (target.isNotEmpty()) fileBadgeFor(fileNameOf(target)) else null
        if (badge != null) {
            val tv = NovaUi.text(
                act, badge.first,
                if (badge.first.length > 2) 7.5f else 10f,
                Color.WHITE, bold = true
            )
            tv.typeface = Typeface.MONOSPACE
            tv.gravity = Gravity.CENTER
            val fill = badgeColor(badge.second)
            tv.background = NovaUi.rounded(fill, 4, act, if (fill == NovaTheme.VsCode.SQUARE_BG) NovaTheme.VsCode.BORDER else fill)
            return tv
        }
        val box = LinearLayout(act)
        box.gravity = Gravity.CENTER
        box.background = NovaUi.rounded(NovaTheme.VsCode.SQUARE_BG, 4, act, NovaTheme.VsCode.BORDER)
        if (!stepShowsIcon(type, iconName)) return box
        if (s.optString("site") == "github") {
            val logo = ImageView(act)
            logo.setImageResource(githubMark(act))
            logo.setColorFilter(NovaTheme.VsCode.INK)
            box.addView(logo, LinearLayout.LayoutParams(NovaUi.dp(act, 14), NovaUi.dp(act, 14)))
            return box
        }
        val resName = stepIconResFor(type, iconName)
        val lineIcon = resName?.let { NovaUi.lineIcon(act, it, 14, NovaTheme.VsCode.INK) }
        if (lineIcon != null) {
            box.addView(lineIcon)
        } else {
            val glyph = NovaUi.iconGlyph(iconName)
            val label = if (glyph.isNotEmpty()) glyph else toolNameFor(type, iconName).take(1)
            val gv = NovaUi.text(act, label, 11f, NovaTheme.VsCode.INK)
            gv.gravity = Gravity.CENTER
            box.addView(gv)
        }
        return box
    }

    /**
     * The terminal block (boxed, VS Code dark): each term
     * line renders as a dependency bar row when [depBarFor]
     * parses it (name, accent track filled at pct, state
     * text at the right), else as a plain mono line. The
     * step's command context is its detail sub line above
     * the block, so it is not repeated inside.
     */
    private fun terminalBlockView(act: NovaMainActivity, term: JSONArray): View {
        val block = LinearLayout(act)
        block.orientation = LinearLayout.VERTICAL
        block.background = NovaUi.rounded(NovaTheme.VsCode.TERM_BG, 4, act, NovaTheme.VsCode.BORDER)
        block.setPadding(NovaUi.dp(act, 11), NovaUi.dp(act, 9), NovaUi.dp(act, 11), NovaUi.dp(act, 9))
        for (idx in 0 until term.length()) {
            val line = term.optString(idx)
            val dep = depBarFor(line)
            if (dep != null) {
                val rowB = LinearLayout(act)
                rowB.orientation = LinearLayout.HORIZONTAL
                rowB.gravity = Gravity.CENTER_VERTICAL
                rowB.setPadding(0, NovaUi.dp(act, 2), 0, NovaUi.dp(act, 2))
                val nameTv = NovaUi.text(act, dep.name, 11.5f, NovaTheme.VsCode.DEP_NAME)
                nameTv.typeface = Typeface.MONOSPACE
                // vc93 A2-15: the name column wraps instead of
                // clipping at a fixed 96dp — WRAP_CONTENT capped
                // at ~40% of the block's width (the block spans
                // the thread less its 32dp step inset and its
                // own 11dp side padding), two lines allowed.
                nameTv.setSingleLine(false)
                nameTv.maxLines = 2
                nameTv.ellipsize = TextUtils.TruncateAt.END
                nameTv.maxWidth =
                    ((act.resources.displayMetrics.widthPixels - NovaUi.dp(act, 54)) * 0.4f).toInt()
                rowB.addView(
                    nameTv,
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                )
                val track = LinearLayout(act)
                track.orientation = LinearLayout.HORIZONTAL
                track.background = NovaUi.rounded(NovaTheme.VsCode.TRACK_BG, 99, act)
                val trackLp = LinearLayout.LayoutParams(0, NovaUi.dp(act, 5), 1f)
                trackLp.leftMargin = NovaUi.dp(act, 8)
                val fill = View(act)
                fill.background = NovaUi.rounded(NovaTheme.VsCode.ACCENT, 99, act)
                track.addView(
                    fill,
                    LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, dep.pct.toFloat())
                )
                if (dep.pct < 100) {
                    track.addView(
                        View(act),
                        LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            (100 - dep.pct).toFloat()
                        )
                    )
                }
                rowB.addView(track, trackLp)
                // vc93 A2-15: the state view — and its 8dp
                // margin — exists only when there is state text.
                if (dep.stateText.isNotEmpty()) {
                    val stateTv = NovaUi.text(act, dep.stateText, 11.5f, NovaTheme.VsCode.MUTED)
                    stateTv.typeface = Typeface.MONOSPACE
                    val stateLp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    stateLp.leftMargin = NovaUi.dp(act, 8)
                    rowB.addView(stateTv, stateLp)
                }
                block.addView(rowB)
            } else {
                val lv = NovaUi.text(act, line, 11.5f, NovaTheme.VsCode.INK)
                lv.typeface = Typeface.MONOSPACE
                lv.setSingleLine(false)
                block.addView(lv)
            }
        }
        return block
    }

    /**
     * The editor block (boxed, VS Code dark): a tab strip
     * with one tab (mini file badge + the target's file
     * name + "×"), then the code area — [editorRows] with
     * a line-number gutter, add rows tinted dark green, del
     * rows tinted dark red, context muted, all text WRAPPED.
     * The diff shows live because the renderer re-renders
     * on live change, as before. The rendered line is the
     * row's sign + its text, which reconstructs the diff
     * entry exactly.
     */
    private fun editorBlockView(act: NovaMainActivity, s: JSONObject): View {
        val diff = s.optJSONArray("diff") ?: JSONArray()
        val fileName = fileNameOf(NovaSteps.cleanStepText(s.optString("target"))).ifEmpty { "file" }
        val block = LinearLayout(act)
        block.orientation = LinearLayout.VERTICAL
        block.background = NovaUi.rounded(NovaTheme.VsCode.EDITOR_BG, 4, act, NovaTheme.VsCode.BORDER)
        val tabs = LinearLayout(act)
        tabs.orientation = LinearLayout.HORIZONTAL
        tabs.setBackgroundColor(NovaTheme.VsCode.TAB_BG)
        val tab = LinearLayout(act)
        tab.orientation = LinearLayout.HORIZONTAL
        tab.gravity = Gravity.CENTER_VERTICAL
        tab.setBackgroundColor(NovaTheme.VsCode.EDITOR_BG)
        tab.setPadding(NovaUi.dp(act, 11), NovaUi.dp(act, 6), NovaUi.dp(act, 11), NovaUi.dp(act, 6))
        val tabBadge = fileBadgeFor(fileName)
        if (tabBadge != null) {
            val mini = NovaUi.text(
                act, tabBadge.first,
                if (tabBadge.first.length > 2) 6f else 8f,
                Color.WHITE, bold = true
            )
            mini.typeface = Typeface.MONOSPACE
            mini.gravity = Gravity.CENTER
            val miniFill = badgeColor(tabBadge.second)
            mini.background = NovaUi.rounded(miniFill, 3, act, if (miniFill == NovaTheme.VsCode.SQUARE_BG) NovaTheme.VsCode.BORDER else miniFill)
            val miniLp = LinearLayout.LayoutParams(NovaUi.dp(act, 15), NovaUi.dp(act, 15))
            miniLp.rightMargin = NovaUi.dp(act, 7)
            tab.addView(mini, miniLp)
        }
        val nameTv = NovaUi.text(act, fileName, 11.5f, NovaTheme.VsCode.INK)
        nameTv.typeface = Typeface.MONOSPACE
        tab.addView(nameTv)
        val xTv = NovaUi.text(act, " ×", 11f, NovaTheme.VsCode.MUTED)
        tab.addView(xTv)
        tabs.addView(tab)
        block.addView(tabs)
        val code = LinearLayout(act)
        code.orientation = LinearLayout.VERTICAL
        code.setPadding(0, NovaUi.dp(act, 8), 0, NovaUi.dp(act, 8))
        for (rowE in editorRows(diff)) {
            val lineRow = LinearLayout(act)
            lineRow.orientation = LinearLayout.HORIZONTAL
            lineRow.gravity = Gravity.TOP
            when (rowE.kind) {
                "add" -> lineRow.setBackgroundColor(NovaTheme.VsCode.ADD_BG)
                "del" -> lineRow.setBackgroundColor(NovaTheme.VsCode.DEL_BG)
            }
            val numTv = NovaUi.text(act, rowE.num.toString(), 11.5f, NovaTheme.VsCode.GUTTER)
            numTv.typeface = Typeface.MONOSPACE
            numTv.gravity = Gravity.RIGHT
            lineRow.addView(
                numTv,
                LinearLayout.LayoutParams(NovaUi.dp(act, 30), LinearLayout.LayoutParams.WRAP_CONTENT)
            )
            val sign = when (rowE.kind) {
                "add" -> "+ "
                "del" -> "- "
                else -> "  "
            }
            val ink = when (rowE.kind) {
                "add" -> NovaTheme.VsCode.ADD_INK
                "del" -> NovaTheme.VsCode.DEL_INK
                else -> NovaTheme.VsCode.MUTED
            }
            val codeTv = NovaUi.text(act, sign + rowE.text, 11.5f, ink)
            codeTv.typeface = Typeface.MONOSPACE
            codeTv.setSingleLine(false)
            val codeLp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            codeLp.leftMargin = NovaUi.dp(act, 12)
            lineRow.addView(codeTv, codeLp)
            code.addView(lineRow)
        }
        block.addView(code)
        return block
    }

    /** The blue status bar: the files-changed bar and the DIFF INDEX door. */
    private fun statusBarView(
        act: NovaMainActivity,
        episodes: JSONArray,
        files: Int,
        adds: Int,
        dels: Int
    ): View {
        val bar = LinearLayout(act)
        bar.orientation = LinearLayout.HORIZONTAL
        bar.gravity = Gravity.CENTER_VERTICAL
        bar.background = NovaUi.rounded(NovaTheme.VsCode.ACCENT, 4, act, NovaTheme.VsCode.ACCENT)
        bar.setPadding(NovaUi.dp(act, 12), NovaUi.dp(act, 6), NovaUi.dp(act, 12), NovaUi.dp(act, 6))
        // vc93 A2-6 (coordinator touch ruling): the blue status
        // bar's hit area is at least 40dp tall; glyphs unchanged.
        bar.minimumHeight = NovaUi.dp(act, 40)
        val lp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        lp.topMargin = NovaUi.dp(act, 10)
        bar.layoutParams = lp
        bar.addView(
            NovaUi.text(act, filesBarText(files, adds, dels), 12f, Color.WHITE),
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )
        // vc99: the "Diff index ›" ink on the blue status bar
        // wears the VsCode STATUS_INK token (was a literal
        // argb(217,255,255,255) — white at 85% on the accent).
        bar.addView(NovaUi.text(act, "Diff index ›", 12f, NovaTheme.VsCode.STATUS_INK))
        bar.setOnClickListener { showDiffIndex(act, episodes) }
        return bar
    }

    // ---------- the diff index dialogs ----------

    /**
     * The DIFF INDEX: a bottom dialog (the
     * NovaMainActivity.showStepDetail dialog style) listing
     * every changed file with its counts; tapping a file
     * opens that step's full diff in the editor-block style.
     */
    fun showDiffIndex(act: NovaMainActivity, episodes: JSONArray) {
        val t = act.theme
        // vc93 A2-9: grouped by the same cleaned-target key
        // as the tallies — ONE row per file (an empty-target
        // episode keeps its own row, as in the tallies), its
        // counts summed across the file's episodes, and its
        // tap opening the LATEST episode's diff.
        val latestByKey = LinkedHashMap<String, JSONObject>()
        val countsByKey = HashMap<String, IntArray>()
        for (i in 0 until episodes.length()) {
            val e = episodes.optJSONObject(i) ?: continue
            if (e.optString("kind") != "step") continue
            if (e.has("adds") || e.has("dels")) {
                val cleaned = NovaSteps.cleanStepText(e.optString("target"))
                val key = if (cleaned.isEmpty()) "__empty_$i" else cleaned
                latestByKey[key] = e
                val counts = countsByKey.getOrPut(key) { intArrayOf(0, 0) }
                counts[0] += e.optInt("adds", 0)
                counts[1] += e.optInt("dels", 0)
            }
        }
        val changed = latestByKey.entries.toList()
        val dlg = android.app.Dialog(act)
        val col = LinearLayout(act)
        col.orientation = LinearLayout.VERTICAL
        col.setPadding(NovaUi.dp(act, 18), NovaUi.dp(act, 16), NovaUi.dp(act, 18), NovaUi.dp(act, 22))
        col.background = NovaUi.panelGround(act)
        col.addView(NovaUi.text(act, "Diff index", 17f, t.text, bold = true))
        for ((groupKey, s) in changed) {
            val cleanedTarget = NovaSteps.cleanStepText(s.optString("target"))
            val fileName = fileNameOf(cleanedTarget)
                .ifEmpty { stepDisplayTitle(s.optString("title")) }
            val counts = countsByKey[groupKey]
                ?: intArrayOf(s.optInt("adds", 0), s.optInt("dels", 0))
            val rowD = LinearLayout(act)
            rowD.orientation = LinearLayout.HORIZONTAL
            rowD.gravity = Gravity.CENTER_VERTICAL
            rowD.setPadding(0, NovaUi.dp(act, 10), 0, NovaUi.dp(act, 10))
            // vc93 A2-6 (coordinator touch ruling): diff-index
            // rows are at least 48dp tall; glyphs unchanged.
            rowD.minimumHeight = NovaUi.dp(act, 48)
            // vc93 A2-10: the basename bold, with the full
            // cleaned path beneath it (11.5sp monospace
            // muted) — the step row's target-line idiom — so
            // same-named files in different folders read apart.
            val nameCol = LinearLayout(act)
            nameCol.orientation = LinearLayout.VERTICAL
            val fn = NovaUi.text(act, fileName, 12.5f, t.text, bold = true)
            fn.typeface = Typeface.MONOSPACE
            fn.setSingleLine(false)
            nameCol.addView(fn)
            if (cleanedTarget.isNotEmpty() && cleanedTarget != fileName) {
                val pv = NovaUi.text(act, cleanedTarget, 11.5f, t.muted)
                pv.typeface = Typeface.MONOSPACE
                pv.setSingleLine(false)
                pv.setPadding(0, NovaUi.dp(act, 2), 0, 0)
                nameCol.addView(pv)
            }
            rowD.addView(nameCol, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            rowD.addView(NovaUi.text(act, "+${counts[0]}", 12f, t.ok, bold = true))
            val delTv = NovaUi.text(act, "−${counts[1]}", 12f, t.danger, bold = true)
            val delLp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            delLp.leftMargin = NovaUi.dp(act, 6)
            rowD.addView(delTv, delLp)
            rowD.setOnClickListener {
                dlg.dismiss()
                showFileDiff(act, s)
            }
            col.addView(rowD)
        }
        if (changed.isEmpty()) {
            val none = NovaUi.text(act, "No changed files.", 13f, t.muted)
            none.setPadding(0, NovaUi.dp(act, 8), 0, 0)
            col.addView(none)
        }
        showBottomDialog(act, dlg, col)
    }

    /** One changed file's full diff, in the editor-block style, in a bottom dialog. */
    private fun showFileDiff(act: NovaMainActivity, s: JSONObject) {
        val t = act.theme
        val cleanedTarget = NovaSteps.cleanStepText(s.optString("target"))
        val fileName = fileNameOf(cleanedTarget)
            .ifEmpty { stepDisplayTitle(s.optString("title")) }
        val dlg = android.app.Dialog(act)
        val col = LinearLayout(act)
        col.orientation = LinearLayout.VERTICAL
        col.setPadding(NovaUi.dp(act, 18), NovaUi.dp(act, 16), NovaUi.dp(act, 18), NovaUi.dp(act, 22))
        col.background = NovaUi.panelGround(act)
        // vc93 A2-10: the sheet header matches the diff
        // index — basename bold, full cleaned path beneath
        // it (11.5sp monospace muted).
        col.addView(NovaUi.text(act, fileName, 17f, t.text, bold = true))
        if (cleanedTarget.isNotEmpty() && cleanedTarget != fileName) {
            val pv = NovaUi.text(act, cleanedTarget, 11.5f, t.muted)
            pv.typeface = Typeface.MONOSPACE
            pv.setSingleLine(false)
            pv.setPadding(0, NovaUi.dp(act, 2), 0, 0)
            col.addView(pv)
        }
        val diff = s.optJSONArray("diff")
        if (diff != null && diff.length() > 0) {
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.topMargin = NovaUi.dp(act, 10)
            col.addView(editorBlockView(act, s), lp)
        } else {
            val counts = NovaUi.text(
                act,
                "+${s.optInt("adds", 0)} −${s.optInt("dels", 0)}",
                13f, t.text
            )
            counts.setPadding(0, NovaUi.dp(act, 8), 0, 0)
            col.addView(counts)
        }
        showBottomDialog(act, dlg, col)
    }

    /** The showStepDetail dialog furniture: a bottom sheet over a scrollable column. */
    private fun showBottomDialog(act: NovaMainActivity, dlg: android.app.Dialog, col: LinearLayout) {
        val scroll = ScrollView(act)
        scroll.addView(col)
        dlg.setContentView(scroll)
        dlg.window?.setGravity(Gravity.BOTTOM)
        dlg.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dlg.window?.attributes?.windowAnimations = android.R.style.Animation_InputMethod
        dlg.show()
    }

    /**
     * The thinking view: the preview's plain ROW — a pulsing
     * dot while live, the bare header "Thinking" (no other
     * words, no model/provider/role strings anywhere), a
     * chevron reflecting the expansion state, and her words
     * below as REGULAR PLAIN TEXT revealed TYPEWRITER-style
     * through NovaSteps.thinkingRevealPrefix, paced from the
     * episode's own ts when live and whole when settled or
     * reopened. Rendered with expanded = false this same
     * view IS the folded "Thinking ›" tab a finished episode
     * folds down to — header only, no body.
     */
    fun thinkingOpen(
        act: NovaMainActivity,
        e: JSONObject,
        live: Boolean,
        expanded: Boolean,
        onToggle: () -> Unit
    ): View {
        val t = act.theme
        val card = LinearLayout(act)
        card.orientation = LinearLayout.VERTICAL
        val lp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        lp.topMargin = NovaUi.dp(act, 6)
        lp.bottomMargin = NovaUi.dp(act, 6)
        card.layoutParams = lp
        val header = LinearLayout(act)
        header.orientation = LinearLayout.HORIZONTAL
        header.gravity = Gravity.CENTER_VERTICAL
        if (live) {
            // vc93 A4-7/A2-2: the live dot is a clock-drawn
            // view (PulsingDotView) whose alpha derives from
            // uptimeMillis() in onDraw — no View.startAnimation
            // remains in this file, and a rebuilt dot resumes
            // at the correct pulse phase instead of restarting.
            header.addView(
                PulsingDotView(act),
                LinearLayout.LayoutParams(NovaUi.dp(act, 8), NovaUi.dp(act, 8))
            )
        }
        val title = NovaUi.text(act, "Thinking", 14f, t.text)
        if (live) {
            val titleLp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            titleLp.leftMargin = NovaUi.dp(act, 8)
            header.addView(title, titleLp)
        } else {
            header.addView(title)
        }
        val chevron: View = (if (expanded) {
            NovaUi.lineIcon(act, "ic_line_chevron_down", 14, t.faint)
                ?: NovaUi.text(act, "▾", 16f, t.faint)
        } else {
            NovaUi.lineIcon(act, "ic_line_chevron_right", 14, t.faint)
                ?: NovaUi.text(act, "▸", 16f, t.faint)
        })
        val chevLp = LinearLayout.LayoutParams(
            chevron.layoutParams?.width ?: LinearLayout.LayoutParams.WRAP_CONTENT,
            chevron.layoutParams?.height ?: LinearLayout.LayoutParams.WRAP_CONTENT
        )
        chevLp.leftMargin = NovaUi.dp(act, 8)
        header.addView(chevron, chevLp)
        // vc93 A2-6 (coordinator touch ruling): the thinking
        // header's hit area is 48dp tall (was 40); glyphs unchanged.
        header.minimumHeight = NovaUi.dp(act, 48)
        header.setOnClickListener { onToggle() }
        card.addView(header)
        // vc92 fix 3: the words come through thinkingWordsFor
        // — a null/blank/"null" record has no body at all.
        val words = thinkingWordsFor(e)
        if (expanded && words.isNotEmpty()) {
            val ts = e.optLong("ts", 0L)
            // vc93 A2-1 (view side): the typewriter prefix
            // applies ONLY to the live open episode; a
            // non-live (settled / reopened) episode always
            // renders its words whole.
            val shown = if (live && ts > 0L) {
                NovaSteps.thinkingRevealPrefix(words, System.currentTimeMillis() - ts)
            } else {
                words
            }
            val body = NovaUi.text(act, shown, 14f, t.muted)
            body.setSingleLine(false)
            body.setPadding(0, NovaUi.dp(act, 6), 0, 0)
            // vc92 fix 2: the body spans the card's full
            // width (the thread width) and wraps inside it —
            // never the WRAP_CONTENT default that could
            // collapse it to a narrow column.
            card.addView(
                body,
                LinearLayout.LayoutParams(
                    thinkingBodyWidthSpec(), LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )
        }
        return card
    }

    // ---------- vc214 amendment §STEPS: THE LIVE RAIL ----------
    // Owner's settled form (2026-12-01: shaped 13:59–14:21 EST,
    // "Do it" 14:21 EST; placement 14:24 EST: "This goes inside
    // the chat — then it disappears"; the thought addition
    // 14:26 EST: "The thought should tell u what its about to
    // do.. show everything"). The rail is the work display
    // INSIDE the chat transcript while she works: FLAT (no
    // bubble around her work, no line down the side connecting
    // the steps), SLOW (lines land at a reading pace — see
    // [RAIL_PACE_MS]), EVERY STEP SHOWN (one line per action —
    // reads, searches, fetches, edits, waits, retries, and
    // failures on their own lines; batch lines only in his
    // picture's own form, honestly counted, their tap opening
    // the names), EVERY STEP SHOWING ITS REAL OBJECT (a
    // website step its URL, a search its pattern, a read its
    // file and line range when read that way, an edit its file
    // + counts, the totals at the foot), and each step's
    // BREAKDOWN BEHIND ITS TAP. The thought line opens the
    // rail: while she thinks it reads "Thinking…"; folded, it
    // reads "Thought for Ns", and its breakdown is her
    // PROSPECTIVE PLAN — the whole of what she said she is
    // about to do, in her own words, nothing held back
    // ([thoughtPlanLines]). VISIBILITY IS THE TOGGLE'S
    // (owner's governing rule, 2026-12-01 14:32 EST: "It does
    // disappear cuz u have toggle to show live or not"): with
    // the "Show her work live" switch ON the rail stands in
    // the chat while she works and REMAINS in the chat as the
    // job's record — the live tail item during the run, then
    // her settled message's own rendering from its persisted
    // episodes, the way his picture shows the finished rail
    // standing in the transcript; with the switch OFF, at any
    // moment, mid-job included, no rail stands anywhere — the
    // doing-line only, and the job still runs. (This
    // supersedes the 14:24 EST settle-clear reading: there is
    // no automatic disappearance at settle; disappearance is
    // the toggle's doing, at his hand.) The vc105 dropdown /
    // fade machinery above is NOT consulted here; it stands
    // as her internal record's machinery, exactly as shipped.
    //
    // vc215 §STEPS-VSCODE + §ICON (owner's settled form,
    // 2026-12-01 evening: the VS Code Copilot photos 18:43
    // EST — "Give me the vs code look"; the dotted side line
    // OUT 19:07 EST; per-tool dropdowns 19:07 EST; the
    // braille spinner in each step's slot 19:23 EST,
    // 👍-confirmed on the preview of record): the 122
    // formation is RESHAPED, not replaced — timed heads take
    // the photos' " - Ns" dash; thinking episodes after the
    // first form PROSE lines (her own words between the
    // steps) instead of repeated "Thought for Ns" heads; two
    // or more edits form the photos' "Edited N files +X −Y"
    // summary under the head; step lines carry file chips
    // and coloured label/count segments; every step's
    // breakdown opens with its family's head line (the
    // per-tool dropdown payload); the running line's mark
    // slot wears the braille spinner (the ring is deleted —
    // §ICON), and the live foot ("Evaluating") stands when
    // the record is live with no running line visible. The
    // toggle's other home is fixed in the same build: the
    // up-top doing-line now stands down while the switch is
    // ON (in 122 it ran under both homes — see
    // NovaMainActivity's zone drive).

    /** The standing reading pace (vc218 §STEP-PACE split): a
     *  line lands at least this long after the line before it,
     *  however fast the work underneath runs — steps land at a
     *  reading pace, never batched in a blink. This was the
     *  rail's one pace until the owner's 2026-12-02 06:56 EST
     *  amendment ("Speed up the steps only in the chat") moved
     *  the IN-CHAT rail onto [RAIL_CHAT_PACE_MS]; this constant
     *  stands as the named pace any slower-paced read must pass
     *  explicitly. The up-top zone's fading line never rode
     *  this constant (it fades on NovaUnderLogo's own hold) and
     *  is untouched by the split. */
    const val RAIL_PACE_MS = 1200L

    /** vc218 §STEP-PACE (owner amendment, 2026-12-02 06:56 EST:
     *  "Speed up the steps only in the chat"): the IN-CHAT
     *  rail's landing pace — half the standing reading pace.
     *  A line every 600 ms still lands one by one, in order,
     *  readable as it lands — faster, never a blink-batch.
     *  This constant governs ONLY the chat rail (railView and
     *  the render scheduler's railNextRevealMs read ride its
     *  default); the up-top zone reads [RAIL_PACE_MS]. */
    const val RAIL_CHAT_PACE_MS = 600L

    /** The rail's render spec, pure — the form's hard terms in
     *  one read: no bubble around the work, no connecting line
     *  down the side, NO BOX around any breakdown (owner
     *  reaffirmation, 2026-12-01 14:32 EST: "don't put a bubble
     *  around it" — breakdowns are plain text under their
     *  line), the landing pace, and the ONE store key the
     *  under-composer toggle writes (the standing "Show her
     *  work live" switch's own key — the two manner switches
     *  are never merged; the self-drive key is not this key). */
    data class RailSpec(
        val bubble: Boolean,
        val connectorLine: Boolean,
        val breakdownBoxed: Boolean,
        val paceMs: Long,
        val toggleKey: String
    )

    fun railSpec(): RailSpec = RailSpec(
        bubble = false,
        connectorLine = false,
        breakdownBoxed = false,
        paceMs = RAIL_CHAT_PACE_MS,
        toggleKey = NovaPhoneHands.LIVE_KEY
    )

    /** One formed rail line. [kind]: "thought" | "prose" |
     *  "step" | "batch" | "edits" | "totals". [breakdown] is
     *  what its tap opens — for a step, what it read / found
     *  / changed; for a batch, the names behind its counts;
     *  for the thought, her prospective plan; for the edits
     *  summary and the totals, the per-file lines. [state]
     *  rides the underlying step's state ("running" | "done"
     *  | "fail" | "stopped"). vc215 §STEPS-VSCODE: [family],
     *  [fileName], [adds] / [dels] ride along (adds/dels −1
     *  when the record carries none) so the view can form
     *  the line's coloured segments and its file chip from
     *  the record itself — the chip and the colours are
     *  formed, never parsed back out of the text. */
    data class RailLine(
        val id: String,
        val kind: String,
        val text: String,
        val breakdown: List<String>,
        val state: String,
        val family: String = "",
        val fileName: String = "",
        val adds: Int = -1,
        val dels: Int = -1,
        /** vc216 §STEPS-INFORMATION: the step's findings
         *  line, rendered muted UNDER the label (only when
         *  non-empty — a payload-less step's line is
         *  byte-identical to the 123 form). */
        val substance: String = "",
        /** vc216 §STEPS-INFORMATION: the step's pictures —
         *  the breakdown opens with their thumbnail strip. */
        val pics: List<NovaSteps.Pic> = emptyList()
    )

    /** A formed line with its members and its event instant
     *  (the settle instant of its last member, or its start
     *  while it runs) — the pacing seam's input. */
    private data class RailRecord(
        val line: RailLine,
        val eventMs: Long,
        val members: List<JSONObject>
    )

    /** The action family a step episode belongs to, for line
     *  formation — keyed on the same type/icon families the
     *  shipped seams speak. A reminder wears the clock icon
     *  but is no wait; the github tool wears "code" but is no
     *  file edit (an EDIT line forms only from an edit/write
     *  step or a step carrying counts / a diff). */
    fun railFamilyOf(e: JSONObject): String {
        val type = e.optString("type")
        val icon = e.optString("icon").ifEmpty { type }
        fun has(vararg keys: String): Boolean = keys.any { it == type || it == icon }
        val carriesChange = e.has("adds") || e.has("dels") ||
            (e.optJSONArray("diff")?.length() ?: 0) > 0
        return when {
            has("terminal", "shell") -> "TERMINAL"
            has("edit", "write") || (carriesChange && e.optString("target").isNotEmpty()) -> "EDIT"
            has("fetch", "webfetch", "web_fetch") -> "FETCH"
            has("search", "web") -> "SEARCH"
            type != "reminder" && has("wait") -> "WAIT"
            has("folder", "file", "read", "book") ->
                if (stepDisplayTitle(e.optString("title")).startsWith("List", ignoreCase = true)) "LIST" else "READ"
            else -> "OTHER"
        }
    }

    /** vc216 §STEPS-INFORMATION: a step's substance line —
     *  its record's findings line, cleaned; "" when the step
     *  found nothing (no second line stands). */
    fun railStepSubstance(e: JSONObject): String =
        NovaSteps.cleanStepText(e.optString("found"))

    /** vc216 §STEPS-INFORMATION: a step's pictures from its
     *  record's pics array (empty when it carries none). */
    fun railStepPics(e: JSONObject): List<NovaSteps.Pic> {
        val arr = e.optJSONArray("pics") ?: return emptyList()
        val out = ArrayList<NovaSteps.Pic>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val img = o.optString("image")
            if (img.isNotEmpty()) out.add(NovaSteps.Pic(img, o.optString("link"), o.optString("label")))
        }
        return out
    }

    /** The file a step names: its target's basename, else its
     *  first read document, else the object of its own
     *  "Read …" title — "" when the record names none (the
     *  line then falls back to the step's own words; nothing
     *  is invented for show). */
    fun railFileNameOf(e: JSONObject): String {
        val target = NovaSteps.cleanStepText(e.optString("target"))
        if (target.isNotEmpty()) return fileNameOf(target)
        val docs = e.optJSONArray("docs")
        if (docs != null && docs.length() > 0) return fileNameOf(docs.optString(0))
        val title = stepDisplayTitle(e.optString("title"))
        if (title.startsWith("Read ")) {
            val obj = title.removePrefix("Read ").trim()
            if (obj.isNotEmpty()) return fileNameOf(obj)
        }
        return ""
    }

    private val RAIL_RANGE = Regex("""lines\s+(\d+)\s*(?:to|–|-)\s*(\d+)""")

    /** The line range a read was taken at, when the step's
     *  record carries one ("lines 470 to 530") — "" otherwise. */
    fun railRangeOf(e: JSONObject): String {
        val m = RAIL_RANGE.find(NovaSteps.cleanStepText(e.optString("detail"))) ?: return ""
        return "lines ${m.groupValues[1]} to ${m.groupValues[2]}"
    }

    /** The address a web step touched: the first site it
     *  recorded, else its detail when the detail IS an
     *  address — "" otherwise. */
    fun railUrlOf(e: JSONObject): String {
        val sites = e.optJSONArray("sites")
        if (sites != null && sites.length() > 0) return sites.optString(0)
        val detail = NovaSteps.cleanStepText(e.optString("detail"))
        return if (detail.contains("://")) detail else ""
    }

    /** A step's whole seconds on the wall (settle stamp less
     *  start stamp) — null while it runs or unstamped. */
    fun railSecondsOf(e: JSONObject): Long? {
        val settled = e.optLong("settledTs", 0L)
        val ts = e.optLong("ts", 0L)
        return if (settled > ts && ts > 0L) (settled - ts) / 1000L else null
    }

    /** The gerund heads whose settled lines carry their
     *  seconds, in his picture's form ("Inspecting app.js
     *  settings - 2s", "Analyzing script implementation -
     *  5s", "Fixing bugs in model server - 1s", "Planning
     *  file inspection - 2s"). Formed lines (Read / Edited /
     *  Search for / Fetched) never take the suffix — the
     *  picture doesn't put it there either. */
    private val RAIL_TIMED_HEADS = setOf(
        "Inspecting", "Analyzing", "Planning", "Fixing",
        "Verifying", "Evaluating", "Checking"
    )

    /** The step's own words as a line: its doing phrase
     *  through the under-logo chain (the two surfaces can
     *  never name two deeds for one step), else its guarded
     *  title. */
    private fun railFallbackText(e: JSONObject): String {
        val phrase = NovaUnderLogo.lineFor(
            e.optString("doing"), e.optString("title"),
            e.optString("type"), e.optString("icon")
        )
        return phrase.ifEmpty { stepDisplayTitle(e.optString("title")) }
    }

    /** The verb a failed step's own line names, by family —
     *  his picture's form: '"Read" failed'. */
    private fun railFailVerb(e: JSONObject): String = when (railFamilyOf(e)) {
        "TERMINAL" -> "Run"
        "READ" -> "Read"
        "LIST" -> "List"
        "SEARCH" -> "Search"
        "FETCH" -> "Fetch"
        "EDIT" -> "Edit"
        "WAIT" -> "Wait"
        else -> stepDisplayTitle(e.optString("title"))
            .split(" ").firstOrNull()?.trimEnd(',', '…')?.ifEmpty { "Step" } ?: "Step"
    }

    /** ONE step's rail line text (no batching — see
     *  [railLines]). A failed step's line is its failure,
     *  whatever its family; a running step's line is its
     *  doing phrase; a settled step's line is formed from
     *  its record's real object, falling back to its own
     *  words when the record names no object. */
    fun railStepText(e: JSONObject): String {
        val state = e.optString("state", "done")
        if (state == "fail") return "\"${railFailVerb(e)}\" failed"
        if (state == "running") return railFallbackText(e)
        return when (railFamilyOf(e)) {
            "EDIT" -> {
                val name = railFileNameOf(e)
                if ((e.has("adds") || e.has("dels")) && name.isNotEmpty()) {
                    "Edited $name +${e.optInt("adds", 0)} −${e.optInt("dels", 0)}"
                } else railStepFallbackWithSeconds(e)
            }
            "READ" -> {
                val name = railFileNameOf(e)
                if (name.isNotEmpty()) {
                    val range = railRangeOf(e)
                    if (range.isNotEmpty()) "Read $name, $range" else "Read $name"
                } else railStepFallbackWithSeconds(e)
            }
            "LIST" -> {
                val name = railFileNameOf(e)
                if (name.isNotEmpty()) "Listed $name" else railStepFallbackWithSeconds(e)
            }
            "SEARCH" -> {
                val pattern = NovaSteps.cleanStepText(e.optString("detail"))
                if (pattern.isNotEmpty()) "Search for $pattern" else railStepFallbackWithSeconds(e)
            }
            "FETCH" -> {
                val url = railUrlOf(e)
                if (url.isNotEmpty()) "Fetched $url" else railStepFallbackWithSeconds(e)
            }
            "WAIT" -> {
                val secs = railSecondsOf(e)
                if (secs != null && secs >= 1L) "Waited ${secs}s" else railStepFallbackWithSeconds(e)
            }
            "TERMINAL" -> {
                val cmd = NovaSteps.cleanStepText(e.optString("detail"))
                    .lineSequence().firstOrNull { it.isNotBlank() }?.trim() ?: ""
                if (cmd.isNotEmpty()) "Ran $cmd" else railStepFallbackWithSeconds(e)
            }
            else -> railStepFallbackWithSeconds(e)
        }
    }

    /** The fallback line with its seconds appended when the
     *  line is one of the picture's timed heads and the step
     *  stood a whole second or more — in the picture's own
     *  form, " - Ns" (vc215: the dash of his photos; the 122
     *  form appended the seconds bare). */
    private fun railStepFallbackWithSeconds(e: JSONObject): String {
        val base = railFallbackText(e)
        val head = base.split(" ").firstOrNull() ?: ""
        val secs = railSecondsOf(e)
        return if (head in RAIL_TIMED_HEADS && secs != null && secs >= 1L) "$base - ${secs}s" else base
    }

    /** ONE step's breakdown — what it read / found / changed,
     *  from its own record, AS PLAIN TEXT LINES (his 14:32 EST
     *  word: no box around a breakdown): her tell, its detail,
     *  its target's full path (the line shows the name; the
     *  breakdown carries the path), the sites it touched, the
     *  documents it read, its terminal output's lines, and
     *  its diff's lines in their shipped "+ / −" dress.
     *  vc215 §STEPS-VSCODE (per-tool dropdowns, his word
     *  2026-12-01 19:07 EST: each tool drops down ITS detail):
     *  the payload opens with its family's head line naming
     *  what the dropdown holds — a Read: "Read from:" over
     *  the paths (+ the range, which rides the detail); a
     *  Search: "Searched the web:" when the record carries
     *  sites, "Searched her files:" when it does not, over
     *  the phrases and the places; an Edit: "Changed:" over
     *  the file's own counts line, its path and its struck /
     *  changed lines; a Fetch: "Fetched from:". The 122
     *  payload lines all stand below the head, unchanged. */
    fun railStepBreakdown(e: JSONObject): List<String> {
        val out = ArrayList<String>()
        val family = railFamilyOf(e)
        val sitesArr = e.optJSONArray("sites")
        when (family) {
            "TERMINAL" -> out.add("Ran:")
            "READ" -> out.add("Read from:")
            "LIST" -> out.add("Listed:")
            "SEARCH" -> out.add(
                if (sitesArr != null && sitesArr.length() > 0) "Searched the web:" else "Searched her files:"
            )
            "FETCH" -> out.add("Fetched from:")
            "EDIT" -> {
                out.add("Changed:")
                val name = railFileNameOf(e)
                if (name.isNotEmpty() && (e.has("adds") || e.has("dels"))) {
                    out.add("$name +${e.optInt("adds", 0)} −${e.optInt("dels", 0)}")
                }
            }
        }
        val tell = stepTell(e)
        if (tell.isNotEmpty()) out.add(tell)
        val detail = NovaSteps.cleanStepText(e.optString("detail"))
        if (detail.isNotEmpty() && detail != tell) out.add(detail)
        val target = NovaSteps.cleanStepText(e.optString("target"))
        if (target.isNotEmpty() && target != detail) out.add(target)
        val sites = e.optJSONArray("sites")
        if (sites != null) for (i in 0 until sites.length()) {
            val s = sites.optString(i)
            if (s.isNotEmpty() && s !in out) out.add(s)
        }
        val docs = e.optJSONArray("docs")
        if (docs != null) for (i in 0 until docs.length()) {
            val d = docs.optString(i)
            if (d.isNotEmpty() && d !in out) out.add(d)
        }
        val term = e.optJSONArray("termLines")
        if (term != null) for (i in 0 until term.length()) {
            val s = term.optString(i)
            if (s.isNotEmpty()) out.add(s)
        }
        val diff = e.optJSONArray("diff")
        if (diff != null) for (i in 0 until diff.length()) {
            val s = diff.optString(i)
            if (s.isNotEmpty()) out.add(s)
        }
        // vc218 §SHOW-USAGE: the machinery that did the deed,
        // from the step's own record (Step.via — stamped by the
        // tool runner / the engine wiring from their records).
        // No record, no line: the name is never inferred here.
        val via = NovaSteps.cleanStepText(e.optString("via"))
        if (via.isNotEmpty() && via !in out) out.add(via)
        return out
    }

    /** The thought's breakdown — HER PROSPECTIVE PLAN (owner
     *  addition, 2026-12-01 14:26 EST: "The thought should
     *  tell u what its about to do.. show everything"): the
     *  thinking record's sentences, ALL of them, in the order
     *  she thought them — the plan she stated leads, because
     *  the record's order is her thought order (her pre-tool
     *  narration is what the loop diverts into the episode
     *  first) — each held to the one-line form through
     *  [thinkingBulletLine]. NOT the ≤3-bullet summary spread
     *  ([thinkingBulletItems]): that summary stands for the
     *  settled message's thinking display, a different
     *  surface; the rail's thought holds nothing back. */
    fun thoughtPlanLines(episodes: JSONArray): List<String> {
        val out = ArrayList<String>()
        for (i in 0 until episodes.length()) {
            val e = episodes.optJSONObject(i) ?: continue
            if (e.optString("kind") != "thinking") continue
            val one = JSONArray().put(e)
            for (s in thinkingSentences(one)) out.add(thinkingBulletLine(s))
        }
        return out
    }

    /** The totals' breakdown: one line per changed file —
     *  its name and its summed counts — under the same
     *  cleaned-target dedupe as [filesSummaryFor] (repeated
     *  edits to one file are ONE file, counts summed; an
     *  empty-target episode keeps its own line, named by its
     *  step's title). */
    fun perFileLines(episodes: JSONArray): List<String> {
        val order = ArrayList<String>()
        val names = HashMap<String, String>()
        val counts = HashMap<String, IntArray>()
        for (i in 0 until episodes.length()) {
            val e = episodes.optJSONObject(i) ?: continue
            if (e.optString("kind") != "step") continue
            if (!e.has("adds") && !e.has("dels")) continue
            val cleaned = NovaSteps.cleanStepText(e.optString("target"))
            val key = if (cleaned.isEmpty()) "__empty_$i" else cleaned
            if (!counts.containsKey(key)) {
                order.add(key)
                names[key] = if (cleaned.isNotEmpty()) fileNameOf(cleaned)
                    else stepDisplayTitle(e.optString("title"))
                counts[key] = intArrayOf(0, 0)
            }
            val c = counts.getValue(key)
            c[0] += e.optInt("adds", 0)
            c[1] += e.optInt("dels", 0)
        }
        return order.map { key ->
            val c = counts.getValue(key)
            "${names[key]} +${c[0]} −${c[1]}"
        }
    }

    /** The batch line's text from its members' honest counts,
     *  in his picture's grammar: "Read 5 files, searched for
     *  4 phrases, listed 1 directory" — and ", 1 tool call
     *  failed" when the run held failures (the failed steps
     *  ALSO stand as their own lines below the batch — see
     *  [railLineRecords]). Only settled successes count
     *  toward the read / search / list tallies. */
    private fun railBatchText(members: List<JSONObject>): String {
        var reads = 0
        var searches = 0
        var lists = 0
        var fails = 0
        for (e in members) {
            if (e.optString("state") == "fail") {
                fails++
                continue
            }
            when (railFamilyOf(e)) {
                "READ" -> reads++
                "SEARCH" -> searches++
                "LIST" -> lists++
            }
        }
        val parts = ArrayList<String>()
        if (reads > 0) parts.add("Read $reads ${if (reads == 1) "file" else "files"}")
        if (searches > 0) parts.add("searched for $searches ${if (searches == 1) "phrase" else "phrases"}")
        if (lists > 0) parts.add("listed $lists ${if (lists == 1) "directory" else "directories"}")
        var text = parts.joinToString(", ")
        if (fails > 0) {
            text += ", $fails tool ${if (fails == 1) "call" else "calls"} failed"
        }
        return text
    }

    /** The batch's breakdown: the names behind its counts —
     *  every member's own formed line, in order (a failed
     *  member names its failure here too; its own line below
     *  the batch is the same fact standing in the open). */
    private fun railBatchBreakdown(members: List<JSONObject>): List<String> =
        members.flatMap { m ->
            val head = railStepText(m)
            val found = railStepSubstance(m)
            if (found.isNotEmpty()) listOf(head, found) else listOf(head)
        }

    /** The thought line for one thinking episode. While the
     *  episode is open the line is the phase word; folded, it
     *  is "Thought for Ns" — N from the episode's start to
     *  the first step that followed it (the moment she moved
     *  from thinking to doing), or to the record's newest
     *  stamp when no step followed. [index] / [episodes] give
     *  the episode its record context. */
    private fun railThoughtRecord(episodes: JSONArray, index: Int, e: JSONObject): RailRecord {
        val plan = thoughtPlanLines(JSONArray().put(e))
        if (e.optBoolean("open", false)) {
            return RailRecord(
                RailLine(e.optString("id"), "thought", "Thinking…", plan, "running"),
                e.optLong("ts", 0L), listOf(e)
            )
        }
        val start = e.optLong("ts", 0L)
        var end = 0L
        for (j in index + 1 until episodes.length()) {
            val later = episodes.optJSONObject(j) ?: continue
            if (later.optString("kind") == "step") {
                end = later.optLong("ts", 0L)
                break
            }
        }
        if (end == 0L) {
            for (j in 0 until episodes.length()) {
                val any = episodes.optJSONObject(j) ?: continue
                end = maxOf(end, any.optLong("ts", 0L), any.optLong("settledTs", 0L))
            }
        }
        val secs = if (start > 0L && end >= start) (end - start) / 1000L else 0L
        return RailRecord(
            RailLine(e.optString("id"), "thought", "Thought for ${secs}s", plan, "done"),
            if (end > 0L) end else start, listOf(e)
        )
    }

    /** ONE step's formed line with its vc215 render fields
     *  (family / file / counts) filled from its own record. */
    private fun railStepLine(e: JSONObject, id: String = e.optString("id")): RailLine =
        RailLine(
            id, "step", railStepText(e), railStepBreakdown(e), e.optString("state", "done"),
            family = railFamilyOf(e),
            fileName = railFileNameOf(e),
            adds = if (e.has("adds")) e.optInt("adds", 0) else -1,
            dels = if (e.has("dels")) e.optInt("dels", 0) else -1,
            substance = railStepSubstance(e),
            pics = railStepPics(e)
        )

    /** The whole formation: every line of the rail for one
     *  record, in record order, with its members and event
     *  instant. Brain/model steps never form lines (the
     *  shipped [stepRendersInThread] gate). A maximal run of
     *  two or more consecutive SETTLED read / search / list
     *  steps forms ONE batch line in his picture's form; a
     *  running step always stands alone (it is the current
     *  action); a failed step inside a batch run ALSO stands
     *  as its own line immediately after the batch. The
     *  totals line closes the rail whenever the record
     *  carries a file change.
     *  vc215 §STEPS-VSCODE formation changes, over the 122
     *  base: (1) the FIRST thinking episode forms the head,
     *  as in 122; every LATER thinking episode forms a PROSE
     *  line — her own words standing as their own paragraph
     *  between the steps, the form of his VS Code photos (in
     *  122 a later thought formed a second "Thought for Ns"
     *  head; the photos carry one head and prose between the
     *  steps, and her prose is what carries the why — there
     *  is no separate thinking display). (2) When the record
     *  carries TWO OR MORE edit steps, an EDITS SUMMARY line
     *  ("Edited N files +X −Y", the photos' summary) stands
     *  under the head, its counts the same accounting as the
     *  foot totals ([filesSummaryFor]) and its breakdown the
     *  per-file lines; a lone edit stands as its own per-file
     *  line, as the photos also show. The summary's event is
     *  the head's event, so it reveals with the head and its
     *  counts grow in place as edits land — it never holds
     *  the rail's later lines back. */
    private fun railLineRecords(episodes: JSONArray): List<RailRecord> {
        val out = ArrayList<RailRecord>()
        val stepsOnly = ArrayList<JSONObject>()
        var sawThought = false
        var i = 0
        while (i < episodes.length()) {
            val e = episodes.optJSONObject(i)
            if (e == null) {
                i++
                continue
            }
            when (e.optString("kind")) {
                "thinking" -> {
                    if (!sawThought) {
                        sawThought = true
                        out.add(railThoughtRecord(episodes, i, e))
                    } else {
                        val words = NovaSteps.cleanStepText(e.optString("text"))
                            .replace(Regex("\\s+"), " ").trim()
                        if (words.isNotEmpty()) {
                            out.add(
                                RailRecord(
                                    RailLine(
                                        e.optString("id"), "prose", words, emptyList(),
                                        if (e.optBoolean("open", false)) "running" else "done"
                                    ),
                                    e.optLong("ts", 0L), listOf(e)
                                )
                            )
                        }
                    }
                    i++
                }
                "step" -> {
                    if (!stepRendersInThread(e.optString("type"))) {
                        i++
                        continue
                    }
                    stepsOnly.add(e)
                    val family = railFamilyOf(e)
                    val batchable = family == "READ" || family == "SEARCH" || family == "LIST"
                    if (!batchable || e.optString("state") == "running") {
                        out.add(
                            RailRecord(
                                railStepLine(e),
                                e.optLong("settledTs", e.optLong("ts", 0L)), listOf(e)
                            )
                        )
                        i++
                        continue
                    }
                    // The run: consecutive settled batchable steps.
                    val run = ArrayList<JSONObject>()
                    var j = i
                    while (j < episodes.length()) {
                        val m = episodes.optJSONObject(j) ?: break
                        if (m.optString("kind") != "step") break
                        if (!stepRendersInThread(m.optString("type"))) break
                        val mf = railFamilyOf(m)
                        if (mf != "READ" && mf != "SEARCH" && mf != "LIST") break
                        if (m.optString("state") == "running") break
                        run.add(m)
                        j++
                    }
                    if (run.size < 2) {
                        out.add(
                            RailRecord(
                                railStepLine(e),
                                e.optLong("settledTs", e.optLong("ts", 0L)), listOf(e)
                            )
                        )
                        i++
                        continue
                    }
                    val successes = run.count { it.optString("state") != "fail" }
                    if (successes == 0) {
                        for (m in run) {
                            out.add(
                                RailRecord(
                                    railStepLine(m),
                                    m.optLong("settledTs", m.optLong("ts", 0L)), listOf(m)
                                )
                            )
                        }
                    } else {
                        out.add(
                            RailRecord(
                                RailLine(
                                    run.first().optString("id"), "batch", railBatchText(run),
                                    railBatchBreakdown(run), "done"
                                ),
                                run.maxOf { it.optLong("settledTs", it.optLong("ts", 0L)) },
                                run.toList()
                            )
                        )
                        for (m in run) {
                            if (m.optString("state") == "fail") {
                                out.add(
                                    RailRecord(
                                        railStepLine(m, m.optString("id") + ":fail"),
                                        m.optLong("settledTs", m.optLong("ts", 0L)), listOf(m)
                                    )
                                )
                            }
                        }
                    }
                    i = j
                }
                else -> i++
            }
        }
        // vc215: the edits summary, under the head (above).
        val editSteps = stepsOnly.filter { railFamilyOf(it) == "EDIT" }
        if (editSteps.size >= 2) {
            val sum = filesSummaryFor(episodes)
            if (sum.first > 0) {
                val insertAt = out.indexOfFirst { it.line.kind != "thought" }
                    .let { if (it < 0) out.size else it }
                val headEvent = out.firstOrNull()?.eventMs
                    ?: editSteps.first().optLong("ts", 0L)
                out.add(
                    insertAt,
                    RailRecord(
                        RailLine(
                            "rail-edits:" + editSteps.first().optString("id"), "edits",
                            "Edited ${sum.first} ${if (sum.first == 1) "file" else "files"} +${sum.second} −${sum.third}",
                            perFileLines(episodes), "done",
                            family = "EDIT", adds = sum.second, dels = sum.third
                        ),
                        headEvent, editSteps
                    )
                )
            }
        }
        val summary = filesSummaryFor(episodes)
        if (summary.first > 0) {
            val lastEvent = stepsOnly.maxOfOrNull {
                it.optLong("settledTs", it.optLong("ts", 0L))
            } ?: 0L
            // The totals line's id is scoped to its record's
            // first changed step — settled rails from several
            // turns stand in one transcript, and their totals
            // lines open independently.
            val totalsScope = stepsOnly.firstOrNull { it.has("adds") || it.has("dels") }
                ?.optString("id") ?: "record"
            out.add(
                RailRecord(
                    RailLine(
                        "rail-totals:$totalsScope", "totals",
                        filesBarText(summary.first, summary.second, summary.third),
                        perFileLines(episodes), "done",
                        adds = summary.second, dels = summary.third
                    ),
                    lastEvent, stepsOnly.filter { it.has("adds") || it.has("dels") }
                )
            )
        }
        return out
    }

    /** Every formed line of the rail for [episodes], in
     *  order — the formation whole, before pacing. */
    fun railLines(episodes: JSONArray): List<RailLine> =
        railLineRecords(episodes).map { it.line }

    /** Each line's reveal instant under the pace: a line
     *  reveals at its own event instant, but never sooner
     *  than [paceMs] after the line before it revealed — a
     *  burst of fast steps still lands one by one. Aligned
     *  with [railLines]. [paceMs] defaults to the in-chat
     *  rail's pace ([RAIL_CHAT_PACE_MS], vc218 §STEP-PACE);
     *  a slower-paced read passes [RAIL_PACE_MS] explicitly. */
    fun railRevealTimes(episodes: JSONArray, paceMs: Long = RAIL_CHAT_PACE_MS): List<Long> {
        val records = railLineRecords(episodes)
        val out = ArrayList<Long>(records.size)
        var prev = Long.MIN_VALUE / 2
        for (r in records) {
            val reveal = maxOf(r.eventMs, prev + paceMs)
            out.add(reveal)
            prev = reveal
        }
        return out
    }

    /** The lines standing at [nowMs] — the paced rail. */
    fun railVisibleLines(episodes: JSONArray, nowMs: Long, paceMs: Long = RAIL_CHAT_PACE_MS): List<RailLine> {
        val records = railLineRecords(episodes)
        val reveals = railRevealTimes(episodes, paceMs)
        return records.filterIndexed { idx, _ -> reveals[idx] <= nowMs }.map { it.line }
    }

    /** The next instant a line lands (0 when every line
     *  stands) — the render scheduler's read. */
    fun railNextRevealMs(episodes: JSONArray, nowMs: Long, paceMs: Long = RAIL_CHAT_PACE_MS): Long {
        for (t in railRevealTimes(episodes, paceMs)) if (t > nowMs) return t
        return 0L
    }

    /** vc218 §FOLD-FIX: the rail's expansion stamp — a pure
     *  fold of every FORMED line's membership in [expandedKeys],
     *  in formation order. The chat list's version seams
     *  (NovaMainActivity's messageVersion + the live rail's
     *  stepsVersion) fold this stamp in, so a tap that flips a
     *  line's membership MOVES the row's version and the
     *  reconcile rebinds the row — before this stamp, expansion
     *  lived in no version at all, the reconcile left the row
     *  untouched, and a settled step's breakdown would not fold
     *  (RP-218-F1). Only formed lines count: an id left in the
     *  set by an earlier formation (an orphan) never moves the
     *  stamp, and the stamp is a pure function of (record, set)
     *  — the same pair stamps the same across every re-render. */
    fun railExpansionStamp(episodes: JSONArray, expandedKeys: Set<String>): Long {
        var v = 0x5EEDL
        for (line in railLines(episodes)) {
            v = v * 31 + line.id.hashCode()
            v = v * 31 + if (expandedKeys.contains(line.id)) 1L else 0L
        }
        return v
    }

    // ---------- vc215 §ICON: the braille spinner ----------

    /** The ONE working icon's frames (owner pick, settled
     *  2026-12-01): the braille spinner, in order. */
    private val SPINNER_FRAMES =
        listOf("⠋", "⠙", "⠹", "⠸", "⠼", "⠴", "⠦", "⠧", "⠇", "⠏")

    /** One frame every 90ms — the preview of record's pace. */
    const val SPINNER_FRAME_MS = 90L

    /** The spinner's frames, in turning order. */
    fun railSpinnerFrames(): List<String> = SPINNER_FRAMES

    /** The spinner's colours: her logo's colour cycle, the
     *  preview of record's palette (NovaTheme's set). */
    fun railSpinnerPalette(): List<String> = NovaTheme.LOGO_CYCLE_HEX

    /** The frame standing at [uptimeMs] — a pure function of
     *  the clock, so a view rebuilt by a thread render resumes
     *  mid-turn exactly where the old one stood (the shipped
     *  clock-drawn discipline of the views it replaces). */
    fun railSpinnerFrameAt(uptimeMs: Long): String {
        val n = SPINNER_FRAMES.size
        val idx = ((uptimeMs / SPINNER_FRAME_MS) % n).toInt()
        return SPINNER_FRAMES[if (idx < 0) idx + n else idx]
    }

    /** The spinner's colour at [uptimeMs]: the logo cycle
     *  advances one colour per frame. */
    fun railSpinnerColorAt(uptimeMs: Long): Int {
        val cycle = NovaTheme.LOGO_CYCLE
        val idx = ((uptimeMs / SPINNER_FRAME_MS) % cycle.size).toInt()
        return cycle[if (idx < 0) idx + cycle.size else idx]
    }

    // ---------- vc215 §STEPS-VSCODE: chips, segments, foot ----------

    /** A file chip's type badge from its name — his photos'
     *  form ("Kt", "Md", "JS", "APK" …): the known acronyms
     *  stand as acronyms, the rest capitalise their
     *  extension. "" when the name carries no extension (no
     *  chip forms for it). */
    fun railFileBadge(fileName: String): String {
        val ext = fileName.substringAfterLast('.', "").lowercase()
        if (ext.isEmpty() || ext == fileName.lowercase()) return ""
        return when (ext) {
            "kt", "kts" -> "Kt"
            "java" -> "Java"
            "js", "mjs" -> "JS"
            "ts" -> "TS"
            "jsx" -> "JSX"
            "tsx" -> "TSX"
            "py" -> "Py"
            "md" -> "Md"
            "html", "htm" -> "HTML"
            "css" -> "CSS"
            "json" -> "JSON"
            "xml" -> "XML"
            "apk" -> "APK"
            "cjs" -> "CJS"
            "png" -> "PNG"
            "jpg", "jpeg" -> "JPG"
            "zip" -> "ZIP"
            "txt" -> "Txt"
            "sh" -> "Sh"
            else -> ext.replaceFirstChar { it.uppercase() }
        }
    }

    /** One styled run of a rail line's rendering. [role]:
     *  "label" (her logo colour — the line's verb head),
     *  "body" (the line's standing ink), "add" / "del" (the
     *  VS Code count colours), "fail" (the danger ink),
     *  "link" (a fetched address), "badge" (a chip's type
     *  badge, in her logo colour inside the chip). A line's
     *  segments — chip segments included — concatenate to
     *  its formed text plus the chip's own spacing: the
     *  colours are a rendering of the formed line, never a
     *  second formation. */
    data class RailSeg(val text: String, val role: String)

    /** The counts inside a text coloured as their own
     *  segments ("+6" add-green, "−3" del-red); the rest
     *  wears [bodyRole]. */
    private fun railCountSegs(text: String, bodyRole: String): List<RailSeg> {
        val out = ArrayList<RailSeg>()
        var last = 0
        for (m in Regex("""[+−]\d+""").findAll(text)) {
            if (m.range.first > last) {
                out.add(RailSeg(text.substring(last, m.range.first), bodyRole))
            }
            out.add(RailSeg(m.value, if (m.value.startsWith("+")) "add" else "del"))
            last = m.range.last + 1
        }
        if (last < text.length) out.add(RailSeg(text.substring(last), bodyRole))
        if (out.isEmpty()) out.add(RailSeg(text, bodyRole))
        return out
    }

    /** The line's file chip as segments — null when the line
     *  carries no chipped file. A chip forms only for a
     *  SETTLED formed file line (an edit carrying its counts,
     *  a read naming its file): while a step runs, or when
     *  its line fell back to its own words, no chip forms —
     *  the chip is the formed line's dress, never an
     *  invention over the fallback. An edit's counts ride
     *  INSIDE its chip, in his photos' form ("Kt File.kt
     *  +0 −9"); a read's chip is the file alone, its range
     *  standing outside the chip. */
    fun railChipSegs(line: RailLine): List<RailSeg>? {
        if (line.kind != "step" || line.state == "fail" || line.state == "running") return null
        if (line.fileName.isEmpty() || !line.text.contains(line.fileName)) return null
        val badge = railFileBadge(line.fileName)
        if (badge.isEmpty()) return null
        val out = ArrayList<RailSeg>()
        when (line.family) {
            "EDIT" -> {
                if (line.adds < 0 && line.dels < 0) return null
                out.add(RailSeg(badge, "badge"))
                out.add(RailSeg(" " + line.fileName, "body"))
                out.add(RailSeg(" +${maxOf(line.adds, 0)}", "add"))
                out.add(RailSeg(" −${maxOf(line.dels, 0)}", "del"))
            }
            "READ" -> {
                out.add(RailSeg(badge, "badge"))
                out.add(RailSeg(" " + line.fileName, "body"))
            }
            else -> return null
        }
        return out
    }

    /** The line's NON-chip text as styled segments. When a
     *  chip stands ([railChipSegs] non-null), the segments
     *  are the label before the chip and the remainder after
     *  the file's name (a read's ", lines A to B"; an edit's
     *  remainder is empty — its counts ride in the chip). */
    fun railStyledSegments(line: RailLine): List<RailSeg> {
        if (line.state == "fail") return listOf(RailSeg(line.text, "fail"))
        return when (line.kind) {
            "totals" -> railCountSegs(line.text, "body")
            "edits" -> {
                val out = ArrayList<RailSeg>()
                out.add(RailSeg("Edited", "label"))
                out.addAll(railCountSegs(line.text.removePrefix("Edited"), "body"))
                out
            }
            "batch" -> {
                val failTail = Regex(""", (\d+ tool calls? failed)$""").find(line.text)
                val head = if (failTail != null) {
                    line.text.substring(0, failTail.range.first)
                } else line.text
                val out = ArrayList<RailSeg>()
                val firstWord = head.substringBefore(' ')
                if (firstWord.isNotEmpty() && firstWord != head) {
                    out.add(RailSeg(firstWord, "label"))
                    out.add(RailSeg(head.substring(firstWord.length), "body"))
                } else {
                    out.add(RailSeg(head, "body"))
                }
                if (failTail != null) out.add(RailSeg(failTail.value, "fail"))
                out
            }
            "prose" -> listOf(RailSeg(line.text, "body"))
            else -> {
                // The open thought head is one word and wears
                // the label colour whole.
                if (line.kind == "thought" && !line.text.contains(' ')) {
                    return listOf(RailSeg(line.text, "label"))
                }
                if (railChipSegs(line) != null) {
                    val out = ArrayList<RailSeg>()
                    out.add(RailSeg(line.text.substringBefore(' '), "label"))
                    if (line.family != "EDIT") {
                        val rest = line.text.substringAfter(line.fileName, "")
                        if (rest.isNotEmpty()) out.add(RailSeg(rest, "body"))
                    }
                    return out
                }
                val firstWord = line.text.substringBefore(' ')
                if (firstWord.isEmpty() || firstWord == line.text) {
                    listOf(RailSeg(line.text, "body"))
                } else {
                    val restRole = if (line.family == "FETCH") "link" else "body"
                    listOf(
                        RailSeg(firstWord, "label"),
                        RailSeg(line.text.substring(firstWord.length), restRole)
                    )
                }
            }
        }
    }

    /** The live foot line's word — his photos' foot while
     *  she works ("Evaluating" / "Working"). */
    fun railFootText(): String = "Evaluating"

    /** Whether the rail's live foot stands: the record is
     *  LIVE (a step running or the thought still open) and
     *  no VISIBLE line is itself running — a running line
     *  carries the spinner in its own mark slot, so the foot
     *  stands for the in-between moments (a running step not
     *  yet landed at the pace; the turn alive between
     *  actions). A settled record never shows the foot. */
    fun railFootShows(episodes: JSONArray, visible: List<RailLine>): Boolean {
        if (visible.any { it.state == "running" }) return false
        for (i in 0 until episodes.length()) {
            val e = episodes.optJSONObject(i) ?: continue
            when (e.optString("kind")) {
                "thinking" -> if (e.optBoolean("open", false)) return true
                "step" -> if (e.optString("state") == "running" &&
                    stepRendersInThread(e.optString("type"))
                ) return true
            }
        }
        return false
    }

    // ---------- the rail view ----------

    /**
     * The rail itself: FLAT in the chat — a plain column, no
     * background, no border, no card, and NO line down the
     * side connecting the steps (his word, reaffirmed
     * 2026-12-01 19:07 EST: the dotted side line is OUT —
     * [railSpec] pins connectorLine=false and this view draws
     * none). vc215 §STEPS-VSCODE renders the formed lines in
     * his VS Code photos' dress: each line's verb head wears
     * her logo colour ([railStyledSegments]); a file line
     * carries its file CHIP (type badge + name, an edit's
     * counts inside it, in the VS Code count colours); every
     * line carrying detail wears its own small ⌄ — its tap
     * drops down ITS OWN breakdown (the per-tool dropdowns of
     * his 19:07 EST word; the 122 rail's single chevron pair
     * is retired with the foot Breakdown chip — the foot
     * totals line stands, below). While a step runs, its
     * MARK SLOT shows the braille spinner turning through
     * her logo colours (his word 2026-12-01 19:23 EST: "show
     * my spinner inside the chat for each step"); at settle
     * the slot returns to the step's own mark. When the
     * record is live and no visible line is running, the
     * FOOT line stands — the same spinner + "Evaluating"
     * ([railFootShows]). Her prose lines stand as plain
     * paragraphs between the steps, no mark slot, no box.
     * The breakdown stands flat under its line as PLAIN TEXT
     * — no background fill, no border and no rounded box
     * anywhere on the rail, the thought, or any breakdown
     * (owner, 2026-12-01 14:32 EST: "don't put a bubble
     * around it"); a step breakdown's family head line ("Read
     * from:" / "Searched the web:" / "Changed:" …) wears her
     * label colour, the rest the muted ink. [nowMs] is the
     * pacing clock: the live tail passes the wall clock
     * (lines land at the pace); a settled record's rendering
     * passes the end of time (the whole record stands — the
     * pace governed its landing, not its record).
     */
    /** vc216 §STEPS-INFORMATION: a step picture's bitmap —
     *  a remote URL reads the standing thread-image cache
     *  (keyed by URL; a miss warms off-thread and this pass
     *  renders without it); a local attachment record (a
     *  JSON record string) decodes from the attachments
     *  store, down-sampled to the thumb box. Null = the
     *  picture does not stand. */
    fun railPicBitmap(act: NovaMainActivity, pic: NovaSteps.Pic): android.graphics.Bitmap? {
        val img = pic.image
        if (img.startsWith("http")) {
            return act.cachedThreadImage("url:" + img)
        }
        if (img.startsWith("{")) {
            return try {
                val rec = JSONObject(img)
                val attachId = rec.optString("attachId", "").ifEmpty { rec.optString("id", "") }
                if (attachId.isEmpty()) return null
                val bytes = NovaAttach.readStoredBytes(attachId) ?: return null
                val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                if (bounds.outWidth <= 0) return null
                var sample = 1
                while (bounds.outWidth / sample > 240) sample *= 2
                android.graphics.BitmapFactory.decodeByteArray(
                    bytes, 0, bytes.size,
                    android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }
                )
            } catch (e: Exception) {
                null
            }
        }
        if (img.startsWith("content://")) {
            return try {
                val uri = android.net.Uri.parse(img)
                val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                act.contentResolver.openInputStream(uri)?.use { st ->
                    android.graphics.BitmapFactory.decodeStream(st, null, bounds)
                }
                if (bounds.outWidth <= 0) return null
                var sample = 1
                while (bounds.outWidth / sample > 240) sample *= 2
                act.contentResolver.openInputStream(uri)?.use { st ->
                    android.graphics.BitmapFactory.decodeStream(
                        st, null,
                        android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }
                    )
                }
            } catch (e: Exception) {
                null
            }
        }
        return null
    }

    fun railView(
        act: NovaMainActivity,
        episodes: JSONArray,
        expandedKeys: Set<String>,
        onToggle: (String) -> Unit,
        nowMs: Long
    ): View {
        val t = act.theme
        val records = railLineRecords(episodes)
        val reveals = railRevealTimes(episodes)
        val col = LinearLayout(act)
        col.orientation = LinearLayout.VERTICAL
        col.layoutParams = LinearLayout.LayoutParams(
            episodesColumnWidthSpec(), LinearLayout.LayoutParams.WRAP_CONTENT
        )
        fun segColor(role: String, lineState: String): Int = when (role) {
            "label", "badge" -> NovaTheme.logoLabel()
            "add" -> NovaTheme.vsAddCount()
            "del" -> NovaTheme.vsDelCount()
            "fail" -> t.danger
            "link" -> NovaTheme.vsLink()
            else -> if (lineState == "running") t.text else t.muted
        }
        fun spanned(segs: List<RailSeg>, lineState: String): CharSequence {
            val sb = SpannableStringBuilder()
            for (s in segs) {
                if (s.text.isEmpty()) continue
                val start = sb.length
                sb.append(s.text)
                sb.setSpan(
                    ForegroundColorSpan(segColor(s.role, lineState)),
                    start, sb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
            return sb
        }
        val visible = ArrayList<RailLine>()
        for ((idx, rec) in records.withIndex()) {
            if (reveals[idx] > nowMs) continue
            val line = rec.line
            visible.add(line)
            val expanded = expandedKeys.contains(line.id)
            // BUILD 29 LEG 4: the row's chevron, held so the
            // row's tap can turn it in place (below).
            var chevTv: android.widget.TextView? = null
            val row = LinearLayout(act)
            row.orientation = LinearLayout.VERTICAL
            row.setPadding(NovaUi.dp(act, 2), NovaUi.dp(act, 5), NovaUi.dp(act, 2), NovaUi.dp(act, 5))
            val header = LinearLayout(act)
            header.orientation = LinearLayout.HORIZONTAL
            header.gravity = Gravity.TOP
            // The mark slot: the braille spinner while the
            // line runs; the line's own mark once settled.
            // Her prose carries no mark — it is a paragraph
            // between the steps, not a step.
            if (line.kind != "prose") {
                if (line.state == "running") {
                    val spinLp = LinearLayout.LayoutParams(NovaUi.dp(act, 14), NovaUi.dp(act, 14))
                    spinLp.topMargin = NovaUi.dp(act, 2)
                    spinLp.rightMargin = NovaUi.dp(act, 8)
                    header.addView(BrailleSpinnerView(act), spinLp)
                } else {
                    val glyphRes = when (line.kind) {
                        "thought" -> "ic_step_think"
                        "totals" -> "ic_line_pencil"
                        else -> rec.members.firstOrNull()?.let {
                            stepIconResFor(it.optString("type"), it.optString("icon"))
                        }
                    }
                    val glyph = glyphRes?.let { NovaUi.lineIcon(act, it, 13, t.faint) }
                    if (glyph != null) {
                        val gLp = LinearLayout.LayoutParams(NovaUi.dp(act, 14), NovaUi.dp(act, 14))
                        gLp.topMargin = NovaUi.dp(act, 2)
                        gLp.rightMargin = NovaUi.dp(act, 8)
                        header.addView(glyph, gLp)
                    }
                }
            }
            val chipSegs = railChipSegs(line)
            val segs = railStyledSegments(line)
            if (chipSegs != null) {
                val labelTv = NovaUi.text(
                    act, segs.firstOrNull()?.text ?: "", 14.5f, NovaTheme.logoLabel(),
                    bold = line.state == "running"
                )
                header.addView(labelTv)
                val chip = NovaUi.text(act, "", 12.5f, t.text)
                chip.text = spanned(chipSegs, line.state)
                chip.background = NovaUi.flatPanel(act, 6)
                chip.setPadding(NovaUi.dp(act, 6), NovaUi.dp(act, 1), NovaUi.dp(act, 6), NovaUi.dp(act, 1))
                val chipLp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                chipLp.leftMargin = NovaUi.dp(act, 6)
                header.addView(chip, chipLp)
                val rest = segs.drop(1)
                if (rest.any { it.text.isNotEmpty() }) {
                    val restTv = NovaUi.text(act, "", 14.5f, t.muted)
                    restTv.text = spanned(rest, line.state)
                    restTv.setSingleLine(false)
                    val restLp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    restLp.leftMargin = NovaUi.dp(act, 2)
                    header.addView(restTv, restLp)
                }
            } else {
                val tv = NovaUi.text(
                    act, "", 14.5f, if (line.state == "fail") t.danger else t.muted,
                    bold = line.state == "running"
                )
                tv.text = spanned(segs, line.state)
                tv.setSingleLine(false)
                header.addView(tv, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            }
            if (line.breakdown.isNotEmpty()) {
                // The line's OWN small dropdown arrow (his
                // word: every tool line carries its own ⌄);
                // the tap drops down this line's detail only.
                val chev = NovaUi.text(act, if (expanded) "⌃" else "⌄", 11f, t.faint)
                chevTv = chev
                val cLp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                cLp.leftMargin = NovaUi.dp(act, 6)
                cLp.topMargin = NovaUi.dp(act, 3)
                header.addView(chev, cLp)
            }
            row.addView(header)
            // vc216 §STEPS-INFORMATION: the substance line —
            // muted, under the label, inside the same tappable
            // line; it stands only when the step found
            // something (a payload-less step renders exactly
            // the 123 form).
            if (line.substance.isNotEmpty()) {
                val sub = NovaUi.text(act, line.substance, 12.5f, t.muted)
                sub.setSingleLine(false)
                val subLp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                subLp.leftMargin = NovaUi.dp(act, 22)
                row.addView(sub, subLp)
            }
            if (line.breakdown.isNotEmpty()) {
                // BUILD 29 LEG 4 — FOLD TAP FIX (owner device
                // report, 2026-12-02 14:44 EST, on shipped 28:
                // every step stands with its ⌄ and tapping a
                // step does not fold it — the tap does not
                // take). Diagnosis (the vc224 register, leg 4):
                // the shipped chain — row tap → toggleRailLine
                // → railExpanded → railExpansionStamp in both
                // version computations (RP-218-F1) → the list
                // model's diff → the adapter's rebind — is
                // complete in the shipped source and in the
                // shipped binary (dex-verified: both stamp
                // calls and both toggle calls stand in the
                // baked dex), and this combine re-proved its
                // pure seams end to end with production
                // classes (formation → stamp → buildItems →
                // diff → Change, live and settled). The leg
                // that does not hold on his phone is the
                // DELIVERY: the breakdown's standing was
                // decided only at bind time, so the tap's
                // whole effect rode on a full chat-list
                // reconcile repainting the row. The tap now
                // folds its OWN row in place as well: it flips
                // the row's standing and the chevron directly,
                // and still calls onToggle — the set + stamp
                // stay the record, and both derive from the
                // same flip, so any repaint that lands renders
                // exactly what the tap showed, live and settled
                // alike. The breakdown build itself is the
                // shipped build verbatim (flat plain text, the
                // thumbnail strip first), run at bind when the
                // line stands open and on first open otherwise.
                var foldOpen = expanded
                var bdView: LinearLayout? = null
                val bdLp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                bdLp.leftMargin = NovaUi.dp(act, 22)
                bdLp.topMargin = NovaUi.dp(act, 2)
                fun buildBreakdown(): LinearLayout {
                // The breakdown stands FLAT under its line —
                // plain text lines, no background, no border,
                // no box (owner, 2026-12-01 14:32 EST: "don't
                // put a bubble around it"). The terminal lines
                // and diff lines ride inside the breakdown's
                // own text ([railStepBreakdown]).
                val bd = LinearLayout(act)
                bd.orientation = LinearLayout.VERTICAL
                // vc216 §STEPS-INFORMATION: the breakdown
                // opens with the step's ONE thumbnail strip
                // (<=4, each tappable to its link) above its
                // text lines. A picture that has not warmed
                // (or failed) simply does not stand — never
                // a placeholder.
                if (line.pics.isNotEmpty()) {
                    val strip = LinearLayout(act)
                    strip.orientation = LinearLayout.HORIZONTAL
                    for (pic in line.pics.take(4)) {
                        val bmp = railPicBitmap(act, pic)
                        if (bmp != null) {
                            val iv = ImageView(act)
                            iv.setImageBitmap(bmp)
                            iv.scaleType = ImageView.ScaleType.CENTER_CROP
                            val ivLp = LinearLayout.LayoutParams(NovaUi.dp(act, 56), NovaUi.dp(act, 56))
                            ivLp.rightMargin = NovaUi.dp(act, 6)
                            ivLp.bottomMargin = NovaUi.dp(act, 4)
                            if (pic.link.startsWith("http")) {
                                iv.setOnClickListener {
                                    try {
                                        act.startActivity(
                                            android.content.Intent(
                                                android.content.Intent.ACTION_VIEW,
                                                android.net.Uri.parse(pic.link)
                                            )
                                        )
                                    } catch (e: Exception) { }
                                }
                            }
                            strip.addView(iv, ivLp)
                        } else if (pic.image.startsWith("http")) {
                            act.warmThreadImageUrl(pic.image)
                        }
                    }
                    if (strip.childCount > 0) bd.addView(strip)
                }
                for ((bi, b) in line.breakdown.withIndex()) {
                    val bv = NovaUi.text(
                        act, b, 13f,
                        if (bi == 0 && line.kind == "step") NovaTheme.logoLabel() else t.muted
                    )
                    bv.setSingleLine(false)
                    bv.setPadding(0, NovaUi.dp(act, 1), 0, NovaUi.dp(act, 1))
                    bd.addView(bv)
                }
                return bd
                }
                if (expanded) {
                    bdView = buildBreakdown()
                    row.addView(bdView, bdLp)
                }
                row.setOnClickListener {
                    foldOpen = !foldOpen
                    if (foldOpen && bdView == null) {
                        bdView = buildBreakdown()
                        row.addView(bdView, bdLp)
                    }
                    bdView?.visibility = if (foldOpen) View.VISIBLE else View.GONE
                    chevTv?.text = if (foldOpen) "⌃" else "⌄"
                    onToggle(line.id)
                }
            }
            col.addView(row)
        }
        if (railFootShows(episodes, visible)) {
            // The live foot: the same spinner in the mark
            // slot + her working word — the rail's pulse
            // between actions (his photos' Evaluating /
            // Working foot).
            val foot = LinearLayout(act)
            foot.orientation = LinearLayout.HORIZONTAL
            foot.gravity = Gravity.CENTER_VERTICAL
            foot.setPadding(NovaUi.dp(act, 2), NovaUi.dp(act, 5), NovaUi.dp(act, 2), NovaUi.dp(act, 5))
            val spinLp = LinearLayout.LayoutParams(NovaUi.dp(act, 14), NovaUi.dp(act, 14))
            spinLp.rightMargin = NovaUi.dp(act, 8)
            foot.addView(BrailleSpinnerView(act), spinLp)
            foot.addView(NovaUi.text(act, railFootText(), 14f, t.muted))
            col.addView(foot)
        }
        return col
    }
}

/**
 * vc105: the fade wrapper (Track B §0.6). A rebuilt-from-
 * scratch view has no stored natural height to interpolate
 * from, so the fade is state + clock: each rebuild during a
 * FADING window constructs this host with the current
 * scale, and onMeasure clips the child's measured height
 * to that scale — opacity (the host's alpha, set by the
 * caller) and height share the one fade progress, so the
 * step's space closes as it fades. The child is laid out at
 * its natural height and clipped to the host's bounds
 * (clipChildren defaults true). It holds no animation state
 * of its own — the spinner discipline applied to
 * layout. NO background, NO border, NO stroke, NO padding
 * of its own: a wrapper carrying any of those would draw a
 * box around a step block where the law wants flat chat
 * (change 5, Track B §5.3).
 */
private class FadeHost(ctx: Context, private val scale: Float) : FrameLayout(ctx) {
    override fun onMeasure(wSpec: Int, hSpec: Int) {
        val child = getChildAt(0)
        if (child == null) {
            super.onMeasure(wSpec, hSpec)
            return
        }
        child.measure(wSpec, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED))
        setMeasuredDimension(
            resolveSize(child.measuredWidth, wSpec),
            ceil(child.measuredHeight * scale).toInt()
        )
    }
}

/**
 * vc215 §ICON: THE working icon — the braille spinner
 * (owner pick, settled 2026-12-01: "delete the chat
 * [spinner] and leave the coding one for just chat too" —
 * one icon for chat, coding, debugging, every working
 * surface). It REPLACES the ring spinner entire: the
 * RingSpinnerView class is deleted and every site that
 * wore it wears this. (The tree carried no classic
 * | / — \ frame spinner to delete — the typing dots were
 * retired in vc60; the ring was the shipped working icon,
 * and it is the ring that goes.) The glyph and its colour
 * both derive from SystemClock.uptimeMillis() in onDraw —
 * the frame from [NovaStepsView.railSpinnerFrameAt], the
 * colour from [NovaStepsView.railSpinnerColorAt], turning
 * through her logo's colours at 90ms a frame — so a view
 * recreated by a thread rebuild resumes mid-turn instead
 * of restarting, the clock-drawn discipline of the views
 * it supersedes. While attached it re-invalidates on the
 * animation frame; detaching stops the loop with no
 * bookkeeping. Not private: the activity hosts it too (the
 * working line, the up-top doing-line's mark slot).
 */
class BrailleSpinnerView(ctx: Context) : View(ctx) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT
    }
    @Volatile private var spinning = false

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        paint.textSize = minOf(w, h).toFloat().coerceAtLeast(1f)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val now = SystemClock.uptimeMillis()
        paint.color = NovaStepsView.railSpinnerColorAt(now)
        val frame = NovaStepsView.railSpinnerFrameAt(now)
        val fm = paint.fontMetrics
        val baseline = height / 2f - (fm.ascent + fm.descent) / 2f
        canvas.drawText(frame, width / 2f, baseline, paint)
        if (spinning) postInvalidateOnAnimation()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        spinning = true
        invalidate()
    }

    override fun onDetachedFromWindow() {
        spinning = false
        super.onDetachedFromWindow()
    }
}

/**
 * The thinking header's live dot. vc93 A4-7/A2-2: replaces
 * the AlphaAnimation / startAnimation pair — which had no
 * detach cleanup and restarted at alpha 1.0 on every thread
 * rebuild — with a clock-drawn view: its alpha derives from
 * SystemClock.uptimeMillis() in onDraw on the original
 * 1100ms reverse cycle (1.0 → 0.3 → 1.0 over 2200ms), so a
 * recreated dot resumes in phase. While attached it
 * re-invalidates on the animation frame; detaching stops
 * the loop. Paints the VsCode PULSE colour as a filled circle.
 */
private class PulsingDotView(ctx: Context) : View(ctx) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = NovaTheme.VsCode.PULSE
    }
    @Volatile private var pulsing = false

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val t = SystemClock.uptimeMillis() % 2200L
        val alpha = if (t < 1100L) {
            1.0f - 0.7f * (t / 1100f)
        } else {
            0.3f + 0.7f * ((t - 1100L) / 1100f)
        }
        paint.alpha = (alpha * 255).toInt().coerceIn(0, 255)
        val r = minOf(width, height) / 2f
        if (r > 0f) canvas.drawCircle(width / 2f, height / 2f, r, paint)
        if (pulsing) postInvalidateOnAnimation()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        pulsing = true
        invalidate()
    }

    override fun onDetachedFromWindow() {
        pulsing = false
        super.onDetachedFromWindow()
    }
}

