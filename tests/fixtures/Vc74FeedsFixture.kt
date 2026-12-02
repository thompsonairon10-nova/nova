package com.nova.agent

import java.io.File
import kotlin.system.exitProcess

/**
 * Vc74FeedsFixture — host proof for vc74 charter item 4
 * (the Feeds tab; Track 4 landing).
 *
 * Proven against the RECORDED REAL samples in
 * tests/feeds-samples/ (pruned copies of the bodies fetched
 * live at census time — the vc74 census samples of
 * 2026-11-18 for the RDF dialect body, the vc134 census
 * samples of 2026-11-21 for the shipped set):
 *  1. The shipped source list (vc134 form): 18 endpoints,
 *     all HTTPS, ids unique, every one an RSS/Atom feed;
 *     the census-dead keyless sources (Reddit) absent; the
 *     pre-vc134 ids absent.
 *  2. The XML scanner on the dialects the shipped set
 *     carries: OpenAI / The Decoder RSS 2.0 (exact first
 *     title/link/date), The Verge AI Atom (entry +
 *     rel="alternate" href), an inline <source> origin-label
 *     body, and RSS 1.0/RDF (items are channel siblings,
 *     dc:date) — the RDF dialect has no carrier in the
 *     vc134 set, so its leg parses the recorded RDF body
 *     against a synthetic source: the leg's subject is the
 *     scanner dialect, which stands unchanged.
 *  3. vc134 REMOVAL PINS: the JSON parsers (HN / the social
 *     APIs) and their kinds are gone from the shipped
 *     sources — this section pinned them until vc134
 *     removed their sources entire (owner order
 *     2026-11-20: the feed is all AI news); the removal
 *     census proper is Vc134FeedFixture.
 *  4. Dedupe: the same story via two carriers collapses to
 *     the earliest copy with merged attribution; tracking
 *     parameters do not defeat URL matching; distinct stories
 *     never collapse.
 *  5. The curation contract: the prompt numbers every pooled
 *     item and demands the strict-JSON shape; parseCuration
 *     resolves real picks, drops unknown numbers, caps
 *     summaries, and returns null (curation DOWN) on any shape
 *     failure — a partial invention cannot render.
 *  6. Serve/offline: FRESH inside 30 minutes, STALE past it
 *     (age-labelled by the page), EMPTY with no cache; the
 *     DOWN and unranked strings carry no headline-shaped text.
 *  7. Cache round-trip through the shipped (de)serialisers.
 *  8. The no-fluff census: the new Feeds sources carry none
 *     of the banned pre-vc69 Feed tokens (Vc69RemovalCensus-
 *     Fixture's token law) and no placeholder vocabulary; the
 *     cache key is "feedsCache", never the legacy "feed" key.
 *
 * args: [0] = samples dir, [1] = tree root.
 */
object Vc74FeedsFixture {

