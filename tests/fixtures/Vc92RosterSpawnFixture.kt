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
 *     directions), every document carries frontmatter
 *     (name, slug, role) and the four sections (## Role,
 *     ## Method, ## What she may use, ## Limits), and the
 *     stale-terms census over the roster documents is clean.
 *     The foreign-runtime set is defined HERE and defended:
 *     "Hermes" / "Nous Research" (a foreign agent stack the
 *     original agency texts were adapted away from — the
 *     owner ordered zero such text), "macOS" / "brew install"
 *     / "your computer" (a desktop the phone Nova does not
 *     have), word-boundary "PC" (her work never runs on one;
 *     word-boundary so legitimate words containing the letters
 *     are not false hits), plus the vc73 name-swap set
 *     ("Claude Code", "~/.claude", "install.sh", "convert.sh").
 *     Subject-matter words (a cloud platform a security
 *     specialist studies, Electron as a subject) are NOT in
 *     the set: the census bans foreign MACHINERY she would
 *     run on, not the subjects her specialists know about.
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
 *     RosterExecutor (assets.execute), the worker loop is
 *     bounded at 4 rounds, the worker gate refusal exists, and
 *     the old floor-head persona ride text is GONE (a staffed
 *     turn never also rides the floor-head persona).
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
        val mdFiles = rosterDir.listFiles { f -> f.extension == "md" }?.toList() ?: emptyList()
        check("docs: exactly 100 documents", mdFiles.size == 100 && entries.size == 100)
        check("docs: index ↔ documents 1:1 both directions",
            entries.all { File(rosterDir, it.slug + ".md").isFile } &&
                mdFiles.map { it.name }.toSet() == entries.map { it.slug + ".md" }.toSet())
        check("docs: every document carries frontmatter (name, slug, role) + the four sections",
            entries.all { e ->
                val t = File(rosterDir, e.slug + ".md").readText(Charsets.UTF_8)
                t.startsWith("---") && t.contains("name: ${e.name}") && t.contains("slug: ${e.slug}") &&
                    t.contains("role: ") && t.contains("## Role") && t.contains("## Method") &&
                    t.contains("## What she may use") && t.contains("## Limits")
            })
        check("docs: every Method is numbered steps",
            entries.all { e ->
                val t = File(rosterDir, e.slug + ".md").readText(Charsets.UTF_8)
                val method = t.substringAfter("## Method").substringBefore("## What she may use")
                method.contains("\n1. ") && method.contains("\n2. ") && method.contains("\n3. ")
            })
        check("docs: every document names only her real toolset in 'What she may use'",
            entries.all { e ->
                val t = File(rosterDir, e.slug + ".md").readText(Charsets.UTF_8)
                val use = t.substringAfter("## What she may use").substringBefore("## Limits")
                // vc94 Order 12: google_workspace is REMOVED with
                // the Google connector — the roster docs' toolset
                // lists were swept of it in the same build.
                listOf("download_file", "phone_batch", "shell", "nova_calendar",
                    "nova_tabs", "skill_shelf", "messenger", "sms", "call_phone", "contacts",
                    "device_calendar", "notifications", "phone_settings", "apps", "device_files",
                    "web_search", "web_fetch", "speak").all { use.contains("`$it`") } &&
                    !use.contains("`google_workspace`")
            })
        val stale = listOf("Hermes", "Nous Research", "macOS", "brew install", "your computer",
            "Claude Code", "~/.claude", "install.sh", "convert.sh")
        val pcWord = Regex("""\bPC\b""")
        check("docs: stale-terms census clean (foreign-runtime set defined in this fixture's header)",
            mdFiles.all { f ->
                val t = f.readText(Charsets.UTF_8)
                stale.none { t.contains(it) } && !pcWord.containsMatchIn(t)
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
        val five = listOf("backend-architect", "frontend-developer", "code-reviewer", "api-tester", "sre").map { subtask(it) }
        val bound = RosterExecutor.execute(five, entries, loader, boundRunner, poolSize = 2)
        check("executor: bounded pool holds (5 workers, pool 2, max active ≤ 2) and all land in order",
            max2.get() in 1..2 && bound.all { it.ok } && bound.map { it.slug } == five.map { it.slug })
        // a single specialist executes as one worker
        val single = RosterExecutor.execute(listOf(subtask("sre")), entries, loader, boundRunner, poolSize = 1)
        check("executor: a single specialist executes as one worker", single.size == 1 && single[0].ok)

        // ---------- 3. wiring source pins ----------
        val chatSrc = File(tree, "project/src/com/nova/agent/NovaChat.kt").readText(Charsets.UTF_8)
        // vc111 re-pin 2026-11-20: roster staffing takes the turn context first (shipped NovaChat.kt:5306, called :3829); the assets.execute( conjunct stands (:5332).
        check("wiring: NovaChat staffs through the executor (assets.execute) at rosterStaffingBlock",
            chatSrc.contains("assets.execute(") && chatSrc.contains("rosterStaffingBlock(ctx, userText)"))
        check("wiring: the worker brain loop is bounded at 4 rounds",
            chatSrc.contains("ROSTER_WORKER_MAX_ROUNDS = 4") && chatSrc.contains("while (rounds < ROSTER_WORKER_MAX_ROUNDS)"))
        check("wiring: gated worker calls return the named worker gate refusal (never block on a UI gate)",
            chatSrc.contains("Worker gate refusal —") && chatSrc.contains("executeWorkerTool"))
        check("wiring: worker subset is the named read-only set (vc94 Order 12: no google_workspace branch)",
            chatSrc.contains("\"device_calendar\" -> allowed(setOf(\"list_events\")") &&
                !chatSrc.contains("\"google_workspace\" -> allowed"))
        check("wiring: the floor-head persona ride is GONE — a staffed turn never rides the floor-head persona",
            !chatSrc.contains("WORKER ROSTER — for this job you are working as") &&
                chatSrc.contains("ROSTER WORKERS — this job was staffed"))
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
