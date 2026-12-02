package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * Vc112StepsFixture — host proof for vc112 / Nova v15.5.23,
 * the steps correction (charter: the live zone shows ONE
 * step at a time, and the block rests FOLDED — owner
 * amendment 2026-11-19 23:26 EST: a tap during the end
 * sequence does not hold the block open; the fold at
 * sequence end is unconditional).
 *
 * This suite is the steps scope of vc112. The build's
 * second scope — the Linux first-run setup fix rider —
 * has its own suite (Vc112LinuxSetupFixture); nothing
 * here touches it.
 *
 * The pins read the MODEL seams of record (NovaSteps —
 * liveStepIndex beside its vc105 siblings stepFadePhase /
 * headerStepFor / headerPhraseFor / blockSequence /
 * blockMode / fadePending) plus source-shape legs on the
 * render gate (NovaStepsView.dropdownView) and the
 * ticker's completion fold (NovaMainActivity.fadeWindowLive
 * + toggleRecordOpen), in the house style of
 * Vc105FadeFixture, whose harness this file mirrors.
 * Sections, per the design's Q3 fixture list
 * (INSPECTION-AND-DESIGN.md):
 *  - F1 never-two census over a scripted 6-step turn;
 *  - F2 record completeness / seam purity (this build
 *    changes no data) + the RECORD source legs;
 *  - F3 single-step turn on the standing anchors;
 *  - F4 rapid-fire: 12 steps inside one 1,250 ms span;
 *  - F5 long step: running 10 s, VISIBLE and alone;
 *  - F6 supersede: B emits 200 ms into A's hold;
 *  - F7 edit step + the blue files-changed bar;
 *  - F8 the resting-state table (blockMode / fadePending)
 *    + the completion-fold source legs;
 *  - F9 in-block parallel: two running steps, the zone
 *    and the header name the same (last) one.
 *  - F10 the name scan rides the standing documentation
 *    validation gate (Vc98NoMuseDocsFixture + the build's
 *    docs census) — no separate pin in this file.
 *
 * Usage: Vc112StepsFixture <tempdir> <treeRoot>
 */
object Vc112StepsFixture {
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

    // ---------- synthetic episode builders (Vc105FadeFixture's, verbatim shape) ----------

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

    private fun epsOf(list: List<JSONObject>): JSONArray {
        val a = JSONArray()
        for (e in list) a.put(e)
        return a
    }

    private fun stepsOf(vararg es: JSONObject): List<JSONObject> = es.toList()

    // ---------- the scripted-turn presentation model ----------
    // A turn whose steps each run 100 ms back to back: step k
    // is emitted at settles[k] - 100 and settles at settles[k].
    // presentedSteps rebuilds the step list exactly as the
    // turn presents it at [nowMs]: emitted steps only, the
    // in-window one running (no stamp), earlier ones settled
    // with their stamps.

    private fun presentedSteps(settles: List<Long>, nowMs: Long): List<JSONObject> {
        val out = ArrayList<JSONObject>()
        for (k in settles.indices) {
            val emitAt = settles[k] - 100L
            if (nowMs < emitAt) break
            val settled = nowMs >= settles[k]
            out.add(
                stepJson(
                    id = "s${k + 1}",
                    state = if (settled) "done" else "running",
                    doing = "Step ${k + 1} deed",
                    settledTs = if (settled) settles[k] else 0L
                )
            )
        }
        return out
    }

    /** The block's mode at [nowMs] for the scripted turn, via
     *  the production blockMode over the presented episodes
     *  (+ [extra] episodes, e.g. a thinking episode): live
     *  until the last settle, settled after it, with
     *  runSettledTs and the blockSequence anchors the settled
     *  record would carry. */
    private fun modeAt(settles: List<Long>, nowMs: Long, extra: List<JSONObject> = emptyList()): String {
        val presented = presentedSteps(settles, nowMs)
        val settledAll = nowMs >= settles.last()
        val rst = if (settledAll) settles.last() else 0L
        val all = ArrayList<JSONObject>()
        all.addAll(presented)
        all.addAll(extra)
        val seq = NovaSteps.blockSequence(epsOf(all), rst)
        return NovaSteps.blockMode(
            live = !settledAll, settled = settledAll, recordOpen = false,
            runSettledTs = rst, thinkingGoneAt = seq.thinkingGoneAt, nowMs = nowMs
        )
    }

