// Step engine + step list — the STEP-LIST lane (2026-11-29;
// owner: "I want the full list" 06:41 EST; the words amendment
// 06:45 EST — the expansion carries her words in full; the
// engine redirect 06:46 EST — "Give her a engine for it").
// Proven here, at the seams the build names:
//   Leg A — THE GUARANTEE at the funnel's own call pattern:
//     a multi-action turn driven exactly as the loop drives
//     (holder set, branch production, engine close) emits ONE
//     step per real action, in order — a branch-authored step
//     is ADOPTED (never duplicated, never rewritten), a silent
//     branch gains the engine's step in her doing-words, a
//     door-refused call and a thrown call settle FAILED.
//   Leg B — THE REAL FUNNEL: NovaChat.executeToolStepped
//     itself, driven with an unknown tool (the dispatch else)
//     and with a head-refused call on a SEND turn — the record
//     gains exactly one engine step per call, settled from how
//     the call ended.
//   Leg C — THE LIST: NovaStepEngine.rows over the face record
//     (the same ledger the pill's feeders read) — every
//     episode a row, in order; her words in full (a step's
//     tell whole, a thinking row's text whole, growing live);
//     the current step marked; and NEVER-DISAGREE: every
//     row's phrase equals NovaUnderLogo.lineFor for its step,
//     and the pill's own feeder (NovaChat.zoneStepFor) names
//     the running row's step.
//   Leg D — NO CAP: forty actions, forty rows, nothing folded.
//   Leg E — THE WIRING CENSUS over the shipped sources: every
//     dispatch site routes through the funnel; the pill's tap,
//     the panel and the tick's list drive stand in
//     NovaMainActivity; the pill's own law is unmoved
//     (MIN_HOLD 5000, zoneLine semantics).
//     BUILD 105 AMENDMENT (Episode 60 — owner, 2026-11-29
//     16:06 EST): the zoneLine half of that law DID move,
//     in this very build, by his word — the pill now shows
//     the running step or nothing. Leg E's zoneLine leg is
//     re-pinned to the new law; MIN_HOLD stands unmoved.
// The live turn on his phone — a real brain's rounds stepping
// every action in the list on device — is the DEVICE LEG,
// named in the lane report, not claimed here.
// Run: StepListFixture <tempdir> <treeRoot>

package com.nova.agent

import java.io.File

private var failures = 0
private var checks = 0

private fun ok(cond: Boolean, label: String) {
    checks++
    if (cond) println("  PASS  $label")
    else { failures++; println("  FAIL  $label") }
}

private fun eq(got: Any?, want: Any?, label: String) {
    checks++
    if (got == want) println("  PASS  $label")
    else { failures++; println("  FAIL  $label — got=<$got> want=<$want>") }
}

object StepListFixture {

    private fun create(chatId: String, text: String): NovaTurnContext {
        val ctx = NovaTurnRegistry.create(
            chatId, NovaChat.accountGeneration(), NovaStore.accountScope,
            TurnOrigin.OWNER, text, false, null
        )
        ctx.concurrentRole = ConcurrentRole.JOB
        return ctx
    }

    /** The production claim shape (StepsFeedFixture's mould):
     *  the claim funnel plus the face keys it sets on device. */
    private fun claimVisible(ctx: NovaTurnContext) {
        NovaChat.markClaimedAndNotify(ctx)
        NovaSteps.uiRunningKeys = NovaTurnRegistry.runningTurnsFor(ctx.chatId).map { it.turnId }.toSet()
        NovaSteps.activeOwnerKey = ctx.turnId
        NovaSteps.uiOwnerKey = ctx.turnId
    }

    /** The loop's exact dispatch pattern for one call whose
     *  branch authors its own step (the nova_calendar mould):
     *  holder set, branch production, holder cleared, engine
     *  close — the funnel's shape, replicated at its seams. */
    private fun dispatchSteppedBranch(ctx: NovaTurnContext, callId: String, name: String): String {
        var out = ""
        NovaSteps.withOwner(ctx.turnId) {
            NovaSteps.beginToolCall(callId)
            val s = NovaSteps.emit(
                "tool", "folder", "Read files", "",
                tell = "I'm looking through your files now to find the manifest and the build script, so the build starts from what's really there.",
                doing = "Looking through your files"
            )
            s.done()
            NovaSteps.endToolCall()
        }
        out = NovaStepEngine.closeCall(ctx, NovaBrains.ToolCall(callId, name, "{}"), false)
        return out
    }

