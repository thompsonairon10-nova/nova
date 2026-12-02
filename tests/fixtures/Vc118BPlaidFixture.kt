package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * Vc118BPlaidFixture — host proof for vc118-B Track C2 (the
 * Plaid / Finance connector; design INSPECTION-AND-DESIGN.md
 * §5.2 + Track E §2): NovaSettingsPlaid (the door) +
 * NovaToolPlaid (the tool) over the C0 platform contract.
 *
 * What is pinned here:
 *  - The packed record codec: round-trips (credentials only;
 *    credentials + Items; an Item's sync cursor preserved);
 *    garbage / wrong-v / missing-secret / unlisted-env all
 *    decode to NO credential.
 *  - The secret never appears in any status or identity
 *    string the door produces: every statusLine shape and
 *    the verify identity are checked against a marker string
 *    standing in the secret's place. (The marker is a test
 *    string, not a credential — no credential value exists
 *    in this fixture or anywhere in the track.)
 *  - parsePlaidVerify's truth table: 2xx + institutions
 *    array → connected with the env identity;
 *    INVALID_API_KEYS → the rejection reason; a named 4xx
 *    error → its error_code; 5xx → the service-problem
 *    reason; 2xx without the array / malformed → not
 *    connected.
 *  - The operation census: exactly 20 operations, 13 read /
 *    7 action, from NovaToolPlaid.OP_TABLE — and the
 *    money-movement absence pin: no operation name or
 *    endpoint in the table contains transfer / payment /
 *    pay (case-insensitive). Plaid here moves NO money.
 *  - item_remove is the ONLY gated operation, and source
 *    pins hold the gate before the call; the sync cursor
 *    advances only through the success path.
 *  - Env validation: the pure host builder answers only
 *    sandbox / production — anything else builds no URL.
 *  - The Hosted Link legs: the link-token body shape
 *    (hosted_link present, the pinned fields), the
 *    /link/token/get public-token extraction (results shape,
 *    on_success fallback, unfinished session → none).
 *  - Not connected: the tool returns the platform
 *    not-connected refusal (its state check precedes every
 *    network call by source pin).
 *
 * Live proof is NOT discharged by this fixture: a real
 * Plaid developer account verifying live, a real Hosted
 * Link round-trip and a real Item read remain DEVICE PROOF
 * PENDING.
 *
 * Usage: Vc118BPlaidFixture <tempdir> <treeRoot>
 */
object Vc118BPlaidFixture {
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
        val doorSrc = File(srcDir, "NovaSettingsPlaid.kt").readText(Charsets.UTF_8)
        val toolSrc = File(srcDir, "NovaToolPlaid.kt").readText(Charsets.UTF_8)

        val marker = "FIXTURE_SECRET_MARKER"

        // ---------- the packed record codec ----------
        val credsOnly = NovaSettingsPlaid.PlaidRecord("cid-fixture", marker, "sandbox", emptyList())
        check(
            "codec: credentials-only record round-trips",
            NovaSettingsPlaid.decodeRecord(NovaSettingsPlaid.encodeRecord(credsOnly)) == credsOnly
        )
        val withItems = NovaSettingsPlaid.PlaidRecord(
            "cid-fixture", marker, "production",
            listOf(
                NovaSettingsPlaid.PlaidItem("at-1", "item-1", "First Bank", "cursor-abc"),
                NovaSettingsPlaid.PlaidItem("at-2", "item-2", "", "")
            )
        )
        val roundTripped = NovaSettingsPlaid.decodeRecord(NovaSettingsPlaid.encodeRecord(withItems))
        check(
            "codec: credentials + Items round-trip, institution names kept",
            roundTripped == withItems
        )
        check(
            "codec: an Item's sync cursor is preserved through the round-trip",
            roundTripped?.items?.firstOrNull { it.itemId == "item-1" }?.cursor == "cursor-abc"
        )
        check(
            "codec: garbage decodes to no credential",
            NovaSettingsPlaid.decodeRecord("not json at all") == null &&
                NovaSettingsPlaid.decodeRecord("") == null &&
                NovaSettingsPlaid.decodeRecord("{}") == null
        )
        check(
            "codec: wrong version decodes to no credential",
            NovaSettingsPlaid.decodeRecord("""{"v":2,"clientId":"c","secret":"s","env":"sandbox","items":[]}""") == null
        )
        check(
            "codec: missing secret / blank clientId decodes to no credential",
            NovaSettingsPlaid.decodeRecord("""{"v":1,"clientId":"c","env":"sandbox","items":[]}""") == null &&
                NovaSettingsPlaid.decodeRecord("""{"v":1,"clientId":"","secret":"s","env":"sandbox","items":[]}""") == null
        )
        check(
            "codec: an unlisted env decodes to no credential",
            NovaSettingsPlaid.decodeRecord("""{"v":1,"clientId":"c","secret":"s","env":"development","items":[]}""") == null
        )
        check(
            "codec: an Item entry missing its token is dropped, never invented",
            NovaSettingsPlaid.decodeRecord("""{"v":1,"clientId":"c","secret":"s","env":"sandbox","items":[{"item":"item-x","inst":"Bank"}]}""")
                ?.items?.isEmpty() == true
        )
        check(
            "codec: addItem / removeItem / updateItemCursor are exact",
            NovaSettingsPlaid.addItem(credsOnly, NovaSettingsPlaid.PlaidItem("at", "i1", "B")).items.size == 1 &&
                NovaSettingsPlaid.removeItem(withItems, "item-1").items.map { it.itemId } == listOf("item-2") &&
                NovaSettingsPlaid.updateItemCursor(withItems, "item-2", "cur-9").items.first { it.itemId == "item-2" }.cursor == "cur-9" &&
                NovaSettingsPlaid.updateItemCursor(withItems, "item-2", "cur-9").items.first { it.itemId == "item-1" }.cursor == "cursor-abc"
        )

