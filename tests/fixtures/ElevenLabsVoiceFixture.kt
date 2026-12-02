package com.nova.agent

import java.io.File

/**
 * ElevenLabsVoiceFixture — host proof for the ELEVENLABS
 * VOICE lane (owner order, 2026-11-26 06:29 EST: "Ship it
 * now" — the held voice build, shipped).
 *
 * The shipped road before this lane: the talk-back call
 * spoke through her Linux stack (Chatterbox) when it
 * reported ready, else the phone's own speech engine —
 * the stand-in she was heard in on device (Episode 36/37:
 * the robotic voice, with a wrong Linux reason spoken for
 * it). Her real voice — ElevenLabs, Monique — stood as
 * the held last build.
 *
 * The lane: ElevenLabs becomes the DEFAULT speak engine
 * (NovaElevenLabs): the pick + Monique's voice id as the
 * defaults, owner-changeable in the Providers tab's Voice
 * section (the serving engine named, the real voice id
 * shown and typed-edit); the key baked through the
 * standing channel (NOVA_BAKED_KEY_ELEVENLABS -> the
 * generated "elevenlabs" slot, NovaBakedKeys the one
 * reader — no value in the tree, ever); the speak door's
 * walk (ElevenLabs -> her Linux voice -> the phone's
 * engine as the named stand-in); sentence-chunk synthesis
 * so a call never waits on a whole answer; a failure
 * never swallowed (journalled with its raw word, the
 * breaker holding the dead road for a minute, the
 * stand-in named once per call at takeover and at connect
 * with the TRUE reason for the pick).
 *
 * VOICE-FREE LANE (2026-11-26): the default voice moved
 * from Monique to Bella — see the RE-PIN note at E3. The
 * road's shape is unchanged (same pick, same model, same
 * stand-in discipline); only the voice of record moved,
 * because ElevenLabs refuses library voices via the API
 * on the owner's free-tier account and Bella, a premade
 * voice, serves there. The lane also lands the FREE
 * SHELF (owner, 2026-11-26 22:50 EST: "I want all the
 * free ones they have a lot of them"): all 21 premade
 * voices verified live on his account stand selectable
 * by name on Settings › Voice (the S section pins the
 * shelf as a set), Bella the standing default among
 * them, the pick persisting through the road's standing
 * voice-id store.
 *
 * BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185 freeze):
 * the lane report (§6) records this fixture compile-red on
 * the stripped tree, every error classified retired-with-
 * the-call — the §R expected-server table, the §N stand-in
 * naming (NovaTalkBack.standInNote / speakStandInToName),
 * the pick machinery (pickOf / ENGINE_LINUX / ENGINE_PHONE)
 * and the old 4-arg servingLine are all GONE: the speaker
 * is ElevenLabs ONLY, synthesized from her Linux via
 * assets/voice-stack/nova_eleven.py (the phone-direct
 * HttpURLConnection leg, SpeakServer/expectedServer, is
 * deleted entire). The changed legs re-pin to that shape
 * (build 93 / the voice strip is the authority): §R pins
 * the absence of the server table + the Linux leg's own
 * seams (elevenCommand / jobJson / parseElevenOut); §N
 * pins the honest-failure naming that replaced the
 * stand-in naming (the serving line's walls + lastError);
 * E1/E2/E6 and S5 ride the new 3-arg servingLine and the
 * single-engine truth. The shelf (S1–S4), the chunker (C),
 * the breaker / failure word / speed / body (B) and the
 * untouched wiring legs stand byte-identical.
 *
 * Pins:
 *  E. the engine pick + voice id defaults (Bella since
 *     the voice-free lane, 2026-11-26; Monique before).
 *  S. the free shelf: exactly the 21 verified premade
 *     voices as a set, Bella the default among them,
 *     no library voice on it, every id resolving to its
 *     plain name, the serving line naming a shelf pick.
 *  R. the expected-server truth table.
 *  N. the stand-in naming (connect note + takeover seam):
 *     named when the stand-in serves, never when
 *     ElevenLabs serves, the true reason per pick, his
 *     own phone pick never named.
 *  C. the sentence chunker.
 *  B. the breaker, the failure word, the speed map, the
 *     request body.
 *  W. the wiring, at the shipped source.
 */
object ElevenLabsVoiceFixture {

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

