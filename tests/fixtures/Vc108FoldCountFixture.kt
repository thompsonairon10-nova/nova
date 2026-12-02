package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Vc108FoldCountFixture — host proof for the vc108 OWNER
 * RIDER (2026-11-19 22:47 EST): THE 30-MESSAGE FOLD.
 *
 * A carried-messages compaction trigger joins the token-
 * fraction trigger at the ONE fold decision
 * (NovaChat.autoCompactIfNeeded): when a chat's carried
 * history reaches 30 messages, the fold runs — whichever
 * trigger fires first. The fold itself is the existing
 * machinery, unchanged.
 *
 * Pins:
 *  (a) The counter's predicate: carriedCountOf mirrors
 *      carriedTokensOf exactly (kind "user" / kind "nova" /
 *      compactBrief == true) — plain notes, the finished
 *      compaction lines, the compacting element, the
 *      converted-chat summary note (kind "note",
 *      chatSummary == true) and every other stored shape
 *      historyMessages drops are NOT counted; the stored
 *      length over-counts and is not the count; a brief
 *      riding a user kind counts once, never twice; the
 *      counted set is the same set carriedTokensOf prices.
 *  (b) The count against historyMessages: over a stored
 *      array of carried shapes + dropped shapes, the count
 *      is historyMessages' length + 1 — the just-added
 *      message historyMessages excludes is in the stored
 *      array the fold will cut, so it counts (REVERIFY §3.3).
 *  (c) The pure decision: 29 carried → no fold; 30 carried
 *      → fold; an anchor past the token threshold folds at
 *      any count; at exactly the threshold with 29, no fold.
 *  (d) Integration, 29: a 29-carried-message chat of short
 *      messages on a huge window does NOT fold (messages
 *      byte-identical, no finished line, no brief).
 *  (e) Integration, 30: a 30-carried-message chat of short
 *      messages folds on the COUNT leg alone (its anchor
 *      sits far under the token threshold) — exactly one
 *      finished line (Compact #1, folded 16 of 30), the
 *      brief in the chat, head + tail live, middle gone.
 *  (f) Token trigger first: a short-but-huge history
 *      (11 carried messages, anchor past the threshold)
 *      folds on TOKENS below 30 messages.
 *  (g) The count leg inherits the failure discipline: a
 *      30-carried chat inside its persisted cooldown does
 *      NOT fold.
 *  (h) Compact / Clear unchanged: their entry points and
 *      behaviour stand (manual compact folds a small chat;
 *      clear empties only its own chat; both refuse an
 *      unknown / empty chat), and Rider 3's frozen 35%
 *      preparation form is untouched.
 *  (i) The hygiene backstop is NOT given the count leg:
 *      hygieneNeeded's body holds no count reference and
 *      its 85% threshold stands — it is a distinct
 *      pre-message hygiene decision, not the fold decision.
 *  HARD LINE throughout: the long-term memory store is
 *  byte-identical before/after every action.
 *
 * Usage: Vc108FoldCountFixture <tempdir> <treeRoot>
 */
object Vc108FoldCountFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    private fun msg(kind: String, text: String): JSONObject = JSONObject()
        .put("id", novaNewId())
        .put("kind", kind)
        .put("text", text)
        .put("ts", System.currentTimeMillis())

    private fun filler(marker: String, chars: Int): String {
        val head = "$marker "
        return head + "x".repeat(maxOf(0, chars - head.length))
    }

    private fun threadText(c: JSONObject): String {
        val sb = StringBuilder()
        val msgs = c.optJSONArray("messages") ?: return ""
        for (i in 0 until msgs.length()) sb.append(msgs.optJSONObject(i)?.optString("text", "") ?: "").append('\n')
        return sb.toString()
    }

    private fun finishedLines(c: JSONObject): List<String> {
        val out = ArrayList<String>()
        val msgs = c.optJSONArray("messages") ?: return out
        for (i in 0 until msgs.length()) {
            val t = msgs.optJSONObject(i)?.optString("text", "") ?: ""
            if (t.startsWith("Compacted this chat")) out.add(t)
        }
        return out
    }

    private fun hasBrief(c: JSONObject): Boolean {
        val msgs = c.optJSONArray("messages") ?: return false
        for (i in 0 until msgs.length()) {
            if (msgs.optJSONObject(i)?.optBoolean("compactBrief") == true) return true
        }
        return false
    }

    private fun setActive(id: String) {
        NovaStore.store().put("activeChatId", id)
        NovaStore.saveNow()
    }

    /** Alternating short user/nova pairs, [pairs] of them. */
    private fun shortPairs(pairs: Int, tag: String): JSONArray {
        val msgs = JSONArray()
        for (k in 1..pairs) {
            msgs.put(msg("user", "$tag$k question, kept short."))
            msgs.put(msg("nova", "$tag$k answer, kept short."))
        }
        return msgs
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(if (args.size >= 2) args[1] else args[0])
        val srcDir = File(root, "project/src/com/nova/agent")
        check("fixture: src tree exists at project/src/com/nova/agent/", srcDir.isDirectory)
        if (!srcDir.isDirectory) {
            println("Vc108FoldCountFixture: $failures FAILURES of $checks checks")
            kotlin.system.exitProcess(1)
        }
        val chatSrc = File(srcDir, "NovaChat.kt").readText()

        // ---------- (a) the counter's predicate ----------
        val briefText = "4 messages folded (2 his, 2 hers)\nBRIEF-TEXT"
        val synth = JSONArray()
            .put(msg("user", "u1"))
            .put(msg("nova", "n1"))
            .put(msg("note", "a plain note in the thread"))
            .put(msg("note", "Summary of this chat — the converted summary").put("chatSummary", true))
            .put(msg("note", briefText).put("compactBrief", true))
            .put(msg("note", "Compacting this chat — folding 2 of 9 messages into a brief…").put("compactingNote", true))
            .put(msg("user", "u2"))
            .put(msg("system", "a stored shape of another kind"))
            .put(msg("nova", "n2"))
            .put(msg("note", "Compacted this chat (Compact #1) — folded 4 of 9 messages into a brief; the finished line"))
            .put(JSONObject().put("id", "kindless").put("text", "no kind at all").put("ts", 7L))
            .put("a non-object entry")
        check(
            "(a) the synthetic array counts exactly: user/nova/brief only (5 of 12 stored entries)",
            synth.length() == 12 && NovaChat.carriedCountOf(synth) == 5
        )
        check(
            "(a) the stored length over-counts — it is not the carried count",
            NovaChat.carriedCountOf(synth) != synth.length()
        )
        val countedTexts = listOf("u1", "n1", briefText, "u2", "n2")
        val expectedTokens = countedTexts.sumOf { NovaContextWindow.estimateTokens(it) + 4L }
        check(
            "(a) the counted set is the same set carriedTokensOf prices (token parity over the synthetic array)",
            NovaChat.carriedTokensOf(synth) == expectedTokens
        )
        val briefOnUser = JSONArray()
            .put(msg("user", "a brief riding a user kind").put("compactBrief", true))
            .put(msg("nova", "n"))
        check(
            "(a) a compactBrief on a carried kind counts once, never twice",
            NovaChat.carriedCountOf(briefOnUser) == 2
        )
        check(
            "(a) an empty array counts zero",
            NovaChat.carriedCountOf(JSONArray()) == 0
        )

        // ---------- store setup + the memory sentinel ----------
        val tmp = File(args[0], "vc108foldcount").apply { mkdirs() }
        NovaStore.initForAccount(File(tmp, "acct"), "acct")
        NovaStore.store().put(
            "memories", JSONArray().put(
                JSONObject().put("id", "sentinel").put("text", "MEMORY SENTINEL — untouched by chat actions").put("ts", 42L)
            )
        )
        NovaStore.saveNow()
        fun memoriesStr(): String = NovaStore.store().optJSONArray("memories")?.toString() ?: "<none>"
        val memBefore = memoriesStr()

        // ---------- (b) the count against historyMessages ----------
        val histChat = NovaChat.newChat()
        val histId = histChat.optString("id")
        val histMsgs = JSONArray()
            .put(msg("user", "H1 question"))
            .put(msg("nova", "H1 answer"))
            .put(msg("note", briefText).put("compactBrief", true))
            .put(msg("note", "a plain note historyMessages drops"))
            .put(msg("user", "the current question"))
        histChat.put("messages", histMsgs)
        NovaStore.saveNow()
        setActive(histId)
        check(
            "(b) count = historyMessages + 1 (the just-added message counts toward the 30; dropped notes count for neither)",
            NovaChat.carriedCountOf(histMsgs) == 4 &&
                NovaChat.historyMessages().length() == 3 &&
                NovaChat.carriedCountOf(histMsgs) == NovaChat.historyMessages().length() + 1
        )

        // ---------- (c) the pure decision ----------
        check(
            "(c) the trigger constant is the rider's 30",
            NovaChat.CARRIED_FOLD_MESSAGE_COUNT == 30
        )
        check(
            "(c) 29 carried, anchor under threshold → no fold; 30 carried → fold; 31 → fold",
            !NovaChat.carriedFoldDue(100L, 1_500L, 29) &&
                NovaChat.carriedFoldDue(100L, 1_500L, 30) &&
                NovaChat.carriedFoldDue(100L, 1_500L, 31)
        )
        check(
            "(c) token leg: an anchor past the threshold folds at any count; at exactly the threshold with 29, no fold",
            NovaChat.carriedFoldDue(1_501L, 1_500L, 3) &&
                !NovaChat.carriedFoldDue(1_500L, 1_500L, 29)
        )
        check(
            "(c) source pin: the decision joins at autoCompactIfNeeded through the pure decision + the counter",
            chatSrc.contains("val carriedCount = c.optJSONArray(\"messages\")?.let { carriedCountOf(it) } ?: 0") &&
                chatSrc.contains("if (!carriedFoldDue(anchor, compactThreshold(window, model), carriedCount))")
        )

        // ---------- (d) integration: 29 carried, no fold ----------
        val chat29 = NovaChat.newChat()
        val chat29Id = chat29.optString("id")
        val msgs29 = shortPairs(14, "C29-")
        msgs29.put(msg("user", "the current question"))
        chat29.put("messages", msgs29)
        NovaStore.saveNow()
        setActive(chat29Id)
        val msgs29Before = NovaChat.chatById(chat29Id)!!.optJSONArray("messages").toString()
        check(
            "(d) precondition: the chat carries exactly 29 messages",
            NovaChat.carriedCountOf(NovaChat.chatById(chat29Id)!!.optJSONArray("messages")!!) == 29
        )
        check(
            "(d) 29 carried messages on a huge window → NO fold (stored messages byte-identical, no finished line, no brief)",
            !NovaChat.autoCompactIfNeeded(1_000_000, false) &&
                NovaChat.chatById(chat29Id)!!.optJSONArray("messages").toString() == msgs29Before &&
                finishedLines(NovaChat.chatById(chat29Id)!!).isEmpty() &&
                !hasBrief(NovaChat.chatById(chat29Id)!!)
        )

        // ---------- (e) integration: 30 carried, count fold ----------
        val chat30 = NovaChat.newChat()
        val chat30Id = chat30.optString("id")
        chat30.put("messages", shortPairs(15, "C30-"))
        NovaStore.saveNow()
        setActive(chat30Id)
        val c30Before = NovaChat.chatById(chat30Id)!!
        val anchor30 = NovaChat.usageAnchor(c30Before)
        val threshold30 = NovaChat.compactThreshold(NovaChat.autoCompactWindow(1_000_000, false))
        check(
            "(e) precondition: 30 carried, and the token leg does NOT fire (anchor far under the threshold — the count leg alone must fold)",
            NovaChat.carriedCountOf(c30Before.optJSONArray("messages")!!) == 30 && anchor30 <= threshold30
        )
        NovaChat.compactSummarizer = { "COUNT-SUMMARY: the folded middle, deterministically." }
        check(
            "(e) 30 carried messages → the fold runs",
            NovaChat.autoCompactIfNeeded(1_000_000, false)
        )
        val c30 = NovaChat.chatById(chat30Id)!!
        check(
            "(e) exactly one finished line, carrying Compact #1 and folded 16 of 30; the brief is in the chat with the summary",
            finishedLines(c30).size == 1 && finishedLines(c30)[0].contains("(Compact #1)") &&
                finishedLines(c30)[0].contains("folded 16 of 30") &&
                hasBrief(c30) && threadText(c30).contains("COUNT-SUMMARY")
        )
        check(
            "(e) the fold is the existing machinery: head (C30-1/C30-2) + tail (C30-15) stay live, the middle (C30-5) is folded away, carried count drops under 30",
            threadText(c30).contains("C30-1") && threadText(c30).contains("C30-2") &&
                threadText(c30).contains("C30-15") && !threadText(c30).contains("C30-5") &&
                NovaChat.carriedCountOf(c30.optJSONArray("messages")!!) < 30
        )
        check("(e) HARD LINE: the memory store is byte-identical after the count fold", memoriesStr() == memBefore)

        // ---------- (f) token trigger fires first, below 30 ----------
        val chatTok = NovaChat.newChat()
        val chatTokId = chatTok.optString("id")
        val tokMsgs = JSONArray()
        for (k in 1..5) {
            tokMsgs.put(msg("user", filler("TOK$k question", 1300)))
            tokMsgs.put(msg("nova", "TOK$k answer, kept short."))
        }
        tokMsgs.put(msg("user", "the current question"))
        chatTok.put("messages", tokMsgs)
        NovaStore.saveNow()
        setActive(chatTokId)
        val cTokBefore = NovaChat.chatById(chatTokId)!!
        val anchorTok = NovaChat.usageAnchor(cTokBefore)
        val thresholdTok = NovaChat.compactThreshold(NovaChat.autoCompactWindow(2_000, false))
        check(
            "(f) precondition: only 11 carried messages, but the anchor is past the token threshold",
            NovaChat.carriedCountOf(cTokBefore.optJSONArray("messages")!!) == 11 &&
                anchorTok > thresholdTok
        )
        NovaChat.compactSummarizer = { "TOKEN-SUMMARY: the folded middle, deterministically." }
        check(
            "(f) the short-but-huge history folds on TOKENS below 30 messages (exactly one finished line)",
            NovaChat.autoCompactIfNeeded(2_000, false) &&
                finishedLines(NovaChat.chatById(chatTokId)!!).size == 1 &&
                threadText(NovaChat.chatById(chatTokId)!!).contains("TOKEN-SUMMARY")
        )
        NovaChat.compactSummarizer = null

        // ---------- (g) the cooldown gates a count fold ----------
        val chatCool = NovaChat.newChat()
        val chatCoolId = chatCool.optString("id")
        chatCool.put("messages", shortPairs(15, "COOL-"))
        chatCool.put("compactCooldownUntil", System.currentTimeMillis() + 60_000L)
        NovaStore.saveNow()
        setActive(chatCoolId)
        val coolBefore = NovaChat.chatById(chatCoolId)!!.optJSONArray("messages").toString()
        check(
            "(g) a 30-carried chat inside its persisted cooldown does NOT fold (the count leg sits after the cooldown gate)",
            !NovaChat.autoCompactIfNeeded(1_000_000, false) &&
                NovaChat.chatById(chatCoolId)!!.optJSONArray("messages").toString() == coolBefore &&
                finishedLines(NovaChat.chatById(chatCoolId)!!).isEmpty()
        )

        // ---------- (h) Compact / Clear unchanged ----------
        check(
            "(h) source pins: the manual Compact entry point still runs the one compressor; Clear's entry point stands",
            chatSrc.contains("fun compactChat(id: String): Boolean") &&
                chatSrc.contains("return performCompact(c, currentLast = false)") &&
                chatSrc.contains("fun clearMessages(id: String): Boolean")
        )
        val chatMan = NovaChat.newChat()
        val chatManId = chatMan.optString("id")
        val manMsgs = JSONArray()
        for (k in 1..6) {
            manMsgs.put(msg("user", filler("MAN$k question", 480)))
            manMsgs.put(msg("nova", filler("MAN$k answer", 480)))
        }
        manMsgs.put(msg("user", "the current question"))
        chatMan.put("messages", manMsgs)
        NovaStore.saveNow()
        NovaChat.compactSummarizer = { "MANUAL-SUMMARY: the folded middle, deterministically." }
        check(
            "(h) manual Compact behaves as before: it folds the chat (brief + one finished line, Compact #1)",
            NovaChat.compactChat(chatManId) &&
                hasBrief(NovaChat.chatById(chatManId)!!) &&
                finishedLines(NovaChat.chatById(chatManId)!!).size == 1 &&
                finishedLines(NovaChat.chatById(chatManId)!!)[0].contains("(Compact #1)")
        )
        NovaChat.compactSummarizer = null
        val chatClr = NovaChat.newChat()
        val chatClrId = chatClr.optString("id")
        val clrMsgs = JSONArray()
            .put(msg("user", "CLEARME one"))
            .put(msg("nova", "CLEARME answer"))
            .put(msg("user", "CLEARME two"))
        chatClr.put("messages", clrMsgs)
        NovaStore.saveNow()
        val manCountBefore = NovaChat.chatById(chatManId)!!.optJSONArray("messages")!!.length()
        check(
            "(h) Clear behaves as before: it empties only its own chat, refuses an unknown id, and Compact then refuses the emptied chat",
            NovaChat.clearMessages(chatClrId) &&
                (NovaChat.chatById(chatClrId)?.optJSONArray("messages")?.length() ?: -1) == 0 &&
                (NovaChat.chatById(chatManId)?.optJSONArray("messages")?.length() ?: -1) == manCountBefore &&
                !NovaChat.clearMessages("no-such-chat") &&
                !NovaChat.compactChat(chatClrId)
        )
        check(
            // RE-PIN (vc140 freeze, owner order 2026-11-21
            // 12:16 EST — freeze addition A1): Rider 3's
            // preparation fraction moves 35% → 20% of the
            // window; the frozen-form pin follows the move.
            "(h) Rider 3's form as amended by vc140 A1 (preparation at 20% of the window)",
            chatSrc.contains("fun compactPrepareThreshold(windowTokens: Long): Long = windowTokens * 20 / 100") &&
                NovaChat.compactPrepareThreshold(2_000) == 400L &&
                NovaChat.compactPrepareThreshold(600_000) == 120_000L
        )
        check("(h) HARD LINE: the memory store is byte-identical after Compact/Clear", memoriesStr() == memBefore)

        // ---------- (i) the hygiene backstop: no count leg ----------
        val hygStart = chatSrc.indexOf("fun hygieneNeeded(")
        val hygEnd = if (hygStart >= 0) chatSrc.indexOf("fun compactPrepareThreshold", hygStart) else -1
        val hygBody = if (hygStart >= 0 && hygEnd > hygStart) chatSrc.substring(hygStart, hygEnd) else ""
        check(
            "(i) hygieneNeeded holds no count leg (it is the distinct 85% pre-message backstop, not the fold decision) and its threshold stands",
            hygBody.isNotEmpty() && !hygBody.contains("carriedCountOf") && !hygBody.contains("carriedFoldDue") &&
                NovaChat.hygieneThreshold(2_000) == 1700L
        )

        if (failures == 0) {
            println("VC108 FOLD COUNT FIXTURE: ALL PASS ($checks checks)")
        } else {
            println("VC108 FOLD COUNT FIXTURE: $failures FAILURES of $checks checks")
            kotlin.system.exitProcess(1)
        }
    }
}
