package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * SubAgentsFixture — host proof for the Sister set, Lane A
 * (owner word "Yes build now please", 2026-11-29): sub-agents
 * and workflows inside her unified loop, as model-facing
 * doors onto the shipped roster worker machinery.
 *
 * Legs:
 *  1. SHAPES (pure, over a JSON root): slugify; define →
 *     list → show round-trip under the namespaced slug;
 *     redefine replaces; remove lands; the refusals (no
 *     name, no document, document past the cap) define
 *     nothing; a shape's roster entry stands past the
 *     shipped census with its division and first line.
 *  2. AGENT RESOLUTION: a shape resolves by namespaced
 *     slug, plain slug and display name; a roster slug and
 *     an unknown name stand as typed (never substituted).
 *  3. SWARM PARSING: well-formed parts become subtasks in
 *     order with shape resolution applied; empty, over-cap,
 *     agent-less, task-less and over-long parts refuse
 *     whole with a named error.
 *  4. WORKFLOW DEFINITIONS (pure): define → list → show;
 *     the refusals (no steps, too many, a step with no
 *     agent, no task, an over-long task) define nothing;
 *     remove lands.
 *  5. WORKFLOW ENGINE (fake runner): steps run IN ORDER;
 *     each step reads the earlier steps' folded results as
 *     its context; a failed step lands in its own slot and
 *     the job CONTINUES with the failure in the next step's
 *     context; a throwing runner lands as a named failure;
 *     a stop between steps records the unrun steps as
 *     not-run parts, named as such.
 *  6. REGISTRY: open → running read says not-done plainly;
 *     parts land; settle derives its state from the parts
 *     (all ok → DONE; any failed → DONE_WITH_FAILURES; a
 *     honoured stop → STOPPED; no parts → FAILED); fail()
 *     names its reason; requestStop on a settled run is a
 *     no-op; an unknown run reads as absent.
 *  7. REPORTS: the list text names runs, shapes and
 *     workflows; one run's report carries every part in its
 *     slot (RosterExecutor fold), a failure named, and a
 *     running run's report says what is not back is not
 *     done.
 *  8. TOOL CENSUS: the five names stand at the END of
 *     ALL_TOOL_NAMES in order (44 → 49, shipped order
 *     untouched); PLANNING and WORKING carry all five;
 *     PHONE, VOICE, LOCAL and WORKER carry none; the full
 *     set carries all five; OA and G declarations exist for
 *     each, named right, with a non-blank description.
 *  9. PERMISSIONS: the reading actions classify Read-only
 *     (define list/show, manage list/result, workflow
 *     list/show); defining, invoking, swarming, running
 *     and stopping classify Edit.
 * 10. SOURCE NEEDLES: the dispatch branches stand in
 *     NovaChat for all five tools; the runtime routes
 *     through RosterExecutor and runRosterWorker with the
 *     run's stop flag; executeWorkerTool names none of the
 *     five (a worker never spawns workers).
 *
 * Usage: SubAgentsFixture <tempdir> <tree-root>
 */
object SubAgentsFixture {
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

    private fun wr(slug: String, name: String, task: String, ok: Boolean, text: String) =
        RosterExecutor.WorkerResult(slug, name, task, ok, text)

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        val srcDir = File(tree, "project/src/com/nova/agent")

        // ---------- 1. shapes ----------
        check("slugify: words to hyphens", NovaSubAgents.slugify("Mail Sleuth!") == "mail-sleuth")
        check("slugify: blank name is empty", NovaSubAgents.slugify("  —  ") == "")
        check("slugify: runs collapse", NovaSubAgents.slugify("a  --  b") == "a-b")

        val shapeRoot = JSONObject()
        val (shape, shapeErr) = NovaSubAgents.defineShape(
            shapeRoot, "Mail Sleuth", "You read mail and bring back what matters."
        )
        check("define: a shape stands", shape != null && shapeErr == null)
        check("define: namespaced slug", shape?.slug == "agent-mail-sleuth")
        check("define: default division", shape?.division == NovaSubAgents.SHAPE_DIVISION)
        val listed = NovaSubAgents.listShapes(shapeRoot)
        check("define: list round-trips", listed.size == 1 && listed[0].instructions.startsWith("You read mail"))
        check("show: shapeFor finds it", NovaSubAgents.shapeFor(shapeRoot, "agent-mail-sleuth")?.name == "Mail Sleuth")

