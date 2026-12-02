package com.nova.agent

import java.io.File
import java.nio.charset.CodingErrorAction

/**
 * Vc118CreatorFixture — host proof for vc118-A Track D
 * (creator credit + de-owner + name capture, source side;
 * owner order 2026-11-20, STEERING.md part 3 + Ruling R1,
 * design Track C §§1–6, 9).
 *
 * The name scan is TWO-DIRECTIONAL by design: it fails on a
 * user-presumption "Airon" anywhere it does not belong AND
 * on a missing creator credit where the credit is designed
 * to stand, so a future sweep cannot "fix" de-ownering by
 * deleting the credit, nor ship the credit by re-presuming
 * the user.
 *
 *  F-C1 — contract census: assets/nova-contract.txt carries
 *    zero "Airon" (either apostrophe form rides inside the
 *    name, so a substring count covers both), zero \bhis\b,
 *    zero \bhim\b; positive controls (NEEDS-OWNER,
 *    HANDED-OFF, "the owner's tap") prove the pass changed
 *    subjects, not rules.
 *  F-C2 — named-region census: user-referring \bhis\b /
 *    \bhim\b / \bhe\b == 0 over the named operative regions
 *    (phone-core.txt whole file, NovaPersona.PERSONA_TEXT,
 *    NovaLocalPersonality.TEXT, assets/docs/
 *    local-personality.md whole file, NovaFallback
 *    .LOCAL_SCOPE, and the NovaContext prompt sentence by
 *    source pin). Positive controls: "THE PRECEDENCE LAW",
 *    the ten laws, "romantic warmth" survive. No whole-tree
 *    pronoun ban — comments and third-party text are out of
 *    scope by design.
 *  F-C3 — "to fill" strings: NovaAccessibilityService.java
 *    + NovaBridge.java carry zero "Airon" (comments
 *    included); the three result strings read "yours to
 *    fill" and keep their HUMAN-RESERVED: / BLOCKED:
 *    prefixes.
 *  F-C4 — the seat law (whole shipped tree, .orig
 *    excluded): "Airon" occurs ONLY inside the exact credit
 *    string "Airon D Thompson" and ONLY at the designed
 *    seats (NovaSkills.CREATOR_CREDIT, assets/docs/
 *    legal.md, assets/docs/help-and-support.md, assets/docs/
 *    index.md, the Her-page line in NovaScreens.kt); a bare
 *    "Airon" or "Airon Thompson" anywhere fails, naming the
 *    file. "desktop-tsl2l30" == 0 in src/ + assets/docs/.
 *  F-C8 — credit surfaces (positive direction): legal.md's
 *    Creator section, help-and-support.md's credit line,
 *    index.md's preamble credit, the Her-page muted line,
 *    NovaSkills.CREATOR_CREDIT's value — and the contract
 *    does NOT contain the credit (the S-5 non-placement is
 *    pinned, not left to taste).
 *  F-C9 — clean-census guards: the owner's email == 0 hits
 *    and "Watson" == 0 hits over the shipped tree (both
 *    already true before vc118; this makes them stay true).
 *
 * Usage: Vc118CreatorFixture <tempdir> <treeRoot>
 */
object Vc118CreatorFixture {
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

    private fun countOccurrences(text: String, needle: String): Int {
        if (needle.isEmpty()) return 0
        var n = 0
        var i = text.indexOf(needle)
        while (i >= 0) {
            n++
            i = text.indexOf(needle, i + needle.length)
        }
        return n
    }

    private fun wordCount(text: String, word: String): Int =
        Regex("""\b""" + Regex.escape(word) + """\b""", RegexOption.IGNORE_CASE)
            .findAll(text).count()

