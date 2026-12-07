// PickerLevelsFixture — build 146 (vc238) §PICKER-LEVELS, the
// chat-bar picker levels (owner's order, 2026-12-07 05:22 EST;
// look approved "Perfect" 05:21 with one change: "just remove
// the bubble" — no bubble or card is added anywhere for this).
//
// The formation under proof:
//  - The chat-bar seat line (NovaMainActivity.seatBarLabels)
//    carries the named model's STORED level — "Ember · Medium" —
//    formed by NovaBrains.seatLevelSuffix over the same stored
//    size (modelSize / setModelSize) the standing first-serve
//    size card reads and writes. A model with no sizes, or no
//    size stored, shows the model name alone, exactly as before.
//  - In the picker drop (NovaMainActivity.toggleSeatDrop), the
//    ON model's row — and only that row — carries a Low /
//    Medium / High strip (NovaBrains.sizeStripSizes); a level
//    tap stores the pick per model through setModelSize and
//    the seat line re-labels. Unsized models get no strip;
//    levels are never invented. The levels are PLAIN TEXT —
//    no chips, pills, or bubble backgrounds (owner's word,
//    2026-12-07 05:28 EST); the picked level is marked by
//    colour alone.
//  - The Settings picker (NovaSettingsPicker) is untouched.
//
// Run: PickerLevelsFixture <tempdir> <treeRoot>

package com.nova.agent

import java.io.File

private var failures = 0
private var checks = 0

private fun ok(cond: Boolean, label: String) {
    checks++
    if (cond) println("  PASS  $label")
    else { failures++; println("  FAIL  $label") }
}

private fun eq(got: Any?, want: Any?, label: String) {
    checks++
    if (got == want) println("  PASS  $label")
    else { failures++; println("  FAIL  $label — got=<$got> want=<$want>") }
}

private fun entry(
    provider: String, id: String, name: String,
    reasoning: Boolean? = null
): NovaBrains.ModelEntry = NovaBrains.ModelEntry(
    provider = provider, id = id, name = name, ctx = 128000,
    priceClass = null, promptPrice = null, completionPrice = null,
    family = id.substringBefore('/'), category = "", status = "",
    vision = null, deprecated = false, fromKey = false,
    inputs = listOf("text"), outputs = listOf("text"), tools = null, reasoning = reasoning
)

