package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * StepsPortFixture — the 137 steps port's behavior checks,
 * rewritten from the port's seams after the original was
 * swept with /tmp (owner's road, 2026-12-05: push only
 * after compile + open, close, and settle checks pass).
 *
 * Host proof over the ported formation seams in
 * NovaStepsView (deepStepText / specificStepName /
 * stepSourceDetail / chatLineText / stepDetailLines /
 * liveStepLine / railLines) on synthetic records in the
 * persisted emit shape, plus source pins for the view
 * behavior that formation alone cannot prove:
 *  - OPEN: a step's detail stands only inside its folded
 *    dropdown — the dropdown row carries no preview copy,
 *    and the detail views are added only in the open
 *    branch of stepRowView; a tap on the row calls
 *    onToggle with the line's id.
 *  - CLOSE: the toggle is the same tap road (the
 *    expansion stamp is a pure fold of membership, so a
 *    second tap removes the id and the detail branch
 *    closes); stepDetailLines itself is stateless.
 *  - SETTLE: the settled formation holds every step
 *    exactly once (railLines / railVisibleLines at the
 *    end of time), and the live selection stands one
 *    line at a time while the job runs (liveStepLine).
 *
 * vc233 re-pins (owner, 2026-12-06 — build 141, the
 * steady 4-word form): four pins below are re-formed
 * and NAMED at their sites — the up-top drive's seam
 * (deepStepText → stepLineText), the dwell figure
 * (4000 → 3000, both clocks), and the up-top fade pin
 * (the 600 ms fade → its absence). The new form's own
 * pins live in StepsSteadyFixture, beside this one.
 *
 * vc230 re-pins (owner's settled words, 2026-12-05 —
 * build 138, the five fixes + leg 6): the LIVE / SETTLE
 * legs below are re-pinned to the new formation —
 *  - the live legs run on NON-research steps (the
 *    §RESEARCH-PROGRESS fold makes 2+ web searches one
 *    section by design, so the old search-shaped legs
 *    could not count steps), under the new ~4 s dwell
 *    (RAIL_CHAT_PACE_MS 600 → 4000);
 *  - SETTLE splits in two: the RECORD formation
 *    (railLines / railVisibleLines at the end of time)
 *    still holds every step exactly once — that is the
 *    record — while what STANDS settled
 *    (railStandingStepLines, record closed) is NO step
 *    lines at all; the record stands only behind the
 *    pill's tap (record open);
 *  - new pins: (a) the dwell constant, both places;
 *    (b) the showing line's single-line constraint, top
 *    + chat, with the full text in the dropdown detail;
 *    (c) the live formation renders exactly one line
 *    while 3+ steps exist; (d) the settled formation
 *    renders no step lines; (e) the chat loop's bounds —
 *    no round-count stop remains, the 300 s stop stands.
 *
 * Usage: StepsPortFixture <tempdir> <checkoutRoot>
 */
object StepsPortFixture {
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

