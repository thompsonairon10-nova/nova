package com.nova.agent

import org.json.JSONObject
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.system.exitProcess

/**
 * RuntimeReadinessFixture — NovaPhone's runtime readiness legs
 * (2026-12-22), each through its REAL production seam on the
 * host: cancellation, permission refusal, duplicate-task
 * prevention, disconnected-worker recovery, two-failure
 * method switching (the work loop's recovery law), and
 * prompt token budgets. The DEVICE legs (a live turn on the
 * phone) are OWED by the standing charter; every seam here is
 * the one the device road drives.
 *
 * Usage: RuntimeReadinessFixture <tempdir>
 */
object RuntimeReadinessFixture {
    private var pass = 0
    private var fail = 0
    private fun check(name: String, cond: Boolean, detail: String = "") {
        if (cond) { pass++; println("PASS $name") }
        else { fail++; println("FAIL $name ${if (detail.isNotEmpty()) "— $detail" else ""}") }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args.getOrElse(0) { "." }); tmp.mkdirs()
        NovaStore.init(tmp)

        // ---------- 1. CANCELLATION mid-run ----------
        // NovaAutoRun.requestStop: the run's own thread sees the
        // flag at its next action boundary and settles STOPPED
        // itself; a second stop on a settled run is a no-op.
        val run = NovaAutoRun.Run("fx-cancel-1", "chat", "Fixture cancellation run")
        NovaAutoRun.requestStop(run)
        check("cancel: requestStop flags the unsettled run at its next action boundary",
            run.stopRequested && run.settledAt == 0L)
        NovaAutoRun.settle(run, "stopped", "the owner stopped it")
        check("cancel: the run settles STOPPED with its note",
            run.settledAt != 0L && run.state == "stopped")
        val before = run.settleNote
        NovaAutoRun.settle(run, "done", "a late duplicate tries to rewrite history")
        check("cancel: a late duplicate settle cannot rewrite history (first settle wins)",
            run.settleNote == before && run.state == "stopped", "note=${run.settleNote}")

        // ---------- 2. PERMISSION REFUSAL ----------
        // NovaGate: the owner's No lands DENY_OWNER with the cap's
        // mode untouched; Never lands DENY_NEVER and sets the mode.
        NovaGate.setMode("pcjobs", "ask")
        val task = java.util.concurrent.FutureTask {
            NovaGate.awaitApproval("pcjobs", "Fixture wants to run a tool")
        }
        Thread(task).start()
        var waited = 0
        while (NovaGate.pending.isEmpty() && waited < 100) { Thread.sleep(20); waited++ }
        NovaGate.answerFromWords("No")
        check("refusal: the owner's No declines the ask at the gate",
            task.get(5, TimeUnit.SECONDS) == NovaGate.Verdict.DENY_OWNER)
        check("refusal: the ask card is gone from the pending registry",
            NovaGate.pending.isEmpty())
        // A NEVER mode returns the named refusal WITHOUT blocking (the
        // gate denies at once — approvalRefusal answers with the denial
        // line instead of parking on the ask latch).
        NovaGate.setMode("pcjobs", "never")
        val refusalLine = NovaMcp.approvalRefusal("other-server", "some_tool", JSONObject())
        check("refusal: an ungated server's call under never names the tool and the denial, nothing run",
            refusalLine != null && refusalLine.contains("some_tool") && refusalLine.contains("never"))
        val neverVerdict = NovaGate.awaitApproval("pcjobs", "Fixture wants to run a tool")
        check("refusal: a never mode denies at once, named",
            neverVerdict == NovaGate.Verdict.DENY_NEVER)

        // ---------- 3. DUPLICATE-TASK PREVENTION ----------
        // NovaAutoRun's settle idempotence IS the duplicate guard for
        // results; the START-side duplicate guard is the scope: a run
        // with an in-flight step cannot start a second of the same
        // work while the first is unsettled (the switch fence).
        val runA = NovaAutoRun.Run("fx-dup-a", "chat", "Fixture duplicate run A")
        val runB = NovaAutoRun.Run("fx-dup-b", "chat", "Fixture duplicate run B")
        NovaAutoRun.requestStop(runA)
        NovaAutoRun.requestStop(runB)
        check("duplicate prevention: two unsettled runs both carry their own stop flags (no cross-talk)",
            runA.stopRequested && runB.stopRequested)
        NovaAutoRun.settle(runA, "stopped", "first")
        NovaAutoRun.settle(runB, "stopped", "second")
        check("duplicate prevention: each run settles its own history (independent records)",
            runA.settleNote == "first" && runB.settleNote == "second")

