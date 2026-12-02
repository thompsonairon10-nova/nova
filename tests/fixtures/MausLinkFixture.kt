// MausLinkFixture — vc218 (build 126, Maus Build A): the
// Maus link + seat proven at their seams, standalone —
// no chat-turn costumes (the owner's no-fluff law).
//
//   Parser: the pairing link's STRUCTURE on canned
//     samples with FABRICATED values (host
//     maus-pc.example, invented token-shaped strings —
//     no live credential appears in this file); the F4
//     candidate order (tailnet → relay → LAN); refusals
//     named, and a refusal NEVER echoes the credential.
//   Vault round-trip: pairCore against a fixture sidecar
//     + a fake vault door — the token lands in the vault
//     door and NOWHERE in the settings root; unpairCore
//     clears both.
//   Connection honesty: checkCore against the fixture
//     sidecar (a real loopback HTTP server speaking the
//     companion's documented surface) — healthy + authed
//     verifies and names the transport + the Chief; a
//     refused token never verifies; a dead candidate
//     fails named; a relay-only link NEVER verifies (the
//     e2e session is named, not faked).
//   The seat: crossCore's POST hits the designated bot's
//     messages verb with the room line verbatim under the
//     token; a stopped turn's line never crosses (the
//     server records no request); pollCore lands the
//     host's reply in the room VERBATIM as a maus line,
//     once (the seen ring), and his own crossed line never
//     lands as Maus; append("maus") is refused by
//     construction — the seat never authors locally.
//   Approvals: a card line stands pending and its ask
//     lands in the room in the card's own words;
//     answerCore crosses HIS words verbatim in the
//     "answered" field; a blank answer sends nothing;
//     there is no answer without his words.
//   Switches: seat and work are independent; either ON
//     while unpaired refuses, named (NovaBus's rule).
//   STOP: interruptCore fires the host's interrupt verb.
//
// Run: MausLinkFixture <tempdir> <treeRoot>

package com.nova.agent

import org.json.JSONObject
import java.io.File
import java.net.ServerSocket
import java.util.Base64

private var failures = 0
private var checks = 0

private fun ok(cond: Boolean, label: String) {
    checks++
    if (cond) println("  PASS  $label")
    else { failures++; println("  FAIL  $label") }
}

/** A fake vault door: the token's home for the fixture,
 *  standing exactly where NovaVault stands in production. */
private class FakeVault : NovaMausLink.TokenVault {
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

/** The fixture sidecar: a loopback HTTP server speaking
 *  the companion's documented surface, recording every
 *  request so the fixture can see exactly what crossed. */
private class FixtureSidecar {
    data class Req(val method: String, val path: String, val auth: String, val body: String)

    val requests = ArrayList<Req>()
    @Volatile var rejectAuth: Boolean = false
    @Volatile var running: Boolean = true
    private val server = ServerSocket(0)
    val port: Int get() = server.localPort
    val base: String get() = "http://127.0.0.1:$port"

    val fixtureToken = "omb_FIXTURETOKEN_invented_0123456789abcdef"

    private val fleetBots = """{"bots":[{"id":"chief-1","name":"Chief","chiefOfStaff":true},{"id":"bot-2","name":"Researcher","chiefOfStaff":false}]}"""
    private val fleetFull = """{"bots":[{"id":"chief-1","name":"Chief","chiefOfStaff":true,"messages":[
        {"id":"u-1","role":"user","kind":"text","text":"room line echo","at":1700000000000,"threadId":"thread-7"},
        {"id":"m-100","role":"bot","kind":"text","text":"On it — checking the fleet now.","at":1700000001000,"threadId":"thread-7","from":{"botId":"chief-1","name":"Chief"}},
        {"id":"m-101","role":"bot","kind":"text","text":"","at":1700000002000,"threadId":"thread-7","from":{"botId":"chief-1","name":"Chief"},"card":{"id":"card-9","prompt":"Chief asks: may I restart the sync service?"}}
      ]},{"id":"bot-2","name":"Researcher","chiefOfStaff":false,"messages":[]}]}"""

    init {
        Thread {
            while (running) {
                try {
                    val sock = server.accept()
                    Thread { handle(sock) }.start()
                } catch (e: Exception) {
                    break
                }
            }
        }.start()
    }

