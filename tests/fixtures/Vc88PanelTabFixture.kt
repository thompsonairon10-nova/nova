package com.nova.agent

import java.io.File

/**
 * vc88 Changes 10 + 11 fixture — owner orders 2026-11-18
 * 14:18–14:22 EST (defect report from his v15.5.0 side-panel
 * screenshot + "Fix it in this build"):
 *
 * CHANGE 10 — in the side panel's TABS list the selected-tab
 * glow was STUCK on the first tab (Main chat) and the three
 * middle tabs (Ideas, Goals, Feeds) rendered dimmer than the
 * first. Root fixes pinned here:
 *  (a) the highlight derives from the tab he is ACTUALLY on —
 *      NovaPanelLogic.currentTab(screen, remembered): the
 *      live screen wins whenever it is a tab; the remembered
 *      tab is only the sub-page fallback; never hard-coded
 *      to the first entry. With each tab current in turn,
 *      exactly that tab is the highlight.
 *  (b) HARD REQUIREMENT (his words, 14:22 EST): "Make sure
 *      the 3 tabs get the same color of the other ones u
 *      see" — every panel row (the four tabs AND Share chat
 *      AND Call) carries IDENTICAL text/icon colour values
 *      (drawerInk, full ink). The muted branch for
 *      unselected tab rows is struck; the halo is the ONLY
 *      difference the current row carries. The colour
 *      EQUALITY is pinned, not just the highlight movement.
 *  (c) the bottom tab bar was checked for the same
 *      stuck-highlight class: it derives `active` from the
 *      live screen and renderTabs() is called by show() —
 *      sound, pinned as the audit result.
 *
 * CHANGE 11 — tap-outside-to-dismiss: with the slide-over
 * panel open, tapping the exposed chat beside it closes the
 * panel too (his standing panel law, 2026-11-16). Verified
 * present in vc87's openPanel (the scrim over the exposed
 * area carries the close) — pinned here, no code change.
 *
 * vc89 Change 4 extension (owner device report 2026-11-18
 * 17:06 EST, v15.5.1 — the glow STILL stuck on the first
 * tab): the vc88 pins above proved the derivation seam, but
 * the seam's remembered input was stale on device —
 * lastTabScreen was written only at panel-open time, so a
 * tab switch never refreshed it and the fallback leg lit
 * "chat" forever. The vc89 section at the bottom pins the
 * root: the landing itself (show) and the row tap now
 * record the remembered tab.
 *
 * vc205 (RP-113-2 pre-freeze re-pin, 2026-11-30): the panel's
 * TABS section — the rows Changes 10/89 audited — is REMOVED
 * whole by the owner's direct order. The legs whose subject
 * was the row (the chatsList derivation pin, the (b) colour
 * legs, the row-tap writer pin) are re-pinned below to the
 * absence truth in this fixture's correction form. The pure
 * seams stand untouched: currentTab (kept), selectedTab (the
 * dock's live derivation), TAB_IDS, and Change 11's scrim
 * legs — the owner's vc205 order is the same tap-outside law
 * Change 11 pinned.
 *
 * Usage: Vc88PanelTabFixture <tempdir> <lane-root>
 */
object Vc88PanelTabFixture {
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
        val screens = src("project/src/com/nova/agent/NovaScreens.kt")
        val act = src("project/src/com/nova/agent/NovaMainActivity.kt")

