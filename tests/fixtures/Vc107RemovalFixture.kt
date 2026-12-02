package com.nova.agent

import java.io.File

/**
 * Vc107RemovalFixture — host proof for vc107 / Nova v15.5.20,
 * the removal pins (INSPECTION-AND-DESIGN §6): the Termux
 * bridge, the permission door and the terminal panel are
 * REMOVED ENTIRE, and no door back to them remains.
 *
 * Pins:
 *  1. Class absence: NovaTermuxBridge.kt,
 *     NovaTermuxResultService.kt, NovaPermDoor.kt,
 *     NovaTerminalPanel.kt and NovaTerminalNova.kt do not
 *     exist in the production source tree.
 *  2. Reference absence (code, comments stripped — the
 *     Vc90 census idiom): no production .kt/.java file's
 *     CODE names NovaTermuxBridge, NovaTermuxResultService,
 *     NovaPermDoor, NovaTerminalPanel, NovaTerminalNova or
 *     NovaTermuxCore.
 *  3. com.termux: absent from the manifest entire, and in
 *     production CODE confined to exactly ONE named data
 *     seat — NovaLinuxCore.BAKED_PREFIX (the baked build
 *     prefix the payload was assembled under; the
 *     adaptation SOURCE string her extractor rewrites
 *     FROM, never a door TO an outside app). No other
 *     file's code carries it.
 *     GATE CORRECTION, pre-freeze (vc137, 2026-11-21):
 *     this pin named TWO seats through vc127's freeze —
 *     BAKED_PREFIX plus NovaFirstRun's TERMUX_HOME /
 *     TERMUX_ROOT migration constants. vc137's Termux
 *     purge (Amendment 3) deletes the FirstRun constants
 *     entire: the migration no longer matches stored
 *     paths against the dead package's seats — any stored
 *     cwd outside the Linux home re-roots to the home.
 *     The pin follows the purge: one seat, NovaLinux.kt.
 *  4. RUN_COMMAND: no occurrence in production CODE
 *     (comments stripped) and none in the manifest — the
 *     permission, its request code and its result service
 *     are gone, not merely unused.
 *  5. Shipped-docs census: files under assets/docs that
 *     mention Termux (case-insensitive) are confined to
 *     the allowed set named here explicitly —
 *     updates.md (history: the vc73–vc104 entries stay
 *     history, the v15.5.20 entry names the retirement)
 *     and legal.md (licence-table package names only:
 *     the closure's packages come from the Termux
 *     repository and several package NAMES carry it —
 *     termux-tools, termux-exec, termux-core, termux-am,
 *     termux-am-socket). Any third file fails.
 *     GATE CORRECTION, pre-freeze (vc137, 2026-11-21,
 *     the F-04 ruling): linux.md stood in this set
 *     through vc127's freeze for its repository-
 *     provenance sentence; vc137's purge (D-12) rewrites
 *     that prose truthfully without the name, and the
 *     census of record at the freeze is exactly
 *     {updates.md, legal.md} — history and functional
 *     package names stand, present-tense prose does not.
 *  6. build.sh: the shipped-dex marker census requires
 *     NovaLinux and no longer requires NovaTermuxBridge.
 *  7. The pivot: NovaPivot.Wall carries NO Termux kind and
 *     exactly the three Linux kinds (LINUX_NOT_SET_UP,
 *     LINUX_SETUP_FAILED, LINUX_ENGINE_KILLED);
 *     NovaTurnWall's code carries no TERMUX wall kind.
 *
 * Usage: Vc107RemovalFixture <tempdir> <treeRoot>
 */
