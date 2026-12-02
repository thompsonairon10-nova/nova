package com.nova.agent

import java.io.File

/**
 * vc88 Change 22 fixture — owner report 2026-11-18 15:11 EST:
 * "When its thinking it won't let me click the stop button to
 * stop it." Same family as Changes 19/20 in the fence.
 *
 * The shipped defect, precisely: the composer seam already
 * returned "stop" while busy and the button already called
 * NovaChat.requestStop() — but the flag was only SEEN when a
 * brain call returned. The streaming legs polled the sink per
 * SSE LINE (a long thinking phase can send no lines for a
 * long stretch), and the sync leg had no stop check at all
 * during the call. The fix polls a stop predicate BETWEEN
 * reads in both HTTP helpers, disconnects on stop, and
 * surfaces error "stopped" on every leg — terminal in the
 * sync fallback chain.
 *
 * Pinned here:
 *  (a) BEHAVIOUR of the pure composer seam (host-evaluated):
 *      busy + empty field (the thinking case) -> "stop", and
 *      the rest of its truth table unchanged — Change 22 did
 *      NOT touch composerAction;
 *  (b) SOURCE pins: the send button's stop-mode handler calls
 *      requestStop; both HTTP helpers poll the predicate
 *      between reads (streaming: before readLine; sync:
 *      before each chunk read) and disconnect on stop; every
 *      streaming leg passes the sink predicate and re-checks
 *      the sink after the helper returns (the before-any-line
 *      stop); every sync provider leg maps the stopped code
 *      to error "stopped"; the sync dispatch returns a
 *      stopped reply BEFORE any fallback-chain step; NovaChat
 *      passes the sink-mirroring predicate (stopRequested +
 *      generation seal) into both its sync legs; both turn-
 *      loop stop branches fold the thinking episode, append
 *      the Stopped note and return before any tool execution.
 *
 * Usage: Vc88StopFixture <tempdir> <lane-root>
 */
object Vc88StopFixture {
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
        val tree = File(args[1])
        fun src(rel: String) = File(tree, rel).readText()

        // ---------- (a) the composer seam, host-evaluated ----------
        check(
            "vc88 stop: composerAction while BUSY with an empty field (the thinking case) is \"stop\"",
            NovaChat.composerAction(busy = true, hasText = false, hasAttachment = false, voiceActive = false) == "stop"
        )
        check(
            "vc88 stop: composerAction's truth table is otherwise unchanged (typing or an attachment is Send even while busy; idle+empty is the mic; a voice note holds its slot)",
            NovaChat.composerAction(busy = true, hasText = true, hasAttachment = false, voiceActive = false) == "send" &&
                NovaChat.composerAction(busy = true, hasText = false, hasAttachment = true, voiceActive = false) == "send" &&
                NovaChat.composerAction(busy = false, hasText = true, hasAttachment = false, voiceActive = false) == "send" &&
                NovaChat.composerAction(busy = false, hasText = false, hasAttachment = false, voiceActive = false) == "mic" &&
                NovaChat.composerAction(busy = true, hasText = false, hasAttachment = false, voiceActive = true) == "voice"
        )

        val main = src("project/src/com/nova/agent/NovaMainActivity.kt")
        val chat = src("project/src/com/nova/agent/NovaChat.kt")
        val brains = src("project/src/com/nova/agent/NovaBrains.kt")

        // ---------- (b) the button + the flag ----------
        check(
            "vc88 stop: the composer's stop-mode handlers (send tap + IME send) call NovaChat.requestStop()",
            main.split("if (composerModeNow() == \"stop\") NovaChat.requestStop() else sendCurrent()").size - 1 == 2
        )
        val rsStart = chat.indexOf("fun requestStop()")
        // build-65 re-pin 2026-11-23 (parent sign-off, build 64's freeze debt):
        // 64's chartered STOP fan-out displaced the pinned string to offset 233
        // from the anchor; the window widens 120 -> 320. The pinned string
        // itself stands verbatim in the shipped source; the vc111 re-pin is
        // the precedent.
        val rsRegion = if (rsStart >= 0) chat.substring(rsStart, minOf(rsStart + 320, chat.length)) else ""
        check(
            "vc88 stop: requestStop sets the stopRequested flag the legs poll",
            rsRegion.contains("stopRequested = true")
        )

