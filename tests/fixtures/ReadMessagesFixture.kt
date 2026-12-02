package com.nova.agent

import java.io.File

/**
 * ReadMessagesFixture — host proof for the READ-MESSAGES
 * lane (owner order, 2026-11-27 02:37 EST: "Make 11 labs
 * read her messages, that is separate from the live phone
 * ok"; the form is his, from his screenshot, 2026-11-27
 * 02:39 EST: "i need a speaker icon inside the share tab
 * speak all her messages out loud").
 *
 * The lane: a speaker row inside the chat's Open menu
 * (Share / Download / SOUL.md — NovaChatExport) speaks ALL
 * her messages in the open conversation, in order, through
 * the standing speak door (NovaVoiceStack.speak — the
 * ElevenLabs road in her picked voice). Tapping the row
 * again stops the reading, through the road's standing
 * stop pair. A Settings › Voice switch gates the row —
 * a secondary gate, defaulting to allowing — and gates
 * nothing else. The talk-back call is a separate thing:
 * its files are untouched and this road never reads its
 * state nor calls its path.
 *
 * Pins:
 *  M. herMessages: the conversation read — her messages
 *     only (kind "nova"), in chat order, blanks skipped,
 *     his messages and notes never read, wording untouched.
 *  G. the gate: absent allows, stored rules, and the gate
 *     key is the one the Settings switch writes.
 *  L. the row's two label forms (start / stop).
 *  W. the wiring (source pins, comments stripped): the
 *     menu row's presence + icon + toggle route; the
 *     reader speaking through NovaVoiceStack.speak with
 *     the stop pair in its stop; NO reference to the
 *     call (NovaTalkBack) anywhere in the reader or the
 *     menu file; the Settings gate switch written through
 *     the page's standing switch writer; the speaker
 *     drawable standing in res.
 *
 * Usage: ReadMessagesFixture <tempdir> <treeRoot>
 */
object ReadMessagesFixture {

    private var pass = 0
    private var fail = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            pass++
            println("PASS $name")
        } else {
            fail++
            println("FAIL $name")
        }
    }

    /** A source file with its comments stripped, so a pin
     *  reads code, never prose (the LiveSwitchFixture
     *  discipline). */
    private fun codeOf(root: File, rel: String): String {
        val text = File(root, rel).readText()
        val noBlock = text.replace(Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL), " ")
        return noBlock.lines().joinToString("\n") { line ->
            val idx = line.indexOf("//")
            if (idx >= 0) line.substring(0, idx) else line
        }
    }

    // ---------- M. the conversation read ----------

    private fun messagesSection() {
        val convo = listOf(
            "user" to "Hi Nova",
            "nova" to "Hello — I am here.",
            "note" to "Saved without a timed ping",
            "nova" to "Second answer, with punctuation!",
            "user" to "Thanks",
            "nova" to "   ",
            "nova" to "Third and last."
        )
        check(
            "M1: herMessages returns her messages only, in chat order, blanks skipped",
            NovaMessageRead.herMessages(convo) == listOf(
                "Hello — I am here.",
                "Second answer, with punctuation!",
                "Third and last."
            )
        )
        check(
            "M2: an empty conversation reads as nothing",
            NovaMessageRead.herMessages(emptyList()).isEmpty()
        )
        check(
            "M3: a conversation with none of hers reads as nothing",
            NovaMessageRead.herMessages(listOf("user" to "hi", "note" to "n")).isEmpty()
        )
        check(
            "M4: wording is untouched (inner spacing stands, edges trimmed)",
            NovaMessageRead.herMessages(listOf("nova" to "  a  b  ")) == listOf("a  b")
        )
    }

    // ---------- G. the gate ----------

    private fun gateSection() {
        check("G1: no stored value allows (the gate defaults to allowing)",
            NovaMessageRead.gateOf(null))
        check("G2: a stored ON allows", NovaMessageRead.gateOf(true))
        check("G3: a stored OFF refuses", !NovaMessageRead.gateOf(false))
        check("G4: the gate key is readHerMessages",
            NovaMessageRead.GATE_KEY == "readHerMessages")
    }

    // ---------- L. the row's labels ----------

    private fun labelSection() {
        check("L1: at rest the row is 'Speak her messages'",
            NovaMessageRead.menuLabel(false) == "Speak her messages")
        check("L2: while reading the row is 'Stop speaking'",
            NovaMessageRead.menuLabel(true) == "Stop speaking")
    }

    // ---------- W. the wiring ----------

    private fun wiringSection(root: File) {
        val exportCode = codeOf(root, "project/src/com/nova/agent/NovaChatExport.kt")
        val rowsStart = exportCode.indexOf("fun buildOpenMenuRows")
        val rowsEnd = exportCode.indexOf("fun showFormatChoices")
        val rows = if (rowsStart >= 0 && rowsEnd > rowsStart) {
            exportCode.substring(rowsStart, rowsEnd)
        } else {
            ""
        }
        check(
            "W1: the speaker row stands in the Open menu, wearing ic_line_speaker",
            rows.contains("\"ic_line_speaker\"")
        )
        check(
            "W2: the speaker row's label is the reading-state label seam",
            rows.contains("NovaMessageRead.menuLabel(NovaMessageRead.speaking)")
        )
        check(
            "W3: the speaker row routes to NovaMessageRead.toggle",
            rows.contains("NovaMessageRead.toggle(act)")
        )

        val readerCode = codeOf(root, "project/src/com/nova/agent/NovaMessageRead.kt")
        check(
            "W4: the reader speaks through the standing speak door (the ElevenLabs road)",
            readerCode.contains("NovaVoiceStack.speak(ctx, text)")
        )
        check(
            "W5: the reader's stop runs the road's standing stop pair",
            readerCode.contains("NovaVoice.stopSpeaking()") &&
                readerCode.contains("NovaVoiceStack.stopPlayback()")
        )
        check(
            "W6: the reader captures the open conversation (NovaChat.activeChat) at the tap",
            readerCode.contains("NovaChat.activeChat()")
        )
        check(
            "W7: SEPARATE FROM THE LIVE PHONE — the reader names no call machinery",
            !readerCode.contains("NovaTalkBack")
        )
        check(
            "W8: SEPARATE FROM THE LIVE PHONE — the menu file names no call machinery",
            !exportCode.contains("NovaTalkBack")
        )

        val voiceCode = codeOf(root, "project/src/com/nova/agent/NovaSettingsVoice.kt")
        check(
            "W9: the Settings › Voice gate switch stands, writing the gate key through the page's switch writer",
            voiceCode.contains("\"Read her messages aloud\"") &&
                voiceCode.contains("setTalkSwitch(NovaMessageRead.GATE_KEY, on, refresh)")
        )
        check(
            "W10: flipping the gate off stops a reading in flight",
            voiceCode.contains("if (!on) NovaMessageRead.stop()")
        )
        check(
            "W11: the speaker drawable stands in res/drawable",
            File(root, "project/res/drawable/ic_line_speaker.xml").isFile
        )
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args.getOrElse(1) { "." })
        messagesSection()
        gateSection()
        labelSection()
        wiringSection(root)
        println("ReadMessagesFixture: $pass passed, $fail failed")
        if (fail > 0) kotlin.system.exitProcess(1)
    }
}
