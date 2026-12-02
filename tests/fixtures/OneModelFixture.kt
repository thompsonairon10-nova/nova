// OneModelFixture — the router deletion's shape bar, in the
// router's FINAL SHAPE (owner order, 2026-11-25: "Delete
// router — just have 1 model for everything except for
// video and voice and audio"; final shape, owner
// 2026-11-27: the family is FOUR picks — MAIN · VIDEO ·
// IMAGE · AUDIO; the deletions are only VOICE · CODE ·
// HANDS (AUTOMATION)). The legs pin the shape the final
// order makes:
//
//  OM1 the family: the Pick family is exactly the four
//      standing picks — MAIN, VIDEO, IMAGE, AUDIO. No
//      VOICE, no CODE, no AUTOMATION. (Re-pinned
//      2026-11-27: was MAIN/VOICE/VIDEO/AUDIO under the
//      router deletion — VOICE is deleted as a pick and
//      IMAGE stands again as its own pick.)
//  OM2 Main for every job kind outside Video, Image and
//      Audio: a scheduled / automation-origin round, a
//      plain talk round, a phone-shaped round and a voice
//      conversation all resolve to MAIN; every role door
//      (voice, learner — the driving hands; synthesiser —
//      a background pass) resolves to MAIN. The standing
//      picks keep their own chains: Main's Ember-headed
//      chain of record, the Image pick's shipped four,
//      Video's chain unchanged, Audio unset.
//  OM3 the final-shape migration on a live store
//      (NovaBrains.migrateToMainPicks, flag
//      mainPicksMigrated): stored CODE, AUTOMATION and
//      VOICE chains are removed by name (journalled in
//      the source's words), never carried into a standing
//      pick; MAIN's, VIDEO's, IMAGE's and AUDIO's stored
//      chains stand untouched; the migration runs once.
//      (Re-pinned 2026-11-27: was migrateToOneModel /
//      oneModelMigrated, which removed the IMAGE chain
//      and left VOICE standing — both superseded.)
//  OM4 the tab: the provider page's card list is the four
//      picks in order MAIN · VIDEO · IMAGE · AUDIO; Main's
//      card title is "Main — everything but video, image
//      and audio", the other cards use their display
//      names, and the four sectionSub lines are the
//      owner's own words for each pick.
//  OM5 no classifier path remains reachable: the
//      classifier file does not exist in the tree; no
//      pickForRoute / routeStepLine stands in NovaBrains
//      or NovaChat; the turn context carries no route
//      fields; no "Route:" record is written at the seam.
//      Negative pin: no "fun migrateToOneModel" and no
//      oneModelMigrated flag stand in NovaBrains.
//  OM6 records name the picks: the chat seam takes the
//      turn's pick from pickForRound alone, and the roles
//      text's router branch names Main for everything but
//      video, image and audio, with the Video, Image and
//      Audio lines standing with their own chains.
//
// Run: OneModelFixture <tempdir> <treeRoot>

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

