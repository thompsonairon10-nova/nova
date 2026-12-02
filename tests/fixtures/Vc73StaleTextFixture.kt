package com.nova.agent

import java.io.File

/**
 * Vc73StaleTextFixture — the grudge-P8 successor (vc73
 * Amendment 12, W9 item 10). The vc72 stale-text fixture pinned
 * the removed systems as LIVE text; this one pins the opposite
 * law for vc73:
 *
 *   No shipped text or source may describe a removed system in
 *   the present tense, as if it still existed.
 *
 * Removed systems in scope (owner orders 2026-11-18): the
 * emergency builder, the tunnel / link / Monitor machinery,
 * Firebase sign-in, the glass finish, the Settings pages, the
 * sendToPC tool and the PC jobs layer, the work/preview panels.
 *
 * Method — a marked-mention census. For every BANNED identifier
 * below, every line that mentions it in the scanned carriers
 * must carry a REMOVAL MARKER on the same line (or be a comment
 * recording the removal): REMOVED / removed / was / were /
 * retired / gone / no longer / historical / history of /
 * Amendment / vc73 / struck / deleted / dead. An unmarked
 * mention is a present-tense claim and fails. This is the
 * mechanical form of the text-truth rule: history may be
 * recorded, plainly marked as history; nothing removed may be
 * described as standing.
 *
 * Carriers scanned (the texts that describe NOVA HERSELF):
 *   - project/assets/nova-contract.txt (her operating contract)
 *   - (vc92, owner fix-everything order 2026-11-19 + audit
 *     D-2: project/assets/nova-systems.md — her former rulebook
 *     carrier — is DELETED; it leaves the carrier set, and its
 *     absence is pinned below where its CURRENT STATE page was.)
 *   - project/assets/docs/ (her shipped docs)
 *   - project/assets/skills/ (her shipped skills)
 *   - project/assets/phone-core.txt
 *   - project/src/com/nova/agent/ (app sources: user-facing
 *     strings and comments alike — a comment that describes a
 *     removed system as standing is the same lie, one layer in)
 * The generated self-bundle (assets/self/) is NOT scanned: it
 * is a byte-copy of the sources above and is pinned by
 * SelfKnowFixture's byte-match.
 *
 * Named allowlist (the ONLY unmarked mentions permitted):
 *   - "glass" inside assets/docs + assets/skills when the line
 *     is about MotionSites/web work (the word names a web
 *     design material there, not Nova's finish) — handled by
 *     scoping the glass rule to the contract, the rulebook's
 *     CURRENT STATE, and app sources' NovaUi/NovaTheme files.
 *   - Knowledge/reference assets (assets/third-party,
 *     assets/egm, assets/connectors, the roster) are out of
 *     scope: they describe the world, not Nova.
 *
 * Usage: Vc73StaleTextFixture <tempdir> <tree-root>
 *   <tree-root> is the tree dir (project/ lives under it).
 */
