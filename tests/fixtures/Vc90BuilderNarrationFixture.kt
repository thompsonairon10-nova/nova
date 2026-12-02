package com.nova.agent

import java.io.File

/**
 * Vc90BuilderNarrationFixture — host proof for vc90
 * Change 1 (owner device report 2026-11-18 20:21 EST):
 * the builder-setup narration reads the builder's LIVE
 * state and speaks the TRUE next step — she drives the
 * setup herself and never hands him an errand list.
 *
 * vc107 REWRITE (pre-freeze, design §6): the narration's
 * subject changed engines. W3a replaced
 * builderNarration / phoneBuilderStateLine's Termux
 * states with the NovaLinux ladder lines, and
 * NovaPermDoor is DELETED entire. Dispositions:
 *  - Legs whose subject was NovaPermDoor (the (c)
 *    pop-up-mechanism legs, the (d) census exception for
 *    the door's PERMANENT cure) DIE WITH THE DOOR —
 *    there is no permission to diagnose, request or be
 *    answered any more; the mechanism they pinned is
 *    deleted, and vc107-removal-check pins its absence.
 *  - Legs whose subject is the narration itself are
 *    REWRITTEN below against the inside engine: every
 *    ladder state's shipped line (NovaChatDoors
 *    .builderNarration over NovaLinuxCore.BuilderState),
 *    the she-drives form, and the census in its inverted
 *    vc107 form: no shipped code carries the stale
 *    outside-builder forms (F-Droid direction, Termux:API
 *    install step, "Additional permissions" grant path,
 *    a runtime RUN_COMMAND request) ANYWHERE — the
 *    vc102-era exception seat (NovaPermDoor) is gone, so
 *    the exception is gone with it.
 *  - The panel-mirror leg (b) DIES WITH THE PANEL
 *    (NovaTerminalPanel deleted in vc107); the narration
 *    has exactly one seat now, NovaChatDoors.
 *
 * What this does NOT prove: the setup as it runs on his
 * phone — first-run extraction + self-test is DEVICE
 * PROOF, owed by vc107's fence.
 *
 * Usage: Vc90BuilderNarrationFixture <tempdir> <treeRoot>
 */
