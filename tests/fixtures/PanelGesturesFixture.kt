// Panel gestures + TABS removal — BUILD 113 (vc205), the
// owner's word 2026-11-30 06:06/06:09 EST with his screenshot
// as the spec. Four changes, proven at their seams:
//   Leg 1 — THE PILL NEVER COVERS THE PANEL: the under-logo
//     step pill is a root child seated ABOVE the overlay host,
//     so it painted over the open drawer and its scrim. The
//     zone's drive in tickChrome now carries the overlay
//     stand-down (the jump pill's UI S-1 term): while any
//     overlay is up the pill does not show, and the stand-down
//     is a visibility override only — the hold stamps and the
//     shown line are NOT reset under it, so the pill returns
//     exactly as it stood when the panel closes. openPanel
//     hides the zone at once (no flash over the slide-in).
//     NovaUnderLogo.shouldShow's own three terms are unmoved.
//   Leg 2 — TAP THE CHAT PAGE CLOSES THE PANEL: the drawer's
//     scrim (the dimmed chat page beside the drawer) carries
//     its click → closePanel() wiring, added to the host
//     before the drawer so every point outside the drawer's
//     footprint lands on it. (The wiring stood in the shipped
//     code; this leg pins it so it cannot silently regress —
//     what stood in the tap's way at the top of the chat was
//     the pill itself, removed by Leg 1's stand-down.)
//   Leg 3 — SWIPE RIGHT BRINGS THE PANEL OUT: the pure
//     classifier (NovaPanelLogic.panelOpenSwipe) over a
//     gesture matrix, plus the wiring census: a never-
//     consuming OnItemTouchListener observer on the chat
//     thread (ensureChatRecycler), guarded to the chat
//     screen with no overlay up and the Sister panel closed.
//   Leg 4 — DRAWER CLOSE ⇒ PILL RESTORED: closePanel touches
//     no pill state (the restore rides the chrome tick's
//     normal drive the moment anyOverlayOpen() falls).
//   Leg 5 — THE TABS SECTION (vc210 §B RE-PIN, RP-210-5:
//     the section is RESTORED whole by the owner's steer,
//     reversing vc205's removal — this leg's four absence
//     pins flip to presence pins over the same seams: the
//     TABS caption, the reorder hint, the tab rows and
//     their builder, the reorder contract, the reorder
//     mode and the glow's panelTab stand again; the kept
//     drawer (title, SIDE CHATS, the back chevron's
//     selection record, the bottom row) and the kept
//     NovaPanelLogic contracts (selectedTab /
//     shouldRenderDock for the dock, tabLabel for the
//     self-drive) stand as before. Legs 1–4 are unmoved:
//     the vc205 panel legs stand exactly as proven.)
// Run: PanelGesturesFixture <tempdir> <treeRoot>

package com.nova.agent

import java.io.File

private var failures = 0
private var checks = 0

private fun ok(cond: Boolean, label: String) {
    checks++
    if (cond) println("  PASS  $label")
    else { failures++; println("  FAIL  $label") }
}

private fun slice(text: String, from: String, to: String): String {
    val a = text.indexOf(from)
    if (a < 0) return ""
    val b = text.indexOf(to, a + from.length)
    return if (b < 0) text.substring(a) else text.substring(a, b)
}

object PanelGesturesFixture {
    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        val srcRoot = File(tree, "project/src/com/nova/agent")
        val act = File(srcRoot, "NovaMainActivity.kt").readText()
        val screens = File(srcRoot, "NovaScreens.kt").readText()

        println("== Leg 1: the pill stands down while the panel is open ==")
        ok(
            NovaUnderLogo.shouldShow(true, true, true) &&
                !NovaUnderLogo.shouldShow(false, true, true) &&
                !NovaUnderLogo.shouldShow(true, false, true) &&
                !NovaUnderLogo.shouldShow(true, true, false),
            "the zone's own predicate is unmoved: chat + logo standing + a line, each term flipped hides it"
        )
        ok(
            act.contains("val overlayUp = anyOverlayOpen()") && act.contains(") && !overlayUp"),
            "tickChrome's zone drive carries the overlay stand-down: the show decision is gated on no overlay up"
        )
        ok(
            act.contains("if (!overlayUp) {"),
            "the stand-down preserves the pill's state: the stamp clear runs only when no overlay is up"
        )
        val openPanel = slice(act, "fun openPanel()", "fun closePanel()")
        ok(
            openPanel.contains("underLogoZone?.let { if (it.visibility != View.GONE) it.visibility = View.GONE }"),
            "openPanel hides the pill at once, so no pill flashes over the drawer's slide-in"
        )