        // ---------- (b) the streaming helper: poll between reads ----------
        val hsStart = brains.indexOf("private fun httpPostStreaming(")
        val hsEnd = brains.indexOf("private fun buildOaWire", hsStart)
        val hs = if (hsStart >= 0 && hsEnd > hsStart) brains.substring(hsStart, hsEnd) else ""
        check(
            "vc88 stop: httpPostStreaming takes a stop predicate and polls it BETWEEN reads — the poll sits before readLine in the loop, and the loop's exit disconnects (finally)",
            hs.contains("stopRequested: (() -> Boolean)? = null") &&
                hs.contains("if (stopRequested?.invoke() == true) break") &&
                hs.indexOf("if (stopRequested?.invoke() == true) break") < hs.indexOf("reader.readLine()") &&
                hs.contains("conn.disconnect()")
        )

        // ---------- (b) the sync helper: poll between reads ----------
        // vc109: httpPost widened private -> internal (NovaImage calls it with a
        // longer read timeout); the stop-predicate behaviour pinned below is unchanged.
        val hpStart = brains.indexOf("internal fun httpPost(")
        val hpEnd = brains.indexOf("fun sendSync(", hpStart)
        val hp = if (hpStart >= 0 && hpEnd > hpStart) brains.substring(hpStart, hpEnd) else ""
        check(
            "vc88 stop: httpPost takes a stop predicate, polls it before the response read AND between chunk reads, and returns the stopped code on stop",
            hp.contains("stopRequested: (() -> Boolean)? = null") &&
                hp.split("if (stopRequested?.invoke() == true)").size - 1 == 2 &&
                hp.indexOf("if (stopRequested?.invoke() == true)", hp.indexOf("val reader")) < hp.indexOf("reader.read(buf)") &&
                hp.contains("return HTTP_STOPPED_CODE to \"\"") &&
                hp.contains("conn.disconnect()")
        )

        // ---------- (b) the streaming legs ----------
        check(
            // vc130 FREEZE RE-PIN (2026-11-21; fence §6g): the Anthropic streaming leg
            // was deleted with its provider — the streaming census is the TWO surviving
            // legs (OpenAI-shape / Google) at every stop census below.
            "vc88 stop: every streaming leg (OpenAI-shape / Google) passes the sink's stop predicate into the helper",
            brains.split("{ sink.isStopRequested() }").size - 1 == 2
        )
        check(
            "vc88 stop: every streaming leg re-checks the sink after the helper returns (a stop that landed before any line still maps to \"stopped\"), and each leg's stopped tail is intact",
            brains.split("if (sink.isStopRequested()) stopped = true").size - 1 == 2 &&
                brains.split("if (stopped) return BrainReply(\"\", emptyList(), \"stopped\")").size - 1 == 2
        )
        check(
            "vc88 stop: the per-line sink poll inside each streaming leg's onLine is retained (2 legs)",
            brains.split("if (sink.isStopRequested()) {").size - 1 == 2
        )

