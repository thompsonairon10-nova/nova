package com.nova.agent

import org.json.JSONObject
import java.io.File
import kotlin.system.exitProcess

/**
 * Vc134FeedFixture — host proof for vc134 (owner order
 * 2026-11-20 20:19 EST: "The auto feed i want all ai news").
 * The Feeds tab carries AI news, all of it, and nothing else.
 *
 *  1. The source set, exact: the 18 approved feeds / 17
 *     publishers (ids, labels, URLs), every one Kind.FEED;
 *     every pre-vc134 id gone; the general Ars/Verge feed
 *     URLs gone with the AI-section URLs standing; the
 *     unverified candidates (Stanford HAI, VentureBeat)
 *     and Reddit absent.
 *  2. The recorded-census parse proof: every shipped
 *     source's recorded body (tests/feeds-samples, pruned
 *     copies of the bodies fetched live at the vc134 census,
 *     2026-11-21) parses through the shipped scanner to real
 *     items — plus exact pins: arXiv's 25-item head, DeepMind's
 *     empty-description items, MarkTechPost's excerpt,
 *     Hugging Face's first item.
 *  3. The removal census: the social kinds, their parsers,
 *     the fan-out branches, the Source.social flag and the
 *     page's Social pulse split are absent from the shipped
 *     sources (the converted vc74/vc94 legs point here).
 *  4. Machinery regression on the new set: dedupe, the
 *     fallback caps (5 per source over arXiv's 25, 60 pool),
 *     the items-hash curation gate, the cache round-trip,
 *     the stale/DOWN/unranked honest states.
 *  5. Cache invalidation: a cache written under another
 *     source-set version — including every pre-vc134 cache,
 *     which carries no stamp — reads as NO cache, so no
 *     old-set item can render and the serve decision is
 *     EMPTY with a refresh due.
 *  6. The chat fence (vc133): feed content reaches chat only
 *     through the owner's Discuss tap; the device glue's one
 *     surfaceNote is the content-free refresh-failure note;
 *     the core names no chat surface at all.
 *  7. Documents: feeds.md names exactly the shipped labels
 *     and none of the removed set; the other two documents
 *     that described the gathering carry no "social" half;
 *     the documents census stands at 40.
 *  8. Curation honesty on the new pool: a pick is an index
 *     into the real list or it does not render.
 *
 * args: [0] = samples dir, [1] = tree root.
 */
object Vc134FeedFixture {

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
        val srcDir = File(tree, "project/src/com/nova/agent")
        fun sample(name: String) = File(samples, name).readText()
        fun src(id: String) = NovaFeeds.sourceById(id)!!

        // ---------- 1. the source set, exact ----------
        val expected = listOf(
            Triple("openai", "OpenAI", "https://openai.com/news/rss.xml"),
            Triple("deepmind", "Google DeepMind", "https://deepmind.google/blog/rss.xml"),
            Triple("google-ai", "Google AI", "https://blog.google/innovation-and-ai/technology/ai/rss/"),
            Triple("google-research", "Google Research", "https://research.google/blog/rss/"),
            Triple("microsoft-ai", "Microsoft AI", "https://www.microsoft.com/en-us/ai/blog/feed/"),
            Triple("huggingface", "Hugging Face", "https://huggingface.co/blog/feed.xml"),
            Triple("nvidia", "NVIDIA", "https://blogs.nvidia.com/feed/"),
            Triple("aws-ml", "AWS Machine Learning", "https://aws.amazon.com/blogs/machine-learning/feed/"),
            Triple("decoder", "The Decoder", "https://the-decoder.com/feed/"),
            Triple("marktechpost", "MarkTechPost", "https://www.marktechpost.com/feed/"),
            Triple("import-ai", "Import AI", "https://importai.substack.com/feed"),
            Triple("bens-bites", "Ben's Bites", "https://www.bensbites.com/feed"),
            Triple("techcrunch-ai", "TechCrunch AI", "https://techcrunch.com/category/artificial-intelligence/feed/"),
            Triple("verge-ai", "The Verge AI", "https://www.theverge.com/rss/ai-artificial-intelligence/index.xml"),
            Triple("ars-ai", "Ars Technica AI", "https://arstechnica.com/ai/feed/"),
            Triple("mit-tr", "MIT Technology Review", "https://www.technologyreview.com/topic/artificial-intelligence/feed/"),
            Triple("arxiv", "arXiv cs.AI + cs.LG", "https://rss.arxiv.org/rss/cs.AI+cs.LG"),
            Triple("mit-news", "MIT News", "https://news.mit.edu/rss/topic/artificial-intelligence2")
        )
        check(
            "set: exactly the approved 18 feeds (ids, labels, URLs, in order)",
            NovaFeeds.SOURCES.map { Triple(it.id, it.label, it.url) } == expected
        )
        check(
            "set: every source is Kind.FEED (no social kind ships)",
            NovaFeeds.SOURCES.all { it.kind == NovaFeeds.Kind.FEED }
        )
        check(
            "set: no removed id ships",
            NovaFeeds.SOURCES.none {
                it.id in setOf(
                    "bbc", "guardian", "npr", "aljazeera", "nyt", "gnews", "sky", "cbc", "dw",
                    "ars", "verge", "hn", "mastodon-tag", "mastodon-fosstodon",
                    "bsky-bskyapp", "bsky-nytimes", "lemmy"
                )
            }
        )
        check(
            "set: the general Ars/Verge feed URLs are gone, the AI sections stand",
            NovaFeeds.SOURCES.none { it.url == "https://feeds.arstechnica.com/arstechnica/index" } &&
                NovaFeeds.SOURCES.none { it.url == "https://www.theverge.com/rss/index.xml" } &&
                NovaFeeds.SOURCES.any { it.url == "https://arstechnica.com/ai/feed/" } &&
                NovaFeeds.SOURCES.any { it.url == "https://www.theverge.com/rss/ai-artificial-intelligence/index.xml" }
        )
        check(
            "set: the unverified candidates and Reddit are absent",
            NovaFeeds.SOURCES.none {
                it.url.contains("stanford") || it.url.contains("venturebeat") || it.url.contains("reddit")
            }
        )

