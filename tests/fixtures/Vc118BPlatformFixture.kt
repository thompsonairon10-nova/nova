package com.nova.agent

import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Vc118BPlatformFixture — vc118-B Track C0 (the connector
 * PLATFORM scaffold; suite key vc118b-platform-check).
 * Pins, over the real seams and source shapes:
 *
 *  - the token-record codec (NovaConnectorDoor): round-trips
 *    byte-stable for full / minimal / no-refresh records;
 *    garbage / wrong-v / empty-at / malformed-field → null;
 *    unknown fields tolerated; the record never carries the
 *    account identity (identity lives in settings).
 *  - the doorState tables for BOTH shapes (the scaffold's
 *    derivation and AgentMail's shipped door) incl.
 *    fail-closed (verified flag with no credential →
 *    NOT_CONNECTED).
 *  - parseTokenResponse's truth table: ok with / without
 *    refresh, expires_in → exp arithmetic, error body →
 *    plain reason, non-2xx → reason, missing token → reason.
 *  - needsRefresh's 60-second boundary.
 *  - PKCE: verifier charset/length; challenge ==
 *    base64url(SHA-256(verifier)); state ≥ 128 bits.
 *  - buildAuthorizeUrl carrying client_id / state /
 *    challenge / extra params (the Dropbox offline case);
 *    buildTokenBody carrying code_verifier and NO
 *    client_secret / Authorization anywhere.
 *  - parsePending's TTL: fresh ok, > 5 min null, garbage
 *    null, future-stamped null.
 *  - the tile census: TILES.size == 9, ids in the pinned
 *    order, groups [Featured, Accounts, Social], every id
 *    has DESCRIPTIONS + TILE_COLORS + a doc in
 *    assets/connectors/ + (a KEY_SLOTS entry XOR a named
 *    no-slot Meta id) + a detail arm (source pin) +
 *    disconnect lambda non-null exactly for
 *    {agentmail, github, plaid, spotify, dropbox, zoom};
 *    KEY_SLOTS grew by exactly the five; NovaStore defaults
 *    present for every new field.
 *  - the tool census: ALL_TOOL_NAMES == 34 with the seven
 *    connector names appended in order; PLANNING / WORKING
 *    union the CONNECTED set after their static sets (via
 *    connectedOverrideForTests), other seats unchanged;
 *    the not-connected refusal's exact wording with zero
 *    network calls.
 *  - NovaBakedClients through its fixture seam: baked ids
 *    read, absent ids "", non-client ids "" always.
 *
 * Usage: Vc118BPlatformFixture <tempdir> <lane-root>
 */
object Vc118BPlatformFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        fun src(rel: String) = File(tree, rel).readText()
        val doorSrc = src("project/src/com/nova/agent/NovaConnectorDoor.kt")
        val oauthSrc = src("project/src/com/nova/agent/NovaOAuth.kt")
        val connectorsSrc = src("project/src/com/nova/agent/NovaConnectors.kt")
        val vaultSrc = src("project/src/com/nova/agent/NovaVault.kt")
        val brainsSrc = src("project/src/com/nova/agent/NovaBrains.kt")
        val mainSrc = src("project/src/com/nova/agent/NovaMainActivity.kt")
        val chatDoorsSrc = src("project/src/com/nova/agent/NovaChatDoors.kt")
        val contextSrc = src("project/src/com/nova/agent/NovaContext.kt")
        val stepsViewSrc = src("project/src/com/nova/agent/NovaStepsView.kt")
        val buildSh = src("build.sh")

        // ---------- token-record codec ----------
        val full = TokenRecord("at-123", "rt-456", 1_900_000_000_000L, "repo gist", "Bearer")
        val fullEnc = NovaConnectorDoor.encodeRecord(full)
        check(
            "codec: the full record encodes in the design's shape and field order",
            fullEnc == "{\"v\":1,\"at\":\"at-123\",\"rt\":\"rt-456\",\"exp\":1900000000000,\"scp\":\"repo gist\",\"tt\":\"Bearer\"}"
        )
        check(
            "codec: full record round-trips byte-stable",
            NovaConnectorDoor.decodeRecord(fullEnc) == full &&
                NovaConnectorDoor.encodeRecord(NovaConnectorDoor.decodeRecord(fullEnc)!!) == fullEnc
        )
        val minimal = TokenRecord("pat-only")
        val minimalEnc = NovaConnectorDoor.encodeRecord(minimal)
        check(
            "codec: a minimal (pasted-token) record carries only v + at and round-trips byte-stable",
            minimalEnc == "{\"v\":1,\"at\":\"pat-only\"}" &&
                NovaConnectorDoor.decodeRecord(minimalEnc) == minimal &&
                NovaConnectorDoor.encodeRecord(NovaConnectorDoor.decodeRecord(minimalEnc)!!) == minimalEnc
        )
        val noRefresh = TokenRecord("at-x", null, 123L, null, "Bearer")
        val noRefreshEnc = NovaConnectorDoor.encodeRecord(noRefresh)
        check(
            "codec: a no-refresh record omits rt/scp and round-trips byte-stable",
            !noRefreshEnc.contains("\"rt\"") && !noRefreshEnc.contains("\"scp\"") &&
                NovaConnectorDoor.decodeRecord(noRefreshEnc) == noRefresh &&
                NovaConnectorDoor.encodeRecord(NovaConnectorDoor.decodeRecord(noRefreshEnc)!!) == noRefreshEnc
        )
        check(
            "codec: garbage / empty / wrong-v / empty-at / missing-at / wrong-typed fields all decode to null (no credential)",
            NovaConnectorDoor.decodeRecord("") == null &&
                NovaConnectorDoor.decodeRecord("not json") == null &&
                NovaConnectorDoor.decodeRecord("{\"v\":2,\"at\":\"x\"}") == null &&
                NovaConnectorDoor.decodeRecord("{\"at\":\"x\"}") == null &&
                NovaConnectorDoor.decodeRecord("{\"v\":1,\"at\":\"\"}") == null &&
                NovaConnectorDoor.decodeRecord("{\"v\":1}") == null &&
                NovaConnectorDoor.decodeRecord("{\"v\":1,\"at\":\"x\",\"exp\":\"soon\"}") == null &&
                NovaConnectorDoor.decodeRecord("{\"v\":1,\"at\":\"x\",\"rt\":42}") == null &&
                NovaConnectorDoor.decodeRecord("a bare legacy key string") == null
        )
        check(
            "codec: unknown fields are tolerated (forward compatibility)",
            NovaConnectorDoor.decodeRecord("{\"v\":1,\"at\":\"x\",\"future\":\"y\",\"n\":3}") == TokenRecord("x")
        )
        check(
            "codec: the record never carries the account identity — no identity-shaped field exists in the encoding",
            !fullEnc.contains("identity") && !fullEnc.contains("login") && !fullEnc.contains("email") &&
                doorSrc.contains("identity is NEVER part of the record")
        )

        // ---------- doorState tables, both shapes ----------
        val table = listOf(
            Triple(false, false, "NOT_CONNECTED"),
            Triple(true, false, "KEY_SAVED"),
            Triple(true, true, "CONNECTED"),
            Triple(false, true, "NOT_CONNECTED")
        )
        check(
            "doorState: the scaffold's table incl. fail-closed (verified flag, no credential → NOT_CONNECTED)",
            table.all { (saved, verified, want) -> NovaConnectorDoor.doorState(saved, verified) == want }
        )
        check(
            "doorState: AgentMail's shipped door answers the identical table (one derivation, two shapes)",
            table.all { (saved, verified, want) -> NovaSettingsEmail.doorState(saved, verified) == want }
        )

        // ---------- parseTokenResponse truth table ----------
        val now = 1_700_000_000_000L
        val okFull = NovaConnectorDoor.parseTokenResponse(
            200, "{\"access_token\":\"a1\",\"refresh_token\":\"r1\",\"expires_in\":3600,\"scope\":\"s1 s2\",\"token_type\":\"Bearer\"}", now
        )
        check(
            "token response: a full 2xx parses with expires_in → exp = now + expires_in*1000 and refresh/scope/type captured",
            okFull is TokenOutcome.Ok && okFull.record == TokenRecord("a1", "r1", now + 3_600_000L, "s1 s2", "Bearer")
        )
        val okBare = NovaConnectorDoor.parseTokenResponse(200, "{\"access_token\":\"a2\"}", now)
        check(
            "token response: a bare 2xx (no refresh, no expiry) parses with nulls",
            okBare is TokenOutcome.Ok && okBare.record == TokenRecord("a2")
        )
        val errBody = NovaConnectorDoor.parseTokenResponse(
            200, "{\"error\":\"invalid_grant\",\"error_description\":\"code expired\"}", now
        )
        check(
            "token response: an error body reads as a plain reason naming the description, never a record",
            errBody is TokenOutcome.Err && errBody.reason.contains("code expired")
        )
        val errHttp = NovaConnectorDoor.parseTokenResponse(400, "{\"error\":\"invalid_request\"}", now)
        check(
            "token response: a non-2xx reads as a plain reason naming the status",
            errHttp is TokenOutcome.Err && errHttp.reason.contains("400")
        )
        val noToken = NovaConnectorDoor.parseTokenResponse(200, "{\"token_type\":\"Bearer\"}", now)
        val garbage = NovaConnectorDoor.parseTokenResponse(200, "not json", now)
        check(
            "token response: a 2xx without an access token, and an unreadable body, are both plain refusals",
            noToken is TokenOutcome.Err && garbage is TokenOutcome.Err
        )

        // ---------- needsRefresh boundary ----------
        check(
            "refresh: the boundary is exactly 60 s — at 60 s stale, at 60 s + 1 ms fresh, no expiry never stale",
            NovaConnectorDoor.needsRefresh(TokenRecord("a", "r", now + 60_000L), now) &&
                NovaConnectorDoor.needsRefresh(TokenRecord("a", "r", now - 1L), now) &&
                !NovaConnectorDoor.needsRefresh(TokenRecord("a", "r", now + 60_001L), now) &&
                !NovaConnectorDoor.needsRefresh(TokenRecord("a", "r", null), now)
        )

        // ---------- PKCE + state ----------
        val rng = SecureRandom()
        val (verifier, challenge) = NovaOAuth.pkcePair(rng)
        val expectedChallenge = java.util.Base64.getUrlEncoder().withoutPadding()
            .encodeToString(MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII)))
        check(
            "pkce: the verifier is 43–128 chars of the unreserved charset",
            verifier.length in 43..128 && verifier.matches(Regex("[A-Za-z0-9\\-._~]+"))
        )
        check(
            "pkce: the challenge is base64url(SHA-256(verifier)) (S256), unpadded",
            challenge == expectedChallenge && !challenge.contains("=") && !challenge.contains("+") && !challenge.contains("/")
        )
        val state = NovaOAuth.newState(rng)
        check(
            "pkce: state carries at least 128 bits (≥ 22 base64url chars, unreserved charset)",
            state.length >= 22 && state.matches(Regex("[A-Za-z0-9\\-_]+"))
        )

        // ---------- authorize URL + token body ----------
        val dropboxSpec = NovaOAuth.Spec(
            connectorId = "dropbox",
            clientId = "dbx-key-1",
            authorizeUrl = "https://www.dropbox.com/oauth2/authorize",
            tokenUrl = "https://api.dropboxapi.com/oauth2/token",
            scopes = "files.content.read files.content.write",
            extraAuthorizeParams = mapOf("token_access_type" to "offline")
        )
        val authUrl = NovaOAuth.buildAuthorizeUrl(dropboxSpec, "state-xyz", "ch-abc")
        check(
            "oauth url: carries client_id, state, the S256 challenge pair, the encoded redirect and scope",
            authUrl.startsWith("https://www.dropbox.com/oauth2/authorize?") &&
                authUrl.contains("client_id=dbx-key-1") &&
                authUrl.contains("state=state-xyz") &&
                authUrl.contains("code_challenge=ch-abc") &&
                authUrl.contains("code_challenge_method=S256") &&
                authUrl.contains("redirect_uri=com.nova.agent%3A%2Foauth2redirect") &&
                authUrl.contains("scope=files.content.read%20files.content.write") &&
                authUrl.contains("response_type=code")
        )
        check(
            "oauth url: the Dropbox offline extra param rides (token_access_type=offline — the refresh-token rule)",
            authUrl.contains("token_access_type=offline")
        )
        val noPkceUrl = NovaOAuth.buildAuthorizeUrl(dropboxSpec, "state-xyz", null)
        check(
            "oauth url: no challenge is emitted when the flow uses no PKCE",
            !noPkceUrl.contains("code_challenge")
        )
        val tokenBody = NovaOAuth.buildTokenBody(dropboxSpec, "code-123", "verifier-456")
        check(
            "oauth body: carries grant_type/code/redirect/client_id/code_verifier — and NO client_secret, NO Authorization, anywhere",
            tokenBody.contains("grant_type=authorization_code") &&
                tokenBody.contains("code=code-123") &&
                tokenBody.contains("client_id=dbx-key-1") &&
                tokenBody.contains("code_verifier=verifier-456") &&
                !tokenBody.contains("client_secret") && !tokenBody.contains("Authorization") &&
                !oauthSrc.contains("client_secret")
        )
        val tokenBodyNoVerifier = NovaOAuth.buildTokenBody(dropboxSpec, "code-123", null)
        check(
            "oauth body: no code_verifier is emitted for a no-PKCE flow",
            !tokenBodyNoVerifier.contains("code_verifier")
        )

        // ---------- pending TTL ----------
        val pending = NovaOAuth.Pending("spotify", "state-1", "verifier-1", now)
        val pendingRaw = NovaOAuth.pendingJson(pending)
        check(
            "pending: a fresh record round-trips; the record carries exactly connectorId/state/verifier/startedAt",
            NovaOAuth.parsePending(pendingRaw, now) == pending &&
                NovaOAuth.parsePending(pendingRaw, now + NovaOAuth.FLOW_TTL_MS) == pending &&
                pendingRaw.contains("\"connectorId\"") && pendingRaw.contains("\"state\"") &&
                pendingRaw.contains("\"verifier\"") && pendingRaw.contains("\"startedAt\"")
        )
        check(
            "pending: past the 5-minute TTL → null; garbage → null; future-stamped → null; missing fields → null",
            NovaOAuth.parsePending(pendingRaw, now + NovaOAuth.FLOW_TTL_MS + 1) == null &&
                NovaOAuth.parsePending("not json", now) == null &&
                NovaOAuth.parsePending("", now) == null &&
                NovaOAuth.parsePending(pendingRaw, now - 1) == null &&
                NovaOAuth.parsePending("{\"connectorId\":\"spotify\"}", now) == null &&
                NovaOAuth.FLOW_TTL_MS == 300_000L
        )

        // ---------- tile census ----------
        val wantIds = listOf("agentmail", "github", "plaid", "spotify", "dropbox", "zoom", "instagram", "facebook", "messenger")
        check(
            "tiles: TILES.size == 9 with the ids in the pinned order",
            NovaConnectors.TILES.size == 9 && NovaConnectors.TILES.map { it.id } == wantIds
        )
        check(
            "tiles: the groups in first-appearance order are [Featured, Accounts, Social]",
            NovaConnectors.TILES.map { it.group }.distinct() == listOf("Featured", "Accounts", "Social")
        )
        val noSlotIds = setOf("instagram", "facebook", "messenger")
        check(
            "tiles: every id has a DESCRIPTIONS entry and a TILE_COLORS entry",
            wantIds.all { NovaConnectors.DESCRIPTIONS.containsKey(it) && NovaConnectors.TILE_COLORS.containsKey(it) }
        )
        check(
            "tiles: every id has its doc file present in assets/connectors/",
            // vc139 RE-PIN, pre-freeze: the connector docs' home
            // is contracts/connectors/ in the documents tree.
            wantIds.all { File(tree, "project/assets/docs/contracts/connectors/$it.md").isFile }
        )
        check(
            "tiles: every id has a KEY_SLOTS entry XOR is a named no-slot Meta id",
            wantIds.all { id -> NovaVault.KEY_SLOTS.containsKey(id) xor (id in noSlotIds) }
        )
        val doorNames = mapOf(
            "github" to "NovaSettingsGithub", "plaid" to "NovaSettingsPlaid",
            "spotify" to "NovaSettingsSpotify", "dropbox" to "NovaSettingsDropbox",
            "zoom" to "NovaSettingsZoom", "instagram" to "NovaSettingsInstagram",
            "facebook" to "NovaSettingsFacebook", "messenger" to "NovaSettingsMessenger"
        )
        check(
            "tiles: every new id has a detail arm in NovaConnectors.detail dispatching to its door's page (source pin)",
            doorNames.all { (id, door) -> connectorsSrc.contains("\"$id\" ->") && connectorsSrc.contains("$door.page(act, inner)") }
        )
        val wantDisconnect = setOf("agentmail", "github", "plaid", "spotify", "dropbox", "zoom")
        check(
            "tiles: the disconnect lambda is non-null exactly for {agentmail, github, plaid, spotify, dropbox, zoom}",
            NovaConnectors.TILES.all { t -> (t.disconnect != null) == (t.id in wantDisconnect) } &&
                connectorsSrc.contains("t.disconnect != null") &&
                connectorsSrc.contains("NovaJournal.logAction(\"Connector revoked:")
        )

        // ---------- vault census ----------
        check(
            "vault: KEY_SLOTS grew by exactly the five connector slots, mapped to their <id>Key fields",
            NovaVault.KEY_SLOTS.size == 11 &&
                NovaVault.KEY_SLOTS["github"] == "githubKey" &&
                NovaVault.KEY_SLOTS["plaid"] == "plaidKey" &&
                NovaVault.KEY_SLOTS["spotify"] == "spotifyKey" &&
                NovaVault.KEY_SLOTS["dropbox"] == "dropboxKey" &&
                NovaVault.KEY_SLOTS["zoom"] == "zoomKey" &&
                vaultSrc.contains("\"github\" to \"githubKey\"")
        )
        check(
            "vault: the header records vc118-B's return of GitHub/Plaid in NEW form (new slots; legacy values unread)",
            vaultSrc.contains("vc118-B") && vaultSrc.contains("githubKey")
        )

        // ---------- NovaStore defaults ----------
        val defaults = NovaStore.settingsDefaults()
        val keyFields = listOf("githubKey", "plaidKey", "spotifyKey", "dropboxKey", "zoomKey")
        val verifiedFields = listOf("githubVerified", "plaidVerified", "spotifyVerified", "dropboxVerified", "zoomVerified")
        val identityFields = listOf("githubIdentity", "plaidIdentity", "spotifyIdentity", "dropboxIdentity", "zoomIdentity")
        check(
            "store: every new field has a NovaStore default — key fields \"\", verified flags false, identity fields \"\", oauthPending \"\"",
            keyFields.all { defaults.has(it) && defaults.optString(it, "x") == "" } &&
                verifiedFields.all { defaults.has(it) && !defaults.optBoolean(it, true) } &&
                identityFields.all { defaults.has(it) && defaults.optString(it, "x") == "" } &&
                defaults.has("oauthPending") && defaults.optString("oauthPending", "x") == ""
        )

        // ---------- tool census + seat union ----------
        // vc118-B freeze re-pin (pre-freeze, this freeze): the
        // census on this base is 34 — the chain's 27 (the 25 +
        // edit_chat_message + book) with the seven connector
        // names appended after book; the pin's intent (the
        // seven appended last, in order) stands at the new
        // membership.
        check(
            "tools: ALL_TOOL_NAMES == 34 with the seven connector names appended in order",
            NovaBrains.ALL_TOOL_NAMES.size == 34 &&
                NovaBrains.ALL_TOOL_NAMES.takeLast(7) == NovaConnectorTools.CONNECTOR_TOOLS &&
                NovaConnectorTools.CONNECTOR_TOOLS == listOf("github", "plaid", "spotify", "dropbox", "zoom", "instagram", "facebook") &&
                brainsSrc.contains("\"github\", \"plaid\", \"spotify\", \"dropbox\", \"zoom\", \"instagram\", \"facebook\"")
        )
        NovaConnectorTools.connectedOverrideForTests = { emptySet() }
        val planningNone = NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.PLANNING, false)
        val workingNone = NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.WORKING, false)
        check(
            "tools: with nothing connected, PLANNING / WORKING carry no connector tool (zero budget cost)",
            planningNone.none { it in NovaConnectorTools.CONNECTOR_TOOLS } &&
                workingNone.none { it in NovaConnectorTools.CONNECTOR_TOOLS }
        )
        NovaConnectorTools.connectedOverrideForTests = { setOf("github", "spotify") }
        val planningSome = NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.PLANNING, false)
        val workingSome = NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.WORKING, false)
        val phoneSome = NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.PHONE, false)
        val localSome = NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.LOCAL, false)
        check(
            "tools: PLANNING and WORKING union the CONNECTED set after their static sets; PHONE and LOCAL gain none",
            planningSome.containsAll(setOf("github", "spotify")) && planningSome.containsAll(planningNone) &&
                workingSome.containsAll(setOf("github", "spotify")) && workingSome.containsAll(workingNone) &&
                phoneSome.none { it in NovaConnectorTools.CONNECTOR_TOOLS } &&
                localSome.none { it in NovaConnectorTools.CONNECTOR_TOOLS }
        )
        NovaConnectorTools.connectedOverrideForTests = null

        // ---------- refusal: exact wording, zero network ----------
        val callsBefore = ConnectorHttp.callCountForTests
        val refusal = NovaConnectorTools.notConnectedRefusal("github")
        check(
            "tools: the not-connected refusal names the connect path exactly, and issuing it makes zero network calls",
            refusal == "GitHub is not connected — say \"connect github\" and I'll drive the setup on a card." &&
                NovaConnectorTools.notConnectedRefusal("plaid") == "Plaid is not connected — say \"connect plaid\" and I'll drive the setup on a card." &&
                ConnectorHttp.callCountForTests == callsBefore
        )

        // ---------- ConnectorHttp generic request + lastHeaders (C1 addendum) ----------
        check(
            "http: ConnectorHttp carries the generic request(method, url, body, bearer, headers) and lastHeaders() seams with the exact signatures C1 compiles against (source pin), and lastHeaders() reads empty before any call at zero network cost",
            doorSrc.contains("fun request(method: String, url: String, body: String?, bearer: String?, headers: Map<String, String>): Pair<Int, String>") &&
                doorSrc.contains("fun lastHeaders(): Map<String, String>") &&
                ConnectorHttp.lastHeaders().isEmpty() &&
                ConnectorHttp.callCountForTests == callsBefore
        )

        // ---------- baked clients, through the fixture seam ----------
        NovaBakedClients.clientOverrideForTests = { id -> if (id == "github") "gh-client-1" else null }
        check(
            "baked clients: an injected public id reads through; an absent one reads \"\"; hasClient agrees",
            NovaBakedClients.clientIdFor("github") == "gh-client-1" &&
                NovaBakedClients.hasClient("github") &&
                NovaBakedClients.clientIdFor("spotify") == "" &&
                !NovaBakedClients.hasClient("spotify")
        )
        check(
            "baked clients: a non-client id reads \"\" even when the seam would answer (the closed set: github/spotify/dropbox/zoom only)",
            NovaBakedClients.clientIdFor("plaid") == "" && NovaBakedClients.clientIdFor("agentmail") == ""
        )
        NovaBakedClients.clientOverrideForTests = null
        check(
            "baked clients: build.sh generates NovaBakedClientData from NOVA_BAKED_CLIENT_* under build-out only, with the src-existence FATAL (source pin)",
            buildSh.contains("NOVA_BAKED_CLIENT_GITHUB") && buildSh.contains("NOVA_BAKED_CLIENT_SPOTIFY") &&
                buildSh.contains("NOVA_BAKED_CLIENT_DROPBOX") && buildSh.contains("NOVA_BAKED_CLIENT_ZOOM") &&
                buildSh.contains("NovaBakedClientData.kt exists under project/src") &&
                !File(tree, "project/src/com/nova/agent/NovaBakedClientData.kt").exists()
        )

        // ---------- wiring source pins ----------
        check(
            "wiring: messageView dispatches the connectorCard rider at BOTH sites, and buildFace arms the OAuth listener beside the postbox drain",
            mainSrc.split("optJSONObject(\"connectorCard\")").size - 1 == 2 &&
                mainSrc.contains("NovaConnectorCard.cardView(this, noteConnector)") &&
                mainSrc.contains("NovaConnectorCard.cardView(this, herConnector)") &&
                mainSrc.contains("NovaOAuth.ensureListener()")
        )
        check(
            "wiring: the chat-door trigger is a closed exact-phrase set incl. the Plaid aliases, posting the generic card",
            chatDoorsSrc.contains("NovaConnectorCard.postCard(connectorTrigger)") &&
                chatDoorsSrc.contains("\"connect finance\"") && chatDoorsSrc.contains("\"connect my bank\"")
        )
        check(
            "wiring: the per-turn context gains the Connected services block only from connectedSummaryLines()",
            contextSrc.contains("Connected services:") && contextSrc.contains("NovaConnectorTools.connectedSummaryLines()")
        )
        check(
            "wiring: NovaStepsView.toolNameFor names the seven connector tools",
            stepsViewSrc.contains("has(\"github\") -> \"GitHub\"") &&
                stepsViewSrc.contains("has(\"plaid\") -> \"Plaid\"") &&
                stepsViewSrc.contains("has(\"spotify\") -> \"Spotify\"") &&
                stepsViewSrc.contains("has(\"dropbox\") -> \"Dropbox\"") &&
                stepsViewSrc.contains("has(\"zoom\") -> \"Zoom\"") &&
                stepsViewSrc.contains("has(\"instagram\") -> \"Instagram\"") &&
                stepsViewSrc.contains("has(\"facebook\") -> \"Facebook\"")
        )
        check(
            "card: the generic card's pending id is connector-setup and its rider key is connectorCard (session contract)",
            NovaConnectorCard.PENDING_ID == "connector-setup" &&
                src("project/src/com/nova/agent/NovaConnectorCard.kt").contains("\"connectorCard\"")
        )

        if (failures == 0) {
            println("Vc118BPlatformFixture: ALL PASS")
        } else {
            println("Vc118BPlatformFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
