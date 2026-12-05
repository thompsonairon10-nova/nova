package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * StepsCodexFixture — vc223 §CODEX-STEPS (owner's settled
 * Codex steps form, verdicts 2026-12-03 00:40–03:52 EST:
 * the Codex form is her in-chat steps form; no arrows —
 * tap pulls the details up from the bottom; the running
 * form wears kind icons, the edit path under the title,
 * and the floating files pill).
 *
 * Host proof of the Codex rail's pure seams over
 * synthetic episode records in the persisted shape:
 * line composition per kind (icon kind per family/kind),
 * the doing-phrase titles, the path under edit lines
 * only, the pill tally math (filesSummaryFor +
 * filesBarText), the sheet assembly from a step record
 * (breakdown + sheet title + footer), and the failure
 * line standing on its own. Plus source-shape legs: the
 * retired VS Code rail seams are gone and the sheet is
 * the rail's detail door.
 *
 * Usage: StepsCodexFixture <tempdir> <laneRoot>
 */
object StepsCodexFixture {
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
        adds: Int? = null, dels: Int? = null,
        sites: List<String> = emptyList(), docs: List<String> = emptyList(),
        termLines: List<String> = emptyList(), found: String = ""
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
        if (termLines.isNotEmpty()) o.put("termLines", JSONArray(termLines))
        if (found.isNotEmpty()) o.put("found", found)
        return o
    }

    private fun thinking(id: String, text: String, open: Boolean, ts: Long): JSONObject =
        JSONObject().put("kind", "thinking").put("id", id)
            .put("text", text).put("open", open).put("ts", ts)

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }

        // ---------- the job, in the clone's shape ----------
        val plan = thinking("t1", "I will check the signature tooling, inspect the self-build dependencies, then patch the certificate checks.", false, 1_000L)
        val thinkLive = thinking("t2", "Working through the failure.", true, 2_000L)
        val term = step(
            "s1", icon = "terminal", title = "Run the workspace check",
            doing = "Checking repository access", state = "fail",
            ts = 3_000L, settledTs = 9_658L,
            termLines = listOf("Get-ChildItem -Force | Select-Object -First 30", "outputs  d----", "work  d----")
        )
        val read1 = step(
            "s2", icon = "read", title = "Read NovaSelfEvolve.kt",
            doing = "Inspecting self-build dependencies", target = "project/src/com/nova/agent/NovaSelfEvolve.kt",
            ts = 10_000L, settledTs = 12_000L, docs = listOf("project/src/com/nova/agent/NovaSelfEvolve.kt")
        )
        val read2 = step(
            "s3", icon = "search", title = "Search for the signer",
            doing = "Checking signature tooling", ts = 13_000L, settledTs = 13_500L,
            sites = listOf("developer.android.com")
        )
        val read3 = step(
            "s4", icon = "read", title = "Read bridge_census.py",
            doing = "Reading the census", target = "gates/bridge_census.py",
            ts = 15_000L, settledTs = 15_500L, docs = listOf("gates/bridge_census.py")
        )
        val edit1 = step(
            "s5", icon = "edit", title = "Edit NovaSelfEvolve.kt",
            doing = "Patching certificate checks", target = "project/src/com/nova/agent/NovaSelfEvolve.kt",
            ts = 17_000L, settledTs = 21_000L, adds = 10, dels = 3
        )
        val running = step(
            "s6", icon = "terminal", title = "Run the census",
            doing = "Running the census", state = "running",
            ts = 22_000L, settledTs = 0L, termLines = listOf("python3 gates/bridge_census.py")
        )
        val eps = JSONArray()
            .put(plan).put(thinkLive).put(term).put(read1).put(read2).put(read3).put(edit1).put(running)
        val lines = NovaStepsView.railLines(eps)

        println("== formation: every step its own line ==")
        check("no batch/edits/totals lines form", lines.none { it.kind == "batch" || it.kind == "edits" || it.kind == "totals" })
        check("six step lines stand (one per step)", lines.count { it.kind == "step" } == 6)
        check("settled thinking forms a prose line with her words",
            lines.any { it.kind == "prose" && it.text.startsWith("I will check the signature tooling") })
        check("open thinking forms the thought line",
            lines.any { it.kind == "thought" && it.text == "Thinking…" && it.state == "running" })

        println("== titles: the doing phrase, main thing + deeper part ==")
        val byId = lines.filter { it.kind == "step" }.associateBy { it.id }
        check("terminal line wears its doing phrase", byId["s1"]?.sheetTitle == "Checking repository access")
        check("edit line wears its doing phrase", byId["s5"]?.text == "Patching certificate checks")
        check("running line wears its doing phrase", byId["s6"]?.text == "Running the census")

        println("== the failure stands on its own line ==")
        check("failed step's line names the failure", byId["s1"]?.text?.contains("failed") == true)
        check("failed step's state is fail", byId["s1"]?.state == "fail")
        check("failed step's sheet is titled by its deed", byId["s1"]?.sheetTitle == "Checking repository access")

        println("== kind icons: one per line, its own kind ==")
        check("open thought wears the cloud", NovaStepsView.codexIconKind(lines.first { it.kind == "thought" }) == "think")
        check("terminal step wears the terminal", NovaStepsView.codexIconKind(byId.getValue("s1")) == "terminal")
        check("edit step wears the pencil", NovaStepsView.codexIconKind(byId.getValue("s5")) == "edit")
        check("read step wears the document (its own read kind)", NovaStepsView.codexIconKind(byId.getValue("s2")) == "read")
        check("search step wears the magnifier (its own search kind)", NovaStepsView.codexIconKind(byId.getValue("s3")) == "search")
        check("prose wears no icon", NovaStepsView.codexIconKind(lines.first { it.kind == "prose" }) == "")
        check("icon drawables resolve", NovaStepsView.codexIconRes("think") == "ic_step_think" &&
            NovaStepsView.codexIconRes("edit") == "ic_line_pencil" &&
            NovaStepsView.codexIconRes("read") == "ic_step_book" &&
            NovaStepsView.codexIconRes("search") == "ic_step_search" &&
            NovaStepsView.codexIconRes("terminal") == "ic_step_terminal")

        println("== the path under edit lines only ==")
        check("edit line carries its full path", byId["s5"]?.path == "project/src/com/nova/agent/NovaSelfEvolve.kt")
        check("read line carries no path", byId["s2"]?.path == "")
        check("terminal line carries no path", byId["s1"]?.path == "")
        check("codexStepPathOf reads target, then first doc",
            NovaStepsView.codexStepPathOf(edit1) == "project/src/com/nova/agent/NovaSelfEvolve.kt" &&
                NovaStepsView.codexStepPathOf(read3) == "gates/bridge_census.py")

        println("== footers: the sheet's status line, from the record ==")
        check("failed footer names the wall time", byId["s1"]?.footer == "Failed · 6658 ms")
        check("edit footer carries its counts", byId["s5"]?.footer == "Completed · 1 file edited · +10 −3")
        check("running footer reads Running…", byId["s6"]?.footer == "Running…")
        check("a 2s completion carries its seconds", byId["s2"]?.footer == "Completed · 2s")
        check("a sub-second completion reads plain Completed", byId["s3"]?.footer == "Completed")

        println("== sheet assembly from a step record ==")
        check("terminal breakdown opens with its Ran head", byId["s1"]?.breakdown?.firstOrNull() == "Ran:")
        check("terminal breakdown carries the command output",
            byId["s1"]?.breakdown?.contains("Get-ChildItem -Force | Select-Object -First 30") == true)
        check("edit breakdown names the change",
            byId["s5"]?.breakdown?.contains("NovaSelfEvolve.kt +10 −3") == true)

        println("== the pill tally math ==")
        val tally = JSONArray()
        val counts = listOf(
            Triple("a/NovaSelfEvolve.kt", 24, 11), Triple("a/NovaBus.kt", 13, 4),
            Triple("gates/bridge_census.py", 15, 8), Triple("build.sh", 9, 5),
            Triple("a/NovaUpdate.kt", 12, 5), Triple("a/AndroidManifest.xml", 10, 3)
        )
        for ((i, c) in counts.withIndex()) {
            tally.put(
                step(
                    "e$i", icon = "edit", title = "Edit ${c.first}", doing = "Editing",
                    target = c.first, ts = 100_000L + i * 1000L, settledTs = 100_500L + i * 1000L,
                    adds = c.second, dels = c.third
                )
            )
        }
        val sum = NovaStepsView.filesSummaryFor(tally)
        check("six files, +83, −36", sum == Triple(6, 83, 36))
        check("the pill text is the Codex tally", NovaStepsView.filesBarText(sum.first, sum.second, sum.third) == "6 files changed +83 −36")
        check("one file reads singular", NovaStepsView.filesBarText(1, 10, 3) == "1 file changed +10 −3")

        println("== source shape: one steps form ==")
        val viewSrc = src("NovaStepsView.kt")
        check("the sheet is the rail's detail door", viewSrc.contains("fun showCodexSheet(") && viewSrc.contains("row.setOnClickListener { showCodexSheet(act, line) }"))
        check("the retired segment seams are gone", !viewSrc.contains("fun railChipSegs") && !viewSrc.contains("fun railStyledSegments") && !viewSrc.contains("fun railFootText"))
        check("no chevron stands in the rail renderer", !viewSrc.contains("\"⌄\"") && !viewSrc.contains("\"⌃\""))
        check("the pill stands at the rail's foot", viewSrc.contains("filesSummaryFor(episodes)") && viewSrc.contains("files changed"))
        check("the spinner seams stand for the working line", viewSrc.contains("fun railSpinnerFrameAt") && viewSrc.contains("fun railSpinnerColorAt"))

        println("StepsCodexFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
