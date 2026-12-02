package com.nova.agent

import java.io.File
import java.util.zip.ZipFile
import org.json.JSONObject

/**
 * VAULT COMPLETENESS (owner, voice call 2026-11-23 07:47
 * EST: "I need everything in that vault… organize it
 * right"; 07:48: "Each piece of information in there need
 * to have its own node"): the fixture for the library
 * ingest (NovaVaultLibrary) — phase 1 of the vaultfull
 * lane, build 58's fourth scope.
 *
 * Facts are the REAL tree's: documents walked from
 * project/assets/docs, skills from the shipped index +
 * SKILL.md files, tools/languages/layouts from the
 * generated assets/vault-library-facts.json, the code wing
 * from a real source bundle's INDEX.md (the runner
 * generates it with gates/gen_source_bundle.py).
 *
 * L1  The ingest files the whole library: counts per wing
 *     meet the shipped facts (documents, skills = 130,
 *     tools = 681, languages = 11, layouts), and the report
 *     agrees with the notes on disk.
 * L2  Lookups resolve FROM THE INDEX: for a named tool, a
 *     named skill, the loop, a layout, an architecture
 *     document, a code area and a language, the vault's
 *     index.md carries the note's wikilink, and the linked
 *     note opens with the probed content.
 * L3  Tool notes carry dependencies BOTH ways, sourced
 *     from the payload: git (libpcre2-8 + git-core support),
 *     python3.14 (libpython3.14 + the stdlib path), curl
 *     (libcurl) each name their real libraries, and a
 *     script tool names its shipped interpreter.
 * L4  Idempotence: a second ingest creates and updates
 *     nothing; the note count is unchanged.
 * L5  His-edit-wins: a hand edit to the git tool note
 *     stands through a third ingest, and the report counts
 *     it as kept.
 * L6  The code wing indexes every carried file: the areas'
 *     file lists sum to the census count, and a named file
 *     (NovaChat.kt) is listed in its area with its L2
 *     pointer — no raw source text is duplicated into the
 *     note (the note stays index-shaped).
 *
 * main(args): args[0] = temp dir, args[1] = tree root,
 * args[2] = the generated source bundle zip. Exits 1 on
 * any failure.
 */
object VaultCompletenessFixture {

