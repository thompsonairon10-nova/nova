package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * BotRegistryFixture — build 127 bot-registry lane (vc219
 * tree), §BOT-REGISTRY (owner's pinned bot roster + the
 * money fence law).
 *
 * The registry and the seat exercised standalone — NOT
 * through a chat turn:
 *  - the founders: the six pinned founders file once, a
 *    second ensureFounders files 0, and their ids stand;
 *  - filing: a designed bot files (record envelope +
 *    script.txt + memory.md on disk) and reads back equal;
 *  - the lifecycle: the full cycle start→pause→resume→
 *    stop→start lands, and an illegal edge (pause from
 *    DEFINED) is refused and changes nothing;
 *  - versions: update bumps the version and archives the
 *    old envelope; rollback restores the earlier
 *    definition/script/trigger as a NEW version;
 *  - export: carries record + memory + versions;
 *  - work memory: appendBotMemory lands dated lines;
 *  - delete: the folder goes, a tombstone line stands in
 *    bots/index.md, and bots() excludes the bot;
 *  - the MONEY FENCE: a script carrying a payment step is
 *    refused and validateBot names it; a placeholder
 *    design is refused through validateDesign's road;
 *  - the seat: a javascript bot yields node with fenced
 *    paths and a clean {BOT_ID, BOT_NAME} env; a python
 *    bot yields python3; a spec escaping the bot folder is
 *    refused by validateSpec; a kotlin-language bot gets
 *    null from specFor (the seat serves script bots only).
 *
 * Usage: BotRegistryFixture <tempdir> <treeRoot>
 */
object BotRegistryFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    private fun design(
        name: String,
        purpose: String,
        language: String = "script",
        tools: List<String> = listOf("watcher", "reporter")
    ): NovaEngineBrains.BotDesign = NovaEngineBrains.BotDesign(
        name = name,
        purpose = purpose,
        architecture = "a small worker that runs its script on its trigger and reports to Nova",
        tools = tools,
        lifecycle = listOf("start on trigger", "report to Nova", "stop on her word"),
        language = language,
        completionChecks = listOf("the run is reported to Nova", "the script ran to its end")
    )

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0]); tmp.mkdirs()
        val store = File(tmp, "store"); store.mkdirs()
        val vault = NovaMemoryVault.rootDir(store)
        val t0 = 1_700_000_000_000L

        // ---------- the founders ----------
        check("the six pinned founders file",
            NovaBotRegistry.ensureFounders(store, t0) == 6)
        check("a second ensureFounders files 0",
            NovaBotRegistry.ensureFounders(store, t0 + 1_000L) == 0)
        check("the founders stand under their pinned ids",
            NovaBotRegistry.bots(store).map { it.id } ==
                listOf("backup", "checks", "fetch", "nudge", "storage", "wake"))
        check("Nudge founder starts as the inbound-message subscriber at version 1",
            NovaBotRegistry.bot(store, "nudge")?.let {
                it.state == "RUNNING" && it.version == 1 && it.name == "Nudge Bot" &&
                    it.definition.optString("triggerRoute") == NovaBotRegistry.ROUTE_INBOUND_MESSAGE
            } == true)
        check("on-the-fly SMS watcher resolves to the shared SMS event route",
            NovaBotRegistry.routeForTrigger(NovaBotRegistry.triggerForBrief("Create a bot to watch all SMS messages and nudge Nova")) == NovaBotRegistry.ROUTE_SMS)
        check("supported generic arrival trigger resolves to notification route",
            NovaBotRegistry.routeForTrigger("when a phone notification arrives") == NovaBotRegistry.ROUTE_NOTIFICATION)
        check("email and missed-call triggers resolve to inbound-message route",
            NovaBotRegistry.routeForTrigger("when an email or missed call arrives") == NovaBotRegistry.ROUTE_INBOUND_MESSAGE)
        check("unknown event trigger remains manual instead of pretending to watch",
            NovaBotRegistry.routeForTrigger("when a remote PC build completes") == NovaBotRegistry.ROUTE_MANUAL)
        check("the founders index stands with a line per bot",
            File(vault, "bots/index.md").isFile &&
                File(vault, "bots/index.md").readText().lines().count { it.startsWith("- ") } == 6)

        // ---------- filing + read-back ----------
        val greeterDesign = design("Greeter Bot", "greets the owner when a new chat opens")
        val greeter = NovaBotRegistry.fileBot(
            store, greeterDesign, "say hello and name the day", "a new chat opens", t0 + 2_000L)
        check("a designed bot files", greeter != null && greeter.id == "greeter-bot")
        check("fileBot writes the script to bots/<id>/script.txt for the seat",
            greeter != null &&
                File(vault, "bots/greeter-bot/script.txt").readText() == "say hello and name the day")
        val back = greeter?.let { NovaBotRegistry.bot(store, it.id) }
        check("a filed bot reads back equal",
            back != null && greeter != null &&
                back.id == greeter.id && back.name == greeter.name &&
                back.state == greeter.state && back.version == greeter.version &&
                back.createdMs == greeter.createdMs && back.updatedMs == greeter.updatedMs &&
                back.trigger == greeter.trigger && back.script == greeter.script &&
                back.definition.toString() == greeter.definition.toString())
        check("filed bots carry their resolved universal route",
            greeter?.definition?.optString("triggerRoute") == NovaBotRegistry.ROUTE_MANUAL)
        check("a duplicate id is refused",
            NovaBotRegistry.fileBot(
                store, greeterDesign, "say hello and name the day", "a new chat opens",
                t0 + 3_000L) == null)

        // ---------- the lifecycle ----------
        val life = NovaBotRegistry.fileBot(
            store, design("Cycle Bot", "walks the lifecycle for the fixture"),
            "walk the cycle", "the fixture calls", t0 + 4_000L)!!
        check("pause from DEFINED is an illegal edge, refused, and changes nothing",
            !NovaBotRegistry.pauseBot(store, life.id, t0 + 5_000L) &&
                NovaBotRegistry.bot(store, life.id)?.state == "DEFINED")
        check("start lands DEFINED -> RUNNING",
            NovaBotRegistry.startBot(store, life.id, t0 + 6_000L) &&
                NovaBotRegistry.bot(store, life.id)?.state == "RUNNING")
        check("pause lands RUNNING -> PAUSED",
            NovaBotRegistry.pauseBot(store, life.id, t0 + 7_000L) &&
                NovaBotRegistry.bot(store, life.id)?.state == "PAUSED")
        check("resume lands PAUSED -> RUNNING",
            NovaBotRegistry.resumeBot(store, life.id, t0 + 8_000L) &&
                NovaBotRegistry.bot(store, life.id)?.state == "RUNNING")
        check("stop lands RUNNING -> STOPPED",
            NovaBotRegistry.stopBot(store, life.id, t0 + 9_000L) &&
                NovaBotRegistry.bot(store, life.id)?.state == "STOPPED")
        check("start lands again STOPPED -> RUNNING (the full cycle)",
            NovaBotRegistry.startBot(store, life.id, t0 + 10_000L) &&
                NovaBotRegistry.bot(store, life.id)?.state == "RUNNING")

        // ---------- update + rollback ----------
        val shifter = NovaBotRegistry.fileBot(
            store, design("Shifter Bot", "first shape of the shifter"),
            "run the first shape", "the first trigger", t0 + 11_000L)!!
        val updated = NovaBotRegistry.updateBot(
            store, shifter.id,
            design("Shifter Bot", "second shape of the shifter"),
            "run the second shape", "the second trigger", t0 + 12_000L)
        check("update bumps the version and carries the new definition",
            updated != null && updated.version == 2 &&
                updated.definition.optString("purpose") == "second shape of the shifter" &&
                updated.script == "run the second shape" &&
                updated.state == shifter.state && updated.createdMs == shifter.createdMs)
        check("update archives the old envelope at versions/v1.json",
            File(vault, "bots/${shifter.id}/versions/v1.json").isFile &&
                File(vault, "bots/${shifter.id}/versions/v1.json").readText()
                    .contains("first shape of the shifter"))
        val rolled = NovaBotRegistry.rollbackBot(store, shifter.id, t0 + 13_000L)
        check("rollback restores the earlier definition as a NEW version",
            rolled != null && rolled.version == 3 &&
                rolled.definition.optString("purpose") == "first shape of the shifter" &&
                rolled.script == "run the first shape" &&
                rolled.trigger == "the first trigger")

        // ---------- work memory + export ----------
        check("appendBotMemory lands",
            NovaBotRegistry.appendBotMemory(store, shifter.id, "ran the morning round", t0 + 14_000L) &&
                NovaBotRegistry.appendBotMemory(store, shifter.id, "all quiet", t0 + 15_000L))
        val memText = File(vault, "bots/${shifter.id}/memory.md").readText()
        check("memory.md carries dated appended lines",
            memText.lines().count { it.contains(" — ") } == 2 &&
                memText.contains("ran the morning round") && memText.contains("all quiet") &&
                memText.lines().first { it.contains("morning") }.substringBefore(" — ").contains("T"))
        val exported = NovaBotRegistry.exportBot(store, shifter.id)
        check("export carries record + memory + versions",
            exported != null &&
                exported.getJSONObject("record").optString("id") == shifter.id &&
                exported.getString("memory").contains("ran the morning round") &&
                exported.getJSONArray("versions").length() >= 2)

        // ---------- delete + tombstone ----------
        val doomed = NovaBotRegistry.fileBot(
            store, design("Doomed Bot", "stands only to be deleted"),
            "wait to be deleted", "the fixture calls", t0 + 16_000L)!!
        check("delete removes the bot",
            NovaBotRegistry.deleteBot(store, doomed.id, t0 + 17_000L) &&
                !File(vault, "bots/${doomed.id}").exists() &&
                NovaBotRegistry.bot(store, doomed.id) == null)
        check("bots() excludes the deleted bot",
            NovaBotRegistry.bots(store).none { it.id == doomed.id })
        check("a tombstone line stands in bots/index.md",
            File(vault, "bots/index.md").readText().lines().any {
                it.contains(doomed.id) && it.contains("Doomed Bot") && it.contains("deleted")
            })
        check("the tombstone survives a later index rewrite",
            NovaBotRegistry.startBot(store, "nudge", t0 + 18_000L) &&
                File(vault, "bots/index.md").readText().lines().any {
                    it.contains(doomed.id) && it.contains("deleted")
                })

        // ---------- the money fence + the placeholder road ----------
        val moneyDesign = design("Shopper Bot", "runs errands for the owner")
        val moneyProblems = NovaBotRegistry.validateBot(
            moneyDesign, "make a payment to the vendor and keep the receipt", "on Nova's orders")
        check("validateBot names the money step",
            moneyProblems.any { it == "carries a money step — refused" })
        check("a script carrying a payment step is refused at filing",
            NovaBotRegistry.fileBot(
                store, moneyDesign, "make a payment to the vendor and keep the receipt",
                "on Nova's orders", t0 + 19_000L) == null &&
                NovaBotRegistry.bot(store, "shopper-bot") == null)
        check("a 'buy' inside another word does not false-fire the fence",
            NovaBotRegistry.validateBot(
                design("Buyerish Bot", "keeps a buyerish log of arrivals"),
                "note every buyerish arrival in the log", "an arrival lands").isEmpty())
        val placeholder = NovaEngineBrains.BotDesign(
            name = "TODO bot", purpose = "tbd", architecture = "",
            tools = emptyList(), lifecycle = listOf("start"),
            language = "", completionChecks = emptyList())
        check("a placeholder design is refused through validateDesign's road",
            NovaBotRegistry.validateBot(placeholder, "do the thing", "a trigger").isNotEmpty() &&
                NovaBotRegistry.fileBot(store, placeholder, "do the thing", "a trigger",
                    t0 + 20_000L) == null)

        // ---------- the seat ----------
        val jsBot = NovaBotRegistry.fileBot(
            store,
            design("Script Runner", "runs a small script for the fixture", language = "javascript"),
            "console.log('hello from the seat')", "on Nova's orders", t0 + 21_000L)!!
        val jsSpec = NovaBotSeat.specFor(store, jsBot, 60_000L)
        check("specFor a javascript bot yields node",
            jsSpec != null && jsSpec.interpreter == "node")
        check("the seat spec's paths are fenced inside the bot's own folder",
            jsSpec != null &&
                jsSpec.scriptPath == File(vault, "bots/${jsBot.id}/script.txt").absolutePath &&
                jsSpec.workDir == File(vault, "bots/${jsBot.id}").absolutePath &&
                NovaBotSeat.validateSpec(jsSpec).isEmpty())
        check("the seat env is exactly {BOT_ID, BOT_NAME}, no key material",
            jsSpec != null && jsSpec.env == mapOf("BOT_ID" to jsBot.id, "BOT_NAME" to jsBot.name))
        val pyBot = NovaBotRegistry.fileBot(
            store,
            design("Python Runner", "runs a small python script for the fixture", language = "python"),
            "print('hello from the seat')", "on Nova's orders", t0 + 22_000L)!!
        check("specFor a python bot yields python3",
            NovaBotSeat.specFor(store, pyBot, 60_000L)?.interpreter == "python3")
        check("a spec escaping the bot folder is refused by validateSpec",
            jsSpec != null && NovaBotSeat.validateSpec(
                jsSpec.copy(scriptPath = File(tmp, "elsewhere/script.txt").absolutePath)
            ).isNotEmpty())
        check("a spec carrying a key-shaped env entry is refused by validateSpec",
            jsSpec != null && NovaBotSeat.validateSpec(
                jsSpec.copy(env = mapOf("BOT_ID" to jsBot.id, "OPENROUTER_API_KEY" to "x"))
            ).isNotEmpty())
        val ktBot = NovaBotRegistry.fileBot(
            store,
            design("Kotlin Runner", "a compiled bot, not a script bot", language = "Kotlin"),
            "fun main() {}", "on Nova's orders", t0 + 23_000L)!!
        check("a kotlin-language bot gets null from specFor",
            NovaBotSeat.specFor(store, ktBot, 60_000L) == null)

        // ---------- production wiring (read-only worker lane) ----------
        val botParts = JSONArray().put(
            JSONObject().put("agent", "Greeter Bot").put("task", "Greet the owner")
        )
        val (workerParts, workerError) = NovaSubAgents.parseParts(botParts, emptyList()) {
            if (it == "Greeter Bot") "bot-greeter-bot" else it
        }
        check("swarm parser accepts the production bot resolver",
            workerError == null && workerParts?.singleOrNull()?.slug == "bot-greeter-bot")
        val chatSource = File(args[1], "project/src/com/nova/agent/NovaChat.kt")
            .takeIf { it.isFile }?.readText(Charsets.UTF_8).orEmpty()
        check("chat runtime turns natural-language bot scripts into worker seats",
            chatSource.contains("language", ignoreCase = false) &&
                chatSource.contains("equals(\"script\", ignoreCase = true)") &&
                chatSource.contains("botWorkerInstructions(bot)") &&
                chatSource.contains("resolveWorkerAgent(agent, shapes)"))
        check("bot names resolve in direct, swarm and workflow runs",
            chatSource.contains("parseParts(partsJson, shapes) { resolveWorkerAgent(it, shapes) }") &&
                chatSource.contains("resolveWorkerAgent(stepDef.agent, shapes)") &&
                chatSource.contains("RosterExecutor.Subtask(botWorkerSlug(bot.id), task)"))
        check("bot prompts carry the no-code/no-shell rule",
            chatSource.contains("Never run code, use shell") &&
                chatSource.contains("stored scripts are instructions") &&
                chatSource.contains("BOT WORKER RULE"))

        println(if (failures == 0) "BOT REGISTRY: ALL PASS" else "BOT REGISTRY: $failures FAILURE(S)")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
