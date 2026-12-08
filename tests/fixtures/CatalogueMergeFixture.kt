// CatalogueMergeFixture — build 152 (vc244)
// §MERGE-FIXTURE, the phone's-real-road half of the model
// levels fix (owner's order, 2026-12-07 23:06 EST: "Build
// 152 — fix the catalogue road so the levels actually show").
//
// The defect build 151 missed: its flags landed in the
// BUNDLED catalogue (project/assets/model-catalogs.json),
// and its fixture read that file directly. But on the
// owner's phone the picker reads NovaBrains.mergedCatalog —
// and the phone's live cache (nova_model_catalog_v1.json,
// written by refreshCatalogs) wins that merge whole, because
// the bundled asset carries no fetchedAt stamp. The cache's
// rich entries were built by refreshCatalogs WITHOUT the
// API's supported_parameters array, so every entry parsed
// reasoning=null and no Low / Medium / High strip could ever
// show on his phone. Build 152 closes the road end to end:
// §REFRESH-CARRIES-FLAGS (the refresh copies the API's
// supported_parameters into each rich entry verbatim) and
// §MERGE-FILLS-FLAGS (when the cache wins, mergedCatalog
// fills that one key per entry from the bundled asset's
// entry with the same id).
//
// What this fixture exercises, honestly: mergedCatalog and
// refreshCatalogs need an Android Context and the network,
// so — following the standing fixture pattern of
// PickerLevelsCatalogueFixture — the merge and refresh
// formations are DUPLICATED here line-for-line from the
// production source, and the duplication is tied to the
// production text by exact source pins below (if the
// production seams move, these pins fail). The duplicated
// formations run over the REAL bundled asset and a stripped
// live cache built in the exact shape refreshCatalogs
// writes; the entries the road produces are then driven
// through the REAL production formations — NovaBrains'
// parser derivation (duplicated from orEntries.addRich, as
// in PickerLevelsCatalogueFixture) and the production
// modelHasSizes / sizeStripSizes / seatLevelSuffix /
// setModelSize, which need no Context.
//
// Run: CatalogueMergeFixture <tempdir> <treeRoot>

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

/**
 * The rich entry refreshCatalogs builds for one API model
 * object, duplicated from the production formation — the
 * §REFRESH-CARRIES-FLAGS form (build 152): id, name, ctx,
 * context_length, modalities, pricing, AND the API's
 * supported_parameters verbatim when it carries one.
 */
private fun refreshRichOf(m: JSONObject): JSONObject {
    val id = m.optString("id", "")
    val arch = m.optJSONObject("architecture")
    val o = JSONObject()
        .put("id", id)
        .put("name", m.optString("name", id))
        .put("ctx", m.optLong("context_length", 0))
        .put("context_length", m.optLong("context_length", 0))
        .put("input_modalities", arch?.optJSONArray("input_modalities") ?: JSONArray())
        .put("output_modalities", arch?.optJSONArray("output_modalities") ?: JSONArray())
    val pricing = m.optJSONObject("pricing")
    if (pricing != null) o.put("pricing", pricing)
    val sp = m.optJSONArray("supported_parameters")
    if (sp != null) o.put("supported_parameters", sp)
    return o
}

/**
 * The same rich formation WITHOUT the flag carry — the
 * pre-152 refresh shape, i.e. exactly what the cache on the
 * owner's phone holds today. Used to build the stripped
 * live cache this fixture merges against.
 */
private fun refreshRichStrippedOf(m: JSONObject): JSONObject {
    val id = m.optString("id", "")
    val arch = m.optJSONObject("architecture")
    val o = JSONObject()
        .put("id", id)
        .put("name", m.optString("name", id))
        .put("ctx", m.optLong("context_length", 0))
        .put("context_length", m.optLong("context_length", 0))
        .put("input_modalities", arch?.optJSONArray("input_modalities") ?: JSONArray())
        .put("output_modalities", arch?.optJSONArray("output_modalities") ?: JSONArray())
    val pricing = m.optJSONObject("pricing")
    if (pricing != null) o.put("pricing", pricing)
    return o
}

/**
 * NovaBrains.mergedCatalog's openrouter road, duplicated
 * from the production source with the §MERGE-FILLS-FLAGS
 * block (build 152): the half with the later fetchedAt wins
 * whole; when the live cache wins, the one missing key is
 * filled per entry from the bundled asset. The google half
 * and the resolution-cache harvest are outside the road
 * under proof and are not duplicated.
 */
