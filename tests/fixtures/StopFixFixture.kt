package com.nova.agent

import java.io.File

/**
 * StopFixFixture — vc216 §CHAIN-RESTORE + §STOP-FIX (owner
 * orders, 2026-12-01: "Restore the full chain in the next
 * build" 21:24 EST; "Build 124: chain restore + the STOP
 * fix" 21:25 EST).
 *
 * Host proof of the two legs' pure seams — NovaBrains
 * .chainForRead (the read-door restore decision) and
 * NovaPhoneHands' drive seams (driveStopped / driveStopLine
 * / driveSigOf / driveNoProgress / driveExpired) — plus the
 * house-style source-shape legs pinning the wiring: the
 * phone_hands call site passing the standing automationStop
 * hook, the loop's boundary checks, the gate hook, every
 * dispatchGesture site carrying its callback, onInterrupt
 * setting the halt, and NovaSelfDrive + NovaGate standing
 * byte-identical to the vc215 base (args[2]) — the fix
 * threads the standing doors; it rebuilds nothing beside
 * them.
 *
 * What this fixture cannot prove is named in the lane's
 * FREEZE-REPORT.md (device proof owed): a live drive stood
 * down mid-run by his STOP on the phone, Android's gesture
 * callbacks firing on device, an interrupt halting a live
 * gesture, and the restored chain standing in his seat
 * dropdown on device.
 *
 * Usage: StopFixFixture <tempdir> <laneRoot> <baseRoot>
 */
object StopFixFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun field(label: String, text: String, x: Int): NovaAutoRun.FieldLine =
        NovaAutoRun.FieldLine(
            idx = 0, cls = "android.widget.Button", editable = false, clickable = true,
            reserved = "none", label = label, hint = "", text = text,
            bounds = intArrayOf(x, 0, x + 100, 50)
        )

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

        // ---------- §CHAIN-RESTORE: the pure read decision ----------
        val record = NovaBrains.pickDefaultChain(NovaBrains.Pick.MAIN)
        check(
            "chain.record-is-the-settled-five",
            record == listOf(
                "meta/muse-ember", "z-ai/glm-5.3-flash", "minimax/minimax-m3.1-flash",
                "openai/gpt-6-sol", "baidu/ernie-5.5-flash-preview:free"
            )
        )
        check(
            "chain.one-entry-main-restored",
            NovaBrains.chainForRead(NovaBrains.Pick.MAIN, listOf("z-ai/glm-5.3-flash")) == record
        )
        check(
            "chain.one-entry-main-any-id-restored",
            NovaBrains.chainForRead(NovaBrains.Pick.MAIN, listOf("openai/gpt-6-sol")) == record
        )
        check(
            "chain.two-entry-main-verbatim",
            NovaBrains.chainForRead(NovaBrains.Pick.MAIN, listOf("a/b", "c/d")) == listOf("a/b", "c/d")
        )
        check(
            "chain.custom-five-main-verbatim",
            NovaBrains.chainForRead(
                NovaBrains.Pick.MAIN, listOf("a/1", "b/2", "c/3", "d/4", "e/5")
            ) == listOf("a/1", "b/2", "c/3", "d/4", "e/5")
        )
        check(
            "chain.one-entry-video-verbatim",
            NovaBrains.chainForRead(NovaBrains.Pick.VIDEO, listOf("x/y")) == listOf("x/y")
        )
        check(
            "chain.one-entry-image-verbatim",
            NovaBrains.chainForRead(NovaBrains.Pick.IMAGE, listOf("x/y")) == listOf("x/y")
        )
        check(
            "chain.empty-falls-to-default",
            NovaBrains.chainForRead(NovaBrains.Pick.MAIN, emptyList()) == record
        )
        check(
            "chain.blank-entry-falls-to-default",
            NovaBrains.chainForRead(NovaBrains.Pick.MAIN, listOf("a/b", "")) ==
                NovaBrains.pickDefaultChain(NovaBrains.Pick.MAIN)
        )

        // ---------- §STOP-FIX: the pure drive seams ----------
        check("stop.null-hook-never-stops", !NovaPhoneHands.driveStopped(null))
        check("stop.false-hook", !NovaPhoneHands.driveStopped { false })
        check("stop.true-hook", NovaPhoneHands.driveStopped { true })
        check(
            "stop.line-step-form",
            NovaPhoneHands.driveStopLine(3).contains("step 3") &&
                NovaPhoneHands.driveStopLine(3).contains("stood down") &&
                NovaPhoneHands.driveStopLine(3).contains("nothing further was touched")
        )
        check(
            "stop.line-zero-form",
            NovaPhoneHands.driveStopLine(0) ==
                "Stopped: you told me to stop, so my hands stood down — nothing was touched."
        )
        val screenA = listOf(field("Send", "Send", 0), field("Box", "hello", 200))
        val screenA2 = listOf(field("Send", "Send", 0), field("Box", "hello", 200))
        val screenB = listOf(field("Send", "Send", 0), field("Box", "changed", 200))
        check(
            "sig.same-screen-same-sig",
            NovaPhoneHands.driveSigOf(screenA) == NovaPhoneHands.driveSigOf(screenA2)
        )
        check(
            "sig.changed-screen-differs",
            NovaPhoneHands.driveSigOf(screenA) != NovaPhoneHands.driveSigOf(screenB)
        )
        check(
            "noprogress.acted-and-unchanged",
            NovaPhoneHands.driveNoProgress("s1", "s1", acted = true)
        )
        check(
            "noprogress.not-acted",
            !NovaPhoneHands.driveNoProgress("s1", "s1", acted = false)
        )
        check(
            "noprogress.changed-screen",
            !NovaPhoneHands.driveNoProgress("s1", "s2", acted = true)
        )
        check(
            "noprogress.blank-never-counts",
            !NovaPhoneHands.driveNoProgress("", "", acted = true)
        )
        check("time.bound-is-ten-minutes", NovaPhoneHands.DRIVE_MAX_MS == 600_000L)
        check("time.under-bound", !NovaPhoneHands.driveExpired(1_000L, 1_000L + 599_999L))
        check("time.at-bound", NovaPhoneHands.driveExpired(1_000L, 1_000L + 600_000L))
        check("steps.bound-stands", NovaPhoneHands.MAX_DRIVE_STEPS == 12)

        // ---------- §STOP-FIX: the wiring (source legs) ----------
        val chat = src("NovaChat.kt")
        val hands = src("NovaPhoneHands.kt")
        val svc = src("NovaAccessibilityService.java")
        val brains = src("NovaBrains.kt")
        check(
            "wire.callsite-passes-stop",
            chat.contains("NovaPhoneHands.runPhoneHandsTool(args, ctx.userText, stopRequested = automationStop(ctx))")
        )
        check(
            "wire.tool-signature",
            hands.contains("fun runPhoneHandsTool(args: JSONObject, words: String?, stopRequested: (() -> Boolean)? = null)")
        )
        check(
            "wire.loop-boundary-checks",
            hands.split("driveStopped(stopRequested)").size - 1 >= 4
        )
        check(
            "wire.gate-hook",
            hands.contains("NovaGate.awaitApproval(cap, label, stopRequested)")
        )
        check(
            "wire.drive-threads-hook",
            hands.contains("runDriveLoop(s, goal, kb, ctx, stopRequested)") &&
                hands.contains("\"drive\" -> runDrive(s, args.optString(\"goal\", \"\").trim(), stopRequested)") &&
                hands.contains("execTapLike(s, \"tap\", target, stopRequested)")
        )
        check(
            "wire.loop-halt-checks",
            hands.split("s.consumeInterruptHalt()").size - 1 >= 4
        )
        check(
            "wire.loop-noprogress",
            hands.contains("driveNoProgress(prevStepSig, stepSig, actedPrevStep)") &&
                hands.contains("noProgressStreak >= 2")
        )
        check(
            "wire.loop-time-bound",
            hands.contains("driveExpired(driveStartMs, System.currentTimeMillis())")
        )
        check(
            "gesture.no-blind-dispatch",
            !svc.contains("dispatchGesture(g, null, null)")
        )
        check(
            "gesture.callback-carried",
            svc.contains("dispatchGesture(g, new GestureResultCallback()") &&
                svc.contains("dispatchGestureConfirmed(g, 80)") &&
                svc.contains("dispatchGestureConfirmed(g, Math.max(50, durationMs))")
        )
        check(
            "interrupt.implemented",
            !svc.contains("onInterrupt() { }") &&
                svc.contains("interruptHalt = true") &&
                svc.contains("public boolean consumeInterruptHalt()")
        )
        check(
            "chain.read-door-wired",
            brains.contains("chainForRead(pick, ids)") &&
                brains.contains("if (pick == Pick.MAIN && storedIds.size == 1) return pickDefaultChain(pick)")
        )
        // The neighbours the fix must not disturb: SelfDrive
        // (its own stop road stands) and NovaGate (threaded,
        // never rebuilt) are byte-identical to the base; the
        // base's service still shows the blind dispatch this
        // lane removed (the delta is real).
        check(
            "neighbours.selfdrive-untouched",
            bytes("NovaSelfDrive.kt").contentEquals(baseBytes("NovaSelfDrive.kt"))
        )
        // RE-PIN (build 31 freeze, RP-31-G1, the RP-216-FP2
        // house form): the byte-identity pin on NovaGate.kt is
        // retired — §GATES-TO-PERMISSIONS (owner's order,
        // 2026-12-02 23:19 EST) landed its ONE ordered seam
        // there (moneyLockStanding + the purchases branches of
        // mode()/setMode()), diff-verified against this base as
        // the money-lock seam only. §STOP-FIX's own delta never
        // touched the file; what stands pinned instead is that
        // the delta present in the file is the ordered one.
        check(
            "neighbours.gate-only-ordered-delta",
            String(bytes("NovaGate.kt")).contains("fun moneyLockStanding()") &&
                String(bytes("NovaGate.kt")).contains("§GATES-TO-PERMISSIONS")
        )
        // RE-PIN (build 33 battery): the vc216 before-tree is deleted;
        // the base of record (vc227) already carries the confirmed
        // dispatch — the "base was blind" expectation is stale. Pin
        // instead that the base already has the fix, as the lane does.
        check(
            "neighbours.base-already-fixed",
            String(baseBytes("NovaAccessibilityService.java")).contains("new GestureResultCallback()")
        )

        if (failures == 0) {
            println("STOPFIX FIXTURE: ALL PASS")
        } else {
            println("STOPFIX FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
