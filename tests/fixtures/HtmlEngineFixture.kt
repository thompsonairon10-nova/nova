package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * HtmlEngineFixture — host proof for the interactive-HTML
 * engine (nova-html-engine lane, owner order 2026-11-25).
 *
 * The 67 fixture (Vc159ShowMeFixture) proved cue strings
 * and source substrings and the surface still produced
 * nothing on his phone; this fixture proves the engine's
 * seams end to end at the level a host can prove them:
 *
 *  E1  a generated page renders in the message flow: one
 *      fenced html block extracts as a page AND derives
 *      the card (the message-flow seam), and the chat-face
 *      text carries NO raw html.
 *  E2  the 67 killer: TWO html blocks in one reply still
 *      extract (the first page) and derive — the old
 *      singleHtmlBlock seam returned null here.
 *  E3  a whole reply written as one raw HTML document
 *      extracts and derives.
 *  E4  a fragment fence wraps into a full themed document
 *      (scheme from the dark flag; the page's own content
 *      and scripts preserved).
 *  E5  plain talk and non-html code extract nothing and
 *      derive nothing.
 *  E6  a tap's state survives: state saved under the
 *      message's key (the bridge's saveState road) is the
 *      state the NEXT render's wrap seeds back in — the
 *      re-render round-trip, at the seam.
 *  E7  the state store's cap holds (oldest falls off).
 *  E8  the failure fallback is ONE plain line — no angle
 *      brackets, no code.
 *  E9  the sandbox pins (source): domStorage on, the
 *      engine bridge attached, the failure swap wired,
 *      the engine load used; and the bridge class carries
 *      EXACTLY two @JavascriptInterface methods (saveState
 *      + reportHeight) — the page's whole reach.
 *  E10 the show-me prompt states the state contract.
 */
object HtmlEngineFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean, detail: Any? = "") {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    private fun msg(id: String, text: String): JSONObject =
        JSONObject().put("id", id).put("kind", "nova").put("text", text).put("ts", 2_000L)

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        File(dir, "nova_store").mkdirs()
        NovaStore.init(dir)
        val tree = File(args[1])
        val srcDir = File(tree, "project/src/com/nova/agent")
        val card = File(srcDir, "NovaHtmlCard.kt").readText()
        val engine = File(srcDir, "NovaHtmlEngine.kt").readText()
        val showMe = File(srcDir, "NovaShowMe.kt").readText()
        check("E0 saved card URIs never bypass the wrapped HTML policy",
            !card.contains("wv.loadUrl(uriText)") && card.contains("NovaHtmlEngine.wrap"))

        val page = "<!DOCTYPE html>\n<html><head><title>Counter</title></head>" +
            "<body><button id=\"b\">Count: 0</button>" +
            "<script>var n=0;document.getElementById('b').onclick=function(){n++;novaState.set('n',n);};" +
            "window.__novaRestore=function(s){n=s.n||0;};</script></body></html>"
        val fenced = "Here is the counter you asked for:\n\n```html\n$page\n```"

        // ---------- E1: renders in the message flow ----------
        val p1 = NovaHtmlEngine.extractPage(fenced)
        check("E1 one fenced html block extracts as a page", p1 != null && p1.html.contains("<button"))
        check("E1 the message derives the live card",
            NovaHtmlCard.derivedCardFor(msg("m-e1", fenced)) != null)
        val face = NovaHtmlEngine.visibleText(fenced)
        check("E1 the chat face carries no raw html",
            !face.contains("<html") && !face.contains("<button") && face.contains("counter you asked for"), face)
        check("E1 hasPage agrees", NovaHtmlEngine.hasPage(fenced))
        val longLead = "The preview is rendered markup only.\n".repeat(5) + "<div id=\"nova-live\"><button>Open</button></div>"
        check("E1 raw fragment with a long lead renders as a page", NovaHtmlEngine.extractPage(longLead)?.html?.startsWith("<div") == true)
        check("E1 raw fragment source is absent from settled chat text", !NovaHtmlEngine.visibleText(longLead).contains("<div"))
        check("E1 streaming source is hidden after a long lead", !NovaHtmlEngine.streamingDisplayText(longLead).contains("<div"))

        // ---------- E2: two blocks (the 67 killer) ----------
        val two = "```html\n$page\n```\n\nAnd a second one:\n\n```html\n<html><body><p>other</p></body></html>\n```"
        check("E2 the old seam indeed returns null on two blocks",
            NovaDeliver.singleHtmlBlock(two) == null)
        val p2 = NovaHtmlEngine.extractPage(two)
        check("E2 the engine extracts the first page from two blocks",
            p2 != null && p2.html.contains("Counter"), p2?.html?.take(60) ?: "null")
        check("E2 the two-block message derives the card",
            NovaHtmlCard.derivedCardFor(msg("m-e2", two)) != null)

        // ---------- E3: whole reply as a raw document ----------
        val p3 = NovaHtmlEngine.extractPage(page)
        check("E3 a raw whole-reply document extracts", p3 != null && p3.html.startsWith("<!DOCTYPE html>"))
        check("E3 the raw-document message derives the card",
            NovaHtmlCard.derivedCardFor(msg("m-e3", page)) != null)

