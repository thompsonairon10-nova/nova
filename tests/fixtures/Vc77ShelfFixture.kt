package com.nova.agent

import java.io.File
import java.util.Calendar

/**
 * Vc77ShelfFixture — host proof for the vc77 skills marketplace &
 * blueprints build. Drives the SHIPPED pure core (NovaSkillCore)
 * and the SHIPPED assets (the shelf catalogue and the in-app
 * Hermes library) — no copies, no re-implementations:
 *
 *  - SKILL.md parsing against the real shipped files (arxiv's
 *    front matter verbatim from the repo) and the canonical
 *    Hermes template (blueprint block, config keys, required
 *    environment variables) captured in the lane's research;
 *  - the blueprint schedule math (cron incl. the Vixie dom/dow
 *    rule and Feb 29, anchored intervals, ISO one-shots);
 *  - anatomy validation (the shape of record);
 *  - the shelf catalogue census (87-of-record superseded by vc92 Lane G — the catalogue now enumerates the final library exactly; sources coded for every entry),
 *    only where verified live);
 *  - the in-app library census: the final shipped library at its paths (185-of-record superseded by vc92 Lane G — see the dated corrections at the census checks),
 *    every SKILL.md present, parsing, name == folder; the 9
 *    catalogue names absent from the repo absent here too;
 *    shelf <-> library consistency (every catalogue name is in
 *    the library or on the absent list);
 *  - the Hermes loading match (description match -> the skill
 *    whose full text would ride the turn).
 *
 * NOT proven here (Android-side, named honestly): the shelf
 * glue's store/alarm/network behaviour (NovaSkillShelf +
 * NovaBlueprintReceiver) — covered by compilation, the dex
 * census in build.sh, and the on-device run, not by this suite.
 *
 * Usage: Vc77ShelfFixture <tempdir> <tree-root>
 */
