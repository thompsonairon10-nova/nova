package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Vc116SelfFilingFixture — host proof for vc116 (the
 * cabinet), Track E suite 3: session-end self-filing.
 *
 * Uses the Vc97ChatSummaryFixture temp-store idiom:
 * NovaStore.init on a temp dir, NovaChat.chats() over the
 * loaded store, and NovaJournal.entries() for the journal
 * legs — NovaJournal.write (and therefore every filing
 * journal line) lands on the LOADED NovaStore root, so the
 * store driven here IS the loaded root, exactly as in
 * production. Fake FilingProvider objects return canned
 * replies; NovaChatSummaries.convert is driven the way the
 * Vc97 fixture drives it (fake SummaryProvider, no publish
 * seam).
 *
 *  S1 fileChat files a live chat: facts + decisions land
 *     as ordinary memories with "session-filing"
 *     provenance, the chat gains its cabinet, one filed
 *     journal line with the exact counts.
 *  S2 the startup pass files NOTHING (memory build 52
 *     re-pin, owner's MEMORY LAW 2026-11-22 18:46 EST:
 *     automatic filing is gone — runStartupPass is the
 *     label backfill only, and an unfiled chat stays
 *     unfiled until his word files it).
 *  S3 dedupe: filing skips what conversion already filed
 *     (case/whitespace variants); conversion skips what
 *     filing already filed, files its decisions too, and
 *     removes the chat's cabinet.
 *  S4 failure ladder: provider null / unparseable /
 *     refusal — nothing written, chat byte-identical, one
 *     blocked- journal line each.
 *  S5 a session-filed fact is an ordinary record under
 *     the permanent budget (demote + re-promote).
 *  S6 source pins: NO automatic trigger stands (memory
 *     build 52 re-pin — the switchChat enqueue and the
 *     chat-summary startup thread are gone; the labels
 *     thread remains), and retrieval's independence.
 *
 * Usage: Vc116SelfFilingFixture <tempdir> <treeRoot>
 */