    private fun rec(hear: Boolean, speak: Boolean) = NovaVoiceStack.StackRecord(
        installed = true, hearReady = hear, speakReady = speak,
        speakEngine = if (speak) NovaVoiceStack.SpeakEngine.CHATTERBOX_NANO else NovaVoiceStack.SpeakEngine.NONE,
        hearModel = "", note = ""
    )

    // ---------- E. the defaults ----------

    private fun defaultsSection(root: File) {
        // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
        // freeze): the engine PICK is gone — ElevenLabs is
        // not the default among engines, it is the ONLY
        // engine. E1/E2 re-pin to that truth: the one engine
        // constant stands, and no pick machinery (pickOf,
        // ENGINE_LINUX, ENGINE_PHONE) stands in the source
        // (build 93 / the voice strip is the authority).
        check(
            "E1 ElevenLabs is the one engine (ENGINE_ELEVENLABS is the road's only engine name)",
            NovaElevenLabs.ENGINE_ELEVENLABS == "elevenlabs"
        )
        val elSrc = read(root, "project/src/com/nova/agent/NovaElevenLabs.kt")
        check(
            "E2 no engine pick stands (no pickOf, no ENGINE_LINUX / ENGINE_PHONE in NovaElevenLabs)",
            elSrc.isNotEmpty() && !elSrc.contains("fun pickOf") &&
                !elSrc.contains("ENGINE_LINUX") && !elSrc.contains("ENGINE_PHONE"),
            "the pick machinery is cut in build 93 — ElevenLabs-via-Linux is the only road"
        )
        // RE-PIN (voice-free lane, 2026-11-26): the default
        // voice was Monique's (gYGXjks6FzTWwNQ6X7hC) until
        // ElevenLabs refused her via the API on the owner's
        // free-tier account (HTTP 402 paid_plan_required —
        // a library voice; Episode 42, root-caused
        // 2026-11-26 22:25 EST). The owner chose the free
        // road (2026-11-26 22:31 EST: "Switch her to a free
        // voice instead"); Sarah, a premade voice, was
        // proven live on his account the same night
        // (HTTP 200, real audio) and stood as the interim
        // pick until the owner listened to the samples
        // and picked Callum (2026-11-26 22:48 EST), also
        // premade and verified HTTP 200 on his account;
        // his standing choice then settled on Bella
        // (2026-11-26 22:55 EST), premade, verified the
        // same way. E3/E4 re-pin to Bella; E6 is the new
        // drift guard.
        check(
            "E3 the default voice id is Bella's, of record",
            NovaElevenLabs.DEFAULT_VOICE_ID == "hpp4J3VqNfWAUOO0d1Us" &&
                NovaElevenLabs.DEFAULT_VOICE_NAME == "Bella"
        )
        check(
            "E4 no stored voice id (or a blank one) -> Bella's id; a stored id stands",
            NovaElevenLabs.voiceIdOf(null) == NovaElevenLabs.DEFAULT_VOICE_ID &&
                NovaElevenLabs.voiceIdOf("   ") == NovaElevenLabs.DEFAULT_VOICE_ID &&
                NovaElevenLabs.voiceIdOf("someOtherVoice1") == "someOtherVoice1"
        )
        check(
            "E6 DRIFT GUARD (voice-free lane, 2026-11-26): the default voice id stands pinned to Bella's premade id, and the serving line names Bella",
            NovaElevenLabs.DEFAULT_VOICE_ID == "hpp4J3VqNfWAUOO0d1Us" &&
                NovaElevenLabs.DEFAULT_VOICE_ID != "gYGXjks6FzTWwNQ6X7hC" &&
                // BUILD 93 VOICE-STRIP REWRITE (2026-11-27,
                // vc185 freeze): servingLine is the new 3-arg
                // form (keyBaked, linuxSetUp, voiceId).
                NovaElevenLabs.servingLine(
                    true, true, NovaElevenLabs.DEFAULT_VOICE_ID
                ).contains("Bella")
        )
        check(
            "E5 the baked slot name is the closed set's elevenlabs",
            NovaElevenLabs.SLOT == "elevenlabs"
        )
    }

    // ---------- S. the free shelf ----------

