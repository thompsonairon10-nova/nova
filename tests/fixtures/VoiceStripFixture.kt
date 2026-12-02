package com.nova.agent

import java.io.File
import kotlin.system.exitProcess

/**
 * VoiceStripFixture — BUILD 93 VOICE STRIP (2026-11-27):
 * pins the NEW SHAPE after the strip, in the removal-census
 * form of Vc90RemovalCensusFixture / ChatSeamsFixture:
 *
 *  - the live call entire is GONE (NovaTalkBack, the
 *    NovaCall* satellites, barge-in, the wake word);
 *  - the built-in sherpa ear is GONE (NovaBuiltInEar);
 *  - the platform speech engine is GONE (NovaSpeech —
 *    the tree's only android.speech.tts seat);
 *  - the ear collapses to Whisper-or-none (NovaMicRoad.Ear
 *    = {WHISPER, NONE}, pickEar(hearReady) only);
 *  - the speaker is ElevenLabs ONLY, served from her Linux
 *    (assets/voice-stack/nova_eleven.py POSTs to
 *    api.elevenlabs.io; NovaElevenLabs carries Bella +
 *    eleven_flash_v2_5 and NO phone-direct HttpURLConnection
 *    synthesis leg);
 *  - Settings › Voice keeps the read-aloud gate and
 *    speaking speed — the ElevenLabs shelf stands in its
 *    own Voices tab since build 94 (RP-94-4) — and no
 *    platform "Speaking voice" list, no barge-in row,
 *    no wake row;
 *  - the shipped native-lib set is the 3 of record
 *    (conscrypt / llama / litertlm — Vc96NativeLibsFixture
 *    carries the APK-side pin, re-pinned 5 → 3 with this
 *    lane).
 *
 * SCOPING NOTES (why some legs are code-shaped, not naive
 * greps — the same discipline ChatSeamsFixture states for
 * its vc90 pins): removal comments in the stripped sources
 * NAME the cut machinery in prose (NovaMicRoad's header
 * names the sherpa ear; NovaSettingsVoice's comments name
 * the bargeInOn / wakeWordOn keys whose rows were removed;
 * NovaVoiceStack's mic-fix note names the old speakLinux
 * leg; build.sh's allowlist comment names the two cut
 * libraries). Those prose mentions are the record of the
 * cut, not the machinery. The legs below therefore pin
 * DECLARATIONS, CALL SITES and OPERATIVE lines (build.sh
 * non-comment lines), never bare words. Two further scoped
 * legs, stated plainly:
 *  - NovaRecognitionService.java is the framework-required
 *    default-assistant stub (census B): it mentions
 *    SpeechRecognizer only to answer ERROR_CLIENT at once.
 *    It is not an ear and stays; the SpeechRecognizer leg
 *    therefore excludes exactly that one named file.
 *  - Unrelated PLATFORM tokens stand elsewhere in the tree
 *    (NovaLfm3Router's PLATFORM_ASR router member,
 *    NovaPivot's GRANT_REFUSED_BY_PLATFORM wall) — they are
 *    not ear kinds; the ear-kind leg pins Ear.PLATFORM /
 *    Ear.BUILTIN references and the NovaMicRoad enum itself.
 *
 * Usage: VoiceStripFixture <tempdir> <treeRoot>
 */
object VoiceStripFixture {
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
        val tree = File(args[1])
        val srcDir = File(tree, "project/src/com/nova/agent")
        val prodFiles = srcDir.listFiles { f -> f.isFile && (f.name.endsWith(".kt") || f.name.endsWith(".java")) }
            ?.sortedBy { it.name } ?: emptyList()
        fun src(name: String) = File(srcDir, name).let { if (it.isFile) it.readText(Charsets.UTF_8) else "" }
        val allProd = prodFiles.joinToString("\n") { it.readText(Charsets.UTF_8) }

        // ---------- 1. absent files: the call, the wake word, the built-in ear, the platform engine ----------
        val absent = listOf(
            "NovaTalkBack", "NovaCallService", "NovaCallAudio", "NovaCallSight", "NovaCallWords",
            "NovaCallFrameGate", "NovaCallCameraForeground", "NovaCallNetwork", "NovaBargeIn",
            "NovaWakeWord", "NovaBuiltInEar", "NovaSpeech"
        )
        for (base in absent) {
            check(
                "absent file: $base is not in production src (no .kt, no .java)",
                !File(srcDir, "$base.kt").exists() && !File(srcDir, "$base.java").exists()
            )
        }

