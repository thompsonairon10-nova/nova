package com.nova.agent

import java.io.File

/**
 * Vc89BriefVoiceFixture — host proof for vc89 Change 10
 * (owner screenshot, 2026-11-18 17:14 EST, v15.5.1), as
 * re-scoped in vc133: the producers journal in plain
 * words.
 *
 * THE SURVIVING SUBJECT (vc133): NovaChatDoors' shell /
 * build doors and the other journal producers write their
 * failed-action records in her plain words directly — no
 * tool names, no caps status dumps, no parenthesised
 * codes. The journal those records land in (NovaJournal
 * .actions()) has other readers besides the surface that
 * first exposed the raw line — the chat status doors, her
 * page, the retrieval stage — so the producer discipline
 * stands and stays pinned here even though the briefing
 * that surfaced it is gone.
 *
 * vc133 RE-SCOPE, pre-freeze (2026-11-20, vc133 charter —
 * the automatic day briefing is removed entire): the
 * original fixture also pinned the briefing end of the
 * chain — NovaBriefing.briefLine, the pure translator
 * that restated machinery records before they could
 * reach the brief. That end is REMOVED with the composer
 * and the door, so section (a) (the briefLine functional
 * legs), section (b) (the composed-brief legs) and the
 * final (d) pin over NovaBriefing.kt are DELETED with
 * their subject; a dated note stands at each removed
 * section. Sections (c) and the NovaChatDoors half of
 * (d) stand entire.
 *
 * THE TRACE (of record, historical): the raw line
 * "Shell tool not run — Termux not ready (NOT INSTALLED)"
 * was produced by NovaChatDoors.runShellTool's
 * Termux-not-ready leg, which journalled the BuilderState
 * enum name interpolated; the vc89 fix made the producers
 * journal in plain words directly (NovaChatDoors' shell /
 * build doors, and the relay's package-name fallbacks in
 * NovaContext / NovaSmartReply removed).
 *
 * Pins:
 *  (c) Source census (comments stripped): the producer
 *      files no longer contain the raw forms — "Shell tool
 *      not run", "Shell tool could not be sent", "Shell tool
 *      still running", "Shell tool finished in Termux",
 *      "Termux not ready ($state)", "Memory snapshot backup
 *      FAILED", "refresh was refused ($err)", the failed
 *      "Call gate:"/"Call TTS"/RINGING journal forms, and
 *      the relay's package-name fallbacks.
 *  (d) Source pin: the replacement plain lines are present
 *      at the producers (the builder-not-set-up line and
 *      the plain not-approved line in NovaChatDoors).
 *
 * What this does NOT prove: the journal as rendered on
 * his phone — his eyeball is the device gate.
 *
 * Usage: Vc89BriefVoiceFixture <tempdir> <treeRoot>
 * (a single argument is also accepted and read as treeRoot)
 */
