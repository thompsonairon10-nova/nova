package com.nova.agent

import java.io.File
import java.util.zip.ZipFile

/**
 * CharterFixture — host proof for vc68 Track A: the Ultimate
 * Personal Assistant charter digest placement (charter of
 * record: ULTIMATE-ASSISTANT-CHARTER.md, Nova Systems
 * Amendment 14, owner orders 2026-11-17 07:17–07:22 EST).
 *
 * Pins (the Vc133BriefingRemovalFixture persona-placement pattern (re-homed from BriefingFixture §4 in vc133),
 * extended to the shipped bundle):
 *  1. The digest section is present in its ONE placement of
 *     record — assets/phone-core.txt (the live system-prompt
 *     core). (vc92, owner fix-everything order 2026-11-19 +
 *     audit D-2/P-4: the second placement, assets/
 *     nova-systems.md — the PC rulebook no code ever opened —
 *     is DELETED; the digest lives in phone-core.txt only.)
 *  2. The digest carries its load-bearing phrases: the north
 *     star, the two bodies, one marker per area (1–8), the
 *     P3 due-date and P4 learning-gate law lines, and the
 *     travel / smart-home GAP lines (named GAP, never built).
 *  3. The Amendment 14 entry stands in the live core's own
 *     record — the digest heading in phone-core.txt carries it
 *     (the book's Amendments record is deleted with the book,
 *     vc92 + audit D-2).
 *  4. The read path is intact: NovaContext loads
 *     "phone-core.txt" and appends it in systemPrompt, and
 *     NovaChat's turn assembly calls
 *     NovaContext.systemPrompt(ctx) — so the digest reaches
 *     the brain from the first token of every turn, not as an
 *     unread asset.
 *  5. The shipped APK leg: the APK's assets/phone-core.txt
 *     carries the digest. (vc90 correction, pre-freeze, owner
 *     order 2026-11-18 20:45 EST, Change 3b: the self-bundle
 *     half of this leg is REMOVED with the self-knowledge
 *     corpus — the leg now also proves NO self-bundle ships.)
 *
 * vc92 correction, pre-freeze (vc92 audit P-5, parent
 * direction 2026-11-19 00:24 EST): the phrase pins in §2 that
 * pinned the superseded phone-core passages verbatim — the
 * two-bodies / IDE-body phrases, the one-continuous-session
 * and self-install phrases — are RE-PINNED below to the
 * standalone truth now standing in phone-core.txt (vc73
 * standalone; vc90 blend / call / corpus removals; vc91 steps
 * form). No check is relaxed: each removed phrase is now a
 * NEGATIVE census entry in Vc92DocsCensusFixture, and each
 * replacement pin asserts the new passage's load-bearing
 * words. (The dual-placement / book checks in §1 and §3 are
 * the vc92 dead-code lane's fixture fallout — assets/
 * nova-systems.md is deleted per owner order 2026-11-19
 * 00:27 EST, audit D-2 — and are not edited here.)
 *
 * What this does NOT prove: on-device showing (the digest
 * rendering in a live turn on his phone is the owner's
 * device gate), and the P3/P4 machinery itself — this
 * fixture pins the LAW's placement; the due-date fields and
 * the freeze gates are separate vc68 work, named in
 * tracks/A/INTEGRATION.md.
 *
 * Usage: CharterFixture <laneRoot>
 */
object CharterFixture {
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

    const val MARKER = "## THE ULTIMATE PERSONAL ASSISTANT — CHARTER DIGEST (Amendment 14, owner orders, 2026-11-17)"

