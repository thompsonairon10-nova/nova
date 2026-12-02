// VcSixPickFixture — the pick machinery in its FINAL SOURCE
// FORM at the tab build freeze (138 / 15.5.46; fixture track
// re-pin, 2026-11-22). The machinery is the pick family
// re-pointed at the ONE model system's sections (owner
// orders, all 2026-11-22 EST):
//  - Pick { MAIN, VOICE, IMAGE, VIDEO, AUTOMATION, AUDIO } —
//    the five picks of record plus AUDIO (05:19: empty
//    default, "not set yet"). PHONE stays removed entire
//    (rider 1); phone-shaped rounds ride MAIN.
//    (Freeze re-pin, vc162 Phase 2, 2026-11-24: the family
//    gains CODE — the owner's ruled Code seat (his router
//    rulings, 2026-11-24 15:20–18:27 EST), standing empty
//    in AUDIO's form until he fills it in the tab. The
//    seat's own legs live in RouterSeatFixture.)
//  - pickDisplayName(AUTOMATION) = "Hands" / pickDisplayLower
//    = "hands" (05:12); the enum/store name stays AUTOMATION.
//  - Chains are owner-variable: pickChain stands at its
//    stored length; setPickChain (empty → default fill),
//    setPickSlot (in-bounds), removePickSlot (never below 1
//    row), addPickSlot (append). PICK_SLOTS is DELETED.
//  - walkChain's all-fail wrap reads "the <section> chain
//    failed on all N models"; door journals read "slot X of
//    <chain length>".
//  - Migration: NovaBrains.migrateToSections() (once, flag
//    sectionsMigrated; called from pick() and pickChain()):
//    provider "nova1-router" → the one system; sixPicks.MAIN
//    := nova1Routes PLANNING_CODE chain WHOLE (fugu head =
//    the ON model); sixPicks.AUTOMATION := nova1Routes
//    AUTOMATION chain WHOLE at full length; a stored PHONE
//    chain retires by name here if retirePhonePick hasn't
//    run (phonePickRetired flag); "nova1Routes" removed; all
//    journalled by name. NOVA1_PROVIDER stands ONLY as the
//    migration's marker.
//  - nova1 is DELETED entire: Route enum, nova1Chain /
//    nova1Slot / nova1Walk*, sendNova1*, withRoute /
//    routeHere, nova1Active, routeDisplay*, routerImageRoads,
//    NOVA1_SLOTS, the fills — none of these symbols exist.
//    The interim NOVA1-at-3 / truncateNova1Chains state is
//    gone with them. NovaImage.routeFor walks the IMAGE
//    section only. NovaChat has no nova1 dispatch branch
//    (picks branch + plain branch stand); the worker loop
//    wraps withPick only.
// RETIREMENT (recorded, never silently dropped): this
// fixture's earlier legs pinning nova1's own behaviour, the
// six-pick migration (sixPickMigratedChain /
// migrateToSixPicks), chains-of-4 (PICK_SLOTS) and the
// tabbed five-page form convert to the retirement pins in
// leg 7; the still-valid legs (fills, the walk, the landing
// contract, the image roads, the round/role tables) stand
// re-pointed in place.
// FINAL-SHAPE AMENDMENT (owner, 2026-11-27): the family
// is FOUR picks — MAIN · VIDEO · IMAGE · AUDIO; the
// deletions are only VOICE · CODE · HANDS (AUTOMATION).
// The legs below are re-pinned in place with dated
// reasons: the IMAGE fill stands again, every round/role
// door resolves to MAIN, the variable-chain legs ride
// VIDEO, the image roads walk the IMAGE pick, and the
// migration legs pin migrateToMainPicks (flag
// mainPicksMigrated) beside the standing
// migrateToSections legs. The header above is the tab
// freeze's record and stands as history.
// Run: VcSixPickFixture <tempdir> <treeRoot>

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

