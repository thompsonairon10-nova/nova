package com.nova.agent

import java.io.File
import java.util.Calendar
import org.json.JSONArray
import org.json.JSONObject

/**
 * PanelLabelsFixture — vc233 §PANEL-LABELS (owner,
 * 2026-12-04 15:56 EST: the panel ships exactly like the
 * nova-panel-new-style preview — "I want it just like
 * that with the number count").
 *
 * Host proof over the panel form's pure seams
 * (NovaPanelLogic.tabDescription / tabTileHex / tabCount
 * / labeledMode / sideChatPreview / sideChatTimeLabel)
 * plus source-shape legs for the render roads they feed
 * (the labeled row, the live counts builder, the toggle,
 * the Live row, the side-chat preview/time). What it
 * pins:
 *  - every tab carries its preview label, a one-line
 *    description and its own tile colour — all six,
 *    all distinct;
 *  - a row's count is exactly its store's number from
 *    the counts map, and a tab with no entry in the map
 *    (no countable store) gets NO count — never an
 *    invented one;
 *  - the form toggle defaults to labeled and honours
 *    the stored flip both ways;
 *  - a side chat's preview is its last message's text,
 *    collapsed and clipped, empty when the chat holds
 *    no text; its time label is a clock time today, a
 *    short date before, and empty when unknown;
 *  - the counts are read LIVE from the stores in
 *    NovaScreens.panelCounts (chats / store arrays /
 *    feeds cache / book customers / video jobs) — the
 *    source legs name each store road;
 *  - the Live row keeps build 34's tap (toggleCallPill)
 *    and carries no count.
 *
 * vc230 LEG 6 (owner, 2026-12-05 — build 138: "Fix it
 * you took it out"): carried onto this branch whole
 * from the vc233 lane, where it passed 33/33 against
 * 135's shipped panel formation — the formation this
 * build restores in NovaScreens / NovaPanelLogic after
 * the integration line dropped it (the panel stood as
 * bare icons only on his phone).
 */
object PanelLabelsFixture {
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
        val screens = src("NovaScreens.kt")
        val tabs = NovaPanelLogic.TAB_IDS

        // ---------- labels, descriptions, tiles ----------
        check("the tab set is the six of record",
            tabs == listOf("chat", "ideas", "goals", "feeds", "book", "video"))
        check("labels stand as the preview names them",
            tabs.map { NovaPanelLogic.tabLabel(it) } ==
                listOf("Main chat", "Ideas", "Goals", "Feeds", "Book", "Video"))
        val descs = tabs.map { NovaPanelLogic.tabDescription(it) }
        check("every tab carries a one-line description",
            descs.all { it.isNotEmpty() })
        check("the descriptions are each their own",
            descs.distinct().size == tabs.size)
        val tiles = tabs.map { NovaPanelLogic.tabTileHex(it) }
        check("every tab carries a tile colour",
            tiles.all { it != null && it.startsWith("#") && it.length == 7 })
        check("the tile colours are each their own",
            tiles.distinct().size == tabs.size)
        check("an unknown tab has no tile colour",
            NovaPanelLogic.tabTileHex("nope") == null)
        check("the Live tile colour stands",
            NovaPanelLogic.LIVE_TILE_HEX.startsWith("#") && NovaPanelLogic.LIVE_TILE_HEX.length == 7)
        check("the Live description stands",
            NovaPanelLogic.LIVE_DESCRIPTION.isNotEmpty())

        // ---------- counts: the store's number or none ----------
        val counts = mapOf("chat" to 4, "ideas" to 2, "goals" to 3, "feeds" to 12, "book" to 7, "video" to 1)
        check("a row's count is its store's number",
            NovaPanelLogic.tabCount("chat", counts) == 4 &&
                NovaPanelLogic.tabCount("feeds", counts) == 12 &&
                NovaPanelLogic.tabCount("video", counts) == 1)
        check("a tab with no countable store gets NO count",
            NovaPanelLogic.tabCount("chat", emptyMap()) == null &&
                NovaPanelLogic.tabCount("live", counts) == null &&
                NovaPanelLogic.tabCount("nope", counts) == null)
        check("a zero from a real store is a real count",
            NovaPanelLogic.tabCount("goals", mapOf("goals" to 0)) == 0)

