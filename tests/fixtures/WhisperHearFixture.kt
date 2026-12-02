package com.nova.agent

import java.io.File

/**
 * WhisperHearFixture — host proof for the WHISPER / MIC FIX
 * lane (owner's word 2026-11-25: "Put it on it now" /
 * "fix my mic"), on the frozen vc164 base. Whisper is her
 * hearing for the talk-back call (pinned 2026-11-22), proved
 * in the workshop (Q1) but never live on his phone. Root
 * causes, from the shipped source:
 *
 *  (1) THE FATAL ONE — the hearing bridge ran the SYSTEM
 *      python3, but the setup leg installs the pinned
 *      packages (faster-whisper) into the stack's venv only
 *      (~/nova-voice/venv). nova_hear.py caught the
 *      ImportError and wrote {"text": ""} — read as "no
 *      hearing" — so even a completed setup heard nothing
 *      through Whisper, and with hearReady=true the
 *      recognizer stand-in was never used either: total
 *      in-call silence. The Q1 workshop proof ran the stack
 *      through venv/bin/python explicitly; the shipped
 *      bridge did not.
 *  (2) THE SETUP TRIGGER — deployAndSetup was called only
 *      from a Settings button (a user task) and from a
 *      dictation tap's ONCE-EVER kick (a settings flag
 *      stamped before the attempt, never retried). The
 *      talk-back call itself never kicked it. On his phone
 *      the readiness record never landed hearReady.
 *  (3) THE STALE SNAPSHOT — the call read the record once
 *      at connect and branched on it all call; a setup
 *      landing mid-call never took over in that call.
 *  (4) THE SILENT FAILURE — nova_hear.py flattened a leg
 *      failure and no-speech into the same {"text": ""};
 *      a broken ear was indistinguishable from a quiet
 *      room, and nothing named it.
 *
 * The fix (hearing road only; speaking untouched):
 * NovaVoiceStack.hearCommand runs the stack venv's python
 * when the venv stands (system python3 the fallback), and
 * transcribe deletes the stale result file before a run so
 * the read-back is that run's own. NovaVoiceStack.
 * ensureSetupKicked + shouldKickSetup: she kicks her own
 * setup from first use (a call connecting, a dictation tap)
 * under a 6-hour retry window — a landed kick never
 * re-kicks, a failed kick is retried by a later first use,
 * never left as a one-time flag. NovaTalkBack's hear leg
 * reads the record FRESH every cycle, and a leg failure —
 * carried by nova_hear.py's new "error" word, read back
 * through parseHearError / lastHearError — is named ONCE
 * per call in plain words (the raw word goes to the
 * journal). G1 (standInNote) and G2 stand untouched.
 *
 * Pins:
 *  C. the bridge command — the venv interpreter when the
 *     venv stands, the system python only as fallback; the
 *     script and the in/out files named the same either way.
 *  E. the result grammar — a failed leg's error word reads
 *     back; no-speech and clean runs carry none; a failure
 *     never becomes an invented transcript.
 *  K. the kick truth table — ready never kicks; unready
 *     kicks when never kicked or past the window, and not
 *     inside it; the speaking leg's state is irrelevant.
 *  G. G1 honesty — the stand-in note is null when the stack
 *     is fully ready: the real ear is never announced as a
 *     stand-in (the other three cases are pinned by
 *     VoiceCallRestoreFixture and are not re-pinned here).
 *  N. the failure naming — the truth table (Whisper road +
 *     a real error + not yet named) and the plain line
 *     itself: it says she can't hear, and it never carries
 *     the raw error word.
 *  S. the wiring, at the shipped source — the bridge call
 *     site, the stale-result delete, the kick doors (call +
 *     dictation, the once-ever flag gone), the fresh read,
 *     the naming block, and nova_hear.py's error word.
 *
 * MIC FIX LANE ADDENDUM (2026-11-27, owner's engine call
 * "I need the whisper"): a fifth root cause, downstream of
 * every one above —
 *
 *  (5) THE WRONG WITNESSES — NovaVoiceStack.runBridge
 *      submits its command as a TERM job (submitTermCommand;
 *      the term script writes nova-term-<id>.status/.log)
 *      but polled it with NovaLinux.pollJob, the BUILD-job
 *      poll (nova-build-<id>.status/.log — files a term job
 *      never writes). The term job's recorded process
 *      result, read through the build classifier, is
 *      BUILD_EMPTY on exit 0 (no DONE line, no APK name) —
 *      never BUILD_OK — so runBridge waited out its whole
 *      bound and returned null on EVERY run: transcribe
 *      never read hear-out.json, and speakLinux never
 *      played its WAV, even with her Linux READY and the
 *      model downloaded. The fix: runBridge polls
 *      NovaLinux.pollTerm and maps TermState (OK -> the
 *      term log tail; FAILED/KILLED -> null); the hear
 *      bound rises 60 s -> 120 s (the model loads per call;
 *      the speak leg already allows 120 s). The same lane
 *      adds the call's ear-service record: once per call
 *      the listen loop journals which ear is serving
 *      (NovaTalkBack.earServingLine — Whisper by model, or
 *      the recognizer named as the stand-in).
 *
 *  B. the bridge poll — the witness that the old poll
 *     could never read a term success (classifyJob over a
 *     term job's witnesses is BUILD_EMPTY), the term
 *     classifier's truth over the same witnesses (DONE
 *     exit 0 -> OK; a recorded exit 0 -> OK; DONE exit 1
 *     -> FAILED), the witness names' separation, the
 *     composed term script's DONE landing in the term
 *     status file, the ear-service lines, and the wiring
 *     at the shipped source (the term poll, the 120 s
 *     hear bound, the once-per-call record).
 *
 *  R. the ring (owner's order, 2026-11-27 03:00 EST) —
 *     the pure seam (the ring belongs to RINGING alone),
 *     the journal line naming the sound's source, and the
 *     wiring at the shipped source: started at the call's
 *     opening, stopped before her first speech, at the
 *     listen loop's start, and at hang-up; the phone's
 *     ring tone road (ToneGenerator, ring stream).
 *
 * BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185 freeze):
 * the lane report (§6) records this fixture compile-red on
 * the stripped tree, every error classified retired-with-
 * the-call. The Whisper road itself STANDS entire — the
 * bridge command (C), the result grammar (E), the kick
 * truth table (K), the bridge-poll witnesses (B1–B6, B9,
 * B10) and the stack wiring (S1–S3, S5, S6, S11, S12) are
 * byte-identical below. The legs that pinned CALL machinery
 * are re-pinned to the new reality (build 93 / the voice
 * strip is the authority for every changed leg):
 *  G. the stand-in note's honesty now reads on the stack's
 *     own state line — a ready stack names Whisper as her
 *     ONLY ear and never names a stand-in;
 *  N. the failure naming now lives where the ear serves —
 *     dictation's transcribeHearClip read-back of
 *     lastHearError (the raw word journalled, the plain
 *     note in chat, no fallback ear);
 *  S4/S7–S10. the call's kick / fresh-read / naming /
 *     latch legs re-pin to dictation's fresh record read
 *     per tap and the call file's ABSENCE;
 *  B7/B8/B11. the ear-service record now reads on
 *     NovaMicRoad's state lines + the dictation leg's
 *     journalled "mic-road" line;
 *  R. the ring was the call's — its legs pin its ABSENCE.
 */
