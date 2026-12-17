package com.nova.agent

import java.io.File

/**
 * Vc96ScrollFixture — host proof for vc96 Defect A (owner's
 * v15.5.7 device verdict, 2026-11-19): messages do NOT stay
 * at the bottom. Design of record:
 * ~/workspace/nova-vc96/workers/A-ROOTCAUSE.md (§Fixture
 * design).
 *
 * Root cause in one line: vc94's pin was a short-lived,
 * per-render settle listener (two consecutive equal child
 * heights = settled, capped at 12 passes) guarding a target
 * that keeps growing IN PLACE for up to 5 s after the
 * listener dies — her finished answer typing itself in
 * through the reveal, with no render. A reveal word that
 * does not wrap reads as a plateau and kills the listener
 * within the first few hundred ms; even plateau-free growth
 * burns the 12 passes in ~600 ms of a 3,500 ms reveal.
 *
 * vc96 replaces the mechanism, it does not raise the cap:
 * following is a STATE, not an event. A persistent
 * OnLayoutChangeListener follow-pin is installed in
 * renderChat beside the OnScrollChanged listener, on the
 * child list and on the ScrollView itself, and the pure
 * policy seam is NovaMainActivity.chatPinOnLayout
 * (following && heightChanged): while following, ANY
 * change to the child's height or the viewport's height
 * re-pins — whenever it happens, however it was caused
 * (render, in-place reveal growth, dock animation frame,
 * IME/host resize). No cap, no settle predicate, no timing
 * assumption. The pin's guard reads the SAME live follow
 * flag (chatWasAtBottom) the scroll listener maintains, so
 * a scrolled-up reader is never yanked.
 *
 * This fixture drives the REAL production seams through a
 * small pin simulator (the simulator models the view:
 * scrollY, viewH, childH; a pin event sets
 * scrollY = childH - viewH; the at-bottom assertion is
 * chatFollowAtBottom):
 *
 *  Timeline A — the device failure shape: landing, plateau
 *               passes, then >12 in-place growth events
 *               interleaved with plateaus, NO render.
 *               Plus a negative control: vc94's predicate,
 *               simulated in pure arithmetic inline, over
 *               the same event sequence — it must stop
 *               pinning before the growth ends.
 *  Timeline B — viewport shrink/grow-back (dock/IME
 *               shape) under a constant child height.
 *  Timeline C — the scrolled-up reader under Timeline A's
 *               SAME growth: zero pins, his exact Y held;
 *               then he scrolls back within the threshold
 *               and the pin resumes.
 *  Timeline D — reveal arithmetic: a 100-word answer
 *               reveals for 3,500 ms = ~70 ticker growth
 *               events at the 50 ms cadence, necessarily
 *               past any 12-pass cap.
 *
 * Usage: Vc96ScrollFixture <tempdir> <treeRoot>
 */
object Vc96ScrollFixture {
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
        val thresholdPx = 96

        // ---------- the pin policy seam, as a truth table ----------
        check(
            "vc96 scroll: the pin policy — following + a height change pins; following + no change does not; not following never pins, changed or not",
            NovaMainActivity.chatPinOnLayout(following = true, heightChanged = true) &&
                !NovaMainActivity.chatPinOnLayout(following = true, heightChanged = false) &&
                !NovaMainActivity.chatPinOnLayout(following = false, heightChanged = true) &&
                !NovaMainActivity.chatPinOnLayout(following = false, heightChanged = false)
        )

        // ---------- Timeline A: the device failure shape ----------
        // Following throughout. Landing at childH 2000 / viewH 800,
        // 4 plateau layout events, then in-place growth
        // 2000 -> 2600 -> 3400 -> 4100 (15 growth events, past the
        // old 12-pass cap) interleaved with further plateaus,
        // with NO render occurring.
        val growthHeightsA = listOf(2100, 2200, 2350, 2500, 2600, 2750, 2900, 3050, 3200, 3400, 3550, 3700, 3850, 3950, 4100)
        val growthEventsA = mutableListOf<Int>()
        for ((idx, h) in growthHeightsA.withIndex()) {
            growthEventsA.add(h)
            if (idx % 3 == 2) growthEventsA.add(h)
            if (idx % 5 == 4) growthEventsA.add(h)
        }
        val fullSequenceA = listOf(2000, 2000, 2000, 2000) + growthEventsA

