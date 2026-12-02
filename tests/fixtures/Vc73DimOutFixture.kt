package com.nova.agent

import java.io.File

/**
 * Vc73DimOutFixture — host proof for vc73 AMENDMENT 10:
 * WORKING DIM OUT (owner order 2026-11-18 04:53 EST: "It dims
 * when I send a message and nove send back it stops — cut
 * that out.").
 *
 * The mechanism as found (worker W7 census, vc73 tree):
 * DP-10's working veil in NovaMainActivity — a plain View
 * painted Color.argb(115, 0, 0, 0) (≈45% black), MATCH_PARENT
 * over the chat column inside the thread host, created GONE
 * and driven VISIBLE for exactly the send→reply window by
 * two drivers reading the live-turn state
 * (NovaChat.busy || NovaSteps.remoteActive): tickChrome
 * (150ms tick, gated also on screen == "chat") and renderChat.
 * Non-clickable; it ate no tap, it only darkened.
 *
 * Pins (source-shape, comments stripped so the fence notes
 * recording the removal cannot trip the census):
 *  D1. The veil is GONE from NovaMainActivity's code: no
 *      field, no driver, no 45% black paint — the working /
 *      busy state path reaches no dim/scrim/alpha application
 *      on the chat surface, composer, or message list.
 *  D2. The working state itself still exists and still
 *      drives its NON-dim signals in the same file: the
 *      tick's working source + logo hue cycle, and
 *      renderChat's live working signal in the thread
 *      (RIDER 2 form, 2026-11-22: the "Nova is working"
 *      line, gated on turnLive - the dots are removed).
 *  D3. The thinking box still exists (NovaStepsView's render
 *      seam + NovaSteps' thinking-text channel).
 *  D4. Her status line still exists: NovaScreens still maps
 *      the busy state to "is working".
 *  D5. The cut was NARROW: the owner-summoned scrims that
 *      share the painter shape survive untouched — the
 *      slide-over panel scrim, the "…" chat-menu scrim, and
 *      the permanent header gradient scrim.
 *  D6. Input behaviour is EXACTLY as found (the dim was
 *      never input-disabled styling): the one busy-gated
 *      enable in the face (the model button) and NovaChat's
 *      busy → "stop" composer action are both unchanged.
 *
 * What this does NOT prove: how the chat looks on the phone
 * mid-reply. The owner's eyeball is the device gate.
 *
 * Usage: Vc73DimOutFixture <tempdir> <treeRoot>
 */
