package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * Vc105FadeFixture — host proof for vc105 / v15.5.18, the
 * steps form AS AMENDED (owner, 2026-11-19 19:00–19:10 EST,
 * final word "That's it" — superseding three vc91 rules:
 * the header's fixed word, steps-never-disappear, and the
 * Thinking tab staying in the thread).
 *
 * The pins read the MODEL seams of record (NovaSteps —
 * the vc105 reconciliation made NovaSteps.kt the single
 * implementation of every fade/door seam; NovaStepsView
 * holds no copies) plus source-shape legs in the house
 * style. Sections, per Track B §6.2 (inspection/
 * track-b-mechanisms.md):
 *  - N1 header phrase + fallback chain (incl. the
 *    banned-word guard) + doing/settledTs round-trip;
 *  - N2 per-step fade timing (450 hold / 800 fade) and
 *    the unsettled guarantee at the seam;
 *  - N3 end-sequence ordering (steps → bar → thinking);
 *  - N4 the blockMode door machine incl. rebuild
 *    behaviour and the thinking-only door;
 *  - N5 the fadePending ticker drive condition (incl.
 *    the reconciled live/settled params and the
 *    renderable-steps gate folded in at reconciliation);
 *  - N6 no-separator regression (live AND record render
 *    paths share the one row renderer; FadeHost and the
 *    door header carry no background/stroke);
 *  - N7 the unsettled guarantee at the model (the settle
 *    door stamps every settle path);
 *  - N8 doing-census completeness over project/src;
 *  - N9 diff-index mode-independence (§4.5 NOT changed).
 *
 * GATE CORRECTIONS this lane lands pre-freeze, each with
 * its reason recorded at its pin (sign-off of record:
 * the owner's 2026-11-19 19:10 EST "That's it" + the
 * vc105 charter): G1/G2/G3 in Vc91StepsLawFixture; G5/G6
 * in ThinkingFixture / Vc85SettleFixture /
 * Vc88DisplayFixture; G7 — census result: NO fixture pin
 * exercises settled fold/unfold through foldedDropdowns
 * (grep census over tests/fixtures: the symbol occurs in
 * no fixture), so no pin needed re-scoping; the LIVE-only
 * scope of foldedDropdowns is pinned here in N4 instead.
 * NO data-persistence pin is weakened anywhere in this
 * lane: the record's data pins stand verbatim; only the
 * resting RENDER claims moved.
 *
 * Usage: Vc105FadeFixture <tempdir> <treeRoot>
 */
object Vc105FadeFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, cond: Boolean, detail: Any? = "") {
        if (cond) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    // ---------- synthetic episode builders ----------

    private fun stepJson(
        id: String = "s1", type: String = "tool", icon: String = "terminal",
        title: String = "Running the check", state: String = "done",
        doing: String? = null, settledTs: Long = 0L,
        target: String? = null, adds: Int? = null, dels: Int? = null,
        diff: List<String>? = null
    ): JSONObject {
        val o = JSONObject()
            .put("kind", "step").put("id", id).put("type", type).put("icon", icon)
            .put("title", title).put("state", state)
        if (doing != null) o.put("doing", doing)
        if (settledTs > 0L) o.put("settledTs", settledTs)
        if (target != null) o.put("target", target)
        if (adds != null) o.put("adds", adds)
        if (dels != null) o.put("dels", dels)
        if (diff != null) o.put("diff", JSONArray(diff))
        return o
    }

    private fun thinkJson(text: String, id: String = "th1"): JSONObject =
        JSONObject().put("kind", "thinking").put("id", id).put("open", false).put("text", text)

    private fun eps(vararg es: JSONObject): JSONArray {
        val a = JSONArray()
        for (e in es) a.put(e)
        return a
    }

