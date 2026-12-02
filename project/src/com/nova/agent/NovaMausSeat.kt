package com.nova.agent

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * NovaMausSeat — vc218 (build 126, Maus Build A): the Maus
 * seat's working engine in her group room (NovaGroupChat),
 * over the link NovaMausLink keeps.
 *
 * THE SHAPE (his settlement, charter §3): a line posted to
 * the room while the seat is live IS the message to the PC
 * — it crosses via the companion's bot-message verb to the
 * designated host bot (default the Chief), and the host's
 * reply lands back in the room as a maus line. There is no
 * second "message PC" surface.
 *
 * THE SEAT NEVER AUTHORS LOCALLY: this file composes no
 * maus text. What lands as a maus line is the host's own
 * words, carried verbatim by [pollReplies] through
 * NovaGroupChat.appendMausArrival — the one door. A send
 * that fails is journalled with its reason and reported to
 * the caller; nothing is dressed up as a reply.
 *
 * APPROVALS: a host line carrying a card is the host
 * asking. The ask surfaces in the room in the card's own
 * words and stands as a pending approval. It is answered
 * ONLY by [answerApproval], which takes his explicit
 * answer text — there is no code path here (or anywhere)
 * that answers an approval without his words. Her side
 * never answers a host approval on his behalf, and never
 * answers one that spends (charter fences: approvals
 * surface to him).
 *
 * STOP SUPREMACY: a crossing checks the caller's stop
 * flag before it sends — a stopped turn's line never
 * crosses, and the refusal is journalled as such. His
 * STOP on a live thread fires the host's interrupt verb
 * ([interrupt]).
 */
object NovaMausSeat {

    /** One pending host approval, as it stands in the
     *  link's state root: the card's id, its bot, the ask
     *  in the card's own words, and the line that carried
     *  it. */
    data class Approval(val cardId: String, val botId: String, val prompt: String, val msgId: String)

