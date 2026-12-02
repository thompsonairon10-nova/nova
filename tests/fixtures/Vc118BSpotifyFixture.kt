package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * Vc118BSpotifyFixture — host proof for vc118-B Track C3
 * (the Spotify connector; design INSPECTION-AND-DESIGN.md
 * §5.3 + track-e-roads §3): the door
 * (NovaSettingsSpotify) + the tool (NovaToolSpotify) over
 * the C0 platform contract.
 *
 * What is pinned here:
 *  - OAUTH_SPEC exact values: the authorize / token URLs,
 *    the redirect URI, PKCE on — and the scope string as a
 *    SET: every Track E §3.3 scope, and no others.
 *  - parseVerifyResponse truth table: 200 + display_name →
 *    identity (product riding in parentheses); 200 id-only
 *    → the id as identity; 401 / 5xx → not connected with
 *    the status (and Spotify's own message) named;
 *    malformed / nameless 2xx → not connected with a reason.
 *  - The refresh request body shape, over the door's pure
 *    builder: grant_type=refresh_token, the refresh token,
 *    the client_id — and NO client_secret anywhere (the
 *    PKCE road has none).
 *  - The operation census: exactly 36 operations, 16 read
 *    / 20 write, the exact name set, and the cap table —
 *    the ten playback ops ungated, the ten content writes
 *    on the "messages" cap, every read ungated.
 *  - Request shapes for the load-bearing endpoints (play,
 *    playlist create/add, library_modify both directions,
 *    follow both directions, search) over the pure builder.
 *  - Error honesty: a playback 403 reads the Premium +
 *    active-device truth with Spotify's message relayed; a
 *    playback 404 names the missing active device; a 429
 *    names the rate limit.
 *  - The not-configured leg: with
 *    NovaBakedClients.clientOverrideForTests returning ""
 *    the door's connect plan is NOT_CONFIGURED and the
 *    wording is the exact NOT_CONFIGURED_TEXT; the pure
 *    seam agrees for a blank client_id and says LAUNCH for
 *    a present one.
 *  - Not connected → the tool returns the platform refusal
 *    with a counting transport seam proving ZERO network;
 *    an unknown operation is refused by name, also with
 *    zero network.
 *  - Gate order by source: in runSpotifyTool the cap check
 *    (capFor → gateOrRefusal → the one
 *    NovaGate.awaitApproval("messages", …) call) precedes
 *    the transport call.
 *
 * Live proof is NOT discharged by this fixture: a real
 * Spotify sign-in through the browser, the live /v1/me
 * verify, a real playback command against an active device
 * and a real playlist write all remain DEVICE PROOF
 * PENDING. Spotify's Development-Mode user cap is
 * Spotify's gate; nothing here re-verifies its live figure.
 *
 * Usage: Vc118BSpotifyFixture <tempdir> <treeRoot>
 */
object Vc118BSpotifyFixture {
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
        val doorSrc = File(srcDir, "NovaSettingsSpotify.kt").readText(Charsets.UTF_8)
        val toolSrc = File(srcDir, "NovaToolSpotify.kt").readText(Charsets.UTF_8)

        // ---------- OAUTH_SPEC exact values ----------
        val spec = NovaSettingsSpotify.OAUTH_SPEC
        check(
            "spec: connector, authorize and token URLs are the exact Track E §3.1 values",
            spec.connectorId == "spotify" &&
                spec.authorizeUrl == "https://accounts.spotify.com/authorize" &&
                spec.tokenUrl == "https://accounts.spotify.com/api/token" &&
                NovaSettingsSpotify.AUTHORIZE_URL == "https://accounts.spotify.com/authorize" &&
                NovaSettingsSpotify.TOKEN_URL == "https://accounts.spotify.com/api/token" &&
                NovaSettingsSpotify.ME_URL == "https://api.spotify.com/v1/me"
        )
        check(
            "spec: the redirect is Nova's app link and PKCE is on (the secret-less road)",
            spec.redirectUri == "com.nova.agent:/oauth2redirect" && spec.pkce
        )
        val expectedScopes = setOf(
            "user-read-private", "user-read-email", "user-read-playback-state",
            "user-read-currently-playing", "playlist-read-private", "playlist-read-collaborative",
            "user-library-read", "user-read-recently-played", "user-top-read", "user-follow-read",
            "user-read-playback-position", "playlist-modify-private", "playlist-modify-public",
            "user-library-modify", "user-follow-modify", "ugc-image-upload",
            "user-modify-playback-state"
        )
        check(
            "spec: the scope string is exactly the Track E §3.3 set — every scope, no others (set equality)",
            spec.scopes.split(" ").filter { it.isNotEmpty() }.toSet() == expectedScopes &&
                NovaSettingsSpotify.SCOPES.split(" ").filter { it.isNotEmpty() }.toSet() == expectedScopes &&
                spec.scopes == NovaSettingsSpotify.SCOPES &&
                expectedScopes.size == 17
        )
        check(
            "door: the slot and settings keys are the ruled names",
            NovaSettingsSpotify.SLOT == "spotify" &&
                NovaSettingsSpotify.KEY_VERIFIED == "spotifyVerified" &&
                NovaSettingsSpotify.KEY_IDENTITY == "spotifyIdentity"
        )

        // ---------- parseVerifyResponse truth table ----------
        check(
            "verify: 200 + display_name + product → identity \"Name (premium)\"",
            NovaSettingsSpotify.parseVerifyResponse(
                200, """{"display_name":"Ada Listener","id":"ada123","product":"premium","email":"ada@example.com"}"""
            ).let { it.ok && it.identity == "Ada Listener (premium)" && it.reason.isEmpty() }
        )
        check(
            "verify: 200 + display_name, no product → the bare display name",
            NovaSettingsSpotify.parseVerifyResponse(
                200, """{"display_name":"Ada Listener","id":"ada123"}"""
            ).let { it.ok && it.identity == "Ada Listener" }
        )
        check(
            "verify: 200 id-only → the id is the identity",
            NovaSettingsSpotify.parseVerifyResponse(
                200, """{"id":"ada123","product":"free"}"""
            ).let { it.ok && it.identity == "ada123 (free)" }
        )
        check(
            "verify: 401 → not connected, the status named, Spotify's own message relayed",
            NovaSettingsSpotify.parseVerifyResponse(
                401, """{"error":{"status":401,"message":"The access token expired"}}"""
            ).let {
                !it.ok && it.identity.isEmpty() && it.reason.contains("HTTP 401") &&
                    it.reason.contains("The access token expired")
            }
        )
        check(
            "verify: 5xx → not connected with the status named",
            NovaSettingsSpotify.parseVerifyResponse(503, "{}").let {
                !it.ok && it.reason.contains("HTTP 503")
            }
        )
        check(
            "verify: a 2xx naming no account is NOT a connection",
            NovaSettingsSpotify.parseVerifyResponse(200, """{"product":"premium"}""").let {
                !it.ok && it.reason.contains("named no account")
            }
        )
        check(
            "verify: a malformed 2xx body is a named not-connected reason, never a connection",
            NovaSettingsSpotify.parseVerifyResponse(200, "not json").let {
                !it.ok && it.reason.contains("could not be read")
            }
        )

        // ---------- refresh body shape (pure builder) ----------
        val refreshBody = NovaSettingsSpotify.buildRefreshBody("rt-abc 123", "cid-xyz")
        check(
            "refresh: the body carries grant_type=refresh_token, the refresh token and the client_id",
            refreshBody.startsWith("grant_type=refresh_token") &&
                refreshBody.contains("refresh_token=rt-abc+123") &&
                refreshBody.contains("client_id=cid-xyz")
        )
        check(
            "refresh: NO client_secret exists in the refresh body (the PKCE road has none)",
            !refreshBody.contains("client_secret") && !doorSrc.contains("client_secret")
        )

        // ---------- the operation census: exactly 36 (16 read / 20 write) ----------
        val expectedReads = listOf(
            "profile", "playback_state", "currently_playing", "devices", "queue", "my_playlists",
            "playlist", "library", "library_check", "recently_played", "top", "search",
            "catalogue", "followed_artists", "follow_check", "show"
        )
        val expectedWrites = listOf(
            "play", "pause", "next", "previous", "seek", "volume", "shuffle", "repeat",
            "transfer", "queue_add", "playlist_create", "playlist_edit", "playlist_add",
            "playlist_remove", "playlist_reorder", "playlist_replace", "playlist_cover",
            "playlist_follow", "library_modify", "follow"
        )
        check(
            "census: exactly 36 operations — 16 read / 20 write, the exact name sets",
            NovaToolSpotify.OPS.size == 36 &&
                NovaToolSpotify.READ_OPS.size == 16 &&
                NovaToolSpotify.WRITE_OPS.size == 20 &&
                NovaToolSpotify.READ_OPS.map { it.name } == expectedReads &&
                NovaToolSpotify.WRITE_OPS.map { it.name } == expectedWrites
        )
        check(
            "census: the schema enum carries the same 36 names on both forms",
            NovaToolSpotify.toolOaSpotify().getJSONObject("function").getJSONObject("parameters")
                .getJSONObject("properties").getJSONObject("operation").getJSONArray("enum").length() == 36 &&
                NovaToolSpotify.toolGSpotify().getJSONObject("parameters")
                    .getJSONObject("properties").getJSONObject("operation").getJSONArray("enum").length() == 36 &&
                NovaToolSpotify.toolOaSpotify().getJSONObject("function").optString("name") == "spotify" &&
                NovaToolSpotify.toolGSpotify().optString("name") == "spotify"
        )

        // ---------- the cap table ----------
        val playbackNames = listOf(
            "play", "pause", "next", "previous", "seek", "volume",
            "shuffle", "repeat", "transfer", "queue_add"
        )
        val contentNames = listOf(
            "playlist_create", "playlist_edit", "playlist_add", "playlist_remove",
            "playlist_reorder", "playlist_replace", "playlist_cover", "playlist_follow",
            "library_modify", "follow"
        )
        check(
            "caps: the playback set is exactly the ten named ops, and every one is UNGATED",
            NovaToolSpotify.PLAYBACK_OPS.map { it.name }.toSet() == playbackNames.toSet() &&
                playbackNames.all { NovaToolSpotify.capFor(NovaToolSpotify.Op.valueOf(it)) == null }
        )
        check(
            "caps: the content writes are exactly the ten named ops, every one on the messages cap",
            NovaToolSpotify.CONTENT_WRITE_OPS.map { it.name }.toSet() == contentNames.toSet() &&
                contentNames.all { NovaToolSpotify.capFor(NovaToolSpotify.Op.valueOf(it)) == "messages" }
        )
        check(
            "caps: every read is ungated, and the two write sets partition the 20 writes",
            expectedReads.all { NovaToolSpotify.capFor(NovaToolSpotify.Op.valueOf(it)) == null } &&
                NovaToolSpotify.PLAYBACK_OPS.intersect(NovaToolSpotify.CONTENT_WRITE_OPS).isEmpty() &&
                (NovaToolSpotify.PLAYBACK_OPS + NovaToolSpotify.CONTENT_WRITE_OPS) ==
                NovaToolSpotify.WRITE_OPS.toSet()
        )

        // ---------- request shapes (pure builder) ----------
        check(
            "requests: play is PUT /me/player/play; pause PUT; next/previous POST; seek carries position_ms",
            NovaToolSpotify.requestFor(NovaToolSpotify.Op.play, JSONObject()).let {
                it.method == "PUT" && it.path == "/me/player/play"
            } &&
                NovaToolSpotify.requestFor(NovaToolSpotify.Op.pause, JSONObject()).let {
                    it.method == "PUT" && it.path == "/me/player/pause"
                } &&
                NovaToolSpotify.requestFor(NovaToolSpotify.Op.next, JSONObject()).method == "POST" &&
                NovaToolSpotify.requestFor(NovaToolSpotify.Op.previous, JSONObject()).method == "POST" &&
                NovaToolSpotify.requestFor(
                    NovaToolSpotify.Op.seek, JSONObject().put("position_ms", 45000)
                ).path == "/me/player/seek?position_ms=45000"
        )
        check(
            "requests: playlist_create posts to /me/playlists with the name; playlist_add posts uris to the playlist's tracks",
            NovaToolSpotify.requestFor(
                NovaToolSpotify.Op.playlist_create, JSONObject().put("name", "Road Mix")
            ).let {
                it.method == "POST" && it.path == "/me/playlists" &&
                    JSONObject(it.body ?: "").optString("name") == "Road Mix"
            } &&
                NovaToolSpotify.requestFor(
                    NovaToolSpotify.Op.playlist_add,
                    JSONObject().put("id", "pl1").put("uris", "spotify:track:t1,spotify:track:t2")
                ).let {
                    it.method == "POST" && it.path == "/playlists/pl1/tracks" &&
                        JSONObject(it.body ?: "").optJSONArray("uris")?.length() == 2
                }
        )
        check(
            "requests: library_modify is PUT with save=true and DELETE with save=false, on the kind's collection",
            NovaToolSpotify.requestFor(
                NovaToolSpotify.Op.library_modify,
                JSONObject().put("kind", "albums").put("ids", "a1,a2").put("save", true)
            ).let { it.method == "PUT" && it.path == "/me/albums?ids=a1,a2" } &&
                NovaToolSpotify.requestFor(
                    NovaToolSpotify.Op.library_modify,
                    JSONObject().put("kind", "tracks").put("ids", "t1").put("save", false)
                ).let { it.method == "DELETE" && it.path == "/me/tracks?ids=t1" }
        )
        check(
            "requests: follow is PUT/DELETE on /me/following by the boolean; playlist_follow likewise on the playlist's followers",
            NovaToolSpotify.requestFor(
                NovaToolSpotify.Op.follow,
                JSONObject().put("kind", "artist").put("ids", "ar1").put("follow", true)
            ).let { it.method == "PUT" && it.path == "/me/following?type=artist&ids=ar1" } &&
                NovaToolSpotify.requestFor(
                    NovaToolSpotify.Op.follow,
                    JSONObject().put("kind", "user").put("ids", "u1").put("follow", false)
                ).let { it.method == "DELETE" && it.path == "/me/following?type=user&ids=u1" } &&
                NovaToolSpotify.requestFor(
                    NovaToolSpotify.Op.playlist_follow,
                    JSONObject().put("id", "pl1").put("follow", false)
                ).let { it.method == "DELETE" && it.path == "/playlists/pl1/followers" }
        )
        check(
            "requests: search encodes the query; the cover PUT rides image/jpeg; profile reads /me",
            NovaToolSpotify.requestFor(
                NovaToolSpotify.Op.search, JSONObject().put("query", "blue note")
            ).let { it.method == "GET" && it.path.startsWith("/search?q=blue%20note") } &&
                NovaToolSpotify.requestFor(
                    NovaToolSpotify.Op.playlist_cover,
                    JSONObject().put("id", "pl1").put("image", "QUJD")
                ).let { it.method == "PUT" && it.path == "/playlists/pl1/images" && it.contentType == "image/jpeg" } &&
                NovaToolSpotify.requestFor(NovaToolSpotify.Op.profile, JSONObject()).let {
                    it.method == "GET" && it.path == "/me"
                }
        )
        check(
            "requests: missing arguments refuse by name before anything is built or sent",
            NovaToolSpotify.missingArgRefusal(NovaToolSpotify.Op.playlist, JSONObject())!!.contains("no playlist id") &&
                NovaToolSpotify.missingArgRefusal(NovaToolSpotify.Op.search, JSONObject())!!.contains("no query") &&
                NovaToolSpotify.missingArgRefusal(
                    NovaToolSpotify.Op.repeat, JSONObject().put("state", "loop")
                )!!.contains("track, context or off") &&
                NovaToolSpotify.missingArgRefusal(
                    NovaToolSpotify.Op.play, JSONObject()
                ) == null
        )

        // ---------- error honesty ----------
        check(
            "errors: a playback 403 reads the Premium + active-device truth, with Spotify's message relayed",
            NovaToolSpotify.spotifyError(
                NovaToolSpotify.Op.play, 403,
                """{"error":{"status":403,"message":"Premium required"}}"""
            ).let {
                it.startsWith("Spotify refused — playback control needs your Premium and an active device") &&
                    it.contains("Premium required")
            }
        )
        check(
            "errors: a playback 404 names the missing active device plainly; a non-playback 404 names the missing id",
            NovaToolSpotify.spotifyError(NovaToolSpotify.Op.next, 404, "{}").contains("no active device") &&
                NovaToolSpotify.spotifyError(NovaToolSpotify.Op.playlist, 404, "{}")
                    .contains("found nothing with that id")
        )
        check(
            "errors: a content-write 403 is a plain refusal (never dressed as the Premium truth); 429 names the rate limit",
            NovaToolSpotify.spotifyError(NovaToolSpotify.Op.playlist_create, 403, "{}").let {
                it.contains("Spotify refused that change (HTTP 403)") && !it.contains("Premium")
            } &&
                NovaToolSpotify.spotifyError(NovaToolSpotify.Op.profile, 429, "{}")
                    .contains("rate limit (HTTP 429)")
        )

        // ---------- formatters: compact, capped, cuts named ----------
        check(
            "format: a playlist list names ids, and the row cut is named past 25",
            NovaToolSpotify.formatRead(
                NovaToolSpotify.Op.my_playlists, JSONObject(),
                """{"items":[{"id":"p1","name":"Mix","owner":{"display_name":"Ada"},"tracks":{"total":3}}]}"""
            ).contains("id: p1") &&
                NovaToolSpotify.formatItems(
                    "Head:",
                    org.json.JSONArray().apply {
                        for (i in 1..30) put(JSONObject().put("name", "Item $i").put("id", "i$i"))
                    }
                ) { o -> o.optString("name") }.let {
                    it.contains("cut at 25 rows") && it.contains("and 5 more")
                }
        )
        check(
            "format: the result cap cuts at 6,000 with the cut named; a created playlist names only what the response names",
            NovaToolSpotify.capResult("x".repeat(6_001)).let {
                it.contains("[… result cut at 6000 of 6001 chars")
            } &&
                NovaToolSpotify.formatWriteSuccess(
                    NovaToolSpotify.Op.playlist_create, JSONObject(), 201,
                    """{"id":"newpl","name":"Road Mix"}"""
                ).let { it.contains("\"Road Mix\"") && it.contains("id: newpl") }
        )

        // ---------- the not-configured leg ----------
        check(
            "not-configured: the pure seam — a blank client_id is NOT_CONFIGURED, a present one LAUNCHes",
            NovaSettingsSpotify.connectPlan("") == "NOT_CONFIGURED" &&
                NovaSettingsSpotify.connectPlan("   ") == "NOT_CONFIGURED" &&
                NovaSettingsSpotify.connectPlan("a-client-id") == "LAUNCH"
        )
        check(
            "not-configured: the wording is the exact ruled line, and it stands in the page source (never a fake Connect)",
            NovaSettingsSpotify.NOT_CONFIGURED_TEXT ==
                "Spotify sign-in is not configured in this build — the app's client ID is added at build time." &&
                doorSrc.contains("NOT_CONFIGURED_TEXT") &&
                doorSrc.contains("connectPlan() == \"NOT_CONFIGURED\"")
        )
        val priorOverride = NovaBakedClients.clientOverrideForTests
        NovaBakedClients.clientOverrideForTests = { "" }
        check(
            "not-configured: with clientOverrideForTests returning \"\", this build's plan is NOT_CONFIGURED and hasClient is false",
            NovaSettingsSpotify.connectPlan() == "NOT_CONFIGURED" &&
                !NovaBakedClients.hasClient("spotify") &&
                NovaSettingsSpotify.statusText().contains("not configured in this build")
        )
        NovaBakedClients.clientOverrideForTests = { "a-client-id" }
        check(
            "not-configured: with an override client_id present, the plan LAUNCHes",
            NovaSettingsSpotify.connectPlan() == "LAUNCH" && NovaBakedClients.hasClient("spotify")
        )
        NovaBakedClients.clientOverrideForTests = priorOverride

        // ---------- card spec ----------
        check(
            "card: CARD_SPEC carries the ruled steps, the door's own seams and the spotify id",
            NovaSettingsSpotify.CARD_SPEC.connectorId == "spotify" &&
                NovaSettingsSpotify.CARD_SPEC.steps == listOf(
                    "Sign in to Spotify in your browser",
                    "Approve Nova",
                    "Nova verifies the account live"
                ) &&
                NovaSettingsSpotify.CARD_SPEC.doorState() == NovaSettingsSpotify.doorState() &&
                NovaSettingsSpotify.CARD_SPEC.statusText() == NovaSettingsSpotify.statusText()
        )

        // ---------- not connected: refusal, ZERO network ----------
        val storeDir = File(dir, "store")
        storeDir.mkdirs()
        NovaStore.init(storeDir)
        var httpCalls = 0
        NovaToolSpotify.transportOverride = { _, _, _, _, _ -> httpCalls++; 200 to "{}" }
        check(
            "not-connected: the door reads NOT_CONNECTED on a fresh store (no record, no flag)",
            NovaSettingsSpotify.doorState() == "NOT_CONNECTED" && !NovaSettingsSpotify.isConnected()
        )
        val refusal = NovaConnectorTools.notConnectedRefusal("spotify")
        check(
            "not-connected: a read and a write both return the platform refusal verbatim",
            NovaToolSpotify.runSpotifyTool(JSONObject().put("operation", "profile")) == refusal &&
                NovaToolSpotify.runSpotifyTool(
                    JSONObject().put("operation", "playlist_create").put("name", "X")
                ) == refusal &&
                refusal.isNotEmpty()
        )
        check(
            "not-connected: an unknown operation is refused by name, listing the real set",
            NovaToolSpotify.runSpotifyTool(JSONObject().put("operation", "teleport")).let {
                it.startsWith("Unknown spotify operation") && it.contains("playlist_create")
            }
        )
        check(
            "not-connected: ZERO network happened in any of those states (the counting transport seam never fired)",
            httpCalls == 0
        )
        NovaToolSpotify.transportOverride = null

        // ---------- gate order (source pins) ----------
        val gateHelper = slice(toolSrc, "private fun gateOrRefusal(")
        check(
            "gate: the one gate helper calls NovaGate.awaitApproval on the messages cap",
            gateHelper.contains("NovaGate.awaitApproval(\"messages\",") &&
                gateHelper.contains("Nothing was sent to Spotify.")
        )
        val runSlice = slice(toolSrc, "fun runSpotifyTool(")
        check(
            "gate order: door check, then missing-arg, then the cap gate — all before the transport call",
            runSlice.indexOf("doorState()") >= 0 &&
                runSlice.indexOf("doorState()") < runSlice.indexOf("missingArgRefusal(") &&
                runSlice.indexOf("missingArgRefusal(") < runSlice.indexOf("gateOrRefusal(op)") &&
                runSlice.indexOf("gateOrRefusal(op)") < runSlice.indexOf("call(req, rec.at)") &&
                runSlice.indexOf("notConnectedRefusal") < runSlice.indexOf("missingArgRefusal(")
        )
        check(
            "gate order: the 401 leg re-verifies the door once (verifyBlocking) and never re-calls the transport",
            runSlice.contains("verifyBlocking()") &&
                runSlice.indexOf("call(req, rec.at)") < runSlice.indexOf("verifyBlocking()") &&
                runSlice.indexOf("call(req, rec.at)") == runSlice.lastIndexOf("call(req, rec.at)")
        )
        check(
            "door source: verify rides liveRecord with the refresh lambda and GET /v1/me; disconnect is local removal with the honest remainder",
            doorSrc.contains("NovaConnectorDoor.liveRecord(SLOT)") &&
                doorSrc.contains("refreshRecord(old)") &&
                doorSrc.contains("ConnectorHttp.get(ME_URL, rec.at)") &&
                doorSrc.contains("NovaVault.removeKey(SLOT)") &&
                NovaSettingsSpotify.DISCONNECT_NOTE ==
                "Removed from this phone; to revoke at Spotify itself, visit your Spotify account's Apps page." &&
                doorSrc.contains("DISCONNECT_NOTE")
        )
        check(
            "door source: the gate truths stand in the page copy — Development Mode is Spotify's gate; Premium + active device named",
            doorSrc.contains("Development Mode") &&
                doorSrc.contains("that gate is Spotify's") &&
                doorSrc.contains("Premium") && doorSrc.contains("active device")
        )

        if (failures > 0) {
            println("Vc118BSpotifyFixture: $failures FAILURES of $checks checks")
            kotlin.system.exitProcess(1)
        }
        println("Vc118BSpotifyFixture: ALL PASS ($checks checks)")
    }
}
