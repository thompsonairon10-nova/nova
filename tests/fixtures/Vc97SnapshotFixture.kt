package com.nova.agent

import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import org.json.JSONArray
import org.json.JSONObject

/**
 * Vc97SnapshotFixture — host proof for vc97 Item 2 (Lane W2):
 * REAL saved snapshots (NovaSnapshots) under vc96's restore
 * law. It drives the dir-based seams over real temp files, in
 * the MemoryFixture / Vc96SelfHealFixture idiom:
 *
 *  - TAKE: a snapshot lands the settled store body
 *    (store.json, byte-equal to the staged store file), the
 *    working-file copies (files/<i>-<name>), manifest.json
 *    ({id, ts, name, reason, entries[]} with the working
 *    file's recorded original path), and the one-line summary
 *    entry in snapshots/index.json; list() is newest-first;
 *    totalBytes() + entries() expose the store for the
 *    lifecycle lane.
 *  - REFUSAL (the vc96 law): restoring over a healthy settled
 *    store WITHOUT a warrant is REFUSED_HEALTHY — the store
 *    file is byte-identical afterwards and the working file
 *    is untouched; the refusal is journalled.
 *  - OWNER WARRANT: an owner-requested restore lands (store
 *    AND working file back at the snapshot's state), a
 *    pre-restore snapshot of the body it replaced exists
 *    (the restore is reversible), and the restore is
 *    journalled.
 *  - SHARED PREDICATE: a genuinely unparseable (settled)
 *    store restores WITHOUT the owner flag — the warrant is
 *    NovaSelfHeal.storeRestoreWarranted, called.
 *  - MOVING BYTES: a store file being actively rewritten
 *    (the sister-process receivers' non-atomic shape) defers
 *    the restore (DEFERRED_MOVING) rather than restoring over
 *    torn bytes.
 *  - NOT_FOUND: restoring a missing id is NOT_FOUND and
 *    journalled.
 *  - LOADED LEG: for the partition whose store is actually
 *    loaded, the pre-restore force-snapshot goes through
 *    NovaStore's own machinery (snapshotBackupNow, the
 *    Rollback net) and the restore lands through
 *    installMigratedState — the in-memory root reverts and a
 *    Rollback snapshot holding the replaced body stands.
 *  - ITEM 5: every snapshot-log entry is a one-line summary —
 *    exactly {id, ts, name, reason, bytes}, no newline in any
 *    field, its serialisation a single line.
 *  - SOURCE PINS: NovaSnapshots CALLS the vc96 predicate and
 *    the settle seam (not mirrors), calls snapshotBackupNow,
 *    lives under archive/snapshots (distinct from the
 *    Rollback net). (NovaAutoRun's run-start hook once took
 *    "auto-<runId>" with reason "run start" — removed
 *    2026-11-26 by the owner's word, "No snapshot"; the
 *    source pin at the end now holds the removal.)
 *
 * Staging note (named, not faked): the byte-identical refusal
 * leg drives a storeDir whose store is NOT the loaded one.
 * The journal lives in the LOADED store's root, so a
 * journalled refusal legitimately appends to that store — the
 * only staging under which "the refused store file is
 * byte-identical" is a property this system offers is a
 * store file the journal does not live in. The loaded leg
 * separately proves the same facility on the loaded
 * partition, where content (not bytes) is the honest claim.
 *
 * Usage: Vc97SnapshotFixture <tempdir> <treeRoot>
 */
