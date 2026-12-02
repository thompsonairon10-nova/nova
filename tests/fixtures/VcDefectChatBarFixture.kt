package com.nova.agent

import java.io.File
import org.json.JSONObject

/**
 * VcDefectChatBarFixture — host proof for the defect-fix
 * lane's Track 4 (chat bar kicks him out, defect 4, TOP
 * priority; mic-doesn't-come-back, defect 6, folded in as
 * Track 4 §6), owner reports 2026-11-22 14:57 / 15:05 EST,
 * sharpened 15:08 EST.
 *
 * Legs:
 *  1 (§5.1) The NovaComposerDraft pure seam: capture→restore
 *     round-trip per chat id; two chats' drafts never cross;
 *     restore refused when the key ≠ the active chat;
 *     send-clear leaves nothing resurrectable; prune drops
 *     empty / >30-day drafts and caps at 50 chats, newest
 *     kept; selection clamped to the text length; the reply
 *     quote round-trips; the stored JSON shape is exactly
 *     text/sel/reply/ts under the "composerDrafts" key.
 *  2 (§5.2) the chip door — REMOVAL form (the Cabinet
 *     build, owner order 2026-11-24): the draft guard
 *     (modelChipDoor) is removed entire; the census pins
 *     its absence and the chip's direct navigation.
 *  3 (§5.3) Composer-action consequence: with a restored
 *     draft, NovaChat.composerAction(idle, hasText) == "send"
 *     — after any rebuild the Send button is present.
 *  4 (§5.4c, this track's file only) Source pin: the manifest
 *     carries configChanges on .NovaMainActivity equal to
 *     exactly the step-4 list (uiMode deliberately excluded),
 *     and nowhere else. The NovaChat / NovaMainActivity pins
 *     of §5.4 (a),(b),(d),(e) ride with the coordinator's
 *     edits, not this fixture.
 *  5 (§6.5) CB-cycle 0 + 1: the pure composerAction
 *     derivation chain over time — the initial state (his
 *     15:07 evidence: the mic SHOWS first) as the baseline
 *     snapshot, and the full send → stop → idle-with-mic
 *     cycle as one assertion chain.
 *  6 (§6.5) CB-cycle 5 source pins, written against the SPEC
 *     (Track 4 §6.2/§6.4): they target the coordinator's
 *     NovaChat / NovaMainActivity edits landing in the same
 *     pass — (a) the activity assigns
 *     NovaChat.onComposerStateChanged calling
 *     refreshComposerActions(); (b) every production
 *     NovaTurnRegistry.markSettled / markClaimed call site in
 *     NovaChat routes through the notify helpers; (c)
 *     renderChat() refreshes the composer at head AND tail.
 *     These legs FAIL on a tree where those edits have not
 *     landed yet — by construction, not by accident.
 *
 * The CB-cycle 2/3/4 ordering legs (the settle-notify event
 * order simulated against the live registry) belong with
 * the coordinator's notify-helper wiring and are NOT
 * duplicated here; this fixture pins the pure derivation
 * chain (0/1) those legs compose, plus the source shape (5).
 *
 * Usage: VcDefectChatBarFixture [laneRoot]
 *   laneRoot = the tree root containing
 *   project/src/com/nova/agent/… (a source-root arg of the
 *   form …/project/src is also accepted). When no arg
 *   resolves, the pure legs still run and the source pins
 *   are skipped and said so.
 * Compile with the production NovaComposerDraft.kt +
 * NovaChat.kt classes and tests/json-20240303.jar.
 */
object VcDefectChatBarFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) { passes++; println("PASS $name") }
        else { failures++; println("FAIL $name") }
    }

    /** The painted snapshot refreshComposerActions produces
     *  for a mode (NovaMainActivity, vc59 F11 form): mic/voice
     *  show the mic control and hide Send; stop/send hide the
     *  mic and show Send wearing its glyph + description. */
    private fun snapshot(mode: String): String = when (mode) {
        "mic" -> "micControl=VISIBLE,sendBtn=GONE"
        "voice" -> "micControl=VISIBLE,sendBtn=GONE"
        "stop" -> "micControl=GONE,sendBtn=VISIBLE(glyph=■,desc=Stop)"
        "send" -> "micControl=GONE,sendBtn=VISIBLE(glyph=↑,desc=Send)"
        else -> "unknown:$mode"
    }

    private fun laneRoot(args: Array<String>): File? {
        for (a in args) {
            val f = File(a)
            if (File(f, "project/src/com/nova/agent/NovaComposerDraft.kt").isFile) return f
            if (File(f, "com/nova/agent/NovaComposerDraft.kt").isFile) return File(f, "../..").canonicalFile
        }
        val d = File("/home/hatch/workspace/nova-defectfix/tree")
        return if (File(d, "project/src/com/nova/agent/NovaComposerDraft.kt").isFile) d else null
    }

    private fun src(lane: File, name: String): String {
        val a = File(lane, "project/src/com/nova/agent/$name")
        if (a.isFile) return a.readText()
        val b = File(lane, "com/nova/agent/$name")
        return if (b.isFile) b.readText() else ""
    }

    /** The body of the function whose declaration contains
     *  [decl], up to the next top-level member declaration. */
    private fun funRegion(text: String, decl: String): String {
        val a = text.indexOf(decl)
        if (a < 0) return ""
        val rest = text.substring(a)
        val next = Regex("""\n    (private |internal |public )?fun """).find(rest, decl.length)
        return if (next != null) rest.substring(0, next.range.first) else rest
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val now = 1_700_000_000_000L
        val day = 24L * 60L * 60L * 1000L

        // ---------- 1. draft seam (§5.1) ----------
        check("1 key: a chat id keys by itself", NovaComposerDraft.key("chat-1") == "chat-1")
        check("1 key: surrounding space is not part of the key", NovaComposerDraft.key(" chat-1 ") == "chat-1")
        check("1 key: an empty id keys nothing", NovaComposerDraft.key("") == "" && NovaComposerDraft.key("  ") == "")

        // capture -> restore round-trip, per chat
        val eA = NovaComposerDraft.Entry("draft for A", 5, "", now)
        var store = NovaComposerDraft.putEntry(null, "chatA", eA, now)
        val backA = NovaComposerDraft.readEntry(store, "chatA")
        check("1 round-trip: text survives capture->restore", backA?.text == "draft for A")
        check("1 round-trip: selection survives", backA?.sel == 5)
        check("1 round-trip: timestamp survives", backA?.ts == now)

        // two chats never cross
        val eB = NovaComposerDraft.Entry("draft for B", 3, "", now + 1)
        store = NovaComposerDraft.putEntry(store, "chatB", eB, now + 1)
        check(
            "1 no cross-chat leak: each chat reads back its OWN draft",
            NovaComposerDraft.readEntry(store, "chatA")?.text == "draft for A" &&
                NovaComposerDraft.readEntry(store, "chatB")?.text == "draft for B"
        )
        check("1 no cross-chat leak: an unknown chat has no draft", NovaComposerDraft.readEntry(store, "chatC") == null)

        // restore refused on key mismatch
        check("1 restore: same chat restores", NovaComposerDraft.shouldRestore("chatA", "chatA"))
        check("1 restore: a different active chat refuses", !NovaComposerDraft.shouldRestore("chatA", "chatB"))
        check("1 restore: an empty saved id refuses", !NovaComposerDraft.shouldRestore("", "chatA"))
        check("1 restore: an empty active id refuses", !NovaComposerDraft.shouldRestore("chatA", ""))

        // reply quote round-trips
        val eR = NovaComposerDraft.Entry("replying text", 2, "the quoted line", now)
        val storeR = NovaComposerDraft.putEntry(null, "chatR", eR, now)
        check(
            "1 reply: the reply quote round-trips with its draft",
            NovaComposerDraft.readEntry(storeR, "chatR")?.reply == "the quoted line"
        )
        val eJson = NovaComposerDraft.entryFromJson(NovaComposerDraft.entryToJson(eR))
        check("1 reply: entry JSON round-trip keeps text/sel/reply/ts", eJson == eR)

        // stored shape: exactly text/sel/reply/ts; root key named
        val shape = NovaComposerDraft.entryToJson(eA)
        val shapeKeys = mutableListOf<String>()
        val ki = shape.keys(); while (ki.hasNext()) shapeKeys.add(ki.next())
        check(
            "1 shape: a stored entry carries exactly text/sel/reply/ts",
            shapeKeys.sorted() == listOf("reply", "sel", "text", "ts")
        )
        check("1 shape: the store key is composerDrafts", NovaComposerDraft.STORE_KEY == "composerDrafts")

        // send-clear leaves nothing resurrectable
        val cleared = NovaComposerDraft.putEntry(store, "chatA", NovaComposerDraft.Entry("", 0, "", now + 2), now + 2)
        check("1 send-clear: an empty capture deletes that chat's draft", NovaComposerDraft.readEntry(cleared, "chatA") == null)
        check("1 send-clear: the other chat's draft is untouched", NovaComposerDraft.readEntry(cleared, "chatB")?.text == "draft for B")
        val cleared2 = NovaComposerDraft.clearEntry(store, "chatB", now + 2)
        check("1 clear: clearEntry removes exactly its chat", NovaComposerDraft.readEntry(cleared2, "chatB") == null && NovaComposerDraft.readEntry(cleared2, "chatA") != null)

        // prune rules
        val pIn = linkedMapOf(
            "empty" to NovaComposerDraft.Entry("", 0, "", now),
            "fresh" to NovaComposerDraft.Entry("hi", 0, "", now),
            "edge30" to NovaComposerDraft.Entry("edge", 0, "", now - 30 * day),
            "old31" to NovaComposerDraft.Entry("old", 0, "", now - 31 * day),
            "future" to NovaComposerDraft.Entry("skew", 0, "", now + day)
        )
        val pOut = NovaComposerDraft.prune(pIn, now)
        check("1 prune: empty drafts drop", !pOut.containsKey("empty"))
        check("1 prune: a >30-day draft drops", !pOut.containsKey("old31"))
        check("1 prune: an exactly-30-day draft is kept", pOut.containsKey("edge30"))
        check("1 prune: a fresh draft is kept", pOut.containsKey("fresh"))
        check("1 prune: a future-dated draft is never aged out", pOut.containsKey("future"))
        check("1 prune: the cap is 50 chats", NovaComposerDraft.MAX_CHATS == 50)
        check("1 prune: the age cap is 30 days", NovaComposerDraft.MAX_AGE_MS == 30 * day)
        val many = LinkedHashMap<String, NovaComposerDraft.Entry>()
        for (i in 0 until 60) many["chat$i"] = NovaComposerDraft.Entry("t$i", 0, "", now + i)
        val capped = NovaComposerDraft.prune(many, now + 60)
        check("1 prune: 60 chats cap to 50", capped.size == 50)
        check("1 prune: the NEWEST are kept (chat59 in, chat0/chat9 out)", capped.containsKey("chat59") && capped.containsKey("chat10") && !capped.containsKey("chat9") && !capped.containsKey("chat0"))
        val cappedJson = NovaComposerDraft.pruneJson(NovaComposerDraft.draftsToJson(many), now + 60)
        check("1 prune: the JSON form applies the same cap", NovaComposerDraft.draftsFromJson(cappedJson).size == 50)

        // selection clamping
        check("1 clamp: a negative selection floors at 0", NovaComposerDraft.clampSelection(-3, 10) == 0)
        check("1 clamp: a selection past the end clamps to the length", NovaComposerDraft.clampSelection(99, 10) == 10)
        check("1 clamp: an in-range selection is untouched", NovaComposerDraft.clampSelection(5, 10) == 5)
        check("1 clamp: empty text clamps to 0", NovaComposerDraft.clampSelection(3, 0) == 0)
        val wild = JSONObject().put("text", "abcd").put("sel", 99).put("reply", "").put("ts", now)
        check("1 clamp: a stored out-of-range selection is clamped on read", NovaComposerDraft.entryFromJson(wild)?.sel == 4)
        check("1 malformed: a missing object reads as no draft", NovaComposerDraft.entryFromJson(null) == null && NovaComposerDraft.readEntry(null, "chatA") == null)

        // ---------- 2. the chip door (§5.2) — REMOVAL form ----------
        // The Cabinet build (owner order 2026-11-24, Monitor
        // Episode 12: "Just remove it period"): the draft
        // guard is REMOVED ENTIRE. The truth table that stood
        // here tested NovaComposerDraft.modelChipDoor, which
        // no longer exists — the guard latched on the phone
        // because its focus condition (the field holding
        // focus after typing) could never be cleared by the
        // tap it guarded. The removal is pinned instead:
        // the rule is gone, the notice string is gone, the
        // listener navigates directly, and no draft state is
        // consulted on the road — so a draft in the field
        // behaves exactly like an empty field, across any
        // number of touches. The busy note stands (a pick
        // never changes mid-turn — a separate, older rule).
        val lane2 = laneRoot(args)
        check("2 removal: the lane resolves for the census", lane2 != null)
        if (lane2 != null) {
            val draftSrc = src(lane2, "NovaComposerDraft.kt")
            val mainSrc = src(lane2, "NovaMainActivity.kt")
            check("2 removal: the chip-door rule is gone from the draft store", !draftSrc.contains("fun modelChipDoor"))
            check("2 removal: the draft-stays notice is gone from the shipped source", !mainSrc.contains("Your draft stays right here") && !draftSrc.contains("Your draft stays right here"))
            check("2 removal: the chip listener calls no draft door", !mainSrc.contains(".modelChipDoor("))
            check("2 removal: the chip navigates directly to the Settings pick", mainSrc.contains("show(\"setpage\", \"keys\", cause = \"composer.modelChip\")"))
            check("2 removal: the busy note stands beside the direct road", mainSrc.contains("I'm mid-answer — the model pick changes from your next message."))
        }

        // ---------- 3. restored draft -> Send present (§5.3) ----------
        check(
            "3 consequence: a restored draft derives SEND (the Send button is present after a rebuild)",
            NovaChat.composerAction(busy = false, hasText = true, hasAttachment = false, voiceActive = false) == "send"
        )

        // ---------- 5. CB-cycle 0 + 1 (§6.5) ----------
        val baselineMode = NovaChat.composerAction(busy = false, hasText = false, hasAttachment = false, voiceActive = false)
        check("CB0 initial state: an idle empty composer derives MIC (his 15:07 evidence — the mic shows first)", baselineMode == "mic")
        check(
            "CB0 initial state: the painted snapshot is {micControl VISIBLE, sendBtn GONE}",
            snapshot(baselineMode) == "micControl=VISIBLE,sendBtn=GONE"
        )
        val cycle = listOf(
            NovaChat.composerAction(busy = false, hasText = false, hasAttachment = false, voiceActive = false),
            NovaChat.composerAction(busy = true, hasText = false, hasAttachment = false, voiceActive = false),
            NovaChat.composerAction(busy = true, hasText = true, hasAttachment = false, voiceActive = false),
            NovaChat.composerAction(busy = false, hasText = false, hasAttachment = false, voiceActive = false)
        )
        check(
            "CB1 cycle chain: (idle,empty)->mic, (busy,empty)->stop, (busy,text)->send, (idle,empty)->mic",
            cycle == listOf("mic", "stop", "send", "mic")
        )
        check(
            "CB1 cycle chain: the cycle ENDS on the CB0 baseline snapshot exactly",
            snapshot(cycle.last()) == snapshot(baselineMode)
        )
        // The ordering derivation CB-cycle 2 composes: a refresh
        // fired BEFORE the settle transition still sees busy and
        // derives stop; the derivation AFTER the transition is
        // the idle mode — the notify door (CB5 pins) is what
        // guarantees the second derivation is the one painted last.
        val preSettle = NovaChat.composerAction(busy = true, hasText = false, hasAttachment = false, voiceActive = false)
        val postSettle = NovaChat.composerAction(busy = false, hasText = false, hasAttachment = false, voiceActive = false)
        check(
            "CB2 derivation: pre-settle inputs derive STOP, post-settle inputs derive MIC — the transition is what changes the answer",
            preSettle == "stop" && postSettle == "mic" && snapshot(postSettle) == snapshot(baselineMode)
        )
        // CB-cycle 4's derivation half: a claimed queued turn is
        // busy again, so the claimed state can never derive mic.
        check(
            "CB4 derivation: a claimed (running) queued turn derives STOP, never mic, on an empty field",
            NovaChat.composerAction(busy = true, hasText = false, hasAttachment = false, voiceActive = false) == "stop"
        )

        // ---------- source pins ----------
        val lane = laneRoot(args)
        if (lane == null) {
            println("SKIP source pins: no lane root argument resolved")
        } else {
            val manifestFile = File(lane, "project/AndroidManifest.xml")
            val manifest = if (manifestFile.isFile) manifestFile.readText() else ""
            check("4 manifest: AndroidManifest.xml is readable at the given root", manifest.isNotEmpty())
            val actStart = manifest.indexOf("android:name=\".NovaMainActivity\"")
            val actBlock = if (actStart >= 0) manifest.substring(actStart, minOf(manifest.length, actStart + 600)) else ""
            check(
                "4 manifest (§5.4c): .NovaMainActivity carries exactly the step-4 configChanges list",
                actBlock.contains("android:configChanges=\"keyboardHidden|screenSize|orientation|smallestScreenSize\"")
            )
            check(
                "4 manifest: uiMode is deliberately NOT in the configChanges list",
                !actBlock.contains("uiMode")
            )
            check(
                "4 manifest: configChanges appears on .NovaMainActivity ONLY (one occurrence in the whole manifest)",
                manifest.split("android:configChanges").size - 1 == 1
            )

            // ---------- 6. CB-cycle 5 source pins (against the SPEC) ----------
            val main = src(lane, "NovaMainActivity.kt")
            val chat = src(lane, "NovaChat.kt")
            check("CB5 source: NovaMainActivity.kt is readable at the given root", main.isNotEmpty())
            check("CB5 source: NovaChat.kt is readable at the given root", chat.isNotEmpty())

            val assignAt = main.indexOf("NovaChat.onComposerStateChanged")
            val assignTail = if (assignAt >= 0) main.substring(assignAt, minOf(main.length, assignAt + 400)) else ""
            check(
                "CB5a: NovaMainActivity assigns NovaChat.onComposerStateChanged",
                assignAt >= 0
            )
            check(
                "CB5a: the assignment's body calls refreshComposerActions() directly (not only scheduleChatRender)",
                assignTail.contains("refreshComposerActions()")
            )

            // (b) bare registry calls may survive ONLY inside the
            // notify helpers' own definitions.
            fun outsideHelpers(text: String): String {
                var out = text
                for (helper in listOf("markSettledAndNotify", "markClaimedAndNotify")) {
                    val region = funRegion(out, "fun $helper")
                    if (region.isNotEmpty()) out = out.replace(region, "")
                }
                return out
            }
            check(
                "CB5b: NovaChat declares the markSettledAndNotify / markClaimedAndNotify helpers",
                chat.contains("fun markSettledAndNotify") && chat.contains("fun markClaimedAndNotify")
            )
            val chatOutside = outsideHelpers(chat)
            check(
                "CB5b: no production NovaTurnRegistry.markSettled call site stands outside the notify helper",
                !chatOutside.contains("NovaTurnRegistry.markSettled(")
            )
            check(
                "CB5b: no production NovaTurnRegistry.markClaimed call site stands outside the notify helper",
                !chatOutside.contains("NovaTurnRegistry.markClaimed(")
            )
            check(
                "CB5b: the notify helpers invoke onComposerStateChanged AFTER their registry transition",
                funRegion(chat, "fun markSettledAndNotify").let {
                    it.contains("NovaTurnRegistry.markSettled(") &&
                        it.indexOf("NovaTurnRegistry.markSettled(") < it.indexOf("onComposerStateChanged")
                } && funRegion(chat, "fun markClaimedAndNotify").let {
                    it.contains("NovaTurnRegistry.markClaimed(") &&
                        it.indexOf("NovaTurnRegistry.markClaimed(") < it.indexOf("onComposerStateChanged")
                }
            )

            val render = funRegion(main, "fun renderChat()")
            check("CB5c: renderChat() is found", render.isNotEmpty())
            check(
                "CB5c: renderChat() refreshes the composer at its HEAD",
                render.take(1600).contains("refreshComposerActions()")
            )
            // ROLLBACK-FIX GATE CORRECTION, pre-freeze
            // (2026-11-23, build 62 freeze): funRegion's
            // extraction runs past renderChat's end into the
            // NEXT function's doc comment; build 62's
            // pinChatToBottom doc lengthened that comment
            // run (+524 chars of extraction), pushing
            // renderChat's own tail refresh just outside
            // the 2000-char window though it stands at the
            // function's brace-true end (verified against
            // the shipped source at this freeze). The
            // window widens to cover the extraction's
            // comment tail; the assertion — a composer
            // refresh at renderChat's tail — is unchanged.
            check(
                "CB5c: renderChat() refreshes the composer at its TAIL (a settle landing mid-rebuild cannot be painted over)",
                render.takeLast(3200).contains("refreshComposerActions()")
            )

            // ---------- defect 8: dictation failure legs ----------
            // The recognizer's behaviour is a DEVICE leg (named
            // in the lane report); what a host fixture can hold
            // is the state machine's shape: retry-once exists,
            // the disconnect has a plain-words case, no raw code
            // can be surfaced, the keyboard fallback fires, and
            // the face repaints the composer at rest on failure
            // (draft intact by construction — the error road
            // never writes the field).
            // BUILD 93 RE-PIN (2026-11-27): the voice strip cuts
            // the platform recognizer road out of NovaBridge
            // entire — the recognizer launch/listener/error road
            // and the resolveRecognitionService /
            // resolveDictationService / dictationStubOnly
            // resolvers are deleted, and NovaBridge.startDictation
            // stands as a census method re-routed to the Whisper
            // WAV capture road (return startHearRecording();).
            // CB8a, CB8b, CB8d and CB8f re-pin to that shape:
            // the deleted machinery's absence, and the Whisper
            // road in its place. CB8c and CB8e stand as written.
            // Build 93 / the voice strip is the authority for
            // this re-pin.
            val bridge = src(lane, "NovaBridge.java")
            check("CB8: NovaBridge.java is readable at the given root", bridge.isNotEmpty())
            check(
                "CB8a (build 93 form): no platform recognizer road exists in the bridge to retry on — launchDictationRecognizer, the dictationAttempt counter, the resolveRecognitionService / resolveDictationService / dictationStubOnly resolvers and the RecognitionListener machinery are GONE, and dictation in the bridge is the Whisper WAV road (startDictation stands as a census method and re-routes to startHearRecording)",
                !bridge.contains("launchDictationRecognizer") && !bridge.contains("dictationAttempt") &&
                    !bridge.contains("resolveRecognitionService") && !bridge.contains("resolveDictationService") &&
                    !bridge.contains("dictationStubOnly") && !bridge.contains("RecognitionListener") &&
                    !bridge.contains("RecognizerIntent") && !bridge.contains("android.speech") &&
                    bridge.contains("public String startDictation()") && bridge.contains("return startHearRecording();")
            )
            check(
                "CB8b (build 93 form): no recognizer disconnect class exists — ERROR_SERVER_DISCONNECTED and its 'dropped the connection' message are GONE (no ERROR_ recognizer code stands in the bridge at all), and the Whisper WAV road's failures are the recorder's own plain-words BLOCKED answers",
                !bridge.contains("ERROR_SERVER_DISCONNECTED") && !bridge.contains("dropped the connection") &&
                    !bridge.contains("ERROR_") &&
                    bridge.contains("BLOCKED: Already listening.") &&
                    bridge.contains("BLOCKED: This phone would not open a microphone recording at 16 kHz.") &&
                    bridge.contains("BLOCKED: The microphone could not start:")
            )
            check(
                "CB8c: no raw recognizer code can reach him (the 'recognizer error' wording is gone from the bridge)",
                !bridge.contains("recognizer error")
            )
            check(
                "CB8d (build 93 form): the keyboard-fallback event is GONE — dictation.fallbackKeyboard fires from nowhere (neither the bridge nor the face carries it), and the event the bridge fires on the Whisper WAV road is dictation.hearCaptured, the finished capture ready to transcribe",
                !bridge.contains("dictation.fallbackKeyboard") && !main.contains("dictation.fallbackKeyboard") &&
                    bridge.contains("fireNative(\"dictation.hearCaptured\"")
            )
            val errIdx = main.indexOf("event == \"dictation.error\"")
            val errWindow = if (errIdx >= 0) main.substring(errIdx, minOf(main.length, errIdx + 1600)) else ""
            check(
                "CB8e: a dictation failure repaints the composer at rest (composer + voice refresh on the error leg)",
                errWindow.contains("refreshComposerActions()") && errWindow.contains("refreshVoiceBtn()")
            )
            val fbIdx = main.indexOf("dictation.hearCaptured")
            check(
                "CB8f (build 93 form): the face carries NO keyboard-fallback answer — dictation.fallbackKeyboard stands nowhere in the face, and the face answers the Whisper WAV road's dictation.hearCaptured event by transcribing the finished clip (transcribeHearClip after the event)",
                !main.contains("dictation.fallbackKeyboard") &&
                    fbIdx >= 0 && main.indexOf("transcribeHearClip(path)", fbIdx) > fbIdx
            )

            // ---------- defect 8 pull-forward: HER WHISPER EAR ----------
            // (Owner order 2026-11-22 15:29 EST: the hearing leg
            // of the self-drive stack pulled into this build —
            // dictation order: her Whisper ear, then the phone's
            // recognizer, then plain words. One stack: the same
            // ~/nova-voice home, the same readiness record.)
            // BUILD 93 RE-PIN (2026-11-27): the voice strip cuts
            // the phone's recognizer leg and the built-in sherpa
            // ear entire — dictation order is now Whisper-or-none:
            // her Whisper ear serves, or the wall is named in
            // plain words; there is no second ear to try after
            // hers. CB9b re-pins to that order and CB9f pins the
            // fallbacks' absence. Build 93 / the voice strip is
            // the authority for this re-pin.
            val stack = src(lane, "NovaVoiceStack.kt")
            check("CB9: NovaVoiceStack.kt is readable at the given root", stack.isNotEmpty())
            check(
                "CB9a: the hearing seam stands (transcribe + the readiness record read)",
                stack.contains("fun transcribe(") && stack.contains("fun record(") &&
                    stack.contains("hearReady")
            )
            check(
                "CB9b (build 93 form): the mic is ROUTED — the face's dictation door is her Whisper ear ONLY: startDictationRouted stands and records through NovaVoiceStack (no phone recognizer stands after it in the order)",
                main.contains("startDictationRouted") &&
                    main.indexOf("NovaVoiceStack.record", main.indexOf("startDictationRouted")) > main.indexOf("startDictationRouted")
            )
            val dictationRegion = funRegion(main, "fun startDictationRouted()")
            check(
                "CB9f (build 93 form): the dictation door carries NO fallback ear — no SpeechRecognizer, no NovaBuiltInEar, no startDictationAudible in startDictationRouted, and the bridge carries no SpeechRecognizer either (Whisper-or-none)",
                dictationRegion.isNotEmpty() &&
                    !dictationRegion.contains("SpeechRecognizer") &&
                    !dictationRegion.contains("NovaBuiltInEar") &&
                    !dictationRegion.contains("startDictationAudible") &&
                    !bridge.contains("SpeechRecognizer")
            )
            check(
                "CB9c: the bridge carries the hear recorder (16 kHz WAV leg: start/stopHearRecording)",
                bridge.contains("startHearRecording") && bridge.contains("stopHearRecording")
            )
            val hearPy = File(lane, "project/assets/voice-stack/nova_hear.py")
            check(
                "CB9d: the hearing bridge asset ships (assets/voice-stack/nova_hear.py, faster-whisper)",
                hearPy.isFile && hearPy.readText().contains("faster_whisper")
            )
            val setupSh = File(lane, "project/assets/voice-stack/setup-voice-stack.sh")
            check(
                "CB9e: the setup asset ships and writes the readiness record (stack.json)",
                setupSh.isFile && setupSh.readText().contains("stack.json")
            )
        }

        if (failures == 0) {
            println("VC DEFECT CHATBAR FIXTURE: ALL PASS ($passes)")
        } else {
            println("VC DEFECT CHATBAR FIXTURE: $failures FAILURES ($passes passed)")
            kotlin.system.exitProcess(1)
        }
    }
}
