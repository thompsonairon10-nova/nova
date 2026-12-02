package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Calendar

/**
 * NovaCalendarFixture — host proof for vc83 item 2 (her OWN
 * built-in calendar), the parts the harness can honestly
 * reach, all against the PURE shipped core (NovaCalendar —
 * the NovaDueDate precedent):
 *  - record law: validation (blank title, 0 dates,
 *    end <= start, unknown status all refused);
 *  - agenda vs stored list: cancelled stays in the stored
 *    list, leaves the agenda; agenda is windowed and
 *    start-ordered;
 *  - recurrence expansion: a weekly series expands across
 *    a window, occurrences carry the series' duration;
 *  - the ping matrix: timed default lead 30, custom lead,
 *    -1 = no ping, all-day = 09:00 local on the day,
 *    cancelled = no ping; nextPing picks the first
 *    still-schedulable occurrence;
 *  - the card payload: a known month's grid (cell dates,
 *    in-month flags, the today flag, event counts) and the
 *    numbered event lines the delete door resolves;
 *  - the digest: empty store → "", caps honoured, overflow
 *    counted never dropped silently.
 *
 * HONEST LIMIT: the door wiring (store mutation, alarm
 * registration, the card's Android rendering) is device-
 * gate only; what is proved here is the exact decision and
 * composition code those paths run.
 *
 * Usage: NovaCalendarFixture [laneRoot]
 */
object NovaCalendarFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    /** Local start-of-day epoch ms for a yyyy-MM-dd date. */
    private fun day(y: Int, m: Int, d: Int): Long {
        val c = Calendar.getInstance()
        c.set(Calendar.YEAR, y)
        c.set(Calendar.MONTH, m - 1)
        c.set(Calendar.DAY_OF_MONTH, d)
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    private fun at(dayMs: Long, hour: Int, min: Int = 0): Long {
        val c = Calendar.getInstance()
        c.timeInMillis = dayMs
        c.set(Calendar.HOUR_OF_DAY, hour)
        c.set(Calendar.MINUTE, min)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    private fun event(
        id: String, title: String, start: Long, end: Long,
        status: String = "confirmed", allDay: Boolean = false,
        recurrence: JSONObject? = null, lead: Int? = null, ts: Long = 1L
    ): JSONObject {
        val e = JSONObject()
        e.put("id", id)
        e.put("title", title)
        e.put("startAt", start)
        e.put("endAt", end)
        if (allDay) e.put("allDay", true)
        e.put("tz", "America/New_York")
        e.put("status", status)
        if (recurrence != null) e.put("recurrence", recurrence)
        if (lead != null) e.put("remindLeadMin", lead)
        e.put("source", "chat")
        e.put("ts", ts)
        e.put("updatedAt", ts)
        return e
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val nov18 = day(2026, 11, 18) // a Wednesday
        val nov19 = day(2026, 11, 19)
        val nov25 = day(2026, 11, 25)

        // ---------- record law ----------
        check(
            "validation: a sound record passes",
            NovaCalendar.validationError(event("a", "Dentist", at(nov18, 14), at(nov18, 15))) == null
        )
        check(
            "validation: blank title refused",
            NovaCalendar.validationError(event("a", "  ", at(nov18, 14), at(nov18, 15))) != null
        )
        check(
            "validation: 0 is never a date",
            NovaCalendar.validationError(event("a", "X", 0L, at(nov18, 15))) != null &&
                NovaCalendar.readStartAt(event("a", "X", 0L, at(nov18, 15))) == 0L
        )
        check(
            "validation: end must be after start",
            NovaCalendar.validationError(event("a", "X", at(nov18, 15), at(nov18, 15))) != null &&
                NovaCalendar.validationError(event("a", "X", at(nov18, 15), at(nov18, 14))) != null
        )
        check(
            "validation: unknown status refused",
            NovaCalendar.validationError(event("a", "X", at(nov18, 14), at(nov18, 15), status = "maybe")) != null
        )

        // ---------- agenda vs stored list ----------
        val store = JSONArray()
            .put(event("e1", "Dentist", at(nov18, 14), at(nov18, 15), ts = 3L))
            .put(event("e2", "Cancelled thing", at(nov18, 9), at(nov18, 10), status = "cancelled", ts = 2L))
            .put(event("e3", "Early call", at(nov18, 8), at(nov18, 9), ts = 1L))
            .put(event("e4", "Next week", at(nov25, 8), at(nov25, 9), ts = 4L))
        val ag = NovaCalendar.agenda(store, nov18, nov19)
        check(
            "agenda: windowed, start-ordered, cancelled excluded",
            ag.size == 2 && ag[0].optString("id") == "e3" && ag[1].optString("id") == "e1"
        )
        val stored = NovaCalendar.storedList(store)
        check(
            "stored list: everything, cancelled included, newest first",
            stored.size == 4 && stored[0].optString("id") == "e4" && stored.any { it.optString("id") == "e2" }
        )

        // ---------- recurrence expansion ----------
        val weekly = JSONObject().put("freq", "WEEKLY").put("interval", 1)
        val series = event("s1", "Standup", at(nov18, 9), at(nov18, 10), recurrence = weekly, ts = 5L)
        val seriesStore = JSONArray().put(series)
        val expanded = NovaCalendar.agenda(seriesStore, nov18, nov18 + 21L * 86_400_000L)
        check(
            "agenda: a weekly series expands (3 occurrences in 3 weeks)",
            expanded.size == 3 && expanded[0].optLong("startAt") == at(nov18, 9) &&
                expanded[1].optLong("startAt") == at(nov25, 9)
        )
        check(
            "agenda: occurrences preserve duration",
            expanded.all { it.optLong("endAt") - it.optLong("startAt") == 3_600_000L }
        )

        // ---------- ping matrix ----------
        val timed = event("p1", "Dentist", at(nov18, 14), at(nov18, 15))
        check(
            "ping: timed default lead is 30 minutes",
            NovaCalendar.pingFor(timed, at(nov18, 14)) == at(nov18, 14) - 30L * 60_000L
        )
        val custom = event("p2", "Dentist", at(nov18, 14), at(nov18, 15), lead = 45)
        check(
            "ping: custom lead honoured",
            NovaCalendar.pingFor(custom, at(nov18, 14)) == at(nov18, 14) - 45L * 60_000L
        )
        val noPing = event("p3", "Dentist", at(nov18, 14), at(nov18, 15), lead = -1)
        check("ping: lead -1 means no ping", NovaCalendar.pingFor(noPing, at(nov18, 14)) == null)
        val allDay = event("p4", "Birthday", nov19, nov19 + 86_400_000L, allDay = true)
        check(
            "ping: all-day pings at 09:00 local on the day",
            NovaCalendar.pingFor(allDay, nov19) == at(nov19, 9)
        )
        val cancelled = event("p5", "Dentist", at(nov18, 14), at(nov18, 15), status = "cancelled")
        check("ping: cancelled never pings", NovaCalendar.pingFor(cancelled, at(nov18, 14)) == null)
        val next = NovaCalendar.nextPing(timed, at(nov18, 12))
        check(
            "nextPing: the next schedulable occurrence + ping",
            next != null && next.first == at(nov18, 14) && next.second == at(nov18, 14) - 30L * 60_000L
        )
        check(
            "nextPing: inside the lead, a one-shot has no schedulable ping (too-close is honest)",
            NovaCalendar.nextPing(timed, at(nov18, 13, 45)) == null
        )
        val seriesNext = NovaCalendar.nextPing(series, at(nov18, 9, 45))
        check(
            "nextPing: a series rolls to the following occurrence",
            seriesNext != null && seriesNext.first == at(nov25, 9)
        )

        // ---------- card payload ----------
        val cardStore = JSONArray()
            .put(event("e1", "Dentist", at(nov18, 14), at(nov18, 15), ts = 3L))
            .put(event("e2", "Early call", at(nov18, 8), at(nov18, 9), ts = 1L))
        val card = NovaCalendar.cardPayload("month", nov18, cardStore, at(nov18, 12))
        check("card: month title", card.optString("title") == "November 2026")
        val weeks = card.optJSONArray("weeks")
        check("card: month grid has 4–6 week rows of 7", weeks != null && weeks.length() in 4..6 &&
            (0 until weeks.length()).all { (weeks.optJSONArray(it)?.length() ?: 0) == 7 })
        var todayCells = 0
        var nov18Cells = 0
        var nov18Count = -1
        var allInMonthNov = true
        for (w in 0 until (weeks?.length() ?: 0)) {
            val row = weeks!!.optJSONArray(w) ?: continue
            for (c in 0 until row.length()) {
                val cell = row.optJSONObject(c) ?: continue
                if (cell.optBoolean("today")) todayCells++
                if (cell.optString("date") == "2026-11-18") {
                    nov18Cells++
                    nov18Count = cell.optInt("count")
                    if (!cell.optBoolean("inMonth")) allInMonthNov = false
                }
            }
        }
        check("card: exactly one today cell", todayCells == 1)
        check("card: Nov 18 appears once, in-month, with its 2 events counted", nov18Cells == 1 && nov18Count == 2 && allInMonthNov)
        val lines = card.optJSONArray("events")
        check(
            "card: numbered event lines, start-ordered, numbers the delete door resolves",
            lines != null && lines.length() == 2 && lines.optJSONObject(0)?.optInt("n") == 1 &&
                lines.optJSONObject(0)?.optString("id") == "e2" && lines.optJSONObject(1)?.optString("id") == "e1"
        )
        val agendaCard = NovaCalendar.cardPayload("agenda", nov18, cardStore, at(nov18, 12))
        check(
            "card: agenda view carries no grid, only the day's events",
            (agendaCard.optJSONArray("weeks")?.length() ?: -1) == 0 &&
                (agendaCard.optJSONArray("events")?.length() ?: 0) == 2
        )

        // ---------- digest ----------
        check("digest: empty store → no claim", NovaCalendar.upcomingDigest(JSONArray(), at(nov18, 12)).isEmpty())
        val digest = NovaCalendar.upcomingDigest(cardStore, at(nov18, 12))
        check(
            "digest: names what's on, bounded",
            digest.contains("Dentist") && digest.contains("Early call") && digest.length <= NovaCalendar.DIGEST_CAP + 1
        )
        val many = JSONArray()
        for (i in 1..20) {
            many.put(event("m$i", "Event number $i with a reasonably long title", at(nov18, 8) + i * 3_600_000L, at(nov18, 9) + i * 3_600_000L, ts = i.toLong()))
        }
        val bigDigest = NovaCalendar.upcomingDigest(many, at(nov18, 0, 30))
        check(
            "digest: overflow is counted, never dropped silently",
            bigDigest.contains("more") && bigDigest.length <= NovaCalendar.DIGEST_CAP + 1
        )

        // ---------- vc93 A3-1: weekday header names the grid's first day ----------
        // The header must name the weekday of weeks[0][0] —
        // index 0 is the locale's firstDayOfWeek, in BOTH
        // views. Host locale/zone are process state: save and
        // restore around each leg so the rest of the fixture
        // (and the battery) is unaffected.
        run {
            val savedLocale = java.util.Locale.getDefault()
            val savedZone = java.util.TimeZone.getDefault()
            val abbr = mapOf(
                Calendar.SUNDAY to "Su", Calendar.MONDAY to "Mo", Calendar.TUESDAY to "Tu",
                Calendar.WEDNESDAY to "We", Calendar.THURSDAY to "Th", Calendar.FRIDAY to "Fr",
                Calendar.SATURDAY to "Sa"
            )
            fun weekdayOf(dateStr: String): Int {
                val p = dateStr.split("-")
                val c = Calendar.getInstance()
                c.set(p[0].toInt(), p[1].toInt() - 1, p[2].toInt(), 0, 0, 0)
                c.set(Calendar.MILLISECOND, 0)
                return c.get(Calendar.DAY_OF_WEEK)
            }
            fun headerAligned(payload: JSONObject): Boolean {
                val wd = payload.optJSONArray("weekdays") ?: return false
                val firstCell = payload.optJSONArray("weeks")?.optJSONArray(0)?.optJSONObject(0) ?: return false
                if (wd.length() != 7) return false
                // every column, not just the first: column i
                // must name the weekday of the cell beneath it.
                val row0 = payload.optJSONArray("weeks")!!.optJSONArray(0)
                for (i in 0 until 7) {
                    val cellDate = row0.optJSONObject(i)?.optString("date") ?: return false
                    if (wd.optString(i) != abbr[weekdayOf(cellDate)]) return false
                }
                return wd.optString(0) == abbr[weekdayOf(firstCell.optString("date"))]
            }
            try {
                java.util.Locale.setDefault(java.util.Locale.US) // en-US: Sunday-first
                check(
                    "A3-1 en-US: month header[0] names weeks[0][0]'s weekday (Sunday-first, every column aligned)",
                    headerAligned(NovaCalendar.cardPayload("month", nov18, cardStore, at(nov18, 12)))
                )
                check(
                    "A3-1 en-US: week header[0] names weeks[0][0]'s weekday (Sunday-first, every column aligned)",
                    headerAligned(NovaCalendar.cardPayload("week", nov18, cardStore, at(nov18, 12)))
                )
                java.util.Locale.setDefault(java.util.Locale.UK) // en-GB: Monday-first
                check(
                    "A3-1 en-GB: month header[0] names weeks[0][0]'s weekday (Monday-first, no double-rotation)",
                    headerAligned(NovaCalendar.cardPayload("month", nov18, cardStore, at(nov18, 12)))
                )
                check(
                    "A3-1 en-GB: week header[0] names weeks[0][0]'s weekday (Monday-first, no double-rotation)",
                    headerAligned(NovaCalendar.cardPayload("week", nov18, cardStore, at(nov18, 12)))
                )
            } finally {
                java.util.Locale.setDefault(savedLocale)
                java.util.TimeZone.setDefault(savedZone)
            }

            // ---------- vc93 A3-2: the DST fall-back month ----------
            // US DST ended 2026-11-01 (a 25-hour day) — the
            // exact week fixed-millisecond arithmetic corrupted.
            try {
                java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("America/New_York"))
                val nov2026 = day(2026, 11, 18)
                val payload = NovaCalendar.cardPayload("month", nov2026, JSONArray(), at(nov2026, 12))
                val wks = payload.optJSONArray("weeks")
                val dates = ArrayList<String>()
                var nov1Start = -1L
                var allMidnight = true
                if (wks != null) {
                    for (w in 0 until wks.length()) {
                        val row = wks.optJSONArray(w) ?: continue
                        for (c in 0 until row.length()) {
                            val cell = row.optJSONObject(c) ?: continue
                            val d = cell.optString("date")
                            dates.add(d)
                            if (d == "2026-11-01") nov1Start = cell.optLong("dayStart")
                            val cal = Calendar.getInstance()
                            cal.timeInMillis = cell.optLong("dayStart")
                            if (cal.get(Calendar.HOUR_OF_DAY) != 0 || cal.get(Calendar.MINUTE) != 0 ||
                                cal.get(Calendar.SECOND) != 0 || cal.get(Calendar.MILLISECOND) != 0
                            ) allMidnight = false
                        }
                    }
                }
                var consecutive = dates.size >= 35 && dates.toSet().size == dates.size
                if (consecutive) {
                    val fmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                    fmt.timeZone = java.util.TimeZone.getTimeZone("America/New_York")
                    var prev = fmt.parse(dates[0])!!.time
                    for (i in 1 until dates.size) {
                        val cur = fmt.parse(dates[i])!!.time
                        val cc = Calendar.getInstance(java.util.TimeZone.getTimeZone("America/New_York"))
                        cc.timeInMillis = prev
                        cc.add(Calendar.DAY_OF_MONTH, 1)
                        if (cc.timeInMillis != cur) { consecutive = false; break }
                        prev = cur
                    }
                }
                check(
                    "A3-2 America/New_York Nov 2026: cell dates strictly consecutive, no duplicates (found ${dates.size} cells)",
                    consecutive
                )
                val nov1Cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("America/New_York"))
                nov1Cal.set(2026, Calendar.NOVEMBER, 1, 0, 0, 0)
                nov1Cal.set(Calendar.MILLISECOND, 0)
                check(
                    "A3-2: the 2026-11-01 cell's dayStart is local midnight (and every cell starts at midnight)",
                    nov1Start == nov1Cal.timeInMillis && allMidnight
                )
            } finally {
                java.util.Locale.setDefault(savedLocale)
                java.util.TimeZone.setDefault(savedZone)
            }
        }

        // ---------- source pins (the door + knowledge wiring) ----------
        if (args.isNotEmpty()) {
            val root = File(args[0])
            val door = File(root, "project/src/com/nova/agent/NovaCalendarDoor.kt")
            val storeSrc = File(root, "project/src/com/nova/agent/NovaStore.kt").readText(Charsets.UTF_8)
            check("source: the store seeds her calendar array", storeSrc.contains("\"novaCalendar\""))
            check("source: the door file exists", door.isFile)
            if (door.isFile) {
                val doorSrc = door.readText(Charsets.UTF_8)
                check(
                    "source: pings ride the deterministic cal- id",
                    doorSrc.contains("\"cal-\"") || doorSrc.contains("cal-")
                )
                check(
                    "source: the door posts the calendarCard rider",
                    doorSrc.contains("calendarCard")
                )
            }
            val ctxSrc = File(root, "project/src/com/nova/agent/NovaContext.kt").readText(Charsets.UTF_8)
            check(
                "source: her prompt carries the calendar digest + the Tab-truth exception",
                ctxSrc.contains("upcomingDigest") && ctxSrc.contains("built-in calendar")
            )
        }

        if (failures == 0) {
            println("CALENDAR FIXTURE: ALL PASS")
        } else {
            println("CALENDAR FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
