// PickerLevelsCatalogueFixture — build 151 (vc243)
// §CATALOGUE-REASONING-FLAGS, the data half of build 146's
// §PICKER-LEVELS (owner's order, 2026-12-07 19:03 EST: "Fix
// it in 151 — put the reasoning flags in her catalogue").
//
// The defect this build closes: build 146 shipped the level
// feature gated on the catalogue's own report — a model has
// sizes only when its catalogue entry's supported_parameters
// names reasoning (NovaBrains.modelHasSizes; never invented).
// But the shipped asset (project/assets/model-catalogs.json)
// carried ZERO supported_parameters keys, so no model could
// ever show levels on a device. The code was never wrong;
// the DATA never landed. Build 151 merged the flags in from
// OpenRouter's public models list (fetched 2026-12-07; the
// raw response stands in the lane as the source of record),
// ADDITIONS ONLY: each gaining entry received the API's own
// supported_parameters array verbatim, as a new key; no entry
// and no pre-existing field was removed or altered (the
// structural + byte diff proof stands in the freeze report).
//
// This fixture drives the REAL shipped catalogue file — not
// a fake: every openrouter entry is read from the asset,
// the parser's own derivation (NovaBrains.orEntries.addRich:
// reasoning = supported_parameters contains "reasoning" or
// "include_reasoning", null when the key is absent) is
// applied to form the ModelEntry the parser would produce,
// and the production formations (modelHasSizes /
// sizeStripSizes / seatLevelSuffix over the stored size) are
// asserted over all of them: flagged models compose a strip
// and a seat suffix; unflagged models compose neither.
//
// Run: PickerLevelsCatalogueFixture <tempdir> <treeRoot>

package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

private var failures = 0
private var checks = 0

private fun ok(cond: Boolean, label: String) {
    checks++
    if (cond) println("PASS $label")
    else { failures++; println("FAIL $label") }
}

private fun eq(got: Any?, want: Any?, label: String) {
    checks++
    if (got == want) println("PASS $label")
    else { failures++; println("FAIL $label — got=<$got> want=<$want>") }
}

/** The parser's own derivation, quoted from NovaBrains.orEntries.addRich. */
private fun reasoningOf(e: JSONObject): Boolean? {
    if (!e.has("supported_parameters")) return null
    val a = e.optJSONArray("supported_parameters") ?: return null
    val sp = ArrayList<String>()
    for (i in 0 until a.length()) a.optString(i, "").takeIf { it.isNotEmpty() }?.let { sp.add(it) }
    return sp.contains("reasoning") || sp.contains("include_reasoning")
}

private fun strArr(e: JSONObject, key: String): List<String> {
    val a = e.optJSONArray(key) ?: return emptyList()
    val out = ArrayList<String>()
    for (i in 0 until a.length()) a.optString(i, "").takeIf { it.isNotEmpty() }?.let { out.add(it) }
    return out
}

/** The ModelEntry the parser produces for one catalogue row. */
private fun entryOf(e: JSONObject): NovaBrains.ModelEntry {
    val id = e.optString("id", "")
    return NovaBrains.ModelEntry(
        provider = "openrouter", id = id,
        name = e.optString("name", id),
        ctx = e.optLong("context_length", 0),
        priceClass = null, promptPrice = null, completionPrice = null,
        family = id.substringBefore('/'), category = "", status = "",
        vision = null, deprecated = false, fromKey = false,
        inputs = strArr(e, "input_modalities"), outputs = strArr(e, "output_modalities"),
        tools = null, reasoning = reasoningOf(e)
    )
}

