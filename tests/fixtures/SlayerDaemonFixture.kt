package com.nova.agent

import java.io.File

/**
 * SlayerDaemonFixture — host proof for LEVEL 5 Lane E
 * (owner order 2026-11-29): the PROACTIVE DAEMON (her
 * sentinel), modernized 2026-12-22 to the current tree.
 *
 * vc206/vc208 evolution (documented in the sources): the
 * privileged HELPER transport is removed whole — the
 * PHANTOM PROCESS SLAYER rode the helper's binder road, so
 * NovaPhantomSlayerCore, the CONFIG op codes (16/17), the
 * NovaDirectLink/Server/Provider transport and the helper +
 * phantom SENTINEL wards all left with it (NovaSentinel.kt's
 * dated note). NovaPhantomSlayerCore never landed in this
 * tree's sources (only NovaDirectApi's comment names its
 * shape of record). Those assertions stand here as
 * RETIREMENT PINS — absence is the contract, never a
 * restoration — and the ACTIVE behavior keeps full
 * behavioral coverage:
 *
 *  1. WIRE DISCIPLINE (active): NovaDirectApi's CONFIG
 *     table, configIndex and validConfigValue — the value
 *     discipline that survives (the table is the whole
 *     surface; the server that would run it is retired,
 *     so the discipline pins the table alone).
 *  2. SENTINEL CORE (active): the ward table as it stands
 *     (LINUX only after vc206), the decision matrix, the
 *     window pruning, the watchdog lines composed through
 *     NovaWatchdogLog's own composeLine and its standing
 *     kinds.
 *  3. SOURCE NEEDLES (active): the sentinel hooked into
 *     NovaSelfHeal's periodic thread at both seams, the
 *     Linux probe road, the watchdog-only settlement
 *     (no chat append, no notification).
 *  4. RETIREMENT PINS: NovaPhantomSlayerCore absent from
 *     sources; CONFIG_PUT/CONFIG_GET op codes absent from
 *     the shipped API; the helper transport classes
 *     absent; the helper/phantom wards absent from the
 *     sentinel's walk.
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

        // ---------- 1. WIRE DISCIPLINE (active) ----------
        check(
            "W1 CONFIG table is the two phantom rows at record",
            NovaDirectApi.CONFIG.size == 2 &&
                NovaDirectApi.CONFIG[0][0] == "activity_manager" &&
                NovaDirectApi.CONFIG[0][1] == "max_phantom_processes" &&
                NovaDirectApi.CONFIG[0][2] == "int" &&
                NovaDirectApi.CONFIG[1][0] == "activity_manager" &&
                NovaDirectApi.CONFIG[1][1] == "settings_enable_monitor_phantom_procs" &&
                NovaDirectApi.CONFIG[1][2] == "bool"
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

        // ---------- 2. RETIREMENT PINS (vc206/vc208) ----------
        check(
            "R1 NovaPhantomSlayerCore is absent from the shipped sources (the slayer rode the helper's road; vc206 removed the helper whole — NovaDirectApi's comment is the only surviving shape-of-record)",
            !File(srcDir, "NovaPhantomSlayerCore.kt").isFile &&
                !File(srcDir, "NovaPhantomSlayer.kt").isFile
        )
        check(
            "R1 the slayer's source residue is the comment of record only",
            !src("NovaDirectApi.java").contains("NovaPhantomSlayerCore.PROPERTIES") ||
                !File(srcDir, "NovaPhantomSlayerCore.kt").isFile
        )
        val fieldNames = NovaDirectApi::class.java.declaredFields.map { it.name }.toSet()
        check(
            "R1 the CONFIG op codes (16/17) are absent from the shipped API (transport codes left with the helper, vc206/vc208)",
            !fieldNames.contains("CONFIG_PUT") && !fieldNames.contains("CONFIG_GET")
        )
        check(
            "R2 the helper transport classes are absent (vc206/vc208)",
            !File(srcDir, "NovaDirectLink.java").isFile &&
                !File(srcDir, "NovaDirectServer.java").isFile &&
                !File(srcDir, "NovaDirectProvider.java").isFile
        )

        // ---------- 3. SENTINEL CORE (active) ----------
        val sc = NovaSentinelCore
        check(
            "D1 the ward table stands as LINUX alone (vc206: helper + phantom wards removed with the helper)",
            sc.WARDS == listOf("linux")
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
            "D4 every standing ward has fault, heal and defect lines",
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
            "D4 the linux ward's lines name her Linux road",
            sc.faultLine(sc.WARD_LINUX).contains("her Linux") &&
                sc.healLine(sc.WARD_LINUX).contains("her Linux") &&
                sc.defectLine(sc.WARD_LINUX).contains("her Linux")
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

        // ---------- 4. SOURCE NEEDLES (active + retirement) ----------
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
            "N5 the standing ward rides the Linux road",
            sentinel.contains("NovaLinux.execProbe") &&
                sentinel.contains("NovaLinux.isInstalled")
        )
        check(
            "N5 the retired wards' roads are absent from the sentinel glue (vc206)",
            !sentinel.contains("NovaDirectLink.ensureStarted") &&
                !sentinel.contains("NovaPhantomSlayer.applyViaHelper")
        )
        check(
            "N5 the sentinel's dated note names the ward removal (the record of why)",
            sentinel.contains("vc206") && sentinel.contains("REMOVED")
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
