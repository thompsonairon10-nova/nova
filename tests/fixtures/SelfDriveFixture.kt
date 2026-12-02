package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * SelfDriveFixture — host proof for the SELF-DRIVE + VOICE
 * build (prepared on the 138 base; INSPECTION-AND-DESIGN.md
 * §8, legs 1–10). Everything here is a pure seam or a source
 * pin: the live legs (mic capture, speaker playback, the
 * accessibility drive on a real face, the wake ear's bursts)
 * are DEVICE PROOF PENDING and are named as such in the
 * lane's FINAL-REPORT — nothing in this fixture pretends to
 * have run them.
 *
 *  1  the call state machine (the full transition table);
 *  2  the first-time script, byte-for-byte, + the once-ever
 *     latch through the real store;
 *  3  the personality tail seams (prompt + clip);
 *  4  the header face for the three states;
 *  5  the spoken grammar (hang-up, yes/no, the read-back
 *     confirm that refuses a bare "yes", spoken picks);
 *  6  the silence rule's clock + the next-thing lines;
 *  7  the wake gate's truth table + the name match;
 *  8  situation classification, manners, clipping, speed,
 *     and the route gate that cannot fire without a traffic
 *     source;
 *  9  self-drive's pure legs (manner resolution that never
 *     writes the setting, target resolution, consequential
 *     classification, the his-touch verdict, the decision
 *     parser) + the decider source pin (the learner role,
 *     no model id);
 *  10 personality door seams, video-job record law (the
 *     awaiting_gpu_seat no-clip invariant, the gate order,
 *     the chat-door grammar incl. a login ask never being
 *     claimed), the voice stack's pure record/transcript/
 *     tag seams, and the wiring source pins.
 *
 * BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185 freeze):
 * legs 1–7 pinned the LIVE CALL entire (NovaTalkBack's
 * state machine, script, tail, header face, spoken
 * grammar, silence rule) and the WAKE WORD (NovaWakeWord's
 * gate) — all CUT entire in build 93, with NovaSpeech (the
 * platform engine) and the call's wiring (the settle hook,
 * the spoken ask hook, the call surface, the wake service)
 * cut beside them. Those legs re-pin to the machinery's
 * ABSENCE — file gone, seams gone, wiring gone — at the
 * same strength (build 93 / the voice strip is the
 * authority for every changed leg). Leg 8 (situation) and
 * leg 9 (self-drive) are untouched by the strip and stand
 * byte-identical; in leg 10 only the voice-stack state
 * line and the call wiring pins (W1/W3/W5-phone/W6/W7/W8)
 * move, the rest stands.
 */
object SelfDriveFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean, detail: Any? = "") {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    private lateinit var tree: File
    private lateinit var srcDir: File

    private fun src(name: String): String = File(srcDir, name).readText()

    // BUILD 93 VOICE-STRIP REWRITE (2026-11-27): the whole
    // production text, for the absence legs 1–7 + W — the
    // removal-census form VoiceStripFixture uses. Removal
    // comments in staying files NAME the cut machinery in
    // prose, so the legs pin declarations and call sites,
    // never bare words.
    private fun allProd(): String =
        (srcDir.listFiles { f -> f.isFile && (f.name.endsWith(".kt") || f.name.endsWith(".java")) }
            ?.sortedBy { it.name } ?: emptyList())
            .joinToString("\n") { it.readText() }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        File(dir, "nova_store").mkdirs()
        tree = File(args[1])
        srcDir = File(tree, "project/src/com/nova/agent")
        NovaStore.init(dir)

        leg1StateMachine()
        leg2Script()
        leg3Tail()
        leg4HeaderFace()
        leg5SpokenGrammar()
        leg6Silence()
        leg7Wake()
        leg8Situation()
        leg9SelfDrive()
        leg10RecordsAndWiring()

