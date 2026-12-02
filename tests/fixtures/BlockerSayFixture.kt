package com.nova.agent

import org.json.JSONArray
import java.io.File

/**
 * BlockerSayFixture — host proof for BUILD 96
 * (owner word 2026-11-28: "Build it — my words become
 * what they say"): on the PROGRAM road only, when he has
 * written on a program-system blocker's pad, his text
 * becomes what the blocker SAYS — the blocker log entry's
 * line AND the chat narration when his Show-in-chat
 * toggle is on — composed through ONE seam
 * (NovaBlockerLog.programSaying) so the two surfaces can
 * never disagree. The hit's facts stay in the entry's own
 * fields. Nothing written (or his text deleted) → the
 * built-in composed line stands byte-for-byte. The three
 * chat roads into recordHit (NovaChat / NovaChatDoors /
 * NovaAutoRun) are untouched: through recordHit, his text
 * still only marks the hit yours — it never becomes the
 * line.
 *
 * Legs:
 *  1. SEAM (pure): unwritten, programSaying IS entryFor's
 *     line byte-for-byte and entryForProgram == entryFor
 *     whole; written, programSaying IS his text verbatim
 *     and entryForProgram differs from entryFor in the
 *     line alone, every fact field equal.
 *  2. PROGRAM HIT, LOG ONLY (through the store): written
 *     → the entry's line IS his text, the facts stand
 *     unchanged, yours=true, answers false, and NOTHING
 *     lands in chat; unwritten → the composed line,
 *     byte-identical, nothing in chat.
 *  3. PROGRAM HIT, SHOW IN CHAT: written → answers true,
 *     the log line IS his text, and the chat's newest
 *     message is a note carrying the SAME string;
 *     unwritten → the chat note carries the composed line,
 *     identical to the log line.
 *  4. DELETED TEXT: write → hit says his text; delete →
 *     the next hit's line and narration are the built-in
 *     composed line again.
 *  5. OLD ROADS UNCHANGED: recordHit (the chat roads'
 *     shared seam) with his text written — for a standing
 *     blocker AND for a program blocker id — still
 *     records entryFor's composed line, never his text;
 *     entryFor itself is unmoved.
 *  6. UNKNOWN ID: programHit stays safe — answers false,
 *     the entry stands under the raw id with the composed
 *     line, nothing in chat.
 *  7. SOURCE NEEDLES: the seam lives in NovaBlockerLog
 *     and programHit routes through it; the three chat
 *     roads name no programSaying; NovaChat's road into
 *     recordHit stands.
 *
 * Usage: BlockerSayFixture <tempdir> <tree-root>
 */
object BlockerSayFixture {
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