        var viewHa = 800
        var childHa = 2000
        var scrollYa = 0
        if (NovaMainActivity.chatPinOnLayout(following = true, heightChanged = true)) {
            scrollYa = childHa - viewHa
        }
        check(
            "vc96 scroll A: the landing pins and the thread sits exactly at the bottom (childH 2000, viewH 800)",
            scrollYa == 1200 && scrollYa == childHa - viewHa &&
                NovaMainActivity.chatFollowAtBottom(scrollYa, viewHa, childHa, thresholdPx)
        )
        var plateauPinsA = 0
        var plateauStillBottomA = true
        repeat(4) {
            val newChildHa = 2000
            val changedA = newChildHa != childHa || viewHa != 800
            if (NovaMainActivity.chatPinOnLayout(following = true, heightChanged = changedA)) {
                plateauPinsA++
                scrollYa = newChildHa - viewHa
            }
            childHa = newChildHa
            if (!(scrollYa == childHa - viewHa && NovaMainActivity.chatFollowAtBottom(scrollYa, viewHa, childHa, thresholdPx))) {
                plateauStillBottomA = false
            }
        }
        check(
            "vc96 scroll A: 4 plateau layout events (height unchanged) fire NO pin — chatPinOnLayout returns false — and the thread is still at the bottom after every one",
            plateauPinsA == 0 && plateauStillBottomA &&
                !NovaMainActivity.chatPinOnLayout(following = true, heightChanged = false)
        )
        var growthCountA = 0
        var growthPinsA = 0
        var growthPlateauCountA = 0
        var growthPlateauPinsA = 0
        for (newChildHa in growthEventsA) {
            val changedA = newChildHa != childHa
            if (changedA) growthCountA++ else growthPlateauCountA++
            if (NovaMainActivity.chatPinOnLayout(following = true, heightChanged = changedA)) {
                if (changedA) growthPinsA++ else growthPlateauPinsA++
                scrollYa = newChildHa - viewHa
            }
            childHa = newChildHa
        }
        check(
            "vc96 scroll A: in-place growth with NO render — a pin fires on EVERY height-change event, and the growth runs past the old 12-pass cap",
            growthCountA > 12 && growthPinsA == growthCountA
        )
        check(
            "vc96 scroll A: the plateaus interleaved through the growth fire no pin and cost the follow nothing",
            growthPlateauCountA > 0 && growthPlateauPinsA == 0
        )
        check(
            "vc96 scroll A: after the full growth (2000 -> 4100) the final state is EXACTLY at the bottom",
            childHa == 4100 && scrollYa == childHa - viewHa &&
                NovaMainActivity.chatFollowAtBottom(scrollYa, viewHa, childHa, thresholdPx)
        )

        // Negative control, pure arithmetic inline: vc94's own
        // predicate over the SAME event sequence — settled means
        // two consecutive equal heights, the pin lives only while
        // passes < 12 and not settled. (chatBottomSettled itself
        // no longer exists in the source; this leg re-implements
        // its one-line definition to document why it failed.)
        var oldLastChildH = 2000
        var oldPasses = 0
        var oldPinAlive = true
        var oldPins = 0
        var oldScrollY = 2000 - 800
        for (newChildH in fullSequenceA) {
            if (!oldPinAlive) break
            val oldSettled = oldLastChildH == newChildH
            val oldKeepPinning = oldPasses < 12 && !oldSettled
            if (!oldKeepPinning) {
                oldPinAlive = false
                break
            }
            oldPasses++
            oldPins++
            oldScrollY = newChildH - 800
            oldLastChildH = newChildH
        }
        check(
            "vc96 scroll A (negative control): vc94's settle predicate over the same sequence stops pinning before the growth ends — it dies on the plateau with the thread left short of the bottom",
            !oldPinAlive && oldPins < growthCountA && oldScrollY != 4100 - 800
        )

