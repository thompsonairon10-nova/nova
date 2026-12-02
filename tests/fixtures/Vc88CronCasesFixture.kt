package com.nova.agent

import java.io.File

/**
 * vc88 Change 7 fixture — the NAMED CASES of cron phone
 * powers, as a PROOF RECORD (owner orders 2026-11-18
 * 13:55–14:01 EST; the 13:59 EST clarification governs the
 * framing: the list records PROVEN powers — change 7's
 * whole-phone grant stands and further cases join as
 * they're proven; the list is not a restriction).
 *
 * A fired cron job runs as an ordinary turn through the one
 * door (NovaWorkService → NovaChat.sendUser, withTools), so
 * its powers are the live turn's powers. Each case below
 * pins its routing on the shipped mechanisms. Two cases are
 * pinned as NAMED LIMITS instead — the honest step that
 * does not exist in the shipped tree, asserted absent so
 * the limit can never silently turn into a claim:
 *  (9) speak aloud — TTS lives only inside NovaCall's
 *      in-chat call surface; no turn-reachable speak entry.
 *  (13) phone self-check — no battery-level read exists
 *      anywhere in the tree.
 * And case (4) carries its named bound: the placed call is
 * a real carrier call (ACTION_CALL); no in-call audio path
 * ships, so she places/ends it but cannot speak on it.
 *
 * Usage: Vc88CronCasesFixture <tempdir> <lane-root>
 */
object Vc88CronCasesFixture {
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
        val dir = File(args[0])
        val tree = File(args[1])
        fun src(rel: String) = File(tree, rel).readText()
        val workService = src("project/src/com/nova/agent/NovaWorkService.java")
        val autoRun = src("project/src/com/nova/agent/NovaAutoRun.kt")
        val chat = src("project/src/com/nova/agent/NovaChat.kt")
        val doors = src("project/src/com/nova/agent/NovaChatDoors.kt")
        val phoneTools = src("project/src/com/nova/agent/NovaPhoneTools.kt")
        val bridge = src("project/src/com/nova/agent/NovaBridge.java")

        // The run path every case rides: the one door, plus
        // the authored-scope wrap (his authorship is the
        // authorization for cases 3 + 4 under Ask).
        // vc111 re-pin 2026-11-20: the cron run's door is the queued machine-send door with its shipped arguments (NovaWorkService.java:590 — sendUserQueued(runText, true)).
        check(
            "vc88 cases: a cron run enters through the one door (sendUserQueued) inside the authored-scope wrap",
            workService.contains("NovaGate.INSTANCE.beginAuthoredJobRun(jobId)") &&
                workService.contains("NovaChat.INSTANCE.sendUserQueued(runText, true)") &&
                workService.contains("NovaGate.INSTANCE.endAuthoredJobRun(jobId)")
        )

        // (1) Post its alert — the gated shade post.
        check(
            "vc88 case 1 (alert): the alert gate seam posts only when he is out of the app AND notifications are on",
            NovaCronReceiver.alertShouldPost(false, true) &&
                !NovaCronReceiver.alertShouldPost(true, true) &&
                !NovaCronReceiver.alertShouldPost(false, false)
        )

        // (2) Set a real Clock alarm — the batch verb routes
        // to the bridge's ACTION_SET_ALARM leg, distinct from
        // the notification-alert path.
        check(
            "vc88 case 2 (alarm): setAlarm is on the automation allowlist and routes to the bridge alarm leg",
            "setAlarm" in NovaAutoRun.ALLOWLIST && autoRun.contains("b.setAlarm(hour, minute, a.label)")
        )

        // (3) Send a message he authored in the job.
        check(
            "vc88 case 3 (authored message): under Ask, an authored job's message proceeds on his authorship alone",
            NovaGate.authoredScopeAllows("messages", "ask", true) &&
                !NovaGate.authoredScopeAllows("messages", "ask", false)
        )
        check(
            "vc88 case 3 bounds: Never still denies, and the scope never covers purchases",
            !NovaGate.authoredScopeAllows("messages", "never", true) &&
                !NovaGate.authoredScopeAllows("purchases", "ask", true)
        )

        // (4) Place a call he specified in the job.
        check(
            "vc88 case 4 (specified call): the authored scope covers callsTexts, and the bridge places a REAL carrier call (ACTION_CALL)",
            NovaGate.authoredScopeAllows("callsTexts", "ask", true) &&
                bridge.contains("Intent.ACTION_CALL")
        )

        // (5) Set a timer.
        check(
            "vc88 case 5 (timer): setTimer is allowlisted and routes to the bridge timer leg",
            "setTimer" in NovaAutoRun.ALLOWLIST && autoRun.contains("b.setTimer(seconds, a.label)")
        )

        // (6) Toggle Wi-Fi / Bluetooth / Do Not Disturb.
        check(
            "vc88 case 6 (toggles): the phone_settings tool a cron turn offers covers wifi, bluetooth and dnd",
            phoneTools.contains("\"wifi\"") && phoneTools.contains("\"bluetooth\"") &&
                phoneTools.contains("\"dnd\"") && phoneTools.contains("TOGGLE_KINDS")
        )

        // (7) Lock the phone.
        check(
            "vc88 case 7 (lock): lockScreen is allowlisted and routes to the bridge lock leg",
            "lockScreen" in NovaAutoRun.ALLOWLIST && autoRun.contains("\"lockScreen\" -> b.lockScreen()")
        )

