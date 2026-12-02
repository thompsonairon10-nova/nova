// THINKING-ECHO FIX (owner order, 2026-11-26 07:17 EST —
// monitor Episode 39): her steps were typing HIS messages.
// Device-proven on build 78 in three screenshots: the
// under-logo pill's thinking headline wore his whole ask
// verbatim ("Thinking — Make all your messages have links
// for phone number, address, url, repos, business names,
// with a professional writing style with no extra characters
// and be formal"), and when his message WAS a whole document
// (his own authored mandate, handed over with "Add this to
// law") the pill grew to hold the entire text — his words
// standing as her steps. Two roots, two fixes:
//   E1/E2 — THE PILL: the thinking feeder composed its line
//     from the turn's own ask (NovaUnderLogo.thinkingLineFor
//     over turn.userText) — the name leg is REMOVED. The
//     thinking-phase line is the phase word alone, her own
//     word ("Thinking", the shipped thread form); the deed
//     takes the line the moment a step runs, through the
//     standing zoneStepFor read. This supersedes the name
//     leg of the 2026-11-25 bubble item (Episode 31): that
//     item's defect — the deed trailing OUTSIDE the bubble —
//     cannot recur, because the zone holds exactly one line
//     in its one bubble and the deed steps replace the phase
//     line through the same bubble.
//   E3–E5 — THE THINKING RECORD: the kind filter judges
//     sentences by SHAPE, not by provenance — a document
//     written in how-to form (a runbook he pastes, a page
//     she reads) passes the filter's how-to test word for
//     word, and if the model parrots it, it lands in her
//     thinking episode, where the summary bullets surface
//     it as her thought. (Probed on the base: the mandate's
//     own lines happen to be blocked by the filter's shape
//     test — the mandate reached the screen through the
//     PILL above, not the filter; the filter's hole is the
//     how-to-shaped document, which its own fixture pins
//     as kept text.) The echo guard (NovaThinkingFilter
//     .dropEchoes over the turn's read corpus — his
//     message plus the turn's user/tool contents) drops
//     any visible unit that is a verbatim run of content
//     she was handed or read, at every thought() feed in
//     NovaChat. Her own reasoning — paraphrase included —
//     is untouched: only verbatim runs of source text drop.
//   E6 — CONTROL: genuine reasoning passes the guard
//     byte-identical; a step's doing line is unchanged.
//   E7 — THE FENCE: the guard stands ONLY on the thinking
//     feeds. His exact words still land where they belong —
//     the answer path and the turn gate's exact-quote road
//     (NovaAnswerStraight) carry no guard.
// Run: ThinkingEchoFixture <tempdir> <treeRoot>

package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

private var failures = 0
private var checks = 0

private fun check(label: String, cond: Boolean, detail: String = "") {
    checks++
    if (cond) println("  PASS  $label")
    else { failures++; println("  FAIL  $label${if (detail.isNotEmpty()) " — $detail" else ""}") }
}

/** His mandate message, as handed to her in one message
 *  ("Add this to law" + the document) — the corpus of
 *  record for the Episode 39 shots. */
private val MANDATE_MESSAGE: String =
    "Add this to law\n" +
        "# Production-Only Code & Runtime Mandate\n\n" +
        "You are operating in **strict production mode**. Every file, component, endpoint, test, " +
        "and runtime artifact you produce must be complete, functional, and ready for real execution.\n\n" +
        "## Non-Negotiable Rules\n" +
        "1. **Zero Placeholders:** Never write `TODO`, `FIXME`, `pass`, `NotImplementedError`, " +
        "empty stubs, half-wired event handlers, or \"implement later\" comments. Every function, " +
        "screen, and route must contain real logic.\n" +
        "2. **Zero Demos, Mocks, or Simulations:** Never fabricate mock data, fake API responses, " +
        "simulated timers, dummy state machines, or \"demo mode\" workarounds in production code.\n" +
        "3. **Real Runtime Only:** Wire real data stores, real state transitions, real " +
        "error/loading/empty states, real permission/auth checks, and real build/verification " +
        "commands. Do not claim something works until it compiles, passes checks, and runs on target.\n" +
        "4. **Top-Tier Engineering Craft:** Use clean separation of concerns, strict types/schemas, " +
        "explicit error handling (no silent catch-and-ignore blocks), defensive input validation, " +
        "and accessible, cohesive UI/UX design.\n" +
        "5. **Fail-Closed Verification:** If a dependency, environment variable, hardware/device " +
        "target, or external service is missing or unverified, report the exact blocker explicitly " +
        "rather than faking success or substituting a stub."

