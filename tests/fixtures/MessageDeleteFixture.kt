package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * MessageDeleteFixture — host proof for the message-delete
 * fix lane (2026-11-26; owner report on build 79: "any thing
 * I delete on my chat messages its doesn't delete at all it
 * still there").
 *
 * The road modelled is the REAL one the face walks, end to
 * end on a hosted store — never the pure helpers alone
 * (DeliverFixture already pins those):
 *
 *   seed a store file with device shapes (plain his/her
 *   messages, a message with NO id field as an older build
 *   could write one, a numeric id, two messages sharing one
 *   id) -> reload the store from disk the way an app start
 *   does (switchToAccount away and back) -> the load-time
 *   identity repair (NovaMessageIds, wired into NovaStore's
 *   loads) must leave every stored message with an id that
 *   is present, non-blank and unique in its chat, the first
 *   duplicate keeping its id -> walk the face road for every
 *   actions-eligible message (row id = the stored object's
 *   "id", exactly as addMessageActionsRow reads it) into
 *   NovaChat.deleteMessage -> the TAPPED message (by text)
 *   is the one gone, the list model drops exactly its item
 *   -> save + reload: nothing resurrects.
 *
 * Then the refusal forms: a stale id and an empty id refuse
 * WITH the already-gone note standing in the chat (no
 * silent failure anywhere on the road), and a claimed turn
 * still refuses with the shipped busy note, word for word,
 * and deletes clean once the turn settles.
 *
 * On the vc171 base the repair legs fail (id-less messages
 * stay id-less across the reload and their deletes return
 * false), the duplicate leg fails (the tapped twin stays —
 * the first match goes), and the no-silence legs fail (the
 * refusals land without any note).
 *
 * Usage: MessageDeleteFixture <tempdir> <tree>
 */
object MessageDeleteFixture {
    private var passes = 0
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun texts(): List<String> {
        val msgs = NovaChat.messages()
        val out = ArrayList<String>()
        for (i in 0 until msgs.length()) out.add(msgs.optJSONObject(i)?.optString("text") ?: "<null>")
        return out
    }

    private fun idOf(text: String): String {
        val msgs = NovaChat.messages()
        for (i in 0 until msgs.length()) {
            val m = msgs.optJSONObject(i) ?: continue
            if (m.optString("text") == text) return m.optString("id")
        }
        return "<absent>"
    }

    private fun lastNoteText(): String {
        val msgs = NovaChat.messages()
        for (i in msgs.length() - 1 downTo 0) {
            val m = msgs.optJSONObject(i) ?: continue
            if (m.optString("kind") == "note") return m.optString("text")
        }
        return ""
    }

    private fun modelMessageCount(): Int {
        val msgs = NovaChat.messages()
        val snaps = ArrayList<NovaChatListModel.MsgSnap>()
        for (i in 0 until msgs.length()) {
            val m = msgs.optJSONObject(i) ?: continue
            snaps.add(NovaChatListModel.MsgSnap(m.optString("id"), 1L))
        }
        return NovaChatListModel.buildItems(
            NovaChatListModel.Input(
                chatId = NovaChat.activeChat().optString("id"),
                messages = snaps, askIds = emptyList(), mannerIds = emptyList(),
                sizeCardKey = null, turnLive = false,
                thinkingVersion = 0L, streamVersion = 0L, diffsVersion = 0L
            )
        ).count { it.kind == NovaChatListModel.Kind.MESSAGE }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        val tree = File(args[1])

        // ---------- seed: device shapes in a stored file ----------
        NovaStore.initForAccount(dir, "fxdel")
        NovaChat.newChat()
        NovaChat.appendMessage("user", "plain his")
        NovaChat.appendMessage("nova", "plain hers")
        val msgs = NovaChat.messages()
        msgs.put(JSONObject().put("kind", "user").put("text", "legacy no id").put("ts", 1L))
        msgs.put(JSONObject().put("kind", "nova").put("text", "legacy hers no id").put("ts", 2L))
        msgs.put(JSONObject().put("id", 424242).put("kind", "nova").put("text", "numeric id").put("ts", 3L))
        val dupId = "20260101000000-dupe"
        msgs.put(JSONObject().put("id", dupId).put("kind", "user").put("text", "dup first").put("ts", 4L))
        msgs.put(JSONObject().put("id", dupId).put("kind", "user").put("text", "dup second").put("ts", 5L))
        NovaStore.saveNow()
        check("seed: 7 messages stored", NovaChat.messages().length() == 7)

        // ---------- reload: the identity repair at load ----------
        NovaStore.switchToAccount(dir, "fxdel-away")
        NovaStore.switchToAccount(dir, "fxdel")
        var allHaveIds = true
        var unique = true
        val seen = HashSet<String>()
        val after = NovaChat.messages()
        for (i in 0 until after.length()) {
            val id = after.optJSONObject(i)?.optString("id") ?: ""
            if (id.isBlank()) allHaveIds = false
            if (id.isNotBlank() && !seen.add(id)) unique = false
        }
        check("R1 repair: every stored message has a non-blank id after reload", allHaveIds)
        check("R2 repair: ids unique within the chat after reload", unique)
        check("R3 repair: the first duplicate kept its id", idOf("dup first") == dupId)
        check(
            "R4 repair: the second duplicate was re-stamped, not left sharing",
            idOf("dup second").isNotBlank() && idOf("dup second") != dupId
        )
        // Stability: another away/back cycle changes nothing —
        // the repair persisted at the first load's save.
        val idsBefore = (0 until after.length()).map { after.optJSONObject(it)?.optString("id") ?: "" }
        NovaStore.switchToAccount(dir, "fxdel-away")
        NovaStore.switchToAccount(dir, "fxdel")
        val reloaded = NovaChat.messages()
        val idsAfter = (0 until reloaded.length()).map { reloaded.optJSONObject(it)?.optString("id") ?: "" }
        check("R5 repair: ids stable across a second reload (persisted, idempotent)", idsBefore == idsAfter)

        // ---------- the face road: delete every eligible message ----------
        val rows = ArrayList<Pair<String, String>>()
        val cur = NovaChat.messages()
        for (i in 0 until cur.length()) {
            val m = cur.optJSONObject(i) ?: continue
            if (!NovaChat.showsMessageActions(m.optString("kind"))) continue
            rows.add(m.optString("text") to m.optString("id"))
        }
        check("D0 road: all 7 seeded messages carry the actions row", rows.size == 7)
        var roadOk = true
        for ((text, rowId) in rows) {
            val beforeCount = NovaChat.messages().length()
            val ok = NovaChat.deleteMessage(rowId)
            val gone = !texts().contains(text)
            val dropped = NovaChat.messages().length() == beforeCount - 1
            if (!ok || !gone || !dropped) {
                roadOk = false
                println("  road miss: '$text' rowId='$rowId' ok=$ok gone=$gone dropped=$dropped")
            }
        }
        check("D1 road: every rendered message deletes, the tapped one is the one gone", roadOk)
        check("D2 road: the list model holds no message items for the emptied chat", modelMessageCount() == NovaChat.messages().length())

        // ---------- persistence: nothing resurrects ----------
        NovaStore.saveNow()
        NovaStore.switchToAccount(dir, "fxdel-away")
        NovaStore.switchToAccount(dir, "fxdel")
        val seededTexts = listOf(
            "plain his", "plain hers", "legacy no id", "legacy hers no id",
            "numeric id", "dup first", "dup second"
        )
        check(
            "P1 persistence: no deleted message returns after save + reload",
            seededTexts.none { texts().contains(it) }
        )

        // ---------- no silent failure ----------
        NovaChat.appendMessage("user", "keeper")
        val keeperId = idOf("keeper")
        val staleOk = NovaChat.deleteMessage("20990101000000-stale")
        check(
            "N1 no-silence: a stale id refuses AND the already-gone note stands in the chat",
            !staleOk && lastNoteText() == "That message is already gone from this chat."
        )
        val emptyOk = NovaChat.deleteMessage("")
        check(
            "N2 no-silence: an empty id refuses AND speaks the same note",
            !emptyOk && lastNoteText() == "That message is already gone from this chat."
        )

        // ---------- the busy refusal stands, word for word ----------
        val chatId = NovaChat.activeChat().optString("id")
        val ctx = NovaTurnRegistry.create(chatId, 0, "", TurnOrigin.OWNER, "busy probe", false, null)
        NovaTurnRegistry.markClaimed(ctx)
        val busyOk = NovaChat.deleteMessage(keeperId)
        check(
            "B1 busy: a claimed turn refuses with the shipped busy note, exact words",
            !busyOk && lastNoteText() == "I'm still working on a turn — delete that message once I've finished."
        )
        NovaTurnRegistry.markSettled(ctx)
        check(
            "B2 busy: once the turn settles the same delete lands",
            NovaChat.deleteMessage(keeperId) && !texts().contains("keeper")
        )

        // ---------- the published-file rule stands (source pin) ----------
        val chatSrc = File(tree, "project/src/com/nova/agent/NovaChat.kt").readText()
        val bodyStart = chatSrc.indexOf("fun deleteMessage(id: String)")
        val body = if (bodyStart >= 0) {
            val rest = chatSrc.substring(bodyStart)
            val end = rest.indexOf("\n    fun ")
            if (end > 0) rest.substring(0, end) else rest
        } else ""
        check(
            "F1 file rule: deleteMessage touches no file and no attach road",
            body.isNotEmpty() && !body.contains(".delete()") && !body.contains("NovaAttach")
        )

        println("MessageDeleteFixture: $passes PASS, $failures FAIL")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