object WhisperHearFixture {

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

    private fun rec(hearReady: Boolean, speakReady: Boolean = false, installed: Boolean = true) =
        NovaVoiceStack.StackRecord(
            installed = installed,
            hearReady = hearReady,
            speakReady = speakReady,
            speakEngine = NovaVoiceStack.SpeakEngine.NONE,
            hearModel = if (hearReady) "faster-whisper small (local)" else "",
            note = ""
        )

    // ---------- C. the bridge command ----------

    private fun commandSection() {
        check(
            "C1 the venv stands -> the venv python is the interpreter",
            NovaVoiceStack.hearPython(true) == "nova-voice/venv/bin/python"
        )
        check(
            "C2 no venv -> the system python is the fallback",
            NovaVoiceStack.hearPython(false) == "python3"
        )
        check(
            "C3 the bridge command on the venv road, whole",
            NovaVoiceStack.hearCommand(true) ==
                "nova-voice/venv/bin/python nova-voice/nova_hear.py nova-voice/hear-in.wav nova-voice/hear-out.json"
        )
        check(
            "C4 the bridge command on the fallback road, whole",
            NovaVoiceStack.hearCommand(false) ==
                "python3 nova-voice/nova_hear.py nova-voice/hear-in.wav nova-voice/hear-out.json"
        )
        check(
            "C5 both roads name the same hearing script",
            NovaVoiceStack.hearCommand(true).contains("nova_hear.py") &&
                NovaVoiceStack.hearCommand(false).contains("nova_hear.py")
        )
    }

