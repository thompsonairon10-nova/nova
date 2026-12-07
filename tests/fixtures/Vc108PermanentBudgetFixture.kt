package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Vc108PermanentBudgetFixture — host proof for vc108 / Nova
 * v15.5.21, Mechanism 1 (W1, memory limits): the permanent
 * budget (NovaPermanentBudget), demotion by standing flag,
 * the conv-style double-ride fix, and the shelf block cap.
 * Drives the SHIPPED pure core + the shipped NovaContext
 * standing renderers + NovaRetrieval.memoryStage + the
 * NovaStore-backed repromote seam, exactly as shipped.
 *
 * Adaptations of record (Track A §6 → this build):
 *  - The budget constant is the coordinator-ruled 78,000
 *    (REVERIFY-VC108 §1.6: the vc107 all-caps worst case is
 *    ≈70,045, so the draft's 72,000 left less than the
 *    4,000-char floor of standing room).
 *  - F-A2's byte-identity is against the vc107 rendering for
 *    a store with NO conv-style record and all records
 *    standing — the conv-style exclusion is this build's
 *    chartered change and is pinned separately (F-A2c).
 *  - F-A4's journal leg is pinned at the pure seam (a plan
 *    re-run over the post-demotion pool demotes nothing, so
 *    the glue's one-journal-per-event condition fires exactly
 *    once) plus source pins on the glue (the assembly cannot
 *    run host-side: it needs an Android Context for assets).
 *  - F-A7 pins the SHIPPED vc106 Rider 4 form (regression
 *    pin, per the coordinator ruling — not re-implemented),
 *    plus the ruling that SOUL/IDENTITY/USER stay head-kept.
 *
 * Usage: Vc108PermanentBudgetFixture <tempdir> <tree-root>
 */
object Vc108PermanentBudgetFixture {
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

