package com.nova.agent

import java.io.File

/**
 * AutoResumeFixture — host proof for AUTO-RESUME (owner
 * order 2026-11-25 15:52 EST; detail amendment 15:53;
 * bound 15:54 — 100 tries, his number; park-removal
 * amendment 17:11 EST; wall-road no-limit ruling
 * 17:14 EST).
 *
 *  AR1  THE BOUND is the owner's: MAX_ATTEMPTS == 100.
 *  AR2  error-once → resumes → finishes: one failed try
 *       (an exception at a named step) leaves the chain
 *       resumable; the resume note carries try 2 of 100,
 *       the completed step as already-done, the stopped
 *       step and the plain failure; the finished report
 *       names the error, the step, both tries and the
 *       outcome — and carries NO raw error text, while
 *       the attempt RECORD keeps the exact settle line.
 *  AR3  error-through-all-100 → parks: the 99th failure
 *       still resumes, the 100th does not; the park line
 *       names the stop and that she stopped trying; the
 *       parked report carries every try and the reason.
 *  AR4  a gated action inside a resumed job still asks:
 *       the wiring pins — the funnel head (watchdog guard
 *       + agent perms) stands before dispatch in
 *       executeTool, and the resume road creates its try
 *       through NovaTurnRegistry.create on the QUEUE_DRAIN
 *       origin, the same creation every job takes; the
 *       resume note is composed exactly once, in the
 *       settle hook, and no resume road calls the turn
 *       body or the funnel directly.
 *  AR5  completed steps are not re-executed: the chain's
 *       completed steps accumulate across tries, deduped,
 *       and the resume note names them already-done.
 *  AR6  THE PARK IS OUT (owner amendment 2026-11-25
 *       17:11 EST; no-limit ruling 17:14 EST): a wall try
 *       resumes like any other failure and spends none of
 *       the error bound; the wall road has NO limit — a
 *       job walling past 100 tries is still going; the
 *       100th ERROR try still ends a mixed chain; a wall
 *       that clears on a later try finishes, the report
 *       naming the wall tries; his stop mid-probing ends
 *       the chain; no park stands anywhere for a resumed
 *       try's probes to meet (SO-168-2: the park is
 *       deleted entire, ordinary turns too); and the
 *       watchdog guard's stop is NOT a wall — it
 *       classifies to no wall kind, stands at the funnel
 *       head, and never enters a chain.
 *  AR7  the marks stand in the wiring: every classified
 *       exit is marked in NovaChat (the wall at its one
 *       settle — SO-168-2 deleted the park settle), the
 *       brain road's two settles are marked,
 *       the context carries the chain fields, and the
 *       settle hook is called from the finally.
 *  AR8  the watchdog record: the four job kinds stand
 *       with their values, entries round-trip, and a
 *       recorded error/resume/parked/done sequence reads
 *       back in order.
 *
 * TASK-CONTEXT AMENDMENT (owner instruction 2026-12-05
 * 17:24 EST): the seam's shouldResume still answers the
 * resumability question these legs pin — but the settle
 * hook's ENQUEUE verdict is shouldAutoResume, which adds
 * his explicit background authorization. The automatic
 * road these legs describe now runs only for chains born
 * under that authorization; every other chain parks
 * preserved. That gate, the park, the pickup, the switch
 * and the restart sweep are pinned by TaskContextFixture.
 */
object AutoResumeFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean, detail: Any? = "") {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        File(dir, "nova_store").mkdirs()
        NovaStore.init(dir)
        val tree = File(args[1])
        val novaChat = File(tree, "project/src/com/nova/agent/NovaChat.kt").readText()
        val novaCtx = File(tree, "project/src/com/nova/agent/NovaTurnContext.kt").readText()

        val rawSettle = "Something on this phone went wrong while I was answering: " +
            "IllegalStateException: boom at NovaChat.kt:123"

        // ---------- AR1: the owner's bound ----------
        check("AR1 the attempt bound is the owner's 100", NovaAutoResume.MAX_ATTEMPTS == 100,
            NovaAutoResume.MAX_ATTEMPTS)

