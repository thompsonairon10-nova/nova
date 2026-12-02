package com.nova.agent

import java.io.File
import org.json.JSONObject

/**
 * HungStepFixture — host proof for the BUILD 53 rider
 * HUNG_STEP_AFTER_TURN_END (Nova's own device report,
 * 2026-11-22 23:33 EST, running 51): step
 * '20261122233232-htye' ("Correcting the diff") stayed in
 * state "running" after its turn ended, and her in-app
 * settle attempt did not land.
 *
 * Root cause of record: the diff step settles only when
 * the renderer lands the stream's last line
 * (NovaLiveDiff.onStreamLanded) or at the settle seam's
 * consume — both can trail the terminal append, and the
 * terminal append snapshotted the turn's steps BEFORE
 * either, persisting "running" into the record the
 * renderer reads; the only pre-53 settle at the append
 * was the stopped-turn door. Once drained and persisted,
 * no live settle could reach the record.
 *
 * Legs:
 *  A. the reported shape — a "Correcting the diff" step
 *     left running at turn end is settled by the sweep
 *     BEFORE the snapshot; the snapshot JSON (the store
 *     the renderer reads) carries "done" + settledTs and
 *     zero "running" states (write -> store -> display,
 *     end to end);
 *  B. the stopped door still settles as "stopped";
 *  C. another owner's running step is untouched;
 *  D. a wire-owned step is never re-stated by the sweep
 *     and is excluded from the verification read;
 *  E. source pins — NovaChat's terminal append calls the
 *     sweep for every ending ahead of its snapshot and
 *     journals both the sweep and any remainder;
 *     NovaSteps carries the sweep door.
 *
 * Usage: HungStepFixture <tempdir> <tree-root>
 */
object HungStepFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun reset() {
        // takeLiveSnapshot clears the live list AND the
        // wire-ownership set — the full reset between legs.
        try { NovaSteps.takeLiveSnapshot() } catch (e: Exception) { }
        NovaSteps.live.clear()
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])

        // ---------- A: the reported shape ----------
        reset()
        val diffStep = NovaSteps.withOwner("turn-hung") {
            val s = NovaSteps.emit(
                "edit", "edit", "Correcting the diff",
                detail = "src/Thing.kt",
                tell = "I'm correcting that now — watch the change land in my answer as I make it.",
                doing = "Correcting the diff"
            )
            val other = NovaSteps.emit("tool", "wrench", "Reading the file", detail = "src/Thing.kt")
            other.done()
            s
        }
        check("A1 diff step starts running", diffStep.state == "running")
        check("A2 sweep sees exactly the one in-flight step", NovaSteps.inFlightSteps("turn-hung").size == 1)
        val swept = NovaSteps.settleInFlightAtTurnEnd("turn-hung", "done")
        check("A3 sweep settles exactly one step", swept == 1)
        check("A4 diff step settled done through the settle door", diffStep.state == "done" && diffStep.settledTs > 0L)
        check("A5 verification read is empty after the sweep", NovaSteps.inFlightSteps("turn-hung").isEmpty())
        val snap = NovaSteps.snapshotJson("turn-hung")
        var runningInSnap = 0
        var diffJson: JSONObject? = null
        for (i in 0 until snap.length()) {
            val o = snap.optJSONObject(i) ?: continue
            if (o.optString("state") == "running") runningInSnap++
            if (o.optString("title") == "Correcting the diff") diffJson = o
        }
        check("A6 snapshot (the renderer's store) carries zero running steps", runningInSnap == 0)
        check(
            "A7 snapshot carries the diff step settled with its settle stamp",
            diffJson != null && diffJson.optString("state") == "done" && diffJson.optLong("settledTs") > 0L
        )

        // ---------- B: the stopped door ----------
        reset()
        val stopStep = NovaSteps.withOwner("turn-stop") {
            NovaSteps.emit("tool", "wrench", "Searching", detail = "q")
        }
        val nStop = NovaSteps.settleInFlightAsStopped("turn-stop")
        check("B1 stopped door settles the in-flight step", nStop == 1)
        check("B2 stopped door states it stopped", stopStep.state == "stopped" && stopStep.settledTs > 0L)

        // ---------- C: another owner is untouched ----------
        reset()
        val otherStep = NovaSteps.withOwner("turn-other") {
            NovaSteps.emit("tool", "wrench", "Working elsewhere", detail = "x")
        }
        NovaSteps.withOwner("turn-mine") {
            NovaSteps.emit("tool", "wrench", "My step", detail = "y")
        }
        val nMine = NovaSteps.settleInFlightAtTurnEnd("turn-mine", "done")
        check("C1 sweep settles only its own turn's step", nMine == 1)
        check("C2 the other owner's step is still running", otherStep.state == "running")

        // ---------- D: wire-owned steps are spared ----------
        reset()
        val wireStep = NovaSteps.withOwner("turn-wire") {
            NovaSteps.emitRemote(
                JSONObject()
                    .put("type", "step").put("job", "jw")
                    .put("step", "Running the build")
                    .put("text", "C:\\build")
                    .put("kind", "start").put("ts", 1700000000000L)
            )
        }
        check("D1 wire step starts running", wireStep.state == "running")
        val nWire = NovaSteps.settleInFlightAtTurnEnd("turn-wire", "done")
        check("D2 sweep never re-states a wire-owned step", nWire == 0 && wireStep.state == "running")
        check("D3 verification read excludes wire-owned steps", NovaSteps.inFlightSteps("turn-wire").isEmpty())

        // ---------- E: source pins ----------
        val chatSrc = File(root, "project/src/com/nova/agent/NovaChat.kt").readText()
        val stepsSrc = File(root, "project/src/com/nova/agent/NovaSteps.kt").readText()
        val sweepCall = chatSrc.indexOf("NovaSteps.settleInFlightAtTurnEnd(ctx.turnId, sweepState)")
        val snapCall = chatSrc.indexOf("val steps = NovaSteps.snapshotJson(ctx.turnId)")
        check("E1 terminal append calls the turn-end sweep", sweepCall >= 0)
        check("E2 the sweep stands BEFORE the turn's snapshot", sweepCall >= 0 && snapCall > sweepCall)
        check(
            "E3 the sweep is not gated on the stopped ending alone",
            chatSrc.contains("val sweepState = if (stopped) \"stopped\" else \"done\"")
        )
        check(
            "E4 a sweep that did not land reports itself in the journal",
            chatSrc.contains("turn-end-sweep") && chatSrc.contains("did not land")
        )
        check("E5 NovaSteps carries the sweep door", stepsSrc.contains("fun settleInFlightAtTurnEnd(ownerKey: String, endState: String): Int"))
        check("E6 NovaSteps carries the verification read", stepsSrc.contains("fun inFlightSteps(ownerKey: String): List<Step>"))

        reset()
        if (failures == 0) {
            println("HUNGSTEP FIXTURE: ALL PASS")
        } else {
            println("HUNGSTEP FIXTURE: $failures FAIL")
            kotlin.system.exitProcess(1)
        }
    }
}