    /** Read a file as UTF-8 text, or null when it is not
     *  decodable text (binary payloads carry no readable
     *  shipped text and are out of the scan's scope). */
    private fun readTextOrNull(f: File): String? {
        return try {
            val decoder = Charsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
            decoder.decode(java.nio.ByteBuffer.wrap(f.readBytes())).toString()
        } catch (e: Exception) {
            null
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args.getOrElse(1) { args.getOrElse(0) { "." } })
        val project = File(root, "project")
        val srcDir = File(project, "src")
        val assetsDir = File(project, "assets")
        check("vc118 creator: tree present", srcDir.isDirectory && assetsDir.isDirectory)
        if (!srcDir.isDirectory || !assetsDir.isDirectory) {
            println("VC118-CREATOR: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        fun srcFile(name: String) = File(srcDir, "com/nova/agent/$name")
        fun assetFile(name: String) = File(assetsDir, name)

        // ---------- F-C1: contract census ----------
        val contract = assetFile("nova-contract.txt").readText()
        check(
            "F-C1 contract: Airon == 0 (both apostrophe forms ride inside the name)",
            countOccurrences(contract, "Airon") == 0
        )
        check(
            "F-C1 contract: \\bhis\\b == 0 and \\bhim\\b == 0",
            wordCount(contract, "his") == 0 && wordCount(contract, "him") == 0
        )
        check(
            "F-C1 contract: positive controls survive (NEEDS-OWNER / HANDED-OFF / the owner's tap)",
            contract.contains("NEEDS-OWNER") && contract.contains("HANDED-OFF") &&
                contract.contains("the owner's tap")
        )

        // ---------- F-C2: named-region census ----------
        val phoneCore = assetFile("phone-core.txt").readText()
        check(
            "F-C2 phone-core: user-referring his/him/he == 0 over the whole file",
            wordCount(phoneCore, "his") == 0 && wordCount(phoneCore, "him") == 0 &&
                wordCount(phoneCore, "he") == 0
        )
        check(
            "F-C2 phone-core: positive controls survive (THE PRECEDENCE LAW, the ten laws, romantic warmth, the vc118 amendment line)",
            phoneCore.contains("THE PRECEDENCE LAW") && phoneCore.contains("1. QUALITY") &&
                phoneCore.contains("10. AGENT AUTONOMY") && phoneCore.contains("romantic warmth") &&
                phoneCore.contains("VC118 AMENDMENT (owner order, 2026-11-20)")
        )
        val persona = NovaPersona.PERSONA_TEXT
        check(
            "F-C2 PERSONA_TEXT: user-referring his/him/he == 0",
            wordCount(persona, "his") == 0 && wordCount(persona, "him") == 0 &&
                wordCount(persona, "he") == 0
        )
        check(
            "F-C2 PERSONA_TEXT: blend controls survive (HER ONE VOICE, romantic warmth)",
            persona.contains("HER ONE VOICE") && persona.contains("romantic warmth")
        )
        // vc212 (RP-212-9): the NovaLocalPersonality.TEXT leg retires
        // with the local brain — the text no longer ships, so the
        // de-owner gate over it is moot; the gate's legs over the
        // standing texts (PERSONA_TEXT, NovaContext) stand around it.
        // vc139 RE-PIN, pre-freeze: tree branch (prompts/).
        // RP-103S-12 (vc195 strip, owner's order 2026-11-29):
        // the local-personality.md asset no longer ships —
        // the mirror leg retires with it. The shipped form is
        // the NovaLocalPersonality.TEXT constant itself,
        // pinned directly by the leg above; the absence is
        // pinned here so the asset cannot silently return.
        check(
            "F-C2 local-personality.md: the asset no longer ships (RP-103S — TEXT is the shipped form, pinned above)",
            !assetFile("docs/prompts/local-personality.md").exists()
        )
        // vc212 (RP-212-9): the LOCAL_SCOPE leg retires with the
        // local brain — the scope text no longer ships.
        val contextSrc = srcFile("NovaContext.kt").readText()
        check(
            "F-C2 NovaContext prompt sentence: owner form stands, his form is gone (source pin)",
            contextSrc.contains("You know who the owner is and what they are building") &&
                !contextSrc.contains("You know who he is and what he is building")
        )

        // ---------- F-C3: "to fill" strings ----------
        val accSrc = srcFile("NovaAccessibilityService.java").readText()
        val bridgeSrc = srcFile("NovaBridge.java").readText()
        check(
            "F-C3: Airon == 0 in NovaAccessibilityService.java + NovaBridge.java (comments included)",
            countOccurrences(accSrc, "Airon") == 0 && countOccurrences(bridgeSrc, "Airon") == 0
        )
        check(
            "F-C3: the three result strings read yours to fill, prefixes kept",
            countOccurrences(accSrc, "yours to fill") == 2 &&
                countOccurrences(bridgeSrc, "the field stays yours to fill") == 1 &&
                accSrc.contains("HUMAN-RESERVED:") && bridgeSrc.contains("BLOCKED:")
        )

        // ---------- F-C4 + F-C9: whole shipped tree walk (.orig excluded) ----------
        val credit = "Airon D Thompson"
        // vc139 RE-PIN, pre-freeze (the documents tree): the
        // doc seats stand at their tree paths — legal.md at
        // security/, help-and-support.md at product/, the
        // index seat is the documentation map (which absorbed
        // index.md's preamble, credit sentence included) — and
        // ONE seat is added by design: agents.md, her shipped
        // agents file, carries the exact credit string in its
        // identity passage ("Created by Airon D Thompson"),
        // the same designed standing as the map's preamble.
        // RIDER-1 RE-PIN (owner rider 2026-11-21 17:27 EST,
        // unified-loop build): NovaScreens.kt leaves the
        // seat set — its only Airon occurrence was the
        // her-page muted credit line, DELETED with her page
        // (the named consequence in the loop lane's fence:
        // the credit line's page seat dies with the page;
        // the credit stands at the remaining seats below,
        // each pinned in F-C8).
        // BUILD 65 FREEZE RE-PIN Q5 (2026-11-23; gate-expectation fence, parent sign-off of record in
        // FREEZE-REPORT.md): THREE seats are added by §1's chartered landings — NovaDocRewrite.kt
        // (AUTHORITY_CORE: the creator line + the lawmaker sentence), assets/docs/product/updates.md
        // (the build-65 entry naming the lawmaker plainly) and assets/docs/governing/master-law-book.md
        // (the owner's own Master Law Book 1.0 with his lawmaker amendment of 2026-11-23 16:47 EST).
        // The bare-Airon count is taken on whitespace-normalized text (the documentation map wraps the
        // name across a line) and recognizes BOTH designed forms of the full creator name: the credit
        // string "Airon D Thompson" and the law book's own creator-line form "Airon D. Thompson" (the
        // owner's verbatim text, standing in the book and in NovaDocRewrite's AUTHORITY_CORE). The
        // seat law's intent stands entire: no bare "Airon" and no "Airon Thompson" anywhere.
        // CABINET BUILD RE-PIN (2026-11-24; gate-expectation
        // fence — the owner's order of record is the Cabinet
        // charter itself, spec item 8, with his same-day word
        // "add my name on everything"): THREE seats are added
        // by the cabinet's chartered landings — NovaCabinetHome.kt
        // and NovaLawsRegistry.kt (the creator stamp the whole
        // cabinet stands under: "Airon D Thompson. Aka harlem",
        // carried on every node and every law) and
        // assets/docs/architecture/memory-and-documents.md (the
        // cabinet section naming the creator stamp). The seat
        // law's intent stands entire: no bare "Airon" and no
        // "Airon Thompson" anywhere outside the designed seats.
        // SO-94-2 (parent sign-off, vc186 freeze, 2026-11-28):
        // RE-PIN — build 94 items 19/20 (the owner's own
        // grammar: "email Airon", "tell Airon") put bare
        // "Airon" — the support addressee, never the credit
        // string — into three files the seat law did not
        // list: NovaSupportMail.kt, NovaChatDoors.kt,
        // NovaSettingsMore.kt. Those three join the seats as
        // the named supportSeats set: inside them, "Airon"
        // as the support addressee is designed text, exempt
        // from the credit-string-only rule. The seat law's
        // intent stands entire everywhere else.
        val supportSeats = setOf(
            "src/com/nova/agent/NovaChatDoors.kt",
            "src/com/nova/agent/NovaSettingsMore.kt",
            "src/com/nova/agent/NovaSupportMail.kt",
            // SO-94-2 EXTENSION (parent, at the bake, 2026-11-28):
            // the same chartered Help wording stands in the two
            // designed doc seats that document the support road —
            // help-and-support.md (the Help page's own doc) and
            // updates.md (the build-94 entry). Every bare "Airon"
            // in both files is the support addressee of items
            // 19/20 ("Send carries it to Airon by email"); the
            // exemption is the same one, on the same authority.
            // RP-103S-13 (vc195 strip, owner's order 2026-11-29):
            // both doc seats (help-and-support.md, updates.md)
            // are REMOVED with the documents themselves —
            // neither file ships, so neither can stand at a seat.
        )
        // RP-99-A (parent sign-off, vc191 freeze, 2026-11-29),
        // part (1) STANDS: assets/docs/prompts/soul.md is a
        // seat — his own Soul stands there verbatim, carrying
        // his "Airon D. Thompson" credit line.
        // RP-100-4 (owner's order, build 100 freeze,
        // 2026-11-29): part (2) is REMOVED with the law book
        // itself — the book document is deleted and
        // NovaDocRewrite's LAW_BOOK_BASELINE is gone, so the
        // two owner-verbatim dispositions ("Airon Thompson
        // aka Harlem", "Airon money") have no carrier left;
        // the seat set below loses the book document too.
        // RP-100-7 (same order): NovaDocRewrite.kt also
        // leaves the seat set — its only "Airon" text was
        // the baseline's verbatim forms; with the baseline
        // gone the file carries none, so it cannot stand
        // at a seat.
        // RP-103S-13 (vc195 strip, owner's order 2026-11-29):
        // the six document seats (legal.md, help-and-support.md,
        // updates.md, documentation-map.md, agents.md,
        // memory-and-documents.md) are REMOVED with the
        // documents library itself — none of those files ships.
        // The seats that stand: the three source seats, the
        // support seats, and the Soul (RP-99-A part (1) stands
        // entire — the Soul is one of the five things that ride).
        val seats = setOf(
            "src/com/nova/agent/NovaSkills.kt",
            "src/com/nova/agent/NovaCabinetHome.kt",
            "src/com/nova/agent/NovaLawsRegistry.kt",
            "assets/docs/prompts/soul.md",
            // VC210 §A (RP-210-8): the owner's Master Record
            // is a designed seat for his name — his own Core
            // Boot document carries "Owner & Creator: Airon
            // D. Thompson (Harlem)" in his own words, in the
            // credit form this census already allows.
            "assets/docs/master-record.md"
        ) + supportSeats
        val creditForms = listOf(credit, "Airon D. Thompson")
        var aironFiles = mutableSetOf<String>()
        var bareAiron = mutableListOf<String>()
        var emailHits = 0
        var watsonHits = 0
        var desktopInScope = 0
        for (base in listOf(srcDir, assetsDir)) {
            base.walkTopDown().filter { it.isFile && !it.name.endsWith(".orig") }.forEach { f ->
                val text = readTextOrNull(f) ?: return@forEach
                val rel = f.relativeTo(project).path.replace(File.separatorChar, '/')
                val rawFlat = text.replace(Regex("\\s+"), " ")
                var flat = rawFlat
                val aironCount = countOccurrences(flat, "Airon")
                if (countOccurrences(rawFlat, "Airon") > 0) {
                    aironFiles.add(rel)
                    val creditCount = creditForms.sumOf { countOccurrences(flat, it) }
                    if (aironCount != creditCount && rel !in supportSeats) {
                        bareAiron.add("$rel (Airon x$aironCount, credit-string x$creditCount)")
                    }
                }
                // SO-94-3 (parent sign-off, vc186 freeze, 2026-11-28):
                // the owner's email is exempt inside its one designed
                // seat, NovaSupportMail.kt — asserted exactly once at
                // the F-C9 legs below.
                if (rel != "src/com/nova/agent/NovaSupportMail.kt") {
                    emailHits += countOccurrences(text, "thompsonairon10@gmail.com")
                }
                watsonHits += countOccurrences(text, "Watson")
                if (base == srcDir || rel.startsWith("assets/docs/")) {
                    desktopInScope += countOccurrences(text, "desktop-tsl2l30")
                }
            }
        }
        check(
            "F-C4 seat law: every Airon occurrence is inside the exact credit string (no bare Airon / Airon Thompson)",
            bareAiron.isEmpty()
        )
        if (bareAiron.isNotEmpty()) println("INFO F-C4 bare-Airon files: $bareAiron")
        check(
            "F-C4 seat law: Airon occurs only at the designed seats $seats (found: $aironFiles)",
            aironFiles == seats
        )
        check(
            "F-C4: desktop-tsl2l30 == 0 in src/ + assets/docs/",
            desktopInScope == 0
        )
        check(
            "F-C9 clean census: the owner's email == 0 hits over the shipped tree outside its one designed seat",
            emailHits == 0
        )
        // SO-94-3 (parent sign-off, vc186 freeze, 2026-11-28):
        // build 94 item 19 requires the Help & support mail to go
        // TO the owner's address; it stands exactly once in the
        // tree, as NovaSupportMail.SUPPORT_ADDRESS — the support
        // road's destination, by the owner's order of 2026-11-28.
        val supportMailText = File(srcDir, "com/nova/agent/NovaSupportMail.kt").readText()
        check(
            "F-C9: the owner's email stands ONLY as NovaSupportMail.SUPPORT_ADDRESS (the support road's destination, owner order 2026-11-28)",
            countOccurrences(supportMailText, "thompsonairon10@gmail.com") == 1 &&
                supportMailText.contains("SUPPORT_ADDRESS")
        )
        check(
            "F-C9 clean census: Watson == 0 hits over the shipped tree",
            watsonHits == 0
        )

        // ---------- F-C8: credit surfaces, positive direction ----------
        // vc139 RE-PIN, pre-freeze: tree branches (security/ + product/).
        // RP-103S-14 (vc195 strip, owner's order 2026-11-29):
        // the three F-C8 doc legs (legal.md's Creator section,
        // help-and-support.md's Support credit line, the
        // documentation map's preamble) RETIRE with their
        // subjects — none of the three documents ships. The
        // credit stands at its surviving seats (the Soul,
        // NovaSkills.CREATOR_CREDIT — pinned by the
        // neighbouring legs and the F-C4 census); the absence
        // is pinned so the documents cannot silently return.
        check(
            "F-C8 shipped docs (RP-103S: legal.md, help-and-support.md, documentation-map.md no longer ship)",
            !assetFile("docs/security/legal.md").exists() &&
                !assetFile("docs/product/help-and-support.md").exists() &&
                !assetFile("docs/documentation-map.md").exists()
        )
        val screensSrc = srcFile("NovaScreens.kt").readText()
        check(
            // RIDER-1 RE-PIN (owner rider 2026-11-21
            // 17:27 EST, unified-loop build): the Her-page
            // muted credit line is DELETED with her page —
            // the pin inverts to its absence; the credit
            // stands at its remaining designed seats
            // (legal.md, help-and-support.md, the map's
            // preamble, agents.md, NovaSkills.CREATOR_CREDIT
            // — pinned by the neighbouring legs).
            "F-C8 NovaScreens.kt (rider-1 removal form): the Her-page muted credit line is GONE with her page",
            !screensSrc.contains("mutedText(act, idCard, \"Created by Airon D Thompson\")")
        )
        check(
            "F-C8 NovaSkills.CREATOR_CREDIT is the credit string of record",
            NovaSkills.CREATOR_CREDIT == credit && NovaSkills.AUTHORED_AUTHOR == "Nova"
        )
        check(
            "F-C8 S-5 non-placement: the contract does NOT contain the credit",
            !contract.contains(credit)
        )

        println("VC118-CREATOR: $passes PASS, $failures FAILURES")
        if (failures > 0) {
            println("VC118-CREATOR: FAILURES PRESENT")
            kotlin.system.exitProcess(1)
        }
        println("VC118-CREATOR: ALL PASS")
    }
}
