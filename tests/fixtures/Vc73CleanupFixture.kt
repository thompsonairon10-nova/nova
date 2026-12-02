package com.nova.agent

import java.io.File

/**
 * Vc73CleanupFixture — host proof for NovaEbCleanup's pure
 * census+delete core (vc73 Track 1, item 5). Exercises the
 * production functions against a temp directory tree:
 * nested files are censused by exact byte total, the tree is
 * deleted recursively, a symlink inside the tree is removed
 * as a link WITHOUT its outside target being touched, a
 * missing root censuses as 0, and a second runOnce is a
 * no-op behind the one-time marker.
 *
 * Pure java.io logic only — no Android dependencies, so it
 * runs on the host JVM exactly like the other fixtures.
 */
object Vc73CleanupFixture {
    private var pass = 0
    private var fail = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            pass++
            println("PASS vc73-cleanup: $name")
        } else {
            fail++
            println("FAIL vc73-cleanup: $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val base = File(args.getOrNull(0) ?: "/tmp")
        val work = File(base, "vc73-cleanup-fixture-${System.nanoTime()}")
        work.mkdirs()
        try {
            // An outside file a planted link will point at:
            // the cleanup must never reach it.
            val outside = File(work, "outside.txt")
            outside.writeBytes(ByteArray(777) { 1 })

            // The EB-shaped tree: filesDir/emergency-build with
            // nested toolchain/state/projects content.
            val filesDir = File(work, "files")
            val eb = File(filesDir, NovaEbCleanup.EB_ROOT_NAME)
            File(eb, "toolchain/jdk/bin").mkdirs()
            File(eb, "toolchain/native").mkdirs()
            File(eb, "state").mkdirs()
            File(eb, "keys").mkdirs()
            File(eb, "toolchain/jdk/bin/java").writeBytes(ByteArray(1000) { 2 })
            File(eb, "toolchain/native/aapt2").writeBytes(ByteArray(2500) { 3 })
            File(eb, "state/java-mode-vc72.txt").writeText("jnijvm")
            File(eb, "keys/emergency.p12").writeBytes(ByteArray(64) { 4 })
            val linkMade = try {
                java.nio.file.Files.createSymbolicLink(
                    File(eb, "toolchain/evil-link").toPath(), outside.toPath()
                )
                true
            } catch (e: Exception) {
                false
            }

            val javaModeBytes = File(eb, "state/java-mode-vc72.txt").length()
            val expected = 1000L + 2500L + javaModeBytes + 64L +
                (if (linkMade) File(eb, "toolchain/evil-link").length() else 0L)

            val census = NovaEbCleanup.censusBytes(eb)
            check("census matches exact byte total ($census == $expected)", census == expected)
            check(
                "census of missing root is 0",
                NovaEbCleanup.censusBytes(File(filesDir, "no-such-dir")) == 0L
            )

            val reclaimed = NovaEbCleanup.runOnce(filesDir)
            check("runOnce reclaims the censused bytes", reclaimed == expected)
            check("eb root is gone after runOnce", !eb.exists())
            check("outside link target untouched", outside.exists() && outside.length() == 777L)

            val flag = File(File(filesDir, NovaStore.STORE_DIR), NovaEbCleanup.FLAG_NAME)
            check("one-time marker written in the store dir", flag.exists())

            // Second run: marker present -> no-op (-1), and a
            // reappearing payload is NOT silently eaten by the
            // one-time path (it is residue for a named decision,
            // not this cleanup's to take twice).
            File(eb, "state").mkdirs()
            File(eb, "state/java-mode-vc72.txt").writeText("jnijvm")
            val second = NovaEbCleanup.runOnce(filesDir)
            check("second runOnce is a no-op (-1)", second == -1L)
            check("reappeared payload left in place by second run", eb.exists())

            val deleted = NovaEbCleanup.censusAndDelete(eb)
            check("censusAndDelete returns remaining bytes", deleted == javaModeBytes)
            check("censusAndDelete removes the tree", !eb.exists())
        } finally {
            NovaEbCleanup.deleteTree(work)
        }
        println("VC73 CLEANUP FIXTURE: $pass pass, $fail fail")
        if (fail > 0) kotlin.system.exitProcess(1)
    }
}
