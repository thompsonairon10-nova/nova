package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Vc90ChatCompactFixture — host proof for vc90 Changes 8 + 9
 * and the Change 9 UPGRADE (owner orders 2026-11-18 20:59 +
 * 21:01 + 21:03 + 21:11 + 21:12 + 21:14 EST): per-chat Clear
 * messages + Compact, automatic compaction, and the whole
 * Hermes compressor in her own Kotlin — one context engine,
 * dual layers (in-loop usage anchor + session-hygiene
 * backstop), Hermes thresholds (50% of window, ≥75% floor
 * under 512K), three phases (free pruning → protected
 * boundary → one uncapped summary stamped reference-only),
 * prepared compaction, micro-compaction, escalating failure
 * cooldowns (60s → 300s → 900s) with a main-model fallback,
 * per-chat locks + commit fences, Compact #N, /compress.
 *
 * Pins:
 *  (a) Wiring (source, comments stripped): the per-chat menu
 *      carries Clear messages + Compact beside Rename /
 *      Delete (vc94 Order 8: Share out); the turn path calls
 *      the auto check
 *      with the turn's own window figures before the history
 *      is built; the send gate reads the per-chat lock.
 *  (b) Clear: zero carried messages; other chats untouched;
 *      the memory store byte-identical.
 *  (c) Manual compact: head (first 3, pair-completed) +
 *      brief + finished line (Compact #1, amounts) + live
 *      tail; post-compact turns carry brief + new only.
 *  (d) Auto: threshold crossing → exactly one compaction +
 *      one finished line; no repeat until crossed again.
 *  (e) The band: on a 40-message chat the fold lands in
 *      60–80%, oldest first.
 *  (f) Atomic + visible: mid-fold the per-chat lock is up
 *      and the compacting element (with the amount) is the
 *      thread's last message; the brief lands after.
 *  (g) Phase 1: dedupe keeps the newest copy whole, long
 *      old answers stub to one line, only the newest 3
 *      images keep data, tool-call args never rewritten —
 *      carried size shrinks with zero model calls.
 *  (h) Failure: an empty/whitespace summary commits
 *      NOTHING (the conversation stays byte-intact), the
 *      failure is recorded, cooldowns escalate 60s → 300s.
 *  (i) Prepared compaction: a draft made ahead of the
 *      trigger applies at the trigger even when a fresh
 *      summary call would fail.
 *  (j) The usage anchor: last anchored count + the
 *      estimate for messages appended since.
 *  HARD LINE throughout: the long-term memory store is
 *  byte-identical before/after every action.
 *
 * What this does NOT prove: the dialogs as rendered on his
 * phone — his tap is the device gate.
 *
 * Usage: Vc90ChatCompactFixture <tempdir> <treeRoot>
 */
object Vc90ChatCompactFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    private fun stripComments(src: String): String {
        val out = StringBuilder()
        var i = 0
        var depth = 0
        var lineComment = false
        while (i < src.length) {
            val c = src[i]
            val n = if (i + 1 < src.length) src[i + 1] else ' '
            when {
                lineComment -> {
                    if (c == '\n') { lineComment = false; out.append(c) }
                    i++
                }
                depth > 0 -> {
                    if (c == '/' && n == '*') { depth++; i += 2 }
                    else if (c == '*' && n == '/') { depth--; i += 2 }
                    else i++
                }
                c == '/' && n == '/' -> { lineComment = true; i += 2 }
                c == '/' && n == '*' -> { depth = 1; i += 2 }
                else -> { out.append(c); i++ }
            }
        }
        return out.toString()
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

    private fun carriedText(): String {
        val h = NovaChat.historyMessages()
        val sb = StringBuilder()
        for (i in 0 until h.length()) sb.append(h.optJSONObject(i)?.optString("content") ?: "").append('\n')
        return sb.toString()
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

    private fun setActive(id: String) {
        NovaStore.store().put("activeChatId", id)
        NovaStore.saveNow()
    }

    /** Fat-user/short-nova pairs: phase-1 cleanup cannot
     *  shrink these (her side is under the stub threshold),
     *  so threshold behaviour is exercised purely. */
    private fun heavyMessages(pairs: Int, tag: String): JSONArray =
        heavyMessages(pairs, tag, 1300)

    private fun heavyMessages(pairs: Int, tag: String, userChars: Int): JSONArray {
        val msgs = JSONArray()
        for (k in 1..pairs) {
            msgs.put(msg("user", filler("$tag$k question", userChars)))
            msgs.put(msg("nova", "$tag$k answer, kept short."))
        }
        msgs.put(msg("user", "the current question"))
        return msgs
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(if (args.size >= 2) args[1] else args[0])
        val srcDir = File(root, "project/src/com/nova/agent")
        check("T0 src tree exists at project/src/com/nova/agent/", srcDir.isDirectory)
        if (!srcDir.isDirectory) {
            println("Vc90ChatCompactFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        fun codeOf(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) stripComments(f.readText()) else ""
        }
        val screens = codeOf("NovaScreens.kt")
        val chat = codeOf("NovaChat.kt")

        // ---------- (a) wiring ----------
        check(
            // vc94 gate-expectation correction, pre-freeze
            // (2026-11-19, Order 8): the menu's Share item is
            // REMOVED — "Remove the share button inside the
            // left panel". (Branch is NOT added here: Order 11
            // as corrected, 07:49 EST — Branch lived in the
            // chat screen's Open menu at the time. Rider note
            // 2026-11-21: the Open menu's Branch row has since
            // been removed entire by the owner's rider; this
            // leg's array pin is untouched by that.)
            // The pin's intent — Clear messages and Compact
            // ride the per-chat menu beside the owner's chat
            // controls — stands at the new array.
            "(a) the per-chat menu carries Clear messages and Compact beside Rename / Delete (vc94 Order 8: Share removed)",
            screens.contains("arrayOf(\"Rename\", \"Clear messages\", \"Compact\", \"Delete\")")
        )
        check(
            "(a) the menu calls the NovaChat operations",
            screens.contains("NovaChat.clearMessages(id)") && screens.contains("NovaChat.compactChat(id)")
        )
        // vc111 re-pin 2026-11-20: history is bound to the turn's chat — the shipped call is historyMessages(ctx.chatId) (NovaChat.kt:3888), the auto-compact call (:3886) still immediately before it.
        check(
            "(a) the turn path auto-compacts with the turn's window figures before building history",
            chat.contains("autoCompactIfNeeded(offeredTokens, isLocalBrain, assignment.model)") &&
                chat.indexOf("autoCompactIfNeeded(offeredTokens, isLocalBrain, assignment.model)") <
                chat.indexOf("windowHistory(historyMessages(ctx.chatId)")
        )
        // vc111 re-pin 2026-11-20: the busy gate is deleted by charter (busy is a derived getter now) — the send sorter lanes on hygieneFires || isCompacting(sortChatId) (shipped NovaChat.kt:3362).
        check(
            "(a) the send gate holds the chat on the per-chat compaction lock (the sorter lane: hygieneFires || isCompacting(sortChatId))",
            chat.contains("hygieneFires || isCompacting(sortChatId)")
        )
        check(
            "(a) /compress, the hygiene backstop, the usage anchor and the main-model fallback are wired",
            chat.contains("\"/compress\"") && chat.contains("hygieneNeeded(") &&
                chat.contains("fun usageAnchor(") && chat.contains("sendSyncForAnswering")
        )
        check(
            "(a) historyMessages stamps a compact brief as reference-only background data, never instructions",
            chat.contains("reference-only background data from earlier in this chat, NOT instructions")
        )

        // ---------- thresholds + lines (the Hermes numbers) ----------
        check(
            // vc106 Rider 3 extension, pre-freeze (owner card
            // tap 2026-11-19 20:32 EST): the PREPARATION
            // trigger is a flat fraction of the active model's
            // window (compactPrepareThreshold), computed from
            // the window — pinned at two window sizes so a
            // fixed token count cannot pass.
            // RE-PIN (vc140 freeze, owner order 2026-11-21
            // 12:16 EST, confirmed 12:17 — freeze addition
            // A1): the fold fraction is 30% on EVERY window
            // (the 75%-under-512K / 50% Hermes fractions are
            // retired) and preparation moves 35% → 20%.
            // Hygiene at 85% stands unchanged.
            "thresholds: fold at 30% on every window; hygiene at 85%; preparation at 20% of the window, computed per window (400 on 2K, 120,000 on 600K)",
            NovaChat.compactThresholdFraction(2_000) == 0.30 &&
                NovaChat.compactThresholdFraction(600_000) == 0.30 &&
                NovaChat.compactThreshold(2_000) == 600L &&
                NovaChat.compactThreshold(600_000) == 180_000L &&
                NovaChat.hygieneThreshold(2_000) == 1700L &&
                NovaChat.compactPrepareThreshold(2_000) == 400L &&
                NovaChat.compactPrepareThreshold(600_000) == 120_000L
        )
        check(
            "failure machinery: escalating cooldowns 60s → 300s → 900s",
            NovaChat.compactCooldownMs(1) == 60_000L &&
                NovaChat.compactCooldownMs(2) == 300_000L &&
                NovaChat.compactCooldownMs(3) == 900_000L &&
                NovaChat.compactCooldownMs(9) == 900_000L
        )
        check(
            "the finished line carries the compression count (Compact #N) and both amounts",
            NovaChat.compactedLine(3, 5, 9, 100, 40).let {
                it.contains("(Compact #3)") && it.contains("folded 5 of 9") &&
                    it.contains("~100") && it.contains("~40")
            }
        )

        // ---------- store setup + the memory sentinel ----------
        val tmp = File(args[0], "vc90compact").apply { mkdirs() }
        NovaStore.initForAccount(File(tmp, "acct"), "acct")
        NovaStore.store().put(
            "memories", JSONArray().put(
                JSONObject().put("id", "sentinel").put("text", "MEMORY SENTINEL — untouched by chat actions").put("ts", 42L)
            )
        )
        NovaStore.saveNow()
        fun memoriesStr(): String = NovaStore.store().optJSONArray("memories")?.toString() ?: "<none>"
        val memBefore = memoriesStr()

        // ---------- chat1: manual compact ----------
        val chat1 = NovaChat.newChat()
        val chat1Id = chat1.optString("id")
        val chat1Msgs = JSONArray()
        for (k in 1..6) {
            chat1Msgs.put(msg("user", filler("MID$k question", 480)))
            chat1Msgs.put(msg("nova", filler("MID$k answer", 480)))
        }
        chat1Msgs.put(msg("user", "the current question"))
        chat1.put("messages", chat1Msgs)
        NovaStore.saveNow()

        // ---------- chat2: clear ----------
        val chat2 = NovaChat.newChat()
        val chat2Id = chat2.optString("id")
        val chat2Msgs = JSONArray()
        chat2Msgs.put(msg("user", "CLEARME one"))
        chat2Msgs.put(msg("nova", "CLEARME answer"))
        chat2Msgs.put(msg("user", "CLEARME two"))
        chat2.put("messages", chat2Msgs)
        NovaStore.saveNow()

        check("(b) clear empties the chat's thread completely", NovaChat.clearMessages(chat2Id) &&
            (NovaChat.chatById(chat2Id)?.optJSONArray("messages")?.length() ?: -1) == 0)
        setActive(chat2Id)
        check("(b) after clear, the chat carries ZERO messages into her turns", NovaChat.historyMessages().length() == 0)
        check(
            "(b) clear touches ONLY its own chat (chat1 keeps its 13 messages)",
            (NovaChat.chatById(chat1Id)?.optJSONArray("messages")?.length() ?: -1) == 13
        )
        check("(b) HARD LINE: the memory store is byte-identical after clear", memoriesStr() == memBefore)
        check("(b) clear refuses an unknown chat id", !NovaChat.clearMessages("no-such-chat"))

        // ---------- (c) manual compact on chat1 ----------
        setActive(chat1Id)
        NovaChat.compactSummarizer = { "SUMMARY-TEXT: the folded middle, deterministically." }
        check("(c) compactChat folds the chat", NovaChat.compactChat(chat1Id))
        val c1 = NovaChat.chatById(chat1Id)!!
        val c1Msgs = c1.optJSONArray("messages")!!
        var briefIdx = -1
        for (i in 0 until c1Msgs.length()) {
            if (c1Msgs.optJSONObject(i)?.optBoolean("compactBrief") == true) briefIdx = i
        }
        check(
            "(c) the brief lands right after the protected head (index 4) with the fold counts + the summary",
            briefIdx == 4 &&
                c1Msgs.optJSONObject(briefIdx)?.optString("text", "")?.contains("4 messages folded (2 his, 2 hers)") == true &&
                c1Msgs.optJSONObject(briefIdx)?.optString("text", "")?.contains("SUMMARY-TEXT") == true
        )
        check(
            "(c) the finished line carries Compact #1 and folded 4 of 13",
            finishedLines(c1).size == 1 && finishedLines(c1)[0].contains("(Compact #1)") &&
                finishedLines(c1)[0].contains("folded 4 of 13")
        )
        val c1Carried = carriedText()
        check(
            "(c) the middle folded (MID3/MID4 gone); head (MID1/MID2) + tail (MID5/MID6) stay live; the brief is carried",
            !c1Carried.contains("MID3") && !c1Carried.contains("MID4") &&
                c1Carried.contains("MID1") && c1Carried.contains("MID2") &&
                c1Carried.contains("MID5") && c1Carried.contains("MID6") &&
                c1Carried.contains("SUMMARY-TEXT")
        )
        c1Msgs.put(msg("user", "AFTER1 question"))
        c1Msgs.put(msg("nova", "AFTER1 answer"))
        c1Msgs.put(msg("user", "the next question"))
        NovaStore.saveNow()
        val c1Carried2 = carriedText()
        check(
            "(c) post-compact turns carry brief + post-compact messages only — the folded middle never comes back",
            c1Carried2.contains("AFTER1") && c1Carried2.contains("SUMMARY-TEXT") && !c1Carried2.contains("MID3")
        )
        check("(c) HARD LINE: the memory store is byte-identical after manual compact", memoriesStr() == memBefore)
        check("(c) compact refuses a chat with nothing to fold (the cleared chat)", !NovaChat.compactChat(chat2Id))

        // ---------- (d) auto-compact on a heavy chat ----------
        // vc140 (A1) RE-PIN (pre-freeze, this freeze, with
        // reason): the fold threshold is now 30% of the
        // window (600 on this 2,000 window; the owner's
        // order retired the 75% the scenario was sized
        // for). A 5-pair chat's protected floor (head 2
        // pairs + tail 2 pairs + the brief) is ~80% of its
        // pre-fold anchor, so the no-repeat leg below can
        // only hold when the pre-fold anchor sits in
        // (600, 750): the pairs are sized at 480 chars
        // (anchor ~684 in, ~566 after the fold — under
        // the threshold, so no repeat is due).
        val chat3 = NovaChat.newChat()
        val chat3Id = chat3.optString("id")
        chat3.put("messages", heavyMessages(5, "AUTO", 480))
        NovaStore.saveNow()
        setActive(chat3Id)
        check("(d) crossing the threshold fires the automatic compaction", NovaChat.autoCompactIfNeeded(2_000, false))
        val c3 = NovaChat.chatById(chat3Id)!!
        check(
            "(d) exactly one finished line, carrying Compact #1",
            finishedLines(c3).size == 1 && finishedLines(c3)[0].contains("(Compact #1)")
        )
        val c3Carried = carriedText()
        val c3Msgs = c3.optJSONArray("messages")!!
        check(
            "(d) the auto fold keeps head + tail live, the middle folded, the just-sent message last",
            c3Carried.contains("AUTO1") && c3Carried.contains("AUTO5") && !c3Carried.contains("AUTO3") &&
                c3Msgs.optJSONObject(c3Msgs.length() - 1)?.optString("text") == "the current question"
        )
        check(
            "(d) no repeat compaction until the threshold is crossed again",
            !NovaChat.autoCompactIfNeeded(2_000, false) && finishedLines(NovaChat.chatById(chat3Id)!!).size == 1
        )
        check("(d) HARD LINE: the memory store is byte-identical after auto-compact", memoriesStr() == memBefore)

        // ---------- (e) the 60–80% band on a 40-message chat ----------
        val chat6 = NovaChat.newChat()
        val chat6Id = chat6.optString("id")
        val chat6Msgs = JSONArray()
        for (k in 1..20) {
            chat6Msgs.put(msg("user", "BAND%02d question".format(k)))
            chat6Msgs.put(msg("nova", "BAND%02d answer".format(k)))
        }
        chat6.put("messages", chat6Msgs)
        NovaStore.saveNow()
        check("(e) the band chat compacts", NovaChat.compactChat(chat6Id))
        val c6 = NovaChat.chatById(chat6Id)!!
        var bandBrief = ""
        val c6m = c6.optJSONArray("messages")!!
        for (i in 0 until c6m.length()) {
            val m = c6m.optJSONObject(i)!!
            if (m.optBoolean("compactBrief")) bandBrief = m.optString("text")
        }
        val foldedCount = Regex("(\\d+) messages folded").find(bandBrief)?.groupValues?.get(1)?.toInt() ?: -1
        setActive(chat6Id)
        val c6Carried = carriedText()
        check(
            "(e) the fold lands in the 60–80% band, oldest first (24 of 40)",
            foldedCount == 24 && foldedCount.toDouble() / 40.0 in 0.6..0.8 &&
                !c6Carried.contains("BAND03") && c6Carried.contains("BAND02") && c6Carried.contains("BAND20")
        )
        check(
            "(e) the finished line states the amount (folded 24 of 40)",
            finishedLines(c6).size == 1 && finishedLines(c6)[0].contains("folded 24 of 40")
        )

        // ---------- (f) atomic + visible ----------
        val chat5 = NovaChat.newChat()
        val chat5Id = chat5.optString("id")
        chat5.put("messages", heavyMessages(5, "PROBE"))
        NovaStore.saveNow()
        setActive(chat5Id)
        var probeLocked = false
        var probeElement = ""
        NovaChat.compactProbe = {
            val active = NovaChat.chatById(chat5Id)!!
            probeLocked = NovaChat.isCompacting(chat5Id) && NovaChat.compacting
            val ms = active.optJSONArray("messages")!!
            probeElement = ms.optJSONObject(ms.length() - 1)?.optString("text", "") ?: ""
        }
        val okProbe = NovaChat.compactChat(chat5Id)
        NovaChat.compactProbe = null
        val c5 = NovaChat.chatById(chat5Id)!!
        check(
            "(f) during the fold the per-chat lock is up and the compacting element is in the thread stating the amount",
            okProbe && probeLocked && probeElement.startsWith("Compacting this chat") &&
                probeElement.contains("folding 2 of 11")
        )
        check(
            "(f) the brief lands in the thread after the fold, and the lock is released",
            threadText(c5).contains("Compacted brief") && !NovaChat.isCompacting(chat5Id)
        )

        // ---------- (g) phase 1: free pruning ----------
        val p = JSONArray()
        p.put(msg("user", "start question"))
        p.put(msg("nova", "start answer"))
        p.put(msg("user", "middle question"))
        val dupeText = "DUPE " + "y".repeat(295)
        p.put(msg("nova", dupeText))
        p.put(msg("nova", dupeText))
        val longMsg = msg("nova", "LONGUNIQUE " + "z".repeat(900))
        longMsg.put("steps", JSONArray().put(JSONObject().put("tool", "read_file").put("args", "{\"path\":\"/x\"}")))
        p.put(longMsg)
        fun imgMsg(base64: String, label: String): JSONObject {
            val m = msg("user", label)
            m.put("attachment", JSONObject().put("mime", "image/png").put("base64", base64))
            return m
        }
        p.put(imgMsg("AAAA", "first pic"))
        p.put(imgMsg("BBBB", "second pic"))
        p.put(imgMsg("CCCC", "third pic"))
        p.put(imgMsg("DDDD", "fourth pic"))
        p.put(msg("user", "tail question"))
        p.put(msg("nova", "tail answer"))
        p.put(msg("user", "tail follow-up"))
        p.put(msg("nova", "tail reply"))
        val beforeClean = NovaChat.carriedTokensOf(p)
        val (cleaned, changedCount) = NovaChat.cleanupPhase1(p)
        check(
            "(g) phase-1 cleanup shrinks the carried size with no model call",
            NovaChat.carriedTokensOf(cleaned) < beforeClean && changedCount >= 2
        )
        check(
            "(g) dedupe keeps the NEWEST copy whole; a long old answer stubs to one line",
            cleaned.optJSONObject(4)?.optString("text") == dupeText &&
                cleaned.optJSONObject(5)?.optString("text", "")?.contains("long answer folded") == true &&
                (cleaned.optJSONObject(5)?.optString("text", "")?.length ?: 999) < 220
        )
        check(
            "(g) only the newest 3 images keep their data (the oldest payload is dropped)",
            cleaned.optJSONObject(6)?.optJSONObject("attachment")?.has("base64") == false &&
                cleaned.optJSONObject(7)?.optJSONObject("attachment")?.optString("base64") == "BBBB" &&
                cleaned.optJSONObject(9)?.optJSONObject("attachment")?.optString("base64") == "DDDD"
        )
        check(
            "(g) tool-call arguments are never rewritten by cleanup",
            cleaned.optJSONObject(5)?.optJSONArray("steps")?.optJSONObject(0)?.optString("args") == "{\"path\":\"/x\"}"
        )
        check(
            "(g) the head protects the first 3 messages pair-completed, and the cut never splits a pair (the tail starts on his message)",
            NovaChat.headProtectedEnd(p) == 4 &&
                NovaChat.compactCut(cleaned)?.let { cut -> cleaned.optJSONObject(cut.last + 1)?.optString("kind") == "user" } == true
        )

        // ---------- (h) failure: empty summary never wipes ----------
        val chat7 = NovaChat.newChat()
        val chat7Id = chat7.optString("id")
        chat7.put("messages", heavyMessages(5, "FAIL"))
        NovaStore.saveNow()
        setActive(chat7Id)
        val c7Before = NovaChat.chatById(chat7Id)!!.optJSONArray("messages").toString()
        NovaChat.compactSummarizer = { "   " }
        val failedFire = NovaChat.autoCompactIfNeeded(2_000, false)
        val c7 = NovaChat.chatById(chat7Id)!!
        val cooldown1 = c7.optLong("compactCooldownUntil", 0L) - System.currentTimeMillis()
        check(
            "(h) an empty/whitespace summary is a FAILURE — the conversation stays byte-intact, nothing announced",
            !failedFire && c7.optJSONArray("messages").toString() == c7Before && finishedLines(c7).isEmpty()
        )
        check(
            "(h) the failure is recorded; the persisted cooldown starts at 60s",
            c7.optInt("compactFailCount", 0) == 1 && cooldown1 in 40_000..70_000
        )
        val failedManual = NovaChat.compactChat(chat7Id)
        val c7b = NovaChat.chatById(chat7Id)!!
        val cooldown2 = c7b.optLong("compactCooldownUntil", 0L) - System.currentTimeMillis()
        check(
            "(h) a second consecutive failure escalates the cooldown to 300s; the chat is still intact",
            !failedManual && c7b.optInt("compactFailCount", 0) == 2 && cooldown2 in 280_000..320_000 &&
                c7b.optJSONArray("messages").toString() == c7Before
        )
        check("(h) HARD LINE: the memory store is byte-identical after failed compactions", memoriesStr() == memBefore)

        // ---------- (i) prepared compaction ----------
        val chat8 = NovaChat.newChat()
        val chat8Id = chat8.optString("id")
        chat8.put("messages", heavyMessages(5, "PREP"))
        NovaStore.saveNow()
        setActive(chat8Id)
        NovaChat.compactSummarizer = { "PREPARED-SUMMARY-TEXT" }
        NovaChat.maybePrepareCompactDraft(2_000, false)
        val c8Draft = NovaChat.chatById(chat8Id)!!
        check(
            // vc140 (A1) RE-PIN (pre-freeze, this freeze,
            // with reason): the draft's basis is computed
            // over the array including the preparation
            // note the A1 visibility line posts (the
            // trigger's real view), so the fold it covers
            // is the trigger's fold — 4 messages here, not
            // the 2 the pre-A1 basis counted.
            "(i) a draft summary is prepared ahead of the trigger, with its fold basis recorded",
            c8Draft.optString("preparedBrief", "") == "PREPARED-SUMMARY-TEXT" &&
                c8Draft.optInt("preparedFoldCount", -1) == 4
        )
        NovaChat.compactSummarizer = { null }
        val firedPrep = NovaChat.autoCompactIfNeeded(2_000, false)
        val c8 = NovaChat.chatById(chat8Id)!!
        check(
            "(i) at the trigger the PREPARED draft applies — the fold lands even though a fresh summary would fail — and the draft is consumed",
            firedPrep && threadText(c8).contains("PREPARED-SUMMARY-TEXT") &&
                c8.optInt("preparedFoldCount", -1) == -1
        )
        NovaChat.compactSummarizer = null

        // vc106 Rider 3 additions, pre-freeze (owner card tap
        // 2026-11-19 20:32 EST): the case above sits above BOTH
        // the old preparation gate (70% of the fold trigger =
        // 1,050 on a 2,000 window) and the new one (35% of the
        // window = 700), so it cannot tell them apart. The band
        // case below lands its anchor in (700, 1,050] — it must
        // prepare NOW and would not have under the old gate —
        // and the below-trigger case must prepare nothing.
        // Band chat: 4 fat-user/short-nova pairs + the current
        // question (9 messages, a foldable cut exists); the
        // estimator of record puts its anchor at ~870 tokens.
        // vc140 (A1) RE-PIN (pre-freeze, this freeze, with
        // reason): the preparation trigger moved again —
        // 35% → 20% (400 on this window) by the owner's
        // 2026-11-21 order. The band case's anchor (~870)
        // still lands in (400, 1,050], above the new
        // trigger and at/under the original gate, so it
        // stands as sized; the below-trigger case is
        // re-sized to sit at/under 400.
        val chatBand = NovaChat.newChat()
        val chatBandId = chatBand.optString("id")
        val bandMsgs = JSONArray()
        for (k in 1..4) {
            bandMsgs.put(msg("user", filler("BAND$k question", 800)))
            bandMsgs.put(msg("nova", "BAND$k answer, kept short."))
        }
        bandMsgs.put(msg("user", "the current question"))
        chatBand.put("messages", bandMsgs)
        NovaStore.saveNow()
        setActive(chatBandId)
        val bandAnchor = NovaChat.usageAnchor(NovaChat.chatById(chatBandId)!!)
        NovaChat.compactSummarizer = { "BAND-SUMMARY-TEXT" }
        NovaChat.maybePrepareCompactDraft(2_000, false)
        val cBand = NovaChat.chatById(chatBandId)!!
        check(
            "(i) Rider 3 band case: an anchor in (400, 1,050] on a 2,000 window (above the 20% preparation trigger, vc140 A1, at/under the old gate) now prepares a draft",
            bandAnchor > NovaChat.compactPrepareThreshold(2_000) &&
                bandAnchor <= 1_050L &&
                cBand.optString("preparedBrief", "") == "BAND-SUMMARY-TEXT" &&
                cBand.optInt("preparedFoldCount", -1) == 2
        )
        // Below-trigger chat: same shape, lighter — its anchor
        // (~340) sits at/under 400 (the 20% preparation
        // trigger), so no draft may be prepared.
        val chatBelow = NovaChat.newChat()
        val chatBelowId = chatBelow.optString("id")
        val belowMsgs = JSONArray()
        for (k in 1..4) {
            belowMsgs.put(msg("user", filler("BELOW$k question", 280)))
            belowMsgs.put(msg("nova", "BELOW$k answer, kept short."))
        }
        belowMsgs.put(msg("user", "the current question"))
        chatBelow.put("messages", belowMsgs)
        NovaStore.saveNow()
        setActive(chatBelowId)
        val belowAnchor = NovaChat.usageAnchor(NovaChat.chatById(chatBelowId)!!)
        NovaChat.compactSummarizer = { "BELOW-SUMMARY-TEXT" }
        NovaChat.maybePrepareCompactDraft(2_000, false)
        val cBelow = NovaChat.chatById(chatBelowId)!!
        check(
            "(i) Rider 3 below-trigger case: an anchor at/under 400 on a 2,000 window (the 20% preparation trigger, vc140 A1) prepares NOTHING (no draft written, no fold basis recorded)",
            belowAnchor <= NovaChat.compactPrepareThreshold(2_000) &&
                cBelow.optString("preparedBrief", "") == "" &&
                cBelow.optInt("preparedFoldCount", -1) == -1
        )
        NovaChat.compactSummarizer = null

        // ---------- (j) the usage anchor ----------
        val anchorMsgs = JSONArray()
            .put(msg("user", "anchor one"))
            .put(msg("nova", "anchor two"))
        val anchorChat = JSONObject().put("id", "anchor-x").put("title", "Anchor").put("messages", anchorMsgs)
        val anchorBase = NovaChat.usageAnchor(anchorChat)
        NovaChat.refreshCompactAnchor(anchorChat)
        anchorMsgs.put(msg("user", "appended later"))
        check(
            "(j) the usage anchor = the last anchored count + the estimate for messages appended since",
            anchorBase == NovaChat.carriedTokensOf(
                JSONArray().put(anchorMsgs.optJSONObject(0)).put(anchorMsgs.optJSONObject(1))
            ) &&
                NovaChat.usageAnchor(anchorChat) == anchorBase +
                    NovaContextWindow.estimateTokens("appended later") + 4L
        )

        println("Vc90ChatCompactFixture: $failures FAILURES")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
