package com.nova.agent

import java.io.File

/**
 * Vc90ThinkingBoxFixture — host proof for vc90 Change 10
 * (owner order 2026-11-18 21:40 EST — "Build that" on the
 * typewriter preview, after his 21:35 EST defect report on
 * vc89: the header "Deciding with openrouter ·
 * openrouter/free / Role: planner" over the thinking, raw
 * model text inside, her answer in a bubble).
 *
 * The form of record:
 *  - the thinking header is ONLY "Thinking" — no model
 *    name, no provider, no "Deciding with…", no role line,
 *    in any turn header, in any state (the census covers
 *    the thread-facing step texts too: the deciding /
 *    answering / local-brain steps are plain words now);
 *  - her thinking is REGULAR plain text (the step-timeline
 *    preview was rejected; the vc75 segmented spine form is
 *    superseded for the box body) revealed TYPEWRITER-style
 *    through NovaSteps.thinkingRevealPrefix;
 *  - a finished episode folds down to the slim
 *    "Thinking ›" TAB that stays in the thread, tappable
 *    to reopen (vc90 Change 10 CORRECTION, owner
 *    2026-11-18 21:52 EST — superseding the fade-entirely
 *    form: thinkingRenderState's finished leg is "FOLDED",
 *    or "BODY" when tapped open);
 *  - her messages render with NO bubble (his rows keep
 *    theirs).
 *
 * Pins:
 *  (a) the typewriter seam, host-evaluated: duration =
 *      chars x 10 ms under the 6 s cap (vc91 fast pace —
 *      gate correction recorded at the pin), the cap binds a
 *      long text, prefix empty at elapsed <= 0, monotonic
 *      over the whole reveal, always a literal prefix, the
 *      full text at and past the duration;
 *  (b) NovaChat census (comments stripped): no
 *      "Deciding with ${" / "Answering with ${" / "\"Role:"
 *      string survives; the deciding step emits "Deciding"
 *      / "Planning this turn", the answering step
 *      "Answering" / "Your pick", and both local-brain
 *      steps carry the plain "On this phone" detail;
 *  (c) the renderer: NovaStepsView's thinking body reads
 *      through thinkingRevealPrefix, the segments/spine
 *      builders are gone from the file, and the header
 *      title literal is exactly "Thinking";
 *  (d) the fade gate, host-evaluated on the shared seams;
 *  (e) NovaMainActivity: her body takes the bubbleNova
 *      background (vc140 A6 supersedes vc90 Change 10's
 *      no-bubble form); his body keeps bubbleMe.
 *
 * What this does NOT prove: the reveal's feel on his
 * phone — his eye is the device gate.
 *
 * Usage: Vc90ThinkingBoxFixture <tempdir> <treeRoot>
 */
