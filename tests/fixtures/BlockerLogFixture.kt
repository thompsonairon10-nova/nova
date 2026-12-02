package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * BlockerLogFixture — host proof for the BLOCKER LOG +
 * per-blocker display choice (BUILD 91, owner design
 * 2026-11-27): every wall hit lands in NovaBlockerLog, and
 * for EACH blocker he chooses whether its canned report
 * also posts in chat (DISPLAY_CHAT) or stays log-only
 * (DISPLAY_LOG, the default). The display choice is stored
 * WITH his wall-mechanics entries (NovaWallMechanics,
 * settings "wallMechanics") and survives the system reset
 * like the entries do; the log itself stands at the store
 * root under "blockerLog", never on the reset list.
 *
 * Written against the lane CONTRACT; the coordinator
 * reconciles any name drift at integration.
 *
 * Legs:
 *  1. DEFAULT: no stored record (and an empty record) read
 *     every censused blocker as "log"; nothing shows in chat.
 *  2. ROUND-TRIP: one blocker set to "chat" stores ONLY that
 *     id and restores; flipping it back to "log" removes it.
 *  3. SAVE PRESERVES: the entry writer and the display
 *     writer each leave the other's half of the record
 *     standing (through the shimmed store, house style).
 *  4. HIT — LOG ONLY: a named blocker with no entry written
 *     records one full entry and does NOT show in chat.
 *  5. HIT — YOURS: with his entry written, the hit records
 *     yours=true and his steering still stands verbatim.
 *  6. HIT — SHOW IN CHAT: display "chat" makes recordHit
 *     return true AND the entry still stands in the log.
 *  7. HIT — GENERIC: "blocked-generic" records like any
 *     other blocker, under its own id and census name.
 *  8. DELETE: deleteAt removes exactly the named entry;
 *     out-of-range is false and removes nothing.
 *  9. RESET SURVIVAL: blockerLog + wallMechanics (entries
 *     AND display) stand byte-for-byte across
 *     NovaSystemResetCore.resetRoot; "blockerLog" is not a
 *     reset root key.
 * 10. CHAT SILENCE (source needles): NovaChat's canned wall
 *     settle posts its reportFor line only when the hit
 *     says show; NovaChatDoors' censused wall compositions
 *     route through recordHit.
 * 11. TOGGLE (source needles): the blocker pad carries a
 *     "Show in chat" switch wired to saveDisplayMode, and
 *     the list rows mark both modes.
 *
 * Usage: BlockerLogFixture <tempdir> <tree-root>
 */
object BlockerLogFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private val SENTINEL = "SENTINEL-MECHANICS-91c2: read what he handed me twice, then name the one road plainly"

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val dir = File(args[0])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }

        val emptyEntries = NovaWallMechanics.entriesFromJson(null)
        val emptyDisplay = NovaWallMechanics.displayFromJson(null)

        // ---------- 1. DEFAULT ----------
        check("1.1 the census stands at 43 blockers", NovaWallMechanics.BLOCKER_IDS.size == 43)
        check(
            "1.2 displayFromJson(null) reads every censused id as log",
            emptyDisplay.keys.toList() == NovaWallMechanics.BLOCKER_IDS &&
                emptyDisplay.values.all { it == NovaWallMechanics.DISPLAY_LOG }
        )
        check(
            "1.3 displayFromJson(empty record) reads every censused id as log",
            NovaWallMechanics.displayFromJson(JSONObject()).let { d ->
                d.keys.toList() == NovaWallMechanics.BLOCKER_IDS &&
                    d.values.all { it == NovaWallMechanics.DISPLAY_LOG }
            }
        )
        check(
            "1.4 the mode constants are log/chat",
            NovaWallMechanics.DISPLAY_LOG == "log" && NovaWallMechanics.DISPLAY_CHAT == "chat"
        )
        check(
            "1.5 nothing shows in chat by default — every id, blocked-generic included",
            NovaWallMechanics.BLOCKER_IDS.all { !NovaWallMechanics.showsInChat(emptyDisplay, it) } &&
                NovaWallMechanics.modeFor(emptyDisplay, "blocked-generic") == NovaWallMechanics.DISPLAY_LOG
        )

        // ---------- 2. ROUND-TRIP ----------
        val oneChat = NovaWallMechanics.withDisplay(emptyDisplay, "permission-denied", NovaWallMechanics.DISPLAY_CHAT)
        val stored = NovaWallMechanics.displayToJson(oneChat)
        check(
            "2.1 displayToJson stores only the chat ids",
            stored.length() == 1 && stored.optString("permission-denied") == NovaWallMechanics.DISPLAY_CHAT
        )
        check(
            "2.2 displayFromJson restores the round-trip",
            NovaWallMechanics.displayFromJson(JSONObject().put("display", stored)).let { d ->
                d["permission-denied"] == NovaWallMechanics.DISPLAY_CHAT &&
                    NovaWallMechanics.BLOCKER_IDS.filter { it != "permission-denied" }
                        .all { d[it] == NovaWallMechanics.DISPLAY_LOG }
            }
        )
        check(
            "2.3 modeFor / showsInChat read the choice back",
            NovaWallMechanics.modeFor(oneChat, "permission-denied") == NovaWallMechanics.DISPLAY_CHAT &&
                NovaWallMechanics.showsInChat(oneChat, "permission-denied") &&
                !NovaWallMechanics.showsInChat(oneChat, "linux-not-set-up")
        )
        val flippedBack = NovaWallMechanics.withDisplay(oneChat, "permission-denied", NovaWallMechanics.DISPLAY_LOG)
        check(
            "2.4 flipping back to log removes the id from the stored object",
            NovaWallMechanics.displayToJson(flippedBack).length() == 0 &&
                NovaWallMechanics.displayFromJson(
                    JSONObject().put("display", NovaWallMechanics.displayToJson(flippedBack))
                ).values.all { it == NovaWallMechanics.DISPLAY_LOG }
        )
        check(
            "2.5 withDisplay on an unknown id changes nothing",
            NovaWallMechanics.withDisplay(emptyDisplay, "no-such-blocker", NovaWallMechanics.DISPLAY_CHAT) == emptyDisplay
        )

        // ---------- 3. SAVE PRESERVES (through the store) ----------
        NovaStore.init(dir)
        NovaWallMechanics.saveDisplayMode("permission-denied", NovaWallMechanics.DISPLAY_CHAT)
        NovaWallMechanics.saveEntry("permission-denied", SENTINEL)
        check(
            "3.1 saveEntry leaves the stored display choice standing",
            NovaWallMechanics.modeFor(NovaWallMechanics.loadDisplay(), "permission-denied") ==
                NovaWallMechanics.DISPLAY_CHAT
        )
        check("3.2 the entry itself landed", NovaWallMechanics.loadEntries()["permission-denied"] == SENTINEL)
        NovaWallMechanics.saveDisplayMode("linux-not-set-up", NovaWallMechanics.DISPLAY_CHAT)
        check(
            "3.3 saveDisplayMode leaves the stored entries standing",
            NovaWallMechanics.loadEntries()["permission-denied"] == SENTINEL &&
                NovaWallMechanics.modeFor(NovaWallMechanics.loadDisplay(), "linux-not-set-up") ==
                NovaWallMechanics.DISPLAY_CHAT &&
                NovaWallMechanics.modeFor(NovaWallMechanics.loadDisplay(), "permission-denied") ==
                NovaWallMechanics.DISPLAY_CHAT
        )
        check(
            "3.4 both halves live in the one wallMechanics record",
            NovaStore.settings().optJSONObject(NovaWallMechanics.STORE_KEY)?.let { rec ->
                rec.toString().contains(SENTINEL) && rec.toString().contains(NovaWallMechanics.DISPLAY_CHAT)
            } == true
        )

        // ---------- 4. HIT — LOG ONLY ----------
        check(
            "4.0 the log's store shape is pinned",
            NovaBlockerLog.STORE_KEY == "blockerLog" && NovaBlockerLog.CAP == 1000
        )
        fun clearLog() {
            NovaStore.store().put(NovaBlockerLog.STORE_KEY, JSONArray())
            NovaStore.saveNow()
        }
        clearLog()
        val noEntries = NovaWallMechanics.entriesFromJson(null)
        val logOnlyDisplay = NovaWallMechanics.displayFromJson(null)
        val show4 = NovaBlockerLog.recordHit(
            "permission-denied", "NovaPivot road", "the system refused the permission",
            "named the wall and offered the documented roads", "settled canned, log only",
            noEntries, logOnlyDisplay
        )
        check("4.1 a log-only hit does not show in chat", !show4)
        val after4 = NovaBlockerLog.entries()
        check("4.2 exactly one entry stands", after4.size == 1)
        val e4 = after4.firstOrNull()
        check(
            "4.3 the entry carries every field",
            e4 != null && e4.ts > 0L && e4.blockerId == "permission-denied" &&
                e4.blockerName == NovaWallMechanics.blocker("permission-denied")!!.name &&
                e4.road == "NovaPivot road" && e4.detail == "the system refused the permission" &&
                e4.action == "named the wall and offered the documented roads" &&
                e4.outcome == "settled canned, log only" && e4.line.isNotBlank()
        )
        check("4.4 no entry written for it — yours is false", e4 != null && !e4.yours)
        check(
            "4.5 entryFor composes the same hit purely",
            e4 != null && NovaBlockerLog.entryFor(
                e4.ts, "permission-denied", "NovaPivot road", "the system refused the permission",
                "named the wall and offered the documented roads", "settled canned, log only", noEntries
            ) == e4
        )

        // ---------- 5. HIT — YOURS ----------
        val hisEntries = NovaWallMechanics.withEntry(noEntries, "permission-denied", SENTINEL)
        val show5 = NovaBlockerLog.recordHit(
            "permission-denied", "NovaPivot road", "the system refused the permission",
            "worked it his way", "settled canned, log only",
            hisEntries, logOnlyDisplay
        )
        val e5 = NovaBlockerLog.entries().lastOrNull()
        check("5.1 with his entry written the hit still stays log-only by default", !show5)
        check("5.2 the hit records yours=true", e5 != null && e5.yours && e5.blockerId == "permission-denied")
        check(
            "5.3 his steering itself is unchanged by the hit",
            NovaWallMechanics.steeringFor("permission-denied", hisEntries)?.contains(SENTINEL) == true &&
                NovaWallMechanics.isWritten(hisEntries, "permission-denied")
        )

        // ---------- 6. HIT — SHOW IN CHAT ----------
        val chatDisplay = NovaWallMechanics.withDisplay(logOnlyDisplay, "permission-denied", NovaWallMechanics.DISPLAY_CHAT)
        val before6 = NovaBlockerLog.entries().size
        val show6 = NovaBlockerLog.recordHit(
            "permission-denied", "NovaPivot road", "the system refused the permission",
            "named the wall and offered the documented roads", "posted in chat as well",
            noEntries, chatDisplay
        )
        check("6.1 a chat-mode hit returns show", show6)
        check(
            "6.2 the entry still stands — the log keeps everything",
            NovaBlockerLog.entries().size == before6 + 1 &&
                NovaBlockerLog.entries().lastOrNull()?.outcome == "posted in chat as well"
        )

        // ---------- 7. HIT — GENERIC ----------
        val show7 = NovaBlockerLog.recordHit(
            "blocked-generic", "canned reportFor road", "a BLOCKED result naming no reality-table row",
            "named the wall", "settled canned, log only",
            noEntries, logOnlyDisplay
        )
        val e7 = NovaBlockerLog.entries().lastOrNull()
        check(
            "7.1 blocked-generic records under its own id and census name",
            !show7 && e7 != null && e7.blockerId == "blocked-generic" &&
                e7.blockerName == NovaWallMechanics.blocker("blocked-generic")!!.name &&
                e7.line.isNotBlank()
        )

        // ---------- 8. DELETE ----------
        clearLog()
        NovaBlockerLog.recordHit(
            "permission-denied", "road one", "detail one", "action one", "outcome one",
            noEntries, logOnlyDisplay
        )
        NovaBlockerLog.recordHit(
            "linux-not-set-up", "road two", "detail two", "action two", "outcome two",
            noEntries, logOnlyDisplay
        )
        val two = NovaBlockerLog.entries()
        check("8.1 two entries stand", two.size == 2)
        val secondBefore = two.getOrNull(1)
        check("8.2 deleteAt(first) lands", NovaBlockerLog.deleteAt(0))
        val after8 = NovaBlockerLog.entries()
        check(
            "8.3 exactly the first is gone; the other stands whole",
            after8.size == 1 && secondBefore != null && after8.firstOrNull() == secondBefore
        )
        check(
            "8.4 deleteAt out of range is false and removes nothing",
            !NovaBlockerLog.deleteAt(5) && !NovaBlockerLog.deleteAt(-1) &&
                NovaBlockerLog.entries().size == 1
        )

        // ---------- 9. RESET SURVIVAL ----------
        val rootJson = JSONObject()
        rootJson.put(
            NovaBlockerLog.STORE_KEY,
            JSONArray(NovaStore.store().optJSONArray(NovaBlockerLog.STORE_KEY)?.toString() ?: "[]")
        )
        val wmRecord = NovaWallMechanics.entriesToJson(hisEntries)
        wmRecord.put("display", NovaWallMechanics.displayToJson(chatDisplay))
        val settingsJson = JSONObject()
            .put("userName", "Sentinel Name")
            .put(NovaWallMechanics.STORE_KEY, wmRecord)
        rootJson.put("settings", settingsJson)
        rootJson.put("chats", JSONArray().put(JSONObject().put("id", "c1")))
        val logBefore = rootJson.getJSONArray(NovaBlockerLog.STORE_KEY).toString()
        val wmBefore = rootJson.getJSONObject("settings").getJSONObject(NovaWallMechanics.STORE_KEY).toString()
        NovaSystemResetCore.resetRoot(rootJson, JSONObject().put("userName", ""))
        check(
            "9.1 the blockerLog array stands byte-for-byte across the reset",
            rootJson.has(NovaBlockerLog.STORE_KEY) &&
                rootJson.getJSONArray(NovaBlockerLog.STORE_KEY).toString() == logBefore
        )
        check(
            "9.2 wallMechanics — entries AND display — stands carried across",
            rootJson.getJSONObject("settings").getJSONObject(NovaWallMechanics.STORE_KEY)
                .toString() == wmBefore &&
                NovaWallMechanics.displayFromJson(
                    rootJson.getJSONObject("settings").optJSONObject(NovaWallMechanics.STORE_KEY)
                )["permission-denied"] == NovaWallMechanics.DISPLAY_CHAT &&
                NovaWallMechanics.entriesFromJson(
                    rootJson.getJSONObject("settings").optJSONObject(NovaWallMechanics.STORE_KEY)
                )["permission-denied"] == SENTINEL
        )
        check(
            "9.3 blockerLog is not a reset root key",
            NovaBlockerLog.STORE_KEY !in NovaSystemResetCore.RESET_ROOT_KEYS
        )
        check(
            "9.4 the reset still ran around them (chats reset, picks re-seeded)",
            !rootJson.has("chats") || rootJson.optJSONArray("chats")?.length() == 0
        )

        // ---------- 10. CHAT SILENCE (source needles) ----------
        val chatSrc = src("NovaChat.kt")
        val settleIdx = chatSrc.indexOf("NovaTurnWall.reportFor(")
        val settleWindow = if (settleIdx >= 0) {
            chatSrc.substring(maxOf(0, settleIdx - 2500), minOf(chatSrc.length, settleIdx + 800))
        } else ""
        check("10.1 NovaChat's canned wall settle exists", settleIdx >= 0)
        check(
            "10.2 the settle routes through the blocker log (the hit is recorded at the settle)",
            settleWindow.contains("blockerLogHit(") && chatSrc.contains("NovaBlockerLog.recordHit(")
        )
        check(
            "10.3 the report posts only when the hit returns show (the append is gated on it)",
            settleWindow.contains("if (cannedShows)") &&
                settleWindow.contains("appendNovaWithSteps(ctx, report)")
        )
        val doorsSrc = src("NovaChatDoors.kt")
        check(
            "10.4 NovaChatDoors' censused wall compositions route through the blocker log",
            doorsSrc.contains("doorBlockerHit(") && doorsSrc.contains("NovaChat.blockerLogHit(")
        )

        // ---------- 11. TOGGLE (source needles) ----------
        val settingsSrc = src("NovaSettings.kt")
        check(
            "11.1 the blocker pad carries a \"Show in chat\" switch",
            settingsSrc.contains("\"Show in chat\"")
        )
        check(
            "11.2 the switch is wired to saveDisplayMode",
            settingsSrc.contains("NovaWallMechanics.saveDisplayMode(")
        )
        check(
            "11.3 the switch flips between the two display modes",
            settingsSrc.contains("NovaWallMechanics.DISPLAY_CHAT") &&
                settingsSrc.contains("NovaWallMechanics.DISPLAY_LOG")
        )
        check(
            "11.4 the list rows mark both modes (chat shown / log only)",
            settingsSrc.contains("\"IN CHAT\"") && settingsSrc.contains("LOG ONLY")
        )

        if (failures == 0) {
            println("BLOCKERLOG FIXTURE: ALL PASS")
        } else {
            println("BLOCKERLOG FIXTURE: $failures FAIL")
            kotlin.system.exitProcess(1)
        }
    }
}
