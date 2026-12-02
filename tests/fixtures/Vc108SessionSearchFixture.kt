package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Vc108SessionSearchFixture — host proof for vc108 Mechanism 2
 * (SESSION SEARCH, gaps G1–G6; Track B §6 F-B1..F-B7, the
 * Vc97RetrievalFixture mould). The retrieval ORDER does not
 * change (memory → archive → export index → phone storage);
 * everything below lives inside stage 2 or as a follow-up read.
 *
 *  F-B1 (G1) CONVERSATIONS are a searchable class inside
 *      stage 2: a converted chat hits on its summary's topic /
 *      facts, a live chat hits on message text, a title hits
 *      first — probe shows MEMORY consulted first, storage
 *      untouched, hit = title + excerpt + chat-id ref, and no
 *      transcript rides the hit.
 *  F-B2 (G2) a converted chat's historyMessages carries
 *      exactly ONE opening summary reference block (the real
 *      NovaChatSummaries conversion shape), and none of the
 *      retired transcript's canary.
 *  F-B3 (G3) RESULTS are searchable inside stage 2: a planted
 *      NovaToolRecord record (the fixed contract layout
 *      <storeDir>/archive/tool-results/<chatId>/<toolCallId>.txt)
 *      resolves by its output's canary as an ARCHIVE hit with
 *      detail ≤ cap and ref = chatId/toolCallId; the bounded
 *      follow-up read returns the full output; an unknown ref
 *      reads as null.
 *  F-B4 (G4) grain: a 2,000-char memory hit's detail is ≤
 *      DETAIL_CAP and ends with the ref marker; the journal-
 *      detail follow-up read by key returns the raw lines for
 *      a summary hit's key and nothing for an unknown key; the
 *      snapshot-content follow-up read by id returns manifest
 *      + file list, nothing for an unknown or path-shaped id.
 *  F-B5 nothing old by default: a canary in a NON-active chat
 *      is absent from the active chat's historyMessages (and
 *      NovaContext.systemPrompt never reads the chats array —
 *      source pin, as systemPrompt needs an Android Context);
 *      the canary appears only when an explicit stage-2 search
 *      hit renders it.
 *  F-B6 (G5) also-found: a query matching both a memory and a
 *      snapshot answers with the MEMORY hit, and the also-found
 *      note names the later stage + title only — no second
 *      detail. Plus the filesSearch wiring greps.
 *  F-B7 (order regression) the vc97 probe checks retained
 *      (memory-only probe; all four stages in charter order,
 *      storage last; total miss probes all four), the grep
 *      proof that storageNameSearch is referenced only inside
 *      filesSearch's stage map, the G6 find-vs-read steer
 *      present in nova-contract.txt and (in its shipped form)
 *      in DEVICE_FILES_DESC, and the read_text offset wiring
 *      (both schemas + the filesReadText seam).
 *
 * Usage: Vc108SessionSearchFixture <tempdir> <treeRoot>
 */
object Vc108SessionSearchFixture {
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

    private fun write(f: File, body: String) {
        f.parentFile?.mkdirs()
        f.writeText(body, Charsets.UTF_8)
    }

    private val DAY = 24L * 3600L * 1000L

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        val tree = if (args.size > 1) File(args[1]) else File(".")
        val srcDir = File(tree, "project/src")
        val assetsDir = File(tree, "project/assets")

        // ================================================================
        // World A — dir-based store (the Vc97RetrievalFixture mould):
        // hand-written store file + archive files, counting storage.
        // ================================================================
        val storeA = File(dir, "storeA")
        val archiveA = File(storeA, "archive")
        val storageDir = File(dir, "storage")
        storageDir.mkdirs()

