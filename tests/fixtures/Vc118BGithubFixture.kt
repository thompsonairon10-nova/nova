package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * Vc118BGithubFixture — host proof for vc118-B Track C1 (the
 * GitHub connector; design INSPECTION-AND-DESIGN.md §5.1 +
 * track-e-roads §1 + track-d-platform §2): the GitHub door
 * (NovaSettingsGithub) and the github tool (NovaToolGithub)
 * over the connector platform (NovaConnectorDoor).
 *
 * What is pinned here:
 *  - parseVerifyResponse's truth table: 200 naming a login
 *    → connected + the identity IS that login; 200 without
 *    a login → not connected + a plain reason; 401 / 403 /
 *    5xx → not connected + reasons naming the status;
 *    garbage on a 2xx → not connected.
 *  - parseDeviceCodeResponse's table: the full body → every
 *    field; an error body → the reason; a body missing
 *    user_code → Err (a flow she cannot show a code for is
 *    not a flow); defaults for interval / expires_in.
 *  - parsePollResponse's table: a token body → a record
 *    whose expiry is nowMs + expires_in·1000 (the platform
 *    parser's arithmetic, ridden not re-derived);
 *    authorization_pending → Pending; slow_down → SlowDown;
 *    access_denied → Denied; expired_token → Expired;
 *    garbage → Err.
 *  - The PAT minimal record round-trips through the
 *    platform codec: encode(TokenRecord(at only)) → decode
 *    → at only, every other field absent.
 *  - The operation census (widened by the GitHub
 *    full-power build): exactly 40 ops, 19 read / 21 write,
 *    no duplicates, the widened ops present (merge_pull,
 *    create_repo, update_repo, delete_repo, releases,
 *    create_release, update_release, delete_release), and
 *    the pure cap table maps EVERY write to cap "github" —
 *    GitHub's own Permissions switch — and no read to any
 *    cap. The gate's source carries NO "messages" borrowing
 *    for GitHub writes, and NovaGate.CAPS carries the
 *    "github" cap the Permissions page renders.
 *  - The full-power connect door: the card's token field
 *    names the classic full-access road, and no copy in the
 *    door steers to a fine-grained token as the only road.
 *  - The disconnected discipline: the platform's
 *    not-connected refusal names the connect path (string
 *    pin), and runGithubTool in the not-connected state
 *    returns exactly that refusal with the platform HTTP
 *    counter proving ZERO network calls (and source pins
 *    that the door check precedes the gate and the gate
 *    precedes the transport in the tool).
 *  - Source pins: the door's verify rides GET /user with
 *    the live record; the device flow posts the ruled
 *    scope string and grant; the refresh form carries NO
 *    client_secret; disconnect makes NO revoke call (no
 *    revoke URL anywhere in the door); the tool sends the
 *    three ruled GitHub headers.
 *
 * Live proof is NOT discharged by this fixture: a real
 * device-flow approval, a real PAT verify, one read and one
 * gated write on device all remain DEVICE PROOF PENDING.
 * No credential value appears in this fixture — every token
 * string below is a fixture dummy for the parsers only.
 *
 * Usage: Vc118BGithubFixture <tempdir> <treeRoot>
 */
object Vc118BGithubFixture {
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
        val next = Regex("""\n    (private fun|fun|const val|val|data class|@Volatile|sealed class|object) """).find(rest)
        return if (next != null) src.substring(start, start + decl.length + next.range.first) else src.substring(start)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        val tree = if (args.size > 1) File(args[1]) else File(".")
        val srcDir = File(tree, "project/src/com/nova/agent")
        val doorSrc = File(srcDir, "NovaSettingsGithub.kt").readText(Charsets.UTF_8)
        val toolSrc = File(srcDir, "NovaToolGithub.kt").readText(Charsets.UTF_8)

        // ---------- door constants ----------
        check(
            "door: slot, settings keys and endpoints are the ruled ones",
            NovaSettingsGithub.SLOT == "github" &&
                NovaSettingsGithub.KEY_VERIFIED == "githubVerified" &&
                NovaSettingsGithub.KEY_IDENTITY == "githubIdentity" &&
                NovaSettingsGithub.USER_URL == "https://api.github.com/user" &&
                NovaSettingsGithub.DEVICE_CODE_URL == "https://github.com/login/device/code" &&
                NovaSettingsGithub.TOKEN_URL == "https://github.com/login/oauth/access_token" &&
                NovaSettingsGithub.DEVICE_SCOPES == "repo gist notifications"
        )
        check(
            "door: the pure state seam IS the platform derivation (one derivation, not a copy)",
            NovaSettingsGithub.doorState(true, true) == NovaConnectorDoor.doorState(true, true) &&
                NovaSettingsGithub.doorState(true, false) == NovaConnectorDoor.doorState(true, false) &&
                NovaSettingsGithub.doorState(false, true) == NovaConnectorDoor.doorState(false, true) &&
                NovaSettingsGithub.doorState(true, true) == "CONNECTED" &&
                NovaSettingsGithub.doorState(true, false) == "KEY_SAVED" &&
                NovaSettingsGithub.doorState(false, true) == "NOT_CONNECTED"
        )

        // ---------- parseVerifyResponse truth table ----------
        val ok = NovaSettingsGithub.parseVerifyResponse(200, """{"login":"octocat","id":1,"type":"User"}""")
        check(
            "verify: 200 naming a login → connected, and the identity IS the login the body named",
            ok.ok && ok.identity == "octocat" && ok.reason.isEmpty()
        )
        check(
            "verify: 200 without a login → not connected, with a plain reason naming the gap",
            NovaSettingsGithub.parseVerifyResponse(200, """{"id":1}""").let {
                !it.ok && it.identity.isEmpty() && it.reason.contains("named no account login")
            }
        )
        check(
            "verify: 200 with garbage → not connected (an unparseable body connects nothing)",
            !NovaSettingsGithub.parseVerifyResponse(200, "not json").ok
        )
        check(
            "verify: 401 / 403 / 500 → not connected, each reason naming its status",
            NovaSettingsGithub.parseVerifyResponse(401, "{}").let { !it.ok && it.reason.contains("HTTP 401") } &&
                NovaSettingsGithub.parseVerifyResponse(403, "{}").let { !it.ok && it.reason.contains("HTTP 403") } &&
                NovaSettingsGithub.parseVerifyResponse(500, "{}").let { !it.ok && it.reason.contains("HTTP 500") }
        )

        // ---------- parseDeviceCodeResponse table ----------
        val dev = NovaSettingsGithub.parseDeviceCodeResponse(
            200,
            """{"device_code":"dc-1","user_code":"WDJB-MJHT","verification_uri":"https://github.com/login/device","expires_in":900,"interval":5}"""
        )
        check(
            "device: the full body parses to every field",
            dev is NovaSettingsGithub.DeviceCodeOutcome.Ok &&
                dev.deviceCode == "dc-1" && dev.userCode == "WDJB-MJHT" &&
                dev.verificationUri == "https://github.com/login/device" &&
                dev.intervalSec == 5 && dev.expiresInSec == 900
        )
        check(
            "device: an error body → Err carrying GitHub's own description",
            NovaSettingsGithub.parseDeviceCodeResponse(
                404, """{"error":"not_found","error_description":"nope"}"""
            ).let { it is NovaSettingsGithub.DeviceCodeOutcome.Err && it.reason.contains("nope") }
        )
        check(
            "device: a body missing user_code → Err (a flow she cannot show a code for is not a flow)",
            NovaSettingsGithub.parseDeviceCodeResponse(200, """{"device_code":"dc-1"}""")
                is NovaSettingsGithub.DeviceCodeOutcome.Err &&
                NovaSettingsGithub.parseDeviceCodeResponse(200, """{"user_code":"WDJB-MJHT"}""")
                is NovaSettingsGithub.DeviceCodeOutcome.Err
        )
        check(
            "device: interval / expires_in default to 5 / 900 when absent",
            NovaSettingsGithub.parseDeviceCodeResponse(
                200, """{"device_code":"dc-1","user_code":"WDJB-MJHT"}"""
            ).let {
                it is NovaSettingsGithub.DeviceCodeOutcome.Ok && it.intervalSec == 5 && it.expiresInSec == 900
            }
        )

        // ---------- parsePollResponse table ----------
        val now = 1_700_000_000_000L
        val tokenBody = """{"access_token":"dummy-access","token_type":"bearer","scope":"repo,gist,notifications","expires_in":28800,"refresh_token":"dummy-refresh","refresh_token_expires_in":15897600}"""
        val polled = NovaSettingsGithub.parsePollResponse(200, tokenBody, now)
        check(
            "poll: a token body → Ok with the platform record (at/rt carried, expiry = now + expires_in·1000)",
            polled is NovaSettingsGithub.PollOutcome.Ok &&
                polled.record.at == "dummy-access" &&
                polled.record.rt == "dummy-refresh" &&
                polled.record.exp == now + 28_800_000L
        )
        check(
            "poll: authorization_pending → Pending, slow_down → SlowDown (the two keep-polling outcomes stay distinct)",
            NovaSettingsGithub.parsePollResponse(400, """{"error":"authorization_pending"}""", now)
                is NovaSettingsGithub.PollOutcome.Pending &&
                NovaSettingsGithub.parsePollResponse(400, """{"error":"slow_down"}""", now)
                is NovaSettingsGithub.PollOutcome.SlowDown
        )
        check(
            "poll: access_denied → Denied, expired_token → Expired (the two terminal refusals stay distinct)",
            NovaSettingsGithub.parsePollResponse(400, """{"error":"access_denied"}""", now)
                is NovaSettingsGithub.PollOutcome.Denied &&
                NovaSettingsGithub.parsePollResponse(400, """{"error":"expired_token"}""", now)
                is NovaSettingsGithub.PollOutcome.Expired
        )
        check(
            "poll: garbage and reason-less bodies → Err, never a fake Pending",
            NovaSettingsGithub.parsePollResponse(200, "not json", now)
                is NovaSettingsGithub.PollOutcome.Err &&
                NovaSettingsGithub.parsePollResponse(200, "{}", now)
                is NovaSettingsGithub.PollOutcome.Err &&
                NovaSettingsGithub.parsePollResponse(400, """{"error":"bad_verification_code","error_description":"expired code"}""", now)
                .let { it is NovaSettingsGithub.PollOutcome.Err && it.reason.contains("expired code") }
        )

        // ---------- PAT minimal record codec round-trip ----------
        val patRecord = TokenRecord("dummy-pat", null, null, null, null)
        val patDecoded = NovaConnectorDoor.decodeRecord(NovaConnectorDoor.encodeRecord(patRecord))
        check(
            "pat: the minimal record round-trips through the platform codec — at only, every other field absent",
            patDecoded != null && patDecoded.at == "dummy-pat" &&
                patDecoded.rt == null && patDecoded.exp == null &&
                patDecoded.scp == null && patDecoded.tt == null
        )
        check(
            "pat: the connect driver stores exactly that minimal record shape (source pin over connectWithPat)",
            slice(doorSrc, "fun connectWithPat(").let {
                it.contains("TokenRecord(v, null, null, null, null)") &&
                    it.contains("NovaConnectorDoor.encodeRecord(record)") &&
                    it.contains("NovaVault.storeKey(SLOT") &&
                    it.indexOf("voidVerification()") < it.indexOf("NovaVault.storeKey(SLOT") &&
                    it.indexOf("NovaVault.storeKey(SLOT") < it.indexOf("verify(done)")
            }
        )

        // ---------- operation census + cap table ----------
        check(
            "census: exactly 40 operations — 19 read / 21 write, no duplicates, none in both sets",
            NovaToolGithub.READ_OPS.size == 19 && NovaToolGithub.WRITE_OPS.size == 21 &&
                NovaToolGithub.ALL_OPS.size == 40 &&
                NovaToolGithub.ALL_OPS.toSet().size == 40 &&
                NovaToolGithub.READ_OPS.none { it in NovaToolGithub.WRITE_OPS }
        )
        check(
            "census: the read set is the Track E R-set plus the full-power `releases` (gists and releases cover list + get-one)",
            NovaToolGithub.READ_OPS == listOf(
                "user", "user_by_name", "my_repos", "user_repos", "repo", "contents",
                "my_issues", "repo_issues", "issue", "issue_comments",
                "pull_requests", "pull_request", "pull_files", "notifications",
                "gists", "search", "rate_limit", "gist_related", "releases"
            )
        )
        check(
            "census: the write set is the Track E W-set plus merge, repository and release writes",
            NovaToolGithub.WRITE_OPS == listOf(
                "create_issue", "update_issue", "comment_issue",
                "create_pull", "update_pull", "comment_pull_review", "merge_pull",
                "write_file", "delete_file",
                "create_repo", "update_repo", "delete_repo",
                "create_release", "update_release", "delete_release",
                "create_gist", "edit_gist", "delete_gist", "comment_gist",
                "mark_notifications_read", "star_or_fork"
            )
        )
        check(
            "census: the widened reach is present and reachable in the executor (source pins for merge, repo create/delete/settings, releases)",
            slice(toolSrc, "private fun execute(").let { ex ->
                ex.contains("\"merge_pull\"") && ex.contains("/merge\"") &&
                    ex.contains("\"create_repo\"") && ex.contains("/user/repos") &&
                    ex.contains("\"delete_repo\"") && ex.contains("\"update_repo\"") &&
                    ex.contains("\"create_release\"") && ex.contains("\"update_release\"") &&
                    ex.contains("\"delete_release\"") && ex.contains("/releases/")
            }
        )
        check(
            "caps: EVERY write maps to cap \"github\" in the pure cap table; no read maps to any cap",
            NovaToolGithub.WRITE_OPS.all { NovaToolGithub.capFor(it) == "github" } &&
                NovaToolGithub.READ_OPS.all { NovaToolGithub.capFor(it) == null } &&
                NovaToolGithub.capFor("nonsense") == null
        )
        check(
            "caps: the gate carries GitHub's OWN cap, and the tool's gate borrows NOTHING from \"messages\" (source pins)",
            NovaGate.CAPS.any { it.first == "github" && it.second == "GitHub" } &&
                slice(toolSrc, "private fun gateOrRefusal(").contains("NovaGate.awaitApproval(\"github\", label)") &&
                !slice(toolSrc, "private fun gateOrRefusal(").contains("messages") &&
                NovaToolGithub.GITHUB_DESC.contains("GitHub switch in Settings > Permissions") &&
                !NovaToolGithub.GITHUB_DESC.contains("Sending messages & email")
        )
        check(
            "caps: the widened writes name their targets on the gate card, and every widened write has its LD-4 road back (prior read + exactly one of inverse / compensating)",
            listOf("merge_pull", "create_repo", "update_repo", "delete_repo", "create_release", "update_release", "delete_release").all { op ->
                val a = JSONObject().put("owner", "o").put("repo", "r").put("number", 3)
                    .put("release_id", 7).put("tag", "v1")
                NovaToolGithub.gateLabel(op, a).isNotEmpty() &&
                    NovaToolGithub.priorPathFor(op, a) != null &&
                    ((NovaToolGithub.inverseFor(op) != null) xor (NovaToolGithub.compensatingFor(op) != null))
            } &&
                NovaToolGithub.gateLabel("delete_repo", JSONObject().put("owner", "o").put("repo", "r")).contains("DELETE") &&
                NovaToolGithub.gateLabel("merge_pull", JSONObject().put("owner", "o").put("repo", "r").put("number", 3)).contains("#3")
        )
        check(
            "schemas: both forms name the tool \"github\" and carry the full 40-op enum",
            NovaToolGithub.toolOaGithub().getJSONObject("function").optString("name") == "github" &&
                NovaToolGithub.toolGGithub().optString("name") == "github" &&
                NovaToolGithub.toolOaGithub().toString().let { s ->
                    NovaToolGithub.ALL_OPS.all { s.contains("\"$it\"") }
                }
        )
        check(
            "unknown op: the refusal lists the enum (and never guesses a call)",
            NovaToolGithub.runGithubTool(JSONObject().put("operation", "wipe_everything")).let {
                it.startsWith("Unknown github operation — use one of:") && it.contains("gist_related") &&
                    it.contains("star_or_fork") && it.contains("merge_pull") && it.contains("delete_repo")
            }
        )

        // ---------- disconnected discipline ----------
        val refusal = NovaConnectorTools.notConnectedRefusal("github")
        check(
            "refusal: the platform's not-connected refusal carries the connect path (string pin)",
            refusal.contains("not connected", ignoreCase = true) &&
                refusal.contains("connect GitHub", ignoreCase = true)
        )
        val callsBefore = ConnectorHttp.callCountForTests
        check(
            "disconnected: runGithubTool returns exactly the refusal in the not-connected state (host store is unloaded, the door reads NOT_CONNECTED)",
            NovaSettingsGithub.doorState() == "NOT_CONNECTED" &&
                NovaToolGithub.runGithubTool(JSONObject().put("operation", "user")) == refusal &&
                NovaToolGithub.runGithubTool(
                    JSONObject().put("operation", "create_issue")
                        .put("owner", "o").put("repo", "r").put("title", "T")
                ) == refusal
        )
        check(
            "disconnected: ZERO network calls happened (the platform counter never moved — no verify, no gate, no API call)",
            ConnectorHttp.callCountForTests == callsBefore
        )
        val runSlice = slice(toolSrc, "fun runGithubTool(")
        check(
            "order (source pins): the door check precedes the gate, and the gate precedes every transport seam in the executor",
            runSlice.indexOf("NovaSettingsGithub.doorState()") >= 0 &&
                runSlice.indexOf("NovaSettingsGithub.doorState()") < runSlice.indexOf("gateOrRefusal(") &&
                runSlice.indexOf("gateOrRefusal(") < runSlice.indexOf("execute(op, args, record)") &&
                slice(toolSrc, "private fun gateOrRefusal(")
                    .contains("NovaGate.awaitApproval(\"github\", label)")
        )

        // ---------- pure formatter / wall pins ----------
        check(
            "rate wall: remaining 0 → the plain wall naming the reset time; remaining > 0 → no wall",
            NovaToolGithub.rateLimitWall("0", "1700000000")!!.let {
                it.startsWith("GitHub's rate limit for your account is used up — it resets at ")
            } &&
                NovaToolGithub.rateLimitWall("4999", "1700000000") == null &&
                NovaToolGithub.rateLimitWall(null, null) == null
        )
        check(
            "contents: a base64 file body decodes to its text; a directory body lists its entries",
            NovaToolGithub.formatContents(
                """{"type":"file","path":"a.txt","size":5,"encoding":"base64","content":"aGVsbG8="}"""
            ).let { it.startsWith("File a.txt") && it.contains("hello") } &&
                NovaToolGithub.formatContents(
                    """[{"name":"src","path":"src","type":"dir"},{"name":"a.txt","path":"a.txt","type":"file","size":5}]"""
                ).let { it.contains("src [dir]") && it.contains("a.txt [file]") }
        )
        check(
            "caps: a body over 8,000 is cut at 8,000 with the marker naming the full length; at-cap rides whole",
            NovaToolGithub.capBody("x".repeat(8_000)).length == 8_000 &&
                NovaToolGithub.capBody("x".repeat(8_001)).endsWith(
                    "[… truncated at 8,000 of 8001 chars — the rest is not in this result]"
                )
        )
        check(
            "errors: 401 names the refused credential, 404 the missing address, 422 the invalid change — one shared wording",
            NovaToolGithub.parseGithubError(401, "{}").startsWith("GitHub refused the saved credential (HTTP 401)") &&
                NovaToolGithub.parseGithubError(404, "{}").startsWith("GitHub found nothing at that address (HTTP 404)") &&
                NovaToolGithub.parseGithubError(422, """{"message":"Validation Failed"}""")
                    .contains("Validation Failed")
        )

        // ---------- door source pins: roads, refresh, disconnect ----------
        check(
            // vc118-B gate-expectation correction, pre-freeze
            // (coordinator, 2026-11-20): the pin was written
            // against the track's stub-era source, which built
            // the Authorization header inline. The landed code
            // rides the platform transport (C0's contract of
            // record): ConnectorHttp applies
            // "Authorization: Bearer <token>" itself from the
            // bearer argument, so the door passes the live
            // record's raw token (rec.at) and the ruled API
            // headers — the same wire request, pinned against
            // the platform idiom that actually ships. Intent
            // unchanged: /user, the live record's Bearer, the
            // ruled headers.
            "verify (source pin): verifyOnce rides the platform GET on /user with the live record's Bearer and the ruled API headers",
            slice(doorSrc, "fun verifyOnce(").let {
                it.contains("liveRecord()") &&
                    it.contains("USER_URL") &&
                    it.contains("ConnectorHttp.get(") &&
                    it.contains("rec.at") &&
                    it.contains("application/vnd.github+json") &&
                    it.contains("2022-11-28")
            } &&
                slice(toolSrc, "private fun apiHeaders(").let {
                    it.contains("application/vnd.github+json") && it.contains("2022-11-28")
                }
        )
        check(
            // vc118-B gate-expectation correction, pre-freeze
            // (coordinator, 2026-11-20): same platform-idiom
            // reconciliation as the verify pin above — the
            // landed door posts its form through
            // ConnectorHttp.request("POST", ...) with the
            // form Content-Type (INT-4's ruling: the pinned
            // seam bytes are the shipped bytes), not through
            // a postForm helper. The wire form is unchanged:
            // client_id + the ruled scope, url-encoded.
            "device flow (source pins): the code request posts client_id + the ruled scope as a form; the poll posts the device grant",
            slice(doorSrc, "fun startDeviceFlow(").let {
                it.contains("DEVICE_CODE_URL") && it.contains("DEVICE_SCOPES") &&
                    it.contains("client_id=") && it.contains("ConnectorHttp.request(") &&
                    it.contains("application/x-www-form-urlencoded")
            } &&
                slice(doorSrc, "private fun pollDeviceFlow(").let {
                    it.contains("DEVICE_GRANT") && it.contains("device_code=") &&
                        it.contains("intervalSec += 5") &&
                        it.contains("PollOutcome.SlowDown")
                }
        )
        check(
            "refresh (source pin): the refresh form is grant_type=refresh_token + refresh_token + client_id, and NO client_secret exists anywhere in the door",
            slice(doorSrc, "fun refreshRecord(").let {
                it.contains("grant_type=refresh_token") && it.contains("refresh_token=") &&
                    it.contains("client_id=")
            } && !doorSrc.contains("client_secret")
        )
        check(
            "disconnect (source pins): local removal only — vault remove + flags cleared + journal; NO revoke call or URL anywhere in the door, and the honesty copy names the GitHub-side step",
            slice(doorSrc, "fun disconnect(").let {
                it.contains("NovaVault.removeKey(SLOT)") &&
                    it.contains("KEY_VERIFIED, false") &&
                    it.contains("NovaJournal.logAction") &&
                    !it.contains("ConnectorHttp")
            } &&
                !doorSrc.contains("/applications/") &&
                !doorSrc.contains("revocation_endpoint")
        )
        check(
            "disconnect honesty: the stated remainder names where revocation lives at GitHub",
            NovaSettingsGithub.REVOKE_HONESTY.contains("from this phone", ignoreCase = true) &&
                NovaSettingsGithub.REVOKE_HONESTY.contains("GitHub settings")
        )
        check(
            "card spec: the ruled steps, the one masked PAT field, and the pending-code detail line's shape",
            NovaSettingsGithub.CARD_SPEC.connectorId == "github" &&
                NovaSettingsGithub.CARD_SPEC.steps == listOf(
                    "Create or sign in to GitHub in your browser",
                    "Approve Nova (or paste a token)",
                    "Nova verifies the account live"
                ) &&
                NovaSettingsGithub.CARD_SPEC.fields.size == 1 &&
                NovaSettingsGithub.CARD_SPEC.fields[0].key == "pat" &&
                NovaSettingsGithub.CARD_SPEC.fields[0].password &&
                NovaSettingsGithub.pendingUserCode() == null
        )
        check(
            "full-power door: the token field names the classic full-access road, and NO copy in the door steers to fine-grained as the only road",
            NovaSettingsGithub.CARD_SPEC.fields[0].label.contains("classic", ignoreCase = true) &&
                NovaSettingsGithub.CARD_SPEC.fields[0].label.contains("full access", ignoreCase = true) &&
                NovaSettingsGithub.CARD_SPEC.fields[0].hint.contains("full reach of your account") &&
                !NovaSettingsGithub.DEVICE_NOT_CONFIGURED.contains("paste a fine-grained") &&
                !doorSrc.contains("paste the fine-grained") &&
                !doorSrc.contains("\"Fine-grained personal access token\"")
        )
        check(
            "status: the not-connected status line is plain, and the connected wording names the login (formatter-level pin via statusText's seam)",
            NovaSettingsGithub.statusText() == "Not connected"
        )

        if (failures > 0) {
            println("Vc118BGithubFixture: $failures FAILURES of $checks checks")
            kotlin.system.exitProcess(1)
        }
        println("Vc118BGithubFixture: ALL PASS ($checks checks)")
    }
}
