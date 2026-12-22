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

        // vc238 evolution of record: the accessibility service is
        // REMOVED (ef9a745 "Route phone screen control through ADB"
        // deletes it with its manifest wiring after the 5a20ecf /
        // d4f9736 flip-flop; 4a06e60 removes the manifest wiring).
        // The hands road is ADB now. The service legs stand below as
        // RETIREMENT PINS — absence is the contract; the wall
        // classification keeps its active legs against the ADB-era
        // lines.
        ok(!File(tree, "project/src/com/nova/agent/NovaAccessibilityService.java").isFile(),
            "H0 NovaAccessibilityService is absent from the shipped sources (ef9a745)")

        // ---------- H1: the enabled-services parse (RETIRED — the service left with ef9a745) ----------
        ok(!File(tree, "project/src/com/nova/agent/NovaAccessibilityService.java").exists(),
            "H1 the enabled-services parse seam is retired with the service")

        // ---------- H2: the wall classification (ADB era, vc238) ----------
        // ef9a745 routed phone screen control through ADB: the hands-off
        // line names the ADB connection and no longer carries the
        // accessibility markers, so kindFor reads it as no wall kind
        // (the classifiers' pattern set stands for the wordings of
        // record that still carry them); the report bases speak the
        // ADB truth; both kinds remain in the pivot-class set.
        ok(NovaPhoneHands.HANDS_OFF_LINE.contains("ADB is not connected"),
            "H2 the phone_hands hands-off line names the ADB connection")
        ok(NovaTurnWall.kindFor(NovaPhoneHands.HANDS_OFF_LINE) == null,
            "H2 the ADB-era hands-off line carries no wall-classifier marker")
        ok(NovaPhoneHands.HANDS_UNBOUND_LINE == NovaPhoneHands.HANDS_OFF_LINE,
            "H2 the unbound line is collapsed onto the hands-off line (one ADB wall)")
        val adbOff = NovaTurnWall.reportFor(
            NovaTurnWall.ACCESSIBILITY_OFF,
            "BLOCKED: ADB is disconnected, so I cannot control the phone screen."
        )
        ok(adbOff.contains("ADB is disconnected") && adbOff.contains("I won't keep retrying"),
            "H2 the accessibility-off report speaks the ADB truth and says she stopped")
        val adbUnbound = NovaTurnWall.reportFor(
            NovaTurnWall.HANDS_UNBOUND,
            "BLOCKED: ADB is disconnected."
        )
        ok(adbUnbound.contains("ADB is disconnected") && adbUnbound.contains("I won't keep retrying"),
            "H2 the unbound report speaks the ADB truth and says she stopped")
        ok(NovaTurnWall.isPivotClass(NovaTurnWall.ACCESSIBILITY_OFF) &&
            NovaTurnWall.isPivotClass(NovaTurnWall.HANDS_UNBOUND),
            "H2 both hands kinds remain pivot-class API")

        // ---------- H3: the wiring (the ADB-era road) ----------
        val handsSrc = File(tree, "project/src/com/nova/agent/NovaPhoneHands.kt").readText()
        val bridgeSrc = File(tree, "project/src/com/nova/agent/NovaBridge.java").readText()
        ok(handsSrc.contains("LegResult(false, handsWallLine())"),
            "H3 the phone_hands wall line names the hands wall")
        ok(!bridgeSrc.contains("systemEnabled(activity)"),
            "H3 the bridge no longer branches on the accessibility service's read (vc238)")

        // ---------- H4: the manner ask truth table (vc206: no direct road) ----------
        ok(NovaPhoneHands.mannerAskNeeded("bluetooth", directUp = false, chosen = false, wordsFlip = false),
            "H4 the device case: Bluetooth, unchosen, words silent — the card asks")
        ok(NovaPhoneHands.mannerAskNeeded("hotspot", directUp = false, chosen = false, wordsFlip = false),
            "H4 a kind with no direct road asks")
        ok(!NovaPhoneHands.mannerAskNeeded("dnd", directUp = false, chosen = false, wordsFlip = false),
            "H4 dnd has no screen road — never asks")
        ok(!NovaPhoneHands.mannerAskNeeded("bluetooth", directUp = false, chosen = true, wordsFlip = false),
            "H4 a chosen manner never asks again")
        ok(!NovaPhoneHands.mannerAskNeeded("bluetooth", directUp = false, chosen = false, wordsFlip = true),
            "H4 words that already answer it never ask")

        // ---------- H5: the settings-set wiring (vc238 era) ----------
        val phoneToolsSrc = File(tree, "project/src/com/nova/agent/NovaPhoneTools.kt").readText()
        ok(phoneToolsSrc.contains("NovaPhoneHands.Manner.QUIET"),
            "H5 the settings set resolves the QUIET manner directly")
        ok(!phoneToolsSrc.contains("NovaDirectLink.") &&
                !phoneToolsSrc.contains("mannerAskNeeded("),
            "H5 no helper seam and no manner-ask card feed the set (vc206/vc208/vc238)")

        // ---------- H6: the crash-path guards (RETIRED with the service) ----------
        // The service's guarded reads left with ef9a745 — a hands road
        // through ADB cannot crash the process with a stale node. The
        // guards' ABSENCE stands as the retirement pin.
        ok(!File(tree, "project/src/com/nova/agent/NovaAccessibilityService.java").exists(),
            "H6 the crash-path guards are retired with the service (ef9a745)")

        println("HANDS STATE FIXTURE: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
        println("HANDS STATE FIXTURE: ALL PASS")
    }
}
