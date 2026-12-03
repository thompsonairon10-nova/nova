package com.nova.agent

import java.io.File
import kotlin.system.exitProcess

/**
 * BUILD 31 §LOGO-OVER-FLOW fixture (owner's 👍 on the
 * preview artifact nova-logo-over-the-flow-tabs-out,
 * 2026-12-02 20:49 EST): her logo floats FIXED at the top
 * of the chat, OVER the steps and messages, the thread
 * flowing underneath it behind the fade scrim (the V14
 * scrim form), standing at ALL times in the chat — fresh
 * and running.
 *
 * The reconciliation this leg ships (named in the freeze
 * report): the floating mark SUPERSEDES build 29's
 * retiring rule (the mark no longer leaves at the first
 * message); 29's centred fresh-chat bar stands as
 * shipped; the banner's second logo stays removed;
 * §TOP-FLOAT does not fight — the steps bubble floats in
 * the same top zone under the same bar.
 *
 * Pins, in the standing idiom (pure cores + source pins,
 * no Android runtime):
 *
 *  THE STATE RULE (NovaOpeningFace.state):
 *   - on the chat screen the mark is SHOWN in both chat
 *     states — empty (fresh) and not empty (running);
 *   - the seat-hold is retired: logoSeatHeld is false in
 *     every state;
 *   - off the chat screen the mark is not shown (GONE, as
 *     show() has always driven it);
 *   - the second logo is built in NO state (heroBuilt
 *     false everywhere — no duplicate header logo);
 *   - 29's standing parts hold: the banner + centred bar
 *     key on the empty chat exactly as shipped.
 *
 *  BOTH STEPS-TOGGLE STATES: the mark's standing does not
 *  read the "Show her work live" toggle at all — the
 *  state rule's only inputs are (onChat, chatEmpty), and
 *  neither NovaOpeningFace nor the applyOpeningMark seam
 *  names the toggle's state (savedLive / workLive). The
 *  mark therefore stands identically with the steps rail
 *  in the chat and with it floated up top.
 *
 *  THE FLOAT ITSELF (source pins over the tree, args[1]):
 *   - the top bar seats at ROOT level over the column
 *     (vc216 §OVERLAY: root.addView(top, topLp), gravity
 *     TOP) — the mark's bar floats over the thread;
 *   - the V14 fade scrim stands in the thread host: a
 *     190dp TOP_BOTTOM gradient from the space ground to
 *     transparent, added above the thread;
 *   - the header mark is built ONCE (one ImageView seat,
 *     one headerMarkImg assignment) — no second header
 *     logo duplicates it;
 *   - the mark renders through the one applyOpeningMark
 *     seam, off NovaOpeningFace.state.
 */
object LogoFlowFixture {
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
        val running = NovaOpeningFace.state(onChat = true, chatEmpty = false)
        ok(fresh.logoShown, "fresh chat: the floating mark stands")
        ok(running.logoShown, "running chat: the floating mark STILL stands (over the steps and messages)")
        val all = listOf(
            fresh, running,
            NovaOpeningFace.state(onChat = false, chatEmpty = true),
            NovaOpeningFace.state(onChat = false, chatEmpty = false)
        )
        ok(all.none { it.logoSeatHeld }, "the seat-hold is retired: logoSeatHeld is false in every state")
        ok(all.none { it.heroBuilt }, "the second logo is built in NO state (no duplicate header logo)")
        ok(!NovaOpeningFace.state(onChat = false, chatEmpty = true).logoShown, "off the chat screen the mark is not shown")
        ok(!NovaOpeningFace.state(onChat = false, chatEmpty = false).logoShown, "off the chat screen (busy) the mark is not shown")
        ok(fresh.barCentered && fresh.bannerShown, "29's fresh face stands: banner + centred bar on the empty chat")
        ok(!running.barCentered && !running.bannerShown, "29's fresh face stands: banner gone + bar at the bottom once the chat runs")
    }

    private fun wiringPins(tree: File) {
        println("== the float (source pins) ==")
        val main = src(tree, "project/src/com/nova/agent/NovaMainActivity.kt")
        ok(main.isNotEmpty(), "NovaMainActivity.kt read from the tree")
        ok(main.contains("root.addView(top, topLp)"), "the top bar seats at root level, over the column (the float)")
        ok(main.contains("threadHost?.addView(scrim"), "the fade scrim stands in the thread host, above the thread")
        ok(main.contains("NovaUi.dp(this, 190)"), "the scrim stands at its V14 depth (190dp)")
        ok(main.contains("GradientDrawable.Orientation.TOP_BOTTOM"), "the scrim is the V14 top-to-bottom fade")
        ok(main.split("val headerMark = android.widget.ImageView").size - 1 == 1, "the header mark is built ONCE (one seat, no duplicate)")
        ok(main.split("headerMarkImg = headerMark").size - 1 == 1, "the header mark has exactly one seat assignment")
        ok(main.contains("applyOpeningMark("), "the mark renders through the one applyOpeningMark seam")
        val seamIdx = main.indexOf("private fun applyOpeningMark")
        val seam = if (seamIdx >= 0) main.substring(seamIdx, minOf(main.length, seamIdx + 700)) else ""
        ok(seam.contains("face.logoShown"), "the seam reads the state's logoShown")
        ok(!seam.contains("savedLive") && !seam.contains("workLive"), "the seam never reads the steps toggle (the mark stands in both toggle states)")
        val face = src(tree, "project/src/com/nova/agent/NovaOpeningFace.kt")
        ok(face.isNotEmpty(), "NovaOpeningFace.kt read from the tree")
        ok(!face.contains("savedLive") && !face.contains("workLive"), "the state rule never reads the steps toggle (both toggle states stand the mark)")
        ok(face.contains("logoShown = onChat"), "the state rule pins the mark to the chat screen itself, not to the opening")
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args.getOrElse(1) { "" })
        stateChecks()
        wiringPins(tree)
        println("LogoFlowFixture: ${if (failures == 0) "ALL PASS" else "FAILURES"} ($checks checks, $failures failures)")
        if (failures > 0) exitProcess(1)
    }
}
