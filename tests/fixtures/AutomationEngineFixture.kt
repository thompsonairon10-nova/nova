package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * AutomationEngineFixture — host proof for the AUTOMATION
 * ENGINE (restored 2026-11-29), in the lane's fixture style.
 *
 * The engine's pure core (validation, due math, event
 * matching, the chat grammar) is pinned directly; the run
 * roads are exercised END-TO-END against the REAL store in
 * a scratch dir and the REAL journal ring, with a recording
 * sink standing where the Android doors stand in production
 * (postAlert / startCronJob need a device — those two door
 * bodies are the device leg, named in the lane report):
 *
 *  1. validate — the closed vocabulary stands: unknown
 *     kinds refused; a spec naming a money-moving tool
 *     refused by name (money stays locked by construction);
 *     a direct-send action does not exist in the grammar.
 *  2. nextDueMs — every-interval anchoring; at-daily across
 *     the slot; at-once future/past.
 *  3. matches — job outcome + name filters, check-in,
 *     message word (case-insensitive); a time spec never
 *     matches an event.
 *  4. parseClock + the door grammar — every trigger and
 *     action shape, the colon-in-a-clock-time split, the
 *     management forms, and the negatives (plain chat is
 *     None; a claimed "automate …" that does not parse is
 *     Bad with its reason).
 *  5. END-TO-END — create through the door, a time trigger
 *     fires through runDue (sink receives the action, the
 *     journal ring carries the run, the spec's bookkeeping
 *     moves, no immediate refire, the next interval fires);
 *     job / message / check-in events fire through runEvent;
 *     a proposal proposes and does NOT send; stop stands
 *     the automation down; the list shows it all; a run
 *     cascade is held at the chain cap and journalled.
 *  6. source pins — the wiring seats: NovaCron.finishRun,
 *     NovaPresence's fire, NovaChat's door dispatch and
 *     appendMessage hook, the manifest receiver, the
 *     receiver file, the reset key.
 *
 * Args: [0] scratch dir, [1] tree root.
 */
object AutomationEngineFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, ok: Boolean, detail: Any? = "") {
        if (ok) { passes++; println("PASS $name") }
        else { failures++; println("FAIL $name $detail") }
    }

    private fun finish() {
        println("AUTOMATION-ENGINE: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    private fun readOrEmpty(f: File): String =
        if (f.isFile) f.readText() else ""

    /** The recording sink: where the Android doors stand in
     *  production. Its outcome words mirror DoorSink's. It
     *  has no send method — a proposal can only propose. */
    class RecordingSink : NovaAutomation.Sink {
        val calls = mutableListOf<String>()
        var onNotify: (() -> Unit)? = null
        override fun notify(spec: JSONObject, text: String): String {
            calls.add("notify:$text")
            onNotify?.invoke()
            return "notified you"
        }
        override fun chatNote(spec: JSONObject, text: String): String {
            calls.add("chat-note:$text")
            return "noted in chat"
        }
        override fun runJob(spec: JSONObject, jobName: String): String {
            calls.add("run-job:$jobName")
            return "ran job “$jobName”"
        }
        override fun propose(spec: JSONObject, person: String, text: String): String {
            calls.add("propose:$person:$text")
            return "proposed in chat — not sent"
        }
    }

    private fun spec(trigger: JSONObject, action: JSONObject): JSONObject =
        JSONObject().put("trigger", trigger).put("action", action).put("enabled", true)

    private fun journalHas(stage: String, needle: String): Boolean {
        val arr = NovaJournal.entries()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            if (o.optString("kind") == "automation" && o.optString("stage") == stage &&
                o.optString("text").contains(needle)
            ) return true
        }
        return false
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val scratch = File(args[0])
        val tree = File(args[1])
        val minMs = 60_000L
        val hourMs = 60L * minMs
        val dayMs = 24L * hourMs
        val dayStart = 1_763_769_600_000L // an arbitrary midnight epoch

        // ---- 1. validate: the closed vocabulary + money lock ----
        val good = spec(
            JSONObject().put("kind", "time").put("mode", "every").put("everyMs", 30 * minMs),
            JSONObject().put("kind", "notify").put("text", "stretch")
        )
        check("validate-good", NovaAutomation.validate(good) == null, NovaAutomation.validate(good))
        val badAction = spec(
            JSONObject().put("kind", "time").put("mode", "every").put("everyMs", 30 * minMs),
            JSONObject().put("kind", "send-message").put("text", "hi")
        )
        check("validate-unknown-action-refused", NovaAutomation.validate(badAction) != null)
        val money = spec(
            JSONObject().put("kind", "time").put("mode", "every").put("everyMs", 30 * minMs),
            JSONObject().put("kind", "notify").put("text", "run transfer_money now")
        )
        val moneyRefusal = NovaAutomation.validate(money)
        check("validate-money-refused", moneyRefusal != null && moneyRefusal.contains("money"), moneyRefusal)
        val moneyJob = spec(
            JSONObject().put("kind", "checkin"),
            JSONObject().put("kind", "run-job").put("jobName", "send_money")
        )
        check("validate-money-job-refused", NovaAutomation.validate(moneyJob) != null)
        val badTrigger = spec(
            JSONObject().put("kind", "moon-phase"),
            JSONObject().put("kind", "log").put("text", "x")
        )
        check("validate-unknown-trigger-refused", NovaAutomation.validate(badTrigger) != null)
        val tooFast = spec(
            JSONObject().put("kind", "time").put("mode", "every").put("everyMs", 30_000L),
            JSONObject().put("kind", "log").put("text", "x")
        )
        check("validate-too-fast-refused", NovaAutomation.validate(tooFast) != null)

        // ---- 2. nextDueMs ----
        val every30 = spec(
            JSONObject().put("kind", "time").put("mode", "every").put("everyMs", 30 * minMs).put("anchorTs", dayStart),
            JSONObject().put("kind", "log").put("text", "x")
        )
        check("due-every-first", NovaAutomation.nextDueMs(every30, dayStart, dayStart) == dayStart + 30 * minMs)
        check("due-every-next", NovaAutomation.nextDueMs(every30, dayStart + 30 * minMs, dayStart) == dayStart + 60 * minMs)
        check("due-every-mid", NovaAutomation.nextDueMs(every30, dayStart + 44 * minMs, dayStart) == dayStart + 60 * minMs)
        val daily7 = spec(
            JSONObject().put("kind", "time").put("mode", "at").put("minuteOfDay", 420).put("daily", true),
            JSONObject().put("kind", "log").put("text", "x")
        )
        check("due-daily-before", NovaAutomation.nextDueMs(daily7, dayStart + 6 * hourMs, dayStart) == dayStart + 7 * hourMs)
        check("due-daily-after", NovaAutomation.nextDueMs(daily7, dayStart + 8 * hourMs, dayStart) == dayStart + dayMs + 7 * hourMs)
        val once = spec(
            JSONObject().put("kind", "time").put("mode", "at").put("minuteOfDay", 420).put("daily", false).put("atMs", dayStart + 7 * hourMs),
            JSONObject().put("kind", "log").put("text", "x")
        )
        check("due-once-future", NovaAutomation.nextDueMs(once, dayStart, dayStart) == dayStart + 7 * hourMs)
        check("due-once-past", NovaAutomation.nextDueMs(once, dayStart + 8 * hourMs, dayStart) == 0L)
        check("due-event-trigger-none", NovaAutomation.nextDueMs(
            spec(JSONObject().put("kind", "checkin"), JSONObject().put("kind", "log").put("text", "x")),
            dayStart, dayStart
        ) == 0L)

        // ---- 3. matches ----
        val jobFailed = spec(
            JSONObject().put("kind", "job").put("outcome", "failed").put("jobName", "Nightly"),
            JSONObject().put("kind", "log").put("text", "x")
        )
        check("match-job-failed", NovaAutomation.matches(jobFailed, NovaAutomation.Event("job", "job failed", jobName = "Nightly", jobOk = false)))
        check("match-job-name-case", NovaAutomation.matches(jobFailed, NovaAutomation.Event("job", "job failed", jobName = "nightly", jobOk = false)))
        check("match-job-finished-no", !NovaAutomation.matches(jobFailed, NovaAutomation.Event("job", "job finished", jobName = "Nightly", jobOk = true)))
        check("match-job-other-name-no", !NovaAutomation.matches(jobFailed, NovaAutomation.Event("job", "job failed", jobName = "Other", jobOk = false)))
        val msgSpec = spec(
            JSONObject().put("kind", "message").put("contains", "deploy"),
            JSONObject().put("kind", "log").put("text", "x")
        )
        check("match-message-word", NovaAutomation.matches(msgSpec, NovaAutomation.Event("message", "landing", messageText = "please Deploy now")))
        check("match-message-absent-no", !NovaAutomation.matches(msgSpec, NovaAutomation.Event("message", "landing", messageText = "hello")))
        check("match-checkin", NovaAutomation.matches(
            spec(JSONObject().put("kind", "checkin"), JSONObject().put("kind", "log").put("text", "x")),
            NovaAutomation.Event("checkin", "check-in")
        ))
        check("match-time-never-event", !NovaAutomation.matches(every30, NovaAutomation.Event("checkin", "check-in")))

        // ---- 4. parseClock + the door grammar ----
        check("clock-7", NovaAutomationParse.parseClock("7") == 420)
        check("clock-730pm", NovaAutomationParse.parseClock("7:30 pm") == 1170)
        check("clock-1900", NovaAutomationParse.parseClock("19:00") == 1140)
        check("clock-12am", NovaAutomationParse.parseClock("12am") == 0)
        check("clock-12pm", NovaAutomationParse.parseClock("12pm") == 720)
        check("clock-bad", NovaAutomationParse.parseClock("25:00") == -1)

        fun created(r: NovaAutomationParse.Result): JSONObject? =
            (r as? NovaAutomationParse.Result.Create)?.spec

        val p1 = created(NovaAutomationParse.parse("automate every 30 minutes: notify me stretch"))
        check("parse-every-notify", p1 != null &&
            p1.getJSONObject("trigger").optLong("everyMs") == 30 * minMs &&
            p1.getJSONObject("action").optString("kind") == "notify" &&
            p1.getJSONObject("action").optString("text") == "stretch", p1)
        val p2 = created(NovaAutomationParse.parse("automate every day at 7:00: note check the jobs"))
        check("parse-daily-clock-colon", p2 != null &&
            p2.getJSONObject("trigger").optInt("minuteOfDay") == 420 &&
            p2.getJSONObject("trigger").optBoolean("daily"), p2)
        val p3 = created(NovaAutomationParse.parse("automate at 7:00: notify me wake up"))
        check("parse-once", p3 != null &&
            p3.getJSONObject("trigger").optInt("minuteOfDay") == 420 &&
            !p3.getJSONObject("trigger").optBoolean("daily"), p3)
        val p4 = created(NovaAutomationParse.parse("automate when a job fails: notify me a job failed"))
        check("parse-job-any-failed", p4 != null &&
            p4.getJSONObject("trigger").optString("outcome") == "failed" &&
            p4.getJSONObject("trigger").optString("jobName").isEmpty(), p4)
        val p5 = created(NovaAutomationParse.parse("automate when job Nightly fails: run job Cleanup"))
        check("parse-job-named", p5 != null &&
            p5.getJSONObject("trigger").optString("jobName") == "nightly" &&
            p5.getJSONObject("action").optString("kind") == "run-job" &&
            p5.getJSONObject("action").optString("jobName") == "Cleanup", p5)
        val p6 = created(NovaAutomationParse.parse("automate when she checks in: log she checked in"))
        check("parse-checkin-log", p6 != null &&
            p6.getJSONObject("trigger").optString("kind") == "checkin" &&
            p6.getJSONObject("action").optString("kind") == "log", p6)
        val p7 = created(NovaAutomationParse.parse("automate when I say deploy: note deploying"))
        check("parse-message-word", p7 != null &&
            p7.getJSONObject("trigger").optString("kind") == "message" &&
            p7.getJSONObject("trigger").optString("contains") == "deploy", p7)
        val p8 = created(NovaAutomationParse.parse("automate every 30 minutes: message Wife: call me"))
        check("parse-propose", p8 != null &&
            p8.getJSONObject("action").optString("kind") == "propose-message" &&
            p8.getJSONObject("action").optString("person") == "Wife" &&
            p8.getJSONObject("action").optString("text") == "call me", p8)
        check("parse-send-money-bad", NovaAutomationParse.parse("automate every 30 minutes: send money to him") is NovaAutomationParse.Result.Bad)
        check("parse-unknown-trigger-bad", NovaAutomationParse.parse("automate whenever: notify me x") is NovaAutomationParse.Result.Bad)
        check("parse-no-split-bad", NovaAutomationParse.parse("automate every 30 minutes notify me x") is NovaAutomationParse.Result.Bad)
        check("parse-plain-none", NovaAutomationParse.parse("hello there") is NovaAutomationParse.Result.None)
        check("parse-jobs-none", NovaAutomationParse.parse("what jobs do you have") is NovaAutomationParse.Result.None)
        check("parse-list", NovaAutomationParse.parse("automations") is NovaAutomationParse.Result.ListAsk)
        check("parse-list-ask", NovaAutomationParse.parse("what automations do you have") is NovaAutomationParse.Result.ListAsk)
        val named = NovaAutomationParse.parse("stop automation stretch")
        check("parse-stop-named", named is NovaAutomationParse.Result.Named && named.verb == "stop" && named.fragment == "stretch", named)
        val namedDel = NovaAutomationParse.parse("delete automation foo")
        check("parse-delete-named", namedDel is NovaAutomationParse.Result.Named && namedDel.verb == "delete", namedDel)

        // ---- 5. END-TO-END on the real store + journal ----
        NovaStore.init(scratch)
        check("e2e-store-loaded", NovaStore.isLoaded())
        val sink = RecordingSink()
        val t0 = System.currentTimeMillis()

        val setReply = NovaAutomationDoor.tryHandle(null, "main", "automate every 30 minutes: notify me stretch")
        check("e2e-create-reply", setReply != null && setReply.startsWith("Set:"), setReply)
        check("e2e-created-journalled", journalHas("created", "stretch"))
        check("e2e-one-automation", NovaAutomation.automations().length() == 1)

        val first = NovaAutomation.runDue(t0 + 31 * minMs, sink)
        check("e2e-time-fired", first.size == 1 && sink.calls == listOf("notify:stretch"), sink.calls)
        check("e2e-run-journalled", journalHas("run", "stretch"))
        val stored = NovaAutomation.automations().optJSONObject(0)
        check("e2e-bookkeeping", stored != null && stored.optInt("runCount") == 1 && stored.optLong("lastFiredTs") == t0 + 31 * minMs, stored)
        val refire = NovaAutomation.runDue(t0 + 31 * minMs, sink)
        check("e2e-no-refire", refire.isEmpty() && sink.calls.size == 1, sink.calls)
        val second = NovaAutomation.runDue(t0 + 61 * minMs, sink)
        check("e2e-next-interval-fires", second.size == 1 && sink.calls.size == 2, sink.calls)

        // Job outcome road.
        val jobSpec = spec(
            JSONObject().put("kind", "job").put("outcome", "failed").put("jobName", "Nightly"),
            JSONObject().put("kind", "chat-note").put("text", "nightly failed")
        )
        check("e2e-job-create", NovaAutomation.createAutomation(jobSpec) == null)
        val jobFire = NovaAutomation.runEvent(
            NovaAutomation.Event("job", "job “Nightly” failed", jobName = "Nightly", jobOk = false), sink, t0 + 62 * minMs
        )
        check("e2e-job-fired", jobFire.size == 1 && sink.calls.last() == "chat-note:nightly failed", sink.calls)
        val jobNoFire = NovaAutomation.runEvent(
            NovaAutomation.Event("job", "job “Nightly” finished", jobName = "Nightly", jobOk = true), sink, t0 + 63 * minMs
        )
        check("e2e-job-finished-no-fire", jobNoFire.isEmpty())

        // Message road.
        val msgSpec2 = spec(
            JSONObject().put("kind", "message").put("contains", "deploy"),
            JSONObject().put("kind", "log").put("text", "deploy seen")
        )
        check("e2e-msg-create", NovaAutomation.createAutomation(msgSpec2) == null)
        val msgFire = NovaAutomation.runEvent(
            NovaAutomation.Event("message", "a message landing", messageText = "please Deploy now"), sink, t0 + 64 * minMs
        )
        check("e2e-msg-fired-logged", msgFire.size == 1 && msgFire[0].outcome == "logged", msgFire)

        // Check-in road + the proposal that never sends.
        val proposeSpec = spec(
            JSONObject().put("kind", "checkin"),
            JSONObject().put("kind", "propose-message").put("person", "Wife").put("text", "call me")
        )
        check("e2e-propose-create", NovaAutomation.createAutomation(proposeSpec) == null)
        val callsBefore = sink.calls.size
        val propFire = NovaAutomation.runEvent(NovaAutomation.Event("checkin", "her check-in"), sink, t0 + 65 * minMs)
        check("e2e-propose-fired", propFire.size == 1 && sink.calls.size == callsBefore + 1 &&
            sink.calls.last() == "propose:Wife:call me", sink.calls)
        check("e2e-propose-not-sent", propFire[0].outcome.contains("not sent"), propFire)
        check("e2e-propose-journalled", journalHas("run", "not sent"))

        // Stop stands it down; the list shows the whole board.
        val stopReply = NovaAutomationDoor.tryHandle(null, "main", "stop automation stretch")
        check("e2e-stop-reply", stopReply != null && stopReply.startsWith("Stopped"), stopReply)
        val afterStop = NovaAutomation.runDue(t0 + 91 * minMs, sink)
        check("e2e-stopped-no-fire", afterStop.isEmpty(), afterStop)
        check("e2e-stop-journalled", journalHas("stopped", "stretch"))
        val list = NovaAutomationDoor.listText()
        check("e2e-list-shows-all", list.contains("Your automations (4)") && list.contains("OFF") && list.contains("stretch"), list)

        // Delete removes it from the registry; the journal keeps the run.
        val delReply = NovaAutomationDoor.tryHandle(null, "main", "delete automation stretch")
        check("e2e-delete-reply", delReply != null && delReply.startsWith("Deleted"), delReply)
        check("e2e-delete-count", NovaAutomation.automations().length() == 3)
        check("e2e-delete-journalled", journalHas("deleted", "stretch"))

        // The chain cap: a notify whose sink re-fires the
        // same event cascades — runs stop at the cap and the
        // held run is journalled.
        val cascadeSpec = spec(
            JSONObject().put("kind", "checkin"),
            JSONObject().put("kind", "notify").put("text", "ping")
        )
        check("e2e-cascade-create", NovaAutomation.createAutomation(cascadeSpec) == null)
        val cascadeSink = RecordingSink()
        var cascades = 0
        cascadeSink.onNotify = {
            cascades++
            if (cascades < 10) {
                NovaAutomation.runEvent(NovaAutomation.Event("checkin", "her check-in"), cascadeSink, System.currentTimeMillis())
            }
        }
        NovaAutomation.runEvent(NovaAutomation.Event("checkin", "her check-in"), cascadeSink, System.currentTimeMillis())
        val pingCount = cascadeSink.calls.count { it == "notify:ping" }
        check("e2e-chain-capped", pingCount == NovaAutomation.MAX_CHAIN_DEPTH, pingCount)
        check("e2e-chain-held-journalled", journalHas("chain-held", "ping"))

        // ---- 6. source pins: the wiring seats ----
        val src = File(tree, "project/src/com/nova/agent")
        check("pin-cron-finishrun", readOrEmpty(File(src, "NovaCron.kt")).contains("NovaAutomation.onJobOutcome"))
        check("pin-presence-fire", readOrEmpty(File(src, "NovaPresence.kt")).contains("NovaAutomation.onCheckInFired"))
        val chatSrc = readOrEmpty(File(src, "NovaChat.kt"))
        check("pin-chat-door", chatSrc.contains("NovaAutomationDoor.tryHandle"))
        check("pin-chat-landing", chatSrc.contains("NovaAutomation.onMessageLanded"))
        check("pin-reset-key", readOrEmpty(File(src, "NovaSystemReset.kt")).contains("\"automations\""))
        check("pin-receiver-file", File(src, "NovaAutomationReceiver.java").isFile)
        check("pin-manifest", readOrEmpty(File(tree, "project/AndroidManifest.xml")).contains(".NovaAutomationReceiver"))

        finish()
    }
}