object Vc97SnapshotFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun journalHas(stage: String, needle: String): Boolean {
        val entries = NovaJournal.entries()
        for (i in 0 until entries.length()) {
            val e = entries.optJSONObject(i) ?: continue
            if (e.optString("kind") == "snapshots" && e.optString("stage") == stage &&
                e.optString("text").contains(needle)
            ) return true
        }
        return false
    }

    private fun storeBody(userName: String, memoryText: String): String =
        JSONObject()
            .put("settings", JSONObject().put("userName", userName).put("novaName", "Nova"))
            .put("memories", JSONArray().put(JSONObject().put("text", memoryText)))
            .put("transcript", JSONArray()).put("goals", JSONArray())
            .put("ideas", JSONArray()).put("journal", JSONArray())
            .toString()

    private fun memoriesContain(text: String): Boolean {
        val mems = NovaStore.store().optJSONArray("memories") ?: return false
        for (i in 0 until mems.length()) {
            if (mems.optJSONObject(i)?.optString("text")?.contains(text) == true) return true
        }
        return false
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        val root = File(args[1])

        // ---------- setup: a loaded "home" store (the journal's home) ----------
        NovaStore.initForAccount(dir, "fx97home")
        val homeDir = NovaStore.currentFile()!!.parentFile!!
        NovaStore.settings().put("userName", "Home Base")
        NovaStore.store().optJSONArray("memories")
            ?.put(JSONObject().put("text", "home memory"))
        NovaStore.saveNow()
        check("setup: the home store is loaded and its file stands", NovaStore.currentFile()!!.isFile)

        // ---------- the foreign storeDir under test ----------
        val bDir = File(dir, "foreign-store").apply { mkdirs() }
        val bStore = File(bDir, NovaStore.STORE_FILE)
        val workDir = File(dir, "work").apply { mkdirs() }
        val workFile = File(workDir, "note.txt")
        workFile.writeText("working v1", Charsets.UTF_8)
        val v1 = storeBody("Snap V1", "v1 memory")
        val v2 = storeBody("Snap V2", "v2 memory")
        bStore.writeText(v1, Charsets.UTF_8)

        // ---------- take #1 ----------
        val id1 = NovaSnapshots.take(bDir, "Before Work", "fixture take", listOf(workFile))
        check("take: returns an id", id1 != null)
        check(
            "take: the id is <ts>-<slug(name)>",
            id1 != null && id1.substringBefore('-').toLongOrNull() != null &&
                id1.endsWith("-before-work")
        )
        val snap1 = id1?.let { NovaSnapshots.snapshotDir(bDir, it) }
        check(
            "take: store.json lands byte-equal to the settled store body",
            snap1 != null && File(snap1, "store.json").readText(Charsets.UTF_8) == v1
        )
        check(
            "take: the working-file copy lands with the staged content",
            snap1 != null && File(snap1, "files/0-note.txt").readText(Charsets.UTF_8) == "working v1"
        )
        val manifest1 = try {
            JSONObject(File(snap1!!, "manifest.json").readText(Charsets.UTF_8))
        } catch (e: Exception) {
            null
        }
        check(
            "take: manifest.json parses with id / ts / name / reason",
            manifest1 != null && manifest1.optString("id") == id1 &&
                manifest1.optLong("ts") > 0 && manifest1.optString("name") == "Before Work" &&
                manifest1.optString("reason") == "fixture take"
        )
        var manifestCovers = false
        val mEntries = manifest1?.optJSONArray("entries")
        if (mEntries != null) {
            var hasStore = false
            var hasFile = false
            for (i in 0 until mEntries.length()) {
                val e = mEntries.optJSONObject(i) ?: continue
                if (e.optString("kind") == "store" && e.optString("file") == "store.json") hasStore = true
                if (e.optString("kind") == "file" &&
                    e.optString("originalPath") == workFile.absolutePath
                ) hasFile = true
            }
            manifestCovers = hasStore && hasFile
        }
        check(
            "take: the manifest entries cover the store and the working file at its recorded original path",
            manifestCovers
        )
        val index1 = try {
            JSONArray(File(NovaSnapshots.snapshotsRoot(bDir), "index.json").readText(Charsets.UTF_8))
        } catch (e: Exception) {
            null
        }
        check(
            "take: index.json holds exactly the one summary entry, matching the take",
            index1 != null && index1.length() == 1 &&
                index1.optJSONObject(0)?.optString("id") == id1 &&
                index1.optJSONObject(0)?.optString("name") == "Before Work" &&
                (index1.optJSONObject(0)?.optLong("bytes") ?: 0L) > 0L
        )
        check(
            "list: one entry, the take, and entries() exposes the same list for the lifecycle lane",
            NovaSnapshots.list(bDir).size == 1 && NovaSnapshots.list(bDir)[0].id == id1 &&
                NovaSnapshots.entries(bDir).map { it.id } == NovaSnapshots.list(bDir).map { it.id }
        )
        check(
            "totalBytes: the facility's on-disk total covers the snapshot's bytes",
            NovaSnapshots.totalBytes(bDir) >= (index1?.optJSONObject(0)?.optLong("bytes") ?: Long.MAX_VALUE)
        )

        // ---------- take #2 (the state moves on) ----------
        bStore.writeText(v2, Charsets.UTF_8)
        workFile.writeText("working v2", Charsets.UTF_8)
        val id2 = NovaSnapshots.take(bDir, "Second Step", "step boundary", listOf(workFile))
        val list2 = NovaSnapshots.list(bDir)
        check(
            "list: two entries, newest first",
            id2 != null && list2.size == 2 && list2[0].id == id2 && list2[1].id == id1
        )

        // ---------- refusal over a healthy settled store, no warrant ----------
        val bytesBeforeRefusal = bStore.readBytes()
        val refused = NovaSnapshots.restore(bDir, id1!!, ownerRequested = false)
        check(
            "refusal: restoring over a healthy settled store without a warrant is REFUSED_HEALTHY",
            refused == NovaSnapshots.Outcome.REFUSED_HEALTHY
        )
        check(
            "refusal: the store file is byte-identical after the refused restore",
            bStore.readBytes().contentEquals(bytesBeforeRefusal)
        )
        check(
            "refusal: the working file is untouched (still the live v2 content)",
            workFile.readText(Charsets.UTF_8) == "working v2"
        )
        check(
            "refusal: the refusal is journalled, naming the snapshot",
            journalHas("snapshot-refused", id1)
        )

        // ---------- missing id ----------
        check(
            "not-found: restoring a missing id is NOT_FOUND",
            NovaSnapshots.restore(bDir, "19990101000000-no-such", ownerRequested = false) ==
                NovaSnapshots.Outcome.NOT_FOUND
        )
        check(
            "not-found: the miss is journalled",
            journalHas("snapshot-not-found", "19990101000000-no-such")
        )

        // ---------- owner-warrant restore ----------
        val ownerOutcome = NovaSnapshots.restore(bDir, id1, ownerRequested = true)
        check(
            "owner restore: an owner-requested restore over the healthy store LANDS",
            ownerOutcome == NovaSnapshots.Outcome.RESTORED
        )
        val afterOwner = try {
            JSONObject(bStore.readText(Charsets.UTF_8))
        } catch (e: Exception) {
            null
        }
        check(
            "owner restore: the store stands at the snapshot's state (V1, no V2 marker)",
            afterOwner != null &&
                afterOwner.optJSONObject("settings")?.optString("userName") == "Snap V1" &&
                afterOwner.optJSONArray("memories")?.optJSONObject(0)?.optString("text") == "v1 memory" &&
                !bStore.readText(Charsets.UTF_8).contains("Snap V2")
        )
        check(
            "owner restore: the working file is back at the snapshot's content",
            workFile.readText(Charsets.UTF_8) == "working v1"
        )
        val preRestoreEntry = NovaSnapshots.list(bDir).firstOrNull { it.name == "pre-restore" }
        check(
            "owner restore: a pre-restore snapshot exists holding the replaced V2 body (reversible)",
            preRestoreEntry != null &&
                NovaSnapshots.snapshotDir(bDir, preRestoreEntry.id)
                    ?.let { File(it, "store.json").readText(Charsets.UTF_8).contains("Snap V2") } == true
        )
        check(
            "owner restore: the restore is journalled, naming the snapshot and the owner's warrant",
            journalHas("snapshot-restore", id1) && journalHas("snapshot-restore", "owner")
        )

        // ---------- genuinely unparseable store: the shared predicate warrants ----------
        bStore.writeText("{{{ settled garbage, not json", Charsets.UTF_8)
        val predOutcome = NovaSnapshots.restore(bDir, id2!!, ownerRequested = false)
        check(
            "predicate restore: a settled unparseable store restores WITHOUT the owner flag",
            predOutcome == NovaSnapshots.Outcome.RESTORED
        )
        check(
            "predicate restore: the store parses again, at the second snapshot's state",
            try {
                JSONObject(bStore.readText(Charsets.UTF_8))
                    .optJSONObject("settings")?.optString("userName") == "Snap V2"
            } catch (e: Exception) {
                false
            }
        )

        // ---------- moving bytes defer ----------
        val writing = AtomicBoolean(true)
        val writer = Thread(Runnable {
            var n = 0
            while (writing.get()) {
                try {
                    bStore.writeText("{" + "x".repeat(20 + (n % 400)), Charsets.UTF_8)
                } catch (e: Exception) {
                }
                n++
                try {
                    Thread.sleep(1)
                } catch (e: InterruptedException) {
                    break
                }
            }
        })
        writer.isDaemon = true
        writer.start()
        Thread.sleep(60)
        val deferred = NovaSnapshots.restore(bDir, id1, ownerRequested = false)
        writing.set(false)
        writer.join(2_000)
        check(
            "deferred: a store whose bytes are still moving DEFERRED_MOVING instead of restoring",
            deferred == NovaSnapshots.Outcome.DEFERRED_MOVING
        )
        check(
            "deferred: the deferral is journalled, naming the snapshot",
            journalHas("snapshot-deferred", id1)
        )

        // ---------- loaded leg: NovaStore machinery + installMigratedState ----------
        // Drain the async save thread so the loaded store's
        // disk body is settled before the take reads it.
        NovaStore.saveNow()
        Thread.sleep(900)
        val rollbackCountBefore = NovaStore.snapshotsIn(homeDir).size
        val idHome = NovaSnapshots.take(homeDir, "Home Mark", "loaded leg", emptyList())
        check("loaded leg: the take on the loaded partition lands", idHome != null)
        NovaStore.settings().put("userName", "Changed Later")
        NovaStore.store().optJSONArray("memories")
            ?.put(JSONObject().put("text", "later memory"))
        NovaStore.saveNow()
        val homeOutcome = NovaSnapshots.restore(homeDir, idHome!!, ownerRequested = true)
        check(
            "loaded leg: the owner restore on the loaded partition lands",
            homeOutcome == NovaSnapshots.Outcome.RESTORED
        )
        check(
            "loaded leg: the in-memory root reverts (Home Base back, the later memory gone)",
            NovaStore.settings().optString("userName") == "Home Base" &&
                memoriesContain("home memory") && !memoriesContain("later memory")
        )
        var preRestoreRollbackHoldsLater = false
        for (s in NovaStore.snapshotsIn(homeDir)) {
            val f = File(File(homeDir, "snapshots"), "${s.optLong("ts")}.json")
            if (f.isFile && f.readText(Charsets.UTF_8).contains("later memory")) {
                preRestoreRollbackHoldsLater = true
            }
        }
        check(
            "loaded leg: the pre-restore body stands in NovaStore's Rollback net (snapshotBackupNow machinery)",
            NovaStore.snapshotsIn(homeDir).size > rollbackCountBefore && preRestoreRollbackHoldsLater
        )

        // ---------- Item 5: the snapshot log is one-line summaries ----------
        var oneLineOk = true
        for (storeDir in listOf(bDir, homeDir)) {
            for (e in NovaSnapshots.list(storeDir)) {
                val o = e.toJson()
                if (o.length() != 5 || e.name.contains('\n') || e.reason.contains('\n') ||
                    e.oneLine().contains('\n')
                ) oneLineOk = false
            }
        }
        check(
            "item5: every snapshot-log entry is exactly {id, ts, name, reason, bytes} on one line",
            oneLineOk
        )

        // ---------- source pins ----------
        val snapsSrc = File(root, "project/src/com/nova/agent/NovaSnapshots.kt")
            .readText(Charsets.UTF_8)
        check(
            "source: NovaSnapshots CALLS the vc96 shared predicate (not a mirror)",
            snapsSrc.contains("NovaSelfHeal.storeRestoreWarranted(storeFile)")
        )
        check(
            "source: NovaSnapshots CALLS the vc96 settle seam and NovaStore's force-snapshot machinery",
            snapsSrc.contains("NovaSelfHeal.storeUnparseableSettled(storeFile)") &&
                snapsSrc.contains("NovaStore.snapshotBackupNow()")
        )
        check(
            "source: the facility lives under archive/snapshots, distinct from the Rollback net",
            snapsSrc.contains("ARCHIVE_DIR = \"archive\"") && snapsSrc.contains("SNAPS_DIR = \"snapshots\"")
        )
        val autoSrc = File(root, "project/src/com/nova/agent/NovaAutoRun.kt")
            .readText(Charsets.UTF_8)
        // RE-PINNED 2026-11-26 (owner's word: "No snapshot"):
        // NovaAutoRun's run-start take was removed at the root
        // with the rest of the loop/job/call creation; the pin
        // now holds the removal. The facility legs above stand
        // unchanged — the facility itself was not removed.
        check(
            "source: NovaAutoRun's run-start take is REMOVED (owner's word 2026-11-26, \"No snapshot\")",
            !autoSrc.contains("NovaSnapshots.take(")
        )

        if (failures > 0) {
            println("VC97-SNAPSHOT: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC97-SNAPSHOT: ALL PASS")
    }
}
