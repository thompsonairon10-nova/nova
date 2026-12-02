package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Vc97ChatSummaryFixture — host proof for vc97 Item 6
 * (Lane W6): settled chats older than 5 DAYS convert to her
 * summary; a chat with anything live is NEVER summarized.
 *
 * Drives the real seams in a temp dir (NovaStore.init on a
 * real store file, NovaChat.chats(), NovaJournal,
 * NovaChatExport.transcriptFor) with a fake provider and a
 * fake publisher:
 *  1. A settled 6-day-old chat converts WITH export-first:
 *     the publisher receives the FULL transcript while the
 *     chat still holds it, exports.json gains the
 *     "chat-transcript" entry BEFORE replacement, the record
 *     keeps id/title and gains lastActivity + the summary
 *     object, messages become the one summary note, the
 *     facts land in "memories" with provenance (chatId /
 *     chatTitle / date / source), the conversion is
 *     journalled, and the converted body is on disk.
 *  2. A 4-day-old chat does not convert.
 *  3. A 6-day-old chat with EACH live marker does not
 *     convert: unanswered user message, unanswered options
 *     card, live ref (runId), live state, live flag,
 *     compacting-note message, embedded job-card draft,
 *     store job-card draft (jobCards[]), unknown last
 *     activity, an explicit lastActivity newer than the
 *     messages — plus the session markers staged live on
 *     the ACTIVE chat (a parked NovaGate ask, a registered
 *     NovaPendingCards entry, an unsettled NovaAutoRun run).
 *  4. A failing publisher BLOCKS conversion (transcript
 *     intact, no summary, no memories, no index entry); a
 *     null provider does the same.
 *  5. Idempotent: an already-summarized chat never
 *     re-converts, and runPass leaves it (and the young
 *     chat) alone while converting a second settled chat.
 *  6. The converted chat is still LISTED (NovaChat.chats()
 *     + NovaPanelLogic.sideChats) and SEARCHABLE by title
 *     and by summary text through a search leg mirroring
 *     NovaScreens.searchInto's chat leg (title, then
 *     message text).
 *  7. Provider seams: the brain provider on host (no
 *     Context) returns null rather than throwing — blocked,
 *     never degraded; parseBrainSummary's three shapes; the
 *     marked extractive fallback's shape.
 *
 * Usage: Vc97ChatSummaryFixture <tempdir> <treeRoot>
 */
object Vc97ChatSummaryFixture {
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

    private val DAY = 24L * 3600L * 1000L
    private var now = 0L

    private fun msg(kind: String, text: String, ts: Long): JSONObject =
        JSONObject().put("id", novaNewId()).put("kind", kind).put("text", text).put("ts", ts)

    private fun chat(id: String, title: String, createdAt: Long, msgs: List<JSONObject>): JSONObject {
        val arr = JSONArray()
        msgs.forEach { arr.put(it) }
        return JSONObject()
            .put("id", id).put("title", title).put("messages", arr).put("createdAt", createdAt)
    }

    private fun chatById(id: String): JSONObject? = NovaChat.chatById(id)

    private fun memories(): JSONArray = NovaStore.store().optJSONArray("memories") ?: JSONArray()

    private fun journalHas(kind: String, stage: String, needle: String): Boolean {
        val entries = NovaJournal.entries()
        for (i in 0 until entries.length()) {
            val e = entries.optJSONObject(i) ?: continue
            if (e.optString("kind") == kind && e.optString("stage") == stage &&
                e.optString("text").contains(needle)
            ) return true
        }
        return false
    }

