package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * vc218 §ENGINE-WIRING (F1 + F2) — the engines, wired.
 *
 * Exercises NovaEngineWiring's cores end-to-end at their
 * seams, the house way: the brain port is the circuit's
 * network edge and is scripted deterministically (the
 * engines' own logic — plan validation, the run's settle
 * discipline, the verdict's schema check, the ledger's state
 * machine — all runs REAL against it, exactly as
 * EnginesFixture exercises the engines standalone and
 * NovaMcp's fixtures stub their transport).
 *
 * Legs: a wired turn (plan held with checks → work recorded →
 * checked verdict → plan settled, ledger DONE); a checkless
 * plan refused with NOTHING admitted; a failed call blocking
 * the run at the named step; a short turn's unrun steps
 * counted, never dressed; a checkless claim refusing the
 * verdict; the stop gate (job STOPPED, no verdict port
 * exists on that road); the chat door (list / ledger-only start /
 * bounded run / stop /
 * ledger over the one registry); the source seams in
 * NovaChat + NovaBrains.
 *
 * Usage: EnginesWiringFixture <tempdir> <treeRoot>
 */
object EnginesWiringFixture {
    private var failures = 0

    private fun ok(cond: Boolean, name: String) {
        if (cond) println("  PASS  $name") else {
            failures++
            println("  FAIL  $name")
        }
    }

    /** A brain port with a script: each ask() takes the next
     *  reply; an unscripted ask answers empty (the engines
     *  name that themselves). */
    private class ScriptedPort(replies: List<String>) : NovaEngineBrains.BrainPort, NovaEngineWiring.ServedModelPort {
        private val queue = ArrayDeque(replies)
        var calls = 0
        /** §SHOW-USAGE: the scripted dispatch record — the
         *  model this port's replies name as their server. */
        override var lastServedModel: String = ""
        override fun ask(prompt: String): String {
            calls++
            return if (queue.isEmpty()) "" else queue.removeFirst()
        }
    }

    private val PLAN_JSON =
        """[{"id":"s1","title":"Read the store","dependsOn":[],"check":"the store text is in hand"},""" +
            """{"id":"s2","title":"Fix the store","dependsOn":["s1"],"check":"the compile check passes"}]"""

    private val VERDICT_JSON =
        """{"claims":[{"text":"the store was read","check":"the store text is in hand"},""" +
            """{"text":"the fix compiles","check":"the compile check passes"}],"conclusion":"the work landed"}"""

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        fun src(name: String): String =
            File(root, "project/src/com/nova/agent/$name").let { if (it.isFile) it.readText() else "" }

        println("== a wired turn, end to end ==")
        val ledger = NovaEngines.EngineLedger()
        val planPort = ScriptedPort(listOf(PLAN_JSON))
        val gate = NovaEngineWiring.planGate("Fix the store bug", planPort, ledger, 1_000L)
        ok(gate is NovaEngineWiring.PlanGate.Held, "a checked plan is HELD by the planning engine")
        gate as NovaEngineWiring.PlanGate.Held
        ok(gate.steps.size == 2 && gate.steps.all { it.check.isNotBlank() }, "every held step carries its acceptance check")
        val planJob = ledger.job(gate.jobId)
        ok(planJob != null && planJob.engine == NovaEngines.EngineId.PLANNING && planJob.state == NovaEngines.JobState.RUNNING, "the plan stands in the ledger as a RUNNING planning job")
        ok(gate.lines.any { it.contains("Read the store") && it.contains("the store text is in hand") }, "the held plan's record names its steps + checks")
        val verdictPort = ScriptedPort(listOf(VERDICT_JSON))
        val settled = NovaEngineWiring.settleGate(
            "Fix the store bug", gate,
            listOf(NovaEngineWiring.WorkOutcome("read_file", true), NovaEngineWiring.WorkOutcome("edit_file", true)),
            verdictPort, ledger, 2_000L
        )
        ok(settled is NovaEngineWiring.SettleGate.Judged, "the reasoning engine's checked verdict stands")
        settled as NovaEngineWiring.SettleGate.Judged
        ok(settled.conclusion == "the work landed" && settled.claimLines.size == 2, "the verdict carries its conclusion + checked claims")
        ok(settled.planDone == 2 && settled.planTotal == 2 && settled.blockedBy.isEmpty(), "the plan run completed against the work record")
        ok(ledger.job(gate.jobId)?.state == NovaEngines.JobState.DONE, "the ledger job lands DONE")

        println("== the honesty legs: refusals name themselves ==")
        val ledger2 = NovaEngines.EngineLedger()
        val checkless = ScriptedPort(listOf("""[{"id":"s1","title":"Do the thing","dependsOn":[],"check":""}]"""))
        val refused = NovaEngineWiring.planGate("Do the thing", checkless, ledger2, 1_000L)
        ok(refused is NovaEngineWiring.PlanGate.Refused, "a step with no check is REFUSED as a placeholder")
        ok(ledger2.jobsFor(NovaEngines.EngineId.PLANNING).isEmpty(), "a refused plan admits NOTHING to the ledger")
        ok((refused as NovaEngineWiring.PlanGate.Refused).lines.first().contains("without an engine-held plan"), "the refusal's record says the turn works unplanned — never dressed up")
        val cyclic = ScriptedPort(
            listOf(
                """[{"id":"s1","title":"A","dependsOn":["s2"],"check":"a done"},{"id":"s2","title":"B","dependsOn":["s1"],"check":"b done"}]"""
            )
        )
        ok(NovaEngineWiring.planGate("Cycle", cyclic, NovaEngines.EngineLedger(), 1_000L) is NovaEngineWiring.PlanGate.Refused, "a cyclic plan is refused")
        val repairPort = ScriptedPort(listOf("not json at all", PLAN_JSON))
        ok(NovaEngineWiring.planGate("Fix the store bug", repairPort, NovaEngines.EngineLedger(), 1_000L) is NovaEngineWiring.PlanGate.Held && repairPort.calls == 2, "one repair attempt, then the plan holds")

        println("== the settle discipline ==")
        val ledger3 = NovaEngines.EngineLedger()
        val gate3 = NovaEngineWiring.planGate("Fix the store bug", ScriptedPort(listOf(PLAN_JSON)), ledger3, 1_000L) as NovaEngineWiring.PlanGate.Held
        val failedSettle = NovaEngineWiring.settleGate(
            "Fix the store bug", gate3,
            listOf(NovaEngineWiring.WorkOutcome("read_file", true), NovaEngineWiring.WorkOutcome("edit_file", false)),
            ScriptedPort(listOf(VERDICT_JSON)), ledger3, 2_000L
        ) as NovaEngineWiring.SettleGate.Judged
        ok(failedSettle.planDone == 1 && failedSettle.blockedBy == "Fix the store", "a failed call blocks the run AT the named step")
        ok(ledger3.job(gate3.jobId)?.state == NovaEngines.JobState.BLOCKED, "a blocked run settles its ledger job BLOCKED")
        val ledger4 = NovaEngines.EngineLedger()
        val gate4 = NovaEngineWiring.planGate("Fix the store bug", ScriptedPort(listOf(PLAN_JSON)), ledger4, 1_000L) as NovaEngineWiring.PlanGate.Held
        val shortSettle = NovaEngineWiring.settleGate(
            "Fix the store bug", gate4,
            listOf(NovaEngineWiring.WorkOutcome("read_file", true)),
            ScriptedPort(listOf(VERDICT_JSON)), ledger4, 2_000L
        ) as NovaEngineWiring.SettleGate.Judged
        ok(shortSettle.planDone == 1 && shortSettle.planTotal == 2 && shortSettle.lines.last().contains("1 of 2"), "a short turn's unrun steps are COUNTED, never dressed as done")
        val ledger5 = NovaEngines.EngineLedger()
        val gate5 = NovaEngineWiring.planGate("Fix the store bug", ScriptedPort(listOf(PLAN_JSON)), ledger5, 1_000L) as NovaEngineWiring.PlanGate.Held
        val badVerdict = ScriptedPort(listOf("""{"claims":[{"text":"it worked","check":""}],"conclusion":"done"}"""))
        val refusedVerdict = NovaEngineWiring.settleGate(
            "Fix the store bug", gate5,
            listOf(NovaEngineWiring.WorkOutcome("read_file", true), NovaEngineWiring.WorkOutcome("edit_file", true)),
            badVerdict, ledger5, 2_000L
        )
        ok(refusedVerdict is NovaEngineWiring.SettleGate.VerdictRefused, "a claim with no check refuses the whole verdict")
        ok(ledger5.job(gate5.jobId)?.state == NovaEngines.JobState.BLOCKED, "a refused verdict settles the job BLOCKED, its plan counts still recorded")
        val ledger6 = NovaEngines.EngineLedger()
        val gate6 = NovaEngineWiring.planGate("Fix the store bug", ScriptedPort(listOf(PLAN_JSON)), ledger6, 1_000L) as NovaEngineWiring.PlanGate.Held
        NovaEngineWiring.stopGate(gate6, ledger6, 1_500L)
        ok(ledger6.job(gate6.jobId)?.state == NovaEngines.JobState.STOPPED, "the stop gate settles the job STOPPED — and takes no brain port at all (no verdict on a stop)")

        println("== the outcome read (the daemon's own markers) ==")
        ok(NovaEngineWiring.outcomeOk("Read the file: 42 lines"), "a plain result reads as landed")
        ok(!NovaEngineWiring.outcomeOk("The fetch failed — HTTP 404"), "a failed result reads as failed")
        ok(!NovaEngineWiring.outcomeOk("Unknown tool: frobnicate"), "an unknown-tool result reads as failed")

        println("== F1: the chat door over the registry ==")
        val door = NovaEngines.EngineLedger()
        val list = NovaEngineWiring.toolCore("list", "", "", door, 1_000L)
        ok(NovaEngines.DESCRIPTORS.all { list.contains(it.id.name.lowercase()) && list.contains(it.title) }, "list names every registered engine with its title")
        ok(list.contains("registry of record (${NovaEngines.DESCRIPTORS.size})"), "list names the live registry count")
        val directEngines = setOf(
            NovaEngines.EngineId.REASONING, NovaEngines.EngineId.PLANNING,
            NovaEngines.EngineId.DEBUGGER, NovaEngines.EngineId.UI_HARNESS
        )
        val taskEngines = NovaEngines.DESCRIPTORS.filter { NovaEngineWiring.operationsFor(it.id).isNotEmpty() }
        ok(taskEngines.size == NovaEngines.DESCRIPTORS.size - 1 && taskEngines.all { d ->
            NovaEngineWiring.operationsFor(d.id).all { op ->
                d.id in directEngines || NovaEngineWiring.toolFor(d.id, op) != null
            }
        }, "the workshop connects every task engine to a direct core or an allowlisted tool route")
        ok(NovaEngineWiring.engineByName("mika") == NovaEngines.EngineId.UI_HARNESS, "mika resolves to the native UI harness")
        ok(NovaEngineWiring.engineByName("reverse api") == null, "removed reverse API name does not resolve")
        ok(NovaEngineWiring.toolFor(NovaEngines.EngineId.UI_HARNESS, "status") == null, "UI harness status runs on the phone harness core")
        ok(NovaEngineWiring.toolFor(NovaEngines.EngineId.UI_HARNESS, "powers") == "call_mcp_tool", "UI harness powers routes through the Powers MCP door")
        ok(NovaEngineWiring.toolFor(NovaEngines.EngineId.API, "call") == "call_mcp_tool",
            "the API engine routes through the Powers MCP door")
        val apiArgs = JSONObject()
        NovaEngineWiring.prepareChildArgs(NovaEngines.EngineId.API, "call", "", apiArgs)
        ok(apiArgs.optString("server") == NovaMcp.SISTER_SERVER, "a blank API call defaults to Nova-Powers PC")
        ok(NovaEngineWiring.engineByName("building") == null && NovaEngineWiring.engineByName("god's eye") == null,
            "removed Powers engine names do not resolve")
        ok(NovaEngineWiring.operationsFor(NovaEngines.EngineId.ROUTER).isEmpty(),
            "the router remains an internal service")
        val started = NovaEngineWiring.toolCore("start", "planning", "", door, 1_100L)
        ok(started.contains("No engine job was started") && door.jobsFor(NovaEngines.EngineId.PLANNING).isEmpty(),
            "legacy start refuses and creates no record")
        val admitted = door.admit(NovaEngines.EngineId.PLANNING, 1_150L)!!
        door.transition(admitted.jobId, NovaEngines.JobState.RUNNING, 1_160L, "fixture job")
        val doorJobs = door.jobsFor(NovaEngines.EngineId.PLANNING)
        val ledgerRead = NovaEngineWiring.toolCore("ledger", "", "", door, 1_300L)
        ok(ledgerRead.contains(doorJobs[0].jobId) && ledgerRead.contains("running"), "the ledger reads the job back with its state")
        val stopped = NovaEngineWiring.toolCore("stop", "", doorJobs[0].jobId, door, 1_400L)
        ok(stopped.contains("Stopped") && doorJobs[0].state == NovaEngines.JobState.STOPPED, "stop settles the named job")
        ok(NovaEngineWiring.toolCore("stop", "", doorJobs[0].jobId, door, 1_500L).contains("already stands stopped"), "a settled job cannot be stopped twice — named")
        ok(NovaEngineWiring.engineByName("tool-factory") == null, "removed engine names do not resolve in spoken form")
        val liveA = door.admit(NovaEngines.EngineId.EXECUTION, 1_600L)!!
        door.transition(liveA.jobId, NovaEngines.JobState.RUNNING, 1_610L, "fixture job")
        val liveB = door.admit(NovaEngines.EngineId.PLUGIN, 1_700L)!!
        door.transition(liveB.jobId, NovaEngines.JobState.RUNNING, 1_710L, "fixture job")
        val stopAll = NovaEngineWiring.toolCore("stop", "", "all", door, 1_800L)
        ok(stopAll.contains("Stopped 2 engine job(s)"), "stop-all stops every live job and counts them")
        val roundTrip = NovaEngines.EngineLedger.fromJson(door.toJson())
        ok(roundTrip.jobsFor(NovaEngines.EngineId.PLANNING).size == 1 && roundTrip.job(doorJobs[0].jobId)?.state == NovaEngines.JobState.STOPPED, "the ledger persists through its JSON round-trip")

        println("== §SHOW-USAGE: the display names what is in use, from the records ==")
        // A worked turn: the plan step's via names the engine
        // (the ledger job's own record) + the model the
        // dispatch record says served; the verdict step names
        // the reasoning engine + its model.
        val usageLedger = NovaEngines.EngineLedger()
        val usagePort = ScriptedPort(listOf(PLAN_JSON, VERDICT_JSON))
        usagePort.lastServedModel = "model-a-head"
        val usageGate = NovaEngineWiring.planGate("Fix the store page", usagePort, usageLedger, 2_000L)
        ok(usageGate is NovaEngineWiring.PlanGate.Held, "usage: the worked turn's plan is held")
        val usageHeld = usageGate as NovaEngineWiring.PlanGate.Held
        ok(usageHeld.via == "Planning engine · model-a-head", "usage: the plan step names the engine from the ledger job + the serving model from the dispatch record (got '${usageHeld.via}')")
        val usageSettled = NovaEngineWiring.settleGate(
            "Fix the store page", usageHeld,
            listOf(NovaEngineWiring.WorkOutcome("edit_file", true), NovaEngineWiring.WorkOutcome("compile_check", true)),
            usagePort, usageLedger, 2_100L
        )
        ok(usageSettled is NovaEngineWiring.SettleGate.Judged, "usage: the worked turn is judged")
        ok((usageSettled as NovaEngineWiring.SettleGate.Judged).via == "Reasoning engine · model-a-head", "usage: the verdict step names the reasoning engine + its serving model (got '${usageSettled.via}')")
        // Fallthrough: the walk's second slot served — the
        // dispatch record names IT, and the display follows.
        val fallPort = ScriptedPort(listOf(PLAN_JSON))
        fallPort.lastServedModel = "model-b-second-slot"
        val fallGate = NovaEngineWiring.planGate("Fix the store page", fallPort, NovaEngines.EngineLedger(), 2_200L)
        ok(fallGate is NovaEngineWiring.PlanGate.Held && fallGate.via == "Planning engine · model-b-second-slot", "usage: a fallthrough turn names the second model — the one that actually served")
        // No dispatch record (a port that carries none): the
        // engine stands, no model is invented.
        val barePort = NovaEngineBrains.BrainPort { prompt -> if (prompt.contains("plan", ignoreCase = true)) PLAN_JSON else "" }
        val bareGate = NovaEngineWiring.planGate("Fix the store page", barePort, NovaEngines.EngineLedger(), 2_300L)
        ok(bareGate is NovaEngineWiring.PlanGate.Held && bareGate.via == "Planning engine", "usage: no dispatch record, no model named — the engine alone stands (got '${(bareGate as? NovaEngineWiring.PlanGate.Held)?.via}')")
        // The agent/tool names: the runner's mapping, keyed on
        // the call's real tool record.
        ok(NovaSteps.subsystemForTool("phone_hands") == "NovaPhoneHands", "usage: phone_hands names her hands")
        ok(NovaSteps.subsystemForTool("browser_job") == "NovaAgentBrowser", "usage: browser_job names her browser agent")
        ok(NovaSteps.subsystemForTool("bash") == "NovaLinux" && NovaSteps.subsystemForTool("linuxRunCommand") == "NovaLinux", "usage: the shell tools name her Linux")
        ok(NovaSteps.subsystemForTool("read_file") == "" && NovaSteps.subsystemForTool("edit_file") == "", "usage: a step with no named subsystem gets no invented name")
        // The stamp + the display: a stamped step's breakdown
        // carries the name; an unstamped step's does not.
        NovaSteps.withOwner("usageTurn") {
            NovaSteps.beginToolCall("call-usage-1")
            val stamped = NovaSteps.emit("tool", "terminal", "Ran the build")
            NovaSteps.endToolCall()
            val plain = NovaSteps.emit("tool", "read", "Read the store")
            ok(NovaSteps.stampViaForCall("call-usage-1", NovaSteps.subsystemForTool("bash")) == 1, "usage: the stamp lands on the call's own step")
            ok(stamped.via == "NovaLinux" && stamped.toJson().optString("via") == "NovaLinux", "usage: the name rides the step's record")
            ok(NovaStepsView.railStepBreakdown(stamped.toJson()).contains("NovaLinux"), "usage: the worked step's breakdown names the machinery")
            ok(NovaStepsView.railStepBreakdown(plain.toJson()).none { it.contains("Nova") }, "usage: the plain step's breakdown invents nothing")
        }

        println("== the source seams ==")
        val chat = src("NovaChat.kt")
        val brains = src("NovaBrains.kt")
        val wiring = src("NovaEngineWiring.kt")
        val workshop = src("NovaEngineWorkshopPage.kt")
        ok(chat.contains("NovaEngineWiring.onWorkCall(ctx, c.name)"), "NovaChat's work funnel carries the plan-gate seam")
        ok(chat.contains("NovaEngineWiring.onWorkResult(ctx, c.name, resultText)"), "NovaChat's work funnel carries the outcome seam")
        ok(chat.contains("NovaEngineWiring.onTurnSettle(ctx)"), "NovaChat's settle carries the verdict seam")
        ok(chat.contains("\"engines\" -> when (args.optString(\"action\", \"list\").lowercase())") &&
            chat.contains("runEngineTask(ctx, args)") && chat.contains("NovaEngineWiring.toolEngines(args)"),
            "executeTool dispatches task runs and preserves registry actions")
        ok(chat.contains("private fun runEngineTask(ctx: NovaTurnContext, args: JSONObject)") &&
            chat.contains("NovaEngineBrains.planFor(task") && chat.contains("NovaEngineBrains.reasonAbout(task") &&
            chat.contains("NovaDiagnose.start(storeDir, symptom)") &&
            chat.contains("executeTool(ctx, child)") &&
            chat.contains("EngineId.UI_HARNESS") && !chat.contains("EngineId.CREATIVE"),
            "task runs use validated cores or re-enter the ordinary tool funnel")
        ok(wiring.contains("fun operationsFor(engine: NovaEngines.EngineId)") &&
            wiring.contains("fun toolFor(engine: NovaEngines.EngineId, operation: String)") &&
            wiring.contains("NovaEngines.EngineId.ROUTER -> null") &&
            chat.contains("NovaEngineWiring.recordWorkshopActivity(engine, ctx.turnId"),
            "the workshop route table is centralized and task activity reaches the shared board")
        ok(brains.contains("Her engine registry has 11 engines") && brains.contains("UI harness") &&
            src("NovaMcp.kt").contains("fun powersDownFallback") &&
            src("NovaContext.kt").contains("Nova-Powers PC is the server"),
            "the prompt, registry text, and MCP door name Powers as server and Linux as the down fallback")
        ok(workshop.contains("fun page(act: NovaMainActivity") && workshop.contains("Run in workshop") &&
            workshop.contains("NovaChat.sendUser(") &&
            src("NovaCabinetPage.kt").contains("Engine Workshop — connected modules and recent jobs") &&
            src("NovaSettings.kt").contains("NovaEngineWorkshopPage.page(act, inner, refresh)"),
            "the Cabinet opens the native engine workshop, with task forms routed through chat")
        ok(brains.contains("\"engines\"") && brains.contains("toolOaEngines()") && brains.contains("toolGEngines()"), "NovaBrains carries the door's name + both provider schemas")
        ok(File(root, "project/src/com/nova/agent/NovaEngineWiring.kt").isFile, "the wiring stands as its own production file")

        if (failures == 0) {
            println("ENGINESWIRING FIXTURE: ALL PASS")
        } else {
            println("ENGINESWIRING FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
