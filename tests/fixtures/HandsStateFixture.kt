// HANDS STATE (sharpening freeze fixture, 2026-11-22) — the
// owner's three device defects from build 49, reported and
// corrected on his phone (16:51–16:56 EST; his word overrules
// Nova's report), pinned shut at the seams the fixes name:
//   H1 — the enabled-services parse: the system's own list is
//     read for HER service, in both flattened forms, and for
//     nothing else (defect (a)'s state source).
//   H2 — the wall classification: her own shipped hands-off
//     wordings classify as ACCESSIBILITY_OFF at the FIRST hit
//     (before this freeze "isn't turned on" matched no leg, the
//     wall never registered, and the turn kept calling into
//     it — defect (b)); the enabled-but-unbound wordings
//     classify as their own HANDS_UNBOUND kind, never as OFF,
//     and both kinds are pivot-class on the hands-off row.
//   H3 — the wiring: the phone_hands wall line follows the
//     system's state (handsWallLine), the bridge's needHands
//     branches on the system read, and the service carries
//     the two system sources.
//   H4 — the manner ask follows the road actually travelled
//     (defect (c)): mannerAskNeeded's truth table, incl. the
//     device case — Bluetooth, direct helper down, unchosen,
//     words silent → the card asks.
//   H5 — the settings-set wiring reads the direct helper's
//     live state and asks through the pure predicate.
// Run: HandsStateFixture <tempdir> <treeRoot>

package com.nova.agent

import java.io.File

private var failures = 0
private var checks = 0

private fun ok(cond: Boolean, label: String) {
    checks++
    if (cond) println("  PASS  $label")
    else { failures++; println("  FAIL  $label") }
}

private fun eq(got: Any?, want: Any?, label: String) {
    checks++
    if (got == want) println("  PASS  $label")
    else { failures++; println("  FAIL  $label — got=<$got> want=<$want>") }
}

object HandsStateFixture {
    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        val pkg = "com.nova.agent"
        val cls = "com.nova.agent.NovaAccessibilityService"

        // ---------- H1: the enabled-services parse ----------
        ok(NovaAccessibilityService.flattenedNamesService(
            "com.example.other/com.example.other.OtherService:$pkg/$cls", pkg, cls),
            "H1 the long form names her service among others")
        ok(NovaAccessibilityService.flattenedNamesService(
            "$pkg/.NovaAccessibilityService", pkg, cls),
            "H1 the short form names her service")
        ok(!NovaAccessibilityService.flattenedNamesService(
            "com.example.other/com.example.other.OtherService", pkg, cls),
            "H1 another app's service does not name hers")
        ok(!NovaAccessibilityService.flattenedNamesService(
            "com.example.agent/com.example.agent.NovaAccessibilityService", pkg, cls),
            "H1 the same class under another package does not name hers")
        ok(!NovaAccessibilityService.flattenedNamesService("", pkg, cls) &&
            !NovaAccessibilityService.flattenedNamesService(null, pkg, cls),
            "H1 an empty or missing setting names nothing")

        // ---------- H2: the wall classification ----------
        eq(NovaTurnWall.kindFor(NovaPhoneHands.HANDS_OFF_LINE),
            NovaTurnWall.ACCESSIBILITY_OFF,
            "H2 the phone_hands hands-off line is the accessibility-off wall at first hit")
        eq(NovaTurnWall.kindFor(
            "BLOCKED: My hands are off — 'Nova hands and eyes' isn't turned on in Accessibility Settings, so the tapping routes can't run."),
            NovaTurnWall.ACCESSIBILITY_OFF,
            "H2 the bridge's hands-off line is the accessibility-off wall at first hit")
        eq(NovaTurnWall.kindFor(NovaPhoneHands.HANDS_UNBOUND_LINE),
            NovaTurnWall.HANDS_UNBOUND,
            "H2 the phone_hands unbound line is its own wall kind")
        eq(NovaTurnWall.kindFor(
            "BLOCKED: My hands are switched on but not connected — 'Nova hands and eyes' IS turned on in Accessibility Settings, but Android has not connected the service (an update can leave it that way), so the tapping routes can't run."),
            NovaTurnWall.HANDS_UNBOUND,
            "H2 the bridge's unbound line is its own wall kind — never read as OFF")
        ok(NovaTurnWall.isPivotClass(NovaTurnWall.HANDS_UNBOUND) &&
            NovaTurnWall.pivotWallFor(NovaTurnWall.HANDS_UNBOUND, NovaPhoneHands.HANDS_UNBOUND_LINE) == NovaPivot.Wall.HANDS_OFF,
            "H2 the unbound wall pivots on the hands-off row, with its alternatives")
        val unboundReport = NovaTurnWall.reportFor(NovaTurnWall.HANDS_UNBOUND, NovaPhoneHands.HANDS_UNBOUND_LINE)
        ok(unboundReport.contains("your switch for my hands is on") &&
            unboundReport.contains("won't keep retrying"),
            "H2 the unbound report names the on-switch truth and says she stopped")
        val offReport = NovaTurnWall.reportFor(NovaTurnWall.ACCESSIBILITY_OFF, NovaPhoneHands.HANDS_OFF_LINE)
        ok(offReport.contains("open the Accessibility Settings page") &&
            offReport.contains("won't keep retrying"),
            "H2 the off report offers her opening the page and says she stopped")
        ok(!NovaPhoneHands.HANDS_UNBOUND_LINE.contains("isn't turned on") &&
            NovaPhoneHands.HANDS_UNBOUND_LINE.contains("is on but not connected"),
            "H2 the unbound line never claims the switch is off")