        // ---------- AR2: error once, resume, finish ----------
        var chain = NovaAutoResume.newChain("turn-1", "chat-1", "Build the invoice app", 1000L)
        chain = NovaAutoResume.noteAttempt(
            chain, NovaAutoResume.KIND_EXCEPTION, "Writing the app screen",
            listOf("Reading your files — the invoice layout"), rawSettle, 2000L
        )
        check("AR2 one failed try is noted as try 1", NovaAutoResume.attemptsUsed(chain) == 1)
        check("AR2 the chain resumes after one error", NovaAutoResume.shouldResume(chain))
        val note = NovaAutoResume.resumeNote(chain, 2)
        check("AR2 the note names try 2 of 100", note.contains("try 2 of 100"), note)
        check("AR2 the note names the completed step as already done",
            note.contains("Already done — do not redo these: Reading your files"), note)
        check("AR2 the note names the stopped step and the plain failure",
            note.contains("Writing the app screen") &&
                note.contains(NovaAutoResume.plainFailureFor(NovaAutoResume.KIND_EXCEPTION)), note)
        check("AR2 the note is code-attached, not his message",
            note.startsWith("[RESUME — attached by code, not a new message from him"), note)
        val finished = NovaAutoResume.closeChain(chain, NovaAutoResume.OUTCOME_FINISHED)
        check("AR2 a closed chain never resumes", !NovaAutoResume.shouldResume(finished))
        val finReport = NovaAutoResume.reportFor(finished, NovaAutoResume.OUTCOME_FINISHED)
        check("AR2 the finished report names the error's step",
            finReport.contains("Writing the app screen"), finReport)
        check("AR2 the finished report carries try 1 and the finishing try 2",
            finReport.contains("Try 1:") && finReport.contains("Try 2: I picked it back up and finished it."),
            finReport)
        check("AR2 the finished report names the outcome",
            finReport.contains("That job is finished — it took 2 tries"), finReport)
        check("AR2 the report carries NO raw error text",
            !finReport.contains("IllegalStateException") && !finReport.contains("boom") &&
                !finReport.contains("NovaChat.kt:123") && !finReport.contains(rawSettle), finReport)
        check("AR2 the attempt RECORD keeps the exact settle line",
            NovaAutoResume.lastAttempt(chain)?.optString("settleLine") == rawSettle)

        // ---------- AR3: error through all 100 -> parks ----------
        var chain3 = NovaAutoResume.newChain("turn-9", "chat-1", "Fetch the statements", 1000L)
        for (i in 1..99) {
            chain3 = NovaAutoResume.noteAttempt(
                chain3, NovaAutoResume.KIND_TIMEOUT, "Searching the web",
                listOf("Opening the browser"), "That ran past the time I give one job.", 1000L + i
            )
        }
        check("AR3 the 99th failure still resumes", NovaAutoResume.shouldResume(chain3))
        chain3 = NovaAutoResume.noteAttempt(
            chain3, NovaAutoResume.KIND_TIMEOUT, "Searching the web",
            listOf("Opening the browser"), "That ran past the time I give one job.", 2000L
        )
        check("AR3 100 tries stand used", NovaAutoResume.attemptsUsed(chain3) == 100)
        check("AR3 the 100th failure never resumes", !NovaAutoResume.shouldResume(chain3))
        val park = NovaAutoResume.parkLine(chain3)
        check("AR3 the park line names the bound and the stop",
            park.contains("100") && park.contains("Searching the web") &&
                park.contains(NovaAutoResume.plainFailureFor(NovaAutoResume.KIND_TIMEOUT)), park)
        check("AR3 the park line says she stopped trying",
            park.contains("I stopped trying on my own"), park)
        val parked = NovaAutoResume.closeChain(chain3, NovaAutoResume.OUTCOME_PARKED_BOUND)
        val parkReport = NovaAutoResume.reportFor(parked, NovaAutoResume.OUTCOME_PARKED_BOUND)
        check("AR3 the parked report heads with the park line", parkReport.startsWith(park), parkReport.take(80))
        check("AR3 the parked report carries the tries, first and last",
            parkReport.contains("Try 1:") && parkReport.contains("Try 100:"), "len=${parkReport.length}")
        check("AR3 the parked report names why she stopped",
            parkReport.contains("I tried 100 times"), parkReport.take(120))

