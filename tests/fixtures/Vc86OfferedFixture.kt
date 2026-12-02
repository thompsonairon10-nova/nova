package com.nova.agent

import java.io.File

/**
 * Vc86OfferedFixture — host proof for the vc86 wiring (coordinator):
 * the nine new phone tools are actually OFFERED to the brain and
 * actually DISPATCHED — the closed loop the build exists to close
 * (the defect of record: Nova told the owner "I don't have
 * Messenger tools" while the hands sat unused in the bridge).
 *
 *  (a) every new tool's schema builder, in BOTH provider shapes,
 *      produces its tool name (the builders are the exact objects
 *      NovaBrains' arrays carry);
 *  (b) NovaBrains.kt source carries each builder call in BOTH its
 *      OpenAI arrays and BOTH its Google arrays (2 sites each —
 *      the chat + streaming request builders);
 *  (c) NovaChat.kt source carries a dispatch branch for every new
 *      tool name in executeTool, and the unknown-tool refusal text
 *      names the full offered set;
 *  (d) the inherited tools (phone_batch / google_workspace /
 *      consult_self / download_file) are still wired — nothing the
 *      base offered was dropped to make room.
 *
 * Source scans are the SelfKnow/SelfHeal fixture pattern: the
 * request-body assembly itself runs only against a live provider,
 * so the host proves the wiring text the shipped compiler will
 * compile, plus the live builder objects behind it.
 *
 * Usage: Vc86OfferedFixture <project-src-dir>
 */
