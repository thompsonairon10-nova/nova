package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject

/**
 * NovaMausWork — MAUS BUILD B: THE WORK ROAD (Maus charter §4,
 * items 5–7; lane vc220, dissolved into the ONE build vc218 by
 * the owner's merge order 2026-12-02 07:33 EST: "Build
 * everything together now — ONE build").
 *
 * Build A (build 126) stands the link and the seat: NovaMausLink
 * pairs her to the OpenMausBot host, holds the device token in
 * her vault, and carries the Settings › Link door with its two
 * never-merged switches. THIS file is the second switch's
 * machinery — the work road:
 *
 *  5. DEPLOYMENT: the Creative Bot Engine's bot designs
 *     (NovaEngineBrains.BotDesign) deploy to the host through
 *     the companion's narrow bot-creation verbs, within the
 *     fields a device may set — name, instructions (the soul),
 *     profile identity, and the model. Fields a device may NOT
 *     set (approval level, computer, tools, peers) are never
 *     sent and never pretended: the deploy receipt NAMES them
 *     as his to set in the host app.
 *  6. BOT API KEYS: per-bot keys he mints in the host app and
 *     hands her are stored in her vault, named per bot —
 *     CONFINED KEYS ONLY (charter fork F3, carried as settled).
 *     An "Acts as me" (acts-as-owner) key is REFUSED at the
 *     door and refused again at call time if a stored record
 *     ever claims that policy. There is no marked-key slot.
 *  7. LIFECYCLE: start / interrupt / queue steer / drop queued
 *     / read state ride the companion verbs that exist.
 *     Pause and resume have NO verb on the host; they are
 *     reported as not-hers-to-do, never faked by substituting
 *     a different act.
 *
 * THE FENCES (charter §4, non-negotiable, carried whole):
 *  - His authorization per road: every operation passes the
 *    gate — paired (Build A's link state) AND the work-road
 *    switch on. Either off, the road refuses by name.
 *  - STOP supremacy: [stopDeployed] fires the host interrupt
 *    and drops the queue for a deployed bot's live job; every
 *    verb is attempted and every result named — a failed verb
 *    never blocks the rest of the stop.
 *  - Money lock: no step here moves money; her side never
 *    mints, marks, or widens a key, and never answers a host
 *    approval (approvals are Build A's seat surface, his to
 *    answer).
 *  - The host holds no keys of hers: the only credentials on
 *    this road are host-minted — the device token (Build A's,
 *    in her vault) and per-bot Bot API keys (this file's, in
 *    her vault). No baked key, no OpenRouter key, no vault
 *    credential, no settings cross. Her vault is not synced
 *    by this road.
 *  - Failure honesty: an unreachable host, a refused verb, a
 *    confined refusal — each is named with its reason, in the
 *    journal and in the outcome. No silent empties.
 *
 * SHAPE: a pure core over two ports — [MausLinkPort] (Build A's
 * link, joined at the combine) and [MausHttpPort] (raw HTTP for
 * the Bot API's hooks base, which is not a companion route).
 * The fixture exercises the core over deterministic port edges,
 * the house idiom; the ports' production bindings are the
 * combine's wiring step.
 */
object NovaMausWork {

    /** Her vault slot for the per-bot Bot API key records —
     *  one JSON object: botId → {name, key, policy, storedAt}.
     *  Sibling to Build A's `maus-link` device-token slot;
     *  neither slot's value is ever journalled or echoed. */
    const val VAULT_SLOT_BOTKEYS: String = "maus-botkeys"

    /** The only key policy this road stores or spends. */
    const val POLICY_CONFINED: String = "confined-only"

    /** The host's soul (instructions) byte cap, of record in
     *  the host's own shared profile limits. A design whose
     *  composed instructions exceed it is refused before any
     *  call — never truncated silently. */
    const val SOUL_BYTE_CAP: Int = 24_000

    /** The host's bot-name character cap, of record likewise. */
    const val NAME_CHAR_CAP: Int = 100

    // ================= THE PORTS (Build A joins here) =================

    /** One HTTP exchange's result, as the core needs it:
     *  a status and a body, or a named transport failure. */
    sealed class CallResult {
        data class Answered(val status: Int, val body: String) : CallResult()
        data class Unreachable(val why: String) : CallResult()
    }

