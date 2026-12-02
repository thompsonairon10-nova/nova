package com.nova.agent

import java.io.File
import org.json.JSONObject

/**
 * Vc89ThinkingFadeFixture — host proof for the vc89
 * CHANGE 5 fix (owner device report 2026-11-18 17:06 EST,
 * v15.5.1: the thinking box did not open/expand as it
 * should during the episode, and the fade left a leftover
 * "Thinking" dropdown/bar on the settled message).
 *
 * vc88 Change 31 shipped the fade at the SEAM:
 * NovaStepsView.thinkingEpisodeRenders(live, open) =
 * live && open, finished episodes render NONE, settled
 * messages render zero thinking views — and the seam
 * fixtures passed. On device the remnant persisted,
 * because the seam's `live` input was not the turn's
 * liveness at the one call site that feeds the thread's
 * live position: NovaMainActivity.renderChat computed
 * `turnLive = NovaChat.busy || NovaSteps.remoteActive`
 * (and used it only for the working dots), then called
 * episodesView for the live feed with a HARD-CODED
 * live = true. The feed therefore painted in live shape
 * whatever NovaSteps.live still held — and episodes can
 * outlive their turn in that list:
 *  - a terminal reply with no text (a reaction-only
 *    answer) never calls appendNovaWithSteps, so the
 *    turn's episodes are never drained (the settle drain
 *    lives inside that append);
 *  - a turn dropped by the account-switch seal returns
 *    through recordDrop paths whose finally block is
 *    generation-guarded, so finishTurn's fold never runs
 *    and its thinking episode stays open = true.
 * Either leftover, painted live-shaped at the live
 * position under the settled messages, is the remnant
 * "Thinking" header/bar — and it stayed until the next
 * turn's beginTurn cleared the list.
 *
 * The fix (renderChat): the live feed's flag IS turnLive.
 * During a real turn (busy / remoteActive) the box opens
 * in place and streams exactly as before; the moment the
 * turn ends — busy clears BEFORE finishTurn in runTurn's
 * finally — every later render (the settle chain, the
 * 150 ms coalescer, a cold re-entry, a chat switch back)
 * paints ZERO thinking from the feed, whatever the list
 * still holds. Settled messages already rendered with
 * live = false and still do; steps are untouched (their
 * gate never read this flag).
 *
 * These pins target the ROOT — the actual value that was
 * wrong (the hard-coded true at the feed call, and the
 * composition it produced over an outlived episode) —
 * not just the seam contract the vc88 fixtures pinned.
 *
 * vc90 CORRECTION NOTE (owner, 2026-11-18 21:52 EST):
 * Change 10's correction supersedes the fade-entirely
 * settled form — a finished episode now folds to the slim
 * "Thinking ›" tab that stays in the thread. The two pins
 * that asserted the settled record renders NONE are
 * re-pinned to the tab form (FOLDED at rest, BODY when
 * tapped); every remnant pin above — the outlived OPEN
 * episode, the turnLive feed value — stands unchanged,
 * because the tab is a FINISHED episode's form, never a
 * live-shaped leftover.
 *
 * Usage: Vc89ThinkingFadeFixture <tempdir> <lane-root>
 */
object Vc89ThinkingFadeFixture {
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
        // ---------- during the episode: the box opens and streams ----------
        check(
            "vc89 fade: while her turn is live and the episode is open with words, the box renders BODY (opens in place, streams)",
            NovaStepsView.thinkingRenderState(live = true, open = true, hasText = true, expanded = true) == "BODY"
        )
        check(
            "vc89 fade: a live open episode before words arrive renders HEADER_ONLY (the box is up in place, not absent)",
            NovaStepsView.thinkingRenderState(live = true, open = true, hasText = false, expanded = true) == "HEADER_ONLY"
        )

