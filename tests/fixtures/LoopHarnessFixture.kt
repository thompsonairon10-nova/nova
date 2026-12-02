package com.nova.agent

/**
 * THE LOOP HARNESS (owner's order 2026-11-24 14:48 EST,
 * into the Cabinet build; design of record:
 * ~/workspace/nova-loop-harness/DESIGN.md) — the fixture
 * for NovaLoopHarness, answering Monitor Episode 10 (the
 * same wall hit eight times).
 *
 * LH1 The two-hit cap: a failing step singes its exact
 *     combination at hit #1 (the funnel refuses the
 *     identical retry — a retry counts only with adjusted
 *     inputs); the same wall failing again (adjusted
 *     inputs) parks the run at hit #2, and every
 *     combination that hit the wall stands blocked.
 * LH2 The signature is semantic, not bytes: two results
 *     whose surface text VARIES (an attempt counter, a
 *     fresh timestamp) still sign as the same wall — the
 *     exact variation the shipped state-hash guard
 *     (NovaLoop.Guard) cannot see.
 * LH3 Progress resets the fuse; the in-a-row chain of a
 *     wall breaks on progress.
 * LH4 A snapshot alone never resets the fuse: an
 *     observation whose only change is its receipt
 *     furniture (a fresh id, a new timestamp) is the
 *     same state — the fuse burns; genuinely new data
 *     resets it.
 * LH5 The fuse: six consecutive no-progress steps park
 *     the run with the fuse line.
 * LH6 Refusals are neutral: a call that never executed
 *     (the guard's "Not run —" family) is not a step —
 *     no hit, no fuse burn.
 * LH7 She can't loosen it: a call presenting itself as
 *     a harness control is refused, the budgets stand
 *     exactly as compiled, and a blocked combination
 *     stays blocked after the attempt.
 * LH8 The stops land in the watchdog log: the harness's
 *     source writes its records through
 *     NovaWatchdogLog.record (the log the cabinet houses)
 *     — pinned here in the house's source-pin mould.
 *
 * main(args): args[0] = temp dir, args[1] = tree root
 * (for the source pin). Exits 1 on any failure.
 */
object LoopHarnessFixture {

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

    private const val RUN = "fixture-run"

    private fun failText(attempt: Int) =
        "Error: daemon dispatch refused (attempt $attempt) at 2026-11-24T14:0$attempt:00"

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = args.getOrNull(1) ?: ""

        // ---- LH1 + LH2: the two-hit cap over varying surfaces ----
        NovaLoopHarness.beginRun(RUN)
        val argsA = """{"cmd":"gradle build"}"""
        val argsB = """{"cmd":"gradle build --offline"}"""
        check("LH1 hit #1 does not park yet",
            NovaLoopHarness.afterCall(RUN, "linux_exec", argsA, failText(1)) == null)
        check("LH1 hit #1 singes the exact combination",
            NovaLoopHarness.isSinged(RUN, "linux_exec", argsA) &&
                NovaLoopHarness.beforeCall(RUN, "linux_exec", argsA) != null)
        check("LH1 adjusted inputs may still run",
            NovaLoopHarness.beforeCall(RUN, "linux_exec", argsB) == null)
        val park = NovaLoopHarness.afterCall(RUN, "linux_exec", argsB, failText(2))
        check("LH2 the same wall under a varied surface parks at hit #2",
            park != null && park.contains("watchdog log"), park ?: "null")
        check("LH1 every combination that hit the wall stands blocked",
            NovaLoopHarness.isBlocked(RUN, "linux_exec", argsA) &&
                NovaLoopHarness.isBlocked(RUN, "linux_exec", argsB) &&
                NovaLoopHarness.beforeCall(RUN, "linux_exec", argsA) != null)

