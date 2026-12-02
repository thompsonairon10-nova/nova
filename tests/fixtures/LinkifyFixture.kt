package com.nova.agent

import java.io.File

/**
 * LinkifyFixture — host proof for vc60 G23 (owner order
 * 2026-11-16 12:32 EST): everything in her messages is
 * tappable. Proves the pure span finder (NovaLinkify.findLinks)
 * on representative chat texts:
 *  - a full https URL → one WEB span, exact [start, end),
 *    target as-is;
 *  - a bare domain (with and without a path) → WEB with an
 *    https:// target;
 *  - phone numbers (+1 grouped, plain 10-digit, (area) form,
 *    dotted form, 7-digit local) → PHONE with a tel: target;
 *  - an email → EMAIL with a mailto: target, a sentence-final
 *    period never swallowed (email or URL);
 *  - the negatives the order fences off: a /storage/… file
 *    path yields NO span, a filename ("NovaChat.kt",
 *    "build.gradle") is not a website, a path-like token
 *    ("com/nova/agent/NovaChat.kt") yields nothing, a version
 *    ("15.2.3") and dates ("2026-11-16", "11/16/2026") are
 *    not phones, an IP and a clock time yield nothing, plain
 *    prose yields nothing;
 *  - the overlap rule: a URL containing an email-like segment
 *    stays ONE WEB span; a mixed message yields its spans
 *    sorted by start and non-overlapping;
 *  - source pins: the chat message path in NovaMainActivity
 *    consults NovaLinkify.findLinks, NovaStepsView carries NO
 *    linkification (steps keep tap-to-sheet), and the finder
 *    itself is pure (no Android imports).
 *
 * NOT proven here (device gate, named in work/track-g23.md):
 * the tap actually firing the browser / dialer / mail intent,
 * the accent + underline pixels, and text selection coexisting
 * with LinkMovementMethod on his handset.
 *
 * Usage: LinkifyFixture [tempdir] [laneRoot] — either arg may
 * be the lane root; the first arg that contains the production
 * sources wins, else the vc60 lane of record is used.
 */
object LinkifyFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun single(
        name: String, text: String, kind: NovaLinkify.Kind, target: String, spanText: String
    ) {
        val spans = NovaLinkify.findLinks(text)
        check("$name: exactly one span", spans.size == 1)
        if (spans.size != 1) return
        val s = spans[0]
        check("$name: kind is $kind", s.kind == kind)
        check("$name: target is $target", s.target == target)
        check(
            "$name: span covers exactly \"$spanText\"",
            text.substring(s.start, s.end) == spanText &&
                s.start == text.indexOf(spanText) && s.end == s.start + spanText.length
        )
    }

    private fun none(name: String, text: String) {
        check("$name: no spans", NovaLinkify.findLinks(text).isEmpty())
    }

    @JvmStatic
    fun main(args: Array<String>) {
        // ---------- WEB: full URLs ----------
        val gh = "https://github.com/owner/repo"
        single(
            "github URL", "See $gh for the code",
            NovaLinkify.Kind.WEB, gh, gh
        )
        run {
            val text = "See $gh for the code"
            val s = NovaLinkify.findLinks(text).single()
            check("github URL: exact indices [4, 33)", s.start == 4 && s.end == 33)
        }
        single(
            "URL trailing period is not swallowed", "See https://example.com/a.",
            NovaLinkify.Kind.WEB, "https://example.com/a", "https://example.com/a"
        )
        single(
            "URL in parens keeps the paren outside", "(https://example.com/a)",
            NovaLinkify.Kind.WEB, "https://example.com/a", "https://example.com/a"
        )

        // ---------- WEB: bare domains ----------
        single(
            "bare domain with path", "Try nova.example.com/path today",
            NovaLinkify.Kind.WEB, "https://nova.example.com/path", "nova.example.com/path"
        )
        single(
            "bare github.com", "Open github.com in your browser",
            NovaLinkify.Kind.WEB, "https://github.com", "github.com"
        )
        single(
            "www domain", "Go to www.example.com now",
            NovaLinkify.Kind.WEB, "https://www.example.com", "www.example.com"
        )
        single(
            "domain in parens", "(see example.com)",
            NovaLinkify.Kind.WEB, "https://example.com", "example.com"
        )

        // ---------- PHONE ----------
        single(
            "phone +1 grouped", "Call +1 555-123-4567 when you can",
            NovaLinkify.Kind.PHONE, "tel:+15551234567", "+1 555-123-4567"
        )
        single(
            "phone plain 10-digit", "My number is 5551234567 ok",
            NovaLinkify.Kind.PHONE, "tel:5551234567", "5551234567"
        )
        single(
            "phone (area) form", "Reach me at (555) 123-4567 please",
            NovaLinkify.Kind.PHONE, "tel:5551234567", "(555) 123-4567"
        )
        single(
            "phone dotted form", "Fax 555.123.4567 here",
            NovaLinkify.Kind.PHONE, "tel:5551234567", "555.123.4567"
        )
        single(
            "phone 7-digit local", "Dial 555-1234 locally",
            NovaLinkify.Kind.PHONE, "tel:5551234", "555-1234"
        )
        single(
            "phone sentence-final period stays outside", "Call 555-123-4567.",
            NovaLinkify.Kind.PHONE, "tel:5551234567", "555-123-4567"
        )

        // ---------- EMAIL ----------
        single(
            "email", "Write to bob@example.com soon",
            NovaLinkify.Kind.EMAIL, "mailto:bob@example.com", "bob@example.com"
        )
        run {
            val text = "Mail bob@example.com."
            val spans = NovaLinkify.findLinks(text)
            check(
                "email: sentence period not swallowed",
                spans.size == 1 && text.substring(spans[0].start, spans[0].end) == "bob@example.com" &&
                    spans[0].end == text.length - 1
            )
        }

        // ---------- negatives: paths, filenames, versions, dates, prose ----------
        none("storage path yields nothing", "Saved to /storage/emulated/0/app/build.gradle today")
        run {
            val text = "Saved to /storage/emulated/0/app/build.gradle today"
            val pathStart = text.indexOf("/storage/")
            val pathEnd = text.indexOf("build.gradle") + "build.gradle".length
            check(
                "storage path: no span overlaps the path region",
                NovaLinkify.findLinks(text).none { it.start < pathEnd && pathStart < it.end }
            )
        }
        none("filename NovaChat.kt is not a website", "Open NovaChat.kt to see it")
        none("filename build.gradle is not a website", "The build file is build.gradle here")
        none("path-like token yields nothing", "Edit com/nova/agent/NovaChat.kt now")
        none("version is not a phone", "Now on version 15.2.3")
        none("ISO date is not a phone", "Released 2026-11-16 today")
        none("slash date is not a phone", "It happened on 11/16/2026 ok")
        none("IP address yields nothing", "Ping 192.168.1.1 for the router")
        none("clock time yields nothing", "At 12:32:52 it started")
        none("plain prose yields nothing", "Hello, how are you today? Just checking in.")

        // ---------- overlap: longest wins, one span ----------
        run {
            val url = "https://example.com/users/bob@corp.com/profile"
            val text = "Link: $url end"
            val spans = NovaLinkify.findLinks(text)
            check(
                "overlap: URL with an email-like segment is ONE WEB span",
                spans.size == 1 && spans[0].kind == NovaLinkify.Kind.WEB &&
                    text.substring(spans[0].start, spans[0].end) == url && spans[0].target == url
            )
        }

        // ---------- a mixed message: sorted, non-overlapping ----------
        run {
            val text = "Mail bob@example.com, call 555-123-4567, or see example.com/x"
            val spans = NovaLinkify.findLinks(text)
            check(
                "mixed message: email + phone + web, in thread order",
                spans.size == 3 &&
                    spans[0].kind == NovaLinkify.Kind.EMAIL && spans[0].target == "mailto:bob@example.com" &&
                    spans[1].kind == NovaLinkify.Kind.PHONE && spans[1].target == "tel:5551234567" &&
                    spans[2].kind == NovaLinkify.Kind.WEB && spans[2].target == "https://example.com/x"
            )
            check(
                "mixed message: spans sorted by start and non-overlapping",
                spans.zipWithNext().all { (a, b) -> a.start < b.start && a.end <= b.start }
            )
        }

        // ---------- source pins ----------
        val lane = args.firstOrNull {
            File(it, "project/src/com/nova/agent/NovaMainActivity.kt").exists()
        }?.let { File(it) }
            ?: File(System.getProperty("user.home"), "workspace/nova-muse-look-fix4")
        val mainSrc = File(lane, "project/src/com/nova/agent/NovaMainActivity.kt")
            .readText(Charsets.UTF_8)
        val stepBoxSrc = File(lane, "project/src/com/nova/agent/NovaStepsView.kt")
            .readText(Charsets.UTF_8)
        val linkifySrc = File(lane, "project/src/com/nova/agent/NovaLinkify.kt")
            .readText(Charsets.UTF_8)
        check(
            "grep: the chat message path consults NovaLinkify.findLinks",
            mainSrc.contains("NovaLinkify.findLinks")
        )
        check(
            "grep: the message path arms taps (URLSpan + LinkMovementMethod)",
            mainSrc.contains("URLSpan") && mainSrc.contains("LinkMovementMethod")
        )
        check(
            "grep: NovaStepsView carries NO linkification (steps keep tap-to-sheet)",
            !stepBoxSrc.contains("NovaLinkify") && !stepBoxSrc.contains("findLinks") &&
                !stepBoxSrc.contains("URLSpan")
        )
        check(
            "grep: the finder is pure (no Android imports)",
            !linkifySrc.contains("import android")
        )

        if (failures == 0) {
            println("LINKIFY FIXTURE: ALL PASS")
        } else {
            println("LINKIFY FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
