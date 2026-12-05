package com.nova.agent

import java.io.File

// VC209 — SECTION 2 fixture: SHE LEARNS HER SOURCE, HER
// FRAMEWORK AND ALL COMPONENTS (owner order 2026-11-30:
// "she have to be able to learn her source code so she
// can know what's the fix" / "She needs to know her
// framework and all components.").
//
// What stands proven here:
//   - the study distillation: a file's road comes from
//     its own header, its declarations and heal stages
//     are read off its text;
//   - the incremental pass: a fixture source tree files
//     one note per file on the first pass, re-studies
//     ONLY the changed file on the second, and nothing
//     on the third — fingerprint discipline, in-hand;
//   - the censuses: the parsers over her real carried
//     texts (NovaBrains / NovaConnectors / NovaSettings /
//     the manifest she ships) return EXACTLY the runtime
//     censuses — the learned roster cannot drift from
//     the shipped composition because both sides are
//     measured here against each other;
//   - the diagnosis: a staged break in a named area
//     produces a report naming that area's owning file,
//     its connections, a likely cause and a fix; a staged
//     component break names the component + its
//     connections; an unlocatable break gains nothing;
//   - the line: the pure core holds no file-writing code
//     and names no self-modification surface; the heal
//     shell's study leg is wired on the quiet cadence.

