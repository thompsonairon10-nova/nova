package com.nova.agent

import java.io.File

/**
 * AgentUseFixture — host proof for the agent-use rule (owner
 * order 2026-11-25, monitor Episode 21): Nova does a job
 * HERSELF by default; her roster workers are staffed only on a
 * need the job itself states — it names the specialist, or it
 * carries separate tracks that can run at once — and when
 * workers are used, the job's record names WHY.
 *
 * The behaviour under proof is NovaRoster.staffingNeed (the
 * pure-core verdict the staffing path now obeys) plus the
 * RosterExecutor seam it feeds; NovaChat's wiring is pinned at
 * source in section R, the same split Vc92RosterSpawnFixture
 * uses (the seam proven here, the wiring pinned there).
 *
 * Sections:
 *  D — DIRECT IS THE DEFAULT: ordinary jobs whose shortlists
 *      clear the shipped score floor (the old gate staffed
 *      every one of them) now staff NOBODY, and run through
 *      the staffing-path model with zero worker invocations.
 *  N — NAMED SPECIALIST: a job that names its specialist
 *      staffs exactly that specialist, with the need stated.
 *  P — PARALLEL TRACKS: a job carrying separate tracks staffs
 *      one worker per track and the workers actually execute
 *      through the seam, in track order.
 *  R — THE RECORD: NovaChat's staffing path consults the need
 *      verdict before any execution, returns "" on no need,
 *      and writes the need into the journal line and the fold
 *      the deciding turn reads — the job's record says why.
 *
 * Usage: AgentUseFixture <scratchDir> <treeRoot>
 */
object AgentUseFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    /** The staffing floor the shipped path uses (NovaChat's
     *  ROSTER_MIN_SCORE): one name-word hit. */
    private const val FLOOR = 6

    /** The old gate, restated: the shipped score floor alone. */
    private fun oldGateStaffs(jobText: String, entries: List<NovaRoster.Entry>): List<NovaRoster.Candidate> =
        NovaRoster.candidates(jobText, entries).filter { it.score >= FLOOR }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        val project = File(tree, "project")
        val rosterDir = File(project, "assets/roster")
        val entries = NovaRoster.parseIndex(File(rosterDir, "index.json").readText())
        check("setup: the shipped roster index parses to 100 entries", entries.size == NovaRoster.ROSTER_SIZE)
        val loadText: (String) -> String? = { path ->
            val f = File(project, "assets/$path")
            if (f.isFile) f.readText() else null
        }

        // The staffing path, modelled at the seam exactly as
        // NovaChat.rosterStaffingBlock runs it after the fix:
        // verdict first; no need → nothing executes; need →
        // the verdict's workers execute through RosterExecutor.
        var workerRuns = 0
        val spawnNames = ArrayList<String>()
        fun staffAndRun(jobText: String): List<RosterExecutor.WorkerResult> {
            val need = NovaRoster.staffingNeed(jobText, entries, FLOOR)
            if (!need.staff) return emptyList()
            val subtasks = need.staffed.map { cand ->
                RosterExecutor.Subtask(cand.entry.slug, "Job from the owner: $jobText")
            }
            return RosterExecutor.execute(
                subtasks, entries, loadText,
                RosterExecutor.WorkerRunner { st, entry, _ ->
                    workerRuns++
                    "Result of ${entry.name}'s part."
                },
                poolSize = 3,
                onSpawn = { _, entry -> if (entry != null) spawnNames.add(entry.name) }
            )
        }

        // ---------- D. direct is the default ----------
        val ordinary = listOf(
            "check my email for the invoice",
            "write a post for my business page about the new hours",
            "review my spending this month and tell me where the money went",
            // Two asks joined by a plain "and" are one job, not
            // stated parallel tracks — she does it herself.
            "write the launch post copy for my business page and check my email for the photographer's reply"
        )
        for ((i, job) in ordinary.withIndex()) {
            check("D${i + 1}a the old gate staffed this job (shortlist clears the floor)",
                oldGateStaffs(job, entries).isNotEmpty())
            val need = NovaRoster.staffingNeed(job, entries, FLOOR)
            check("D${i + 1}b the need verdict staffs nobody", !need.staff && need.staffed.isEmpty())
            val before = workerRuns
            val results = staffAndRun(job)
            check("D${i + 1}c no agent is spawned for it", results.isEmpty() && workerRuns == before)
        }
        val plain = "look at my calendar and tell me what I have tomorrow"
        check("D5 a job under the floor staffs nobody, as before",
            oldGateStaffs(plain, entries).isEmpty() &&
                !NovaRoster.staffingNeed(plain, entries, FLOOR).staff)

        // ---------- N. the job names the specialist ----------
        val namedJob = "have the AppSec Engineer check this build's security"
        val namedNeed = NovaRoster.staffingNeed(namedJob, entries, FLOOR)
        check("N1 the named-specialist job staffs", namedNeed.staff)
        check("N2 exactly the named specialist staffs",
            namedNeed.staffed.map { it.entry.slug } == listOf("appsec-engineer"))
        check("N3 the reason names the specialist and the naming",
            namedNeed.reason.contains("AppSec Engineer") && namedNeed.reason.contains("by name"))
        run {
            val before = workerRuns
            val results = staffAndRun(namedJob)
            check("N4 the named worker actually runs, once",
                results.size == 1 && results[0].ok && workerRuns == before + 1)
        }

        // ---------- P. separate tracks ----------
        val parallelJob =
            "write the launch post copy for my business page; at the same time, check my email for the photographer's reply"
        val parNeed = NovaRoster.staffingNeed(parallelJob, entries, FLOOR)
        check("P1 the separate-tracks job staffs", parNeed.staff)
        check("P2 one worker per track, in track order",
            parNeed.staffed.map { it.entry.slug } ==
                listOf("content-creator", "email-intelligence-engineer"))
        check("P3 the reason states the tracks and names both workers",
            parNeed.reason.contains("separate tracks") &&
                parNeed.reason.contains("Content Creator") &&
                parNeed.reason.contains("Email Intelligence Engineer"))
        run {
            spawnNames.clear()
            val before = workerRuns
            val results = staffAndRun(parallelJob)
            check("P4 both track workers execute and return, in track order",
                results.size == 2 && results.all { it.ok } && workerRuns == before + 2 &&
                    spawnNames == listOf("Content Creator", "Email Intelligence Engineer"))
        }
        // Same two asks with the separator dropped are ONE job:
        // the tracks must be stated, not inferred from content.
        val joinedJob =
            "write the launch post copy for my business page, check my email for the photographer's reply"
        check("P5 the same asks without a stated split staff nobody",
            !NovaRoster.staffingNeed(joinedJob, entries, FLOOR).staff)

        // ---------- R. the record ----------
        val chatSrc = File(project, "src/com/nova/agent/NovaChat.kt").readText()
        val sliceStart = chatSrc.indexOf("private fun rosterStaffingBlock")
        val sliceEnd = chatSrc.indexOf("private fun runRosterWorker")
        check("R0 the staffing slice is found", sliceStart >= 0 && sliceEnd > sliceStart)
        val slice = if (sliceStart >= 0 && sliceEnd > sliceStart) chatSrc.substring(sliceStart, sliceEnd) else ""
        check("R1 the staffing path consults the need verdict",
            slice.contains("NovaRoster.staffingNeed(userText, assets.entries(), ROSTER_MIN_SCORE)"))
        check("R2 the verdict stands before any worker executes",
            slice.indexOf("staffingNeed(") >= 0 &&
                slice.indexOf("staffingNeed(") < slice.indexOf("assets.execute("))
        check("R3 no stated need returns the empty block (no spawn)",
            slice.contains("if (!need.staff) return \"\""))
        val dollar = '$'
        check("R4 the journal staffing line carries the need",
            slice.contains("need: $dollar{need.reason}"))
        check("R5 the fold the deciding turn reads names the need",
            slice.contains("staffed because $dollar{need.reason}"))

        println("AGENT-USE FIXTURE: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
