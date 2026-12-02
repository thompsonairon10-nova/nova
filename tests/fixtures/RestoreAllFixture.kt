package com.nova.agent

import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * RestoreAllFixture — vc212 §RESTORE (owner order
 * 2026-12-01: an upload/restore-everything door in
 * Settings › Data; amendment: ANY Everything export
 * restores — no version gate, no filename gate): host
 * proof of the restore core's contract:
 *  - VALIDATION: a real Everything shape passes (with or
 *    without its MANIFEST — an older shape is still hers);
 *    a wrong zip (no data/nova_store/), a corrupt file,
 *    and a zip-slip path are each refused — and a refused
 *    inspection performs ZERO writes (the seeded filesDir
 *    stands byte-identical after every refusal).
 *  - REPLACE SEMANTICS: extractData over a seeded
 *    filesDir — the sentinel current value is GONE, the
 *    zip's value stands; a current file the zip does not
 *    carry inside a replaced root is gone; a known root
 *    the zip does not carry is cleared to empty (and
 *    emptyRoots names it for the status line).
 *  - STATUS HONESTY: the landed line names the file and
 *    the export's own date and the emptied roots; the
 *    failed lines distinguish never-ran from partway.
 *
 * Usage: RestoreAllFixture <tempdir> <laneRoot>
 */
object RestoreAllFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun writeZip(file: File, entries: Map<String, String>) {
        ZipOutputStream(FileOutputStream(file)).use { zip ->
            for ((name, body) in entries) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(body.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
        }
    }

    private fun treeBytes(root: File): Map<String, String> {
        val out = mutableMapOf<String, String>()
        if (!root.exists()) return out
        root.walkTopDown().filter { it.isFile }.forEach {
            out[it.relativeTo(root).path.replace('\\', '/')] = it.readText(Charsets.UTF_8)
        }
        return out
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0])
        tmp.mkdirs()

        val manifest = "# Nova — Everything export\n\n" +
            "- Package: com.nova.agent\n" +
            "- Version: 15.5.119 (versionCode 211)\n" +
            "- Exported: 2026-11-30 21:14\n" +
            "- Zip: Nova-Everything-v15.5.119-2026-11-30.zip\n"

        // ---------- 1. a real Everything shape passes ----------
        val goodZip = File(tmp, "good.zip")
        writeZip(
            goodZip,
            mapOf(
                "MANIFEST.md" to manifest,
                "keys/provider-keys.json" to "{}",
                "data/nova_store/nova_state_v1.json" to "{\"sentinel\":\"zip-value\"}",
                "data/nova_store/accounts/a1/nova_state_v1.json" to "{\"who\":\"a1\"}",
                "data/skill-store/x.txt" to "skill"
            )
        )
        val good = NovaRestoreAllCore.inspect(goodZip)
        check(
            "restore.good-passes",
            good.valid && good.dataRoots.containsAll(listOf("nova_store", "skill-store")) &&
                good.manifestVersion.startsWith("15.5.119") && good.manifestExported == "2026-11-30 21:14"
        )

        // ---------- 2. an older shape (no manifest, one root) passes ----------
        val oldZip = File(tmp, "old.zip")
        writeZip(oldZip, mapOf("data/nova_store/nova_state_v1.json" to "{\"sentinel\":\"old\"}"))
        val old = NovaRestoreAllCore.inspect(oldZip)
        check(
            "restore.older-shape-passes",
            old.valid && NovaRestoreAllCore.emptyRoots(old) == listOf("skill-store", "local-speech")
        )

        // ---------- 3. refusals, each with zero writes ----------
        val filesDir = File(tmp, "files")
        File(filesDir, "nova_store").mkdirs()
        File(filesDir, "nova_store/nova_state_v1.json").writeText("{\"sentinel\":\"current\"}")
        File(filesDir, "skill-store").mkdirs()
        File(filesDir, "skill-store/old.txt").writeText("old-skill")
        val before = treeBytes(filesDir)

        val wrongZip = File(tmp, "wrong.zip")
        writeZip(wrongZip, mapOf("readme.txt" to "hello"))
        val wrong = NovaRestoreAllCore.inspect(wrongZip)
        check("restore.wrong-refused", !wrong.valid && wrong.reason.contains("nova_store"))

        val corrupt = File(tmp, "corrupt.zip")
        corrupt.writeBytes(byteArrayOf(9, 8, 7, 6, 5, 4, 3, 2, 1))
        val corr = NovaRestoreAllCore.inspect(corrupt)
        check("restore.corrupt-refused", !corr.valid)

        val slipZip = File(tmp, "slip.zip")
        writeZip(slipZip, mapOf("data/nova_store/../../evil.txt" to "x", "data/nova_store/ok.json" to "{}"))
        val slip = NovaRestoreAllCore.inspect(slipZip)
        check("restore.zipslip-refused", !slip.valid)

        check("restore.refusals-zero-writes", treeBytes(filesDir) == before)

        // ---------- 4. replace semantics: the sentinel is gone, the zip's stands ----------
        val written = NovaRestoreAllCore.extractData(goodZip, filesDir, good)
        val after = treeBytes(filesDir)
        check(
            "restore.replace-sentinel",
            written == 3 &&
                after["nova_store/nova_state_v1.json"] == "{\"sentinel\":\"zip-value\"}" &&
                after["nova_store/accounts/a1/nova_state_v1.json"] == "{\"who\":\"a1\"}"
        )
        check(
            "restore.replace-clears-uncarried",
            !after.containsKey("skill-store/old.txt") && after["skill-store/x.txt"] == "skill" &&
                File(filesDir, "local-speech").isDirectory &&
                File(filesDir, "local-speech").listFiles()?.isEmpty() == true
        )
        check(
            "restore.no-nondata-writes",
            !after.containsKey("MANIFEST.md") && !after.containsKey("keys/provider-keys.json")
        )

        // ---------- 5. status honesty ----------
        val landed = NovaRestoreAllCore.restoredLine("Nova-Everything-v15.5.119-2026-11-30.zip", good, emptyList())
        check(
            "restore.status-landed",
            landed.contains("Nova-Everything-v15.5.119-2026-11-30.zip") &&
                landed.contains("2026-11-30 21:14") && landed.contains("Rollback")
        )
        val landedOld = NovaRestoreAllCore.restoredLine("old.zip", old, NovaRestoreAllCore.emptyRoots(old))
        check(
            "restore.status-names-emptied",
            landedOld.contains("skill-store") && landedOld.contains("local-speech") &&
                landedOld.contains("empty")
        )
        check(
            "restore.status-failure-shapes",
            NovaRestoreAllCore.failedLine("x.zip", "boom", false).contains("Nothing was replaced") &&
                NovaRestoreAllCore.failedLine("x.zip", "boom", true).contains("part-restored")
        )

        if (failures == 0) {
            println("RESTOREALL FIXTURE: ALL PASS")
        } else {
            println("RESTOREALL FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
