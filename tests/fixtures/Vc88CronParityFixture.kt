package com.nova.agent

import java.io.File

/**
 * vc88 cron-parity fixture — CHANGE 7 (owner order
 * 2026-11-18 13:55 EST): "make cron job use my whole phone."
 * A fired cron job runs as ONE ordinary turn through the one
 * door (NovaChat.sendUser), so its offered tool surface IS
 * the live turn's — there is no second, smaller cron surface
 * to drift. Pinned structurally: the brain layer
 * (NovaBrains) contains no cron reference at all, so no
 * origin-based tool reduction exists; the turn path requests
 * tools unconditionally; the runner enters through sendUser
 * and nowhere else.
 *
 * THE NAMED CASES (owner, 2026-11-18 13:56–13:57 EST) — the
 * fence keeps this list as the record of PROVEN cron phone
 * powers (a proof record, not a restriction; the whole-phone
 * grant stands and further cases join as they're proven):
 *  (1) ALERT — the job posts its alert through the
 *      not-in-app gate (NovaCron's delivery path; audited in
 *      the vc88 relays pass).
 *  (2) ALARM — an alarm-shaped job ask routes to the Clock-
 *      alarm action: the automation allowlist carries
 *      setAlarm, the engine invokes the bridge's
 *      ACTION_SET_ALARM (a real ringing alarm in the Clock
 *      app) — pinned here, and pinned DISTINCT from the
 *      notification-alert path (NovaCronReceiver carries no
 *      ACTION_SET_ALARM).
 *  (3) MESSAGE — a message he authored in the job sends at
 *      fire time: NovaGate's owner-authored scope stands for
 *      the run (his authorship is the authorization, no fresh
 *      ask), pinned at the pure seam's table + the runner's
 *      begin/end wrap. The scope supersedes only the ASK,
 *      only for callsTexts/messages, only during the run —
 *      a standing 'never' still denies, GUARD hooks still
 *      run upstream, and a live turn never has the scope.
 *  (4) CALL — a call he specified in the job is placed the
 *      same way (call_phone 'place' → the bridge's
 *      ACTION_CALL), under the same authored scope. What the
 *      placed call can do once connected is a fence-named
 *      limit, not a pin: the shipped path places and can end
 *      a carrier call; it carries no in-call audio.
 *
 * Steering record: an enumerated-list reading of Change 7
 * was issued and RETRACTED by the parent on 2026-11-18
 * 13:59 EST (it was the owner's question, not his order);
 * Change 7 stands as ordered at 13:55 EST. This fixture
 * pins the order as it stands.
 *
 * Usage: Vc88CronParityFixture <tempdir> <lane-root>
 */
