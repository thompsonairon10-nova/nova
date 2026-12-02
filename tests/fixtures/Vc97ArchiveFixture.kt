package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.zip.ZipFile

/**
 * Vc97ArchiveFixture — host proof for vc97 Item 3 (Lane W3):
 * NovaArchive's one lifecycle for the error journal + snapshot
 * store under <storeDir>/archive/.
 *
 * It stages REAL files in a temp dir in the DESIGN-VC97
 * contract layouts (journal/summary.json + raw segments,
 * snapshots/<id>/ + index.json) and drives NovaArchive's
 * dir-based seams directly; the export door is driven through
 * the publish seam with a fake publisher writing to a temp
 * dir (the production MediaStorePublisher is the one seam the
 * host cannot run — it is pinned by source greps below).
 * NovaStore is initialised for a fixture account so
 * NovaJournal's entries are readable back: prunes, near-cap
 * trips and exports must be JOURNALLED, never silent.
 *
 * Proven:
 *  - USAGE MATH: journal count = summary keys, journal bytes =
 *    the files' real bytes, snapshot count/bytes from
 *    index.json, caps of record (24 / 64 MB, 300 / 768 KB).
 *  - NEAR-CAP: trips at 80% on the snapshot COUNT leg, the
 *    snapshot BYTES leg and the journal COUNT leg; the trip is
 *    journalled exactly ONCE across repeat calls.
 *  - PRUNE: oldest-first back under the count cap; the pruned
 *    ids are the oldest; index + dirs agree after; every prune
 *    is journalled by id; and the newest snapshot is never
 *    pruned even when it alone is over the byte cap.
 *  - JOURNAL EXPORT: lands nova-journal-<ts>.json through the
 *    seam, parses, holds the summary entries + raw text, and
 *    appends an exports.json entry whose holds line names the
 *    distinct/total counts.
 *  - SNAPSHOT EXPORT: zips the snapshot's contents (store.json,
 *    manifest.json, files/…) and indexes it with its manifest
 *    one-liner as holds.
 *  - MISSING SNAPSHOT: export fails honestly — no publish, no
 *    index entry.
 *
 * Usage: Vc97ArchiveFixture <tempdir> <srcdir>
 */
object Vc97ArchiveFixture {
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

    /** The fake publisher: writes the bytes into a temp dir
     *  under the display name, records every call. */
    private class FakePublisher(val dir: File) : NovaArchive.Publisher {
        val names = mutableListOf<String>()
        override fun publish(displayName: String, mime: String, bytes: ByteArray): String {
            dir.mkdirs()
            val f = File(dir, displayName)
            f.writeBytes(bytes)
            names.add(displayName)
            return f.absolutePath
        }
    }

    private fun journalDir(storeDir: File): File =
        File(File(storeDir, "archive"), "journal")

    private fun snapshotsDir(storeDir: File): File =
        File(File(storeDir, "archive"), "snapshots")

    /** Stage a summary.json with [keys] distinct failures, each
     *  with the given per-key count and first/last stamps. */
    private fun stageSummary(storeDir: File, keys: Int, countEach: Long, first: Long, last: Long) {
        val dir = journalDir(storeDir)
        dir.mkdirs()
        val arr = JSONArray()
        for (i in 0 until keys) {
            arr.put(
                JSONObject()
                    .put("key", "where$i|Boom$i|failed # times")
                    .put("where", "where$i")
                    .put("sample", "$first\twhere$i\tBoom$i: failed 1 times")
                    .put("newest", "$last\twhere$i\tBoom$i: failed $countEach times")
                    .put("count", countEach)
                    .put("firstSeen", first)
                    .put("lastSeen", last)
            )
        }
        File(dir, "summary.json").writeText(arr.toString(), Charsets.UTF_8)
    }

