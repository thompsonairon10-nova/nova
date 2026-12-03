package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * StepsStayFixture — vc224 §STEPS-STAY (owner's phone
 * report on build 32, 2026-12-03 05:51 EST: "when the
 * message finishes the steps disappear").
 *
 * Her steps are the JOB'S RECORD: when a turn finishes,
 * the step lines REMAIN in the chat, settled, exactly as
 * they stood at the finish. The shipped removals this
 * build kills, and what these legs pin:
 *  - the settled rail inside her message row rendered
 *    only under the "Show her work live" switch
 *    (NovaPhoneHands.savedLive, default OFF) — the gate
 *    is gone; the record stands always. The switch keeps
 *    governing the LIVE displays (the live rail item's
 *    stepsVersion gate stands, pinned below).
 *  - messageVersion's switch fold for record-carrying
 *    messages is gone with the gate; the record and
 *    expansion folds stand.
 *  - up top, the step list closed at the turn's end and
 *    its feed (the live ledger) drained at settle — the
 *    drive now freezes on NovaUnderLogo.stepListFreezes:
 *    a drained read never empties a standing list.
 *
 * Behaviour legs run the pure seams over a synthetic
 * SETTLED record (the persisted shape): the formation
 * stands whole at the end of time, the failure on its
 * own line, the pill tally as it settled, and the
 * freeze predicate's truth table. Source-shape legs pin
 * the wiring in NovaMainActivity / NovaStepsView.
 *
 * Usage: StepsStayFixture <tempdir> <laneRoot>
 */
object StepsStayFixture {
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

    private fun step(
        id: String, type: String = "tool", icon: String, title: String,
        detail: String = "", target: String = "", tell: String = "",
        doing: String = "", state: String = "done",
        ts: Long, settledTs: Long,
        adds: Int? = null, dels: Int? = null
    ): JSONObject {
        val o = JSONObject()
            .put("kind", "step").put("id", id).put("type", type).put("icon", icon)
            .put("title", title).put("detail", detail).put("target", target)
            .put("tell", tell).put("doing", doing).put("state", state)
            .put("ts", ts).put("settledTs", settledTs)
        if (adds != null) o.put("adds", adds)
        if (dels != null) o.put("dels", dels)
        return o
    }

    private fun thinking(id: String, text: String, ts: Long): JSONObject =
        JSONObject().put("kind", "thinking").put("id", id)
            .put("text", text).put("open", false).put("ts", ts)

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        val mainSrc = src("NovaMainActivity.kt")
        val viewSrc = src("NovaStepsView.kt")

        // ---------- one finished job's settled record ----------
        // The persisted shape the settle snapshot stores on
        // her message: a settled thinking episode (her plan)
        // and four settled steps, one of them failed, one an
        // edit carrying the run's file tally.
        val rec = JSONArray()
            .put(thinking("t1", "I will read the config, patch the loader, then run the check.", 1_000L))
            .put(step("s1", icon = "folder", title = "Read config.json", target = "/work/config.json", ts = 1_100L, settledTs = 2_000L))
            .put(step("s2", icon = "edit", title = "Edited loader.kt", target = "/work/loader.kt", ts = 2_100L, settledTs = 3_000L, adds = 4, dels = 1))
            .put(step("s3", icon = "terminal", title = "Ran the check", state = "fail", ts = 3_100L, settledTs = 4_000L))
            .put(step("s4", icon = "search", title = "Searching the project", detail = "loader", ts = 4_100L, settledTs = 5_000L))

        // ---------- the record stands whole at the end of time ----------
        val lines = NovaStepsView.railLines(rec)
        check("stay.formation-count", lines.size == 5)
        check("stay.formation-prose-first", lines.firstOrNull()?.kind == "prose")
        check(
            "stay.every-step-stands",
            lines.count { it.kind != "prose" } == 4 &&
                lines.map { it.id }.containsAll(listOf("s1", "s2", "s3", "s4"))
        )
        val failLine = lines.firstOrNull { it.id == "s3" }
        check("stay.failure-own-line", failLine != null && failLine.state == "fail")
        // The settled read (messageView passes the end of
        // time): every formed line is visible — the pace
        // governed the landing, never the standing.
        val visibleAtEnd = NovaStepsView.railVisibleLines(rec, Long.MAX_VALUE)
        check("stay.visible-at-end-of-time", visibleAtEnd.size == lines.size)
        check(
            "stay.no-line-left-running",
            lines.none { it.state == "running" }
        )
        // The files pill as it settled: one file, +4 −1.
        val summary = NovaStepsView.filesSummaryFor(rec)
        check("stay.pill-as-settled", summary.first == 1 && summary.second == 4 && summary.third == 1)
        check(
            "stay.pill-text",
            NovaStepsView.filesBarText(summary.first, summary.second, summary.third)
                .contains("1 file")
        )

        // ---------- the panel freeze predicate ----------
        check("stay.freeze-drained-with-rows", NovaUnderLogo.stepListFreezes(0, 4))
        check("stay.freeze-drained-one-row", NovaUnderLogo.stepListFreezes(0, 1))
        check("stay.no-freeze-empty-list", !NovaUnderLogo.stepListFreezes(0, 0))
        check("stay.no-freeze-live-rows", !NovaUnderLogo.stepListFreezes(3, 4))
        check("stay.no-freeze-live-first-step", !NovaUnderLogo.stepListFreezes(1, 0))

        // ---------- source shape: the settled rail stands ungated ----------
        val railHead = mainSrc.indexOf("THE SETTLED RAIL")
        check("stay.settled-rail-present", railHead >= 0)
        if (railHead >= 0) {
            val railSeg = mainSrc.substring(railHead, minOf(mainSrc.length, railHead + 2600))
            check("stay.settled-rail-no-switch-gate", !railSeg.contains("savedLive"))
            check("stay.settled-rail-renders", railSeg.contains("NovaStepsView.railView("))
            check("stay.settled-rail-end-of-time", railSeg.contains("Long.MAX_VALUE"))
        }
        // messageVersion: the switch fold is gone; the
        // expansion fold (the tap road) stands.
        check(
            "stay.version-switch-fold-gone",
            !mainSrc.contains("if (NovaPhoneHands.savedLive()) 1L else 0L")
        )
        check(
            "stay.version-expansion-fold-stands",
            mainSrc.contains("NovaStepsView.railExpansionStamp(railEps, railExpanded)")
        )
        // The LIVE rail keeps its switch gate — the fix is
        // the settle, not the live display law.
        check(
            "stay.live-gate-stands",
            mainSrc.contains("turnLive && NovaPhoneHands.savedLive()")
        )
        // The panel drive: freeze wired, turn-end close gone.
        check(
            "stay.panel-freeze-wired",
            mainSrc.contains("NovaUnderLogo.stepListFreezes(rows.size, stepListRowCount)")
        )
        check(
            "stay.panel-turn-end-close-gone",
            !mainSrc.contains("(!zoneUp && !NovaChat.workOpen)")
        )
        // Settled lines remain tappable into the Codex sheet.
        check(
            "stay.settled-lines-tappable",
            viewSrc.contains("row.setOnClickListener { showCodexSheet(act, line) }")
        )

        println("StepsStayFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
