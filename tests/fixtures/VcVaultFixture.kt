package com.nova.agent

import com.nova.agent.NovaCabinet
import com.nova.agent.NovaCabinetFiling
import com.nova.agent.NovaMemoryVault
import com.nova.agent.NovaRetrieval
import com.nova.agent.NovaSkills
import com.nova.agent.NovaStore
import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * THE VAULT (owner, 2026-11-22 — "Instead her searching
 * through files"; "That will be her home"): the fixture for
 * the vault lane's preparation build.
 *
 * V1  The note codec round-trips adversarial texts: the
 *     body comes back byte for byte, the label with a
 *     newline and quotes survives, the fingerprint holds.
 * V2  Migration is complete and lossless: counts per kind
 *     equal the source counts, EVERY note body equals its
 *     source text, the documents are byte-equal, the repos
 *     note carries the index, the index links every note,
 *     the marker lands only on full verification, and a
 *     second migration is a no-op down to the file hashes.
 * V3  The lookup order is preserved end to end through
 *     productionStages: a vault memory hit stops the chain
 *     at MEMORY with storage never probed; a chat-only query
 *     reaches ARCHIVE; a total miss walks all four stages in
 *     the shipped order.
 * V4  Tier behaviour inside the vault: an L0-only match, an
 *     L1-only match and a body-only match each hit; a stale
 *     label is never served (the derived label answers
 *     instead); a demoted note's hit re-promotes the store
 *     record by the shipped courtesy.
 * V5  Self-filing writes vault notes: fileChat through a
 *     fake provider, then the vault seam renders the filed
 *     records' notes and the chat's cabinet card — the notes
 *     parse as plain markdown and the index names them. A
 *     source census proves the filing path carries the seam.
 * V6  The owner's edits are real: an edited note body is
 *     what her next lookup serves and reconciles into the
 *     store; a note he created in the vault is adopted (and
 *     a no-id note gets its id written back); a deleted
 *     note forgets its record; a second reconcile is a
 *     no-op.
 * V7  Plainness: every note's frontmatter keys stay inside
 *     the allowed set, no tabs, no Obsidian-only body
 *     syntax, every wikilink well-formed and resolving; the
 *     vault's document list matches the shipped
 *     MD_DOC_NAMES (source census).
 *
 * main(args): args[0] = a temp dir to build in, args[1] =
 * the tree root (for the source censuses). The final line
 * is the count line; the process exits 1 on any failure.
 */
object VcVaultFixture {

    private var passes = 0
    private var failures = 0

    private fun check(name: String, ok: Boolean, detail: String = "") {
        if (ok) {
            passes++
            println("  PASS $name")
        } else {
            failures++
            println("  FAIL $name${if (detail.isNotEmpty()) " — $detail" else ""}")
        }
    }

    // ---------- shared test data ----------

    private val M2_TEXT: String = buildString {
        append("bodycanary ")
        var i = 0
        while (length < 700) {
            append("The workshop benches were measured and the tool wall was mapped shelf by shelf. ")
            i++
        }
    }

    private fun testRoot(): JSONObject {
        val root = JSONObject()
        val mems = JSONArray()
        mems.put(JSONObject()
            .put("id", "mv-test-0001")
            .put("text", "Airon's sister Trevia lives in Charlotte")
            .put("ts", 1763000000000L).put("standing", true))
        val m2 = JSONObject()
            .put("id", "mv-test-0002").put("text", M2_TEXT)
            .put("ts", 1763000100000L).put("standing", true)
        NovaCabinet.stampLabels(m2, "l0canary overview line", "l1canary the overview paragraph")
        mems.put(m2)
        mems.put(JSONObject()
            .put("id", "mv-test-0003")
            .put("text", "Decided to freeze the vault lane before presence")
            .put("ts", 1763000200000L).put("standing", true)
            .put("source", "session-filing")
            .put("chatId", "chat-v-0001").put("chatTitle", "Vault planning"))
        mems.put(JSONObject()
            .put("id", "mv-test-0004")
            .put("text", "An old address on file: 12 Elm Street")
            .put("ts", 1762900000000L).put("standing", false))
        mems.put(JSONObject()
            .put("id", "mv-test-0005")
            .put("text", "Airon's coffee is a double espresso, no sugar")
            .put("ts", 1763000300000L).put("standing", true).put("pinned", true))
        root.put("memories", mems)
        val goals = JSONArray()
        goals.put(JSONObject()
            .put("id", "gv-test-0001").put("text", "Ship the Nova vault build")
            .put("ts", 1763000400000L).put("standing", true).put("done", false))
        goals.put(JSONObject()
            .put("id", "gv-test-0002").put("text", "Book the truck inspection")
            .put("ts", 1762900100000L).put("standing", false).put("done", true))
        root.put("goals", goals)
        val people = JSONArray()
        people.put(JSONObject()
            .put("id", "pv-test-0001").put("name", "Trevia Thompson")
            .put("relation", "sister").put("notes", "Prefers calls after 6pm."))
        people.put(JSONObject()
            .put("id", "pv-test-0002").put("name", "Sam Carter")
            .put("work", "Electrician").put("notes", ""))
        root.put("people", people)
        val chats = JSONArray()
        val live = JSONObject()
            .put("id", "chat-v-0001").put("title", "Vault planning")
            .put("cabinet", JSONObject()
                .put("l0", "Vault planning session")
                .put("l1", "An overview of the vault planning chat.")
                .put("throughId", "msg-9").put("msgCount", 9)
                .put("bytes", 1234L).put("filedAt", 1763000200000L))
            .put("messages", JSONArray()
                .put(JSONObject().put("id", "msg-1").put("role", "user").put("text", "Let us plan the vault"))
                .put(JSONObject().put("id", "msg-9").put("role", "nova").put("text", "Here is the plan")))
        chats.put(live)
        val converted = JSONObject()
            .put("id", "chat-v-0002").put("title", "Battery swap")
            .put("summary", JSONObject()
                .put("topic", "Battery swap logistics")
                .put("decisions", JSONArray().put("Use the south gate"))
                .put("facts", JSONArray().put("The truck battery is under the bed"))
                .put("summarizedAt", 1762900200000L))
            .put("messages", JSONArray()
                .put(JSONObject().put("id", "cm-1").put("role", "user").put("text", "Note: this chat was converted")))
        chats.put(converted)
        root.put("chats", chats)
        val docs = JSONArray()
        for (name in NovaMemoryVault.DOC_NAMES) {
            val body = when (name) {
                "MEMORY.md" -> "# Memory\n\n- 2026-11-20 — A fact on file\n"
                "USER.md" -> "# User\n\nName: Airon\n"
                else -> ""
            }
            docs.put(JSONObject().put("name", name).put("body", body))
        }
        root.put("mdDocs", docs)
        root.put("journal", JSONArray())
        root.put("actions", JSONArray().put(JSONObject()
            .put("text", "Built the calculator app").put("ts", 1763000500000L)))
        return root
    }

    private fun writeStoreDir(dir: File, root: JSONObject) {
        dir.mkdirs()
        File(dir, NovaStore.STORE_FILE).writeText(root.toString(), Charsets.UTF_8)
        val archive = File(dir, "archive").apply { mkdirs() }
        val repo = JSONObject()
            .put("identity", "github.com/resemble-ai/chatterbox")
            .put("name", "chatterbox").put("host", "github.com")
            .put("slug", "resemble-ai/chatterbox")
            .put("verdictLine", "USE IT — the voice layer")
            .put("holds", "the chatterbox repo, read-only")
        File(archive, "repos.json").writeText(JSONArray().put(repo).toString(), Charsets.UTF_8)
    }

    private fun treeHashes(vault: File): Map<String, String> {
        val out = HashMap<String, String>()
        vault.walkTopDown().filter { it.isFile }.forEach { f ->
            out[f.relativeTo(vault).path] = NovaSkills.sha256Hex(f.readText(Charsets.UTF_8))
        }
        return out
    }

    // ---------- V1: the codec ----------

    private fun v1Codec(scratch: File) {
        println("V1 codec round-trip")
        val storeDir = File(scratch, "v1/store").apply { mkdirs() }
        val texts = listOf(
            "plain short text",
            "---\nstarts with a fence",
            "has a\n---\nfence inside",
            "Quotes \"and\" a colon: yes — ünïcode ✓",
            "trailing newline\n",
            "x"
        )
        var allOk = true
        for ((i, text) in texts.withIndex()) {
            val rec = JSONObject()
                .put("id", "codec-$i").put("text", text)
                .put("ts", 1763000000000L + i).put("standing", true)
            val rendered = NovaMemoryVault.renderRecordNote(storeDir, rec, "memory")
            val parsed = NovaMemoryVault.parseNote(rendered)
            if (parsed == null ||
                parsed.body != text ||
                parsed.props["id"] != "codec-$i" ||
                parsed.props["lsrc"] != NovaSkills.sha256Hex(text) ||
                parsed.props["l0"] != NovaCabinet.l0Of(rec)
            ) {
                allOk = false
            }
        }
        check("V1 adversarial bodies round-trip byte for byte", allOk)
        // A label carrying a newline and quotes survives.
        val longText = "body ".repeat(200)
        val rec = JSONObject()
            .put("id", "codec-label").put("text", longText)
            .put("ts", 1763000000000L).put("standing", true)
        NovaCabinet.stampLabels(rec, "Label one", "First line\nSecond \"quoted\" line")
        val parsed = NovaMemoryVault.parseNote(
            NovaMemoryVault.renderRecordNote(storeDir, rec, "memory")
        )
        check(
            "V1 a newline-and-quotes L1 round-trips",
            parsed != null && parsed.props["l1"] == "First line\nSecond \"quoted\" line" &&
                parsed.body == longText,
            "got ${parsed?.props?.get("l1")}"
        )
        // A hand-written plain-style property also parses
        // (the owner's other tools write plain scalars).
        val plain = "---\nid: hand-1\nkind: memory\n---\nHand written body"
        val hp = NovaMemoryVault.parseNote(plain)
        check(
            "V1 plain-style frontmatter parses",
            hp != null && hp.props["id"] == "hand-1" && hp.body == "Hand written body"
        )
    }

    // ---------- V2: migration ----------

    private fun v2Migration(scratch: File): Pair<File, JSONObject> {
        println("V2 migration completeness")
        val storeDir = File(scratch, "v2/store")
        val root = testRoot()
        writeStoreDir(storeDir, root)
        val report = NovaMemoryVault.migrate(storeDir, root)
        check("V2 migration reports no failures", report.failed == 0, report.toString())
        check(
            "V2 every migrated note verified against its source",
            report.verified == report.migrated && report.migrated == 20,
            report.toString()
        )
        check("V2 the marker stands", NovaMemoryVault.isMigrated(storeDir))
        val vault = NovaMemoryVault.rootDir(storeDir)
        val memNotes = NovaMemoryVault.scanKind(storeDir, "memory")
        val goalNotes = NovaMemoryVault.scanKind(storeDir, "goal")
        val personNotes = NovaMemoryVault.scanKind(storeDir, "person")
        val chatNotes = NovaMemoryVault.scanKind(storeDir, "chat")
        check(
            "V2 note counts equal source counts",
            memNotes.size == 5 && goalNotes.size == 2 &&
                personNotes.size == 2 && chatNotes.size == 2,
            "mem=${memNotes.size} goal=${goalNotes.size} person=${personNotes.size} chat=${chatNotes.size}"
        )
        var bodiesOk = true
        val memById = memNotes.associateBy { it.id }
        for (i in 0 until root.getJSONArray("memories").length()) {
            val rec = root.getJSONArray("memories").getJSONObject(i)
            if (memById[rec.getString("id")]?.body != rec.getString("text")) bodiesOk = false
        }
        val goalById = goalNotes.associateBy { it.id }
        for (i in 0 until root.getJSONArray("goals").length()) {
            val rec = root.getJSONArray("goals").getJSONObject(i)
            if (goalById[rec.getString("id")]?.body != rec.getString("text")) bodiesOk = false
        }
        check("V2 EVERY record note body equals its source text", bodiesOk)
        val person = personNotes.firstOrNull { it.id == "pv-test-0001" }
        check(
            "V2 a person note carries fields as properties, notes as body",
            person != null && person.body == "Prefers calls after 6pm." &&
                person.props["name"] == "Trevia Thompson" &&
                person.props["relation"] == "sister" &&
                !person.props.containsKey("email"),
            person?.props.toString()
        )
        var docsOk = true
        for (i in 0 until root.getJSONArray("mdDocs").length()) {
            val doc = root.getJSONArray("mdDocs").getJSONObject(i)
            val f = File(vault, doc.getString("name"))
            if (!f.isFile || f.readText(Charsets.UTF_8) != doc.getString("body")) docsOk = false
        }
        check("V2 the eight documents stand byte-equal at the root", docsOk)
        val reposNote = File(vault, "repos.md").readText(Charsets.UTF_8)
        check(
            "V2 the repos note carries the held index",
            reposNote.contains("chatterbox") && reposNote.contains("USE IT")
        )
        val filed = memById["mv-test-0003"]
        check(
            "V2 a filed memory links its source chat, and the link resolves",
            filed != null && (filed.props["chat"] ?: "").startsWith("[[chats/") &&
                NovaMemoryVault.noteFor(storeDir, "chat", "chat-v-0001") != null,
            filed?.props.toString()
        )
        val indexLinks = File(vault, "index.md").readLines()
            .count { it.startsWith("- [[") }
        check("V2 the index links every note", indexLinks == 20, "links=$indexLinks")
        val before = treeHashes(vault)
        val again = NovaMemoryVault.migrate(storeDir, root)
        check(
            "V2 a second migration is a no-op, hashes unchanged",
            again.migrated == 0 && again.failed == 0 && treeHashes(vault) == before,
            again.toString()
        )
        return storeDir to root
    }

    // ---------- V3: lookup order ----------

    private fun v3Order(storeDir: File) {
        println("V3 lookup order preserved")
        check(
            "V3 the stage order is the shipped law",
            NovaRetrieval.Stage.values().toList() == listOf(
                NovaRetrieval.Stage.MEMORY, NovaRetrieval.Stage.ARCHIVE,
                NovaRetrieval.Stage.EXPORT_INDEX, NovaRetrieval.Stage.STORAGE
            )
        )
        var storageProbed = false
        val stages = NovaRetrieval.productionStages(storeDir) { _ ->
            storageProbed = true
            null
        }
        val probes = ArrayList<NovaRetrieval.Stage>()
        val hit = NovaRetrieval.resolve("Charlotte", stages) { probes.add(it) }
        check(
            "V3 a vault memory hit stops the chain at MEMORY",
            hit != null && hit.stage == NovaRetrieval.Stage.MEMORY &&
                hit.ref == "mv-test-0001" && probes == listOf(NovaRetrieval.Stage.MEMORY) &&
                !storageProbed,
            "hit=$hit probes=$probes"
        )
        probes.clear()
        val chatHit = NovaRetrieval.resolve("Battery swap", stages) { probes.add(it) }
        check(
            "V3 a chat-only query reaches ARCHIVE after a MEMORY miss",
            chatHit != null && chatHit.stage == NovaRetrieval.Stage.ARCHIVE &&
                probes == listOf(NovaRetrieval.Stage.MEMORY, NovaRetrieval.Stage.ARCHIVE),
            "hit=$chatHit probes=$probes"
        )
        probes.clear()
        val repoHit = NovaRetrieval.resolve("chatterbox", stages) { probes.add(it) }
        check(
            "V3 the repos leg still answers inside ARCHIVE",
            repoHit != null && repoHit.stage == NovaRetrieval.Stage.ARCHIVE,
            "hit=$repoHit"
        )
        probes.clear()
        val miss = NovaRetrieval.resolve("zz-no-match-anywhere-qq", stages) { probes.add(it) }
        check(
            "V3 a total miss walks all four stages in order",
            miss == null && probes == listOf(
                NovaRetrieval.Stage.MEMORY, NovaRetrieval.Stage.ARCHIVE,
                NovaRetrieval.Stage.EXPORT_INDEX, NovaRetrieval.Stage.STORAGE
            ) && storageProbed,
            "probes=$probes"
        )
    }

    // ---------- V4: tiers ----------

    private fun v4Tiers(scratch: File) {
        println("V4 tier behaviour")
        val filesDir = File(scratch, "v4/files").apply { mkdirs() }
        val storeDir = File(filesDir, "nova_store")
        val root = testRoot()
        writeStoreDir(storeDir, root)
        NovaStore.init(filesDir)
        val report = NovaMemoryVault.migrate(storeDir, root)
        check("V4 migration clean for the tier legs", report.failed == 0, report.toString())
        val stage = NovaMemoryVault.memoryStageFromVault(storeDir)
        val l0Hit = stage("l0canary")
        val l1Hit = stage("l1canary")
        val bodyHit = stage("bodycanary")
        check(
            "V4 L0-only, L1-only and body-only matches each hit",
            l0Hit?.ref == "mv-test-0002" && l1Hit?.ref == "mv-test-0002" &&
                bodyHit?.ref == "mv-test-0002",
            "l0=$l0Hit l1=$l1Hit body=$bodyHit"
        )
        // A stale label is never served: a note whose lsrc
        // does not match its body answers by its derived L0.
        val staleFile = File(NovaMemoryVault.rootDir(storeDir), "memories/2026-01-01-stale-00000001.md")
        staleFile.writeText(
            NovaMemoryVault.renderNote(
                listOf(
                    "id" to "stale-00000001", "kind" to "memory",
                    "l0" to "stalecanary label",
                    "lsrc" to "0000000000000000000000000000000000000000000000000000000000000000"
                ),
                "The real first line of this record\nand the rest of it"
            ),
            Charsets.UTF_8
        )
        val staleLabelHit = stage("stalecanary")
        val derivedHit = stage("real first line")
        check(
            "V4 a stale label is not served; the derived label answers",
            staleLabelHit == null && derivedHit != null &&
                derivedHit.detail.contains("The real first line") &&
                !derivedHit.detail.contains("stalecanary"),
            "stale=$staleLabelHit derived=$derivedHit"
        )
        staleFile.delete()
        // The demoted courtesy: a demoted note's hit
        // re-promotes the store record (the shipped
        // NovaPermanentBudget.repromote, against the loaded
        // store this fixture initialised — read back from
        // the loaded root, not this section's local copy).
        val demotedHit = stage("Elm Street")
        var loadedStanding = false
        val loadedMems = NovaStore.store().getJSONArray("memories")
        for (i in 0 until loadedMems.length()) {
            val r = loadedMems.getJSONObject(i)
            if (r.optString("id") == "mv-test-0004") loadedStanding = r.optBoolean("standing", false)
        }
        check(
            "V4 a demoted note hits and re-promotes its record",
            demotedHit?.ref == "mv-test-0004" && loadedStanding,
            "hit=$demotedHit standing=$loadedStanding"
        )
    }

    // ---------- V5: self-filing ----------

    private fun v5Filing(scratch: File, treeRoot: String) {
        println("V5 self-filing writes vault notes")
        val storeDir = File(scratch, "v5/store")
        val store = JSONObject()
            .put("memories", JSONArray()).put("journal", JSONArray())
        val chat = JSONObject()
            .put("id", "chat-v-0005").put("title", "Filing test")
            .put("messages", JSONArray()
                .put(JSONObject().put("id", "fm-1").put("role", "user").put("text", "File this please"))
                .put(JSONObject().put("id", "fm-2").put("role", "nova").put("text", "Filed")))
        store.put("chats", JSONArray().put(chat))
        writeStoreDir(storeDir, store)
        NovaMemoryVault.migrate(storeDir, store)
        val provider = object : NovaCabinetFiling.FilingProvider {
            override fun extract(system: String, user: String): String? =
                """{"l0":"Filing test chat","l1":"Overview of the filing test chat","facts":["Fact alpha filed"],"decisions":["Decision beta filed"]}"""
        }
        val outcome = NovaCabinetFiling.fileChat(store, chat, provider)
        check("V5 the filing itself files", outcome == NovaCabinetFiling.FilingOutcome.FILED, "$outcome")
        val filed = ArrayList<JSONObject>()
        val mems = store.getJSONArray("memories")
        for (i in 0 until mems.length()) filed.add(mems.getJSONObject(i))
        check("V5 two records were filed", filed.size == 2, "filed=${filed.size}")
        NovaMemoryVault.syncFiled(storeDir, store, chat, filed)
        var notesOk = filed.isNotEmpty()
        for (rec in filed) {
            val scanned = NovaMemoryVault.noteFor(storeDir, "memory", rec.getString("id"))
            if (scanned == null || scanned.body != rec.getString("text")) notesOk = false
        }
        val card = NovaMemoryVault.noteFor(storeDir, "chat", "chat-v-0005")
        check(
            "V5 the filed records' notes parse with their bodies; the chat card carries the labels",
            notesOk && card != null && card.props["l0"] == "Filing test chat" &&
                card.props["l1"] == "Overview of the filing test chat",
            "card=${card?.props}"
        )
        val index = File(NovaMemoryVault.rootDir(storeDir), "index.md").readText(Charsets.UTF_8)
        check(
            "V5 the index names the filed notes",
            filed.all { index.contains(it.getString("id").takeLast(8)) }
        )
        val filingSrc = File(treeRoot, "project/src/com/nova/agent/NovaCabinetFiling.kt")
            .readText(Charsets.UTF_8)
        check(
            "V5 census: the filing path carries the vault seam",
            filingSrc.contains("NovaMemoryVault.onChatFiled")
        )
    }

    // ---------- V6: the owner's edits ----------

    private fun v6OwnerEdits(scratch: File) {
        println("V6 owner edits reconcile")
        val storeDir = File(scratch, "v6/store")
        val root = testRoot()
        writeStoreDir(storeDir, root)
        NovaMemoryVault.migrate(storeDir, root)
        val vault = NovaMemoryVault.rootDir(storeDir)
        // He edits a note's body in the vault.
        val m1 = NovaMemoryVault.scanKind(storeDir, "memory").first { it.id == "mv-test-0001" }
        val editedBody = "Edited by hand: Trevia moved to Raleigh"
        File(vault, m1.relPath).writeText(
            NovaMemoryVault.renderNote(m1.props.toList(), editedBody), Charsets.UTF_8
        )
        val stageHit = NovaMemoryVault.memoryStageFromVault(storeDir)("Raleigh")
        check(
            "V6 her next lookup serves the edited text",
            stageHit != null && stageHit.detail.contains("Raleigh"),
            "hit=$stageHit"
        )
        NovaMemoryVault.reconcile(storeDir, root)
        val rec1 = root.getJSONArray("memories").getJSONObject(0)
        check(
            "V6 reconcile pulls the edit into the store record",
            rec1.getString("text") == editedBody, rec1.getString("text")
        )
        // He creates a note, with an id.
        File(vault, "memories/2026-11-22-owner-note-zzzz9999.md").writeText(
            NovaMemoryVault.renderNote(
                listOf(
                    "id" to "owner-note-0001", "kind" to "memory",
                    "l0" to "A note he wrote himself",
                    "lsrc" to NovaSkills.sha256Hex("He wrote this in Obsidian himself")
                ),
                "He wrote this in Obsidian himself"
            ),
            Charsets.UTF_8
        )
        // And one with no id at all.
        val plainFile = File(vault, "memories/2026-11-22-plain-note.md")
        plainFile.writeText("---\nkind: memory\n---\nA plain note with no id", Charsets.UTF_8)
        val adoptReport = NovaMemoryVault.reconcile(storeDir, root)
        var adopted: JSONObject? = null
        var plainAdopted: JSONObject? = null
        val mems = root.getJSONArray("memories")
        for (i in 0 until mems.length()) {
            val r = mems.getJSONObject(i)
            if (r.optString("id") == "owner-note-0001") adopted = r
            if (r.optString("text") == "A plain note with no id") plainAdopted = r
        }
        val plainParsed = NovaMemoryVault.parseNote(plainFile.readText(Charsets.UTF_8))
        check(
            "V6 created notes are adopted; the no-id note gets its id written back",
            adoptReport.adopted == 2 && adopted != null &&
                adopted.optString("source") == "owner-vault" &&
                plainAdopted != null && (plainParsed?.props?.get("id") ?: "").isNotEmpty(),
            adoptReport.toString()
        )
        // He deletes a note: the record is forgotten.
        val m5 = NovaMemoryVault.scanKind(storeDir, "memory").first { it.id == "mv-test-0005" }
        File(vault, m5.relPath).delete()
        val forgetReport = NovaMemoryVault.reconcile(storeDir, root)
        var stillThere = false
        for (i in 0 until mems.length()) {
            if (mems.getJSONObject(i).optString("id") == "mv-test-0005") stillThere = true
        }
        check(
            "V6 a deleted note forgets its record",
            forgetReport.forgotten == 1 && !stillThere, forgetReport.toString()
        )
        val idle = NovaMemoryVault.reconcile(storeDir, root)
        check(
            "V6 a settled vault reconciles to a no-op",
            idle.migrated == 0 && idle.adopted == 0 && idle.forgotten == 0 && idle.conflicts == 0 && idle.failed == 0,
            idle.toString()
        )
    }

    // ---------- V7: plainness ----------

    private fun v7Plainness(storeDir: File, treeRoot: String) {
        println("V7 plainness lint")
        val vault = NovaMemoryVault.rootDir(storeDir)
        var keysOk = true
        var tabsOk = true
        var syntaxOk = true
        var linksOk = true
        val linkRe = Regex("""\[\[[^\[\]|#^:%]+(\|[^\[\]]+)?]]""")
        vault.walkTopDown().filter { it.isFile && it.extension == "md" }.forEach { f ->
            val raw = f.readText(Charsets.UTF_8)
            if (raw.contains("#^") || raw.contains("%%")) syntaxOk = false
            if (NovaMemoryVault.DOC_NAMES.contains(f.name) && f.parentFile == vault) {
                return@forEach // a standing document: body only, no frontmatter by design
            }
            val parsed = NovaMemoryVault.parseNote(raw)
            if (parsed == null) {
                keysOk = false
                return@forEach
            }
            if (!parsed.props.keys.all { NovaMemoryVault.ALLOWED_PROPS.contains(it) }) keysOk = false
            val fm = raw.split("\n").drop(1).takeWhile { it != "---" }
            if (fm.any { it.contains('\t') }) tabsOk = false
            var idx = raw.indexOf("[[")
            while (idx >= 0) {
                val end = raw.indexOf("]]", idx)
                if (end < 0 || !linkRe.matches(raw.substring(idx, end + 2))) {
                    linksOk = false
                    break
                }
                val target = raw.substring(idx + 2, end).substringBefore('|')
                if (!File(vault, "$target.md").isFile) linksOk = false
                idx = raw.indexOf("[[", end + 2)
            }
        }
        check("V7 frontmatter keys stay inside the allowed set", keysOk)
        check("V7 no tabs in any frontmatter", tabsOk)
        check("V7 no Obsidian-only syntax in any file", syntaxOk)
        check("V7 every wikilink is well-formed and resolves", linksOk)
        val screensSrc = File(treeRoot, "project/src/com/nova/agent/NovaScreens2.kt")
            .readText(Charsets.UTF_8)
        val listMatch = Regex("""MD_DOC_NAMES\s*=\s*listOf\(([^)]*)\)""").find(screensSrc)
        val shippedNames = listMatch?.groupValues?.get(1)
            ?.let { Regex(""""([^"]+)"""").findAll(it).map { m -> m.groupValues[1] }.toList() }
            ?: emptyList()
        check(
            "V7 census: the vault's document list matches the shipped MD_DOC_NAMES",
            shippedNames == NovaMemoryVault.DOC_NAMES,
            "shipped=$shippedNames"
        )
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val scratch = File(args[0]).apply { mkdirs() }
        val treeRoot = args[1]
        println("VcVaultFixture — the vault: migration, read path, reconcile")
        v1Codec(scratch)
        val (storeDir, _) = v2Migration(scratch)
        v3Order(storeDir)
        v4Tiers(scratch)
        v5Filing(scratch, treeRoot)
        v6OwnerEdits(scratch)
        v7Plainness(storeDir, treeRoot)
        println("VCVAULT: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
