package com.nova.agent

import java.io.File

// VC210 AMENDMENT — "HER ROOTED PERMISSION" SECTION BACK
// fixture (owner's order 2026-11-30 15:58 EST: "Add it
// back").
//
// What stands proven here:
//   - the section stands on the Permissions page, in the
//     place the restoration put it: inside
//     permissionsPage, after the hands grant card and
//     before the Blocker narration section — exactly one
//     such section in NovaSettings;
//   - its form is the vc205 form (the last standing form,
//     byte-identical there to vc203): the live pill over
//     NovaSecureSettings.held(), the core's state
//     sentence, "How it lands on her" + the walkthrough
//     steps, and the Bluetooth road line + ask button
//     inside the same card;
//   - the controls wire to the REAL grant machinery (the
//     live cores answer here, not just the surface text):
//     the same NovaSecureSettingsCore /
//     NovaBluetoothAdapterCore the chat door reads;
//   - one power, two doors: the chat door ("show me the
//     grant") still stands in NovaChatDoors and reads the
//     same core; the two build-116 reworded strings stand
//     unchanged;
//   - the Settings category census is unmoved: 20, with
//     Permissions among them.
//
// Usage: GrantSectionFixture <tempdir> <tree-root>

object GrantSectionFixture {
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
        val srcDir = File(root, "project/src/com/nova/agent")
        val settings = File(srcDir, "NovaSettings.kt").readText()
        val doors = File(srcDir, "NovaChatDoors.kt").readText()
        val secure = File(srcDir, "NovaSecureSettings.kt").readText()
        val bt = File(srcDir, "NovaBluetoothAdapter.kt").readText()

        // ---------- census unmoved ----------
        val keys = NovaSettings.CATEGORIES.map { it.key }
        check("cats.count-20", keys.size == 20, keys.size)
        check("cats.permissions-stands", "permissions" in keys, keys.toString())
        check("cats.title-permissions", NovaSettings.pageTitle("permissions") == "Permissions",
            NovaSettings.pageTitle("permissions"))

        // ---------- the section stands, once, in its place ----------
        val sectionCall = "NovaScreens.section(act, inner, \"Her rooted permission\")"
        check("section.exactly-once", settings.split(sectionCall).size - 1 == 1,
            settings.split(sectionCall).size - 1)
        val idxPage = settings.indexOf("fun permissionsPage")
        val idxHands = settings.indexOf("handsGrantCard(act, inner)", idxPage)
        val idxSection = settings.indexOf(sectionCall)
        val idxBlocker = settings.indexOf("\"Blocker narration\"", idxPage)
        check("section.inside-permissions-page",
            idxPage >= 0 && idxSection > idxPage, "$idxPage/$idxSection")
        check("section.after-hands-grant-card",
            idxHands >= 0 && idxSection > idxHands, "$idxHands/$idxSection")
        check("section.before-blocker-narration",
            idxBlocker >= 0 && idxSection < idxBlocker, "$idxSection/$idxBlocker")

        // ---------- the vc205 form, line for line ----------
        check("form.card-head", settings.contains("\"Settings write (rooted)\""))
        check("form.state-read-live", settings.contains("NovaSecureSettings.held()"))
        check("form.pill-from-core",
            settings.contains("NovaSecureSettingsCore.settingsPill(true)") &&
                settings.contains("NovaSecureSettingsCore.settingsPill(false)"))
        check("form.sentence-from-core",
            settings.contains("NovaSecureSettingsCore.settingsSentence(grantHeld)"))
        check("form.walkthrough-head", settings.contains("\"How it lands on her\""))
        check("form.walkthrough-steps",
            settings.contains("for (step in NovaSecureSettingsCore.WALKTHROUGH_STEPS)"))
        check("form.bt-head", settings.contains("\"Bluetooth's direct road\""))
        check("form.bt-road-read-live", settings.contains("NovaBluetoothAdapter.road()"))
        check("form.bt-line-from-core",
            settings.contains("NovaBluetoothAdapterCore.settingsRoadLine(btRoad)"))
        check("form.bt-ask-gated",
            settings.contains("if (btRoad == NovaBluetoothAdapterCore.Road.GRANT_NEEDED)"))
        check("form.bt-ask-label",
            settings.contains("NovaBluetoothAdapterCore.SETTINGS_ASK_LABEL"))
        check("form.bt-ask-wires", settings.contains("NovaBluetoothAdapter.askGrant()"))