    /** Build A's link, as the work road needs it. Implemented
     *  by NovaMausLink at the combine (flagged in the lane
     *  register): the link state, the work-road switch, and an
     *  authed companion call riding the vault device token. */
    interface MausLinkPort {
        /** True only on Build A's connection-honesty standard:
         *  paired + a live authed check + the host answering
         *  as itself. */
        fun isPaired(): Boolean

        /** The Settings › Link door's second switch. Pairing
         *  alone opens nothing; this switch alone cannot open
         *  an unpaired road. */
        fun workRoadOn(): Boolean

        /** One authed call to the companion sidecar. [path]
         *  begins "/api/". The device token never leaves this
         *  port's implementation. */
        fun companionCall(method: String, path: String, body: JSONObject?): CallResult

        /** The host's hooks base (the Bot API's address), as
         *  learned at pairing; null while unpaired. */
        fun hooksBase(): String?
    }

    /** Raw HTTP for the Bot API door, whose base is the host's
     *  webhook receiver, not the companion. Bearer is the
     *  per-bot key, supplied per call from the vault record. */
    interface MausHttpPort {
        fun post(url: String, bearer: String?, body: JSONObject): CallResult
    }

    /** The vault seam for this road's two slots. Production
     *  binding is NovaVault itself (encrypted, fail-closed);
     *  the fixture binds an in-memory edge so the key fence's
     *  logic — classification, the policy re-read, the slot
     *  round-trip — runs standalone, the house idiom. */
    interface MausVaultPort {
        fun read(slot: String): String
        fun write(slot: String, value: String): Boolean
    }

    object NovaVaultBinding : MausVaultPort {
        override fun read(slot: String): String = NovaVault.plainKey(slot)
        override fun write(slot: String, value: String): Boolean = NovaVault.storeKey(slot, value)
    }

    @Volatile
    var vaultPort: MausVaultPort = NovaVaultBinding

    /** The gate every work-road operation passes. Returns the
     *  refusal's name, or null when the road stands open. */
    fun gateRefusal(link: MausLinkPort): String? = when {
        !link.isPaired() ->
            "Maus is not paired — the work road opens only on a paired link (Build A's door)"
        !link.workRoadOn() ->
            "the Maus work road is switched off in Settings › Link — pairing alone opens nothing"
        else -> null
    }

    private fun journal(line: String, status: String) {
        NovaJournal.logAction(line, status)
    }

    // ================= §DEPLOY — the packet =================

    /** Where one design field lands on the work road. */
    enum class Disposition {
        /** Sent to the host in the deployment packet. */
        SENT,

        /** A device may not set it; named in the receipt as
         *  his to set in the host app. Never sent, never
         *  pretended. */
        HOST_APP_ONLY,

        /** Hers alone: her post-deploy verification duties.
         *  Never sent — they are how she proves the deploy. */
        VERIFY_ONLY
    }

    data class DeployField(val field: String, val disposition: Disposition, val reason: String)

    /** One call in the packet, in order. [pathTemplate] carries
     *  "{id}" where the created bot's id lands. */
    data class DeployCall(val method: String, val pathTemplate: String, val body: JSONObject)

    /** The whole packet, computed before any call: the calls,
     *  the field dispositions, and the verification the deploy
     *  must pass before a receipt exists. */
    data class DeployPlan(
        val botName: String,
        val calls: List<DeployCall>,
        val fields: List<DeployField>,
        val completionChecks: List<String>
    )

    sealed class PlanOutcome {
        data class Planned(val plan: DeployPlan) : PlanOutcome()
        data class Refused(val why: String) : PlanOutcome()
    }

    /** The instructions (the host's soul) a design composes:
     *  its purpose, then its architecture. Nothing else of the
     *  design is prose the host bot needs. */
    fun composeInstructions(d: NovaEngineBrains.BotDesign): String =
        d.purpose.trim() + "\n\n" + d.architecture.trim()