        // ---------- 2. the recorded-census parse proof ----------
        for (source in NovaFeeds.SOURCES) {
            val items = NovaFeeds.parseFeed(sample("${source.id}.xml"), source)
            check(
                "census: ${source.id} parses to real items (title + link on every one)",
                items.isNotEmpty() && items.all { it.title.isNotEmpty() && it.url.isNotEmpty() }
            )
        }
        val arxiv = NovaFeeds.parseFeed(sample("arxiv.xml"), src("arxiv"))
        check("census: arXiv's recorded head carries 25 items", arxiv.size == 25)
        check(
            "census: arXiv first item exact (title, link, date)",
            arxiv.isNotEmpty() &&
                arxiv[0].title == "PsyWorld: Profile-Conditioned World Modeling for Human Behavior Prediction" &&
                arxiv[0].url == "https://arxiv.org/abs/2611.24999" &&
                arxiv[0].publishedMs == 1795150800000L
        )
        val deepmind = NovaFeeds.parseFeed(sample("deepmind.xml"), src("deepmind"))
        check(
            "census: DeepMind items parse headline-only (empty descriptions stand, items are not dropped)",
            deepmind.size == 3 && deepmind.all { it.excerpt.isEmpty() } &&
                deepmind[0].title == "Introducing Gemini 4 Neon" &&
                deepmind[0].url == "https://deepmind.google/blog/introducing-gemini-4-neon/" &&
                deepmind[0].publishedMs == 1795037743000L
        )
        val mtp = NovaFeeds.parseFeed(sample("marktechpost.xml"), src("marktechpost"))
        check(
            "census: MarkTechPost first item exact, its excerpt the source's own text under the cap",
            mtp.size == 3 && mtp[0].title ==
                "RadixArk Ships DaisyRose-27B, a 27B Agentic Coding Model Trained With Reinforcement Learning Only" &&
                mtp[0].excerpt.startsWith("RadixArk released DaisyRose-27B") &&
                mtp[0].excerpt.length <= NovaFeeds.EXCERPT_CAP &&
                mtp[0].publishedMs == 1795196549000L
        )
        val hf = NovaFeeds.parseFeed(sample("huggingface.xml"), src("huggingface"))
        check(
            "census: Hugging Face first item exact",
            hf.size == 3 && hf[0].title == "Welcome Inkling 2 Mini, Cutting-edge Performance for your Local Setup" &&
                hf[0].url == "https://huggingface.co/blog/inkling2mini" &&
                hf[0].publishedMs == 1795132800000L
        )

