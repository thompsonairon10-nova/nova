package com.nova.agent

import java.io.File

/**
 * vc88 Change 16 fixture — owner ruling 2026-11-18 14:59 EST,
 * answering a refusal Nova gave him ("I can't save anything
 * to your Ideas or Goals tabs myself. That's a hard line…"):
 * "It should do that so it won't be in my chat."
 *
 * The new truth, pinned here:
 *  - she CAN and DOES save to the Ideas and Goals tabs: the
 *    nova_tabs tool (add_idea / add_goal) is declared in
 *    NovaBrains in BOTH provider legs, dispatched in
 *    NovaChat's tool dispatch, named in the unknown-tool
 *    refusal's tool list (and in the contract copy of that
 *    refusal), and executed by NovaChatDoors.runTabsTool;
 *  - runTabsTool writes the store "ideas" / "goals" arrays
 *    with source "nova" and appends NO chat message — the
 *    save's only voice is its tool result, so her own ideas
 *    live in the Ideas tab and never land in his chat thread;
 *  - the old refusal posture is ABSENT from Nova's own text
 *    tree-wide, and NovaContext carries the new passage.
 *
 * Method: source pins in the Vc88CronCasesFixture style —
 * the tool wiring runs only against a live provider, so the
 * host proves the shipped text the compiler will compile.
 * The absence census walks Nova's own text files under
 * project/src and project/assets, skipping the hermes
 * skill payloads (assets/optional-skills, assets/skills —
 * third-party text, not Nova's posture) and the generated
 * self-bundle (assets/self — regenerated from these sources
 * by build.sh, so the sources are the record).
 *
 * Usage: Vc88TabsFixture <tempdir> <lane-root>
 */
object Vc88TabsFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun countOccurrences(text: String, needle: String): Int {
        var n = 0
        var i = 0
        while (true) {
            val j = text.indexOf(needle, i)
            if (j < 0) return n
            n++
            i = j + needle.length
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        fun src(rel: String) = File(tree, rel).readText()
        val brains = src("project/src/com/nova/agent/NovaBrains.kt")
        val chat = src("project/src/com/nova/agent/NovaChat.kt")
        val doors = src("project/src/com/nova/agent/NovaChatDoors.kt")
        val context = src("project/src/com/nova/agent/NovaContext.kt")
        val contract = src("project/assets/nova-contract.txt")

        // ---------- the refusal posture is gone, tree-wide ----------
        val refusalStrings = listOf(
            "you cannot add, save, file or track",
            "I cannot add, save, file or track",
            "cannot add, save, file or track anything myself",
            "That's a hard line"
        )
        val skipSegments = listOf("optional-skills", "skills", "self")
        val textFiles = listOf(File(tree, "project/src"), File(tree, "project/assets"))
            .flatMap { it.walkTopDown() }
            .filter { f ->
                f.isFile && f.extension in listOf("kt", "java", "txt", "md", "json") &&
                    skipSegments.none { seg -> f.path.replace('\\', '/').contains("/assets/$seg/") }
            }
            .toList()
        for (bad in refusalStrings) {
            val hits = textFiles.filter { it.readText().contains(bad) }.map { it.name }
            check("vc88 change16: refusal string absent tree-wide — \"$bad\" (hits: $hits)", hits.isEmpty())
        }

        // ---------- the tool is declared in NovaBrains, both legs ----------
        check(
            "vc88 change16: TABS_DESC + toolOaTabs()/toolGTabs() are declared in NovaBrains, naming nova_tabs in both shapes",
            brains.contains("const val TABS_DESC") && brains.contains("fun toolOaTabs()") &&
                brains.contains("fun toolGTabs()") && countOccurrences(brains, "\"nova_tabs\"") >= 2 &&
                brains.contains("\"add_idea\"") && brains.contains("\"add_goal\"")
        )
        check(
            "vc88 change16: both NovaBrains assembly legs carry the tabs tool (OpenAI-style + Gemini-style)",
            countOccurrences(brains, "toolOaTabs()") >= 2 && countOccurrences(brains, "toolGTabs()") >= 2
        )

        // ---------- dispatch + the refusal's tool list ----------
        check(
            "vc88 change16: NovaChat dispatches nova_tabs beside nova_calendar, delegating to runTabsTool with a step",
            chat.contains("\"nova_tabs\" -> {") && chat.contains("NovaChatDoors.runTabsTool(args)") &&
                chat.contains("\"nova_calendar\" -> {")
        )
        check(
            // vc90 gate-expectation correction, pre-freeze
            // (Change 3b): consult_self left the refusal's tool
            // list with the corpus; the contiguous list now
            // reads nova_calendar, nova_tabs, download_file in
            // both copies — nova_tabs is still named, as pinned.
            "vc88 change16: the unknown-tool refusal names nova_tabs (NovaChat + the contract copy)",
            chat.contains("nova_calendar, nova_tabs, download_file") &&
                contract.contains("nova_calendar, nova_tabs, download_file")
        )

        // ---------- the executor writes the tabs, and only the tabs ----------
        val start = doors.indexOf("fun runTabsTool")
        check("vc88 change16: NovaChatDoors.runTabsTool exists", start >= 0)
        val region = if (start >= 0) doors.substring(start, minOf(start + 2400, doors.length)) else ""
        check(
            "vc88 change16: runTabsTool writes ideas[]/goals[] with source \"nova\", honouring memoryOn, saving now",
            region.contains("\"ideas\"") && region.contains("\"goals\"") &&
                region.contains("\"source\", \"nova\"") && region.contains("memoryOn") &&
                region.contains("NovaStore.saveNow()") && region.contains("novaNewId()")
        )
        check(
            "vc88 change16: runTabsTool's confirmations are the tool results (his Ideas / his Goals)",
            region.contains("Saved to his Ideas tab:") && region.contains("Saved to his Goals tab:") &&
                region.contains("Unknown nova_tabs action")
        )
        check(
            "vc88 change16: runTabsTool appends NO chat message — the save itself never lands in his thread",
            !region.contains("appendMessage") && !region.contains("surfaceNote") &&
                !region.contains("noteWithIdleSteps")
        )

        // ---------- NovaContext carries the new truth ----------
        check(
            "vc88 change16: NovaContext's Tab truth is the new truth — she CAN and DOES save",
            context.contains("you CAN and DO save to his Ideas and Goals tabs") &&
                !context.contains("Tab truth (never break this): you cannot")
        )
        check(
            "vc88 change16: her own ideas are filed with nova_tabs and are not posted into his chat thread",
            context.contains("file straight into the Ideas tab with the nova_tabs tool") &&
                context.contains("not posted into his chat thread")
        )
        check(
            "vc88 change16: she knows the owner — she never asks what their work is as if she did not know them (vc118-A de-owner re-pin)",
            context.contains("Never ask the owner what their work is")
        )

        if (failures > 0) {
            println("VC88-TABS: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC88-TABS: ALL PASS")
    }
}