        // ---------- the secret never surfaces ----------
        val verifyOk = NovaSettingsPlaid.parsePlaidVerify(200, """{"institutions":[{"institution_id":"ins_1","name":"First Bank"}]}""", "sandbox")
        val statusShapes = listOf(
            NovaSettingsPlaid.statusLine("CONNECTED", verifyOk.identity, 0),
            NovaSettingsPlaid.statusLine("CONNECTED", verifyOk.identity, 1),
            NovaSettingsPlaid.statusLine("CONNECTED", verifyOk.identity, 3),
            NovaSettingsPlaid.statusLine("KEY_SAVED", "", 0),
            NovaSettingsPlaid.statusLine("NOT_CONNECTED", "", 0),
            verifyOk.identity,
            NovaSettingsPlaid.parsePlaidVerify(400, """{"error_code":"INVALID_API_KEYS","error_message":"x"}""", "sandbox").reason,
            NovaToolPlaid.PLAID_DESC
        )
        check(
            "leak: the secret marker appears in NO status, identity or description string the door/tool produce",
            statusShapes.none { it.contains(marker) }
        )
        check(
            "status: the connected shape names the identity and the linked-bank count",
            NovaSettingsPlaid.statusLine("CONNECTED", "Plaid developer account (sandbox)", 2) ==
                "Connected — Plaid developer account (sandbox) (verified with Plaid). 2 banks linked." &&
                NovaSettingsPlaid.statusLine("KEY_SAVED", "", 0) == "Plaid credentials saved — not verified yet" &&
                NovaSettingsPlaid.statusLine("NOT_CONNECTED", "", 0) == "Not connected"
        )

        // ---------- parsePlaidVerify truth table ----------
        check(
            "verify: 2xx with an institutions array connects, identity names the env",
            verifyOk.ok && verifyOk.identity == "Plaid developer account (sandbox)"
        )
        check(
            "verify: 2xx with an EMPTY institutions array still connects (the array is the truth, not its size)",
            NovaSettingsPlaid.parsePlaidVerify(200, """{"institutions":[]}""", "production").let {
                it.ok && it.identity == "Plaid developer account (production)"
            }
        )
        val badKeys = NovaSettingsPlaid.parsePlaidVerify(
            400,
            """{"error_type":"API_ERROR","error_code":"INVALID_API_KEYS","error_message":"invalid api keys"}""",
            "sandbox"
        )
        check(
            "verify: INVALID_API_KEYS reads as Plaid rejected those credentials",
            !badKeys.ok && badKeys.reason.contains("Plaid rejected those credentials") && badKeys.reason.contains("INVALID_API_KEYS")
        )
        val namedErr = NovaSettingsPlaid.parsePlaidVerify(
            400,
            """{"error_code":"INVALID_FIELD","error_message":"query is required"}""",
            "sandbox"
        )
        check(
            "verify: a named 4xx error surfaces its error_code and message",
            !namedErr.ok && namedErr.reason.contains("INVALID_FIELD") && namedErr.reason.contains("query is required")
        )
        val fivexx = NovaSettingsPlaid.parsePlaidVerify(503, """{"error_code":"INTERNAL_SERVER_ERROR","error_message":"boom"}""", "sandbox")
        check(
            "verify: 5xx reads as Plaid's service having a problem",
            !fivexx.ok && fivexx.reason.contains("HTTP 503") && fivexx.reason.contains("service had a problem")
        )
        check(
            "verify: 2xx without the institutions array / malformed body is not connected",
            !NovaSettingsPlaid.parsePlaidVerify(200, """{"request_id":"r1"}""", "sandbox").ok &&
                !NovaSettingsPlaid.parsePlaidVerify(200, "not json", "sandbox").ok &&
                !NovaSettingsPlaid.parsePlaidVerify(401, "", "sandbox").ok
        )
        check(
            "verify body: the documented search shape (query + country_codes, credentials in headers only)",
            NovaSettingsPlaid.buildVerifyBody().let {
                it.optString("query") == "bank" &&
                    it.optJSONArray("country_codes")?.optString(0) == "US" &&
                    !it.has("secret") && !it.has("client_id")
            } &&
                NovaSettingsPlaid.plaidHeaders(credsOnly).keys == setOf("PLAID-CLIENT-ID", "PLAID-SECRET")
        )