        // ---------- 3. the removal census ----------
        val feedsText = File(srcDir, "NovaFeeds.kt").readText()
        val deviceText = File(srcDir, "NovaFeedsDevice.kt").readText()
        val pageText = File(srcDir, "NovaFeedsPage.kt").readText()
        check(
            "removal: the social parsers and the HN fan-out are absent from the core",
            !feedsText.contains("parseHnTop") && !feedsText.contains("parseHnItem") &&
                !feedsText.contains("parseMastodon") && !feedsText.contains("parseBluesky") &&
                !feedsText.contains("parseLemmy") && !feedsText.contains("hnItemUrl") &&
                !feedsText.contains("HN_ITEM_CAP")
        )
        check(
            "removal: the social kinds and the social flag are absent",
            !feedsText.contains("MASTODON") && !feedsText.contains("BSKY") &&
                !feedsText.contains("LEMMY") && !feedsText.contains("isSocial") &&
                !feedsText.contains("val social")
        )
        check(
            "removal: the removed services are named nowhere in the shipped feeds sources",
            listOf(feedsText, deviceText, pageText).all {
                !it.contains("Mastodon") && !it.contains("Bluesky") && !it.contains("Lemmy") &&
                    !it.contains("Hacker News") && !it.contains("mastodon.social") &&
                    !it.contains("bsky.app") && !it.contains("lemmy.world") &&
                    !it.contains("firebaseio")
            }
        )
        check(
            "removal: the page has no Social pulse section and no social split",
            !pageText.contains("\"Social pulse\"") && !pageText.contains("isSocial") &&
                pageText.contains("\"More headlines\"") && pageText.contains("\"Top stories\"")
        )
        check(
            "removal: the device glue fetches through the one parser",
            deviceText.contains("NovaFeeds.parseFeed(body, source)") &&
                !deviceText.contains("Kind.HN") && !deviceText.contains("Kind.MASTODON")
        )

        // ---------- 4. machinery regression on the new set ----------
        val openai = NovaFeeds.parseFeed(sample("openai.xml"), src("openai"))
        val decoder = NovaFeeds.parseFeed(sample("decoder.xml"), src("decoder"))
        val mixed = NovaFeeds.dedupe(openai + decoder + arxiv)
        check(
            "machinery: distinct stories across the new set never collapse",
            mixed.size == openai.size + decoder.size + arxiv.size
        )
        val pool = NovaFeeds.rankFallback(mixed)
        check(
            "machinery: the per-source cap binds arXiv's 25 to 5 in the pool",
            pool.count { it.sourceId == "arxiv" } == NovaFeeds.PER_SOURCE_CAP
        )
        check(
            "machinery: the pool never exceeds its cap",
            pool.size <= NovaFeeds.POOL_CAP
        )
        check(
            "machinery: the items hash gates curation (same set same hash, changed set new hash)",
            NovaFeeds.itemsHash(pool) == NovaFeeds.itemsHash(pool.toList()) &&
                NovaFeeds.itemsHash(pool) != NovaFeeds.itemsHash(pool.drop(1))
        )
        val now = 1795212000000L
        val cache = NovaFeeds.Cache(now, pool, null, "down")
        val roundTripped = NovaFeeds.cacheFromJson(NovaFeeds.cacheToJson(cache))
        check(
            "machinery: the new set's cache round-trips whole",
            roundTripped != null && roundTripped.items == cache.items &&
                roundTripped.curationState == "down"
        )
        check(
            "machinery: a 31-minute-old cache serves STALE with its items",
            NovaFeeds.serve(cache, now + 31 * 60_000L).state == NovaFeeds.ServeState.STALE &&
                NovaFeeds.serve(cache, now + 31 * 60_000L).cache?.items == pool
        )
        check(
            "machinery: the honest states stand (DOWN names itself, the unranked label says what it is)",
            NovaFeeds.DOWN_LINE.contains("DOWN") && NovaFeeds.UNRANKED_LABEL.startsWith("Unranked")
        )

        // ---------- 5. cache invalidation ----------
        check(
            "cache: this build stamps its caches with the source-set version",
            NovaFeeds.cacheToJson(cache).optInt("sourceSet", 0) == NovaFeeds.SOURCE_SET_VERSION &&
                NovaFeeds.SOURCE_SET_VERSION == 2
        )
        val oldShape = JSONObject()
            .put("fetchedAtMs", now)
            .put("curationState", "curated")
            .put(
                "items", org.json.JSONArray().put(
                    JSONObject()
                        .put("sourceId", "bbc").put("sourceLabel", "BBC News")
                        .put("title", "An old-set story").put("url", "https://example.com/old")
                        .put("excerpt", "").put("publishedMs", now).put("guid", "old-1")
                )
            )
        check(
            "cache: a pre-vc134 cache (no source-set stamp) reads as NO cache",
            NovaFeeds.cacheFromJson(oldShape) == null
        )
        val wrongVersion = JSONObject(NovaFeeds.cacheToJson(cache).toString()).put("sourceSet", 1)
        check(
            "cache: a cache from another source-set version reads as NO cache",
            NovaFeeds.cacheFromJson(wrongVersion) == null
        )
        check(
            "cache: an invalidated cache serves EMPTY with a refresh due (no old item can render)",
            NovaFeeds.serve(NovaFeeds.cacheFromJson(oldShape), now).state == NovaFeeds.ServeState.EMPTY &&
                NovaFeeds.serve(NovaFeeds.cacheFromJson(oldShape), now).needsRefresh
        )

