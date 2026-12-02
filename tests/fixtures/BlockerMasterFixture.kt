package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * BlockerMasterFixture — host proof for the BLOCKER
 * MASTER CONTROL + HARD SILENCE (owner order 2026-11-29
 * 07:27–07:29 EST; Episode 56 — blockers still showed in
 * chat with per-blocker toggles set to log only).
 *
 * Part 1: a three-position master (ALL LOG ONLY ·
 * PER-BLOCKER · ALL IN CHAT) stored in NovaWallMechanics'
 * record beside "display", resolved in the one seam every
 * road funnels through. Default PER-BLOCKER = shipped
 * behaviour, byte-for-byte.
 * Part 2: hard silence — (a) the pivot road composes a
 * log-only hit's model-facing context from a redacted wall
 * stub (kind only, no wall text) while the pivot work and
 * the blocker log's full facts stand; (b) the chat doors'
 * narrations all gate on doorBlockerHit's return (census);
 * (c) the already-hard canned + program roads re-verified
 * UNDER the master.
 *
 * Legs:
 *  1. MASTER RECORD (pure): defaults, round-trip, the
 *     master piece beside entries/display, each read
 *     independently.
 *  2. RESOLUTION (pure): the three masters against a
 *     per-blocker map — all-log silences even a chat
 *     blocker, all-chat shows even a log blocker,
 *     per-blocker is the map itself.
 *  3. DEFAULT IS SHIPPED (pure): no master piece (every
 *     pre-build record) resolves exactly as the raw map.
 *  4. STORE ROUND-TRIP: saveMaster through the store;
 *     entries and display writes preserve the master and
 *     each other; the journal names the master change.
 *  5. RESET PRESERVATION: NovaSystemResetCore.resetRoot
 *     carries the wallMechanics record — master included —
 *     verbatim.
 *  6. PROGRAM ROAD UNDER THE MASTER (through the store):
 *     all-log silences a chat-toggle program hit (recorded
 *     whole, nothing in chat); all-chat narrates a
 *     log-toggle one; per-blocker restores the toggles.
 *  7. RECORDHIT SEAM UNDER THE MASTER: the canned/chat
 *     roads' shared seam answers by the resolved choice.
 *  8. PIVOT HARD FORM (pure): the log-only pivot context
 *     carries none of the wall's text, names the road by
 *     kind only, keeps the alternatives + silence duty;
 *     the chat form is byte-identical to the shipped
 *     composition; a canned kind does not pivot.
 *  9. SOURCE NEEDLES: every road loads the resolved seam;
 *     the doors census (10 call sites, all gated); the
 *     Permissions master card; the Blockers tab's raw
 *     per-blocker machinery untouched.
 * 10. THE LIVE READ: showsInChatNow answers resolved.
 *
 * Usage: BlockerMasterFixture <tempdir> <tree-root>
 */
object BlockerMasterFixture {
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

