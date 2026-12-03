package com.nova.agent

import java.io.File
import kotlin.system.exitProcess

/**
 * BUILD 29 LEG 5 — THE CONNECTION PAGE, STRIPPED TO
 * THREE DOORS (owner order 2026-12-02 15:19 EST: "Take
 * everything out and it should be nothing but mausbot
 * link and opencode link — and tailscale link").
 *
 * Source pins over the tree (args[1]): the page's
 * section census is exactly the three doors, in his
 * order — MausBot, OpenCode, Tailscale — and the removed
 * furniture is absent by name: no Status essay, no
 * Rescue section, no "How this connection works"
 * section, no explainer paragraph under a door's
 * heading. The doors' machinery is untouched — these
 * pins read the page's face only.
 */
object ConnectionPageFixture {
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

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args.getOrElse(1) { "" })
        val base = "project/src/com/nova/agent"
        val page = src(tree, "$base/NovaSettingsLink.kt")
        val oc = src(tree, "$base/NovaSettingsOpenCode.kt")
        ok(page.isNotEmpty() && oc.isNotEmpty(), "the page and the OpenCode door file read from the tree")
        ok(src(tree, "$base/NovaSettingsMaus.kt").isEmpty(), "the removed door's file does not stand in the tree (build 30)")

        println("== the census: two doors, his order (build 30 took the first door out) ==")
        val iOc = page.indexOf("NovaSettingsOpenCode.section(")
        val iTs = page.indexOf("\"Tailscale link\"")
        ok(iOc >= 0 && iTs > iOc, "the page renders OpenCode, then Tailscale — and in that order only")
        ok(!page.contains("NovaSettingsMaus.section("), "the page renders no third door (build 30)")
        ok(oc.contains("\"OpenCode link\""), "the OpenCode door's heading is OpenCode link")
        ok(page.contains("NovaScreens.section(act, inner, \"Tailscale link\")"), "the Tailscale door stands under its own name")

        println("== the removed furniture, absent by name ==")
        ok(!page.contains("How this connection works"), "no How-this-connection-works section stands on the page")
        ok(!page.contains("Rescue — if scanning does not work"), "no Rescue section stands on the page")
        ok(!page.contains("One connection: Nova on this phone"), "the page's intro essay is gone")
        ok(!page.contains("Pair with your computer"), "the pairing essay heading is gone from the Tailscale door")
        ok(!page.contains("\"Your computer\""), "the paired essay heading is gone from the Tailscale door")
        ok(!page.contains("This connection rides your Tailscale app"), "the Tailscale explainer paragraphs are gone")
        ok(!oc.contains("\"The roads\""), "the door's internal label sections are gone")
        ok(!oc.contains("OpenCode is the coding agent on your computer"), "the OpenCode door's explainer paragraph is gone")
        ok(!oc.contains("\"Pair with OpenCode\""), "the OpenCode door's pairing sub-heading is gone")
        ok(!oc.contains("Which session the seat fronts"), "the OpenCode door's session sub-heading is gone")

        println("== what each door needs to work, standing ==")
        ok(page.contains("NovaLink.statusText(act)"), "the Tailscale door keeps its one status line")
        ok(page.contains("NovaLinkScan.start(act)"), "the Tailscale door keeps its scan intake")
        ok(page.contains("NovaLink.pairFromCode(act, raw)"), "the Tailscale door keeps its paste intake")
        ok(page.contains("NovaLinkScan.startPhotoPick(act)"), "the Tailscale door keeps its photo intake")
        ok(oc.contains("NovaOpenCodeLink.statusText(act)"), "the OpenCode door keeps its one status line")
        ok(oc.contains("NovaOpenCodeLink.pairFromLink(act, raw)"), "the OpenCode door keeps its pairing redemption")
        ok(oc.contains("\"OpenCode in the group\"") && oc.contains("\"Steering from the room\""), "the OpenCode door keeps its two switches, unmerged")

        println("ConnectionPageFixture: ${if (failures == 0) "ALL PASS" else "FAILURES"} ($checks checks, $failures failures)")
        if (failures > 0) exitProcess(1)
    }
}
