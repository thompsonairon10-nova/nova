package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

/**
 * Vc76CronFixture — host proof for vc76 (the SCHEDULER build),
 * in the lane's fixture style. Pure logic only: the schedule
 * mathematics (NovaCronMath), the natural-language layer
 * (NovaCronParse) and the guard evaluation (NovaCronGuard) —
 * the Android glue (alarms, receiver, service) is exercised
 * on-device, never here.
 *
 * Pins:
 *  1. math — once (future fires, past is dead), interval
 *     (anchor-stepped), daily/weekly recurrence (byDay walk),
 *     cron (steps, ranges, lists, and the Vixie dom/dow OR
 *     rule: when BOTH day fields are restricted, either one
 *     matching is a fire day).
 *  2. parse — the owner's own sentences: "every morning at 7,
 *     check my email and tell me what matters" becomes a daily
 *     07:00 job whose task is the work clause; intervals; a raw
 *     cron line; a one-shot; hooks ("if a job fails, tell me
 *     right away" → ALERT; "never … after 10pm — hold it" →
 *     GUARD_HOLD 22→7; "ask me first" → GUARD_APPROVE).
 *  3. guard — quiet-window wrap past midnight, window end,
 *     STOP outranks HOLD, GUARD_APPROVE never applies to a
 *     delivery, and job_failed also fires any_error hooks.
 *
 * All instants are built with the same default-zone Calendar
 * the code under test uses, so expectations hold in any one
 * timezone (the battery host is UTC).
 */
