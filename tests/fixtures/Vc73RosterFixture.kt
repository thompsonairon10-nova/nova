package com.nova.agent

import org.json.JSONArray
import java.io.File

/**
 * Vc73RosterFixture — host proof for vc73 Track 3 (the Top-100
 * worker roster), following Vc68DueDateFixture's patterns (same
 * check/tally discipline, project root as args[0]).
 *
 * Pins:
 *  1. Census — exactly 100 adapted persona files ship under
 *     assets/roster/ and the index parses as strict JSON with
 *     exactly 100 entries, ranks 1..100 complete and unique,
 *     slugs unique. (The other 190 agency-agents stay out —
 *     this census is the proof.)
 *  2. Resolution — every index slug resolves to a shipped file
 *     and every shipped persona file is named by the index (no
 *     orphan files, no dangling slugs); every file carries its
 *     roster header (rank, name, division, "Call on me when:").
 *  3. Name-swap census — no adapted file contains the host
 *     phrases the adaptation removed ("Claude Code",
 *     "~/.claude", "install.sh", "convert.sh"). Legitimate
 *     external mentions (e.g. Claude Opus named as a model
 *     beside GPT/Gemini) are NOT asserted away — they are
 *     functional external names and stay.
 *  4. Selection floor — the deterministic candidates() puts
 *     Mobile App Builder in the top candidates for "build me
 *     an Android app", surfaces Content Creator / Social Media
 *     Strategist for "write a launch tweet thread", and
 *     surfaces AppSec Engineer or the AI-Generated Code
 *     Security Auditor for "check this build's security".
 *  5. Instructions + spawn prep — instructionsFor returns
 *     non-empty text containing the specialist's name, an
 *     unknown slug resolves to null (never a substitution),
 *     and RosterSpawn.request defaults to the shortlist head,
 *     honours a brain pick, and refuses a bogus pick.
 *
 * What this does NOT prove: on-device asset loading through
 * NovaRosterAssets (AssetManager) and the live wiring of
 * RosterSpawn.request into NovaChat.runTurn — the wiring is a
 * separate worker's job; this fixture pins the pure core and
 * the shipped files it reads.
 *
 * Usage: Vc73RosterFixture <projectRoot>
 */
object Vc73RosterFixture {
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