        // ---------- env validation: only sandbox|production reach a URL ----------
        check(
            "env: the host builder answers exactly the two documented environments",
            NovaSettingsPlaid.plaidHost("sandbox") == "https://sandbox.plaid.com" &&
                NovaSettingsPlaid.plaidHost("production") == "https://production.plaid.com" &&
                NovaSettingsPlaid.plaidHost("development") == "" &&
                NovaSettingsPlaid.plaidHost("Sandbox") == "" &&
                NovaSettingsPlaid.plaidHost("") == ""
        )
        check(
            "env: an invalid env builds NO url; a valid one builds the endpoint url",
            NovaSettingsPlaid.plaidUrl("development", "/institutions/search") == "" &&
                NovaSettingsPlaid.plaidUrl("sandbox", "/institutions/search") == "https://sandbox.plaid.com/institutions/search"
        )
        check(
            "env: connectWithCreds validates the env before any store (source pin)",
            slice(doorSrc, "fun connectWithCreds").let {
                val envAt = it.indexOf("e !in ENVS")
                val storeAt = it.indexOf("saveRecord(")
                envAt >= 0 && storeAt > envAt
            }
        )

        // ---------- operation census + the money-movement absence ----------
        check(
            "census: exactly 20 operations",
            NovaToolPlaid.OP_TABLE.size == 20
        )
        check(
            "census: exactly 13 read / 7 action, the task-pinned names in order",
            NovaToolPlaid.READ_OPS == listOf(
                "accounts", "balances", "transactions_sync", "transactions_get", "recurring",
                "auth", "identity", "liabilities", "investments_holdings", "investments_transactions",
                "statements_list", "item", "institutions_search"
            ) && NovaToolPlaid.ACTION_OPS == listOf(
                "link_start", "link_exchange", "transactions_refresh", "investments_refresh",
                "statements_refresh", "webhook_update", "item_remove"
            )
        )
        check(
            "census: ZERO money movement — no operation name or endpoint contains transfer / payment / pay",
            NovaToolPlaid.OP_TABLE.none { op ->
                val hay = (op.name + " " + op.endpoint).lowercase()
                hay.contains("transfer") || hay.contains("payment") || hay.contains("pay")
            }
        )
        check(
            "gate: item_remove is the ONLY operation mapped to a gate cap, and it is the messages cap",
            NovaToolPlaid.OP_TABLE.filter { it.gateCap != null }.map { it.name } == listOf("item_remove") &&
                NovaToolPlaid.opSpec("item_remove")?.gateCap == "messages"
        )
        check(
            "gate: the approval is awaited BEFORE the remove call, with the pinned label (source pins)",
            slice(toolSrc, "private fun runItemRemove").let {
                val gateAt = it.indexOf("gateOrRefusal(\"Remove this bank connection at Plaid\")")
                val callAt = it.indexOf("callPlaid(")
                gateAt >= 0 && callAt > gateAt
            } && slice(toolSrc, "private fun gateOrRefusal").contains("NovaGate.awaitApproval(\"messages\", label)")
        )
        check(
            "wording: the no-money-movement truth is the tool description's first line and stands in the door's first copy",
            NovaToolPlaid.PLAID_DESC.startsWith("Plaid — Finance") &&
                NovaToolPlaid.PLAID_DESC.contains("moves NO money") &&
                doorSrc.contains("Plaid here reads accounts and moves NO money")
        )

