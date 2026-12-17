package com.nova.agent

import java.io.File

/**
 * vc88 Change 26 fixture — owner order 2026-11-18 15:32 EST:
 * "Do not make it come in the chat in one block… her messages
 * should look like its typing and her steps should be the
 * same way."
 *
 * (a) PROGRESSIVE REVEAL SEAM, host-evaluated: NovaChat
 *     .revealPrefix — empty at the seam's floor (first word at
 *     elapsed <= 0), grows word by word at REVEAL_MS_PER_WORD
 *     (35 ms) per word, reaches the full text at its duration,
 *     is capped by REVEAL_MAX_MS (5 s) on long answers, is
 *     monotonic, is always a literal prefix of the text, and
 *     only ever ends on a word boundary.
 * (b) STREAMING SINK INTACT (source pins): requestBrainReply's
 *     sink still appends each delta to streamingText and fires
 *     onLiveReplyChanged per delta; renderChat still renders
 *     the streaming preview through NovaMark.
 * (c) REVEAL WIRING (source pins): appendNovaWithSteps arms
 *     the reveal only for a direct answer (reveal = true at
 *     the answer sites) that did not stream live
 *     (!turnDecidingStreamed); the settled message's id +
 *     stored text are recorded; messageView renders the
 *     target — and only the target — through
 *     revealDisplayText; the Handler ticker advances it and
 *     stops when it clears; a new turn, a chat switch and a
 *     stop each settle it (clearReveal at those doors); the
 *     canned Stopped notices and every non-turn landing
 *     (surfaceResult, the relay, notes) never arm a reveal.
 * (d) STEPS PER-ACTION (source-order pins): in
 *     NovaPhoneTools.runTool the emit precedes the leg; in
 *     NovaChat.executeTool's representative branches the emit
 *     precedes the executor call; NovaAutoRun's executeAction
 *     emits before invokeTool; NovaAttach's download emit
 *     precedes the engine start and its step settles on the
 *     engine's DONE; NovaWorkService's job emit precedes its
 *     sendUser turn; NovaSteps.emit / emitTool fire
 *     onLiveChanged synchronously at emission.
 * (e) GROWTH SIGNAL (source pins): renderChat computes its
 *     in-place growth length as the streaming length PLUS
 *     NovaChat.currentRevealLength(), so a revealing message
 *     follows the Change 19/20 anchoring like streamed text.
 *
 * Usage: Vc88StreamFixture <tempdir> <lane-root>
 */
object Vc88StreamFixture {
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
        val chatSrc = src("project/src/com/nova/agent/NovaChat.kt")
        val mainSrc = src("project/src/com/nova/agent/NovaMainActivity.kt")
        val stepsSrc = src("project/src/com/nova/agent/NovaSteps.kt")
        val phoneToolsSrc = src("project/src/com/nova/agent/NovaPhoneTools.kt")
        val autoRunSrc = src("project/src/com/nova/agent/NovaAutoRun.kt")
        val attachSrc = src("project/src/com/nova/agent/NovaAttach.kt")
        val workServiceSrc = src("project/src/com/nova/agent/NovaWorkService.java")
        val doorsSrc = src("project/src/com/nova/agent/NovaChatDoors.kt")