object VcSixPickFixture {
    private const val ERNIE = "baidu/ernie-5.5-flash-preview:free"
    private const val EMBER = "meta/muse-ember"
    private const val SOL = "openai/gpt-6-sol"
    private const val MINIMAX = "minimax/minimax-m3.1-flash"
    private const val MIMO = "xiaomi/mimo-v2.6-flash"
    private const val GLM = "z-ai/glm-5.3-flash"
    private const val ASTRA = "openai/gpt-6.2-astra"
    private const val RECRAFT = "recraft/recraft-v4.1-flash-v2:free"
    private const val MUSE_IMAGE = "meta/muse-image"
    private const val MUSE_VIDEO = "meta/muse-video"

    // Main floor riders (owner, 2026-11-22, pre-freeze): 07:46 EST GLM heads
    // the fill; 07:49 EST Ember is Main's FIRST fallback, directly behind
    // GLM; the previously settled fill follows whole, in order.
    // SUPERSEDED at the vc162 freeze (owner's router ruling, 2026-11-24
    // 18:09 EST): Main is the talk seat and Ember heads its fill; the four
    // fallbacks stand in their order behind it. Seed and fill agree now.
    private val MAIN_FILL = listOf(EMBER, GLM, MINIMAX, SOL, ERNIE)
    // Voice floor rider (owner, 2026-11-22 08:01 EST, pre-freeze): GLM heads
    // Voice; ERNIE drops to first fallback; MiniMax + MiMo follow in order.
    private val VOICE_FILL = listOf(GLM, ERNIE, MINIMAX, MIMO)
    private val VOICE_OLD_FILL = listOf(ERNIE, MINIMAX, MIMO, GLM)
    private val IMAGE_FILL = listOf(RECRAFT, MUSE_IMAGE, MINIMAX, ERNIE)
    private val VIDEO_FILL = listOf(MUSE_VIDEO, RECRAFT, MINIMAX, ERNIE)
    // Hands floor riders (owner, 2026-11-22, pre-freeze): 07:42 EST headed
    // the fill with GLM; SUPERSEDED 07:45 EST — Astra heads, GLM is first
    // fallback, the previously settled fill follows whole, in order.
    private val AUTO_FILL = listOf(ASTRA, GLM, ERNIE, MINIMAX, MIMO)

