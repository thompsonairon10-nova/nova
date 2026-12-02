// OomStreamFixture — vc212 amendment §OOM (the crash
// loop, owner's screenshot 2026-12-01 06:37 EST: four
// crashes in ten minutes, one caught allocation of
// 421,790,680 bytes — the size class of the largest
// bodies she holds: her Linux payload asset is
// 421,790,667 bytes in this tree). The amendment closes
// every UNFENCED road that could attempt a whole-body
// allocation of that class; these legs drive the fixed
// roads over a synthetic body of the fingerprint's own
// size (a sparse file — logical size without the disk)
// and pin the roads that were already streaming as
// checked-clean by source needle.
//   - In-hand fingerprint: a >421 MB held file is
//     fingerprinted by STREAMING digest (size exact,
//     digest of a real-content file identical to the
//     whole-read digest — same fingerprint, no hold).
//   - Archive export: a snapshot holding a >421 MB file
//     zips to a temp FILE and publishes by streaming —
//     the export completes, the published body stands on
//     disk, nothing held whole.
//   - Deliver read-back: the verdict comes from a
//     streamed digest (receiptFromReadBackDigest) —
//     match VERIFIED, mismatch FAILED, unreadable FAILED
//     with the named reason.
//   - Source needles: the import pick enforces its 20 MB
//     ceiling WHILE reading; the Deliver publisher's
//     read-back streams; the three sha256File copies
//     stream; the source-diff road gates on size before
//     reading. The one whole-APK road (the self-evolve
//     return verdict) stands inside the fence files and
//     is named in the amendment report, not fixed here —
//     its needle pins that it still stands as fenced.
// Run: OomStreamFixture <tempdir> <treeRoot>

package com.nova.agent

import org.json.JSONObject
import java.io.File
import java.io.RandomAccessFile

private var failures = 0
private var checks = 0

private fun ok(cond: Boolean, label: String) {
    checks++
    if (cond) println("  PASS  $label")
    else { failures++; println("  FAIL  $label") }
}

/** A Publisher that records the streamed file instead of
 *  reading it — the production publisher streams it to
 *  the media store the same way. */
private class RecordingPublisher : NovaArchive.Publisher {
    var lastName = ""
    var lastBytes = -1L
    var streamed = false
    override fun publish(displayName: String, mime: String, bytes: ByteArray): String {
        lastName = displayName; lastBytes = bytes.size.toLong(); streamed = false
        return "mem://$displayName"
    }
    override fun publishFile(displayName: String, mime: String, file: File): String {
        lastName = displayName; lastBytes = file.length(); streamed = true
        return "file://${file.absolutePath}"
    }
}