        // (8) Open an app at a set time.
        check(
            "vc88 case 8 (open app): openApp is on the automation allowlist",
            "openApp" in NovaAutoRun.ALLOWLIST
        )

        // (9) Speak a reminder aloud.
        // vc90 correction, pre-freeze (owner order 2026-11-18 20:45 EST,
        // Change 3a): the TTS engine this case named as living inside
        // NovaCall was REMOVED with the in-chat voice call, and this
        // case stood as a NAMED LIMIT (no speak tool, no engine).
        // vc92 CORRECTION, pre-freeze (Lane F, audit P-10, owner order
        // 2026-11-19 "fix everything"): the limit is LIFTED — a
        // standalone speech engine ships (NovaSpeech, the phone's own
        // text-to-speech; the call stays removed) and a speak tool is
        // offered on the brain routes and dispatched in NovaChat, so
        // a cron turn can call it like any other turn. The pin now
        // asserts the capability's presence, in the same seat.
        // BUILD 93 RE-PIN (2026-11-27): the capability STANDS, its
        // engine changes — the voice strip deletes NovaSpeech (the
        // phone engine voice) entire, and the speak tool is
        // re-declared in NovaVoiceStack (NovaVoiceStack.toolOaSpeak)
        // and dispatched in NovaChat through NovaVoiceStack.speak —
        // ElevenLabs only, served from her Linux. A cron turn can
        // still speak a reminder aloud like any other turn; what it
        // can never do is fall back to a phone speech engine, because
        // none ships. Build 93 / the voice strip is the authority
        // for this re-pin.
        check(
            "vc88 case 9 (speak aloud) BUILD 93 FORM: the speak tool is offered from NovaVoiceStack and dispatched in NovaChat through NovaVoiceStack.speak (ElevenLabs via her Linux), and NO phone speech engine ships — NovaSpeech.kt is gone",
            src("project/src/com/nova/agent/NovaBrains.kt").contains("NovaVoiceStack.toolOaSpeak()") && chat.contains("\"speak\" -> {") &&
                chat.contains("NovaVoiceStack.speak(") &&
                !File(tree, "project/src/com/nova/agent/NovaSpeech.kt").exists()
        )

        // (10) Send his location to a person named in the job
        // (composition: getLocation + the authored send).
        check(
            "vc88 case 10 (location send): getLocation is allowlisted and the authored message scope carries the send",
            "getLocation" in NovaAutoRun.ALLOWLIST &&
                NovaGate.authoredScopeAllows("messages", "ask", true)
        )

        // (11) Morning brief — vc133 CORRECTION, pre-freeze
        // (2026-11-20, vc133 charter: the briefing is removed
        // entire): this case INVERTS. The check stood as the
        // door's presence in the turn path; it now asserts
        // ABSENCE — the briefing door is gone from the turn
        // path a cron run takes, so a cron turn composes no
        // day briefing.
        check(
            "vc88 case 11 (morning brief) REMOVED (vc133): the briefing door is gone from the turn path a cron run takes — no NovaBriefingDoor call and no NovaBriefing reference in NovaChat",
            !chat.contains("NovaBriefingDoor.maybeShowBriefing()") && !chat.contains("NovaBriefing")
        )

        // (12) Watch-and-report-only-on-change.
        check(
            "vc88 case 12 (watch): watch-shaped asks are recognised",
            NovaCron.isWatchTask("Check the delivery, only tell me if it changes") &&
                NovaCron.isWatchTask("watch the inbox for replies") &&
                !NovaCron.isWatchTask("Check the delivery every morning")
        )
        check(
            "vc88 case 12 (watch): an unchanged report is recognised (verbatim repeat or the agreed 'No change' opening); a changed one is not",
            NovaCron.isUnchangedAnswer("Price is 42", "Price is 42") &&
                NovaCron.isUnchangedAnswer("anything", "No change since yesterday") &&
                !NovaCron.isUnchangedAnswer("Price is 42", "Price is 39") &&
                !NovaCron.isUnchangedAnswer("", "")
        )

        // (13) NAMED LIMIT — phone self-check (battery).
        val allSrc = listOf(
            "NovaChat.kt", "NovaAutoRun.kt", "NovaPhoneTools.kt", "NovaDeviceProfile.java"
        ).joinToString("\n") { src("project/src/com/nova/agent/$it") }
        check(
            "vc88 case 13 (self-check) NAMED LIMIT: no battery-level read exists in the shipped tree (storage/RAM profile only)",
            !allSrc.contains("BatteryManager") && !allSrc.contains("ACTION_BATTERY_CHANGED") &&
                src("project/src/com/nova/agent/NovaDeviceProfile.java").contains("StatFs")
        )

        // (14) Run a skill on schedule (composition: the
        // skill_shelf tool rides the same turn).
        check(
            "vc88 case 14 (skill on schedule): the turn's tool set names skill_shelf, so a cron turn can run a shelf skill",
            chat.contains("skill_shelf")
        )

        // (15) Memory snapshot backup on schedule.
        NovaStore.init(dir)
        check(
            "vc88 case 15 (memory backup): the forced snapshot seam runs against the real store",
            NovaStore.snapshotBackupNow()
        )
        check(
            "vc88 case 15 (memory backup): the chat door phrases route a cron run's text to the backup",
            doors.contains("snapshot my memory") && doors.contains("back up my memory")
        )

        if (failures > 0) {
            println("VC88-CRONCASES: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC88-CRONCASES: ALL PASS")
    }
}