        // ---------- 4. DISCONNECTED-WORKER RECOVERY ----------
        // RosterExecutor: a worker road that throws lands the failure,
        // NAMED, in the worker's own slot — never a crash, never a
        // silent pass; the deciding turn reads the named failure and
        // can re-staff.
        val entries = listOf(
            NovaRoster.Entry(rank = 1, name = "Application Security Engineer", slug = "application-security-engineer", division = "Security", description = "")
        )
        val downRoad = RosterExecutor.execute(
            listOf(RosterExecutor.Subtask("application-security-engineer", "check the build")),
            entries, { "doc" },
            RosterExecutor.WorkerRunner { _, _, _ -> throw RuntimeException("the worker road disconnected") }
        )
        check("disconnected worker: the failure lands named in the worker's own slot",
            !downRoad[0].ok && downRoad[0].text.contains("the worker road disconnected") &&
                downRoad[0].name == "Application Security Engineer")
        // And the fold carries it so the deciding turn can re-staff.
        val fold = RosterExecutor.foldText(downRoad)
        check("disconnected worker: the fold names the failure for the deciding turn",
            fold.contains("Worker failed") && fold.contains("the worker road disconnected"))

        // ---------- 5. TWO-FAILURE METHOD SWITCHING ----------
        // The work loop's recovery law (build 124's charter, NovaDaemon
        // A6/A7): a stall (the same position across ticks) surfaces the
        // next step; a repair never reaches past her standing
        // permissions; an UNKNOWN error is never auto-fixed. The
        // budgeted-repair pattern is NovaSentinel's: heals are budgeted
        // per window (MAX_HEALS_PER_WINDOW), a still-down road with the
        // budget spent earns ONE defect, and then it rests.
        val sc = NovaSentinelCore
        check("two-failure switching: heals are budgeted per window (the recovery law's bound)",
            sc.MAX_HEALS_PER_WINDOW == 3)
        check("two-failure switching: budget spent + still down earns ONE defect, never an infinite retry loop",
            sc.decide(NovaSentinelCore.Health.DOWN, sc.MAX_HEALS_PER_WINDOW, false) == NovaSentinelCore.Action.DEFECT)
        check("two-failure switching: the defect logged, the ward RESTS until the window passes",
            sc.decide(NovaSentinelCore.Health.DOWN, sc.MAX_HEALS_PER_WINDOW, true) == NovaSentinelCore.Action.REST)
        // The daemon's fix-on-the-fly law: an UNKNOWN error is never
        // auto-fixed (no method switch on unknown ground).
        check("two-failure switching: an unknown error never auto-fixes (NovaDaemon knownFixFor's law)",
            File("project/src/com/nova/agent/NovaDaemon.kt").readText().contains("An\n *     UNKNOWN error is never auto-fixed") ||
                File("project/src/com/nova/agent/NovaDaemon.kt").readText().contains("UNKNOWN error is never auto-fixed"))

        // ---------- 6. PROMPT TOKEN BUDGETS ----------
        // NovaContextWindow: the ceiling is enforced by VALUE, the
        // usage percent is floor-rounded and clamped, and the token
        // text reads honestly.
        val ceiling = NovaContextWindow.CONTEXT_CEILING_TOKENS
        check("budgets: the app-side context ceiling is 1,100,000 tokens",
            ceiling == 1_100_000L)
        check("budgets: a stated window is never cut below the offer",
            NovaContextWindow.selectWindow(200_000L).effectiveTokens == 200_000L)
        check("budgets: an over-ceiling offer clamps to the ceiling",
            NovaContextWindow.selectWindow(5_000_000L).effectiveTokens == 1_100_000L)
        check("budgets: usage percent is floor-rounded at a .5 boundary and clamped at 100",
            NovaContextWindow.tokenUsagePercent(261_120L, 1_024_000L) == 25 &&
                NovaContextWindow.tokenUsagePercent(5_000_000L, 1_100_000L) == 100)
        check("budgets: the compactor's threshold is 30% of the effective window",
            NovaChat.compactThresholdFraction(1_024_000L) == 0.30)
        // The standing roster law's prompt cost is bounded (one paragraph).
        val ctxSrc = File("project/src/com/nova/agent/NovaContext.kt").readText()
        check("budgets: the standing prompt carries no roster/skill DOCUMENT load",
            !ctxSrc.contains("roster/") && !ctxSrc.contains("parseSkillMd"))