        // ---------- the form toggle ----------
        check("the panel defaults to labeled rows",
            NovaPanelLogic.labeledMode(null))
        check("the toggle honours the stored flip both ways",
            NovaPanelLogic.labeledMode(true) && !NovaPanelLogic.labeledMode(false))

        // ---------- side chats: preview + time ----------
        fun chatOf(vararg texts: String): JSONObject {
            val msgs = JSONArray()
            for (t in texts) msgs.put(JSONObject().put("text", t).put("ts", 1L))
            return JSONObject().put("id", "c1").put("title", "Chat").put("messages", msgs)
        }
        check("the preview is the last message's text",
            NovaPanelLogic.sideChatPreview(chatOf("first", "second")) == "second")
        check("the preview collapses whitespace",
            NovaPanelLogic.sideChatPreview(chatOf("a  b\nc\td")) == "a b c d")
        val long = NovaPanelLogic.sideChatPreview(chatOf("x".repeat(100)))
        check("the preview clips with an ellipsis",
            long.length == 65 && long.endsWith("…"))
        check("an empty chat previews as nothing",
            NovaPanelLogic.sideChatPreview(chatOf("")) == "" &&
                NovaPanelLogic.sideChatPreview(chatOf()) == "" &&
                NovaPanelLogic.sideChatPreview(JSONObject()) == "")
        check("a blank last message falls back to the last real text",
            NovaPanelLogic.sideChatPreview(chatOf("real", "   ")) == "real")

        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 4, 15, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val earlierToday = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 4, 9, 5, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val lastWeek = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 27, 9, 5, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val todayLabel = NovaPanelLogic.sideChatTimeLabel(earlierToday, now)
        check("today's time label is a clock time",
            todayLabel.contains(":") && (todayLabel.contains("AM") || todayLabel.contains("PM")))
        check("an older time label is a short date",
            NovaPanelLogic.sideChatTimeLabel(lastWeek, now) == "Nov 27")
        check("an unknown time labels as nothing",
            NovaPanelLogic.sideChatTimeLabel(0L, now) == "")

        // ---------- source legs: the render roads ----------
        check("the counts builder stands in NovaScreens",
            screens.contains("fun panelCounts(): Map<String, Int>"))
        check("the counts read the chats store live",
            screens.contains("NovaChat.chats().length()"))
        check("the counts read the store's ideas + goals arrays live",
            screens.contains("optJSONArray(\"ideas\")") && screens.contains("optJSONArray(\"goals\")"))
        check("the counts read the feeds cache live",
            screens.contains("NovaFeedsDevice.loadCache()"))
        check("the counts read the book's customers live",
            screens.contains("NovaBook.customers().length()"))
        check("the counts read the video jobs live",
            screens.contains("NovaVideoJobs.jobs().size"))
        check("the toggle persists as panelLabeled and rebuilds",
            screens.contains("\"panelLabeled\"") && screens.contains("\"Labeled rows\""))
        check("the labeled tab row draws tile + label + description + count",
            screens.contains("NovaPanelLogic.tabTileHex(id)") &&
                screens.contains("NovaPanelLogic.tabDescription(id)") &&
                screens.contains("NovaPanelLogic.tabCount(id, counts)"))
        check("the Live row is labeled from the same seams",
            screens.contains("NovaPanelLogic.LIVE_TILE_HEX") &&
                screens.contains("NovaPanelLogic.LIVE_DESCRIPTION"))
        check("the Live row's tap stays build 34's call pill",
            screens.contains("act.toggleCallPill()"))
        check("the side-chat row draws preview + time from the seams",
            screens.contains("NovaPanelLogic.sideChatPreview(c)") &&
                screens.contains("NovaPanelLogic.sideChatTimeLabel("))

        println("PanelLabelsFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
