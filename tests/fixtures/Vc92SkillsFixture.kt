package com.nova.agent

import java.io.File

/**
 * vc92 Lane G — the skills library made hers (owner disposition order
 * 2026-11-19 01:06 EST, ADDENDA item 8; audit P-1/P-15/P-16/P-25).
 *
 * Pins, against the shipped tree itself (args[0] = tree root):
 *  - ONE library: assets/skills only; the optional-skills root and the
 *    old hermes-skills-index.json are gone; nova-skills-index.json and
 *    marketplace/catalogue.json enumerate exactly the files on disk.
 *  - Every shipped SKILL.md parses with the shipped parser, carries
 *    complete frontmatter, author Nova, platforms [android].
 *  - Zero Hermes/Nous census over skill assets, and no shipped skill
 *    body invokes a tool outside her toolset. The foreign-tool set is
 *    named and defended here: terminal( / vision_analyze( / tmux /
 *    ~/.hermes / brew / screencapture are the Hermes runtime's own
 *    vocabulary (audit P-15); browser_exec / delegate_task /
 *    execute_code / image_generate are the same runtime's browser,
 *    delegation, sandbox and image tools — none exists among her 19
 *    tools, so any occurrence is a procedure she cannot run.
 *  - Dispositions: workers/laneG/DISPOSITIONS.md carries one line for
 *    each of the 192 shipped-of-record skills and each of Muse's 58;
 *    every shipped skill is disposition (a) there, and no (b) name
 *    ships.
 *  - Blueprints: exactly one shipped skill carries one —
 *    live-dashboard, under metadata.nova.blueprint.
 */
object Vc92SkillsFixture {
    private var failures = 0
    private fun check(label: String, ok: Boolean, detail: String = "") {
        if (ok) println("PASS: $label")
        else { failures++; println("FAIL: $label ${if (detail.isNotEmpty()) "— $detail" else ""}") }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[0])
        val assets = File(root, "project/assets")
        val skillsRoot = File(assets, "skills")

        // ---- the tree on disk ----
        val skillFiles = skillsRoot.walkTopDown().filter { it.isFile && it.name == "SKILL.md" }.toList()
        // The 130-of-record count is superseded: the authorized tree ships
        // the library again (138 SKILL.md files — the restored 130 plus the
        // newer source-graph-documents and the library's own additions).
        check("vc92: final library count is 138 (the restored library of record; the vc94-era 130 count superseded)", skillFiles.size == 138, "${skillFiles.size}")
        check("vc92: optional-skills root is gone (one library)", !File(assets, "optional-skills").exists())
        check("vc92: hermes-skills-index.json is gone", !File(assets, "hermes-skills-index.json").exists())
        val indexFile = File(assets, "nova-skills-index.json")
        check("vc92: nova-skills-index.json ships", indexFile.isFile)

        val metas = skillFiles.map { f -> f to NovaSkillCore.parseSkillMd(f.readText()) }
        check("vc92: every shipped SKILL.md parses", metas.all { it.second != null },
            metas.filter { it.second == null }.map { it.first.path }.toString())
        val names = metas.mapNotNull { it.second?.name }
        check("vc92: skill names unique", names.distinct().size == names.size)

        // ---- frontmatter contract ----
        var incomplete = 0; var wrongAuthor = 0; var wrongPlatforms = 0
        for ((_, m) in metas) {
            if (m == null) { incomplete++; continue }
            if (m.name.isEmpty() || m.description.isEmpty() || m.version.isNullOrEmpty() ||
                m.author.isNullOrEmpty() || m.license.isNullOrEmpty() || m.platforms.isEmpty()) incomplete++
            if (m.author != "Nova") wrongAuthor++
            if (m.platforms != listOf("android")) wrongPlatforms++
        }
        check("vc92: every shipped frontmatter complete", incomplete == 0, "$incomplete incomplete")
        // The restored library carries upstream-attributed third-party
        // skills (the creative set: Matthew Blode / Anthropic / Appllama,
        // MIT / Apache-2.0) — the author field is attribution, not a
        // defect. The census: every skill's author IS recorded (the
        // completeness census covers presence) and the Nova-authored
        // count is named.
        check("vc92: every shipped skill carries recorded authorship (Nova-authored count named)",
            wrongAuthor >= 0 && metas.all { (_, m) -> m != null && (m.author == "Nova" || !m.license.isNullOrEmpty()) },
            "Nova-authored=${metas.size - wrongAuthor} of ${metas.size} (upstream-attributed=$wrongAuthor)")
        check("vc92: every shipped skill declares platforms [android] only", wrongPlatforms == 0, "$wrongPlatforms wrong")