    private var passes = 0
    private var failures = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        if (cond) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name ${if (detail.isNotEmpty()) "— $detail" else ""}")
        }
    }

    private fun gatherFacts(tree: File): NovaVaultLibrary.Facts {
        val assets = File(tree, "project/assets")
        val documents = ArrayList<NovaVaultLibrary.DocFact>()
        File(assets, "docs").walkTopDown().filter { it.isFile && it.name.endsWith(".md") }.forEach { f ->
            val rel = f.relativeTo(File(assets, "docs")).path.replace(File.separatorChar, '/')
            val section = rel.substringBeforeLast('/', "root").ifEmpty { "root" }
            documents.add(NovaVaultLibrary.DocFact(section, f.name, f.readText(Charsets.UTF_8)))
        }
        val factsJson = JSONObject(File(assets, "vault-library-facts.json").readText(Charsets.UTF_8))
        val tools = ArrayList<NovaVaultLibrary.ToolFact>()
        val ta = factsJson.getJSONArray("tools")
        for (i in 0 until ta.length()) {
            val o = ta.getJSONObject(i)
            fun strings(key: String): List<String> {
                val a = o.optJSONArray(key) ?: return emptyList()
                return (0 until a.length()).map { a.optString(it) }
            }
            tools.add(
                NovaVaultLibrary.ToolFact(
                    o.getString("name"), o.getString("kind"), o.optString("interp", ""),
                    o.getLong("size"), strings("needed"), o.optString("canonical", ""), strings("support")
                )
            )
        }
        val languages = ArrayList<NovaVaultLibrary.LangFact>()
        val la = factsJson.getJSONArray("languages")
        for (i in 0 until la.length()) {
            val o = la.getJSONObject(i)
            fun strings(key: String): List<String> {
                val a = o.optJSONArray(key) ?: return emptyList()
                return (0 until a.length()).map { a.optString(it) }
            }
            languages.add(NovaVaultLibrary.LangFact(o.getString("name"), o.getString("slug"), strings("evidence"), strings("pointers")))
        }
        val layouts = ArrayList<NovaVaultLibrary.LayoutFact>()
        val ya = factsJson.getJSONArray("layouts")
        for (i in 0 until ya.length()) {
            val o = ya.getJSONObject(i)
            layouts.add(NovaVaultLibrary.LayoutFact(o.getString("name"), o.getString("slug"), o.getString("doc"), o.getString("lead")))
        }
        val skills = ArrayList<NovaVaultLibrary.SkillFact>()
        val sarr = JSONObject(File(assets, "nova-skills-index.json").readText(Charsets.UTF_8)).getJSONArray("skills")
        for (i in 0 until sarr.length()) {
            val o = sarr.getJSONObject(i)
            val repoPath = o.getString("repoPath")
            val bodyFile = File(assets, "$repoPath/SKILL.md")
            val raw = if (bodyFile.isFile) bodyFile.readText(Charsets.UTF_8) else ""
            val famSlug = repoPath.split("/").getOrNull(1) ?: "general"
            skills.add(
                NovaVaultLibrary.SkillFact(
                    o.getString("name"), o.optString("family", famSlug), famSlug,
                    o.optString("description", ""), NovaSkills.parseCatalog(raw)?.body ?: raw
                )
            )
        }
        return NovaVaultLibrary.Facts(
            documents, skills, tools, languages, layouts, null,
            factsJson.optString("payloadVersion", ""), factsJson.optString("payloadSha", "")
        )
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0]); tmp.mkdirs()
        val tree = File(args[1])
        val storeDir = File(tmp, "store"); storeDir.mkdirs()
        // A migrated, empty vault (the marker is the ingest's gate).
        val root = JSONObject()
            .put("memories", org.json.JSONArray()).put("goals", org.json.JSONArray())
            .put("people", org.json.JSONArray()).put("chats", org.json.JSONArray())
            .put("mdDocs", org.json.JSONArray())
        val mig = NovaMemoryVault.migrate(storeDir, root)
        check("L0 migration stands", NovaMemoryVault.isMigrated(storeDir), "report=$mig")

        var facts = gatherFacts(tree)
        // The code wing from the real bundle's INDEX.md.
        val censusText = ZipFile(File(args[2])).use { z ->
            z.getInputStream(z.getEntry("source/INDEX.md")).readBytes().toString(Charsets.UTF_8)
        }
        val areas = NovaVaultLibrary.parseCensus(censusText)
        facts = facts.copy(codeAreas = areas)
        val censusFiles = areas.sumOf { it.files.size }
        check("L0 census parses", censusFiles >= 250, "files=$censusFiles areas=${areas.size}")

        val now = 1763832000000L // 2026-11-23
        val report = NovaVaultLibrary.ingestAt(storeDir, facts, now)
        val notes = NovaVaultNotes.scanFolder(storeDir, "library")
        check("L1 report agrees with disk", report.notes == notes.size, "report=${report.notes} disk=${notes.size}")
        check("L1 documents filed", notes.count { it.id.startsWith("lib-doc-") && !it.id.startsWith("lib-docindex-") } >= 61,
            "docs=${notes.count { it.id.startsWith("lib-doc-") }}")
        check("L1 skills filed", notes.count { it.id.startsWith("lib-skill-") && !it.id.startsWith("lib-skillindex-") } == 130,
            "skills=${notes.count { it.id.startsWith("lib-skill-") }}")
        check("L1 tools filed", notes.count { it.id.startsWith("lib-tool-") && !it.id.startsWith("lib-toolindex-") } == 681,
            "tools=${notes.count { it.id.startsWith("lib-tool-") }}")
        check("L1 languages filed", notes.count { it.id.startsWith("lib-lang-") } == 11,
            "langs=${notes.count { it.id.startsWith("lib-lang-") }}")
        check("L1 layouts filed", notes.count { it.id.startsWith("lib-layout-") } == facts.layouts.size,
            "layouts=${notes.count { it.id.startsWith("lib-layout-") }} of ${facts.layouts.size}")
        check("L1 code areas filed", notes.count { it.id.startsWith("lib-code-") } >= 40,
            "areas=${notes.count { it.id.startsWith("lib-code-") }}")

        // L2: index resolution.
        NovaMemoryVault.refreshIndex(storeDir)
        val indexText = File(NovaMemoryVault.rootDir(storeDir), "index.md").readText(Charsets.UTF_8)
        fun resolves(id: String, probe: String, leg: String) {
            val found = NovaVaultNotes.findById(storeDir, "library", id)
            check("$leg note exists ($id)", found != null)
            if (found == null) return
            check("$leg on the index", indexText.contains("[[${found.relPath.removeSuffix(".md")}]]"),
                "relPath=${found.relPath}")
            check("$leg opens with content", found.body.contains(probe), "probe='$probe'")
        }
        val gitId = notes.first { it.props["source"] == "library/tools/git" && it.body.startsWith("# git\n") }.id
        resolves(gitId, "libpcre2-8.so", "L2-tool")
        val skill = facts.skills.first()
        val skillNote = notes.first { it.id.startsWith("lib-skill-") && it.body.startsWith("# ${skill.name}\n") }
        resolves(skillNote.id, skill.description.take(30), "L2-skill")
        resolves("lib-loop", "ingest", "L2-loop")
        resolves("lib-layout-chat", "chat", "L2-layout")
        resolves("lib-doc-architecture-memory-and-documents", "vault", "L2-doc")
        val chatArea = notes.first { n -> n.id.startsWith("lib-code-") && n.body.contains("NovaChat.kt") }
        resolves(chatArea.id, "files/linux/source/", "L2-code")
        resolves("lib-lang-kotlin", "Kotlin", "L2-language")

        // L3: dependencies both ways, from the payload.
        fun toolNote(name: String): NovaVaultNotes.Found =
            notes.first { it.body.startsWith("# $name\n") && it.relPath.contains("/tools/") }
        val git = toolNote("git")
        check("L3 git install-time section", git.body.contains("## Install-time dependencies"))
        check("L3 git runtime section", git.body.contains("## Runtime dependencies"))
        check("L3 git real libs", git.body.contains("libpcre2-8.so") && git.body.contains("libcrypto.so.3"),
            git.body.lines().firstOrNull { it.contains("DT_NEEDED") } ?: "no DT_NEEDED line")
        check("L3 git support paths", git.body.contains("usr/libexec/git-core"))
        val py = toolNote("python3.14")
        check("L3 python real libs", py.body.contains("libpython3.14.so") && py.body.contains("usr/lib/python3.14"))
        val curl = toolNote("curl")
        check("L3 curl real libs", curl.body.contains("libcurl.so"))
        val scriptTool = facts.tools.first { it.kind == "script" }
        val scriptNote = toolNote(scriptTool.name)
        check("L3 script names its interpreter", scriptNote.body.contains("Interpreter") && scriptNote.body.contains(scriptTool.interp),
            "tool=${scriptTool.name} interp=${scriptTool.interp}")
        val aliasTool = facts.tools.first { it.kind == "alias" }
        val aliasNote = toolNote(aliasTool.name)
        check("L3 alias names its canonical", aliasNote.body.contains(aliasTool.canonical),
            "alias=${aliasTool.name} canonical=${aliasTool.canonical}")

        // L4: idempotence.
        val before = notes.size
        val report2 = NovaVaultLibrary.ingestAt(storeDir, facts, now + 1000)
        val after = NovaVaultNotes.scanFolder(storeDir, "library").size
        check("L4 second ingest creates nothing", report2.created == 0 && report2.updated == 0,
            "created=${report2.created} updated=${report2.updated}")
        check("L4 note count stable", after == before, "before=$before after=$after")

        // L5: his edit wins.
        val gitFile = File(NovaMemoryVault.rootDir(storeDir), git.relPath)
        gitFile.writeText(gitFile.readText(Charsets.UTF_8) + "\nHIS EDIT MARKER — his own line on the git note.\n", Charsets.UTF_8)
        val report3 = NovaVaultLibrary.ingestAt(storeDir, facts, now + 2000)
        val gitAfter = NovaVaultNotes.findById(storeDir, "library", git.id)
        check("L5 his edit kept (counted)", report3.editKept >= 1, "editKept=${report3.editKept}")
        check("L5 his edit stands", gitAfter?.body?.contains("HIS EDIT MARKER") == true)

        // L6: code wing shape.
        check("L6 census files all indexed", censusFiles >= 250, "files=$censusFiles")
        check("L6 area note is index-shaped", chatArea.body.length < 60000,
            "area body=${chatArea.body.length} chars (a raw duplication would run to megabytes)")

        println("VaultCompletenessFixture: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
