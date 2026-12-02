package com.nova.agent

import java.io.File
import org.json.JSONObject

/**
 * ThinkingFixture — host proof for vc62 J4 (owner device
 * report 2026-11-16 17:24 EST: the thinking dropdown expands
 * EMPTY; investigation work/track-J4.md, RC-T1..T4 + RC-S4).
 *
 * Behavioural half: the pure render-state seam the renderer
 * itself uses (NovaStepsView.thinkingRenderState) — an open,
 * live episode with text renders its BODY at the default
 * (no toggle); a header tap flips it to HEADER_ONLY.
 * vc75 GATE-EXPECTATION CORRECTION (pre-freeze; owner order
 * 2026-11-18 07:48 EST — thinking FOLDS AND STAYS): the old
 * pins "a folded episode renders NONE" and "settled thinking
 * renders NONE" are superseded. The seam's table no longer
 * turns on `live`: a folded episode with text renders BODY
 * when expanded and FOLDED when not, settled thinking
 * renders exactly as live thinking does, and only text-less
 * folded thinking renders NONE.
 *
 * vc105 GATE CORRECTIONS G5+G6, pre-freeze (sign-off of
 * record: the owner's 2026-11-19 19:00–19:10 EST
 * amendment, final word "That's it", + the vc105
 * charter): the FOLDED-at-rest pins below are RE-SCOPED
 * to the RECORD state — the thinkingRenderState seam is
 * unchanged and FOLDED remains its finished-episode
 * decision, but under the amended form that decision is
 * what a REOPENED record renders; at rest a settled
 * block renders CLEAN (header only) through
 * NovaSteps.blockMode, with companion CLEAN/RECORD pins
 * beside the re-scoped pins. Every "steps never fade"
 * statement in this fixture is corrected (G6): steps
 * now fade per-step at settle; the record's DATA
 * persists whole behind the header — no data pin is
 * weakened.
 *
 * vc88 gate-expectation correction, pre-freeze (Change 31,
 * owner pick 2026-11-18 16:02 EST from the fold/fade
 * preview — 'Fade no summary' — superseding the 13:34
 * fold-and-stay order for the thinking box; steps never
 * fade, unchanged at vc88 — superseded at vc105, see
 * the G5/G6 note above): the vc75/Change 1 pins below that read
 * a finished episode as BODY/FOLDED and settled thinking
 * as rendering at all are RE-PINNED to the fade form —
 * `live` is load-bearing again: a thinking episode renders
 * ONLY as the live feed's open episode (BODY/HEADER_ONLY,
 * byte-equivalent to Change 1); every finished episode and
 * every settled message's episode renders NONE. The live
 * pins, the wiring pins and the steps pins stand.
 *
 * Source-shape half: the shipped defects were WIRING bugs
 * invisible to behaviour fixtures (a toggle lambda discarded
 * at the call, a text channel that did not exist), so the
 * wiring itself is pinned here in the house style: the real
 * onToggle forwarded with the episode id, the thinking-text
 * render channel invoked from thought() and wired in the
 * face, the local brain's status feed, the unconditional
 * result drain, and the J1 bound evidence RC-S4 closes on.
 *
 * Usage: ThinkingFixture <tempdir> <lane-root>
 */
object ThinkingFixture {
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
        val root = File(args[1])
        fun src(name: String): String =
            File(root, "project/src/com/nova/agent/$name").readText()

