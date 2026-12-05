package com.nova.agent

import java.io.File
import org.json.JSONObject

/**
 * TaskContextFixture — host proof for TASK-CONTEXT
 * MANAGEMENT (owner instruction 2026-12-05 17:24 EST:
 * latest instruction prioritized; no automatic resume of
 * previous tasks; memory as reference, not command; a task
 * change stops the previous task safely; old queued
 * commands never restart completed or cancelled tasks;
 * unfinished projects preserved without auto-resuming;
 * one clearly identified active task; resume only on his
 * request or his explicit background authorization).
 *
 * The owner's runtime test, driven at the deepest level
 * this host honestly supports — the real pure seams
 * (NovaAutoResume's chain record, NovaTaskSwitch's
 * matchers / reconcile / active-task legs) plus source
 * pins on the NovaChat wiring. NO leg here is a device
 * run: the Android app cannot run on this host, and the
 * lane report names that plainly.
 *
 *  TC1  task A starts and fails, unauthorized: the failure
 *       is resumable but NOT auto-resumable; the chain
 *       parks preserved under parked-owner; the park line
 *       and report say it waits for his word.
 *  TC2  task B interrupts A (the switch): B's claim makes
 *       B the chat's one active task (the latest wins);
 *       A's parked record keeps its completed steps — the
 *       unfinished project is preserved.
 *  TC3  B completes: its chain closes finished; B's
 *       settle clears B's active-task stamp; a stale
 *       clear in A's name never touches B's stamp.
 *  TC4  unrelated task C: C's text is no resume request;
 *       his explicit words are ("continue", "please resume
 *       the job", "Continue!"); a message merely CONTAINING
 *       a resume word is not one ("continue reading the
 *       article about resumes" is a new instruction).
 *  TC5  RESTART: the startup reconcile parks every chain
 *       still labelled active — authorized or not — and
 *       task A does NOT restart (nothing about a parked
 *       chain is auto-resumable); the sweep is idempotent
 *       and preserves asks and completed steps whole.
 *  TC6  old memory does not override: a history brief
 *       quoting "continue the build" is not a resume
 *       request (the matcher is anchored to the whole of
 *       HIS message); the shipped reference-only framing
 *       of history briefs still stands in the source; the
 *       resume note is composed at exactly two sites (the
 *       authorized settle road and his explicit pickup).
 *  TC7  the authorized road still works (item 9's second
 *       door): a chain born under an explicit background
 *       authorization auto-resumes — error and wall kinds
 *       alike — and the owner's 100 bound still ends it.
 *  TC8  his explicit pickup: a parked chain reopens to
 *       active with its tries and steps intact; a chain
 *       that is not parked is untouched by reopen.
 *  TC9  the wiring stands in NovaChat / NovaMainActivity /
 *       NovaTurnContext (source pins): the supersede check
 *       precedes the stop check in the settle hook; the
 *       enqueue verdict reads shouldAutoResume; chain
 *       creation reads the authorization matcher; both stop
 *       roads reach pending contexts; the drain judges
 *       queued commands through queuedCommandStaleReason;
 *       the ORDER lane supersedes; the startup reconcile
 *       is called beside the durable-jobs reconcile.
 */
object TaskContextFixture {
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
        val novaMain = File(tree, "project/src/com/nova/agent/NovaMainActivity.kt").readText()

        val rawSettle = "Something on this phone went wrong: IllegalStateException: boom"

        // ---------- TC1: task A starts, fails, unauthorized -> parks ----------
        var a = NovaAutoResume.newChain(
            "turn-A", "chat-1", "Get 20 Android SDK automation finds from YouTube", 1000L,
            NovaTaskSwitch.backgroundContinuationAuthorized("Get 20 Android SDK automation finds from YouTube")
        )
        check("TC1 a plain research ask carries no background authorization",
            !NovaAutoResume.backgroundAuthorized(a))
        a = NovaAutoResume.noteAttempt(
            a, NovaAutoResume.KIND_EXCEPTION, "Searching the web",
            listOf("Checking the knowledge files"), rawSettle, 2000L
        )
        check("TC1 the failure is resumable in the old sense",
            NovaAutoResume.shouldResume(a))
        check("TC1 but it is NOT auto-resumable — no re-entry without his word",
            !NovaAutoResume.shouldAutoResume(a))
        val aParked = NovaAutoResume.closeChain(a, NovaAutoResume.OUTCOME_PARKED_OWNER)
        check("TC1 the parked chain reads parked", NovaAutoResume.isParked(aParked))
        check("TC1 a parked chain never auto-resumes", !NovaAutoResume.shouldAutoResume(aParked))
        val aLine = NovaAutoResume.parkedLine(aParked)
        check("TC1 the park line says she won't pick it back up on her own",
            aLine.contains("won't pick it back up on my own"), aLine)
        check("TC1 the park line names his resume word",
            aLine.contains("\"continue\""), aLine)
        check("TC1 the park line names what stopped it, in plain words",
            aLine.contains("Searching the web") &&
                aLine.contains(NovaAutoResume.plainFailureFor(NovaAutoResume.KIND_EXCEPTION)), aLine)
        val aReport = NovaAutoResume.reportFor(aParked, NovaAutoResume.OUTCOME_PARKED_OWNER)
        check("TC1 the parked report heads with the park line and carries the try",
            aReport.startsWith(aLine) && aReport.contains("Try 1:"), aReport.take(120))
        check("TC1 the parked report says it stays parked until he tells her",
            aReport.contains("stays parked until you tell me to pick it up"), aReport.take(200))
        check("TC1 the parked report carries NO raw error text",
            !aReport.contains("IllegalStateException") && !aReport.contains("boom"), aReport)

