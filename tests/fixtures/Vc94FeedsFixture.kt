package com.nova.agent

import java.io.File

/**
 * Vc94FeedsFixture — host proof for vc94 Order 15 (owner,
 * 2026-11-19 08:03 EST): the Feeds tab rebuilt in Muse's
 * Feed card form, "the exact way".
 *
 *  - the story's own image is extracted at parse time from
 *    the source's own media fields — RSS media:content,
 *    an image enclosure, an <img> in the description HTML —
 *    and an item whose source carries none gets ""
 *    (never a substitute). (vc134: the JSON-API image forms
 *    this fixture also pinned — a Mastodon attachment's
 *    preview, a Bluesky embed's fullsize, a Lemmy thumbnail —
 *    were removed with their parsers and sources when the
 *    tab became all AI news; that block below is now a
 *    removal pin, and the census is Vc134FeedFixture.)
 *  - the short age (ageShort) is Muse's form: "just now",
 *    "5 min", "1 hr", "3 hr", "2 d", "" when unknown;
 *  - the card summary is the curation brain's when it
 *    answered, otherwise the source's own description
 *    (summaryFor) — nothing else exists;
 *  - thumbs toggle (toggledVote): tap records, same tap
 *    again withdraws, the other direction switches; the
 *    curation feedback note (feedbackNote) is composed
 *    only from recorded votes/tallies and is "" when
 *    nothing is recorded, leaving the prompt unchanged;
 *  - Discuss seeds the real story (discussSeed);
 *  - the image survives the cache round-trip;
 *  - source pins: the page renders every section as cards
 *    (no NovaScreens.row anywhere on it), records votes
 *    through the device glue, opens Discuss through the
 *    seed, and the device glue folds the feedback note
 *    into the curation prompt.
 *
 * Usage: Vc94FeedsFixture <tempdir> <treeRoot>
 */