        val longMemory = "The zqxlong note: " + "filler ".repeat(300) // > 2,000 chars
        val chatsA = JSONArray()
            .put(
                JSONObject()
                    .put("id", "chat-conv").put("title", "Velvet workshop notes")
                    .put("createdAt", 1000L)
                    .put(
                        "summary", JSONObject()
                            .put("topic", "velvet curtain measurements for the studio")
                            .put("decisions", JSONArray().put("Order the velvet drapes"))
                            .put("facts", JSONArray().put("The velvet swatch is crimson"))
                            .put("summarizedAt", 2000L)
                    )
                    .put(
                        "messages", JSONArray().put(
                            JSONObject().put("id", "m-conv").put("kind", "note")
                                .put(
                                    "text",
                                    "Summary of this chat — the full transcript was retired and replaced by this summary.\n" +
                                        "Topic: velvet curtain measurements for the studio\n" +
                                        "Facts:\n- The velvet swatch is crimson"
                                )
                                .put("ts", 2000L).put("chatSummary", true)
                        )
                    )
            )
            .put(
                JSONObject()
                    .put("id", "chat-live").put("title", "Weekend plans")
                    .put("createdAt", 3000L)
                    .put(
                        "messages", JSONArray()
                            .put(JSONObject().put("id", "m-l1").put("kind", "user").put("text", "We picked the tangerine rope for the party").put("ts", 3001L))
                            .put(JSONObject().put("id", "m-l2").put("kind", "nova").put("text", "Noted — tangerine it is.").put("ts", 3002L))
                    )
            )
        write(
            File(storeA, NovaStore.STORE_FILE),
            JSONObject()
                .put(
                    "memories", JSONArray().put(
                        JSONObject().put("id", "fx-mem-long").put("text", longMemory).put("ts", 1L)
                    )
                )
                .put("actions", JSONArray())
                .put("chats", chatsA)
                .toString()
        )
        // Journal summary + raw detail beside it (NovaLog shapes).
        val journalKey = "build|IllegalStateException|plumotter failed at step #"
        write(
            File(archiveA, "journal/summary.json"),
            JSONObject().put(
                "entries", JSONArray().put(
                    JSONObject()
                        .put("key", journalKey)
                        .put("where", "build")
                        .put("sample", "IllegalStateException: plumotter failed at step 3")
                        .put("newest", "IllegalStateException: plumotter failed at step 9")
                        .put("count", 4L).put("firstSeen", 10L).put("lastSeen", 20L)
                )
            ).toString()
        )
        write(
            File(archiveA, "journal/raw.log"),
            "1000\tbuild\tIllegalStateException: plumotter failed at step 3\n" +
                "2000\tbuild\tIllegalStateException: plumotter failed at step 9\n" +
                "3000\tother\tRuntimeException: something else 5\n"
        )
        // Snapshot index: one grain-test snapshot, one that also
        // matches the long memory's token (F-B6).
        write(
            File(archiveA, "snapshots/index.json"),
            JSONObject().put(
                "entries", JSONArray()
                    .put(
                        JSONObject().put("id", "snap-fb4").put("ts", 1234L)
                            .put("name", "fb4 checkpoint").put("reason", "grain test").put("bytes", 10L)
                    )
                    .put(
                        JSONObject().put("id", "snap-zqx").put("ts", 2345L)
                            .put("name", "zqxlong checkpoint").put("reason", "run start").put("bytes", 10L)
                    )
            ).toString()
        )
        write(File(archiveA, "snapshots/snap-fb4/manifest.json"), "{\"name\":\"fb4 checkpoint\"}")
        write(File(archiveA, "snapshots/snap-fb4/store.json"), "{}")
        write(File(storageDir, "onyxheron108-notes.txt"), "the onyxheron108 notes\n")
        write(File(storageDir, "zqxlong-notes.txt"), "the zqxlong notes\n")

        var storageCalls = 0
        val storage: (String) -> NovaRetrieval.Hit? = { q ->
            storageCalls++
            val needle = q.lowercase()
            val found = storageDir.walkTopDown().firstOrNull {
                it.isFile && it.name.lowercase().contains(needle)
            }
            found?.let {
                NovaRetrieval.Hit(NovaRetrieval.Stage.STORAGE, it.name, it.absolutePath, it.absolutePath)
            }
        }
        val stagesA = NovaRetrieval.productionStages(storeA, storage)
        fun probeRun(q: String): Pair<NovaRetrieval.Hit?, List<NovaRetrieval.Stage>> {
            val probed = mutableListOf<NovaRetrieval.Stage>()
            val hit = NovaRetrieval.resolve(q, stagesA) { probed.add(it) }
            return hit to probed
        }
        val order = listOf(
            NovaRetrieval.Stage.MEMORY, NovaRetrieval.Stage.ARCHIVE,
            NovaRetrieval.Stage.EXPORT_INDEX, NovaRetrieval.Stage.STORAGE
        )

        // ---------- F-B1 (G1): conversations inside stage 2 ----------
        storageCalls = 0
        val (hitTitle, probeTitle) = probeRun("Velvet workshop")
        check("F-B1 title query resolves as an ARCHIVE (conversations) hit", hitTitle?.stage == NovaRetrieval.Stage.ARCHIVE)
        check("F-B1 title hit ref is the chat id", hitTitle?.ref == "chat-conv")
        check("F-B1 probe shows MEMORY consulted first, then ARCHIVE", probeTitle == order.take(2))
        check("F-B1 storage untouched", storageCalls == 0)

