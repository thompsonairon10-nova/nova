package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest

/**
 * VcLd2QuarantineFixture — host proof for LD-2 (input
 * quarantine, prepared lane on the nova1 frozen base,
 * 135/15.5.43): NovaQuarantine's fail-closed examination at
 * the machine input seams (layered design §3; the rule's one
 * home is contracts/connectors.md, general rules).
 *
 * It drives the REAL NovaQuarantine against a temp store
 * (NovaStore initialised for a fixture account, so the
 * journal coincides with the storeDir, in the Vc97 mould)
 * and pins the wiring by source greps against the tree.
 *
 * Legs:
 *  1. ADMIT — a valid payload crosses byte-identical; a
 *     blank body is admitted untouched (nothing to hold).
 *  2. HOLD-WITH-REASON — an unparseable payload is refused
 *     whole: the refusal line leads with the tool's own
 *     failure lead and names the quarantine id; the payload
 *     file stands; the index line carries the gate
 *     envelope's keys (reason, quarantine_path, source,
 *     sha256, run_id/snapshot_id standing null); exactly one
 *     journal line is written.
 *  3. RECORD HOLD — inside a sound list, the record naming
 *     no subject is held alone; the cleaned body carries
 *     exactly the valid records; the funnel's held-count
 *     note names the count.
 *  4. UNREADABLE — NovaUnreadable.kt is byte-identical to
 *     the base (the unreadable rule is untouched by LD-2),
 *     and the refusal line speaks in its plain voice.
 *  5. NOTHING CROSSES UNEXAMINED — every wired seam file
 *     carries its inspect/hold site, and NovaQuarantine
 *     itself holds no road into the store's merges or any
 *     retrieval root.
 *  6. RELEASE — the door's matcher accepts only the closed
 *     forms; a release appends (the hold line never
 *     changes); the identical payload at the same seam is
 *     then admitted under the release; an unknown id and a
 *     second release change nothing.
 *  7. IMPORT SCANS — the import door's pure scans name
 *     exactly the malformed rows; duplicates are valid
 *     records and never appear; parse refusals map to the
 *     quarantine reason names.
 *  8. CAPS — the caps stand at 100 payload files / 8 MB;
 *     holding past the count cap prunes the oldest payload
 *     files, keeps every index line, and records the prunes.
 *
 * Usage: VcLd2QuarantineFixture <tempdir> <treeDir>
 * (source pins read the tree's project/src/com/nova/agent).
 */
object VcLd2QuarantineFixture {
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

    private fun md5(f: File): String {
        val d = MessageDigest.getInstance("MD5").digest(f.readBytes())
        return d.joinToString("") { "%02x".format(it) }
    }

