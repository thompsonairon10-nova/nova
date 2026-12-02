package com.nova.agent

import java.io.File

/**
 * Vc84SkillsFixture — host proof for vc84 (Nova v15.4.7, LEARNING &
 * CONTEXT build): the NovaSkills learning loop, the NovaSkillsStore
 * glue, the roster attach cycle, and NovaProjectContext assembly.
 *
 * W4b ALIGNMENT: this fixture is aligned to the FINAL Hermes-format
 * API of record (workers/w1b: NovaSkills.parseCatalog /
 * validateAuthored / serialise(meta) / distilBody(3-arg) /
 * bumpPatch / pickCategory; Record.source in {"library","learned"}
 * — "shipped" and shippedRecord() are gone; Record.category and
 * the String semver Record.version; learned folders at
 * skills/<category>/<name>/SKILL.md; refine backups named
 * SKILL.v<previous-version>.md). Store/settlement/roster/
 * project-context logic is carried over from the w4 fixture where
 * it still applies. The community-intake section (design §7 E)
 * stays OUT of scope — a different build. House pattern:
 * Vc73RosterFixture / Vc68WriteBackFixture (check(name, cond)
 * tally, PASS/FAIL lines, summary line, non-zero exit on any
 * failure).
 *
 * It drives the PURE cores (NovaSkills, NovaProjectContext)
 * directly and the STORE paths through production
 * NovaStore.initForAccount on a temp dir (the MemoryFixture
 * discipline). NovaSkillsStore.onTurnSettled is specified to work
 * on a daemon thread, so every store effect is awaited with
 * waitUntil(deadline) polling the catalog; negative effects use a
 * bounded grace poll (staysFalse) so a slow daemon cannot make a
 * "no create" check pass by simply not having run yet — and if the
 * implementation turns out synchronous, the waits pass at once.
 *
 * vc118 AMENDMENT (owner order 2026-11-20, Ruling R1 +
 * Track C F-C6): the author stamp is SPLIT — section A2
 * below pins AUTHORED_AUTHOR == "Nova", the new
 * CREATOR_CREDIT constant, a created skill serialising
 * author: Nova AND its nova_creator metadata, an outside
 * author preserved untouched, and validateAuthored still
 * refusing an empty author. The pre-existing AUTHORED_AUTHOR
 * references in section A read the constant symbolically
 * and stand unchanged in shape.
 *
 * Registered by the coordinator as:
 *   run_suite vc84-skills-check … Vc84SkillsFixture "<tempdir>" "<srcdir>"
 * where <srcdir> is tree/project/src (source-grep pins, section G;
 * the bundled library is read from <srcdir>/../assets, section A).
 *
 * Usage: Vc84SkillsFixture <tempdir> <srcdir>
 */
object Vc84SkillsFixture {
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

