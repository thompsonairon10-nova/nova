package com.nova.agent

import java.io.File
import kotlin.system.exitProcess

/**
 * SettingsTabsFixture — host proof for BUILD 94's
 * settings-tabs lane (owner orders, 2026-11-28):
 *
 *  1. DROPDOWNS — the Permissions page's three long
 *     auto-reply lists (Apps she may answer in, People she
 *     may answer, Never without you) render through the
 *     dropdown seam: header = title + count + chevron,
 *     collapsed at page open, tap toggles.
 *  2. SET DEFAULT ASSISTANT — a door on the Notifications
 *     page riding the assistant road (RoleManager request
 *     intent; ACTION_MANAGE_DEFAULT_APPS_SETTINGS fallback).
 *  3. AGENTMAIL — its section renders on the Connectors
 *     page; the Email route lands there too.
 *  4. LOGS TAB — a "logs" category whose page holds the
 *     journal + snapshot logs (NovaScreens.archivePage) and
 *     the watchdog log (NovaWatchdogLog entries + deleteAt).
 *  5. CHECK-INS — the check-in controls render inside the
 *     Permissions page; the appended index door is gone.
 *  6. SETTINGS LOSES TWO ROWS — no "memory" / "rollback"
 *     (and no "email") entries in NovaSettings.CATEGORIES.
 *  7. DEVICES — the connected view carries the computer
 *     lines beside the phone's (address + state read live;
 *     system/version/storage named UNREAD).
 *  8. YOUR ACCOUNT — the page binds the account's icon view
 *     (NovaUserIcon.iconView: his photo where set, the
 *     initial tile where not).
 *
 * The new pure seams (dropdownHeaderLine / dropdownToggled
 * / computerLines / LOGS_SECTIONS) are reached by
 * reflection so this fixture COMPILES against the pristine
 * base and fails there at runtime — the red-on-base proof.
 *
 * Usage: SettingsTabsFixture <tempdir> <tree-root>
 */
object SettingsTabsFixture {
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
        val src = File(root, "project/src/com/nova/agent")
        fun text(name: String): String = try {
            File(src, name).readText()
        } catch (e: Exception) {
            ""
        }
        val settings = text("NovaSettings.kt")
        val more = text("NovaSettingsMore.kt")
        val mainAct = text("NovaMainActivity.kt")

        // ---- 6 + 4: the categories of record ----
        val keys = NovaSettings.CATEGORIES.map { it.key }
        check("cats.logs-present-once", keys.count { it == "logs" } == 1)
        check("cats.logs-labelled", NovaSettings.CATEGORIES.firstOrNull { it.key == "logs" }?.label == "Logs")
        check("cats.memory-row-gone", "memory" !in keys)
        check("cats.rollback-row-gone", "rollback" !in keys)
        check("cats.email-row-gone", "email" !in keys)
        check("cats.permissions-stands", "permissions" in keys && "notifications" in keys && "connectors" in keys && "devices" in keys && "account" in keys)

        // ---- 4: routes + titles ----
        check("route.archive-alias-to-logs", NovaSettings.resolveKey("archive") == "logs")
        check("title.logs", NovaSettings.pageTitle("logs") == "Logs")
        check("title.archive-lands-on-logs", NovaSettings.pageTitle("archive") == "Logs")
        check("dispatch.logs-page", settings.contains("\"logs\" -> logsPage(act, inner, refresh)"))
        check("logs.sections-set", settings.contains("listOf(\"journal\", \"watchdog\", \"snapshots\")"))
        check("logs.body-journal-and-snapshots", settings.contains("NovaScreens.archivePage(act, inner, refresh)"))
        check("logs.body-watchdog-entries", settings.contains("NovaWatchdogLog.entries()"))
        check("logs.body-watchdog-delete", settings.contains("NovaWatchdogLog.deleteAt(index)"))