object Vc73DimOutFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    /** Strip block comments (nest-aware) and line comments so
     *  the census reads CODE only — fence notes may still name
     *  the retired veil. (Same pattern as Vc73LookFixture.) */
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

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String = File(srcDir, name).readText()
        val mainCode = stripComments(src("NovaMainActivity.kt"))

        // ---------- D1: the working veil is gone ----------
        check("D1 no working-dim field or driver remains in NovaMainActivity code", !mainCode.contains("workDim") && !mainCode.contains("wantDim"))
        check("D1 the veil's 45% black paint (argb 115,0,0,0) is gone", !mainCode.contains("argb(115, 0, 0, 0)"))
        check(
            "D1 no visibility driver keys a chat-surface veil off the working state",
            !mainCode.contains("if (working && screen ==") && !mainCode.contains("if (turnLive) View.VISIBLE")
        )

        // ---------- D2: non-dim working signals in the face stay ----------
        check(
            // vc90 gate-expectation correction, pre-freeze
            // (Change 2): tickChrome's own `val working`
            // read existed to drive the logo hue cycle; with
            // the cycle removed the tick reads no working
            // state at all. The working source's surviving
            // readers are renderChat's turnLive (pinned by
            // the D2 dots check below) and the status line
            // (D4) — this leg re-pins to that source of
            // record.
            "D2 (vc90 Change 2 form): the working source is still read for the face's non-dim signals (renderChat's turnLive = busy || remoteActive)",
            mainCode.contains("val turnLive = NovaChat.busy || NovaSteps.remoteActive")
        )
        check(
            // vc90 gate-expectation correction, pre-freeze
            // (Change 2): the hue cycle is REMOVED by the
            // owner's stop-the-glow order — the pin inverts:
            // no working-gated logo animation remains.
            "D2 (vc90 Change 2 form): the logo hue cycle is GONE — no working-gated logo animation remains in the activity",
            !mainCode.contains("hueCycleFilter") && !mainCode.contains("logoView.setColorFilter")
        )
        check(
            // RE-PIN (2026-11-22) - OWNER RIDER 2 (2026-11-22, owner's order 2026-11-22 04:20-04:24 EST at the tab build freeze, pointing at the 2026-11-21 18:41 preview - 'This what I want'; gate-expectation fence satisfied by his named order here): the dots are
            // REMOVED entire; the chat's one working signal
            // is the "Nova is working" line built only while
            // a turn is live.
            "D2 (RIDER 2 form, 2026-11-22): renderChat builds ONLY the 'Nova is working' line while a turn is live - buildWorkingLine() under turnLive, no buildWorkingDots / WorkingDotsView remains",
            mainCode.contains("val turnLive = NovaChat.busy || NovaSteps.remoteActive") &&
                mainCode.contains("if (turnLive)") && mainCode.contains("buildWorkingLine()") &&
                !mainCode.contains("buildWorkingDots") && !mainCode.contains("WorkingDotsView")
        )

        // ---------- D3: the thinking box stays ----------
        val stepBox = src("NovaStepsView.kt")
        val steps = src("NovaSteps.kt")
        check(
            "D3 the thinking render seam still exists (NovaStepsView.thinkingRenderState)",
            stepBox.contains("fun thinkingRenderState")
        )
        check(
            "D3 the thinking-text channel still exists (NovaSteps.thought / onThinkingTextChanged)",
            steps.contains("fun thought(") && steps.contains("onThinkingTextChanged")
        )

        // ---------- D4: her status line stays ----------
        val screens = src("NovaScreens.kt")
        check(
            // RE-PIN (owner rider 1, 2026-11-21 17:27 EST,
            // unified-loop build): the status line lived on
            // her page (herStatus) and is DELETED with it —
            // D4 inverts to the mapping's absence.
            "D4 (rider-1 removal form): the her-page status line is GONE — no busy-state status mapping stands in NovaScreens",
            !screens.contains("NovaChat.busy || NovaSteps.remoteActive -> \"is working\"") &&
                !screens.contains("fun herStatus(")
        )

        // ---------- D5: the cut was narrow — summoned scrims survive ----------
        // vc99 gate-expectation correction, pre-freeze
        // (premium-themes charter, owner's spec 2026-11-19 —
        // tokenisation: scattered literals hunted into the
        // token source): both scrims were tokenised — the
        // call sites in NovaMainActivity now wear
        // NovaTheme.scrimStrong() / NovaTheme.scrimSoft(),
        // and the argb literals live in NovaTheme. The pins
        // re-assert at the token seam: the two call sites
        // (with their panelScrim / chatMenuScrim homes) AND
        // the two token definitions at the exact argb
        // values. The scrim strengths — the behaviour the
        // owner summoned — are unchanged, and a changed
        // scrim alpha still fails here.
        val themeCode = stripComments(src("NovaTheme.kt"))
        check(
            "D5 (vc99 tokenised form): the slide-over panel scrim survives — NovaMainActivity's openPanel site wears NovaTheme.scrimStrong() and the token carries argb(120, 0, 0, 0) in NovaTheme (argb 120, owner-summoned)",
            mainCode.contains("scrim.setBackgroundColor(NovaTheme.scrimStrong())") &&
                mainCode.contains("panelScrim = scrim") &&
                themeCode.contains("fun scrimStrong(): Int = Color.argb(120, 0, 0, 0)")
        )
        check(
            "D5 (vc99 tokenised form): the chat-menu scrim survives — NovaMainActivity's chat-menu site wears NovaTheme.scrimSoft() and the token carries argb(70, 0, 0, 0) in NovaTheme (argb 70, owner-summoned)",
            mainCode.contains("scrim.setBackgroundColor(NovaTheme.scrimSoft())") &&
                mainCode.contains("chatMenuScrim = scrim") &&
                themeCode.contains("fun scrimSoft(): Int = Color.argb(70, 0, 0, 0)")
        )
        check(
            "D5 the permanent header gradient scrim survives (spaceTop, not working-gated)",
            mainCode.contains("NovaTheme.spaceTop()") && mainCode.contains("GradientDrawable.Orientation.TOP_BOTTOM")
        )
        check(
            // vc90 gate-expectation correction, pre-freeze
            // (Change 3a): the call overlay is deleted with
            // the in-chat voice call entire, its scrim alpha
            // with it — the pin inverts to the absence; the
            // summoned scrims above stand.
            "D5 (vc90 Change 3a form): the call overlay's scrim alpha is GONE with the voice call (no callScrimAlpha remains)",
            // Pinned on the RAW source: the stripper above can
            // swallow a late region when a string literal holds
            // a comment opener; this declaration is code, and
            // the raw text carries it verbatim.
            !src("NovaMainActivity.kt").contains("fun callScrimAlpha(): Int = 115")
        )

        // ---------- D6: input behaviour exactly as found ----------
        check(
            "D6 the one busy-gated enable is unchanged (model button disabled while busy, as found)",
            mainCode.contains("modelBtn.isEnabled = !NovaChat.busy")
        )
        val chat = src("NovaChat.kt")
        check(
            "D6 NovaChat's composer action still maps busy to \"stop\" (unchanged)",
            chat.contains("busy -> \"stop\"")
        )

        if (failures > 0) {
            println("Vc73DimOutFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("Vc73DimOutFixture: ALL PASS")
    }
}