        // ---------- behaviour: the render-state seam ----------
        check(
            "vc62 J4 RC-T2: open + live + text renders BODY at the default (no toggle)",
            NovaStepsView.thinkingRenderState(live = true, open = true, hasText = true, expanded = true) == "BODY"
        )
        check(
            "vc62 J4 RC-T2: toggled closed renders HEADER_ONLY (the tap does something)",
            NovaStepsView.thinkingRenderState(live = true, open = true, hasText = true, expanded = false) == "HEADER_ONLY"
        )
        check(
            "vc62 J4 RC-T2: open + live with no words yet renders HEADER_ONLY (no empty body claimed)",
            NovaStepsView.thinkingRenderState(live = true, open = true, hasText = false, expanded = true) == "HEADER_ONLY"
        )
        check(
            // vc88 gate-expectation correction, pre-freeze
            // (Change 31, owner pick 2026-11-18 16:02 EST from
            // the fold/fade preview — 'Fade no summary' —
            // superseding the 13:34 fold-and-stay order for
            // the thinking box; steps never fade, unchanged at vc88 — superseded at vc105, steps fade, G6):
            // was vc75's "a folded episode with text renders
            // BODY when expanded (folds and stays)" — a
            // finished episode now renders NONE even expanded,
            // even in the live feed: at episode end it is gone.
            // vc90 gate-expectation correction, pre-freeze
            // (Change 10 CORRECTION, owner 2026-11-18 21:52
            // EST — "The thinking fades to just thinking
            // tab" — superseding Change 31's fade-entirely
            // for the thinking box): a finished episode with
            // text folds to the slim tab (FOLDED), or shows
            // its body (BODY) when tapped open.
            "vc90 Change 10 correction RC-T2 (vc105 G5 re-scope: the FOLDED/BODY decision is the RECORD-state rendering — at rest the settled block is CLEAN): a finished episode with text renders FOLDED, or BODY when tapped open",
            NovaStepsView.thinkingRenderState(live = true, open = false, hasText = true, expanded = true) == "BODY" &&
                NovaStepsView.thinkingRenderState(live = true, open = false, hasText = true, expanded = false) == "FOLDED"
        )
        check(
            // Same Change 31 correction: was vc75's "settled
            // thinking renders BODY like live (the table
            // ignores live)" — `live` is load-bearing again:
            // settled thinking renders NONE whatever the
            // record says, even a stale open=true.
            // vc90 correction (as above): the settled
            // stale-open leg still renders NONE (a settled
            // record never shows a live box); the settled
            // finished leg follows the tab table — BODY
            // when its tab is tapped open.
            "vc90 Change 10 correction RC-T2: settled thinking — a stale open record renders NONE; a finished episode tapped open renders BODY",
            NovaStepsView.thinkingRenderState(live = false, open = true, hasText = true, expanded = true) == "NONE" &&
                NovaStepsView.thinkingRenderState(live = false, open = false, hasText = true, expanded = true) == "BODY"
        )
        // vc88 Change 31: the rest of the fade table.
        check(
            "vc88 Change 31 RC-T2: finished with no text renders NONE, expanded or not (unchanged leg — every era's table agrees)",
            NovaStepsView.thinkingRenderState(live = true, open = false, hasText = false, expanded = true) == "NONE" &&
                NovaStepsView.thinkingRenderState(live = true, open = false, hasText = false, expanded = false) == "NONE"
        )
        check(
            // vc90 correction (as above): a settled message
            // DOES carry the finished episodes' tabs — that
            // is the tab staying in the thread.
            "vc90 Change 10 correction RC-T2 (vc105 G5 re-scope: RECORD-state rows): settled rows — finished with text is BODY tapped / FOLDED untoggled in RECORD; stale-open and text-less are NONE",
            NovaStepsView.thinkingRenderState(live = false, open = false, hasText = true, expanded = true) == "BODY" &&
                NovaStepsView.thinkingRenderState(live = false, open = false, hasText = true, expanded = false) == "FOLDED" &&
                NovaStepsView.thinkingRenderState(live = false, open = true, hasText = true, expanded = false) == "NONE" &&
                NovaStepsView.thinkingRenderState(live = false, open = false, hasText = false, expanded = true) == "NONE"
        )
        check(
            "vc88 Change 31 / vc90 correction: the LIVE-BOX gate itself — thinkingEpisodeRenders is live && open (finished episodes render via the FOLDED leg, not this gate)",
            NovaStepsView.thinkingEpisodeRenders(live = true, open = true) &&
                !NovaStepsView.thinkingEpisodeRenders(live = true, open = false) &&
                !NovaStepsView.thinkingEpisodeRenders(live = false, open = true) &&
                !NovaStepsView.thinkingEpisodeRenders(live = false, open = false)
        )
        // The episode-level form the renderer calls: membership
        // in the toggle set = flipped from the live default.
        val ep = JSONObject().put("kind", "thinking").put("id", "th-1").put("open", true).put("text", "weighing the next tool")
        check(
            "vc62 J4 RC-T1: episode form — empty toggle set keeps the live default (BODY)",
            NovaStepsView.thinkingRenderState(ep, live = true, expandedKeys = emptySet()) == "BODY"
        )
        check(
            "vc62 J4 RC-T1: episode form — the tapped episode flips to HEADER_ONLY, others stay BODY",
            NovaStepsView.thinkingRenderState(ep, live = true, expandedKeys = setOf("th-1")) == "HEADER_ONLY" &&
                NovaStepsView.thinkingRenderState(ep, live = true, expandedKeys = setOf("th-other")) == "BODY"
        )
        val epClosed = JSONObject().put("kind", "thinking").put("id", "th-1").put("open", false).put("text", "weighing the next tool")
        check(
            // vc88 gate-expectation correction, pre-freeze
            // (Change 31, owner pick 2026-11-18 16:02 EST from
            // the fold/fade preview — 'Fade no summary' —
            // superseding the 13:34 fold-and-stay order for
            // the thinking box; steps never fade, unchanged at vc88 — superseded at vc105, steps fade, G6):
            // was the Change 1 pin "folded with text renders
            // FOLDED until tapped (then BODY), live and settled
            // alike" — a finished episode now renders NONE in
            // every feed, toggled or not: there is no line left
            // to tap. The text-less NONE leg stands from every
            // era's table.
            // vc90 gate-expectation correction, pre-freeze
            // (Change 10 CORRECTION, as above): the episode
            // form follows the same tab table — untoggled a
            // finished episode is its FOLDED tab in both
            // feeds; toggled (tapped) it reopens to BODY.
            "vc90 Change 10 correction RC-T1 (vc105 G5 re-scope: the settled leg is the RECORD-state decision): episode form — a finished episode renders FOLDED, or BODY when its tab is tapped, live and settled alike; text-less finished renders NONE",
            NovaStepsView.thinkingRenderState(epClosed, live = true, expandedKeys = emptySet()) == "FOLDED" &&
                NovaStepsView.thinkingRenderState(epClosed, live = true, expandedKeys = setOf("th-1")) == "BODY" &&
                NovaStepsView.thinkingRenderState(epClosed, live = false, expandedKeys = emptySet()) == "FOLDED" &&
                NovaStepsView.thinkingRenderState(epClosed, live = false, expandedKeys = setOf("th-1")) == "BODY" &&
                NovaStepsView.thinkingRenderState(
                    JSONObject().put("kind", "thinking").put("id", "th-2").put("open", false).put("text", ""),
                    live = false, expandedKeys = emptySet()
                ) == "NONE"
        )

