package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Vc118BDropboxFixture — host proof for vc118-B Track C4 (the
 * Dropbox door + tool; design INSPECTION-AND-DESIGN.md §5.4 +
 * track-e-roads §4): NovaSettingsDropbox + NovaToolDropbox
 * over the C0 connector platform.
 *
 * What is pinned here:
 *  - THE pin of the track: OAUTH_SPEC carries
 *    token_access_type=offline in its extra authorize params
 *    (without it Dropbox issues no refresh token and the
 *    connection dies in ~4 hours), plus the authorize/token
 *    URLs, the scope string and the slot id — as values AND
 *    as a source pin on the door.
 *  - parseVerifyResponse truth table: 2xx naming
 *    name.display_name → connected with that identity; 2xx
 *    naming only an email → connected with the email; 2xx
 *    naming neither → not connected; non-2xx → not
 *    connected with the status named; malformed body → not
 *    connected.
 *  - The Dropbox-API-Arg header builder: ASCII passes
 *    through byte-exact; non-ASCII escapes as \uXXXX per
 *    Dropbox's rule (accented char, surrogate pair, control
 *    char tables).
 *  - The operation census: exactly 21 operations, 10 read /
 *    11 write, wire names exactly Track E §4.4's set; and
 *    the gate cap table exactly as designed (downloads for
 *    download/thumbnail, sharing for upload/create_shared_
 *    link/share_folder/file_request_create, messages for
 *    delete, ungated organisation ops null).
 *  - The refresh body shape: grant_type=refresh_token +
 *    refresh_token + client_id, URL-encoded, and NO secret
 *    anywhere in it — and a source pin that the door file
 *    never names a client secret at all.
 *  - The list_folder parser over fabricated JSON: entries
 *    (tag/name/path/size), cursor and has_more extraction,
 *    the 50-entry cap behaviour (60 fabricated entries →
 *    50 shown + cut named; shouldContinue stops at the cap),
 *    and the error shapes: path/not_found reads "not
 *    there", error_summary surfaces plainly, the
 *    shared-link-already-exists note rides its summary.
 *  - Discipline source pins: runDropboxTool reads the door
 *    state and returns the platform not-connected refusal
 *    BEFORE the gate, and the gate BEFORE the operation
 *    dispatch; the over-150MB upload refusal names the
 *    upload-session road as not built.
 *
 * Live proof is NOT discharged by this fixture: a real
 * Dropbox sign-in (browser PKCE + offline grant), one read
 * and one write per operation family on device, the gates
 * live on Ask/Never, and a download landing byte-exact
 * under Downloads/Nova all remain DEVICE PROOF PENDING.
 *
 * Usage: Vc118BDropboxFixture <tempdir> <treeRoot>
 */
object Vc118BDropboxFixture {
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
        val next = Regex("""\n    (private fun|fun|const val|val|data class|enum class|@Volatile) """).find(rest)
        return if (next != null) src.substring(start, start + decl.length + next.range.first) else src.substring(start)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        val tree = if (args.size > 1) File(args[1]) else File(".")
        val srcDir = File(tree, "project/src/com/nova/agent")
        val doorSrc = File(srcDir, "NovaSettingsDropbox.kt").readText(Charsets.UTF_8)
        val toolSrc = File(srcDir, "NovaToolDropbox.kt").readText(Charsets.UTF_8)

        // ---------- identity constants ----------
        check(
            "door: slot + settings keys are the platform names",
            NovaSettingsDropbox.SLOT == "dropbox" &&
                NovaSettingsDropbox.KEY_VERIFIED == "dropboxVerified" &&
                NovaSettingsDropbox.KEY_IDENTITY == "dropboxIdentity"
        )

