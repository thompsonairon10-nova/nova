package com.nova.agent

import java.io.File

/**
 * Vc94HerPageFixture — REMOVAL form (owner rider 2026-11-21).
 *
 * This fixture was the host proof for vc94 Order 9 (owner
 * 2026-11-19 07:44 EST): her page — the logo-tap sheet —
 * carrying the SOUL card with no edit option and no Memory
 * card. The rider of 2026-11-21 REMOVES that page entire:
 * "The logo page/panel … is REMOVED ENTIRELY, and the logo
 * tap goes with it: tapping the logo does nothing. No
 * emptied page left standing — the surface and its tap
 * handler are gone." The legs are therefore re-pinned to
 * the removal form (the vc92/vc107 absence-pin idiom):
 *  (a) the surface is GONE — NovaScreens carries no
 *      herPage, herIdentityPane, herProfileEdit or
 *      herChatsList;
 *  (b) every door is GONE — NovaMainActivity carries no
 *      openHer / closeHer and no click listener on the
 *      floating logo; NovaSettingsMore carries no
 *      "Open her page" door and no text pointing at the
 *      page;
 *  (c) what the page carried still stands where the rider
 *      leaves it — her SOUL.md document stands in her
 *      documents (NovaScreens2's MD_DOC_NAMES + mdDoc), and
 *      its new door stands in the chat Open menu (the
 *      SOUL.md row routes to the mddocs view of SOUL.md);
 *  (d) the page's ✕-era screen name is unreachable — no
 *      show("her") call remains anywhere in the sources;
 *  (e) Settings › Memory is intact over the same store —
 *      NovaSettingsMemory.memoryPage delegates to
 *      NovaSettings2.renderMemories, whose per-memory Edit
 *      / Delete hand controls stand (this leg is vc94's
 *      own (e), carried verbatim: the rider does not touch
 *      the memory surface).
 *
 * What this does NOT prove: the app as rendered on his
 * phone — his tap is the device gate.
 *
 * Usage: Vc94HerPageFixture <tempdir> <treeRoot>
 */
object Vc94HerPageFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val treeRoot = File(args[1])
        fun src(name: String): String {
            val f = File(treeRoot, "project/src/com/nova/agent/$name")
            return if (f.isFile) f.readText() else ""
        }
        val screens = src("NovaScreens.kt")
        val act = src("NovaMainActivity.kt")
        val settingsMore = src("NovaSettingsMore.kt")
        val screens2 = src("NovaScreens2.kt")
        val export = src("NovaChatExport.kt")

        check(
            "(a) her page is GONE — no herPage, herIdentityPane, herProfileEdit or herChatsList in NovaScreens",
            screens.isNotEmpty() &&
                !screens.contains("fun herPage(") && !screens.contains("fun herIdentityPane") &&
                !screens.contains("fun herProfileEdit") && !screens.contains("fun herChatsList")
        )
        check(
            "(b) the doors are GONE — no openHer/closeHer in the activity, no click listener on the floating logo",
            act.isNotEmpty() && !act.contains("fun openHer()") && !act.contains("fun closeHer()") &&
                !act.contains("nImg.setOnClickListener")
        )
        check(
            // Comment-aware (the account page carries a dated
            // removal-note comment naming the button that
            // stood there): the pin guards CODE, not records.
            "(b) the Settings account page carries no door to her page and no text pointing at it",
            settingsMore.isNotEmpty() && !settingsMore.contains("act.openHer()") &&
                settingsMore.lines().filter { !it.trim().startsWith("//") }
                    .none { it.contains("\"Open her page\"") || it.contains("lives on her page") }
        )
        check(
            "(c) her SOUL.md document stands in her documents (MD_DOC_NAMES + mdDoc)",
            screens2.contains("\"SOUL.md\"") && screens2.contains("fun mdDoc(name: String)")
        )
        check(
            "(c) the SOUL.md row in the chat Open menu routes to the document in view",
            export.contains("\"SOUL.md\"") && export.contains("act.show(\"mddocs\", \"SOUL.md\")")
        )
        val allSrc = File(treeRoot, "project/src/com/nova/agent")
            .listFiles { f -> f.extension == "kt" }
            ?.joinToString("\n") { it.readText() } ?: ""
        check(
            "(d) no show(\"her\") call remains anywhere in the sources — the screen name is unreachable",
            allSrc.isNotEmpty() && !allSrc.contains("show(\"her\"")
        )
        val settingsMemory = src("NovaSettingsMemory.kt")
        val settings2 = src("NovaSettings2.kt")
        check(
            "(e) Settings › Memory still opens the same store with its hand controls — memoryPage delegates to renderMemories with per-memory Edit / Delete",
            settingsMemory.contains("fun memoryPage") &&
                settingsMemory.contains("NovaSettings2.renderMemories(act, inner, refresh)") &&
                settings2.contains("fun renderMemories") &&
                settings2.contains("\"Edit\"") && settings2.contains("\"Delete\"")
        )

        println("Vc94HerPageFixture: $failures FAILURES")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