object Vc88CronParityFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        fun src(rel: String) = File(tree, rel).readText()
        val workService = src("project/src/com/nova/agent/NovaWorkService.java")
        val brains = src("project/src/com/nova/agent/NovaBrains.kt")
        val chat = src("project/src/com/nova/agent/NovaChat.kt")
        val autoRun = src("project/src/com/nova/agent/NovaAutoRun.kt")
        val bridge = src("project/src/com/nova/agent/NovaBridge.java")
        val cronReceiver = src("project/src/com/nova/agent/NovaCronReceiver.java")
        val gate = src("project/src/com/nova/agent/NovaGate.kt")
        val doors = src("project/src/com/nova/agent/NovaChatDoors.kt")

        // ---------- parity: one door, one surface ----------
        // vc111 re-pin 2026-11-20: machine sends moved to the queued door — the cron runner enters through NovaChat.sendUserQueued (shipped NovaWorkService.java:590; sendUser( occurs 0x there).
        check(
            "vc88 parity: the cron runner enters through the ONE door — NovaChat.sendUserQueued — the machine-send entry a scheduled job takes",
            workService.contains("NovaChat.INSTANCE.sendUserQueued(runText")
        )
        check(
            "vc88 parity: the brain layer cannot tell a cron turn from a live one — NovaBrains contains no cron reference, so no origin-based tool reduction exists",
            !brains.lowercase().contains("cron")
        )
        check(
            "vc88 parity: every provider leg builds its tools from the same withTools flag and the same tool builders (batch/sms/call_phone among them) — no leg carries a cron variant",
            brains.contains("NovaChatDoors.toolOaBatch()") && brains.contains("NovaChatDoors.toolGBatch()") &&
                brains.contains("NovaPhoneTools.toolOaSms()") && brains.contains("NovaPhoneTools.toolOaCallPhone()") &&
                chat.contains("withTools = true")
        )
        check(
            "vc88 parity: the hands surface a cron turn reaches is the live one — the automation allowlist carries the full shipped vocabulary",
            NovaAutoRun.ALLOWLIST.containsAll(
                listOf(
                    "tap", "swipe", "clickText", "readScreen", "readScreenStructured",
                    "typeText", "takeScreenshot", "openApp", "home", "back", "recents",
                    "notifications", "flashlight", "getLocation", "setVolume",
                    "setBrightness", "vibrate", "listContacts", "findContact"
                )
            )
        )

        // ---------- named case 2: the alarm ----------
        check(
            "vc88 alarm: setAlarm is on the automation allowlist (the cron turn's hands can reach it)",
            NovaAutoRun.ALLOWLIST.contains("setAlarm")
        )
        check(
            "vc88 alarm: the engine invokes the bridge's Clock-alarm action for a setAlarm action, with an honest refusal on a missing/invalid time",
            autoRun.contains("\"setAlarm\" ->") && autoRun.contains("b.setAlarm(hour, minute, a.label)") &&
                autoRun.contains("BLOCKED: setAlarm needs the alarm time")
        )
        check(
            "vc88 alarm: the bridge action is the system's ACTION_SET_ALARM with SKIP_UI — a real ringing alarm owned by the Clock app",
            bridge.contains("AlarmClock.ACTION_SET_ALARM") && bridge.contains("AlarmClock.EXTRA_SKIP_UI")
        )
        check(
            "vc88 alarm: the routing is DISTINCT from the notification-alert path — the cron alert poster carries no alarm action",
            !cronReceiver.contains("ACTION_SET_ALARM")
        )
        check(
            "vc88 alarm: the model is told — the shared batch description names setAlarm and says a real Clock alarm, never a notification substitute (both brain legs share BATCH_DESC)",
            doors.contains("setAlarm") && doors.contains("sets a REAL ringing alarm in the phone's Clock app")
        )

        // ---------- named cases 3 + 4: authored message / call ----------
        check(
            "vc88 authored scope (seam table): an active authored run supersedes the ASK for callsTexts and messages only",
            NovaGate.authoredScopeAllows("callsTexts", "ask", jobRunActive = true) &&
                NovaGate.authoredScopeAllows("messages", "ask", jobRunActive = true) &&
                !NovaGate.authoredScopeAllows("automation", "ask", jobRunActive = true) &&
                !NovaGate.authoredScopeAllows("installs", "ask", jobRunActive = true)
        )
        check(
            "vc88 authored scope (bounds): a standing 'never' still denies, purchases' 'always' is untouched, and no scope exists outside a run (a live turn always asks as before)",
            !NovaGate.authoredScopeAllows("callsTexts", "never", jobRunActive = true) &&
                !NovaGate.authoredScopeAllows("messages", "always", jobRunActive = true) &&
                !NovaGate.authoredScopeAllows("callsTexts", "ask", jobRunActive = false) &&
                !NovaGate.authoredScopeAllows("messages", "ask", jobRunActive = false)
        )
        check(
            "vc88 authored scope (wiring): awaitApproval consults the seam before parking an ask",
            gate.contains("authoredScopeAllows(cap, m, authoredJobRunId != null)")
        )
        val runRegion = workService.substringAfter("private void runCronJob").substringBefore("private static String lastNovaText")
        // vc111 re-pin 2026-11-20: the runner's send inside the authored-scope wrap is the queued door (sendUserQueued), same begin < send < end order.
        check(
            "vc88 authored scope (runner): the scope opens before the turn's sendUserQueued and closes after it — begin < send < end inside runCronJob",
            runRegion.indexOf("beginAuthoredJobRun") >= 0 &&
                runRegion.indexOf("beginAuthoredJobRun") < runRegion.indexOf("sendUserQueued(") &&
                runRegion.indexOf("endAuthoredJobRun") > runRegion.indexOf("sendUserQueued(")
        )
        check(
            "vc88 call: the placed call goes through the bridge's ACTION_CALL — a real carrier call placed by her hands",
            bridge.contains("Intent.ACTION_CALL")
        )

        if (failures > 0) {
            println("VC88-CRON-PARITY: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC88-CRON-PARITY: ALL PASS")
    }
}