    /** How many step rows dropdownView's build rule produces
     *  for [steps] at [nowMs] under [mode], restated over the
     *  seams: the gated modes (LIVE / LIVE_ORPHAN /
     *  TRANSITIONAL) build only liveStepIndex's step (and
     *  nothing when it is -1 or its phase is GONE); RECORD
     *  builds every step; CLEAN builds the header only. */
    private fun builtCount(mode: String, steps: List<JSONObject>, nowMs: Long): Int = when (mode) {
        "LIVE", "LIVE_ORPHAN", "TRANSITIONAL" -> {
            val idx = NovaSteps.liveStepIndex(steps, nowMs)
            if (idx < 0) 0
            else if (NovaSteps.stepFadePhase(
                    steps[idx].optString("state"), steps[idx].optLong("settledTs"), nowMs
                ) == "GONE"
            ) 0 else 1
        }
        "RECORD" -> steps.size
        else -> 0
    }

    /** The live index computed independently of the seam:
     *  the last running step, else the last step whose phase
     *  is not GONE, else -1. */
    private fun expectedLiveIndex(steps: List<JSONObject>, nowMs: Long): Int {
        var exp = -1
        for ((i, s) in steps.withIndex()) {
            if (s.optString("state") == "running") exp = i
        }
        if (exp >= 0) return exp
        for ((i, s) in steps.withIndex()) {
            if (NovaSteps.stepFadePhase(s.optString("state"), s.optLong("settledTs"), nowMs) != "GONE") exp = i
        }
        return exp
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args.getOrElse(1) { args.getOrElse(0) { "." } })
        fun src(name: String): String =
            File(tree, "project/src/com/nova/agent/$name").readText()
        val stepsViewSrc = src("NovaStepsView.kt")
        val mainSrc = src("NovaMainActivity.kt")

        f1NeverTwo()
        f2RecordPurity(stepsViewSrc)
        f3SingleStep()
        f4RapidFire()
        f5LongStep()
        f6Supersede()
        f7EditBar(stepsViewSrc)
        f8RestingFolded(mainSrc)
        f9InBlockParallel()

        println("VC112-STEPS: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
        println("VC112-STEPS FIXTURE: ALL PASS")
    }

    // ---------- F1: never-two census ----------

