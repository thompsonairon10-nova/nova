package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Calendar
import java.util.TimeZone

/**
 * Vc68DueDateFixture — host proof for vc68 Track B (P3: real
 * due-date fields; owner charter proposal P3 approved
 * 2026-11-17 07:22 EST), following the retired
 * BriefingFixture's patterns (same check/tally discipline,
 * UTC forced for deterministic day boundaries, project root
 * as args[0]).
 *
 * vc133 RE-SCOPE, pre-freeze (2026-11-20, vc133 charter —
 * the automatic day briefing is removed entire): §3 (door
 * conversion) and §4 (briefing core) are DELETED with
 * their subjects — NovaBriefingDoor.inputsFrom and
 * NovaBriefing's datedLine/compose die with the briefing.
 * §2's read-back is re-homed from NovaBriefingDoor
 * .inputsFrom to NovaDueDate.readDueAt applied to the
 * loaded records (same four cases, same intents), and
 * §5's final NovaBriefing.kt leg is deleted with the
 * file. NovaDueDate itself STAYS (the tabs' subtitles
 * and the reminder planner read it), so §1, §2 and the
 * surviving §5 legs stand entire. NovaBriefing.DAY_MS is
 * replaced by a local 86_400_000L day constant.
 *
 * Pins:
 *  1. Field law (NovaDueDate, the one definition) — a record
 *     with no `dueAt` key (every legacy record) reads undated
 *     and reading never mutates it; set → the key holds the
 *     epoch-ms due day; 0 / JSON null stored values read as
 *     undated, NEVER as a 1970 date; clear REMOVES the key (a
 *     cleared record is shape-identical to a legacy one); the
 *     yyyy-MM-dd editor text parses strictly (no guessed
 *     dates) and round-trips through the formatter.
 *  2. Persistence — dated goals survive the real
 *     NovaStore save → file → load path (init in a temp dir,
 *     saveNow, re-parse the written file) with the due day
 *     intact, and a cleared record's file body carries no
 *     `dueAt` key at all; the same values survive a bare
 *     JSONObject string round-trip (the store's own format).
 *     (vc88 re-pin: the tasks legs retired with the tasks
 *     layer, Change 6 — goals + ideas keep due dates.)
 *     (vc133 re-home: the loaded records are read back
 *     through NovaDueDate.readDueAt — see the header note.)
 *  5. Surface wiring (source pins) —
 *     the goal detail page, the goals list and the furniture
 *     editor all edit the field through NovaDueDate.
 *
 * What this does NOT prove: on-device rendering of the new
 * editors (the A16 eyeball is the acceptance gate).
 *
 * Usage: Vc68DueDateFixture <projectRoot>
 */
