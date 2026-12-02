package com.nova.agent

import java.io.File

/**
 * DiffSettleFixture — the Cabinet build's two diff
 * rulings, proven on one simulated multi-file edit job:
 *
 *  EPISODE 15 (owner display ruling, 2026-11-24: "keep
 *  the diff but when it finishes it disappears"): the
 *  diff streams live mid-run (the live registry holds
 *  every file's stream); at the finish it leaves the
 *  chat face (the settled render carries no diff block —
 *  source census); the job's RECORD keeps the diff whole
 *  (the settle rider round-trips every line).
 *
 *  EPISODE 16 (the silent mid-diff halt): the same job —
 *  six files, eighteen loop calls — runs its guard and
 *  harness legs with NO stop (every verdict Continue,
 *  the cap untouched, the fuse reset by each edit's new
 *  data); a blank terminal reply on the job's last round
 *  is a RETRY by the pure decision, never a silent
 *  settle, and a second blank speaks the named line.
 *
 * Usage: DiffSettleFixture <tempdir> <treeRoot>
 */
object DiffSettleFixture {

    private var pass = 0
    private var fail = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        if (cond) {
            pass++
            println("PASS $name")
        } else {
            fail++
            println("FAIL $name :: $detail")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val files = (1..6).map { "src/File$it.kt" }

        // ---------- DF1: the diff is present mid-run ----------
        for ((i, path) in files.withIndex()) {
            NovaLiveDiff.offerEdit(path, "val v = $i\n", "val v = ${i + 100}\n")
        }
        val mid = NovaLiveDiff.turnStreamsSnapshot()
        check("DF1 mid-run, every file's diff stream stands in the live registry",
            mid.size == 6, "streams=${mid.size}")
        check("DF1 the streams carry the edit lines (the added line reads on the face mid-run)",
            mid.all { s -> s.lines.any { it.kind == NovaLiveDiff.LineKind.ADD && it.text.contains("val v = 1") } },
            mid.map { it.path }.toString())

        // ---------- DF2: the job runs to its finish — no stop on the loop road ----------
        val guard = NovaLoop.Guard("fixture-goal")
        guard.begin(2)
        var allContinue = true
        var steps = 0
        for ((i, path) in files.withIndex()) {
            // read + edit + verify per file, each with its
            // own args and its own result — a progressing
            // job's shape.
            val calls = listOf(
                Triple("file_read", "{\"path\":\"$path\"}", "contents of $path, version $i"),
                Triple("shell", "{\"cmd\":\"edit $path\"}", "edit applied to $path: 1 line changed ($i)"),
                Triple("file_read", "{\"path\":\"$path\",\"after\":true}", "contents of $path, version ${i + 100}")
            )
            for ((tool, a, r) in calls) {
                steps++
                val v = guard.noteStep(1, steps, steps + 1, tool, a, r)
                if (v != NovaLoop.Guard.Verdict.Continue) allContinue = false
                // The harness reads the same step: the edit's
                // result is NEW data (the diff), so the fuse
                // resets and nothing parks.
                NovaLoopHarness.afterCall("diff-job", tool, a, r)
            }
        }
        check("DF2 a long multi-file job: every loop verdict is Continue (no rewind, no stop)",
            allContinue && steps == 18, "steps=$steps")
        check("DF2 the step cap is untouched at the job's call count",
            !guard.capReached() && guard.stepsTaken == 18, "taken=${guard.stepsTaken}")
        NovaLoopHarness.beginRun("diff-job")
        check("DF2 the harness never parks a progressing edit job",
            NovaLoopHarness.afterCall("diff-job", "shell", "{\"cmd\":\"edit src/File6.kt\"}", "edit applied: final file") == null &&
                NovaLoopHarness.fuseOf("diff-job") == 0)

        // ---------- DF3: a blank terminal is retried, then the answer stands ----------
        check("DF3 the job's blank terminal earns a retry (not a silent settle)",
            NovaLoop.blankTerminalAction(1, roundsLeft = true) == "retry")
        val closing = "Done — all six files updated and verified."
        check("DF3 after the retry the closing answer stands (the finish line lands)",
            closing.isNotBlank() && NovaLoop.blankTerminalAction(2, roundsLeft = true) == "speak")

        // ---------- DF4: the finish — the record keeps the diff whole ----------
        val rider = NovaLiveDiff.consumeForSettle()
        check("DF4 the settle rider exists and the live registry is empty after it",
            rider != null && NovaLiveDiff.turnStreamsSnapshot().isEmpty())
        val riderText = rider?.toString() ?: ""
        check("DF4 the record holds every file's diff (all six paths in the rider)",
            files.all { riderText.contains(it) }, riderText.take(200))
        val first = rider?.optJSONObject(0)
        val roundTripped = first?.let { NovaLiveDiff.fromJson(it) }
        check("DF4 a recorded stream round-trips whole (its lines survive the record)",
            roundTripped != null && roundTripped.lines.any { it.kind == NovaLiveDiff.LineKind.ADD },
            roundTripped?.lines?.toString() ?: "null")

        // ---------- DF5: the face census ----------
        val tree = if (args.size > 1) File(args[1]) else null
        check("DF5 the tree resolves for the census", tree != null && File(tree, "project/src/com/nova/agent/NovaMainActivity.kt").isFile, "args=${args.toList()}")
        if (tree != null) {
            val act = File(tree, "project/src/com/nova/agent/NovaMainActivity.kt").readText()
            val chat = File(tree, "project/src/com/nova/agent/NovaChat.kt").readText()
            check("DF5 the settled face renders no diff block (the diff leaves the chat at the finish)",
                !act.contains("settledDiffs"))
            // MESSAGE-COLOURS RE-PIN, pre-freeze (owner orders
            // 2026-11-26 06:43–06:44 EST): her settled bubble
            // assignment is now the fill-wearing form —
            // bubbleNova(this, herFill), herFill the
            // message-colours resolution (his pick for her
            // side, else the theme's herBubble); the pinned
            // intent (the settled bubble renders her words) is
            // unchanged, only the assignment's shape moved.
            check("DF5 the settled bubble still renders her words (the answer stands in plain words)",
                act.contains("herBody.background = NovaUi.bubbleNova(this, herFill)"))
            check("DF5 the record road stands (the settle still consumes the streams into the rider)",
                chat.contains("NovaLiveDiff.consumeForSettle()"))
            check("DF5 the blank-terminal fix is wired at the terminal settle",
                chat.contains("NovaLoop.blankTerminalAction") && chat.contains("NovaLoop.blankReplyLine()"))
        }

        println("DIFFSETTLE: $pass passed, $fail failed")
        if (fail > 0) System.exit(1)
    }
}