        val (hitSummary, _) = probeRun("crimson")
        check(
            "F-B1 converted chat hits on its summary (fact line), not a transcript",
            hitSummary?.stage == NovaRetrieval.Stage.ARCHIVE && hitSummary?.ref == "chat-conv" &&
                hitSummary?.detail?.contains("crimson") == true &&
                hitSummary?.detail?.contains("In her conversations") == true
        )
        check(
            "F-B1 summary hit carries no transcript dump (detail ≤ cap)",
            (hitSummary?.detail?.length ?: Int.MAX_VALUE) <= NovaRetrieval.DETAIL_CAP
        )

        val (hitLive, _) = probeRun("tangerine")
        // Reconciled (W3b, F-B1): the excerpt is the NEWEST matching
        // message. Track B §6 G1 bounds the message-text pass to the
        // newest 200 messages per chat "mirroring NovaScreens.kt:2287",
        // and that Search page scans messages newest-first, breaking
        // on the first match — so for "tangerine" the excerpt is
        // Nova's reply (the newest match), not the older user line.
        // The earlier expectation ("tangerine rope") contradicted
        // that design; the fixture moved, the production scan did not.
        check(
            "F-B1 live (unconverted) chat hits on message text (newest matching message is the excerpt)",
            hitLive?.stage == NovaRetrieval.Stage.ARCHIVE && hitLive?.ref == "chat-live" &&
                hitLive?.detail?.contains("tangerine it is") == true &&
                hitLive?.detail?.contains("tangerine rope") == false
        )

        // ---------- F-B4 (G4): grain + follow-up reads ----------
        val (hitLong, _) = probeRun("zqxlong")
        check("F-B4 long memory still resolves at MEMORY", hitLong?.stage == NovaRetrieval.Stage.MEMORY)
        check(
            "F-B4 memory hit detail is capped at DETAIL_CAP (was the full text before vc108)",
            (hitLong?.detail?.length ?: Int.MAX_VALUE) <= NovaRetrieval.DETAIL_CAP &&
                longMemory.length > 2_000
        )
        check(
            "F-B4 capped detail ends with the ref marker naming the way to the full text",
            hitLong?.detail?.contains("ref: fx-mem-long") == true
        )
        val (hitJournal, _) = probeRun("plumotter")
        check(
            "F-B4 journal summary hit carries its entry key for the follow-up read",
            hitJournal?.stage == NovaRetrieval.Stage.ARCHIVE &&
                hitJournal?.detail?.contains("[journal key: $journalKey]") == true
        )
        val detail = NovaErrorJournal.detail(storeA, journalKey)
        check(
            "F-B4 journal-detail read by key returns the raw lines (both occurrences, no strangers)",
            detail != null && detail.contains("step 3") && detail.contains("step 9") &&
                !detail.contains("something else")
        )
        check(
            "F-B4 journal-detail read for an unknown key returns nothing",
            NovaErrorJournal.detail(storeA, "build|Nope|nope") == null &&
                NovaRetrieval.journalDetailRead(storeA, "build|Nope|nope") == null
        )
        val snapRead = NovaRetrieval.snapshotRead(storeA, "snap-fb4")
        check(
            "F-B4 snapshot-content read by id returns manifest + file list (a read, not a restore)",
            snapRead != null && snapRead.contains("fb4 checkpoint") && snapRead.contains("store.json")
        )
        check(
            "F-B4 snapshot read for an unknown or path-shaped id returns nothing",
            NovaRetrieval.snapshotRead(storeA, "no-such-snap") == null &&
                NovaRetrieval.snapshotRead(storeA, "../storeA") == null
        )

        // ---------- F-B6 (G5): also-found note ----------
        val also = NovaRetrieval.alsoFound("zqxlong", stagesA, NovaRetrieval.Stage.MEMORY)
        val note = NovaRetrieval.alsoFoundNote(also)
        check(
            "F-B6 also-found names the later ARCHIVE stage + the snapshot's title",
            note.contains("her in-app logs/snapshots") && note.contains("zqxlong checkpoint")
        )
        check(
            "F-B6 also-found carries NO second detail (the snapshot's reason stays out)",
            !note.contains("run start")
        )
        check(
            "F-B6 also-found is empty when no later stage matches",
            NovaRetrieval.alsoFoundNote(
                NovaRetrieval.alsoFound("tangerine", stagesA, NovaRetrieval.Stage.ARCHIVE)
            ).isEmpty()
        )

