package com.nova.agent

import java.io.File
import kotlin.system.exitProcess

/**
 * VoicesPickersFixture — BUILD 94, VOICES + MODEL PICKERS
 * lane (owner orders 2026-11-28 05:48–05:58 EST):
 *
 *  V. THE VOICES TAB — a Settings category "voices" /
 *     "Voices" stands immediately after "voice", titled and
 *     dispatched to NovaSettingsVoices.voicesPage; the page
 *     renders exactly the 21 FREE_VOICES (ids unchanged,
 *     Bella the default), every row with a Sample control
 *     routed to the ONE speak road (NovaVoiceStack
 *     .speakInVoice → NovaElevenLabs.speakAs → the same
 *     jobJson road, the passed voice in the job), the
 *     tap-to-switch write through the standing pick store
 *     (VOICE_ID_KEY), and the pick marked "her voice now".
 *     The shelf is GONE from NovaSettingsVoice (which keeps
 *     hear-her-voice, the read-aloud gate, speaking speed).
 *  P. PER-CATEGORY SEARCH — NovaSettingsPicker carries a
 *     search text PER pick (pickerQuery / setPickerQuery):
 *     one category's text never touches another's; the
 *     armed picker renders its search bar at its top; the
 *     list filters LIVE FROM THE FIRST LETTER
 *     (visibleEntries over fixture entries, one-letter
 *     queries narrowing by name/id).
 *  C. FULL CAPABILITIES + FIVE-WORD NOTE + PRICE — for
 *     fixture entries of every class: fullCapabilities
 *     states the tools line in the record's own three
 *     states and every modality the record carries;
 *     capabilityLine joins them whole; fiveWordNote is
 *     EXACTLY five words for every fixture entry AND for a
 *     generated sweep of record shapes; priceLine keeps
 *     the catalogue price on the row.
 *
 * Usage: VoicesPickersFixture <tempdir> <treeRoot>
 */
object VoicesPickersFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun entry(
        provider: String = "openrouter",
        id: String,
        name: String,
        family: String = "acme",
        category: String = "",
        ctx: Long = 0,
        priceClass: String? = null,
        promptPrice: Double? = null,
        completionPrice: Double? = null,
        vision: Boolean? = null,
        inputs: List<String> = emptyList(),
        outputs: List<String> = emptyList(),
        tools: Boolean? = null,
        reasoning: Boolean? = null
    ) = NovaBrains.ModelEntry(
        provider = provider, id = id, name = name, ctx = ctx,
        priceClass = priceClass, promptPrice = promptPrice, completionPrice = completionPrice,
        family = family, category = category, status = "", vision = vision,
        deprecated = false, fromKey = false, inputs = inputs, outputs = outputs,
        tools = tools, reasoning = reasoning
    )

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        val srcDir = File(tree, "project/src/com/nova/agent")
        fun src(name: String) = File(srcDir, name).let { if (it.isFile) it.readText(Charsets.UTF_8) else "" }
        val settingsSrc = src("NovaSettings.kt")
        val voicesSrc = src("NovaSettingsVoices.kt")
        val voiceSrc = src("NovaSettingsVoice.kt")
        val elevenSrc = src("NovaElevenLabs.kt")
        val stackSrc = src("NovaVoiceStack.kt")
        val pickerSrc = src("NovaSettingsPicker.kt")

        // ---------- V1. the Voices tab is registered ----------
        val keys = NovaSettings.CATEGORIES.map { it.key }
        check("V1a categories carry a voices tab", "voices" in keys)
        check(
            "V1b the voices tab stands immediately after voice",
            keys.indexOf("voices") == keys.indexOf("voice") + 1 && keys.indexOf("voice") >= 0
        )
        check(
            "V1c the tab is labelled Voices",
            NovaSettings.CATEGORIES.firstOrNull { it.key == "voices" }?.label == "Voices"
        )
        check("V1d the page title is Voices", NovaSettings.pageTitle("voices") == "Voices")
        check(
            "V1e the page dispatches to NovaSettingsVoices.voicesPage",
            settingsSrc.contains("\"voices\" -> NovaSettingsVoices.voicesPage")
        )

        // ---------- V2. the shelf stands whole, ids unchanged ----------
        val expectedIds = listOf(
            "CwhRBWXzGAHq8TQ4Fs17", "EXAVITQu4vr4xnSDxMaL", "FGY2WhTYpPnrIDTdsKH5",
            "IKne3meq5aSn9XLyUdCD", "JBFqnCBsd6RMkjVDRZzb", "N2lVS1w4EtoT3dr4eOWO",
            "SAz9YHcvj6GT2YYXdXww", "SOYHLrjzK2X1ezoPC6cr", "TX3LPaxmHKxFdv7VOQHJ",
            "Xb7hH8MSUJpSbSDYk0k2", "XrExE9yKIg1WjnnlVkGX", "bIHbv24MWmeRgasZH58o",
            "cgSgspJ2msm6clMCkdW9", "cjVigY5qzO86Huf0OWal", "hpp4J3VqNfWAUOO0d1Us",
            "iP95p4xoKVk53GoZ742B", "nPczCjzI2devNBz1zQrb", "onwK4e9ZLuTAKqWW03F9",
            "pFZP5JQG7iQjIQuC4Bku", "pNInz6obpgDQGcFmaJgB", "pqHfZKP75CvOlQylNhV4"
        )
        check(
            "V2a exactly the 21 free voices, ids unchanged",
            NovaElevenLabs.FREE_VOICES.size == 21 &&
                NovaElevenLabs.FREE_VOICES.map { it.id }.toSet() == expectedIds.toSet()
        )
        check(
            "V2b Bella is still the default voice",
            NovaElevenLabs.DEFAULT_VOICE_ID == "hpp4J3VqNfWAUOO0d1Us" &&
                NovaElevenLabs.voiceIdOf("") == NovaElevenLabs.DEFAULT_VOICE_ID &&
                NovaElevenLabs.freeVoiceName(NovaElevenLabs.DEFAULT_VOICE_ID) == "Bella"
        )

        // ---------- V3. the Voices page: sample + switch per row ----------
        check("V3a the page renders the shelf", voicesSrc.contains("NovaElevenLabs.FREE_VOICES"))
        check("V3b every row carries a Sample control", voicesSrc.contains("\"Sample\""))
        check(
            "V3c the sample rides the one speak road (speakInVoice + sampleLine)",
            voicesSrc.contains("NovaVoiceStack.speakInVoice") && voicesSrc.contains("NovaElevenLabs.sampleLine")
        )
        check(
            "V3d tap-to-switch writes the standing pick store",
            voicesSrc.contains("NovaStore.settings().put(NovaElevenLabs.VOICE_ID_KEY, id)")
        )
        check("V3e the standing pick is marked her voice now", voicesSrc.contains("her voice now"))
        check(
            "V3f a sample failure is named on the page, never silent",
            voicesSrc.contains("sample could not play") && voicesSrc.contains("NovaElevenLabs.lastError")
        )
        check(
            "V3g the sample line names the voice itself",
            NovaElevenLabs.sampleLine(NovaElevenLabs.FreeVoice("Sarah", "EXAVITQu4vr4xnSDxMaL")) ==
                "This is Sarah — this is how I sound."
        )
        check(
            "V3h the sample road is the speaker's road with the passed voice in the job",
            elevenSrc.contains("fun speakAs") && elevenSrc.contains("jobJson(key, voice, stored, chunks)") &&
                stackSrc.contains("fun speakInVoice") && stackSrc.contains("NovaElevenLabs.speakAs")
        )

        // ---------- V4. the shelf left Voice and Avatar; the rest stays ----------
        check("V4a Voice and Avatar no longer renders the shelf", !voiceSrc.contains("FREE_VOICES"))
        check(
            "V4b Voice and Avatar keeps hear-her-voice, read-aloud, speed",
            voiceSrc.contains("NovaVoiceStack.speak") && voiceSrc.contains("NovaMessageRead") &&
                voiceSrc.contains("NovaVoice.SPEED_KEY")
        )
        check(
            "V4c Voice and Avatar points at the Voices tab for the pick",
            voiceSrc.contains("Voices tab")
        )

        // ---------- fixture model entries, one per class ----------
        val chatToolsVision = entry(
            id = "acme/chat-pro", name = "Chat Pro", ctx = 1_048_576,
            priceClass = "paid", promptPrice = 0.00000015, completionPrice = 0.0000005,
            vision = true, inputs = listOf("text", "image"), outputs = listOf("text"),
            tools = true, reasoning = true
        )
        val chatToolsOnly = entry(
            id = "acme/tool-hand", name = "Tool Hand",
            inputs = listOf("text"), outputs = listOf("text"), tools = true
        )
        val chatVisionNoTools = entry(
            id = "acme/visionary", name = "Visionary",
            inputs = listOf("text", "image"), outputs = listOf("text"), tools = false
        )
        val chatPlain = entry(
            id = "zeta/plain-one", name = "Plain One",
            inputs = listOf("text"), outputs = listOf("text"), tools = false
        )
        val bareRow = entry(id = "zeta/bare", name = "zeta/bare")
        val videoMaker = entry(
            id = "acme/clip-smith", name = "Clip Smith",
            inputs = listOf("text", "image"), outputs = listOf("video"), tools = false
        )
        val imageMaker = entry(
            id = "acme/painter", name = "Painter",
            inputs = listOf("text", "image"), outputs = listOf("image"), tools = false
        )
        val audioMaker = entry(
            id = "acme/narrator", name = "Narrator",
            inputs = listOf("text"), outputs = listOf("audio"), tools = false
        )
        val hearer = entry(
            id = "acme/listener", name = "Listener",
            inputs = listOf("text", "audio", "file"), outputs = listOf("text"), tools = true
        )
        val embeddings = entry(
            id = "acme/embedder", name = "Embedder",
            inputs = listOf("text"), outputs = listOf("embeddings"), tools = false
        )
        val googleChat = entry(provider = "google", id = "gemini-chat", name = "gemini-chat", family = "google", category = "chat_text")
        val googleTranscription = entry(provider = "google", id = "gemini-ear", name = "gemini-ear", family = "google", category = "transcription")
        val googleAgents = entry(provider = "google", id = "gemini-agent", name = "gemini-agent", family = "google", category = "agents_tools")
        val googleLive = entry(provider = "google", id = "gemini-live", name = "gemini-live", family = "google", category = "live_audio")
        val googleTts = entry(provider = "google", id = "gemini-voice", name = "gemini-voice", family = "google", category = "tts_audio")
        val allFixture = listOf(
            chatToolsVision, chatToolsOnly, chatVisionNoTools, chatPlain, bareRow,
            videoMaker, imageMaker, audioMaker, hearer, embeddings,
            googleChat, googleTranscription, googleAgents, googleLive, googleTts
        )

        // ---------- P. per-category search ----------
        check(
            "P1 each category picker starts with its own empty search",
            NovaSettingsPicker.pickerQuery(NovaBrains.Pick.MAIN) == "" &&
                NovaSettingsPicker.pickerQuery(NovaBrains.Pick.VIDEO) == "" &&
                NovaSettingsPicker.pickerQuery(NovaBrains.Pick.AUDIO) == "" &&
                NovaSettingsPicker.pickerQuery(NovaBrains.Pick.IMAGE) == ""
        )
        NovaSettingsPicker.setPickerQuery(NovaBrains.Pick.MAIN, "g")
        check(
            "P2 one category's search never touches another's",
            NovaSettingsPicker.pickerQuery(NovaBrains.Pick.MAIN) == "g" &&
                NovaSettingsPicker.pickerQuery(NovaBrains.Pick.VIDEO) == "" &&
                NovaSettingsPicker.pickerQuery(NovaBrains.Pick.AUDIO) == "" &&
                NovaSettingsPicker.pickerQuery(NovaBrains.Pick.IMAGE) == ""
        )
        NovaSettingsPicker.setPickerQuery(NovaBrains.Pick.VIDEO, "clip")
        check(
            "P3 each category keeps its own text while another is edited",
            NovaSettingsPicker.pickerQuery(NovaBrains.Pick.MAIN) == "g" &&
                NovaSettingsPicker.pickerQuery(NovaBrains.Pick.VIDEO) == "clip"
        )
        check(
            "P4 the armed picker renders its own search bar at its top (source)",
            pickerSrc.contains("pickerQueries") &&
                pickerSrc.contains("Search \${NovaBrains.pickDisplayName(ap)} models") &&
                pickerSrc.contains("setText(pickerQuery(ap))")
        )
        // Filter live from the FIRST letter: a one-letter query
        // already narrows the list, by name/id.
        val searchSet = listOf(chatToolsVision, chatVisionNoTools, chatPlain)
        check(
            "P5 a one-letter query filters from the first letter",
            NovaSettingsPicker.visibleEntries("openrouter", searchSet, "v").map { it.id } ==
                listOf("acme/visionary")
        )
        check(
            "P6 a one-letter query matches ids too",
            NovaSettingsPicker.visibleEntries("openrouter", searchSet, "z").map { it.id } ==
                listOf("zeta/plain-one")
        )
        check(
            "P7 an empty query leaves the whole list standing",
            NovaSettingsPicker.visibleEntries("openrouter", searchSet, "").size == searchSet.size
        )
        NovaSettingsPicker.setPickerQuery(NovaBrains.Pick.MAIN, "")
        NovaSettingsPicker.setPickerQuery(NovaBrains.Pick.VIDEO, "")

        // ---------- C. full capabilities ----------
        check(
            "C1 a tools+vision+reasoning row states every capability it carries",
            NovaSettingsPicker.fullCapabilities(chatToolsVision) ==
                listOf("Chat", "Tools — function calling", "Sees images", "Deep thinking")
        )
        check(
            "C2 a no-tools record says so plainly",
            NovaSettingsPicker.fullCapabilities(chatVisionNoTools).contains("No tools — answers only") &&
                NovaSettingsPicker.fullCapabilities(chatVisionNoTools).contains("Sees images")
        )
        check(
            "C3 a record with no tools report says not reported, plainly",
            NovaSettingsPicker.fullCapabilities(bareRow).contains("Tools not reported") &&
                NovaSettingsPicker.fullCapabilities(bareRow).contains("Chat")
        )
        check(
            "C4 senses and making are all stated, none dropped",
            NovaSettingsPicker.fullCapabilities(hearer).containsAll(listOf("Hears audio", "Reads files")) &&
                NovaSettingsPicker.fullCapabilities(imageMaker).containsAll(listOf("Makes images", "Edits images")) &&
                NovaSettingsPicker.fullCapabilities(videoMaker).contains("Makes video") &&
                NovaSettingsPicker.fullCapabilities(audioMaker).contains("Makes audio") &&
                NovaSettingsPicker.fullCapabilities(embeddings).contains("Embeddings")
        )
        check(
            "C5 a Gemini agent row states its tools; a Gemini chat row stands as chat",
            NovaSettingsPicker.fullCapabilities(googleAgents) == listOf("Tools — function calling") &&
                NovaSettingsPicker.fullCapabilities(googleChat) == listOf("Chat")
        )
        check(
            "C6 the capability line is the whole list joined, never cut",
            allFixture.all { e ->
                NovaSettingsPicker.capabilityLine(e) ==
                    NovaSettingsPicker.fullCapabilities(e).joinToString(" · ")
            }
        )
        check(
            "C7 every fixture row renders capabilities + note under its price (source)",
            pickerSrc.contains("capabilityLine(e)") && pickerSrc.contains("fiveWordNote(e)") &&
                pickerSrc.contains("slotPriceLineFor(e)")
        )

        // ---------- N. the five-word note ----------
        val expectedNotes = mapOf(
            "acme/chat-pro" to "Chat coding debugging sees images",
            "acme/tool-hand" to "Chat coding debugging drives tools",
            "acme/visionary" to "Chat sees images answers questions",
            "zeta/plain-one" to "Chat answers questions everyday help",
            "zeta/bare" to "Chat answers questions everyday help",
            "acme/clip-smith" to "Makes videos picture sound together",
            "acme/painter" to "Makes pictures edits images artwork",
            "acme/narrator" to "Voices narration music for videos",
            "gemini-ear" to "Turns speech into written text",
            "acme/embedder" to "Turns text into searchable numbers",
            "gemini-agent" to "Special job outside everyday chat",
            "gemini-live" to "Talks live voice and video",
            "gemini-voice" to "Voices narration music for videos"
        )
        check(
            "N1 every class's note is the note of its class",
            expectedNotes.all { (id, note) ->
                NovaSettingsPicker.fiveWordNote(allFixture.first { it.id == id }) == note
            }
        )
        check(
            "N2 every fixture row's note is exactly five words",
            allFixture.all { NovaSettingsPicker.fiveWordNote(it).split(" ").size == 5 }
        )
        // The sweep: every record shape the catalogue can
        // carry — the note is exactly five words for ALL of
        // them, and the capability list never comes back
        // empty.
        var sweepOk = true
        val modSets = listOf(
            emptyList(), listOf("text"), listOf("image"), listOf("audio"), listOf("video"),
            listOf("file"), listOf("embeddings"), listOf("text", "image"), listOf("text", "audio"),
            listOf("text", "image", "audio", "file"), listOf("image", "video"), listOf("audio", "video")
        )
        for (tools in listOf(true, false, null)) {
            for (reasoning in listOf(true, false, null)) {
                for (vision in listOf(true, false, null)) {
                    for (ins in modSets) {
                        for (outs in modSets) {
                            val e = entry(
                                id = "sweep/x", name = "sweep/x", vision = vision,
                                inputs = ins, outputs = outs, tools = tools, reasoning = reasoning
                            )
                            if (NovaSettingsPicker.fiveWordNote(e).split(" ").size != 5) sweepOk = false
                            if (NovaSettingsPicker.fullCapabilities(e).isEmpty()) sweepOk = false
                        }
                    }
                }
            }
        }
        check("N3 the five-word note holds across the whole record-shape sweep", sweepOk)

        // ---------- R. prices stay ----------
        check(
            "R1 a paid row keeps its in/out price per 1M",
            NovaSettingsPicker.priceLine(chatToolsVision) == "In \$0.15 · Out \$0.5 per 1M"
        )
        check(
            "R2 the row's price + context line stands whole",
            NovaSettingsPicker.slotPriceLineFor(chatToolsVision) ==
                "In \$0.15 · Out \$0.5 per 1M · Context 1,048,576"
        )
        check(
            "R3 a row with no catalogue price says so, never invents one",
            NovaSettingsPicker.priceLine(bareRow) == "No price listed"
        )

        println("VoicesPickersFixture: $passes PASS / $failures FAIL")
        if (failures > 0) exitProcess(1)
    }
}
