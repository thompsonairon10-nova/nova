package com.nova.agent

import java.io.File

/**
 * ExportDownloadsFixture — vc211 §A (owner order,
 * 2026-11-30): the Everything export REACHES his
 * Downloads. The MediaStore publish itself is device
 * glue (it cannot run on the host); what the host proves
 * is everything around it:
 *
 *  A1  The landed status line names Downloads as landed.
 *  A2  The not-landed status line names the miss AND that
 *      the exports file stands (the hand-over honesty).
 *  A3  The surface notes tell the same truth both ways.
 *  A4  The journal lines record the outcome either way,
 *      the failure line carrying the error.
 *  A5  Source shape: the glue publishes through the
 *      standing MediaStore road (MediaStore.Files,
 *      IS_PENDING dance, RELATIVE_PATH Downloads),
 *      streamed from the file (never a whole-zip byte
 *      array), with the pre-29 honest refusal.
 *  A6  Source shape: runExport calls the publish leg
 *      AFTER the zip stands, inside its own try — the
 *      export's own failure path is untouched, so a
 *      publish failure can never fail the export.
 *
 * Usage: ExportDownloadsFixture <tempdir> <tree-root>
 */
object ExportDownloadsFixture {
    private var passes = 0
    private var failures = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        if (cond) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name ${if (detail.isNotEmpty()) "— $detail" else ""}")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val name = "Nova-Everything-v15.5.119-2026-11-30.zip"

        // ---- A1/A2: the status lines ----
        val okLine = NovaExportAllCore.downloadsStatusLine(true, name, "12.3 MB", 321)
        check("A1 landed status names Downloads", okLine.contains("stands in my exports and in your Downloads"), okLine)
        check("A1 landed status keeps the privacy line", okLine.contains("keep it private: it holds her keys"))
        val missLine = NovaExportAllCore.downloadsStatusLine(false, name, "12.3 MB", 321)
        check("A2 missed status names the miss", missLine.contains("the copy to your Downloads did not land"), missLine)
        check("A2 missed status names the exports file stands", missLine.contains("the exports file stands"))
        check("A2 missed status does not claim Downloads", !missLine.contains("and in your Downloads"))

        // ---- A3: the surface notes ----
        val okNote = NovaExportAllCore.downloadsSurfaceNote(true, name, "12.3 MB")
        check("A3 landed note names both homes", okNote.contains("in her exports folder and in your Downloads"), okNote)
        val missNote = NovaExportAllCore.downloadsSurfaceNote(false, name, "12.3 MB")
        check("A3 missed note names the miss + the standing file",
            missNote.contains("did not land") && missNote.contains("the exports file stands"), missNote)

        // ---- A4: the journal lines ----
        val okJ = NovaExportAllCore.downloadsJournalLine(true, name, 12345L, 321, "")
        check("A4 landed journal line", okJ.contains("published to Downloads") && okJ.contains(name), okJ)
        val missJ = NovaExportAllCore.downloadsJournalLine(false, name, 12345L, 321, "media store refused")
        check("A4 missed journal line carries the error + the standing file",
            missJ.contains("did not land") && missJ.contains("media store refused") && missJ.contains("the exports file stands"), missJ)

        // ---- A5/A6: the glue's source shape ----
        val src = File(root, "project/src/com/nova/agent/NovaExportAll.kt").readText(Charsets.UTF_8)
        check("A5 publish leg exists", src.contains("fun publishZipToDownloads"))
        check("A5 MediaStore.Files collection", src.contains("MediaStore.Files.getContentUri(\"external\")"))
        check("A5 IS_PENDING dance", src.contains("IS_PENDING, 1") && src.contains("IS_PENDING, 0"))
        check("A5 RELATIVE_PATH is Downloads", src.contains("RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS"))
        check("A5 streamed from the file (no whole-zip bytes)",
            src.contains("FileInputStream(src)") && !src.contains("publishZipToDownloads(act, target.readBytes()"))
        check("A5 pre-29 honest refusal stands",
            src.contains("saving to Downloads needs the storage") && src.contains("nothing was published"))
        val callAt = src.indexOf("publishZipToDownloads(act, target, name)")
        val zipStandsAt = src.indexOf("Everything export written to exports/")
        check("A6 publish called after the zip stands", callAt > zipStandsAt && zipStandsAt >= 0,
            "call=$callAt zip=$zipStandsAt")
        val tryAt = src.lastIndexOf("try {", callAt)
        val catchAt = src.indexOf("catch (e: Exception)", callAt)
        check("A6 publish rides its own try/catch", tryAt in 1 until callAt && catchAt > callAt)
        check("A6 outcome lines are the core's (no second wording)",
            src.contains("NovaExportAllCore.downloadsStatusLine") &&
                src.contains("NovaExportAllCore.downloadsSurfaceNote") &&
                src.contains("NovaExportAllCore.downloadsJournalLine"))
        check("A6 the export's own failure path is untouched",
            src.contains("Export failed: ") && src.contains("— nothing was written.\""))

        println("EXPORT-DOWNLOADS: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
