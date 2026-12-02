package com.nova.agent

import java.io.File

/**
 * Vc96PanelGlowFixture — host proof for vc96 Defect B
 * (the panel tab glow still stuck on Main chat on device,
 * owner's verdict on v15.5.7: "The glow is still there").
 * Design of record: workers/B-ROOTCAUSE.md §3.
 *
 * Root cause in one line: the vc93 dock policy compared
 * through NovaPanelLogic.currentTab(screen, remembered),
 * whose live-screen leg wins whenever the screen is a tab —
 * and the dock, the only panel form reachable on device,
 * renders ONLY while its host screen is "chat". So at every
 * dock render the derived tab was "chat" by construction,
 * the mismatch leg compared "chat" to "chat" forever, and
 * the selection record (lastTabScreen) could never move the
 * glow. The vc93 fixture passed anyway because its Mirror
 * took dock visibility as an exogenous input and held the
 * dock VISIBLE on non-chat screens — a steady state
 * production forbids (applyLayoutState computes visibility
 * from the screen and resets the render bookkeeping off
 * chat).
 *
 * The vc96 fix: the glow derives from the SELECTION record
 * alone — NovaPanelLogic.selectedTab(remembered) — in the
 * rows (NovaScreens.chatsList), in the dock policy
 * (shouldRenderDock, now 4-arg: no screen input) and in the
 * render bookkeeping write; and show()'s landing write no
 * longer records "chat" (the chat host is not a selection
 * event — Main-chat selection is written by its own doors:
 * the panel row tap, the side-chat tap, the new-chat
 * pencil).
 *
 * Android views cannot be built on the host, so this
 * fixture drives the shipped pure seams —
 * NovaPanelLogic.selectedTab + NovaPanelLogic
 * .shouldRenderDock — through a Mirror of the activity's
 * fields whose apply() COMPUTES dock visibility from the
 * screen, exactly as production does. It never passes
 * visibility in. Legs:
 *  - G-1 cold start
 *  - G-2 every tab follows (the regression leg)
 *  - G-3 selection change after initial render, dock open
 *  - G-4 rapid switching settles on the last selection
 *  - G-5 dock close/reopen follows the selection
 *  - G-6 animator window heals by the settle apply
 *  - G-7 process recreation resets the selection (initialisers)
 *  - G-8 legacy negative leg: the shipped currentTab
 *    derivation yields "chat" for ideas/goals/feeds in the
 *    G-2 sequence — why the old glow could not follow
 *  - G-9 source pins
 *
 * Usage: Vc96PanelGlowFixture <tempdir> <lane-root>
 */
