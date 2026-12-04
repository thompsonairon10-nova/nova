package com.nova.agent

import org.json.JSONObject
import java.io.File
import java.nio.file.Files

/**
 * GroupDmFixture — BUILD 31 §GROUP-DM host proof (owner,
 * 2026-12-02 21:11 EST: "You can have direct message to
 * anyone inside group" + "And we all can talk to each
 * other at the same time as well"; the @naming form is
 * §ROOM-MENTIONS, 21:17 EST).
 *
 * Legs:
 *  - ADDRESSING (NovaGroupChat.addresseeOf, pure): the
 *    name-prefix form, the @<member> form anywhere in a
 *    line, a bot designated by name, a mere mention
 *    designating nobody, an unaddressed line heard by
 *    all (null).
 *  - THE DM THREADS (NovaGroupDm): his line and the
 *    member's own line land in the member's folder only;
 *    the PC and OpenCode speakers are refused by this
 *    core's append (their lines arrive by their own
 *    roads); the member matrix (Nova and the shapes are
 *    DM members; you/pc/opencode are not, here); the
 *    enabled bot workers can also take direct threads;
 *    the per-member running set (one member running never
 *    marks another).
 *  - THE OPENCODE DM TURN (NovaOpenCodeDirect.turnCore
 *    over a fake transport): the prompt crosses to the
 *    designated session, the session's answer lands in
 *    the DM thread under "opencode" through the arrival
 *    door; append refuses the "opencode" speaker; a perm
 *    ask lands its line once and holds the settle until
 *    it clears; a dead link fails NAMED with nothing
 *    landed; an unpaired root fails named before any
 *    crossing; STOP fires the seat's interrupt exactly
 *    once.
 *  - WIRING (source pins): the share menu gains NO
 *    OpenCode entry (the DM lives inside the room); the
 *    sheet carries the DM view and the roster chips;
 *    NovaChat carries the DM road.
 *
 * Usage: GroupDmFixture <tempdir> <laneRoot>
 */
object GroupDmFixture {

    private var failures = 0

    private fun ok(cond: Boolean, name: String) {
        if (cond) println("PASS: $name") else {
            println("FAIL: $name")
            failures++
        }
    }

    private val BASE_MSGS = """
        [
          {"info":{"id":"u1","role":"user","time":{"created":1000}},
           "parts":[{"type":"text","text":"earlier ask"}]},
          {"info":{"id":"a1","role":"assistant","time":{"created":2000,"completed":3000}},
           "parts":[{"type":"text","text":"earlier answer"}]}
        ]
    """.trimIndent()

    private val AFTER_MSGS = """
        [
          {"info":{"id":"u1","role":"user","time":{"created":1000}},
           "parts":[{"type":"text","text":"earlier ask"}]},
          {"info":{"id":"a1","role":"assistant","time":{"created":2000,"completed":3000}},
           "parts":[{"type":"text","text":"earlier answer"}]},
          {"info":{"id":"a2","role":"assistant","time":{"created":4000,"completed":5000}},
           "parts":[{"type":"text","text":"DM answer from the PC"}]}
        ]
    """.trimIndent()

    private class FakeClock {
        var now = 0L
        val read: () -> Long = { now }
        val sleep: (Long) -> Unit = { ms -> now += ms }
    }

    private class FakeTransport : NovaOpenCodeLink.OpenCodeTransport {
        var prompted = false
        var failReads = false
        var permAskReads = 0
        var onFollowRead: (() -> Unit)? = null
        val posts = ArrayList<String>()

        override fun request(
            method: String, baseUrl: String, path: String, token: String, body: String?
        ): NovaOpenCodeLink.Reply {
            if (method == "POST") {
                posts.add(path)
                if (path.contains("/prompt")) prompted = true
                return NovaOpenCodeLink.Reply(200, "{}")
            }
            return when {
                path.contains("/message") -> {
                    if (failReads) throw RuntimeException("connection refused")
                    if (prompted) onFollowRead?.invoke()
                    NovaOpenCodeLink.Reply(200, if (prompted) AFTER_MSGS else BASE_MSGS)
                }
                path.contains("/permission") -> {
                    permAskReads++
                    if (permAskReads <= 2) {
                        NovaOpenCodeLink.Reply(200, """[{"id":"perm-1","sessionId":"sess-1","permission":"bash","patterns":["ls"]}]""")
                    } else {
                        NovaOpenCodeLink.Reply(200, "[]")
                    }
                }
                path.contains("/question") -> NovaOpenCodeLink.Reply(200, "[]")
                else -> NovaOpenCodeLink.Reply(404, "{}")
            }
        }

        fun count(needle: String): Int = posts.count { it.contains(needle) }
    }

    private fun pairedRoot(): JSONObject = JSONObject()
        .put("paired", true)
        .put("origin", "http://pc.test:4096")
        .put("sessionId", "sess-1")
        .put("sessionTitle", "Build session")

