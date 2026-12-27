// VcTabFixture — the tab build's own fixture, FINAL SOURCE FORM
// (tab build freeze 138 / 15.5.46; fixture track re-pin,
// 2026-11-22). Every leg below is pinned against the freeze's
// final source (owner orders, all 2026-11-22 EST):
//  - ONE model system in Settings › Providers API (surface
//    renamed from "Provider & model", 05:24). TWO tabs:
//    OpenRouter / Local; the running system's tab is marked
//    " · ON", exactly one.
//  - The OpenRouter page: SIX section cards in order Main ·
//    Hands · Voice · Image · Video · Audio, then the page
//    ENDS (05:22 — no standing model list; the Roles foot is
//    off the page). Each section is a chain of owner-variable
//    length; rows carry slot label, model name, price+context
//    line, full capability marks, Edit + Delete beside the
//    model (05:07); "+ Add a fallback" at the card foot; the
//    local brain announced as the landing under every section.
//  - Change flow (05:14): tap a chain model or its Edit (or
//    + Add) → the slot arms and the SEARCH BAR comes out
//    (banner "Changing: …", focused search) → type, the
//    grouped list filters live → tap a model → it takes the
//    slot. A typed real id can be used as-is while armed
//    (gemini: prefix rides the Gemini door). The list exists
//    only while armed; the ON model is Main's primary,
//    marked " · ON" on its list row while armed and on its
//    section row.
//  - Sections machinery = the pick family re-pointed:
//    Pick { MAIN, VOICE, IMAGE, VIDEO, AUTOMATION, AUDIO };
//    pickDisplayName(AUTOMATION) = "Hands", pickDisplayLower
//    = "hands" (05:12). sectionSub(MAIN) = "Chat & code"
//    (05:20). AUDIO (05:19): pickDefaultChain(AUDIO) =
//    emptyList — "not set yet", no invented fill; the model
//    list gains an Audio group (modelSection) in the order
//    Chat & code / Image / Video / Audio; capabilityMarks
//    gains "Makes audio".
//    (Freeze re-pin, vc162 Phase 2, 2026-11-24: the family
//    gains CODE after MAIN and Main's job line reads "Chat
//    and everyday work" — the owner's router rulings; the
//    catalogue grouping "Chat & code" stands, it is the
//    model list's group name, not a section's job line.)
//  - Size card IN CHAT (04:55; chat half at this freeze on
//    the 05:26 fidelity word): NovaMainActivity.sizeCardModel
//    + buildSizeCard at the live position; data half in
//    NovaBrains (MODEL_SIZES / modelHasSizes / modelSize /
//    setModelSize / modelSizeOwed / sizeEffortCarried;
//    reasoning.effort on both OpenAI-shape senders gated on
//    ROUTER_URL).
// RETIREMENT (recorded, never silently dropped): the interim
// forms this fixture pinned — three tabs (TAB_NOVA1), the
// Gemini/picks tabs, sixPicksPage, nova1 at 3 (NOVA1_SLOTS /
// truncateNova1Chains), PICK_SLOTS chains-of-4, the merged
// chooser (chooserRows / visibleChooserRows) — are deleted
// entire in the final source; their legs convert to the
// retirement pins in leg 7 below.
// Run: VcTabFixture <tempdir> <treeRoot>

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
    priceClass: String? = null, prompt: Double? = null, completion: Double? = null,
    category: String = "", inputs: List<String> = emptyList(), outputs: List<String> = emptyList(),
    vision: Boolean? = null, tools: Boolean? = null, reasoning: Boolean? = null
): NovaBrains.ModelEntry = NovaBrains.ModelEntry(
    provider = provider, id = id, name = name, ctx = 128000,
    priceClass = priceClass, promptPrice = prompt, completionPrice = completion,
    family = id.substringBefore('/'), category = category, status = "",
    vision = vision, deprecated = false, fromKey = false,
    inputs = inputs, outputs = outputs, tools = tools, reasoning = reasoning
)