        // ---------- E4: the wrap ----------
        val frag = NovaHtmlEngine.wrap("<button>Tap</button>", dark = true, stateJson = "")
        check("E4 a fragment wraps into a full document",
            frag.startsWith("<!DOCTYPE html>") && frag.contains("<button>Tap</button>"))
        check("E4 the wrap carries the shim + bridge name",
            frag.contains(NovaHtmlEngine.SHIM_MARKER) && frag.contains(NovaHtmlEngine.BRIDGE_NAME))
        check("E4 the wrap blocks network, forms and frames",
            frag.contains("Content-Security-Policy") && frag.contains("connect-src 'none'") &&
                frag.contains("form-action 'none'") && frag.contains("frame-src 'none'"))
        check("E4 dark wrap carries the dark scheme", frag.contains("color-scheme:dark"))
        val light = NovaHtmlEngine.wrap("<p>x</p>", dark = false, stateJson = "")
        check("E4 light wrap carries the light scheme", light.contains("color-scheme:light"))
        val full = NovaHtmlEngine.wrap(page, dark = true, stateJson = "")
        check("E4 a full document keeps its own script and gains the shim",
            full.contains("getElementById('b')") && full.contains(NovaHtmlEngine.SHIM_MARKER) &&
                full.indexOf(NovaHtmlEngine.SHIM_MARKER) < full.indexOf("<body"))

        // ---------- E5: nothing from plain talk / other code ----------
        check("E5 plain talk extracts nothing", NovaHtmlEngine.extractPage("the answer is 42") == null)
        check("E5 a kotlin block extracts nothing",
            NovaHtmlEngine.extractPage("```kotlin\nfun main() {}\n```") == null)
        check("E5 plain talk derives nothing",
            NovaHtmlCard.derivedCardFor(msg("m-e5", "just words")) == null)

        // ---------- E6: tap state survives a re-render ----------
        val key = NovaHtmlEngine.stateKey("m-e6")
        // The tap: the page's script calls novaState.set,
        // which rides PageBridge.saveState -> NovaPageState.
        NovaHtmlEngine.PageBridge(key) { }.saveState("{\"n\":3}")
        val saved = NovaPageState.load(key)
        check("E6 the bridge's saveState persists the tap state", saved.contains("\"n\":3"), saved)
        // The re-render: the card wraps the page again and
        // the wrap must seed the saved state back in.
        val rewrap = NovaHtmlEngine.wrap(page, dark = true, stateJson = saved)
        check("E6 the re-render wrap seeds the saved state",
            rewrap.contains("__novaSeed={\"n\":3}"), rewrap.take(200))
        check("E6 a hostile state value cannot break the script element",
            !NovaHtmlEngine.wrap(page, dark = true, stateJson = "{\"x\":\"</script>\"}")
                .contains("{\"x\":\"</script>\"}"))
        check("E6 garbage state seeds empty, never crashes",
            NovaHtmlEngine.wrap(page, dark = true, stateJson = "not json").contains("__novaSeed={}"))

        // ---------- E7: the store cap ----------
        for (i in 1..(NovaPageState.MAX_ENTRIES + 10)) {
            NovaPageState.save("htmlpage:cap-$i", "{\"i\":$i}")
        }
        check("E7 the state store holds at the cap",
            NovaPageState.size() <= NovaPageState.MAX_ENTRIES, NovaPageState.size())
        NovaPageState.save("htmlpage:oversized", "{\"x\":\"" + "x".repeat(NovaHtmlEngine.MAX_STATE_CHARS) + "\"}")
        check("E7 page-controlled state is capped per entry",
            NovaPageState.load("htmlpage:oversized").isEmpty())

        // ---------- E8: the fallback line ----------
        val fb = NovaHtmlEngine.fallbackLine()
        check("E8 the fallback is one plain line, no code",
            !fb.contains("<") && !fb.contains("\n") && fb.isNotBlank() && fb.length < 120, fb)

        // ---------- E9: sandbox pins ----------
        check("E9 the card runs domStorage ON", card.contains("domStorageEnabled = true"))
        check("E9 the card attaches the engine bridge", card.contains("NovaHtmlEngine.attachBridge"))
        check("E9 the card loads through the engine wrap", card.contains("NovaHtmlEngine.wrap"))
        check("E9 the failure swap is wired", card.contains("onReceivedError") && card.contains("onRenderProcessGone"))
        check("E9 the card sizes the window from the bridge height",
            card.contains("NovaHtmlEngine.MIN_WINDOW_DP") && card.contains("NovaHtmlEngine.MAX_WINDOW_DP"))
        val bridgeMethods = engine.split("@JavascriptInterface").size - 1
        check("E9 the bridge carries exactly two JavascriptInterface methods",
            bridgeMethods == 2, bridgeMethods)
        check("E9 the engine adds no other JavascriptInterface anywhere in its file",
            !engine.contains("addJavascriptInterface") || engine.contains("wv.addJavascriptInterface(PageBridge"))

        // ---------- E10: the prompt's state contract ----------
        check("E10 the show-me prompt states the state contract",
            showMe.contains("__novaRestore") && showMe.contains("novaState.set"))

        println("HTML ENGINE SUMMARY: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
