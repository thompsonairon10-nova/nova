package com.nova.agent

import java.io.File

/**
 * PcMessageOutFixture — BUILD 31 §PC-MESSAGE-OUT host
 * proof (owner, 2026-12-02 21:10 EST: "Delete the pc
 * message").
 *
 * Legs (source pins over the lane tree + the vc227 base
 * of record — the vc225 before-tree was deleted on the
 * owner's order; vc227 is the base of record):
 *  - The share menu renders WITHOUT the Message entry:
 *    NovaChatExport carries no "Message" row and no
 *    Sister toggle call; the Group row stands with its
 *    toggle; Share / Download / SOUL.md / speaker /
 *    talk-back rows stand.
 *  - The message surface is gone whole: NovaSister.kt
 *    absent; NovaMainActivity carries no panel, no chip,
 *    no face door for it; NovaChat carries no surfacing
 *    and no /sister door; the registry carries no
 *    "sister" command.
 *  - THE FENCE: her PC link stands untouched — NovaLink
 *    .kt is BYTE-IDENTICAL to the vc227 base of record (the
 *    Tailscale pairing, the transport, the hello path),
 *    and the Connection page's Tailscale door stands in
 *    NovaSettingsLink.
 *  - The bus road is not the message surface: NovaBus
 *    stands, and NovaChat's bus_sync tool stands (pair /
 *    switch / sync of vault notes — the group room's PC
 *    seat reads the same road).
 *  - Stored records keep their rendering: the chat
 *    renderer's kind-"sister" branch stands in
 *    NovaMainActivity (it reads records already in his
 *    chats; nothing new can arrive under that kind).
 *
 * Usage: PcMessageOutFixture <tempdir> <laneRoot> <baseRoot>
 */
object PcMessageOutFixture {

    private var failures = 0

    private fun ok(cond: Boolean, name: String) {
        if (cond) println("PASS: $name") else {
            println("FAIL: $name")
            failures++
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        val base = File(args[2])
        val srcDir = File(tree, "project/src/com/nova/agent")
        val baseSrc = File(base, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }

        println("-- the menu --")
        val export = src("NovaChatExport.kt")
        ok(!export.contains("\"Message\""), "the menu carries no Message row")
        ok(!export.contains("toggleSisterPanelDoor"), "the menu calls no Sister toggle")
        ok(export.contains("\"Group\"") && export.contains("act.toggleGroupPanelDoor()"),
            "the Group row stands with its toggle")
        ok(export.contains("\"Share\"") && export.contains("\"Download\"") && export.contains("\"SOUL.md\""),
            "Share / Download / SOUL.md rows stand")
        ok(export.contains("NovaMessageRead.toggle(act)") && export.contains("NovaMessageRead.toggleTalkBack(act)"),
            "the speaker + talk-back rows stand")

        println("-- the surface is gone whole --")
        ok(!File(srcDir, "NovaSister.kt").exists(), "NovaSister.kt is absent from the tree")
        val act = src("NovaMainActivity.kt")
        ok(!act.contains("sisterPanel"), "the activity carries no Sister panel state")
        ok(!act.contains("NovaSister"), "the activity carries no NovaSister reference")
        ok(!act.contains("openSisterPanelDoor"), "no Sister face door stands")
        val chat = src("NovaChat.kt")
        ok(!chat.contains("NovaSister") && !chat.contains("sisterSlashDoor") && !chat.contains("surfaceSisterArrivals"),
            "NovaChat carries no Sister machinery (no thread road, no slash door, no surfacing)")
        val reg = src("NovaSlashRegistry.kt")
        ok(!reg.contains("Command(\"sister\""), "the registry carries no /sister command")

        println("-- the fence: the PC link stands untouched --")
        val linkHere = File(srcDir, "NovaLink.kt")
        val linkBase = File(baseSrc, "NovaLink.kt")
        ok(linkHere.isFile && linkBase.isFile &&
            linkHere.readBytes().contentEquals(linkBase.readBytes()),
            "NovaLink.kt is byte-identical to the base (pairing, transport, hello path untouched)")
        val settingsLink = src("NovaSettingsLink.kt")
        ok(settingsLink.contains("Tailscale"), "the Connection page's Tailscale door stands")

        println("-- the bus road stands (it is not the message surface) --")
        ok(File(srcDir, "NovaBus.kt").isFile, "NovaBus stands")
        ok(chat.contains("private fun runBusSyncTool"), "the bus_sync tool stands in NovaChat")

        println("-- stored records keep their rendering --")
        ok(act.contains("kind == \"sister\""),
            "the renderer's kind-\"sister\" branch stands for records already in his chats")

        if (failures > 0) {
            println("PcMessageOutFixture: $failures FAILURE(S)")
            kotlin.system.exitProcess(1)
        }
        println("PcMessageOutFixture: ALL PASS")
    }
}