        // ---------- (a) the highlight follows the actual tab ----------
        for (id in NovaPanelLogic.TAB_IDS) {
            check(
                "vc88 change10: with '$id' current, the panel highlight is '$id' (whatever was remembered before)",
                NovaPanelLogic.currentTab(id, "chat") == id &&
                    NovaPanelLogic.currentTab(id, "feeds") == id
            )
        }
        check(
            "vc88 change10: on a sub-page (goal detail) the highlight falls back to the remembered tab",
            NovaPanelLogic.currentTab("goal", "ideas") == "ideas" &&
                NovaPanelLogic.currentTab("person", "goals") == "goals"
        )
        check(
            "vc88 change10: no signal at all falls back to Main chat — the default, never a stuck relay",
            NovaPanelLogic.currentTab("goal", "bogus") == "chat"
        )
        // vc96 gate-expectation correction, pre-freeze
        // (2026-11-19, Defect B root cause —
        // workers/B-ROOTCAUSE.md §2.5): chatsList's derivation
        // is re-pinned from currentTab over the LIVE screen
        // to selectedTab over the selection record alone.
        // The live-screen leg was sound for the drawer /
        // full-page forms but pinned the DOCK's glow to Main
        // chat, because the dock renders only while its host
        // screen is "chat". The currentTab pure-function
        // checks above and below STAND — currentTab itself
        // is unchanged and still serves the drawer/page
        // derivations.
        check(
            // vc205 (RP-113-2): the chatsList derivation is
            // DELETED with the TABS section — no panelTab stands
            // to derive. selectedTab's surviving consumer is the
            // DOCK (renderLeftDock), pinned here in its place;
            // the currentTab pure legs above stand verbatim.
            "vc88 change10 (vc205 form): the panel derivation is deleted with the TABS section — no panelTab derivation stands in NovaScreens; selectedTab still derives the dock's rendered tab in the activity",
            !screens.contains("panelTab = NovaPanelLogic.selectedTab(act.lastTabScreen)") &&
                !screens.contains("panelTab = ") &&
                act.contains("leftDockRenderedTab = NovaPanelLogic.selectedTab(lastTabScreen)")
        )

        // ---------- (b) colour equality across ALL rows ----------
        // vc205 (RP-113-2): the tab row this section audited is
        // DELETED with the TABS section (owner order 2026-11-30).
        // The four legs below re-pin to the absence truth in this
        // fixture's correction form: with no tab rows standing,
        // no row can wear a second ink, a muted branch, or a
        // stuck halo — the equality the owner ordered in vc88 is
        // carried by the absence itself. tabRow stays sliced
        // (empty) so the section's shape is auditable.
        val rowStart = screens.indexOf("private fun panelTabRow")
        // vc94 gate-expectation correction, pre-freeze (Order 8,
        // 2026-11-19): panelActionRow — the tab row's old lower
        // bound — is DELETED with the panel's Share row; the tab
        // row is now bounded by panelSideChatRow.
        val rowEnd = screens.indexOf("private fun panelSideChatRow")
        val tabRow = if (rowStart >= 0 && rowEnd > rowStart) screens.substring(rowStart, rowEnd) else ""
        check(
            "vc88 change10 (vc205 form): the tab row is DELETED with the TABS section — no panelTabRow stands in NovaScreens",
            rowStart < 0 && tabRow.isEmpty() && !screens.contains("fun panelTabRow")
        )
        check(
            "vc88 change10 (vc205 form): NO muted branch remains to render a tab dimmer — the row that carried drawerMuted is gone",
            !screens.contains("fun panelTabRow") && tabRow.isEmpty()
        )
        check(
            "vc88 change10 / vc94 order 8 (vc205 form): panelActionRow stays deleted, and the tab row is deleted with it — no panel rows remain to wear any ink at all",
            !screens.contains("private fun panelActionRow") &&
                !screens.contains("private fun panelTabRow")
        )
        check(
            "vc88 change10 (vc205 form): the halo's last panel call site is gone with the row — no tabGlowHalo call stands in NovaScreens (the primitive stays defined in NovaUi)",
            !screens.contains("NovaUi.tabGlowHalo(")
        )
        check(
            "vc88 change10 (vc205 form): the filled-bubble icon treatment is gone with the row — no ic_tab_chat_filled switch stands in the panel",
            !screens.contains("ic_tab_chat_filled")
        )

        // ---------- (c) bottom tab bar: checked, sound ----------
        // vc92 gate-expectation correction (pre-freeze, audit
        // added item + D-12): the bottom tab bar this leg
        // audited was definition-only — renderTabs() always
        // no-opped (tabBar never assigned) — and Lane E
        // deleted it entire in vc92. No tab-bar class remains
        // to carry a stuck highlight; the live switcher is
        // the panel/dock, whose live-screen derivation the
        // change10 (b) legs above prove. The leg now pins
        // the absence: neither the bar nor its pattern returns.
        check(
            "vc88 change10 audit (vc92 form): no bottom tab bar remains to stick — renderTabs/tabBar deleted entire, and the old stuck-highlight pattern is absent with it",
            !act.contains("fun renderTabs") && !act.contains("val active = screen == id") && !act.contains("private var tabBar")
        )

