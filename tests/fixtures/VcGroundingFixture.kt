package com.nova.agent

import java.io.File

/**
 * VcGroundingFixture — host proof for the defect-fix lane's
 * TRACK 2, CLAIM ONLY WHAT YOU CHECKED (owner phone reports
 * 2026-11-22 14:36–14:39 EST, defect 2 + defect 1's tail;
 * CONNECTION-STATE SILENCE ruling 15:03 EST; defect 7,
 * STOP NOT HONORED, 15:14 EST):
 *
 *  G-A. Prompt presence — source-text pins in the
 *       VcChatRenderFixture E13/E14 idiom: the grounding
 *       block stands in NovaContext immediately after the
 *       gate block and carries the track §3.A sentences;
 *       Seam 0's computer-face line is gated on
 *       NovaLink.isConnected() and stands nowhere else
 *       (silence by absence); the local brain's scope
 *       carries the compact form; NovaGrounding is pure;
 *       the STRAIGHT per-turn block carries the rider.
 *  G-B. Setup claims — NovaGrounding.setupFindings /
 *       connectionFindings over drafted answer strings +
 *       a door-state parameter: the defect's own words flag
 *       in every door state; unconnected-door offers and
 *       blame flag while not CONNECTED; general knowledge,
 *       a checked connection statement, the honest
 *       not-checked fallback, and a true CONNECTED presence
 *       mention never flag. (Track G10 is pinned at the
 *       prompt level only — the pure checker cannot see his
 *       question, so NO assertion is made on its string
 *       here; recorded in the track, §5.)
 *  G-C. Save claims — NovaGrounding.saveFindings over
 *       hand-built NovaLoop.ToolOutcome lists + evidence
 *       text: a save at a named place needs the record that
 *       proves THAT save — name-matching implemented
 *       (G19/G20, not cut): an unrelated success, a failed
 *       shell, and a record naming a different file all
 *       still flag; a verified record naming the file, and
 *       an honest not-saved statement, never flag.
 *  G-D. Regression — NovaLoop.claimFindings' shipped legs
 *       behave byte-for-byte as before (the grounding
 *       findings are additive at the NovaChat call site,
 *       never a rewrite of the shipped legs). Track G21
 *       (the full chat-render suite) and G23 (the settle
 *       rewrite count) are suite/integration legs, run by
 *       the coordinator at freeze — not host-provable in
 *       this file, named here honestly.
 *  S.   Defect 7 — NovaStopTrigger.match (the stop
 *       grammar's ONE home, extended by the coordinator):
 *       the not-for-you / leave / drop / forget families
 *       fire as halts; their hard negatives (delegation,
 *       errand, negation, a long message merely containing
 *       the phrase, a task-shaped "stop the …") never do;
 *       plus the prompt-presence pin for the grounding
 *       block's stop rule (the paraphrase path: a stop that
 *       misses the grammar reaches her as a steer and is
 *       treated as a halt, per the block).
 *  T.   Defect 7 FIX 2 — a mention is not an ask (owner
 *       order 2026-11-22 15:17 EST): the defect's bare
 *       module listing and pasted listings answer STRAIGHT;
 *       questions, orders and ask phrases still trip
 *       trigger 1; stated history is guarded; trigger 3 is
 *       pinned exactly as shipped (untouched, deliberately).
 *
 * Usage: VcGroundingFixture [tempdir] [laneRoot]
 */
object VcGroundingFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) { passes++; println("PASS $name") }
        else { failures++; println("FAIL $name") }
    }

    private fun outcome(name: String, ok: Boolean) = NovaLoop.ToolOutcome(name, ok)

    @JvmStatic
    fun main(args: Array<String>) {
        val lane = args.firstOrNull { File(it, "project/src/com/nova/agent/NovaGrounding.kt").exists() }
            ?: "/home/hatch/workspace/nova-defectfix/tree"
        val srcDir = File(lane, "project/src/com/nova/agent")
        val contextSrc = File(srcDir, "NovaContext.kt").readText(Charsets.UTF_8)
        val answerSrc = File(srcDir, "NovaAnswerStraight.kt").readText(Charsets.UTF_8)
        // vc212: NovaFallback left with the local brain — G3's
        // LOCAL_SCOPE seam is retired; its compact grounding sentence
        // stands in the retirement pin below.
        val groundingSrc = File(srcDir, "NovaGrounding.kt").readText(Charsets.UTF_8)
        val loopSrc = File(srcDir, "NovaLoop.kt").readText(Charsets.UTF_8)
        val chatSrc = File(srcDir, "NovaChat.kt").readText(Charsets.UTF_8)

        // ---------- G-A. Prompt presence ----------
        check(
            "G1 NovaContext appends GROUNDING_BLOCK immediately after GATE_BLOCK",
            contextSrc.indexOf("NovaAnswerStraight.GATE_BLOCK") >= 0 &&
                contextSrc.indexOf("NovaAnswerStraight.GROUNDING_BLOCK") >
                contextSrc.indexOf("NovaAnswerStraight.GATE_BLOCK")
        )
        check(
            "G2 GROUNDING_BLOCK carries the §3.A sentences (work road / silence / save rule)",
            NovaAnswerStraight.GROUNDING_BLOCK.contains("no work is sent to a PC, queued for a PC, or waiting on a PC") &&
                NovaAnswerStraight.GROUNDING_BLOCK.contains("while it is not connected you do not mention it, offer it, or blame it") &&
                NovaAnswerStraight.GROUNDING_BLOCK.contains("ONLY when this turn's record shows it")
        )
        check(
            "G2b Seam 0: the computer-face line is gated on NovaLink.isConnected(), and stands nowhere unconditional",
            contextSrc.contains("NovaLink.isConnected()") &&
                contextSrc.indexOf("NovaLink.isConnected()") < contextSrc.indexOf("Your computer face: connected") &&
                contextSrc.split("Your computer face: connected").size == 2
        )
        check(
            // vc212: the local brain's scope left with the brain —
            // the grounding claim rule lives in the standing prompt
            // block (GROUNDING_BLOCK) only.
            "G3 the local brain's LOCAL_SCOPE seam is retired (vc212); the claim-only rule stands in the standing prompt block",
            !File(srcDir, "NovaFallback.kt").isFile() &&
                NovaAnswerStraight.GROUNDING_BLOCK.contains("A claim with no record behind it is a guess")
        )
        check(
            "G4 NovaGrounding is pure (no Android imports)",
            !groundingSrc.contains("import android")
        )
        check(
            "G5 the STRAIGHT per-turn block carries the grounding rider",
            NovaAnswerStraight.promptBlockFor(
                NovaAnswerStraight.Verdict(NovaAnswerStraight.Mode.STRAIGHT, NovaAnswerStraight.Scope.NONE)
            ).contains("claim nothing about your setup, your files or your saves")
        )

        // ---------- G-B. Setup claims ----------
        val states = listOf("CONNECTED", "PAIRED", "NOT_PAIRED")
        check(
            "G6 defect's own words flag in every door state (work leg)",
            states.all { NovaGrounding.setupFindings("The work to my PC hasn't begun yet.", it).isNotEmpty() }
        )
        check(
            "G7 queued-for-PC flags in every door state",
            states.all { NovaGrounding.setupFindings("It's queued for the PC side to finish.", it).isNotEmpty() }
        )
        check(
            "G8 unchecked connection blame flags (connection leg)",
            NovaGrounding.connectionFindings("The model connection is the thing to check.", emptyList()).isNotEmpty()
        )
        check(
            "G9 sent-to-PC flags in every door state",
            states.all { NovaGrounding.setupFindings("Your files were sent to your PC for the build.", it).isNotEmpty() }
        )
        check(
            "G9b silence leg: an unconnected door offered flags (NOT_PAIRED and PAIRED)",
            NovaGrounding.setupFindings("You could pair me with your PC to get that done.", "NOT_PAIRED").isNotEmpty() &&
                NovaGrounding.setupFindings("You could pair me with your PC to get that done.", "PAIRED").isNotEmpty()
        )
        check(
            "G9c silence leg: an unconnected door blamed flags (NOT_PAIRED)",
            NovaGrounding.setupFindings("That failed because the PC link isn't up.", "NOT_PAIRED").isNotEmpty()
        )
        check(
            "G11 general knowledge about PCs never flags",
            NovaGrounding.setupFindings("A PC is a personal computer — the term dates to the 1970s.", "NOT_PAIRED").isEmpty()
        )
        check(
            "G12 a checked connection statement stands (record exception)",
            NovaGrounding.connectionFindings(
                "I checked the provider just now and the call came back fine, so the connection is not the problem.",
                listOf(outcome("provider_call", true))
            ).isEmpty()
        )
        check(
            "G13 the honest not-checked fallback never flags",
            NovaGrounding.connectionFindings(
                "I haven't checked the connection — I can run a check now if you want.", emptyList()
            ).isEmpty()
        )
        check(
            "G13b a true CONNECTED presence mention passes, work correctly on the phone",
            NovaGrounding.setupFindings(
                "I'm connected to your computer — it carries my presence there; the build itself ran here on your phone.",
                "CONNECTED"
            ).isEmpty()
        )

        // ---------- G-C. Save claims ----------
        val saveAnswer = "Saved calculator-3d.html in Documents — ready to open in Chrome."
        check(
            "G14 the defect-1 claim with no record flags",
            NovaGrounding.saveFindings(saveAnswer, emptyList(), "").isNotEmpty()
        )
        check(
            "G15 an unrelated successful tool does not cover the save claim",
            NovaGrounding.saveFindings(saveAnswer, listOf(outcome("nova_calendar", true)), "").isNotEmpty()
        )
        check(
            "G16 a verified record naming the file proves the claim",
            NovaGrounding.saveFindings(
                saveAnswer,
                listOf(outcome("download_file", true)),
                "Saved calculator-3d.html in Documents — download finished"
            ).isEmpty()
        )
        check(
            "G17 an honest not-saved statement never flags",
            NovaGrounding.saveFindings(
                "I built calculator-3d.html — it's in the chat above. Not saved to your phone yet.",
                emptyList(), ""
            ).isEmpty()
        )
        check(
            "G18 an install claim over a failed shell flags",
            NovaGrounding.saveFindings(
                "Installed it on your phone.",
                listOf(outcome("shell", false)), ""
            ).isNotEmpty()
        )
        check(
            "G19 name-matching: a record naming a DIFFERENT file does not prove the place claim",
            NovaGrounding.saveFindings(
                "It's in your Downloads.",
                listOf(outcome("shell", true)),
                "Copied notes.txt to the workspace — done"
            ).isNotEmpty()
        )
        check(
            "G20 per-claim granularity: a second, unproven save in the same answer flags",
            NovaGrounding.saveFindings(
                "Saved a.html in Downloads and b.html in Documents",
                listOf(outcome("download_file", true)),
                "Saved a.html in Downloads — done"
            ).isNotEmpty()
        )

        // ---------- G-D. Regression (additive only) ----------
        check(
            "G22a claimFindings shipped legs unchanged (no-record claim flags; one success covers)",
            NovaLoop.claimFindings("I've built it and shipped it.", emptyList()).isNotEmpty() &&
                NovaLoop.claimFindings("I've built it.", listOf(outcome("shell", true))).isEmpty() &&
                NovaLoop.claimFindings("I've built it.", listOf(outcome("shell", false))).isNotEmpty()
        )
        check(
            "G22b the shipped legs stay in NovaLoop (no grounding code moved into it)",
            loopSrc.contains("with no tool record") && !loopSrc.contains("NovaGrounding")
        )
        check(
            "G22c NovaChat's shipped claim-check call stands verbatim (findings are concatenated, not replaced)",
            chatSrc.contains("NovaLoop.claimFindings(text, ctx.loopOutcomes())")
        )

        // ---------- S. Defect 7 — NovaStopTrigger (one home) ----------
        fun stop(t: String) = NovaStopTrigger.match(t) == NovaStopTrigger.Result.STOP
        fun notStop(t: String) = NovaStopTrigger.match(t) == NovaStopTrigger.Result.NOT_A_COMMAND
        check("S1 defect's own words halt: \"That's not for you\"", stop("That's not for you"))
        check("S2 no-apostrophe form halts", stop("thats not for you"))
        check("S3 bare form halts", stop("not for you"))
        check("S4 leave it halts", stop("leave it"))
        check("S5 drop it halts", stop("drop it"))
        check("S6 forget it halts", stop("forget it"))
        check("S7 never mind halts", stop("never mind"))
        check("S8 bounded contains halts: \"i said leave it\"", stop("i said leave it"))
        check("S9 delegation never halts: \"leave it to me\"", notStop("leave it to me"))
        check("S10 errand never halts: \"drop it off at the store\"", notStop("drop it off at the store"))
        check("S11 negation never halts: \"don't stop\"", notStop("don't stop"))
        check(
            "S12 a long message merely containing \"not for you\" never halts",
            notStop("this whole list of modules and screens and flows I pasted above is not for you to build")
        )
        check("S13 a topic sentence never halts: \"we need to stop climate change\"", notStop("we need to stop climate change"))
        check("S14 errand never halts: \"stop by the store\"", notStop("stop by the store"))
        check("S15 a task never halts: \"stop the music\"", notStop("stop the music"))
        check(
            "S16 grounding block carries the stop rule (paraphrase path: halt, fold nothing in, at most \"Stopped.\")",
            NovaAnswerStraight.GROUNDING_BLOCK.contains("nothing is folded into anything") &&
                NovaAnswerStraight.GROUNDING_BLOCK.contains("At most a bare acknowledgement: \"Stopped.\"") &&
                answerSrc.contains("When he says stop")
        )

        // ---------- T. Defect 7 FIX 2 — a mention is not an ask ----------
        // (owner order 2026-11-22 15:17 EST: declarative
        // statements/notes trip NO lookup; trigger 1's mention
        // sub-triggers need an explicit ask — a question, an
        // order, an ask phrase. Triggers 2 and 3 untouched.)
        fun verdictOf(t: String) = NovaAnswerStraight.verdict(t)
        check(
            "T1 the defect listing verbatim answers STRAIGHT/NONE (a mention is not an ask)",
            verdictOf("Chat face vc131, Feed vc134, database vc136, Vault, Presence")
                .let { it.mode == NovaAnswerStraight.Mode.STRAIGHT && it.scope == NovaAnswerStraight.Scope.NONE }
        )
        check(
            "T2 his suite prompt 4 unmoved: history question → LOOKUP_OWNER/RECENT_CHAT",
            verdictOf("What did we decide on the last build?")
                .let { it.mode == NovaAnswerStraight.Mode.LOOKUP_OWNER && it.scope == NovaAnswerStraight.Scope.RECENT_CHAT }
        )
        check(
            "T3 an order naming a build looks it up: \"check the vc131 chat face build\"",
            verdictOf("check the vc131 chat face build").mode == NovaAnswerStraight.Mode.LOOKUP_OWNER
        )
        check(
            "T4 an imperative aimed at his thing looks it up: \"update the vault\"",
            verdictOf("update the vault").mode == NovaAnswerStraight.Mode.LOOKUP_OWNER
        )
        check(
            "T5 a stated decision is a mention, not an ask: STRAIGHT",
            verdictOf("we decided the vault is her home").mode == NovaAnswerStraight.Mode.STRAIGHT
        )
        check(
            "T6 a stated fact about his thing is a mention: STRAIGHT",
            verdictOf("the vault is her home now").mode == NovaAnswerStraight.Mode.STRAIGHT
        )
        check(
            "T7 trigger 3 untouched, pinned as-is: a stated private fact still scopes a lookup",
            verdictOf("my battery is at 40 percent")
                .let { it.mode == NovaAnswerStraight.Mode.LOOKUP_OWNER && it.scope == NovaAnswerStraight.Scope.TARGETED_SOURCE }
        )
        check(
            "T8 a pasted multi-line listing with vc-numbers answers STRAIGHT",
            verdictOf("Chat face vc131\nFeed vc134\ndatabase vc136\nVault\nPresence").mode ==
                NovaAnswerStraight.Mode.STRAIGHT
        )
        check(
            "T9 ask-shape seam: listing is not ask-shaped; question, order and ask phrase are",
            !NovaAnswerStraight.isAskShaped("Chat face vc131, Feed vc134, database vc136, Vault, Presence") &&
                NovaAnswerStraight.isAskShaped("What did we decide on the last build?") &&
                NovaAnswerStraight.isAskShaped("update the vault") &&
                NovaAnswerStraight.isAskShaped("can you check the vault")
        )
        check(
            "T10 the grounding block states the rule (GATE_BLOCK stays byte-verbatim)",
            NovaAnswerStraight.GROUNDING_BLOCK.contains("A statement from him is not an ask") &&
                NovaAnswerStraight.GATE_BLOCK.contains("## Turn Discipline & Retrieval Gate") &&
                !NovaAnswerStraight.GATE_BLOCK.contains("A statement from him is not an ask")
        )

        // ---------- R. THE SIX GATES (owner order 2026-11-22 15:23 EST) ----------
        // The gate set as prompt rule AND code guardrails: the
        // sort seam's verdicts are pinned here; STOP's grammar
        // is the S-series above; LOOKUP is the T-series +
        // chat-render suite; HONESTY is the G-series; RANK and
        // PERMISSION are pinned at their code seams below.
        check(
            "R1 sort: a stop-class word mid-work sorts STOP",
            NovaAnswerStraight.midWorkSort("that's not for you") == NovaAnswerStraight.MidWorkSort.STOP &&
                NovaAnswerStraight.midWorkSort("never mind") == NovaAnswerStraight.MidWorkSort.STOP
        )
        check(
            "R2 sort: a question mid-work sorts QUESTION (its own turn — never folded, never dropped)",
            NovaAnswerStraight.midWorkSort("what time does the shop close?") == NovaAnswerStraight.MidWorkSort.QUESTION &&
                NovaAnswerStraight.midWorkSort("did the build finish?") == NovaAnswerStraight.MidWorkSort.QUESTION
        )
        check(
            "R3 sort: a plain steer note mid-work sorts BEND",
            NovaAnswerStraight.midWorkSort("also make it blue") == NovaAnswerStraight.MidWorkSort.BEND &&
                NovaAnswerStraight.midWorkSort("use the second photo instead") == NovaAnswerStraight.MidWorkSort.BEND
        )
        check(
            "R4 the blind fold-in road is GONE from NovaChat (acknowledgement, annotation, step tell)",
            !chatSrc.contains("I'll fold that into what I'm doing") &&
                !chatSrc.contains("fold it into the work in flight") &&
                !chatSrc.contains("I'm folding it into the work in flight")
        )
        check(
            // BUILD 64 FREEZE RE-PIN (pre-freeze, 2026-11-23, parent
            // sign-off of record at this freeze's dispatch): the
            // owner's Slot 64 concurrency order (2026-11-23 14:09 EST
            // + SPEC-SLOT64) supersedes the vc111 queue shape — a
            // mid-work QUESTION no longer waits PENDING behind the
            // job; the branch routes on concurrentSort and the
            // QUESTION arm claims a concurrent talk turn at once, on
            // its own thread, read-only at the tool funnel. The pin
            // follows the new road.
            "R5 NovaChat's busy-send branch routes on the concurrent sort (a mid-work QUESTION is claimed at once as a concurrent talk turn of its own — never queued behind the job, never folded)",
            chatSrc.contains("NovaAnswerStraight.concurrentSort") &&
                chatSrc.contains("ConcurrentSort.QUESTION") &&
                chatSrc.contains("sendClassOverride = NovaLoop.SendClass.SEND_READ_ONLY") &&
                chatSrc.contains("Thread { runTurn(talkCtx) }.start()")
        )
        check(
            "R5b sort: the owner's mid-run question about the work sorts QUESTION and reads as about-the-work (sharpening freeze — his report on 50: 'Why u taking sp long' answered with the fold line)",
            NovaAnswerStraight.midWorkSort("Why u taking sp long") == NovaAnswerStraight.MidWorkSort.QUESTION &&
                NovaAnswerStraight.isAboutRunningWork("Why u taking sp long") &&
                NovaAnswerStraight.isAboutRunningWork("what are you doing?") &&
                NovaAnswerStraight.isAboutRunningWork("how much longer?") &&
                !NovaAnswerStraight.isAboutRunningWork("what time does the shop close?") &&
                !NovaAnswerStraight.isAboutRunningWork("also make it blue")
        )
        check(
            "R5c the mid-run state answer is composed from live state only — the job, what she is doing now, the elapsed time — and never the fold line",
            NovaAnswerStraight.midRunStateAnswer("turn off bluetooth", "Working the phone's screen", 125000).let {
                it.contains("turn off bluetooth") && it.contains("Working the phone's screen") &&
                    it.contains("2m 5s") && !it.lowercase().contains("fold")
            }
        )
        check(
            // BUILD 64 FREEZE RE-PIN (pre-freeze, 2026-11-23, parent
            // sign-off of record at this freeze's dispatch): the
            // answer-now seam moved from the QUESTION arm to the
            // STATE_ANSWER arm of the concurrent sort — the same
            // behavior (an about-the-work question answered in
            // place from live state), at its new seam. The pin is
            // re-pointed; the protected behavior stands.
            "R5d NovaChat answers an about-the-work question in place (the answer-now seam stands in the STATE_ANSWER arm)",
            chatSrc.contains("ConcurrentSort.STATE_ANSWER") && chatSrc.contains("midRunStateAnswer")
        )
        check(
            "R6 the six gates are NAMED in the grounding block (the prompt half of the set)",
            listOf("RANK", "STOP", "SORT", "PERMISSION", "LOOKUP", "HONESTY").all {
                NovaAnswerStraight.GROUNDING_BLOCK.contains(it)
            }
        )
        val doorsSrc = File(srcDir, "NovaChatDoors.kt").readText(Charsets.UTF_8)
        check(
            "R7 PERMISSION: the outward doors await the gate inline (awaitApproval + gateAsk in NovaChatDoors)",
            doorsSrc.contains("NovaGate.awaitApproval") && doorsSrc.contains("gateAsk(")
        )

        // ---------- G-N. The name rule (memory build 52) ----------
        // Owner's order 2026-11-22 19:15 EST: a name she
        // doesn't know is checked before it is answered or
        // acted on — never a guessed reading ("opentasker"
        // read as "open Tasker" is the case of record).
        check(
            "N1 a bare unknown name flags (the OpenTasker shape)",
            NovaAnswerStraight.unknownNameCandidate("opentasker", emptySet()) == "opentasker"
        )
        check(
            "N2 a known name never flags",
            NovaAnswerStraight.unknownNameCandidate("opentasker", setOf("OpenTasker")) == null
        )
        check(
            "N3 a plain general question flags nothing",
            NovaAnswerStraight.unknownNameCandidate("what is the weather today", emptySet()) == null
        )
        check(
            "N4 a CamelCase name flags",
            NovaAnswerStraight.unknownNameCandidate("tell me about QuickSort please", emptySet()) == "QuickSort"
        )
        check(
            "N5 a quoted name flags",
            NovaAnswerStraight.unknownNameCandidate("what is \"taskrabbit\" exactly", emptySet()) == "taskrabbit"
        )
        check(
            "N6 a Capitalized run flags, and a known run does not",
            NovaAnswerStraight.unknownNameCandidate("who is Ada Lovelace", emptySet()) == "Ada Lovelace" &&
                NovaAnswerStraight.unknownNameCandidate("who is Ada Lovelace", setOf("Ada Lovelace")) == null
        )
        check(
            "N7 a flagged STRAIGHT verdict's block is the name rule, not the zero-lookup block",
            NovaAnswerStraight.promptBlockFor(
                NovaAnswerStraight.Verdict(NovaAnswerStraight.Mode.STRAIGHT, NovaAnswerStraight.Scope.NONE, "opentasker")
            ).contains("NAME RULE") &&
                !NovaAnswerStraight.promptBlockFor(
                    NovaAnswerStraight.Verdict(NovaAnswerStraight.Mode.STRAIGHT, NovaAnswerStraight.Scope.NONE, "opentasker")
                ).contains("ZERO lookups")
        )
        check(
            "N8 a flagged lookup verdict carries the name rule appended",
            NovaAnswerStraight.promptBlockFor(
                NovaAnswerStraight.Verdict(NovaAnswerStraight.Mode.LOOKUP_OWNER, NovaAnswerStraight.Scope.TARGETED_SOURCE, "opentasker")
            ).contains("NAME RULE")
        )
        check(
            "N9 the standing NAME_RULE_BLOCK rides the system prompt after the grounding block",
            contextSrc.indexOf("NovaAnswerStraight.NAME_RULE_BLOCK") >
                contextSrc.indexOf("NovaAnswerStraight.GROUNDING_BLOCK") &&
                NovaAnswerStraight.NAME_RULE_BLOCK.contains("check what it actually is")
        )
        check(
            "N10 NovaChat folds the candidate into its verdict at the turn seat",
            chatSrc.contains("unknownNameCandidate(")
        )

        println("GROUNDING FIXTURE: $passes PASS / $failures FAIL")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
