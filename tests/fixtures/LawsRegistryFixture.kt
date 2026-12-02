package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject

/**
 * THE CABINET BUILD — the fixture for NovaLawsRegistry, the
 * laws registry inside the cabinet (owner, 2026-11-24).
 *
 * L1  The seed: an empty registry seeds the standing laws,
 *     each its own named entry with stamps (made / last
 *     changed / by whose hand) and the creator named.
 * L2  The two floors stand marked: the money lock and the
 *     signing line carry floor=true, and their rendered
 *     notes say plainly that the registry's text never
 *     lifts the enforcement outside it.
 * L3  THE APPROVAL GATE: her edit to a law is a proposal
 *     only — the live text does NOT change until he
 *     approves. A law she writes fresh is born the same
 *     way: a standing proposal, never live.
 * L4  THE TIMED FRAME: an approved version of hers runs
 *     only for the frame set at approval (the default
 *     frame when none is named: 24 hours), then reverts
 *     automatically to his version of record — the revert
 *     stamped and written to the registry's log.
 * L5  HIS REDO: his version is the version of record — a
 *     redo sets record and live together and clears any
 *     standing proposal and frame.
 * L6  Refusal clears a proposal and changes nothing else;
 *     his own write through the registry stands live at
 *     once (his hand needs no approval); his delete
 *     removes the entry.
 *
 * Times ride the real clock: liveText() ticks against
 * System.currentTimeMillis(), so approvals here are made
 * against it.
 *
 * main(args): args[0] = temp dir (unused; the registry is
 * store-shaped). Exits 1 on any failure.
 */
object LawsRegistryFixture {

    private var passes = 0
    private var failures = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        if (cond) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name ${if (detail.isNotEmpty()) "— $detail" else ""}")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val now = System.currentTimeMillis()
        val root = JSONObject().put("laws", JSONArray())

        // ---- L1: the seed ----
        check("L1 an empty registry seeds", NovaLawsRegistry.seedIfEmpty(root, now))
        val laws = NovaLawsRegistry.laws(root)
        check("L1 twelve standing laws, each named and stamped",
            laws.size == 12 && laws.all {
                it.optString("name", "").isNotEmpty() && it.optLong("made", 0L) > 0L &&
                    it.optLong("changed", 0L) > 0L && it.optString("changedBy", "").isNotEmpty() &&
                    it.optString("creator", "") == NovaCabinetHome.CREATOR
            }, laws.size.toString())
        check("L1 seeding twice never duplicates", !NovaLawsRegistry.seedIfEmpty(root, now) &&
            NovaLawsRegistry.laws(root).size == 12)
        check("L1 seeded laws stand live as his record",
            laws.all { NovaLawsRegistry.isLive(root, it.optString("id", "")) })

        // ---- L2: the floors ----
        val floors = laws.filter { it.optBoolean("floor", false) }
        check("L2 exactly the two floors stand marked", floors.size == 2 &&
            floors.any { it.optString("name", "").contains("Money") } &&
            floors.any { it.optString("name", "").contains("Signing") },
            floors.map { it.optString("name", "") }.toString())
        check("L2 a floor's note says the text never lifts the enforcement",
            floors.all { NovaLawsRegistry.renderLawNote(it).contains("never lifts") })

        // ---- L3: the approval gate ----
        val target = laws.first { !it.optBoolean("floor", false) }
        val id = target.optString("id", "")
        val liveBefore = NovaLawsRegistry.liveText(root, id)
        check("L3 her edit proposes", NovaLawsRegistry.proposeEdit(root, id, "Her rewritten version of the law", now + 1))
        check("L3 an unapproved edit is NOT live",
            NovaLawsRegistry.liveText(root, id) == liveBefore &&
                NovaLawsRegistry.law(root, id)?.optString("proposal", "") == "Her rewritten version of the law")
        val freshId = NovaLawsRegistry.proposeNew(root, "A Fresh Law Of Hers", "Her fresh law text", now + 2)
        check("L3 a fresh law of hers is born a proposal, never live",
            freshId.isNotEmpty() && !NovaLawsRegistry.isLive(root, freshId) &&
                NovaLawsRegistry.law(root, freshId)?.optString("proposal", "") == "Her fresh law text")

        // ---- L4: the timed frame + automatic revert ----
        check("L4 approval lands", NovaLawsRegistry.approve(root, id, 60_000L, now + 3))
        check("L4 the approved version runs inside its frame",
            NovaLawsRegistry.liveText(root, id) == "Her rewritten version of the law")
        val reverted = NovaLawsRegistry.tick(root, now + 3 + 60_001L)
        check("L4 the frame's end reverts to his version of record",
            reverted >= 1 && NovaLawsRegistry.liveText(root, id) == liveBefore &&
                NovaLawsRegistry.law(root, id)?.optString("changedBy", "") == NovaLawsRegistry.BY_REVERT,
            "reverted=$reverted")
        check("L4 the revert is written to the registry's log",
            NovaLawsRegistry.logEntries(root).any {
                it.optString("lawId", "") == id && it.optString("action", "") == "reverted"
            })
        // The default frame: approve naming no frame.
        NovaLawsRegistry.proposeEdit(root, id, "Her second version", now + 4)
        check("L4 approval with no frame named takes the default",
            NovaLawsRegistry.approve(root, id, 0L, now + 5) &&
                (NovaLawsRegistry.law(root, id)?.optLong("liveUntil", 0L) ?: 0L) - (now + 5) ==
                NovaLawsRegistry.DEFAULT_FRAME_MS &&
                NovaLawsRegistry.DEFAULT_FRAME_MS == 24L * 60 * 60 * 1000)
        NovaLawsRegistry.tick(root, now + 5 + NovaLawsRegistry.DEFAULT_FRAME_MS + 1)

        // ---- L5: his redo ----
        NovaLawsRegistry.proposeEdit(root, id, "Her third version", now + 6)
        check("L5 his redo is the version of record",
            NovaLawsRegistry.hisRedo(root, id, "His own words for the law", now + 7) &&
                NovaLawsRegistry.liveText(root, id) == "His own words for the law" &&
                NovaLawsRegistry.law(root, id)?.optString("recordText", "") == "His own words for the law" &&
                NovaLawsRegistry.law(root, id)?.optString("proposal", "") == "" &&
                (NovaLawsRegistry.law(root, id)?.optLong("liveUntil", -1L) ?: -1L) == 0L)

        // ---- L6: refusal, his write, his delete ----
        NovaLawsRegistry.proposeEdit(root, id, "Her fourth version", now + 8)
        check("L6 refusal clears the proposal, the law untouched",
            NovaLawsRegistry.refuse(root, id, now + 9) &&
                NovaLawsRegistry.law(root, id)?.optString("proposal", "") == "" &&
                NovaLawsRegistry.liveText(root, id) == "His own words for the law")
        val hisId = NovaLawsRegistry.hisWriteLaw(root, "", "A Law In His Words", "His law, standing at once", now + 10)
        check("L6 his own write stands live at once", hisId != null &&
            NovaLawsRegistry.liveText(root, hisId) == "His law, standing at once")
        check("L6 his delete removes the entry", hisId != null &&
            NovaLawsRegistry.removeLaw(root, hisId, now + 11) &&
            NovaLawsRegistry.law(root, hisId) == null)

        println("LawsRegistryFixture: $passes passed, $failures failed")
        if (failures > 0) System.exit(1)
    }
}
