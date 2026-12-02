package com.nova.agent

import java.io.File

/**
 * LinuxLivenessFixture — host proof for the vc165 Linux
 * liveness fix (monitor Episode 19, owner-carried finding
 * 2026-11-25): her Linux was reported "dropping" / down
 * while it was alive. Root cause, from the shipped source:
 * the doors' readiness read (NovaLinux.currentState →
 * NovaLinuxCore.probeState) judged liveness by the PROBE
 * clocks alone — the cached in-memory lastProbe plus a
 * pure timestamp comparison (now − lastProbeSentAtMs >
 * PROBE_TIMEOUT_MS) — and real work never fed the read:
 * lastProbe was written only by execProbe, so after a
 * process restart (no probe recorded yet) or one probe
 * attempt timing out on a busy phone, the state stood at
 * a down-read while the engine demonstrably answered real
 * commands, and every door (all gated on READY) refused
 * real work on that clock verdict.
 *
 * The fix: liveness is decided by WORK. The core gains
 * workProvesAlive(result) — a present result that ran
 * (no exec error), did not run past its bound, and exited
 * 0 — and probeState gains the work witness: a proving
 * work result reads READY, outranking the probe cache and
 * the probe clock. The glue records real job results as
 * the witness in runJob (a success also clears the
 * standing setup-error flag, mirroring execProbe; an
 * exec-level failure clears the witness), and
 * currentState passes it in. A genuinely dead engine
 * still reads down: no work proof + a failed probe is
 * SETUP_FAILED, no work proof + silence is NO_ANSWER, and
 * an exec-level failure is never proof of life.
 *
 * Pure logic only — the Android glue in NovaLinux is
 * exercised on-device, never here; the pure legs drive
 * NovaLinuxCore's API and the glue legs pin the wiring at
 * the shipped source, the Vc107/Vc92 idiom.
 *
 * Pins:
 *  W. workProvesAlive's table — the witness grammar:
 *     exit-0 work proves; absent / exec-error / timed-out
 *     / non-zero-exit / no-exit-code work never does.
 *  A. the Episode 19 case — installed, probe clock says
 *     timed out (idle past the old timeout), successful
 *     real work on record → READY; the same with a timed-
 *     out probe result standing, and with a FAILED probe
 *     result standing (a stale probe verdict never stands
 *     over successful real work).
 *  B. genuinely down still reads down — a failed probe
 *     with no work proof → SETUP_FAILED; silence with no
 *     work proof → NO_ANSWER; exec-failed work is not a
 *     witness (failed probe + exec-failed work →
 *     SETUP_FAILED; silence + exec-failed work →
 *     NO_ANSWER).
 *  C. a successful real command marks the engine live —
 *     no probe ever recorded, no timeout, work exit 0 →
 *     READY; a non-zero-exit command does NOT mark it
 *     live (the command ran and failed — that is the
 *     command's verdict, not the engine's life sign, and
 *     the ladder's own probe still decides).
 *  G. gate order preserved — work never resurrects an
 *     uninstalled engine (NOT_SET_UP / SETTING_UP stand);
 *     a standing setup-failure flag still outranks the
 *     work witness at the pure level (the glue clears the
 *     flag when work lands, exactly as a healthy probe
 *     clears it in execProbe — pinned at source in S).
 *  S. glue wiring, at the shipped NovaLinux.kt source —
 *     currentState passes the work witness; runJob
 *     records it on a proving result (with its freshness
 *     clock and the setup-error clear) and clears it on
 *     an exec-level failure.
 */
object LinuxLivenessFixture {

