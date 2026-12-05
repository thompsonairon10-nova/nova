package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * CardsAllFixture — vc233 §CARDS-ALL (owner, 2026-12-04:
 * "Build everything"; master law: no fluff, all real
 * runtime).
 *
 * Host proof over the card system's producer seams
 * (NovaCardRegistry.dayRider / dayPayload /
 * scheduleReminderRider / scheduleLines / liveRider /
 * decisionRider) plus source-shape legs for the roads
 * that mint and render cards, and — as important — the
 * ABSENCE legs for the kinds with no real source: a
 * kind with no producer stands as a named red in the
 * freeze report, and this fixture pins that no file in
 * the tree mints its rider. What it pins:
 *  - the registry still carries exactly the 11 kinds;
 *  - the decision rider mints from her option lists
 *    and refuses fewer than two options (the standing
 *    producer, NovaChat's seam);
 *  - the day rider composes ONLY the three real
 *    sources (calendar agenda, open reminders, cron
 *    jobs) — an empty day composes empty;
 *  - the schedule rider names its reminder by id or
 *    refuses; its lines prefer the live record and say
 *    plainly when the record is gone;
 *  - the live rider names the one real live setting
 *    (NovaPhoneHands' showWorkLive), and an unknown
 *    setting reads as no live control — nothing fake
 *    to flip;
 *  - the wiring stands in NovaChat: the reminder
 *    funnel's confirmation note carries the schedule
 *    rider; the calendar read sets the day flag; the
 *    appendMessage seam composes the day rider;
 *  - the standing render roads stand (the registry
 *    render sites, askCard, the pending card, the job
 *    card, the HTML card, the linksCard settle road);
 *  - NO producer mints a map, product or flight-hotel
 *    rider anywhere in the tree, and liveRider has no
 *    caller — the four named reds of this leg, pinned
 *    as absences so a future fake trips this fixture.
 */
object CardsAllFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        val registry = src("NovaCardRegistry.kt")
        val chat = src("NovaChat.kt")
        val main = src("NovaMainActivity.kt")

        // ---------- the registry ----------
        check("the registry carries exactly the 11 kinds in order",
            NovaCardRegistry.KINDS == listOf(
                "decision", "day", "list", "preview", "live",
                "schedule", "secure", "approval", "map", "product",
                "flight-hotel"
            ))

        // ---------- decision: the standing producer ----------
        check("a decision rider refuses fewer than two options",
            NovaCardRegistry.decisionRider("Pick", listOf("Only")) == null)
        val dec = NovaCardRegistry.decisionRider("Pick one", listOf("Tea", "Coffee"))
        check("a decision rider mints from her option list",
            dec != null && dec.optString("kind") == "decision" &&
                NovaCardRegistry.decisionOptions(dec.optJSONObject("payload") ?: JSONObject())
                    == listOf("Tea", "Coffee"))

        // ---------- day: three real sources or nothing ----------
        val calCard = JSONObject().put("title", "Today").put(
            "events",
            JSONArray().put(JSONObject().put("title", "Dentist").put("when", "3 PM"))
        )
        val reminders = listOf(JSONObject().put("text", "Call the shop").put("fireAt", 1_800_000_000_000L))
        val jobs = JSONArray().put(JSONObject().put("name", "Nightly backup").put("scheduleText", "daily"))
        val day = NovaCardRegistry.dayRider(calCard, reminders, jobs)
        val dayPayload = day.optJSONObject("payload") ?: JSONObject()
        check("the day rider is a day card", day.optString("kind") == "day")
        check("the day payload holds the three real sources",
            (dayPayload.optJSONArray("events")?.length() ?: 0) == 1 &&
                (dayPayload.optJSONArray("reminders")?.length() ?: 0) == 1 &&
                (dayPayload.optJSONArray("jobs")?.length() ?: 0) == 1)
        val dayLines = NovaCardRegistry.dayLines(dayPayload)
        check("the day lines name what the sources hold",
            dayLines.any { it == "Events: Dentist — 3 PM" } &&
                dayLines.any { it.startsWith("Reminders: Call the shop") } &&
                dayLines.any { it == "Jobs: Nightly backup — daily" })
        check("the day sections count the same sources",
            NovaCardRegistry.daySections(dayPayload) ==
                listOf("Events" to 1, "Reminders" to 1, "Jobs" to 1))
        val emptyDay = NovaCardRegistry.dayPayload(null, emptyList(), null)
        check("an empty day composes empty — never an invented plan",
            NovaCardRegistry.dayLines(emptyDay).isEmpty())

        // ---------- schedule: the record, named by id ----------
        check("a schedule rider refuses a reminder with no id",
            NovaCardRegistry.scheduleReminderRider("", "Stretch", 1_800_000_000_000L) == null)
        val sched = NovaCardRegistry.scheduleReminderRider("r1", "Stretch", 1_800_000_000_000L)
        check("a schedule rider names its record by id",
            sched != null && sched.optString("kind") == "schedule" &&
                (sched.optJSONObject("payload")?.optString("reminderId") == "r1") &&
                (sched.optJSONObject("payload")?.optString("name") == "Stretch"))
        val schedPayload = sched?.optJSONObject("payload") ?: JSONObject()
        val goneLines = NovaCardRegistry.scheduleLines(schedPayload, null)
        check("a gone record says so on the card",
            goneLines.lastOrNull()?.contains("live record is gone") == true)
        val liveRecord = JSONObject().put("text", "Stretch").put("fireAt", 1_800_000_000_000L)
        val liveLines = NovaCardRegistry.scheduleLines(schedPayload, liveRecord)
        check("a live record shows its own words and time",
            liveLines.firstOrNull() == "Stretch" && liveLines.size == 2)

        // ---------- live: the one real setting ----------
        val live = NovaCardRegistry.liveRider()
        check("the live rider names the real showWorkLive setting",
            live.optString("kind") == "live" &&
                (live.optJSONObject("payload")?.optString("setting") == NovaPhoneHands.LIVE_KEY) &&
                NovaPhoneHands.LIVE_KEY == "showWorkLive")
        check("an unknown setting is no live control — nothing fake to flip",
            NovaCardRegistry.liveSettingValue("no-such-setting") == null)

        // ---------- wiring legs in NovaChat ----------
        check("the reminder funnel's note carries the schedule rider",
            chat.contains("NovaCardRegistry.scheduleReminderRider(id, what, fireAt)"))
        check("the calendar read sets the turn's day flag",
            chat.contains("turnDayDueBox.set(true)"))
        check("the reply seam composes the day rider from the live stores",
            chat.contains("NovaCardRegistry.dayRider(calCard, openReminders(), NovaCron.jobs())"))
        check("the decision producer stands at the reply seam",
            chat.contains("NovaCardRegistry.decisionRider(finalText, cardOptions)"))
        check("the linksCard settle road stands",
            chat.contains("NovaStepPayload.linksCardJson(items)") &&
                src("NovaStepPayload.kt").contains("fun linksCardJson("))

        // ---------- the standing render roads ----------
        check("the registry render is called from the thread's two message roads",
            main.split("NovaCardRegistry.render(").size - 1 >= 2)
        check("the approval road stands (NovaGate's ask card)",
            src("NovaCards.kt").contains("fun askCard(") &&
                registry.contains("NovaCards.askCard(act, ask)"))
        check("the secure road stands (the secure-tab card)",
            src("NovaCards.kt").contains("fun secureTabCard(") &&
                registry.contains("NovaCards.secureTabCard(act, tab)"))
        check("the preview road stands (the HTML card)",
            src("NovaHtmlCard.kt").contains("fun htmlCardView(") &&
                registry.contains("NovaHtmlCard.htmlCardView(act, message)"))
        check("the job/task road stands (door + view)",
            src("NovaJobCardView.kt").contains("fun jobCard(") &&
                main.contains("NovaJobCardView.jobCard("))
        check("the pending road stands (store + card)",
            src("NovaPendingCard.kt").contains("fun refresh(") &&
                src("NovaGate.kt").contains("NovaPendingCards.register("))

        // ---------- the named reds, pinned as absences ----------
        // No file in the tree may mint a map, product or
        // flight-hotel rider, and liveRider may have no
        // caller: those kinds have no real producer, and
        // a future fake must trip this fixture, not slip.
        val prodFiles = srcDir.listFiles { f -> f.extension == "kt" } ?: emptyArray()
        var mapMinted = false
        var productMinted = false
        var tripMinted = false
        var liveCalled = false
        for (f in prodFiles) {
            if (f.name == "NovaCardRegistry.kt" || f.name == "CardsAllFixture.kt") continue
            val t = try { f.readText() } catch (e: Exception) { "" }
            if (t.contains(".put(\"kind\", \"map\")")) mapMinted = true
            if (t.contains(".put(\"kind\", \"product\")")) productMinted = true
            if (t.contains(".put(\"kind\", \"flight-hotel\")")) tripMinted = true
            if (t.contains("liveRider(")) liveCalled = true
        }
        check("RED pinned: no producer mints a map rider", !mapMinted)
        check("RED pinned: no producer mints a product rider", !productMinted)
        check("RED pinned: no producer mints a flight-hotel rider", !tripMinted)
        check("RED pinned: the live rider has no caller yet", !liveCalled)

        println("CardsAllFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