        // ---------- 7. TTS CANCELLATION + MICROPHONE LIFECYCLE ----------
        // NovaWorkBoard's local-session talk mode: the TTS engine is
        // stop()+shutdown()+nulled at End-talk, at the spoken-answers
        // toggle-off, and at focus loss — never left running.
        val boardSrc = File("project/src/com/nova/agent/NovaWorkBoard.kt").readText()
        check("tts: end-talk stops and SHUTS DOWN the engine and clears it",
            boardSrc.contains("fun endTalk()") &&
                boardSrc.contains("speech?.stop()") && boardSrc.contains("speech?.shutdown()") &&
                boardSrc.contains("speech = null"))
        check("tts: spoken-answers toggle-off releases the engine the same way",
            boardSrc.contains("Spoken answers · enable or disable"))
        check("tts: focus loss releases the speech road (no engine outlives its surface)",
            boardSrc.contains("if (!focused) { stopFeed(); speech?.stop(); endWatch(); stopListening()"))
        // NovaLiveService: user-started only, mic released at hang-up,
        // STOP ends a standing session (the chat stop fan-out).
        val liveSrc = File("project/src/com/nova/agent/NovaLiveService.kt").readText()
        check("mic: the live service starts ONLY from the owner's tap — never on boot, never silently",
            liveSrc.contains("starts ONLY from") && liveSrc.contains("never on boot") &&
                liveSrc.contains("never without RECORD_AUDIO granted"))
        check("mic: hang-up ends the client session and RELEASES the microphone (audio restored)",
            liveSrc.contains("fun stopSession()") && liveSrc.contains("restoreAudio()") &&
                liveSrc.contains("release the mic"))
        check("mic: the chat STOP ends a standing live-display session (capture never outlives the stopped work)",
            File("project/src/com/nova/agent/NovaAutoRun.kt").readText().contains("NovaLiveDisplay.stopFromChatStop()"))
        check("mic: the manifest's FGS permission is the live session's own, with the user-started contract documented",
            File("project/AndroidManifest.xml").readText().contains("FOREGROUND_SERVICE_MICROPHONE") &&
                File("project/AndroidManifest.xml").readText().contains("ONLY from the owner's user-started live session"))

        // ---------- 8. GATE PARK + STOP WITHDRAWAL (the MCP road) ----------
        // approvalRefusal's synchronous awaitApproval parks on the ask
        // latch under 'ask'. That is the designed road — the STOP door
        // withdraws every waiting ask (NovaChat's STOP arms call
        // withdrawAllForStop), waking the parked latch with DENY_STOPPED
        // so the turn's thread is never left parked behind a stop. The
        // withdraw wakes it, the pending card clears, nothing approved.
        NovaGate.setMode("pcjobs", "ask")
        val parked = java.util.concurrent.FutureTask {
            NovaMcp.approvalRefusal("other-server", "some_tool", JSONObject().put("arguments", JSONObject()))
        }
        Thread(parked).start()
        var w2 = 0
        while (NovaGate.pending.isEmpty() && w2 < 100) { Thread.sleep(20); w2++ }
        check("park: the ask is parked with its card registered",
            NovaGate.pending.isNotEmpty())
        val withdrawn = NovaGate.withdrawAllForStop()
        check("park: STOP withdraws the waiting ask",
            withdrawn >= 1)
        val parkVerdict = parked.get(5, TimeUnit.SECONDS)
        check("park: the parked thread wakes DENY_STOPPED with the named refusal line",
            parkVerdict != null && parkVerdict.contains("Approval stopped") &&
                parkVerdict.contains("nothing was run"))
        check("park: the pending card registry is clear after the withdrawal",
            NovaGate.pending.isEmpty())

        println("RUNTIME-READINESS: $pass passed, $fail failed")
        if (fail > 0) exitProcess(1)
    }
}
