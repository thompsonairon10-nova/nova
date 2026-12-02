package com.nova.agent

import java.io.File

/**
 * Vc132WorkModeFixture — REWRITTEN at the mode's removal
 * (owner rider 2026-11-21 19:59 EST, folded into the
 * unified-loop build): the Plan/Build mode is REMOVED
 * entire — "Ok do it remove it cuz im good now". The
 * fixture keeps its name and suite identity
 * (vc132-workmode-check) as the record of the vc132 lane;
 * every gate leg of its freeze form is RETIRED with this
 * rewrite, and the legs below pin the ONE-MODE form that
 * replaced it:
 *
 *  (1) The mode is gone: no NovaWorkMode file, no
 *      "NovaWorkMode" reference anywhere in the source,
 *      no "workMode" seed in the store defaults.
 *  (2) The + menu carries no Plan row: the attach rows
 *      (Camera / Photos / Videos / Files) stand, and no
 *      mode row, label or flip exists in the activity.
 *  (3) A build-shaped job runs without any flip: the
 *      loop's classification classes it WORK at ingest,
 *      and the funnel's first checks are the loop's own
 *      doors (send door → step door → dispatch) with no
 *      mode refusal anywhere in NovaChat.
 *  (4) A send still classifies: an attachment send and a
 *      bare-link send are SEND_READ_ONLY (read and
 *      reported, never job-started); the classification
 *      door — not a mode — is what sorts sends from jobs.
 *  (5) Steps show whenever she works: no stepsDisplayOn
 *      predicate survives in the view or the activity.
 *  (6) The successor is named in the code: NovaLoop's
 *      refusal text carries no mode wording — there is no
 *      mode to flip; acting starts on a work word.
 */
object Vc132WorkModeFixture {

    private var checks = 0
    private var failures = 0

    private fun check(name: String, cond: Boolean, detail: Any? = "") {
        checks++
        if (cond) {
            println("  PASS $name")
        } else {
            failures++
            println("  FAIL $name  [$detail]")
        }
    }

    private lateinit var tree: File
    private lateinit var srcDir: File

    private fun src(name: String): String = File(srcDir, name).readText()