        // ---------- 2. no platform voice ----------
        check(
            "no platform TTS: zero hits for android.speech.tts in production src",
            !allProd.contains("android.speech.tts")
        )
        check(
            "no platform TTS: zero hits for TextToSpeech in production src",
            !allProd.contains("TextToSpeech")
        )
        val stackSrc = src("NovaVoiceStack.kt")
        check(
            "NovaVoiceStack: no speakPlatform / speakLinux leg stands (no fun declaration of either)",
            !stackSrc.contains("fun speakPlatform") && !stackSrc.contains("fun speakLinux")
        )
        val speakIdx = stackSrc.indexOf("fun speak(ctx: Context, text: String): String?")
        val speakBody = if (speakIdx >= 0) stackSrc.substring(speakIdx, minOf(speakIdx + 400, stackSrc.length)) else ""
        check(
            "NovaVoiceStack.speak serves ElevenLabs only (NovaElevenLabs.speak, \"elevenlabs\" or null, no other engine)",
            speakBody.contains("NovaElevenLabs.speak(ctx, stripTags(text))") &&
                speakBody.contains("\"elevenlabs\"") && speakBody.contains("else null")
        )

        // ---------- 3. the ear collapsed: Whisper-or-none ----------
        check(
            "seam: NovaMicRoad.Ear is exactly {WHISPER, NONE}",
            NovaMicRoad.Ear.values().map { it.name } == listOf("WHISPER", "NONE")
        )
        check(
            "seam: pickEar is Whisper-or-none (hearReady → WHISPER, not ready → NONE)",
            NovaMicRoad.pickEar(true) == NovaMicRoad.Ear.WHISPER &&
                NovaMicRoad.pickEar(false) == NovaMicRoad.Ear.NONE
        )
        check(
            "seam: stateLine names the walls honestly (no grant / Whisper live / no other ear)",
            NovaMicRoad.stateLine(granted = false, earReady = true).contains("microphone permission is not granted") &&
                NovaMicRoad.stateLine(granted = true, earReady = true).contains("Whisper") &&
                NovaMicRoad.stateLine(granted = true, earReady = false).contains("no other ear")
        )
        val micRoadSrc = src("NovaMicRoad.kt")
        check(
            "NovaMicRoad source: the enum stands as { WHISPER, NONE } and no PLATFORM/BUILTIN ear value stands in the file",
            micRoadSrc.contains("enum class Ear { WHISPER, NONE }") &&
                !micRoadSrc.contains("Ear.PLATFORM") && !micRoadSrc.contains("Ear.BUILTIN")
        )
        check(
            "no PLATFORM/BUILTIN ear kinds anywhere in production src (no Ear.PLATFORM / Ear.BUILTIN reference in any file)",
            !allProd.contains("Ear.PLATFORM") && !allProd.contains("Ear.BUILTIN")
        )
        check(
            "no SpeechRecognizer use in production src outside the NovaRecognitionService framework stub (see header)",
            prodFiles.filter { it.name != "NovaRecognitionService.java" }.none { it.readText(Charsets.UTF_8).contains("SpeechRecognizer") }
        )
        val actSrc = src("NovaMainActivity.kt")
        val dictIdx = actSrc.indexOf("private fun startDictationRouted()")
        val dictEnd = if (dictIdx >= 0) actSrc.indexOf("\n    private fun ", dictIdx + 10) else -1
        val dictation = if (dictIdx >= 0) actSrc.substring(dictIdx, if (dictEnd > dictIdx) dictEnd else minOf(dictIdx + 4000, actSrc.length)) else ""
        check(
            "dictation: startDictationRouted stands in NovaMainActivity",
            dictIdx >= 0 && dictation.isNotEmpty()
        )
        check(
            "dictation: startDictationRouted carries no SpeechRecognizer and no NovaBuiltInEar reference (Whisper-or-none)",
            !dictation.contains("SpeechRecognizer") && !dictation.contains("NovaBuiltInEar") &&
                !dictation.contains("startDictationAudible")
        )