    private fun f1NeverTwo() {
        val t0 = 1_000_000L
        val settles = (1..6).map { t0 + it * 100L }
        val lastSettle = settles.last()
        val finalEps = epsOf(presentedSteps(settles, lastSettle))
        val finalSeq = NovaSteps.blockSequence(finalEps, lastSettle)
        check(
            "vc112 F1: the scripted turn's anchors — no files, no thinking words, so thinkingGoneAt is the last step's gone instant (settle + 450 + 800)",
            finalSeq.lastStepGoneAt == lastSettle + 1_250L && finalSeq.thinkingGoneAt == finalSeq.lastStepGoneAt,
            "seq=$finalSeq"
        )
        var censusOk = true
        var runningOk = true
        var notGoneOk = true
        var maxBuilt = 0
        var firstBad = ""
        var sawLive = false
        var sawTransitional = false
        var ticks = 0
        var t = t0
        while (t <= finalSeq.thinkingGoneAt) {
            ticks++
            val steps = presentedSteps(settles, t)
            val mode = modeAt(settles, t)
            if (mode == "LIVE") sawLive = true
            if (mode == "TRANSITIONAL") sawTransitional = true
            val gated = mode == "LIVE" || mode == "LIVE_ORPHAN" || mode == "TRANSITIONAL"
            val built = builtCount(mode, steps, t)
            if (built > maxBuilt) maxBuilt = built
            if (gated && built > 1) {
                censusOk = false
                if (firstBad.isEmpty()) firstBad = "t=$t mode=$mode built=$built"
            }
            // The running step at this tick, from the script
            // alone: the k whose [emit, settle) window holds t.
            var runningExpected = -1
            for (k in settles.indices) {
                if (t >= settles[k] - 100L && t < settles[k]) runningExpected = k
            }
            val liveIdx = NovaSteps.liveStepIndex(steps, t)
            if (runningExpected >= 0 && liveIdx != runningExpected) {
                runningOk = false
                if (firstBad.isEmpty()) firstBad = "t=$t running=$runningExpected liveIdx=$liveIdx"
            }
            if (runningExpected < 0 && liveIdx != expectedLiveIndex(steps, t)) {
                notGoneOk = false
                if (firstBad.isEmpty()) firstBad = "t=$t liveIdx=$liveIdx expected=${expectedLiveIndex(steps, t)}"
            }
            t += 50L
        }
        check(
            "vc112 F1: never-two census — at every 50 ms tick from turn start through the end of TRANSITIONAL the gated build rule builds at most 1 step row (the vc105 list is gone)",
            censusOk && maxBuilt == 1 && sawLive && sawTransitional && ticks > 30,
            "maxBuilt=$maxBuilt ticks=$ticks $firstBad"
        )
        check(
            "vc112 F1: whenever a step is running, liveStepIndex returns exactly that step's index (the zone shows the step she is on)",
            runningOk, firstBad
        )
        check(
            "vc112 F1: whenever none is running, liveStepIndex returns the last not-GONE step's index (or -1 when all are GONE) — the fading step is the zone's step until it is gone",
            notGoneOk, firstBad
        )
        check(
            "vc112 F1: at thinkingGoneAt the block leaves TRANSITIONAL for CLEAN (the census sweep's last tick rests folded)",
            modeAt(settles, finalSeq.thinkingGoneAt) == "CLEAN" &&
                modeAt(settles, finalSeq.thinkingGoneAt - 50L) == "TRANSITIONAL"
        )
    }

    // ---------- F2: record completeness / seam purity ----------

