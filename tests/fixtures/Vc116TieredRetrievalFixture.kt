package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Vc116TieredRetrievalFixture — host proof for vc116 (the
 * cabinet), Track E suite 2: tiered retrieval.
 *
 * Drives NovaRetrieval the way Vc108SessionSearchFixture
 * drives its stages — the pure stage seams over explicit
 * arrays, the dir-based store file for the follow-up read,
 * and the loaded store (NovaStore.init) for the tool-record
 * contract doors, whose home resolves from the loaded store.
 *
 *  T1 pass 1 is title + L0 across chats in scan order: a
 *     converted chat whose L0 (its summary topic) carries
 *     the canary beats a later chat whose TITLE carries it.
 *  T2 a live chat hits on cabinet.l0 in pass 1 and on
 *     cabinet.l1 in pass 2, with nothing in title/messages.
 *  T3 chatSummaryRead: converted (rendered L1 + the export
 *     named as the full text), live cabinet, neither, huge.
 *  T4 an unlabelled store renders exactly as vc108 did.
 *  T5 a labelled memory hit leads with its L0, capped.
 *  T6 tool records: the results scan matches only the
 *     4,096-char body prefix; the follow-up read and the
 *     header-token listing still carry the whole record.
 *
 * Usage: Vc116TieredRetrievalFixture <tempdir> <treeRoot>
 */
object Vc116TieredRetrievalFixture {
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
        println("VC116-TIERED-RETRIEVAL: $passes passed, $failures failed")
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

    private fun write(f: File, body: String) {
        f.parentFile?.mkdirs()
        f.writeText(body, Charsets.UTF_8)
    }

