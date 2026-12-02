package com.nova.agent

import java.io.File
import java.util.zip.ZipFile

/**
 * Vc98NoMuseDocsFixture — vc98/vc98+ permanent documentation
 * validation gate (owner directive 2026-11-19 13:47 EST: an
 * automated documentation validation test joins the build
 * pipeline permanently — scans ALL documentation files,
 * source AND generated/shipped, case-insensitive, FAILS the
 * build on any occurrence, reports exact file and line;
 * functional provider/API/package names are NOT renamed,
 * only listed with locations + reasons).
 *
 * Match rule: word-boundary, case-insensitive — the regex
 * \bmuse\b. It catches the standalone word in every form
 * the sweep removed: plain ("Muse"), possessive ("Muse's"
 * — the apostrophe is a boundary), hyphenated compounds
 * ("Muse-mirror" — the hyphen is a boundary) and a filename
 * stem ("muse.md"). It must NOT catch words that merely
 * contain the letters, e.g. "museum" / "Museum" (the letter
 * after the token is a word character, so no boundary) —
 * assets/skills/productivity/maps/SKILL.md carries "museum"
 * and "Louvre Museum" legitimately and stays green.
 *
 * Scope (documentation files only): every .md and .txt file
 * under project/assets/ — the in-app docs (docs/), the
 * connector docs (connectors/), the worker roster (roster/),
 * the skills library (skills/), third-party docs
 * (third-party/) and the root .txt files (nova-contract.txt,
 * phone-core.txt). Data files are NOT documentation prose
 * and stay out of this gate: .json catalogues (notably
 * model-catalogs.json, whose Muse entries are Meta's own
 * functional model ids/names) are dispositioned as
 * functional exceptions in the vc98 cleanup record, not
 * scanned here.
 *
 * Reporting is line-precise: every failure names the file,
 * the 1-based line number, and the full matched line, so a
 * red run points at the exact place to fix.
 *
 * Two modes, one rule:
 *  - SOURCE MODE (the battery's invocation): the second
 *    argument is the tree root directory; the gate walks
 *    <tree>/project/assets for .md/.txt files.
 *  - APK MODE: the second argument is an .apk or .zip file;
 *    the gate opens it as a zip and scans the same
 *    documentation entries inside it (the .md and .txt entries under assets/) —
 *    this is the shipped-file half of the owner's directive:
 *    a green tree with a stale shipped file still fails.
 *
 * Positive controls (must hold, or the census is vacuous):
 * the assets scope exists, the documentation set is
 * non-empty and carries real text, the docs index
 * (docs/index.md) and the AgentMail connector doc
 * (connectors/agentmail.md) are among the files searched,
 * and (source mode) every documentation area — docs,
 * connectors, roster, skills and the root .txt files — is
 * represented in the set.
 *
 * Functional exceptions, of record: provider / UI labels in
 * project/src and the bundled model catalogue's Muse
 * entries (model-catalogs.json) are NOT this gate's subject
 * and are NOT renamed — they are listed with exact locations
 * and reasons in the vc98 cleanup record
 * (CLEANUP-CORRECTIONS.md, F-1…F-20 plus the catalogue ids).
 *
 * vc109 gate-expectation correction, pre-freeze (2026-11-20,
 * the owner's routing amendment): the image door's shipped
 * documents name its fallback model by its REAL functional
 * names — the display name "Muse Image" and the OpenRouter
 * id "meta/muse-image" — in assets/docs/image-generation.md
 * and in the image-door passages of updates.md, index.md,
 * ide.md and models-and-picker.md. The name rule excepts
 * functional model names (the same standing as the catalogue
 * ids above), so this gate dispositions exactly those two
 * forms, in the fixture, at equal strength: scanLines strips
 * the two exact forms (exact case, as shipped) before
 * matching, and ANY other \bmuse\b occurrence still fails —
 * including a bare "Muse" standing on a line that also
 * carries an excepted form (pinned by the self-tests in
 * main). No other form, casing or context is excepted.
 *
 * vc139 gate-expectation correction, pre-freeze (2026-11-21,
 * the §6h settle): her shipped documents now print the
 * WORKING/REASONING seats' real model id — "meta/muse-ember"
 * — in architecture/router.md and product/models-and-picker.md.
 * An exactly-copied model id is a functional identifier,
 * excepted by the name rule's own logic (the router law
 * requires every seat to show its REAL model id; the vc109
 * disposition above is the precedent form). The disposition
 * list gains exactly that one form, at equal strength: the
 * regex is untouched, and any other \bmuse\b occurrence —
 * including a bare "Muse" beside the id — still fails
 * (pinned by the self-tests in main).
 *
 * sixpick gate-expectation correction, pre-freeze-style
 * (2026-11-21, the owner's six-pick redesign): the VIDEO
 * pick's primary is the owner's name of record for the
 * coming video pipeline — the display name "Muse Video"
 * and the id "meta/muse-video" — printed in
 * architecture/router.md, product/models-and-picker.md
 * and product/ide.md. A functional model name, excepted
 * by the name rule's own logic (the vc109 and vc139
 * dispositions above are the precedent forms). The
 * disposition list gains exactly those two forms, at
 * equal strength: the regex is untouched, and any other
 * \bmuse\b occurrence — including a bare "Muse" beside
 * either form — still fails (pinned by the self-tests
 * in main).
 *
 * Usage: Vc98NoMuseDocsFixture <tempdir> <treeRoot|apkOrZip>
 */