    /** Build the deployment packet for a design, or refuse it
     *  by name. Pure: no calls are made here. The design must
     *  first stand whole under the creative engine's own
     *  validation — a refused design never deploys. [model] is
     *  the host model he (or the deploying turn) names; null
     *  leaves the host's default, named in the plan. */
    fun deployPlan(d: NovaEngineBrains.BotDesign, model: String?): PlanOutcome {
        val problems = NovaEngineBrains.validateDesign(d)
        if (problems.isNotEmpty()) {
            return PlanOutcome.Refused("the design itself is refused: " + problems.joinToString("; "))
        }
        if (d.name.length > NAME_CHAR_CAP) {
            return PlanOutcome.Refused(
                "the bot's name is ${d.name.length} characters — the host caps a name at $NAME_CHAR_CAP"
            )
        }
        val instructions = composeInstructions(d)
        val soulBytes = instructions.toByteArray(Charsets.UTF_8).size
        if (soulBytes > SOUL_BYTE_CAP) {
            return PlanOutcome.Refused(
                "the composed instructions are $soulBytes bytes — the host caps a bot's soul at $SOUL_BYTE_CAP; shorten the design, nothing was truncated for you"
            )
        }
        val fields = mutableListOf<DeployField>()
        fields += DeployField("name", Disposition.SENT, "the bot's name, in the create call")
        fields += DeployField(
            "instructions", Disposition.SENT,
            "purpose + architecture, composed as the bot's soul in the create call"
        )
        fields += DeployField(
            "tools", Disposition.HOST_APP_ONLY,
            "a device may not set a host bot's tools — he sets them in the host app"
        )
        fields += DeployField(
            "lifecycle", Disposition.HOST_APP_ONLY,
            "approval level and lifecycle policy are the host app's, not a device's"
        )
        fields += DeployField(
            "language", Disposition.HOST_APP_ONLY,
            "the host bot's engine is the host's own choice; the model patch below is the only engine word a device carries"
        )
        fields += DeployField(
            "completionChecks", Disposition.VERIFY_ONLY,
            "her post-deploy checks — how she proves the deploy, never sent to the host"
        )

        val calls = mutableListOf<DeployCall>()
        val create = JSONObject()
        create.put("name", d.name)
        create.put("role", d.purpose.trim())
        create.put("instructions", instructions)
        calls += DeployCall("POST", "/api/bots", create)
        if (model != null && model.isNotBlank()) {
            val m = JSONObject()
            m.put("model", model.trim())
            calls += DeployCall("PATCH", "/api/bots/{id}/model", m)
            fields += DeployField("model", Disposition.SENT, "the model he named, in the model patch")
        } else {
            fields += DeployField(
                "model", Disposition.HOST_APP_ONLY,
                "no model was named — the host's default stands; he can change it in the host app"
            )
        }
        return PlanOutcome.Planned(DeployPlan(d.name, calls, fields, d.completionChecks))
    }

    /** A deployment receipt. Exists ONLY after the created bot
     *  is read back from the host and verified standing —
     *  the deployment engine's discipline (125): package →
     *  verify → receipt, never a receipt off an assumption. */
    data class DeployReceipt(
        val botId: String,
        val botName: String,
        val sentFields: List<String>,
        val hostAppOnly: List<DeployField>,
        val verifyNote: String
    )

    sealed class DeployOutcome {
        data class Deployed(val receipt: DeployReceipt) : DeployOutcome()
        data class Failed(val why: String) : DeployOutcome()
    }

