package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * Vc159ShowMeFixture — host proof for BUILD 67, item 3:
 * the SHOW-ME SURFACE + web-app links (charter:
 * nova-67-charter/INTERACTIVE-HTML-AND-WEBAPP-LINKS.md;
 * design: the lane's DESIGN.md item 3).
 *
 *  D1  his cue family fires (and plain talk does not).
 *  D2  THE CHARTER LEG (a): a settled answer carrying one
 *      html block and NO rider derives the live card — the
 *      page shows as the thing itself; a posted rider
 *      stands instead (no derivation over it); a non-html
 *      block derives nothing.
 *  D3  a diagram page (html carrying drawn SVG) derives
 *      the card under the approved plain label "Diagram".
 *  D4  the render integration: messageView consults the
 *      card seam (rider or derived) and the card loads the
 *      message's own block when no file backs it.
 *  D5  the cue is wired: runTurn adds the show-me prompt
 *      line when a cue fires.
 *  D6  WEB APPS (d): RETIRED (cleanup Class 5, owner
 *      order 2026-11-24) — NovaWebPublish is removed
 *      entire; the legs retire with their subject.
 */
object Vc159ShowMeFixture {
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

    private fun msg(text: String): JSONObject =
        JSONObject().put("id", "m1").put("kind", "nova").put("text", text).put("ts", 1_000L)

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        File(dir, "nova_store").mkdirs()
        NovaStore.init(dir)
        val tree = File(args[1])
        val srcDir = File(tree, "project/src/com/nova/agent")
        val chat = File(srcDir, "NovaChat.kt").readText()
        val activity = File(srcDir, "NovaMainActivity.kt").readText()
        val htmlCard = File(srcDir, "NovaHtmlCard.kt").readText()

        // ---------- D1: the cue family ----------
        check("D1 \"show me\" fires", NovaShowMe.cueIn("show me the page you made"))
        check("D1 \"let me see it\" fires", NovaShowMe.cueIn("let me see it"))
        check("D1 \"can I see\" fires", NovaShowMe.cueIn("can I see the diagram?"))
        check("D1 plain talk does not fire", !NovaShowMe.cueIn("what is the weather today"))
        check("D1 a report mentioning a showing does not fire",
            !NovaShowMe.cueIn("he showed me the error on his screen"))

        // ---------- D2: the derived card ----------
        val page = "Here is the calculator you asked for:\n\n```html\n<!DOCTYPE html>\n<html><head><title>Tip Calculator</title></head><body><button>Tip</button></body></html>\n```"
        val derived = NovaHtmlCard.derivedCardFor(msg(page))
        check("D2 an html block with no rider derives a card",
            derived != null && derived.optBoolean("derived"), derived?.toString() ?: "null")
        check("D2 the derived card is named from the page (its title slug)",
            derived != null && derived.optString("name").contains("tip-calculator"), derived?.optString("name") ?: "")
        val withRider = msg(page).put("htmlCard", JSONObject().put("name", "saved.html"))
        check("D2 a posted rider stands — no derivation over it",
            NovaHtmlCard.derivedCardFor(withRider) == null &&
                NovaHtmlCard.riderFor(withRider)?.optString("name") == "saved.html")
        val codeOnly = "```kotlin\nfun main() {}\n```"
        check("D2 a non-html block derives nothing",
            NovaHtmlCard.derivedCardFor(msg(codeOnly)) == null)
        check("D2 riderFor reads the derived card when no rider rides",
            NovaHtmlCard.riderFor(msg(page))?.optBoolean("derived") == true)

        // ---------- D3: the diagram card ----------
        val diagram = "```html\n<html><body><svg viewBox=\"0 0 100 40\"><rect x=\"1\" y=\"1\" width=\"30\" height=\"12\"/></svg></body></html>\n```"
        check("D3 a drawn-SVG page derives the card under the plain label \"Diagram\"",
            NovaHtmlCard.derivedCardFor(msg(diagram))?.optString("name") == "Diagram",
            NovaHtmlCard.derivedCardFor(msg(diagram))?.optString("name") ?: "null")

        // ---------- D4: the render integration ----------
        check("D4 messageView consults the card seam (rider or derived)",
            activity.contains("NovaHtmlCard.riderFor(m)"))
        check("D4 the card loads the message's own block when no file backs it",
            htmlCard.contains("NovaHtmlEngine.extractPage") && htmlCard.contains("loadEnginePage"))

        // ---------- D5: the cue wiring ----------
        check("D5 runTurn adds the show-me line when a cue fires",
            chat.contains("NovaShowMe.cueIn(userText)") && chat.contains("NovaShowMe.SHOW_ME_PROMPT"))

        // ---------- D6: RETIRED (cleanup Class 5, owner order 2026-11-24) ----------
        // The publish word-gate legs stood here; their subject
        // (NovaWebPublish, the never-wired Build-67 publish
        // road) is REMOVED entire by the owner's explicit word
        // in the cleanup charter, so the legs retire with it.
        // The owner's countermand of that one charter line
        // restores both the road and these legs.

        println("VC159 SHOWME SUMMARY: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
