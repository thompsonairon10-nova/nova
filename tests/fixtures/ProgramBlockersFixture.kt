package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * ProgramBlockersFixture — host proof for BUILD 95
 * (owner order 2026-11-28): every program system gets its
 * blocker in the NovaWallMechanics census, in the EXACT
 * shipped row form (the tab iterates the census — a census
 * entry IS the row), and the check-in fix (Part B) lands
 * the fired check-in in chat.
 *
 * Legs:
 *  1. CENSUS: 43 blockers — the standing 23 first, in
 *     standing order, untouched; the 20 program systems
 *     after, unique ids, each resolving to a named blocker.
 *  2. WHOLE MACHINERY: every program blocker keys from its
 *     own NovaTurnWall kind both ways (kindForBlocker /
 *     blockerIdForKind), and its generic (the pad's
 *     original saying) is its kind's canned reportFor line,
 *     non-empty — no census-only entries with empty
 *     generics. The standing canned four are unchanged.
 *  3. NEVER PIVOTS / NO DRIFT: program kinds are not
 *     pivot-class and compose no pivot directive; the
 *     shipped kindFor classifications stand verbatim, and
 *     a program id as text classifies to nothing (program
 *     hits resolve at their funnels, never by text).
 *  4. MISSING PIECES: every program kind names its own
 *     missing thing in WallPark, never the else fallback.
 *  5. ARM ACTION (Part B pure seam): a due check-in reads
 *     FireNow (the closed arm hole), a not-yet-due reads
 *     Schedule at the evaluate instant, disabled /
 *     stood-down read Cancel; nextArmMs keeps its shipped
 *     readings beside it.
 *  6. PROGRAM HIT (through the store): programHit records
 *     always — log-only by default (returns false), yours
 *     when his entry stands, true when his display choice
 *     is chat, the entry standing either way; an unknown
 *     id is safe. A program blocker's entry + display
 *     survive the system reset with the standing record.
 *  7. FUNNEL NEEDLES (source): every program system's
 *     failure funnel carries its programHit call, and
 *     NovaPresence carries the Part B fire road (straight
 *     append at fire time, the fire at the arm point, the
 *     named journal stages).
 *
 * Usage: ProgramBlockersFixture <tempdir> <tree-root>
 */
object ProgramBlockersFixture {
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

    private val STANDING_23 = listOf(
        "linux-not-set-up", "linux-setup-failed", "linux-engine-killed",
        "toggle-blocked-helper-down", "toggle-blocked", "hands-off",
        "permission-denied", "connection-scan-fail", "connection-not-implemented",
        "connection-no-road", "dictation-absent", "screenshot-unsupported",
        "flashlight-absent", "helper-down", "grant-refused-by-platform",
        "granted-but-unreadable", "image-no-route", "repo-unreachable",
        "repo-network", "linux-setting-up", "linux-no-answer",
        "approval-refused", "blocked-generic"
    )

    private val PROGRAM_20 = listOf(
        "check-in-not-landed", "speaker-road-down", "whisper-not-ready",
        "export-failed", "auto-reply-failed", "mail-not-sent", "job-not-run",
        "reminder-not-shown", "browser-job-blocked", "self-drive-blocked",
        "rollback-save-failed", "connector-down", "video-job-stuck",
        "download-failed", "update-failed", "image-gen-failed",
        "delivery-failed", "notification-not-posted", "linux-damaged",
        "hands-bridge-down"
    )