object Vc90BuilderNarrationFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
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
        check("T0 src tree exists at project/src/com/nova/agent/", srcDir.isDirectory)
        if (!srcDir.isDirectory) {
            println("Vc90BuilderNarrationFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        fun codeOf(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) stripComments(f.readText()) else ""
        }
        val allCode = StringBuilder()
        srcDir.listFiles()?.filter { it.name.endsWith(".kt") || it.name.endsWith(".java") }?.sortedBy { it.name }?.forEach {
            allCode.append(stripComments(it.readText())).append('\n')
        }
        val code = allCode.toString()

        // ---------- (a) the shipped words (the ladder lines) ----------
        val notSetUp = NovaChatDoors.builderNarration(NovaLinuxCore.BuilderState.NOT_SET_UP)
        check("(a) NOT_SET_UP: she drives it, the builder is a Linux inside this app, and the ask is one chat sentence — no errand list, no other app",
            notSetUp.contains("I'm driving the Phone builder setup from here") &&
                notSetUp.contains("my builder is a Linux inside this app") &&
                notSetUp.contains("Say “run the phone builder setup” and I'll do exactly that") &&
                !notSetUp.contains("F-Droid") && !notSetUp.contains("Termux"))
        check("(a) SETTING_UP: the unpack is named as hers, in her storage",
            NovaChatDoors.builderNarration(NovaLinuxCore.BuilderState.SETTING_UP)
                .contains("My Linux is being unpacked into my storage right now"))
        val setupFailed = NovaChatDoors.builderNarration(NovaLinuxCore.BuilderState.SETUP_FAILED)
        check("(a) SETUP_FAILED: the diagnosis is in the setup job's own record, the re-run is hers, and no outside step is named",
            setupFailed.contains("My Linux didn't pass its self-test") &&
                setupFailed.contains("the setup job recorded exactly where it failed") &&
                setupFailed.contains("there's no outside step waiting on you"))
        check("(a) NO_ANSWER: she probes again herself and reads the answer here",
            NovaChatDoors.builderNarration(NovaLinuxCore.BuilderState.NO_ANSWER)
                .contains("I'll probe again and read its answer myself here"))
        check("(a) READY: nothing is missing, builds run from chat inside her own Linux, his only tap is the final install prompt",
            NovaChatDoors.builderNarration(NovaLinuxCore.BuilderState.READY).let { r ->
                r.contains("Nothing is missing") && r.contains("inside my own Linux") &&
                    r.contains("your only tap in a build is the final install prompt")
            })
        check("(a) BUILD_KILLED: the switches are Android's and his to flip, walked one at a time in chat, starting with battery Unrestricted",
            NovaChatDoors.builderNarration(NovaLinuxCore.BuilderState.BUILD_KILLED).let { r ->
                r.contains("set Nova's battery to Unrestricted") &&
                    r.contains("I'll walk you through them one at a time in this chat")
            })
        check("(a) BUILD_EMPTY: an empty result is never called finished",
            NovaChatDoors.builderNarration(NovaLinuxCore.BuilderState.BUILD_EMPTY)
                .contains("I won't call it finished"))
        check("(a) the state line seam reads the ladder (phoneBuilderStateLine's form: userText of the live state)",
            codeOf("NovaChatDoors.kt").contains("NovaLinuxCore.userText(NovaLinux.currentState(") &&
                codeOf("NovaChatDoors.kt").contains("fun builderNarration(state: NovaLinuxCore.BuilderState)"))

        // ---------- (c) the mechanism, vc107 form ----------
        // (The vc90/vc102 pop-up mechanism legs die with
        // NovaPermDoor — see the header. What stands in
        // their place: the doors read the ladder and submit
        // to NovaLinux; there is no permission request
        // anywhere in the mechanism.)
        val doors = codeOf("NovaChatDoors.kt")
        val act = codeOf("NovaMainActivity.kt")
        check("(c) the doors submit setup/build/term to NovaLinux and gate on its ladder — no permission door anywhere in the file",
            doors.contains("NovaLinux.submitSetup(ctx)") &&
                doors.contains("NovaLinux.submitBuild(ctx") &&
                doors.contains("NovaLinux.submitTermCommand(ctx") &&
                !doors.contains("NovaPermDoor") && !doors.contains("requestTermuxPermission"))
        check("(c) the host carries no Termux permission plumbing (no 9021 code, no door delegation, no runtime RUN_COMMAND request)",
            !act.contains("9021") && !act.contains("NovaPermDoor") &&
                !act.contains("com.termux.permission.RUN_COMMAND") &&
                !code.contains("RUN_COMMAND"))
        val manifest = File(root, "project/AndroidManifest.xml")
        check("(c) the manifest declares no RUN_COMMAND permission and no com.termux queries entry",
            manifest.isFile && !manifest.readText().contains("RUN_COMMAND") &&
                !manifest.readText().contains("com.termux"))

        // ---------- (d) whole-tree census (vc107 inverted form) ----------
        for (stale in listOf("F-Droid", "Termux:API", "Additional permissions")) {
            check("(d) census: no shipped code carries the stale form: $stale", !code.contains(stale))
        }
        check("(d) census: the deleted machinery is named nowhere in shipped code (bridge, result service, permission door, panel)",
            !code.contains("NovaTermuxBridge") && !code.contains("NovaTermuxResultService") &&
                !code.contains("NovaPermDoor") && !code.contains("NovaTerminalPanel"))

        println("Vc90BuilderNarrationFixture: " + if (failures == 0) "ALL PASS" else "$failures FAILURES")
        kotlin.system.exitProcess(if (failures == 0) 0 else 1)
    }
}