        // ---------- the remnant composition, driven through the real model ----------
        // Build the exact leftover the device showed: a turn
        // whose thinking episode is STILL OPEN in the live
        // list after its turn ended (no fold, no drain — the
        // reaction-only terminal / switch-drop shapes).
        NovaSteps.beginTurn()
        NovaSteps.beginThinking()
        NovaSteps.thought("Weighing the options before answering.")
        val step = NovaSteps.emit("tool", "terminal", "Running the check", "ls")
        step.done()
        NovaSteps.beginThinking()
        NovaSteps.thought("One more consideration before the answer lands.")
        val leftover = NovaSteps.liveEpisodes()
        var openThinking: JSONObject? = null
        var stepEntry: JSONObject? = null
        for (i in 0 until leftover.length()) {
            val e = leftover.optJSONObject(i) ?: continue
            if (e.optString("kind") == "thinking" && e.optBoolean("open", false)) openThinking = e
            if (e.optString("kind") == "step") stepEntry = e
        }
        check(
            "vc89 fade: the leftover exists in the model — an episode still open = true in the live list after its turn (the undrained shapes)",
            openThinking != null && stepEntry != null
        )
        check(
            // This is the value that was wrong on device: the
            // vc88 feed's hard-coded live = true resolves the
            // leftover to a rendered box (HEADER_ONLY/BODY) —
            // the remnant "Thinking" dropdown under her
            // settled messages.
            "vc89 fade: resolved with the vc88 hard-coded live = true, the leftover WOULD render — that composition is the remnant",
            openThinking != null &&
                NovaStepsView.thinkingRenderState(openThinking, live = true, expandedKeys = emptySet()) != "NONE"
        )
        check(
            // The fix's composition: renderChat now passes the
            // turn's actual liveness; once the turn is over
            // that is false, and the same leftover renders
            // NOTHING — no header, no dropdown stub, no bar.
            "vc89 fade: resolved under the turn's actual post-turn liveness (live = false), the leftover renders NONE — the whole episode element is gone",
            openThinking != null &&
                NovaStepsView.thinkingRenderState(openThinking, live = false, expandedKeys = emptySet()) == "NONE" &&
                !NovaStepsView.thinkingEpisodeRenders(live = false, open = true)
        )
        check(
            "vc89 fade (RIDER 2 label correction 2026-11-22): the leftover's step still passes the record-machinery gate stepRendersInThread under the same post-turn state - the machinery stands as her internal record and (Rider 2) never renders into the chat",
            stepEntry != null && NovaStepsView.stepRendersInThread(stepEntry.optString("type"))
        )

        // ---------- the normal settle + cold re-render stay clean ----------
        NovaSteps.finishTurn()
        val record = NovaSteps.snapshotEpisodes()
        NovaSteps.drainSettledEpisodes()
        var recThinking: JSONObject? = null
        for (i in 0 until record.length()) {
            val e = record.optJSONObject(i) ?: continue
            if (e.optString("kind") == "thinking") recThinking = e
        }
        check(
            // vc90 gate-expectation correction, pre-freeze
            // (Change 10 CORRECTION, owner 2026-11-18 21:52
            // EST): the settled record's finished episode no
            // longer renders NONE — it renders the slim
            // FOLDED "Thinking ›" tab that STAYS in the
            // thread, and BODY when its tab is tapped. This
            // is the owner's chosen settled form, NOT the
            // vc89 remnant (which was an outlived OPEN
            // episode painted live-shaped — the pins above
            // stand unchanged).
            "vc90 correction (RIDER 2 label correction 2026-11-22): the settled record's thinking resolves to the FOLDED tab state in the record machinery, and BODY when its key is in the expanded set - a machinery resolution only; (Rider 2) no thinking view renders into the chat",
            recThinking != null &&
                NovaStepsView.thinkingRenderState(recThinking, live = false, expandedKeys = emptySet()) == "FOLDED" &&
                NovaStepsView.thinkingRenderState(recThinking, live = false, expandedKeys = setOf(recThinking.optString("id"))) == "BODY"
        )
        check(
            "vc89 fade: after the normal settle drain the live list is empty — the feed has nothing left to paint a second time",
            NovaSteps.live.isEmpty()
        )
        NovaSteps.beginTurn()