    private fun f2RecordPurity(stepsViewSrc: String) {
        val t0 = 1_000_000L
        val settles = (1..6).map { t0 + it * 100L }
        val rst = settles.last()
        val steps = (0 until 6).map { k ->
            if (k == 2) {
                stepJson(
                    id = "s3", state = "done", doing = "Step 3 deed", settledTs = settles[k],
                    target = "/x/A.kt", adds = 3, dels = 1,
                    diff = listOf("+ val x = 1", "- val y = 2")
                )
            } else {
                stepJson(id = "s${k + 1}", state = "done", doing = "Step ${k + 1} deed", settledTs = settles[k])
            }
        }
        val all = ArrayList<JSONObject>()
        all.addAll(steps)
        all.add(thinkJson("weighing the six steps before answering"))
        val episodes = epsOf(all)
        val seq = NovaSteps.blockSequence(episodes, rst)
        val before = episodes.toString()
        // Sweep every seam across the full time sweep; the
        // seams are pure, so the record must not move a byte
        // (this build changes no data — Q3 F2's byte-identical
        // pin, taken over the seams the change adds/touches).
        var t = t0
        while (t <= seq.thinkingGoneAt + 1_000L) {
            NovaSteps.liveStepIndex(steps, t)
            for (s in steps) NovaSteps.stepFadePhase(s.optString("state"), s.optLong("settledTs"), t)
            NovaSteps.blockSequence(episodes, rst)
            NovaSteps.blockMode(live = false, settled = true, recordOpen = false, runSettledTs = rst, thinkingGoneAt = seq.thinkingGoneAt, nowMs = t)
            NovaSteps.blockMode(live = false, settled = true, recordOpen = true, runSettledTs = rst, thinkingGoneAt = seq.thinkingGoneAt, nowMs = t)
            NovaSteps.fadePending(episodes, runSettledTs = rst, recordOpen = false, nowMs = t, live = false, settled = true)
            NovaSteps.fadePending(episodes, runSettledTs = rst, recordOpen = true, nowMs = t, live = false, settled = true)
            NovaSteps.headerPhraseFor(steps)
            NovaSteps.headerPhraseForEpisodes(episodes)
            t += 50L
        }
        check(
            "vc112 F2: seam purity — the scripted turn's episodes JSON is byte-identical after sweeping liveStepIndex / stepFadePhase / blockSequence / blockMode / fadePending / headerPhraseFor across the full time sweep (the seams mutate nothing; this build changes no data)",
            episodes.toString() == before
        )
        check(
            "vc112 F2: the record still holds the whole turn — all 6 steps present in the episodes the RECORD branch reads, the edit step's adds/dels/diff intact",
            steps.size == 6 &&
                steps[2].optInt("adds") == 3 && steps[2].optInt("dels") == 1 &&
                steps[2].optJSONArray("diff")?.length() == 2 &&
                NovaStepsView.filesSummaryFor(episodes) == Triple(1, 3, 1)
        )
        check(
            "vc112 F2: blockMode at/after thinkingGoneAt with the record open is RECORD (the door still opens the complete record at rest)",
            NovaSteps.blockMode(live = false, settled = true, recordOpen = true, runSettledTs = rst, thinkingGoneAt = seq.thinkingGoneAt, nowMs = seq.thinkingGoneAt) == "RECORD" &&
                NovaSteps.blockMode(live = false, settled = true, recordOpen = true, runSettledTs = rst, thinkingGoneAt = seq.thinkingGoneAt, nowMs = seq.thinkingGoneAt + 999_999L) == "RECORD"
        )
        val dropdownBody = stepsViewSrc.substringAfter("private fun dropdownView").substringBefore("private fun stepRowView")
        val recordIdx = dropdownBody.indexOf("if (mode == \"RECORD\")")
        val gateIdx = dropdownBody.indexOf("if (gateLive && idx != liveIdx) continue")
        check(
            "vc112 F2: source shape — dropdownView's RECORD branch builds every step bare and precedes the live gate in the step loop (the record is never thinned by the one-at-a-time rule)",
            dropdownBody.isNotEmpty() && recordIdx >= 0 && gateIdx > recordIdx &&
                dropdownBody.substring(recordIdx, gateIdx).contains("wrap.addView(stepRowView(act, s))") &&
                dropdownBody.substring(recordIdx, gateIdx).contains("continue")
        )
        check(
            "vc112 F2: source shape — the gate consults NovaSteps.liveStepIndex only for the gated modes (LIVE / LIVE_ORPHAN / TRANSITIONAL), exactly one call site in the view",
            dropdownBody.contains("val gateLive = mode == \"LIVE\" || mode == \"LIVE_ORPHAN\" || mode == \"TRANSITIONAL\"") &&
                dropdownBody.contains("val liveIdx = if (gateLive) NovaSteps.liveStepIndex(steps, nowMs) else -1") &&
                stepsViewSrc.split("liveStepIndex(steps").size - 1 == 1
        )
    }

    // ---------- F3: single-step turn ----------

    private fun f3SingleStep() {
        val ts = 500_000L
        val running = stepsOf(stepJson(id = "only", state = "running", doing = "The one deed"))
        val done = stepsOf(stepJson(id = "only", state = "done", doing = "The one deed", settledTs = ts))
        check(
            "vc112 F3: single-step turn — liveStepIndex is the step while it runs (VISIBLE) and through HOLD (+0/+449) on the standing anchors",
            NovaSteps.liveStepIndex(running, ts) == 0 &&
                NovaSteps.stepFadePhase("running", 0L, ts) == "VISIBLE" &&
                NovaSteps.liveStepIndex(done, ts) == 0 &&
                NovaSteps.liveStepIndex(done, ts + 449L) == 0 &&
                NovaSteps.stepFadePhase("done", ts, ts + 449L) == "HOLD"
        )
        check(
            "vc112 F3: single-step turn — liveStepIndex stays the step through FADING (+450/+1249) and is -1 once GONE at settle + 450 + 800 (byte-for-byte the vc105 behaviour for one step)",
            NovaSteps.liveStepIndex(done, ts + 450L) == 0 &&
                NovaSteps.liveStepIndex(done, ts + 1_249L) == 0 &&
                NovaSteps.stepFadePhase("done", ts, ts + 1_249L) == "FADING" &&
                NovaSteps.liveStepIndex(done, ts + 1_250L) == -1 &&
                NovaSteps.stepFadePhase("done", ts, ts + 1_250L) == "GONE" &&
                NovaSteps.STEP_FADE_HOLD_MS == 450L && NovaSteps.FADE_MS == 800L
        )
    }

