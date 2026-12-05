package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject

/**
 * NarrationBlockFixture — vc233 RE-FREEZE §NARRATION-BLOCK-ONLY-STAYS
 * (owner, 2026-12-04 19:06 EST: "I want that only and it
 * doesn't disappear").
 *
 * The settled form: a turn's narration stands in the chat
 * as ONE block — the single prose block formed from the
 * turn's thinking episode(s) — and it stays: the block is
 * part of the settled record the rail forms from the
 * persisted episodes, exactly as her steps are. Host proof
 * over the formation seam (NovaStepsView.railLines) on
 * synthetic records in the persisted shape. What it pins:
 *  - a record carrying TWO settled thinking episodes
 *    (the settle merge's extras / ingested results shape)
 *    forms exactly ONE prose line — the block — carrying
 *    both episodes' words in order, standing at the
 *    first episode's place; the steps around it form
 *    their own lines untouched;
 *  - a record with ONE settled thinking episode forms
 *    exactly the shipped prose line, byte-identical
 *    (the merge of one is itself);
 *  - a thinking-ONLY record forms the block alone and
 *    railLines is non-empty — the block stands on the
 *    settled message even when the turn ran no steps
 *    (the talk-only turn of the owner's screenshot);
 *  - an OPEN thinking episode forms the one thought
 *    line (the block still forming) and NO prose line;
 *  - a word-less thinking episode forms nothing.
 *
 * Usage: NarrationBlockFixture <tempdir> <laneRoot>
 */
object NarrationBlockFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun thinking(id: String, text: String, open: Boolean, ts: Long): JSONObject =
        JSONObject().put("kind", "thinking").put("id", id)
            .put("text", text).put("open", open).put("ts", ts)

    private fun step(id: String, icon: String, title: String, ts: Long, settledTs: Long): JSONObject =
        JSONObject().put("kind", "step").put("id", id).put("type", "tool").put("icon", icon)
            .put("title", title).put("doing", title).put("state", "done")
            .put("ts", ts).put("settledTs", settledTs)

    @JvmStatic
    fun main(args: Array<String>) {
        // ---------- two settled thinking episodes: ONE block ----------
        val eps = JSONArray()
            .put(thinking("t1", "First I check the file.", false, 1_000L))
            .put(step("s1", "read", "Read NovaChat.kt", 2_000L, 4_000L))
            .put(thinking("t2", "Then I run the build.", false, 5_000L))
            .put(step("s2", "terminal", "Run the build", 6_000L, 8_000L))
        val lines = NovaStepsView.railLines(eps)
        val prose = lines.filter { it.kind == "prose" }
        val steps = lines.filter { it.kind == "step" }
        check("two settled thinking episodes form exactly ONE prose block", prose.size == 1)
        check("the block carries both episodes' words in order",
            prose.size == 1 && prose[0].text == "First I check the file.\n\nThen I run the build.")
        check("the block stands at the first episode's place (before the first step)",
            lines.isNotEmpty() && lines[0].kind == "prose")
        check("the block wears the first episode's id", prose.size == 1 && prose[0].id == "t1")
        check("both steps still form their own lines", steps.size == 2)

        // ---------- one settled thinking episode: the shipped line, unchanged ----------
        val one = JSONArray()
            .put(thinking("t1", "I will read the skill file, then run the fix.", false, 1_000L))
            .put(step("s1", "read", "Read SKILL.md", 2_000L, 4_000L))
        val oneLines = NovaStepsView.railLines(one)
        val oneProse = oneLines.filter { it.kind == "prose" }
        check("one settled thinking episode forms exactly one prose line", oneProse.size == 1)
        check("the single-episode block is byte-identical to the shipped prose",
            oneProse.size == 1 && oneProse[0].text == "I will read the skill file, then run the fix.")

        // ---------- thinking-only record: the block stands alone ----------
        val talk = JSONArray()
            .put(thinking("t1", "I read the event — a job fails — but not what to do.", false, 1_000L))
        val talkLines = NovaStepsView.railLines(talk)
        check("a thinking-only record forms the block alone (railLines non-empty — it stands settled)",
            talkLines.size == 1 && talkLines[0].kind == "prose")

        // ---------- open episode: the block still forming ----------
        val live = JSONArray()
            .put(thinking("t1", "I am deciding how to read this.", true, 1_000L))
            .put(step("s1", "read", "Read SKILL.md", 2_000L, 0L))
        val liveLines = NovaStepsView.railLines(live)
        check("an open thinking episode forms exactly one thought line",
            liveLines.count { it.kind == "thought" } == 1)
        check("an open thinking episode forms no prose line",
            liveLines.none { it.kind == "prose" })

        // ---------- word-less episode: nothing forms ----------
        val blank = JSONArray()
            .put(thinking("t1", "   ", false, 1_000L))
            .put(step("s1", "read", "Read SKILL.md", 2_000L, 4_000L))
        val blankLines = NovaStepsView.railLines(blank)
        check("a word-less thinking episode forms no narration line",
            blankLines.none { it.kind == "prose" || it.kind == "thought" } && blankLines.size == 1)

        // ---------- whitespace: each episode's words collapse as shipped ----------
        val messy = JSONArray()
            .put(thinking("t1", "First line\nsecond   line", false, 1_000L))
            .put(thinking("t2", "  padded words  ", false, 2_000L))
        val messyProse = NovaStepsView.railLines(messy).filter { it.kind == "prose" }
        check("each episode's words collapse as the shipped prose did, joined as one block",
            messyProse.size == 1 && messyProse[0].text == "First line second line\n\npadded words")

        println("NarrationBlockFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