        // ---------- (a) the reveal seam, host-evaluated ----------
        check(
            "vc88 stream reveal: the pace constants are the named seam values (35 ms per word, 5 s cap)",
            NovaChat.REVEAL_MS_PER_WORD == 35L && NovaChat.REVEAL_MAX_MS == 5_000L
        )
        check(
            "vc88 stream reveal: duration is words x pace under the cap, and the cap binds a long answer",
            NovaChat.revealDurationMs("one two three") == 105L &&
                NovaChat.revealDurationMs((1..200).joinToString(" ") { "w$it" }) == 5_000L &&
                NovaChat.revealDurationMs("") == 0L
        )
        check(
            "vc88 stream reveal: empty text reveals as empty at any elapsed",
            NovaChat.revealPrefix("", 0L) == "" && NovaChat.revealPrefix("", 1_000L) == ""
        )
        check(
            "vc88 stream reveal: at elapsed <= 0 the visible prefix is the first word only",
            NovaChat.revealPrefix("Hello brave new world", 0L) == "Hello" &&
                NovaChat.revealPrefix("Hello brave new world", -50L) == "Hello"
        )
        val five = "One two three four five"
        check(
            "vc88 stream reveal: the prefix grows word by word at the pace (35 ms steps over a 175 ms reveal)",
            NovaChat.revealPrefix(five, 35L) == "One" &&
                NovaChat.revealPrefix(five, 70L) == "One two" &&
                NovaChat.revealPrefix(five, 105L) == "One two three" &&
                NovaChat.revealPrefix(five, 140L) == "One two three four" &&
                NovaChat.revealPrefix(five, 174L) == "One two three four"
        )
        check(
            "vc88 stream reveal: at and past the duration the full text stands",
            NovaChat.revealPrefix(five, 175L) == five &&
                NovaChat.revealPrefix(five, 60_000L) == five
        )
        check(
            "vc88 stream reveal: original whitespace rides inside the prefix (word ends, not re-joined words)",
            NovaChat.revealPrefix("a  b\nc", 70L) == "a  b"
        )
        val longText = (1..200).joinToString(" ") { "w$it" }
        check(
            "vc88 stream reveal: the cap makes a 200-word answer land in 5 s — half the cap shows half the words",
            NovaChat.revealPrefix(longText, 2_500L) == (1..100).joinToString(" ") { "w$it" } &&
                NovaChat.revealPrefix(longText, 5_000L) == longText
        )
        var monotonic = true
        var boundaries = true
        var prev = ""
        var elapsed = 0L
        val dur = NovaChat.revealDurationMs(longText)
        while (elapsed <= dur) {
            val p = NovaChat.revealPrefix(longText, elapsed)
            if (p.length < prev.length || !p.startsWith(prev)) monotonic = false
            if (!longText.startsWith(p)) boundaries = false
            if (p.length < longText.length && !longText[p.length].isWhitespace()) boundaries = false
            if (p.isNotEmpty() && p.last().isWhitespace()) boundaries = false
            prev = p
            elapsed += 37L
        }
        check(
            "vc88 stream reveal: the prefix is monotonic over the whole reveal (each step extends the last), and the duration itself lands on the full text",
            monotonic && NovaChat.revealPrefix(longText, dur) == longText
        )
        check(
            "vc88 stream reveal: every prefix is a literal prefix of the text and ends on a word boundary only",
            boundaries
        )
        check(
            "vc88 stream reveal: no reveal is active on a fresh state, and its current length is zero",
            !NovaChat.revealActive() && NovaChat.currentRevealLength() == 0
        )

        // ---------- (b) the streaming sink path intact ----------
        val iReq = chatSrc.indexOf("private fun requestBrainReply")
        val iAns = chatSrc.indexOf("private fun requestAnsweringReply")
        val reqRegion = if (iReq >= 0 && iAns > iReq) chatSrc.substring(iReq, iAns) else ""
        check("vc88 stream sink: requestBrainReply region located", reqRegion.isNotEmpty())
        // vc111 re-pin 2026-11-20: the sink state lives on the turn context — shipped ctx.streamingText (NovaChat.kt:669) and ctx.decidingStreamed (:674).
        check(
            "vc88 stream sink: onDelta appends the visible delta to ctx.streamingText and fires onLiveReplyChanged per delta (append before the fire)",
            reqRegion.contains("ctx.streamingText += visible") &&
                reqRegion.indexOf("ctx.streamingText += visible") < reqRegion.indexOf("onLiveReplyChanged?.invoke()", reqRegion.indexOf("ctx.streamingText += visible")) &&
                reqRegion.contains("ctx.decidingStreamed = true")
        )
        // vc111 re-pin 2026-11-20: the sink's clear is ctx-qualified too (shipped NovaChat.kt:639).
        check(
            "vc88 stream sink: a declined hook's partial preview is discarded, never stored (streaming state cleared before the sync leg)",
            reqRegion.contains("ctx.streamingText = \"\"") && reqRegion.contains("NovaBrains.sendSyncForRole(")
        )
        check(
            "vc88 stream sink: renderChat still renders the streaming preview through NovaMark over streamingText",
            mainSrc.contains("NovaMark.apply(NovaCodeDisplayPolicy.streamingText(NovaChat.streamingText))")
        )

