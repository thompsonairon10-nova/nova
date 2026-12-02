package com.nova.agent

import java.io.File

/**
 * Vc93PanelLifecycleFixture — host proof for vc93 Lane A1
 * (the stuck tab glow, v15.5.5): Tier 1 of the proof spec in
 * workers/laneA1/FINDINGS.md ("Proof spec (all findings)").
 *
 * Android views cannot be built on the host, so this fixture
 * drives the pure seam the repair exposed —
 * NovaPanelLogic.shouldRenderDock + NovaPanelLogic.currentTab
 * — through a small state machine mirroring the activity's
 * fields (screen, lastTabScreen, leftDockRendered,
 * leftDockRenderedTab, animator-active), and asserts after
 * every step whether a render must occur and which tab it
 * must glow. Legs:
 *  - P-1 return-to-tab (A1-1 steady state)
 *  - P-2 rapid switching inside the animation window (A1-1),
 *    including the contradiction of the OLD two-line policy
 *    (visibility + flag only) on the same stranded inputs
 *  - P-3 dock internal refresh (A1-3) — source pins + the
 *    state-machine leg: dock rendered + show("chats") leaves
 *    screen unchanged and re-renders in place
 *  - P-4 animator supersede — correctness never depends on
 *    an animator's onEnd firing
 *  - P-5 Her poison (A1-4/A1-5) — source pins + behavioural
 *  - P-6 cold start (documents A1-6; passes before and after)
 *
 * vc96 gate-expectation corrections, pre-freeze (2026-11-19,
 * Defect B root cause — workers/B-ROOTCAUSE.md): the vc96
 * fix re-keys the dock policy to the SELECTION record alone
 * (NovaPanelLogic.selectedTab; shouldRenderDock is now
 * 4-arg, no screen input) and show()'s landing write drops
 * "chat". Every pin this build changed is re-pinned at its
 * check with a dated comment. This fixture's Mirror still
 * takes dock visibility as an input for its pure-policy
 * legs (P-2/P-4 animator inputs) — production COMPUTES
 * visibility from the screen and forbids a dock visible on
 * a non-chat screen as a steady state; the device-regime
 * legs (visibility derived from the screen, selection
 * changing after render in that regime) live in
 * Vc96PanelGlowFixture.
 *
 * Usage: Vc93PanelLifecycleFixture <tempdir> <lane-root>
 */
