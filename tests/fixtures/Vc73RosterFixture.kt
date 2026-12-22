package com.nova.agent

import org.json.JSONArray
import java.io.File

/**
 * Vc73RosterFixture — host proof for the agent library
 * (vc73 Track 3's roster, replaced whole by build 144),
 * following Vc68DueDateFixture's patterns (same check/tally
 * discipline, project root as args[0]).
 *
 * BUILD 144 RE-PINS (owner order 2026-12-06 — the old adapted
 * Top-100 is deleted; the agency-agents library ships whole,
 * its documents UNADAPTED):
 *  - Pin 1's census is now the full library: 283 agent
 *    documents (NovaRoster.ROSTER_SIZE), ranks 1..283. The
 *    repo's 16 NEXUS framework documents are not agents and
 *    stay out (AgentRoadFixture carries that census).
 *  - Pin 2's header form is the repo's own: frontmatter name +
 *    description. The adapted form's frontmatter slug/rank/
 *    division lines and its "Call on me when:" line left with
 *    the adaptation; the index carries slug/rank/division now.
 *  - Pin 3 (the name-swap census over adapted files) is
 *    REMOVED: there is no adaptation left to census. In its
 *    place, a form pin asserts the documents are the repo's
 *    own — none carries the adaptation's signature text.
 *  - Pin 4's security surface names the successor the repo
 *    carries: Application Security Engineer (the old adapted
 *    roster's "AppSec Engineer" has no file in the new
 *    library) or the AI-Generated Code Security Auditor.
 *
 * Pins:
 *  1. Census — exactly 283 agent documents ship under
 *     assets/roster/ and the index parses as strict JSON with
 *     exactly 283 entries, ranks 1..283 complete and unique,
 *     slugs unique.
 *  2. Resolution — every index slug resolves to a shipped file
 *     and every shipped file is named by the index (no orphan
 *     files, no dangling slugs); every file carries the repo's
 *     frontmatter header (name, description).
 *  3. Form — no shipped file carries the old adaptation's
 *     signature text; the documents are the repo's own.
 *  4. Selection floor — the deterministic candidates() puts
 *     Mobile App Builder in the top candidates for "build me
 *     an Android app", surfaces Content Creator / Social Media
 *     Strategist for "write a launch tweet thread", and
 *     surfaces Application Security Engineer or the AI-Generated
 *     Code Security Auditor for "check this build's security".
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
        check("census: exactly 283 agent documents (the full library)", mdFiles.size == NovaRoster.ROSTER_SIZE)

        val indexText = indexFile.readText(Charsets.UTF_8)
        val raw = try {
            JSONArray(indexText)
        } catch (e: Exception) {
            null
        }
        check("census: index.json parses as strict JSON (bare array)", raw != null)
        val entries = if (raw != null) NovaRoster.parseIndex(indexText) else emptyList()
        check("census: exactly 283 index entries", entries.size == NovaRoster.ROSTER_SIZE)
        check(
            "census: ranks 1..283 complete, in order",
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
        // GATE CORRECTION (build 144, owner order 2026-12-06):
        // the header pin asserted the ADAPTED documents'
        // frontmatter (name, slug, role, rank, division) and
        // their 'Call on me when:' line. The adaptation is
        // deleted; the shipped documents are the repo's own,
        // whose frontmatter carries name + description, and
        // slug/rank/division live in the index alone. The pin
        // now asserts the same identity facts in their new
        // homes: the index entry (checked in the census above)
        // and the document's own frontmatter name + description.
        check(
            "headers: every file carries the repo's frontmatter (name + description) matching its index entry",
            entries.all { e ->
                val t = File(rosterDir, e.slug + ".md").readText(Charsets.UTF_8)
                val fm = if (t.startsWith("---")) t.split("---", limit = 3)[1] else ""
                fm.lines().any { it.startsWith("name:") && it.substringAfter("name:").trim().trim('"', '\'') == e.name } &&
                    fm.lines().any { it.startsWith("description:") && it.substringAfter("description:").trim().isNotEmpty() }
            }
        )

        // ---------- 3. form: the documents are the repo's own ----------
        // (Build 144: the vc73 name-swap census stood over the
        // ADAPTED files and left with them. What replaces it is
        // the inverse pin — no shipped document carries the
        // adaptation's signature text, because no adaptation
        // ships.)
        check(
            "form: no shipped file carries the old adaptation's signature text",
            mdFiles.all { f ->
                !f.readText(Charsets.UTF_8).contains("a roster specialist she spawns")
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
        // Build 144 re-pin: the adapted roster's AppSec Engineer
        // has no file in the new library; the repo's own
        // Application Security Engineer is its successor.
        check("selection: security-check job surfaces Application Security Engineer or the security auditor",
            "application-security-engineer" in secTop || "ai-generated-code-security-auditor" in secTop)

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
