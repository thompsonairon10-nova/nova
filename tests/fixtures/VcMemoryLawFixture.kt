package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Calendar

/**
 * VcMemoryLawFixture — host proof for memory build 52 (the
 * memory law + the delete flows + the storage pruning +
 * the carried-census ingest; owner's orders 2026-11-22
 * 18:46 / 19:12 / 20:38 EST; design: the lane's
 * INVESTIG-MEMORYLAW.md).
 *
 *  P  NovaMemoryPrune: the steps/episodes dedup, the
 *     attachment-text prune, the one-time migration —
 *     lossless for what she keeps, by construction.
 *  F  The save door's engine: fileChatDetailed files with
 *     counts on a good provider, and a blocked provider
 *     leaves the chat byte-identical (the delete flow's
 *     abort guarantee rests on exactly this).
 *  D  The delete-this-session flow at its seams, in the
 *     law's order: save → branch last two → delete → purge
 *     files; the filed substance stays in memory.
 *  V  Vault deletion: a day tab and forget-all remove
 *     records AND notes AND ledger entries, and reconcile
 *     does not adopt the deleted back. The MEMORY.md line
 *     scrub keeps hand-written lines.
 *  S  Old session files: the sweep sees dead chats' files
 *     only; the purge takes those and leaves live chats'.
 *  I  The carried census: INDEX.md distils (hashes
 *     dropped), files once per build, updates on a new
 *     build's index.
 *  G  Source pins: the doors and seams stand where the
 *     design put them.
 *
 * Usage: VcMemoryLawFixture <tempdir> <treeRoot>
 */
object VcMemoryLawFixture {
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
        println("VC-MEMORY-LAW: $passes passed, $failures failed")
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

    private fun msg(kind: String, text: String, ts: Long): JSONObject =
        JSONObject().put("id", novaNewId()).put("kind", kind).put("text", text).put("ts", ts)

