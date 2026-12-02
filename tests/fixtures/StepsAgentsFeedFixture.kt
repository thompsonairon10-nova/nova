package com.nova.agent

import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.json.JSONArray
import org.json.JSONObject

/**
 * STEPS AGENTS FEED — the fixture for the under-logo doing
 * line's AGENTS road (steps-build-over lane, 2026-11-25;
 * monitor Episodes 25 + 30 and the owner's scope words of
 * 2026-11-25 20:14–20:15 EST).
 *
 * The owner's phone is the final gate, and it says: the
 * line under her logo DOES come up for Nova's own
 * foreground turn ("Only Nova") — what never comes is a
 * parallel / agent job's steps, though the job itself
 * keeps going. Build 75's feeder (NovaChat.zoneStepFor)
 * passed its fixture (StepsFeedFixture, 35/35) and the
 * device still disagrees: that fixture reads the feeder
 * synchronously and never runs the one production
 * consumer that rewrites the live feed under a running
 * job — the self-watch janitor.
 *
 * THE MECHANISM, from source (vc168 tree):
 *  - Her own settle (NovaChat.appendNovaWithSteps)
 *    snapshots her episodes onto her answer message (the
 *    "episodes" array, thinking included) and drains her
 *    owner's episodes from NovaSteps.live. Standing
 *    state after any foreground turn: the chat's LAST
 *    message carries a persisted thinking episode, and
 *    live holds only the still-running jobs' episodes.
 *  - The watch snapshot (NovaMainActivity
 *    .watchSnapshotSource.capture) computes
 *    thinkingTabsInTurn as the thinking episodes in
 *    NovaSteps.liveEpisodes() — the WHOLE live list,
 *    every owner — PLUS the last message's persisted
 *    thinking episodes. It never asks which turn an
 *    episode belongs to, though the Snapshot's own doc
 *    names the field "thinking tabs rendered for the
 *    ONE current turn".
 *  - NovaSelfWatch.checkDuplicateThinking faults at
 *    count > 1 with repair DRAIN_STALE_EPISODES — no
 *    turnEnded gate (its sibling hung-step check has
 *    one) — and the repair seam
 *    (NovaMainActivity.watchStepsSeam) calls
 *    NovaSteps.drainAllSettledEpisodes(), whose filter
 *    removes EVERY local episode in live: no settled-
 *    state term, no owner term. A running job's open
 *    thinking episode and its running tool steps are
 *    removed exactly like settled leftovers.
 *  - The pass entry (runLayoutReadBack) is posted after
 *    ordinary renders, and renders fire on every live
 *    change — the trap re-arms on the job's own
 *    emissions. The job is never unregistered (it keeps
 *    going, per the owner's word); its feed is eaten,
 *    and at its own settle its record is snapshotted
 *    from the gutted live list.
 *
 * Why her foreground turn never trips it: during her
 * turn the last message is the user's (no "episodes")
 * and hers is the only live thinking episode — count 1.
 *
 * This fixture drives the REAL feed path end to end:
 * turns created and claimed through the production
 * registry + NovaChat.markClaimedAndNotify, each turn's
 * work on its OWN thread under NovaSteps.withOwner (the
 * production writers), the face turn settling the
 * production way (finishTurn, snapshotEpisodes onto its
 * answer, the owner drain), the zone read through the
 * production chain (zoneStepFor → steps() →
 * zoneThinkingStepFor → lineFor → zoneLine), and the
 * janitor through the REAL NovaSelfWatch.runPass over a
 * snapshot built the production way (replicated from
 * capture() and source-pinned, the StepsFeedFixture
 * pattern — the activity's view walk cannot run on a
 * host) with the REAL seam functions over NovaSteps
 * (the activity's own one-liners, pinned at SA8).
 *
 * What is pinned:
 *  SA1 HANDOVER: while both run, the feeder names the
 *      first job's deed; once the face turn settles, the
 *      feeder hands the line to the agent job — its
 *      running step feeds, the line names its doing.
 *  SA2 KEEPS GOING (owner, 2026-11-25 20:15 EST): after
 *      the face turn settles, the agent job is still
 *      registered RUNNING on the chat — another turn's
 *      settle never unregisters it.
 *  SA3 THE PASS IN THE PARALLEL SHAPE: the production
 *      watch pass over the parallel shape reports NO
 *      duplicate-thinking fault — two turns' episodes
 *      are not one turn's two tabs.
 *  SA4 THE FEED SURVIVES THE PASS (the leg whose
 *      absence let the defect ship): after the pass, the
 *      agent job's per-job record still holds its
 *      running step in state "running" and its thinking
 *      episode (folded when the tool step landed, as
 *      production folds it) with its text, the feeder
 *      still returns the step, and the zone line still
 *      names its doing.
 *  SA5 THE JANITOR NEVER UNREGISTERS: after the pass
 *      the agent job is still registered RUNNING.
 *  SA6 THE DRAIN KEEPS ITS CONTRACT: called on a live
 *      list holding a live job's open episode + running
 *      step beside a dead owner's settled leftovers
 *      (a done step, a folded episode), the drain takes
 *      the settled leftovers and leaves the live job's
 *      episodes untouched.
 *  SA7 FOREGROUND UNTOUCHED: a lone foreground turn
 *      mid-work — the line names her doing, and a watch
 *      pass during her turn leaves her running step
 *      standing (the road the owner confirmed on his
 *      phone, pinned against regression).
 *  SA8 SOURCE PINS: the activity's drain seam calls
 *      NovaSteps.drainAllSettledEpisodes; tickChrome's
 *      zone consults the feeder chain in its shipped
 *      order; the capture computation this fixture
 *      replicates stands in the activity in the pinned
 *      form.
 *
 * Usage: StepsAgentsFeedFixture <tempdir> <treeRoot>
 */