object Vc116SelfFilingFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, ok: Boolean, detail: Any? = "") {
        if (ok) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    private fun finish() {
        println("VC116-SELF-FILING: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    private fun treeRoot(args: Array<String>): File? {
        val candidates = ArrayList<File>()
        for (a in args) {
            candidates.add(File(a))
            candidates.add(File(a, "tree"))
        }
        candidates.add(File("."))
        candidates.add(File("tree"))
        for (cand in candidates) {
            if (File(cand, "project/src/com/nova/agent/NovaContext.kt").isFile) return cand
        }
        return null
    }

    private val DAY = 24L * 3600L * 1000L

    private fun msg(kind: String, text: String, ts: Long): JSONObject =
        JSONObject().put("id", novaNewId()).put("kind", kind).put("text", text).put("ts", ts)

    private fun chat(id: String, title: String, createdAt: Long, msgs: List<JSONObject>): JSONObject {
        val arr = JSONArray()
        msgs.forEach { arr.put(it) }
        return JSONObject()
            .put("id", id).put("title", title).put("messages", arr).put("createdAt", createdAt)
    }

    private fun memories(): JSONArray = NovaStore.store().optJSONArray("memories") ?: JSONArray()

    private fun memoriesFor(chatId: String): List<JSONObject> {
        val out = mutableListOf<JSONObject>()
        val mems = memories()
        for (i in 0 until mems.length()) {
            val m = mems.optJSONObject(i) ?: continue
            if (m.optString("chatId", "") == chatId) out.add(m)
        }
        return out
    }

    private fun journalEntries(kind: String, stage: String, needle: String): List<JSONObject> {
        val out = mutableListOf<JSONObject>()
        val entries = NovaJournal.entries()
        for (i in 0 until entries.length()) {
            val e = entries.optJSONObject(i) ?: continue
            if (e.optString("kind", "") == kind && e.optString("stage", "") == stage &&
                e.optString("text", "").contains(needle)
            ) out.add(e)
        }
        return out
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        val now = System.currentTimeMillis()

        NovaStore.init(dir)
        val store = NovaStore.store()
        val chats = NovaChat.chats()

        s1Section(store, chats, now)
        s2Section(store, chats, now)
        s3Section(store, chats, now)
        s4Section(store, chats, now)
        s5Section()
        s6Section(args)
        finish()
    }

    // ---------- S1: fileChat files a live chat ----------

    private fun s1Section(store: JSONObject, chats: JSONArray, now: Long) {
        val lastMsg = msg("nova", "Noted both.", now - 1000)
        val chatS1 = chat(
            "chat-s1", "Filing test chat", now - 3000,
            listOf(msg("user", "Hello, remember fact one and fact two.", now - 2000), lastMsg)
        )
        chats.put(chatS1)
        val provider = NovaCabinetFiling.FilingProvider { _, _ ->
            """{"l0":"Filing test chat label","l1":"Filing test chat overview","facts":["Fact one filed","Fact two filed"],"decisions":["Decision one filed"]}"""
        }
        val outcome = NovaCabinetFiling.fileChat(store, chatS1, provider)
        check("s1.fileChat-files", outcome == NovaCabinetFiling.FilingOutcome.FILED, outcome)
        val filed = memoriesFor("chat-s1").filter { it.optString("source", "") == "session-filing" }
        check("s1.facts-and-decisions-land-as-session-filing-memories",
            filed.map { it.optString("text", "") }.toSet() ==
                setOf("Fact one filed", "Fact two filed", "Decision one filed") &&
                filed.all { it.optString("chatTitle", "") == "Filing test chat" && it.optString("id", "").isNotEmpty() },
            filed.map { it.optString("text", "") }.toString())
        val cabinet = chatS1.optJSONObject("cabinet")
        check("s1.chat-gains-cabinet-through-the-last-message",
            cabinet != null && cabinet.optString("throughId", "") == lastMsg.optString("id", "") &&
                cabinet.optString("l0", "") == "Filing test chat label" &&
                cabinet.optString("l1", "") == "Filing test chat overview",
            cabinet?.toString())
        val filedLines = journalEntries("chat-filing", "filed", "chat-s1")
        check("s1.exactly-one-filed-journal-line-with-exact-counts",
            filedLines.size == 1 &&
                filedLines[0].optString("text", "")
                    .contains("Filing test chat (chat-s1): 2 facts, 1 decisions filed, 0 duplicates skipped"),
            filedLines.map { it.optString("text", "") }.toString())
    }

    // ---------- S2: the startup pass files NOTHING ----------
    // Memory build 52 re-pin (owner's MEMORY LAW, 2026-11-22
    // 18:46 EST): vc116's startup catch-up filing is removed
    // at the root — the pass is the record-label backfill
    // only. An unfiled chat with a willing provider stays
    // unfiled, gains no cabinet, and writes no memories.

    private fun s2Section(store: JSONObject, chats: JSONArray, now: Long) {
        val chatS2 = chat(
            "chat-s2", "Startup chat", now - 3000,
            listOf(
                msg("user", "A chat nobody switched away from.", now - 2000),
                msg("nova", "It waits for the startup pass.", now - 1000)
            )
        )
        chats.put(chatS2)
        val memsBefore = memories().length()
        val provider = NovaCabinetFiling.FilingProvider { _, _ ->
            """{"l0":"Startup chat label","l1":"Startup chat overview","facts":["Startup fact filed"],"decisions":[]}"""
        }
        val labelled = NovaCabinetFiling.runStartupPass(null, store, provider)
        check("s2.startup-pass-files-nothing-labels-only",
            chatS2.optJSONObject("cabinet") == null && memories().length() == memsBefore,
            "labelled=$labelled cabinet=${chatS2.optJSONObject("cabinet")} mems=${memories().length()} vs $memsBefore")
    }

    // ---------- S3: dedupe, both directions ----------

    private fun s3Section(store: JSONObject, chats: JSONArray, now: Long) {
        // (a) filing skips a fact conversion already filed,
        // under filingKey normalisation (case + whitespace).
        memories().put(
            JSONObject().put("id", "s3-seed").put("text", "The  Workshop Door is Eight Feet Wide")
                .put("ts", now).put("source", "chat-summary")
                .put("chatId", "chat-s3").put("chatTitle", "Dedupe chat").put("date", now)
        )
        val chatS3 = chat(
            "chat-s3", "Dedupe chat", now - 3000,
            listOf(
                msg("user", "The workshop door is eight feet wide.", now - 2000),
                msg("nova", "Measured and noted.", now - 1000)
            )
        )
        chats.put(chatS3)
        val provider = NovaCabinetFiling.FilingProvider { _, _ ->
            """{"l0":"Dedupe chat label","l1":"Dedupe chat overview","facts":["the workshop door is eight feet wide","A second new fact"],"decisions":[]}"""
        }
        val outcome = NovaCabinetFiling.fileChat(store, chatS3, provider)
        val keyCount = memoriesFor("chat-s3").count {
            NovaCabinetFiling.filingKey(it.optString("text", "")) ==
                NovaCabinetFiling.filingKey("the workshop door is eight feet wide")
        }
        val sessionFiled = memoriesFor("chat-s3").filter { it.optString("source", "") == "session-filing" }
        val filedLines = journalEntries("chat-filing", "filed", "chat-s3")
        check("s3.fileChat-skips-the-already-filed-fact",
            outcome == NovaCabinetFiling.FilingOutcome.FILED && keyCount == 1 &&
                sessionFiled.size == 1 && sessionFiled[0].optString("text", "") == "A second new fact" &&
                filedLines.size == 1 &&
                filedLines[0].optString("text", "").contains("1 facts, 0 decisions filed, 1 duplicates skipped"),
            "keyCount=$keyCount session=${sessionFiled.map { it.optString("text", "") }} lines=${filedLines.map { it.optString("text", "") }}")

        // (b) conversion of a session-filed chat: no
        // duplicates, decisions filed too, cabinet removed.
        val sixDays = now - 6 * DAY
        val chatS3b = chat(
            "chat-s3b", "Convert dedupe chat", sixDays - 1000,
            listOf(
                msg("user", "We settled the convert dedupe fact long ago.", sixDays - 500),
                msg("nova", "Settled.", sixDays)
            )
        )
        chats.put(chatS3b)
        val filingProvider = NovaCabinetFiling.FilingProvider { _, _ ->
            """{"l0":"Convert chat label","l1":"Convert chat overview","facts":["Convert dedupe fact"],"decisions":[]}"""
        }
        val filedOutcome = NovaCabinetFiling.fileChat(store, chatS3b, filingProvider)
        check("s3.session-filing-lands-before-conversion",
            filedOutcome == NovaCabinetFiling.FilingOutcome.FILED && chatS3b.optJSONObject("cabinet") != null,
            filedOutcome)
        val summaryProvider = NovaChatSummaries.SummaryProvider { _, _ ->
            NovaChatSummaries.Summary(
                "Convert chat topic",
                listOf("Convert decision new"),
                listOf("convert   dedupe FACT", "Convert brand new fact")
            )
        }
        val converted = NovaChatSummaries.convert(store, "chat-s3b", summaryProvider, null, now)
        val dedupeCount = memoriesFor("chat-s3b").count {
            NovaCabinetFiling.filingKey(it.optString("text", "")) ==
                NovaCabinetFiling.filingKey("Convert dedupe fact")
        }
        val newFact = memoriesFor("chat-s3b").firstOrNull { it.optString("text", "") == "Convert brand new fact" }
        val newDecision = memoriesFor("chat-s3b").firstOrNull { it.optString("text", "") == "Convert decision new" }
        check("s3.convert-files-no-duplicate-and-files-decisions-too",
            converted == NovaChatSummaries.Outcome.CONVERTED && dedupeCount == 1 &&
                newFact?.optString("source", "") == "chat-summary" &&
                newDecision?.optString("source", "") == "chat-summary",
            "converted=$converted dup=$dedupeCount")
        check("s3.convert-removes-the-cabinet",
            !chatS3b.has("cabinet") && chatS3b.optJSONObject("summary") != null,
            chatS3b.toString().take(200))
        check("s3.existingFiledKeys-sees-both-writers",
            NovaCabinetFiling.existingFiledKeys(store, "chat-s3b")
                .contains(NovaCabinetFiling.filingKey("Convert brand new fact")))
    }

    // ---------- S4: the failure ladder ----------

    private fun s4Section(store: JSONObject, chats: JSONArray, now: Long) {
        fun blockedCase(
            id: String,
            provider: NovaCabinetFiling.FilingProvider,
            expected: NovaCabinetFiling.FilingOutcome,
            expectedStage: String,
            name: String
        ) {
            val c = chat(
                id, "Blocked $id", now - 3000,
                listOf(
                    msg("user", "Content that must stay unfiled for $id.", now - 2000),
                    msg("nova", "Standing by.", now - 1000)
                )
            )
            chats.put(c)
            val before = c.toString()
            val memBefore = memories().length()
            val outcome = NovaCabinetFiling.fileChat(store, c, provider)
            check(
                name,
                outcome == expected && c.toString() == before &&
                    memories().length() == memBefore &&
                    journalEntries("chat-filing", expectedStage, id).size == 1,
                "outcome=$outcome memDelta=${memories().length() - memBefore} lines=${journalEntries("chat-filing", expectedStage, id).size}"
            )
        }
        blockedCase(
            "chat-s4a",
            NovaCabinetFiling.FilingProvider { _, _ -> null },
            NovaCabinetFiling.FilingOutcome.BLOCKED_PROVIDER, "blocked-provider",
            "s4.null-provider-blocks-provider-nothing-written"
        )
        blockedCase(
            "chat-s4b",
            NovaCabinetFiling.FilingProvider { _, _ -> "not json" },
            NovaCabinetFiling.FilingOutcome.BLOCKED_PARSE, "blocked-parse",
            "s4.unparseable-reply-blocks-parse-nothing-written"
        )
        blockedCase(
            "chat-s4c",
            NovaCabinetFiling.FilingProvider { _, _ -> """{"l0":"","l1":"","facts":[],"decisions":[]}""" },
            NovaCabinetFiling.FilingOutcome.BLOCKED_EMPTY, "blocked-empty",
            "s4.empty-extraction-blocks-empty-nothing-written"
        )
    }

    // ---------- S5: a filed fact under the budget ----------

    private fun s5Section() {
        val rec = memoriesFor("chat-s1").firstOrNull { it.optString("text", "") == "Fact one filed" }
        check("s5.session-filed-fact-found", rec != null)
        if (rec == null) return
        val id = rec.optString("id", "")
        val entries = NovaPermanentBudget.entries(memories(), null)
        check("s5.filed-fact-is-a-demotable-standing-entry",
            entries.any { it.id == id && it.standing && it.kind == NovaPermanentBudget.Kind.MEMORY },
            entries.map { it.id }.toString())
        val flipped = NovaPermanentBudget.applyDemotions(memories(), null, listOf(id))
        check("s5.budget-demotes-the-filed-fact",
            flipped == 1 && !rec.optBoolean("standing", true), "flipped=$flipped")
        check("s5.repromote-restores-the-filed-fact",
            NovaPermanentBudget.repromote(id) && rec.optBoolean("standing", false))
    }

    // ---------- S6: source pins ----------

    private fun s6Section(args: Array<String>) {
        val root = treeRoot(args)
        check("s6.tree-root-found", root != null)
        if (root == null) return
        val srcDir = File(root, "project/src/com/nova/agent")
        val chatSrc = File(srcDir, "NovaChat.kt").let { if (it.isFile) it.readText(Charsets.UTF_8) else "" }
        // Memory build 52 re-pin: the switch-away enqueue is
        // GONE — a switch files nothing (MEMORY LAW).
        check("s6.switchChat-enqueues-nothing",
            chatSrc.contains("fun switchChat(") && !chatSrc.contains("NovaCabinetFiling.enqueue"),
            "enqueue present=${chatSrc.contains("NovaCabinetFiling.enqueue")}")
        val filingSrc = File(srcDir, "NovaCabinetFiling.kt").let { if (it.isFile) it.readText(Charsets.UTF_8) else "" }
        check("s6.filing-has-no-enqueue-trigger",
            filingSrc.isNotEmpty() && !filingSrc.contains("fun enqueue"),
            "enqueue fun present=${filingSrc.contains("fun enqueue")}")
        val mainSrc = File(srcDir, "NovaMainActivity.kt").let { if (it.isFile) it.readText(Charsets.UTF_8) else "" }
        check("s6.main-activity-runs-the-labels-pass-only",
            mainSrc.contains("NovaCabinetFiling.runStartupPass") &&
                !mainSrc.contains("NovaChatSummaries.runPass"),
            "labels=${mainSrc.contains("NovaCabinetFiling.runStartupPass")} summaries=${mainSrc.contains("NovaChatSummaries.runPass")}")
        val retrievalSrc = File(srcDir, "NovaRetrieval.kt").let { if (it.isFile) it.readText(Charsets.UTF_8) else "" }
        check("s6.retrieval-does-not-depend-on-filing",
            retrievalSrc.isNotEmpty() && !retrievalSrc.contains("NovaCabinetFiling"))
    }
}