        // ---------- vc88: the per-episode seams ----------
        // thinkingBoxState is the per-episode table with THIS
        // episode's open flag in the open role; vc88 Change 31
        // (recorded reason as above) deletes its finished legs
        // — finished is NONE with or without words, expanded
        // or not; the FOLDED state no longer exists.
        // thinkingEpisodeExpanded stays vc88's per-episode
        // toggle resolution for the OPEN episode (default
        // expanded, toggle shuts it); a finished episode's
        // value is never read for a view under the fade.
        // (Positional calls throughout.)
        check(
            // vc105 G5 companion pin (correction recorded in
            // the header): the RESTING render of a settled
            // block is CLEAN — header only, no thinking view,
            // no step rows — and the FOLDED decisions above
            // are reached only by reopening (RECORD).
            "vc105 G5 companion: a settled block at rest renders CLEAN through blockMode (header only), and RECORD when reopened — the FOLDED pins above are the RECORD-state decisions",
            NovaSteps.blockMode(live = false, settled = true, recordOpen = false, runSettledTs = 1000L, thinkingGoneAt = 2000L, nowMs = 5000L) == "CLEAN" &&
                NovaSteps.blockMode(live = false, settled = true, recordOpen = true, runSettledTs = 1000L, thinkingGoneAt = 2000L, nowMs = 5000L) == "RECORD"
        )
        check("vc88: thinkingBoxState — open + text + expanded renders BODY", NovaStepsView.thinkingBoxState(true, true, true) == "BODY")
        check("vc88: thinkingBoxState — open + text + shut renders HEADER_ONLY", NovaStepsView.thinkingBoxState(true, true, false) == "HEADER_ONLY")
        check("vc88: thinkingBoxState — open with no text yet renders HEADER_ONLY", NovaStepsView.thinkingBoxState(true, false, true) == "HEADER_ONLY")
        check(
            // vc90 gate-expectation correction, pre-freeze
            // (Change 10 CORRECTION, as above): the FOLDED
            // state is back — it is the slim tab.
            "vc90 Change 10 correction: thinkingBoxState — finished with text is BODY tapped / FOLDED at rest; finished without text is NONE",
            NovaStepsView.thinkingBoxState(false, true, true) == "BODY" &&
                NovaStepsView.thinkingBoxState(false, true, false) == "FOLDED" &&
                NovaStepsView.thinkingBoxState(false, false, true) == "NONE" &&
                NovaStepsView.thinkingBoxState(false, false, false) == "NONE"
        )
        check(
            "vc88: thinkingEpisodeExpanded — an open episode defaults expanded, a toggle shuts it",
            NovaStepsView.thinkingEpisodeExpanded(true, false) && !NovaStepsView.thinkingEpisodeExpanded(true, true)
        )
        check(
            "vc88 / vc90 correction: thinkingEpisodeExpanded — the finished leg's resolution is the tab's reopen state (toggled = open), read by the FOLDED/BODY legs",
            !NovaStepsView.thinkingEpisodeExpanded(false, false) && NovaStepsView.thinkingEpisodeExpanded(false, true)
        )