object PickerLevelsFixture {
    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0]); tmp.mkdirs()
        val tree = File(args[1])
        NovaStore.init(tmp)

        val brainsSrc = File(tree, "project/src/com/nova/agent/NovaBrains.kt").readText()
        val mainSrc = File(tree, "project/src/com/nova/agent/NovaMainActivity.kt").readText()
        val pickerSrc = File(tree, "project/src/com/nova/agent/NovaSettingsPicker.kt").readText()

        // ---------- the seat line: model + stored level ----------
        println("== picker levels: the seat line carries the stored level ==")
        val sized = entry("openrouter", "acme/ember-thinks", "Ember", reasoning = true)
        val unsized = entry("openrouter", "acme/plain", "Plain", reasoning = null)
        eq(NovaBrains.seatLevelSuffix(sized), "", "seat line: a sized model with NO size stored shows the name alone (no level invented)")
        NovaBrains.setModelSize("acme/ember-thinks", "medium")
        eq(NovaBrains.seatLevelSuffix(sized), " · Medium", "seat line: the stored size names the suffix — · Medium")
        eq("Ember" + NovaBrains.seatLevelSuffix(sized), "Ember · Medium", "seat line: model + level reads 'Ember · Medium' (the owner's approved form)")
        eq(NovaBrains.seatLevelSuffix(unsized), "", "seat line: an unsized model shows no level")
        NovaBrains.setModelSize("acme/plain", "high")
        eq(NovaBrains.seatLevelSuffix(unsized), "", "seat line: even a stored value never surfaces for an unsized model — modelHasSizes gates the suffix")
        eq(NovaBrains.seatLevelSuffix(null), "", "seat line: no entry, no suffix")

        // ---------- the strip tap road: stored per model ----------
        println("== picker levels: a strip tap stores per model ==")
        val other = entry("openrouter", "acme/other-thinks", "Other", reasoning = true)
        NovaBrains.setModelSize("acme/other-thinks", "low")
        eq(NovaBrains.modelSize("acme/other-thinks"), "low", "strip road: setModelSize stores the tapped level for that model")
        eq(NovaBrains.modelSize("acme/ember-thinks"), "medium", "strip road: another model keeps its own stored level")
        eq(NovaBrains.seatLevelSuffix(other), " · Low", "strip road: the other model's seat suffix follows its own store")
        eq(NovaBrains.seatLevelSuffix(sized), " · Medium", "strip road: the first model's suffix is unchanged by the other's tap")

        // ---------- the strip's offer: ON model, sized only ----------
        println("== picker levels: the strip offers MODEL_SIZES, sized models only ==")
        eq(NovaBrains.sizeStripSizes(sized), listOf("low", "medium", "high"), "strip: a sized model is offered Low / Medium / High (MODEL_SIZES, the owner's order)")
        eq(NovaBrains.sizeStripSizes(unsized), emptyList<String>(), "strip: an unsized model is offered NO strip — levels are never invented")
        eq(NovaBrains.sizeStripSizes(null), emptyList<String>(), "strip: no entry, no strip")

        // ---------- the activity formation (source pins) ----------
        println("== picker levels: the chat-bar formation, Settings picker untouched ==")
        val seatStart = mainSrc.indexOf("private fun seatBarLabels()")
        val seatBody = if (seatStart >= 0) mainSrc.substring(seatStart, mainSrc.indexOf("private fun toggleSeatDrop()", seatStart)) else ""
        ok(seatBody.contains("§PICKER-LEVELS") && seatBody.contains("NovaBrains.seatLevelSuffix(entry)"),
            "formation: seatBarLabels appends the seatLevelSuffix — one formation for every seat-line site")
        ok(seatBody.contains("NovaSettingsPicker.slotEntry(this, it)"),
            "formation: the seat line resolves its entry by the standing slotEntry walk (serving pick, then main head — the size card's own walk)")
        val dropStart = mainSrc.indexOf("private fun toggleSeatDrop()")
        val dropBody = if (dropStart >= 0) mainSrc.substring(dropStart, mainSrc.indexOf("private fun closeSeatDrop()", dropStart)) else ""
        val stripAt = dropBody.indexOf("§PICKER-LEVELS: under the ON model's row")
        ok(stripAt >= 0 && dropBody.contains("NovaBrains.sizeStripSizes(headEntry)"),
            "formation: the strip stands in toggleSeatDrop, offered by sizeStripSizes")
        val headGuardAt = if (stripAt >= 0) dropBody.indexOf("if (head) {", stripAt) else -1
        val stripAddAt = if (stripAt >= 0) dropBody.indexOf("drop.addView(strip)", stripAt) else -1
        ok(headGuardAt > stripAt && stripAddAt > headGuardAt && dropBody.indexOf("drop.addView(rowTv)") < stripAt,
            "formation: the strip is added under the head (ON) row only — the if (head) guard opens the strip block, after the row lands")
        val stripBlock = if (stripAt >= 0) dropBody.substring(stripAt, dropBody.indexOf("drop.addView(strip)", stripAt)) else ""
        ok(stripBlock.contains("NovaBrains.setModelSize(headEntry.id, size)") && stripBlock.contains("markStrip()"),
            "formation: a chip tap stores through setModelSize for the head model and re-marks the strip")
        ok(stripBlock.contains("modelBtn.text = labels.second"),
            "formation: a chip tap re-labels the seat line in place (the drop stays open)")
        ok(!stripBlock.contains("buildSizeCard("),
            "formation: NO bubble — the strip builds no size card and adds nothing to the chat")
        ok(!stripBlock.contains("flatPanel") && !stripBlock.contains(".background"),
            "formation: the levels are PLAIN TEXT — no chip/pill background or rounded box around any level (owner's word, 2026-12-07 05:28 EST); the pick is marked by colour alone")
        ok(mainSrc.contains("private fun buildSizeCard(") && brainsSrc.contains("fun modelSizeOwed"),
            "standing card: the first-serve size card and its owed-gate stand untouched — card and strip share the one stored size")
        ok(!pickerSrc.contains("PICKER-LEVELS"),
            "scope: NovaSettingsPicker carries no picker-levels code — the Settings picker is untouched")

        println("PickerLevelsFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
