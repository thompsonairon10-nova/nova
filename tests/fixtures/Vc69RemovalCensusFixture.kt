package com.nova.agent

import java.io.File
import java.util.zip.ZipFile

/**
 * Vc69RemovalCensusFixture — T2 removals made real (vc69):
 * host proof that the SHIPPED file carries none of the
 * removed island / Feed machinery, and that the surfaces the
 * owner KEPT survive.
 *
 * Method: the built APK (the exact file build.sh signed) is
 * opened as a zip. Every classes*.dex entry's bytes and every
 * asset entry's bytes (including the generated self-knowledge
 * bundle, which embeds the shipped sources) are searched for
 * each removed identifier; zip entry NAMES are searched too.
 * Zero hits are required. This fixture's own class file is
 * never inside the APK, so its literals cannot self-match —
 * the search target is the shipped file only.
 *
 * Removed identifiers (owner orders: island removed
 * completely 2026-11-16 08:46 EST; Feed tab + surface +
 * machinery removed 2026-11-14 12:51 EST):
 *  - the island classes: IslandStore, PillIsland, IslandPill
 *    (the kit component), PillMath, PillGeometry, PillMotion,
 *    PillWords, NovaPillCenter, PillCore — plus the removed
 *    AnimatedValue class, proven under the allowlist below;
 *  - the builder-kit island path: builder-kit/island;
 *  - the Feed page machinery: feedKey, feedHash, FEED-01,
 *    view-feed, data-feed-post, "The Feed: A tab".
 * ALLOWLIST (one entry, proven): the bare substring
 * "AnimatedValue" occurs in the dex string table inside
 * "getAnimatedValue" — the android.animation.ValueAnimator
 * accessor (both occurrences verified by offset: each is
 * immediately preceded by "get"). That is the framework API,
 * not the removed class. The class's real dex footprint is
 * its type descriptor, so the census asserts the descriptor
 * "Lcom/nova/agent/AnimatedValue" is absent AND that every
 * bare dex occurrence is accounted for by the getter (bare
 * count == getter count); in assets and entry names the bare
 * token must be absent outright.
 * Plain "feed" is deliberately NOT a token: legitimate words
 * (feedback, the terminal's feed() API, social feeds in
 * connector docs) contain it. Every token above is a distinct
 * identifier whose only referent was the removed machinery.
 *
 * Positive controls (must be PRESENT, or the census is
 * vacuous): the Monitor surface's floating pill strings
 * ("Take over", "Paste" — the surfaces stay in vc73, their
 * machinery is removed; "Hand back" survives only in comments
 * in vc73, never as a dex string, so it cannot be a control),
 * and the Monitor pill strings above. (vc90 gate-expectation
 * correction, pre-freeze, Change 3a: the call readout —
 * NovaCallReadout / callReadout — was a survivor control
 * through vc89; Change 3a deletes the in-chat voice call
 * root-and-branch, readout included, so both strings leave
 * the survivors list; the vc90 removal census negatively
 * censuses them instead.)
 * (vc92 gate-expectation correction, pre-freeze, audit D-8:
 * the Monitor SURFACE itself — the last carrier of the
 * "Take over" literal — was deleted entire in vc92 under
 * the owner's fix-everything order, so "Take over" leaves
 * the survivors list for the same reason the call readout
 * did in vc90. "Paste" stays: it ships with the live
 * clipboard paths, verified present in the vc92 dex.)
 * vc73 inversion: the carried page asset (assets/index.html)
 * must now be ABSENT — it was removed with the migration
 * fallback re-pointed to a safe no-op.
 *
 * Usage: Vc69RemovalCensusFixture <path-to-built-apk>
 */
