package com.nova.agent

import java.io.File

/**
 * MicFixFixture — host proof for the MIC FIX lane
 * (owner, 2026-11-26: "My mic is not working" → the
 * hear-her button first — "I dont have nothing for me to
 * click so I can hear her" — dictation second).
 *
 * BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185 freeze):
 * the lane report (§6) records this fixture compile-red on
 * the stripped tree, every error classified retired-with-
 * the-call — its V section pinned NovaTalkBack.beginVerdict
 * and its N section the call's stand-in naming, both cut
 * entire with the live call in build 93. This rewrite
 * re-pins the fixture to the ear that STANDS: Whisper-or-
 * none (build 93 / the voice strip is the authority for
 * every changed leg below). The mic-fix truths that survive
 * the strip are re-pinned in their new form, never weakened:
 *
 *  - the tap is ANSWERED, never swallowed — where the call
 *    tap's verdict stood, the dictation tap now stands:
 *    Whisper ready → the WAV capture road; not ready → the
 *    setup kick + the journalled mic-road state line + the
 *    honest wall note in chat. No silent dead tap, and no
 *    fall-through to any substitute ear.
 *  - a FAILED ear is NAMED, never read as a quiet room —
 *    transcribeHearClip reads NovaVoiceStack.lastHearError
 *    and names the failure (journal "dictation-ear-failed"
 *    + the plain chat note) — the mic fix's dictation
 *    read-back leg, standing in its stripped form.
 *  - what heard him is NAMED in her records — the unready
 *    leg journals NovaMicRoad.stateLine (the mic fix's
 *    state-line leg), now the 2-arg Whisper-or-none form.
 *  - the stub problem is GONE, not fixed around: the
 *    platform recognizer legs, the bridge's dictation
 *    resolver and its ERROR_CLIENT retry class, and the
 *    built-in sherpa ear are all cut — NovaBridge.
 *    startDictation (a bridge-census method) is kept and
 *    re-routed to the Whisper WAV capture road.
 *
 * Pins:
 *  V. the ear verdict — pickEar is Whisper-or-none, the
 *     Ear set is exactly {WHISPER, NONE}.
 *  N. the naming — the mic road's state lines: the grant
 *     wall, the live Whisper line, and the cannot-hear
 *     line that names the Whisper wall and the absence of
 *     any other ear; no line names a stand-in or a
 *     recognizer, because none exists.
 *  S. the wiring, at the shipped source — the cut files
 *     absent, the bridge re-route, the dictation read-back
 *     and state-line journal, and no recognizer machinery
 *     anywhere in the dictation road.
 */
object MicFixFixture {

