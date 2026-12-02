package com.nova.agent

import java.io.File

// VC211 §J — MARKETING OUT, COMPLETELY: the absence proof
// (owner order 2026-11-30 20:57 EST, confirmed 21:06 EST).
//
// What stands proven here (source + census pins):
//   - the engine and door FILES are gone from the shipped
//     source (NovaMarketing.kt / NovaMarketingDoor.kt);
//   - no "marketing" tool stands in the roster, the core
//     seat set, or either declaration array, and the chat
//     dispatch carries no marketing branch;
//   - no /marketing slash command or curation entry;
//   - no marketing tab row, label, icon or drawable;
//   - no marketing read-action entry in the agent perms
//     and no marketing step label in the steps view;
//   - the MARKETPLACE stands whole, untouched (a different
//     thing): its files, its search_marketplace tool and
//     its catalogue road all stand.
//
// Usage: MarketingAbsenceFixture <tempdir> <tree-root>

object MarketingAbsenceFixture {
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

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args.getOrElse(1) { "." })
        val src = File(root, "project/src/com/nova/agent")

        check("J1 engine file gone", !File(src, "NovaMarketing.kt").exists())
        check("J1 door file gone", !File(src, "NovaMarketingDoor.kt").exists())
        check("J1 tab drawable gone", !File(root, "project/res/drawable/ic_tab_marketing.xml").exists())

        check("J2 no marketing tool in the roster", "marketing" !in NovaBrains.ALL_TOOL_NAMES)
        check("J2 roster is 64, tail engines (vc218 §ENGINE-WIRING appended the engines door; marketing stays out per the leg above)",
            NovaBrains.ALL_TOOL_NAMES.size == 64 && NovaBrains.ALL_TOOL_NAMES.last() == "engines")
        check("J2 no marketing on the working seat",
            "marketing" !in NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.WORKING, false))
        val oaNames = (0 until NovaBrains.allOaTools().length()).map {
            NovaBrains.allOaTools().optJSONObject(it)?.optJSONObject("function")?.optString("name", "") ?: ""
        }
        check("J2 no marketing in the OA array", "marketing" !in oaNames, oaNames.size)

        val chat = File(src, "NovaChat.kt").readText(Charsets.UTF_8)
        check("J3 no marketing dispatch in chat", !chat.contains("\"marketing\" ->"))
        val registry = File(src, "NovaSlashRegistry.kt").readText(Charsets.UTF_8)
        check("J3 no marketing slash command", NovaSlashRegistry.bySlash("marketing") == null)
        check("J3 no marketing curation entry", !registry.contains("\"marketing\" to Meta"))
        val perms = File(src, "NovaAgentPerms.kt").readText(Charsets.UTF_8)
        check("J3 no marketing perms entry", !perms.contains("\"marketing\" to setOf"))
        val steps = File(src, "NovaStepsView.kt").readText(Charsets.UTF_8)
        check("J3 no marketing step label", !steps.contains("has(\"marketing\")"))

        check("J4 no marketing tab id", "marketing" !in NovaPanelLogic.TAB_IDS)
        check("J4 tab set is the six",
            NovaPanelLogic.TAB_IDS == listOf("chat", "ideas", "goals", "feeds", "book", "video"))

        // The Marketplace stands whole (named in the steer:
        // a different thing, NOT touched).
        check("J5 marketplace engine stands", File(src, "NovaMarketplace.kt").isFile)
        check("J5 search_marketplace tool stands", "search_marketplace" in NovaBrains.ALL_TOOL_NAMES)
        check("J5 skill_shelf tool stands", "skill_shelf" in NovaBrains.ALL_TOOL_NAMES)

        println("MARKETING-ABSENCE: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
