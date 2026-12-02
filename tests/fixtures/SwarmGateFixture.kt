package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * SwarmGateFixture — host proof for LEVEL 5 Lane F
 * (owner order 2026-11-29, adversarial swarm): a worker
 * result stands ONLY when a DIFFERENT worker has checked
 * it adversarially and passed it. The gate core
 * (NovaSwarmGate) is driven here through the REAL shipped
 * road — RosterExecutor.execute with scripted worker
 * brains — exactly as NovaChat's runtime drives it; the
 * brain is the only fake, and it is the seam every worker
 * road in this app is fixture-driven through.
 *
 * Legs:
 *  1. VERDICTS (pure): PASS, FAIL with its reason, no
 *     verdict line (fail-closed), a malformed verdict
 *     line, and the LAST verdict line deciding.
 *  2. ASSIGNMENT (pure): a verifier is never the maker;
 *     the pick rotates across candidates; a lone-maker
 *     candidate list leaves the part unverdicted; a
 *     failed part draws no verifier.
 *  3. THE GATE END TO END (real RosterExecutor): a PASS
 *     stands; a FAIL is rejected, named, with its reason
 *     and the returned text still in its slot; a reply
 *     with no verdict line is rejected as unverdicted; a
 *     verifier that is not in the roster lands the part
 *     rejected as could-not-run; an already-failed part
 *     rides as its failure, unverdicted, never standing.
 *  4. NO OTHER WORKER: the only candidate is the maker
 *     → the part does not stand, on the gate's own named
 *     verdict. And a verifier road that throws lands
 *     every part rejected, named — never passed.
 *  5. THE BRIEF (pure): the verification task carries
 *     the maker's task, its result, and the verdict-line
 *     demand.
 *  6. THE TOOL DOOR'S SEAM (pure): parsePartsArg takes
 *     well-formed parts and refuses, whole and named, an
 *     empty call, too many parts, a blank result and an
 *     oversize result.
 *  7. HIS SWITCH (through the store): the gate stands
 *     ON by default; off reads off; the status lines
 *     name the state honestly.
 *  8. SOURCE NEEDLES: the gate is wired into NovaChat's
 *     staffing fold and the tool dispatch; NovaBrains
 *     declares both Lane F tools; the worker door
 *     (executeWorkerTool) names neither — a worker never
 *     gates, and never rides the bus.
 *
 * Usage: SwarmGateFixture <tempdir> <tree-root>
 */
object SwarmGateFixture {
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

    private fun entry(slug: String, name: String) =
        NovaRoster.Entry(rank = 1, name = name, slug = slug, division = "Gate fixture", description = "")

