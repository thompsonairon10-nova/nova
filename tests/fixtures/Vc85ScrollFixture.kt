package com.nova.agent

import java.io.File

/**
 * Vc85ScrollFixture — host proof for the vc85 SCROLL FIX
 * (owner device report 2026-11-18 10:01 EST: "It doesn't
 * automatically scroll down when the message finishes" —
 * when her message finishes, the thread must arrive at its
 * newest end on its own; on v15.3.8 it stayed where it was
 * and he scrolled by hand).
 *
 * Root cause, proven in the vc85 lane: a turn's settle
 * fires several full renders back to back through three
 * doors — NovaChat.onTranscriptChanged's immediate
 * renderChat (appendMessage), NovaSteps
 * .onThinkingPhaseChanged's renderChatNow (finishTurn's
 * fold), and the 150 ms coalescer (onLiveChanged) — and
 * EVERY renderChat destroys and rebuilds the thread's
 * ScrollView. The first settle render decides "bottom"
 * (the message count grew) and consumes the growth
 * baselines (lastMsgCount et al. are re-set at its tail);
 * its one-shot layout listener, the only thing that can
 * apply the bottom, rides its own ScrollView — which the
 * next settle render removes before any layout pass, so
 * the bottom is decided but never applied. The surviving
 * render re-decides from consumed baselines (no growth →
 * "restore") and a follow sample taken from the
 * never-laid-out replacement view. Whether the finished
 * message landed on screen was a race between the next
 * settle render and a layout traversal.
 *
 * The fix (NovaMainActivity.pendingBottom): the "bottom"
 * decision is an INTENT that survives the render chain —
 * a render deciding "bottom" sets it; a later render of
 * the chain that computes "restore" while he is still
 * following inherits "bottom" as its applied action, so
 * the first view that actually reaches a layout pass
 * fullScrolls against the FINAL content; applying any
 * action clears it; a chat change or a no-longer-
 * following reader clears it instead (G6 / UI SCROLL-1
 * semantics otherwise untouched — the pure tables below
 * are the shipped ones, unchanged).
 *
 * These pins hold the pure-table composition the fix
 * stands on (the first settle render's "bottom", the
 * second's baseline-consumed "restore" — the gap — and
 * the guard conditions the intent mirrors), plus the
 * wiring by source shape in the ThinkingFixture style:
 * the intent is activity state the renderer itself
 * resolves through, so its shape is pinned where it is
 * used.
 *
 * vc88 Changes 19+20 (owner defect reports 2026-11-18
 * 15:05 + 15:06 EST, v15.5.0) extend this file beside the
 * vc85 pins, per the owner's beside-the-existing-scroll-
 * fixtures order: (19) during a thinking episode the view
 * jumped to the TOP and stayed stuck until she finished;
 * (20) every entry path — cold open, switching chats,
 * returning from another tab — landed on the TOP message
 * instead of the LAST. The vc88 section below pins the
 * entry rule (renderChat's appliedAction resolves an
 * entry to "bottom" unconditionally, through the
 * chatEntryNow branch) and the live-episode anchor (the
 * growth measure counts the open episode's thinking text,
 * and scrollLayoutPending freezes the follow flag while a
 * rebuild's layout is pending so a fresh view's default
 * scrollY 0 can never flip it). The pure seam TABLES are
 * unchanged; two vc85 pins are RE-PINNED pre-freeze where
 * Change 20 superseded their wording — each re-pin is
 * marked at its check with the reason.
 *
 * vc89 Change 7 extension (owner device reports 2026-11-18
 * 17:08–17:10 EST, v15.5.1 — "the messages never stay at
 * the bottom" and send throws the view to the FIRST
 * message): the vc88 pins proved the flag freeze and the
 * entry anchor at the seams, but on device the surviving
 * render of a send/settle burst restored a POISONED Y —
 * savedScrollY was sampled from the outgoing view
 * unconditionally, so a never-laid-out rebuild handed the
 * burst a 0 and a "restore" resolution left the fresh view
 * at its default top. The vc89 section at the bottom pins
 * the root (the guarded Y sample + lastTruthfulScrollY
 * carry + the following-restore fallback) and the named
 * pass tests' seam compositions (send / reply start /
 * reply finish decide BOTTOM while following; no seam
 * answer is a top-jump; reader protection stands).
 *
 * Usage: Vc85ScrollFixture <tempdir> <lane-root>
 */
