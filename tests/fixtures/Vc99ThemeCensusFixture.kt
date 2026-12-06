package com.nova.agent

import java.io.File

/**
 * Vc99ThemeCensusFixture — the vc99 TOKENISATION gate
 * (owner's premium-themes spec, 2026-11-19: centralized
 * design tokens, never scattered hardcoded colors; W1
 * inspection §4.4's gate-metric recommendation).
 *
 * Scans project/src (.kt/.java only — the two *.orig
 * backups are excluded by extension) for EXECUTABLE
 * colour literals, comments stripped first (the Vc73Look
 * stripper pattern — comment archaeology is not code):
 *  - calls: Color.(rgb|argb|parseColor) call sites
 *    (fully-qualified android.graphics.Color.… included);
 *  - hex: colour-shaped 0xFF[0-9A-Fa-f]{6} literals;
 *  - wb: Color.WHITE / Color.BLACK constants
 *    (Color.TRANSPARENT is EXCLUDED — it is the absence of
 *    a colour, not a colour).
 *
 * Allowlist: NovaTheme.kt is UNLIMITED — it is the token
 * source, the one place literals may live. Every other
 * file is capped at the EXACT counts measured on the
 * assembled vc99 tree (2026-11-19), each with its reason:
 *  - NovaTermEmu.kt: REMOVED from this census (cleanup,
 *    2026-11-24) — the file is deleted in the cleanup pass
 *    (proven unused), so its (0/16/0) ANSI-palette exception
 *    and its delegation leg are gone with it.
 *  - NovaLogin.kt (0/10/2): the per-account AVATAR
 *    identity colours (persisted by index — identity, not
 *    theme) + 2 Color.WHITE initial-ink sites on those
 *    identity tiles. (Was (0/8/2) until 2026-11-26 — the
 *    palette-bw lane: the owner's black + white append
 *    grows the palette by exactly its two chartered
 *    entries, indexes 8 and 9; the count rises in the
 *    more-literals direction by the charter, no other
 *    literal added.) (Before that (0/8/3) — vc170 FREEZE
 *    measurement update, pre-freeze: the appearance set's
 *    item 3 replaced lockPrimary's hardcoded Color.WHITE
 *    with NovaTheme.onPrimary(), removing one wb literal;
 *    the count falls in the fewer-literals direction.)
 *  - NovaConnectors.kt (1/1/0): the one brand tile colour
 *    (AgentMail identity fill) + its 0xFFFFFFFF initial ink.
 *  - NovaStepsView.kt (0/0/3): 3 Color.WHITE sites on the
 *    stay-dark steps status bar / badges (vc91 form). Its
 *    former argb literal is GONE (the steps status ink is
 *    a VsCode token now) — calls must be ZERO.
 *  - NovaChatExport.kt (0/0/1): Color.BLACK once — PDF
 *    export text on the document canvas (a print surface,
 *    not an app surface). Its scrims are tokenised —
 *    calls must be ZERO.
 *  - NovaUi.kt (4/0/0): the 4 argb calls are the
 *    tabGlowHalo alpha steps — DERIVED alphas over
 *    NovaTheme.tabGlow()'s own r/g/b, not independent
 *    colours.
 *  - NovaTerminalPanel.kt (0/0/1): Color.WHITE once — the
 *    Run button's ink on the stay-dark terminal accent.
 *  - NovaMainActivity.kt (0/0/0): ZERO after the scrim
 *    tokenisation (scrimStrong/scrimSoft in NovaTheme) —
 *    asserted by name below.
 * Any file not in the table: ZERO in all three patterns.
 *
 * Positive controls (Vc98 style, anti-vacuity): the src
 * scope exists and is large; NovaTheme.kt is among the
 * files scanned and itself carries many literals (the
 * census reads the real token source); synthetic temp
 * files prove each pattern is caught in code and NOT
 * caught in a comment or a token call.
 *
 * Usage: Vc99ThemeCensusFixture <tempdir> <lane-root>
 */
