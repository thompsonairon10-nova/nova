package com.nova.agent

import com.sun.net.httpserver.HttpServer
import java.io.File
import java.net.InetSocketAddress
import kotlin.system.exitProcess
import org.json.JSONObject

/**
 * vc225 (build 34) — LEG 2 WEBRTC VOICE fixture.
 *
 * Proves the live-voice contract's state machine + session
 * flow against the loopback engine (the real engine seam —
 * states, barge-in, mute, hang-up, transcript delivery all
 * run exactly as against a native engine):
 *  - the transition table refuses illegal moves;
 *  - start → CONNECTING → LISTENING; Nova speaking →
 *    RESPONDING → LISTENING on the final line;
 *  - barge-in stops real playback (the stopper probe
 *    fires), cancels the response, truncates unplayed
 *    audio, and moves to INTERRUPTED;
 *  - mute toggles the owner's microphone on the engine;
 *  - hang-up (stop) releases the mic + closes the peer
 *    connection and returns to IDLE;
 *  - a second start never stacks on a running session;
 *  - an expired session credential is refused;
 *  - the session fetch + SDP exchange run against a
 *    loopback backend (real HTTP, real parsing).
 *
 * Usage: LiveVoiceFixture <tempdir> <laneRoot>
 */
object LiveVoiceFixture {
    private var checks = 0
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) println("PASS $name") else {
            failures++
            println("FAIL $name")
        }
    }

    private class Rec : NovaRealtimeClient.Listener {
        val states = ArrayList<String>()
        val lines = ArrayList<Triple<String, String, Boolean>>()
        val errors = ArrayList<String>()
        override fun onState(state: NovaRealtimeClient.State, reason: String) {
            states.add(state.name)
        }

        override fun onTranscript(role: String, text: String, isFinal: Boolean) {
            lines.add(Triple(role, text, isFinal))
        }

        override fun onError(message: String) {
            errors.add(message)
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val lane = File(args[1])
        val rec = Rec()
        NovaRealtimeClient.listener = rec

        // ---------- transition table ----------
        check("voice.illegal-idle-responding", !NovaRealtimeClient.transition(NovaRealtimeClient.State.RESPONDING, "test"))
        check("voice.stays-idle", NovaRealtimeClient.state == NovaRealtimeClient.State.IDLE)
        check("voice.illegal-reported", rec.errors.isNotEmpty())

        // ---------- expiry ----------
        val expired = NovaRealtimeClient.SessionCredential("t", "http://x", System.currentTimeMillis() - 1000, "m")
        check("voice.expired-refused", NovaRealtimeClient.isExpired(expired))
        val fresh = NovaRealtimeClient.SessionCredential("t", "http://x", System.currentTimeMillis() + 600_000, "m")
        check("voice.fresh-ok", !NovaRealtimeClient.isExpired(fresh))

        // ---------- refusals ----------
        val noBackend = NovaRealtimeClient.start(
            NovaRealtimeClient.LiveConfig(backendUrl = "", deviceToken = "t", conversationId = "c1"),
            NovaRealtimeClient.LoopbackEngine()
        )
        check("voice.refuse-no-backend", !noBackend && NovaRealtimeClient.state == NovaRealtimeClient.State.ERROR)
        NovaRealtimeClient.stop()
        check("voice.stop-resets", NovaRealtimeClient.state == NovaRealtimeClient.State.IDLE)

        // ---------- loopback session ----------
        var stopperFired = false
        NovaVoice.stopper = { stopperFired = true; true }
        val engine = NovaRealtimeClient.startLoopback("c1")
        check("voice.loopback-started", engine != null)
        check("voice.loopback-listening", NovaRealtimeClient.state == NovaRealtimeClient.State.LISTENING)
        check("voice.loopback-offer", engine?.offer == "v=0\r\nloopback-offer")
        check("voice.loopback-answer", engine?.answer == "v=0\r\nloopback-answer")
        check("voice.loopback-mic-on", engine?.micEnabled == true)

        // A second start never stacks.
        val second = NovaRealtimeClient.startLoopback("c1")
        check("voice.second-start-refused", second == null)
        check("voice.still-listening", NovaRealtimeClient.state == NovaRealtimeClient.State.LISTENING)

        // Nova speaks: LISTENING -> RESPONDING -> LISTENING.
        engine?.deliverNovaTranscript("Hello, I am Nova.", false)
        check("voice.responding", NovaRealtimeClient.state == NovaRealtimeClient.State.RESPONDING)
        engine?.deliverNovaTranscript("Hello, I am Nova.", true)
        check("voice.back-listening", NovaRealtimeClient.state == NovaRealtimeClient.State.LISTENING)
        check(
            "voice.nova-line-delivered",
            rec.lines.any { it.first == "nova" && it.second == "Hello, I am Nova." && it.third }
        )

        // Owner speaks.
        engine?.deliverOwnerTranscript("What time is it?", true)
        check(
            "voice.owner-line-delivered",
            rec.lines.any { it.first == "user" && it.second == "What time is it?" && it.third }
        )

        // Barge-in mid-response: stops playback, truncates,
        // moves to INTERRUPTED, never cancels a job (no job
        // machinery is touched — the client owns no jobs).
        engine?.deliverNovaTranscript("The time is", false)
        check("voice.responding-again", NovaRealtimeClient.state == NovaRealtimeClient.State.RESPONDING)
        stopperFired = false
        engine?.deliverInterruption()
        check("voice.bargein-stops-playback", stopperFired)
        check("voice.bargein-truncates", engine?.truncated == true)
        check("voice.bargein-interrupted", NovaRealtimeClient.state == NovaRealtimeClient.State.INTERRUPTED)
        check("voice.bargein-cancel-sent", engine?.dataChannelSent?.any { it.contains("response.cancel") } == true)

        // Drop + recover.
        NovaRealtimeClient.noteDrop()
        check("voice.drop-reconnecting", NovaRealtimeClient.state == NovaRealtimeClient.State.RECONNECTING)
        NovaRealtimeClient.noteRecovered()
        check("voice.recovered-listening", NovaRealtimeClient.state == NovaRealtimeClient.State.LISTENING)

        // Mute toggles the owner's microphone on the engine.
        check("voice.mute-on", NovaRealtimeClient.setMuted(true) && engine?.micEnabled == false)
        check("voice.muted-flag", NovaRealtimeClient.muted)
        check("voice.mute-off", NovaRealtimeClient.setMuted(false) && engine?.micEnabled == true)

        // Hang-up releases the mic + the peer connection.
        NovaRealtimeClient.stop()
        check("voice.hangup-idle", NovaRealtimeClient.state == NovaRealtimeClient.State.IDLE)
        check("voice.hangup-engine-closed", engine?.closed == true)
        check("voice.hangup-mic-off", engine?.micEnabled == false)
        check("voice.hangup-unmuted", !NovaRealtimeClient.muted)
        check("voice.mute-no-session", !NovaRealtimeClient.setMuted(true))
        NovaVoice.stopper = null

        // ---------- session fetch + SDP exchange (loopback) ----------
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/v1/session") { ex ->
            val body = JSONObject()
                .put("token", "sess-123")
                .put("session_url", "http://127.0.0.1:" + server.address.port + "/realtime")
                .put("expires_at", System.currentTimeMillis() + 600_000)
                .put("model", "meta/muse-ember")
            val bytes = body.toString().toByteArray(Charsets.UTF_8)
            ex.sendResponseHeaders(200, bytes.size.toLong())
            ex.responseBody.use { it.write(bytes) }
            ex.close()
        }
        server.createContext("/realtime") { ex ->
            val offer = ex.requestBody.bufferedReader().use { it.readText() }
            val answer = "v=0\r\nanswer-for:" + offer.length
            val bytes = answer.toByteArray(Charsets.UTF_8)
            ex.sendResponseHeaders(200, bytes.size.toLong())
            ex.responseBody.use { it.write(bytes) }
            ex.close()
        }
        server.start()
        try {
            val base = "http://127.0.0.1:" + server.address.port
            val cred = NovaRealtimeClient.fetchSession(base, "device-token", "meta/muse-ember")
            check("voice.fetch-cred", cred != null && cred.token == "sess-123")
            check("voice.fetch-url", cred?.sessionUrl == "$base/realtime")
            check("voice.fetch-fresh", cred != null && !NovaRealtimeClient.isExpired(cred))
            val answer = NovaRealtimeClient.exchangeSdp("$base/realtime", "sess-123", "v=0\r\noffer")
            check("voice.sdp-answer", answer != null && answer.startsWith("v=0"))
            val noCred = NovaRealtimeClient.fetchSession("http://127.0.0.1:9", "t", "m")
            check("voice.fetch-refused", noCred == null)
        } finally {
            server.stop(0)
        }

        // ---------- source shape ----------
        val srcDir = File(lane, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        val clientSrc = src("NovaRealtimeClient.kt")
        check("voice.src-states", listOf("IDLE", "CONNECTING", "LISTENING", "RESPONDING", "INTERRUPTED", "RECONNECTING", "ERROR").all { clientSrc.contains(it) })
        check("voice.src-no-baked-key", !clientSrc.contains("NovaBakedKeys"))
        check("voice.src-bargein-stops", clientSrc.contains("NovaVoice.stopSpeaking()"))
        val serviceSrc = src("NovaLiveService.kt")
        check("voice.svc-mic-fgs", serviceSrc.contains("FOREGROUND_SERVICE_TYPE_MICROPHONE"))
        check("voice.svc-never-boot", !serviceSrc.contains("BOOT_COMPLETED"))
        check("voice.svc-stop-action", serviceSrc.contains("ACTION_STOP"))
        val manifest = File(lane, "project/AndroidManifest.xml").readText()
        check("voice.manifest-mic-perm", manifest.contains("FOREGROUND_SERVICE_MICROPHONE"))
        check("voice.manifest-service", manifest.contains("NovaLiveService") && manifest.contains("microphone"))

        println("LiveVoiceFixture: $checks checks, $failures failures")
        if (failures > 0) exitProcess(1)
    }
}
