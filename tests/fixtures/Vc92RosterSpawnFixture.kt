package com.nova.agent

import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * Vc92RosterSpawnFixture — host proof for vc92 Lane I
 * (audit P-14 root fix + the 100 documents rewrite; owner
 * orders 2026-11-19 00:27 / 00:30 EST).
 *
 * Pins:
 *  1. Documents census — index ↔ documents 1:1 (both
 *     directions) over the shipped library, and every document
 *     carries the repo's own frontmatter (name, description).
 *     BUILD 144 RE-PINS (owner order 2026-12-06): the census
 *     count is the full agency-agents library (283, was the
 *     adapted 100); the adapted documents' form pins (their
 *     frontmatter slug/role lines, the four Nova sections,
 *     the numbered Method, the shipped-toolset list) and the
 *     stale-terms census left with the adaptation — the
 *     shipped documents are the repo's own, unadapted, and
 *     AgentRoadFixture carries the library's form proof.
 *  2. Executor proofs (the P-14 gap) — ≥2 workers overlap in
 *     time on the seam (a start latch neither can pass alone +
 *     a max-concurrency counter), fold order is SUBTASK order
 *     even when the second worker finishes first, one worker's
 *     forced failure surfaces NAMED in its own slot while the
 *     others land, an unknown slug is a named failure slot,
 *     the pool bound holds, and every spawn is named through
 *     the same onSpawn → NovaSteps seam NovaChat uses (steps
 *     carry the specialists' names and settle with outcomes).
 *  3. Wiring source pins — NovaChat staffs through
 *     RosterExecutor (assets.execute); the WORKER road's loop
 *     is bounded at 4 rounds (build 144 re-pin: the bound now
 *     reads through roundBound, and the AGENT road staffing
 *     takes is deadline-bound instead — AgentRoadFixture
 *     carries the agent road's pins); the worker gate refusal
 *     exists on the worker road; and the old floor-head persona
 *     ride text is GONE (a staffed turn never also rides the
 *     floor-head persona).
 *
 * What this does NOT prove: live multi-worker behaviour on
 * device (brain calls, tool subset against the real doors) —
 * that is the owner's on-device gate; this fixture proves the
 * seam, the fold and the shipped documents on the host.
 *
 * Usage: Vc92RosterSpawnFixture <projectRoot> <treeRoot>
 */
object Vc92RosterSpawnFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) { passes++; println("PASS $name") } else { failures++; println("FAIL $name") }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val project = File(args[0])
        val tree = File(args[1])
        val rosterDir = File(project, "assets/roster")
        val entries = NovaRoster.parseIndex(File(rosterDir, "index.json").readText(Charsets.UTF_8))
        val loader: (String) -> String? = { path ->
            val f = File(project, "assets/$path")
            if (f.isFile) f.readText(Charsets.UTF_8) else null
        }

        // ---------- 1. documents census ----------
        // BUILD 144 RE-PIN (owner order 2026-12-06): the adapted
        // documents' form pins stood here (frontmatter name/slug/
        // role, the four Nova sections, the numbered Method, the
        // 'What she may use' toolset list) with the stale-terms
        // census — all of it censused the ADAPTATION, and the
        // adaptation is deleted. The shipped documents are the
        // repo's own; what this census still proves is the
        // library's integrity (count, 1:1, the repo's frontmatter
        // on every file). The library's fuller form proof lives
        // in AgentRoadFixture.
        val mdFiles = rosterDir.listFiles { f -> f.extension == "md" }?.toList() ?: emptyList()
        check("docs: exactly 283 documents (the full library)", mdFiles.size == 283 && entries.size == 283)
        check("docs: index ↔ documents 1:1 both directions",
            entries.all { File(rosterDir, it.slug + ".md").isFile } &&
                mdFiles.map { it.name }.toSet() == entries.map { it.slug + ".md" }.toSet())
        check("docs: every document carries the repo's frontmatter (name + description)",
            entries.all { e ->
                val t = File(rosterDir, e.slug + ".md").readText(Charsets.UTF_8)
                val fm = if (t.startsWith("---")) t.split("---", limit = 3)[1] else ""
                fm.lines().any { it.startsWith("name:") && it.substringAfter("name:").trim().trim('"', '\'') == e.name } &&
                    fm.lines().any { it.startsWith("description:") && it.substringAfter("description:").trim().isNotEmpty() }
            })

        // ---------- 2. executor proofs ----------
        fun subtask(slug: String) = RosterExecutor.Subtask(slug, "task for $slug")
        val two = listOf(subtask("backend-architect"), subtask("frontend-developer"))

        // overlap: neither worker can finish until BOTH have started
        val startLatch = CountDownLatch(2)
        val active = AtomicInteger(0)
        val maxActive = AtomicInteger(0)
        val overlapRunner = RosterExecutor.WorkerRunner { st, _, _ ->
            val now = active.incrementAndGet()
            maxActive.accumulateAndGet(now) { a, b -> maxOf(a, b) }
            startLatch.countDown()
            val bothIn = startLatch.await(5, TimeUnit.SECONDS)
            Thread.sleep(if (st.slug == "backend-architect") 150 else 10) // first subtask finishes LAST
            active.decrementAndGet()
            if (!bothIn) throw IllegalStateException("ran alone — no overlap")
            "result of ${st.slug}"
        }
        val spawnNames = mutableListOf<String>()
        val stepsBySlug = mutableMapOf<String, NovaSteps.Step>()
        NovaSteps.beginTurn()
        val overlap = RosterExecutor.execute(two, entries, loader, overlapRunner, poolSize = 2,
            onSpawn = { st, entry ->
                if (entry != null) {
                    spawnNames.add(RosterExecutor.stepTitle(entry))
                    stepsBySlug[st.slug] = NovaSteps.emit("tool", "agents", RosterExecutor.stepTitle(entry), entry.division, tell = "spawn proof")
                }
            })
        check("executor: ≥2 workers overlapped in time (max concurrency 2 via latch + counter)",
            maxActive.get() == 2 && overlap.all { it.ok })
        check("executor: fold order is subtask order even though the second worker finished first",
            overlap.map { it.slug } == listOf("backend-architect", "frontend-developer") &&
                RosterExecutor.foldText(overlap).indexOf("Backend Architect") <
                RosterExecutor.foldText(overlap).indexOf("Frontend Developer"))
        check("executor: spawn steps named — one step per worker carrying the specialist's name",
            spawnNames == listOf("Worker: Backend Architect", "Worker: Frontend Developer") &&
                NovaSteps.steps().map { it.title } == spawnNames)
        for (r in overlap) { if (r.ok) stepsBySlug[r.slug]?.done() else stepsBySlug[r.slug]?.fail(r.text) }
        check("executor: spawn steps settle with their outcomes",
            NovaSteps.steps().all { it.state == "done" })

        // forced failure: named in its own slot, others land
        val failRunner = RosterExecutor.WorkerRunner { st, _, _ ->
            if (st.slug == "frontend-developer") throw RuntimeException("boom-forced")
            "ok from ${st.slug}"
        }
        val three = listOf(subtask("backend-architect"), subtask("frontend-developer"), subtask("code-reviewer"))
        val folded = RosterExecutor.execute(three, entries, loader, failRunner, poolSize = 3)
        check("executor: one worker's forced failure surfaces NAMED in its own slot while the others land",
            folded.size == 3 && folded[0].ok && folded[2].ok && !folded[1].ok &&
                folded[1].text.contains("Frontend Developer") && folded[1].text.contains("boom-forced") &&
                RosterExecutor.foldText(folded).contains("boom-forced"))
        // unknown slug: named failure slot, never a substitution
        val unknown = RosterExecutor.execute(listOf(subtask("nope-not-real")), entries, loader, failRunner, poolSize = 1)
        check("executor: unknown slug is a named failure slot",
            unknown.size == 1 && !unknown[0].ok && unknown[0].text.contains("nope-not-real"))
        // pool bound: 5 subtasks, pool 2 — never more than 2 active
        val active2 = AtomicInteger(0); val max2 = AtomicInteger(0)
        val boundRunner = RosterExecutor.WorkerRunner { st, _, _ ->
            val n = active2.incrementAndGet(); max2.accumulateAndGet(n) { a, b -> maxOf(a, b) }
            Thread.sleep(30); active2.decrementAndGet(); "ok ${st.slug}"
        }
        // Build 144 re-pin: the adapted roster's "sre" slug has
        // no file in the new library; the repo's own SRE carries
        // the slug "sre-site-reliability-engineer".
        val five = listOf("backend-architect", "frontend-developer", "code-reviewer", "api-tester", "sre-site-reliability-engineer").map { subtask(it) }
        val bound = RosterExecutor.execute(five, entries, loader, boundRunner, poolSize = 2)
        check("executor: bounded pool holds (5 workers, pool 2, max active ≤ 2) and all land in order",
            max2.get() in 1..2 && bound.all { it.ok } && bound.map { it.slug } == five.map { it.slug })
        // a single specialist executes as one worker
        val single = RosterExecutor.execute(listOf(subtask("sre-site-reliability-engineer")), entries, loader, boundRunner, poolSize = 1)
        check("executor: a single specialist executes as one worker", single.size == 1 && single[0].ok)

        // ---------- 3. wiring source pins ----------
        val chatSrc = File(tree, "project/src/com/nova/agent/NovaChat.kt").readText(Charsets.UTF_8)
        // vc111 re-pin 2026-11-20: roster staffing takes the turn context first (shipped NovaChat.kt:5306, called :3829); the assets.execute( conjunct stands (:5332).
        check("wiring: NovaChat staffs through the executor (assets.execute) at rosterStaffingBlock",
            chatSrc.contains("assets.execute(") && chatSrc.contains("rosterStaffingBlock(ctx, userText)"))
        // Build 144 re-pin: the loop bound now reads through
        // roundBound — the WORKER road keeps its 4-round cap;
        // the AGENT road (roster staffing) is deadline-bound
        // with no round cap (AgentRoadFixture pins that road).
        check("wiring: the worker road's brain loop is bounded at 4 rounds",
            chatSrc.contains("ROSTER_WORKER_MAX_ROUNDS = 4") &&
                chatSrc.contains("val roundBound = if (agent) Int.MAX_VALUE else ROSTER_WORKER_MAX_ROUNDS") &&
                chatSrc.contains("while (rounds < roundBound)"))
        check("wiring: gated worker calls on the worker road return the named worker gate refusal (never block on a UI gate)",
            chatSrc.contains("Worker gate refusal —") && chatSrc.contains("executeWorkerTool"))
        check("wiring: worker subset is the named read-only set (vc94 Order 12: no google_workspace branch)",
            chatSrc.contains("\"device_calendar\" -> allowed(setOf(\"list_events\")") &&
                !chatSrc.contains("\"google_workspace\" -> allowed"))
        // Build 144 re-pin: the deciding fold's header is the
        // agent road's now ("ROSTER AGENTS —"), presenting the
        // agents' work as their own; the ride text stays gone.
        check("wiring: the floor-head persona ride is GONE — a staffed turn never rides the floor-head persona",
            !chatSrc.contains("WORKER ROSTER — for this job you are working as") &&
                chatSrc.contains("ROSTER AGENTS — this job was staffed"))
        check("wiring: every spawn wears a named step in NovaChat (stepTitle seam at the emit site)",
            chatSrc.contains("RosterExecutor.stepTitle(entry)"))
        val rosterSrc = File(tree, "project/src/com/nova/agent/NovaRoster.kt").readText(Charsets.UTF_8)
        check("wiring: RosterSpawn.request preparation contract kept for its other callers",
            rosterSrc.contains("object RosterSpawn") && rosterSrc.contains("fun request(") &&
                rosterSrc.contains("object RosterExecutor"))

        println("VC92 ROSTER SPAWN FIXTURE: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