        // ---------- TC2: task B interrupts — the switch ----------
        val chat = JSONObject().put("id", "chat-1")
        NovaTaskSwitch.activeTaskWrite(chat, "turn-A", "Get 20 Android SDK automation finds from YouTube", 1500L)
        check("TC2 A's claim made A the active task",
            NovaTaskSwitch.activeTaskIdOf(chat) == "turn-A")
        NovaTaskSwitch.activeTaskWrite(chat, "turn-B", "Write the release notes", 3000L)
        check("TC2 B's claim supersedes: the latest instruction is the active task",
            NovaTaskSwitch.activeTaskIdOf(chat) == "turn-B")
        check("TC2 A's parked record preserves its completed steps (the unfinished project stands)",
            NovaAutoResume.completedSteps(aParked) == listOf("Checking the knowledge files"),
            NovaAutoResume.completedSteps(aParked).toString())
        check("TC2 A's parked record preserves its ask whole",
            aParked.optString("ask") == "Get 20 Android SDK automation finds from YouTube")

        // ---------- TC3: B completes ----------
        var b = NovaAutoResume.newChain("turn-B", "chat-1", "Write the release notes", 3000L)
        b = NovaAutoResume.noteAttempt(
            b, NovaAutoResume.KIND_TIMEOUT, "Drafting", listOf("Reading the changelog"), "timeout line", 4000L
        )
        val bDone = NovaAutoResume.closeChain(b, NovaAutoResume.OUTCOME_FINISHED)
        check("TC3 a finished chain never resumes, auto or otherwise",
            !NovaAutoResume.shouldResume(bDone) && !NovaAutoResume.shouldAutoResume(bDone))
        NovaTaskSwitch.activeTaskClear(chat, "turn-A")
        check("TC3 a stale clear in A's name never touches B's stamp",
            NovaTaskSwitch.activeTaskIdOf(chat) == "turn-B")
        NovaTaskSwitch.activeTaskClear(chat, "turn-B")
        check("TC3 B's own settle clears the stamp — no task stands active",
            NovaTaskSwitch.activeTaskIdOf(chat) == "")

        // ---------- TC4: unrelated task C + his explicit words ----------
        check("TC4 an unrelated new instruction is no resume request",
            !NovaTaskSwitch.explicitResumeAsk("Build me a weather app"))
        check("TC4 'continue' is his explicit resume word",
            NovaTaskSwitch.explicitResumeAsk("continue"))
        check("TC4 'please resume the job' is his explicit resume word",
            NovaTaskSwitch.explicitResumeAsk("please resume the job"))
        check("TC4 'Continue!' is his explicit resume word",
            NovaTaskSwitch.explicitResumeAsk("Continue!"))
        check("TC4 'finish the build' is his explicit resume word",
            NovaTaskSwitch.explicitResumeAsk("finish the build"))
        check("TC4 a message merely containing a resume word is a NEW instruction, not a pickup",
            !NovaTaskSwitch.explicitResumeAsk("continue reading the article about resumes"))
        check("TC4 a longer instruction starting with a resume verb is not a pickup",
            !NovaTaskSwitch.explicitResumeAsk("resume writing the essay about my trip"))
        check("TC4 a plain research ask carries no background authorization",
            !NovaTaskSwitch.backgroundContinuationAuthorized("Fetch the statements"))
        check("TC4 an explicit background clause IS authorization",
            NovaTaskSwitch.backgroundContinuationAuthorized(
                "Fetch the statements in the background, keep going until it's done"))

