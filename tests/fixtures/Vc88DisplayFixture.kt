package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * vc88 display fixture — the owner's two display orders of
 * 2026-11-18 (13:30 + 13:34 EST), pinned against the real
 * model and renderer seams.
 *
 * vc92 gate-expectation correction, pre-freeze (owner device
 * report 2026-11-19 — seven Thinking tabs in one turn on
 * v15.5.2; vc92 Fix 4: ONE thinking episode per turn): S1/S2's
 * two-episode interleaved pins (thinking, step, thinking)
 * are superseded — the model now reopens the turn's one
 * episode and appends. The corrected pins are at S1/S2 with
 * the reason recorded there; every other pin stands.
 *
 * CHANGE 1 — THINKING, the BEFORE form restored (Flow Tweak
 * 7, owner 2026-11-15 20:30 EST): a thinking box opens IN
 * PLACE at EVERY thinking episode, streams, and folds to a
 * slim "Thinking ›" line that STAYS, tappable to reopen.
 * Only the live episode's box is open. This supersedes the
 * vc75/vc85 grouped form (one box per turn at the top).
 * Pinned here: the interleaved record (thinking, step,
 * thinking) resolves per episode — folded episode FOLDED
 * untoggled and BODY toggled, the live episode BODY
 * untoggled and HEADER_ONLY toggled, exactly one episode
 * open — and the settled record keeps the same order with
 * every episode folded.
 *
 * vc88 gate-expectation correction, pre-freeze (Change 31,
 * owner pick 2026-11-18 16:02 EST from the fold/fade
 * preview — 'Fade no summary' — superseding the 13:34
 * fold-and-stay order for the thinking box; steps never
 * fade, unchanged): the Change 1 pins above are RE-PINNED
 * to the fade form — the live episode's box still opens IN
 * PLACE and streams (BODY untoggled, HEADER_ONLY toggled,
 * exactly one episode open: those pins stand), but a
 * finished episode renders NONE in the live feed and a
 * settled message renders ZERO thinking views (no box, no
 * folded line, no summary). The settled RECORD still holds
 * the interleaved episodes under the hood (Change 31
 * governs rendering, not storage). Every CHANGE 2 pin
 * below stands GREEN, unchanged.
 *
 * CHANGE 2 — STEPS NEVER FADE: her steps stay in the chat
 * permanently. (vc105 G6 CORRECTION, pre-freeze, sign-off
 * of record: owner amendment 2026-11-19 19:00–19:10 EST
 * "That's it" + the vc105 charter: SUPERSEDED — steps
 * now fade per-step at settle and rest behind the
 * header; what stands of Change 2 is the RECORD: the
 * steps' data persists whole and renders in RECORD.
 * The S2 pins below are re-scoped accordingly (G5);
 * their data legs stand verbatim.) Pinned here at the seams the renderer reads:
 * the steps snapshot still carries the step after the turn
 * settles AND after completion (finishTurn + the settle
 * sequence), and messageView renders a message's steps
 * record even when its episodes record is empty — the
 * steps-only snapshots (NovaAppFlow's approve-card repost,
 * the screenshot door's repost) whose steps used to vanish
 * when the live feed drained, because the nova branch read
 * only the episodes key.
 *
 * Source-shape pins hold the renderer honest: episodesView
 * carries no grouped-box machinery (no firstThinkingAt, no
 * thinkingBoxView) and routes folded episodes to the slim
 * thinkingFoldedLine; the deleted thinkingBoxExpanded seam
 * stays deleted.
 * Change 31 source-shape update (recorded reason as above):
 * episodesView carries NO folded-line routing at all and
 * the folded-line builder is deleted — the renderer's only
 * thinking view is the live open box (thinkingOpen).
 *
 * Usage: Vc88DisplayFixture <tempdir> <lane-root>
 */
object Vc88DisplayFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun kinds(arr: JSONArray): List<String> {
        val out = ArrayList<String>()
        for (i in 0 until arr.length()) out.add(arr.optJSONObject(i)?.optString("kind") ?: "?")
        return out
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        fun src(rel: String) = File(tree, rel).readText()

        // ---------- S1: ONE thinking episode around one step, live ----------
        // vc92 gate-expectation correction, pre-freeze (owner
        // device report 2026-11-19, screenshots taken on
        // v15.5.2: SEVEN Thinking tabs in one turn; vc92 Fix 4
        // — ONE thinking tab per turn): the vc88 S1 pins that
        // read the live record as thinking/step/thinking (two
        // episodes, the Change 1 in-place-per-episode form) are
        // SUPERSEDED. The second beginThinking now REOPENS the
        // turn's one episode (same id) and the second thought
        // APPENDS to it. The render legs stand in substance,
        // evaluated on the one episode: folded, it renders the
        // FOLDED tab (BODY on tap); reopened and live, BODY
        // (HEADER_ONLY on tap). Exactly one episode exists.
        NovaSteps.beginTurn()
        val epFirst = NovaSteps.beginThinking()
        NovaSteps.thought("weighing the first tool")
        // Producing the tool folds the episode (emit folds
        // thinking itself — NovaSteps.emit).
        NovaSteps.emit("tool", "search", "Searching", "the query").done()
        val epSecond = NovaSteps.beginThinking()
        NovaSteps.thought("weighing the second tool")
        val live = NovaSteps.liveEpisodes()
        check(
            "vc92 episodes: the live record holds ONE thinking episode for the whole turn — thinking, step (the second round reopens the same episode instead of minting a second tab)",
            kinds(live) == listOf("thinking", "step") && epFirst.id == epSecond.id
        )
        var openThinking = 0
        for (i in 0 until live.length()) {
            val ep = live.optJSONObject(i) ?: continue
            if (ep.optString("kind") == "thinking" && ep.optBoolean("open", false)) openThinking++
        }
        check("vc88 episodes: exactly ONE thinking episode is open — the live one", openThinking == 1)
        val th1 = live.optJSONObject(0)
        val id1 = th1?.optString("id") ?: ""
        check(
            "vc92 episodes: the one episode carries BOTH rounds' thinking — the second thought appended, nothing lost",
            (th1?.optString("text") ?: "").contains("weighing the first tool") &&
                (th1?.optString("text") ?: "").contains("weighing the second tool")
        )
        // The folded leg, evaluated on a folded copy of the
        // one episode (the vc90 correction form stands: a
        // finished episode renders the FOLDED tab in the live
        // feed too — FOLDED untoggled, BODY on tap).
        val thFolded = if (th1 != null) JSONObject(th1.toString()).put("open", false) else null
        check(
            "vc90 correction episodes (vc105 G5 re-scope: the live in-turn tab decision; the settled leg below is the RECORD-state decision): the finished episode renders the FOLDED tab in the live feed — folded at episode end, the tab to tap; BODY when tapped",
            thFolded != null &&
                NovaStepsView.thinkingRenderState(thFolded, live = true, expandedKeys = emptySet()) == "FOLDED" &&
                NovaStepsView.thinkingRenderState(thFolded, live = true, expandedKeys = setOf(id1)) == "BODY"
        )
        check(
            "vc88 episodes: the live episode's box is OPEN (BODY) untoggled, and folds to its header on tap",
            th1 != null &&
                NovaStepsView.thinkingRenderState(th1, live = true, expandedKeys = emptySet()) == "BODY" &&
                NovaStepsView.thinkingRenderState(th1, live = true, expandedKeys = setOf(id1)) == "HEADER_ONLY"
        )
        check(
            // Change 31 note (recorded reason as above): the
            // seam's values stand as shipped — only the OPEN
            // episode's value is ever read for a view now; a
            // finished episode renders NONE whatever this
            // resolution returns (pinned in the fade checks).
            "vc88 episodes: thinkingEpisodeExpanded resolves per episode — open defaults expanded and the toggle shuts it; the finished leg's value stands but is never read for a view under Change 31",
            NovaStepsView.thinkingEpisodeExpanded(true, false) &&
                !NovaStepsView.thinkingEpisodeExpanded(true, true) &&
                !NovaStepsView.thinkingEpisodeExpanded(false, false) &&
                NovaStepsView.thinkingEpisodeExpanded(false, true)
        )
        check(
            "vc88 Change 31 episodes: the visibility gate — only the live feed's open episode renders (thinkingEpisodeRenders is live && open)",
            NovaStepsView.thinkingEpisodeRenders(live = true, open = true) &&
                !NovaStepsView.thinkingEpisodeRenders(live = true, open = false) &&
                !NovaStepsView.thinkingEpisodeRenders(live = false, open = true) &&
                !NovaStepsView.thinkingEpisodeRenders(live = false, open = false)
        )

        // ---------- S2: settle + completion — the record persists (steps fade at vc105, G6; thinking fades, Change 31) ----------
        NovaSteps.finishTurn()
        val stepsOnly = NovaSteps.snapshotJson()
        val record = NovaSteps.snapshotEpisodes()
        NovaSteps.drainSettledEpisodes()
        check(
            "vc88 no-fade: the step is STILL in the steps record after the turn settles and completes (snapshotJson after finishTurn)",
            stepsOnly.length() == 1 && stepsOnly.optJSONObject(0)?.optString("kind") == "step"
        )
        check(
            // vc92 gate-expectation correction, pre-freeze
            // (dated reason at S1 above — one thinking episode
            // per turn): was "thinking, step, thinking".
            "vc92 no-fade: the settled record preserves the turn's order — the one thinking episode, then the step",
            kinds(record) == listOf("thinking", "step")
        )
        // vc88 gate-expectation correction, pre-freeze
        // (Change 31, owner pick 2026-11-18 16:02 EST from the
        // fold/fade preview — 'Fade no summary' — superseding
        // the 13:34 fold-and-stay order for the thinking box;
        // steps never fade, unchanged): was settledAllFolded —
        // "every settled thinking episode is closed, renders
        // FOLDED untoggled, and reopens to BODY on tap". The
        // record still holds every episode closed (open=false
        // in storage — that leg stands), but rendered settled
        // each one is NONE, toggled or not: the settled
        // message holds ZERO thinking views.
        // vc90 gate-expectation correction, pre-freeze
        // (Change 10 CORRECTION, owner 2026-11-18 21:52 EST):
        // supersedes the Change 31 settledAllFaded form —
        // every settled thinking episode is closed in storage
        // (that leg stands), renders the FOLDED tab untoggled
        // and BODY on tap; a settled message holds exactly
        // ONE thinking view per episode (the slim tab — no
        // body text, no summary).
        var settledAllFolded = true
        var settledThinkingViews = 0
        var settledThinkingCount = 0
        for (i in 0 until record.length()) {
            val ep = record.optJSONObject(i) ?: continue
            if (ep.optString("kind") != "thinking") continue
            settledThinkingCount++
            if (ep.optBoolean("open", true)) settledAllFolded = false
            if (NovaStepsView.thinkingRenderState(ep, live = false, expandedKeys = emptySet()) != "FOLDED") settledAllFolded = false
            if (NovaStepsView.thinkingRenderState(ep, live = false, expandedKeys = setOf(ep.optString("id"))) != "BODY") settledAllFolded = false
            if (NovaStepsView.thinkingRenderState(ep, live = false, expandedKeys = emptySet()) == "FOLDED") settledThinkingViews++
        }
        check(
            "vc90 correction settle (vc105 G5 re-scope: RECORD state): every settled thinking episode is closed in storage and renders the FOLDED tab, BODY on tap, in RECORD — a reopened record holds exactly one thinking view per episode (the slim tab; no body text, no summary); at rest it holds none (CLEAN, companion pin below)",
            settledAllFolded && settledThinkingViews == settledThinkingCount && settledThinkingCount > 0
        )
        check(
            // vc105 G5 companion pin (correction recorded at
            // the CHANGE 2 header above): the resting render.
            "vc105 G5 companion settle: at rest the settled block renders CLEAN through blockMode (header only — no thinking view, no step rows), and RECORD when its header is tapped",
            NovaSteps.blockMode(live = false, settled = true, recordOpen = false, runSettledTs = 1000L, thinkingGoneAt = 2000L, nowMs = 5000L) == "CLEAN" &&
                NovaSteps.blockMode(live = false, settled = true, recordOpen = true, runSettledTs = 1000L, thinkingGoneAt = 2000L, nowMs = 5000L) == "RECORD"
        )
        check(
            "vc105 G5 settle (RIDER 2 label correction 2026-11-22): the settled record's step still passes the record-machinery gate stepRendersInThread - the machinery stands as her internal record and (Rider 2) never renders into the chat; its data persists (the record pins above stand)",
            NovaStepsView.stepRendersInThread(record.optJSONObject(1)?.optString("type") ?: "")
        )
        check(
            "vc88 settle: the live feed drains at settle (vc85 lock stands) — the record on the message stands as data only (RIDER 2, 2026-11-22: it is never rendered into the chat)",
            NovaSteps.liveEpisodes().length() == 0
        )

        // ---------- S3: renderer source shapes ----------
        // vc88 verify fix (gate-expectation correction,
        // pre-freeze, Change 1 — owner order 2026-11-18 13:30
        // EST): the region bound is "fun thinkingOpen" — the
        // shipped thinkingOpen carries NO `private` modifier,
        // so the old "private fun thinkingOpen" bound never
        // matched, substringBefore returned the rest of the
        // file, and history comments naming the deleted
        // thinkingBoxView failed the no-machinery leg. Bounded
        // to the episodesView body itself, the bare-word legs
        // below are exact.
        val stepBox = src("project/src/com/nova/agent/NovaStepsView.kt")
        val episodesRegion = stepBox.substringAfter("fun episodesView").substringBefore("fun thinkingOpen")
        check(
            // vc88 gate-expectation correction, pre-freeze
            // (Change 31, owner pick 2026-11-18 16:02 EST from
            // the fold/fade preview — 'Fade no summary' —
            // superseding the 13:34 fold-and-stay order for
            // the thinking box; steps never fade, unchanged at vc88 — superseded at vc105, steps fade, G6):
            // was "episodesView renders folded episodes as the
            // slim line (thinkingFoldedLine)" — the renderer
            // now routes NO episode to a folded line; its only
            // thinking view is the live open box.
            // vc90 gate-expectation correction, pre-freeze
            // (Change 10 CORRECTION, as above): the FOLDED
            // branch is back — as thinkingOpen's own folded
            // render (the tab), not the deleted folded-line
            // builder; grouped-box machinery stays out.
            // vc132 GATE CORRECTION, pre-freeze (parent's named
            // sign-off 2026-11-21, rules-yield-to-right; the
            // owner's display rules 2026-11-20 20:44–20:46 EST
            // REMOVED the Thinking display entire in this
            // build): the pin asserted the FOLDED tab routing
            // in episodesView — removed with the display.
            // Re-pinned to the removal's own shape: no FOLDED
            // branch, and the grouped-box machinery stays out.
            "vc90 correction renderer (vc132 correction): episodesView carries NO FOLDED tab routing and NO grouped-box machinery (no thinkingFoldedLine call, no FOLDED branch, no firstThinkingAt, no thinkingBoxView)",
            !episodesRegion.contains("thinkingFoldedLine") &&
                !episodesRegion.contains("\"FOLDED\"") &&
                !episodesRegion.contains("firstThinkingAt") &&
                !episodesRegion.contains("thinkingBoxView")
        )
        check(
            "vc88 renderer: the grouped box and the live/settled expansion seam stay deleted (no thinkingBoxView / thinkingBoxExpanded DEFINITIONS — the words survive only in history comments)",
            !stepBox.contains("fun thinkingBoxView") && !stepBox.contains("fun thinkingBoxExpanded")
        )
        check(
            // Same Change 31 correction: was "the folded line
            // is the slim tappable row — the word Thinking, the
            // › chevron, a 40dp minimum touch row" — the
            // builder is DELETED; in its place the live open
            // box stands as the renderer's only thinking form
            // (its own 40dp header row and toggle stand).
            // vc93 gate-expectation correction, pre-freeze
            // (2026-11-19, Lane B6): the vc93 A2-6 repair
            // raised the thinking header's touch row from
            // 40dp to 48dp; the Change 31 truth (folded-line
            // builder deleted, live open box the only form)
            // stands.
            "vc88 Change 31 renderer (vc93 A2-6 row form): the folded-line builder is DELETED (no definition remains) and the live open box is the only thinking form — bare Thinking header, 48dp touch row, toggle door",
            !stepBox.contains("fun thinkingFoldedLine") &&
                stepBox.contains("fun thinkingOpen") &&
                stepBox.substringAfter("fun thinkingOpen").contains("\"Thinking\"") &&
                stepBox.substringAfter("fun thinkingOpen").contains("minimumHeight = NovaUi.dp(act, 48)") &&
                stepBox.substringAfter("fun thinkingOpen").contains("setOnClickListener")
        )
        val main = src("project/src/com/nova/agent/NovaMainActivity.kt")
        check(
            // RE-PIN (2026-11-22) - OWNER RIDER 2 (2026-11-22, owner's order 2026-11-22 04:20-04:24 EST at the tab build freeze, pointing at the 2026-11-21 18:41 preview - 'This what I want'; gate-expectation fence satisfied by his named order here): messageView
            // renders NO episodes; the episodes/steps record
            // fallback stands as RECORD DATA only (the reveal
            // seam reads episodes, else steps).
            "vc88 (RIDER 2 form, 2026-11-22): messageView renders NO episodes - no NovaStepsView.episodesView( call stands in NovaMainActivity, and the record fallback (episodes, else steps) stands as data only",
            !main.contains("NovaStepsView.episodesView(") &&
                main.contains("val eps = m.optJSONArray(\"episodes\") ?: m.optJSONArray(\"steps\")")
        )
        check(
            // vc89 CHANGE 5 gate-expectation correction,
            // pre-freeze (owner device report 2026-11-18
            // 17:06 EST, v15.5.1 — the fade left a "Thinking"
            // remnant): was "the live branch still renders
            // the live feed per episode (live = true)" — the
            // hard-coded true IS the defect's root: it painted
            // the feed live-shaped over episodes that had
            // outlived their turn in NovaSteps.live (an
            // undrained reaction-only terminal; a switch-
            // dropped turn whose fold never ran), leaving the
            // "Thinking" header under the settled messages.
            // The branch now passes the turn's actual
            // liveness (live = turnLive); per-episode live
            // rendering during a real turn is unchanged.
            // RE-PIN (2026-11-22) - OWNER RIDER 2 (2026-11-22, owner's order 2026-11-22 04:20-04:24 EST at the tab build freeze, pointing at the 2026-11-21 18:41 preview - 'This what I want'; gate-expectation fence satisfied by his named order here): the live
            // branch renders no feed at all; under the turn's
            // actual liveness it builds only the working line.
            // Scrollfix gate-expectation correction, pre-freeze
            // (2026-11-22, Stage B lane): the construction moved
            // from renderChat's inline list to the model's
            // WORKING item + its bind; the pinned truth — only
            // the working line, gated on the turn's ACTUAL
            // liveness — stands in the new form (the model's
            // gating itself is behaviour-pinned by
            // ScrollStageBFixture's item-order checks).
            "vc89 Change 5 renderer (RIDER 2 form, 2026-11-22; Stage B surface form): the live position builds ONLY the working line under the turn's ACTUAL liveness - the model input carries the render's turnLive and the WORKING bind builds buildWorkingLine(), and no episodesView call with any liveness",
            main.contains("if (turnLive)") && main.contains("NovaChatListModel.Kind.WORKING -> buildWorkingLine()") &&
                main.contains("turnLive = turnLive") &&
                !main.contains("NovaStepsView.episodesView(this, liveEps")
        )

        if (failures > 0) {
            println("VC88-DISPLAY: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC88-DISPLAY: ALL PASS")
    }
}