private fun mergedOpenrouter(asset: JSONObject, live: JSONObject?): Any? {
    val out = JSONObject(asset.toString())
    if (live != null) {
        val liveAt = live.optString("fetchedAt", "")
        if (liveAt > asset.optString("fetchedAt", "")) {
            if (live.has("openrouter")) out.put("openrouter", live.opt("openrouter"))
            out.put("fetchedAt", liveAt)
            try {
                val assetOr = asset.optJSONArray("openrouter")
                val flagsById = HashMap<String, JSONArray>()
                if (assetOr != null) {
                    for (i in 0 until assetOr.length()) {
                        val ae = assetOr.optJSONObject(i) ?: continue
                        val asp = ae.optJSONArray("supported_parameters") ?: continue
                        val aid = ae.optString("id", "")
                        if (aid.isNotEmpty()) flagsById[aid] = asp
                    }
                }
                fun fillFlags(arr: JSONArray?) {
                    if (arr == null) return
                    for (i in 0 until arr.length()) {
                        val ce = arr.optJSONObject(i) ?: continue
                        if (ce.has("supported_parameters")) continue
                        val csp = flagsById[ce.optString("id", "")] ?: continue
                        ce.put("supported_parameters", JSONArray(csp.toString()))
                    }
                }
                when (val half = out.opt("openrouter")) {
                    is JSONArray -> fillFlags(half)
                    is JSONObject -> fillFlags(half.optJSONArray("models"))
                }
            } catch (e: Exception) {
                // A flag fill failure never breaks the merge.
            }
        }
    }
    return out.opt("openrouter")
}

/** orEntries over a merged openrouter half (both shapes), duplicated formation. */
private fun entriesOf(half: Any?): List<NovaBrains.ModelEntry> {
    val out = ArrayList<NovaBrains.ModelEntry>()
    val seen = HashSet<String>()
    fun add(e: JSONObject) {
        val id = e.optString("id", "")
        if (id.isEmpty() || !seen.add(id)) return
        out.add(entryOf(e))
    }
    when (half) {
        is JSONArray -> for (i in 0 until half.length()) half.optJSONObject(i)?.let { add(it) }
        is JSONObject -> {
            val models = half.optJSONArray("models") ?: JSONArray()
            for (i in 0 until models.length()) models.optJSONObject(i)?.let { add(it) }
        }
    }
    return out
}