        // ---------- the machinery is real, and it answers ----------
        check("core.permission-is-write-secure-settings",
            NovaSecureSettingsCore.PERMISSION == "android.permission.WRITE_SECURE_SETTINGS",
            NovaSecureSettingsCore.PERMISSION)
        check("core.pill-held", NovaSecureSettingsCore.settingsPill(true) == "HELD",
            NovaSecureSettingsCore.settingsPill(true))
        check("core.pill-not-yet", NovaSecureSettingsCore.settingsPill(false) == "NOT YET GRANTED",
            NovaSecureSettingsCore.settingsPill(false))
        check("core.sentence-held",
            NovaSecureSettingsCore.settingsSentence(true).contains("is granted"),
            NovaSecureSettingsCore.settingsSentence(true))
        check("core.sentence-not-yet",
            NovaSecureSettingsCore.settingsSentence(false).contains("Not granted yet"),
            NovaSecureSettingsCore.settingsSentence(false))
        check("core.walkthrough-six-steps", NovaSecureSettingsCore.WALKTHROUGH_STEPS.size == 6,
            NovaSecureSettingsCore.WALKTHROUGH_STEPS.size)
        check("core.walkthrough-names-the-permission",
            NovaSecureSettingsCore.WALKTHROUGH_STEPS.any { it.contains("WRITE_SECURE_SETTINGS") })
        check("core.walkthrough-text-is-the-steps-joined",
            NovaSecureSettingsCore.walkthroughText() ==
                NovaSecureSettingsCore.WALKTHROUGH_STEPS.joinToString("\n\n"))
        check("bt.road-gate-at-31",
            NovaBluetoothAdapterCore.roadFor(35, false) == NovaBluetoothAdapterCore.Road.GRANT_NEEDED &&
                NovaBluetoothAdapterCore.roadFor(35, true) == NovaBluetoothAdapterCore.Road.READY &&
                NovaBluetoothAdapterCore.roadFor(28, false) == NovaBluetoothAdapterCore.Road.READY)
        check("bt.line-ready",
            NovaBluetoothAdapterCore.settingsRoadLine(NovaBluetoothAdapterCore.Road.READY)
                .contains("stands ready"),
            NovaBluetoothAdapterCore.settingsRoadLine(NovaBluetoothAdapterCore.Road.READY))
        check("bt.line-grant-needed",
            NovaBluetoothAdapterCore.settingsRoadLine(NovaBluetoothAdapterCore.Road.GRANT_NEEDED)
                .contains("needs the Bluetooth permission first"),
            NovaBluetoothAdapterCore.settingsRoadLine(NovaBluetoothAdapterCore.Road.GRANT_NEEDED))
        check("bt.ask-label", NovaBluetoothAdapterCore.SETTINGS_ASK_LABEL ==
            "Ask for the Bluetooth permission", NovaBluetoothAdapterCore.SETTINGS_ASK_LABEL)

        // ---------- one power, two doors ----------
        check("door.chat-door-stands", doors.contains("low == \"show me the grant\""))
        check("door.chat-door-reads-the-state", doors.contains("NovaSecureSettings.held()"))
        check("door.chat-door-reads-the-same-text",
            doors.contains("NovaSecureSettingsCore.walkthroughText()"))

        // ---------- the build-116 strings stand unchanged ----------
        check("strings.secure-settings-names-the-chat-door",
            secure.contains("Say \\\"show me the grant\\\" and I'll walk you through the one-time grant"))
        check("strings.bluetooth-names-the-chat-door",
            bt.contains("Say \\\"show me the grant\\\"") &&
                bt.contains("the walkthrough there names this road's state and carries the ask"))

        println("GRANT-SECTION: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