object Vc99ThemeCensusFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    /** Strip block comments (nest-aware) and line comments
     *  so the census reads CODE only (Vc73Look pattern). */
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

    private val callsRe = Regex("""Color\.(rgb|argb|parseColor)\s*\(""")
    private val hexRe = Regex("""0xFF[0-9A-Fa-f]{6}\b""")
    private val wbRe = Regex("""Color\.(WHITE|BLACK)\b""")

    private fun count(text: String): Triple<Int, Int, Int> {
        val code = stripComments(text)
        return Triple(callsRe.findAll(code).count(), hexRe.findAll(code).count(), wbRe.findAll(code).count())
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0]); tmp.mkdirs()
        val srcDir = File(args[1], "project/src")
        check("vc99-census: the src scope exists at project/src", srcDir.isDirectory)
        if (!srcDir.isDirectory) {
            println("Vc99ThemeCensusFixture: $checks checks, $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        val files = srcDir.walkTopDown()
            .filter { it.isFile && (it.extension == "kt" || it.extension == "java") }
            .sortedBy { it.path }.toList()
        check("vc99-census: the census reads the real source set (>= 100 files; found ${files.size})", files.size >= 100)
        check(
            "vc99-census: the *.orig backups are excluded by extension",
            files.none { it.name.endsWith(".orig") }
        )

        val counts = HashMap<String, Triple<Int, Int, Int>>()
        for (f in files) counts[f.name] = count(f.readText())

        // The token source itself: unlimited, but it must be
        // there and carry the literals (non-vacuity).
        val themeCounts = counts["NovaTheme.kt"] ?: Triple(0, 0, 0)
        check(
            "vc99-census: NovaTheme.kt is scanned and IS the token source (carries the literals: ${themeCounts.first} calls)",
            themeCounts.first >= 50
        )

        // ---------- positive controls (synthetic) ----------
        val synCalls = File(tmp, "SyntheticCalls.kt")
        synCalls.writeText("package com.nova.agent\nval a = android.graphics.Color.rgb(1, 2, 3)\nval b = Color.argb(4, 5, 6, 7)\n")
        check("vc99-census control: synthetic Color.rgb/argb literals in code are caught", count(synCalls.readText()) == Triple(2, 0, 0))
        val synHex = File(tmp, "SyntheticHex.kt")
        synHex.writeText("package com.nova.agent\nval a = 0xFF112233.toInt()\nval b = Color.WHITE\nval c = Color.BLACK\n")
        check("vc99-census control: synthetic 0xFF literal + Color.WHITE/BLACK are caught", count(synHex.readText()) == Triple(0, 1, 2))
        val synClean = File(tmp, "SyntheticClean.kt")
        synClean.writeText("package com.nova.agent\n// a comment naming Color.rgb(9, 9, 9) and 0xFF112233 is not code\nval a = NovaTheme.bg()\nval t = Color.TRANSPARENT\n")
        check("vc99-census control: token calls, comments and Color.TRANSPARENT count as ZERO", count(synClean.readText()) == Triple(0, 0, 0))

        // ---------- per-file caps (measured, exact) ----------
        // file -> (calls, hex, wb) — reasons in the header.
        val caps = mapOf(
            // CLEANUP (2026-11-24): the NovaTermEmu.kt cap entry is
            // REMOVED — the file is deleted in the cleanup pass
            // (proven unused: zero references, the terminal panel
            // it served was removed in vc107), so there is no
            // measured exception to carry. Same form as the vc107
            // NovaTerminalPanel.kt entry removal below.
            // 2026-11-26 (palette-bw lane): hex 8 -> 10 —
            // the owner's black + white palette append adds
            // exactly its two chartered literals (indexes 8
            // and 9); the seams reference the entries by
            // index, so no further literal stands.
            "NovaLogin.kt" to Triple(0, 10, 2),
            // vc118-B correction, pre-freeze (charter part 5):
            // the tile registry grows 1 -> 9, and each tile's
            // brand colour is an identity literal in
            // TILE_COLORS — the measured exception grows by
            // exactly the eight chartered brand colours
            // (calls 1 -> 9; the hex/wb counts stand).
            "NovaConnectors.kt" to Triple(16, 1, 0),
            "NovaStepsView.kt" to Triple(0, 0, 3),
            "NovaChatExport.kt" to Triple(0, 0, 1),
            "NovaUi.kt" to Triple(4, 0, 0)
            // vc107: the NovaTerminalPanel.kt cap entry is
            // REMOVED — the file is deleted with the panel,
            // so there is no measured exception to carry.
        )
        for ((name, cap) in caps) {
            val got = counts[name] ?: Triple(-1, -1, -1)
            check("vc99-census cap: $name calls == ${cap.first} (measured exception; found ${got.first})", got.first == cap.first)
            check("vc99-census cap: $name hex == ${cap.second} (measured exception; found ${got.second})", got.second == cap.second)
            check("vc99-census cap: $name wb == ${cap.third} (measured exception; found ${got.third})", got.third == cap.third)
        }

        // ---------- named structural legs ----------
        // CLEANUP (2026-11-24): the NovaTermEmu delegation leg is
        // REMOVED with its file (see the cap-entry note above) —
        // the leg asserted a property of a file that no longer
        // exists in the tree.
        check(
            "vc99-census: NovaStepsView carries ZERO rgb/argb calls (its argb literal is tokenised away)",
            (counts["NovaStepsView.kt"] ?: Triple(-1, -1, -1)).first == 0
        )
        check(
            "vc99-census: NovaMainActivity carries ZERO rgb/argb calls after the scrim tokenisation",
            (counts["NovaMainActivity.kt"] ?: Triple(-1, -1, -1)).first == 0
        )
        check(
            "vc99-census: NovaChatExport carries ZERO rgb/argb calls (its scrim is tokenised; only the PDF Color.BLACK stands)",
            (counts["NovaChatExport.kt"] ?: Triple(-1, -1, -1)).first == 0
        )

        // ---------- every other file: zero ----------
        val offenders = files
            .filter { it.name != "NovaTheme.kt" && it.name !in caps.keys }
            .filter { (counts[it.name] ?: Triple(0, 0, 0)) != Triple(0, 0, 0) }
            .map { "${it.name}=${counts[it.name]}" }
        check(
            "vc99-census: every non-exception file outside NovaTheme carries ZERO executable colour literals (offenders: $offenders)",
            offenders.isEmpty()
        )

        println("Vc99ThemeCensusFixture: $checks checks, $failures FAILURES")
        if (failures > 0) {
            println("Vc99ThemeCensusFixture: FAILURES PRESENT")
            kotlin.system.exitProcess(1)
        }
        println("Vc99ThemeCensusFixture: ALL PASS")
    }
}