    // ---------- F4: rapid-fire ----------

    private fun f4RapidFire() {
        val base = 2_000_000L
        val settles = (1..12).map { base + it * 100L }
        val lastSettle = settles.last()
        val thinking = thinkJson("keeping up with the burst")
        val finalSteps = presentedSteps(settles, lastSettle)
        val finalAll = ArrayList<JSONObject>()
        finalAll.addAll(finalSteps)
        finalAll.add(thinking)
        val finalEps = epsOf(finalAll)
        val seq = NovaSteps.blockSequence(finalEps, lastSettle)
        check(
            "vc112 F4: the burst's shape — 12 steps settle every 100 ms inside one 1,250 ms span (first-to-last settle 1,100 ms; turn start to last settle 1,200 ms)",
            settles.size == 12 && settles.last() - settles.first() == 1_100L &&
                lastSettle - base == 1_200L && lastSettle - base <= 1_250L
        )
        var censusOk = true
        var maxBuilt = 0
        var firstBad = ""
        var t = base
        while (t <= seq.lastStepGoneAt) {
            val steps = presentedSteps(settles, t)
            val mode = modeAt(settles, t, listOf(thinking))
            val gated = mode == "LIVE" || mode == "LIVE_ORPHAN" || mode == "TRANSITIONAL"
            val built = builtCount(mode, steps, t)
            if (built > maxBuilt) maxBuilt = built
            if (gated && built > 1) {
                censusOk = false
                if (firstBad.isEmpty()) firstBad = "t=$t mode=$mode built=$built"
            }
            if (NovaSteps.liveStepIndex(steps, t) != expectedLiveIndex(steps, t)) {
                censusOk = false
                if (firstBad.isEmpty()) firstBad = "t=$t liveIdx=${NovaSteps.liveStepIndex(steps, t)} expected=${expectedLiveIndex(steps, t)}"
            }
            t += 50L
        }
        check(
            "vc112 F4: rapid-fire census — the zone never builds 2 at any 50 ms tick through the burst and the TRANSITIONAL tail, and liveStepIndex tracks the independent expectation throughout",
            censusOk && maxBuilt == 1, "maxBuilt=$maxBuilt $firstBad"
        )
        check(
            "vc112 F4: the final step's fade plays in full — it is the zone's step at settle + 1249 (FADING) and reaches GONE exactly at settle + 1250, when no step remains for the zone",
            NovaSteps.stepFadePhase("done", lastSettle, lastSettle + 1_249L) == "FADING" &&
                NovaSteps.liveStepIndex(finalSteps, lastSettle + 1_249L) == 11 &&
                NovaSteps.stepFadePhase("done", lastSettle, lastSettle + 1_250L) == "GONE" &&
                NovaSteps.liveStepIndex(finalSteps, lastSettle + 1_250L) == -1 &&
                seq.lastStepGoneAt == lastSettle + 1_250L
        )
        check(
            "vc112 F4: fadePending over the burst's episodes (word-carrying thinking included) — true inside the sequence (last settle, the bar window, the thinking tail) and false at/after thinkingGoneAt (the ticker stops at thinkingGoneAt)",
            NovaSteps.fadePending(finalEps, runSettledTs = lastSettle, recordOpen = false, nowMs = lastSettle, live = false, settled = true) &&
                NovaSteps.fadePending(finalEps, runSettledTs = lastSettle, recordOpen = false, nowMs = seq.barGoneAt, live = false, settled = true) &&
                NovaSteps.fadePending(finalEps, runSettledTs = lastSettle, recordOpen = false, nowMs = seq.thinkingGoneAt - 1L, live = false, settled = true) &&
                !NovaSteps.fadePending(finalEps, runSettledTs = lastSettle, recordOpen = false, nowMs = seq.thinkingGoneAt, live = false, settled = true) &&
                !NovaSteps.fadePending(finalEps, runSettledTs = lastSettle, recordOpen = false, nowMs = seq.thinkingGoneAt + 60_000L, live = false, settled = true)
        )
    }