    private fun part(slug: String, name: String, task: String, ok: Boolean, text: String) =
        RosterExecutor.WorkerResult(slug, name, task, ok, text)

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }

        // ---------- 1. VERDICTS ----------
        val pass = NovaSwarmGate.parseVerdict("I checked every claim.\nVERDICT: PASS")
        check("1.1 a PASS verdict line passes", pass.pass)
        val fail = NovaSwarmGate.parseVerdict("The total contradicts the task.\nVERDICT: FAIL — the total contradicts the task")
        check(
            "1.2 a FAIL verdict line fails, with its reason carried",
            !fail.pass && fail.reason == "the total contradicts the task"
        )
        val none = NovaSwarmGate.parseVerdict("Looks fine to me, ship it.")
        check(
            "1.3 no verdict line is fail-closed — unverdicted work does not stand",
            !none.pass && none.reason.contains("no verdict line")
        )
        val malformed = NovaSwarmGate.parseVerdict("VERDICT: MAYBE")
        check("1.4 a malformed verdict line fails, named as malformed", !malformed.pass && malformed.reason.contains("malformed"))
        val last = NovaSwarmGate.parseVerdict("VERDICT: FAIL — first thought\nOn reflection, the check holds.\nVERDICT: PASS")
        check("1.5 the LAST verdict line decides (a verifier may quote the form while working)", last.pass)
        val bareFail = NovaSwarmGate.parseVerdict("VERDICT: FAIL")
        check(
            "1.6 a FAIL with no stated reason still fails, with the absence named",
            !bareFail.pass && bareFail.reason.contains("without stating a reason")
        )

        // ---------- 2. ASSIGNMENT ----------
        val parts2 = listOf(
            part("maker-a", "Maker A", "task a", true, "result a"),
            part("maker-b", "Maker B", "task b", true, "result b"),
            part("maker-c", "Maker C", "task c", false, "Worker failed — Maker C: boom")
        )
        val assigned = NovaSwarmGate.assignVerifiers(parts2, listOf("maker-a", "checker-1", "checker-2"))
        check(
            "2.1 a verifier is never the part's own maker",
            assigned[0] != null && assigned[0] != "maker-a" && assigned[1] != "maker-b"
        )
        check(
            "2.2 the pick rotates across the candidates (parts do not all draw the first checker)",
            assigned[0] != assigned[1]
        )
        check("2.3 a part that already failed draws no verifier", assigned[2] == null)
        val alone = NovaSwarmGate.assignVerifiers(
            listOf(part("maker-a", "Maker A", "task a", true, "result a")),
            listOf("maker-a")
        )
        check("2.4 when the only candidate is the maker, no verifier is assigned", alone[0] == null)

        // ---------- 3. THE GATE END TO END (real RosterExecutor) ----------
        val entries = listOf(
            entry("maker-a", "Maker A"), entry("maker-b", "Maker B"),
            entry("maker-c", "Maker C"), entry("maker-d", "Maker D"),
            entry("maker-e", "Maker E"),
            entry("checker-1", "Checker One"), entry("checker-2", "Checker Two"),
            entry("checker-3", "Checker Three")
            // "ghost" deliberately absent: a verifier not in the roster.
        )
        val parts3 = listOf(
            part("maker-a", "Maker A", "task a", true, "result A — the checked answer"),
            part("maker-b", "Maker B", "task b", true, "result B — the wrong answer"),
            part("maker-c", "Maker C", "task c", true, "result C — the unchecked answer"),
            part("maker-d", "Maker D", "task d", true, "result D — the orphan answer"),
            part("maker-e", "Maker E", "task e", false, "Worker failed — Maker E: the worker returned nothing.")
        )
        val brain = RosterExecutor.WorkerRunner { _, e, _ ->
            when (e.slug) {
                "checker-1" -> "I checked every claim against the task.\nVERDICT: PASS"
                "checker-2" -> "The result contradicts its task.\nVERDICT: FAIL — the total contradicts the task"
                "checker-3" -> "Looks fine to me."
                else -> "VERDICT: PASS"
            }
        }
        val outcome = NovaSwarmGate.verifyParts(
            parts3,
            listOf("checker-1", "checker-2", "checker-3", "ghost")
        ) { subs ->
            RosterExecutor.execute(subs, entries, { "the verifier's document" }, brain, poolSize = 3)
        }
        check(
            "3.1 exactly the PASSed part stands",
            outcome.standing.map { it.slug } == listOf("maker-a")
        )
        check(
            "3.2 the FAILed, the unverdicted and the orphaned parts are all rejected, none passed silently",
            outcome.rejected.map { it.part.slug } == listOf("maker-b", "maker-c", "maker-d")
        )
        check(
            "3.3 the FAIL rejection carries the verifier's reason",
            outcome.rejected[0].verdict?.reason == "the total contradicts the task" &&
                outcome.rejected[0].verdict?.verifierName == "Checker Two"
        )
        check(
            "3.4 the no-verdict rejection is named as unverdicted",
            outcome.rejected[1].verdict?.reason?.contains("no verdict line") == true
        )
        check(
            "3.5 a verifier not in the roster lands its part rejected as could-not-run, named",
            outcome.rejected[2].verdict?.reason?.contains("could not run") == true &&
                outcome.rejected[2].verdict?.reason?.contains("ghost") == true
        )
        check(
            "3.6 the already-failed part rides as its failure — no verdict, never standing, never rejected",
            outcome.failedParts.map { it.slug } == listOf("maker-e") &&
                outcome.checked.first { it.part.slug == "maker-e" }.verdict == null
        )
        val fold = NovaSwarmGate.foldText(outcome)
        check(
            "3.7 the fold marks the standing part as verified, by its verifier's name",
            fold.contains("verified standing by Checker One") && fold.contains("result A — the checked answer")
        )
        check(
            "3.8 the fold names every rejection in its slot, with the rejected text still visible under it",
            fold.contains("REJECTED by Checker Two") && fold.contains("result B — the wrong answer") &&
                fold.contains("does NOT stand")
        )
        check(
            "3.9 the fold carries the failed part's failure as it landed",
            fold.contains("Worker failed — Maker E")
        )
        val report = NovaSwarmGate.reportFor(outcome)
        check(
            "3.10 the gate's report counts honestly: 1 standing of 5, 1 already failed, rejections named",
            report.contains("1 of 5 part(s) verified standing") &&
                report.contains("1 part(s) had already failed") &&
                report.contains("Rejected — Maker B")
        )

        // ---------- 4. NO OTHER WORKER / A THROWING ROAD ----------
        val solo = NovaSwarmGate.verifyParts(
            listOf(part("maker-a", "Maker A", "task a", true, "result A")),
            listOf("maker-a")
        ) { subs -> RosterExecutor.execute(subs, entries, { "doc" }, brain) }
        check(
            "4.1 with no other worker to check it, a result does not stand — on the gate's own named verdict",
            solo.standing.isEmpty() && solo.rejected.size == 1 &&
                solo.rejected[0].verdict?.reason?.contains("no other worker was available") == true
        )
        val thrown = NovaSwarmGate.verifyParts(
            listOf(part("maker-a", "Maker A", "task a", true, "result A")),
            listOf("checker-1")
        ) { throw RuntimeException("the pool is down") }
        check(
            "4.2 a verifier road that throws lands the part rejected and named — never passed",
            thrown.standing.isEmpty() &&
                thrown.rejected[0].verdict?.reason?.contains("could not run") == true &&
                thrown.rejected[0].verdict?.reason?.contains("the pool is down") == true
        )

        // ---------- 5. THE BRIEF ----------
        val brief = NovaSwarmGate.verificationTask(parts3[0])
        check(
            "5.1 the verifier's brief carries the maker's task, its result, and the verdict-line demand",
            brief.contains("task a") && brief.contains("result A — the checked answer") &&
                brief.contains("VERDICT: PASS") && brief.contains("VERDICT: FAIL") &&
                brief.contains("you did NOT do this work")
        )

        // ---------- 6. THE TOOL DOOR'S SEAM ----------
        val goodJson = JSONArray()
            .put(JSONObject().put("agent", "maker-a").put("task", "task a").put("result", "result A"))
            .put(JSONObject().put("agent", "maker-b").put("name", "Maker B").put("task", "task b").put("result", "result B"))
        val (goodParts, goodErr) = NovaSwarmGate.parsePartsArg(goodJson)
        check(
            "6.1 well-formed parts parse, names defaulting to the agent",
            goodErr == null && goodParts?.size == 2 && goodParts[0].name == "maker-a" && goodParts[1].name == "Maker B"
        )
        val (noParts, noErr) = NovaSwarmGate.parsePartsArg(JSONArray())
        check("6.2 an empty call is refused, named", noParts == null && noErr != null)
        val manyJson = JSONArray()
        repeat(7) { i -> manyJson.put(JSONObject().put("agent", "m$i").put("task", "t").put("result", "r")) }
        val (manyParts, manyErr) = NovaSwarmGate.parsePartsArg(manyJson)
        check(
            "6.3 more parts than one gate pass checks is refused whole",
            manyParts == null && manyErr?.contains("at most ${NovaSwarmGate.MAX_PARTS}") == true
        )
        val blankJson = JSONArray().put(JSONObject().put("agent", "m").put("task", "t").put("result", "  "))
        val (blankParts, blankErr) = NovaSwarmGate.parsePartsArg(blankJson)
        check("6.4 a blank result is refused — there is nothing to verify", blankParts == null && blankErr != null)
        val bigJson = JSONArray().put(
            JSONObject().put("agent", "m").put("task", "t").put("result", "x".repeat(NovaSwarmGate.RESULT_CAP + 1))
        )
        val (bigParts, bigErr) = NovaSwarmGate.parsePartsArg(bigJson)
        check(
            "6.5 an oversize result is refused whole, never silently cut",
            bigParts == null && bigErr?.contains("never silently cut") == true
        )

        // ---------- 7. HIS SWITCH (through the store) ----------
        NovaStore.init(dir)
        check("7.1 the gate stands ON by default", NovaSwarmGate.gateEnabled())
        NovaSwarmGate.setGateEnabled(false)
        check(
            "7.2 switched off, the gate reads off and its status says so plainly",
            !NovaSwarmGate.gateEnabled() && NovaSwarmGate.statusText().contains("OFF")
        )
        NovaSwarmGate.setGateEnabled(true)
        check("7.3 switched back on, the gate reads on", NovaSwarmGate.gateEnabled())

        // ---------- 8. SOURCE NEEDLES ----------
        val chatSrc = src("NovaChat.kt")
        val brainsSrc = src("NovaBrains.kt")
        check(
            "8.1 NovaChat's staffing fold routes through the gate before results stand",
            chatSrc.contains("NovaSwarmGate.verifyParts(") && chatSrc.contains("NovaSwarmGate.foldText(outcome)") &&
                chatSrc.contains("gatedFold + gateNote + attach")
        )
        check(
            "8.2 both Lane F tools are dispatched in NovaChat and declared in NovaBrains",
            chatSrc.contains("\"adversarial_verify\" ->") && chatSrc.contains("\"bus_sync\" ->") &&
                brainsSrc.contains("\"adversarial_verify\"") && brainsSrc.contains("\"bus_sync\"") &&
                brainsSrc.contains("NovaSwarmGate.oaVerifyTool()") && brainsSrc.contains("NovaBus.oaBusTool()")
        )
        val workerDoor = chatSrc.substringAfter("private fun executeWorkerTool(", "")
        check(
            "8.3 the worker door names neither tool — a worker never gates and never rides the bus",
            workerDoor.isNotEmpty() &&
                !workerDoor.substringBefore("private fun executeWorkerToolInner").contains("adversarial_verify") &&
                !workerDoor.substringBefore("private fun executeWorkerToolInner").contains("bus_sync")
        )

        println("SWARMGATE SUMMARY: $checks checks, $failures failures")
        if (failures == 0) {
            println("SWARMGATE FIXTURE: ALL PASS")
        } else {
            println("SWARMGATE FIXTURE: $failures FAIL")
            kotlin.system.exitProcess(1)
        }
    }
}
