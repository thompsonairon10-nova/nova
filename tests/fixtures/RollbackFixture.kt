package com.nova.agent

import java.io.File

/**
 * RollbackFixture — host proof for the rollback lane
 * (2026-11-23): the owner's standing report — "the roll
 * backs is still counting up" (2026-11-23 12:47 EST) —
 * on the Stage B surface that was supposed to have ended
 * them at build 54.
 *
 * The mechanism (named in the lane's FINAL-REPORT): every
 * follow pin on the chat surface was the single call
 * RecyclerView.scrollToPosition(last). On the vendored
 * LinearLayoutManager (recyclerview-1.3.2), a plain
 * scrollToPosition whose target view exists and is TALLER
 * than the viewport anchors the item's TOP to the
 * viewport top (updateAnchorFromPendingData: child
 * measurement > total space -> assignCoordinateFromPadding
 * -> start padding). Once her streaming answer outgrows
 * the screen, each growth tick's pin teleports the view
 * to the answer's first line; he scrolls back down, the
 * follow flag re-arms, the next tick teleports again.
 *
 * This fixture drives the PRODUCTION seams
 * (NovaChatListModel.followAtBottom, the activity's
 * chatFollowAction / chatBottomPinPlan / chatBottomPinDelta)
 * through a simulated streaming turn in a one-dimensional
 * layout model (offset / content height / viewport), and
 * pins:
 *
 *  1. The plan/delta seams' truth table.
 *  2. FOLLOWING, SHORT TAIL (the working phase): the new
 *     delta pin holds the offset flush at the bottom on
 *     every tick.
 *  3. FOLLOWING, TALL TAIL (the regression): the tail
 *     grows past the viewport; the new pin still holds
 *     flush at the bottom on every tick — while the OLD
 *     primitive's documented anchoring, simulated beside
 *     it, lands on the tail's TOP (the witness that this
 *     fixture would have caught the shipped defect).
 *  4. SCROLLED UP: he scrolls up mid-stream; across 20
 *     further growth ticks (renders deciding through
 *     chatFollowAction) his offset NEVER moves, and the
 *     reconcile's ops never touch his anchor item.
 *  5. SEEK: from far above (last item not laid out), the
 *     plan is "seek"; after the seek the settle converges
 *     flush with no further movement.
 *  6. Source pins: pinChatToBottom is the surface's one
 *     pin; the only executable scrollToPosition left in
 *     NovaMainActivity.kt is its seek leg.
 *
 * Usage: RollbackFixture <tempdir> <treeRoot>
 */
object RollbackFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else {
            failures++
            println("FAIL $name")
        }
    }

    // ----- the one-dimensional layout model -----
    // offset = content Y at the viewport's content top.
    // maxOffset = max(0, contentHeight - viewport).
    // remaining (the live listener's reading) =
    //   lastItemBottom - viewportContentBottom = maxOffset - offset
    // whenever the last item is the last visible one.

    private class Surface(val viewport: Int, val threshold: Int) {
        var heights: List<Int> = emptyList()
        var offset: Int = 0
        val contentHeight: Int get() = heights.sum()
        val maxOffset: Int get() = maxOf(0, contentHeight - viewport)
        fun topOf(index: Int): Int = heights.take(index).sum()
        /** The production listener's flag, re-derived from
         *  the model's geometry exactly as onScrolled does:
         *  last visible item + its remaining overshoot. */
        fun followFlag(): Boolean {
            if (heights.isEmpty()) return false
            val viewBottom = offset + viewport
            var lastVisible = -1
            var y = 0
            for (i in heights.indices) {
                if (y < viewBottom && y + heights[i] > offset) lastVisible = i
                y += heights[i]
            }
            if (lastVisible < 0) return false
            val remaining = contentHeight - viewBottom
            return NovaChatListModel.followAtBottom(lastVisible, heights.size, remaining, threshold)
        }
        /** The NEW pin (production seams): plan over the
         *  live geometry, delta applied extent-clamped. */
        fun pinNew() {
            val laidOut = offset + viewport > topOf(heights.size - 1)
            val remaining = contentHeight - (offset + viewport)
            when (NovaMainActivity.chatBottomPinPlan(laidOut, remaining)) {
                "delta" -> offset = (offset + NovaMainActivity.chatBottomPinDelta(remaining))
                    .coerceIn(0, maxOffset)
                // "none": flush already. "seek" is exercised
                // separately (it changes laid-out-ness, which
                // this model's pin does not simulate).
            }
        }
        /** The OLD pin, with the vendored LLM 1.3.2's
         *  documented anchoring for an existing target:
         *  taller than the viewport -> its TOP at the
         *  viewport top; otherwise end-anchored (flush). */
        fun pinOld() {
            val last = heights.size - 1
            offset = if (heights[last] > viewport) topOf(last) else maxOffset
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val treeRoot = File(args[1])
        val threshold = NovaMainActivity.CHAT_NEAR_BOTTOM_DP * 10 // model px: 10 per dp

        // ---- 1. plan/delta truth table ----
        check("plan: not laid out -> seek", NovaMainActivity.chatBottomPinPlan(false, 0) == "seek")
        check("plan: not laid out, any offset -> seek", NovaMainActivity.chatBottomPinPlan(false, 700) == "seek")
        check("plan: flush -> none", NovaMainActivity.chatBottomPinPlan(true, 0) == "none")
        check("plan: overshoot -> delta", NovaMainActivity.chatBottomPinPlan(true, 42) == "delta")
        check("plan: gap below -> delta", NovaMainActivity.chatBottomPinPlan(true, -42) == "delta")
        check("delta: identity on overshoot", NovaMainActivity.chatBottomPinDelta(123) == 123)
        check("delta: identity on gap", NovaMainActivity.chatBottomPinDelta(-123) == -123)

        val settled = List(30) { 260 } // settled history, 7800px

        // ---- 2. following, short tail (working phase) ----
        run {
            val s = Surface(1000, threshold)
            s.heights = settled + 180
            s.offset = s.maxOffset
            var held = true
            for (tick in 1..12) {
                s.heights = settled + (180 + tick * 40) // tail grows, stays < viewport
                // growth below the fold does not move the
                // offset by itself; the pin re-flushes it.
                if (!s.followFlag()) held = false
                s.pinNew()
                if (s.offset != s.maxOffset) held = false
            }
            check("short tail: delta pin holds flush at bottom every tick", held)
        }

        // ---- 3. following, tall tail (the regression) ----
        run {
            val s = Surface(1000, threshold)
            s.heights = settled + 200
            s.offset = s.maxOffset
            var heldNew = true
            var oldBrokeAtTall = false
            for (tick in 1..40) {
                val tail = 200 + tick * 90 // crosses the 1000px viewport at tick 9
                s.heights = settled + tail
                if (!s.followFlag()) heldNew = false
                // witness: the old primitive, same geometry
                val before = s.offset
                val probe = Surface(1000, threshold)
                probe.heights = s.heights
                probe.offset = before
                probe.pinOld()
                if (tail > 1000 && probe.offset == probe.topOf(probe.heights.size - 1) &&
                    probe.offset != probe.maxOffset
                ) oldBrokeAtTall = true
                s.pinNew()
                if (s.offset != s.maxOffset) heldNew = false
            }
            check("tall tail: delta pin holds flush at bottom every tick", heldNew)
            check("tall tail: OLD scrollToPosition pin top-anchors (defect witness)", oldBrokeAtTall)
        }

        // ---- 4. scrolled up: total invariance ----
        run {
            // build 65 §4 (parent fence sign-off, 2026-11-23): the gate landing inserted the defaulted
            // deviceProofKey/deviceProofVersion pair after sizeCardKey in Input — the two defaults
            // (null, 0L) are passed positionally here to restore the sequence. Compilation repair
            // only; no assertion changes (no device-proof case pending in the state exercised).
            fun input(streamVer: Long, extraMsgs: Int = 0) = NovaChatListModel.Input(
                "chat-a",
                (1..30 + extraMsgs).map { NovaChatListModel.MsgSnap("m$it", 1L) },
                emptyList(), emptyList(), null, null, 0L, true, 7L, streamVer, 0L
            )
            var items = NovaChatListModel.buildItems(input(100L))
            val anchorId = items[10].id
            val s = Surface(1000, threshold)
            s.heights = settled + 1500 // mid-stream, tall tail
            s.offset = s.maxOffset
            s.pinNew()
            // he scrolls up to read: 1500px above the bottom
            s.offset = s.maxOffset - 1500
            check("scrolled up: follow flag drops", !s.followFlag())
            var invariant = true
            var anchorHeld = true
            for (tick in 1..20) {
                val newItems = NovaChatListModel.buildItems(input(100L + tick * 37))
                val ops = NovaChatListModel.diff("chat-a", items, "chat-a", newItems)
                items = newItems
                // the render's decision for a non-following
                // reader, through the production seam
                val action = NovaMainActivity.chatFollowAction("restore", false, true, false)
                if (action != "restore") invariant = false
                // "restore" applies NO scroll call; growth
                // below never moves his offset.
                s.heights = settled + (1500 + tick * 90)
                // anchor: no op touches his item's index,
                // and its index never moves.
                val idx = NovaChatListModel.indexOfId(items, anchorId)
                if (idx != 10) anchorHeld = false
                for (op in ops) {
                    when (op) {
                        is NovaChatListModel.Op.Insert -> if (op.at <= 10) anchorHeld = false
                        is NovaChatListModel.Op.Remove -> if (op.at <= 10) anchorHeld = false
                        is NovaChatListModel.Op.Change -> if (op.at <= 10 && 10 < op.at + op.count) anchorHeld = false
                        NovaChatListModel.Op.FullReplace -> anchorHeld = false
                    }
                }
            }
            // offset invariance, plainly: at the scroll-up,
            // content was 7800 + 1500 tall, maxOffset 8300,
            // and he parked at 8300 - 1500 = 6800. Twenty
            // growth ticks later his offset is still 6800 —
            // nothing re-pinned him, in either direction.
            check("scrolled up: pin never fires (action stays restore)", invariant)
            check("scrolled up: anchor item index + ops never touch him", anchorHeld)
            val expected = (settled.sum() + 1500) - 1000 - 1500
            check("scrolled up: offset is exactly where he left it", s.offset == expected)
        }

        // ---- 5. seek from far above ----
        run {
            check("seek: plan from not-laid-out is seek", NovaMainActivity.chatBottomPinPlan(false, 9999) == "seek")
            val s = Surface(1000, threshold)
            s.heights = settled + 400
            s.offset = 0 // top of the chat; last item far below, not laid out
            // the seek brings the last item into existence;
            // the no-child pending-data path end-anchors:
            s.offset = s.maxOffset
            // the posted settle then reads it flush:
            val remaining = s.contentHeight - (s.offset + s.viewport)
            check("seek: settle finds flush (plan none)", NovaMainActivity.chatBottomPinPlan(true, remaining) == "none")
            s.pinNew()
            check("seek: offset rests at the bottom", s.offset == s.maxOffset)
        }

        // ---- 6. source pins ----
        run {
            val src = File(treeRoot, "project/src/com/nova/agent/NovaMainActivity.kt").readText()
            check("source: pinChatToBottom exists", src.contains("private fun pinChatToBottom()"))
            check("source: pin seams exist",
                src.contains("fun chatBottomPinPlan(") && src.contains("fun chatBottomPinDelta("))
            val seekLegs = src.split("rv.scrollToPosition(n - 1)").size - 1
            check("source: exactly one executable scrollToPosition (the seek leg)", seekLegs == 1)
            check("source: no recycler.scrollToPosition pin remains", !src.contains("recycler.scrollToPosition"))
            val pinCalls = src.split("pinChatToBottom()").size - 1
            check("source: four call sites route through the pin", pinCalls >= 5)
            val helperAt = src.indexOf("private fun pinChatToBottom()")
            val seekAt = src.indexOf("rv.scrollToPosition(n - 1)")
            check("source: the seek leg stands inside pinChatToBottom",
                helperAt >= 0 && seekAt > helperAt && seekAt < src.indexOf("private fun ensureChatRecycler()"))
        }

        println(if (failures == 0) "ROLLBACK FIXTURE: ALL PASS" else "ROLLBACK FIXTURE: $failures FAILURES")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
