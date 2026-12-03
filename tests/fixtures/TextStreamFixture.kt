package com.nova.agent

import com.sun.net.httpserver.HttpServer
import java.io.File
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicInteger
import kotlin.random.Random
import kotlin.system.exitProcess
import org.json.JSONArray
import org.json.JSONObject

/**
 * vc225 (build 34) — LEG 1 TEXT STREAMING fixture.
 *
 * Proves, against a loopback HTTP server that speaks the
 * bundle's SSE contract (POST /v1/chat, GET
 * /v1/events?after=):
 *  - deltas accumulate into ONE message, in order;
 *  - a duplicate event (same event_id) never lands twice;
 *  - a mid-stream drop reconnects via /v1/events and
 *    resumes WITHOUT duplicated messages;
 *  - malformed SSE lines are skipped, never fatal;
 *  - backoff is bounded exponential + jitter;
 *  - no backend configured refuses cleanly (no network,
 *    no fake stream);
 *  - the landing funnel holds one message per stream.
 *
 * Usage: TextStreamFixture <tempdir> <laneRoot>
 */
object TextStreamFixture {
    private var checks = 0
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) println("PASS $name") else {
            failures++
            println("FAIL $name")
        }
    }

    private fun event(id: String, seq: Long, type: String, delta: String): JSONObject =
        JSONObject()
            .put("event_id", id)
            .put("sequence", seq)
            .put("conversation_id", "c1")
            .put("type", type)
            .put("payload", JSONObject().put("delta", delta))

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0])
        val lane = File(args[1])

        // ---------- pure seams ----------
        check("stream.backoff-attempt-0", NovaLiveStream.backoffMs(0, Random(1)) in 500L..625L)
        check("stream.backoff-attempt-1", NovaLiveStream.backoffMs(1, Random(1)) in 1000L..1250L)
        check("stream.backoff-attempt-5", NovaLiveStream.backoffMs(5, Random(1)) in 16000L..20000L)
        check("stream.backoff-capped", NovaLiveStream.backoffMs(20, Random(1)) in 30000L..37500L)
        check("stream.backoff-negative", NovaLiveStream.backoffMs(-1, Random(1)) == 0L)
        check("stream.parse-blank", NovaLiveStream.parseSseLine("") == null)
        check("stream.parse-comment", NovaLiveStream.parseSseLine(": heartbeat") == null)
        check("stream.parse-done", NovaLiveStream.parseSseLine("data: [DONE]") == null)
        check("stream.parse-malformed", NovaLiveStream.parseSseLine("data: {not json") == null)
        check("stream.parse-nondata", NovaLiveStream.parseSseLine("event: message") == null)
        val parsed = NovaLiveStream.parseSseLine("data: " + event("e1", 1, "response.delta", "hi").toString())
        check("stream.parse-ok", parsed != null && parsed.optString("event_id") == "e1")
        check("stream.parse-event-no-type", NovaLiveStream.parseEvent(JSONObject().put("event_id", "x")) == null)
        check(
            "stream.parse-event-ok",
            NovaLiveStream.parseEvent(event("e9", 9, "tool.started", ""))?.type == "tool.started"
        )

        // Accumulator: duplicates dropped, order kept.
        val acc = NovaLiveStream.Accumulator()
        check("stream.acc-first", acc.accept(NovaLiveStream.parseEvent(event("a", 1, "response.delta", "Hello "))!!))
        check("stream.acc-dup", !acc.accept(NovaLiveStream.parseEvent(event("a", 1, "response.delta", "Hello "))!!))
        check("stream.acc-second", acc.accept(NovaLiveStream.parseEvent(event("b", 2, "response.delta", "world"))!!))
        check("stream.acc-tool-no-text", acc.accept(NovaLiveStream.parseEvent(event("c", 3, "tool.started", ""))!!))
        check("stream.acc-text", acc.text() == "Hello world")
        check("stream.acc-dups", acc.duplicatesDropped == 1)
        check("stream.acc-seq", acc.lastSequence == 3L)

        // ---------- refusals (no network) ----------
        val refused = NovaLiveStream.streamChat(
            NovaLiveStream.StreamConfig(backendUrl = "", deviceToken = "t", conversationId = "c1"),
            "hi", {}, {}
        )
        check("stream.refuse-no-backend", !refused.complete && refused.error != null && refused.error.contains("not configured"))
        val refusedToken = NovaLiveStream.streamChat(
            NovaLiveStream.StreamConfig(backendUrl = "http://127.0.0.1:9", deviceToken = "", conversationId = "c1"),
            "hi", {}, {}
        )
        check("stream.refuse-no-token", !refusedToken.complete && refusedToken.error != null)

        // ---------- loopback server: drop + resume, no dup ----------
        val chatCalls = AtomicInteger(0)
        val resumeCalls = AtomicInteger(0)
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/v1/chat") { ex ->
            chatCalls.incrementAndGet()
            ex.responseHeaders.set("Content-Type", "text/event-stream")
            ex.sendResponseHeaders(200, 0)
            val out = ex.responseBody
            // A garbage line, then e1 + e2, then e2 AGAIN
            // (duplicate), then the connection DROPS.
            out.write(": heartbeat\n\n".toByteArray(Charsets.UTF_8))
            out.write("this is not sse\n\n".toByteArray(Charsets.UTF_8))
            out.write(("data: " + event("e1", 1, "response.delta", "Hello ").toString() + "\n\n").toByteArray(Charsets.UTF_8))
            out.write(("data: " + event("e2", 2, "response.delta", "brave ").toString() + "\n\n").toByteArray(Charsets.UTF_8))
            out.write(("data: " + event("e2", 2, "response.delta", "brave ").toString() + "\n\n").toByteArray(Charsets.UTF_8))
            out.flush()
            out.close()
            ex.close()
        }
        server.createContext("/v1/events") { ex ->
            resumeCalls.incrementAndGet()
            val query = ex.requestURI.query ?: ""
            ex.responseHeaders.set("Content-Type", "text/event-stream")
            ex.sendResponseHeaders(200, 0)
            val out = ex.responseBody
            // Resume after sequence 2: e3 only (e2 is NOT
            // re-sent — and even if it were, dedupe holds).
            val after = Regex("after=(\\d+)").find(query)?.groupValues?.get(1)?.toLongOrNull() ?: -1L
            if (after < 3) {
                out.write(("data: " + event("e3", 3, "response.delta", "new world").toString() + "\n\n").toByteArray(Charsets.UTF_8))
            }
            out.write("data: [DONE]\n\n".toByteArray(Charsets.UTF_8))
            out.flush()
            out.close()
            ex.close()
        }
        server.start()
        try {
            val port = server.address.port
            val base = "http://127.0.0.1:$port"
            val seen = ArrayList<String>()
            val result = NovaLiveStream.streamChat(
                NovaLiveStream.StreamConfig(backendUrl = base, deviceToken = "test-token", conversationId = "c1"),
                "Say hello",
                onDelta = { seen.add(it) },
                onEvent = {}
            )
            check("stream.loopback-complete", result.complete)
            check("stream.loopback-text", result.text == "Hello brave new world")
            check("stream.loopback-no-dup", result.duplicatesDropped == 1)
            check("stream.loopback-reconnected", result.reconnects == 1)
            check("stream.loopback-chat-once", chatCalls.get() == 1)
            check("stream.loopback-resume-once", resumeCalls.get() == 1)
            check("stream.loopback-events", result.eventsSeen == 4)
            check("stream.loopback-deltas-ordered", seen.isNotEmpty() && seen.last() == "Hello brave new world")
        } finally {
            server.stop(0)
        }

        // ---------- landing: one message per stream ----------
        NovaStore.init(File(tmp, "store"))
        val chatId = NovaChat.activeChat().optString("id", "")
        var msg: JSONObject? = null
        msg = NovaLiveStream.landStreamedText(chatId, null, "Hello ")
        msg = NovaLiveStream.landStreamedText(chatId, msg, "Hello brave ")
        msg = NovaLiveStream.landStreamedText(chatId, msg, "Hello brave new world")
        val msgs = NovaChat.activeChat().optJSONArray("messages") ?: JSONArray()
        var landed = 0
        var landedText = ""
        for (i in 0 until msgs.length()) {
            val m = msgs.optJSONObject(i) ?: continue
            if (m.optString("id", "") == msg?.optString("id", "")) {
                landed++
                landedText = m.optString("text", "")
            }
        }
        check("stream.land-one-message", landed == 1)
        check("stream.land-full-text", landedText == "Hello brave new world")
        check("stream.land-marked", msg?.optString("stream", "") == "live")

        // ---------- source shape: the legs ride the bundle ----------
        val srcDir = File(lane, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        val streamSrc = src("NovaLiveStream.kt")
        check("stream.src-dedupe-by-id", streamSrc.contains("event_id") && streamSrc.contains("duplicatesDropped"))
        check("stream.src-resume-road", streamSrc.contains("/v1/events?after="))
        check("stream.src-no-baked-key", !streamSrc.contains("NovaBakedKeys"))
        check("stream.src-lands-one", streamSrc.contains("landStreamedText"))

        println("TextStreamFixture: $checks checks, $failures failures")
        if (failures > 0) exitProcess(1)
    }
}
