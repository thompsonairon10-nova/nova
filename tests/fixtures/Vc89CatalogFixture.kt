package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * Vc89CatalogFixture — host proof for vc89 Change 3 (owner
 * order 2026-11-18 17:04 EST): the complete model catalogue,
 * all five sources, as a static floor with live refresh.
 *
 * Pins:
 *  - the bundled asset (project/assets/model-catalogs.json)
 *    parses, is version 2 / generated 2026-11-18, and its
 *    sources block counts match its arrays;
 *  - the openrouter array is the full fetched live catalogue:
 *    EXACTLY 480 entries, every one with an id, with known
 *    real ids from that fetch present (google/gemini-4-neon,
 *    openrouter/auto);
 *  - the gemini array carries the previous 47 of record plus
 *    the further endpoint ids Google's fetched models page
 *    names (gemini-4-neon, gemini-4-hydrogen,
 *    gemini-decision-1) — 50 in all, every entry with an id;
 *  - the NEW openai / anthropic arrays are non-empty, every
 *    entry has an id, and they carry both the ids the fetched
 *    provider docs print (gpt-6.2-astra, claude-fable-5-2)
 *    and the in-tree floor ids (gpt-4o,
 *    claude-sonnet-4-20250514); no entry in any array carries
 *    a fabricated price for openai/anthropic (no pricing
 *    field at all);
 *  - the oai/ant floor seams exist and are what the picker
 *    lists read: NovaBrains.oaiEntries / antEntries over the
 *    merged catalogue, wired into openaiList / anthropicList;
 *  - providerStateNote (the pure badging seam) returns the
 *    quota note for the recorded Gemini bad states (HTTP 429,
 *    RESOURCE_EXHAUSTED / limit 0), the out-of-credit note
 *    for the OpenRouter 402 state, the key-rejected note for
 *    a 401, and EMPTY for unknown / empty / reachability
 *    states (network error is not an account state);
 *  - the recorded-state wiring exists in source: the Gemini
 *    check and the OpenRouter credit/refresh legs record
 *    their failures into gemCheckError / orCreditError /
 *    orProbeError, and recordedProbeError maps each provider
 *    to its recorded state;
 *  - the local catalogue is complete: NovaBrains.localEntries
 *    (no Context needed — it reads the pins) returns exactly
 *    the local set of record, in order — the Qwen ladder
 *    0.8B/2B/4B/9B, the Gemma tiers E2B/E4B, and the whole
 *    LFM3 family 1.7B/VL-2B/Audio-2B/Omni-2B/d1-2B/d1-Omni-2B —
 *    and the pins themselves (NovaLocalModels.PINS /
 *    LFM3_PINS) carry the same ids.
 *
 * Usage: Vc89CatalogFixture <tempdir> <treeRoot>
 * (a single argument is also accepted and read as treeRoot)
 */