        // ---------- F-B7 (order regression, vc97 probe checks retained) ----------
        storageCalls = 0
        val (_, probeMem) = probeRun("zqxlong")
        check("F-B7 (vc97 a) memory answer: probe shows MEMORY only", probeMem == listOf(NovaRetrieval.Stage.MEMORY))
        check("F-B7 (vc97 a) storage untouched", storageCalls == 0)
        storageCalls = 0
        val (hitStorage, probeStorage) = probeRun("onyxheron108")
        check(
            "F-B7 (vc97 d) storage-only answer: all four stages consulted in charter order, storage last",
            hitStorage?.stage == NovaRetrieval.Stage.STORAGE && probeStorage == order && storageCalls == 1
        )
        storageCalls = 0
        val (hitMiss, probeMiss) = probeRun("ghosttoken108")
        check(
            "F-B7 (vc97 e) total miss: null, all four stages probed in order",
            hitMiss == null && probeMiss == order && storageCalls == 1
        )

        val phoneToolsFile = File(srcDir, "com/nova/agent/NovaPhoneTools.kt")
        val phoneTools = if (phoneToolsFile.exists()) phoneToolsFile.readText(Charsets.UTF_8) else ""
        check("F-B7 NovaPhoneTools.kt present for the grep proofs", phoneToolsFile.exists())
        val storageNameLines = phoneTools.lines().filter { it.contains("storageNameSearch") }
        check(
            "F-B7 grep proof: storageNameSearch is referenced only inside filesSearch's stage map (its definition + the liveStages lambda)",
            storageNameLines.size == 2 && storageNameLines.all {
                it.contains("fun storageNameSearch") || it.contains("NovaRetrieval.liveStages(storeDir)")
            }
        )
        check(
            "F-B6 wiring grep: filesSearch appends the also-found note through NovaRetrieval.alsoFound",
            phoneTools.contains("NovaRetrieval.alsoFound(query, stages, hit.stage)") &&
                phoneTools.contains("NovaRetrieval.alsoFoundNote(")
        )
        val contractFile = File(assetsDir, "nova-contract.txt")
        val contract = if (contractFile.exists()) contractFile.readText(Charsets.UTF_8) else ""
        check(
            "F-B7 (G6) nova-contract.txt carries the find-vs-read steer",
            contract.contains("to FIND a thing, use search — memory first; files/read_text are for a path already known")
        )
        check(
            "F-B7 (G6) DEVICE_FILES_DESC carries its shipped find-vs-read steer",
            NovaPhoneTools.DEVICE_FILES_DESC.contains(
                "use this instead of listing directory after directory to hunt for something"
            )
        )
        check(
            "F-B7 (G4) read_text offset is wired in both device_files schemas and the read seam",
            phoneTools.contains(".put(\"offset\", intOa(") && phoneTools.contains(".put(\"offset\", intG())") &&
                phoneTools.contains("args.has(\"offset\")")
        )

        // ================================================================
        // World B — the live store (NovaStore.init): F-B3, F-B2, F-B5.
        // ================================================================
        val dirB = File(dir, "worldB")
        dirB.mkdirs()
        NovaStore.init(dirB)
        val storeDirB = NovaStore.currentFile()!!.parentFile!!

        // ---------- F-B3 (G3): results inside stage 2 ----------
        val recordBody = "shell ran: gradle assembleDebug\nBUILD-OK-1234 finished in 42s\n"
        write(File(storeDirB, "archive/tool-results/chat-fb3/call-fb3.txt"), recordBody)
        val probedB = mutableListOf<NovaRetrieval.Stage>()
        val hitResult = NovaRetrieval.resolve(
            "BUILD-OK",
            NovaRetrieval.productionStages(storeDirB, storage)
        ) { probedB.add(it) }
        check("F-B3 result canary resolves as an ARCHIVE (results) hit", hitResult?.stage == NovaRetrieval.Stage.ARCHIVE)
        check("F-B3 probe shows MEMORY consulted before ARCHIVE", probedB == order.take(2))
        check(
            "F-B3 hit is tool + one line + ref (chatId/toolCallId), detail ≤ cap",
            hitResult?.title == "shell" && hitResult?.ref == "chat-fb3/call-fb3" &&
                hitResult?.detail?.contains("BUILD-OK-1234") == true &&
                (hitResult?.detail?.length ?: Int.MAX_VALUE) <= NovaRetrieval.DETAIL_CAP
        )
        check(
            "F-B3 bounded follow-up read returns the FULL stored output",
            NovaRetrieval.toolResultRead("chat-fb3/call-fb3") == recordBody
        )
        check(
            "F-B3 follow-up read for an unknown ref returns nothing",
            NovaRetrieval.toolResultRead("chat-fb3/no-such-call") == null &&
                NovaRetrieval.toolResultRead("not-a-ref") == null
        )

