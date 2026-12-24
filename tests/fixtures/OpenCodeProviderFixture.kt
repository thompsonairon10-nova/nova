// OpenCodeProviderFixture — vc222 (build 31):
// §OPENCODE-PROVIDER proven at its seams, standalone.
//   Presence: the pure pairing half (paired + an origin
//     named) and the liveness half (probeLiveCore — GET
//     /api/info answering 2xx AS an OpenCode server);
//     unpaired / refused / garbage / unreachable all
//     read as ABSENT, and an unpaired root is never even
//     probed (no request crosses).
//   Routing: turnCore over a fake transport — his words
//     cross as a prompt to the DESIGNATED session only,
//     through the link's own path + body; the follow
//     renders the session's work through the seat's
//     renderer (the tool line lands as a step line, in
//     order, once); the session's final complete
//     assistant message lands as the turn's answer. The
//     door's seat/steering switches stand OFF throughout
//     — the provider is governed by pairing + liveness
//     only, per the order.
//   Honesty: a mid-turn death (the follow read throws)
//     ends the turn with the stage named and NO answer —
//     nothing falls back; a refused prompt and an
//     unpaired / undesignated turn fail named with zero
//     requests crossing; a pending permission ask holds
//     the settle until it clears; STOP fires the seat's
//     interrupt and settles stopped.
//   The pick: applyPick/providerOf over a chat record —
//     on, off (the field leaves whole), and the JSON
//     round-trip (the pick survives exactly as the chat
//     record survives).
//   The serving record: servedLine reads OpenCode, from
//     the record — and source pins prove the provider
//     core holds NO door to the chain machinery (no
//     NovaBrains, no walkChain, no sendSync, no
//     pickChain) and none of the fenced verbs, and that
//     the chat branch + the dropdown probe stand wired.
//
// The wire is a FAKE TRANSPORT (in-memory, recording) —
// no socket is opened; the live-server legs (a real
// /api/info answer, a real session serving a turn) are
// the phone-owed proof, named in the freeze report.
//
// Run: OpenCodeProviderFixture <tempdir> <treeRoot>

package com.nova.agent

import org.json.JSONObject
import java.io.File

private var failures = 0
private var checks = 0

private fun ok(cond: Boolean, label: String) {
    checks++
    if (cond) println("  PASS  $label")
    else { failures++; println("  FAIL  $label") }
}

/** The fake wire: scripted message reads (a queue — each
 *  GET of the messages path takes the next body), static
 *  routes for the rest, every request recorded. */
private class ProviderFakeTransport : NovaOpenCodeLink.OpenCodeTransport {
    data class Req(val method: String, val path: String, val token: String, val body: String?)

    val requests = ArrayList<Req>()
    var infoReply: NovaOpenCodeLink.Reply = NovaOpenCodeLink.Reply(200, INFO_BODY)
    var promptReply: NovaOpenCodeLink.Reply = NovaOpenCodeLink.Reply(200, "{}")
    var permBodies = ArrayList<String>()
    var messageBodies = ArrayList<String>()
    var throwOnMessagesAfter: Int = -1
    var onPrompt: (() -> Unit)? = null

    private var messageReads = 0

    override fun request(method: String, baseUrl: String, path: String, token: String, body: String?): NovaOpenCodeLink.Reply {
        requests.add(Req(method, path, token, body))
        return when {
            path == NovaOpenCodeLink.PATH_INFO -> infoReply
            path.contains("/prompt") -> {
                onPrompt?.invoke()
                promptReply
            }
            path.contains("/interrupt") -> NovaOpenCodeLink.Reply(200, "{}")
            path.contains("/permission") -> {
                val b = if (permBodies.isEmpty()) "[]" else permBodies.removeAt(0)
                NovaOpenCodeLink.Reply(200, b)
            }
            path.contains("/question") -> NovaOpenCodeLink.Reply(200, "[]")
            path.contains("/message") -> {
                messageReads++
                if (throwOnMessagesAfter >= 0 && messageReads > throwOnMessagesAfter) {
                    throw RuntimeException("connection reset (fixture)")
                }
                val b = if (messageBodies.isEmpty()) "[]" else messageBodies.removeAt(0)
                NovaOpenCodeLink.Reply(200, b)
            }
            else -> NovaOpenCodeLink.Reply(404, "{}")
        }
    }

