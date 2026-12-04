package com.nova.agent

import java.io.File
import org.json.JSONObject

/**
 * LoopRecoveryFixture — vc216 amendment 2, §LOOP-RECOVERY
 * (owner order 2026-12-01 21:59 EST: "Implement the missing
 * progress-based loop recovery"; owner addition 22:01 EST:
 * the recovery budget never refills + the pre-bake
 * verification table).
 *
 * Host proof of NovaLoopRecovery's pure seams — the target /
 * method extraction, the failure classification, the state
 * footprint, and the per-turn Tracker's decisions — driven
 * through the owner's verification table case by case:
 *  (a) two failed diff corrections → strategy changes
 *      immediately (the pivot fires at failure 2, not at
 *      the round cap — the original 8-attempt replay, with
 *      differing arguments AND differing error texts);
 *  (b) different errors, unchanged state → the failure
 *      streak continues (state rules, not error wording);
 *  (c) a successful incremental edit → the streak resets;
 *  (d) the alternative method fails twice → the turn
 *      settles BLOCKED naming the blocker (the budget is
 *      spent: NO second pivot);
 *  (e) back-and-forth screen navigation (A→B→A→B) → the
 *      lack of progress is detected at the turn level;
 *  (f) STOP during recovery → the recovery path adds no
 *      road around the standing stop poll (source legs);
 *  (g) a new user request → clean recovery state (the
 *      Tracker is a fresh val inside the per-turn Guard).
 * Plus the standing machinery's pins: walls and refusals
 * are not attempts (RP-216-L4), new evidence reopens a
 * closed approach, the budget never refills, and the
 * neighbours this lane must not disturb stand
 * byte-identical to the vc216 base (args[2]).
 *
 * What this fixture cannot prove is named in the lane's
 * FREEZE-REPORT-LOOP.md (device proof owed): the live
 * 8-attempt loop pivoting on the phone, the wiring's file
 * resolution against her real Linux tree, and the screen
 * signature's fidelity on real phone_hands results.
 *
 * Usage: LoopRecoveryFixture <tempdir> <laneRoot> <baseRoot>
 */
object LoopRecoveryFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun args(vararg kv: Pair<String, String>): String {
        val o = JSONObject()
        for ((k, v) in kv) o.put(k, v)
        return o.toString()
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val base = File(args[2])
        fun src(name: String): String =
            File(root, "project/src/com/nova/agent/$name").readText()
        fun baseBytes(name: String): ByteArray =
            File(base, "project/src/com/nova/agent/$name").readBytes()
        fun bytes(name: String): ByteArray =
            File(root, "project/src/com/nova/agent/$name").readBytes()

        // ---------- the owner's text + the budget ----------
        check(
            "directive.verbatim",
            NovaLoopRecovery.PIVOT_DIRECTIVE ==
                "The previous action failed to make progress. Do not repeat the same action " +
                "or navigation sequence. Inspect the current state, identify the obstacle, " +
                "and select a different supported method. Verify the result before continuing."
        )
        check(
            "directive.note-carries-it-verbatim",
            NovaLoopRecovery.pivotNote("shell", "F.kt").contains(NovaLoopRecovery.PIVOT_DIRECTIVE)
        )
        check("budget.one-pivot-per-turn", NovaLoopRecovery.MAX_RECOVERY_PIVOTS == 1)
        check("budget.streak-limit-two", NovaLoopRecovery.FAILURE_STREAK_LIMIT == 2)

