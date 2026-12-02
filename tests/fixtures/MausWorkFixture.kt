package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * MausWorkFixture — Maus Build B (lane vc220, dissolved into
 * the ONE build vc218), §DEPLOY / §BOTKEYS / §LIFECYCLE /
 * §STOP / §ROOMWORK.
 *
 * The work road exercised standalone over deterministic port
 * edges — the house idiom: NovaMausWork's logic (the packet
 * shape and its field fence, the confined-key classification
 * and its call-time policy re-read, the lifecycle verb
 * mapping, STOP's all-attempted discipline, the room
 * composers) runs real; the ports stand where Build A's link
 * and the network will stand at the combine. What this
 * fixture cannot prove is named in the lane's FREEZE-REPORT:
 * the live companion verbs against a real host, and Build A's
 * NovaMausLink binding of MausLinkPort.
 *
 * Usage: MausWorkFixture <tempdir> <treeRoot>
 */
object MausWorkFixture {
    private var failures = 0
    private var legs = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        legs++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name ${if (detail.isNotEmpty()) "— $detail" else ""}")
        }
    }

    // ---------- port edges ----------

    class FakeLink(
        var paired: Boolean = true,
        var workOn: Boolean = true,
        var hooks: String? = "https://hooks.example.test",
        val handler: (String, String, JSONObject?) -> NovaMausWork.CallResult =
            { _, _, _ -> NovaMausWork.CallResult.Answered(200, "{}") }
    ) : NovaMausWork.MausLinkPort {
        val calls = mutableListOf<Triple<String, String, JSONObject?>>()
        override fun isPaired(): Boolean = paired
        override fun workRoadOn(): Boolean = workOn
        override fun hooksBase(): String? = hooks
        override fun companionCall(method: String, path: String, body: JSONObject?): NovaMausWork.CallResult {
            calls += Triple(method, path, body)
            return handler(method, path, body)
        }
    }

    class FakeHttp(
        val handler: (String, String?, JSONObject) -> NovaMausWork.CallResult =
            { _, _, _ -> NovaMausWork.CallResult.Answered(200, "{\"thread\":\"t1\",\"reply\":\"done\"}") }
    ) : NovaMausWork.MausHttpPort {
        val calls = mutableListOf<Triple<String, String?, JSONObject>>()
        override fun post(url: String, bearer: String?, body: JSONObject): NovaMausWork.CallResult {
            calls += Triple(url, bearer, body)
            return handler(url, bearer, body)
        }
    }

    class MemVault : NovaMausWork.MausVaultPort {
        val slots = mutableMapOf<String, String>()
        override fun read(slot: String): String = slots[slot] ?: ""
        override fun write(slot: String, value: String): Boolean {
            slots[slot] = value
            return true
        }
    }

    private fun design(
        name: String = "Ledger Hound",
        purpose: String = "Watches the books folder and files a nightly summary.",
        architecture: String = "A scheduled reader over the folder, a summariser, a cabinet filer.",
        tools: List<String> = listOf("folder read", "cabinet file"),
        lifecycle: List<String> = listOf("start on schedule", "stop on his word"),
        language: String = "Kotlin",
        checks: List<String> = listOf("a summary lands in the cabinet", "no file outside the folder is read")
    ) = NovaEngineBrains.BotDesign(name, purpose, architecture, tools, lifecycle, language, checks)

    @JvmStatic
    fun main(args: Array<String>) {
        val treeRoot = args[1]
        val mem = MemVault()
        NovaMausWork.vaultPort = mem

        // ---------- §DEPLOY — packet shape + field fence ----------
        val plan = (NovaMausWork.deployPlan(design(), null) as NovaMausWork.PlanOutcome.Planned).plan
        check("deploy.plan.calls", plan.calls.size == 1 && plan.calls[0].method == "POST" && plan.calls[0].pathTemplate == "/api/bots",
            "calls=${plan.calls}")
        val createBody = plan.calls[0].body
        check("deploy.plan.create-fields",
            createBody.has("name") && createBody.has("role") && createBody.has("instructions"))
        val forbidden = listOf("approvalLevel", "approval", "computer", "tools", "peers", "alwaysAllow")
        check("deploy.plan.no-forbidden-fields", forbidden.none { createBody.has(it) },
            "body keys=${createBody.keys().asSequence().toList()}")
        check("deploy.plan.instructions-composed",
            createBody.getString("instructions") == NovaMausWork.composeInstructions(design()))
        val disp = plan.fields.associate { it.field to it.disposition }
        check("deploy.plan.dispositions",
            disp["tools"] == NovaMausWork.Disposition.HOST_APP_ONLY &&
                disp["lifecycle"] == NovaMausWork.Disposition.HOST_APP_ONLY &&
                disp["language"] == NovaMausWork.Disposition.HOST_APP_ONLY &&
                disp["completionChecks"] == NovaMausWork.Disposition.VERIFY_ONLY &&
                disp["name"] == NovaMausWork.Disposition.SENT &&
                disp["model"] == NovaMausWork.Disposition.HOST_APP_ONLY,
            "disp=$disp")
        val planModel = (NovaMausWork.deployPlan(design(), "claude-sonnet") as NovaMausWork.PlanOutcome.Planned).plan
        check("deploy.plan.model-patch",
            planModel.calls.size == 2 && planModel.calls[1].method == "PATCH" &&
                planModel.calls[1].pathTemplate == "/api/bots/{id}/model" &&
                planModel.fields.first { it.field == "model" }.disposition == NovaMausWork.Disposition.SENT)

        // Refusals before any call.
        val placeholder = NovaMausWork.deployPlan(design(purpose = "TODO: decide later"), null)
        check("deploy.refuse.placeholder", placeholder is NovaMausWork.PlanOutcome.Refused)
        val huge = NovaMausWork.deployPlan(design(architecture = "x".repeat(25_000)), null)
        check("deploy.refuse.soul-cap", huge is NovaMausWork.PlanOutcome.Refused &&
            (huge as NovaMausWork.PlanOutcome.Refused).why.contains("24000"))
        val longName = NovaMausWork.deployPlan(design(name = "n".repeat(101)), null)
        check("deploy.refuse.name-cap", longName is NovaMausWork.PlanOutcome.Refused)

        // ---------- §DEPLOY — run + verification ----------
        val goodLink = FakeLink(handler = { method, path, _ ->
            when {
                method == "POST" && path == "/api/bots" ->
                    NovaMausWork.CallResult.Answered(200, "{\"id\":\"bot-7\"}")
                method == "GET" && path == "/api/bots/bot-7/overview" ->
                    NovaMausWork.CallResult.Answered(200, "{\"name\":\"Ledger Hound\",\"state\":\"idle\"}")
                else -> NovaMausWork.CallResult.Answered(404, "{}")
            }
        })
        val deployed = NovaMausWork.deploy(goodLink, design(), null)
        check("deploy.run.receipt", deployed is NovaMausWork.DeployOutcome.Deployed &&
            (deployed as NovaMausWork.DeployOutcome.Deployed).receipt.botId == "bot-7" &&
            deployed.receipt.hostAppOnly.map { it.field }.containsAll(listOf("tools", "lifecycle", "language")),
            "outcome=$deployed")
        val wrongName = FakeLink(handler = { method, path, _ ->
            when {
                method == "POST" -> NovaMausWork.CallResult.Answered(200, "{\"bot\":{\"id\":\"bot-8\"}}")
                else -> NovaMausWork.CallResult.Answered(200, "{\"name\":\"Somebody Else\"}")
            }
        })
        val unverified = NovaMausWork.deploy(wrongName, design(), null)
        check("deploy.run.unverified-no-receipt", unverified is NovaMausWork.DeployOutcome.Failed,
            "outcome=$unverified")
        val down = FakeLink(handler = { _, _, _ -> NovaMausWork.CallResult.Unreachable("connection refused") })
        check("deploy.run.unreachable", NovaMausWork.deploy(down, design(), null) is NovaMausWork.DeployOutcome.Failed)
        check("deploy.parse-id-shapes",
            NovaMausWork.parseCreatedBotId("{\"id\":\"a\"}") == "a" &&
                NovaMausWork.parseCreatedBotId("{\"bot\":{\"id\":\"b\"}}") == "b" &&
                NovaMausWork.parseCreatedBotId("{\"ok\":true}") == null &&
                NovaMausWork.parseCreatedBotId("not json") == null)
        check("deploy.overview-names",
            NovaMausWork.overviewNamesBot("{\"name\":\"Ledger Hound\"}", "Ledger Hound") &&
                NovaMausWork.overviewNamesBot("{\"bot\":{\"name\":\"Ledger Hound\"}}", "Ledger Hound") &&
                !NovaMausWork.overviewNamesBot("{\"name\":\"Other\"}", "Ledger Hound") &&
                !NovaMausWork.overviewNamesBot("garbage", "Ledger Hound"))

        // ---------- the gate ----------
        val unpaired = FakeLink(paired = false)
        check("gate.unpaired-deploy", NovaMausWork.deploy(unpaired, design(), null) is NovaMausWork.DeployOutcome.Failed &&
            unpaired.calls.isEmpty())
        val switchedOff = FakeLink(workOn = false)
        check("gate.switch-off-lifecycle",
            NovaMausWork.runLifecycle(switchedOff, NovaMausWork.LifecycleIntent.INTERRUPT, "bot-7")
                is NovaMausWork.LifecycleOutcome.Refused && switchedOff.calls.isEmpty())
        check("gate.switch-off-botapi",
            NovaMausWork.botApiMessage(switchedOff, FakeHttp(), "bot-7", "hi")
                is NovaMausWork.ThreadOutcome.Refused)

        // ---------- §BOTKEYS — classification fence ----------
        check("keys.bare-confined",
            NovaMausWork.classifyKeyMaterial("omb-key-1234567890") is NovaMausWork.KeyClass.Confined)
        check("keys.descriptor-confined",
            NovaMausWork.classifyKeyMaterial("{\"botId\":\"bot-7\",\"key\":\"omb-key-1234567890\"}")
                is NovaMausWork.KeyClass.Confined)
        check("keys.acts-as-owner-refused",
            NovaMausWork.classifyKeyMaterial("{\"botId\":\"bot-7\",\"key\":\"omb-key-1234567890\",\"actsAsOwner\":true}")
                is NovaMausWork.KeyClass.RefusedActsAsOwner)
        check("keys.acts-as-me-string-refused",
            NovaMausWork.classifyKeyMaterial("{\"key\":\"omb-key-1234567890\",\"acts-as-me\":\"true\"}")
                is NovaMausWork.KeyClass.RefusedActsAsOwner)
        check("keys.not-confined-refused",
            NovaMausWork.classifyKeyMaterial("{\"key\":\"omb-key-1234567890\",\"confined\":false}")
                is NovaMausWork.KeyClass.RefusedActsAsOwner)
        check("keys.marked-off-is-confined",
            NovaMausWork.classifyKeyMaterial("{\"key\":\"omb-key-1234567890\",\"actsAsOwner\":false}")
                is NovaMausWork.KeyClass.Confined)
        check("keys.malformed",
            NovaMausWork.classifyKeyMaterial("") is NovaMausWork.KeyClass.RefusedMalformed &&
                NovaMausWork.classifyKeyMaterial("short") is NovaMausWork.KeyClass.RefusedMalformed &&
                NovaMausWork.classifyKeyMaterial("has spaces in it") is NovaMausWork.KeyClass.RefusedMalformed &&
                NovaMausWork.classifyKeyMaterial("{not json") is NovaMausWork.KeyClass.RefusedMalformed &&
                NovaMausWork.classifyKeyMaterial("{\"botId\":\"bot-7\"}") is NovaMausWork.KeyClass.RefusedMalformed)

        // ---------- §BOTKEYS — store, spend, tamper ----------
        val stored = NovaMausWork.storeBotKey("bot-7", "Ledger Hound", "omb-key-1234567890", 1_000L)
        check("keys.store", stored is NovaMausWork.StoreOutcome.Stored)
        val slotAfter = NovaMausWork.parseKeySlot(mem.slots[NovaMausWork.VAULT_SLOT_BOTKEYS])
        check("keys.store.record",
            slotAfter.getJSONObject("bot-7").getString("policy") == NovaMausWork.POLICY_CONFINED &&
                slotAfter.getJSONObject("bot-7").getString("name") == "Ledger Hound")
        val mismatch = NovaMausWork.storeBotKey("bot-9", "Other", "{\"botId\":\"bot-7\",\"key\":\"omb-key-1234567890\"}", 1_000L)
        check("keys.store.bot-mismatch-refused", mismatch is NovaMausWork.StoreOutcome.Refused)
        val markedStore = NovaMausWork.storeBotKey("bot-9", "Other",
            "{\"botId\":\"bot-9\",\"key\":\"omb-key-1234567890\",\"actsAsOwner\":true}", 1_000L)
        check("keys.store.marked-refused", markedStore is NovaMausWork.StoreOutcome.Refused &&
            !NovaMausWork.parseKeySlot(mem.slots[NovaMausWork.VAULT_SLOT_BOTKEYS]).has("bot-9"))

        val http = FakeHttp()
        val link = FakeLink()
        val replied = NovaMausWork.botApiMessage(link, http, "bot-7", "status?")
        check("keys.spend.replied", replied is NovaMausWork.ThreadOutcome.Replied &&
            (replied as NovaMausWork.ThreadOutcome.Replied).reply == "done" &&
            http.calls.size == 1 &&
            http.calls[0].first == "https://hooks.example.test/hooks/api/bots/bot-7/messages" &&
            http.calls[0].second == "omb-key-1234567890",
            "outcome=$replied calls=${http.calls}")
        val pendingHttp = FakeHttp { _, _, _ ->
            NovaMausWork.CallResult.Answered(200, "{\"thread\":\"t2\",\"status\":\"needs_approval\"}")
        }
        val pending = NovaMausWork.botApiMessage(link, pendingHttp, "bot-7", "do it")
        check("keys.spend.pending-approval", pending is NovaMausWork.ThreadOutcome.Pending &&
            (pending as NovaMausWork.ThreadOutcome.Pending).status == "needs_approval")
        // Tamper: the stored record's policy is rewritten — the
        // call must refuse BEFORE the key leaves the vault.
        val tampered = NovaMausWork.parseKeySlot(mem.slots[NovaMausWork.VAULT_SLOT_BOTKEYS])
        tampered.getJSONObject("bot-7").put("policy", "acts-as-owner")
        mem.slots[NovaMausWork.VAULT_SLOT_BOTKEYS] = tampered.toString()
        val httpAfterTamper = FakeHttp()
        val refusedSpend = NovaMausWork.botApiMessage(link, httpAfterTamper, "bot-7", "status?")
        check("keys.spend.tampered-policy-refused", refusedSpend is NovaMausWork.ThreadOutcome.Refused &&
            httpAfterTamper.calls.isEmpty(), "outcome=$refusedSpend")
        // Restore + forget.
        NovaMausWork.storeBotKey("bot-7", "Ledger Hound", "omb-key-1234567890", 2_000L)
        check("keys.forget", NovaMausWork.forgetBotKey("bot-7") &&
            NovaMausWork.botApiMessage(link, FakeHttp(), "bot-7", "hi") is NovaMausWork.ThreadOutcome.Refused)
        check("keys.reply-shapes",
            NovaMausWork.parseBotApiReply("{\"thread\":\"t\",\"reply\":\"r\"}") is NovaMausWork.ThreadOutcome.Replied &&
                NovaMausWork.parseBotApiReply("{\"thread\":\"t\",\"status\":\"working\"}") is NovaMausWork.ThreadOutcome.Pending &&
                NovaMausWork.parseBotApiReply("{\"reply\":\"r\"}") == null &&
                NovaMausWork.parseBotApiReply("junk") == null)

        // ---------- §LIFECYCLE — verb mapping ----------
        fun mapping(intent: NovaMausWork.LifecycleIntent, q: String? = null) =
            NovaMausWork.lifecycleMapping(intent, "bot-7", q)
        val start = mapping(NovaMausWork.LifecycleIntent.START)
        check("life.start", start is NovaMausWork.LifecycleMapping.Call &&
            (start as NovaMausWork.LifecycleMapping.Call).method == "POST" &&
            start.path == "/api/bots/bot-7/messages")
        val interrupt = mapping(NovaMausWork.LifecycleIntent.INTERRUPT)
        check("life.interrupt", interrupt is NovaMausWork.LifecycleMapping.Call &&
            (interrupt as NovaMausWork.LifecycleMapping.Call).path == "/api/bots/bot-7/interrupt")
        check("life.pause-not-hers", mapping(NovaMausWork.LifecycleIntent.PAUSE) is NovaMausWork.LifecycleMapping.NotHers)
        check("life.resume-not-hers", mapping(NovaMausWork.LifecycleIntent.RESUME) is NovaMausWork.LifecycleMapping.NotHers)
        check("life.steer-needs-queue", mapping(NovaMausWork.LifecycleIntent.STEER) is NovaMausWork.LifecycleMapping.NotHers &&
            (mapping(NovaMausWork.LifecycleIntent.STEER, "q1") as NovaMausWork.LifecycleMapping.Call).path ==
                "/api/bots/bot-7/queue/q1/steer")
        check("life.drop-needs-queue", mapping(NovaMausWork.LifecycleIntent.DROP_QUEUED) is NovaMausWork.LifecycleMapping.NotHers &&
            (mapping(NovaMausWork.LifecycleIntent.DROP_QUEUED, "q2") as NovaMausWork.LifecycleMapping.Call).method == "DELETE")
        check("life.state", (mapping(NovaMausWork.LifecycleIntent.STATE) as NovaMausWork.LifecycleMapping.Call).path ==
            "/api/bots/bot-7/overview")
        val lifeLink = FakeLink()
        val landed = NovaMausWork.runLifecycle(lifeLink, NovaMausWork.LifecycleIntent.INTERRUPT, "bot-7")
        check("life.run-lands", landed is NovaMausWork.LifecycleOutcome.Landed && lifeLink.calls.size == 1)
        val pauseRun = NovaMausWork.runLifecycle(lifeLink, NovaMausWork.LifecycleIntent.PAUSE, "bot-7")
        check("life.run-pause-refused-no-call", pauseRun is NovaMausWork.LifecycleOutcome.Refused &&
            lifeLink.calls.size == 1, "calls=${lifeLink.calls.size}")

        // ---------- §STOP — all attempted, all named ----------
        val stopLink = FakeLink(handler = { _, path, _ ->
            if (path.endsWith("/interrupt")) NovaMausWork.CallResult.Answered(500, "{}")
            else NovaMausWork.CallResult.Answered(200, "{}")
        })
        val stop = NovaMausWork.stopDeployed(stopLink, "bot-7", threadLive = true, queuedIds = listOf("q1", "q2"))
        check("stop.all-attempted", stopLink.calls.size == 3, "calls=${stopLink.calls}")
        check("stop.named-parts", stop.fired == listOf("drop-queued q1", "drop-queued q2") &&
            stop.failed.size == 1 && stop.failed[0].startsWith("interrupt") && !stop.allLanded,
            "fired=${stop.fired} failed=${stop.failed}")
        val stopOk = NovaMausWork.stopDeployed(FakeLink(), "bot-7", threadLive = true, queuedIds = listOf("q1"))
        check("stop.clean", stopOk.allLanded && stopOk.fired == listOf("interrupt", "drop-queued q1"))
        val stopUnpaired = NovaMausWork.stopDeployed(FakeLink(paired = false), "bot-7", true, listOf("q1"))
        check("stop.unpaired-named", stopUnpaired.fired.isEmpty() && stopUnpaired.failed.size == 1)

        // ---------- §ROOMWORK — her lines, never the host's ----------
        val receipt = NovaMausWork.DeployReceipt(
            "bot-7", "Ledger Hound", listOf("name", "instructions"),
            (NovaMausWork.deployPlan(design(), null) as NovaMausWork.PlanOutcome.Planned).plan.fields
                .filter { it.disposition == NovaMausWork.Disposition.HOST_APP_ONLY },
            "read back from the host's overview as 'Ledger Hound'"
        )
        val receiptLine = NovaMausRoomWork.deployReceiptLine(receipt)
        check("room.receipt-names-host-app-only",
            receiptLine.contains("His to set in the host app") && receiptLine.contains("tools"),
            "line=$receiptLine")
        val keyLine = NovaMausRoomWork.botKeyStoredLine("Ledger Hound")
        check("room.key-line-no-key", !keyLine.contains("omb-key") && keyLine.contains("confined-only"))
        val stopLineText = NovaMausRoomWork.stopLine("Ledger Hound", stop)
        check("room.stop-line", stopLineText.contains("drop-queued q1") && stopLineText.contains("Failed"))
        val threadLineText = NovaMausRoomWork.threadLine("Ledger Hound",
            NovaMausWork.ThreadOutcome.Pending("t2", "needs_approval"))
        check("room.approval-is-his", threadLineText.contains("never answer it for you"))
        // Source pin: the sink has exactly one seat — hers.
        val roomSrc = File(treeRoot, "project/src/com/nova/agent/NovaMausRoomWork.kt").readText()
        check("room.sink-one-seat",
            roomSrc.contains("fun postNovaLine") && !roomSrc.contains("postMausLine") &&
                !roomSrc.contains("SPEAKER_MAUS"))
        // Source pin: the work file carries no baked-key or
        // OpenRouter crossing — host-minted credentials only.
        val workSrc = File(treeRoot, "project/src/com/nova/agent/NovaMausWork.kt").readText()
        check("fence.no-her-keys-cross",
            !workSrc.contains("NOVA_BAKED_KEY") && !workSrc.contains("NovaBakedKeys") &&
                workSrc.contains("POLICY_CONFINED"))

        println("MausWorkFixture: $legs legs, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