    fun count(method: String, frag: String): Int =
        requests.count { it.method == method && it.path.contains(frag) }

    fun last(method: String, frag: String): Req? =
        requests.lastOrNull { it.method == method && it.path.contains(frag) }
}

private const val ORIGIN = "http://harlem-pc.ts.net:49374"
private const val TOKEN = "oct_FIXTURETOKEN_invented_0123456789abcdef"
private const val SESSION = "ses_new"
private const val INFO_BODY = """{"version":"2.0.0-fixture"}"""

private const val BASE_MSGS = """[
  {"info":{"id":"msg_u0","role":"user","time":{"created":1000}},"parts":[
    {"type":"text","text":"Earlier work"}]},
  {"info":{"id":"msg_a0","role":"assistant","time":{"created":2000,"completed":3000},"cost":0.001,"tokens":{"input":10,"output":5}},"parts":[
    {"type":"text","text":"Earlier answer."}]}
]"""

private const val WORKING_MSGS = """[
  {"info":{"id":"msg_u0","role":"user","time":{"created":1000}},"parts":[
    {"type":"text","text":"Earlier work"}]},
  {"info":{"id":"msg_a0","role":"assistant","time":{"created":2000,"completed":3000},"cost":0.001,"tokens":{"input":10,"output":5}},"parts":[
    {"type":"text","text":"Earlier answer."}]},
  {"info":{"id":"msg_u1","role":"user","time":{"created":10000}},"parts":[
    {"type":"text","text":"Fix the parser"}]},
  {"info":{"id":"msg_a1","role":"assistant","time":{"created":11000}},"parts":[
    {"type":"text","text":"Looking at the parser now."},
    {"type":"tool","callID":"call_1","tool":"read","state":{"status":"running","title":"Read parser.kt","input":{"filePath":"parser.kt"}}}]}
]"""

private const val DONE_MSGS = """[
  {"info":{"id":"msg_u0","role":"user","time":{"created":1000}},"parts":[
    {"type":"text","text":"Earlier work"}]},
  {"info":{"id":"msg_a0","role":"assistant","time":{"created":2000,"completed":3000},"cost":0.001,"tokens":{"input":10,"output":5}},"parts":[
    {"type":"text","text":"Earlier answer."}]},
  {"info":{"id":"msg_u1","role":"user","time":{"created":10000}},"parts":[
    {"type":"text","text":"Fix the parser"}]},
  {"info":{"id":"msg_a1","role":"assistant","time":{"created":11000,"completed":12000},"cost":0.0123,"tokens":{"input":1500,"output":250}},"parts":[
    {"type":"text","text":"Fixed — the parser compiles now."},
    {"type":"tool","callID":"call_1","tool":"read","state":{"status":"completed","title":"Read parser.kt","input":{"filePath":"parser.kt"},"output":"412 lines"}},
    {"type":"step-finish","reason":"stop"}]}
]"""

private const val PERMS_BODY = """[{"id":"per_1","sessionID":"ses_new","permission":"bash","patterns":["npm test"]}]"""

private fun pairedRoot(): JSONObject {
    val root = NovaOpenCodeLink.stateRoot(JSONObject())
    root.put("paired", true)
    root.put("origin", ORIGIN)
    root.put("road", "tailnet")
    root.put("sessionId", SESSION)
    root.put("sessionTitle", "Fix the parser")
    // The door's switches stand OFF — the provider is
    // not governed by them (the order's own shape).
    root.put("seatOn", false)
    root.put("steerOn", false)
    return root
}

/** A deterministic clock: sleep advances it. */
private class FakeClock {
    var now = 0L
    val sleep: (Long) -> Unit = { ms -> now += ms }
    val read: () -> Long = { now }
}

object OpenCodeProviderFixture {

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = if (args.size > 1) File(args[1]) else File(".")
        println("== OpenCodeProviderFixture ==")

        presenceChecks()
        routingChecks()
        honestyChecks()
        pickChecks()
        servingChecks()
        wiringPins(tree)

