package com.nova.agent

import com.sun.net.httpserver.HttpServer
import java.io.File
import java.net.InetSocketAddress
import kotlin.system.exitProcess
import org.json.JSONArray
import org.json.JSONObject

/**
 * vc225 (build 34) — LEG 7 CALL RECORDS BOTH WAYS fixture
 * (owner's word 2026-12-03 08:58 EST: "Call it's the
 * same way but I want both audio recordings and chat
 * messages").
 *
 * Proves, against a loopback call-runtime server:
 *  - one handled call produces ONE record carrying BOTH
 *    the audio recording AND the matching full transcript
 *    as chat messages;
 *  - the transcript reads as chat lines, in order, in
 *    full (caller + Nova);
 *  - a redelivered webhook (same sid) never duplicates
 *    the record;
 *  - deleting the call deletes BOTH — the row and the
 *    recording — together;
 *  - a server-side delete failure KEEPS the row and
 *    reports it (never a silent orphan);
 *  - the audio fetches ONLY through the server's
 *    recording proxy, on a scoped token — never a Twilio
 *    URL, never the admin token;
 *  - an expired scoped token is never sent.
 *
 * Usage: CallBothWaysFixture <tempdir> <laneRoot>
 */
object CallBothWaysFixture {
    private var checks = 0
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) println("PASS $name") else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0])
        val lane = File(args[1])
        NovaStore.init(File(tmp, "store"))

        // ---------- one record, both artifacts ----------
        val transcript = JSONArray()
            .put(JSONObject().put("kind", "caller").put("text", "Hi, it's Maya — can you tell Airon I'll be late?").put("ts", 1000L))
            .put(JSONObject().put("kind", "nova").put("text", "Message saved for the owner. Thank you.").put("ts", 1001L))
        val rec = NovaCallRecords.saveRecord(
            sid = "CA111",
            caller = "Maya",
            number = "+15551234567",
            transcript = transcript,
            recordingUrl = "https://api.twilio.com/recordings/RE111",
            recordingSid = "RE111",
            summary = "Maya says she will be late.",
            serverId = 7L,
            createdMs = 1000L
        )
        check("calls.saved", rec != null)
        val found = NovaCallRecords.recordForSid("CA111")
        check("calls.one-record", found != null && found.optString("id") == rec?.optString("id"))
        check("calls.has-recording", found?.optString("recording_sid") == "RE111" && found?.optString("recording_url")?.isNotEmpty() == true)
        check("calls.has-transcript", (found?.optJSONArray("transcript")?.length() ?: 0) == 2)
        val lines = NovaCallRecords.transcriptLines(found!!)
        check(
            "calls.transcript-lines",
            lines.size == 2 &&
                lines[0] == "Caller: Hi, it's Maya — can you tell Airon I'll be late?" &&
                lines[1] == "Nova: Message saved for the owner. Thank you."
        )
        check("calls.summary-kept", found.optString("summary") == "Maya says she will be late.")
        // A redelivered webhook never duplicates the record.
        val again = NovaCallRecords.saveRecord(
            sid = "CA111", caller = "Maya", number = "+15551234567",
            transcript = transcript, recordingUrl = "https://api.twilio.com/recordings/RE111",
            recordingSid = "RE111", summary = "Maya says she will be late.", serverId = 7L, createdMs = 1000L
        )
        check("calls.no-dup-sid", again?.optString("id") == rec?.optString("id"))
        check("calls.list-one", NovaCallRecords.listRecords().size == 1)
        // Transcript built from a server record.
        val serverRec = JSONObject()
            .put("message", "Hi, it's Maya.")
            .put("summary", "Maya called.")
            .put("created", 2000L)
        val built = NovaCallRecords.transcriptFromServerRecord(serverRec)
        check("calls.transcript-from-server", built.length() == 2 && built.optJSONObject(0)?.optString("kind") == "caller")

        // ---------- scoped-token expiry ----------
        val expired = NovaCallSession.ScopedToken("t", "calls:read", System.currentTimeMillis() - 1000)
        check("calls.token-expired", NovaCallSession.isExpired(expired))
        val fresh = NovaCallSession.ScopedToken("t", "calls:read", System.currentTimeMillis() + 600_000)
        check("calls.token-fresh", !NovaCallSession.isExpired(fresh))

        // ---------- delete, both ways, against loopback ----------
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        var deleteMode = 200
        server.createContext("/messages/7/recording") { ex ->
            val auth = ex.requestHeaders.getFirst("Authorization") ?: ""
            if (auth != "Bearer scoped-test-token") {
                ex.sendResponseHeaders(401, -1)
                ex.close()
                return@createContext
            }
            val bytes = "fake-audio-bytes".toByteArray(Charsets.UTF_8)
            ex.responseHeaders.set("Content-Type", "audio/mpeg")
            ex.sendResponseHeaders(200, bytes.size.toLong())
            ex.responseBody.use { it.write(bytes) }
            ex.close()
        }
        server.createContext("/messages/7") { ex ->
            val auth = ex.requestHeaders.getFirst("Authorization") ?: ""
            if (auth != "Bearer scoped-test-token") {
                ex.sendResponseHeaders(401, -1)
                ex.close()
                return@createContext
            }
            ex.sendResponseHeaders(deleteMode, -1)
            ex.close()
        }
        server.start()
        try {
            val base = "http://127.0.0.1:" + server.address.port
            // The audio fetches through the proxy, on the
            // scoped token — never the Twilio URL.
            val bytes = NovaCallRecords.fetchRecordingBytes(base, found, "scoped-test-token")
            check("calls.proxy-audio", bytes != null && String(bytes!!, Charsets.UTF_8) == "fake-audio-bytes")
            val noToken = NovaCallRecords.fetchRecordingBytes(base, found, "")
            check("calls.proxy-needs-token", noToken == null)
            // Server delete fails (500): the row is KEPT.
            deleteMode = 500
            val kept = NovaCallRecords.deleteRecord(base, rec!!.optString("id"), "scoped-test-token")
            check("calls.delete-failure-keeps-row", !kept.rowDeleted && !kept.recordingDeleted)
            check("calls.delete-failure-named", (kept.error ?: "").contains("500"))
            check("calls.row-still-there", NovaCallRecords.recordForSid("CA111") != null)
            // Server delete succeeds: BOTH go together.
            deleteMode = 200
            val deleted = NovaCallRecords.deleteRecord(base, rec.optString("id"), "scoped-test-token")
            check("calls.delete-both", deleted.rowDeleted && deleted.recordingDeleted)
            check("calls.row-gone", NovaCallRecords.recordForSid("CA111") == null)
            check("calls.list-empty", NovaCallRecords.listRecords().isEmpty())
            // Unknown record: refused, nothing touched.
            val ghost = NovaCallRecords.deleteRecord(base, "no-such-id", "scoped-test-token")
            check("calls.delete-unknown-refused", !ghost.rowDeleted)
        } finally {
            server.stop(0)
        }

        // ---------- source shape: no admin token, no Twilio URL ----------
        val srcDir = File(lane, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        val recSrc = src("NovaCallRecords.kt")
        check("calls.src-no-admin-token", !recSrc.contains("ADMIN_TOKEN"))
        check("calls.src-proxy-only", recSrc.contains("/recording") && !recSrc.contains("api.twilio.com"))
        check("calls.src-callback-approval", recSrc.contains("NovaGate.awaitApproval"))
        check("calls.src-scoped-token", recSrc.contains("calls:delete") && recSrc.contains("calls:read") || recSrc.contains("CALLS_READ_SCOPE"))
        val sessSrc = src("NovaCallSession.kt")
        check("calls.src-keystore-backed", sessSrc.contains("NovaKeyVault"))

        println("CallBothWaysFixture: $checks checks, $failures failures")
        if (failures > 0) exitProcess(1)
    }
}