        // ---------- (b2) the thinking stays — kept at settle ----------
        // OWNER REVERSAL (2026-11-22 17:49 EST: "Listen I want
        // the thinking box out loud"), superseding the removal
        // rider of 17:46 EST the same day: the thinking is
        // shown openly, and the fix is that it must not
        // disappear fast — a settled turn keeps its thinking
        // in the chat record, re-readable, never flashed away
        // at settle. The record was always persisted on the
        // message ("episodes"); what was missing was the
        // rendering. These legs pin the kept record end to end.
        val stepsViewSrc = src("project/src/com/nova/agent/NovaStepsView.kt")
        val synthEps = org.json.JSONArray()
            .put(org.json.JSONObject().put("kind", "thinking").put("id", "t1").put("text", "First I checked the bridge road."))
            .put(org.json.JSONObject().put("kind", "step").put("id", "s1").put("type", "tool"))
            .put(org.json.JSONObject().put("kind", "thinking").put("id", "t2").put("text", "The tile route failed, so I drove the screen."))
            .put(org.json.JSONObject().put("kind", "thinking").put("id", "t3").put("text", ""))
        check(
            "thinking kept: a settled turn's episode record reads back its whole narration, in order — thinking episodes only, steps and blanks skipped",
            NovaStepsView.thinkingTexts(synthEps) == listOf(
                "First I checked the bridge road.",
                "The tile route failed, so I drove the screen."
            )
        )
        // RE-PIN (parent sign-off SO-178-1 item 4, granted 2026-11-27 at the
        // vc178 bake): the owner's 2026-11-27 order ("take out the thinking
        // box from the chat messages") supersedes the OWNER REVERSAL of
        // 2026-11-22 17:49 EST this leg was written under — the thinking
        // record stands whole; the chat rendering is gone by his word.
        check(
            "thinking kept: the record stands while the chat rendering is gone — zero thinkingRecordView call sites in the activity, the live episode seam standing (owner, 2026-11-27)",
            !mainSrc.contains("NovaStepsView.thinkingRecordView(") &&
                mainSrc.contains("NovaChat.liveThinkingEpisodes")
        )
        check(
            "thinking kept: NO label on the thinking surface — no header, no caption, no announcement; regular text only (owner, 2026-11-22 18:07 EST)",
            stepsViewSrc.substringAfter("fun thinkingRecordView").substringBefore("fun episodesView")
                .let { !it.contains("doorHeaderView") && !it.contains("\"Thinking\"") }
        )
        check(
            "thinking kept: the thinking section never consults the fade machinery — no hold clock, no fade window retires it",
            stepsViewSrc.substringAfter("fun thinkingRecordView").substringBefore("return col")
                .let { !it.contains("fadePending") && !it.contains("STEP_FADE_HOLD") && !it.contains("blockSequence") }
        )
        check(
            "thinking kept: the thinking renders in REGULAR text — full-strength chat ink at body size, never muted or dimmed (owner styling word, 2026-11-22 18:03 EST)",
            stepsViewSrc.substringAfter("fun thinkingRecordView").substringBefore("fun episodesView")
                .let { it.contains("NovaTheme.chatInk()") && !it.contains("theme.muted") }
        )

