// OpenCodeLinkFixture — vc220 (build 29, leg 2): the
// OpenCode link + seat proven at their seams, standalone
// — no chat-turn costumes (the owner's no-fluff law).
//
//   Intake: the pairing link's STRUCTURE on canned
//     samples with FABRICATED values (host
//     harlem-pc.ts.net, invented code/token-shaped
//     strings — no live credential appears in this file);
//     the road classification (tailnet / LAN / remote
//     tunnel); the loopback refusal, named; the bare
//     code's rule (an origin must already stand);
//     refusals never echo the code.
//   Vault round-trip: pairCore against a fake transport
//     + a fake vault door — the token lands in the vault
//     door and NOWHERE in the settings root; a spent code
//     (401) fails named and pairs nothing; a vault that
//     refuses the store pairs nothing; unpairCore clears
//     both.
//   Connection honesty: checkCore against the fake
//     transport — info + session list answering verifies
//     and designates the most recently active top-level
//     session (a child session never designates); a 401
//     names the PC signing every session out; a garbage
//     info answer never verifies; an unreachable server
//     is "paired, not reachable," in those words.
//   The watch: pollCore lands the session's traffic in
//     the room VERBATIM as opencode lines — its text, its
//     settled steps rendered from the parts (✓/✗ lines,
//     the subtask, the finish line with cost + tokens) —
//     once (the seen ring); a running step does NOT land
//     (it stands in the door's live line instead); a
//     half-streamed text does NOT land; standing
//     permission + question asks land once and stand
//     pending; append("opencode") is refused by
//     construction — the seat never authors locally.
//   The follow: a scripted event stream — an event for
//     another session is ignored, a permission.asked
//     triggers a re-read, and when the stream ends the
//     follow re-reads before it reports (the charter's
//     reconnect discipline); the stream's path is the
//     designated session's event door.
//   Steering: the address rule (a line is addressed only
//     when it opens with the seat's name); steerCore's
//     POST hits the designated session's prompt door with
//     his words verbatim under the token, only while the
//     steering switch stands; a stopped turn's prompt
//     never crosses (the transport records no request).
//   STOP: interruptCore fires the session's interrupt
//     verb and clears the executing read.
//   His answers: answerPermissionCore crosses HIS reply
//     value ("once") in the reply body at the charter's
//     path, and refuses any other value; a blank question
//     answer sends nothing; his question words cross
//     verbatim; the reject verb crosses on his refusal.
//     Source pins prove the reply paths are called ONLY
//     from the answer cores (never from the watch, the
//     follow, the renderer, or the steer road) and that
//     the door is their only production caller.
//   Absence, grep-proven: no shell verb, no command verb,
//     no revert verb path exists in the leg's production
//     files; the room/door/stop wiring pins stand.
//
// The wire is a FAKE TRANSPORT (in-memory, recording
// every request) — no socket is opened, so this fixture
// runs whole in any context; the production transport's
// own proof is the compile + the device pairing owed.
//
// Run: OpenCodeLinkFixture <tempdir> <treeRoot>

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

/** A fake vault door: the token's home for the fixture,
 *  standing exactly where NovaVault stands in production. */
private class OcFakeVault : NovaOpenCodeLink.TokenVault {
    var held: String = ""
    var refuseStore: Boolean = false
    override fun store(token: String): Boolean {
        if (refuseStore) return false
        held = token
        return true
    }
    override fun read(): String = held
    override fun remove() { held = "" }
}

/** The fake wire: an in-memory transport speaking the
 *  server's documented surface from canned bodies,
 *  recording every request so the fixture can see
 *  exactly what crossed. No socket is ever opened. */
private class OcFakeTransport : NovaOpenCodeLink.OpenCodeTransport {
    data class Req(val method: String, val baseUrl: String, val path: String, val token: String, val body: String?)

    val requests = ArrayList<Req>()
    val routes = HashMap<String, (Req) -> NovaOpenCodeLink.Reply>()
    var throwOn: String = ""

    fun route(method: String, path: String, code: Int, body: String) {
        routes["$method $path"] = { NovaOpenCodeLink.Reply(code, body) }
    }

    override fun request(method: String, baseUrl: String, path: String, token: String, body: String?): NovaOpenCodeLink.Reply {
        val req = Req(method, baseUrl, path, token, body)
        requests.add(req)
        if (throwOn.isNotEmpty() && path.contains(throwOn)) {
            throw RuntimeException("no route to host (fixture)")
        }
        val handler = routes["$method $path"] ?: return NovaOpenCodeLink.Reply(404, "{}")
        return handler(req)
    }

    fun count(method: String, path: String): Int =
        requests.count { it.method == method && it.path == path }

    fun last(method: String, path: String): Req? =
        requests.lastOrNull { it.method == method && it.path == path }
}