object Vc69RemovalCensusFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    private val REMOVED = listOf(
        "IslandStore", "PillIsland", "IslandPill", "PillMath",
        "PillGeometry", "PillMotion", "PillWords", "NovaPillCenter",
        "PillCore", "builder-kit/island",
        "feedKey", "feedHash", "FEED-01", "view-feed",
        "data-feed-post", "The Feed: A tab"
    )

    private val SURVIVORS = listOf(
        // vc73: "NovaMonitor" leaves the survivors — the
        // machinery is removed with the PC-remote stack; its
        // surface strings ("Take over" / "Paste") remain in
        // NovaScreens as literals and stay positive controls.
        // vc92: "Take over" leaves too (audit D-8 — the
        // Monitor surface itself deleted entire; see the
        // header note). "Paste" remains a live control.
        "Paste", "NovaMainActivity", "NovaStore"
    )

    /**
     * vc140 (A7): a streaming occurrence counter. The
     * pre-vc140 census materialised every dex and asset
     * entry's bytes into two giant strings (the payload
     * entry alone is ~534 MB) and died of heap at the
     * runner's default in-run — silently: no FAIL lines,
     * the battery's totals absorbed a dead gate. This
     * counter feeds each entry through in 1 MB chunks with
     * a per-token carry, so a token split across a chunk
     * boundary still counts and memory stays bounded by
     * the chunk, never by the entry. Counts keep the old
     * split-count semantics: non-overlapping occurrences
     * over the concatenated stream of each entry class.
     */
    private class TokenCounter(private val toks: List<String>) {
        private val counts = IntArray(toks.size)
        private val carries = Array(toks.size) { "" }
        fun feed(text: String) {
            for (i in toks.indices) {
                val tok = toks[i]
                val buf = carries[i] + text
                var pos = 0
                var lastEnd = 0
                while (true) {
                    val idx = buf.indexOf(tok, pos)
                    if (idx < 0) break
                    counts[i]++
                    pos = idx + tok.length
                    lastEnd = pos
                }
                val holdFrom = maxOf(lastEnd, buf.length - (tok.length - 1))
                carries[i] = if (holdFrom < buf.length) buf.substring(holdFrom) else ""
            }
        }
        fun finish() {
            for (i in toks.indices) {
                val tok = toks[i]
                var pos = 0
                val buf = carries[i]
                while (true) {
                    val idx = buf.indexOf(tok, pos)
                    if (idx < 0) break
                    counts[i]++
                    pos = idx + tok.length
                }
                carries[i] = ""
            }
        }
        fun count(tok: String): Int = counts[toks.indexOf(tok)]
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val apk = File(args[0])
        check("census target exists (the built APK)", apk.isFile && apk.length() > 0, apk.path)

        val watched = REMOVED + listOf(
            "AnimatedValue", "Lcom/nova/agent/AnimatedValue", "getAnimatedValue"
        ) + SURVIVORS
        val dexCounter = TokenCounter(watched)
        val assetCounter = TokenCounter(watched)
        val entryNames = mutableListOf<String>()
        var dexCount = 0
        var assetCount = 0
        var hasCarriedPage = false
        val chunk = ByteArray(1 shl 20)
        ZipFile(apk).use { zip ->
            val entries = zip.entries()
            while (entries.hasMoreElements()) {
                val e = entries.nextElement()
                entryNames.add(e.name)
                if (e.isDirectory) continue
                val counter = when {
                    e.name.matches(Regex("classes\\d*\\.dex")) -> {
                        dexCount++; dexCounter
                    }
                    e.name.startsWith("assets/") -> {
                        assetCount++
                        if (e.name == "assets/index.html") hasCarriedPage = true
                        assetCounter
                    }
                    else -> null
                } ?: continue
                // ISO-8859-1: one byte -> one char, so a plain
                // substring search is a byte search (dex string
                // tables and asset text alike).
                zip.getInputStream(e).use { input ->
                    while (true) {
                        val n = input.read(chunk)
                        if (n < 0) break
                        counter.feed(String(chunk, 0, n, Charsets.ISO_8859_1))
                    }
                }
            }
        }
        dexCounter.finish()
        assetCounter.finish()
        check("census read at least one dex", dexCount >= 1, "dexCount=$dexCount")
        check("census read the assets", assetCount >= 10, "assetCount=$assetCount")
        check(
            // vc73 (owner order 2026-11-18): the carried page
            // asset is REMOVED — the control inverts: the page
            // must NOT ship (NovaMigration's fallback no-ops
            // without it).
            "carried page asset no longer ships (vc73 removal — the migration fallback no-ops without it)",
            !hasCarriedPage
        )

        val names = entryNames.joinToString("\n")
        for (tok in REMOVED) {
            val inDex = dexCounter.count(tok)
            val inAssets = assetCounter.count(tok)
            val inNames = names.split(tok).size - 1
            check(
                "removed identifier absent from shipped file: $tok",
                inDex == 0 && inAssets == 0 && inNames == 0,
                "dex=$inDex assets=$inAssets names=$inNames"
            )
        }
        run {
            val descriptor = "Lcom/nova/agent/AnimatedValue"
            val dHits = dexCounter.count(descriptor)
            val bare = dexCounter.count("AnimatedValue")
            val getter = dexCounter.count("getAnimatedValue")
            val aHits = assetCounter.count("AnimatedValue")
            val nHits = names.split("AnimatedValue").size - 1
            check(
                "removed class absent from shipped file: AnimatedValue (allowlist: framework getAnimatedValue only)",
                dHits == 0 && bare == getter && aHits == 0 && nHits == 0,
                "descriptor dex=$dHits bare dex=$bare getter dex=$getter assets=$aHits names=$nHits"
            )
        }
        check(
            "builder-kit island asset absent from the APK entries",
            entryNames.none { it.contains("builder-kit/island") },
            entryNames.filter { it.contains("builder-kit") }.toString()
        )
        for (tok in SURVIVORS) {
            check(
                "positive control present in shipped dex: $tok",
                dexCounter.count(tok) > 0
            )
        }

        println(
            if (failures == 0) "VC69 REMOVAL CENSUS: ALL PASS ($dexCount dex, $assetCount assets searched)"
            else "VC69 REMOVAL CENSUS: $failures FAILURES"
        )
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
