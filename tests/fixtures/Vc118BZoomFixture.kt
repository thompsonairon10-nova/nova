package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * Vc118BZoomFixture — host proof for vc118-B Track C5 (the
 * Zoom connector; design INSPECTION-AND-DESIGN.md §5.5 +
 * track-e-roads.md §5): NovaSettingsZoom (the two-road door)
 * + NovaToolZoom (the operation-enum tool).
 *
 * OPERATION CENSUS, pinned here: 8 read / 5 write.
 * Reads — me, user, users, settings, meetings, meeting,
 * recordings, meeting_recordings. Track E §5.4's ninth
 * read, past_participants, is DROPPED to hold the census
 * at the chartered 8 (it was the table's family-attested
 * entry; the drop is named here and in the track report).
 * Writes — create_meeting, update_meeting, delete_meeting,
 * update_settings, delete_recording. The delete_recording
 * path (DELETE /meetings/{meetingId}/recordings/{recordingId})
 * was verified against Zoom's current granular-scopes
 * reference before shipping (its scope is
 * cloud_recording:delete:recording_file), so no write was
 * dropped.
 *
 * What is pinned here:
 *  - The wrapper codec round-trips: public mode (no cid/sec
 *    keys in the JSON at all), ownapp mode (both ride),
 *    the bare-TokenRecord reconciliation (what NovaOAuth
 *    stores reads back as mode public), and fail-closed
 *    decode (garbage / wrong version / unknown mode /
 *    ownapp missing a credential / a secret riding the
 *    public mode all read as NO record).
 *  - buildBasicAuth against the known vector, and the PKCE
 *    challenge against the RFC 7636 appendix vector.
 *  - The public exchange request shape: OAUTH_SPEC names
 *    Zoom's authorize/token URLs and the evidenced scope
 *    set; SOURCE pins that the door launches through
 *    NovaOAuth, that the spec region carries no
 *    client_secret, and (over NovaOAuth's own token-body
 *    builder, once the platform file is present) that the
 *    exchange body is built from client_id + code_verifier
 *    with no client_secret and no Authorization header in
 *    the builder. The refresh seam pins the same shape at
 *    runtime: public refresh = client_id + refresh_token,
 *    no secret, no header; ownapp refresh = Basic header.
 *  - parseVerifyResponse's truth table (email preferred,
 *    display name, first+last, id; non-2xx and identity-less
 *    2xx are not connected, with reasons).
 *  - The operation census in the code AND in both tool
 *    schemas (the OA enum is exactly the 13 names).
 *  - The NOT_CONFIGURED seam, pure: no public client +
 *    empty fields → the not-configured route and its exact
 *    wording; filled fields → Road B; a client → Road A.
 *  - Recordings discipline: the 30-day range rule edges,
 *    the empty-list paid-plan truth, download/play links in
 *    a formatted result, and Zoom's error wording.
 *  - Gate order, by source: the gated writes
 *    (create_meeting / delete_meeting / delete_recording)
 *    resolve the "messages" gate before their transport;
 *    the update writes carry no gate call.
 *  - Not-connected discipline at runtime: with a counting
 *    transport seam, every operation returns the platform
 *    refusal and NO HTTP happens.
 *  - Absences: no server-to-server grant string anywhere
 *    in either file; the forbidden author name nowhere in
 *    either file.
 *
 * NOT discharged here: the ONE live proof — a real
 * secret-less PKCE exchange against a staged Zoom public
 * client ID (no public client ID is staged in this build;
 * the debt stands open in the track report), and all
 * on-device proof (connect both roads, one read, one write
 * on the phone) — DEVICE PROOF PENDING.
 *
 * Usage: Vc118BZoomFixture <tempdir> <treeRoot>
 */
