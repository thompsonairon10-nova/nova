package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * VcLd5FreshnessFixture — host proof for LD-5 (freshness &
 * the stale bar, prepared lane on the nova1 frozen base,
 * 135/15.5.43): NovaFreshness's verdict, the STALE-BLOCKED
 * record, the planner's skipped-stale count, and the
 * tool-result stamp (layered design §5; the bar's one home
 * is operations/routines-and-proactive.md).
 *
 * Legs:
 *  1. BOUNDARY — a fresh fact may trigger; one millisecond
 *     past its kind's limit it may not.
 *  2. UNKNOWN AGE — no retrieved_at, or retrieved_at <= 0,
 *     is stale by definition (reason unknown_age).
 *  3. CACHED / UNKNOWN KIND — a cached copy never triggers,
 *     however young; a kind with no limit never triggers.
 *  4. CONVERSATION ROAD — the label is empty when fresh and
 *     names age + source + limit when stale; the stale fact
 *     remains quotable under its label.
 *  5. STALE-BLOCKED RECORD — carries outcome, action,
 *     source, age and limit; an unstamped fact's age reads
 *     "unknown"; the owner notice names age and source.
 *  6. DOCS == CODE — every kind's limit as stated in its
 *     home document equals NovaFreshness.LIMITS_MS.
 *  7. ONE HOME — the bar's canonical sentence stands in
 *     routines-and-proactive.md (with STALE-BLOCKED named
 *     beside MISSED) and in no other document.
 *  8. PLANNER — a stamped-stale Book row is counted
 *     skippedStale and not planned; an unstamped row and a
 *     fresh-stamped row plan exactly as before.
 *  9. TOOL-RESULT STAMP — a captured record's header
 *     carries retrieved_at + source tokens and the body
 *     reads back byte-identical.
 * 10. SCHEDULER WIRING (source pins) — NovaCron carries the
 *     stale gate in onAlarmFired, the cronStaleBlocked
 *     record key, and recordStaleBlocked.
 *
 * Usage: VcLd5FreshnessFixture <tempdir> <treeDir>
 */