object Vc89BriefVoiceFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    /** Strip block comments (nest-aware) and line comments so
     *  the source census reads CODE only. (Same pattern as
     *  Vc81IconFixture.) */
    private fun stripComments(src: String): String {
        val out = StringBuilder()
        var i = 0
        var depth = 0
        var lineComment = false
        while (i < src.length) {
            val c = src[i]
            val n = if (i + 1 < src.length) src[i + 1] else ' '
            when {
                lineComment -> {
                    if (c == '\n') { lineComment = false; out.append(c) }
                    i++
                }
                depth > 0 -> {
                    if (c == '/' && n == '*') { depth++; i += 2 }
                    else if (c == '*' && n == '/') { depth--; i += 2 }
                    else i++
                }
                c == '/' && n == '/' -> { lineComment = true; i += 2 }
                c == '/' && n == '*' -> { depth = 1; i += 2 }
                else -> { out.append(c); i++ }
            }
        }
        return out.toString()
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(if (args.size >= 2) args[1] else args[0])
        val srcDir = File(root, "project/src/com/nova/agent")
        check("T0 src tree exists at project/src/com/nova/agent/", srcDir.isDirectory)
        if (!srcDir.isDirectory) {
            println("Vc89BriefVoiceFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        fun codeOf(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) stripComments(f.readText()) else ""
        }

        // ---------- (a) the translator — DELETED in vc133 ----------
        // vc133 RE-SCOPE, pre-freeze (2026-11-20, vc133
        // charter): this section pinned NovaBriefing
        // .briefLine functionally (the screenshot's raw line
        // and its state variants mapped to plain words, a
        // plain record passed through byte-identical; the
        // vc107 rewrite of its variant ladder stood here).
        // briefLine is REMOVED entire with the briefing
        // composer, so the section retires with its subject.
        // The producer end it backstopped is pinned by
        // sections (c) + (d) below, which stand entire.

        // ---------- (b) the composed brief — DELETED in vc133 ----------
        // vc133 RE-SCOPE, pre-freeze (2026-11-20, vc133
        // charter): this section composed a briefing whose
        // only attention item was the raw record and pinned
        // the plain line in the brief with none of the raw
        // forms. NovaBriefing.compose is REMOVED entire
        // with the briefing, so the section retires with
        // its subject; the removal itself is pinned by
        // Vc133BriefingRemovalFixture's census.

        // ---------- (c) producer source census ----------
        val doors = codeOf("NovaChatDoors.kt")
        check("(c) NovaChatDoors.kt exists in code", doors.isNotEmpty())
        for (raw in listOf(
            "Shell tool not run", "Shell tool could not be sent", "Shell tool still running",
            "Shell tool finished in Termux", "Shell tool sent to Termux", "Linux not ready (\$state)",
            "Phone build asked from chat — not ready (\$state)", "Memory snapshot backup FAILED"
        )) {
            check("(c) NovaChatDoors code no longer contains \"$raw\"", !doors.contains(raw))
        }
        // vc90 correction, pre-freeze (owner order 2026-11-18 20:45 EST,
        // Change 3a): NovaCall.kt is REMOVED entire with the in-chat
        // voice call — the (c) raw-form census over its code is
        // replaced by the absence pin below (the raw forms leave
        // with the file; nothing is passed vacuously).
        check(
            "(c) vc90: NovaCall.kt ships no code — the file is removed with the call (Change 3a)",
            codeOf("NovaCall.kt").isEmpty() && !File(srcDir, "NovaCall.kt").exists()
        )
        // vc94 gate-expectation correction, pre-freeze (Order 12):
        // NovaGooglePhone.kt is DELETED with the Google connector —
        // the (c) dump pin and the (d) journal pin below are
        // replaced by the absence pin (the vc90 NovaCall form:
        // nothing passes vacuously over a missing file).
        check(
            "(c) vc94: NovaGooglePhone.kt ships no code — the file is removed with the Google connector (Order 12)",
            codeOf("NovaGooglePhone.kt").isEmpty() && !File(srcDir, "NovaGooglePhone.kt").exists()
        )
        val context = codeOf("NovaContext.kt")
        check(
            "(c) NovaContext relayCompose no longer falls back to the package name",
            !context.contains("e.optString(\"app\", \"\").ifEmpty { e.optString(\"pkg\", \"\") }.ifEmpty { \"one of your apps\" }")
        )
        val smart = codeOf("NovaSmartReply.kt")
        check(
            "(c) NovaSmartReply owner-facing lines no longer fall back to the package name",
            !smart.contains("set.app.ifEmpty { set.pkg }")
        )

        // ---------- (d) the replacements are present ----------
        check(
            "(d) NovaChatDoors journals the builder-not-set-up fact in plain words at the producer",
            doors.contains("The phone builder isn't set up yet because her Linux isn't set up — I can drive the setup when you're ready")
        )
        check(
            "(d) NovaChatDoors journals the not-approved command plainly",
            doors.contains("A command on your phone didn't run — it wasn't approved")
        )
        // vc90 correction (Change 3a): the (d) NovaCall plain-journal
        // pin stood here — its subject file is REMOVED with the call;
        // the absence pin in section (c) above carries it.
        // vc94 Order 12: the (d) NovaGooglePhone journal pin stood
        // here — its subject file is REMOVED with the connector;
        // the absence pin in section (c) above carries it.
        // vc133 RE-SCOPE, pre-freeze (2026-11-20, vc133
        // charter): the final (d) pin stood here — over
        // NovaBriefing.kt (the pinned BUILDER_NOT_SET_UP_LINE
        // constant + the briefLine seam used by
        // attentionLines). NovaBriefing.kt is REMOVED
        // entire with the briefing, so the pin retires with
        // its file, in the vc90/vc94 form above: nothing
        // passes vacuously over a missing file — the
        // removal is pinned by Vc133BriefingRemovalFixture.

        if (failures > 0) {
            println("Vc89BriefVoiceFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("Vc89BriefVoiceFixture: ALL PASS")
    }
}
