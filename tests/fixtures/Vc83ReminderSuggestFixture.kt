package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Calendar

/**
 * Vc83ReminderSuggestFixture — host proof for vc83 items 3+5
 * (reminders for everything; she tells him what to say) and
 * the law placement of items 4+5, following the
 * Vc68DueDateFixture discipline:
 *  - field law (NovaReminderSource): a legacy record reads
 *    exactly as today (source "chat", no words, no
 *    suggestion) and reading never mutates it; write/read
 *    round-trips; blank writes remove keys; the reply cap
 *    is enforced at write;
 *  - fire composition: fireBody with no words is
 *    BYTE-IDENTICAL to the record's text (today's shade
 *    body); with words it appends the words block once;
 *    followUpLine composes the reminder, the quoted words,
 *    the per-source action line and the closing suggestion;
 *  - the due-date planner (NovaReminderPlanner): a dated
 *    open goal/idea plans once with the deterministic
 *    due-<id> and the 09:00-local fire time; re-planning is
 *    idempotent; done/undated plan nothing; a CANCELLED plan
 *    stays cancelled; a past fire time is counted
 *    skipped-past. (Calendar pings are NOT the planner's —
 *    NovaCalendarDoor.syncPing owns them; a source pin below
 *    keeps the planner calendar-free.)
 *  - the relay boundary at source level: NovaContext.kt
 *    carries no reference to the words keys at all (the
 *    behavioural pin — a loaded record composes
 *    byte-identically — lives in NotifyInFixture's vc83
 *    relay section);
 *  - instruction placement: the item-4/item-5 paragraphs
 *    stand in phone-core.txt (vc92, owner fix-everything order
 *    2026-11-19 + audit D-2: the nova-systems.md placement is
 *    deleted with the book), the
 *    compact forms in NovaFallback.LM_SYSTEM, the CORE
 *    sentences in nova-contract.txt, and NovaChat's creation
 *    path writes the fields through the field-law writers;
 *  - store survival: a sourced reminder with words survives
 *    the real NovaStore save → file path with every field
 *    intact, read back from disk.
 *
 * Usage: Vc83ReminderSuggestFixture <tempdir> [laneRoot]
 */
