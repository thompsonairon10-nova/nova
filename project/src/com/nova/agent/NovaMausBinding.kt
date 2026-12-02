package com.nova.agent

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * NovaMausBinding — the build-28 COMBINE WIRING for the
 * Maus work road (Maus Build B, lane vc220, combine flags
 * C1/C2/C4/C6).
 *
 * Build B's core (NovaMausWork) is pure over two ports;
 * Build A's link (NovaMausLink) is the machinery. This
 * file is the join, and the only new production file the
 * combine adds:
 *
 *  C1 — [LinkPortBinding]: NovaMausWork.MausLinkPort over
 *       NovaMausLink. The device token never leaves this
 *       binding's companionCall; it rides the vault token
 *       over Build A's own production transport.
 *  C2 — [HttpBinding]: NovaMausWork.MausHttpPort — raw
 *       POST for the Bot API hooks base, in the same HTTP
 *       discipline as Build A's transport (no Origin
 *       header, plain timeouts, whole body read). The
 *       bearer is the per-bot key, supplied per call.
 *  C4 — [RoomSink]: NovaMausRoomWork.RoomWorkSink over
 *       NovaGroupChat — a work-road outcome line posts as
 *       speaker "nova", her report of her own act; the
 *       sink has no other seat, by the room's construction.
 *  C6 — the callers: [deployBot] is the deploying turn's
 *       road to NovaMausWork.deploy (the deployment
 *       engine targeting Maus), and [lifecycle], [stopBot]
 *       and [botApiMessage] ride the same bound ports.
 *       Every entry composes its outcome through
 *       NovaMausRoomWork and posts it to the room — the
 *       room hears the work road's acts from her, and a
 *       "maus" line still only ever arrives from the host.
 *
 * C5 needed no join: Build A's companion message body and
 * Build B's lifecycle START body both carry {"text": …}
 * (NovaMausLink.messageBody / NovaMausWork.runLifecycle) —
 * verified at the combine, recorded in the register.
 * C3 (the NovaVault KEY_SLOTS three-way join) and C7
 * (stamps) live in their own files.
 */
object NovaMausBinding {

    // ---------- C1: the link port over Build A ----------

    object LinkPortBinding : NovaMausWork.MausLinkPort {

        /** Build A's connection-honesty standard: paired
         *  AND the last live authed check verified — the
         *  link's own door state, read whole. */
        override fun isPaired(): Boolean =
            NovaMausLink.doorState() == "CONNECTED"

        /** The Settings › Link door's second switch,
         *  read off the live link root. */
        override fun workRoadOn(): Boolean =
            NovaMausLink.workOn(NovaMausLink.mausRoot())

        /** One authed companion call: the live endpoint,
         *  the vault's device token, Build A's production
         *  transport. No endpoint or no token is an honest
         *  Unreachable, never a faked answer. */
        override fun companionCall(method: String, path: String, body: JSONObject?): NovaMausWork.CallResult {
            val root = NovaMausLink.mausRoot()
            val ep = NovaMausLink.liveEndpoint(root)
                ?: return NovaMausWork.CallResult.Unreachable(
                    "no direct road to the computer stands (the link names only the relay, which this build does not speak)"
                )
            val token = NovaMausLink.deviceToken()
            if (token.isEmpty()) {
                return NovaMausWork.CallResult.Unreachable("the vault holds no device token")
            }
            return try {
                val reply = NovaMausLink.HttpMausTransport().request(
                    method, ep.baseUrl, path, token, body?.toString()
                )
                NovaMausWork.CallResult.Answered(reply.code, reply.body)
            } catch (e: Exception) {
                NovaMausWork.CallResult.Unreachable(e.message ?: "no answer")
            }
        }

        /** The host's hooks base, as learned at pairing.
         *  Build A's pairing record carries no separate
         *  hooks base today, so this reads the root's
         *  hooksBase when one stands and is honestly null
         *  until then — the Bot API door refuses by name
         *  rather than guessing an address. */
        override fun hooksBase(): String? =
            NovaMausLink.mausRoot().optString("hooksBase", "").ifEmpty { null }
    }

    // ---------- C2: raw HTTP for the Bot API door ----------

