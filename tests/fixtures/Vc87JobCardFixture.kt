package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Calendar

/**
 * Vc87JobCardFixture — host proof for vc87 piece 12 (JOB
 * CARDS), in Vc76CronFixture's style. Pure layer only:
 * NovaJobCardParse (classify / prefill / fieldSet /
 * composeSchedule / composeTask / validateDraft / guard
 * decision / words bypass), driven against the shipped
 * NovaCronParse / NovaCronMath it reuses. The Android layer
 * (NovaJobCards store writes, the card view, the sheets) is
 * pinned by source pins (section D/E) and exercised
 * on-device, never here.
 *
 * Args: [0] = scratch dir (unused, battery convention),
 * [1] = tree root (source pins read project/src from it).
 * All instants are built with the same default-zone Calendar
 * the code under test uses; now-anchor Wed 2026-11-18 12:00,
 * like the vc76 fixture (the battery host is UTC).
 */
object Vc87JobCardFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, ok: Boolean, detail: Any? = "") {
        if (ok) { passes++; println("PASS $name") }
        else { failures++; println("FAIL $name $detail") }
    }

    private fun finish() {
        println("VC87-JOBCARD: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    private fun at(y: Int, mo: Int, d: Int, h: Int, mi: Int): Long {
        val c = Calendar.getInstance()
        c.set(y, mo - 1, d, h, mi, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    private fun typeOf(raw: String, now: Long): String {
        val c = NovaJobCardParse.classify(raw, now)
        return if (c.optBoolean("card")) c.optString("type") else "none"
    }

    private fun field(draft: JSONObject, key: String): JSONObject =
        draft.getJSONObject("fields").getJSONObject(key)

    private fun keysOf(type: String): List<String> {
        val fs = NovaJobCardParse.fieldSet(type)
        return (0 until fs.length()).map {
            val f = fs.getJSONObject(it)
            f.optString("key") + ":" + f.optString("kind")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val wedNoon = at(2026, 11, 18, 12, 0) // 2026-11-18 is a Wednesday
        val wedEve = at(2026, 11, 18, 19, 0)
        val emailAsk = "every morning at 7, check my email and tell me what matters"

        // ---- A. selection ----
        check("sel-email", typeOf(emailAsk, wedNoon) == "email-check", typeOf(emailAsk, wedNoon))
        check("sel-reminder", typeOf("remind me at 6 to call my wife", wedNoon) == "reminder")
        check("sel-message", typeOf("text my wife at 6pm that I'll be late", wedNoon) == "message")
        check("sel-remind-to-text-is-reminder", typeOf("remind me to text my wife at 6", wedNoon) == "reminder")
        check("sel-work-beats-reminder", typeOf("remind me every morning to check my email", wedNoon) == "email-check")
        check("sel-cron-is-generic", typeOf("cron 0 7 * * * check my email", wedNoon) == "generic")
        check("sel-interval-is-generic", typeOf("every 30 minutes, fetch the headlines", wedNoon) == "generic")
        check("sel-hook-no-card", typeOf("if a job fails, tell me right away", wedNoon) == "none")
        check("sel-list-no-card", typeOf("what jobs do you have", wedNoon) == "none")
        check("sel-pause-no-card", typeOf("pause email", wedNoon) == "none")
        check("sel-noschedule-no-card", typeOf("check my email", wedNoon) == "none")
        check("sel-nowork-no-card", typeOf("every day at 7", wedNoon) == "none")

        // Shape-agreement corpus: classify's claim decision vs
        // the cron door's documented ownership of the same
        // sentence (its looksLikeHook / management branches own
        // hooks + management; its create branch owns the
        // parseable creates the card door claims first).
        val corpus = listOf(
            "every day at 7, check my email" to true,
            "every 2 hours, check the server is up" to true,
            "tomorrow at 9pm, run a backup" to true,
            "hourly, fetch the headlines" to true,
            "schedule a job to check my email every day at 7" to true,
            "remind me tomorrow at 8 to water the plants" to true,
            "every weekday at 9, review my calendar" to true,
            "if a job fails, tell me right away" to false,
            "when a job finishes, log it" to false,
            "never run anything after 10pm — hold it" to false,
            "ask me before any job runs" to false,
            "what jobs do you have" to false,
            "list my scheduled jobs" to false,
            "pause email check" to false,
            "resume email check" to false,
            "delete job email check" to false,
            "run email check now" to false,
            "approve email check" to false,
            "what hooks do you have" to false,
            "delete hook quiet hours" to false,
            "check my email" to false,
            "every day at 7" to false
        )
        var corpusOk = true
        for ((sentence, expected) in corpus) {
            val got = NovaJobCardParse.classify(sentence, wedNoon).optBoolean("card")
            if (got != expected) {
                corpusOk = false
                println("  corpus miss: \"$sentence\" expected card=$expected got $got")
            }
        }
        check("sel-shape-corpus-agrees", corpusOk)

        // ---- B. pre-fill ----
        val parsedEmail = NovaCronParse.parseJobRequest(emailAsk, wedNoon)
        val email = NovaJobCardParse.prefill(emailAsk, wedNoon, false)
        check("pre-email-ok", email.optBoolean("ok"), email)
        check("pre-email-name", field(email, "name").optString("value") == parsedEmail.optString("name"))
        check("pre-email-does-byte-for-byte",
            field(email, "does").optString("value") == parsedEmail.optString("task"),
            field(email, "does").optString("value"))
        val emailSched = email.getJSONObject("schedule")
        check("pre-email-schedule", emailSched.optString("kind") == "recur" &&
            emailSched.getJSONObject("recurrence").optString("freq") == "DAILY" &&
            emailSched.optInt("hh") == 7, emailSched)
        check("pre-email-important-defaulted",
            field(email, "important").optBoolean("defaulted") &&
                field(email, "important").optString("value") == NovaJobCardParse.IMPORTANT_DEFAULT)
        check("pre-email-reports-default",
            field(email, "reports").optBoolean("defaulted") &&
                field(email, "reports").optString("value") == NovaJobCardParse.REPORTS_DEFAULT)
        check("pre-email-when-not-defaulted", !field(email, "when").optBoolean("defaulted"))
        check("pre-email-guard-off", field(email, "guard").optString("value") == "Off")
        val emailHooked = NovaJobCardParse.prefill(emailAsk, wedNoon, true)
        check("pre-guard-on-when-hook-exists", field(emailHooked, "guard").optString("value") == "On")

        val bills = NovaJobCardParse.prefill(
            "every morning at 7, check my email and only tell me about bills", wedNoon, false)
        check("pre-important-extracted",
            !field(bills, "important").optBoolean("defaulted") &&
                field(bills, "important").optString("value").contains("Bills"),
            field(bills, "important"))

        val noClock = NovaJobCardParse.prefill("every morning, check my email", wedNoon, false)
        check("pre-noclock-0800-defaulted",
            noClock.getJSONObject("schedule").optInt("hh") == 8 &&
                field(noClock, "when").optBoolean("defaulted"), noClock)

        val remNoon = NovaJobCardParse.prefill("remind me at 6 to call my wife", wedNoon, false)
        check("pre-reminder-what", field(remNoon, "what").optString("value") == "call my wife",
            field(remNoon, "what"))
        check("pre-reminder-name-from-what", remNoon.optString("name") == "Call my wife", remNoon.optString("name"))
        check("pre-reminder-today-1800",
            remNoon.getJSONObject("schedule").optLong("fireAt") == at(2026, 11, 18, 18, 0) &&
                !field(remNoon, "when").optBoolean("defaulted"), remNoon.getJSONObject("schedule"))
        val remEve = NovaJobCardParse.prefill("remind me at 6 to call my wife", wedEve, false)
        // RE-PIN (build 65 §12, owner's defect order 2026-11-23
        // 08:52 EST): the roll-to-tomorrow card this check used
        // to pin is exactly the invented date the owner banned —
        // an ask whose only reading rolls opens NO card now, so
        // prefill refuses. The bare-hour composition machinery
        // itself stands (JobCardSortFixture S5 pins its
        // non-rolled readings).
        check("pre-reminder-roll-refused-s12",
            !remEve.optBoolean("ok") && remEve.optString("reason").contains("no date in the ask"),
            remEve)

        val named = NovaJobCardParse.prefill("call it Morning post, every day at 8, post the headlines", wedNoon, false)
        check("pre-explicit-name-wins", named.optString("name") == "Morning post", named.optString("name"))

        val msg = NovaJobCardParse.prefill("text my wife at 6pm that I'll be late", wedNoon, false)
        check("pre-message-split",
            field(msg, "who").optString("value") == "my wife" &&
                field(msg, "message").optString("value") == "I'll be late", msg)
        check("pre-message-schedule",
            msg.getJSONObject("schedule").optLong("fireAt") == at(2026, 11, 18, 18, 0))

        val interval = NovaJobCardParse.prefill("every 30 minutes, fetch the headlines", wedNoon, false)
        check("pre-interval-untouched",
            interval.getJSONObject("schedule").optString("kind") == "interval" &&
                interval.getJSONObject("schedule").optInt("everyMinutes") == 30)

        // ---- C. field sets ----
        check("fields-email", keysOf("email-check") == listOf(
            "name:text", "does:text", "when:when", "important:text", "reports:text", "guard:toggle"), keysOf("email-check"))
        check("fields-reminder", keysOf("reminder") == listOf(
            "name:text", "what:text", "when:when", "repeat:chips", "missed:chips"), keysOf("reminder"))
        check("fields-message", keysOf("message") == listOf(
            "name:text", "who:text", "message:text", "when:when", "guard:toggle"), keysOf("message"))
        check("fields-generic", keysOf("generic") == listOf(
            "name:text", "does:text", "when:when", "reports:text", "guard:toggle"), keysOf("generic"))
        var noMonthly = true
        var guardIsGlobalToggle = true
        for (type in listOf("email-check", "reminder", "message", "generic")) {
            val fs = NovaJobCardParse.fieldSet(type)
            for (i in 0 until fs.length()) {
                val f = fs.getJSONObject(i)
                if (f.optString("key").contains("month") || f.optString("label").contains("MONTH")) noMonthly = false
                if (f.optString("key") == "guard" && f.optString("kind") != "toggle") guardIsGlobalToggle = false
                if (f.optString("key").contains("guard") && f.optString("key") != "guard") guardIsGlobalToggle = false
            }
        }
        check("fields-no-monthly", noMonthly)
        check("fields-guard-is-global-toggle-only", guardIsGlobalToggle)

        // ---- D. edit-then-set (pure leg) ----
        val draft = NovaJobCardParse.prefill(emailAsk, wedNoon, false)
        val composed = NovaJobCardParse.composeSchedule(
            JSONObject().put("kind", "weekdays").put("hh", 8).put("mm", 30)
                .put("nowMs", wedNoon).put("anchorDay", at(2026, 11, 18, 0, 0)))
        check("edit-compose-ok", composed.optBoolean("ok"), composed)
        val newSched = composed.getJSONObject("schedule")
        draft.put("schedule", newSched)
        field(draft, "when").put("edited", true)
        field(draft, "when").put("value", NovaCronMath.describe(newSched))
        field(draft, "important").put("value", "Only bills and anything from my boss")
        field(draft, "important").put("edited", true)
        draft.put("guard", true)
        field(draft, "guard").put("value", "On")
        check("edit-validate-null", NovaJobCardParse.validateDraft(draft, wedNoon) == null,
            NovaJobCardParse.validateDraft(draft, wedNoon) ?: "")
        check("edit-compose-task",
            NovaJobCardParse.composeTask(draft) ==
                "check my email and tell me what matters What counts as important: Only bills and anything from my boss.",
            NovaJobCardParse.composeTask(draft))
        val rec = newSched.getJSONObject("recurrence")
        val byDay = rec.optJSONArray("byDay")
        check("edit-schedule-shape", newSched.optString("kind") == "recur" &&
            rec.optString("freq") == "WEEKLY" && rec.optInt("interval") == 1 &&
            byDay != null && byDay.length() == 5 &&
            byDay.optString(0) == "MO" && byDay.optString(4) == "FR" &&
            newSched.optInt("hh") == 8 && newSched.optInt("mm") == 30 &&
            newSched.optLong("anchorDay") == at(2026, 11, 18, 0, 0), newSched)
        check("edit-first-run", NovaCronMath.nextRunAfter(newSched, wedNoon) == at(2026, 11, 19, 8, 30),
            NovaCronMath.nextRunAfter(newSched, wedNoon))
        check("guard-decide-create", NovaJobCardParse.decideGuardAction(JSONArray(), true) == "CREATE")
        val existing = JSONArray().put(
            JSONObject().put("event", "pre_action").put("action", "GUARD_APPROVE").put("enabled", true))
        check("guard-decide-exists", NovaJobCardParse.decideGuardAction(existing, true) == "NONE_EXISTS")
        check("guard-decide-off", NovaJobCardParse.decideGuardAction(JSONArray(), false) == "NONE_OFF")
        val spec = NovaJobCardParse.hookSpec()
        check("guard-hookspec", spec.optString("event") == "pre_action" &&
            spec.optString("action") == "GUARD_APPROVE" &&
            spec.optString("name") == "Ask me before a job runs", spec)

        val untouched = NovaJobCardParse.prefill(emailAsk, wedNoon, false)
        check("edit-untouched-task-byte-for-byte",
            NovaJobCardParse.composeTask(untouched) == parsedEmail.optString("task"),
            NovaJobCardParse.composeTask(untouched))

        // Reminder: REPEAT Once→Every day flips once→recur
        // DAILY keeping hh:mm; a WHEN view of the same schedule
        // still derives the same REPEAT (two views, one object).
        val remDraft = NovaJobCardParse.prefill("remind me at 6 to call my wife", wedNoon, false)
        check("repeat-starts-once", NovaJobCardParse.repeatLabel(remDraft.getJSONObject("schedule")) == "Once")
        val daily = NovaJobCardParse.composeSchedule(
            JSONObject().put("kind", "daily").put("hh", 18).put("mm", 0).put("nowMs", wedNoon))
        remDraft.put("schedule", daily.getJSONObject("schedule"))
        check("repeat-flips-to-daily",
            remDraft.getJSONObject("schedule").optString("kind") == "recur" &&
                NovaJobCardParse.repeatLabel(remDraft.getJSONObject("schedule")) == "Every day" &&
                NovaJobCardParse.validateDraft(remDraft, wedNoon) == null)
        check("repeat-weekdays-label",
            NovaJobCardParse.repeatLabel(newSched) == "Weekdays")
        check("compose-task-reminder",
            NovaJobCardParse.composeTask(remDraft) == "Remind him: call my wife",
            NovaJobCardParse.composeTask(remDraft))
        check("compose-task-message",
            NovaJobCardParse.composeTask(msg) == "Send a message to my wife: \"I'll be late\"",
            NovaJobCardParse.composeTask(msg))
        check("clock-text", NovaJobCardParse.parseClockText("7:30am").optInt("hh") == 7 &&
            NovaJobCardParse.parseClockText("7:30am").optInt("mm") == 30 &&
            NovaJobCardParse.parseClockText("at 7am").optInt("hh") == 7 &&
            !NovaJobCardParse.parseClockText("half past").optBoolean("ok"))

        // ---- E. change in words ----
        val drafts = JSONArray().put(
            JSONObject().put("cardId", "x").put("chatId", "c1").put("state", "words"))
        check("words-bypass-live", NovaJobCardParse.shouldBypass(drafts, "c1"))
        check("words-bypass-other-chat", !NovaJobCardParse.shouldBypass(drafts, "c2"))
        check("words-consume-once", NovaJobCardParse.consumeWordsBypassPure(drafts, "c1"))
        check("words-consume-then-none",
            !NovaJobCardParse.consumeWordsBypassPure(drafts, "c1") &&
                !NovaJobCardParse.shouldBypass(drafts, "c1"))

        // ---- F. validation ----
        val pastDraft = NovaJobCardParse.prefill("remind me at 6 to call my wife", wedNoon, false)
        pastDraft.put("schedule", JSONObject().put("kind", "once").put("fireAt", wedNoon - 1000))
        val pastReason = NovaJobCardParse.validateDraft(pastDraft, wedNoon)
        check("val-past-once", pastReason != null && pastReason.contains("past"), pastReason ?: "")
        val cronDraft = NovaJobCardParse.prefill(emailAsk, wedNoon, false)
        cronDraft.put("schedule", JSONObject().put("kind", "cron").put("expr", "61 7 * * *"))
        check("val-bad-cron", NovaJobCardParse.validateDraft(cronDraft, wedNoon) != null)
        check("val-compose-bad-cron", !NovaJobCardParse.composeSchedule(
            JSONObject().put("kind", "cron").put("expr", "61 7 * * *").put("nowMs", wedNoon)).optBoolean("ok"))
        val emptyDraft = NovaJobCardParse.prefill(emailAsk, wedNoon, false)
        field(emptyDraft, "does").put("value", "")
        check("val-empty-does", NovaJobCardParse.validateDraft(emptyDraft, wedNoon) != null)
        check("val-compose-interval-0", !NovaJobCardParse.composeSchedule(
            JSONObject().put("kind", "interval").put("everyMinutes", 0).put("nowMs", wedNoon)).optBoolean("ok"))
        val intDraft = NovaJobCardParse.prefill(emailAsk, wedNoon, false)
        intDraft.put("schedule", JSONObject().put("kind", "interval").put("everyMinutes", 0).put("anchor", wedNoon))
        check("val-interval-0", NovaJobCardParse.validateDraft(intDraft, wedNoon) != null)
        check("val-compose-hh24", !NovaJobCardParse.composeSchedule(
            JSONObject().put("kind", "daily").put("hh", 24).put("mm", 0).put("nowMs", wedNoon)).optBoolean("ok"))
        val hhDraft = NovaJobCardParse.prefill(emailAsk, wedNoon, false)
        hhDraft.put("schedule", JSONObject().put("kind", "recur")
            .put("recurrence", JSONObject().put("freq", "DAILY").put("interval", 1))
            .put("hh", 24).put("mm", 0).put("anchorDay", at(2026, 11, 18, 0, 0)))
        check("val-hh24", NovaJobCardParse.validateDraft(hhDraft, wedNoon) != null)

        // ---- D/E source pins (the Vc73 source-pin precedent) ----
        if (args.size < 2) {
            check("pin-args", false, "tree root arg missing")
        } else {
            val srcDir = File(args[1], "project/src/com/nova/agent")
            val jobCardsSrc = try { File(srcDir, "NovaJobCards.kt").readText() } catch (e: Exception) { "" }
            val chatSrc = try { File(srcDir, "NovaChat.kt").readText() } catch (e: Exception) { "" }
            check("pin-arm-uses-createjob", jobCardsSrc.contains("NovaCron.createJob("), "NovaJobCards.kt")
            val armAt = jobCardsSrc.indexOf("fun armDraft")
            val armBody = if (armAt >= 0) jobCardsSrc.substring(armAt) else ""
            check("pin-arm-composed-args", armBody.contains("NovaJobCardParse.composeTask(d)"), "armDraft")
            check("pin-arm-validates-before-create",
                armBody.indexOf("validateDraft") >= 0 &&
                    armBody.indexOf("validateDraft") < armBody.indexOf("NovaCron.createJob("), "armDraft order")
            check("pin-arm-refuses-armed", armBody.contains("already set"), "armDraft")
            val routeAt = chatSrc.indexOf("private fun localRoute")
            val routeEnd = chatSrc.indexOf("private fun remindRoute", routeAt)
            val route = if (routeAt >= 0 && routeEnd > routeAt) chatSrc.substring(routeAt, routeEnd) else ""
            check("pin-chat-bypass-before-carddoor",
                route.indexOf("consumeWordsBypass") >= 0 &&
                    route.indexOf("consumeWordsBypass") < route.indexOf("NovaJobCardDoor.tryHandle"), "localRoute order")
            check("pin-chat-carddoor-before-crondoor",
                route.indexOf("NovaJobCardDoor.tryHandle") >= 0 &&
                    route.indexOf("NovaJobCardDoor.tryHandle") < route.indexOf("NovaCronDoor.tryHandle"), "localRoute order")
        }

        finish()
    }
}