/** A document in how-to form — the runbook shape. Its
 *  middle line passes the shipped kind filter word for
 *  word (the filter's own fixture pins this very sentence
 *  as kept how-to text): the leak of record for the
 *  thinking record. */
private val RUNBOOK_DOC: String =
    "Runbook — clearing a stranded update\n" +
        "When an update package strands in the browser, work through these steps in order.\n" +
        "Check Chrome's Downloads screen and remove the stranded update entries first.\n" +
        "Then fetch the package through the download manager into a shared staging folder.\n" +
        "Close the runbook when the fresh package stands in the staging folder."

/** The runbook's how-to line — the one the filter passes. */
private val RUNBOOK_LINE: String =
    "Check Chrome's Downloads screen and remove the stranded update entries first."

object ThinkingEchoFixture {
    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        val srcDir = File(tree, "project/src/com/nova/agent")
        val chatSrc = File(srcDir, "NovaChat.kt").readText()
        val underLogoSrc = File(srcDir, "NovaUnderLogo.kt").readText()
        val answerStraightSrc = File(srcDir, "NovaAnswerStraight.kt").readText()

        // ---------- E1: the pill's thinking line ----------
        check(
            "E1 the thinking-phase line is the phase word alone — no name, no ask, no quote",
            NovaUnderLogo.thinkingLineFor() == "Thinking"
        )
        check(
            "E1 the composed line rides the zone's chain whole (lineFor returns it untouched)",
            NovaUnderLogo.lineFor("", NovaUnderLogo.thinkingLineFor(), "brain", "brain") == "Thinking"
        )

        // ---------- E2: no user text reaches the line ----------
        val feederStart = chatSrc.indexOf("fun zoneThinkingStepFor")
        val feederEnd = chatSrc.indexOf("private fun runTurn", feederStart)
        val feeder = if (feederStart >= 0 && feederEnd > feederStart) {
            chatSrc.substring(feederStart, feederEnd)
        } else ""
        check(
            "E2 the thinking feeder composes its step through the no-text seam",
            feeder.contains("NovaUnderLogo.thinkingLineFor()"),
            "feeder span found=${feeder.isNotEmpty()}"
        )
        check(
            "E2 the thinking feeder carries no user text at all (turn.userText absent from its span)",
            feeder.isNotEmpty() && !feeder.contains("userText")
        )
        check(
            "E2 NovaUnderLogo holds no userText reference — the seam cannot be re-wired to the ask",
            !underLogoSrc.contains("userText")
        )

        // ---------- E3: the leak, and the guard over the read document ----------
        val rawVisible = NovaThinkingFilter.filterComplete(RUNBOOK_LINE)
        check(
            "E3 premise: the shipped kind filter passes the document's how-to line by shape (the leak the guard closes)",
            rawVisible.contains("Check Chrome's Downloads screen"),
            "filterComplete returned <$rawVisible>"
        )
        val corpus = NovaThinkingFilter.echoCorpusOf(listOf(RUNBOOK_DOC))
        check(
            "E3 a verbatim run of the document she read never lands as her thinking",
            NovaThinkingFilter.dropEchoes(rawVisible, corpus) == ""
        )
        check(
            "E3 the guard also holds over his own message as corpus (the mandate as handed over)",
            NovaThinkingFilter.dropEchoes(
                rawVisible,
                NovaThinkingFilter.echoCorpusOf(listOf(MANDATE_MESSAGE, RUNBOOK_DOC))
            ) == ""
        )

