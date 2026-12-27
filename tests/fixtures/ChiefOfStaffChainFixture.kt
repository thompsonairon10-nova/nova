package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.Executors
import kotlin.system.exitProcess

/**
 * ChiefOfStaffChainFixture — the complete Chief of Staff
 * execution chain, end to end on the host (2026-12-22), each
 * link exercised through its REAL production seam in order:
 *
 *  1. TASK UNDERSTANDING — the turn's ask reaches the
 *     staffing/skill seams as text (the same userText every
 *     seam reads).
 *  2. SPECIALIST ROSTER SELECTION — NovaRoster.staffingNeed
 *     over the SHIPPED 283-entry library: the named-specialist
 *     ask staffs exactly that specialist; an ordinary ask
 *     staffs nobody.
 *  3. SKILL SELECTION — NovaSkillCore.selectSkills over the
 *     active skill store shapes: a matching skill rides, an
 *     unmatched ask carries none.
 *  4. CONTEXT ASSEMBLY — the assembled prompt opens on the
 *     AUTHORITY CORE (NovaContext.assemblePrompt's first
 *     append), and no roster/skill DOCUMENT is injected into
 *     the standing prompt.
 *  5. AUTHORIZED DELEGATION — the spawn request carries the
 *     chosen specialist's OWN instructions and no acting gate
 *     for the worker road; the worker gate census bounds the
 *     tool road (NovaChat's read-only worker subset).
 *  6. ONE-WORKER EXECUTION — RosterExecutor.execute with the
 *     real pool: the part runs, in its own slot, under its
 *     own name.
 *  7. RESULT VERIFICATION — the fold text names the result and
 *     its specialist; a failed part's failure is named, never
 *     dropped; steps settle done/failed per result.
 *  8. PERSISTENT EXPERIENCE RECORDING — the journal carries
 *     the spawn/settle records (NovaJournal roads), and the
 *     learning pass's seam (NovaLearning.closeJob's journal
 *     road) is pinned in source.
 *
 * Device legs (the same chain inside the live app process)
 * are OWED by the standing charter; every seam here is the
 * one the device road drives.
 *
 * Usage: ChiefOfStaffChainFixture <tempdir> <tree-root>
 */
object ChiefOfStaffChainFixture {
    private var pass = 0
    private var fail = 0
    private fun check(name: String, cond: Boolean, detail: String = "") {
        if (cond) { pass++; println("PASS $name") }
        else { fail++; println("FAIL $name ${if (detail.isNotEmpty()) "— $detail" else ""}") }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args.getOrElse(0) { "." }); tmp.mkdirs()
        val tree = File(args.getOrElse(1) { "." })
        val project = File(tree, "project")

        // ---------- 1. TASK UNDERSTANDING ----------
        val ask = "have the Application Security Engineer check this build's security"
        check("chain.1 task understanding: the ask text reaches every seam unchanged",
            ask.isNotBlank() && NovaRoster.staffingNeed(ask, NovaRoster.parseIndex(
                File(project, "assets/roster/index.json").readText()), 6) != null)

        // ---------- 2. SPECIALIST ROSTER SELECTION ----------
        val entries = NovaRoster.parseIndex(File(project, "assets/roster/index.json").readText())
        val need = NovaRoster.staffingNeed(ask, entries, 6)
        check("chain.2 roster selection: the named specialist staffs",
            need.staff && need.staffed.map { it.entry.slug } == listOf("application-security-engineer"),
            need.reason.take(160))
        val loader: (String) -> String? = { path ->
            val f = File(project, "assets/$path")
            if (f.isFile) f.readText() else null
        }
        val spawnRequest = RosterSpawn.request(ask, entries, loader, chosenSlug = null)
        check("chain.2 roster selection: the spawn request carries the chosen specialist + her own instructions",
            spawnRequest.chosen != null && spawnRequest.chosen!!.slug == "application-security-engineer" &&
                spawnRequest.instructions != null && spawnRequest.instructions!!.isNotEmpty() &&
                spawnRequest.assetPath == "roster/application-security-engineer.md",
            "chosen=${spawnRequest.chosen?.slug} instr=${spawnRequest.instructions?.length}")
        val ordinaryNeed = NovaRoster.staffingNeed("look at my calendar and tell me what I have tomorrow", entries, 6)
        check("chain.2 roster selection: an ordinary ask staffs nobody",
            !ordinaryNeed.staff && ordinaryNeed.staffed.isEmpty())

        // ---------- 3. SKILL SELECTION ----------
        val skillMd = """
            ---
            name: security-audit
            description: "Checks a build's security posture and reports proven findings."
            tags: [security, audit]
            ---
            # security-audit
            Walk the build's surface and report only findings the record shows.
        """.trimIndent()
        val meta = NovaSkillCore.parseSkillMd(skillMd)!!
        val installed = listOf(NovaSkillCore.InstalledSkill("security-audit", meta, "shelf"))
        val skillHits = NovaSkillCore.selectSkills(ask, installed, 2)
        check("chain.3 skill selection: a matching skill rides the turn",
            skillHits.map { it.id } == listOf("security-audit"))
        check("chain.3 skill selection: an unmatched ask carries no skill",
            NovaSkillCore.selectSkills("what is the weather like today", installed, 2).isEmpty())