    // ---------- E. the result grammar ----------

    private fun grammarSection() {
        check(
            "E1 a failed leg's error word reads back",
            NovaVoiceStack.parseHearError("""{"text":"","error":"No module named 'faster_whisper'"}""") ==
                "No module named 'faster_whisper'"
        )
        check(
            "E2 a clean transcript carries no error",
            NovaVoiceStack.parseHearError("""{"text":"hello nova","error":""}""") == null
        )
        check(
            "E3 no speech (empty text, empty error) carries no error",
            NovaVoiceStack.parseHearError("""{"text":"","error":""}""") == null
        )
        check(
            "E4 a pre-fix result (no error field at all) carries no error",
            NovaVoiceStack.parseHearError("""{"text":""}""") == null
        )
        check(
            "E5 a blank error word is no error",
            NovaVoiceStack.parseHearError("""{"text":"","error":"   "}""") == null
        )
        check("E6 null JSON carries no error", NovaVoiceStack.parseHearError(null) == null)
        check("E7 garbage carries no error", NovaVoiceStack.parseHearError("not json") == null)
        check(
            "E8 a failure never becomes an invented transcript",
            NovaVoiceStack.parseTranscript("""{"text":"","error":"boom"}""") == null
        )
        check(
            "E9 a real transcript still reads beside the error field",
            NovaVoiceStack.parseTranscript("""{"text":"hi there","error":""}""") == "hi there"
        )
    }

    // ---------- K. the kick truth table ----------

    private fun kickSection() {
        val now = 10_000_000_000L
        val window = NovaVoiceStack.SETUP_RETRY_WINDOW_MS
        check(
            "K1 ready never kicks (never kicked)",
            !NovaVoiceStack.shouldKickSetup(rec(hearReady = true), 0L, now)
        )
        check(
            "K2 ready never kicks (stale kick standing)",
            !NovaVoiceStack.shouldKickSetup(rec(hearReady = true), now - window - 1L, now)
        )
        check(
            "K3 unready + never kicked -> she kicks",
            NovaVoiceStack.shouldKickSetup(rec(hearReady = false), 0L, now)
        )
        check(
            "K4 unready + a kick inside the window -> no second kick",
            !NovaVoiceStack.shouldKickSetup(rec(hearReady = false), now - window / 2, now)
        )
        check(
            "K5 unready + a kick at the window's edge -> she kicks again",
            NovaVoiceStack.shouldKickSetup(rec(hearReady = false), now - window, now)
        )
        check(
            "K6 unready + a kick long past the window -> she kicks again",
            NovaVoiceStack.shouldKickSetup(rec(hearReady = false), now - window * 4, now)
        )
        check(
            "K7 the speaking leg's state is irrelevant — hearing decides",
            NovaVoiceStack.shouldKickSetup(rec(hearReady = false, speakReady = true), 0L, now)
        )
        check(
            "K8 not installed at all + never kicked -> she kicks",
            NovaVoiceStack.shouldKickSetup(rec(hearReady = false, installed = false), 0L, now)
        )
    }

    // ---------- G. G1 honesty ----------

    private fun standInSection() {
        // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
        // freeze): NovaTalkBack.standInNote is cut with the
        // call. The G1 honesty it pinned — a fully ready
        // stack is never announced as a stand-in — now reads
        // on the stack's own state line: ready names Whisper
        // as her only ear, and no stand-in is named anywhere
        // in it (build 93 / the voice strip is the authority).
        val readyLine = NovaVoiceStack.stateLine(rec(hearReady = true, speakReady = true))
        check(
            "G1 a fully ready stack names NO stand-in — the real ear stands as itself, her only ear",
            readyLine.contains("Whisper hears") && readyLine.contains("her only ear") &&
                !readyLine.contains("stand-in")
        )
    }

    // ---------- N. the failure naming ----------