object VcLd5FreshnessFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name ${if (detail.isEmpty()) "" else "— $detail"}")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0]); dir.mkdirs()
        val tree = File(args[1])
        val srcDir = File(File(tree, "project/src"), "com/nova/agent")
        val docsDir = File(tree, "project/assets/docs")
        val now = 1_700_000_000_000L
        val H = NovaFreshness.HOUR_MS
        val M = NovaFreshness.MIN_MS

        // ---- 1. BOUNDARY ----
        val fresh = NovaFreshness.stamp("plaid", NovaFreshness.KIND_CONNECTOR_STATE, now - 59 * M)
        check("fresh: state at 59 min may trigger", NovaFreshness.mayTrigger(fresh, now))
        val atLimit = NovaFreshness.stamp("plaid", NovaFreshness.KIND_CONNECTOR_STATE, now - 60 * M)
        check("boundary: exactly at the limit still fresh", NovaFreshness.mayTrigger(atLimit, now))
        val past = NovaFreshness.stamp("plaid", NovaFreshness.KIND_CONNECTOR_STATE, now - 60 * M - 1)
        check("boundary: 1 ms past the limit may not trigger", !NovaFreshness.mayTrigger(past, now))
        val pv = NovaFreshness.verdict(past, now) as NovaFreshness.Verdict.Stale
        check("boundary: reason is past_limit", pv.reason == NovaFreshness.REASON_PAST_LIMIT)

        // ---- 2. UNKNOWN AGE ----
        val noStamp = JSONObject().put("source", "github").put("kind", NovaFreshness.KIND_CONNECTOR_RECORDS)
        check("unknown age: no retrieved_at may not trigger", !NovaFreshness.mayTrigger(noStamp, now))
        check("unknown age: reason", (NovaFreshness.verdict(noStamp, now) as NovaFreshness.Verdict.Stale).reason == NovaFreshness.REASON_UNKNOWN_AGE)
        val zeroStamp = NovaFreshness.stamp("github", NovaFreshness.KIND_CONNECTOR_RECORDS, 0L)
        check("unknown age: retrieved_at 0 may not trigger", !NovaFreshness.mayTrigger(zeroStamp, now))

        // ---- 3. CACHED / UNKNOWN KIND ----
        val cached = NovaFreshness.stamp("openrouter", NovaFreshness.KIND_MODEL_CATALOGUE, now - 1 * M, cached = true)
        check("cached: never triggers, however young", !NovaFreshness.mayTrigger(cached, now))
        check("cached: reason", (NovaFreshness.verdict(cached, now) as NovaFreshness.Verdict.Stale).reason == NovaFreshness.REASON_CACHED)
        val unknownKind = NovaFreshness.stamp("lab", "sensor_x", now - 1 * M)
        check("unknown kind: no limit stands, never triggers", !NovaFreshness.mayTrigger(unknownKind, now))

        // ---- 4. CONVERSATION ROAD ----
        check("label: empty when fresh", NovaFreshness.conversationLabel(fresh, now).isEmpty())
        val label = NovaFreshness.conversationLabel(
            NovaFreshness.stamp("plaid", NovaFreshness.KIND_CONNECTOR_STATE, now - 3 * H), now)
        check("label: names age, source, limit", label.contains("3 h") && label.contains("plaid") && label.contains("60 min"), label)
        check("label: unknown age speaks plainly", NovaFreshness.conversationLabel(noStamp, now).contains("age unknown"))

        // ---- 5. STALE-BLOCKED RECORD ----
        val rec = NovaFreshness.staleBlockedRecord("morning balance send",
            NovaFreshness.stamp("plaid", NovaFreshness.KIND_CONNECTOR_STATE, now - 3 * H), now)
        check("record: outcome", rec.optString("outcome") == "STALE-BLOCKED")
        check("record: action + source", rec.optString("action") == "morning balance send" && rec.optString("source") == "plaid")
        check("record: age + limit carried", rec.optLong("age_ms", -1) == 3 * H && rec.optLong("limit_ms", -1) == 60 * M)
        val recUnknown = NovaFreshness.staleBlockedRecord("hook act", noStamp, now)
        check("record: unstamped age reads unknown", recUnknown.optString("age_ms") == "unknown")
        val notice = NovaFreshness.staleBlockedNotice("morning balance send",
            NovaFreshness.stamp("plaid", NovaFreshness.KIND_CONNECTOR_STATE, now - 3 * H), now)
        check("notice: names the block, age and source", notice.contains("Stale-blocked") && notice.contains("plaid") && notice.contains("3 h"), notice)

        // ---- 6. DOCS == CODE ----
        fun doc(rel: String) = File(docsDir, rel).readText()
        val limitChecks = listOf(
            Triple("contracts/connectors/plaid.md", "connector_state", 60 * M),
            Triple("contracts/connectors/plaid.md", "connector_records", 6 * H),
            Triple("contracts/connectors/agentmail.md", "connector_records", 6 * H),
            Triple("contracts/connectors/github.md", "connector_records", 6 * H),
            Triple("contracts/connectors/spotify.md", "connector_records", 6 * H),
            Triple("contracts/connectors/dropbox.md", "connector_records", 6 * H),
            Triple("contracts/connectors/zoom.md", "connector_records", 6 * H),
            Triple("contracts/connectors/instagram.md", "connector_records", 6 * H),
            Triple("contracts/connectors/facebook.md", "connector_records", 6 * H),
            Triple("contracts/connectors/messenger.md", "connector_records", 6 * H),
            Triple("product/feeds.md", "feed_item", 24 * H),
            Triple("product/models-and-picker.md", "model_catalogue", 24 * H)
        )
        for ((rel, kind, ms) in limitChecks) {
            val text = doc(rel)
            check("docs==code: $rel names $kind", text.contains("`$kind`") && NovaFreshness.LIMITS_MS[kind] == ms)
        }
        val routines = doc("operations/routines-and-proactive.md")
        // Cleanup Class 5 (owner order 2026-11-24): the weather
        // kinds retired with the weather machinery — the two
        // docs==code legs that stood here are replaced by the
        // removal pin: neither kind stands in code or in its
        // former home document.
        check("removed: weather_current stands neither in code nor its home (cleanup Class 5, 2026-11-24)", !routines.contains("`weather_current`") && !NovaFreshness.LIMITS_MS.containsKey("weather_current"))
        check("removed: weather_forecast stands neither in code nor its home (cleanup Class 5, 2026-11-24)", !routines.contains("`weather_forecast`") && !NovaFreshness.LIMITS_MS.containsKey("weather_forecast"))

        // ---- 7. ONE HOME ----
        val barSentence = "stale data may never be the trigger"
        check("one home: the bar stands in routines-and-proactive.md", routines.lowercase().contains(barSentence))
        check("one home: STALE-BLOCKED named beside MISSED", routines.contains("STALE-BLOCKED") && routines.contains("MISSED"))
        var elsewhere = 0
        docsDir.walkTopDown().filter { it.isFile && it.name.endsWith(".md") && it.name != "routines-and-proactive.md" }
            .forEach { if (it.readText().lowercase().contains(barSentence)) elsewhere++ }
        check("one home: no second statement of the bar", elsewhere == 0, "found in $elsewhere other docs")

        // ---- 8. PLANNER ----
        fun bookRow(id: String, extra: JSONObject?): JSONObject {
            val o = JSONObject().put("id", id).put("text", "Book: call — Cust")
                .put("dueAt", now + 2 * NovaFreshness.DAY_MS).put("sourceRef", "cust/$id")
            if (extra != null) for (k in extra.keys()) o.put(k, extra.get(k))
            return o
        }
        val staleRow = bookRow("t-stale", JSONObject().put("retrieved_at", now - 7 * H)
            .put("source", "agentmail").put("kind", NovaFreshness.KIND_CONNECTOR_RECORDS))
        val r1 = NovaReminderPlanner.planBookDueReminders(JSONArray().put(staleRow), JSONArray(), now)
        check("planner: stale-stamped row not planned", r1.create.isEmpty())
        check("planner: counted skippedStale", r1.skippedStale == 1)
        val r2 = NovaReminderPlanner.planBookDueReminders(JSONArray().put(bookRow("t-plain", null)), JSONArray(), now)
        check("planner: unstamped (his own) row plans as before", r2.create.size == 1 && r2.skippedStale == 0)
        val freshRow = bookRow("t-fresh", JSONObject().put("retrieved_at", now - 1 * H)
            .put("source", "agentmail").put("kind", NovaFreshness.KIND_CONNECTOR_RECORDS))
        val r3 = NovaReminderPlanner.planBookDueReminders(JSONArray().put(freshRow), JSONArray(), now)
        check("planner: fresh-stamped row plans", r3.create.size == 1 && r3.skippedStale == 0)

        // ---- 9. TOOL-RESULT STAMP ----
        NovaStore.initForAccount(dir, "fxld5")
        val storeDir = NovaStore.currentFile()!!.parentFile!!
        val body = "balance read: 42.00"
        val wrote = NovaToolRecord.write(storeDir, "chat1", "call1", "plaid", body, ts = now)
        check("tool record: write lands", wrote)
        val raw = NovaToolRecord.recordFile(storeDir, "chat1", "call1").readText()
        val head = raw.lineSequence().first()
        check("tool record: header carries retrieved_at", head.contains("retrieved_at=$now"), head)
        check("tool record: header carries source", head.contains("source=plaid"), head)
        check("tool record: body reads back byte-identical", NovaToolRecord.read(storeDir, "chat1", "call1") == body)

        // ---- 10. SCHEDULER WIRING (source pins) ----
        val cron = File(srcDir, "NovaCron.kt").readText()
        check("wiring: NovaCron gates on dataFacts in the fire path", cron.contains("NovaFreshness.firstBlock(facts, now)"))
        check("wiring: cronStaleBlocked record key stands", cron.contains("STALE_BLOCKED_KEY = \"cronStaleBlocked\""))
        check("wiring: recordStaleBlocked stands", cron.contains("fun recordStaleBlocked"))
        check("wiring: blocked run is marked stale-blocked", cron.contains("\"stale-blocked\""))
        val planner = File(srcDir, "NovaReminderPlanner.kt").readText()
        check("wiring: planner counts skippedStale", planner.contains("skippedStale"))
        val record = File(srcDir, "NovaToolRecord.kt").readText()
        check("wiring: tool record stamps retrieved_at + source", record.contains("retrieved_at=" + '$' + "ts") && record.contains("source=" + '$' + "toolName"))
        val freshSrc = File(srcDir, "NovaFreshness.kt").readText()
        check("wiring: the verdict consults no model machinery", !freshSrc.contains("NovaBrains") && !freshSrc.contains("NovaCron"))

        println("VCLD5 $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