object PickerLevelsCatalogueFixture {
    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0]); tmp.mkdirs()
        val tree = File(args[1])
        NovaStore.init(tmp)

        val brainsSrc = File(tree, "project/src/com/nova/agent/NovaBrains.kt").readText()
        val catFile = File(tree, "project/assets/model-catalogs.json")
        val cat = JSONObject(catFile.readText(Charsets.UTF_8))
        val orr: JSONArray = cat.optJSONArray("openrouter") ?: JSONArray()

        // ---------- the parser reads exactly this key/shape (source pins) ----------
        println("== catalogue flags: the parser's derivation stands in NovaBrains ==")
        ok(brainsSrc.contains("reasoning = if (e.has(\"supported_parameters\"))"),
            "parser: reasoning derives from the entry's supported_parameters key")
        ok(brainsSrc.contains("sp.contains(\"reasoning\") || sp.contains(\"include_reasoning\")"),
            "parser: the flag is the array naming reasoning or include_reasoning — the shape merged into the asset")
        ok(brainsSrc.contains("fun modelHasSizes(e: ModelEntry): Boolean = e.reasoning == true"),
            "parser: modelHasSizes is reasoning == true — no flag, no sizes, never invented")

        // ---------- the real file, every entry driven ----------
        println("== catalogue flags: every shipped entry through the production formations ==")
        eq(orr.length(), 480, "census: the shipped openrouter half carries 480 entries (the count of record)")
        val seen = HashSet<String>()
        var flagged = 0
        var stripMisses = 0
        var suffixMisses = 0
        var unflaggedLeaks = 0
        val chainState = LinkedHashMap<String, Boolean>()
        val chain = listOf(
            "meta/muse-ember", "z-ai/glm-5.3-flash", "minimax/minimax-m3.1-flash",
            "openai/gpt-6-sol", "baidu/ernie-5.5-flash-preview:free"
        )
        for (i in 0 until orr.length()) {
            val e = orr.optJSONObject(i) ?: continue
            val id = e.optString("id", "")
            if (id.isEmpty() || !seen.add(id)) continue
            val entry = entryOf(e)
            val has = NovaBrains.modelHasSizes(entry)
            if (id in chain) chainState[id] = has
            if (has) {
                flagged++
                if (NovaBrains.sizeStripSizes(entry) != NovaBrains.MODEL_SIZES) stripMisses++
                NovaBrains.setModelSize(id, "medium")
                if (NovaBrains.seatLevelSuffix(entry) != " · Medium") suffixMisses++
            } else {
                if (NovaBrains.sizeStripSizes(entry).isNotEmpty()) unflaggedLeaks++
                NovaBrains.setModelSize(id, "medium")
                if (NovaBrains.seatLevelSuffix(entry) != "") unflaggedLeaks++
            }
        }
        eq(seen.size, 480, "census: 480 unique model ids in the shipped half")
        eq(flagged, 334, "census: 334 entries carry the reasoning flag (the 2026-12-07 OpenRouter merge of record)")
        eq(stripMisses, 0, "formation: every flagged model composes the Low / Medium / High strip")
        eq(suffixMisses, 0, "formation: every flagged model composes the seat suffix from its stored size (· Medium)")
        eq(unflaggedLeaks, 0, "formation: every unflagged model composes NO strip and NO suffix — levels are never invented")

        // ---------- the main chain, as the data stands ----------
        println("== catalogue flags: the main chain (Pick.MAIN of record) ==")
        for (id in chain.dropLast(1)) {
            eq(chainState[id], true, "chain: $id carries the flag from OpenRouter's data")
        }
        // The honest gap, pinned as the data stands at this freeze:
        // the chain's last leg is named by its :free id, and that
        // exact id is ABSENT from OpenRouter's live models list
        // (fetched 2026-12-07) — the paid sibling id is listed,
        // the :free id is not. No flag was inferred for it; the
        // gap stands for the owner's word (freeze report).
        eq(chainState["baidu/ernie-5.5-flash-preview:free"], false,
            "chain: baidu/ernie-5.5-flash-preview:free carries NO flag — its exact id is absent from the live list, and no flag is inferred")

        println("PickerLevelsCatalogueFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
