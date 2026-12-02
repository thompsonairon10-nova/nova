package com.nova.agent

import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest

/**
 * AttachFixFixture — host proof for the attach-fix lane
 * (2026-11-26, Episode 44; the owner's words on build 79):
 *
 *  1. "Change the upload storage 900mb" — the per-file picker
 *     ceiling IS 943_718_400 bytes, its name IS "900 MB", and a
 *     file declared over it is refused BY NAME at the new
 *     figure, claiming no store and leaving nothing behind.
 *  2. "And it can upload everything you cam think of" — the
 *     carry road for kinds Nova has no reader for, proven at
 *     the receipt core: a ~70 MB unknown binary (over the
 *     in-memory read limit, so it rides the stored /
 *     read-in-parts road) is stored byte-exact (streaming
 *     hash both ways), carries NO base64 and NO readError,
 *     and its record is honest (a storedNote naming that no
 *     text was extracted); an audio record carries the same
 *     way; and combine() — the shape the turn consumes —
 *     keeps the unknown record in `files` with its store id
 *     and names it in the turn text by its stored note.
 *  3. "when i attached pics I looks like that it should show
 *     the pic" — a picker-shaped image receipt carries every
 *     input the thread picture road reads (store id + image
 *     MIME + stored copy), and source pins over
 *     NovaMainActivity prove the face wiring the host cannot
 *     run: HIS messages' branch routes image records through
 *     imageAttachmentView with the chip fallback (on vc171
 *     that branch rendered the chip unconditionally — the
 *     root cause), and a failed decode is recorded so the
 *     fallback chip can say so honestly.
 *  4. "I cant delete the attachment out the chat bar" +
 *     "It needs to show exactly what I uploading" — source
 *     pins: the un-attach door (clearStagedAttachment, wired
 *     from the chip and the ✕), the generation guard that
 *     keeps a removed stage retired, and the staging preview
 *     (the staged picture decoded into the composer row).
 *  5. The attach menu names the limit, built from the
 *     constants (source pin).
 *
 * The face itself (views, bitmap decode, the composer's
 * rendering) is Android-only: the host pins its source shape
 * and proves the receipt core it stands on. The on-device
 * legs — tap ✕ and the stage clears, the staged thumbnail,
 * his sent picture standing as the picture — are DEVICE
 * GATES for the owner's phone report, not claimed here.
 *
 * Usage: AttachFixFixture <tempdir> [treeRoot]
 */
object AttachFixFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            println("FAIL $name")
            failures++
        }
    }

    private fun shaOfFile(f: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        FileInputStream(f).use { input ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buf)
                if (n < 0) break
                md.update(buf, 0, n)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        val store = File(dir, "attachments")
        store.mkdirs()
        val root = if (args.size > 1) File(args[1]) else File(".")

        // ---------- (1) the 900 MB ceiling ----------
        check(
            "ceiling: MAX_FILE_BYTES is 900 MB (943_718_400)",
            NovaAttach.MAX_FILE_BYTES == 943_718_400L
        )
        val attachSrc = File(root, "project/src/com/nova/agent/NovaAttach.kt").readText()
        check(
            "ceiling: the limit's name is built from the constant (maxFileLabel, whole-MB form)",
            attachSrc.contains("fun maxFileLabel(): String = limitLabel(MAX_FILE_BYTES)") &&
                attachSrc.contains("const val MAX_FILE_BYTES: Long = 943_718_400L")
        )
        val over = NovaAttach.receiptFromStream(
            "huge.iso", "application/octet-stream",
            FileInputStream(File(dir, "seed").apply { writeBytes(byteArrayOf(1, 2, 3)) }),
            declaredSize = NovaAttach.MAX_FILE_BYTES + 1, storeDir = store
        )
        check(
            "over-cap: refused BY NAME at 900 MB, not stored, nothing kept",
            over.has("readError") &&
                over.optString("readError").contains("900 MB") &&
                over.optString("readError").contains("attachment limit") &&
                !over.optBoolean("stored") &&
                (store.listFiles()?.isEmpty() == true)
        )

        // ---------- (2) every kind carries ----------
        // A ~70 MB unknown binary: over IN_MEMORY_READ_LIMIT,
        // so the stored / read-in-parts road is the one proven.
        val bigSize = 70L * 1024 * 1024 + 12345
        val seedBig = File(dir, "seed-big.bin")
        FileOutputStream(seedBig).use { out ->
            val buf = ByteArray(64 * 1024)
            var produced = 0L
            while (produced < bigSize) {
                val n = minOf(buf.size.toLong(), bigSize - produced)
                for (i in 0 until n.toInt()) buf[i] = (((produced + i) * 31 + 7) % 251).toByte()
                out.write(buf, 0, n.toInt())
                produced += n
            }
        }
        val bigSha = shaOfFile(seedBig)
        val big = FileInputStream(seedBig).use { input ->
            NovaAttach.receiptFromStream("vault-backup.bin", "", input, bigSize, store)
        }
        check(
            "unknown binary ~70 MB: received and stored, no refusal for its kind",
            big.optBoolean("stored") && big.has("id") && !big.has("readError")
        )
        check(
            "unknown binary ~70 MB: kind is file, size true, hash byte-exact both ways",
            big.optString("kind") == "file" && big.optLong("size") == bigSize &&
                big.optString("sha256") == bigSha &&
                NovaAttach.storedSha256(big.optString("id"), store) == bigSha
        )
        check(
            "unknown binary ~70 MB: no base64 materialised; the record is honest (storedNote, no extracted text)",
            !big.has("base64") && !big.has("text") &&
                big.optString("storedNote").contains("no text was extracted")
        )
        val range = NovaAttach.readStoredRange(big.optString("id"), 70L * 1024 * 1024, 12345, store)
        val tail = ByteArray(12345)
        FileInputStream(seedBig).use { input ->
            input.skip(70L * 1024 * 1024)
            var read = 0
            while (read < tail.size) {
                val n = input.read(tail, read, tail.size - read)
                if (n < 0) break
                read += n
            }
        }
        check(
            "unknown binary ~70 MB: read back in parts past the in-memory limit, byte-exact",
            range != null && range.contentEquals(tail) &&
                NovaAttach.readStoredBytes(big.optString("id"), store) == null
        )

        val mp3Bytes = ByteArray(4096) { i -> if (i < 3) byteArrayOf(0x49, 0x44, 0x33)[i] else ((i * 17) % 253).toByte() }
        val mp3 = NovaAttach.receiptFromBytes("voice-note.mp3", "audio/mpeg", mp3Bytes, store)
        check(
            "audio: carried as the file itself — stored, kind audio, no refusal, honest storedNote",
            mp3.optBoolean("stored") && mp3.optString("kind") == "audio" && !mp3.has("readError") &&
                mp3.optString("storedNote").contains("no text was extracted") &&
                NovaAttach.readStoredBytes(mp3.optString("id"), store)?.contentEquals(mp3Bytes) == true
        )

        val noteBytes = "meeting notes\nsecond line\n".toByteArray(Charsets.UTF_8)
        val note = NovaAttach.receiptFromBytes("notes.txt", "text/plain", noteBytes, store)
        val combined = NovaAttach.combine(listOf(note, mp3))
        val files = combined.optJSONArray("files")
        var mp3Carried: JSONObject? = null
        if (files != null) {
            for (i in 0 until files.length()) {
                val f = files.optJSONObject(i) ?: continue
                if (f.optString("name") == "voice-note.mp3") mp3Carried = f
            }
        }
        check(
            "combine: the unknown-kind record rides the turn's attachment object with its store id",
            combined.optInt("count") == 2 && mp3Carried != null &&
                mp3Carried.optString("id") == mp3.optString("id")
        )
        check(
            "combine: the turn text names the unknown file by its stored note — never as read",
            combined.optString("text").contains("voice-note.mp3") &&
                combined.optString("text").contains("no text was extracted")
        )

        // ---------- (3) a picture receipt carries the picture road's inputs ----------
        val pngBytes = java.util.Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg=="
        )
        val png = NovaAttach.receiptFromBytes("Screenshot_20261126_184555.png", "image/png", pngBytes, store)
        check(
            "image receipt: image MIME + kind, stored under the id the picture road reads",
            png.optString("mime") == "image/png" && png.optString("kind") == "image" &&
                png.optBoolean("stored") && png.optString("id").isNotEmpty() &&
                NovaAttach.readStoredBytes(png.optString("id"), store)?.contentEquals(pngBytes) == true
        )
        check(
            "imageRecordsOf: the sent-picture record is an image record of its own message shape",
            NovaAttach.imageRecordsOf(png).size == 1 &&
                NovaAttach.imageRecordsOf(combined).isEmpty()
        )

        // ---------- (4)+(5) face source pins ----------
        val mainSrc = File(root, "project/src/com/nova/agent/NovaMainActivity.kt").readText()
        check(
            "face: the un-attach door exists and both the chip and the ✕ call it",
            mainSrc.contains("fun clearStagedAttachment") &&
                mainSrc.contains("attachChip.setOnClickListener { clearStagedAttachment") &&
                mainSrc.contains("attachRemove.setOnClickListener { clearStagedAttachment")
        )
        check(
            "face: clearing retires the stage whole (attachment, refused, loading, row) and bumps the generation",
            mainSrc.contains("attachStageGen++") &&
                mainSrc.contains("pendingRefused = null") &&
                mainSrc.contains("attachRow.visibility = View.GONE")
        )
        check(
            "face: staging is generation-guarded — a load finishing on a retired stage stages nothing",
            mainSrc.contains("private fun stageAttachment(combined: JSONObject?, summary: String, gen: Int)") &&
                mainSrc.contains("if (gen != attachStageGen) return")
        )
        check(
            "face: the staging row shows the upload itself — the staged picture decoded into the composer",
            mainSrc.contains("NovaAttach.imageRecordsOf(combined).firstOrNull()") &&
                mainSrc.contains("decodeThreadImage(picRec)") &&
                mainSrc.contains("attachThumb.setImageBitmap(bmp)")
        )
        check(
            "face: HIS messages route image records through the picture view (single + files), chip as fallback",
            mainSrc.contains("imageAttachmentView(f)") &&
                mainSrc.split("imageAttachmentView(").size - 1 >= 4
        )
        check(
            "face: a failed decode is recorded and the fallback chip gains the honest line, both branches",
            mainSrc.contains("threadImageFailed.add(key)") &&
                mainSrc.contains("fun addUndecodableNote") &&
                mainSrc.split("addUndecodableNote(wrap,").size - 1 >= 3 &&
                mainSrc.contains("This picture couldn't be opened on this phone")
        )
        val menuStart = mainSrc.indexOf("private fun showAttachMenu()")
        val menuEnd = mainSrc.indexOf("dlg.show()", menuStart)
        check(
            "face: the attach menu names the limit, built from the constants",
            menuStart >= 0 && menuEnd > menuStart &&
                mainSrc.substring(menuStart, menuEnd).contains("NovaAttach.maxFileLabel()") &&
                mainSrc.substring(menuStart, menuEnd).contains("NovaAttach.MAX_FILES")
        )
        check(
            "face: send still sends once, through the same door, clearing the stage silently",
            mainSrc.contains("NovaChat.sendUser(") &&
                mainSrc.contains("clearStagedAttachment(announce = false)")
        )

        if (failures > 0) {
            println("ATTACH-FIX FIXTURE: $failures FAILURE(S)")
            kotlin.system.exitProcess(1)
        }
        println("ATTACH-FIX FIXTURE: ALL PASS")
    }
}
