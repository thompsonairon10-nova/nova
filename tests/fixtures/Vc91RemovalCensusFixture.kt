package com.nova.agent

import java.io.File
import java.util.zip.ZipFile

/**
 * Vc91RemovalCensusFixture — host-side negative census for
 * vc91's renderer replacement (owner LAW 2026-11-18 22:23
 * EST — the steps + thinking form, exact way): the old
 * steps/thinking renderer object is DELETED root-and-branch
 * and replaced by NovaStepsView, and this census proves the
 * deletion is real in the tree the shipped APK is built
 * from and in the shipped file itself.
 *
 * Method, mirroring the house censuses:
 *  - source census (Vc90RemovalCensusFixture technique):
 *    every .kt/.java under project/src is read with comments
 *    stripped (so fence notes recording the removal cannot
 *    trip it) and searched for the removed identifier —
 *    zero hits required; the removed renderer's file must
 *    be absent and its replacement present, declaring the
 *    replacement object;
 *  - APK census (Vc69RemovalCensusFixture technique): the
 *    built APK (build/Nova-parity-dev.apk, the exact file
 *    build.sh signed) is opened as a zip; every classes*.dex
 *    entry's bytes are searched as ISO-8859-1 text (one byte
 *    -> one char, so a substring search is a byte search of
 *    the dex string tables) — the removed identifier and
 *    its class descriptor must be absent, and the
 *    replacement must be PRESENT as a positive control (a
 *    census that finds nothing anywhere proves nothing).
 *
 * This fixture's own class file is never inside the APK,
 * so its literals cannot self-match — the search target is
 * the shipped file only. The census token below is the one
 * allowed occurrence of the removed name in the tests tree.
 *
 * Usage: Vc91RemovalCensusFixture <tempdir> <treeRoot>
 * (the same invocation shape as the vc90 removal census;
 * the APK is read from <treeRoot>/build/Nova-parity-dev.apk)
 */
object Vc91RemovalCensusFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    private fun stripComments(src: String): String {
        val out = StringBuilder()
        var i = 0
        var depth = 0
        var lineComment = false
        while (i < src.length) {
            val c = src[i]
            val n = if (i + 1 < src.length) src[i + 1] else ' '
            when {
                lineComment -> {
                    if (c == '\n') { lineComment = false; out.append(c) }
                    i++
                }
                depth > 0 -> {
                    if (c == '/' && n == '*') { depth++; i += 2 }
                    else if (c == '*' && n == '/') { depth--; i += 2 }
                    else i++
                }
                c == '/' && n == '/' -> { lineComment = true; i += 2 }
                c == '/' && n == '*' -> { depth = 1; i += 2 }
                else -> { out.append(c); i++ }
            }
        }
        return out.toString()
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(if (args.size >= 2) args[1] else args[0])
        val srcRoot = File(root, "project/src")
        check("census src tree exists at project/src/", srcRoot.isDirectory)
        if (!srcRoot.isDirectory) {
            println("Vc91RemovalCensusFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }

        // ---------- source census: the old renderer is gone ----------
        val removed = "NovaStepBox"
        var sourceHits = 0
        var filesRead = 0
        srcRoot.walkTopDown()
            .filter { it.isFile && (it.extension == "kt" || it.extension == "java") }
            .forEach {
                filesRead++
                sourceHits += stripComments(it.readText()).split(removed).size - 1
            }
        check("source census read the tree", filesRead > 50, "files=$filesRead")
        check(
            "source census: the removed renderer identifier has ZERO hits across project/src",
            sourceHits == 0, "hits=$sourceHits"
        )
        check(
            "source census: the removed renderer's file is absent",
            !File(srcRoot, "com/nova/agent/NovaStepBox.kt").exists()
        )

        // ---------- the replacement stands ----------
        val viewFile = File(srcRoot, "com/nova/agent/NovaStepsView.kt")
        check("the replacement renderer file is present (NovaStepsView.kt)", viewFile.isFile)
        check(
            "the replacement declares the NovaStepsView object",
            viewFile.isFile && stripComments(viewFile.readText()).contains("object NovaStepsView")
        )
        check(
            "the steps model stands beside it (NovaSteps.kt)",
            File(srcRoot, "com/nova/agent/NovaSteps.kt").isFile
        )

        // ---------- APK census: the shipped file agrees ----------
        val apk = File(root, "build/Nova-parity-dev.apk")
        check("APK census target exists (the built APK)", apk.isFile && apk.length() > 0, apk.path)
        if (apk.isFile) {
            val dexText = StringBuilder()
            var dexCount = 0
            ZipFile(apk).use { zip ->
                val entries = zip.entries()
                while (entries.hasMoreElements()) {
                    val e = entries.nextElement()
                    if (e.isDirectory) continue
                    if (e.name.matches(Regex("classes\\d*\\.dex"))) {
                        dexText.append(String(zip.getInputStream(e).readBytes(), Charsets.ISO_8859_1))
                        dexCount++
                    }
                }
            }
            val dex = dexText.toString()
            check("APK census read at least one dex", dexCount >= 1, "dexCount=$dexCount")
            check(
                "APK census: the removed renderer identifier has ZERO hits in the dex strings",
                !dex.contains(removed)
            )
            check(
                "APK census: the removed class is absent from the dex (no Lcom/nova/agent/NovaStepBox descriptor)",
                !dex.contains("Lcom/nova/agent/NovaStepBox")
            )
            check(
                "APK census: positive control — the replacement IS in the shipped dex (NovaStepsView)",
                dex.contains("NovaStepsView")
            )
            check(
                "APK census: positive control — the census is not vacuous (NovaMainActivity ships)",
                dex.contains("NovaMainActivity")
            )
        }

        println(
            if (failures == 0) "VC91 REMOVAL CENSUS: ALL PASS"
            else "VC91 REMOVAL CENSUS: $failures FAILURES"
        )
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