    private fun shelfSection() {
        // The 21 of record (owner, 2026-11-26 22:50 EST:
        // "I want all the free ones") — every premade voice
        // verified live on his free-tier account that night
        // (HTTP 200, real audio). Pinned as a SET so the
        // shelf cannot silently drift in either direction.
        val ofRecord = setOf(
            "CwhRBWXzGAHq8TQ4Fs17", "EXAVITQu4vr4xnSDxMaL", "FGY2WhTYpPnrIDTdsKH5",
            "IKne3meq5aSn9XLyUdCD", "JBFqnCBsd6RMkjVDRZzb", "N2lVS1w4EtoT3dr4eOWO",
            "SAz9YHcvj6GT2YYXdXww", "SOYHLrjzK2X1ezoPC6cr", "TX3LPaxmHKxFdv7VOQHJ",
            "Xb7hH8MSUJpSbSDYk0k2", "XrExE9yKIg1WjnnlVkGX", "bIHbv24MWmeRgasZH58o",
            "cgSgspJ2msm6clMCkdW9", "cjVigY5qzO86Huf0OWal", "hpp4J3VqNfWAUOO0d1Us",
            "iP95p4xoKVk53GoZ742B", "nPczCjzI2devNBz1zQrb", "onwK4e9ZLuTAKqWW03F9",
            "pFZP5JQG7iQjIQuC4Bku", "pNInz6obpgDQGcFmaJgB", "pqHfZKP75CvOlQylNhV4"
        )
        check(
            "S1 the shelf stands at exactly the 21 verified free voices, as a set",
            NovaElevenLabs.FREE_VOICES.map { it.id }.toSet() == ofRecord &&
                NovaElevenLabs.FREE_VOICES.size == 21
        )
        check(
            "S2 every shelf id is distinct and carries a plain name",
            NovaElevenLabs.FREE_VOICES.map { it.id }.distinct().size == 21 &&
                NovaElevenLabs.FREE_VOICES.all { it.name.isNotBlank() }
        )
        check(
            "S3 the default (Bella) stands on the shelf; no library voice does (Monique is out)",
            NovaElevenLabs.isFreeVoice(NovaElevenLabs.DEFAULT_VOICE_ID) &&
                !NovaElevenLabs.isFreeVoice("gYGXjks6FzTWwNQ6X7hC")
        )
        check(
            "S4 every shelf id resolves to its plain name; an unknown id resolves to none",
            NovaElevenLabs.FREE_VOICES.all { NovaElevenLabs.freeVoiceName(it.id) == it.name } &&
                NovaElevenLabs.freeVoiceName("noSuchVoice0000") == null
        )
        check(
            // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
            // freeze): the new 3-arg servingLine (keyBaked,
            // linuxSetUp, voiceId) — the intent stands.
            "S5 the serving line names a shelf pick by its plain name (Sarah, not the default)",
            NovaElevenLabs.servingLine(
                true, true, "EXAVITQu4vr4xnSDxMaL"
            ).contains("Sarah")
        )
    }

    // ---------- R. the server — ElevenLabs via her Linux only ----------
    // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
    // freeze): the expected-server truth table is GONE with
    // the machinery it pinned (SpeakServer / expectedServer
    // / the phone-direct HttpURLConnection synthesis leg).
    // §R re-pins to the one server road that stands: a Linux
    // job (nova_eleven.py) makes the ElevenLabs call; the
    // phone side carries the job seams — elevenCommand,
    // jobJson, parseElevenOut — and NO direct leg (build 93
    // / the voice strip is the authority).

