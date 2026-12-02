package com.nova.agent

import java.io.File

/**
 * SourceWorkFixture — vc211 §D (owner steer, 2026-11-30
 * 19:17 EST): HER SOURCE WORKSHOP — debugging only. A
 * writable copy of her carried source in her Linux home;
 * she writes and edits only; sessions file as diff +
 * note cabinet records.
 *
 *  D1  Unpack: the work copy is derived from the
 *      pristine tree — every file, byte-identical — and
 *      the copy operation never modifies the pristine
 *      tree (hashes before = hashes after).
 *  D2  The marker carries the bundle's identity in the
 *      source-marker grammar; a marker of another build
 *      does not read as current.
 *  D3  An edit lands in the work copy ONLY: after an
 *      edit, the work file differs and the pristine file
 *      is byte-identical to before.
 *  D4  The diff names the change against the pristine
 *      source: a changed text file carries its - / +
 *      lines; added and removed files carry their facts;
 *      an untouched tree diffs empty.
 *  D5  The session note files the purpose + the changes
 *      + the diff, and closes with the hand-off truth:
 *      edited text only, nothing compiled / signed /
 *      packaged / installed.
 *  D6  The chat grammar is the two doors and nothing
 *      wider: open (with an optional purpose) and file.
 *  D7  No build path: the workshop's source carries no
 *      compile / sign / package / install machinery for
 *      her own package — no such API is named in it.
 *  D8  The doors are wired in NovaChatDoors, and the
 *      standing line rides NovaContext.
 *
 * Usage: SourceWorkFixture <tempdir> <tree-root>
 */
object SourceWorkFixture {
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