        // ---------- source shape: NovaStepsView wiring (RC-T1) ----------
        val stepBox = src("NovaStepsView.kt")
        val iEv = stepBox.indexOf("fun episodesView")
        val iThink = stepBox.indexOf("fun thinkingOpen", iEv)
        val evRegion = if (iEv >= 0 && iThink > iEv) stepBox.substring(iEv, iThink) else ""
        check("vc62 J4 RC-T1: episodesView region located", evRegion.isNotEmpty())
        check(
            // vc132 GATE CORRECTION, pre-freeze (parent's named
            // sign-off 2026-11-21, rules-yield-to-right; the
            // owner's display rules 2026-11-20 20:44–20:46 EST
            // REMOVED the Thinking display entire in this
            // build): the pin asserted episodesView reads the
            // toggle set through the thinkingRenderState seam
            // — that seam's renderer legs are removed with the
            // display. Re-pinned to the removal's own shape:
            // no thinkingRenderState call stands in
            // episodesView (the pure helpers stand, uncalled
            // by the renderer).
            "vc62 J4 RC-T1 (vc132 correction): episodesView reads NO toggle set for thinking — the thinkingRenderState renderer legs are removed with the Thinking display",
            !evRegion.contains("thinkingRenderState(e, live, expandedKeys)")
        )
        check(
            // vc132 GATE CORRECTION, pre-freeze (same sign-off
            // and reason as the pin above): the thinking legs
            // that forwarded the real onToggle are removed
            // with the display; the step legs' own toggles
            // (onToggleDropdown / onToggleRecord) stand.
            "vc62 J4 RC-T1 (vc132 correction): episodesView forwards NO thinking onToggle — the thinking branch is Unit",
            !evRegion.contains("onToggle(id)")
        )
        check(
            "vc62 J4 RC-T1: no empty lambda remains at the thinking call (the shipped dead wiring)",
            !stepBox.contains("thinkingOpen(act, e, live = true) { }")
        )
        check(
            "vc62 J4 RC-T1: the chevron reflects state — a collapsed form exists beside the expanded one",
            stepBox.contains("ic_line_chevron_right") && stepBox.contains("ic_line_chevron_down")
        )