    private fun finish() {
        println("VC108-PERMANENT-BUDGET: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    private fun treeRoot(args: Array<String>): File? {
        val candidates = ArrayList<File>()
        for (a in args) {
            candidates.add(File(a))
            candidates.add(File(a, "tree"))
        }
        candidates.add(File("."))
        candidates.add(File("tree"))
        for (cand in candidates) {
            if (File(cand, "project/src/com/nova/agent/NovaContext.kt").isFile) return cand
        }
        return null
    }

    private fun mem(id: String, text: String, ts: Long, extra: JSONObject.() -> Unit = {}): JSONObject {
        val o = JSONObject().put("id", id).put("text", text).put("ts", ts)
        o.extra()
        return o
    }

    @JvmStatic
    fun main(args: Array<String>) {
        constantsSection()
        fa1Section()
        fa1FloorSection()
        fa2Section()
        fa3Section(args)
        fa4Section(args)
        fa5Section()
        fa6Section(args)
        fa7Section()
        fa8Section()
        finish()
    }

    // ---------- constants of record ----------

    private fun constantsSection() {
        check(
            // RE-PIN (vc140 freeze, freeze addition A2 —
            // owner ask 2026-11-21 12:12 EST "Can you
            // increase it"): the cap rises 78,000 → 79,000
            // to carry the unreadable-message conduct moved
            // into phone-core.txt in the same build.
            // RE-PIN (build 58 freeze, 2026-11-23): the cap
            // rises 79,000 → 80,000 to carry the autonomous-
            // reply conduct (owner orders 2026-11-23) riding
            // phone-core.txt's Area 4 in the same build —
            // the vc140 A2 form.
            // RE-PIN (build 66, 2026-11-23 — the Q12 ruling
            // of the 65 freeze, parent sign-off of record):
            // the cap is RE-DERIVED from the measured worst
            // case under the vc129 rule (measured max + 250,
            // rounded to the nearest 50): fa6's all-caps
            // measure on the final merged 158 tree is 81,340
            // → 81,340 + 250 = 81,590 → 81,600. The fa6 leg
            // below re-measures and must pass on the value,
            // not on the pin.
            // SO-93-5 (parent, 2026-11-27, build 93): re-derived
            // again on the voice strip's chartered docs growth —
            // measured max 81,721 + 250 = 81,971 → 81,950.
            // VC210 §A RE-PIN (RP-210-1, 2026-11-30): the
            // owner's Master Record joins the fixed pool as
            // the prompt's first block (9,345 chars + the
            // 2-char separator ride) — measured max 91,068 +
            // 250 = 91,318 → 91,300 by the vc129 rule.
            // VC210 AMENDMENT RE-PIN (RP-210-9, 2026-11-30):
            // the owner replaced the Master Record with his
            // new version of record (9,224 chars + the 2-char
            // ride = 9,226, 121 under the old ride) — measured
            // max 90,947 + 250 = 91,197 → 91,200 by the same
            // rule.
            // VC211 RE-PIN (RP-211-1 + RP-211-5, 2026-11-30):
            // the cap is RE-DERIVED 91,200 → 96,650 (the §B
            // in-hand ride 2,400 + the §C digest 1,800 + the
            // §D workshop line as extended by §E/§F 1,239 join
            // the permanent part; fa6's measured 96,386 + 250,
            // vc129 rule).
            // VC214 RE-PIN (RP-214-1, 2026-12-01): the cap is
            // RE-DERIVED 96,750 → 98,350 (§SEARCH-ORDER's
            // standing discipline block joins the permanent
            // part, 1,595 decoded chars measured on this tree
            // and carried in fa6's proxy as an explicit term;
            // fa6's measured 98,095 + 250, vc129 rule).
            "const.budget-98350 (78,000 coordinator ruling, raised ~1,000 by vc140 A2, ~1,000 by build 58, re-derived at build 66 from the 81,340 measure, re-derived at build 93 from the 81,721 measure, re-derived at vc210 from the 91,068 measure, re-derived at the vc210 record amendment from the 90,947 measure, re-derived at vc211 from the 96,500 measure, re-derived at vc214 from the 98,095 measure)",
            NovaPermanentBudget.BUDGET_CHARS == 98_350, NovaPermanentBudget.BUDGET_CHARS)
        check("const.floor-4000", NovaPermanentBudget.DEMOTABLE_FLOOR_CHARS == 4_000)
        check("const.recency-floor-10", NovaPermanentBudget.RECENCY_FLOOR_COUNT == 10)
        check("const.hysteresis-90", NovaPermanentBudget.DEMOTE_TO_PERCENT == 90)
        check("const.shelf-cap-2000", NovaSkillShelf.KNOWLEDGE_BLOCK_CAP == 2_000)
        check("const.shelf-named-8", NovaSkillShelf.KNOWLEDGE_NAMED_MAX == 8)
    }

    // ---------- F-A1: budget enforced, exact oldest-first set ----------

    private fun fa1Section() {
        val entries = ArrayList<NovaPermanentBudget.Entry>()
        for (i in 0 until 30) {
            entries.add(NovaPermanentBudget.Entry("g$i", NovaPermanentBudget.Kind.GOAL, 100, 1000L + i, title = "goal $i"))
        }
        for (i in 0 until 120) {
            entries.add(
                NovaPermanentBudget.Entry(
                    "m$i", NovaPermanentBudget.Kind.MEMORY, 100, 2000L + i,
                    pinned = i == 1, isConvStyle = i == 0, title = "memory $i"
                )
            )
        }
        // nonDemotable 70,000 + demotable 15,000 = 85,000 total.
        // vc140 (A2) RE-PIN (pre-freeze, this freeze, with
        // reason): the cap rose 78,000 → 79,000 (the owner's
        // ask), so the arithmetic moves with it — sub-budget
        // 9,000; hysteresis target 8,100 (floor 4,000 does
        // not bind). Demote 6,900 chars: all 30 goals, then
        // the 39 oldest ELIGIBLE memories (m2..m40; m0
        // conv-style and m1 pinned are protected, m110..m119
        // are the newest-10 recency floor). Resulting total
        // 85,000 − 6,900 = 78,100.
        // BUILD 58 RE-PIN (pre-freeze, 2026-11-23, with
        // reason): the cap rose 79,000 → 80,000 (the owner's
        // autonomous-reply conduct rides phone-core in this
        // build), so the arithmetic moves with it again —
        // sub-budget 10,000; hysteresis target 9,000 (floor
        // 4,000 does not bind). Demote 6,000 chars: all 30
        // goals, then the 30 oldest ELIGIBLE memories
        // (m2..m31). Resulting total 85,000 − 6,000 = 79,000.
        // BUILD 66 RE-PIN (pre-freeze, 2026-11-23, with
        // reason): the cap is RE-DERIVED 80,000 → 81,600
        // (the Q12 ruling — fa6's measured 81,340 + 250,
        // vc129 rule; see the const pin), so the arithmetic
        // moves with it again, inputs unchanged — sub-budget
        // 11,600; hysteresis target 10,440 (floor 4,000 does
        // not bind). Demote 4,600 chars: all 30 goals, then
        // the 16 oldest ELIGIBLE memories (m2..m17).
        // Resulting total 85,000 − 4,600 = 80,400.
        // BUILD 93 RE-PIN (SO-93-6, parent at the bake,
        // 2026-11-27, with reason): the cap is RE-DERIVED
        // 81,600 → 81,950 (SO-93-5 — the voice strip's
        // chartered docs growth; fa6's measured 81,721 + 250,
        // vc129 rule; see the const pin), so the arithmetic
        // moves with it again, inputs unchanged — sub-budget
        // 11,950; hysteresis target 10,755 (floor 4,000 does
        // not bind). Demote 4,300 chars: all 30 goals, then
        // the 13 oldest ELIGIBLE memories (m2..m14).
        // Resulting total 85,000 − 4,300 = 80,700.
        // VC210 §A RE-PIN (RP-210-1, 2026-11-30, with
        // reason): the cap is RE-DERIVED 81,950 → 91,300
        // (the Master Record's core-boot ride; fa6's
        // measured 91,068 + 250, vc129 rule; see the const
        // pin), so the scenario moves +9,350 with the cap,
        // as its own tradition does — nonDemotable 79,350 /
        // total 94,350 keeps the sub-budget at 11,950:
        // demote the same 4,300 (all 30 goals, then
        // m2..m14). Resulting total 94,350 − 4,300 = 90,050.
        // VC210 AMENDMENT RE-PIN (RP-210-9, 2026-11-30,
        // with reason): the cap is RE-DERIVED 91,300 →
        // 91,200 (the owner's replaced Master Record rides
        // 121 chars lighter; fa6's measured 90,947 + 250,
        // vc129 rule; see the const pin), so the scenario
        // moves −100 with the cap — nonDemotable 79,250 /
        // total 94,250 keeps the sub-budget at 11,950:
        // demote the same 4,300 (all 30 goals, then
        // m2..m14). Resulting total 94,250 − 4,300 = 89,950.
        // VC211 RE-PIN (RP-211-2 + RP-211-5, 2026-11-30,
        // with reason): the cap is RE-DERIVED 91,200 →
        // 96,650 (RP-211-1, extended by §F's RP-211-5), so
        // the scenario moves +5,450 with the cap, as its own
        // tradition does — nonDemotable 84,700 / total
        // 99,700 keeps the sub-budget at 11,950: demote the
        // same 4,300 (all 30 goals, then m2..m14).
        // Resulting total 99,700 − 4,300 = 95,400.
        // VC211 FINAL RE-PIN (RP-211-11, 2026-11-30): the
        // cap settles at 96,750 (final measured 96,500 +
        // 250), +100 over the RP-211-2+5 figure, so the
        // scenario moves +100 with the cap, as its own
        // tradition does — nonDemotable 84,800 / total
        // 99,800: demote the same 4,300 (all 30 goals, then
        // m2..m14). Resulting total 99,800 − 4,300 = 95,500.
        // VC214 RE-PIN (RP-214-2, 2026-12-01, with reason):
        // the cap is RE-DERIVED 96,750 → 98,350
        // (§SEARCH-ORDER's block joins the permanent part;
        // fa6's measured 98,095 + 250, vc129 rule; see
        // RP-214-1), so the scenario moves +1,600 with the
        // cap, as its own tradition does — nonDemotable
        // 86,400 / total 101,400 keeps the sub-budget at
        // 11,950: demote the same 4,300 (all 30 goals, then
        // m2..m14). Resulting total 101,400 − 4,300 =
        // 97,100.
        val plan = NovaPermanentBudget.plan(101_400, 86_400, entries)
        val expected = (0 until 30).map { "g$it" } + (2 until 15).map { "m$it" }
        check("fa1.demote-set-exact-oldest-first", plan.demoteIds == expected,
            "got ${plan.demoteIds.size} ids, first=${plan.demoteIds.firstOrNull()} last=${plan.demoteIds.lastOrNull()}")
        check("fa1.demoted-chars", plan.demotedChars == 4_300, plan.demotedChars)
        check("fa1.resulting-total-under-budget", plan.resultingTotalChars == 97_100 && plan.resultingTotalChars <= NovaPermanentBudget.BUDGET_CHARS,
            plan.resultingTotalChars)
        check("fa1.not-over-budget", !plan.overBudget)
        check("fa1.conv-style-never-demoted", "m0" !in plan.demoteIds)
        check("fa1.pinned-never-demoted", "m1" !in plan.demoteIds)
        check("fa1.newest-10-never-demoted", (110 until 120).none { "m$it" in plan.demoteIds })
        check("fa1.goals-before-memories", plan.demoteIds.indexOf("g29") in 0 until plan.demoteIds.indexOf("m2"))
    }

    // ---------- F-A1 floor leg: demote only to the floor, flag over ----------

    private fun fa1FloorSection() {
        val entries = (0 until 100).map {
            NovaPermanentBudget.Entry("f$it", NovaPermanentBudget.Kind.MEMORY, 100, 3000L + it, title = "floor $it")
        }
        // nonDemotable 78,600 (build 66 form; 77,000 at
        // build 58): sub-budget 3,000 is BELOW the
        // 4,000 floor — demote only to the floor (60 oldest
        // eligible, f0..f59) and flag the budget itself over.
        // (Build 58 re-pin: the scenario moves +1,000 with
        // the cap, as vc140 A2's did — it stood at
        // nonDemotable 76,000 / total 86,000 / resulting
        // 80,000 under the 79,000 cap.)
        // BUILD 66 RE-PIN (pre-freeze, 2026-11-23, with
        // reason): the cap is re-derived 80,000 → 81,600
        // (the Q12 ruling), so the scenario moves +1,600
        // with the cap, as its own tradition does —
        // nonDemotable 78,600 / total 88,600 keeps the
        // sub-budget at 3,000, BELOW the 4,000 floor: demote
        // only to the floor (60 oldest eligible, f0..f59)
        // and flag the budget itself over. Resulting total
        // 78,600 + 4,000 = 82,600.
        // VC210 §A RE-PIN (RP-210-1, 2026-11-30): the cap
        // moves +9,350 (81,950 → 91,300), so the scenario
        // moves with it — nonDemotable 87,950 / total
        // 97,950 keeps the sub-budget below the floor:
        // demote only to the floor (60 oldest, f0..f59) and
        // flag over. Resulting total 87,950 + 4,000 =
        // 91,950.
        // VC211 RE-PIN (RP-211-2 + RP-211-5, 2026-11-30):
        // the cap moves +5,450 (91,200 → 96,650), so the
        // scenario moves with it — nonDemotable 93,400 /
        // total 103,400 keeps the sub-budget (3,250) below
        // the floor: demote only to the floor (60 oldest,
        // f0..f59) and flag over. Resulting total
        // 93,400 + 4,000 = 97,400.
        // VC211 FINAL RE-PIN (RP-211-11, 2026-11-30): the
        // cap settles at 96,750, +100 over the RP-211-2+5
        // figure, so the scenario moves +100 with it —
        // nonDemotable 93,500 / total 103,500: demote only
        // to the floor (60 oldest, f0..f59) and flag over.
        // Resulting total 93,500 + 4,000 = 97,500.
        // VC214 RE-PIN (RP-214-2, 2026-12-01): the cap
        // moves +1,600 (96,750 → 98,350, RP-214-1), so the
        // scenario moves with it — nonDemotable 95,100 /
        // total 105,100 keeps the sub-budget (3,250) below
        // the floor: demote only to the floor (60 oldest,
        // f0..f59) and flag over. Resulting total
        // 95,100 + 4,000 = 99,100.
        val plan = NovaPermanentBudget.plan(105_100, 95_100, entries)
        check("fa1f.demotes-only-to-the-floor", plan.demoteIds == (0 until 60).map { "f$it" } &&
            plan.resultingDemotableChars == NovaPermanentBudget.DEMOTABLE_FLOOR_CHARS,
            "demoted=${plan.demoteIds.size} remaining=${plan.resultingDemotableChars}")
        check("fa1f.over-budget-flagged", plan.overBudget && plan.resultingTotalChars == 99_100,
            "over=${plan.overBudget} total=${plan.resultingTotalChars}")
    }

    // ---------- F-A2: under budget = vc107 behaviour, byte-identical ----------

    private fun fa2Section() {
        val plan = NovaPermanentBudget.plan(60_000, 55_000, listOf(
            NovaPermanentBudget.Entry("a", NovaPermanentBudget.Kind.MEMORY, 100, 1L, title = "x")
        ))
        check("fa2.under-budget-plan-empty", plan.demoteIds.isEmpty() && !plan.overBudget)

        val mems = JSONArray()
            .put(mem("a", "Alpha fact", 1L))
            .put(mem("b", "Beta fact", 2L))
        check("fa2.memories-render-byte-identical-to-vc107",
            NovaContext.standingMemoriesText(mems) == "\n\nMemories:\n- Alpha fact\n- Beta fact",
            NovaContext.standingMemoriesText(mems))
        val goals = JSONArray()
            .put(JSONObject().put("id", "ga").put("text", "Goal one").put("done", false).put("ts", 1L))
            .put(JSONObject().put("id", "gb").put("text", "Goal done").put("done", true).put("ts", 2L))
        check("fa2.goals-render-byte-identical-to-vc107",
            NovaContext.standingGoalsText(goals) == "\n\nGoals & reminders:\n- Goal one",
            NovaContext.standingGoalsText(goals))

        // F-A2c: the chartered change — the conv-style record
        // never renders as a memory bullet (it rides as the
        // style line), while the style read itself is intact.
        val withStyle = JSONArray()
            .put(mem(NovaVoice.STYLE_ID, NovaVoice.styleRecordText("casual and warm"), 1L))
            .put(mem("c", "Gamma fact", 2L))
        val rendered = NovaContext.standingMemoriesText(withStyle)
        check("fa2c.conv-style-excluded-from-bullets",
            rendered == "\n\nMemories:\n- Gamma fact" && !rendered.contains("Conversational style"),
            rendered)
        check("fa2c.style-line-read-intact", NovaVoice.styleText(withStyle) == "casual and warm",
            NovaVoice.styleText(withStyle))
        // A demoted record renders nothing; a standing one does.
        val withDemoted = JSONArray()
            .put(mem("d", "Demoted fact", 1L) { put("standing", false) })
            .put(mem("e", "Standing fact", 2L))
        check("fa2c.demoted-record-does-not-ride",
            NovaContext.standingMemoriesText(withDemoted) == "\n\nMemories:\n- Standing fact",
            NovaContext.standingMemoriesText(withDemoted))
    }

    // ---------- F-A3: demoted item retrievable + re-promotion ----------

    private fun fa3Section(args: Array<String>) {
        val phrase = "quixotic-zephyr-4815"
        val mems = JSONArray()
            .put(mem("old-1", "The $phrase lives here", 100L))
            .put(mem("new-1", "A newer fact", 200L))
        val entries = NovaPermanentBudget.entries(mems, null)
        check("fa3.entries-read-standing-default", entries.size == 2 && entries.all { it.standing })
        val flipped = NovaPermanentBudget.applyDemotions(mems, null, listOf("old-1"))
        check("fa3.apply-flips-standing", flipped == 1 &&
            mems.optJSONObject(0)?.optBoolean("standing", true) == false)
        val hit = NovaRetrieval.memoryStage(mems, null)(phrase)
        check("fa3.demoted-item-retrievable-via-memory-stage",
            hit != null && hit.stage == NovaRetrieval.Stage.MEMORY && hit.ref == "old-1",
            hit.toString())
        // Re-promotion round-trip through the live store seam.
        val tmp = File(args.getOrNull(0) ?: "/tmp")
        NovaStore.initForAccount(tmp, "fx108budget")
        val live = NovaStore.store().optJSONArray("memories") ?: JSONArray().also { NovaStore.store().put("memories", it) }
        live.put(mem("old-1", "The $phrase lives here", 100L) { put("standing", false) })
        check("fa3.repromote-flips-standing-back", NovaPermanentBudget.repromote("old-1") &&
            live.optJSONObject(0)?.optBoolean("standing", false) == true)
        check("fa3.repromote-standing-is-found", NovaPermanentBudget.repromote("old-1"))
        check("fa3.repromote-unknown-is-false", !NovaPermanentBudget.repromote("no-such-id") &&
            !NovaPermanentBudget.repromote(""))
    }

    // ---------- F-A4: exactly one journal note per demotion ----------

    private fun fa4Section(args: Array<String>) {
        // Pure leg: after the F-A1 plan is applied, a re-plan
        // over the post-demotion pool demotes NOTHING — so the
        // glue's journal condition (a non-empty demotion) fires
        // on the demoting assembly and never on a re-assembly.
        val mems = JSONArray()
        val goals = JSONArray()
        for (i in 0 until 30) goals.put(JSONObject().put("id", "g$i").put("text", "goal text $i padded".padEnd(97, 'x')).put("done", false).put("ts", 1000L + i))
        for (i in 0 until 120) {
            val m = mem("m$i", "memory text $i padded".padEnd(97, 'x'), 2000L + i)
            if (i == 1) m.put("pinned", true)
            mems.put(m)
        }
        val entries1 = NovaPermanentBudget.entries(mems, goals)
        // VC210 §A RE-PIN (RP-210-1): the scenario's fixed
        // base moves +9,350 with the cap (70,000 → 79,350),
        // so the first assembly stands over the 91,300
        // budget by the same margin it stood over 81,950.
        // VC210 AMENDMENT RE-PIN (RP-210-9): the cap moves
        // 91,300 → 91,200 with the owner's replaced Master
        // Record, so the fixed base moves −100 with it
        // (79,350 → 79,250) and the first assembly stands
        // over the 91,200 budget by the same margin.
        // VC211 RE-PIN (RP-211-2 + RP-211-5): the cap moves
        // 91,200 → 96,650, so the fixed base moves +5,450
        // with it (79,250 → 84,700) and the first assembly
        // stands over the 96,650 budget by the same margin.
        val total1 = 84_700 + entries1.filter { it.standing }.sumOf { it.chars }
        val plan1 = NovaPermanentBudget.plan(total1, entries1)
        check("fa4.first-plan-demotes", plan1.demoteIds.isNotEmpty(), "total=$total1 demote=${plan1.demoteIds.size}")
        NovaPermanentBudget.applyDemotions(mems, goals, plan1.demoteIds)
        val entries2 = NovaPermanentBudget.entries(mems, goals)
        val plan2 = NovaPermanentBudget.plan(plan1.resultingTotalChars, entries2)
        check("fa4.re-assembly-plan-empty (no second journal)", plan2.demoteIds.isEmpty(),
            "second demote=${plan2.demoteIds.size}")
        // The say-so texts carry count, chars, on-file, titles.
        val jt = NovaPermanentBudget.journalText(3, 300, listOf("T1", "T2", "T3"), false)
        check("fa4.journal-text-shape", jt.contains("demoted 3 item(s)") && jt.contains("≈300 chars") &&
            jt.contains("still on file, retrievable by search") && jt.contains("T1"), jt)
        check("fa4.journal-text-over-names-the-budget",
            NovaPermanentBudget.journalText(1, 100, emptyList(), true).contains("budget itself remains over"))
        check("fa4.chat-line-shape", NovaPermanentBudget.demotedLine(3, 300)
            .let { it.contains("oldest 3 item(s)") && it.contains("Nothing is deleted") })
        // Source pins on the glue (the assembly needs a Context).
        val root = treeRoot(args)
        if (root == null) {
            println("SKIP fa4 source legs: production source tree not readable from the harness host")
            return
        }
        val ctxSrc = File(root, "project/src/com/nova/agent/NovaContext.kt").readText()
        check("fa4.exactly-one-demote-journal-site",
            ctxSrc.split("\"memory\", \"demote\"").size - 1 == 1,
            "sites=${ctxSrc.split("\"memory\", \"demote\"").size - 1}")
        check("fa4.journal-guarded-by-a-real-demotion",
            ctxSrc.indexOf("if (demotedCount > 0)") in 0 until ctxSrc.indexOf("\"memory\", \"demote\""))
        val chatSrc = File(root, "project/src/com/nova/agent/NovaChat.kt").readText()
        // vc111 re-pin 2026-11-20: the demotion note lands in the turn's chat — the shipped append carries chatId = ctx.chatId (NovaChat.kt:3905).
        // §NO-HOUSEKEEPING re-pin 2026-12-07 (build 147; owner's order 2026-12-06: no housekeeping notes in the chat): the seam now DRAINS the line and paints NOTHING — the demotion and its journal stand (pinned above), only the in-chat note stops. The full rule is pinned by NoHousekeepingFixture.
        check("fa4.chat-seam-drains-the-line-without-painting",
            chatSrc.contains("NovaContext.consumeDemotionLine()") && !chatSrc.contains("appendMessage(\"note\", line, chatId = ctx.chatId)"))
    }

