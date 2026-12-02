package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * PanelFixture — host proof for the left panel's pure behaviour
 * (owner correction 2026-11-16, fence F-I; NovaPanelLogic +
 * NovaChat's panel-facing chat operations):
 *  - (vc205, RP-113-1 pre-freeze re-pin: the tab-order and
 *    reorder suites are RETIRED with the panel's TABS section —
 *    owner order 2026-11-30; NovaPanelLogic's tabOrder / moved /
 *    tabOrderArray are deleted with the section. The tabLabel
 *    leg stands below: tabLabel is live, her self-drive taps
 *    tabs by label.)
 *  - side chats: chats[0] is the main chat, the rest are side
 *    chats, newest first;
 *  - chat controls: rename refuses blank, delete removes and
 *    re-points the active id;
 *  - (vc74, R-5 pre-freeze re-pin: the Spaces CRUD suite is
 *    RETIRED with Spaces itself — charter item 2, owner order
 *    2026-11-18; NovaPanelLogic's Spaces CRUD is deleted.)
 *
 * Usage: PanelFixture <tempdir> — the tempdir hosts a throwaway
 * NovaStore for the NovaChat section.
 */
object PanelFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun ids(arr: JSONArray): List<String> =
        (0 until arr.length()).map { arr.optString(it) }

    @JvmStatic
    fun main(args: Array<String>) {
        // ---------- tab order + reorder: RETIRED (vc205) ----------
        // RP-113-1 (pre-freeze re-pin, parent sign-off = the vc205
        // brief, 2026-11-30): the tab-order and reorder suites that
        // stood here are RETIRED with the panel's TABS section —
        // the owner ordered the section removed whole, and
        // NovaPanelLogic.tabOrder / moved / tabOrderArray are
        // deleted with it (the vc74 Spaces retirement below is the
        // form). The tabLabel leg STANDS (tabLabel is live).
        check(
            "panel labels: chat row is Main chat, feeds row is Feeds",
            NovaPanelLogic.tabLabel("chat") == "Main chat" && NovaPanelLogic.tabLabel("her") == "Her" &&
                NovaPanelLogic.tabLabel("feeds") == "Feeds"
        )

        // ---------- side-chat listing rule ----------
        val chats = JSONArray()
            .put(JSONObject().put("id", "c1").put("title", "Main"))
            .put(JSONObject().put("id", "c2").put("title", "Side A"))
            .put(JSONObject().put("id", "c3").put("title", "Side B"))
        check("main chat is chats[0]", NovaPanelLogic.mainChatId(chats) == "c1")
        check(
            "side chats are the rest, newest first",
            NovaPanelLogic.sideChats(chats).map { it.optString("id") } == listOf("c3", "c2")
        )
        check(
            "a lone main chat has no side chats",
            NovaPanelLogic.sideChats(JSONArray().put(JSONObject().put("id", "only"))).isEmpty() &&
                NovaPanelLogic.mainChatId(JSONArray()) == ""
        )

        // vc74 (R-5): the Spaces CRUD block that stood here is
        // RETIRED — Spaces and NovaPanelLogic's Spaces CRUD are
        // deleted (charter item 2).

        // ---------- NovaChat panel operations (real store) ----------
        val dir = File(args[0])
        dir.mkdirs()
        File(dir, "nova_store").mkdirs()
        NovaStore.init(dir)
        val main = NovaChat.newChat()
        val sideA = NovaChat.newChat()
        val sideB = NovaChat.newChat()
        // newChat appends and activates; restore the main chat as
        // active so the delete-active case below is the side one.
        NovaChat.switchChat(main.optString("id"))
        check(
            "store chats follow the same main/side rule",
            NovaPanelLogic.mainChatId(NovaChat.chats()) == main.optString("id") &&
                NovaPanelLogic.sideChats(NovaChat.chats()).map { it.optString("id") } ==
                listOf(sideB.optString("id"), sideA.optString("id"))
        )
        check(
            "renameChat renames and refuses blank/unknown",
            NovaChat.renameChat(sideA.optString("id"), "Renamed side") &&
                NovaChat.chatById(sideA.optString("id"))?.optString("title") == "Renamed side" &&
                !NovaChat.renameChat(sideA.optString("id"), "  ") &&
                !NovaChat.renameChat("nope", "X")
        )
        check(
            "deleteChat removes a side chat; active id untouched",
            NovaChat.deleteChat(sideB.optString("id")) && NovaChat.chatById(sideB.optString("id")) == null &&
                NovaStore.store().optString("activeChatId") == main.optString("id") &&
                !NovaChat.deleteChat("nope")
        )
        NovaChat.switchChat(sideA.optString("id"))
        check(
            "deleting the active chat re-points active to the first remaining",
            NovaChat.deleteChat(sideA.optString("id")) &&
                NovaStore.store().optString("activeChatId") == main.optString("id")
        )

        if (failures == 0) {
            println("PANEL FIXTURE: ALL PASS")
        } else {
            println("PANEL FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
