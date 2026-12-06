package com.nova.agent

import java.io.File

/**
 * AgentRoadFixture — host proof for build 144 (owner order
 * 2026-12-06: "Delete the old and add the new repo and wire
 * it the way you just told me" — the agency-agents wiring).
 *
 * Pins:
 *  (a) WHOLE DOCUMENTS — the library's longest agent document
 *      (35k+ chars, far past the old 8,000-char worker cap)
 *      loads through NovaRoster.instructionsFor at its FULL
 *      length, byte for byte the shipped file; and the source
 *      pin shows the cap now applies only on the worker road
 *      (`if (!agent && ... ROSTER_INSTRUCTIONS_CAP)`).
 *  (b) THE DOCUMENT IS THE INSTRUCTIONS — for a sample of
 *      agents across divisions, instructionsFor returns exactly
 *      the shipped document's text, and RosterSpawn.request's
 *      prepared instructions for a chosen agent are that same
 *      full text (the payload the staffing runner receives).
 *  (c) HER FULL TOOL ROAD — source pins: the staffing path
 *      passes AgentRoad.AGENT (exactly one such call site);
 *      the agent run sends on the WORKING seat (her full set)
 *      while the WORKER seat stays the sealed 10-name read-only
 *      set for the bounded road; the agent door
 *      (executeAgentTool) executes through executeToolStepped —
 *      her own funnel — with NO background-jobs perm mark and
 *      no subset routing; the agent contract text names the
 *      locks that bind the agent (money lock, account lock,
 *      Permissions switches); the agent loop's one bound is
 *      the 300 s deadline (AGENT_RUN_DEADLINE_MS = 300_000L,
 *      no round cap — roundBound is Int.MAX_VALUE on the agent
 *      road); and the deciding fold presents the work as the
 *      agents' own ("ROSTER AGENTS — ... Their work stands in
 *      this turn as their own work").
 *  (d) OLD OUT, NEW IN — the shipped library parses to exactly
 *      NovaRoster.ROSTER_SIZE (283) entries, index ↔ files 1:1
 *      both directions, ranks 1..283 complete; the six old
 *      adapted-roster slugs that have no successor
 *      (appsec-engineer, incident-responder-security, model-qa,
 *      secrets-credential-engineer, senior-secops, sre) have
 *      NO file; NO shipped file carries the old adapted form
 *      (no "roster specialist she spawns" adaptation line, no
 *      frontmatter slug: line — the old files all carried one);
 *      every shipped file's frontmatter name matches its index
 *      entry; the MIT LICENSE.txt ships with the library; and
 *      none of the repo's 16 NEXUS framework documents (the
 *      strategy/ briefs, playbooks and runbooks — not agents)
 *      shipped as an agent file.
 *
 * What this does NOT prove: on-device behaviour (a live agent
 * run against the real brain and doors) — that is the owner's
 * on-device gate; this fixture proves the shipped library and
 * the wiring in the shipped source on the host.
 *
 * Usage: AgentRoadFixture <treeRoot> (or <tmpdir> <treeRoot>,
 * the freeze battery's convention — the tree is the last arg).
 */
object AgentRoadFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) { passes++; println("PASS $name") } else { failures++; println("FAIL $name") }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args.last())
        val project = File(tree, "project")
        val rosterDir = File(project, "assets/roster")
        val loader: (String) -> String? = { path ->
            val f = File(project, "assets/$path")
            if (f.isFile) f.readText(Charsets.UTF_8) else null
        }
        val entries = NovaRoster.parseIndex(File(rosterDir, "index.json").readText(Charsets.UTF_8))
        val mdFiles = rosterDir.listFiles { f -> f.extension == "md" }?.toList() ?: emptyList()

        // ---------- (d) census: new in ----------
        check("census: library parses to exactly ROSTER_SIZE entries (283)",
            entries.size == NovaRoster.ROSTER_SIZE && entries.size == 283)
        check("census: exactly 283 agent documents ship", mdFiles.size == 283)
        check("census: ranks 1..283 complete, in order",
            entries.map { it.rank } == (1..283).toList())
        check("census: slugs unique", entries.map { it.slug }.distinct().size == entries.size)
        check("census: index ↔ documents 1:1 both directions",
            entries.all { File(rosterDir, it.slug + ".md").isFile } &&
                mdFiles.map { it.name }.toSet() == entries.map { it.slug + ".md" }.toSet())
        check("census: every entry carries name + division + description",
            entries.all { it.name.isNotBlank() && it.division.isNotBlank() && it.description.isNotBlank() })
        check("census: the MIT licence ships with the library",
            File(rosterDir, "LICENSE.txt").let { it.isFile && it.readText(Charsets.UTF_8).contains("MIT License") })

        // ---------- (d) old out ----------
        val gone = listOf(
            "appsec-engineer", "incident-responder-security", "model-qa",
            "secrets-credential-engineer", "senior-secops", "sre"
        )
        check("old out: the six successor-less old slugs have no file",
            gone.all { !File(rosterDir, "$it.md").exists() && NovaRoster.entryFor(it, entries) == null })
        check("old out: no shipped file carries the adapted form (adaptation line / frontmatter slug line)",
            mdFiles.all { f ->
                val t = f.readText(Charsets.UTF_8)
                val fm = if (t.startsWith("---")) t.split("---", limit = 3)[1] else ""
                !t.contains("roster specialist she spawns") &&
                    fm.lines().none { it.startsWith("slug:") }
            })
        check("old out: every shipped file's frontmatter name matches its index entry",
            entries.all { e ->
                val t = File(rosterDir, e.slug + ".md").readText(Charsets.UTF_8)
                val fm = if (t.startsWith("---")) t.split("---", limit = 3)[1] else ""
                fm.lines().any { it.startsWith("name:") && it.substringAfter("name:").trim().trim('"', '\'') == e.name }
            })
        val nexusDocs = listOf(
            "EXECUTIVE-BRIEF.md", "QUICKSTART.md", "nexus-strategy.md",
            "phase-0-discovery.md", "phase-3-build.md", "phase-6-operate.md",
            "scenario-startup-mvp.md", "scenario-incident-response.md",
            "agent-activation-prompts.md", "handoff-templates.md"
        )
        check("old out: none of the repo's NEXUS framework documents shipped as an agent",
            nexusDocs.all { n -> mdFiles.none { it.name.equals(n, ignoreCase = true) } } &&
                mdFiles.none { it.readText(Charsets.UTF_8).contains("NEXUS — Network of EXperts") })

        // ---------- (a) whole documents ----------
        val longest = mdFiles.maxByOrNull { it.length() }!!
        val longestSlug = longest.name.removeSuffix(".md")
        val longestText = longest.readText(Charsets.UTF_8)
        check("whole: the longest agent document exceeds the old 8,000-char cap (${longestText.length} chars)",
            longestText.length > 8000)
        val loaded = NovaRoster.instructionsFor(longestSlug, entries, loader)
        check("whole: instructionsFor returns the longest document at FULL length, byte for byte",
            loaded != null && loaded.length == longestText.length && loaded == longestText)
        val overCap = mdFiles.count { it.length() > 8000 }
        check("whole: most of the library outgrew the old cap ($overCap of 283 documents over 8,000 chars)",
            overCap > 200)

        // ---------- (b) the document is the instructions ----------
        val sample = listOf("chief-of-staff", "frontend-developer", "mobile-app-builder", "language-translator")
        check("instructions: sample agents resolve in the library", sample.all { NovaRoster.entryFor(it, entries) != null })
        for (slug in sample) {
            val fileText = File(rosterDir, "$slug.md").readText(Charsets.UTF_8)
            check("instructions: $slug's payload is its full document",
                NovaRoster.instructionsFor(slug, entries, loader) == fileText)
        }
        val req = RosterSpawn.request("build me an Android app", entries, loader, chosenSlug = "mobile-app-builder")
        check("instructions: a staffed agent's prepared instructions are its full document",
            req.chosen?.slug == "mobile-app-builder" &&
                req.instructions == File(rosterDir, "mobile-app-builder.md").readText(Charsets.UTF_8))

        // ---------- (c) her full tool road (source pins) ----------
        val chatSrc = File(project, "src/com/nova/agent/NovaChat.kt").readText(Charsets.UTF_8)
        val brainsSrc = File(project, "src/com/nova/agent/NovaBrains.kt").readText(Charsets.UTF_8)
        check("road: the staffing path passes the AGENT road (exactly one such call site)",
            chatSrc.split("road = AgentRoad.AGENT").size - 1 == 1 &&
                chatSrc.contains("private enum class AgentRoad { WORKER, AGENT }"))
        check("road: the cap applies only on the worker road",
            chatSrc.contains("if (!agent && instructions.length > ROSTER_INSTRUCTIONS_CAP)"))
        check("road: the agent sends on her WORKING seat; the worker road keeps the WORKER seat",
            chatSrc.contains("withToolSeat(if (agent) NovaBrains.ToolSeat.WORKING else NovaBrains.ToolSeat.WORKER)"))
        check("road: the WORKER seat stays the sealed read-only set of 10",
            brainsSrc.contains("ToolSeat.WORKER -> setOf(") &&
                brainsSrc.substringAfter("ToolSeat.WORKER -> setOf(").substringBefore(")")
                    .let { block ->
                        listOf("contacts", "device_files", "device_calendar", "notifications", "sms",
                            "messenger", "nova_calendar", "email_list", "email_read", "email_search")
                            .all { block.contains("\"$it\"") }
                    })
        val agentDoor = chatSrc.substringAfter("private fun executeAgentTool").substringBefore("\n    /** vc84")
        check("road: the agent door executes through her own stepped funnel",
            agentDoor.contains("executeToolStepped(ctx, call)") && agentDoor.contains("NovaLoopHarness.afterCall"))
        check("road: the agent door carries no background-jobs mark and no subset routing",
            !agentDoor.contains("AGENT_BGJOBS") && !agentDoor.contains("withAgent") &&
                !agentDoor.contains("Worker gate refusal"))
        check("road: agent calls route to the agent door on the agent road only",
            chatSrc.contains("if (agent) executeAgentTool(ctx, c) else executeWorkerTool(ctx, c)"))
        check("road: the agent contract names the locks that bind the agent",
            chatSrc.contains("the money lock and the account lock bind you, and her Permissions switches bind you") &&
                chatSrc.contains("an approval gate asks the owner and you wait for his word"))
        check("road: the agent loop's one bound is the 300 s deadline, no round cap",
            chatSrc.contains("AGENT_RUN_DEADLINE_MS = 300_000L") &&
                chatSrc.contains("val roundBound = if (agent) Int.MAX_VALUE else ROSTER_WORKER_MAX_ROUNDS") &&
                chatSrc.contains("if (agent && System.currentTimeMillis() >= agentDeadline)"))
        check("road: the deciding fold presents the work as the agents' own",
            chatSrc.contains("ROSTER AGENTS — this job was staffed because") &&
                chatSrc.contains("Their work stands in this turn as their own work, under their names"))
        check("road: the bounded worker road still stands for shapes, bots and verifiers",
            chatSrc.contains("private fun executeWorkerTool(") &&
                chatSrc.contains("Worker gate refusal —") &&
                chatSrc.contains("ROSTER_WORKER_MAX_ROUNDS = 4"))

        println("AGENT ROAD FIXTURE: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
