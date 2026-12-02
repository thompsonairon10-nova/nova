package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Vc98ChatExportWireFixture — host proof for vc98 Lane W4
 * (DESIGN-VC98.md "W4 contract"): vc97's named PARTIAL —
 * chat export-before-conversion — is CLOSED at the wiring
 * level, not just at the seam Vc97ChatSummaryFixture proved.
 *
 *  (a) SOURCE PINS:
 *   - NovaMainActivity.kt contains NO bare
 *     NovaChatSummaries.runPass() call.
 *   - MEMORY BUILD 52 RE-PIN, pre-freeze (2026-11-22;
 *     gate-expectation fence in the lane's FENCE-RECORD.md):
 *     the owner's memory law (2026-11-22 18:46 EST — nothing
 *     files or converts automatically; saving happens only on
 *     his word) repealed the automatic STARTUP pass this
 *     fixture originally pinned, so the two startup-hook legs
 *     are re-aimed at the law's shape: NovaMainActivity
 *     invokes no summaries pass in any form, and the
 *     publisher-explicit wire stands at the pass itself in
 *     NovaChatSummaries (the 4-arg runPass + the no-arg
 *     production form below), reached only when a save is
 *     asked for. The export-first substance is unchanged and
 *     is still proven at pass level in (b).
 *   - NovaChatSummaries' no-arg runPass() is export-first
 *     and FAIL-CLOSED (the W4 shape): it builds the
 *     publisher via NovaArchive.productionPublisher(
 *     NovaChat.appCtx) and, when no Context is reachable,
 *     substitutes a publisher whose publish throws
 *     IOException — conversion blocks as EXPORT_FAILED
 *     instead of proceeding unexported.
 *
 *  (b) PASS-LEVEL, in a temp dir (the Vc97ChatSummaryFixture
 *      idiom — NovaStore.init on a real store file, a fake
 *      provider, fake publishers):
 *   - runPass WITH a publisher converts a settled chat only
 *     after the transcript publishes + indexes: at publish
 *     time the chat still holds its full transcript; at
 *     provider (summarize) time — which convert reaches
 *     only after publish + index — exports.json already
 *     carries the kind "chat-transcript" entry AND the chat
 *     still holds its transcript. After the pass the entry
 *     stands, the summary replaced the transcript, and the
 *     published bytes are the full transcript.
 *   - A failing publisher leaves the transcript intact:
 *     EXPORT_FAILED, no summary, no new index entry.
 *
 * Usage: Vc98ChatExportWireFixture <tempdir> <treeRoot>
 */
object Vc98ChatExportWireFixture {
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

    private fun msg(kind: String, text: String, ts: Long): JSONObject =
        JSONObject().put("id", novaNewId()).put("kind", kind).put("text", text).put("ts", ts)

    private fun chat(id: String, title: String, createdAt: Long, msgs: List<JSONObject>): JSONObject {
        val arr = JSONArray()
        msgs.forEach { arr.put(it) }
        return JSONObject()
            .put("id", id).put("title", title).put("messages", arr).put("createdAt", createdAt)
    }

    private fun chatById(id: String): JSONObject? = NovaChat.chatById(id)

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        val root = File(args[1])