        // ---------- AR4: gates stand on a resumed try ----------
        val funnelHead = novaChat.indexOf("fun executeTool")
        val guardAt = novaChat.indexOf("NovaWatchdogGuard.enforceCall", funnelHead)
        val permsAt = novaChat.indexOf("NovaAgentPerms.enforceCall", funnelHead)
        val dispatchAt = novaChat.indexOf("return when (call.name)", funnelHead)
        check("AR4 the watchdog guard stands at the funnel head, before dispatch",
            guardAt > funnelHead && guardAt < dispatchAt, "guard=$guardAt dispatch=$dispatchAt")
        check("AR4 the agent-permissions ask stands at the funnel head, before dispatch",
            permsAt > funnelHead && permsAt < dispatchAt, "perms=$permsAt dispatch=$dispatchAt")
        check("AR4 the resume try is created through the registry on the queue-drain road",
            novaChat.contains("NovaTurnRegistry.create(") &&
                novaChat.contains("TurnOrigin.QUEUE_DRAIN"), "")
        check("AR4 the resume note is composed in the settle hook, from NovaAutoResume",
            novaChat.contains("NovaAutoResume.resumeNote(noted, nextAttempt)"), "")
        // TASK-CONTEXT AMENDMENT (owner instruction 2026-12-05
        // 17:24 EST): a SECOND composition site now stands —
        // his explicit pickup on the idle road (his own turn
        // carrying the note). The two-site census is pinned by
        // TaskContextFixture TC6; the one-site pin that stood
        // here pinned the superseded automatic-only road.
        check("AR4 no resume road runs the turn body or the funnel directly",
            !novaChat.contains("runTurnBody(nctx") && !novaChat.contains("executeTool(nctx"), "")

        // ---------- AR5: completed steps are not re-done ----------
        var chain5 = NovaAutoResume.newChain("turn-5", "chat-2", "Sort the photos", 1000L)
        chain5 = NovaAutoResume.noteAttempt(
            chain5, NovaAutoResume.KIND_CAP, "Naming the albums",
            listOf("Reading your photos", "Grouping by date"), "cap line", 2000L
        )
        chain5 = NovaAutoResume.noteAttempt(
            chain5, NovaAutoResume.KIND_BLANK, "Naming the albums",
            listOf("Grouping by date", "Writing the album names"), "blank line", 3000L
        )
        check("AR5 completed steps accumulate across tries, deduped, in order",
            NovaAutoResume.completedSteps(chain5) ==
                listOf("Reading your photos", "Grouping by date", "Writing the album names"),
            NovaAutoResume.completedSteps(chain5).toString())
        val note5 = NovaAutoResume.resumeNote(chain5, 3)
        check("AR5 the resume note names them all already-done",
            note5.contains("Already done — do not redo these: Reading your photos, Grouping by date, Writing the album names"),
            note5)