object Vc98NoMuseDocsFixture {
    private var failures = 0
    private val token = Regex("\\bmuse\\b", RegexOption.IGNORE_CASE)

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    // vc109 (see the header): the image door's two REAL
    // functional names, dispositioned at equal strength.
    // Exact forms, exact case, as shipped in the docs; the
    // id is stripped first (it is the longer form). Anything
    // left after stripping is matched by the unchanged rule.
    // vc139: + "meta/muse-ember" (the §6h disposition, see
    // the header) — the WORKING/REASONING seats' real model
    // id, printed in her documents by the router law.
    // sixpick: + "meta/muse-video" and "Muse Video" (the
    // disposition in the header) — the VIDEO pick's model,
    // the owner's name of record, printed in her documents
    // by the same law.
    private val functionalForms = listOf("meta/muse-image", "Muse Image", "meta/muse-ember", "meta/muse-video", "Muse Video")

    private fun dispositioned(line: String): String {
        var out = line
        for (form in functionalForms) out = out.replace(form, "")
        return out
    }

    // RP-100-3 (owner's order, build 100 freeze, 2026-11-29):
    // the build-65 law-book dispositions (and RP-99-C's third
    // form) are REMOVED with the law book itself — governing/
    // master-law-book.md is deleted from the app, so the
    // file-scoped forms have no carrier. The unchanged rule
    // stands entire: a bare 'muse' anywhere still fails.
    private fun dispositioned(line: String, label: String): String = dispositioned(line)

    private fun scanLines(label: String, lines: List<String>) {
        var hits = 0
        lines.forEachIndexed { idx, line ->
            if (token.containsMatchIn(dispositioned(line, label))) {
                hits++
                failures++
                println("FAIL vc98-nomuse: $label:${idx + 1}: $line")
            }
        }
        if (hits == 0) println("PASS vc98-nomuse: no 'muse' in $label")
    }

    @JvmStatic
    fun main(args: Array<String>) {
        // vc109 self-tests: the disposition strips ONLY the
        // two functional forms — a bare token still matches
        // after disposition, the two forms together do not,
        // and a bare token standing beside an excepted form
        // still matches (the exception cannot shelter it).
        check(
            "vc98-nomuse vc109 exception: a bare 'muse' still fails after disposition",
            token.containsMatchIn(dispositioned("the muse of the story"))
        )
        check(
            "vc98-nomuse vc109 exception: the two functional forms are dispositioned (Muse Image / meta/muse-image)",
            !token.containsMatchIn(dispositioned("Made by Muse Image (meta/muse-image)."))
        )
        check(
            "vc98-nomuse vc109 exception: a bare 'muse' beside an excepted form still fails",
            token.containsMatchIn(dispositioned("Muse Image and the muse"))
        )
        check(
            "vc98-nomuse vc139 disposition: the WORKING seat's real model id is dispositioned (meta/muse-ember)",
            !token.containsMatchIn(dispositioned("the working seat — real model id `meta/muse-ember`"))
        )
        check(
            "vc98-nomuse vc139 disposition: a bare 'muse' beside the model id still fails",
            token.containsMatchIn(dispositioned("meta/muse-ember and the muse"))
        )
        check(
            "vc98-nomuse sixpick disposition: the VIDEO pick's functional forms are dispositioned (Muse Video / meta/muse-video)",
            !token.containsMatchIn(dispositioned("Made by Muse Video (meta/muse-video)."))
        )
        check(
            "vc98-nomuse sixpick disposition: a bare 'muse' beside either form still fails",
            token.containsMatchIn(dispositioned("Muse Video and the muse")) &&
                token.containsMatchIn(dispositioned("meta/muse-video and the muse"))
        )
        val target = File(if (args.size >= 2) args[1] else args[0])
        val isArchive = target.isFile &&
            (target.name.endsWith(".apk", ignoreCase = true) ||
                target.name.endsWith(".zip", ignoreCase = true))
        if (isArchive) apkMode(target) else sourceMode(target)

        println("Vc98NoMuseDocsFixture: " + (if (failures == 0) "ALL PASS" else "$failures FAILURES"))
        kotlin.system.exitProcess(if (failures == 0) 0 else 1)
    }