        // ---------- source shape: the text paint channel (RC-T3) ----------
        val stepsSrc = src("NovaSteps.kt")
        val iThought = stepsSrc.indexOf("fun thought(")
        val iStatus = stepsSrc.indexOf("\n    fun ", iThought + 10) // UI THINK-FIX: thoughtStatus is REMOVED — the region ends at the next top-level fun
        val thoughtRegion = if (iThought >= 0 && iStatus > iThought) stepsSrc.substring(iThought, iStatus) else ""
        check("vc62 J4 RC-T3: thought() region located", thoughtRegion.isNotEmpty())
        check(
            "vc62 J4 RC-T3: thought() invokes the thinking-text render channel (not only the coalesced live channel)",
            thoughtRegion.contains("fireThinkingText()") && stepsSrc.contains("onThinkingTextChanged")
        )
        val act = src("NovaMainActivity.kt")
        check(
            // vc132 GATE CORRECTION, pre-freeze (parent's named
            // sign-off 2026-11-21, rules-yield-to-right; the
            // owner's display rules 2026-11-20 20:44–20:46 EST
            // REMOVED the Thinking display entire in this
            // build): the pin asserted the face wires the
            // thinking-text channel to the throttled render —
            // the wiring is unwired with the display (the
            // channel is set to null in buildFace; the
            // throttled renderer definition stands, uncalled).
            "vc62 J4 RC-T3 (vc132 correction): the face UNWIRES the text channel — onThinkingTextChanged is set to null in buildFace",
            act.contains("NovaSteps.onThinkingTextChanged = null") &&
                act.contains("private fun renderThinkingTextThrottled()")
        )
        check(
            "vc62 J4 RC-T3: the throttle is leading-edge (~120 ms) with a trailing paint while the episode is open",
            act.contains("elapsed >= 120") && act.contains("thinkingTrailing") &&
                act.contains("NovaSteps.isThinkingPhase()")
        )

        // ---------- source shape: the local brain feed (RC-T4) ----------
        val fallback = src("NovaFallback.kt")
        val iEngine = fallback.indexOf("fun engineAnswer")
        val engineRegion = if (iEngine >= 0) fallback.substring(iEngine, minOf(iEngine + 4000, fallback.length)) else ""
        check("vc62 J4 RC-T4: engineAnswer region located", engineRegion.isNotEmpty())
        // UI THINK-FIX (owner correction 2026-11-16 20:41 EST,
        // striking the model-name-in-thinking display): the two
        // vc62 J4 RC-T4 checks that pinned the thoughtStatus
        // STATUS feed are REWRITTEN to assert its ABSENCE. The
        // local engine has no reasoning channel; the feed put a
        // brain label + model name where her thinking belongs —
        // the exact defect the owner struck. Gate-expectation
        // correction, pre-freeze; sign-off: the owner's 20:41
        // order. Recorded in FENCE-RECORD-UI.md.
        check(
            "UI THINK-FIX RC-T4: engineAnswer feeds the Thinking box NOTHING — no thoughtStatus call, no 'working on-device' status line in the poll loop",
            !engineRegion.contains("thoughtStatus") && !engineRegion.contains("working on-device") &&
                !engineRegion.contains("NovaSteps.thought")
        )
        check(
            "UI THINK-FIX RC-T4: the thoughtStatus supplier is REMOVED from NovaSteps (not merely uncalled) — thought() is the only writer of a Thinking episode's text",
            !stepsSrc.contains("fun thoughtStatus")
        )