        // ---------- AR6: THE PARK IS OUT — the wall road ----------
        check("AR6 the wall kind stands in the resumable set",
            NovaAutoResume.KIND_WALL in NovaAutoResume.RESUMABLE_KINDS)
        var chain6 = NovaAutoResume.newChain("turn-6", "chat-3", "Set up the Linux job", 1000L)
        chain6 = NovaAutoResume.noteAttempt(
            chain6, NovaAutoResume.KIND_EXCEPTION, "Opening the terminal",
            listOf("Checking the setup"), rawSettle, 2000L
        )
        check("AR6 the chain resumes after the error", NovaAutoResume.shouldResume(chain6))
        chain6 = NovaAutoResume.noteAttempt(
            chain6, NovaAutoResume.KIND_WALL, "Probing the Linux",
            listOf("Checking the setup"), "wall line", 3000L
        )
        check("AR6 a wall-marked try resumes — the park no longer ends the job",
            NovaAutoResume.shouldResume(chain6))
        check("AR6 the wall try spends none of the error bound",
            NovaAutoResume.errorAttemptsUsed(chain6) == 1,
            NovaAutoResume.errorAttemptsUsed(chain6))
        val wallNote = NovaAutoResume.resumeNote(chain6, 3)
        check("AR6 the wall resume note names try 3 and the no-limit road",
            wallNote.contains("try 3") && wallNote.contains("no try limit"), wallNote)
        check("AR6 the wall resume note names the wall step and the plain failure",
            wallNote.contains("Probing the Linux") &&
                wallNote.contains(NovaAutoResume.plainFailureFor(NovaAutoResume.KIND_WALL)), wallNote)
        // The wall road has no limit: past 100 wall tries, still going.
        var chain6b = NovaAutoResume.newChain("turn-6b", "chat-3", "Set up the Linux job", 1000L)
        for (i in 1..101) {
            chain6b = NovaAutoResume.noteAttempt(
                chain6b, NovaAutoResume.KIND_WALL, "Probing the Linux",
                listOf("Checking the setup"), "wall line", 1000L + i
            )
        }
        check("AR6 101 wall tries stand noted", NovaAutoResume.attemptsUsed(chain6b) == 101)
        check("AR6 a job walling past 100 tries is STILL going — no park at 100",
            NovaAutoResume.shouldResume(chain6b))
        check("AR6 the error bound stands untouched by wall tries",
            NovaAutoResume.errorAttemptsUsed(chain6b) == 0)
        // The error bound still ends a mixed chain.
        var chain6c = NovaAutoResume.newChain("turn-6c", "chat-3", "Fetch the statements", 1000L)
        for (i in 1..99) {
            chain6c = NovaAutoResume.noteAttempt(
                chain6c, NovaAutoResume.KIND_TIMEOUT, "Searching the web",
                listOf("Opening the browser"), "timeout line", 1000L + i
            )
        }
        chain6c = NovaAutoResume.noteAttempt(
            chain6c, NovaAutoResume.KIND_WALL, "Probing the Linux",
            listOf("Opening the browser"), "wall line", 3000L
        )
        check("AR6 a wall try after 99 errors still resumes — the wall road does not spend the bound",
            NovaAutoResume.shouldResume(chain6c))
        chain6c = NovaAutoResume.noteAttempt(
            chain6c, NovaAutoResume.KIND_EXCEPTION, "Searching the web",
            listOf("Opening the browser"), rawSettle, 4000L
        )
        check("AR6 the 100th ERROR try ends the chain even past 100 total tries",
            !NovaAutoResume.shouldResume(chain6c) &&
                NovaAutoResume.errorAttemptsUsed(chain6c) == 100 &&
                NovaAutoResume.attemptsUsed(chain6c) == 101,
            "errors=${NovaAutoResume.errorAttemptsUsed(chain6c)} total=${NovaAutoResume.attemptsUsed(chain6c)}")
        // A wall that clears on a later try finishes; the report names the wall tries.
        val finReport6 = NovaAutoResume.reportFor(
            NovaAutoResume.closeChain(chain6, NovaAutoResume.OUTCOME_FINISHED),
            NovaAutoResume.OUTCOME_FINISHED
        )
        check("AR6 the finished report names the wall try, its step, and the finishing try",
            finReport6.contains("Try 2:") && finReport6.contains("Probing the Linux") &&
                finReport6.contains(NovaAutoResume.plainFailureFor(NovaAutoResume.KIND_WALL)) &&
                finReport6.contains("Try 3: I picked it back up and finished it."), finReport6)
        // His stop mid-probing ends the chain.
        val stopped6 = NovaAutoResume.closeChain(chain6b, NovaAutoResume.OUTCOME_STOPPED)
        check("AR6 a stopped chain never resumes, even on the wall road",
            !NovaAutoResume.shouldResume(stopped6))
        val stopReport6 = NovaAutoResume.reportFor(stopped6, NovaAutoResume.OUTCOME_STOPPED)
        check("AR6 the stopped report names the stop and the wall tries",
            stopReport6.contains("stopped") && stopReport6.contains("Try 1:") &&
                stopReport6.contains("Probing the Linux"), stopReport6.take(160))
        // The wiring: his stop is read before the resume verdict, and no
        // park stands anywhere for a wall resume's probes to meet (SO-168-2).
        val hookAt = novaChat.indexOf("private fun resumeSettle")
        val hookBody = novaChat.substring(hookAt, novaChat.indexOf("fun inHandOf", hookAt))
        check("AR6 his stop is read in the hook before the resume verdict",
            hookBody.indexOf("ctx.stopRequested") >= 0 &&
                hookBody.indexOf("ctx.stopRequested") < hookBody.indexOf("shouldResume("),
            "stop=${hookBody.indexOf("ctx.stopRequested")} resume=${hookBody.indexOf("shouldResume(")}")
        check("AR6 no park stands for a wall resume to lift (SO-168-2: the park is deleted entire)",
            !novaChat.contains("wallParkWrite") && !novaChat.contains("wallParkOf("),
            "")
        // The distinction: the watchdog guard's stop is not a wall.
        check("AR6 the watchdog guard stands at the funnel head, and no park refusal follows it (SO-168-2)",
            guardAt > funnelHead && !novaChat.contains("parkedKindForTool"),
            "guard=$guardAt")
        check("AR6 a watchdog guard stop classifies to no wall kind — it stops cold, outside the chain",
            NovaTurnWall.kindFor(
                NovaWatchdogGuard.Stop(NovaWatchdogGuard.RULE_MONEY_MOVEMENT, "attempt", "some_tool")
                    .refusalText()
            ) == null)

        // ---------- AR7: the wiring marks stand ----------
        for (kind in listOf("KIND_EXCEPTION", "KIND_TIMEOUT", "KIND_CAP", "KIND_BLANK",
            "KIND_NO_PROGRESS", "KIND_HARNESS_PARK")) {
            check("AR7 the $kind exit is marked in NovaChat",
                novaChat.contains("noteFailureExit(ctx, NovaAutoResume.$kind"), kind)
        }
        check("AR7 the wall is marked at its one settle (SO-168-2: the park settle is deleted)",
            novaChat.split("noteFailureExit(ctx, NovaAutoResume.KIND_WALL").size - 1 == 1,
            novaChat.split("noteFailureExit(ctx, NovaAutoResume.KIND_WALL").size - 1)
        check("AR7 the brain road's two settles are marked",
            novaChat.split("ctx.brainRoadSettled = true").size - 1 == 2,
            novaChat.split("ctx.brainRoadSettled = true").size - 1)
        check("AR7 the settle hook is called from the finally",
            novaChat.contains("resumeSettle(ctx, settleSteps)"), "")
        check("AR7 the context carries the chain fields",
            novaCtx.contains("var failureExitKind") && novaCtx.contains("var failureStep") &&
                novaCtx.contains("var brainRoadSettled") && novaCtx.contains("var resumeChainId") &&
                novaCtx.contains("var resumeAttempt"), "")

        // ---------- AR8: the watchdog record ----------
        check("AR8 the four job kinds stand with their values",
            NovaWatchdogLog.KIND_JOB_ERROR == "job-error" &&
                NovaWatchdogLog.KIND_JOB_RESUME == "job-resume" &&
                NovaWatchdogLog.KIND_JOB_DONE == "job-done" &&
                NovaWatchdogLog.KIND_JOB_PARKED == "job-parked")
        val entry = NovaWatchdogLog.Entry(
            1234L, NovaWatchdogLog.KIND_JOB_ERROR, "fault text", "action text", "ids text", "line text"
        )
        val round = NovaWatchdogLog.entryFromJson(NovaWatchdogLog.entryToJson(entry))
        check("AR8 a watchdog entry round-trips", round == entry, round.toString())
        val before = NovaWatchdogLog.entries().size
        NovaWatchdogLog.record(NovaWatchdogLog.KIND_JOB_ERROR, rawSettle, "the job stopped on try 1", "chain turn-1", "line one")
        NovaWatchdogLog.record(NovaWatchdogLog.KIND_JOB_RESUME, "", "she picked the job back up — try 2", "chain turn-1", "line two")
        NovaWatchdogLog.record(NovaWatchdogLog.KIND_JOB_DONE, "", "the job finished on try 2", "chain turn-1", "line three")
        val kinds = NovaWatchdogLog.entries().drop(before).map { it.kind }
        check("AR8 error, resume and done entries read back in order",
            kinds == listOf("job-error", "job-resume", "job-done"), kinds.toString())

        println("AUTO-RESUME SUMMARY: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
