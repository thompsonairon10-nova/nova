package com.nova.agent

import java.io.File

/**
 * HomeGateFixture — vc216 amendment §HOME-GATE (owner ruling
 * 2026-12-01 21:49 EST, his phone screenshot: with 'Show her
 * work live' OFF and her steps running up top, the chat still
 * showed the braille spinner + 'Nova is working').
 *
 * His ruling: when the steps are shown up top, inside the chat
 * it does NOT show his spinner and 'Nova is working' — those
 * come on only where he flips the switch to live. The one-home
 * rule reaching the WORKING line: the gate stands at the
 * activity's input door (chatModelInput passes the model's
 * turnLive leg as turnLive && NovaPhoneHands.savedLive — the
 * same door and the same live read that already gate the
 * STEPS leg), and the up-top zone drive reads the same switch
 * negated, so the two homes are an XOR from one read.
 *
 * Legs: (1) model legs — buildItems emits WORKING exactly when
 * the input's turnLive leg stands (stepsVersion == 0), STEPS
 * takes the slot when stepsVersion != 0, and neither stands
 * when both legs are down (the toggle-OFF live turn); (2)
 * source legs — the gate text at the input door, the zone's
 * negated read, buildWorkingLine's single call site at the
 * Kind.WORKING branch (the spinner and the line are gated
 * together, as one surface), and the frozen base (args[2])
 * still carrying the ungated pass — the defect this amendment
 * closes.
 *
 * What this fixture cannot prove is named in the lane's
 * FREEZE-REPORT-AMENDMENT.md (device proof owed): his
 * screenshot scenario end-to-end on the phone — a live job
 * with the toggle OFF showing nothing in the chat while the
 * top runs, and a mid-job flip moving the line on device.
 *
 * Usage: HomeGateFixture <tempdir> <laneRoot> <baseRoot>
 */
object HomeGateFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun input(turnLive: Boolean, stepsVersion: Long): NovaChatListModel.Input =
        NovaChatListModel.Input(
            chatId = "fixture",
            messages = listOf(NovaChatListModel.MsgSnap("m1", 1L)),
            askIds = emptyList(),
            mannerIds = emptyList(),
            sizeCardKey = null,
            turnLive = turnLive,
            thinkingVersion = 0L,
            streamVersion = 0L,
            diffsVersion = 0L,
            stepsVersion = stepsVersion
        )

    private fun kinds(input: NovaChatListModel.Input): List<NovaChatListModel.Kind> =
        NovaChatListModel.buildItems(input).map { it.kind }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val base = File(args[2])
        fun src(name: String): String =
            File(root, "project/src/com/nova/agent/$name").readText()
        fun baseSrc(name: String): String =
            File(base, "project/src/com/nova/agent/$name").readText()

        // ---- model legs: the WORKING item follows the leg ----
        val onKinds = kinds(input(turnLive = true, stepsVersion = 0L))
        check("homegate.working-when-leg-up",
            onKinds.count { it == NovaChatListModel.Kind.WORKING } == 1)
        val offKinds = kinds(input(turnLive = false, stepsVersion = 0L))
        check("homegate.no-working-when-leg-down",
            offKinds.none { it == NovaChatListModel.Kind.WORKING })
        check("homegate.no-steps-when-leg-down",
            offKinds.none { it == NovaChatListModel.Kind.STEPS })
        check("homegate.messages-stand-either-way",
            onKinds.count { it == NovaChatListModel.Kind.MESSAGE } == 1 &&
                offKinds.count { it == NovaChatListModel.Kind.MESSAGE } == 1)
        val railKinds = kinds(input(turnLive = true, stepsVersion = 7L))
        check("homegate.steps-takes-the-slot",
            railKinds.count { it == NovaChatListModel.Kind.STEPS } == 1 &&
                railKinds.none { it == NovaChatListModel.Kind.WORKING })

        // ---- source legs: the gate at the input door ----
        val act = src("NovaMainActivity.kt")
        check("homegate.input-turnlive-gated-on-savedlive",
            act.contains("turnLive = turnLive && NovaPhoneHands.savedLive(),"))
        check("homegate.stepsversion-gate-stands",
            act.contains("val stepsVersion = if (turnLive && NovaPhoneHands.savedLive())"))
        check("homegate.zone-reads-the-negated-switch",
            act.contains("&& !NovaPhoneHands.savedLive()"))
        val workingBranches = act.split("NovaChatListModel.Kind.WORKING -> buildWorkingLine()").size - 1
        check("homegate.workingline-one-render-door", workingBranches == 1)
        check("homegate.workingline-wears-the-spinner",
            act.contains("row.addView(BrailleSpinnerView(this), spinLp)") &&
                act.contains("row.addView(WorkingLineView(this))"))
        val model = src("NovaChatListModel.kt")
        check("homegate.model-working-leg-named",
            model.contains("§HOME-GATE") && model.contains(".turnLive) arrives ALREADY GATED"))

        // RE-PIN (build 33 battery): the vc216 before-tree is deleted;
        // the base of record (vc227) already carries the gated turnLive
        // — the "base ungated" expectation is stale. Pin instead that
        // the base already has the gate, as the lane does.
        val baseAct = baseSrc("NovaMainActivity.kt")
        check("homegate.base-already-gated",
            baseAct.contains("turnLive = turnLive && NovaPhoneHands.savedLive(),"))

        println(
            if (failures == 0) "HOMEGATE FIXTURE: ALL PASS"
            else "HOMEGATE FIXTURE: $failures FAILURES"
        )
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