        println("== Leg 2: tapping the chat page (the scrim) closes the panel ==")
        ok(
            openPanel.contains("scrim.setOnClickListener { closePanel() }"),
            "the scrim's tap is wired to the standing close door, closePanel()"
        )
        val scrimIdx = openPanel.indexOf("host.addView(scrim")
        val drawerIdx = openPanel.indexOf("host.addView(drawer")
        ok(
            scrimIdx >= 0 && drawerIdx > scrimIdx,
            "the scrim is hosted full-size under the drawer, so a tap anywhere outside the drawer lands on it"
        )

        println("== Leg 3: swipe right on the chat brings the panel out ==")
        ok(NovaPanelLogic.PANEL_SWIPE_MIN_DX_DP == 48, "the swipe threshold of record is 48dp")
        ok(NovaPanelLogic.panelOpenSwipe(200f, 0f, 100f), "a clean rightward swipe past the threshold opens")
        ok(NovaPanelLogic.panelOpenSwipe(200f, 60f, 100f), "a rightward swipe with a small vertical drift opens")
        ok(NovaPanelLogic.panelOpenSwipe(100f, 0f, 100f), "travel exactly at the threshold opens")
        ok(!NovaPanelLogic.panelOpenSwipe(50f, 0f, 100f), "a short rightward nudge does not open")
        ok(!NovaPanelLogic.panelOpenSwipe(-200f, 0f, 100f), "a leftward swipe does not open")
        ok(!NovaPanelLogic.panelOpenSwipe(10f, 300f, 100f), "a vertical scroll does not open")
        ok(!NovaPanelLogic.panelOpenSwipe(0f, 300f, 100f), "a pure vertical scroll does not open")
        ok(!NovaPanelLogic.panelOpenSwipe(150f, 150f, 100f), "a one-to-one diagonal does not open")
        ok(!NovaPanelLogic.panelOpenSwipe(200f, 100f, 100f), "an exactly two-to-one diagonal does not open — the rightward travel must dominate")
        val recycler = slice(act, "fun ensureChatRecycler", "Build one item's content view at bind time")
        ok(
            recycler.contains("addOnItemTouchListener") && recycler.contains("NovaPanelLogic.panelOpenSwipe("),
            "the chat thread carries the swipe observer, judged by the pure classifier"
        )
        ok(
            recycler.contains("!anyOverlayOpen()") && !recycler.contains("sisterPanelOpen") && recycler.contains("screen == \"chat\""),
            "the observer stands down off the chat screen and under any overlay (no Sister panel term — build 31 §PC-MESSAGE-OUT)"
        )
        ok(
            recycler.contains("swipeFired = true") && recycler.contains("openPanel()"),
            "a qualifying swipe fires the standing open door, once per touch stream"
        )

        println("== Leg 4: closing the drawer restores the pill ==")
        val closePanel = slice(act, "fun closePanel()", "Close every J6 overlay")
        ok(
            closePanel.isNotEmpty() && !closePanel.contains("underLogoZone"),
            "closePanel touches no pill state — the restore rides the chrome tick's normal drive"
        )
        ok(
            closePanel.contains("panelDrawer = null"),
            "the close nulls the drawer state up front, so the tick's overlay term falls at once"
        )

        println("== Leg 5: the TABS section is restored whole (vc210 §B, RP-210-5) ==")
        val chats = slice(screens, "fun chatsList", "One SIDE CHATS row")
        ok(
            screens.contains("fun panelTabRow") && chats.contains("panelTabRow(act, id, order)"),
            "the tab row builder and its call stand restored"
        )
        ok(
            chats.contains("panelCaption(act, inner, \"TABS\")") && screens.contains("You can reorder with a long press"),
            "the TABS heading and the reorder hint stand in the panel"
        )
        ok(
            screens.contains("\"tabOrder\"") && screens.contains("fun tabOrder(") &&
                screens.contains("fun moved(") && screens.contains("fun tabOrderArray("),
            "the reorder contract stands restored: the settings.tabOrder reader, tabOrder / moved / tabOrderArray"
        )
        ok(
            screens.contains("panelReorder: Boolean") && screens.contains("if (panelReorder)") &&
                screens.contains("panelTab = ") && screens.contains("panelTab: String"),
            "the reorder mode and the glow's panelTab state stand restored"
        )
        ok(
            chats.contains("panelCaption(act, inner, \"SIDE CHATS\")") && chats.contains("panelSideChatRow(act, c)") &&
                chats.contains("panelBottomRow(act)"),
            "the kept drawer stands: SIDE CHATS with its rows, and the bottom row"
        )
        ok(
            chats.contains("act.show(act.lastTabScreen)"),
            "the back chevron's selection-record landing stands (the record outlives the rows it once lit)"
        )
        val logic = slice(screens, "object NovaPanelLogic", "object NovaScreens")
        ok(
            logic.contains("fun selectedTab(") && logic.contains("fun shouldRenderDock(") && logic.contains("fun tabLabel("),
            "the kept NovaPanelLogic contracts stand: selectedTab + shouldRenderDock for the dock, tabLabel for the self-drive"
        )

        println("PanelGesturesFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
