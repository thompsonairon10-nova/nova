package com.nova.agent

/**
 * Vc81TerminalFixture — host proof for vc81 Track A, in the
 * lane's fixture style (check/finish tally; pure logic
 * only — the Android glue in NovaLinux is exercised
 * on-device, never here).
 *
 * vc107 RE-DERIVATION (pre-freeze, design §6): the vc81
 * original pinned the terminal panel wired to the Termux
 * bridge (NovaTermuxCore's termScript / commandSpec /
 * classifyTerm). The panel and the bridge are DELETED in
 * vc107; what survives of this suite's subject is the
 * terminal JOB grammar itself, which now lives in
 * NovaLinuxCore and is what the surviving /term chat door
 * runs on. The legs below are re-derived against
 * NovaLinuxCore — the same grammar (term script, cwd
 * file, prompt, classification) in its inside-engine
 * form. The panel-only legs (commandSpec / RUN_COMMAND
 * spec shape, the Downloads witness folder, the Termux
 * prelude exports) die with their subjects and are NOT
 * carried; their reasons are recorded in W6's report.
 * The /term door's own wiring is pinned by
 * vc104-chat-terminal-check (vc107 form).
 *
 * Pins:
 *  1. termscript — NovaLinuxCore.termScript: the term
 *     log/status names ride the prelude, the prelude
 *     re-exports the env contract (PATH incl. the JVM
 *     bin dir, JAVA_HOME), the cd line is single-quoted,
 *     the caller's command lands VERBATIM as its own
 *     line(s), RC is captured BEFORE the cwd-file write,
 *     the cwd file is written into her JOBS folder, DONE
 *     is written on the cd-failure path too (before the
 *     command line), and the script ends with `exit $RC`.
 *  2. cwd — parseCwdFile: an absolute path parses, a
 *     blank-prefixed file parses its first non-blank
 *     line, a home-relative path and garbage parse null.
 *  3. prompt — promptFor(cwd, home): home (with or
 *     without a trailing slash) reads "phone ›", a
 *     subdirectory reads "phone <last-segment> ›".
 *  4. classify — classifyTerm, in classifyJob's witness
 *     order: DONE exit 0 → OK; DONE exit≠0 → FAILED
 *     carrying the log's own failure headline; an exec
 *     error result → FAILED with its error verbatim;
 *     RUNNING + fresh → RUNNING; RUNNING + stale status
 *     AND silent log → KILLED (detail naming the
 *     mid-command wording); a stale status with a
 *     still-growing log → still RUNNING.
 *
 * Usage: Vc81TerminalFixture [section]
 * Sections: termscript | cwd | prompt | classify | all (default).
 */