        // ---------- source shape: the value at the actual call site ----------
        if (args.size >= 2) {
            val root = File(args[1])
            val mainSrc = File(root, "project/src/com/nova/agent/NovaMainActivity.kt").readText()
            check(
                // RE-PIN (2026-11-22) - OWNER RIDER 2 (2026-11-22, owner's order 2026-11-22 04:20-04:24 EST at the tab build freeze, pointing at the 2026-11-21 18:41 preview - 'This what I want'; gate-expectation fence satisfied by his named order here): there is no
                // live-feed call at all; the live position
                // builds only the working line, gated on the
                // turn's actual liveness.
                // Scrollfix gate-expectation correction, pre-freeze
                // (2026-11-22, Stage B lane): the construction
                // moved to the model's WORKING item + bind; the
                // pinned truth (only the working line, gated on
                // the turn's ACTUAL liveness, no live feed)
                // stands in the new form.
                "vc89 fade wiring (RIDER 2 form, 2026-11-22; Stage B surface form): the live position builds ONLY the working line under the turn's ACTUAL liveness - the model input carries the render's turnLive and the WORKING bind builds buildWorkingLine(), and NO episodesView live-feed call",
                mainSrc.contains("if (turnLive)") && mainSrc.contains("NovaChatListModel.Kind.WORKING -> buildWorkingLine()") &&
                    mainSrc.contains("turnLive = turnLive") &&
                    !mainSrc.contains("NovaStepsView.episodesView(this, liveEps")
            )
            check(
                "vc89 fade wiring (RIDER 2 form, 2026-11-22): the hard-coded live = true at the live-feed call is GONE with the call entire (no live-shaped paint over an outlived episode)",
                !mainSrc.contains("NovaStepsView.episodesView(this, liveEps, live = true, expandedThinking")
            )
            check(
                "vc89 fade wiring: turnLive is the busy/remoteActive truth the feed now consumes (it was computed in vc88 and used only for the dots)",
                mainSrc.contains("val turnLive = NovaChat.busy || NovaSteps.remoteActive")
            )
            check(
                // RE-PIN (2026-11-22) - OWNER RIDER 2 (2026-11-22, owner's order 2026-11-22 04:20-04:24 EST at the tab build freeze, pointing at the 2026-11-21 18:41 preview - 'This what I want'; gate-expectation fence satisfied by his named order here): settled
                // messages render NO episodes (her message
                // and the note fallback alike).
                "vc89 fade wiring (RIDER 2 form, 2026-11-22): settled messages render NO episodes - no NovaStepsView.episodesView( call stands in NovaMainActivity at all",
                !mainSrc.contains("NovaStepsView.episodesView(")
            )
            val stepBoxSrc = File(root, "project/src/com/nova/agent/NovaStepsView.kt").readText()
            check(
                // vc90 gate-expectation correction, pre-freeze
                // (Change 10 CORRECTION, as above): the render
                // decision's composition changed — an open
                // episode outside the live feed is NONE, and
                // finished episodes decide through
                // thinkingBoxState's FOLDED/BODY legs;
                // thinkingEpisodeRenders keeps its live-box
                // meaning (live && open).
                "vc90 correction wiring: thinkingRenderState bars a settled live box (open && !live -> NONE) and episodesView routes thinking through it",
                stepBoxSrc.contains("if (open && !live) \"NONE\"") &&
                    stepBoxSrc.contains("fun thinkingEpisodeRenders(live: Boolean, open: Boolean): Boolean = live && open")
            )
        }

        if (failures > 0) {
            println("VC89-THINKINGFADE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC89-THINKINGFADE: ALL PASS")
    }
}
