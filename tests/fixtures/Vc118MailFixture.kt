package com.nova.agent

import java.io.File

/**
 * Vc118MailFixture — RETIREMENT PIN (868a776 AgentMail removed).
 *
 * NovaMail/NovaSettingsEmail/AgentMail door surfaces were removed root-and-branch.
 * Preserve regression coverage by asserting absence; do not restore retired systems.
 */
object Vc118MailFixture {
    private var failures = 0
    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }
    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(if (args.size >= 2) args[1] else ".")
        val src = File(root, "project/src/com/nova/agent")
        for (name in listOf("NovaMail.kt", "NovaSettingsEmail.kt", "NovaAgentMailCard.kt", "NovaAgentMailDoor.kt", "NovaBookMail.kt")) {
            check("868a776: AgentMail source absent: $name", !File(src, name).exists())
        }
        val chat = File(src, "NovaChat.kt").let { if (it.exists()) it.readText() else "" }
        val brains = File(src, "NovaBrains.kt").let { if (it.exists()) it.readText() else "" }
        check("868a776: no NovaMail tool wiring in NovaChat", !chat.contains("NovaMail"))
        check("868a776: no email tool names in NovaBrains", !brains.contains("email_list") && !brains.contains("email_send"))
        if (failures > 0) { println("Vc118MailFixture: $failures FAILURES"); kotlin.system.exitProcess(1) }
        println("Vc118MailFixture: ALL PASS")
    }
}
