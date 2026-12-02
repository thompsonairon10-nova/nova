package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * ScreenStepSettleFixture — host proof for the EPISODE 51
 * stuck step pill (owner's report, 2026-11-27, screenshot
 * 06:38): during screen automation with background agent
 * work, the under-logo pill read "Looking at my own screen"
 * (the self_view look step's doing line, NovaSelfView.kt)
 * and NEVER left — he never saw her steps or the agents'
 * steps finish.
 *
 * ROOT CAUSE, from source: the pill's clear test is
 * NovaUnderLogo.zoneLine(runningLine, lastShown, workOpen,
 * answerRendered(newestNovaId, anchor)) driven from
 * NovaMainActivity.tickChrome. The automation /
 * background-agent road settles its steps and closes its
 * work, but it posts NO new "nova" chat message: an
 * automation run's finish is spoken once as a NOTE
 * (NovaAutoRun.settle → NovaConfirm.postJob →
 * NovaChat.surfaceNote → appendMessage("note", …); a
 * chat-door batch lands through NovaChat.noteWithIdleSteps,
 * also kind "note"), and AutoRun runs register no turn of
 * their own (no NovaTurnRegistry.create in NovaAutoRun).
 * tickChrome's scan took the newest kind=="nova" message
 * only, so answerRendered stayed false forever: with
 * runningLine empty and workOpen false, zoneLine still
 * returned lastShown — the frozen "Looking at my own
 * screen" — until some later, unrelated Nova answer
 * happened to land in the chat.
 *
 * THE FIX: the scan takes her COMPLETION SPEECH through
 * the pure seam NovaUnderLogo.isCompletionSpeech — kind
 * "nova" (her turn answers) or kind "note" (the finishes
 * the automation/background road actually posts). His
 * messages and every other kind never count. zoneLine,
 * MIN_HOLD_MS and the retention contract are untouched:
 * while work is open the last line stands regardless of
 * speech; the seam only names what can stand as the
 * settled work's spoken finish once no work is open.
 *
 * EPISODE 60 AMENDMENT (build 105 — owner, 2026-11-29
 * 16:06 EST: "switch back to the steps or it
 * disappears"): the retention contract named above is
 * superseded by his newest word — zoneLine now returns
 * the running step's line or nothing, so the pill clears
 * at any step gap and can never freeze the Episode 51
 * way at all. The legs that pinned the retention (A8,
 * A9's zoneLine conjunct, C1, C3's zoneLine conjunct)
 * are re-pinned to the new law below, each marked. The
 * completion-speech seam, the scan, answerRendered and
 * MIN_HOLD_MS stand exactly as this fixture first pinned
 * them — the seam still runs in the driver and still
 * feeds the zoneLine call; it no longer holds the line.
 *
 * Legs:
 *  A. the Episode 51 shape on the automation road (steps
 *     under the "idle" owner, no turn registered — the
 *     AutoRun / chat-door shape): the look step feeds the
 *     pill; steps replace each other as they complete
 *     under the MIN_HOLD rule; every step settles and no
 *     work is open, yet the pill still stands until the
 *     road's completion NOTE lands — then it clears. The
 *     shipped nova-only scan over the same messages is
 *     characterised beside it: it never moves, which is
 *     the stuck shape itself.
 *  B. the background-agent road (a JOB turn registered on
 *     the chat, automation steps in its per-job record):
 *     the feeder names the look step, hands the line to
 *     the next step as it completes, and after the job
 *     settles (workOpen false) the completion note clears
 *     the pill the same way.
 *  C. the retention guards stand: while work is open a
 *     landed speech never clears; a running line always
 *     wins; HIS message is never completion speech;
 *     MIN_HOLD_MS is unchanged.
 *  D. source pins: tickChrome scans through the seam and
 *     still decides through answerRendered; the note road
 *     the seam names stands in source (AutoRun settle →
 *     NovaConfirm → surfaceNote's "note" append).
 *
 * Usage: ScreenStepSettleFixture <tempdir> <tree-root>
 */
object ScreenStepSettleFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name :: $detail")
        }
    }

    /** One simulated chat message (id + kind), the two
     *  fields tickChrome's zone scan reads. */
    private fun msg(id: String, kind: String): JSONObject =
        JSONObject().put("id", id).put("kind", kind)

    /** tickChrome's zone scan, the FIXED form: the newest
     *  completion-speech id (NovaUnderLogo.isCompletionSpeech
     *  decides the kinds), or "" when none stands. */
    private fun newestSpeechId(msgs: JSONArray): String {
        for (mi in msgs.length() - 1 downTo 0) {
            val mm = msgs.optJSONObject(mi) ?: continue
            if (NovaUnderLogo.isCompletionSpeech(mm.optString("kind"))) return mm.optString("id")
        }
        return ""
    }

    /** tickChrome's zone scan, the SHIPPED (base) form:
     *  kind "nova" only — characterised in leg A to show
     *  the stuck shape on the very same messages. */
    private fun newestSpeechIdShipped(msgs: JSONArray): String {
        for (mi in msgs.length() - 1 downTo 0) {
            val mm = msgs.optJSONObject(mi) ?: continue
            if (mm.optString("kind") == "nova") return mm.optString("id")
        }
        return ""
    }

    /** The zone's running read, replicated from tickChrome:
     *  the per-job feeder first, then the shipped steps()
     *  fallback (last running renderable step). */
    private fun runningStep(chatId: String): NovaSteps.Step? =
        NovaChat.zoneStepFor(chatId) ?: NovaSteps.steps().lastOrNull {
            it.state == "running" && NovaStepsView.stepRendersInThread(it.type)
        }

    private fun runningLine(chatId: String): String =
        runningStep(chatId)?.let {
            NovaUnderLogo.lineFor(it.doing, it.title, it.type, it.icon)
        } ?: ""

    private fun resetFace() {
        NovaSteps.live.clear()
        NovaSteps.activeOwnerKey = null
        NovaSteps.uiRunningKeys = emptySet()
        NovaSteps.uiOwnerKey = null
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        NovaStore.initForAccount(File(args[0]), "screenstep-fixture")

        // ---------- A: the Episode 51 shape (automation road, no turn) ----------
        resetFace()
        val chatA = "screenstep-auto"
        val msgsA = JSONArray().put(msg("m0", "nova"))
        val anchorA = newestSpeechId(msgsA)
        check("A1 anchor is her newest speech as the work begins", anchorA == "m0", "anchor=$anchorA")
        check("A2 no work is open before the automation starts", !NovaChat.workOpen)

        // The automation sequence, in the road's own emit
        // shapes, under the "idle" owner (no turn scope —
        // AutoRun / door threads carry no turn owner and
        // register no turn).
        var lookLine = ""
        var tapLine = ""
        NovaSteps.withOwner("idle") {
            val runStep = NovaSteps.emitTool(
                "tool", "automation", "Phone automation",
                detail = "Running on your phone",
                tell = "I'm running that automation on your phone now.",
                doing = "Running that automation"
            )
            val lookStep = NovaSteps.emit(
                "tool", "screen", "Look at myself", "",
                tell = "I'm looking at my own screen now, so I answer from what it actually shows.",
                doing = "Looking at my own screen"
            )
            lookLine = runningLine(chatA)
            lookStep.done()
            val tapStep = NovaSteps.emitTool(
                "tool", "tap", "Tap", "",
                detail = "Running on your phone",
                tell = "I'm tapping for you now.",
                doing = "Tapping for you"
            )
            tapLine = runningLine(chatA)
            tapStep.done()
            runStep.done()
        }
        check(
            "A3 the pill names the look step while it runs (the Episode 51 line)",
            lookLine == "Looking at my own screen",
            "line='$lookLine'"
        )
        check(
            "A4 the next step's line replaces it as the look completes (steps show as they complete)",
            tapLine == "Tapping for you",
            "line='$tapLine'"
        )
        check(
            "A5 the MIN_HOLD rule stands over the swap: a shown line holds 5000 ms before the next may replace it",
            NovaUnderLogo.MIN_HOLD_MS == 5000L &&
                !NovaUnderLogo.holdExpired(10_000L, 14_999L) &&
                NovaUnderLogo.holdExpired(10_000L, 15_000L)
        )
        check(
            "A6 every automation step has settled and no running line stands",
            runningLine(chatA) == "" && NovaSteps.steps("idle").all { it.state != "running" },
            "steps=${NovaSteps.steps("idle").map { it.state }}"
        )
        check("A7 no work is open after the automation settles", !NovaChat.workOpen)
        // The finish has not been spoken yet. (Episode 60:
        // the pill already stands clear — no step is
        // running, so no line stands; the retention that
        // once held the final line here is superseded.)
        check(
            "A8 EPISODE 60 RE-PIN: before the finish is spoken the pill already stands clear — no step running, no line",
            NovaUnderLogo.zoneLine("", "Looking at my own screen", NovaChat.workOpen,
                NovaUnderLogo.answerRendered(newestSpeechId(msgsA), anchorA)) == ""
        )
        // The road speaks its finish: ONE note (NovaConfirm /
        // noteWithIdleSteps shape) — no "nova" message ever.
        msgsA.put(msg("n1", "note"))
        check(
            "A9 EPISODE 60 RE-PIN: the shipped nova-only scan still never moves on the note finish (characterised) — and the pill clears regardless, so the stuck shape cannot form",
            newestSpeechIdShipped(msgsA) == "m0" &&
                NovaUnderLogo.zoneLine("", "Looking at my own screen", false,
                    NovaUnderLogo.answerRendered(newestSpeechIdShipped(msgsA), anchorA)) == ""
        )
        check(
            "A10 the completion-speech scan takes the note finish as rendered",
            newestSpeechId(msgsA) == "n1" &&
                NovaUnderLogo.answerRendered(newestSpeechId(msgsA), anchorA)
        )
        check(
            "A11 THE FIX: with the work settled and its note finish spoken, the pill clears",
            NovaUnderLogo.zoneLine("", "Looking at my own screen", NovaChat.workOpen,
                NovaUnderLogo.answerRendered(newestSpeechId(msgsA), anchorA)) == ""
        )

        // ---------- B: the background-agent road (a registered JOB turn) ----------
        resetFace()
        val chatB = "screenstep-job"
        val msgsB = JSONArray().put(msg("b0", "nova"))
        val anchorB = newestSpeechId(msgsB)
        val job = NovaTurnRegistry.create(
            chatB, NovaChat.accountGeneration(), NovaStore.accountScope,
            TurnOrigin.OWNER, "run the screen automation", false, null
        )
        job.concurrentRole = ConcurrentRole.JOB
        NovaChat.markClaimedAndNotify(job)
        NovaSteps.uiRunningKeys = NovaTurnRegistry.runningTurnsFor(chatB).map { it.turnId }.toSet()
        NovaSteps.activeOwnerKey = job.turnId
        NovaSteps.uiOwnerKey = job.turnId
        var jobLookLine = ""
        var jobTapLine = ""
        NovaSteps.withOwner(job.turnId) {
            NovaSteps.beginTurn(job.turnId)
            val look = NovaSteps.emit(
                "tool", "screen", "Look at myself", "",
                tell = "I'm looking at my own screen now.",
                doing = "Looking at my own screen"
            )
            jobLookLine = runningLine(chatB)
            look.done()
            val tap = NovaSteps.emitTool(
                "tool", "tap", "Tap", "",
                detail = "Running on your phone",
                doing = "Tapping for you"
            )
            jobTapLine = runningLine(chatB)
            tap.done()
            NovaSteps.finishTurn(job.turnId)
        }
        check(
            "B1 the feeder names the job's look step while it runs",
            jobLookLine == "Looking at my own screen",
            "line='$jobLookLine'"
        )
        check(
            "B2 the feeder hands the line to the job's next step as the look completes",
            jobTapLine == "Tapping for you",
            "line='$jobTapLine'"
        )
        check("B3 work is open while the job stands claimed", NovaChat.workOpen)
        NovaSteps.drainSettledEpisodes(job.turnId)
        try { NovaTurnRegistry.markSettled(job) } catch (e: Exception) { }
        if (NovaSteps.activeOwnerKey == job.turnId) NovaSteps.activeOwnerKey = null
        NovaSteps.uiRunningKeys = emptySet()
        check("B4 no work is open after the job settles", !NovaChat.workOpen)
        msgsB.put(msg("b1", "note"))
        check(
            "B5 THE FIX: the job's note finish clears the pill after its settle",
            NovaUnderLogo.zoneLine("", "Looking at my own screen", NovaChat.workOpen,
                NovaUnderLogo.answerRendered(newestSpeechId(msgsB), anchorB)) == ""
        )

        // ---------- C: the guards, as they stand after Episode 60 ----------
        check(
            "C1 EPISODE 60 RE-PIN: while work is open but no step runs, the pill stands clear — the gap clears it, not any landed speech",
            NovaUnderLogo.zoneLine("", "Looking at my own screen", turnLive = true, answerRendered = true) ==
                ""
        )
        check(
            "C2 a running line always wins over the retained line",
            NovaUnderLogo.zoneLine("Tapping for you", "Looking at my own screen", turnLive = false, answerRendered = true) ==
                "Tapping for you"
        )
        val msgsC = JSONArray().put(msg("c0", "nova")).put(msg("c1", "user"))
        check(
            "C3 EPISODE 60 RE-PIN: HIS message is never completion speech (the scan stands on her last speech) — and the pill stands clear because no step runs, not because of any message",
            newestSpeechId(msgsC) == "c0" &&
                NovaUnderLogo.zoneLine("", "Looking at my own screen", false,
                    NovaUnderLogo.answerRendered(newestSpeechId(msgsC), "c0")) == ""
        )
        check(
            "C4 the seam names exactly her two speech kinds",
            NovaUnderLogo.isCompletionSpeech("nova") && NovaUnderLogo.isCompletionSpeech("note") &&
                !NovaUnderLogo.isCompletionSpeech("user") && !NovaUnderLogo.isCompletionSpeech("") &&
                !NovaUnderLogo.isCompletionSpeech("card")
        )

        // ---------- D: source pins ----------
        val srcRoot = File(root, "project/src/com/nova/agent")
        val actSrc = File(srcRoot, "NovaMainActivity.kt").readText()
        val underSrc = File(srcRoot, "NovaUnderLogo.kt").readText()
        val autoSrc = File(srcRoot, "NovaAutoRun.kt").readText()
        val confirmSrc = File(srcRoot, "NovaConfirm.kt").readText()
        val chatSrc = File(srcRoot, "NovaChat.kt").readText()
        check(
            "D1 tickChrome's zone scan reads kinds through the completion-speech seam",
            actSrc.contains("NovaUnderLogo.isCompletionSpeech(mm.optString(\"kind\"))")
        )
        check(
            "D2 tickChrome still decides through answerRendered(newestNovaId, underLogoTurnAnchor)",
            actSrc.contains("NovaUnderLogo.answerRendered(newestNovaId, underLogoTurnAnchor)")
        )
        check(
            "D3 NovaUnderLogo carries the seam, pure",
            underSrc.contains("fun isCompletionSpeech(kind: String): Boolean")
        )
        check(
            "D4 the automation road's finish is spoken through NovaConfirm at settle",
            autoSrc.contains("NovaConfirm.postJob(")
        )
        check(
            "D5 NovaConfirm's poster rides NovaChat.surfaceNote",
            confirmSrc.contains("NovaChat.surfaceNote(line)")
        )
        check(
            "D6 surfaceNote appends kind \"note\" — the speech the seam names",
            chatSrc.contains("fun surfaceNote(text: String)") &&
                chatSrc.contains("appendMessage(\"note\", text)")
        )

        resetFace()
        println("SCREEN STEP SETTLE FIXTURE: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