object Vc96PanelGlowFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    /** Mirror of the production fields the dock glow path
     *  reads, plus [glowRow] — the row the last render lit,
     *  which in production is exactly the panelTab the rows
     *  were built with (NovaScreens.kt:514 derivation,
     *  :659/:668 halo paint). */
    private class Mirror {
        var screen: String = "chat"
        var lastTabScreen: String = "chat"
        var dockOpen: Boolean = false
        var dockOuterVisible: Boolean = false
        var leftDockRendered: Boolean = false
        var leftDockRenderedTab: String = ""
        var animatorActive: Boolean = false
        var glowRow: String = ""

        /** One applyLayoutState() dock-leg pass, structured
         *  as production (NovaMainActivity.kt:4835/4850/
         *  4853-4856/4926): visibility is COMPUTED from the
         *  screen — wantVisible = on the chat host AND the
         *  layout state says the dock is open; while a dock
         *  animator owns the leg the visibility write is
         *  refused (applyDockLeg); then the shipped policy
         *  seam decides the render, the render records the
         *  SELECTION it rendered for, and a GONE dock resets
         *  its render bookkeeping. Returns true when a
         *  render ran. */
        fun apply(): Boolean {
            val wantVisible = screen == "chat" && dockOpen
            if (!animatorActive) dockOuterVisible = wantVisible
            var renderedNow = false
            if (NovaPanelLogic.shouldRenderDock(
                    dockOuterVisible, leftDockRendered, leftDockRenderedTab, lastTabScreen
                )
            ) {
                leftDockRendered = true
                leftDockRenderedTab = NovaPanelLogic.selectedTab(lastTabScreen)
                glowRow = NovaPanelLogic.selectedTab(lastTabScreen)
                renderedNow = true
            }
            if (!dockOuterVisible) {
                leftDockRendered = false
                leftDockRenderedTab = ""
            }
            return renderedNow
        }

        /** show()'s landing under the vc96 writers
         *  (NovaMainActivity.kt:3063 form): a non-chat tab
         *  landing records the selection; landing back on
         *  the chat HOST writes nothing — the record stands.
         *  Every landing is followed by apply() (show()
         *  applies at NovaMainActivity.kt:3090). */
        fun land(name: String): Boolean {
            screen = name
            // BUILD 65 FREEZE RE-PIN Q2 (2026-11-23; parent sign-off of record in FREEZE-REPORT.md):
            // the mirror's landing set gains "video" — §6's chartered Video tab stands in production's
            // landing write (NovaMainActivity.kt:3835).
            if (name in listOf("ideas", "goals", "feeds", "book", "video")) lastTabScreen = name
            return apply()
        }

        /** The panel-row tap (NovaScreens.kt:728/:737 +
         *  navigation): the tap writes the selection for
         *  EVERY row, "chat" included, then show() lands on
         *  that tab (Main chat lands on the chat host). */
        fun tapRow(id: String): Boolean {
            lastTabScreen = id
            return land(if (id == "chat") "chat" else id)
        }

        /** toggleDockPanel: flip the layout state's LEFT
         *  open flag, then apply. */
        fun toggleDock(open: Boolean): Boolean {
            dockOpen = open
            return apply()
        }
    }

    /** The SHIPPED (pre-vc96) glow derivation, kept here
     *  solely for the G-8 negative leg: the dock's rows were
     *  derived through currentTab over the live screen. */
    private fun legacyGlow(screen: String, remembered: String): String =
        NovaPanelLogic.currentTab(screen, remembered)

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        val act = File(srcDir, "NovaMainActivity.kt").readText()
        val screens = File(srcDir, "NovaScreens.kt").readText()

        // ---------- seam shape ----------
        check(
            "seam: selectedTab reads the selection record alone (a tab id stands, anything else falls back to chat)",
            NovaPanelLogic.TAB_IDS.all { NovaPanelLogic.selectedTab(it) == it } &&
                NovaPanelLogic.selectedTab("bogus") == "chat" &&
                NovaPanelLogic.selectedTab("") == "chat"
        )
        check(
            "seam: shouldRenderDock (4-arg, no screen input) is visibility AND (unrendered OR selection mismatch)",
            NovaPanelLogic.shouldRenderDock(true, false, "", "chat") &&
                NovaPanelLogic.shouldRenderDock(true, true, "chat", "ideas") &&
                !NovaPanelLogic.shouldRenderDock(true, true, "ideas", "ideas") &&
                !NovaPanelLogic.shouldRenderDock(false, false, "", "chat") &&
                !NovaPanelLogic.shouldRenderDock(false, true, "chat", "ideas") &&
                !NovaPanelLogic.shouldRenderDock(true, true, "chat", "bogus")
        )

        // ---------- G-1 cold start ----------
        run {
            val m = Mirror()
            val rendered = m.toggleDock(true)
            check(
                "G-1 cold start: fresh fields + persisted dock open renders, glow on Main chat",
                rendered && m.dockOuterVisible && m.leftDockRendered &&
                    m.glowRow == "chat" && m.leftDockRenderedTab == "chat"
            )
        }

        // ---------- G-2 every tab follows ----------
        run {
            val m = Mirror()
            m.toggleDock(true)
            for (id in NovaPanelLogic.TAB_IDS) {
                m.tapRow(id)
                // Back: return to the chat host. The landing
                // writes nothing, so the selection stands and
                // the dock's re-render must glow the tab he
                // selected — for EVERY tab, not just chat.
                m.land("chat")
                check(
                    "G-2 every tab follows: select $id, Back to the chat host — dock rendered, glow on $id",
                    m.dockOuterVisible && m.leftDockRendered &&
                        m.glowRow == id && m.leftDockRenderedTab == id
                )
            }
        }

        // ---------- G-3 selection change after initial render, dock open ----------
        run {
            val m = Mirror()
            m.toggleDock(true)
            m.tapRow("goals")
            m.land("chat")
            check(
                "G-3 setup: dock open, rows already rendered glowing goals",
                m.leftDockRendered && m.glowRow == "goals" && m.leftDockRenderedTab == "goals"
            )
            // He taps Main chat IN the open dock: the tap
            // writes the selection, show("chat") self-lands,
            // and the apply inside that landing must
            // re-render IN PLACE on the mismatch — the glow
            // moves while the panel stays up.
            val reRendered = m.tapRow("chat")
            check(
                "G-3 selection change after initial render: Main-chat tap re-renders in place, glow moves to chat, panel stays up",
                reRendered && m.dockOuterVisible &&
                    m.glowRow == "chat" && m.leftDockRenderedTab == "chat"
            )
        }

        // ---------- G-4 rapid switching ----------
        run {
            val m = Mirror()
            m.toggleDock(true)
            val r1 = m.tapRow("ideas")
            val r2 = m.tapRow("feeds")
            val r3 = m.tapRow("goals")
            // No extra applies between the taps — only the
            // applies show() itself performs (inside land).
            // Off the chat host the dock is GONE, so none of
            // the intermediate landings can render.
            check(
                "G-4 rapid switching: no intermediate landing renders (dock is GONE off the chat host)",
                !r1 && !r2 && !r3
            )
            val settled = m.land("chat")
            check(
                "G-4 rapid switching: Back to the host, the final apply renders and settles on the LAST selection (goals)",
                settled && m.glowRow == "goals" && m.leftDockRenderedTab == "goals"
            )
            check(
                "G-4 rapid switching: steady state — one more apply renders nothing",
                !m.apply() && m.glowRow == "goals" && m.leftDockRenderedTab == "goals"
            )
        }

        // ---------- G-5 close/reopen ----------
        run {
            val m = Mirror()
            m.toggleDock(true)
            m.tapRow("feeds")
            m.land("chat")
            check("G-5 setup: selection feeds, glow feeds", m.glowRow == "feeds")
            val closedRender = m.toggleDock(false)
            check(
                "G-5 close: dock GONE and render bookkeeping reset, no render on close",
                !closedRender && !m.dockOuterVisible &&
                    !m.leftDockRendered && m.leftDockRenderedTab == ""
            )
            val reopened = m.toggleDock(true)
            check(
                "G-5 reopen: render runs and the glow follows the standing selection (feeds)",
                reopened && m.glowRow == "feeds" && m.leftDockRenderedTab == "feeds"
            )
            // Switch the selection, then close/reopen again:
            // the reopen must follow the NEW selection.
            m.tapRow("ideas")
            m.land("chat")
            m.toggleDock(false)
            val reopened2 = m.toggleDock(true)
            check(
                "G-5 reopen after switching selection: glow follows the new selection (ideas)",
                reopened2 && m.glowRow == "ideas" && m.leftDockRenderedTab == "ideas"
            )
        }

        // ---------- G-6 animator window ----------
        run {
            val m = Mirror()
            m.toggleDock(true)
            check("G-6 setup: dock open, glow chat", m.glowRow == "chat" && m.dockOuterVisible)
            m.animatorActive = true
            m.tapRow("goals")
            // Inside the window the visibility write is
            // refused, as production's applyDockLeg refuses
            // it: the dock stays (transiently) VISIBLE on the
            // goals screen instead of going GONE.
            check(
                "G-6 animator window: the visibility write is refused while the animator owns the leg (dock still visible off-host)",
                m.screen == "goals" && m.dockOuterVisible
            )
            m.land("chat")
            m.animatorActive = false
            // The settle apply (the animator's onEnd
            // re-apply, NovaMainActivity.kt:4748). The policy
            // is animator-blind, so the healing render may
            // already have fired on a window apply; what this
            // leg pins is that BY the settle apply the dock
            // has healed onto the live selection record —
            // correctness never depended on the settle firing
            // early, only on the final apply reading the
            // record.
            m.apply()
            check(
                "G-6 animator window heals at the settle apply: glow and bookkeeping on goals, dock visible on the chat host",
                m.dockOuterVisible && m.leftDockRendered &&
                    m.glowRow == "goals" && m.leftDockRenderedTab == "goals"
            )
            check(
                "G-6 animator window: steady state after the settle — one more apply renders nothing",
                !m.apply() && m.glowRow == "goals"
            )
        }

        // ---------- G-7 process recreation ----------
        run {
            // A fresh Mirror: every field at its production
            // initialiser (screen/lastTabScreen "chat",
            // NovaMainActivity.kt:459/483); only the
            // persisted layout state says the dock was open.
            val m = Mirror()
            val rendered = m.toggleDock(true)
            check(
                "G-7 process recreation: fresh fields + persisted dock open renders glow chat (recreation resets the selection to Main chat, matching the field initialisers)",
                rendered && m.screen == "chat" && m.lastTabScreen == "chat" &&
                    m.glowRow == "chat" && m.leftDockRenderedTab == "chat"
            )
        }

        // ---------- G-8 legacy negative leg ----------
        run {
            val m = Mirror()
            m.toggleDock(true)
            for (id in listOf("ideas", "goals", "feeds")) {
                m.tapRow(id)
                m.land("chat")
                // The G-2 sequence under the SHIPPED
                // derivation: at the dock render the screen
                // is "chat", currentTab's live-screen leg
                // wins, and the legacy glow is "chat" no
                // matter what he selected — the shipped
                // failure, documented permanently. The new
                // glow on the same sequence follows (G-2).
                check(
                    "G-8 legacy negative: the shipped currentTab derivation yields \"chat\" for $id in the G-2 sequence (the new glow on the same sequence is $id)",
                    legacyGlow(m.screen, m.lastTabScreen) == "chat" && m.glowRow == id
                )
            }
        }

        // ---------- G-9 source pins ----------
        check(
            // vc205 (RP-113-3 pre-freeze re-pin, 2026-11-30): the
            // chatsList derivation is DELETED with the panel's
            // TABS section (owner order) — no panel glow stands to
            // derive. selectedTab's surviving consumer is the
            // dock, pinned by the next leg; the G-1..G-8 model
            // legs above stand on the same live seam.
            "G-9 source (vc205 form): the chatsList panel derivation is deleted with the TABS section — no panelTab derivation stands in NovaScreens",
            !screens.contains("panelTab = NovaPanelLogic.selectedTab(act.lastTabScreen)") &&
                !screens.contains("panelTab = ")
        )
        check(
            "G-9 source: the dock render write records the selection through the same derivation (NovaMainActivity.kt)",
            act.contains("leftDockRenderedTab = NovaPanelLogic.selectedTab(lastTabScreen)")
        )
        check(
            "G-9 source: the dock policy call passes lastTabScreen and NO screen argument (4-arg form)",
            act.contains("NovaPanelLogic.shouldRenderDock(outer.visibility == View.VISIBLE, leftDockRendered, leftDockRenderedTab, lastTabScreen)") &&
                !act.contains("NovaPanelLogic.shouldRenderDock(outer.visibility == View.VISIBLE, leftDockRendered, leftDockRenderedTab, screen")
        )
        check(
            // vc205 (RP-113-3): panelTabRow is DELETED with the
            // TABS section — its glow line is gone with it; no
            // tabGlowHalo call site stands in NovaScreens (the
            // primitive stays defined in NovaUi, uncalled).
            "G-9 source (vc205 form): panelTabRow's glow line is deleted with the row — no tabGlowHalo call stands in NovaScreens",
            !screens.contains("if (current) r.background = NovaUi.tabGlowHalo(act)") &&
                !screens.contains("NovaUi.tabGlowHalo(")
        )
        // vc129: re-pinned to the five-tab set — the Book joins TAB_IDS after feeds (design §12); the behaviour asserted is unchanged.
        // BUILD 65 FREEZE RE-PIN Q2 (2026-11-23; parent sign-off of record): the landing write is the
        // five NON-CHAT tabs — §6's Video tab joins it; "chat" still excluded. Behaviour unchanged.
        check(
            "G-9 source: show()'s landing write no longer contains \"chat\" in its tab list (the chat host is not a selection event)",
            act.contains("if (name in listOf(\"ideas\", \"goals\", \"feeds\", \"book\", \"video\")) lastTabScreen = name") &&
                !act.contains("if (name in listOf(\"chat\", \"ideas\", \"goals\", \"feeds\", \"book\", \"video\")) lastTabScreen = name")
        )
        check(
            "G-9 source: Main-chat selection is written by its own doors — the side-chat tap and the new-chat pencil each write act.lastTabScreen = \"chat\"",
            screens.split("act.lastTabScreen = \"chat\"").size - 1 >= 2
        )

        if (failures == 0) {
            println("VC96-PANEL-GLOW: ALL PASS")
        } else {
            println("VC96-PANEL-GLOW: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