        // ---------- THE pin: offline access on the spec ----------
        val spec = NovaSettingsDropbox.OAUTH_SPEC
        check(
            "oauth: OAUTH_SPEC carries token_access_type=offline (no refresh token exists without it)",
            spec.extraAuthorizeParams["token_access_type"] == "offline"
        )
        check(
            "oauth: authorize + token URLs are Dropbox's own",
            spec.authorizeUrl == "https://www.dropbox.com/oauth2/authorize" &&
                spec.tokenUrl == "https://api.dropboxapi.com/oauth2/token" &&
                NovaSettingsDropbox.AUTHORIZE_URL == spec.authorizeUrl &&
                NovaSettingsDropbox.TOKEN_URL == spec.tokenUrl
        )
        check(
            "oauth: the scope string is the designed set, and the spec is for this door",
            spec.scopes == "account_info.read files.metadata.read files.content.read files.content.write sharing.read sharing.write file_requests.write" &&
                spec.connectorId == "dropbox"
        )
        check(
            "oauth: the offline pin also stands in the door source (a value-only drift cannot slip it)",
            doorSrc.contains("\"token_access_type\" to \"offline\"")
        )
        check(
            "oauth: the card spec is this door's, in the platform idiom",
            NovaSettingsDropbox.CARD_SPEC.connectorId == "dropbox" &&
                NovaSettingsDropbox.CARD_SPEC.title == "Dropbox"
        )

        // ---------- verify truth table ----------
        val named = NovaSettingsDropbox.parseVerifyResponse(
            200, """{"account_id":"dbid:AA1","name":{"given_name":"Sam","surname":"Lee","display_name":"Sam Lee"},"email":"sam@example.com","account_type":{".tag":"basic"}}"""
        )
        check(
            "verify: 2xx naming display_name connects with that identity",
            named.ok && named.identity == "Sam Lee"
        )
        val emailOnly = NovaSettingsDropbox.parseVerifyResponse(200, """{"account_id":"dbid:AA2","email":"only@example.com"}""")
        check(
            "verify: 2xx naming only an email connects with the email",
            emailOnly.ok && emailOnly.identity == "only@example.com"
        )
        check(
            "verify: 2xx naming no account is not connected",
            !NovaSettingsDropbox.parseVerifyResponse(200, """{"account_id":"dbid:AA3"}""").ok
        )
        check(
            "verify: a malformed 2xx body is not connected",
            !NovaSettingsDropbox.parseVerifyResponse(200, "not json at all").ok
        )
        val refused = NovaSettingsDropbox.parseVerifyResponse(401, """{"error_summary":"invalid_access_token/"}""")
        check(
            "verify: non-2xx is not connected and names the status",
            !refused.ok && refused.reason.contains("401")
        )

        // ---------- Dropbox-API-Arg header builder ----------
        check(
            "api-arg: plain ASCII passes through byte-exact",
            NovaToolDropbox.apiArgHeader("""{"path":"/Photos/cat.jpg"}""") == """{"path":"/Photos/cat.jpg"}"""
        )
        check(
            "api-arg: a non-ASCII char escapes as \\uXXXX (Dropbox's header rule)",
            NovaToolDropbox.apiArgHeader("""{"path":"/café"}""") == """{"path":"/caf\u00e9"}"""
        )
        check(
            "api-arg: a surrogate pair escapes per UTF-16 unit",
            NovaToolDropbox.apiArgHeader("{\"path\":\"/😀\"}") == "{\"path\":\"/\\ud83d\\ude00\"}"
        )
        check(
            "api-arg: a control char escapes too",
            NovaToolDropbox.apiArgHeader("a\nb") == "a\\u000ab"
        )
        check(
            "api-arg: the JSONObject overload builds the same header",
            NovaToolDropbox.apiArgHeader(JSONObject().put("path", "/café")) ==
                NovaToolDropbox.apiArgHeader("""{"path":"/café"}""")
        )

