package com.nova.agent

import java.io.File

/**
 * Vc118PickerFixture — host proof for vc118-A Track P (the
 * Settings picker; design §1.6–§1.8 + track-a-keys §§2/7/8
 * + the charter's SHAPE 2 ruling): Settings › Providers API
 * replaces the API-keys page and the composer sheet
 * as the ONE pick surface.
 *
 * Drives the page's pure seams (NovaSettingsPicker's
 * list-building over (bakedSlots, catalogues, deadSet,
 * query), the tree's pure-core idiom):
 *  - F2 offerability: a baked manifest of {openrouter}
 *    offers exactly [Nova, OpenRouter, On this phone];
 *    an all-baked manifest offers every section in fold
 *    order; Local is always offered; a provider with no
 *    baked key is absent (never a visible-but-unrunnable
 *    pick).
 *  - Provenance labelling: a live section reads "Live ·
 *    refreshed <when>"; a snapshot reads "Bundled
 *    snapshot · <date>" and carries the refresh failure
 *    reason when one is recorded; a snapshot line NEVER
 *    claims Live; the router/local lines make no list
 *    claim at all.
 *  - Dead sections: a baked-but-unusable slot puts its
 *    provider in the dead set while it stays OFFERED
 *    (visible); every model row of a dead provider is
 *    unpickable; a live provider's ordinary rows pick.
 *  - Search: the sheet's token rule carried over — text
 *    tokens over name+id+extra; free/paid/dynamic act as
 *    a price filter on the OpenRouter section only and
 *    are inert as a price filter elsewhere.
 *  - The staleness clock: first open per process always
 *    refreshes; a newest cache older than 24h refreshes;
 *    a fresh cache does not.
 *  - F9 chip / /model routing (source pins): no caller of
 *    the removed sheet's show() remains anywhere in
 *    production; the composer chip tap and /model both
 *    route to act.show("setpage", "keys"); the Settings
 *    dispatch + title + category name the picker page.
 *  - The Gemini persistence + per-section provenance
 *    seams the page reads exist in NovaBrains (source
 *    pins over Track P's PATCHES.md blocks, applied by
 *    the coordinator before the battery runs).
 *
 * Usage: Vc118PickerFixture <tempdir> <treeRoot>
 */
