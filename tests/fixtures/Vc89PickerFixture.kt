package com.nova.agent

import java.io.File

/**
 * Vc89PickerFixture — RE-PINNED pre-freeze by vc118-A
 * (Track P; charter amendments 2026-11-20 02:57/03:01 EST
 * + ruling R6, owner "Build now" 2026-11-20 05:37 EST).
 *
 * The vc89 subject of this suite — the composer sheet's
 * provider switcher (SWITCHER_CHIPS) and his pin/hide
 * curation (pickerCuration) — is REMOVED root-and-branch
 * by vc118-A: the composer sheet is removed as a pick
 * surface entire (NovaModelPicker.kt deleted), the chip
 * tap and /model route to Settings › Provider & model,
 * and pin/hide curation + manual model entry are the two
 * named R6 losses (the pickerCuration settings data stays
 * in the store UNREAD, the vc94 data-respect precedent).
 * Every vc89 pin asserted the deleted machinery, so the
 * suite is re-pinned as the REMOVAL CENSUS for that
 * machinery — the tree's removal-census idiom (cf.
 * Vc69RemovalCensusFixture) — plus the replacement
 * surface's presence. The behavioural replacement pins
 * (offerability, search, dead sections, provenance) live
 * in Vc118PickerFixture.
 *
 * Pins:
 *  - NovaModelPicker.kt is absent from the tree;
 *  - no production source names the sheet, its switcher,
 *    or its curation: no "NovaModelPicker", no
 *    "SWITCHER_CHIPS", no "pickerCuration" anywhere in
 *    project/src (the curation data is unread by
 *    construction — no reader exists);
 *  - the replacement surface exists: NovaSettingsPicker
 *    with pickerPage, the offerability seam, and the
 *    setPick-only write door.
 *
 * Usage: Vc89PickerFixture <tempdir> <treeRoot>
 * (a single argument is also accepted and read as treeRoot)
 */
object Vc89PickerFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    /** Kotlin/Java source with comments removed (string/char
     *  literals preserved) — the vc93 census idiom, so prose
     *  mentioning a struck name cannot fool the census. */
    private fun stripComments(src: String): String {
        val out = StringBuilder()
        var i = 0
        var state = 0 // 0 code, 1 string, 2 char, 3 line comment, 4 block comment
        while (i < src.length) {
            val c = src[i]
            val n = if (i + 1 < src.length) src[i + 1] else ' '
            when (state) {
                0 -> when {
                    c == '"' -> { state = 1; out.append(c) }
                    c == '\'' -> { state = 2; out.append(c) }
                    c == '/' && n == '/' -> { state = 3; i++ }
                    c == '/' && n == '*' -> { state = 4; i++ }
                    else -> out.append(c)
                }
                1 -> {
                    out.append(c)
                    if (c == '\\') { if (i + 1 < src.length) { out.append(src[i + 1]); i++ } }
                    else if (c == '"') state = 0
                }
                2 -> {
                    out.append(c)
                    if (c == '\\') { if (i + 1 < src.length) { out.append(src[i + 1]); i++ } }
                    else if (c == '\'') state = 0
                }
                3 -> if (c == '\n') { state = 0; out.append(c) }
                4 -> if (c == '*' && n == '/') { state = 0; i++ }
            }
            i++
        }
        return out.toString()
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(if (args.size >= 2) args[1] else args[0])
        val agentDir = File(root, "project/src/com/nova/agent")
        val allSrc = agentDir.listFiles { f -> f.extension == "kt" || f.extension == "java" }
            ?.joinToString("\n") { stripComments(it.readText()) } ?: ""

        check(
            "vc89 picker (vc118 removal census): NovaModelPicker.kt is absent — the composer sheet is removed as a pick surface",
            !File(agentDir, "NovaModelPicker.kt").exists()
        )
        check(
            "vc89 picker (vc118 removal census): no production source names the sheet or its switcher",
            !allSrc.contains("NovaModelPicker") && !allSrc.contains("SWITCHER_CHIPS")
        )
        check(
            "vc89 picker (vc118 removal census): pin/hide curation is gone with the sheet (R6) — no production reader of pickerCuration exists; the stored data stays unread",
            !allSrc.contains("pickerCuration") && !allSrc.contains("PickerCuration")
        )
        check(
            "vc89 picker (vc118 removal census): manual model entry is gone with the sheet (R6) — no production source carries its door",
            !allSrc.contains("Type a model id yourself")
        )
        val picker = File(agentDir, "NovaSettingsPicker.kt").let { if (it.isFile) it.readText() else "" }
        check(
            "vc89 picker (vc118 replacement): the Settings picker page exists with the offerability seam and the setPick-only write door",
            picker.contains("fun pickerPage(") && picker.contains("fun offeredProviders(") &&
                picker.contains("NovaBrains.setPick(")
        )

        if (failures > 0) {
            println("VC89-PICKER: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC89-PICKER: ALL PASS")
    }
}