object Vc90ThinkingBoxFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    private fun stripComments(src: String): String {
        val out = StringBuilder()
        var i = 0
        var depth = 0
        var lineComment = false
        while (i < src.length) {
            val c = src[i]
            val n = if (i + 1 < src.length) src[i + 1] else ' '
            when {
                lineComment -> {
                    if (c == '\n') { lineComment = false; out.append(c) }
                    i++
                }
                depth > 0 -> {
                    if (c == '/' && n == '*') { depth++; i += 2 }
                    else if (c == '*' && n == '/') { depth--; i += 2 }
                    else i++
                }
                c == '/' && n == '/' -> { lineComment = true; i += 2 }
                c == '/' && n == '*' -> { depth = 1; i += 2 }
                else -> { out.append(c); i++ }
            }
        }
        return out.toString()
    }

    private fun count(hay: String, needle: String): Int = hay.split(needle).size - 1

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        fun src(rel: String) = File(tree, rel).readText()
        val chat = stripComments(src("project/src/com/nova/agent/NovaChat.kt"))
        val stepBox = stripComments(src("project/src/com/nova/agent/NovaStepsView.kt"))
        val act = src("project/src/com/nova/agent/NovaMainActivity.kt")

        // ---------- (a) the typewriter seam ----------
        check(
            // vc91 gate-expectation correction, pre-freeze
            // (owner LAW 2026-11-18 22:23 EST — the steps +
            // thinking form, exact way): the typewriter pace
            // is the FAST pace of the approved preview —
            // 10 ms per character (THINKING_TYPEWRITER_CHAR_MS
            // = 10), superseding vc90's 20 ms pin. The pin is
            // re-set to the new exact value, not relaxed: five
            // characters now reveal in exactly 50 ms, and the
            // 6 s cap below stands unchanged.
            "vc91 law: typewriter duration is chars x 10 ms under the cap (fast preview pace)",
            NovaSteps.THINKING_TYPEWRITER_CHAR_MS == 10L &&
                NovaSteps.thinkingRevealDurationMs("abcde") == 50L &&
                NovaSteps.thinkingRevealDurationMs("") == 0L
        )
        check(
            "vc90 c10: the 6 s cap binds a long thought",
            NovaSteps.thinkingRevealDurationMs("x".repeat(1_000)) == 6_000L
        )
        val text = "He wants a calculator app built, so first I check the builder."
        check(
            "vc90 c10: nothing is typed at elapsed <= 0",
            NovaSteps.thinkingRevealPrefix(text, 0L) == "" &&
                NovaSteps.thinkingRevealPrefix(text, -50L) == ""
        )
        check(
            "vc90 c10: the full text stands at and past the duration",
            NovaSteps.thinkingRevealPrefix(text, NovaSteps.thinkingRevealDurationMs(text)) == text &&
                NovaSteps.thinkingRevealPrefix(text, 60_000L) == text
        )
        var monotonic = true
        var literalPrefix = true
        var prev = ""
        var elapsed = 0L
        val dur = NovaSteps.thinkingRevealDurationMs(text)
        while (elapsed <= dur) {
            val p = NovaSteps.thinkingRevealPrefix(text, elapsed)
            if (!p.startsWith(prev)) monotonic = false
            if (!text.startsWith(p)) literalPrefix = false
            prev = p
            elapsed += 37L
        }
        check("vc90 c10: the typed prefix is monotonic over the whole reveal", monotonic)
        check("vc90 c10: every typed prefix is a literal prefix of her words", literalPrefix)
        check(
            "vc90 c10: mid-reveal shows part, never all, of a long thought",
            NovaSteps.thinkingRevealPrefix("x".repeat(1_000), 3_000L).length == 500
        )

        // ---------- (b) NovaChat header census ----------
        check(
            "vc90 c10: no model/provider/role header string survives in NovaChat",
            !chat.contains("\"Deciding with \${") && !chat.contains("\"Answering with \${") &&
                !chat.contains("\"Role:") && !chat.contains("Role: \$TURN_ROLE")
        )
        check(
            // vc92 gate-expectation correction, pre-freeze
            // (fix 1, owner screenshots 2026-11-19): the
            // deciding step is REMOVED at the source — the
            // vc90 Change 10 pin (the step is plain) is
            // superseded by the step's absence.
            "vc92 fix 1: no deciding step remains in NovaChat — neither its plain vc90 form nor any other",
            !chat.contains("\"Deciding\",") && !chat.contains("\"Planning this turn\"")
        )
        check(
            "vc90 c10: the answering step is plain — \"Answering\" / \"Your pick\"",
            chat.contains("\"Answering\",") && chat.contains("\"Your pick\"")
        )
        check(
            "vc90 c10: both local-brain steps carry the plain \"On this phone\" detail (no model label)",
            count(chat, "NovaSteps.emit(\"model\", \"brain\", \"Local brain is answering\", \"On this phone\", tell =") == 2 &&
                !chat.contains("\"Local brain is answering\", NovaFallback.labelOf")
        )

        // ---------- (c) the renderer ----------
        val iOpen = stepBox.indexOf("fun thinkingOpen")
        // vc91 gate-expectation correction, pre-freeze: askCard moved to NovaCards.kt with the vc91 renderer split; thinkingOpen is NovaStepsView's last builder, so its region runs to end of file.
        val openRegion = if (iOpen >= 0) stepBox.substring(iOpen) else ""
        check(
            "vc90 c10: the thinking body renders through the typewriter seam",
            openRegion.contains("NovaSteps.thinkingRevealPrefix(")
        )
        check(
            "vc90 c10: the segmented spine form is gone from the renderer (regular plain text)",
            !stepBox.contains("fun thinkingSegmentsView") && !stepBox.contains("fun dottedSpineView") &&
                !openRegion.contains("thinkingSegments(")
        )
        check(
            "vc90 c10: the header title literal is exactly \"Thinking\"",
            openRegion.contains("NovaUi.text(act, \"Thinking\", 14f, t.text)")
        )

        // ---------- (d) the fold-to-tab gate ----------
        check(
            "vc90 c10 correction: a finished episode folds to the slim Thinking tab — in the live feed and settled alike",
            NovaStepsView.thinkingRenderState(live = true, open = false, hasText = true, expanded = false) == "FOLDED" &&
                NovaStepsView.thinkingRenderState(live = false, open = false, hasText = true, expanded = false) == "FOLDED"
        )
        check(
            "vc90 c10 correction: tapping the tab reopens the episode's thinking (BODY), in either feed",
            NovaStepsView.thinkingRenderState(live = true, open = false, hasText = true, expanded = true) == "BODY" &&
                NovaStepsView.thinkingRenderState(live = false, open = false, hasText = true, expanded = true) == "BODY"
        )
        check(
            "vc90 c10 correction: a wordless finished episode leaves no tab, and a settled record never shows a live box",
            NovaStepsView.thinkingRenderState(live = true, open = false, hasText = false, expanded = false) == "NONE" &&
                NovaStepsView.thinkingRenderState(live = false, open = true, hasText = true, expanded = true) == "NONE" &&
                NovaStepsView.thinkingEpisodeRenders(live = true, open = true) &&
                !NovaStepsView.thinkingEpisodeRenders(live = true, open = false)
        )

        // ---------- (e) her answers' bubble ----------
        check(
            // RE-PIN (vc140 freeze, freeze addition A6 —
            // owner order 2026-11-21 12:21 EST supersedes
            // vc90 Change 10 by the precedence law): her
            // message body wears the bubbleNova bubble again
            // (his keeps his); the no-bubble form is retired.
            // vc170 FREEZE RE-PIN, pre-freeze (the appearance
            // set, item 2): HIS bubble assignment is now the
            // colour-wearing form — bubbleMe(this, hisFill)
            // when his stored colour stands, the plain
            // bubbleMe(this) otherwise; his keeps his bubble.
            // MESSAGE-COLOURS RE-PIN, pre-freeze (owner orders
            // 2026-11-26 06:43–06:44 EST): her assignment is
            // now the fill-wearing form — bubbleNova(this,
            // herFill), herFill the message-colours resolution
            // (his pick for her side, else the theme's
            // herBubble); the pinned intent (her body takes
            // the bubbleNova background) is unchanged, only
            // the assignment's shape moved.
            "vc140 a6: her message body takes the bubbleNova background (his keeps his)",
            act.contains("herBody.background = NovaUi.bubbleNova(this, herFill)") &&
                act.contains("hisBody.background = if (hisFill != null) NovaUi.bubbleMe(this, hisFill) else NovaUi.bubbleMe(this)")
        )

        if (failures > 0) {
            println("VC90-THINKING-BOX FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC90-THINKING-BOX FIXTURE: ALL PASS")
    }
}