    /** Poll [cond] until it holds or [timeoutMs] elapses. */
    private fun waitUntil(timeoutMs: Long, cond: () -> Boolean): Boolean {
        val end = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < end) {
            if (cond()) return true
            Thread.sleep(40)
        }
        return cond()
    }

    /** True only if [cond] stays false for the whole grace window —
     *  the negative-effect discipline for async settlement. */
    private fun staysFalse(graceMs: Long, cond: () -> Boolean): Boolean {
        val end = System.currentTimeMillis() + graceMs
        while (System.currentTimeMillis() < end) {
            if (cond()) return false
            Thread.sleep(40)
        }
        return !cond()
    }

    private fun catalog(): List<NovaSkills.Record> = NovaSkillsStore.catalog()

    private fun learned(): List<NovaSkills.Record> =
        catalog().filter { it.source == "learned" }

    private fun recByName(name: String): NovaSkills.Record? =
        catalog().firstOrNull { it.name == name }

    private fun settle(
        userText: String,
        steps: List<String>,
        replyText: String,
        completed: Boolean,
        rosterSlug: String?
    ) {
        NovaSkillsStore.onTurnSettled(userText, steps, replyText, completed, rosterSlug)
    }

    private fun partition(): File? = NovaStore.currentFile()?.parentFile

    /** The file [fileName] in [rec]'s own folder, located via the
     *  record's category (the Hermes layout
     *  skills/<category>/<name>/) — never a hardcoded category.
     *  A category-less record falls back to a by-name folder
     *  search, mirroring the store's own resolution. */
    private fun liveFile(rec: NovaSkills.Record, fileName: String = "SKILL.md"): File? {
        val part = partition() ?: return null
        val base = File(part, "skills")
        if (rec.category.isNotEmpty()) {
            return File(File(File(base, rec.category), rec.name), fileName)
        }
        val flat = File(File(base, rec.name), fileName)
        if (flat.exists()) return flat
        val cats = base.listFiles { f -> f.isDirectory } ?: return flat
        for (cat in cats) {
            val f = File(File(cat, rec.name), fileName)
            if (f.exists()) return f
        }
        return flat
    }

    /** The full stored SKILL.md text for [rec] ("" when unreadable). */
    private fun skillText(rec: NovaSkills.Record): String {
        val f = liveFile(rec) ?: return ""
        return try {
            if (f.isFile) f.readText(Charsets.UTF_8) else ""
        } catch (e: Exception) {
            ""
        }
    }

    /** The parsed body of [rec]'s stored SKILL.md ("" when unreadable). */
    private fun skillBody(rec: NovaSkills.Record): String =
        NovaSkills.parseCatalog(skillText(rec))?.body ?: ""

    /** A canned catalog record, built directly (Record's field
     *  types are part of the final API — no shippedRecord helper
     *  exists anymore). */
    private fun cannedRecord(
        name: String,
        description: String,
        category: String = "personal"
    ): NovaSkills.Record = NovaSkills.Record(
        name = name,
        description = description,
        source = "library",
        category = category,
        rosterSlug = "",
        version = "1.0.0",
        uses = 0,
        successes = 0,
        createdAt = "",
        updatedAt = "",
        bodySha256 = "",
        bodyChars = 0
    )

    @JvmStatic
    fun main(args: Array<String>) {
        try {
            run(args)
        } catch (e: Throwable) {
            failures++
            println("FAIL fixture completed without exception (${e.javaClass.simpleName}: ${e.message})")
            e.printStackTrace()
        }
        println("Vc84SkillsFixture: $passes/${passes + failures} PASS")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    private fun run(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        val srcDir = File(args[1])

        // =================================================================
        // A. Parse / serialise / authored hardline (pure core, Hermes format)
        // =================================================================
        val exName = "export-chat-as-pdf"
        val exDesc = "Export the chat transcript to a PDF file."
        val exMetaMap = mapOf(
            "nova_source" to "learned",
            "nova_stephash" to "0123abcd"
        )
        val exBody = "# Export chat as PDF Skill\n\n" +
            "This skill captures the procedure Nova used for exporting a chat.\n\n" +
            "## When to Use\n- When the user asks to export a chat.\n\n" +
            "## Procedure\n" +
            "1. Open the chat menu and choose Export.\n" +
            "2. Select PDF as the export format.\n" +
            "3. Save the file to Downloads and confirm it opens.\n\n" +
            "## Pitfalls\n- Captured from one successful run.\n\n" +
            "## Verification\nA PDF of the transcript in Downloads that opens cleanly.\n"
        val exMeta = NovaSkills.SkillMeta(
            name = exName,
            description = exDesc,
            version = "0.1.0",
            author = NovaSkills.AUTHORED_AUTHOR,
            license = NovaSkills.AUTHORED_LICENSE,
            platforms = listOf("android"),
            tags = listOf("Export", "Chat", "Pdf"),
            relatedSkills = listOf("arxiv"),
            metadata = exMetaMap,
            body = exBody
        )
        val emitted = NovaSkills.serialise(exMeta)
        check("A: serialise emits a frontmatter document", emitted.startsWith("---"))
        val parsed = NovaSkills.parseCatalog(emitted)
        check("A: emitted example re-parses via parseCatalog", parsed != null)
        check("A: round-trip name equal", parsed?.name == exName)
        check("A: round-trip description equal", parsed?.description == exDesc)
        check("A: round-trip version equal", parsed?.version == "0.1.0")
        check("A: round-trip author equal", parsed?.author == NovaSkills.AUTHORED_AUTHOR)
        check("A: round-trip license equal", parsed?.license == NovaSkills.AUTHORED_LICENSE)
        check("A: round-trip platforms equal", parsed?.platforms == listOf("android"))
        check("A: round-trip tags equal", parsed?.tags == listOf("Export", "Chat", "Pdf"))
        check("A: round-trip related_skills equal", parsed?.relatedSkills == listOf("arxiv"))
        check("A: round-trip metadata map equal", parsed?.metadata == exMetaMap)
        check("A: round-trip body equal (trimmed)", parsed?.body?.trim() == exBody.trim())
        check(
            "A: validateAuthored accepts the emitted example",
            parsed != null && NovaSkills.validateAuthored(parsed).isEmpty()
        )
        check("A: nameValid accepts a spec name", NovaSkills.nameValid(exName))
        check("A: nameValid rejects uppercase", !NovaSkills.nameValid("ExportChat"))
        check("A: nameValid rejects leading hyphen", !NovaSkills.nameValid("-abc"))
        check("A: nameValid rejects trailing hyphen", !NovaSkills.nameValid("abc-"))
        check("A: nameValid rejects consecutive hyphens", !NovaSkills.nameValid("a--b"))
        check("A: nameValid rejects 65 chars", !NovaSkills.nameValid("a".repeat(65)))
        check("A: nameValid rejects empty", !NovaSkills.nameValid(""))

        // The strict authored hardline (validateAuthored): a
        // well-formed meta passes; each named fault is caught.
        fun authored(
            name: String = "some-skill",
            description: String = "Does a thing for the user.",
            version: String = "0.1.0",
            platforms: List<String> = listOf("android")
        ): NovaSkills.SkillMeta = NovaSkills.SkillMeta(
            name = name,
            description = description,
            version = version,
            author = NovaSkills.AUTHORED_AUTHOR,
            license = NovaSkills.AUTHORED_LICENSE,
            platforms = platforms,
            body = "# Some Skill\n\nBody text."
        )
        check(
            "A: validateAuthored accepts a well-formed authored meta",
            NovaSkills.validateAuthored(authored()).isEmpty()
        )
        check(
            "A: validateAuthored faults a 61-char description",
            NovaSkills.validateAuthored(authored(description = "d".repeat(60) + ".")).isNotEmpty()
        )
        check(
            "A: validateAuthored faults a description without a trailing '.'",
            NovaSkills.validateAuthored(authored(description = "Does a thing for the user")).isNotEmpty()
        )
        check(
            "A: validateAuthored faults empty platforms",
            NovaSkills.validateAuthored(authored(platforms = emptyList())).isNotEmpty()
        )
        check(
            "A: validateAuthored faults a bad name",
            NovaSkills.validateAuthored(authored(name = "Bad Name")).isNotEmpty()
        )
        check(
            "A: validateAuthored faults a non-semver version",
            NovaSkills.validateAuthored(authored(version = "1")).isNotEmpty()
        )
        check("A: bumpPatch(\"0.1.0\") == \"0.1.1\"", NovaSkills.bumpPatch("0.1.0") == "0.1.1")
        check("A: bumpPatch(\"1.2.9\") == \"1.2.10\"", NovaSkills.bumpPatch("1.2.9") == "1.2.10")
        check(
            "A: pickCategory picks research for an arXiv papers job",
            NovaSkills.pickCategory("search arxiv papers for quantum research", "Search arXiv papers") == "research"
        )
        check(
            "A: pickCategory falls back to personal when nothing matches",
            NovaSkills.pickCategory("zqxjkv wobble narp fizzle", "Zqxjkv wobble") == "personal"
        )
        val bigBody = (1..501).joinToString("\n") { "step line $it" }
        val bigParsed = NovaSkills.parseCatalog(
            NovaSkills.serialise(authored(name = "big-body-skill").copy(body = bigBody))
        )
        check("A: 501-line body parses via parseCatalog", bigParsed != null)
        check(
            "A: 501-line body -> bodyLineWarning true",
            bigParsed != null && NovaSkills.bodyLineWarning(bigParsed)
        )
        check(
            "A: 501-line body still passes validateAuthored (warning, not rejection)",
            bigParsed != null && NovaSkills.validateAuthored(bigParsed).isEmpty()
        )
        check(
            "A: ordinary body -> bodyLineWarning false",
            parsed != null && !NovaSkills.bodyLineWarning(parsed)
        )
        val derived = NovaSkills.deriveName("Export Chat as PDF!", emptySet())
        check("A: deriveName turns a title into a valid slug", derived.isNotEmpty() && NovaSkills.nameValid(derived))
        val derived2 = NovaSkills.deriveName("Export Chat as PDF!", setOf(derived))
        check(
            "A: deriveName collision -> -2 suffix, still valid",
            derived2 != derived && derived2.endsWith("-2") && NovaSkills.nameValid(derived2)
        )
        val derivedLong = NovaSkills.deriveName("a".repeat(100), emptySet())
        check(
            "A: deriveName of a 100-char title -> <=64 chars, still valid",
            derivedLong.length in 1..64 && NovaSkills.nameValid(derivedLong)
        )
        val stepsA = listOf("Open the chat menu and choose Export", "Select PDF as the export format")
        check(
            "A: stepHash stable for identical steps, changes with the steps",
            NovaSkills.stepHash(stepsA) == NovaSkills.stepHash(stepsA.toList()) &&
                NovaSkills.stepHash(stepsA) != NovaSkills.stepHash(stepsA + "One more step") &&
                NovaSkills.stepHash(stepsA).isNotBlank()
        )
        val distilled = NovaSkills.distilBody(
            "Export chat as PDF", stepsA, "A PDF of the transcript in Downloads."
        )
        check(
            "A: distilBody carries the steps and the expected result",
            distilled.contains(stepsA[0]) && distilled.contains(stepsA[1]) &&
                distilled.contains("A PDF of the transcript in Downloads.")
        )
        check(
            "A: distilBody has ## Procedure and ## Verification",
            distilled.contains("## Procedure") && distilled.contains("## Verification")
        )
        check(
            "A: distilBody has no ## Steps and no ## Revisions",
            !distilled.contains("## Steps") && !distilled.contains("## Revisions")
        )

        // Real library files from the project assets
        // (<srcdir>/../assets/skills/<category>/<name>/SKILL.md),
        // parsed with the lenient catalog parse.
        val assetsDir = File(srcDir.parentFile, "assets")
        val arxivFile = File(assetsDir, "skills/research/arxiv/SKILL.md")
        val arxivText = try {
            arxivFile.readText(Charsets.UTF_8)
        } catch (e: Exception) {
            ""
        }
        val arxiv = NovaSkills.parseCatalog(arxivText)
        check("A: parseCatalog parses the real library arxiv SKILL.md", arxiv != null)
        check("A: arxiv name is arxiv", arxiv?.name == "arxiv")
        check(
            "A: arxiv description is the library description",
            arxiv?.description == "Search arXiv papers by keyword, author, category, or ID."
        )
        check(
            "A: arxiv category is research (frontmatter or path segment)",
            arxiv != null && (arxiv.category == "research" ||
                arxivFile.parentFile?.parentFile?.name == "research")
        )
        val githubFile = File(assetsDir, "skills/software-development/github/SKILL.md")
        val githubText = try {
            githubFile.readText(Charsets.UTF_8)
        } catch (e: Exception) {
            ""
        }
        val github = NovaSkills.parseCatalog(githubText)
        check("A: parseCatalog parses the real library github SKILL.md", github != null)
        check("A: github name is github", github?.name == "github")
        check(
            "A: github category is software-development (frontmatter or path segment)",
            github != null && (github.category == "software-development" ||
                githubFile.parentFile?.parentFile?.name == "software-development")
        )

        // One embedded block-list frontmatter sample: the lenient
        // parse must accept YAML block lists for platforms/tags.
        val blockListText = "---\n" +
            "name: block-list-sample\n" +
            "description: \"A sample skill with block list frontmatter.\"\n" +
            "version: 1.0.0\n" +
            "author: Hermes Agent\n" +
            "license: MIT\n" +
            "platforms:\n" +
            "  - linux\n" +
            "  - macos\n" +
            "metadata:\n" +
            "  hermes:\n" +
            "    tags:\n" +
            "      - Research\n" +
            "      - Papers\n" +
            "    related_skills: [pdf]\n" +
            "---\n\n# Block List Sample\n\nBody text.\n"
        val blockParsed = NovaSkills.parseCatalog(blockListText)
        check("A: parseCatalog accepts an embedded block-list frontmatter sample", blockParsed != null)
        check(
            "A: block-list platforms and tags land in the meta",
            blockParsed?.platforms == listOf("linux", "macos") &&
                blockParsed?.tags == listOf("Research", "Papers")
        )


        // =================================================================
        // A2. vc118 (owner order 2026-11-20, Ruling R1, F-C6): the split stamp
        // =================================================================
        check(
            "A2 vc118: AUTHORED_AUTHOR is Nova (the truthful author of a distilled skill)",
            NovaSkills.AUTHORED_AUTHOR == "Nova"
        )
        check(
            "A2 vc118: CREATOR_CREDIT is the credit string of record",
            NovaSkills.CREATOR_CREDIT == "Airon D Thompson"
        )
        val creatorMeta = authored().copy(
            metadata = mapOf(
                "nova_source" to "learned",
                "nova_creator" to NovaSkills.CREATOR_CREDIT,
                "nova_stephash" to "0123abcd"
            )
        )
        val creatorEmitted = NovaSkills.serialise(creatorMeta)
        check(
            "A2 vc118: a created learned skill serialises author: Nova AND nova_creator metadata",
            creatorEmitted.contains("author: Nova\n") &&
                creatorEmitted.contains("nova_creator: Airon D Thompson") &&
                NovaSkills.parseCatalog(creatorEmitted)?.metadata?.get("nova_creator") == NovaSkills.CREATOR_CREDIT &&
                NovaSkills.parseCatalog(creatorEmitted)?.author == "Nova"
        )
        val outsideText = NovaSkills.serialise(
            authored().copy(
                author = "Outside Author",
                metadata = mapOf("nova_source" to "learned")
            )
        )
        val outsideParsed = NovaSkills.parseCatalog(outsideText)
        check(
            "A2 vc118: an outside author is preserved — never overwritten, never given a co-author",
            outsideParsed?.author == "Outside Author" &&
                outsideParsed?.metadata?.containsKey("nova_creator") == false
        )
        check(
            "A2 vc118: validateAuthored still refuses an empty author",
            NovaSkills.validateAuthored(authored().copy(author = "")).isNotEmpty()
        )
        val skillsSrc = File(srcDir, "com/nova/agent/NovaSkills.kt").readText()
        check(
            "A2 vc118: create + patch assemblies set nova_creator from the constant, beside nova_source (source pin)",
            skillsSrc.contains("metadata[\"nova_creator\"] = NovaSkills.CREATOR_CREDIT") &&
                skillsSrc.contains("newMetadata[\"nova_creator\"] = NovaSkills.CREATOR_CREDIT")
        )

        // =================================================================
        // B. Distil gate + create (store-backed, temp account "fixture")
        // =================================================================
        NovaStore.initForAccount(dir, "fixture")
        check(
            "B: store loaded for the fixture account, file inside the temp dir",
            NovaStore.isLoaded() && NovaStore.currentFile() != null &&
                NovaStore.currentFile()!!.path.startsWith(dir.path)
        )
        NovaSkillsStore.startupScan()
        check("B: fresh account catalog has no learned skill", learned().isEmpty())

        settle("hello, how are you today", emptyList(), "I am well, thanks for asking.", true, null)
        check(
            "B: plain-chat settle (no steps, no roster) creates no learned skill",
            staysFalse(1200) { learned().isNotEmpty() }
        )
        settle(
            "rotate the service api key and update the config",
            listOf(
                "Open the service settings page",
                "Copy the key sk-FAKEFAKEFAKEFAKEFAKEFAKE123456 into the config file",
                "Restart the service and confirm it loads"
            ),
            "Done — the key is rotated and the service restarted.",
            true, null
        )
        check(
            "B: secret-shaped step text -> no skill created",
            staysFalse(1500) { learned().isNotEmpty() }
        )
        settle(
            "export the photo library to an external drive",
            listOf("Connect the external drive", "Copy the photo library across"),
            "Stopped before finishing.",
            false, null
        )
        check(
            "B: failed settle (completed=false) with steps creates no skill",
            staysFalse(1200) { learned().isNotEmpty() }
        )

        val jobExport = "export the chat transcript as a pdf document"
        val stepsExport = listOf(
            "Open the chat menu and choose Export",
            "Select PDF as the export format",
            "Save the file to Downloads and confirm it opens"
        )
        val replyExport = "Done — the transcript is saved as a PDF in Downloads and it opens cleanly."
        settle(jobExport, stepsExport, replyExport, true, null)
        check(
            "B: completed settle with steps creates exactly one learned skill",
            waitUntil(5000) { learned().size == 1 }
        )
        val first = learned().firstOrNull()
        val firstName = first?.name ?: ""
        check("B: created record source=learned", first?.source == "learned")
        check(
            "B: created record source is in {library, learned} (no shipped class)",
            first?.source in setOf("library", "learned")
        )
        check("B: created record version is \"0.1.0\"", first?.version == "0.1.0")
        check("B: created record carries a category", !first?.category.isNullOrEmpty())
        check("B: created record carries no roster slug", first?.rosterSlug.isNullOrBlank())
        check("B: created record name is spec-valid", first != null && NovaSkills.nameValid(first.name))
        check(
            "B: created description is <=60 chars and ends with '.'",
            first != null && first.description.length in 1..60 && first.description.endsWith(".")
        )
        val firstPath = first?.let { rec ->
            partition()?.let { p ->
                File(File(File(File(p, "skills"), rec.category), rec.name), "SKILL.md")
            }
        }
        check(
            "B: body file exists at <partition>/skills/<category>/<name>/SKILL.md",
            first != null && first.category.isNotEmpty() && firstPath?.isFile == true
        )
        val firstText = first?.let { skillText(it) } ?: ""
        check(
            "B: body file re-parses via parseCatalog with the same name",
            NovaSkills.parseCatalog(firstText)?.name == firstName && firstName.isNotEmpty()
        )
        val firstBody = first?.let { skillBody(it) } ?: ""
        check(
            "B: created body contains ## Procedure and ## Verification",
            firstBody.contains("## Procedure") && firstBody.contains("## Verification")
        )
        check(
            "B: created body contains no ## Revisions and no ## Steps",
            !firstBody.contains("## Revisions") && !firstBody.contains("## Steps")
        )

        // =================================================================
        // C. Refine + versioning + caution (same account, via onTurnSettled)
        // =================================================================
        val beforeIdent = recByName(firstName)
        settle(jobExport, stepsExport.toList(), replyExport, true, null)
        check(
            "C: identical re-run bumps uses and successes",
            waitUntil(5000) {
                val r = recByName(firstName)
                r != null && beforeIdent != null && r.uses > beforeIdent.uses && r.successes > beforeIdent.successes
            }
        )
        check(
            "C: identical re-run is idempotent — version stays \"0.1.0\"",
            recByName(firstName)?.version == "0.1.0"
        )
        check("C: identical re-run creates no sibling skill", learned().size == 1)

        val stepsExportV2 = listOf(
            "Open the chat menu and choose Export",
            "Select PDF/A as the archival export format",
            "Save the file to Downloads and confirm it opens",
            "Verify the PDF page count matches the transcript"
        )
        settle(jobExport, stepsExportV2, replyExport, true, null)
        check(
            "C: changed step list refines the same skill to version \"0.1.1\"",
            waitUntil(5000) { recByName(firstName)?.version == "0.1.1" }
        )
        val firstNow = recByName(firstName)
        check(
            "C: previous version preserved beside SKILL.md as SKILL.v0.1.0.md",
            firstNow != null && liveFile(firstNow, "SKILL.v0.1.0.md")?.isFile == true
        )
        val v2Body = firstNow?.let { skillBody(it) } ?: ""
        check(
            "C: refined body has ## Procedure and ## Verification, no ## Revisions / ## Steps",
            v2Body.contains("## Procedure") && v2Body.contains("## Verification") &&
                !v2Body.contains("## Revisions") && !v2Body.contains("## Steps")
        )
        check("C: refine created no sibling skill", learned().size == 1)

        settle(
            "water the greenhouse plants on a schedule",
            listOf(
                "Fill the watering can at the tap",
                "Water each greenhouse bed evenly",
                "Log the watering time in the garden notebook"
            ),
            "Done — every bed is watered and the time is logged.",
            true, null
        )
        check(
            "C: unrelated job creates a second, sibling skill",
            waitUntil(5000) { learned().size == 2 }
        )
        val sibling = learned().firstOrNull { it.name != firstName }
        check("C: sibling is a distinct learned skill", sibling != null && sibling.source == "learned")
        check(
            "C: first skill untouched by the sibling create (still version \"0.1.1\")",
            recByName(firstName)?.version == "0.1.1"
        )

        // Caution path: a FAILED settle matching a learned skill
        // appends a dated bullet under its ## Pitfalls — the body
        // changes, the version does not.
        settle(
            jobExport,
            listOf("Open the chat menu and choose Export", "Start the PDF export"),
            "Stopped before finishing.",
            false, null
        )
        check(
            "C: failed settle appends a caution pitfall to the matched skill's body",
            waitUntil(5000) {
                val r = recByName(firstName)
                r != null && skillBody(r).contains("caution — a later attempt")
            }
        )
        val cautionBody = recByName(firstName)?.let { skillBody(it) } ?: ""
        check(
            "C: the caution text lands under ## Pitfalls",
            cautionBody.indexOf("## Pitfalls") >= 0 &&
                cautionBody.indexOf("caution — a later attempt") > cautionBody.indexOf("## Pitfalls")
        )
        check(
            "C: caution path does not bump the version (still \"0.1.1\")",
            recByName(firstName)?.version == "0.1.1"
        )

        // =================================================================
        // D. Consult / selection
        // =================================================================
        val shipExport = cannedRecord(
            "export-chat-as-pdf",
            "Export the current chat transcript to a PDF document. Use when he asks to save or export a conversation as a document."
        )
        val shipWater = cannedRecord(
            "water-greenhouse-plants",
            "Water the greenhouse plants and log the watering time. Use when he asks to water the garden or the greenhouse."
        )
        val shipRadio = cannedRecord(
            "tune-radio-stations",
            "Scan and save radio stations on the car radio. Use when he asks to tune the radio or find stations."
        )
        val canned = listOf(shipWater, shipRadio, shipExport)
        val ranked = NovaSkills.candidates("export the chat transcript as a pdf document", canned)
        check(
            "D: candidates ranks the on-topic skill first for its own job text",
            ranked.isNotEmpty() && ranked.first().record.name == "export-chat-as-pdf" && ranked.first().score > 0
        )
        check(
            "D: candidates respects the limit",
            NovaSkills.candidates("export the chat transcript as a pdf document", canned, 2).size <= 2
        )
        check("D: candidates of an empty job text is empty", NovaSkills.candidates("", canned).isEmpty())
        val idxBlock = NovaSkills.indexBlock(canned)
        check(
            "D: indexBlock lists every record (names ride the block)",
            idxBlock.contains("export-chat-as-pdf") && idxBlock.contains("water-greenhouse-plants") &&
                idxBlock.contains("tune-radio-stations")
        )
        check("D: indexBlock of an empty catalog is \"\"", NovaSkills.indexBlock(emptyList()) == "")
        val many = (1..40).map { i ->
            cannedRecord(
                "skill-number-$i",
                "Description for canned skill number $i with several descriptive words to fill the index block."
            )
        }
        val cappedIdx = NovaSkills.indexBlock(many, 400)
        val overflowLine = cappedIdx.lines().any { l ->
            l.contains("more", ignoreCase = true) || l.contains("overflow", ignoreCase = true) ||
                l.contains("additional", ignoreCase = true) || l.contains("others", ignoreCase = true) ||
                l.contains("…") || Regex("""\+\d+""").containsMatchIn(l)
        }
        check(
            "D: indexBlock respects the cap and counts the overflow on its own line",
            cappedIdx.length <= 520 && (1..40).any { !cappedIdx.contains("skill-number-$it") } && overflowLine
        )
        check(
            "D: indexBlock respects the default 2400-char cap",
            NovaSkills.indexBlock(many).length <= 2520
        )
        check(
            "D: store consult below threshold returns \"\"",
            NovaSkillsStore.consult("zqxjkv wobble narp fizzle quux") == ""
        )
        val consulted = NovaSkillsStore.consult(jobExport)
        check("D: store consult on-topic returns a block", consulted.isNotEmpty())
        val consultBody = "# Export chat as PDF\n\n## Procedure\n1. Open the chat menu and choose Export.\n" +
            "2. Select PDF as the export format.\n"
        val cBlock = NovaSkills.consultBlock(shipExport, consultBody)
        val cLow = cBlock.lowercase()
        check(
            "D: consultBlock carries the precedence header (skill is data, Nova Systems outranks it)",
            cLow.contains("nova systems") || cLow.contains("not law") ||
                cLow.contains("precedence") || cLow.contains("outranks")
        )
        check(
            "D: consultBlock of a canned record carries the skill body",
            cBlock.contains("Open the chat menu and choose Export")
        )
        val bigConsult = NovaSkills.consultBlock(shipExport, "x".repeat(7000), 6000)
        check(
            "D: consultBlock over the cap is cut with a truncation notice",
            (bigConsult.contains("continues past", ignoreCase = true) ||
                bigConsult.contains("truncat", ignoreCase = true)) && bigConsult.length <= 6500
        )

        // =================================================================
        // E. ProjectContext assembly (pure core)
        // =================================================================
        check(
            "E: FILE_ORDER is the design order (.hermes, AGENTS, CLAUDE, .cursorrules, SOUL)",
            NovaProjectContext.FILE_ORDER ==
                listOf(".hermes.md", "AGENTS.md", "CLAUDE.md", ".cursorrules", "SOUL.md")
        )
        val projFiles = listOf(
            NovaProjectContext.FileText(".hermes.md", "Hermes project conventions marker.", 1000L),
            NovaProjectContext.FileText("AGENTS.md", "Agents project instructions marker.", 2000L),
            NovaProjectContext.FileText("CLAUDE.md", "Claude project instructions marker.", 3000L),
            NovaProjectContext.FileText(".cursorrules", "Cursor rules marker.", 4000L),
            NovaProjectContext.FileText("SOUL.md", "Project persona marker.", 5000L)
        )
        val projBlock = NovaProjectContext.assemble("my-project", projFiles)
        check("E: full set -> header names the project root", projBlock.contains("my-project"))
        check(
            "E: full set -> header carries the data-not-law line",
            projBlock.contains("not law", ignoreCase = true)
        )
        val positions = NovaProjectContext.FILE_ORDER.map { projBlock.indexOf(it) }
        check(
            "E: full set -> sections appear in FILE_ORDER order",
            positions.all { it >= 0 } && positions == positions.sorted()
        )
        check(
            "E: full set -> every file's content rides its section",
            projBlock.contains("Hermes project conventions marker.") &&
                projBlock.contains("Agents project instructions marker.") &&
                projBlock.contains("Claude project instructions marker.") &&
                projBlock.contains("Cursor rules marker.") &&
                projBlock.contains("Project persona marker.")
        )
        check(
            "E: SOUL.md section is last",
            projBlock.indexOf("SOUL.md") > projBlock.indexOf(".cursorrules") &&
                projBlock.indexOf("SOUL.md") == positions.maxOrNull()
        )
        val partialBlock = NovaProjectContext.assemble(
            "my-project",
            listOf(
                NovaProjectContext.FileText("AGENTS.md", "Only agents here.", 2000L),
                NovaProjectContext.FileText("SOUL.md", "Only persona here.", 5000L)
            )
        )
        check(
            "E: missing files -> no placeholder sections for them",
            partialBlock.contains("AGENTS.md") && partialBlock.contains("SOUL.md") &&
                !partialBlock.contains(".hermes.md") && !partialBlock.contains("CLAUDE.md") &&
                !partialBlock.contains(".cursorrules")
        )
        check(
            "E: empty file set -> \"\"",
            NovaProjectContext.assemble("my-project", emptyList()) == ""
        )
        val bigFileBlock = NovaProjectContext.assemble(
            "caps-project",
            listOf(NovaProjectContext.FileText("AGENTS.md", "a".repeat(5000), 1000L))
        )
        check(
            "E: per-file cap cuts a 5000-char file with a truncation notice",
            (bigFileBlock.contains("truncat", ignoreCase = true) ||
                bigFileBlock.contains("continues past", ignoreCase = true)) &&
                !bigFileBlock.contains("a".repeat(4100)) && bigFileBlock.length < 5000
        )
        val fiveBig = listOf(
            NovaProjectContext.FileText(".hermes.md", "h".repeat(3900), 1000L),
            NovaProjectContext.FileText("AGENTS.md", "a".repeat(3900), 2000L),
            NovaProjectContext.FileText("CLAUDE.md", "c".repeat(3900), 3000L),
            NovaProjectContext.FileText(".cursorrules", "u".repeat(3900), 4000L),
            NovaProjectContext.FileText("SOUL.md", "s".repeat(3900), 5000L)
        )
        val totalBlock = NovaProjectContext.assemble("caps-project", fiveBig)
        check(
            "E: total cap holds across five near-cap files",
            totalBlock.length <= 12800 && totalBlock.length < 19500 &&
                (totalBlock.contains("truncat", ignoreCase = true) ||
                    totalBlock.contains("continues past", ignoreCase = true))
        )
        val key1 = NovaProjectContext.cacheKey("my-project", projFiles)
        check(
            "E: cacheKey stable when nothing changes",
            key1 == NovaProjectContext.cacheKey("my-project", projFiles) && key1.isNotBlank()
        )
        val mtimeChanged = projFiles.map {
            if (it.name == "CLAUDE.md") NovaProjectContext.FileText(it.name, it.text, it.mtime + 1) else it
        }
        check(
            "E: cacheKey changes when one mtime changes",
            NovaProjectContext.cacheKey("my-project", mtimeChanged) != key1
        )
        val textChanged = projFiles.map {
            if (it.name == "CLAUDE.md") NovaProjectContext.FileText(it.name, it.text + " extended", it.mtime) else it
        }
        check(
            "E: cacheKey changes when one file's size changes",
            NovaProjectContext.cacheKey("my-project", textChanged) != key1
        )

        // =================================================================
        // F. Roster attach cycle
        // =================================================================
        val slug = "mobile-app-builder"
        val coreName = "mobile-app-builder-learned-core"
        val rosterJob = "build an android app for tracking plant watering"
        settle(
            rosterJob,
            listOf(
                "Scaffold the Android app module",
                "Add the watering schedule screen",
                "Build the APK and verify it installs"
            ),
            "Done — the app builds and installs.",
            true, slug
        )
        check(
            "F: first completed job under a slug creates <slug>-learned-core",
            waitUntil(5000) { recByName(coreName) != null }
        )
        check("F: core record carries the roster slug", recByName(coreName)?.rosterSlug == slug)
        check("F: core record starts at version \"0.1.0\"", recByName(coreName)?.version == "0.1.0")
        val attach1 = NovaSkillsStore.attachForRoster(slug, rosterJob)
        check(
            "F: attachForRoster returns the core body",
            attach1.contains("Scaffold the Android app module")
        )
        check(
            "F: attachForRoster carries the learned header",
            attach1.contains("learned", ignoreCase = true)
        )
        settle(
            "build an android app for tracking plant watering with reminders",
            listOf(
                "Scaffold the Android app module",
                "Add reminder notifications for watering times",
                "Build the APK and verify it installs"
            ),
            "Done — the app builds, installs, and the reminders fire.",
            true, slug
        )
        check(
            "F: second changed job under the same slug refines the core to version \"0.1.1\"",
            waitUntil(5000) { recByName(coreName)?.version == "0.1.1" }
        )
        check(
            "F: the refine created no new skill for the slug",
            catalog().count { it.rosterSlug == slug } == 1
        )
        settle(
            "design the database schema for the ordering service backend",
            listOf(
                "Sketch the tables for plants and watering events",
                "Add indexes for the schedule queries",
                "Write the migration and run it on a scratch database"
            ),
            "Done — the schema is migrated and the queries are indexed.",
            true, "backend-architect"
        )
        check(
            "F: a job under a different slug creates that slug's own core",
            waitUntil(5000) { recByName("backend-architect-learned-core") != null }
        )
        check(
            "F: the different-slug job left the first slug's records untouched",
            catalog().count { it.rosterSlug == slug } == 1 && recByName(coreName)?.version == "0.1.1"
        )
        val rosterCountBefore = catalog().count { it.rosterSlug.isNotEmpty() }
        val learnedCountBefore = learned().size
        settle(
            "organise the photo library into albums",
            listOf(
                "Group the photos by month",
                "Create one album per month",
                "Move each photo into its album"
            ),
            "Done — the library is organised into monthly albums.",
            true, null
        )
        check(
            "F: settle with rosterSlug=null still creates its general skill",
            waitUntil(5000) { learned().size == learnedCountBefore + 1 }
        )
        check(
            "F: settle with rosterSlug=null creates no roster records",
            catalog().count { it.rosterSlug.isNotEmpty() } == rosterCountBefore
        )
        NovaStore.switchToAccount(dir, "fixture-scratch")
        check("F: reload leg left the fixture account", NovaStore.accountScope == "fixture-scratch")
        NovaStore.switchToAccount(dir, "fixture")
        NovaSkillsStore.startupScan()
        val attachAfterReload = NovaSkillsStore.attachForRoster(slug, rosterJob)
        check(
            "F: after a store reload, attachForRoster still returns the core (persistence)",
            attachAfterReload.contains("Scaffold the Android app module") &&
                recByName(coreName)?.version == "0.1.1"
        )

        // =================================================================
        // H. Doors' backend: list / show / forget / startup scan
        // =================================================================
        val listText = NovaSkillsStore.listText()
        check(
            "H: listText names the learned and roster skills",
            listText.contains(firstName) && listText.contains(coreName)
        )
        val shown: String? = NovaSkillsStore.showText(firstName)
        check(
            "H: showText returns the skill body",
            shown?.contains("Open the chat menu and choose Export") == true
        )
        NovaSkillsStore.forget(firstName)
        check(
            "H: forget removes the skill from the catalog",
            waitUntil(5000) { recByName(firstName) == null }
        )
        check(
            "H: forget is targeted — the roster core survives it",
            recByName(coreName) != null
        )

        // =================================================================
        // G. Source pins (srcdir = tree/project/src)
        // =================================================================
        fun readSrc(name: String): String = try {
            File(File(srcDir, "com/nova/agent"), name).readText(Charsets.UTF_8)
        } catch (e: Exception) {
            ""
        }
        val chatSrc = readSrc("NovaChat.kt")
        check(
            "G: NovaChat.kt calls NovaSkillsStore.onTurnSettled (settlement hook wired)",
            chatSrc.contains("NovaSkillsStore.onTurnSettled")
        )
        check(
            "G: NovaChat.kt contains skillsPromptBlock (consult hook wired)",
            chatSrc.contains("skillsPromptBlock")
        )
        check(
            "G: NovaChat.kt contains NovaProjectContext.blockForTurn (project context wired)",
            chatSrc.contains("NovaProjectContext.blockForTurn")
        )
        check(
            "G: NovaStore.kt defaults contain \"skills\"",
            readSrc("NovaStore.kt").contains("\"skills\"")
        )
        val contextSrc = readSrc("NovaContext.kt")
        check(
            "G: NovaContext.kt contains the NovaSkills index call (Level-1 index wired)",
            contextSrc.contains("NovaSkills") && contextSrc.contains("indexBlock")
        )
        check(
            "G: NovaChatDoors.kt routes /skills",
            readSrc("NovaChatDoors.kt").contains("/skills")
        )
    }
}
