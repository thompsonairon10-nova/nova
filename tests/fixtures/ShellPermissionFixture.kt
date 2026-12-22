package com.nova.agent

import java.io.File
import kotlin.system.exitProcess

/**
 * ShellPermissionFixture — the shell permission door and the
 * build-door gate, MODERNIZED 2026-12-22 to the current tree.
 *
 * Evolution of record (4463f5e, 2026-12-18: "Remove shell
 * permission card and gate"): the shell permission SWITCH left
 * whole — no SHELL_SCRIPTS id rides NovaGateSwitches (the store
 * governs the money lock alone), no Shell permission card stands
 * on the Permissions page, and the build doors run ungated.
 * The gate's removal is its owner's simplification: the shell
 * roads stand behind their other named walls (the approvals
 * gate, the rooted permission, ADB connectivity), and no shell
 * launch waits on a switch card. The former gate assertions
 * stand below as RETIREMENT PINS; the ACTIVE seams keep real
 * coverage: the lastSendRefusal channel stands (named failures
 * surface, never swallowed) and the Permissions page's rooted
 * permission section stands before the blocker narration.
 *
 * Usage: ShellPermissionFixture <tempdir> <tree-root>
 */
object ShellPermissionFixture {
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
        val dir = File(args[0])
        val tree = File(args[1])
        NovaStore.init(dir)

        println("== the door ==")
        val settings = src(tree, "project/src/com/nova/agent/NovaSettings.kt")
        val rootedIdx = settings.indexOf("NovaScreens.section(act, inner, \"Her rooted permission\")")
        val blockerIdx = settings.indexOf("NovaScreens.section(act, inner, \"Blocker narration\")")
        ok(rootedIdx >= 0, "the Her rooted permission section stands")
        // (owner, 2026-12-13: the Blockers tab is removed from chat
        // narration — blocker events live in their own record, never
        // narrated in chat; the narration section is gone.)
        ok(blockerIdx == -1,
            "no Blocker narration section stands (the tab removed, 2026-12-13)")
        ok(!settings.contains("Shell permission") &&
            !settings.contains("NovaGateSwitches.standing(NovaGateSwitchesCore.SHELL_SCRIPTS"),
            "no Shell permission card stands on the page (4463f5e)")

        println("== the gate is retired ==")
        val switches = src(tree, "project/src/com/nova/agent/NovaGateSwitches.kt")
        val fieldNames = NovaGateSwitchesCore::class.java.declaredFields.map { it.name }.toSet()
        ok(!fieldNames.contains("SHELL_SCRIPTS") && !switches.contains("SHELL_SCRIPTS"),
            "no SHELL_SCRIPTS id rides the switch store (4463f5e)")
        val linux = src(tree, "project/src/com/nova/agent/NovaLinux.kt")
        ok(!linux.contains("NovaGateSwitchesCore.SHELL_SCRIPTS") &&
            !linux.contains("SHELL_REFUSAL_LINE"),
            "the build doors carry no shell gate seam (4463f5e)")

        println("== the seams that survive ==")
        ok(linux.contains("lastSendRefusal"),
            "the named-refusal channel stands on NovaLinux (failures surface, never swallowed)")
        val doors = src(tree, "project/src/com/nova/agent/NovaChatDoors.kt")
        ok(doors.contains("NovaLinux.lastSendRefusal"),
            "the chat door surfaces the named refusal (never swallowed)")
        // The store's census stands untouched: the money lock is its
        // one governed id, no account-lock id, no shell id.
        ok(NovaGateSwitchesCore.IDS == listOf(NovaGateSwitchesCore.MONEY_LOCK),
            "the switch store governs the money lock alone")

        println("ShellPermissionFixture: $checks checks, $failures failures")
        if (failures > 0) exitProcess(1)
    }
}
