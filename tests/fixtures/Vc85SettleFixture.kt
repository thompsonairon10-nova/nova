package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * Vc85SettleFixture — host proof for the vc85 THINKING-TWICE
 * FIX (owner device report 2026-11-18 09:05 EST: v15.3.8 on
 * his A16 rendered ONE turn's thinking TWICE — the settled
 * box folded at the top of her message, and the same episode
 * again, expanded, at the live position BELOW her answer,
 * over the model-picker row).
 *
 * Root cause, proven in the vc85 lane: NovaSteps
 * .snapshotEpisodes() is non-draining BY DESIGN, and the
 * local turn's settle (NovaChat.appendNovaWithSteps)
 * attached the snapshot to the terminal message but left
 * the turn's episodes in NovaSteps.live until the NEXT
 * turn's beginTurn cleared them. renderChat renders the
 * live feed whenever the list is non-empty, so the finished
 * turn's episodes painted a second time, in live shape
 * (thinkingBoxExpanded(live=true) = expanded), under her
 * answer. The two surfaces in the screenshot are the ONE
 * vc75 grouped box (NovaStepsView.thinkingBoxView) rendered
 * by both paths — the "legacy-looking" top row is the
 * settled FOLDED state of that same box, not a second
 * renderer (NovaStepsView.thinkingOpen, the pre-vc75
 * single-episode form, has no callers in the tree).
 *
 * The fix: the settle drains — appendNovaWithSteps calls
 * NovaSteps.drainSettledEpisodes() right after both
 * snapshots, so a completed turn's episodes leave the live
 * list in the same breath as the record landing on its
 * message. Wire-owned steps are spared (a concurrent PC
 * stream owns their exit).
 *
 * THIRD FAULT, same surface (owner, 2026-11-18 09:58 EST:
 * "The thinking box never close when she finishes"): the
 * completion fold DOES fire in the model — finishTurn
 * closes the episode (open=false) and the snapshot forces
 * open=false — but the leftover live render resolves its
 * expansion through the LIVE default (thinkingBoxExpanded
 * (live=true, untoggled) = expanded), so a finished
 * episode painted live-shaped shows BODY forever: the fold
 * is masked, never visible. Same stale-live root; the
 * drain makes a completed turn unreachable by the live
 * path, so the one box that remains is the settled one,
 * whose end state is FOLDED and whose toggle re-expands
 * it (pinned in S1 below).
 *
 * vc88 note (owner order 2026-11-18 13:34 EST): the grouped
 * box is superseded — thinking renders PER EPISODE again
 * (Flow Tweak 7), each episode resolving its own expansion
 * through NovaStepsView.thinkingEpisodeExpanded, so a finished
 * episode defaults folded in every feed and the state the
 * fold pin named is unreachable by construction. The settle
 * drain and every S1/S2 pin below stand as written; only
 * the fold pin moved to the per-episode form.
 *
 * vc88 gate-expectation correction, pre-freeze (Change 31,
 * owner pick 2026-11-18 16:02 EST from the fold/fade
 * preview — 'Fade no summary' — superseding the 13:34
 * fold-and-stay order for the thinking box; steps never
 * fade, unchanged): the render-decision pins below are
 * RE-PINNED — a finished episode renders NONE in every
 * feed and the settled record's thinking renders NONE
 * (zero thinking views for a settled message; its toggle
 * re-opens nothing, there is no line left). The settle
 * drain, the persisted-record pins (the record still
 * holds the thinking episode under the hood — Change 31
 * governs what the THREAD renders, not what the message
 * JSON keeps) and every steps pin stand as written.
 *
 * vc105 GATE CORRECTIONS G5+G6, pre-freeze (sign-off of
 * record: the owner's 2026-11-19 19:00–19:10 EST
 * amendment, final word "That's it", + the vc105
 * charter): the FOLDED-at-rest settle pins below are
 * RE-SCOPED to the RECORD state — thinkingRenderState
 * is unchanged and FOLDED remains its decision for a
 * finished episode, but a settled block at rest now
 * renders CLEAN (header only) through
 * NovaSteps.blockMode; companion CLEAN pins stand
 * beside the re-scoped pins. The "steps never fade"
 * statements are corrected (G6): steps fade per-step
 * at settle; their DATA persists whole (every
 * persistence pin below stands verbatim).
 *
 * These pins drive the REAL model
 * through the settle sequence appendNovaWithSteps performs
 * (snapshotJson + snapshotEpisodes + drainSettledEpisodes)
 * and pin the composition the thread can then render:
 * exactly ONE thinking element for a completed turn, in
 * the settled record, ahead of the steps; the live feed —
 * renderChat's only other thinking source — empty.
 *
 * Usage: Vc85SettleFixture <tempdir> <lane-root>
 */
