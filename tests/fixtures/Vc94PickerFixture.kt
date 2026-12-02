package com.nova.agent

import java.io.File

/**
 * Vc94PickerFixture — host proof for vc94 Defect 4 (owner
 * order 2026-11-19 07:05 EST: "Give all my models").
 *
 * The owner's phone, shipped vc93 picker: his Gemini key
 * returns 65 models and the refresh probe line said "50
 * can chat", yet the picker header said "28 for chat";
 * OpenRouter refreshed at 480 models and none were in
 * view. Root causes proven in code: TWO "can chat"
 * classifications (the probe's generateContent set vs the
 * picker's stored catalogue category), key-returned models
 * missing from the bundled catalogue listed only when
 * they could chat (the rest dropped), and ONE MAX_ROWS=200
 * window shared across all provider groups acting as a
 * silent cap (the 480-row OpenRouter group could never
 * fully render; later groups starved).
 *
 * This fixture drives the production seams the fix is
 * built from (NovaBrains.geminiCategoryFor /
 * geminiCanChat — the ONE classification;
 * NovaModelPicker.windowCaps — the window predicate every
 * group loop calls) plus source pins for the Android-view
 * wiring that cannot run host-side (googleEntries listing
 * every key id, the header count, the expand row):
 *
 * vc118-A RE-PIN, pre-freeze (Track P; charter amendments
 * 2026-11-20 02:57/03:01 EST + SHAPE 2): the composer
 * sheet is removed and its list-building moves into
 * Settings › Provider & model — the window predicate is
 * now NovaSettingsPicker.windowCaps (same name, same
 * semantics, carried verbatim) and the source pins below
 * read NovaSettingsPicker.kt. The Gemini classification
 * pins (the fixture's core) stand verbatim — the ONE
 * classification did not move. The window-wiring pins are
 * re-shaped for the fold page: its lists render through
 * ONE emit door (emitRow), so the predicate has exactly
 * one call site by construction instead of one per group
 * loop; the Show-all row and the reset sites are pinned
 * at their new homes (provider pick + search watcher).
 *
 *  - a synthetic key check in the owner's shape: 65 ids,
 *    50 with generateContent in their methods; the
 *    catalogue calls only 28 of them chat_text (the other
 *    22 chat-capable are mislabelled as specialists), 15
 *    cannot chat (embeddings / image / video / bare
 *    countTokens), 5 of the 65 are not in the catalogue
 *    at all;
 *  - after the one classification: all 65 classify into a
 *    real picker group (listed — none dropped), exactly
 *    50 classify chat_text (== the probe's count: the two
 *    numbers agree by construction), the 22 mislabelled
 *    chat models are chat again, and the 15 non-chat land
 *    in their derived groups (embeddings / image / video /
 *    specialist);
 *  - every chat-capable model passes BOTH of the picker's
 *    pick gates (its group is chat_text AND it is not
 *    key-missed, being in the key's returned set) — the
 *    host-provable form of "can actually be picked";
 *  - with no key check (or for ids the key did not
 *    return) the catalogue category stands untouched —
 *    the shipped fallback and the "Not returned by your
 *    key" population are preserved;
 *  - the window predicate over a 480-row OpenRouter set:
 *    windowed, exactly MAX_ROWS paint and 280 are counted
 *    as held back (the expand row's number); expanded,
 *    all 480 paint and none are held back — every model
 *    reachable in place.
 *
 * Usage: Vc94PickerFixture <tempdir> <treeRoot>
 */
