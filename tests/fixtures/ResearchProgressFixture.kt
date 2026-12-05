package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * ResearchProgressFixture — the owner's progress order
 * (2026-12-05: "Make Nova's work steps read like concise
 * progress updates, not a raw list of tool calls").
 *
 * Host proof over the seams the order stands on:
 *  - the rail formation (NovaStepsView.railLines /
 *    liveStepLine / railVisibleLines): a turn's web research
 *    forms ONE progress section whose text is the latest
 *    real event; meaningful non-research steps keep their
 *    own lines; the underlying records are untouched and
 *    every member stands in the section's breakdown;
 *  - the guards (NovaLoop.SearchQueryGuard — the standing
 *    exact-query block; NovaLoop.ReadUrlGuard — the
 *    already-read block; NovaLoop.SearchSourceTrail — the
 *    same-source-again detection for varied queries);
 *  - source pins for the NovaChat / NovaStepEngine wiring
 *    the formation alone cannot prove (the guard is claimed
 *    BEFORE the fetch dispatch; the trail note rides the
 *    search branch; the step engine suppresses a synthetic
 *    row for a refused fetch).
 *
 * Usage: ResearchProgressFixture <tempdir> <checkoutRoot>
 */
object ResearchProgressFixture {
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

    private fun step(
        id: String, icon: String, title: String, doing: String,
        detail: String = "", state: String = "done",
        ts: Long, settledTs: Long,
        sites: List<String> = emptyList(), found: String = ""
    ): JSONObject {
        val o = JSONObject()
            .put("kind", "step").put("id", id).put("type", "tool").put("icon", icon)
            .put("title", title).put("detail", detail).put("target", "")
            .put("tell", "").put("doing", doing).put("state", state)
            .put("ts", ts).put("settledTs", settledTs)
        if (sites.isNotEmpty()) o.put("sites", JSONArray(sites))
        if (found.isNotEmpty()) o.put("found", found)
        return o
    }

    private fun search(
        id: String, query: String, state: String = "done",
        ts: Long, settledTs: Long, sites: List<String> = emptyList()
    ): JSONObject = step(
        id, "search", "Search the web", "Searching the web",
        detail = query, state = state, ts = ts, settledTs = settledTs,
        sites = sites,
        found = if (sites.isEmpty()) "" else "${sites.size} results — a page"
    )

    private fun fetch(
        id: String, url: String, state: String = "done",
        ts: Long, settledTs: Long, detail: String = url,
        sites: List<String> = emptyList()
    ): JSONObject = step(
        id, "fetch", "Fetch a page", "Fetching that page",
        detail = detail, state = state, ts = ts, settledTs = settledTs,
        sites = sites
    )

    private fun stepLines(eps: JSONArray): List<NovaStepsView.RailLine> =
        NovaStepsView.railLines(eps).filter { it.kind == "step" }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        fun src(name: String): String =
            File(root, "project/src/com/nova/agent/$name").readText()

        // ---------- item 11: first search displays progress ----------
        val oneSearch = JSONArray().put(
            search("w1", "android sdk automation", ts = 1000, settledTs = 2000,
                sites = listOf("https://developer.android.com/studio"))
        )
        check("progress.first-search-shows", stepLines(oneSearch).size == 1)

        val running = JSONArray()
            .put(search("w1", "android sdk automation", ts = 1000, settledTs = 2000,
                sites = listOf("https://m.youtube.com/watch?v=1")))
            .put(search("w2", "android sdk phone automation youtube", state = "running",
                ts = 3000, settledTs = 3000))
        val live = NovaStepsView.liveStepLine(running, 100_000L)
        check("progress.first-search-live-progress",
            live != null && live.text == "Searching for 'android sdk phone automation youtube'" &&
                live.state == "running")

        // ---------- item 11: varied queries, same source — one section, named ----------
        val sameSource = JSONArray()
            .put(search("w1", "android sdk automation youtube", ts = 1000, settledTs = 2000,
                sites = listOf("https://m.youtube.com/watch?v=1", "https://www.youtube.com/watch?v=2")))
            .put(search("w2", "android phone automation tools", ts = 3000, settledTs = 4000,
                sites = listOf("https://m.youtube.com/watch?v=3")))
        val sameLines = stepLines(sameSource)
        check("progress.same-source-one-section", sameLines.size == 1)
        check("progress.same-source-named",
            sameLines.first().text == "Search returned the same source again — m.youtube.com")

        val newSource = JSONArray()
            .put(search("w1", "android sdk automation youtube", ts = 1000, settledTs = 2000,
                sites = listOf("https://m.youtube.com/watch?v=1")))
            .put(search("w2", "android phone automation tools", ts = 3000, settledTs = 4000,
                sites = listOf("https://m.youtube.com/watch?v=3")))
            .put(search("w3", "android sdk reference", ts = 5000, settledTs = 6000,
                sites = listOf("https://developer.android.com/reference")))
        val newLines = stepLines(newSource)
        check("progress.new-source-still-found",
            newLines.size == 1 &&
                newLines.first().text == "Found a new source — developer.android.com")

        // ---------- item 11: JavaScript-only page — honest limitation ----------
        val jsPage = JSONArray()
            .put(search("w1", "example app", ts = 1000, settledTs = 2000,
                sites = listOf("https://example.com/app")))
            .put(fetch("f1", "https://example.com/app", state = "fail", ts = 3000, settledTs = 4000,
                detail = "web_fetch read https://example.com/app but found no readable text on the page — it may need JavaScript or a sign-in to show its content, and web_fetch does not run JavaScript or sign in. Nothing was read from it."))
        check("progress.js-page-limitation",
            stepLines(jsPage).size == 1 &&
                stepLines(jsPage).first().text == "Page needs JavaScript — example.com")

        // ---------- item 11: checking a page reads as progress ----------
        val checking = JSONArray()
            .put(search("w1", "youtube android sdk automation", ts = 1000, settledTs = 2000,
                sites = listOf("https://www.youtube.com/watch?v=9")))
            .put(fetch("f1", "https://www.youtube.com/watch?v=9", state = "running",
                ts = 3000, settledTs = 3000))
        val checkingLive = NovaStepsView.liveStepLine(checking, 100_000L)
        check("progress.fetch-checking",
            checkingLive != null && checkingLive.text == "Checking www.youtube.com")

        // ---------- items 7+11: records preserved, members in the detail ----------
        val before = newSource.length()
        val group = stepLines(newSource).first()
        check("progress.records-untouched", newSource.length() == before && before == 3)
        check("progress.members-in-breakdown",
            group.breakdown.contains("Search for android sdk automation youtube") &&
                group.breakdown.contains("Search for android phone automation tools") &&
                group.breakdown.contains("Search for android sdk reference") &&
                group.breakdown.contains("https://developer.android.com/reference"))

        // ---------- item 11: live and settled agree ----------
        val settled = NovaStepsView.railVisibleLines(newSource, Long.MAX_VALUE)
            .filter { it.kind == "step" }
        check("progress.live-settled-agree",
            settled.map { it.id to it.text } == stepLines(newSource).map { it.id to it.text })

        // ---------- item 9: meaningful actions keep their own steps ----------
        val mixed = JSONArray()
            .put(search("w1", "q one", ts = 1000, settledTs = 2000,
                sites = listOf("https://a.example/1")))
            .put(search("w2", "q two", ts = 3000, settledTs = 4000,
                sites = listOf("https://a.example/2")))
            .put(step("e1", "edit", "Edit NovaStepsView.kt", "Editing display",
                state = "done", ts = 5000, settledTs = 6000)
                .put("target", "/work/NovaStepsView.kt").put("adds", 4).put("dels", 1))
            .put(step("t1", "terminal", "Terminal", "Running that in the terminal",
                detail = "ls -la", state = "done", ts = 7000, settledTs = 8000))
        val mixedLines = stepLines(mixed)
        check("progress.meaningful-steps-separate",
            mixedLines.size == 3 &&
                mixedLines.any { it.id == "e1" && it.text == "Editing display" } &&
                mixedLines.any { it.id == "t1" && it.text == "Running that in the terminal" })

        // ---------- a file search is not web research ----------
        val fileSearches = JSONArray()
            .put(step("s1", "search", "Files: search", "", detail = "/work",
                state = "done", ts = 1000, settledTs = 2000))
            .put(step("s2", "search", "Files: search", "", detail = "/work/app",
                state = "done", ts = 3000, settledTs = 4000))
            .put(search("w1", "web q", ts = 5000, settledTs = 6000,
                sites = listOf("https://b.example/")))
        check("progress.file-search-not-grouped", stepLines(fileSearches).size == 3)

        // ---------- item 3/11: the exact-query block (standing fix) ----------
        val g = NovaLoop.SearchQueryGuard()
        check("guard.query-first-new",
            g.claim("android sdk") == NovaLoop.SearchQueryGuard.Decision.NEW_QUERY)
        check("guard.query-repeat-first-notice",
            g.claim("Android  SDK") == NovaLoop.SearchQueryGuard.Decision.REPEAT_FIRST_NOTICE)
        check("guard.query-repeat-silent",
            g.claim("android sdk") == NovaLoop.SearchQueryGuard.Decision.REPEAT_SILENT)
        check("guard.query-varied-still-new",
            g.claim("android sdk reference") == NovaLoop.SearchQueryGuard.Decision.NEW_QUERY)

        // ---------- item 5/11: the already-read block ----------
        val rg = NovaLoop.ReadUrlGuard()
        check("guard.fetch-first-new",
            rg.claim("https://example.com/app") == NovaLoop.ReadUrlGuard.Decision.NEW_URL)
        check("guard.fetch-repeat-first-notice",
            rg.claim("https://example.com/app") == NovaLoop.ReadUrlGuard.Decision.REPEAT_FIRST_NOTICE)
        check("guard.fetch-repeat-silent",
            rg.claim("https://example.com/app") == NovaLoop.ReadUrlGuard.Decision.REPEAT_SILENT)
        check("guard.fetch-other-url-new",
            rg.claim("https://example.com/other") == NovaLoop.ReadUrlGuard.Decision.NEW_URL)

        // ---------- items 5+6/11: the same-source trail ----------
        val trail = NovaLoop.SearchSourceTrail()
        check("trail.first-search-not-repeat", !trail.noteSearch(listOf("m.youtube.com")))
        check("trail.same-source-again", trail.noteSearch(listOf("m.youtube.com")))
        check("trail.new-source-not-repeat",
            !trail.noteSearch(listOf("m.youtube.com", "developer.android.com")))
        check("trail.known-source-again", trail.noteSearch(listOf("developer.android.com")))

        // ---------- source pins: the wiring ----------
        val chat = src("NovaChat.kt")
        check("wire.fetch-guard-before-dispatch",
            chat.indexOf("readUrlGuard.claim") in 0 until chat.indexOf("runFetchToolDetailed"))
        check("wire.search-guard-before-dispatch",
            chat.indexOf("searchQueryGuard.claim") in 0 until chat.indexOf("runSearchToolDetailed"))
        check("wire.trail-note-rides-search",
            chat.contains("searchSourceTrail.noteSearch") &&
                chat.contains("do not keep searching the same source"))
        check("wire.engine-suppresses-refused-fetch",
            src("NovaStepEngine.kt").contains("isRepeatedFetchRefusal"))
        check("wire.ctx-carries-trail-and-guard",
            src("NovaTurnContext.kt").contains("searchSourceTrail") &&
                src("NovaTurnContext.kt").contains("readUrlGuard"))

        println("ResearchProgressFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