    // ---------- F5: long step ----------

    private fun f5LongStep() {
        val base = 3_000_000L
        val steps = stepsOf(
            stepJson(id = "long", state = "running", title = "Long check", doing = "Running the long check")
        )
        var alone = true
        var visible = true
        var phrased = true
        var t = base
        while (t <= base + 10_000L) {
            if (NovaSteps.liveStepIndex(steps, t) != 0) alone = false
            if (NovaSteps.stepFadePhase("running", 0L, t) != "VISIBLE") visible = false
            if (NovaSteps.headerPhraseFor(steps) != "Running the long check") phrased = false
            t += 250L
        }
        check(
            "vc112 F5: long step — running for a 10 s sweep, liveStepIndex is the step at every tick (it sits alone in the zone indefinitely; no fade begins before its settle)",
            alone && visible
        )
        check(
            "vc112 F5: long step — the header phrase is the step's doing throughout the run",
            phrased && NovaSteps.headerStepFor(steps)?.optString("id") == "long"
        )
    }

    // ---------- F6: supersede ----------

    private fun f6Supersede() {
        val t0 = 4_000_000L
        val a = stepJson(id = "a", state = "done", doing = "First deed", settledTs = t0)
        val b = stepJson(id = "b", state = "running", doing = "Second deed")
        check(
            "vc112 F6: before B emits, A alone is the zone's step in its HOLD",
            NovaSteps.liveStepIndex(stepsOf(a), t0 + 100L) == 0 &&
                NovaSteps.stepFadePhase("done", t0, t0 + 100L) == "HOLD"
        )
        var superseded = true
        var aKept = true
        for (t in listOf(t0 + 200L, t0 + 449L, t0 + 450L, t0 + 1_000L)) {
            val steps = stepsOf(a, b)
            if (NovaSteps.liveStepIndex(steps, t) != 1) superseded = false
            if (steps.size != 2 || steps[0].optString("id") != "a") aKept = false
        }
        check(
            "vc112 F6: supersede — B present and running from t0 + 200 (A in HOLD, then FADING) makes B the zone's step from t0 + 200 on; A is not built live from the next repaint",
            superseded &&
                NovaSteps.stepFadePhase("done", t0, t0 + 200L) == "HOLD" &&
                NovaSteps.stepFadePhase("done", t0, t0 + 450L) == "FADING"
        )
        check(
            "vc112 F6: A remains in the steps list throughout (superseded live, never deleted)",
            aKept
        )
        val bDone = stepJson(id = "b", state = "done", doing = "Second deed", settledTs = t0 + 1_000L)
        val record = eps(a, bDone)
        val rst = t0 + 1_000L
        val seq = NovaSteps.blockSequence(record, rst)
        check(
            "vc112 F6: at rest with the record open, blockMode is RECORD and the record still holds both steps (A present and complete behind the door)",
            NovaSteps.blockMode(live = false, settled = true, recordOpen = true, runSettledTs = rst, thinkingGoneAt = seq.thinkingGoneAt, nowMs = seq.thinkingGoneAt) == "RECORD" &&
                record.length() == 2 &&
                record.optJSONObject(0)?.optString("id") == "a" &&
                record.optJSONObject(1)?.optString("id") == "b"
        )
    }

    // ---------- F7: edit step + blue bar ----------