        // ---------- target / method extraction ----------
        val f = "nova-source-work/com/nova/agent/NovaSelfMaintainDoor.kt"
        val patchA = args("command" to "patch -p1 $f < strike-a.patch")
        val patchB = args("command" to "patch -p1 $f < strike-b.patch")
        val patchC = args("command" to "patch -p1 $f < strike-c.patch")
        val sedF = args("command" to "sed -i 's/old/new/' $f")
        check("target.object-not-instrument", NovaLoopRecovery.targetKeyOf("shell", patchA) == f)
        check(
            "target.cd-prefixed-command",
            NovaLoopRecovery.targetKeyOf(
                "shell", args("command" to "cd nova-source-work && patch -p1 com/nova/agent/NovaSelfMaintainDoor.kt < strike-a.patch")
            ) == f
        )
        check(
            "target.explicit-cwd-qualifies-relative-file",
            NovaLoopRecovery.targetKeyOf(
                "shell", args("cwd" to "projects/nova", "command" to "patch -p1 src/Main.kt < fix.patch")
            ) == "projects/nova/src/Main.kt"
        )
        check("method.patch", NovaLoopRecovery.methodKeyOf("shell", patchA) == "patch")
        check(
            "method.cd-prefixed",
            NovaLoopRecovery.methodKeyOf(
                "shell", args("command" to "cd nova-source-work && patch -p1 $f < strike-a.patch")
            ) == "patch"
        )
        check(
            "method.git-subcommand",
            NovaLoopRecovery.methodKeyOf("shell", args("command" to "git apply strike-a.patch")) == "git apply"
        )
        check("method.sed", NovaLoopRecovery.methodKeyOf("shell", sedF) == "sed")
        check(
            "target.hands-is-screen",
            NovaLoopRecovery.targetKeyOf("phone_hands", args("action" to "tap")) == "screen"
        )
        check(
            "target.explicit-path-arg",
            NovaLoopRecovery.targetKeyOf(
                "device_files", args("action" to "read_text", "path" to "/sdcard/notes.txt")
            ) == "/sdcard/notes.txt"
        )
        check(
            "footprint.joins-resolved-hashes",
            NovaLoopRecovery.stateFootprint("shell", patchA) { p -> if (p == f) "h1" else null } ==
                "$f=h1"
        )
        check(
            "footprint.unresolved-is-unmeasured",
            NovaLoopRecovery.stateFootprint("shell", patchA) { null } == ""
        )
        check(
            "footprint.relative-file-is-qualified-by-cwd",
            NovaLoopRecovery.stateFilesOf(
                "shell", args("cwd" to "projects/nova", "command" to "kotlinc src/Main.kt")
            ) == listOf("projects/nova/src/Main.kt")
        )

        // ---------- failure classification ----------
        val failPatch1 =
            "Shell command failed — exit 1. The patch did not apply.\n" +
                "Output (tail):\nhunk 3 FAILED at 218 — the context lines differ"
        val failPatch2 =
            "Shell command failed — exit 2. Misapplied patch.\n" +
                "Output (tail):\nmalformed patch at line 44"
        val shellOk = "Shell command finished — exit 0.\nOutput (tail):\ndone"
        check(
            "class.shell-failure",
            NovaLoopRecovery.failureKindOf(failPatch1) == "error:shell command failed"
        )
        check("class.shell-success-with-failure-words-in-tail",
            NovaLoopRecovery.failureKindOf(
                "Shell command finished — exit 0.\nOutput (tail):\n2 tests failed — see log"
            ) == ""
        )
        check("class.shell-ok", NovaLoopRecovery.failureKindOf(shellOk) == "")
        val tailPermission = failPatch1 + "\nOutput tail: permission denied was printed by the compiler"
        val tailTracker = NovaLoopRecovery.Tracker()
        tailTracker.note("shell", patchA, "H0", "H0", tailPermission)
        check("wall.shell-error-phrase-in-tail-still-counts", tailTracker.streakOf("shell", f) == 1)
        check(
            "class.identities-differ-across-errors",
            NovaLoopRecovery.failureIdentityOf(failPatch1) !=
                NovaLoopRecovery.failureIdentityOf(failPatch2)
        )

