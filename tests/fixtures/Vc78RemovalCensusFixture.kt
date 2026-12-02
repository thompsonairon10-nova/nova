package com.nova.agent

import java.io.File
import java.util.zip.ZipFile

/**
 * Vc78RemovalCensusFixture — the removals made real (vc78,
 * the removals-only build split out of the vc74 monolith):
 * host proof that the Library tab + browsing surface, the Spaces
 * feature, and the SSH knowledge spans are GONE from the source
 * tree and the shipped APK, and that the keep-set and the
 * false friends survive untouched.
 *
 * Modelled on Vc69RemovalCensusFixture (APK census over the exact
 * file build.sh signed) plus a source/text census over the tree.
 * Approved in R-5 (coordinator rulings, vc74) as Track 1's new
 * fixture; harvested byte-identical from the vc74 step-2
 * snapshot into vc78 and registered in run-fixtures-parity.sh
 * as "vc78-removal-check". Adaptations, fenced: the fixture is
 * renamed Vc78*, its verdict strings say VC78, and the TAB_IDS
 * check's LABEL names vc78's reason — the check itself already
 * expected chat/ideas/goals without "feeds" at step-2 (Feeds
 * had not landed), which is exactly vc78's base.
 *
 * Scope discipline (the census report's §4 false-friend sweep):
 *  - Tokens are code symbols, route arms, resource names and the
 *    exact Library/SSH-naming spans R-2/R-3 named — never bare
 *    words. "reference library" (the book's Layer 3 name),
 *    "sessions library" (Monitor), Google's apis/library URLs,
 *    Google Workspace, native-library/JNI text and roster SSH
 *    content are all KEEP and are positively asserted below.
 *  - The assets corpus (phone-core.txt, docs, skills,
 *    connectors, roster) STAYS per R-2 — the census asserts the
 *    browsing CODE and the naming spans are gone. (vc92, owner
 *    fix-everything order 2026-11-19 + audit D-2: the book
 *    itself, assets/nova-systems.md, is DELETED by owner order
 *    and supersedes the R-2 stay for that one file; its absence
 *    is pinned in the keep-set below.)
 *  - Today / Languages / Sites / Project pages STAY per R-1
 *    (only their libraryHome door died; re-home pending).
 *
 * Usage: Vc78RemovalCensusFixture <lane-root> <path-to-built-apk>
 */
