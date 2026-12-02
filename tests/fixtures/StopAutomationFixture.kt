package com.nova.agent

import java.io.File
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import org.json.JSONArray
import org.json.JSONObject

/**
 * StopAutomationFixture — host proof for BUILD 87 PART 2
 * (owner's Episode 51 report, 2026-11-27): "when she is using
 * screen automation, stop never stops her — I have to force
 * it to close thru settings."
 *
 * The defect, precisely: the chat stop (NovaChat.requestStop,
 * the STOP door at the head of send, and the ConcurrentSort
 * .STOP fan-out) sets stopRequested on the visible chat's
 * TURN contexts only. The chat turn loop polls that flag
 * BETWEEN tool calls — but every automation road runs as ONE
 * long tool call, and none of the roads ever looked at the
 * flag while they ran:
 *  - NovaAutoRun.runBatch looped over its actions checking
 *    only the account-switch fence (isRunStale) — a stop
 *    landed mid-batch changed nothing; every remaining
 *    action still dispatched.
 *  - NovaAutoRun.checkpoint parked up to 15 minutes polling
 *    only the stale fence and its gate latch.
 *  - NovaSelfDrive.drive looped its 12 steps with no stop
 *    check at all (its gate leg even dropped the stop
 *    predicate actOnce already accepted).
 *  - NovaBrowserJob.Engine looped its 30 steps with no stop
 *    seam of any kind.
 * The fix threads the standing signal into every road (the
 * turn's predicate at the tool dispatch, plus a registry
 * stop door on NovaAutoRun for runs that live outside a
 * turn — the chat batch door's bare thread, the LFM3 gate
 * runner) and each road halts at its next action boundary:
 * no further gestures, the run/job record settles STOPPED /
 * "stopped", and the road's running step settles in the
 * shipped "stopped" form.
 *
 * Legs:
 *  A. AutoRun batch, stop lands MID-BATCH through the turn
 *     predicate: exactly the actions before the stop are
 *     dispatched, the rest never run, the result + run
 *     record settle "stopped", the run's step is "stopped".
 *  B. AutoRun registry door: stopAllUnsettled flags a live
 *     run begun with no predicate (the bare-thread road);
 *     its batch then dispatches nothing and settles stopped.
 *  C. AutoRun checkpoint: a run parked at a checkpoint when
 *     requestStop lands unwinds promptly (not at the
 *     15-minute bound), settles STOPPED, and leaves no
 *     pending gate ask behind.
 *  D. Browser job engine: a stop flipped mid-job halts the
 *     loop — no further taps are dispatched, the job record
 *     settles terminal with outcome "stopped".
 *  E. Source pins: the wiring — NovaChat's stop fan-out
 *     reaches NovaAutoRun; the three tool dispatches thread
 *     the turn predicate; SelfDrive's loop + gate check it;
 *     the browser tool threads it into the engine; the
 *     roster worker road's standing stop poll is unchanged.
 *
 * Usage: StopAutomationFixture <tempdir> <lane-root>
 */
object StopAutomationFixture {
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

    private const val TARGET = "com.example.target"
    private const val CLEAN =
        "FIELD idx=0 class=android.widget.Button editable=0 clickable=1 reserved=none label=\"Save\" hint=\"\" text=\"\" bounds=0,0,100,50"

    /** The scripted device behind the engine's DeviceBridge seam
     *  (the BatchFixture form). */
    private class FakeDevice : NovaAutoRun.DeviceBridge {
        @Volatile var foreground: String? = TARGET
        @Volatile var structured: String? = CLEAN
        @Volatile var flatText: String = ""
        val invoked = CopyOnWriteArrayList<String>()
        @Volatile var onInvoke: ((NovaAutoRun.Action) -> Unit)? = null

        override fun invoke(action: NovaAutoRun.Action): String {
            invoked.add(action.tool)
            onInvoke?.invoke(action)
            return "OK: did ${action.tool}"
        }
        override fun structuredRaw(): String? = structured
        override fun flat(): String = flatText
        override fun pointIdentity(x: Int, y: Int): String? = "Save button"
        override fun peekClickText(label: String): String? = label
    }

