package com.nova.agent

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Base64
import java.util.Date
import java.util.Locale

/**
 * NovaMausLink — vc218 (build 126, Maus Build A): Nova's own
 * link to the OpenMausBot host on his network, modelled on
 * NovaLink + NovaBus discipline (the charter at
 * ~/workspace/nova-openmausbot/CHARTER.md).
 *
 * The host's shape, from its public source: a desktop app
 * running a team of AI bots as chat contacts; a companion
 * sidecar (port 8810) is the phone's door — pairing, device
 * tokens (stored hashed on the PC), a default-deny route
 * allowlist, Bonjour. Pairing redeems a one-time credential
 * (POST /api/pair) for a device token; every later request
 * carries it as a Bearer header and sends no Origin.
 *
 * THE TOKEN LIVES ONLY IN HER VAULT (slot "maus-link",
 * NovaVault) — never in settings plaintext, never in a
 * journal line, never echoed by a refusal. The only
 * credential on this road is host-minted and revocable on
 * the PC at any time. Her vault is NOT synced to the host
 * by this road; nothing of hers crosses except the room's
 * words (NovaMausSeat) — no baked key, no settings, no
 * store (the Sister lesson, charter §4 fences).
 *
 * CONNECTION HONESTY (NovaLink's grade): "Connected" is
 * claimed only after paired + a live authed check against
 * the sidecar (health answers AND the bots read accepts
 * her token AND parses as the host's fleet). Any failed
 * check clears the verified flag. Her status names the
 * live transport and no more than the last check found.
 *
 * TRANSPORT ORDER (charter fork F4, settled): tailnet
 * first (HTTP inside WireGuard — the companion's own
 * recommended direct route away from home), relay e2e
 * second, LAN-direct at home only. THE RELAY ROAD IS
 * NAMED, NOT CARRIED, in this build: it rides the host's
 * Noise e2e session, which Build A does not speak — a
 * relay candidate is parsed and ordered, and its probe
 * reports exactly that, never a connection (register
 * D2). The link's secretKey field belongs to that same
 * session: parsed for presence only, never stored,
 * never used here (register D3).
 */
object NovaMausLink {

    private const val MAX_HTTP_RESPONSE_BYTES = 2 * 1024 * 1024

    const val VAULT_SLOT = "maus-link"
    const val STATE_KEY = "mausLink.v1"
    const val DEVICE_NAME = "Nova"

    enum class Transport(val label: String) {
        TAILNET("tailnet"), RELAY("relay"), LAN("LAN")
    }

    /** One way in, as the pairing link names it. [baseUrl]
     *  is empty for the relay candidate (it has no HTTP
     *  address — it names relay hosts instead). */
    data class Endpoint(
        val baseUrl: String,
        val kind: String,
        val transport: Transport,
        val priority: Int
    )

    // ---------- the pairing link parser (pure) ----------

    /** The outcome of reading one pairing link. On failure
     *  [ok] is false, [reason] says why in plain words, and
     *  every other field is empty — a refused link yields
     *  nothing, and its credential is never echoed anywhere
     *  (not in the reason, not in a journal line). */
    data class ParseResult(
        val ok: Boolean,
        val serverName: String,
        val credential: String,
        val endpoints: List<Endpoint>,
        val relayHosts: List<String>,
        val secretKeyPresent: Boolean,
        val reason: String
    )

    private fun parseFail(reason: String): ParseResult =
        ParseResult(false, "", "", emptyList(), emptyList(), false, reason)

    private fun urlDecode(s: String): String = try {
        java.net.URLDecoder.decode(s, "UTF-8")
    } catch (e: Exception) {
        s
    }

    private fun b64UrlDecode(s: String): String? = try {
        val t = s.trim().trimEnd('=')
        val padded = t + "=".repeat((4 - t.length % 4) % 4)
        String(Base64.getUrlDecoder().decode(padded), Charsets.UTF_8)
    } catch (e: Exception) {
        null
    }

    /** Classify one endpoint URL: a tailnet name (.ts.net)
     *  is the tailnet road whatever the link calls it; the
     *  declared lan/bonjour kinds are the LAN road. */
    fun transportOf(url: String, kind: String): Transport {
        val host = url.substringAfter("://").substringBefore('/').substringBefore(':')
        if (host.endsWith(".ts.net")) return Transport.TAILNET
        return when (kind.lowercase()) {
            "tailscale", "tailnet" -> Transport.TAILNET
            "relay" -> Transport.RELAY
            else -> Transport.LAN
        }
    }