    // ---------- F-A5: no loss; export/import round-trip ----------

    private fun fa5Section() {
        val mems = JSONArray()
            .put(mem("p1", "Pinned fact", 10L) { put("pinned", true) })
            .put(mem("d1", "Demotable fact", 20L))
            .put(mem("s1", "Standing fact", 30L))
        val goals = JSONArray()
            .put(JSONObject().put("id", "gd").put("text", "Demotable goal").put("done", false).put("ts", 5L))
            .put(JSONObject().put("id", "gk").put("text", "Kept goal").put("done", false).put("ts", 6L))
        val textsBefore = (0 until mems.length()).map { mems.optJSONObject(it)?.optString("text") }.toSet() +
            (0 until goals.length()).map { goals.optJSONObject(it)?.optString("text") }.toSet()
        NovaPermanentBudget.applyDemotions(mems, goals, listOf("d1", "gd"))
        check("fa5.array-lengths-unchanged", mems.length() == 3 && goals.length() == 2)
        val textsAfter = (0 until mems.length()).map { mems.optJSONObject(it)?.optString("text") }.toSet() +
            (0 until goals.length()).map { goals.optJSONObject(it)?.optString("text") }.toSet()
        check("fa5.text-set-unchanged-only-flags-differ", textsBefore == textsAfter)
        check("fa5.demoted-goal-done-untouched",
            goals.optJSONObject(0)?.optBoolean("done", true) == false &&
                goals.optJSONObject(0)?.optBoolean("standing", true) == false)
        // Export round-trip: the whole-store JSON carries both fields.
        val rootJson = JSONObject().put("memories", mems).put("goals", goals)
        val reparsed = JSONObject(rootJson.toString())
        val reMems = reparsed.optJSONArray("memories")
        check("fa5.export-round-trip-preserves-standing-and-pinned",
            reMems?.optJSONObject(1)?.optBoolean("standing", true) == false &&
                reMems?.optJSONObject(0)?.optBoolean("pinned", false) == true)
        // Import round-trip: mergeMemories keeps both fields.
        val fresh = JSONArray()
        val result = NovaImport.mergeMemories(fresh, reparsed.optJSONArray("memories") ?: JSONArray())
        var demotedKept = false
        var pinnedKept = false
        for (i in 0 until fresh.length()) {
            val r = fresh.optJSONObject(i) ?: continue
            if (r.optString("id") == "d1") demotedKept = r.has("standing") && !r.optBoolean("standing", true)
            if (r.optString("id") == "p1") pinnedKept = r.optBoolean("pinned", false)
        }
        check("fa5.import-round-trip-preserves-standing-and-pinned",
            result.added == 3 && demotedKept && pinnedKept,
            "added=${result.added} demoted=$demotedKept pinned=$pinnedKept")
    }

