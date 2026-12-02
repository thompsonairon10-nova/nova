package com.nova.agent

import java.io.File

/**
 * Vc89VoiceFixture — host proof for vc89 Change 12 (owner
 * order, 2026-11-18 17:40 EST): "Take all generic talk and
 * messages out." No filler enthusiasm ("That is a great
 * news!"), no stock pitches ("Termux is a great way to learn
 * Python and other languages"), no canned assistant offers
 * ("Yes, you can build apps. I can help you plan, code, and
 * deploy them. What kind of apps do you want to build?"), no
 * repetitive greetings or robotic phrasing — in any message
 * she sends, on any brain. The failing examples of record
 * are the 2026-11-18 local-brain transcripts (16:53 and
 * 17:14 EST).
 *
 * THE THREE LEGS, as built:
 *  1. NovaVoiceCheck (new pure seam): genericPatterns — the
 *     stock phrases of record, each traceable to the
 *     generic-chatbot class the owner named — with
 *     genericHits and stripLeadingGeneric.
 *  2. Wiring: stripLeadingGeneric runs where her GENERATED
 *     text lands in NovaChat — the direct local leg's
 *     engineAnswer result, the specialist leg's answer,
 *     fallbackPath's local answer, and the cloud terminal
 *     reply (the runTurn settle). Her CANNED strings are
 *     never passed through it: the drive gate's queue line
 *     riding back through engineAnswer is explicitly
 *     guarded out at both local call sites, and the cloud
 *     settle strips only the generated answerText, never
 *     the canned switch-back prefix or honestyPass's lines.
 *     Paths NOT covered, named: surfaceResult's PC-composed
 *     result text (the PC road is removed in this build;
 *     the text is not a runTurn reply), the notification
 *     relay's composed messages, and NovaCall's spoken
 *     lines — none is a generated chat-turn reply landing
 *     through runTurn.
 *  3. Census: her shipped canned-text surfaces
 *     (NovaFallback's say-so lines,
 *     NovaChatDoors' door texts, NovaLinux's
 *     narration, NovaContext's passages incl.
 *     NovaPersona.PERSONA_TEXT) return ZERO genericHits —
 *     (vc133 correction, pre-freeze, 2026-11-20: NovaBriefing
 *     leaves this census — the file is removed with the
 *     briefing entire; see the (e) list below.)
 *     verified below over the files' full text, so no
 *     rewrite was needed at any source; PERSONA_TEXT is
 *     additionally pinned clean functionally, untouched,
 *     as the task requires (report, never edit).
 *
 * Pins:
 *  (a) genericHits catches every quoted failing phrase and
 *      its named siblings.
 *  (b) A battery of substantive Nova replies (incl. her
 *      DOWN lines and the queue line) is fully clean and
 *      strip-identical.
 *  (c) stripLeadingGeneric removes the filler leads of the
 *      two transcripts' shapes, keeps the remainder
 *      byte-identical, and honours the digit/length guards.
 *  (d) Source pins: the wiring points exist in NovaChat.
 *  (e) The canned-surface census returns zero hits.
 *
 * Usage: Vc89VoiceFixture <tempdir> <treeRoot>
 * (a single argument is also accepted and read as treeRoot)
 */
