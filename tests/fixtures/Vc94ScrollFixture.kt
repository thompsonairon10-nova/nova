package com.nova.agent

import java.io.File

/**
 * Vc94ScrollFixture — host proof for vc94 Order 7 (owner,
 * 2026-11-19 07:34 EST): the chat thread stays at the
 * bottom message, Muse's way — refined by the owner the
 * same minute: "It does a message at a time but always at
 * the bottom." Every landing — her completed message, a
 * step block, his send — ends with the thread sitting on
 * the newest message at the bottom.
 *
 * Two root gaps in the shipped follow model are what this
 * build closes, and both are proven here at the seams the
 * production render routes through:
 *
 *  (1) A SEND did not take the thread to the bottom. The
 *      follow machinery (UI SCROLL-1) only followed when
 *      the owner was already at the bottom; sendCurrent
 *      never set the follow state, so a message sent while
 *      scrolled up resolved "restore" and his own message
 *      landed out of view. vc94: sendCurrent sets the
 *      follow flag + the bottom intent BEFORE the send, so
 *      the send's render resolves "bottom" through the
 *      same applied-action machinery an entry uses
 *      (source-pinned below; the seam composition — forced
 *      following + count growth -> "bottom" — is proven
 *      on the host).
 *
 *  (2) A "bottom" landing pinned ONCE, at the first
 *      layout measure. Content settling late (a step
 *      block, an image, a late-measuring episode) grew
 *      the child after the pin, leaving the view short of
 *      the true bottom; the shortfall sampled as
 *      not-at-bottom and killed the follow — the drift he
 *      reported. vc94: the layout listener re-pins a
 *      "bottom" action on every layout pass until the
 *      child's height settles (chatBottomSettled — two
 *      consecutive equal heights), capped at 12 passes.
 *      The settle predicate is proven on the host; the
 *      listener wiring is source-pinned.
 *
 *      vc96 SUPERSESSION (owner's v15.5.7 device verdict,
 *      2026-11-19): the settle mechanism above FAILED on
 *      device — the reveal grows her finished message in
 *      place for up to 5s, and the predicate dies on its
 *      first plateau, ~600ms into a 5s growth (Defect A
 *      root cause: nova-vc96/workers/A-ROOTCAUSE.md). vc96
 *      replaces it with pin-until-user-scrolls-away
 *      (chatPinOnLayout, a persistent layout-change pin
 *      that follows the follow STATE). The settle pins in
 *      this fixture are corrected below to assert the old
 *      mechanism's absence; the behaviour proof lives in
 *      Vc96ScrollFixture. The rest of this fixture (the
 *      landing truth table, the send composition) stands
 *      unchanged — those decisions were never the defect.
 *
 * The standing calls are untouched: while he is at the
 * bottom the thread follows new content (count growth,
 * live-episode growth, in-place/streaming growth); a
 * scrolled-up reader is never yanked (his exact Y is
 * restored, the jump pill is his door down); her finished
 * message still auto-scrolls to the end (2026-11-18).
 *
 * Usage: Vc94ScrollFixture <tempdir> <treeRoot>
 */
