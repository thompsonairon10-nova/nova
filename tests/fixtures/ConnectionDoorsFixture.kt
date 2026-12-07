package com.nova.agent

import java.io.File

/**
 * ConnectionDoorsFixture — host proof for §MCP-DOOR (build 150;
 * owner order 2026-12-07 16:33 EST: the MCP server connection
 * put back on the Connection tab; build ordered 16:38 EST).
 *
 * The rule: Settings › Connection holds its doors in the order
 * OpenCode, Tailscale, MCP servers. The MCP door is a heading,
 * ONE plain status line (how many servers stand on her list),
 * and THE SAME mcpServersSection the Connectors page carries —
 * one list, one store (NovaMcp's standing "mcpServers" array),
 * edits writing through NovaMcp.saveServers from both pages.
 * No second editor, no second list, no second store. The
 * paired-only "View computer screen" button stands exactly as
 * shipped in build 148.
 *
 * Pins are source pins on the shipped seams plus pure pins on
 * NovaSettingsMore.mcpDoorStatusLine (the page assembly itself
 * needs an Android Context and cannot run host-side — the same
 * limit the sibling settings fixtures record).
 *
 * Usage: ConnectionDoorsFixture <tempdir> <tree-root>
 */
object ConnectionDoorsFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, ok: Boolean, detail: Any? = "") {
        if (ok) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    private fun treeRoot(args: Array<String>): File? {
        val candidates = ArrayList<File>()
        for (a in args) {
            candidates.add(File(a))
            candidates.add(File(a, "tree"))
        }
        for (c in candidates) {
            if (File(c, "project/src/com/nova/agent/NovaSettingsLink.kt").isFile) return c
        }
        return null
    }

    @JvmStatic
    fun main(args: Array<String>) {
        // ---- pure pins: the door's one status line ----
        check(
            "cd.status-line-none",
            NovaSettingsMore.mcpDoorStatusLine(0) == "No servers on her list."
        )
        check(
            "cd.status-line-one",
            NovaSettingsMore.mcpDoorStatusLine(1) == "1 server on her list."
        )
        check(
            "cd.status-line-many",
            NovaSettingsMore.mcpDoorStatusLine(4) == "4 servers on her list."
        )

        // ---- source pins on the shipped seams ----
        val root = treeRoot(args)
        if (root == null) {
            println("SKIP cd source legs: production source tree not readable from the harness host")
            println("CONNECTION-DOORS: $passes passed, $failures failed")
            if (failures > 0) kotlin.system.exitProcess(1)
            return
        }
        val linkSrc = File(root, "project/src/com/nova/agent/NovaSettingsLink.kt").readText()
        val moreSrc = File(root, "project/src/com/nova/agent/NovaSettingsMore.kt").readText()
        val mcpSrc = File(root, "project/src/com/nova/agent/NovaMcp.kt").readText()

        val page = linkSrc.substringAfter("fun linkPage(act: NovaMainActivity", "")
            .substringBefore("private fun openPcDisplay")
        val iOpen = page.indexOf("NovaSettingsOpenCode.section(act, inner, refresh)")
        val iTail = page.indexOf("tailscaleDoor(act, inner, refresh)")
        val iMcp = page.indexOf("NovaSettingsMore.mcpDoorSection(act, inner, refresh)")
        check(
            "cd.doors-stand-in-order",
            iOpen >= 0 && iTail > iOpen && iMcp > iTail,
            "opencode=$iOpen tailscale=$iTail mcp=$iMcp"
        )
        check(
            "cd.paired-button-stands-as-shipped",
            page.contains("if (NovaLink.paired()) {") &&
                page.contains("\"View computer screen\"") &&
                page.contains("openPcDisplay(act)"),
            "the paired-only computer-screen button moved or changed"
        )

        val door = moreSrc.substringAfter("fun mcpDoorSection(act: NovaMainActivity", "")
            .substringBefore("// ---------- Devices")
        check(
            "cd.door-is-heading-status-section",
            door.contains("NovaScreens.section(act, inner, \"MCP servers\")") &&
                door.contains("mcpDoorStatusLine(NovaMcp.loadServers().size)") &&
                door.contains("mcpServersSection(act, inner, refresh)"),
            "the door does not render heading + status line + the shared section"
        )
        val connectors = moreSrc.substringAfter("fun connectorsPage(act: NovaMainActivity", "")
            .substringBefore("private fun mcpField")
        val ciHead = connectors.indexOf("NovaScreens.section(act, inner, \"MCP servers\")")
        val ciSec = connectors.indexOf("mcpServersSection(act, inner, refresh)")
        check(
            "cd.connectors-home-still-carries-the-section",
            ciHead >= 0 && ciSec > ciHead,
            "the Connectors page lost its MCP servers section"
        )

        // ---- one editor, one list, one store ----
        check(
            "cd.one-editor-definition",
            moreSrc.split("fun mcpServersSection").size - 1 == 1 &&
                !linkSrc.contains("mcpServersSection(") &&
                !linkSrc.contains("saveServers"),
            "a second MCP editor or store write stands somewhere"
        )
        val editor = moreSrc.substringAfter("private fun mcpServersSection(act: NovaMainActivity", "")
            .substringBefore("// ---------- Build 150")
        check(
            "cd.editor-writes-through-one-store",
            editor.split("NovaMcp.saveServers(").size - 1 == 2 &&
                editor.contains("NovaMcp.loadServers()"),
            "the shared editor does not read/write through NovaMcp's one store"
        )
        check(
            "cd.store-key-is-one",
            mcpSrc.contains("const val STORE_KEY: String = \"mcpServers\"") &&
                mcpSrc.substringAfter("fun loadServers()").substringBefore("fun saveServers")
                    .contains("optJSONArray(STORE_KEY)") &&
                mcpSrc.substringAfter("fun saveServers(list: List<Server>)")
                    .substringBefore("\n    }").contains("put(STORE_KEY"),
            "load and save do not ride the same store key"
        )

        println("CONNECTION-DOORS: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