    private fun write(f: File, text: String) {
        f.parentFile?.mkdirs()
        f.writeText(text, Charsets.UTF_8)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val tmp = File(args[0]).apply { mkdirs() }
        val pristine = File(tmp, "source")
        val work = File(tmp, "home/nova-source-work")
        write(File(pristine, "src/Alpha.kt"), "line one\nline two\nline three\n")
        write(File(pristine, "src/Beta.kt"), "beta stays\n")
        write(File(pristine, "res/blob.bin"), "binary-ish-bytes")
        val pristineHashes = NovaSourceWorkCore.treeFiles(pristine)
            .mapValues { NovaSourceWorkCore.sha256Of(it.value) }

        // ---- D1: unpack derives the copy, pristine untouched ----
        val count = NovaSourceWorkCore.copyTreeRaw(pristine, work)
        check("D1 the copy carries every pristine file", count == 3 &&
            NovaSourceWorkCore.treeFiles(work).keys == pristineHashes.keys,
            "count=$count")
        check("D1 the copy is byte-identical at unpack",
            NovaSourceWorkCore.treeFiles(work).all { (rel, f) ->
                NovaSourceWorkCore.sha256Of(f) == pristineHashes[rel]
            })
        check("D1 the copy never modified the pristine tree",
            NovaSourceWorkCore.treeFiles(pristine).all { (rel, f) ->
                NovaSourceWorkCore.sha256Of(f) == pristineHashes[rel]
            })

        // ---- D2: the marker ----
        val marker = NovaSourceWorkCore.markerText(211, "f".repeat(64), "fix the export leg", 1764500000000L)
        check("D2 a marker of this bundle reads current",
            NovaSourceWorkCore.markerCurrent(marker, 211, "f".repeat(64)))
        check("D2 a marker of another build does not read current",
            !NovaSourceWorkCore.markerCurrent(marker, 210, "f".repeat(64)))
        check("D2 the marker carries the session's purpose",
            NovaSourceWorkCore.markerPurpose(marker) == "fix the export leg")

        // ---- D4 (empty first): an untouched copy diffs empty ----
        check("D4 an untouched work copy diffs empty",
            NovaSourceWorkCore.diffTrees(pristine, work).isEmpty())

        // ---- D3: the edit lands in the work copy only ----
        write(File(work, "src/Alpha.kt"), "line one\nline two changed\nline three\nline four added\n")
        write(File(work, "src/Gamma.kt"), "gamma is new\n")
        File(work, "src/Beta.kt").delete()
        val workAlpha = File(work, "src/Alpha.kt").readText(Charsets.UTF_8)
        check("D3 the edit stands in the work copy", workAlpha.contains("line two changed"))
        check("D3 the pristine file is byte-identical after the edit",
            NovaSourceWorkCore.sha256Of(File(pristine, "src/Alpha.kt")) == pristineHashes["src/Alpha.kt"] &&
                NovaSourceWorkCore.sha256Of(File(pristine, "src/Beta.kt")) == pristineHashes["src/Beta.kt"])

        // ---- D4: the diff ----
        val changes = NovaSourceWorkCore.diffTrees(pristine, work)
        val byRel = changes.associateBy { it.rel }
        check("D4 all three changes are named",
            byRel.keys == setOf("src/Alpha.kt", "src/Beta.kt", "src/Gamma.kt"), byRel.keys.toString())
        val alphaDiff = byRel["src/Alpha.kt"]?.diff ?: ""
        check("D4 the changed text file carries its - / + lines",
            alphaDiff.contains("- line two") && alphaDiff.contains("+ line two changed") &&
                alphaDiff.contains("+ line four added"), alphaDiff.take(200))
        check("D4 the diff is headed pristine → workshop",
            alphaDiff.startsWith("--- pristine/src/Alpha.kt") && alphaDiff.contains("+++ workshop/src/Alpha.kt"))
        check("D4 added and removed files carry their facts",
            (byRel["src/Gamma.kt"]?.kind == "added") && (byRel["src/Beta.kt"]?.kind == "removed"))

        // ---- D5: the session note ----
        val (title, summary, body) = NovaSourceWorkCore.sessionNote(
            "fix the export leg", changes, "Nov 30, 2026 · 7:17 PM"
        )
        check("D5 the record is titled as a workshop session", title.contains("Source workshop session"))
        check("D5 the note carries the purpose", body.contains("Note: fix the export leg"))
        check("D5 the note carries the changes + the diff",
            body.contains("src/Alpha.kt") && body.contains("+ line two changed"))
        check("D5 the note closes with the hand-off truth",
            body.contains("edited text only") && body.contains("Nothing here was compiled, signed, packaged or installed"))
        check("D5 the summary names the shape", summary.contains("changed") && summary.contains("added"),
            summary)

        // ---- D6: the grammar ----
        check("D6 open parses, with its purpose",
            NovaSourceWorkCore.parseChatCommand("open my source workshop to fix the export leg") ==
                NovaSourceWorkCore.ChatCommand.Open("fix the export leg"))
        check("D6 bare open parses",
            NovaSourceWorkCore.parseChatCommand("source workshop") ==
                NovaSourceWorkCore.ChatCommand.Open(""))
        check("D6 file parses",
            NovaSourceWorkCore.parseChatCommand("file my source diff") ==
                NovaSourceWorkCore.ChatCommand.FileSession)
        check("D6 anything else falls through",
            NovaSourceWorkCore.parseChatCommand("build my source workshop app") ==
                NovaSourceWorkCore.ChatCommand.None &&
                NovaSourceWorkCore.parseChatCommand("open my source") ==
                NovaSourceWorkCore.ChatCommand.None)

        // ---- §E: the compile check ----
        // E1: the script's shape — the compiler pass only.
        val script = NovaSourceWorkCore.checkScript("abcdef012345")
        check("E1 the check runs the Kotlin compiler pass",
            script.contains("org.jetbrains.kotlin.cli.jvm.K2JVMCompiler") &&
                script.contains("platforms/android-35/android.jar") &&
                script.contains("kotlin-stdlib.jar"), script.take(200))
        check("E1 the baseline is keyed to the bundle + cached",
            script.contains("baseline-abcdef012345.txt") && script.contains("if [ ! -f"))
        check("E1 compiled classes are removed by the same pass",
            script.split("rm -rf \"\$CHECK/classes\"").size - 1 >= 2)
        val scriptBanned = listOf(".apk", "aapt", "apksigner", "zipalign", "apk-build", "d8.jar", "sign")
        val scriptFound = scriptBanned.filter { script.contains(it) }
        check("E1 no packaging/signing step or app file stands in the script",
            scriptFound.isEmpty(), "found=$scriptFound")

        // E2: error parsing.
        val sample = """
            com/nova/agent/NovaAlpha.kt:3:14: error: unresolved reference: frobnicate
            warning: something else
            com/nova/agent/NovaBeta.kt:27:5: error: type mismatch: inferred type is String but Int was expected
        """.trimIndent()
        val parsed = NovaSourceWorkCore.parseErrors(sample)
        check("E2 compiler errors parse with file + line + message",
            parsed.size == 2 && parsed[0].file.endsWith("NovaAlpha.kt") && parsed[0].line == 3 &&
                parsed[0].message.contains("frobnicate") && parsed[1].line == 27,
            parsed.toString())

        // E3: the delta — a deliberate error surfaces; a
        // standing error whose line moved does not.
        val standing = NovaSourceWorkCore.CompileError("com/nova/agent/NovaAlpha.kt", 10, "unresolved reference: coroutines")
        val baseline = listOf(standing)
        val workErrs = listOf(
            standing.copy(line = 42),
            NovaSourceWorkCore.CompileError("com/nova/agent/NovaBeta.kt", 7, "unresolved reference: frobnicate")
        )
        val delta = NovaSourceWorkCore.newErrors(baseline, workErrs)
        check("E3 the deliberate error surfaces in the delta",
            delta.size == 1 && delta[0].message.contains("frobnicate") && delta[0].line == 7,
            delta.toString())
        check("E3 a clean edit (baseline errors only) deltas empty",
            NovaSourceWorkCore.newErrors(baseline, listOf(standing.copy(line = 99))).isEmpty())

        // E4: the verdicts.
        val cleanVerdict = NovaSourceWorkCore.verdictText(emptyList(), 12, 12)
        check("E4 a clean verdict names the standing gap honestly",
            cleanVerdict.contains("CLEAN") && cleanVerdict.contains("pristine source too") &&
                cleanVerdict.contains("bundled libraries"), cleanVerdict.take(160))
        val errVerdict = NovaSourceWorkCore.verdictText(delta, 12, 14)
        check("E4 an error verdict names the error with file + line",
            errVerdict.contains("NovaBeta.kt:7") && errVerdict.contains("frobnicate"), errVerdict.take(200))
        check("E4 both verdicts close with the no-package truth",
            cleanVerdict.contains("nothing was packaged, signed or installed") &&
                errVerdict.contains("nothing was packaged, signed or installed"))

        // E5: the grammar.
        check("E5 the compile-check door parses",
            NovaSourceWorkCore.parseChatCommand("compile check my source workshop") ==
                NovaSourceWorkCore.ChatCommand.CompileCheck &&
                NovaSourceWorkCore.parseChatCommand("check my source workshop compiles") ==
                NovaSourceWorkCore.ChatCommand.CompileCheck)
        check("E5 a build ask is NOT the check door",
            NovaSourceWorkCore.parseChatCommand("compile my source workshop into an app") ==
                NovaSourceWorkCore.ChatCommand.None)

        // ---- §F: REMOVED (owner steers 8+9, 2026-11-30
        // 21:00 + 21:05 EST — "she has diff and terminal
        // already"): the diff_files tool, the shell cwd arg,
        // the terminal rooting and the show-diff door all
        // came out as duplications of her standing roads.
        // These legs prove the ABSENCE + what stands.
        val srcRoot = File(root, "project/src/com/nova/agent")
        val brainsSrc = File(srcRoot, "NovaBrains.kt").readText(Charsets.UTF_8)
        val workSrcF = File(srcRoot, "NovaSourceWork.kt").readText(Charsets.UTF_8)
        val doorsSrcF = File(srcRoot, "NovaChatDoors.kt").readText(Charsets.UTF_8)
        val linuxSrc = File(srcRoot, "NovaLinux.kt").readText(Charsets.UTF_8)
        check("F1 no diff_files tool anywhere in the roster or arrays",
            "diff_files" !in NovaBrains.ALL_TOOL_NAMES &&
                !brainsSrc.contains("oaDiffTool") && !brainsSrc.contains("gDiffTool"))
        check("F1 the roster tail is engines (64 tools — vc218 §ENGINE-WIRING appended the engines door at the end, standing append rule; the diff tool stays out per the leg above)",
            NovaBrains.ALL_TOOL_NAMES.last() == "engines" && NovaBrains.ALL_TOOL_NAMES.size == 64,
            NovaBrains.ALL_TOOL_NAMES.last())
        check("F2 no diffTwo / diff tool / show-diff door in the workshop",
            !workSrcF.contains("diffTwo") && !workSrcF.contains("runDiffTool") &&
                !workSrcF.contains("ShowDiff") && !workSrcF.contains("DIFF_DESC"))
        check("F2 the show-diff phrase is no door",
            NovaSourceWorkCore.parseChatCommand("diff my source workshop") ==
                NovaSourceWorkCore.ChatCommand.None)
        check("F3 no cwd arg on the shell tool, no work-area rooting",
            !NovaChatDoors.toolOaShell().toString().contains("\"cwd\"") &&
                !NovaChatDoors.toolGShell().toString().contains("\"cwd\"") &&
                !linuxSrc.contains("workAreaCwd") && !doorsSrcF.contains("rootChatTermAt"))
        check("F3 her standing diff machinery stands (§D's filed diff)",
            workSrcF.contains("fun diffTrees") && workSrcF.contains("fun lineDiff"))

        // F5: the own-package refusal still fires through
        // the standing pipeline's predicate (§F's removal
        // changes nothing at the fence).
        check("F5 the own-package refusal still fires",
            NovaSelfMaintain.refuseOwnPackage(NovaSelfMaintain.OWN_PACKAGE) != null &&
                NovaSelfMaintain.refuseOwnPackage("com.example.other") == null)

        // ---- D7/D8: source shape ----
        val workSrc = File(root, "project/src/com/nova/agent/NovaSourceWork.kt").readText(Charsets.UTF_8)
        val banned = listOf("apksigner", "aapt", "zipalign", "installApk", "build_app",
            "ProcessBuilder", "NovaAppBuild", "NovaSelfMaintain", "keystore")
        val found = banned.filter { workSrc.contains(it) }
        check("D7 no compile/sign/package/install machinery is named in the workshop", found.isEmpty(),
            "found=$found")
        val doorsSrc = File(root, "project/src/com/nova/agent/NovaChatDoors.kt").readText(Charsets.UTF_8)
        check("D8 the doors are wired in chat",
            doorsSrc.contains("NovaSourceWorkCore.parseChatCommand") &&
                doorsSrc.contains("NovaSourceWork.applyChatCommand"))
        val ctxSrc = File(root, "project/src/com/nova/agent/NovaContext.kt").readText(Charsets.UTF_8)
        check("D8 the standing line rides the prompt",
            ctxSrc.contains("Your source workshop (debugging only)"))

        println("SOURCE-WORK: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