        val vesperRoot = JSONObject()
        check("Vesper: default GPT-style profile installs", NovaSubAgents.ensureVesper(vesperRoot))
        val vesper = NovaSubAgents.shapeFor(vesperRoot, NovaSubAgents.VESPER_SLUG)
        check(
            "Vesper: named, editable read-only worker profile stands",
            vesper?.name == "Vesper" && vesper.division == "Personal assistant" &&
                vesper.instructions.contains("inside Nova") && vesper.instructions.contains("never")
        )
        check("Vesper: existing owner profile is preserved", !NovaSubAgents.ensureVesper(vesperRoot))
        check(
            "Vesper: resolves through the same worker entry",
            vesper != null && NovaSubAgents.entryFor(vesper, 100).slug == NovaSubAgents.VESPER_SLUG
        )
        check(
            "Vesper: group mention resolves to her named worker seat",
            NovaGroupChat.addresseeOf("@Vesper, review this", NovaSubAgents.listShapes(vesperRoot), false) ==
                NovaSubAgents.VESPER_SLUG
        )

        val (reShape, _) = NovaSubAgents.defineShape(
            shapeRoot, "Mail Sleuth", "Second version of the document."
        )
        check(
            "redefine: replaces in place",
            reShape != null && NovaSubAgents.listShapes(shapeRoot).size == 1 &&
                NovaSubAgents.shapeFor(shapeRoot, "agent-mail-sleuth")?.instructions == "Second version of the document."
        )

        val emptyRoot = JSONObject()
        check(
            "refuse: no usable name",
            NovaSubAgents.defineShape(emptyRoot, "!!!", "doc").first == null &&
                NovaSubAgents.listShapes(emptyRoot).isEmpty()
        )
        check(
            "refuse: no document",
            NovaSubAgents.defineShape(emptyRoot, "Named", "  ").first == null &&
                NovaSubAgents.listShapes(emptyRoot).isEmpty()
        )
        check(
            "refuse: document past the cap, whole",
            NovaSubAgents.defineShape(emptyRoot, "Named", "x".repeat(NovaSubAgents.INSTRUCTIONS_CAP + 1)).first == null &&
                NovaSubAgents.listShapes(emptyRoot).isEmpty()
        )
        check(
            "cap edge: a document at the cap stands",
            NovaSubAgents.defineShape(emptyRoot, "Named", "x".repeat(NovaSubAgents.INSTRUCTIONS_CAP)).first != null
        )

        val entry = NovaSubAgents.entryFor(shape!!, 0)
        check(
            "entry: past the census, division + first line ride",
            entry.rank >= 1000 && entry.slug == "agent-mail-sleuth" &&
                entry.division == NovaSubAgents.SHAPE_DIVISION &&
                entry.description.contains("You read mail")
        )
        check(
            "remove: lands and reads absent",
            NovaSubAgents.removeShape(shapeRoot, "agent-mail-sleuth") &&
                NovaSubAgents.listShapes(shapeRoot).isEmpty() &&
                !NovaSubAgents.removeShape(shapeRoot, "agent-mail-sleuth")
        )

        // ---------- 2. agent resolution ----------
        val resRoot = JSONObject()
        NovaSubAgents.defineShape(resRoot, "Mail Sleuth", "doc")
        val shapes = NovaSubAgents.listShapes(resRoot)
        check("resolve: namespaced slug", NovaSubAgents.resolveAgent("agent-mail-sleuth", shapes) == "agent-mail-sleuth")
        check("resolve: plain slug", NovaSubAgents.resolveAgent("mail-sleuth", shapes) == "agent-mail-sleuth")
        check("resolve: display name", NovaSubAgents.resolveAgent("Mail Sleuth", shapes) == "agent-mail-sleuth")
        check("resolve: roster slug stands", NovaSubAgents.resolveAgent("historian", shapes) == "historian")
        check("resolve: unknown stands as typed", NovaSubAgents.resolveAgent("nobody", shapes) == "nobody")

