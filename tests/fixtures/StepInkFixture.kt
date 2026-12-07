package com.nova.agent

import java.io.File

/**
 * STEP-INK FIXTURE — BUILD 149 §STEP-NO-GREY (owner order
 * 2026-12-07 13:24 EST — "I don't want Grey at all", from
 * his phone on build 148: a step stood WHITE while it ran,
 * then turned GREY once it settled).
 *
 * The seam: the §STEPS-STEADY in-chat row (NovaStepsView
 * .stepRowView(act, line: RailLine)) painted the step line
 * `if (line.state == "running") t.text else t.muted` — the
 * answer ink while running, the muted grey once settled —
 * and the row's "Details" label + chevron stood t.faint in
 * every state. The leg: the step line AND the Details
 * label hold t.text — the same near-white ink her answer
 * text carries — running AND settled; no grey anywhere on
 * the step at any point of its life. The kind glyph keeps
 * its settled colours (a failed step's glyph still tints
 * danger); the row's form, pace and behaviour are
 * untouched.
 *
 * Run: compiled against the app classes + android.jar
 * stubs, executed on the JVM (source pins only — the row
 * itself is an Android view).
 */
object StepInkFixture {
    private var passes = 0
    private var failures = 0

    private fun check(name: String, ok: Boolean) {
        if (ok) { passes++; println("PASS $name") }
        else { failures++; println("FAIL $name") }
    }

    private fun readSrc(args: Array<String>, rel: String): String {
        val roots = ArrayList<File>()
        for (a in args) { roots.add(File(a)); roots.add(File(a, "tree")) }
        roots.add(File("."))
        for (r in roots) {
            val f = File(r, "project/src/com/nova/agent/$rel")
            if (f.isFile) return f.readText()
        }
        return ""
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val viewSrc = readSrc(args, "NovaStepsView.kt")
        check("PIN NovaStepsView source read", viewSrc.isNotEmpty())

        // The §STEPS-STEADY in-chat row segment.
        val rowStart = viewSrc.indexOf(
            "private fun stepRowView(\n        act: NovaMainActivity,\n        line: RailLine,")
        val rowEnd = viewSrc.indexOf("fun railView(", rowStart)
        val row = if (rowStart >= 0 && rowEnd > rowStart)
            viewSrc.substring(rowStart, rowEnd) else ""
        check("PIN the steady in-chat row found", row.isNotEmpty())

        // ---------- the step line: one ink, every state ----------
        check("INK the settled-dim is gone from the step line (no running/settled colour fork)",
            row.isNotEmpty() &&
                !row.contains("if (line.state == \"running\") t.text else t.muted"))
        check("INK the step line paints t.text — the answer ink — outright",
            row.contains("act, shownText, 14.5f,\n            t.text,"))
        check("INK the running line still stands bold (form unchanged)",
            row.contains("bold = line.state == \"running\""))
        check("INK her answer prose paints the same t.text (one ink, both surfaces)",
            viewSrc.contains("NovaUi.text(act, line.text, 14.5f, t.text"))

        // ---------- the Details label: same ink ----------
        val dropStart = row.indexOf("val dropRow")
        val drop = if (dropStart >= 0)
            row.substring(dropStart, minOf(row.length, dropStart + 900)) else ""
        check("PIN the dropdown row segment found", drop.isNotEmpty())
        check("INK the Details label holds t.text",
            drop.contains("\"Details\", 12f, t.text"))
        check("INK the chevron holds t.text",
            drop.contains("else \"▾\", 12f, t.text"))
        check("INK no faint ink is painted anywhere on the dropdown row",
            drop.isNotEmpty() && !drop.contains(", t.faint)"))

        // ---------- what the leg did NOT touch ----------
        check("FORM the kind glyph keeps its settled colours (failed still tints danger)",
            row.contains("line.state == \"fail\" -> t.danger"))
        check("FORM the 3000 ms reveal pace stands (leg changed ink only)",
            com.nova.agent.NovaStepsView.RAIL_CHAT_PACE_MS == 3000L)

        println("STEP-INK: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