    /** Stage one snapshot: its dir (store.json + manifest.json +
     *  one working file) and its index.json entry. [indexBytes]
     *  is the byte count the index records for it. */
    private fun stageSnapshot(
        storeDir: File,
        id: String,
        ts: Long,
        name: String,
        reason: String,
        indexBytes: Long,
        index: JSONArray
    ) {
        val dir = File(snapshotsDir(storeDir), id)
        File(dir, "files").mkdirs()
        File(dir, "store.json").writeText("{\"snap\":\"$id\"}", Charsets.UTF_8)
        File(dir, "manifest.json").writeText(
            JSONObject()
                .put("id", id).put("ts", ts).put("name", name).put("reason", reason)
                .put("entries", JSONArray().put("store.json"))
                .toString(),
            Charsets.UTF_8
        )
        File(File(dir, "files"), "0-note.txt").writeText("working file of $id", Charsets.UTF_8)
        index.put(
            JSONObject()
                .put("id", id).put("ts", ts).put("name", name)
                .put("reason", reason).put("bytes", indexBytes)
        )
        File(snapshotsDir(storeDir), "index.json").writeText(index.toString(), Charsets.UTF_8)
    }

    private fun journalEntriesWith(stage: String): List<JSONObject> {
        val out = mutableListOf<JSONObject>()
        val arr = NovaJournal.entries()
        for (i in 0 until arr.length()) {
            val e = arr.optJSONObject(i) ?: continue
            if (e.optString("stage") == stage && e.optString("kind") == "archive") out.add(e)
        }
        return out
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        val srcDir = File(args[1])

        NovaStore.initForAccount(dir, "fxarch")
        val storeDir = NovaStore.currentFile()!!.parentFile!!

        // ---------- usage math on an empty home ----------
        val u0 = NovaArchive.usage(storeDir)
        check("empty home: journal count 0", u0.journal.count == 0)
        check("empty home: journal bytes 0", u0.journal.bytes == 0L)
        check("empty home: snapshot count 0", u0.snapshots.count == 0)
        check("empty home: snapshot bytes 0", u0.snapshots.bytes == 0L)
        check("caps of record: snapshots 24 / 64 MB", u0.snapshots.capCount == 24 && u0.snapshots.capBytes == 64L * 1024 * 1024)
        check("caps of record: journal 300 keys / 768 KB", u0.journal.capCount == 300 && u0.journal.capBytes == 3L * 256 * 1024)
        check("empty home: not near cap", !u0.nearCap && !NovaArchive.nearCap(storeDir))

        // ---------- usage math on a staged journal ----------
        val t0 = 1_700_000_000_000L
        stageSummary(storeDir, keys = 3, countEach = 4, first = t0, last = t0 + 60_000)
        val rawText = "$t0\twhere0\tBoom0: failed 1 times\n"
        File(journalDir(storeDir), "raw.log").writeText(rawText, Charsets.UTF_8)
        val u1 = NovaArchive.usage(storeDir)
        check("journal count = summary keys (3)", u1.journal.count == 3)
        val expectedJournalBytes = File(journalDir(storeDir), "summary.json").length() +
            File(journalDir(storeDir), "raw.log").length()
        check("journal bytes = the staged files' real bytes", u1.journal.bytes == expectedJournalBytes)
        check("small journal: not near cap", !u1.journal.nearCap)

        // ---------- journal export ----------
        val fakeOut = File(dir, "fake-downloads")
        val pub = FakePublisher(fakeOut)
        val exportsBefore = NovaArchive.exports(storeDir).size
        val jx = NovaArchive.exportJournal(storeDir, pub)
        check("journal export reports ok", jx.ok)
        check("journal export name is nova-journal-<ts>.json", Regex("nova-journal-\\d+\\.json").matches(jx.displayName))
        check("journal export landed through the seam", pub.names == listOf(jx.displayName) && File(fakeOut, jx.displayName).exists())
        val jxBody = try {
            JSONObject(File(fakeOut, jx.displayName).readText(Charsets.UTF_8))
        } catch (e: Exception) {
            null
        }
        check("journal export body parses", jxBody != null)
        check(
            "journal export body holds the 3 summary entries",
            (jxBody?.optJSONArray("summary")?.length() ?: 0) == 3
        )
        check(
            "journal export body holds the raw segment text",
            jxBody?.optJSONObject("raw")?.optString("raw.log", "")?.contains("Boom0") == true
        )
        check(
            "journal holds line names distinct + total counts",
            jx.holds.contains("3 distinct failures") && jx.holds.contains("12 total")
        )
        val exportsAfterJournal = NovaArchive.exports(storeDir)
        check("exports.json gained exactly one entry", exportsAfterJournal.size == exportsBefore + 1)
        val jxEntry = exportsAfterJournal.lastOrNull()
        check("journal index entry kind is journal", jxEntry?.optString("kind") == "journal")
        check(
            "journal index entry points at Download/Nova-Exports",
            jxEntry?.optString("relativePath") == "Download/Nova-Exports"
        )
        check("journal index entry holds matches the result holds", jxEntry?.optString("holds") == jx.holds)
        check("journal index entry bytes > 0", (jxEntry?.optLong("bytes", 0) ?: 0) > 0)
        check(
            "journal export was journalled (never silent)",
            journalEntriesWith("export").any { it.optString("text").contains(jx.displayName) }
        )

        // ---------- snapshot staging + usage ----------
        val index = JSONArray()
        stageSnapshot(storeDir, "1000-alpha", 1000, "Alpha", "first save", 111, index)
        stageSnapshot(storeDir, "2000-beta", 2000, "Beta", "second save", 222, index)
        val u2 = NovaArchive.usage(storeDir)
        check("snapshot count from index (2)", u2.snapshots.count == 2)
        check("snapshot bytes from index (333)", u2.snapshots.bytes == 333L)
        check("two small snapshots: not near cap", !u2.snapshots.nearCap)

        // ---------- snapshot export ----------
        val sx = NovaArchive.exportSnapshot(storeDir, "1000-alpha", pub)
        check("snapshot export reports ok", sx.ok)
        check(
            "snapshot export name is nova-snapshot-<name>-<ts>.zip",
            Regex("nova-snapshot-alpha-\\d+\\.zip").matches(sx.displayName)
        )
        val zipFile = File(fakeOut, sx.displayName)
        check("snapshot export landed through the seam", zipFile.exists())
        val zipNames = mutableListOf<String>()
        if (zipFile.exists()) {
            ZipFile(zipFile).use { z ->
                val en = z.entries()
                while (en.hasMoreElements()) zipNames.add(en.nextElement().name)
            }
        }
        check("snapshot zip holds store.json", zipNames.contains("store.json"))
        check("snapshot zip holds manifest.json", zipNames.contains("manifest.json"))
        check("snapshot zip holds the working file", zipNames.contains("files/0-note.txt"))
        val alphaEntry = NovaArchive.snapshotEntries(storeDir).first { it.optString("id") == "1000-alpha" }
        check("snapshot holds is the manifest one-liner", sx.holds == NovaArchive.manifestLine(alphaEntry))
        check("manifest one-liner names name + reason", sx.holds.contains("Alpha") && sx.holds.contains("first save"))
        val sxEntry = NovaArchive.exports(storeDir).lastOrNull()
        check("snapshot index entry kind is snapshot", sxEntry?.optString("kind") == "snapshot")
        check("snapshot index entry holds is the manifest one-liner", sxEntry?.optString("holds") == sx.holds)
        check("snapshot index entry name is the snapshot name", sxEntry?.optString("name") == "Alpha")

        // ---------- missing snapshot export: honest failure ----------
        val pubCallsBefore = pub.names.size
        val exportsBeforeMissing = NovaArchive.exports(storeDir).size
        val mx = NovaArchive.exportSnapshot(storeDir, "9999-nope", pub)
        check("missing snapshot export fails", !mx.ok)
        check("missing snapshot export says why", mx.error.contains("9999-nope"))
        check("missing snapshot export published nothing", pub.names.size == pubCallsBefore)
        check("missing snapshot export indexed nothing", NovaArchive.exports(storeDir).size == exportsBeforeMissing)

        // ---------- near-cap: snapshot COUNT leg + trip-once ----------
        val index2 = JSONArray()
        // Rebuild the index with 20 entries: 20/24 = 83% >= 80%.
        for (i in 1..20) {
            stageSnapshot(storeDir, "${10000 + i}-snap$i", 10000L + i, "Snap$i", "bulk", 10, index2)
        }
        check("snapshot count leg trips near-cap in usage", NovaArchive.usage(storeDir).snapshots.nearCap)
        val nearBefore = journalEntriesWith("near-cap").size
        check("nearCap() reports the trip", NovaArchive.nearCap(storeDir))
        check("nearCap() again still reports it", NovaArchive.nearCap(storeDir))
        check(
            "the near-cap trip was journalled exactly once",
            journalEntriesWith("near-cap").size == nearBefore + 1
        )

        // ---------- prune: oldest-first under the count cap ----------
        // 26 snapshots staged (the 20 above + 6 more) -> prune to 24.
        for (i in 21..26) {
            stageSnapshot(storeDir, "${10000 + i}-snap$i", 10000L + i, "Snap$i", "bulk", 10, index2)
        }
        check("26 snapshots staged", NovaArchive.usage(storeDir).snapshots.count == 26)
        val pruned = NovaArchive.pruneSnapshots(storeDir)
        check("prune removed exactly the 2 over the cap", pruned.size == 2)
        check("pruned ids are the two oldest", pruned == listOf("10001-snap1", "10002-snap2"))
        check("count is back at the cap (24)", NovaArchive.usage(storeDir).snapshots.count == 24)
        check(
            "pruned dirs are gone, kept dirs remain",
            !File(snapshotsDir(storeDir), "10001-snap1").exists() &&
                File(snapshotsDir(storeDir), "10003-snap3").exists()
        )
        check(
            "index no longer lists the pruned ids",
            NovaArchive.snapshotEntries(storeDir).none { it.optString("id") in pruned }
        )
        val pruneEntries = journalEntriesWith("prune")
        check("every prune was journalled", pruneEntries.size >= pruned.size)
        check(
            "prune journal entries name the pruned ids",
            pruned.all { id -> pruneEntries.any { it.optString("text").contains(id) } }
        )
        check("prune at cap is a no-op", NovaArchive.pruneSnapshots(storeDir).isEmpty())

        // ---------- prune: BYTES leg + the newest is never pruned ----------
        val storeDir2 = File(dir, "store2")
        storeDir2.mkdirs()
        val index3 = JSONArray()
        // Oldest 60 MB + newest 60 MB: over the 64 MB cap even
        // after the oldest goes — the pass must stop at the newest.
        stageSnapshot(storeDir2, "100-old", 100, "Old", "huge", 60L * 1024 * 1024, index3)
        stageSnapshot(storeDir2, "200-new", 200, "New", "huge", 60L * 1024 * 1024, index3)
        check("bytes leg trips near-cap in usage", NovaArchive.usage(storeDir2).snapshots.nearCap)
        val pruned2 = NovaArchive.pruneSnapshots(storeDir2)
        check("bytes-leg prune removed only the oldest", pruned2 == listOf("100-old"))
        check(
            "the newest snapshot is never pruned (still over cap, kept)",
            NovaArchive.snapshotEntries(storeDir2).map { it.optString("id") } == listOf("200-new") &&
                File(snapshotsDir(storeDir2), "200-new").exists()
        )

        // ---------- near-cap: journal COUNT leg ----------
        val storeDir3 = File(dir, "store3")
        storeDir3.mkdirs()
        stageSummary(storeDir3, keys = 240, countEach = 1, first = t0, last = t0)
        check("journal count leg trips at 240/300 keys (80%)", NovaArchive.usage(storeDir3).journal.nearCap)
        stageSummary(storeDir3, keys = 239, countEach = 1, first = t0, last = t0)
        check("journal count leg does not trip at 239/300 keys", !NovaArchive.usage(storeDir3).journal.nearCap)

        // ---------- near-cap: journal BYTES leg ----------
        val storeDir4 = File(dir, "store4")
        storeDir4.mkdirs()
        stageSummary(storeDir4, keys = 1, countEach = 1, first = t0, last = t0)
        val bigRaw = ByteArray(700 * 1024) { 'x'.code.toByte() }
        File(journalDir(storeDir4), "raw.log").writeBytes(bigRaw)
        check("journal bytes leg trips over 80% of 768 KB", NovaArchive.usage(storeDir4).journal.nearCap)

        // ---------- source greps: the production publisher + surface ----------
        val archiveFile = File(srcDir, "com/nova/agent/NovaArchive.kt")
        check("NovaArchive.kt present for the grep proofs", archiveFile.exists())
        val archiveText = if (archiveFile.exists()) archiveFile.readText(Charsets.UTF_8) else ""
        check(
            "production publisher mirrors the MediaStore IS_PENDING dance into Download/Nova-Exports",
            archiveText.contains("IS_PENDING") &&
                archiveText.contains("\"Download/Nova-Exports\"") &&
                archiveText.contains("MediaStore.Files.getContentUri")
        )
        val screensText = File(srcDir, "com/nova/agent/NovaScreens.kt").readText(Charsets.UTF_8)
        check(
            "the archive page renders the journal summary line + snapshot restore with the owner's warrant",
            screensText.contains("fun archivePage(") &&
                screensText.contains("NovaErrorJournal.summaryLine(storeDir)") &&
                screensText.contains("NovaSnapshots.restore(storeDir, id, ownerRequested = true)")
        )
        val mainText = File(srcDir, "com/nova/agent/NovaMainActivity.kt").readText(Charsets.UTF_8)
        check(
            // vc130 FREEZE RE-POINT (2026-11-21; fence §6g): the Settings list —
            // door included — moved from NovaMainActivity into NovaSettings in
            // the reskin; the door stands there as archiveIndexRow in the same
            // card form, routing to the same setpage/archive target.
            // BUILD 94 RE-PIN (vc186 freeze, 2026-11-28; RP-94S-3):
            // the appended Logs & snapshots door is gone — Logs
            // is a real CATEGORIES tab now and the old "archive"
            // key rides the resolveKey alias into it. The leg's
            // claim (the archive surface has a standing Settings
            // door) stands in the new shape.
            "the Settings list carries the Logs tab, the archive surface's own category (build 94)",
            File(srcDir, "com/nova/agent/NovaSettings.kt").readText(Charsets.UTF_8).let { it.contains("Category(\"logs\", \"Logs\"") && it.contains("\"archive\" to \"logs\"") }
        )
        val settingsText = File(srcDir, "com/nova/agent/NovaSettings.kt").readText(Charsets.UTF_8)
        check(
            // BUILD 94 RE-PIN (vc186 freeze, 2026-11-28; RP-94S-3):
            // the "archive" key resolves through the alias to
            // the "logs" branch, whose page renders the archive
            // surface inside it (logsPage calls archivePage).
            "the setpage/archive target resolves through the alias to the Logs branch + title, the archive page inside it (UiFlat F-B3 substance)",
            settingsText.contains("\"logs\" -> logsPage(act, inner, refresh)") &&
                settingsText.contains("\"logs\" -> \"Logs\"") &&
                settingsText.contains("NovaScreens.archivePage(act, inner, refresh)")
        )

        if (failures == 0) {
            println("VC97 ARCHIVE FIXTURE: ALL PASS ($checks checks)")
        } else {
            println("VC97 ARCHIVE FIXTURE: $failures FAILURES of $checks checks")
            kotlin.system.exitProcess(1)
        }
    }
}