    private fun handle(sock: java.net.Socket) {
        try {
            val inp = sock.getInputStream()
            val head = StringBuilder()
            var last4 = 0
            while (true) {
                val b = inp.read()
                if (b < 0) break
                head.append(b.toChar())
                last4 = ((last4 shl 8) or b) and 0xffffffff.toInt()
                if (head.endsWith("\r\n\r\n")) break
            }
            val lines = head.toString().split("\r\n")
            val reqLine = lines.firstOrNull() ?: ""
            val parts = reqLine.split(" ")
            val method = parts.getOrNull(0) ?: ""
            val path = parts.getOrNull(1) ?: ""
            var auth = ""
            var len = 0
            for (l in lines.drop(1)) {
                if (l.lowercase().startsWith("authorization:")) auth = l.substringAfter(':').trim()
                if (l.lowercase().startsWith("content-length:")) len = l.substringAfter(':').trim().toIntOrNull() ?: 0
            }
            val bodyBytes = ByteArray(len)
            var read = 0
            while (read < len) {
                val n = inp.read(bodyBytes, read, len - read)
                if (n < 0) break
                read += n
            }
            val body = String(bodyBytes, Charsets.UTF_8)
            val (code, resp) = serve(method, path, auth, body)
            val out = sock.getOutputStream()
            val rb = resp.toByteArray(Charsets.UTF_8)
            out.write("HTTP/1.1 $code X\r\nContent-Type: application/json\r\nContent-Length: ${rb.size}\r\nConnection: close\r\n\r\n".toByteArray(Charsets.UTF_8))
            out.write(rb)
            out.flush()
            sock.close()
        } catch (e: Exception) {
        }
    }

    /** Record + answer one request — the sidecar's whole
     *  surface, callable over the wire (handle) or in-process
     *  (DirectTransport, when the host refuses the fixture JVM
     *  loopback sockets). The recording is identical either
     *  way, so every request assertion reads the same truth. */
    fun serve(method: String, path: String, auth: String, body: String): Pair<Int, String> {
        synchronized(requests) { requests.add(Req(method, path, auth, body)) }
        return respond(method, path, auth, body)
    }

    private fun respond(method: String, path: String, auth: String, body: String): Pair<Int, String> {
        if (method == "POST" && path == "/api/pair") {
            val cred = try { JSONObject(body).optString("credential", "") } catch (e: Exception) { "" }
            return if (cred == "FIXTURECREDENTIAL0001") {
                201 to """{"token":"$fixtureToken","serverName":"Fixture PC","device":{"id":"dev-1"}}"""
            } else {
                401 to """{"error":"that pairing credential is not right","code":"pairing_code_wrong"}"""
            }
        }
        if (method == "GET" && path == "/api/health") return 200 to """{"ok":true}"""
        if (auth != "Bearer $fixtureToken" || rejectAuth) {
            return 401 to """{"error":"pair this device from Remote access settings on the host computer","code":"unauthorized"}"""
        }
        return when {
            method == "GET" && path.startsWith("/api/bots?messages=50") -> 200 to fleetFull
            method == "GET" && path.startsWith("/api/bots") -> 200 to fleetBots
            method == "POST" && path == "/api/bots/chief-1/messages" ->
                200 to """{"threadId":"thread-7","message":{"id":"u-9","threadId":"thread-7"}}"""
            method == "PATCH" && path == "/api/bots/chief-1/cards/card-9" -> 200 to """{"ok":true}"""
            method == "POST" && path == "/api/bots/chief-1/interrupt" -> 200 to """{"ok":true}"""
            else -> 404 to """{"error":"not found","code":"not_found"}"""
        }
    }

    fun countRequests(method: String, pathPrefix: String): Int =
        synchronized(requests) { requests.count { it.method == method && it.path.startsWith(pathPrefix) } }

    fun lastRequest(method: String, pathPrefix: String): Req? =
        synchronized(requests) { requests.lastOrNull { it.method == method && it.path.startsWith(pathPrefix) } }

