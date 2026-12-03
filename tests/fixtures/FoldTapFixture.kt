package com.nova.agent

import java.io.File
import org.json.JSONArray
import kotlin.system.exitProcess

/**
 * BUILD 29 LEG 4 — FOLD TAP FIX fixture (owner device
 * report, 2026-12-02 14:44 EST, on shipped 28: every step
 * stands with its ⌄ and tapping a step does not fold it —
 * the tap does not take).
 *
 * The shipped §FOLD-FIX (RP-218-F1) proved the stamp in
 * isolation. This fixture proves the tap's whole pure
 * chain with PRODUCTION-minted records, and pins the
 * leg-4 wiring:
 *
 *  THE CHAIN (real NovaSteps.Step records, the terminal
 *  family of his report, carried through toJson exactly
 *  as the record carries them):
 *   - formation gives the line a non-empty id and a
 *     breakdown (the tap's preconditions);
 *   - tap 1 (the toggleRailLine arithmetic on the set)
 *     moves railExpansionStamp; tap 2 returns it exactly;
 *   - the move carries through NovaChatListModel
 *     .buildItems + diff as a Change op — for the LIVE
 *     rail's STEPS item and for the SETTLED rail's
 *     MESSAGE item alike;
 *   - DURING A LIVE JOB'S REPAINT STREAM (a step settles,
 *     another lands, between the taps) the fold survives
 *     formation: the stamp still reads the membership,
 *     and folding mid-stream still moves it back.
 *
 *  THE WIRING (source pins over the tree, args[1]):
 *   - railView's row tap ALSO folds its own row in place
 *     (build 29 leg 4): the tap flips foldOpen, toggles
 *     the breakdown view's standing, turns the chevron,
 *     and still calls onToggle (the record road stands:
 *     toggleRailLine + both stamp folds in the activity).
 *   vc223 §CODEX-STEPS supersedes the leg-4 INLINE fold by
 *   the owner's word (2026-12-03 01:42 EST: no arrows; a
 *   tap pulls the details up from the bottom): the rail's
 *   row tap opens the detail sheet now, and the five
 *   railView source pins below are re-formed to the sheet
 *   wiring. The record road (toggleRailLine + both stamp
 *   folds) stands untouched, and the tap-chain behaviour
 *   checks above still pass on it.
 */
object FoldTapFixture {
    private var checks = 0
    private var failures = 0

    private fun ok(cond: Boolean, name: String) {
        checks++
        if (cond) println("  ok $name") else { failures++; println("  FAIL $name") }
    }

    private fun src(tree: File, rel: String): String {
        val f = File(tree, rel)
        return if (f.isFile) f.readText() else ""
    }

    private fun termStep(title: String, found: String, vararg term: String): NovaSteps.Step {
        val s = NovaSteps.Step(
            novaNewId(), "terminal", "terminal", title,
            state = "done", found = found
        )
        for (line in term) s.termLines.add(line)
        return s
    }

    private fun input(stepsVersion: Long, msgVersion: Long) = NovaChatListModel.Input(
        chatId = "chat1",
        messages = listOf(NovaChatListModel.MsgSnap("m1", msgVersion)),
        askIds = emptyList(), mannerIds = emptyList(),
        sizeCardKey = null, deviceProofKey = null, deviceProofVersion = 0L,
        turnLive = true, stepsVersion = stepsVersion,
        thinkingVersion = 0L, streamVersion = 0L, diffsVersion = 0L
    )

    private fun toggle(set: HashSet<String>, id: String) {
        if (!set.add(id)) set.remove(id)
    }

    private fun chainChecks() {
        println("== the tap chain, production records ==")
        val s1 = termStep("Ran cd ~ && pwd", "exit 0 — /home", "total 8", "exit 0 — /home")
        val s2 = termStep("Ran ls -la", "exit 0 — file.txt", "-rw------- 1 u file.txt")
        val arr = JSONArray().put(s1.toJson()).put(s2.toJson())
        val lines = NovaStepsView.railLines(arr)
        val target = lines.firstOrNull { it.breakdown.isNotEmpty() }
        ok(target != null, "a formed terminal line carries a breakdown (the tap's precondition)")
        if (target == null) return
        ok(target.id.isNotEmpty(), "the formed line's id is non-empty (the toggle's door is open)")

        val expanded = HashSet<String>()
        val stamp0 = NovaStepsView.railExpansionStamp(arr, expanded)
        toggle(expanded, target.id)
        val stamp1 = NovaStepsView.railExpansionStamp(arr, expanded)
        ok(stamp1 != stamp0, "tap 1 (open) moves the stamp")
        toggle(expanded, target.id)
        ok(NovaStepsView.railExpansionStamp(arr, expanded) == stamp0 && expanded.isEmpty(),
            "tap 2 (fold) returns the stamp exactly and empties the set")

        // Live: the STEPS item Changes on a stamp-only move.
        toggle(expanded, target.id)
        val stampOpen = NovaStepsView.railExpansionStamp(arr, expanded)
        val liveA = NovaChatListModel.buildItems(input(4242L * 31 + stamp0, 777L))
        val liveB = NovaChatListModel.buildItems(input(4242L * 31 + stampOpen, 777L))
        val liveOps = NovaChatListModel.diff("chat1", liveA, "chat1", liveB)
        ok(liveOps.any { it is NovaChatListModel.Op.Change },
            "the live STEPS item Changes on the tap (the repaint is ordered)")

        // Settled: the MESSAGE item Changes on the same move.
        val setA = NovaChatListModel.buildItems(input(0L, 9000L * 31 + stamp0))
        val setB = NovaChatListModel.buildItems(input(0L, 9000L * 31 + stampOpen))
        val setOps = NovaChatListModel.diff("chat1", setA, "chat1", setB)
        ok(setOps.any { it is NovaChatListModel.Op.Change },
            "the settled MESSAGE item Changes on the tap (the repaint is ordered)")
    }