        // ---------- F-B2 (G2) + F-B5: converted chat, live store ----------
        val now = System.currentTimeMillis()
        val sixDays = now - 6 * DAY
        fun msg(kind: String, text: String, ts: Long): JSONObject =
            JSONObject().put("id", novaNewId()).put("kind", kind).put("text", text).put("ts", ts)
        val chats = NovaChat.chats()
        chats.put(
            JSONObject().put("id", "chat-fb5").put("title", "Other chat").put("createdAt", sixDays)
                .put(
                    "messages", JSONArray()
                        .put(msg("user", "CANARY-HIDDEN-5522 must stay out of other chats", sixDays))
                        .put(msg("nova", "ok", sixDays))
                )
        )
        chats.put(
            JSONObject().put("id", "chat-fb2").put("title", "Velvet curtain chat").put("createdAt", sixDays - 1000)
                .put(
                    "messages", JSONArray()
                        .put(msg("user", "CANARY-RETIRE-9911 the old transcript text", sixDays - 500))
                        .put(msg("nova", "Noted — steel drapes." , sixDays))
                )
        )
        val outcome = NovaChatSummaries.convert(
            NovaStore.store(), "chat-fb2",
            NovaChatSummaries.SummaryProvider { _, _ ->
                NovaChatSummaries.Summary(
                    "velvet curtain measurements",
                    listOf("Order the drapes"),
                    listOf("The swatch is crimson")
                )
            },
            null, now
        )
        check("F-B2 the settled chat CONVERTS through the real seam", outcome == NovaChatSummaries.Outcome.CONVERTED)
        NovaStore.store().put("activeChatId", "chat-fb2")
        NovaChat.messages().put(msg("nova", "We decided the drapes.", now))
        NovaChat.messages().put(msg("user", "And the colour?", now))
        val history = NovaChat.historyMessages()
        var summaryBlocks = 0
        var canarySeen = false
        var hiddenSeen = false
        var summaryHasTopic = false
        for (i in 0 until history.length()) {
            val content = history.optJSONObject(i)?.optString("content", "") ?: ""
            if (content.contains("Summary of the earlier conversation in this chat")) {
                summaryBlocks++
                if (content.contains("velvet curtain measurements")) summaryHasTopic = true
            }
            if (content.contains("CANARY-RETIRE-9911")) canarySeen = true
            if (content.contains("CANARY-HIDDEN-5522")) hiddenSeen = true
        }
        check("F-B2 history carries EXACTLY ONE summary reference block", summaryBlocks == 1)
        check(
            "F-B2 the summary block is the OPENING entry and carries the summary topic",
            history.length() > 0 &&
                (history.optJSONObject(0)?.optString("content", "") ?: "")
                    .contains("Summary of the earlier conversation in this chat") && summaryHasTopic
        )
        check("F-B2 no retired-transcript canary rides the history", !canarySeen)
        check(
            "F-B2 post-conversion messages still ride after the block",
            history.length() == 2 &&
                (history.optJSONObject(1)?.optString("content", "") ?: "").contains("We decided the drapes.")
        )

        // ---------- F-B5: nothing old by default ----------
        check("F-B5 the non-active chat's canary is absent from the active chat's history", !hiddenSeen)
        val contextFile = File(srcDir, "com/nova/agent/NovaContext.kt")
        val contextSrc = if (contextFile.exists()) contextFile.readText(Charsets.UTF_8) else ""
        check(
            "F-B5 source pin: NovaContext (the systemPrompt assembly) never reads the chats array",
            contextFile.exists() && !contextSrc.contains("optJSONArray(\"chats\")")
        )
        val hitHidden = NovaRetrieval.chatsStage(NovaChat.chats())("CANARY-HIDDEN")
        check(
            "F-B5 the canary appears only after an explicit stage-2 search hit renders it",
            hitHidden != null && hitHidden.stage == NovaRetrieval.Stage.ARCHIVE &&
                hitHidden.ref == "chat-fb5" &&
                NovaRetrieval.describe(hitHidden).contains("CANARY-HIDDEN-5522")
        )

        if (failures == 0) {
            println("VC108 SESSION SEARCH FIXTURE: ALL PASS ($checks checks)")
        } else {
            println("VC108 SESSION SEARCH FIXTURE: $failures FAILURES of $checks checks")
            kotlin.system.exitProcess(1)
        }
    }
}