    fun approvalsOf(root: JSONObject): List<Approval> {
        val arr = root.optJSONArray("pendingApprovals") ?: return emptyList()
        val out = ArrayList<Approval>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val cardId = o.optString("cardId", "")
            if (cardId.isEmpty()) continue
            out.add(
                Approval(
                    cardId, o.optString("botId", ""),
                    o.optString("prompt", ""), o.optString("msgId", "")
                )
            )
        }
        return out
    }

    private fun putApprovals(root: JSONObject, approvals: List<Approval>) {
        val arr = JSONArray()
        for (a in approvals) {
            arr.put(
                JSONObject().put("cardId", a.cardId).put("botId", a.botId)
                    .put("prompt", a.prompt).put("msgId", a.msgId)
            )
        }
        root.put("pendingApprovals", arr)
    }

    fun seenIdsOf(root: JSONObject): Set<String> {
        val arr = root.optJSONArray("lastSeenIds") ?: return emptySet()
        val out = LinkedHashSet<String>()
        for (i in 0 until arr.length()) {
            val id = arr.optString(i, "")
            if (id.isNotEmpty()) out.add(id)
        }
        return out
    }

    /** The seen-ring: the last [cap] host line ids the
     *  receive road has landed, so a reply lands once. */
    fun rememberSeen(root: JSONObject, ids: List<String>, cap: Int = 100) {
        val merged = ArrayList<String>()
        merged.addAll(seenIdsOf(root))
        for (id in ids) if (id.isNotEmpty() && id !in merged) merged.add(id)
        val trimmed = if (merged.size > cap) merged.subList(merged.size - cap, merged.size) else merged
        val arr = JSONArray()
        for (id in trimmed) arr.put(id)
        root.put("lastSeenIds", arr)
    }

    /** The receive road's pure heart: from one fleet read,
     *  the designated bot's NEW lines — its own words only
     *  (role "bot"), ids never seen, in the host's order.
     *  His own crossed lines (role "user") are not arrivals
     *  and never land as maus lines. */
    fun newArrivals(lines: List<NovaMausLink.HostLine>, botId: String, seen: Set<String>): List<NovaMausLink.HostLine> =
        lines.filter { it.botId == botId && it.role == "bot" && it.id !in seen }

    /** The approvals a fleet read carries: card lines of
     *  the designated bot whose card is not already
     *  standing as pending. */
    fun newApprovals(lines: List<NovaMausLink.HostLine>, botId: String, standing: List<Approval>): List<Approval> {
        val known = standing.map { it.cardId }.toSet()
        val out = ArrayList<Approval>()
        for (l in lines) {
            if (l.botId != botId || l.cardId.isEmpty() || l.cardId in known) continue
            if (out.any { it.cardId == l.cardId }) continue
            out.add(Approval(l.cardId, l.botId, l.cardPrompt, l.id))
        }
        return out
    }

    // ---------- the shell ----------

    private fun storeDir(ctx: Context): File? = try {
        NovaStore.storeFile(ctx).parentFile ?: File(ctx.filesDir, NovaStore.STORE_DIR)
    } catch (e: Exception) {
        null
    }

    /** The crossing's door, checked before any word leaves:
     *  (endpoint, botId) or null. The seat must be live, the
     *  vault must hold the token, a bot must be designated,
     *  a direct road must exist. */
    private fun crossingDoor(root: JSONObject, token: String): Pair<NovaMausLink.Endpoint, String>? {
        if (!NovaMausLink.seatLive(root)) return null
        if (token.isEmpty()) return null
        val botId = root.optString("botId", "")
        if (botId.isEmpty()) return null
        val ep = NovaMausLink.liveEndpoint(root) ?: return null
        return ep to botId
    }

    private fun doorRefusal(root: JSONObject, token: String): String = when {
        !NovaMausLink.isPaired(root) -> "Maus is not paired — the line stayed in the room."
        !NovaMausLink.seatOn(root) -> "the Maus seat switch is off — the line stayed in the room."
        token.isEmpty() -> "the vault holds no device token — the line stayed in the room."
        root.optString("botId", "").isEmpty() -> "no host bot is designated yet — run a check in Settings › Link so the Chief is named; the line stayed in the room."
        else -> "no direct road to the computer stands (the link names only the relay, which this build does not speak) — the line stayed in the room."
    }

    /**
     * The send's core, pure over (root, token, transport):
     * one room line crosses to the designated host bot,
     * verbatim. [stopped] is the caller's stop flag, checked
     * before the send: a stopped turn's line never crosses.
     * Returns (crossed, report) — a failure is named, never
     * dressed as a reply. The caller saves the root.
     */
    fun crossCore(
        root: JSONObject, token: String, transport: NovaMausLink.MausTransport,
        text: String, stopped: () -> Boolean
    ): Pair<Boolean, String> {
        val door = crossingDoor(root, token)
        if (door == null) {
            val why = doorRefusal(root, token)
            NovaMausLink.journalMaus("crossing-refused", NovaMausLink.crossingLine("send", why))
            return false to why
        }
        if (stopped()) {
            val why = "the turn was stopped before the line crossed — STOP stands over this road."
            NovaMausLink.journalMaus("crossing-refused", NovaMausLink.crossingLine("send", why))
            return false to why
        }
        val (ep, botId) = door
        val reply = try {
            transport.request(
                "POST", ep.baseUrl, "/api/bots/$botId/messages", token,
                NovaMausLink.messageBody(text)
            )
        } catch (e: Exception) {
            val why = "the crossing failed: ${e.message ?: "no answer"}."
            NovaMausLink.journalMaus("crossing-failed", NovaMausLink.failureLine("send", why))
            return false to why
        }
        if (reply.code !in 200..299) {
            val refusal = NovaMausLink.refusalText(reply.body)
            val why = "the host refused the line (HTTP ${reply.code})${if (refusal.isNotEmpty()) ": $refusal" else ""}."
            NovaMausLink.journalMaus("crossing-failed", NovaMausLink.failureLine("send", why))
            return false to why
        }
        val threadId = NovaMausLink.threadIdOf(reply.body)
        if (threadId.isNotEmpty()) {
            root.put("threadId", threadId)
        }
        NovaMausLink.journalMaus(
            "crossing",
            NovaMausLink.crossingLine("send", "one room line crossed to ${root.optString("botName", botId)} over ${ep.transport.label}.")
        )
        return true to "crossed to ${root.optString("botName", botId)} over ${ep.transport.label}."
    }

    /**
     * One room line crosses (the shell): the core over the
     * live root and the vault's token, then the receive
     * road runs once behind it so a fast reply lands
     * without waiting. Worker thread only.
     */
    fun crossRoomLine(ctx: Context, text: String, stopped: () -> Boolean): Pair<Boolean, String> {
        val root = NovaMausLink.mausRoot()
        val result = crossCore(root, NovaMausLink.deviceToken(), NovaMausLink.HttpMausTransport(), text, stopped)
        try {
            NovaMausLink.saveMaus()
        } catch (e: Exception) {
        }
        if (result.first) pollReplies(ctx, force = true)
        return result
    }

    /**
     * The receive road: read the fleet, land the designated
     * bot's new lines in the room as maus lines (the host's
     * words verbatim, through the one arrival door), and
     * stand its new approval cards as pending approvals —
     * each ask ALSO landing in the room in the card's own
     * words, so the room sees Maus asking. Throttled
     * (the panel's refresh calls it freely; the road itself
     * keeps a few seconds between reads unless [force]).
     * Worker thread only; safe to call from a fresh Thread.
     */
    fun pollCore(
        root: JSONObject, token: String, transport: NovaMausLink.MausTransport,
        dir: File, force: Boolean, nowMs: Long
    ): Int {
        if (!NovaMausLink.seatLive(root)) return 0
        if (!force && nowMs - root.optLong("lastPollMs", 0L) < 4_000L) return 0
        root.put("lastPollMs", nowMs)
        val door = crossingDoor(root, token) ?: return 0
        val (ep, botId) = door
        val reply = try {
            transport.request("GET", ep.baseUrl, "/api/bots?messages=50", token, null)
        } catch (e: Exception) {
            NovaMausLink.journalMaus("crossing-failed", NovaMausLink.failureLine("receive", "the fleet read failed: ${e.message ?: "no answer"}."))
            return 0
        }
        if (reply.code !in 200..299) {
            NovaMausLink.journalMaus("crossing-failed", NovaMausLink.failureLine("receive", "the fleet read was refused (HTTP ${reply.code})."))
            return 0
        }
        val lines = NovaMausLink.parseFleetLines(reply.body) ?: run {
            NovaMausLink.journalMaus("crossing-failed", NovaMausLink.failureLine("receive", "the fleet read did not parse as the host's own lines."))
            return 0
        }
        val seen = seenIdsOf(root)
        val arrivals = newArrivals(lines, botId, seen)
        var landed = 0
        val landedIds = ArrayList<String>()
        for (line in arrivals) {
            landedIds.add(line.id)
            if (line.cardId.isNotEmpty()) continue // an ask: lands below, as itself
            if (line.text.isBlank()) continue
            val ts = if (line.atMs > 0) line.atMs else nowMs
            if (NovaGroupChat.appendMausArrival(dir, line.text, ts)) landed++
        }
        // Approvals: stand them pending, and land the ask in
        // the room in the card's own words (when it carries
        // words) — Maus asking, verbatim, never composed.
        val standing = approvalsOf(root)
        val fresh = newApprovals(lines, botId, standing)
        if (fresh.isNotEmpty()) {
            putApprovals(root, standing + fresh)
            for (a in fresh) {
                if (a.prompt.isNotBlank()) {
                    val src = arrivals.firstOrNull { it.id == a.msgId }
                    val ts = if (src != null && src.atMs > 0) src.atMs else nowMs
                    if (NovaGroupChat.appendMausArrival(dir, a.prompt, ts)) landed++
                }
            }
            NovaMausLink.journalMaus(
                "approval",
                NovaMausLink.crossingLine("receive", "${fresh.size} approval ask(s) from the host now stand pending for Harlem.")
            )
        }
        if (landedIds.isNotEmpty()) {
            rememberSeen(root, landedIds)
        }
        if (landed > 0) {
            NovaMausLink.journalMaus(
                "crossing",
                NovaMausLink.crossingLine("receive", "$landed line(s) from the host landed in the room.")
            )
        }
        return landed
    }

    /** The receive road (the shell): the core over the live
     *  root, the vault's token and the caller's store dir,
     *  then save. Worker thread only. */
    fun pollReplies(ctx: Context, force: Boolean = false): Int {
        val dir = storeDir(ctx) ?: return 0
        val root = NovaMausLink.mausRoot()
        val landed = pollCore(
            root, NovaMausLink.deviceToken(), NovaMausLink.HttpMausTransport(),
            dir, force, System.currentTimeMillis()
        )
        try {
            NovaMausLink.saveMaus()
        } catch (e: Exception) {
        }
        return landed
    }

    /** Kick the receive road from a UI surface: a fresh
     *  worker thread, throttled inside. */
    fun pollRepliesAsync(ctx: Context) {
        val appCtx = ctx.applicationContext
        Thread {
            try {
                pollReplies(appCtx, force = false)
            } catch (e: Exception) {
            }
        }.start()
    }

    /**
     * Answer one standing approval — with HIS words, and
     * only his words: [answer] is the exact text he typed
     * (or tapped) for this card. A blank answer refuses,
     * named; an unknown card refuses, named. The answer
     * crosses as the card's "answered" field; on the host's
     * acceptance the pending record clears and the crossing
     * is journalled. Worker thread only.
     */
    fun answerCore(
        root: JSONObject, token: String, transport: NovaMausLink.MausTransport,
        cardId: String, answer: String
    ): Pair<Boolean, String> {
        val words = answer.trim()
        if (words.isEmpty()) {
            return false to "An approval is answered in your words — the answer is empty, so nothing was sent."
        }
        val standing = approvalsOf(root)
        val target = standing.firstOrNull { it.cardId == cardId }
            ?: return false to "That approval no longer stands pending — it may already be answered."
        if (!NovaMausLink.isPaired(root)) {
            return false to "Maus is not paired — the answer could not cross."
        }
        if (token.isEmpty()) {
            return false to "The vault holds no device token — the answer could not cross."
        }
        val ep = NovaMausLink.liveEndpoint(root)
            ?: return false to "No direct road to the computer stands — the answer could not cross."
        val reply = try {
            transport.request(
                "PATCH", ep.baseUrl, "/api/bots/${target.botId}/cards/$cardId", token,
                NovaMausLink.cardAnswerBody(words)
            )
        } catch (e: Exception) {
            val why = "the answer's crossing failed: ${e.message ?: "no answer"}."
            NovaMausLink.journalMaus("crossing-failed", NovaMausLink.failureLine("answer", why))
            return false to why
        }
        if (reply.code !in 200..299) {
            val refusal = NovaMausLink.refusalText(reply.body)
            val why = "the host refused the answer (HTTP ${reply.code})${if (refusal.isNotEmpty()) ": $refusal" else ""}."
            NovaMausLink.journalMaus("crossing-failed", NovaMausLink.failureLine("answer", why))
            return false to why
        }
        putApprovals(root, standing.filter { it.cardId != cardId })
        NovaMausLink.journalMaus(
            "crossing",
            NovaMausLink.crossingLine("answer", "Harlem answered one host approval; his words crossed verbatim.")
        )
        return true to "Your answer crossed to the host."
    }

    /** Answer one standing approval (the shell): the core
     *  over the live root and the vault's token, then save.
     *  Worker thread only. */
    fun answerApproval(ctx: Context, cardId: String, answer: String): Pair<Boolean, String> {
        val root = NovaMausLink.mausRoot()
        val result = answerCore(root, NovaMausLink.deviceToken(), NovaMausLink.HttpMausTransport(), cardId, answer)
        try {
            NovaMausLink.saveMaus()
        } catch (e: Exception) {
        }
        if (result.first) NovaJournal.logAction("Answered a Maus approval in the group room", "done")
        return result
    }

    /**
     * STOP's road on this link: fire the host's interrupt
     * verb at the designated bot, so a live thread halts on
     * his word. Journalled either way; a failure is named,
     * never hidden. Worker thread only.
     */
    fun interruptCore(
        root: JSONObject, token: String, transport: NovaMausLink.MausTransport
    ): Pair<Boolean, String> {
        if (!NovaMausLink.isPaired(root)) return false to "Maus is not paired — nothing to interrupt."
        val botId = root.optString("botId", "")
        if (botId.isEmpty()) return false to "No host bot is designated — nothing to interrupt."
        if (token.isEmpty()) return false to "The vault holds no device token — the interrupt could not cross."
        val ep = NovaMausLink.liveEndpoint(root)
            ?: return false to "No direct road to the computer stands — the interrupt could not cross."
        val reply = try {
            transport.request(
                "POST", ep.baseUrl, "/api/bots/$botId/interrupt", token, "{}"
            )
        } catch (e: Exception) {
            val why = "the interrupt's crossing failed: ${e.message ?: "no answer"}."
            NovaMausLink.journalMaus("crossing-failed", NovaMausLink.failureLine("interrupt", why))
            return false to why
        }
        if (reply.code !in 200..299) {
            val why = "the host refused the interrupt (HTTP ${reply.code})."
            NovaMausLink.journalMaus("crossing-failed", NovaMausLink.failureLine("interrupt", why))
            return false to why
        }
        NovaMausLink.journalMaus(
            "crossing",
            NovaMausLink.crossingLine("interrupt", "Harlem's STOP fired the host's interrupt at ${root.optString("botName", botId)}.")
        )
        return true to "The interrupt crossed — the host's thread is halted."
    }

    /** STOP's road on this link (the shell). Worker thread
     *  only. */
    fun interrupt(ctx: Context): Pair<Boolean, String> =
        interruptCore(NovaMausLink.mausRoot(), NovaMausLink.deviceToken(), NovaMausLink.HttpMausTransport())

    // ---------- the room-side contract (build 127, joined
    // at the build-28 combine) ----------

    /** The link seam (build 127 / vc219, leg 3): the room
     *  side's contract over the link. Production binds
     *  [port] to NovaMausLink through [LinkPort] (installed
     *  by [installProductionPort]); until a port stands,
     *  the seat reads not-connected and nothing crosses. */
    interface Port {
        fun connected(): Boolean
        fun deliverToHost(text: String): Boolean
    }

    @Volatile
    var port: Port? = null

    /** Cross one room line to the host through the
     *  contract seam. False when no port stands, when the
     *  port is not connected, or when delivery fails.
     *  Authors NOTHING in the room either way — her own
     *  room line is authored by the chat's standing post
     *  path, never by the seat. (The turn-scoped production
     *  crossing is [crossRoomLine], which carries the
     *  turn's stop flag; this seam has no turn.) */
    fun crossToHost(text: String): Boolean {
        val p = port ?: return false
        if (!p.connected()) return false
        return p.deliverToHost(text)
    }

    /** The receive door the contract names: a host line
     *  that ARRIVED over the link lands in the room as a
     *  "maus" line, through NovaGroupChat's one maus write
     *  door (appendArrivedMaus delegates to
     *  appendMausArrival). */
    fun onHostLine(storeDir: File, text: String, ts: Long): Boolean =
        NovaGroupChat.appendArrivedMaus(storeDir, text, ts)

    /** The seat's state line, contract form: the room does
     *  not own link state — it is read off the port. */
    fun stateLine(): String =
        NovaGroupChat.mausStateLine(port?.connected() == true)

    /** The production Port over NovaMausLink (the
     *  build-28 combine binding): connected reads the
     *  link's own honesty — the seat live AND the last
     *  live check verified; delivery rides the same pure
     *  crossing core the turn-scoped road uses, over the
     *  live root, the vault's token and the production
     *  transport. */
    object LinkPort : Port {
        override fun connected(): Boolean {
            val root = NovaMausLink.mausRoot()
            return NovaMausLink.seatLive(root) && root.optBoolean("verified", false)
        }

        override fun deliverToHost(text: String): Boolean {
            val root = NovaMausLink.mausRoot()
            val result = crossCore(
                root, NovaMausLink.deviceToken(), NovaMausLink.HttpMausTransport(), text
            ) { false }
            try {
                NovaMausLink.saveMaus()
            } catch (e: Exception) {
            }
            return result.first
        }
    }

    /** Install the production Port binding. Idempotent;
     *  called from the group room's surface (NovaMain-
     *  Activity) beside the receive road's kick, so the
     *  contract seam stands bound wherever the room is
     *  live. A fixture's own port assignment is never
     *  overridden once set. */
    fun installProductionPort() {
        if (port == null) port = LinkPort
    }
}