        // ---------- source shape: steps drain + latch (RC-S1/S3) ----------
        val chat = src("NovaChat.kt")
        val iSurf = chat.indexOf("fun surfaceResult")
        val iSurfEnd = chat.indexOf("fun openDesignInChat", iSurf)
        val surfRegion = if (iSurf >= 0 && iSurfEnd > iSurf) chat.substring(iSurf, iSurfEnd) else ""
        check("vc62 J4 RC-S1: surfaceResult region located", surfRegion.isNotEmpty())
        check(
            "vc62 J4 RC-S1: the result drain is unconditional on content (no busy-latch gate on the drain path)",
            surfRegion.contains("NovaSteps.collectRemoteForResult()") && !surfRegion.contains("if (NovaSteps.remoteActive)")
        )
        check(
            "vc62 J4 RC-S3: result-bundled steps are ingested through the emitRemote-equivalent seam",
            surfRegion.contains("NovaSteps.ingestResultSteps(")
        )
        check(
            "vc62 J4 RC-S3: the per-job frame journal line is written at result time (frames / frozen / latch)",
            surfRegion.contains("\"result-steps\"") && surfRegion.contains("remoteFramesReceived")
        )
        val iOnStep = act.indexOf("override fun onStep")
        val onStepRegion = if (iOnStep >= 0) act.substring(iOnStep, minOf(iOnStep + 1800, act.length)) else ""
        check(
            // vc73 Amendment 12: the latch's writer was the link's
            // step handler (onStep) — REMOVED with the PC-remote
            // stack; no production code sets remoteActive anymore.
            // The drain-side RC-S1 checks above stand (the drain is
            // unconditional); this pin now asserts the absence.
            "vc62 J4 RC-S1 (vc73): the face latch has no writer left — onStep is gone from the activity and nothing sets remoteActive",
            onStepRegion.isEmpty() && !act.contains("remoteActive = true")
        )

        // ---------- RC-S4: the J1 bound, verified for steps ----------
        // J1 (track-J1J2.md) bounds the thread geometrically:
        // chatHost height = root − composerStackHeight(), re-
        // applied on every layout pass. On that bound the live
        // feed's last row CANNOT render under the dock at
        // rest-at-bottom (the viewport itself ends at the dock
        // top); a step landing while scrolled up grows the live
        // count, and renderChat's pill block shows the jump
        // pill exactly on growth-while-not-at-bottom; and the
        // files pill's own measured height is INSIDE the same
        // stack sum, so its visibility change re-bounds the
        // thread instead of under-measuring the tail.
        check(
            "vc62 J4 RC-S4 (V14 correction, L1): the thread bound is in the tree in its docked-shell form — the chat host is MATCH_PARENT inside the chat column's thread host (bounded by flow: header above, composer below), applyChatHostBound() re-asserts that bound, and composerStackHeight() still exists for its remaining consumer (the new-message pill)",
            act.contains("threadHost?.addView(chatHost, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))") &&
                act.contains("lp.height = ViewGroup.LayoutParams.MATCH_PARENT") &&
                act.contains("applyChatHostBound()") && act.contains("composerStackHeight()")
        )
        check(
            "vc62 J4 RC-S4: the jump pill surfaces on growth while scrolled up (a landed step is signposted)",
            act.contains("else if (grew)") && act.contains("liveCount > lastLiveCount")
        )
        val iStackFn = act.indexOf("private fun composerStackHeight()")
        val stackRegion = if (iStackFn >= 0) act.substring(iStackFn, minOf(iStackFn + 2400, act.length)) else ""
        check(
            "vc62 J4 RC-S4: the files pill's measured height is inside the stack sum (no under-measure on its visibility change)",
            stackRegion.contains("filesPillBar") && stackRegion.contains("filesPillBar.height")
        )