    // ---------- F-A6: fixed-pool guard on the real shipped assets ----------

    private fun fa6Section(args: Array<String>) {
        val root = treeRoot(args)
        if (root == null) {
            println("SKIP fa6 legs: production source tree not readable from the harness host")
            return
        }
        val core = File(root, "project/assets/phone-core.txt").readText(Charsets.UTF_8).length
        val contract = File(root, "project/assets/nova-contract.txt").readText(Charsets.UTF_8).length
        // The bundled Master Record prompt has been removed;
        // the fixed pool is core + contract + persona + reaction.
        val fixedPool = core + contract + NovaPersona.PERSONA_TEXT.length + NovaChat.REACTION_PROMPT.length
        check("fa6.fixed-pool-alone-under-budget", fixedPool < NovaPermanentBudget.BUDGET_CHARS,
            "fixedPool=$fixedPool (core=$core contract=$contract)")
        // All-caps proxy (REVERIFY-VC108 §1 method): fixed pool
        // + measured prose literals (≈6,398 decoded; 6,500
        // allowance) + every capped component AT CAP + the
        // capped shelf block — still under the budget, so a
        // healthy install demotes nothing.
        // VC211 RE-PIN (RP-211-2 + RP-211-5): three vc211
        // rides join the capped components at cap — §B's
        // in-hand ride (NovaInHandFiles.RIDE_TOTAL_CAP),
        // §C's recent-record digest (NovaRecentRecord
        // .DIGEST_CAP), and §D's source-workshop standing
        // line as extended by §E/§F (1,237 + 2 = 1,239).
        // VC214 RE-PIN (RP-214-1): §SEARCH-ORDER's standing
        // discipline block in NovaContext joins the proxy as
        // an explicit term — 1,595 decoded chars including
        // its 2-char separator, measured on this tree — so
        // the proxy reads 96,500 + 1,595 = 98,095 and the
        // budget re-derives to 98,350 by the vc129 rule.
        val allCaps = fixedPool + 6_500 + 2_400 + 6_117 + 1_200 + 1_200 + NovaSkillShelf.KNOWLEDGE_BLOCK_CAP + 250 +
            NovaInHandFiles.RIDE_TOTAL_CAP + NovaRecentRecord.DIGEST_CAP + 857 + 1_595
        check("fa6.all-caps-worst-case-under-budget", allCaps < NovaPermanentBudget.BUDGET_CHARS,
            "allCaps=$allCaps")
    }