object SelfKnowledgeFixture {

private var failures = 0
private var checks = 0
private var root = "."

private fun check(name: String, cond: Boolean, detail: String = "") {
    checks++
    if (!cond) {
        failures++
        println("FAIL: $name ${if (detail.isNotEmpty()) "— $detail" else ""}")
    } else {
        println("ok: $name")
    }
}

private fun eq(name: String, got: Any?, want: Any?) =
    check(name, got == want, "got=$got want=$want")

private fun src(path: String): String {
    val f = File(root, "project/src/com/nova/agent/$path")
    return if (f.isFile) f.readText() else ""
}

/** An independent manifest-component count for the
 *  census cross-check: a line scanner, deliberately NOT
 *  the core's regex — the two methods must agree. */
private fun independentManifestCount(manifest: String): Int {
    var n = 0
    var inTag = false
    var tag = ""
    for (line in manifest.lines()) {
        val t = line.trim()
        if (!inTag) {
            for (k in listOf("<activity", "<service", "<receiver", "<provider")) {
                if (t.startsWith(k)) {
                    inTag = true
                    tag = t
                    break
                }
            }
        } else {
            tag += " " + t
        }
        if (inTag && tag.contains("android:name=")) {
            n++
            inTag = false
            tag = ""
        } else if (inTag && t.endsWith(">") && !tag.contains("android:name=")) {
            inTag = false
            tag = ""
        }
    }
    return n
}

@JvmStatic
fun main(args: Array<String>) {
    root = args.getOrElse(1) { "." }

    // ---------- fingerprints ----------
    eq(
        "fingerprint: the sha-256 of abc",
        NovaSelfKnowledge.fingerprint("abc"),
        "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"
    )

    // ---------- the study distillation ----------
    val sample = """
        package com.nova.agent

        /**
         * NovaDemo — the demo road. It carries demo work
         * from the chat to the workshop and back. Detail
         * beyond the road lives in the body.
         */
        object NovaDemo {
            fun run() {
                journal("demo-stage", "a demo line")
            }
        }
    """.trimIndent()
    val study = NovaSelfKnowledge.studyFile("src/com/nova/agent/NovaDemo.kt", sample)
    eq("study: the simple name", study.name, "NovaDemo.kt")
    check("study: the road is the header's first sentences",
        study.road.contains("the demo road") && study.road.contains("back"), study.road)
    check("study: declarations read", study.declarations.contains("NovaDemo"), study.declarations.toString())
    check("study: stages read", study.stages.contains("demo-stage"), study.stages.toString())
    val note = NovaSelfKnowledge.noteFor(study, listOf("NovaOther.kt"))
    check("note: names the file and its source", note.l0 == "NovaDemo.kt" && note.source.contains("NovaDemo.kt"))
    check("note: names its connections", note.body.contains("NovaOther.kt"))
    check("note: states the line", note.body.contains("I do not rewrite it"))

    // ---------- the incremental pass over a fixture tree ----------
    val treeV1 = mapOf(
        "src/NovaOne.kt" to sample,
        "src/NovaTwo.kt" to sample.replace("NovaDemo", "NovaTwo").replace("demo-stage", "two-stage")
    )
    val pass1 = NovaSelfKnowledge.studyPass(treeV1, emptyMap())
    eq("pass 1: every file files a note", pass1.notes.size, 2)
    eq("pass 1: the index covers the tree", pass1.newIndex.keys, treeV1.keys)
    val treeV2 = treeV1 + ("src/NovaOne.kt" to (sample + "\n// a changed line\n"))
    val pass2 = NovaSelfKnowledge.studyPass(treeV2, pass1.newIndex)
    eq("pass 2: only the changed file re-studies", pass2.notes.size, 1)
    eq("pass 2: the re-studied file is the changed one", pass2.notes.first().l0, "NovaOne.kt")
    val pass3 = NovaSelfKnowledge.studyPass(treeV2, pass2.newIndex)
    eq("pass 3: an unchanged tree studies nothing", pass3.notes.size, 0)

    // ---------- the censuses, against the runtime ones ----------
    val brainsText = src("NovaBrains.kt")
    val parsedTools = NovaSelfKnowledge.parseToolNames(brainsText)
    eq("census: parsed tools == runtime tools (count)", parsedTools.size, NovaBrains.ALL_TOOL_NAMES.size)
    eq("census: parsed tools == runtime tools (set)", parsedTools.toSet(), NovaBrains.ALL_TOOL_NAMES.toSet())
    val tilesText = src("NovaConnectors.kt")
    val parsedTiles = NovaSelfKnowledge.parseTiles(tilesText)
    eq("census: parsed tiles == runtime tiles (count)", parsedTiles.size, NovaConnectors.TILES.size)
    eq("census: parsed tile ids == runtime tile ids",
        parsedTiles.map { it.first }.toSet(), NovaConnectors.TILES.map { it.id }.toSet())
    val settingsText = src("NovaSettings.kt")
    val parsedCats = NovaSelfKnowledge.parseCategoryIds(settingsText)
    eq("census: parsed categories == runtime categories (count)", parsedCats.size, NovaSettings.CATEGORIES.size)
    eq("census: parsed category ids == runtime category ids",
        parsedCats.toSet(), NovaSettings.CATEGORIES.map { it.key }.toSet())
    val manifestText = try {
        File(root, "project/AndroidManifest.xml").readText()
    } catch (e: Exception) {
        ""
    }
    val parsedManifest = NovaSelfKnowledge.parseManifestComponents(manifestText)
    eq("census: parsed manifest components == the independent count",
        parsedManifest.size, independentManifestCount(manifestText))
    check("census: the manifest parse is not empty", parsedManifest.isNotEmpty())

    // ---------- the roster equals the shipped census ----------
    val studies = listOf(study, NovaSelfKnowledge.studyFile("src/NovaTwo.kt", treeV1.getValue("src/NovaTwo.kt")))
    val roster = NovaSelfKnowledge.roster(
        brainsText, tilesText, settingsText, manifestText,
        studies, mapOf("NovaDemo.kt" to listOf("NovaTwo.kt"), "NovaTwo.kt" to listOf("NovaDemo.kt"))
    )
    eq("roster: tool entries == the tool census", roster.count { it.kind == "tool" }, NovaBrains.ALL_TOOL_NAMES.size)
    eq("roster: connector entries == the tile census", roster.count { it.kind == "connector" }, NovaConnectors.TILES.size)
    eq("roster: settings entries == the category census", roster.count { it.kind == "settings" }, NovaSettings.CATEGORIES.size)
    eq("roster: manifest entries == the manifest census",
        roster.count { it.kind.startsWith("manifest:") }, parsedManifest.size)
    eq("roster: source-file entries == the studies", roster.count { it.kind == "source file" }, studies.size)

    // ---------- the framework map ----------
    val framework = NovaSelfKnowledge.frameworkText(
        listOf(
            NovaSelfKnowledge.FileStudy("src/NovaLinux.kt", "NovaLinux.kt", "Her Linux runs her tools.", emptyList(), emptyList()),
            NovaSelfKnowledge.FileStudy("src/NovaChat.kt", "NovaChat.kt", "The chat turn runs here.", emptyList(), emptyList())
        )
    )
    check("framework: names her areas", framework.contains("Her Linux and the build roads") && framework.contains("The turn and her loop"))
    check("framework: names the loop she runs", framework.contains("unified loop"))

    // ---------- the diagnosis ----------
    val diagStudies = listOf(
        NovaSelfKnowledge.FileStudy(
            "src/NovaLinux.kt", "NovaLinux.kt", "Her Linux runs her tools and her builder.",
            listOf("NovaLinux"), listOf("linux-exec-bits")
        )
    )
    val diagRoster = listOf(
        NovaSelfKnowledge.Component("NovaLinux.kt", "source file", "Her Linux runs her tools and her builder.", listOf("NovaSelfHeal.kt")),
        NovaSelfKnowledge.Component("com.nova.agent.NovaWorkService", "manifest:service", "a service Android runs for her", listOf("NovaWorkService.kt"))
    )
    val stagedBreak = NovaSelfKnowledge.diagnosisAppendix(
        "linux-exec-bits",
        "Her packaging tools lost their exec bits, so a build step could not run.",
        diagStudies, diagRoster
    )
    check("diagnosis: names the owning file", stagedBreak.contains("NovaLinux.kt"), stagedBreak)
    check("diagnosis: names its connections", stagedBreak.contains("NovaSelfHeal.kt"), stagedBreak)
    check("diagnosis: names a fix", stagedBreak.contains("The fix:"), stagedBreak)
    check("diagnosis: distinguishes limited self-build from a complete Nova rebuild",
        stagedBreak.contains("cannot currently build the complete Nova module") &&
            stagedBreak.contains("trusted workshop build and lineage-signing road"), stagedBreak)
    val componentBreak = NovaSelfKnowledge.diagnosisAppendix(
        "",
        "com.nova.agent.NovaWorkService stopped and her scheduled work did not run.",
        diagStudies, diagRoster
    )
    check("diagnosis: a component break names the component", componentBreak.contains("com.nova.agent.NovaWorkService"), componentBreak)
    check("diagnosis: a component break names its connections", componentBreak.contains("NovaWorkService.kt"), componentBreak)
    eq(
        "diagnosis: an unlocatable break gains nothing",
        NovaSelfKnowledge.diagnosisAppendix("", "Something somewhere is wrong in a way with no names in it.", diagStudies, diagRoster),
        ""
    )

    // ---------- the line: absence pins ----------
    val core = src("NovaSelfKnowledge.kt")
    check("absence: the core holds no file writing", !core.contains("writeText") && !core.contains("FileOutputStream"))
    check("absence: the core names no self-modification surface",
        !core.contains("NovaSelfMaintain") && !core.contains("NovaSelfEvolve") && !core.contains("refuseOwnPackage"))
    val heal = src("NovaSelfHeal.kt")
    check("shell: the study leg stands", heal.contains("fun checkSourceStudy("))
    check("shell: the study leg rides the device-check cadence", heal.contains("checkSourceStudy(it)"))
    check("shell: defect reports gain the diagnosis", heal.contains("withDiagnosis("))
    check("shell: the filing basis stands", src("NovaLearn.kt").contains("SELF_STUDY"))

    println("SelfKnowledgeFixture: $checks checks, $failures failures")
    if (failures > 0) kotlin.system.exitProcess(1)
}
}