object Vc78RemovalCensusFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    /** Code symbols whose only referent was the removed machinery. */
    private val REMOVED_SYMBOLS = listOf(
        "libraryHome", "LIB_GROUPS", "spacesList", "spacePage",
        "createSpace", "renameSpace", "orderedSpaces", "panelSpaces",
        "deleteSpace", "panelSpaceRow", "panelCreatingSpace",
        "SPACE_PICK_REQUEST", "pickForSpace", "recordSpacePicks",
        "SPACE_LINE_ICONS", "SPACE_ICONS", "spaceById"
    )

    @JvmStatic
    fun main(args: Array<String>) {
        val lane = File(args[0])
        val proj = File(lane, "project")
        val srcRoot = File(proj, "src/com/nova/agent")
        val assets = File(proj, "assets")

        fun src(name: String): String =
            File(srcRoot, name).let { if (it.isFile) it.readText() else "" }
        fun asset(name: String): String =
            File(assets, name).let { if (it.isFile) it.readText() else "" }

        val allSrc = srcRoot.walkTopDown()
            .filter { it.isFile && (it.extension == "kt" || it.extension == "java") }
            .joinToString("\n") { it.readText() }
        val act = src("NovaMainActivity.kt")
        val screens = src("NovaScreens.kt")
        val screens2 = src("NovaScreens2.kt")
        val store = src("NovaStore.kt")

        // ---------- source census: symbols ----------
        for (sym in REMOVED_SYMBOLS) {
            check("source census: symbol '$sym' absent from src/", !allSrc.contains(sym))
        }
        check(
            "source census: no 'fun library(' browsing page survives (vc87 union re-pin: the census subject is the removed Library PAGE — scoped to the UI files; vc77's NovaSkillShelf.library() is the skill shelf's catalogue function, not a page)",
            !src("NovaScreens.kt").contains("fun library(") && !src("NovaScreens2.kt").contains("fun library(") && !act.contains("fun library(")
        )

        // ---------- source census: routes + tab set ----------
        check(
            "source census: no library/spaces/space route arm in NovaMainActivity.show()",
            !act.contains("\"library\" ->") && !act.contains("\"spaces\" ->") &&
                !act.contains("\"space\" ->")
        )
        // vc129: re-pinned to the five-tab set — the Book joins TAB_IDS after feeds (design §12); the behaviour asserted is unchanged.
        // build 65 §6 (parent fence sign-off, 2026-11-23): re-pinned to the six-tab set — §6's chartered Video tab
        // joins TAB_IDS after book (NovaScreens.kt); Vc66ThemeFixture was re-pinned for six at registration.
        // The Library/Spaces removal behaviour asserted is unchanged.
        check(
            "source census: TAB_IDS is exactly chat/ideas/goals/feeds/book/video (vc87 union re-pin: vc79's Feeds tab joins the union; build 65 §6 adds the Video tab; vc78's Library/Spaces removals otherwise stand)",
            screens.contains("val TAB_IDS = listOf(\"chat\", \"ideas\", \"goals\", \"feeds\", \"book\", \"video\")")
        )
        check(
            "source census: tabOrder() map carries no library entry",
            !act.contains("\"library\" to \"Library\"")
        )
        check(
            "source census: NovaFaceLogic roots carry no library arm",
            !act.contains("screen == \"library\"")
        )

        // ---------- store census ----------
        val arraysBlock = store.substringAfter("val arrays = listOf(").substringBefore(")")
        check(
            "store census: ensureTopLevelDefaults carries no \"spaces\" default",
            !arraysBlock.contains("\"spaces\"")
        )
        check(
            "store census: the vc78 migration root.remove(\"spaces\") is present (vc69 Feed precedent)",
            store.contains("root.remove(\"spaces\")")
        )

        // ---------- text census (R-2 / R-3 spans) ----------
        val contract = asset("nova-contract.txt")
        val phoneCore = asset("phone-core.txt")
        val systems = asset("nova-systems.md")
        val context = src("NovaContext.kt")
        val sshWord = Regex("(?i)\\bssh\\b|openssh")
        check("text census: nova-contract.txt carries no SSH mention", !sshWord.containsMatchIn(contract))
        check("text census: phone-core.txt carries no SSH mention", !sshWord.containsMatchIn(phoneCore))
        check(
            "text census: nova-systems.md carries no SSH mention outside the protected roster",
            !sshWord.containsMatchIn(systems)
        )
        check(
            "text census: no '(Ideas, Goals, Library)' tab-truth line survives",
            !systems.contains("(Ideas, Goals, Library)") && !context.contains("(Ideas, Goals, Library)")
        )
        check(
            "text census: NovaContext.kt and nova-contract.txt carry no Library naming",
            !context.contains("Library") && !contract.contains("Library")
        )
        check(
            // vc139 RE-PIN, pre-freeze: the four docs' tree
            // paths; index.md is the documentation map.
            "text census: R-2 doc spans carry no Library naming",
            !asset("docs/security/data-and-privacy.md").contains("Library") &&
                !asset("docs/documentation-map.md").contains("Library ›") &&
                !asset("docs/architecture/memory-and-documents.md").contains("Library ›") &&
                !asset("docs/operations/routines-and-proactive.md").contains("Library ›")
        )

        // ---------- keep-set guard (no over-cut) ----------
        check(
            // vc92 gate correction, pre-freeze (owner fix-everything
            // order 2026-11-19 + audit D-2): R-2's book half is
            // superseded by the owner's deletion order — the core
            // and contract stay, the book is absent.
            "keep-set (vc92 form): the live corpus stays and the PC rulebook is GONE (R-2 as amended)",
            !File(assets, "nova-systems.md").exists() && File(assets, "phone-core.txt").isFile &&
                File(assets, "nova-contract.txt").isFile
        )
        check(
            "keep-set: the roster stays, SSH content included (R-3)",
            (File(assets, "roster").listFiles()?.size ?: 0) > 0
        )
        check(
            "keep-set (R-1): Today / Languages / Sites / Project page CODE stays — only the door died",
            screens2.contains("fun todayPage(") && screens2.contains("fun languagesPage(") &&
                screens2.contains("fun sitesPage(") && screens2.contains("fun projectPage(")
        )
        check(
            "keep-set: the Her .md documents page stays (mddocs is not Library)",
            screens2.contains("fun mdDocsPage(")
        )
        check(
            // vc107 INVERSION, pre-freeze (design §6): this
            // keep-set leg asserted NovaTermuxBridge.kt
            // EXISTS — the bridge is REMOVED ENTIRE in vc107,
            // so the leg inverts to an absence pin, and the
            // inside engine that replaced it joins the
            // keep-set.
            "keep-set inverted (vc107): offline brain files stay, the Termux bridge file is GONE, and the inside engine (NovaLinux.kt) stays in its place",
            File(srcRoot, "NovaLocalBrain.java").isFile &&
                File(srcRoot, "NovaLitertBrain.java").isFile &&
                !File(srcRoot, "NovaTermuxBridge.kt").isFile &&
                File(srcRoot, "NovaLinux.kt").isFile
        )

        // ---------- false-friend guard (must NOT trip) ----------
        check(
            // vc92 gate correction, pre-freeze (owner fix-everything
            // order 2026-11-19 + audit D-2): this false-friend is
            // RETIRED — its only subject was the deleted book.
            "false-friend retired (vc92): the deleted book carries no text (nova-systems.md absent, audit D-2)",
            systems.isEmpty()
        )
        check(
            // vc92 gate correction, pre-freeze (owner fix-everything
            // order 2026-11-19 + audit P-9/E-7): this false-friend is
            // RETIRED — the whole Monitor surface is deleted in vc92.
            "false-friend retired (vc92): no Monitor 'sessions library' remains in NovaScreens (Monitor surface deleted)",
            !screens.contains("sessions library")
        )
        check(
            // vc94 gate-expectation correction, pre-freeze
            // (Order 12): both false-friends INVERT — the Google
            // setup drive is DELETED with the connector (its file
            // is gone), and the google_workspace tool is REMOVED
            // (no dispatch branch remains in NovaChat).
            "false-friend inverted (vc94 Order 12): the Google setup drive is GONE — NovaGoogleDrive.kt does not ship",
            !File(srcRoot, "NovaGoogleDrive.kt").exists()
        )
        check(
            "false-friend inverted (vc94 Order 12): the google_workspace tool is GONE — no dispatch branch in NovaChat",
            !src("NovaChat.kt").contains("\"google_workspace\" -> {")
        )

        // ---------- APK census (Vc69 pattern) ----------
        val apk = File(args[1])
        check("APK census target exists (the built APK)", apk.isFile && apk.length() > 0, apk.path)
        if (apk.isFile) {
            val dexText = StringBuilder()
            val assetText = StringBuilder()
            val entryNames = mutableListOf<String>()
            ZipFile(apk).use { zip ->
                val entries = zip.entries()
                while (entries.hasMoreElements()) {
                    val e = entries.nextElement()
                    entryNames.add(e.name)
                    if (e.isDirectory) continue
                    val text = String(zip.getInputStream(e).readBytes(), Charsets.ISO_8859_1)
                    when {
                        e.name.matches(Regex("classes\\d*\\.dex")) -> dexText.append(text)
                        e.name.startsWith("assets/") -> assetText.append('\n').append(text)
                    }
                }
            }
            val dex = dexText.toString()
            val assetBytes = assetText.toString()
            for (sym in listOf("libraryHome", "spacesList", "spacePage", "createSpace", "SPACE_PICK_REQUEST")) {
                check("APK census: dex carries no '$sym'", !dex.contains(sym))
                check("APK census: assets carry no '$sym'", !assetBytes.contains(sym))
            }
            check(
                "APK census: no ic_tab_library / ic_line_shapes resource entry ships",
                entryNames.none { it.contains("ic_tab_library") || it.contains("ic_line_shapes") }
            )
            check(
                "APK census: positive controls present (the census is not vacuous)",
                dex.contains("NovaMainActivity") && dex.contains("NovaStore") &&
                    assetBytes.contains("phone-core")
            )
        }

        if (failures == 0) {
            println("VC78 REMOVAL CENSUS FIXTURE: ALL PASS")
        } else {
            println("VC78 REMOVAL CENSUS FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