    private val SENTINEL = "SENTINEL-SAY-96: my words stand here — say it this way until I change it"

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }

        val emptyEntries = NovaWallMechanics.entriesFromJson(null)

        // ---------- 1. SEAM (pure) ----------
        val road1 = "speaker · elevenlabs road"
        val detail1 = "the ElevenLabs breaker is open after a failure"
        val action1 = "speak"
        val outcome1 = "nothing was spoken"
        val builtIn1 = NovaBlockerLog.entryFor(0L, "speaker-road-down", road1, detail1, action1, outcome1, emptyEntries)
        check(
            "1.1 unwritten: programSaying is entryFor's composed line, byte-for-byte",
            NovaBlockerLog.programSaying("speaker-road-down", action1, outcome1, emptyEntries) == builtIn1.line &&
                builtIn1.line == NovaBlockerLog.composeLine("Speaker road down", false, action1, outcome1)
        )
        check(
            "1.2 unwritten: entryForProgram == entryFor, the whole entry",
            NovaBlockerLog.entryForProgram(0L, "speaker-road-down", road1, detail1, action1, outcome1, emptyEntries) == builtIn1
        )
        val hisEntries = NovaWallMechanics.withEntry(emptyEntries, "speaker-road-down", SENTINEL)
        check(
            "1.3 written: programSaying is his text verbatim",
            NovaBlockerLog.programSaying("speaker-road-down", action1, outcome1, hisEntries) == SENTINEL
        )
        val progEntry = NovaBlockerLog.entryForProgram(0L, "speaker-road-down", road1, detail1, action1, outcome1, hisEntries)
        val plainEntry = NovaBlockerLog.entryFor(0L, "speaker-road-down", road1, detail1, action1, outcome1, hisEntries)
        check(
            "1.4 written: entryForProgram differs from entryFor in the line alone — his text there, every fact field equal",
            progEntry.line == SENTINEL && plainEntry.line != SENTINEL &&
                progEntry.copy(line = plainEntry.line) == plainEntry &&
                progEntry.yours && progEntry.road == road1 && progEntry.detail == detail1 &&
                progEntry.action == action1 && progEntry.outcome == outcome1
        )
        check(
            "1.5 the seam reads every program blocker the same way (a second id, unwritten and written)",
            NovaBlockerLog.programSaying("export-failed", "collect the account's data", "that tree was left out of the export", emptyEntries) ==
                NovaBlockerLog.entryFor(0L, "export-failed", "r", "d", "collect the account's data", "that tree was left out of the export", emptyEntries).line &&
                NovaBlockerLog.programSaying(
                    "export-failed", "collect the account's data", "that tree was left out of the export",
                    NovaWallMechanics.withEntry(emptyEntries, "export-failed", SENTINEL)
                ) == SENTINEL
        )

        // ---------- store + chat helpers ----------
        NovaStore.init(dir)
        fun clearLog() {
            NovaStore.store().put(NovaBlockerLog.STORE_KEY, JSONArray())
            NovaStore.saveNow()
        }
        fun chatNotes(): List<String> {
            val msgs = NovaChat.activeChat().optJSONArray("messages") ?: return emptyList()
            val out = mutableListOf<String>()
            for (i in 0 until msgs.length()) {
                val m = msgs.optJSONObject(i) ?: continue
                if (m.optString("kind") == "note") out.add(m.optString("text"))
            }
            return out
        }
        clearLog()

        // ---------- 2. PROGRAM HIT, LOG ONLY ----------
        NovaWallMechanics.saveEntry("speaker-road-down", SENTINEL)
        val notesBefore2 = chatNotes().size
        val show2 = NovaBlockerLog.programHit(
            "speaker-road-down", road1, detail1, action1, outcome1
        )
        val e2 = NovaBlockerLog.entries().lastOrNull()
        check(
            "2.1 written + log only: answers false, the log line IS his text, the facts stand unchanged, yours=true",
            !show2 && e2 != null && e2.line == SENTINEL && e2.yours &&
                e2.road == road1 && e2.detail == detail1 && e2.action == action1 && e2.outcome == outcome1
        )
        check(
            "2.2 written + log only: nothing lands in chat",
            chatNotes().size == notesBefore2
        )
        clearLog()
        val show2b = NovaBlockerLog.programHit(
            "export-failed", "export · collect data", "a data tree could not be walked",
            "collect the account's data", "that tree was left out of the export"
        )
        val e2b = NovaBlockerLog.entries().lastOrNull()
        check(
            "2.3 unwritten + log only: the composed line stands byte-identical, nothing in chat",
            !show2b && e2b != null &&
                e2b.line == NovaBlockerLog.composeLine("Export failed", false, "collect the account's data", "that tree was left out of the export") &&
                chatNotes().size == notesBefore2
        )

        // ---------- 3. PROGRAM HIT, SHOW IN CHAT ----------
        NovaWallMechanics.saveEntry("job-not-run", SENTINEL)
        NovaWallMechanics.saveDisplayMode("job-not-run", NovaWallMechanics.DISPLAY_CHAT)
        clearLog()
        val show3 = NovaBlockerLog.programHit(
            "job-not-run", "cron · missed", "job “Rounds” was due 09:00",
            "run the scheduled job", "the run was missed"
        )
        val e3 = NovaBlockerLog.entries().lastOrNull()
        val notes3 = chatNotes()
        check(
            "3.1 written + chat: answers true, the log line IS his text, and the chat narration IS the same string",
            show3 && e3 != null && e3.line == SENTINEL &&
                notes3.isNotEmpty() && notes3.last() == SENTINEL && notes3.last() == e3.line
        )
        NovaWallMechanics.saveDisplayMode("connector-down", NovaWallMechanics.DISPLAY_CHAT)
        clearLog()
        val notesBefore3b = chatNotes().size
        val show3b = NovaBlockerLog.programHit(
            "connector-down", "connectors · tool", "the connector answered 503",
            "call the connector", "the call did not land"
        )
        val e3b = NovaBlockerLog.entries().lastOrNull()
        val notes3b = chatNotes()
        check(
            "3.2 unwritten + chat: the chat narration is the composed line, identical to the log line",
            show3b && e3b != null && notes3b.size == notesBefore3b + 1 &&
                notes3b.last() == e3b.line &&
                e3b.line == NovaBlockerLog.composeLine("Connector not connected", false, "call the connector", "the call did not land")
        )

        // ---------- 4. DELETED TEXT ----------
        NovaWallMechanics.saveEntry("mail-not-sent", SENTINEL)
        NovaWallMechanics.saveDisplayMode("mail-not-sent", NovaWallMechanics.DISPLAY_CHAT)
        clearLog()
        NovaBlockerLog.programHit(
            "mail-not-sent", "support mail · send", "no route", "send the support mail", "the mail did not go out"
        )
        val saidHis = NovaBlockerLog.entries().lastOrNull()?.line == SENTINEL &&
            chatNotes().lastOrNull() == SENTINEL
        NovaWallMechanics.saveEntry("mail-not-sent", "")
        clearLog()
        NovaBlockerLog.programHit(
            "mail-not-sent", "support mail · send", "no route", "send the support mail", "the mail did not go out"
        )
        val e4 = NovaBlockerLog.entries().lastOrNull()
        check(
            "4.1 deleted: his text said it while it stood; once deleted, the built-in composed line returns in the log and in chat",
            saidHis && e4 != null &&
                e4.line == NovaBlockerLog.composeLine("Mail didn't send", false, "send the support mail", "the mail did not go out") &&
                chatNotes().lastOrNull() == e4.line
        )

        // ---------- 5. OLD ROADS UNCHANGED ----------
        val logOnlyDisplay = NovaWallMechanics.displayFromJson(null)
        clearLog()
        val hisOld = NovaWallMechanics.withEntry(emptyEntries, "permission-denied", SENTINEL)
        NovaBlockerLog.recordHit(
            "permission-denied", "NovaPivot road", "the system refused the permission",
            "worked it his way", "settled canned, log only",
            hisOld, logOnlyDisplay
        )
        val e5 = NovaBlockerLog.entries().lastOrNull()
        check(
            "5.1 recordHit, standing blocker, his text written: the entry is entryFor's, the line the composed line — never his text",
            e5 != null && e5.yours && e5.line != SENTINEL &&
                e5 == NovaBlockerLog.entryFor(
                    e5.ts, "permission-denied", "NovaPivot road", "the system refused the permission",
                    "worked it his way", "settled canned, log only", hisOld
                )
        )
        clearLog()
        val hisProg = NovaWallMechanics.withEntry(emptyEntries, "speaker-road-down", SENTINEL)
        NovaBlockerLog.recordHit(
            "speaker-road-down", "a chat road", "some detail",
            "some action", "some outcome",
            hisProg, logOnlyDisplay
        )
        val e5b = NovaBlockerLog.entries().lastOrNull()
        check(
            "5.2 recordHit, program blocker id, his text written: still the composed line — the saying seam is program-road only",
            e5b != null && e5b.line == NovaBlockerLog.composeLine("Speaker road down", true, "some action", "some outcome")
        )
        check(
            "5.3 entryFor itself is unmoved: with his entries it still composes name · his wall mechanics · action · outcome",
            NovaBlockerLog.entryFor(0L, "speaker-road-down", "r", "d", "a", "o", hisProg).line ==
                "Speaker road down · his wall mechanics · a · o"
        )

        // ---------- 6. UNKNOWN ID ----------
        clearLog()
        val notesBefore6 = chatNotes().size
        val show6 = NovaBlockerLog.programHit(
            "no-such-blocker", "needle road", "d", "a", "o"
        )
        val e6 = NovaBlockerLog.entries().lastOrNull()
        check(
            "6.1 unknown id: answers false, entry stands under the raw id with the composed line, nothing in chat",
            !show6 && e6 != null && e6.blockerName == "no-such-blocker" &&
                e6.line == NovaBlockerLog.composeLine("no-such-blocker", false, "a", "o") &&
                chatNotes().size == notesBefore6
        )

        // ---------- 7. SOURCE NEEDLES ----------
        val blockerLogSrc = src("NovaBlockerLog.kt")
        check(
            "7.1 the seam lives in NovaBlockerLog and programHit routes its entry through it",
            blockerLogSrc.contains("fun programSaying(") &&
                blockerLogSrc.contains("fun entryForProgram(") &&
                blockerLogSrc.contains("entryForProgram(")
        )
        check(
            "7.2 the three chat roads name no programSaying — the seam is the program road's alone",
            !src("NovaChat.kt").contains("programSaying") &&
                !src("NovaChatDoors.kt").contains("programSaying") &&
                !src("NovaAutoRun.kt").contains("programSaying")
        )
        check(
            "7.3 NovaChat's road into the shared recordHit stands",
            src("NovaChat.kt").contains("NovaBlockerLog.recordHit(")
        )

        println("BLOCKERSAY SUMMARY: $checks checks, $failures failures")
        if (failures == 0) {
            println("BLOCKERSAY FIXTURE: ALL PASS")
        } else {
            println("BLOCKERSAY FIXTURE: $failures FAIL")
            kotlin.system.exitProcess(1)
        }
    }
}