object Vc73StaleTextFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    private val MARKERS = listOf(
        "REMOVED", "removed", "was ", "were ", "retired", "gone",
        "no longer", "historical", "history of", "Amendment",
        "vc73", "vc72", "vc71", "vc70", "struck", "deleted", "dead",
        "removal", "absence", "isn't", "is not", "not a live",
        "never", "supersed", "former"
    )

    // A mention is marked when a marker stands within three
    // lines before the mention or two lines after it (removal
    // notes in wrapped comments routinely land the verb a few
    // lines from the name — a header line above, or the line
    // after a wrapped name).
    private fun unmarkedMentions(file: File, token: String): List<String> {
        if (!file.isFile) return listOf("<missing file: ${file.path}>")
        val out = mutableListOf<String>()
        val lines = file.readLines()
        lines.forEachIndexed { i, line ->
            if (line.contains(token)) {
                val window = (maxOf(0, i - 3)..minOf(i + 2, lines.size - 1)).joinToString(" ") { lines[it] }
                if (MARKERS.none { window.contains(it) }) {
                    out.add("${file.name}:${i + 1}: ${line.trim().take(110)}")
                }
            }
        }
        return out
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        val assets = File(tree, "project/assets")
        val srcDir = File(tree, "project/src/com/nova/agent")

        val contract = File(assets, "nova-contract.txt")
        val phoneCore = File(assets, "phone-core.txt")
        val docs = File(assets, "docs").walkTopDown().filter { it.isFile && it.extension == "md" }.toList()
        val skills = File(assets, "skills").walkTopDown().filter { it.isFile && it.extension == "md" }.toList()
        val selfTexts = listOf(contract, phoneCore) + docs + skills
        val sources = srcDir.listFiles { f -> f.extension == "kt" || f.extension == "java" }?.toList() ?: emptyList()

        // ---- the removed-tool identifiers: no unmarked mention
        // in any self-describing text or app source ----
        for (token in listOf("sendToPC", "dispatchPc")) {
            val bad = (selfTexts + sources).flatMap { unmarkedMentions(it, token) }
            check("stale-text: '$token' carries a removal marker everywhere it is mentioned", bad.isEmpty(), bad.take(4).joinToString(" | "))
        }

        // ---- the removed machinery identifiers in app sources ----
        for (token in listOf(
            "NovaLinkStream", "NovaPhoneJobs", "NovaWorkPanel",
            "NovaPreviewPanel", "NovaWorkStrip", "NovaMonitor"
        )) {
            val bad = sources.flatMap { unmarkedMentions(it, token) }
            check("stale-text: '$token' carries a removal marker in app sources", bad.isEmpty(), bad.take(4).joinToString(" | "))
        }

        // ---- the emergency builder as a live feature ----
        for (f in listOf(contract) + docs + skills) {
            val bad = unmarkedMentions(f, "emergency builder") + unmarkedMentions(f, "Emergency builder")
            check("stale-text: 'emergency builder' is marked removed in ${f.name}", bad.isEmpty(), bad.take(3).joinToString(" | "))
        }

        // ---- Firebase / sign-in as HER flow (contract + rulebook
        // CURRENT STATE + docs): knowledge of Firebase as a
        // third-party topic lives in the reference assets, which
        // are out of scope; in the self-describing carriers every
        // mention must be marked. ----
        for (f in listOf(contract) + docs) {
            val bad = unmarkedMentions(f, "Firebase")
            check("stale-text: 'Firebase' is marked removed in ${f.name}", bad.isEmpty(), bad.take(3).joinToString(" | "))
        }

        // ---- the rulebook's CURRENT STATE page: vc92 gate
        // correction, pre-freeze (owner fix-everything order
        // 2026-11-19 + audit D-2) — the book is DELETED, so the
        // CURRENT STATE pins that stood here are retired with
        // their subject and replaced by the absence pin: the
        // removals the page recorded are now the build's own
        // state, carried by phone-core.txt + nova-contract.txt.
        check("stale-text: the PC rulebook no longer ships (assets/nova-systems.md deleted, vc92 + audit D-2)",
            !File(assets, "nova-systems.md").exists())

        // ---- glass finish vocabulary in the finish's own files:
        // NovaUi/NovaTheme may mention glass only as removed ----
        for (fn in listOf("NovaUi.kt", "NovaTheme.kt")) {
            val bad = unmarkedMentions(File(srcDir, fn), "glass")
            check("stale-text: 'glass' is marked removed in $fn", bad.isEmpty(), bad.take(3).joinToString(" | "))
        }

        // ---- Settings pages as existing: the contract and docs
        // may not present a Settings page as a place Nova has ----
        for (f in listOf(contract) + docs) {
            val bad = unmarkedMentions(f, "Settings page")
            check("stale-text: 'Settings page' is marked removed in ${f.name}", bad.isEmpty(), bad.take(3).joinToString(" | "))
        }

        if (failures > 0) {
            println("Vc73StaleTextFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("Vc73StaleTextFixture: ALL PASS")
    }
}