        // ---------- E4: mixed narration — hers kept, the echo dropped ----------
        val hers = "I'll open the settings file and compare its rows against the record first."
        val mixed = "$RUNBOOK_LINE $hers"
        val guardedMixed = NovaThinkingFilter.dropEchoes(mixed, corpus)
        check(
            "E4 her own how-to sentence survives the guard whole",
            guardedMixed.contains(hers),
            "guarded=<$guardedMixed>"
        )
        check(
            "E4 the echoed document line is gone from the same emission",
            !guardedMixed.contains("Downloads screen"),
            "guarded=<$guardedMixed>"
        )
        val wrapped = "I'll file it exactly as written: $RUNBOOK_LINE"
        check(
            "E4 a unit that carries a source sentence inside her lead-in drops whole",
            NovaThinkingFilter.dropEchoes(wrapped, corpus) == ""
        )

        // ---------- E5: the display holds the summary form, no verbatim source lines ----------
        val episodes = JSONArray().put(
            JSONObject().put("kind", "thinking").put("text", guardedMixed)
        )
        val bullets = NovaStepsView.thinkingBulletItems(episodes)
        check(
            "E5 the thinking display's bullets carry none of the document's lines",
            bullets.none { it.contains("Downloads screen") },
            "bullets=$bullets"
        )
        check(
            "E5 her kept sentence still reaches the display (the guard never silences thinking)",
            bullets.any { it.contains("compare its rows") },
            "bullets=$bullets"
        )
        check(
            "E5 the summary form holds (never past the hard cap)",
            bullets.size <= NovaStepsView.thinkingSummaryHardCap(),
            "bullets=${bullets.size}"
        )

        // ---------- E6: control — genuine reasoning untouched ----------
        val reasoning =
            "I'll check the downloads folder for the stranded file first. " +
                "Then I'll compare its checksum against the record and stage a fresh copy."
        check(
            "E6 genuine reasoning passes the guard byte-identical (short-ask corpus)",
            NovaThinkingFilter.dropEchoes(reasoning, NovaThinkingFilter.echoCorpusOf(listOf("flip the theme"))) == reasoning
        )
        check(
            "E6 genuine reasoning passes the guard byte-identical (empty corpus)",
            NovaThinkingFilter.dropEchoes(reasoning, NovaThinkingFilter.echoCorpusOf(emptyList())) == reasoning
        )
        check(
            "E6 a step's doing line is unchanged by the fix",
            NovaUnderLogo.lineFor("Reading the page", "", "fetch", "webfetch") == "Reading the page"
        )

        // ---------- E7: the fence — the guard stands only on the thinking feeds ----------
        check(
            "E7 every NovaSteps.thought( write in NovaChat routes through the one guard helper",
            chatSrc.split("NovaSteps.thought(").size - 1 == 1,
            "raw thought( writes=${chatSrc.split("NovaSteps.thought(").size - 1}"
        )
        check(
            "E7 the guard helper is fed at all seven thinking sites (six over the call's corpus, one built at the narration round)",
            (chatSrc.split("thoughtGuarded(echoCorpus,").size - 1) +
                (chatSrc.split("thoughtGuarded(echoCorpusFor(ctx, msgs),").size - 1) == 7,
            "guarded feeds=${(chatSrc.split("thoughtGuarded(echoCorpus,").size - 1) + (chatSrc.split("thoughtGuarded(echoCorpusFor(ctx, msgs),").size - 1)}"
        )
        check(
            "E7 dropEchoes is named in NovaChat only inside the guard helper (the answer path is unguarded)",
            chatSrc.split("dropEchoes(").size - 1 == 1,
            "dropEchoes mentions=${chatSrc.split("dropEchoes(").size - 1}"
        )
        check(
            "E7 the turn gate's exact-quote road carries no echo guard",
            !answerStraightSrc.contains("dropEchoes")
        )

        println("ThinkingEchoFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
        println("ALL PASS")
    }
}