        // ---------- 4. ElevenLabs via her Linux ----------
        val elevenAsset = File(tree, "project/assets/voice-stack/nova_eleven.py")
        check(
            "assets/voice-stack/nova_eleven.py exists",
            elevenAsset.isFile
        )
        check(
            "nova_eleven.py names api.elevenlabs.io (the Linux side makes the ElevenLabs call)",
            elevenAsset.isFile && elevenAsset.readText(Charsets.UTF_8).contains("api.elevenlabs.io")
        )
        check(
            "seam: NovaElevenLabs carries Bella (DEFAULT_VOICE_ID hpp4J3VqNfWAUOO0d1Us, name Bella)",
            NovaElevenLabs.DEFAULT_VOICE_ID == "hpp4J3VqNfWAUOO0d1Us" &&
                NovaElevenLabs.DEFAULT_VOICE_NAME == "Bella" &&
                NovaElevenLabs.freeVoiceName(NovaElevenLabs.DEFAULT_VOICE_ID) == "Bella"
        )
        check(
            "seam: NovaElevenLabs model is eleven_flash_v2_5",
            NovaElevenLabs.MODEL_ID == "eleven_flash_v2_5"
        )
        check(
            "seam: the Linux leg is the road (elevenCommand runs nova_eleven.py; jobJson carries model + voice)",
            NovaElevenLabs.elevenCommand().contains("nova_eleven.py") &&
                NovaElevenLabs.jobJson("k", NovaElevenLabs.DEFAULT_VOICE_ID, 1.0, listOf("Hello."))
                    .contains("eleven_flash_v2_5") &&
                NovaElevenLabs.jobJson("k", NovaElevenLabs.DEFAULT_VOICE_ID, 1.0, listOf("Hello."))
                    .contains("hpp4J3VqNfWAUOO0d1Us")
        )
        check(
            "seam: servingLine names ElevenLabs served from her Linux, and the no-key / no-Linux walls honestly",
            NovaElevenLabs.servingLine(keyBaked = true, linuxSetUp = true, voiceId = NovaElevenLabs.DEFAULT_VOICE_ID)
                .contains("served from her Linux") &&
                NovaElevenLabs.servingLine(keyBaked = false, linuxSetUp = true, voiceId = NovaElevenLabs.DEFAULT_VOICE_ID)
                    .contains("no other voice") &&
                NovaElevenLabs.servingLine(keyBaked = true, linuxSetUp = false, voiceId = NovaElevenLabs.DEFAULT_VOICE_ID)
                    .contains("served from there")
        )
        val elevenSrc = src("NovaElevenLabs.kt")
        check(
            "NovaElevenLabs: NO phone-direct synthesis leg (no HttpURLConnection, no API_BASE, no fun synthesize — the POST lives in nova_eleven.py)",
            !elevenSrc.contains("HttpURLConnection") && !elevenSrc.contains("API_BASE") &&
                !elevenSrc.contains("fun synthesize")
        )

        // ---------- 5. manifest: no call / wake services, no mic/camera foreground types ----------
        val manifest = File(tree, "project/AndroidManifest.xml").readText(Charsets.UTF_8)
        check(
            "manifest: no NovaCallService declaration",
            !manifest.contains("NovaCallService")
        )
        check(
            "manifest: no NovaWakeService declaration",
            !manifest.contains("NovaWakeService")
        )
        check(
            "manifest: no FOREGROUND_SERVICE_MICROPHONE and no FOREGROUND_SERVICE_CAMERA",
            !manifest.contains("FOREGROUND_SERVICE_MICROPHONE") && !manifest.contains("FOREGROUND_SERVICE_CAMERA")
        )

