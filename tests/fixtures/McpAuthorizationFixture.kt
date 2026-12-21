package com.nova.agent

import java.io.File
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong
import org.json.JSONObject

object McpAuthorizationFixture {
    @JvmStatic
    fun main(args: Array<String>) {
        NovaStore.init(File(args[0]))
        val full = NovaMcp.Server(NovaMcp.SISTER_SERVER, args[1], args[2])
        val restricted = full.copy(token = args[3])
        val approvalWindow = TimeUnit.MINUTES.toNanos(2)
        val clock = AtomicLong(0)
        val writeRequests = AtomicLong(0)
        val preparedRequests = AtomicLong(0)
        var stopAfterPrepare = false
        var tamperServerProof = false
        NovaMcp.transportOverride = NovaMcp.Transport { method, url, body, headers ->
            val message = body?.let { JSONObject(it) }
            if (message?.optString("method") == "tools/call") {
                val params = message.getJSONObject("params")
                val values = params.getJSONObject("arguments")
                check(!values.has("approved"))
                if (values.optString("action") == "add") {
                    check(params.getJSONObject("_meta").getJSONObject("nova/approval").has("proof"))
                    check(!headers["Mcp-Session-Id"].isNullOrBlank())
                    writeRequests.incrementAndGet()
                } else {
                    check(!params.has("_meta"))
                }
            }
            val response = NovaMcp.liveTransport.send(method, url, body, headers)
            if (message?.optString("method") == "nova/approval/prepare") {
                preparedRequests.incrementAndGet()
                if (stopAfterPrepare) NovaGate.withdrawAllForStop()
                if (tamperServerProof && response != null) {
                    val receipt = JSONObject(response.body)
                    receipt.getJSONObject("result").put("serverProof", "0".repeat(64))
                    return@Transport response.copy(body = receipt.toString())
                }
            }
            response
        }
        check(NovaMcp.hasFullPowersScope(full))
        check(!NovaMcp.hasFullPowersScope(restricted))
        fun request(action: String, step: String = "", marker: Boolean = true) = JSONObject()
            .put("server", NovaMcp.SISTER_SERVER.lowercase()).put("tool", "nova_powers_plan")
            .put("arguments", JSONObject().put("action", action).put("step", step).put("approved", marker))
        fun run(req: JSONObject, server: NovaMcp.Server = full): String =
            NovaMcp.callTool(req, { listOf(server) }, { false }, clock::get, approvalWindow) { session, challenge, digest, proof ->
                NovaLink.signMcpApproval(args[4], session, challenge, digest, proof)
            }
        fun settings(mode: String) = NovaGate.setMode("pcjobs", mode)
        fun steps(): List<String> {
            val array = JSONObject(run(request("get"), restricted)).getJSONObject("plan").getJSONArray("steps")
            return (0 until array.length()).map { array.getJSONObject(it).getString("text") }
        }
        fun pendingRun(req: JSONObject, server: NovaMcp.Server = full): Pair<FutureTask<String>, NovaGate.PendingAsk> {
            val task = FutureTask { run(req, server) }
            Thread(task).apply { isDaemon = true }.start()
            val until = System.nanoTime() + TimeUnit.SECONDS.toNanos(4)
            while (System.nanoTime() < until) {
                NovaGate.pending.singleOrNull()?.let { return task to it }
                check(!task.isDone) { "Expected a pending plain-chat ask" }
                Thread.sleep(10)
            }
            error("Approval did not reach the plain-chat gate")
        }
        fun finish(task: FutureTask<String>) = task.get(8, TimeUnit.SECONDS)
        fun ok(response: String) = JSONObject(response).optBoolean("ok")

        settings("ask")
        check(steps().isEmpty())
        val (declined, _) = pendingRun(request("add", "Synthetic denied"))
        check(NovaGate.answerFromWords("No"))
        check(finish(declined).contains("declined") && steps().isEmpty())

        val (accepted, first) = pendingRun(request("add", "Synthetic allowed"))
        check(first.label.contains("nova_powers_plan") && first.label.contains("Synthetic allowed") && first.label.contains("add"))
        check(NovaGate.answerFromWords("Yes"))
        check(ok(finish(accepted)) && steps() == listOf("Synthetic allowed"))

        val (repeated, second) = pendingRun(request("add", "Synthetic allowed"))
        check(second.id != first.id)
        NovaGate.answer(first.id, "always")
        check(!repeated.isDone && NovaGate.mode("pcjobs") == "ask")
        NovaGate.answer(second.id, "deny")
        check(finish(repeated).contains("declined") && steps().size == 1)

        val change = request("add", "Before edit")
        val (changed, editAsk) = pendingRun(change)
        change.getJSONObject("arguments").put("step", "After edit")
        NovaGate.answer(editAsk.id, "always")
        check(finish(changed).contains("changed") && steps().size == 1 && NovaGate.mode("pcjobs") == "ask")

        val (expired, expiryAsk) = pendingRun(request("add", "Synthetic expired"))
        clock.addAndGet(approvalWindow)
        NovaGate.answer(expiryAsk.id, "always")
        check(finish(expired).contains("expired") && steps().size == 1 && NovaGate.mode("pcjobs") == "ask")

        val (stopped, stopAsk) = pendingRun(request("add", "Synthetic stopped"))
        check(NovaGate.withdrawAllForStop() == 1)
        NovaGate.answer(stopAsk.id, "always")
        check(finish(stopped).contains("stopped") && steps().size == 1 && NovaGate.mode("pcjobs") == "ask")
        check(preparedRequests.get() == 1L && writeRequests.get() == 1L)

        stopAfterPrepare = true
        val (stopDuringExchange, _) = pendingRun(request("add", "Stop during exchange"))
        check(NovaGate.answerFromWords("Yes"))
        check(finish(stopDuringExchange).contains("stopped") && steps().size == 1)
        stopAfterPrepare = false
        tamperServerProof = true
        val (tampered, _) = pendingRun(request("add", "Unauthenticated server proof"))
        check(NovaGate.answerFromWords("Yes"))
        check(finish(tampered).contains("could not prove") && steps().size == 1)
        tamperServerProof = false
        check(preparedRequests.get() == 3L && writeRequests.get() == 1L)

        val (always, _) = pendingRun(request("add", "Synthetic Always"))
        check(NovaGate.answerFromWords("Always"))
        check(ok(finish(always)) && NovaGate.mode("pcjobs") == "free")
        check(ok(run(request("add", "Synthetic standing allow", marker = false))))
        check(run(request("add", "Synthetic restricted"), restricted).contains("Read-only token"))
        check(steps().size == 3)

        settings("ask")
        val (never, _) = pendingRun(request("add", "Synthetic Never"))
        check(NovaGate.answerFromWords("Never"))
        check(finish(never).contains("Never") && NovaGate.mode("pcjobs") == "never")
        check(run(request("add", "Synthetic still denied")).contains("Never"))
        check(steps().size == 3 && NovaGate.pending.isEmpty())
        check(preparedRequests.get() == 5L && writeRequests.get() == 3L)
        println("MCP authorization: read scope, approval, decline, replay, changed arguments, expiry, STOP, Always, Never, restricted scope all passed")
    }
}