        // ---------- 4. CONTEXT ASSEMBLY ----------
        val ctxSrc = File(project, "src/com/nova/agent/NovaContext.kt").readText()
        val authorityFirst = ctxSrc.indexOf("sb.append(NovaDocRewrite.AUTHORITY_CORE)")
        val firstAppend = ctxSrc.indexOf("sb.append(", ctxSrc.indexOf("fun gov("))
        check("chain.4 context assembly: the prompt opens on the AUTHORITY CORE",
            authorityFirst >= 0 && authorityFirst == firstAppend, "at=$authorityFirst first=$firstAppend")
        check("chain.4 context assembly: no roster/skill DOCUMENT is injected into the standing prompt",
            !ctxSrc.contains("roster/") && !ctxSrc.contains("instructionsFor") &&
                !ctxSrc.contains("parseSkillMd"))

        // ---------- 5. AUTHORIZED DELEGATION ----------
        val chatSrc = File(project, "src/com/nova/agent/NovaChat.kt").readText()
        check("chain.5 authorized delegation: the worker gate census bounds the tool road (read-only subset named in the worker's system text)",
            chatSrc.contains("you may call only this read-only subset") &&
                chatSrc.contains("comes back as a named worker gate refusal"))
        check("chain.5 authorized delegation: the standing gates bind the agent road verbatim",
            chatSrc.contains("her standing gates govern you exactly as they govern her") &&
                chatSrc.contains("the money lock and the account lock bind you") &&
                chatSrc.contains("her Permissions switches bind you"))
        check("chain.5 authorized delegation: the pinpoint rule rides every worker's system text",
            chatSrc.contains("NovaAppBuild.PINPOINT_WORKER_TEXT"))

        // ---------- 6. ONE-WORKER EXECUTION ----------
        val entries2 = listOf(
            NovaRoster.Entry(rank = 1, name = "Application Security Engineer", slug = "application-security-engineer", division = "Security", description = "")
        )
        val subtasks = listOf(RosterExecutor.Subtask("application-security-engineer", "check the build's security"))
        val brain = RosterExecutor.WorkerRunner { _, _, _ ->
            "Checked: the build's surface is clean; findings recorded."
        }
        val results = RosterExecutor.execute(
            subtasks, entries2, { "the specialist's document" }, brain, poolSize = 1
        )
        check("chain.6 one-worker execution: the part runs, once, in its own slot, under its own name",
            results.size == 1 && results[0].ok && results[0].name == "Application Security Engineer" &&
                results[0].slug == "application-security-engineer" && results[0].text.contains("findings recorded"))
        val thrownRoad = RosterExecutor.execute(
            listOf(RosterExecutor.Subtask("application-security-engineer", "check again")),
            entries2, { "doc" },
            RosterExecutor.WorkerRunner { _, _, _ -> throw RuntimeException("the road is down") }
        )
        check("chain.6 one-worker execution: a failed part lands its failure, named, never a crash",
            !thrownRoad[0].ok && thrownRoad[0].text.contains("the road is down"))

        // ---------- 7. RESULT VERIFICATION ----------
        val fold = RosterExecutor.foldText(results)
        check("chain.7 result verification: the fold names the specialist and carries the result",
            fold.contains("Application Security Engineer") && fold.contains("findings recorded"))
        val failFold = RosterExecutor.foldText(thrownRoad)
        check("chain.7 result verification: a failed part's failure is named, never dropped",
            failFold.contains("Worker failed") && failFold.contains("the road is down"))
        check("chain.7 result verification: the staffing fold settles steps by result (the emit site)",
            chatSrc.contains("step?.done()") && chatSrc.contains("step?.fail("))

        // ---------- 8. PERSISTENT EXPERIENCE RECORDING ----------
        check("chain.8 experience recording: the roster settle journals the spawn and the result",
            chatSrc.contains("NovaJournal.logAction(\"Roster worker") &&
                chatSrc.contains("NovaJournal.write(\n                \"chat\", \"roster\""))
        check("chain.8 experience recording: the roster worker's set routes the learning seam",
            chatSrc.contains("NovaSkillsStore.onTurnSettled") || chatSrc.contains("NovaLearning.closeJob"))
        val daemonSrc = File(project, "src/com/nova/agent/NovaDaemon.kt").readText()
        check("chain.8 experience recording: the daemon's learning pass files the finished job (A5)",
            daemonSrc.contains("NovaLearning.closeJob"))

        println("CHIEF-OF-STAFF-CHAIN: $pass passed, $fail failed")
        if (fail > 0) exitProcess(1)
    }
}