        // ---------- operation census (Track E §4.4: 10 read / 11 write) ----------
        check(
            "census: exactly 21 operations",
            NovaToolDropbox.ALL_OPS.size == 21
        )
        check(
            "census: exactly 10 read / 11 write",
            NovaToolDropbox.READ_OPS.size == 10 && NovaToolDropbox.WRITE_OPS.size == 11
        )
        check(
            "census: the read wire names are Track E §4.4's read set",
            NovaToolDropbox.READ_OPS.map { it.wire }.toSet() == setOf(
                "list_folder", "metadata", "download", "temporary_link", "search",
                "account", "space_usage", "shared_links", "shared_folders", "thumbnail"
            )
        )
        check(
            "census: the write wire names are Track E §4.4's write set",
            NovaToolDropbox.WRITE_OPS.map { it.wire }.toSet() == setOf(
                "upload", "create_folder", "move", "copy", "delete", "create_shared_link",
                "modify_shared_link", "revoke_shared_link", "share_folder", "file_request_create", "restore"
            )
        )
        check(
            "census: every wire name resolves back to its op, and a hallucinated one resolves to nothing",
            NovaToolDropbox.ALL_OPS.all { NovaToolDropbox.Op.fromWire(it.wire) == it } &&
                NovaToolDropbox.Op.fromWire("obliterate") == null
        )

        // ---------- gate cap table ----------
        val expectedCaps = mapOf(
            "list_folder" to null, "metadata" to null, "download" to "downloads",
            "temporary_link" to null, "search" to null, "account" to null,
            "space_usage" to null, "shared_links" to null, "shared_folders" to null,
            "thumbnail" to "downloads",
            "upload" to "sharing", "create_folder" to null, "move" to null, "copy" to null,
            "delete" to "messages", "create_shared_link" to "sharing",
            "modify_shared_link" to null, "revoke_shared_link" to null, "share_folder" to "sharing",
            "file_request_create" to "sharing", "restore" to null
        )
        check(
            "gates: the cap table is exactly the designed table, all 21 ops present",
            NovaToolDropbox.GATE_TABLE.size == 21 &&
                NovaToolDropbox.ALL_OPS.all { op -> NovaToolDropbox.gateCapFor(op) == expectedCaps[op.wire] }
        )

        // ---------- refresh body shape (no secret) ----------
        val form = NovaSettingsDropbox.buildRefreshForm("rt token/with+chars", "appkey123")
        check(
            "refresh: the form carries grant_type + refresh_token + client_id, URL-encoded",
            form.startsWith("grant_type=refresh_token&refresh_token=") &&
                form.contains("rt+token%2Fwith%2Bchars") &&
                form.endsWith("&client_id=appkey123")
        )
        check(
            "refresh: no secret rides the refresh form",
            !form.contains("secret", ignoreCase = true)
        )
        check(
            "refresh: the door source never names a client secret at all (PKCE-originated tokens only)",
            !doorSrc.contains("client_secret")
        )

        // ---------- list_folder parser + cap behaviour ----------
        val pageBody = JSONObject()
            .put(
                "entries", JSONArray()
                    .put(JSONObject().put(".tag", "folder").put("name", "Photos").put("path_display", "/Photos").put("id", "id:fold"))
                    .put(JSONObject().put(".tag", "file").put("name", "cat.jpg").put("path_display", "/Photos/cat.jpg").put("size", 2048).put("rev", "5f2a").put("id", "id:file"))
            )
            .put("cursor", "CURSOR123")
            .put("has_more", true)
            .toString()
        val page = NovaToolDropbox.parseListFolder(200, pageBody)
        check(
            "list: entries, cursor and has_more are extracted from a fabricated page",
            page.ok && page.entries.size == 2 &&
                page.entries[0].tag == "folder" && page.entries[0].name == "Photos" &&
                page.entries[1].tag == "file" && page.entries[1].sizeBytes == 2048L &&
                page.entries[1].rev == "5f2a" &&
                page.cursor == "CURSOR123" && page.hasMore
        )
        val bigEntries = (1..60).map {
            NovaToolDropbox.Entry("file", "f$it.txt", "/f$it.txt", "id:$it", 10L, "", "")
        }
        val (shown, cut) = NovaToolDropbox.cappedEntries(bigEntries, hasMore = false)
        check(
            "list: 60 entries cap at 50 shown with the cut named",
            shown.size == NovaToolDropbox.LIST_CAP && cut && NovaToolDropbox.LIST_CAP == 50
        )
        val (shownSmall, cutSmall) = NovaToolDropbox.cappedEntries(bigEntries.take(3), hasMore = false)
        check(
            "list: a short complete page is shown whole with no cut",
            shownSmall.size == 3 && !cutSmall
        )
        check(
            "list: a short page with has_more still names the cut",
            NovaToolDropbox.cappedEntries(bigEntries.take(3), hasMore = true).second
        )
        check(
            "list: paging continues only while more pages exist AND the cap is unreached",
            NovaToolDropbox.shouldContinue(10, true) &&
                !NovaToolDropbox.shouldContinue(50, true) &&
                !NovaToolDropbox.shouldContinue(10, false)
        )
        check(
            "list: a failed page parses to the plain Dropbox reason, not entries",
            !NovaToolDropbox.parseListFolder(409, """{"error_summary":"path/not_found/","error":{".tag":"path","path":{".tag":"not_found"}}}""").ok
        )

