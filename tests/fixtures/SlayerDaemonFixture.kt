package com.nova.agent

import java.io.File

/**
 * SlayerDaemonFixture — host proof for LEVEL 5 Lane E
 * (owner order 2026-11-29): the PHANTOM PROCESS SLAYER
 * and the PROACTIVE DAEMON (her sentinel).
 *
 * What this fixture exercises END-TO-END on the host,
 * against the production classes build.sh produced:
 *  1. SLAYER CORE: the property table (namespace, keys,
 *     targets), the road table (which roads carry, and
 *     the named block on every road that does not), the
 *     state judgement over read-back values, the apply
 *     outcome lines (a claim only in the words the
 *     re-read earns), the status lines, and the
 *     walkthrough with its adb commands verbatim.
 *  2. WIRE DISCIPLINE: NovaDirectApi's CONFIG table is
 *     the slayer core's property table (same rows, same
 *     order); configIndex resolves both rows and refuses
 *     strangers; validConfigValue enforces the per-row
 *     discipline (int range, bool words, no free text,
 *     no control characters); the CONFIG op codes are
 *     the additive pair 16/17 and collide with no
 *     standing op.
 *  3. SENTINEL CORE: the ward table, the decision
 *     matrix (UP/UNKNOWN/NOT_STANDING → NONE; DOWN with
 *     budget → HEAL; DOWN with budget spent → one
 *     DEFECT; defect already logged → REST), the window
 *     pruning, and the watchdog fault/heal/defect lines
 *     per ward, composed through NovaWatchdogLog's own
 *     composeLine and carrying its standing kinds.
 *  4. SOURCE NEEDLES (the legs a host cannot run — the
 *     binder transact and the device_config exec live on
 *     the phone; these needles pin that the production
 *     sources carry the real road, and the lane report
 *     names the device legs as OWED, never as proven):
 *     the server forms `device_config put/get` argv from
 *     the CONFIG table alone and judges values through
 *     validConfigValue; the Link carries configPut /
 *     configGet helpers; the slayer glue reads and
 *     applies only through those helpers; the sentinel
 *     is hooked into NovaSelfHeal's periodic thread at
 *     both seams; the sentinel writes ONLY to the
 *     watchdog log (no chat append, no notification —
 *     the silence settlement).
 *
 * Usage: SlayerDaemonFixture <tempdir> <tree-root>
 */
object SlayerDaemonFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }

        val core = NovaPhantomSlayerCore

        // ---------- 1. SLAYER CORE ----------
        check("S1 namespace is activity_manager", core.NAMESPACE == "activity_manager")
        check(
            "S1 property table is the two named properties at target",
            core.PROPERTIES == listOf(
                "max_phantom_processes" to "2147483647",
                "settings_enable_monitor_phantom_procs" to "false"
            )
        )
        check(
            "S2 helper road carries",
            core.roadCarries(NovaPhantomSlayerCore.Road.HELPER)
        )
        check(
            "S2 computer road carries",
            core.roadCarries(NovaPhantomSlayerCore.Road.COMPUTER)
        )
        check(
            "S2 in-app road does NOT carry, block named",
            !core.roadCarries(NovaPhantomSlayerCore.Road.IN_APP) &&
                core.roadBlock(NovaPhantomSlayerCore.Road.IN_APP)
                    .contains("no grant gives an app")
        )
        check(
            "S2 linux road does NOT carry, block named",
            !core.roadCarries(NovaPhantomSlayerCore.Road.LINUX) &&
                core.roadBlock(NovaPhantomSlayerCore.Road.LINUX)
                    .contains("her own app identity")
        )
        check(
            "S2 hands road does NOT carry, block named",
            !core.roadCarries(NovaPhantomSlayerCore.Road.HANDS) &&
                core.roadBlock(NovaPhantomSlayerCore.Road.HANDS)
                    .contains("no hands road to a shell prompt")
        )
        check(
            "S2 carrying roads have no block text",
            core.roadBlock(NovaPhantomSlayerCore.Road.HELPER).isEmpty() &&
                core.roadBlock(NovaPhantomSlayerCore.Road.COMPUTER).isEmpty()
        )
        check(
            "S3 both at target = SET",
            core.stateOf("2147483647", "false") == NovaPhantomSlayerCore.State.SET
        )
        check(
            "S3 one at target = PARTIAL (max)",
            core.stateOf("2147483647", "true") == NovaPhantomSlayerCore.State.PARTIAL
        )
        check(
            "S3 one at target = PARTIAL (monitor)",
            core.stateOf("32", "false") == NovaPhantomSlayerCore.State.PARTIAL
        )
        check(
            "S3 defaults read = UNSET",
            core.stateOf("32", "true") == NovaPhantomSlayerCore.State.UNSET
        )
        check(
            "S3 store-never-set reads = UNSET, not unreadable",
            core.stateOf("null", "null") == NovaPhantomSlayerCore.State.UNSET
        )
        check(
            "S3 a failed read = UNREADABLE",
            core.stateOf(null, "false") == NovaPhantomSlayerCore.State.UNREADABLE &&
                core.stateOf("2147483647", null) == NovaPhantomSlayerCore.State.UNREADABLE &&
                core.stateOf(null, null) == NovaPhantomSlayerCore.State.UNREADABLE
        )
        check(
            "S4 SET outcome claims, judged words",
            core.applyOutcome(NovaPhantomSlayerCore.State.SET)
                .startsWith("OK: the phantom process slayer is set")
        )
        check(
            "S4 UNSET outcome claims nothing landed",
            core.applyOutcome(NovaPhantomSlayerCore.State.UNSET)
                .contains("the change did not take on this phone")
        )
        check(
            "S4 UNREADABLE outcome claims nothing at all",
            core.applyOutcome(NovaPhantomSlayerCore.State.UNREADABLE)
                .contains("nothing is claimed")
        )
        check(
            "S5 walkthrough carries both adb commands verbatim",
            core.walkthroughText().contains(
                "adb shell device_config put activity_manager max_phantom_processes 2147483647"
            ) && core.walkthroughText().contains(
                "adb shell device_config put activity_manager settings_enable_monitor_phantom_procs false"
            )
        )
        check(
            "S5 walkthrough carries both undo commands verbatim",
            core.walkthroughText().contains(
                "adb shell device_config delete activity_manager max_phantom_processes"
            ) && core.walkthroughText().contains(
                "adb shell device_config delete activity_manager settings_enable_monitor_phantom_procs"
            )
        )
        check(
            "S5 walkthrough names the in-app honesty",
            core.walkthroughText().contains("no app can write it from inside")
        )

        // ---------- 2. WIRE DISCIPLINE ----------
        check(
            "W1 CONFIG table mirrors the slayer property table",
            NovaDirectApi.CONFIG.size == core.PROPERTIES.size &&
                core.PROPERTIES.withIndex().all { (i, p) ->
                    NovaDirectApi.CONFIG[i][0] == core.NAMESPACE &&
                        NovaDirectApi.CONFIG[i][1] == p.first
                }
        )
        check(
            "W1 configIndex resolves both rows",
            NovaDirectApi.configIndex("activity_manager", "max_phantom_processes") == 0 &&
                NovaDirectApi.configIndex(
                    "activity_manager", "settings_enable_monitor_phantom_procs"
                ) == 1
        )
        check(
            "W1 configIndex refuses strangers",
            NovaDirectApi.configIndex("activity_manager", "anything_else") == -1 &&
                NovaDirectApi.configIndex("global", "max_phantom_processes") == -1 &&
                NovaDirectApi.configIndex(null, "max_phantom_processes") == -1
        )
        check(
            "W2 int row takes the target and sane values",
            NovaDirectApi.validConfigValue(0, "2147483647") &&
                NovaDirectApi.validConfigValue(0, "32") &&
                NovaDirectApi.validConfigValue(0, "1")
        )
        check(
            "W2 int row refuses out-of-range and free text",
            !NovaDirectApi.validConfigValue(0, "0") &&
                !NovaDirectApi.validConfigValue(0, "2147483648") &&
                !NovaDirectApi.validConfigValue(0, "-5") &&
                !NovaDirectApi.validConfigValue(0, "unlimited") &&
                !NovaDirectApi.validConfigValue(0, "32; rm -rf /") &&
                !NovaDirectApi.validConfigValue(0, "")
        )
        check(
            "W2 bool row takes only the two words",
            NovaDirectApi.validConfigValue(1, "true") &&
                NovaDirectApi.validConfigValue(1, "false") &&
                !NovaDirectApi.validConfigValue(1, "0") &&
                !NovaDirectApi.validConfigValue(1, "off") &&
                !NovaDirectApi.validConfigValue(1, "TRUE")
        )
        check(
            "W2 bad index and null refused",
            !NovaDirectApi.validConfigValue(-1, "32") &&
                !NovaDirectApi.validConfigValue(2, "32") &&
                !NovaDirectApi.validConfigValue(0, null)
        )
        check(
            "W3 op codes are the additive pair, no collision",
            NovaDirectApi.CONFIG_PUT == 16 && NovaDirectApi.CONFIG_GET == 17 &&
                NovaDirectApi.CONFIG_PUT != NovaDirectApi.SETTING_PUT &&
                NovaDirectApi.CONFIG_GET != NovaDirectApi.SETTING_GET &&
                NovaDirectApi.CONFIG_PUT != NovaDirectApi.DEVICEIDLE_ADD
        )

        // ---------- 3. SENTINEL CORE ----------
        val sc = NovaSentinelCore
        check(
            "D1 ward table is linux, helper, phantom",
            sc.WARDS == listOf("linux", "helper", "phantom")
        )
        check(
            "D2 UP earns no action",
            sc.decide(NovaSentinelCore.Health.UP, 0, false) == NovaSentinelCore.Action.NONE
        )
        check(
            "D2 UNKNOWN earns no action (a closed road is not a fault)",
            sc.decide(NovaSentinelCore.Health.UNKNOWN, 0, false) == NovaSentinelCore.Action.NONE
        )
        check(
            "D2 NOT_STANDING earns no action",
            sc.decide(NovaSentinelCore.Health.NOT_STANDING, 0, false) ==
                NovaSentinelCore.Action.NONE
        )
        check(
            "D2 DOWN with budget heals",
            sc.decide(NovaSentinelCore.Health.DOWN, 0, false) == NovaSentinelCore.Action.HEAL &&
                sc.decide(
                    NovaSentinelCore.Health.DOWN, sc.MAX_HEALS_PER_WINDOW - 1, false
                ) == NovaSentinelCore.Action.HEAL
        )
        check(
            "D2 DOWN with budget spent earns the one defect",
            sc.decide(
                NovaSentinelCore.Health.DOWN, sc.MAX_HEALS_PER_WINDOW, false
            ) == NovaSentinelCore.Action.DEFECT
        )
        check(
            "D2 defect already logged earns rest, not a second entry",
            sc.decide(
                NovaSentinelCore.Health.DOWN, sc.MAX_HEALS_PER_WINDOW, true
            ) == NovaSentinelCore.Action.REST &&
                sc.decide(
                    NovaSentinelCore.Health.DOWN, sc.MAX_HEALS_PER_WINDOW + 5, true
                ) == NovaSentinelCore.Action.REST
        )
        val now = 1_700_000_000_000L
        check(
            "D3 window pruning keeps only the live stamps, sorted",
            sc.pruneWindow(
                listOf(now - sc.WINDOW_MS - 1, now - 1_000, now - sc.WINDOW_MS + 1, now + 5_000),
                now
            ) == listOf(now - sc.WINDOW_MS + 1, now - 1_000)
        )
        check(
            "D4 every ward has fault, heal and defect lines",
            sc.WARDS.all { w ->
                sc.faultLine(w).isNotEmpty() && sc.healLine(w).isNotEmpty() &&
                    sc.defectLine(w).isNotEmpty()
            }
        )
        check(
            "D4 defect lines name the spent budget",
            sc.WARDS.all { w -> sc.defectLine(w).contains("budget") }
        )
        check(
            "D5 watchdog lines compose through the log's own composer",
            NovaWatchdogLog.composeLine(
                sc.faultLine(sc.WARD_LINUX), sc.healLine(sc.WARD_LINUX), "sentinel · ward linux"
            ) == "${sc.faultLine(sc.WARD_LINUX)} · ${sc.healLine(sc.WARD_LINUX)} · sentinel · ward linux"
        )
        check(
            "D5 the kinds the sentinel writes are the log's standing kinds",
            NovaWatchdogLog.KIND_HEALED == "selfwatch-healed" &&
                NovaWatchdogLog.KIND_DEFECT == "selfwatch-defect"
        )

        // ---------- 4. SOURCE NEEDLES ----------
        val server = src("NovaDirectServer.java")
        check(
            "N1 server runs device_config put/get from the CONFIG table",
            server.contains("\"device_config\", \"put\"") &&
                server.contains("\"device_config\", \"get\"") &&
                server.contains("NovaDirectApi.CONFIG[configIndex]")
        )
        check(
            "N1 server judges values through validConfigValue before running",
            server.contains("NovaDirectApi.validConfigValue(configIndex, value)")
        )
        check(
            "N1 server dispatches both CONFIG ops",
            server.contains("case NovaDirectApi.CONFIG_PUT") &&
                server.contains("case NovaDirectApi.CONFIG_GET")
        )
        val link = src("NovaDirectLink.java")
        check(
            "N2 link carries the config put/get helpers",
            link.contains("helperConfigPutIfUp") && link.contains("helperConfigGetIfUp") &&
                link.contains("NovaDirectApi.configPut") &&
                link.contains("NovaDirectApi.configGet")
        )
        val slayer = src("NovaPhantomSlayer.kt")
        check(
            "N3 slayer glue travels only the helper road",
            slayer.contains("NovaDirectLink.helperConfigGetIfUp") &&
                slayer.contains("NovaDirectLink.helperConfigPutIfUp") &&
                !slayer.contains("Settings.Config") &&
                !slayer.contains("Settings.Global.putInt")
        )
        val heal = src("NovaSelfHeal.kt")
        check(
            "N4 sentinel hooked at both periodic seams",
            heal.contains("NovaSentinel.tick(appCtx, \"selfheal-start\")") &&
                heal.contains("NovaSentinel.tick(appCtx, \"selfheal-periodic\")")
        )
        val sentinel = src("NovaSentinel.kt")
        check(
            "N5 sentinel writes only to the watchdog log — no chat, no notification",
            sentinel.contains("NovaWatchdogLog.record") &&
                !sentinel.contains("appendMessage") &&
                !sentinel.contains("postAlert") &&
                !sentinel.contains("NotificationManager")
        )
        check(
            "N5 sentinel wards ride the standing roads",
            sentinel.contains("NovaLinux.execProbe") &&
                sentinel.contains("NovaDirectLink.ensureStarted") &&
                sentinel.contains("NovaPhantomSlayer.applyViaHelper")
        )

        println("SlayerDaemonFixture: $checks checks, $failures failures")
        if (failures == 0) {
            println("ALL PASS")
        } else {
            println("FAILURES: $failures")
            kotlin.system.exitProcess(1)
        }
    }
}
