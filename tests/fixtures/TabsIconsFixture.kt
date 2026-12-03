package com.nova.agent

import java.io.File
import org.json.JSONArray

/**
 * TabsIconsFixture — vc224 §TABS-ICONS (owner, 2026-12-03
 * 05:52 EST: "the tabs underneath the messages, make them
 * icons" + "No Bubble around it the icons..").
 *
 * The panel tab rows (Main chat · Ideas · Goals · Feeds ·
 * Book · Video) render as ICONS ONLY, BARE:
 *  - no text label is drawn on a tab row;
 *  - NO background shape stands behind the glyph — no
 *    bubble, chip, disc or pill, and the vc82 glow halo
 *    is removed with the label;
 *  - the selected state is carried by the GLYPH alone:
 *    lit at full ink (+ its filled variant where the set
 *    has one) against the unselected glyphs' dim ink;
 *  - the tab's identity stands in its contentDescription
 *    (the spoken name), its tap target is the whole row
 *    as shipped, and all six destinations stand in their
 *    standing order with their standing navigation.
 *
 * Behaviour legs run NovaPanelLogic's pure seams (the tab
 * set, the order contract, the glyph + name maps, the
 * reorder step); source-shape legs pin panelTabRow's
 * construction in NovaScreens.kt; artwork legs prove
 * every glyph the rows can wear is a real shipped
 * drawable.
 *
 * Usage: TabsIconsFixture <tempdir> <laneRoot>
 */
object TabsIconsFixture {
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
        val screensSrc = src("NovaScreens.kt")

        val ids = listOf("chat", "ideas", "goals", "feeds", "book", "video")
        val names = listOf("Main chat", "Ideas", "Goals", "Feeds", "Book", "Video")

        // ---------- the six destinations stand, in order ----------
        check("tabs.set", NovaPanelLogic.TAB_IDS == ids)
        check("tabs.order-default", NovaPanelLogic.tabOrder(null) == ids)
        check(
            "tabs.order-saved-stands",
            NovaPanelLogic.tabOrder(JSONArray(listOf("video", "chat"))) ==
                listOf("video", "chat", "ideas", "goals", "feeds", "book")
        )
        check(
            "tabs.order-retired-drops",
            NovaPanelLogic.tabOrder(JSONArray(listOf("library", "her", "book"))) ==
                listOf("book", "chat", "ideas", "goals", "feeds", "video")
        )
        // The reorder step stands (the long-press road's math).
        check(
            "tabs.reorder-step",
            NovaPanelLogic.moved(ids, "goals", 1) ==
                listOf("chat", "ideas", "feeds", "goals", "book", "video") &&
                NovaPanelLogic.moved(ids, "chat", -1) == ids
        )

        // ---------- every tab carries a glyph; identity stands ----------
        for ((i, id) in ids.withIndex()) {
            val icon = NovaPanelLogic.tabIcon(id)
            check("tabs.glyph-$id", icon != null && icon.isNotEmpty())
            check("tabs.identity-$id", NovaPanelLogic.tabLabel(id) == names[i])
        }
        // The current-row filled variants the row can wear.
        check("tabs.glyph-chat-filled-name", NovaPanelLogic.tabIcon("chat") == "ic_tab_chat")

        // ---------- the glyph artwork is real and shipped ----------
        val drawableDir = File(root, "project/res/drawable")
        val glyphs = ids.mapNotNull { NovaPanelLogic.tabIcon(it) } +
            listOf("ic_tab_chat_filled", "ic_tab_ideas_filled", "ic_line_goals_check")
        for (g in glyphs) {
            check("tabs.artwork-$g", File(drawableDir, "$g.xml").isFile)
        }

        // ---------- source shape: the bare icon row ----------
        val rowStart = screensSrc.indexOf("private fun panelTabRow")
        val rowEnd = screensSrc.indexOf("private fun panelSideChatRow", rowStart)
        check("tabs.row-found", rowStart >= 0 && rowEnd > rowStart)
        if (rowStart >= 0 && rowEnd > rowStart) {
            val row = screensSrc.substring(rowStart, rowEnd)
            // No label is drawn: the standing label
            // construction is gone from the row.
            check(
                "tabs.no-label-drawn",
                !row.contains("NovaUi.text(act, NovaPanelLogic.tabLabel(id)")
            )
            // No background shape behind the glyph: no halo,
            // no background assignment of any kind on the row.
            check("tabs.no-halo", !row.contains("tabGlowHalo"))
            check("tabs.no-row-background", !row.contains("r.background"))
            // The glyph is built, at its standing size.
            check(
                "tabs.glyph-built",
                row.contains("NovaUi.lineIcon(act, rowIcon, 26, rowTint)")
            )
            // Lit vs dim carries the state, on the glyph.
            check(
                "tabs.lit-vs-dim",
                row.contains("if (current) drawerInk(act) else drawerMuted(act)")
            )
            // The filled variants stand for the current row.
            check(
                "tabs.filled-variants",
                row.contains("\"ic_tab_chat_filled\"") && row.contains("\"ic_tab_ideas_filled\"")
            )
            // Identity stands as the spoken name.
            check(
                "tabs.identity-spoken",
                row.contains("r.contentDescription = NovaPanelLogic.tabLabel(id)")
            )
            // The tap target and navigation stand whole.
            check("tabs.tap-stands", row.contains("r.setOnClickListener"))
            check(
                "tabs.navigation-stands",
                row.contains("act.show(id)") && row.contains("NovaChat.switchChat(mainId)")
            )
            check("tabs.reorder-stands", row.contains("r.setOnLongClickListener"))
        }

        println("TabsIconsFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