object Vc86OfferedFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else {
            failures++
            println("FAIL $name")
        }
    }

    private fun oaName(tool: org.json.JSONObject): String =
        tool.optJSONObject("function")?.optString("name", "") ?: ""

    private fun gName(tool: org.json.JSONObject): String = tool.optString("name", "")

    private fun countOccurrences(text: String, needle: String): Int {
        var n = 0
        var i = 0
        while (true) {
            val j = text.indexOf(needle, i)
            if (j < 0) return n
            n++
            i = j + needle.length
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val srcDir = File(args[0])
        val brains = File(srcDir, "com/nova/agent/NovaBrains.kt").readText()
        val chat = File(srcDir, "com/nova/agent/NovaChat.kt").readText()
        val doors = File(srcDir, "com/nova/agent/NovaChatDoors.kt").readText()

        // ---------- (a) builder objects carry the names ----------
        val oaNames = listOf(
            oaName(NovaMessenger.toolOaMessenger()),
            oaName(NovaPhoneTools.toolOaSms()),
            oaName(NovaPhoneTools.toolOaCallPhone()),
            oaName(NovaPhoneTools.toolOaContacts()),
            oaName(NovaPhoneTools.toolOaDeviceCalendar()),
            oaName(NovaPhoneTools.toolOaNotifications()),
            oaName(NovaPhoneTools.toolOaPhoneSettings()),
            oaName(NovaPhoneTools.toolOaApps()),
            oaName(NovaPhoneTools.toolOaDeviceFiles())
        )
        val gNames = listOf(
            gName(NovaMessenger.toolGMessenger()),
            gName(NovaPhoneTools.toolGSms()),
            gName(NovaPhoneTools.toolGCallPhone()),
            gName(NovaPhoneTools.toolGContacts()),
            gName(NovaPhoneTools.toolGDeviceCalendar()),
            gName(NovaPhoneTools.toolGNotifications()),
            gName(NovaPhoneTools.toolGPhoneSettings()),
            gName(NovaPhoneTools.toolGApps()),
            gName(NovaPhoneTools.toolGDeviceFiles())
        )
        val expected = listOf(
            "messenger", "sms", "call_phone", "contacts", "device_calendar",
            "notifications", "phone_settings", "apps", "device_files"
        )
        check("a.oa-builder-names", oaNames == expected)
        check("a.g-builder-names", gNames == expected)

        // ---------- (b) NovaBrains arrays carry every builder ----------
        val oaBuilders = listOf(
            "NovaMessenger.toolOaMessenger()", "NovaPhoneTools.toolOaSms()",
            "NovaPhoneTools.toolOaCallPhone()", "NovaPhoneTools.toolOaContacts()",
            "NovaPhoneTools.toolOaDeviceCalendar()", "NovaPhoneTools.toolOaNotifications()",
            "NovaPhoneTools.toolOaPhoneSettings()", "NovaPhoneTools.toolOaApps()",
            "NovaPhoneTools.toolOaDeviceFiles()"
        )
        val gBuilders = listOf(
            "NovaMessenger.toolGMessenger()", "NovaPhoneTools.toolGSms()",
            "NovaPhoneTools.toolGCallPhone()", "NovaPhoneTools.toolGContacts()",
            "NovaPhoneTools.toolGDeviceCalendar()", "NovaPhoneTools.toolGNotifications()",
            "NovaPhoneTools.toolGPhoneSettings()", "NovaPhoneTools.toolGApps()",
            "NovaPhoneTools.toolGDeviceFiles()"
        )
        for (b in oaBuilders) check("b.oa-array-x2 $b", countOccurrences(brains, b) >= 2)
        for (b in gBuilders) check("b.g-array-x2 $b", countOccurrences(brains, b) >= 2)

        // ---------- (c) executeTool dispatch + refusal text ----------
        for (name in expected) {
            check("c.dispatch \"$name\"", chat.contains("\"$name\" -> NovaPhoneTools.run") ||
                chat.contains("\"$name\" -> {") && name == "messenger")
        }
        check(
            "c.refusal-names-full-set",
            chat.contains("messenger, sms, call_phone, contacts, device_calendar, notifications, phone_settings, apps and device_files")
        )

        // ---------- (d) inherited tools still wired ----------
        // vc90 gate-expectation correction, pre-freeze
        // (Change 3b): consult_self's builders (toolOaSelf /
        // toolGSelf) and its executeTool branch are removed
        // with the corpus — they leave both lists and are
        // pinned absent below; the surviving inherited tools
        // keep their pins.
        for (b in listOf(
            "NovaChatDoors.toolOaBatch()",
            "NovaChatDoors.toolGBatch()",
            "toolOaDownload()", "toolGDownload()"
        )) {
            check("d.inherited $b", countOccurrences(brains, b) >= 2)
        }
        check("d.inherited toolOaSelf() — GONE (vc90 Change 3b)", !brains.contains("toolOaSelf()"))
        check("d.inherited toolGSelf() — GONE (vc90 Change 3b)", !brains.contains("toolGSelf()"))
        // vc94 gate-expectation correction, pre-freeze (Order 12):
        // the google_workspace tool is REMOVED with the Google
        // connector — its schema builders are gone from NovaBrains,
        // its dispatch branch from NovaChat, and gmail_send with it.
        check("d.inherited toolOaGoogle() — GONE (vc94 Order 12)", !brains.contains("NovaChatDoors.toolOaGoogle()"))
        check("d.inherited toolGGoogle() — GONE (vc94 Order 12)", !brains.contains("NovaChatDoors.toolGGoogle()"))
        for (branch in listOf("\"phone_batch\" ->", "\"download_file\" ->")) {
            check("d.dispatch $branch", chat.contains(branch))
        }
        check("d.dispatch \"google_workspace\" -> — GONE (vc94 Order 12)", !chat.contains("\"google_workspace\" -> {"))
        check("d.dispatch \"consult_self\" -> — GONE (vc90 Change 3b)", !chat.contains("\"consult_self\" ->"))
        // vc94 Order 12: the vc86 G11 gmail_send legs RETIRE with
        // the tool they pinned — there is no gmail_send anywhere.
        check("d.gmail-send — GONE (vc94 Order 12)", !doors.contains("\"gmail_send\"") && !doors.contains("gmailApiSend"))

        if (failures > 0) {
            println("Vc86OfferedFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("Vc86OfferedFixture: ALL PASS")
    }
}