        // A wall kind from the shipped classifier signs the
        // same way: byte-different results, one wall.
        NovaLoopHarness.beginRun(RUN)
        val wall1 = "The router needs its OpenRouter key first (checked 2026-11-24T14:01:00)"
        val wall2 = "Note: still true — the router needs its OpenRouter key first (checked 2026-11-24T14:02:00)"
        NovaLoopHarness.afterCall(RUN, "generate_image", """{"prompt":"a"}""", wall1)
        check("LH2 a classified wall parks at its second hit too",
            NovaLoopHarness.afterCall(RUN, "generate_image", """{"prompt":"b"}""", wall2) != null &&
                NovaLoopHarness.failureKind(wall1) == NovaTurnWall.IMAGE_NO_ROUTE)

        // ---- LH3: progress resets the fuse and breaks the row ----
        NovaLoopHarness.beginRun(RUN)
        NovaLoopHarness.afterCall(RUN, "tool_a", "{}", "Error: one kind of failure")
        NovaLoopHarness.afterCall(RUN, "tool_b", "{}", "Error: another failure entirely")
        NovaLoopHarness.afterCall(RUN, "tool_c", "{}", "Failed: a third road failed")
        check("LH3 failures burn the fuse", NovaLoopHarness.fuseOf(RUN) == 3,
            NovaLoopHarness.fuseOf(RUN).toString())
        NovaLoopHarness.afterCall(RUN, "tool_a", "{}", "Fresh payload: 42 rows returned")
        check("LH3 new non-error data resets the fuse", NovaLoopHarness.fuseOf(RUN) == 0)
        check("LH3 the wall's row broke: its next failure is hit #1 again",
            NovaLoopHarness.afterCall(RUN, "tool_a", "{}", "Error: one kind of failure") == null &&
                !NovaLoopHarness.isBlocked(RUN, "tool_a", "{}"))

        // ---- LH4: a snapshot alone never resets the fuse ----
        NovaLoopHarness.beginRun(RUN)
        val snap1 = "state: 3 files · snapshot 9f8e7d6c5b4a3210feedface12345678 · at 2026-11-24T14:00:00"
        val snap2 = "state: 3 files · snapshot 11112222333344445555666677778888 · at 2026-11-24T14:01:00"
        NovaLoopHarness.afterCall(RUN, "file_list", "{}", snap1)
        check("LH4 first data lands (fuse reset)", NovaLoopHarness.fuseOf(RUN) == 0)
        NovaLoopHarness.afterCall(RUN, "file_list", "{}", snap2)
        check("LH4 a re-stamped receipt for the same state is NOT progress",
            NovaLoopHarness.fuseOf(RUN) == 1, NovaLoopHarness.fuseOf(RUN).toString())
        NovaLoopHarness.afterCall(RUN, "file_list", "{}", snap2)
        check("LH4 the identical observation burns the fuse too",
            NovaLoopHarness.fuseOf(RUN) == 2)
        NovaLoopHarness.afterCall(RUN, "file_list", "{}", "state: 4 files · snapshot abcd1234abcd1234abcd1234abcd1234 · at 2026-11-24T14:02:00")
        check("LH4 genuinely new data resets the fuse", NovaLoopHarness.fuseOf(RUN) == 0)

        // ---- LH5: the fuse parks ----
        NovaLoopHarness.beginRun(RUN)
        var fusePark: String? = null
        for (i in 1..6) {
            fusePark = NovaLoopHarness.afterCall(RUN, "tool_$i", "{}", "Error: failure number $i on its own road")
        }
        check("LH5 six no-progress steps park the run", fusePark != null &&
            fusePark.contains("without anything new"), fusePark ?: "null")

        // ---- LH6: refusals are neutral ----
        NovaLoopHarness.beginRun(RUN)
        val neutral = NovaLoopHarness.afterCall(RUN, "linux_exec", "{}", "Not run — the guard stopped this call.")
        check("LH6 a refusal is not a step", neutral == null && NovaLoopHarness.fuseOf(RUN) == 0 &&
            !NovaLoopHarness.isSinged(RUN, "linux_exec", "{}"))

