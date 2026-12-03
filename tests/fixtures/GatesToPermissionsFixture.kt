package com.nova.agent

import java.io.File
import kotlin.system.exitProcess

/**
 * BUILD 31 §GATES-TO-PERMISSIONS fixture (owner's
 * orders, 2026-12-02 23:19 EST: "Any thing that has
 * gates refusal make it like the rest in permissions"
 * + "And add it to permissions"): every gate / refusal
 * in her source is named in Settings › Permissions —
 * the gates with a real governing seam as switches in
 * his hand, the rest named in a records card with NO
 * switch (the no-fake-switches rule).
 *
 * Pins:
 *  DEFAULTS = TODAY'S BEHAVIOUR: on a fresh store every
 *  wired gate stands — the own-package refusal fires,
 *  purchases read locked, the swarm gate is enabled.
 *  PER WIRED SWITCH — refusal fires standing, stands
 *  down off:
 *   - own-package: NovaSelfMaintain.refuseOwnPackage
 *     speaks for her package standing, is silent stood
 *     down; the three further seams (the maintain door, the
 *     self-evolve return check, the evolve door) read
 *     the switch — source pins.
 *   - money lock: NovaGate.mode("purchases") reads
 *     "always" and setMode cannot move it standing;
 *     stood down, purchases takes and reads a stored
 *     mode like every other capability.
 *   - swarm gate: NovaSwarmGate.gateEnabled flips
 *     through NovaSwarmGate ITSELF (its own record of
 *     record — the door never writes a second store).
 *  THE PAGE (source pins over NovaSettings.kt):
 *   - the "Her gates" section stands at the end of
 *     permissionsPage;
 *   - switch cards stand for the three wired gates;
 *   - the records card names every census-only entry
 *     (account lock, promotion gate, blocker family,
 *     law-book PIN, approvals, app lock, watchdog);
 *   - the Approvals purchases card's locked rendering
 *     keys on NovaGate.moneyLockStanding().
 *  NO FAKE SWITCHES:
 *   - NovaGateSwitches governs exactly the three wired
 *     ids — no account-lock id rides the store;
 *   - NovaLogin.kt is byte-identical to the vc225 base
 *     outside §APPEARANCE-PICK's ordered swatch seam
 *     (vc223 re-form RP-32-G1 — see the check itself)
 *     (args[2], when given): the account lock ships
 *     census-only, its wiring refused above the
 *     workshop and NOT retried here.
 */
object GatesToPermissionsFixture {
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

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        val tree = File(args[1])
        NovaStore.init(dir)

        println("== defaults = today's behaviour ==")
        ok(NovaGateSwitches.standing(NovaGateSwitchesCore.OWN_PACKAGE), "own-package gate stands on a fresh store")
        ok(NovaGateSwitches.standing(NovaGateSwitchesCore.MONEY_LOCK), "money lock stands on a fresh store")
        ok(NovaGate.moneyLockStanding(), "NovaGate reads the money lock standing")
        ok(NovaSwarmGate.gateEnabled(), "the swarm gate is enabled on a fresh store")
        ok(NovaGateSwitchesCore.IDS == listOf(
            NovaGateSwitchesCore.SHELL_SCRIPTS,
            NovaGateSwitchesCore.OWN_PACKAGE,
            NovaGateSwitchesCore.MONEY_LOCK
        ), "the store governs exactly the wired ids — no account-lock id rides it")

        println("== own-package: fires standing, stands down off ==")
        ok(NovaSelfMaintain.refuseOwnPackage("com.nova.agent") != null,
            "the refusal fires for her own package (default standing)")
        ok(NovaSelfMaintain.refuseOwnPackage("com.nova.agent", standing = true) != null,
            "the refusal fires with the switch standing")
        ok(NovaSelfMaintain.refuseOwnPackage("com.nova.agent", standing = false) == null,
            "the refusal stands down with the switch off")
        ok(NovaSelfMaintain.refuseOwnPackage("com.example.other", standing = true) == null,
            "another package is never refused")
        val maintainDoor = src(tree, "project/src/com/nova/agent/NovaSelfMaintainDoor.kt")
        val evolve = src(tree, "project/src/com/nova/agent/NovaSelfEvolve.kt")
        val evolveDoor = src(tree, "project/src/com/nova/agent/NovaSelfEvolveDoor.kt")
        ok(maintainDoor.contains("NovaGateSwitches.standing(NovaGateSwitchesCore.OWN_PACKAGE)"),
            "the maintain door's seams read the switch")
        ok(evolve.contains("NovaGateSwitches.standing(NovaGateSwitchesCore.OWN_PACKAGE)"),
            "the self-evolve return check reads the switch")
        ok(evolveDoor.contains("NovaGateSwitches.standing(NovaGateSwitchesCore.OWN_PACKAGE)"),
            "the evolve door reads the switch")