        // ---------- 3. swarm parsing ----------
        val parts = JSONArray()
            .put(JSONObject().put("agent", "Mail Sleuth").put("task", "read the inbox"))
            .put(JSONObject().put("agent", "historian").put("task", "check the dates"))
        val (subtasks, parseErr) = NovaSubAgents.parseParts(parts, shapes)
        check(
            "swarm: parts become subtasks in order, shapes resolved",
            parseErr == null && subtasks != null && subtasks.size == 2 &&
                subtasks[0].slug == "agent-mail-sleuth" && subtasks[1].slug == "historian"
        )
        check(
            "swarm refuse: empty",
            NovaSubAgents.parseParts(JSONArray(), shapes).first == null
        )
        val tooMany = JSONArray()
        repeat(NovaSubAgents.MAX_SWARM_PARTS + 1) {
            tooMany.put(JSONObject().put("agent", "historian").put("task", "t"))
        }
        check("swarm refuse: over the cap", NovaSubAgents.parseParts(tooMany, shapes).first == null)
        check(
            "swarm refuse: a part with no agent",
            NovaSubAgents.parseParts(
                JSONArray().put(JSONObject().put("task", "t")), shapes
            ).first == null
        )
        check(
            "swarm refuse: a part with no task",
            NovaSubAgents.parseParts(
                JSONArray().put(JSONObject().put("agent", "historian")), shapes
            ).first == null
        )
        check(
            "swarm refuse: an over-long task",
            NovaSubAgents.parseParts(
                JSONArray().put(
                    JSONObject().put("agent", "historian")
                        .put("task", "x".repeat(NovaSubAgents.TASK_CAP + 1))
                ), shapes
            ).first == null
        )

        // ---------- 4. workflow definitions ----------
        val wfRoot = JSONObject()
        val stepsJson = JSONArray()
            .put(JSONObject().put("agent", "historian").put("task", "gather the dates"))
            .put(JSONObject().put("agent", "Mail Sleuth").put("task", "draft the summary"))
        val (wf, wfErr) = NovaSubAgents.defineWorkflow(wfRoot, "Morning Brief", stepsJson)
        check("workflow define: stands", wf != null && wfErr == null)
        check("workflow define: flow slug", wf?.slug == "flow-morning-brief")
        check(
            "workflow define: steps in order",
            wf?.steps?.map { it.agent } == listOf("historian", "Mail Sleuth")
        )
        check(
            "workflow list/show round-trip",
            NovaSubAgents.listWorkflows(wfRoot).size == 1 &&
                NovaSubAgents.workflowFor(wfRoot, "flow-morning-brief")?.steps?.size == 2
        )
        val wfEmpty = JSONObject()
        check(
            "workflow refuse: no steps",
            NovaSubAgents.defineWorkflow(wfEmpty, "X", JSONArray()).first == null &&
                NovaSubAgents.listWorkflows(wfEmpty).isEmpty()
        )
        val manySteps = JSONArray()
        repeat(NovaSubAgents.MAX_WORKFLOW_STEPS + 1) {
            manySteps.put(JSONObject().put("agent", "historian").put("task", "t"))
        }
        check(
            "workflow refuse: too many steps",
            NovaSubAgents.defineWorkflow(wfEmpty, "X", manySteps).first == null
        )
        check(
            "workflow refuse: a step with no agent",
            NovaSubAgents.defineWorkflow(
                wfEmpty, "X",
                JSONArray().put(JSONObject().put("task", "t"))
            ).first == null
        )
        check(
            "workflow refuse: a step with no task",
            NovaSubAgents.defineWorkflow(
                wfEmpty, "X",
                JSONArray().put(JSONObject().put("agent", "historian"))
            ).first == null
        )
        check(
            "workflow remove: lands",
            NovaSubAgents.removeWorkflow(wfRoot, "flow-morning-brief") &&
                NovaSubAgents.listWorkflows(wfRoot).isEmpty()
        )

        // ---------- 5. workflow engine ----------
        val twoStep = NovaSubAgents.Workflow(
            "flow-t", "T",
            listOf(
                NovaSubAgents.WorkflowStep("historian", "gather"),
                NovaSubAgents.WorkflowStep("writer", "draft")
            )
        )
        val seenContexts = ArrayList<String>()
        val okRunner = NovaSubAgents.StepRunner { step, context, _ ->
            seenContexts.add(context)
            wr(step.agent, step.agent, step.task, true, "result of ${step.agent}")
        }
        val (okParts, okStopped) = NovaSubAgents.runWorkflowSteps(twoStep, okRunner) { false }
        check("engine: both steps ran, not stopped", okParts.size == 2 && !okStopped)
        check(
            "engine: order kept, second step read the first's result",
            seenContexts.size == 2 && seenContexts[0].isEmpty() &&
                seenContexts[1].contains("result of historian")
        )