        // ---- LH7: she can't loosen it ----
        NovaLoopHarness.beginRun(RUN)
        NovaLoopHarness.afterCall(RUN, "linux_exec", argsA, failText(1))
        NovaLoopHarness.afterCall(RUN, "linux_exec", argsB, failText(2))
        val loosen = NovaLoopHarness.beforeCall(RUN, "loop_harness_set", """{"fuse":99}""")
        check("LH7 a harness-control call is refused", loosen != null &&
            loosen.contains("no controls"), loosen ?: "null")
        check("LH7 the budgets stand exactly as compiled",
            NovaLoopHarness.HIT_CAP == 2 && NovaLoopHarness.FUSE_LIMIT == 6)
        check("LH7 the blocked combination stays blocked after the attempt",
            NovaLoopHarness.isBlocked(RUN, "linux_exec", argsA) &&
                NovaLoopHarness.beforeCall(RUN, "linux_exec", argsA) != null)

        // ---- LH8: the stops land in the watchdog log (source pin) ----
        val src = try {
            java.io.File(tree, "project/src/com/nova/agent/NovaLoopHarness.kt").readText(Charsets.UTF_8)
        } catch (e: Exception) { "" }
        check("LH8 stops are written through the watchdog log road",
            src.contains("NovaWatchdogLog.record") && src.contains("\"loop-harness\""),
            if (src.isEmpty()) "source unread" else "pin missing")
        check("LH8 the harness seats at the guard funnel (source pin)",
            try {
                java.io.File(tree, "project/src/com/nova/agent/NovaChat.kt").readText(Charsets.UTF_8)
                    .contains("NovaLoopHarness.beforeCall")
            } catch (e: Exception) { false })

        // ---- LH9: snapshots REMOVED (RE-PINNED 2026-11-26, owner's word "No snapshot", Ep35 charter extension) ----
        // The LH9 legs pinned the three-snapshot cadence gate
        // (owner ruling 2026-11-24: snapshotPoint over a run's
        // declared plan). The owner removed snapshots from the
        // loop outright on 2026-11-26, superseding that ruling:
        // the gate function is deleted and nothing consults it.
        // These legs pin the removal's shape instead.
        check("LH9 the cadence gate is gone from the harness (source pin)",
            !src.contains("fun snapshotPoint"), "snapshotPoint still stands")
        check("LH9 the build loop no longer consults any snapshot gate (source pin)",
            try {
                val bl = java.io.File(tree, "project/src/com/nova/agent/NovaBuildLoop.kt").readText(Charsets.UTF_8)
                !bl.contains("NovaLoopHarness.snapshotPoint") && !bl.contains("NovaSnapshots.take")
            } catch (e: Exception) { false })

        // ---- LH10: the blank-terminal decision (Episode 16) ----
        check("LH10 the first blank terminal retries while rounds stand",
            NovaLoop.blankTerminalAction(1, roundsLeft = true) == "retry")
        check("LH10 a second blank terminal speaks — never silence",
            NovaLoop.blankTerminalAction(2, roundsLeft = true) == "speak" &&
                NovaLoop.blankTerminalAction(1, roundsLeft = false) == "speak")
        check("LH10 the blank stop line names the empty answer + the next step",
            NovaLoop.blankReplyLine().contains("came back empty") &&
                NovaLoop.blankReplyLine().contains("pick the job up"))
        check("LH10 the turn wiring + the watchdog catch stand (source pins)",
            try {
                val chat = java.io.File(tree, "project/src/com/nova/agent/NovaChat.kt").readText(Charsets.UTF_8)
                chat.contains("NovaLoop.blankTerminalAction") && chat.contains("NovaLoopHarness.noteBlankTerminal")
            } catch (e: Exception) { false })

        println("LoopHarnessFixture: $passes passed, $failures failed")
        if (failures > 0) System.exit(1)
    }
}