    private val SENTINEL = "SENTINEL-PROGRAM-95: when this wall hits, say it my way and log it"

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }

        // ---------- 1. CENSUS ----------
        check("1.1 the census stands at 43 blockers", NovaWallMechanics.BLOCKER_IDS.size == 43)
        check(
            "1.2 the standing 23 stand first, in standing order, untouched",
            NovaWallMechanics.BLOCKER_IDS.take(23) == STANDING_23
        )
        check(
            "1.3 the 20 program systems stand after them, in the order of record",
            NovaWallMechanics.BLOCKER_IDS.drop(23) == PROGRAM_20
        )
        check(
            "1.4 every id is unique",
            NovaWallMechanics.BLOCKER_IDS.distinct().size == NovaWallMechanics.BLOCKER_IDS.size
        )
        check(
            "1.5 every program id resolves to a named blocker",
            PROGRAM_20.all { id ->
                val b = NovaWallMechanics.blocker(id)
                b != null && b.name.isNotBlank() && b.genericHome.isNotBlank()
            }
        )

        // ---------- 2. WHOLE MACHINERY ----------
        val emptyEntries = NovaWallMechanics.entriesFromJson(null)
        check(
            "2.1 every program blocker keys from its own kind, both ways",
            PROGRAM_20.all { id ->
                NovaWallMechanics.kindForBlocker(id) == id &&
                    NovaWallMechanics.blockerIdForKind(id, null) == id
            }
        )
        check(
            "2.2 every program blocker's generic is its kind's canned reportFor line, non-empty",
            PROGRAM_20.all { id ->
                val g = NovaWallMechanics.genericFor(id)
                g.isNotEmpty() && g == NovaTurnWall.reportFor(id)
            }
        )
        check(
            "2.3 the pad shows the generic until he writes, for a program blocker",
            PROGRAM_20.all { id ->
                NovaWallMechanics.padTextFor(id, emptyEntries) == NovaWallMechanics.genericFor(id) &&
                    !NovaWallMechanics.padIsHis(id, emptyEntries)
            }
        )
        check(
            "2.4 the standing canned four keep their generics",
            NovaWallMechanics.genericFor("linux-setting-up") == NovaTurnWall.reportFor(NovaTurnWall.LINUX_SETTING_UP) &&
                NovaWallMechanics.genericFor("linux-no-answer") == NovaTurnWall.reportFor(NovaTurnWall.LINUX_NO_ANSWER) &&
                NovaWallMechanics.genericFor("approval-refused") == NovaTurnWall.reportFor(NovaTurnWall.APPROVAL_REFUSED) &&
                NovaWallMechanics.genericFor("blocked-generic") == NovaTurnWall.reportFor(NovaTurnWall.BLOCKED)
        )
        check(
            "2.5 a program blocker is log-only by default, like every blocker",
            PROGRAM_20.all { id ->
                !NovaWallMechanics.showsInChat(NovaWallMechanics.displayFromJson(null), id)
            }
        )

        // ---------- 3. NEVER PIVOTS / NO DRIFT ----------
        check(
            "3.1 no program kind is pivot-class and none composes a pivot directive",
            PROGRAM_20.all { kind ->
                !NovaTurnWall.isPivotClass(kind) &&
                    NovaTurnWall.pivotWallFor(kind, "any result text") == null &&
                    NovaTurnWall.pivotDirective(kind, "any result text") == null
            }
        )
        check(
            "3.2 the shipped classifications stand",
            NovaTurnWall.kindFor("Not run: her Linux isn't set up yet") == NovaTurnWall.LINUX_NOT_SET_UP &&
                NovaTurnWall.kindFor("permission denied for that action") == NovaTurnWall.PERMISSION_DENIED &&
                NovaTurnWall.kindFor(NovaImage.NO_KEY_RESULT) == NovaTurnWall.IMAGE_NO_ROUTE &&
                NovaTurnWall.kindFor("Done — 4 files written.") == null
        )
        check(
            "3.3 a program id as text classifies to nothing — hits resolve at their funnels",
            PROGRAM_20.all { id -> NovaTurnWall.kindFor(id) == null }
        )

        // ---------- 4. MISSING PIECES ----------
        check(
            "4.1 every program kind names its own missing piece, never the else fallback",
            PROGRAM_20.all { kind -> NovaTurnWall.WallPark.missingThingFor(kind) != "that block cleared" }
        )

        // ---------- 5. ARM ACTION (Part B) ----------
        val now = 1_700_000_000_000L
        val prefs = NovaPresence.Prefs(true, NovaPresence.DEFAULT_QUIET_MS, 390, 1290)
        val dayStart = now - 600L * 60_000L // minuteOfDay 600 = 10:00, inside the window
        val dueState = NovaPresence.State(
            lastInteractionTs = now - 3_600_000L, stretchStartTs = now - 3_600_000L,
            lastCheckInTs = 0L, lastCheckInStretch = 0L, stoodDown = false, stoodDownTs = 0L
        )
        check(
            "5.1 a due check-in at an arm point reads FireNow — the arm hole is closed",
            NovaPresence.armAction(prefs, dueState, now, dayStart, 600) == NovaPresence.ArmAction.FireNow
        )
        val freshState = dueState.copy(lastInteractionTs = now - 60_000L, stretchStartTs = now - 60_000L)
        check(
            "5.2 a not-yet-due check-in reads Schedule at last-interaction + the quiet interval",
            NovaPresence.armAction(prefs, freshState, now, dayStart, 600) ==
                NovaPresence.ArmAction.Schedule(now - 60_000L + NovaPresence.DEFAULT_QUIET_MS)
        )
        val repeatState = NovaPresence.State(
            lastInteractionTs = now - 3_600_000L, stretchStartTs = now - 3_600_000L,
            lastCheckInTs = now - 60_000L, lastCheckInStretch = now - 3_600_000L,
            stoodDown = false, stoodDownTs = 0L
        )
        check(
            "5.3 a repeat tap still pending reads Schedule at last check-in + the interval",
            NovaPresence.armAction(prefs, repeatState, now, dayStart, 600) ==
                NovaPresence.ArmAction.Schedule(now - 60_000L + NovaPresence.DEFAULT_QUIET_MS)
        )
        check(
            "5.4 disabled and stood-down read Cancel",
            NovaPresence.armAction(prefs.copy(enabled = false), dueState, now, dayStart, 600) ==
                NovaPresence.ArmAction.Cancel &&
                NovaPresence.armAction(prefs, dueState.copy(stoodDown = true, stoodDownTs = now), now, dayStart, 600) ==
                NovaPresence.ArmAction.Cancel
        )
        check(
            "5.5 nextArmMs keeps its shipped readings beside armAction",
            NovaPresence.nextArmMs(prefs, dueState, now, dayStart, 600) == now &&
                NovaPresence.nextArmMs(prefs, freshState, now, dayStart, 600) ==
                now - 60_000L + NovaPresence.DEFAULT_QUIET_MS &&
                NovaPresence.nextArmMs(prefs.copy(enabled = false), dueState, now, dayStart, 600) == 0L
        )

        // ---------- 6. PROGRAM HIT (through the store) ----------
        NovaStore.init(dir)
        fun clearLog() {
            NovaStore.store().put(NovaBlockerLog.STORE_KEY, JSONArray())
            NovaStore.saveNow()
        }
        clearLog()
        val showDefault = NovaBlockerLog.programHit(
            "check-in-not-landed", "presence · fire", "needle detail",
            "check-in fired", "never landed"
        )
        val afterFirst = NovaBlockerLog.entries()
        check(
            "6.1 programHit records under the census name and answers log-only by default",
            !showDefault && afterFirst.size == 1 &&
                afterFirst[0].blockerId == "check-in-not-landed" &&
                afterFirst[0].blockerName == "Check-in never landed" &&
                !afterFirst[0].yours && afterFirst[0].detail == "needle detail"
        )
        NovaWallMechanics.saveEntry("check-in-not-landed", SENTINEL)
        clearLog()
        NovaBlockerLog.programHit(
            "check-in-not-landed", "presence · fire", "second detail",
            "check-in fired", "never landed"
        )
        check(
            "6.2 with his entry written, the hit records yours=true and his text stands verbatim",
            NovaBlockerLog.entries().let { es ->
                es.size == 1 && es[0].yours &&
                    NovaWallMechanics.loadEntries()["check-in-not-landed"] == SENTINEL
            }
        )
        NovaWallMechanics.saveDisplayMode("check-in-not-landed", NovaWallMechanics.DISPLAY_CHAT)
        clearLog()
        val showChat = NovaBlockerLog.programHit(
            "check-in-not-landed", "presence · fire", "third detail",
            "check-in fired", "never landed"
        )
        check(
            "6.3 with his display choice on chat, programHit answers true and the entry still stands",
            showChat && NovaBlockerLog.entries().size == 1
        )
        clearLog()
        val showUnknown = NovaBlockerLog.programHit(
            "no-such-blocker", "needle road", "d", "a", "o"
        )
        check(
            "6.4 an unknown id is safe: no throw, answers false, the raw id stands as the name",
            !showUnknown && NovaBlockerLog.entries().let { es ->
                es.size == 1 && es[0].blockerName == "no-such-blocker"
            }
        )
        // Reset survival for a program blocker's entry + display,
        // through the standing reset door (BlockerLogFixture 9's shape).
        val hisEntries = NovaWallMechanics.withEntry(
            NovaWallMechanics.entriesFromJson(null), "speaker-road-down", SENTINEL
        )
        val chatDisplay = NovaWallMechanics.withDisplay(
            NovaWallMechanics.displayFromJson(null), "speaker-road-down", NovaWallMechanics.DISPLAY_CHAT
        )
        val wmRecord = NovaWallMechanics.entriesToJson(hisEntries)
        wmRecord.put("display", NovaWallMechanics.displayToJson(chatDisplay))
        val settingsJson = JSONObject()
            .put("userName", "Sentinel Name")
            .put(NovaWallMechanics.STORE_KEY, wmRecord)
        val rootJson = JSONObject()
            .put(NovaBlockerLog.STORE_KEY, JSONArray())
            .put("settings", settingsJson)
            .put("chats", JSONArray().put(JSONObject().put("id", "c1")))
        val wmBefore = rootJson.getJSONObject("settings").getJSONObject(NovaWallMechanics.STORE_KEY).toString()
        NovaSystemResetCore.resetRoot(rootJson, JSONObject().put("userName", ""))
        check(
            "6.5 a program blocker's entry and display choice survive the system reset verbatim",
            rootJson.getJSONObject("settings").getJSONObject(NovaWallMechanics.STORE_KEY).toString() == wmBefore &&
                NovaWallMechanics.entriesFromJson(
                    rootJson.getJSONObject("settings").optJSONObject(NovaWallMechanics.STORE_KEY)
                )["speaker-road-down"] == SENTINEL &&
                NovaWallMechanics.displayFromJson(
                    rootJson.getJSONObject("settings").optJSONObject(NovaWallMechanics.STORE_KEY)
                )["speaker-road-down"] == NovaWallMechanics.DISPLAY_CHAT
        )

        // ---------- 7. FUNNEL NEEDLES ----------
        val presence = src("NovaPresence.kt")
        check(
            "7.1 presence fires at the arm point and appends straight into chat at fire time",
            presence.contains("is ArmAction.FireNow -> fireNow(ctx, now, s)") &&
                presence.contains("NovaChat.appendMessage(\"nova\", text)") &&
                presence.contains("fun deliverPending()")
        )
        check(
            "7.2 no silent catch on the fire road: the named journal stages stand",
            presence.contains("\"cold-init-failed\"") && presence.contains("\"append-failed\"") &&
                presence.contains("\"arm-failed\"") && presence.contains("\"fire-failed\"") &&
                presence.contains("\"alert-failed\"")
        )
        val funnels = listOf(
            Triple("NovaElevenLabs.kt", "speaker-road-down", "speaker"),
            Triple("NovaMainActivity.kt", "whisper-not-ready", "whisper ear"),
            Triple("NovaExportAll.kt", "export-failed", "export"),
            Triple("NovaAutoReply.kt", "auto-reply-failed", "auto-reply"),
            Triple("NovaSupportMail.kt", "mail-not-sent", "support mail"),
            Triple("NovaLogin.kt", "mail-not-sent", "sign-in code mail"),
            Triple("NovaCron.kt", "job-not-run", "cron"),
            Triple("NovaReminderReceiver.java", "reminder-not-shown", "reminders"),
            Triple("NovaBrowserJob.kt", "browser-job-blocked", "browser jobs"),
            Triple("NovaSelfDrive.kt", "self-drive-blocked", "self-drive"),
            Triple("NovaRollbackAutoSave.kt", "rollback-save-failed", "rollback arm/fire"),
            Triple("NovaCabinetDoors.kt", "rollback-save-failed", "rollback save"),
            Triple("NovaConnectorTools.kt", "connector-down", "connectors"),
            Triple("NovaVideoJobs.kt", "video-job-stuck", "video jobs"),
            Triple("NovaBigDownload.java", "download-failed", "big download"),
            Triple("NovaUpdate.kt", "update-failed", "update"),
            Triple("NovaImage.kt", "image-gen-failed", "picture generation"),
            Triple("NovaDeliver.kt", "delivery-failed", "delivery"),
            Triple("NovaNotify.kt", "notification-not-posted", "notifications"),
            Triple("NovaLinux.kt", "linux-damaged", "damaged Linux"),
            Triple("NovaPhoneTools.kt", "hands-bridge-down", "hands bridge")
        )
        for ((file, id, label) in funnels) {
            check(
                "7.3 funnel wired: $label records through programHit(\"$id\")",
                src(file).contains("programHit(") && src(file).contains("\"$id\"")
            )
        }
        check(
            "7.4 the check-in's own blocker is hit from the presence road",
            presence.contains("programHit(") && presence.contains("\"check-in-not-landed\"")
        )

        println("PROGRAM BLOCKERS SUMMARY: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
