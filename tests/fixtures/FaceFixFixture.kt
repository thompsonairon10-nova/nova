package com.nova.agent

import java.io.File
import kotlin.system.exitProcess

/**
 * BUILD 29 LEG 3 — FACE FIX fixture (owner order,
 * 2026-12-02 14:29 EST; his words: "My logo the very
 * first one should only come out till the first message.
 * And the second one remove it. The chat bar should be
 * in the middle of the screen until I send the first
 * message").
 *
 * Pins, in the standing idiom (pure cores + source pins,
 * no Android runtime):
 *
 *  THE STATE RULE (NovaOpeningFace.state):
 *   - a fresh chat (on chat, empty): the first logo
 *     stands, the banner stands, the bar is centred, and
 *     the second logo (the banner's hero tile) is NOT
 *     built — it is built in NO state.
 *   - after the first message (on chat, not empty): the
 *     banner is gone, the bar stands at the bottom — and
 *     the first logo STILL STANDS: build 31
 *     §LOGO-OVER-FLOW (owner's 👍, 2026-12-02 20:49 EST)
 *     superseded build 29's retiring rule (gone from
 *     sight, seat held) — the mark now floats over the
 *     flow at all times in the chat, seat-hold retired.
 *     LogoFlowFixture carries that leg's full pins.
 *   - returning to a fresh chat restores the opening
 *     state whole — nothing latches.
 *   - off the chat screen: no logo, no held seat, no
 *     banner, no centred bar.
 *
 *  THE WIRING (source pins over the tree, args[1]):
 *   - NovaMainActivity carries NO logoTile call at all
 *     (its only call site was the banner's hero — the
 *     removal is total in the chat face; NovaLogin's own
 *     tile is a different screen and stands).
 *   - refreshOpeningFace decides through
 *     NovaOpeningFace.state and drives the mark through
 *     applyOpeningMark; show() drives it through the same
 *     seam; the under-logo zone's logoUp term reads the
 *     mark's seat standing (!= GONE), so the settled
 *     steps form never keys off the mark being drawn.
 *   - the banner still builds its "Nova AI" name and the
 *     greeting (his words: those stand as they are).
 */
object FaceFixFixture {
    private var checks = 0
    private var failures = 0

    private fun ok(cond: Boolean, name: String) {
        checks++
        if (cond) println("  ok $name") else { failures++; println("  FAIL $name") }
    }

    private fun src(tree: File, rel: String): String {
        val f = File(tree, rel)
        return if (f.isFile) f.readText() else ""
    }

    private fun stateChecks() {
        println("== the state rule ==")
        val fresh = NovaOpeningFace.state(onChat = true, chatEmpty = true)
        ok(fresh.opening, "a fresh chat is the opening state")
        ok(fresh.logoShown, "fresh chat: the first logo stands")
        ok(!fresh.logoSeatHeld, "fresh chat: the logo is drawn, not seat-held")
        ok(!fresh.heroBuilt, "fresh chat: the second logo (hero tile) is NOT built")
        ok(fresh.bannerShown, "fresh chat: the banner stands (name + greeting)")
        ok(fresh.barCentered, "fresh chat: the chat bar sits in the middle")

        val after = NovaOpeningFace.state(onChat = true, chatEmpty = false)
        ok(!after.opening, "after the first message the opening state is retired")
        // BUILD 31 §LOGO-OVER-FLOW re-pin (owner's 👍,
        // 2026-12-02 20:49 EST): build 29's retiring rule is
        // superseded — the floating mark stands at all times
        // in the chat, and the seat-hold is retired with it.
        // LogoFlowFixture carries the leg's full pins; these
        // two lines keep this fixture true to the same law.
        ok(after.logoShown, "after the first message the first logo STILL stands (build 31 §LOGO-OVER-FLOW — it floats over the flow)")
        ok(!after.logoSeatHeld, "after the first message the logo is drawn, not seat-held (the seat-hold is retired)")
        ok(!after.heroBuilt, "after the first message the second logo is still not built")
        ok(!after.bannerShown, "after the first message the banner is gone")
        ok(!after.barCentered, "after the first message the chat bar stands at the bottom")

        val back = NovaOpeningFace.state(onChat = true, chatEmpty = true)
        ok(back == fresh, "returning to a fresh chat restores the opening state whole (nothing latches)")

        val offEmpty = NovaOpeningFace.state(onChat = false, chatEmpty = true)
        ok(!offEmpty.logoShown && !offEmpty.logoSeatHeld && !offEmpty.bannerShown && !offEmpty.barCentered && !offEmpty.heroBuilt,
            "off the chat screen: no logo, no held seat, no banner, no centred bar")
        val offBusy = NovaOpeningFace.state(onChat = false, chatEmpty = false)
        ok(!offBusy.logoShown && !offBusy.logoSeatHeld && !offBusy.heroBuilt,
            "off the chat screen with messages: no logo, no held seat, no hero")
    }

    private fun wiringPins(tree: File) {
        println("== the wiring (source pins) ==")
        val main = src(tree, "project/src/com/nova/agent/NovaMainActivity.kt")
        ok(main.isNotEmpty(), "NovaMainActivity.kt read from the tree")
        ok(!main.contains("logoTile("), "NovaMainActivity builds NO logo tile (the banner's hero — the second logo — is removed whole)")
        ok(main.contains("NovaOpeningFace.state("), "the activity decides the opening face through NovaOpeningFace.state")
        ok(main.contains("applyOpeningMark("), "the mark is driven through the one applyOpeningMark seam")
        val refreshIdx = main.indexOf("private fun refreshOpeningFace")
        val refreshBody = if (refreshIdx >= 0) main.substring(refreshIdx, minOf(main.length, refreshIdx + 2600)) else ""
        ok(refreshBody.contains("applyOpeningMark(face)"), "refreshOpeningFace drives the mark from the state rule")
        ok(refreshBody.contains("face.barCentered"), "refreshOpeningFace drives the spacer (the bar's seat) from the state rule")
        ok(main.contains("headerMarkImg?.visibility != View.GONE"),
            "the under-logo zone keys off the mark's seat standing, not its being drawn (the steps form untouched)")
        ok(main.contains("\"Nova AI\""), "the banner still builds the Nova AI name (it stands as it is)")
        ok(main.contains("openingGreeting"), "the banner still builds the greeting (it stands as it is)")
        val face = src(tree, "project/src/com/nova/agent/NovaOpeningFace.kt")
        ok(face.isNotEmpty(), "NovaOpeningFace.kt stands in the tree")
        ok(face.contains("heroBuilt = false"), "the state rule pins the hero as never built")
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args.getOrElse(1) { "" })
        stateChecks()
        wiringPins(tree)
        println("FaceFixFixture: ${if (failures == 0) "ALL PASS" else "FAILURES"} ($checks checks, $failures failures)")
        if (failures > 0) exitProcess(1)
    }
}