        // ---------- error shapes ----------
        val notFound = NovaToolDropbox.parseDropboxError(
            409, """{"error_summary":"path/not_found/","error":{".tag":"path","path":{".tag":"not_found"}}}"""
        )
        check(
            "errors: path/not_found reads as not there",
            notFound.contains("not there") && notFound.contains("path/not_found")
        )
        val summary = NovaToolDropbox.parseDropboxError(
            409, """{"error_summary":"path/conflict/file/","error":{".tag":"path","path":{".tag":"conflict"}}}"""
        )
        check(
            "errors: another error_summary surfaces plainly with its status",
            summary.contains("409") && summary.contains("path/conflict/file/")
        )
        check(
            "errors: shared_link_already_exists gains the list-it note",
            NovaToolDropbox.parseDropboxError(
                409, """{"error_summary":"shared_link_already_exists/","error":{".tag":"shared_link_already_exists"}}"""
            ).contains("shared_links can list it")
        )

        // ---------- small pure helpers ----------
        check(
            "helpers: humanBytes + safeFileName behave",
            NovaToolDropbox.humanBytes(512) == "512 B" &&
                NovaToolDropbox.humanBytes(2048) == "2 KB" &&
                NovaToolDropbox.safeFileName("/a/b/cat.jpg") == "cat.jpg" &&
                NovaToolDropbox.safeFileName("") == "dropbox-file" &&
                NovaToolDropbox.safeFileName("/a/b/") == "dropbox-file"
        )

        // ---------- discipline source pins ----------
        val runSlice = slice(toolSrc, "fun runDropboxTool(args: JSONObject): String {")
        check(
            "discipline: runDropboxTool is present to pin",
            runSlice.isNotEmpty()
        )
        check(
            "discipline: not-connected refusal precedes the gate, and the gate precedes dispatch (zero network while disconnected)",
            runSlice.indexOf("doorState()") >= 0 &&
                runSlice.indexOf("notConnectedRefusal") > runSlice.indexOf("doorState()") &&
                runSlice.indexOf("gateOrRefusal") > runSlice.indexOf("notConnectedRefusal") &&
                runSlice.indexOf("when (op)") > runSlice.indexOf("gateOrRefusal")
        )
        check(
            "discipline: the over-limit upload refusal names the session road as not built",
            toolSrc.contains("upload-session road") && toolSrc.contains("is not built in this version") &&
                toolSrc.contains("UPLOAD_SINGLE_SHOT_MAX")
        )
        check(
            "discipline: the door's page states the Full-Dropbox truth where the user connects",
            doorSrc.contains("WHOLE Dropbox") && doorSrc.contains("not one app folder")
        )
        check(
            "discipline: disconnect names the honest remainder (revoke at Dropbox itself)",
            doorSrc.contains("dropbox.com/account/security")
        )

        if (failures > 0) {
            println("Vc118BDropboxFixture: $failures FAILURES of $checks checks")
            kotlin.system.exitProcess(1)
        }
        println("Vc118BDropboxFixture: ALL PASS ($checks checks)")
    }
}
