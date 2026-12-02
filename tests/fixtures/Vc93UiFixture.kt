package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Vc93UiFixture — host proof for the vc93 UI-audit repairs
 * outside the panel lifecycle (Lane A1's fixture carries
 * those) and the calendar (NovaCalendarFixture carries
 * A3-1/A3-2): the chat-thread steps/thinking surface
 * (Lane A2), the remaining screens' touch floors and
 * navigation guards (Lane A3), and the activity/theme/
 * terminal lifecycle pins (Lane A4). Source pins follow the
 * house idiom: they assert the shipped code's shape at the
 * exact site the finding named; behavioural legs run
 * against the pure seams (NovaSteps / NovaStepsView) where
 * a seam exists.
 *
 * Usage: Vc93UiFixture <tempdir> <lane-root>
 */
object Vc93UiFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun info(msg: String) = println("INFO $msg")

    /** Kotlin source with comments removed (string/char
     *  literals preserved), for censuses that must not be
     *  fooled by prose mentioning a struck API. */
    private fun stripComments(src: String): String {
        val out = StringBuilder()
        var i = 0
        var state = 0 // 0 code, 1 string, 2 char, 3 line comment, 4 block comment
        while (i < src.length) {
            val c = src[i]
            val n = if (i + 1 < src.length) src[i + 1] else ' '
            when (state) {
                0 -> when {
                    c == '"' -> { state = 1; out.append(c) }
                    c == '\'' -> { state = 2; out.append(c) }
                    c == '/' && n == '/' -> { state = 3; i++ }
                    c == '/' && n == '*' -> { state = 4; i++ }
                    else -> out.append(c)
                }
                1 -> {
                    out.append(c)
                    if (c == '\\') { if (i + 1 < src.length) { out.append(src[i + 1]); i++ } }
                    else if (c == '"') state = 0
                }
                2 -> {
                    out.append(c)
                    if (c == '\\') { if (i + 1 < src.length) { out.append(src[i + 1]); i++ } }
                    else if (c == '\'') state = 0
                }
                3 -> if (c == '\n') { state = 0; out.append(c) }
                4 -> if (c == '*' && n == '/') { state = 0; i++ }
            }
            i++
        }
        return out.toString()
    }

    private fun region(src: String, startMarker: String, endMarker: String): String {
        val s = src.indexOf(startMarker)
        if (s < 0) return ""
        val e = src.indexOf(endMarker, s + startMarker.length)
        return if (e > s) src.substring(s, e) else src.substring(s)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String) = File(srcDir, name).readText()
        val act = src("NovaMainActivity.kt")
        val stepsView = src("NovaStepsView.kt")
        val stepsViewCode = stripComments(stepsView)
        val ui = src("NovaUi.kt")

        // ---------- A2-1: thinking typewriter — live leg only + the ticker ----------
        run {
            val open = region(stepsView, "fun thinkingOpen(", "\n    fun thinkingBodyWidthSpec")
                .ifEmpty { region(stepsView, "fun thinkingOpen(", "\n/**") }
            check("A2-1: thinkingOpen region located", open.isNotEmpty())
            check(
                "A2-1: thinkingOpen applies thinkingRevealPrefix ONLY under the live leg (live && ts > 0), settled/reopened episodes render whole",
                open.contains("if (live && ts > 0L)") &&
                    open.contains("NovaSteps.thinkingRevealPrefix(words, System.currentTimeMillis() - ts)") &&
                    open.split("thinkingRevealPrefix").size - 1 == 1
            )
            check(
                "A2-1: NovaMainActivity carries the thinking ticker at 120ms cadence",
                act.contains("private val THINKING_TICK_MS = 120L") &&
                    act.contains("thinkingTextHandler.postDelayed(thinkingTick, THINKING_TICK_MS)") &&
                    act.contains("private fun startThinkingTicker()")
            )
            val tick = region(act, "private val thinkingTick = object : Runnable", "private fun thinkingRevealIncomplete")
            check(
                "A2-1: the ticker is self-stopping — it clears its running flag and does not repost when the reveal completes/settles",
                tick.contains("if (!thinkingRevealIncomplete())") && tick.contains("thinkingTicking = false")
            )
        }

        // ---------- A2-2 / A4-7 / A4-8: no view-animation machinery in NovaStepsView ----------
        run {
            check(
                "A2-2: NovaStepsView CODE contains no startAnimation / AlphaAnimation / ObjectAnimator (comments stripped before the census)",
                !stepsViewCode.contains("startAnimation") &&
                    !stepsViewCode.contains("AlphaAnimation") &&
                    !stepsViewCode.contains("ObjectAnimator")
            )
            // vc215 gate-expectation correction (§ICON,
            // owner's settled form 2026-12-01): the ring
            // spinner is DELETED — the braille spinner stands
            // in its slot in the file and under the same
            // discipline the pin protects (phase from
            // SystemClock.uptimeMillis() in onDraw, no view
            // animation); the pin now reads the braille view.
            val ring = region(stepsView, "class BrailleSpinnerView", "class PulsingDotView")
            val pulse = region(stepsView, "class PulsingDotView", "\n}")
            check(
                "A2-2/A4-7/A4-8 (vc215 form): BrailleSpinnerView and PulsingDotView derive phase from SystemClock.uptimeMillis() in onDraw",
                ring.contains("SystemClock.uptimeMillis()") && ring.contains("onDraw") &&
                    pulse.contains("SystemClock.uptimeMillis()") && pulse.contains("onDraw")
            )
            // A4-8 third site - RE-PIN (2026-11-22) - OWNER RIDER 2 (2026-11-22, owner's order 2026-11-22 04:20-04:24 EST at the tab build freeze, pointing at the 2026-11-21 18:41 preview - 'This what I want'; gate-expectation fence satisfied by his named order here):
            // WorkingDotsView / buildWorkingDots are REMOVED
            // entire; their clock-drawn wave survives as the
            // WorkingLineView's blink (the "Nova is working"
            // line, the chat's one working signal).
            val workingLine = region(act, "private class WorkingLineView", "\nobject NovaFaceLogic")
            check(
                "A4-8 (RIDER 2 form, 2026-11-22): the working dots are ABSENT entire - no buildWorkingDots builder, no WorkingDotsView class, no workingDots field in NovaMainActivity",
                !act.contains("private fun buildWorkingDots()") && !act.contains("private class WorkingDotsView") && !act.contains("workingDots")
            )
            check(
                "A4-8 (RIDER 2 form, 2026-11-22): WorkingLineView carries the clock-drawn wave - 'Nova is working' in NovaTheme.muted(), SystemClock.uptimeMillis() in onDraw, postInvalidateOnAnimation",
                workingLine.contains("\"Nova is working\"") && workingLine.contains("NovaTheme.muted()") &&
                    workingLine.contains("SystemClock.uptimeMillis()") && workingLine.contains("onDraw") &&
                    workingLine.contains("postInvalidateOnAnimation()")
            )
        }

        // ---------- A2-3: icon cache + no per-render live-feed serialization ----------
        run {
            val lineIcon = region(ui, "fun lineIcon(ctx: Context", "fun lineIconPair")
            val iconRes = region(ui, "private fun iconResId", "/**")
            check(
                "A2-3: NovaUi.lineIcon resolves through the resource-id cache (iconResId + lineIconCache)",
                lineIcon.contains("iconResId(ctx, resName)") &&
                    iconRes.contains("lineIconCache") && iconRes.contains("getIdentifier")
            )
            val renderChat = region(act, "private fun renderChat()", "\n    private fun ")
            check("A2-3: renderChat region located", renderChat.length > 1000)
            check(
                // Code census, not prose: renderChat's own
                // comment records the struck form by name, so
                // comments are stripped before the check.
                "A2-3: renderChat CODE contains no liveEpisodes().toString() (the live-content length comes from counters)",
                !stripComments(renderChat).contains("liveEpisodes().toString()") &&
                    renderChat.contains("val liveContentLenNow")
            )
        }

        // ---------- A2-6: minimum sizes at the specced sites ----------
        run {
            // vc105 GATE CORRECTION (additional, pre-freeze;
            // sign-off of record: the owner's 2026-11-19
            // 19:00–19:10 EST amendment + the vc105 charter):
            // W2 extracted the header's ONE construction into
            // doorHeaderView (Track B §4.1/§4.6 — the steps
            // dropdown and the thinking-only door share it),
            // which stands BEFORE dropdownView in the file, so
            // the vc93 region bound missed the 44dp floor.
            // The region now starts at doorHeaderView; the
            // pinned fact (the header's floor is 44dp) is
            // unchanged.
            val dropdown = region(stepsView, "private fun doorHeaderView(", "private fun terminalBlockView")
            val statusBar = region(stepsView, "private fun statusBarView(", "fun showDiffIndex")
            val diffIndex = region(stepsView, "fun showDiffIndex(", "private fun thinkingOpen")
                .ifEmpty { region(stepsView, "fun showDiffIndex(", "\n    fun ") }
            val thinking = region(stepsView, "fun thinkingOpen(", "\n}")
            check("A2-6: steps dropdown header floor is 44dp", dropdown.contains("header.minimumHeight = NovaUi.dp(act, 44)"))
            check("A2-6: blue status bar floor is 40dp", statusBar.contains("bar.minimumHeight = NovaUi.dp(act, 40)"))
            check("A2-6: diff-index rows floor is 48dp", diffIndex.contains("rowD.minimumHeight = NovaUi.dp(act, 48)"))
            check("A2-6: thinking header floor is 48dp", thinking.contains("header.minimumHeight = NovaUi.dp(act, 48)"))
            // vc107: the A2-6 Run-chip leg's subject (the
            // panel's Run chip) is DELETED with the panel —
            // the leg becomes the absence pin.
            check("A2-6 (vc107 absence): no terminal Run chip survives — NovaTerminalPanel.kt is deleted", !File(srcDir, "NovaTerminalPanel.kt").exists())
            check(
                // BUILD 65 RE-PIN (2026-11-23, pre-freeze; parent
                // sign-off — vc131's stale pins): vc131 rebuilds
                // the bar as three zones; the four header buttons
                // now add to their zone containers instead of the
                // bar itself. The leg's substance — the 48dp hit
                // container at every header-button site — is
                // unchanged and is what the pin names.
                // vc215 gate-expectation correction (pre-freeze):
                // the MENU site of the four is GONE entire —
                // vc213 (build 121) §MENU removed the header
                // three-line panel button by the owner's order
                // (the side pull is the one way in), so no
                // menuBtn exists in the shipped source at all;
                // this leg was already stale against the
                // delivered vc214 base for that site. The pin
                // now names the three standing sites at 48dp
                // and the menu site's absence.
                "A2-6: 48dp hit containers at the standing header-button sites (back / open / review — the vc131 zone parents; the menu site removed entire by vc213 §MENU)",
                !act.contains("menuBtn") &&
                    act.contains("leftZone.addView(backHit, LinearLayout.LayoutParams(NovaUi.dp(this, 48), NovaUi.dp(this, 48)))") &&
                    act.contains("rightZone.addView(openButton, LinearLayout.LayoutParams(NovaUi.dp(this, 48), NovaUi.dp(this, 48)))") &&
                    act.contains("rightZone.addView(reviewButton, LinearLayout.LayoutParams(NovaUi.dp(this, 48), NovaUi.dp(this, 48)))")
            )
            check(
                // SO-161-5 (parent sign-off, pre-freeze,
                // 2026-11-24): RE-PIN — build 69's item 10
                // grew the send button's hit container from
                // 48dp to 56dp by the owner's order (his
                // device report: the stop and send buttons
                // too small); the attach container stands at
                // 48dp. The leg's substance — a real hit
                // container at each composer site — is
                // unchanged; the send pin names its new size.
                // CABINET BUILD RE-PIN (owner ruling
                // 2026-11-24 15:37 EST, Episode 14 — the
                // delivered 69's eye verdict): stop AND send
                // size EQUAL to the + button — the send pin
                // returns to 48dp, all three containers one
                // size, superseding the SO-161-5 pin above.
                "A2-6: hit containers at the composer sites (attach 48dp / send 48dp — equal to the + button, the Cabinet build's Episode 14 correction)",
                act.contains("inputRow.addView(attachBtn, LinearLayout.LayoutParams(NovaUi.dp(this, 48), NovaUi.dp(this, 48)))") &&
                    act.contains("inputRow.addView(sendBtn, LinearLayout.LayoutParams(NovaUi.dp(this, 48), NovaUi.dp(this, 48)))")
            )
            check(
                "A2-6: 48dp hit container at the dock-close site",
                act.contains("strip.addView(closeHit, LinearLayout.LayoutParams(NovaUi.dp(this, 48), NovaUi.dp(this, 48)))")
            )
        }

        // ---------- A2-9: files-summary dedupe (pure seam) ----------
        run {
            NovaSteps.beginTurn()
            val e1 = NovaSteps.emitTool("tool", "code", "Editing one", target = "/x/One.kt")
            e1.adds = 5; e1.dels = 2
            val e2 = NovaSteps.emitTool("tool", "code", "Editing one again", target = "/x/One.kt")
            e2.adds = 3
            val e3 = NovaSteps.emitTool("tool", "code", "Editing two", target = "/x/Two.kt")
            e3.dels = 1
            check(
                "A2-9: liveFilesSummary dedupes by target — two episodes on One.kt + one on Two.kt = 2 files, lines summed (+8/-3)",
                NovaSteps.liveFilesSummary() == Triple(2, 8, 3)
            )
            // filesSummaryFor IS host-reachable (a pure
            // JSONArray seam, exercised by Vc91StepsLawFixture
            // the same way), so it is proved directly here —
            // no source-symmetry fallback is needed; the
            // symmetry pin below stands as a second leg anyway.
            info("A2-9: NovaStepsView.filesSummaryFor is host-reachable and is exercised directly (no symmetry-only pin)")
            check(
                "A2-9: filesSummaryFor over the same record agrees — 2 files, +8/-3",
                NovaStepsView.filesSummaryFor(NovaSteps.snapshotJson()) == Triple(2, 8, 3)
            )
            val stepsSrc = src("NovaSteps.kt")
            check(
                "A2-9 source symmetry: both summaries dedupe on the cleaned target through NovaSteps.cleanStepText with a seen-set",
                stepsSrc.contains("val key = cleanStepText(s.target)") &&
                    stepsView.contains("val key = NovaSteps.cleanStepText(e.optString(\"target\"))") &&
                    stepsSrc.contains("seen.add(key)") && stepsView.contains("seen.add(key)")
            )
            NovaSteps.beginTurn()
        }

        // ---------- A2-11: step-detail sheet reads through the clean seams ----------
        run {
            val sheet = region(act, "fun showStepDetail(", "\n    fun ")
            check("A2-11: showStepDetail region located", sheet.isNotEmpty())
            check(
                "A2-11: showStepDetail reads title via NovaStepsView.stepDisplayTitle and detail/target via NovaSteps.cleanStepText",
                sheet.contains("NovaStepsView.stepDisplayTitle(s.optString(\"title\"))") &&
                    sheet.contains("NovaSteps.cleanStepText(s.optString(\"detail\"))") &&
                    sheet.contains("NovaSteps.cleanStepText(s.optString(\"target\"))")
            )
        }

        // ---------- A2-12: no checkmark literal in the activity ----------
        check(
            "A2-12: no \"✓ literal remains in NovaMainActivity.kt",
            !act.contains("\"✓") && !act.contains("✓")
        )

        // ---------- A4-2: the gate follows the Appearance pick ----------
        run {
            val gate = region(act, "private fun resolveGateTheme()", "/** vc93 A4-2: persist")
            check("A4-2: resolveGateTheme exists", gate.isNotEmpty() || act.contains("fun resolveGateTheme()"))
            check(
                "A4-2: the gate path calls resolveGateTheme() and contains no literal NovaTheme.dark = true assignment",
                act.contains("resolveGateTheme()") && !act.contains("NovaTheme.dark = true")
            )
        }

        // ---------- A4-5: terminal chips read the theme tokens ----------
        // vc107: A4-5's subject (NovaTerminalPanel's chips)
        // is DELETED with the panel — the section becomes
        // the absence pin: no panel file exists to carry a
        // colour literal at all.
        run {
            check(
                "A4-5 (vc107 absence): NovaTerminalPanel.kt is deleted — its chip tokens and colour literals leave with it",
                !File(srcDir, "NovaTerminalPanel.kt").exists()
            )
        }

        // ---------- A4-9 / A4-10 / A4-15: lifecycle hygiene ----------
        run {
            val onPause = region(act, "override fun onPause()", "override fun onDestroy()")
            val onDestroy = region(act, "override fun onDestroy()", "private fun scheduleChatRender")
            check(
                "A4-9: onPause removes the chromeTick callbacks",
                onPause.contains("chromeHandler.removeCallbacks(chromeTick)")
            )
            check(
                "A4-10: onDestroy cancels/clears the dock animators",
                onDestroy.contains("dockAnimators")
            )
            check(
                "A4-15: exactly one postDelayed(voiceTick site exists in NovaMainActivity",
                act.split("postDelayed(voiceTick").size - 1 == 1
            )
        }

        // ---------- A3-11: the three row helpers' floors are 48dp ----------
        run {
            val screensRow = region(src("NovaScreens.kt"), "fun row(act: NovaMainActivity", "fun section(")
                .ifEmpty { region(src("NovaScreens.kt"), "fun row(act: NovaMainActivity", "\n    fun ") }
            check("A3-11: NovaScreens.row floor is 48dp", screensRow.contains("r.minimumHeight = NovaUi.dp(act, 48)"))
            // vc130 FREEZE RE-POINT (2026-11-21; fence §6g): the two local radioRow
            // helpers were DELETED in the reskin — every Settings row rides the one
            // row kit, NovaScreens.radioRow, whose 48dp floor vc130 root-fixed
            // (Phase 2). The pins re-point at the shared helper + the absence of
            // local copies, so the floor cannot silently fork again.
            val kitRow = region(src("NovaScreens.kt"), "fun radioRow(", "\n    fun ")
            check("A3-11: NovaScreens.radioRow (the one row kit) floor is 48dp", kitRow.contains("r.minimumHeight = NovaUi.dp(act, 48)"))
            check("A3-11: no local radioRow survives in NovaSettings / NovaSettingsPicker (all rows delegate to the kit)",
                !src("NovaSettings.kt").contains("fun radioRow(") && !src("NovaSettingsPicker.kt").contains("fun radioRow("))
        }

        // ---------- A3-30: connectors fresh-entry guard ----------
        run {
            val conn = src("NovaConnectors.kt")
            val home = region(conn, "fun home(act: NovaMainActivity", "\n    fun ")
            check(
                "A3-30: NovaConnectors.home()'s fresh-entry guard reads act.navFromScreen",
                home.contains("act.navFromScreen") && conn.contains("if (act.navFromScreen != \"connectors\" && act.navFromScreen != \"connector\")")
            )
        }

        // ---------- A1-1: dock policy delegation ----------
        run {
            check(
                // vc96 gate-expectation correction, pre-freeze
                // (2026-11-19, Defect B root cause): the policy
                // is keyed on the REMEMBERED tab alone — the live
                // screen argument is gone, because the screen is
                // always "chat" while the dock is up and keying
                // on it was the stuck glow itself.
                "A1-1: NovaMainActivity's dock policy delegates to NovaPanelLogic.shouldRenderDock",
                act.contains("NovaPanelLogic.shouldRenderDock(outer.visibility == View.VISIBLE, leftDockRendered, leftDockRenderedTab, lastTabScreen)")
            )
            val render = region(act, "private fun renderLeftDockContent()", "\n    private fun ")
            check(
                // vc96 gate-expectation correction, pre-freeze
                // (2026-11-19, Defect B root cause): the rendered
                // tab is recorded from selectedTab(remembered),
                // not from a derivation that reads the live
                // screen.
                "A1-1: renderLeftDockContent records leftDockRenderedTab from the remembered tab (vc96 selectedTab)",
                render.contains("leftDockRenderedTab = NovaPanelLogic.selectedTab(lastTabScreen)") &&
                    render.contains("leftDockRendered = true")
            )
        }

        if (failures == 0) {
            println("VC93 UI FIXTURE: ALL PASS")
        } else {
            println("VC93 UI FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