    @JvmStatic
    fun main(args: Array<String>) {
        val scratch = File(args[0])
        val tree = File(args[1])

        addressingLegs()
        dmThreadLegs(scratch)
        openCodeTurnLegs(scratch)
        wiringPins(tree)

        if (failures > 0) {
            println("GroupDmFixture: $failures FAILURE(S)")
            kotlin.system.exitProcess(1)
        }
        println("GroupDmFixture: ALL PASS")
    }

    private fun addressingLegs() {
        println("-- addressing (§GROUP-DM + §ROOM-MENTIONS) --")
        val shapes = listOf(
            NovaSubAgents.Shape("agent-researcher", "Researcher", "research", "dig"),
            NovaSubAgents.Shape("agent-builder", "Builder", "build", "make")
        )
        val bots = mapOf("checks-bot" to "Checks Bot")
        ok(NovaGroupChat.addresseeOf("Nova, check the build", shapes, true, bots) == "nova",
            "a line opening with Nova's name designates Nova")
        ok(NovaGroupChat.addresseeOf("Researcher: dig into the crash", shapes, true, bots) == "agent-researcher",
            "a line opening with an agent's name designates that agent")
        ok(NovaGroupChat.addresseeOf("opencode fix the parser", shapes, true, bots) == "opencode",
            "a line opening with opencode designates the seat (lowercase stands)")
        ok(NovaGroupChat.addresseeOf("hey @Researcher dig into this", shapes, true, bots) == "agent-researcher",
            "an @agent naming anywhere in the line designates that agent")
        ok(NovaGroupChat.addresseeOf("@OpenCode run the tests", shapes, true, bots) == "opencode",
            "an @OpenCode naming designates the seat")
        ok(NovaGroupChat.addresseeOf("@Checks Bot run your checks", shapes, true, bots) == "bot-checks-bot",
            "an @bot naming designates the bot (its speaker form)")
        ok(NovaGroupChat.addresseeOf("I told Nova about it yesterday", shapes, true, bots) == null,
            "a mere mention mid-sentence designates nobody")
        ok(NovaGroupChat.addresseeOf("what is the status?", shapes, true, bots) == null,
            "an unaddressed line is heard by all (null)")
        ok(NovaGroupChat.addresseeOf("opencode fix it", shapes, false, bots) == null,
            "with no seat in the room, the opencode name designates nobody")
    }

    private fun dmThreadLegs(scratch: File) {
        println("-- the DM threads (NovaGroupDm) --")
        val dir = File(scratch, "dm-vault")
        dir.mkdirs()
        val shapes = listOf(
            NovaSubAgents.Shape("agent-researcher", "Researcher", "research", "dig")
        )
        val bots = mapOf("checks-bot" to "Checks Bot")
        ok(NovaGroupDm.isDmMember("nova", shapes), "Nova is a DM member")
        ok(NovaGroupDm.isDmMember("agent-researcher", shapes), "an agent shape is a DM member")
        ok(NovaGroupDm.isDmMember("bot-checks-bot", shapes, bots), "an enabled bot is a DM member")
        ok(!NovaGroupDm.isDmMember("bot-paused-bot", shapes, bots), "a paused bot is not offered as a DM member")
        ok(!NovaGroupDm.isDmMember("opencode", shapes), "OpenCode is not this core's member (its own core carries it)")
        ok(!NovaGroupDm.isDmMember("pc", shapes), "the PC is not a DM member")
        ok(!NovaGroupDm.isDmMember("you", shapes), "he is not a DM member")

        ok(NovaGroupDm.append(dir, "agent-researcher", "you", "direct question", 1000L), "his line lands in the agent's DM thread")
        ok(NovaGroupDm.append(dir, "agent-researcher", "agent-researcher", "direct answer", 2000L), "the member's own line lands")
        ok(!NovaGroupDm.append(dir, "agent-researcher", "pc", "faked", 3000L), "a PC line is refused by this core (it arrives over the bus or not at all)")
        ok(!NovaGroupDm.append(dir, "agent-researcher", "opencode", "faked", 3000L), "an OpenCode line is refused by this core (it arrives over its link or not at all)")
        val thread = NovaGroupDm.thread(dir, "agent-researcher")
        ok(thread.size == 2 && thread[0].text == "direct question" && thread[1].text == "direct answer",
            "the DM thread reads back its own two lines in order")
        ok(NovaGroupDm.thread(dir, "nova").isEmpty(), "another member's DM thread is untouched (folders are per member)")

        NovaGroupDm.markRunning("agent-researcher")
        ok(NovaGroupDm.isRunning("agent-researcher") && !NovaGroupDm.isRunning("nova"),
            "the running standing is per member (simultaneity: one member's turn never marks another)")
        NovaGroupDm.unmarkRunning("agent-researcher")
        ok(!NovaGroupDm.isRunning("agent-researcher"), "the running standing clears")
    }