object Vc107RemovalFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, cond: Boolean, detail: Any? = "") {
        if (cond) {
            passes++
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
        val srcDir = File(root, "project/src/com/nova/agent")
        check("vc107 removal: src tree exists at project/src/com/nova/agent/", srcDir.isDirectory)
        if (!srcDir.isDirectory) {
            println("VC107-REMOVAL: $passes passed, $failures failed")
            kotlin.system.exitProcess(1)
        }
        val files = srcDir.listFiles()
            ?.filter { it.name.endsWith(".kt") || it.name.endsWith(".java") }
            ?.sortedBy { it.name } ?: emptyList()
        val codeByFile = files.associate { it.name to stripComments(it.readText()) }
        val allCode = codeByFile.values.joinToString("\n")

        // 1. class absence
        for (gone in listOf(
            "NovaTermuxBridge.kt", "NovaTermuxResultService.kt", "NovaPermDoor.kt",
            "NovaTerminalPanel.kt", "NovaTerminalNova.kt"
        )) {
            check("vc107 removal: $gone is absent from production source", !File(srcDir, gone).exists())
        }

        // 2. reference absence in code
        for (sym in listOf(
            "NovaTermuxBridge", "NovaTermuxResultService", "NovaPermDoor",
            "NovaTerminalPanel", "NovaTerminalNova", "NovaTermuxCore"
        )) {
            check(
                "vc107 removal: no production code names $sym",
                !allCode.contains(sym),
                codeByFile.filter { it.value.contains(sym) }.keys.toString()
            )
        }

        // 3. com.termux confinement
        val manifestFile = File(root, "project/AndroidManifest.xml")
        val manifest = if (manifestFile.isFile) manifestFile.readText() else ""
        check(
            "vc107 removal: the manifest carries no com.termux (queries entry, RUN_COMMAND uses-permission and result service all removed)",
            manifest.isNotEmpty() && !manifest.contains("com.termux")
        )
        val termuxCodeFiles = codeByFile.filter { it.value.contains("com.termux") }.keys
        check(
            "vc107 removal: com.termux in production code is confined to the one named data seat (NovaLinux.kt's BAKED_PREFIX; vc137 purge — NovaFirstRun's seats deleted)",
            termuxCodeFiles == setOf("NovaLinux.kt"),
            termuxCodeFiles.toString()
        )
        check(
            "vc107 removal: NovaLinux's one com.termux seat is BAKED_PREFIX, the adaptation source string",
            (codeByFile["NovaLinux.kt"] ?: "").split("com.termux").size - 1 == 1 &&
                (codeByFile["NovaLinux.kt"] ?: "").contains("BAKED_PREFIX")
        )

        // 4. RUN_COMMAND
        check(
            "vc107 removal: no RUN_COMMAND in production code (comments stripped)",
            !allCode.contains("RUN_COMMAND"),
            codeByFile.filter { it.value.contains("RUN_COMMAND") }.keys.toString()
        )
        check(
            "vc107 removal: no RUN_COMMAND in the manifest",
            !manifest.contains("RUN_COMMAND")
        )

        // 5. shipped-docs census
        // vc139 RE-PIN, pre-freeze (the documents tree): the
        // census walks the whole tree recursively (the docs no
        // longer sit flat), and the allowed set gains
        // suite-map.md — the GENERATED battery map, whose
        // Termux mentions are the removal suites' own
        // descriptions (the vc81/vc107 census lines): historical
        // record of the removal itself, the same standing as
        // updates.md's history. Every maintained document at
        // every branch stays confined as before.
        val docsDir = File(root, "project/assets/docs")
        val allowed = setOf("updates.md", "legal.md", "suite-map.md")
        val mentioning = docsDir.walkTopDown()
            .filter { it.isFile && it.name.endsWith(".md") }
            .filter { it.readText().contains("termux", ignoreCase = true) }
            .map { it.name }.toSet()
        check(
            "vc107 removal: shipped-docs Termux mentions are confined to the named allowed set (updates.md history + legal.md package names + suite-map.md removal-suite descriptions; vc137 F-04 — linux.md purged)",
            mentioning == allowed, mentioning.toString()
        )

        // 6. build.sh dex marker
        val buildSh = File(root, "build.sh").let { if (it.isFile) it.readText() else "" }
        check(
            "vc107 removal: build.sh's dex marker census requires NovaLinux (the shipped builder machinery)",
            buildSh.contains("NovaLinux") &&
                Regex("""for s in [^;]*NovaLinux""").containsMatchIn(buildSh)
        )
        check(
            "vc107 removal: build.sh's dex marker census no longer requires NovaTermuxBridge",
            !Regex("""for s in [^;]*NovaTermuxBridge""").containsMatchIn(buildSh)
        )

        // 7. the pivot table
        val wallNames = NovaPivot.Wall.values().map { it.name }
        check(
            "vc107 removal: NovaPivot contains no Termux wall kinds and exactly the three Linux kinds",
            wallNames.none { it.contains("TERMUX") } &&
                wallNames.count { it.startsWith("LINUX_") } == 3 &&
                wallNames.containsAll(listOf("LINUX_NOT_SET_UP", "LINUX_SETUP_FAILED", "LINUX_ENGINE_KILLED")),
            wallNames.toString()
        )
        check(
            "vc107 removal: NovaTurnWall's code carries no TERMUX wall kind",
            !(codeByFile["NovaTurnWall.kt"] ?: "").contains("TERMUX")
        )

        println("VC107-REMOVAL: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
        println("VC107-REMOVAL FIXTURE: ALL PASS")
    }
}