object Vc81TerminalFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, ok: Boolean, detail: Any? = "") {
        if (ok) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    private fun finish(section: String) {
        println("VC81-TERMINAL[$section]: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val section = if (args.isNotEmpty()) args[0] else "all"
        when (section) {
            "termscript" -> { termScriptSection(); finish(section) }
            "cwd" -> { cwdSection(); finish(section) }
            "prompt" -> { promptSection(); finish(section) }
            "classify" -> { classifySection(); finish(section) }
            else -> {
                termScriptSection(); cwdSection(); promptSection(); classifySection()
                finish("all")
            }
        }
    }

    private val c = NovaLinuxCore
    private val paths = NovaLinuxCore.LinuxPaths(
        prefix = "/data/user/0/com.nova.agent/files/linux/usr",
        home = "/data/user/0/com.nova.agent/files/linux/home",
        jobs = "/data/user/0/com.nova.agent/files/linux/jobs",
        tmp = "/data/user/0/com.nova.agent/files/linux/tmp",
        exports = "/data/user/0/com.nova.agent/files/exports"
    )

    // ---------- 1. term script ----------

    private fun termScriptSection() {
        check("term.log-name", c.termLogFileName("term-1") == "nova-term-term-1.log")
        check("term.status-name", c.termStatusFileName("term-1") == "nova-term-term-1.status")
        check("term.log-name-sanitised", c.termLogFileName("a/b c") == "nova-term-a_b_c.log" &&
            c.termStatusFileName("a/b c") == "nova-term-a_b_c.status")
        check("term.cwd-file-name", c.TERM_CWD_FILE == "nova-term-cwd.txt")

        val script = c.termScript("ls -la", paths.home, "term-1", paths)
        check("term.prelude-env", script.contains("export PATH='${paths.prefix}/bin:${paths.prefix}/lib/jvm/java-17-openjdk/bin:/system/bin'") &&
            script.contains("export JAVA_HOME='${paths.prefix}/lib/jvm/java-17-openjdk'") &&
            script.contains("export LD_LIBRARY_PATH='${paths.prefix}/lib'"), "")
        check("term.prelude-files", script.contains("nova-term-term-1.log") &&
            script.contains("nova-term-term-1.status") &&
            script.contains("echo \"RUNNING \$(date +%s)\" > \"\$STATUS\"") &&
            script.contains("exec >>\"\$LOG\" 2>&1"))
        check("term.cd-quoted", script.contains("cd '${paths.home}'"),
            script.lines().firstOrNull { it.contains("cd ") } ?: "")
        check("term.command-verbatim", script.lines().contains("ls -la") &&
            script.contains("\nls -la\n"))
        val multi = c.termScript("echo one\necho two", paths.home, "term-2", paths)
        check("term.command-multiline-verbatim", multi.contains("\necho one\necho two\n"))
        check("term.rc-before-pwd", script.indexOf("RC=\$?") >= 0 &&
            script.indexOf("RC=\$?") < script.indexOf("pwd >"))
        check("term.cwd-file-into-jobs", script.contains("pwd > \"\$JOBS/nova-term-cwd.txt\""))
        check("term.done-line", script.contains("echo \"DONE exit=\$RC apk=\" > \"\$STATUS\""))
        check("term.done-on-cd-failure", script.indexOf("DONE exit=1") in 0 until script.indexOf("ls -la"))
        check("term.exit-rc", script.trimEnd().endsWith("exit \$RC"))
        val quoted = c.termScript("pwd", "we'ird \$dir", "term-3", paths)
        check("term.cd-quote-escaped", quoted.contains("cd 'we'\\''ird \$dir'"),
            quoted.lines().firstOrNull { it.contains("cd ") } ?: "")
    }

    // ---------- 2. cwd file parsing ----------

    private fun cwdSection() {
        check("cwd.absolute", c.parseCwdFile("${paths.home}\n") == paths.home)
        check("cwd.other-absolute", c.parseCwdFile("/sdcard/Download") == "/sdcard/Download")
        check("cwd.first-nonblank", c.parseCwdFile("\n\n${paths.home}/projects\n") == "${paths.home}/projects")
        check("cwd.home-relative-null", c.parseCwdFile("home/projects") == null &&
            c.parseCwdFile("storage/downloads") == null)
        check("cwd.garbage-null", c.parseCwdFile("hello world") == null &&
            c.parseCwdFile("") == null && c.parseCwdFile(null) == null &&
            c.parseCwdFile("\n\n") == null)
    }

    // ---------- 3. prompt ----------

    private fun promptSection() {
        check("prompt.home", c.promptFor(paths.home, paths.home) == "phone ›")
        check("prompt.home-trailing-slash", c.promptFor(paths.home + "/", paths.home) == "phone ›")
        check("prompt.subdir", c.promptFor(paths.home + "/projects", paths.home) == "phone projects ›")
        check("prompt.subdir-trailing-slash", c.promptFor(paths.home + "/projects/", paths.home) == "phone projects ›")
        check("prompt.deep-last-segment", c.promptFor("/sdcard/Download/nova", paths.home) == "phone nova ›")
    }

    // ---------- 4. classification ----------

    private fun classifySection() {
        val now = 1_763_000_000_000L
        val running = c.parseStatusFile("RUNNING 1763000000\n")
        val doneOk = c.parseStatusFile("DONE exit=0 apk=")
        val doneFail = c.parseStatusFile("DONE exit=3 apk=")
        check("classify.fixtures-parsed", running != null && doneOk != null && doneFail != null)

        val ok = c.classifyTerm(
            status = doneOk, result = null, tail = "",
            jobStartedAtMs = now - 1000, logModifiedMs = null, nowMs = now
        )
        check("classify.done-ok", ok.state == NovaLinuxCore.TermState.OK && ok.exitCode == 0, ok.toString())

        val log = "...\n* What went wrong:\nExecution failed for task ':app:mergeDebugResources'.\n> A failure occurred\n"
        val tail = c.logTail(log)
        val fail = c.classifyTerm(
            status = doneFail, result = null, tail = tail,
            jobStartedAtMs = now - 1000, logModifiedMs = null, nowMs = now
        )
        check("classify.done-fail-headline", fail.state == NovaLinuxCore.TermState.FAILED && fail.exitCode == 3 &&
            fail.detail == "Execution failed for task ':app:mergeDebugResources'.", fail.detail)

        val internal = NovaLinuxCore.LinuxResult(true, "", "", null, "bash is missing from her Linux")
        val errOutcome = c.classifyTerm(
            status = running, result = internal, tail = "",
            jobStartedAtMs = now - 1000, logModifiedMs = now - 1000, nowMs = now
        )
        check("classify.exec-error-verbatim", errOutcome.state == NovaLinuxCore.TermState.FAILED &&
            errOutcome.detail == "bash is missing from her Linux", errOutcome.detail)

        val fresh = c.classifyTerm(
            status = running, result = null, tail = "",
            jobStartedAtMs = now - 60_000, logModifiedMs = now - 60_000, nowMs = now
        )
        check("classify.running-fresh", fresh.state == NovaLinuxCore.TermState.RUNNING)

        val oldRunning = c.parseStatusFile("RUNNING 1762999000")
        val killed = c.classifyTerm(
            status = oldRunning, result = null, tail = "",
            jobStartedAtMs = now - 60_000, logModifiedMs = now - c.STALE_AFTER_MS - 1, nowMs = now
        )
        check("classify.killed-stale-and-silent", killed.state == NovaLinuxCore.TermState.KILLED &&
            killed.detail.contains("mid-command"), killed.toString())
        val stillRunning = c.classifyTerm(
            status = oldRunning, result = null, tail = "",
            jobStartedAtMs = now - 60_000, logModifiedMs = now - 5_000, nowMs = now
        )
        check("classify.stale-status-but-log-alive", stillRunning.state == NovaLinuxCore.TermState.RUNNING)
    }
}
