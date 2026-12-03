package com.nova.agent

import java.io.File
import kotlin.system.exitProcess

/**
 * BUILD 31 §SHELL-PERMISSION fixture (owner's tap,
 * 2026-12-02 23:18 EST: "Yes — Shell permission door
 * in 31"): the standing grant for her launching and
 * running shell SCRIPT FILES through her Linux — the
 * full-path launch road (the apk-build.sh road).
 *
 * Pins:
 *  THE DOOR (source pins over NovaSettings.kt, args[1]):
 *   - a "Shell permission" section stands on the
 *     Permissions page, immediately after the "Her
 *     rooted permission" section and before "Blocker
 *     narration";
 *   - its switch card reads/writes the shared store
 *     (NovaGateSwitches SHELL_SCRIPTS).
 *  THE DEFAULT IS TODAY'S BEHAVIOUR:
 *   - a fresh store reads the shell gate STANDING —
 *     script launches proceed exactly as shipped.
 *  THE SEAM (NovaLinux, source pins):
 *   - both build doors (submitBuild + submitApkRoadBuild)
 *     check the switch's standing before anything runs;
 *   - a stood-down launch sets the named refusal
 *     (NovaGateSwitchesCore.SHELL_REFUSAL_LINE) and the
 *     chat door surfaces it (NovaChatDoors reads
 *     NovaLinux.lastSendRefusal) — never silent, never
 *     a fake run;
 *   - her built-in Linux steps are NOT under it: the
 *     terminal road carries no SHELL_SCRIPTS check.
 *  THE FLIP:
 *   - his flip writes through the shared store at once;
 *     stood down, the standing reads false everywhere.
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
        val shellIdx = settings.indexOf("NovaScreens.section(act, inner, \"Shell permission\")")
        val blockerIdx = settings.indexOf("NovaScreens.section(act, inner, \"Blocker narration\")")
        ok(rootedIdx >= 0, "the Her rooted permission section stands")
        ok(shellIdx > rootedIdx, "the Shell permission section stands after Her rooted permission")
        ok(blockerIdx > shellIdx, "the Shell permission section stands before Blocker narration")
        ok(settings.contains("NovaGateSwitches.standing(NovaGateSwitchesCore.SHELL_SCRIPTS)"),
            "the door's switch reads the shared store")
        ok(settings.contains("NovaGateSwitches.setStanding(NovaGateSwitchesCore.SHELL_SCRIPTS, on)"),
            "the door's switch writes the shared store")

        println("== the default is today's behaviour ==")
        ok(NovaGateSwitches.standing(NovaGateSwitchesCore.SHELL_SCRIPTS),
            "a fresh store reads the shell gate STANDING (launches proceed as shipped)")
        ok(NovaGateSwitchesCore.standing(null, NovaGateSwitchesCore.SHELL_SCRIPTS),
            "the pure core reads standing on an absent record")
        ok(NovaGateSwitchesCore.SHELL_REFUSAL_LINE.contains("Shell permission is off"),
            "the refusal names the switch, in words")

        println("== the seam ==")
        val linux = src(tree, "project/src/com/nova/agent/NovaLinux.kt")
        val seamCount = linux.split("NovaGateSwitches.standing(NovaGateSwitchesCore.SHELL_SCRIPTS)").size - 1
        ok(seamCount >= 2, "both build doors check the switch before anything runs (seams: $seamCount)")
        ok(linux.contains("lastSendRefusal = NovaGateSwitchesCore.SHELL_REFUSAL_LINE"),
            "a stood-down launch sets the named refusal")
        val doors = src(tree, "project/src/com/nova/agent/NovaChatDoors.kt")
        ok(doors.contains("NovaLinux.lastSendRefusal"),
            "the chat door surfaces the named refusal (never swallowed)")

        println("== the flip ==")
        NovaGateSwitches.setStanding(NovaGateSwitchesCore.SHELL_SCRIPTS, false)
        ok(!NovaGateSwitches.standing(NovaGateSwitchesCore.SHELL_SCRIPTS),
            "stood down by his flip, the standing reads off")
        NovaGateSwitches.setStanding(NovaGateSwitchesCore.SHELL_SCRIPTS, true)
        ok(NovaGateSwitches.standing(NovaGateSwitchesCore.SHELL_SCRIPTS),
            "flipped back, the standing reads on")

        println("ShellPermissionFixture: $checks checks, $failures failures")
        if (failures > 0) exitProcess(1)
    }
}
