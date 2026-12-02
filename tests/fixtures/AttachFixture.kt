package com.nova.agent

import org.json.JSONObject
import java.io.BufferedOutputStream
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * AttachFixture — host proof for the F-AC uploads receipt
 * (owner addition 2026-11-16 05:22 EST: "make sure she can
 * upload anything — all files, even apk"), the parts the host
 * harness can honestly reach, all through NovaAttach's pure
 * receipt core ([NovaAttach.receiptFromBytes] + the stored
 * read-back doors) against a throwaway store dir:
 *
 *  - a TEXT file: receipt + byte-exact stored read-back + text
 *    read-back identical to the payload;
 *  - a MIS-TYPED text file (code the picker reports as
 *    application/octet-stream): the picker's MIME is preserved
 *    verbatim on the record AND the content sniff still reads
 *    it as text;
 *  - a file with NO reported MIME: the guessed MIME is flagged
 *    `mimeGuessed`, never passed off as reported;
 *  - a ZIP-SHAPED BINARY under a non-zip name/MIME: not refused,
 *    stored byte-exact (NULs and CRLFs intact), contents listed;
 *  - an UNKNOWN BINARY (firmware.bin, no MIME): not refused, no
 *    readError, stored byte-exact, base64 read-back round-trips;
 *  - a LATIN-1 text file: decoded via the named fallback, not
 *    mangled by a forced UTF-8 decode;
 *  - a REAL APK (the lane's own built package, passed as an
 *    arg): kind apk, stored byte-exact, contents listing names
 *    AndroidManifest.xml, the receipt ceiling admits its real
 *    size, and its manifest facts are read on the host by
 *    aapt2 (the host-reachable manifest path). The on-device
 *    leg — NovaAutoRun.inspectApk reading the STORED file via
 *    PackageManager, and NovaBridge.installApk handing it to
 *    Android's installer — is a DEVICE GATE, named as such in
 *    work/close-uploads.md; PackageManager cannot run on this
 *    host and nothing here fakes it.
 *  - the type gate itself: isSupported answers true for names
 *    the v14 whitelist refused outright (.bin, .docx, .kt, an
 *    extensionless file).
 *
 * F-AH (phase 1.5 — the streaming receipt, owner ceiling
 * F-AF §3): the same receipt driven as a STREAM
 * ([NovaAttach.receiptFromStream]) —
 *  - the ceiling constant IS 943_718_400 (900 MB — the
 *    owner's word of 2026-11-26, re-pinned by the attach-fix
 *    lane over the F-AF §3 2 GB figure) and the bridge-save
 *    threshold behind handles() did not move;
 *  - a ~200 MB generated binary — far above the old 64 MB
 *    in-memory ceiling — lands byte-identical (streaming hash
 *    equality both ways), carries NO base64 on its record, and
 *    reports monotonic progress ending done at the full size;
 *    the whole-file read-back doors refuse it by their named
 *    in-memory limit while the streaming / ranged doors read
 *    it exactly;
 *  - a ~67 MB text file decodes streaming: true total char
 *    count, the capped view is the file's real prefix;
 *  - a ~17 MB zip lists from the stored FILE (central
 *    directory walk), byte-exact in the store;
 *  - the real APK received as a stream keeps its phase-1
 *    outcomes (kind, listing, hash);
 *  - refusals are honest and leave NOTHING behind: declared
 *    over-ceiling, mid-stream over-ceiling (injected small
 *    ceiling), insufficient free space before receipt and
 *    mid-stream (injected free-space seam), a stream that
 *    fails partway, and a stream that ends before its
 *    declared size — each names its real reason, claims no
 *    store, and leaves no partial (.part) file.
 *  Memory boundedness is by construction and asserted where
 *  the host can see it: the copy buffer constant is 64 KB,
 *  the streamed receipt's entry point takes an InputStream
 *  (never a whole-file ByteArray), and the 200 MB record
 *  provably carries no whole-file materialisation (no
 *  base64 field). A real on-device 900 MB receipt is a DEVICE
 *  GATE, named in work/close-uploads.md, not claimed here.
 *
 * W-SEAMS-B (the download poll bound): the poller's old
 * 30-minute TOTAL bound is replaced by a progress/stall bound
 * ([NovaAttach.DownloadStallTracker]) — the section at the end
 * proves its host-reachable shape with an injected clock:
 * progress (byte movement or a state change) resets the stall
 * clock, steady progress past the old 30-minute total never
 * stalls, and no progress still fails at the window.
 *
 * Usage: AttachFixture <tempdir> [realApkPath] [aapt2Path]
 */
object AttachFixture {
    private var failures = 0
    private var skips = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun skip(name: String, why: String) {
        skips++
        println("SKIP $name — $why")
    }

    private fun sha(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it.toInt() and 0xFF) }

    /** A 4 KB ranged read of the stored file at [offset] equals
     *  the original's bytes there (the over-limit read-back door). */
    private fun rangedEquals(id: String, store: File, orig: ByteArray, offset: Int): Boolean {
        val want = minOf(4096, orig.size - offset)
        if (want <= 0) return true
        val got = NovaAttach.readStoredRange(id, offset.toLong(), want, store) ?: return false
        if (got.size != want) return false
        for (i in 0 until want) if (got[i] != orig[offset + i]) return false
        return true
    }

    private fun zipBytes(entries: List<Pair<String, ByteArray>>): ByteArray {
        val bos = ByteArrayOutputStream()
        ZipOutputStream(bos).use { z ->
            for ((name, data) in entries) {
                z.putNextEntry(ZipEntry(name))
                z.write(data)
                z.closeEntry()
            }
        }
        return bos.toByteArray()
    }

    // ---------- F-AH streaming helpers ----------

    /** Streaming SHA-256 of a file (never materialises it). */
    private fun streamSha(f: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        FileInputStream(f).use { input ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buf)
                if (n < 0) break
                if (n > 0) md.update(buf, 0, n)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it.toInt() and 0xFF) }
    }

    /** One deterministic 64 KB pattern block: byte i of the
     *  BLOCK is ((i * 31 + 7) % 251); files are the block
     *  repeated (the tail cut short). */
    private val patternBlock = ByteArray(64 * 1024) { i -> ((i * 31 + 7) % 251).toByte() }

    /** Write [size] pattern bytes to [f] streaming; returns
     *  the SHA-256 computed as it was written. */
    private fun writePatternFile(f: File, size: Long): String {
        val md = MessageDigest.getInstance("SHA-256")
        BufferedOutputStream(FileOutputStream(f)).use { out ->
            var left = size
            while (left > 0) {
                val n = minOf(left, patternBlock.size.toLong()).toInt()
                out.write(patternBlock, 0, n)
                md.update(patternBlock, 0, n)
                left -= n
            }
        }
        return md.digest().joinToString("") { "%02x".format(it.toInt() and 0xFF) }
    }

    /** A generating stream: yields [total] pattern bytes
     *  without backing storage; throws once [failAfter] bytes
     *  have been produced when failAfter >= 0. */
    private class GenStream(private val total: Long, private val failAfter: Long = -1) : InputStream() {
        private var produced = 0L
        override fun read(): Int {
            val b = ByteArray(1)
            val n = read(b, 0, 1)
            return if (n < 0) -1 else b[0].toInt() and 0xFF
        }

        override fun read(b: ByteArray, off: Int, len: Int): Int {
            if (failAfter >= 0 && produced >= failAfter) throw IOException("simulated stream failure")
            if (produced >= total) return -1
            var n = minOf(len.toLong(), total - produced)
            if (failAfter >= 0) n = minOf(n, failAfter - produced)
            val ni = n.toInt()
            for (i in 0 until ni) b[off + i] = (((produced + i) * 31 + 7) % 251).toByte()
            produced += ni
            return ni
        }
    }

    private fun storeFileCount(dir: File): Int = dir.listFiles()?.size ?: 0
    private fun storeHasPartials(dir: File): Boolean =
        dir.listFiles()?.any { it.name.endsWith(".part") } == true

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        val store = File(dir, "attachments")
        store.mkdirs()

        // ---------- the retired whitelist ----------
        check(
            "no type gate: .bin/.docx/.kt/extensionless all supported",
            NovaAttach.isSupported("firmware.bin", "application/octet-stream") &&
                NovaAttach.isSupported("report.docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document") &&
                NovaAttach.isSupported("Main.kt", "") &&
                NovaAttach.isSupported("noextension", "")
        )

        // ---------- text file: receipt + read-back ----------
        val textPayload = "hello uploads\nline two — ünïcode ✓\nthird line\n"
        val textBytes = textPayload.toByteArray(Charsets.UTF_8)
        val t = NovaAttach.receiptFromBytes("notes.txt", "text/plain", textBytes, store)
        check("text: kind is text", t.optString("kind") == "text")
        check("text: no readError", !t.has("readError"))
        check("text: reported MIME preserved", t.optString("mime") == "text/plain" && !t.has("mimeGuessed"))
        check("text: record text identical to payload", t.optString("text") == textPayload)
        check("text: sha256 recorded correctly", t.optString("sha256") == sha(textBytes))
        check("text: stored flag + id present", t.optBoolean("stored") && t.has("id"))
        val tBack = NovaAttach.readStoredBytes(t.optString("id"), store)
        check("text: stored read-back byte-exact", tBack != null && tBack.contentEquals(textBytes))
        check("text: stored text read-back identical", NovaAttach.readStoredText(t.optString("id"), store) == textPayload)

        // ---------- memory build 52: the record prune ----------
        // The record a chat message keeps drops its inlined
        // text (the bytes live in the store); the id reads
        // the full text back; the length fact survives.
        val prunedT = NovaMemoryPrune.pruneAttachmentRecord(t)
        check(
            "prune52: inlined text dropped, textTotal kept, store reads the original back",
            !prunedT.has("text") && prunedT.optInt("textTotal", 0) == textPayload.length &&
                NovaAttach.readStoredText(prunedT.optString("id"), store) == textPayload &&
                t.optString("text") == textPayload
        )
        val noId = JSONObject().put("name", "loose.txt").put("text", "unbacked words")
        check(
            "prune52: an id-less record keeps its text (nothing backs it)",
            NovaMemoryPrune.pruneAttachmentRecord(noId).optString("text") == "unbacked words"
        )

        // ---------- mis-typed code: MIME preserved, sniff reads it ----------
        val codePayload = "fun main() {\n    println(\"hi\")\n}\n"
        val codeBytes = codePayload.toByteArray(Charsets.UTF_8)
        val c = NovaAttach.receiptFromBytes("Main.kt", "application/octet-stream", codeBytes, store)
        check("code: picker MIME preserved verbatim", c.optString("mime") == "application/octet-stream")
        check("code: kind is text (ext/sniff, not the MIME)", c.optString("kind") == "text")
        check("code: text read back identical", c.optString("text") == codePayload)

        // ---------- no reported MIME: guess is flagged ----------
        val g = NovaAttach.receiptFromBytes("Main.kt", "", codeBytes, store)
        check("guess: mimeGuessed flagged", g.optBoolean("mimeGuessed"))
        check("guess: still read as text", g.optString("kind") == "text" && g.optString("text") == codePayload)

        // ---------- zip-shaped binary under a wrong name ----------
        val innerText = "inside the container\n"
        val innerBin = byteArrayOf(0, 1, 2, 13, 10, 0, -1, -128, 42)
        val zipPayload = zipBytes(listOf("a.txt" to innerText.toByteArray(Charsets.UTF_8), "dir/b.bin" to innerBin))
        val z = NovaAttach.receiptFromBytes("bundle.dat", "application/octet-stream", zipPayload, store)
        check("zip-shaped: not refused (no readError)", !z.has("readError"))
        check("zip-shaped: contents listed", z.optBoolean("listing") && z.optInt("entryCount") == 2)
        check(
            "zip-shaped: listing names both entries",
            z.optString("text").contains("a.txt") && z.optString("text").contains("dir/b.bin")
        )
        val zBack = NovaAttach.readStoredBytes(z.optString("id"), store)
        check("zip-shaped: stored bytes byte-exact (NUL/CRLF intact)", zBack != null && zBack.contentEquals(zipPayload))

        // ---------- unknown binary: stored, never refused ----------
        val binPayload = ByteArray(4096) { i -> ((i * 31 + 7) % 251).toByte() }
        binPayload[100] = 0
        binPayload[200] = 13
        binPayload[201] = 10
        val b = NovaAttach.receiptFromBytes("firmware.bin", "", binPayload, store)
        check("binary: not refused (no readError)", !b.has("readError"))
        check("binary: kind is file, not forced to text", b.optString("kind") == "file")
        check("binary: stored byte-exact", NovaAttach.readStoredBytes(b.optString("id"), store)?.contentEquals(binPayload) == true)
        val b64 = NovaAttach.readStoredBase64(b.optString("id"), store)
        check(
            "binary: base64 read-back round-trips",
            b64 != null && android.util.Base64.decode(b64, android.util.Base64.NO_WRAP).contentEquals(binPayload)
        )
        check("binary: inline base64 rides the record when it fits", b.optString("base64").isNotEmpty())

        // ---------- latin-1 text: named fallback, no mangling ----------
        val latinPayload = "café, naïve, façade\n"
        val latinBytes = latinPayload.toByteArray(Charsets.ISO_8859_1)
        val l = NovaAttach.receiptFromBytes("legacy.txt", "text/plain", latinBytes, store)
        check("latin-1: text identical after decode", l.optString("text") == latinPayload)
        check(
            "latin-1: encoding named honestly",
            l.optString("textEncoding").startsWith("iso-8859-1")
        )

        // ---------- a real APK ----------
        val apkPath = if (args.size > 1) args[1] else ""
        val apkFile = if (apkPath.isNotEmpty()) File(apkPath) else null
        if (apkFile == null || !apkFile.exists()) {
            skip("apk checks", "no real APK path supplied (arg 1)")
        } else {
            val apkBytes = apkFile.readBytes()
            val a = NovaAttach.receiptFromBytes(apkFile.name, "application/vnd.android.package-archive", apkBytes, store)
            check("apk: kind is apk", a.optString("kind") == "apk")
            check("apk: not refused (no readError)", !a.has("readError"))
            check("apk: stored flag + id present", a.optBoolean("stored") && a.has("id"))
            check("apk: sha256 recorded correctly", a.optString("sha256") == sha(apkBytes))
            // vc107 correction, pre-freeze: the shipped file this
            // case rides grew past IN_MEMORY_READ_LIMIT (64 MB)
            // with the inside-Linux payload — over the limit,
            // readStoredBytes answers null BY DESIGN (NovaAttach's
            // documented contract: big files answer through
            // storedSha256 / readStoredRange, never a whole-file
            // materialisation). Byte-exactness is asserted through
            // those doors: the stored file's streaming SHA-256
            // equals the original's, and ranged reads at the head,
            // middle and tail match the original's bytes there.
            // Under the limit the whole-file read-back stands.
            val aId = a.optString("id")
            if (apkBytes.size.toLong() <= NovaAttach.IN_MEMORY_READ_LIMIT) {
                val aBack = NovaAttach.readStoredBytes(aId, store)
                check("apk: stored read-back byte-exact (zip bytes unmangled)", aBack != null && aBack.contentEquals(apkBytes))
            } else {
                check(
                    "apk: stored read-back byte-exact (zip bytes unmangled; over the in-memory limit, proven by the streaming doors)",
                    NovaAttach.storedSha256(aId, store) == sha(apkBytes) &&
                        rangedEquals(aId, store, apkBytes, 0) &&
                        rangedEquals(aId, store, apkBytes, apkBytes.size / 2) &&
                        rangedEquals(aId, store, apkBytes, apkBytes.size - 4096)
                )
            }
            check(
                "apk: contents listing names AndroidManifest.xml",
                a.optBoolean("listing") && a.optString("text").contains("AndroidManifest.xml")
            )
            check(
                "apk: receipt ceiling admits a real APK (${apkBytes.size} bytes)",
                apkBytes.size <= NovaAttach.MAX_FILE_BYTES
            )
            // Manifest facts via the host-reachable path (aapt2).
            // The production parser is PackageManager
            // (NovaAutoRun.inspectApk) — device-only, named as a
            // device gate in the work note, never faked here.
            val aapt2 = if (args.size > 2) args[2] else ""
            if (aapt2.isEmpty() || !File(aapt2).exists()) {
                skip("apk manifest (aapt2)", "no aapt2 path supplied (arg 2) — device gate: inspectApk on the stored file")
            } else {
                val out = try {
                    val p = ProcessBuilder(aapt2, "dump", "badging", apkFile.absolutePath)
                        .redirectErrorStream(true).start()
                    val txt = p.inputStream.readBytes().toString(Charsets.UTF_8)
                    p.waitFor()
                    txt
                } catch (e: Exception) {
                    ""
                }
                val pkg = Regex("""package: name='([^']+)'""").find(out)?.groupValues?.get(1) ?: ""
                check("apk manifest (aapt2): package parsed from the real APK", pkg.isNotEmpty())
                check("apk manifest (aapt2): a permission is listed", out.contains("uses-permission:"))
                println("INFO apk package=$pkg size=${apkBytes.size}")
            }
        }

        // ---------- combine(): stored binaries are named honestly ----------
        val multi = NovaAttach.combine(listOf(t, b))
        check("combine: multi kind + count", multi.optString("kind") == "multi" && multi.optInt("count") == 2)
        check(
            "combine: binary named with its stored id, not 'cannot read'",
            multi.optString("text").contains("firmware.bin") &&
                multi.optString("text").contains(b.optString("id")) &&
                !multi.optString("text").contains("cannot read its contents")
        )

        // ================= F-AH: the streaming receipt =================

        // ---------- the ceiling of record ----------
        // Re-pinned by the attach-fix lane (2026-11-26): the
        // owner's word of 2026-11-26 ("Change the upload
        // storage 900mb") supersedes the F-AF §3 2 GB figure
        // this leg pinned before.
        check(
            "ceiling: MAX_FILE_BYTES is the owner's 900 MB (943_718_400)",
            NovaAttach.MAX_FILE_BYTES == 943_718_400L
        )
        check(
            "ceiling: streaming copy buffer is bounded at 64 KB by construction",
            NovaAttach.STREAM_BUFFER_BYTES == 64 * 1024 && NovaAttach.HEAD_SAMPLE_BYTES == 8192
        )
        check(
            "handles(): bridge-save threshold unmoved by the ceiling change",
            NovaAttach.BRIDGE_SAVE_BYTES == 15 * 1024 * 1024 &&
                NovaAttach.handles(JSONObject().put("name", "x").put("size", NovaAttach.BRIDGE_SAVE_BYTES + 1L)) &&
                !NovaAttach.handles(JSONObject().put("name", "x").put("size", 1024L)) &&
                NovaAttach.handles(JSONObject().put("name", "x").put("url", "https://example.invalid/f"))
        )

        // ---------- streamed small files keep phase-1 outcomes ----------
        val st = FileInputStream(File(dir, "seed-text").apply { writeBytes(textBytes) }).use { input ->
            NovaAttach.receiptFromStream("notes.txt", "text/plain", input, textBytes.size.toLong(), store)
        }
        check("stream text: kind + identical text", st.optString("kind") == "text" && st.optString("text") == textPayload)
        check("stream text: sha + stored read-back byte-exact",
            st.optString("sha256") == sha(textBytes) &&
                NovaAttach.readStoredBytes(st.optString("id"), store)?.contentEquals(textBytes) == true)
        val sz = ByteArrayInputStream(zipPayload).use { input ->
            NovaAttach.receiptFromStream("bundle.dat", "application/octet-stream", input, zipPayload.size.toLong(), store)
        }
        check("stream zip-shaped: listed + byte-exact",
            sz.optBoolean("listing") && sz.optInt("entryCount") == 2 &&
                NovaAttach.readStoredBytes(sz.optString("id"), store)?.contentEquals(zipPayload) == true)

        // ---------- (a) a ~200 MB binary, streamed ----------
        val bigSize = 200L * 1024 * 1024
        val bigFile = File(dir, "big-source.bin")
        val bigSha = writePatternFile(bigFile, bigSize)
        check("stream big: generated source is above the old 64 MB ceiling", bigSize > 64L * 1024 * 1024)
        val progress = mutableListOf<NovaAttach.ReceiptProgress>()
        val big = FileInputStream(bigFile).use { input ->
            NovaAttach.receiptFromStream("big-firmware.bin", "", input, bigSize, store) { p -> progress.add(p) }
        }
        check("stream big: received, no readError", !big.has("readError") && big.optBoolean("stored") && big.has("id"))
        check("stream big: kind is file, size is the real size",
            big.optString("kind") == "file" && big.optLong("size") == bigSize)
        check("stream big: record sha256 == source streaming hash", big.optString("sha256") == bigSha)
        check("stream big: NO whole-file materialisation on the record (no base64)", !big.has("base64"))
        val bigId = big.optString("id")
        check("stream big: stored size exact", NovaAttach.storedSize(bigId, store) == bigSize)
        check("stream big: stored streaming hash == source hash (byte-identical)",
            NovaAttach.storedSha256(bigId, store) == bigSha)
        check("stream big: progress reported, monotonic, ends done at full size",
            progress.size >= 2 &&
                progress.zipWithNext().all { (a, b) -> b.bytesCopied >= a.bytesCopied } &&
                progress.last().done && progress.last().bytesCopied == bigSize)
        check("stream big: whole-file doors refuse by their named limit (null, not OOM)",
            NovaAttach.readStoredBytes(bigId, store) == null && NovaAttach.readStoredBase64(bigId, store) == null)
        val headRange = NovaAttach.readStoredRange(bigId, 0, 4096, store)
        check("stream big: ranged read returns the exact head bytes",
            headRange != null && headRange.contentEquals(patternBlock.copyOf(4096)))
        val tailRange = NovaAttach.readStoredRange(bigId, bigSize - 4096, 4096, store)
        check("stream big: ranged read returns the exact tail bytes",
            tailRange != null && tailRange.contentEquals(
                patternBlock.copyOfRange(patternBlock.size - 4096, patternBlock.size)
            ))
        val sinkMd = MessageDigest.getInstance("SHA-256")
        val sink = object : OutputStream() {
            override fun write(b: ByteArray, off: Int, len: Int) { sinkMd.update(b, off, len) }
            override fun write(b: Int) { sinkMd.update(b.toByte()) }
        }
        val copied = NovaAttach.copyStoredTo(bigId, sink, store)
        check("stream big: streaming copy-out is byte-identical",
            copied == bigSize &&
                sinkMd.digest().joinToString("") { "%02x".format(it.toInt() and 0xFF) } == bigSha)
        bigFile.delete()

        // ---------- streamed text above the old ceiling ----------
        val line = "streaming line — the quick brown fox jumps.\n"
        val lineBytes = line.toByteArray(Charsets.UTF_8)
        // ASCII apart from the em dash: char count != byte count,
        // so build the expectation from the decoded string itself.
        val textFileSize = 67L * 1024 * 1024
        val repeats = (textFileSize / lineBytes.size).toInt()
        val textFile = File(dir, "big-text.txt")
        BufferedOutputStream(FileOutputStream(textFile)).use { out ->
            repeat(repeats) { out.write(lineBytes) }
        }
        val textTotalBytes = textFile.length()
        val textSha = streamSha(textFile)
        val expectedTotalChars = line.length.toLong() * repeats
        val bt = FileInputStream(textFile).use { input ->
            NovaAttach.receiptFromStream("big-log.txt", "text/plain", input, textTotalBytes, store)
        }
        check("stream text big: kind text, no readError", bt.optString("kind") == "text" && !bt.has("readError"))
        check("stream text big: sha + stored size exact",
            bt.optString("sha256") == textSha && NovaAttach.storedSize(bt.optString("id"), store) == textTotalBytes)
        check("stream text big: TRUE total char count from the streaming decode",
            bt.optLong("textTotal") == expectedTotalChars)
        val expectedPrefix = buildString {
            while (length < NovaAttach.TEXT_STORE_CAP) append(line)
        }.substring(0, NovaAttach.TEXT_STORE_CAP)
        check("stream text big: model view is the file's real prefix, clipped + named",
            bt.optString("text") == expectedPrefix && bt.optBoolean("textClipped"))
        val prefixDoor = NovaAttach.readStoredTextPrefix(bt.optString("id"), 100, store)
        check("stream text big: bounded text door reads prefix + total",
            prefixDoor != null && prefixDoor.first == line.repeat(3).substring(0, 100) &&
                prefixDoor.second == expectedTotalChars)
        textFile.delete()

        // ---------- a ~17 MB zip, listed from the stored file ----------
        val zipFile = File(dir, "big-archive.zip")
        ZipOutputStream(BufferedOutputStream(FileOutputStream(zipFile))).use { z ->
            z.putNextEntry(ZipEntry("readme.txt"))
            z.write("inside the big archive\n".toByteArray(Charsets.UTF_8))
            z.closeEntry()
            z.putNextEntry(ZipEntry("payload.bin"))
            // Incompressible payload (seeded random): a
            // compressible one would let DEFLATE shrink the
            // archive under the small read-back bound and the
            // file-walker path would never be exercised.
            val rnd = java.util.Random(42)
            val rbuf = ByteArray(1024 * 1024)
            var left = 17L * 1024 * 1024
            while (left > 0) {
                val n = minOf(left, rbuf.size.toLong()).toInt()
                rnd.nextBytes(rbuf)
                z.write(rbuf, 0, n)
                left -= n
            }
            z.closeEntry()
        }
        val zipSize = zipFile.length()
        val zipSha = streamSha(zipFile)
        check("stream zip big: archive is above the small read-back bound", zipSize > NovaAttach.SMALL_READBACK_BYTES)
        val bz = FileInputStream(zipFile).use { input ->
            NovaAttach.receiptFromStream("archive.zip", "application/zip", input, zipSize, store)
        }
        check("stream zip big: listed from the file, both entries named",
            bz.optBoolean("listing") && bz.optInt("entryCount") == 2 &&
                bz.optString("text").contains("readme.txt") && bz.optString("text").contains("payload.bin"))
        check("stream zip big: stored byte-identical (streaming hash)",
            bz.optString("sha256") == zipSha && NovaAttach.storedSha256(bz.optString("id"), store) == zipSha)
        zipFile.delete()

        // ---------- the real APK, received as a stream ----------
        if (apkFile != null && apkFile.exists()) {
            val sa = FileInputStream(apkFile).use { input ->
                NovaAttach.receiptFromStream(apkFile.name, "application/vnd.android.package-archive", input, apkFile.length(), store)
            }
            check("stream apk: kind apk + listing names AndroidManifest.xml",
                sa.optString("kind") == "apk" && sa.optBoolean("listing") &&
                    sa.optString("text").contains("AndroidManifest.xml"))
            check("stream apk: sha + stored streaming hash match the file",
                sa.optString("sha256") == streamSha(apkFile) &&
                    NovaAttach.storedSha256(sa.optString("id"), store) == streamSha(apkFile))
        } else {
            skip("stream apk checks", "no real APK path supplied (arg 1)")
        }

        // ---------- (c) honest refusals leave NOTHING behind ----------
        val beforeRefusals = storeFileCount(store)

        val oc1 = NovaAttach.receiptFromStream(
            "too-big.bin", "", ByteArrayInputStream(ByteArray(16)),
            declaredSize = NovaAttach.MAX_FILE_BYTES + 1, storeDir = store
        )
        check("refuse declared over-ceiling: named, not stored, nothing kept",
            oc1.has("readError") && oc1.optString("readError").contains("attachment limit") &&
                !oc1.optBoolean("stored") && !oc1.has("id") &&
                storeFileCount(store) == beforeRefusals && !storeHasPartials(store))

        val oc2 = NovaAttach.receiptFromStream(
            "sneaky.bin", "", GenStream(3_000_000),
            declaredSize = -1, storeDir = store, maxBytes = 1_000_000
        )
        check("refuse mid-stream over-ceiling (injected ceiling): named, partial removed",
            oc2.has("readError") && oc2.optString("readError").contains("attachment limit") &&
                !oc2.optBoolean("stored") &&
                storeFileCount(store) == beforeRefusals && !storeHasPartials(store))

        val sp1 = NovaAttach.receiptFromStream(
            "nofit.bin", "", GenStream(1_000_000),
            declaredSize = 1_000_000, storeDir = store, freeSpaceBytes = { 1024L }
        )
        check("refuse insufficient space (declared): real reason named, nothing kept",
            sp1.has("readError") && sp1.optString("readError").contains("free") &&
                !sp1.optBoolean("stored") &&
                storeFileCount(store) == beforeRefusals && !storeHasPartials(store))

        val sp2 = NovaAttach.receiptFromStream(
            "nofit2.bin", "", GenStream(1_000_000),
            declaredSize = -1, storeDir = store, freeSpaceBytes = { 500_000L }
        )
        check("refuse insufficient space (mid-stream budget): named, partial removed",
            sp2.has("readError") && sp2.optString("readError").contains("ran out of room") &&
                !sp2.optBoolean("stored") &&
                storeFileCount(store) == beforeRefusals && !storeHasPartials(store))

        val failProgress = mutableListOf<NovaAttach.ReceiptProgress>()
        val mf = NovaAttach.receiptFromStream(
            "broken.bin", "", GenStream(1_000_000, failAfter = 100_000),
            declaredSize = -1, storeDir = store, onProgress = { p -> failProgress.add(p) }
        )
        check("refuse mid-stream failure: named, partial removed, progress ends failed",
            mf.has("readError") && mf.optString("readError").contains("failed partway") &&
                !mf.optBoolean("stored") &&
                storeFileCount(store) == beforeRefusals && !storeHasPartials(store) &&
                failProgress.lastOrNull()?.failed == true)

        val early = NovaAttach.receiptFromStream(
            "short.bin", "", GenStream(3_000),
            declaredSize = 5_000, storeDir = store
        )
        check("refuse stream ending before its declared size: named, nothing kept",
            early.has("readError") && early.optString("readError").contains("ended at") &&
                !early.optBoolean("stored") &&
                storeFileCount(store) == beforeRefusals && !storeHasPartials(store))

        // ================= W-SEAMS-B: the progress/stall download bound =================
        // The old poll bound was a 30-minute TOTAL: a lawful slow
        // 2 GB transfer could be killed mid-progress. The bound is
        // now NovaAttach.DownloadStallTracker — no total-age limit,
        // only a no-progress window. Host-provable shape, injected
        // clock (the pollLoop wiring itself is code-verified and
        // named in work/close-seamsb.md):
        check(
            "stall bound: window constant is 10 min of NO progress; poll cadence unmoved",
            NovaAttach.DOWNLOAD_STALL_MS == 600_000L && NovaAttach.DOWNLOAD_POLL_MS == 500L
        )
        // No progress at all still fails, at the window exactly.
        val trIdle = NovaAttach.DownloadStallTracker(1_000L)
        trIdle.start(0L)
        check("stall: a fresh tracker is not stalled", !trIdle.isStalled(0L))
        trIdle.observe(0L, "RUNNING", 0L)
        check(
            "stall: no progress fails at the window (999 ms alive, 1000 ms stalled)",
            !trIdle.isStalled(999L) && trIdle.isStalled(1_000L)
        )
        // Progress resets the stall clock.
        val trProg = NovaAttach.DownloadStallTracker(1_000L)
        trProg.start(0L)
        trProg.observe(0L, "RUNNING", 0L)
        check(
            "stall: byte movement is progress and resets the clock",
            trProg.observe(500L, "RUNNING", 900L) && trProg.lastProgressAtMs == 900L &&
                !trProg.isStalled(1_899L) && trProg.isStalled(1_900L)
        )
        // A state change with no byte movement is progress too
        // (RUNNING → VERIFYING must not stall-fail a big verify).
        val trState = NovaAttach.DownloadStallTracker(1_000L)
        trState.start(0L)
        trState.observe(100L, "RUNNING", 0L)
        check(
            "stall: a state change is progress and resets the clock",
            trState.observe(100L, "VERIFYING", 900L) && !trState.isStalled(1_899L) && trState.isStalled(1_900L)
        )
        // Progressing transfers are NEVER killed for age: regular
        // progress for well over the old 30-minute total bound
        // (1,800,900 ms elapsed at a 1,000 ms stall window) never
        // reads stalled at any step.
        val trLong = NovaAttach.DownloadStallTracker(1_000L)
        trLong.start(0L)
        var longNeverStalled = true
        var longNow = 0L
        for (k in 1..2001) {
            longNow = k * 900L
            trLong.observe(k * 1_000L, "RUNNING", longNow)
            if (trLong.isStalled(longNow)) { longNeverStalled = false; break }
        }
        check(
            "stall: steady progress past the old 30-min total bound never stalls (elapsed ${longNow} ms)",
            longNeverStalled && longNow > 30L * 60 * 1000 && !trLong.isStalled(longNow)
        )
        // Identical repeat observations are NOT progress.
        val trSame2 = NovaAttach.DownloadStallTracker(1_000L)
        trSame2.observe(42L, "RUNNING", 0L)
        check(
            "stall: same bytes + same state does not reset the clock",
            !trSame2.observe(42L, "RUNNING", 500L) && trSame2.lastProgressAtMs == 0L && trSame2.isStalled(1_000L)
        )

        if (failures > 0) {
            println("ATTACH FIXTURES: $failures FAILURE(S), $skips skip(s)")
            kotlin.system.exitProcess(1)
        }
        println("ATTACH FIXTURES: ALL PASS ($skips skip(s))")
    }
}
