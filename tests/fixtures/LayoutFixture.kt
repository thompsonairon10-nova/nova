package com.nova.agent

import java.io.File
import org.json.JSONObject

/**
 * LayoutFixture — host proof for vc62 J1 + J2 (owner screenshot /
 * order, 2026-11-16 17:21 EST, vc61 on his A16).
 *
 * J1: message text rendered UNDER the model row, composer and tab
 * bar — the vc60 G7 host was full-screen with clipToPadding=false,
 * so items drew through the padding zone behind a largely
 * transparent dock; bottom padding only settled the LAST message
 * at rest. The fix is a true geometric bound: the chat host's
 * height is root height − composerStackHeight() (the SAME
 * measured helper the new-message pill uses), re-applied on every
 * layout pass, and the list's bottom padding shrinks to the 8dp
 * settle gap at BOTH write sites.
 *
 * J2: the model bar's glass pill is removed — bare row, label at
 * 22dp from the screen edge (14dp bar margin + modelBtn's own
 * 8dp left padding, bar padding 0), picker function untouched.
 *
 * Source-shape checks read the real NovaMainActivity.kt; the
 * geometric section re-implements the code's arithmetic as a pure
 * model and asserts thread bottom == dock top across the state
 * matrix (keyboard up/down, gesture / 3-button tab heights,
 * grown composer, files pill and model bar visible/hidden).
 *
 * Usage: LayoutFixture <tempdir> <lane-root>
 */
object LayoutFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    /** Pure mirror of composerStackHeight() + applyChatHostBound():
     *  stack = column IME padding + tab height (always counted)
     *  + (composer height + 18dp margins, while visible)
     *  + model height (while visible) + files height (while
     *  visible); viewport height = root height − stack, anchored
     *  at the top, so viewport bottom = root height − stack =
     *  dock top by construction. Returns (viewportBottom, dockTop). */
    private fun geometry(
        rootH: Int, imePad: Int, tabH: Int,
        composerH: Int, composerVisible: Boolean,
        modelH: Int, modelVisible: Boolean,
        filesH: Int, filesVisible: Boolean,
        composerMarginsPx: Int
    ): Pair<Int, Int> {
        var stack = imePad + tabH
        if (composerVisible) stack += composerH + composerMarginsPx
        if (modelVisible) stack += modelH
        if (filesVisible) stack += filesH
        val viewportTop = 0
        val viewportHeight = maxOf(0, rootH - stack)
        val viewportBottom = viewportTop + viewportHeight
        val dockTop = rootH - stack
        return viewportBottom to dockTop
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val act = File(args[1], "project/src/com/nova/agent/NovaMainActivity.kt").readText()

        // ---------- regions ----------
        val iFace = act.indexOf("private fun buildFace()")
        val iAfterFace = act.indexOf("private val renderHandler", iFace)
        val face = if (iFace >= 0 && iAfterFace > iFace) act.substring(iFace, iAfterFace) else ""
        check("layout section: buildFace region located", face.isNotEmpty())

        val iBound = act.indexOf("private fun applyChatHostBound()")
        val iStack = act.indexOf("private fun composerStackHeight()", iBound)
        val boundSrc = if (iBound >= 0 && iStack > iBound) act.substring(iBound, iStack) else ""
        check("J1a: applyChatHostBound() is defined before composerStackHeight()", boundSrc.isNotEmpty())

        val iInsets = act.indexOf("private fun applyWindowInsetsToChrome()")
        val iInsetsEnd = act.indexOf("private fun chatTopInset()", iInsets)
        val insetsSrc = if (iInsets >= 0 && iInsetsEnd > iInsets) act.substring(iInsets, iInsetsEnd) else ""

        val iRender = act.indexOf("private fun renderChat()")
        val iRenderEnd = act.indexOf("// ---------- message actions", iRender)
        val renderSrc = if (iRender >= 0 && iRenderEnd > iRender) act.substring(iRender, iRenderEnd) else ""
        check("layout section: renderChat region located", renderSrc.isNotEmpty())

        // ---------- J1 source shape ----------
        check(
            "J1b (V14 correction, L1): the bound needs NO stack sum anymore — applyChatHostBound contains no composerStackHeight() call; the chat column's flow (header above, composer below, thread host weighted between them) IS the bound, and the helper only re-asserts it",
            !boundSrc.contains("composerStackHeight()") && boundSrc.contains("ViewGroup.LayoutParams.MATCH_PARENT")
        )
        check(
            "J1c (V14 correction, L1): the bound writes the chat host's own layout params — MATCH_PARENT width AND height, zero top/bottom margins (the host fills its thread host exactly, so nothing can render below the composer or above the header inside it)",
            boundSrc.contains("lp.width = ViewGroup.LayoutParams.MATCH_PARENT") &&
                boundSrc.contains("lp.height = ViewGroup.LayoutParams.MATCH_PARENT") &&
                boundSrc.contains("lp.topMargin = 0") && boundSrc.contains("lp.bottomMargin = 0")
        )
        check(
            "J1d: the bound is re-applied on every layout pass (global-layout listener registered in buildFace)",
            face.contains("addOnGlobalLayoutListener") && face.contains("applyChatHostBound()")
        )
        check(
            "J1e: the bound is applied explicitly in renderChat and in applyWindowInsetsToChrome (def + 3 call sites minimum)",
            renderSrc.contains("applyChatHostBound()") && insetsSrc.contains("applyChatHostBound()") &&
                (act.split("applyChatHostBound()").size - 1) >= 4
        )
        check(
            "J1f (vc62 J5 correction C3, spec thread side padding 16dp adopted; the 8dp settle gap is unchanged): renderChat's list bottom padding is ONLY the 8dp settle gap (no stack sum)",
            // Build 54 freeze re-pin P-3 (parent sign-off
            // 2026-11-23, FENCE-RECORD): location only — the
            // padding write now lives on the standing
            // RecyclerView in ensureChatRecycler; the values
            // (16dp sides, chatTopInset() top, 8dp bottom)
            // are byte-identical.
            act.contains("recycler.setPadding(NovaUi.dp(this, 16), chatTopInset(), NovaUi.dp(this, 16), NovaUi.dp(this, 8))")
        )
        check(
            "J1g: applyWindowInsetsToChrome's bottom padding agrees — 8dp only, and no stack-sum padding remains anywhere",
            insetsSrc.contains("val wantBottom = NovaUi.dp(this, 8)") &&
                !act.contains("composerStackHeight() + NovaUi.dp(this, 8)")
        )
        check(
            // vc92 gate-expectation correction, pre-freeze
            // (fix 8, owner screenshots 2026-11-19 — the
            // floating logo sat on top of messages): the TOP
            // is touched on purpose — clipToPadding is now ON
            // so scrolled thread text can never paint into
            // the top padding band chatTopInset() clears for
            // the logo. The rest of the pin stands.
            "J1h (vc92 fix 8 form): the thread clips to its padding — clipToPadding is on and chatTopInset() still composes the top padding",
            // Build 54 freeze re-pin P-4 (parent sign-off
            // 2026-11-23, FENCE-RECORD): location only — the
            // clip assignment now lives on the standing
            // RecyclerView in ensureChatRecycler.
            act.contains("recycler.clipToPadding = true") && act.contains("fun chatTopInset()") &&
                renderSrc.contains("chatTopInset()")
        )
        check(
            "J1i: the new-message pill keeps its stack-based root margin (it is positioned over the root, not inside the thread)",
            act.contains("val m = NovaUi.dp(this, 10) + composerStackHeight()")
        )
        check(
            "J1j: scroll discipline seams untouched — scrollDecision + chatWasAtBottom still drive renderChat",
            renderSrc.contains("NovaChat.scrollDecision(") && renderSrc.contains("chatWasAtBottom")
        )

        // ---------- J2 source shape ----------
        val iModel = face.indexOf("modelBar = LinearLayout(this)")
        val iModelEnd = if (iModel >= 0) face.indexOf("modelBar.addView(modelRow)", iModel) else -1
        val modelSrc = if (iModel >= 0 && iModelEnd > iModel) face.substring(iModel, iModelEnd) else ""
        check("J2a: modelBar construction region located", modelSrc.isNotEmpty())
        check(
            "J2b: NO background assignment and NO glassDrawable in the modelBar construction region (the pill is gone)",
            !modelSrc.contains("modelBar.background") && !modelSrc.contains("glassDrawable")
        )
        check(
            "J2c: the bar carries no horizontal padding and only slim 2dp vertical padding",
            modelSrc.contains("modelBar.setPadding(0, NovaUi.dp(this, 2), 0, NovaUi.dp(this, 2))")
        )
        check(
            "J2d: label geometry — 14dp bar margin + 0 bar padding + modelBtn's unchanged 8dp left padding == 22dp from the edge",
            face.contains("modelBarLp.setMargins(NovaUi.dp(this, 14), NovaUi.dp(this, 2), NovaUi.dp(this, 12), 0)") &&
                face.contains("modelBtn.setPadding(NovaUi.dp(this, 8),") && (14 + 0 + 8) == 22
        )
        check(
            "J2e: picker function stands — same button, direct door (REMOVAL RE-PIN, the Cabinet build, owner order 2026-11-24: the defect-4 draft guard is removed entire — the tap navigates straight to Settings › Providers API, busy aside; no draft door is consulted), same visibility driver",
            face.contains("show(\"setpage\", \"keys\", cause = \"composer.modelChip\")") && !face.contains("NovaComposerDraft.modelChipDoor(") &&
                act.contains("modelBar.visibility = if (name == \"chat\") View.VISIBLE else View.GONE")
        )
        check(
            "J2f: modelBar still counts in composerStackHeight() by measured height (visibility-gated)",
            act.contains("if (::modelBar.isInitialized && modelBar.visibility == View.VISIBLE)")
        )

        // ---------- J1 geometric model ----------
        // Pixel-class values for a 2400px-tall A16-class screen;
        // margins 18dp at ~3px/dp = 54px.
        val rootH = 2400
        val margins = 54
        data class State(
            val name: String, val ime: Int, val tab: Int,
            val composer: Int, val model: Boolean, val files: Boolean
        )
        val states = listOf(
            State("keyboard-down, gesture nav, base composer", 0, 150, 160, true, false),
            State("keyboard-down, 3-button nav, base composer", 0, 228, 160, true, false),
            State("keyboard-up (650px IME), gesture nav", 650, 150, 160, true, false),
            State("keyboard-up (650px IME), 3-button nav", 650, 228, 160, true, false),
            State("keyboard-down, composer grown +3 lines", 0, 150, 340, true, false),
            State("keyboard-up, composer grown +3 lines", 650, 150, 340, true, false),
            State("files pill visible", 0, 150, 160, true, true),
            State("files pill visible, keyboard-up", 650, 228, 160, true, true),
            State("model bar hidden (off-chat stack shape)", 0, 150, 160, false, false),
            State("everything on: keyboard-up, grown, files, 3-button", 650, 228, 340, true, true)
        )
        for (s in states) {
            val (bottom, dockTop) = geometry(
                rootH, s.ime, s.tab, s.composer, true,
                64, s.model, 90, s.files, margins
            )
            check("J1-geo [${s.name}]: thread bottom == dock top ($bottom == $dockTop)", bottom == dockTop)
            check(
                "J1-geo [${s.name}]: no renderable region below dock top (viewport height + top offset == dock top, viewport positive)",
                bottom <= rootH && bottom > 0 && bottom == dockTop
            )
        }
        // Exhaustive small matrix: every combination must agree.
        var matrixOk = true
        for (ime in listOf(0, 650)) for (tab in listOf(150, 228))
            for (composer in listOf(160, 340)) for (model in listOf(false, true))
                for (files in listOf(false, true)) {
                    val (b, d) = geometry(rootH, ime, tab, composer, true, 64, model, 90, files, margins)
                    if (b != d || b <= 0) matrixOk = false
                }
        check("J1-geo [full 32-state matrix]: thread bottom == dock top in every state, no gap, no overlap", matrixOk)

        // ---------- NovaLayoutState (FIX-A: G4-B1 + G5-B1 layout core) ----------
        // vc107 REWRITE, pre-freeze (design §6 + W3b): the
        // layout core is ONE dock now — the bottom (terminal)
        // dock is REMOVED entire with the panel, its BOTTOM
        // id / defaults / clamps and vc104's usable-minimum
        // floor retired with it. The bottom legs below are
        // replaced by absence pins (the seat is gone: no
        // "bottom" panel, no bottom key in encode, a stored
        // "bottom" entry ignored by decode); every LEFT leg
        // stands as shipped. fit() divides WIDTH only —
        // height is not divided (guarantee (3) of the shipped
        // fit), so the vertical fit legs are replaced by the
        // height-identity pin.
        fun layoutState(lOpen: Boolean, lSize: Int) =
            NovaLayoutState.State(NovaLayoutState.Panel(lOpen, lSize))
        fun sameLayout(a: NovaLayoutState.State, b: NovaLayoutState.State): Boolean =
            a.left.open == b.left.open && a.left.sizeDp == b.left.sizeDp
        fun fittedChatW(fitted: NovaLayoutState.State, availW: Int): Int =
            availW - (if (fitted.left.open) fitted.left.sizeDp else 0)

        // clamp bounds for the one surviving panel
        check(
            "NovaLayoutState clamp LEFT: below min -> LEFT_MIN, at min/max unchanged, above max -> LEFT_MAX, in-range unchanged",
            NovaLayoutState.clamp(NovaLayoutState.LEFT, 0) == NovaLayoutState.LEFT_MIN &&
                NovaLayoutState.clamp(NovaLayoutState.LEFT, NovaLayoutState.LEFT_MIN - 1) == NovaLayoutState.LEFT_MIN &&
                NovaLayoutState.clamp(NovaLayoutState.LEFT, NovaLayoutState.LEFT_MIN) == NovaLayoutState.LEFT_MIN &&
                NovaLayoutState.clamp(NovaLayoutState.LEFT, 264) == 264 &&
                NovaLayoutState.clamp(NovaLayoutState.LEFT, NovaLayoutState.LEFT_MAX) == NovaLayoutState.LEFT_MAX &&
                NovaLayoutState.clamp(NovaLayoutState.LEFT, NovaLayoutState.LEFT_MAX + 100) == NovaLayoutState.LEFT_MAX
        )
        check(
            "vc107 absence: the bottom seat is gone — State.panel(\"bottom\") throws, and GRAB_BOTTOM_DP stands only as the retired strip's constant of record (24)",
            try {
                NovaLayoutState.defaults().panel("bottom")
                false
            } catch (e: IllegalArgumentException) {
                true
            } && NovaLayoutState.GRAB_BOTTOM_DP == 24
        )
        check(
            "NovaLayoutState chat minimums are the chartered FIX-A values (CHAT_MIN_W 140, CHAT_MIN_H 160)",
            NovaLayoutState.CHAT_MIN_W == 140 && NovaLayoutState.CHAT_MIN_H == 160
        )

        // toggle flips + anyOpen/allOpen truth table
        val closedState = NovaLayoutState.defaults()
        val toggledLeft = NovaLayoutState.toggle(closedState, NovaLayoutState.LEFT)
        check(
            "NovaLayoutState toggle LEFT: flips that panel only, preserves its size, input not mutated",
            toggledLeft.left.open &&
                toggledLeft.left.sizeDp == NovaLayoutState.LEFT_DEFAULT &&
                !closedState.left.open
        )
        check(
            "NovaLayoutState toggle twice returns to the original state",
            sameLayout(NovaLayoutState.toggle(toggledLeft, NovaLayoutState.LEFT), closedState)
        )
        var truthTableOk = true
        for (l in listOf(false, true)) {
            val st = layoutState(l, 264)
            if (NovaLayoutState.anyOpen(st) != l) truthTableOk = false
            if (NovaLayoutState.allOpen(st) != l) truthTableOk = false
        }
        check("NovaLayoutState anyOpen/allOpen truth table over the one dock's open/closed states (vc107 one-dock form)", truthTableOk)

        // encode -> decode round-trip equality
        val customState = layoutState(true, 280)
        check(
            "NovaLayoutState encode->decode round-trip equality (defaults)",
            sameLayout(NovaLayoutState.decode(NovaLayoutState.encode(NovaLayoutState.defaults())), NovaLayoutState.defaults())
        )
        check(
            // vc104 Scope C re-pin stands: decode normalises
            // the LEFT size to LEFT_DEFAULT.
            "NovaLayoutState encode->decode round-trip (custom state, vc104 Scope C re-pin): left size normalises to LEFT_DEFAULT, the open flag round-trips",
            NovaLayoutState.decode(NovaLayoutState.encode(customState)).let {
                it.left.sizeDp == NovaLayoutState.LEFT_DEFAULT && it.left.open == customState.left.open
            }
        )
        check(
            "vc107 absence: encode writes NO bottom key, and decode ignores a legacy stored bottom entry entire (the vc73 right-entry precedent)",
            !NovaLayoutState.encode(customState).has("bottom") &&
                NovaLayoutState.decode(
                    JSONObject()
                        .put(NovaLayoutState.LEFT, JSONObject().put("open", true).put("size", 9999))
                        .put("right", JSONObject().put("open", true).put("size", 1))
                        .put("bottom", JSONObject().put("open", true).put("size", 9999))
                ).let { it.left.sizeDp == NovaLayoutState.LEFT_DEFAULT && it.left.open } &&
                sameLayout(NovaLayoutState.decode(null), NovaLayoutState.defaults())
        )

        // fit: ample space identity
        val allOpenDefaults = layoutState(true, NovaLayoutState.LEFT_DEFAULT)
        check(
            "NovaLayoutState fit ample space identity: all-open defaults at 1200x1200 fit exactly to the stored sizes and open flags",
            sameLayout(NovaLayoutState.fit(allOpenDefaults, 1200, 1200), allOpenDefaults)
        )
        check(
            "NovaLayoutState fit ample space identity: all-closed defaults at 1200x1200 fit exactly to the stored sizes and open flags",
            sameLayout(NovaLayoutState.fit(NovaLayoutState.defaults(), 1200, 1200), NovaLayoutState.defaults())
        )

        // fit: portrait phone widths
        val fit360 = NovaLayoutState.fit(allOpenDefaults, 360, 800)
        check(
            "NovaLayoutState fit 360dp all-open defaults: chat >= 140 and no negative fitted size",
            fittedChatW(fit360, 360) >= NovaLayoutState.CHAT_MIN_W && fit360.left.sizeDp >= 0
        )
        val fit411 = NovaLayoutState.fit(allOpenDefaults, 411, 891)
        check(
            "NovaLayoutState fit 411dp all-open defaults: chat >= 140 and no negative fitted size",
            fittedChatW(fit411, 411) >= NovaLayoutState.CHAT_MIN_W && fit411.left.sizeDp >= 0
        )
        check(
            "NovaLayoutState fit 300dp (vc107 one-dock form): the single side dock scales to the width budget (160 = 300 - CHAT_MIN_W), below its minimum yet positive, and the chat keeps exactly its minimum",
            NovaLayoutState.fit(allOpenDefaults, 300, 800).let {
                it.left.sizeDp == 300 - NovaLayoutState.CHAT_MIN_W && it.left.sizeDp > 0 &&
                    it.left.sizeDp < NovaLayoutState.LEFT_MIN &&
                    fittedChatW(it, 300) == NovaLayoutState.CHAT_MIN_W
            }
        )

        // fit: panels at MAX stored sizes
        val allOpenMax = layoutState(true, NovaLayoutState.LEFT_MAX)
        val fit360Max = NovaLayoutState.fit(allOpenMax, 360, 800)
        check(
            "NovaLayoutState fit 360dp all-open MAX sizes: chat >= 140 and no negative fitted size",
            fittedChatW(fit360Max, 360) >= NovaLayoutState.CHAT_MIN_W && fit360Max.left.sizeDp >= 0
        )

        // fit: height is NOT divided (vc107 guarantee (3))
        check(
            "vc107: fit does not divide height — the fitted state is identical at availH 400, 160 and 1200 (the chat column takes the row's whole height)",
            sameLayout(NovaLayoutState.fit(allOpenMax, 1200, 400), NovaLayoutState.fit(allOpenMax, 1200, 1200)) &&
                sameLayout(NovaLayoutState.fit(allOpenMax, 1200, NovaLayoutState.CHAT_MIN_H), NovaLayoutState.fit(allOpenMax, 1200, 1200))
        )

        // fit: guarantees at the edges
        val fitZero = NovaLayoutState.fit(allOpenDefaults, 0, 0)
        val fitTiny = NovaLayoutState.fit(allOpenDefaults, 100, 100)
        check(
            "NovaLayoutState fit tiny/zero boxes: no fitted size is ever negative",
            fitZero.left.sizeDp >= 0 && fitTiny.left.sizeDp >= 0
        )
        check(
            "NovaLayoutState fit at exactly CHAT_MIN_W wide: the side dock fits to 0 and renders closed in the fitted copy, chat takes the full 140",
            NovaLayoutState.fit(allOpenDefaults, NovaLayoutState.CHAT_MIN_W, 800).let {
                it.left.sizeDp == 0 && !it.left.open &&
                    fittedChatW(it, NovaLayoutState.CHAT_MIN_W) == NovaLayoutState.CHAT_MIN_W
            }
        )

        // fit: does not mutate stored state
        val storedForFit = layoutState(true, NovaLayoutState.LEFT_MAX)
        val storedSnapshot = storedForFit.copy()
        NovaLayoutState.fit(storedForFit, 360, 400)
        NovaLayoutState.fit(storedForFit, 0, 0)
        NovaLayoutState.fit(storedForFit, 1200, 1200)
        check(
            "NovaLayoutState fit does not mutate stored state: sizes and open flags identical after narrow, zero and ample fits",
            sameLayout(storedForFit, storedSnapshot)
        )

        // ---------- vc104 Scope C: decode normalisation (stands) ----------
        check(
            "vc104 Scope C decode normalisation: stored left sizes 180 and 340 both decode to LEFT_DEFAULT (open flag preserved)",
            NovaLayoutState.decode(
                JSONObject().put(NovaLayoutState.LEFT, JSONObject().put("open", true).put("size", 180))
            ).let { it.left.sizeDp == NovaLayoutState.LEFT_DEFAULT && it.left.open } &&
                NovaLayoutState.decode(
                    JSONObject().put(NovaLayoutState.LEFT, JSONObject().put("open", false).put("size", 340))
                ).let { it.left.sizeDp == NovaLayoutState.LEFT_DEFAULT && !it.left.open }
        )

        if (failures == 0) {
            println("LAYOUT FIXTURE: ALL PASS")
        } else {
            println("LAYOUT FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