        // ---------- 6. Settings › Voice ----------
        val svoiceSrc = src("NovaSettingsVoice.kt")
        check(
            "Settings Voice: no platform voice list stands (no \"Speaking voice\" section, no setVoicePick declaration or call, no NovaSpeech reference)",
            !svoiceSrc.contains("section(act, inner, \"Speaking voice\")") &&
                !svoiceSrc.contains("setVoicePick") && !svoiceSrc.contains("NovaSpeech")
        )
        check(
            "Settings Voice: no barge-in row and no wake-word row (no NovaBargeIn / NovaWakeWord reference, no NovaTalkBack. code use — its name survives only in the removal comment — no Interrupt / Wake word switch label)",
            !svoiceSrc.contains("NovaBargeIn") && !svoiceSrc.contains("NovaWakeWord") &&
                !svoiceSrc.contains("NovaTalkBack.") && !svoiceSrc.contains("\"Interrupt her while she talks\"") &&
                !svoiceSrc.contains("\"Wake word")
        )
        check(
            // BUILD 94 RE-PIN (vc186 freeze, 2026-11-28;
            // RP-94-4): the shelf moved, not stripped — it
            // stands in its own Voices tab now. The strip's
            // substance (ElevenLabs only, from her Linux) is
            // unchanged; this leg pins the shelf's new home.
            "Settings Voice: no shelf stands here — the ElevenLabs shelf stands in the Voices tab (NovaSettingsVoices: FREE_VOICES rows, the pick written through pickVoice)",
            !svoiceSrc.contains("NovaElevenLabs.FREE_VOICES") && !svoiceSrc.contains("setFreeVoicePick") &&
                src("NovaSettingsVoices.kt").contains("NovaElevenLabs.FREE_VOICES") && src("NovaSettingsVoices.kt").contains("pickVoice")
        )
        check(
            "Settings Voice: the read-aloud gate remains (\"Read her messages aloud\" on NovaMessageRead.GATE_KEY)",
            svoiceSrc.contains("\"Read her messages aloud\"") && svoiceSrc.contains("NovaMessageRead.GATE_KEY")
        )
        check(
            "Settings Voice: speaking speed remains (NovaVoice.SPEED_KEY written through setSpeed / speedStep)",
            svoiceSrc.contains("NovaVoice.SPEED_KEY") && svoiceSrc.contains("setSpeed(NovaVoice.speedStep")
        )
        check(
            "Settings Voice: the ElevenLabs serving line remains (NovaElevenLabs.servingLine)",
            svoiceSrc.contains("NovaElevenLabs.servingLine(")
        )

        // ---------- 7. libs: exactly 3, no sherpa/onnx ----------
        val buildSh = File(tree, "build.sh").readText(Charsets.UTF_8)
        val operative = buildSh.lines().filter { !it.trimStart().startsWith("#") }.joinToString("\n")
        val forLine = operative.lines().firstOrNull { it.trimStart().startsWith("for so in") } ?: ""
        check(
            "build.sh allowlist: the 'for so in' line names exactly the 3 libs (conscrypt / llama / litertlm)",
            forLine.contains("libconscrypt_jni.so") && forLine.contains("libnova_llama.so") &&
                forLine.contains("liblitertlm_jni.so") &&
                forLine.removePrefix("for so in").substringBefore(";").trim().split(Regex("\\s+")).size == 3
        )
        val cpLine = operative.lines().firstOrNull { it.contains("jniLibs/arm64-v8a/libconscrypt_jni.so") } ?: ""
        check(
            "build.sh staging: the jniLibs cp line stages exactly the same 3 libs",
            cpLine.contains("libconscrypt_jni.so") && cpLine.contains("libnova_llama.so") &&
                cpLine.contains("liblitertlm_jni.so") && !cpLine.contains("sherpa") && !cpLine.contains("onnx")
        )
        check(
            "build.sh: no sherpa/onnx on any operative (non-comment) line",
            !operative.lowercase().contains("sherpa") && !operative.lowercase().contains("onnx")
        )
        check(
            "production src: no sherpa/onnx engine stands (no com.k2fsa.sherpa import, no libsherpa / libonnxruntime / sherpa-onnx token)",
            !allProd.contains("com.k2fsa.sherpa") && !allProd.contains("libsherpa") &&
                !allProd.contains("libonnxruntime") && !allProd.contains("sherpa-onnx")
        )
        val jniDir = File(tree, "project/jniLibs/arm64-v8a")
        val jniNames = jniDir.listFiles { f -> f.isFile }?.map { it.name }?.sorted() ?: emptyList()
        check(
            "jniLibs/arm64-v8a holds exactly the 3 libs of record",
            jniNames == listOf("libconscrypt_jni.so", "liblitertlm_jni.so", "libnova_llama.so")
        )
        check(
            "project/libs holds no sherpa-onnx jar",
            File(tree, "project/libs").listFiles { f -> f.name.lowercase().contains("sherpa") }?.isEmpty() != false
        )

        if (failures == 0) {
            println("VOICESTRIP FIXTURE: ALL PASS")
        } else {
            println("VOICESTRIP FIXTURE: $failures FAILURES")
            exitProcess(1)
        }
    }
}