        val failRunner = NovaSubAgents.StepRunner { step, context, index ->
            if (index == 0) {
                wr(step.agent, step.agent, step.task, false, "Step 1 (historian) failed — the archive was empty")
            } else {
                wr(step.agent, step.agent, step.task, true, "drafted around the gap: ctx=${context.contains("archive was empty")}")
            }
        }
        val (failParts, _) = NovaSubAgents.runWorkflowSteps(twoStep, failRunner) { false }
        check(
            "engine: a failed step lands in its slot and the job continues",
            failParts.size == 2 && !failParts[0].ok && failParts[1].ok &&
                failParts[1].text.contains("drafted around the gap: ctx=true")
        )

        val throwRunner = NovaSubAgents.StepRunner { _, _, _ -> throw IllegalStateException("boom") }
        val (throwParts, _) = NovaSubAgents.runWorkflowSteps(
            NovaSubAgents.Workflow("flow-x", "X", listOf(NovaSubAgents.WorkflowStep("a", "t"))),
            throwRunner
        ) { false }
        check(
            "engine: a throwing runner lands as a named failure",
            throwParts.size == 1 && !throwParts[0].ok && throwParts[0].text.contains("boom")
        )

        var stopChecks = 0
        val stopRunner = NovaSubAgents.StepRunner { step, _, _ ->
            wr(step.agent, step.agent, step.task, true, "ran")
        }
        val (stopParts, stopHonoured) = NovaSubAgents.runWorkflowSteps(twoStep, stopRunner) {
            stopChecks++; stopChecks > 1
        }
        check(
            "engine: a stop between steps records the unrun step as not-run",
            stopHonoured && stopParts.size == 2 && stopParts[0].ok &&
                !stopParts[1].ok && stopParts[1].text.contains("was not run")
        )

        val longFold = (1..8).map { wr("s$it", "W$it", "t", true, "y".repeat(900)) }
        val bounded = NovaSubAgents.stepContext(longFold)
        check(
            "engine: step context is bounded with the fold stated",
            bounded.length <= NovaSubAgents.STEP_CONTEXT_CAP + 120 && bounded.contains("folded")
        )

        // ---------- 6. registry ----------
        NovaSubAgents.Registry.clearForTest()
        val run1 = NovaSubAgents.Registry.open(NovaSubAgents.Kind.INVOKE, "historian — check dates", 1000L)
        check("registry: first handle", run1.id == "sa-1")
        check(
            "registry: a running read says not-done",
            NovaSubAgents.reportFor(run1).contains("still running") &&
                NovaSubAgents.reportFor(run1).contains("not done")
        )
        run1.addPart(wr("historian", "Historian", "check dates", true, "the dates check out"))
        NovaSubAgents.Registry.settle(run1, 2000L, stopped = false)
        check(
            "registry: all parts ok settles DONE",
            run1.state == NovaSubAgents.State.DONE &&
                NovaSubAgents.reportFor(run1).contains("the dates check out")
        )

        val run2 = NovaSubAgents.Registry.open(NovaSubAgents.Kind.SWARM, "swarm of 2", 3000L)
        run2.addPart(wr("a", "A", "t", true, "fine"))
        run2.addPart(wr("b", "B", "t", false, "Worker failed — B (b): the road was closed"))
        NovaSubAgents.Registry.settle(run2, 4000L, stopped = false)
        check(
            "registry: a failed part settles DONE_WITH_FAILURES, named in its slot",
            run2.state == NovaSubAgents.State.DONE_WITH_FAILURES &&
                NovaSubAgents.reportFor(run2).contains("the road was closed")
        )

        val run3 = NovaSubAgents.Registry.open(NovaSubAgents.Kind.WORKFLOW, "flow", 5000L)
        check(
            "registry: stop asked of a running run stands",
            NovaSubAgents.Registry.requestStop(run3.id) && run3.isStopRequested()
        )
        run3.addPart(wr("step-1", "historian", "t", false, "Step 1 was not run — the workflow was stopped before it."))
        NovaSubAgents.Registry.settle(run3, 6000L, stopped = true)
        check("registry: a honoured stop settles STOPPED", run3.state == NovaSubAgents.State.STOPPED)
        check(
            "registry: stop on a settled run is a no-op",
            !NovaSubAgents.Registry.requestStop(run3.id)
        )

        val run4 = NovaSubAgents.Registry.open(NovaSubAgents.Kind.INVOKE, "ghost — vanish", 7000L)
        NovaSubAgents.Registry.fail(run4, 8000L, "that slug is not in the roster")
        check(
            "registry: fail() settles FAILED with its reason standing",
            run4.state == NovaSubAgents.State.FAILED &&
                NovaSubAgents.reportFor(run4).contains("not in the roster")
        )
        check("registry: an unknown run reads absent", NovaSubAgents.Registry.get("sa-99") == null)
        check(
            "registry: the list carries every run in order",
            NovaSubAgents.Registry.list().map { it.id } == listOf("sa-1", "sa-2", "sa-3", "sa-4")
        )

