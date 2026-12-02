package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Vc88VoiceFixture — host proof for vc88 CHANGE 29
 * (owner order 2026-11-18 15:52 EST): VOICE FEATURES —
 * interrupt (barge-in), adjustable speaking speed, and
 * conversational style memory, the three behaviours the
 * consolidated persona text of record promises
 * (NovaPersona.PERSONA_TEXT: "He can interrupt her while
 * she's speaking — she stops and listens." / "Her speaking
 * speed is adjustable and remembered. She remembers his
 * preferred conversational style.").
 *
 * Pins:
 *  - INTERRUPT: the pure stop entry (NovaVoice
 *    .stopSpeaking / isSpeaking over the registered hook —
 *    honest false with nothing registered) and the source
 *    wiring that reaches it: NovaCall.stopSpeaking exists
 *    (tts.stop() + speaking state cleared + startListening),
 *    the call-surface tap (scrim listener gated on the
 *    SPEAKING substate) calls it, NovaCall registers /
 *    clears the NovaVoice stopper + probe, the interrupted
 *    utterance's onError is consumed by the interruptArmed
 *    guard instead of ending the call, and the composer's
 *    mic press (NovaMainActivity.onMicTap) tries
 *    NovaVoice.stopSpeaking() before dictation. The control
 *    set is unchanged (hang-up + mute only, evaluated).
 *  - SPEED: the pure seam evaluated (clamp band 0.5–2.0,
 *    step ±0.25, labels, the narrow speedDirection grammar
 *    incl. the no-change query), the store default
 *    (settingsDefaults voiceSpeed = 1.0, evaluated), the
 *    speak-time application (source pin: NovaCall calls
 *    setSpeechRate from the stored key through rateFor on
 *    every speak), and both writers stepping the SAME key
 *    through the SAME seam (chat door + Voice settings
 *    page, source pins).
 *  - STYLE MEMORY: the reserved record evaluated over
 *    hand-built memories[] arrays (absent -> "", label
 *    stripped, hand-edited record still reads), the narrow
 *    styleFrom grammar, the chat door's upsert by reserved
 *    id (source pins), the NovaContext injection line
 *    (source pins, ordered after the persona tone line),
 *    the fresh-store absence (evaluated on a real fresh
 *    account store: no conv-style record is seeded), and
 *    the owner-surface by-construction pin (renderMemories
 *    renders memories[] generically — no conv-style filter
 *    or special case exists in NovaSettings2).
 *
 * vc90 CORRECTION (pre-freeze, owner order 2026-11-18 20:45 EST,
 * Change 3a): the in-chat voice call is REMOVED entire — NovaCall
 * and NovaCallLogic left with it, and NovaCall held the tree's
 * only speech engine, so no speak site remains. The pins that
 * ran through NovaCall (its stopSpeaking wiring, the speak-time
 * rate application, the hang-up + mute control set) are retired
 * below with the surface; the pure NovaVoice seam (speed +
 * style), both writers, the chat doors, the NovaContext style
 * line and the composer's mic-press stop entry are unchanged
 * and still pinned.
 *
 * BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185 freeze):
 * the pure NovaVoice seam this fixture pins (speed + style +
 * the stop entry) STANDS through the strip — NovaVoice is a
 * text/speed/style seam, not audio machinery. The one leg
 * whose premise the strip moved (the no-speech-engine pin,
 * which ran through the vc92 standalone engine NovaSpeech)
 * is re-pinned in place below to the build-93 truth; every
 * other leg stands byte-identical (build 93 / the voice
 * strip is the authority for this re-pin).
 *
 * HONEST LIMIT: live audio is a DEVICE GATE and is NOT
 * proven here — whether tts.stop() silences her mid-word
 * on the owner's handset, whether the new rate is audible,
 * and the acoustic bound named in NovaVoice's doc (no
 * concurrent recognizer during SPEAKING on this stack, so
 * no acoustic barge-in is claimed) can only be proven on
 * the phone.
 *
 * Usage: Vc88VoiceFixture <tempdir> <lane-root>
 */