    /** Run a deployment: gate, plan, the calls in order, then
     *  verification — GET the created bot's overview and
     *  require it to answer with the deployed name before any
     *  receipt is written. Every crossing is journalled. */
    fun deploy(link: MausLinkPort, d: NovaEngineBrains.BotDesign, model: String?): DeployOutcome {
        gateRefusal(link)?.let {
            journal("Maus deploy refused: $it", "refused")
            return DeployOutcome.Failed(it)
        }
        val plan = when (val p = deployPlan(d, model)) {
            is PlanOutcome.Refused -> {
                journal("Maus deploy of '${d.name}' refused before any call: ${p.why}", "refused")
                return DeployOutcome.Failed(p.why)
            }
            is PlanOutcome.Planned -> p.plan
        }
        var botId: String? = null
        for (call in plan.calls) {
            val path = if (botId != null) call.pathTemplate.replace("{id}", botId) else call.pathTemplate
            if (path.contains("{id}")) {
                val why = "the packet's call order broke — a call needed the created bot's id before it existed"
                journal("Maus deploy of '${plan.botName}' failed: $why", "failed")
                return DeployOutcome.Failed(why)
            }
            when (val r = link.companionCall(call.method, path, call.body)) {
                is CallResult.Unreachable -> {
                    val why = "the host was unreachable at ${call.method} $path: ${r.why}"
                    journal("Maus deploy of '${plan.botName}' failed: $why", "failed")
                    return DeployOutcome.Failed(why)
                }
                is CallResult.Answered -> {
                    if (r.status !in 200..299) {
                        val why = "the host refused ${call.method} $path (HTTP ${r.status})"
                        journal("Maus deploy of '${plan.botName}' failed: $why", "failed")
                        return DeployOutcome.Failed(why)
                    }
                    if (botId == null) {
                        botId = parseCreatedBotId(r.body)
                        if (botId == null) {
                            val why = "the host answered the create call without a bot id — the deploy cannot be verified, so no receipt stands"
                            journal("Maus deploy of '${plan.botName}' failed: $why", "failed")
                            return DeployOutcome.Failed(why)
                        }
                    }
                }
            }
        }
        val id = botId!!
        // Verification: the bot must read back, named as deployed.
        when (val r = link.companionCall("GET", "/api/bots/$id/overview", null)) {
            is CallResult.Unreachable -> {
                val why = "the bot was created ($id) but verification could not reach the host: ${r.why} — no receipt stands"
                journal("Maus deploy of '${plan.botName}' unverified: $why", "failed")
                return DeployOutcome.Failed(why)
            }
            is CallResult.Answered -> {
                if (r.status !in 200..299 || !overviewNamesBot(r.body, plan.botName)) {
                    val why = "the bot was created ($id) but its overview does not read back as '${plan.botName}' — no receipt stands"
                    journal("Maus deploy of '${plan.botName}' unverified: $why", "failed")
                    return DeployOutcome.Failed(why)
                }
            }
        }
        val receipt = DeployReceipt(
            botId = id,
            botName = plan.botName,
            sentFields = plan.fields.filter { it.disposition == Disposition.SENT }.map { it.field },
            hostAppOnly = plan.fields.filter { it.disposition == Disposition.HOST_APP_ONLY },
            verifyNote = "read back from the host's overview as '${plan.botName}'"
        )
        journal(
            "Deployed '${plan.botName}' to Maus (bot $id) — sent: ${receipt.sentFields.joinToString(", ")}; " +
                "his to set in the host app: ${receipt.hostAppOnly.joinToString(", ") { it.field }}",
            "done"
        )
        return DeployOutcome.Deployed(receipt)
    }

    /** The created bot's id out of a create answer: {"id": …}
     *  or {"bot": {"id": …}} — the two shapes the harness
     *  answers in. Anything else is not an id. */
    fun parseCreatedBotId(body: String): String? = try {
        val o = JSONObject(body)
        val direct = o.optString("id", "")
        if (direct.isNotEmpty()) direct
        else o.optJSONObject("bot")?.optString("id", "")?.ifEmpty { null }
    } catch (e: Exception) {
        null
    }

    /** Does an overview answer name this bot? Reads "name" at
     *  the top or under "bot". A nameless overview verifies
     *  nothing. */
    fun overviewNamesBot(body: String, name: String): Boolean = try {
        val o = JSONObject(body)
        o.optString("name", "") == name ||
            o.optJSONObject("bot")?.optString("name", "") == name
    } catch (e: Exception) {
        false
    }

    // ================= §BOTKEYS — confined keys only =================

    /** What handed key material is, judged before it is stored
     *  or spent. The fence (charter F3): a key marked
     *  "Acts as me" (acts-as-owner) is refused — this road has
     *  no slot for one, at intake or at call time. */
    sealed class KeyClass {
        /** A confined key: a bare bearer, or a descriptor whose
         *  marking fields are absent or explicitly off. */
        data class Confined(val key: String, val botIdHint: String?) : KeyClass()

        /** The material claims the acts-as-owner marking. */
        data class RefusedActsAsOwner(val why: String) : KeyClass()

        /** Not key material this door can read. */
        data class RefusedMalformed(val why: String) : KeyClass()
    }

    private val ACTS_AS_KEYS = listOf("actsAsOwner", "acts-as-owner", "actsAsMe", "acts-as-me", "acts_as_owner")