object Vc85ScrollFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        // ---------- the settle chain over the pure tables ----------
        check(
            "vc85 scroll: the first settle render decides BOTTOM (the finished message is count growth, he was following)",
            NovaChat.scrollDecision(3, 4, 1, 1, wasAtBottom = true, chatChanged = false) == "bottom" &&
                NovaMainActivity.chatFollowAction("bottom", following = true, contentGrewInPlace = false, chatChanged = false) == "bottom"
        )
        check(
            "vc85 scroll: the next settle render, baselines consumed, can only decide RESTORE — the gap the intent bridges",
            NovaChat.scrollDecision(4, 4, 1, 1, wasAtBottom = true, chatChanged = false) == "restore" &&
                NovaMainActivity.chatFollowAction("restore", following = true, contentGrewInPlace = false, chatChanged = false) == "restore"
        )
        check(
            "vc85 scroll: a live-feed shrink at settle (the vc85 drain) is not growth either — same consumed-baseline shape",
            NovaChat.scrollDecision(4, 4, 1, 0, wasAtBottom = true, chatChanged = false) == "restore"
        )
        check(
            "vc85 scroll: the intent's guards mirror the tables — a reader who scrolled away is never dragged down",
            NovaMainActivity.chatFollowAction("bottom", following = false, contentGrewInPlace = true, chatChanged = false) == "restore" &&
                NovaChat.scrollDecision(3, 4, 1, 1, wasAtBottom = false, chatChanged = false) == "none"
        )
        check(
            // RE-PINNED pre-freeze for vc88 Change 20 (owner defect report
            // 2026-11-18 15:06 EST): the assertions are UNCHANGED — the pure
            // seams still answer "none" on a chat change — but the old name
            // asserted G6's opens-at-its-own-position as the app behaviour,
            // which Change 20 supersedes: renderChat's applied layer now
            // resolves an entry to "bottom" through chatEntryNow (pinned in
            // the vc88 section below). The seam table itself did not move.
            "vc85 scroll (re-pinned vc88 Change 20): the pure seams still answer NONE on a chat change — the entry BOTTOM lives in renderChat's applied layer, not the seams",
            NovaMainActivity.chatFollowAction("bottom", following = true, contentGrewInPlace = true, chatChanged = true) == "none" &&
                NovaChat.scrollDecision(3, 4, 1, 1, wasAtBottom = true, chatChanged = true) == "none"
        )
        check(
            "vc85 scroll: in-place growth (streaming) still follows on its own — the intent is only the settle chain's bridge",
            NovaMainActivity.chatFollowAction("restore", following = true, contentGrewInPlace = true, chatChanged = false) == "bottom"
        )

        // ---------- vc88 Changes 19+20: entry rule + live-episode anchor ----------
        // (a) ENTRY: the seam answers renderChat receives on each entry path,
        // shown to prove the top-landing they caused before the anchor — a
        // cold open / chat switch reaches the seams as chatChanged (answer
        // "none": the fresh view is left at its default 0, the TOP), and a
        // tab return to the same chat reaches them as an ordinary no-growth
        // render with whatever follow state the other screen left behind
        // (answer "restore", whose saved Y on the cleared host is 0 — the
        // TOP again). The entry BOTTOM itself is activity state
        // (chatEntryNow), not a seam answer, so it is pinned by source
        // shape in the wiring block below, on the exact shipped branch.
        check(
            "vc88 entry: without the anchor the entry cases land at the top — cold open / switch answer NONE at the seams, a same-chat tab return answers RESTORE",
            NovaChat.scrollDecision(0, 9, 0, 0, wasAtBottom = true, chatChanged = true) == "none" &&
                NovaMainActivity.chatFollowAction("none", following = true, contentGrewInPlace = false, chatChanged = true) == "none" &&
                NovaChat.scrollDecision(9, 9, 0, 0, wasAtBottom = false, chatChanged = false) == "restore" &&
                NovaMainActivity.chatFollowAction("restore", following = false, contentGrewInPlace = false, chatChanged = false) == "restore"
        )
        check(
            "vc88 entry: the chain's next no-growth render still computes RESTORE at the seams — its BOTTOM comes from the pendingBottom inheritance the entry branch armed (pinned by source shape in the vc85 wiring block)",
            NovaMainActivity.chatFollowAction("restore", following = true, contentGrewInPlace = false, chatChanged = false) == "restore"
        )
        // (b) THINKING ANCHOR: only the live episode's content grows — no
        // message count moves, no live count moves — and the follow
        // composition still yields BOTTOM: the count seam alone would
        // RESTORE, the in-place growth leg (fed by the live-content
        // measure pinned by source shape below) carries it to the end.
        check(
            "vc88 thinking anchor: thinking-only growth (counts unmoved) follows to BOTTOM through the in-place leg",
            NovaChat.scrollDecision(4, 4, 1, 1, wasAtBottom = true, chatChanged = false) == "restore" &&
                NovaMainActivity.chatFollowAction("restore", following = true, contentGrewInPlace = true, chatChanged = false) == "bottom"
        )
        check(
            "vc88 thinking anchor: the anchor never drags a reader who scrolled up mid-episode — not following still RESTORES even as thinking grows",
            NovaMainActivity.chatFollowAction("restore", following = false, contentGrewInPlace = true, chatChanged = false) == "restore"
        )
        // (c) SETTLE: the busy -> finished transition landing at the end is
        // covered by the vc85 pins at the top of this fixture (the first
        // settle render decides BOTTOM; the surviving intent bridges the
        // chain to the first laid-out view) — referenced, not duplicated.

        // ---------- source shape: the intent wiring ----------
        if (args.size >= 2) {
            val root = File(args[1])
            val mainSrc = File(root, "project/src/com/nova/agent/NovaMainActivity.kt").readText()
            check(
                "vc85 scroll wiring: the intent is activity state (pendingBottom), declared beside the follow flag",
                mainSrc.contains("private var pendingBottom = false")
            )
            val iApplied = mainSrc.indexOf("val appliedAction = when {")
            val appliedRegion = if (iApplied >= 0) mainSrc.substring(iApplied, minOf(iApplied + 1600, mainSrc.length)) else ""
            check("vc85 scroll wiring: the applied-action resolution is located in renderChat", appliedRegion.isNotEmpty())
            check(
                "vc85 scroll wiring: deciding BOTTOM sets the intent",
                appliedRegion.contains("followAction == \"bottom\" -> { pendingBottom = true; \"bottom\" }")
            )
            check(
                "vc85 scroll wiring: a following render that only computed RESTORE inherits the pending BOTTOM",
                appliedRegion.contains("pendingBottom -> \"bottom\"")
            )
            check(
                // RE-PINNED pre-freeze for vc88 Change 20 (owner defect report
                // 2026-11-18 15:06 EST): the chat-change half of this pin
                // asserted the G6 entry behaviour Change 20 supersedes — an
                // entry now SETS the intent and resolves to "bottom" through
                // the chatEntryNow branch. The no-longer-following half (a
                // reader who scrolled away clears the intent) is unchanged.
                "vc88 entry re-pin (was vc85): an ENTRY sets the intent and resolves to BOTTOM; a no-longer-following reader still clears it instead of inheriting it",
                appliedRegion.contains("chatEntryNow -> { pendingBottom = true; chatWasAtBottom = true; \"bottom\" }") &&
                    appliedRegion.contains("!chatWasAtBottom -> { pendingBottom = false; followAction }")
            )
            // Scrollfix gate-expectation correction, pre-freeze
            // (2026-11-22, Stage B lane): the layout listener
            // that cleared the intent and applied the resolved
            // action is gone with the rebuild — on the standing
            // surface the render applies its own action in its
            // own pass. The pinned order stands in the new
            // form: the intent clears in the same block that
            // applies the bottom, before the scroll.
            val iLayout = if (iApplied >= 0) mainSrc.indexOf("if (appliedAction == \"bottom\")", iApplied) else -1
            val layoutRegion = if (iLayout >= 0) mainSrc.substring(iLayout, minOf(iLayout + 700, mainSrc.length)) else ""
            val iClear = layoutRegion.indexOf("pendingBottom = false")
            // ROLLBACK-FIX GATE CORRECTION, pre-freeze
            // (2026-11-23, build 62 freeze): the applied
            // bottom no longer calls scrollToPosition in
            // the render — build 62 replaces the pin
            // primitive itself (the old call top-anchored
            // a taller-than-viewport tail; the defect of
            // record). The block now routes through
            // pinChatToBottom(); the pinned ORDER stands
            // unchanged (the intent clears in the same
            // block that applies the bottom, before the
            // pin). The pin's own anchoring semantics are
            // held by RollbackFixture.
            val iScroll = layoutRegion.indexOf("pinChatToBottom()")
            check(
                "vc85 scroll wiring (Stage B form): the render itself clears the intent and then applies the RESOLVED action (scroll to the last item on BOTTOM) — no layout listener applies it",
                iClear >= 0 && iScroll > iClear && !mainSrc.contains("when (appliedAction)")
            )

            // ---------- vc88 Changes 19+20 wiring (source shape) ----------
            check(
                "vc88 entry wiring: the entry case is composed in renderChat — a chat change OR the show()-marked tab return, consumed by the render",
                mainSrc.contains("val chatEntryNow = chatChangedNow || chatEntryPending") &&
                    mainSrc.contains("chatEntryPending = false")
            )
            check(
                "vc88 entry wiring: show(\"chat\") marks the entry when arriving from any other screen (the same-chat tab return's only fresh-build signal)",
                mainSrc.contains("if (name == \"chat\" && screen != \"chat\") chatEntryPending = true") &&
                    mainSrc.contains("private var chatEntryPending = false")
            )
            val stepsSrc = File(root, "project/src/com/nova/agent/NovaSteps.kt").readText()
            check(
                // vc93 gate-expectation correction, pre-freeze
                // (2026-11-19, Lane B6): the vc93 A2-3 repair
                // replaced the per-render liveEpisodes()
                // serialization with a counter sum over the
                // live episodes (episode count + each
                // episode's text lengths). The pinned truth —
                // the growth measure counts the live episodes'
                // full content — stands in the counter form.
                "vc88 thinking wiring (vc93 A2-3 counter form): the growth measure counts the live episodes' full content — liveContentLenNow sums the live episodes' text lengths (no liveEpisodes().toString() serialization), over a Thinking JSON that carries its text",
                mainSrc.contains("val liveContentLenNow = if (NovaSteps.live.isNotEmpty())") &&
                    mainSrc.contains("is NovaSteps.Thinking -> n += e.text.length") &&
                    !mainSrc.contains("NovaSteps.liveEpisodes().toString().length") &&
                    stepsSrc.contains(".put(\"text\", text)")
            )
            // Scrollfix gate-expectation correction, pre-freeze
            // (2026-11-22, Stage B lane): vc88 Change 19's
            // freeze apparatus (scrollLayoutPending) guarded a
            // sample that could lie — a fresh ScrollView's
            // scrollY before its first layout. Stage B removes
            // the rebuild itself: the surface stands across
            // renders, so there is no pending-layout sample to
            // freeze against. The pinned truth — the follow
            // flag is only ever derived from the owner's real
            // position — stands in the new form: no freeze
            // field exists, and the flag is maintained by the
            // standing view's own scroll listener through the
            // model's follow seam. This check pins the
            // mechanism's ABSENCE plus the replacement, in the
            // vc96-correction form.
            check(
                "vc88 thinking wiring (Stage B form): no layout-pending freeze exists — the follow flag is maintained live by the standing RecyclerView's scroll listener through NovaChatListModel.followAtBottom",
                // (Declaration/usage forms: the activity's
                // retirement note NAMES the old fields in prose,
                // which is a record, not the apparatus.)
                !mainSrc.contains("private var scrollLayoutPending") &&
                    !mainSrc.contains("scrollLayoutPending = true") &&
                    !mainSrc.contains("if (!scrollLayoutPending)") &&
                    mainSrc.contains("NovaChatListModel.followAtBottom(") &&
                    mainSrc.contains("addOnScrollListener")
            )

            // ---------- vc89 Change 7: the unguarded Y sample ----------
            // Device root (v15.5.1): vc88 Change 19 guarded the
            // follow FLAG against sampling a pending rebuild
            // (its scrollY is the default 0), but savedScrollY
            // was still read from the outgoing view
            // UNCONDITIONALLY — so in any send/settle burst
            // (every render destroys the previous ScrollView
            // before its layout pass) the surviving render
            // carried savedScrollY = 0, and a burst render
            // resolving "restore" restored nothing: the fresh
            // view stayed at its default 0, the FIRST message.
            // The Y now keeps its last truthful value through
            // lastTruthfulScrollY, sampled under the same guard
            // as the flag; a following render with no truthful
            // Y restores the bottom instead of the top.
            // Scrollfix gate-expectation correction, pre-freeze
            // (2026-11-22, Stage B lane): vc89 Change 7's
            // truthful-Y carry (lastTruthfulScrollY) existed
            // because a "restore" re-applied a sampled Y to a
            // fresh view, and a burst render's only sample was
            // a never-laid-out rebuild's default 0 — the top.
            // Stage B abolishes the restore itself: the view
            // stands, the LayoutManager holds the reader's
            // anchor, and a render makes NO scroll call unless
            // its applied action is "bottom". There is no Y to
            // sample, carry or restore, so the failure class
            // has no mechanism left. These checks pin the
            // apparatus's ABSENCE plus the one surviving
            // application, in the vc96-correction form.
            check(
                "vc89 scroll (Stage B form): no truthful-Y carry and no sampled Y exist — nothing in the activity re-applies a scroll position",
                // (Declaration/usage forms, as above: the
                // retirement note's prose is not the apparatus.)
                !mainSrc.contains("private var lastTruthfulScrollY") &&
                    !mainSrc.contains("var savedScrollY") &&
                    !mainSrc.contains("savedScrollY = old.scrollY")
            )
            val iRender = mainSrc.indexOf("private fun renderChat()")
            val renderRegion = if (iRender >= 0) mainSrc.substring(iRender, minOf(iRender + 6000, mainSrc.length)) else ""
            check(
                "vc89 scroll (Stage B form): renderChat never restores a Y (no scrollTo anywhere in the render) — a non-bottom action leaves the standing anchor untouched",
                !renderRegion.contains("scrollTo(0,") &&
                    !renderRegion.contains("savedScrollY")
            )
            // ROLLBACK-FIX GATE CORRECTION, pre-freeze
            // (2026-11-23, build 62 freeze): same correction
            // as the vc85 wiring pin above — the render's
            // one scroll is the decided bottom, now applied
            // through the surface's one bottom pin
            // (pinChatToBottom) instead of a bare
            // scrollToPosition on the standing view.
            check(
                "vc89 scroll (Stage B form): the only scroll a render applies is the decided bottom, as the one bottom pin to the last item on the standing view",
                mainSrc.contains("if (appliedAction == \"bottom\")") &&
                    mainSrc.contains("pinChatToBottom()") &&
                    !mainSrc.contains("wasFollowing")
            )
        }

        // ---------- vc89 Change 7: the named pass tests at the seams ----------
        // SEND in a long chat while following: his message is
        // count growth with wasAtBottom — the composition
        // decides BOTTOM, never a top answer.
        check(
            "vc89 send: sending while following decides BOTTOM through both seams (the view stays on the sent message)",
            NovaChat.scrollDecision(9, 10, 0, 0, wasAtBottom = true, chatChanged = false) == "bottom" &&
                NovaMainActivity.chatFollowAction("bottom", following = true, contentGrewInPlace = false, chatChanged = false) == "bottom"
        )
        // REPLY START: the live feed appears (live count grows,
        // message count unmoved) while following — BOTTOM.
        check(
            "vc89 reply start: the live feed's arrival while following decides BOTTOM through both seams",
            NovaChat.scrollDecision(10, 10, 0, 1, wasAtBottom = true, chatChanged = false) == "bottom" &&
                NovaMainActivity.chatFollowAction("bottom", following = true, contentGrewInPlace = false, chatChanged = false) == "bottom"
        )
        // REPLY FINISH (settle): her message lands (count
        // growth) while following — BOTTOM (the vc85 chain pins
        // at the top of this fixture carry the intent across
        // the burst; this is the decision they carry).
        check(
            "vc89 reply finish: the settled message's landing while following decides BOTTOM through both seams",
            NovaChat.scrollDecision(10, 11, 1, 0, wasAtBottom = true, chatChanged = false) == "bottom" &&
                NovaMainActivity.chatFollowAction("bottom", following = true, contentGrewInPlace = false, chatChanged = false) == "bottom"
        )
        // NO PATH DECIDES "TOP": over the seams' whole input
        // space the only answers are bottom / restore / none —
        // "top" is not an answer either seam can give, on send,
        // reply start, reply finish, or anywhere else.
        check(
            "vc89 scroll: no seam answer is ever a top-jump — the full input space yields only bottom/restore/none",
            listOf(true, false).all { was ->
                listOf(true, false).all { changed ->
                    listOf(0 to 0, 0 to 1, 1 to 0, 1 to 1, 3 to 4, 4 to 3).all { (pm, nm) ->
                        listOf(0 to 0, 0 to 1, 1 to 0).all { (pl, nl) ->
                            NovaChat.scrollDecision(pm, nm, pl, nl, was, changed) in listOf("bottom", "restore", "none")
                        }
                    } &&
                        listOf("bottom", "restore", "none").all { base ->
                            listOf(true, false).all { grew ->
                                NovaMainActivity.chatFollowAction(base, was, grew, changed) in listOf("bottom", "restore", "none")
                            }
                        }
                }
            }
        )
        // READER PROTECTION stands: a reader who scrolled up is
        // never dragged down by send/reply growth — his exact Y
        // is restored (and under vc89 that Y is the truthful
        // carry above, never a dead view's 0).
        check(
            "vc89 scroll: reader protection stands — growth while NOT following still restores, never drags down",
            NovaChat.scrollDecision(9, 10, 0, 1, wasAtBottom = false, chatChanged = false) == "none" &&
                NovaMainActivity.chatFollowAction("none", following = false, contentGrewInPlace = true, chatChanged = false) == "restore" &&
                NovaMainActivity.chatFollowAction("bottom", following = false, contentGrewInPlace = true, chatChanged = false) == "restore"
        )

        if (failures > 0) {
            println("VC85 SCROLL FIXTURES: $failures FAILURE(S)")
            kotlin.system.exitProcess(1)
        }
        println("VC85 SCROLL FIXTURES: ALL PASS")
    }
}
