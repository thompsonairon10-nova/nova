package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

/**
 * BatchFixture — host gate for vc60 G18 (INV-339 closes): the
 * batch engine + app-scope lock driven END TO END through their
 * LIVE callers, against the real engine code (NovaAutoRun /
 * NovaChatDoors.runAutomationBatch / NovaPhoneJobs), never a
 * re-implementation. The only substituted piece is the device
 * itself, through the engine's own DeviceBridge seam
 * (NovaAutoRun.deviceBridge + foregroundPackageProvider — unset
 * on device, where the real bridge/accessibility hands answer):
 * a scripted foreground app, scripted structured/flat screens,
 * and an invoke log that proves which actions truly ran.
 *
 * Scenarios:
 *  A. THE GATE RUN — a scoped batch through the chat/model
 *     caller: multiple actions, ONE deliberate deviation (the
 *     foreground leaves the target app mid-run). Asserts:
 *     in-scope actions PASS, the deviating action is REFUSED at
 *     the scope gate and never invoked, later actions never run,
 *     the run settles PARTIAL, the deviation + lock + settle are
 *     journalled, the lock was held during the run and RELEASED
 *     at settle (a settled run judges in scope again).
 *  B. CONSEQUENTIAL DEVIATION → HITL CHECKPOINT — a deviation
 *     onto a credential screen is judged consequential and
 *     routes to the shipped gate checkpoint (INV-338); the
 *     owner's ALLOW resumes the run and the action passes.
 *  C. TIMED RESUME (INV-338) — a captcha screen that clears on
 *     its own resumes a parked checkpoint by timed
 *     success-signal, with the gate set to Ask and NOBODY
 *     answering the card; the stale ask is withdrawn.
 *  D. WHOLE-BATCH VALIDATION (INV-341) — a batch naming an
 *     exec-capable tool is refused whole before anything runs.
 *  E. THE PC JOB SHAPE — a phone-batch job {actions, targetApp}
 *     through NovaPhoneJobs.execute drives the same engine with
 *     the lock on; a batch that cannot validate is malformed
 *     BEFORE any gate (F-8) and nothing runs.
 *
 * Usage: BatchFixture <tempdir> [laneRoot]
 */
object BatchFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    private const val TARGET = "com.example.target"
    private const val OTHER = "com.other.app"

    // Structured-screen lines in the bridge's FIELD format.
    private const val CLEAN =
        "FIELD idx=0 class=android.widget.Button editable=0 clickable=1 reserved=none label=\"Save\" hint=\"\" text=\"\" bounds=0,0,100,50"
    private const val RESERVED =
        "FIELD idx=0 class=android.widget.EditText editable=1 clickable=1 reserved=password label=\"Secret\" hint=\"\" text=\"\" bounds=0,0,200,60"

    /** The scripted device behind the engine's DeviceBridge seam. */
    class FakeDevice : NovaAutoRun.DeviceBridge {
        @Volatile var foreground: String? = TARGET
        @Volatile var structured: String? = CLEAN
        @Volatile var flatText: String = ""
        /** When >= 0, flat() answers the captcha text for the
         *  first N calls and a clean screen afterwards (the human
         *  clearing the gate in the app, scenario C). */
        @Volatile var captchaForFirstFlatCalls: Int = -1
        val flatCalls = AtomicInteger(0)
        val invoked = CopyOnWriteArrayList<String>()
        @Volatile var onInvoke: ((NovaAutoRun.Action) -> Unit)? = null

        override fun invoke(action: NovaAutoRun.Action): String {
            invoked.add(action.tool)
            onInvoke?.invoke(action)
            return "OK: did ${action.tool}"
        }
        override fun structuredRaw(): String? = structured
        override fun flat(): String {
            val n = flatCalls.incrementAndGet()
            return if (captchaForFirstFlatCalls >= 0 && n <= captchaForFirstFlatCalls) {
                "Please complete the captcha — verify you are human"
            } else flatText
        }
        override fun pointIdentity(x: Int, y: Int): String? = "Save button"
        override fun peekClickText(label: String): String? = label
    }

    private fun journalHas(stage: String, needle: String): Boolean {
        val entries = NovaJournal.entries()
        for (i in 0 until entries.length()) {
            val e = entries.optJSONObject(i) ?: continue
            if (e.optString("stage") == stage && e.optString("text").contains(needle)) return true
        }
        return false
    }

    private fun actionsJson(vararg specs: Pair<String, String>): JSONArray {
        val arr = JSONArray()
        for ((tool, label) in specs) {
            arr.put(JSONObject().put("tool", tool).put("label", label))
        }
        return arr
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        NovaStore.init(dir)
        NovaGate.setMode("automation", "free")
        // AGENT PERMISSIONS (BUILD 73 (vc165) freeze, parent
        // sign-off SO-165-6): sections A + B drive
        // NovaAutoRun.executeAction / runBatch, whose choke
        // point raises the Background-jobs Edit ask on
        // Edit-class actions. This host scripts the asker in
        // the SO-165-5 form (the Vc86CredFixture pattern) so
        // the seam is answered by a scripted tap instead of
        // failing closed with nobody on this host to tap:
        // [grantAsks] starts at his No and is flipped to his
        // Yes for the flow legs sections A + B were written
        // against (the first grant flips Background jobs to
        // Edit, the seam's own rule — exactly as when the
        // owner taps Yes in production). The seam's denial
        // stays covered by vc86's C0 leg and the agent-perms
        // legs; section C's checkpoint legs ride NovaGate's
        // own road, a different seam, and stand untouched.
        var grantAsks = false
        NovaAgentPerms.asker = { grantAsks }

        val device = FakeDevice()
        NovaAutoRun.deviceBridge = device
        NovaAutoRun.foregroundPackageProvider = { device.foreground }

        // ---------- caller plumbing: scope spellings ----------
        check(
            "batchScopeFrom: targetApp is canonical",
            NovaChatDoors.batchScopeFrom(JSONObject().put("targetApp", TARGET)) == TARGET
        )
        check(
            "batchScopeFrom: appScope / target_app aliases read; blank = no lock",
            NovaChatDoors.batchScopeFrom(JSONObject().put("appScope", TARGET)) == TARGET &&
                NovaChatDoors.batchScopeFrom(JSONObject().put("target_app", TARGET)) == TARGET &&
                NovaChatDoors.batchScopeFrom(JSONObject().put("targetApp", "  ")) == null &&
                NovaChatDoors.batchScopeFrom(JSONObject()) == null
        )
        val oaBatch = NovaChatDoors.toolOaBatch()
        val oaProps = oaBatch.optJSONObject("function")?.optJSONObject("parameters")?.optJSONObject("properties")
        check(
            "toolOaBatch: phone_batch carries actions + the targetApp scope property",
            oaBatch.optJSONObject("function")?.optString("name") == "phone_batch" &&
                oaProps?.has("actions") == true && oaProps.has("targetApp")
        )
        val gBatch = NovaChatDoors.toolGBatch()
        check(
            "toolGBatch: phone_batch carries actions + the targetApp scope property",
            gBatch.optString("name") == "phone_batch" &&
                gBatch.optJSONObject("parameters")?.optJSONObject("properties")?.has("targetApp") == true
        )

        // ---------- A. THE GATE RUN ----------
        // SO-165-6: his Yes for the flow legs (A + B) — the
        // seam passes through and the batch road runs as
        // written, exactly as in production when he grants.
        grantAsks = true
        device.foreground = TARGET
        device.structured = CLEAN
        device.flatText = ""
        val lockedDuringRun = AtomicReference<Boolean?>(null)
        var invokeCount = 0
        device.onInvoke = { a ->
            invokeCount++
            if (invokeCount == 1) {
                lockedDuringRun.set(NovaAutoRun.currentRun()?.let { NovaAutoRun.isScopeLocked(it) })
            }
            if (a.tool == "readScreenStructured") {
                // THE DELIBERATE DEVIATION: the foreground leaves
                // the target app mid-run (the user / a notification
                // took over). The next action must be judged.
                device.foreground = OTHER
            }
        }
        val outA = NovaChatDoors.runAutomationBatch(
            actionsJson(
                "openApp" to "Target",
                "readScreenStructured" to "",
                "clickText" to "Save",
                "readScreen" to ""
            ),
            origin = "chat",
            appScope = TARGET
        )
        val runA = NovaAutoRun.run(outA.optString("runId"))
        check("A: the caller reports the batch stopped early (partial)", outA.optString("status") == "partial")
        check("A: the caller's result carries the scope", outA.optString("appScope") == TARGET)
        check("A: the run exists and is locked to the target app", runA != null && runA.appScope == TARGET)
        check(
            "A: in-scope actions passed, the deviation was refused, the last action never ran (3 records)",
            runA != null && runA.actions.size == 3 &&
                runA.actions[0].outcome == "PASS" && runA.actions[1].outcome == "PASS" &&
                runA.actions[2].outcome == "REFUSED"
        )
        check(
            "A: only the two in-scope actions were invoked on the device (the deviation never ran)",
            device.invoked.toList() == listOf("openApp", "readScreenStructured")
        )
        check("A: the lock was HELD while the run was live", lockedDuringRun.get() == true)
        check(
            "A: the run settled PARTIAL and the lock RELEASED at settle",
            runA != null && runA.state == NovaAutoRun.State.PARTIAL && runA.settledAt != 0L &&
                !NovaAutoRun.isScopeLocked(runA)
        )
        check(
            "A: a settled run judges in scope again (the lock is gone, not stuck)",
            runA != null && NovaAutoRun.judgeScope(runA) is NovaAutoRun.ScopeVerdict.InScope
        )
        check(
            "A: the lock was journalled at run-begin",
            journalHas("run-begin", "app-scope lock: $TARGET")
        )
        check(
            "A: the deviation was judged + journalled with its reason",
            journalHas("app-scope", "app-scope deviation: run is locked to '$TARGET' but the foreground app is '$OTHER'")
        )
        check(
            "A: the refused action was journalled at the scope gate",
            journalHas("app-scope", "action refused — app-scope deviation")
        )
        check("A: the settle was journalled", journalHas("run-settle", "settled partial"))
        device.onInvoke = null

        // ---------- B. CONSEQUENTIAL DEVIATION → CHECKPOINT ----------
        device.foreground = OTHER
        device.structured = RESERVED
        device.flatText = "Enter secret"
        val runB = NovaAutoRun.beginRun(origin = "batch", title = "Fixture B", appScope = TARGET)
        val verdictB = NovaAutoRun.judgeScope(runB)
        check(
            "B: a deviation onto a credential screen is judged a CONSEQUENTIAL deviation",
            verdictB is NovaAutoRun.ScopeVerdict.Deviation && verdictB.consequential
        )
        val invokedBeforeB = device.invoked.size
        val resultB = NovaAutoRun.runBatch(runB, listOf(NovaAutoRun.Action("openApp", "Target")))
        check(
            "B: the checkpoint resumed the run — the action ran and the batch finished done",
            resultB.optString("status") == "done" && device.invoked.size == invokedBeforeB + 1 &&
                runB.actions.size == 1 && runB.actions[0].outcome == "PASS"
        )
        check(
            "B: the checkpoint was journalled and the owner's answer resumed it",
            journalHas("checkpoint", "awaiting_human") && journalHas("checkpoint", "resumed by owner")
        )

        // ---------- C. TIMED RESUME (INV-338) ----------
        NovaGate.setMode("automation", "ask")
        device.foreground = TARGET
        device.structured = CLEAN
        device.flatText = "Welcome back"
        device.flatCalls.set(0)
        // The post-action read sees the captcha; the first parked
        // poll still sees it; after that the human has cleared it
        // in the app and the polls see a clean screen.
        device.captchaForFirstFlatCalls = 2
        val runC = NovaAutoRun.beginRun(origin = "batch", title = "Fixture C", appScope = TARGET)
        val recC = NovaAutoRun.executeAction(runC, NovaAutoRun.Action("readScreen"))
        device.captchaForFirstFlatCalls = -1
        check("C: the action itself passed before the checkpoint", recC.outcome == "PASS")
        check(
            "C: the checkpoint resumed on the timed success-signal (no gate answer was given)",
            journalHas("checkpoint", "checkpoint cleared by timed success-signal")
        )
        check(
            "C: the run is running again, not parked and not settled by the checkpoint",
            runC.state == NovaAutoRun.State.RUNNING && runC.settledAt == 0L
        )
        Thread.sleep(300) // let the withdrawn gate thread clean up
        check("C: the stale gate ask was withdrawn (no pending ask leaks)", NovaGate.pending.isEmpty())
        NovaAutoRun.settle(runC, NovaAutoRun.State.DONE, "fixture C end")
        NovaGate.setMode("automation", "free")

        // ---------- D. WHOLE-BATCH VALIDATION ----------
        val invokedBeforeD = device.invoked.size
        val outD = NovaChatDoors.runAutomationBatch(
            actionsJson("openApp" to "Target", "shell" to "ls"),
            origin = "chat",
            appScope = TARGET
        )
        check("D: a batch naming an exec-capable tool is refused whole", outD.optString("status") == "refused")
        check("D: nothing ran", device.invoked.size == invokedBeforeD)
        check("D: the refusal was journalled", journalHas("batch-refused", "shell"))

        // vc73 Amendment 12: section E (THE PC JOB SHAPE) is EXCISED —
        // it drove NovaPhoneJobs, the jobs-layer wrapper deleted with
        // the link/jobs world in vc73 (W1). The batch engine itself
        // (NovaPhoneBatch) is exercised live by sections A–D above;
        // nothing replaces the wrapper.

        // ---------- wiring sites (source, when the lane is passed) ----------
        if (args.size > 1) {
            val srcDir = File(args[1], "project/src/com/nova/agent")
            val doors = File(srcDir, "NovaChatDoors.kt").takeIf { it.exists() }?.readText(Charsets.UTF_8) ?: ""
            val jobs = File(srcDir, "NovaPhoneJobs.kt").takeIf { it.exists() }?.readText(Charsets.UTF_8) ?: ""
            check(
                "wiring: runAutomationBatch carries appScope into beginRun",
                doors.contains("appScope = scope") && doors.contains("fun batchScopeFrom")
            )
            check(
                // vc73 Amendment 12: NovaPhoneJobs is DELETED with the
                // jobs layer; the phone-batch kind now runs through the
                // chat door directly (NovaChatDoors -> NovaAutoRun.runBatch).
                "wiring (vc73): NovaPhoneJobs is gone and the batch door runs NovaAutoRun.runBatch directly",
                jobs.isEmpty() && doors.contains("NovaAutoRun.runBatch")
            )
        }

        NovaAutoRun.deviceBridge = null
        NovaAutoRun.foregroundPackageProvider = null

        if (failures == 0) {
            println("BATCH FIXTURE: ALL PASS")
        } else {
            println("BATCH FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