object Vc94ScrollFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args.getOrElse(1) { args.getOrElse(0) { "." } })
        val mainSrc = File(root, "project/src/com/nova/agent/NovaMainActivity.kt").readText()

        // ---------- every landing ends at the bottom (following) ----------
        check(
            "vc94 scroll: her message lands while he is at the bottom — decision and follow action both resolve BOTTOM",
            NovaChat.scrollDecision(3, 4, 0, 0, wasAtBottom = true, chatChanged = false) == "bottom" &&
                NovaMainActivity.chatFollowAction("bottom", following = true, contentGrewInPlace = false, chatChanged = false) == "bottom"
        )
        check(
            "vc94 scroll: a step block lands (live count grows) while he is at the bottom — BOTTOM",
            NovaChat.scrollDecision(3, 3, 1, 2, wasAtBottom = true, chatChanged = false) == "bottom" &&
                NovaMainActivity.chatFollowAction("bottom", following = true, contentGrewInPlace = false, chatChanged = false) == "bottom"
        )
        check(
            "vc94 scroll: streaming text grows in place while he is at the bottom — the follow action upgrades RESTORE to BOTTOM",
            NovaChat.scrollDecision(3, 3, 0, 0, wasAtBottom = true, chatChanged = false) == "restore" &&
                NovaMainActivity.chatFollowAction("restore", following = true, contentGrewInPlace = true, chatChanged = false) == "bottom"
        )
        check(
            "vc94 scroll: at the bottom with no growth, his position IS the bottom (restore of the bottom offset; the follow pin holds it from there)",
            NovaMainActivity.chatFollowAtBottom(1500, 500, 2000, 96) &&
                NovaMainActivity.chatFollowAction("restore", following = true, contentGrewInPlace = false, chatChanged = false) == "restore"
        )

        // ---------- the scrolled-up reader is never yanked ----------
        check(
            "vc94 scroll: her message lands while he is scrolled up reading — no yank: the follow action restores his exact Y",
            NovaChat.scrollDecision(3, 4, 0, 0, wasAtBottom = false, chatChanged = false) == "none" &&
                NovaMainActivity.chatFollowAction("none", following = false, contentGrewInPlace = true, chatChanged = false) == "restore" &&
                !NovaMainActivity.chatFollowAtBottom(200, 500, 2000, 96)
        )

        // ---------- (1) a send lands the thread at the bottom ----------
        check(
            "vc94 scroll: the send composition — with the follow state the send sets, count growth resolves BOTTOM",
            NovaChat.scrollDecision(3, 4, 0, 0, wasAtBottom = true, chatChanged = false) == "bottom"
        )
        val sendRegion = mainSrc.substringAfter("private fun sendCurrent()").substringBefore("private fun attachIntent")
        check(
            "vc94 scroll: sendCurrent sets the follow flag and the bottom intent BEFORE NovaChat.sendUser runs",
            sendRegion.isNotEmpty() &&
                sendRegion.indexOf("chatWasAtBottom = true") >= 0 &&
                sendRegion.indexOf("pendingBottom = true") > sendRegion.indexOf("chatWasAtBottom = true") &&
                sendRegion.indexOf("NovaChat.sendUser(") > sendRegion.indexOf("pendingBottom = true")
        )

        // ---------- (2) a bottom landing settles at the bottom ----------
        // vc96 gate-expectation correction, pre-freeze (owner's
        // v15.5.7 device verdict, 2026-11-19; Defect A root
        // cause in nova-vc96/workers/A-ROOTCAUSE.md): the three
        // checks this section carried pinned the settle
        // mechanism itself — chatBottomSettled's truth table,
        // a growing-then-settling sequence through it, and the
        // listener's 12-pass-cap wiring strings. That mechanism
        // is the defect: a plateau (a reveal word that does not
        // wrap) reads as "settled" and kills the pin, and 12
        // passes is ~600ms against a 5s in-place reveal. The
        // expectations are superseded, not relaxed: this
        // section now pins the mechanism's ABSENCE, and the
        // replacement's behaviour (device-shape timelines,
        // reader protection, reveal arithmetic) is proven in
        // Vc96ScrollFixture.
        check(
            "vc96 correction: the vc94 settle mechanism is removed at the root — no settle predicate, no pass cap, no keepPinning state",
            !mainSrc.contains("chatBottomSettled") &&
                !mainSrc.contains("bottomPasses") &&
                !mainSrc.contains("keepPinning")
        )
        // Scrollfix gate-expectation correction, pre-freeze
        // (2026-11-22, Stage B lane): the one-shot layout
        // listener existed to apply a render's action to a
        // view that did not exist when the action was decided.
        // Stage B's surface stands across renders, so the
        // action applies in the render pass itself and there
        // is no listener to remove. Superseded, not relaxed —
        // this check pins the listener's ABSENCE plus the
        // direct application, in this file's own
        // vc96-correction form.
        check(
            "vc94 scroll (Stage B form): no one-shot layout listener remains — the render applies its decided bottom directly on the standing view",
            !mainSrc.contains("removeOnGlobalLayoutListener(this)") &&
                mainSrc.contains("if (appliedAction == \"bottom\")")
        )

        if (failures > 0) {
            println("VC94-SCROLL: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC94-SCROLL: ALL PASS")
    }
}