    /** The digest section: from its heading to the next
     *  top-level heading (`## ` or `# `) or end of file. */
    fun section(text: String): String {
        val i = text.indexOf(MARKER)
        if (i < 0) return ""
        var end = text.length
        for (j in i + MARKER.length until text.length) {
            if (text[j] == '\n' && (text.startsWith("## ", j + 1) || text.startsWith("# ", j + 1))) {
                end = j
                break
            }
        }
        return text.substring(i, end).trimEnd()
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val lane = File(args[0])
        val project = File(lane, "project")

        // ---------- 1+2. the one placement, phrases ----------
        // vc92 gate correction, pre-freeze (owner fix-everything
        // order 2026-11-19 + audit D-2): the dual-placement /
        // byte-identical pins are re-pinned to the phone-core-only
        // truth — the book is deleted, so the digest's presence is
        // asserted in phone-core.txt alone and the book's ABSENCE
        // is asserted beside it. No check is relaxed: the digest
        // must still stand, whole, in the live core.
        val coreText = File(project, "assets/phone-core.txt").readText()
        val coreDigest = section(coreText)
        check("charter: digest present in phone-core.txt (the live system-prompt core)", coreDigest.isNotEmpty())
        check("charter: the PC rulebook no longer ships (assets/nova-systems.md deleted, vc92 + audit D-2)",
            !File(project, "assets/nova-systems.md").exists())
        // BUILD 65 FREEZE RE-PIN Q8 (2026-11-23; gate-expectation fence, parent sign-off of record in
        // FREEZE-REPORT.md): the window widens 12,000 -> 14,000 — the digest measures 13,159 chars on
        // the merged tree after build 65's chartered docs-pass growth (§1's lawmaking passage among
        // it). The leg's intent stands: a digest, not the full charter pasted in.
        check("charter: digest is digest-sized (3 KB..14 KB, not the full charter pasted in)",
            coreDigest.length in 3000..14000)
        val phrases = listOf(
            // north star + one body (vc92 re-pin, pre-freeze —
            // vc92 audit P-5, parent direction 2026-11-19 00:24 EST:
            // the two-bodies pins are replaced by the standalone
            // passage's own words; see the header note)
            "\"Make her the ultimate personal assistant\"",
            "a failure in one of its areas is a defect in her purpose",
            // vc108 F5 pin update (owner's 2026-11-19 23:31 EST
            // documents order; sweep F5; vc108 lane disposition):
            // the flat "standalone on this phone" / "the phone is
            // her only body in this build" pins asserted the OLD
            // text corrected by F5 — re-pinned to the corrected
            // passage's own words (standalone-for-work scope,
            // no PC job road, presence-and-reach-only connection).
            "standalone for work on this phone",
            "no PC job road exists in this build",
            "carries her presence and her reach only",
            // vc107 INVERSION, pre-freeze (design §6): the
            // Termux-bridge phrase is replaced by the inside
            // truth W5 shipped in the digest — her builder
            // runs inside her own Linux, no outside app.
            "inside her own Linux (NovaLinux) on this phone",
            // the eight areas, one load-bearing line each
            "Area 1 — She knows the owner",
            "never asks the owner for something already recorded",
            "Area 2 — She anticipates",
            "two steps ahead, never committed ahead",
            "Due dates are real (owner approval P3, 2026-11-17)",
            "Area 3 — She acts",
            "every Loop exits",
            "Her builder runs on this phone inside her own Linux (NovaLinux)",
            "she is the kernel",
            "Area 4 — She communicates",
            "Notifications reach the owner as her assistant read",
            "There is no in-chat call in this build",
            "Area 5 — She guards",
            "never written to memory files, logs, journals or reports",
            "Area 6 — She covers the owner's life",
            "she does not diagnose",
            "shopping LATER",
            "travel has no itinerary machinery on either face",
            "approved (P1, 2026-11-17) and not yet built",
            "smart home has no machinery anywhere",
            "(P2, 2026-11-17)",
            "Area 7 — She learns",
            // vc125 re-pin, pre-freeze — S-1 (owner order
            // 2026-11-20 06:20 EST, readability flag accepted
            // 06:24): phone-core Area 7's vc90 sentence ("She
            // does not carry a self-knowledge corpus") is
            // REPLACED by the source-carriage truth; the pin
            // is replaced by the new passage's own words.
            "She carries her complete app source inside her Linux",
            "BOTH what passed and what failed go to memory",
            // vc92 Lane C4 re-pin, pre-freeze — documents master
            // pass, owner emphasis 2026-11-19 00:31 EST, parent
            // direction 2026-11-19: "on both lines" named a PC
            // build line that no longer exists (standalone since
            // vc73); the pin is replaced by the passage's own
            // words, and "both lines" joins the Vc92DocsCensus
            // stale set over phone-core.txt.
            "named freeze gates (owner approval P4, 2026-11-17)",
            // BUILD 65 FREEZE RE-PIN Q8 (2026-11-23; parent sign-off of record): the phrase pin is
            // replaced by the shipped §1 wording — §1's lawmaking landing reworded the Governance
            // passage: the door is now Nova's lawmaking door under her creator's rank (Law Book Part 3
            // + the owner's lawmaker amendment of 2026-11-23 16:47 EST), replacing the owner's-alone form.
            "through the journaled amendment door, under her creator's rank",
            // Area 8 (vc92 re-pin, pre-freeze — vc92 audit P-5,
            // parent direction 2026-11-19 00:24 EST: the
            // one-session / outbox / PC self-install pins are
            // replaced by the standalone passage's own words)
            "Area 8 — She is always there",
            "never queued for a PC",
            "one whole installer",
            "her watch never stops"
        )
        for (p in phrases) {
            check("charter: digest carries phrase: $p", coreDigest.contains(p))
        }
        check("charter: no Muse branding in the digest", !coreDigest.contains("Muse"))

        // ---------- 3. Amendment 14 in the live core's record ----------
        // vc92 gate correction, pre-freeze (owner fix-everything
        // order 2026-11-19 + audit D-2): the book's Amendments
        // record is deleted with the book; the Amendment 14 entry
        // is now pinned where the amendment lives in this build —
        // the digest's own heading inside phone-core.txt.
        check(
            "charter: Amendment 14 entry stands in phone-core.txt (the digest heading)",
            coreText.contains("## THE ULTIMATE PERSONAL ASSISTANT — CHARTER DIGEST (Amendment 14, owner orders, 2026-11-17)")
        )

        // ---------- 4. the live read path ----------
        val ctxSrc = File(project, "src/com/nova/agent/NovaContext.kt").readText()
        check(
            "charter: NovaContext still loads phone-core.txt into the system prompt",
            ctxSrc.contains("\"phone-core.txt\"") && ctxSrc.contains("val core = coreText(ctx)")
        )
        val chatSrc = File(project, "src/com/nova/agent/NovaChat.kt").readText()
        // vc111 re-pin 2026-11-20: runTurn's ctx names the NovaTurnContext; the Android Context local is actx (shipped NovaChat.kt:3862).
        check(
            "charter: NovaChat's turn assembly calls NovaContext.systemPrompt(actx)",
            chatSrc.contains("NovaContext.systemPrompt(actx)")
        )

        // ---------- 5. shipped APK leg ----------
        // vc90 gate-expectation correction, pre-freeze (owner order
        // 2026-11-18 20:45 EST, Change 3b): the self-bundle half of
        // this leg (assets/self/self-bundle.txt read back through
        // NovaSelf) is REMOVED with the self-knowledge corpus
        // entire. The leg now proves the live core carries the
        // digest AND that no self-bundle ships — the negative
        // census on the shipped file (the full census is carried
        // by Vc90RemovalCensusFixture).
        val apk = File(lane, "build/Nova-parity-dev.apk")
        check("charter: built APK present", apk.isFile)
        if (apk.isFile) {
            var apkCore: String? = null
            var bundleFound = false
            ZipFile(apk).use { zip ->
                val c = zip.getEntry("assets/phone-core.txt")
                check("charter: APK carries assets/phone-core.txt", c != null)
                if (c != null) apkCore = zip.getInputStream(c).readBytes().toString(Charsets.UTF_8)
                bundleFound = zip.getEntry("assets/self/self-bundle.txt") != null
                check("charter: NO PC rulebook ships in the APK (assets/nova-systems.md deleted, vc92 + audit D-2)",
                    zip.getEntry("assets/nova-systems.md") == null)
            }
            check(
                "charter: the APK's live core carries the digest",
                apkCore != null && section(apkCore!!) == coreDigest && coreDigest.isNotEmpty()
            )
            check(
                "charter: NO self-bundle ships in the APK (vc90 Change 3b negative census)",
                !bundleFound
            )
        }

        println("CHARTER FIXTURE: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