object Vc85SettleFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun thinkingCount(arr: JSONArray): Int {
        var n = 0
        for (i in 0 until arr.length()) {
            if (arr.optJSONObject(i)?.optString("kind") == "thinking") n++
        }
        return n
    }

    @JvmStatic
    fun main(args: Array<String>) {
        // ---------- S1: the screenshot turn (thinking, then her answer) ----------
        NovaSteps.beginTurn()
        NovaSteps.beginThinking()
        NovaSteps.thought("The user is asking me to look up the best restaurants near them.")
        check(
            "vc85 fold: while she thinks, the episode is open (the box is up)",
            NovaSteps.liveEpisodes().optJSONObject(0)?.optBoolean("open", false) == true
        )
        NovaSteps.finishTurn()
        check(
            "vc85 fold: the completion fold FIRES — finishTurn closes the episode (open=false)",
            NovaSteps.liveEpisodes().optJSONObject(0)?.optBoolean("open", true) == false
        )
        check(
            // vc88 gate-expectation correction, pre-freeze
            // (Change 31, owner pick 2026-11-18 16:02 EST from
            // the fold/fade preview — 'Fade no summary' —
            // superseding the 13:34 fold-and-stay order for
            // the thinking box; steps never fade, unchanged at vc88 — superseded at vc105, steps fade, G6):
            // was the Change 1 pin "a finished episode resolved
            // LIVE-shaped shows FOLDED" — under the fade a
            // finished episode renders NONE even resolved
            // live-shaped: the never-closing state AND the
            // folded-stays state are both unreachable now; the
            // settle drain below stands as the second lock,
            // exactly as vc85 pinned it.
            // vc90 gate-expectation correction, pre-freeze
            // (Change 10 CORRECTION, owner 2026-11-18 21:52
            // EST): supersedes the Change 31 fade for this
            // leg too — a finished episode resolved LIVE-shaped
            // shows the slim FOLDED tab that stays in the
            // thread (the never-closing state stays
            // unreachable; the settle drain stands below).
            "vc90 correction (vc105 G5 re-scope: the LIVE in-turn tab decision — a settled block at rest is CLEAN, pinned below): a finished episode resolved LIVE-shaped shows the FOLDED tab (it folds at episode end — the slim tab remains)",
            NovaStepsView.thinkingRenderState(
                JSONObject().put("kind", "thinking").put("id", "th-85").put("open", false)
                    .put("text", "The user is asking me to look up the best restaurants near them."),
                live = true, expandedKeys = emptySet()
            ) == "FOLDED"
        )
        // The settle sequence, exactly as appendNovaWithSteps runs it.
        val stepsOnly = NovaSteps.snapshotJson()
        val record = NovaSteps.snapshotEpisodes()
        NovaSteps.drainSettledEpisodes()
        check("vc85 settle: a thinking-only turn's steps snapshot is empty (no steps claimed)", stepsOnly.length() == 0)
        check(
            "vc85 settle: the settled record holds exactly one episode — the thinking",
            record.length() == 1 && record.optJSONObject(0)?.optString("kind") == "thinking"
        )
        val recThinking = record.optJSONObject(0)
        check(
            // Persistence truth under Change 31 (recorded
            // reason as in the header): the ORDER governs what
            // the THREAD RENDERS, not what the message JSON
            // keeps — the record still holds the episode,
            // folded in storage (open=false) with its full
            // text; it simply never renders (pinned just
            // below). Persistence machinery is untouched.
            "vc85 settle: the recorded thinking is folded in storage (open=false) with its full text — the record persists under the hood (Change 31 governs rendering, not storage)",
            recThinking?.optBoolean("open", true) == false &&
                recThinking?.optString("text") == "The user is asking me to look up the best restaurants near them."
        )
        check(
            "vc85 settle: after the drain the live list is EMPTY — renderChat's live feed has nothing left to paint a second time",
            NovaSteps.live.isEmpty() && NovaSteps.liveEpisodes().length() == 0
        )
        check(
            "vc85 settle: exactly ONE thinking element exists for the completed turn (settled record + live feed)",
            thinkingCount(record) + thinkingCount(NovaSteps.liveEpisodes()) == 1
        )
        val recId = recThinking?.optString("id") ?: ""
        check(
            // vc88 gate-expectation correction, pre-freeze
            // (Change 31, owner pick 2026-11-18 16:02 EST from
            // the fold/fade preview — 'Fade no summary' —
            // superseding the 13:34 fold-and-stay order for
            // the thinking box; steps never fade, unchanged at vc88 — superseded at vc105, steps fade, G6):
            // was "the settled box's default decision is
            // FOLDED (header + dropdown, stays in the thread)"
            // — a settled message now renders ZERO thinking
            // views: the recorded episode's decision is NONE.
            // vc90 gate-expectation correction, pre-freeze
            // (Change 10 CORRECTION, as above): was the
            // Change 31 NONE pin — a settled message now
            // holds exactly the slim FOLDED tab for the
            // finished episode (no body, no summary).
            "vc90 correction settle (vc105 G5 re-scope: RECORD state): the REOPENED record's thinking renders the FOLDED tab — a reopened record holds the slim tab (no body text, no summary)",
            recThinking != null && NovaStepsView.thinkingRenderState(recThinking, false, emptySet()) == "FOLDED"
        )
        check(
            // Same Change 31 correction: was "the folded box
            // re-opens on its toggle (BODY) — tappable to
            // re-read" — there is no line left to tap; the
            // toggle set cannot resurrect a settled episode.
            // vc90 gate-expectation correction, pre-freeze
            // (Change 10 CORRECTION, as above): the tab IS
            // the thing left to tap — the toggle re-opens
            // the settled episode to BODY, exactly as the
            // owner ordered ("tappable to reopen").
            "vc90 correction settle (vc105 G5 re-scope: RECORD state): tapping the record's tab re-opens the episode (BODY) — in RECORD the tab is the thing left to tap",
            recThinking != null && NovaStepsView.thinkingRenderState(recThinking, false, setOf(recId)) == "BODY"
        )
        check(
            // vc105 G5 companion pin (correction recorded in
            // the header): the settled record's RESTING
            // render is CLEAN — the header alone stands in
            // the thread; the FOLDED/BODY decisions above
            // are what RECORD renders when the header is
            // tapped. The record's data (pinned above) is
            // untouched by the resting render.
            "vc105 G5 companion settle: at rest the settled block renders CLEAN through blockMode (header only — no thinking view, no step rows), and RECORD when its header is tapped",
            NovaSteps.blockMode(live = false, settled = true, recordOpen = false, runSettledTs = 1000L, thinkingGoneAt = 2000L, nowMs = 5000L) == "CLEAN" &&
                NovaSteps.blockMode(live = false, settled = true, recordOpen = true, runSettledTs = 1000L, thinkingGoneAt = 2000L, nowMs = 5000L) == "RECORD"
        )
        check(
            "vc88 Change 31 settle: the visibility gate agrees — a settled message's thinking never renders (thinkingEpisodeRenders false for live=false, open or not)",
            recThinking != null && !NovaStepsView.thinkingEpisodeRenders(live = false, open = recThinking.optBoolean("open", false)) &&
                !NovaStepsView.thinkingEpisodeRenders(live = false, open = true)
        )

        // ---------- S2: thinking + a step — order and drain ----------
        NovaSteps.beginTurn()
        NovaSteps.beginThinking()
        NovaSteps.thought("First she weighs the options. Then she picks the tool.")
        val step = NovaSteps.emit("tool", "terminal", "Running the check", "ls")
        step.done()
        NovaSteps.finishTurn()
        val record2 = NovaSteps.snapshotEpisodes()
        NovaSteps.drainSettledEpisodes()
        check(
            "vc85 settle: the record's order is thinking first, then the step (box precedes steps; her words follow both)",
            record2.length() == 2 &&
                record2.optJSONObject(0)?.optString("kind") == "thinking" &&
                record2.optJSONObject(1)?.optString("kind") == "step" &&
                record2.optJSONObject(1)?.optString("title") == "Running the check"
        )
        check(
            "vc85 settle: after the drain nothing of the turn remains live (no second attach, no second paint)",
            NovaSteps.live.isEmpty() && NovaSteps.snapshotJson().length() == 0 && NovaSteps.snapshotEpisodes().length() == 0
        )
        check(
            // vc88 Change 31 (recorded reason as in the
            // header): the settled record above still HOLDS
            // thinking-then-step under the hood, but rendered
            // as a settled message (live = false) the thinking
            // contributes zero views while the step still
            // renders — Change 2's steps-never-fade stands
            // GREEN, unchanged, beside the fade.
            // vc90 gate-expectation correction, pre-freeze
            // (Change 10 CORRECTION, as above): the thinking
            // leg is the FOLDED tab now; the step leg stands
            // exactly as Change 2 left it.
            "vc90 correction settle (vc105 G5 re-scope; RIDER 2 label correction 2026-11-22): in RECORD the record's thinking resolves FOLDED and its step still passes the record-machinery gate stepRendersInThread - the machinery stands as her internal record and (Rider 2) never renders into the chat; the step's data persists (the snapshot pins above stand)",
            record2.optJSONObject(0) != null &&
                NovaStepsView.thinkingRenderState(record2.optJSONObject(0)!!, false, emptySet()) == "FOLDED" &&
                NovaStepsView.stepRendersInThread(record2.optJSONObject(1)?.optString("type") ?: "")
        )

        // ---------- S3: a concurrent wire-owned step is spared ----------
        NovaSteps.beginTurn()
        val wire = NovaSteps.emitRemote(
            JSONObject().put("type", "step").put("job", "j85").put("step", "Patching file")
                .put("kind", "start").put("ts", 1700000800000L)
        )
        NovaSteps.beginThinking()
        NovaSteps.thought("Local thinking beside a PC stream.")
        NovaSteps.finishTurn()
        NovaSteps.snapshotEpisodes()
        NovaSteps.drainSettledEpisodes()
        val liveAfter = NovaSteps.liveEpisodes()
        check(
            "vc85 settle: a wire-owned step is SPARED by the drain (the PC stream owns its exit)",
            liveAfter.length() == 1 && liveAfter.optJSONObject(0)?.optString("kind") == "step" &&
                liveAfter.optJSONObject(0)?.optString("id") == wire.id
        )
        check(
            "vc85 settle: the local thinking episode still drained beside the spared wire step",
            thinkingCount(liveAfter) == 0
        )
        NovaSteps.freezeRemote()
        check("vc85 settle: freezeRemote still drains the wire step on its own exit", NovaSteps.live.isEmpty())

        // ---------- S4: text-less thinking drains too ----------
        NovaSteps.beginTurn()
        NovaSteps.beginThinking()
        val quiet = NovaSteps.emit("tool", "terminal", "Quiet step", "true")
        quiet.done()
        NovaSteps.finishTurn()
        val record4 = NovaSteps.snapshotEpisodes()
        NovaSteps.drainSettledEpisodes()
        check(
            "vc85 settle: a text-less thinking episode leaves no record (vc75 pin holds)",
            record4.length() == 1 && record4.optJSONObject(0)?.optString("kind") == "step"
        )
        check(
            "vc85 settle: the text-less thinking episode drains too — it cannot hold the live feed open",
            NovaSteps.live.isEmpty()
        )

        // ---------- S5: draining an empty live list is a no-op ----------
        NovaSteps.beginTurn()
        NovaSteps.drainSettledEpisodes()
        check("vc85 settle: draining an empty live list is a no-op", NovaSteps.live.isEmpty())

        // ---------- source shape: the wiring (lane root given) ----------
        if (args.size >= 2) {
            val root = File(args[1])
            fun src(name: String): String =
                File(root, "project/src/com/nova/agent/$name").readText()
            val chatSrc = src("NovaChat.kt")
            val iAppend = chatSrc.indexOf("private fun appendNovaWithSteps")
            // DEFECT-FIX FREEZE CORRECTION, pre-freeze (2026-11-22): the window widens 2200 -> 3400, measured on the
            // composed tree — the defect-fix settle seam moves the snapshot to offset 2508 and the drain to 3203;
            // the pinned order (snapshot first, drain second) is intact and the pinned lines are byte-unchanged.
            // BUILD 53 FREEZE CORRECTION, pre-delivery (2026-11-23; gate-expectation fence, reason +
            // sign-off in the lane's FENCE-RECORD.md): the window widens 3400 -> 6200, measured on the
            // composed 145 tree — the chartered HUNG_STEP turn-end sweep at the function's head moves the
            // snapshot to offset 4848 and the drain to 5543; the pinned order (snapshot first, drain
            // second) is intact and the pinned lines are byte-unchanged.
            // BUILD 65 FREEZE RE-PIN Q1 (2026-11-23; gate-expectation fence, parent sign-off of record in
            // FREEZE-REPORT.md): the window widens 6200 -> 7000, measured on the merged 157 tree — build 65's
            // chartered head growth in appendNovaWithSteps moves the snapshot to offset 6026 and the drain to
            // 6721; the pinned order (snapshot first, drain second) is intact and the pinned lines are
            // byte-verbatim in the shipped source. Assertions unchanged.
            // BUILD 68 (vc160) FREEZE RE-PIN (2026-11-24; gate-expectation fence, parent sign-off 10 in
            // ~/workspace/nova-67build/SIGN-OFFS.md, reassigned to this freeze's prep by the freeze-order
            // change): the window widens 7000 -> 8000, measured on the merged 160 tree — build 67's
            // chartered settle-path growth moves the drain line to offset 7447 (frozen 158: 6721, inside
            // the old window); the snapshot line stands before it, so the pinned order (snapshot first,
            // drain second) is intact and the pinned lines are byte-verbatim in the shipped source.
            // Assertions unchanged.
            val appendRegion = if (iAppend >= 0) chatSrc.substring(iAppend, minOf(iAppend + 8000, chatSrc.length)) else ""
            check("vc85 wiring: appendNovaWithSteps region located", appendRegion.isNotEmpty())
            // vc111 re-pin 2026-11-20: E3 owner-keyed snapshot/drain — both take (ctx.turnId) in the shipped append (NovaChat.kt:4619 snapshot / :4630 drain, order intact).
            val iSnap = appendRegion.indexOf("val episodes = NovaSteps.snapshotEpisodes(ctx.turnId)")
            val iDrain = appendRegion.indexOf("NovaSteps.drainSettledEpisodes(ctx.turnId)")
            check(
                "vc85 wiring: the settle drains AFTER the record is snapshotted (snapshot first, drain second, same breath)",
                iSnap >= 0 && iDrain > iSnap
            )
            val stepsSrc = src("NovaSteps.kt")
            check(
                "vc85 wiring: the drain lives in the model (NovaSteps.drainSettledEpisodes), sparing wire-owned steps",
                stepsSrc.contains("fun drainSettledEpisodes()") &&
                    stepsSrc.contains("!(e is Step && e.id in remoteStepIds)")
            )
            val mainSrc = src("NovaMainActivity.kt")
            check(
                // RE-PIN (2026-11-22) - OWNER RIDER 2 (2026-11-22, owner's order 2026-11-22 04:20-04:24 EST at the tab build freeze, pointing at the 2026-11-21 18:41 preview - 'This what I want'; gate-expectation fence satisfied by his named order here): the settled
                // message renders NO episodes at all; the
                // record stands on the message as data only.
                "vc85 wiring (RIDER 2 form, 2026-11-22): her settled message renders NO episodes - NovaMainActivity contains no NovaStepsView.episodesView( call, and the live position builds the working line (buildWorkingLine())",
                !mainSrc.contains("NovaStepsView.episodesView(") && mainSrc.contains("buildWorkingLine()")
            )
        }

        if (failures > 0) {
            println("VC85 SETTLE FIXTURES: $failures FAILURE(S)")
            kotlin.system.exitProcess(1)
        }
        println("VC85 SETTLE FIXTURES: ALL PASS")
    }
}