        // ---------- (b) the sync legs + the chain ----------
        check(
            "vc88 stop: every sync provider leg (OpenAI-shape / Google) maps the stopped code to error \"stopped\"",
            brains.split("if (code == HTTP_STOPPED_CODE) return BrainReply(\"\", emptyList(), \"stopped\")").size - 1 == 2
        )
        // vc101 gate-expectation correction, pre-freeze
        // (2026-11-19, vc101 charter — owner orders
        // 2026-11-19 15:29/15:39 EST, routing table of
        // record 15:44 EST): the chartered Nova router
        // gains its sync leg (sendRouterSync), which
        // threads the stop predicate exactly like every
        // other sync leg — the census grows by exactly
        // that one, 10 -> 11.
        check(
            // vc130 FREEZE RE-PIN (2026-11-21; fence §6g): the declaration census moves
            // 11 -> 12 — the Anthropic sync leg's declaration leaves with its provider
            // (-1) and vc130's router door + fallback leg thread the predicate exactly
            // like every other leg (+2).
            // nova1 re-pin (2026-11-21): the census moves 12 -> 11 — the deleted
            // sendRouterFallbackSync carried one stopRequested declaration; the walk
            // threads the predicate through sendRouterSync -> walkChain's attempt ->
            // sendRouterDoor, both still counted. The stop semantics are unchanged.
            // sixpick correction re-pin (2026-11-21): the census moves 11 -> 14 —
            // nova1's restoration (the owner's correction of record, 21:58 EST)
            // returns sendNova1Sync + sendNova1Door (+2) and the Gemini door adds
            // sendGeminiDoor (+1); each new leg was verified threading the
            // predicate into its send (sendOpenAiShape / sendGoogle). The stop
            // semantics are unchanged.
            // FREEZE-FIX RE-PIN D (parent sign-off, 2026-11-22; gate-expectation
            // fence — see FIX-REPORT.md): the census moves 14 -> 12 — the tab
            // build freeze removed nova1 entire by the owner's order
            // (2026-11-22 05:02 EST), and sendNova1Sync + sendNova1Door leave
            // with it (-2). The surviving set, enumerated from production:
            // sendRouterSync / sendGeminiDoor / sendRouterDoor / httpPost /
            // sendSync / sendSyncOn / sendSyncForRole / sendSyncForAnswering /
            // dispatchSync / sendOpenAiShape / sendGoogle / httpPostStreaming.
            // The stop semantics are unchanged.
            "vc88 stop: the stop predicate is threaded through the whole sync route (sendSync / sendSyncOn / sendSyncForRole / sendSyncForAnswering / dispatchSync / the two provider legs / both HTTP helpers / the router legs (sendRouterSync / sendRouterDoor) / the Gemini door leg — 12 declarations; the nova1 walk legs left with nova1, removed entire at the tab build freeze)",

            brains.split("stopRequested: (() -> Boolean)? = null").size - 1 == 12
        )
        val dsStart = brains.indexOf("private fun dispatchSync(")
        val dsEnd = brains.indexOf("private fun sendOpenAiShape(", dsStart)
        val ds = if (dsStart >= 0 && dsEnd > dsStart) brains.substring(dsStart, dsEnd) else ""
        check(
            "vc88 stop: a stopped sync call is TERMINAL in dispatchSync — the \"stopped\" return sits before the success handling and before any chain-step journal, so the fallback chain never walks on a stop",
            ds.contains("if (r.error == \"stopped\")") &&
                ds.indexOf("if (r.error == \"stopped\")") < ds.indexOf("if (r.error == null)") &&
                ds.indexOf("if (r.error == \"stopped\")") < ds.indexOf("journalChainStep")
        )

        // ---------- (b) NovaChat passes the predicate ----------
        // vc111 re-pin 2026-11-20: the seal moved onto the turn context — the one predicate ships as the expression ctx.stopRequested || ctx.stale() at the same 3 legs (NovaChat.kt:695 sink / :731 sync / :761 answering; lambda-braced at the two sync legs, a = body at the sink).
        check(
            "vc88 stop: NovaChat's stop predicate (ctx.stopRequested + the ctx stale seal) is the ONE expression behind the sink, the sync leg and the answering leg (3 sites)",
            chat.split("ctx.stopRequested || ctx.stale()").size - 1 == 3 &&
                chat.contains("NovaBrains.sendSyncForRole(") &&
                chat.contains("NovaBrains.sendSyncForAnswering(")
        )