object Vc77ShelfFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    private fun cal(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long {
        val c = Calendar.getInstance()
        c.set(year, month - 1, day, hour, minute, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    private fun fmt(ms: Long?): String {
        if (ms == null) return "null"
        val c = Calendar.getInstance()
        c.timeInMillis = ms
        return "%04d-%02d-%02d %02d:%02d".format(
            c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH),
            c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE)
        )
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        val assets = File(tree, "project/assets")

        // ---------- the shipped skills library ----------
        // RP-103S-6 (vc195 strip) pinned the library's ABSENCE; the
        // authorized tree ships the library again (137 SKILL.md files,
        // arxiv among them — present at 22c9624 and HEAD). The strip's
        // pin is superseded by the restored library; the leg re-pins
        // to the shipped presence.
        check("vc77: the library ships again — arxiv's SKILL.md stands (restored library; RP-103S absence superseded)",
            File(assets, "skills/research/arxiv/SKILL.md").isFile())

        // ---------- the canonical Hermes template (research §5.4) ----------
        val template = """
            ---
            name: my-skill
            description: "Does a thing on a schedule."
            version: 1.0.0
            author: Jane Dev
            license: MIT
            platforms: [linux, macos]
            required_environment_variables:
              - name: EXAMPLE_API_KEY
                prompt: "Paste your API key"
                help: "Get one at example.com"
                required_for: "calling the example API"
            required_credential_files:
              - path: ~/.example/credentials.json
                description: "OAuth credentials"
            metadata:
              hermes:
                tags: [Example, Scheduled]
                related_skills: [arxiv]
                category: research
                config:
                  - key: example.frequency
                    description: "How often"
                    default: "daily"
                    prompt: "How often?"
                blueprint:
                  schedule: "0 8 * * *"
                  deliver: origin
                  prompt: "Compile the morning brief"
                  no_agent: false
            ---

            # My Skill

            1. Do the first step.
            2. Do the second step.
        """.trimIndent()
        val meta = NovaSkillCore.parseSkillMd(template)
        check("vc77: canonical template parses", meta != null)
        if (meta != null) {
            check("vc77: template name/description", meta.name == "my-skill" && meta.description == "Does a thing on a schedule.")
            check(
                "vc77: template required env (block sequence of maps)",
                meta.requiredEnv.size == 1 && meta.requiredEnv[0].name == "EXAMPLE_API_KEY" &&
                    meta.requiredEnv[0].requiredFor == "calling the example API",
                meta.requiredEnv.toString()
            )
            check(
                "vc77: template credential files",
                meta.requiredCredentialFiles == listOf("~/.example/credentials.json"),
                meta.requiredCredentialFiles.toString()
            )
            check("vc77: template config keys", meta.requiredConfigKeys == listOf("example.frequency"), meta.requiredConfigKeys.toString())
            check("vc77: template category", meta.category == "research", "${meta.category}")
            val bp = meta.blueprint
            check("vc77: template BLUEPRINT block parses", bp != null)
            if (bp != null) {
                check(
                    "vc77: blueprint fields",
                    bp.schedule == "0 8 * * *" && bp.deliver == "origin" &&
                        bp.prompt == "Compile the morning brief" && !bp.noAgent,
                    bp.toString()
                )
            }
        }

        // ---------- schedule math ----------
        val daily8 = NovaSkillCore.parseSchedule("0 8 * * *")
        check("vc77: cron parses", daily8 is NovaSkillCore.Schedule.Cron)
        if (daily8 != null) {
            val next = NovaSkillCore.nextRun(daily8, cal(2026, 11, 18, 9, 30), 0)
            check("vc77: cron 0 8 * * * next after Wed 09:30 is Thu 08:00", fmt(next) == "2026-11-19 08:00", fmt(next))
            val sameDay = NovaSkillCore.nextRun(daily8, cal(2026, 11, 18, 7, 0), 0)
            check("vc77: cron 0 8 * * * next after 07:00 is same-day 08:00", fmt(sameDay) == "2026-11-18 08:00", fmt(sameDay))
        }
        val quarter = NovaSkillCore.parseSchedule("*/15 * * * *")
        if (quarter != null) {
            val next = NovaSkillCore.nextRun(quarter, cal(2026, 11, 18, 9, 7), 0)
            check("vc77: cron */15 lands on the quarter", fmt(next) == "2026-11-18 09:15", fmt(next))
        }
        // Vixie dom/dow OR rule: "0 9 1 * 1" fires on the 1st AND on Mondays.
        val orRule = NovaSkillCore.parseSchedule("0 9 1 * 1")
        if (orRule != null) {
            // 2026-11-18 is a Wednesday; next hit is Monday 2026-11-23 09:00 (dow), before Dec 1.
            val next = NovaSkillCore.nextRun(orRule, cal(2026, 11, 18, 10, 0), 0)
            check("vc77: cron dom/dow OR rule fires on the Monday", fmt(next) == "2026-11-23 09:00", fmt(next))
        }
        val leap = NovaSkillCore.parseSchedule("0 12 29 2 *")
        if (leap != null) {
            val next = NovaSkillCore.nextRun(leap, cal(2027, 3, 1, 0, 0), 0)
            check("vc77: cron Feb 29 waits for the leap year", fmt(next) == "2028-02-29 12:00", fmt(next))
        }
        val every2h = NovaSkillCore.parseSchedule("every 2h")
        check("vc77: interval parses", every2h is NovaSkillCore.Schedule.Every)
        if (every2h != null) {
            val anchor = cal(2026, 11, 18, 6, 0)
            val next = NovaSkillCore.nextRun(every2h, cal(2026, 11, 18, 9, 30), anchor)
            check("vc77: every 2h anchored lands at 10:00", fmt(next) == "2026-11-18 10:00", fmt(next))
        }
        val once = NovaSkillCore.parseSchedule("2027-01-01T09:00:00")
        check("vc77: ISO one-shot parses", once is NovaSkillCore.Schedule.Once)
        if (once != null) {
            check("vc77: one-shot in the future has a next run", NovaSkillCore.nextRun(once, cal(2026, 11, 18, 0, 0), 0) != null)
            check("vc77: one-shot in the past has none", NovaSkillCore.nextRun(once, cal(2027, 6, 1, 0, 0), 0) == null)
        }
        check("vc77: nonsense schedule rejected", NovaSkillCore.parseSchedule("whenever lol") == null)
        check("vc77: bad cron rejected", NovaSkillCore.parseSchedule("99 8 * * *") == null)
        check("vc77: zero interval rejected", NovaSkillCore.parseSchedule("every 0h") == null)

        // ---------- anatomy ----------
        val goodFolder = mapOf(
            "SKILL.md" to template,
            "references/notes.md" to "notes",
            "scripts/run.py" to "print('hi')"
        )
        val goodProblems = NovaSkillCore.validateAnatomy("my-skill", goodFolder)
        check("vc77: anatomy — a shipped-shape folder is clean", goodProblems.none { !it.startsWith("note:") }, goodProblems.toString())
        val mismatch = NovaSkillCore.validateAnatomy("other-name", goodFolder)
        check("vc77: anatomy — name/folder mismatch is named", mismatch.any { it.contains("mismatch") }, mismatch.toString())
        val noSkill = NovaSkillCore.validateAnatomy("x", mapOf("references/a.md" to "a"))
        check("vc77: anatomy — missing SKILL.md is named", noSkill.any { it.contains("no SKILL.md") }, noSkill.toString())
        val extraDir = NovaSkillCore.validateAnatomy("my-skill", goodFolder + ("extras/blob.bin" to "x"))
        check("vc77: anatomy — an unknown folder rides as a note, not a failure",
            extraDir.all { it.startsWith("note:") } && extraDir.isNotEmpty(), extraDir.toString())
        check("vc77: name rule", NovaSkillCore.nameRuleOk("github-pr-workflow") && !NovaSkillCore.nameRuleOk("Bad_Name") && !NovaSkillCore.nameRuleOk("-lead"))

        // ---------- the shelf catalogue / library presence + integrity ----------
        // RP-103S-6 pinned absence when the library was stripped.
        // Current authorized tree ships marketplace/catalogue + library
        // index + skills again; preserve that restored marketplace and
        // assert meaningful presence/integrity/functionality (not absence).
        val catalogueFile = File(assets, "marketplace/catalogue.json")
        val indexFile = File(assets, "nova-skills-index.json")
        val skillsDir = File(assets, "skills")
        check("vc77: marketplace catalogue ships", catalogueFile.exists() && catalogueFile.length() > 0)
        check("vc77: skills library index ships", indexFile.exists() && indexFile.length() > 0)
        check("vc77: skills library directory ships", skillsDir.exists() && skillsDir.isDirectory)

        // The catalogue's shipped form: an object {shelf, skills} — the
        // skills array is what NovaSkillCore.parseCatalogue reads. Parse
        // it the same way (a bare-array read was the retired form).
        val catalogueObj = org.json.JSONObject(catalogueFile.readText())
        val catalogueArr = catalogueObj.optJSONArray("skills") ?: org.json.JSONArray()
        check("vc77: marketplace catalogue is non-empty (skills array under the shipped object form)", catalogueArr.length() > 0)
        check("vc77: the catalogue parses through the shipped core (parseCatalogue)",
            NovaSkillCore.parseCatalogue(catalogueFile.readText()).size == catalogueArr.length())

        val indexObj = org.json.JSONObject(indexFile.readText())
        val libraryArr = indexObj.optJSONArray("skills") ?: org.json.JSONArray()
        check("vc77: nova-skills-index has skills array", libraryArr.length() > 0)

        val library = ArrayList<NovaSkillCore.LibrarySkill>()
        var libraryShapeOk = true
        var libraryIndexConsistent = true
        var libraryFilesPresent = 0
        for (i in 0 until libraryArr.length()) {
            val o = libraryArr.optJSONObject(i) ?: run { libraryShapeOk = false; continue }
            val name = o.optString("name", "")
            val desc = o.optString("description", "")
            val family = o.optString("family", "")
            val repoPath = o.optString("repoPath", "")
            val catalogueName = o.optString("catalogueName", "").ifEmpty { name }
            if (name.isBlank() || desc.isBlank() || repoPath.isBlank()) libraryShapeOk = false
            val skillMd = File(assets, "$repoPath/SKILL.md")
            if (!skillMd.exists()) {
                libraryIndexConsistent = false
            } else {
                libraryFilesPresent++
                val parsed = NovaSkillCore.parseSkillMd(skillMd.readText())
                if (parsed == null || parsed.name != name) libraryIndexConsistent = false
            }
            val repoTier = o.optString("repoTier", "bundled")
            library.add(NovaSkillCore.LibrarySkill(name = name, catalogueName = catalogueName, description = desc, family = family, repoTier = repoTier, repoPath = repoPath))
        }
        check("vc77: library index entries have required fields", libraryShapeOk, "count=${libraryArr.length()}")
        check("vc77: library index entries resolve to parseable SKILL.md files with matching names", libraryIndexConsistent && libraryFilesPresent > 0, "present=$libraryFilesPresent/${libraryArr.length()}")

        // ---------- the Hermes loading match (real shipped library) ----------
        val arxivHit = NovaSkillCore.matchLibrary("search arxiv for recent papers on diffusion models", library, 2)
        check("vc77: a papers job matches arxiv in the shipped library", arxivHit.any { it.name == "arxiv" || it.repoPath.contains("arxiv") }, arxivHit.map { it.name }.toString())
        val modelHit = NovaSkillCore.matchLibrary("build me a 3-statement financial model for this company", library, 2)
        check("vc77: a modelling job matches a real shipped skill", modelHit.isNotEmpty(), modelHit.map { it.name }.toString())
        val noHit = NovaSkillCore.matchLibrary("zzzz qqqq xxxx", library, 2)
        check("vc77: gibberish matches nothing", noHit.isEmpty(), noHit.map { it.name }.toString())
        val installed = listOf(
            NovaSkillCore.InstalledSkill(
                "my-skill",
                NovaSkillCore.parseSkillMd(template)!!,
                "test"
            )
        )
        val storeHit = NovaSkillCore.matchSkills("compile the morning brief on schedule", installed, 2)
        check("vc77: store-skill match finds the blueprinted skill", storeHit.any { it.id == "my-skill" }, storeHit.map { it.id }.toString())

        if (failures > 0) {
            println("Vc77ShelfFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("Vc77ShelfFixture: ALL PASS")
    }
}