        println("== money lock: locked standing, a mode stood down ==")
        ok(NovaGate.mode("purchases") == "always", "purchases read 'always' while the lock stands")
        NovaGate.setMode("purchases", "free")
        ok(NovaGate.mode("purchases") == "always", "setMode cannot move purchases while the lock stands")
        NovaGateSwitches.setStanding(NovaGateSwitchesCore.MONEY_LOCK, false)
        ok(!NovaGate.moneyLockStanding(), "the lock reads stood down after his flip")
        NovaGate.setMode("purchases", "free")
        ok(NovaGate.mode("purchases") == "free", "stood down, purchases take a stored mode like the rest")
        NovaGateSwitches.setStanding(NovaGateSwitchesCore.MONEY_LOCK, true)
        ok(NovaGate.mode("purchases") == "always", "the lock standing again, purchases read 'always' again")

        println("== swarm gate: through NovaSwarmGate itself ==")
        NovaSwarmGate.setGateEnabled(false)
        ok(!NovaSwarmGate.gateEnabled(), "the swarm gate stands down through its own record")
        NovaSwarmGate.setGateEnabled(true)
        ok(NovaSwarmGate.gateEnabled(), "the swarm gate stands again through its own record")

        println("== the page ==")
        val settings = src(tree, "project/src/com/nova/agent/NovaSettings.kt")
        ok(settings.contains("NovaScreens.section(act, inner, \"Her gates\")"),
            "the Her gates section stands on the Permissions page")
        ok(settings.contains("gatesSection(act, inner, refresh)"),
            "permissionsPage renders the gates section at its end")
        for (label in listOf("Own-package refusal", "Money lock", "Swarm gate")) {
            ok(settings.contains("\"$label\""), "a wired switch card stands: $label")
        }
        ok(settings.contains("NovaSwarmGate.setGateEnabled(on)"),
            "the swarm card writes through NovaSwarmGate itself")
        for (name in listOf(
            "Account lock", "Promotion gate", "Blocker family",
            "Law-book PIN", "Approvals", "App lock", "Watchdog"
        )) {
            ok(settings.contains(name), "the records card names the census-only entry: $name")
        }
        ok(settings.contains("val moneyLocked = NovaGate.moneyLockStanding()"),
            "the Approvals purchases card keys its locked rendering on the money lock's standing")

        println("== no fake switches ==")
        val switches = src(tree, "project/src/com/nova/agent/NovaGateSwitches.kt")
        ok(!switches.contains("ACCOUNT_LOCK"), "no account-lock id rides the switch store")
        if (args.size > 2) {
            val base = File(args[2])
            // vc223 re-form (RP-32-G1, the house form of
            // LearnLoopFixture's RP-31-G1): NovaLogin.kt carries
            // ONE ordered seam over the vc225 base — §APPEARANCE-
            // PICK's swatchEdge picked width (2f -> 3.5f) + its
            // comment, the owner's defect fix of 2026-12-03
            // 04:13 EST. Normalizing that seam away, the file is
            // byte-identical: the account lock — this pin's
            // subject — stands untouched, census-only.
            fun loginMinusPickSeam(text: String): String =
                text.replace(Regex("(?m)^ *// vc223 \u00a7APPEARANCE-PICK[^\n]*\n( *//[^\n]*\n)*"), "")
                    .replace("ring to 3.5f", "ring to 2f")
                    .replace("if (picked) 3.5f else 1f", "if (picked) 2f else 1f")
            val a = File(tree, "project/src/com/nova/agent/NovaLogin.kt").readText()
            val b = File(base, "project/src/com/nova/agent/NovaLogin.kt").readText()
            ok(loginMinusPickSeam(a) == loginMinusPickSeam(b), "NovaLogin.kt differs from the vc225 base only at the \u00a7APPEARANCE-PICK swatch seam (account lock census-only, untouched)")
        }

        println("GatesToPermissionsFixture: $checks checks, $failures failures")
        if (failures > 0) exitProcess(1)
    }
}