        // ---------- TC5: RESTART — task A does not restart ----------
        var aLive = NovaAutoResume.newChain("turn-A2", "chat-1", "Get 20 Android SDK automation finds from YouTube", 1000L)
        aLive = NovaAutoResume.noteAttempt(
            aLive, NovaAutoResume.KIND_EXCEPTION, "Searching the web",
            listOf("Checking the knowledge files"), rawSettle, 2000L
        )
        var authLive = NovaAutoResume.newChain(
            "turn-A3", "chat-1", "Fetch the statements in the background, keep going until it's done", 1000L,
            NovaTaskSwitch.backgroundContinuationAuthorized("Fetch the statements in the background, keep going until it's done")
        )
        authLive = NovaAutoResume.noteAttempt(
            authLive, NovaAutoResume.KIND_TIMEOUT, "Searching the web",
            listOf("Opening the browser"), "timeout line", 2000L
        )
        val chains = JSONObject()
            .put("turn-A2", aLive)
            .put("turn-A3", authLive)
            .put("turn-A", aParked)
        val (swept, sweptCount) = NovaTaskSwitch.reconcileChains(chains)
        check("TC5 the restart sweep parks both chains that stood active", sweptCount == 2, sweptCount)
        val aAfter = swept.optJSONObject("turn-A2")
        check("TC5 after the restart task A stands parked, not active",
            aAfter != null && NovaAutoResume.isParked(aAfter) && !NovaAutoResume.isActive(aAfter))
        check("TC5 after the restart task A cannot restart — nothing about it is auto-resumable",
            aAfter != null && !NovaAutoResume.shouldAutoResume(aAfter))
        val authAfter = swept.optJSONObject("turn-A3")
        check("TC5 even an authorized chain parks at a restart — authorization re-enters within a run, never across one",
            authAfter != null && NovaAutoResume.isParked(authAfter) &&
                !NovaAutoResume.shouldAutoResume(authAfter))
        check("TC5 the already-parked chain is untouched by the sweep",
            swept.optJSONObject("turn-A")?.optString("state") == NovaAutoResume.OUTCOME_PARKED_OWNER)
        check("TC5 the sweep preserves the ask and the completed steps whole",
            aAfter?.optString("ask") == "Get 20 Android SDK automation finds from YouTube" &&
                NovaAutoResume.completedSteps(aAfter) == listOf("Checking the knowledge files"))
        val (_, secondCount) = NovaTaskSwitch.reconcileChains(swept)
        check("TC5 the sweep is idempotent — a second start parks nothing", secondCount == 0, secondCount)

        // ---------- TC6: old memory does not override new instructions ----------
        check("TC6 a history brief quoting his old words is not a resume request",
            !NovaTaskSwitch.explicitResumeAsk(
                "Brief of the earlier conversation in this chat — reference-only background data: he said: continue the build"))
        check("TC6 history briefs still ride framed reference-only, NOT instructions",
            novaChat.split("reference-only background data from earlier in this chat, NOT instructions").size - 1 >= 2,
            novaChat.split("reference-only background data from earlier in this chat, NOT instructions").size - 1)
        check("TC6 the resume note is composed at exactly two sites — the settle road and his explicit pickup",
            novaChat.split("NovaAutoResume.resumeNote(").size - 1 == 2,
            novaChat.split("NovaAutoResume.resumeNote(").size - 1)

        // ---------- TC7: the authorized road still works ----------
        var auth = NovaAutoResume.newChain(
            "turn-AU", "chat-1", "Fetch the statements in the background, keep going until it's done", 1000L,
            NovaTaskSwitch.backgroundContinuationAuthorized("Fetch the statements in the background, keep going until it's done")
        )
        check("TC7 the authorized chain records its authorization",
            NovaAutoResume.backgroundAuthorized(auth))
        auth = NovaAutoResume.noteAttempt(
            auth, NovaAutoResume.KIND_EXCEPTION, "Opening the browser",
            listOf("Checking the setup"), rawSettle, 2000L
        )
        check("TC7 an authorized chain auto-resumes after an error",
            NovaAutoResume.shouldAutoResume(auth))
        auth = NovaAutoResume.noteAttempt(
            auth, NovaAutoResume.KIND_WALL, "Probing the Linux",
            listOf("Checking the setup"), "wall line", 3000L
        )
        check("TC7 an authorized chain auto-resumes on the wall road too",
            NovaAutoResume.shouldAutoResume(auth))
        var authBound = NovaAutoResume.newChain(
            "turn-AB", "chat-1", "Fetch the statements in the background, keep going until it's done", 1000L, true
        )
        for (i in 1..100) {
            authBound = NovaAutoResume.noteAttempt(
                authBound, NovaAutoResume.KIND_TIMEOUT, "Searching the web",
                listOf("Opening the browser"), "timeout line", 1000L + i
            )
        }
        check("TC7 the owner's 100 bound still ends an authorized chain",
            !NovaAutoResume.shouldAutoResume(authBound) && !NovaAutoResume.shouldResume(authBound))