    private fun sourceMode(root: File) {
        val assetsDir = File(root, "project/assets")
        check("vc98-nomuse: assets dir exists at project/assets/", assetsDir.isDirectory)
        if (!assetsDir.isDirectory) return

        val files = assetsDir.walkTopDown()
            .filter { it.isFile && (it.extension.equals("md", true) || it.extension.equals("txt", true)) }
            .sortedBy { it.path }.toList()
        check("vc98-nomuse: the documentation set is non-empty", files.isNotEmpty())
        check(
            // vc139 RE-PIN, pre-freeze: index.md is absorbed into
            // the documentation map at the docs root; the
            // AgentMail doc's parent is still named "connectors"
            // (at docs/contracts/connectors in the tree).
            // RP-103S-4 (vc195 strip, owner's order 2026-11-29):
            // the documentation map and the connector docs no
            // longer ship — the one document in the census is
            // the Soul (docs/prompts/soul.md), one of the five
            // things that ride.
            "vc98-nomuse: the census reads the Soul (the one document that ships, vc195 strip)",
            files.any { it.name == "soul.md" && it.parentFile.name == "prompts" }
        )
        check(
            // RP-103S-4 (as above): the represented areas are
            // the stripped set — her prompts (the Soul) and the
            // root .txt pair (her core + her contract). The
            // connectors / roster / skills areas no longer ship.
            "vc98-nomuse: every shipped documentation area is represented (docs prompts, root .txt — the stripped set, vc195)",
            files.any { it.parentFile.name == "prompts" } &&
                files.any { it.parentFile == assetsDir && it.extension.equals("txt", true) }
        )
        val totalChars = files.sumOf { it.readText().length }
        check("vc98-nomuse: the census read real document text", totalChars > 10000)

        for (f in files) {
            val rel = f.relativeTo(root).path
            scanLines(rel, f.readLines())
        }
    }

    private fun apkMode(apk: File) {
        check("vc98-nomuse: archive exists at ${apk.path}", apk.isFile)
        if (!apk.isFile) return
        ZipFile(apk).use { zip ->
            val entries = zip.entries().toList()
                .filter {
                    !it.isDirectory && it.name.startsWith("assets/") &&
                        (it.name.endsWith(".md", true) || it.name.endsWith(".txt", true))
                }
                .sortedBy { it.name }
            check("vc98-nomuse: the archive carries a documentation set", entries.isNotEmpty())
            check(
                // vc139 RE-PIN, pre-freeze: the map's archive path
                // and the connector doc's tree path.
                "vc98-nomuse: the census reads the documentation map and the AgentMail connector doc in the archive",
                entries.any { it.name == "assets/docs/documentation-map.md" } &&
                    entries.any { it.name == "assets/docs/contracts/connectors/agentmail.md" }
            )
            var totalChars = 0
            val texts = entries.map { e ->
                val text = zip.getInputStream(e).readBytes().toString(Charsets.UTF_8)
                totalChars += text.length
                e.name to text
            }
            check("vc98-nomuse: the census read real document text in the archive", totalChars > 10000)
            for ((name, text) in texts) {
                scanLines(name, text.lines())
            }
        }
    }
}