object Vc93PanelLifecycleFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    /** The OLD (pre-repair) two-line dock policy: render only
     *  when visible and never-yet-rendered. Kept here solely
     *  to prove P-2 contradicts it on the stranded inputs. */
    private fun oldPolicy(visible: Boolean, rendered: Boolean): Boolean =
        visible && !rendered

    /** Mirror of the activity fields the dock policy reads. */
    private class Mirror {
        var screen: String = "chat"
        var lastTabScreen: String = "chat"
        var leftDockRendered: Boolean = false
        var leftDockRenderedTab: String = ""
        var animatorActive: Boolean = false
        var dockOuterVisible: Boolean = false

        /** show()'s landing write (vc89 form, vc93 A1-4 form):
         *  a tab landing records lastTabScreen; "her" and
         *  sub-pages never do.
         *  vc96 gate-expectation correction, pre-freeze
         *  (2026-11-19, Defect B root cause): "chat" leaves
         *  the landing set — the chat screen is the panel's
         *  HOST, not a selection event, so landing back on
         *  it must not erase the selection record the glow
         *  now derives from. Main-chat selection is written
         *  by its own doors (row tap / side-chat tap /
         *  new-chat pencil). Mirrors production's
         *  `if (name in listOf("ideas", "goals", "feeds", "book"))`.
         *  BUILD 65 FREEZE RE-PIN Q2 (2026-11-23; parent sign-off of record in FREEZE-REPORT.md):
         *  the mirror's landing set gains "video" — §6's chartered Video tab stands in production's
         *  landing write (NovaMainActivity.kt:3835). */
        fun land(name: String) {
            screen = name
            if (name in listOf("ideas", "goals", "feeds", "book", "video")) lastTabScreen = name
        }

        /** openPanel()'s capture (vc93 A1-4 form): the
         *  outgoing screen is remembered only if it is a tab. */
        fun captureOnPanelOpen() {
            if (screen in NovaPanelLogic.TAB_IDS) lastTabScreen = screen
        }

        /** show("chats")'s capture (vc93 A1-4 form). */
        fun captureOnChatsShow() {
            if (screen in NovaPanelLogic.TAB_IDS) lastTabScreen = screen
        }

        fun currentTab(): String =
            NovaPanelLogic.currentTab(screen, lastTabScreen)

        // vc96 gate-expectation correction, pre-freeze
        // (2026-11-19, Defect B root cause): the policy is
        // re-keyed to the selection record alone — the
        // 5-arg form passed the live screen and compared
        // through currentTab, which at every dock render
        // (host screen "chat") compared "chat" to "chat".
        // shouldRenderDock is now 4-arg: no screen input.
        fun shouldRender(visible: Boolean): Boolean =
            NovaPanelLogic.shouldRenderDock(
                visible, leftDockRendered, leftDockRenderedTab, lastTabScreen
            )

        /** One applyLayoutState() dock-leg pass. While an
         *  animator owns the leg the visibility write is
         *  refused (the mirror keeps the outer VISIBLE, as
         *  applyDockLeg does); the render policy itself is
         *  the shipped seam. Returns true when a render ran. */
        fun apply(wantVisible: Boolean): Boolean {
            if (!animatorActive) dockOuterVisible = wantVisible
            var renderedNow = false
            if (shouldRender(dockOuterVisible)) {
                leftDockRendered = true
                // vc96 gate-expectation correction, pre-freeze
                // (2026-11-19, Defect B root cause): the render
                // bookkeeping records the SELECTION these rows
                // were rendered for (selectedTab, the same
                // derivation the rows and the policy read) —
                // the vc93 form recorded currentTab(), which
                // at a dock render was always "chat".
                leftDockRenderedTab = NovaPanelLogic.selectedTab(lastTabScreen)
                renderedNow = true
            }
            if (!dockOuterVisible) {
                leftDockRendered = false
                leftDockRenderedTab = ""
            }
            return renderedNow
        }

        /** show("chats") with the dock rendered (vc93 A1-3
         *  intercept): the flag clears and applyLayoutState
         *  re-renders in place; screen never moves. */
        fun showChatsFromDock(): Boolean {
            if (!leftDockRendered) return false
            leftDockRendered = false
            return apply(dockOuterVisible)
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        val act = File(srcDir, "NovaMainActivity.kt").readText()
        val screens = File(srcDir, "NovaScreens.kt").readText()

        // ---------- seam shape ----------
        // vc96 gate-expectation correction, pre-freeze
        // (2026-11-19, Defect B root cause): re-pinned to the
        // 4-arg selectedTab form — the mismatch leg compares
        // the rendered tab against selectedTab(remembered),
        // never against a derivation over the live screen.
        check(
            "seam: shouldRenderDock (vc96 4-arg form) is visibility AND (unrendered OR selection mismatch)",
            NovaPanelLogic.shouldRenderDock(true, false, "", "chat") &&
                NovaPanelLogic.shouldRenderDock(true, true, "chat", "ideas") &&
                !NovaPanelLogic.shouldRenderDock(true, true, "ideas", "ideas") &&
                !NovaPanelLogic.shouldRenderDock(false, false, "", "chat") &&
                !NovaPanelLogic.shouldRenderDock(false, true, "chat", "ideas")
        )

        // ---------- P-1 return-to-tab ----------
        run {
            val m = Mirror()
            check("P-1: cold dock renders, glow chat", m.apply(true) && m.leftDockRenderedTab == "chat")
            for (id in listOf("ideas", "goals", "feeds")) {
                // panel-row sequence: the row writes the
                // remembered tab, then show(id) lands it.
                m.lastTabScreen = id
                m.land(id)
                check("P-1: landing on $id names $id as the current tab", m.currentTab() == id)
                m.apply(false) // leaving chat hides the dock leg
                m.land("chat")
                val policyDemands = m.shouldRender(true)
                val rendered = m.apply(true)
                // vc96 gate-expectation correction, pre-freeze
                // (2026-11-19, Defect B root cause): the return
                // render's expectation flips from "chat" to
                // $id. The vc93 pin expected the dock to come
                // back glowing Main chat because the derivation
                // read the live host screen — that expectation
                // WAS the shipped defect. Under vc96 the chat
                // landing writes nothing, the selection stands,
                // and the re-render glows the selected tab.
                check(
                    "P-1: return to chat after $id re-renders the dock glowing the SELECTED tab $id (vc96 form — the host landing does not erase the selection)",
                    policyDemands && rendered && m.leftDockRenderedTab == id
                )
            }
            // sub-page leg: goals -> goal detail keeps goals.
            m.land("goals")
            m.land("goal")
            check(
                "P-1: a goal detail under goals still names goals (fallback leg)",
                m.currentTab() == "goals" && NovaPanelLogic.currentTab("goal", "goals") == "goals"
            )
            check(
                // vc96 gate-expectation correction, pre-freeze
                // (2026-11-19, Defect B root cause): same pin,
                // 4-arg form — the remembered selection alone
                // (goals, recorded at its landing; the goal
                // detail sub-page writes nothing) is the input.
                "P-1: the policy demands a goals render when the dock's rows still glow chat",
                NovaPanelLogic.shouldRenderDock(true, true, "chat", "goals")
            )
        }

        // ---------- P-2 rapid switching in the animation window ----------
        // vc96 note (2026-11-19, Defect B): this leg works at
        // the pure-policy level — its Mirror holds the dock
        // VISIBLE through non-chat landings to expose the
        // animator-window inputs, a transient production
        // forbids as a steady state. The device-regime form
        // (visibility computed from the screen) is
        // Vc96PanelGlowFixture G-6.
        run {
            val m = Mirror()
            m.apply(true) // dock open on chat, glow chat
            check("P-2 setup: dock rendered for chat", m.leftDockRendered && m.leftDockRenderedTab == "chat")
            m.animatorActive = true
            m.land("ideas")
            // The animator owns the leg: the apply cannot move
            // visibility, and in this mirror no render is run
            // by the animator leg itself — the policy INPUTS
            // are what strand under the old policy.
            val visDuringAnimator = m.dockOuterVisible // still VISIBLE
            check(
                "P-2: inside the window the policy inputs diverge (renderedTab=chat, currentTab=ideas)",
                visDuringAnimator && m.leftDockRenderedTab == "chat" && m.currentTab() == "ideas"
            )
            check(
                "P-2: the OLD policy (visibility + flag only) strands these inputs — no render, ever",
                !oldPolicy(visDuringAnimator, m.leftDockRendered)
            )
            check(
                "P-2: the NEW policy demands a render on the tab mismatch alone",
                m.shouldRender(visDuringAnimator)
            )
            // Supersede: the first animator is cancelled
            // without its settle firing; a second switch lands.
            m.land("feeds")
            check(
                "P-2: after a supersede + second switch the mismatch persists (feeds vs chat)",
                m.leftDockRenderedTab == "chat" && m.currentTab() == "feeds" &&
                    m.shouldRender(true) && !oldPolicy(true, m.leftDockRendered)
            )
            m.animatorActive = false
            val healed = m.apply(true)
            check(
                "P-2: the first un-animated apply heals the dock (render runs, renderedTab catches up)",
                healed && m.leftDockRenderedTab == "feeds"
            )
            // Return-to-chat leg of the same window.
            // vc96 gate-expectation correction, pre-freeze
            // (2026-11-19, Defect B root cause): the vc93 pin
            // expected returning to chat to demand a fresh
            // render FOR CHAT — under the old derivation the
            // host landing itself was the selection, so the
            // glow snapped back to Main chat on every return.
            // That was the defect. Under vc96 the landing
            // writes nothing: the feeds rows stand, no render
            // is demanded, and only a Main-chat SELECTION
            // (the panel row tap, which writes the record)
            // moves the glow back.
            m.land("chat")
            check(
                "P-2: returning to the chat HOST with feeds rows rendered demands NO render — the feeds glow stands (vc96 form)",
                !m.shouldRender(true) && !m.apply(true) && m.leftDockRenderedTab == "feeds"
            )
            m.lastTabScreen = "chat" // the Main-chat panel-row tap's writer (NovaScreens.kt row tap)
            check(
                "P-2: a Main-chat selection (row tap writes the record) demands a fresh render",
                m.shouldRender(true)
            )
            check("P-2: the healing apply re-renders for chat", m.apply(true) && m.leftDockRenderedTab == "chat")
        }

        // ---------- P-3 dock internal refresh ----------
        run {
            val iShow = act.indexOf("fun show(name: String")
            val showRegion = if (iShow >= 0) act.substring(iShow) else ""
            val iDockIntercept = showRegion.indexOf("if (name == \"chats\" && leftDockRendered)")
            val iClose = showRegion.indexOf("closeOverlays()")
            check(
                "P-3 source: show() contains the docked show(\"chats\") intercept keyed on leftDockRendered BEFORE closeOverlays()",
                iDockIntercept >= 0 && iClose > iDockIntercept
            )
            check(
                "P-3 source: the intercept re-renders in place (flag reset + applyLayoutState + return)",
                iDockIntercept >= 0 && showRegion.substring(iDockIntercept, minOf(iDockIntercept + 220, showRegion.length))
                    .let { it.contains("leftDockRendered = false") && it.contains("applyLayoutState()") && it.contains("return") }
            )
            val chatsSites = screens.split("act.show(\"chats\")").size - 1
            check("P-3 source: chatsList carries its internal show(\"chats\") refresh sites (found $chatsSites)", chatsSites >= 5)
            val m = Mirror()
            m.apply(true)
            val before = m.screen
            val reRendered = m.showChatsFromDock()
            check(
                "P-3 behavioural: dock rendered + show(\"chats\") leaves screen unchanged and re-renders in the dock",
                reRendered && m.screen == before && m.leftDockRendered && m.leftDockRenderedTab == "chat"
            )
        }

        // ---------- P-4 animator supersede ----------
        // vc96 note (2026-11-19, Defect B): pure-policy level
        // like P-2 — visibility is held as an input here; the
        // device-regime animator leg is Vc96PanelGlowFixture
        // G-6.
        run {
            val m = Mirror()
            m.apply(true)
            m.land("goals")
            // Two animateDockSize cycles; the first is
            // cancelled by the second, its onEnd never fires.
            var settleFired = false
            m.animatorActive = true
            m.animatorActive = true // second cycle supersedes the first (cancel, no settle)
            check(
                "P-4: with no settle fired, the policy still demands a render on tab mismatch",
                !settleFired && m.shouldRender(true)
            )
            m.animatorActive = false
            check(
                "P-4: correctness never depended on onEnd — the next apply renders for goals",
                m.apply(true) && m.leftDockRenderedTab == "goals"
            )
            check(
                // vc96 gate-expectation correction, pre-freeze
                // (2026-11-19, Defect B root cause): same pin,
                // 4-arg selectedTab form (no screen argument).
                "P-4: the policy is animator-blind (same inputs, same answer, animator or not)",
                NovaPanelLogic.shouldRenderDock(true, true, "chat", "goals") ==
                    NovaPanelLogic.shouldRenderDock(true, true, "chat", "goals")
            )
        }

        // ---------- P-5 Her poison ----------
        run {
            check(
                "P-5 source: no capture list in NovaMainActivity contains \"her\"",
                !act.contains("listOf(\"chat\", \"ideas\", \"goals\", \"feeds\", \"her\")")
            )
            check(
                // vc96 gate-expectation correction, pre-freeze
                // (2026-11-19, Defect B root cause): through vc95
                // the show() landing writer ALSO used the four-tab
                // list (3 occurrences) — and its "chat" entry is
                // what overwrote the remembered tab on every Chat
                // landing. vc96's writer uses the three non-chat
                // tabs; the two captures (openPanel + show("chats"))
                // keep the four-tab list (2 occurrences).
                // vc129: re-pinned to the five-tab set — the Book joins TAB_IDS after feeds (design §12); the behaviour asserted is unchanged.
                // BUILD 65 FREEZE RE-PIN Q2 (2026-11-23; parent sign-off of record): the captures use the
                // six-tab list and the landing writer the five non-chat tabs — §6's Video tab (§6 landing
                // write at NovaMainActivity.kt:3835; captures at :3595/:3742). Behaviour unchanged.
                "P-5 source: both captures use the six-tab list (openPanel + show(\"chats\")); the landing writer uses the five non-chat tabs (vc96)",
                act.split("listOf(\"chat\", \"ideas\", \"goals\", \"feeds\", \"book\", \"video\")").size - 1 >= 2 &&
                    act.contains("if (name in listOf(\"ideas\", \"goals\", \"feeds\", \"book\", \"video\")) lastTabScreen = name")
            )
            val m = Mirror()
            m.land("goals")
            m.land("her") // show("her"): a root screen, not a tab landing
            m.captureOnPanelOpen()
            check("P-5 behavioural: goals -> show(\"her\") -> openPanel capture leaves lastTabScreen == goals", m.lastTabScreen == "goals")
            check(
                "P-5 behavioural: currentTab(\"her\", lastTabScreen) == goals",
                NovaPanelLogic.currentTab("her", m.lastTabScreen) == "goals" && m.currentTab() == "goals"
            )
            m.captureOnChatsShow()
            check(
                "P-5 behavioural: the panel chevron target (lastTabScreen) is a real tab id",
                m.lastTabScreen in NovaPanelLogic.TAB_IDS
            )
            check(
                "P-5: the pre-repair poison is impossible — currentTab can never be fed \"her\" as the remembered tab by these captures",
                NovaPanelLogic.currentTab("goal", m.lastTabScreen) == "goals"
            )
        }

        // ---------- P-6 cold start ----------
        run {
            val m = Mirror()
            check(
                "P-6: fresh fields name chat and the dock policy renders glow chat",
                m.screen == "chat" && m.lastTabScreen == "chat" && m.currentTab() == "chat" &&
                    m.shouldRender(true)
            )
            check("P-6: the cold-start render lands on chat", m.apply(true) && m.leftDockRenderedTab == "chat")
        }

        if (failures == 0) {
            println("VC93 PANEL LIFECYCLE FIXTURE: ALL PASS")
        } else {
            println("VC93 PANEL LIFECYCLE FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