        // ---------- vc88 Change 31: the fade, source shape ----------
        // (Recorded reason for every pin in this section:
        // vc88 gate-expectation correction, pre-freeze
        // (Change 31, owner pick 2026-11-18 16:02 EST from the
        // fold/fade preview — 'Fade no summary' — superseding
        // the 13:34 fold-and-stay order for the thinking box;
        // steps never fade, unchanged at vc88 — superseded at vc105, steps fade, G6).)
        check(
            // vc90 gate-expectation correction, pre-freeze
            // (Change 10 CORRECTION, owner 2026-11-18 21:52
            // EST): the tab form restores a FOLDED branch in
            // episodesView — routed through thinkingOpen's own
            // folded render, NOT the deleted folded-line
            // builder (thinkingFoldedLine stays deleted,
            // pinned just below).
            // vc132 GATE CORRECTION, pre-freeze (parent's named
            // sign-off 2026-11-21, rules-yield-to-right; the
            // owner's display rules 2026-11-20 20:44–20:46 EST
            // REMOVED the Thinking display entire in this
            // build): the pin asserted a FOLDED branch in
            // episodesView — the folded tab was the Thinking
            // display's resting form, removed with it. The
            // pure FOLDED decisions above stand (the helpers
            // are uncalled by the renderer). Re-pinned to the
            // removal's own shape.
            "vc90 correction (vc132 correction): episodesView carries NO FOLDED tab routing — the thinking branch builds nothing — and still no folded-line builder call",
            !evRegion.contains("thinkingFoldedLine") && !evRegion.contains("\"FOLDED\"")
        )
        check(
            "vc88 Change 31: the folded-line builder is DELETED from NovaStepsView (no definition remains to resurrect the stay form)",
            !stepBox.contains("fun thinkingFoldedLine")
        )
        // vc91 gate correction, pre-freeze (2026-11-18, owner
        // LAW 22:23 EST — the steps + thinking form, exact
        // way): the Change 31 check that stood here ("the step
        // branch is untouched — steps gate on
        // stepRendersInThread and render stepRow") is EXCISED
        // with its surface: the vc91 law deletes the old row
        // renderer root-and-branch and steps now render inside
        // the Working dropdown. The gate's BEHAVIOUR (brain
        // exclusion, every other type renders) stands and is
        // pinned behaviourally in Vc91StepsLawFixture and
        // this fixture's halves above; the steps-never-fade
        // leg that stood in this sentence is superseded at
        // vc105 (G6) and re-pinned in Vc105FadeFixture
        // N2/N7; no source-shape pin replaces the deleted
        // call.
        // BUILD 64 GATE CORRECTION, pre-freeze (gate-expectation
        // fence; the parent's sign-off is recorded in
        // reports/63-snaga/FREEZE-REPORT.md, landing at this
        // freeze's battery registration): the vc88 Change 31
        // check that stood here ("no summary mechanism was built
        // in the fade's place — NovaStepsView names no summary
        // form for a finished episode") is RETIRED with its
        // premise. Build 63's chartered scope IS the summary
        // form (the owner's word 2026-11-23 + his approved
        // preview: a long thinking stream shows as a short
        // summary in bullets, ≤3, 4 at the hard cap, at the
        // render seam), and NovaStepsView now names the summary
        // builder (thinkingRecordView + thinkingSummarySoftCap /
        // thinkingSummaryHardCap) by design — the absence pin
        // fails on the shipped truth, as the build-63 battery
        // recorded. The summary form's behaviour is pinned in
        // ThinkBulletsFixture; no absence pin replaces the
        // retired check.

        if (failures == 0) {
            println("THINKING FIXTURE: ALL PASS")
        } else {
            println("THINKING FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