    fun close() {
        running = false
        try { server.close() } catch (e: Exception) { }
    }
}

/** The in-process transport: routes the production cores'
 *  requests straight into the sidecar's serve() — same
 *  request recording, same responses, no socket. Used only
 *  when the host refuses the fixture JVM's loopback sockets
 *  (the BusSyncFixture idiom: the wire hop is then reported
 *  NOT EXERCISED, a device leg owed — never as working). */
private class DirectTransport(private val sidecar: FixtureSidecar) : NovaMausLink.MausTransport {
    override fun request(method: String, baseUrl: String, path: String, token: String, body: String?): NovaMausLink.Reply {
        val auth = if (token.isEmpty()) "" else "Bearer $token"
        val (code, resp) = sidecar.serve(method, path, auth, body ?: "")
        return NovaMausLink.Reply(code, resp)
    }
}

private fun b64url(text: String): String =
    Base64.getUrlEncoder().withoutPadding().encodeToString(text.toByteArray(Charsets.UTF_8))

private fun cannedLink(
    endpointsJson: String,
    token: String = "FIXTURECREDENTIAL0001",
    e2eJson: String? = null,
    address: String = "maus-pc.example:8810"
): String {
    val sb = StringBuilder("openmausbot://pair?address=")
    sb.append(address.replace(":", "%3A"))
    sb.append("&token=").append(token)
    sb.append("&name=Fixture%20PC")
    sb.append("&hosts=maus-pc.example%2Cmaus-pc.local")
    sb.append("&endpoints=").append(b64url(endpointsJson))
    sb.append("&secretKey=FIXTURESECRETKEY_invented_0123456789")
    if (e2eJson != null) sb.append("&e2e=").append(b64url(e2eJson))
    return sb.toString()
}

object MausLinkFixture {
    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0]); dir.mkdirs()
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String = File(srcDir, name).let { if (it.isFile) it.readText() else "" }
        val storeDir = File(dir, "vault"); storeDir.mkdirs()
        val sidecar = FixtureSidecar()
        // The wire probe (BusSync idiom): if this host lets the
        // fixture JVM speak loopback HTTP, every core below runs
        // over the REAL production transport; if it refuses, the
        // cores run over the in-process transport against the
        // same sidecar logic and the wire hop stands named as
        // NOT EXERCISED — a device leg owed, never faked green.
        val realTransport = NovaMausLink.HttpMausTransport()
        val probe = try {
            realTransport.request("GET", sidecar.base, "/api/health", "", null)
        } catch (e: Exception) {
            null
        }
        val wireExercised = probe?.code == 200
        val transport: NovaMausLink.MausTransport =
            if (wireExercised) realTransport else DirectTransport(sidecar)
        if (!wireExercised) {
            println("NOT EXERCISED: the real-HTTP wire hop — this host refused the fixture JVM's loopback sockets (probe code ${probe?.code}); the cores run over the in-process transport, and the socket hop is a device leg owed, not reported as working")
        }

        println("== the parser (structure only, fabricated values) ==")
        val lanTailnetRelay = cannedLink(
            """[{"url":"http://maus-pc.example:8810","kind":"lan","priority":0},{"url":"http://maus-pc.tail1234.ts.net:8810","kind":"tailscale","priority":5},{"url":"http://maus-pc.local:8810","kind":"bonjour","priority":100}]""",
            e2eJson = """{"v":1,"k":"FIXTUREKEY","h":"host-1","r":["relay1.fixture.invalid","relay2.fixture.invalid"]}"""
        )
        val parsed = NovaMausLink.parsePairingLink(lanTailnetRelay)
        ok(parsed.ok, "a full structural link parses")
        ok(parsed.serverName == "Fixture PC", "the machine name reads out")
        ok(parsed.secretKeyPresent, "the secretKey field is reported PRESENT (its value is never carried out)")
        ok(parsed.relayHosts == listOf("relay1.fixture.invalid", "relay2.fixture.invalid"), "the relay hosts read from the e2e descriptor")
        ok(
            parsed.endpoints.map { it.transport } == listOf(
                NovaMausLink.Transport.TAILNET, NovaMausLink.Transport.RELAY,
                NovaMausLink.Transport.LAN, NovaMausLink.Transport.LAN
            ),
            "F4 order: tailnet first, relay second, LAN last (by priority)"
        )
        ok(parsed.endpoints[2].baseUrl.endsWith("maus-pc.example:8810") && parsed.endpoints[3].baseUrl.contains(".local"), "LAN candidates keep the link's priority order")
        val bare = NovaMausLink.parsePairingLink("openmausbot://pair?address=maus-pc.example%3A8810&token=FIXTURECREDENTIAL0001&name=Fixture%20PC")
        ok(bare.ok && bare.endpoints.size == 1 && bare.endpoints[0].baseUrl == "http://maus-pc.example:8810", "a link with no endpoint list falls back to its address")
        ok(!NovaMausLink.parsePairingLink("").ok, "an empty paste refuses")
        ok(!NovaMausLink.parsePairingLink("https://example.com/pair?token=FIXTURECREDENTIAL0001").ok, "a non-Maus link refuses")
        ok(!NovaMausLink.parsePairingLink("openmausbot://pair?address=maus-pc.example%3A8810").ok, "a link with no credential refuses")
        ok(!NovaMausLink.parsePairingLink("openmausbot://pair?address=nowhere&token=FIXTURECREDENTIAL0001&endpoints=%%%").ok, "a link with no reachable address refuses")
        val badCred = NovaMausLink.parsePairingLink("openmausbot://pair?token=SHORT")
        ok(!badCred.ok && !badCred.reason.contains("SHORT"), "a refusal never echoes the credential it refused")

        println("== the vault round-trip (pairCore, fake vault door) ==")
        val settings = JSONObject()
        val state = NovaMausLink.stateRoot(settings)
        val vault = FakeVault()
        val pairLink = cannedLink("""[{"url":"${sidecar.base}","kind":"lan","priority":0}]""")
        val (pairOk, pairReport) = NovaMausLink.pairCore(state, pairLink, transport, vault)
        ok(pairOk, "pairing redeems at the fixture sidecar: $pairReport")
        ok(vault.held == sidecar.fixtureToken, "the device token landed in the vault door")
        ok(!settings.toString().contains(sidecar.fixtureToken), "the settings root NEVER carries the token")
        ok(NovaMausLink.isPaired(state) && state.optString("serverName") == "Fixture PC", "the pairing is recorded (name + ways in, no token)")
        ok(!NovaMausLink.seatLive(state) && !NovaMausLink.workLive(state), "pairing alone opens NOTHING — both switches stand off")
        val pairReq = sidecar.lastRequest("POST", "/api/pair")
        ok(pairReq != null && pairReq.body.contains("FIXTURECREDENTIAL0001") && pairReq.body.contains("\"deviceName\":\"Nova\""), "the redemption carried the one-time credential + her device name")
        val wrongLink = cannedLink("""[{"url":"${sidecar.base}","kind":"lan","priority":0}]""", token = "WRONGCREDENTIAL999")
        val state2 = NovaMausLink.stateRoot(JSONObject())
        val vault2 = FakeVault()
        val (wrongOk, wrongReport) = NovaMausLink.pairCore(state2, wrongLink, transport, vault2)
        ok(!wrongOk && wrongReport.contains("pairing_code_wrong") && vault2.held.isEmpty() && !NovaMausLink.isPaired(state2), "a refused credential pairs nothing and stores nothing: $wrongReport")
        val vault3 = FakeVault(); vault3.refuseStore = true
        val state3 = NovaMausLink.stateRoot(JSONObject())
        val (refusedOk, _) = NovaMausLink.pairCore(state3, pairLink, transport, vault3)
        ok(!refusedOk && !NovaMausLink.isPaired(state3), "a vault that refuses the token pairs NOTHING (fail-closed)")

        println("== the switches (independent, NovaBus's rule) ==")
        val un = NovaMausLink.stateRoot(JSONObject())
        ok(NovaMausLink.setSeat(un, true) != null && !NovaMausLink.seatOn(un), "the seat switch ON while unpaired refuses, named")
        ok(NovaMausLink.setWork(un, true) != null && !NovaMausLink.workOn(un), "the work switch ON while unpaired refuses, named")
        ok(NovaMausLink.setSeat(state, true) == null && NovaMausLink.seatLive(state), "the seat switch opens the seat on a paired road")
        ok(!NovaMausLink.workLive(state), "the work road stays OFF — the switches are never merged")
        ok(NovaMausLink.setWork(state, true) == null && NovaMausLink.workLive(state), "the work switch opens independently")
        NovaMausLink.setWork(state, false)

        println("== connection honesty (checkCore) ==")
        val (checkOk, checkReport) = NovaMausLink.checkCore(state, vault.held, transport, 1700000100000L)
        ok(checkOk, "healthy + authed verifies: $checkReport")
        ok(state.optBoolean("verified") && state.optString("transport") == "LAN", "the live transport is named (LAN)")
        ok(state.optString("botId") == "chief-1" && state.optString("botName") == "Chief", "the check names the Chief as the designated bot by default")
        sidecar.rejectAuth = true
        val (badOk, badReport) = NovaMausLink.checkCore(state, vault.held, transport, 1700000101000L)
        ok(!badOk && !state.optBoolean("verified") && badReport.contains("refused her token"), "a refused token NEVER verifies, and the flag clears: $badReport")
        sidecar.rejectAuth = false
        val deadState = NovaMausLink.stateRoot(JSONObject())
        NovaMausLink.recordPairing(deadState, NovaMausLink.parsePairingLink(cannedLink("""[{"url":"http://127.0.0.1:1","kind":"lan","priority":0}]""")))
        val (deadOk, deadReport) = NovaMausLink.checkCore(deadState, "omb_whatever", realTransport, 1700000102000L)
        ok(
            !deadOk && !deadState.optBoolean("verified") &&
                (deadReport.contains("could not be reached") || deadReport.contains("HTTP -1")),
            "a dead candidate fails named (the refusal's exact shape is the host's; the failure is always named, never a green): $deadReport"
        )
        val relayParsed = NovaMausLink.parsePairingLink(
            cannedLink(
                """[{"url":"relay://relay1.fixture.invalid","kind":"relay","priority":0}]""",
                e2eJson = """{"v":1,"k":"FIXTUREKEY","h":"host-1","r":["relay1.fixture.invalid"]}"""
            )
        )
        ok(relayParsed.ok, "a relay-only link parses")
        val relayState = NovaMausLink.stateRoot(JSONObject())
        NovaMausLink.recordPairing(relayState, relayParsed)
        val (relayOk, relayReport) = NovaMausLink.checkCore(relayState, "omb_whatever", transport, 1700000103000L)
        ok(!relayOk && !relayState.optBoolean("verified") && relayReport.contains("e2e session"), "a relay-only road NEVER verifies in this build — the e2e absence is named, not faked: $relayReport")

        println("== the seat (cross + receive, verbatim or nothing) ==")
        // Re-verify after the 401 leg cleared the flag.
        NovaMausLink.checkCore(state, vault.held, transport, 1700000104000L)
        val lineText = "Maus — please check the sync service before tonight."
        val sendsBefore = sidecar.countRequests("POST", "/api/bots/chief-1/messages")
        val (crossOk, crossReport) = NovaMausSeat.crossCore(state, vault.held, transport, lineText) { false }
        ok(crossOk, "a room line crosses: $crossReport")
        val sendReq = sidecar.lastRequest("POST", "/api/bots/chief-1/messages")
        ok(sendReq != null && sendReq.auth == "Bearer ${sidecar.fixtureToken}", "the crossing carried the vault token as its Bearer")
        ok(sendReq != null && JSONObject(sendReq.body).optString("text") == lineText, "the room line crossed VERBATIM")
        ok(state.optString("threadId") == "thread-7", "the thread id the host named is kept")
        ok(sidecar.countRequests("POST", "/api/bots/chief-1/messages") == sendsBefore + 1, "exactly one crossing per room line")
        val (stopOk, _) = NovaMausSeat.crossCore(state, vault.held, transport, "this must never cross") { true }
        ok(!stopOk && sidecar.countRequests("POST", "/api/bots/chief-1/messages") == sendsBefore + 1, "a STOPPED turn's line never crosses (STOP supremacy)")
        val landed = NovaMausSeat.pollCore(state, vault.held, transport, storeDir, true, 1700000105000L)
        ok(landed >= 1, "the receive road landed the host's reply")
        val thread1 = NovaGroupChat.thread(storeDir)
        val mausLines = thread1.filter { it.speaker == NovaGroupChat.SPEAKER_MAUS }
        ok(mausLines.any { it.text == "On it — checking the fleet now." }, "the host's reply stands in the room VERBATIM as a maus line")
        ok(mausLines.none { it.text == "room line echo" }, "his own crossed line never lands as Maus")
        val landed2 = NovaMausSeat.pollCore(state, vault.held, transport, storeDir, true, 1700000106000L)
        val thread2 = NovaGroupChat.thread(storeDir)
        ok(landed2 == 0 && thread2.count { it.speaker == NovaGroupChat.SPEAKER_MAUS } == thread1.count { it.speaker == NovaGroupChat.SPEAKER_MAUS }, "a second poll lands NOTHING twice (the seen ring)")
        ok(!NovaGroupChat.append(storeDir, NovaGroupChat.SPEAKER_MAUS, "locally composed maus words", 1700000107000L), "a maus line can NEVER be authored locally (refused by construction)")

        println("== approvals (his words only) ==")
        val standing = NovaMausSeat.approvalsOf(state)
        ok(standing.size == 1 && standing[0].cardId == "card-9", "the host's card stands as a pending approval")
        ok(thread2.any { it.speaker == NovaGroupChat.SPEAKER_MAUS && it.text == "Chief asks: may I restart the sync service?" }, "the ask landed in the room in the card's OWN words")
        val patchBefore = sidecar.countRequests("PATCH", "/api/bots/chief-1/cards/card-9")
        val (blankOk, _) = NovaMausSeat.answerCore(state, vault.held, transport, "card-9", "   ")
        ok(!blankOk && sidecar.countRequests("PATCH", "/api/bots/chief-1/cards/card-9") == patchBefore, "a blank answer sends NOTHING — there is no answer without his words")
        val (ansOk, ansReport) = NovaMausSeat.answerCore(state, vault.held, transport, "card-9", "Yes — restart it, then tell me it's back.")
        ok(ansOk, "his answer crosses: $ansReport")
        val patchReq = sidecar.lastRequest("PATCH", "/api/bots/chief-1/cards/card-9")
        ok(patchReq != null && JSONObject(patchReq.body).optString("answered") == "Yes — restart it, then tell me it's back.", "his words crossed VERBATIM in the card's answered field")
        ok(NovaMausSeat.approvalsOf(state).isEmpty(), "the answered approval clears from pending")
        val (againOk, _) = NovaMausSeat.answerCore(state, vault.held, transport, "card-9", "again")
        ok(!againOk, "an answered approval cannot be answered twice")

        println("== STOP's road (the interrupt verb) ==")
        val (intOk, _) = NovaMausSeat.interruptCore(state, vault.held, transport)
        ok(intOk && sidecar.countRequests("POST", "/api/bots/chief-1/interrupt") == 1, "the interrupt verb fired at the designated bot")

        println("== the room (participants + state lines) ==")
        val withSeat = NovaGroupChat.participants(emptyList(), mausSeat = true)
        ok(withSeat.any { it.id == NovaGroupChat.SPEAKER_MAUS && it.name == "Maus" }, "Maus takes its seat in the roster while the seat stands")
        ok(NovaGroupChat.participants(emptyList()).none { it.id == NovaGroupChat.SPEAKER_MAUS }, "no seat at the table while the switch is off")
        ok(NovaGroupChat.nameFor(NovaGroupChat.SPEAKER_MAUS, emptyList()) == "Maus", "the seat's name resolves for rendering")
        ok(NovaGroupChat.mausStateLine(settings).contains("connected over LAN"), "the room's Maus line names the live transport: ${NovaGroupChat.mausStateLine(settings)}")
        val offSettings = JSONObject()
        ok(NovaGroupChat.mausStateLine(offSettings).contains("not in the room"), "an unpaired Maus reads plainly as not in the room")

        println("== unpair (the road forgotten entire) ==")
        NovaMausLink.unpairCore(state, vault)
        ok(vault.held.isEmpty() && !NovaMausLink.isPaired(state) && !NovaMausLink.seatLive(state), "unpair clears the vault token, the pairing and the roads")

        println("== the face (source legs) ==")
        val vaultSrc = src("NovaVault.kt")
        ok(vaultSrc.contains("\"maus-link\" to \"mausLinkToken\""), "the vault carries the maus-link slot (the token's round-trip door)")
        val doorSrc = src("NovaSettingsMaus.kt")
        ok(doorSrc.contains("\"Maus in the group\"") && doorSrc.contains("\"Maus as a work road\""), "the door carries BOTH switches, never merged")
        ok(src("NovaSettingsLink.kt").contains("NovaSettingsMaus.section(act, inner, refresh)"), "the Maus door stands on the Settings › Link page")
        ok(src("NovaChat.kt").contains("NovaMausSeat.crossRoomLine"), "the group fan-out carries the Maus crossing under the turn's stop flag")
        ok(src("NovaMausLink.kt").contains("VAULT_SLOT = \"maus-link\""), "the link's token slot is the vault's maus-link slot")

        sidecar.close()
        println()
        println("MAUS LINK FIXTURE: $checks checks, $failures failure(s)")
        if (failures == 0) println("MAUS LINK FIXTURE: ALL PASS") else kotlin.system.exitProcess(1)
    }
}