    private fun rec(
        id: String, icon: String, title: String, doing: String,
        state: String = "done", detail: String = "", target: String = "",
        ts: Long = 1_000L, settledTs: Long = 2_000L,
        extra: (JSONObject) -> Unit = {}
    ): JSONObject {
        val o = JSONObject()
            .put("kind", "step").put("id", id).put("type", "tool").put("icon", icon)
            .put("title", title).put("doing", doing).put("state", state)
            .put("ts", ts).put("settledTs", settledTs)
        if (detail.isNotEmpty()) o.put("detail", detail)
        if (target.isNotEmpty()) o.put("target", target)
        extra(o)
        return o
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        val viewSrc = src("NovaStepsView.kt")
        val mainSrc = src("NovaMainActivity.kt")

        // ---------- records, in the emit sites' shapes ----------
        val query = "nova self build refusal"
        val searchSettled = rec(
            "w1", "search", "Search the web", "Searching the web",
            detail = query
        ) { it.put("sites", JSONArray().put("https://github.com/search?q=nova")) }
        val searchRunning = rec(
            "w2", "search", "Search the web", "Searching the web",
            state = "running", detail = query, settledTs = 0L
        )
        val fetch = rec(
            "w3", "fetch", "Fetch a page", "Fetching that page",
            detail = "https://example.com/a/b"
        )
        val read = rec(
            "w4", "book", "Read WORK-LOOP-OF-RECORD.md", "Reading the work loop",
            detail = "lines 10 to 40", target = "/home/nova/WORK-LOOP-OF-RECORD.md"
        )
        val fileSearch = rec(
            "w5", "folder", "Files: search", "",
            detail = "/sdcard/Documents"
        )
        val cmd = "git clone --depth 1 https://github.com/x/y"
        val terminal = rec(
            "w6", "terminal", "Run git clone", "Running that in the terminal",
            detail = cmd
        )
        val editUi = rec(
            "w7", "edit", "Edit LoginScreen.kt", "Editing display",
            target = "/app/src/LoginScreen.kt"
        ) { it.put("adds", 12).put("dels", 3) }
        val bareSearch = rec("w8", "search", "Search the web", "Searching the web")

        // ---------- leg 1: the deep-wording table (up top) ----------
        check("DEEP web search settled: site + query",
            NovaStepsView.deepStepText(searchSettled) ==
                "Searching github.com for '$query'")
        check("DEEP web search running: query form, no host yet",
            NovaStepsView.deepStepText(searchRunning) == "Searching for '$query'")
        check("DEEP fetch: the real page",
            NovaStepsView.deepStepText(fetch) == "Fetching https://example.com/a/b")
        check("DEEP read: the real file",
            NovaStepsView.deepStepText(read) ==
                "Reading /home/nova/WORK-LOOP-OF-RECORD.md")
        check("DEEP file search: the path",
            NovaStepsView.deepStepText(fileSearch) == "Searching /sdcard/Documents")
        check("DEEP terminal: the recorded command",
            NovaStepsView.deepStepText(terminal) == "Running $cmd")
        check("DEEP edit: the part and the file",
            NovaStepsView.deepStepText(editUi) == "Editing display · LoginScreen.kt")
        check("DEEP no specific target: empty, never a category word",
            NovaStepsView.deepStepText(bareSearch) == "")

        // ---------- leg 3: both wordings on the chat line ----------
        val joined = NovaStepsView.RailLine(
            id = "j1", kind = "step", text = "Searching the web",
            breakdown = emptyList(), state = "done", specific = "github.com"
        )
        check("CHAT both wordings joined",
            NovaStepsView.chatLineText(joined) == "Searching the web · github.com")
        check("CHAT specific already named: generic alone",
            NovaStepsView.chatLineText(joined.copy(text = "Searching github.com")) ==
                "Searching github.com")
        check("CHAT no specific: generic alone",
            NovaStepsView.chatLineText(joined.copy(specific = "")) ==
                "Searching the web")

        // carriage through formation: one record forms all three fields
        val formed = NovaStepsView.railLines(JSONArray().put(searchSettled))
        check("CHAT formation carries deepText / specific / sourceDetail",
            formed.size == 1 &&
                formed[0].deepText == "Searching github.com for '$query'" &&
                formed[0].specific == "github.com" &&
                formed[0].sourceDetail == query)

        // ---------- the dropdown: exactly once, never doubling ----------
        val dup = NovaStepsView.RailLine(
            id = "d1", kind = "step", text = "Reading the work loop",
            breakdown = listOf(
                "Found 3 sections", "Found 3 sections",
                "Reading the work loop",
                "/home/nova/WORK-LOOP-OF-RECORD.md, lines 10 to 40"
            ),
            state = "done",
            path = "/home/nova/WORK-LOOP-OF-RECORD.md",
            substance = "Found 3 sections",
            sourceDetail = "/home/nova/WORK-LOOP-OF-RECORD.md, lines 10 to 40"
        )
        val dd = NovaStepsView.stepDetailLines(dup)
        check("DROP detail lines stand exactly once, in order",
            dd == listOf(
                "/home/nova/WORK-LOOP-OF-RECORD.md, lines 10 to 40",
                "Found 3 sections"
            ))
        check("DROP no line doubles the title or the joined chat text",
            dd.none {
                it == dup.text || it == NovaStepsView.chatLineText(dup) || it == dup.path
            })
        val noDetail = NovaStepsView.RailLine(
            id = "d2", kind = "step", text = "Saving your reminder",
            breakdown = emptyList(), state = "done"
        )
        check("DROP a step with no detail wears no dropdown",
            NovaStepsView.stepDetailLines(noDetail).isEmpty())

        // ---------- live: one line at a time ----------
        // vc230 re-pin: NON-research steps (reads) — 2+
        // web searches fold into the one research section
        // by design (§RESEARCH-PROGRESS), so they cannot
        // count steps here. Reveal instants under the
        // dwell (3000 ms since vc233): s1 at 1000, s2 at
        // 4000 (its own 2000 held to the dwell), s3 at
        // 7000 — the probe instants below (2500 / 5000 /
        // 9000) read the same standings under either
        // figure.
        fun stepAt(id: String, ts: Long): JSONObject = rec(
            id, "book", "Read a file", "Reading the file",
            detail = "lines 1 to 9", target = "/work/$id.md",
            ts = ts, settledTs = ts
        )
        val eps = JSONArray()
            .put(stepAt("s1", 1_000L)).put(stepAt("s2", 2_000L)).put(stepAt("s3", 3_000L))
        check("LIVE nothing revealed yet: no live line",
            NovaStepsView.liveStepLine(eps, 500L) == null)
        check("LIVE mid-job: only the current (last revealed) step stands",
            NovaStepsView.liveStepLine(eps, 2_500L)?.id == "s1" &&
                NovaStepsView.liveStepLine(eps, 5_000L)?.id == "s2" &&
                NovaStepsView.liveStepLine(eps, 9_000L)?.id == "s3")
        check("LIVE first instant: the first step stands",
            NovaStepsView.liveStepLine(eps, 1_000L)?.id == "s1")
        // (c) the live formation renders exactly one line
        // while 3+ steps exist.
        check("LIVE formation stands exactly one line while 3 steps exist",
            NovaStepsView.railStandingStepLines(eps, 5_000L, false).map { it.id } ==
                listOf("s2") &&
                NovaStepsView.railStandingStepLines(eps, 9_500L, false).size == 1)

        // ---------- settle: the record holds, nothing stands ----------
        val settled = NovaStepsView.railLines(eps)
        check("RECORD formation holds every step exactly once",
            settled.count { it.kind == "step" } == 3 &&
                settled.map { it.id }.distinct().size == 3)
        val atEnd = NovaStepsView.railVisibleLines(eps, Long.MAX_VALUE)
        check("RECORD end-of-time read: all steps, each once",
            atEnd.count { it.kind == "step" } == 3 &&
                atEnd.map { it.id }.distinct().size == 3)
        // (d) the settled formation renders NO step lines
        // (closing words + the files-changed pill only);
        // the record stands only behind the pill's tap.
        check("SETTLE formation stands no step lines (record closed)",
            NovaStepsView.railStandingStepLines(eps, Long.MAX_VALUE, false).isEmpty())
        check("SETTLE record stands whole behind the pill's tap (record open)",
            NovaStepsView.railStandingStepLines(eps, Long.MAX_VALUE, true)
                .map { it.id } == listOf("s1", "s2", "s3") &&
                !NovaStepsView.railRecordOpen(emptySet()) &&
                NovaStepsView.railRecordOpen(setOf(NovaStepsView.RAIL_RECORD_KEY)))

        // ---------- OPEN / CLOSE source pins ----------
        val rowStart = viewSrc.indexOf(
            "private fun stepRowView(\n        act: NovaMainActivity,\n        line: RailLine,")
        val rowEnd = viewSrc.indexOf("fun railView(", rowStart)
        val row = if (rowStart >= 0 && rowEnd > rowStart)
            viewSrc.substring(rowStart, rowEnd) else ""
        check("PIN stepRowView found", row.isNotEmpty())
        // spinner LEFT: the spinner is added to the row before
        // the title text is formed into it.
        check("PIN spinner rides the LEFT of the running step",
            row.indexOf("BrailleSpinnerView(act)") in 0 until
                row.indexOf("chatLineText(line)").coerceAtLeast(1))
        // the dropdown row itself: "Details" + chevron only —
        // no preview copy of the detail on the row.
        val dropSeg = row.substringAfter("val dropRow = LinearLayout(act)", "")
            .substringBefore("root.addView(dropRow, dropLp)")
        check("PIN dropdown row carries no preview copy (label + chevron only)",
            dropSeg.contains("\"Details\"") &&
                !dropSeg.contains("stepDetailLines") &&
                !dropSeg.contains("sourceDetail"))
        // OPEN: detail views are added only inside the open branch.
        val openIdx = row.indexOf("if (open) {")
        val toggleIdx = row.indexOf("root.setOnClickListener")
        val openSeg = if (openIdx >= 0 && toggleIdx > openIdx)
            row.substring(openIdx, toggleIdx) else ""
        check("PIN detail stands only inside the open branch",
            openSeg.contains("root.addView(dv)") &&
                !row.substring(0, openIdx.coerceAtLeast(0)).contains("addView(dv)"))
        // the tap toggle road: one tap handler, onToggle with the id.
        check("PIN tap toggles through onToggle(line.id)",
            row.contains("root.setOnClickListener { onToggle(line.id) }"))
        // CLOSE is the same road: the expansion stamp is a pure
        // fold of membership, so removing the id re-stamps the row.
        check("PIN expansion stamp folds membership (tap again closes)",
            viewSrc.contains("expandedKeys.contains(line.id)"))
        // LIVE render (vc230 re-pin): the rail renders only
        // the standing lines — the formation seam decides
        // what stands, the renderer skips everything else.
        val railSeg = viewSrc.substringAfter("fun railView(", "")
            .substringBefore("fun showCodexSheet(")
        check("PIN live rail shows one step line at a time",
            railSeg.contains("railStandingStepLines(episodes, nowMs, recordOpen)") &&
                railSeg.contains("line.id !in standingIds"))
        check("PIN settled pill is the record's tap door",
            railSeg.contains("pill.setOnClickListener { onToggle(RAIL_RECORD_KEY) }"))
        // up-top drive in the activity speaks the steady
        // line. vc233 RE-PIN (owner, 2026-12-06 — build
        // 141): the drive read deepStepText through build
        // 140; the steady form reads stepLineText — the
        // same four-word string the in-chat live line
        // carries (the deep wording stands in the record).
        // BUILD 149 RE-PIN (named, with reason): the
        // §UPTOP-SPECIFIC fix separated tickChrome's step
        // read from the thinking feeder — the running step
        // is now read as `stepStep` and its line composed
        // in a `let`, so the pinned string names `it`
        // instead of `running`. Same function, same record,
        // same string on both live surfaces — the pin's
        // substance is unchanged.
        check("PIN up-top drive speaks stepLineText (vc233 re-pin: was deepStepText; build-149 re-pin: separated step read)",
            mainSrc.contains("NovaStepsView.stepLineText(it.toJson())"))

        // ---------- vc230 (a): the dwell, one clock both places ----------
        // vc233 RE-PIN: the dwell figure itself — the
        // owner's 2026-12-06 word ("Top should be 3
        // second / Bottom 3 second") moves both clocks
        // 4000 → 3000; the one-clock-both-places form of
        // the pin stands.
        check("DWELL the chat pace is 3000 ms a step (vc233 re-pin: was 4000)",
            NovaStepsView.RAIL_CHAT_PACE_MS == 3000L &&
                NovaStepsView.railSpec().paceMs == 3000L)
        check("DWELL the up-top hold carries the same 3000 ms (vc233 re-pin: was 4000)",
            NovaUnderLogo.MIN_HOLD_MS == 3000L &&
                NovaUnderLogo.MIN_HOLD_MS == NovaStepsView.RAIL_CHAT_PACE_MS)
        // vc233 RE-PIN: this pin read the up-top fade's
        // 600 ms easing through build 140; the steady
        // form REMOVES the fade — the pin now reads its
        // absence (no alpha drive on the zone's swap).
        check("NO-FADE the up-top swap carries no alpha animation (vc233 re-pin: was the 600 ms fade)",
            !mainSrc.contains("zone.animate().alpha") &&
                !mainSrc.contains("zone.alpha = 0.3f"))

        // ---------- vc230 (b): the showing line is ONE line ----------
        val termLine = NovaStepsView.railLines(JSONArray().put(terminal)).first()
        check("ONE-LINE a long command stands whole on the formed line",
            NovaStepsView.chatLineText(termLine).contains(cmd) &&
                termLine.deepText == "Running $cmd")
        check("ONE-LINE the full command stands in the dropdown detail",
            NovaStepsView.stepDetailLines(termLine).contains(cmd))
        check("ONE-LINE the chat title is single-line + ellipsized",
            row.contains("titleTv.maxLines = 1") &&
                row.contains("titleTv.setSingleLine(true)") &&
                row.contains("titleTv.ellipsize = TextUtils.TruncateAt.END"))
        check("ONE-LINE the up-top line is single-line + ellipsized",
            mainSrc.contains("zoneLine.maxLines = 1") &&
                mainSrc.contains("zoneLine.setSingleLine(true)") &&
                mainSrc.contains("zoneLine.ellipsize = android.text.TextUtils.TruncateAt.END"))

        // ---------- vc230 (e): the loop bounds ----------
        val chatSrc = src("NovaChat.kt")
        check("BOUNDS the header tells the truth (300 s, no round cap)",
            chatSrc.contains("Bounds: 300 s") &&
                !chatSrc.contains("8 rounds / 300 s"))
        check("BOUNDS no round-count stop remains in the loop",
            !chatSrc.contains("while (rounds < 8)") &&
                !chatSrc.contains("NovaFailureTell.capLine(rounds") &&
                !chatSrc.contains("blankTerminalAction(blankTerminals, rounds < 8)"))
        check("BOUNDS the 300 s deadline stands as a hard stop",
            chatSrc.contains("val deadline = System.currentTimeMillis() + 300_000") &&
                chatSrc.contains("while (true)") &&
                chatSrc.contains("System.currentTimeMillis() > deadline"))

        println("StepsPortFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
