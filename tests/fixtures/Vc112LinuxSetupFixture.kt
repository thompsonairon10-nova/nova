package com.nova.agent

import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Random
import java.util.zip.Deflater
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Vc112LinuxSetupFixture — host proof for vc112 / Nova
 * v15.5.23, RIDER: the Linux setup fix (owner's word
 * 2026-11-20 01:31 EST: "Put the setup fix in the next
 * build"). The fix lands in NovaLinuxCore.writeEntry /
 * copyEntry (streaming extraction under a bounded
 * adaptation hold) and in NovaLinux.ensureInstalled's
 * boundary catch; this fixture pins both halves against
 * the production sources as they now stand, plus the
 * shipped payload census that proves the streaming rule
 * cannot change a shipped file's bytes.
 *
 * Root cause, in one paragraph (of record:
 * ~/workspace/nova-linux-debug/REPORT.md): her extractor
 * held every archive entry whole in memory
 * (zis.readBytes()), and the payload's entry #10,415 —
 * the JDK's lib/modules, 130,177,217 bytes — blows a
 * phone-class heap; the resulting OutOfMemoryError is an
 * Error, not an Exception, so it escaped her
 * catch (e: Exception), killed the setup thread, and
 * left no journal line, no failure state and no marker —
 * which is why she honestly reported "not set up yet"
 * and why every retry died at the same entry. The fix:
 * stream entries in chunks, hold an entry whole only at
 * or under ADAPT_HOLD_CAP (1 MiB) where the prefix-
 * adaptation path needs it whole, and catch Throwable
 * at the setup boundary so any extraction death lands
 * as a named, journaled setup failure. largeHeap is
 * explicitly NOT the fix and was not added.
 *
 * Pins:
 *  L1. Whole-entry semantics at and under the cap:
 *      synthetic zips drive NovaLinuxCore.writeEntry
 *      over entries of sizes 0, 100, 8191, 8192, 8193,
 *      ADAPT_HOLD_CAP - 1 and exactly ADAPT_HOLD_CAP, in
 *      three content classes — (a) text carrying
 *      BAKED_PREFIX: the output equals
 *      adaptText(wholeEntryBytes, herPrefix) byte-for-
 *      byte and writeEntry returns true; (b) binary (a
 *      NUL inside the first 8 KB, the baked prefix
 *      carried as bytes too): output byte-identical to
 *      the entry, returns false; (c) text without the
 *      prefix: byte-identical, returns false. (Size 0
 *      carries no prefix by construction: adaptText
 *      returns null there, and the pin follows the
 *      production contract — raw bytes, false.)
 *  L2. Over-cap streaming: an ADAPT_HOLD_CAP + 1 binary
 *      entry lands byte-identical, returns false (and
 *      an over-cap TEXT entry carrying the prefix also
 *      streams unadapted — over the cap is never
 *      adapted). THE GIANT CASE runs in a CHILD JVM:
 *      this fixture re-invokes itself in "child-giant"
 *      mode under -Xmx256m — the heap bracket the debug
 *      report's replica of the OLD whole-hold loop died
 *      in on this payload's giant — where it builds a
 *      zip holding one 140 MB seeded-random entry plus
 *      one small text entry carrying BAKED_PREFIX, runs
 *      writeEntry over both, verifies the giant's bytes
 *      by streaming digest against the generated source,
 *      verifies the small entry came back adapted,
 *      prints CHILD-OK and exits 0. The parent leg
 *      spawns it with this JVM's own classpath verbatim
 *      and asserts exit 0 + CHILD-OK.
 *  L3. Deaths propagate: a corrupt entry (compressed
 *      bytes overwritten mid-entry) and a truncated
 *      entry (the zip cut mid-entry) each make
 *      writeEntry THROW — an exception escapes, a silent
 *      return is a failure. A clean control entry
 *      extracts first, so a throw is the damage's doing,
 *      not the harness's. This is what lets the setup
 *      boundary's Throwable catch name the failure.
 *  L4. Restart-in-place determinism (the partial-state
 *      behaviour of record: a retry over the wreckage —
 *      the ~452 MB partial tree and the stale temp every
 *      existing install carries — converges, no cleanup
 *      step required): an output file pre-filled with
 *      LONGER garbage, overwritten by a shorter entry
 *      (and by an over-cap entry), byte-equals the entry
 *      exactly afterwards — overwrite truncates. Source-
 *      shape legs on NovaLinux.kt: (a) no zis.readBytes()
 *      call remains in the file's code (the grep runs
 *      over comment-stripped source — W3's doc comments
 *      naming the removed call as history stay, per the
 *      CORRECTION note at the L4(a) pin); (b) the
 *      stream+verify leg rewrites .payload-download.tmp
 *      via tmpZip.outputStream() each run (the temp
 *      restarts from byte zero); (c) the marker write
 *      (MARKER_NAME) appears after the extraction loop
 *      and before the "extracted" journal line in
 *      ensureInstalled; (d) catch (t: Throwable) occurs
 *      exactly once in the file, its index lies inside
 *      ensureInstalled, and the "extract-failed" journal
 *      write comes after it.
 *  L5. Shipped-payload census (the cap-divergence
 *      proof): stream project/assets/linux-payload.zip
 *      from the tree root; for EVERY entry whose
 *      uncompressed size > ADAPT_HOLD_CAP assert
 *      isTextContent(first 8192 bytes) == false OR the
 *      entry's full content contains no BAKED_PREFIX
 *      (streaming search with chunk overlap) — so the
 *      over-cap streams-unadapted rule can never change
 *      a shipped file's bytes: every over-cap entry is
 *      either binary by the first-8 KB rule (adaptText
 *      would have returned null anyway) or carries no
 *      prefix to rewrite. The two known giants anchor
 *      that the census really read the shipped payload:
 *      usr/lib/jvm/java-17-openjdk/lib/modules at
 *      130,177,217 bytes and usr/lib/libLLVM-21.so at
 *      133,597,776 bytes (the debug report's census),
 *      each > 100 MB.
 *  L6. No largeHeap: project/AndroidManifest.xml
 *      contains no "largeHeap" (the report: largeHeap
 *      alone is explicitly not the fix and was not
 *      added).
 *
 * Usage: Vc112LinuxSetupFixture <tmpdir> <treeRoot>
 * (the battery passes a fresh mktemp dir + the tree
 * root). The "child-giant" mode is the fixture's own
 * re-invocation for L2: Vc112LinuxSetupFixture
 * child-giant <tmpdir> — it is not a battery entry
 * point.
 */
object Vc112LinuxSetupFixture {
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

    private fun finish(section: String) {
        println("VC112-LINUX-SETUP[$section]: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    private val c = NovaLinuxCore

    /** A fixed stand-in for her real prefix (the fixture
     *  never touches her storage; adaptation is aimed
     *  here so the expected bytes are computable). */
    private const val HER_PREFIX: String = "/data/user/0/com.nova.agent/files/linux/usr"

    @JvmStatic
    fun main(args: Array<String>) {
        if (args.isNotEmpty() && args[0] == "child-giant") {
            runChildGiant(if (args.size > 1) File(args[1]) else File("/tmp"))
            return
        }
        val tmpDir = if (args.isNotEmpty()) File(args[0]) else File("/tmp")
        tmpDir.mkdirs()
        l1Section(tmpDir)
        l2Section(tmpDir)
        l3Section(tmpDir)
        l4Section(tmpDir, args)
        l5Section(args)
        l6Section(args)
        finish("all")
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
            if (File(cand, "project/src/com/nova/agent/NovaLinux.kt").isFile) return cand
        }
        return null
    }

    // ---------- synthetic content ----------

    /** ASCII text of exactly [size] bytes carrying the
     *  baked prefix (a shebang line + an export line,
     *  repeated and truncated — an earlier repetition
     *  always carries the full prefix). Size 0 is the
     *  empty entry: it carries nothing by construction. */
    private fun textWithPrefix(size: Int): ByteArray {
        if (size == 0) return ByteArray(0)
        val unit = "#!${c.BAKED_PREFIX}/bin/sh\nexport PATH=${c.BAKED_PREFIX}/bin\n"
        val sb = StringBuilder(size + unit.length)
        while (sb.length < size) sb.append(unit)
        sb.setLength(size)
        return sb.toString().toByteArray(Charsets.UTF_8)
    }

    /** Binary content of exactly [size] bytes: a NUL at
     *  offset 0 (inside the first 8 KB by construction),
     *  the baked prefix carried as bytes right after it —
     *  the binary rule must still win over the prefix. */
    private fun binaryBytes(size: Int): ByteArray {
        if (size == 0) return ByteArray(0)
        val out = ByteArray(size) { 0x42.toByte() }
        out[0] = 0
        val p = c.BAKED_PREFIX.toByteArray(Charsets.UTF_8)
        if (size > p.size + 8) System.arraycopy(p, 0, out, 8, p.size)
        return out
    }

    /** Plain ASCII text of exactly [size] bytes with no
     *  baked prefix and no NUL anywhere. */
    private fun plainText(size: Int): ByteArray {
        if (size == 0) return ByteArray(0)
        val unit = "echo hello from her linux\n"
        val sb = StringBuilder(size + unit.length)
        while (sb.length < size) sb.append(unit)
        sb.setLength(size)
        return sb.toString().toByteArray(Charsets.UTF_8)
    }

    // ---------- zip driving ----------

    private fun writeSingleEntryZip(zipFile: File, entryName: String, bytes: ByteArray) {
        ZipOutputStream(FileOutputStream(zipFile).buffered()).use { zos ->
            zos.putNextEntry(ZipEntry(entryName))
            zos.write(bytes)
            zos.closeEntry()
        }
    }

    /** Open [zipFile], step to its first entry, and drive
     *  the production writeEntry over it into [outFile].
     *  Whatever writeEntry throws propagates to the
     *  caller — L3 depends on seeing the throw. */
    private fun runWriteEntry(zipFile: File, outFile: File): Boolean {
        var result = false
        ZipInputStream(FileInputStream(zipFile).buffered()).use { zis ->
            zis.nextEntry ?: throw IllegalStateException("synthetic zip carries no entry: ${zipFile.path}")
            result = c.writeEntry(zis, outFile, HER_PREFIX)
        }
        return result
    }

    // ---------- L1. whole-entry semantics at/under the cap ----------

    private fun l1Section(tmpDir: File) {
        val dir = File(tmpDir, "l1"); dir.mkdirs()
        val cap = c.ADAPT_HOLD_CAP
        check("L1.cap-is-1mib (the adaptation hold cap of record)", cap == 1024 * 1024, cap)
        check("L1.baked-prefix-of-record", c.BAKED_PREFIX == "/data/data/com.termux/files/usr", c.BAKED_PREFIX)
        val sizes = listOf(0, 100, 8191, 8192, 8193, cap - 1, cap)
        for (size in sizes) {
            // (a) text carrying the baked prefix.
            val aBytes = textWithPrefix(size)
            val aZip = File(dir, "a-$size.zip"); writeSingleEntryZip(aZip, "usr/bin/case-a", aBytes)
            val aOut = File(dir, "a-$size.out")
            val aRet = runWriteEntry(aZip, aOut)
            val aExpected = c.adaptText(aBytes, HER_PREFIX)
            if (aExpected != null) {
                check(
                    "L1.text-prefix.size-$size (at/under the cap the output equals adaptText over the whole entry, byte-for-byte, and writeEntry returns true)",
                    aBytes.size == size && aRet && aOut.readBytes().contentEquals(aExpected),
                    "gen=${aBytes.size} ret=$aRet out=${aOut.length()}"
                )
            } else {
                check(
                    "L1.text-prefix.size-$size (size 0 carries no prefix: adaptText is null, the raw empty entry lands, writeEntry returns false)",
                    aBytes.size == size && size == 0 && !aRet && aOut.length() == 0L,
                    "gen=${aBytes.size} ret=$aRet out=${aOut.length()}"
                )
            }
            if (size > 0) {
                check(
                    "L1.text-prefix-adapts.size-$size (the synthetic text really is adaptable — the byte-equality leg above is not vacuous)",
                    aExpected != null && !aExpected.contentEquals(aBytes)
                )
            }
            // (b) binary: a NUL inside the first 8 KB.
            val bBytes = binaryBytes(size)
            val bZip = File(dir, "b-$size.zip"); writeSingleEntryZip(bZip, "usr/lib/case-b", bBytes)
            val bOut = File(dir, "b-$size.out")
            val bRet = runWriteEntry(bZip, bOut)
            check(
                "L1.binary.size-$size (binary lands byte-identical to the entry and writeEntry returns false — never rewritten, even carrying the prefix as bytes)",
                bBytes.size == size && !bRet && bOut.readBytes().contentEquals(bBytes),
                "gen=${bBytes.size} ret=$bRet out=${bOut.length()}"
            )
            // (c) text without the prefix.
            val pBytes = plainText(size)
            val pZip = File(dir, "c-$size.zip"); writeSingleEntryZip(pZip, "usr/share/case-c", pBytes)
            val pOut = File(dir, "c-$size.out")
            val pRet = runWriteEntry(pZip, pOut)
            check(
                "L1.text-plain.size-$size (text without the prefix lands byte-identical and writeEntry returns false)",
                pBytes.size == size && !pRet && pOut.readBytes().contentEquals(pBytes),
                "gen=${pBytes.size} ret=$pRet out=${pOut.length()}"
            )
        }
    }

    // ---------- L2. over-cap streaming + the giant child ----------

    private fun l2Section(tmpDir: File) {
        val dir = File(tmpDir, "l2"); dir.mkdirs()
        val cap = c.ADAPT_HOLD_CAP
        // cap + 1, binary: streams raw, byte-identical.
        val bigBin = binaryBytes(cap + 1)
        val binZip = File(dir, "cap-plus-1-bin.zip"); writeSingleEntryZip(binZip, "usr/lib/big.bin", bigBin)
        val binOut = File(dir, "cap-plus-1-bin.out")
        val binRet = runWriteEntry(binZip, binOut)
        check(
            "L2.over-cap-binary-identical (an ADAPT_HOLD_CAP + 1 binary entry lands byte-identical and writeEntry returns false)",
            !binRet && binOut.length() == (cap + 1).toLong() && binOut.readBytes().contentEquals(bigBin),
            "ret=$binRet out=${binOut.length()}"
        )
        // cap + 1, text carrying the prefix: still streams
        // unadapted — over the cap is never adapted.
        val bigText = textWithPrefix(cap + 1)
        val textZip = File(dir, "cap-plus-1-text.zip"); writeSingleEntryZip(textZip, "usr/bin/big.sh", bigText)
        val textOut = File(dir, "cap-plus-1-text.out")
        val textRet = runWriteEntry(textZip, textOut)
        check(
            "L2.over-cap-text-unadapted (an ADAPT_HOLD_CAP + 1 text entry carrying the prefix lands byte-identical to the entry — NOT adapted — and writeEntry returns false)",
            !textRet && textOut.readBytes().contentEquals(bigText) &&
                c.adaptText(bigText, HER_PREFIX) != null,
            "ret=$textRet out=${textOut.length()}"
        )
        // THE GIANT CASE, in a child JVM at -Xmx256m: the
        // heap bracket the old whole-hold loop died in.
        // The child inherits this JVM's classpath verbatim
        // (the fixture classes + the production classes +
        // the json jar the battery compiled against).
        val childDir = File(dir, "child-giant"); childDir.mkdirs()
        val logFile = File(dir, "child-giant.log")
        val javaBin = File(System.getProperty("java.home"), "bin/java").absolutePath
        val cp = System.getProperty("java.class.path") ?: ""
        val pb = ProcessBuilder(
            javaBin, "-Xmx256m", "-cp", cp,
            "com.nova.agent.Vc112LinuxSetupFixture", "child-giant", childDir.absolutePath
        )
        pb.redirectErrorStream(true)
        pb.redirectOutput(logFile)
        val exit = pb.start().waitFor()
        val log = if (logFile.isFile) logFile.readText() else ""
        check(
            "L2.giant-child-exit-0 (the 140 MB entry extracts under -Xmx256m, the bracket the old whole-hold loop died in at both 256 MB and 384 MB)",
            exit == 0, "exit=$exit log=${log.takeLast(400)}"
        )
        check(
            "L2.giant-child-ok-marker (the child verified the giant by streaming digest and the small entry adapted, and printed CHILD-OK)",
            log.contains("CHILD-OK"), log.takeLast(400)
        )
    }

    /** The L2 child: build a zip holding one 140 MB entry
     *  of seeded-random bytes plus one small text entry
     *  carrying BAKED_PREFIX, run the production
     *  writeEntry over both, verify the giant's bytes by
     *  streaming digest against the generated source and
     *  the small entry against adaptText, print CHILD-OK
     *  and exit 0. Generation is streamed in 1 MB buffers
     *  from one seeded Random and the zip is written with
     *  NO_COMPRESSION, so the child stays cheap inside
     *  its 256 MB heap and the suite's 180 s bound; the
     *  giant itself is never held whole, on either side
     *  of the zip — that is the point of the leg. */
    private fun runChildGiant(dir: File) {
        try {
            dir.mkdirs()
            val giantSize = 140L * 1024 * 1024
            val zipFile = File(dir, "giant.zip")
            val genDigest = MessageDigest.getInstance("SHA-256")
            val smallBytes = "#!${c.BAKED_PREFIX}/bin/sh\necho nova-small-entry\n".toByteArray(Charsets.UTF_8)
            ZipOutputStream(FileOutputStream(zipFile).buffered()).use { zos ->
                zos.setLevel(Deflater.NO_COMPRESSION)
                zos.putNextEntry(ZipEntry("usr/lib/giant.bin"))
                val rnd = Random(20261120L)
                val buf = ByteArray(1024 * 1024)
                var remaining = giantSize
                while (remaining > 0) {
                    val n = minOf(buf.size.toLong(), remaining).toInt()
                    if (n == buf.size) {
                        rnd.nextBytes(buf)
                        genDigest.update(buf)
                        zos.write(buf)
                    } else {
                        val tailBytes = ByteArray(n)
                        rnd.nextBytes(tailBytes)
                        genDigest.update(tailBytes)
                        zos.write(tailBytes)
                    }
                    remaining -= n
                }
                zos.closeEntry()
                zos.putNextEntry(ZipEntry("usr/bin/small.sh"))
                zos.write(smallBytes)
                zos.closeEntry()
            }
            val genSha = genDigest.digest().joinToString("") { "%02x".format(it) }
            val giantOut = File(dir, "giant.out")
            val smallOut = File(dir, "small.out")
            var giantRet: Boolean? = null
            var smallRet: Boolean? = null
            ZipInputStream(FileInputStream(zipFile).buffered()).use { zis ->
                val e1 = zis.nextEntry
                if (e1 == null || e1.name != "usr/lib/giant.bin") {
                    println("CHILD-FAIL first entry is ${e1?.name}, expected usr/lib/giant.bin")
                    kotlin.system.exitProcess(1)
                }
                giantRet = c.writeEntry(zis, giantOut, HER_PREFIX)
                val e2 = zis.nextEntry
                if (e2 == null || e2.name != "usr/bin/small.sh") {
                    println("CHILD-FAIL second entry is ${e2?.name}, expected usr/bin/small.sh")
                    kotlin.system.exitProcess(1)
                }
                smallRet = c.writeEntry(zis, smallOut, HER_PREFIX)
            }
            val outDigest = MessageDigest.getInstance("SHA-256")
            FileInputStream(giantOut).buffered().use { input ->
                val b = ByteArray(256 * 1024)
                while (true) {
                    val n = input.read(b)
                    if (n < 0) break
                    outDigest.update(b, 0, n)
                }
            }
            val outSha = outDigest.digest().joinToString("") { "%02x".format(it) }
            val smallExpected = c.adaptText(smallBytes, HER_PREFIX)
            val ok = giantRet == false &&
                giantOut.length() == giantSize && outSha == genSha &&
                smallRet == true && smallExpected != null &&
                smallOut.readBytes().contentEquals(smallExpected)
            if (ok) {
                println("CHILD-OK")
            } else {
                println(
                    "CHILD-FAIL giantRet=$giantRet giantLen=${giantOut.length()} shaMatch=${outSha == genSha} " +
                        "smallRet=$smallRet smallAdapted=${smallExpected != null}"
                )
                kotlin.system.exitProcess(1)
            }
        } catch (t: Throwable) {
            println("CHILD-FAIL threw ${t.javaClass.name}: ${t.message ?: "no message given"}")
            kotlin.system.exitProcess(1)
        }
    }

    // ---------- L3. deaths propagate ----------

    private fun throwsOnWriteEntry(zipFile: File, outFile: File): Boolean {
        return try {
            runWriteEntry(zipFile, outFile)
            false
        } catch (t: Throwable) {
            true
        }
    }

    private fun l3Section(tmpDir: File) {
        val dir = File(tmpDir, "l3"); dir.mkdirs()
        val data = ByteArray(200_000)
        Random(112L).nextBytes(data)
        val goodZip = File(dir, "good.zip"); writeSingleEntryZip(goodZip, "usr/bin/victim", data)
        val goodOut = File(dir, "good.out")
        val goodRet = runWriteEntry(goodZip, goodOut)
        check(
            "L3.control-clean-entry-extracts (the undamaged zip extracts byte-identical first — a throw below is the damage's doing, not the harness's)",
            goodOut.readBytes().contentEquals(data), "ret=$goodRet out=${goodOut.length()}"
        )
        val raw = goodZip.readBytes()
        // Corrupt: overwrite 512 bytes in the middle of the
        // entry's compressed bytes.
        val corrupt = raw.copyOf()
        val mid = corrupt.size / 2
        for (i in mid until minOf(mid + 512, corrupt.size)) corrupt[i] = 0xFF.toByte()
        val corruptZip = File(dir, "corrupt.zip"); corruptZip.writeBytes(corrupt)
        check(
            "L3.corrupt-entry-throws (writeEntry lets the death escape — a silent return here would starve the setup boundary's Throwable catch of its failure)",
            throwsOnWriteEntry(corruptZip, File(dir, "corrupt.out"))
        )
        // Truncated: the zip file cut mid-entry.
        val truncZip = File(dir, "truncated.zip")
        truncZip.writeBytes(raw.copyOf((raw.size * 0.6).toInt()))
        check(
            "L3.truncated-entry-throws (a zip cut mid-entry makes writeEntry throw, never silently land a short file)",
            throwsOnWriteEntry(truncZip, File(dir, "truncated.out"))
        )
    }

    // ---------- L4. restart-in-place determinism + source shape ----------

    /** Strip Kotlin comments from [src] — // line
     *  comments and /* */ block comments (nested, as
     *  Kotlin allows) — leaving code, string literals
     *  (including """ raw strings) and char literals
     *  intact. Comment text is replaced by spaces
     *  (newlines kept) so positions roughly hold. Used
     *  by the L4(a) leg so its grep runs over code only:
     *  a removed call NAMED in a doc comment as history
     *  must not read as a call still standing. */
    private fun stripKotlinComments(src: String): String {
        val out = StringBuilder(src.length)
        var i = 0
        var blockDepth = 0
        var inLineComment = false
        while (i < src.length) {
            val ch = src[i]
            val next = if (i + 1 < src.length) src[i + 1] else ' '
            when {
                inLineComment -> {
                    if (ch == '\n') { inLineComment = false; out.append(ch) } else out.append(' ')
                    i++
                }
                blockDepth > 0 -> {
                    if (ch == '/' && next == '*') { blockDepth++; out.append("  "); i += 2 }
                    else if (ch == '*' && next == '/') { blockDepth--; out.append("  "); i += 2 }
                    else { out.append(if (ch == '\n') '\n' else ' '); i++ }
                }
                ch == '/' && next == '/' -> { inLineComment = true; out.append("  "); i += 2 }
                ch == '/' && next == '*' -> { blockDepth = 1; out.append("  "); i += 2 }
                ch == '"' && src.startsWith("\"\"\"", i) -> {
                    val end = src.indexOf("\"\"\"", i + 3)
                    val stop = if (end < 0) src.length else end + 3
                    out.append(src, i, stop); i = stop
                }
                ch == '"' -> {
                    out.append(ch); i++
                    while (i < src.length) {
                        val c = src[i]; out.append(c); i++
                        if (c == '\\' && i < src.length) { out.append(src[i]); i++ }
                        else if (c == '"' || c == '\n') break
                    }
                }
                ch == '\'' -> {
                    out.append(ch); i++
                    while (i < src.length) {
                        val c = src[i]; out.append(c); i++
                        if (c == '\\' && i < src.length) { out.append(src[i]); i++ }
                        else if (c == '\'' || c == '\n') break
                    }
                }
                else -> { out.append(ch); i++ }
            }
        }
        return out.toString()
    }

    private fun l4Section(tmpDir: File, args: Array<String>) {
        val dir = File(tmpDir, "l4"); dir.mkdirs()
        // Behavioural: a retry over a partial tree
        // converges — the pre-existing file is longer
        // garbage, the entry overwrites it exactly.
        val small = plainText(100)
        val smallZip = File(dir, "small.zip"); writeSingleEntryZip(smallZip, "usr/bin/x", small)
        val smallOut = File(dir, "small.out")
        smallOut.writeBytes(ByteArray(5000) { 0x47.toByte() })
        val smallRet = runWriteEntry(smallZip, smallOut)
        check(
            "L4.retry-overwrites-shorter-in-place (a 5,000-byte garbage file overwritten by a 100-byte entry byte-equals the entry exactly — overwrite truncates, no stale tail survives a retry)",
            !smallRet && smallOut.readBytes().contentEquals(small),
            "ret=$smallRet len=${smallOut.length()}"
        )
        val cap = c.ADAPT_HOLD_CAP
        val big = binaryBytes(cap + 1)
        val bigZip = File(dir, "big.zip"); writeSingleEntryZip(bigZip, "usr/lib/y", big)
        val bigOut = File(dir, "big.out")
        bigOut.writeBytes(ByteArray(cap + 5000) { 0x47.toByte() })
        val bigRet = runWriteEntry(bigZip, bigOut)
        check(
            "L4.retry-overwrites-over-cap-in-place (the streaming path truncates too: a cap + 5,000 garbage file overwritten by a cap + 1 entry byte-equals the entry exactly)",
            !bigRet && bigOut.length() == (cap + 1).toLong() && bigOut.readBytes().contentEquals(big),
            "ret=$bigRet len=${bigOut.length()}"
        )
        // Source-shape legs on the shipped NovaLinux.kt.
        val root = treeRoot(args)
        if (root == null) {
            println("SKIP L4 source legs: production source tree not readable from the harness host")
            return
        }
        val src = File(root, "project/src/com/nova/agent/NovaLinux.kt").readText()
        check(
            // CORRECTION (vc112, pre-freeze): authority —
            // the vc112 charter + the owner's 2026-11-19
            // 23:26 EST folded-at-rest amendment and the
            // vc112 design Q2 / resting-state sections
            // (the charter under which W3's fix landed).
            // The pin grepped NovaLinux.kt raw text for
            // "zis.readBytes()" and failed because W3's
            // new doc comments legitimately NAME the old
            // call as history ("the old extraction held
            // every entry whole via `zis.readBytes()`") —
            // those comments are the root-cause record and
            // stay. The pin's intent is that no such CALL
            // remains in code, so the grep now runs over
            // the source with Kotlin comments stripped
            // (/* */ blocks and // line comments): the
            // check runs over code only, at full strength.
            "L4.source-no-zis-readbytes (the whole-entry hold of record is gone — no zis.readBytes() call remains in NovaLinux.kt's code; comments stripped before the grep, doc comments naming the removed call as history do not count)",
            !stripKotlinComments(src).contains("zis.readBytes()")
        )
        val tmpValIdx = src.indexOf("File(root, \".payload-download.tmp\")")
        val tmpStreamIdx = src.indexOf("tmpZip.outputStream()")
        check(
            "L4.source-temp-rewritten-via-outputstream (the stream+verify leg rewrites .payload-download.tmp via tmpZip.outputStream() each run — the temp restarts from byte zero on a retry, never appends)",
            tmpValIdx >= 0 && tmpStreamIdx > tmpValIdx,
            "val=$tmpValIdx stream=$tmpStreamIdx"
        )
        val ensureIdx = src.indexOf("fun ensureInstalled")
        val chmodIdx = src.indexOf("private fun chmodTree")
        val zipIdx = src.indexOf("ZipInputStream(tmpZip.inputStream()")
        val markerIdx = src.indexOf("File(root, NovaLinuxCore.MARKER_NAME).writeText(")
        val extractedIdx = src.indexOf("\"extracted\"")
        check(
            "L4.source-marker-after-loop-before-extracted-journal (inside ensureInstalled, the marker write lands after the extraction loop and before the \"extracted\" journal line — a half-extraction never reads as installed)",
            ensureIdx >= 0 && zipIdx > ensureIdx && markerIdx > zipIdx && extractedIdx > markerIdx &&
                (chmodIdx < 0 || extractedIdx < chmodIdx),
            "ensure=$ensureIdx zip=$zipIdx marker=$markerIdx extracted=$extractedIdx chmod=$chmodIdx"
        )
        val catchCount = src.split("catch (t: Throwable)").size - 1
        val catchIdx = src.indexOf("catch (t: Throwable)")
        val srcLegIdx = src.indexOf("fun ensureSourceInstalled")
        val catch2Idx = if (srcLegIdx >= 0) src.indexOf("catch (t: Throwable)", srcLegIdx) else -1
        val idxLegIdx = src.indexOf("fun ensureIndexesInstalled")
        val catch3Idx = if (idxLegIdx >= 0) src.indexOf("catch (t: Throwable)", idxLegIdx) else -1
        val hubLegIdx = src.indexOf("fun ensureCliHubInstalled")
        val catch4Idx = if (hubLegIdx >= 0) src.indexOf("catch (t: Throwable)", hubLegIdx) else -1
        val snagaLegIdx = src.indexOf("fun ensureSnagaInstalled")
        val catch5Idx = if (snagaLegIdx >= 0) src.indexOf("catch (t: Throwable)", snagaLegIdx) else -1
        val gateLegIdx = src.indexOf("fun ensureGateToolInstalled")
        val catch6Idx = if (gateLegIdx >= 0) src.indexOf("catch (t: Throwable)", gateLegIdx) else -1
        val kbLegIdx = src.indexOf("fun ensureKbInstalled")
        val catch7Idx = if (kbLegIdx >= 0) src.indexOf("catch (t: Throwable)", kbLegIdx) else -1
        val failedIdx = src.indexOf("\"extract-failed\"")
        // vc125 GATE CORRECTION, pre-freeze (gate-expectation fence;
        // sign-off recorded in FENCE-RECORD-VC125.md): vc112's L4(d)
        // pinned the Throwable catch at exactly one in NovaLinux.kt
        // because ensureInstalled was the file's only boundary. vc125
        // charters a second boundary — the source leg,
        // ensureSourceInstalled, whose failure must never fail setup
        // (design §1.3) — catching Throwable in the same house idiom.
        // The invariant the pin guards (no stray Throwable catch in
        // the file) is kept in the stronger per-function form: the
        // count is exactly 2, one inside each named boundary.
        // vc137 GATE CORRECTION, pre-freeze (gate-expectation fence;
        // the vc137 charter is the sign-off, recorded in
        // FREEZE-REPORT.md): vc137 charters a third boundary in the
        // same file — the indexes leg, ensureIndexesInstalled,
        // whose failure must never fail setup either (its design
        // §2 fail-soft law) — catching Throwable in the same house
        // idiom. The invariant is kept in the same per-function
        // form: the count is exactly 3, one inside each named
        // boundary.
        // BUILD 61 GATE CORRECTION, pre-freeze (gate-expectation
        // fence; the build-61 charter is the sign-off, recorded in
        // FREEZE-REPORT.md): build 61 charters a fourth boundary in
        // the same file — the CLI-Hub leg, ensureCliHubInstalled,
        // whose failure must never fail setup either (the design's
        // fail-soft law for the fourth leg) — catching Throwable in
        // the same house idiom. The invariant is kept in the same
        // per-function form: the count is exactly 4, one inside
        // each named boundary.
        // BUILD 64 GATE CORRECTION, pre-freeze (gate-expectation
        // fence; the parent's sign-off is recorded in
        // reports/63-snaga/FREEZE-REPORT.md, landing at this
        // freeze's battery registration): build 63 chartered a
        // fifth boundary in the same file — the Snaga leg,
        // ensureSnagaInstalled, whose failure must never fail
        // setup either (the fifth leg's fail-soft law) — catching
        // Throwable in the same house idiom; the build-63 lane
        // missed the 4→5 re-pin and its battery carried the stale
        // count as a classified red. The invariant is kept in the
        // same per-function form: the count is exactly 5, one
        // inside each named boundary.
        // BUILD 65 GATE CORRECTION, pre-freeze (gate-expectation
        // fence; parent sign-off 2026-11-23, recorded in the
        // freeze packet): build 65 charters two more boundaries
        // in the same file — the gate leg, ensureGateToolInstalled
        // (§4), and the KB leg, ensureKbInstalled (vc136), each
        // fail-soft in the same house idiom. The count is
        // re-derived on the merged tree: exactly 7, one inside
        // each named boundary.
        check(
            "L4.source-throwable-catches-at-the-seven-named-boundaries (catch (t: Throwable) occurs exactly seven times in the file: once inside ensureInstalled, once inside ensureSourceInstalled, vc125's source leg, once inside ensureIndexesInstalled, vc137's indexes leg, once inside ensureCliHubInstalled, build 61's CLI-Hub leg, once inside ensureSnagaInstalled, build 63's Snaga leg, once inside ensureGateToolInstalled, build 65's gate leg, and once inside ensureKbInstalled, vc136's KB leg — each the boundary catch of its own leg, and no other Throwable catch exists in NovaLinux.kt)",
            catchCount == 7 && catchIdx > ensureIdx && (chmodIdx < 0 || catchIdx < chmodIdx) &&
                srcLegIdx >= 0 && catch2Idx > srcLegIdx &&
                idxLegIdx >= 0 && catch3Idx > idxLegIdx &&
                hubLegIdx >= 0 && catch4Idx > hubLegIdx &&
                snagaLegIdx >= 0 && catch5Idx > snagaLegIdx &&
                gateLegIdx >= 0 && catch6Idx > gateLegIdx &&
                kbLegIdx >= 0 && catch7Idx > kbLegIdx,
            "count=$catchCount catch=$catchIdx ensure=$ensureIdx chmod=$chmodIdx srcLeg=$srcLegIdx catch2=$catch2Idx idxLeg=$idxLegIdx catch3=$catch3Idx hubLeg=$hubLegIdx catch4=$catch4Idx snagaLeg=$snagaLegIdx catch5=$catch5Idx gateLeg=$gateLegIdx catch6=$catch6Idx kbLeg=$kbLegIdx catch7=$catch7Idx"
        )
        check(
            "L4.source-extract-failed-journal-after-catch (the \"extract-failed\" journal write comes after the Throwable catch, inside the same boundary — an Error death is journaled, never silent)",
            failedIdx > catchIdx && (chmodIdx < 0 || failedIdx < chmodIdx),
            "catch=$catchIdx failed=$failedIdx chmod=$chmodIdx"
        )
    }

    // ---------- L5. shipped-payload census (the cap-divergence proof) ----------

    private fun indexOfBytes(hay: ByteArray, needle: ByteArray): Int {
        if (needle.isEmpty() || hay.size < needle.size) return -1
        outer@ for (i in 0..hay.size - needle.size) {
            if (hay[i] != needle[0]) continue
            for (j in 1 until needle.size) {
                if (hay[i + j] != needle[j]) continue@outer
            }
            return i
        }
        return -1
    }

    private fun l5Section(args: Array<String>) {
        val root = treeRoot(args)
        if (root == null) {
            println("SKIP L5 payload census: production source tree not readable from the harness host")
            return
        }
        val zipFile = File(root, "project/assets/linux-payload.zip")
        check("L5.payload-asset-exists", zipFile.isFile, zipFile.path)
        if (!zipFile.isFile) return
        val cap = c.ADAPT_HOLD_CAP
        val prefixBytes = c.BAKED_PREFIX.toByteArray(Charsets.US_ASCII)
        var overCap = 0
        var modulesSize = -1L
        var llvmSize = -1L
        ZipFile(zipFile).use { zip ->
            val entries = zip.entries()
            while (entries.hasMoreElements()) {
                val e = entries.nextElement()
                if (e.isDirectory) continue
                if (e.name == "usr/lib/jvm/java-17-openjdk/lib/modules") modulesSize = e.size
                if (e.name == "usr/lib/libLLVM-21.so") llvmSize = e.size
                if (e.size <= cap) continue
                overCap++
                // Stream this entry once: capture its first
                // 8,192 bytes for the text test and run the
                // prefix search over its full content with
                // chunk overlap, so a prefix straddling a
                // chunk boundary cannot hide.
                var isText = false
                var hasPrefix = false
                zip.getInputStream(e).use { input ->
                    val chunk = ByteArray(64 * 1024)
                    val head = ByteArrayOutputStream()
                    var tail = ByteArray(0)
                    while (true) {
                        val n = input.read(chunk)
                        if (n < 0) break
                        if (head.size() < 8192) {
                            head.write(chunk, 0, minOf(n, 8192 - head.size()))
                        }
                        if (!hasPrefix) {
                            val joined = tail + chunk.copyOf(n)
                            if (indexOfBytes(joined, prefixBytes) >= 0) {
                                hasPrefix = true
                            } else if (joined.size >= prefixBytes.size - 1) {
                                tail = joined.copyOfRange(joined.size - (prefixBytes.size - 1), joined.size)
                            } else {
                                tail = joined
                            }
                        }
                    }
                    isText = c.isTextContent(head.toByteArray())
                }
                check(
                    "L5.over-cap-entry-safe[${e.name}] (an entry over the cap streams unadapted, so it must be binary by the first-8 KB rule or carry no baked prefix — otherwise the cap would change its shipped bytes)",
                    !isText || !hasPrefix,
                    "size=${e.size} isText=$isText hasPrefix=$hasPrefix"
                )
            }
        }
        check(
            "L5.giant-modules-present-census-size (usr/lib/jvm/java-17-openjdk/lib/modules is in the shipped payload at its census size — the entry the old loop died on)",
            modulesSize == 130_177_217L && modulesSize > 100_000_000L, "size=$modulesSize"
        )
        check(
            "L5.giant-libllvm-present-census-size (usr/lib/libLLVM-21.so is in the shipped payload at its census size)",
            llvmSize == 133_597_776L && llvmSize > 100_000_000L, "size=$llvmSize"
        )
        check(
            "L5.over-cap-entries-examined (the census really walked the over-cap set — the report counts seven entries over 32 MB alone, all of them over this cap)",
            overCap >= 9, "overCap=$overCap"
        )
    }

    // ---------- L6. no largeHeap ----------

    private fun l6Section(args: Array<String>) {
        val root = treeRoot(args)
        if (root == null) {
            println("SKIP L6 manifest leg: production source tree not readable from the harness host")
            return
        }
        val manifest = File(root, "project/AndroidManifest.xml")
        check("L6.manifest-exists", manifest.isFile, manifest.path)
        if (!manifest.isFile) return
        check(
            "L6.no-largeheap (the manifest carries no largeHeap — it is explicitly not the fix: it narrows the crash window without closing it and does nothing for the silent-death mode)",
            !manifest.readText().contains("largeHeap")
        )
    }
}