object Vc89VoiceFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(if (args.size >= 2) args[1] else args[0])
        val srcDir = File(root, "project/src/com/nova/agent")
        check("T0 src tree exists at project/src/com/nova/agent/", srcDir.isDirectory)
        if (!srcDir.isDirectory) {
            println("Vc89VoiceFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        fun srcOf(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }

        // ---------- (a) the failing phrases are caught ----------
        check(
            "(a) the 16:53 enthusiasm lead is caught",
            NovaVoiceCheck.genericHits("That is a great news!").contains("great news")
        )
        check(
            "(a) the 16:53 Termux pitch is caught",
            NovaVoiceCheck.genericHits("Termux is a great way to learn Python and other languages.")
                .contains("great way to learn")
        )
        check(
            "(a) the 17:14 canned offer is caught",
            NovaVoiceCheck.genericHits("Yes, you can build apps. I can help you plan, code, and deploy them.")
                .contains("i can help you plan, code, and deploy")
        )
        check(
            "(a) the 17:14 canned follow-up question is caught (plural and singular)",
            NovaVoiceCheck.genericHits("What kind of apps do you want to build?")
                .contains("what kind of apps do you want to build") &&
                NovaVoiceCheck.genericHits("What kind of app do you want to build?")
                    .contains("what kind of apps do you want to build")
        )
        check(
            "(a) the named siblings are caught",
            NovaVoiceCheck.genericHits("I'd be happy to help with that.").contains("i'd be happy to help") &&
                NovaVoiceCheck.genericHits("As an AI, I don't have access to that.").contains("as an ai") &&
                NovaVoiceCheck.genericHits("Great question!").contains("great question") &&
                NovaVoiceCheck.genericHits("Feel free to ask me anything.").contains("feel free to ask") &&
                NovaVoiceCheck.genericHits("Let me know if you need anything else.")
                    .contains("let me know if you need anything else")
        )

        // ---------- (b) substantive replies are clean ----------
        val substantive = listOf(
            // Her queue line (Change 1's plain line, verbatim shape).
            "“install termux” needs my full brain — it is queued for when I'm back at full power. I have not started it, and I won't pretend to run it on my local brain.",
            // Her local-not-ready DOWN line.
            "My local brain isn't ready on this phone yet, so I can't answer this one yet. Pick a model with /model, or let the local model finish downloading.",
            // Her unavailable DOWN line.
            "I can't reach my full brain, and my local brain isn't ready either: it is not ready. I won't guess my way through work in this state — when the connection is back, or the local model finishes preparing, I'll say so.",
            // Her local-brain state line.
            "I'm running on my local brain right now — Qwen3.5-0.8B (0.8B). My full brain isn't reachable, so I can still chat, summarise, draft, and answer questions from my memory and files — but bigger jobs will wait.",
            // A calendar fact with a name and a time.
            "Your meeting with Trevia Thompson is at 3 pm tomorrow — I moved it from 2 pm like you asked.",
            // A reminder confirmation with a time and a state.
            "Done — I saved the reminder for 7:30 am and it will fire whether the app is open or not.",
            // A download report with numbers and a verification state.
            "That download finished: 184 MB, saved to your files and verified against the publisher's checksum.",
            // A partial-read report with page counts and a fact.
            "I couldn't read that PDF's last 4 pages — the file ends early. The first 12 pages say the lease renews in March.",
            // Her stopped line.
            "Stopped — I halted that turn where it stood. Nothing further was sent or run.",
            // The brief's plain builder line (Lane E's wording).
            "The phone builder isn't set up yet because her Linux isn't set up — I can drive the setup when you're ready.",
            // Her two-steps-ahead voice, with a time and a place.
            "Two steps ahead, like always: your 9 am call is prepped and the notes from yesterday are already in your files."
        )
        for ((i, line) in substantive.withIndex()) {
            check("(b) substantive reply ${i + 1} carries no generic hit", NovaVoiceCheck.genericHits(line).isEmpty())
            check(
                "(b) substantive reply ${i + 1} is strip-identical, byte for byte",
                NovaVoiceCheck.stripLeadingGeneric(line) == line
            )
        }

        // ---------- (c) the stripper at work ----------
        check(
            "(c) the 16:53 transcript shape (enthusiasm + pitch, nothing else) strips to empty",
            NovaVoiceCheck.stripLeadingGeneric(
                "That is a great news! Termux is a great way to learn Python and other languages."
            ) == ""
        )
        check(
            "(c) the 17:14 pitch sentences strip to empty when they lead",
            NovaVoiceCheck.stripLeadingGeneric(
                "I can help you plan, code, and deploy them. What kind of apps do you want to build?"
            ) == ""
        )
        check(
            "(c) a filler lead is cut and the substantive remainder is byte-identical",
            NovaVoiceCheck.stripLeadingGeneric(
                "Great question! Your train leaves at 6:15 pm from platform 4."
            ) == "Your train leaves at 6:15 pm from platform 4."
        )
        check(
            "(c) a stock willingness lead is cut, the fact after it stands",
            NovaVoiceCheck.stripLeadingGeneric(
                "I'd be happy to help! The file you asked for is saved as report.pdf in your files."
            ) == "The file you asked for is saved as report.pdf in your files."
        )
        // The 17:14 transcript's FIRST sentence is the answer
        // to his question ("Can I build apps" → "Yes, you can
        // build apps") — substantive by the owner's own
        // definition, so the stripper stops there and changes
        // nothing; killing that whole pattern is the Change 1
        // guardrail's job (the ask queues before the engine
        // ever answers), not the stripper's.
        val transcript2 = "Yes, you can build apps. I can help you plan, code, and deploy them. What kind of apps do you want to build?"
        check(
            "(c) a substantive lead sentence stops the strip (the answer to his question is never cut)",
            NovaVoiceCheck.stripLeadingGeneric(transcript2) == transcript2
        )
        check(
            "(c) the digit guard: a stock phrase carrying a number is kept whole",
            NovaVoiceCheck.stripLeadingGeneric("Great news — 3 of your packages arrive today!") ==
                "Great news — 3 of your packages arrive today!"
        )
        val longSentence = "That is a great question to ask the landlord before you sign anything on Friday morning, because the deposit terms change after the first month."
        check(
            "(c) the length guard: a long fact-carrying sentence is kept whole even with a stock phrase inside",
            longSentence.length > 80 && NovaVoiceCheck.stripLeadingGeneric(longSentence) == longSentence
        )
        check(
            "(c) empty and filler-free text pass through unchanged",
            NovaVoiceCheck.stripLeadingGeneric("") == "" &&
                NovaVoiceCheck.stripLeadingGeneric("On it — checking your calendar now.") ==
                "On it — checking your calendar now."
        )

        // ---------- (d) the wiring points ----------
        val chat = srcOf("NovaChat.kt")
        check("T1 NovaChat.kt exists", chat.isNotEmpty())
        check(
            "(d) the specialist leg's generated answer is stripped at its landing",
            chat.contains("NovaVoiceCheck.stripLeadingGeneric(stripAndApplyReaction(specAns))")
        )
        check(
            "(d) the direct local leg strips the generated answer, with the canned queue line guarded out",
            chat.contains("if (driveCls != null) t else NovaVoiceCheck.stripLeadingGeneric(t)")
        )
        check(
            "(d) fallbackPath strips its generated answer, with the same canned guard",
            chat.contains("if (NovaFallback.driveClass(userText) != null) t else NovaVoiceCheck.stripLeadingGeneric(t)")
        )
        check(
            "(d) the cloud terminal settle strips the generated answerText",
            chat.contains("val voiceClean = NovaVoiceCheck.stripLeadingGeneric(answerText)")
        )
        check(
            "(d) the seam ships with its pattern list and both doors",
            srcOf("NovaVoiceCheck.kt").contains("val genericPatterns") &&
                srcOf("NovaVoiceCheck.kt").contains("fun genericHits") &&
                srcOf("NovaVoiceCheck.kt").contains("fun stripLeadingGeneric")
        )

        // ---------- (e) the canned-surface census ----------
        for (name in listOf(
            "NovaFallback.kt",
            // vc133 correction, pre-freeze (2026-11-20, vc133
            // charter): "NovaBriefing.kt" is removed from this
            // census list — the file is removed with the
            // briefing entire, so there is no canned surface
            // left to census under that name.
            "NovaChatDoors.kt",
            "NovaLinux.kt", "NovaContext.kt"
        )) {
            val text = srcOf(name)
            check("(e) canned surface $name exists", text.isNotEmpty())
            check(
                "(e) canned surface $name returns zero generic hits",
                NovaVoiceCheck.genericHits(text).isEmpty()
            )
        }
        check(
            "(e) the personality text of record is clean (reported, not edited)",
            NovaVoiceCheck.genericHits(NovaPersona.PERSONA_TEXT).isEmpty()
        )

        if (failures > 0) {
            println("Vc89VoiceFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("Vc89VoiceFixture: ALL PASS")
    }
}