    // Six-pick freeze (2026-11-22): the doc() reader the L11 leg
    // below was written against in the six-pick lane's fixture —
    // carried into the merged fixture in this fixture's own
    // tree-rooted form so the leg compiles as written.
    private fun doc(name: String): String {
        val f = File(tree, "project/assets/docs/$name")
        return if (f.isFile) f.readText(Charsets.UTF_8) else ""
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        tree = File(if (args.size >= 2) args[1] else args[0])
        srcDir = File(tree, "project/src/com/nova/agent")
        check("T0 src tree exists at project/src/com/nova/agent/", srcDir.isDirectory)
        if (!srcDir.isDirectory) {
            println("VC132-WORKMODE: $checks checks, $failures failures")
            kotlin.system.exitProcess(1)
        }

        val activity = src("NovaMainActivity.kt")
        val chat = src("NovaChat.kt")
        val store = src("NovaStore.kt")
        val stepsView = src("NovaStepsView.kt")

        // ---------- (1) the mode is gone ----------
        check(
            "1.1 NovaWorkMode.kt does not exist",
            !File(srcDir, "NovaWorkMode.kt").exists()
        )
        val anyModeRef = srcDir.listFiles()?.any {
            it.isFile && it.extension == "kt" && it.readText().contains("NovaWorkMode")
        } ?: true
        check("1.2 no source file references NovaWorkMode", !anyModeRef)
        check(
            "1.3 the store seeds no workMode default",
            !store.contains("\"workMode\"")
        )

        // ---------- (2) no Plan row in the + menu ----------
        check(
            "2.1 the attach rows stand (Camera / Photos / Videos / Files)",
            activity.contains("\"Camera\"") && activity.contains("\"Photos\"") &&
                activity.contains("\"Videos\"") && activity.contains("\"Files\"")
        )
        check(
            "2.2 no mode row: no Plan mode label, no flip, no mode state in the activity",
            !activity.contains("\"Plan mode\"") && !activity.contains("flipTo") &&
                !activity.contains("workModeNow")
        )

        // ---------- (3) a build-shaped job runs without any flip ----------
        check(
            "3.1 build-shaped asks classify WORK at ingest (no flip exists to make)",
            NovaLoop.classifySend("build the book app", false, false) == NovaLoop.SendClass.WORK &&
                NovaLoop.classifySend("fix the crash in the terminal", false, false) == NovaLoop.SendClass.WORK &&
                NovaLoop.classifySend("set up linux", false, false) == NovaLoop.SendClass.WORK
        )
        val sendIdx = chat.indexOf("NovaLoop.sendRefusalFor(ctx.sendClass, call.name)")
        val doorIdx = chat.indexOf("NovaLoop.doorRefusalFor(ctx.loopDoorClosed, call.name)")
        val whenIdx = chat.indexOf("return when (call.name)", sendIdx)
        check(
            "3.2 the funnel's first checks are the loop's doors; no mode refusal in NovaChat",
            !chat.contains("NovaWorkMode") && sendIdx >= 0 && doorIdx > sendIdx && whenIdx > doorIdx,
            "send=$sendIdx door=$doorIdx when=$whenIdx"
        )

        // ---------- (4) a send still classifies ----------
        check(
            "4.1 an attachment send is read-only (read and reported, never job-started)",
            NovaLoop.classifySend("check for any ui issues", true, false) == NovaLoop.SendClass.SEND_READ_ONLY &&
                NovaLoop.classifySend("", true, false) == NovaLoop.SendClass.SEND_READ_ONLY
        )
        check(
            "4.2 a bare-link send is read-only; a plain question is not a send at all",
            NovaLoop.classifySend("https://example.com/page", false, false) == NovaLoop.SendClass.SEND_READ_ONLY &&
                NovaLoop.classifySend("what is the capital of France", false, false) == NovaLoop.SendClass.WORK
        )
        check(
            // FREEZE-FIX ADJUDICATION F (parent ruling, 2026-11-22; see
            // FIX-REPORT.md's fix fence): ACCEPTABLE DROP, leg re-pinned to
            // absence-with-reason, in this fixture's own convention for
            // removed subjects (the header's retirement form). The
            // disambiguation's subject — Plan/Build mode — was removed
            // entire by the owner's order and delivered in 15.5.44; the tab
            // build freeze rewrote router.md whole to the one-system form
            // and the phrase correctly did not survive, there being no mode
            // left to disambiguate from a pick. The miss was paperwork: the
            // removal was not named in the freeze papers; the naming in the
            // fix fence cures the documents-law debt. The leg now pins the
            // absence of BOTH historical forms of the phrase.
            "L11 router.md carries NO Plan-mode disambiguation — its subject was removed entire (freeze-fix adjudication F (2026-11-22): acceptable drop, removal named in the fix fence; was 'Plan mode is not a pick' under the sixpick re-pin (2026-11-21), 'Plan mode is not this seat' under nova1)",
            !doc("architecture/router.md").contains("Plan mode is not a pick") &&
                !doc("architecture/router.md").contains("Plan mode is not this seat")
        )
        check(
            "4.3 the send door refuses work tools on a read-only send and lets reads through",
            NovaLoop.sendRefusalFor(NovaLoop.SendClass.SEND_READ_ONLY, "shell") == NovaLoop.SEND_REFUSAL_TEXT &&
                NovaLoop.sendRefusalFor(NovaLoop.SendClass.SEND_READ_ONLY, "web_fetch") == null
        )

        // ---------- (5) steps show whenever she works ----------
        check(
            "5.1 no stepsDisplayOn predicate survives (view or activity)",
            !stepsView.contains("stepsDisplayOn") && !activity.contains("stepsDisplayOn")
        )

        // ---------- (6) the successor is named ----------
        check(
            "6.1 the loop's refusal text carries no mode wording (there is no mode to flip)",
            !NovaLoop.SEND_REFUSAL_TEXT.contains("mode") &&
                NovaLoop.SEND_REFUSAL_TEXT.startsWith("Not run —")
        )

        println("VC132-WORKMODE: $checks checks, $failures failures")
        if (failures == 0) {
            println("VC132-WORKMODE FIXTURE: ALL PASS")
        } else {
            kotlin.system.exitProcess(1)
        }
    }
}