object StepsAgentsFeedFixture {

    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name :: $detail")
        }
    }

    private fun create(chatId: String, text: String, role: ConcurrentRole): NovaTurnContext {
        val ctx = NovaTurnRegistry.create(
            chatId, NovaChat.accountGeneration(), NovaStore.accountScope,
            TurnOrigin.OWNER, text, false, null
        )
        ctx.concurrentRole = role
        return ctx
    }

    /** A claimed turn on the visible chat, the production
     *  shape (the StepsFeedFixture claimVisible pattern):
     *  NovaChat's claim funnel, with the face keys it sets
     *  on device set here directly — the face does not
     *  stand in a fixture. */
    private fun claimVisible(ctx: NovaTurnContext) {
        NovaChat.markClaimedAndNotify(ctx)
        NovaSteps.uiRunningKeys = NovaTurnRegistry.runningTurnsFor(ctx.chatId).map { it.turnId }.toSet()
        NovaSteps.activeOwnerKey = ctx.turnId
        NovaSteps.uiOwnerKey = ctx.turnId
    }

    /** The registry settle + the face hand-back, the
     *  StepsFeedFixture settle pattern (production's
     *  markSettledAndNotify does the same hand-back at
     *  its funnel; SA8 pins the funnel's lines). */
    private fun settle(ctx: NovaTurnContext) {
        try { NovaTurnRegistry.markSettled(ctx) } catch (e: Exception) { }
        if (NovaSteps.activeOwnerKey == ctx.turnId) {
            NovaSteps.activeOwnerKey = NovaTurnRegistry.runningTurnsFor(ctx.chatId)
                .firstOrNull { it.concurrentRole != ConcurrentRole.TALK }?.turnId
        }
        NovaSteps.uiRunningKeys = NovaTurnRegistry.runningTurnsFor(ctx.chatId).map { it.turnId }.toSet()
    }

    /** The zone's full read, replicated from tickChrome
     *  (NovaMainActivity): the feeder first, the shipped
     *  steps() read as fallback, then the thinking
     *  feeder; the line through NovaUnderLogo's seam with
     *  the zone's own live term (NovaChat.workOpen). ""
     *  when the pill would not show. */
    private fun zoneLineFull(chatId: String): String {
        val running = NovaChat.zoneStepFor(chatId) ?: NovaSteps.steps().lastOrNull {
            it.state == "running" && NovaStepsView.stepRendersInThread(it.type)
        } ?: NovaChat.zoneThinkingStepFor(chatId) ?: return ""
        val line = NovaUnderLogo.lineFor(running.doing, running.title, running.type, running.icon)
        return NovaUnderLogo.zoneLine(line, "", NovaChat.workOpen, false)
    }

    /** The watch snapshot, built the production way —
     *  replicated from NovaMainActivity's
     *  watchSnapshotSource.capture() (its thinking count,
     *  its steps read with the settled-message fallback,
     *  its turnEnded term), with the last message
     *  standing as [lastMsgEpisodes] (the settled face
     *  turn's persisted episodes; null when the last
     *  message carries none). The view walk (texts /
     *  children / viewport) cannot run on a host and
     *  carries no fault this lane tests; SA8 pins the
     *  replicated lines in the activity's source. */
    private fun captureProductionShape(lastMsgEpisodes: JSONArray?): NovaSelfWatch.Snapshot {
        val thinkingIds = ArrayList<String>()
        val liveEps = NovaSteps.liveEpisodes()
        for (i in 0 until liveEps.length()) {
            val e = liveEps.optJSONObject(i) ?: continue
            if (e.optString("kind") == "thinking") thinkingIds.add(e.optString("id"))
        }
        var settledThinking = 0
        if (lastMsgEpisodes != null) {
            for (i in 0 until lastMsgEpisodes.length()) {
                val e = lastMsgEpisodes.optJSONObject(i) ?: continue
                if (e.optString("kind") == "thinking") {
                    thinkingIds.add(e.optString("id"))
                    settledThinking++
                }
            }
        }
        // The count itself goes through the production
        // seam the capture site calls (SA8 pins the call):
        // per turn, from the live objects' owner keys.
        // (The red run on the vc168 base summed the ids
        // inline, replicating the shipped capture; the
        // assertion legs never changed.)
        val liveThinkingOwners = NovaSteps.live
            .filterIsInstance<NovaSteps.Thinking>().map { it.ownerKey }
        val stepSnaps = ArrayList<NovaSelfWatch.StepSnap>()
        for (s in NovaSteps.steps()) stepSnaps.add(NovaSelfWatch.StepSnap(s.id, s.title, s.state))
        if (stepSnaps.isEmpty() && lastMsgEpisodes != null) {
            for (i in 0 until lastMsgEpisodes.length()) {
                val e = lastMsgEpisodes.optJSONObject(i) ?: continue
                if (e.optString("kind") == "thinking") continue
                stepSnaps.add(NovaSelfWatch.StepSnap(e.optString("id"), e.optString("title"), e.optString("state")))
            }
        }
        return NovaSelfWatch.Snapshot(
            turnId = "msg-stepsover",
            threadWidthPx = 1080,
            viewport = NovaSelfWatch.Bounds(0, 0, 1080, 2400),
            thinkingTabsInTurn = NovaSelfWatch.thinkingTabsInTurn(liveThinkingOwners, settledThinking),
            thinkingEpisodeIds = thinkingIds,
            steps = stepSnaps,
            turnEnded = !NovaChat.busy
        )
    }

    /** The activity's watch seam, verbatim over
     *  NovaSteps (NovaMainActivity.watchStepsSeam — its
     *  two one-liners; SA8 pins them in the source). */
    private val productionSeam = object : NovaSelfWatch.StepsSeam {
        override fun settleRunningSteps(ids: List<String>): List<String> =
            NovaSteps.live.filterIsInstance<NovaSteps.Step>().filter { it.id in ids && it.state == "running" }
                .map { s -> s.fail("I caught this step still running after its turn ended and settled it where it stood."); s.id }

        override fun drainStaleEpisodes(): Boolean {
            val had = NovaSteps.live.isNotEmpty()
            NovaSteps.drainAllSettledEpisodes()
            return had
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val treeRoot = File(args[1])
        NovaStore.initForAccount(File(args[0]), "stepsover-fixture")

        val chat = "stepsover-chat"

        // ---------- the face turn: Nova's own, claimed first ----------
        val face = create(chat, "read my files and tell me what changed", ConcurrentRole.STANDARD)
        claimVisible(face)
        val faceThread = Thread {
            NovaSteps.withOwner(face.turnId) {
                NovaSteps.beginTurn(face.turnId)
                NovaSteps.beginThinking()
                NovaSteps.thought("Checking what changed in the files he named.")
                val s = NovaSteps.emit(
                    "tool", "folder", "Read files", "",
                    doing = "Reading your files"
                )
                s.done()
            }
        }
        faceThread.start()

        // ---------- the agent job: created + claimed while she works ----------
        val job = create(chat, "check the supplier prices", ConcurrentRole.JOB)
        claimVisible(job)
        val jobEmitted = CountDownLatch(1)
        val jobRelease = CountDownLatch(1)
        var jobStep: NovaSteps.Step? = null
        val jobThread = Thread {
            NovaSteps.withOwner(job.turnId) {
                NovaSteps.beginTurn(job.turnId)
                NovaSteps.beginThinking()
                NovaSteps.thought("Looking at the supplier list to compare the prices.")
                jobStep = NovaSteps.emit(
                    "tool", "terminal", "prices", "",
                    doing = "Checking the supplier prices"
                )
                jobEmitted.countDown()
                try { jobRelease.await(60, TimeUnit.SECONDS) } catch (e: Exception) { }
                jobStep?.done()
                NovaSteps.finishTurn(job.turnId)
            }
        }
        jobThread.start()
        faceThread.join(30_000)
        jobEmitted.await(30, TimeUnit.SECONDS)

        // ---------- SA1/SA2: handover + keeps going across her settle ----------
        // Her settle, the production way: fold (finishTurn),
        // snapshot her episodes onto her answer, drain her
        // owner's episodes from live, settle the registry.
        NovaSteps.withOwner(face.turnId) { NovaSteps.finishTurn(face.turnId) }
        val faceEpisodes = NovaSteps.snapshotEpisodes(face.turnId)
        NovaSteps.drainSettledEpisodes(face.turnId)
        settle(face)
        check(
            "SA1 after the face turn settles the feeder returns the agent job's running step",
            jobStep != null && NovaChat.zoneStepFor(chat)?.id == jobStep?.id,
            "feeder = ${NovaChat.zoneStepFor(chat)?.id}, job step = ${jobStep?.id}"
        )
        check(
            "SA1 the zone line names the agent job's doing",
            zoneLineFull(chat) == "Checking the supplier prices",
            "zone line = '${zoneLineFull(chat)}'"
        )
        check(
            "SA2 the agent job is still registered RUNNING after the face turn settles",
            NovaTurnRegistry.runningTurnsFor(chat).any { it.turnId == job.turnId } &&
                job.state == TurnState.RUNNING,
            "running = ${NovaTurnRegistry.runningTurnsFor(chat).map { it.turnId }}, job state = ${job.state}"
        )

        // ---------- SA3/SA4/SA5: the watch pass over the parallel shape ----------
        val res = NovaSelfWatch.runPass(captureProductionShape(faceEpisodes), productionSeam)
        check(
            "SA3 the watch pass over the parallel shape reports no duplicate-thinking fault",
            res.faults.none { it.name == NovaSelfWatch.FAULT_DUPLICATE_THINKING },
            "faults = ${res.faults.map { it.name }}"
        )
        check(
            "SA4 after the pass the job's record still holds its running step, running",
            jobStep != null && NovaSteps.steps(job.turnId).any { it.id == jobStep?.id && it.state == "running" },
            "job record = ${NovaSteps.steps(job.turnId).map { it.id + ":" + it.state }}"
        )
        check(
            "SA4 after the pass the job's thinking episode still stands in its record, with its text",
            NovaSteps.turnThinking(job.turnId)?.text?.contains("supplier") == true,
            "job thinking = ${NovaSteps.turnThinking(job.turnId)}"
        )
        check(
            "SA4 after the pass the feeder still returns the job's step and the line still names its doing",
            jobStep != null && NovaChat.zoneStepFor(chat)?.id == jobStep?.id &&
                zoneLineFull(chat) == "Checking the supplier prices",
            "feeder = ${NovaChat.zoneStepFor(chat)?.id}, line = '${zoneLineFull(chat)}'"
        )
        check(
            "SA5 after the pass the agent job is still registered RUNNING (the janitor never unregisters)",
            NovaTurnRegistry.runningTurnsFor(chat).any { it.turnId == job.turnId } &&
                job.state == TurnState.RUNNING,
            "running = ${NovaTurnRegistry.runningTurnsFor(chat).map { it.turnId }}, job state = ${job.state}"
        )

        // ---------- the job finishes on its own thread, settles ----------
        jobRelease.countDown()
        jobThread.join(30_000)
        NovaSteps.snapshotEpisodes(job.turnId)
        NovaSteps.drainSettledEpisodes(job.turnId)
        settle(job)

        // ---------- SA6: the drain's contract at the seam ----------
        val liveChat = "stepsover-drain"
        val liveJob = create(liveChat, "keep working", ConcurrentRole.JOB)
        claimVisible(liveJob)
        var liveStep: NovaSteps.Step? = null
        NovaSteps.withOwner(liveJob.turnId) {
            NovaSteps.beginTurn(liveJob.turnId)
            NovaSteps.beginThinking()
            liveStep = NovaSteps.emit("tool", "terminal", "work", "", doing = "Doing the long job")
        }
        var deadStep: NovaSteps.Step? = null
        NovaSteps.withOwner("stepsover-dead-owner") {
            NovaSteps.beginThinking()
            deadStep = NovaSteps.emit("tool", "folder", "Old read", "", doing = "Reading the old file")
            deadStep?.done()
            NovaSteps.foldThinking("stepsover-dead-owner")
        }
        NovaSteps.drainAllSettledEpisodes()
        check(
            "SA6 the drain takes the dead owner's settled leftovers (done step + folded episode)",
            NovaSteps.steps("stepsover-dead-owner").isEmpty() &&
                NovaSteps.turnThinking("stepsover-dead-owner") == null,
            "dead record = ${NovaSteps.steps("stepsover-dead-owner").map { it.id }}, thinking = ${NovaSteps.turnThinking("stepsover-dead-owner")?.id}"
        )
        check(
            "SA6 the drain leaves the live job's running step + thinking episode untouched",
            liveStep != null && NovaSteps.steps(liveJob.turnId).any { it.id == liveStep?.id && it.state == "running" } &&
                NovaSteps.turnThinking(liveJob.turnId) != null,
            "live record = ${NovaSteps.steps(liveJob.turnId).map { it.id + ":" + it.state }}, thinking = ${NovaSteps.turnThinking(liveJob.turnId)?.id}"
        )
        liveStep?.done()
        NovaSteps.withOwner(liveJob.turnId) { NovaSteps.finishTurn(liveJob.turnId) }
        NovaSteps.drainSettledEpisodes(liveJob.turnId)
        settle(liveJob)

        // ---------- SA7: the foreground road, untouched ----------
        val fgChat = "stepsover-foreground"
        val fg = create(fgChat, "read the manifest", ConcurrentRole.STANDARD)
        claimVisible(fg)
        var fgStep: NovaSteps.Step? = null
        var fgLineDuring = ""
        var fgSurvived = false
        val fgThread = Thread {
            NovaSteps.withOwner(fg.turnId) {
                NovaSteps.beginTurn(fg.turnId)
                NovaSteps.beginThinking()
                fgStep = NovaSteps.emit(
                    "tool", "terminal", "ls", "ls",
                    tell = "I'm running “ls” in the terminal on your phone now.",
                    doing = "Running that in the terminal"
                )
                fgLineDuring = zoneLineFull(fgChat)
                // A watch pass during her turn: the last
                // message is the user's — no persisted
                // episodes stand at the tail.
                NovaSelfWatch.runPass(captureProductionShape(null), productionSeam)
                fgSurvived = fgStep != null &&
                    NovaSteps.steps(fg.turnId).any { it.id == fgStep?.id && it.state == "running" }
                fgStep?.done()
                NovaSteps.finishTurn(fg.turnId)
            }
        }
        fgThread.start()
        fgThread.join(30_000)
        check(
            "SA7 the lone foreground turn's line names her doing while she works",
            fgLineDuring == "Running that in the terminal",
            "line = '$fgLineDuring'"
        )
        check(
            "SA7 a watch pass during her turn leaves her running step standing",
            fgSurvived,
            "fg record = ${NovaSteps.steps(fg.turnId).map { it.id + ":" + it.state }}"
        )
        settle(fg)

        // ---------- SA8: source pins ----------
        val actSrc = File(treeRoot, "project/src/com/nova/agent/NovaMainActivity.kt").readText()
        val chatSrc = File(treeRoot, "project/src/com/nova/agent/NovaChat.kt").readText()
        check(
            "SA8 the activity's drain seam calls NovaSteps.drainAllSettledEpisodes",
            actSrc.contains("NovaSteps.drainAllSettledEpisodes()")
        )
        check(
            "SA8 the capture counts the live feed's thinking episodes and the last message's",
            actSrc.contains("NovaSteps.liveEpisodes()") &&
                actSrc.contains("optJSONArray(\"episodes\")")
        )
        check(
            "SA8 the capture weighs the count per turn through the NovaSelfWatch seam",
            actSrc.contains("NovaSelfWatch.thinkingTabsInTurn(liveThinkingOwners, settledThinking)")
        )
        check(
            "SA8 tickChrome consults the feeder, then the steps() read, then the thinking feeder",
            actSrc.indexOf("NovaChat.zoneStepFor(zoneChatId)") >= 0 &&
                actSrc.indexOf("NovaSteps.steps().lastOrNull") > actSrc.indexOf("NovaChat.zoneStepFor(zoneChatId)") &&
                actSrc.indexOf("NovaChat.zoneThinkingStepFor(zoneChatId)") > actSrc.indexOf("NovaSteps.steps().lastOrNull")
        )
        check(
            "SA8 her settle persists her episodes onto her answer and drains her owner's",
            chatSrc.contains("extra.put(\"episodes\", episodes)") &&
                chatSrc.contains("NovaSteps.drainSettledEpisodes(ctx.turnId)")
        )

        // Restore the shipped read state.
        NovaSteps.activeOwnerKey = null
        NovaSteps.uiRunningKeys = emptySet()
        NovaSteps.uiOwnerKey = null

        println("STEPS AGENTS FEED FIXTURE: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
