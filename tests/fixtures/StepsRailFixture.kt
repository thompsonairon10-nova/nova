package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * StepsRailFixture — vc214 amendment §STEPS (owner's settled
 * form, 2026-12-01: shaped 13:59–14:21 EST, "Do it" 14:21
 * EST; placement 14:22 EST "This goes inside the chat";
 * governing visibility rule 14:32 EST: "It does disappear
 * cuz u have toggle to show live or not"; no-bubble
 * reaffirmation 14:32 EST: "don't put a bubble around it";
 * the thought addition 14:26 EST: "The thought should tell
 * u what its about to do.. show everything").
 *
 * Host proof of the rail's pure seams (NovaStepsView's rail
 * formation / pacing / spec, NovaUnderLogo.doingLineDress,
 * NovaChatListModel's STEPS item) over synthetic episode
 * records in the persisted shape, plus the house-style
 * source-shape legs pinning the wiring: the STEPS arm and
 * the settled message-row rail in NovaMainActivity, the
 * under-composer toggle writing the ONE standing setting,
 * the doing-line's dot, and the toggle gates.
 *
 * Usage: StepsRailFixture <tempdir> <laneRoot>
 *
 * vc223 §CODEX-STEPS re-forms (owner's Codex verdicts,
 * 2026-12-03): the formation pins below now assert the
 * Codex form at the same seams — the row carries the
 * doing-phrase title only; the substance (range, pattern,
 * URL, counts) rides the tapped step's sheet (the line's
 * breakdown + footer); settled thinking forms prose, not
 * a "Thought for Ns" head; NO batch line and NO totals
 * line form — every step stands on its own line and the
 * tally rides the pill seam (filesSummaryFor). The
 * pacing / spec / doing-line / wiring pins stand as
 * shipped — the machinery under the form is unchanged.
 */
object StepsRailFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun step(
        id: String, type: String = "tool", icon: String, title: String,
        detail: String = "", target: String = "", tell: String = "",
        doing: String = "", state: String = "done",
        ts: Long, settledTs: Long,
        adds: Int? = null, dels: Int? = null,
        sites: List<String> = emptyList(), docs: List<String> = emptyList()
    ): JSONObject {
        val o = JSONObject()
            .put("kind", "step").put("id", id).put("type", type).put("icon", icon)
            .put("title", title).put("detail", detail).put("target", target)
            .put("tell", tell).put("doing", doing).put("state", state)
            .put("ts", ts).put("settledTs", settledTs)
        if (adds != null) o.put("adds", adds)
        if (dels != null) o.put("dels", dels)
        if (sites.isNotEmpty()) o.put("sites", JSONArray(sites))
        if (docs.isNotEmpty()) o.put("docs", JSONArray(docs))
        return o
    }

    private fun thinking(id: String, text: String, open: Boolean, ts: Long): JSONObject =
        JSONObject().put("kind", "thinking").put("id", id).put("text", text)
            .put("open", open).put("ts", ts)

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        fun src(name: String): String =
            File(root, "project/src/com/nova/agent/$name").readText()

        // ---------- formation: one line per action, real objects ----------
        val read = JSONArray().put(
            step("r1", icon = "folder", title = "Read app.js", target = "/work/app.js", ts = 1000, settledTs = 2000)
        )
        check("rail.read-names-file", NovaStepsView.railLines(read).map { it.text } == listOf("Read app.js"))

        val ranged = JSONArray().put(
            step("r2", icon = "folder", title = "Read app.js", detail = "lines 470 to 530", target = "/work/app.js", ts = 1000, settledTs = 2000)
        )
        // vc223: the range rides the sheet (the breakdown);
        // the row is the title alone.
        check("rail.read-line-range", NovaStepsView.railLines(ranged).map { it.text } == listOf("Read app.js") &&
            NovaStepsView.railLines(ranged).first().breakdown.contains("lines 470 to 530"))

        val edit = JSONArray().put(
            step("e1", icon = "edit", title = "Edited store.cjs", target = "/work/store.cjs", ts = 1000, settledTs = 2000, adds = 1, dels = 1)
        )
        val editLines = NovaStepsView.railLines(edit)
        // vc223: the row is the title alone; the file rides
        // under it as the path, the counts ride the sheet's
        // footer — and no totals line forms (the tally is
        // the pill's, filesSummaryFor below).
        check("rail.edit-file-and-counts", editLines.first().text == "Edited store.cjs" &&
            editLines.first().path == "/work/store.cjs" &&
            editLines.first().footer == "Completed · 1 file edited · +1 −1")
        check("rail.edit-totals-at-foot", editLines.size == 1 && editLines.none { it.kind == "totals" })

        val search = JSONArray().put(
            step("s1", icon = "search", title = "Searching the project", detail = "providerSettings|setProviderSettings", ts = 1000, settledTs = 2000)
        )
        // vc223: the pattern rides the sheet (the breakdown).
        check("rail.search-shows-pattern", NovaStepsView.railLines(search).map { it.text } == listOf("Searching the project") &&
            NovaStepsView.railLines(search).first().breakdown.contains("providerSettings|setProviderSettings"))

        val fetch = JSONArray().put(
            step("f1", icon = "fetch", title = "Fetching a page", ts = 1000, settledTs = 2000, sites = listOf("https://example.com/models"))
        )
        // vc223: the URL rides the sheet (the breakdown).
        check("rail.fetch-shows-url", NovaStepsView.railLines(fetch).map { it.text } == listOf("Fetching a page") &&
            NovaStepsView.railLines(fetch).first().breakdown.contains("https://example.com/models"))

        val failed = JSONArray().put(
            step("x1", icon = "folder", title = "Read config.json", state = "fail", ts = 1000, settledTs = 2000)
        )
        check("rail.failure-own-line", NovaStepsView.railLines(failed).map { it.text } == listOf("\"Read\" failed"))

        val waited = JSONArray().put(
            step("w1", icon = "wait", title = "Waiting", ts = 1000, settledTs = 4000)
        )
        // vc223: the seconds ride the sheet's footer.
        check("rail.wait-seconds", NovaStepsView.railLines(waited).map { it.text } == listOf("Waiting") &&
            NovaStepsView.railLines(waited).first().footer == "Completed · 3s")

        val inspecting = JSONArray().put(
            step("i1", icon = "eye", title = "Inspecting app.js settings", doing = "Inspecting app.js settings", ts = 1000, settledTs = 3000)
        )
        // vc223 re-form (supersedes the vc215 timed head):
        // the Codex row carries no seconds — the duration
        // rides the sheet's footer.
        check("rail.timed-head-seconds", NovaStepsView.railLines(inspecting).map { it.text } == listOf("Inspecting app.js settings") &&
            NovaStepsView.railLines(inspecting).first().footer == "Completed · 2s")

        // A step's breakdown is plain text lines carrying what
        // it read / found / changed — tell, path, diff lines.
        val rich = JSONArray().put(
            step(
                "e2", icon = "edit", title = "Edited store.cjs", target = "/work/store.cjs",
                tell = "Fixed the vault key read.", ts = 1000, settledTs = 2000, adds = 1, dels = 1
            ).put("diff", JSONArray(listOf("+ val key = readKey()", "- val key = \"\"")))
        )
        val richLine = NovaStepsView.railLines(rich).first()
        check(
            "rail.breakdown-plain-lines",
            richLine.breakdown.contains("Fixed the vault key read.") &&
                richLine.breakdown.contains("/work/store.cjs") &&
                richLine.breakdown.contains("+ val key = readKey()")
        )

        // Brain/model steps never form lines (the shipped gate).
        val gated = JSONArray()
            .put(step("b1", type = "brain", icon = "brain", title = "Thinking", ts = 1000, settledTs = 2000))
            .put(step("r9", icon = "folder", title = "Read a.js", target = "/w/a.js", ts = 3000, settledTs = 4000))
        check("rail.brain-model-excluded", NovaStepsView.railLines(gated).map { it.text } == listOf("Read a.js"))

        // ---------- the batch: vc223 — no batch line forms ----------
        val batch = JSONArray()
        for (i in 1..5) batch.put(step("br$i", icon = "folder", title = "Read f$i.js", target = "/w/f$i.js", ts = 1000L + i, settledTs = 2000L + i))
        for (i in 1..4) batch.put(step("bs$i", icon = "search", title = "Searching", detail = "p$i", ts = 3000L + i, settledTs = 4000L + i))
        batch.put(step("bl1", icon = "folder", title = "List directory", target = "/w/src", ts = 5000, settledTs = 6000))
        val batchLines = NovaStepsView.railLines(batch)
        // vc223 re-form: NO batch line forms in the Codex
        // form — every step stands on its own line (his
        // standing rule: nothing folded into counts).
        check("rail.batch-one-line", batchLines.size == 10 && batchLines.all { it.kind == "step" })
        check(
            "rail.batch-honest-counts",
            batchLines.map { it.id }.toSet() == (1..5).map { "br$it" }.toSet() + (1..4).map { "bs$it" }.toSet() + "bl1"
        )
        check(
            "rail.batch-tap-names",
            batchLines.any { it.text == "Read f3.js" } &&
                batchLines.first { it.id == "bs2" }.breakdown.contains("p2") &&
                batchLines.any { it.text == "List directory" }
        )

        // A failure inside a batch run: counted on the batch
        // line AND standing on its own line under it.
        val batchFail = JSONArray()
            .put(step("bf1", icon = "folder", title = "Read a.js", target = "/w/a.js", ts = 1000, settledTs = 2000))
            .put(step("bf2", icon = "folder", title = "Read b.js", target = "/w/b.js", state = "fail", ts = 1500, settledTs = 2500))
            .put(step("bf3", icon = "folder", title = "Read c.js", target = "/w/c.js", ts = 2000, settledTs = 3000))
        val bfLines = NovaStepsView.railLines(batchFail)
        check(
            "rail.batch-failure-counted-and-standing",
            bfLines.size == 3 &&
                bfLines.map { it.text } == listOf("Read a.js", "\"Read\" failed", "Read c.js")
        )

        // An all-failed run forms no batch — the failures stand.
        val allFail = JSONArray()
            .put(step("af1", icon = "folder", title = "Read a.js", state = "fail", ts = 1000, settledTs = 2000))
            .put(step("af2", icon = "folder", title = "Read b.js", state = "fail", ts = 1500, settledTs = 2500))
        check(
            "rail.all-failed-no-batch",
            NovaStepsView.railLines(allFail).map { it.text } == listOf("\"Read\" failed", "\"Read\" failed")
        )

        // ---------- the thought: prospective and complete ----------
        val plan = JSONArray()
            .put(
                thinking(
                    "t1",
                    "First I will read the settings files. Then I will search for the provider wiring. Then I will fix the store and verify the build.",
                    open = false, ts = 1000
                )
            )
            .put(step("p1", icon = "folder", title = "Read app.js", target = "/w/app.js", ts = 30000, settledTs = 31000))
        val planLines = NovaStepsView.railLines(plan)
        // vc223 re-form: settled thinking forms PROSE — her
        // whole plan in her own words, no "Thought for Ns"
        // head anywhere in the formation.
        check("rail.thought-first", planLines[0].kind == "prose")
        check("rail.thought-seconds", planLines.none { it.text.startsWith("Thought for") })
        check(
            "rail.thought-plan-complete",
            planLines[0].text.contains("read the settings files") &&
                planLines[0].text.contains("search for the provider wiring") &&
                planLines[0].text.contains("fix the store")
        )
        val openThink = JSONArray().put(thinking("t2", "Working it out.", open = true, ts = 1000))
        // vc215 §STEPS-VSCODE reshape: a thinking episode carrying her
        // words forms a PROSE line in her own words (repeated
        // "Thought for Ns" heads retired); the bare "Thinking" head is
        // the empty-words form (steadyDoingLine's fallback).
        check("rail.thought-open", NovaStepsView.railLines(openThink)[0].kind == "prose" &&
            NovaStepsView.railLines(openThink)[0].text == "Working it out.")

        // ---------- pacing: lines land at a reading pace ----------
        val burst = JSONArray()
            .put(step("q1", icon = "edit", title = "Edited a.js", target = "/w/a.js", ts = 4000, settledTs = 5000, adds = 1, dels = 0))
            .put(step("q2", icon = "fetch", title = "Fetching", ts = 4000, settledTs = 5000, sites = listOf("https://x.example/")))
            .put(step("q3", icon = "wait", title = "Waiting", ts = 4000, settledTs = 5000))
        val reveals = NovaStepsView.railRevealTimes(burst)
        // vc218 §STEP-PACE (RP-218-P1): the in-chat rail rides
        // the faster chat pace now — the default reveal spacing
        // is RAIL_CHAT_PACE_MS, named at 600.
        check(
            "rail.pace-spaced",
            reveals.size >= 3 && reveals[1] - reveals[0] == NovaStepsView.RAIL_CHAT_PACE_MS &&
                reveals[2] - reveals[1] == NovaStepsView.RAIL_CHAT_PACE_MS
        )
        check("rail.pace-visible-count", NovaStepsView.railVisibleLines(burst, 5000).size == 1)
        check("rail.pace-next-reveal", NovaStepsView.railNextRevealMs(burst, 5000) == 5000L + NovaStepsView.RAIL_CHAT_PACE_MS)
        check(
            // vc230 §STEP-DWELL (owner's settled word, 2026-12-05) +
            // vc233 §STEPS-STEADY (2026-12-06, "Top should be 3 second
            // / Bottom 3 second"): the in-chat pace is the 3000 ms
            // dwell — one clock for both surfaces.
            "pace.chat-named-3000",
            NovaStepsView.RAIL_CHAT_PACE_MS == 3000L && NovaStepsView.railSpec().paceMs == 3000L
        )
        check(
            "pace.standing-1200-kept",
            NovaStepsView.RAIL_PACE_MS == 1200L &&
                NovaStepsView.railRevealTimes(burst, NovaStepsView.RAIL_PACE_MS).let { slow ->
                    slow.size >= 3 && slow[1] - slow[0] == 1200L && slow[2] - slow[1] == 1200L
                }
        )
        // The dwell (3000) is slower than the standing pace now — the
        // property that stands is the SPACING: each line lands exactly
        // one dwell after the previous, under either pace.
        check(
            "pace.chat-dwell-spaced",
            reveals.size >= 3 && reveals[0] == 5000L &&
                reveals[1] == 8000L && reveals[2] == 11000L &&
                NovaStepsView.railNextRevealMs(burst, 5000) == 8000L
        )

        // ---------- totals: per-file lines, counts summed ----------
        val totals = JSONArray()
            .put(step("u1", icon = "edit", title = "Edited a.js", target = "/w/a.js", ts = 1000, settledTs = 2000, adds = 1, dels = 1))
            .put(step("u2", icon = "edit", title = "Edited a.js", target = "/w/a.js", ts = 3000, settledTs = 4000, adds = 2, dels = 0))
            .put(step("u3", icon = "edit", title = "Edited b.js", target = "/w/b.js", ts = 5000, settledTs = 6000, adds = 3, dels = 2))
        val totalsLines = NovaStepsView.railLines(totals)
        // vc223 re-form: no totals line forms; the tally
        // rides the pill seam — the same accounting.
        check(
            "rail.totals-line",
            totalsLines.none { it.kind == "totals" } &&
                NovaStepsView.filesSummaryFor(totals) == Triple(2, 6, 3)
        )
        check(
            "rail.totals-per-file",
            NovaStepsView.perFileLines(totals) == listOf("a.js +3 −1", "b.js +3 −2")
        )

        // ---------- the render spec: flat, no bubble, no box ----------
        val spec = NovaStepsView.railSpec()
        check("rail.spec-no-bubble", !spec.bubble)
        check("rail.spec-no-connector", !spec.connectorLine)
        check("rail.spec-breakdown-unboxed", !spec.breakdownBoxed)
        check("rail.spec-pace", spec.paceMs > 0L)
        check("rail.spec-toggle-key", spec.toggleKey == "showWorkLive")
        val dress = NovaUnderLogo.doingLineDress()
        // vc216 amendment 3 §TOP-BUBBLE gate-expectation
        // correction (owner's word, 2026-12-01 21:45 EST —
        // "Add a bubble around the steps on top" — supersedes
        // his 14:21 "no bubble" word of the same day): the
        // doing-line's dress is the BUBBLE with its dot again,
        // so this leg re-pins from bare-with-dot to
        // bubble-with-dot. The dot's terms stand (it is the
        // braille spinner, next leg).
        // vc233 §STEPS-ATTACHED: the bubble stays, the dot left with
        // the logo-attachment reshape — the doing-line's dress is the
        // bare bubble attached to the word.
        check("rail.doingline-bubble-no-dot", dress.bubble && !dress.dot)

        // ---------- the list model: the toggle governs ----------
        fun input(turnLive: Boolean, stepsVersion: Long) = NovaChatListModel.Input(
            chatId = "c1", messages = emptyList(),
            turnLive = turnLive, thinkingVersion = 0L, streamVersion = 0L,
            diffsVersion = 0L, stepsVersion = stepsVersion
        )
        val liveOn = NovaChatListModel.buildItems(input(turnLive = true, stepsVersion = 7L))
        check(
            "rail.model-on-stands",
            liveOn.any { it.kind == NovaChatListModel.Kind.STEPS } &&
                liveOn.none { it.kind == NovaChatListModel.Kind.WORKING }
        )
        // Toggle off mid-job: no rail item; the working line
        // stands — the job continues (his 14:32 EST rule).
        val liveOff = NovaChatListModel.buildItems(input(turnLive = true, stepsVersion = 0L))
        check(
            "rail.model-off-mid-job",
            liveOff.none { it.kind == NovaChatListModel.Kind.STEPS } &&
                liveOff.any { it.kind == NovaChatListModel.Kind.WORKING }
        )
        // Settled: no tail item either way — the settled rail
        // rides the turn's own message row (source legs below).
        val settled = NovaChatListModel.buildItems(input(turnLive = false, stepsVersion = 0L))
        check(
            "rail.model-settled-no-tail",
            settled.none { it.kind == NovaChatListModel.Kind.STEPS } &&
                settled.none { it.kind == NovaChatListModel.Kind.WORKING }
        )

        // ---------- source shape: the wiring stands ----------
        val mainSrc = src("NovaMainActivity.kt")
        val stepsViewSrc = src("NovaStepsView.kt")
        check("rail.wire-steps-arm", mainSrc.contains("NovaChatListModel.Kind.STEPS ->"))
        check("rail.wire-railview-calls", mainSrc.split("NovaStepsView.railView").size - 1 >= 2)
        // vc224 §STEPS-STAY re-form: the settled rail is the
        // job's record — it renders from the message's
        // persisted record WITHOUT the vc214 switch gate
        // (his build-32 phone report: the steps disappeared
        // at the finish; the gate's removal and the record's
        // standing are StepsStayFixture's pins — here the
        // record read itself is what stands).
        check(
            "rail.wire-settled-stands-as-record",
            mainSrc.contains("m.optJSONArray(\"episodes\") ?: m.optJSONArray(\"steps\")") &&
                mainSrc.contains("NovaStepsView.railView(")
        )
        check(
            "rail.wire-live-gated-by-toggle",
            mainSrc.contains("turnLive && NovaPhoneHands.savedLive()")
        )
        check(
            "rail.wire-toggle-row",
            mainSrc.contains("refreshWorkLiveRow") &&
                mainSrc.contains("NovaPhoneHands.setSavedLive(newOn)") &&
                mainSrc.contains("\"Show her work live\"")
        )
        // vc215 gate-expectation correction (§ICON, owner's
        // settled form 2026-12-01): the doing-line's mark is
        // the braille spinner in the icon host — the ONE
        // working icon — where 122 seated the still dot (the
        // NovaUi.circle construction). The dress seam's terms
        // stand (rail.doingline-bubble-with-dot above:
        // bubble true since vc216 amendment 3, dot true —
        // the dot IS this spinner now).
        check(
            "rail.wire-doingline-spinner",
            mainSrc.contains("underLogoIconHost?.addView(BrailleSpinnerView(this), spinLp)")
        )
        check(
            "rail.wire-no-boxed-breakdown",
            !stepsViewSrc.substringAfter("fun railView").contains("terminalBlockView") &&
                !stepsViewSrc.substringAfter("fun railView").contains("editorBlockView")
        )

        if (failures == 0) {
            println("STEPSRAIL FIXTURE: ALL PASS")
        } else {
            println("STEPSRAIL FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