    private fun stepsOf(vararg es: JSONObject): List<JSONObject> = es.toList()

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args.getOrElse(1) { args.getOrElse(0) { "." } })
        fun src(name: String): String =
            File(tree, "project/src/com/nova/agent/$name").readText()
        val stepsViewSrc = src("NovaStepsView.kt")
        val mainSrc = src("NovaMainActivity.kt")

        n1HeaderPhrase()
        n1RoundTrip()
        n2FadeTiming()
        n3EndSequence()
        n4DoorMachine(stepsViewSrc, mainSrc)
        n5TickerDrive()
        n6NoSeparator(stepsViewSrc)
        n7SettleDoor()
        n8DoingCensus(tree)
        n9DiffIndex()

        println("VC105-FADE: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
        println("VC105-FADE FIXTURE: ALL PASS")
    }

    // ---------- N1: header phrase + fallback chain ----------

    private fun n1HeaderPhrase() {
        check(
            "vc105 N1: stepDoing reads the doing phrase through the null guard (mirror of stepTell)",
            NovaSteps.stepDoing(stepJson(doing = "Reading the notes")) == "Reading the notes" &&
                NovaSteps.stepDoing(stepJson(doing = "null")) == "" &&
                NovaSteps.stepDoing(stepJson()) == ""
        )
        val a = stepJson(id = "a", state = "done", doing = "First deed")
        val b = stepJson(id = "b", state = "running", doing = "Second deed")
        val c = stepJson(id = "c", state = "running", doing = "Third deed")
        val d = stepJson(id = "d", state = "done", doing = "Fourth deed")
        check(
            "vc105 N1: headerStepFor — the LAST running step wins among several running",
            NovaSteps.headerStepFor(stepsOf(a, b, c, d))?.optString("id") == "c"
        )
        check(
            "vc105 N1: headerStepFor — none running, the last step heads the header (the deed is kept at rest)",
            NovaSteps.headerStepFor(stepsOf(a, d))?.optString("id") == "d" &&
                NovaSteps.headerStepFor(emptyList()) == null
        )
        check(
            "vc105 N1: headerPhraseFor — doing wins over title (the previewed case)",
            NovaSteps.headerPhraseFor(
                stepsOf(stepJson(title = "Wrote the app screen", doing = "Writing the app screen", state = "running"))
            ) == "Writing the app screen"
        )
        check(
            "vc105 N1: headerPhraseFor — empty doing falls back to the step's title (remote frames without doing, pre-vc105 records)",
            NovaSteps.headerPhraseFor(
                stepsOf(stepJson(title = "Reading the build notes", doing = ""))
            ) == "Reading the build notes" &&
                NovaSteps.headerPhraseFor(
                    stepsOf(stepJson(title = "Reading the build notes"))
                ) == "Reading the build notes"
        )
        // RE-PIN (build 67, 2026-11-24; parent sign-off
        // listed in the lane FINAL-REPORT): the fallback's
        // last link is no longer the title-cased TOOL NAME —
        // the owner's report of 2026-11-24 00:04 EST ("why
        // its always showing the agent name in the steps")
        // retires it. The guard now falls to the step kind's
        // DOING-WORD (NovaSteps.doingWordFor): terminal reads
        // "Working in my Linux", never "Terminal".
        check(
            "vc105 N1: headerPhraseFor — the banned-word guard refuses \"Working\" (the blank-title fallback) and falls to the kind's doing-word (build 67 form)",
            NovaSteps.headerPhraseFor(
                stepsOf(stepJson(title = "", type = "tool", icon = "terminal"))
            ) == "Working in my Linux" &&
                NovaSteps.headerPhraseFor(
                    stepsOf(stepJson(title = "Working", type = "tool", icon = "terminal"))
                ) == "Working in my Linux"
        )
        check(
            "vc105 N1: headerPhraseFor — the guard refuses the wire fallback \"Working on your PC\" the same way (build 67 form: the doing-word)",
            NovaSteps.headerPhraseFor(
                stepsOf(stepJson(title = "Working on your PC", type = "step", icon = "monitor"))
            ) == "Watching your screen"
        )
        var guardHolds = true
        for (t in listOf("", "null", "Working", "Working on your PC")) {
            for ((ty, ic) in listOf("tool" to "terminal", "search" to "search", "step" to "monitor", "tool" to "folder")) {
                val p = NovaSteps.headerPhraseFor(stepsOf(stepJson(title = t, type = ty, icon = ic)))
                if (p.isEmpty() || p == "Working" || p == "Working on your PC") guardHolds = false
            }
        }
        check(
            "vc105 N1: headerPhraseFor — across the fallback sweep the phrase is never \"Working\", never the wire fallback, never empty",
            guardHolds
        )
        check(
            "vc105 N1: headerPhraseFor — an empty step list reads \"\" (no dropdown is built before the first step)",
            NovaSteps.headerPhraseFor(emptyList()) == ""
        )
        check(
            "vc105 N1: headerPhraseForEpisodes — non-renderable brain/model steps never head the header (the no-model-lines law, structural)",
            NovaSteps.headerPhraseForEpisodes(
                eps(
                    stepJson(id = "br", type = "brain", icon = "brain", title = "Local brain is answering", doing = "Brain deed"),
                    stepJson(id = "tl", doing = "Reading the file")
                )
            ) == "Reading the file" &&
                NovaSteps.headerPhraseForEpisodes(
                    eps(stepJson(id = "br", type = "model", icon = "brain", title = "Local brain is answering", doing = "Brain deed"))
                ) == ""
        )
    }

    private fun n1RoundTrip() {
        NovaSteps.beginTurn()
        val withDoing = NovaSteps.emit(
            "tool", "folder", "Read notes.md", "", tell = "I'm reading the notes now.", doing = "Reading notes.md"
        )
        check(
            "vc105 N1: emit carries doing onto the step and into its JSON; an unphrased step omits the key (the tell pattern)",
            withDoing.doing == "Reading notes.md" && withDoing.toJson().optString("doing") == "Reading notes.md"
        )
        val noDoing = NovaSteps.emit("tool", "folder", "Quiet step", "")
        check(
            "vc105 N1: doing is omitted from the JSON when empty (no empty key persisted)",
            !noDoing.toJson().has("doing") && !noDoing.toJson().has("settledTs")
        )
        withDoing.done()
        val snapEps = NovaSteps.snapshotEpisodes()
        var snapDoing = ""
        var snapSettled = 0L
        for (i in 0 until snapEps.length()) {
            val o = snapEps.optJSONObject(i) ?: continue
            if (o.optString("title") == "Read notes.md") {
                snapDoing = o.optString("doing")
                snapSettled = o.optLong("settledTs")
            }
        }
        check(
            "vc105 N1: doing and settledTs survive snapshotEpisodes — the settled record keeps the phrase and the settle stamp",
            snapDoing == "Reading notes.md" && snapSettled > 0L
        )
        NovaSteps.beginTurn()
    }

    // ---------- N2: per-step fade timing ----------

    private fun n2FadeTiming() {
        check(
            "vc105 N2: the fade constants are the preview's — 450 ms hold, 800 ms fade",
            NovaSteps.STEP_FADE_HOLD_MS == 450L && NovaSteps.FADE_MS == 800L
        )
        val ts = 10_000L
        check(
            "vc105 N2: stepFadePhase — HOLD at +0/+449, FADING at +450/+1249, GONE at +1250",
            NovaSteps.stepFadePhase("done", ts, ts) == "HOLD" &&
                NovaSteps.stepFadePhase("done", ts, ts + 449) == "HOLD" &&
                NovaSteps.stepFadePhase("done", ts, ts + 450) == "FADING" &&
                NovaSteps.stepFadePhase("fail", ts, ts + 1249) == "FADING" &&
                NovaSteps.stepFadePhase("done", ts, ts + 1250) == "GONE" &&
                NovaSteps.stepFadePhase("done", ts, ts + 999_999) == "GONE"
        )
        check(
            "vc105 N2/N7: stepFadePhase — a RUNNING step is VISIBLE at any clock, even far past a stale stamp (the unsettled guarantee)",
            NovaSteps.stepFadePhase("running", ts, ts + 999_999_999L) == "VISIBLE" &&
                NovaSteps.stepFadePhase("running", 0L, 0L) == "VISIBLE" &&
                NovaSteps.stepFadePhase("running", ts, ts) == "VISIBLE"
        )
        check(
            "vc105 N2: stepFadePhase — an unstamped settled step is VISIBLE (the live first-seen net / CLEAN mode govern it, never a fade)",
            NovaSteps.stepFadePhase("done", 0L, 999_999_999L) == "VISIBLE" &&
                NovaSteps.stepFadePhase("done", -5L, 999_999_999L) == "VISIBLE"
        )
        val start = 5_000L
        var monotonic = true
        var prev = -1f
        var now = start - 100L
        while (now <= start + 900L) {
            val p = NovaSteps.fadeProgress(start, now)
            if (p < prev) monotonic = false
            prev = p
            now += 40L
        }
        check(
            "vc105 N2: fadeProgress — 0 at/before the window start, 1 at/after its end, monotonic non-decreasing, half at the midpoint (cosine ease)",
            NovaSteps.fadeProgress(start, start - 1) == 0f &&
                NovaSteps.fadeProgress(start, start) == 0f &&
                NovaSteps.fadeProgress(start, start + 800) == 1f &&
                NovaSteps.fadeProgress(start, start + 5_000) == 1f &&
                monotonic &&
                kotlin.math.abs(NovaSteps.fadeProgress(start, start + 400) - 0.5f) < 0.001f
        )
    }

    // ---------- N3: the end sequence ----------

    private fun n3EndSequence() {
        val r = 100_000L
        val withFiles = eps(
            stepJson(id = "s1", settledTs = r, target = "/x/A.kt", adds = 3, dels = 1),
            stepJson(id = "s2", settledTs = r + 1_000, target = "/x/B.kt", adds = 2, dels = 0),
            thinkJson("weighing the two edits carefully")
        )
        val seq = NovaSteps.blockSequence(withFiles, r)
        check(
            "vc105 N3: blockSequence — lastStepGoneAt is the LAST settled step's gone instant (settledTs + 450 + 800)",
            seq.lastStepGoneAt == r + 1_000 + 1_250L
        )
        check(
            "vc105 N3: blockSequence — the bar fades after the last step (barGoneAt = lastStepGoneAt + 800) and the Thinking after the bar (+ 800)",
            seq.barGoneAt == seq.lastStepGoneAt + 800L && seq.thinkingGoneAt == seq.barGoneAt + 800L
        )
        check(
            "vc105 N3: the ordering holds at the seams — every step GONE by the bar's fade start; the tab is TAB before barGoneAt, FADING in its window, GONE at thinkingGoneAt",
            NovaSteps.stepFadePhase("done", r, seq.lastStepGoneAt) == "GONE" &&
                NovaSteps.stepFadePhase("done", r + 1_000, seq.lastStepGoneAt) == "GONE" &&
                NovaSteps.thinkingFadePhase(seq.barGoneAt - 1, seq.barGoneAt) == "TAB" &&
                NovaSteps.thinkingFadePhase(seq.barGoneAt, seq.barGoneAt) == "FADING" &&
                NovaSteps.thinkingFadePhase(seq.thinkingGoneAt - 1, seq.barGoneAt) == "FADING" &&
                NovaSteps.thinkingFadePhase(seq.thinkingGoneAt, seq.barGoneAt) == "GONE"
        )
        val noFiles = NovaSteps.blockSequence(
            eps(stepJson(id = "s1", settledTs = r), thinkJson("words with no file changes")), r
        )
        check(
            "vc105 N3: no-files case — barGoneAt == lastStepGoneAt (no bar window is invented), the Thinking still fades after it",
            noFiles.barGoneAt == noFiles.lastStepGoneAt && noFiles.thinkingGoneAt == noFiles.barGoneAt + 800L
        )
        val noSteps = NovaSteps.blockSequence(eps(thinkJson("a quiet answer, thought through")), r)
        check(
            "vc105 N3: no-steps case — the anchors derive from runSettledTs (lastStepGoneAt == runSettledTs)",
            noSteps.lastStepGoneAt == r && noSteps.barGoneAt == r && noSteps.thinkingGoneAt == r + 800L
        )
        val legacy = NovaSteps.blockSequence(
            eps(stepJson(id = "old", settledTs = 0L), thinkJson("an old record's words")), 0L
        )
        check(
            "vc105 N3: legacy case (runSettledTs == 0, no stamps) — the sequence reads complete (0,0,0): no historical record replays an animation",
            legacy == NovaSteps.BlockSequence(0L, 0L, 0L)
        )
        val textless = NovaSteps.blockSequence(
            eps(stepJson(id = "s1", settledTs = r, target = "/x/A.kt", adds = 1), thinkJson("")), r
        )
        check(
            "vc105 N3: text-less thinking — thinkingGoneAt == barGoneAt (nothing waits for a fade that has nothing to fade)",
            textless.thinkingGoneAt == textless.barGoneAt && textless.barGoneAt == textless.lastStepGoneAt + 800L
        )
        val runningIgnored = NovaSteps.blockSequence(
            eps(
                stepJson(id = "run", state = "running", settledTs = r + 50_000),
                stepJson(id = "done1", settledTs = r)
            ), r
        )
        check(
            "vc105 N3: a running step never anchors the sequence (its stamp is structurally 0; a synthetic stale stamp is ignored)",
            runningIgnored.lastStepGoneAt == r + 1_250L
        )
    }

    // ---------- N4: the door state machine ----------

    private fun n4DoorMachine(stepsViewSrc: String, mainSrc: String) {
        val r = 100_000L
        val gone = r + 10_000L // a thinkingGoneAt safely past every `now` below unless stated
        check(
            "vc105 N4: blockMode — LIVE (live feed, turn running) and LIVE_ORPHAN (live feed, turn over, undrained)",
            NovaSteps.blockMode(live = true, settled = false, recordOpen = false, runSettledTs = 0L, thinkingGoneAt = 0L, nowMs = r) == "LIVE" &&
                NovaSteps.blockMode(live = false, settled = false, recordOpen = false, runSettledTs = 0L, thinkingGoneAt = 0L, nowMs = r) == "LIVE_ORPHAN"
        )
        check(
            "vc105 N4: blockMode — TRANSITIONAL while a settled block's sequence still plays; CLEAN once the clock passes thinkingGoneAt (clock-derived, never stored)",
            NovaSteps.blockMode(live = false, settled = true, recordOpen = false, runSettledTs = r, thinkingGoneAt = gone, nowMs = gone - 1) == "TRANSITIONAL" &&
                NovaSteps.blockMode(live = false, settled = true, recordOpen = false, runSettledTs = r, thinkingGoneAt = gone, nowMs = gone) == "CLEAN" &&
                NovaSteps.blockMode(live = false, settled = true, recordOpen = false, runSettledTs = r, thinkingGoneAt = gone, nowMs = gone + 999_999) == "CLEAN"
        )
        check(
            // CORRECTION (vc112, pre-freeze): authority —
            // the vc112 charter + the owner's 2026-11-19
            // 23:26 EST folded-at-rest amendment and the
            // vc112 design Q2 / resting-state sections.
            // The vc105 case asserted RECORD for
            // recordOpen = true inside the sequence window
            // (nowMs = gone - 1). Under the amendment,
            // TRANSITIONAL outranks RECORD while
            // nowMs < thinkingGoneAt, so that case now
            // yields TRANSITIONAL — a tap during the end
            // sequence does not freeze the block open.
            // Re-scoped at equal strength: TRANSITIONAL is
            // asserted inside the window, RECORD is asserted
            // at/after thinkingGoneAt (reachable from
            // TRANSITIONAL once the sequence completes, and
            // from CLEAN), and closing always lands CLEAN.
            // Vc112StepsFixture F8 pins the same table.
            "vc105 N4: blockMode — TRANSITIONAL outranks RECORD while nowMs < thinkingGoneAt; RECORD is reachable at/after thinkingGoneAt (from TRANSITIONAL once the sequence completes, and from CLEAN), and closing always lands CLEAN",
            NovaSteps.blockMode(live = false, settled = true, recordOpen = true, runSettledTs = r, thinkingGoneAt = gone, nowMs = gone - 1) == "TRANSITIONAL" &&
                NovaSteps.blockMode(live = false, settled = true, recordOpen = true, runSettledTs = r, thinkingGoneAt = gone, nowMs = r) == "TRANSITIONAL" &&
                NovaSteps.blockMode(live = false, settled = true, recordOpen = true, runSettledTs = r, thinkingGoneAt = gone, nowMs = gone) == "RECORD" &&
                NovaSteps.blockMode(live = false, settled = true, recordOpen = true, runSettledTs = r, thinkingGoneAt = gone, nowMs = gone + 999_999) == "RECORD" &&
                NovaSteps.blockMode(live = false, settled = true, recordOpen = false, runSettledTs = r, thinkingGoneAt = gone, nowMs = gone + 999_999) == "CLEAN"
        )
        check(
            "vc105 N4: blockMode — anchor-less settled blocks (notes, pre-vc105 records: runSettledTs == 0) rest CLEAN at every clock; the folded zero-anchor guard keeps a stamped-less positive-runSettledTs block CLEAN too",
            NovaSteps.blockMode(live = false, settled = true, recordOpen = false, runSettledTs = 0L, thinkingGoneAt = 0L, nowMs = 0L) == "CLEAN" &&
                NovaSteps.blockMode(live = false, settled = true, recordOpen = false, runSettledTs = 0L, thinkingGoneAt = 0L, nowMs = -9_999L) == "CLEAN" &&
                NovaSteps.blockMode(live = false, settled = true, recordOpen = false, runSettledTs = r, thinkingGoneAt = 0L, nowMs = 0L) == "CLEAN"
        )
        // Rebuild behaviour: recordOpen is activity-instance
        // state. Simulating a rebuild = the same persisted
        // inputs with recordOpen cleared: the block renders
        // CLEAN, and the record's DATA is untouched (the
        // episodes array the door reads is the same array).
        val record = eps(
            stepJson(id = "s1", settledTs = r, doing = "Writing the screen", target = "/x/A.kt", adds = 4, dels = 1, diff = listOf("+ val x = 1")),
            thinkJson("the full reasoning, kept whole")
        )
        val before = record.toString()
        val openMode = NovaSteps.blockMode(live = false, settled = true, recordOpen = true, runSettledTs = r, thinkingGoneAt = gone, nowMs = gone + 5_000)
        val rebuiltMode = NovaSteps.blockMode(live = false, settled = true, recordOpen = false, runSettledTs = r, thinkingGoneAt = gone, nowMs = gone + 5_000)
        check(
            "vc105 N4: rebuild behaviour — a RECORD block whose recordOpen state is lost (activity rebuild / process death) renders CLEAN, with the record's data intact behind one tap (same episodes, byte-identical)",
            openMode == "RECORD" && rebuiltMode == "CLEAN" && record.toString() == before &&
                NovaSteps.headerPhraseForEpisodes(record) == "Writing the screen" &&
                NovaStepsView.filesSummaryFor(record) == Triple(1, 4, 1)
        )
        check(
            "vc105 N4: rebuild behaviour — TRANSITIONAL resumes from the persisted anchors after a rebuild (same inputs, later clock: still TRANSITIONAL inside the window, CLEAN after it)",
            NovaSteps.blockMode(live = false, settled = true, recordOpen = false, runSettledTs = r, thinkingGoneAt = gone, nowMs = r + 1_000) == "TRANSITIONAL" &&
                NovaSteps.blockMode(live = false, settled = true, recordOpen = false, runSettledTs = r, thinkingGoneAt = gone, nowMs = gone) == "CLEAN"
        )
        check(
            "vc105 N4: the thinking-only door — its phrase is the coined \"Answering\" and its key is the thinking episode's id (renderer source legs)",
            NovaStepsView.THINKING_ONLY_PHRASE == "Answering" &&
                stepsViewSrc.contains("firstThinkingWithWords!!.optString(\"id\")") &&
                stepsViewSrc.contains("doorHeaderView(") &&
                stepsViewSrc.contains("THINKING_ONLY_PHRASE")
        )
        check(
            "vc105 N4/G7: foldedDropdowns governs LIVE only — the settled door rides recordOpen/toggleRecordOpen in the activity, and the renderer's settled tap routes to onToggleRecord (source legs; G7 census: no fixture pin exercised settled fold through foldedDropdowns, so the LIVE scope is pinned here)",
            mainSrc.contains("private val recordOpen = HashSet<String>()") &&
                mainSrc.contains("private fun toggleRecordOpen(key: String)") &&
                stepsViewSrc.contains("if (liveMode) onToggleDropdown(key) else onToggleRecord(key)") &&
                stepsViewSrc.contains("val folded = liveMode && foldedDropdowns.contains(key)")
        )
    }

    // ---------- N5: the ticker drive condition ----------

    private fun n5TickerDrive() {
        val r = 100_000L
        val liveBlock = eps(stepJson(id = "s1", settledTs = r))
        check(
            "vc105 N5: fadePending — true through a live step's HOLD and FADING windows (the ticker must run through the hold or the fade never starts)",
            NovaSteps.fadePending(liveBlock, runSettledTs = 0L, recordOpen = false, nowMs = r) &&
                NovaSteps.fadePending(liveBlock, runSettledTs = 0L, recordOpen = false, nowMs = r + 449) &&
                NovaSteps.fadePending(liveBlock, runSettledTs = 0L, recordOpen = false, nowMs = r + 450) &&
                NovaSteps.fadePending(liveBlock, runSettledTs = 0L, recordOpen = false, nowMs = r + 1_249)
        )
        check(
            "vc105 N5: fadePending — false before any settle (nothing settled, nothing stamped) and false once the step is GONE",
            !NovaSteps.fadePending(eps(stepJson(id = "s1", state = "running")), runSettledTs = 0L, recordOpen = false, nowMs = r) &&
                !NovaSteps.fadePending(liveBlock, runSettledTs = 0L, recordOpen = false, nowMs = r + 1_250)
        )
        val settledBlock = eps(
            stepJson(id = "s1", settledTs = r, target = "/x/A.kt", adds = 1),
            thinkJson("reasoning that fades last")
        )
        val seq = NovaSteps.blockSequence(settledBlock, r)
        check(
            "vc105 N5: fadePending (settled call shape, live=false/settled=true as the activity passes) — true through the bar and thinking tail windows, false at thinkingGoneAt (the ticker stops itself)",
            NovaSteps.fadePending(settledBlock, runSettledTs = r, recordOpen = false, nowMs = seq.lastStepGoneAt, live = false, settled = true) &&
                NovaSteps.fadePending(settledBlock, runSettledTs = r, recordOpen = false, nowMs = seq.barGoneAt, live = false, settled = true) &&
                NovaSteps.fadePending(settledBlock, runSettledTs = r, recordOpen = false, nowMs = seq.thinkingGoneAt - 1, live = false, settled = true) &&
                !NovaSteps.fadePending(settledBlock, runSettledTs = r, recordOpen = false, nowMs = seq.thinkingGoneAt, live = false, settled = true)
        )
        check(
            // CORRECTION (vc112, pre-freeze): authority —
            // the vc112 charter + the owner's 2026-11-19
            // 23:26 EST folded-at-rest amendment and the
            // vc112 design Q2 / resting-state sections
            // (design leg 2). The vc105 case asserted
            // fadePending == false for recordOpen = true
            // inside the sequence window under the label
            // "a resting or reopened block never drives
            // the ticker". Under the amendment that is no
            // longer true inside the window: a reopened
            // block whose end sequence is still playing
            // (TRANSITIONAL) DOES drive the ticker, so the
            // sequence completes and the block folds.
            // False in RECORD and in CLEAN modes stands.
            // Re-scoped at equal strength: the mode-based
            // assertions stand (RECORD at/after
            // thinkingGoneAt -> false, CLEAN -> false, and
            // the LIVE recordOpen early return -> false),
            // and the inside-the-sequence recordOpen case
            // now expects true. Vc112StepsFixture F8 pins
            // the same table.
            "vc105 N5: fadePending — false in RECORD and in CLEAN, true for a reopened block whose end sequence is still playing (TRANSITIONAL drives the ticker so the sequence completes and the block folds; a resting record never does)",
            NovaSteps.fadePending(settledBlock, runSettledTs = r, recordOpen = true, nowMs = r + 100, live = false, settled = true) &&
                !NovaSteps.fadePending(settledBlock, runSettledTs = r, recordOpen = true, nowMs = seq.thinkingGoneAt, live = false, settled = true) &&
                !NovaSteps.fadePending(settledBlock, runSettledTs = r, recordOpen = true, nowMs = seq.thinkingGoneAt + 60_000, live = false, settled = true) &&
                !NovaSteps.fadePending(settledBlock, runSettledTs = r, recordOpen = false, nowMs = seq.thinkingGoneAt + 60_000, live = false, settled = true) &&
                !NovaSteps.fadePending(settledBlock, runSettledTs = 0L, recordOpen = true, nowMs = r + 100, live = true, settled = false) &&
                !NovaSteps.fadePending(eps(stepJson(id = "n1", settledTs = r)), runSettledTs = 0L, recordOpen = false, nowMs = r + 100, live = false, settled = true)
        )
        check(
            "vc105 N5: fadePending — the renderable-steps gate folded in at reconciliation: a brain/model step's window alone never drives the ticker",
            !NovaSteps.fadePending(
                eps(stepJson(id = "br", type = "brain", icon = "brain", settledTs = r)),
                runSettledTs = 0L, recordOpen = false, nowMs = r + 100
            ) &&
                !NovaSteps.fadePending(
                    eps(stepJson(id = "mo", type = "model", icon = "brain", settledTs = r)),
                    runSettledTs = 0L, recordOpen = false, nowMs = r + 100
                )
        )
    }

    // ---------- N6: no-separator regression ----------

    private fun n6NoSeparator(stepsViewSrc: String) {
        val rowFn = stepsViewSrc.substringAfter("private fun stepRowView").substringBefore("private fun stepBadgeView")
        check(
            "vc105 N6: no hairline/divider in the step rows — the renderer contains no hairline( call and the row builds no divider element (the vc94 Order 6 property, live AND record paths: both render rows through this one stepRowView)",
            !stepsViewSrc.contains("hairline(") && !stepsViewSrc.contains("NovaUi.hairline") &&
                !rowFn.contains("val divider") && !rowFn.contains("addView(divider")
        )
        val fadeHostBody = stepsViewSrc.substringAfter("private class FadeHost").substringBefore("\n/**")
        check(
            "vc105 N6: FadeHost carries NO background, NO stroke, NO padding of its own (the only new separator risk in vc105, closed structurally — Track B §5.3)",
            fadeHostBody.isNotEmpty() &&
                !fadeHostBody.contains("setBackground") && !fadeHostBody.contains(".background") &&
                !fadeHostBody.contains("rounded(") && !fadeHostBody.contains("setStroke") &&
                !fadeHostBody.contains("setPadding")
        )
        val doorHeaderBody = stepsViewSrc.substringAfter("private fun doorHeaderView").substringBefore("private fun dropdownView")
        check(
            "vc105 N6: the door-header construction (steps dropdown + thinking-only door) sets no background and no stroke — the header stays flat on the chat",
            doorHeaderBody.isNotEmpty() &&
                !doorHeaderBody.contains(".background") && !doorHeaderBody.contains("rounded(") &&
                !doorHeaderBody.contains("setBackground")
        )
        val termBody = stepsViewSrc.substringAfter("private fun terminalBlockView").substringBefore("private fun editorBlockView")
        val editBody = stepsViewSrc.substringAfter("private fun editorBlockView").substringBefore("private fun statusBarView")
        val barBody = stepsViewSrc.substringAfter("private fun statusBarView").substringBefore("fun showDiffIndex")
        check(
            "vc105 N6: the inside-piece strokes of Track B §5.2 still stand (terminal block, editor block and the blue bar keep their own outlines — boxes only on the inside pieces)",
            termBody.contains("NovaUi.rounded(") && editBody.contains("NovaUi.rounded(") && barBody.contains("NovaUi.rounded(")
        )
    }

    // ---------- N7: the settle door stamps every settle path ----------

    private fun n7SettleDoor() {
        NovaSteps.beginTurn()
        val doneStep = NovaSteps.emit("tool", "terminal", "Door check done", "true")
        check(
            "vc105 N7: a running step carries settledTs == 0 (nothing to fade from)",
            doneStep.settledTs == 0L && doneStep.toJson().optLong("settledTs") == 0L
        )
        doneStep.done()
        check(
            "vc105 N7: done() stamps settledTs through the settle door",
            doneStep.settledTs > 0L && doneStep.toJson().optLong("settledTs") == doneStep.settledTs
        )
        val failStep = NovaSteps.emit("tool", "terminal", "Door check fail", "false")
        failStep.fail("boom")
        check(
            "vc105 N7: fail() stamps settledTs through the same door",
            failStep.settledTs > 0L && failStep.state == "fail"
        )
        val stampedAt = doneStep.settledTs
        doneStep.done()
        check(
            "vc105 N7: first settle wins — a second settle does not move the stamp (the fade cannot restart)",
            doneStep.settledTs == stampedAt
        )
        doneStep.settle("running")
        check(
            "vc105 N7: a step returned to running through the settle door carries settledTs == 0 (no stale stamp can fade a live step)",
            doneStep.state == "running" && doneStep.settledTs == 0L &&
                NovaSteps.stepFadePhase(doneStep.state, doneStep.settledTs, Long.MAX_VALUE / 2) == "VISIBLE"
        )
        NovaSteps.beginTurn()

        // Wire paths (emitRemote): creation-settle, the
        // completion event, the named-step settle and the
        // settled-copy collapse each stamp through the door.
        NovaSteps.beginTurn()
        val wireDone = NovaSteps.emitRemote(
            JSONObject().put("type", "step").put("step", "Wire created").put("kind", "done")
                .put("doing", "Shipping the wire step").put("ts", 1700001000000L)
        )
        check(
            "vc105 N7: a wire frame settled at creation is stamped — and its doing phrase lands on the step",
            wireDone.state == "done" && wireDone.settledTs > 0L && wireDone.doing == "Shipping the wire step"
        )
        val wireRun = NovaSteps.emitRemote(
            JSONObject().put("type", "step").put("step", "Wire running").put("kind", "start").put("ts", 1700001001000L)
        )
        check(
            "vc105 N7: a running wire step carries settledTs == 0",
            wireRun.state == "running" && wireRun.settledTs == 0L
        )
        val wireNamed = NovaSteps.emitRemote(
            JSONObject().put("type", "step").put("step", "Wire running").put("kind", "failed").put("ts", 1700001002000L)
        )
        check(
            "vc105 N7: a named-step wire settle stamps the named step in place",
            wireNamed.id == wireRun.id && wireNamed.state == "fail" && wireNamed.settledTs > 0L
        )
        val wireCompletion = NovaSteps.emitRemote(
            JSONObject().put("type", "step").put("step", "Wire second").put("kind", "start").put("ts", 1700001003000L)
        )
        val completion = NovaSteps.emitRemote(
            JSONObject().put("type", "step").put("kind", "done").put("ts", 1700001004000L)
        )
        check(
            "vc105 N7: a nameless completion event settles (and stamps) the running PC step",
            completion.id == wireCompletion.id && completion.state == "done" && completion.settledTs > 0L
        )
        NovaSteps.beginTurn()
        val collapseRun = NovaSteps.emitRemote(
            JSONObject().put("type", "step").put("step", "Collapse me").put("kind", "start")
                .put("path", "/pc/A.kt").put("ts", 1700001005000L)
        )
        val collapse = NovaSteps.emitRemote(
            JSONObject().put("type", "step").put("title", "Collapse me").put("state", "done")
                .put("path", "/pc/A.kt").put("text", "filled detail").put("doing", "Collapsing the copy")
                .put("ts", 1700001006000L)
        )
        check(
            "vc105 N7: the settled-copy collapse settles (and stamps) the running step in place — and copies its doing phrase when the live step has none",
            collapse.id == collapseRun.id && collapse.state == "done" && collapse.settledTs > 0L &&
                collapse.doing == "Collapsing the copy"
        )
        NovaSteps.beginTurn()
    }

    // ---------- N8: the doing census ----------

    /**
     * The argument-list span (parens included) of the call
     * whose '(' sits at [openIdx] in [text]. Parens are
     * counted in code only: string/char literals, raw
     * strings, string templates and comments are walked
     * with a small state machine so a paren inside a tell
     * sentence never ends the span early.
     */
    private fun callSpan(text: String, openIdx: Int): String {
        // Frame kinds on the context stack.
        val code = 0; val str = 1; val raw = 2; val chr = 3
        val kinds = ArrayList<Int>()
        val braces = ArrayList<Int>() // template brace depth per code frame
        kinds.add(code); braces.add(0)
        var depth = 0
        var i = openIdx
        while (i < text.length) {
            val c = text[i]
            val top = kinds[kinds.size - 1]
            when (top) {
                code -> {
                    when {
                        c == '/' && i + 1 < text.length && text[i + 1] == '/' -> {
                            while (i < text.length && text[i] != '\n') i++
                            continue
                        }
                        c == '/' && i + 1 < text.length && text[i + 1] == '*' -> {
                            var d = 1; i += 2
                            while (i < text.length && d > 0) {
                                if (text[i] == '/' && i + 1 < text.length && text[i + 1] == '*') { d++; i += 2 }
                                else if (text[i] == '*' && i + 1 < text.length && text[i + 1] == '/') { d--; i += 2 }
                                else i++
                            }
                            continue
                        }
                        c == '"' && i + 2 < text.length && text[i + 1] == '"' && text[i + 2] == '"' -> {
                            kinds.add(raw); braces.add(0); i += 3; continue
                        }
                        c == '"' -> { kinds.add(str); braces.add(0); i++; continue }
                        c == '\'' -> { kinds.add(chr); braces.add(0); i++; continue }
                        c == '(' -> depth++
                        c == ')' -> {
                            depth--
                            if (depth == 0) return text.substring(openIdx, i + 1)
                        }
                        c == '{' -> if (braces[braces.size - 1] >= 0) braces[braces.size - 1] = braces[braces.size - 1] + 1
                        c == '}' -> {
                            val b = braces[braces.size - 1]
                            if (kinds.size > 1 && b == 0) {
                                // closing a string template: back to the string
                                kinds.removeAt(kinds.size - 1); braces.removeAt(braces.size - 1)
                            } else if (b > 0) {
                                braces[braces.size - 1] = b - 1
                            }
                        }
                    }
                }
                str -> {
                    when {
                        c == '\\' -> { i += 2; continue }
                        c == '"' -> { kinds.removeAt(kinds.size - 1); braces.removeAt(braces.size - 1) }
                        c == '$' && i + 1 < text.length && text[i + 1] == '{' -> {
                            kinds.add(code); braces.add(0); i += 2; continue
                        }
                    }
                }
                raw -> {
                    if (c == '"' && i + 2 < text.length && text[i + 1] == '"' && text[i + 2] == '"') {
                        kinds.removeAt(kinds.size - 1); braces.removeAt(braces.size - 1); i += 3; continue
                    }
                    if (c == '$' && i + 1 < text.length && text[i + 1] == '{') {
                        kinds.add(code); braces.add(0); i += 2; continue
                    }
                }
                chr -> {
                    when {
                        c == '\\' -> { i += 2; continue }
                        c == '\'' -> { kinds.removeAt(kinds.size - 1); braces.removeAt(braces.size - 1) }
                    }
                }
            }
            i++
        }
        return text.substring(openIdx)
    }

    /** Every call span of [needle] (needle ends with '(') in [text]. */
    private fun callSpans(text: String, needle: String): List<String> {
        val out = ArrayList<String>()
        var from = 0
        while (true) {
            val idx = text.indexOf(needle, from)
            if (idx < 0) break
            out.add(callSpan(text, idx + needle.length - 1))
            from = idx + needle.length
        }
        return out
    }

    /** The first string literal inside a call span (the emit type argument). */
    private fun firstStringOf(span: String): String {
        val q = span.indexOf('"')
        if (q < 0) return ""
        val end = span.indexOf('"', q + 1)
        return if (end < 0) "" else span.substring(q + 1, end)
    }

    /**
     * The top-level arguments of a call span (the span
     * includes its outer parens), split on the commas that
     * sit at the span's own depth. String/char literals and
     * comments are skipped, so a comma inside a tell
     * sentence never splits an argument, and brackets of
     * every kind nest. Used by the Java leg of the census
     * below: Java calls are positional, so for Java
     * "carries the doing argument" is an argument-COUNT
     * fact (emit: the 6th of 6; emitTool: the 9th of 9),
     * not a `doing=` name fact as in Kotlin.
     */
    private fun topLevelArgs(span: String): List<String> {
        val args = ArrayList<String>()
        var depth = 0
        var start = -1 // index just past the call's opening '('
        var i = 0
        while (i < span.length) {
            val c = span[i]
            when {
                c == '/' && i + 1 < span.length && span[i + 1] == '/' -> {
                    while (i < span.length && span[i] != '\n') i++
                    continue
                }
                c == '/' && i + 1 < span.length && span[i + 1] == '*' -> {
                    var d = 1; i += 2
                    while (i < span.length && d > 0) {
                        if (span[i] == '/' && i + 1 < span.length && span[i + 1] == '*') { d++; i += 2 }
                        else if (span[i] == '*' && i + 1 < span.length && span[i + 1] == '/') { d--; i += 2 }
                        else i++
                    }
                    continue
                }
                c == '"' -> {
                    i++
                    while (i < span.length && span[i] != '"') {
                        if (span[i] == '\\') i++
                        i++
                    }
                }
                c == '\'' -> {
                    i++
                    while (i < span.length && span[i] != '\'') {
                        if (span[i] == '\\') i++
                        i++
                    }
                }
                c == '(' || c == '[' || c == '{' -> {
                    depth++
                    if (depth == 1 && start < 0) start = i + 1
                }
                c == ')' || c == ']' || c == '}' -> {
                    depth--
                    if (depth == 0 && start >= 0) {
                        args.add(span.substring(start, i))
                        start = -1
                    }
                }
                c == ',' && depth == 1 && start >= 0 -> {
                    args.add(span.substring(start, i))
                    start = i + 1
                }
            }
            i++
        }
        val trimmed = args.map { it.trim() }
        return if (trimmed.size == 1 && trimmed[0].isEmpty()) emptyList() else trimmed
    }

    private fun n8DoingCensus(tree: File) {
        val srcRoot = File(tree, "project/src")
        val ktFiles = ArrayList<File>()
        srcRoot.walkTopDown().filter { it.isFile && it.name.endsWith(".kt") }.forEach { ktFiles.add(it) }
        check("vc105 N8: the census walks the production sources", ktFiles.size > 20, "files=${ktFiles.size}")

        var total = 0
        val exemptTitles = ArrayList<String>()
        val unphrased = ArrayList<String>()
        for (f in ktFiles) {
            val text = f.readText()
            for (needle in listOf("NovaSteps.emit(", "NovaSteps.emitTool(")) {
                for (span in callSpans(text, needle)) {
                    total++
                    val type = firstStringOf(span)
                    if (type == "model" || type == "brain") {
                        // Exempt — non-renderable (W1's listed
                        // model/brain sites): the step can never
                        // head a header or appear in a record.
                        val title = span.substringAfter('"', "").let {
                            // second string literal = icon; third = title — record the span head instead
                            span.take(120).replace('\n', ' ')
                        }
                        exemptTitles.add("${f.name}: $title")
                    } else if (!span.contains("doing")) {
                        unphrased.add("${f.name}: ${span.take(100).replace('\n', ' ')}")
                    }
                }
            }
        }
        check(
            "vc105 N8: every non-exempt NovaSteps.emit/emitTool call site in project/src carries doing= (a new emit site without a phrase fails the battery instead of silently degrading the header)",
            unphrased.isEmpty(), unphrased.joinToString(" | ")
        )
        check(
            "vc105 N8: the exempt set is exactly W1's five listed model/brain sites (NovaChat ×4 + NovaLfm3Router ×1) — no other site is exempt, and no new model/brain site slips in unphrased",
            exemptTitles.size == 5 &&
                exemptTitles.count { it.startsWith("NovaChat.kt") } == 4 &&
                exemptTitles.count { it.startsWith("NovaLfm3Router.kt") } == 1,
            exemptTitles.joinToString(" | ")
        )
        // vc111 re-pin 2026-11-20: the census grows by vc111's chartered steer emit in NovaChat ("Steer landed — his message joined this turn", doing = "Folding in his steer", NovaChat.kt:3978-3984) — 48 -> 49.
        check(
            // vc129-freeze re-pin (merge of the vc128 + vc129
            // corrections, both pre-freeze on their lanes; the
            // census below was re-derived from the MERGED
            // production sources by this fixture's own method
            // — every NovaSteps.emit(/emitTool( call span in
            // project/src/*.kt, exempt = first-literal type
            // model/brain): the chat-edit turn emits its own
            // step in NovaChat's executeTool (vc128, phrased,
            // doing = "Editing that message") and the book
            // tool emits its own step in NovaChat (vc129,
            // phrased, carries doing=) — the surface of record
            // grows by exactly those two, 48 -> 50 (per-file:
            // NovaChat.kt 30 -> 32 spans by the same count,
            // every other file unchanged; the exempt set is
            // unchanged at 5). The census's intent (every
            // site phrased, the exempt set exact) stands at
            // the new count.
            // vc118-B freeze re-pin (pre-freeze, this freeze):
            // the surface grows by exactly the seven connector
            // dispatch arms' step sites in NovaChat (github,
            // plaid, spotify, dropbox, zoom, instagram,
            // facebook) — 50 -> 57; every new site carries its
            // doing= phrase (pinned by the check above).
            // vc111 freeze re-pin (pre-freeze, 2026-11-21):
            // vc111's chartered steer emit lands in NovaChat
            // ("Steer landed — his message joined this turn",
            // doing = "Folding in his steer") — 57 -> 58,
            // re-derived by this fixture's own method over the
            // merged sources (NovaChat.kt 39 -> 40 spans, every
            // other file at its chain count; the exempt set is
            // unchanged at 5).
            // CHAT-RENDER FREEZE LEDGER ADDITION (2026-11-22,
            // pre-freeze): the live-diff step coupling lands
            // in NovaLiveDiff (the stream emits its step with
            // doing = "Correcting the diff", phrased) — 58 ->
            // 59, re-derived by this fixture's own method over
            // the merged sources (NovaLiveDiff.kt 0 -> 1 span,
            // every other file at its chain count; the exempt
            // set is unchanged at 5).
            // PHONE HANDS FREEZE LEDGER ADDITION (2026-11-22,
            // pre-freeze): the phone-hands runHands emit site
            // (the chartered steps surface for her hands'
            // work, prepared lane 2026-11-21) joins the same
            // census — 59 -> 60; the phrased count grows with
            // it, 54 -> 55; the exempt set is unchanged at 5.
            // SELF-VIEW FREEZE LEDGER ADDITION (2026-11-23,
            // pre-freeze): the self-view tool's own step site
            // lands in NovaSelfView (its look / shot / open /
            // set steps carry their doing= phrase) — 60 -> 61;
            // the phrased count grows with it, 55 -> 56; the
            // exempt set is unchanged at 5.
            // CLI-ANYTHING FREEZE LEDGER ADDITION (2026-11-23,
            // pre-freeze): the cli_hub dispatch branch's own
            // step site lands in NovaChat's executeTool (its
            // step carries its doing= phrase) — 61 -> 62; the
            // phrased count grows with it, 56 -> 57; the
            // exempt set is unchanged at 5.
            // SNAGA FREEZE LEDGER ADDITION (2026-11-23,
            // pre-freeze): the snaga_bridge dispatch branch's
            // own step site lands in NovaChat's executeTool
            // (its step carries its doing= phrase) — 62 -> 63;
            // the phrased count grows with it, 57 -> 58; the
            // exempt set is unchanged at 5.
            // BUILD 65 FREEZE RE-PIN Q4 (2026-11-23; gate-expectation fence, parent sign-off of record in
            // FREEZE-REPORT.md): the census is re-derived on the merged 157 tree by this fixture's own
            // method — 63 -> 69 direct call sites: NovaChat.kt +2 (the §6 self-drive and §11
            // self-maintenance dispatch step sites), NovaSelfDrive.kt +3 (§6's own step sites),
            // NovaUpdate.kt +1 (§9's update step site); every new site carries its doing= phrase (pinned
            // by the check above), the phrased count grows 58 -> 64, and the exempt set is unchanged at 5.
            "vc105 N8: the census found the emit surface of record (69 direct call sites: 41 of record at vc105 + the vc109 generate_image step site + the six vc118-A mail step sites + the vc128 edit step site + the vc129 book step site + the seven vc118-B connector step sites + vc111's chartered steer emit + the chat-render live-diff step site + the phone-hands runHands emit + the self-view step site + the cli-hub step site + the snaga step site + build 65's six chartered step sites (NovaChat +2, NovaSelfDrive +3, NovaUpdate +1); 64 phrased incl. the three helper-door forwards + 5 exempt)",
            // PHONE HANDS FREEZE CORRECTION (2026-11-22,
            // pre-freeze): the comparison follows the ledger
            // above — 60. (The port's first form carried the
            // tip's 59 comparison under the updated ledger
            // text; the census measures 60 on this tree.)
            // SELF-VIEW FREEZE CORRECTION (2026-11-23,
            // pre-freeze): the comparison follows the ledger
            // above — 61.
            // CLI-ANYTHING FREEZE CORRECTION (2026-11-23,
            // pre-freeze): the comparison follows the ledger
            // above — 62.
            // SNAGA FREEZE CORRECTION (2026-11-23,
            // pre-freeze): the comparison follows the ledger
            // above — 63.
            // BUILD 65 FREEZE CORRECTION Q4 (2026-11-23):
            // the comparison follows the ledger above — 69.
            total == 69, "total=$total"
        )

        // Helper doors: the definition forwards its doing
        // param into the emit (already covered above — the
        // three internal emits carry "doing = doing"), and
        // every CALLER of each door carries doing= itself.
        val doorsSrc = File(srcRoot, "com/nova/agent/NovaChatDoors.kt").readText()
        val phoneSrc = File(srcRoot, "com/nova/agent/NovaPhoneTools.kt").readText()
        val calSrc = File(srcRoot, "com/nova/agent/NovaCalendarDoor.kt").readText()
        check(
            "vc105 N8: the three helper doors forward the param (doorStep / runTool / the calendar step door each declare doing and pass doing = doing)",
            doorsSrc.contains("doing: String = \"\"") && doorsSrc.contains("doing = doing") &&
                phoneSrc.contains("doing: String = \"\"") && phoneSrc.contains("doing = doing") &&
                calSrc.contains("doing: String = \"\"") && calSrc.contains("doing = doing")
        )
        val doorCallers = callSpans(doorsSrc, "doorStep(").filter { !it.contains("icon: String") }
        check(
            // vc117 gate-expectation correction, pre-freeze
            // (2026-11-20): one chartered doorStep caller is
            // added — the repo clone door's startClone step,
            // which carries doing= — 28 -> 29 callers.
            // BUILD 59 FREEZE RE-PIN (2026-11-23, pre-freeze):
            // one more chartered doorStep caller is added —
            // the rooted-permission grant walkthrough's step
            // in NovaChatDoors (the direct-doors piece), which
            // carries doing= — 29 -> 30 callers.
            // BUILD 65 FREEZE RE-PIN Q4 (2026-11-23; parent
            // sign-off of record): one more chartered doorStep
            // caller is added — §10's build_project door step
            // in NovaChatDoors ("I'm building $project right
            // here on your phone now.", doing = "Building
            // $project") — 30 -> 31 callers.
            "vc105 N8: every doorStep caller carries doing= (31 callers of record)",
            doorCallers.size == 31 && doorCallers.all { it.contains("doing") },
            "callers=${doorCallers.size}"
        )
        val runToolCallers = callSpans(phoneSrc, "runTool(").filter { !it.contains("icon: String") }
        check(
            "vc105 N8: every runTool caller carries doing= (8 callers of record)",
            runToolCallers.size == 8 && runToolCallers.all { it.contains("doing") },
            "callers=${runToolCallers.size}"
        )
        // The calendar door's step( helper: bare `step(` calls
        // in NovaCalendarDoor.kt only (preceding char not a
        // word char or dot), definition excluded.
        val calCallers = ArrayList<String>()
        var from = 0
        while (true) {
            val idx = calSrc.indexOf("step(", from)
            if (idx < 0) break
            val prev = if (idx > 0) calSrc[idx - 1] else ' '
            if (!prev.isLetterOrDigit() && prev != '_' && prev != '.') {
                val span = callSpan(calSrc, idx + 4)
                if (!span.contains("title: String")) calCallers.add(span)
            }
            from = idx + 5
        }
        check(
            "vc105 N8: every caller of the calendar step door carries doing= (10 callers of record — the third helper door Track B did not name, censused by W1)",
            calCallers.size == 10 && calCallers.all { it.contains("doing") },
            "callers=${calCallers.size}"
        )

        // Java leg (W-fix, coordinator-ruled, closing the
        // gap W3 §1 found and reported unfixed): the census
        // above walks .kt only, so the tree's Java callers
        // sat outside it twice over — the scheduled-job
        // emit broke the build at javac (5 args against the
        // strict 6-arg signature; no @JvmOverloads, by
        // ruling the signature stays the compile-time
        // guard) and carried no doing phrase. Java reaches
        // the object as NovaSteps.INSTANCE.emit(...),
        // positionally — there is no `doing=` name to grep
        // for, so this leg counts top-level arguments via
        // topLevelArgs. NO Java site is exempt: the exempt
        // set stays exactly W1's five Kotlin model/brain
        // sites above.
        val javaFiles = ArrayList<File>()
        srcRoot.walkTopDown().filter { it.isFile && it.name.endsWith(".java") }.forEach { javaFiles.add(it) }
        check(
            "vc105 N8: the census also walks the Java sources under project/src (the W3 §1 gap — a Java caller sat outside the Kotlin census)",
            javaFiles.size > 20, "files=${javaFiles.size}"
        )
        val javaEmitSpans = ArrayList<Pair<String, String>>()
        val javaEmitToolSpans = ArrayList<Pair<String, String>>()
        for (f in javaFiles) {
            val text = f.readText()
            for (span in callSpans(text, "NovaSteps.INSTANCE.emit(")) javaEmitSpans.add(f.name to span)
            for (span in callSpans(text, "NovaSteps.INSTANCE.emitTool(")) javaEmitToolSpans.add(f.name to span)
        }
        val javaUnphrased = javaEmitSpans.filter { (_, span) ->
            val a = topLevelArgs(span)
            a.size != 6 || a[5].isEmpty() || a[5] == "\"\""
        }
        check(
            "vc105 N8: every Java NovaSteps emit call carries the doing argument (6 positional args, the 6th non-empty — a Java emit site without a phrase fails the battery the same way a Kotlin one does)",
            javaEmitSpans.isNotEmpty() && javaUnphrased.isEmpty(),
            javaUnphrased.joinToString(" | ") { "${it.first}: ${it.second.take(100).replace('\n', ' ')}" }
        )
        check(
            "vc105 N8: the Java emit surface of record is exactly one call site (NovaWorkService.java — the scheduled-job step, fixed by W-fix to carry \"Running your scheduled job\")",
            javaEmitSpans.size == 1 && javaEmitSpans[0].first == "NovaWorkService.java",
            "sites=${javaEmitSpans.map { it.first }}"
        )
        // emitTool from Java: covered if a caller exists
        // (9 positional args, the 9th — doing — non-empty).
        // At vc105 none exists, and the leg SAYS so in the
        // run log: the vacuity is asserted by a named check,
        // never silently skipped. If a Java emitTool caller
        // ever lands, the coverage check turns live and the
        // vacuity check fails until this leg is re-pinned
        // with the new count.
        if (javaEmitToolSpans.isEmpty()) {
            check(
                "vc105 N8: emitTool-from-Java is VACUOUS at vc105 — zero Java emitTool callers exist in project/src (asserted, not skipped: a future Java emitTool caller must carry all 9 positional args, doing 9th and non-empty)",
                javaEmitToolSpans.size == 0
            )
        } else {
            val toolUnphrased = javaEmitToolSpans.filter { (_, span) ->
                val a = topLevelArgs(span)
                a.size != 9 || a[8].isEmpty() || a[8] == "\"\""
            }
            check(
                "vc105 N8: every Java NovaSteps emitTool call carries the doing argument (9 positional args, the 9th non-empty)",
                toolUnphrased.isEmpty(),
                toolUnphrased.joinToString(" | ") { "${it.first}: ${it.second.take(100).replace('\n', ' ')}" }
            )
            check(
                "vc105 N8: emitTool-from-Java is no longer vacuous — re-pin this leg with the new site count",
                false, "sites=${javaEmitToolSpans.map { it.first }}"
            )
        }
    }

    // ---------- N9: the diff index is mode-independent ----------

    /** The showDiffIndex grouping rule, restated over the seam outputs:
     *  filesSummaryFor's tally plus the latest-episode-per-file
     *  selection the dialog performs (kind==step, adds/dels-carrying,
     *  grouped by cleaned target, empty target its own row). The
     *  dialog itself is Android furniture; the pinned fact is that
     *  its inputs are pure functions of the episodes array alone —
     *  no mode input exists on either seam — so CLEAN, RECORD and
     *  TRANSITIONAL renders of one record group identically. */
    private fun latestPerFile(episodes: JSONArray): Map<String, String> {
        val latest = LinkedHashMap<String, String>()
        for (i in 0 until episodes.length()) {
            val e = episodes.optJSONObject(i) ?: continue
            if (e.optString("kind") != "step") continue
            if (e.has("adds") || e.has("dels")) {
                val cleaned = NovaSteps.cleanStepText(e.optString("target"))
                val key = if (cleaned.isEmpty()) "__empty_$i" else cleaned
                latest[key] = e.optString("id")
            }
        }
        return latest
    }

    private fun n9DiffIndex() {
        val record = eps(
            stepJson(id = "e1", target = "/x/A.kt", adds = 3, dels = 1, diff = listOf("+ first")),
            stepJson(id = "e2", target = "/x/B.kt", adds = 2, dels = 2, diff = listOf("+ other")),
            stepJson(id = "e3", target = "/x/A.kt", adds = 5, dels = 0, diff = listOf("+ second", "- old")),
            thinkJson("edits weighed")
        )
        val tally = NovaStepsView.filesSummaryFor(record)
        val latest = latestPerFile(record)
        check(
            "vc105 N9: the tally over a twice-edited file — counts SUM across its episodes, the file counts ONCE (2 files, +10, −3)",
            tally == Triple(2, 10, 3)
        )
        check(
            "vc105 N9: the index opens the LATEST episode per file (e3 for A.kt, not e1) — §4.5's flagged behaviour, NOT changed by the reopen work",
            latest["/x/A.kt"] == "e3" && latest["/x/B.kt"] == "e2" && latest.size == 2
        )
        // Mode-independence: blockMode is a pure function of
        // (live, settled, recordOpen, anchors, now) and neither
        // filesSummaryFor nor the grouping reads any mode — the
        // same array evaluated under all three settled modes
        // yields the identical tally and selection.
        val r = 100_000L
        val modes = listOf(
            NovaSteps.blockMode(live = false, settled = true, recordOpen = false, runSettledTs = r, thinkingGoneAt = r + 60_000, nowMs = r + 1_000),
            NovaSteps.blockMode(live = false, settled = true, recordOpen = false, runSettledTs = r, thinkingGoneAt = r + 60_000, nowMs = r + 999_999),
            NovaSteps.blockMode(live = false, settled = true, recordOpen = true, runSettledTs = r, thinkingGoneAt = r + 60_000, nowMs = r + 999_999)
        )
        check(
            "vc105 N9: the three settled modes are TRANSITIONAL / CLEAN / RECORD — and the tally + latest selection are identical under each (same array in, same index out)",
            modes == listOf("TRANSITIONAL", "CLEAN", "RECORD") &&
                modes.all { NovaStepsView.filesSummaryFor(record) == tally && latestPerFile(record) == latest }
        )
        check(
            "vc105 N9: the per-step editor blocks still carry each step's OWN diff (e1 keeps its first-edit lines in the record; only the index sheet shows the latest) — the §4.5 discrepancy is pinned as-is, not merged away",
            record.optJSONObject(0)?.optJSONArray("diff")?.optString(0) == "+ first" &&
                record.optJSONObject(2)?.optJSONArray("diff")?.length() == 2
        )
    }
}
