package com.nova.agent

import java.io.File
import org.json.JSONArray

// VC210 §B — TABS SECTION RESTORED WHOLE fixture (owner
// steers 2026-11-30: the whole TABS section comes back
// exactly as it was before its removal, plus a new
// Marketing row in the same form).
// VC211 §J (owner order 2026-11-30 20:57 EST): the
// Marketing row is OUT whole — this fixture's row-set
// legs now pin the SIX (chat, ideas, goals, feeds, book,
// video), a saved order still carrying "marketing" drops
// it like every retired id, and the Marketing landing
// legs are replaced by absence legs.
//
// What stands proven here (pure seams + source pins; the
// rows' rendering itself is Android glue):
//   - the default order is the restored six (chat, ideas,
//     goals, feeds, book, video);
//   - tabOrder: a saved order wins, unknown ids drop,
//     duplicates collapse, omitted tabs append in default
//     order; tabOrderArray round-trips;
//   - moved: neighbour swaps, edges and unknown ids are
//     no-ops — a move never wraps or drops;
//   - every row's label and icon resolve (each icon names
//     a drawable that ships);
//   - the section's source form stands in chatsList: the
//     TABS caption, both hint lines, the row loop over the
//     saved order, "Done reordering";
//   - panelTabRow carries the reorder controls (moved +
//     the settings.tabOrder write), the long-press into
//     reorder mode, and the tap's records;
//   - the Book row lands on NovaBookPage by the standing
//     road (show's "book" branch; the /booktab target);
//   - §J absence: no marketing row, branch, registry
//     command or icon stands anywhere in the panel road.
//
// Usage: TabsRestoreFixture <tempdir> <tree-root>

object TabsRestoreFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, ok: Boolean, detail: Any? = "") {
        if (ok) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args.getOrElse(1) { "." })
        val want = listOf("chat", "ideas", "goals", "feeds", "book", "video")

        // ---------- the row set ----------
        check("tabids.restored-six-marketing-out", NovaPanelLogic.TAB_IDS == want, NovaPanelLogic.TAB_IDS)
        check("order.default", NovaPanelLogic.tabOrder(null) == want, NovaPanelLogic.tabOrder(null))
        val saved = JSONArray().put("video").put("chat").put("bogus").put("chat")
        check("order.saved-wins-unknown-drops-dupes-collapse",
            NovaPanelLogic.tabOrder(saved) == listOf("video", "chat", "ideas", "goals", "feeds", "book"),
            NovaPanelLogic.tabOrder(saved))
        val roundTrip = NovaPanelLogic.tabOrderArray(NovaPanelLogic.tabOrder(saved))
        check("order.array-round-trips", NovaPanelLogic.tabOrder(roundTrip) == NovaPanelLogic.tabOrder(saved))
        check("order.marketing-in-saved-order-drops",
            NovaPanelLogic.tabOrder(JSONArray().put("marketing")) == want,
            NovaPanelLogic.tabOrder(JSONArray().put("marketing")))

        // ---------- reorder steps ----------
        check("moved.middle-swaps-down", NovaPanelLogic.moved(want, "goals", 1) ==
            listOf("chat", "ideas", "feeds", "goals", "book", "video"))
        check("moved.middle-swaps-up", NovaPanelLogic.moved(want, "goals", -1) ==
            listOf("chat", "goals", "ideas", "feeds", "book", "video"))
        check("moved.top-edge-noop", NovaPanelLogic.moved(want, "chat", -1) == want)
        check("moved.bottom-edge-noop", NovaPanelLogic.moved(want, "video", 1) == want)
        check("moved.unknown-noop", NovaPanelLogic.moved(want, "nope", 1) == want)
        check("moved.marketing-is-unknown-noop", NovaPanelLogic.moved(want, "marketing", -1) == want)

        // ---------- labels + icons ----------
        val labels = mapOf(
            "chat" to "Main chat", "ideas" to "Ideas", "goals" to "Goals",
            "feeds" to "Feeds", "book" to "Book", "video" to "Video"
        )
        for ((id, label) in labels) check("label.$id", NovaPanelLogic.tabLabel(id) == label, NovaPanelLogic.tabLabel(id))
        val icons = mapOf(
            "chat" to "ic_tab_chat", "ideas" to "ic_tab_ideas", "goals" to "ic_tab_goals",
            "feeds" to "ic_tab_feeds", "book" to "ic_tab_book", "video" to "ic_tab_video"
        )
        for ((id, icon) in icons) {
            check("icon.$id", NovaPanelLogic.tabIcon(id) == icon, NovaPanelLogic.tabIcon(id))
            check("icon.$id-ships", File(root, "project/res/drawable/$icon.xml").isFile)
        }
        check("selection.marketing-falls-to-chat", NovaPanelLogic.selectedTab("marketing") == "chat")
        check("selection.unknown-falls-to-chat", NovaPanelLogic.selectedTab("bogus") == "chat")

        // ---------- the section's source form ----------
        val screens = File(root, "project/src/com/nova/agent/NovaScreens.kt").readText()
        check("section.caption", screens.contains("panelCaption(act, inner, \"TABS\")"))
        check("section.hint-long-press", screens.contains("You can reorder with a long press"))
        check("section.hint-reorder-mode", screens.contains("Reorder mode — tap ↑ or ↓ to move a tab."))
        check("section.row-loop-over-saved-order",
            screens.contains("for (id in order) inner.addView(panelTabRow(act, id, order))"))
        check("section.done-reordering", screens.contains("\"Done reordering\""))
        check("section.order-reads-settings-key",
            screens.contains("NovaPanelLogic.tabOrder(NovaStore.settings().optJSONArray(\"tabOrder\"))"))
        val rowStart = screens.indexOf("private fun panelTabRow")
        val rowEnd = screens.indexOf("private fun panelSideChatRow", rowStart)
        val rowBody = if (rowStart >= 0 && rowEnd > rowStart) screens.substring(rowStart, rowEnd) else ""
        check("row.found", rowBody.isNotEmpty())
        // vc224 §TABS-ICONS re-form: the glow halo is GONE —
        // no background shape stands behind the bare glyph;
        // the selected state rides the glyph (lit vs dim).
        check("row.no-glow-bare-icon", !rowBody.contains("NovaUi.tabGlowHalo(act)") && !rowBody.contains("r.background"))
        check("row.reorder-controls-move-and-persist",
            rowBody.contains("NovaPanelLogic.moved(order, id, dir)") &&
                rowBody.contains("NovaStore.settings().put(\"tabOrder\", NovaPanelLogic.tabOrderArray(newOrder))"))
        check("row.long-press-enters-reorder",
            rowBody.contains("setOnLongClickListener") && rowBody.contains("panelReorder = true"))
        check("row.tap-records-the-switch",
            rowBody.contains("panelTab = id") && rowBody.contains("act.lastTabScreen = id"))
        check("row.book-opens-by-show", rowBody.contains("act.show(id)"))

        // ---------- the Book landing ----------
        val mainAct = File(root, "project/src/com/nova/agent/NovaMainActivity.kt").readText()
        check("book.show-branch-lands-on-book-page",
            mainAct.contains("\"book\" -> {") && mainAct.contains("NovaBookPage.page(this, screenBox)"))
        val registry = File(root, "project/src/com/nova/agent/NovaSlashRegistry.kt").readText()
        check("book.slash-target-is-the-same-road",
            registry.contains("Command(\"booktab\"") && registry.contains("target = \"book\""))

        // ---------- §J: the Marketing absence ----------
        check("marketing.no-branch-in-row", !rowBody.contains("marketing"))
        check("marketing.no-registry-command", NovaSlashRegistry.bySlash("marketing") == null)
        check("marketing.no-label", NovaPanelLogic.tabLabel("marketing") == "marketing")
        check("marketing.no-icon", NovaPanelLogic.tabIcon("marketing") == null)
        check("marketing.no-drawable-ships", !File(root, "project/res/drawable/ic_tab_marketing.xml").exists())

        println("TABS-RESTORE: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