object Vc118BZoomFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    /** The source slice of one function: from its declaration
     *  to the next top-level member declaration. */
    private fun slice(src: String, decl: String): String {
        val start = src.indexOf(decl)
        if (start < 0) return ""
        val rest = src.substring(start + decl.length)
        val next = Regex("""\n    (private fun|fun|const val|val|data class|@Volatile) """).find(rest)
        return if (next != null) src.substring(start, start + decl.length + next.range.first) else src.substring(start)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        val tree = if (args.size > 1) File(args[1]) else File(".")
        val srcDir = File(tree, "project/src/com/nova/agent")
        val doorSrc = File(srcDir, "NovaSettingsZoom.kt").readText(Charsets.UTF_8)
        val toolSrc = File(srcDir, "NovaToolZoom.kt").readText(Charsets.UTF_8)

        // ---------- constants of record ----------
        check(
            "door: slot, keys, URLs and redirect are the values of record",
            NovaSettingsZoom.SLOT == "zoom" &&
                NovaSettingsZoom.KEY_VERIFIED == "zoomVerified" &&
                NovaSettingsZoom.KEY_IDENTITY == "zoomIdentity" &&
                NovaSettingsZoom.AUTHORIZE_URL == "https://zoom.us/oauth/authorize" &&
                NovaSettingsZoom.TOKEN_URL == "https://zoom.us/oauth/token" &&
                NovaSettingsZoom.REVOKE_URL == "https://zoom.us/oauth/revoke" &&
                NovaSettingsZoom.API_BASE == "https://api.zoom.us/v2" &&
                NovaSettingsZoom.REDIRECT_URI == "com.nova.agent:/oauth2redirect"
        )
        check(
            "scopes: the evidenced granular set (user, settings, meetings, recordings incl. single-file delete)",
            NovaSettingsZoom.SCOPES == listOf(
                "user:read:user", "user:read:list_users:admin", "user:read:settings", "user:update:settings",
                "meeting:read:list_meetings", "meeting:read:meeting", "meeting:write:meeting",
                "meeting:update:meeting", "meeting:delete:meeting",
                "cloud_recording:read:list_user_recordings", "cloud_recording:read:list_recording_files",
                "cloud_recording:delete:recording_file"
            )
        )

        // ---------- the wrapper codec ----------
        val tok = TokenRecord(at = "at-1", rt = "rt-1", exp = 1893456000000L, scp = "user:read:user", tt = "Bearer")
        val pubRec = NovaSettingsZoom.ZoomRecord(NovaSettingsZoom.MODE_PUBLIC, tok, "", "")
        val pubJson = NovaSettingsZoom.encodeSlot(pubRec)
        check(
            "codec: public round-trips, and its JSON carries NO cid/sec keys at all",
            NovaSettingsZoom.decodeSlot(pubJson) == pubRec &&
                !JSONObject(pubJson).has("cid") && !JSONObject(pubJson).has("sec") &&
                JSONObject(pubJson).optString("mode") == "public" && JSONObject(pubJson).optInt("v") == 1
        )
        val ownRec = NovaSettingsZoom.ZoomRecord(NovaSettingsZoom.MODE_OWNAPP, tok, "cid-9", "sec-9")
        check(
            "codec: ownapp round-trips with both credentials riding the wrapper",
            NovaSettingsZoom.decodeSlot(NovaSettingsZoom.encodeSlot(ownRec)) == ownRec
        )
        check(
            "codec: a public record HOLDING a secret still encodes without it (the road never carries one)",
            NovaSettingsZoom.decodeSlot(
                NovaSettingsZoom.encodeSlot(NovaSettingsZoom.ZoomRecord(NovaSettingsZoom.MODE_PUBLIC, tok, "cid-x", "sec-x"))
            ) == pubRec
        )
        val bare = NovaConnectorDoor.encodeRecord(tok)
        check(
            "codec: the bare TokenRecord NovaOAuth stores reconciles as mode public (and isBareRecord sees it)",
            NovaSettingsZoom.isBareRecord(bare) &&
                NovaSettingsZoom.decodeSlot(bare) == pubRec &&
                !NovaSettingsZoom.isBareRecord(pubJson)
        )
        check(
            "codec: decode fails closed — garbage, empty, wrong version, unknown mode",
            NovaSettingsZoom.decodeSlot("not json") == null &&
                NovaSettingsZoom.decodeSlot("") == null &&
                NovaSettingsZoom.decodeSlot(null) == null &&
                NovaSettingsZoom.decodeSlot("""{"v":2,"mode":"public","tok":{}}""") == null &&
                NovaSettingsZoom.decodeSlot("""{"v":1,"mode":"sideways","tok":{}}""") == null &&
                NovaSettingsZoom.decodeSlot("""{"v":1,"mode":"public"}""") == null
        )
        check(
            "codec: decode fails closed — ownapp missing a credential, a secret riding public mode",
            NovaSettingsZoom.decodeSlot(
                JSONObject(NovaSettingsZoom.encodeSlot(ownRec)).apply { remove("sec") }.toString()
            ) == null &&
                NovaSettingsZoom.decodeSlot(
                    JSONObject(pubJson).apply { put("sec", "smuggled") }.toString()
                ) == null
        )

        // ---------- Basic auth + PKCE vectors ----------
        check(
            "basic: the known vector base64(\"abc:def\") and a colon inside the secret survives",
            NovaSettingsZoom.buildBasicAuth("abc", "def") == "Basic YWJjOmRlZg==" &&
                NovaSettingsZoom.buildBasicAuth("id", "s:e") == "Basic aWQ6czpl"
        )
        check(
            "pkce: the RFC 7636 appendix-B S256 vector",
            NovaSettingsZoom.pkceChallenge("dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk") ==
                "E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM" &&
                NovaSettingsZoom.newCodeVerifier().length in 43..128
        )

        // ---------- the public exchange shape ----------
        check(
            "spec: OAUTH_SPEC names Zoom's URLs, the zoom connector and the evidenced scopes",
            NovaSettingsZoom.OAUTH_SPEC.authorizeUrl == "https://zoom.us/oauth/authorize" &&
                NovaSettingsZoom.OAUTH_SPEC.tokenUrl == "https://zoom.us/oauth/token" &&
                NovaSettingsZoom.OAUTH_SPEC.connectorId == "zoom" &&
                NovaSettingsZoom.OAUTH_SPEC.scopes == NovaSettingsZoom.SCOPES.joinToString(" ") &&
                NovaSettingsZoom.OAUTH_SPEC.redirectUri == NovaSettingsZoom.REDIRECT_URI
        )
        check(
            "spec: the door launches Road A through NovaOAuth, and the spec region carries no client_secret",
            doorSrc.contains("NovaOAuth.launch(act, OAUTH_SPEC)") &&
                !slice(doorSrc, "val OAUTH_SPEC").contains("client_secret") &&
                !doorSrc.contains("client_secret\" to") &&
                doorSrc.contains("NovaBakedClients.hasClient(SLOT)") &&
                doorSrc.contains("NovaBakedClients.clientIdFor(SLOT)")
        )
        val oauthFile = File(srcDir, "NovaOAuth.kt")
        check(
            "platform: NovaOAuth.kt is present (the platform track must land before this suite can pass)",
            oauthFile.isFile
        )
        if (oauthFile.isFile) {
            val oauthSrc = oauthFile.readText(Charsets.UTF_8)
            // vc118-B gate-expectation correction, pre-freeze
            // (coordinator, 2026-11-20): buildTokenBody is a
            // one-line delegate — the form itself is built by
            // tokenFormMap, which is the slice that carries
            // the pinned shape. Same atoms, same intent.
            val builder = slice(oauthSrc, "fun tokenFormMap")
            check(
                "exchange shape: NovaOAuth's token-body builder carries client_id + code_verifier, NO client_secret, NO Authorization header",
                builder.isNotEmpty() &&
                    builder.contains("client_id") && builder.contains("code_verifier") &&
                    !builder.contains("client_secret") && !builder.contains("Authorization")
            )
        }
        check(
            "refresh shape (runtime): public = grant + refresh_token (+ client_id when staged), NO secret key, NO header; ownapp = Basic header, NO client_id in the form",
            NovaSettingsZoom.buildRefreshForm(pubRec).let { f ->
                f["grant_type"] == "refresh_token" && f["refresh_token"] == "rt-1" &&
                    !f.containsKey("client_secret") &&
                    (f["client_id"] == null || f["client_id"] == NovaBakedClients.clientIdFor("zoom"))
            } &&
                NovaSettingsZoom.refreshAuthHeader(pubRec) == null &&
                NovaSettingsZoom.refreshAuthHeader(ownRec) == NovaSettingsZoom.buildBasicAuth("cid-9", "sec-9") &&
                !NovaSettingsZoom.buildRefreshForm(ownRec).containsKey("client_id")
        )
        check(
            "authorize URL (Road B): the user's client, the shared redirect, S256 challenge, the scope set",
            NovaSettingsZoom.buildAuthorizeUrl("cid-9", "nova-zoom-ownapp", "CH").let { u ->
                u.startsWith("https://zoom.us/oauth/authorize?response_type=code") &&
                    u.contains("client_id=cid-9") && u.contains("state=nova-zoom-ownapp") &&
                    u.contains("code_challenge=CH") && u.contains("code_challenge_method=S256") &&
                    u.contains("redirect_uri=com.nova.agent%3A%2Foauth2redirect")
            }
        )

        // ---------- verify truth table ----------
        check(
            "verify: a 2xx naming an email connects as that email (email preferred over names)",
            NovaSettingsZoom.parseVerifyResponse(
                200, """{"id":"u1","email":"person@example.com","first_name":"Per","last_name":"Son","display_name":"Person"}"""
            ).let { it.ok && it.identity == "person@example.com" }
        )
        check(
            "verify: display name, then first+last, then id — the identity always comes FROM the response",
            NovaSettingsZoom.parseVerifyResponse(200, """{"display_name":"Dee Zed","first_name":"Dee"}""").identity == "Dee Zed" &&
                NovaSettingsZoom.parseVerifyResponse(200, """{"first_name":"Dee","last_name":"Zed"}""").identity == "Dee Zed" &&
                NovaSettingsZoom.parseVerifyResponse(200, """{"id":"u-42"}""").identity == "u-42"
        )
        check(
            "verify: a 2xx naming no identity is NOT connected; a non-2xx names the status and Zoom's message",
            !NovaSettingsZoom.parseVerifyResponse(200, """{}""").ok &&
                NovaSettingsZoom.parseVerifyResponse(200, """{}""").reason.contains("named no account identity") &&
                !NovaSettingsZoom.parseVerifyResponse(200, "not json").ok &&
                NovaSettingsZoom.parseVerifyResponse(401, """{"code":124,"message":"Invalid access token."}""").let {
                    !it.ok && it.reason.contains("401") && it.reason.contains("Invalid access token.")
                } &&
                NovaSettingsZoom.parseVerifyResponse(500, """{}""").let { !it.ok && it.reason.contains("500") }
        )

        // ---------- NOT_CONFIGURED seam ----------
        check(
            "routes: filled fields → Road B; a staged client + empty fields → Road A; neither → NOT_CONFIGURED",
            NovaSettingsZoom.connectRoute(false, "cid", "sec") == NovaSettingsZoom.ROUTE_B &&
                NovaSettingsZoom.connectRoute(true, "", "") == NovaSettingsZoom.ROUTE_A &&
                NovaSettingsZoom.connectRoute(true, "cid", "sec") == NovaSettingsZoom.ROUTE_B &&
                NovaSettingsZoom.connectRoute(false, "", "") == NovaSettingsZoom.ROUTE_NOT_CONFIGURED &&
                NovaSettingsZoom.connectRoute(false, "cid", "") == NovaSettingsZoom.ROUTE_NOT_CONFIGURED
        )
        check(
            "routes: the not-configured wording is the plain statement of record, and the pending-proof truth rides with it",
            NovaSettingsZoom.NOT_CONFIGURED_TEXT ==
                "Zoom's one-tap sign-in is not configured in this build yet — you can still connect with your own Zoom app below." &&
                NovaSettingsZoom.VERIFICATION_PENDING_TEXT.contains("one live proof is still owed") &&
                NovaSettingsZoom.PAID_PLAN_TEXT.contains("paid Zoom plan")
        )
        check(
            "card: CARD_SPEC carries Road B's two fields (secret masked) for the zoom connector",
            NovaSettingsZoom.CARD_SPEC.connectorId == "zoom" &&
                NovaSettingsZoom.CARD_SPEC.fields.map { it.key } == listOf("client_id", "client_secret") &&
                NovaSettingsZoom.CARD_SPEC.fields.first { it.key == "client_secret" }.password &&
                !NovaSettingsZoom.CARD_SPEC.fields.first { it.key == "client_id" }.password
        )

        // ---------- operation census ----------
        check(
            "census: exactly 8 reads and 5 writes, the lists of record, past_participants dropped",
            NovaToolZoom.READ_OPERATIONS == listOf(
                "me", "user", "users", "settings", "meetings", "meeting", "recordings", "meeting_recordings"
            ) &&
                NovaToolZoom.WRITE_OPERATIONS == listOf(
                    "create_meeting", "update_meeting", "delete_meeting", "update_settings", "delete_recording"
                ) &&
                "past_participants" !in NovaToolZoom.ALL_OPERATIONS &&
                NovaToolZoom.GATED_OPERATIONS == setOf("create_meeting", "delete_meeting", "delete_recording")
        )
        check(
            "census: both tool schemas enumerate exactly the 13 operations",
            NovaToolZoom.toolOaZoom().getJSONObject("function").getJSONObject("parameters")
                .getJSONObject("properties").getJSONObject("operation").getJSONArray("enum").let { e ->
                    e.length() == 13 && (0 until e.length()).map { e.getString(it) } == NovaToolZoom.ALL_OPERATIONS
                } &&
                NovaToolZoom.toolGZoom().getJSONObject("parameters")
                    .getJSONObject("properties").getJSONObject("operation").getJSONArray("enum").length() == 13
        )
        check(
            "paths: the endpoints of record ride the sources (delete_recording's verified single-file path among them)",
            toolSrc.contains("\"\$API_BASE/users/me\"") &&
                toolSrc.contains("\"\$API_BASE/users/me/meetings") &&
                toolSrc.contains("\"\$API_BASE/users/me/recordings?from=") &&
                toolSrc.contains("/recordings/\${encodeSegment(recordingId)}") &&
                toolSrc.contains("API_BASE = \"https://api.zoom.us/v2\"")
        )

        // ---------- recordings discipline ----------
        check(
            "recordings: the range rule — 30 days servable, 31 refused, reversed refused, unparseable refused",
            NovaToolZoom.recordingsRangeRefusal("2026-11-01", "2026-12-01") == null &&
                NovaToolZoom.recordingsRangeRefusal("2026-11-01", "2026-11-01") == null &&
                NovaToolZoom.recordingsRangeRefusal("2026-11-01", "2026-12-02")!!.contains("31 days") &&
                NovaToolZoom.recordingsRangeRefusal("2026-12-02", "2026-11-01")!!.contains("after") &&
                NovaToolZoom.recordingsRangeRefusal("Nov 1", "2026-11-02")!!.contains("YYYY-MM-DD")
        )
        val recBody = """{"meetings":[{"id":12345,"uuid":"u/1","topic":"Standup","start_time":"2026-11-19T15:00:00Z","recording_files":[{"id":"rf-1","file_type":"MP4","status":"completed","download_url":"https://example.zoom.us/dl/rf-1","play_url":"https://example.zoom.us/play/rf-1"}]}]}"""
        check(
            "recordings: a list result formats with topic, recording_id and BOTH links",
            NovaToolZoom.parseRecordingsList(200, recBody).let { p ->
                p.ok && NovaToolZoom.formatRecordings(p.meetings).let { s ->
                    s.contains("Standup") && s.contains("recording_id: rf-1") &&
                        s.contains("https://example.zoom.us/dl/rf-1") && s.contains("https://example.zoom.us/play/rf-1")
                }
            }
        )
        check(
            "recordings: an empty 200 is the paid-plan truth, NOT an error; a non-2xx is Zoom's wording",
            NovaToolZoom.parseRecordingsList(200, """{"meetings":[]}""").let {
                it.ok && NovaToolZoom.formatRecordings(it.meetings) == NovaToolZoom.EMPTY_RECORDINGS_TEXT
            } &&
                NovaToolZoom.EMPTY_RECORDINGS_TEXT.contains("paid Zoom plan") &&
                NovaToolZoom.EMPTY_RECORDINGS_TEXT.contains("not an error") &&
                NovaToolZoom.parseZoomError(404, """{"code":2301,"message":"Meeting not found."}""") ==
                "Zoom answered HTTP 404 — Meeting not found." &&
                NovaToolZoom.parseZoomError(500, "{}") == "Zoom answered HTTP 500"
        )
        check(
            "bodies: create-meeting is scheduled with a start_time, instant without; a patch must be a JSON object",
            NovaToolZoom.buildCreateMeetingBody(JSONObject().put("topic", "T").put("start_time", "2026-11-21T15:00:00Z").put("duration", 30)).let {
                it.optInt("type") == 2 && it.optString("topic") == "T" && it.optInt("duration") == 30
            } &&
                NovaToolZoom.buildCreateMeetingBody(JSONObject().put("topic", "T")).optInt("type") == 1 &&
                NovaToolZoom.parsePatchBody("""{"topic":"X"}""")!!.optString("topic") == "X" &&
                NovaToolZoom.parsePatchBody("not json") == null && NovaToolZoom.parsePatchBody("") == null
        )

        // ---------- gate order (source pins, the mail idiom) ----------
        check(
            "gate: the gate helper holds the one messages-gate call",
            slice(toolSrc, "private fun gateOrRefusal").contains("NovaGate.awaitApproval(\"messages\"")
        )
        check(
            "gate: create/delete ops resolve the gate BEFORE their transport call",
            listOf("private fun opCreateMeeting", "private fun opDeleteMeeting", "private fun opDeleteRecording").all { decl ->
                val s = slice(toolSrc, decl)
                val g = s.indexOf("gateOrRefusal(")
                val t = s.indexOf("runCall(")
                g >= 0 && t > g
            }
        )
        check(
            "gate: the update ops carry NO gate call (reversible edits, ungated by design)",
            !slice(toolSrc, "private fun opUpdateMeeting").contains("gateOrRefusal") &&
                !slice(toolSrc, "private fun opUpdateSettings").contains("gateOrRefusal")
        )
        check(
            "401: the executor re-verifies once through the door and does not retry blind",
            slice(toolSrc, "private fun runCall").contains("NovaSettingsZoom.verifyBlocking()") &&
                slice(toolSrc, "private fun runCall").contains("code == 401")
        )

        // ---------- not-connected: pinned, with NO HTTP ----------
        var httpCalls = 0
        NovaToolZoom.transportOverride = { _, _, _ -> httpCalls++; 200 to "{}" }
        val refusal = NovaConnectorTools.notConnectedRefusal("zoom")
        check(
            "not-connected: reads and writes alike return the platform refusal in that state",
            NovaToolZoom.runZoomTool(JSONObject().put("operation", "me")) == refusal &&
                NovaToolZoom.runZoomTool(JSONObject().put("operation", "meetings")) == refusal &&
                NovaToolZoom.runZoomTool(JSONObject().put("operation", "create_meeting").put("topic", "T")) == refusal &&
                NovaToolZoom.runZoomTool(JSONObject().put("operation", "delete_recording").put("meeting_id", "1").put("recording_id", "r")) == refusal &&
                refusal.lowercase().contains("zoom")
        )
        check(
            "not-connected: NO HTTP happened in that state (the counting transport seam never fired)",
            httpCalls == 0
        )
        check(
            "unknown operation: named refusal listing the real operations, still no HTTP",
            NovaToolZoom.runZoomTool(JSONObject().put("operation", "past_participants"))
                .startsWith("Unknown zoom operation") &&
                httpCalls == 0
        )
        NovaToolZoom.transportOverride = null

        // ---------- absences ----------
        check(
            "absences: no server-to-server grant anywhere in the door or the tool (rejected by name, not built)",
            !doorSrc.contains("account_credentials") && !toolSrc.contains("account_credentials") &&
                doorSrc.contains("Server-to-Server OAuth is rejected by name")
        )
        check(
            "absences: the forbidden author name appears nowhere in the door or the tool",
            !doorSrc.contains("Muse") && !toolSrc.contains("Muse")
        )
        check(
            "disconnect: the public road fakes no revoke call — the revoke POST lives only on the ownapp arm, and the remainder is named",
            slice(doorSrc, "fun disconnect()").contains("MODE_OWNAPP") &&
                slice(doorSrc, "fun disconnect()").contains("REVOKE_URL") &&
                NovaSettingsZoom.PUBLIC_REVOKE_REMAINDER.contains("Marketplace") &&
                doorSrc.contains("POST /oauth/revoke")
        )

        if (failures > 0) {
            println("Vc118BZoomFixture: $failures FAILURES of $checks checks")
            kotlin.system.exitProcess(1)
        }
        println("Vc118BZoomFixture: ALL PASS ($checks checks)")
    }
}
