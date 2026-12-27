package com.nova.agent

import java.io.File

/**
 * vc88 AgentMail fixture — RETIREMENT PIN (owner order 868a776).
 *
 * AgentMail was removed root-and-branch (NovaMail/NovaSettingsEmail/
 * NovaAgentMailCard/NovaAgentMailDoor/NovaBookMail, vault/store slots,
 * connectors/settings/chat-door wiring, skills/docs). This fixture preserves
 * regression coverage by asserting the removed surfaces do not return.
 *
 * Do not restore AgentMail to satisfy this fixture.
 */
object Vc88AgentMailFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(if (args.size >= 2) args[1] else args[0])
        val src = File(root, "project/src/com/nova/agent")
        val removed = listOf(
            "NovaMail.kt",
            "NovaSettingsEmail.kt",
            "NovaAgentMailCard.kt",
            "NovaAgentMailDoor.kt",
            "NovaBookMail.kt"
        )
        for (name in removed) {
            check("vc88/868a776: removed AgentMail source absent: $name", !File(src, name).exists())
        }
        fun read(name: String) = File(src, name).let { if (it.exists()) it.readText() else "" }
        val connectors = read("NovaConnectors.kt")
        val doors = read("NovaChatDoors.kt")
        val main = read("NovaMainActivity.kt")
        val vault = read("NovaVault.kt")
        val store = read("NovaStore.kt")
        check("vc88/868a776: connectors has no AgentMail wiring", !connectors.contains("AgentMail") && !connectors.contains("NovaSettingsEmail"))
        check("vc88/868a776: chat doors have no AgentMail wiring", !doors.contains("AgentMailDoor") && !doors.contains("agentMailCard"))
        check("vc88/868a776: main has no AgentMail card rendering", !main.contains("agentMailCard") && !main.contains("NovaAgentMailCard"))
        check("vc88/868a776: vault/store have no agentmail slots", !vault.contains("agentmail") && !store.contains("agentmail"))
        if (failures > 0) {
            println("VC88-AGENTMAIL: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC88-AGENTMAIL: ALL PASS")
    }
}
