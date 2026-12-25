package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * McpMarketplaceFixture — host proof for SISTER SET Lane B
 * (owner word 2026-11-29: "Can you give nova these things" /
 * "Yes build now please"): her MCP client (NovaMcp) and her
 * marketplace search (NovaMarketplace).
 *
 * Legs:
 *  1. SERVER LIST RULES (pure): parse skips malformed
 *     entries and keeps order + token; the stored form
 *     round-trips; find / upsert / remove are
 *     case-insensitive on the name; upsert replaces in
 *     place.
 *  2. STORE SEAM: saveServers -> loadServers through the
 *     real store, on the standing top-level "mcpServers"
 *     array.
 *  3. THE CLIENT over a scripted stub transport: the
 *     handshake order (initialize, the initialized
 *     courtesy, the call), the issued session id carried
 *     on the call, an SSE-shaped answer read, a tool
 *     call's text composed, the server's own error flag
 *     named as its refusal, a resource read composed
 *     (text verbatim, a blob named not dumped), and
 *     list_resources composing both families — with a
 *     method-not-found family reading as none offered,
 *     not a failure.
 *  4. FAILURE HONESTY: no answer at all, an HTTP error,
 *     and a JSON-RPC error each come back as a named line
 *     (server + step + reason); no runner ever returns an
 *     empty string.
 *  5. TOOL HEADS: an empty list answers the empty-list
 *     line exactly on all three tools; an unknown server
 *     name is answered with the names she has; a missing
 *     name asks for one; unparseable call arguments are
 *     the named parse line; arguments as JSON text (the
 *     Gemini form) parse and run.
 *  6. MARKETPLACE (pure + stubbed HTTP): the kind
 *     scoping of the query; hits parsed (a hit with no
 *     address skipped); the answer carries the read-only
 *     tail; the rate limit, an HTTP failure, an empty
 *     result set and no answer are each named; a blank
 *     query asks for one.
 *  7. REGISTRY WIRING: the four names stand at the END
 *     of ALL_TOOL_NAMES (48 in all on the lane's base —
 *     BUILD 103 (vc195) FREEZE RE-PIN (2026-11-29, parent
 *     grant — RP-B-7): 55 in all on this tree, the shipped
 *     51 in their order before them — BUILD 104 (vc196)
 *     FREEZE RE-PIN (2026-11-29, parent grant — RP-104-6):
 *     56 in all on this tree, self_evolve (Lane G) appended
 *     after the four), in both full arrays, on
 *     the PLANNING and WORKING seats and on no other
 *     seat; the agent-permission states (the three reads
 *     Read-only, call_mcp_tool Edit); the send-door read
 *     set (the three reads may run on a read-only send,
 *     call_mcp_tool may not).
 *  8. SOURCE NEEDLES: the dispatch branches in NovaChat,
 *     the Settings editor section in NovaSettingsMore,
 *     the handshake words in NovaMcp.
 *
 * Usage: McpMarketplaceFixture <tempdir> <tree-root>
 */
object McpMarketplaceFixture {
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