    private var pass = 0
    private var fail = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            pass++
            println("PASS: $name")
        } else {
            fail++
            println("FAIL: $name")
        }
    }

    private fun check(name: String, cond: Boolean, detail: String) {
        if (cond) {
            pass++
            println("PASS: $name")
        } else {
            fail++
            println("FAIL: $name — $detail")
        }
    }

    // ---------- V. the ear verdict (Whisper-or-none) ----------

    private fun verdictSection() {
        check(
            "V1 the ear set is exactly {WHISPER, NONE} — no PLATFORM, no BUILTIN",
            NovaMicRoad.Ear.values().map { it.name } == listOf("WHISPER", "NONE")
        )
        check(
            "V2 Whisper ready -> WHISPER serves",
            NovaMicRoad.pickEar(true) == NovaMicRoad.Ear.WHISPER
        )
        check(
            "V3 Whisper not ready -> NONE (named, never papered over with a substitute ear)",
            NovaMicRoad.pickEar(false) == NovaMicRoad.Ear.NONE
        )
        check(
            "V4 the ask decision stands (ask once, only when missing)",
            NovaMicRoad.shouldAsk(granted = false, askedBefore = false) &&
                !NovaMicRoad.shouldAsk(granted = false, askedBefore = true) &&
                !NovaMicRoad.shouldAsk(granted = true, askedBefore = false)
        )
    }

    // ---------- N. the naming (the mic road's own lines) ----------

    private fun namingSection() {
        val noGrant = NovaMicRoad.stateLine(granted = false, earReady = true)
        val live = NovaMicRoad.stateLine(granted = true, earReady = true)
        val noEar = NovaMicRoad.stateLine(granted = true, earReady = false)
        check(
            "N1 no grant -> the line names the missing permission",
            noGrant.contains("microphone permission is not granted")
        )
        check(
            "N2 Whisper ready -> the line names her own ear, Whisper in her Linux",
            live.contains("Whisper") && live.contains("my own ear")
        )
        check(
            "N3 Whisper not ready -> the line says she cannot hear and names the true wall",
            noEar.contains("cannot hear") && noEar.contains("not set up yet")
        )
        check(
            "N4 the cannot-hear line names the absence of any other ear",
            noEar.contains("no other ear")
        )
        check(
            "N5 no line names a stand-in or a recognizer — none exists to name",
            !noGrant.contains("stand-in") && !live.contains("stand-in") && !noEar.contains("stand-in") &&
                !noEar.contains("recognizer")
        )
        check(
            "N6 the lines are plain and speakable (non-blank, one breath each)",
            noGrant.isNotBlank() && live.isNotBlank() && noEar.isNotBlank() &&
                noGrant.length <= 260 && live.length <= 260 && noEar.length <= 260
        )
        check(
            "N7 the blocked line names the missing grant plainly (the road's standing pattern)",
            NovaMicRoad.callBlockedLine().contains("microphone permission isn't granted")
        )
    }

    // ---------- S. the wiring, at the shipped source ----------

    private fun sourceSection(args: Array<String>) {
        val lane = File(args.getOrElse(1) { "." })
        val srcDir = File(lane, "project/src/com/nova/agent")
        fun src(name: String) = File(srcDir, name).let { if (it.isFile) it.readText(Charsets.UTF_8) else "" }
        val bridge = src("NovaBridge.java")
        val act = src("NovaMainActivity.kt")

        check(
            "S1 the live call is absent entire (NovaTalkBack.kt does not stand)",
            !File(srcDir, "NovaTalkBack.kt").exists() && !File(srcDir, "NovaTalkBack.java").exists()
        )
        check(
            "S2 the built-in sherpa ear is absent (NovaBuiltInEar.kt does not stand)",
            !File(srcDir, "NovaBuiltInEar.kt").exists()
        )
        check(
            "S3 the platform speech engine is absent (NovaSpeech.kt does not stand)",
            !File(srcDir, "NovaSpeech.kt").exists()
        )
        check(
            "S4 the bridge's dictation door is re-routed to the Whisper WAV capture road",
            bridge.contains("return startHearRecording();"),
            "NovaBridge.startDictation must ride startHearRecording (the census method, re-routed)"
        )
        check(
            "S5 the bridge carries no recognizer road (no resolver, no SpeechRecognizer, no ERROR_CLIENT retry class)",
            !bridge.contains("resolveDictationService") && !bridge.contains("SpeechRecognizer") &&
                !bridge.contains("ERROR_CLIENT"),
            "the platform recognizer legs are cut with the call — nothing of them stands in the bridge"
        )
        check(
            "S6 the dictation road reads the hear leg's failure word before naming the miss",
            act.contains("NovaVoiceStack.lastHearError(applicationContext)") &&
                act.contains("\"dictation-ear-failed\"") &&
                act.contains("My own ear failed that time"),
            "transcribeHearClip must name a failed ear (journal + plain note); there is no fallback ear after it"
        )
        check(
            "S7 the unready dictation leg journals the mic road's honest state line",
            act.contains("NovaMicRoad.stateLine(granted, earReady = false)") &&
                act.contains("\"mic-road\""),
            "startDictationRouted must journal NovaMicRoad.stateLine when Whisper cannot serve the tap"
        )
        check(
            "S8 the unready tap kicks the Whisper setup herself (no once-ever flag, no substitute ear)",
            act.contains("NovaVoiceStack.ensureSetupKicked(applicationContext, \"a dictation tap\")") &&
                !act.contains("hearSetupKicked") && !act.contains("startDictationAudible"),
            "kickHearSetupOnce rides ensureSetupKicked; the recognizer fallback door is deleted entire"
        )
        check(
            "S9 the dictation road carries no recognizer and no built-in ear reference",
            !act.contains("SpeechRecognizer") && !act.contains("NovaBuiltInEar"),
            "startDictationRouted / transcribeHearClip are Whisper-or-none at the shipped source"
        )
        check(
            "S10 the ready tap records through the bridge's hear road (the Whisper WAV capture)",
            act.contains("startHearRecording()") && act.contains("NovaVoiceStack.transcribe(applicationContext"),
            "a ready tap captures a WAV and transcribes it through the one stack road"
        )
    }

    @JvmStatic
    fun main(args: Array<String>) {
        verdictSection()
        namingSection()
        sourceSection(args)
        println("MicFixFixture: $pass passed, $fail failed")
        if (fail > 0) kotlin.system.exitProcess(1)
    }
}