        // ---------- (c) the reveal wiring ----------
        // vc111 re-pin 2026-11-20: the append takes its turn context first and the stopped settle last (shipped NovaChat.kt:4612); the reveal arm reads the context's decidingStreamed (:4657).
        // vc115 freeze re-pin 2026-11-21: vc115's chartered settle change adds the reviewEligible parameter last, and the reveal arm + the settled append carry the seam's shipText (the text that actually ships after the quiet-review pass). The pinned claims — the reveal gate's shape, the arm's condition, the post-append binding — are unchanged at the same strength.
        check(
            "vc88 stream wiring: appendNovaWithSteps takes the reveal gate and arms only a non-streamed direct answer",
            chatSrc.contains("private fun appendNovaWithSteps(ctx: NovaTurnContext, text: String, reveal: Boolean = false, stopped: Boolean = false, reviewEligible: Boolean = false)") &&
                chatSrc.contains("val armReveal = reveal && !ctx.decidingStreamed && shipText.isNotBlank()")
        )
        check(
            "vc88 stream wiring: the reveal records the settled message's id and its stored text after the append",
            chatSrc.contains("revealMessageId = settledMsg.optString(\"id\")") &&
                chatSrc.contains("revealText = settledMsg.optString(\"text\")") &&
                chatSrc.contains("val settledMsg = appendMessage(\"nova\", shipText,")
        )
        check(
            "vc88 stream wiring: exactly the nine direct-answer sites pass reveal = true (specialist, local, local-not-ready, cloud terminal, fallback label/unavailable x2/queued, router queued)",
            chatSrc.split("reveal = true").size - 1 == 9
        )
        // vc111 re-pin 2026-11-20: stopped notices ride the stoppedLine seam (see Vc88StopFixture) — every stopped settle (7 sites) appends through it with stopped = true, and no stoppedLine append carries a reveal gate.
        check(
            // vc130 FREEZE RE-PIN (2026-11-21; fence §6g): the site census grows
            // 7 -> 8 — vc130's router fallback leg settles a stop through the same
            // stoppedLine form (NovaChat's fallback stop settle).
            // nova1 re-pin (2026-11-21): the site census moves 8 -> 7 — the eighth
            // site was the routerFallback stop settle inside NovaChat's deleted
            // settings.routerFallback arm; a whole-chain failure now settles
            // through the same fallbackPath sites the census already counts.
            "vc88 stream wiring: the canned Stopped notices never reveal (every stopped settle — 7 sites — appends through stoppedLine with stopped = true and no reveal gate)",

            chatSrc.split("appendNovaWithSteps(ctx, stoppedLine(").size - 1 == 7 &&
                chatSrc.split("appendNovaWithSteps(ctx, stoppedLine(").size - 1 == chatSrc.split(", stopped = true)").size - 1 &&
                !chatSrc.lineSequence().any { it.contains("stoppedLine(") && it.contains("reveal") }
        )
        val iSurf = chatSrc.indexOf("fun surfaceResult(")
        val iSurfEnd = chatSrc.indexOf("fun openDesignInChat", iSurf)
        val surfRegion = if (iSurf >= 0 && iSurfEnd > iSurf) chatSrc.substring(iSurf, iSurfEnd) else ""
        val iRelay = chatSrc.indexOf("fun relayPendingNotifications()")
        // vc90 gate-expectation correction, pre-freeze
        // (Change 3a): the region's end anchor was
        // surfaceCallGreeting — the voice call's greeting,
        // deleted with the call entire. The anchor moves to
        // the next surviving function after the relay
        // (relayComposeAndPost); the pinned claim (the relay
        // carries no reveal) is unchanged and holds.
        val iRelayEnd = chatSrc.indexOf("private fun relayComposeAndPost", iRelay)
        val relayRegion = if (iRelay >= 0 && iRelayEnd > iRelay) chatSrc.substring(iRelay, iRelayEnd) else ""
        check(
            "vc88 stream wiring: non-turn landings never arm a reveal — surfaceResult and the notification relay carry no reveal at all",
            surfRegion.isNotEmpty() && !surfRegion.contains("reveal") &&
                relayRegion.isNotEmpty() && !relayRegion.contains("reveal")
        )
        // vc111 re-pin 2026-11-20: E4 holder move — the deciding-streamed reset lives on the turn context; the old global needle matched nothing and the pin passed vacuously.
        check(
            "vc88 stream wiring: a sync ANSWERING pass that stands as the answer un-marks the turn as streamed (its text reveals)",
            chatSrc.contains("answerText = aClean") &&
                chatSrc.indexOf("ctx.decidingStreamed = false", chatSrc.indexOf("answerText = aClean")) <
                chatSrc.indexOf("answerText = aClean") + 600
        )
        check(
            "vc88 stream wiring: messageView renders her body through revealDisplayText (target-only) into the same NovaMark branch (DEFECT-FIX FREEZE RE-PIN, pre-freeze 2026-11-22: defect 1's block-splitting computes herText through the split — the reveal target keeps the single-body path whole: blocks skipped while isRevealMsg, herText = revealDisplayText over the full stored text)",
            mainSrc.contains("val herFullText = NovaChat.displayTextFor(m.optString(\"text\")).first") &&
                mainSrc.contains("NovaChat.revealDisplayText(m.optString(\"id\"), herFullText)") &&
                // MESSAGE-COLOURS correction, pre-freeze (owner orders 2026-11-26 06:43–06:44 EST): the herBody call's ink argument is now herInk — the message-colours resolution whose standing default is the chatInk token passed into the seam; the pinned truth (her body built through the same NovaMark branch) is unchanged, only the literal's shape moved.
                mainSrc.contains("val herBody = selectableBody(herText, 16f, herInk, 1.5f, markedUp = true)")
        )
        check(
            "vc88 stream wiring: the ticker is a Handler Runnable that re-renders while a reveal is active, reposts itself, and is removed on destroy",
            mainSrc.contains("private val revealTick = object : Runnable") &&
                mainSrc.contains("revealHandler.postDelayed(this, REVEAL_TICK_MS)") &&
                mainSrc.contains("private fun startRevealTicker()") &&
                mainSrc.contains("if (NovaChat.revealActive()) startRevealTicker()") &&
                mainSrc.contains("revealHandler.removeCallbacksAndMessages(null)")
        )
        val iStop = chatSrc.indexOf("fun requestStop()")
        // vc111 re-pin 2026-11-20: window widened — requestStop's head grew by the visibleRunningTurn() prologue; clearReveal substance unchanged at offset 276.
        // build-65 re-pin 2026-11-23 (parent sign-off, build 64's freeze debt):
        // 64's chartered STOP fan-out displaced the pinned string to offset 444
        // from the anchor; the window widens 320 -> 640. The pinned string
        // itself stands verbatim in the shipped source; the vc111 re-pin is
        // the precedent.
        // vc179 re-pin 2026-11-27 (parent sign-off SO-179-2 item 1, granted at
        // the bake): build 87's Part 2 stop fan-out (the NovaAutoRun
        // stopAllUnsettled head) displaced clearReveal() to offset 1005 from
        // the anchor; the window widens 640 -> 1280. The pinned string and
        // its place as requestStop's last statement stand unchanged.
        val stopRegion = if (iStop >= 0) chatSrc.substring(iStop, minOf(iStop + 1280, chatSrc.length)) else ""
        val iSwitch = chatSrc.indexOf("fun switchChat(id: String)")
        val switchRegion = if (iSwitch >= 0) chatSrc.substring(iSwitch, minOf(iSwitch + 220, chatSrc.length)) else ""
        val iSend = chatSrc.indexOf("fun sendInternal(")
        // vc101 gate-expectation correction, pre-freeze
        // (2026-11-19, vc101 charter §3a — the CALL seat,
        // owner order 2026-11-19 15:35 EST): the chartered
        // CALL-seat wiring consumes the dictation marker at
        // sendUser's head, its block landing before the
        // clearReveal() call — clearReveal() now sits at
        // offset 523 from fun sendUser, past the old 320
        // window. The window widens to 640 (headroom
        // comparable to the original margin); the pin is
        // unchanged — clearReveal() must still be called
        // inside sendUser's opening region, not merely
        // anywhere in the file.
        val sendRegion = if (iSend >= 0) chatSrc.substring(iSend, minOf(iSend + 1536, chatSrc.length)) else ""
        // vc111 re-pin 2026-11-20: sendUser is a one-line delegate now — the reveal interrupt re-anchors on sendInternal, whose head carries clearReveal() (shipped NovaChat.kt:3145, offset 712 from the fun, so the window widens 640 -> 1024).
        // vc182 re-pin 2026-11-27 (parent sign-off SO-182-1, granted at
        // the bake): build 90's call-frame arm (the sight lane's
        // sendInternal head additions — the call-frame consumption
        // beside the call arm) displaced clearReveal() to offset 1255
        // from fun sendInternal; the window widens 1024 -> 1536. The
        // pinned string and its place at sendInternal's head stand
        // unchanged.
        check(
            "vc88 stream wiring: the interrupts settle the reveal instantly — stop, chat switch and a new turn (sendInternal, the send door's head) each call clearReveal",
            stopRegion.contains("clearReveal()") && switchRegion.contains("clearReveal()") &&
                sendRegion.contains("clearReveal()")
        )