object Vc118PickerFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    private fun entry(provider: String, id: String, name: String, priceClass: String? = null, category: String = ""): NovaBrains.ModelEntry =
        NovaBrains.ModelEntry(
            provider = provider, id = id, name = name, ctx = 0,
            priceClass = priceClass, promptPrice = null, completionPrice = null,
            family = if (provider == "openrouter") id.substringBefore('/') else provider,
            category = category, status = "current", vision = null,
            deprecated = false, fromKey = false, inputs = emptyList(), outputs = emptyList()
        )

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(if (args.size >= 2) args[1] else args[0])
        val agentDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(agentDir, name)
            return if (f.isFile) f.readText() else ""
        }

        // ---------- F2: offerability ----------
        check(
            "vc118 picker F2: baked manifest {openrouter} offers exactly [Nova, OpenRouter, On this phone]",
            NovaSettingsPicker.offeredProviders(setOf("openrouter")) == listOf("nova-router", "openrouter", "local") &&
                NovaSettingsPicker.offeredProviders(setOf("openrouter")).map { NovaSettingsPicker.foldLabel(it) } ==
                listOf("Nova", "OpenRouter", "On this phone")
        )
        check(
            "vc118 picker F2: the router slot alone offers Nova (the one key backs both slots)",
            NovaSettingsPicker.offeredProviders(setOf("nova-router")) == listOf("nova-router", "local")
        )
        check(
            "vc118 picker F2: all-baked offers every section in fold order",
            // vc130 FREEZE RE-PIN (2026-11-21; fence §6b): the offered world is
            // FOUR providers — OpenAI, Anthropic and Abliteration were removed
            // (router law amendment) and are never offered, even when a stale
            // baked-slots set still names them.
            NovaSettingsPicker.offeredProviders(
                setOf("nova-router", "openrouter", "google", "openai", "anthropic", "abliteration")
            ) == listOf("nova-router", "google", "openrouter", "local")
        )
        check(
            "vc118 picker F2: no bake offers Local alone; a lone direct offers itself + Local only",
            NovaSettingsPicker.offeredProviders(emptySet()) == listOf("local") &&
                NovaSettingsPicker.offeredProviders(setOf("google")) == listOf("google", "local")
        )
        check(
            "vc118 picker F2: slot mapping — every offered provider's slot, Local has none",
            NovaSettingsPicker.slotForProvider("nova-router") == "nova-router" &&
                NovaSettingsPicker.slotForProvider("google") == "google" &&
                NovaSettingsPicker.slotForProvider("openrouter") == "openrouter" &&
                // vc130 FREEZE RE-PIN (2026-11-21; fence §6b): the removed
                // providers have no slot — slotForProvider answers null for
                // them exactly as for Local.
                NovaSettingsPicker.slotForProvider("openai") == null &&
                NovaSettingsPicker.slotForProvider("anthropic") == null &&
                NovaSettingsPicker.slotForProvider("abliteration") == null &&
                NovaSettingsPicker.slotForProvider("local") == null
        )

        // ---------- provenance labelling ----------
        val live = NovaSettingsPicker.provenanceLine(
            "openrouter",
            NovaSettingsPicker.SectionSource(live = true, fetchedAt = "2026-11-20T10:00:00Z", bundledDate = "2026-11-18")
        )
        val snap = NovaSettingsPicker.provenanceLine(
            "google",
            NovaSettingsPicker.SectionSource(live = false, fetchedAt = "", bundledDate = "2026-11-18")
        )
        val snapFail = NovaSettingsPicker.provenanceLine(
            "google",
            NovaSettingsPicker.SectionSource(live = false, fetchedAt = "", bundledDate = "2026-11-18", failure = "HTTP 503")
        )
        check("vc118 picker provenance: a live section reads Live with its stamp", live == "Live · refreshed 2026-11-20T10:00:00Z")
        check("vc118 picker provenance: a snapshot reads Bundled snapshot with its date", snap == "Bundled snapshot · 2026-11-18")
        check(
            "vc118 picker provenance: a failed refresh rides the snapshot line with its reason",
            snapFail == "Bundled snapshot · 2026-11-18 — refresh failed (HTTP 503), showing the shipped list"
        )
        check(
            "vc118 picker provenance: a snapshot is NEVER labelled live",
            !snap.startsWith("Live") && !snapFail.startsWith("Live") && !snap.contains("Live ·")
        )
        check(
            "vc118 picker provenance: the router and local lines claim no list",
            NovaSettingsPicker.provenanceLine("nova-router", NovaSettingsPicker.SectionSource(false, "", "")).contains("no list to refresh") &&
                NovaSettingsPicker.provenanceLine("local", NovaSettingsPicker.SectionSource(false, "", "")).contains("Built into Nova")
        )

        // ---------- dead sections: visible but unpickable ----------
        check(
            "vc118 picker dead: a baked-but-unusable slot is dead while its provider stays offered",
            NovaSettingsPicker.deadProviders(setOf("openrouter", "google"), setOf("openrouter")) == setOf("google") &&
                "google" in NovaSettingsPicker.offeredProviders(setOf("openrouter", "google"))
        )
        check(
            "vc118 picker dead: all-usable and local are never dead",
            NovaSettingsPicker.deadProviders(setOf("openrouter"), setOf("openrouter")).isEmpty() &&
                NovaSettingsPicker.deadProviders(emptySet(), emptySet()).isEmpty()
        )
        val gemEntries = listOf(
            entry("google", "gemini-3.8-flash", "Gemini 3.8 Flash", category = "chat_text"),
            entry("google", "gemini-2.5-flash", "Gemini 2.5 Flash", category = "chat_text")
        )
        // FINAL-FORM RE-PIN (2026-11-22, tab build freeze 138/15.5.46):
        // NovaSettingsPicker.modelRows is DELETED entire in the final
        // source (the row shaping rides sectionSlotRow / modelRow on the
        // page itself). The dead-row legs convert to RETIREMENT pins:
        // the symbol is absent, and the SPEC_NOTE reason table the rows
        // carried stands verbatim in the picker.
        check(
            "vc118 picker dead: RETIREMENT — modelRows does not exist in the final picker (its rows ride the page's own row builders)",
            !src("NovaSettingsPicker.kt").contains("fun modelRows(")
        )
        check(
            "vc118 picker: a non-chat Gemini kind refuses with its SPEC_NOTE reason (the table stands verbatim)",
            NovaSettingsPicker.SPEC_NOTE["image_generation"]?.contains("an image model") == true &&
                NovaSettingsPicker.SPEC_NOTE["video_generation"]?.contains("a video model") == true
        )

        // ---------- search behaviour ----------
        val orEntries = listOf(
            entry("openrouter", "baidu/ernie-5.5-flash-preview:free", "Baidu: ERNIE-5.5-Flash-Preview (free)", priceClass = "free"),
            entry("openrouter", "openai/gpt-6-sol", "OpenAI: GPT-6 Sol", priceClass = "paid"),
            entry("openrouter", "google/gemini-4-neon", "Google: Gemini 4 Neon", priceClass = "dynamic")
        )
        check(
            "vc118 picker search: an empty query lists the full list (no silent caps at the filter)",
            NovaSettingsPicker.visibleEntries("openrouter", orEntries, "").size == 3
        )
        check(
            "vc118 picker search: text tokens match over name + id + family",
            NovaSettingsPicker.visibleEntries("openrouter", orEntries, "gemini neon").map { it.id } == listOf("google/gemini-4-neon") &&
                NovaSettingsPicker.visibleEntries("openrouter", orEntries, "gpt").map { it.id } == listOf("openai/gpt-6-sol")
        )
        check(
            "vc118 picker search: free / paid / dynamic act as a price filter on the OpenRouter section",
            NovaSettingsPicker.visibleEntries("openrouter", orEntries, "free").map { it.id } == listOf("baidu/ernie-5.5-flash-preview:free") &&
                NovaSettingsPicker.visibleEntries("openrouter", orEntries, "paid").map { it.id } == listOf("openai/gpt-6-sol") &&
                NovaSettingsPicker.visibleEntries("openrouter", orEntries, "dynamic").map { it.id } == listOf("google/gemini-4-neon")
        )
        check(
            "vc118 picker search: the price words are inert as a price filter off OpenRouter (no row is price-filtered away)",
            NovaSettingsPicker.visibleEntries("google", gemEntries, "free").size == 2 &&
                NovaSettingsPicker.priceWanted("google", "free") == null &&
                NovaSettingsPicker.priceWanted("openrouter", "free") == "free"
        )
        check(
            "vc118 picker search: a price word plus a text token applies both",
            NovaSettingsPicker.visibleEntries("openrouter", orEntries, "free ernie").map { it.id } == listOf("baidu/ernie-5.5-flash-preview:free") &&
                NovaSettingsPicker.visibleEntries("openrouter", orEntries, "paid ernie").isEmpty()
        )

        // ---------- the Nova section's rows ----------
        // FINAL-FORM RE-PIN (2026-11-22, tab build freeze 138/15.5.46):
        // NovaSettingsPicker.novaRows is DELETED entire in the final
        // source; the Nova section's rows ride NovaBrains.routerEntries()
        // over the SECTIONS (the pick family re-pointed). On a fresh
        // store the distinct ids over the five fills stand at 10
        // (Main 4; Voice adds MiMo + GLM; Image adds Recraft + Muse
        // Image; Video adds Muse Video; Hands' fill adds Astra —
        // the Hands floor riders of 2026-11-22 07:42/07:45 EST;
        // Audio is empty).
        // (ROUTER-DELETION RE-PIN, owner 2026-11-25: over the
        // four standing sections the count was 8 — the one
        // section's seed 5; Voice added MiMo; Video added Muse
        // Video + Recraft; Audio was empty.)
        // (FINAL-SHAPE RE-PIN, owner 2026-11-27: the count
        // recounts at 8 again, with a different composition —
        // Main's seed 5; Video adds Muse Video + Recraft;
        // Image adds Muse Image, standing with the Image pick
        // again; Audio is empty. MiMo leaves with the Voice
        // pick; Astra had already left with the Hands
        // section's removal.)
        val nova = NovaBrains.routerEntries()
        check(
            // FINAL-SHAPE RE-PIN (owner, 2026-11-27): the
            // distinct count recounts at 8 — Muse Image stands
            // with the Image pick again, Astra left with the
            // Hands section's removal, MiMo leaves with the
            // Voice pick; Recraft stands via Video's and
            // Image's chains, and Main's seed carries five
            // (Ember-headed since the 2026-11-24 ruling).
            "vc118 picker: the Nova rows ride the picks — 8 distinct ids on a fresh store, ERNIE and Muse Image among them, every row named \"<Section> — <model>\" (final-form re-pin (2026-11-22) + Hands floor riders 07:42/07:45 EST: was novaRows over the picks; novaRows itself is retired, leg above; router-deletion re-pin (2026-11-25): 10 → 8 with the router; final-shape recount (2026-11-27): 8 again, Muse Image back, MiMo gone)",
            nova.size == 8 && nova.any { it.id == "meta/muse-image" } && nova.any { it.id == NovaSettingsPicker.ERNIE_ID } &&
                nova.all { it.provider == "nova-router" && it.name.contains(" — ") } &&
                !src("NovaSettingsPicker.kt").contains("fun novaRows(")
        )
        check(
            // PHONE HANDS FREEZE RE-PIN (2026-11-22, pre-freeze):
            // the tab-freeze interim expectation ("Hands —
            // Ember") predates the owner's floor riders of the
            // same morning — 07:45 EST set Hands to head
            // GPT-6.2 Astra with a fill carrying no Ember, and
            // 07:46/07:49 EST set Main's floor to head GLM 5.3
            // Flash with Ember as Main's FIRST fallback.
            // Production follows those later orders (the fills
            // in NovaBrains.pickDefaultChain carry them at
            // their pins), so Ember's row is "Main — Ember"
            // and the Hands row heads Astra. The old leg had
            // been failing by exception (its .single{} threw,
            // printing no FAIL line) since before this freeze
            // — proven at this freeze on the untouched 140
            // tip's own compiled classes, identical crash.
            // This re-pin names the shipped truth; no
            // production behaviour changes.
            // ROUTER-DELETION RE-PIN (owner, 2026-11-25): the
            // Hands row heads nothing any more — the section is
            // deleted with the router, and its Astra row goes
            // with it. Ember's row stands, and since the
            // owner's router ruling (2026-11-24 18:09 EST) Ember
            // HEADS the one section: its row is the first row.
            "vc118 picker: the Nova rows carry Ember at the one section's head — the Ember id named \"Main — Ember\", standing first (phone-hands freeze re-pin (2026-11-22): the owner's floor riders 07:45/07:46/07:49 EST supersede the tab-freeze interim \"Hands — Ember\" expectation; router-deletion re-pin (2026-11-25): the Hands/Astra arm retired with the router; Ember heads the section since his 2026-11-24 ruling)",
            nova.single { it.name == "Main — Ember" }.id == "meta/muse-ember" &&
                nova.first().id == "meta/muse-ember"
        )

        // ---------- the staleness clock ----------
        val now = 1_700_000_000_000L
        check(
            "vc118 picker refresh: first open per process always refreshes",
            NovaSettingsPicker.shouldAutoRefresh(refreshedThisProcess = false, newestFetchedAtMs = now, nowMs = now)
        )
        check(
            "vc118 picker refresh: a cache older than 24h refreshes even after a process refresh; a fresh one does not; no cache refreshes",
            NovaSettingsPicker.shouldAutoRefresh(true, now - NovaSettingsPicker.STALE_MS - 1, now) &&
                !NovaSettingsPicker.shouldAutoRefresh(true, now - 60_000L, now) &&
                NovaSettingsPicker.shouldAutoRefresh(true, 0L, now) &&
                NovaSettingsPicker.STALE_MS == 24L * 60 * 60 * 1000
        )

        // ---------- F9: chip / /model routing + the removal census (source pins) ----------
        val pickerPage = src("NovaSettingsPicker.kt")
        val settings = src("NovaSettings.kt")
        val mainAct = src("NovaMainActivity.kt")
        val chat = src("NovaChat.kt")
        val brains = src("NovaBrains.kt")
        val allSrc = agentDir.listFiles { f -> f.extension == "kt" || f.extension == "java" }
            ?.joinToString("\n") { it.readText() } ?: ""
        check(
            "vc118 picker F9: the removed files are gone (NovaModelPicker.kt, NovaSettingsKeys.kt)",
            !File(agentDir, "NovaModelPicker.kt").exists() && !File(agentDir, "NovaSettingsKeys.kt").exists()
        )
        check(
            "vc118 picker F9: no production caller of the sheet's show() remains",
            !allSrc.contains("NovaModelPicker.show")
        )
        check(
            "vc118 picker F9: the composer chip tap routes to Settings › Providers API directly (REMOVAL RE-PIN, the Cabinet build, owner order 2026-11-24: the defect-4 draft guard is removed entire — no draft door decides the tap; busy alone is answered with the mid-answer note, a draft in the field changes nothing; final-form re-pin (2026-11-22): the surface is renamed Providers API, owner 05:24 EST — was Provider & model)",
            !mainAct.contains("NovaComposerDraft.modelChipDoor(") && mainAct.contains("if (NovaChat.busy)") && mainAct.contains("show(\"setpage\", \"keys\", cause = \"composer.modelChip\")") &&
                !mainAct.contains("NovaModelPicker.show(this)")
        )
        check(
            "vc118 picker F9: /model routes the same way, with the Settings home named in its fallback (Providers API, final-form re-pin 2026-11-22)",
            chat.contains("act.show(\"setpage\", \"keys\")") && chat.contains("Settings › Providers API") &&
                !chat.contains("NovaModelPicker.show(act)")
        )
        check(
            "vc118 picker F9: Settings dispatch + title + category name the picker page Providers API (internal key stays \"keys\") (final-form re-pin (2026-11-22): renamed from Provider & model, owner 05:24 EST)",
            settings.contains("\"keys\" -> NovaSettingsPicker.pickerPage(act, inner, refresh)") &&
                settings.contains("\"keys\" -> \"Providers API\"") &&
                settings.contains("Category(\"keys\", \"Providers API\", \"Keys are built in — the sections, the models, the local brain\"")
        )
        check(
            // FINAL-FORM RE-PIN (2026-11-22, tab build freeze
            // 138/15.5.46, fixture track): the page's standing
            // form is the TWO-tab bar (OpenRouter / Local), the
            // header line, the six section cards in order, and
            // NO Roles foot call (rolesFoot stands defined once,
            // called nowhere — the page ends at Audio, owner
            // 05:22 EST). The picks hero, the nova1 hero and
            // their tabs are deleted entire.
            // (vc162 Phase 2, 2026-11-24: a seventh card —
            // Code, after Main — by the owner's router ruling.)
            // (ROUTER-DELETION RE-PIN, owner 2026-11-25: the
            // router is deleted — the page carried FOUR cards:
            // the one section, then Voice · Video · Audio.)
            // (FINAL-SHAPE RE-PIN, owner 2026-11-27: the four
            // cards are Main · Video · Image · Audio.)
            "vc118 picker: the page carries the header line and the four picks under the two-tab bar, with no Roles foot on the page (final-form re-pin (2026-11-22): two tabs only; the picks/nova1 heroes and the Roles foot are off the page; vc162 Phase 2 re-pin (2026-11-24): the owner's Code section stands after Main — his router ruling, 2026-11-24 18:27 EST; router-deletion re-pin (2026-11-25): four cards; final-shape re-pin (2026-11-27): Main · Video · Image · Audio)",
            pickerPage.contains("Keys are built in — just pick. She starts on Ember.") &&
                pickerPage.contains("TAB_OPENROUTER to \"OpenRouter\"") &&
                pickerPage.contains("TAB_LOCAL to \"Local\"") &&
                !pickerPage.contains("TAB_NOVA1") && !pickerPage.contains("TAB_SIXPICKS") && !pickerPage.contains("TAB_GEMINI") &&
                pickerPage.contains("listOf(NovaBrains.Pick.MAIN, NovaBrains.Pick.VIDEO, NovaBrains.Pick.IMAGE, NovaBrains.Pick.AUDIO)") &&
                pickerPage.split("rolesFoot(").size - 1 == 1 &&
                !pickerPage.contains("the five picks below")
        )
        check(
            // FINAL-FORM RE-PIN (2026-11-22, fixture track): the
            // final surface's writes — the armed change flow
            // rides setPickSlot / addPickSlot, Delete rides
            // removePickSlot, the Local page rides
            // NovaFallback.setPick + setPick("local", …).
            // RETIREMENT: the nova1 door + slot writer are
            // deleted entire with nova1 (no setNova1Slot call
            // stands in the picker).
            "vc118 picker: writes ride the machinery doors — setPickSlot + addPickSlot for the armed change, removePickSlot for Delete, NovaFallback.setPick for the landing (final-form re-pin (2026-11-22): the nova1 door/setNova1Slot legs convert to retirement pins — nova1 is deleted entire)",
            pickerPage.contains("NovaBrains.setPickSlot(ap, armedSlot, v)") &&
                pickerPage.contains("NovaBrains.addPickSlot(ap, v)") &&
                pickerPage.contains("NovaBrains.removePickSlot(pick, index)") &&
                pickerPage.contains("NovaFallback.setPick") &&
                !pickerPage.contains("NovaBrains.setNova1Slot(route") &&
                !pickerPage.contains("NovaBrains.setPick(NovaBrains.NOVA1_PROVIDER") &&
                !pickerPage.contains("NovaVault.storeKey") && !pickerPage.contains("beginKeyCapture")
        )
        check(
            "vc118 picker: the dead rows ride NovaVault.keyUsable and the offerability rides NovaBakedKeys (final-form re-pin (2026-11-22): the providerStateNote surface pin is dropped — the final picker no longer calls it; the note machinery stands in NovaBrains)",
            pickerPage.contains("NovaVault.keyUsable(slot)") && pickerPage.contains("NovaBakedKeys.bakedSlots()")
        )

        // ---------- the Brains seams the page reads (Track P patches, source pins) ----------
        check(
            "vc118 picker: the Gemini check persists (nova_model_catalog_gemini_check_v1.json) and loads at first catalogue read",
            brains.contains("nova_model_catalog_gemini_check_v1.json") && brains.contains("ensureGemCheckLoaded")
        )
        check(
            "vc118 picker: per-section provenance + the staleness clock's newest-stamp accessor exist in NovaBrains",
            brains.contains("fun catalogSectionSource(") && brains.contains("fun newestCatalogFetchedAtMs(") &&
                brains.contains("data class CatalogSectionSource")
        )
        check(
            "vc118 picker: the refreshCatalogs Gemini note speaks baked vocabulary (no user-key errand)",
            !brains.contains("save your Google key and Refresh") &&
                brains.contains("no built-in Google key in this build")
        )

        if (failures > 0) {
            println("VC118-PICKER: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC118-PICKER: ALL PASS")
    }
}