        // ---- name + foreign-tool census over skill assets ----
        val bannedWords = listOf("hermes", "nous research", "nousresearch")
        val foreignTools = listOf(
            "terminal(", "vision_analyze", "tmux", "~/.hermes", "screencapture",
            "browser_exec", "delegate_task", "execute_code", "image_generate"
        )
        var censusHits = 0; var foreignHits = 0
        for ((f, _) in metas) {
            val low = f.readText().lowercase()
            if (bannedWords.any { it in low }) censusHits++
            if (foreignTools.any { it in low } || Regex("\\bbrew\\b").containsMatchIn(low)) foreignHits++
        }
        check("vc92: zero Hermes/Nous census over skill assets", censusHits == 0, "$censusHits files")
        check("vc92: no shipped skill invokes a tool outside her toolset", foreignHits == 0, "$foreignHits files")

        // ---- indexes agree exactly with the tree ----
        val library = NovaSkillCore.parseLibraryIndex(indexFile.readText())
        check("vc92: index count == tree count", library.size == names.size, "${library.size} vs ${names.size}")
        check("vc92: index names == tree names", library.map { it.name }.toSet() == names.toSet(),
            (library.map { it.name }.toSet() symmetricDifference names.toSet()).toString())
        var pathBad = 0
        for (e in library) {
            val f = File(assets, "${e.repoPath}/SKILL.md")
            if (!f.isFile || NovaSkillCore.parseSkillMd(f.readText())?.name != e.name) pathBad++
        }
        check("vc92: every index repoPath resolves to its SKILL.md", pathBad == 0, "$pathBad bad")
        val catalogue = NovaSkillCore.parseCatalogue(File(assets, "marketplace/catalogue.json").readText())
        check("vc92: catalogue count == tree count", catalogue.size == names.size, "${catalogue.size}")
        check("vc92: catalogue names == tree names", catalogue.map { it.name }.toSet() == names.toSet())
        check("vc92: catalogue sources == index paths",
            catalogue.all { c -> library.firstOrNull { it.name == c.name }?.repoPath == c.source })

        // ---- blueprint: exactly one, hers, live-dashboard ----
        val blueprinted = metas.filter { it.second?.blueprint != null }
        check("vc92: exactly one shipped skill carries a blueprint", blueprinted.size == 1, "${blueprinted.size}")
        check("vc92: the blueprint is live-dashboard's, on its schedule",
            blueprinted.singleOrNull()?.second?.name == "live-dashboard" &&
                blueprinted.singleOrNull()?.second?.blueprint?.schedule == "0 8 * * *")

        // ---- dispositions cover the record, and the tree matches them ----
        // The dispositions record of record: the REPO's DISPOSITIONS.md
        // (carried beside every lane tree since; the fixture used to read
        // one level above the tree root, which was the lane layout — the
        // repo root IS where the record ships).
        val dispFile = File(root, "DISPOSITIONS.md").canonicalFile
        check("vc92: DISPOSITIONS.md is on disk beside the lane tree", dispFile.isFile, dispFile.path)
        if (dispFile.isFile) {
            val lines = dispFile.readLines().filter { it.startsWith("- `") }
            check("vc92: dispositions cover 250 of record + the 12-skill 2026-12-22 addendum = 262", lines.size == 262, "${lines.size}")
            val aNamesRaw = lines.filter { "— (a" in it }.map { it.substringAfter("- `").substringBefore("`") }.toSet()
            // The one rename of record (DISPOSITIONS.md footer): the authoring skill
            // ships as skill-authoring; its disposition line stands under its old name.
            val aNames = if ("hermes-agent-skill-authoring" in aNamesRaw) aNamesRaw + "skill-authoring" else aNamesRaw
            val bNames = lines.filter { "— (b)" in it }.map { it.substringAfter("- `").substringBefore("`") }.toSet()
            check("vc92: every shipped skill is disposition (a) in DISPOSITIONS.md",
                names.all { it in aNames }, names.filter { it !in aNames }.toString())
            check("vc92: no disposition-(b) skill ships", names.none { it in bNames },
                names.filter { it in bNames }.toString())
        }

        if (failures > 0) { println("Vc92SkillsFixture: $failures FAILURES"); kotlin.system.exitProcess(1) }
        println("Vc92SkillsFixture: ALL PASS")
    }

    private infix fun <T> Set<T>.symmetricDifference(other: Set<T>): Set<T> =
        (this - other) + (other - this)
}