    private fun serverSection(root: File) {
        val el = read(root, "project/src/com/nova/agent/NovaElevenLabs.kt")
        check(
            "R1 no server table stands (no SpeakServer, no expectedServer in NovaElevenLabs)",
            el.isNotEmpty() && !el.contains("SpeakServer") && !el.contains("expectedServer")
        )
        check(
            "R2 no phone-direct synthesis leg stands (no HttpURLConnection, no API_BASE, no fun synthesize)",
            !el.contains("HttpURLConnection") && !el.contains("API_BASE") && !el.contains("fun synthesize")
        )
        check(
            "R3 the Linux leg is the road (elevenCommand runs nova_eleven.py over the job files)",
            NovaElevenLabs.elevenCommand() ==
                "python3 nova-voice/nova_eleven.py nova-voice/eleven-in.json nova-voice/eleven-out.json"
        )
        val job = NovaElevenLabs.jobJson("KEY", NovaElevenLabs.DEFAULT_VOICE_ID, 1.0, listOf("Hello.", "World."))
        check(
            "R4 the job file carries the key (transient), the voice, the flash model, the speed and ALL chunks in one job",
            job.contains("\"api_key\":\"KEY\"") && job.contains("hpp4J3VqNfWAUOO0d1Us") &&
                job.contains("eleven_flash_v2_5") && job.contains("\"Hello.\"") && job.contains("\"World.\""),
            "job: $job"
        )
        val (files, err) = NovaElevenLabs.parseElevenOut("""{"files":["eleven-out-0.mp3","eleven-out-1.mp3"],"error":""}""")
        check(
            "R5 a clean manifest reads back its chunk files in order, with no error",
            files == listOf("eleven-out-0.mp3", "eleven-out-1.mp3") && err == null
        )
        val (noFiles, legErr) = NovaElevenLabs.parseElevenOut("""{"files":[],"error":"HTTP 401"}""")
        check(
            "R6 a failed leg's error word reads back and no files stand",
            noFiles.isEmpty() && legErr == "HTTP 401"
        )
        check(
            "R7 a missing manifest is a named failure, never a silent success",
            NovaElevenLabs.parseElevenOut(null).second != null &&
                NovaElevenLabs.parseElevenOut("not json").second != null
        )
        val script = read(root, "project/assets/voice-stack/nova_eleven.py")
        check(
            "R8 the Linux script makes the ElevenLabs call itself and deletes the key-bearing job file on read",
            script.contains("api.elevenlabs.io") && script.contains("os.remove(job_path)"),
            "nova_eleven.py must POST to api.elevenlabs.io and remove eleven-in.json immediately on read"
        )
    }

    // ---------- N. the naming — honest failure, no stand-in to name ----------
    // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
    // freeze): the stand-in naming is GONE with the stand-in
    // — there is no substitute voice to name. What the §N
    // legs pinned (a serving truth named plainly, with the
    // true reason, and a failure never swallowed) now reads
    // on the serving line's walls and on lastError: when
    // ElevenLabs cannot serve, the line says so and says
    // there is no other voice (build 93 / the voice strip
    // is the authority).

    private fun namingSection(root: File) {
        val id = NovaElevenLabs.DEFAULT_VOICE_ID
        check(
            "N1 serving -> the line names ElevenLabs served from her Linux, her real and only voice",
            NovaElevenLabs.servingLine(true, true, id).let {
                it.contains("served from her Linux") && it.contains("real voice") && it.contains("only voice")
            }
        )
        check(
            "N2 no key in build -> the wall is named, and the line says there is no other voice",
            NovaElevenLabs.servingLine(false, true, id).contains("no other voice")
        )
        check(
            "N3 her Linux not set up -> the wall is named as the serving place (served from there)",
            NovaElevenLabs.servingLine(true, false, id).contains("served from there")
        )
        check(
            "N4 no line ever names a stand-in, a phone engine, or a Linux-voice pick — none exists",
            listOf(
                NovaElevenLabs.servingLine(true, true, id),
                NovaElevenLabs.servingLine(false, true, id),
                NovaElevenLabs.servingLine(true, false, id)
            ).none { it.contains("stand-in") || it.contains("phone's speech engine") || it.contains("Chatterbox") }
        )
        val el = read(root, "project/src/com/nova/agent/NovaElevenLabs.kt")
        check(
            "N5 a failure is named in lastError at every dead end (no key / no Linux / bridge silent)",
            el.contains("lastError = \"the ElevenLabs key is not in this build\"") &&
                el.contains("lastError = \"her Linux is not up, so her ElevenLabs voice cannot be served\"") &&
                el.contains("lastError = \"her Linux did not answer, so her ElevenLabs voice could not be served\"")
        )
        check(
            "N6 the call-side naming machinery is gone with the call (NovaTalkBack.kt does not stand)",
            !File(root, "project/src/com/nova/agent/NovaTalkBack.kt").exists()
        )
    }

    // ---------- C. the chunker ----------