object CatalogueMergeFixture {
    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0]); tmp.mkdirs()
        val tree = File(args[1])
        NovaStore.init(tmp)

        val brainsSrc = File(tree, "project/src/com/nova/agent/NovaBrains.kt").readText()
        val catFile = File(tree, "project/assets/model-catalogs.json")
        val asset = JSONObject(catFile.readText(Charsets.UTF_8))
        val assetOr: JSONArray = asset.optJSONArray("openrouter") ?: JSONArray()
        val assetById = HashMap<String, JSONObject>()
        for (i in 0 until assetOr.length()) {
            val e = assetOr.optJSONObject(i) ?: continue
            val id = e.optString("id", "")
            if (id.isNotEmpty()) assetById[id] = e
        }

        val chainFlagged = listOf(
            "meta/muse-ember", "z-ai/glm-5.3-flash",
            "minimax/minimax-m3.1-flash", "openai/gpt-6-sol"
        )
        val ernie = "baidu/ernie-5.5-flash-preview:free"

        // ---------- source pins: the production seams stand as duplicated ----------
        println("== catalogue merge: the production seams stand in NovaBrains ==")
        ok(brainsSrc.contains("val sp = m.optJSONArray(\"supported_parameters\")") &&
            brainsSrc.contains("if (sp != null) o.put(\"supported_parameters\", sp)"),
            "refresh: §REFRESH-CARRIES-FLAGS stands — the refresh copies the API's supported_parameters into the rich entry")
        ok(brainsSrc.contains("fun fillFlags(arr: JSONArray?)") &&
            brainsSrc.contains("ce.put(\"supported_parameters\", JSONArray(csp.toString()))"),
            "merge: §MERGE-FILLS-FLAGS stands — the winning cache entry gains the asset's array for its id, as a copy")
        ok(brainsSrc.contains("if (ce.has(\"supported_parameters\")) continue"),
            "merge: an entry already carrying the key is never overwritten")
        ok(brainsSrc.contains("if (live.has(\"openrouter\")) out.put(\"openrouter\", live.opt(\"openrouter\"))"),
            "merge: the winning cache half rides whole, in either cache shape")
        ok(!asset.has("fetchedAt"),
            "asset: the bundled catalogue carries no fetchedAt — any live cache wins the merge (the road this fixture walks)")

        // ---------- the stripped cache, in the shape the phone holds ----------
        println("== catalogue merge: the stripped live cache (the pre-152 refresh shape) ==")
        val picked = chainFlagged + ernie
        val strippedModels = JSONArray()
        for (id in picked) {
            val src = assetById[id]
            ok(src != null, "cache build: $id stands in the bundled asset")
            if (src != null) strippedModels.put(refreshRichStrippedOf(src))
        }
        val live = JSONObject()
            .put("fetchedAt", "2026-12-08T04:00:00Z")
            .put("openrouter", JSONObject().put("models", strippedModels))
        var strippedCount = 0
        for (i in 0 until strippedModels.length()) {
            if (!strippedModels.optJSONObject(i).has("supported_parameters")) strippedCount++
        }
        eq(strippedCount, picked.size,
            "cache build: every stripped cache entry lacks supported_parameters — the defect's starting state")

        // The defect itself, pinned: through the merge with NO
        // fill (the stripped cache parsed as it stands), the
        // chain's head reads no sizes at all.
        val bareEntries = entriesOf(live.optJSONObject("openrouter"))
        val bareEmber = bareEntries.firstOrNull { it.id == "meta/muse-ember" }
        ok(bareEmber != null && bareEmber.reasoning == null && !NovaBrains.modelHasSizes(bareEmber),
            "defect pinned: the stripped cache alone parses Ember reasoning=null — no sizes, the owner's report")

        // ---------- the phone's real road, with the fill ----------
        println("== catalogue merge: cache wins, flags fill, levels compose ==")
        val merged = mergedOpenrouter(asset, live)
        val entries = entriesOf(merged)
        val byId = entries.associateBy { it.id }
        eq(entries.size, picked.size, "merge: the cache's entries are the merged half — none added, none removed")
        for (id in chainFlagged) {
            val e = byId[id]
            ok(e != null && e.reasoning == true,
                "merge: $id parses reasoning=true — the asset's flag filled the cache's missing key")
            ok(e != null && NovaBrains.sizeStripSizes(e) == NovaBrains.MODEL_SIZES,
                "merge: $id composes the Low / Medium / High strip through the production formation")
            if (e != null) {
                NovaBrains.setModelSize(id, "medium")
                eq(NovaBrains.seatLevelSuffix(e), " · Medium",
                    "merge: $id composes the seat suffix from its stored size (· Medium)")
            }
        }
        // (b) nothing invented: Ernie's asset entry carries no
        // supported_parameters (build 151's pinned gap — its
        // exact id is absent from OpenRouter's live list), so
        // the fill has nothing to give it and it stays null.
        val ern = byId[ernie]
        ok(ern != null && ern.reasoning == null,
            "merge: $ernie still parses reasoning=null — its asset entry carries no flag, and none is invented")
        ok(ern != null && NovaBrains.sizeStripSizes(ern).isEmpty(),
            "merge: $ernie composes no strip")

        // The JSONArray cache shape takes the same fill.
        val liveArr = JSONObject()
            .put("fetchedAt", "2026-12-08T04:00:00Z")
            .put("openrouter", JSONArray(strippedModels.toString()))
        val mergedArr = entriesOf(mergedOpenrouter(asset, liveArr))
        val arrEmber = mergedArr.firstOrNull { it.id == "meta/muse-ember" }
        ok(arrEmber != null && arrEmber.reasoning == true,
            "merge: the JSONArray cache shape takes the same fill — Ember reasoning=true")

        // No cache at all: the bundled asset serves as it stands.
        val assetEntries = entriesOf(mergedOpenrouter(asset, null))
        val assetEmber = assetEntries.firstOrNull { it.id == "meta/muse-ember" }
        ok(assetEmber != null && assetEmber.reasoning == true,
            "merge: with no live cache the bundled asset serves whole — Ember reasoning=true (build 151's road, intact)")

        // ---------- (c) the refresh road after the fix ----------
        println("== catalogue merge: the refresh carries the flag end to end ==")
        val apiEmber = assetById["meta/muse-ember"]
        ok(apiEmber != null, "refresh: the API-shape Ember object stands in the asset of record")
        if (apiEmber != null) {
            val rich = refreshRichOf(apiEmber)
            ok(rich.has("supported_parameters"),
                "refresh: the rich entry built the refresh way now carries supported_parameters")
            val parsed = entryOf(rich)
            ok(parsed.reasoning == true && NovaBrains.modelHasSizes(parsed),
                "refresh: that entry parses reasoning=true — a post-152 refresh keeps the levels alive")
            val stripped = refreshRichStrippedOf(apiEmber)
            ok(entryOf(stripped).reasoning == null,
                "refresh: the same object built the pre-152 way parses reasoning=null — the carry is the difference")
        }

        println("CatalogueMergeFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