    // ---------- F-A7: MEMORY.md inversion — shipped form, regression pin ----------

    private fun fa7Section() {
        val sb = StringBuilder("OLDEST FACT LINE — the first fact ever filed\n")
        for (i in 0 until 90) sb.append("fact line $i with some padding text to fill the file out\n")
        sb.append("NEWEST FACT LINE — the latest fact he told her\n")
        val body = sb.toString()
        check("fa7.body-is-over-4000", body.length > 4_000, body.length)
        val ride = NovaContext.mdRide("MEMORY.md", body)
        check("fa7.newest-line-rides", ride.contains("NEWEST FACT LINE"), ride.takeLast(80))
        check("fa7.oldest-line-does-not-ride", !ride.contains("OLDEST FACT LINE"))
        check("fa7.on-file-marker-rides", ride.startsWith(NovaContext.MD_RIDE_EARLIER_MARKER))
        check("fa7.under-cap-body-byte-identical", NovaContext.mdRide("MEMORY.md", "short body") == "short body")
        // Coordinator ruling: SOUL/IDENTITY/USER are owner-edited
        // prose, not append logs — their head-kept form stands.
        check("fa7.other-docs-stay-head-kept (ruling pin)",
            NovaContext.mdRide("SOUL.md", body) == body.take(NovaContext.MD_RIDE_CAP))
    }

