package com.nova.agent

import java.io.File

/**
 * ScrollStageBFixture — host proof for the scrollfix lane
 * (Stage B, 2026-11-22): the owner's send-time scroll lock
 * (running 51: "when he sends a message he cannot scroll up
 * or down until Nova finishes" — his hypothesis: "its the
 * memory context and roll backs").
 *
 * The investigation (lane INVESTIGATION.md) proved the lock
 * is the destroy-rebuild chat surface: every renderChat —
 * ~6.7/sec during a turn, every 150 ms of the working phase,
 * every 50 ms of a fade — destroyed his ScrollView, rebuilt
 * the whole thread view-by-view, and re-applied his scroll
 * position through a one-shot layout listener, so gestures
 * landed on dying or not-yet-interactive views for the whole
 * turn. Stage B replaces the surface with ONE standing
 * RecyclerView whose renders are data reconciliations
 * (NovaChatListModel diff → notify ops), and makes the
 * turn-start history extraction incremental
 * (NovaHistoryCache).
 *
 * This fixture pins the pure seams the surface stands on:
 *
 *  1. The canonical diff op series (append, card in/out,
 *     mid-list edit, stream growth, settle, chat switch,
 *     fade tick, no-op render) — each verified by APPLYING
 *     the ops to the old list and landing exactly on the
 *     new one.
 *  2. A simulated ~40-tick streaming turn over 30 settled
 *     messages: no FullReplace ever, no op ever touches a
 *     settled index, a mid-history anchor's index never
 *     moves (the scrolled-up reader's protection, at the
 *     model level the LayoutManager's anchor stands on).
 *  3. The follow seam's truth table.
 *  4. The history cache: extraction counts per turn stay
 *     at the append delta no matter how long the history
 *     grows (cost independent of history length), and every
 *     invalidation shape (epoch, boundary rewrite, shrink,
 *     frontier retreat, chat switch) forces a full
 *     re-extraction.
 *  5. Source pins: the vendored artifacts + R stubs + the
 *     build union, the standing-surface wiring, and the
 *     retired apparatus's absence from the chat path.
 *
 * Usage: ScrollStageBFixture <tempdir> <treeRoot>
 */
object ScrollStageBFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else {
            failures++
            println("FAIL $name")
        }
    }

    private fun input(
        chatId: String = "chat-a",
        msgs: List<NovaChatListModel.MsgSnap> = emptyList(),
        live: Boolean = false,
        think: Long = 0L,
        stream: Long = 0L,
        diffs: Long = 0L
    // The ask/manner/size surfaces left the list model (the ask
    // cards, manner chips and size card are no longer list items —
    // Kind carries no ASK/MANNER/SIZE on this tree). The helper
    // keeps its old named shape for the body's call sites and maps
    // onto the current Input: asks/manners/size are dropped, and
    // each live version rides its own seam.
    ) = NovaChatListModel.Input(
        chatId, msgs, live, think, stream, diffs,
        showDiffs = diffs > 0L
    )

    private fun snap(id: String, v: Long = 1L) = NovaChatListModel.MsgSnap(id, v)

    /** Apply ops to a copy of [old], sourcing inserted/changed
     *  items from [new] — the adapter's contract, simulated. */
    private fun applyOps(
        old: List<NovaChatListModel.Item>,
        ops: List<NovaChatListModel.Op>,
        new: List<NovaChatListModel.Item>
    ): List<NovaChatListModel.Item> {
        val out = old.toMutableList()
        for (op in ops) {
            when (op) {
                is NovaChatListModel.Op.Insert -> {
                    for (k in 0 until op.count) out.add(op.at + k, new[op.at + k])
                }
                is NovaChatListModel.Op.Remove -> {
                    repeat(op.count) { out.removeAt(op.at) }
                }
                is NovaChatListModel.Op.Change -> {
                    for (k in 0 until op.count) out[op.at + k] = new[op.at + k]
                }
                NovaChatListModel.Op.FullReplace -> {
                    out.clear()
                    out.addAll(new)
                }
            }
        }
        return out
    }

    /** One reconcile, fully verified: the ops transform old
     *  into new, and the caller's shape assertions hold. */
    private fun reconcile(
        name: String,
        oldChat: String, old: List<NovaChatListModel.Item>,
        newChat: String, new: List<NovaChatListModel.Item>,
        shape: (List<NovaChatListModel.Op>) -> Boolean
    ): List<NovaChatListModel.Op> {
        val ops = NovaChatListModel.diff(oldChat, old, newChat, new)
        check("$name — ops transform old into new", applyOps(old, ops, new) == new)
        check("$name — op shape", shape(ops))
        return ops
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args.getOrElse(1) { args.getOrElse(0) { "." } })

        // ---------- 1. canonical diff op series ----------
        val settled30 = (1..30).map { snap("m$it") }
        val base = NovaChatListModel.buildItems(input(msgs = settled30))
        check(
            "stageB items: a settled thread is exactly its messages, in order, with stable kind-tagged ids",
            base.size == 30 && base.all { it.kind == NovaChatListModel.Kind.MESSAGE } &&
                base[0].id == NovaChatListModel.stableIdFor(NovaChatListModel.Kind.MESSAGE, "m1")
        )
        check(
            // APPEARANCE RE-PIN (parent sign-off, 2026-11-25; appearance
            // item 6): the HELLO emission is REMOVED — an empty thread
            // builds NO items; the regular opening (banner + greeting +
            // his icon) is a face element above the list, never a list
            // item (owner, 2026-11-24 14:16 EST). The Kind.HELLO entry
            // itself stands in the enum (its id separation is pinned
            // below); only the emission is gone. Was: the single HELLO
            // item on an empty thread.
            "stageB items: an empty thread builds NO items — the opening is a face element, not a list item (appearance item 6 re-pin, 2026-11-25)",
            NovaChatListModel.buildItems(input()).isEmpty()
        )
        check(
            // THINKING-OUT RE-PIN (thinking-out lane, 2026-11-27;
            // owner order 2026-11-27 02:58 EST — "take out the
            // thinking box from the chat messages"): the THINKING
            // item is REMOVED from the emitted tail — buildItems
            // never emits it, whatever thinking version the input
            // carries. The Kind.THINKING entry itself stands in
            // the enum (its id separation is pinned below); only
            // the emission is gone. Was: WORKING, THINKING,
            // STREAM in the tail.
            // The ask/manner/size list items left with their surfaces
            // (the cards/chips moved out of the list model); the live
            // tail is messages + WORKING + STREAM + DIFFS (THINKING
            // never emitted, thinking-out re-pin 2026-11-27).
            "stageB items: the live tail stands as messages, WORKING, STREAM, DIFFS (THINKING removed, thinking-out re-pin 2026-11-27; ASK/MANNER/SIZE items left with their surfaces)",
            NovaChatListModel.buildItems(
                input(msgs = listOf(snap("m1")), live = true, think = 5L, stream = 7L, diffs = 9L)
            ).map { it.kind } == listOf(
                NovaChatListModel.Kind.MESSAGE, NovaChatListModel.Kind.WORKING,
                NovaChatListModel.Kind.STREAM, NovaChatListModel.Kind.DIFFS
            )
        )
        check(
            "stageB ids: stableIdFor is deterministic and kind-separated (a message and a working line with the same key never collide)",
            NovaChatListModel.stableIdFor(NovaChatListModel.Kind.MESSAGE, "x") ==
                NovaChatListModel.stableIdFor(NovaChatListModel.Kind.MESSAGE, "x") &&
                NovaChatListModel.stableIdFor(NovaChatListModel.Kind.MESSAGE, "x") !=
                NovaChatListModel.stableIdFor(NovaChatListModel.Kind.WORKING, "x")
        )

        // append (his send lands)
        val afterSend = NovaChatListModel.buildItems(input(msgs = settled30 + snap("m31"), live = true))
        reconcile("stageB diff: his send appends one message and raises the working line", "chat-a", base, "chat-a", afterSend) { ops ->
            ops.all { it is NovaChatListModel.Op.Insert } &&
                ops.filterIsInstance<NovaChatListModel.Op.Insert>().all { it.at >= 30 }
        }
        // a no-op render reconciles to nothing
        reconcile("stageB diff: a render with no state change emits zero ops", "chat-a", afterSend, "chat-a", afterSend) { it.isEmpty() }
        // stream growth is a single tail Change
        val streaming1 = NovaChatListModel.buildItems(input(msgs = settled30 + snap("m31"), live = true, stream = 100L))
        val streaming2 = NovaChatListModel.buildItems(input(msgs = settled30 + snap("m31"), live = true, stream = 140L))
        reconcile("stageB diff: the stream item appears as one tail insert", "chat-a", afterSend, "chat-a", streaming1) { ops ->
            ops == listOf(NovaChatListModel.Op.Insert(afterSend.size, 1))
        }
        reconcile("stageB diff: stream growth is exactly one Change on the tail item", "chat-a", streaming1, "chat-a", streaming2) { ops ->
            ops == listOf(NovaChatListModel.Op.Change(streaming1.size - 1, 1))
        }
        // a card arriving mid-tail inserts at its own slot only
        val withDiffs = NovaChatListModel.buildItems(input(msgs = settled30 + snap("m31"), live = true, stream = 140L, diffs = 3L))
        reconcile("stageB diff: a diffs item arriving touches only the tail region", "chat-a", streaming2, "chat-a", withDiffs) { ops ->
            ops.none { it is NovaChatListModel.Op.FullReplace } &&
                ops.all {
                    when (it) {
                        is NovaChatListModel.Op.Insert -> it.at >= 31
                        is NovaChatListModel.Op.Remove -> it.at >= 31
                        is NovaChatListModel.Op.Change -> it.at >= 31
                        NovaChatListModel.Op.FullReplace -> false
                    }
                }
        }
        // a mid-list edit Changes exactly that row
        val edited = NovaChatListModel.buildItems(input(msgs = settled30.mapIndexed { i, s -> if (i == 11) snap("m12", 2L) else s }))
        reconcile("stageB diff: a mid-list message edit is one Change on that row alone", "chat-a", base, "chat-a", edited) { ops ->
            ops == listOf(NovaChatListModel.Op.Change(11, 1))
        }
        // the fade tick Changes exactly the fading row
        val fading = NovaChatListModel.buildItems(input(msgs = settled30.mapIndexed { i, s -> if (i == 29) snap("m30", 77L) else s }))
        reconcile("stageB diff: a fade tick is one Change on the fading (newest settled) row alone", "chat-a", base, "chat-a", fading) { ops ->
            ops == listOf(NovaChatListModel.Op.Change(29, 1))
        }
        // settle: live tail out, her message in — tail region only
        val settled = NovaChatListModel.buildItems(input(msgs = settled30 + snap("m31") + snap("m32")))
        reconcile("stageB diff: settle swaps the live tail for her message, settled rows untouched", "chat-a", withDiffs, "chat-a", settled) { ops ->
            ops.none { it is NovaChatListModel.Op.FullReplace } &&
                ops.all {
                    when (it) {
                        is NovaChatListModel.Op.Insert -> it.at >= 31
                        is NovaChatListModel.Op.Remove -> it.at >= 31
                        is NovaChatListModel.Op.Change -> it.at >= 31
                        NovaChatListModel.Op.FullReplace -> false
                    }
                }
        }
        // chat switch is the one honest FullReplace
        val otherChat = NovaChatListModel.buildItems(input(chatId = "chat-b", msgs = listOf(snap("x1"))))
        reconcile("stageB diff: a chat switch is a FullReplace", "chat-a", settled, "chat-b", otherChat) { ops ->
            ops == listOf(NovaChatListModel.Op.FullReplace)
        }

        // ---------- 2. the simulated streaming turn ----------
        // 30 settled messages; he sends (31); ~40 ticks of
        // steps/stream/diff growth; settle (32). Across the
        // whole turn: no FullReplace, no op below index 30,
        // and the anchor (message m8, index 7 — where a
        // scrolled-up reader is parked) never moves.
        var items = NovaChatListModel.buildItems(input(msgs = settled30 + snap("m31"), live = true))
        val anchorId = NovaChatListModel.stableIdFor(NovaChatListModel.Kind.MESSAGE, "m8")
        var turnOk = true
        var streamV = 0L
        var thinkV = 0L
        var diffsV = 0L
        for (tick in 1..40) {
            streamV += 17
            if (tick % 3 == 0) thinkV += 11
            if (tick >= 10) diffsV += 5
            val next = NovaChatListModel.buildItems(
                input(
                    msgs = settled30 + snap("m31"), live = true,
                    think = if (thinkV > 0) thinkV else 0L,
                    stream = streamV,
                    diffs = if (diffsV > 0) diffsV else 0L
                )
            )
            val ops = NovaChatListModel.diff("chat-a", items, "chat-a", next)
            if (applyOps(items, ops, next) != next) turnOk = false
            for (op in ops) {
                val at = when (op) {
                    is NovaChatListModel.Op.Insert -> op.at
                    is NovaChatListModel.Op.Remove -> op.at
                    is NovaChatListModel.Op.Change -> op.at
                    NovaChatListModel.Op.FullReplace -> -1
                }
                if (at < 30) turnOk = false
            }
            if (NovaChatListModel.indexOfId(next, anchorId) != 7) turnOk = false
            items = next
        }
        check(
            "stageB turn: 40 streaming ticks — ops transform correctly every tick, none touches a settled index, the parked reader's anchor (m8) never moves",
            turnOk
        )
        val settledItems = NovaChatListModel.buildItems(input(msgs = settled30 + snap("m31") + snap("m32")))
        val settleOps = NovaChatListModel.diff("chat-a", items, "chat-a", settledItems)
        check(
            "stageB turn: the settle lands her message with tail-only ops and the anchor still at 7",
            applyOps(items, settleOps, settledItems) == settledItems &&
                settleOps.none { it is NovaChatListModel.Op.FullReplace } &&
                NovaChatListModel.indexOfId(settledItems, anchorId) == 7
        )
        check(
            "stageB anchor: indexOfId answers -1 for an absent id",
            NovaChatListModel.indexOfId(settledItems, 424242L) == -1
        )

        // ---------- 3. follow seam truth table ----------
        check(
            "stageB follow: at the last item with nothing (or a threshold's worth) below, he follows; more below, or not at the last item, he does not",
            NovaChatListModel.followAtBottom(9, 10, 0, 96) &&
                NovaChatListModel.followAtBottom(9, 10, 96, 96) &&
                NovaChatListModel.followAtBottom(9, 10, -40, 96) &&
                !NovaChatListModel.followAtBottom(9, 10, 97, 96) &&
                !NovaChatListModel.followAtBottom(8, 10, 0, 96) &&
                !NovaChatListModel.followAtBottom(-1, 0, 0, 96)
        )

        // ---------- 4. history cache: delta cost + invalidations ----------
        // The glue algorithm, simulated over synthetic stored
        // ids exactly as NovaChat.historyFrom runs it: plan,
        // then extract stored [from, target).
        fun simulate(
            cached: NovaHistoryCache.State?, chatId: String, epoch: Long, stored: List<String>
        ): Pair<NovaHistoryCache.State, Int> {
            val target = NovaHistoryCache.targetUpto(stored.size)
            val plan = NovaHistoryCache.plan(cached, chatId, epoch, stored.size) { idx -> stored.getOrNull(idx) }
            val from = when (plan) {
                is NovaHistoryCache.Plan.From -> plan.index
                NovaHistoryCache.Plan.Full -> 0
            }
            val baseRows = if (plan is NovaHistoryCache.Plan.From && cached != null) cached.entries else emptyList()
            val extracted = maxOf(0, target - from)
            val rows = baseRows + (from until target).map { NovaHistoryCache.Entry(stored[it], "user", "t$it") }
            val boundary = if (target > 0) stored[target - 1] else ""
            return NovaHistoryCache.State(chatId, epoch, target, boundary, rows) to extracted
        }
        var stored = (1..50).map { "s$it" }
        var (state, n1) = simulate(null, "chat-a", 0L, stored)
        check("history: the first turn extracts the whole history minus the live last message", n1 == 49 && state.upto == 49)
        stored = stored + listOf("s51", "s52")
        val (state2, n2) = simulate(state, "chat-a", 0L, stored)
        check("history: an append-only turn extracts only the delta (2), not the history (51)", n2 == 2 && state2.upto == 51)
        stored = stored + listOf("s53", "s54")
        val (state3, n3) = simulate(state2, "chat-a", 0L, stored)
        check("history: the delta stays 2 as the history grows — turn-start extraction cost is independent of history length", n3 == 2 && state3.entries.size == 53)
        val (_, nEpoch) = simulate(state3, "chat-a", 1L, stored)
        check("history: an epoch bump (edit/delete/compact) forces a full re-extraction", nEpoch == 53)
        val rewritten = stored.toMutableList().also { it[52] = "s53-rewritten" }
        val (_, nBoundary) = simulate(state3, "chat-a", 0L, rewritten)
        check("history: a rewritten frontier message forces a full re-extraction even with no epoch bump", nBoundary == 53)
        val (_, nShrink) = simulate(state3, "chat-a", 0L, stored.dropLast(10))
        check("history: a shrunken transcript forces a full re-extraction", nShrink == 43)
        val (_, nChat) = simulate(state3, "chat-b", 0L, stored)
        check("history: another chat never reads this chat's cache", nChat == 53)
        val (_, nRetreat) = simulate(state3, "chat-a", 0L, stored.dropLast(1))
        check("history: a frontier that would retreat (the cached rows already cover the live last message) forces a full re-extraction", nRetreat == 52)

        // ---------- 5. source pins ----------
        val mainSrc = File(root, "project/src/com/nova/agent/NovaMainActivity.kt").readText()
        val chatSrc = File(root, "project/src/com/nova/agent/NovaChat.kt").readText()
        val adapterSrc = File(root, "project/src/com/nova/agent/NovaChatAdapter.kt").readText()
        val buildSh = File(root, "build.sh").readText()
        val renderRegion = mainSrc.substringAfter("private fun renderChat()")
            .substringBefore("// ---------- Stage B chat surface")
        check(
            "stageB source: renderChat reconciles the standing surface (model diff + adapter ops), it does not rebuild a ScrollView",
            renderRegion.contains("NovaChatListModel.diff(") &&
                renderRegion.contains("chatAdapter?.applyOps(ops)") &&
                renderRegion.contains("ensureChatRecycler()") &&
                !renderRegion.contains("ScrollView(this)") &&
                !renderRegion.contains("removeAllViews()") &&
                !renderRegion.contains("addOnGlobalLayoutListener")
        )
        check(
            "stageB source: the retired truth apparatus is gone from the activity (no scrollLayoutPending, no lastTruthfulScrollY, no chatScroll/chatList fields)",
            !mainSrc.contains("private var scrollLayoutPending") &&
                !mainSrc.contains("private var lastTruthfulScrollY") &&
                !mainSrc.contains("private var chatScroll") &&
                !mainSrc.contains("private var chatList")
        )
        check(
            "stageB source: the adapter stands on stable ids and the activity scrolls by position, never by re-applied Y",
            adapterSrc.contains("setHasStableIds(true)") &&
                mainSrc.contains("scrollToPosition(n - 1)") &&
                !renderRegion.contains("scrollTo(0,")
        )
        check(
            "stageB source: the follow flag is maintained by the standing view's scroll listener through the model seam",
            mainSrc.contains("NovaChatListModel.followAtBottom(") &&
                mainSrc.contains("addOnScrollListener")
        )
        check(
            // The R classes ride the generated road (gates/
            // gen_vendored_r.py into build-out's r-src), NOT
            // checked-in stubs: the lane's first proof build
            // proved an in-src stub fails the vc125 bundle's
            // G3 root law. This pin carries that correction.
            "stageB vendoring: both AARs are in the tree and in build.sh's union, their R classes are generated at build time by gates/gen_vendored_r.py, and NO stub stands in the source tree",
            File(root, "project/libs/recyclerview-1.3.2.aar").exists() &&
                File(root, "project/libs/customview-1.0.0.aar").exists() &&
                buildSh.contains("recyclerview-1.3.2.aar") &&
                buildSh.contains("customview-1.0.0.aar") &&
                buildSh.contains("gates/gen_vendored_r.py") &&
                File(root, "gates/gen_vendored_r.py").exists() &&
                !File(root, "project/src/androidx/recyclerview/R.java").exists() &&
                !File(root, "project/src/androidx/customview/R.java").exists()
        )
        check(
            "stageB source: NovaChat's history builder routes through the cache plan, and all four mutation funnels bump the epoch",
            chatSrc.contains("NovaHistoryCache.plan(") &&
                chatSrc.split("bumpHistoryEpoch()").size - 1 >= 5
        )

        if (failures > 0) {
            println("SCROLL-STAGE-B: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("SCROLL-STAGE-B: ALL PASS")
    }
}
