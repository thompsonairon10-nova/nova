package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Vc94BranchFixture — host proof for vc94 Order 11 AS
 * CORRECTED (owner 2026-11-19 07:46 EST, corrected 07:49
 * EST by his screenshot of the shipped app): Branch
 * already lives in the chat screen's top-right Open menu
 * (NovaChatExport — Share / Download / Branch); the
 * correction changes WHAT it carries. The owner's words
 * are the spec: "it branches off to a new chat ..so it
 * will bring over the last message over."
 *
 * Behavioural, over the real store + the shipped
 * NovaChatExport.branchChat():
 *  (a) branching a three-message chat produces a branch
 *      whose thread contains EXACTLY ONE message — the
 *      source's last (kind + text), deep-copied;
 *  (b) the branch is titled "<original> (branch)", is a
 *      new chat in the list, and is the ACTIVE chat
 *      afterwards;
 *  (c) the source chat is byte-untouched;
 *  (d) an empty source branches to an empty new chat.
 * Wiring (source): branchChat no longer copies the whole
 * history array.
 *
 * RIDER RE-PIN (owner rider 2026-11-21): the Open menu's
 * Branch row — this machinery's only UI door — is REMOVED
 * entire by the rider (the SOUL.md row stands in its
 * place; the menu's three rows are pinned in their new
 * form by Vc88OpenMenuFixture). The branch machinery
 * stands door-less and its seam behaviour (a)–(d) is
 * unchanged, so those legs stand verbatim; a new wiring
 * leg below pins the door's absence.
 *
 * What this does NOT prove: the menu as rendered on his
 * phone — his tap is the device gate.
 *
 * Usage: Vc94BranchFixture <tempdir> <treeRoot>
 */
object Vc94BranchFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0])
        val treeRoot = File(args[1])
        NovaStore.initForAccount(File(tmp, "acct"), "acct")

        // ---------- seed a three-message chat ----------
        val src = NovaChat.newChat()
        NovaChat.renameChat(src.getString("id"), "Branch source")
        NovaChat.appendMessage("user", "first message")
        NovaChat.appendMessage("nova", "second message")
        NovaChat.appendMessage("user", "third — the last one")
        val srcId = src.getString("id")
        val srcBefore = NovaChat.chatById(srcId)!!.getJSONArray("messages").toString()
        val srcLast = NovaChat.chatById(srcId)!!.getJSONArray("messages").getJSONObject(2)
        val chatsBefore = NovaChat.chats().length()

        // ---------- (a)+(b) the branch ----------
        val branch = NovaChatExport.branchChat()
        val bMsgs = branch.getJSONArray("messages")
        check("(a) the branch carries exactly ONE message", bMsgs.length() == 1)
        check(
            "(a) the carried message is the source's LAST — kind and text",
            bMsgs.length() == 1 &&
                bMsgs.getJSONObject(0).optString("kind") == "user" &&
                bMsgs.getJSONObject(0).optString("text") == "third — the last one"
        )
        check(
            "(a) the carried message is a deep copy, not the source's own object",
            bMsgs.length() == 1 && bMsgs.getJSONObject(0) !== srcLast
        )
        check(
            "(b) the branch title keeps the shipped \"(branch)\" behaviour",
            branch.optString("title") == "Branch source (branch)"
        )
        check(
            "(b) the branch is a NEW chat in the list",
            NovaChat.chats().length() == chatsBefore + 1 && branch.getString("id") != srcId
        )
        check(
            "(b) the branch is the ACTIVE chat afterwards",
            NovaChat.activeChat().getString("id") == branch.getString("id")
        )

        // ---------- (c) the source is untouched ----------
        check(
            "(c) the source chat's thread is byte-untouched",
            NovaChat.chatById(srcId)!!.getJSONArray("messages").toString() == srcBefore
        )

        // ---------- (d) empty source ----------
        NovaChat.newChat()
        val emptyBranch = NovaChatExport.branchChat()
        check(
            "(d) an empty source branches to an empty new chat",
            emptyBranch.getJSONArray("messages").length() == 0
        )

        // ---------- wiring ----------
        val exportSrc = File(treeRoot, "project/src/com/nova/agent/NovaChatExport.kt")
            .takeIf { it.isFile }?.readText() ?: ""
        check(
            "wiring: branchChat no longer copies the whole history array",
            exportSrc.contains("fun branchChat()") &&
                !exportSrc.contains("JSONArray(msgsJson)") &&
                exportSrc.contains("carried.put(JSONObject(last.toString()))")
        )
        val rowsStart = exportSrc.indexOf("fun buildOpenMenuRows")
        val rowsEnd = exportSrc.indexOf("fun showFormatChoices")
        val menuRows = if (rowsStart >= 0 && rowsEnd > rowsStart) exportSrc.substring(rowsStart, rowsEnd) else ""
        check(
            "wiring (rider 2026-11-21): the Open menu carries NO Branch row and never calls branchAndNote — the machinery stands door-less",
            menuRows.isNotEmpty() && !menuRows.contains("\"Branch\"") && !menuRows.contains("branchAndNote()")
        )

        println("Vc94BranchFixture: $failures FAILURES")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