object OneModelFixture {
    private const val EMBER = "meta/muse-ember"
    private const val GLM = "z-ai/glm-5.3-flash"
    private const val MINIMAX = "minimax/minimax-m3.1-flash"
    private const val SOL = "openai/gpt-6-sol"
    private const val ERNIE = "baidu/ernie-5.5-flash-preview:free"
    private const val RECRAFT = "recraft/recraft-v4.1-flash-v2:free"
    private const val MUSE_IMAGE = "meta/muse-image"
    private const val MUSE_VIDEO = "meta/muse-video"

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0]).apply { mkdirs() }
        val root = File(args[1])
        val storeDir = File(tmp, "store").apply { mkdirs() }
        NovaStore.init(storeDir)

        val brainsSrc = File(root, "project/src/com/nova/agent/NovaBrains.kt").readText()
        val chatSrc = File(root, "project/src/com/nova/agent/NovaChat.kt").readText()
        val pickerSrc = File(root, "project/src/com/nova/agent/NovaSettingsPicker.kt").readText()
        val ctxSrc = File(root, "project/src/com/nova/agent/NovaTurnContext.kt").readText()

        // ---------- OM1: the family ----------
        println("== one-model OM1: the family ==")
        eq(
            NovaBrains.Pick.values().map { it.name }, listOf("MAIN", "VIDEO", "IMAGE", "AUDIO"),
            "OM1 the family is exactly four picks — MAIN, VIDEO, IMAGE, AUDIO (final shape, owner 2026-11-27; no VOICE, no CODE, no AUTOMATION)"
        )

        // ---------- OM2: Main for every job kind outside Video, Image and Audio ----------
        println("== one-model OM2: every job kind outside Video, Image and Audio calls Main ==")
        eq(NovaBrains.pickForRound(true, false, false), NovaBrains.Pick.MAIN, "OM2 a scheduled / automation-origin job (a background job) rides MAIN")
        eq(NovaBrains.pickForRound(false, false, false), NovaBrains.Pick.MAIN, "OM2 a plain talk turn rides MAIN")
        eq(NovaBrains.pickForRound(false, false, true), NovaBrains.Pick.MAIN, "OM2 a phone-shaped turn rides MAIN")
        eq(NovaBrains.pickForRound(false, true, false), NovaBrains.Pick.MAIN, "OM2 a voice conversation rides MAIN (re-pinned 2026-11-27: was VOICE under the router deletion — VOICE is deleted as a pick; her voice is ElevenLabs, the thinking behind a call is brain work on Main)")
        eq(NovaBrains.pickForRole("learner"), NovaBrains.Pick.MAIN, "OM2 the driving hands' role (learner) resolves to MAIN")
        eq(NovaBrains.pickForRole("synthesiser"), NovaBrains.Pick.MAIN, "OM2 a background role (synthesiser) resolves to MAIN")
        eq(NovaBrains.pickForRole("voice"), NovaBrains.Pick.MAIN, "OM2 the voice role resolves to MAIN (re-pinned 2026-11-27: was VOICE, deleted as a pick)")
        eq(
            NovaBrains.pickChain(NovaBrains.Pick.MAIN), listOf(EMBER, GLM, MINIMAX, SOL, ERNIE),
            "OM2 the chain every Main job walks is Main's chain of record — Ember-headed, standing whole"
        )
        eq(
            NovaBrains.pickDefaultChain(NovaBrains.Pick.IMAGE), listOf(RECRAFT, MUSE_IMAGE, MINIMAX, ERNIE),
            "OM2 the Image pick's chain stands as shipped — Recraft, Muse Image, MiniMax, ERNIE (restored with the pick, 2026-11-27)"
        )
        eq(
            NovaBrains.pickDefaultChain(NovaBrains.Pick.VIDEO), listOf(MUSE_VIDEO, RECRAFT, MINIMAX, ERNIE),
            "OM2 the Video pick's chain is unchanged from the set"
        )
        eq(
            NovaBrains.pickDefaultChain(NovaBrains.Pick.AUDIO), emptyList<String>(),
            "OM2 the Audio pick stands unset, as it stood — no fill is invented for it"
        )

        // ---------- OM3: the final-shape migration on a live store ----------
        println("== one-model OM3: migrateToMainPicks ==")
        val st = NovaStore.settings()
        val customMain = listOf("acme/main-head", "acme/main-second")
        val imageChain = listOf(RECRAFT, MUSE_IMAGE)
        val audioChain = listOf("acme/audio-only")
        st.put(
            "sixPicks", org.json.JSONObject()
                .put("MAIN", org.json.JSONArray(customMain))
                .put("CODE", org.json.JSONArray(listOf("acme/code-only")))
                .put("AUTOMATION", org.json.JSONArray(listOf("openai/gpt-6.2-astra", GLM)))
                .put("VOICE", org.json.JSONArray(listOf(GLM, ERNIE)))
                .put("IMAGE", org.json.JSONArray(imageChain))
                .put("AUDIO", org.json.JSONArray(audioChain))
        )
        st.remove("mainPicksMigrated")
        NovaStore.saveNow()
        // The first read door runs the migration.
        eq(NovaBrains.pickChain(NovaBrains.Pick.MAIN), customMain, "OM3 Main keeps exactly its stored chain — nothing is carried into it")
        val six = st.optJSONObject("sixPicks")
        ok(six != null && !six.has("CODE"), "OM3 the stored CODE chain is removed from the store")
        ok(six != null && !six.has("AUTOMATION"), "OM3 the stored AUTOMATION (Hands) chain is removed from the store")
        ok(six != null && !six.has("VOICE"), "OM3 the stored VOICE chain is removed from the store (re-pinned 2026-11-27: was standing under the router deletion)")
        ok(six != null && six.has("MAIN") && six.has("IMAGE") && six.has("AUDIO"), "OM3 the standing picks' stored chains stay in the store")
        eq(NovaBrains.pickChain(NovaBrains.Pick.IMAGE), imageChain, "OM3 a stored IMAGE chain stands untouched (re-pinned 2026-11-27: migrateToOneModel removed it; migrateToMainPicks never touches a standing pick)")
        eq(NovaBrains.pickChain(NovaBrains.Pick.AUDIO), audioChain, "OM3 a stored AUDIO chain stands untouched")
        ok(st.optBoolean("mainPicksMigrated", false), "OM3 the mainPicksMigrated flag is set — the migration runs once (re-pinned 2026-11-27: was oneModelMigrated)")
        ok(
            brainsSrc.contains("is retired with it, not carried into any standing pick"),
            "OM3 every removal is journalled BY NAME, with the chain it held, in the migration's own words (source pin)"
        )
        ok(
            brainsSrc.contains("fun migrateToMainPicks()") && !brainsSrc.contains("fun migrateToOneModel") && !brainsSrc.contains("oneModelMigrated"),
            "OM3 migrateToMainPicks stands in NovaBrains; migrateToOneModel / oneModelMigrated no longer exist (negative pin, 2026-11-27)"
        )
        // Once only: a stray chain written after the migration
        // is not re-removed (the migration never fires twice);
        // it is inert — no pick reads it.
        six?.put("CODE", org.json.JSONArray(listOf("acme/stray")))
        NovaStore.saveNow()
        NovaBrains.pickChain(NovaBrains.Pick.MAIN)
        ok(
            st.optJSONObject("sixPicks")?.has("CODE") == true,
            "OM3 the migration never fires twice — a later stray key is left standing, inert"
        )

        // ---------- OM4: the tab ----------
        println("== one-model OM4: the tab ==")
        ok(
            pickerSrc.contains("listOf(NovaBrains.Pick.MAIN, NovaBrains.Pick.VIDEO, NovaBrains.Pick.IMAGE, NovaBrains.Pick.AUDIO)"),
            "OM4 the page renders exactly the four pick cards — Main · Video · Image · Audio (re-pinned 2026-11-27: was MAIN · VOICE · VIDEO · AUDIO)"
        )
        eq(NovaSettingsPicker.sectionTitle(NovaBrains.Pick.MAIN), "Main — everything but video, image and audio", "OM4 Main's card title names its scope in the owner's words (re-pinned 2026-11-27: was \"One model for everything\")")
        eq(NovaSettingsPicker.sectionTitle(NovaBrains.Pick.VIDEO), "Video", "OM4 the other picks' cards use their display names as titles")
        eq(NovaSettingsPicker.sectionSub(NovaBrains.Pick.MAIN), "Chat, coding and debugging, driving this phone — taps, typing, toggles — her background jobs, research and scheduled work", "OM4 Main's job line (final shape, owner 2026-11-27)")
        eq(NovaSettingsPicker.sectionSub(NovaBrains.Pick.VIDEO), "Video making — picture and sound together, the standing road for the video pipeline", "OM4 Video's job line (final shape, owner 2026-11-27)")
        eq(NovaSettingsPicker.sectionSub(NovaBrains.Pick.IMAGE), "Picture making and edits", "OM4 Image's job line — vc174's standing line, restored with the pick (2026-11-27)")
        eq(NovaSettingsPicker.sectionSub(NovaBrains.Pick.AUDIO), "Sound for your videos — narration, music and sound", "OM4 Audio's job line (final shape, owner 2026-11-27)")

        // ---------- OM5: no classifier path remains ----------
        println("== one-model OM5: no classifier path remains ==")
        ok(
            !File(root, "project/src/com/nova/agent/NovaRouteClassifier.kt").exists(),
            "OM5 the classifier file does not exist in the tree"
        )
        ok(
            !brainsSrc.contains("NovaRouteClassifier") && !brainsSrc.contains("fun pickForRoute") && !brainsSrc.contains("fun routeStepLine"),
            "OM5 NovaBrains carries no classifier reference and no seat-choice / route-line seam"
        )
        ok(
            !chatSrc.contains("pickForRoute") && !chatSrc.contains("routeStepLine") && !chatSrc.contains("NovaRouteClassifier"),
            "OM5 the chat seam calls no route choice — the turn's pick comes from pickForRound alone"
        )
        ok(
            !ctxSrc.contains("routeRecorded") && !ctxSrc.contains("routeReason") && !ctxSrc.contains("var route:"),
            "OM5 the turn context latches no route — no route fields stand to be recorded"
        )

        // ---------- OM6: records name the picks ----------
        println("== one-model OM6: records ==")
        ok(
            chatSrc.contains("ctx.currentPick = pick"),
            "OM6 the seam records the turn's pick — Main for every job outside Video, Image and Audio — and nothing records a route"
        )
        ok(
            brainsSrc.contains("The one model system is picked — Main does everything but video, image and audio") &&
                brainsSrc.contains("Main (everything but video, image and audio — chat, coding and debugging, driving this phone, her background jobs, research and scheduled work):") &&
                brainsSrc.contains("Video (picture and sound together — the standing slot for the video pipeline):") &&
                brainsSrc.contains("Image (picture generation and edits):") &&
                brainsSrc.contains("Audio (sound for your videos — narration, music and sound):"),
            "OM6 the roles text's router branch names Main for everything but video, image and audio, plus the Video, Image and Audio picks standing with their own chains (re-pinned 2026-11-27 to the final-shape lines)"
        )

        println("ONEMODEL: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
        println("ONEMODEL: ALL PASS")
    }
}