    @JvmStatic
    fun main(args: Array<String>) {
        val project = File(args[0])
        val rosterDir = File(project, "assets/roster")
        val indexFile = File(rosterDir, "index.json")

        // ---------- 1. census ----------
        check("census: roster dir + index.json ship", rosterDir.isDirectory && indexFile.isFile)
        val mdFiles = rosterDir.listFiles { f -> f.extension == "md" }?.toList() ?: emptyList()
        check("census: exactly 100 adapted persona files", mdFiles.size == NovaRoster.ROSTER_SIZE)

        val indexText = indexFile.readText(Charsets.UTF_8)
        val raw = try {
            JSONArray(indexText)
        } catch (e: Exception) {
            null
        }
        check("census: index.json parses as strict JSON (bare array)", raw != null)
        val entries = if (raw != null) NovaRoster.parseIndex(indexText) else emptyList()
        check("census: exactly 100 index entries", entries.size == NovaRoster.ROSTER_SIZE)
        check(
            "census: ranks 1..100 complete, in order",
            entries.map { it.rank } == (1..NovaRoster.ROSTER_SIZE).toList()
        )
        check("census: slugs unique", entries.map { it.slug }.distinct().size == entries.size)
        check(
            "census: every entry carries name + division + description",
            entries.all { it.name.isNotBlank() && it.division.isNotBlank() && it.description.isNotBlank() }
        )

        // ---------- 2. resolution + headers ----------
        check(
            "resolution: every index slug resolves to a shipped file",
            entries.all { File(rosterDir, it.slug + ".md").isFile }
        )
        val indexedFiles = entries.map { it.slug + ".md" }.toSet()
        check(
            "resolution: every shipped persona file is in the index (no orphans, no extra agents)",
            mdFiles.map { it.name }.toSet() == indexedFiles
        )
        // GATE CORRECTION (pre-freeze, vc92 Lane I, 2026-11-19 —
        // owner order 2026-11-19 00:30 EST: all 100 roster
        // documents rewritten complete against the shipped
        // Nova): the header pin below asserted the OLD in-body
        // header lines (**Rank:** / **Name:** / **Division:**),
        // which the ordered rewrite replaced with frontmatter
        // (name, slug, role, rank, division). The pin now
        // asserts the same facts in their new home; the
        // 'Call on me when:' line is kept in the Role section
        // and still pinned. No fact checked is dropped.
        check(
            "headers: every file carries frontmatter name, slug, rank, division and 'Call on me when:'",
            entries.all { e ->
                val t = File(rosterDir, e.slug + ".md").readText(Charsets.UTF_8)
                t.startsWith("---") && t.contains("name: ${e.name}") &&
                    t.contains("slug: ${e.slug}") && t.contains("rank: ${e.rank}") &&
                    t.contains("division: ${e.division}") && t.contains("**Call on me when:**")
            }
        )

        // ---------- 3. name-swap census ----------
        val banned = listOf("Claude Code", "~/.claude", "install.sh", "convert.sh")
        check(
            "name-swap: no adapted file contains a removed host phrase (${banned.joinToString()})",
            mdFiles.all { f ->
                val t = f.readText(Charsets.UTF_8)
                banned.none { t.contains(it) }
            }
        )

        // ---------- 4. selection floor ----------
        val loader: (String) -> String? = { path ->
            val f = File(project, "assets/$path")
            if (f.isFile) f.readText(Charsets.UTF_8) else null
        }
        fun topSlugs(job: String, limit: Int = 5): List<String> =
            NovaRoster.candidates(job, entries, limit).map { it.entry.slug }

        val appTop = topSlugs("build me an Android app")
        println("selection: 'build me an Android app' -> $appTop")
        check("selection: Android app job puts Mobile App Builder in the top candidates",
            "mobile-app-builder" in appTop)

        val tweetTop = topSlugs("write a launch tweet thread")
        println("selection: 'write a launch tweet thread' -> $tweetTop")
        check("selection: tweet-thread job surfaces Content Creator / Social Media Strategist",
            "content-creator" in tweetTop || "social-media-strategist" in tweetTop)

        val secTop = topSlugs("check this build's security")
        println("selection: 'check this build's security' -> $secTop")
        check("selection: security-check job surfaces AppSec Engineer or the security auditor",
            "appsec-engineer" in secTop || "ai-generated-code-security-auditor" in secTop)

        check("selection: empty job text yields no candidates (no invented match)",
            NovaRoster.candidates("", entries).isEmpty())
        check("selection: shortlist is capped at the limit",
            NovaRoster.candidates("engineer security build app design", entries, 3).size <= 3)

        // ---------- 5. instructions + spawn prep ----------
        for (slug in listOf("chief-of-staff", "mobile-app-builder", "language-translator")) {
            val entry = NovaRoster.entryFor(slug, entries)
            val text = NovaRoster.instructionsFor(slug, entries, loader)
            check("instructions: $slug returns non-empty text naming the specialist",
                entry != null && !text.isNullOrBlank() && text.contains(entry.name))
        }
        check("instructions: unknown slug resolves to null, never a substitution",
            NovaRoster.instructionsFor("not-a-real-agent", entries, loader) == null)

        val reqDefault = RosterSpawn.request("build me an Android app", entries, loader)
        val defaultSlug = reqDefault.chosen?.slug
        check("spawn: default chosen worker is the shortlist head, with instructions + asset path",
            reqDefault.chosen != null && reqDefault.chosen == reqDefault.shortlist.firstOrNull()?.entry &&
                !reqDefault.instructions.isNullOrBlank() &&
                defaultSlug != null && reqDefault.assetPath == "roster/$defaultSlug.md")
        val reqPick = RosterSpawn.request("build me an Android app", entries, loader, chosenSlug = "backend-architect")
        check("spawn: a brain pick from the roster is honoured",
            reqPick.chosen?.slug == "backend-architect" && reqPick.instructions?.contains("Backend Architect") == true)
        val reqBogus = RosterSpawn.request("build me an Android app", entries, loader, chosenSlug = "nope-not-real")
        check("spawn: a bogus pick resolves to no chosen worker (honest empty)",
            reqBogus.chosen == null && reqBogus.instructions == null)

        // ---------- surface pin ----------
        val rosterSrc = File(project, "src/com/nova/agent/NovaRoster.kt")
        check("surface: NovaRoster.kt is in the tree (selection + spawn module ships)",
            rosterSrc.isFile && rosterSrc.readText(Charsets.UTF_8).contains("object RosterSpawn"))

        println("VC73 ROSTER FIXTURE: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
