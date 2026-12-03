package com.nova.agent

import java.io.File
import kotlin.system.exitProcess

/**
 * BUILD 31 §TABS-OUT fixture (owner's 👍 on the preview
 * artifact nova-logo-over-the-flow-tabs-out, 2026-12-02
 * 20:49 EST): the Settings categories "voice" (Voice and
 * Avatar) and "legal" (Legal info) are OUT — the rows, the
 * pages, and every route that landed on them — while her
 * voice machinery stands untouched.
 *
 * Pins, in the standing idiom (pure cores + source pins,
 * no Android runtime):
 *
 *  THE LIST (NovaSettings.CATEGORIES, read live):
 *   - neither "voice" nor "legal" stands among the ids;
 *   - the count is 18 (20 − the two of this leg);
 *   - the "voices" shelf (its own category since build 94)
 *     still stands, and stands right after "keys" (the
 *     seat "voice" held till this build);
 *   - "account" stands right after "help" (the seat
 *     "legal" held till this build).
 *
 *  THE PAGES ARE UNREACHABLE:
 *   - pageTitle falls through to "Settings" for both keys
 *     (no title branch names them);
 *   - resolveKey returns both keys unaliased (no spelling
 *     alias smuggles either back in);
 *   - her self-view open table (NovaSelfViewCore.
 *     OPEN_SCREENS) holds no "voice" entry and no setpage
 *     target of "voice" or "legal" — the one inbound route
 *     the voice page had, out with the category on the
 *     vc208 precedent recorded in that file.
 *
 *  THE CUT IS WHOLE (source pins over the tree, args[1]):
 *   - NovaSettingsVoice.kt is ABSENT from the tree (the
 *     file held voicePage only and is deleted whole);
 *   - NovaSettings.kt names neither category row, neither
 *     page, and no NovaSettingsVoice reference;
 *   - NovaSettingsMore.kt carries no legalPage;
 *   - the "voices" dispatch arm still stands.
 *
 *  THE MACHINERY STANDS (what this leg must NOT touch):
 *   - NovaElevenLabs stands with Bella the default voice
 *     (DEFAULT_VOICE_ID of record);
 *   - NovaVoice / NovaVoiceStack stand;
 *   - NovaSettingsVoices (the shelf page) stands.
 */
object TabsOutFixture {
    private var checks = 0
    private var failures = 0

    private fun ok(cond: Boolean, name: String) {
        checks++
        if (cond) println("  ok $name") else { failures++; println("  FAIL $name") }
    }

    private fun src(tree: File, rel: String): String {
        val f = File(tree, rel)
        return if (f.isFile) f.readText() else ""
    }

    private fun listChecks() {
        println("== the list ==")
        val ids = NovaSettings.CATEGORIES.map { it.key }
        ok(!ids.contains("voice"), "the \"voice\" category (Voice and Avatar) does not stand in the list")
        ok(!ids.contains("legal"), "the \"legal\" category (Legal info) does not stand in the list")
        ok(ids.size == 18, "the category count is 18 (20 − the two of this leg)")
        ok(ids.contains("voices"), "the \"voices\" shelf category still stands")
        val keysIdx = ids.indexOf("keys")
        ok(keysIdx >= 0 && ids.getOrNull(keysIdx + 1) == "voices",
            "\"voices\" stands right after \"keys\" (the seat \"voice\" held)")
        val helpIdx = ids.indexOf("help")
        ok(helpIdx >= 0 && ids.getOrNull(helpIdx + 1) == "account",
            "\"account\" stands right after \"help\" (the seat \"legal\" held)")
    }

    private fun unreachableChecks() {
        println("== the pages are unreachable ==")
        ok(NovaSettings.pageTitle("voice") == "Settings", "pageTitle names no Voice and Avatar page (falls through)")
        ok(NovaSettings.pageTitle("legal") == "Settings", "pageTitle names no Legal info page (falls through)")
        ok(NovaSettings.resolveKey("voice") == "voice", "no alias smuggles \"voice\" back in")
        ok(NovaSettings.resolveKey("legal") == "legal", "no alias smuggles \"legal\" back in")
        ok(!NovaSelfViewCore.OPEN_SCREENS.containsKey("voice"), "her self-view open table holds no \"voice\" entry")
        ok(NovaSelfViewCore.OPEN_SCREENS.values.none { it.second == "voice" || it.second == "legal" },
            "her self-view open table targets neither removed page")
    }

    private fun sourceChecks(tree: File) {
        println("== the cut is whole (source pins) ==")
        val agentDir = File(tree, "project/src/com/nova/agent")
        ok(!File(agentDir, "NovaSettingsVoice.kt").exists(), "NovaSettingsVoice.kt is absent from the tree (deleted whole with its page)")
        val settings = src(tree, "project/src/com/nova/agent/NovaSettings.kt")
        ok(settings.isNotEmpty(), "NovaSettings.kt read from the tree")
        ok(!settings.contains("Category(\"voice\""), "no \"voice\" category row stands in NovaSettings")
        ok(!settings.contains("Category(\"legal\""), "no \"legal\" category row stands in NovaSettings")
        ok(!Regex("NovaSettingsVoice(?!s)").containsMatchIn(settings), "NovaSettings names no NovaSettingsVoice (dispatch + header comment out)")
        ok(!settings.contains("legalPage"), "NovaSettings names no legalPage dispatch")
        ok(settings.contains("Category(\"voices\""), "the \"voices\" category row still stands in NovaSettings")
        ok(settings.contains("\"voices\" -> NovaSettingsVoices.voicesPage"), "the \"voices\" dispatch arm still stands")
        val more = src(tree, "project/src/com/nova/agent/NovaSettingsMore.kt")
        ok(more.isNotEmpty(), "NovaSettingsMore.kt read from the tree")
        ok(!more.contains("fun legalPage"), "NovaSettingsMore carries no legalPage")
    }

    private fun machineryChecks(tree: File) {
        println("== the voice machinery stands ==")
        val agentDir = File(tree, "project/src/com/nova/agent")
        ok(File(agentDir, "NovaElevenLabs.kt").isFile, "NovaElevenLabs stands (her speaking road)")
        ok(NovaElevenLabs.DEFAULT_VOICE_ID == "hpp4J3VqNfWAUOO0d1Us", "Bella stands as the default voice (DEFAULT_VOICE_ID of record)")
        ok(File(agentDir, "NovaVoice.kt").isFile, "NovaVoice stands")
        ok(File(agentDir, "NovaVoiceStack.kt").isFile, "NovaVoiceStack stands")
        ok(File(agentDir, "NovaSettingsVoices.kt").isFile, "NovaSettingsVoices stands (the shelf page is not this leg's target)")
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args.getOrElse(1) { "" })
        listChecks()
        unreachableChecks()
        sourceChecks(tree)
        machineryChecks(tree)
        println("TabsOutFixture: ${if (failures == 0) "ALL PASS" else "FAILURES"} ($checks checks, $failures failures)")
        if (failures > 0) exitProcess(1)
    }
}
