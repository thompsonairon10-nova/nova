package com.nova.agent

import java.io.File

/**
 * MotionFenceFixture — build 33 leg D §MOTIONSITES fence.
 *
 * The main chat interface is OUT of this leg: the message
 * thread, the composer / message bar, the top bar as it
 * stands on the chat, and the in-chat steps form stay
 * byte-identical to build 32's, apart from Leg A/B's named
 * changes (vc224 §STEPS-STAY behaviour + §TABS-ICONS form,
 * build 33 §GROUP-BUBBLE motion) which already stand in
 * this tree.
 *
 * Legs A and B already touched NovaMainActivity's chat
 * builders, so a whole-function identity check against
 * the base would fail on their account. The fence is
 * therefore drawn where it holds:
 *  - files Leg A/B never touched (NovaStepsView,
 *    NovaChatAdapter) are byte-identical base vs lane;
 *  - NO NovaMotion reference stands inside any chat
 *    surface function in the lane — the leg's motion
 *    never reaches the thread, the composer, the top
 *    bar, or the steps form;
 *  - the chat's look markers stand in base AND lane;
 *  - Leg A/B's named changes still stand, and Leg C's
 *    card-motion pins still hold.
 *
 * Usage: MotionFenceFixture <tempdir> <laneRoot> <baseRoot>
 */
object MotionFenceFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    /** The source between [startMarker] and the next sibling fun after it. */
    private fun seg(src: String, startMarker: String): String {
        val start = src.indexOf(startMarker)
        if (start < 0) return ""
        val after = src.indexOf("\n    private fun ", start + 10)
        val after2 = src.indexOf("\n    fun ", start + 10)
        val ends = listOf(after, after2).filter { it > start }
        val end = if (ends.isEmpty()) src.length else ends.min()
        return src.substring(start, end)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val base = File(args[2])
        val srcDir = File(root, "project/src/com/nova/agent")
        val baseSrcDir = File(base, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        fun baseSrc(name: String): String {
            val f = File(baseSrcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        val mainSrc = src("NovaMainActivity.kt")
        val baseMainSrc = baseSrc("NovaMainActivity.kt")

        // ---------- 1. files Leg A/B never touched: identical ----------
        for (f in listOf("NovaStepsView.kt", "NovaChatAdapter.kt", "NovaChat.kt")) {
            val lane = File(srcDir, f)
            val b = File(baseSrcDir, f)
            check(
                "fence.identical-$f",
                lane.isFile && b.isFile && lane.readText() == b.readText()
            )
        }

        // ---------- 2. no NovaMotion inside any chat-surface function ----------
        val chatFns = listOf(
            "fun renderChatNow()",
            "fun renderChat()",
            "fun ensureChatRecycler()",
            "fun buildChatItemView(",
            "fun messageView(",
            "fun messageVersion(",
            "fun addMessageActionsRow(",
            "fun pinChatToBottom()",
            "fun buildFace()",
            "fun chatModelInput(",
            "fun captureComposerDraft(",
            "fun restoreComposerDraft(",
            "fun focusComposer()",
            "fun refreshComposerActions()",
            "fun scheduleChatRender(",
            "fun composerModeNow()"
        )
        for (fn in chatFns) {
            val s = seg(mainSrc, fn)
            check("fence.no-motion-in-$fn", s.isNotEmpty() && !s.contains("NovaMotion"))
        }
        // The steps form's own builders live in NovaStepsView
        // (pinned identical above); the under-logo drive's
        // settle freeze is Leg A's, and it stands.
        check(
            "fence.legA-freeze-stands",
            src("NovaUnderLogo.kt").contains("fun stepListFreezes(")
        )
        check(
            "fence.legA-tabs-icons-stands",
            src("NovaScreens.kt").contains("vc224 §TABS-ICONS")
        )

        // ---------- 3. the chat's look markers stand in base AND lane ----------
        val markers = listOf(
            "composerBar = LinearLayout(this)",
            "NovaUi.bubbleMe(this",
            "NovaUi.bubbleNova(this",
            "ensureChatRecycler()",
            "workLiveRow",
            "NovaStepsView.railLines"
        )
        for (m in markers) {
            check("fence.marker-base-$m", baseMainSrc.contains(m))
            check("fence.marker-lane-$m", mainSrc.contains(m))
        }

        // ---------- 4. Leg B + Leg C still stand ----------
        val roomSeg = seg(mainSrc, "private fun openGroupPanel()")
        check("fence.legB-open-540ms", roomSeg.contains("setDuration(540)"))
        check("fence.legB-open-26dp", roomSeg.contains("NovaUi.dp(this, 26).toFloat()"))
        check("fence.legB-open-94", roomSeg.contains("0.94f"))
        check("fence.legB-scrim-300ms", roomSeg.contains("setDuration(300)"))
        check("fence.legC-enter-300ms", NovaCardMotion.ENTER_DURATION_MS == 300L)
        check("fence.legC-enter-96", NovaCardMotion.ENTER_SCALE_FROM == 0.96f)
        check("fence.legC-glide-220ms", NovaCardMotion.GLIDE_DURATION_MS == 220L)
        check("fence.legC-fade-180ms", NovaCardMotion.FADE_DURATION_MS == 180L)

        // ---------- 5. the drawer rows keep their labels; Leg D touched no tab row ----------
        val screensSrc = src("NovaScreens.kt")
        check(
            "fence.drawer-reorder-hint",
            screensSrc.contains("You can reorder with a long press")
        )
        check(
            "fence.drawer-side-chats",
            screensSrc.contains("panelCaption(act, inner, \"SIDE CHATS\")")
        )
        check(
            "fence.drawer-foot",
            screensSrc.contains("panelBottomRow(act)")
        )
        // panelTabRow is Leg A's bare-icons row: no label TextView
        // is drawn there, and Leg D added nothing to it.
        val tabRowSeg = seg(screensSrc, "private fun panelTabRow(")
        check("fence.tabrow-no-motion", tabRowSeg.isNotEmpty() && !tabRowSeg.contains("NovaMotion"))
        check(
            "fence.tabrow-no-label",
            tabRowSeg.contains("r.contentDescription = NovaPanelLogic.tabLabel(id)") &&
                !tabRowSeg.contains("r.background = NovaUi.tabGlowHalo(act)")
        )
        check(
            "fence.tabrow-long-press",
            tabRowSeg.contains("setOnLongClickListener")
        )

        println("MotionFenceFixture: $checks checks, $failures failures")
        if (failures > 0) {
            System.exit(1)
        } else {
            println("MOTIONFENCEFIXTURE PASS ($checks checks)")
        }
    }
}