        // ---------- (a) + (b): the 8-attempt replay ----------
        // Two failed diff corrections — differing patch files
        // (different arguments), differing error texts, the
        // target file's hash UNCHANGED — pivot at failure 2.
        val tr = NovaLoopRecovery.Tracker()
        val d1 = tr.note("shell", patchA, "H0", "H0", failPatch1)
        check("case-b.first-failure-counts", d1 == NovaLoopRecovery.Tracker.Decision.Continue &&
            tr.streakOf("shell", f) == 1)
        val d2 = tr.note("shell", patchB, "H0", "H0", failPatch2)
        check(
            "case-a.pivot-at-failure-two",
            d2 is NovaLoopRecovery.Tracker.Decision.Pivot &&
                (d2 as NovaLoopRecovery.Tracker.Decision.Pivot).tool == "shell" &&
                d2.targetKey == f
        )
        check("case-a.budget-spent-once", tr.pivotsSpent == 1)
        // The same method re-dressed (a third patch file,
        // same verb, same target, no new evidence) is refused
        // at the door; a different method is admitted.
        val refusal = NovaLoopRecovery.doorRefusalFor(tr, "shell", patchC)
        check(
            "replay.redressed-method-refused",
            refusal != null && refusal.startsWith("Not run —") &&
                NovaLoopHarness.isRefusal(refusal) && !NovaLoop.outcomeOk(refusal)
        )
        check(
            "replay.different-method-admitted",
            NovaLoopRecovery.doorRefusalFor(tr, "shell", sedF) == null
        )
        // ---------- (d): the alternative fails twice ----------
        val d3 = tr.note("shell", sedF, "H0", "H0", failPatch1)
        check("case-d.first-alt-failure-counts",
            d3 == NovaLoopRecovery.Tracker.Decision.Continue && tr.streakOf("shell", f) == 1)
        val d4 = tr.note("shell", sedF, "H0", "H0", failPatch2)
        check(
            "case-d.second-alt-failure-blocks-naming-the-blocker",
            d4 is NovaLoopRecovery.Tracker.Decision.Blocked &&
                (d4 as NovaLoopRecovery.Tracker.Decision.Blocked).tool == "shell" &&
                d4.targetKey == f && d4.kind == "error:shell command failed" &&
                NovaLoopRecovery.blockedLine(d4.tool, d4.targetKey, d4.kind)
                    .contains("shell") &&
                NovaLoopRecovery.blockedLine(d4.tool, d4.targetKey, d4.kind).contains(f) &&
                NovaLoopRecovery.blockedLine(d4.tool, d4.targetKey, d4.kind)
                    .contains("error:shell command failed")
        )
        // The budget never refills: a fresh tool's own double
        // failure now blocks too — no second pivot, ever.
        val bp = args("goal" to "rebuild the diff target")
        check(
            "budget.never-refills",
            tr.note("build_project", bp, "", "", failPatch1) ==
                NovaLoopRecovery.Tracker.Decision.Continue &&
                tr.note("build_project", bp, "", "", failPatch1) is
                NovaLoopRecovery.Tracker.Decision.Blocked &&
                tr.pivotsSpent == 1
        )

        // ---------- (c): progress resets the streak ----------
        val tr2 = NovaLoopRecovery.Tracker()
        val g = "src/Main.kt"
        val sedG = args("command" to "sed -i 's/a/b/' $g")
        tr2.note("shell", sedG, "A", "A", failPatch1)
        check("case-c.streak-after-one-failure", tr2.streakOf("shell", g) == 1)
        tr2.note("shell", sedG, "A", "B", shellOk)
        check("case-c.landing-edit-resets", tr2.streakOf("shell", g) == 0)
        val afterReset = tr2.note("shell", sedG, "B", "B", failPatch1)
        check(
            "case-c.one-failure-after-reset-no-pivot",
            afterReset == NovaLoopRecovery.Tracker.Decision.Continue &&
                tr2.streakOf("shell", g) == 1
        )
        // A failure that MOVES the state is convergence, not
        // circling: it resets the streak too.
        tr2.note("shell", sedG, "B", "C", failPatch2)
        check("progress.failure-that-moves-state-resets", tr2.streakOf("shell", g) == 0)

        // ---------- the unmeasurable fallback ----------
        // No state can be measured (no files named, no path
        // arg): the failure's identity governs. A moved error
        // is progress; the same error twice is the streak.
        val tr3 = NovaLoopRecovery.Tracker()
        val bpArgs = args("goal" to "compile the module")
        val errA = "Error: compilation failed — unresolved reference: alpha"
        val errB = "Error: compilation failed — type mismatch: beta"
        tr3.note("build_project", bpArgs, "", "", errA)
        check("fallback.first-failure-counts", tr3.streakOf("build_project", "") == 1)
        tr3.note("build_project", bpArgs, "", "", errB)
        check("fallback.moved-error-is-progress", tr3.streakOf("build_project", "") == 0)
        tr3.note("build_project", bpArgs, "", "", errB)
        check("fallback.same-error-counts-again", tr3.streakOf("build_project", "") == 1)
        check(
            "fallback.same-error-twice-pivots",
            tr3.note("build_project", bpArgs, "", "", errB) is
                NovaLoopRecovery.Tracker.Decision.Pivot
        )