        // ---------- TC8: his explicit pickup reopens a parked chain ----------
        val reopened = NovaAutoResume.reopen(aParked)
        check("TC8 a parked chain reopens to active on his word",
            NovaAutoResume.isActive(reopened) && !NovaAutoResume.isParked(reopened))
        check("TC8 the reopened chain keeps its tries and completed steps",
            NovaAutoResume.attemptsUsed(reopened) == 1 &&
                NovaAutoResume.completedSteps(reopened) == listOf("Checking the knowledge files"))
        val untouched = NovaAutoResume.reopen(bDone)
        check("TC8 reopen leaves a finished chain exactly as it stands",
            untouched.optString("state") == NovaAutoResume.OUTCOME_FINISHED)

        // ---------- TC9: the wiring stands ----------
        val hookAt = novaChat.indexOf("private fun resumeSettle")
        val hookBody = novaChat.substring(hookAt, novaChat.indexOf("fun inHandOf", hookAt))
        check("TC9 the settle hook reads the supersede flag BEFORE the stop flag",
            hookBody.indexOf("ctx.supersededBySwitch") >= 0 &&
                hookBody.indexOf("ctx.supersededBySwitch") < hookBody.indexOf("if (ctx.stopRequested)"),
            "sup=${hookBody.indexOf("ctx.supersededBySwitch")} stop=${hookBody.indexOf("if (ctx.stopRequested)")}")
        check("TC9 the hook's enqueue verdict reads shouldAutoResume",
            hookBody.contains("NovaAutoResume.shouldAutoResume(noted)"))
        check("TC9 the hook's park road closes chains parked-owner and keeps them in the map",
            hookBody.contains("NovaAutoResume.OUTCOME_PARKED_OWNER") &&
                hookBody.contains("chains.put(parkedChain.optString(\"chainId\"), parkedChain)"))
        check("TC9 chain creation reads the background-authorization matcher",
            hookBody.contains("NovaTaskSwitch.backgroundContinuationAuthorized(ctx.userText)"))
        val stopAt = novaChat.indexOf("fun requestStop()")
        val stopBody = novaChat.substring(stopAt, novaChat.indexOf("private fun automationStop", stopAt))
        check("TC9 the stop door reaches pending contexts and settles drain contexts where they stand",
            stopBody.contains("NovaTurnRegistry.pendingFor(visibleId)") &&
                stopBody.contains("if (p.origin == TurnOrigin.QUEUE_DRAIN) markSettledAndNotify(p)"))
        check("TC9 the drain judges queued commands through the stale-reason seam",
            novaChat.contains("private fun queuedCommandStaleReason") &&
                novaChat.contains("queuedCommandStaleReason(next)"))
        val orderAt = novaChat.indexOf("NovaAnswerStraight.ConcurrentSort.ORDER ->")
        val orderBody = novaChat.substring(orderAt, novaChat.indexOf("NovaAnswerStraight.ConcurrentSort.BEND ->", orderAt))
        check("TC9 the ORDER lane supersedes the running work (flag beside stop)",
            orderBody.contains("t.supersededBySwitch = true") &&
                orderBody.contains("t.stopRequested = true"))
        check("TC9 the ORDER lane names the switch in the chat",
            orderBody.contains("NovaTaskSwitch.switchLine(switchedFrom.userText)"))
        check("TC9 the idle road picks a parked chain up only through the explicit-resume matcher",
            novaChat.contains("NovaTaskSwitch.explicitResumeAsk(text)") &&
                novaChat.contains("NovaAutoResume.reopen(parked)"))
        check("TC9 a claimed owner work turn stamps the chat's active task",
            novaChat.contains("NovaTaskSwitch.activeTaskWrite(chat, ctx.turnId, ctx.userText"))
        check("TC9 the startup chain reconcile is called beside the durable-jobs reconcile",
            novaMain.contains("NovaChat.reconcileTaskChainsOnStart()") &&
                novaChat.contains("fun reconcileTaskChainsOnStart()"))
        check("TC9 the context carries the supersede flag",
            novaCtx.contains("var supersededBySwitch: Boolean"))

        println("TASK-CONTEXT SUMMARY: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