    // ---------- F-A8: shelf tail capped ----------

    private fun fa8Section() {
        val items = ArrayList<NovaSkillShelf.ShelfItem>()
        for (i in 0 until 50) {
            val id = "skill-" + i.toString().padStart(2, '0')
            items.add(NovaSkillShelf.ShelfItem(id, "Active skill: $id. ", i.toLong()))
        }
        for (i in 0 until 30) {
            val id = "bp-" + i.toString().padStart(2, '0')
            items.add(NovaSkillShelf.ShelfItem(id, "Blueprint ARMED: $id (daily, next soon). ", 100L + i))
        }
        val block = NovaSkillShelf.composeKnowledgeBlock(185, 185, 50, 0, 30, items, 0)
        check("fa8.block-at-or-under-2000", block.length <= NovaSkillShelf.KNOWLEDGE_BLOCK_CAP, block.length)
        check("fa8.counts-present", block.contains("Shelf record: 50 active, 0 staged, 30 blueprint(s) on file."), block.take(400))
        check("fa8.overflow-counted-never-silent", block.contains("more on file") && block.contains("80"), block.takeLast(200))
        val namedIds = items.map { it.id }.filter { block.contains(it) }
        check("fa8.at-most-8-named-and-they-are-the-most-recent",
            namedIds.size == 8 && namedIds == (22 until 30).map { "bp-" + it.toString().padStart(2, '0') },
            namedIds.toString())
        val empty = NovaSkillShelf.composeKnowledgeBlock(185, 185, 0, 0, 0, emptyList(), 0)
        check("fa8.empty-shelf-line-stands", empty.contains("You hold no installed shelf skills yet.") && empty.length <= 2_000)
    }
}
