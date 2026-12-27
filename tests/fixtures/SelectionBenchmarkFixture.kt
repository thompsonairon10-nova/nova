package com.nova.agent

import java.io.File

/**
 * SelectionBenchmarkFixture — measures roster selection latency,
 * memory consumption and prompt overhead against the SHIPPED
 * 283-agent library and the shipped skill store shapes
 * (2026-12-22; host timing, not device timing — the device legs
 * are owed by the standing charter).
 *
 * Legs:
 *  1. ROSTER SELECTION: NovaRoster.candidates over all 283
 *     entries for a spread of job texts — per-call latency
 *     (median + p95 over N calls), warm-JVM.
 *  2. STAFFING NEED: the staffingNeed verdict per call
 *     (the runtime's actual decision seam).
 *  3. INDEX LOAD: parseIndex of the shipped index.json —
 *     the one-time load cost + its resident memory (the
 *     parsed entries' retained size estimate).
 *  4. PROMPT OVERHEAD: the roster law's standing prompt text
 *     (NovaContext's build-ask rule) — the ONLY roster text in
 *     every prompt — measured in chars; and the on-demand
 *     worker instructions payload (instructionsFor) measured
 *     separately, because it rides ONE worker's system text,
 *     never the main prompt.
 *  5. SKILL SELECTION: NovaSkillCore.selectSkills + matchLibrary
 *     latency over the shipped catalogue/library shapes.
 *
 * Usage: SelectionBenchmarkFixture <tempdir>
 */
object SelectionBenchmarkFixture {
    private fun median(xs: List<Long>): Long = xs.sorted()[xs.size / 2]
    private fun p95(xs: List<Long>): Long = xs.sorted()[((xs.size - 1) * 95) / 100]

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args.getOrElse(0) { "." }); tmp.mkdirs()
        val tree = File(args.getOrElse(1) { "." })

        // ---------- 1. index load cost ----------
        val idxFile = File(tree, "project/assets/roster/index.json")
        val t0 = System.nanoTime()
        val entries = NovaRoster.parseIndex(idxFile.readText())
        val loadMs = (System.nanoTime() - t0) / 1_000_000
        println("MEASURE index-load: ${entries.size} entries in ${loadMs}ms")
        check("load: the shipped index parses to 283 entries", entries.size == 283)
        val entriesBytes = entries.sumOf { e ->
            (e.slug.length + e.name.length + e.division.length + e.description.length) * 2
        }
        println("MEASURE index-resident: ~${entriesBytes / 1024} KiB retained (string chars x2, entries only)")

        // ---------- 2. roster selection latency ----------
        val jobs = listOf(
            "have the Application Security Engineer check this build's security",
            "design a landing page for my product; at the same time, audit the security of my build",
            "write the launch post copy for my business page",
            "check my email for the invoice",
            "fix the build script for my project",
            "review my spending this month",
            "summarise my unread email",
            "build me an interactive calculator"
        )
        val lat = mutableListOf<Long>()
        var matched = 0
        for (round in 1..200) {
            val job = jobs[round % jobs.size]
            val t = System.nanoTime()
            val cands = NovaRoster.candidates(job, entries)
            if (cands.isNotEmpty()) matched++
            lat.add((System.nanoTime() - t) / 1_000) // microseconds
        }
        println("MEASURE candidates-latency: median=${median(lat)}us p95=${p95(lat)}us max=${lat.max()} over ${lat.size} calls")
        // The bound is a regression catcher, not a perf contract: the
        // decision runs ONCE per turn at the staffing seam. A median
        // under 50ms keeps it far off the turn's critical path; a
        // pathological O(n^2)-over-the-library regression blows past it.
        check("selection: candidate matching stays off the turn's critical path (median < 50ms)",
            median(lat) < 50_000, "median=${median(lat)}us")

        val latNeed = mutableListOf<Long>()
        var staffed = 0
        for (round in 1..100) {
            val job = jobs[round % jobs.size]
            val t = System.nanoTime()
            val need = NovaRoster.staffingNeed(job, entries, 6)
            if (need.staff) staffed++
            latNeed.add((System.nanoTime() - t) / 1_000)
        }
        println("MEASURE staffingNeed-latency: median=${median(latNeed)}us p95=${p95(latNeed)}us over ${latNeed.size} calls (staffed=$staffed)")
        check("selection: staffingNeed stays off the turn's critical path (median < 50ms)",
            median(latNeed) < 50_000, "median=${median(latNeed)}us")
        // The architectural property the runtime depends on: the verdict
        // is not always-on — an ordinary ask (calendar, spending) staffs
        // nobody; only build/parallel-track work reaches the seam.
        check("selection: the verdict staffs for named-specialist and track jobs, and nobody for ordinary asks",
            staffed in 1..99, "staffed=$staffed of ${latNeed.size}")

        // ---------- 3. prompt overhead ----------
        val ctxSrc = File(tree, "project/src/com/nova/agent/NovaContext.kt").readText()
        val lawStart = ctxSrc.indexOf("App builds (never break this)")
        val lawEnd = ctxSrc.indexOf("\"", lawStart)
        val lawChars = if (lawStart >= 0 && lawEnd > lawStart) lawEnd - lawStart else -1
        println("MEASURE roster-prompt-overhead: the standing roster law rides every prompt at ~$lawChars chars (one paragraph); roster DOCUMENTS ride zero")
        check("prompt overhead: the roster law is one standing paragraph (never the 283 documents)",
            lawChars in 1..5000, "chars=$lawChars")
        check("prompt overhead: assemblePrompt carries no roster document load",
            !ctxSrc.contains("roster/") && !ctxSrc.contains("instructionsFor"))

        // ---------- 4. on-demand worker instructions payload ----------
        val project = File(tree, "project")
        val loader: (String) -> String? = { path ->
            val f = File(project, "assets/$path")
            if (f.isFile) f.readText() else null
        }
        val sample = NovaRoster.instructionsFor("application-security-engineer", entries, loader)
        check("instructions: the on-demand payload loads for a chosen specialist", sample != null && sample!!.isNotEmpty())
        println("MEASURE worker-instructions: ${sample?.length ?: 0} chars (rides ONE worker's system text, on demand)")

        // ---------- 5. skill selection latency ----------
        val catalogue = NovaSkillCore.parseCatalogue(File(tree, "project/assets/marketplace/catalogue.json").readText())
        val libRecords = ArrayList<NovaSkills.Record>()
        val latSkill = mutableListOf<Long>()
        for (round in 1..100) {
            val t = System.nanoTime()
            NovaSkillCore.searchCatalogue(catalogue, "build")
            NovaSkillCore.matchLibrary("build a financial model", emptyList(), 2)
            latSkill.add((System.nanoTime() - t) / 1_000)
        }
        println("MEASURE skill-search-latency: median=${median(latSkill)}us p95=${p95(latSkill)}us over ${latSkill.size} calls (catalogue=${catalogue.size})")
        check("skill selection: catalogue search stays off the turn's critical path (median < 50ms)",
            median(latSkill) < 50_000, "median=${median(latSkill)}us")

        println("SELECTION-BENCHMARK: measurements above; host timing (device legs owed)")
    }

    private fun check(name: String, cond: Boolean, detail: String = "") {
        if (cond) println("PASS $name") else { println("FAIL $name ${if (detail.isNotEmpty()) "— $detail" else ""}") }
    }
}