    private fun f7EditBar(stepsViewSrc: String) {
        val r = 5_000_000L
        val withFiles = eps(
            stepJson(
                id = "e1", settledTs = r, target = "/x/A.kt", adds = 3, dels = 1,
                diff = listOf("+ val x = 1", "- val y = 2")
            )
        )
        val seqFiles = NovaSteps.blockSequence(withFiles, r)
        check(
            "vc112 F7: with adds/dels the bar gets its own fade window — barGoneAt == lastStepGoneAt + FADE_MS, and the files tally reads the edit (1 file, +3, -1)",
            seqFiles.barGoneAt == seqFiles.lastStepGoneAt + NovaSteps.FADE_MS &&
                seqFiles.lastStepGoneAt == r + 1_250L &&
                NovaStepsView.filesSummaryFor(withFiles) == Triple(1, 3, 1)
        )
        val noFiles = eps(stepJson(id = "e1", settledTs = r))
        val seqPlain = NovaSteps.blockSequence(noFiles, r)
        check(
            "vc112 F7: without adds/dels no bar window is invented — barGoneAt == lastStepGoneAt and the tally is empty (the census counts the bar separately from step rows: it is not a step)",
            seqPlain.barGoneAt == seqPlain.lastStepGoneAt &&
                NovaStepsView.filesSummaryFor(noFiles) == Triple(0, 0, 0)
        )
        val dropdownBody = stepsViewSrc.substringAfter("private fun dropdownView").substringBefore("private fun stepRowView")
        val gateIdx = dropdownBody.indexOf("if (gateLive && idx != liveIdx) continue")
        val summaryIdx = dropdownBody.indexOf("val summary = filesSummaryFor(episodes)")
        check(
            "vc112 F7: source shape — dropdownView still builds the blue bar from filesSummaryFor + statusBarView AFTER the step loop (the bar is untouched by the gate and sits under the single step exactly as it sat under the list)",
            gateIdx >= 0 && summaryIdx > gateIdx &&
                dropdownBody.contains("val bar = statusBarView(act, episodes, summary.first, summary.second, summary.third)")
        )
        val rowBody = stepsViewSrc.substringAfter("private fun stepRowView").substringBefore("private fun stepBadgeView")
        check(
            "vc112 F7: source shape — stepRowView renders the step's diff lines (it builds the editor block from the step's diff array), so the current edit step shows its diff live and a superseded edit's diff remains in its record row",
            rowBody.isNotEmpty() &&
                rowBody.contains("val diff = s.optJSONArray(\"diff\")") &&
                rowBody.contains("editorBlockView(act, s)")
        )
    }

    // ---------- F8: resting state folded ----------