object Vc83ReminderSuggestFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun dayStart(offsetDays: Int): Long {
        val c = Calendar.getInstance()
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        c.add(Calendar.DAY_OF_YEAR, offsetDays)
        return c.timeInMillis
    }

    @JvmStatic
    fun main(args: Array<String>) {
        // ---------- field law ----------
        val legacy = JSONObject().put("id", "r0").put("type", "reminder").put("text", "Legacy").put("status", "scheduled")
        val legacyKeys = legacy.length()
        check(
            "field law: a legacy record reads as today (chat, no words, no suggestion, unfired, unfollowed)",
            NovaReminderSource.readSource(legacy) == "chat" &&
                NovaReminderSource.readSourceRef(legacy).isEmpty() &&
                NovaReminderSource.readSuggestedReply(legacy).isEmpty() &&
                NovaReminderSource.readSuggestion(legacy).isEmpty() &&
                NovaReminderSource.readFiredAt(legacy) == 0L &&
                !NovaReminderSource.isFollowedUp(legacy)
        )
        check("field law: reading never mutates the record", legacy.length() == legacyKeys)

        val rec = JSONObject().put("id", "r1").put("type", "reminder").put("text", "Reply to Sam")
        NovaReminderSource.writeSource(rec, "sms", "notif-key-1")
        NovaReminderSource.writeSuggestedReply(rec, "  Sounds good — see you at 7.  ")
        NovaReminderSource.writeSuggestion(rec, "call him if he doesn't answer")
        check(
            "field law: write/read round-trip (words trimmed)",
            NovaReminderSource.readSource(rec) == "sms" &&
                NovaReminderSource.readSourceRef(rec) == "notif-key-1" &&
                NovaReminderSource.readSuggestedReply(rec) == "Sounds good — see you at 7." &&
                NovaReminderSource.readSuggestion(rec) == "call him if he doesn't answer"
        )
        NovaReminderSource.writeSuggestedReply(rec, "   ")
        NovaReminderSource.writeSuggestion(rec, null)
        NovaReminderSource.writeSource(rec, "sms", " ")
        check(
            "field law: blank writes REMOVE the keys (no empty residue)",
            !rec.has("suggestedReply") && !rec.has("suggestion") && !rec.has("sourceRef")
        )
        val capped = JSONObject()
        NovaReminderSource.writeSuggestedReply(capped, "x".repeat(600))
        check(
            "field law: the reply cap is enforced at write",
            NovaReminderSource.readSuggestedReply(capped).length == NovaReminderSource.REPLY_CAP
        )
        val unknown = JSONObject()
        NovaReminderSource.writeSource(unknown, "carrier-pigeon", null)
        check("field law: an unknown source is stored as chat", NovaReminderSource.readSource(unknown) == "chat")

        // ---------- fire composition ----------
        val plain = JSONObject().put("text", "Take the bins out")
        check(
            "fire: no words → the shade body is byte-identical to the reminder text",
            NovaReminderSource.fireBody(plain) == "Take the bins out"
        )
        val withWords = JSONObject().put("text", "Reply to Sam")
        NovaReminderSource.writeSuggestedReply(withWords, "Sounds good — see you at 7.")
        check(
            "fire: words append the words block exactly once",
            NovaReminderSource.fireBody(withWords) == "Reply to Sam\nWords ready: “Sounds good — see you at 7.”"
        )

        // ---------- follow-up composition ----------
        check(
            "follow-up: a bare delivered reminder is one plain line",
            NovaReminderSource.followUpLine(plain) == "Reminder: Take the bins out"
        )
        val fu = JSONObject().put("text", "Reply to Sam")
        NovaReminderSource.writeSource(fu, "sms", "k1")
        NovaReminderSource.writeSuggestedReply(fu, "Sounds good — see you at 7.")
        NovaReminderSource.writeSuggestion(fu, "call him if he doesn't answer")
        val fuText = NovaReminderSource.followUpLine(fu)
        check(
            "follow-up: reminder + quoted words + the send-it road + the closing suggestion",
            fuText.startsWith("Reminder: Reply to Sam") &&
                fuText.contains("Words ready to send: “Sounds good — see you at 7.”") &&
                fuText.contains("Say “send it”") &&
                fuText.endsWith("Suggestion: call him if he doesn't answer")
        )
        val fuCall = JSONObject().put("text", "Call Mum back")
        NovaReminderSource.writeSource(fuCall, "call", "")
        NovaReminderSource.writeSuggestedReply(fuCall, "Hi Mum, returning your call.")
        check(
            "follow-up: a call's words are his script — she will not say them for him",
            NovaReminderSource.followUpLine(fuCall).contains("words for you to say on the call")
        )

        // ---------- the due-date planner ----------
        val now = dayStart(0) + 10L * 3_600_000L // today, 10:00 local
        val goals = JSONArray()
            .put(JSONObject().put("id", "g1").put("text", "Ship the report").put("dueAt", dayStart(1)))
            .put(JSONObject().put("id", "g2").put("text", "Done thing").put("dueAt", dayStart(1)).put("done", true))
            .put(JSONObject().put("id", "g3").put("text", "Undated thing"))
            .put(JSONObject().put("id", "g4").put("text", "Yesterday thing").put("dueAt", dayStart(-1)))
        val ideas = JSONArray()
            .put(JSONObject().put("id", "i1").put("text", "Try the market stall").put("dueAt", dayStart(2)))
        // vc88 RE-PIN (Change 6): the planner's signature lost
        // the tasks source and its existing-rows input is the
        // reminders[] array now — same cases, severed inputs.
        val plan1 = NovaReminderPlanner.planDueReminders(goals, ideas, JSONArray(), now)
        check(
            "planner: dated open records plan once — goal + idea, deterministic ids, 09:00 fire",
            plan1.create.size == 2 &&
                plan1.create.any { it.id == "due-g1" && it.source == "goal" && it.sourceRef == "g1" && it.fireAt == dayStart(1) + NovaReminderPlanner.DUE_FIRE_OFFSET_MS } &&
                plan1.create.any { it.id == "due-i1" && it.source == "idea" && it.fireAt == dayStart(2) + NovaReminderPlanner.DUE_FIRE_OFFSET_MS } &&
                plan1.skippedPast == 1
        )
        val existingAfter = JSONArray()
            .put(JSONObject().put("id", "due-g1").put("type", "reminder").put("status", "scheduled"))
            .put(JSONObject().put("id", "due-i1").put("type", "reminder").put("status", "scheduled"))
        val plan2 = NovaReminderPlanner.planDueReminders(goals, ideas, existingAfter, now)
        check(
            "planner: re-planning is idempotent (nothing new, existing counted)",
            plan2.create.isEmpty() && plan2.skippedExisting == 2
        )
        val existingCancelled = JSONArray()
            .put(JSONObject().put("id", "due-g1").put("type", "reminder").put("status", "cancelled"))
        val plan3 = NovaReminderPlanner.planDueReminders(goals, JSONArray(), existingCancelled, now)
        check(
            "planner: a cancelled plan stays cancelled — his no stands",
            plan3.create.none { it.id == "due-g1" } && plan3.skippedExisting == 1
        )

        // ---------- source pins: relay boundary + law placement + wiring ----------
        val lane = if (args.size > 1) File(args[1]) else File(System.getProperty("user.home"), "workspace/nova-vc83")
        val srcRoot = File(lane, "project/src/com/nova/agent")
        val ctxSrc = File(srcRoot, "NovaContext.kt").readText(Charsets.UTF_8)
        check(
            "relay boundary (source): NovaContext carries no reference to the words keys",
            !ctxSrc.contains("suggestedReply") && !ctxSrc.contains("readSuggestion")
        )
        check(
            "relay boundary (source): the struck J7R closing text is gone",
            !ctxSrc.contains("say the word and I'll take the reply") && !ctxSrc.contains("clear what's clearable")
        )
        val plannerSrc = File(srcRoot, "NovaReminderPlanner.kt").readText(Charsets.UTF_8)
        check(
            "planner (source): no calendar leg — calendar pings are NovaCalendarDoor's alone",
            !plannerSrc.contains("planCalendarReminders")
        )
        val phoneCore = File(lane, "project/assets/phone-core.txt").readText(Charsets.UTF_8)
        // vc92 gate correction, pre-freeze (owner fix-everything
        // order 2026-11-19 + audit D-2): the nova-systems leg of
        // this placement loop is retired with the deleted book —
        // the duties are pinned in the live core alone.
        for ((label, text) in listOf("phone-core" to phoneCore)) {
            check(
                "law placement ($label): the closing-suggestion + standing-watch + ready-words duties stand",
                text.contains("every report closes with one") &&
                    text.contains("standing watch over the owner's goals and ideas") &&
                    text.contains("she tells the owner what to say") &&
                    text.contains("the actual words")
            )
            check(
                "law placement ($label): the plain-relay amendment stands on the Notifications paragraph",
                text.contains("the telling itself, the relay of what came in, is PLAIN")
            )
        }
        val fallbackSrc = File(srcRoot, "NovaFallback.kt").readText(Charsets.UTF_8)
        check(
            "law placement (fallback floor): LM_SYSTEM carries the compact forms",
            fallbackSrc.contains("Close every report of finished work") &&
                fallbackSrc.contains("give him the actual words")
        )
        val contract = File(lane, "project/assets/nova-contract.txt").readText(Charsets.UTF_8)
        check(
            "law placement (contract): both CORE sentences stand",
            contract.contains("Every report of finished work closes with one suggestion") &&
                contract.contains("give them the actual words, ready to send or say as-is")
        )
        val chatSrc = File(srcRoot, "NovaChat.kt").readText(Charsets.UTF_8)
        check(
            "wiring (source): the creation path writes the fields through the field-law writers",
            chatSrc.contains("NovaReminderSource.writeSource") &&
                chatSrc.contains("NovaReminderSource.writeSuggestedReply")
        )
        check(
            "wiring (source): the planner seat + drain stand in NovaChat",
            chatSrc.contains("syncPlannedReminders") && chatSrc.contains("surfaceReminderFollowUps")
        )

        // ---------- store survival ----------
        val dir = File(args[0])
        dir.mkdirs()
        File(dir, "nova_store").mkdirs()
        NovaStore.init(dir)
        // vc88 RE-PIN (Change 6): the survival row rides the
        // reminders[] array — the tracked array it rode is
        // removed with the tasks layer.
        val tracked = NovaStore.root().optJSONArray("reminders")
            ?: JSONArray().also { NovaStore.root().put("reminders", it) }
        val saved = JSONObject().put("id", "vc83-s1").put("type", "reminder").put("text", "Reply to Sam")
            .put("status", "scheduled").put("fireAt", now + 3_600_000L).put("ts", now)
        NovaReminderSource.writeSource(saved, "email", "msg-42")
        NovaReminderSource.writeSuggestedReply(saved, "Sounds good — see you at 7.")
        NovaReminderSource.writeSuggestion(saved, "call him if he doesn't answer")
        tracked.put(saved)
        NovaStore.saveNow()
        val fileRoot = JSONObject(File(File(dir, "nova_store"), "nova_state_v1.json").readText(Charsets.UTF_8))
        var diskRow: JSONObject? = null
        val diskTracked = fileRoot.optJSONArray("reminders") ?: JSONArray()
        for (i in 0 until diskTracked.length()) {
            val o = diskTracked.optJSONObject(i) ?: continue
            if (o.optString("id") == "vc83-s1") diskRow = o
        }
        check(
            "store survival: the sourced reminder reaches disk with every field intact",
            diskRow != null &&
                NovaReminderSource.readSource(diskRow!!) == "email" &&
                NovaReminderSource.readSourceRef(diskRow!!) == "msg-42" &&
                NovaReminderSource.readSuggestedReply(diskRow!!) == "Sounds good — see you at 7." &&
                NovaReminderSource.readSuggestion(diskRow!!) == "call him if he doesn't answer"
        )

        if (failures == 0) {
            println("VC83 REMINDER/SUGGEST FIXTURE: ALL PASS")
        } else {
            println("VC83 REMINDER/SUGGEST FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
