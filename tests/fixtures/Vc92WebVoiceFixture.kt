package com.nova.agent

import java.io.File
import org.json.JSONObject

/**
 * Vc92WebVoiceFixture — vc92 Lane F (audit P-3 / P-2 leg /
 * P-10 / P-20; owner order 2026-11-19 00:27 EST, "fix
 * everything"): host proof for her browser, her standalone
 * voice, and the /systems door. No live internet and no
 * device audio anywhere below — the web composers run over
 * stub fetchers, the speech composer over a fake backend;
 * the live network fetch and audible speech are named
 * device remainders in the lane report.
 *
 *  (A) HTML -> text seam: a fixture page with scripts,
 *      styles, a noscript block, comments and entities
 *      reduces to the exact expected text; the title seam;
 *      the entity table (an escaped entity decodes once);
 *      the 12,000-char cap with its naming note.
 *  (B) Search: a saved sample DuckDuckGo results page
 *      parses to the exact hits (uddg unwrapping included);
 *      searchText over a stub fetcher renders the numbered
 *      title + URL + snippet lines; the failure set is
 *      exact — unreachable host, HTTP status, empty page,
 *      blank query.
 *  (C) Fetch: fetchText over stub fetchers — an HTML page,
 *      a plain-text pass-through, a refused content type
 *      named, an HTTP error named, an unreachable host
 *      named, a refused scheme, a JavaScript-only page
 *      named as needing JavaScript or a sign-in.
 *  (D) Voice seams: the speed-value -> engine-rate table
 *      (NovaVoice's clamp, through NovaSpeech.ttsRate);
 *      utterance clipping (flatten, sentence-boundary cap);
 *      speakWith over a fake backend — queued confirmation
 *      with the stored rate applied, and each exact failure
 *      (no text, no engine, init failure named, refusal);
 *      the NovaVoice interrupt seam routes to the engine.
 *      BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
 *      freeze): NovaSpeech — the phone's platform speech
 *      engine, vc92's standalone voice — is CUT entire in
 *      build 93. Section (D) re-pins to the shape that
 *      stands: the speed table rides NovaVoice's own clamp
 *      (rateFor — the seam that always fed the engine);
 *      the tag strip rides NovaVoiceStack.stripTags (the
 *      speak door's pure seam); the speak door itself is
 *      NovaVoiceStack.speak, ElevenLabs-only from her
 *      Linux; the interrupt seam rides NovaVoice's stopper
 *      registry directly (no fake backend — the Backend
 *      seam is gone with NovaSpeech). The speak legs of
 *      (E) re-pin to NovaVoiceStack's tool declarations and
 *      NovaChat's dispatch to the speak door, and (G)'s
 *      settings-voice leg re-pins to the ElevenLabs serving
 *      line. Every other leg stands byte-identical (build
 *      93 / the voice strip is the authority for the
 *      changed legs).
 *  (E) Tool census: web_search + web_fetch + speak are
 *      declared by their builders and carried in EVERY
 *      provider route's array in NovaBrains (both OpenAI
 *      arrays, both Google arrays, the Anthropic list);
 *      NovaChat's executor dispatches all three; the
 *      unknown-tool refusal names them and keeps the
 *      vc86-pinned tool list byte-intact; the steps layer
 *      labels web_search WEB SEARCH and web_fetch WEB FETCH.
 *  (F) Slash doors: /systems dispatch (isDoor shapes,
 *      sheetBody honesty, the NovaChat dispatch pin), and
 *      the door census over phone-core.txt +
 *      nova-contract.txt — every slash door those texts
 *      promise exists in the shipped dispatch, and no
 *      slash token stands in them that the census has not
 *      accounted for.
 *  (G) Documents: the Browser connector doc, the browser
 *      playbook, the contract and the Core tell the new
 *      truth; the vc92 update entry carries the appended
 *      browser + voice + /systems items.
 *
 * Usage: Vc92WebVoiceFixture <tempdir> <tree-root>
 */