    /** The loop's pattern for one call whose branch authors
     *  NOTHING (the silent branches): holder set and cleared
     *  around a dispatch that emits no step, then the close. */
    private fun dispatchSilent(ctx: NovaTurnContext, callId: String, name: String, threw: Boolean = false): String {
        NovaSteps.withOwner(ctx.turnId) {
            NovaSteps.beginToolCall(callId)
            NovaSteps.endToolCall()
        }
        return NovaStepEngine.closeCall(ctx, NovaBrains.ToolCall(callId, name, "{}"), threw)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        val srcRoot = File(tree, "project/src/com/nova/agent")
        NovaStore.initForAccount(File(args[0]), "steplist-fixture")

        // ---------------- Leg A: the guarantee ----------------
        println("== Leg A: one step per real action, in order ==")
        val ctx = create("steplist-a", "build the thing and check it")
        claimVisible(ctx)
        NovaSteps.withOwner(ctx.turnId) { NovaSteps.beginTurn(ctx.turnId) }
        // Action 1 — thinking: her deciding words land in the
        // turn's thinking episode.
        NovaSteps.withOwner(ctx.turnId) {
            NovaSteps.beginThinking()
            NovaSteps.thought("I'm weighing the shape of this build before I touch a single file.")
        }
        // Action 2 — a branch-authored step (adopted).
        val closeRead = dispatchSteppedBranch(ctx, "call-read", "device_files")
        // Action 3 — a silent branch (engine-emitted).
        val closeSearch = dispatchSilent(ctx, "call-search", "web_search")
        // Action 4 — a call the loop door has closed (refused).
        ctx.loopDoorClosed.add("web_fetch")
        val closeFetch = dispatchSilent(ctx, "call-fetch", "web_fetch")
        // Action 5 — a call whose dispatch threw.
        val closeBuild = dispatchSilent(ctx, "call-build", "build_project", threw = true)

        eq(closeRead, "adopted", "A2 the branch-authored step is adopted, not duplicated")
        eq(closeSearch, "emitted", "A3 the silent branch gains the engine's step")
        eq(closeFetch, "emitted", "A4 the refused call gains the engine's step")
        eq(closeBuild, "emitted", "A5 the thrown call gains the engine's step")

        val recordA = NovaStepEngine.record(ctx.turnId)
        eq(recordA.size, 5, "A the record holds exactly one episode per action (thinking + 4 calls)")
        ok(recordA.getOrNull(0) is NovaSteps.Thinking, "A the thinking episode stands first, at its position")
        val stepsA = recordA.filterIsInstance<NovaSteps.Step>()
        eq(
            stepsA.map { it.toolCallId },
            listOf("call-read", "call-search", "call-fetch", "call-build"),
            "A the steps stand in the actions' order, joined by their call ids"
        )
        eq(stepsA[0].doing, "Looking through your files", "A the adopted step keeps the branch's own words")
        eq(stepsA[0].state, "done", "A the adopted step keeps its branch settle")
        eq(stepsA[1].doing, "Searching the web", "A the engine names the silent action in her doing-words")
        eq(stepsA[1].state, "done", "A the engine's step for a completed call settles done")
        eq(stepsA[2].state, "fail", "A the door-refused call's step settles failed")
        eq(stepsA[3].state, "fail", "A the thrown call's step settles failed")
        eq(stepsA[3].doing, "Building it", "A the thrown call is still named by its deed")

        // ---------------- Leg B: the real funnel ----------------
        println("== Leg B: NovaChat.executeToolStepped itself ==")
        // His hand first (the Permissions page's own door): the
        // agents stand at Edit in this fixture's store, so a
        // call flows past the permissions leg of the funnel
        // head to the dispatch itself — at the shipped
        // Read-only standing the head refuses an unknown tool
        // as change-making before the dispatch can name it
        // (that refusal is itself stepped — Leg A's door leg
        // and the SEND drive below prove the shape).
        val rootB = NovaStore.store()
        val nowB = System.currentTimeMillis()
        NovaAgentPerms.setStateByOwner(rootB, NovaAgentPerms.AGENT_CODEJOBS, NovaAgentPerms.STATE_EDIT, nowB)
        NovaAgentPerms.setStateByOwner(rootB, NovaAgentPerms.AGENT_PHONEHANDS, NovaAgentPerms.STATE_EDIT, nowB)
        NovaAgentPerms.setStateByOwner(rootB, NovaAgentPerms.AGENT_BGJOBS, NovaAgentPerms.STATE_EDIT, nowB)
        val ctxB = create("steplist-b", "check the project state on disk")
        NovaSteps.withOwner(ctxB.turnId) { NovaSteps.beginTurn(ctxB.turnId) }
        val outUnknown = NovaChat.executeToolStepped(
            ctxB, NovaBrains.ToolCall("call-unknown", "no_such_tool_xyz", "{}")
        )
        ok(outUnknown.startsWith("Unknown tool:"), "B the unknown call meets the dispatch's own refusal")
        val recordB = NovaStepEngine.record(ctxB.turnId).filterIsInstance<NovaSteps.Step>()
        eq(recordB.size, 1, "B the funnel stepped the unknown call exactly once")
        eq(recordB.getOrNull(0)?.toolCallId, "call-unknown", "B the engine step carries the call's id")
        eq(recordB.getOrNull(0)?.doing, "Working on it", "B an unnamed action takes the generic doing-word")
        eq(recordB.getOrNull(0)?.state, "done", "B the unknown call's step settles as the dispatch settled it")

        val ctxSend = NovaTurnContext(
            "steplist-send-turn", "steplist-send", NovaChat.accountGeneration(),
            NovaStore.accountScope, TurnOrigin.OWNER,
            "https://example.com/report.pdf", false, null,
            NovaLoop.SendClass.SEND_READ_ONLY
        )
        val outSend = NovaChat.executeToolStepped(
            ctxSend, NovaBrains.ToolCall("call-send", "build_project", "{}")
        )
        ok(outSend.isNotEmpty() && !outSend.startsWith("Unknown tool:"), "B the SEND turn's call is refused at the funnel head, before dispatch")
        val recordSend = NovaStepEngine.record(ctxSend.turnId).filterIsInstance<NovaSteps.Step>()
        eq(recordSend.size, 1, "B the refused call is stepped exactly once — an attempted action is not invisible")
        eq(recordSend.getOrNull(0)?.state, "fail", "B the head-refused call's step settles failed")

        // ---------------- Leg C: the list ----------------
        println("== Leg C: the full list, her words whole ==")
        val rowsA = NovaStepEngine.rows(NovaStepEngine.faceRecord())
        eq(rowsA.size, 5, "C the list shows every episode of the turn — thinking and all four steps")
        eq(rowsA.map { it.id }, recordA.map { (it as? NovaSteps.Step)?.id ?: (it as NovaSteps.Thinking).id }, "C the rows stand in the record's order")
        eq(rowsA[0].kind, "thinking", "C the first row is her thinking")
        eq(
            rowsA[0].words,
            "I'm weighing the shape of this build before I touch a single file.",
            "C the thinking row carries her thinking words WHOLE"
        )
        eq(
            rowsA[1].words,
            "I'm looking through your files now to find the manifest and the build script, so the build starts from what's really there.",
            "C the step row carries her sentence WHOLE — not the pill phrase"
        )
        ok(rowsA[1].words != rowsA[1].phrase, "C the expansion's words are not the shortened pill phrase")
        eq(rowsA[1].phrase, "Looking through your files", "C the row's pill phrase is the step's doing phrase")
        eq(rowsA[2].words, "Searching the web", "C an engine step's words are its doing-words — the fullest words that exist for it")
        ok(rowsA.none { it.current }, "C with every action settled, no row claims to be current")
        // Never-disagree: every step row's phrase is the pill's
        // own chain over the same step.
        var phrasesAgree = true
        for ((row, ep) in rowsA.zip(recordA)) {
            if (ep is NovaSteps.Step) {
                val pill = NovaUnderLogo.lineFor(ep.doing, ep.title, ep.type, ep.icon)
                if (row.phrase != pill) phrasesAgree = false
            }
        }
        ok(phrasesAgree, "C every row's phrase equals the pill's lineFor over the same step — one source")
        // A step lands running: it is the list's current row,
        // and the pill's own feeder names the same step.
        var runningStep: NovaSteps.Step? = null
        NovaSteps.withOwner(ctx.turnId) {
            runningStep = NovaSteps.emit("tool", "terminal", "make", "", doing = "Checking the build")
        }
        val rowsLive = NovaStepEngine.rows(NovaStepEngine.faceRecord())
        eq(rowsLive.size, 6, "C the running step joins the list the moment it lands")
        eq(rowsLive.last().current, true, "C the running step's row is the current one")
        eq(rowsLive.last().phrase, "Checking the build", "C the current row wears the running step's phrase")
        eq(
            NovaChat.zoneStepFor(ctx.chatId)?.id, runningStep?.id,
            "C the pill's feeder reads the same record — it names the list's current step"
        )
        runningStep?.done()
        // Thinking words grow live inside their row.
        val ctxC = create("steplist-c", "think it through")
        NovaSteps.withOwner(ctxC.turnId) {
            NovaSteps.beginTurn(ctxC.turnId)
            NovaSteps.beginThinking()
            NovaSteps.thought("First I look at what's already there. ")
        }
        claimVisible(ctxC)
        val rowsC1 = NovaStepEngine.rows(NovaStepEngine.faceRecord())
        eq(rowsC1.size, 1, "C a thinking-only turn lists its thinking step")
        eq(rowsC1[0].current, true, "C the open thinking row is current")
        NovaSteps.withOwner(ctxC.turnId) { NovaSteps.thought("Then I decide what to change.") }
        val rowsC2 = NovaStepEngine.rows(NovaStepEngine.faceRecord())
        ok(
            rowsC2[0].words.contains("First I look at what's already there.") &&
                rowsC2[0].words.contains("Then I decide what to change."),
            "C the thinking row's words grow whole as she thinks"
        )

        // ---------------- Leg D: no cap ----------------
        println("== Leg D: forty actions, forty rows ==")
        val ctxD = create("steplist-d", "run the long job")
        NovaSteps.withOwner(ctxD.turnId) { NovaSteps.beginTurn(ctxD.turnId) }
        val names = listOf("web_search", "device_files", "bash", "web_fetch", "build_project")
        for (i in 1..40) {
            dispatchSilent(ctxD, "call-d$i", names[i % names.size])
        }
        val recordD = NovaStepEngine.record(ctxD.turnId)
        val rowsD = NovaStepEngine.rows(recordD)
        eq(recordD.size, 40, "D the record holds all forty actions")
        eq(rowsD.size, 40, "D the list holds all forty rows — nothing folded, no cap")
        eq(rowsD.map { it.id }, recordD.filterIsInstance<NovaSteps.Step>().map { it.id }, "D the forty rows stand in order")
        ok(rowsD.all { it.words.isNotEmpty() }, "D every row carries words")

        // ---------------- Leg E: the wiring census ----------------
        println("== Leg E: the wiring census ==")
        val chatSrc = File(srcRoot, "NovaChat.kt").readText()
        val mainSrc = File(srcRoot, "NovaMainActivity.kt").readText()
        val engineSrc = File(srcRoot, "NovaStepEngine.kt").readText()
        val bareDispatch = chatSrc.lines().count {
            it.contains("executeTool(ctx") && !it.contains("executeToolStepped") &&
                !it.contains("fun executeTool(")
        }
        eq(bareDispatch, 1, "E exactly one bare executeTool call stands in NovaChat — the funnel's own inner call")
        ok(chatSrc.contains("NovaStepEngine.closeCall(ctx, call, threw)"), "E the funnel closes every call with the engine")
        ok(chatSrc.contains("val resultText = executeToolStepped(ctx, c)"), "E the turn loop dispatches through the funnel")
        ok(mainSrc.contains("zone.setOnClickListener"), "E the pill wears the tap")
        ok(mainSrc.contains("NovaStepEngine.rows(NovaStepEngine.faceRecord())"), "E the tick drives the list from the engine's face record")
        ok(mainSrc.contains("stepListPanel") && mainSrc.contains("toggleStepList"), "E the panel and its toggle stand in the activity")
        ok(engineSrc.contains("fun closeCall") && engineSrc.contains("fun rows("), "E the engine carries the guarantee and the projection")
        eq(NovaUnderLogo.MIN_HOLD_MS, 5000L, "E the pill's hold is unmoved — its shipped form stands")
        eq(
            NovaUnderLogo.zoneLine("", "last", true, false), "",
            "E EPISODE 60 RE-PIN: the pill's zoneLine — a gap clears the line (the running step or nothing)"
        )
        eq(
            NovaUnderLogo.zoneLine("Running the step", "last", true, false), "Running the step",
            "E the pill shows the running step's line while one stands"
        )

        println("STEPLIST SUMMARY: $checks checks, $failures failures")
        if (failures == 0) println("STEPLIST FIXTURE: ALL PASS")
        else { println("STEPLIST FIXTURE: FAILURES"); kotlin.system.exitProcess(1) }
    }
}