    private fun actions(vararg tools: String): List<NovaAutoRun.Action> =
        tools.map { NovaAutoRun.Action(it, it) }

    // ---------- D: scripted browser seams (Slot65 form) ----------

    private fun fl(
        idx: Int, label: String, text: String = "",
        editable: Boolean = false, clickable: Boolean = false
    ): NovaAutoRun.FieldLine = NovaAutoRun.FieldLine(
        idx = idx,
        cls = if (editable) "android.widget.EditText" else "android.widget.TextView",
        editable = editable, clickable = clickable, reserved = "none",
        label = label, hint = "", text = text,
        bounds = intArrayOf(0, idx * 100, 800, idx * 100 + 90)
    )

    private fun readOf(n: Int): NovaBrowserJob.Read {
        val fields = listOf(
            fl(0, "Page $n", "Page $n"),
            fl(1, "Name", "", editable = true),
            fl(2, "Continue $n", "Continue $n", clickable = true)
        )
        return NovaBrowserJob.Read(
            fields = fields, banners = emptyList(),
            flat = fields.joinToString("\n") { listOf(it.label, it.text).filter { s -> s.isNotBlank() }.joinToString(" ") },
            surface = "com.android.chrome"
        )
    }

    private class CountingHands(start: NovaBrowserJob.Read) : NovaBrowserJob.Hands {
        @Volatile var current: NovaBrowserJob.Read = start
        val taps = AtomicInteger(0)
        @Volatile var onTap: (() -> Unit)? = null
        override fun read(): NovaBrowserJob.Read = current
        override fun tap(field: NovaAutoRun.FieldLine): Boolean {
            val n = taps.incrementAndGet()
            onTap?.invoke()
            current = readOf(n + 1)
            return true
        }
        override fun type(field: NovaAutoRun.FieldLine, value: String, credential: Boolean): Boolean = true
        override fun scrollDown(): Boolean = true
    }

    private class TapPlanner : NovaBrowserJob.Planner {
        override fun next(
            read: NovaBrowserJob.Read, summary: String, history: List<String>
        ): NovaBrowserJob.PlannedAction =
            NovaBrowserJob.PlannedAction.Tap(read.fields[2].label)
    }