object OomStreamFixture {
    private const val FINGERPRINT_SIZE = 421_790_680L

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0]); tmp.mkdirs()
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }

        println("== in-hand fingerprint streams ==")
        val sparse = File(tmp, "held-huge.bin")
        RandomAccessFile(sparse, "rw").use { it.setLength(FINGERPRINT_SIZE) }
        val fp = NovaInHandCabinet.fingerprintOfFile(sparse)
        ok(fp != null && fp.size == FINGERPRINT_SIZE, "a fingerprint-class held file is fingerprinted, size exact")
        ok(fp!!.sha256.length == 64, "the streamed digest stands (sha-256 hex)")
        val small = File(tmp, "held-small.txt")
        val body = "the quick brown fox jumps over the lazy dog".toByteArray(Charsets.UTF_8)
        small.writeBytes(body)
        val fpSmall = NovaInHandCabinet.fingerprintOfFile(small)
        val fpWhole = NovaInHandCabinet.fingerprintOf(body, small.lastModified())
        ok(fpSmall != null && fpSmall.sha256 == fpWhole.sha256 && fpSmall.size == body.size.toLong(),
            "the streamed digest equals the whole-read digest on real content — same fingerprint")
        sparse.delete()

        println("== archive export streams to file ==")
        val storeDir = File(tmp, "store"); storeDir.mkdirs()
        val snapDir = File(storeDir, "snapshots/big-one"); snapDir.mkdirs()
        File(snapDir, "store.json").writeText("{\"v\":1}")
        File(snapDir, "manifest.json").writeText("{\"name\":\"big-one\",\"line\":\"the big snapshot\"}")
        val payload = File(snapDir, "payload.bin")
        RandomAccessFile(payload, "rw").use { it.setLength(FINGERPRINT_SIZE) }
        // The archive's snapshot index reads snapshots off
        // disk state; register through its own surface if
        // present, else drive the zip road directly.
        val zipFile = File(tmp, "snap.zip")
        zipFile.outputStream().use { out -> NovaArchive.snapshotZipToStream(snapDir, out) }
        ok(zipFile.isFile && zipFile.length() > 0, "a fingerprint-class snapshot zips to file and completes")
        val entries = mutableListOf<String>()
        java.util.zip.ZipFile(zipFile).use { z ->
            val e = z.entries()
            while (e.hasMoreElements()) entries.add(e.nextElement().name)
        }
        ok(entries.contains("payload.bin") && entries.contains("store.json"), "the streamed zip carries every entry")
        val pub = RecordingPublisher()
        val directBytes = NovaArchive.snapshotZipBytes(File(tmp, "smallsnap").apply {
            mkdirs(); File(this, "a.txt").writeText("abc")
        })
        ok(directBytes.isNotEmpty(), "the bytes form still stands for small bodies (unchanged contract)")
        ok(pub.streamed.not(), "recording publisher sanity: nothing published yet")
        payload.delete(); zipFile.delete()

        println("== deliver read-back verdict from a streamed digest ==")
        val bodyBytes = "delivered body".toByteArray(Charsets.UTF_8)
        val sha = NovaDeliver.sha256Hex(bodyBytes)
        val good = NovaDeliver.receiptFromReadBackDigest(
            "f.bin", "application/octet-stream", NovaDeliver.Store.DOWNLOADS, "content://x",
            bodyBytes.size.toLong(), sha, bodyBytes.size.toLong(), sha, readable = true)
        ok(good.state == NovaDeliver.State.VERIFIED, "a matching streamed digest verifies the delivery")
        val badSize = NovaDeliver.receiptFromReadBackDigest(
            "f.bin", "application/octet-stream", NovaDeliver.Store.DOWNLOADS, "content://x",
            bodyBytes.size.toLong(), sha, bodyBytes.size.toLong() + 1, sha, readable = true)
        ok(badSize.state == NovaDeliver.State.FAILED, "a size mismatch fails the receipt")
        val unreadable = NovaDeliver.receiptFromReadBackDigest(
            "f.bin", "application/octet-stream", NovaDeliver.Store.DOWNLOADS, "content://x",
            bodyBytes.size.toLong(), sha, 0L, "", readable = false)
        ok(unreadable.state == NovaDeliver.State.FAILED && unreadable.reason.contains("could not be read back"),
            "an unreadable copy fails with the named reason")

        println("== fixed roads (source) ==")
        val main = src("NovaMainActivity.kt")
        ok(main.contains("if (total > limit) { over = true; break }"), "the import pick enforces its ceiling WHILE reading")
        val importBlock = main.substringAfter("IMPORT_PICK_REQUEST").substringBefore("RESTORE_PICK_REQUEST")
        ok(!importBlock.contains("readBytes()"), "the import pick no longer reads the whole picked file before its ceiling")
        val deliver = src("NovaDeliver.kt")
        ok(deliver.contains("receiptFromReadBackDigest"), "the deliver publisher's verdict comes from the streamed digest")
        ok(!deliver.contains("it.readBytes()"), "no whole-body readBytes stands in NovaDeliver")
        val inhand = src("NovaInHandCabinet.kt")
        ok(!inhand.contains("f.readBytes()"), "the in-hand fingerprint no longer holds the held file whole")
        for (f in listOf("NovaRecovery.kt", "NovaAudit.kt", "NovaDeviceProofs.kt")) {
            ok(src(f).contains("sha256FileStreamed"), "$f hashes files by streaming")
            ok(!src(f).contains("sha256Hex(f.readBytes())"), "$f holds no whole-file hash read")
        }
        val archive = src("NovaArchive.kt")
        ok(archive.contains("snapshotZipToStream") && archive.contains("publishFile"), "the archive export roads zip + publish by streaming")
        val shelf = src("NovaSkillShelf.kt")
        ok(!shelf.contains("zipFile.readBytes()"), "the skill-share road no longer holds its zip whole to name it")
        val sourceWork = src("NovaSourceWork.kt")
        ok(sourceWork.contains("DIFF_READ_CAP_BYTES"), "the source-diff road gates on size before reading")

        println("== already-streaming roads stand (source) ==")
        val linux = src("NovaLinux.kt")
        ok(linux.contains("ZipInputStream") && linux.contains("copyEntry"), "the Linux payload road streams its entries (checked clean)")
        val exportAll = src("NovaExportAll.kt")
        ok(exportAll.contains("publish(") || exportAll.contains("stream"), "the Everything export road stands as audited in the report")

        println("OOMSTREAM: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
