package com.nova.agent

import java.io.File

/**
 * GroupRoomFixture — build 127 (vc219, leg 3): the group
 * room's seats proven at their seams. (Build 30 cut the
 * third seat's legs out with its machinery.)
 *
 *  - the thread: his + Nova's lines land in the vault's
 *    group/ folder via the bus note machinery and read
 *    back in order;
 *  - the PC seat is HONEST: append(pc) is refused by
 *    construction;
 *  - the roster overload: you / nova / pc + one seat per
 *    host bot + her agent shapes (the old
 *    participants(shapes) roster is pinned by the shipped
 *    GroupChatFixture and is NOT re-pinned here);
 *  - names + colours: a bot-<id> speaker resolves to its
 *    display name, and bot colours are fixed by speaker
 *    id;
 *  - parallels' stand-down text names the parallel.
 *
 * Usage: GroupRoomFixture <tempdir>
 */
object GroupRoomFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0]); tmp.mkdirs()
        // storeDir is the dir NovaBus rides: its vault
        // root is NovaMemoryVault.rootDir(storeDir) =
        // File(storeDir, "vault"), and group lines land
        // in the vault's group/ folder under it.
        val storeDir = File(tmp, "store"); storeDir.mkdirs()

        // ---------- the thread ----------
        check("his line lands",
            NovaGroupChat.append(storeDir, NovaGroupChat.SPEAKER_YOU, "first word", 1000L))
        check("Nova's line lands",
            NovaGroupChat.append(storeDir, NovaGroupChat.SPEAKER_NOVA, "answering", 2000L))
        var thread = NovaGroupChat.thread(storeDir)
        check("thread reads his + Nova's lines back in order",
            thread.map { it.speaker } == listOf("you", "nova") &&
                thread[0].text == "first word" && thread[1].text == "answering")

        // ---------- seat honesty: pc refused ----------
        check("append(pc) is refused by construction",
            !NovaGroupChat.append(storeDir, NovaGroupChat.SPEAKER_PC, "faked pc line", 3000L))
        check("no pc line stands in the thread",
            NovaGroupChat.thread(storeDir).none { it.speaker == "pc" })
        // ---------- participants, names, colours ----------
        val shapes = listOf(
            NovaSubAgents.Shape("agent-researcher", "Researcher", "research", "docs"),
            NovaSubAgents.Shape("agent-nova-group-seat", NovaGroupChat.NOVA_SEAT_NAME, "group", "seat")
        )
        val botNames = mapOf("chief" to "Chief of Staff", "scribe" to "Scribe")
        val roster = NovaGroupChat.participants(shapes, botNames)
        check("participants overload carries you/nova/pc + a bot seat per bot + her agents",
            roster.map { it.id } == listOf(
                "you", "nova", "pc", "bot-chief", "bot-scribe", "agent-researcher"))
        val liveRoster = NovaGroupChat.participants(shapes, true, botNames)
        check("live roster carries OpenCode and enabled bot seats",
            liveRoster.map { it.id } == listOf(
                "you", "nova", "pc", "opencode", "bot-chief", "bot-scribe", "agent-researcher"))
        check("botSpeaker slugs a bot id",
            NovaGroupChat.botSpeaker("chief") == "bot-chief")
        check("nameFor resolves a bot-<id> speaker to its display name",
            NovaGroupChat.nameFor("bot-chief", shapes, botNames) == "Chief of Staff")
        check("nameFor still resolves her agents by slug",
            NovaGroupChat.nameFor("agent-researcher", shapes, botNames) == "Researcher")
        check("a bot speaker's colour is fixed by its speaker id",
            NovaGroupChat.colorFor("bot-chief") == NovaGroupChat.colorFor("bot-chief"))

        // ---------- parallels' stand-down ----------
        check("standDownText names the parallel",
            NovaGroupChat.standDownText("Researcher") == "Researcher stood down — its job is done.")

        println(if (failures == 0) "GROUPROOM: ALL PASS" else "GROUPROOM: $failures FAILURE(S)")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