        // ---- 1: dropdowns ----
        check("dropdown.apps-wired", settings.contains("dropdownSection(act, inner, \"autoreply-apps\", \"Apps she may answer in\", rules.apps.size, refresh)"))
        check("dropdown.people-wired", settings.contains("dropdownSection(act, inner, \"autoreply-people\", \"People she may answer\", rules.people.size, refresh)"))
        check("dropdown.never-wired", settings.contains("dropdownSection(act, inner, \"autoreply-never\", \"Never without you\", rules.neverLines.size, refresh)"))
        check("dropdown.reset-at-index", settings.contains("resetDropdownState()"))
        val headerClosed = try {
            val m = NovaSettings::class.java.getMethod(
                "dropdownHeaderLine", String::class.java, Integer.TYPE, java.lang.Boolean.TYPE
            )
            m.invoke(NovaSettings, "People she may answer", 3, false) as String
        } catch (e: Exception) {
            ""
        }
        check("dropdown.header-collapsed", headerClosed == "People she may answer · 3 ▸")
        val headerOpen = try {
            val m = NovaSettings::class.java.getMethod(
                "dropdownHeaderLine", String::class.java, Integer.TYPE, java.lang.Boolean.TYPE
            )
            m.invoke(NovaSettings, "People she may answer", 3, true) as String
        } catch (e: Exception) {
            ""
        }
        check("dropdown.header-open", headerOpen == "People she may answer · 3 ▾")
        val toggled = try {
            val m = NovaSettings::class.java.getMethod("dropdownToggled", Set::class.java, String::class.java)
            @Suppress("UNCHECKED_CAST")
            val once = m.invoke(NovaSettings, emptySet<String>(), "autoreply-apps") as Set<String>
            @Suppress("UNCHECKED_CAST")
            val twice = m.invoke(NovaSettings, once, "autoreply-apps") as Set<String>
            once == setOf("autoreply-apps") && twice.isEmpty()
        } catch (e: Exception) {
            false
        }
        check("dropdown.toggle-round-trip", toggled)

        // ---- 2: the assistant door on Notifications ----
        check("assistant.door-on-notifications", settings.contains("\"Set default assistant\"") && settings.contains("fireAssistantDoor(act)"))
        check("assistant.road-role-intent", settings.contains("createRequestRoleIntent(RoleManager.ROLE_ASSISTANT)"))
        check("assistant.road-default-apps-settings", settings.contains("Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS"))
        check("assistant.seam-available", NovaSettings.assistantTapRoute("available") == "role-intent")
        check("assistant.seam-held", NovaSettings.assistantTapRoute("held") == "default-apps-settings")
        check("assistant.seam-state-sdk28", NovaSettings.assistantState(28, roleAvailable = true, roleHeld = false) == "unsupported")
        check("assistant.seam-state-held", NovaSettings.assistantState(35, roleAvailable = true, roleHeld = true) == "held")

        // ---- 3: AgentMail on the Connectors page ----
        check("agentmail.on-connectors-page", more.contains("NovaSettingsEmail.emailPage(act, inner, refresh)"))
        check("agentmail.email-route-lands-there", settings.contains("\"email\" -> NovaSettingsMore.connectorsPage(act, inner, refresh)"))

        // ---- 5: check-ins inside Permissions; appended doors gone ----
        check("checkins.inside-permissions", settings.contains("NovaSettingsMemory.checkinsPage(act, inner, refresh)"))
        check("index.no-appended-rows", !mainAct.contains("archiveIndexRow(this, inner)") && !mainAct.contains("checkinsIndexRow(this, inner)"))

        // ---- 7: Devices — both sides ----
        check("devices.computer-card-wired", more.contains("computerLines(") && more.contains("NovaLink.isConnected()"))
        val pcLines = try {
            val m = NovaSettingsMore::class.java.getMethod(
                "computerLines",
                java.lang.Boolean.TYPE, java.lang.Boolean.TYPE, String::class.java, Integer.TYPE
            )
            @Suppress("UNCHECKED_CAST")
            m.invoke(NovaSettingsMore, true, true, "pc-host", 17655) as List<String>
        } catch (e: Exception) {
            emptyList()
        }
        check("devices.connected-address", pcLines.contains("Address: pc-host:17655"))
        check("devices.connected-state", pcLines.contains("Connection: CONNECTED"))
        check("devices.unread-named", pcLines.contains("Computer system: UNREAD") && pcLines.contains("Computer version: UNREAD") && pcLines.contains("Computer storage: UNREAD"))
        val pcNone = try {
            val m = NovaSettingsMore::class.java.getMethod(
                "computerLines",
                java.lang.Boolean.TYPE, java.lang.Boolean.TYPE, String::class.java, Integer.TYPE
            )
            @Suppress("UNCHECKED_CAST")
            m.invoke(NovaSettingsMore, false, false, "", 0) as List<String>
        } catch (e: Exception) {
            emptyList()
        }
        check("devices.unpaired-honest", pcNone == listOf("Paired computer: NONE — pair from the Connection page"))

        // ---- 8: Your account — the profile picture ----
        check("account.binds-icon-view", more.contains("NovaUserIcon.iconView(act, acct, 64)"))
        check("account.photo-name-read", NovaUserIconLogic.photoName(org.json.JSONObject().put("avatarPhoto", "user-icon.png")) == "user-icon.png")
        check("account.no-photo-name-empty", NovaUserIconLogic.photoName(org.json.JSONObject()) == "")

        if (failures == 0) {
            println("SettingsTabsFixture ALL PASS ($checks checks)")
        } else {
            println("SettingsTabsFixture FAILURES: $failures of $checks")
        }
        exitProcess(if (failures == 0) 0 else 1)
    }
}