object Vc88VoiceFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0]); dir.mkdirs()
        val tree = File(args[1])
        fun src(rel: String) = File(tree, rel).readText()
        val agent = "project/src/com/nova/agent"
        val voiceSrc = src("$agent/NovaVoice.kt")
        // vc90: NovaCall.kt stood here — REMOVED with the call (Change 3a); no call source is read.
        val actSrc = src("$agent/NovaMainActivity.kt")
        val doorsSrc = src("$agent/NovaChatDoors.kt")
        val storeSrc = src("$agent/NovaStore.kt")
        val ctxSrc = src("$agent/NovaContext.kt")
        val settingsSrc = src("$agent/NovaSettings.kt")
        val settingsVoiceSrc = src("$agent/NovaSettingsVoice.kt")
        val settings2Src = src("$agent/NovaSettings2.kt")

        // ---------- speed: the pure seam ----------
        check(
            "vc88 voice speed: key + band + step constants",
            NovaVoice.SPEED_KEY == "voiceSpeed" && NovaVoice.DEFAULT_SPEED == 1.0 &&
                NovaVoice.MIN_SPEED == 0.5 && NovaVoice.MAX_SPEED == 2.0 && NovaVoice.SPEED_STEP == 0.25
        )
        check(
            "vc88 voice speed: clampRate holds the band and falls back on NaN",
            NovaVoice.clampRate(0.1) == 0.5 && NovaVoice.clampRate(0.5) == 0.5 &&
                NovaVoice.clampRate(1.0) == 1.0 && NovaVoice.clampRate(1.37) == 1.37 &&
                NovaVoice.clampRate(2.0) == 2.0 && NovaVoice.clampRate(9.0) == 2.0 &&
                NovaVoice.clampRate(Double.NaN) == 1.0
        )
        check(
            "vc88 voice speed: rateFor is the clamped Float the engine takes",
            NovaVoice.rateFor(1.25) == 1.25f && NovaVoice.rateFor(9.0) == 2.0f && NovaVoice.rateFor(0.0) == 0.5f
        )
        check(
            "vc88 voice speed: speedStep moves ±0.25 and clamps at both ends",
            NovaVoice.speedStep(1.0, 1) == 1.25 && NovaVoice.speedStep(1.0, -1) == 0.75 &&
                NovaVoice.speedStep(2.0, 1) == 2.0 && NovaVoice.speedStep(0.5, -1) == 0.5 &&
                NovaVoice.speedStep(1.9, 1) == 2.0 && NovaVoice.speedStep(0.6, -1) == 0.5 &&
                NovaVoice.speedStep(1.0, 0) == 1.0 && NovaVoice.speedStep(1.0, 7) == 1.25
        )
        check(
            "vc88 voice speed: labels carry no trailing-zero noise",
            NovaVoice.speedLabel(1.0) == "1×" && NovaVoice.speedLabel(1.25) == "1.25×" &&
                NovaVoice.speedLabel(0.5) == "0.5×" && NovaVoice.speedLabel(2.0) == "2×" &&
                NovaVoice.speedLabel(0.75) == "0.75×" && NovaVoice.speedLabel(1.5) == "1.5×"
        )

        // ---------- speed: the spoken grammar ----------
        val faster = listOf(
            "speak faster", "talk faster", "speak a bit faster", "speed up",
            "speed up your voice", "speak quicker", "Speak Faster!", "speak faster please"
        )
        for (say in faster) {
            check("vc88 voice speed: direction(\"$say\") == +1", NovaVoice.speedDirection(say) == 1)
        }
        val slower = listOf(
            "speak slower", "talk slower", "speak a bit slower", "slow down",
            "slow down your voice", "speak more slowly", "please speak slower"
        )
        for (say in slower) {
            check("vc88 voice speed: direction(\"$say\") == -1", NovaVoice.speedDirection(say) == -1)
        }
        val query = listOf("speaking speed", "what is your speaking speed", "your speaking speed")
        for (say in query) {
            check("vc88 voice speed: direction(\"$say\") == 0 (query, no change)", NovaVoice.speedDirection(say) == 0)
        }
        val notSpeed = listOf(
            "speak faster about the report", "slow", "speed", "",
            "tell me a story", "speed up the build", "talk faster to him about it"
        )
        for (say in notSpeed) {
            check("vc88 voice speed: direction(\"$say\") == null (not a command)", NovaVoice.speedDirection(say) == null)
        }

        // ---------- speed: store default + speak-time application + both writers ----------
        check(
            "vc88 voice speed: settingsDefaults carries voiceSpeed = 1.0 (compiled)",
            NovaStore.settingsDefaults().optDouble("voiceSpeed", 0.0) == 1.0
        )
        check(
            "vc88 voice speed: NovaStore source seeds the voiceSpeed default",
            storeSrc.contains("d.put(\"voiceSpeed\", 1.0)")
        )
        // vc90 correction (Change 3a): the speak-time application pin
        // stood here — its site (NovaCall's speak path) is REMOVED
        // with the call. Replaced by the no-engine pin in the
        // interrupt section below.
        check(
            "vc88 voice speed: the chat door resolves speedDirection and steps + writes the same key",
            doorsSrc.contains("NovaVoice.speedDirection(t)") &&
                doorsSrc.contains("NovaVoice.speedStep(current, speedDir)") &&
                doorsSrc.contains(".put(NovaVoice.SPEED_KEY, next)")
        )
        check(
            "vc88 voice speed: the Voice settings page steps the same key through the same seam, both directions",
            settingsVoiceSrc.contains("fun voicePage(") &&
                settingsVoiceSrc.contains("NovaVoice.speedStep(current, 1)") &&
                settingsVoiceSrc.contains("NovaVoice.speedStep(current, -1)") &&
                settingsVoiceSrc.contains(".put(NovaVoice.SPEED_KEY, next)")
        )
        check(
            "vc88 voice speed: the voice category is registered (index row, title, dispatcher)",
            settingsSrc.contains("Category(\"voice\", \"Voice and Avatar\"") &&
                settingsSrc.contains("\"voice\" -> \"Voice and Avatar\"") &&
                settingsSrc.contains("\"voice\" -> NovaSettingsVoice.voicePage(act, inner, refresh)")
        )

        // ---------- interrupt: the pure stop entry ----------
        NovaVoice.stopper = null
        NovaVoice.speakingProbe = null
        check(
            "vc88 voice interrupt: with nothing registered, the stop entry is an honest false and she is not speaking",
            !NovaVoice.stopSpeaking() && !NovaVoice.isSpeaking()
        )
        var stopped = 0
        NovaVoice.stopper = { stopped++; true }
        NovaVoice.speakingProbe = { true }
        check(
            "vc88 voice interrupt: a registered stopper is reached and the probe reads speaking",
            NovaVoice.isSpeaking() && NovaVoice.stopSpeaking() && stopped == 1
        )
        NovaVoice.stopper = null
        NovaVoice.speakingProbe = null
        check(
            "vc88 voice interrupt: after the speaker unregisters, the entry is false again (no dead speaker is reachable)",
            !NovaVoice.stopSpeaking() && !NovaVoice.isSpeaking()
        )

        // ---------- interrupt: the surviving wiring (vc90-corrected) ----------
        // vc90 correction (Change 3a): the NovaCall wiring pins that
        // stood here (stopSpeaking's LIVE + SPEAKING gate, the
        // stopper/probe registration, the interruptArmed onError
        // guard, the hang-up + mute control set, and "TTS lives
        // only inside NovaCall") are retired with the call. What
        // survives and stays pinned: the composer's mic press still
        // tries the pure stop entry before dictation, and NO speech
        // engine ships anywhere in the tree (NovaCall held the only
        // one — its removal is the TTS consequence named in the
        // vc90 fence).
        val micSeg = actSrc.substringAfter("private fun onMicTap()", "")
        check(
            "vc88 voice interrupt: the composer's mic press tries the stop entry before dictation",
            micSeg.contains("NovaVoice.stopSpeaking()") &&
                // DEFECT-FIX FREEZE RE-PIN, pre-freeze (2026-11-22): defect 8 routes dictation — the fall-through
                // entry is startDictationRouted (her Whisper ear first); the stop entry is still tried before it.
                micSeg.indexOf("NovaVoice.stopSpeaking()") < micSeg.indexOf("startDictationRouted()")
        )
        check(
            // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
            // freeze): the vc90 form of this leg named NovaCall
            // as the tree's only speech engine; vc92's standalone
            // engine (NovaSpeech, the tree's only android.speech.tts
            // consumer) is cut entire in build 93 too — the leg
            // re-pins to the new truth: NO platform speech engine
            // ships anywhere (NovaCall and NovaSpeech both absent,
            // no TextToSpeech in NovaVoice), and her only voice is
            // ElevenLabs served from her Linux (build 93 / the
            // voice strip is the authority for this re-pin).
            "build 93 voice: no speech engine ships — NovaCall.kt and NovaSpeech.kt are absent and NovaVoice carries no engine",
            !File(tree, "$agent/NovaCall.kt").exists() && !File(tree, "$agent/NovaSpeech.kt").exists() &&
                !voiceSrc.contains("TextToSpeech")
        )

        // ---------- style memory: the record, evaluated ----------
        check(
            "vc88 voice style: reserved id + label constants",
            NovaVoice.STYLE_ID == "conv-style" && NovaVoice.STYLE_LABEL == "Conversational style: "
        )
        check(
            "vc88 voice style: absent record reads empty (null / empty / other memories)",
            NovaVoice.styleText(null) == "" && NovaVoice.styleText(JSONArray()) == "" &&
                NovaVoice.styleText(
                    JSONArray().put(JSONObject().put("id", "m1").put("text", "Likes tea"))
                ) == ""
        )
        check(
            "vc88 voice style: the stored record reads back with its label stripped",
            NovaVoice.styleText(
                JSONArray()
                    .put(JSONObject().put("id", "m1").put("text", "Likes tea"))
                    .put(JSONObject().put("id", "conv-style").put("text", "Conversational style: short and direct"))
            ) == "short and direct"
        )
        check(
            "vc88 voice style: a hand-edited record (label removed in the memory surface) still reads whole",
            NovaVoice.styleText(
                JSONArray().put(JSONObject().put("id", "conv-style").put("text", "Warm, funny, no fluff"))
            ) == "Warm, funny, no fluff"
        )
        check(
            "vc88 voice style: record text + prompt line shapes",
            NovaVoice.styleRecordText(" short and direct ") == "Conversational style: short and direct" &&
                NovaVoice.styleLine("short and direct") ==
                "His preferred conversational style: short and direct — speak in it."
        )

        // ---------- style memory: the spoken grammar ----------
        val styles = listOf(
            "my conversational style is short and direct" to "short and direct",
            "my conversational style: brief, warm" to "brief, warm",
            "remember my style: casual, no fluff" to "casual, no fluff",
            "remember my style is warm and witty" to "warm and witty"
        )
        for ((say, want) in styles) {
            check("vc88 voice style: styleFrom(\"$say\") == \"$want\"", NovaVoice.styleFrom(say) == want)
        }
        val notStyle = listOf(
            "my style is casual", "i like your conversational style",
            "remember my birthday: june", "my conversational style is",
            "what is my conversational style", ""
        )
        for (say in notStyle) {
            check("vc88 voice style: styleFrom(\"$say\") == null (not a style setting)", NovaVoice.styleFrom(say) == null)
        }

        // ---------- style memory: door + prompt + surface (source pins) ----------
        check(
            "vc88 voice style: the chat door resolves styleFrom and upserts the reserved record",
            doorsSrc.contains("NovaVoice.styleFrom(t)") &&
                doorsSrc.contains(".put(\"id\", NovaVoice.STYLE_ID)") &&
                doorsSrc.contains("NovaVoice.styleRecordText(styleWanted)")
        )
        // vc90 gate-expectation correction, pre-freeze (owner order 2026-11-18 20:57 EST, Change 7): the persona-mode switch door this pin ordered the voice doors against is REMOVED with the whole modes layer — the pin now proves the voice doors stand in tryHandle and no persona door remains.
        check(
            "vc90 voice style: the voice doors resolve in tryHandle and the removed persona door leaves no trace",
            doorsSrc.contains("NovaVoice.speedDirection(t)") &&
                doorsSrc.contains("NovaVoice.styleFrom(t)") &&
                !doorsSrc.contains("NovaPersona.modeKey(t)")
        )
        // vc90 gate-expectation correction, pre-freeze (owner order 2026-11-18 20:57 EST, Change 7): the persona tone line this pin ordered the style line against is REMOVED with the modes layer — the pin now proves the style line is injected after the blended PERSONA_TEXT and no tone line exists.
        check(
            "vc90 voice style: NovaContext injects the stored style as its own line, after the blended persona text; no tone line remains",
            ctxSrc.contains("NovaVoice.styleText(store.optJSONArray(\"memories\"))") &&
                ctxSrc.contains("NovaVoice.styleLine(convStyle)") &&
                ctxSrc.indexOf("NovaVoice.styleLine(convStyle)") > ctxSrc.indexOf("NovaPersona.PERSONA_TEXT") &&
                !ctxSrc.contains("activeToneLine")
        )
        check(
            "vc88 voice style: the owner memory surface renders memories[] generically — no conv-style filter or special case (editable like any memory, by construction)",
            settings2Src.contains("fun renderMemories(") &&
                settings2Src.contains("optJSONArray(\"memories\")") &&
                !settings2Src.contains("conv-style")
        )

        // ---------- style memory: seeded EMPTY on a fresh store (evaluated) ----------
        val accounts = File(dir, "accounts"); accounts.mkdirs()
        NovaStore.initForAccount(accounts, "vc88voiceacct")
        val freshMems = NovaStore.store().optJSONArray("memories")
        var freshHasStyle = false
        if (freshMems != null) {
            for (i in 0 until freshMems.length()) {
                if (freshMems.optJSONObject(i)?.optString("id", "") == NovaVoice.STYLE_ID) freshHasStyle = true
            }
        }
        check(
            "vc88 voice style: a fresh store seeds NO style record — absent until he sets it, never fabricated",
            !freshHasStyle && NovaVoice.styleText(freshMems) == ""
        )
        check(
            "vc88 voice speed: a fresh store reads the remembered speed at the default 1.0",
            NovaStore.settings().optDouble(NovaVoice.SPEED_KEY, 0.0) == 1.0
        )

        if (failures > 0) {
            println("VC88-VOICE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC88-VOICE: ALL PASS")
    }
}