    private fun quarantineJournalCount(): Int {
        val arr = NovaJournal.entries()
        var n = 0
        for (i in 0 until arr.length()) {
            if (arr.optJSONObject(i)?.optString("kind", "") == "quarantine") n++
        }
        return n
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        val srcDir = File(File(args[1], "project/src"), "com/nova/agent")

        NovaStore.initForAccount(dir, "fxld2")
        val storeDir = NovaStore.currentFile()!!.parentFile!!
        val qDir = NovaQuarantine.quarantineDir(storeDir)

        val listSpec = NovaQuarantine.Spec(
            NovaQuarantine.Expect.RECORDS,
            wrapperKeys = listOf("items"),
            subjectKeys = listOf("id", "name")
        )

        // ---------- leg 1: admit ----------
        val good = """{"items":[{"id":"a1","name":"one"},{"id":"b2","name":"two"}]}"""
        val admitted = NovaQuarantine.inspect(
            storeDir, "github", "github/list_x", "GitHub operation failed", "GitHub",
            good, listSpec, retrievedAt = 1_700_000_000_000L
        )
        check("admit: valid payload crosses byte-identical", admitted == good)
        check("admit: nothing held", NovaQuarantine.heldCount(storeDir) == 0)
        val blank = NovaQuarantine.inspect(
            storeDir, "github", "github/list_x", "GitHub operation failed", "GitHub",
            "   ", listSpec, retrievedAt = 1_700_000_000_001L
        )
        check("admit: blank body admitted untouched", blank == "   ")
        check("admit: blank body holds nothing", NovaQuarantine.heldCount(storeDir) == 0)
        check("admit: held note empty", NovaQuarantine.takeHeldNote("GitHub") == "")

        // ---------- leg 2: hold-with-reason ----------
        val journalBefore = quarantineJournalCount()
        var refusal: NovaQuarantine.Refusal? = null
        try {
            NovaQuarantine.inspect(
                storeDir, "github", "github/list_x", "GitHub operation failed", "GitHub",
                "this is not json at all", listSpec, retrievedAt = 1_700_000_001_000L
            )
        } catch (r: NovaQuarantine.Refusal) {
            refusal = r
        }
        check("hold: unparseable payload refused whole", refusal != null)
        val line = refusal?.line ?: ""
        check("hold: refusal leads with the tool's lead", line.startsWith("GitHub operation failed — "))
        check("hold: refusal names the plain reason", line.contains("it wasn't readable data at all"))
        check("hold: refusal says nothing was used", line.contains("haven't used it"))
        val entries2 = NovaQuarantine.entries(storeDir)
        check("hold: exactly one hold stands", entries2.size == 1, "entries=${entries2.size}")
        val holdLine = entries2.firstOrNull()
        val holdId = holdLine?.optString("id", "") ?: ""
        check("hold: refusal names the quarantine id", holdId.isNotEmpty() && line.contains("($holdId)"))
        check("hold: index names the seam", holdLine?.optString("seam", "") == "github")
        check("hold: index names the source", holdLine?.optString("source", "") == "github/list_x")
        check("hold: index names the reason", holdLine?.optString("reason", "") == NovaQuarantine.REASON_UNPARSEABLE)
        check(
            "hold: index carries the payload hash",
            (holdLine?.optString("sha256", "") ?: "") == NovaQuarantine.sha256("this is not json at all")
        )
        check(
            "hold: index carries the quarantine path",
            holdLine?.optString("quarantine_path", "") == "archive/quarantine/$holdId.payload"
        )
        check(
            "hold: LD-3 correlation keys stand null",
            holdLine != null && holdLine.isNull("run_id") && holdLine.isNull("snapshot_id")
        )
        val payloadFile = File(qDir, "$holdId.payload")
        check("hold: payload file stands with the bytes", payloadFile.exists() && payloadFile.readText() == "this is not json at all")
        check("hold: exactly one journal line", quarantineJournalCount() == journalBefore + 1)

        // ---------- leg 3: record hold ----------
        val mixed = """{"items":[{"id":"a1","name":"one"},{"note":"no subject here"},{"id":"c3"}]}"""
        val cleaned = NovaQuarantine.inspect(
            storeDir, "github", "github/list_x", "GitHub operation failed", "GitHub",
            mixed, listSpec, retrievedAt = 1_700_000_002_000L
        )
        val cleanedItems = JSONObject(cleaned).optJSONArray("items")
        check("record: cleaned body keeps exactly the valid records", cleanedItems != null && cleanedItems.length() == 2)
        check(
            "record: kept records are the valid ones",
            cleanedItems?.optJSONObject(0)?.optString("id", "") == "a1" &&
                cleanedItems?.optJSONObject(1)?.optString("id", "") == "c3"
        )
        val note = NovaQuarantine.takeHeldNote("GitHub")
        check(
            "record: the funnel note names the count",
            note.contains("1 record(s) from GitHub") && note.contains("set aside — not used"),
            note
        )
        check("record: note is consumed by reading", NovaQuarantine.takeHeldNote("GitHub") == "")
        val entries3 = NovaQuarantine.entries(storeDir)
        val recordHold = entries3.lastOrNull { it.optString("event", "") == "hold" }
        check(
            "record: held with the record reason",
            recordHold?.optString("reason", "") == NovaQuarantine.REASON_RECORD_MISSING_SUBJECT
        )
        val recordPayload = File(qDir, "${recordHold?.optString("id", "")}.payload")
        check(
            "record: held payload is the bad record alone",
            recordPayload.exists() && recordPayload.readText().contains("no subject here") &&
                !recordPayload.readText().contains("a1")
        )

        // ---------- leg 4: unreadable untouched ----------
        val unreadableFile = File(srcDir, "NovaUnreadable.kt")
        check(
            "unreadable: NovaUnreadable.kt byte-identical to the base",
            unreadableFile.exists() && md5(unreadableFile) == "256616cb818e03a560c8d49aa615c55a",
            if (unreadableFile.exists()) md5(unreadableFile) else "missing"
        )
        check(
            "unreadable: the refusal voice is the plain one",
            NovaQuarantine.plainReason(NovaQuarantine.REASON_UNPARSEABLE) == "it wasn't readable data at all" &&
                NovaUnreadable.REPLY.contains("can't read")
        )

        // ---------- leg 5: nothing crosses unexamined ----------
        val seamPins = mapOf(
            "NovaToolGithub.kt" to "NovaQuarantine.inspectLive",
            "NovaToolSpotify.kt" to "NovaQuarantine.inspectLive",
            "NovaToolZoom.kt" to "NovaQuarantine.inspectLive",
            "NovaToolPlaid.kt" to "NovaQuarantine.inspectLive",
            "NovaToolDropbox.kt" to "NovaQuarantine.inspectLive",
            "NovaMail.kt" to "NovaQuarantine.inspectLive",
            "NovaWeb.kt" to "NovaQuarantine.hold",
            "NovaSettingsMemory.kt" to "NovaQuarantine.hold",
            "NovaChat.kt" to "NovaQuarantine.releaseCommand"
        )
        for ((file, token) in seamPins) {
            val f = File(srcDir, file)
            check(
                "seam: $file carries its quarantine site",
                f.exists() && f.readText().contains(token)
            )
        }
        val qText = File(srcDir, "NovaQuarantine.kt").readText()
        check(
            "seam: quarantine holds no road into the store merges",
            !qText.contains("mergeMemories") && !qText.contains("mergeChats") &&
                !qText.contains("NovaStore.put") && !qText.contains("store.put(")
        )
        check(
            "seam: quarantine is outside every retrieval root",
            NovaArchive.quarantineDir(storeDir).path.replace(File.separatorChar, '/')
                .endsWith("archive/quarantine")
        )

        // ---------- leg 6: release ----------
        check("release: closed form 1", NovaQuarantine.releaseCommand("release quarantine $holdId") == holdId)
        check("release: closed form 2", NovaQuarantine.releaseCommand("release $holdId") == holdId)
        check("release: case and padding tolerated", NovaQuarantine.releaseCommand("  Release Quarantine $holdId ") == holdId)
        check("release: bare word is chat", NovaQuarantine.releaseCommand("release") == null)
        check("release: prose is chat", NovaQuarantine.releaseCommand("please release quarantine $holdId") == null)
        check("release: trailing words are chat", NovaQuarantine.releaseCommand("release quarantine $holdId now") == null)
        check("release: malformed id is chat", NovaQuarantine.releaseCommand("release quarantine q-1") == null)
        val indexBefore = NovaQuarantine.indexFile(storeDir).readText()
        val unknown = NovaQuarantine.release(storeDir, "q999999999999-999", 1_700_000_003_000L)
        check("release: unknown id not found", unknown == NovaQuarantine.ReleaseOutcome.NotFound)
        check("release: unknown id changes nothing", NovaQuarantine.indexFile(storeDir).readText() == indexBefore)
        val outcome = NovaQuarantine.release(storeDir, holdId, 1_700_000_003_001L)
        check(
            "release: the held item is released by his word",
            outcome is NovaQuarantine.ReleaseOutcome.Released &&
                outcome.source == "github/list_x" && outcome.reason == NovaQuarantine.REASON_UNPARSEABLE
        )
        val indexAfter = NovaQuarantine.indexFile(storeDir).readText()
        check(
            "release: append-only — the hold line never changes",
            indexAfter.startsWith(indexBefore) && indexAfter.length > indexBefore.length
        )
        val again = NovaQuarantine.release(storeDir, holdId, 1_700_000_003_002L)
        check("release: a second release is already-released", again == NovaQuarantine.ReleaseOutcome.AlreadyReleased)
        val readmitted = NovaQuarantine.inspect(
            storeDir, "github", "github/list_x", "GitHub operation failed", "GitHub",
            "this is not json at all", listSpec, retrievedAt = 1_700_000_003_003L
        )
        check("release: the identical payload is admitted under the release", readmitted == "this is not json at all")
        check(
            "release: same payload at another seam is still refused",
            try {
                NovaQuarantine.inspect(
                    storeDir, "plaid", "plaid/x", "Plaid request failed", "Plaid",
                    "this is not json at all", listSpec, retrievedAt = 1_700_000_003_004L
                )
                false
            } catch (r: NovaQuarantine.Refusal) {
                true
            }
        )

        // ---------- leg 7: import scans ----------
        val memRows = JSONArray(
            """[{"id":"m1","text":"keep me"},{"id":"m1","text":"keep me"},{"text":""},{"id":"m2"},42]"""
        )
        val badMem = NovaImport.invalidMemoryRows(memRows)
        check("import: memory scan names exactly the malformed rows", badMem.size == 3, "got ${badMem.size}")
        check(
            "import: duplicates are never held",
            badMem.count { it.contains("keep me") } == 0
        )
        check(
            "import: memory scan names the empty, the textless and the non-object",
            badMem.any { it.contains("\"text\":\"\"") } && badMem.any { it.contains("m2") } && badMem.any { it == "42" }
        )
        val chatRows = JSONArray(
            """[{"id":"c1","messages":[]},{"id":"c1","messages":[]},{"messages":[]},{"id":"c2"}]"""
        )
        val badChats = NovaImport.invalidChatRows(chatRows)
        check("import: chat scan names exactly the malformed rows", badChats.size == 2, "got ${badChats.size}")
        check(
            "import: chat scan names the id-less and the messages-less",
            badChats.any { !it.contains("\"id\"") } && badChats.any { it.contains("c2") }
        )
        check(
            "import: parse refusals map to the reason names",
            NovaImport.quarantineReasonForParseError("") == NovaQuarantine.REASON_UNPARSEABLE &&
                NovaImport.quarantineReasonForParseError("not json") == NovaQuarantine.REASON_UNPARSEABLE &&
                NovaImport.quarantineReasonForParseError("{}") == NovaQuarantine.REASON_MISSING_FIELD
        )

        // ---------- leg 8: caps ----------
        check("caps: payload file cap stands at 100", NovaQuarantine.MAX_PAYLOAD_FILES == 100)
        check("caps: byte cap stands at 8 MB", NovaQuarantine.MAX_TOTAL_BYTES == 8L * 1024 * 1024)
        val capDir = File(dir, "capstore")
        capDir.mkdirs()
        NovaStore.initForAccount(capDir, "fxld2cap")
        val capStoreDir = NovaStore.currentFile()!!.parentFile!!
        val capQDir = NovaQuarantine.quarantineDir(capStoreDir)
        var firstId = ""
        var lastId = ""
        for (i in 0 until 105) {
            val id = NovaQuarantine.hold(
                capStoreDir, "github", "github/cap", NovaQuarantine.REASON_UNPARSEABLE,
                "payload-$i", 1_700_000_100_000L + i, "ANY", journalIt = false
            )
            if (i == 0) firstId = id
            if (i == 104) lastId = id
        }
        val payloadFiles = capQDir.listFiles { f -> f.name.endsWith(".payload") } ?: emptyArray()
        check("caps: payload files pruned to the cap", payloadFiles.size == 100, "files=${payloadFiles.size}")
        check("caps: the oldest payload is pruned first", !File(capQDir, "$firstId.payload").exists())
        check("caps: the newest payload stands", File(capQDir, "$lastId.payload").exists())
        val capEntries = NovaQuarantine.entries(capStoreDir)
        check(
            "caps: every hold line stays in the index",
            capEntries.count { it.optString("event", "") == "hold" } == 105
        )
        check(
            "caps: prunes are recorded in the index",
            capEntries.count { it.optString("event", "") == "prune" } == 5,
            "prunes=${capEntries.count { it.optString("event", "") == "prune" }}"
        )

        println("VcLd2QuarantineFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
