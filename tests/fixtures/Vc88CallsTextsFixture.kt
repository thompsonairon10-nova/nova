package com.nova.agent

import java.io.File

/**
 * vc88 Change 8 fixture — owner order 2026-11-18 14:03 EST
 * (from his screenshot of the v15.5.0 Permissions page):
 * Settings › Permissions › Calls & texts gains the third
 * option "Free — she acts without asking", like Sending
 * messages & email and Installs have. The note "Calls &
 * texts can never be Free — she always confirms with you
 * first." is REMOVED. When Calls & texts is Free, she places
 * calls and sends texts without a per-action confirmation —
 * live asks and cron-job runs alike; under Ask first they
 * confirm as before; under Never they don't run. Default
 * stays Ask first. This supersedes the vc87 design line
 * that calls & texts could never be Free.
 *
 * Pinned here: the gate's behaviour against a real tempdir
 * store (default ask; setMode free sticks — the vc86-era
 * clamp is gone; awaitApproval under free returns ALLOW
 * without parking an ask; never still denies; purchases
 * stays locked to always), and the shipped surfaces (the
 * Permissions page carries no callsTexts special case and
 * the "can never be Free" string is absent from the tree's
 * sources).
 *
 * Usage: Vc88CallsTextsFixture <tempdir> <lane-root>
 */
object Vc88CallsTextsFixture {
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
        val dir = File(args[0])
        val tree = File(args[1])
        fun src(rel: String) = File(tree, rel).readText()

        NovaStore.init(dir)

        check(
            "vc88 change8: the default for Calls & texts stays Ask first, as shipped",
            NovaGate.mode("callsTexts") == "ask"
        )
        NovaGate.setMode("callsTexts", "free")
        check(
            "vc88 change8: Calls & texts CAN be set Free — setMode no longer clamps it back to ask",
            NovaGate.mode("callsTexts") == "free"
        )
        check(
            "vc88 change8: under Free the gate allows a call/text with NO ask parked (no per-action confirmation)",
            NovaGate.awaitApproval("callsTexts", "Call (fixture)") == NovaGate.Verdict.ALLOW &&
                NovaGate.pending.isEmpty()
        )
        NovaGate.setMode("callsTexts", "never")
        check(
            "vc88 change8: under Never the gate still denies calls/texts outright",
            NovaGate.mode("callsTexts") == "never" &&
                NovaGate.awaitApproval("callsTexts", "Call (fixture)") == NovaGate.Verdict.DENY_NEVER
        )
        NovaGate.setMode("callsTexts", "ask")
        check(
            "vc88 change8: Ask first restores cleanly",
            NovaGate.mode("callsTexts") == "ask"
        )
        NovaGate.setMode("purchases", "free")
        check(
            "vc88 change8: purchases alone stays locked to Always ask (the lock was not loosened)",
            NovaGate.mode("purchases") == "always"
        )

        val settings = src("project/src/com/nova/agent/NovaSettings.kt")
        val gate = src("project/src/com/nova/agent/NovaGate.kt")
        check(
            "vc88 change8: the Permissions page carries NO callsTexts special case — the category renders through the standard Free/Ask first/Never rows",
            !settings.contains("cap == \"callsTexts\"")
        )
        check(
            "vc88 change8: the \"can never be Free\" note is absent from the shipped sources (page and gate alike)",
            !settings.contains("can never be Free") && !gate.contains("can never be Free") &&
                !gate.contains("cap == \"callsTexts\" && mode == \"free\"")
        )

        if (failures > 0) {
            println("VC88-CALLSTEXTS: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC88-CALLSTEXTS: ALL PASS")
    }
}