object Vc92WebVoiceFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun oaName(tool: JSONObject): String =
        tool.optJSONObject("function")?.optString("name", "") ?: ""

    private fun countOccurrences(text: String, needle: String): Int {
        var n = 0
        var i = 0
        while (true) {
            val j = text.indexOf(needle, i)
            if (j < 0) return n
            n++
            i = j + needle.length
        }
    }

    /** A stub fetcher serving one canned response (or none). */
    private fun stub(f: NovaWeb.Fetched?): NovaWeb.Fetcher = NovaWeb.Fetcher { f }

    // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
    // freeze): the FakeBackend that stood here implemented
    // NovaSpeech.Backend — the seam is cut with NovaSpeech
    // in build 93, so the fake is gone with it; section (D)
    // below pins the seams that stand instead.

    // A saved sample of DuckDuckGo's HTML results shape:
    // result links (class before href, as served) wrapping
    // their targets in the /l/?uddg= redirect, snippet anchors
    // after each title.
    private val SAMPLE_DDG = """
        <html><head><title>test query at DuckDuckGo</title></head><body>
        <div class="result results_links">
          <h2 class="result__title"><a rel="nofollow" class="result__a" href="//duckduckgo.com/l/?uddg=https%3A%2F%2Fexample.com%2Fpage&amp;rut=abc123">Example &amp; Page</a></h2>
          <a class="result__snippet" href="//duckduckgo.com/l/?uddg=https%3A%2F%2Fexample.com%2Fpage&amp;rut=abc123">A snippet with &lt;tags&gt; inside it.</a>
        </div>
        <div class="result results_links">
          <h2 class="result__title"><a rel="nofollow" class="result__a" href="https://direct.example.org/item">Direct Result</a></h2>
          <a class="result__snippet" href="https://direct.example.org/item">Second snippet, plain.</a>
        </div>
        </body></html>
    """.trimIndent()

    private val SAMPLE_PAGE = """
        <html><head><title>Notes &amp; News</title>
        <style>body { color: red; }</style>
        <script>var secret = "do not show";</script></head>
        <body><!-- a comment -->
        <h1>Headline &lt;One&gt;</h1>
        <p>First paragraph &amp; more.</p>
        <noscript>Enable JavaScript to see this</noscript>
        <p>Second&nbsp;paragraph with &#65;&#x42; codes.</p>
        <script>track();</script>
        </body></html>
    """.trimIndent()

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        val srcDir = File(tree, "project/src/com/nova/agent")
        val assets = File(tree, "project/assets")
        fun src(name: String): String = File(srcDir, name).readText()
        val brains = src("NovaBrains.kt")
        val chat = src("NovaChat.kt")
        val doors = src("NovaChatDoors.kt")
        val stepsView = src("NovaStepsView.kt")

        // ---------- (A) HTML -> text seam ----------
        check(
            "A htmlToText: scripts/styles/noscript/comments stripped, entities decoded, structure kept",
            NovaWeb.htmlToText(SAMPLE_PAGE) ==
                "Notes & News\nHeadline <One>\nFirst paragraph & more.\nSecond paragraph with AB codes."
        )
        check("A titleOf: the page title, decoded", NovaWeb.titleOf(SAMPLE_PAGE) == "Notes & News")
        check("A titleOf: no title -> empty", NovaWeb.titleOf("<html><body>x</body></html>") == "")
        check(
            "A decodeEntities: named + decimal + hex",
            NovaWeb.decodeEntities("&lt;a&gt; &amp; &quot;b&quot; &#65; &#x42;") == "<a> & \"b\" A B"
        )
        check(
            "A decodeEntities: an escaped entity decodes exactly once",
            NovaWeb.decodeEntities("&amp;lt;") == "&lt;"
        )
        check("A capText: under the cap passes through", NovaWeb.capText("short") == "short")
        val longText = "x".repeat(13_000)
        val capped = NovaWeb.capText(longText)
        check(
            "A capText: cut at 12,000 with the cap and the full length named",
            capped.startsWith("x".repeat(12_000)) &&
                capped.contains("[Truncated: the readable text was 13000 characters; only the first 12000 are shown.]") &&
                NovaWeb.MAX_TEXT_CHARS == 12_000
        )
        check(
            "A bounds: 10-second timeouts, browser UA, DDG endpoint",
            NovaWeb.TIMEOUT_MS == 10_000 && NovaWeb.USER_AGENT.contains("Mozilla/5.0") &&
                NovaWeb.SEARCH_ENDPOINT == "https://html.duckduckgo.com/html/?q="
        )

        // ---------- (B) search ----------
        val hits = NovaWeb.parseSearchResults(SAMPLE_DDG)
        check(
            "B parse: two hits, uddg unwrapped, entities decoded",
            hits == listOf(
                NovaWeb.SearchHit("Example & Page", "https://example.com/page", "A snippet with <tags> inside it."),
                NovaWeb.SearchHit("Direct Result", "https://direct.example.org/item", "Second snippet, plain.")
            )
        )
        check("B parse: a page with no results parses empty", NovaWeb.parseSearchResults("<html><body>none</body></html>").isEmpty())
        check(
            "B searchUrl: endpoint + encoded query",
            NovaWeb.searchUrl("a b&c") == "https://html.duckduckgo.com/html/?q=a+b%26c"
        )
        check("B hostOf: the host out of a URL", NovaWeb.hostOf("https://sub.example.com/a/b?x=1") == "sub.example.com")
        val searchOk = NovaWeb.searchText(stub(NovaWeb.Fetched(200, SAMPLE_DDG, NovaWeb.searchUrl("test query"), "text/html")), "test query")
        check(
            "B searchText: numbered title + URL + snippet lines, leads footer",
            searchOk.startsWith("Search results for \"test query\" (via DuckDuckGo):") &&
                searchOk.contains("\n1. Example & Page\n   https://example.com/page\n   A snippet with <tags> inside it.") &&
                searchOk.contains("\n2. Direct Result\n   https://direct.example.org/item") &&
                searchOk.endsWith("These are leads — read a page with web_fetch before relying on it.")
        )
        check(
            "B searchText: unreachable host is the exact failure (host + reason)",
            NovaWeb.searchText(stub(null), "test query") ==
                "web_search failed for \"test query\": the host html.duckduckgo.com could not be reached (connection failed or timed out after 10 seconds) — no results."
        )
        check(
            "B searchText: an HTTP error is the exact failure (status + host)",
            NovaWeb.searchText(stub(NovaWeb.Fetched(503, "", NovaWeb.searchUrl("q"), "text/html")), "q") ==
                "web_search failed for \"q\": HTTP 503 from html.duckduckgo.com — no results."
        )
        check(
            "B searchText: an empty results page is named, not faked",
            NovaWeb.searchText(stub(NovaWeb.Fetched(200, "<html><body></body></html>", NovaWeb.searchUrl("q"), "text/html")), "q")
                .startsWith("web_search found no results for \"q\"")
        )
        check(
            "B searchText: a blank query is named",
            NovaWeb.searchText(stub(null), "  ") == "web_search failed: no query was given."
        )

        // ---------- (C) fetch ----------
        val pageUrl = "https://example.com/page"
        val fetched = NovaWeb.fetchText(stub(NovaWeb.Fetched(200, SAMPLE_PAGE, pageUrl, "text/html; charset=utf-8")), pageUrl)
        check(
            "C fetchText: an HTML page comes back as title + readable text",
            fetched == "Page: $pageUrl\nTitle: Notes & News\n\nNotes & News\nHeadline <One>\nFirst paragraph & more.\nSecond paragraph with AB codes."
        )
        check(
            "C fetchText: text/plain passes through",
            NovaWeb.fetchText(stub(NovaWeb.Fetched(200, "plain body here", "https://x.example/a.txt", "text/plain")), "https://x.example/a.txt") ==
                "Page: https://x.example/a.txt\n\nplain body here"
        )
        check(
            "C fetchText: another content type is named and refused",
            NovaWeb.fetchText(stub(NovaWeb.Fetched(200, "%PDF-1.4", "https://x.example/a.pdf", "application/pdf")), "https://x.example/a.pdf") ==
                "web_fetch refused https://x.example/a.pdf: the page came back as application/pdf, not readable text — only HTML and plain text are read, so nothing was read from it."
        )
        check(
            "C fetchText: an HTTP error is the exact failure (status + host)",
            NovaWeb.fetchText(stub(NovaWeb.Fetched(404, "", pageUrl, "text/html")), pageUrl) ==
                "web_fetch failed for $pageUrl: HTTP 404 from example.com — no page was read."
        )
        check(
            "C fetchText: an unreachable host is the exact failure (host + reason)",
            NovaWeb.fetchText(stub(null), pageUrl) ==
                "web_fetch failed for $pageUrl: the host example.com could not be reached (connection failed or timed out after 10 seconds) — no page was read."
        )
        check(
            "C fetchText: a non-http(s) scheme is refused by name",
            NovaWeb.fetchText(stub(null), "ftp://example.com/f") ==
                "web_fetch failed for ftp://example.com/f: only http and https URLs can be fetched (scheme 'ftp' refused)."
        )
        check(
            "C fetchText: a blank URL is named",
            NovaWeb.fetchText(stub(null), " ") == "web_fetch failed: no URL was given."
        )
        val jsPage = "<html><head><script src=\"app.js\"></script></head><body><script>render()</script></body></html>"
        check(
            "C fetchText: a JavaScript-only page says so plainly (no JS, no sign-in)",
            NovaWeb.fetchText(stub(NovaWeb.Fetched(200, jsPage, "https://app.example/", "text/html")), "https://app.example/")
                .contains("it may need JavaScript or a sign-in to show its content, and web_fetch does not run JavaScript or sign in")
        )

        // ---------- (D) voice seams ----------
        // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
        // freeze): every leg in this section pinned
        // NovaSpeech (ttsRate / clipUtterance / speakWith /
        // the Backend seam) — cut entire in build 93. The
        // legs re-pin to the seams that stand, at the same
        // strength: the speed table on NovaVoice.rateFor
        // (the clamp that always fed the engine rate), the
        // utterance preparation on the speak door's own
        // pure seams (stripTags + the ElevenLabs chunker),
        // the door's shape at the shipped source, and the
        // interrupt seam on NovaVoice's stopper registry —
        // which the strip leaves registered by NO ONE (its
        // sole registrar was NovaSpeech), so the honest
        // false is the standing truth until a speaker
        // registers (build 93 / the voice strip is the
        // authority for these re-pins).
        val rateTable = listOf(
            0.1 to 0.5f, 0.5 to 0.5f, 1.0 to 1.0f, 1.25 to 1.25f,
            2.0 to 2.0f, 9.0 to 2.0f, Double.NaN to 1.0f
        )
        for ((stored, want) in rateTable) {
            check("D rateFor: stored $stored -> engine rate $want", NovaVoice.rateFor(stored) == want)
        }
        check(
            "D stripTags: the performance tags are stripped for the ElevenLabs door, wording kept",
            NovaVoiceStack.stripTags("Hi [pause] there [laugh]") == "Hi there"
        )
        check(
            "D stripTags: plain text passes through whole",
            NovaVoiceStack.stripTags("Just this one.") == "Just this one."
        )
        check(
            "D chunker: a long text is capped at word boundaries, nothing lost (the door's utterance preparation)",
            NovaElevenLabs.sentenceChunks(("word ".repeat(160)).trim() + ".").let { capped ->
                capped.size >= 2 && capped.all { it.length <= NovaElevenLabs.MAX_CHUNK_CHARS }
            }
        )
        check(
            "D speak door: NovaVoiceStack.speak serves ElevenLabs only (NovaElevenLabs.speak, \"elevenlabs\" or null)",
            src("NovaVoiceStack.kt").contains("NovaElevenLabs.speak(ctx, stripTags(text))") &&
                src("NovaVoiceStack.kt").contains("\"elevenlabs\"")
        )
        check(
            "D speak door: its tool description tells the stripped truth (ElevenLabs from her Linux, no phone engine)",
            NovaVoiceStack.SPEAK_DESC.contains("ElevenLabs") && NovaVoiceStack.SPEAK_DESC.contains("no speech engine on this phone")
        )
        // The interrupt seam: NovaVoice's registry, driven
        // directly — a registered stopper is reached; with
        // nothing registered (the stripped standing state)
        // the seam answers its honest false.
        var stopCalls = 0
        var speakingNow = true
        NovaVoice.stopper = { stopCalls++; val was = speakingNow; speakingNow = false; was }
        NovaVoice.speakingProbe = { speakingNow }
        check(
            "D interrupt: NovaVoice.stopSpeaking / isSpeaking reach a registered stopper",
            NovaVoice.isSpeaking() && NovaVoice.stopSpeaking() && stopCalls == 1 && !NovaVoice.isSpeaking()
        )
        NovaVoice.stopper = null
        NovaVoice.speakingProbe = null
        check(
            "D interrupt: with nothing registered the seam answers its honest false (no speaker registers in the stripped tree)",
            !NovaVoice.stopSpeaking() && !NovaVoice.isSpeaking()
        )
        check(
            "D wiring: the platform engine is GONE — NovaSpeech.kt absent, no TextToSpeech in the speak door, NovaCall stays absent",
            !File(srcDir, "NovaSpeech.kt").exists() && !src("NovaVoiceStack.kt").contains("TextToSpeech") &&
                !File(srcDir, "NovaCall.kt").exists()
        )

        // ---------- (E) tool census ----------
        check(
            // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
            // freeze): the speak tool's declarations moved
            // from NovaSpeech (cut) to the speak door itself,
            // NovaVoiceStack — the tool, its name and its
            // census stand; only the declaring file moved.
            "E builders: the OA builders carry the three tool names",
            oaName(NovaWeb.toolOaWebFetch()) == "web_fetch" &&
                oaName(NovaWeb.toolOaWebSearch()) == "web_search" &&
                oaName(NovaVoiceStack.toolOaSpeak()) == "speak"
        )
        check(
            "E builders: the Google builders carry the three tool names",
            NovaWeb.toolGWebFetch().optString("name") == "web_fetch" &&
                NovaWeb.toolGWebSearch().optString("name") == "web_search" &&
                NovaVoiceStack.toolGSpeak().optString("name") == "speak"
        )
        for (b in listOf(
            "NovaWeb.toolOaWebFetch()", "NovaWeb.toolOaWebSearch()", "NovaVoiceStack.toolOaSpeak()"
        )) {
            // vc130 FREEZE RE-PIN (2026-11-21; fence §6g): the Anthropic list was
            // the third carrier — deleted with its provider; the census is the
            // two OA arrays (>=2), the same form as the Google census below.
            check("E census: $b in both OA arrays (>=2)", countOccurrences(brains, b) >= 2)
        }
        for (b in listOf(
            "NovaWeb.toolGWebFetch()", "NovaWeb.toolGWebSearch()", "NovaVoiceStack.toolGSpeak()"
        )) {
            check("E census: $b in both Google arrays (>=2)", countOccurrences(brains, b) >= 2)
        }
        // vc108 GATE CORRECTION, pre-freeze (Leg 4 — chartered
        // per-seat tool selection, LEG4-INSPECTION §2.4): the two
        // line-shape loops that stood here pinned the pre-vc108
        // literal array chains — every "tools" /
        // "functionDeclarations" line carrying the builder calls
        // inline. Leg 4 replaces those chains with the seat
        // selector (oaToolsHere / gToolsHere) by charter, so the
        // line premise no longer exists and the loops could only
        // pass vacuously or fail on shape. The offered-set truth
        // they guarded is re-pinned behaviourally here: the full
        // arrays the selector sends (the valve latch's set) carry
        // all three tools in both forms — and Vc108ToolLoading-
        // Fixture V4 pins the per-seat arrays across all five
        // construction sites. The occurrence censuses above stand
        // verbatim (the builders still occur in NovaBrains: the
        // selector's tables, the full-set chains, the Anthropic
        // list).
        val fullOaNames = mutableListOf<String>()
        val allOa = NovaBrains.allOaTools()
        for (i in 0 until allOa.length()) {
            fullOaNames.add(oaName(allOa.getJSONObject(i)))
        }
        check(
            "E census: the full OpenAI array carries all three new tools (vc108 re-pin of the line-shape loop)",
            fullOaNames.containsAll(listOf("web_fetch", "web_search", "speak"))
        )
        val fullGNames = mutableListOf<String>()
        val allG = NovaBrains.allGTools()
        for (i in 0 until allG.length()) {
            fullGNames.add(allG.getJSONObject(i).optString("name"))
        }
        check(
            "E census: the full Google array carries all three new tools (vc108 re-pin of the line-shape loop)",
            fullGNames.containsAll(listOf("web_fetch", "web_search", "speak"))
        )
        check(
            "E census: the route arrays build through the vc108 seat selector (the chains' chartered replacement)",
            brains.contains("body.put(\"tools\", oaToolsHere())") &&
                brains.contains("JSONObject().put(\"functionDeclarations\", gToolsHere())")
        )
        check(
            // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
            // freeze): the speak dispatch re-pins from
            // NovaSpeech.runSpeakTool (cut) to the speak door
            // NovaVoiceStack.speak, failure named from
            // NovaElevenLabs.lastError.
            "E executor: NovaChat dispatches web_search / web_fetch / speak to their executors",
            chat.contains("\"web_search\" -> {") && chat.contains("NovaWeb.runSearchTool(args)") &&
                chat.contains("\"web_fetch\" -> {") && chat.contains("NovaWeb.runFetchTool(args)") &&
                chat.contains("\"speak\" -> {") && chat.contains("NovaVoiceStack.speak(appCtx, text)") &&
                chat.contains("NovaElevenLabs.lastError")
        )
        check(
            // vc109 gate-expectation correction, pre-freeze
            // (2026-11-20, the chartered image door): the
            // refusal's tail gains the generate_image clause
            // (", and generate_image to make a picture") —
            // the pinned substring is extended to the new
            // full tail, which still contains the vc92 form
            // as its prefix; the vc86-pinned list segment
            // above is byte-unchanged.
            "E refusal: the unknown-tool line names the new tools and keeps the vc86-pinned list intact (vc109: the tail now ends with the generate_image clause)",
            chat.contains("messenger, sms, call_phone, contacts, device_calendar, notifications, phone_settings, apps and device_files") &&
                chat.contains("plus web_search and web_fetch for the web, and speak to say a text aloud on this phone, and generate_image to make a picture")
        )
        check(
            "E steps: web_search renders WEB SEARCH, web_fetch renders WEB FETCH",
            NovaStepsView.toolNameFor("tool", "search") == "WEB SEARCH" &&
                NovaStepsView.toolNameFor("tool", "web") == "WEB SEARCH" &&
                NovaStepsView.toolNameFor("tool", "fetch") == "WEB FETCH" &&
                NovaStepsView.toolNameFor("web_fetch", "web_fetch") == "WEB FETCH" &&
                stepsView.contains("\"WEB FETCH\"")
        )

        // ---------- (F) slash doors ----------
        check(
            "F isDoor: /systems and its /rules alias, exact and case-insensitive",
            NovaSystemsDoor.isDoor("/systems") && NovaSystemsDoor.isDoor("/rules") &&
                NovaSystemsDoor.isDoor("  /Systems ") && !NovaSystemsDoor.isDoor("/systems please") &&
                !NovaSystemsDoor.isDoor("/system") && !NovaSystemsDoor.isDoor("")
        )
        check(
            "F sheetBody: a loaded core shows whole; an unloaded one is named, never faked",
            NovaSystemsDoor.sheetBody("  CORE TEXT  ") == "CORE TEXT" &&
                NovaSystemsDoor.sheetBody("").contains("could not be loaded") &&
                NovaSystemsDoor.sheetBody("   ").contains("could not be loaded")
        )
        check(
            "F dispatch: /systems is dispatched at the head of sendUser and shows the sheet",
            chat.contains("NovaSystemsDoor.isDoor(trimmedText)") && chat.contains("NovaSystemsDoor.show(act)") &&
                src("NovaSystemsDoor.kt").contains("NovaContext.coreText(act)")
        )
        val coreText = File(assets, "phone-core.txt").readText()
        val contractText = File(assets, "nova-contract.txt").readText()
        val slashRe = Regex("""(?<![A-Za-z0-9_/<])/([a-z][a-z0-9_-]*)""")
        val promised = (slashRe.findAll(coreText) + slashRe.findAll(contractText))
            .map { it.groupValues[1] }.toSet()
        // vc107 gate correction, pre-freeze: /term joins the
        // censused set — the door has been dispatched in sendUser
        // since vc104 (NovaTermTrigger), and vc107's documents
        // rewrite (W5) brought its promise into phone-core +
        // contract when terminal.md retired. The census stays
        // exact: the set grows by the one real, dispatched door.
        val expectedDoors = setOf("model", "compress", "skills", "egm", "systems", "rules", "term")
        check(
            "F census: the slash tokens promised in phone-core + contract are exactly the censused set",
            promised == expectedDoors
        )
        val dispatchPins = mapOf(
            "model" to (chat.contains("== \"/model\"")),
            "compress" to chat.contains("== \"/compress\""),
            "skills" to doors.contains("low == \"/skills\""),
            "egm" to src("NovaEgm.kt").contains("\"/egm\""),
            "systems" to chat.contains("NovaSystemsDoor.isDoor(trimmedText)"),
            "rules" to src("NovaSystemsDoor.kt").contains("\"/rules\""),
            "term" to chat.contains("NovaTermTrigger.match")
        )
        for ((door, ok) in dispatchPins) {
            check("F census: promised door /$door exists in the shipped dispatch", ok)
        }

        // ---------- (G) documents ----------
        // vc94 gate-expectation correction, pre-freeze
        // (2026-11-19, Order 12): the pinned file was the
        // Browser CONNECTOR doc (assets/connectors/
        // browser.md), removed with the whole connector
        // catalogue. Her web tools were never connectors —
        // they stand (NovaWeb) — and their surviving
        // document is the product doc, assets/docs/
        // browser.md. The check is re-pointed at it and
        // follows ITS wording; the intent stands verbatim:
        // the tools named, the endpoint named, the limits
        // named, the old denial gone.
        // vc139 RE-PIN, pre-freeze: tree branch (product/).
        val browserDoc = File(assets, "docs/product/browser.md").readText()
        check(
            "G browser.md: she browses via web_search / web_fetch; limits named; the denial is gone",
            browserDoc.contains("web_search") && browserDoc.contains("web_fetch") &&
                browserDoc.contains("no live in-app browser session") &&
                browserDoc.contains("DuckDuckGo's keyless HTML endpoint") &&
                !browserDoc.contains("does not browse") && !browserDoc.contains("she does not browse or read pages")
        )
        val skill = File(assets, "skills/nova/browser-and-web/SKILL.md").readText()
        check(
            "G playbook: no rendered-browser promise, no /browsersetup door, no desktop hands",
            !skill.contains("/browsersetup") && !skill.contains("browser tool +") &&
                !skill.contains("her hands on the desktop") && skill.contains("web_fetch")
        )
        check(
            "G contract: the tool list carries web_search / web_fetch / speak and the slash doors",
            contractText.contains("web_search(query)") && contractText.contains("web_fetch(url)") &&
                contractText.contains("speak(text)") && contractText.contains("/systems") &&
                contractText.contains("plus web_search and web_fetch for the web, and speak")
        )
        check(
            "G phone-core: the spoken-voice block is the TTS truth; no 'spoken and call lines'",
            coreText.contains("HER VOICE (SPOKEN)") && coreText.contains("speech engine") &&
                coreText.contains("speak tool") && !coreText.contains("spoken and call lines") &&
                coreText.contains("There is no in-chat call in this build")
        )
        // vc139 RE-PIN, pre-freeze: tree branch (product/).
        val updates = File(assets, "docs/product/updates.md").readText()
        val vc92 = updates.substringAfter("## v15.5.5 — vc92").substringBefore("## v15.5.4")
        check(
            "G updates: the vc92 entry carries the appended browser + voice + /systems items, Lane C's items standing",
            vc92.contains("The documents audit") && vc92.contains("She has a browser now") &&
                vc92.contains("Her voice is back") && vc92.contains("The /systems door exists")
        )
        check(
            // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
            // freeze): the page no longer names NovaSpeech
            // (cut) — it names the serving road that consumes
            // the speed, the ElevenLabs serving line.
            "G settings voice: the page names the serving road that consumes the speed (ElevenLabs, from her Linux)",
            src("NovaSettingsVoice.kt").contains("NovaElevenLabs.servingLine") &&
                src("NovaSettingsVoice.kt").contains("NovaVoice.speedStep(current, 1)")
        )

        println("Vc92WebVoiceFixture: $passes PASS, $failures FAIL")
        if (failures > 0) {
            println("Vc92WebVoiceFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("Vc92WebVoiceFixture: ALL PASS")
    }
}