    private fun namingSection() {
        // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
        // freeze): the call's earFailureToName / earFailureLine
        // are cut with the call. The naming discipline they
        // pinned — a failed leg is named plainly, once, its
        // raw word never spoken — now lives on the dictation
        // road, the ear's surviving surface: the failure word
        // itself is read back through the stack's pure seam
        // (E pins its grammar), and the shipped wiring names
        // it in transcribeHearClip. The legs below pin both
        // halves at their new seats (build 93 / the voice
        // strip is the authority).
        check(
            "N1 a failed leg's error word reads back for naming (never an invented transcript beside it)",
            NovaVoiceStack.parseHearError("""{"text":"","error":"No module named 'faster_whisper'"}""") ==
                "No module named 'faster_whisper'" &&
                NovaVoiceStack.parseTranscript("""{"text":"","error":"No module named 'faster_whisper'"}""") == null
        )
        check(
            "N2 a quiet room (no error word) names nothing",
            NovaVoiceStack.parseHearError("""{"text":"","error":""}""") == null &&
                NovaVoiceStack.parseHearError("""{"text":""}""") == null
        )
        // The cannot-hear line the road names when the ear
        // cannot serve: plain, and carrying no raw word.
        val line = NovaMicRoad.stateLine(granted = true, earReady = false)
        check("N6 the cannot-hear line is speakable (non-blank, one breath)", line.isNotBlank() && line.length <= 260)
        check(
            "N7 the line says she cannot hear, in plain words",
            line.contains("cannot hear")
        )
        check(
            "N8 the line never carries the raw error word",
            !line.contains("faster_whisper") && !line.contains("Exception") && !line.contains("module")
        )
    }

    // ---------- S. the wiring, at the shipped source ----------

    private fun sourceSection(args: Array<String>) {
        val lane = File(args.getOrElse(1) { "." })
        val stack = File(lane, "project/src/com/nova/agent/NovaVoiceStack.kt")
            .readText(Charsets.UTF_8)
        // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
        // freeze): NovaTalkBack.kt is cut entire — the read
        // below is absence-safe (empty when the file does not
        // stand), and S4/S7/S10 pin that absence in place of
        // the call wiring they pinned before the strip.
        val talkFile = File(lane, "project/src/com/nova/agent/NovaTalkBack.kt")
        val talk = if (talkFile.isFile) talkFile.readText(Charsets.UTF_8) else ""
        val act = File(lane, "project/src/com/nova/agent/NovaMainActivity.kt")
            .readText(Charsets.UTF_8)
        val hearPy = File(lane, "project/assets/voice-stack/nova_hear.py")
            .readText(Charsets.UTF_8)

        check(
            "S1 the bridge call site runs the command seam, probed on the venv's own file",
            stack.contains("hearCommand(File(dir, \"venv/bin/python\").isFile)"),
            "transcribe must submit hearCommand(venv probe), never a bare python3 string"
        )
        check(
            "S2 the stale result file is deleted before the run",
            stack.contains("File(dir, \"hear-out.json\").delete()")
        )
        check(
            "S3 the first-use kick door stands in the stack",
            stack.contains("fun ensureSetupKicked(") && stack.contains("fun shouldKickSetup(")
        )
        check(
            "S4 the call's connect-time kick is gone with the call (NovaTalkBack.kt does not stand)",
            !talkFile.exists() && talk.isEmpty(),
            "the live call is cut entire in build 93 — its setup kick went with it; dictation's kick (S5) is the surviving first use"
        )
        check(
            "S5 the dictation tap kicks through the same door",
            act.contains("NovaVoiceStack.ensureSetupKicked(applicationContext, \"a dictation tap\")")
        )
        check(
            "S6 the once-ever kick flag is gone from the dictation road",
            !act.contains("hearSetupKicked"),
            "the hearSetupKicked one-time flag must not survive anywhere in NovaMainActivity"
        )
        check(
            // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
            // freeze): the fresh-read discipline re-pins to
            // the ear's surviving surface — dictation reads
            // the readiness record FRESH at every tap (no
            // connect-time snapshot exists anywhere now).
            "S7 the hear leg reads the record fresh (dictation reads NovaVoiceStack.record per tap, no snapshot)",
            act.contains("NovaVoiceStack.record(applicationContext)") &&
                !act.contains("hearUtterance(ctx, hearReady)") && !act.contains("listenLoop(ctx, hearReady)"),
            "startDictationRouted must read the record fresh; no stale hearReady snapshot may stand"
        )
        check(
            // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
            // freeze): the one-stack-road leg re-pins from the
            // call ear to dictation, the ear's only surface.
            "S8 the ear still transcribes through the one stack road (dictation's transcribeHearClip)",
            act.contains("NovaVoiceStack.transcribe(applicationContext, java.io.File(path))")
        )
        check(
            // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
            // freeze): the naming read-back re-pins to
            // transcribeHearClip — journal + plain note, the
            // raw word in the journal only.
            "S9 the failure naming reads the leg's error word back (dictation's read-back)",
            act.contains("NovaVoiceStack.lastHearError(applicationContext)") &&
                act.contains("\"dictation-ear-failed\"") &&
                act.contains("My own ear failed that time")
        )
        check(
            // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
            // freeze): the call's naming latch is gone with
            // the call — no earFailureNamed stands anywhere
            // in the activity (dictation names per tap, from
            // the tap's own read-back).
            "S10 the call's naming latch is gone with the call (no earFailureNamed in the shipped source)",
            !act.contains("earFailureNamed") && talk.isEmpty()
        )
        check(
            "S11 the hearing script writes its failure word",
            hearPy.contains("\"error\"") && hearPy.contains("error = str(exc)"),
            "nova_hear.py must record the exception in the result JSON's error field"
        )
        check(
            "S12 the hearing script still writes its transcript word",
            hearPy.contains("\"text\": text")
        )
    }

