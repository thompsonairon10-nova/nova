package com.nova.agent

import java.io.File

/**
 * GroupRoomFixture — build 127 (vc219, leg 3): the group
 * room's Maus seat proven at its seams.
 *
 *  - the thread: his + Nova's lines land in the vault's
 *    group/ folder via the bus note machinery and read
 *    back in order;
 *  - the PC seat AND the Maus seat are HONEST: append(pc)
 *    and append(maus) are both refused by construction —
 *    a maus line can only ARRIVE over the link, through
 *    appendArrivedMaus, the only maus write door;
 *  - the roster overload: you / nova / pc / maus + one
 *    seat per host bot + her agent shapes (the old
 *    participants(shapes) roster is pinned by the shipped
 *    GroupChatFixture and is NOT re-pinned here);
 *  - names + colours: maus resolves to "Maus", a
 *    bot-<id> speaker resolves to its display name, and
 *    Maus wears a fixed colour distinct from PC teal;
 *  - the Maus state line, both ways, in the pcStateLine
 *    idiom;
 *  - parallels' stand-down text names the parallel;
 *  - NovaMausSeat: with no port standing nothing crosses
 *    and the state line reads not-connected; with a fake
 *    Port a line crosses and the text reaches the port;
 *    onHostLine lands a maus line in the thread.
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

        // ---------- seat honesty: pc + maus refused ----------
        check("append(pc) is refused by construction",
            !NovaGroupChat.append(storeDir, NovaGroupChat.SPEAKER_PC, "faked pc line", 3000L))
        check("no pc line stands in the thread",
            NovaGroupChat.thread(storeDir).none { it.speaker == "pc" })
        check("append(maus) is refused by construction",
            !NovaGroupChat.append(storeDir, NovaGroupChat.SPEAKER_MAUS, "faked maus line", 4000L))
        check("no maus line stands after the refused append",
            NovaGroupChat.thread(storeDir).none { it.speaker == "maus" })

        // ---------- the only maus write door ----------
        check("appendArrivedMaus refuses blank text",
            !NovaGroupChat.appendArrivedMaus(storeDir, "   ", 5000L))
        check("appendArrivedMaus lands an arrived maus line",
            NovaGroupChat.appendArrivedMaus(storeDir, "word from the host", 6000L))
        thread = NovaGroupChat.thread(storeDir)
        check("thread shows the arrived line with speaker maus",
            thread.size == 3 && thread[2].speaker == "maus" &&
                thread[2].text == "word from the host")

        // ---------- participants, names, colours ----------
        val shapes = listOf(
            NovaSubAgents.Shape("agent-researcher", "Researcher", "research", "docs"),
            NovaSubAgents.Shape("agent-nova-group-seat", NovaGroupChat.NOVA_SEAT_NAME, "group", "seat")
        )
        val botNames = mapOf("chief" to "Chief of Staff", "scribe" to "Scribe")
        val roster = NovaGroupChat.participants(shapes, botNames)
        check("participants overload carries you/nova/pc/maus + a bot seat per bot + her agents",
            roster.map { it.id } == listOf(
                "you", "nova", "pc", "maus", "bot-chief", "bot-scribe", "agent-researcher"))
        check("the maus roster seat is named Maus in the maus colour",
            roster.first { it.id == "maus" }.name == "Maus" &&
                roster.first { it.id == "maus" }.color == NovaGroupChat.colorFor("maus"))
        check("botSpeaker slugs a bot id",
            NovaGroupChat.botSpeaker("chief") == "bot-chief")
        check("nameFor resolves maus to Maus (3-arg)",
            NovaGroupChat.nameFor("maus", shapes, botNames) == "Maus")
        check("nameFor resolves maus to Maus (2-arg delegates)",
            NovaGroupChat.nameFor("maus", shapes) == "Maus")
        check("nameFor resolves a bot-<id> speaker to its display name",
            NovaGroupChat.nameFor("bot-chief", shapes, botNames) == "Chief of Staff")
        check("nameFor still resolves her agents by slug",
            NovaGroupChat.nameFor("agent-researcher", shapes, botNames) == "Researcher")
        check("colorFor(maus) is stable across calls",
            NovaGroupChat.colorFor("maus") == NovaGroupChat.colorFor("maus"))
        check("colorFor(maus) is distinct from colorFor(pc)",
            NovaGroupChat.colorFor("maus") != NovaGroupChat.colorFor("pc"))
        check("colorFor(maus) is distinct from Nova blue",
            NovaGroupChat.colorFor("maus") != NovaGroupChat.colorFor("nova"))
        check("a bot speaker's colour is fixed by its speaker id",
            NovaGroupChat.colorFor("bot-chief") == NovaGroupChat.colorFor("bot-chief"))

        // ---------- the Maus state line ----------
        check("mausStateLine connected wording",
            NovaGroupChat.mausStateLine(true) == "Maus — connected over the link")
        check("mausStateLine not-connected wording names not connected",
            NovaGroupChat.mausStateLine(false).contains("not connected"))
        check("mausStateLine not-connected wording says it posts nothing until then",
            NovaGroupChat.mausStateLine(false).contains("it posts nothing until then"))

        // ---------- parallels' stand-down ----------
        check("standDownText names the parallel",
            NovaGroupChat.standDownText("Researcher") == "Researcher stood down — its job is done.")

        // ---------- NovaMausSeat: no port ----------
        NovaMausSeat.port = null
        check("with no port standing, crossToHost is false",
            !NovaMausSeat.crossToHost("hello maus"))
        check("with no port standing, the seat state line reads not-connected",
            NovaMausSeat.stateLine().contains("not connected"))

        // ---------- NovaMausSeat: fake port ----------
        val delivered = mutableListOf<String>()
        NovaMausSeat.port = object : NovaMausSeat.Port {
            override fun connected(): Boolean = true
            override fun deliverToHost(text: String): Boolean {
                delivered.add(text); return true
            }
        }
        check("with a connected port, crossToHost is true",
            NovaMausSeat.crossToHost("take this to the host"))
        check("the crossed text reached the port",
            delivered == listOf("take this to the host"))
        check("crossing authors nothing in the room",
            NovaGroupChat.thread(storeDir).size == 3)
        check("with a connected port, the seat state line reads connected",
            NovaMausSeat.stateLine() == "Maus — connected over the link")

        val deliveredOff = mutableListOf<String>()
        NovaMausSeat.port = object : NovaMausSeat.Port {
            override fun connected(): Boolean = false
            override fun deliverToHost(text: String): Boolean {
                deliveredOff.add(text); return true
            }
        }
        check("with a disconnected port, crossToHost is false and nothing is delivered",
            !NovaMausSeat.crossToHost("never crosses") && deliveredOff.isEmpty())
        NovaMausSeat.port = null

        // ---------- NovaMausSeat: the receive door ----------
        check("onHostLine lands a maus line in the thread",
            NovaMausSeat.onHostLine(storeDir, "the host answers", 7000L))
        thread = NovaGroupChat.thread(storeDir)
        check("the thread's last line is the arrived maus line",
            thread.size == 4 && thread[3].speaker == "maus" &&
                thread[3].text == "the host answers")

        println(if (failures == 0) "GROUPROOM: ALL PASS" else "GROUPROOM: $failures FAILURE(S)")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