    private fun truthy(v: Any?): Boolean = when (v) {
        is Boolean -> v
        is String -> v.equals("true", ignoreCase = true) || v.equals("yes", ignoreCase = true)
        is Number -> v.toInt() != 0
        else -> false
    }

    /** Judge handed key material. Forms the door reads:
     *  (a) a bare key string — an opaque bearer, stored under
     *      the confined-only policy (the marking lives on the
     *      host, and this door's policy is the fence her side
     *      can hold: no marked slot exists here);
     *  (b) a JSON descriptor {botId, key, …} — any truthy
     *      acts-as marking in it refuses the whole hand-over,
     *      as does "confined": false.
     *  Anything else is malformed and refused by name. */
    fun classifyKeyMaterial(raw: String): KeyClass {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return KeyClass.RefusedMalformed("nothing was handed over")
        if (trimmed.startsWith("{")) {
            val o = try {
                JSONObject(trimmed)
            } catch (e: Exception) {
                return KeyClass.RefusedMalformed("the handed material reads as JSON but does not parse")
            }
            for (k in ACTS_AS_KEYS) {
                if (o.has(k) && truthy(o.get(k))) {
                    return KeyClass.RefusedActsAsOwner(
                        "this key is marked 'Acts as me' (acts-as-owner) — Build B takes confined keys only (charter F3); " +
                            "unmark it in the host app, or give the word per bot on a later build"
                    )
                }
            }
            if (o.has("confined") && !truthy(o.get("confined"))) {
                return KeyClass.RefusedActsAsOwner(
                    "the handed record declares itself not confined — Build B takes confined keys only (charter F3)"
                )
            }
            val key = o.optString("key", "").trim()
                .ifEmpty { o.optString("apiKey", "").trim() }
            if (key.isEmpty()) return KeyClass.RefusedMalformed("the descriptor carries no key")
            if (key.any { it.isWhitespace() }) return KeyClass.RefusedMalformed("the descriptor's key carries whitespace — not a key this door can hold")
            val hint = o.optString("botId", "").trim().ifEmpty { null }
            return KeyClass.Confined(key, hint)
        }
        if (trimmed.any { it.isWhitespace() }) {
            return KeyClass.RefusedMalformed("the handed material carries whitespace — not a bare key this door can hold")
        }
        if (trimmed.length < 8) return KeyClass.RefusedMalformed("the handed material is too short to be a Bot API key")
        return KeyClass.Confined(trimmed, null)
    }

    /** The vault record for one bot's key, as JSON. The policy
     *  field is load-bearing: [botApiMessage] re-reads it on
     *  every call and refuses any record that does not say
     *  confined-only — a tampered or legacy marked record is
     *  refused at call time, not spent. */
    fun keyRecordJson(botId: String, botName: String, key: String, storedAtMs: Long): JSONObject {
        val o = JSONObject()
        o.put("botId", botId)
        o.put("name", botName)
        o.put("key", key)
        o.put("policy", POLICY_CONFINED)
        o.put("storedAt", storedAtMs)
        return o
    }

    /** The whole slot's contents: botId → record. A slot that
     *  does not parse reads as empty — never as marked. */
    fun parseKeySlot(slotJson: String?): JSONObject {
        if (slotJson.isNullOrBlank()) return JSONObject()
        return try {
            JSONObject(slotJson)
        } catch (e: Exception) {
            JSONObject()
        }
    }

    sealed class StoreOutcome {
        data class Stored(val botId: String) : StoreOutcome()
        data class Refused(val why: String) : StoreOutcome()
    }