    private fun chunkSection() {
        val four = NovaElevenLabs.sentenceChunks("One sentence here. A second one follows! Is this the third? Yes, the fourth.")
        check("C1 sentences split in order, wording preserved",
            four.size == 4 && four.joinToString(" ") == "One sentence here. A second one follows! Is this the third? Yes, the fourth.",
            "got $four")
        val merged = NovaElevenLabs.sentenceChunks("Hi. This is a much longer sentence that stands well on its own.")
        check("C2 a leading fragment stands, the long sentence is its own chunk",
            merged.size == 2 && merged[0] == "Hi." && merged[1].startsWith("This is"),
            "got $merged")
        val joined = NovaElevenLabs.sentenceChunks("Short. Tiny. This sentence is long enough to carry the small ones before it home.")
        check("C3 a tiny middle fragment merges into the chunk before it",
            joined.size == 2 && joined[0] == "Short. Tiny." && joined[1].startsWith("This sentence"),
            "got $joined")
        val longText = ("word ".repeat(160)).trim() + "."
        val capped = NovaElevenLabs.sentenceChunks(longText)
        check("C4 a very long sentence is capped at word boundaries, nothing lost",
            capped.size >= 2 && capped.all { it.length <= NovaElevenLabs.MAX_CHUNK_CHARS } &&
                capped.joinToString(" ").replace("  ", " ") == longText,
            "sizes ${capped.map { it.length }}")
        check("C5 blank text -> no chunks",
            NovaElevenLabs.sentenceChunks("   ").isEmpty() && NovaElevenLabs.sentenceChunks("").isEmpty())
        check("C6 a single short sentence is one chunk, whole",
            NovaElevenLabs.sentenceChunks("Just this one.") == listOf("Just this one."))
    }

    // ---------- B. breaker / failure word / speed / body ----------

    private fun breakerSection() {
        check("B1 the breaker holds inside the window and opens after it",
            NovaElevenLabs.breakerOpen(1_000L, 1_000L + 59_999L) &&
                !NovaElevenLabs.breakerOpen(1_000L, 1_000L + 60_000L) &&
                !NovaElevenLabs.breakerOpen(0L, 1_000L))
        check("B2 the failure word: the HTTP status when the service answered",
            NovaElevenLabs.failureWord(401, null) == "HTTP 401" &&
                NovaElevenLabs.failureWord(500, null) == "HTTP 500")
        check("B3 the failure word: the exception's name when the road failed; a plain word when neither stands",
            NovaElevenLabs.failureWord(null, RuntimeException("boom")).startsWith("RuntimeException") &&
                NovaElevenLabs.failureWord(null, null) == "no audio returned")
        check("B4 the stored speed clamps into the service's dial (0.7-1.2)",
            NovaElevenLabs.speedFor(2.0) == 1.2 && NovaElevenLabs.speedFor(0.5) == 0.7 &&
                NovaElevenLabs.speedFor(1.0) == 1.0)
        val body = NovaElevenLabs.requestBody("Hello there.", 1.0)
        check("B5 the request body carries the chunk, the flash model and the speed",
            // org.json renders the whole-valued double 1.0 as 1 —
            // the pin reads the rendered form.
            body.contains("Hello there.") && body.contains("eleven_flash_v2_5") && body.contains("\"speed\":1"),
            "body: $body")
        check("B6 the model of record is the low-latency flash form",
            NovaElevenLabs.MODEL_ID == "eleven_flash_v2_5")
    }

    // ---------- W. the wiring at the source ----------

    private fun read(root: File, rel: String): String =
        try {
            File(root, rel).readText()
        } catch (e: Exception) {
            ""
        }