    private fun dayTs(year: Int, month0: Int, day: Int): Long {
        val cal = Calendar.getInstance()
        cal.set(year, month0, day, 12, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val scratch = File(args.getOrNull(0) ?: "/tmp").apply { mkdirs() }
        pruneSection()
        val filesDir = File(scratch, "device").apply { mkdirs() }
        NovaStore.init(filesDir)
        filingSection()
        deleteFlowSection(filesDir)
        vaultSection(File(scratch, "vault-store").apply { mkdirs() })
        sweepSection(File(scratch, "sweep-store").apply { mkdirs() })
        ingestSection(File(scratch, "ingest-store").apply { mkdirs() })
        pinsSection(args)
        finish()
    }

    // ---------- P: the prune ----------

    private fun pruneSection() {
        // Steps beside episodes: the duplicate goes, the
        // superset stands byte-identical.
        val eps = JSONArray()
            .put(JSONObject().put("kind", "step").put("title", "Reading"))
            .put(JSONObject().put("kind", "thinking").put("text", "hmm"))
            .put(JSONObject().put("kind", "step").put("title", "Writing"))
        val steps = JSONArray()
            .put(JSONObject().put("kind", "step").put("title", "Reading"))
            .put(JSONObject().put("kind", "step").put("title", "Writing"))
        val both = JSONObject().put("id", "m1").put("steps", steps).put("episodes", eps)
        val epsBefore = both.optJSONArray("episodes").toString()
        check("p.dedup-drops-steps-keeps-episodes",
            NovaMemoryPrune.stripDuplicateSteps(both) && !both.has("steps") &&
                both.optJSONArray("episodes").toString() == epsBefore)
        val stepsOnly = JSONObject().put("id", "m2").put("steps", steps)
        check("p.steps-only-untouched",
            !NovaMemoryPrune.stripDuplicateSteps(stepsOnly) && stepsOnly.has("steps"))
        val emptyEps = JSONObject().put("id", "m3").put("steps", steps).put("episodes", JSONArray())
        check("p.empty-episodes-untouched",
            !NovaMemoryPrune.stripDuplicateSteps(emptyEps) && emptyEps.has("steps"))

        // Attachment prune: store-backed text goes (facts
        // kept), id-less text stays, caller unmutated.
        val rec = JSONObject()
            .put("id", "att-1").put("name", "notes.txt").put("text", "the whole file text")
            .put("files", JSONArray()
                .put(JSONObject().put("id", "att-2").put("name", "a.txt").put("text", "aaa"))
                .put(JSONObject().put("name", "b.txt").put("text", "bbb")))
        val pruned = NovaMemoryPrune.pruneAttachmentRecord(rec)
        check("p.attachment-store-backed-text-pruned",
            !pruned.has("text") && pruned.optInt("textTotal", 0) == "the whole file text".length &&
                !pruned.optJSONArray("files").optJSONObject(0).has("text") &&
                pruned.optJSONArray("files").optJSONObject(0).optInt("textTotal", 0) == 3,
            pruned.toString())
        check("p.attachment-id-less-text-kept",
            pruned.optJSONArray("files").optJSONObject(1).optString("text", "") == "bbb")
        check("p.attachment-caller-unmutated",
            rec.optString("text", "") == "the whole file text")

        // The migration over a synthetic store: both shapes
        // slimmed, the flag set, the second run a no-op.
        val chat = JSONObject().put("id", "c1").put("messages", JSONArray()
            .put(JSONObject(msg("nova", "answer", 1L).toString()).put("steps", steps).put("episodes", eps))
            .put(JSONObject().put("id", "m9").put("kind", "user").put("text", "hi")
                .put("attachment", JSONObject().put("id", "att-9").put("text", "payload text"))))
        val root = JSONObject().put("chats", JSONArray().put(chat))
        val rep = NovaMemoryPrune.runOnce(root)
        val msgs = chat.optJSONArray("messages")
        check("p.migration-slims-and-flags",
            rep.messagesTouched == 2 && rep.stepsDropped == 1 && rep.attachmentTextsPruned == 1 &&
                root.optBoolean(NovaMemoryPrune.PRUNE_FLAG, false) &&
                !msgs.optJSONObject(0).has("steps") && msgs.optJSONObject(0).has("episodes") &&
                !msgs.optJSONObject(1).optJSONObject("attachment").has("text"),
            rep.toString())
        val rep2 = NovaMemoryPrune.runOnce(root)
        check("p.migration-idempotent",
            rep2.messagesTouched == 0 && rep2.stepsDropped == 0 && rep2.attachmentTextsPruned == 0)
    }

    // ---------- F: the filing engine + the abort guarantee ----------

    private fun filingSection() {
        val store = NovaStore.store()
        val chats = NovaChat.chats()
        val chatF = JSONObject().put("id", "chat-f1").put("title", "Filing door chat")
            .put("createdAt", System.currentTimeMillis())
            .put("messages", JSONArray()
                .put(msg("user", "The door is eight feet wide.", System.currentTimeMillis() - 2000))
                .put(msg("nova", "Measured and noted.", System.currentTimeMillis() - 1000)))
        chats.put(chatF)
        val good = NovaCabinetFiling.FilingProvider { _, _ ->
            """{"l0":"Door chat","l1":"Overview","facts":["Fact one kept","Fact two kept"],"decisions":["Decision kept"]}"""
        }
        val memsBefore = (store.optJSONArray("memories")?.length() ?: 0)
        val res = NovaCabinetFiling.fileChatDetailed(store, chatF, good)
        val mems = store.optJSONArray("memories") ?: JSONArray()
        var provenance = 0
        for (i in 0 until mems.length()) {
            val m = mems.optJSONObject(i) ?: continue
            if (m.optString("chatId", "") == "chat-f1" && m.optString("source", "") == "session-filing") provenance++
        }
        check("f.fileChatDetailed-files-with-counts",
            res.outcome == NovaCabinetFiling.FilingOutcome.FILED && res.facts == 2 && res.decisions == 1 &&
                mems.length() == memsBefore + 3 && provenance == 3 && chatF.optJSONObject("cabinet") != null,
            "res=$res mems=${mems.length()} vs $memsBefore prov=$provenance")

        // A blocked provider: nothing written, chat identical
        // — the delete flow aborts on exactly this outcome.
        val chatB = JSONObject().put("id", "chat-f2").put("title", "Blocked chat")
            .put("createdAt", System.currentTimeMillis())
            .put("messages", JSONArray().put(msg("user", "Unsaveable words.", System.currentTimeMillis())))
        chats.put(chatB)
        val beforeStr = chatB.toString()
        val memsBeforeB = (store.optJSONArray("memories")?.length() ?: 0)
        val blocked = NovaCabinetFiling.FilingProvider { _, _ -> null }
        val resB = NovaCabinetFiling.fileChatDetailed(store, chatB, blocked)
        check("f.blocked-save-writes-nothing",
            resB.outcome == NovaCabinetFiling.FilingOutcome.BLOCKED_PROVIDER &&
                chatB.toString() == beforeStr &&
                (store.optJSONArray("memories")?.length() ?: 0) == memsBeforeB,
            "res=$resB")
    }

    // ---------- D: delete this session, at its seams ----------

    private fun deleteFlowSection(filesDir: File) {
        val store = NovaStore.store()
        val storeDir = File(filesDir, "nova_store")
        val now = System.currentTimeMillis()
        val chatD = JSONObject().put("id", "chat-d1").put("title", "Doomed session")
            .put("createdAt", now - 10_000)
            .put("messages", JSONArray()
                .put(msg("user", "First words.", now - 4000))
                .put(msg("nova", "First answer.", now - 3000))
                .put(msg("user", "Last words.", now - 2000))
                .put(msg("nova", "Last answer.", now - 1000)))
        NovaChat.chats().put(chatD)
        store.put("activeChatId", "chat-d1")
        // Its files: a tool result, an export entry, a draft.
        val trDir = File(NovaToolRecord.toolResultsDir(storeDir), "chat-d1").apply { mkdirs() }
        File(trDir, "call-1.txt").writeText("tool output", Charsets.UTF_8)
        NovaArchive.appendExportIndex(storeDir, now, "chat-transcript", "chat-d1.md", "chat-d1.md", "chat-d1", 42L)
        NovaArchive.appendExportIndex(storeDir, now, "chat-transcript", "other.md", "other.md", "chat-f1", 7L)
        NovaChat.saveComposerDraft("chat-d1", NovaComposerDraft.Entry("draft text", 0, "", now))

        // (1) Save.
        val provider = NovaCabinetFiling.FilingProvider { _, _ ->
            """{"l0":"Doomed","l1":"Overview","facts":["Substance kept"],"decisions":[]}"""
        }
        val res = NovaCabinetFiling.fileChatDetailed(store, chatD, provider)
        check("d.save-step-files", res.outcome == NovaCabinetFiling.FilingOutcome.FILED, "res=$res")
        // (2) Branch the last two.
        val branch = NovaChatExport.branchLastTwo()
        val bMsgs = branch.optJSONArray("messages")
        check("d.branch-carries-last-two-in-order",
            branch.optString("id", "") != "chat-d1" && bMsgs != null && bMsgs.length() == 2 &&
                bMsgs.optJSONObject(0).optString("text", "") == "Last words." &&
                bMsgs.optJSONObject(1).optString("text", "") == "Last answer." &&
                store.optString("activeChatId", "") == branch.optString("id", ""),
            "branch=${branch.optString("title", "")} msgs=${bMsgs?.length()}")
        // (3) Delete + draft clear + file purge.
        check("d.delete-removes-the-chat", NovaChat.deleteChat("chat-d1") && NovaChat.chatById("chat-d1") == null)
        NovaStore.mutate {
            NovaStore.store().put(
                NovaComposerDraft.STORE_KEY,
                NovaComposerDraft.clearEntry(NovaStore.store().optJSONObject(NovaComposerDraft.STORE_KEY), "chat-d1", System.currentTimeMillis())
            )
        }
        check("d.draft-cleared", NovaChat.composerDraft("chat-d1") == null)
        val purge = NovaSessionFiles.purgeChatFiles(storeDir, "chat-d1")
        val exportsLeft = NovaArchive.exports(storeDir)
        check("d.files-purged-others-stand",
            purge.toolResultFiles == 1 && purge.exportEntriesRemoved == 1 &&
                !trDir.exists() && exportsLeft.size == 1 && exportsLeft[0].optString("holds", "") == "chat-f1",
            "purge=$purge left=${exportsLeft.size}")
        // The substance the flow saved STAYS in memory.
        var substance = false
        val mems = store.optJSONArray("memories") ?: JSONArray()
        for (i in 0 until mems.length()) {
            val m = mems.optJSONObject(i) ?: continue
            if (m.optString("chatId", "") == "chat-d1" && m.optString("text", "") == "Substance kept") substance = true
        }
        check("d.filed-substance-stays", substance)
    }

    // ---------- V: vault deletion ----------

    private fun vaultSection(storeDir: File) {
        val d1 = dayTs(2026, 10, 20)
        val d2 = dayTs(2026, 10, 21)
        val d3 = dayTs(2026, 10, 22)
        fun mem(id: String, text: String, ts: Long) = JSONObject()
            .put("id", id).put("text", text).put("ts", ts).put("source", "chat-door")
        val root = JSONObject().put("memories", JSONArray()
            .put(mem("mem-d1", "Day one fact", d1))
            .put(mem("mem-d2a", "Day two fact A", d2))
            .put(mem("mem-d2b", "Day two fact B", d2))
            .put(mem("mem-d3", "Day three fact", d3)))
        val mig = NovaMemoryVault.migrate(storeDir, root)
        check("v.migration-stands",
            NovaMemoryVault.isMigrated(storeDir) && mig.failed == 0 &&
                NovaMemoryVault.scanKind(storeDir, "memory").size == 4,
            "mig=$mig")
        val rep = NovaMemoryVault.deleteMemories(storeDir, root, "2026-11-21")
        val leftIds = HashSet<String>()
        val left = root.optJSONArray("memories") ?: JSONArray()
        for (i in 0 until left.length()) leftIds.add(left.optJSONObject(i)?.optString("id", "") ?: "")
        val noteIds = NovaMemoryVault.scanKind(storeDir, "memory").map { it.id }.toSet()
        check("v.day-tab-deletes-records-and-notes",
            rep.removed == 2 && rep.notesDeleted == 2 &&
                leftIds == setOf("mem-d1", "mem-d3") && noteIds == setOf("mem-d1", "mem-d3"),
            "rep=$rep left=$leftIds notes=$noteIds")
        // Reconcile must NOT adopt the deleted back.
        NovaMemoryVault.reconcile(storeDir, root)
        val afterIds = HashSet<String>()
        val after = root.optJSONArray("memories") ?: JSONArray()
        for (i in 0 until after.length()) afterIds.add(after.optJSONObject(i)?.optString("id", "") ?: "")
        check("v.no-resurrection-at-reconcile", afterIds == setOf("mem-d1", "mem-d3"), "after=$afterIds")
        // By-id, then forget-all.
        check("v.delete-by-id",
            NovaMemoryVault.deleteMemoryById(storeDir, root, "mem-d1") &&
                NovaMemoryVault.scanKind(storeDir, "memory").map { it.id }.toSet() == setOf("mem-d3"))
        val repAll = NovaMemoryVault.deleteMemories(storeDir, root, null)
        check("v.forget-all-empties",
            repAll.removed == 1 && (root.optJSONArray("memories")?.length() ?: -1) == 0 &&
                NovaMemoryVault.scanKind(storeDir, "memory").isEmpty(),
            "repAll=$repAll")
        // The MEMORY.md line scrub: dated lines of the day
        // go; other days' lines and hand-written lines stand.
        val body = "- 2026-11-20 09:00 — Day one fact\n- 2026-11-21 09:00 — Day two fact\nA line he wrote by hand.\n- 2026-11-21 10:00 — Another day two fact"
        val scrubbed = NovaMemoryPrune.scrubMemoryDocLines(body, "2026-11-21")
        check("v.doc-scrub-day",
            scrubbed.contains("Day one fact") && !scrubbed.contains("Day two fact") &&
                scrubbed.contains("A line he wrote by hand."),
            scrubbed)
        val scrubbedAll = NovaMemoryPrune.scrubMemoryDocLines(body, null)
        check("v.doc-scrub-all-keeps-handwritten",
            !scrubbedAll.contains("Day one fact") && scrubbedAll.contains("A line he wrote by hand."),
            scrubbedAll)
    }

    // ---------- S: old session files ----------

    private fun sweepSection(storeDir: File) {
        val now = System.currentTimeMillis()
        val deadDir = File(NovaToolRecord.toolResultsDir(storeDir), "chat-dead").apply { mkdirs() }
        File(deadDir, "a.txt").writeText("12345", Charsets.UTF_8)
        File(deadDir, "b.txt").writeText("12345", Charsets.UTF_8)
        val liveDir = File(NovaToolRecord.toolResultsDir(storeDir), "chat-live").apply { mkdirs() }
        File(liveDir, "c.txt").writeText("12345", Charsets.UTF_8)
        NovaArchive.appendExportIndex(storeDir, now, "chat-transcript", "dead.md", "dead.md", "chat-dead", 100L)
        NovaArchive.appendExportIndex(storeDir, now, "chat-transcript", "live.md", "live.md", "chat-live", 50L)
        val plan = NovaSessionFiles.oldSessionFiles(storeDir, setOf("chat-live"))
        check("s.plan-sees-dead-only",
            plan.deadChatIds == listOf("chat-dead") && plan.toolResultFiles == 2 &&
                plan.exportEntries == 1 && plan.exportBytes == 100L,
            "plan=$plan")
        val rep = NovaSessionFiles.purgeOldSessionFiles(null, storeDir, setOf("chat-live"))
        val exportsLeft = NovaArchive.exports(storeDir)
        check("s.purge-takes-dead-leaves-live",
            rep.chatsPurged == 1 && rep.toolResultFiles == 2 && !deadDir.exists() && liveDir.exists() &&
                exportsLeft.size == 1 && exportsLeft[0].optString("holds", "") == "chat-live",
            "rep=$rep left=${exportsLeft.size}")
    }

    // ---------- I: the carried census ----------

    private fun ingestSection(storeDir: File) {
        val root = JSONObject().put("memories", JSONArray())
        NovaMemoryVault.migrate(storeDir, root)
        val shaA = "a".repeat(64)
        val shaB = "b".repeat(64)
        fun indexText(vc: Int): String {
            val sb = StringBuilder()
            sb.append("# Nova — her own source, carried for failure diagnosis\n\n")
            sb.append("versionCode: $vc\nfiles: 3\ntotal-bytes: 12345\n\n")
            sb.append("## Files\n\npath | bytes | lines | sha256 | header\n")
            sb.append("com/nova/agent/NovaChat.kt | 100 | 10 | $shaA | NovaChat — the chat\n")
            sb.append("com/nova/agent/NovaStore.kt | 200 | 20 | $shaB | NovaStore — the store\n")
            sb.append("INDEX.md | 300 | 30 | - | this index\n\n")
            sb.append("## System families\n\n- chat: NovaChat.kt\n- store: NovaStore.kt\n")
            return sb.toString()
        }
        val census = NovaMemoryVault.carriedCensusText(indexText(142))
        check("i.census-distils-and-drops-hashes",
            census != null && census.key.startsWith("142:") &&
                census.text.contains("NovaChat.kt") && census.text.contains("the chat") &&
                !census.text.contains(shaA) && !census.text.contains(shaB),
            census?.key ?: "null")
        val indexFile = File(storeDir, "INDEX.md").apply { writeText(indexText(142), Charsets.UTF_8) }
        val first = NovaMemoryVault.ingestCarriedAt(storeDir, root, indexFile)
        var rec: JSONObject? = null
        val mems = root.optJSONArray("memories") ?: JSONArray()
        for (i in 0 until mems.length()) {
            val cand = mems.optJSONObject(i) ?: continue
            if (cand.optString("id", "") == NovaMemoryVault.CARRIED_CENSUS_ID) rec = cand
        }
        val noted = NovaMemoryVault.scanKind(storeDir, "memory").any { it.id == NovaMemoryVault.CARRIED_CENSUS_ID }
        check("i.ingest-files-record-and-note",
            first && rec != null && rec.optString("censusKey", "").startsWith("142:") && noted,
            "first=$first noted=$noted")
        check("i.ingest-idempotent-per-build",
            !NovaMemoryVault.ingestCarriedAt(storeDir, root, indexFile))
        indexFile.writeText(indexText(143), Charsets.UTF_8)
        check("i.ingest-updates-on-a-new-build",
            NovaMemoryVault.ingestCarriedAt(storeDir, root, indexFile) &&
                rec?.optString("censusKey", "")?.startsWith("143:") == true,
            rec?.optString("censusKey", "") ?: "no record")
    }

    // ---------- G: source pins ----------

    private fun pinsSection(args: Array<String>) {
        val root = treeRoot(args)
        check("g.tree-root-found", root != null)
        if (root == null) return
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String =
            File(srcDir, name).let { if (it.isFile) it.readText(Charsets.UTF_8) else "" }
        val doors = src("NovaChatDoors.kt")
        check("g.the-four-doors-stand",
            doors.contains("fun memoryLawSaveDoor") && doors.contains("fun memoryLawDeleteSessionDoor") &&
                doors.contains("fun memoryLawForgetDoor") && doors.contains("fun memoryLawSweepDoor") &&
                doors.contains("NovaMemoryVault.deleteMemories"),
            "doors missing")
        val export = src("NovaChatExport.kt")
        check("g.branch-last-two-beside-branchChat",
            export.contains("fun branchLastTwo()") && export.contains("fun branchChat()") &&
                export.contains("srcMsgs.length() - 2"),
            "branch pins")
        val vault = src("NovaMemoryVault.kt")
        check("g.vault-seams-stand",
            vault.contains("fun deleteMemories(") && vault.contains("fun deleteMemoryById(") &&
                vault.contains("fun ingestCarriedAt(") && vault.contains("fun memoryDayKey("),
            "vault seams")
        val store = src("NovaStore.kt")
        check("g.snapshot-byte-cap-stands",
            store.contains("SNAPSHOT_CAP_BYTES") && store.contains("NovaMemoryPrune.runOnce"),
            "store pins")
    }
}