    /** Store a handed key for one bot, in her vault, under the
     *  confined-only policy. The key value is never journalled
     *  and never echoed; the journal names the bot and the
     *  policy only. */
    fun storeBotKey(botId: String, botName: String, rawMaterial: String, nowMs: Long): StoreOutcome {
        if (botId.isBlank()) return StoreOutcome.Refused("no bot was named for the key")
        val key = when (val c = classifyKeyMaterial(rawMaterial)) {
            is KeyClass.Confined -> {
                if (c.botIdHint != null && c.botIdHint != botId) {
                    return StoreOutcome.Refused(
                        "the handed descriptor names bot ${c.botIdHint}, not $botId — a key is filed under its own bot only"
                    )
                }
                c.key
            }
            is KeyClass.RefusedActsAsOwner -> {
                journal("Refused a Bot API key for '$botName': ${c.why}", "refused")
                return StoreOutcome.Refused(c.why)
            }
            is KeyClass.RefusedMalformed -> {
                journal("Refused a Bot API key for '$botName': ${c.why}", "refused")
                return StoreOutcome.Refused(c.why)
            }
        }
        val slot = parseKeySlot(vaultPort.read(VAULT_SLOT_BOTKEYS))
        slot.put(botId, keyRecordJson(botId, botName, key, nowMs))
        if (!vaultPort.write(VAULT_SLOT_BOTKEYS, slot.toString())) {
            return StoreOutcome.Refused("her vault would not take the key record — nothing was stored")
        }
        journal("Stored a confined-only Bot API key for Maus bot '$botName' — the key itself is in her vault, shown nowhere", "done")
        return StoreOutcome.Stored(botId)
    }

    /** Forget one bot's key (his word, or the bot's removal).
     *  The journal names the bot, never the key. */
    fun forgetBotKey(botId: String): Boolean {
        val slot = parseKeySlot(vaultPort.read(VAULT_SLOT_BOTKEYS))
        if (!slot.has(botId)) return false
        slot.remove(botId)
        val ok = vaultPort.write(VAULT_SLOT_BOTKEYS, slot.toString())
        if (ok) journal("Forgot the Bot API key for Maus bot $botId — the road to that bot is closed on her side", "done")
        return ok
    }

    sealed class ThreadOutcome {
        /** The bot answered inline. */
        data class Replied(val thread: String, val reply: String) : ThreadOutcome()

        /** The thread stands; the bot is working or waiting on
         *  an approval only he can answer (in the host app or
         *  the room's seat surface — never by her). */
        data class Pending(val thread: String, val status: String) : ThreadOutcome()

        data class Refused(val why: String) : ThreadOutcome()
    }

    /** Start (or continue) a Bot API thread with one host bot,
     *  spending the stored CONFINED key. The stored record's
     *  policy is re-read on every call: anything but
     *  confined-only refuses before the key leaves the vault.
     *  The endpoint is the charter's of record:
     *  {hooksBase}/hooks/api/bots/{botId}/messages. */
    fun botApiMessage(link: MausLinkPort, http: MausHttpPort, botId: String, message: String): ThreadOutcome {
        gateRefusal(link)?.let { return ThreadOutcome.Refused(it) }
        val base = link.hooksBase()
            ?: return ThreadOutcome.Refused("the pairing named no hooks base — the Bot API door has no address")
        val slot = parseKeySlot(vaultPort.read(VAULT_SLOT_BOTKEYS))
        val rec = slot.optJSONObject(botId)
            ?: return ThreadOutcome.Refused("no Bot API key is stored for bot $botId — hand her one in the door first")
        if (rec.optString("policy", "") != POLICY_CONFINED) {
            journal(
                "Refused to spend the Bot API key for bot $botId: its stored record does not say $POLICY_CONFINED",
                "refused"
            )
            return ThreadOutcome.Refused(
                "the stored key record for bot $botId does not carry the confined-only policy — refused at call time (charter F3)"
            )
        }
        val key = rec.optString("key", "")
        if (key.isEmpty()) return ThreadOutcome.Refused("the stored record for bot $botId carries no key")
        val url = base.trimEnd('/') + "/hooks/api/bots/" + botId + "/messages"
        val body = JSONObject()
        body.put("message", message)
        return when (val r = http.post(url, key, body)) {
            is CallResult.Unreachable ->
                ThreadOutcome.Refused("the Bot API door was unreachable: ${r.why}")
            is CallResult.Answered -> {
                if (r.status !in 200..299) {
                    ThreadOutcome.Refused("the Bot API refused the call (HTTP ${r.status})")
                } else {
                    parseBotApiReply(r.body)
                        ?: ThreadOutcome.Refused("the Bot API answered in a shape this door does not read")
                }
            }
        }
    }