    private val PC6 = listOf("sakana/fugu-ultra", SOL, GLM, EMBER, ERNIE, MINIMAX)
    // The migrated Main chain (owner riders, 2026-11-22 07:46 + 07:49 EST):
    // GLM head, Ember first fallback, PC6 whole behind them (Fugu second
    // fallback, nothing removed) — 6 long.
    private val PC6M = listOf(GLM, EMBER) + PC6.filter { it != GLM && it != EMBER }
    private val AUTO6 = listOf("nvidia/nemotron-3.5-lightning:free", EMBER, ASTRA, SOL, ERNIE, MINIMAX)
    // The migrated Hands chain (owner riders, 2026-11-22: 07:42 GLM head,
    // superseded 07:45 by Astra head): Astra + GLM + AUTO6 minus its Astra —
    // 7 long, the owner's final chain of record.
    private val AUTO7 = listOf(ASTRA, GLM) + AUTO6.filter { it != ASTRA }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0]).apply { mkdirs() }
        val root = File(args[1])
        val storeDir = File(tmp, "store").apply { mkdirs() }
        NovaStore.init(storeDir)

        val brainsSrc = File(root, "project/src/com/nova/agent/NovaBrains.kt").readText()
        val pickerSrc = File(root, "project/src/com/nova/agent/NovaSettingsPicker.kt").readText()
        val chatSrc = File(root, "project/src/com/nova/agent/NovaChat.kt").readText()

        // ---------- Leg 1: default fills + composition ----------
        println("== sections leg 1: default fills ==")
        eq(NovaBrains.pickDefaultChain(NovaBrains.Pick.MAIN), MAIN_FILL, "MAIN default fill, exact ids in exact order")
        // FINAL-SHAPE RE-PIN (owner, 2026-11-27): the VOICE
        // fill pin stood here; VOICE is deleted as a pick and
        // IMAGE stands again — its fill of record is pinned
        // in VOICE's place. VOICE_FILL stands below as history
        // for the migrateToSections legs (leg 6), whose stored
        // Voice chains are that migration's own subject.
        eq(NovaBrains.pickDefaultChain(NovaBrains.Pick.IMAGE), IMAGE_FILL, "IMAGE default fill, exact ids in exact order (restored with the pick, 2026-11-27)")
        eq(NovaBrains.pickDefaultChain(NovaBrains.Pick.VIDEO), VIDEO_FILL, "VIDEO default fill, exact ids in exact order")
        eq(NovaBrains.pickDefaultChain(NovaBrains.Pick.AUDIO), emptyList<String>(), "AUDIO default is empty — no invented fill (owner, 2026-11-22 05:19 EST)")
        // ROUTER-DELETION RE-PIN (owner, 2026-11-25): the IMAGE,
        // AUTOMATION and CODE fills stood pinned here; those
        // sections were deleted with the router — AUTO_FILL
        // stands in this file as history only, and IMAGE_FILL
        // was still used by the migration legs (leg 6) as a
        // stored-chain fixture.
        // FINAL-SHAPE RE-PIN (owner, 2026-11-27): the family
        // is MAIN · VIDEO · IMAGE · AUDIO — the deletions are
        // only VOICE · CODE · HANDS (AUTOMATION); IMAGE stands
        // again with its fill pinned above.
        eq(
            NovaBrains.Pick.values().map { it.name }, listOf("MAIN", "VIDEO", "IMAGE", "AUDIO"),
            "composition: the family is exactly four picks — MAIN + Video + Image + Audio (final shape, owner 2026-11-27: Voice, Code and Hands/AUTOMATION removed entire; Image restored); no PHONE pick stands (rider 1)"
        )
        // FREEZE-FIX RE-PIN B (parent sign-off, 2026-11-22; gate-expectation
        // fence — see FIX-REPORT.md): this loop originally expected a fresh
        // store's MAIN to serve its fill (GLM-headed). The owner's 07:49 EST
        // opener order splits the first-open seed from Main's head: NovaStore
        // seeds sixPicks.MAIN Ember-headed, so a fresh store's MAIN serves
        // the SEED, not the fill. Production implements the order; the pin
        // missed the rider. MAIN is pinned separately, to the seed; every
        // other section serves its fill on a fresh store.
        // (vc162 Phase 2 note, 2026-11-24: the owner's router ruling headed
        // the fill with Ember too — seed and fill are the one chain now, so
        // the pin below asserts the same value under both names; the split
        // it recorded is closed, not forgotten.)
        val MAIN_SEED = listOf(EMBER, GLM, MINIMAX, SOL, ERNIE)
        eq(NovaBrains.pickChain(NovaBrains.Pick.MAIN), MAIN_SEED, "fresh store: MAIN serves the first-open SEED — Ember-headed (owner's opener order, 2026-11-22 07:49 EST; since his router ruling, 2026-11-24 18:09 EST, the fill heads Ember too — seed and fill agree)")
        for (pick in NovaBrains.Pick.values()) {
            if (pick == NovaBrains.Pick.MAIN) continue
            eq(NovaBrains.pickChain(pick), NovaBrains.pickDefaultChain(pick), "fresh store: $pick serves its fill of record (Audio: empty)")
        }
        // ROUTER-DELETION RE-PIN (owner, 2026-11-25): the
        // AUTOMATION display-name pins stood here (Hands /
        // hands, in NovaBrains and the serving face); the
        // section is deleted with the router, and the role and
        // round tables below carry the merged shape.
        eq(NovaBrains.pickForRole("synthesiser"), NovaBrains.Pick.MAIN, "role table: synthesiser → MAIN (the one section — was AUTOMATION before the router deletion, owner 2026-11-25)")
        eq(NovaBrains.pickForRole("learner"), NovaBrains.Pick.MAIN, "role table: learner → MAIN (the one section — was AUTOMATION before the router deletion, owner 2026-11-25)")
        eq(NovaBrains.pickForRole("chat"), NovaBrains.Pick.MAIN, "role table: chat → MAIN")
        eq(NovaBrains.pickForRound(true, false, false), NovaBrains.Pick.MAIN, "round table: an automation origin rides MAIN (the one section — was AUTOMATION before the router deletion, owner 2026-11-25)")
        eq(NovaBrains.pickForRound(false, true, false), NovaBrains.Pick.MAIN, "round table: a voice conversation rides MAIN (final-shape re-pin, 2026-11-27: was VOICE — the pick is deleted; her voice is ElevenLabs, the thinking behind a call rides Main)")
        eq(NovaBrains.pickForRound(false, false, true), NovaBrains.Pick.MAIN, "round table: a phone-shaped turn rides MAIN (rider 1: the Phone pick is removed entire)")
        eq(NovaBrains.pickForRound(false, false, false), NovaBrains.Pick.MAIN, "round table: every other turn rides MAIN")
        // FREEZE-FIX RE-PIN B (parent sign-off, 2026-11-22): the plan seam
        // reads the serving chain's primary (pickSlot 0) — on a fresh store
        // that is the seed's head, Ember (owner's opener order, 2026-11-22
        // 07:49 EST), not the fill's head. Production implements the order.
        eq(NovaBrains.pickPlan(NovaBrains.Pick.MAIN, true), EMBER, "plan seam: the serving primary with a key — a fresh store serves the seed, headed by Ember (owner, 2026-11-22 07:49 EST)")
        eq(NovaBrains.pickPlan(NovaBrains.Pick.MAIN, false), null, "plan seam: no key, no plan")

        // ---------- Leg 2: the walk ----------
        println("== sections leg 2: the walk ==")
        val tried = mutableListOf<String>()
        val walked = NovaBrains.walkChain(MAIN_FILL, { model ->
            tried.add(model)
            when (model) {
                MAIN_FILL[0] -> NovaBrains.BrainReply("", emptyList(), "boom-1")
                MAIN_FILL[1] -> null
                else -> NovaBrains.BrainReply(
                    "answered", emptyList(), null,
                    NovaBrains.Dispatch("chat", "plain", NovaBrains.ROUTER_PROVIDER, model, 0)
                )
            }
        }, "main")
        eq(walked.error, null, "walk: the third slot's success wins")
        eq(walked.text, "answered", "walk: the answering text stands")
        eq(walked.dispatch?.model, MAIN_FILL[2], "walk: the Dispatch names the answering model")
        eq(tried, MAIN_FILL.take(3), "walk: slots are tried in order, failure and decline walk on")
        val allFail = NovaBrains.walkChain(MAIN_FILL, { model ->
            NovaBrains.BrainReply("", emptyList(), "err-$model")
        }, "main")
        // FREEZE-FIX RE-PIN B (parent sign-off, 2026-11-22): the wrap's N is
        // the walked chain's own length; MAIN_FILL is five long since the
        // floor riders (07:46/07:49 EST) and production wraps at 5 — the pin
        // kept the four-model era's count and last-slot index.
        eq(
            allFail.error,
            "the main chain failed on all 5 models; last: err-${MAIN_FILL[4]}",
            "walk: all-fail wraps as \"the <section> chain failed on all N models\" with N = the chain's length (final form — was \"the main pick failed on all four models\")"
        )
        val longFail = NovaBrains.walkChain(PC6, { model ->
            NovaBrains.BrainReply("", emptyList(), "err-$model")
        }, "hands")
        eq(
            longFail.error,
            "the hands chain failed on all 6 models; last: err-${PC6[5]}",
            "walk: the wrap's N follows the owner-variable chain length (6), and the label is the section's display name (\"hands\")"
        )
        var stopTries = 0
        val stopped = NovaBrains.walkChain(MAIN_FILL, {
            stopTries++
            NovaBrains.BrainReply("", emptyList(), "stopped")
        }, "main")
        eq(stopped.error, "stopped", "walk: stopped returns at once")
        eq(stopTries, 1, "walk: stopped tries exactly one slot")
        ok(
            brainsSrc.contains("slot \${slotIndex + 1} of \${pickChain(pick).size}") || brainsSrc.contains("slot \${slotIdx + 1} of \${slots.size}"),
            "walk: door journals read \"slot X of <chain length>\" — the length is the chain's own, never a fixed count"
        )

        // ---------- Leg 3: the local landing contract ----------
        println("== sections leg 3: local landing ==")
        ok(
            chatSrc.contains("if (fallbackPath(ctx, userText, attachment, reply.error)) stoppedSettle = true"),
            "landing: a whole-chain failure hands the turn to fallbackPath (the local landing)"
        )
        ok(
            !chatSrc.contains("sendRouterFallbackSync") && !chatSrc.contains("routerFallbackSetting"),
            "landing: the old single-model fallback arm is deleted from NovaChat entire"
        )
        val fbSrc = File(root, "project/src/com/nova/agent/NovaFallback.kt").readText()
        ok(fbSrc.contains("fun engineAnswer("), "landing: NovaFallback.engineAnswer (the announced local answer) stands")
        ok(
            // FREEZE-FIX RE-PIN B (parent sign-off, 2026-11-22): the wrapped
            // count follows the walked chain's length — 5 for MAIN_FILL.
            allFail.error!!.startsWith("the main chain failed on all 5 models; last:"),
            "landing: the terminal error NovaChat consumes carries the walk's wrapped form"
        )
        ok(
            !chatSrc.contains("sendNova1") && !chatSrc.contains("nova1Chain") && chatSrc.contains("NovaBrains.withPick("),
            "dispatch: NovaChat has NO nova1 dispatch branch — the picks branch + plain branch stand, the worker loop wraps withPick only"
        )

        // ---------- Leg 4: the image roads ----------
        println("== sections leg 4: image roads ==")
        // FINAL-SHAPE RE-PIN (owner, 2026-11-27): the
        // router-deletion form walked the ONE section's chain;
        // that form is withdrawn — the IMAGE pick stands again
        // and NovaImage.routeFor walks it exactly as shipped
        // in vc174: a generation walks the pick's chain
        // (IMAGE_FILL) and an edit the same chain minus the
        // Recraft free road.
        eq(NovaImage.routeFor(false), IMAGE_FILL, "image: a generation walks the IMAGE pick's chain, in order (vc174 standing form, restored 2026-11-27)")
        eq(
            NovaImage.routeFor(true), IMAGE_FILL.drop(1),
            "image: an edit walks the IMAGE pick's chain skipping the Recraft free road, starting at Muse Image (vc174 standing form, restored 2026-11-27)"
        )

        // ---------- Leg 5: variable chains ----------
        println("== sections leg 5: owner-variable chains ==")
        NovaBrains.setPickSlot(NovaBrains.Pick.MAIN, 1, "acme/test-model")
        eq(NovaBrains.pickSlot(NovaBrains.Pick.MAIN, 1), "acme/test-model", "round-trip: a written slot reads back exactly (any provider's id — no slot is provider-locked)")
        NovaBrains.setPickSlot(NovaBrains.Pick.MAIN, 1, "")
        eq(NovaBrains.pickSlot(NovaBrains.Pick.MAIN, 1), MAIN_FILL[1], "round-trip: writing an empty id restores the slot's default fill")
        // FREEZE-FIX RE-PIN B (parent sign-off, 2026-11-22): on a fresh
        // store MAIN's standing chain is the seed-derived chain (the seed
        // with the slot writes above applied), not the fill — the leg's
        // intent is "an out-of-bounds write changes nothing", so it pins
        // the chain against itself across the write.
        val beforeOob = NovaBrains.pickChain(NovaBrains.Pick.MAIN)
        NovaBrains.setPickSlot(NovaBrains.Pick.MAIN, 99, "acme/nowhere")
        eq(NovaBrains.pickChain(NovaBrains.Pick.MAIN), beforeOob, "round-trip: setPickSlot out of bounds writes nothing")
        val custom = listOf("a/1", "a/2", "a/3", "a/4", "a/5")
        // ROUTER-DELETION RE-PIN (owner, 2026-11-25): the
        // variable-chain legs stood on AUTOMATION; the section
        // was deleted with the router, so the legs re-pointed
        // to VOICE.
        // FINAL-SHAPE RE-PIN (owner, 2026-11-27): VOICE is
        // deleted as a pick too, so the legs move again to a
        // standing pick — VIDEO, chosen because its non-empty
        // fill of record lets the empty-setPickChain leg pin
        // the restore-to-fill arm exactly as before.
        NovaBrains.setPickChain(NovaBrains.Pick.VIDEO, custom)
        eq(NovaBrains.pickChain(NovaBrains.Pick.VIDEO), custom, "variable: a stored chain is honoured verbatim at its own length (5)")
        eq(
            NovaSettingsPicker.pickSlots(NovaBrains.Pick.VIDEO).map { it.id }, custom,
            "variable: the surface's slot states read the stored chain at its length"
        )
        NovaBrains.addPickSlot(NovaBrains.Pick.VIDEO, "a/6")
        eq(NovaBrains.pickChain(NovaBrains.Pick.VIDEO), custom + "a/6", "variable: addPickSlot appends")
        NovaBrains.removePickSlot(NovaBrains.Pick.VIDEO, 0)
        eq(NovaBrains.pickChain(NovaBrains.Pick.VIDEO), (custom + "a/6").drop(1), "variable: removePickSlot removes the head")
        NovaBrains.setPickChain(NovaBrains.Pick.VIDEO, listOf("only/one"))
        NovaBrains.removePickSlot(NovaBrains.Pick.VIDEO, 0)
        eq(NovaBrains.pickChain(NovaBrains.Pick.VIDEO), listOf("only/one"), "variable: a chain never drops below 1 row")
        NovaBrains.setPickChain(NovaBrains.Pick.VIDEO, emptyList())
        eq(NovaBrains.pickChain(NovaBrains.Pick.VIDEO), VIDEO_FILL, "variable: an empty setPickChain restores the default fill")
        eq(NovaSettingsPicker.slotLabel(0), "Primary", "labels: slot 0 is Primary")
        eq(NovaSettingsPicker.slotLabel(4), "Fallback 4", "labels: labels run with the chain — Fallback 4 stands (no Fallback 1–3 ceiling)")
        for (p in NovaBrains.Pick.values()) {
            if (p == NovaBrains.Pick.AUDIO) {
                // AUDIO's chain starts empty — there is no
                // slot 0 to write; the append arm is its door.
                NovaBrains.addPickSlot(p, NovaBrains.geminiDoorValue("gemini-x"))
                eq(NovaBrains.pickChain(p), listOf("gemini:gemini-x"), "doors: the ${p.name} section accepts a Gemini-door model by append (provider-agnostic)")
                NovaBrains.setPickChain(p, emptyList())
            } else {
                NovaBrains.setPickSlot(p, 0, NovaBrains.geminiDoorValue("gemini-x"))
                eq(NovaBrains.pickChain(p)[0], "gemini:gemini-x", "doors: the ${p.name} section accepts a Gemini-door model in its slot (provider-agnostic)")
                NovaBrains.setPickSlot(p, 0, "")
            }
        }
        // Reset the store for the migration leg.
        val rst0 = NovaStore.settings()
        rst0.remove("sixPicks")
        NovaStore.saveNow()

        // ---------- Leg 6: migrateToSections ----------
        println("== sections leg 6: the one-system migration ==")
        val st = NovaStore.settings()
        st.put("provider", NovaBrains.NOVA1_PROVIDER)
        st.put(
            "nova1Routes", org.json.JSONObject()
                .put("PLANNING_CODE", org.json.JSONArray(PC6))
                .put("AUTOMATION", org.json.JSONArray(AUTO6))
        )
        st.put(
            "sixPicks", org.json.JSONObject()
                .put("PHONE", org.json.JSONArray(listOf(SOL, EMBER)))
                .put("VOICE", org.json.JSONArray(VOICE_FILL))
        )
        st.remove("sectionsMigrated")
        st.remove("phonePickRetired")
        // (Router-deletion leg fix, 2026-11-25: the earlier
        // legs' reads already ran the final-shape migration
        // on the fresh store and set its flag; this leg's
        // store must clear it too, or the migration cannot
        // fire on the carried chains below. Flag renamed
        // mainPicksMigrated at the final-shape re-pin,
        // 2026-11-27.)
        st.remove("mainPicksMigrated")
        NovaStore.saveNow()
        NovaBrains.migrateToSections()
        // ROUTER-DELETION RE-PIN (owner, 2026-11-25): the
        // Hands carry still lands in the store inside
        // migrateToSections (the migration of record stands),
        // so it is pinned at the raw store here; the first
        // read door below then runs the final-shape migration
        // (migrateToMainPicks, re-pinned 2026-11-27), which
        // removes the carried chain by name.
        eq(
            st.optJSONObject("sixPicks")?.optJSONArray("AUTOMATION")?.let { a -> (0 until a.length()).map { a.getString(it) } },
            AUTO7,
            "migration: Hands := Astra head + GLM first fallback (owner riders, 2026-11-22 07:42/07:45 EST) + nova1's Automation chain WHOLE behind them — all 7, at the raw store"
        )
        eq(NovaBrains.pickChain(NovaBrains.Pick.MAIN), PC6M, "migration: sixPicks.MAIN := GLM head + Ember first fallback (owner riders, 2026-11-22 07:46/07:49 EST) + nova1's Planning & Code chain WHOLE behind them — all 6, GLM head = the ON model, Fugu second fallback")
        ok(
            !(st.optJSONObject("sixPicks")?.has("AUTOMATION") ?: false),
            "migration: the first read door runs migrateToMainPicks — the carried Hands chain is removed from the store by name, never carried into a standing pick (owner, 2026-11-25; final-shape re-pin 2026-11-27)"
        )
        ok(st.optBoolean("mainPicksMigrated", false), "migration: the mainPicksMigrated flag is set — the final-shape migration runs once (re-pinned 2026-11-27: was oneModelMigrated)")
        eq(st.optString("provider"), NovaBrains.ROUTER_PROVIDER, "migration: provider \"nova1-router\" becomes the one system (the router provider)")
        eq(NovaBrains.activeSystem(), "openrouter", "migration: the migrated store reads as the one system on the OpenRouter page")
        ok(!st.has("nova1Routes"), "migration: the \"nova1Routes\" store is removed")
        ok(
            !(st.optJSONObject("sixPicks")?.has("PHONE") ?: true),
            "migration: a stored PHONE chain retires by name inside migrateToSections (rider 1's retirement had not run)"
        )
        ok(st.optBoolean("phonePickRetired", false), "migration: the phonePickRetired flag is set by the retirement")
        ok(st.optBoolean("sectionsMigrated", false), "migration: the sectionsMigrated flag is set — the migration runs once")
        // FINAL-SHAPE RE-PIN (2026-11-27): the Voice-keeps-its-
        // chain leg stood here as a pickChain(VOICE) read; the
        // pick is deleted and migrateToMainPicks (already run
        // by the read doors above) retires every stored Voice
        // chain by name — pinned at the raw store.
        ok(
            !(st.optJSONObject("sixPicks")?.has("VOICE") ?: true),
            "migration: the stored Voice chain is retired by name in migrateToMainPicks — VOICE is deleted as a pick (final shape, owner 2026-11-27)"
        )
        ok(
            brainsSrc.contains("the Main section is nova1's Planning & Code chain whole") &&
                brainsSrc.contains("the Hands section is headed by GPT-6 Astra") &&
                brainsSrc.contains("nova1's Automation chain whole behind them") &&
                brainsSrc.contains("nova1 is removed entire"),
            "migration: every carry is journalled BY NAME (the Main carry, the Astra-headed Hands carry — riders 2026-11-22 07:42/07:45 EST, the nova1 removal)"
        )
        val snap = st.optJSONObject("sixPicks").toString() + "|" + st.optString("provider")
        NovaBrains.migrateToSections()
        eq(
            st.optJSONObject("sixPicks").toString() + "|" + st.optString("provider"), snap,
            "migration: a second migrateToSections() call changes nothing (once only)"
        )
        ok(
            brainsSrc.contains("fun migrateToSections()") && brainsSrc.split("migrateToSections()").size - 1 >= 3,
            "migration: migrateToSections stands in NovaBrains and is called from pick() and pickChain() (the read doors)"
        )
        // Voice floor re-head (owner rider, 2026-11-22 08:01 EST): a stored
        // Voice chain equal to the OLD default fill is re-headed to the new
        // floor at migration; the carries above stand unchanged.
        st.optJSONObject("sixPicks").put("VOICE", org.json.JSONArray(VOICE_OLD_FILL))
        st.remove("sectionsMigrated")
        NovaStore.saveNow()
        NovaBrains.migrateToSections()
        // FINAL-SHAPE RE-PIN (2026-11-27): migrateToSections'
        // standing Voice re-head still runs at the raw store
        // (its written chain is migrateToMainPicks' to retire
        // on a store that has not run it); the pickChain(VOICE)
        // read is gone with the pick, so the re-head is pinned
        // at the raw store.
        eq(
            st.optJSONObject("sixPicks")?.optJSONArray("VOICE")?.let { a -> (0 until a.length()).map { a.getString(it) } },
            VOICE_FILL,
            "migration: a stored Voice chain equal to the old fill is re-headed at the raw store — GLM heads the written chain (owner rider, 2026-11-22 08:01 EST; raw-store pin, 2026-11-27)"
        )
        eq(NovaBrains.pickChain(NovaBrains.Pick.MAIN), PC6M, "migration: the Voice re-head leaves the Main carry standing")
        ok(
            !(st.optJSONObject("sixPicks")?.has("AUTOMATION") ?: false),
            "migration: the Voice re-head leaves the Hands chain removed — migrateToMainPicks already ran and never fires twice (owner, 2026-11-25; final-shape re-pin 2026-11-27)"
        )

        // ---------- Leg 7: RETIREMENT — nova1 + the interim forms ----------
        println("== sections leg 7: retirement pins ==")
        for (sym in listOf(
            "enum class Route", "fun nova1Chain", "fun nova1Slot", "sendNova1", "withRoute", "routeHere",
            "nova1Active", "NOVA1_SLOTS", "fun truncateNova1Chains", "PICK_SLOTS",
            "fun sixPickMigratedChain", "fun migrateToSixPicks", "fun nova1MigratedChain", "fun retirePhonePick"
        )) {
            ok(!brainsSrc.contains(sym), "retirement: \"$sym\" does not exist in NovaBrains (nova1 + the interim forms deleted entire)")
        }
        ok(
            !pickerSrc.contains("TAB_NOVA1") && !pickerSrc.contains("fun nova1Page(") && !pickerSrc.contains("setNova1Slot(route"),
            "retirement: no nova1 tab, page or slot writer stands in the picker"
        )
        eq(NovaBrains.NOVA1_PROVIDER, "nova1-router", "retirement: NOVA1_PROVIDER stands ONLY as the migration's marker")
        eq(
            NovaBrains.routerEntries().size, 9,
            "router rows: routerEntries() rides the picks now — the distinct ids over the standing chains + fills, in Pick order (Main's carried 6; Video adds Muse Video + Recraft; Image adds Muse Image — 9 distinct; recount at the final-shape re-pin, 2026-11-27: the router deletion's 9 carried Voice's MiMo instead of Muse Image)"
        )
        ok(
            NovaBrains.routerEntries().all { it.provider == "nova-router" && it.name.contains(" — ") },
            "router rows: every router entry names its section — \"<Section> — <model>\""
        )
        ok(
            NovaBrains.routerEntries().first().name.startsWith("Main — "),
            "router rows: the first entry is Main's head (the ON model after migration)"
        )

        println("VCSIXPICK: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
        println("VCSIXPICK: ALL PASS")
    }
}