    // ---------- B. the bridge poll (MIC FIX LANE, 2026-11-27) ----------

    private fun bridgeSection(args: Array<String>) {
        val exit0 = NovaLinuxCore.LinuxResult(true, "", "", 0, "")
        // B1 — THE WITNESS (passes on base and lane alike;
        // it documents the old poll's impossibility): a
        // term job's success, read through the BUILD
        // classifier the old runBridge poll used — no build
        // status file ever stands for a term job, and its
        // recorded exit-0 result classifies BUILD_EMPTY,
        // never BUILD_OK, so the old poll waited out its
        // whole bound and returned null on every run.
        check(
            "B1 witness: a term job's exit 0 under the build classifier is BUILD_EMPTY, never BUILD_OK",
            NovaLinuxCore.classifyJob(
                result = exit0, status = null, tail = "",
                jobStartedAtMs = 0L, logModifiedMs = null, nowMs = 1_000L
            ).state == NovaLinuxCore.BuilderState.BUILD_EMPTY
        )
        // B2–B4 — the term classifier over the witnesses
        // the fixed poll actually reads.
        check(
            "B2 the term DONE line (exit 0) classifies OK",
            NovaLinuxCore.classifyTerm(
                status = NovaLinuxCore.parseStatusFile("DONE exit=0 apk="),
                result = null, tail = "",
                jobStartedAtMs = 0L, logModifiedMs = null, nowMs = 1_000L
            ).state == NovaLinuxCore.TermState.OK
        )
        check(
            "B3 a recorded exit 0 classifies OK on the term road",
            NovaLinuxCore.classifyTerm(
                status = null, result = exit0, tail = "",
                jobStartedAtMs = 0L, logModifiedMs = null, nowMs = 1_000L
            ).state == NovaLinuxCore.TermState.OK
        )
        check(
            "B4 the term DONE line (exit 1) classifies FAILED",
            NovaLinuxCore.classifyTerm(
                status = NovaLinuxCore.parseStatusFile("DONE exit=1 apk="),
                result = null, tail = "boom",
                jobStartedAtMs = 0L, logModifiedMs = null, nowMs = 1_000L
            ).state == NovaLinuxCore.TermState.FAILED
        )
        check(
            "B5 the witness names are separate roads (term != build)",
            NovaLinuxCore.termStatusFileName("voice-1-2") != NovaLinuxCore.statusFileName("voice-1-2") &&
                NovaLinuxCore.termStatusFileName("voice-1-2").contains("nova-term-") &&
                NovaLinuxCore.statusFileName("voice-1-2").contains("nova-build-")
        )
        check(
            "B6 the composed term script lands its DONE in the term status file",
            NovaLinuxCore.termScript(
                "true", "/home", "voice-1-2",
                NovaLinuxCore.LinuxPaths("/prefix", "/home", "/jobs", "/tmp", "/exports")
            ).contains("nova-term-voice-1-2.status")
        )
        // B7–B8 — the ear-service lines.
        // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
        // freeze): NovaTalkBack.earServingLine is cut with
        // the call. The record it pinned — which ear is
        // serving, named honestly — now reads on the mic
        // road's own state lines: Whisper named when her own
        // ear serves; the cannot-hear line (no stand-in is
        // named, because none serves) when it does not
        // (build 93 / the voice strip is the authority).
        val earLine = NovaMicRoad.stateLine(granted = true, earReady = true)
        check(
            "B7 the ear-service line names Whisper (in her Linux) when her own ear serves",
            earLine.contains("Whisper") && earLine.contains("in my Linux") && earLine.contains("my own ear")
        )
        val noEarLine = NovaMicRoad.stateLine(granted = true, earReady = false)
        check(
            "B8 the ear-service line names NO stand-in when Whisper cannot serve — there is no other ear",
            !noEarLine.contains("stand-in") && noEarLine.contains("no other ear") &&
                noEarLine.contains("not set up yet")
        )
        // B9–B11 — the wiring, at the shipped source (red
        // on the base, whose runBridge polls pollJob).
        val lane = File(args.getOrElse(1) { "." })
        val stack = File(lane, "project/src/com/nova/agent/NovaVoiceStack.kt")
            .readText(Charsets.UTF_8)
        val talkFile = File(lane, "project/src/com/nova/agent/NovaTalkBack.kt")
        val talk = if (talkFile.isFile) talkFile.readText(Charsets.UTF_8) else ""
        val act = File(lane, "project/src/com/nova/agent/NovaMainActivity.kt")
            .readText(Charsets.UTF_8)
        check(
            "B9 the bridge poll reads the term witnesses of the job it submits",
            stack.contains("NovaLinux.pollTerm(ctx, jobId)") &&
                stack.contains("NovaLinuxCore.TermState.OK") &&
                !stack.contains("NovaLinux.pollJob(ctx, jobId)"),
            "runBridge must poll pollTerm and map TermState; pollJob must not stand in it"
        )
        val hearAt = stack.indexOf("hearCommand(File(dir")
        check(
            "B10 the hear bound covers the per-call model load (120 s)",
            hearAt >= 0 && stack.substring(hearAt, minOf(hearAt + 160, stack.length)).contains("120_000"),
            "transcribe's bridge call must allow 120_000 ms"
        )
        check(
            // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
            // freeze): the once-per-call ear record re-pins
            // to the dictation leg's record — an unready tap
            // journals the mic road's state line under
            // "mic-road", naming which ear could not serve.
            "B11 the ear's record stands in her journal (the dictation leg journals the mic-road state line)",
            act.contains("\"mic-road\"") &&
                act.contains("NovaMicRoad.stateLine(granted, earReady = false)") &&
                talk.isEmpty(),
            "startDictationRouted must journal NovaMicRoad.stateLine on the unready leg; the call's call-ear-serving record is gone with the call"
        )
    }