    /** A Bot API answer, in the host's published shapes:
     *  {reply, thread} once the bot answered, or
     *  {thread, status: working | needs_approval} meanwhile. */
    fun parseBotApiReply(body: String): ThreadOutcome? = try {
        val o = JSONObject(body)
        val thread = o.optString("thread", "")
        if (thread.isEmpty()) null
        else if (o.has("reply")) ThreadOutcome.Replied(thread, o.optString("reply", ""))
        else ThreadOutcome.Pending(thread, o.optString("status", "working"))
    } catch (e: Exception) {
        null
    }

    // ================= §LIFECYCLE — the verbs that exist =================

    /** Her lifecycle intents over a host bot. */
    enum class LifecycleIntent { START, INTERRUPT, PAUSE, RESUME, STATE, STEER, DROP_QUEUED }

    /** Where an intent lands: a real companion call, or the
     *  honest refusal — the host exposes no such verb and a
     *  different act is never substituted under its name. */
    sealed class LifecycleMapping {
        data class Call(val method: String, val path: String, val lands: String) : LifecycleMapping()
        data class NotHers(val why: String) : LifecycleMapping()
    }

    /** The mapping, of record against the companion allowlist:
     *  messages / interrupt / queue steer / queue delete /
     *  overview + activity exist. Pause and resume do not. */
    fun lifecycleMapping(intent: LifecycleIntent, botId: String, queueId: String?): LifecycleMapping =
        when (intent) {
            LifecycleIntent.START -> LifecycleMapping.Call(
                "POST", "/api/bots/$botId/messages",
                "starts a new thread with the bot — the start the host has"
            )
            LifecycleIntent.INTERRUPT -> LifecycleMapping.Call(
                "POST", "/api/bots/$botId/interrupt",
                "interrupts the bot's live turn"
            )
            LifecycleIntent.STEER -> {
                if (queueId.isNullOrEmpty()) LifecycleMapping.NotHers("steering needs the queued item's id")
                else LifecycleMapping.Call(
                    "POST", "/api/bots/$botId/queue/$queueId/steer",
                    "steers the queued item"
                )
            }
            LifecycleIntent.DROP_QUEUED -> {
                if (queueId.isNullOrEmpty()) LifecycleMapping.NotHers("dropping a queued item needs its id")
                else LifecycleMapping.Call(
                    "DELETE", "/api/bots/$botId/queue/$queueId",
                    "drops the queued item before it runs"
                )
            }
            LifecycleIntent.STATE -> LifecycleMapping.Call(
                "GET", "/api/bots/$botId/overview",
                "reads the bot's state"
            )
            LifecycleIntent.PAUSE -> LifecycleMapping.NotHers(
                "the host exposes no pause verb for a device — interrupt is a different act and is not substituted under pause's name"
            )
            LifecycleIntent.RESUME -> LifecycleMapping.NotHers(
                "the host exposes no resume verb for a device — a new message starts a new thread, and is named START when she does it"
            )
        }

    sealed class LifecycleOutcome {
        data class Landed(val lands: String, val status: Int) : LifecycleOutcome()
        data class Refused(val why: String) : LifecycleOutcome()
    }

    /** Run one lifecycle intent through the gate and the
     *  mapping. A START carries its opening message; every
     *  other intent's body is empty. */
    fun runLifecycle(
        link: MausLinkPort,
        intent: LifecycleIntent,
        botId: String,
        queueId: String? = null,
        startMessage: String? = null
    ): LifecycleOutcome {
        gateRefusal(link)?.let { return LifecycleOutcome.Refused(it) }
        return when (val m = lifecycleMapping(intent, botId, queueId)) {
            is LifecycleMapping.NotHers -> {
                journal("Maus lifecycle $intent on bot $botId refused: ${m.why}", "refused")
                LifecycleOutcome.Refused(m.why)
            }
            is LifecycleMapping.Call -> {
                val body = if (intent == LifecycleIntent.START) {
                    JSONObject().put("text", startMessage ?: "")
                } else null
                when (val r = link.companionCall(m.method, m.path, body)) {
                    is CallResult.Unreachable ->
                        LifecycleOutcome.Refused("the host was unreachable: ${r.why}")
                    is CallResult.Answered ->
                        if (r.status in 200..299) {
                            journal("Maus lifecycle $intent on bot $botId — ${m.lands}", "done")
                            LifecycleOutcome.Landed(m.lands, r.status)
                        } else {
                            LifecycleOutcome.Refused("the host refused $intent on bot $botId (HTTP ${r.status})")
                        }
                }
            }
        }
    }