        println("SELFDRIVE SUMMARY: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    // ---------- leg 1: the state machine ----------
    // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
    // freeze): the call state machine is CUT with the call
    // entire. The leg re-pins to its absence — no file, no
    // declaration, no transition seam anywhere in
    // production src (build 93 / the voice strip is the
    // authority for legs 1–7).

    private fun leg1StateMachine() {
        val prod = allProd()
        check(
            "L1 NovaTalkBack.kt is absent (no .kt, no .java)",
            !File(srcDir, "NovaTalkBack.kt").exists() && !File(srcDir, "NovaTalkBack.java").exists()
        )
        check(
            "L1 no call state machine stands (no CallState / CallEvent declaration or NovaTalkBack. code use in production src)",
            !prod.contains("enum class CallState") && !prod.contains("enum class CallEvent") &&
                !prod.contains("NovaTalkBack.")
        )
    }

    // ---------- leg 2: the script of record ----------
    // BUILD 93 VOICE-STRIP REWRITE (2026-11-27): the
    // first-time script was the call's — it is gone with
    // it; no script constant or latch stands.

    private fun leg2Script() {
        val prod = allProd()
        check(
            "L2 no first-time script stands (no SCRIPT_CORE, no scriptSpoken latch in production src)",
            !prod.contains("SCRIPT_CORE") && !prod.contains("scriptSpoken")
        )
        check(
            "L2 the script's text stands nowhere in production src",
            !prod.contains("Hi, this is Nova. I see you called me")
        )
    }

    // ---------- leg 3: the personality tail ----------
    // BUILD 93 VOICE-STRIP REWRITE (2026-11-27): the tail
    // seams were the call's — gone with it. (The personality
    // itself stands: leg 10's P1 seams pin its surviving
    // home, NovaPersonality.)

    private fun leg3Tail() {
        val prod = allProd()
        check(
            "L3 no tail seams stand (no tailPrompt / clipTailLine declaration in production src)",
            !prod.contains("fun tailPrompt") && !prod.contains("fun clipTailLine")
        )
    }

    // ---------- leg 4: the header face ----------
    // BUILD 93 VOICE-STRIP REWRITE (2026-11-27): the call's
    // header face (phone glyph, mute chip) is out of the
    // chat face entire — no headerFace seam, no talk-back
    // button in NovaMainActivity.

    private fun leg4HeaderFace() {
        val prod = allProd()
        val main = src("NovaMainActivity.kt")
        check(
            "L4 no header face seam stands (no headerFace declaration in production src)",
            !prod.contains("fun headerFace")
        )
        check(
            "L4 the chat face carries no call button (no talkBackBtn, no NovaTalkBack.startCall in NovaMainActivity)",
            !main.contains("talkBackBtn") && !main.contains("NovaTalkBack.startCall")
        )
    }

    // ---------- leg 5: the spoken grammar ----------
    // BUILD 93 VOICE-STRIP REWRITE (2026-11-27): the call's
    // spoken grammar (hang-up / yes-no / read-back confirm /
    // spoken picks) is gone with the call — no seam of it
    // stands in production src.

    private fun leg5SpokenGrammar() {
        val prod = allProd()
        check(
            "L5 no spoken-grammar seams stand (no hangUpMatch / yesNoMatch / confirmMatch / spokenPick declaration)",
            !prod.contains("fun hangUpMatch") && !prod.contains("fun yesNoMatch") &&
                !prod.contains("fun confirmMatch") && !prod.contains("fun spokenPick")
        )
        check(
            "L5 no read-back / spoken-options composers stand (no composeReadBack / composeSpokenOptions declaration)",
            !prod.contains("fun composeReadBack") && !prod.contains("fun composeSpokenOptions")
        )
    }

    // ---------- leg 6: the silence rule ----------
    // BUILD 93 VOICE-STRIP REWRITE (2026-11-27): the call's
    // silence rule (its clock, its prompts, its next-thing
    // lines) is gone with the call.

    private fun leg6Silence() {
        val prod = allProd()
        check(
            "L6 no silence-rule seams stand (no SilenceVerdict / silenceVerdict / MAX_SILENCE_PROMPTS in production src)",
            !prod.contains("SilenceVerdict") && !prod.contains("fun silenceVerdict") &&
                !prod.contains("MAX_SILENCE_PROMPTS")
        )
        check(
            "L6 no next-thing composer stands (no fun nextThing declaration in production src)",
            !prod.contains("fun nextThing")
        )
    }

    // ---------- leg 7: the wake gate ----------
    // BUILD 93 VOICE-STRIP REWRITE (2026-11-27): the wake
    // word was the call's second door — NovaWakeWord and
    // NovaWakeService are cut entire, and the manifest
    // carries no wake declaration.

    private fun leg7Wake() {
        val prod = allProd()
        check(
            "L7 NovaWakeWord.kt is absent (no .kt, no .java)",
            !File(srcDir, "NovaWakeWord.kt").exists() && !File(srcDir, "NovaWakeWord.java").exists()
        )
        check(
            "L7 no wake gate or match stands (no wakeGate / wakeMatch declaration in production src)",
            !prod.contains("fun wakeGate") && !prod.contains("fun wakeMatch")
        )
        val manifest = File(tree, "project/AndroidManifest.xml").readText()
        check(
            "L7 the manifest declares no wake service and no microphone foreground type",
            !manifest.contains("NovaWakeService") && !manifest.contains("FOREGROUND_SERVICE_MICROPHONE")
        )
    }

    // ---------- leg 8: situation ----------

    private fun leg8Situation() {
        check("L8 vehicle speed", NovaSituation.classify(11.0, null) == NovaSituation.Situation.VEHICLE)
        check("L8 vehicle boundary", NovaSituation.classify(4.5, null) == NovaSituation.Situation.VEHICLE)
        check("L8 walking speed", NovaSituation.classify(1.4, null) == NovaSituation.Situation.WALKING)
        check("L8 walking cadence", NovaSituation.classify(null, 80) == NovaSituation.Situation.WALKING)
        check("L8 still: slow and few steps", NovaSituation.classify(0.2, 3) == NovaSituation.Situation.STILL)
        check("L8 still: steps only", NovaSituation.classify(null, 2) == NovaSituation.Situation.STILL)
        check("L8 no signal is unknown", NovaSituation.classify(null, null) == NovaSituation.Situation.UNKNOWN)
        check("L8 slow but stepping is walking", NovaSituation.classify(0.2, 60) == NovaSituation.Situation.WALKING)
        val driving = NovaSituation.mannerFor(NovaSituation.Situation.VEHICLE)
        check("L8 driving manner: one sentence", driving.maxSentences == 1)
        check("L8 driving manner: numbers only", driving.numbersOnlyOptions)
        check("L8 driving manner: no lists", !driving.readListsAloud)
        val still = NovaSituation.mannerFor(NovaSituation.Situation.STILL)
        check("L8 still manner is full", still.maxSentences == Int.MAX_VALUE && still.readListsAloud)
        check(
            "L8 vehicle clip keeps one sentence",
            NovaSituation.clipForManner("First point. Second point. Third point.", driving) == "First point."
        )
        check(
            "L8 still clip is whole",
            NovaSituation.clipForManner("First point. Second point.", still) == "First point. Second point."
        )
        val walking = NovaSituation.mannerFor(NovaSituation.Situation.WALKING)
        val listClip = NovaSituation.clipForManner("Your list:\n- one\n- two\n- three", walking)
        check("L8 walking clip collapses a list", listClip.contains("won't read a list aloud"), listClip)
        // Speed from fixes: ~111 m in 10 s ≈ 11.1 m/s.
        val a = NovaLocation.Fix(40.0, -75.0, 5f, 0L, "gps")
        val b = NovaLocation.Fix(40.001, -75.0, 5f, 10_000L, "gps")
        val v = NovaSituation.speedMps(a, b)
        check("L8 speed from fixes", v != null && v > 10.5 && v < 11.7, v)
        check("L8 speed needs elapsed time", NovaSituation.speedMps(a, a) == null)
        check("L8 speed needs both fixes", NovaSituation.speedMps(null, b) == null)
        // The route gate: no traffic source, no offer — ever.
        check(
            "L8 route gate shut without a traffic source",
            !NovaSituation.routeOfferAllowed(NovaSituation.Situation.VEHICLE, destinationKnown = true, trafficSourceConnected = false)
        )
        check(
            "L8 route gate needs the vehicle",
            !NovaSituation.routeOfferAllowed(NovaSituation.Situation.STILL, destinationKnown = true, trafficSourceConnected = true)
        )
        check(
            "L8 route gate needs a destination",
            !NovaSituation.routeOfferAllowed(NovaSituation.Situation.VEHICLE, destinationKnown = false, trafficSourceConnected = true)
        )
    }

    // ---------- leg 9: self-drive ----------

    private fun field(idx: Int, label: String, text: String = "", editable: Boolean = false, clickable: Boolean = true) =
        NovaAutoRun.FieldLine(idx, "android.widget.TextView", editable, clickable, "none", label, "", text, intArrayOf(idx * 10, 0, idx * 10 + 100, 50))

    private fun leg9SelfDrive() {
        // Manner: the saved setting rules; his words in THIS
        // ask win for this run; a resolution never writes.
        check("L9 manner default live", NovaSelfDrive.resolveManner(true, "open the video tab") == NovaSelfDrive.Manner.LIVE)
        check("L9 manner saved headless", NovaSelfDrive.resolveManner(false, "open the video tab") == NovaSelfDrive.Manner.HEADLESS)
        check("L9 manner 'just do it' overrides to headless", NovaSelfDrive.resolveManner(true, "just do it quietly") == NovaSelfDrive.Manner.HEADLESS)
        check("L9 manner 'show me' overrides to live", NovaSelfDrive.resolveManner(false, "show me — open the goals tab") == NovaSelfDrive.Manner.LIVE)
        check("L9 manner resolution never writes the setting", NovaSelfDrive.savedLive() == true)
        // Summary + resolution.
        val fields = listOf(
            field(0, "Video"),
            field(1, "Book"),
            field(2, "Send", editable = false),
            field(3, "Send message"),
            field(4, "Buy now")
        )
        val (summary, targets) = NovaSelfDrive.summarise(fields)
        check("L9 summary numbers the targets", summary.contains("#0") && summary.contains("\"Video\"") && targets.size == 5, summary.take(80))
        check(
            "L9 resolve exact",
            NovaSelfDrive.resolveTarget(targets, "Video") is NovaSelfDrive.Resolution.Found
        )
        check(
            "L9 resolve exact beats a longer neighbour",
            (NovaSelfDrive.resolveTarget(targets, "Send") as? NovaSelfDrive.Resolution.Found)?.target?.idx == 2
        )
        check(
            "L9 resolve ambiguous",
            NovaSelfDrive.resolveTarget(targets, "sen") is NovaSelfDrive.Resolution.Ambiguous
        )
        check(
            "L9 resolve missing",
            NovaSelfDrive.resolveTarget(targets, "Nonexistent") is NovaSelfDrive.Resolution.Missing
        )
        // Consequential classification.
        check("L9 buy is purchases", NovaSelfDrive.classifyConsequential(targets[4]) == "purchases")
        check("L9 send is automation", NovaSelfDrive.classifyConsequential(targets[2]) == "automation")
        check("L9 a tab is plain", NovaSelfDrive.classifyConsequential(targets[0]) == null)
        check("L9 no target is plain", NovaSelfDrive.classifyConsequential(null) == null)
        // His touch wins.
        check(
            "L9 navigation explains any change",
            !NovaSelfDrive.interruptionVerdict(fields, listOf(field(9, "Other")), "x", navigates = true)
        )
        check(
            "L9 unchanged screen is no interruption",
            !NovaSelfDrive.interruptionVerdict(fields, fields, fields[0].identity(), navigates = false)
        )
        check(
            "L9 his touch elsewhere stands her down",
            NovaSelfDrive.interruptionVerdict(fields, fields + field(7, "His tap"), fields[0].identity(), navigates = false)
        )
        check(
            "L9 her own target changing is explained",
            !NovaSelfDrive.interruptionVerdict(
                fields,
                fields.map { if (it.idx == 2) field(2, "Send", "typed") else it },
                fields[2].identity(), navigates = false
            )
        )
        // The decision parser.
        check("L9 decision tap", NovaSelfDrive.parseDriveDecision("{\"action\":\"tap\",\"target\":\"Video\"}") == NovaSelfDrive.Decision.Tap("Video"))
        check(
            "L9 decision type",
            NovaSelfDrive.parseDriveDecision("{\"action\":\"type\",\"target\":\"Message\",\"text\":\"hello\"}") ==
                NovaSelfDrive.Decision.Type("Message", "hello")
        )
        check("L9 decision swipe", NovaSelfDrive.parseDriveDecision("{\"action\":\"swipe\",\"direction\":\"up\"}") == NovaSelfDrive.Decision.Swipe("up"))
        check("L9 decision back", NovaSelfDrive.parseDriveDecision("{\"action\":\"back\"}") == NovaSelfDrive.Decision.Back)
        check("L9 decision open video tab", NovaSelfDrive.parseDriveDecision("{\"action\":\"open_tab\",\"tab\":\"video\"}") == NovaSelfDrive.Decision.OpenTab("video"))
        check("L9 decision open unknown tab invalid", NovaSelfDrive.parseDriveDecision("{\"action\":\"open_tab\",\"tab\":\"settings\"}") == NovaSelfDrive.Decision.Invalid)
        check("L9 decision done", NovaSelfDrive.parseDriveDecision("{\"action\":\"done\"}") == NovaSelfDrive.Decision.Done)
        check("L9 decision blocked", NovaSelfDrive.parseDriveDecision("{\"action\":\"blocked\",\"reason\":\"no hands\"}") is NovaSelfDrive.Decision.Blocked)
        check("L9 decision prose invalid", NovaSelfDrive.parseDriveDecision("I will tap the video tab now") == NovaSelfDrive.Decision.Invalid)
        check("L9 decision bad swipe invalid", NovaSelfDrive.parseDriveDecision("{\"action\":\"swipe\",\"direction\":\"sideways\"}") == NovaSelfDrive.Decision.Invalid)
        check("L9 drive contract speaks JSON only", NovaSelfDrive.DRIVE_SYSTEM.contains("ONE JSON object only"))
        check("L9 drive tabs include video last", NovaSelfDrive.DRIVE_TABS.last() == "video" && NovaSelfDrive.DRIVE_TABS.size == 6)
        // The decider seam: the learner role, no model id —
        // the drive names a ROLE, and the router's seat map
        // (NovaBrains.pickForRole) decides the model, exactly
        // like every other role rider.
        val driveSrc = src("NovaSelfDrive.kt")
        check("L9 decider rides the learner role", driveSrc.contains("sendSyncForRole") && driveSrc.contains("\"learner\""))
        check(
            "L9 no model id in the drive file",
            !driveSrc.contains("z-ai/") && !driveSrc.contains("openai/gpt") && !driveSrc.contains("meta/muse") && !driveSrc.contains("baidu/ernie")
        )
    }

    // ---------- leg 10: records + wiring ----------

    private fun leg10RecordsAndWiring() {
        // Personality seams.
        check("P1 personality from named opener", NovaPersonality.personalityFrom("Your personality is warm and direct") == "warm and direct")
        check("P1 personality from want opener", NovaPersonality.personalityFrom("I want you to be calm, dry and funny.") == "calm, dry and funny")
        check("P1 personality from remember opener", NovaPersonality.personalityFrom("remember your personality: short and sweet") == "short and sweet")
        check("P1 a mid-sentence mention is not a setting", NovaPersonality.personalityFrom("i think your personality is great, honestly") == null)
        // The opener IS the setting shape (the style door's
        // shipped contract): a message opening with the named
        // shape is captured, and the door's visible
        // confirmation + the deletable record are the
        // safeguard — pinned here so the grammar is a choice
        // of record, not an accident.
        check("P1 the named opener captures", NovaPersonality.personalityFrom("your personality is showing today") == "showing today")
        check("P1 empty body is not a setting", NovaPersonality.personalityFrom("your personality is ") == null)
        check("P1 ordinary text is not a setting", NovaPersonality.personalityFrom("what's my schedule") == null)
        val mems = JSONArray().put(JSONObject().put("id", "personality").put("text", NovaPersonality.recordText("warm and direct")))
        check("P1 record round-trip", NovaPersonality.personalityText(mems) == "warm and direct")
        check("P1 absent record reads empty", NovaPersonality.personalityText(JSONArray()) == "")
        check("P1 prompt line names it hers", NovaPersonality.personalityLine("warm and direct").contains("warm and direct"))
        // Video jobs.
        val job = NovaVideoJobs.createJob("video-1", "a cat in a hat", 1_000L)
        check("V1 a new job awaits the seat", job.optString("status") == NovaVideoJobs.STATE_AWAITING_GPU_SEAT)
        check("V1 a new job names its seat reasons", (job.optJSONArray("seatReasons")?.length() ?: 0) > 0)
        check("V1 a new job holds no clips", (job.optJSONArray("queuePaths")?.length() ?: -1) == 0)
        check("V1 both gates wait", job.optJSONObject("gates")?.optString("cut_list") == "waiting")
        check("V1 post gate refuses before the cut list", !NovaVideoJobs.approve(job, NovaVideoJobs.GATE_POST))
        check("V1 cut list approves", NovaVideoJobs.approve(job, NovaVideoJobs.GATE_CUT_LIST))
        // BUILD 66 RE-PIN (2026-11-23, the upload-choice
        // charter — owner's word 22:31 EST, "Make sure i have
        // the option to choose which uploads to a social
        // media"): the post gate now ALSO requires the job
        // chosen for upload (NovaVideoJobs.isPicked); an
        // unchosen clip's post approval refuses at both
        // doors. The leg proves the refusal while unchosen,
        // then picks the job through the record's own seam
        // and the standing approval lands as before. The
        // gate ORDER asserted here is unchanged.
        check("V1 post refuses while unchosen (build 66)", !NovaVideoJobs.approve(job, NovaVideoJobs.GATE_POST))
        NovaVideoJobs.setPick(job, true)
        check("V1 post approves after the cut list, chosen", NovaVideoJobs.approve(job, NovaVideoJobs.GATE_POST))
        check("V1 unknown gate refuses", !NovaVideoJobs.approve(job, "publish"))
        check("V1 illegal jump refuses", !NovaVideoJobs.transition(job, NovaVideoJobs.STATE_POSTED, 2_000L))
        check("V1 legal move lands", NovaVideoJobs.transition(job, NovaVideoJobs.STATE_GENERATING, 2_000L))
        val stuck = NovaVideoJobs.createJob("video-2", "x", 1_000L)
        stuck.put("queuePaths", JSONArray(listOf("clip.mp4")))
        NovaVideoJobs.transition(stuck, NovaVideoJobs.STATE_BLOCKED, 2_000L)
        val back = NovaVideoJobs.createJob("video-3", "x", 1_000L)
        back.put("status", NovaVideoJobs.STATE_BLOCKED)
        back.put("queuePaths", JSONArray(listOf("clip.mp4")))
        check("V1 returning to the seat clears clips", NovaVideoJobs.transition(back, NovaVideoJobs.STATE_DRAFT, 3_000L) && NovaVideoJobs.transition(back, NovaVideoJobs.STATE_AWAITING_GPU_SEAT, 4_000L) && (back.optJSONArray("queuePaths")?.length() ?: -1) == 0)
        check(
            "V1 state line names the seat wait",
            NovaVideoJobs.stateLine(NovaVideoJobs.createJob("video-9", "a dog", 5_000L)).contains("waiting for a GPU seat")
        )
        val make = NovaVideoJobs.parseAsk("make me a video of my dog at the beach for tiktok, no captions")
        check("V2 make parses", make is NovaVideoJobs.Ask.Make, make)
        if (make is NovaVideoJobs.Ask.Make) {
            check("V2 make prompt", make.prompt.contains("my dog at the beach"), make.prompt)
            check("V2 make platform named", make.platforms == listOf("tiktok"), make.platforms)
            check("V2 make captions off", !make.captions)
        }
        check("V2 approve cut list parses", NovaVideoJobs.parseAsk("approve the cut list") == NovaVideoJobs.Ask.Approve(NovaVideoJobs.GATE_CUT_LIST))
        check("V2 approve post parses", NovaVideoJobs.parseAsk("approve the post") == NovaVideoJobs.Ask.Approve(NovaVideoJobs.GATE_POST))
        check("V2 schedule parses", NovaVideoJobs.parseAsk("schedule it for friday at 6") is NovaVideoJobs.Ask.Schedule)
        check("V2 status parses", NovaVideoJobs.parseAsk("video status") == NovaVideoJobs.Ask.Status)
        check("V2 ordinary text is not video", NovaVideoJobs.parseAsk("what's the weather") == NovaVideoJobs.Ask.NotVideo)
        check("V2 a login ask is never claimed", NovaVideoJobs.parseAsk("log into tiktok for me") == NovaVideoJobs.Ask.NotVideo)
        check("V2 a password ask is never claimed", NovaVideoJobs.parseAsk("type my tiktok password") == NovaVideoJobs.Ask.NotVideo)
        // Voice stack pure seams.
        val empty = NovaVoiceStack.parseStackRecord(null)
        check("S1 no record is not installed", !empty.installed && !empty.hearReady && !empty.speakReady)
        val nano = NovaVoiceStack.parseStackRecord("{\"installed\":true,\"hearReady\":true,\"speakReady\":true,\"speakEngine\":\"chatterbox-nano\",\"hearModel\":\"faster-whisper small (local)\"}")
        check("S1 nano record reads ready", nano.speakReady && nano.speakEngine == NovaVoiceStack.SpeakEngine.CHATTERBOX_NANO)
        val noEngine = NovaVoiceStack.parseStackRecord("{\"installed\":true,\"speakReady\":true,\"speakEngine\":\"\"}")
        check("S1 speak-ready without an engine is not ready", !noEngine.speakReady)
        // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
        // freeze): the state line's pre-setup form no longer
        // names a phone speech engine (there is none) — it
        // names the Whisper wall and the ElevenLabs-from-
        // Linux road.
        check(
            "S1 state line names the Whisper wall before setup (no stand-in is named — none exists)",
            NovaVoiceStack.stateLine(empty).contains("cannot hear until Whisper is set up") &&
                NovaVoiceStack.stateLine(empty).contains("ElevenLabs voice is served from her Linux") &&
                !NovaVoiceStack.stateLine(empty).contains("stand-in")
        )
        check("S1 transcript parses", NovaVoiceStack.parseTranscript("{\"text\":\" hello there \"}") == "hello there")
        check("S1 blank transcript is no speech", NovaVoiceStack.parseTranscript("{\"text\":\"  \"}") == null)
        // BUILD 93 VOICE-STRIP REWRITE (2026-11-27): the
        // tags now strip for the ElevenLabs door (the
        // platform engine they were stripped for is cut).
        check("S1 tags strip for the ElevenLabs door", NovaVoiceStack.stripTags("Hi [pause] there [laugh]") == "Hi there")
        // Wiring source pins.
        val chat = src("NovaChat.kt")
        // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
        // freeze): the call's settle hook and turn arm are
        // cut with the call — W1 re-pins to their absence in
        // NovaChat (no NovaTalkBack reference stands there).
        check("W1 settle hook gone with the call", !chat.contains("onSettledReply") && !chat.contains("NovaTalkBack"))
        check("W1 call arm gone with the call", !chat.contains("callTurnArmed") && !chat.contains("armCallTurn"))
        check("W1 self_drive dispatch wired", chat.contains("\"self_drive\" ->"))
        check("W1 video door wired", chat.contains("NovaVideoJobs.handleChatAsk"))
        val brains = src("NovaBrains.kt")
        check("W2 self_drive in the tool names", brains.contains("\"self_drive\""))
        check("W2 self_drive named after facebook (appended at the end)", brains.indexOf("\"self_drive\"") > brains.indexOf("\"facebook\""))
        // RE-PIN (router final shape, owner 2026-11-27): the
        // Voice pick is deleted — her voice is ElevenLabs, her
        // mouth, never a router lane — so the "voice" role door
        // no longer names a Voice chain; the thinking behind a
        // call rides Main like everything else outside Video,
        // Image and Audio. The pin follows the door's standing
        // form and its behaviour: every role resolves to MAIN.
        check("W2 voice role wired (to Main — the Voice pick is deleted, owner 2026-11-27)", brains.contains("fun pickForRole(role: String): Pick = Pick.MAIN") && NovaBrains.pickForRole("voice") == NovaBrains.Pick.MAIN)
        val gate = src("NovaGate.kt")
        // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
        // freeze): the spoken ask hook is REMOVED — TalkBack
        // was its sole setter (lane report §1). The standing
        // approvals path (pending/register/latch) is pinned
        // by its own fixtures; here the hook's absence is
        // the truth.
        check("W3 spoken ask hook gone (TalkBack was its sole setter)", !gate.contains("spokenAskHook"))
        val doors = src("NovaChatDoors.kt")
        check("W4 personality door wired", doors.contains("NovaPersonality.personalityFrom"))
        val ctxSrc = src("NovaContext.kt")
        check("W4 personality line wired", ctxSrc.contains("NovaPersonality.personalityLine"))
        val screens = src("NovaScreens.kt")
        check("W5 video tab appended", screens.contains("\"chat\", \"ideas\", \"goals\", \"feeds\", \"book\", \"video\""))
        val main = src("NovaMainActivity.kt")
        check("W5 video page wired", main.contains("NovaVideoPage.videoPage"))
        // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
        // freeze): the header phone is out of the chat face
        // entire — W5's phone leg re-pins to its absence.
        check("W5 header phone gone with the call", !main.contains("talkBackBtn") && !main.contains("NovaTalkBack"))
        check("W5 face door stands", main.contains("fun showTabDoor") && main.contains("fun faceActivity()"))
        val turn = src("NovaTurnContext.kt")
        // BUILD 93 VOICE-STRIP REWRITE (2026-11-27): the
        // call surface is cut from the turn context.
        check("W6 call surface gone from the context", !turn.contains("fromCallSurface"))
        val manifest = File(tree, "project/AndroidManifest.xml").readText()
        // BUILD 93 VOICE-STRIP REWRITE (2026-11-27): the
        // wake service declaration is out of the manifest
        // with the wake word, microphone foreground type
        // with it.
        check(
            "W7 wake service not declared (and no microphone foreground type)",
            !manifest.contains("NovaWakeService") && !manifest.contains("FOREGROUND_SERVICE_MICROPHONE")
        )
        val assets = File(tree, "project/assets/voice-stack")
        // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
        // freeze): the deploy set swaps nova_speak.py for
        // nova_eleven.py (the ElevenLabs-from-Linux leg);
        // the stack's own deploy list in NovaVoiceStack
        // names exactly these four.
        check(
            "W8 stack assets ship (nova_eleven.py in the deploy set, nova_speak.py out of it)",
            listOf("setup-voice-stack.sh", "nova_hear.py", "nova_eleven.py", "requirements.txt").all { File(assets, it).isFile } &&
                src("NovaVoiceStack.kt").contains("\"nova_eleven.py\"") && !src("NovaVoiceStack.kt").contains("\"nova_speak.py\"")
        )
        val setup = File(assets, "setup-voice-stack.sh").readText()
        check("W8 setup states sizes before downloading", setup.contains("~460 MB") && setup.contains("~440 MB"))
        check("W8 setup writes the record last", setup.lastIndexOf("stack.json") > setup.indexOf("snapshot_download"))
    }
}