object Vc76CronFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, ok: Boolean, detail: Any? = "") {
        if (ok) { passes++; println("PASS $name") }
        else { failures++; println("FAIL $name $detail") }
    }

    private fun finish() {
        println("VC76-CRON: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    private fun at(y: Int, mo: Int, d: Int, h: Int, mi: Int): Long {
        val c = Calendar.getInstance()
        c.set(y, mo - 1, d, h, mi, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    private fun schedOnce(ts: Long) = JSONObject().put("kind", "once").put("fireAt", ts)
    private fun schedInterval(anchor: Long, mins: Int) =
        JSONObject().put("kind", "interval").put("anchor", anchor).put("everyMinutes", mins)
    private fun schedRecur(freq: String, hour: Int, minute: Int, days: JSONArray? = null): JSONObject {
        val r = JSONObject().put("freq", freq).put("interval", 1)
        if (days != null) r.put("byDay", days)
        return JSONObject().put("kind", "recur").put("recurrence", r)
            .put("hh", hour).put("mm", minute).put("anchorDay", at(2026, 11, 18, 0, 0))
    }
    private fun schedCron(expr: String) = JSONObject().put("kind", "cron").put("expr", expr)

    @JvmStatic
    fun main(args: Array<String>) {
        val wedNoon = at(2026, 11, 18, 12, 0) // 2026-11-18 is a Wednesday

        // ---- 1. schedule mathematics ----
        check("once-future", NovaCronMath.nextRunAfter(schedOnce(at(2026, 11, 19, 9, 0)), wedNoon) == at(2026, 11, 19, 9, 0))
        check("once-past-dead", NovaCronMath.nextRunAfter(schedOnce(at(2026, 11, 18, 9, 0)), wedNoon) == 0L)
        check("interval-steps", NovaCronMath.nextRunAfter(schedInterval(at(2026, 11, 18, 11, 50), 30), wedNoon) == at(2026, 11, 18, 12, 20))
        check("daily-after-now", NovaCronMath.nextRunAfter(schedRecur("DAILY", 7, 0), wedNoon) == at(2026, 11, 19, 7, 0))
        check("daily-before-now", NovaCronMath.nextRunAfter(schedRecur("DAILY", 7, 0), at(2026, 11, 18, 6, 0)) == at(2026, 11, 18, 7, 0))
        check("weekly-sameday-passed", NovaCronMath.nextRunAfter(schedRecur("WEEKLY", 9, 0, JSONArray().put("WE")), wedNoon) == at(2026, 11, 25, 9, 0))
        check("weekly-nextday", NovaCronMath.nextRunAfter(schedRecur("WEEKLY", 9, 0, JSONArray().put("TH")), wedNoon) == at(2026, 11, 19, 9, 0))
        check("cron-daily", NovaCronMath.nextRunAfter(schedCron("0 7 * * *"), wedNoon) == at(2026, 11, 19, 7, 0))
        check("cron-step", NovaCronMath.nextRunAfter(schedCron("*/15 * * * *"), at(2026, 11, 18, 12, 7)) == at(2026, 11, 18, 12, 15))
        check("cron-weekday-range", NovaCronMath.nextRunAfter(schedCron("0 9 * * 1-5"), at(2026, 11, 21, 12, 0)) == at(2026, 11, 23, 9, 0))
        check("cron-dom-dow-or", NovaCronMath.nextRunAfter(schedCron("0 9 15 * 5"), wedNoon) == at(2026, 11, 20, 9, 0))
        check("cron-invalid-none", NovaCronMath.nextRunAfter(schedCron("61 7 * * *"), wedNoon) == 0L)
        check("cron-valid", NovaCronMath.isValidCron("0 7 * * *") && NovaCronMath.isValidCron("*/15 9-17 * * 1,3,5"))
        check("cron-invalid", !NovaCronMath.isValidCron("0 7 * *") && !NovaCronMath.isValidCron("") && !NovaCronMath.isValidCron("a b c d e"))
        check("describe-cron", NovaCronMath.describe(schedCron("0 7 * * *")).contains("7"))
        check("describe-recur", NovaCronMath.describe(schedRecur("DAILY", 7, 0)).isNotBlank())

        // ---- 2. natural language ----
        val morning = NovaCronParse.parseJobRequest("every morning at 7, check my email and tell me what matters", wedNoon)
        check("parse-morning", morning.optBoolean("ok") && morning.getJSONObject("schedule").optString("kind") == "recur" &&
            morning.getJSONObject("schedule").optInt("hh") == 7 &&
            morning.optString("task") == "check my email and tell me what matters", morning)
        val interval = NovaCronParse.parseJobRequest("every 2 hours, check the server is up", wedNoon)
        check("parse-interval", interval.optBoolean("ok") && interval.getJSONObject("schedule").optString("kind") == "interval" &&
            interval.getJSONObject("schedule").optInt("everyMinutes") == 120, interval)
        val cronline = NovaCronParse.parseJobRequest("cron 0 7 * * * check my email", wedNoon)
        check("parse-cronline", cronline.optBoolean("ok") && cronline.getJSONObject("schedule").optString("kind") == "cron" &&
            cronline.optString("task") == "check my email", cronline)
        val badcron = NovaCronParse.parseJobRequest("cron 61 7 * * * check my email", wedNoon)
        check("parse-badcron-refused", !badcron.optBoolean("ok"), badcron)
        val once = NovaCronParse.parseJobRequest("run a backup tomorrow at 9pm", wedNoon)
        check("parse-once", once.optBoolean("ok") && once.getJSONObject("schedule").optString("kind") == "once" &&
            once.getJSONObject("schedule").optLong("fireAt") == at(2026, 11, 19, 21, 0) &&
            once.optString("task").contains("backup"), once)
        val evening = NovaCronParse.parseJobRequest("every evening, summarise my notifications", wedNoon)
        check("parse-evening-default", evening.optBoolean("ok") && evening.getJSONObject("schedule").optInt("hh") == 18 &&
            evening.optString("scheduleText").contains("6:00pm"), evening)
        val failHook = NovaCronParse.parseHookRequest("if a job fails, tell me right away")
        check("parse-hook-fail-alert", failHook.optBoolean("ok") && failHook.optString("event") == "job_failed" &&
            failHook.optString("action") == "ALERT", failHook)
        val quiet = NovaCronParse.parseHookRequest("never send anything after 10pm — hold it for me")
        check("parse-hook-quiet-hold", quiet.optBoolean("ok") && quiet.optString("event") == "pre_action" &&
            quiet.optString("action") == "GUARD_HOLD" && quiet.optInt("afterHour") == 22 && quiet.optInt("beforeHour") == 7, quiet)
        val quietStop = NovaCronParse.parseHookRequest("never run anything after 11pm, stop it")
        check("parse-hook-quiet-stop", quietStop.optBoolean("ok") && quietStop.optString("action") == "GUARD_STOP" &&
            quietStop.optInt("afterHour") == 23, quietStop)
        val approve = NovaCronParse.parseHookRequest("before any job runs, ask me first")
        check("parse-hook-approve", approve.optBoolean("ok") && approve.optString("action") == "GUARD_APPROVE", approve)
        val finLog = NovaCronParse.parseHookRequest("when a job finishes, log it")
        check("parse-hook-finish-log", finLog.optBoolean("ok") && finLog.optString("event") == "job_finished" &&
            finLog.optString("action") == "LOG", finLog)
        val noAction = NovaCronParse.parseHookRequest("if a job fails")
        check("parse-hook-noaction-refused", !noAction.optBoolean("ok") && noAction.has("event"), noAction)
        check("derive-name", NovaCronParse.deriveName("check my email and tell me what matters").startsWith("Check my email"))
        val names = arrayOf("Email check", "Server watch")
        // findJobIndex reads the longest job NAME contained in
        // the owner's text (its documented semantics): a bare
        // fragment that is only PART of a name does not match.
        check("find-job-index", NovaCronParse.findJobIndex("pause email check", names) == 0 &&
            NovaCronParse.findJobIndex("email", names) == -1 && NovaCronParse.findJobIndex("nope", names) == -1)

        // ---- 3. guard evaluation ----
        val holdHook = JSONObject().put("name", "Quiet hours").put("event", "pre_action")
            .put("action", "GUARD_HOLD").put("afterHour", 22).put("beforeHour", 7).put("enabled", true)
        val stopHook = JSONObject().put("name", "Hard stop").put("event", "pre_action")
            .put("action", "GUARD_STOP").put("afterHour", 22).put("beforeHour", 7).put("enabled", true)
        val approveHook = JSONObject().put("name", "Ask first").put("event", "pre_action")
            .put("action", "GUARD_APPROVE").put("enabled", true)
        val errHook = JSONObject().put("name", "Any error").put("event", "any_error")
            .put("action", "ALERT").put("enabled", true)
        check("window-wrap-late", NovaCronGuard.inWindow(holdHook, at(2026, 11, 18, 23, 30)))
        check("window-wrap-early", NovaCronGuard.inWindow(holdHook, at(2026, 11, 19, 6, 0)))
        check("window-midday-out", !NovaCronGuard.inWindow(holdHook, wedNoon))
        check("window-end", NovaCronGuard.windowEnd(holdHook, at(2026, 11, 18, 23, 30)) == at(2026, 11, 19, 7, 0))
        val holdArr = JSONArray().put(holdHook)
        val dHold = NovaCronGuard.evaluate(holdArr, at(2026, 11, 18, 23, 30), false)
        check("eval-hold", dHold.kind == NovaCronGuard.HOLD_UNTIL && dHold.untilMs == at(2026, 11, 19, 7, 0))
        check("eval-allow-midday", NovaCronGuard.evaluate(holdArr, wedNoon, false).kind == NovaCronGuard.ALLOW)
        val bothArr = JSONArray().put(holdHook).put(stopHook)
        check("eval-stop-beats-hold", NovaCronGuard.evaluate(bothArr, at(2026, 11, 18, 23, 30), false).kind == NovaCronGuard.STOP)
        val apprArr = JSONArray().put(approveHook)
        check("eval-approve-run", NovaCronGuard.evaluate(apprArr, wedNoon, false).kind == NovaCronGuard.NEED_APPROVAL)
        check("eval-approve-not-delivery", NovaCronGuard.evaluate(apprArr, wedNoon, true).kind == NovaCronGuard.ALLOW)
        val failArr = JSONArray().put(errHook)
        check("hooksfor-any-error", NovaCronGuard.hooksFor(failArr, "job_failed").size == 1 &&
            NovaCronGuard.hooksFor(failArr, "job_finished").size == 0)

        finish()
    }
}