        println("OpenCodeProviderFixture: $checks checks, $failures failures")
        if (failures > 0) {
            println("OpenCodeProviderFixture: FAILURES PRESENT")
            kotlin.system.exitProcess(1)
        }
        println("OpenCodeProviderFixture: ALL PASS")
    }

    // ---------- presence ----------

    private fun presenceChecks() {
        println("-- presence --")
        val paired = pairedRoot()
        ok(NovaOpenCodeProvider.providerPaired(paired), "paired + origin named: the pairing half stands")
        val unpaired = NovaOpenCodeLink.stateRoot(JSONObject())
        ok(!NovaOpenCodeProvider.providerPaired(unpaired), "unpaired: the pairing half absent")
        val noOrigin = pairedRoot().also { it.put("origin", "") }
        ok(!NovaOpenCodeProvider.providerPaired(noOrigin), "paired but no origin named: absent")

        val live = ProviderFakeTransport()
        ok(NovaOpenCodeProvider.probeLiveCore(paired, TOKEN, live), "live /api/info answering as the server: the entry stands")
        val refused = ProviderFakeTransport().also { it.infoReply = NovaOpenCodeLink.Reply(500, "{}") }
        ok(!NovaOpenCodeProvider.probeLiveCore(paired, TOKEN, refused), "info refused (HTTP 500): absent")
        val garbage = ProviderFakeTransport().also { it.infoReply = NovaOpenCodeLink.Reply(200, "<html>not a server</html>") }
        ok(!NovaOpenCodeProvider.probeLiveCore(paired, TOKEN, garbage), "info answering garbage: absent (never a fake pick)")
        val throwing = object : NovaOpenCodeLink.OpenCodeTransport {
            override fun request(method: String, baseUrl: String, path: String, token: String, body: String?): NovaOpenCodeLink.Reply {
                throw RuntimeException("no route to host (fixture)")
            }
        }
        ok(!NovaOpenCodeProvider.probeLiveCore(paired, TOKEN, throwing), "info unreachable (the wire throws): absent")
        val probeCount = live.requests.size
        ok(!NovaOpenCodeProvider.probeLiveCore(unpaired, TOKEN, live) && live.requests.size == probeCount,
            "unpaired: the probe never crosses (no request recorded)")
    }

    // ---------- routing ----------

    private fun routingChecks() {
        println("-- routing --")
        val wire = ProviderFakeTransport()
        wire.messageBodies.addAll(listOf(BASE_MSGS, WORKING_MSGS, DONE_MSGS, DONE_MSGS, DONE_MSGS, DONE_MSGS))
        val clock = FakeClock()
        val stepped = ArrayList<String>()
        val outcome = NovaOpenCodeProvider.turnCore(
            pairedRoot(), TOKEN, wire, "Fix the parser",
            stopped = { false },
            nowMs = clock.read,
            sleep = clock.sleep,
            onStep = { stepped.add(it.text) }
        )
        val prompt = wire.last("POST", "/prompt")
        ok(prompt != null && prompt.path == NovaOpenCodeLink.promptPath(SESSION), "the prompt crossed to the designated session's own path")
        ok(prompt != null && prompt.token == TOKEN, "the prompt crossed under the vault's token")
        ok(prompt != null && prompt.body == NovaOpenCodeLink.promptBody("Fix the parser"), "the prompt body is the link's own builder, his words verbatim")
        ok(wire.count("POST", "/prompt") == 1, "exactly one prompt crossed")
        ok(outcome.failure == null && !outcome.stopped, "the turn served (no failure, not stopped)")
        ok(outcome.answer == "Fixed — the parser compiles now.", "the session's final complete assistant message is the turn's answer")
        ok(outcome.stepLines.any { it.text.startsWith("✓ Read parser.kt") }, "the session's work rendered through the seat's renderer (the tool line stands as a step line)")
        ok(stepped == outcome.stepLines.map { it.text }, "onStep fired per rendered line, in the session's order")
        ok(!outcome.stepLines.any { it.text.contains("Earlier answer.") }, "the baseline never re-renders (only this turn's work stands)")
    }

    // ---------- honesty ----------

    private fun honestyChecks() {
        println("-- honesty --")
        // Mid-turn death: the follow read dies after the
        // session stood working — the turn ends named,
        // with NO answer (nothing falls back).
        val wire = ProviderFakeTransport()
        wire.messageBodies.addAll(listOf(BASE_MSGS, WORKING_MSGS))
        wire.throwOnMessagesAfter = 2
        val clock = FakeClock()
        val death = NovaOpenCodeProvider.turnCore(
            pairedRoot(), TOKEN, wire, "Fix the parser",
            stopped = { false }, nowMs = clock.read, sleep = clock.sleep, onStep = {}
        )
        ok(death.failure != null && death.failure!!.contains("stopped answering mid-turn"), "mid-turn death: the failure names the stage (the server went silent at a follow read)")
        ok(death.answer.isEmpty() && !death.stopped, "mid-turn death: no answer stands — nothing fell back to the chain")

        // A refused prompt: named, nothing served.
        val refusing = ProviderFakeTransport()
        refusing.messageBodies.add(BASE_MSGS)
        refusing.promptReply = NovaOpenCodeLink.Reply(500, """{"error":"session is gone"}""")
        val clock2 = FakeClock()
        val refused = NovaOpenCodeProvider.turnCore(
            pairedRoot(), TOKEN, refusing, "Fix the parser",
            stopped = { false }, nowMs = clock2.read, sleep = clock2.sleep, onStep = {}
        )
        ok(refused.failure != null && refused.failure!!.contains("refused the prompt (HTTP 500)"), "a refused prompt fails named with its HTTP code")
        ok(refused.answer.isEmpty(), "a refused prompt serves no answer")

        // Unpaired: named, and nothing crosses at all.
        val silent = ProviderFakeTransport()
        val clock3 = FakeClock()
        val unpaired = NovaOpenCodeProvider.turnCore(
            NovaOpenCodeLink.stateRoot(JSONObject()), TOKEN, silent, "Fix the parser",
            stopped = { false }, nowMs = clock3.read, sleep = clock3.sleep, onStep = {}
        )
        ok(unpaired.failure != null && unpaired.failure!!.contains("not paired"), "unpaired: the turn fails named")
        ok(silent.requests.isEmpty(), "unpaired: zero requests crossed")

        // Undesignated: named, nothing crosses.
        val noSession = pairedRoot().also { it.put("sessionId", "") }
        val silent2 = ProviderFakeTransport()
        val clock4 = FakeClock()
        val undesignated = NovaOpenCodeProvider.turnCore(
            noSession, TOKEN, silent2, "Fix the parser",
            stopped = { false }, nowMs = clock4.read, sleep = clock4.sleep, onStep = {}
        )
        ok(undesignated.failure != null && undesignated.failure!!.contains("No OpenCode session is designated"), "undesignated: the turn fails named")
        ok(silent2.requests.isEmpty(), "undesignated: zero requests crossed")

        // A pending ask holds the settle until it clears.
        val held = ProviderFakeTransport()
        held.messageBodies.addAll(listOf(BASE_MSGS, DONE_MSGS, DONE_MSGS, DONE_MSGS, DONE_MSGS, DONE_MSGS, DONE_MSGS, DONE_MSGS))
        held.permBodies.addAll(listOf(PERMS_BODY, PERMS_BODY, PERMS_BODY, PERMS_BODY))
        val clock5 = FakeClock()
        val heldOutcome = NovaOpenCodeProvider.turnCore(
            pairedRoot(), TOKEN, held, "Fix the parser",
            stopped = { false }, nowMs = clock5.read, sleep = clock5.sleep, onStep = {}
        )
        ok(heldOutcome.failure == null && heldOutcome.answer == "Fixed — the parser compiles now.", "the held turn serves once the ask clears")
        ok(clock5.now >= 7_500L, "the settle waited out the pending ask (the turn could not settle while his answer was owed)")

        // STOP: the interrupt fires; the turn settles stopped.
        val stopWire = ProviderFakeTransport()
        stopWire.messageBodies.addAll(listOf(BASE_MSGS, WORKING_MSGS, WORKING_MSGS))
        var stopNow = false
        stopWire.onPrompt = { stopNow = true }
        val clock6 = FakeClock()
        val stoppedOutcome = NovaOpenCodeProvider.turnCore(
            pairedRoot(), TOKEN, stopWire, "Fix the parser",
            stopped = { stopNow }, nowMs = clock6.read, sleep = clock6.sleep, onStep = {}
        )
        ok(stoppedOutcome.stopped && stoppedOutcome.answer.isEmpty() && stoppedOutcome.failure == null, "STOP settles the turn stopped, no answer dressed as served")
        ok(stopWire.count("POST", "/interrupt") == 1, "STOP fired the seat's interrupt at the session")
    }

    // ---------- the pick ----------

    private fun pickChecks() {
        println("-- the per-chat pick --")
        val chat = JSONObject().put("id", "chat_1").put("title", "New chat")
        ok(!NovaOpenCodeProvider.providerOf(chat), "a fresh chat carries no provider pick (the chain serves)")
        NovaOpenCodeProvider.applyPick(chat, true)
        ok(NovaOpenCodeProvider.providerOf(chat), "applyPick(on): the pick stands on the record")
        val roundTripped = JSONObject(chat.toString())
        ok(NovaOpenCodeProvider.providerOf(roundTripped), "the pick survives the record's JSON round-trip (it survives as the chat survives)")
        NovaOpenCodeProvider.applyPick(roundTripped, false)
        ok(!NovaOpenCodeProvider.providerOf(roundTripped) && !roundTripped.has(NovaOpenCodeProvider.CHAT_FIELD),
            "applyPick(off): the field leaves whole — no empty standing pick")
        ok(NovaOpenCodeProvider.isProviderChat(chat) && !NovaOpenCodeProvider.isProviderChat(null),
            "isProviderChat reads the record and is null-safe for routing")
    }

    // ---------- the serving record ----------

    private fun servingChecks() {
        println("-- the serving record --")
        ok(NovaOpenCodeProvider.SERVING_NAME == "OpenCode", "the serving name of record is OpenCode")
        ok(
            NovaOpenCodeProvider.servedLine("Fix the parser") ==
                "Answered by: OpenCode · session \"Fix the parser\" · provider turn (vc222 §OPENCODE-PROVIDER).",
            "the served line names OpenCode and the session, from the record"
        )
    }

    // ---------- source pins ----------

    private fun wiringPins(tree: File) {
        println("-- source pins --")
        val src = File(tree, "project/src/com/nova/agent")
        val provider = File(src, "NovaOpenCodeProvider.kt")
        ok(provider.isFile, "NovaOpenCodeProvider.kt stands in production source")
        val providerText = if (provider.isFile) provider.readText() else ""
        ok(!providerText.contains("NovaBrains"), "the provider core holds NO NovaBrains reference (no chain door exists to fall back through)")
        ok(!providerText.contains("walkChain") && !providerText.contains("sendSync") && !providerText.contains("pickChain"),
            "the provider core names no chain machinery at all")
        ok(!providerText.contains("\"/shell\"") && !providerText.contains("\"/command\"") && !providerText.contains("\"/revert\""),
            "the fenced verbs stay absent on the provider road")
        val chatText = File(src, "NovaChat.kt").readText()
        ok(!chatText.contains("fun runOpenCodeProviderTurn("), "NovaChat does not serve main-chat turns through an OpenCode model provider")
        ok(!chatText.contains("if (chatProviderOpenCode(ctx.chatId))"), "NovaChat does not branch main-chat turns on an OpenCode provider pick")
        val mainText = File(src, "NovaMainActivity.kt").readText()
        ok(mainText.contains("NovaOpenCodeProvider.probeLiveAsync"), "group DM presence still probes the paired OpenCode session")
        ok(!mainText.contains("NovaChat.setChatProvider(activeId, true)"), "the model dropdown does not pick a chat to OpenCode")
        ok(!mainText.contains("NovaOpenCodeConsole"), "the model dropdown carries no OpenCode Console catalog")
        ok(!File(src, "NovaOpenCodeConsole.kt").exists(), "the OpenCode Console model catalog is removed")
    }
}