        // ---------- H3: the wiring ----------
        val handsSrc = File(tree, "project/src/com/nova/agent/NovaPhoneHands.kt").readText()
        val bridgeSrc = File(tree, "project/src/com/nova/agent/NovaBridge.java").readText()
        val svcSrc = File(tree, "project/src/com/nova/agent/NovaAccessibilityService.java").readText()
        ok(handsSrc.contains("LegResult(false, handsWallLine())") &&
            handsSrc.contains("NovaAccessibilityService.systemEnabled"),
            "H3 the phone_hands wall line follows the system's state")
        ok(bridgeSrc.contains("systemEnabled(activity)") &&
            bridgeSrc.contains("switched on but not connected"),
            "H3 the bridge's needHands branches on the system read before claiming off")
        ok(svcSrc.contains("ENABLED_ACCESSIBILITY_SERVICES") &&
            svcSrc.contains("getEnabledAccessibilityServiceList"),
            "H3 the service's system read carries both system sources")

        // ---------- H4: the manner ask truth table ----------
        ok(!NovaPhoneHands.mannerAskNeeded("bluetooth", directUp = true, chosen = false, wordsFlip = false),
            "H4 Bluetooth with its direct helper up travels no screen road — no ask")
        ok(NovaPhoneHands.mannerAskNeeded("bluetooth", directUp = false, chosen = false, wordsFlip = false),
            "H4 the device case: Bluetooth, helper down, unchosen, words silent — the card asks")
        ok(NovaPhoneHands.mannerAskNeeded("hotspot", directUp = false, chosen = false, wordsFlip = false),
            "H4 a kind with no direct road asks")
        ok(!NovaPhoneHands.mannerAskNeeded("dnd", directUp = false, chosen = false, wordsFlip = false),
            "H4 dnd has no screen road — never asks")
        ok(!NovaPhoneHands.mannerAskNeeded("bluetooth", directUp = false, chosen = true, wordsFlip = false),
            "H4 a chosen manner never asks again")
        ok(!NovaPhoneHands.mannerAskNeeded("bluetooth", directUp = false, chosen = false, wordsFlip = true),
            "H4 words that already answer it never ask")
        ok(!NovaPhoneHands.mannerAskNeeded("wifi", directUp = true, chosen = false, wordsFlip = false),
            "H4 wifi with its direct helper up — no ask")

        // ---------- H5: the settings-set wiring ----------
        val phoneToolsSrc = File(tree, "project/src/com/nova/agent/NovaPhoneTools.kt").readText()
        ok(phoneToolsSrc.contains("mannerAskNeeded(") &&
            phoneToolsSrc.contains("NovaDirectLink.state()"),
            "H5 the settings set asks through the pure predicate, fed by the helper's live state")

        // ---------- H6: the crash-path guards + the third truth's words ----------
        // Device evidence (owner screenshots, 2026-11-22 17:45
        // EST, on 50): her own logs carried real crash traces
        // around the hands service — the flap hypothesis. The
        // service audit found the plausible class: exceptions
        // escaping the service's public API (stale-node actions,
        // root reads during teardown) take the process, and the
        // service with it, down. The guards are pinned here so
        // they cannot silently come back out.
        val svcCrashSrc = File(tree, "project/src/com/nova/agent/NovaAccessibilityService.java").readText()
        ok(svcCrashSrc.contains("private AccessibilityNodeInfo rootOrNull()") &&
            svcCrashSrc.contains("catch (Throwable t) { return null; }"),
            "H6 the root read is guarded — a teardown throw reads as no window, never a crash")
        ok(svcCrashSrc.contains("private boolean clickNode(AccessibilityNodeInfo node)") &&
            svcCrashSrc.substringAfter("private boolean clickNode").substringBefore("public String clickText(")
                .contains("catch (Throwable t) { return false; }"),
            "H6 clickNode is guarded whole — a stale or recycled node reads as 'could not tap', never a crash")
        ok(svcCrashSrc.substringAfter("public boolean tap(int x, int y)").substringBefore("public boolean swipe")
                .contains("catch (Throwable t) { return false; }") &&
            svcCrashSrc.substringAfter("public boolean global(int action)").substringBefore("// ---------- Gestures")
                .contains("catch (Throwable t) { return false; }"),
            "H6 the gesture + global-action doors are guarded — no exception escapes the service's public API")
        ok(NovaPhoneHands.HANDS_UNBOUND_LINE.contains("stopped or crashed") &&
            NovaTurnWall.kindFor(NovaPhoneHands.HANDS_UNBOUND_LINE) == NovaTurnWall.HANDS_UNBOUND,
            "H6 the enabled-but-down line names the stopped/crashed truth in plain words — and still classifies as the unbound wall, never the off wall")

        println("HANDS STATE FIXTURE: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
        println("HANDS STATE FIXTURE: ALL PASS")
    }
}