object Vc94PickerFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args.getOrElse(1) { args.getOrElse(0) { "." } })
        val brainsSrc = File(root, "project/src/com/nova/agent/NovaBrains.kt").readText()
        val pickerSrc = File(root, "project/src/com/nova/agent/NovaSettingsPicker.kt").readText()

        // ---------- the owner's shape: 65 returned, 50 chat ----------
        val ids = (1..65).map { "gem-fixture-%02d".format(it) }
        val methods = linkedMapOf<String, Set<String>>()
        val chat = linkedSetOf<String>()
        // Catalogue categories as the shipped snapshot holds
        // them: only 28 of the chat-capable called chat_text.
        val catalogueCat = linkedMapOf<String, String>()
        val mislabelled = listOf("live_audio", "image_generation", "agents_tools", "embeddings")
        for ((i, id) in ids.withIndex()) {
            when {
                i < 50 -> {
                    methods[id] = setOf("generateContent", "countTokens")
                    chat.add(id)
                    catalogueCat[id] = if (i < 28) "chat_text" else mislabelled[(i - 28) % mislabelled.size]
                }
                i < 54 -> { methods[id] = setOf("embedContent"); catalogueCat[id] = "chat_text" }
                i < 57 -> { methods[id] = setOf("predict", "countTokens"); catalogueCat[id] = "image_generation" }
                i < 59 -> { methods[id] = setOf("generateVideo"); catalogueCat[id] = "chat_text" }
                else -> { methods[id] = setOf("countTokens"); catalogueCat[id] = "chat_text" }
            }
        }
        // 5 of the 65 are NOT in the catalogue at all (the
        // last five — key-only rows; googleEntries passes ""
        // as their catalogue category).
        val keyOnly = ids.takeLast(5).toSet()
        val keyCheck = NovaBrains.GemKeyCheck(
            ids = ids.toSet(), chat = chat, total = ids.size, atMs = 1L, methods = methods
        )

        // ---------- one classification over the whole set ----------
        val classified = ids.associateWith { id ->
            NovaBrains.geminiCategoryFor(id, if (id in keyOnly) "" else catalogueCat[id] ?: "", keyCheck)
        }
        check(
            "vc94 picker: all 65 key-returned models classify into a real picker group (listed, none dropped)",
            classified.size == 65 && classified.values.all { it in NovaBrains.GEMINI_CAT_ORDER }
        )
        check(
            "vc94 picker: the picker's chat count IS the probe's — 50 classify chat_text, the set the key check counted",
            classified.values.count { it == "chat_text" } == 50 &&
                classified.filterValues { it == "chat_text" }.keys == chat
        )
        check(
            "vc94 picker: the 22 catalogue-mislabelled chat models are chat again under the key's word",
            (28 until 50).all { classified[ids[it]] == "chat_text" }
        )
        check(
            "vc94 picker: non-chat key models land in their derived groups (4 embeddings, 3 image, 2 video, 6 specialist)",
            classified.values.count { it == "embeddings" } == 4 &&
                classified.values.count { it == "image_generation" } == 3 &&
                classified.values.count { it == "video_generation" } == 2 &&
                classified.values.count { it == "specialist" } == 6
        )
        check(
            "vc94 picker: key-only models (missing from the catalogue) are listed too — the 5 land in specialist, not dropped",
            keyOnly.all { classified[it] == "specialist" }
        )

        // ---------- pickability: both picker gates pass ----------
        check(
            "vc94 picker: every chat-capable model passes both pick gates (chat_text group + returned by the key, so no key-miss note)",
            chat.all { id ->
                NovaBrains.geminiCanChat(id, catalogueCat[id] ?: "", keyCheck) && id in keyCheck.ids
            }
        )
        check(
            "vc94 picker: no non-chat key model is chat under the one classification (specialists stay honestly unselectable)",
            (ids.toSet() - chat).none { id ->
                NovaBrains.geminiCanChat(id, if (id in keyOnly) "" else catalogueCat[id] ?: "", keyCheck)
            }
        )

        // ---------- fallback: no check / not returned ----------
        check(
            "vc94 picker: without a key check the catalogue category stands untouched (shipped fallback preserved)",
            ids.all { NovaBrains.geminiCategoryFor(it, catalogueCat[it] ?: "", null) == (catalogueCat[it] ?: "") }
        )
        check(
            "vc94 picker: a catalogue model the key did NOT return keeps its catalogue category (the key-miss population is unchanged)",
            NovaBrains.geminiCategoryFor("gem-not-returned", "chat_text", keyCheck) == "chat_text" &&
                NovaBrains.geminiCategoryFor("gem-not-returned", "embeddings", keyCheck) == "embeddings"
        )

        // ---------- reachability: the window over 480 rows ----------
        var shownW = 0
        var cappedW = 0
        repeat(480) {
            if (NovaSettingsPicker.windowCaps(shownW, expanded = false)) cappedW++ else shownW++
        }
        check(
            "vc94 picker: windowed, the first window paints and the rest are counted for the expand row (200 shown, 280 held)",
            shownW == 200 && cappedW == 280
        )
        var shownE = 0
        var cappedE = 0
        repeat(480) {
            if (NovaSettingsPicker.windowCaps(shownE, expanded = true)) cappedE++ else shownE++
        }
        check(
            "vc94 picker: expanded, all 480 OpenRouter rows paint and none are held back — every model reachable in place",
            shownE == 480 && cappedE == 0
        )

        // ---------- wiring pins (Android-view code, host-unrunnable) ----------
        check(
            "vc94 picker: googleEntries lists EVERY key-returned id and classifies through the one seam",
            brainsSrc.contains("for (id in check.ids.sorted())") &&
                brainsSrc.contains("geminiCategoryFor(") &&
                brainsSrc.contains("val methods = linkedMapOf<String, Set<String>>()")
        )
        check(
            "vc94 picker: the probe's reported total is the set count (probe line and picker counts count the same models)",
            brainsSrc.contains("GemKeyCheck(ids, chat, ids.size, System.currentTimeMillis(), methods)") &&
                brainsSrc.contains("Gemini checked against your key: \${ids.size} returned, \${chat.size} can chat.")
        )
        // vc101 gate-expectation correction, pre-freeze
        // (2026-11-19, vc101 charter — owner orders
        // 2026-11-19 15:29/15:39 EST, routing table of
        // record 15:44 EST): the chartered Nova router
        // picker group routes its loop through the same
        // window predicate — the count grows by exactly
        // that one, 9 -> 10. The pin's claim is unchanged:
        // no bare cap remains in the render path.
        // vc118-A gate-expectation correction, pre-freeze
        // (Track P; charter amendments + SHAPE 2, owner
        // "Build now" 2026-11-20 05:37 EST): the sheet's
        // per-group loops are replaced by the Settings
        // fold page's ONE emit door (emitRow) — every list
        // the page renders passes through it, so the
        // predicate has exactly ONE call site by
        // construction (10 -> 1). The pin's claim is
        // unchanged and stronger: no bare cap remains in
        // the render path, and no loop can grow one.
        check(
            // sixpick tabbed-page re-pin (2026-11-21): the correction of record
            // (21:58 EST) gives the page TWO windowed list surfaces — the slot
            // chooser (renderSlotList) and the provider pages (providerPage) —
            // so the windowCaps call sites move 1 -> 2, one per surface, and
            // the single emitSlotRow door is gone with the segment-era chooser:
            // both surfaces emit through modelRow under the same predicate.
            // The claim is unchanged: every list routes through the window
            // predicate and no bare cap remains in any render path.
            // FREEZE-FIX RE-PIN E (parent sign-off, 2026-11-22; gate-expectation
            // fence — see FIX-REPORT.md): the tab build freeze replaced the
            // tabbed surface whole with the owner-confirmed Providers API form
            // (owner-confirmed 2026-11-22 05:26 EST). The sections page
            // (pickerPage) renders chains, not the catalogue list; the ONE
            // windowed list surface that stands is the change flow's grouped
            // search list on the provider page — so the windowCaps call sites
            // move 2 -> 1, and the slot chooser door (renderSlotList) is gone
            // with the tabbed surface. The claim is unchanged: every list
            // routes through the window predicate and no bare cap remains.
            "vc94 picker: every list routes through the window predicate — no bare cap remains in the render path (Providers API form: the one windowCaps door — the change flow's search list on the provider page; freeze-fix re-pin E (2026-11-22); was the two tabbed doors under the sixpick re-pin (2026-11-21))",
            !pickerSrc.replace("fun windowCaps(shown: Int, expanded: Boolean): Boolean = !expanded && shown >= MAX_ROWS", "")
                .contains("shown >= MAX_ROWS") &&
                pickerSrc.split("windowCaps(shown, rowsExpanded)").size - 1 == 1 &&
                !pickerSrc.contains("fun renderSlotList(") && pickerSrc.contains("fun providerPage(") && pickerSrc.contains("fun pickerPage(")
        )
        check(
            // FREEZE-FIX RE-PIN E (parent sign-off, 2026-11-22): the reset
            // census names the new surface's sites — with the tabbed slot
            // chooser gone (see the window-predicate pin above), the resets
            // are the provider page's two: its open + its search change
            // (4 -> 2).
            "vc94 picker: the overflow is a tappable expand row, and the window resets when a list surface opens (Providers API form; freeze-fix re-pin E (2026-11-22): the reset census is 2 sites — the provider page's open + its search change; was 4 across the two tabbed surfaces under the sixpick re-pin (2026-11-21))",
            pickerSrc.contains("\"Show all — \$capped more matching models\"") &&
                pickerSrc.contains("rowsExpanded = true") &&
                pickerSrc.contains("fun providerPage(") &&
                // vc130 FREEZE RE-PIN (2026-11-21; fence §6g): the reset census is
                // 2 sites in the restructured picker (provider Manage open + search
                // change), and the vc118-era foldOpen = "model" marker is gone —
                // the model fold's open state is manageOpen && chosenProvider == p.
                // sixpick tabbed-page re-pin (2026-11-21): 2 -> 4 with the second
                // list surface (see the note at the window-predicate pin above).
                // FREEZE-FIX RE-PIN E (2026-11-22): 4 -> 2 with the tabbed
                // surface replaced whole (see the notes above).
                pickerSrc.split("rowsExpanded = false").size - 1 == 2
        )
        // (nova1 re-pin (2026-11-21): the "Gemini header counts" leg is
        // RETIRED — it pinned the Keys card's Gemini Manage fold,
        // deleted with the card in the nova1 redraw; the Gemini
        // catalogue machinery it counted over (modelRows /
        // GEMINI_CAT_* in NovaBrains) stands untouched.)

        check(
            "vc94 picker: the specialist group is real — labelled, ordered, and its unselectable note says why",
            NovaBrains.GEMINI_CAT_LABEL["specialist"] == "Specialist" &&
                "specialist" in NovaBrains.GEMINI_CAT_ORDER &&
                pickerSrc.contains("\"specialist\" to \"a specialist model")
        )

        if (failures > 0) {
            println("VC94-PICKER: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC94-PICKER: ALL PASS")
    }
}