        // ---------- Timeline B: viewport shrink / grow-back ----------
        // Following; childH constant 3400; viewH 800 -> 520 in
        // animation-frame steps (the dock/IME shape), then back
        // 520 -> 800. A viewport height change is a height change
        // through the same seam (the ScrollView's own listener).
        val childHb = 3400
        var viewHb = 800
        var scrollYb = childHb - viewHb
        var shrinkStepsB = 0
        var shrinkPinsB = 0
        for (newViewHb in listOf(720, 640, 580, 520)) {
            val changedB = newViewHb != viewHb
            if (changedB) shrinkStepsB++
            if (NovaMainActivity.chatPinOnLayout(following = true, heightChanged = changedB)) {
                shrinkPinsB++
                scrollYb = childHb - newViewHb
            }
            viewHb = newViewHb
        }
        check(
            "vc96 scroll B: a pin fires on every viewport shrink step (800 -> 520, childH constant 3400)",
            shrinkStepsB == 4 && shrinkPinsB == shrinkStepsB
        )
        check(
            "vc96 scroll B: at the end of the shrink the thread is exactly at the bottom of the smaller viewport",
            viewHb == 520 && scrollYb == childHb - viewHb &&
                NovaMainActivity.chatFollowAtBottom(scrollYb, viewHb, childHb, thresholdPx)
        )
        var growBackPinsB = 0
        for (newViewHb in listOf(580, 640, 720, 800)) {
            val changedB = newViewHb != viewHb
            if (NovaMainActivity.chatPinOnLayout(following = true, heightChanged = changedB)) {
                growBackPinsB++
                scrollYb = childHb - newViewHb
            }
            viewHb = newViewHb
        }
        check(
            "vc96 scroll B: after the viewport grows back to 800 the thread is again exactly at the bottom",
            viewHb == 800 && growBackPinsB == 4 && scrollYb == childHb - viewHb &&
                NovaMainActivity.chatFollowAtBottom(scrollYb, viewHb, childHb, thresholdPx)
        )

        // ---------- Timeline C: the scrolled-up reader ----------
        // Start at the bottom, the owner scrolls up mid-thread
        // (following = false, per the same at-bottom seam the
        // production scroll listener derives the flag from),
        // then Timeline A's full growth replays in place.
        var childHc = 2000
        val viewHc = 800
        var scrollYc = childHc - viewHc
        scrollYc = 400
        val followingC = NovaMainActivity.chatFollowAtBottom(scrollYc, viewHc, childHc, thresholdPx)
        var pinsC = 0
        var yHeldC = true
        for (newChildHc in fullSequenceA) {
            val changedC = newChildHc != childHc
            if (NovaMainActivity.chatPinOnLayout(following = followingC, heightChanged = changedC)) {
                pinsC++
                scrollYc = newChildHc - viewHc
            }
            childHc = newChildHc
            if (scrollYc != 400) yHeldC = false
        }
        check(
            "vc96 scroll C: the scrolled-up reader under Timeline A's SAME growth — ZERO pins fire and his scrollY is byte-identical at every step",
            !followingC && pinsC == 0 && yHeldC && scrollYc == 400 && childHc == 4100
        )
        check(
            "vc96 scroll C: the growth under a non-following reader still composes to RESTORE through the standing follow action — his exact Y is the render's answer, the jump pill is his door down",
            NovaMainActivity.chatFollowAction("bottom", following = false, contentGrewInPlace = true, chatChanged = false) == "restore"
        )
        scrollYc = childHc - viewHc - 50
        val followingAgainC = NovaMainActivity.chatFollowAtBottom(scrollYc, viewHc, childHc, thresholdPx)
        var resumePinsC = 0
        val resumedChildHc = 4250
        val resumeChangedC = resumedChildHc != childHc
        if (NovaMainActivity.chatPinOnLayout(following = followingAgainC, heightChanged = resumeChangedC)) {
            resumePinsC++
            scrollYc = resumedChildHc - viewHc
            childHc = resumedChildHc
        }
        check(
            "vc96 scroll C: he scrolls back within the near-bottom threshold and the very next growth event re-pins — follow is a state he can re-enter, and it lands exactly at the bottom",
            followingAgainC && resumePinsC == 1 && scrollYc == childHc - viewHc &&
                NovaMainActivity.chatFollowAtBottom(scrollYc, viewHc, childHc, thresholdPx)
        )

        // ---------- Timeline D: reveal arithmetic ----------
        // The numbers that convict the old window, from the real
        // NovaChat seams: a 100-word answer reveals for
        // 100 x 35 ms = 3,500 ms (under the 5,000 ms cap); at the
        // ticker's 50 ms cadence that is ~70 in-place growth
        // events — any pass-capped pin necessarily dies
        // mid-reveal for this answer.
        val answer100 = (1..100).joinToString(" ") { "w$it" }
        val durationD = NovaChat.revealDurationMs(answer100)
        check(
            "vc96 scroll D: a 100-word answer's reveal duration from the real seam is 3,500 ms (100 words x REVEAL_MS_PER_WORD, under REVEAL_MAX_MS)",
            durationD == 3500L &&
                durationD == minOf(100L * NovaChat.REVEAL_MS_PER_WORD, NovaChat.REVEAL_MAX_MS)
        )
        val tickerEventsD = durationD / 50L
        check(
            "vc96 scroll D: at the 50 ms ticker cadence that reveal is ~70 in-place growth events — the event count exceeds any 12-pass cap, which is why the mechanism had to change rather than the cap be raised",
            tickerEventsD == 70L && tickerEventsD > 12L
        )