        // ---------- (a) source pins ----------
        val mainSrc = File(root, "project/src/com/nova/agent/NovaMainActivity.kt")
            .readText(Charsets.UTF_8)
        check(
            "vc98 wire: NovaMainActivity contains NO bare NovaChatSummaries.runPass() call",
            !mainSrc.contains("NovaChatSummaries.runPass()")
        )
        // MEMORY BUILD 52 RE-PIN (see the header note): the
        // memory law repealed the automatic startup pass; the
        // pins assert the law's shape instead — no startup
        // invocation in any form, and the publisher-explicit
        // wire standing at the pass itself.
        check(
            "vc98 wire: NovaMainActivity invokes NO summaries pass at startup in any form (memory law, 52: no automatic conversion)",
            !mainSrc.contains("NovaChatSummaries.runPass")
        )
        val summariesSrc = File(root, "project/src/com/nova/agent/NovaChatSummaries.kt")
            .readText(Charsets.UTF_8)
        check(
            "vc98 wire: the publisher-explicit wire stands at the pass itself — the 4-arg runPass takes the PublishSeam and the production form builds NovaArchive.productionPublisher",
            summariesSrc.contains("publish: PublishSeam?") &&
                summariesSrc.contains("NovaArchive.productionPublisher(NovaChat.appCtx)")
        )
        val noArgStart = summariesSrc.indexOf("fun runPass(): List<Pair<String, Outcome>>")
        val noArgBody = if (noArgStart >= 0) {
            summariesSrc.substring(noArgStart, minOf(summariesSrc.length, noArgStart + 1600))
        } else {
            ""
        }
        check(
            "vc98 wire: the no-arg runPass exists and builds its publisher via NovaArchive.productionPublisher(NovaChat.appCtx)",
            noArgStart >= 0 && noArgBody.contains("NovaArchive.productionPublisher(NovaChat.appCtx)")
        )
        check(
            "vc98 wire: the no-arg runPass is FAIL-CLOSED — its fallback publisher's publish throws IOException (no export door, no conversion)",
            noArgBody.contains("object : PublishSeam") &&
                noArgBody.contains("throw java.io.IOException(") &&
                noArgBody.contains("No export door is reachable")
        )
        val archiveSrc = File(root, "project/src/com/nova/agent/NovaArchive.kt")
            .readText(Charsets.UTF_8)
        check(
            "vc98 wire: NovaArchive.productionPublisher is the MediaStore door (the one production publisher)",
            archiveSrc.contains("fun productionPublisher(ctx: Context): Publisher = MediaStorePublisher(ctx)")
        )

        // ---------- (b) pass-level: export + index BEFORE replacement ----------
        val now = System.currentTimeMillis()
        val sixDays = now - 6 * DAY
        val oneDay = now - 1 * DAY

        NovaStore.init(dir)
        val store = NovaStore.store()
        val storeDir = NovaStore.currentFile()!!.parentFile!!
        val chats = NovaChat.chats()
        // A young main chat at [0] so the pass leaves it alone.
        chats.put(chat("chat-main", "Main chat", oneDay, listOf(msg("nova", "Standing main chat.", oneDay))))

        var publishedName = ""
        var publishedBytes = ""
        var messagesAtPublish = -1
        var indexHadEntryAtPublish: Boolean? = null
        val recordingPublish = object : NovaArchive.Publisher {
            override fun publish(displayName: String, mime: String, bytes: ByteArray): String {
                publishedName = displayName
                publishedBytes = String(bytes, Charsets.UTF_8)
                messagesAtPublish = chatById("chat-wire-a")?.optJSONArray("messages")?.length() ?: -1
                indexHadEntryAtPublish = NovaChatSummaries.readExportIndex(storeDir)
                    .any { it.optString("kind") == "chat-transcript" }
                val outDir = File(dir, "fake-exports").apply { mkdirs() }
                val f = File(outDir, displayName)
                f.writeBytes(bytes)
                return f.absolutePath
            }
        }
        var indexHadEntryAtSummarize: Boolean? = null
        var messagesAtSummarize = -1
        val orderingProvider = NovaChatSummaries.SummaryProvider { chatObj, _ ->
            // convert reaches the provider only AFTER publish
            // + index — capture the seam's state at that point.
            indexHadEntryAtSummarize = NovaChatSummaries.readExportIndex(storeDir)
                .any {
                    it.optString("kind") == "chat-transcript" &&
                        it.optString("displayName") == "Wire chat A"
                }
            messagesAtSummarize = chatObj.optJSONArray("messages")?.length() ?: -1
            NovaChatSummaries.Summary(
                "Wire chat A",
                listOf("Export first, always"),
                listOf("The transcript was exported before conversion")
            )
        }