    /** F4's order over a candidate list: tailnet (by the
     *  link's priority), then relay, then LAN (by priority).
     *  Pure — the fixture pins the order. */
    fun orderCandidates(candidates: List<Endpoint>): List<Endpoint> {
        val rank = { e: Endpoint ->
            when (e.transport) {
                Transport.TAILNET -> 0
                Transport.RELAY -> 1
                Transport.LAN -> 2
            }
        }
        return candidates.sortedWith(compareBy({ rank(it) }, { it.priority }))
    }

    /**
     * Parse an OpenMausBot pairing link by its STRUCTURE
     * (the host's public spec): openmausbot://pair?address=
     * host:port&token=<one-time credential>&name=<machine>
     * &hosts=<lan,bonjour>&endpoints=<base64url JSON array
     * of {url,kind,priority}>&secretKey=<e2e material>
     * &e2e=<base64url JSON {v,k,h,r[]}>. Pure and
     * Android-free. Only the credential is carried out as a
     * value; the secretKey is reported as PRESENT and its
     * value dropped on the floor of this function.
     */
    fun parsePairingLink(raw: String): ParseResult {
        val link = raw.trim()
        if (link.isEmpty()) {
            return parseFail("That pairing link is empty — paste the link the computer shows first.")
        }
        if (!link.lowercase().startsWith("openmausbot://pair")) {
            return parseFail("That is not an OpenMausBot pairing link — it does not open with openmausbot://pair.")
        }
        val query = link.substringAfter('?', "")
        if (query.isEmpty()) {
            return parseFail("That pairing link carries nothing after the '?' — it is incomplete.")
        }
        val params = HashMap<String, String>()
        for (part in query.split('&')) {
            if (part.isEmpty()) continue
            val k = urlDecode(part.substringBefore('='))
            val v = urlDecode(part.substringAfter('=', ""))
            if (k.isNotEmpty()) params[k] = v
        }
        val credential = params["token"]?.trim() ?: ""
        if (credential.length < 6) {
            return parseFail("That pairing link names no usable pairing credential — it may be damaged or only partly pasted.")
        }
        val serverName = (params["name"]?.trim() ?: "").ifEmpty { "OpenMausBot" }
        val secretKeyPresent = !params["secretKey"].isNullOrEmpty()

        // The relay hosts, from the e2e descriptor — its
        // key material is never read out of this function.
        var relayHosts: List<String> = emptyList()
        val e2eRaw = params["e2e"] ?: ""
        if (e2eRaw.isNotEmpty()) {
            val e2eText = b64UrlDecode(e2eRaw) ?: e2eRaw
            try {
                val e2e = JSONObject(e2eText)
                val r = e2e.optJSONArray("r")
                if (r != null) {
                    val hosts = ArrayList<String>()
                    for (i in 0 until r.length()) {
                        val h = r.optString(i, "").trim()
                        if (h.isNotEmpty()) hosts.add(h)
                    }
                    relayHosts = hosts
                }
            } catch (e: Exception) {
                // A descriptor that does not parse names no
                // relay road; the direct candidates below
                // stand or fall on their own.
            }
        }

        // The endpoint candidates, in the link's own list.
        val found = ArrayList<Endpoint>()
        val epRaw = params["endpoints"] ?: ""
        if (epRaw.isNotEmpty()) {
            val epText = b64UrlDecode(epRaw)
            if (epText != null) {
                try {
                    val arr = JSONArray(epText)
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val url = o.optString("url", "").trim().trimEnd('/')
                        if (url.isEmpty()) continue
                        val kind = o.optString("kind", "lan").trim().ifEmpty { "lan" }
                        val prio = if (o.has("priority")) o.optInt("priority", 0) else 0
                        found.add(Endpoint(url, kind, transportOf(url, kind), prio))
                    }
                } catch (e: Exception) {
                    // Falls through to the address candidate.
                }
            }
        }
        if (found.isEmpty()) {
            val address = (params["address"] ?: "").trim()
            val host = address.substringBefore(':').trim()
            val port = address.substringAfter(':', "").toIntOrNull() ?: 0
            if (host.isEmpty() || port !in 1..65535) {
                return parseFail("That pairing link names no reachable address for the computer — the address field does not read as host:port.")
            }
            val kind = if (host.endsWith(".ts.net")) "tailscale" else "lan"
            found.add(Endpoint("http://$host:$port", kind, transportOf("http://$host:$port", kind), 0))
        }
        if (relayHosts.isNotEmpty()) {
            found.add(Endpoint("", "relay", Transport.RELAY, 0))
        }
        return ParseResult(true, serverName, credential, orderCandidates(found), relayHosts, secretKeyPresent, "")
    }

    // ---------- pairing state (over a settings-shaped root) ----------

    fun stateRoot(settings: JSONObject): JSONObject {
        val root = settings.optJSONObject(STATE_KEY)
        if (root != null) return root
        val fresh = JSONObject()
            .put("paired", false)
            .put("serverName", "")
            .put("endpoints", JSONArray())
            .put("relayHosts", JSONArray())
            .put("botId", "")
            .put("botName", "")
            .put("seatOn", false)
            .put("workOn", false)
            .put("verified", false)
            .put("transport", "")
            .put("liveBaseUrl", "")
            .put("threadId", "")
            .put("lastSeenIds", JSONArray())
            .put("pendingApprovals", JSONArray())
            .put("lastCheckMs", 0L)
            .put("lastResult", "")
            .put("lastPollMs", 0L)
        settings.put(STATE_KEY, fresh)
        return fresh
    }

    fun isPaired(root: JSONObject): Boolean = root.optBoolean("paired", false)

    fun seatOn(root: JSONObject): Boolean = root.optBoolean("seatOn", false)

    fun workOn(root: JSONObject): Boolean = root.optBoolean("workOn", false)

    /** The seat is live only when BOTH stand: paired by his
     *  hand, and his seat switch on (NovaBus's rule). */
    fun seatLive(root: JSONObject): Boolean = isPaired(root) && seatOn(root)

    /** The work road (Build B) is live only when paired and
     *  his work switch is on. Build A builds no work-road
     *  machinery; the switch stands so the door is whole and
     *  the two switches are never merged. */
    fun workLive(root: JSONObject): Boolean = isPaired(root) && workOn(root)

    fun endpointsOf(root: JSONObject): List<Endpoint> {
        val arr = root.optJSONArray("endpoints") ?: return emptyList()
        val out = ArrayList<Endpoint>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val transport = try {
                Transport.valueOf(o.optString("transport", "LAN"))
            } catch (e: Exception) {
                Transport.LAN
            }
            out.add(
                Endpoint(
                    o.optString("url", ""), o.optString("kind", "lan"),
                    transport, o.optInt("priority", 0)
                )
            )
        }
        return out
    }

    fun endpointsJson(endpoints: List<Endpoint>): JSONArray {
        val arr = JSONArray()
        for (e in endpoints) {
            arr.put(
                JSONObject().put("url", e.baseUrl).put("kind", e.kind)
                    .put("transport", e.transport.name).put("priority", e.priority)
            )
        }
        return arr
    }

    /** Record a completed pairing: the machine's name and
     *  its ways in. Pairing does NOT open either road — both
     *  switches stay as they stand (off, on a fresh pair),
     *  and any earlier verification is void: the new pairing
     *  must verify on its own. The token is NOT recorded
     *  here — it lives in the vault, nowhere else. */
    fun recordPairing(root: JSONObject, parsed: ParseResult) {
        root.put("paired", true)
        root.put("serverName", parsed.serverName)
        root.put("endpoints", endpointsJson(parsed.endpoints))
        val relays = JSONArray()
        for (h in parsed.relayHosts) relays.put(h)
        root.put("relayHosts", relays)
        root.put("botId", "")
        root.put("botName", "")
        root.put("verified", false)
        root.put("transport", "")
        root.put("liveBaseUrl", "")
        root.put("threadId", "")
        root.put("lastSeenIds", JSONArray())
        root.put("pendingApprovals", JSONArray())
        root.put("lastResult", "")
    }

    /** Close the roads and forget the pairing whole:
     *  endpoint, machine name, designated bot, thread and
     *  approvals. (The vault token is removed by the shell —
     *  unpair forgets the road entire.) */
    fun unpair(root: JSONObject) {
        root.put("paired", false)
        root.put("serverName", "")
        root.put("endpoints", JSONArray())
        root.put("relayHosts", JSONArray())
        root.put("botId", "")
        root.put("botName", "")
        root.put("seatOn", false)
        root.put("workOn", false)
        root.put("verified", false)
        root.put("transport", "")
        root.put("liveBaseUrl", "")
        root.put("threadId", "")
        root.put("lastSeenIds", JSONArray())
        root.put("pendingApprovals", JSONArray())
        root.put("lastResult", "")
    }

    /** His seat switch. Turning it ON refuses, named, while
     *  unpaired — a switch cannot open a road that does not
     *  exist (NovaBus's rule, carried whole). */
    fun setSeat(root: JSONObject, on: Boolean): String? {
        if (on && !isPaired(root)) {
            return "Maus is not paired yet — pair Nova with the computer first, then switch the seat on."
        }
        root.put("seatOn", on)
        return null
    }

    /** His work-road switch — the second switch, never
     *  merged with the seat. Same unpaired refusal. */
    fun setWork(root: JSONObject, on: Boolean): String? {
        if (on && !isPaired(root)) {
            return "Maus is not paired yet — pair Nova with the computer first, then switch the work road on."
        }
        root.put("workOn", on)
        return null
    }

    fun setDesignated(root: JSONObject, botId: String, botName: String) {
        root.put("botId", botId)
        root.put("botName", botName)
    }

    /** The endpoint a crossing addresses now: the verified
     *  live one while a check stands, else the first direct
     *  (non-relay) candidate in F4 order. Null when no
     *  direct candidate exists. */
    fun liveEndpoint(root: JSONObject): Endpoint? {
        val eps = endpointsOf(root)
        val live = root.optString("liveBaseUrl", "")
        if (root.optBoolean("verified", false) && live.isNotEmpty()) {
            eps.firstOrNull { it.baseUrl == live }?.let { return it }
        }
        return eps.firstOrNull { it.transport != Transport.RELAY }
    }

    // ---------- journal lines (NovaBus mould, pure) ----------

    fun pairJournalLine(serverName: String): String =
        "Maus link: paired with $serverName — the device token is in the vault, shown nowhere; both switches stand as they were."

    fun unpairJournalLine(): String =
        "Maus link: unpaired — the endpoint, the designated bot and the vault token are forgotten."

    fun switchJournalLine(which: String, on: Boolean): String =
        "Maus link: the $which switch is ${if (on) "ON" else "OFF"} (his hand)."

    fun crossingLine(kind: String, detail: String): String =
        "Maus crossing ($kind): $detail"

    fun failureLine(stage: String, why: String): String =
        "Maus link failed at $stage: $why"

    // ---------- the wire (pure builders + parsers) ----------

    /** POST /api/pair's body: the one-time credential and
     *  the name the PC will know this device by. */
    fun pairBody(credential: String, deviceName: String): String =
        JSONObject().put("credential", credential).put("deviceName", deviceName).toString()

    /** The redemption's answer: the device token + the
     *  server's name. Null when the body does not read as a
     *  redemption (a refusal body carries error/code, no
     *  token). The token is returned to the caller, whose
     *  only permitted act is storing it in the vault. */
    data class PairReply(val token: String, val serverName: String)

    fun parsePairReply(body: String): PairReply? {
        return try {
            val root = JSONObject(body)
            val token = root.optString("token", "").trim()
            if (token.isEmpty()) return null
            PairReply(token, root.optString("serverName", "").trim())
        } catch (e: Exception) {
            null
        }
    }

    /** A refusal body's own words (the sidecar answers a
     *  refused redemption with {error, code}) — quoted in
     *  the report, never the credential. */
    fun refusalText(body: String): String {
        return try {
            val root = JSONObject(body)
            val err = root.optString("error", "").trim()
            val code = root.optString("code", "").trim()
            when {
                err.isNotEmpty() && code.isNotEmpty() -> "$err ($code)"
                err.isNotEmpty() -> err
                else -> ""
            }
        } catch (e: Exception) {
            ""
        }
    }

    data class Bot(val id: String, val name: String, val chief: Boolean)

    /** GET /api/bots' fleet: an array, or an object holding
     *  one under "bots". A bot is the Chief when its
     *  chiefOfStaff field stands (true, or "lead"). */
    fun parseBots(body: String): List<Bot>? {
        return try {
            val arr = when (val v = JSONObject(body).opt("bots")) {
                is JSONArray -> v
                else -> try {
                    JSONArray(body)
                } catch (e: Exception) {
                    return null
                }
            }
            val out = ArrayList<Bot>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val id = o.optString("id", "").trim()
                if (id.isEmpty()) continue
                val chiefRaw = o.opt("chiefOfStaff")
                val chief = chiefRaw == true || (chiefRaw is String && chiefRaw.isNotEmpty())
                out.add(Bot(id, o.optString("name", "").trim().ifEmpty { id }, chief))
            }
            out
        } catch (e: Exception) {
            null
        }
    }

    /** The seat's default addressee: the Chief when the
     *  fleet names one, else the first bot. */
    fun defaultBot(bots: List<Bot>): Bot? =
        bots.firstOrNull { it.chief } ?: bots.firstOrNull()

    /** One line of host transcript, as the fleet and thread
     *  reads carry it. [cardId]/[cardPrompt] stand when the
     *  line carries an approval card — the card's own words,
     *  never composed here. */
    data class HostLine(
        val id: String,
        val botId: String,
        val role: String,
        val kind: String,
        val text: String,
        val atMs: Long,
        val threadId: String,
        val cardId: String,
        val cardPrompt: String
    )

    private fun hostLineOf(o: JSONObject, botIdHint: String): HostLine? {
        val id = o.optString("id", "").trim()
        if (id.isEmpty()) return null
        val from = o.optJSONObject("from")
        val botId = (from?.optString("botId", "") ?: "").ifEmpty { botIdHint }
        var cardId = ""
        var cardPrompt = ""
        val card = o.optJSONObject("card")
        if (card != null) {
            cardId = card.optString("id", "").ifEmpty { card.optString("requestId", "") }.trim()
            cardPrompt = card.optString("prompt", "")
                .ifEmpty { card.optString("title", "") }
                .ifEmpty { card.optString("text", "") }
                .trim()
        }
        val at = o.optLong("at", 0L)
        return HostLine(
            id, botId, o.optString("role", ""), o.optString("kind", "text"),
            o.optString("text", ""), at, o.optString("threadId", ""), cardId, cardPrompt
        )
    }

    /** The fleet read's lines (GET /api/bots?messages=N):
     *  each bot's recent lines ride under its "messages".
     *  Lines are returned flat, each knowing its bot. */
    fun parseFleetLines(body: String): List<HostLine>? {
        return try {
            val root = JSONObject(body)
            val arr = (root.opt("bots") as? JSONArray) ?: return null
            val out = ArrayList<HostLine>()
            for (i in 0 until arr.length()) {
                val bot = arr.optJSONObject(i) ?: continue
                val botId = bot.optString("id", "")
                val msgs = bot.optJSONArray("messages") ?: continue
                for (j in 0 until msgs.length()) {
                    val o = msgs.optJSONObject(j) ?: continue
                    hostLineOf(o, botId)?.let { out.add(it) }
                }
            }
            out
        } catch (e: Exception) {
            null
        }
    }

    /** A thread read's lines (GET /api/threads/{id}/messages):
     *  an object holding "messages", or a bare array. */
    fun parseThreadLines(body: String): List<HostLine>? {
        return try {
            val arr = when (val v = JSONObject(body).opt("messages")) {
                is JSONArray -> v
                else -> try {
                    JSONArray(body)
                } catch (e: Exception) {
                    return null
                }
            }
            val out = ArrayList<HostLine>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                hostLineOf(o, "")?.let { out.add(it) }
            }
            out
        } catch (e: Exception) {
            null
        }
    }

    /** POST /api/bots/{id}/messages' body: the room's words,
     *  verbatim. */
    fun messageBody(text: String): String =
        JSONObject().put("text", text).toString()

    /** The thread id a send answer names, wherever the host
     *  puts it (threadId, thread.id, message.threadId) —
     *  "" when the answer names none. */
    fun threadIdOf(body: String): String {
        return try {
            val root = JSONObject(body)
            val direct = root.optString("threadId", "")
            if (direct.isNotEmpty()) return direct
            val thread = root.optJSONObject("thread")
            if (thread != null) {
                val id = thread.optString("id", "")
                if (id.isNotEmpty()) return id
            }
            val message = root.optJSONObject("message")
            if (message != null) {
                val id = message.optString("threadId", "")
                if (id.isNotEmpty()) return id
            }
            ""
        } catch (e: Exception) {
            ""
        }
    }

    /** The approval answer's body (PATCH …/cards/{id}): his
     *  words, verbatim, in the card's "answered" field. */
    fun cardAnswerBody(answer: String): String =
        JSONObject().put("answered", answer).toString()

    // ---------- the transport ----------

    data class Reply(val code: Int, val body: String)

    /** One request to the sidecar. Throwing names the
     *  failure — the shell journals it and reports the
     *  crossing as failed, with the stage. */
    fun interface MausTransport {
        fun request(method: String, baseUrl: String, path: String, token: String, body: String?): Reply
    }

    /** The production transport: HttpURLConnection, the
     *  device token as a Bearer header, no Origin header
     *  (a native client sends none — the sidecar refuses
     *  requests that carry one), plain timeouts, the
     *  response body read whole. */
    class HttpMausTransport : MausTransport {
        override fun request(method: String, baseUrl: String, path: String, token: String, body: String?): Reply {
            val conn = URL(baseUrl + path).openConnection() as HttpURLConnection
            try {
                conn.requestMethod = method
                conn.connectTimeout = 15_000
                conn.readTimeout = 30_000
                if (token.isNotEmpty()) conn.setRequestProperty("Authorization", "Bearer $token")
                if (body != null) {
                    conn.doOutput = true
                    conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val declared = conn.contentLengthLong
                if (declared > MAX_HTTP_RESPONSE_BYTES) {
                    throw java.io.IOException("the sidecar response exceeds the 2 MB limit")
                }
                val bytes = java.io.ByteArrayOutputStream(
                    if (declared in 0..MAX_HTTP_RESPONSE_BYTES.toLong()) declared.toInt() else 8192
                )
                stream?.use { input ->
                    val chunk = ByteArray(8192)
                    while (true) {
                        val n = input.read(chunk)
                        if (n < 0) break
                        if (bytes.size() + n > MAX_HTTP_RESPONSE_BYTES) {
                            throw java.io.IOException("the sidecar response exceeds the 2 MB limit")
                        }
                        bytes.write(chunk, 0, n)
                    }
                }
                val text = bytes.toByteArray().toString(Charsets.UTF_8)
                return Reply(code, text)
            } finally {
                conn.disconnect()
            }
        }
    }

    // ---------- the token's vault door ----------

    /** The device token's only home, behind a seam so the
     *  pairing flow can be exercised whole on the host: the
     *  production door is NovaVault's encrypted slot; a
     *  fixture's door is its own. Nothing else in this file
     *  touches the token's storage. */
    interface TokenVault {
        fun store(token: String): Boolean
        fun read(): String
        fun remove()
    }

    object VaultTokenVault : TokenVault {
        override fun store(token: String): Boolean = NovaVault.storeKey(VAULT_SLOT, token)
        override fun read(): String = try {
            NovaVault.plainKey(VAULT_SLOT)
        } catch (e: Exception) {
            ""
        }

        override fun remove() = NovaVault.removeKey(VAULT_SLOT)
    }

    // ---------- Android-side state ----------

    fun mausRoot(): JSONObject = stateRoot(NovaStore.settings())

    fun saveMaus() {
        try {
            NovaStore.saveNow()
        } catch (e: Exception) {
            // A failed save shows on the next live read; never faked.
        }
    }

    fun journalMaus(stage: String, line: String) {
        try {
            NovaJournal.write("maus-link", stage, line)
        } catch (e: Exception) {
            // The journal must never take the product down.
        }
    }

    fun paired(): Boolean = try {
        NovaStore.isLoaded() && isPaired(mausRoot())
    } catch (e: Exception) {
        false
    }

    fun seatLive(): Boolean = try {
        NovaStore.isLoaded() && seatLive(mausRoot())
    } catch (e: Exception) {
        false
    }

    /** The device token, from the vault only. "" when none
     *  stands — callers treat that as unpaired, whatever the
     *  state root claims (fail-closed, NovaLink's rule). */
    fun deviceToken(): String = VaultTokenVault.read()

    /** The ONE door-state derivation every surface reads:
     *  CONNECTED only while a pairing stands AND the last
     *  live authed check verified it; PAIRED when a pairing
     *  is stored; NOT_PAIRED otherwise. */
    fun doorState(): String {
        if (!paired()) return "NOT_PAIRED"
        return if (mausRoot().optBoolean("verified", false)) "CONNECTED" else "PAIRED"
    }

    fun isConnected(): Boolean = doorState() == "CONNECTED"

    /** The status line every surface shows, in plain words:
     *  the door state, the machine, the live transport, the
     *  designated bot, the two switches, and when she last
     *  checked + what that check found. "Connected" appears
     *  only in the CONNECTED state. */
    fun statusText(ctx: Context): String {
        if (!paired()) {
            return "Not paired — paste the OpenMausBot pairing link from your computer below to pair. Pairing alone opens nothing: the group seat and the work road each have their own switch."
        }
        val root = mausRoot()
        val name = root.optString("serverName", "").ifEmpty { "OpenMausBot" }
        val lead = when (doorState()) {
            "CONNECTED" -> "Connected — $name answered her token and its fleet read as itself, over ${root.optString("transport", "")}."
            else -> "Paired with $name — not connected right now."
        }
        val bot = root.optString("botName", "")
        val botText = if (bot.isNotEmpty()) "The room's lines go to $bot." else "No bot is designated yet — the first check names the Chief."
        val seat = if (seatOn(root)) "The group seat is ON." else "The group seat is OFF."
        val work = if (workOn(root)) "The work road is ON." else "The work road is OFF."
        var lastMs = 0L
        var lastResult = ""
        try {
            lastMs = root.optLong("lastCheckMs", 0L)
            lastResult = root.optString("lastResult", "")
        } catch (e: Exception) {
        }
        val last = if (lastMs > 0L) {
            val whenText = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(lastMs))
            if (lastResult.isNotEmpty()) "Last checked $whenText — $lastResult" else "Last checked $whenText."
        } else {
            "She has not checked yet."
        }
        return "$lead $botText $seat $work $last"
    }

    /** Record one check outcome on a root: lastCheckMs,
     *  lastResult, and the verified flag exactly as the
     *  check found it — a failure clears it. */
    private fun recordOutcome(root: JSONObject, nowMs: Long, ok: Boolean, result: String, transport: Transport?, liveBaseUrl: String) {
        root.put("lastCheckMs", nowMs)
        root.put("lastResult", result)
        root.put("verified", ok)
        root.put("transport", transport?.label ?: "")
        root.put("liveBaseUrl", if (ok) liveBaseUrl else "")
    }

    /**
     * The live authed check's core, over the candidates in
     * F4 order: the sidecar's health answers AND its fleet
     * read accepts the token AND parses as the host's own
     * fleet. Only then is the root verified, and the
     * transport named. A relay candidate is reported for
     * exactly what it is in this build — never attempted,
     * never claimed. Pure over (root, token, transport) —
     * the fixture drives it whole against a fixture
     * sidecar; the shell adds save + journal.
     */
    fun checkCore(root: JSONObject, token: String, transport: MausTransport, nowMs: Long): Pair<Boolean, String> {
        if (!isPaired(root)) return false to "not paired — there is nothing to check."
        if (token.isEmpty()) {
            val why = "the vault holds no device token — the pairing is incomplete; unpair and pair again."
            recordOutcome(root, nowMs, false, why, null, "")
            return false to why
        }
        var lastWhy = "no candidate answered."
        var relayWhy = ""
        for (ep in endpointsOf(root)) {
            if (ep.transport == Transport.RELAY) {
                relayWhy = "the relay road rides the host's e2e session, which this build does not yet speak — it is named, not connected."
                continue
            }
            try {
                val health = transport.request("GET", ep.baseUrl, "/api/health", "", null)
                if (health.code !in 200..299) {
                    lastWhy = "${ep.transport.label} answered its health door with HTTP ${health.code}."
                    continue
                }
                val fleet = transport.request("GET", ep.baseUrl, "/api/bots?messages=1", token, null)
                if (fleet.code !in 200..299) {
                    val refusal = refusalText(fleet.body)
                    lastWhy = "${ep.transport.label} refused her token (HTTP ${fleet.code})${if (refusal.isNotEmpty()) ": $refusal" else ""}."
                    continue
                }
                val bots = parseBots(fleet.body)
                if (bots == null) {
                    lastWhy = "${ep.transport.label} answered, but its fleet did not read as the host's own — not claimed as connected."
                    continue
                }
                // The check names the designated bot: the
                // standing pick, or the Chief by default.
                if (root.optString("botId", "").isEmpty()) {
                    defaultBot(bots)?.let { setDesignated(root, it.id, it.name) }
                }
                val okText = "the host at ${ep.baseUrl} answered as itself over ${ep.transport.label}."
                recordOutcome(root, nowMs, true, okText, ep.transport, ep.baseUrl)
                return true to okText
            } catch (e: Exception) {
                lastWhy = "${ep.transport.label} could not be reached: ${e.message ?: "no answer"}."
            }
        }
        val why = if (relayWhy.isNotEmpty() && lastWhy == "no candidate answered.") relayWhy else lastWhy
        recordOutcome(root, nowMs, false, why, null, "")
        return false to why
    }

    /** The shell's check: the core over the live root and
     *  the vault's token, then save + journal. Worker
     *  thread only. */
    fun runCheck(transport: MausTransport): Pair<Boolean, String> {
        val root = mausRoot()
        val result = checkCore(root, deviceToken(), transport, System.currentTimeMillis())
        try {
            saveMaus()
        } catch (e: Exception) {
            // A store failure never fakes the outcome the
            // caller reports — it reports what the check found.
        }
        journalMaus(
            if (result.first) "check" else "check-failed",
            if (result.first) crossingLine("check", result.second) else failureLine("check", result.second)
        )
        return result
    }

    /** The fleet read for the door's designated-bot pick:
     *  the host's bots, or null when no direct road answers
     *  as itself. Worker thread only. */
    fun fetchBots(transport: MausTransport): List<Bot>? {
        val root = mausRoot()
        if (!isPaired(root)) return null
        val token = deviceToken()
        if (token.isEmpty()) return null
        val ep = liveEndpoint(root) ?: return null
        return try {
            val reply = transport.request("GET", ep.baseUrl, "/api/bots", token, null)
            if (reply.code !in 200..299) null else parseBots(reply.body)
        } catch (e: Exception) {
            null
        }
    }

    fun checkNow(ctx: Context, done: ((Boolean, String) -> Unit)? = null) {
        Thread {
            val result = try {
                runCheck(HttpMausTransport())
            } catch (e: Exception) {
                false to "the check itself failed: ${e.message ?: "unknown"}."
            }
            done?.invoke(result.first, result.second)
        }.start()
    }

    /**
     * Pairing's core, pure over (root, transport, vault):
     * parse the link, redeem the one-time credential at the
     * first direct candidate that answers (F4 order), store
     * the device token through the vault door, and only
     * then record the pairing. Fail-closed throughout — a
     * token the vault refuses is not stored and nothing is
     * paired. The credential and the token are never
     * journalled, never echoed in a reason.
     */
    fun pairCore(root: JSONObject, raw: String, transport: MausTransport, vault: TokenVault): Pair<Boolean, String> {
        val parsed = parsePairingLink(raw)
        if (!parsed.ok) return false to parsed.reason
        var lastWhy = "no candidate answered."
        var relaySeen = false
        for (ep in parsed.endpoints) {
            if (ep.transport == Transport.RELAY) {
                relaySeen = true
                continue
            }
            val reply = try {
                transport.request("POST", ep.baseUrl, "/api/pair", "", pairBody(parsed.credential, DEVICE_NAME))
            } catch (e: Exception) {
                lastWhy = "${ep.transport.label} could not be reached: ${e.message ?: "no answer"}."
                continue
            }
            if (reply.code !in 200..299) {
                val refusal = refusalText(reply.body)
                lastWhy = "the computer refused the pairing (HTTP ${reply.code})${if (refusal.isNotEmpty()) ": $refusal" else ""}."
                continue
            }
            val pairReply = parsePairReply(reply.body)
            if (pairReply == null) {
                lastWhy = "${ep.transport.label} answered the pairing, but its answer carried no device token — nothing was paired."
                continue
            }
            if (!vault.store(pairReply.token)) {
                return false to "The computer paired her, but the device token could not be encrypted into Nova's vault — nothing was paired or saved."
            }
            recordPairing(root, parsed)
            if (pairReply.serverName.isNotEmpty()) root.put("serverName", pairReply.serverName)
            return true to "Paired with ${parsed.serverName} — check the connection to prove it."
        }
        if (relaySeen && lastWhy == "no candidate answered.") {
            lastWhy = "that link names only the relay road — its e2e session is one this build does not yet speak. Pair while the phone can reach the computer directly (tailnet or home Wi-Fi)."
        }
        return false to lastWhy
    }

    /**
     * Pair from a pasted link (the shell): the core over the
     * live root, the production transport and the real
     * vault, then save + journal. Worker thread only.
     */
    fun pairFromLink(ctx: Context, raw: String): Pair<Boolean, String> {
        val root = mausRoot()
        val result = pairCore(root, raw, HttpMausTransport(), VaultTokenVault)
        try {
            saveMaus()
        } catch (e: Exception) {
            // The report below carries the core's own words.
        }
        if (result.first) {
            journalMaus("pair", pairJournalLine(root.optString("serverName", "")))
            NovaJournal.logAction("Paired with Maus (${root.optString("serverName", "")}) — the token is in the vault, shown nowhere", "done")
        } else {
            journalMaus("pair-failed", failureLine("pair", result.second))
        }
        return result
    }

    /** Unpairing's core: the root forgets the road entire
     *  and the token leaves through the vault door. */
    fun unpairCore(root: JSONObject, vault: TokenVault) {
        unpair(root)
        vault.remove()
    }

    /** Forget the pairing entire (the shell). */
    fun unpair() {
        try {
            unpairCore(mausRoot(), VaultTokenVault)
            saveMaus()
        } catch (e: Exception) {
            // A store that cannot be written cannot be faked
            // as unpaired; the vault removal in the core has
            // still run where the root was reachable.
        }
        journalMaus("unpair", unpairJournalLine())
        NovaJournal.logAction("Unpaired from Maus — the token is forgotten", "done")
    }
}
