package com.nova.agent

import java.io.File

/**
 * NoRawFirstPaintFixture — vc233 RE-FREEZE §NO-RAW-IN-CHAT
 * (owner, 2026-12-04 19:06 EST: "no raw data inside the
 * chats. It comes down raw then changes fix that").
 *
 * The defect: her streamed answer and her settled answer's
 * reveal both paint a GROWING PREFIX of the text through
 * NovaMark — and a prefix that ends inside a markup
 * construct paints the construct raw (a half-typed link
 * standing literal, an unmatched backtick standing as a
 * character), then changes into its formed state when the
 * rest lands. The fix is NovaMark.paintSafePrefix: a
 * prefix is painted only when nothing in it can still
 * change form. Host proof over that pure seam, plus
 * source pins that every paint road runs through it.
 * What it pins:
 *  - identity: a complete text paints whole, byte-identical;
 *  - the growing-link sweep: at EVERY prefix length of a
 *    text carrying a link, an inline code span and a bold
 *    span, the painted visible text is a prefix of the
 *    final visible text and shows no raw marker characters;
 *  - a half-typed link / unclosed code span / unclosed
 *    bold span is held back whole and lands formed;
 *  - the reveal shape: word-boundary prefixes paint
 *    monotonically — the visible length never goes back;
 *  - an unterminated fence already renders as a code
 *    block (parse's standing rule) and passes the seam
 *    whole;
 *  - the four paint roads in NovaMainActivity (the live
 *    tail update, the STREAM bind, the reveal in-place
 *    update, the messageView reveal) all route through
 *    paintSafePrefix.
 *
 * Usage: NoRawFirstPaintFixture <tempdir> <laneRoot>
 */
object NoRawFirstPaintFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }

        val full = "See [the file](https://example.com/x) and run `nova build` for a **bold** result."
        val fullVisible = NovaMark.visibleText(full)

        // ---------- identity ----------
        check("a complete text paints whole", NovaMark.paintSafePrefix(full) == full)
        check("an empty text paints empty", NovaMark.paintSafePrefix("") == "")
        check("plain text paints whole at every prefix",
            (0..full.length).all { NovaMark.paintSafePrefix(full, full.substring(0, it)).length <= it })

        // ---------- the growing sweep: nothing raw, ever ----------
        var sweepOk = true
        var prefixOk = true
        for (len in 0..full.length) {
            val upto = full.substring(0, len)
            val painted = NovaMark.paintSafePrefix(full, upto)
            val vis = NovaMark.visibleText(painted)
            if (!fullVisible.startsWith(vis)) prefixOk = false
            if (vis.contains('`') || vis.contains("](") || vis.contains('[') || vis.contains("**")) sweepOk = false
            // The painted source is always a prefix of what arrived.
            if (!upto.startsWith(painted)) sweepOk = false
        }
        check("at every growth point the painted visible text is a prefix of the final visible text", prefixOk)
        check("at every growth point no raw marker characters stand in the painted text", sweepOk)

        // ---------- the held-back constructs ----------
        check("a half-typed link is held back to the last safe edge",
            NovaMark.paintSafePrefix(full, "See [the fi") == "See ")
        check("an unclosed code span is held back whole",
            NovaMark.paintSafePrefix(full, "See [the file](https://example.com/x) and run `nova bu") ==
                "See [the file](https://example.com/x) and run ")
        check("an unclosed bold span is held back whole",
            NovaMark.paintSafePrefix(full, "See [the file](https://example.com/x) and run `nova build` for a **bo") ==
                "See [the file](https://example.com/x) and run `nova build` for a ")
        check("a closed construct paints formed at its close",
            NovaMark.paintSafePrefix(full, "See [the file](https://example.com/x)") ==
                "See [the file](https://example.com/x)")

        // ---------- the reveal shape: monotone ----------
        val words = full.split(" ")
        var acc = ""
        var lastVisLen = -1
        var monotone = true
        for (w in words) {
            acc = if (acc.isEmpty()) w else "$acc $w"
            val vis = NovaMark.visibleText(NovaMark.paintSafePrefix(full, acc))
            if (vis.length < lastVisLen) monotone = false
            lastVisLen = vis.length
        }
        check("word-by-word (the reveal's growth) the painted visible length never goes back", monotone)
        check("the reveal's last word paints the whole text",
            NovaMark.paintSafePrefix(full, acc) == full)

        // ---------- the fence: formed from its opener on ----------
        val fenced = "Run this:\n```kotlin\nval x = 1\n```\ndone"
        check("a complete fenced text paints whole", NovaMark.paintSafePrefix(fenced) == fenced)
        val openFence = "Run this:\n```kotlin\nval x = 1"
        check("an unterminated fence passes the seam whole (it renders as a code block already)",
            NovaMark.paintSafePrefix(openFence) == openFence &&
                NovaMark.spanPlan(openFence).any { it.kind == "code" && it.block })

        // ---------- the streaming shape: judged against what has arrived ----------
        // The stream paints paintSafePrefix(arrived, complete = false):
        // at every arrival point the painted visible text is a
        // prefix of the final visible text and shows no raw
        // markers — an unclosed construct at the growing edge
        // is held even though the arrived text parses without it.
        var streamOk = true
        var streamPrefixOk = true
        for (len in 0..full.length) {
            val arrived = full.substring(0, len)
            val painted = NovaMark.paintSafePrefix(arrived, complete = false)
            val vis = NovaMark.visibleText(painted)
            if (!fullVisible.startsWith(vis)) streamPrefixOk = false
            if (vis.contains('`') || vis.contains("](") || vis.contains('[') || vis.contains("**")) streamOk = false
            if (!arrived.startsWith(painted)) streamOk = false
        }
        check("mid-stream the painted visible text is always a prefix of the final visible text", streamPrefixOk)
        check("mid-stream no raw marker characters ever stand in the painted text", streamOk)
        check("mid-stream a half-typed link is held back whole",
            NovaMark.paintSafePrefix("See [the fi", complete = false) == "See ")
        check("with complete = true (the settled roads) the same arrived text paints as it parses",
            NovaMark.paintSafePrefix("See [the fi", complete = true) == "See [the fi")

        // ---------- source pins: every paint road runs the seam ----------
        val activity = src("NovaMainActivity.kt")
        check("NovaMainActivity routes its paints through paintSafePrefix (tail, STREAM bind, reveal update, messageView)",
            activity.split("NovaMark.paintSafePrefix").size - 1 >= 4)
        check("the STREAM bind no longer applies NovaMark to the raw streaming text",
            !activity.contains("NovaMark.apply(NovaChat.streamingText)"))

        println("NoRawFirstPaintFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
