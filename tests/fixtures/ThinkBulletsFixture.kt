package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * ThinkBulletsFixture — host proof for the thinking-bullets
 * lane (2026-11-23; owner order 2026-11-23 13:34 EST: the
 * thinking display made bullet points — "I mean make be
 * bullet points"; AMENDED the same day, 13:37 EST: "its
 * still giving alot of lines i just want the summary of
 * it" — the display is a SUMMARY in bullet form, not the
 * whole stream bulleted).
 *
 * The change is presentation only, at the ONE render seam
 * (NovaStepsView.thinkingRecordView — the function both the
 * live THINKING list item and the settled message view build
 * through). Her full thinking still happens underneath and
 * stands whole in storage; only the display condenses, by
 * the FIRST–SPREAD–LAST rule the seam names.
 *
 * THINKING-OUT AMENDMENT (2026-11-27; owner order
 * 2026-11-27 02:58 EST — the thinking box is taken out of
 * the chat messages): both chat positions that built
 * through the seam are removed; the seam and the bullet
 * machinery stand as the kept record's machinery, and the
 * wiring leg below is re-pinned to ZERO call sites. Every
 * other leg stands as written.
 *
 * Behavioural half: the pure seams the renderer itself
 * consumes (thinkingSentences / thinkingBulletItems /
 * thinkingBulletLine / thinkingBulletGlyph) driven over
 * synthetic episode records in the persisted shape.
 * Source-shape half, in the house style: the wiring itself
 * is pinned — bullet rows in the seam, no label, no fade,
 * regular full-strength text, the answer path and the kind
 * filter untouched, storage never rewritten.
 */
object ThinkBulletsFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            println("FAIL $name")
            failures++
        }
    }

    private fun thinking(id: String, text: String, open: Boolean = false): JSONObject =
        JSONObject().put("kind", "thinking").put("id", id).put("text", text).put("open", open)

    /** Episodes carrying the given sentences, three to an
     * episode, in the persisted shape. */
    private fun streamOf(sentences: List<String>): JSONArray {
        val eps = JSONArray()
        sentences.chunked(3).forEachIndexed { i, chunk ->
            eps.put(thinking("t$i", chunk.joinToString(" ")))
        }
        return eps
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        fun src(name: String): String =
            File(root, "project/src/com/nova/agent/$name").readText()
        val stepsViewSrc = src("NovaStepsView.kt")
        val mainSrc = src("NovaMainActivity.kt")
        val chatSrc = src("NovaChat.kt")
        val recordRegion = stepsViewSrc
            .substringAfter("fun thinkingRecordView").substringBefore("fun episodesView")

        // ---------- behaviour: candidates (split + dedupe) ----------
        val eps = JSONArray()
            .put(thinking("t1", "First I checked the bridge road. The bridge road is closed."))
            .put(JSONObject().put("kind", "step").put("id", "s1").put("type", "tool"))
            .put(thinking("t2", "First I checked the bridge road. The tile route is open, so I drove the screen."))
            .put(thinking("t3", ""))
            .put(thinking("t4", "null"))
        check(
            "candidates: the record splits into sentences in order — steps, blanks and literal-null records contribute none",
            NovaStepsView.thinkingSentences(eps) == listOf(
                "First I checked the bridge road.",
                "The bridge road is closed.",
                "The tile route is open, so I drove the screen."
            )
        )
        check(
            "candidates: a repeated sentence is deduped — the same move never appears twice in a summary",
            NovaStepsView.thinkingSentences(eps).count { it == "First I checked the bridge road." } == 1
        )
        check(
            "glyph: the bullet of record is a single plain bullet character",
            NovaStepsView.thinkingBulletGlyph() == "•" && NovaStepsView.thinkingBulletGlyph().length == 1
        )
        check(
            "caps: three summary bullets stand for a turn, four is the absolute most",
            NovaStepsView.thinkingSummarySoftCap() == 3 && NovaStepsView.thinkingSummaryHardCap() == 4
        )

        // ---------- behaviour: a short stream renders as-is ----------
        val short = streamOf(listOf("Checking the adapter road first.", "The adapter answered, so the flip is next."))
        check(
            "short stream: two thoughts render as exactly two bullets, word for word — never padded",
            NovaStepsView.thinkingBulletItems(short) == listOf(
                "Checking the adapter road first.",
                "The adapter answered, so the flip is next."
            )
        )
        check(
            "short stream: an empty record renders no bullets at all",
            NovaStepsView.thinkingBulletItems(JSONArray()).isEmpty() &&
                NovaStepsView.thinkingBulletItems(
                    JSONArray().put(JSONObject().put("kind", "step").put("id", "s1"))
                ).isEmpty()
        )
        val liveEarly = JSONArray().put(thinking("t1", "First I checked", open = true))
        val liveLater = JSONArray().put(thinking("t1", "First I checked the bridge road.", open = true))
        check(
            "short stream live: a growing open thought stays ONE bullet whose text grows in place",
            NovaStepsView.thinkingBulletItems(liveEarly) == listOf("First I checked") &&
                NovaStepsView.thinkingBulletItems(liveLater) == listOf("First I checked the bridge road.")
        )

        // ---------- behaviour: the summary rule (FIRST–SPREAD–LAST) ----------
        val mid = (1..6).map { "Move number $it on the road." }
        check(
            "summary: a six-line stream condenses to THREE bullets — first, middle, last",
            NovaStepsView.thinkingBulletItems(streamOf(mid)) == listOf(mid.first(), mid[3], mid.last())
        )
        val long = (1..15).map { "Step thought number $it along the way." }
        val longBullets = NovaStepsView.thinkingBulletItems(streamOf(long))
        check(
            "summary: a fifteen-line stream condenses to at most the hard cap — exactly four bullets",
            longBullets.size == NovaStepsView.thinkingSummaryHardCap() && longBullets.size <= 4
        )
        check(
            "summary: the long-stream bullets are the spread — first, one-third, two-thirds, last",
            longBullets == listOf(long[0], long[5], long[10], long[14])
        )
        val twelve = (1..12).map { "Emitted line number $it of the stream." }
        check(
            "summary: a twelve-line stream renders no more than four bullets",
            NovaStepsView.thinkingBulletItems(streamOf(twelve)).size in 1..4
        )

        // ---------- behaviour: one short line per bullet ----------
        val longSentence = "I am walking the whole settings tree one page at a time and reading every " +
            "single toggle state back from the system so the summary she files matches the phone exactly."
        val cut = NovaStepsView.thinkingBulletLine(longSentence)
        check(
            "one line: an over-long sentence is cut at a word boundary inside the cap and closed with an ellipsis",
            longSentence.length > NovaStepsView.thinkingBulletMaxChars() &&
                cut.length <= NovaStepsView.thinkingBulletMaxChars() + 1 && cut.endsWith("…") &&
                !cut.dropLast(1).endsWith(" ")
        )
        check(
            "one line: a sentence inside the cap stands whole, untouched",
            NovaStepsView.thinkingBulletLine("The flip is next.") == "The flip is next."
        )

        // ---------- behaviour: the bullets stay at turn end ----------
        val liveSet = streamOf(long)
        val settledSet = streamOf(long)
        check(
            "bullets persist: the settled record yields the SAME summary bullets as the live snapshot — nothing is retired at settle",
            NovaStepsView.thinkingBulletItems(liveSet) == NovaStepsView.thinkingBulletItems(settledSet)
        )

        // ---------- behaviour: storage is never rewritten ----------
        val before = eps.toString()
        NovaStepsView.thinkingBulletItems(eps)
        NovaStepsView.thinkingTexts(eps)
        check(
            "storage untouched: condensing for display leaves every stored episode byte-identical (the summary lives in the view only)",
            eps.toString() == before &&
                eps.getJSONObject(0).optString("text") ==
                "First I checked the bridge road. The bridge road is closed."
        )
        check(
            "reasoning not cut: the full record still reads back whole through thinkingTexts — only the display condenses",
            NovaStepsView.thinkingTexts(streamOf(long)).joinToString(" ").split(Regex("(?<=[.!?])\\s+")).size == 15
        )

        // ---------- source shape: the seam builds bullet rows ----------
        check(
            "seam: thinkingRecordView iterates the SUMMARY bullets and draws the glyph of record",
            recordRegion.contains("for (t in thinkingBulletItems(episodes))") &&
                recordRegion.contains("NovaUi.text(act, thinkingBulletGlyph(), 16f, NovaTheme.chatInk())") &&
                !recordRegion.contains("for (t in thinkingTexts(episodes))")
        )
        check(
            "seam: each item is a horizontal row — bullet first, words second in a weight-1 column (hanging indent)",
            recordRegion.contains("row.orientation = LinearLayout.HORIZONTAL") &&
                recordRegion.indexOf("row.addView(bullet)") >= 0 &&
                recordRegion.indexOf("row.addView(bullet)") < recordRegion.lastIndexOf("row.addView(") &&
                recordRegion.contains("LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)")
        )
        check(
            "seam: the candidates read stands on thinkingTexts — the one record read, no second store",
            stepsViewSrc.substringAfter("fun thinkingSentences")
                .substringBefore("fun thinkingBulletItems")
                .contains("for (t in thinkingTexts(episodes))")
        )

        // ---------- source shape: the standing form otherwise unchanged ----------
        check(
            "form: NO label on the thinking surface — no header, no caption, no announcement (owner, 2026-11-22 18:07 EST stands)",
            !recordRegion.contains("doorHeaderView") && !recordRegion.contains("\"Thinking\"")
        )
        check(
            "form: the thinking renders in REGULAR full-strength text — chat ink at body size, never muted, dimmed or italic",
            recordRegion.contains("NovaTheme.chatInk()") && !recordRegion.contains("theme.muted") &&
                !recordRegion.contains("ITALIC")
        )
        check(
            "form: the thinking section never consults the fade machinery — no hold clock, no fade window retires the bullets",
            recordRegion.substringBefore("return col")
                .let { !it.contains("fadePending") && !it.contains("STEP_FADE_HOLD") && !it.contains("blockSequence") }
        )
        check(
            // THINKING-OUT RE-PIN (thinking-out lane, 2026-11-27;
            // owner order 2026-11-27 02:58 EST — "take out the
            // thinking box from the chat messages"): the box's
            // two chat positions are REMOVED — the live THINKING
            // list item is no longer emitted and messageView no
            // longer adds the record above her bubble — so the
            // activity carries ZERO thinkingRecordView call
            // sites. The builder and the bullet seams it
            // consumes stand in NovaStepsView as the kept
            // record's machinery (the legs above pin them
            // unchanged). Was: exactly two call sites (live
            // item + settled message).
            "wiring: thinkingRecordView has ZERO call sites in the chat (thinking-out re-pin 2026-11-27) — the box is out; the record machinery stands",
            mainSrc.split("NovaStepsView.thinkingRecordView(this").size - 1 == 0
        )
        check(
            "answers unchanged: her answers and the stream still render through NovaMark, and the bullet seam never enters the answer path",
            mainSrc.contains("NovaMark.apply(NovaCodeDisplayPolicy.streamingText(NovaChat.streamingText))") &&
                !mainSrc.contains("thinkingBulletItems") && !mainSrc.contains("thinkingBulletGlyph")
        )
        check(
            "filter untouched: the kind filter still gates every thinking write in NovaChat, and the renderer does no filtering of its own",
            chatSrc.contains("NovaThinkingFilter.StreamFilter()") &&
                !stepsViewSrc.contains("NovaThinkingFilter")
        )
        check(
            "step pill untouched: the step-line builder still stands in NovaMainActivity (buildWorkingLine) and the bullets seam names no step view",
            mainSrc.contains("NovaChatListModel.Kind.WORKING -> buildWorkingLine()") &&
                !recordRegion.contains("buildWorkingLine") && !recordRegion.contains("stepView")
        )

        if (failures == 0) {
            println("THINK-BULLETS FIXTURE: ALL PASS")
        } else {
            println("THINK-BULLETS FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