    private var pass = 0
    private var fail = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            pass++
            println("PASS: $name")
        } else {
            fail++
            println("FAIL: $name")
        }
    }

    private fun check(name: String, cond: Boolean, detail: String) {
        if (cond) {
            pass++
            println("PASS: $name")
        } else {
            fail++
            println("FAIL: $name — $detail")
        }
    }

    private val c = NovaLinuxCore

    // A real command that ran and exited 0 — the greps of
    // Episode 19, in result form.
    private val workOk = NovaLinuxCore.LinuxResult(
        true, "nova-probe\nmatch line\n", "", 0, ""
    )
    // A real command that ran and exited non-zero.
    private val workExit1 = NovaLinuxCore.LinuxResult(
        true, "", "grep: no match\n", 1, ""
    )
    // A run that never happened at exec level: the process
    // could not be started — the genuinely-dead shape.
    private val workExecFail = NovaLinuxCore.LinuxResult(
        true, "", "", null, "IOException: Cannot run program"
    )
    // A run stopped at its bound.
    private val workTimedOut = NovaLinuxCore.LinuxResult(
        true, "", "", null,
        "the command ran past its 15-second bound and was stopped",
        timedOut = true
    )
    private val okProbe = NovaLinuxCore.LinuxResult(
        true, "nova-probe\nPython 3.14.10\n", "", 0, ""
    )
    private val badProbe = NovaLinuxCore.LinuxResult(true, "", "", 1, "")
    private val timedOutProbe = NovaLinuxCore.LinuxResult(
        true, "", "", null,
        "the command ran past its 15-second bound and was stopped",
        timedOut = true
    )

    // ---------- W. the witness grammar ----------

    private fun witnessSection() {
        check("work.table.exit0-proves", c.workProvesAlive(workOk))
        check("work.table.null-never", !c.workProvesAlive(null))
        check("work.table.absent-never", !c.workProvesAlive(NovaLinuxCore.LinuxResult.ABSENT))
        check("work.table.exec-error-never", !c.workProvesAlive(workExecFail))
        check("work.table.timed-out-never", !c.workProvesAlive(workTimedOut))
        check("work.table.nonzero-exit-never", !c.workProvesAlive(workExit1))
        check(
            "work.table.no-exit-code-never",
            !c.workProvesAlive(NovaLinuxCore.LinuxResult(true, "out\n", "", null, ""))
        )
    }

    // ---------- A. Episode 19: idle past the timeout, work succeeds ----------

    private fun episode19Section() {
        // The probe clock says timed out (a probe was sent
        // long ago, nothing recorded since — the idle gap),
        // no probe result stands, and real work succeeded.
        check(
            "ep19.idle-past-timeout-work-ok-is-ready",
            c.probeState(true, false, false, null, true, workOk) ==
                NovaLinuxCore.BuilderState.READY
        )
        // A timed-out probe result is the standing verdict
        // and real work succeeded after it.
        check(
            "ep19.timed-out-probe-work-ok-is-ready",
            c.probeState(true, false, false, timedOutProbe, true, workOk) ==
                NovaLinuxCore.BuilderState.READY
        )
        // A FAILED probe verdict stands in the cache and
        // real work succeeded after it: work is the
        // stronger witness — the rehearsal failed, the
        // performance landed.
        check(
            "ep19.failed-probe-work-ok-is-ready",
            c.probeState(true, false, false, badProbe, false, workOk) ==
                NovaLinuxCore.BuilderState.READY
        )
    }

    // ---------- B. genuinely down still reads down ----------

    private fun downSection() {
        check(
            "down.failed-probe-no-work",
            c.probeState(true, false, false, badProbe, false, null) ==
                NovaLinuxCore.BuilderState.SETUP_FAILED
        )
        check(
            "down.silence-no-work",
            c.probeState(true, false, false, null, true, null) ==
                NovaLinuxCore.BuilderState.NO_ANSWER
        )
        check(
            "down.failed-probe-exec-failed-work",
            c.probeState(true, false, false, badProbe, false, workExecFail) ==
                NovaLinuxCore.BuilderState.SETUP_FAILED
        )
        check(
            "down.silence-exec-failed-work",
            c.probeState(true, false, false, null, true, workExecFail) ==
                NovaLinuxCore.BuilderState.NO_ANSWER
        )
        check(
            "down.timed-out-work-is-no-witness",
            c.probeState(true, false, false, null, true, workTimedOut) ==
                NovaLinuxCore.BuilderState.NO_ANSWER
        )
    }

    // ---------- C. a successful real command marks the engine live ----------

    private fun marksLiveSection() {
        // No probe ever recorded in this process (the
        // fresh-restart shape), no timeout standing, and a
        // real command already succeeded: the engine is
        // live by its work.
        check(
            "live.no-probe-yet-work-ok-is-ready",
            c.probeState(true, false, false, null, false, workOk) ==
                NovaLinuxCore.BuilderState.READY
        )
        // A command that ran and failed does not mark the
        // engine live — with no probe verdict the read is
        // still NO_ANSWER, and the probe decides.
        check(
            "live.work-exit1-is-no-witness",
            c.probeState(true, false, false, null, false, workExit1) ==
                NovaLinuxCore.BuilderState.NO_ANSWER
        )
    }

    // ---------- G. gate order preserved ----------

    private fun gateOrderSection() {
        check(
            "gate.not-installed-stands-over-work",
            c.probeState(false, false, false, null, false, workOk) ==
                NovaLinuxCore.BuilderState.NOT_SET_UP
        )
        check(
            "gate.setting-up-stands-over-work",
            c.probeState(false, true, false, null, false, workOk) ==
                NovaLinuxCore.BuilderState.SETTING_UP
        )
        check(
            "gate.setup-failure-flag-stands-at-pure-level",
            c.probeState(true, false, true, okProbe, false, workOk) ==
                NovaLinuxCore.BuilderState.SETUP_FAILED
        )
        // The pre-fix ladder is untouched when no work
        // witness is passed (the default): every Vc107 /
        // Vc92 probe leg keeps its meaning.
        check(
            "gate.default-no-work-keeps-old-ladder",
            c.probeState(true, false, false, okProbe, false) ==
                NovaLinuxCore.BuilderState.READY &&
                c.probeState(true, false, false, badProbe, false) ==
                NovaLinuxCore.BuilderState.SETUP_FAILED &&
                c.probeState(true, false, false, null, true) ==
                NovaLinuxCore.BuilderState.NO_ANSWER
        )
    }

    // ---------- S. glue wiring at the shipped source ----------

    private fun glueSection(args: Array<String>) {
        val root = treeRoot(args)
        check("glue.tree-found", root != null, "args=${args.joinToString()}")
        if (root == null) return
        val src = File(root, "project/src/com/nova/agent/NovaLinux.kt")
            .readText(Charsets.UTF_8)
        check(
            "glue.current-state-passes-work-witness",
            src.contains("work = lastWorkResult")
        )
        check(
            "glue.runjob-records-work-witness",
            src.contains("lastWorkResult = result") &&
                src.contains("lastWorkReceivedAtMs = System.currentTimeMillis()")
        )
        check(
            "glue.work-success-clears-setup-error",
            src.contains(
                "if (NovaLinuxCore.workProvesAlive(result)) {\n" +
                    "            lastWorkResult = result"
            ) && src.contains("lastSetupError = null")
        )
        check(
            "glue.exec-failure-clears-work-witness",
            src.contains("} else if (result.internalError) {") &&
                src.contains("lastWorkResult = null")
        )
    }

    private fun treeRoot(args: Array<String>): File? {
        for (a in args) {
            val f = File(a)
            if (File(f, "project/src/com/nova/agent/NovaLinux.kt").isFile) return f
            val nested = File(f, "tree")
            if (File(nested, "project/src/com/nova/agent/NovaLinux.kt").isFile) return nested
        }
        return null
    }

    @JvmStatic
    fun main(args: Array<String>) {
        witnessSection()
        episode19Section()
        downSection()
        marksLiveSection()
        gateOrderSection()
        glueSection(args)
        println("LinuxLivenessFixture: $pass passed, $fail failed")
        if (fail > 0) kotlin.system.exitProcess(1)
    }
}