    private fun streamChecks() {
        println("== the fold inside a live job's repaint stream ==")
        val s1 = termStep("Ran cd ~ && pwd", "exit 0 — /home", "total 8")
        val s2 = NovaSteps.Step(
            novaNewId(), "terminal", "terminal", "Ran ls -la",
            state = "running", found = ""
        )
        val arrA = JSONArray().put(s1.toJson()).put(s2.toJson())
        val lineA = NovaStepsView.railLines(arrA).first { it.breakdown.isNotEmpty() }
        val expanded = HashSet<String>()
        toggle(expanded, lineA.id)
        ok(NovaStepsView.railExpansionStamp(arrA, expanded) != NovaStepsView.railExpansionStamp(arrA, HashSet()),
            "mid-job: the tap opens the settled step while the next runs")

        // The stream moves: s2 settles, s3 lands and runs.
        s2.state = "done"; s2.found = "exit 0 — file.txt"; s2.termLines.add("-rw------- 1 u file.txt")
        val s3 = NovaSteps.Step(
            novaNewId(), "terminal", "terminal", "Ran cat file.txt",
            state = "running", found = ""
        )
        val arrB = JSONArray().put(s1.toJson()).put(s2.toJson()).put(s3.toJson())
        val baseB = NovaStepsView.railExpansionStamp(arrB, HashSet())
        ok(NovaStepsView.railExpansionStamp(arrB, expanded) != baseB,
            "the stream's next repaint still reads the fold (the state survives formation)")
        val lineB = NovaStepsView.railLines(arrB).first { it.id == lineA.id }
        ok(lineB.breakdown.isNotEmpty(), "the folded-open line still stands in the grown formation")
        toggle(expanded, lineA.id)
        ok(NovaStepsView.railExpansionStamp(arrB, expanded) == baseB,
            "folding mid-stream returns the grown record's stamp exactly")
    }

    private fun wiringPins(tree: File) {
        println("== the leg-4 wiring (source pins) ==")
        val view = src(tree, "project/src/com/nova/agent/NovaStepsView.kt")
        ok(view.isNotEmpty(), "NovaStepsView.kt read from the tree")
        ok(view.contains("fun showCodexSheet("), "the sheet is the rail's detail door (vc223 §CODEX-STEPS)")
        ok(view.contains("row.setOnClickListener { showCodexSheet(act, line) }"), "the row's tap pulls the detail sheet up from the bottom")
        ok(!view.contains("bdView?.visibility"), "no inline breakdown view stands in the rail (the leg-4 fold is superseded)")
        ok(!view.contains("chevTv"), "no chevron stands in the rail (his no-arrows word)")
        ok(view.contains("showBottomDialog(act, dlg, col)"), "the sheet rides the standing bottom-dialog road (outside tap / back settles it)")
        val main = src(tree, "project/src/com/nova/agent/NovaMainActivity.kt")
        ok(main.contains("private fun toggleRailLine(id: String)"), "toggleRailLine stands (the record road)")
        ok(main.contains("NovaStepsView.railExpansionStamp(arr, railExpanded)"), "the live version still folds the stamp (RP-218-F1 stands)")
        ok(main.contains("NovaStepsView.railExpansionStamp(railEps, railExpanded)"), "the settled version still folds the stamp (RP-218-F1 stands)")
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args.getOrElse(1) { "" })
        chainChecks()
        streamChecks()
        wiringPins(tree)
        println("FoldTapFixture: ${if (failures == 0) "ALL PASS" else "FAILURES"} ($checks checks, $failures failures)")
        if (failures > 0) exitProcess(1)
    }
}