        chats.put(
            chat(
                "chat-wire-a", "Wire chat A", sixDays - 1000,
                listOf(
                    msg("user", "Wire A first line, only in the transcript.", sixDays - 500),
                    msg("nova", "Wire A reply, also transcript-only.", sixDays)
                )
            )
        )
        val passA = NovaChatSummaries.runPass(store, orderingProvider, recordingPublish, now).toMap()
        check(
            "vc98 wire: runPass WITH a publisher CONVERTS the settled chat",
            passA["chat-wire-a"] == NovaChatSummaries.Outcome.CONVERTED
        )
        check(
            "vc98 wire: at publish time the chat still held its full transcript (2 messages) and the index entry did not exist yet",
            messagesAtPublish == 2 && indexHadEntryAtPublish == false &&
                publishedBytes.contains("Wire A first line, only in the transcript.") &&
                publishedBytes.contains("Wire A reply, also transcript-only.")
        )
        check(
            "vc98 wire: ORDERING — by summarize time (after publish + index, before replacement) exports.json already carried the chat-transcript entry and the transcript still stood",
            indexHadEntryAtSummarize == true && messagesAtSummarize == 2
        )
        val entryA = NovaChatSummaries.readExportIndex(storeDir)
            .firstOrNull { it.optString("kind") == "chat-transcript" }
        check(
            "vc98 wire: after the pass the exports.json chat-transcript entry stands (name/displayName/relativePath = the production door's folder)",
            entryA != null && entryA.optString("name") == publishedName &&
                entryA.optString("displayName") == "Wire chat A" &&
                entryA.optString("relativePath") == NovaArchive.EXPORT_RELATIVE_PATH &&
                entryA.optString("holds").contains("chat-wire-a")
        )
        val a = chatById("chat-wire-a")!!
        check(
            "vc98 wire: after export + index, the summary replaced the transcript (one summary note, summary object present)",
            a.has("summary") && a.optJSONArray("messages")?.length() == 1 &&
                a.optJSONArray("messages")?.optJSONObject(0)?.optBoolean("chatSummary") == true
        )

        // ---------- (b2) a failing publisher leaves the transcript intact ----------
        chats.put(
            chat(
                "chat-wire-b", "Wire chat B", sixDays - 1000,
                listOf(
                    msg("user", "Wire B must stay whole.", sixDays - 500),
                    msg("nova", "Wire B stays.", sixDays)
                )
            )
        )
        val failingPublish = object : NovaArchive.Publisher {
            override fun publish(displayName: String, mime: String, bytes: ByteArray): String =
                throw java.io.IOException("door is shut")
        }
        val indexBeforeB = NovaChatSummaries.readExportIndex(storeDir).size
        val passB = NovaChatSummaries.runPass(store, orderingProvider, failingPublish, now).toMap()
        val b = chatById("chat-wire-b")!!
        check(
            "vc98 wire: a FAILING publisher blocks conversion — EXPORT_FAILED, transcript intact, no summary, no new index entry",
            passB["chat-wire-b"] == NovaChatSummaries.Outcome.EXPORT_FAILED &&
                b.optJSONArray("messages")?.length() == 2 &&
                b.optJSONArray("messages")?.optJSONObject(0)?.optString("text") == "Wire B must stay whole." &&
                !b.has("summary") &&
                NovaChatSummaries.readExportIndex(storeDir).size == indexBeforeB
        )
        check(
            "vc98 wire: the failing pass leaves the already-converted chat and the young main chat alone",
            passB["chat-wire-a"] == NovaChatSummaries.Outcome.ALREADY_SUMMARIZED &&
                passB["chat-main"] == NovaChatSummaries.Outcome.NOT_SETTLED
        )

        println("VC98-CHATEXPORTWIRE: $checks checks, $failures failures")
        if (failures > 0) {
            println("VC98-CHATEXPORTWIRE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC98-CHATEXPORTWIRE: ALL PASS")
    }
}