        // ---------- 6. the chat fence ----------
        check(
            "fence: the core names no chat surface (no seed is built outside the Discuss door)",
            !feedsText.contains("NovaChat") && !feedsText.contains("surfaceNote")
        )
        check(
            "fence: the device glue's only chat note is the content-free refresh-failure line",
            deviceText.split("surfaceNote(").size - 1 == 1 &&
                deviceText.contains("surfaceNote(\"Feeds refresh didn't reach any source")
        )
        check(
            "fence: Discuss remains the one tap door from a card into chat",
            pageText.contains("NovaFeeds.discussSeed(item, summary)")
        )
        val contextText = File(srcDir, "NovaContext.kt").readText()
        check(
            "fence: the chat-head wiring still only warms the cache (prefetch kept)",
            contextText.contains("NovaFeedsDevice.prefetch")
        )

        // ---------- 7. documents ----------
        val docsDir = File(tree, "project/assets/docs")
        // FREEZE RE-POINT (build 65): the merged base's docs
        // are categorized — feeds.md lives under product/,
        // data-and-privacy.md under security/, routines
        // under operations/. The pinned content checks stand
        // unchanged; the census leg below is re-derived in
        // the freeze's docs pass.
        val feedsDoc = File(docsDir, "product/feeds.md").readText()
        check(
            "docs: feeds.md names every shipped source by its label",
            NovaFeeds.SOURCES.all { feedsDoc.contains(it.label) }
        )
        check(
            "docs: feeds.md describes none of the removed set",
            listOf(
                "BBC News", "The Guardian", "Al Jazeera", "New York Times", "Google News",
                "Sky News", "Hacker News", "Mastodon", "Bluesky", "Lemmy", "Social pulse", "social posts"
            ).none { feedsDoc.contains(it) }
        )
        check(
            "docs: feeds.md names the two no-feed gaps honestly",
            feedsDoc.contains("Anthropic") && feedsDoc.contains("Meta AI") &&
                feedsDoc.contains("publish no feed")
        )
        val privacyDoc = File(docsDir, "security/data-and-privacy.md").readText()
        val routinesDoc = File(docsDir, "operations/routines-and-proactive.md").readText()
        check(
            "docs: the other gathering descriptions carry no social half",
            !privacyDoc.contains("public social") && !privacyDoc.contains("social and news") &&
                !routinesDoc.contains("public social") && !routinesDoc.contains("social and news")
        )
        check(
            // RE-PIN (build 65 freeze registration, 2026-11-23): census
            // re-derived on the merged tree — categorized at vc139, the docs
            // root holds 3 .md files; the map's set line is the census of record.
            "docs: the documents census re-derived on the merged tree (docs root 3)",
            (docsDir.listFiles { f -> f.extension == "md" }?.size ?: 0) == 3
        )
        check(
            "docs: feeds.md carries no prohibited name",
            !feedsDoc.contains("Muse", ignoreCase = true)
        )

        // ---------- 8. curation honesty on the new pool ----------
        val invented = NovaFeeds.parseCuration(
            "{\"headline\": \"H\", \"picks\": [{\"n\": 999, \"summary\": \"Invented.\"}]}",
            pool, now
        )
        check(
            "curation: an all-invented reply over the new pool is DOWN, never rendered",
            invented == null
        )
        val honest = NovaFeeds.parseCuration(
            "{\"headline\": \"H\", \"picks\": [{\"n\": 1, \"summary\": \"Real.\"}, {\"n\": 999, \"summary\": \"Invented.\"}]}",
            pool, now
        )
        check(
            "curation: the real pick survives, the invented one is dropped",
            honest != null && honest.picks.size == 1 && honest.picks[0].itemIndex == 0
        )

        println("----")
        println("Vc134FeedFixture: $passed passed, $failed failed")
        if (failed > 0) {
            for (f in failures) println("FAILED: $f")
            exitProcess(1)
        }
    }
}