        // ---------- Hosted Link legs ----------
        val linkBody = NovaToolPlaid.buildLinkTokenBody("user-fixture-1")
        check(
            "link_start body: the pinned shape (client_name, language, country, user, products, android package, hosted_link)",
            linkBody.optString("client_name") == "Nova" &&
                linkBody.optString("language") == "en" &&
                linkBody.optJSONArray("country_codes")?.optString(0) == "US" &&
                linkBody.optJSONObject("user")?.optString("client_user_id") == "user-fixture-1" &&
                linkBody.optJSONArray("products")?.optString(0) == "transactions" &&
                linkBody.optString("android_package_name") == "com.nova.agent" &&
                linkBody.has("hosted_link")
        )
        check(
            "link_start parse: the hosted_link_url and link_token are read from the response",
            NovaToolPlaid.parseLinkStart(200, """{"link_token":"link-sandbox-x","hosted_link_url":"https://secure.plaid.com/hl/abc","expiration":"2026-01-01T00:00:00Z"}""").let {
                it.ok && it.hostedLinkUrl == "https://secure.plaid.com/hl/abc" && it.linkToken == "link-sandbox-x"
            } && !NovaToolPlaid.parseLinkStart(200, """{"link_token":"link-sandbox-x"}""").ok &&
                !NovaToolPlaid.parseLinkStart(400, """{"error_code":"INVALID_FIELD","error_message":"bad"}""").ok
        )
        check(
            "link retrieval: /link/token/get results shape yields the public token",
            NovaToolPlaid.parseLinkTokenGet(
                200,
                """{"link_sessions":[{"results":{"item_add_results":[{"public_token":"public-sandbox-t1"}]}}]}"""
            ) == listOf("public-sandbox-t1")
        )
        check(
            "link retrieval: the on_success shape is the fallback",
            NovaToolPlaid.parseLinkTokenGet(
                200,
                """{"link_sessions":[{"on_success":{"public_token":"public-sandbox-t2","metadata":{}}}]}"""
            ) == listOf("public-sandbox-t2")
        )
        check(
            "link retrieval: an unfinished session yields NO token (nothing is invented)",
            NovaToolPlaid.parseLinkTokenGet(200, """{"link_sessions":[{"finished_at":null}]}""").isEmpty() &&
                NovaToolPlaid.parseLinkTokenGet(400, """{"error_code":"INVALID_INPUT"}""").isEmpty()
        )
        check(
            "exchange parse: access_token + item_id named by the response, errors named plainly",
            NovaToolPlaid.parseExchange(200, """{"access_token":"access-sandbox-a","item_id":"item-9","request_id":"r"}""").let {
                it.ok && it.accessToken == "access-sandbox-a" && it.itemId == "item-9"
            } && NovaToolPlaid.parseExchange(400, """{"error_code":"INVALID_PUBLIC_TOKEN","error_message":"expired"}""").let {
                !it.ok && it.reason.contains("INVALID_PUBLIC_TOKEN")
            }
        )

        // ---------- sync page parse ----------
        check(
            "sync: a page parses added lines + modified/removed counts + the cursor machinery",
            NovaToolPlaid.parseSyncPage(
                200,
                """{"added":[{"name":"Coffee","amount":4.5,"date":"2026-11-19"}],"modified":[{"transaction_id":"m1"}],"removed":[{"transaction_id":"r1"},{"transaction_id":"r2"}],"next_cursor":"cur-2","has_more":true}"""
            ).let {
                it != null && it.added.size == 1 && it.added[0].contains("Coffee") &&
                    it.modifiedCount == 1 && it.removedCount == 2 &&
                    it.nextCursor == "cur-2" && it.hasMore
            }
        )
        check(
            "sync: the cursor advances only on the success path (source pin — updateItemCursor stands after the page loop, failure arms return before it)",
            slice(toolSrc, "private fun runTransactionsSync").let {
                val advAt = it.indexOf("updateItemCursor")
                val failAt = it.indexOf("The cursor was NOT advanced")
                advAt >= 0 && failAt in 0 until advAt
            }
        )

        // ---------- not connected: refusal, zero network ----------
        check(
            "not-connected: the tool returns the platform refusal verbatim in the unconnected state",
            NovaToolPlaid.runPlaidTool(JSONObject().put("operation", "accounts")) ==
                NovaConnectorTools.notConnectedRefusal("plaid")
        )
        check(
            "not-connected: the state check precedes every network call in runPlaidTool (source pin)",
            slice(toolSrc, "fun runPlaidTool").let {
                val stateAt = it.indexOf("doorState()")
                val refusalAt = it.indexOf("notConnectedRefusal(\"plaid\")")
                stateAt >= 0 && refusalAt > stateAt && !it.contains("callPlaid(")
            }
        )
        check(
            "unknown operation: refused with the full operation list, before any state or network work",
            NovaToolPlaid.runPlaidTool(JSONObject().put("operation", "bogus_op")).startsWith("Unknown plaid operation")
        )

        // ---------- caps ----------
        check(
            "caps: results cut at the cap with the cut named",
            NovaToolPlaid.capResult("x".repeat(NovaToolPlaid.RESULT_CAP)).length == NovaToolPlaid.RESULT_CAP &&
                NovaToolPlaid.capResult("x".repeat(NovaToolPlaid.RESULT_CAP + 1)).contains("result cut at 6,000")
        )

        if (failures > 0) {
            println("Vc118BPlaidFixture: $failures FAILURES of $checks checks")
            kotlin.system.exitProcess(1)
        }
        println("Vc118BPlaidFixture: ALL PASS ($checks checks)")
    }
}