    private fun f8RestingFolded(mainSrc: String) {
        val r = 6_000_000L
        val episodes = eps(
            stepJson(id = "s1", settledTs = r, doing = "The deed"),
            thinkJson("reasoning that fades last")
        )
        val seq = NovaSteps.blockSequence(episodes, r)
        val gone = seq.thinkingGoneAt
        check(
            "vc112 F8(i): settled, record closed, now >= thinkingGoneAt -> CLEAN (header-only rest, no taps needed)",
            NovaSteps.blockMode(live = false, settled = true, recordOpen = false, runSettledTs = r, thinkingGoneAt = gone, nowMs = gone) == "CLEAN" &&
                NovaSteps.blockMode(live = false, settled = true, recordOpen = false, runSettledTs = r, thinkingGoneAt = gone, nowMs = gone + 999_999L) == "CLEAN"
        )
        check(
            "vc112 F8(ii): settled, record open, anchors live, now < thinkingGoneAt -> TRANSITIONAL (the vc112 leg: a tap during the end sequence does not freeze the block open)",
            NovaSteps.blockMode(live = false, settled = true, recordOpen = true, runSettledTs = r, thinkingGoneAt = gone, nowMs = r) == "TRANSITIONAL" &&
                NovaSteps.blockMode(live = false, settled = true, recordOpen = true, runSettledTs = r, thinkingGoneAt = gone, nowMs = gone - 1L) == "TRANSITIONAL"
        )
        check(
            "vc112 F8(iii): settled, record open, now >= thinkingGoneAt -> RECORD (a tap at rest opens the record and it stays)",
            NovaSteps.blockMode(live = false, settled = true, recordOpen = true, runSettledTs = r, thinkingGoneAt = gone, nowMs = gone) == "RECORD" &&
                NovaSteps.blockMode(live = false, settled = true, recordOpen = true, runSettledTs = r, thinkingGoneAt = gone, nowMs = gone + 999_999L) == "RECORD"
        )
        var legacyOk = true
        for (now in listOf(0L, 1L, r - 5_000L, r, r + 999_999L)) {
            if (NovaSteps.blockMode(live = false, settled = true, recordOpen = true, runSettledTs = 0L, thinkingGoneAt = 0L, nowMs = now) != "RECORD") legacyOk = false
            if (NovaSteps.blockMode(live = false, settled = true, recordOpen = true, runSettledTs = r, thinkingGoneAt = 0L, nowMs = now) != "RECORD") legacyOk = false
        }
        check(
            "vc112 F8(iv): legacy anchorless blocks (thinkingGoneAt == 0) keep their RECORD exactly as before, at every clock incl. now before any anchor",
            legacyOk
        )
        check(
            "vc112 F8(v): fadePending with the record open — true while the settled sequence still plays with a step in HOLD (the open block still drives the ticker, so the fold plays out)",
            NovaSteps.fadePending(episodes, runSettledTs = r, recordOpen = true, nowMs = r + 100L, live = false, settled = true)
        )
        check(
            "vc112 F8(v): fadePending with the record open — false at/after thinkingGoneAt (the sequence is over; the resting record never drives the ticker)",
            !NovaSteps.fadePending(episodes, runSettledTs = r, recordOpen = true, nowMs = gone, live = false, settled = true) &&
                !NovaSteps.fadePending(episodes, runSettledTs = r, recordOpen = true, nowMs = gone + 60_000L, live = false, settled = true)
        )
        check(
            "vc112 F8(v): fadePending's LIVE early return is preserved — an open record on a live (unsettled) block returns false even with a step in HOLD",
            !NovaSteps.fadePending(episodes, runSettledTs = 0L, recordOpen = true, nowMs = r + 100L, live = true, settled = false)
        )
        val toggleBody = mainSrc.substringAfter("private fun toggleRecordOpen(key: String)").substringBefore("renderChatNow()")
        check(
            "vc112 F8: source shape — recordOpenedAt exists in NovaMainActivity and is stamped inside toggleRecordOpen's add branch (and cleared on the remove branch)",
            mainSrc.contains("private val recordOpenedAt = HashMap<String, Long>()") &&
                toggleBody.contains("if (recordOpen.add(key))") &&
                toggleBody.indexOf("recordOpenedAt[key] = System.currentTimeMillis()") >
                toggleBody.indexOf("if (recordOpen.add(key))") &&
                toggleBody.contains("recordOpenedAt.remove(key)")
        )
        val fadeBody = mainSrc.substringAfter("private fun fadeWindowLive(): Boolean").substringBefore("private fun injectFadeSeenSettled")
        check(
            "vc112 F8: source shape — the settled scan's completion fold compares the open stamp against thinkingGoneAt (only a block opened BEFORE thinkingGoneAt is folded, at/after it; a tap at rest is safe)",
            fadeBody.isNotEmpty() &&
                fadeBody.contains("now >= seq.thinkingGoneAt") &&
                fadeBody.contains("(recordOpenedAt[key] ?: 0L) < seq.thinkingGoneAt") &&
                fadeBody.contains("recordOpen.remove(key)") &&
                fadeBody.contains("recordOpenedAt.remove(key)")
        )
        check(
            "vc112 F8: source shape — the settled scan passes the block's real open state into fadePending (recordOpen = open, read from recordOpen by the block's door key), so an open block whose sequence still plays keeps the ticker alive",
            fadeBody.contains("val open = key.isNotEmpty() && recordOpen.contains(key)") &&
                fadeBody.contains("NovaSteps.fadePending(eps, live = false, settled = true, recordOpen = open, runSettledTs = rst, nowMs = now)")
        )
    }

    // ---------- F9: in-block parallel ----------

    private fun f9InBlockParallel() {
        val a = stepJson(id = "a", state = "running", doing = "First deed")
        val b = stepJson(id = "b", state = "running", doing = "Second deed")
        val steps = stepsOf(a, b)
        val now = 7_000_000L
        check(
            "vc112 F9: in-block parallel — two steps both running: liveStepIndex is the LAST one's index (the zone builds exactly the last-emitted running step)",
            NovaSteps.liveStepIndex(steps, now) == 1 &&
                builtCount("LIVE", steps, now) == 1
        )
        check(
            "vc112 F9: in-block parallel — headerStepFor returns that same step object, so header and zone never disagree",
            NovaSteps.headerStepFor(steps) === b &&
                NovaSteps.headerPhraseFor(steps) == "Second deed"
        )
    }
}