    private fun wiringSection(root: File) {
        val src = "project/src/com/nova/agent"
        val el = read(root, "$src/NovaElevenLabs.kt")
        // RE-PIN (voice-free lane, 2026-11-26): W1 pins the
        // serving default's id — Bella's now (see E3's note).
        // Monique's id still stands in the source, worded
        // as the paid-plan upgrade path only.
        check("W1 NovaElevenLabs stands, with Bella's id + the flash model of record",
            el.contains("hpp4J3VqNfWAUOO0d1Us") && el.contains("eleven_flash_v2_5"))
        check("W2 the key is read through the one baked reader, at speak time",
            el.contains("NovaBakedKeys.keyFor(SLOT)"))
        check("W3 no key-shaped literal stands in the ElevenLabs source",
            el.isNotEmpty() && !el.contains("sk_"))
        val stack = read(root, "$src/NovaVoiceStack.kt")
        // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
        // freeze): W4/W6/W7/W8 pinned the speak door's walk
        // and the call's naming/script — all cut. They
        // re-pin to the stripped door and the call's absence
        // (build 93 / the voice strip is the authority).
        check("W4 the speak door serves ElevenLabs only and returns elevenlabs (no walk, no fallback)",
            stack.contains("NovaElevenLabs.speak(ctx, stripTags(text))") && stack.contains("\"elevenlabs\""))
        check("W5 the rendered-file player door stands (hang-up stop covers every engine)",
            stack.contains("fun playRendered"))
        val talk = read(root, "$src/NovaTalkBack.kt")
        check("W6 the connect note is gone with the call (no standInNote stands anywhere in NovaElevenLabs or the stack)",
            talk.isEmpty() && !el.contains("standInNote") && !stack.contains("standInNote"))
        check("W7 the takeover naming is gone with the stand-in (no speakStandInToName / call-standin-speaking in the shipped source)",
            !el.contains("speakStandInToName") && !stack.contains("call-standin-speaking"))
        check("W8 the first-time script is gone with the call (its text stands nowhere in NovaElevenLabs)",
            !el.contains("Hi, this is Nova. I see you called me"))
        val baked = read(root, "$src/NovaBakedKeys.kt")
        check("W9 the closed baked slot set carries elevenlabs",
            baked.contains("\"elevenlabs\""))
        val build = read(root, "build.sh")
        check("W10 build.sh bakes the elevenlabs slot from the environment, value never in the tree",
            build.contains("NOVA_BAKED_KEY_ELEVENLABS") &&
                build.contains("emit(\"elevenlabs\", \"NOVA_BAKED_KEY_ELEVENLABS\")"))
        val picker = read(root, "$src/NovaSettingsPicker.kt")
        check("W11 the tab's Voice section carries the speaking block (serving line + typed voice-id edit)",
            picker.contains("speakVoiceBlock") && picker.contains("Use this voice id") &&
                picker.contains("NovaElevenLabs.servingLine"))
        val settingsVoice = read(root, "$src/NovaSettingsVoice.kt")
        check("W12 the Settings Voice page names the serving engine in its talk-back section",
            settingsVoice.contains("NovaElevenLabs.servingLine"))
        val voiceDoc = read(root, "project/assets/docs/product/voice.md")
        // RE-PIN (voice-free lane, 2026-11-26): the voice
        // document names the serving voice — Bella now.
        check("W13 her voice document states the ElevenLabs truth (Bella, the named stand-in)",
            voiceDoc.contains("ElevenLabs") && voiceDoc.contains("Bella"))
        val failureJournal = el.contains("speak-elevenlabs-failed")
        check(
            // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
            // freeze): the journal leg re-pins to the Linux
            // road's form — the manifest's error word lands in
            // lastError and is journalled word-only through
            // journalFailure (the old phone-direct leg's
            // "lastError = failureWord" assignment is cut with
            // that leg; failureWord itself stands, pinned in B).
            "W14 an ElevenLabs failure is journalled with its word, never swallowed",
            failureJournal && el.contains("journalFailure(lastError ?: \"no audio returned\")") &&
                el.contains("lastError = error ?: \"no audio returned\""))
        // Voice-free lane (2026-11-26): the shelf's Settings
        // wiring — the Voice page lists the shelf and its
        // tap writes the road's standing voice-id store.
        // BUILD 94 RE-PIN (vc186 freeze, 2026-11-28; RP-94-3):
        // the shelf moved to its own Voices tab — the list +
        // the standing store write stand in NovaSettingsVoices
        // (pickVoice), and the Voice page no longer carries
        // the shelf. The leg's claim (the shelf stands in
        // Settings, its tap writes the voice-id store) holds.
        val settingsVoices = read(root, "$src/NovaSettingsVoices.kt")
        check("W15 the Voices tab carries the free shelf (list + the standing store write)",
            settingsVoices.contains("NovaElevenLabs.FREE_VOICES") &&
                settingsVoices.contains("pickVoice") &&
                settingsVoices.contains("NovaElevenLabs.VOICE_ID_KEY") &&
                !settingsVoice.contains("NovaElevenLabs.FREE_VOICES"))
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args.getOrElse(1) { "." })
        defaultsSection(root)
        shelfSection()
        serverSection(root)
        namingSection(root)
        chunkSection()
        breakerSection()
        wiringSection(root)
        println("ElevenLabsVoiceFixture: $pass passed, $fail failed")
        if (fail > 0) kotlin.system.exitProcess(1)
    }
}