    // ---------- R. the ring (owner's order, 2026-11-27) ----------

    private fun ringSection(args: Array<String>) {
        // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
        // freeze): the ring was the live call's entire — it
        // is cut with the call in build 93, so the R legs
        // re-pin to its ABSENCE: no call file, no ring seam,
        // and no ring-tone road anywhere in production src
        // (build 93 / the voice strip is the authority).
        val lane = File(args.getOrElse(1) { "." })
        val srcDir = File(lane, "project/src/com/nova/agent")
        val prodFiles = srcDir.listFiles { f -> f.isFile && (f.name.endsWith(".kt") || f.name.endsWith(".java")) }
            ?.sortedBy { it.name } ?: emptyList()
        val allProd = prodFiles.joinToString("\n") { it.readText(Charsets.UTF_8) }
        check(
            "R1 the ring's home is gone (NovaTalkBack.kt does not stand)",
            !File(srcDir, "NovaTalkBack.kt").exists() && !File(srcDir, "NovaTalkBack.java").exists()
        )
        check(
            "R2 no ring seam stands in production src (no ringShouldSound, no ringLine, no call-ring journal)",
            !allProd.contains("ringShouldSound") && !allProd.contains("ringLine()") &&
                !allProd.contains("\"call-ring\"")
        )
        check(
            "R3 no ring-tone road stands in production src (no ToneGenerator, no TONE_SUP_RINGTONE)",
            !allProd.contains("ToneGenerator") && !allProd.contains("TONE_SUP_RINGTONE")
        )
    }

    @JvmStatic
    fun main(args: Array<String>) {
        commandSection()
        grammarSection()
        kickSection()
        standInSection()
        namingSection()
        sourceSection(args)
        bridgeSection(args)
        ringSection(args)
        println("WhisperHearFixture: $pass passed, $fail failed")
        if (fail > 0) kotlin.system.exitProcess(1)
    }
}