        // ---------- (d) steps per-action ----------
        val iEmit = stepsSrc.indexOf("fun emit(type: String")
        // vc111 re-pin 2026-11-20: E3's owner-keyed Step line pushed emit's invoke to offset 405 from fun emit (the add sits at 385) — the window widens 400 -> 640, this fixture's own vc101 precedent.
        val emitRegion = if (iEmit >= 0) stepsSrc.substring(iEmit, minOf(iEmit + 640, stepsSrc.length)) else ""
        val iEmitTool = stepsSrc.indexOf("fun emitTool(")
        val emitToolRegion = if (iEmitTool >= 0) stepsSrc.substring(iEmitTool, minOf(iEmitTool + 600, stepsSrc.length)) else ""
        check(
            "vc88 stream steps: NovaSteps.emit adds the step live and fires onLiveChanged synchronously (add before the fire)",
            emitRegion.contains("live.add(s)") &&
                emitRegion.indexOf("live.add(s)") < emitRegion.indexOf("onLiveChanged?.invoke()")
        )
        check(
            "vc88 stream steps: NovaSteps.emitTool fires onLiveChanged synchronously the same way",
            emitToolRegion.contains("live.add(s)") &&
                emitToolRegion.indexOf("live.add(s)") < emitToolRegion.indexOf("onLiveChanged?.invoke()")
        )
        val iRunTool = phoneToolsSrc.indexOf("private fun runTool(")
        val runToolRegion = if (iRunTool >= 0) phoneToolsSrc.substring(iRunTool, minOf(iRunTool + 800, phoneToolsSrc.length)) else ""
        check(
            // vc105 gate-expectation correction, pre-freeze
            // (battery-1 disposition, W-dispositions): W1's
            // chartered doing= census added the forwarded
            // doing param at exactly this emit site
            // (NovaPhoneTools.runTool's helper door gained
            // doing alongside tell; sign-off of record =
            // owner 2026-11-19 19:10 EST "That's it" + the
            // vc105 charter, Track B §6). The pinned behaviour
            // is unchanged and asserted as strongly: the emit
            // — now carrying doing = doing — still precedes
            // leg() in the runTool body.
            "vc88 stream steps: NovaPhoneTools.runTool emits its step BEFORE the leg runs (emit precedes leg())",
            runToolRegion.contains("NovaSteps.emit(\"tool\", icon, title, detail, tell = tell, doing = doing)") &&
                runToolRegion.indexOf("NovaSteps.emit(\"tool\", icon, title, detail, tell = tell, doing = doing)") < runToolRegion.indexOf("leg()")
        )
        fun branch(regionStart: String, regionEnd: String): String {
            val s = chatSrc.indexOf(regionStart)
            val e = if (s >= 0) chatSrc.indexOf(regionEnd, s) else -1
            return if (s >= 0 && e > s) chatSrc.substring(s, e) else ""
        }
        val calendarBranch = branch("\"nova_calendar\" ->", "\"nova_tabs\" ->")
        val shelfBranch = branch("\"skill_shelf\" ->", "\"messenger\" ->")
        val messengerBranch = branch("\"messenger\" ->", "\"sms\" ->")
        check(
            // vc90 gate-expectation correction, pre-freeze
            // (Change 3b): the consult_self branch is deleted
            // from executeTool with the corpus — the pin
            // inverts to the branch's absence.
            "vc90 3b: NovaChat.executeTool has NO consult_self branch (removed with the corpus)",
            !chatSrc.contains("\"consult_self\" ->") &&
                !chatSrc.contains("consultSelf(NovaSelf.load(appCtx), args)")
        )
        check(
            // vc94 gate-expectation correction, pre-freeze
            // (Order 12): the google_workspace branch is REMOVED
            // with the Google connector — the pin inverts to the
            // branch's absence (the vc90 3b form).
            "vc94 order 12: NovaChat.executeTool has NO google_workspace branch (removed with the connector)",
            !chatSrc.contains("\"google_workspace\" -> {") &&
                !chatSrc.contains("NovaChatDoors.runGoogleTool(args)")
        )
        check(
            "vc88 stream steps: NovaChat.executeTool's nova_calendar branch emits before runCalendarTool",
            calendarBranch.contains("NovaSteps.emit(") &&
                calendarBranch.indexOf("NovaSteps.emit(") < calendarBranch.indexOf("NovaChatDoors.runCalendarTool(args)")
        )
        check(
            "vc88 stream steps: NovaChat.executeTool's skill_shelf branch emits before the shelf's runTool",
            shelfBranch.contains("NovaSteps.emit(") &&
                shelfBranch.indexOf("NovaSteps.emit(") < shelfBranch.indexOf("NovaSkillShelf.runTool(appCtx, args)")
        )
        check(
            "vc88 stream steps: NovaChat.executeTool's messenger branch emits before runMessengerTool",
            messengerBranch.contains("NovaSteps.emit(") &&
                messengerBranch.indexOf("NovaSteps.emit(") < messengerBranch.indexOf("NovaMessenger.runMessengerTool(args)")
        )
        // vc91 gate-expectation correction, pre-freeze: the per-action emitTool gained tell = tellFor(action) (tell wiring, Lane B); the emit still precedes hands.invoke.
        // vc105 gate-expectation correction, pre-freeze
        // (battery-1 disposition, W-dispositions): W1's
        // chartered doing= census added doing = doingFor(action)
        // at exactly this emit site (the new doingFor twin of
        // tellFor; sign-off of record = owner 2026-11-19
        // 19:10 EST "That's it" + the vc105 charter, Track B
        // §6). The pinned behaviour is unchanged and asserted
        // as strongly: the emitTool — now carrying doing —
        // still precedes hands.invoke.
        val iExec = autoRunSrc.indexOf("NovaSteps.emitTool(\"tool\", iconFor(action.tool), stepTitleFor(action), detail = \"Running on your phone\", tell = tellFor(action), doing = doingFor(action))")
        check(
            "vc88 stream steps: NovaAutoRun's per-action emitTool precedes its execution leg (hands.invoke, which drives invokeTool)",
            iExec >= 0 && autoRunSrc.indexOf("val result = hands.invoke(action)", iExec) > iExec
        )
        val iDlEmit = attachSrc.indexOf("val step = NovaSteps.emit(\"download\", \"download\", \"Downloading \$safeName\", url, tell =")
        check(
            "vc88 stream steps: NovaAttach's download step emits BEFORE the download engine starts",
            iDlEmit >= 0 && attachSrc.indexOf("NovaBigDownload.Registry.start(", iDlEmit) > iDlEmit
        )
        check(
            "vc88 stream steps: NovaAttach's download step settles on the engine's DONE state (its designed settle, not a batch)",
            attachSrc.contains("NovaBigDownload.State.DONE ->") &&
                attachSrc.indexOf("t.step.done(msg)", attachSrc.indexOf("NovaBigDownload.State.DONE ->")) >
                attachSrc.indexOf("NovaBigDownload.State.DONE ->") &&
                attachSrc.contains("settled ONLY on the engine's DONE")
        )
        // vc111 re-pin 2026-11-20: the job's turn starts through the queued machine-send door (group C's cron-door change; NovaWorkService.java:590).
        check(
            "vc88 stream steps: NovaWorkService's scheduled-job step emits BEFORE the job's sendUserQueued turn starts",
            workServiceSrc.indexOf("NovaSteps.INSTANCE.emit(\"job\"") >= 0 &&
                workServiceSrc.indexOf("NovaSteps.INSTANCE.emit(\"job\"") <
                workServiceSrc.indexOf("NovaChat.INSTANCE.sendUserQueued(runText")
        )
        check(
            // vc105 gate-expectation correction, pre-freeze
            // (battery-1 disposition, W-dispositions): W1's
            // chartered doing= census added the forwarded
            // doing param at exactly this emit site
            // (NovaChatDoors.doorStep gained doing alongside
            // tell, forwarded to the emit; sign-off of record
            // = owner 2026-11-19 19:10 EST "That's it" + the
            // vc105 charter, Track B §6). The pinned behaviour
            // is unchanged and asserted as strongly: doorStep
            // is still the emit itself — now carrying
            // doing = doing — and the shell tool's emit still
            // precedes its gateAsk( gate and execution; the
            // census phrase is additionally pinned at BOTH
            // shell emit sites (runShellTool + the chat /term
            // door), so a census loss at either fails here.
            "vc88 stream steps: NovaChatDoors' doorStep is the emit itself, and the shell tool emits before its gate and execution",
            doorsSrc.contains("NovaSteps.emit(\"tool\", icon, title, \"\", tell = tell, doing = doing)") &&
                doorsSrc.split("doing = \"Running that in the terminal\")").size - 1 == 2 &&
                doorsSrc.indexOf("val step = NovaSteps.emit(\"tool\", \"terminal\", label, firstLine, tell =") <
                doorsSrc.indexOf("val verdict = gateAsk(", doorsSrc.indexOf("fun runShellTool"))
        )

        // ---------- (e) the growth-signal wiring ----------
        check(
            "vc88 stream growth: renderChat's in-place growth length is the streaming length PLUS the current reveal length",
            mainSrc.contains("val streamLenNow = NovaChat.streamingText.length + NovaChat.currentRevealLength()") &&
                mainSrc.contains("(lastStreamLen >= 0 && streamLenNow > lastStreamLen)")
        )
        val iLen = chatSrc.indexOf("fun currentRevealLength(): Int")
        val lenRegion = if (iLen >= 0) chatSrc.substring(iLen, minOf(iLen + 300, chatSrc.length)) else ""
        check(
            "vc88 stream growth: currentRevealLength reads the live reveal prefix (zero when no reveal is active)",
            lenRegion.contains("revealPrefix(revealText, revealElapsedMs()).length") &&
                lenRegion.contains("if (!revealActive()) return 0")
        )

        if (failures == 0) {
            println("VC88-STREAM FIXTURE: ALL PASS")
        } else {
            println("VC88-STREAM FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