    /** The NovaScreens.searchInto chat leg, mirrored: title
     *  hit, else newest-200 message text hit. */
    private fun searchChats(store: JSONObject, query: String): List<String> {
        val q = query.trim().lowercase()
        val hits = mutableListOf<String>()
        val chats = store.optJSONArray("chats") ?: return hits
        for (i in 0 until chats.length()) {
            val c = chats.optJSONObject(i) ?: continue
            var hit = c.optString("title", "").lowercase().contains(q)
            if (!hit) {
                val msgs = c.optJSONArray("messages") ?: JSONArray()
                val from = maxOf(0, msgs.length() - 200)
                for (j in msgs.length() - 1 downTo from) {
                    val t = msgs.optJSONObject(j)?.optString("text", "") ?: ""
                    if (t.isNotEmpty() && t.lowercase().contains(q)) {
                        hit = true
                        break
                    }
                }
            }
            if (hit) hits.add(c.optString("id", ""))
        }
        return hits
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        now = System.currentTimeMillis()
        val sixDays = now - 6 * DAY
        val fourDays = now - 4 * DAY

        NovaStore.init(dir)
        val store = NovaStore.store()
        val storeDir = NovaStore.currentFile()!!.parentFile!!
        val chats = NovaChat.chats()

        // A main chat at [0] so the converted chat is a side chat.
        chats.put(chat("chat-main", "Main chat", sixDays, listOf(msg("nova", "Standing main chat.", sixDays))))

        val fakeSummary = NovaChatSummaries.Summary(
            "Garage door plan",
            listOf("Buy the steel door"),
            listOf("Door opening is 8ft wide", "Budget is 900 dollars")
        )
        val fakeProvider = NovaChatSummaries.SummaryProvider { _, _ -> fakeSummary }

        // ---------- 1. settled 6-day-old chat converts, export-first ----------
        chats.put(
            chat(
                "chat-a", "Garage door plan", sixDays - 1000,
                listOf(
                    msg("user", "The door opening is 8ft wide and the budget is 900 dollars.", sixDays - 500),
                    msg("nova", "Noted — steel door it is.", sixDays)
                )
            )
        )
        var publishedName = ""
        var publishedBytes = ""
        var messagesAtPublish = -1
        val fakePublish = object : NovaArchive.Publisher {
            override fun publish(displayName: String, mime: String, bytes: ByteArray): String {
                publishedName = displayName
                publishedBytes = String(bytes, Charsets.UTF_8)
                messagesAtPublish = chatById("chat-a")?.optJSONArray("messages")?.length() ?: -1
                val outDir = File(dir, "fake-exports").apply { mkdirs() }
                val f = File(outDir, displayName)
                f.writeBytes(bytes)
                return f.absolutePath
            }
        }
        check(
            "vc97 chatsummary: isSettled is TRUE for the settled 6-day-old chat (pure predicate)",
            NovaChatSummaries.isSettled(chatById("chat-a")!!, now)
        )
        val outcomeA = NovaChatSummaries.convert(store, "chat-a", fakeProvider, fakePublish, now)
        check("vc97 chatsummary: the settled 6-day-old chat CONVERTS", outcomeA == NovaChatSummaries.Outcome.CONVERTED)
        check(
            "vc97 chatsummary: export-first published the FULL transcript (both messages' text) under the .txt export name",
            publishedName == "Garage door plan.txt" &&
                publishedBytes.contains("The door opening is 8ft wide") &&
                publishedBytes.contains("steel door it is")
        )
        check(
            "vc97 chatsummary: the publish happened BEFORE replacement (the chat still held its 2 messages at publish time)",
            messagesAtPublish == 2
        )
        val index = NovaChatSummaries.readExportIndex(storeDir)
        val entry = index.firstOrNull { it.optString("kind") == "chat-transcript" }
        check(
            "vc97 chatsummary: exports.json gained the chat-transcript index entry via W3's writer (name/displayName/holds/bytes, relativePath = the door's folder)",
            entry != null && entry.optString("name") == "Garage door plan.txt" &&
                entry.optString("displayName") == "Garage door plan" &&
                entry.optString("holds").contains("Garage door plan") &&
                entry.optString("holds").contains("2 messages") &&
                entry.optInt("bytes") == publishedBytes.toByteArray(Charsets.UTF_8).size &&
                entry.optString("relativePath") == NovaArchive.EXPORT_RELATIVE_PATH
        )
        val a = chatById("chat-a")!!
        val summary = a.optJSONObject("summary")
        check(
            "vc97 chatsummary: the record keeps id/title, gains the explicit lastActivity, and the summary object carries topic/decisions/facts/summarizedAt/original counts",
            a.optString("id") == "chat-a" && a.optString("title") == "Garage door plan" &&
                a.optLong("lastActivity") == sixDays && summary != null &&
                summary.optString("topic") == "Garage door plan" &&
                summary.optJSONArray("decisions")?.optString(0) == "Buy the steel door" &&
                summary.optJSONArray("facts")?.length() == 2 &&
                summary.optLong("summarizedAt") == now &&
                summary.optInt("originalMessageCount") == 2 && summary.optInt("originalBytes") > 0
        )
        val aMsgs = a.optJSONArray("messages")
        check(
            "vc97 chatsummary: the transcript is REPLACED by the one summary note (chatSummary flag, topic + facts in its text, original texts gone)",
            aMsgs != null && aMsgs.length() == 1 &&
                aMsgs.optJSONObject(0)?.optString("kind") == "note" &&
                aMsgs.optJSONObject(0)?.optBoolean("chatSummary") == true &&
                aMsgs.optJSONObject(0)?.optString("text")?.contains("Garage door plan") == true &&
                aMsgs.optJSONObject(0)?.optString("text")?.contains("8ft wide") == true &&
                aMsgs.optJSONObject(0)?.optString("text")?.contains("The door opening is 8ft wide and the budget") != true
        )
        // vc116 GATE CORRECTION, pre-freeze (the cabinet, design
        // §5.4): convert now files the summary's DECISIONS as
        // memories too, with the same provenance, so chat-a's
        // memory set legitimately holds 3 records, not 2. This
        // leg's subject is the FACTS' landing + provenance — it
        // is re-scoped to the two fact texts, its assertions
        // unchanged in strength; the decision's own landing is
        // pinned by Vc116SelfFilingFixture S3.
        val factTexts = setOf("Door opening is 8ft wide", "Budget is 900 dollars")
        val factMems = mutableListOf<JSONObject>()
        for (i in 0 until memories().length()) {
            val m = memories().optJSONObject(i) ?: continue
            if (m.optString("chatId") == "chat-a" && factTexts.contains(m.optString("text"))) factMems.add(m)
        }
        check(
            "vc97 chatsummary: both facts land in memories with provenance (text, ts=now, source=chat-summary, chatId, chatTitle, date=lastActivity)",
            factMems.size == 2 &&
                factMems.map { it.optString("text") }.toSet() ==
                setOf("Door opening is 8ft wide", "Budget is 900 dollars") &&
                factMems.all {
                    it.optLong("ts") == now && it.optString("source") == "chat-summary" &&
                        it.optString("chatTitle") == "Garage door plan" && it.optLong("date") == sixDays &&
                        it.optString("id").isNotEmpty()
                }
        )
        check(
            "vc97 chatsummary: the conversion is journalled (kind chat-summary, stage converted, naming the chat)",
            journalHas("chat-summary", "converted", "chat-a")
        )
        val disk = JSONObject(NovaStore.currentFile()!!.readText(Charsets.UTF_8))
        var diskA: JSONObject? = null
        val diskChats = disk.optJSONArray("chats") ?: JSONArray()
        for (i in 0 until diskChats.length()) {
            val c = diskChats.optJSONObject(i) ?: continue
            if (c.optString("id") == "chat-a") diskA = c
        }
        check(
            "vc97 chatsummary: the converted body is ON DISK (summary object in the store file)",
            diskA?.optJSONObject("summary")?.optString("topic") == "Garage door plan"
        )

        // ---------- 2. a 4-day-old chat does not convert ----------
        chats.put(
            chat(
                "chat-young", "Young chat", fourDays,
                listOf(msg("user", "Recent thing.", fourDays - 500), msg("nova", "Recent reply.", fourDays))
            )
        )
        check(
            "vc97 chatsummary: isSettled is FALSE at 4 days, and convert returns NOT_SETTLED with the transcript intact",
            !NovaChatSummaries.isSettled(chatById("chat-young")!!, now) &&
                NovaChatSummaries.convert(store, "chat-young", fakeProvider, null, now) ==
                NovaChatSummaries.Outcome.NOT_SETTLED &&
                chatById("chat-young")!!.optJSONArray("messages")!!.length() == 2 &&
                !chatById("chat-young")!!.has("summary")
        )

        // ---------- 3. each live marker blocks a 6-day-old chat ----------
        fun liveCase(id: String, mutate: (JSONObject) -> Unit): JSONObject {
            val c = chat(
                id, "Live $id", sixDays - 1000,
                listOf(msg("user", "Old question for $id.", sixDays - 500), msg("nova", "Old reply for $id.", sixDays))
            )
            mutate(c)
            chats.put(c)
            return c
        }
        fun blocked(id: String): Boolean =
            NovaChatSummaries.convert(store, id, fakeProvider, null, now) ==
                NovaChatSummaries.Outcome.NOT_SETTLED &&
                chatById(id)!!.optJSONArray("messages")!!.length() >= 2 &&
                !chatById(id)!!.has("summary")

        val cUser = liveCase("chat-live-user") { c ->
            c.put("messages", JSONArray().put(msg("nova", "Old reply.", sixDays - 500)).put(msg("user", "Still waiting on this one.", sixDays)))
        }
        check(
            "vc97 chatsummary: LIVE marker unanswered-user-message blocks (last message is his, no reply recorded)",
            !NovaChatSummaries.isSettled(cUser, now) && blocked("chat-live-user")
        )
        val cOpts = liveCase("chat-live-options") { c ->
            val last = msg("nova", "Which one?", sixDays)
            last.put("options", JSONArray().put("Steel").put("Wood"))
            c.put("messages", JSONArray().put(msg("user", "Pick a door.", sixDays - 500)).put(last))
        }
        check(
            "vc97 chatsummary: LIVE marker unanswered-options-card blocks (options on the last message, no chosenOption)",
            !NovaChatSummaries.isSettled(cOpts, now) && blocked("chat-live-options")
        )
        val cRef = liveCase("chat-live-ref") { it.put("runId", "run-123") }
        check(
            "vc97 chatsummary: LIVE marker live-ref:runId blocks",
            !NovaChatSummaries.isSettled(cRef, now) && blocked("chat-live-ref")
        )
        val cState = liveCase("chat-live-state") { it.put("state", "running") }
        check(
            "vc97 chatsummary: LIVE marker live-state:state=running blocks",
            !NovaChatSummaries.isSettled(cState, now) && blocked("chat-live-state")
        )
        val cFlag = liveCase("chat-live-flag") { it.put("streaming", true) }
        check(
            "vc97 chatsummary: LIVE marker live-flag:streaming blocks",
            !NovaChatSummaries.isSettled(cFlag, now) && blocked("chat-live-flag")
        )
        val cCompacting = liveCase("chat-live-compacting") { c ->
            val mid = msg("note", "Compacting this chat…", sixDays - 250)
            mid.put("compactingNote", true)
            val arr = c.optJSONArray("messages")!!
            val rebuilt = JSONArray().put(arr.optJSONObject(0)).put(mid).put(arr.optJSONObject(1))
            c.put("messages", rebuilt)
        }
        check(
            "vc97 chatsummary: LIVE marker compacting-note-message blocks (a compaction element stands in the messages)",
            !NovaChatSummaries.isSettled(cCompacting, now) && blocked("chat-live-compacting")
        )
        val cJobMsg = liveCase("chat-live-jobmsg") { c ->
            val last = c.optJSONArray("messages")!!.optJSONObject(1)!!
            last.put("jobCard", JSONObject().put("state", "draft"))
        }
        check(
            "vc97 chatsummary: LIVE marker embedded-job-card-draft blocks (a message carries a draft jobCard)",
            !NovaChatSummaries.isSettled(cJobMsg, now) && blocked("chat-live-jobmsg")
        )
        val cJobStore = liveCase("chat-live-jobstore") { }
        val jobCards = store.optJSONArray("jobCards") ?: JSONArray().also { store.put("jobCards", it) }
        jobCards.put(JSONObject().put("cardId", "card-1").put("chatId", "chat-live-jobstore").put("state", "draft"))
        check(
            "vc97 chatsummary: LIVE marker job-card-draft blocks via the STORE net (the pure predicate alone is settled — convert's wider net is what holds it)",
            NovaChatSummaries.isSettled(cJobStore, now) && blocked("chat-live-jobstore")
        )
        val cUnknown = JSONObject().put("id", "chat-live-unknown").put("title", "No timestamps")
            .put("messages", JSONArray().put(JSONObject().put("id", "m1").put("kind", "nova").put("text", "Undated reply.")))
        chats.put(cUnknown)
        check(
            "vc97 chatsummary: LIVE by doubt — a chat with NO readable last activity never converts",
            !NovaChatSummaries.isSettled(cUnknown, now) &&
                NovaChatSummaries.convert(store, "chat-live-unknown", fakeProvider, null, now) ==
                NovaChatSummaries.Outcome.NOT_SETTLED &&
                !chatById("chat-live-unknown")!!.has("summary")
        )
        val cExplicit = liveCase("chat-live-explicit") { it.put("lastActivity", now - DAY) }
        check(
            "vc97 chatsummary: an explicit lastActivity (1 day ago) wins over 6-day-old messages and blocks",
            !NovaChatSummaries.isSettled(cExplicit, now) && blocked("chat-live-explicit")
        )

        // Session markers, staged live on the ACTIVE chat.
        val cActive = liveCase("chat-live-active") { }
        store.put("activeChatId", "chat-live-active")
        NovaPendingCards.register("fx-card-1", "approval", "Fixture waiting card")
        check(
            "vc97 chatsummary: LIVE session marker pending-card blocks the ACTIVE chat (registry entry waiting)",
            blocked("chat-live-active")
        )
        NovaPendingCards.clear("fx-card-1")
        val gateBox = arrayOfNulls<NovaGate.Verdict>(1)
        NovaGate.setMode("automation", "ask")
        val gateThread = Thread { gateBox[0] = NovaGate.awaitApproval("automation", "Fixture ask — chat summary") }
        gateThread.isDaemon = true
        gateThread.start()
        val gateDeadline = System.currentTimeMillis() + 10_000
        var gateParked = false
        while (System.currentTimeMillis() < gateDeadline) {
            if (NovaGate.pending.isNotEmpty()) {
                gateParked = true
                break
            }
            Thread.sleep(10)
        }
        check(
            "vc97 chatsummary: LIVE session marker gate-ask-pending blocks the ACTIVE chat (a NovaGate ask is parked)",
            gateParked && blocked("chat-live-active")
        )
        val askId = NovaGate.pending.firstOrNull()?.id ?: ""
        NovaGate.answer(askId, "deny")
        gateThread.join(10_000)
        val run = NovaAutoRun.beginRun("chat", "Fixture run — chat summary")
        check(
            "vc97 chatsummary: LIVE session marker autorun-in-flight blocks the ACTIVE chat (an unsettled run stands)",
            blocked("chat-live-active")
        )
        NovaAutoRun.settle(run, NovaAutoRun.State.DONE, "fixture done")
        store.put("activeChatId", "chat-main")

        // ---------- 4. failed export / failed provider block, transcript intact ----------
        chats.put(
            chat(
                "chat-exportfail", "Export fail chat", sixDays - 1000,
                listOf(msg("user", "Keep me whole.", sixDays - 500), msg("nova", "Kept.", sixDays))
            )
        )
        val failingPublish = object : NovaArchive.Publisher {
            override fun publish(displayName: String, mime: String, bytes: ByteArray): String =
                throw java.io.IOException("door is shut")
        }
        val memBefore = memories().length()
        val indexBefore = NovaChatSummaries.readExportIndex(storeDir).size
        check(
            "vc97 chatsummary: a FAILING publisher BLOCKS conversion — transcript intact, no summary, no memories, no new index entry, blocked attempt journalled",
            NovaChatSummaries.convert(store, "chat-exportfail", fakeProvider, failingPublish, now) ==
                NovaChatSummaries.Outcome.EXPORT_FAILED &&
                chatById("chat-exportfail")!!.optJSONArray("messages")!!.length() == 2 &&
                chatById("chat-exportfail")!!.optJSONArray("messages")!!.optJSONObject(0)!!.optString("text") == "Keep me whole." &&
                !chatById("chat-exportfail")!!.has("summary") &&
                memories().length() == memBefore &&
                NovaChatSummaries.readExportIndex(storeDir).size == indexBefore &&
                journalHas("chat-summary", "blocked-export", "chat-exportfail")
        )
        val nullProvider = NovaChatSummaries.SummaryProvider { _, _ -> null }
        check(
            "vc97 chatsummary: a provider that produces NO summary BLOCKS conversion — transcript intact",
            NovaChatSummaries.convert(store, "chat-exportfail", nullProvider, null, now) ==
                NovaChatSummaries.Outcome.PROVIDER_FAILED &&
                chatById("chat-exportfail")!!.optJSONArray("messages")!!.length() == 2 &&
                !chatById("chat-exportfail")!!.has("summary")
        )

        // ---------- 5. idempotent + runPass ----------
        check(
            "vc97 chatsummary: an already-summarized chat never re-converts (ALREADY_SUMMARIZED, summary + memories unchanged)",
            NovaChatSummaries.convert(store, "chat-a", fakeProvider, fakePublish, now) ==
                NovaChatSummaries.Outcome.ALREADY_SUMMARIZED &&
                chatById("chat-a")!!.optJSONObject("summary")!!.optLong("summarizedAt") == now &&
                memories().length() == memBefore
        )
        check(
            "vc97 chatsummary: converting an unknown chat id returns NOT_FOUND",
            NovaChatSummaries.convert(store, "chat-nope", fakeProvider, null, now) ==
                NovaChatSummaries.Outcome.NOT_FOUND
        )
        chats.put(
            chat(
                "chat-b", "Second settled chat", sixDays - 1000,
                listOf(msg("user", "Another old thread.", sixDays - 500), msg("nova", "Another old answer.", sixDays))
            )
        )
        val pass = NovaChatSummaries.runPass(store, fakeProvider, null, now).toMap()
        check(
            "vc97 chatsummary: runPass converts the second settled chat and leaves the summarized one and the young one alone",
            pass["chat-b"] == NovaChatSummaries.Outcome.CONVERTED &&
                pass["chat-a"] == NovaChatSummaries.Outcome.ALREADY_SUMMARIZED &&
                pass["chat-young"] == NovaChatSummaries.Outcome.NOT_SETTLED &&
                chatById("chat-b")!!.has("summary") &&
                chatById("chat-young")!!.optJSONArray("messages")!!.length() == 2
        )

        // ---------- 6. listed + searchable ----------
        check(
            "vc97 chatsummary: the converted chat stays LISTED (in NovaChat.chats() and in the panel's sideChats)",
            NovaChat.chats().let { arr ->
                (0 until arr.length()).any { arr.optJSONObject(it)?.optString("id") == "chat-a" }
            } && NovaPanelLogic.sideChats(NovaChat.chats()).any { it.optString("id") == "chat-a" }
        )
        check(
            "vc97 chatsummary: the converted chat is SEARCHABLE by title and by summary-only text (search leg: title, then message text)",
            searchChats(store, "Garage door plan").contains("chat-a") &&
                searchChats(store, "steel door").contains("chat-a") &&
                searchChats(store, "900 dollars").contains("chat-a")
        )

        // ---------- 7. provider seams ----------
        check(
            "vc97 chatsummary: the production brain provider on host (no Context) returns null — blocked, never degraded, never throws",
            NovaChatSummaries.BrainSummaryProvider.summarize(chatById("chat-young")!!, "anything") == null
        )
        val parsedJson = NovaChatSummaries.parseBrainSummary(
            "{\"topic\":\"Doors\",\"decisions\":[\"Buy steel\"],\"facts\":[\"8ft wide\"]}"
        )
        val parsedLines = NovaChatSummaries.parseBrainSummary(
            "TOPIC: Doors\nDECISIONS:\n- Buy steel\nFACTS:\n- 8ft wide"
        )
        check(
            "vc97 chatsummary: parseBrainSummary reads the JSON form and the TOPIC/DECISIONS/FACTS line form; empty reply is null",
            parsedJson != null && parsedJson.topic == "Doors" &&
                parsedJson.decisions == listOf("Buy steel") && parsedJson.facts == listOf("8ft wide") &&
                parsedLines != null && parsedLines.topic == "Doors" &&
                parsedLines.decisions == listOf("Buy steel") && parsedLines.facts == listOf("8ft wide") &&
                NovaChatSummaries.parseBrainSummary("   ") == null
        )
        val extractive = NovaChatSummaries.ExtractiveSummaryProvider.summarize(chatById("chat-young")!!, "")
        check(
            "vc97 chatsummary: the marked FALLBACK extractive provider yields a shape from the record alone (topic = title, facts = his lines)",
            extractive != null && extractive.topic == "Young chat" && extractive.facts == listOf("Recent thing.")
        )

        println("VC97-CHATSUMMARY: $checks checks, $failures failures")
        if (failures > 0) {
            println("VC97-CHATSUMMARY: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC97-CHATSUMMARY: ALL PASS")
    }
}