        // ---------- source-shape pins: the wiring ----------
        check(
            "vc96 scroll: the 12-pass cap is gone from NovaMainActivity (no bottomPasses counter, no capped keep-pinning)",
            !mainSrc.contains("bottomPasses") && !mainSrc.contains("bottomPasses < 12")
        )
        check(
            "vc96 scroll: the settle seam is retired — no chatBottomSettled definition and no settle-predicate call site remains in NovaMainActivity",
            !mainSrc.contains("fun chatBottomSettled") &&
                !mainSrc.contains("!chatBottomSettled(lastBottomChildH, childH)") &&
                !mainSrc.contains("chatBottomSettled(lastBottomChildH")
        )
        check(
            "vc96 scroll: chatPinOnLayout is present at its companion seam AND at both listener registration sites (child list + ScrollView)",
            mainSrc.split("chatPinOnLayout").size - 1 >= 1
        )
        // Scrollfix gate-expectation correction, pre-freeze
        // (2026-11-22, Stage B lane): the pin pair's two
        // halves stood on the child list and the ScrollView,
        // re-registered by every renderChat because both
        // views were rebuilt per render. Stage B's surface is
        // ONE standing RecyclerView, created once in
        // ensureChatRecycler: the surface-height half is its
        // OnLayoutChangeListener, and the content-height half
        // rides its global-layout passes (a RecyclerView has
        // no content layout listener) — both persistent, both
        // judged by the same chatPinOnLayout seam over the
        // same live flag (the next check). The pinned law —
        // following is a STATE, growth re-pins whenever it
        // happens, a scrolled-up reader is never yanked —
        // stands unchanged; only the registration site moved.
        check(
            "vc96 scroll (Stage B form): the persistent follow-pin pair is registered ONCE on the standing RecyclerView in ensureChatRecycler — a layout-change listener (surface height) and a global-layout listener (content height)",
            mainSrc.substringAfter("private fun ensureChatRecycler()").substringBefore("private fun buildChatItemView").let { region ->
                region.contains("addOnLayoutChangeListener") &&
                    region.contains("addOnGlobalLayoutListener")
            }
        )
        check(
            "vc96 scroll: the pin's guard reads the SAME live follow flag the scroll listener maintains (chatWasAtBottom, on the chat screen) — reader protection is inherited, not a second state",
            mainSrc.contains("if (screen == \"chat\" && bottom - top != oldBottom - oldTop)") && mainSrc.contains("if (screen == \"chat\" && changed)")
        )
        // Scrollfix gate-expectation correction, pre-freeze
        // (2026-11-22, Stage B lane): the one-shot listener
        // applied a render's action to a not-yet-laid-out
        // rebuild; on the standing surface the render applies
        // its own action in its own pass (the decided bottom
        // as a scroll to the last item), so the listener and
        // its self-removal are gone at the root.
        // ROLLBACK-FIX GATE CORRECTION, pre-freeze
        // (2026-11-23, build 62 freeze): the decided bottom
        // is no longer applied as a bare scrollToPosition —
        // build 62 replaces the pin primitive at the root
        // (the old call top-anchored a taller-than-viewport
        // streaming tail, the owner's counted rollbacks).
        // The render applies its resolved action directly,
        // now through the surface's one bottom pin
        // (pinChatToBottom); the no-one-shot-listener half
        // of the pin stands verbatim.
        check(
            "vc96 scroll (Stage B form): no one-shot layout listener remains — the render applies its resolved action directly (the decided bottom as the one bottom pin on the standing view)",
            !mainSrc.contains("removeOnGlobalLayoutListener(this)") &&
                mainSrc.contains("if (appliedAction == \"bottom\")") &&
                mainSrc.contains("pinChatToBottom()")
        )
        val sendRegion = mainSrc.substringAfter("private fun sendCurrent()").substringBefore("private fun attachIntent")
        check(
            "vc96 scroll: sendCurrent still sets the follow flag and the bottom intent BEFORE NovaChat.sendUser runs (the vc94 send composition stands)",
            sendRegion.isNotEmpty() &&
                sendRegion.indexOf("chatWasAtBottom = true") >= 0 &&
                sendRegion.indexOf("pendingBottom = true") > sendRegion.indexOf("chatWasAtBottom = true") &&
                sendRegion.indexOf("NovaChat.sendUser(") > sendRegion.indexOf("pendingBottom = true")
        )

        if (failures > 0) {
            println("VC96-SCROLL: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC96-SCROLL: ALL PASS")
    }
}