    private class NoParks : NovaBrowserJob.Parks {
        override fun approval(rec: NovaBrowserJob.BrowserJobRecord, label: String): Boolean = false
        override fun userInput(
            rec: NovaBrowserJob.BrowserJobRecord, challengeType: String, question: String
        ): NovaBrowserJob.ParkResult = NovaBrowserJob.ParkResult.Expired
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0]); dir.mkdirs()
        val tree = File(args[1])
        fun src(rel: String) = File(tree, rel).readText()

        NovaStore.init(dir)
        NovaGate.setMode("automation", "free")
        NovaAgentPerms.asker = { true }
        val device = FakeDevice()
        NovaAutoRun.deviceBridge = device
        NovaAutoRun.foregroundPackageProvider = { device.foreground }

        // ---------- A: stop lands mid-batch (turn predicate) ----------
        run {
            val stop = AtomicReference(false)
            val run = NovaAutoRun.beginRun(
                origin = "model", title = "Fixture A batch",
                stopRequested = { stop.get() }
            )
            var invokeCount = 0
            device.onInvoke = {
                invokeCount++
                if (invokeCount == 1) stop.set(true)
            }
            val result = NovaAutoRun.runBatch(
                run, actions("openApp", "readScreen", "readScreenStructured", "home")
            )
            device.onInvoke = null
            check(
                "A1 stop mid-batch: only the action in flight when the stop landed was dispatched — no further gestures",
                device.invoked.toList() == listOf("openApp"),
                device.invoked.toList()
            )
            check(
                "A2 stop mid-batch: the batch result settles \"stopped\"",
                result.optString("status") == "stopped", result.optString("status")
            )
            check(
                "A3 stop mid-batch: the run record ends terminal-stopped (state stopped + settled stamp), not running",
                run.state == NovaAutoRun.State.STOPPED && run.settledAt != 0L,
                "${run.state}/${run.settledAt}"
            )
            check(
                "A4 stop mid-batch: the run's step settles in the shipped \"stopped\" form",
                run.step?.state == "stopped", run.step?.state ?: "null"
            )
            check(
                "A5 stop mid-batch: only the dispatched action stands in the run record",
                run.actions.size == 1, run.actions.size
            )
        }

        // ---------- B: the registry stop door (bare-thread road) ----------
        run {
            device.invoked.clear()
            val run = NovaAutoRun.beginRun(origin = "chat", title = "Fixture B batch")
            val flagged = NovaAutoRun.stopAllUnsettled()
            check(
                "B1 registry door: stopAllUnsettled flags the live unsettled run",
                flagged >= 1 && run.isStopRequested()
            )
            val result = NovaAutoRun.runBatch(run, actions("openApp", "readScreen"))
            check(
                "B2 registry door: a batch begun after the stop dispatches nothing",
                device.invoked.isEmpty(), device.invoked.toList()
            )
            check(
                "B3 registry door: the run settles stopped with no actions run",
                result.optString("status") == "stopped" &&
                    run.state == NovaAutoRun.State.STOPPED && run.settledAt != 0L && run.actions.isEmpty(),
                "${result.optString("status")}/${run.state}/${run.actions.size}"
            )
        }

        // ---------- C: stop lands while parked at a checkpoint ----------
        run {
            NovaGate.setMode("automation", "ask")
            val run = NovaAutoRun.beginRun(origin = "model", title = "Fixture C checkpoint")
            val outcome = AtomicReference<Boolean?>(null)
            val t = Thread {
                outcome.set(NovaAutoRun.checkpoint(run, "fixture checkpoint — needs the owner", "automation", null))
            }
            t.isDaemon = true
            t.start()
            // Wait for the gate ask to stand, then land the stop.
            var waitedMs = 0L
            while (NovaGate.pending.isEmpty() && waitedMs < 5000L) {
                Thread.sleep(50); waitedMs += 50
            }
            check("C1 checkpoint: the gate ask stands while parked", NovaGate.pending.isNotEmpty())
            NovaAutoRun.requestStop(run)
            t.join(8000)
            check(
                "C2 checkpoint: the stop unwinds the park promptly — it does not wait out the 15-minute bound",
                !t.isAlive && outcome.get() == false,
                "alive=${t.isAlive} outcome=${outcome.get()}"
            )
            check(
                "C3 checkpoint: the run settles terminal-stopped",
                run.state == NovaAutoRun.State.STOPPED && run.settledAt != 0L,
                "${run.state}/${run.settledAt}"
            )
            check(
                "C4 checkpoint: no gate ask is left pending after the stop",
                NovaGate.pending.isEmpty(), NovaGate.pending.size
            )
            NovaGate.setMode("automation", "free")
        }

        // ---------- D: browser job engine stop ----------
        run {
            val stop = AtomicReference(false)
            val hands = CountingHands(readOf(1))
            hands.onTap = { if (hands.taps.get() >= 2) stop.set(true) }
            val rec = NovaBrowserJob.BrowserJobRecord(
                jobId = "fixture-stop-job", profile = NovaBrowserJob.DEFAULT_PROFILE,
                target = "fixture portal"
            )
            val engine = NovaBrowserJob.Engine(
                hands = hands, planner = TapPlanner(), parks = NoParks(),
                approvalKey = "stop-automation-fixture-key".toByteArray(),
                audit = {}, heartbeat = {}, sleep = {},
                stopRequested = { stop.get() }
            )
            val result = engine.run(rec)
            check(
                "D1 browser job: the stop halts the loop — no tap is dispatched after the stop lands",
                hands.taps.get() == 2, hands.taps.get()
            )
            check(
                "D2 browser job: the engine result is the stopped outcome",
                result.outcome == NovaBrowserJob.OUTCOME_STOPPED, result.outcome
            )
            check(
                "D3 browser job: the job record ends terminal (settled) with the stopped outcome, not running",
                rec.state == "settled" && rec.outcome == NovaBrowserJob.OUTCOME_STOPPED,
                "${rec.state}/${rec.outcome}"
            )
        }

        // ---------- E: source pins — the wiring ----------
        val chat = src("project/src/com/nova/agent/NovaChat.kt")
        val auto = src("project/src/com/nova/agent/NovaAutoRun.kt")
        val doors = src("project/src/com/nova/agent/NovaChatDoors.kt")
        val drive = src("project/src/com/nova/agent/NovaSelfDrive.kt")
        val browser = src("project/src/com/nova/agent/NovaBrowserJob.kt")

        check(
            "E1 wiring: NovaChat.requestStop fans out to the automation registry (NovaAutoRun.stopAllUnsettled) beside the turn flags",
            chat.contains("NovaAutoRun.stopAllUnsettled()")
        )
        val stopDoor = chat.substringAfter("NovaStopTrigger.match(text) == NovaStopTrigger.Result.STOP", "")
        check(
            "E2 wiring: the STOP door's running-set arm also stops the automation runs",
            stopDoor.take(4000).contains("NovaAutoRun.stopAllUnsettled()")
        )
        val sortStop = chat.substringAfter("NovaAnswerStraight.ConcurrentSort.STOP ->", "")
        check(
            "E3 wiring: the ConcurrentSort.STOP fan-out also stops the automation runs",
            sortStop.take(1200).contains("NovaAutoRun.stopAllUnsettled()")
        )
        check(
            "E4 wiring: the phone_batch dispatch threads the turn's stop predicate into runAutomationBatch, and the door threads it into beginRun",
            chat.contains("stopRequested = automationStop(ctx)") &&
                doors.contains("stopRequested: (() -> Boolean)? = null") &&
                doors.contains("stopRequested = stopRequested")
        )
        check(
            "E5 wiring: the self_drive dispatch threads the turn's stop predicate, and drive() checks it at its loop head and passes it to its gate leg",
            chat.contains("NovaSelfDrive.runSelfDriveTool(args, appCtx, turnWords, stopRequested = automationStop(ctx))") &&
                drive.contains("if (stopRequested?.invoke() == true)") &&
                drive.contains("guarded(resolved.target, stopRequested)")
        )
        check(
            "E6 wiring: the browser_job dispatch threads the turn's stop predicate into the tool, and the tool passes it into the engine",
            chat.contains("NovaBrowserJobTool.runBrowserJobTool(appCtx, args, turnWords, stopRequested = automationStop(ctx))") &&
                browser.contains("stopRequested = stopRequested")
        )
        check(
            "E7 wiring: the browser engine checks the stop at its loop head and settles the stopped outcome through its settle door",
            browser.contains("if (stopRequested?.invoke() == true)") &&
                browser.contains("OUTCOME_STOPPED") &&
                browser.contains("settle(rec, OUTCOME_STOPPED")
        )
        check(
            "E8 wiring: runBatch checks the run's stop at its action boundary and settles STOPPED; executeAction fences on it before invoking the hands",
            auto.contains("if (run.isStopRequested())") &&
                auto.contains("settle(run, State.STOPPED") &&
                auto.contains("fun requestStop(run: Run)") &&
                auto.contains("fun stopAllUnsettled(): Int")
        )
        check(
            "E9 wiring: the checkpoint park polls the run's stop and its gate ask races it (DENY_STOPPED settles STOPPED, never REFUSED)",
            auto.contains("NovaGate.awaitApproval(cap, reason, askId, { run.isStopRequested() })") &&
                auto.contains("NovaGate.Verdict.DENY_STOPPED")
        )
        check(
            "E10 reference: the roster worker loop's standing stop poll is unchanged (background agent runs read the parent turn's flag at their round head)",
            chat.contains("if (ctx.stopRequested) {") &&
                chat.contains("was stopped before it finished")
        )

        NovaAutoRun.deviceBridge = null
        NovaAutoRun.foregroundPackageProvider = null

        println("StopAutomationFixture: $checks checks, $failures failures")
        if (failures > 0) {
            println("STOP-AUTOMATION: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("STOP-AUTOMATION: ALL PASS")
    }
}