    object HttpBinding : NovaMausWork.MausHttpPort {
        override fun post(url: String, bearer: String?, body: JSONObject): NovaMausWork.CallResult {
            val conn = URL(url).openConnection() as HttpURLConnection
            try {
                conn.requestMethod = "POST"
                conn.connectTimeout = 15_000
                conn.readTimeout = 30_000
                if (!bearer.isNullOrEmpty()) conn.setRequestProperty("Authorization", "Bearer $bearer")
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val text = stream?.bufferedReader(Charsets.UTF_8)?.readText() ?: ""
                return NovaMausWork.CallResult.Answered(code, text)
            } catch (e: Exception) {
                return NovaMausWork.CallResult.Unreachable(e.message ?: "no answer")
            } finally {
                conn.disconnect()
            }
        }
    }

    // ---------- C4: the room sink ----------

    /** Her line, posted as speaker "nova" in the group
     *  room — the only seat this sink can post under. The
     *  store dir is the live store's own folder (the same
     *  derivation the seat's shell uses). */
    object RoomSink : NovaMausRoomWork.RoomWorkSink {
        override fun postNovaLine(text: String) {
            val dir = NovaStore.currentFile()?.parentFile ?: return
            NovaGroupChat.append(dir, NovaGroupChat.SPEAKER_NOVA, text, System.currentTimeMillis())
        }
    }

    // ---------- C6 + the work-road callers ----------

    /** The deploying turn's road to Maus: deploy one
     *  creative-engine design to the host over the bound
     *  ports, and let the room hear the receipt (or the
     *  failure, with its reason) in her words. */
    fun deployBot(
        design: NovaEngineBrains.BotDesign,
        model: String?,
        sink: NovaMausRoomWork.RoomWorkSink = RoomSink
    ): NovaMausWork.DeployOutcome {
        val outcome = NovaMausWork.deploy(LinkPortBinding, design, model)
        when (outcome) {
            is NovaMausWork.DeployOutcome.Deployed ->
                sink.postNovaLine(NovaMausRoomWork.deployReceiptLine(outcome.receipt))
            is NovaMausWork.DeployOutcome.Failed ->
                sink.postNovaLine(NovaMausRoomWork.deployFailureLine(design.name, outcome.why))
        }
        return outcome
    }

    /** One lifecycle intent over a deployed bot, reported
     *  to the room — landed, or its honest refusal. */
    fun lifecycle(
        intent: NovaMausWork.LifecycleIntent,
        botId: String,
        botName: String,
        queueId: String? = null,
        startMessage: String? = null,
        sink: NovaMausRoomWork.RoomWorkSink = RoomSink
    ): NovaMausWork.LifecycleOutcome {
        val outcome = NovaMausWork.runLifecycle(LinkPortBinding, intent, botId, queueId, startMessage)
        sink.postNovaLine(NovaMausRoomWork.lifecycleLine(intent, botName, outcome))
        return outcome
    }

    /** STOP over a deployed bot's live job — not gated by
     *  the work-road switch (NovaMausWork.stopDeployed's
     *  own discipline), reported to the room with every
     *  fired and failed verb named. */
    fun stopBot(
        botId: String,
        botName: String,
        threadLive: Boolean,
        queuedIds: List<String>,
        sink: NovaMausRoomWork.RoomWorkSink = RoomSink
    ): NovaMausWork.StopOutcome {
        val outcome = NovaMausWork.stopDeployed(LinkPortBinding, botId, threadLive, queuedIds)
        sink.postNovaLine(NovaMausRoomWork.stopLine(botName, outcome))
        return outcome
    }

    /** One message through a deployed bot's own Bot API
     *  door (confined key, from the vault record), reported
     *  to the room. */
    fun botApiMessage(
        botId: String,
        botName: String,
        message: String,
        sink: NovaMausRoomWork.RoomWorkSink = RoomSink
    ): NovaMausWork.ThreadOutcome {
        val outcome = NovaMausWork.botApiMessage(LinkPortBinding, HttpBinding, botId, message)
        sink.postNovaLine(NovaMausRoomWork.threadLine(botName, outcome))
        return outcome
    }
}