/** A scripted event stream: delivers its lines, then
 *  ends with its scripted reason. */
private class OcFakeStream(
    private val lines: List<String>,
    private val endReason: String
) : NovaOpenCodeLink.OpenCodeEventStream {
    var seenPath: String = ""
    var seenBase: String = ""
    override fun stream(baseUrl: String, path: String, token: String, onLine: (String) -> Unit): String {
        seenBase = baseUrl
        seenPath = path
        for (l in lines) onLine(l)
        return endReason
    }
}

private const val ORIGIN = "http://harlem-pc.ts.net:49374"
private const val CODE = "ocpairCODE123invented"
private const val TOKEN = "oct_FIXTURETOKEN_invented_0123456789abcdef"

private val INFO = """{"version":"2.0.0-fixture"}"""
private val SESSIONS = """{"data":[
  {"id":"ses_new","title":"Fix the parser","directory":"/home/harlem/proj","time":{"created":1000,"updated":9000}},
  {"id":"ses_child","title":"child scan","parentID":"ses_new","time":{"created":2000,"updated":9500}},
  {"id":"ses_old","title":"Older work","directory":"/home/harlem/other","time":{"created":500,"updated":3000}}
]}"""
private val SESSIONS_NO_OLD = """{"data":[
  {"id":"ses_new","title":"Fix the parser","directory":"/home/harlem/proj","time":{"created":1000,"updated":9000}},
  {"id":"ses_child","title":"child scan","parentID":"ses_new","time":{"created":2000,"updated":9500}}
]}"""
private val MESSAGES = """[
  {"info":{"id":"msg_u1","role":"user","time":{"created":10000}},"parts":[
    {"type":"text","text":"Fix the parser bug"}]},
  {"info":{"id":"msg_a1","role":"assistant","time":{"created":11000,"completed":12000},"cost":0.0123,"tokens":{"input":1500,"output":250}},"parts":[
    {"type":"text","text":"Looking at the parser now."},
    {"type":"tool","callID":"call_1","tool":"read","state":{"status":"completed","title":"Read parser.kt","input":{"filePath":"parser.kt"},"output":"412 lines"}},
    {"type":"tool","callID":"call_2","tool":"edit","state":{"status":"error","title":"Edit parser.kt","input":{"filePath":"parser.kt"},"error":"patch did not apply"}},
    {"type":"subtask","description":"Scan the repo for other parsers","agent":"explore"},
    {"type":"step-finish","reason":"tool-calls"}]},
  {"info":{"id":"msg_a2","role":"assistant","time":{"created":13000}},"parts":[
    {"type":"text","text":"Half-written thought"},
    {"type":"tool","callID":"call_3","tool":"bash","state":{"status":"running","title":"Run the tests","input":{"command":"./test.sh"}}}]}
]"""
private val PERMS = """[{"id":"per_1","sessionID":"ses_new","permission":"bash","patterns":["npm test"]}]"""
private val QUESTIONS = """[{"id":"que_1","sessionID":"ses_new","questions":[{"header":"Scope","question":"Fix only the parser, or the lexer too?","options":[{"label":"Parser only"},{"label":"Both"}]}]}]"""

private fun freshRoot(): JSONObject =
    NovaOpenCodeLink.stateRoot(JSONObject())

private fun pairedRoot(): JSONObject {
    val root = freshRoot()
    root.put("paired", true)
    root.put("origin", ORIGIN)
    root.put("road", "tailnet")
    return root
}

private fun liveRoot(): JSONObject {
    val root = pairedRoot()
    root.put("seatOn", true)
    root.put("sessionId", "ses_new")
    root.put("sessionTitle", "Fix the parser")
    return root
}