        // ---------- 7. reports ----------
        val listText = NovaSubAgents.listText(
            NovaSubAgents.Registry.list(),
            NovaSubAgents.listShapes(resRoot),
            NovaSubAgents.listWorkflows(wfRoot)
        )
        check(
            "reports: the list names runs, shapes and workflows",
            listText.contains("sa-1") && listText.contains("agent-mail-sleuth") &&
                listText.contains("Sub-agent runs:")
        )
        check(
            "reports: state words are plain",
            NovaSubAgents.stateWord(NovaSubAgents.State.DONE_WITH_FAILURES).contains("failures named")
        )

        // ---------- 8. tool census ----------
        val names = NovaBrains.ALL_TOOL_NAMES
        // BUILD 104 (vc196) FREEZE RE-PIN (2026-11-29, parent
        // grant — RP-104-5): census 51 -> 56 (Lane B's four
        // appended at build 103, self_evolve at build 104).
        // BUILD 107 (vc199) FREEZE RE-PIN (2026-11-30, parent
        // grant — RP-107-5): census 56 -> 58 (Lane F's two —
        // adversarial_verify + bus_sync — appended at
        // build 107).
        // BUILD 109 (vc201) FREEZE RE-PIN (2026-11-30, parent
        // grant — RP-M-9): census 58 -> 59 (the marketing
        // engine's one — marketing — appended at build 109).
        // vc206 (Section C) FREEZE RE-PIN (2026-11-30 —
        // RP-206-C5): census 59 -> 67 (the eight new
        // connector tools at the connector block, indices
        // 34-41; the five shift by eight, order untouched).
        check("census: 64 tools [vc218 §ENGINE-WIRING (F1): 63 -> 64, engines appended at the end]", names.size == 64)
        check(
            "census: the five stand in order, shipped order untouched (Lane B's four and self_evolve appended after them)",
            names.subList(51, 56) == listOf(
                "invoke_subagent", "define_subagent", "manage_subagents", "swarm", "run_workflow"
            ) && names[48] == "browser_job"
        )
        val five = setOf("invoke_subagent", "define_subagent", "manage_subagents", "swarm", "run_workflow")
        check(
            "census: PLANNING and WORKING carry all five",
            NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.PLANNING, false).containsAll(five) &&
                NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.WORKING, false).containsAll(five)
        )
        check(
            "census: PHONE, VOICE, WORKER carry none (vc212: the LOCAL seat is gone with the local brain)",
            listOf(
                NovaBrains.ToolSeat.PHONE, NovaBrains.ToolSeat.VOICE,
                NovaBrains.ToolSeat.WORKER
            ).all { seat -> NovaBrains.toolNamesForSeat(seat, false).none { it in five } }
        )
        check(
            "census: the full set carries all five",
            NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.VOICE, true).containsAll(five)
        )
        val oaNames = HashSet<String>()
        val oaArr = NovaBrains.allOaTools()
        for (i in 0 until oaArr.length()) {
            oaNames.add(oaArr.getJSONObject(i).getJSONObject("function").getString("name"))
        }
        val gNames = HashSet<String>()
        val gArr = NovaBrains.allGTools()
        for (i in 0 until gArr.length()) {
            gNames.add(gArr.getJSONObject(i).getString("name"))
        }
        check(
            "census: OA + G declarations exist for all five, in the full arrays [vc218 §ENGINE-WIRING: the full arrays carry 64 — the engines door appended to both chains]",
            oaNames.containsAll(five) && gNames.containsAll(five) &&
                oaArr.length() == 64 && gArr.length() == 64
        )
        check(
            "census: descriptions stand non-blank",
            listOf(
                NovaSubAgents.INVOKE_DESC, NovaSubAgents.DEFINE_DESC,
                NovaSubAgents.MANAGE_DESC, NovaSubAgents.SWARM_DESC,
                NovaSubAgents.WORKFLOW_DESC
            ).all { it.length > 80 }
        )

        // ---------- 9. permissions ----------
        fun stateOf(tool: String, args: String) = NovaAgentPerms.requiredState(tool, args)
        check(
            "perms: reading actions are Read-only",
            stateOf("define_subagent", "{\"action\":\"list\"}") == NovaAgentPerms.STATE_READONLY &&
                stateOf("define_subagent", "{\"action\":\"show\"}") == NovaAgentPerms.STATE_READONLY &&
                stateOf("manage_subagents", "{\"action\":\"list\"}") == NovaAgentPerms.STATE_READONLY &&
                stateOf("manage_subagents", "{\"action\":\"result\"}") == NovaAgentPerms.STATE_READONLY &&
                stateOf("run_workflow", "{\"action\":\"list\"}") == NovaAgentPerms.STATE_READONLY &&
                stateOf("run_workflow", "{\"action\":\"show\"}") == NovaAgentPerms.STATE_READONLY
        )
        check(
            "perms: work actions are Edit",
            stateOf("define_subagent", "{\"action\":\"define\"}") == NovaAgentPerms.STATE_EDIT &&
                stateOf("manage_subagents", "{\"action\":\"stop\"}") == NovaAgentPerms.STATE_EDIT &&
                stateOf("run_workflow", "{\"action\":\"run\"}") == NovaAgentPerms.STATE_EDIT &&
                stateOf("invoke_subagent", "{}") == NovaAgentPerms.STATE_EDIT &&
                stateOf("swarm", "{}") == NovaAgentPerms.STATE_EDIT
        )

        // ---------- 10. source needles ----------
        val chatSrc = File(srcDir, "NovaChat.kt").readText()
        for (tool in five) {
            check("needle: dispatch branch stands for $tool", chatSrc.contains("\"$tool\" ->"))
        }
        check(
            "needle: the runtime routes through the shipped executor + worker loop",
            chatSrc.contains("RosterExecutor.execute(") &&
                chatSrc.contains("runRosterWorker(") &&
                chatSrc.contains("stopFlag = { run.isStopRequested() }")
        )
        check(
            "needle: sub-agent and workflow outputs pass through the owner-controlled adversarial gate before settling",
            chatSrc.contains("private fun gateWorkerResults(") &&
                chatSrc.contains("NovaSwarmGate.verifyParts(chunk, candidates)") &&
                chatSrc.contains("val results = gateWorkerResults(ctx, rawResults)") &&
                chatSrc.contains("val part = gateWorkerResults(ctx, listOf(rawPart)).first()")
        )
        check(
            "needle: launched worker and workflow runs have durable job records that settle from actual results",
            chatSrc.contains("private fun startDurableSubAgentJob(") &&
                chatSrc.contains("NovaJobs.create(") &&
                chatSrc.contains("NovaJobs.transition(id, NovaJobs.JobState.RUNNING") &&
                chatSrc.contains("private fun settleDurableSubAgentJob(") &&
                chatSrc.contains("NovaJobs.JobState.SUCCEEDED") &&
                chatSrc.contains("NovaJobs.JobState.FAILED")
        )
        check(
            "needle: bot work memory records a private-data-safe receipt from real settled runs",
            chatSrc.contains("NovaBotRegistry.appendBotMemory(") &&
                chatSrc.contains("result sha256=\$digest") &&
                chatSrc.contains("private fun journalSubAgentSettle(run: NovaSubAgents.Run)")
        )
        val workflowSource = chatSrc.substringAfter("private fun launchWorkflowRun(").substringBefore("// ---------- the five tools' executors ----------")
        check(
            "needle: workflow progress step settles after the asynchronous run, not at launch",
            workflowSource.indexOf("subAgentPool.execute") >= 0 &&
                workflowSource.indexOf("step.done(") > workflowSource.indexOf("subAgentPool.execute") &&
                workflowSource.indexOf("step.fail(") > workflowSource.indexOf("subAgentPool.execute")
        )
        val rosterWorker = chatSrc.substringAfter("private fun runRosterWorker(")
            .substringBefore("// ---------- the five tools' executors ----------")
        check(
            "needle: stop requests abort an in-flight model read and prevent later worker tool calls",
            rosterWorker.contains("stopRequested = { ctx.stopRequested || stopFlag?.invoke() == true }") &&
                rosterWorker.contains("if (ctx.stopRequested || stopFlag?.invoke() == true) {\n                journalWorkerPrune()")
        )
        val workerDoor = chatSrc.substringAfter("private fun executeWorkerToolInner")
            .substringBefore("private fun ")
        check(
            "needle: the worker door names none of the five",
            five.none { workerDoor.contains("\"$it\"") }
        )

        println("SubAgentsFixture: $checks checks, $failures failures")
        if (failures == 0) {
            println("ALL PASS")
        } else {
            println("FAILURES: $failures")
            kotlin.system.exitProcess(1)
        }
    }
}
