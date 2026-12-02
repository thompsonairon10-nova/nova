package com.nova.agent

import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * UploadFixture — vc213 §UPLOAD (the owner's sentence,
 * 2026-12-01 09:50 EST: "upload what you pick, and she
 * files each piece to its home"; his routing 09:54 —
 * her source to her workshop intake, data to her data;
 * his widening 09:55 — the door takes whatever he picks
 * and installs it, app packages included): host proof
 * that each picked piece reaches the home it already
 * has:
 *  - a mini Everything export classifies RESTORE (the
 *    §RESTORE door's confirm, never filed piecemeal);
 *  - a partial data zip classifies DATA and INSTALLS
 *    into her data stores file by file (same path
 *    overwritten, no store wipe, non-data entries not
 *    placed);
 *  - a loose .md and a zip of .md notes classify VAULT,
 *    and a note files into her vault's library under
 *    his hand (source owner:upload-door);
 *  - her source bundle's shape and a loose code file
 *    classify SOURCE, and the bundle unpacks into the
 *    workshop intake with its source/ prefix re-rooted;
 *  - a dummy .apk classifies INSTALL and stages
 *    byte-identical at exports/nova-install.apk (the
 *    standing installer road's staging — the system
 *    dialog handoff itself is the platform's);
 *  - a plain document classifies IN_HAND (held, named);
 *  - broken picks — a corrupt zip, a zip-slip, a broken
 *    .apk — refuse plainly with ZERO writes.
 *
 * Usage: UploadFixture <tempdir> <laneRoot>
 */
object UploadFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun writeZip(file: File, entries: Map<String, ByteArray>) {
        ZipOutputStream(FileOutputStream(file)).use { zip ->
            for ((name, body) in entries) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(body)
                zip.closeEntry()
            }
        }
    }

    private fun writeZipText(file: File, entries: Map<String, String>) =
        writeZip(file, entries.mapValues { it.value.toByteArray(Charsets.UTF_8) })

    private fun treeBytes(root: File): Map<String, ByteArray> {
        val out = mutableMapOf<String, ByteArray>()
        if (!root.exists()) return out
        root.walkTopDown().filter { it.isFile }.forEach {
            out[it.relativeTo(root).path.replace('\\', '/')] = it.readBytes()
        }
        return out
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0])
        tmp.mkdirs()
        val filesDir = File(tmp, "files")
        filesDir.mkdirs()

        // ---------- 1. a mini Everything export → RESTORE ----------
        val everything = File(tmp, "Nova-Everything-v15.5.120.zip")
        writeZipText(
            everything,
            mapOf(
                "MANIFEST.md" to "# Nova — Everything export\n\n- Version: 15.5.120 (versionCode 212)\n- Exported: 2026-12-01 08:00\n",
                "data/nova_store/nova_state_v1.json" to "{\"root\":true}",
                "data/skill-store/skills.json" to "[]"
            )
        )
        val v1 = NovaUploadCore.classify(everything, everything.name)
        check("everything export classifies RESTORE", v1.home == NovaUploadCore.Home.RESTORE)

        // ---------- 2. a partial data zip → DATA, installs file by file ----------
        val storeDir = File(filesDir, "skill-store")
        storeDir.mkdirs()
        File(storeDir, "skills.json").writeText("OLD")
        File(storeDir, "untouched.json").writeText("STANDS")
        val partial = File(tmp, "pieces.zip")
        writeZipText(
            partial,
            mapOf(
                "skill-store/skills.json" to "NEW",
                "local-speech/voice.bin" to "VOICE",
                "data/skill-store/extra.json" to "EXTRA",
                "readme.txt" to "not store data"
            )
        )
        val v2 = NovaUploadCore.classify(partial, partial.name)
        check("partial data zip classifies DATA", v2.home == NovaUploadCore.Home.DATA)
        check("partial data zip counts its store files", v2.dataFiles == 3)
        val placed = NovaUploadCore.fileDataPieces(partial, filesDir)
        check("data filing placed exactly the store files", placed.size == 3)
        check("same path overwritten in place", File(filesDir, "skill-store/skills.json").readText() == "NEW")
        check("data/-prefixed piece landed in its store", File(filesDir, "skill-store/extra.json").readText() == "EXTRA")
        check("second store's piece landed", File(filesDir, "local-speech/voice.bin").readText() == "VOICE")
        check("no store wipe — the uncarried file stands", File(filesDir, "skill-store/untouched.json").readText() == "STANDS")
        check("non-data entry not placed", !File(filesDir, "readme.txt").exists())

        // ---------- 3. vault notes → VAULT, filed under his hand ----------
        val loose = File(tmp, "field-notes.md")
        loose.writeText("# Field notes\n\nWhat I saw today.\n")
        val v3 = NovaUploadCore.classify(loose, loose.name)
        check("loose .md classifies VAULT", v3.home == NovaUploadCore.Home.VAULT)
        val notesZip = File(tmp, "notes.zip")
        writeZipText(
            notesZip,
            mapOf(
                "a.md" to "# Alpha\n\nfirst",
                "sub/b.md" to "---\ntitle: Beta\n---\n# Beta\n\nsecond"
            )
        )
        val v3b = NovaUploadCore.classify(notesZip, notesZip.name)
        check("zip of .md notes classifies VAULT", v3b.home == NovaUploadCore.Home.VAULT && v3b.noteFiles == 2)
        val nb = NovaUploadCore.noteBodies(notesZip)
        check("note bodies read from the zip", nb.bodies.size == 2 && nb.skipped == 0)
        check(
            "frontmatter strips, label is the heading",
            NovaUploadCore.noteLabel("sub/b.md", NovaUploadCore.stripFrontmatter(nb.bodies[1].second)) == "Beta"
        )
        // file one note the way the door files it
        val vaultStore = File(tmp, "vault-store")
        vaultStore.mkdirs()
        val body = NovaUploadCore.stripFrontmatter(loose.readText()).trim()
        val state = NovaVaultNotes.stateJson(vaultStore)
        val filed = NovaVaultNotes.fileNote(
            vaultStore, state, "cabinetLibrary", "library", "",
            "upload-field-notes-abc123", "library",
            "Field notes", "Field notes", "", "owner:upload-door", body,
            System.currentTimeMillis()
        )
        NovaVaultNotes.saveStateJson(vaultStore, state)
        val noteFile = File(NovaMemoryVault.rootDir(vaultStore), filed.relPath)
        check("uploaded note stands in her vault's library", noteFile.isFile)
        check(
            "uploaded note carries his hand (owner: source)",
            noteFile.readText().contains("owner:upload-door")
        )

        // ---------- 4. her source → SOURCE, unpacks into the workshop intake ----------
        val sourceZip = File(tmp, "nova-source.zip")
        writeZipText(
            sourceZip,
            mapOf(
                "source/com/nova/agent/Foo.kt" to "package com.nova.agent\n",
                "source/com/nova/agent/Bar.java" to "package com.nova.agent;\n",
                "source/AndroidManifest.xml" to "<manifest/>",
                "source/INDEX.md" to "# index"
            )
        )
        val v4 = NovaUploadCore.classify(sourceZip, sourceZip.name)
        check("her source bundle classifies SOURCE", v4.home == NovaUploadCore.Home.SOURCE)
        val intake = File(tmp, "nova-source-intake")
        val written = NovaUploadCore.extractSource(sourceZip, intake)
        check("source unpacked into the intake", written.size == 4)
        check("source/ prefix re-rooted at the intake", File(intake, "com/nova/agent/Foo.kt").isFile)
        val looseCode = File(tmp, "Fix.kt")
        looseCode.writeText("package com.nova.agent\n")
        check(
            "a loose code file classifies SOURCE",
            NovaUploadCore.classify(looseCode, looseCode.name).home == NovaUploadCore.Home.SOURCE
        )

        // ---------- 5. an app package → INSTALL, staged for the system installer ----------
        val apk = File(tmp, "tool.apk")
        writeZip(
            apk,
            mapOf(
                "AndroidManifest.xml" to byteArrayOf(0x03, 0x00, 0x08, 0x00),
                "classes.dex" to byteArrayOf(0x64, 0x65, 0x78, 0x0a)
            )
        )
        val v5 = NovaUploadCore.classify(apk, apk.name)
        check("app package classifies INSTALL", v5.home == NovaUploadCore.Home.INSTALL)
        val exportsDir = File(filesDir, "exports")
        val staged = NovaUploadCore.installStage(apk, exportsDir)
        check("installer staging is exports/nova-install.apk", staged.name == "nova-install.apk" && staged.parentFile == exportsDir)
        check("staged package is byte-identical", staged.readBytes().contentEquals(apk.readBytes()))

        // ---------- 6. a plain document → IN_HAND ----------
        val doc = File(tmp, "letter.txt")
        doc.writeText("Dear Nova,\n")
        val v6 = NovaUploadCore.classify(doc, doc.name)
        check("plain document classifies IN_HAND", v6.home == NovaUploadCore.Home.IN_HAND)

        // ---------- 7. broken picks refuse plainly, zero writes ----------
        val before = treeBytes(filesDir)
        val corrupt = File(tmp, "broken.zip")
        corrupt.writeBytes(byteArrayOf(0x50, 0x4B, 0x03, 0x04, 0x55, 0x66, 0x77, 0x11, 0x22))
        check(
            "corrupt zip refuses",
            NovaUploadCore.classify(corrupt, corrupt.name).home == NovaUploadCore.Home.REFUSED
        )
        val notZip = File(tmp, "fake.zip")
        notZip.writeText("this is not a zip at all")
        check(
            "unreadable zip refuses",
            NovaUploadCore.classify(notZip, notZip.name).home == NovaUploadCore.Home.REFUSED
        )
        val brokenApk = File(tmp, "broken.apk")
        brokenApk.writeText("not a package")
        check(
            "broken app package refuses",
            NovaUploadCore.classify(brokenApk, brokenApk.name).home == NovaUploadCore.Home.REFUSED
        )
        val slip = File(tmp, "slip.zip")
        writeZipText(slip, mapOf("../evil.txt" to "x", "skill-store/a.json" to "y"))
        check(
            "zip-slip refuses",
            NovaUploadCore.classify(slip, slip.name).home == NovaUploadCore.Home.REFUSED
        )
        val after = treeBytes(filesDir)
        check(
            "refusals wrote nothing",
            before.keys == after.keys && before.all { (k, v) -> v.contentEquals(after[k] ?: ByteArray(0)) }
        )
        check("no escaped file anywhere", !File(tmp, "evil.txt").exists() && !File(filesDir.parentFile, "evil.txt").exists())

        if (failures > 0) {
            println("UploadFixture: $failures FAILURE(S)")
            kotlin.system.exitProcess(1)
        }
        println("UploadFixture: ALL PASS")
    }
}