object OpenCodeLinkFixture {

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0])
        val tree = if (args.size > 1) File(args[1]) else File(".")
        println("== OpenCodeLinkFixture ==")

        intakeChecks()
        pairChecks()
        checkChecks()
        watchChecks(tmp)
        followChecks(tmp)
        steerChecks()
        answerChecks()
        wiringPins(tree)

        println("OpenCodeLinkFixture: $checks checks, $failures failures")
        if (failures > 0) {
            println("OpenCodeLinkFixture: FAILURES PRESENT")
            kotlin.system.exitProcess(1)
        }
        println("OpenCodeLinkFixture: ALL PASS")
    }

    // ---------- intake ----------

    private fun intakeChecks() {
        println("-- intake --")
        val link = NovaOpenCodeLink.parsePairingInput("$ORIGIN/auth/connect/$CODE", "")
        ok(link.ok && link.origin == ORIGIN && link.code == CODE, "the full link parses to origin + code")
        ok(link.road == NovaOpenCodeLink.Road.TAILNET, "a .ts.net origin classifies as the tailnet road")

        val lan = NovaOpenCodeLink.parsePairingInput("http://192.168.1.20:49374/auth/connect/$CODE", "")
        ok(lan.ok && lan.road == NovaOpenCodeLink.Road.LAN, "a private address classifies as the LAN road")
        val tunnel = NovaOpenCodeLink.parsePairingInput("https://abc123.opentunnel.xyz/auth/connect/$CODE", "")
        ok(tunnel.ok && tunnel.road == NovaOpenCodeLink.Road.TUNNEL, "an opentunnel origin classifies as the remote tunnel road")
        ok(NovaOpenCodeLink.roadOf("http://100.64.3.4:49374") == NovaOpenCodeLink.Road.TAILNET, "a 100.64/10 address classifies as tailnet")
        ok(NovaOpenCodeLink.roadOf("http://10.0.0.5:49374") == NovaOpenCodeLink.Road.LAN, "a 10/8 address classifies as LAN")

        val loop = NovaOpenCodeLink.parsePairingInput("http://127.0.0.1:49374/auth/connect/$CODE", "")
        ok(!loop.ok && loop.reason.contains("loopback"), "a localhost link refuses, named as the loopback it is")
        ok(!loop.reason.contains(CODE), "a refusal never echoes the pairing code")

        val bareNoOrigin = NovaOpenCodeLink.parsePairingInput(CODE, "")
        ok(!bareNoOrigin.ok && bareNoOrigin.reason.contains("names no computer"), "a bare code with no standing origin refuses, named")
        val bare = NovaOpenCodeLink.parsePairingInput(CODE, ORIGIN)
        ok(bare.ok && bare.origin == ORIGIN && bare.code == CODE, "a bare code redeems against the standing origin")

        val notLink = NovaOpenCodeLink.parsePairingInput("https://example.com/some/page", "")
        ok(!notLink.ok, "a non-pairing URL refuses")
        val empty = NovaOpenCodeLink.parsePairingInput("   ", "")
        ok(!empty.ok, "an empty input refuses")
        val short = NovaOpenCodeLink.parsePairingInput("$ORIGIN/auth/connect/abc", "")
        ok(!short.ok, "a damaged code refuses")
    }

    // ---------- pairing ----------

    private fun pairChecks() {
        println("-- pairing --")
        val transport = OcFakeTransport()
        transport.route("GET", "/auth/connect/$CODE", 200, """{"token":"$TOKEN"}""")
        val vault = OcFakeVault()
        val root = freshRoot()
        val (paired, report) = NovaOpenCodeLink.pairCore(root, "$ORIGIN/auth/connect/$CODE", transport, vault)
        ok(paired, "pairCore pairs on the server's token answer ($report)")
        ok(vault.held == TOKEN, "the token lands in the vault door")
        ok(!root.toString().contains(TOKEN), "the token stands NOWHERE in the settings root")
        ok(NovaOpenCodeLink.isPaired(root) && NovaOpenCodeLink.originOf(root) == ORIGIN, "the pairing records the origin")
        ok(!NovaOpenCodeLink.seatOn(root) && !NovaOpenCodeLink.steerOn(root), "pairing alone opens nothing — both switches stand off")
        ok(!root.optBoolean("verified", false), "a fresh pairing is unverified until a check proves it")
        val redeem = transport.last("GET", "/auth/connect/$CODE")
        ok(redeem != null && redeem.token.isEmpty(), "the redemption itself carries no auth — the code is the credential")

        // A spent code: 401, named, nothing paired.
        val spentTransport = OcFakeTransport()
        spentTransport.route("GET", "/auth/connect/$CODE", 401, """{"error":"invalid or expired"}""")
        val spentVault = OcFakeVault()
        val spentRoot = freshRoot()
        val (spentOk, spentWhy) = NovaOpenCodeLink.pairCore(spentRoot, "$ORIGIN/auth/connect/$CODE", spentTransport, spentVault)
        ok(!spentOk && spentWhy.contains("work once and live five minutes"), "a spent code fails named (codes work once, five minutes)")
        ok(!NovaOpenCodeLink.isPaired(spentRoot) && spentVault.held.isEmpty(), "a spent code pairs nothing and stores nothing")
        ok(!spentWhy.contains(CODE), "the spent-code refusal never echoes the code")

        // A vault that refuses the store: nothing pairs.
        val refuseTransport = OcFakeTransport()
        refuseTransport.route("GET", "/auth/connect/$CODE", 200, """{"token":"$TOKEN"}""")
        val refuseVault = OcFakeVault()
        refuseVault.refuseStore = true
        val refuseRoot = freshRoot()
        val (refuseOk, refuseWhy) = NovaOpenCodeLink.pairCore(refuseRoot, "$ORIGIN/auth/connect/$CODE", refuseTransport, refuseVault)
        ok(!refuseOk && refuseWhy.contains("could not be encrypted"), "a vault refusal fails the pairing named")
        ok(!NovaOpenCodeLink.isPaired(refuseRoot), "a vault refusal leaves nothing paired")

        // Unpair forgets both doors entire.
        val unpairRoot = pairedRoot()
        unpairRoot.put("seatOn", true)
        unpairRoot.put("steerOn", true)
        val unpairVault = OcFakeVault()
        unpairVault.held = TOKEN
        NovaOpenCodeLink.unpairCore(unpairRoot, unpairVault)
        ok(!NovaOpenCodeLink.isPaired(unpairRoot) && NovaOpenCodeLink.originOf(unpairRoot).isEmpty(), "unpair forgets the pairing + the origin")
        ok(!NovaOpenCodeLink.seatOn(unpairRoot) && !NovaOpenCodeLink.steerOn(unpairRoot), "unpair closes both roads")
        ok(unpairVault.held.isEmpty(), "unpair removes the token through the vault door")
        ok(NovaOpenCodeLink.VAULT_SLOT == "opencode-link", "the token's vault slot is opencode-link")
    }

    // ---------- connection honesty ----------

    private fun checkChecks() {
        println("-- connection honesty --")
        val transport = OcFakeTransport()
        transport.route("GET", "/api/info", 200, INFO)
        transport.route("GET", "/api/session", 200, SESSIONS)
        val root = pairedRoot()
        val (okCheck, report) = NovaOpenCodeLink.checkCore(root, TOKEN, transport, 1_700_000_000_000L)
        ok(okCheck, "info + session list answering verifies the pairing ($report)")
        ok(root.optBoolean("verified", false), "the verified flag stands after a live check")
        ok(NovaOpenCodeLink.designatedId(root) == "ses_new", "the check designates the most recently active session")
        ok(root.optString("sessionTitle", "") == "Fix the parser", "the designation carries the session's title")
        val sessions = NovaOpenCodeLink.parseSessions(SESSIONS)!!
        ok(NovaOpenCodeLink.defaultSession(sessions)?.id == "ses_new", "a child session never designates over its parent")

        // A standing pick that still stands is kept; a
        // gone pick falls back to the most recent.
        NovaOpenCodeLink.setDesignated(root, "ses_old", "Older work")
        NovaOpenCodeLink.checkCore(root, TOKEN, transport, 1_700_000_100_000L)
        ok(NovaOpenCodeLink.designatedId(root) == "ses_old", "a standing designation that still stands is kept")
        transport.route("GET", "/api/session", 200, SESSIONS_NO_OLD)
        NovaOpenCodeLink.checkCore(root, TOKEN, transport, 1_700_000_200_000L)
        ok(NovaOpenCodeLink.designatedId(root) == "ses_new", "a gone designation falls back to the most recently active")

        // A 401 names the global sign-out, never verifies.
        val t401 = OcFakeTransport()
        t401.route("GET", "/api/info", 401, """{"error":"unauthorized"}""")
        val r401 = pairedRoot()
        val (ok401, why401) = NovaOpenCodeLink.checkCore(r401, TOKEN, t401, 1_700_000_000_000L)
        ok(!ok401 && why401.contains("signed every session out"), "a 401 is named as the PC signing every session out")
        ok(!r401.optBoolean("verified", false), "a refused token never verifies")

        // A garbage info answer never verifies.
        val tGarbage = OcFakeTransport()
        tGarbage.route("GET", "/api/info", 200, "this is not json")
        val rGarbage = pairedRoot()
        val (okGarbage, whyGarbage) = NovaOpenCodeLink.checkCore(rGarbage, TOKEN, tGarbage, 1_700_000_000_000L)
        ok(!okGarbage && whyGarbage.contains("did not read as an OpenCode server"), "a garbage info answer never verifies")

        // An unreachable server: paired, not reachable.
        val tDead = OcFakeTransport()
        tDead.throwOn = "/api/info"
        val rDead = pairedRoot()
        val (okDead, whyDead) = NovaOpenCodeLink.checkCore(rDead, TOKEN, tDead, 1_700_000_000_000L)
        ok(!okDead && whyDead.contains("paired, not reachable"), "an unreachable server is paired, not reachable — in those words")

        // No token in the vault: named, nothing verified.
        val rNoToken = pairedRoot()
        val (okNoToken, whyNoToken) = NovaOpenCodeLink.checkCore(rNoToken, "", transport, 1_700_000_000_000L)
        ok(!okNoToken && whyNoToken.contains("vault holds no session token"), "an empty vault names the incomplete pairing")

        // The switches refuse while unpaired, named, and
        // stand independent while paired.
        val rSwitch = freshRoot()
        ok(NovaOpenCodeLink.setSeat(rSwitch, true) != null, "the seat switch refuses while unpaired, named")
        ok(NovaOpenCodeLink.setSteer(rSwitch, true) != null, "the steering switch refuses while unpaired, named")
        val rBoth = pairedRoot()
        NovaOpenCodeLink.setSeat(rBoth, true)
        ok(NovaOpenCodeLink.seatLive(rBoth) && !NovaOpenCodeLink.steerLive(rBoth), "the seat stands without steering — the switches are never merged")
        NovaOpenCodeLink.setSteer(rBoth, true)
        ok(NovaOpenCodeLink.steerLive(rBoth), "steering stands only with the seat AND its own switch")
    }

    // ---------- the watch ----------

    private fun watchTransport(): OcFakeTransport {
        val t = OcFakeTransport()
        t.route("GET", "/api/session/ses_new/message", 200, MESSAGES)
        t.route("GET", "/api/session/ses_new/permission", 200, PERMS)
        t.route("GET", "/api/session/ses_new/question", 200, QUESTIONS)
        return t
    }

    private fun watchChecks(tmp: File) {
        println("-- the watch --")
        val dir = File(tmp, "store-watch")
        dir.mkdirs()
        val transport = watchTransport()
        val root = liveRoot()
        val landed = NovaOpenCodeSeat.pollCore(root, TOKEN, transport, dir, force = true, nowMs = 1_700_000_000_000L)
        ok(landed == 8, "one re-read lands 8 lines (6 session + 1 permission ask + 1 question ask); landed $landed")
        val thread = NovaGroupChat.thread(dir)
        ok(thread.all { it.speaker == NovaGroupChat.SPEAKER_OPENCODE }, "every landed line wears the opencode speaker")
        val texts = thread.map { it.text }
        ok(texts.any { it == "Fix the parser bug" }, "the prompt lands verbatim")
        ok(texts.any { it == "Looking at the parser now." }, "the session's text lands verbatim")
        ok(texts.any { it == "✓ Read parser.kt — 412 lines" }, "a completed step renders from its part (title + output)")
        ok(texts.any { it == "✗ Edit parser.kt — patch did not apply" }, "an errored step renders with its error")
        ok(texts.any { it.startsWith("↳ Subtask (explore): Scan the repo") }, "a subtask renders inside its parent's steps")
        ok(texts.any { it.startsWith("Step finished — 1500 tokens in, 250 out") && it.contains("$0.0123") }, "the finish line carries the message's own cost + tokens")
        ok(texts.none { it.contains("Half-written thought") }, "a half-streamed text never lands")
        ok(texts.none { it.contains("Run the tests") }, "a running step never lands as a room line")
        ok(texts.any { it.contains("bash — npm test") && it.contains("Settings › Link › OpenCode") }, "the permission ask lands in the server's fields, naming where he answers")
        ok(texts.any { it.contains("Fix only the parser, or the lexer too?") }, "the question ask lands in the agent's own words")
        ok(root.optBoolean("sessionActive", false), "the read stands the session executing (a tool is running)")
        ok(root.optString("lastStepLine", "") == "Run the tests — running", "the running step stands in the door's live line")
        ok(NovaOpenCodeLink.permsOf(root).size == 1 && NovaOpenCodeLink.questionsOf(root).size == 1, "both asks stand pending in the root")

        // The seen ring: a second re-read lands nothing.
        val again = NovaOpenCodeSeat.pollCore(root, TOKEN, transport, dir, force = true, nowMs = 1_700_000_100_000L)
        ok(again == 0, "a second re-read lands nothing twice (the seen ring)")

        // The renderer, purely: the same discipline
        // without the room.
        val messages = NovaOpenCodeLink.parseMessages(MESSAGES)!!
        val rendered = NovaOpenCodeSeat.renderNew(messages, emptySet())
        ok(rendered.size == 6, "the renderer emits exactly the 6 settled lines")
        ok(NovaOpenCodeSeat.renderNew(messages, rendered.map { it.key }.toSet()).isEmpty(), "the renderer re-emits nothing already seen")
        ok(NovaOpenCodeSeat.runningStepLine(messages) == "Run the tests — running", "the running-step line names the running tool")
        ok(NovaOpenCodeSeat.sessionActive(messages), "a running tool part reads as the session executing")

        // The seat never authors: append refuses the
        // speaker by construction.
        val before = NovaGroupChat.thread(dir).size
        ok(!NovaGroupChat.append(dir, NovaGroupChat.SPEAKER_OPENCODE, "composed locally", 1_700_000_200_000L), "append(opencode) refuses — the seat never authors locally")
        ok(NovaGroupChat.thread(dir).size == before, "the refused line never lands")

        // The roster + names carry the seat.
        val roster = NovaGroupChat.participants(emptyList(), opencodeSeat = true)
        ok(roster.any { it.id == "opencode" && it.name == "OpenCode" }, "the roster seats OpenCode while its switch stands")
        ok(NovaGroupChat.participants(emptyList()).none { it.id == "opencode" }, "no seat at the table while the switch is off")
        ok(NovaGroupChat.nameFor("opencode", emptyList()) == "OpenCode", "the seat's name is OpenCode")

        // The seat gate: switch off, the watch reads
        // nothing and lands nothing.
        val offRoot = liveRoot()
        offRoot.put("seatOn", false)
        val offTransport = watchTransport()
        val offLanded = NovaOpenCodeSeat.pollCore(offRoot, TOKEN, offTransport, dir, force = true, nowMs = 1_700_000_300_000L)
        ok(offLanded == 0 && offTransport.requests.isEmpty(), "with the seat off, the watch makes no request and lands nothing")
    }

    // ---------- the follow ----------

    private fun followChecks(tmp: File) {
        println("-- the follow --")
        // The event line reader, purely.
        val ev = NovaOpenCodeLink.parseEventLine("""data: {"type":"permission.asked","properties":{"sessionID":"ses_new","id":"per_1"}}""")
        ok(ev != null && ev.type == "permission.asked" && ev.sessionId == "ses_new", "an SSE data line reads as its event")
        ok(NovaOpenCodeLink.parseEventLine(": heartbeat") == null, "a heartbeat reads as no event")
        ok(NovaOpenCodeLink.parseEventLine("data: [DONE]") == null, "the done marker reads as no event")
        ok(NovaOpenCodeLink.parseEventLine("not json at all") == null, "a garbage line reads as no event")

        val dir = File(tmp, "store-follow")
        dir.mkdirs()
        val transport = watchTransport()
        val stream = OcFakeStream(
            listOf(
                """data: {"type":"message.part.updated","properties":{"sessionID":"ses_other"}}""",
                """data: {"type":"permission.asked","properties":{"sessionID":"ses_new","id":"per_1"}}""",
                ": heartbeat",
                "garbage line"
            ),
            "the server closed the stream"
        )
        val root = liveRoot()
        val ended = NovaOpenCodeSeat.followCore(root, TOKEN, stream, transport, dir, nowMs = 1_700_000_000_000L)
        ok(stream.seenPath == "/api/session/ses_new/event", "the follow holds the designated session's event door")
        ok(ended.contains("re-read the session"), "when the stream ends, the follow re-reads before it reports — in its own words")
        val thread = NovaGroupChat.thread(dir)
        ok(thread.size == 8, "the follow's re-reads land the session's lines (8); landed ${thread.size}")
        ok(transport.count("GET", "/api/session/ses_new/message") >= 2, "events trigger re-reads — the stream is the trigger, never the record")
    }

    // ---------- steering ----------

    private fun steerChecks() {
        println("-- steering --")
        ok(NovaOpenCodeSeat.addressedPrompt("opencode: fix the lexer too") == "fix the lexer too", "a colon-addressed line yields its prompt")
        ok(NovaOpenCodeSeat.addressedPrompt("OpenCode run the tests") == "run the tests", "a space-addressed line yields its prompt (any case)")
        ok(NovaOpenCodeSeat.addressedPrompt("@opencode, check the build") == "check the build", "an @-addressed line yields its prompt")
        ok(NovaOpenCodeSeat.addressedPrompt("opencode") == "", "a bare address yields no words")
        ok(NovaOpenCodeSeat.addressedPrompt("opencodex: not the seat") == null, "a longer word is not the seat's name")
        ok(NovaOpenCodeSeat.addressedPrompt("hello opencode") == null, "the seat's name mid-line does not address it")
        ok(NovaOpenCodeSeat.addressedPrompt("just a room line") == null, "an unaddressed line never steers")

        // The steering switch off: nothing crosses.
        val offRoot = liveRoot()
        val offTransport = OcFakeTransport()
        offTransport.route("POST", "/api/session/ses_new/prompt", 204, "")
        val (offOk, offWhy) = NovaOpenCodeSeat.steerCore(offRoot, TOKEN, offTransport, "fix it") { false }
        ok(!offOk && offWhy.contains("steering switch is off"), "with steering off, the prompt stays in the room — named")
        ok(offTransport.requests.isEmpty(), "with steering off, no request is made")

        // On: his words cross verbatim, to the designated
        // session only, under the token.
        val onRoot = liveRoot()
        onRoot.put("steerOn", true)
        val onTransport = OcFakeTransport()
        onTransport.route("POST", "/api/session/ses_new/prompt", 204, "")
        val (onOk, onReport) = NovaOpenCodeSeat.steerCore(onRoot, TOKEN, onTransport, "Now fix the lexer too") { false }
        ok(onOk, "steering crosses while both switches stand ($onReport)")
        val sent = onTransport.last("POST", "/api/session/ses_new/prompt")
        ok(sent != null && sent.token == TOKEN, "the prompt crosses under the vault token")
        ok(sent != null && JSONObject(sent.body ?: "{}").optString("text", "") == "Now fix the lexer too", "the prompt body is his words verbatim")

        // A stopped turn's prompt never crosses.
        val stopTransport = OcFakeTransport()
        stopTransport.route("POST", "/api/session/ses_new/prompt", 204, "")
        val (stopOk, stopWhy) = NovaOpenCodeSeat.steerCore(onRoot, TOKEN, stopTransport, "fix it") { true }
        ok(!stopOk && stopWhy.contains("STOP stands over this road"), "a stopped turn's prompt refuses, named")
        ok(stopTransport.requests.isEmpty(), "a stopped turn makes no request")

        // STOP's verb: the interrupt fires at the
        // designated session and clears the executing read.
        val intRoot = liveRoot()
        intRoot.put("sessionActive", true)
        val intTransport = OcFakeTransport()
        intTransport.route("POST", "/api/session/ses_new/interrupt", 200, "{}")
        val (intOk, intReport) = NovaOpenCodeSeat.interruptCore(intRoot, TOKEN, intTransport)
        ok(intOk, "the interrupt crosses ($intReport)")
        ok(intTransport.count("POST", "/api/session/ses_new/interrupt") == 1, "the interrupt verb fired exactly once, at the designated session")
        ok(!intRoot.optBoolean("sessionActive", true), "the interrupt clears the executing read")
    }

    // ---------- his answers ----------

    private fun answerChecks() {
        println("-- his answers --")
        val root = liveRoot()
        NovaOpenCodeLink.putPerms(root, NovaOpenCodeLink.parsePermAsks(PERMS)!!)
        NovaOpenCodeLink.putQuestions(root, NovaOpenCodeLink.parseQuestionAsks(QUESTIONS)!!)
        val transport = OcFakeTransport()
        transport.route("POST", "/api/session/ses_new/permission/per_1/reply", 204, "")
        transport.route("POST", "/api/session/ses_new/question/que_1/reply", 204, "")
        transport.route("POST", "/api/session/ses_new/question/que_1/reject", 204, "")

        // A value that is not one of his three answers
        // sends nothing.
        val (badOk, badWhy) = NovaOpenCodeSeat.answerPermissionCore(root, TOKEN, transport, "per_1", "sometimes")
        ok(!badOk && badWhy.contains("not one of the three answers"), "an invented reply value refuses, named")
        ok(transport.requests.isEmpty(), "an invented reply makes no request")
        ok(NovaOpenCodeLink.permsOf(root).size == 1, "the ask still stands after the refused reply")

        // His tap crosses verbatim and clears the ask.
        val (permOk, permReport) = NovaOpenCodeSeat.answerPermissionCore(root, TOKEN, transport, "per_1", "once")
        ok(permOk, "his reply crosses ($permReport)")
        val permSent = transport.last("POST", "/api/session/ses_new/permission/per_1/reply")
        ok(permSent != null && JSONObject(permSent.body ?: "{}").optString("reply", "") == "once", "the reply body is his exact choice")
        ok(NovaOpenCodeLink.permsOf(root).isEmpty(), "the answered ask clears")
        val (goneOk, _) = NovaOpenCodeSeat.answerPermissionCore(root, TOKEN, transport, "per_1", "once")
        ok(!goneOk, "an ask that no longer stands refuses, named")

        // A blank question answer sends nothing.
        val (blankOk, blankWhy) = NovaOpenCodeSeat.answerQuestionCore(root, TOKEN, transport, "que_1", listOf("  "))
        ok(!blankOk && blankWhy.contains("in your words"), "a blank question answer refuses, named")
        ok(transport.count("POST", "/api/session/ses_new/question/que_1/reply") == 0, "a blank answer makes no request")

        // His words cross verbatim.
        val (qOk, qReport) = NovaOpenCodeSeat.answerQuestionCore(root, TOKEN, transport, "que_1", listOf("Parser only"))
        ok(qOk, "his question answer crosses ($qReport)")
        val qSent = transport.last("POST", "/api/session/ses_new/question/que_1/reply")
        val qBody = JSONObject(qSent?.body ?: "{}")
        ok(qBody.optJSONArray("answers")?.optJSONArray(0)?.optString(0, "") == "Parser only", "the question body carries his words verbatim")
        ok(NovaOpenCodeLink.questionsOf(root).isEmpty(), "the answered question clears")

        // His refusal crosses on the reject verb.
        NovaOpenCodeLink.putQuestions(root, NovaOpenCodeLink.parseQuestionAsks(QUESTIONS)!!)
        val (rejOk, _) = NovaOpenCodeSeat.rejectQuestionCore(root, TOKEN, transport, "que_1")
        ok(rejOk && transport.count("POST", "/api/session/ses_new/question/que_1/reject") == 1, "his refusal crosses on the reject verb")
        ok(NovaOpenCodeLink.questionsOf(root).isEmpty(), "the refused question clears")
    }

    // ---------- wiring + absence pins (source) ----------

    private fun wiringPins(tree: File) {
        println("-- wiring + absence pins --")
        fun src(rel: String): String {
            val f = File(tree, rel)
            return if (f.exists()) f.readText() else ""
        }
        val link = src("project/src/com/nova/agent/NovaOpenCodeLink.kt")
        val seat = src("project/src/com/nova/agent/NovaOpenCodeSeat.kt")
        val door = src("project/src/com/nova/agent/NovaSettingsOpenCode.kt")
        ok(link.isNotEmpty() && seat.isNotEmpty() && door.isNotEmpty(), "the leg's three production files stand in the tree")

        // The fenced-out verbs are ABSENT, not unbuilt:
        // no shell, command, or revert path shape exists
        // in any leg-2 production file.
        for ((name, text) in listOf("link" to link, "seat" to seat, "door" to door)) {
            ok(!text.contains("/shell"), "no shell verb path in the $name file")
            ok(!text.contains("/command"), "no command verb path in the $name file")
            ok(!text.contains("/revert"), "no revert verb path in the $name file")
        }

        // The reply paths are called ONLY from the answer
        // cores — never from the watch, the follow, the
        // renderer, or the steer road.
        ok(seat.split("permReplyPath(").size - 1 == 1, "exactly one permission-reply call site stands in the seat")
        ok(seat.indexOf("permReplyPath(") > seat.indexOf("fun answerPermissionCore"), "the permission-reply call site sits inside the answer core")
        ok(seat.split("questionReplyPath(").size - 1 == 1, "exactly one question-reply call site stands in the seat")
        ok(seat.indexOf("questionReplyPath(") > seat.indexOf("fun answerQuestionCore"), "the question-reply call site sits inside the answer core")
        ok(seat.split("questionRejectPath(").size - 1 == 1, "exactly one question-reject call site stands in the seat")
        ok(seat.indexOf("questionRejectPath(") > seat.indexOf("fun rejectQuestionCore"), "the question-reject call site sits inside the reject core")

        // The door is the answer cores' only production
        // caller, and it passes his tap/words.
        ok(door.contains("NovaOpenCodeSeat.answerPermission("), "the door calls the permission answer core")
        ok(door.contains("NovaOpenCodeSeat.answerQuestion("), "the door calls the question answer core")
        ok(door.contains("NovaOpenCodeSeat.rejectQuestion("), "the door calls the question reject core")
        ok(door.contains("\"Always allow — saves a standing permission on the PC\""), "the door names \"always\" as the standing permission it is")

        // The room + stop + settings wiring stands.
        val chat = src("project/src/com/nova/agent/NovaChat.kt")
        ok(chat.contains("NovaOpenCodeSeat.addressedPrompt("), "the room's post path reads the address rule")
        ok(chat.contains("NovaOpenCodeSeat.steerFromRoom("), "the room's post path steers addressed lines")
        ok(chat.contains("NovaOpenCodeSeat.interruptAsync()"), "his STOP fans out to the seat's interrupt")
        val main = src("project/src/com/nova/agent/NovaMainActivity.kt")
        ok(main.contains("NovaOpenCodeSeat.followAsync(this)"), "the room surface kicks the follow")
        ok(main.contains("NovaGroupChat.opencodeStateLine("), "the room roster names the OpenCode seat's state")
        val linkPage = src("project/src/com/nova/agent/NovaSettingsLink.kt")
        ok(linkPage.contains("NovaSettingsOpenCode.section("), "Settings › Link renders the OpenCode door in its own section")
        val vault = src("project/src/com/nova/agent/NovaVault.kt")
        ok(vault.contains("\"opencode-link\" to \"opencodeLinkToken\""), "the vault carries the opencode-link slot")
        val group = src("project/src/com/nova/agent/NovaGroupChat.kt")
        ok(group.contains("fun appendOpenCodeArrival("), "the room carries the one opencode arrival door")
        ok(group.contains("SPEAKER_OPENCODE = \"opencode\""), "the room carries the opencode speaker")
        val manifest = src("project/AndroidManifest.xml")
        ok(manifest.contains("versionCode=\"222\"") && manifest.contains("versionName=\"15.5.130\""), "the stamps read vc222 / 15.5.130")
    }
}