object VcTabFixture {
    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0]); tmp.mkdirs()
        val tree = File(args[1])
        NovaStore.init(tmp)

        val pickerSrc = File(tree, "project/src/com/nova/agent/NovaSettingsPicker.kt").readText()
        val brainsSrc = File(tree, "project/src/com/nova/agent/NovaBrains.kt").readText()
        val mainSrc = File(tree, "project/src/com/nova/agent/NovaMainActivity.kt").readText()
        val settingsSrc = File(tree, "project/src/com/nova/agent/NovaSettings.kt").readText()
        val ppStart = pickerSrc.indexOf("private fun providerPage(")
        val ppBody = if (ppStart >= 0) pickerSrc.substring(ppStart) else ""

        // ---------- Leg 1: two tabs, Providers API ----------
        println("== tab leg 1: two tabs only, the running tab marked ON ==")
        val pageStart = pickerSrc.indexOf("fun pickerPage(")
        val tabIdx = pickerSrc.indexOf("inner.addView(tabScroll)", pageStart)
        val headerIdx = pickerSrc.indexOf("// ---------- header ----------", pageStart)
        ok(pageStart >= 0 && tabIdx > pageStart && headerIdx > tabIdx, "tabs: the tab bar stands inside pickerPage before the header")
        // vc212: the Local tab left with the local brain — the bar
        // carries OpenRouter / Google / OpenCode now; the localPage
        // and the TAB_LOCAL routing are CUT (their removal note
        // stands at the seam).
        ok(
            !pickerSrc.contains("TAB_LOCAL to \"Local\"") &&
                pickerSrc.contains("TAB_OPENROUTER to \"OpenRouter\""),
            "tabs: the bar carries no Local tab (vc212)"
        )
        ok(
            pickerSrc.contains("if (pageTab !in listOf(TAB_OPENROUTER, TAB_GOOGLE))") &&
                !pickerSrc.contains("TAB_LOCAL -> localPage(") &&
                !pickerSrc.contains("TAB_OPENCODE") &&
                pickerSrc.contains("vc212: the Local tab's page (localPage) is removed"),
            "tabs: pageTab clamps to the two standing tabs and no Local or OpenCode page routes"
        )
        ok(
            pickerSrc.contains("\" · ON\"") && !pickerSrc.contains("· running"),
            "tabs: the running tab's chip carries the ON mark \" · ON\" and no \" · running\" stands"
        )
        val chipStart = pickerSrc.indexOf("chip.setOnClickListener")
        val chipBlock = if (chipStart >= 0) pickerSrc.substring(chipStart, pickerSrc.indexOf("}", chipStart) + 1) else ""
        ok(
            chipBlock.contains("pageTab = key") && chipBlock.contains("armedPick = null") &&
                !chipBlock.contains("setPick") && !chipBlock.contains("setPickSlot") && !chipBlock.contains("activateSystem"),
            "tabs: tapping a tab only opens its page (and disarms any change) — it writes no pick"
        )
        eq(NovaSettingsPicker.tabForSystem("openrouter"), NovaSettingsPicker.TAB_OPENROUTER, "tabs: the one system opens on the OpenRouter tab")
        eq(NovaSettingsPicker.tabForSystem("local"), NovaSettingsPicker.TAB_OPENROUTER, "tabs: a carried local system normalises to the cloud pick (vc212)")
        eq(NovaSettingsPicker.tabForSystem("gemini"), NovaSettingsPicker.TAB_GOOGLE, "tabs: a Gemini-door pick opens on the Google tab (the vc212 three-tab form)")
        eq(NovaSettingsPicker.tabForSystem("nova1-router"), NovaSettingsPicker.TAB_OPENROUTER, "tabs: a carried nova1 provider id opens on the OpenRouter tab — nova1 has no tab (deleted entire)")
        ok(
            settingsSrc.contains("Category(\"keys\", \"Providers API\"") && settingsSrc.contains("\"keys\" -> \"Providers API\""),
            "surface: Settings category + the \"keys\" page title read \"Providers API\" (owner rename, 2026-11-22 05:24 EST — was \"Provider & model\")"
        )

        // ---------- Leg 2: four sections in order ----------
        println("== tab leg 2: four section cards in order, then the page ends ==")
        // (Freeze re-pin, vc162 Phase 2, 2026-11-24: the page
        // gains the owner's Code section after Main, and
        // Main's job line gives up its code claim — his
        // router rulings, 2026-11-24 18:09 + 18:27 EST.)
        // (ROUTER-DELETION RE-PIN, owner 2026-11-25: the page
        // collapsed to four cards — the ONE section first,
        // then Voice · Video · Audio standing.)
        // (FINAL-SHAPE RE-PIN, owner 2026-11-27: the four
        // cards are Main · Video · Image · Audio — VOICE is
        // deleted as a pick, IMAGE stands again with vc174's
        // standing job line, Main's card is titled "Main —
        // everything but video, image and audio" and its job
        // line no longer claims picture making, which stands
        // on the Image card.)
        ok(
            ppBody.contains("listOf(NovaBrains.Pick.MAIN, NovaBrains.Pick.VIDEO, NovaBrains.Pick.IMAGE, NovaBrains.Pick.AUDIO)"),
            "sections: providerPage renders the four picks in order — Main · Video · Image · Audio (final shape, owner 2026-11-27)"
        )
        eq(
            NovaBrains.Pick.values().map { it.name }, listOf("MAIN", "VIDEO", "IMAGE", "AUDIO"),
            "sections: the Pick family is exactly the four picks — MAIN, VIDEO, IMAGE, AUDIO; no PHONE pick stands"
        )
        eq(
            NovaBrains.Pick.values().map { NovaBrains.pickDisplayName(it) }, listOf("Main", "Video", "Image", "Audio"),
            "sections: display names of the standing picks"
        )
        eq(NovaSettingsPicker.sectionTitle(NovaBrains.Pick.MAIN), "Main — everything but video, image and audio", "sections: Main's card title names its scope in the owner's words (final shape, owner 2026-11-27; was \"One model for everything\", 2026-11-25)")
        eq(NovaSettingsPicker.sectionTitle(NovaBrains.Pick.VIDEO), "Video", "sections: the standing picks keep their display names as card titles")
        eq(NovaSettingsPicker.sectionSub(NovaBrains.Pick.MAIN), "Chat, coding and debugging, driving this phone — taps, typing, toggles — her background jobs, research and scheduled work", "sections: Main's job line — everything but video, image and audio, in the owner's own list (final shape, owner 2026-11-27)")
        ok(NovaSettingsPicker.sectionSub(NovaBrains.Pick.MAIN).contains("driving this phone"), "sections: Main's job line names the driving job (the Hands job, merged)")
        eq(NovaSettingsPicker.sectionSub(NovaBrains.Pick.VIDEO), "Video making — picture and sound together, the standing road for the video pipeline", "sections: Video's job line (final shape, owner 2026-11-27)")
        eq(NovaSettingsPicker.sectionSub(NovaBrains.Pick.IMAGE), "Picture making and edits", "sections: Image's job line — vc174's standing line, restored with the pick (2026-11-27)")
        eq(NovaSettingsPicker.sectionSub(NovaBrains.Pick.AUDIO), "Sound for your videos — narration, music and sound", "sections: Audio's job line (final shape, owner 2026-11-27; was \"Speech and sound making\", 2026-11-22)")
        ok(
            ppBody.contains("\"+ Add a fallback\"") && ppBody.contains("Then the local brain on this phone"),
            "sections: every card foot carries \"+ Add a fallback\" and announces the local brain as the landing under the section"
        )
        ok(
            ppBody.indexOf("val listBox = LinearLayout(act)") > ppBody.indexOf("if (ap != null)"),
            "page end: the model list (listBox) renders ONLY inside the armed branch — there is no standing list; unarmed, the page ends at the Audio section (owner, 2026-11-22 05:22 EST)"
        )
        eq(
            pickerSrc.split("rolesFoot(").size - 1, 1,
            "page end: rolesFoot stands defined once and is called NOWHERE — the Roles foot is off the page (owner, 2026-11-22 05:22 EST)"
        )

        // ---------- Leg 3: rows — Edit + Delete, ON mark, armed change flow ----------
        println("== tab leg 3: section rows and the armed change flow ==")
        val rowStart = pickerSrc.indexOf("private fun sectionSlotRow(")
        val rowBody = if (rowStart >= 0) pickerSrc.substring(rowStart, pickerSrc.indexOf("private fun providerPage(", rowStart)) else ""
        ok(
            rowBody.contains("\"Edit\"") && rowBody.contains("\"Delete\"") && rowBody.contains("NovaBrains.removePickSlot(pick, index)"),
            "rows: Edit + Delete stand beside the model, Delete riding removePickSlot (owner, 2026-11-22 05:07 EST)"
        )
        ok(
            rowBody.contains("slotPriceLine(act, value)") && rowBody.contains("slotMarks(slotEntry(act, value))"),
            "rows: every section row carries its price+context line and its capability marks — no bare-name rows"
        )
        ok(
            rowBody.contains("if (pick == NovaBrains.Pick.MAIN && index == 0) \" · ON\""),
            "rows: Main's primary carries \" · ON\" on its section row — the ON model is Main's primary"
        )
        ok(
            rowBody.contains("armedPick = pick") && rowBody.contains("searchFocusArmed = true") && rowBody.contains("row.setOnClickListener { arm() }"),
            "change flow: tapping a chain model or its Edit arms the slot and brings the search bar out (owner, 2026-11-22 05:14 EST)"
        )
        ok(
            ppBody.contains("\"Changing: ") && ppBody.contains("type to search, then tap the model. Or type its real id and use it as-is."),
            "change flow: the armed banner reads \"Changing: …\" with the type-to-search + real-id words"
        )
        ok(
            ppBody.contains("if (searchFocusArmed)") && ppBody.contains("search.requestFocus()"),
            "change flow: the search bar takes focus while armed (searchFocusArmed)"
        )
        ok(
            ppBody.contains("NovaBrains.addPickSlot(ap, v)") && ppBody.contains("NovaBrains.setPickSlot(ap, armedSlot, v)") &&
                ppBody.contains("NovaBrains.addPickSlot(ap2, e.id)") && ppBody.contains("NovaBrains.setPickSlot(ap2, armedSlot, e.id)"),
            "change flow: a typed real id used as-is and a tapped list model both take the slot — setPickSlot in-bounds, addPickSlot on the append arm (a gemini:-typed id rides the Gemini door by its prefix)"
        )
        ok(
            ppBody.contains("e.name + if (isON) \" · ON\" else \"\"") && ppBody.contains("NovaBrains.pickSlot(NovaBrains.Pick.MAIN, 0)"),
            "change flow: while armed, Main's primary is marked \" · ON\" on its list row"
        )
        ok(
            ppBody.contains("listOf(\"Chat & code\", \"Image\", \"Video\", \"Audio\")") && ppBody.contains("groupBy { modelSection(it) }"),
            "change flow: the armed list is grouped in the order Chat & code / Image / Video / Audio (Audio group added, owner 2026-11-22 05:19 EST)"
        )

        // ---------- Leg 4: Audio — empty default, Audio group, Makes audio ----------
        println("== tab leg 4: the Audio section ==")
        eq(NovaBrains.pickDefaultChain(NovaBrains.Pick.AUDIO), emptyList<String>(), "audio: pickDefaultChain(AUDIO) is emptyList — the section starts not set, no invented fill (owner, 2026-11-22 05:19 EST)")
        eq(NovaBrains.pickChain(NovaBrains.Pick.AUDIO), emptyList<String>(), "audio: a fresh store's Audio chain stands empty")
        // (ROUTER-DELETION RETIREMENT, owner 2026-11-25: the
        // fresh-store Code-chain pin stood here; the Code
        // section is deleted with the router — the removal is
        // pinned by the family pin in leg 2 and the one-model
        // fixture's store legs.)
        ok(ppBody.contains("Not set yet — add a model below and it stands here."), "audio: an empty section reads \"Not set yet — add a model below and it stands here.\"")
        val audioEntry = entry("openrouter", "acme/sings", "Sings", outputs = listOf("audio"))
        eq(NovaSettingsPicker.modelSection(audioEntry), "Audio", "audio: an audio-out entry stands under the Audio group (modelSection: audio output)")
        ok(NovaSettingsPicker.capabilityMarks(audioEntry).contains("Makes audio"), "audio: capabilityMarks gains \"Makes audio\" for an audio-out entry")
        val imgEntry = entry("openrouter", "acme/makes", "Makes", outputs = listOf("image"))
        eq(NovaSettingsPicker.modelSection(imgEntry), "Image", "model list: an image-out entry stands under Image")
        val videoEntry = entry("openrouter", "acme/makes-video", "Makes Video", outputs = listOf("video"))
        eq(NovaSettingsPicker.modelSection(videoEntry), "Video", "model list: a video-out entry stands under Video")
        val orGem = entry("openrouter", "google/gemini-x", "Gemini X", priceClass = "paid", prompt = 0.000001, completion = 0.000002, inputs = listOf("text"), outputs = listOf("text"))
        eq(NovaSettingsPicker.modelSection(orGem), "Chat & code", "model list: a text-only entry stands under Chat & code")

        // ---------- Leg 5: the census — no bare-name rows ----------
        println("== tab leg 5: every slot value carries a price line and capability marks ==")
        val catalogue = listOf(
            entry("openrouter", "openai/gpt-6-sol", "GPT-6 Sol", priceClass = "paid", prompt = 0.00000175, completion = 0.000014, inputs = listOf("text", "image"), outputs = listOf("text")),
            entry("openrouter", "meta/muse-ember", "Ember", priceClass = "paid", prompt = 0.0000015, completion = 0.000006, inputs = listOf("text", "image"), outputs = listOf("text")),
            entry("openrouter", "baidu/ernie-5.5-flash-preview:free", "ERNIE 5.5 Flash", priceClass = "free", prompt = 0.0, completion = 0.0, inputs = listOf("text"), outputs = listOf("text")),
            entry("openrouter", "acme/unpriced", "Unpriced", priceClass = null, inputs = listOf("text"), outputs = listOf("text")),
            entry("openrouter", "acme/bare", "Bare", priceClass = null)
        )
        fun censusEntry(value: String): NovaBrains.ModelEntry? {
            val bare = NovaBrains.slotModelOf(value)
            return if (NovaBrains.slotDoorOf(value) == "google") {
                catalogue.firstOrNull { it.provider == "google" && it.id == bare }
            } else {
                catalogue.firstOrNull { it.provider == "openrouter" && it.id == value }
            }
        }
        val censusValues = NovaBrains.Pick.values().flatMap { NovaBrains.pickDefaultChain(it) } +
            listOf(NovaImage.IMAGE_ROAD_FIRST, NovaImage.IMAGE_ROAD_FALLBACK, "acme/unpriced", "acme/bare", "gemini:gemini-x")
        var censusBad = 0
        for (v in censusValues.distinct()) {
            val e = censusEntry(v)
            if (NovaSettingsPicker.slotPriceLineFor(e).isEmpty() || NovaSettingsPicker.slotMarks(e).isEmpty()) censusBad++
        }
        eq(censusBad, 0, "census: ${censusValues.distinct().size} slot values — every one carries a price line and capability marks")
        eq(NovaSettingsPicker.priceLine(catalogue.first { it.id == "baidu/ernie-5.5-flash-preview:free" }), "Free", "price: a free entry's line")
        eq(NovaSettingsPicker.priceLine(orGem), "In $1 · Out $2 per 1M", "price: a paid entry carries the In/Out per-1M form")
        eq(NovaSettingsPicker.priceLine(catalogue.first { it.id == "acme/unpriced" }), "No price listed", "price: an unpriced entry says so plainly")
        eq(NovaSettingsPicker.slotPriceLineFor(orGem), "In $1 · Out $2 per 1M · Context 128,000", "price: slotPriceLineFor appends the context line")
        eq(NovaSettingsPicker.ctxLine(orGem.copy(ctx = 0)), "", "price: ctxLine is empty where the catalogue carries no context size — never invented")
        val fullEntry = entry(
            "openrouter", "acme/full", "Full",
            inputs = listOf("text", "image", "audio"), outputs = listOf("text", "image", "video", "audio"),
            tools = true, reasoning = true
        )
        eq(
            NovaSettingsPicker.capabilityMarks(fullEntry),
            listOf("Chat", "Sees images", "Hears audio", "Makes images", "Edits images", "Makes video", "Makes audio", "Tools", "Deep thinking"),
            "marks: the complete reported mark set stands in order, incl. \"Edits images\" and \"Makes audio\""
        )
        ok(
            !NovaSettingsPicker.capabilityMarks(fullEntry).contains("Code") && !NovaSettingsPicker.capabilityMarks(fullEntry).contains("Fast"),
            "marks: no \"Code\" / \"Fast\" mark — no reporting field exists for either and neither is invented"
        )
        eq(NovaSettingsPicker.slotMarks(null), listOf("Chat"), "marks: an uncatalogued slot carries the floor mark \"Chat\"")
        eq(NovaBrains.slotDoorOf("gemini:gemini-2.5-flash"), "google", "door: a gemini:-qualified value rides the Gemini door")
        eq(NovaBrains.slotDoorLabel("gemini:gemini-2.5-flash"), "Gemini API", "door: the Gemini door's name")
        eq(NovaBrains.geminiDoorValue("gemini-2.5-flash"), "gemini:gemini-2.5-flash", "door: the qualified form")

        // ---------- Leg 6: variable chains + the size card ----------
        println("== tab leg 6: owner-variable chains; the size card in chat ==")
        val custom = listOf("a/1", "a/2", "a/3", "a/4", "a/5", "a/6")
        NovaBrains.setPickChain(NovaBrains.Pick.MAIN, custom)
        eq(NovaBrains.pickChain(NovaBrains.Pick.MAIN), custom, "chains: a stored chain stands at its full stored length (6) — owner-variable, no fixed slot count")
        NovaBrains.removePickSlot(NovaBrains.Pick.MAIN, 0)
        eq(NovaBrains.pickChain(NovaBrains.Pick.MAIN), custom.drop(1), "chains: removePickSlot drops the head — the next fallback stands as primary")
        NovaBrains.addPickSlot(NovaBrains.Pick.MAIN, "a/7")
        eq(NovaBrains.pickChain(NovaBrains.Pick.MAIN).last(), "a/7", "chains: addPickSlot appends at the chain's end")
        // vc216 §CHAIN-RESTORE: a one-entry MAIN chain collapses to the
        // default fill at READ — the never-empties writer law is pinned
        // on a section pick, whose one-entry chain stands as stored.
        NovaBrains.setPickChain(NovaBrains.Pick.VIDEO, listOf("only/one"))
        NovaBrains.removePickSlot(NovaBrains.Pick.VIDEO, 0)
        eq(NovaBrains.pickChain(NovaBrains.Pick.VIDEO), listOf("only/one"), "chains: removePickSlot never empties a chain — the last row cannot be deleted")
        NovaBrains.setPickChain(NovaBrains.Pick.MAIN, listOf("only/one"))
        eq(NovaBrains.pickChain(NovaBrains.Pick.MAIN), NovaBrains.pickDefaultChain(NovaBrains.Pick.MAIN), "chains: a one-entry MAIN chain reads as the default fill (vc216 restore)")
        NovaBrains.setPickChain(NovaBrains.Pick.MAIN, emptyList())
        eq(NovaBrains.pickChain(NovaBrains.Pick.MAIN), NovaBrains.pickDefaultChain(NovaBrains.Pick.MAIN), "chains: an empty setPickChain restores the default fill")
        eq(NovaSettingsPicker.slotLabel(5), "Fallback 5", "chains: slot labels run past Fallback 3 — the chain's length is the owner's")
        eq(NovaBrains.MODEL_SIZES, listOf("low", "medium", "high"), "size half: MODEL_SIZES is [low, medium, high] (owner's size order, 2026-11-22)")
        eq(
            listOf(NovaBrains.modelSizeName("low"), NovaBrains.modelSizeName("medium"), NovaBrains.modelSizeName("high")),
            listOf("Low", "Medium", "High"), "size half: the sizes name as Low / Medium / High"
        )
        val reasoningEntry = entry("openrouter", "acme/thinks", "Thinksy", inputs = listOf("text"), outputs = listOf("text"), reasoning = true)
        ok(NovaBrains.modelHasSizes(reasoningEntry), "size half: a reasoning=true entry has sizes (the catalogue's reasoning report)")
        ok(!NovaBrains.modelHasSizes(orGem), "size half: an entry with no reasoning report has no sizes, ever")
        // The size store persists across runs — drop the stored size
        // before the owed leg so it reads a fresh state every time.
        NovaStore.settings().optJSONObject("modelSizes")?.remove("acme/thinks")
        NovaStore.saveNow()
        ok(NovaBrains.modelSizeOwed(reasoningEntry), "size half: a size is owed for a reasoning model with none stored")
        NovaBrains.setModelSize("acme/thinks", "high")
        eq(NovaBrains.modelSize("acme/thinks"), "high", "size half: setModelSize round-trips through the modelSizes store")
        ok(!NovaBrains.modelSizeOwed(reasoningEntry), "size half: no size is owed once one stands stored")
        NovaBrains.setModelSize("acme/thinks", "huge")
        eq(NovaBrains.modelSize("acme/thinks"), "high", "size half: a non-size value is refused, not saved")
        eq(NovaBrains.sizeEffortCarried("openrouter"), true, "size half: the OpenRouter door carries the size on the wire")
        eq(NovaBrains.sizeEffortCarried("google"), false, "size half: the Gemini door carries no Low/Medium/High control")
        eq(NovaBrains.sizeEffortCarried("opencode"), false, "size half: OpenCode is not a model door")
        eq(
            brainsSrc.split("body.put(\"reasoning\", JSONObject().put(\"effort\", size))").size - 1, 2,
            "size half: both OpenAI-shape senders put the stored size on the wire as reasoning effort (count 2)"
        )
        ok(brainsSrc.split("if (url == ROUTER_URL)").size - 1 >= 2,
            "size half: the reasoning-effort put is gated on the OpenRouter door")
        ok(!brainsSrc.contains("NovaOpenCodeConsole"),
            "size half: OpenCode Console model wiring is gone from the brains")
        // The in-chat size CARD is REMOVED (card-removal stages
        // cbe4893 + 07aba2a, 2026-12-21): NovaMainActivity carries no
        // sizeCardModel / buildSizeCard, no size buttons, no door
        // line — the level rides the chat-bar seat line instead
        // (vc238 §PICKER-LEVELS, "Ember · Medium"). NovaBrains' data
        // half stands for the seat line + the wire (the size-half
        // legs above).
        ok(!mainSrc.contains("sizeCardModel") && !mainSrc.contains("buildSizeCard"),
            "size card: the in-chat size card is removed (card-removal stages)")
        ok(mainSrc.contains("vc238 §PICKER-LEVELS") &&
            mainSrc.contains("NovaBrains.seatLevelSuffix(entry)") &&
            mainSrc.contains("NovaBrains.servingModel"),
            "size card: the level rides the chat-bar seat line (vc238 §PICKER-LEVELS)")
        ok(brainsSrc.contains("fun seatLevelSuffix") &&
            brainsSrc.contains("vc238 §PICKER-LEVELS"),
            "size card: NovaBrains carries the level suffix the seat line reads")

        // ---------- Leg 7: RETIREMENT — the interim forms are gone entire ----------
        println("== tab leg 7: retirement pins ==")
        ok(!brainsSrc.contains("enum class Route") && !brainsSrc.contains("fun nova1Chain") && !brainsSrc.contains("NOVA1_SLOTS"), "retirement: nova1 is deleted entire — no Route enum, no nova1Chain, no NOVA1_SLOTS in NovaBrains")
        ok(!brainsSrc.contains("PICK_SLOTS"), "retirement: PICK_SLOTS is deleted — chains are owner-variable, not four-slot")
        ok(!pickerSrc.contains("TAB_NOVA1") && !pickerSrc.contains("TAB_GEMINI") && !pickerSrc.contains("TAB_SIXPICKS"), "retirement: no nova1 / Gemini / picks tab constants stand in the picker")
        ok(!pickerSrc.contains("fun sixPicksPage(") && !pickerSrc.contains("fun nova1Page("), "retirement: neither the picks page nor the nova1 page stands in the picker")
        ok(!pickerSrc.contains("fun chooserRows(") && !pickerSrc.contains("fun visibleChooserRows("), "retirement: the merged chooser is deleted — the list exists only while a slot is armed")
        ok(!File(tree, "project/src/com/nova/agent/NovaTabSeam.kt").exists() && !pickerSrc.contains("NovaTabSeam"), "retirement: the lane-local NovaTabSeam.kt is deleted and unreferenced")
        eq(NovaBrains.NOVA1_PROVIDER, "nova1-router", "retirement: NOVA1_PROVIDER stands ONLY as migrateToSections' marker for a stored nova1 provider id")

        println("VCTAB: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
        println("VCTAB: ALL PASS")
    }
}