object Vc68DueDateFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        val project = File(args[0])

        // Fixed "now": 2026-11-17 09:00 UTC (same anchor as
        // the retired BriefingFixture used, so the fixtures
        // of that era read together).
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.set(2026, Calendar.NOVEMBER, 17, 9, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val now = cal.timeInMillis
        // vc133 correction, pre-freeze (2026-11-20): the day
        // length was NovaBriefing.DAY_MS — the constant dies
        // with the briefing composer, so the day is a local
        // constant here (86_400_000L, the same value).
        val day = 86_400_000L
        val today = NovaDueDate.startOfDay(now)
        val dueToday = today
        val dueTomorrow = today + day
        val dueOverdue = today - 2 * day // Nov 15
        val dueUpcoming = today + 3 * day // Nov 20
        val dueNextYear = NovaDueDate.parseDueDateText("2027-01-05")!!

        // ---------- 1. field law ----------
        val legacy = JSONObject().put("id", "g1").put("text", "Legacy goal")
            .put("ts", now - day).put("done", false)
        check("field: legacy record without dueAt reads undated", NovaDueDate.readDueAt(legacy) == null)
        check("field: reading a legacy record does not add the key", !legacy.has(NovaDueDate.KEY))

        val rec = JSONObject().put("id", "t1").put("text", "Dated task")
            .put("ts", now - day).put("done", false)
        NovaDueDate.writeDueAt(rec, dueUpcoming)
        check("field: set writes the epoch-ms due day under dueAt",
            rec.has(NovaDueDate.KEY) && rec.optLong(NovaDueDate.KEY) == dueUpcoming &&
                NovaDueDate.readDueAt(rec) == dueUpcoming)
        NovaDueDate.writeDueAt(rec, null)
        check("field: clear REMOVES the key (not 0) and reads undated",
            !rec.has(NovaDueDate.KEY) && NovaDueDate.readDueAt(rec) == null)
        NovaDueDate.writeDueAt(rec, dueToday)
        NovaDueDate.writeDueAt(rec, 0L)
        check("field: writing 0 clears rather than storing a 1970 date",
            !rec.has(NovaDueDate.KEY) && NovaDueDate.readDueAt(rec) == null)

        val zeroRec = JSONObject().put("text", "Zero").put("dueAt", 0L)
        check("field: a stored 0 reads as undated, never 0-as-a-date", NovaDueDate.readDueAt(zeroRec) == null)
        val nullRec = JSONObject().put("text", "Null").put("dueAt", JSONObject.NULL)
        check("field: a stored JSON null reads as undated", NovaDueDate.readDueAt(nullRec) == null)

        check("field: editor text parses to start of the due day",
            NovaDueDate.parseDueDateText("2026-11-20") == dueUpcoming)
        check("field: formatter round-trips the parser",
            NovaDueDate.formatDueDateText(dueUpcoming) == "2026-11-20" &&
                NovaDueDate.formatDueDateText(null) == "")
        check("field: strict parse rejects impossible and free-text dates (no guessing)",
            NovaDueDate.parseDueDateText("2026-13-40") == null &&
                NovaDueDate.parseDueDateText("next friday") == null &&
                NovaDueDate.parseDueDateText("2026-11-20x") == null &&
                NovaDueDate.parseDueDateText("") == null)

        // ---------- 2. persistence through the real store ----------
        val storeDir = File(System.getProperty("java.io.tmpdir"), "vc68-due-${System.nanoTime()}")
        storeDir.mkdirs()
        NovaStore.init(storeDir)
        val sGoals = JSONArray().put(
            JSONObject().put("id", "g1").put("text", "Ship the Nova build")
                .put("ts", now - day).put("done", false).also { NovaDueDate.writeDueAt(it, dueToday) }
        )
        // vc88 RE-PIN (Change 6): the tasks-array legs of this
        // section are retired with the tasks layer — the same
        // persistence cases now ride goal records (NovaDueDate
        // is record-generic; goals + ideas keep due dates).
        val sMoreGoals = JSONArray()
            .put(
                JSONObject().put("id", "g2").put("text", "File the taxes")
                    .put("ts", now - day).put("done", false).also { NovaDueDate.writeDueAt(it, dueOverdue) }
            )
            .put(
                JSONObject().put("id", "g3").put("text", "Cleared goal")
                    .put("ts", now - day).put("done", false)
                    .also { NovaDueDate.writeDueAt(it, dueTomorrow); NovaDueDate.writeDueAt(it, null) }
            )
            .put(JSONObject().put("id", "g4").put("text", "Legacy goal").put("ts", now - day).put("done", false))
        for (i in 0 until sMoreGoals.length()) sGoals.put(sMoreGoals.get(i))
        NovaStore.store().put("goals", sGoals)
        NovaStore.saveNow()
        val storeFile = File(File(storeDir, NovaStore.STORE_DIR), NovaStore.STORE_FILE)
        check("store: saveNow wrote the store file", storeFile.isFile)
        val loaded = JSONObject(storeFile.readText(Charsets.UTF_8))
        // vc133 re-home, pre-freeze (2026-11-20): the
        // read-back stood on NovaBriefingDoor.inputsFrom,
        // which dies with the briefing door. The same four
        // cases now read the loaded records directly
        // through NovaDueDate.readDueAt — the surviving
        // sanctioned read (the tabs and the planner read
        // the same way). Cases and intents unchanged.
        val loadedGoals = loaded.optJSONArray("goals")
        fun loadedGoal(text: String): JSONObject {
            for (i in 0 until loadedGoals.length()) {
                val g = loadedGoals.optJSONObject(i) ?: continue
                if (g.optString("text") == text) return g
            }
            return JSONObject()
        }
        check("store: set date persists through save/load (goal due today)",
            NovaDueDate.readDueAt(loadedGoal("Ship the Nova build")) == dueToday)
        check("store: set date persists through save/load (goal overdue)",
            NovaDueDate.readDueAt(loadedGoal("File the taxes")) == dueOverdue)
        check("store: cleared goal loads undated and its record carries no dueAt key",
            NovaDueDate.readDueAt(loadedGoal("Cleared goal")) == null &&
                !loadedGoal("Cleared goal").has(NovaDueDate.KEY))
        check("store: legacy goal loads undated, no crash, no key invented on save",
            NovaDueDate.readDueAt(loadedGoal("Legacy goal")) == null &&
                !loadedGoal("Legacy goal").has(NovaDueDate.KEY))

        val roundTrip = JSONObject(loaded.toString())
        check("store: a bare JSON string round-trip keeps the due day",
            NovaDueDate.readDueAt(roundTrip.optJSONArray("goals").optJSONObject(0)) == dueToday)

        // ---------- 3. door conversion — DELETED in vc133 ----------
        // vc133 RE-SCOPE, pre-freeze (2026-11-20, vc133
        // charter): this section pinned NovaBriefingDoor
        // .inputsFrom's dueAt mapping. The door is REMOVED
        // entire with the briefing, so the section retires
        // with its subject. The mapping's surviving truth —
        // absent and 0 read as undated — is NovaDueDate
        // .readDueAt's law, pinned in §1 and exercised on
        // the loaded records in §2.

        // ---------- 4. briefing core — DELETED in vc133 ----------
        // vc133 RE-SCOPE, pre-freeze (2026-11-20, vc133
        // charter): this section pinned NovaBriefing
        // .compose's dated-goal wording and datedLine. The
        // composer is REMOVED entire with the briefing, so
        // the section retires with its subject. (Its vc88
        // re-pin history — the tasks leg's removal — is
        // superseded by this removal.)

        // ---------- 5. surface wiring (source pins) ----------
        val dueSrc = File(project, "src/com/nova/agent/NovaDueDate.kt")
        check("surface: NovaDueDate.kt is in the tree (the one field definition)", dueSrc.isFile)
        val screens2 = File(project, "src/com/nova/agent/NovaScreens2.kt").readText()
        check("surface: goal detail page edits the due date through NovaDueDate (set + clear)",
            screens2.contains("NovaDueDate.writeDueAt(goal") && screens2.contains("Clear due date") &&
                screens2.contains("NovaDueDate.parseDueDateText"))
        val screens = File(project, "src/com/nova/agent/NovaScreens.kt").readText()
        check("surface: furniture editor (goals/ideas surfaces) edits the due date through NovaDueDate",
            screens.contains("NovaDueDate.writeDueAt(item") && screens.contains("Save due date"))
        // vc133 RE-SCOPE, pre-freeze (2026-11-20, vc133
        // charter): the final §5 leg stood here — a source
        // pin over NovaBriefing.kt's header (the due-date
        // field's absence no longer stated as the standing
        // state). NovaBriefing.kt is REMOVED entire with
        // the briefing, so the leg retires with its file;
        // the removal itself is pinned by
        // Vc133BriefingRemovalFixture's census.

        println("VC68 DUE-DATE FIXTURE: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
