package com.nova.agent

import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipFile

/**
 * ExportAllFixture — host proof for EXPORT EVERYTHING
 * (build 94 item 18, owner order 2026-11-28): the
 * NovaExportAllCore assembly over fixture data.
 *
 * Legs:
 *  1. NAME: the zip name carries version + date.
 *  2. COLLECT: the data sources hold the signed-in
 *     account's world (store, vault, journal, snapshots,
 *     attachments, skill store) and NOT the second
 *     account's partition, her Linux tree, or the exports
 *     folder.
 *  3. FIRST: MANIFEST.md is the zip's first entry.
 *  4. MANIFEST TRUTH: the manifest lists every other entry,
 *     and each listed size + SHA-256 matches the entry's
 *     actual bytes recomputed from the finished zip.
 *  5. STAMP: the manifest carries the app stamp (package,
 *     versionName, versionCode).
 *  6. KEYS IN: keys/provider-keys.json stands in the zip,
 *     parses, and carries BOTH key names with non-empty
 *     values — proven by name and length only; no value is
 *     ever printed by this fixture.
 *  7. SECTIONS: data/, carried/assets/ and keys/ all stand.
 *  8. SEALED: no entry path names the second account, and
 *     no entry's bytes contain its marker.
 *  9. PROGRESS: the progress callback is monotonic and ends
 *     at the total entry count.
 * 10. CARRIED WHOLE: every fixture asset stands under
 *     carried/assets/ with identical bytes.
 *
 * Usage: ExportAllFixture <tempdir> <tree-root>
 */
object ExportAllFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it) }

    private fun write(f: File, text: String) {
        f.parentFile?.mkdirs()
        f.writeText(text, Charsets.UTF_8)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0])
        val filesDir = File(tmp, "files")
        val assetsDir = File(tmp, "assets")
        val marker = "second-account-marker-xq94"

        // ---- the fixture world ----
        write(File(filesDir, "nova_store/nova_state_v1.json"), "{\"root\":true}")
        write(File(filesDir, "nova_store/accounts/acct-a/nova_state_v1.json"), "{\"chats\":[\"hello\"]}")
        write(File(filesDir, "nova_store/accounts/acct-a/vault/notes/note1.md"), "# A held note\n")
        write(File(filesDir, "nova_store/accounts/acct-a/archive/journal/raw.log"), "journal line\n")
        write(File(filesDir, "nova_store/accounts/acct-a/snapshots/111.json"), "{\"snap\":1}")
        write(File(filesDir, "nova_store/accounts/acct-b/nova_state_v1.json"), "{\"secret\":\"$marker\"}")
        write(File(filesDir, "nova_store/attachments/att1.bin"), "attachment-bytes")
        write(File(filesDir, "skill-store/skill1.md"), "# skill\n")
        write(File(filesDir, "linux/should-not-ride.txt"), "derived tree")
        write(File(filesDir, "exports/old.json"), "{\"old\":true}")

        val assetBytes = linkedMapOf<String, ByteArray>()
        fun asset(path: String, text: String) {
            val b = text.toByteArray(Charsets.UTF_8)
            assetBytes[path] = b
            val f = File(assetsDir, path)
            f.parentFile?.mkdirs()
            f.writeBytes(b)
        }
        asset("nova-source.zip", "PK-fixture-source-bundle")
        asset("docs/product/updates.md", "# updates\n")
        asset("docs/README.md", "# readme\n")
        asset("phone-core.txt", "core text\n")
        asset("nova-logo.png", "PNG-fixture-bytes")

        // ---- 1. NAME ----
        check(
            "name.version-and-date",
            NovaExportAllCore.zipName("15.5.93", "2026-11-28") ==
                "Nova-Everything-v15.5.93-2026-11-28.zip"
        )

        // ---- 2. COLLECT ----
        val dataSources = NovaExportAllCore.collectDataSources(filesDir, "acct-a")
        val dataPaths = dataSources.map { it.zipPath }
        check("collect.store-root", "data/nova_store/nova_state_v1.json" in dataPaths)
        check("collect.account-store", "data/nova_store/accounts/acct-a/nova_state_v1.json" in dataPaths)
        check("collect.vault", "data/nova_store/accounts/acct-a/vault/notes/note1.md" in dataPaths)
        check("collect.journal", "data/nova_store/accounts/acct-a/archive/journal/raw.log" in dataPaths)
        check("collect.snapshots", "data/nova_store/accounts/acct-a/snapshots/111.json" in dataPaths)
        check("collect.attachments", "data/nova_store/attachments/att1.bin" in dataPaths)
        check("collect.skill-store", "data/skill-store/skill1.md" in dataPaths)
        check("collect.sealed-other-account", dataPaths.none { it.contains("acct-b") })
        check("collect.no-linux", dataPaths.none { it.contains("linux") })
        check("collect.no-exports-folder", dataPaths.none { it.startsWith("data/exports") })

        // ---- assemble ----
        val keysBody = NovaExportAllCore.keysJson(
            "proofdummy-xq94-alpha", "proofdummy-xq94-beta"
        ).toByteArray(Charsets.UTF_8)
        val keys = NovaExportAllCore.Source(NovaExportAllCore.KEYS_PATH, false) {
            java.io.ByteArrayInputStream(keysBody)
        }
        val assetSources = NovaExportAllCore.collectAssetSources(assetBytes.keys.toList()) { p ->
            File(assetsDir, p).inputStream()
        }
        val sources = dataSources + assetSources
        val all = listOf(keys) + sources
        for (s in all) NovaExportAllCore.digest(s)

        val stamp = NovaExportAllCore.Stamp("com.nova.agent", "15.5.93", 185, "owner@example.com")
        val zipFile = File(tmp, "out.zip")
        val progress = mutableListOf<Int>()
        var progressTotal = -1
        zipFile.outputStream().buffered().use { out ->
            NovaExportAllCore.buildZip(
                out, stamp,
                NovaExportAllCore.zipName(stamp.versionName, "2026-11-28"),
                1795860000000L, keys, sources
            ) { done, total, _ ->
                progress.add(done)
                progressTotal = total
            }
        }

        val zf = ZipFile(zipFile)
        val entries = zf.entries().toList()
        val entryBytes = linkedMapOf<String, ByteArray>()
        for (e in entries) {
            entryBytes[e.name] = zf.getInputStream(e).use { it.readBytes() }
        }

        // ---- 3. FIRST ----
        check("first.manifest", entries.firstOrNull()?.name == NovaExportAllCore.MANIFEST_NAME)

        // ---- 4. MANIFEST TRUTH ----
        val manifest = String(entryBytes[NovaExportAllCore.MANIFEST_NAME]!!, Charsets.UTF_8)
        var listed = 0
        var truth = true
        for ((path, bytes) in entryBytes) {
            if (path == NovaExportAllCore.MANIFEST_NAME) continue
            listed++
            val line = manifest.lines().firstOrNull { it.contains("`$path`") }
            if (line == null) { truth = false; break }
            if (!line.contains("${bytes.size} bytes")) { truth = false; break }
            if (!line.contains(sha256(bytes))) { truth = false; break }
        }
        check("manifest.lists-every-file", listed == entryBytes.size - 1)
        check("manifest.size-and-sha-true", truth)

        // ---- 5. STAMP ----
        check("stamp.package", manifest.contains("com.nova.agent"))
        check("stamp.version", manifest.contains("15.5.93") && manifest.contains("185"))

        // ---- 6. KEYS IN (names + non-empty, values never printed) ----
        val keysEntry = entryBytes[NovaExportAllCore.KEYS_PATH]
        check("keys.present", keysEntry != null)
        var keysOk = false
        if (keysEntry != null) {
            try {
                val obj = JSONObject(String(keysEntry, Charsets.UTF_8))
                keysOk = obj.optString(NovaExportAllCore.KEYS_OPENROUTER, "").isNotEmpty() &&
                    obj.optString(NovaExportAllCore.KEYS_ELEVENLABS, "").isNotEmpty()
            } catch (e: Exception) {
                keysOk = false
            }
        }
        check("keys.both-names-nonempty", keysOk)

        // ---- 7. SECTIONS ----
        check("sections.data", entryBytes.keys.any { it.startsWith("data/") })
        check("sections.carried", entryBytes.keys.any { it.startsWith("carried/assets/") })
        check("sections.keys", entryBytes.keys.any { it.startsWith("keys/") })

        // ---- 8. SEALED ----
        check("sealed.no-path", entryBytes.keys.none { it.contains("acct-b") })
        check(
            "sealed.no-marker-bytes",
            entryBytes.values.none { String(it, Charsets.UTF_8).contains(marker) }
        )

        // ---- 9. PROGRESS ----
        check(
            "progress.monotonic-complete",
            progress.isNotEmpty() && progress == progress.sorted() &&
                progress.last() == progressTotal && progressTotal == entries.size
        )

        // ---- 10. CARRIED WHOLE ----
        var carriedOk = true
        for ((p, b) in assetBytes) {
            val got = entryBytes["carried/assets/$p"]
            if (got == null || !got.contentEquals(b)) { carriedOk = false; break }
        }
        check("carried.whole-and-identical", carriedOk)

        zf.close()
        if (failures == 0) {
            println("ALL PASS")
        } else {
            println("FAILURES: $failures")
            System.exit(1)
        }
    }
}