    private fun msg(id: String, kind: String, text: String, ts: Long): JSONObject =
        JSONObject().put("id", id).put("kind", kind).put("text", text).put("ts", ts)

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        t1Section()
        t2Section()
        t3Section(dir)
        t4Section()
        t5Section()
        t6Section(dir)
        finish()
    }

    // ---------- T1: pass 1 title + L0, scan order ----------

    private fun t1Section() {
        val chats = JSONArray()
            .put(
                JSONObject().put("id", "chat-t1-a").put("title", "Planning notes").put("createdAt", 1000L)
                    .put(
                        "summary", JSONObject()
                            .put("topic", "quorix116 harvest schedule")
                            .put("decisions", JSONArray())
                            .put("facts", JSONArray().put("The field rows are planted"))
                            .put("summarizedAt", 2000L)
                    )
                    .put(
                        "messages", JSONArray().put(
                            msg("m-t1-a", "note", "Summary of this chat — the full transcript was retired.", 2000L)
                        )
                    )
            )
            .put(
                JSONObject().put("id", "chat-t1-b").put("title", "quorix116 chat title").put("createdAt", 3000L)
                    .put(
                        "messages", JSONArray()
                            .put(msg("m-t1-b1", "user", "A plain message with no token.", 3001L))
                            .put(msg("m-t1-b2", "nova", "A plain reply.", 3002L))
                    )
            )
        val hit = NovaRetrieval.chatsStage(chats)("quorix116")
        check("t1.pass1-l0-hit-beats-later-title-hit",
            hit != null && hit.stage == NovaRetrieval.Stage.ARCHIVE && hit.ref == "chat-t1-a",
            hit.toString())
        check("t1.hit-names-the-overview-follow-up",
            hit?.detail?.contains(" — overview on file: chatSummaryRead(chat-t1-a)") == true,
            hit?.detail)
    }

    // ---------- T2: live chat cabinet tiers ----------

    private fun t2Section() {
        val chats = JSONArray()
            .put(
                JSONObject().put("id", "chat-t2-l0").put("title", "Garden log").put("createdAt", 1000L)
                    .put(
                        "cabinet", JSONObject()
                            .put("l0", "tulipz116 planting rows")
                            .put("l1", "An overview of the garden work this spring.")
                    )
                    .put(
                        "messages", JSONArray()
                            .put(msg("m-t2-a", "user", "We worked in the garden today.", 1001L))
                            .put(msg("m-t2-b", "nova", "Logged.", 1002L))
                    )
            )
            .put(
                JSONObject().put("id", "chat-t2-l1").put("title", "Kitchen log").put("createdAt", 2000L)
                    .put(
                        "cabinet", JSONObject()
                            .put("l0", "kitchen notes")
                            .put("l1", "The marigz116 sowing calendar lives here.")
                    )
                    .put(
                        "messages", JSONArray()
                            .put(msg("m-t2-c", "user", "We cooked dinner today.", 2001L))
                            .put(msg("m-t2-d", "nova", "Logged.", 2002L))
                    )
            )
        val hitL0 = NovaRetrieval.chatsStage(chats)("tulipz116")
        check("t2.live-chat-hits-on-cabinet-l0-in-pass-1",
            hitL0 != null && hitL0.ref == "chat-t2-l0", hitL0.toString())
        val hitL1 = NovaRetrieval.chatsStage(chats)("marigz116")
        check("t2.live-chat-hits-on-cabinet-l1-in-pass-2",
            hitL1 != null && hitL1.ref == "chat-t2-l1" &&
                hitL1.detail.contains("marigz116") &&
                hitL1.detail.contains(" — overview on file: chatSummaryRead(chat-t2-l1)"),
            hitL1.toString())
    }

    // ---------- T3: chatSummaryRead ----------

    private fun t3Section(dir: File) {
        val storeC = File(dir, "storeC")
        storeC.mkdirs()
        val chats = JSONArray()
            .put(
                JSONObject().put("id", "chat-t3-conv").put("title", "Converted chat").put("createdAt", 1000L)
                    .put(
                        "summary", JSONObject()
                            .put("topic", "Converted topic line")
                            .put("decisions", JSONArray().put("Decided the roster"))
                            .put("facts", JSONArray().put("The roster has nine names"))
                            .put("summarizedAt", 2000L)
                    )
                    .put("messages", JSONArray().put(msg("m-t3-a", "note", "Summary note.", 2000L)))
            )
            .put(
                JSONObject().put("id", "chat-t3-live").put("title", "Live chat").put("createdAt", 3000L)
                    .put(
                        "cabinet", JSONObject()
                            .put("l0", "live label")
                            .put("l1", "Live overview text for the chat.")
                    )
                    .put("messages", JSONArray().put(msg("m-t3-b", "user", "Hello.", 3001L)))
            )
            .put(
                JSONObject().put("id", "chat-t3-plain").put("title", "Plain chat").put("createdAt", 4000L)
                    .put("messages", JSONArray().put(msg("m-t3-c", "user", "Nothing filed here.", 4001L)))
            )
            .put(
                JSONObject().put("id", "chat-t3-huge").put("title", "Huge chat").put("createdAt", 5000L)
                    .put(
                        "cabinet", JSONObject()
                            .put("l0", "huge label")
                            .put("l1", "H".repeat(20_000))
                    )
                    .put("messages", JSONArray().put(msg("m-t3-d", "user", "A long chat.", 5001L)))
            )
        write(
            File(storeC, NovaStore.STORE_FILE),
            JSONObject().put("memories", JSONArray()).put("chats", chats).toString()
        )
        // The export index entry convert would have written:
        // its holds string names the chat as "(chat <id>)".
        NovaArchive.appendExportIndex(
            storeC, 1000L, "chat-transcript", "Converted chat.txt", "Converted chat",
            "chat transcript: Converted chat — 1 messages, 10 bytes (chat chat-t3-conv)", 10L
        )
        val conv = NovaRetrieval.chatSummaryRead(storeC, "chat-t3-conv")
        check("t3.converted-read-is-non-null-with-a-fact-line",
            conv != null && conv.contains("The roster has nine names") && conv.contains("Converted topic line"),
            conv?.take(200))
        check("t3.converted-read-names-the-exported-file-as-the-full-text",
            conv != null && conv.contains("Full text of this conversation (L2)") &&
                conv.contains("Converted chat.txt"),
            conv?.takeLast(300))
        check("t3.live-cabinet-read-returns-the-l1",
            NovaRetrieval.chatSummaryRead(storeC, "chat-t3-live") == "Live overview text for the chat.")
        check("t3.chat-with-neither-reads-null",
            NovaRetrieval.chatSummaryRead(storeC, "chat-t3-plain") == null &&
                NovaRetrieval.chatSummaryRead(storeC, "chat-nope") == null &&
                NovaRetrieval.chatSummaryRead(storeC, "../evil") == null)
        val huge = NovaRetrieval.chatSummaryRead(storeC, "chat-t3-huge")
        check("t3.huge-l1-read-is-bounded-with-the-cut-named",
            huge != null && huge.startsWith("H".repeat(100)) &&
                huge.contains("capped at 16384") &&
                huge.length <= NovaRetrieval.FOLLOWUP_READ_CAP + 128,
            huge?.length)
    }

    // ---------- T4: unlabelled store = vc108 forms ----------

    private fun t4Section() {
        val mems = JSONArray().put(
            JSONObject().put("id", "t4-mem").put("text", "The kettle is on the counter").put("ts", 1L)
        )
        val memHit = NovaRetrieval.memoryStage(mems, null)("kettle")
        check("t4.unlabelled-memory-detail-is-vc108-exact",
            memHit != null && memHit.detail == "In her memory: The kettle is on the counter",
            memHit?.detail)

        val chats = JSONArray()
            .put(
                JSONObject().put("id", "chat-t4-conv").put("title", "Velvet workshop notes").put("createdAt", 1000L)
                    .put(
                        "summary", JSONObject()
                            .put("topic", "velvet curtain measurements for the studio")
                            .put("decisions", JSONArray().put("Order the velvet drapes"))
                            .put("facts", JSONArray().put("The velvet swatch is crimson"))
                            .put("summarizedAt", 2000L)
                    )
                    .put("messages", JSONArray().put(msg("m-t4-a", "note", "Summary note.", 2000L)))
            )
            .put(
                JSONObject().put("id", "chat-t4-live").put("title", "Weekend plans").put("createdAt", 3000L)
                    .put(
                        "messages", JSONArray()
                            .put(msg("m-t4-b", "user", "We picked the rope for the party", 3001L))
                            .put(msg("m-t4-c", "nova", "Noted.", 3002L))
                    )
            )
        val titleHit = NovaRetrieval.chatsStage(chats)("Velvet workshop")
        check("t4.title-hit-converted-detail-is-vc108-form-plus-overview-suffix",
            titleHit != null &&
                titleHit.detail == "In her conversations: a chat titled “Velvet workshop notes”" +
                " — its summary's topic: velvet curtain measurements for the studio" +
                " — overview on file: chatSummaryRead(chat-t4-conv)",
            titleHit?.detail)
        val liveHit = NovaRetrieval.chatsStage(chats)("Weekend plans")
        check("t4.title-hit-unlabelled-detail-is-vc108-byte-exact",
            liveHit != null &&
                liveHit.detail == "In her conversations: a chat titled “Weekend plans”",
            liveHit?.detail)
    }

    // ---------- T5: labelled memory hit ----------

    private fun t5Section() {
        val text = "Labelled record body about the harbour lights. " + "wave ".repeat(80) // > 240 chars
        val r = JSONObject().put("id", "t5-mem").put("text", text).put("ts", 1L)
        NovaCabinet.stampLabels(r, "Harbour lights record", null)
        check("t5.fixture-record-carries-a-valid-stored-l0",
            NovaCabinet.storedL0(r) == "Harbour lights record")
        val mems = JSONArray().put(r)
        val hit = NovaRetrieval.memoryStage(mems, null)("harbour")
        check("t5.labelled-hit-leads-with-l0-and-stays-capped",
            hit != null && hit.detail.length <= NovaRetrieval.DETAIL_CAP &&
                hit.detail.startsWith("In her memory: Harbour lights record — "),
            hit?.detail)
        check("t5.labelled-hit-detail-ends-with-the-ref-marker",
            hit?.detail?.contains("ref: t5-mem") == true, hit?.detail)
    }

    // ---------- T6: tool records, prefix-bounded scan ----------

    private fun t6Section(dir: File) {
        check("t6.results-prefix-constant-is-4096",
            NovaRetrieval.RESULTS_PREFIX_CHARS == 4_096, NovaRetrieval.RESULTS_PREFIX_CHARS)
        val world = File(dir, "worldT6")
        world.mkdirs()
        NovaStore.init(world)
        val storeDir = NovaStore.currentFile()!!.parentFile!!

        val deepBody = "shell ran the nightly build\n" +
            "log line filler ".repeat(340) + "DEEP-CANARY-116 at the tail"
        check("t6.deep-canary-sits-past-the-prefix",
            deepBody.indexOf("DEEP-CANARY-116") > NovaRetrieval.RESULTS_PREFIX_CHARS &&
                deepBody.length <= NovaRetrieval.FOLLOWUP_READ_CAP,
            deepBody.indexOf("DEEP-CANARY-116"))
        NovaToolRecord.write(storeDir, "chat-t6", "call-deep", "shell", deepBody, ts = 2_000L, liveChatId = "chat-t6")
        check("t6.deep-body-canary-does-not-content-hit-the-scan",
            NovaRetrieval.resultsStage(storeDir)("DEEP-CANARY-116") == null)

        val prefix = NovaToolRecord.readPrefix(storeDir, "chat-t6", "call-deep", NovaRetrieval.RESULTS_PREFIX_CHARS)
        check("t6.readPrefix-returns-prefix-body-and-header-chars",
            prefix != null && prefix.body.length == NovaRetrieval.RESULTS_PREFIX_CHARS &&
                !prefix.body.contains("DEEP-CANARY-116") && prefix.chars == deepBody.length,
            "body=${prefix?.body?.length} chars=${prefix?.chars}")

        val shallowBody = "shell ran a quick check: " + "p".repeat(75) + " SHALLOW-CANARY-116 done"
        check("t6.shallow-canary-sits-inside-the-prefix",
            shallowBody.indexOf("SHALLOW-CANARY-116") in 1 until NovaRetrieval.RESULTS_PREFIX_CHARS,
            shallowBody.indexOf("SHALLOW-CANARY-116"))
        NovaToolRecord.write(storeDir, "chat-t6", "call-shallow", "shell", shallowBody, ts = 3_000L, liveChatId = "chat-t6")
        val shallowHit = NovaRetrieval.resultsStage(storeDir)("SHALLOW-CANARY-116")
        check("t6.shallow-canary-content-hits-the-scan",
            shallowHit != null && shallowHit.stage == NovaRetrieval.Stage.ARCHIVE &&
                shallowHit.ref == "chat-t6/call-shallow",
            shallowHit.toString())

        check("t6.full-follow-up-read-returns-the-whole-body",
            NovaRetrieval.toolResultRead("chat-t6/call-deep") == deepBody)

        val listed = NovaToolRecord.listNewest(storeDir, 50)
        val deepEntry = listed.firstOrNull { it.toolCallId == "call-deep" }
        check("t6.listNewest-chars-come-from-the-header-token",
            deepEntry != null && deepEntry.chars == deepBody.length &&
                deepEntry.toolName == "shell" &&
                deepEntry.summaryLine == "shell ran the nightly build",
            deepEntry.toString())
    }
}