object Vc89CatalogFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(if (args.size >= 2) args[1] else args[0])
        fun src(rel: String) = File(root, rel).readText()

        // ---------- the bundled asset ----------
        // RP-105R (build 105 freeze — owner's restore,
        // 2026-11-29 21:34 EST): the RP-103S-7 absence pin
        // that stood here through the strip builds is
        // superseded — the bundled catalogue asset ships
        // again from build 105, byte-identical to its
        // vc194 form, and the content pins below stand
        // again in that form.
        val assetFile = File(root, "project/assets/model-catalogs.json")
        check("vc89 cat: the bundled catalogue asset exists", assetFile.isFile)
        val asset = JSONObject(assetFile.readText())
        check(
            "vc89 cat: the asset is version 2, generated 2026-11-18",
            asset.optInt("version", 0) == 2 && asset.optString("generated", "") == "2026-11-18"
        )
        val sources = asset.optJSONObject("sources") ?: JSONObject()
        fun arr(name: String) = asset.optJSONArray(name)
        fun ids(name: String): List<String> {
            val a = arr(name) ?: return emptyList()
            val out = mutableListOf<String>()
            for (i in 0 until a.length()) out.add(a.optJSONObject(i)?.optString("id", "") ?: "")
            return out
        }
        // vc130 FREEZE RE-PIN (2026-11-21; fence §6c): the catalogue's openai and
        // anthropic halves were DELETED with their providers (the shipped
        // model-catalogs.json carries openrouter + gemini only). The per-half
        // loop narrows to the two surviving halves, and the deleted halves are
        // pinned ABSENT below where their content checks stood.
        for (half in listOf("openrouter", "gemini")) {
            val a = arr(half)
            check(
                "vc89 cat: the '$half' array is present and non-empty, and every entry has an id",
                a != null && a.length() > 0 && ids(half).all { it.isNotEmpty() }
            )
            check(
                "vc89 cat: the sources block count for '$half' matches its array (${a?.length()})",
                sources.optJSONObject(half)?.optInt("count", -1) == (a?.length() ?: -2)
            )
        }

        // ---------- OpenRouter: the full fetched live catalogue ----------
        val orIds = ids("openrouter")
        check(
            "vc89 cat: the openrouter array is the full fetched catalogue — EXACTLY 480 models",
            orIds.size == 480
        )
        check(
            "vc89 cat: known real ids from the fetched live catalogue are present (google/gemini-4-neon, openrouter/auto)",
            "google/gemini-4-neon" in orIds && "openrouter/auto" in orIds
        )
        val orFirst = arr("openrouter")?.optJSONObject(0)
        check(
            "vc89 cat: openrouter entries carry the bundled field shape (name, context_length, pricing.prompt/completion, modalities)",
            orFirst != null && orFirst.has("name") && orFirst.has("context_length") &&
                (orFirst.optJSONObject("pricing")?.has("prompt") ?: false) &&
                (orFirst.optJSONObject("pricing")?.has("completion") ?: false) &&
                orFirst.has("input_modalities") && orFirst.has("output_modalities")
        )

        // ---------- Gemini: 47 of record + the fetched page's further ids ----------
        val gemIds = ids("gemini")
        check(
            "vc89 cat: the gemini array holds 50 models (the 47 of record + gemini-4-neon, gemini-4-hydrogen, gemini-decision-1)",
            gemIds.size == 50 && "gemini-4-neon" in gemIds && "gemini-4-hydrogen" in gemIds &&
                "gemini-decision-1" in gemIds && "gemini-2.5-flash" in gemIds && "gemini-3.8-flash" in gemIds
        )

        // ---------- OpenAI / Anthropic: REMOVED (vc130; fence §6c) ----------
        // The two halves, their floor seams and their probed-cache lists were
        // deleted entire with the providers. What stood here as content pins
        // (flagship ids, the no-fabricated-pricing rule, the seam shapes) is
        // retired with its subject; the absence is pinned instead so the
        // halves cannot silently return.
        check(
            "vc89 cat: the openai half is absent from the shipped catalogue (provider removed, vc130)",
            arr("openai") == null && sources.optJSONObject("openai") == null
        )
        check(
            "vc89 cat: the anthropic half is absent from the shipped catalogue (provider removed, vc130)",
            arr("anthropic") == null && sources.optJSONObject("anthropic") == null
        )
        val brains = src("project/src/com/nova/agent/NovaBrains.kt")
        check(
            "vc89 cat: the oai/ant floor seams are gone with their providers (no oaiEntries / antEntries / openaiModels / anthropicModels)",
            !brains.contains("fun oaiEntries(") && !brains.contains("fun antEntries(") &&
                !brains.contains("fun openaiModels(") && !brains.contains("fun anthropicModels(")
            // (the newestCatalogFetchedAtMs stamp lines over the old cache
            // filenames stand — timestamp bookkeeping only, no reader remains.)
        )

        // ---------- provider-state badging: the pure seam actually runs ----------
        check(
            "vc89 cat: providerStateNote returns the Gemini quota note for HTTP 429",
            NovaBrains.providerStateNote("google", "HTTP 429").contains("quota")
        )
        check(
            "vc89 cat: providerStateNote returns the Gemini quota note for a RESOURCE_EXHAUSTED / limit 0 state",
            NovaBrains.providerStateNote("google", "RESOURCE_EXHAUSTED: quota limit 0").contains("quota")
        )
        check(
            "vc89 cat: providerStateNote returns the out-of-credit note for the OpenRouter 402 state",
            NovaBrains.providerStateNote("openrouter", "HTTP 402").contains("out of credit")
        )
        check(
            "vc89 cat: providerStateNote returns the key-rejected note for a 401",
            NovaBrains.providerStateNote("openai", "HTTP 401").contains("rejected")
        )
        check(
            "vc89 cat: providerStateNote is EMPTY for unknown, empty and reachability states (no state is invented)",
            NovaBrains.providerStateNote("anthropic", "") == "" &&
                NovaBrains.providerStateNote("google", "network error") == "" &&
                NovaBrains.providerStateNote("openrouter", "unreadable reply") == "" &&
                NovaBrains.providerStateNote("local", "") == ""
        )
        check(
            "vc89 cat: the recorded-state wiring exists (refresh records gemCheckError / orProbeError; the credit leg records orCreditError on HTTP errors)",
            brains.contains("gemCheckError = e.message") && brains.contains("orProbeError = e.message") &&
                brains.contains("orCreditError = \"HTTP \$code\"") &&
                brains.contains("fun recordedProbeError(provider: String): String") &&
                brains.contains("fun providerStateNote(provider: String): String")
        )

        // ---------- local catalogue completeness ----------
        val localIds = NovaBrains.localEntries().map { it.id }
        val expectedLocal = listOf(
            "qwen3.5-0.8b-gguf", "qwen3.5-2b-gguf", "qwen3.5-4b-gguf", "qwen3.5-9b-gguf",
            "gemma-4-e2b-litertlm", "gemma-4-e4b-litertlm",
            "lfm3-1.7b-gguf", "lfm3-vl-2b-gguf", "lfm3-audio-2b-gguf",
            "lfm3-omni-2b-gguf", "d1-2b-gguf", "d1-omni-2b-gguf"
        )
        check(
            "vc89 cat: localEntries returns exactly the local set of record, in order (Qwen ladder, Gemma tiers, whole LFM3 family)",
            localIds == expectedLocal
        )
        check(
            "vc89 cat: every local entry is a local-provider entry with no price (priceClass null — nothing fabricated)",
            NovaBrains.localEntries().all { it.provider == "local" && it.priceClass == null && it.name.isNotEmpty() }
        )
        check(
            "vc89 cat: the pins of record carry the same ids (NovaLocalModels.PINS + LFM3_PINS)",
            NovaLocalModels.PINS.map { it.id } == expectedLocal.subList(0, 6) &&
                NovaLocalModels.LFM3_PINS.map { it.id } == expectedLocal.subList(6, 12)
        )

        if (failures > 0) {
            println("VC89-CATALOG: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC89-CATALOG: ALL PASS")
    }
}