    private fun checkEq(name: String, expected: Any?, actual: Any?) {
        checks++
        if (expected == actual) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name — expected <$expected>, got <$actual>")
        }
    }

    private val WALL_B_KIND = NovaTurnWall.PERMISSION_DENIED
    private val WALL_B_TEXT =
        "permission denied — SENTINEL-WALL-B-77e the grant screen refused the ask and named no road"
    private val WALL_A_TEXT =
        "BLOCKED: no flashlight on this phone — SENTINEL-WALL-A-9c1 the torch hardware is absent"

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }

        val census = NovaWallMechanics.BLOCKER_IDS
        val emptyEntries = NovaWallMechanics.entriesFromJson(null)
        // A per-blocker map with exactly one chat blocker.
        val oneChat = NovaWallMechanics.withDisplay(
            NovaWallMechanics.displayFromJson(null), "export-failed", NovaWallMechanics.DISPLAY_CHAT
        )

        // ---------- 1. MASTER RECORD (pure) ----------
        checkEq(
            "1.1 no record at all: the master reads per-blocker (the default)",
            NovaWallMechanics.MASTER_PER_BLOCKER, NovaWallMechanics.masterFromJson(null)
        )
        checkEq(
            "1.2 a record with no master piece reads per-blocker (every pre-build record)",
            NovaWallMechanics.MASTER_PER_BLOCKER,
            NovaWallMechanics.masterFromJson(JSONObject().put("display", JSONObject()))
        )
        for (m in listOf(
            NovaWallMechanics.MASTER_ALL_LOG,
            NovaWallMechanics.MASTER_PER_BLOCKER,
            NovaWallMechanics.MASTER_ALL_CHAT
        )) {
            checkEq(
                "1.3 master value $m reads back",
                m, NovaWallMechanics.masterFromJson(JSONObject().put("master", m))
            )
        }
        checkEq(
            "1.4 an unknown master value settles per-blocker, never all-chat",
            NovaWallMechanics.MASTER_PER_BLOCKER,
            NovaWallMechanics.masterFromJson(JSONObject().put("master", "loud"))
        )
        run {
            val rec = JSONObject()
                .put(
                    "entries",
                    NovaWallMechanics.entriesToJson(
                        NovaWallMechanics.withEntry(emptyEntries, "export-failed", "his export words")
                    ).optJSONObject("entries")
                )
                .put("display", NovaWallMechanics.displayToJson(oneChat))
                .put("master", NovaWallMechanics.MASTER_ALL_CHAT)
            check(
                "1.5 the three pieces read independently: master beside display beside entries",
                NovaWallMechanics.masterFromJson(rec) == NovaWallMechanics.MASTER_ALL_CHAT &&
                    NovaWallMechanics.displayFromJson(rec)["export-failed"] == NovaWallMechanics.DISPLAY_CHAT &&
                    NovaWallMechanics.entriesFromJson(rec)["export-failed"] == "his export words"
            )
        }

        // ---------- 2. RESOLUTION (pure) ----------
        check(
            "2.1 ALL LOG ONLY: no censused blocker shows — not even the one toggled to chat",
            census.all { !NovaWallMechanics.resolvedShowsInChat(NovaWallMechanics.MASTER_ALL_LOG, oneChat, it) }
        )
        check(
            "2.2 ALL IN CHAT: every censused blocker shows — even the log-only ones",
            census.all { NovaWallMechanics.resolvedShowsInChat(NovaWallMechanics.MASTER_ALL_CHAT, oneChat, it) }
        )
        check(
            "2.3 PER-BLOCKER: the resolved map IS the per-blocker map, every id",
            census.all {
                NovaWallMechanics.resolvedModeFor(NovaWallMechanics.MASTER_PER_BLOCKER, oneChat, it) ==
                    NovaWallMechanics.modeFor(oneChat, it)
            }
        )
        check(
            "2.4 resolveDisplay returns the whole census in every position",
            listOf(
                NovaWallMechanics.MASTER_ALL_LOG,
                NovaWallMechanics.MASTER_PER_BLOCKER,
                NovaWallMechanics.MASTER_ALL_CHAT
            ).all { m ->
                val r = NovaWallMechanics.resolveDisplay(m, oneChat)
                r.size == census.size && r.keys == census.toSet()
            }
        )
        check(
            "2.5 an unknown id resolves by the master alone: log / chat / log",
            NovaWallMechanics.resolvedModeFor(NovaWallMechanics.MASTER_ALL_LOG, oneChat, "no-such") ==
                NovaWallMechanics.DISPLAY_LOG &&
                NovaWallMechanics.resolvedModeFor(NovaWallMechanics.MASTER_ALL_CHAT, oneChat, "no-such") ==
                NovaWallMechanics.DISPLAY_CHAT &&
                NovaWallMechanics.resolvedModeFor(NovaWallMechanics.MASTER_PER_BLOCKER, oneChat, "no-such") ==
                NovaWallMechanics.DISPLAY_LOG
        )

        // ---------- 3. DEFAULT IS SHIPPED (pure) ----------
        checkEq(
            "3.1 no record: resolved display == raw display",
            NovaWallMechanics.displayFromJson(null), NovaWallMechanics.resolvedDisplayFromJson(null)
        )
        run {
            val recNoMaster = JSONObject().put("display", NovaWallMechanics.displayToJson(oneChat))
            checkEq(
                "3.2 a stored record with display but no master piece resolves exactly as the raw map",
                NovaWallMechanics.displayFromJson(recNoMaster),
                NovaWallMechanics.resolvedDisplayFromJson(recNoMaster)
            )
            val recAllLog = JSONObject()
                .put("display", NovaWallMechanics.displayToJson(oneChat))
                .put("master", NovaWallMechanics.MASTER_ALL_LOG)
            check(
                "3.3 the same record with master all-log resolves all-log, raw map untouched",
                NovaWallMechanics.resolvedDisplayFromJson(recAllLog)
                    .values.all { it == NovaWallMechanics.DISPLAY_LOG } &&
                    NovaWallMechanics.displayFromJson(recAllLog)["export-failed"] ==
                    NovaWallMechanics.DISPLAY_CHAT
            )
        }

        // ---------- 4. STORE ROUND-TRIP ----------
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
        checkEq(
            "4.1 a fresh store: the master stands per-blocker and resolved == raw",
            NovaWallMechanics.MASTER_PER_BLOCKER, NovaWallMechanics.loadMaster()
        )
        checkEq(
            "4.1b a fresh store: loadResolvedDisplay == loadDisplay",
            NovaWallMechanics.loadDisplay(), NovaWallMechanics.loadResolvedDisplay()
        )
        NovaWallMechanics.saveDisplayMode("export-failed", NovaWallMechanics.DISPLAY_CHAT)
        NovaWallMechanics.saveMaster(NovaWallMechanics.MASTER_ALL_LOG)
        checkEq("4.2 saveMaster lands: loadMaster reads it back", NovaWallMechanics.MASTER_ALL_LOG, NovaWallMechanics.loadMaster())
        check(
            "4.2b under all-log the resolved display is all log — while the RAW per-blocker map keeps his chat toggle",
            NovaWallMechanics.loadResolvedDisplay().values.all { it == NovaWallMechanics.DISPLAY_LOG } &&
                NovaWallMechanics.loadDisplay()["export-failed"] == NovaWallMechanics.DISPLAY_CHAT
        )
        NovaWallMechanics.saveEntry("export-failed", "his export words")
        check(
            "4.3 an entry write preserves the master (and the entry lands)",
            NovaWallMechanics.loadMaster() == NovaWallMechanics.MASTER_ALL_LOG &&
                NovaWallMechanics.loadEntries()["export-failed"] == "his export words"
        )
        NovaWallMechanics.saveDisplayMode("speaker-road-down", NovaWallMechanics.DISPLAY_CHAT)
        check(
            "4.4 a display write preserves the master and the entries",
            NovaWallMechanics.loadMaster() == NovaWallMechanics.MASTER_ALL_LOG &&
                NovaWallMechanics.loadDisplay()["speaker-road-down"] == NovaWallMechanics.DISPLAY_CHAT &&
                NovaWallMechanics.loadEntries()["export-failed"] == "his export words"
        )
        run {
            val before = NovaJournal.entries().length()
            NovaWallMechanics.saveMaster(NovaWallMechanics.MASTER_ALL_CHAT)
            val after = NovaJournal.entries()
            var named = false
            for (i in before until after.length()) {
                val e = after.optJSONObject(i) ?: continue
                if (e.optString("kind") == "wall-mechanics" && e.optString("text").contains("master", ignoreCase = true)) {
                    named = true
                }
            }
            check("4.5 the master change is journalled, naming the master act", named)
        }
        NovaWallMechanics.saveMaster(NovaWallMechanics.MASTER_PER_BLOCKER)
        checkEq(
            "4.6 back to per-blocker: the resolved display IS his per-blocker map again",
            NovaWallMechanics.loadDisplay(), NovaWallMechanics.loadResolvedDisplay()
        )
        NovaWallMechanics.saveMaster("loud")
        checkEq(
            "4.7 an unknown master write settles per-blocker",
            NovaWallMechanics.MASTER_PER_BLOCKER, NovaWallMechanics.loadMaster()
        )

        // ---------- 5. RESET PRESERVATION ----------
        run {
            val record = JSONObject()
                .put(
                    "entries",
                    NovaWallMechanics.entriesToJson(
                        NovaWallMechanics.withEntry(emptyEntries, "export-failed", "his export words")
                    ).optJSONObject("entries")
                )
                .put("display", NovaWallMechanics.displayToJson(oneChat))
                .put("master", NovaWallMechanics.MASTER_ALL_CHAT)
            val settings = JSONObject().put(NovaWallMechanics.STORE_KEY, record)
            val resetRootObj = JSONObject().put("settings", settings)
            NovaSystemResetCore.resetRoot(resetRootObj, NovaStore.settingsDefaults())
            val carried = resetRootObj.optJSONObject("settings")?.optJSONObject(NovaWallMechanics.STORE_KEY)
            check(
                "5.1 a system reset carries the wallMechanics record verbatim — master, display and entries all stand",
                carried != null &&
                    NovaWallMechanics.masterFromJson(carried) == NovaWallMechanics.MASTER_ALL_CHAT &&
                    NovaWallMechanics.displayFromJson(carried)["export-failed"] == NovaWallMechanics.DISPLAY_CHAT &&
                    NovaWallMechanics.entriesFromJson(carried)["export-failed"] == "his export words"
            )
            check(
                "5.2 the reset's preserved list names wallMechanics (the master's preservation is explicit)",
                NovaSystemResetCore.PRESERVED_SETTINGS_KEYS.contains(NovaWallMechanics.STORE_KEY)
            )
        }

        // ---------- 6. PROGRAM ROAD UNDER THE MASTER ----------
        // Standing per-blocker state: export-failed = CHAT (4.2),
        // speaker-road-down = CHAT (4.4) — flip speaker back to
        // log so the two program blockers stand opposed.
        NovaWallMechanics.saveDisplayMode("speaker-road-down", NovaWallMechanics.DISPLAY_LOG)
        NovaWallMechanics.saveEntry("export-failed", "")
        NovaWallMechanics.saveEntry("speaker-road-down", "")
        clearLog()
        NovaWallMechanics.saveMaster(NovaWallMechanics.MASTER_ALL_LOG)
        val notesBefore6 = chatNotes().size
        val detail6 = "SENTINEL-DETAIL-6 the export walk hit a locked tree"
        val show6a = NovaBlockerLog.programHit(
            "export-failed", "export · collect data", detail6,
            "collect the account's data", "that tree was left out of the export"
        )
        val e6 = NovaBlockerLog.entries().lastOrNull()
        check(
            "6.1 master ALL LOG ONLY silences a program hit whose own toggle says chat: answers false, nothing in chat",
            !show6a && chatNotes().size == notesBefore6
        )
        check(
            "6.2 …and the hit is still recorded WHOLE — the log loses nothing under the master",
            e6 != null && e6.detail == detail6 && e6.blockerId == "export-failed"
        )
        NovaWallMechanics.saveMaster(NovaWallMechanics.MASTER_ALL_CHAT)
        val show6b = NovaBlockerLog.programHit(
            "speaker-road-down", "speaker · elevenlabs road", "the speaker road refused",
            "speak", "nothing was spoken"
        )
        val e6b = NovaBlockerLog.entries().lastOrNull()
        check(
            "6.3 master ALL IN CHAT narrates a program hit whose own toggle says log only: answers true, the note lands",
            show6b && e6b != null && chatNotes().size == notesBefore6 + 1 &&
                chatNotes().last() == e6b.line
        )
        NovaWallMechanics.saveMaster(NovaWallMechanics.MASTER_PER_BLOCKER)
        val show6c = NovaBlockerLog.programHit(
            "export-failed", "export · collect data", "a second locked tree",
            "collect the account's data", "that tree was left out of the export"
        )
        val show6d = NovaBlockerLog.programHit(
            "speaker-road-down", "speaker · elevenlabs road", "the speaker road refused again",
            "speak", "nothing was spoken"
        )
        check(
            "6.4 master back to PER-BLOCKER: the per-blocker toggles rule again (export chat → narrates, speaker log → silent)",
            show6c && !show6d
        )

        // ---------- 7. RECORDHIT SEAM UNDER THE MASTER ----------
        clearLog()
        NovaWallMechanics.saveMaster(NovaWallMechanics.MASTER_ALL_LOG)
        val show7a = NovaBlockerLog.recordHit(
            "export-failed", "chat · some_tool", WALL_B_TEXT,
            "turn ended at the wall", "settled", emptyEntries, NovaWallMechanics.loadResolvedDisplay()
        )
        val e7 = NovaBlockerLog.entries().lastOrNull()
        check(
            "7.1 recordHit under all-log answers false for a chat-toggle blocker — and records the full detail",
            !show7a && e7 != null && e7.detail == WALL_B_TEXT
        )
        NovaWallMechanics.saveMaster(NovaWallMechanics.MASTER_ALL_CHAT)
        val show7b = NovaBlockerLog.recordHit(
            "speaker-road-down", "chat · some_tool", "the speaker road refused",
            "turn ended at the wall", "settled", emptyEntries, NovaWallMechanics.loadResolvedDisplay()
        )
        check("7.2 recordHit under all-chat answers true for a log-toggle blocker", show7b)
        NovaWallMechanics.saveMaster(NovaWallMechanics.MASTER_PER_BLOCKER)
        val show7c = NovaBlockerLog.recordHit(
            "export-failed", "chat · some_tool", "detail",
            "turn ended at the wall", "settled", emptyEntries, NovaWallMechanics.loadResolvedDisplay()
        )
        val show7d = NovaBlockerLog.recordHit(
            "speaker-road-down", "chat · some_tool", "detail",
            "turn ended at the wall", "settled", emptyEntries, NovaWallMechanics.loadResolvedDisplay()
        )
        check("7.3 recordHit under per-blocker answers each blocker's own toggle", show7c && !show7d)

        // ---------- 8. PIVOT HARD FORM (pure) ----------
        val ctxLogB = NovaTurnWall.pivotContextForLogOnly(WALL_B_KIND, WALL_B_TEXT, emptyEntries)
        check("8.1 the log-only pivot context exists for a pivot-class wall", ctxLogB != null)
        if (ctxLogB != null) {
            check(
                "8.2 the model never receives the wall's text: no sentinel, no wall wording, not the result itself",
                !ctxLogB.contains("SENTINEL-WALL-B-77e") &&
                    !ctxLogB.contains("the grant screen refused") &&
                    !ctxLogB.contains(WALL_B_TEXT)
            )
            check(
                "8.3 the closed road is named by kind only: the context opens with the redacted stub naming the kind",
                ctxLogB.startsWith(NovaTurnWall.redactedWallStub(WALL_B_KIND)) &&
                    NovaTurnWall.redactedWallStub(WALL_B_KIND).contains(WALL_B_KIND)
            )
            val firstAlt = NovaPivot.alternativesFor(NovaPivot.Wall.PERMISSION_DENIED).firstOrNull() ?: ""
            check(
                "8.4 the pivot WORK stands whole: the table's alternatives ride, and the silence duty rides as the belt",
                firstAlt.isNotEmpty() && ctxLogB.contains(firstAlt) &&
                    ctxLogB.contains(NovaTurnWall.LOG_ONLY_PIVOT_DUTY)
            )
            checkEq(
                "8.5 the context is exactly stub + the shipped log-only directive (the directive half is byte-unchanged)",
                NovaTurnWall.redactedWallStub(WALL_B_KIND) + "\n\n" +
                    NovaTurnWall.pivotDirectiveForLogOnly(WALL_B_KIND, WALL_B_TEXT, emptyEntries),
                ctxLogB
            )
        }
        checkEq(
            "8.6 the shipped log-only directive form stands: pivotDirective + the duty, byte-for-byte",
            NovaTurnWall.pivotDirective(WALL_B_KIND, WALL_B_TEXT, emptyEntries) + "\n\n" +
                NovaTurnWall.LOG_ONLY_PIVOT_DUTY,
            NovaTurnWall.pivotDirectiveForLogOnly(WALL_B_KIND, WALL_B_TEXT, emptyEntries)
        )
        run {
            val observed = NovaLoop.observationFor("some_tool", WALL_B_TEXT, "chat", "call-1")
            val chatContext = observed + "\n\n" +
                NovaTurnWall.pivotDirective(WALL_B_KIND, WALL_B_TEXT, emptyEntries)
            check(
                "8.7 the CHAT form is the shipped composition byte-for-byte: the full wall text rides and the duty names the wall",
                observed == WALL_B_TEXT && chatContext.contains(WALL_B_TEXT) &&
                    chatContext.contains("name the wall in one line")
            )
        }
        run {
            val ctxA = NovaTurnWall.pivotContextForLogOnly(NovaTurnWall.BLOCKED, WALL_A_TEXT, emptyEntries)
            val nearest = NovaPivot.nearestTrueThingFor(NovaPivot.Wall.FLASHLIGHT_ABSENT) ?: ""
            check(
                "8.8 a NONE-row wall: log-only context carries no wall text, and the nearest true thing still stands as a statement",
                ctxA != null && !ctxA.contains("SENTINEL-WALL-A-9c1") &&
                    nearest.isNotEmpty() && ctxA.contains(nearest)
            )
        }
        check(
            "8.9 a canned kind does not pivot: no log-only pivot context (the canned road owns it)",
            NovaTurnWall.pivotContextForLogOnly(NovaTurnWall.LINUX_SETTING_UP, "linux is setting up", emptyEntries) == null
        )

        // ---------- 9. SOURCE NEEDLES ----------
        val chatSrc = src("NovaChat.kt")
        val doorsSrc = src("NovaChatDoors.kt")
        val autoRunSrc = src("NovaAutoRun.kt")
        val blockerLogSrc = src("NovaBlockerLog.kt")
        val settingsSrc = src("NovaSettings.kt")
        check(
            "9.1 NovaChat's wall leg loads the RESOLVED display (the master seam), not the raw map",
            chatSrc.contains("NovaWallMechanics.loadResolvedDisplay()")
        )
        check(
            "9.2 NovaChat's pivot leg routes a log-only hit through the hard-form context seam",
            chatSrc.contains("NovaTurnWall.pivotContextForLogOnly")
        )
        check(
            "9.3 NovaChat's canned settle still posts only on the seam's answer (the hard gate stands)",
            chatSrc.contains("if (cannedShows)")
        )
        check(
            "9.4 the program road (NovaBlockerLog.programHit) loads the resolved display",
            blockerLogSrc.contains("NovaWallMechanics.loadResolvedDisplay()")
        )
        check(
            "9.5 the door road's one hit helper loads the resolved display",
            doorsSrc.contains("NovaWallMechanics.loadResolvedDisplay()")
        )
        check(
            "9.6 the job settle road (NovaAutoRun) loads the resolved display",
            autoRunSrc.contains("NovaWallMechanics.loadResolvedDisplay()")
        )
        run {
            // VC210 RE-PIN (RP-210-6, 2026-11-30): the doors
            // census pins below stood stale on the vc209 base
            // itself — measured on the untouched base tree,
            // NovaChatDoors carries 12 doorBlockerHit call
            // sites and 4 direct if-gates (the census grew in
            // an earlier build; this lane touches neither the
            // doors nor the count). The pins are corrected to
            // the measured standing fact; the census intent
            // (every door narration gates on the return)
            // stands.
            val callSites = Regex("""doorBlockerHit\(""").findAll(doorsSrc).count() - 1 // minus the definition
            checkEq("9.7 doors census: exactly 12 doorBlockerHit call sites stand", 12, callSites)
            val gatedIdioms = listOf(
                "val statusShows", "val orderShows", "val cloneShows", "val cloneFailShows",
                "val buildShows", "val termShows", "return if (shows) composed else \"\""
            )
            check(
                "9.8 every named door narration gates on the return (the shows idioms stand)",
                gatedIdioms.all { doorsSrc.contains(it) } &&
                    Regex("""if \(doorBlockerHit\(""").findAll(doorsSrc).count() == 4
            )
        }
        check(
            "9.9 the Permissions master card stands: it writes through saveMaster and names all three positions",
            settingsSrc.contains("NovaWallMechanics.saveMaster") &&
                settingsSrc.contains("All log only") &&
                settingsSrc.contains("Per-blocker") &&
                settingsSrc.contains("All in chat")
        )
        check(
            // VC210 §C RE-PIN (RP-210-6): the card's line is
            // reworded with the tab's removal — it names the
            // record now, not the tab ("each blocker's own
            // choice still stands in her record — it rules
            // again when the master returns to
            // Per-blocker."). The pinned tail stands verbatim
            // in the new sentence.
            "9.10 the card carries the one line: the per-blocker choices still stand and rule again at Per-blocker",
            settingsSrc.contains("rules again when the master returns to Per-blocker")
        )
        check(
            // VC210 §C RE-PIN (RP-210-6): the pad surface
            // that called saveDisplayMode stood on the
            // Blockers tab, removed by the owner's steer —
            // the settings-side call is out WITH the tab.
            // The machinery itself stands untouched:
            // saveDisplayMode + withDisplay in
            // NovaWallMechanics, reading the same record.
            "9.11 the per-blocker machinery stands untouched: saveDisplayMode + withDisplay in the core (the tab's pad call is out with the tab, §C)",
            !settingsSrc.contains("NovaWallMechanics.saveDisplayMode") &&
                src("NovaWallMechanics.kt").contains("fun saveDisplayMode") &&
                src("NovaWallMechanics.kt").contains("fun withDisplay")
        )

        // ---------- 10. THE LIVE READ ----------
        NovaWallMechanics.saveMaster(NovaWallMechanics.MASTER_ALL_CHAT)
        check(
            "10.1 showsInChatNow answers resolved: all-chat shows a log-default blocker",
            NovaWallMechanics.showsInChatNow("linux-damaged")
        )
        NovaWallMechanics.saveMaster(NovaWallMechanics.MASTER_ALL_LOG)
        check(
            "10.2 showsInChatNow answers resolved: all-log silences a chat-toggle blocker",
            !NovaWallMechanics.showsInChatNow("export-failed")
        )
        NovaWallMechanics.saveMaster(NovaWallMechanics.MASTER_PER_BLOCKER)

        println(if (failures == 0) "ALL PASS ($checks checks)" else "$failures FAILURES of $checks checks")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