    // ================= §STOP — supremacy over a deployed job =================

    data class StopOutcome(
        val botId: String,
        val fired: List<String>,
        val failed: List<String>
    ) {
        val allLanded: Boolean get() = failed.isEmpty()
    }

    /** STOP over a deployed bot's live job: the interrupt
     *  fires (when a thread is live) and every queued item is
     *  dropped. EVERY verb is attempted — a failed verb never
     *  blocks the rest of the stop, and every result is named
     *  in the outcome and the journal. STOP is not gated by
     *  the work-road switch: his stop outranks the road's own
     *  switches (it still needs the pairing to reach the host;
     *  unpaired, there is nothing of hers running there to
     *  stop, and the outcome says exactly that). */
    fun stopDeployed(link: MausLinkPort, botId: String, threadLive: Boolean, queuedIds: List<String>): StopOutcome {
        val fired = mutableListOf<String>()
        val failed = mutableListOf<String>()
        if (!link.isPaired()) {
            val outcome = StopOutcome(botId, fired, listOf("unpaired — no crossing of hers stands on the host to stop"))
            journal("STOP for Maus bot $botId: ${outcome.failed[0]}", "done")
            return outcome
        }
        if (threadLive) {
            when (val m = lifecycleMapping(LifecycleIntent.INTERRUPT, botId, null)) {
                is LifecycleMapping.Call ->
                    when (val r = link.companionCall(m.method, m.path, null)) {
                        is CallResult.Answered ->
                            if (r.status in 200..299) fired += "interrupt"
                            else failed += "interrupt (HTTP ${r.status})"
                        is CallResult.Unreachable -> failed += "interrupt (unreachable: ${r.why})"
                    }
                is LifecycleMapping.NotHers -> failed += "interrupt (no verb)"
            }
        }
        for (qid in queuedIds) {
            when (val m = lifecycleMapping(LifecycleIntent.DROP_QUEUED, botId, qid)) {
                is LifecycleMapping.Call ->
                    when (val r = link.companionCall(m.method, m.path, null)) {
                        is CallResult.Answered ->
                            if (r.status in 200..299) fired += "drop-queued $qid"
                            else failed += "drop-queued $qid (HTTP ${r.status})"
                        is CallResult.Unreachable -> failed += "drop-queued $qid (unreachable: ${r.why})"
                    }
                is LifecycleMapping.NotHers -> failed += "drop-queued $qid (${m.why})"
            }
        }
        journal(
            "STOP for Maus bot $botId — fired: ${if (fired.isEmpty()) "nothing stood to fire" else fired.joinToString(", ")}" +
                if (failed.isEmpty()) "" else "; failed: ${failed.joinToString(", ")}",
            if (failed.isEmpty()) "done" else "failed"
        )
        return StopOutcome(botId, fired, failed)
    }

    /** The deployed-bot roster this road keeps for itself:
     *  botId → the deploy receipt's plain facts, filed in the
     *  same vault slot family (slot [VAULT_SLOT_BOTKEYS] is
     *  keys only; deployments ride [VAULT_SLOT_DEPLOYS]). */
    const val VAULT_SLOT_DEPLOYS: String = "maus-deploys"

    fun deployRecordJson(r: DeployReceipt, deployedAtMs: Long): JSONObject {
        val o = JSONObject()
        o.put("botId", r.botId)
        o.put("name", r.botName)
        o.put("sentFields", JSONArray(r.sentFields))
        o.put("hostAppOnly", JSONArray(r.hostAppOnly.map { it.field }))
        o.put("deployedAt", deployedAtMs)
        return o
    }

    /** File a receipt so STOP and the room can name what she
     *  has standing on the host. Called by the deploying turn
     *  after [deploy] returns a receipt — a failed deploy
     *  files nothing. */
    fun fileDeployReceipt(r: DeployReceipt, nowMs: Long): Boolean {
        val slot = parseKeySlot(vaultPort.read(VAULT_SLOT_DEPLOYS))
        slot.put(r.botId, deployRecordJson(r, nowMs))
        return vaultPort.write(VAULT_SLOT_DEPLOYS, slot.toString())
    }
}
