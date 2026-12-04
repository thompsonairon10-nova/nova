package com.nova.agent

import java.io.File
import kotlin.system.exitProcess

/**
 * vc225 (build 34) — LEG 6 call settings fixture
 * (bundle call-runtime/INTEGRATION.md: call settings
 * modes; "do not display a mode as active until
 * verified").
 *
 * Proves:
 *  - the six modes are exactly Off, Unknown callers,
 *    Busy, All forwarded calls, VIP bypass, manual;
 *  - NO mode is active until it is verified — the stored
 *    preference never reads as active on its own;
 *  - a stored unknown value falls back to Off;
 *  - the settings surface lists the modes and says
 *    plainly that nothing is active (source shape).
 *
 * Usage: CallSettingsFixture <tempdir> <laneRoot>
 */
object CallSettingsFixture {
    private var checks = 0
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) println("PASS $name") else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val lane = File(args[1])

        check(
            "settings.six-modes",
            NovaCallHandling.MODES == listOf("off", "unknown", "busy", "all", "vip", "manual")
        )
        check("settings.label-off", NovaCallHandling.modeLabel("off") == "Off")
        check("settings.label-unknown", NovaCallHandling.modeLabel("unknown") == "Unknown callers")
        check("settings.label-busy", NovaCallHandling.modeLabel("busy") == "Busy")
        check("settings.label-all", NovaCallHandling.modeLabel("all") == "All forwarded calls")
        check("settings.label-vip", NovaCallHandling.modeLabel("vip") == "VIP bypass")
        check("settings.label-manual", NovaCallHandling.modeLabel("manual") == "Manual")
        // No mode is active until verified — every stored
        // value reads as null while unverified.
        for (mode in NovaCallHandling.MODES) {
            check("settings.none-active-unverified-$mode", NovaCallHandling.activeMode(mode, false) == null)
            check("settings.cannot-activate-unverified-$mode", !NovaCallHandling.canActivate(mode, false))
        }
        check("settings.active-when-verified", NovaCallHandling.activeMode("busy", true) == "busy")
        check("settings.can-activate-verified", NovaCallHandling.canActivate("vip", true))
        check("settings.unknown-stored-off", NovaCallHandling.storedOrOff("bogus") == "off")
        check("settings.stored-kept", NovaCallHandling.storedOrOff("all") == "all")

        // ---------- source shape: the surface says it plainly ----------
        val srcDir = File(lane, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        val voicesSrc = src("NovaSettingsVoices.kt")
        check("settings.surface-section", voicesSrc.contains("Call handling"))
        check("settings.surface-lists-modes", voicesSrc.contains("NovaCallHandling.MODES"))
        check("settings.surface-not-active", voicesSrc.contains("No call-handling mode is active"))
        check("settings.surface-gated", voicesSrc.contains("NovaCallHandling.activeMode"))
        check("settings.surface-loopback-toggle", voicesSrc.contains("Live self-test (loopback)"))
        check("settings.live-backend-limit-stated", voicesSrc.contains("no bundled native WebRTC engine") && voicesSrc.contains("private live backend cannot be paired from Settings"))

        println("CallSettingsFixture: $checks checks, $failures failures")
        if (failures > 0) exitProcess(1)
    }
}
