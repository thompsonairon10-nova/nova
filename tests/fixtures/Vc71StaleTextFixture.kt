package com.nova.agent

import java.io.File

/**
 * Vc71StaleTextFixture — the vc71 successor of the vc70 fixture
 * (vc69 Track T3, Goldfish F-5): the texts shipped inside the app
 * must not contradict the product they ship inside. The vc71 roll
 * moves the current stamps to 15.3.4 / vc71 and bans the vc70
 * contract stamp as a current-state claim.
 *
 * Scans the SHIPPED ASSETS (project/assets) for present-tense
 * current-state claims that vc69 knows are false:
 *  - the banned stale strings: "no shell or terminal" (the build
 *    ships a terminal panel, an SSH client and a sandbox shell),
 *    "exactly ONE tool" (sendToPC is the main work tool, not the
 *    only one), "v13.4.5" / "vc43" (the old CURRENT STATE page's
 *    phone base), "14.0.0" as the nova-contract stamp, and the
 *    whitespace-normalised claim "MotionSites Web Builder in-app
 *    pack is REMOVED" (the surface was removed; the skill assets
 *    ship as knowledge);
 *  - nova-contract.txt must carry the CURRENT stamp
 *    (15.3.4 · 2026-11-17);
 *  - the nova-systems.md CURRENT STATE page must be the vc71 page
 *    (dated 2026-11-17, naming v15.3.4 / vc71 before Layer 0);
 *  - the emergency-builder proof sample must not wear the v13.4
 *    label.
 *
 * ALLOWLIST (documented, deliberate — historical text that is
 * honestly dated history is NOT stale and is never scanned for
 * the banned strings):
 *  - assets/index.html as a whole: the carried page is the frozen
 *    v14.0.0 migration-fallback page, byte-identical by build
 *    gate; its changelog entries and its embedded legacy contract
 *    copy are that frozen page's record. ONLY the one MotionSites
 *    comment this track fixed is asserted on it (check set 4).
 *  - everything under assets/self/: the bundle is GENERATED at
 *    build time from the live sources (gates/gen_self_bundle.py);
 *    the copy in the tree is a build artefact, regenerated before
 *    any fixture that reads the APK runs.
 *  - assets/emergency-build/toolchain-manifest.json: its
 *    "Verified 2026-11-15" line is a dated verification record of
 *    the pins, not a current-state claim.
 *  - assets/connectors/contacts.md: its v13.1 mention is an
 *    owner-reported defect note dated to that build.
 * A file earns an allowlist entry only by being named here; new
 * stale present-tense text anywhere else fails this fixture.
 *
 * Usage: Vc71StaleTextFixture <tree-root>
 *   <tree-root> is the vc71 tree root (project/ under it).
 * Standalone: this fixture uses only the Kotlin stdlib + java.io,
 * so it compiles and runs without the production classes.
 */
object Vc71StaleTextFixture {
    private var passes = 0
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun norm(s: String): String = s.replace(Regex("\\s+"), " ")

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[0])
        val assets = File(tree, "project/assets")
        check("assets dir present", assets.isDirectory)
        if (!assets.isDirectory) {
            println("VC71 STALE TEXT FIXTURE: cannot continue without assets")
            kotlin.system.exitProcess(1)
        }

        val banned = listOf(
            "no shell or terminal",
            "exactly ONE tool",
            "v13.4.5",
            "vc43",
            "in-app pack is REMOVED",
            "15.3.2 · 2026-11-17",
            "15.3.3 · 2026-11-17"
        )

        // ---------- 1. the contract's new stamp ----------
        val contractFile = File(assets, "nova-contract.txt")
        val contract = if (contractFile.isFile) contractFile.readText(Charsets.UTF_8) else ""
        check("contract present", contract.isNotEmpty())
        check(
            "contract stamped 15.3.4 · 2026-11-17",
            contract.contains("CORE — Nova phone rules — 15.3.4 · 2026-11-17")
        )
        check("contract no longer stamped 14.0.0", !contract.contains("14.0.0"))
        check(
            "contract names its real tools (download_file + consult_self ride beside sendToPC)",
            contract.contains("sendToPC") && contract.contains("download_file") &&
                contract.contains("consult_self")
        )
        check(
            "contract names the shipped terminal surfaces (panel + SSH)",
            contract.contains("terminal panel") && contract.contains("SSH client")
        )
        check(
            "contract states the emergency builder DOWN",
            contract.contains("emergency builder is DOWN in this build")
        )

        // ---------- 2. the CURRENT STATE page: vc92 gate correction,
        // pre-freeze (owner fix-everything order 2026-11-19 + audit
        // D-2) — the book is DELETED, so this section's page pins
        // are retired with their subject and replaced by the
        // absence pin. (This fixture is compiled but not run in
        // the battery; the correction keeps it honest if it runs.)
        check("CURRENT STATE page's book no longer ships (assets/nova-systems.md deleted, vc92 + audit D-2)",
            !File(assets, "nova-systems.md").exists())

        // ---------- 3. the proof sample's label ----------
        val sample = File(
            assets,
            "emergency-build/sample/src/com/nova/emergency/proof/MainActivity.java"
        )
        val sampleText = if (sample.isFile) sample.readText(Charsets.UTF_8) else ""
        check("proof sample present", sampleText.isNotEmpty())
        check("proof sample no longer labelled v13.4", !sampleText.contains("v13.4"))
        check("proof sample labelled with the current build", sampleText.contains("v15.3.4 / vc71"))

        // ---------- 4. index.html: only the fixed comment is asserted ----------
        val indexFile = File(assets, "index.html")
        val indexNorm = if (indexFile.isFile) norm(indexFile.readText(Charsets.UTF_8)) else ""
        check("index.html present", indexNorm.isNotEmpty())
        check(
            "index.html no longer claims the MotionSites pack assets are REMOVED",
            !indexNorm.contains("MotionSites Web Builder in-app pack is REMOVED (bundled skill assets")
        )
        check(
            "index.html states the truth: the surface was removed, the skill assets ship as knowledge",
            indexNorm.contains("SURFACE was removed") &&
                indexNorm.contains("assets/skills/motionsites/ as knowledge")
        )
        val msFiles = File(assets, "skills/motionsites").walkTopDown().count { it.isFile }
        check("motionsites skill assets really ship (files under assets/skills/motionsites > 40)", msFiles > 40)

        // ---------- 5. global banned-string scan (allowlist applied) ----------
        val allowlisted = listOf(
            "index.html", // frozen carried page — see header; only check set 4 applies
            "self/", // generated bundle — regenerated at build time
            "emergency-build/toolchain-manifest.json", // dated pin-verification record
            "connectors/contacts.md" // dated v13.1 defect note (history)
        )
        val scanned = ArrayList<String>()
        assets.walkTopDown().filter { it.isFile && it.extension in listOf("md", "txt", "java", "html") }
            .forEach { f ->
                val rel = f.relativeTo(assets).invariantSeparatorsPath
                if (allowlisted.any { rel == it || rel.startsWith(it) }) return@forEach
                scanned.add(rel)
                val text = norm(f.readText(Charsets.UTF_8))
                for (b in banned) {
                    check("no banned stale string \"$b\" in $rel", !text.contains(b))
                }
            }
        check("global scan covered the shipped text assets (> 50 files)", scanned.size > 50)

        println("VC71 STALE TEXT FIXTURE: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
