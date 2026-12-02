package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Vc86PhoneToolsFixture — host proof for vc86 W3 (NovaPhoneTools):
 *  (a) every schema builder emits its tool name in BOTH provider
 *      shapes (OpenAI "function" wrapper + Google bare shape),
 *      with the chartered action enum in each;
 *  (b) the pure helpers behave: SMS thread grouping (newest
 *      first, unread counting, snippet/date from the newest
 *      message), address matching (country-code tail forms),
 *      the calendar window math (explicit window wins, default
 *      7 days, day clamping), notification filtering (standing
 *      only, newest first, app/text search), toggle-kind
 *      normalisation (7 spec kinds + dnd), the scoped-path
 *      check, and the app/dir list formatters;
 *  (c) every executor, run with NO context and NO bridge (the
 *      host has neither), returns an honest named failure —
 *      never an exception, never a fake success. (The store IS
 *      initialised, as in GoogleFixture, so the notifications
 *      executor reads a real-but-empty captured record and the
 *      gate/store machinery is live; sends/places still fail at
 *      the missing bridge BEFORE any gate can park the thread.)
 *
 * What the host cannot prove is named in workers/W3-phone-surfaces.md:
 * the device legs (content://sms, CalendarContract, MediaStore,
 * PackageManager, the bridge toggles/calls) are device-gate only.
 *
 * Usage: Vc86PhoneToolsFixture <tempdir>
 */