        // ---------- (b) the turn loop's stop branches ----------
        val loopStart = chat.indexOf("while (rounds < 8)")
        val loopEnd = chat.indexOf("if (setOnLocal(false)) pendingSwitchBack = true", loopStart)
        val loop = if (loopStart >= 0 && loopEnd > loopStart) chat.substring(loopStart, loopEnd) else ""
        val stoppedNote = "Stopped — I halted that turn where it stood. Nothing further was sent or run."
        // vc111 re-pin 2026-11-20: the note is no longer inlined at the branches — stoppedLine(lastTool) produces it (NovaChat.kt:3541) and each stop branch appends through it once, so the halt sentence ships exactly once, inside the seam.
        check(
            "vc88 stop: the Stopped note is produced in ONE place — stoppedLine(lastTool) holds the halt sentence exactly once and the branches append through it, never inline",
            chat.split("private fun stoppedLine(lastTool: String?)").size - 1 == 1 && chat.split(stoppedNote).size - 1 == 1
        )
        // vc111 re-pin 2026-11-20: the loop's stop branches read the context flag and append the stoppedLine seam with the stopped settle (shipped NovaChat.kt:3937-3949 pre-round / :4035-4046 error branch).
        val preCheck = loop.indexOf("if (ctx.stopRequested) {")
        val preFold = if (preCheck >= 0) loop.indexOf("NovaSteps.foldThinking()", preCheck) else -1
        val preAppend = if (preCheck >= 0) loop.indexOf("appendNovaWithSteps(ctx, stoppedLine(null), stopped = true)", preCheck) else -1
        val preReturn = if (preAppend >= 0) loop.indexOf("return", preAppend) else -1
        check(
            "vc88 stop: the pre-round stop branch folds the thinking episode, appends the Stopped note and returns (in that order)",
            preCheck >= 0 && preFold > preCheck && preAppend > preFold && preReturn > preAppend
        )
        val errCheck = loop.indexOf("if (reply.error == \"stopped\" || ctx.stopRequested) {")
        val errFold = if (errCheck >= 0) loop.indexOf("NovaSteps.foldThinking()", errCheck) else -1
        val errAppend = if (errCheck >= 0) loop.indexOf("appendNovaWithSteps(ctx, stoppedLine(null), stopped = true)", errCheck) else -1
        val errReturn = if (errAppend >= 0) loop.indexOf("return", errAppend) else -1
        check(
            // vc88 gate-expectation correction, pre-freeze
            // (Change 31, owner pick 2026-11-18 16:02 EST from
            // the fold/fade preview — 'Fade no summary' —
            // superseding the 13:34 fold-and-stay order for
            // the thinking box; steps never fade, unchanged):
            // NAME-ONLY correction — the assertion below is
            // untouched (the model fold still fires in this
            // branch); only its trailing claim changed: a
            // mid-thinking stop no longer leaves a folded
            // Thinking line, the episode fades and only the
            // note remains in the thread.
            "vc88 stop: the error==\"stopped\" branch folds the thinking episode, appends the Stopped note and returns (in that order) — a mid-thinking stop leaves the note only (the thinking episode fades, Change 31)",
            errCheck >= 0 && errFold > errCheck && errAppend > errFold && errReturn > errAppend
        )
        // vc111 re-pin 2026-11-20: this ordering pin rides the re-pinned stoppedLine appends above (preAppend / errAppend) — no needle of its own changed.
        check(
            "vc88 stop: both stop branches return BEFORE any tool execution and before the fallback path — the stopped appends sit ahead of the tool loop and of fallbackPath in the round flow",
            preAppend >= 0 && errAppend >= 0 &&
                errAppend < loop.indexOf("fallbackPath(") &&
                errAppend < chat.indexOf("for (c in calls)", loopStart) - loopStart
        )

        if (failures > 0) {
            println("VC88-STOP: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC88-STOP: ALL PASS")
    }
}