object Vc94FeedsFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun item(
        guid: String = "g-1",
        title: String = "A story",
        excerpt: String = "The source's own description.",
        publishedMs: Long = 0L,
        imageUrl: String = ""
    ): NovaFeeds.Item = NovaFeeds.Item(
        sourceId = "openai",
        sourceLabel = "OpenAI",
        title = title,
        url = "https://example.com/story",
        excerpt = excerpt,
        publishedMs = publishedMs,
        guid = guid,
        imageUrl = imageUrl
    )

    @JvmStatic
    fun main(args: Array<String>) {
        // ---------- image extraction: RSS forms ----------
        run {
            val bbc = NovaFeeds.sourceById("openai")!!
            val xml = """
                <?xml version="1.0"?><rss version="2.0" xmlns:media="http://search.yahoo.com/mrss/"><channel><title>X</title>
                <item><title>Story One</title><link>https://example.com/1</link><description>First story text</description><pubDate>Wed, 19 Nov 2026 10:00:00 GMT</pubDate><media:content url="https://example.com/img1.jpg" type="image/jpeg"/></item>
                <item><title>Story Two</title><link>https://example.com/2</link><description><![CDATA[<p>Second</p><img src="https://example.com/img2.png" />]]></description><pubDate>Wed, 19 Nov 2026 11:00:00 GMT</pubDate></item>
                <item><title>Story Three</title><link>https://example.com/3</link><description>Third</description><enclosure url="https://example.com/img3.jpg" type="image/jpeg" length="123"/></item>
                <item><title>Story Four</title><link>https://example.com/4</link><description>Fourth, no image anywhere</description></item>
                </channel></rss>
            """.trimIndent()
            val items = NovaFeeds.parseFeed(xml, bbc)
            check(
                "vc94 feeds: media:content, an <img> in the description and an image enclosure each give the story its own image",
                items.size == 4 &&
                    items[0].imageUrl == "https://example.com/img1.jpg" &&
                    items[1].imageUrl == "https://example.com/img2.png" &&
                    items[2].imageUrl == "https://example.com/img3.jpg"
            )
            check(
                "vc94 feeds: a story whose source carries no image gets none — never a substitute",
                items[3].imageUrl.isEmpty()
            )
        }

        // ---------- vc134 removal pins (were: the JSON sources' images) ----------
        // This block pinned the image forms of the three JSON
        // APIs (an attachment preview, an embed fullsize, a
        // thumbnail_url). vc134 removes those parsers entire
        // with their sources (the tab is all AI news); the legs
        // convert to removal pins — the vc133 conversion
        // pattern. The RSS image forms above are the only
        // extraction forms left, and they stand as pinned.
        if (args.size >= 2) {
            val core = File(args[1], "project/src/com/nova/agent/NovaFeeds.kt").readText()
            check(
                "vc94 feeds removal: the JSON-API parsers are absent from the shipped core",
                !core.contains("parseMastodon") && !core.contains("parseBluesky") &&
                    !core.contains("parseLemmy")
            )
        }

        // ---------- the short age ----------
        run {
            check(
                "vc94 feeds: ageShort is Muse's form — just now / 5 min / 1 hr / 3 hr / 2 d, and empty when unknown",
                NovaFeeds.ageShort(-1L) == "" &&
                    NovaFeeds.ageShort(30_000L) == "just now" &&
                    NovaFeeds.ageShort(5L * 60_000L) == "5 min" &&
                    NovaFeeds.ageShort(3_600_000L) == "1 hr" &&
                    NovaFeeds.ageShort(3L * 3_600_000L) == "3 hr" &&
                    NovaFeeds.ageShort(2L * 86_400_000L) == "2 d"
            )
        }

        // ---------- the summary rule ----------
        run {
            val it = item()
            check(
                "vc94 feeds: the card summary is the curation brain's when it answered, else the source's own description — nothing else exists",
                NovaFeeds.summaryFor(it, "The brain's one-liner.") == "The brain's one-liner." &&
                    NovaFeeds.summaryFor(it, null) == "The source's own description." &&
                    NovaFeeds.summaryFor(it, "") == "The source's own description." &&
                    NovaFeeds.summaryFor(item(excerpt = ""), null) == ""
            )
        }

        // ---------- thumbs: toggle + the curation note ----------
        run {
            var votes = NovaFeeds.toggledVote(emptyMap(), "g-1", 1)
            check(
                "vc94 feeds: a thumbs-up tap records +1 for the story's guid",
                votes == mapOf("g-1" to 1)
            )
            votes = NovaFeeds.toggledVote(votes, "g-1", 1)
            check(
                "vc94 feeds: the same tap again withdraws the vote",
                votes.isEmpty()
            )
            votes = NovaFeeds.toggledVote(NovaFeeds.toggledVote(emptyMap(), "g-1", 1), "g-1", -1)
            check(
                "vc94 feeds: the other direction switches the vote",
                votes == mapOf("g-1" to -1)
            )
            check(
                "vc94 feeds: with nothing recorded the feedback note is empty — the curation prompt is the old form byte for byte",
                NovaFeeds.feedbackNote(emptyMap(), emptyMap()) == "" &&
                    !NovaFeeds.curationPrompt(listOf(item()), 0L).contains("Owner feedback")
            )
            val note = NovaFeeds.feedbackNote(
                mapOf("g-1" to 1, "g-2" to 1, "g-3" to -1),
                mapOf("OpenAI" to 2, "The Decoder" to -1)
            )
            check(
                "vc94 feeds: the feedback note is composed only from the recorded votes and tallies",
                note.contains("2 stories marked thumbs-up, 1 marked thumbs-down") &&
                    note.contains("OpenAI (+2)") &&
                    note.contains("The Decoder (-1)")
            )
            check(
                "vc94 feeds: with feedback recorded, the note rides the curation prompt",
                NovaFeeds.curationPrompt(listOf(item()), 0L, note).contains("Owner feedback on earlier stories")
            )
        }

        // ---------- Discuss seed + cache round-trip ----------
        run {
            val seed = NovaFeeds.discussSeed(item(publishedMs = 1_700_000_000_000L), "The summary the card showed.")
            check(
                "vc94 feeds: the Discuss seed carries the real story — title, the card's summary, source, published time, URL",
                seed.contains("A story") &&
                    seed.contains("The summary the card showed.") &&
                    seed.contains("OpenAI") &&
                    seed.contains("published") &&
                    seed.contains("https://example.com/story")
            )
            val cache = NovaFeeds.Cache(
                1_700_000_000_000L,
                listOf(item(imageUrl = "https://example.com/pic.jpg"), item(guid = "g-2")),
                null,
                "down"
            )
            val back = NovaFeeds.cacheFromJson(NovaFeeds.cacheToJson(cache))
            check(
                "vc94 feeds: the story image survives the cache round-trip; an imageless story stays imageless",
                back != null && back.items.size == 2 &&
                    back.items[0].imageUrl == "https://example.com/pic.jpg" &&
                    back.items[1].imageUrl == ""
            )
        }

        // ---------- source pins (tree root given) ----------
        if (args.size >= 2) {
            val root = File(args[1])
            val page = File(root, "project/src/com/nova/agent/NovaFeedsPage.kt").readText()
            check(
                // vc134: the count is 2, not 3 — the Social pulse
                // section and its storyCard call were removed
                // with the social sources; Top stories and More
                // headlines are the sections that stand.
                "vc94 feeds wiring: EVERY section renders cards — no clipped one-line row remains on the page",
                !page.contains("NovaScreens.row(") &&
                    page.split("storyCard(act, inner").size - 1 == 2
            )
            check(
                "vc94 feeds wiring: cards carry the short age, the info line, the image, recorded thumbs and Discuss",
                page.contains("NovaFeeds.ageShort(") &&
                    page.contains("infoLine(item)") &&
                    page.contains("item.imageUrl") &&
                    page.contains("NovaFeedsDevice.recordVote(item, 1)") &&
                    page.contains("NovaFeedsDevice.recordVote(item, -1)") &&
                    page.contains("NovaFeeds.discussSeed(item, summary)")
            )
            val device = File(root, "project/src/com/nova/agent/NovaFeedsDevice.kt").readText()
            check(
                "vc94 feeds wiring: the device glue persists votes and folds the feedback note into curation",
                device.contains("fun recordVote(item: NovaFeeds.Item, dir: Int): Int") &&
                    device.contains("NovaFeeds.feedbackNote(loadVotes(), talliesByLabel)") &&
                    device.contains("VOTES_KEY")
            )
        }

        if (failures > 0) {
            println("VC94 FEEDS FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC94 FEEDS FIXTURE: ALL PASS")
    }
}