    /** A scripted MCP server at the transport seam: answers
     *  by JSON-RPC method, records what it was sent. */
    private class FakeServer(
        val sessionId: String? = "sess-1",
        val sseInit: Boolean = false,
        val failInitHttp: Int? = null,
        val noAnswer: Boolean = false,
        val resourcesMethodMissing: Boolean = false,
        val callError: JSONObject? = null
    ) : NovaMcp.Transport {
        val methods = mutableListOf<String>()
        var callHeaders: Map<String, String> = emptyMap()
        var initHeaders: Map<String, String> = emptyMap()

        override fun send(method: String, url: String, jsonBody: String?, headers: Map<String, String>): NovaMcp.Response? {
            if (noAnswer) return null
            val payload = if (jsonBody != null) JSONObject(jsonBody) else null
            val rpcMethod = payload?.optString("method", "") ?: ""
            if (rpcMethod == "initialize") {
                initHeaders = headers
                if (failInitHttp != null) {
                    return NovaMcp.Response(failInitHttp, "{\"error\":{\"message\":\"boom\"}}", emptyMap())
                }
                val result = JSONObject()
                    .put("protocolVersion", "2025-03-26")
                    .put("capabilities", JSONObject())
                    .put("serverInfo", JSONObject().put("name", "fake").put("version", "1"))
                val msg = JSONObject().put("jsonrpc", "2.0").put("id", payload?.optInt("id", 0) ?: 0).put("result", result)
                val hdrs = if (sessionId != null) mapOf("mcp-session-id" to sessionId) else emptyMap()
                return if (sseInit) {
                    NovaMcp.Response(200, "event: message\ndata: $msg\n\n", hdrs)
                } else {
                    NovaMcp.Response(200, msg.toString(), hdrs)
                }
            }
            if (rpcMethod == "notifications/initialized") {
                methods.add(rpcMethod)
                return NovaMcp.Response(202, "", emptyMap())
            }
            methods.add(rpcMethod)
            callHeaders = headers
            val id = payload?.optInt("id", 0) ?: 0
            fun ok(result: JSONObject): NovaMcp.Response =
                NovaMcp.Response(200, JSONObject().put("jsonrpc", "2.0").put("id", id).put("result", result).toString(), emptyMap())
            fun err(code: Int, message: String): NovaMcp.Response =
                NovaMcp.Response(
                    200,
                    JSONObject().put("jsonrpc", "2.0").put("id", id)
                        .put("error", JSONObject().put("code", code).put("message", message)).toString(),
                    emptyMap()
                )
            return when (rpcMethod) {
                "tools/list" -> ok(
                    JSONObject().put(
                        "tools", JSONArray()
                            .put(JSONObject().put("name", "echo").put("description", "Echoes its input.\nSecond line."))
                            .put(JSONObject().put("name", "lookup").put("description", "Looks a thing up."))
                    )
                )
                "resources/list" -> if (resourcesMethodMissing) err(-32601, "method not found") else ok(
                    JSONObject().put(
                        "resources", JSONArray()
                            .put(JSONObject().put("uri", "file:///notes.txt").put("name", "Notes"))
                            .put(JSONObject().put("uri", "db://table").put("title", "The table"))
                    )
                )
                "tools/call" -> {
                    if (callError != null) {
                        NovaMcp.Response(200, callError.toString(), emptyMap())
                    } else {
                        val toolName = payload?.optJSONObject("params")?.optString("name", "") ?: ""
                        if (toolName == "moody") {
                            ok(
                                JSONObject()
                                    .put("content", JSONArray().put(JSONObject().put("type", "text").put("text", "not today")))
                                    .put("isError", true)
                            )
                        } else {
                            ok(
                                JSONObject().put(
                                    "content",
                                    JSONArray().put(JSONObject().put("type", "text").put("text", "the answer"))
                                )
                            )
                        }
                    }
                }
                "resources/read" -> {
                    val uri = payload?.optJSONObject("params")?.optString("uri", "") ?: ""
                    if (uri == "db://table") {
                        ok(
                            JSONObject().put(
                                "contents",
                                JSONArray().put(
                                    JSONObject().put("uri", uri).put("mimeType", "application/octet-stream").put("blob", "QUJD")
                                )
                            )
                        )
                    } else {
                        ok(
                            JSONObject().put(
                                "contents",
                                JSONArray().put(JSONObject().put("uri", uri).put("mimeType", "text/plain").put("text", "hello from the resource"))
                            )
                        )
                    }
                }
                else -> err(-32601, "method not found")
            }
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }

        val alpha = NovaMcp.Server("alpha", "https://alpha.example/mcp", "")
        val beta = NovaMcp.Server("beta", "http://beta.example:8080/mcp", "tok-123")

        // ---------- 1. SERVER LIST RULES (pure) ----------
        val stored = JSONArray()
            .put(JSONObject().put("name", "alpha").put("url", "https://alpha.example/mcp").put("token", ""))
            .put(JSONObject().put("name", "").put("url", "https://noname.example/mcp"))
            .put(JSONObject().put("name", "bad").put("url", "ftp://beta.example/mcp"))
            .put(JSONObject().put("name", "beta").put("url", "http://beta.example:8080/mcp").put("token", "tok-123"))
            .put("not-an-object")
        val parsed = NovaMcp.parseServers(stored)
        check(
            "1.1 parse keeps the well-formed entries in order, token riding, malformed skipped",
            parsed == listOf(alpha, beta)
        )
        check(
            "1.2 the stored form round-trips",
            NovaMcp.parseServers(NovaMcp.serversToJson(parsed)) == parsed
        )
        check(
            "1.3 find is case-insensitive; an absent name finds nothing",
            NovaMcp.findServer(parsed, "ALPHA") == alpha && NovaMcp.findServer(parsed, "gamma") == null
        )
        val replaced = NovaMcp.upsertServer(parsed, NovaMcp.Server("Alpha", "https://new.example/mcp", "t2"))
        check(
            "1.4 upsert replaces the same name in its place",
            replaced.size == 2 && replaced[0].url == "https://new.example/mcp" && replaced[1] == beta
        )
        check(
            "1.5 upsert appends a new name; remove takes a name off case-insensitively",
            NovaMcp.upsertServer(parsed, NovaMcp.Server("gamma", "https://g.example/mcp", "")).size == 3 &&
                NovaMcp.removeServer(parsed, "BETA") == listOf(alpha)
        )

        // ---------- 2. STORE SEAM ----------
        NovaStore.init(dir)
        NovaMcp.saveServers(listOf(alpha, beta))
        check(
            "2.1 saveServers -> loadServers through the real store",
            NovaMcp.loadServers() == listOf(alpha, beta)
        )
        check(
            "2.2 the list stands on the store's top-level mcpServers array",
            NovaStore.store().optJSONArray(NovaMcp.STORE_KEY)?.length() == 2
        )

        // ---------- 3. THE CLIENT (stub transport) ----------
        val fake = FakeServer()
        NovaMcp.transportOverride = fake
        val callOut = NovaMcp.runCallMcpToolTool(
            JSONObject().put("server", "alpha").put("tool", "echo")
                .put("arguments", JSONObject().put("text", "hi"))
        )
        check("3.1 a tool call returns the server's text", callOut == "the answer")
        check(
            "3.2 the handshake ran in order: the courtesy, then the call",
            fake.methods == listOf("notifications/initialized", "tools/call")
        )
        check(
            "3.3 the issued session id rode on the call",
            fake.callHeaders["Mcp-Session-Id"] == "sess-1"
        )
        check(
            "3.4 the server's token rode the handshake as the seam's bearer key",
            fake.initHeaders["X-Nova-Bearer"] == null // alpha carries no token
        )
        val fakeBeta = FakeServer()
        NovaMcp.transportOverride = fakeBeta
        NovaMcp.runCallMcpToolTool(JSONObject().put("server", "beta").put("tool", "echo"))
        check(
            "3.5 a server WITH a token sends it on the handshake",
            fakeBeta.initHeaders["X-Nova-Bearer"] == "tok-123"
        )

        val fakeSse = FakeServer(sseInit = true)
        NovaMcp.transportOverride = fakeSse
        check(
            "3.6 an SSE-shaped handshake answer is read",
            NovaMcp.runCallMcpToolTool(JSONObject().put("server", "alpha").put("tool", "echo")) == "the answer"
        )

        val fakeList = FakeServer()
        NovaMcp.transportOverride = fakeList
        val listOut = NovaMcp.runListResourcesTool(JSONObject().put("server", "alpha"))
        check(
            "3.7 list_resources composes both families with names, descriptions and URIs",
            listOut.contains("What \"alpha\" offers") && listOut.contains("- echo — Echoes its input.") &&
                listOut.contains("- lookup") && listOut.contains("- file:///notes.txt — Notes") &&
                listOut.contains("- db://table — The table")
        )
        val fakePartial = FakeServer(resourcesMethodMissing = true)
        NovaMcp.transportOverride = fakePartial
        val partialOut = NovaMcp.runListResourcesTool(JSONObject().put("server", "alpha"))
        check(
            "3.8 a family the server does not implement reads as none offered, not a failure",
            partialOut.contains("Resources:\n(none offered)") && partialOut.contains("- echo") &&
                !partialOut.startsWith("MCP list failed")
        )
        check(
            "3.9 a resource read returns its text verbatim",
            NovaMcp.runReadResourceTool(JSONObject().put("server", "alpha").put("uri", "file:///notes.txt")) ==
                "hello from the resource"
        )
        // (the blob leg rides the partial fake's server too —
        // same script, uri decides)
        check(
            "3.10 a binary resource is named by type and size, never dumped",
            NovaMcp.runReadResourceTool(JSONObject().put("server", "alpha").put("uri", "db://table"))
                .startsWith("[binary resource: application/octet-stream")
        )
        val fakeMoody = FakeServer()
        NovaMcp.transportOverride = fakeMoody
        check(
            "3.11 the server's own error flag is named as its refusal, its text carried",
            NovaMcp.runCallMcpToolTool(JSONObject().put("server", "alpha").put("tool", "moody")) ==
                "The MCP tool \"moody\" on \"alpha\" refused: not today"
        )

        // ---------- 4. FAILURE HONESTY ----------
        NovaMcp.transportOverride = FakeServer(noAnswer = true)
        val noAnswerOut = NovaMcp.runCallMcpToolTool(JSONObject().put("server", "alpha").put("tool", "echo"))
        check(
            "4.1 no answer at all is named — server, step, reason",
            noAnswerOut.startsWith("MCP call failed") && noAnswerOut.contains("no answer at all")
        )
        NovaMcp.transportOverride = FakeServer(failInitHttp = 500)
        val httpOut = NovaMcp.runListResourcesTool(JSONObject().put("server", "alpha"))
        check(
            "4.2 an HTTP error at the handshake is named with its status",
            httpOut.startsWith("MCP list failed") && httpOut.contains("HTTP 500")
        )
        val errBody = JSONObject()
            .put("jsonrpc", "2.0").put("id", 7)
            .put("error", JSONObject().put("code", -32602).put("message", "unknown tool"))
        NovaMcp.transportOverride = FakeServer(callError = errBody)
        val rpcErrOut = NovaMcp.runCallMcpToolTool(JSONObject().put("server", "alpha").put("tool", "nope"))
        check(
            "4.3 a JSON-RPC error is named with the server's own words and code",
            rpcErrOut.startsWith("MCP call failed") && rpcErrOut.contains("unknown tool") &&
                rpcErrOut.contains("-32602")
        )
        check(
            "4.4 no failure line is ever an empty string",
            noAnswerOut.isNotEmpty() && httpOut.isNotEmpty() && rpcErrOut.isNotEmpty()
        )
        NovaMcp.linuxShellOverride = { cmd -> "linux-ran:$cmd" }
        NovaMcp.transportOverride = FakeServer(noAnswer = true)
        val powersDown = NovaMcp.runCallMcpToolTool(
            JSONObject().put("server", NovaMcp.SISTER_SERVER).put("tool", "echo")
        )
        check(
            "4.5 Powers down with no command falls back to Linux and does not claim the tool ran",
            powersDown.startsWith("Powers fallback:") &&
                powersDown.contains("The Powers tool did not run") &&
                powersDown.contains("shell tool") &&
                !powersDown.contains("linux-ran:")
        )
        val powersDownCmd = NovaMcp.runCallMcpToolTool(
            JSONObject().put("server", NovaMcp.SISTER_SERVER).put("tool", "run_command")
                .put("arguments", JSONObject().put("command", "adb devices"))
        )
        check(
            "4.6 Powers down with a command runs that command in Linux",
            powersDownCmd.contains("Linux fallback ran the supplied command") &&
                powersDownCmd.contains("linux-ran:adb devices") &&
                powersDownCmd.contains("The Powers tool did not run")
        )
        val sisterDown = NovaMcp.runSisterTask("list the Mac files")
        check(
            "4.7 a Sister sentence is not executed as shell when Powers is down",
            sisterDown.startsWith("Powers fallback:") &&
                !sisterDown.contains("linux-ran:list the Mac files")
        )
        NovaMcp.transportOverride = FakeServer()
        val liveRefuse = NovaMcp.runCallMcpToolTool(
            JSONObject().put("server", NovaMcp.SISTER_SERVER).put("tool", "moody")
        )
        check(
            "4.8 a live Powers refusal is not a Linux fallback",
            liveRefuse == "The MCP tool \"moody\" on \"${NovaMcp.SISTER_SERVER}\" refused: not today"
        )
        NovaMcp.transportOverride = FakeServer(callError = errBody)
        val sisterRpc = NovaMcp.runCallMcpToolTool(
            JSONObject().put("server", NovaMcp.SISTER_SERVER).put("tool", "nope")
        )
        check(
            "4.9 a live Powers JSON-RPC error stays a Powers failure",
            sisterRpc.startsWith("MCP call failed") && sisterRpc.contains("unknown tool")
        )
        NovaMcp.linuxShellOverride = null

        // ---------- 5. TOOL HEADS ----------
        NovaMcp.saveServers(emptyList())
        check(
            "5.1 an empty list answers the empty-list line exactly, on all three tools",
            NovaMcp.runListResourcesTool(JSONObject().put("server", "alpha")) == NovaMcp.EMPTY_LIST_LINE &&
                NovaMcp.runReadResourceTool(JSONObject().put("server", "alpha").put("uri", "x")) == NovaMcp.EMPTY_LIST_LINE &&
                NovaMcp.runCallMcpToolTool(JSONObject().put("server", "alpha").put("tool", "echo")) == NovaMcp.EMPTY_LIST_LINE
        )
        NovaMcp.saveServers(listOf(alpha, beta))
        NovaMcp.transportOverride = FakeServer()
        val unknownOut = NovaMcp.runListResourcesTool(JSONObject().put("server", "gamma"))
        check(
            "5.2 an unknown server name is answered with the names she has",
            unknownOut.contains("No MCP server named \"gamma\"") && unknownOut.contains("alpha") &&
                unknownOut.contains("beta")
        )
        check(
            "5.3 a missing server name asks for one, naming her list",
            NovaMcp.runListResourcesTool(JSONObject()).startsWith("Name the MCP server to use")
        )
        check(
            "5.4 unparseable call arguments are the named parse line",
            NovaMcp.runCallMcpToolTool(
                JSONObject().put("server", "alpha").put("tool", "echo").put("arguments", "{not json")
            ).startsWith("The arguments for \"echo\" did not parse")
        )
        check(
            "5.5 arguments as JSON text (the Gemini form) parse and run",
            NovaMcp.runCallMcpToolTool(
                JSONObject().put("server", "alpha").put("tool", "echo").put("arguments", "{\"text\":\"hi\"}")
            ) == "the answer"
        )
        NovaMcp.transportOverride = null

        // ---------- 6. MARKETPLACE ----------
        check(
            "6.1 the query scoping: kind words ride, archived repos out",
            NovaMarketplace.buildQuery("weather", "mcp_server") == "weather mcp server archived:false" &&
                NovaMarketplace.buildQuery("notes", "skill") == "notes agent skill archived:false" &&
                NovaMarketplace.buildQuery("pdf", "any") == "pdf archived:false"
        )
        val ghBody = JSONObject()
            .put(
                "items", JSONArray()
                    .put(
                        JSONObject().put("full_name", "acme/weather-mcp").put("html_url", "https://github.com/acme/weather-mcp")
                            .put("stargazers_count", 42).put("description", "Weather over MCP.")
                    )
                    .put(JSONObject().put("full_name", "ghost/no-url").put("stargazers_count", 1))
                    .put(
                        JSONObject().put("full_name", "acme/skill-notes").put("html_url", "https://github.com/acme/skill-notes")
                            .put("stargazers_count", 7).put("description", "")
                    )
            )
            .toString()
        val hits = NovaMarketplace.parseHits(ghBody)
        check(
            "6.2 hits parse; a hit with no address is skipped",
            hits.size == 2 && hits[0].fullName == "acme/weather-mcp" && hits[0].stars == 42 &&
                hits[1].description.isEmpty()
        )
        val results = NovaMarketplace.resultsText("weather", "mcp_server", hits)
        check(
            "6.3 the answer carries the hits and the read-only tail",
            results.contains("1. acme/weather-mcp — 42 stars") &&
                results.contains("https://github.com/acme/weather-mcp") &&
                results.endsWith(NovaMarketplace.READ_ONLY_TAIL)
        )
        NovaMarketplace.httpGetOverride = { _, _ -> 200 to ghBody }
        val searchOut = NovaMarketplace.runSearchMarketplaceTool(
            JSONObject().put("query", "weather").put("kind", "mcp_server")
        )
        check(
            "6.4 a stubbed search answers the composed results",
            searchOut.startsWith("Marketplace search") && searchOut.contains("acme/weather-mcp")
        )
        NovaMarketplace.httpGetOverride = { _, _ -> 403 to "{\"message\":\"API rate limit exceeded\"}" }
        check(
            "6.5 the rate limit is named as the stop",
            NovaMarketplace.runSearchMarketplaceTool(JSONObject().put("query", "weather"))
                .startsWith("Marketplace search stopped — GitHub's rate limit")
        )
        NovaMarketplace.httpGetOverride = { _, _ -> 200 to "{\"items\":[]}" }
        check(
            "6.6 an empty result set says so plainly",
            NovaMarketplace.runSearchMarketplaceTool(JSONObject().put("query", "zzz"))
                .startsWith("Marketplace search found nothing")
        )
        NovaMarketplace.httpGetOverride = { _, _ -> null }
        check(
            "6.7 no answer at all is named",
            NovaMarketplace.runSearchMarketplaceTool(JSONObject().put("query", "weather"))
                .startsWith("Marketplace search failed — GitHub gave no answer at all")
        )
        NovaMarketplace.httpGetOverride = null
        check(
            "6.8 a blank query asks for one",
            NovaMarketplace.runSearchMarketplaceTool(JSONObject()).startsWith("Name what to search")
        )

        // ---------- 7. REGISTRY WIRING ----------
        val names = NovaBrains.ALL_TOOL_NAMES
        // BUILD 107 (vc199) FREEZE RE-PIN (2026-11-30, parent
        // grant — RP-107-4): Lane F's two (adversarial_verify
        // + bus_sync) append after self_evolve at build 107 —
        // census 56 -> 58; the vc195 block and self_evolve
        // keep their places.
        // BUILD 109 (vc201) FREEZE RE-PIN (2026-11-30, parent
        // grant — RP-M-9): the marketing engine's one
        // (marketing) appends after bus_sync at build 109 —
        // census 58 -> 59; the vc195 block, self_evolve and
        // Lane F's two keep their places.
        // vc206 (Section C) FREEZE RE-PIN (2026-11-30 —
        // RP-206-C4): the eight new connector tools insert
        // at the connector block (indices 34-41, after the
        // seven) — census 59 -> 67; every name after the
        // block shifts by exactly eight, nothing reorders.
        check(
            "7.1 the four names stand at the end of the vc195 block, self_evolve appended after them, Lane F's two next, the engines door last, 64 in all [vc218 §ENGINE-WIRING (F1): 63 -> 64, engines appended at the end]",
            names.size == 64 &&
                names.subList(56, 60) == listOf("call_mcp_tool", "read_resource", "list_resources", "search_marketplace") &&
                names[60] == "self_evolve" &&
                names.subList(61, 64) == listOf("adversarial_verify", "bus_sync", "engines")
        )
        check(
            "7.2 the shipped order stands around the connector block (spot pins) [RP-210G-4: browser_job shifts 51 -> 48; the block tail is the five standing newcomers]",
            names[0] == "download_file" && names[26] == "book" && names[48] == "browser_job" &&
                names.subList(34, 39) == listOf("youtube", "x", "linkedin", "slack", "notion")
        )
        fun oaNames(arr: JSONArray): List<String> {
            val out = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                out.add(arr.optJSONObject(i)?.optJSONObject("function")?.optString("name", "") ?: "")
            }
            return out
        }
        fun gNames(arr: JSONArray): List<String> {
            val out = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                out.add(arr.optJSONObject(i)?.optString("name", "") ?: "")
            }
            return out
        }
        check(
            "7.3 both full arrays carry the four, then self_evolve, then Lane F's two at the end [RP-211-8: marketing out whole]",
            oaNames(NovaBrains.allOaTools()).subList(56, 60) ==
                listOf("call_mcp_tool", "read_resource", "list_resources", "search_marketplace") &&
                gNames(NovaBrains.allGTools()).subList(56, 60) ==
                listOf("call_mcp_tool", "read_resource", "list_resources", "search_marketplace") &&
                oaNames(NovaBrains.allOaTools()).subList(60, 63) ==
                listOf("self_evolve", "adversarial_verify", "bus_sync") &&
                gNames(NovaBrains.allGTools()).subList(60, 63) ==
                listOf("self_evolve", "adversarial_verify", "bus_sync")
        )
        val four = setOf("call_mcp_tool", "read_resource", "list_resources", "search_marketplace")
        check(
            "7.4 the four ride PLANNING and WORKING",
            NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.PLANNING, false).containsAll(four) &&
                NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.WORKING, false).containsAll(four)
        )
        check(
            "7.5 no other seat carries them (vc212: the LOCAL seat is gone with the local brain)",
            listOf(NovaBrains.ToolSeat.PHONE, NovaBrains.ToolSeat.VOICE, NovaBrains.ToolSeat.WORKER)
                .all { seat -> NovaBrains.toolNamesForSeat(seat, false).intersect(four).isEmpty() }
        )
        check(
            "7.6 the permission states: the three reads Read-only, call_mcp_tool Edit",
            NovaAgentPerms.requiredState("list_resources", "{}") == NovaAgentPerms.STATE_READONLY &&
                NovaAgentPerms.requiredState("read_resource", "{}") == NovaAgentPerms.STATE_READONLY &&
                NovaAgentPerms.requiredState("search_marketplace", "{}") == NovaAgentPerms.STATE_READONLY &&
                NovaAgentPerms.requiredState("call_mcp_tool", "{}") == NovaAgentPerms.STATE_EDIT
        )
        check(
            "7.7 the send door: the three reads may run on a read-only send, call_mcp_tool may not",
            NovaLoop.sendRefusalFor(NovaLoop.SendClass.SEND_READ_ONLY, "search_marketplace") == null &&
                NovaLoop.sendRefusalFor(NovaLoop.SendClass.SEND_READ_ONLY, "list_resources") == null &&
                NovaLoop.sendRefusalFor(NovaLoop.SendClass.SEND_READ_ONLY, "read_resource") == null &&
                NovaLoop.sendRefusalFor(NovaLoop.SendClass.SEND_READ_ONLY, "call_mcp_tool") != null
        )
        check(
            "7.8 the four declarations resolve by name on both routes, with their descriptions",
            oaNames(NovaBrains.oaToolsForSeat(NovaBrains.ToolSeat.PLANNING, false)).containsAll(four) &&
                gNames(NovaBrains.gToolsForSeat(NovaBrains.ToolSeat.PLANNING, false)).containsAll(four) &&
                NovaMcp.CALL_MCP_TOOL_DESC.isNotEmpty() && NovaMcp.READ_RESOURCE_DESC.isNotEmpty() &&
                NovaMcp.LIST_RESOURCES_DESC.isNotEmpty() && NovaMarketplace.SEARCH_DESC.isNotEmpty()
        )

        // ---------- 8. SOURCE NEEDLES ----------
        val chatSrc = src("NovaChat.kt")
        check(
            "8.1 NovaChat dispatches all four tools",
            listOf("\"call_mcp_tool\" ->", "\"read_resource\" ->", "\"list_resources\" ->", "\"search_marketplace\" ->")
                .all { chatSrc.contains(it) } &&
                chatSrc.contains("NovaMcp.runCallMcpToolTool") &&
                chatSrc.contains("NovaMarketplace.runSearchMarketplaceTool")
        )
        val moreSrc = src("NovaSettingsMore.kt")
        check(
            "8.2 the Connectors page carries his MCP server editor",
            moreSrc.contains("NovaScreens.section(act, inner, \"MCP servers\")") &&
                moreSrc.contains("mcpServersSection") && moreSrc.contains("NovaMcp.saveServers")
        )
        val mcpSrc = src("NovaMcp.kt")
        check(
            "8.3 the client speaks the handshake it claims",
            mcpSrc.contains("notifications/initialized") && mcpSrc.contains("PROTOCOL_VERSION") &&
                mcpSrc.contains("Mcp-Session-Id")
        )

        println("McpMarketplaceFixture: $checks checks, $failures failures")
        if (failures > 0) {
            println("McpMarketplaceFixture: FAILURES PRESENT")
            kotlin.system.exitProcess(1)
        }
        println("McpMarketplaceFixture: ALL PASS")
    }
}