    private fun openCodeTurnLegs(scratch: File) {
        println("-- the OpenCode DM turn (NovaOpenCodeDirect.turnCore) --")
        // Happy turn + a perm ask that lands once and holds the settle.
        run {
            val dir = File(scratch, "oc-vault-1")
            dir.mkdirs()
            val root = pairedRoot()
            val wire = FakeTransport()
            val clock = FakeClock()
            NovaOpenCodeDirect.append(dir, "you", "fix the parser", 100L)
            val outcome = NovaOpenCodeDirect.turnCore(
                root, "token-1", wire, dir, "fix the parser",
                stopped = { false }, nowMs = clock.read, sleep = clock.sleep
            )
            ok(outcome.failure == null && !outcome.stopped, "the turn settles clean")
            ok(wire.count("/prompt") == 1, "the prompt crossed exactly once")
            val thread = NovaOpenCodeDirect.thread(dir)
            val ocLines = thread.filter { it.speaker == "opencode" }
            ok(ocLines.any { it.text.contains("DM answer from the PC") },
                "the session's answer lands in the DM thread under opencode")
            ok(ocLines.count { it.text.contains("OpenCode is asking") } == 1,
                "the perm ask lands its line exactly once (it stood for two reads)")
            ok(!NovaOpenCodeDirect.append(dir, "opencode", "authored locally", 200L),
                "append refuses the opencode speaker by construction (arrivals only)")
        }
        // Death named.
        run {
            val dir = File(scratch, "oc-vault-2")
            dir.mkdirs()
            val wire = FakeTransport()
            wire.failReads = true
            val clock = FakeClock()
            val outcome = NovaOpenCodeDirect.turnCore(
                pairedRoot(), "token-1", wire, dir, "hello",
                stopped = { false }, nowMs = clock.read, sleep = clock.sleep
            )
            ok(outcome.failure != null && outcome.landed == 0,
                "a dead link fails NAMED with nothing landed (never faked)")
            ok(NovaOpenCodeDirect.thread(dir).none { it.speaker == "opencode" },
                "no opencode line stands in the thread after the named failure")
        }
        // Unpaired.
        run {
            val dir = File(scratch, "oc-vault-3")
            dir.mkdirs()
            val clock = FakeClock()
            val outcome = NovaOpenCodeDirect.turnCore(
                JSONObject(), "token-1", FakeTransport(), dir, "hello",
                stopped = { false }, nowMs = clock.read, sleep = clock.sleep
            )
            ok(outcome.failure != null && outcome.failure.contains("not paired"),
                "an unpaired root fails named before any crossing")
        }
        // STOP fires the interrupt exactly once.
        run {
            val dir = File(scratch, "oc-vault-4")
            dir.mkdirs()
            val wire = FakeTransport()
            var stop = false
            wire.onFollowRead = { stop = true }
            val clock = FakeClock()
            val outcome = NovaOpenCodeDirect.turnCore(
                pairedRoot(), "token-1", wire, dir, "long job",
                stopped = { stop }, nowMs = clock.read, sleep = clock.sleep
            )
            ok(outcome.stopped, "STOP settles the DM turn stopped")
            ok(wire.count("/interrupt") == 1, "the interrupt crossed exactly once")
        }
    }

    private fun wiringPins(tree: File) {
        println("-- wiring (source pins) --")
        val srcDir = File(tree, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        ok(File(srcDir, "NovaGroupDm.kt").isFile, "NovaGroupDm.kt stands in the tree")
        ok(File(srcDir, "NovaOpenCodeDirect.kt").isFile, "NovaOpenCodeDirect.kt stands in the tree (the OpenCode member's DM core)")
        val export = src("NovaChatExport.kt")
        ok(!export.contains("\"OpenCode\""),
            "the share menu gains NO OpenCode entry (the DM lives inside the room, nowhere else)")
        val act = src("NovaMainActivity.kt")
        ok(act.contains("refreshDmPanel("), "the sheet renders the DM view")
        ok(act.contains("openDmView("), "the member tap opens the DM view")
        ok(act.contains("NovaOpenCodeDirect.sendFromPanel"), "the DM composer sends the OpenCode member down its own core")
        val chat = src("NovaChat.kt")
        ok(chat.contains("fun postGroupDmMessage("), "NovaChat carries the DM road")
        ok(chat.contains("addressedBot != null -> botWorkerSlug(addressedBot.id)"), "bot DMs route through their read-only worker seat")
        ok(chat.contains("fun groupBotNames()"), "enabled bot identities are available to the room roster")
        ok(chat.contains("NovaGroupChat.addresseeOf("), "the room's fan-out reads the line's addressee")
    }
}
