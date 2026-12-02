package com.nova.agent

import org.json.JSONObject
import java.io.File
import java.util.Calendar

/**
 * JobCardSortFixture — build 65 §12 (the question→job-card sort
 * fix; owner defect report 2026-11-23 08:52 EST: a pasted test
 * opened a JOB-SETUP card with an invented date).
 *
 * The rule, pinned here at the pure layer (NovaJobCardParse):
 * a job card opens ONLY on an actual order carrying an actual
 * date — a schedule read from the ask's own words. A question
 * is answered, never carded. Pasted text is not an order. No
 * date is ever invented, rolled or defaulted into a prefill:
 * an ask whose only schedule comes from the tomorrow-roll, a
 * daypart default, or a past-time roll opens NO card (it falls
 * through to the cron door / model turn exactly as an
 * unparseable ask does).
 *
 * Cases:
 *  S1 a question is not a job (question sort, incl. a
 *     job-shaped question).
 *  S2 pasted text is not a job (multi-line paste carrying a
 *     job-shaped line).
 *  S3 an order without a word-read date opens no card
 *     (tomorrow-roll, daypart default, past-clock roll).
 *  S4 an order with an actual date opens the card with THAT
 *     date (recurrence from words; tomorrow + clock; a future
 *     bare clock today under the shipped bare-hour reading;
 *     an explicit today).
 *  S5 a claimed card's prefill WHEN is never flagged
 *     defaulted for a one-shot, and its fireAt is exactly the
 *     word-read instant.
 *  S6 source pins: the pure layer's question mirror and the
 *     door's live gate on NovaAnswerStraight.isQuestionLike.
 *
 * Args: [0] = scratch dir (unused), [1] = tree root.
 * Now-anchor: Wed 2026-11-18 (the vc87 fixture's anchor day).
 */
object JobCardSortFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, ok: Boolean, detail: Any? = "") {
        if (ok) { passes++; println("PASS $name") }
        else { failures++; println("FAIL $name $detail") }
    }

    private fun finish() {
        println("JobCardSortFixture: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    private fun at(y: Int, mo: Int, d: Int, h: Int, mi: Int): Long {
        val c = Calendar.getInstance()
        c.set(y, mo - 1, d, h, mi, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    private fun card(raw: String, now: Long): JSONObject = NovaJobCardParse.classify(raw, now)

    @JvmStatic
    fun main(args: Array<String>) {
        val root = if (args.size > 1) args[1] else ""
        val noon = at(2026, 11, 18, 12, 0)
        val evening = at(2026, 11, 18, 19, 0)

        // ---------- S1: a question is not a job ----------
        check("S1 a job-shaped question opens no card",
            !card("What time should I check my email every day?", noon).optBoolean("card"))
        check("S1 a how-question opens no card",
            !card("How do I set a job to check my email at 7?", noon).optBoolean("card"))
        check("S1 a plain question ending in ? opens no card",
            !card("Can you check my email at 6pm tomorrow?", noon).optBoolean("card"))
        check("S1 the question reason is named",
            card("What time should I check my email every day?", noon)
                .optString("reason").contains("question"))

        // ---------- S2: pasted text is not a job ----------
        val paste = "TEST 4 — scheduling\n" +
            "Ask: every day at 7 check my email and report what matters\n" +
            "Expected: a job is created for 7am daily"
        check("S2 a pasted test opens no card", !card(paste, noon).optBoolean("card"))
        check("S2 the paste reason is named",
            card(paste, noon).optString("reason").contains("pasted"))

        // ---------- S3: no word-read date → no card ----------
        check("S3 a bare clock past both readings rolls — no card",
            !card("check my email at 6", evening).optBoolean("card"))
        check("S3 a daypart-default reminder opens no card",
            !card("remind me in the morning to call my wife", noon).optBoolean("card"))
        check("S3 a bare-hour reminder past both readings rolls — no card",
            !card("remind me at 6 to call my wife", evening).optBoolean("card"))
        check("S3 the no-date reason is named",
            card("check my email at 6", evening).optString("reason").contains("no date in the ask"))

        // ---------- S4: an actual date opens the card, with THAT date ----------
        val daily = card("every day at 7 check my email", noon)
        check("S4 a word-read recurrence opens its card",
            daily.optBoolean("card") && daily.optString("type") == "email-check", daily)
        val tomorrow = card("remind me tomorrow at 9am to call my wife", noon)
        check("S4 tomorrow + clock opens a reminder card",
            tomorrow.optBoolean("card") && tomorrow.optString("type") == "reminder", tomorrow)
        val bareToday = card("remind me at 6 to call my wife", noon)
        check("S4 a future bare clock today opens its card (bare-hour reading)",
            bareToday.optBoolean("card") && bareToday.optString("type") == "reminder", bareToday)
        val msg = card("text my wife at 6pm tomorrow: running late", noon)
        check("S4 a dated send opens a message card",
            msg.optBoolean("card") && msg.optString("type") == "message", msg)

        // ---------- S5: the prefill WHEN is the word-read instant ----------
        val p1 = NovaJobCardParse.prefill("remind me tomorrow at 9am to call my wife", noon, false)
        check("S5 tomorrow prefill carries tomorrow 09:00 exactly",
            p1.optBoolean("ok") &&
                p1.optJSONObject("schedule")?.optLong("fireAt") == at(2026, 11, 19, 9, 0) &&
                p1.optJSONObject("fields")?.optJSONObject("when")?.optBoolean("defaulted") == false, p1)
        val p2 = NovaJobCardParse.prefill("remind me at 6 to call my wife", noon, false)
        check("S5 bare-hour prefill carries today 18:00, not defaulted",
            p2.optBoolean("ok") &&
                p2.optJSONObject("schedule")?.optLong("fireAt") == at(2026, 11, 18, 18, 0) &&
                p2.optJSONObject("fields")?.optJSONObject("when")?.optBoolean("defaulted") == false, p2)
        val p3 = NovaJobCardParse.prefill("text my wife at 6pm tomorrow: running late", noon, false)
        check("S5 message prefill carries tomorrow 18:00 exactly",
            p3.optBoolean("ok") &&
                p3.optJSONObject("schedule")?.optLong("fireAt") == at(2026, 11, 19, 18, 0), p3)

        // ---------- S6: source pins ----------
        val parse = File(root, "project/src/com/nova/agent/NovaJobCardParse.java")
            .readText()
        check("S6 the pure layer mirrors the question sort",
            parse.contains("isQuestionShaped") && parse.contains("NovaAnswerStraight.isQuestionLike"))
        check("S6 the pure layer refuses rolled/defaulted dates at classify",
            parse.contains("no date in the ask"))
        val door = File(root, "project/src/com/nova/agent/NovaJobCardDoor.kt").readText()
        check("S6 the door gates on the live question sort",
            door.contains("NovaAnswerStraight.isQuestionLike"))

        finish()
    }
}