        // ---------- Change 11: tap-outside-to-dismiss ----------
        check(
            "vc88 change11: the slide-over's scrim (the exposed chat area beside the panel) dismisses the panel on tap",
            act.contains("scrim.setOnClickListener { closePanel() }")
        )
        check(
            "vc88 change11: closePanel actually removes the drawer + scrim (a real dismissal, not a fade)",
            act.contains("fun closePanel()") && act.contains("removeView(drawer)") && act.contains("removeView(scrim)")
        )

        // ---------- vc89 Change 4: the remembered tab is recorded
        // at the LANDING, not only at panel-open ----------
        // Device root (v15.5.1): vc88's currentTab derivation was
        // sound, but its remembered input was written ONLY by the
        // panel-open captures (openPanel / show("chats")), whose
        // value predates the switch — a tab switch through the
        // panel rows or the bottom bar never refreshed it, so it
        // stayed "chat" and every fallback-leg render (the
        // full-page panel, screen "chats"; any sub-page) lit the
        // first tab forever. The pins below model the device
        // sequence against the NEW recording rule and pin the
        // writers by source shape.
        // vc96 gate-expectation correction, pre-freeze
        // (2026-11-19, Defect B root cause — §2.4 of the
        // report): show()'s landing write drops "chat" from
        // its set. Chat is the panel's HOST screen, not a
        // selection event — recording it at every return to
        // the host would erase the selection the glow now
        // derives from. Non-chat tab landings still record
        // at the landing; Main-chat selection is recorded by
        // its own doors (the panel row tap pinned below, the
        // side-chat tap, the new-chat pencil).
        // vc129: re-pinned to the five-tab set — the Book joins TAB_IDS after feeds (design §12); the behaviour asserted is unchanged.
        // BUILD 65 FREEZE RE-PIN Q2 (2026-11-23; gate-expectation fence, parent sign-off of record in
        // FREEZE-REPORT.md): the landing set is the five NON-CHAT tabs — §6's chartered Video tab joins
        // the landing write at NovaMainActivity.kt:3835; "chat" still excluded; behaviour unchanged.
        check(
            "vc89 change4 (vc96 form): show() records the remembered tab at every NON-CHAT tab landing (the landing is the writer, not the panel open; a chat-host landing writes nothing)",
            act.contains("if (name in listOf(\"ideas\", \"goals\", \"feeds\", \"book\", \"video\")) lastTabScreen = name")
        )
        check(
            // vc205 (RP-113-2): the panel row whose tap recorded
            // the switch is DELETED with the TABS section — its
            // writer died with it. The record's surviving writers
            // stand: show()'s landing write (pinned above) and the
            // two Main-chat doors in the kept panel — the
            // side-chat tap and the new-chat pencil, both writing
            // act.lastTabScreen = "chat" in NovaScreens.
            "vc89 change4 (vc205 form): the deleted row's writer is gone with it; the record's surviving writers stand — the side-chat tap and the new-chat pencil record the chat selection in NovaScreens",
            screens.split("act.lastTabScreen = \"chat\"").size - 1 >= 2
        )
        // The device sequence, modelled: he lands on Ideas (the
        // landing records remembered = "ideas" under the new
        // rule), then opens the FULL-PAGE panel — screen string
        // "chats", which never wins currentTab's first leg, so
        // the remembered value alone decides the glow.
        check(
            "vc89 change4: after landing on Ideas, the full-page panel (screen 'chats') lights Ideas through the remembered leg — on v15.5.1 the stale 'chat' lit Main chat here",
            NovaPanelLogic.currentTab("chats", "ideas") == "ideas" &&
                NovaPanelLogic.currentTab("chats", "goals") == "goals" &&
                NovaPanelLogic.currentTab("chats", "feeds") == "feeds" &&
                NovaPanelLogic.currentTab("chats", "chat") == "chat"
        )
        check(
            "vc89 change4: from a sub-page under a tab (goal detail), the panel lights that tab through the remembered leg the landing recorded",
            NovaPanelLogic.currentTab("goal", "goals") == "goals" &&
                NovaPanelLogic.currentTab("person", "ideas") == "ideas"
        )
        check(
            "vc89 change4: with each tab landed on in turn, exactly that tab is the panel highlight on the next panel build (no tab is stuck, none is skipped)",
            NovaPanelLogic.TAB_IDS.all { id ->
                NovaPanelLogic.currentTab("chats", id) == id &&
                    NovaPanelLogic.currentTab(id, "chat") == id
            }
        )

        if (failures > 0) {
            println("VC88-PANELTAB: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC88-PANELTAB: ALL PASS")
    }
}
