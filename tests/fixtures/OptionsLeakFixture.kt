package com.nova.agent

import java.io.File

/**
 * OptionsLeakFixture — vc216 FINAL CUT 2, §STEPS-INFORMATION
 * §3 (DESIGN §3.3; register RP-216-I8): the options leak's
 * root fix — the hardened parser (scan ALL matches; a <2
 * match never vetoes a later good block), the widened door
 * (every her-words kind + the direct-put roads), and the
 * render gate (displayTextFor at the render read +
 * addOptionsRow's parse fallback).
 *
 * Asserted throughout: no rendered-body string on the
 * gate's paths contains "[[options:".
 *
 * Usage: OptionsLeakFixture <tempdir> <laneRoot> <baseRoot>
 */
object OptionsLeakFixture {
    private var passes = 0
    private var failures = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        if (cond) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name ${if (detail.isNotEmpty()) "— $detail" else ""}")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        fun src(name: String): String =
            File(root, "project/src/com/nova/agent/$name").readText()

        // ---------- the taught form (today's case, unchanged) ----------
        run {
            val (body, opts) = NovaChat.splitOptions("Body text.\n[[options: Run it | Hold it]]")
            check("taught.splits", opts == listOf("Run it", "Hold it"), opts.toString())
            check("taught.body", body == "Body text.", body)
        }

        // ---------- the veto leg: malformed first, good second ----------
        run {
            val text = "Start. [[options: Only one]] middle [[options: Alpha | Beta]]"
            val (body, opts) = NovaChat.splitOptions(text)
            check("veto.second-splits", opts == listOf("Alpha", "Beta"), opts.toString())
            check("veto.good-block-gone", !body.contains("Alpha"), body)
        }

        // ---------- a single-option block alone: untouched ----------
        run {
            val text = "Answer. [[options: Solo]]"
            val (body, opts) = NovaChat.splitOptions(text)
            check("single.untouched", body == text && opts.isEmpty(), "$body / $opts")
        }

        // ---------- an early-]] block: the later good block splits ----------
        run {
            val text = "Note [[options: A]] trailing | B]] then [[options: Go | Stop]]"
            val (body, opts) = NovaChat.splitOptions(text)
            check("earlyclose.later-splits", opts == listOf("Go", "Stop"), opts.toString())
            check("earlyclose.good-block-gone", !body.contains("Go | Stop"), body)
        }

        // ---------- no block at all ----------
        run {
            val (body, opts) = NovaChat.splitOptions("Plain answer with no card.")
            check("none.untouched", body == "Plain answer with no card." && opts.isEmpty())
        }

        // ---------- the widened door (the gate predicate) ----------
        run {
            check("door.nova", NovaChat.isHerWordsKind("nova"))
            check("door.note", NovaChat.isHerWordsKind("note"))
            check("door.sister", NovaChat.isHerWordsKind("sister"))
            check("door.user-not-her-words", !NovaChat.isHerWordsKind("user"))
            val chat = src("NovaChat.kt")
            check("door.appendMessage-widened", chat.contains("if (isHerWordsKind(kind))"))
            check("door.edit-door-routed", chat.contains("val (splitText, splitOpts) = splitOptions(newText)"))
            val book = src("NovaBookDoor.kt")
            check("door.bookdoor-routed", book.contains("NovaChat.splitOptions(text)"))
            val imp = src("NovaImport.kt")
            check("door.import-routed", imp.contains("NovaChat.splitOptions(m.optString(\"text\", \"\"))"))
        }

        // ---------- the render gate ----------
        run {
            // The import / old-record shape: a well-formed
            // block in the stored text, NO options array.
            val stored = "…on the retry. [[options: Run the clone again now | Hold it for later]]"
            val (body, labels) = NovaChat.displayTextFor(stored)
            check("gate.body-clean", body == "…on the retry.", body)
            check("gate.labels", labels == listOf("Run the clone again now", "Hold it for later"), labels.toString())
            // Every gate path's rendered body is markup-free.
            val shapes = listOf(
                "Answer. [[options: Yes | No]]",
                "[[options: Only one]] then [[options: A | B]]",
                "Text [[options: A]] x | B]] then [[options: Go | Stop]]",
                "No markup at all."
            )
            for ((i, shape) in shapes.withIndex()) {
                val (b, _) = NovaChat.displayTextFor(shape)
                val (_, o) = NovaChat.splitOptions(shape)
                if (o.isNotEmpty()) {
                    check("gate.no-markup-$i", !b.contains("[[options:"), b)
                }
            }
            val act = src("NovaMainActivity.kt")
            check("gate.messageView-wired", act.contains("NovaChat.displayTextFor(m.optString(\"text\"))") ||
                act.contains("NovaChat.displayTextFor(m.optString(\"text\")).first"))
            check("gate.options-row-fallback", act.contains("NovaChat.displayTextFor(m.optString(\"text\", \"\")).second"))
            val export = src("NovaChatExport.kt")
            val speaker = src("NovaMessageRead.kt")
            check("gate.export-wired", export.contains("NovaChat.displayTextFor"))
            check("gate.speaker-wired", speaker.contains("NovaChat.displayTextFor"))
        }

        println("OptionsLeakFixture: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