    private var passed = 0
    private var failed = 0
    private val failures = mutableListOf<String>()

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            passed++
            println("PASS  $name")
        } else {
            failed++
            failures.add(name)
            println("FAIL  $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val samples = File(args[0])
        val tree = File(args[1])
        fun sample(name: String) = File(samples, name).readText()
        fun src(id: String) = NovaFeeds.sourceById(id)!!

        // ---------- 1. the source list (vc134 form) ----------
        check("sources: 18 endpoints ship", NovaFeeds.SOURCES.size == 18)
        check(
            "sources: all HTTPS, ids unique",
            NovaFeeds.SOURCES.all { it.url.startsWith("https://") } &&
                NovaFeeds.SOURCES.map { it.id }.distinct().size == NovaFeeds.SOURCES.size
        )
        check(
            "sources: every shipped source is an RSS/Atom feed",
            NovaFeeds.SOURCES.all { it.kind == NovaFeeds.Kind.FEED }
        )
        check(
            "sources: census-dead Reddit is not shipped",
            NovaFeeds.SOURCES.none { it.url.contains("reddit") }
        )
        check(
            "sources: the pre-vc134 ids are gone",
            NovaFeeds.SOURCES.none {
                it.id in setOf(
                    "bbc", "guardian", "npr", "aljazeera", "nyt", "gnews", "sky", "cbc", "dw",
                    "ars", "verge", "hn", "mastodon-tag", "mastodon-fosstodon",
                    "bsky-bskyapp", "bsky-nytimes", "lemmy"
                )
            }
        )

        // ---------- 2. RSS 2.0 ----------
        val openai = NovaFeeds.parseFeed(sample("openai.xml"), src("openai"))
        check("openai: 3 items parsed", openai.size == 3)
        check(
            "openai: first title exact",
            openai.isNotEmpty() && openai[0].title == "Combatting adversarial distillation"
        )
        check(
            "openai: first link exact",
            openai.isNotEmpty() && openai[0].url ==
                "https://openai.com/index/combatting-adversarial-distillation"
        )
        check(
            "openai: pubDate parsed (RFC-822)",
            openai.isNotEmpty() && openai[0].publishedMs == 1795168800000L
        )
        check(
            "openai: excerpt is the description text",
            openai.isNotEmpty() && openai[0].excerpt.startsWith("OpenAI\u2019s layered approach")
        )
        check(
            "canonical URL drops tracking parameters and the fragment",
            NovaFeeds.canonicalUrl("https://example.com/a?utm_source=feed&b=1#frag") ==
                "https://example.com/a?b=1"
        )

        val decoder = NovaFeeds.parseFeed(sample("decoder.xml"), src("decoder"))
        check("decoder: 3 items parsed", decoder.size == 3)
        check(
            "decoder: first title exact",
            decoder.isNotEmpty() && decoder[0].title ==
                "OpenAI makes it much harder for attackers to extract how its latest AI models think"
        )
        check(
            "decoder: first link exact, pubDate parsed (numeric zone)",
            decoder.isNotEmpty() &&
                decoder[0].url == "https://the-decoder.com/openai-makes-it-much-harder-for-attackers-to-extract-how-its-latest-ai-models-think/" &&
                decoder[0].publishedMs == 1795206710000L
        )

        // The per-item <source> origin label (a carried-over
        // scanner behaviour; the inline body is the leg's data).
        val carried = NovaFeeds.parseFeed(
            """
            <?xml version="1.0"?><rss version="2.0"><channel><title>X</title>
            <item><title>Carried story</title><link>https://example.com/carried</link><description>d</description><pubDate>Fri, 20 Nov 2026 10:00:00 GMT</pubDate><source url="https://origin.example/">Origin Publisher</source></item>
            </channel></rss>
            """.trimIndent(),
            src("decoder")
        )
        check(
            "origin: the <source> origin label is captured",
            carried.size == 1 && carried[0].sourceLabel == "Origin Publisher"
        )

        // ---------- 2b. RSS 1.0 / RDF (dialect leg; see header) ----------
        val rdfSource = NovaFeeds.Source("rdf-leg", "RDF dialect leg", NovaFeeds.Kind.FEED, "https://example.invalid/rdf")
        val dw = NovaFeeds.parseFeed(sample("dw.xml"), rdfSource)
        check("rdf: items found despite the channel-sibling RDF shape", dw.size == 3)
        check(
            "rdf: first title/link exact (namespaced tags resolved)",
            dw.isNotEmpty() && dw[0].title ==
                "Axes, cutlass and blunt objects: Nigeria's campaign trail of violence" &&
                dw[0].url.startsWith("https://www.dw.com/en/axes-cutlass-and-blunt-objects")
        )
        check(
            "rdf: dc:date parsed (ISO-8601)",
            dw.isNotEmpty() && dw[0].publishedMs == 1794999360000L
        )

        // ---------- 2c. Atom ----------
        val verge = NovaFeeds.parseFeed(sample("verge-ai.xml"), src("verge-ai"))
        check("verge ai: 3 entries parsed", verge.size == 3)
        check(
            "verge ai: first title exact",
            verge.isNotEmpty() && verge[0].title ==
                "Trump threatens \u2018tremendous tax\u2019 for moving AI data centers outside the US"
        )
        check(
            "verge ai: link comes from the rel=alternate href",
            verge.isNotEmpty() && verge[0].url ==
                "https://www.theverge.com/policy/1038892/trump-foreign-data-centers-tax"
        )
        check(
            "verge ai: published parsed with its -05:00 offset",
            verge.isNotEmpty() && verge[0].publishedMs == 1795200619000L
        )

        check("parse: garbage body yields no items", NovaFeeds.parseFeed("not xml at all", src("openai")).isEmpty())
        check("parse: empty body yields no items", NovaFeeds.parseFeed("", src("openai")).isEmpty())

        // ---------- 3. vc134 removal pins (were: the JSON parsers) ----------
        // This section pinned parseHnTop / parseHnItem /
        // parseMastodon / parseBluesky against recorded JSON
        // samples. vc134 removes those parsers entire with
        // their sources; the legs convert to removal pins
        // (the vc133 conversion pattern). The census proper —
        // symbols, kinds, ids, URLs — is Vc134FeedFixture.
        val feedsText = File(tree, "project/src/com/nova/agent/NovaFeeds.kt").readText()
        val deviceText74 = File(tree, "project/src/com/nova/agent/NovaFeedsDevice.kt").readText()
        check(
            "removal: the JSON parsers are absent from the shipped core",
            !feedsText.contains("parseHnTop") && !feedsText.contains("parseHnItem") &&
                !feedsText.contains("parseMastodon") && !feedsText.contains("parseBluesky") &&
                !feedsText.contains("parseLemmy") && !feedsText.contains("hnItemUrl")
        )
        check(
            "removal: the device glue fetches through the one parser only",
            !deviceText74.contains("Kind.HN") && !deviceText74.contains("Kind.MASTODON") &&
                !deviceText74.contains("Kind.BSKY") && !deviceText74.contains("Kind.LEMMY")
        )

        // ---------- 4. dedupe ----------
        check("dedupe: distinct stories never collapse", NovaFeeds.dedupe(openai).size == 3)
        if (openai.isNotEmpty()) {
            val viaCopy = openai[0].copy(
                sourceId = "decoder", sourceLabel = "The Decoder",
                title = openai[0].title + " - The Decoder",
                url = "https://the-decoder.com/carried-copy",
                publishedMs = openai[0].publishedMs + 3_600_000L
            )
            val merged = NovaFeeds.dedupe(listOf(openai[0], viaCopy))
            check(
                "dedupe: the same story via a second carrier collapses to the earliest copy",
                merged.size == 1 && merged[0].url == openai[0].url
            )
            check(
                "dedupe: attribution merges as 'via'",
                merged.size == 1 && merged[0].sourceLabel.contains("via")
            )
            val utmCopy = openai[0].copy(
                sourceId = "decoder", sourceLabel = "The Decoder",
                url = openai[0].url + "?utm_source=feed",
                publishedMs = openai[0].publishedMs + 1000L
            )
            check(
                "dedupe: tracking parameters do not defeat URL matching",
                NovaFeeds.dedupe(listOf(openai[0], utmCopy)).size == 1
            )
        }

        // ---------- rankFallback: order + caps ----------
        val base = 1795000000000L
        val many = (1..7).map { i ->
            NovaFeeds.Item("openai", "OpenAI", "Story $i", "https://example.com/$i", "", base + i * 1000L, "g$i")
        }
        val ranked = NovaFeeds.rankFallback(many)
        check("rankFallback: per-source cap is 5", ranked.size == 5)
        check(
            "rankFallback: newest first",
            ranked.isNotEmpty() && ranked[0].title == "Story 7" && ranked.last().title == "Story 3"
        )
        val undated = NovaFeeds.Item("decoder", "The Decoder", "Undated", "https://example.com/u", "", 0L, "gu")
        check(
            "rankFallback: an unknown date sorts last, never first",
            NovaFeeds.rankFallback(listOf(undated, many[0])).last().title == "Undated"
        )

        // ---------- 5. the curation contract ----------
        val pool = NovaFeeds.rankFallback(NovaFeeds.dedupe(openai + decoder))
        val prompt = NovaFeeds.curationPrompt(pool, base)
        check(
            "curation prompt: every pooled item is numbered with its title",
            pool.isNotEmpty() && pool.indices.all { i -> prompt.contains("[${i + 1}]") && prompt.contains(pool[i].title) }
        )
        check(
            "curation prompt: the strict-JSON reply shape is demanded",
            prompt.contains("{\"headline\"") && prompt.contains("\"picks\"")
        )
        val good = NovaFeeds.parseCuration(
            "{\"headline\": \"Models lead the day\", \"picks\": [" +
                "{\"n\": 1, \"summary\": \"The first pooled story, summarised.\"}, " +
                "{\"n\": 2, \"summary\": \"The second pooled story, summarised.\"}]}",
            pool, base
        )
        check(
            "curation: a well-formed reply resolves to real items",
            good != null && good.headline == "Models lead the day" &&
                good.picks.size == 2 && good.picks[0].itemIndex == 0 && good.picks[1].itemIndex == 1
        )
        check(
            "curation: the digest fingerprints the pooled set",
            good != null && good.itemsHash == NovaFeeds.itemsHash(pool)
        )
        val withUnknown = NovaFeeds.parseCuration(
            "{\"headline\": \"H\", \"picks\": [{\"n\": 999, \"summary\": \"Invented.\"}, {\"n\": 1, \"summary\": \"Real.\"}]}",
            pool, base
        )
        check(
            "curation: picks naming unknown numbers are dropped, real ones survive",
            withUnknown != null && withUnknown.picks.size == 1 && withUnknown.picks[0].summary == "Real."
        )
        check(
            "curation: ALL picks unknown → null (curation DOWN, nothing invented)",
            NovaFeeds.parseCuration("{\"headline\": \"H\", \"picks\": [{\"n\": 999, \"summary\": \"X.\"}]}", pool, base) == null
        )
        check(
            "curation: non-JSON → null",
            NovaFeeds.parseCuration("Here is your digest, hope you like it", pool, base) == null
        )
        check(
            "curation: missing headline → null",
            NovaFeeds.parseCuration("{\"picks\": [{\"n\": 1, \"summary\": \"X.\"}]}", pool, base) == null
        )
        check(
            "curation: empty picks → null",
            NovaFeeds.parseCuration("{\"headline\": \"H\", \"picks\": []}", pool, base) == null
        )
        val longSummary = "x".repeat(300)
        val capped = NovaFeeds.parseCuration(
            "{\"headline\": \"H\", \"picks\": [{\"n\": 1, \"summary\": \"$longSummary\"}]}", pool, base
        )
        check(
            "curation: summaries are capped at 140 chars",
            capped != null && capped.picks[0].summary.length == 140
        )
        val dup = NovaFeeds.parseCuration(
            "{\"headline\": \"H\", \"picks\": [{\"n\": 1, \"summary\": \"One.\"}, {\"n\": 1, \"summary\": \"Two.\"}]}",
            pool, base
        )
        check("curation: a duplicated pick collapses", dup != null && dup.picks.size == 1)

        // ---------- 6. serve / offline states ----------
        val cache = NovaFeeds.Cache(base, pool, good, "curated")
        check(
            "serve: no cache → EMPTY and a refresh is due",
            NovaFeeds.serve(null, base).state == NovaFeeds.ServeState.EMPTY &&
                NovaFeeds.serve(null, base).needsRefresh
        )
        check(
            "serve: 10 minutes old → FRESH, no refresh due",
            NovaFeeds.serve(cache, base + 10 * 60_000L).state == NovaFeeds.ServeState.FRESH &&
                !NovaFeeds.serve(cache, base + 10 * 60_000L).needsRefresh
        )
        check(
            "serve: exactly 30 minutes → FRESH (the boundary)",
            NovaFeeds.serve(cache, base + NovaFeeds.FRESH_MS).state == NovaFeeds.ServeState.FRESH
        )
        check(
            "serve: 30 minutes + 1 ms → STALE, cache still served",
            NovaFeeds.serve(cache, base + NovaFeeds.FRESH_MS + 1).state == NovaFeeds.ServeState.STALE &&
                NovaFeeds.serve(cache, base + NovaFeeds.FRESH_MS + 1).cache == cache
        )
        check(
            "serve: a cache with no items → EMPTY",
            NovaFeeds.serve(NovaFeeds.Cache(base, emptyList(), null, "down"), base).state ==
                NovaFeeds.ServeState.EMPTY
        )
        check(
            "states: the DOWN line names itself DOWN and carries no pooled headline",
            NovaFeeds.DOWN_LINE.contains("DOWN") && pool.none { NovaFeeds.DOWN_LINE.contains(it.title) }
        )
        check(
            "states: the unranked label says what it is",
            NovaFeeds.UNRANKED_LABEL.startsWith("Unranked")
        )

        // ---------- 7. cache round-trip ----------
        val roundTripped = NovaFeeds.cacheFromJson(NovaFeeds.cacheToJson(cache))
        check(
            "cache: round-trip preserves items, digest and state",
            roundTripped != null && roundTripped.items == cache.items &&
                roundTripped.digest == cache.digest && roundTripped.curationState == "curated" &&
                roundTripped.fetchedAtMs == base
        )
        check("cache: a null/garbage shape reads as no cache", NovaFeeds.cacheFromJson(null) == null)

        // ---------- 8. the no-fluff census ----------
        val banned = listOf(
            "feedKey", "feedHash", "FEED-01", "view-feed", "data-feed-post", "The Feed: A tab",
            "Lorem", "Sample headline", "Placeholder", "TODO story"
        )
        val feedsFiles = listOf("NovaFeeds.kt", "NovaFeedsDevice.kt", "NovaFeedsPage.kt")
        for (name in feedsFiles) {
            val text = File(tree, "project/src/com/nova/agent/$name").readText()
            for (tok in banned) {
                check("census: $name carries no banned token '$tok'", !text.contains(tok))
            }
        }
        val deviceText = File(tree, "project/src/com/nova/agent/NovaFeedsDevice.kt").readText()
        check(
            "census: the cache key is feedsCache",
            deviceText.contains("\"feedsCache\"") && NovaFeedsDevice.CACHE_KEY == "feedsCache"
        )

        println("----")
        println("Vc74FeedsFixture: $passed passed, $failed failed")
        if (failed > 0) {
            for (f in failures) println("FAILED: $f")
            exitProcess(1)
        }
    }
}