object Vc86PhoneToolsFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else {
            failures++
            println("FAIL $name")
        }
    }

    private fun oaName(tool: JSONObject): String =
        tool.optJSONObject("function")?.optString("name", "") ?: ""

    private fun oaActions(tool: JSONObject): List<String> {
        val arr = tool.optJSONObject("function")?.optJSONObject("parameters")
            ?.optJSONObject("properties")?.optJSONObject("action")?.optJSONArray("enum")
            ?: return emptyList()
        return (0 until arr.length()).map { arr.optString(it) }
    }

    private fun gActions(tool: JSONObject): List<String> {
        val arr = tool.optJSONObject("parameters")
            ?.optJSONObject("properties")?.optJSONObject("action")?.optJSONArray("enum")
            ?: return emptyList()
        return (0 until arr.length()).map { arr.optString(it) }
    }

    private fun schemaCheck(tool: String, oa: JSONObject, g: JSONObject, actions: List<String>) {
        check("schema.$tool.oa-name", oaName(oa) == tool && oa.optString("type") == "function")
        check("schema.$tool.g-name", g.optString("name") == tool)
        check("schema.$tool.oa-actions", oaActions(oa) == actions)
        check("schema.$tool.g-actions", gActions(g) == actions)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        File(dir, "nova_store").mkdirs()
        NovaStore.init(dir)

        // ---------- (a) schema builders: both shapes, all actions ----------
        schemaCheck("sms", NovaPhoneTools.toolOaSms(), NovaPhoneTools.toolGSms(),
            listOf("read_threads", "read_thread", "send"))
        schemaCheck("call_phone", NovaPhoneTools.toolOaCallPhone(), NovaPhoneTools.toolGCallPhone(),
            listOf("place", "answer", "end"))
        schemaCheck("contacts", NovaPhoneTools.toolOaContacts(), NovaPhoneTools.toolGContacts(),
            listOf("search", "list"))
        schemaCheck("device_calendar", NovaPhoneTools.toolOaDeviceCalendar(), NovaPhoneTools.toolGDeviceCalendar(),
            listOf("list_events", "add_event", "delete_event"))
        schemaCheck("notifications", NovaPhoneTools.toolOaNotifications(), NovaPhoneTools.toolGNotifications(),
            listOf("recent", "search", "reply", "dismiss"))
        schemaCheck("phone_settings", NovaPhoneTools.toolOaPhoneSettings(), NovaPhoneTools.toolGPhoneSettings(),
            listOf("state", "set"))
        schemaCheck("apps", NovaPhoneTools.toolOaApps(), NovaPhoneTools.toolGApps(),
            listOf("list", "open", "info", "uninstall", "force_stop", "clear_cache"))
        schemaCheck("device_files", NovaPhoneTools.toolOaDeviceFiles(), NovaPhoneTools.toolGDeviceFiles(),
            listOf("photos", "files", "read_text", "search"))

        // ---------- (b) SMS thread grouping ----------
        val msgs = listOf(
            NovaPhoneTools.SmsMessage(1, "+15551234567", "old one", 1_000L, true, 1),
            NovaPhoneTools.SmsMessage(1, "+15551234567", "are you there", 3_000L, false, 1),
            NovaPhoneTools.SmsMessage(1, "+15551234567", "yes — sent", 4_000L, true, 2),
            NovaPhoneTools.SmsMessage(2, "5559876", "lunch?", 2_000L, false, 1),
            NovaPhoneTools.SmsMessage(2, "5559876", "lunch at noon", 5_000L, false, 1)
        )
        val threads = NovaPhoneTools.groupSmsThreads(msgs, 20)
        check("sms.threads.count", threads.size == 2)
        check("sms.threads.newest-first", threads[0].threadId == 2L && threads[1].threadId == 1L)
        check("sms.threads.snippet-from-newest", threads[1].snippet == "yes — sent" && threads[0].snippet == "lunch at noon")
        check("sms.threads.unread-counts-received-only", threads[1].unread == 1 && threads[0].unread == 2)
        check("sms.threads.message-count", threads[1].count == 3 && threads[0].count == 2)
        check("sms.threads.cap", NovaPhoneTools.groupSmsThreads(msgs, 1).size == 1)
        check("sms.threads.format", NovaPhoneTools.formatSmsThreads(threads).contains("2 conversation(s)"))
        check("sms.threads.format-empty", NovaPhoneTools.formatSmsThreads(emptyList()).contains("No text conversations"))

        // ---------- (b) address matching ----------
        check("addr.exact", NovaPhoneTools.sameSmsAddress("+1 (555) 123-4567", "15551234567"))
        check("addr.tail-match", NovaPhoneTools.sameSmsAddress("+15551234567", "5551234567"))
        check("addr.no-match", !NovaPhoneTools.sameSmsAddress("+15551234567", "5559999999"))
        check("addr.short-no-tail-match", !NovaPhoneTools.sameSmsAddress("123456", "999123456"))
        check("addr.name-fallback", NovaPhoneTools.sameSmsAddress("MOM", "mom"))

        // ---------- (b) calendar window math ----------
        val now = 1_700_000_000_000L
        val (dFrom, dTo) = NovaPhoneTools.calendarWindowMs(0, 0, now, 7)
        check("cal.default-window", dFrom == now && dTo == now + 7 * 86_400_000L)
        val (eFrom, eTo) = NovaPhoneTools.calendarWindowMs(now + 1_000, now + 9_000, now, 7)
        check("cal.explicit-window-wins", eFrom == now + 1_000 && eTo == now + 9_000)
        val (bFrom, bTo) = NovaPhoneTools.calendarWindowMs(now + 5_000, now + 1_000, now, 3)
        check("cal.bad-end-falls-back", bFrom == now + 5_000 && bTo == now + 5_000 + 3 * 86_400_000L)
        val (_, cTo) = NovaPhoneTools.calendarWindowMs(0, 0, now, 500)
        check("cal.days-clamped", cTo == now + 90 * 86_400_000L)

        // ---------- (b) notification filtering ----------
        fun entry(app: String, title: String, text: String, whenMs: Long, gone: Boolean = false) =
            NovaPhoneTools.NotifEntry(app, "pkg.$app", title, text, whenMs, "key-$title", true, true, gone)
        val entries = listOf(
            entry("Messenger", "Alex", "are you coming", 1_000L),
            entry("Gmail", "Receipt", "your order shipped", 3_000L),
            entry("Messenger", "Sam", "old and gone", 2_000L, gone = true),
            entry("Calendar", "Standup", "in 10 minutes", 4_000L)
        )
        val standing = NovaPhoneTools.standingNotifications(entries)
        check("notif.standing-excludes-gone", standing.size == 3 && standing.none { it.gone })
        check("notif.standing-newest-first", standing.map { it.app } == listOf("Calendar", "Gmail", "Messenger"))
        check("notif.search-by-app", NovaPhoneTools.filterNotifications(entries, "messenger").map { it.title } == listOf("Alex"))
        check("notif.search-by-text", NovaPhoneTools.filterNotifications(entries, "SHIPPED").map { it.app } == listOf("Gmail"))
        check("notif.search-blank-is-all-standing", NovaPhoneTools.filterNotifications(entries, " ").size == 3)
        check("notif.format", NovaPhoneTools.formatNotifications(standing, 20).startsWith("3 standing notification(s)"))
        val fromJson = NovaPhoneTools.notifEntryFromJson(
            JSONObject()
                .put("app", "Messenger").put("pkg", "com.facebook.orca").put("title", "Alex")
                .put("text", "hi").put("when", 0).put("capturedAt", 777L).put("key", "k1")
                .put("canReply", true).put("canDismiss", true).put("gone", false)
        )
        check("notif.from-json-capturedat-fallback", fromJson.whenMs == 777L && fromJson.key == "k1" && fromJson.canReply)

        // ---------- (b) toggle kinds + phone state ----------
        check("toggle.synonyms", NovaPhoneTools.normalizeToggleKind("Mobile Data") == "data" &&
            NovaPhoneTools.normalizeToggleKind("wi-fi") == "wifi" &&
            NovaPhoneTools.normalizeToggleKind("Airplane Mode") == "airplane" &&
            NovaPhoneTools.normalizeToggleKind("NFC") == "nfc" &&
            NovaPhoneTools.normalizeToggleKind("Do Not Disturb") == "dnd")
        check("toggle.unknown-null", NovaPhoneTools.normalizeToggleKind("volume") == null)
        check("toggle.kinds-7", NovaPhoneTools.TOGGLE_KINDS == listOf("wifi", "bluetooth", "airplane", "data", "hotspot", "nfc", "location"))
        check("toggle.kinds-8-with-dnd", NovaPhoneTools.SETTING_KINDS.size == 8 && NovaPhoneTools.SETTING_KINDS.last() == "dnd")
        check("toggle.state-key", NovaPhoneTools.phoneStateKeyFor("data") == "mobileData" && NovaPhoneTools.phoneStateKeyFor("wifi") == "wifi" && NovaPhoneTools.phoneStateKeyFor("dnd") == "dnd")
        check("toggle.display-names", NovaPhoneTools.settingDisplayName("wifi") == "Wi-Fi" && NovaPhoneTools.settingDisplayName("dnd") == "Do Not Disturb")

        // ---------- (b) scoped-path check + list formatters ----------
        val roots = listOf("/storage/emulated/0", "/data/data/com.nova.agent/files")
        check("path.inside", NovaPhoneTools.pathWithinRoots("/storage/emulated/0/Download/a.txt", roots))
        check("path.root-itself", NovaPhoneTools.pathWithinRoots("/storage/emulated/0", roots))
        check("path.outside", !NovaPhoneTools.pathWithinRoots("/data/data/com.other.app/private.db", roots))
        check("path.dotdot-escapes", !NovaPhoneTools.pathWithinRoots("/storage/emulated/0/../../data/data/com.other.app/x", roots))
        val appList = NovaPhoneTools.formatAppList(listOf("YouTube" to "com.google.android.youtube", "Camera" to "com.android.camera2"), 60)
        check("apps.format-sorted-scoped", appList.indexOf("Camera") < appList.indexOf("YouTube") && appList.contains("QUERY_ALL_PACKAGES"))
        val dirList = NovaPhoneTools.formatDirListing("/x", listOf(Triple("Docs", true, 0L), Triple("a.txt", false, 2048L)), false)
        check("files.format", dirList.contains("Docs/") && dirList.contains("a.txt (2 KB)"))

        // ---------- (c) executors with no context/bridge: honest failures ----------
        fun honest(name: String, result: String, vararg needles: String) {
            check("exec.$name.no-exception-named-failure", result.isNotEmpty() && needles.any { result.contains(it) })
        }
        honest("sms.read_threads", NovaPhoneTools.runSmsTool(JSONObject().put("action", "read_threads")), "context is not available")
        honest("sms.read_thread", NovaPhoneTools.runSmsTool(JSONObject().put("action", "read_thread").put("address", "5551234567")), "context is not available")
        honest("sms.send", NovaPhoneTools.runSmsTool(JSONObject().put("action", "send").put("address", "Alex").put("text", "hi")), "bridge is not ready")
        honest("sms.unknown", NovaPhoneTools.runSmsTool(JSONObject().put("action", "bogus")), "Unknown sms action")
        honest("call.place", NovaPhoneTools.runCallPhoneTool(JSONObject().put("action", "place").put("target", "Alex")), "bridge is not ready")
        honest("call.answer", NovaPhoneTools.runCallPhoneTool(JSONObject().put("action", "answer")), "bridge is not ready")
        honest("call.unknown", NovaPhoneTools.runCallPhoneTool(JSONObject().put("action", "bogus")), "bridge is not ready", "Unknown call_phone action")
        honest("contacts.search", NovaPhoneTools.runContactsTool(JSONObject().put("action", "search").put("query", "Alex")), "bridge is not ready")
        honest("contacts.list", NovaPhoneTools.runContactsTool(JSONObject().put("action", "list")), "bridge is not ready")
        honest("calendar.list", NovaPhoneTools.runDeviceCalendarTool(JSONObject().put("action", "list_events")), "bridge is not ready")
        honest("calendar.add", NovaPhoneTools.runDeviceCalendarTool(JSONObject().put("action", "add_event").put("title", "X").put("start_ms", 1_700_000_000_000L)), "bridge is not ready")
        honest("calendar.delete", NovaPhoneTools.runDeviceCalendarTool(JSONObject().put("action", "delete_event").put("event_id", "42")), "bridge is not ready")
        honest("notif.recent-empty-record", NovaPhoneTools.runNotificationsTool(JSONObject().put("action", "recent")), "No notifications")
        honest("notif.search-noresults", NovaPhoneTools.runNotificationsTool(JSONObject().put("action", "search").put("query", "zzz")), "No standing notifications match", "No notifications")
        honest("notif.reply-empty", NovaPhoneTools.runNotificationsTool(JSONObject().put("action", "reply").put("text", "hi").put("index", 1)), "No notifications")
        honest("settings.state", NovaPhoneTools.runPhoneSettingsTool(JSONObject().put("action", "state")), "bridge is not ready")
        honest("settings.set", NovaPhoneTools.runPhoneSettingsTool(JSONObject().put("action", "set").put("kind", "wifi").put("on", true)), "bridge is not ready")
        honest("apps.list", NovaPhoneTools.runAppsTool(JSONObject().put("action", "list")), "context is not available")
        honest("apps.open", NovaPhoneTools.runAppsTool(JSONObject().put("action", "open").put("name", "Camera")), "bridge is not ready")
        honest("apps.info", NovaPhoneTools.runAppsTool(JSONObject().put("action", "info").put("name", "Camera")), "bridge is not ready")
        honest("apps.uninstall-nobridge-first", NovaPhoneTools.runAppsTool(JSONObject().put("action", "uninstall").put("name", "Camera")), "bridge is not ready")
        honest("files.photos", NovaPhoneTools.runDeviceFilesTool(JSONObject().put("action", "photos")), "context is not available")
        honest("files.list", NovaPhoneTools.runDeviceFilesTool(JSONObject().put("action", "files")), "context is not available")
        honest("files.read", NovaPhoneTools.runDeviceFilesTool(JSONObject().put("action", "read_text").put("path", "/storage/emulated/0/a.txt")), "context is not available")

        if (failures == 0) println("VC86 PHONE TOOLS FIXTURE: ALL PASS") else println("VC86 PHONE TOOLS FIXTURE: $failures FAILURES")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