        // A build can emit a different timestamped/log-tail each
        // time it fails. Those diagnostics are not successful evidence
        // and must not keep a repeated no-progress build alive.
        val buildTracker = NovaLoopRecovery.Tracker()
        val buildArgs = args("project" to "projects/clone", "type" to "debug")
        val envFailure1 = "Build didn't finish — packaging script failed.\nmissing /usr/bin/env"
        val envFailure2 = "Build didn't finish — packaging script failed.\nmissing /usr/bin/env\njob 42"
        check(
            "build.failure-log-is-not-new-evidence",
            buildTracker.note("build_project", buildArgs, "", "", envFailure1) ==
                NovaLoopRecovery.Tracker.Decision.Continue &&
                buildTracker.note("build_project", buildArgs, "", "", envFailure2) is
                NovaLoopRecovery.Tracker.Decision.Pivot &&
                buildTracker.streakOf("build_project", "projects/clone") == 0
        )

        // ---------- new evidence reopens a closed approach ----------
        val tr4 = NovaLoopRecovery.Tracker()
        tr4.note("shell", patchA, "H0", "H0", failPatch1)
        tr4.note("shell", patchB, "H0", "H0", failPatch2)
        check(
            "evidence.closed-before-evidence",
            NovaLoopRecovery.doorRefusalFor(tr4, "shell", patchC) != null
        )
        tr4.note(
            "device_files",
            args("action" to "read_text", "path" to f),
            "", "",
            "Read back 212 lines from the file — its current contents follow."
        )
        check(
            "evidence.new-data-reopens",
            NovaLoopRecovery.doorRefusalFor(tr4, "shell", patchC) == null
        )

        // ---------- (e): A→B→A→B screen navigation ----------
        val tr5 = NovaLoopRecovery.Tracker()
        val handsArgs = args("action" to "tap", "target" to "Apps")
        val screenA = "Screen: home. Targets: 1 Apps, 2 Settings, 3 Files."
        val screenB = "Screen: Apps drawer. Targets: 1 Nova, 2 Back."
        tr5.note("phone_hands", handsArgs, "", "", screenA)
        tr5.note("phone_hands", handsArgs, "", "", screenB)
        val revisit1 = tr5.note("phone_hands", handsArgs, "", "", screenA)
        check(
            "case-e.first-revisit-counts-no-progress",
            revisit1 == NovaLoopRecovery.Tracker.Decision.Continue &&
                tr5.streakOf("phone_hands", "screen") == 1
        )
        check(
            "case-e.abab-pivots-at-second-revisit",
            tr5.note("phone_hands", handsArgs, "", "", screenB) is
                NovaLoopRecovery.Tracker.Decision.Pivot
        )
        val tr5b = NovaLoopRecovery.Tracker()
        val handsErr = "Error: the tap could not be carried out — the screen changed under it."
        tr5b.note("phone_hands", handsArgs, "", "", handsErr)
        check(
            "case-e.hands-failures-count-too",
            tr5b.note("phone_hands", handsArgs, "", "", handsErr) is
                NovaLoopRecovery.Tracker.Decision.Pivot
        )

        // ---------- walls + refusals are not attempts ----------
        val tr6 = NovaLoopRecovery.Tracker()
        val killed =
            "Shell command was killed before it finished — no exit code came back. " +
                "Her Linux engine was stopped mid-command."
        check(
            "walls.wall-result-moves-nothing",
            tr6.note("shell", patchA, "H0", "H0", killed) ==
                NovaLoopRecovery.Tracker.Decision.Continue &&
                tr6.streakOf("shell", f) == 0
        )
        check(
            "walls.refusal-moves-nothing",
            tr6.note("shell", patchA, "H0", "H0", NovaLoop.doorClosedText("shell")) ==
                NovaLoopRecovery.Tracker.Decision.Continue &&
                tr6.streakOf("shell", f) == 0
        )

        // ---------- (g): a fresh turn is a clean slate ----------
        val fresh = NovaLoopRecovery.Tracker()
        check(
            "case-g.fresh-tracker-clean",
            fresh.pivotsSpent == 0 && fresh.streakOf("shell", f) == 0 &&
                NovaLoopRecovery.doorRefusalFor(fresh, "shell", patchC) == null
        )

        // ---------- the wiring (source legs) ----------
        val chat = src("NovaChat.kt")
        val loop = src("NovaLoop.kt")
        val turnCtx = src("NovaTurnContext.kt")
        val recovery = src("NovaLoopRecovery.kt")
        check(
            "wire.door-at-funnel",
            chat.contains(
                "NovaLoopRecovery.doorRefusalFor(ctx.loopGuard.recovery, call.name, call.argsJson)"
            )
        )
        check(
            "wire.pre-state-captured",
            chat.contains(
                "val recoveryPre = NovaLoopRecovery.stateFootprint(c.name, c.argsJson, ::recoveryFileHash)"
            )
        )
        check(
            "wire.note-at-the-loop-seam",
            chat.contains(
                "ctx.loopGuard.recovery.note(c.name, c.argsJson, recoveryPre, recoveryPost, resultText)"
            )
        )
        check(
            "wire.pivot-note-injected",
            chat.contains("NovaLoopRecovery.pivotNote(pv.tool, pv.targetKey)")
        )
        check(
            "wire.blocked-settles-naming-blocker",
            chat.contains("NovaLoopRecovery.blockedLine(rd.tool, rd.targetKey, rd.kind)")
        )
        check(
            "guard.carries-the-tracker",
            loop.contains("val recovery: NovaLoopRecovery.Tracker = NovaLoopRecovery.Tracker()")
        )
        check(
            "case-g.tracker-is-per-turn",
            turnCtx.contains("val loopGuard: NovaLoop.Guard = NovaLoop.Guard(")
        )
        // (f) STOP during recovery: the standing stop poll
        // stands BEFORE the dispatch in the round loop, the
        // pivot landing executes nothing, and the recovery
        // file itself holds no execution machinery at all.
        check(
            "case-f.stop-poll-before-dispatch",
            chat.indexOf("stoppedSettle = true") in 0 until
                chat.indexOf("val resultText = executeToolStepped(ctx, c)")
        )
        val pvIdx = chat.indexOf("val pv = recoveryPivot")
        val pivotBlock = chat.substring(
            pvIdx,
            chat.indexOf("if (System.currentTimeMillis() > deadline)", pvIdx)
        )
        check("case-f.pivot-landing-executes-nothing", !pivotBlock.contains("executeTool"))
        check(
            "case-f.recovery-is-pure-bookkeeping",
            !recovery.contains("executeTool") && !recovery.contains("Thread(") &&
                !recovery.contains("ProcessBuilder")
        )
        // The standing machinery's pins: the round cap's
        // settle, the duplicate door, §STOP-FIX's call site
        // and §CHAIN-RESTORE's read door all stand as frozen.
        check(
            "standing.round-cap-settle",
            chat.contains("NovaFailureTell.capLine(rounds, lastToolName, lastToolResult)")
        )
        check(
            "standing.duplicate-door",
            loop.contains("fun doorClosedText(name: String)") &&
                loop.contains("Verdict.Rewind")
        )
        check(
            "standing.stop-fix-callsite",
            chat.contains("stopRequested = automationStop(ctx)")
        )
        check(
            "standing.chain-restore-door",
            src("NovaBrains.kt").contains("chainForRead(pick, ids)")
        )

        // ---------- the neighbours stand byte-identical ----------
        // RE-PIN (parent, final proof road — RP-216-FP2, the
        // RP-216-O5 house precedent): NovaPhoneHands.kt left this
        // list when final cut 2 (§STEPS-INFORMATION, DESIGN §4.1
        // item 7) landed its ONE ordered seam in that file —
        // runHands' success-settle found fill, parent diff-verified
        // as the settle seam only. §LOOP-RECOVERY's own subject in
        // that file — the §STOP-FIX drive-stop discipline — stands
        // pinned by StopFixFixture and by this fixture's standing.*
        // source legs; this pin's subject is §LOOP-RECOVERY's own
        // delta, which never touched the file.
        // RE-PIN (build 31 freeze, RP-31-G1, same house form):
        // NovaGate.kt leaves this list — §GATES-TO-PERMISSIONS
        // (owner's order, 2026-12-02 23:19 EST) landed its ONE
        // ordered seam there: moneyLockStanding + the purchases
        // branches of mode()/setMode() keyed on it, diff-verified
        // against this base as the money-lock seam only (3 hunks).
        // §LOOP-RECOVERY's own delta never touched the file; the
        // seam itself stands pinned by GatesToPermissionsFixture.
        for (untouched in listOf(
            "NovaTurnWall.kt", "NovaLoopHarness.kt",
            "NovaSelfDrive.kt", "NovaAccessibilityService.java"
        )) {
            check(
                "neighbours.${untouched}-untouched",
                bytes(untouched).contentEquals(baseBytes(untouched))
            )
        }

        if (failures == 0) {
            println("LOOPRECOVERY FIXTURE: ALL PASS")
        } else {
            println("LOOPRECOVERY FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
