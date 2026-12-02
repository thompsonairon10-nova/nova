package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Vc128ChatEditFixture — host proof for vc128 (she can change
 * what's inside her chat; INSPECTION-AND-DESIGN.md §7):
 *
 *  E1 store truth (edit by quote; a fresh load of the store
 *     FILE shows the new text — persistence, not paint);
 *  E2 the edits record (prevText chain whole, editedAt
 *     stamped once, by + toolCallId carried);
 *  E3 the line-diff seam (adds/dels exact, "+ "/"- "/"  "
 *     prefixes, NovaStepsView.editorRows parses the stored
 *     diff, the 400-line cap truncates lines with the
 *     explicit marker while counts stay exact);
 *  E4 targeting (quote unique / ambiguous / absent, the
 *     case-insensitive second pass, last_nova / last_user /
 *     last / nth_from_end, message_id exact) — ambiguous and
 *     absent resolutions mutate nothing;
 *  E5 refusals (note, voice-note label, unchosen option
 *     card, blank replacement, identical replacement,
 *     [[options: markup in a nova replacement, a target in
 *     a chat while it is compacting) — each refused with
 *     its reason, the store byte-unchanged;
 *  E6 a successful edit clears the chat's prepared
 *     compaction draft (all four prepared* fields);
 *  E7 summaries reconciliation (conversion derives from
 *     the edited text; the summary object carries
 *     editedMessagesRetired == 1; the journal names it);
 *  E8 export follows the record (transcriptFor renders the
 *     edited text; branchChat carries the edits array);
 *  E9 seats + budget (edit_chat_message on PLANNING /
 *     WORKING / PHONE / VOICE / LOCAL, never WORKER;
 *     ALL_TOOL_NAMES is 27 with book last and the tool at
 *     index 25 (vc129-freeze re-pin — see the E9 section); OA + Gemini
 *     declarations resolve; every seat's OA form fits
 *     TOOLS_BUDGET_CHARS; classifyToolCall against a set
 *     without it reads KNOWN_UNSENT; the LOCAL leg's
 *     on-device gate disposition — see the E9 section);
 *  E10 the step record (the executeTool branch — private,
 *     turn-bound — is pinned by source shape in the house
 *     precedent: step emitted before the edit applies, its
 *     target the seam's label, the diff fed on Edited, no
 *     adds/dels ever set, fail with the honest reason on
 *     any other outcome; plus behavioural legs over the
 *     exact seams the branch composes, driven end to end:
 *     the settled step snapshot carries the diff lines +
 *     target label, counts in its detail, settles done; a
 *     refused edit's step settles fail with the reason);
 *  E11 THE HONESTY GATE (sabotage legs: target deleted
 *     between resolution and mutation, store file made
 *     unwritable — the outcome is not Edited and its
 *     result text carries no success wording; the
 *     source-scan leg: the success sentence exists at
 *     exactly one site, inside the outcome mapping —
 *     landed as the public seam NovaChatEdit.resultTextFor,
 *     with the executor returning it verbatim and holding
 *     no success wording of its own; the post-apply
 *     re-read leg);
 *  E12 the render-model seams (editedMarker / historyLines:
 *     no edits → no marker; history carries the current
 *     text, each edit's diff, the original folded last).
 *
 * E13 (regressions) rides the battery itself: this suite is
 * registered beside ChatMsgFixture, ChatSeamsFixture, the
 * Vc105/Vc112 steps fixtures, Vc108ToolLoadingFixture
 * (updated pre-freeze for the 26th tool, reason in that
 * file) and the summaries/export fixtures.
 *
 * Driven against the design's specified seams
 * (NovaChatEdit.Target / Resolution / Diff / EditOutcome,
 * NovaChat.editMessageText). The store is a throwaway
 * NovaStore in a temp dir — the ChatMsgFixture pattern.
 *
 * Usage: Vc128ChatEditFixture <tempdir> <treeRoot>
 */
object Vc128ChatEditFixture {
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

    private fun msg(id: String, kind: String, text: String, ts: Long = System.currentTimeMillis()): JSONObject =
        JSONObject().put("id", id).put("kind", kind).put("text", text).put("ts", ts)

    private fun putMsg(id: String, kind: String, text: String): JSONObject {
        val m = msg(id, kind, text)
        NovaChat.messages().put(m)
        return m
    }

    private fun chatById(id: String): JSONObject? = NovaChat.chatById(id)

    private fun msgById(chat: JSONObject, id: String): JSONObject? {
        val arr = chat.optJSONArray("messages") ?: return null
        for (i in 0 until arr.length()) {
            val m = arr.optJSONObject(i) ?: continue
            if (m.optString("id") == id) return m
        }
        return null
    }

    private fun journalHas(kind: String, stage: String, needle: String): Boolean {
        val entries = NovaJournal.entries()
        for (i in 0 until entries.length()) {
            val e = entries.optJSONObject(i) ?: continue
            if (e.optString("kind") == kind && e.optString("stage") == stage &&
                e.optString("text").contains(needle)
            ) return true
        }
        return false
    }

    /** The store file, parsed fresh from disk — the E1/E11
     *  re-read leg's source (never the in-memory root). */
    private fun diskChat(id: String): JSONObject? {
        val disk = JSONObject(NovaStore.currentFile()!!.readText(Charsets.UTF_8))
        val chats = disk.optJSONArray("chats") ?: return null
        for (i in 0 until chats.length()) {
            val c = chats.optJSONObject(i) ?: continue
            if (c.optString("id") == id) return c
        }
        return null
    }

    private fun filler(marker: String, chars: Int): String {
        val head = "$marker "
        return head + "x".repeat(maxOf(0, chars - head.length))
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        File(dir, "nova_store").mkdirs()
        val tree = File(args[1])
        val srcDir = File(tree, "project/src/com/nova/agent")
        val chatSrc = File(srcDir, "NovaChat.kt").readText(Charsets.UTF_8)
        val editSrc = File(srcDir, "NovaChatEdit.kt").readText(Charsets.UTF_8)
        val fallbackSrc = File(srcDir, "NovaFallback.kt").readText(Charsets.UTF_8)

        NovaStore.init(dir)

        e1e2StoreTruthAndRecord()
        e3Diff()
        val chat2Id = e4Targeting()
        e5Refusals(chat2Id)
        e6PreparedDraft(chat2Id)
        e7Summaries()
        e9SeatsAndBudget()
        e10StepRecord(chat2Id, chatSrc)
        e11HonestyGate(chatSrc, editSrc)
        e12RenderSeams()
        e8ExportFollows(chat2Id)
        e9LocalGateLeg(fallbackSrc)

        println("VC128-CHATEDIT: $checks checks, $failures failures")
        if (failures > 0) {
            println("VC128-CHATEDIT: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC128-CHATEDIT FIXTURE: ALL PASS")
    }

    // ---------- E1 + E2: store truth, the record chain ----------

    private fun e1e2StoreTruthAndRecord() {
        val chat = NovaChat.newChat()
        val chatId = chat.optString("id")
        putMsg("e1-user-1", "user", "When is the meeting?")
        val hers = putMsg("e1-nova-1", "nova", "The meeting is at 3 pm, in the office.")
        val outcome = NovaChat.editMessageText(
            chatId, NovaChatEdit.Target.ByQuote("meeting is at 3 pm"),
            "The meeting is at 4 pm, in the office.", "owner", "fx-call-e1"
        )
        check("E1: an edit by quote lands — the outcome is Edited", outcome is NovaChatEdit.EditOutcome.Edited, "outcome=$outcome")
        check(
            "E1: the stored message text is the new text (messages() reads the record, not a paint layer)",
            hers.optString("text") == "The meeting is at 4 pm, in the office."
        )
        check(
            "E1: a FRESH LOAD of the store file on disk shows the new text — persistence proven (saveNow, not saveSoon)",
            diskChat(chatId)?.let { msgById(it, "e1-nova-1")?.optString("text") } == "The meeting is at 4 pm, in the office."
        )
        check(
            "E1: the edit is journalled (kind chat, stage edit, the message named)",
            journalHas("chat", "edit", "e1-nova-1")
        )
        check(
            "E1: no other field moved — id, kind and ts stand, no extra message appeared",
            hers.optString("id") == "e1-nova-1" && hers.optString("kind") == "nova" &&
                NovaChat.messages().length() == 2
        )

        // ---------- E2: the chain ----------
        val edits1 = hers.optJSONArray("edits")
        check(
            "E2: after one edit, edits[0].prevText is the ORIGINAL text, with by + toolCallId recorded",
            edits1 != null && edits1.length() == 1 &&
                edits1.optJSONObject(0)?.optString("prevText") == "The meeting is at 3 pm, in the office." &&
                edits1.optJSONObject(0)?.optString("by") == "owner" &&
                edits1.optJSONObject(0)?.optString("toolCallId") == "fx-call-e1"
        )
        check(
            "E2: the first edit's record carries its diff + exact counts (+1 -1 on the one changed line)",
            edits1?.optJSONObject(0)?.optInt("adds", -99) == 1 &&
                edits1?.optJSONObject(0)?.optInt("dels", -99) == 1 &&
                (edits1?.optJSONObject(0)?.optJSONArray("diff")?.length() ?: 0) > 0
        )
        val stampedAt = hers.optLong("editedAt", 0L)
        check("E2: editedAt is stamped by the first edit", stampedAt > 0L)
        val outcome2 = NovaChat.editMessageText(
            chatId, NovaChatEdit.Target.ById("e1-nova-1"),
            "The meeting is at 5 pm, in the office.", "self-correction", "fx-call-e2"
        )
        val edits2 = hers.optJSONArray("edits")
        check(
            "E2: after a second edit the chain is whole — edits[1].prevText is the first edit's text, the current text is the second's",
            outcome2 is NovaChatEdit.EditOutcome.Edited &&
                edits2 != null && edits2.length() == 2 &&
                edits2.optJSONObject(1)?.optString("prevText") == "The meeting is at 4 pm, in the office." &&
                edits2.optJSONObject(1)?.optString("by") == "self-correction" &&
                hers.optString("text") == "The meeting is at 5 pm, in the office."
        )
        check(
            "E2: editedAt is stamped ONCE — the second edit does not move it",
            hers.optLong("editedAt", 0L) == stampedAt
        )
        // The E12 legs read this chat's edited message later;
        // its id + chat id ride the store (chat stays listed).
        NovaStore.store().put("fx128-e12-chat", chatId)
    }

    // ---------- E3: the diff seam ----------

    private fun e3Diff() {
        val d = NovaChatEdit.lineDiff("alpha\nbeta\ngamma", "alpha\nBETA\ngamma\ndelta")
        check(
            "E3: adds/dels exact on a known pair (one line changed, one appended)",
            d.adds == 2 && d.dels == 1, "adds=${d.adds} dels=${d.dels} lines=${d.lines}"
        )
        check(
            "E3: every diff line carries its prefix, and the changed lines are the pair's own",
            d.lines.size == 5 && d.lines.all { it.startsWith("+ ") || it.startsWith("- ") || it.startsWith("  ") } &&
                d.lines.contains("- beta") && d.lines.contains("+ BETA") &&
                d.lines.contains("+ delta") && d.lines.contains("  alpha") && d.lines.contains("  gamma"),
            "lines=${d.lines}"
        )
        val same = NovaChatEdit.lineDiff("one\ntwo", "one\ntwo")
        check(
            "E3: identical texts diff to zero adds/dels, all context",
            same.adds == 0 && same.dels == 0 && same.lines.all { it.startsWith("  ") }
        )
        val grown = NovaChatEdit.lineDiff("one", "one\ntwo")
        check("E3: a pure append is +1 -0", grown.adds == 1 && grown.dels == 0, "adds=${grown.adds} dels=${grown.dels}")
        // editorRows parses the stored diff form.
        val rows = NovaStepsView.editorRows(JSONArray(d.lines))
        check(
            "E3: NovaStepsView.editorRows parses the diff (add/del/ctx kinds, text unprefixed)",
            rows.size == d.lines.size &&
                rows.any { it.kind == "add" && it.text == "BETA" } &&
                rows.any { it.kind == "del" && it.text == "beta" } &&
                rows.any { it.kind == "ctx" && it.text == "alpha" },
            "rows=$rows"
        )
        // The 400-line cap: 450 lines, every even line changed
        // (225 del + 225 add + 225 ctx = 675 diff lines).
        val oldBig = (1..450).joinToString("\n") { "line $it" }
        val newBig = (1..450).joinToString("\n") { if (it % 2 == 0) "changed $it" else "line $it" }
        val big = NovaChatEdit.lineDiff(oldBig, newBig)
        val lastLine = big.lines.lastOrNull() ?: ""
        val truncN = Regex("""… (\d+) more changed lines""").find(lastLine)?.groupValues?.get(1)?.toInt() ?: -1
        check(
            "E3: past the cap the lines truncate with the explicit marker while adds/dels stay exact (225/225)",
            big.adds == 225 && big.dels == 225 && big.lines.size in 400..401 &&
                truncN == 675 - (big.lines.size - 1),
            "adds=${big.adds} dels=${big.dels} size=${big.lines.size} last=$lastLine"
        )
    }

    // ---------- E4: targeting ----------

    private fun e4Targeting(): String {
        val chat = NovaChat.newChat()
        val chatId = chat.optString("id")
        putMsg("t-u1", "user", "Shared phrase here.")
        putMsg("t-n1", "nova", "Shared phrase here too.")
        putMsg("t-u2", "user", "A unique walnut sentence.")
        putMsg("t-n2", "nova", "Closing nova line.")
        val msgs = NovaChat.messages()

        val byQuote = NovaChatEdit.resolveTarget(msgs, NovaChatEdit.Target.ByQuote("unique walnut"))
        check(
            "E4: a unique quote resolves to its message",
            byQuote is NovaChatEdit.Resolution.Found && byQuote.index == 2, "res=$byQuote"
        )
        val ambiguous = NovaChatEdit.resolveTarget(msgs, NovaChatEdit.Target.ByQuote("Shared phrase"))
        check(
            "E4: a quote in two messages resolves Ambiguous with both candidates named",
            ambiguous is NovaChatEdit.Resolution.Ambiguous && ambiguous.candidates.size == 2, "res=$ambiguous"
        )
        check(
            "E4: an absent quote resolves NotFound (no fuzzy matching, no closest guess)",
            NovaChatEdit.resolveTarget(msgs, NovaChatEdit.Target.ByQuote("absent words entirely")) is
                NovaChatEdit.Resolution.NotFound
        )
        val secondPass = NovaChatEdit.resolveTarget(msgs, NovaChatEdit.Target.ByQuote("UNIQUE WALNUT"))
        check(
            "E4: the case-insensitive second pass hits when the exact pass found none and it is unique",
            secondPass is NovaChatEdit.Resolution.Found && secondPass.index == 2, "res=$secondPass"
        )
        check(
            "E4: the second pass is still bound by uniqueness (a case-shifted shared quote stays Ambiguous)",
            NovaChatEdit.resolveTarget(msgs, NovaChatEdit.Target.ByQuote("SHARED PHRASE")) is
                NovaChatEdit.Resolution.Ambiguous
        )
        fun pos(position: String, n: Int = 1): Int {
            val r = NovaChatEdit.resolveTarget(msgs, NovaChatEdit.Target.ByPosition(position, n))
            return if (r is NovaChatEdit.Resolution.Found) r.index else -1
        }
        check(
            "E4: positions land on the named messages (last_nova / last_user / last / nth_from_end)",
            pos("last_nova") == 3 && pos("last_user") == 2 && pos("last") == 3 &&
                pos("nth_from_end", 1) == 3 && pos("nth_from_end", 2) == 2 && pos("nth_from_end", 4) == 0,
            "last_nova=${pos("last_nova")} last_user=${pos("last_user")} last=${pos("last")} nth2=${pos("nth_from_end", 2)}"
        )
        check(
            "E4: nth_from_end past the head resolves NotFound",
            NovaChatEdit.resolveTarget(msgs, NovaChatEdit.Target.ByPosition("nth_from_end", 99)) is
                NovaChatEdit.Resolution.NotFound
        )
        val byId = NovaChatEdit.resolveTarget(msgs, NovaChatEdit.Target.ById("t-n1"))
        check(
            "E4: message_id resolves exactly; an unknown id resolves NotFound",
            byId is NovaChatEdit.Resolution.Found && byId.index == 1 &&
                NovaChatEdit.resolveTarget(msgs, NovaChatEdit.Target.ById("no-such-id")) is
                NovaChatEdit.Resolution.NotFound
        )

        // End to end through the mutation: ambiguity and
        // absence mutate NOTHING.
        val before = NovaChat.messages().toString()
        val ambOutcome = NovaChat.editMessageText(
            chatId, NovaChatEdit.Target.ByQuote("Shared phrase"), "Replacement that must not land.", "owner", "fx-call-e4a"
        )
        check(
            "E4: an ambiguous edit returns Ambiguous and the store is byte-unchanged (she asks which — she does not pick)",
            ambOutcome is NovaChatEdit.EditOutcome.Ambiguous && NovaChat.messages().toString() == before,
            "outcome=$ambOutcome"
        )
        val nfOutcome = NovaChat.editMessageText(
            chatId, NovaChatEdit.Target.ByQuote("absent words entirely"), "Replacement that must not land.", "owner", "fx-call-e4b"
        )
        check(
            "E4: a not-found edit returns NotFound and the store is byte-unchanged",
            nfOutcome is NovaChatEdit.EditOutcome.NotFound && NovaChat.messages().toString() == before,
            "outcome=$nfOutcome"
        )
        val posOutcome = NovaChat.editMessageText(
            chatId, NovaChatEdit.Target.ByPosition("last_user"), "A unique walnut sentence, revised.", "owner", "fx-call-e4c"
        )
        check(
            "E4: a position edit lands on the last user message and nowhere else",
            posOutcome is NovaChatEdit.EditOutcome.Edited &&
                msgById(chat, "t-u2")?.optString("text") == "A unique walnut sentence, revised." &&
                msgById(chat, "t-u1")?.optString("text") == "Shared phrase here.",
            "outcome=$posOutcome"
        )
        return chatId
    }

    // ---------- E5: refusals ----------

    private fun e5Refusals(chatId: String) {
        val chat = chatById(chatId)!!
        fun refused(name: String, target: NovaChatEdit.Target, newText: String) {
            val before = NovaChat.messages().toString()
            val outcome = NovaChat.editMessageText(chatId, target, newText, "owner", "fx-call-e5")
            check(
                name,
                outcome is NovaChatEdit.EditOutcome.Refused && outcome.reason.isNotEmpty() &&
                    NovaChat.messages().toString() == before,
                "outcome=$outcome"
            )
        }
        val note = putMsg("t-note", "note", "A record note.")
        refused("E5: a note target is refused (its text is only part of its meaning)", NovaChatEdit.Target.ById("t-note"), "Edited note text.")
        val brief = msg("t-brief", "note", "Compacted brief: earlier talk folded.")
        brief.put("compactBrief", true)
        NovaChat.messages().put(brief)
        refused("E5: a compacted brief is refused by construction (a note with the compactBrief flag)", NovaChatEdit.Target.ById("t-brief"), "Edited brief text.")
        val voice = msg("t-voice", "user", "🎤 Voice note (12s)")
        voice.put("voiceNoteId", "vn-1")
        NovaChat.messages().put(voice)
        refused("E5: a voice-note label is refused (editing it would falsify what happened)", NovaChatEdit.Target.ById("t-voice"), "A made-up transcript.")
        val card = msg("t-card", "nova", "Which door?")
        card.put("options", JSONArray().put("Steel").put("Wood"))
        NovaChat.messages().put(card)
        refused("E5: an unanswered option card is refused (editing its text would orphan the live card)", NovaChatEdit.Target.ById("t-card"), "Which door, edited?")
        refused("E5: a blank replacement is refused (an edit is not a deletion)", NovaChatEdit.Target.ById("t-n2"), "   ")
        refused(
            "E5: an identical replacement is refused as a no-op, said plainly",
            NovaChatEdit.Target.ById("t-n2"), "Closing nova line."
        )
        refused(
            "E5: [[options: markup in a nova replacement is refused (option cards are born at append, never edited in)",
            NovaChatEdit.Target.ById("t-n2"), "Pick one [[options: Yes | No]]"
        )
        // The card becomes editable once it is answered.
        card.put("chosenOption", "Steel")
        val afterChoice = NovaChat.editMessageText(
            chatId, NovaChatEdit.Target.ById("t-card"), "Which door? Steel, as chosen.", "owner", "fx-call-e5b"
        )
        check(
            "E5: the same card's text IS editable after the choice lands (the refusal is the unanswered state, not the message)",
            afterChoice is NovaChatEdit.EditOutcome.Edited && card.optString("text") == "Which door? Steel, as chosen.",
            "outcome=$afterChoice"
        )
        check("E5: the refusal legs left the note untouched", note.optString("text") == "A record note.")

        // A target in a chat while it is compacting: the fold
        // in flight owns that array (the Vc90ChatCompactFixture
        // compactProbe pattern — the probe fires mid-fold,
        // with the per-chat lock up).
        val chatC = NovaChat.newChat()
        val chatCId = chatC.optString("id")
        val heavy = JSONArray()
        for (k in 1..5) {
            heavy.put(msg("c-u$k", "user", filler("PROBE$k question", 1300)))
            heavy.put(msg("c-n$k", "nova", "PROBE$k answer, kept short."))
        }
        heavy.put(msg("c-last", "user", "the current question"))
        chatC.put("messages", heavy)
        NovaStore.saveNow()
        NovaStore.store().put("activeChatId", chatCId)
        var probeOutcome: NovaChatEdit.EditOutcome? = null
        var probeLocked = false
        NovaChat.compactProbe = {
            probeLocked = NovaChat.isCompacting(chatCId)
            probeOutcome = NovaChat.editMessageText(
                chatCId, NovaChatEdit.Target.ById("c-n1"), "Edited mid-fold — must not land.", "owner", "fx-call-e5c"
            )
        }
        NovaChat.compactChat(chatCId)
        NovaChat.compactProbe = null
        check(
            "E5: an edit aimed at a chat while it is compacting is refused with its reason (the probe ran with the lock up)",
            probeLocked && probeOutcome is NovaChatEdit.EditOutcome.Refused &&
                (probeOutcome as NovaChatEdit.EditOutcome.Refused).reason.isNotEmpty(),
            "locked=$probeLocked outcome=$probeOutcome"
        )
        // Restore the E4 chat as active for the sections after.
        NovaStore.store().put("activeChatId", chatId)
        NovaStore.saveNow()
    }

    // ---------- E6: prepared-draft invalidation ----------

    private fun e6PreparedDraft(chatId: String) {
        val chat = chatById(chatId)!!
        chat.put("preparedBrief", "A brief drafted from pre-edit text.")
        chat.put("preparedBasisFirst", "t-u1")
        chat.put("preparedBasisLast", "t-n2")
        chat.put("preparedFoldCount", 3)
        NovaStore.saveNow()
        val outcome = NovaChat.editMessageText(
            chatId, NovaChatEdit.Target.ById("t-n1"), "Shared phrase here too — corrected.", "owner", "fx-call-e6"
        )
        check(
            "E6: a successful edit in the chat clears ALL FOUR prepared* fields (a brief summarised from pre-edit text can never land stale)",
            outcome is NovaChatEdit.EditOutcome.Edited &&
                !chat.has("preparedBrief") && !chat.has("preparedBasisFirst") &&
                !chat.has("preparedBasisLast") && !chat.has("preparedFoldCount"),
            "outcome=$outcome"
        )
    }

    // ---------- E7: summaries reconciliation ----------

    private fun e7Summaries() {
        val day = 24L * 3600L * 1000L
        val now = System.currentTimeMillis()
        val sixDays = now - 6 * day
        val chats = NovaChat.chats()
        val arr = JSONArray()
            .put(msg("s-u1", "user", "The door opening is 8ft wide.", sixDays - 500))
            .put(msg("s-n1", "nova", "Noted — steel door it is.", sixDays))
        val old = JSONObject()
            .put("id", "chat-e7").put("title", "Garage door plan")
            .put("messages", arr).put("createdAt", sixDays - 1000)
        chats.put(old)
        val editOutcome = NovaChat.editMessageText(
            "chat-e7", NovaChatEdit.Target.ById("s-n1"), "Noted — aluminium door it is.", "owner", "fx-call-e7"
        )
        check("E7 setup: the settled chat's message edits before conversion", editOutcome is NovaChatEdit.EditOutcome.Edited, "outcome=$editOutcome")

        var providerTranscript = ""
        val fakeSummary = NovaChatSummaries.Summary(
            "Garage door plan",
            listOf("Buy the aluminium door"),
            listOf("Door opening is 8ft wide")
        )
        val fakeProvider = NovaChatSummaries.SummaryProvider { _, transcript ->
            providerTranscript = transcript
            fakeSummary
        }
        var publishedBytes = ""
        val fakePublish = object : NovaArchive.Publisher {
            override fun publish(displayName: String, mime: String, bytes: ByteArray): String {
                publishedBytes = String(bytes, Charsets.UTF_8)
                val outDir = File(NovaStore.currentFile()!!.parentFile, "fake-exports").apply { mkdirs() }
                val f = File(outDir, displayName)
                f.writeBytes(bytes)
                return f.absolutePath
            }
        }
        val outcome = NovaChatSummaries.convert(NovaStore.store(), "chat-e7", fakeProvider, fakePublish, now)
        check("E7: the settled chat with an edited message CONVERTS", outcome == NovaChatSummaries.Outcome.CONVERTED, "outcome=$outcome")
        check(
            "E7: conversion derives from the EDITED text — the transcript the provider received (and the export before it) carries the edited line, never the original",
            providerTranscript.contains("aluminium door it is") && !providerTranscript.contains("steel door it is") &&
                publishedBytes.contains("aluminium door it is"),
            "transcript=$providerTranscript"
        )
        val summary = chatById("chat-e7")?.optJSONObject("summary")
        check(
            "E7: the summary object carries the mark — editedMessagesRetired == 1 (the pre-edit original retired at conversion is counted, not silent)",
            summary?.optInt("editedMessagesRetired", -1) == 1, "summary=$summary"
        )
        check(
            "E7: the conversion journal line names the retired-edits count",
            NovaJournal.entries().let { entries ->
                (0 until entries.length()).any { i ->
                    val e = entries.optJSONObject(i)
                    e != null && e.optString("kind") == "chat-summary" &&
                        e.optString("text").contains("chat-e7") &&
                        e.optString("text").contains("edited") && e.optString("text").contains("1")
                }
            }
        )
    }

    // ---------- E9: seats + budget ----------

    private fun oaNames(arr: JSONArray): List<String> {
        val out = mutableListOf<String>()
        for (i in 0 until arr.length()) out.add(arr.getJSONObject(i).getJSONObject("function").optString("name"))
        return out
    }

    private fun gNames(arr: JSONArray): List<String> {
        val out = mutableListOf<String>()
        for (i in 0 until arr.length()) out.add(arr.getJSONObject(i).optString("name"))
        return out
    }

    private fun e9SeatsAndBudget() {
        check(
            // vc129-freeze re-pin (gate-expectation change,
            // recorded in workers/FREEZE-MERGE-FIXTURES.md):
            // on the merged freeze tree ALL_TOOL_NAMES is 27 —
            // the vc129 book tool appends AFTER edit_chat_message
            // per the line's charter order (edit 26th, book
            // 27th), so this mirror pin's last() == the edit
            // tool no longer holds; the merged truth is pinned
            // instead: size 27, edit_chat_message at index 25,
            // book last. The pin's intent (the census is exact,
            // the shipped order stands) is unchanged.
            // vc118-B freeze re-pin (gate-expectation change,
            // pre-freeze, recorded in FREEZE-REPORT-B.md): on
            // this tree the census is 34 — the seven connector
            // tools append AFTER book in the merged order, so
            // last() == "book" no longer holds either; the
            // merged truth is pinned instead: size 34,
            // edit_chat_message at index 25, book at index 26,
            // the connector seven last in order. The pin's
            // intent (the census is exact, the shipped order
            // of the 25 + edit + book stands) is unchanged.
            // PHONE HANDS re-pin (2026-11-21, pre-freeze): the
            // registry grows by phone_hands, appended after
            // facebook — 34 -> 35; edit_chat_message keeps
            // index 25, book keeps 26, the connector seven
            // keep their order at indices 27..33, and
            // phone_hands stands last. The pin's intent (the
            // census is exact, the shipped order stands) is
            // unchanged.
            // SELF-VIEW re-pin (2026-11-23, build 60,
            // pre-freeze): the registry grows by self_view,
            // appended after phone_hands — 35 -> 36;
            // edit_chat_message keeps index 25, book keeps
            // 26, the connector seven keep their order at
            // indices 27..33, and self_view stands last. The
            // pin's intent is unchanged.
            // CLI-ANYTHING re-pin (2026-11-23, build 61,
            // pre-freeze): the registry grows by cli_hub,
            // appended after self_view — 36 -> 37;
            // edit_chat_message keeps index 25, book keeps
            // 26, the connector seven keep their order at
            // indices 27..33, and snaga_bridge stands last. The
            // pin's intent is unchanged.
            // BUILD 65 FREEZE RE-PIN Q3 (2026-11-23; gate-expectation fence, parent sign-off of record in
            // FREEZE-REPORT.md): the census grows by exactly the five build-65 merge tools in the merged
            // landing order (S24 re-derivation) — rewrite_doc, self_drive, build_project, self_maintain,
            // nova_update append after snaga_bridge — 38 -> 43; edit_chat_message keeps index 25, book
            // keeps 26, the connector seven keep indices 27..33, and nova_update stands last. The pin's
            // intent (the census is exact, the shipped order stands) is unchanged.
            "E9: ALL_TOOL_NAMES is 44 on this tree, with edit_chat_message at index 25, book at index 26, the seven connector tools appended after book, cli_hub after self_view, snaga_bridge after cli_hub, the five build-65 tools appended in merged landing order and browser_job last (vc118-B freeze re-pin; phone-hands re-pin; self-view re-pin 2026-11-23; cli-anything re-pin 2026-11-23; snaga re-pin 2026-11-23; build-65 re-pin Q3 2026-11-23; build-68 (vc160) re-pin 2026-11-24: browser_job appends after nova_update; the shipped order of the 27 is untouched)",
            NovaBrains.ALL_TOOL_NAMES.size == 44 && NovaBrains.ALL_TOOL_NAMES[25] == "edit_chat_message" &&
                NovaBrains.ALL_TOOL_NAMES[26] == "book" &&
                NovaBrains.ALL_TOOL_NAMES.subList(27, 34) == NovaConnectorTools.CONNECTOR_TOOLS &&
                NovaBrains.ALL_TOOL_NAMES.subList(38, 43) == listOf("rewrite_doc", "self_drive", "build_project", "self_maintain", "nova_update") &&
                NovaBrains.ALL_TOOL_NAMES.last() == "browser_job" &&
                NovaBrains.ALL_TOOL_NAMES.first() == "download_file",
            "names=${NovaBrains.ALL_TOOL_NAMES}"
        )
        val talkSeats = listOf(
            NovaBrains.ToolSeat.PLANNING, NovaBrains.ToolSeat.WORKING, NovaBrains.ToolSeat.PHONE,
            NovaBrains.ToolSeat.VOICE, NovaBrains.ToolSeat.LOCAL
        )
        check(
            "E9: every seat he can talk to carries edit_chat_message (PLANNING / WORKING / PHONE / VOICE / LOCAL)",
            talkSeats.all { "edit_chat_message" in NovaBrains.toolNamesForSeat(it, fullSet = false) },
            talkSeats.map { it to NovaBrains.toolNamesForSeat(it, fullSet = false) }.toString()
        )
        check(
            "E9: WORKER does not carry it — workers are not a seat he talks to, and the worker executor gains no branch",
            "edit_chat_message" !in NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.WORKER, fullSet = false)
        )
        val oaDecl = NovaChatEdit.toolOaEditChatMessage()
        val gDecl = NovaChatEdit.toolGEditChatMessage()
        val oaDesc = oaDecl.getJSONObject("function").optString("description")
        check(
            "E9: the OA + Gemini declarations resolve for the name, with one shared description",
            oaDecl.getJSONObject("function").optString("name") == "edit_chat_message" &&
                gDecl.optString("name") == "edit_chat_message" &&
                gDecl.optString("description") == oaDesc && oaDesc.isNotEmpty(),
            "oa=$oaDecl g=$gDecl"
        )
        check(
            "E9: the description carries the law (edit in place; two matches → ask; notes cannot be edited; an edit is not a deletion)",
            oaDesc.contains("in place", ignoreCase = true) && oaDesc.contains("ask", ignoreCase = true) &&
                oaDesc.contains("note", ignoreCase = true),
            "desc=$oaDesc"
        )
        check(
            "E9: the full OA + Gemini arrays are all 27 in order, and each talk seat's OA array carries the tool",
            oaNames(NovaBrains.allOaTools()) == NovaBrains.ALL_TOOL_NAMES &&
                gNames(NovaBrains.allGTools()) == NovaBrains.ALL_TOOL_NAMES &&
                talkSeats.all { "edit_chat_message" in oaNames(NovaBrains.oaToolsForSeat(it, fullSet = false)) }
        )
        for (seat in NovaBrains.ToolSeat.values()) {
            val len = NovaBrains.oaToolsForSeat(seat, fullSet = false).toString().length
            println("INFO E9 seat $seat OA array chars: $len (budget ${NovaBrains.TOOLS_BUDGET_CHARS})")
            check("E9 budget: seat $seat's measured OA-form total fits TOOLS_BUDGET_CHARS", len <= NovaBrains.TOOLS_BUDGET_CHARS, "len=$len")
        }
        check(
            "E9: valve coherence — edit_chat_message against a set without it (WORKER's) classifies KNOWN_UNSENT, against PLANNING's SENT",
            NovaBrains.classifyToolCall(
                "edit_chat_message", NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.WORKER, fullSet = false)
            ) == NovaBrains.ToolCallClass.KNOWN_UNSENT &&
                NovaBrains.classifyToolCall(
                    "edit_chat_message", NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.PLANNING, fullSet = false)
                ) == NovaBrains.ToolCallClass.SENT
        )
        check(
            "E9: the LOCAL seat's text-call declarations carry the tool (the local brain is advertised it, per the charter)",
            NovaBrains.localToolDeclarations().contains("\"name\":\"edit_chat_message\"")
        )
    }

    /**
     * E9's LOCAL leg — the on-device tool-call gate.
     *
     * The gate machinery (NovaLfm3ToolcallGate) is an
     * ON-DEVICE drill: its exercise is run by the local
     * engine on the phone and its verdict persisted; on
     * host there is no engine to run a new exercise item
     * through, and this fixture does not fake one. What
     * host CAN pin, and does:
     *  - the shipped drill carries no edit_chat_message
     *    item yet (the gate has NOT been re-run for this
     *    tool — the fact is pinned, not smoothed over);
     *  - the gate route reads DARK on a fresh store, so
     *    NovaFallback's composition takes its byte-identical
     *    branch and no edit declaration reaches the local
     *    prompt until a real on-device pass opens the route;
     *  - the design's named fallback therefore stands: on
     *    the local brain she says she cannot edit there
     *    rather than claiming an edit (E11 covers the
     *    claim path). DEVICE PROOF PENDING for the re-run.
     */
    private fun e9LocalGateLeg(fallbackSrc: String) {
        check(
            "E9 LOCAL gate: the shipped drill's exercise carries no edit_chat_message item — the on-device gate has not been re-run for this tool, and the fact is pinned as-is",
            !NovaLfm3ToolcallGate.exerciseTools().contains("edit_chat_message") &&
                NovaLfm3ToolcallGate.EXERCISE.none { it.tool == "edit_chat_message" },
            "tools=${NovaLfm3ToolcallGate.exerciseTools()}"
        )
        check(
            "E9 LOCAL gate: the route reads dark on this store, and NovaFallback composes the local declarations only when the route is open (byte-identical while dark) — no edit claim can ride a dark route",
            !NovaLfm3ToolcallGate.toolRouteOpen() &&
                fallbackSrc.contains("fun localSystemWithTools") &&
                fallbackSrc.contains("NovaLfm3ToolcallGate.toolRouteOpen()") &&
                fallbackSrc.contains("if (!open) return base")
        )
    }

    // ---------- E10: the step record ----------
    //
    // The step is emitted by the executeTool branch, which is
    // private and turn-bound — the house treatment for such a
    // surface is source pins over the branch (the Lfm3Fixture
    // router / ChatSeamsFixture precedent) PLUS behavioural
    // legs over the exact seams the branch composes
    // (NovaSteps.emit + Step.diff/done/fail + the outcome's
    // diffLines / stepFailTextFor), driven here end to end.

    private fun e10StepRecord(chatId: String, chatSrc: String) {
        val branchStart = chatSrc.indexOf("\"edit_chat_message\" ->")
        val branchEnd = if (branchStart >= 0) chatSrc.indexOf("REACTION_TOOL_NAME ->", branchStart) else -1
        val branch = if (branchStart >= 0 && branchEnd > branchStart) chatSrc.substring(branchStart, branchEnd) else ""
        check(
            "E10: the branch emits its step BEFORE applying the edit (emit precedes editMessageText in the branch)",
            branch.isNotEmpty() && branch.indexOf("NovaSteps.emit(") >= 0 &&
                branch.indexOf("NovaSteps.emit(") < branch.indexOf("editMessageText("),
            "branch-head=${branch.take(160)}"
        )
        check(
            "E10: the step's target is the seam's label (chat position + first words, via NovaChatEdit.targetLabel) and its title/doing are the design's",
            branch.contains("NovaChatEdit.targetLabel(") && branch.contains("step.target = label") &&
                branch.contains("\"Edit a message in this chat\"") && branch.contains("doing = \"Editing that message\"")
        )
        check(
            "E10: on Edited the branch feeds the outcome's diff lines to the step and settles done with the counts in the detail — and never sets the step's adds/dels (the files bar counts files only)",
            branch.contains("for (line in outcome.diffLines) step.diff(line)") &&
                branch.contains("step.done(\"+\${outcome.adds} −\${outcome.dels}\")") &&
                !branch.contains("step.adds") && !branch.contains("step.dels =") &&
                !branch.contains(".adds = ") && !branch.contains(".dels = ")
        )
        check(
            "E10: on any other outcome the branch settles the step fail with the seam's honest reason (stepFailTextFor, clipped) — a refusal is visible work, never silence",
            branch.contains("step.fail(") && branch.contains("NovaChatEdit.stepFailTextFor(outcome)")
        )

        // Behavioural: the record the branch's composition
        // produces, from a real edit's outcome.
        NovaSteps.beginTurn()
        val outcome = NovaChat.editMessageText(
            chatId, NovaChatEdit.Target.ById("t-n2"),
            "Closing nova line, corrected.\nOne more line, added.", "owner", "fx-call-e10"
        )
        check("E10 setup: the step-record edit lands", outcome is NovaChatEdit.EditOutcome.Edited, "outcome=$outcome")
        val edited = outcome as NovaChatEdit.EditOutcome.Edited
        val label = NovaChatEdit.targetLabel(NovaChat.messages(), NovaChatEdit.Target.ById("t-n2"))
        val step = NovaSteps.emit(
            "tool", "edit", "Edit a message in this chat", "",
            tell = "I'm changing that message in the chat now, in place — the original stays on its record.",
            doing = "Editing that message"
        )
        step.target = label
        for (line in edited.diffLines) step.diff(line)
        step.done("+${edited.adds} −${edited.dels}")
        val snap = NovaSteps.snapshotJson()
        var stepJson: JSONObject? = null
        for (i in 0 until snap.length()) {
            val s = snap.optJSONObject(i) ?: continue
            if (s.optString("title") == "Edit a message in this chat") stepJson = s
        }
        check(
            "E10: the step's target label names the message by chat position + first words",
            label.contains("chat message") && stepJson?.optString("target") == label,
            "label=$label"
        )
        val diff = stepJson?.optJSONArray("diff")
        check(
            "E10: the settled step snapshot JSON carries \"diff\" — the edit's own diff lines, prefixed, with at least one addition",
            diff != null && diff.length() == edited.diffLines.size &&
                (0 until diff.length()).all {
                    val l = diff.optString(it)
                    l.startsWith("+ ") || l.startsWith("- ") || l.startsWith("  ")
                } && (0 until diff.length()).any { diff.optString(it).startsWith("+ ") },
            "diff=$diff"
        )
        check(
            "E10: the step record sets NO adds/dels keys, its detail carries the counts (+2 −1), and it settles done",
            stepJson != null && !stepJson.has("adds") && !stepJson.has("dels") &&
                stepJson.optString("detail") == "+2 −1" && stepJson.optString("state") == "done",
            "step=$stepJson"
        )
        NovaSteps.beginTurn()
        val refused = NovaChat.editMessageText(
            chatId, NovaChatEdit.Target.ById("t-note"), "A note edit that must fail.", "owner", "fx-call-e10b"
        )
        val failReason = NovaChatEdit.stepFailTextFor(refused)
        val failStep = NovaSteps.emit(
            "tool", "edit", "Edit a message in this chat", "",
            tell = "I'm changing that message in the chat now, in place — the original stays on its record.",
            doing = "Editing that message"
        )
        failStep.fail(NovaFailureTell.clip(failReason, 240))
        val failSnap = NovaSteps.snapshotJson()
        var failJson: JSONObject? = null
        for (i in 0 until failSnap.length()) {
            val s = failSnap.optJSONObject(i) ?: continue
            if (s.optString("title") == "Edit a message in this chat") failJson = s
        }
        check(
            "E10: a refused edit's step settles FAIL with the honest reason as its detail",
            refused is NovaChatEdit.EditOutcome.Refused && failReason.isNotEmpty() &&
                failJson != null && failJson.optString("state") == "fail" &&
                failJson.optString("detail") == NovaFailureTell.clip(failReason, 240),
            "outcome=$refused step=$failJson"
        )
        NovaSteps.beginTurn()
    }

    // ---------- E11: THE HONESTY GATE ----------

    private fun e11HonestyGate(chatSrc: String, editSrc: String) {
        // (a1) Sabotage: the target is resolved, then deleted
        // between resolution and mutation. The follow-up edit
        // call must not report an edit, and nothing about the
        // outcome can carry success wording — the result text
        // is derived from the outcome alone (leg (b)), so a
        // non-Edited outcome cannot produce it.
        val chat = NovaChat.newChat()
        val chatId = chat.optString("id")
        putMsg("h-n1", "nova", "A line that will vanish before the edit lands.")
        val resolved = NovaChatEdit.resolveTarget(NovaChat.messages(), NovaChatEdit.Target.ByQuote("will vanish"))
        check("E11 setup: the target resolves before the sabotage", resolved is NovaChatEdit.Resolution.Found, "res=$resolved")
        val arr = NovaChat.messages()
        for (i in arr.length() - 1 downTo 0) {
            if (arr.optJSONObject(i)?.optString("id") == "h-n1") arr.remove(i)
        }
        NovaStore.saveNow()
        val sabotaged = NovaChat.editMessageText(
            chatId, NovaChatEdit.Target.ByQuote("will vanish"), "The claimed replacement.", "owner", "fx-call-e11a"
        )
        check(
            "E11(a): target deleted between resolution and mutation — the outcome is NOT Edited",
            sabotaged !is NovaChatEdit.EditOutcome.Edited, "outcome=$sabotaged"
        )
        val sabotagedText = NovaChatEdit.resultTextFor(sabotaged)
        check(
            "E11(a): the sabotaged outcome's RESULT TEXT carries no success wording — it opens with the refusal form and never claims an edit in place",
            sabotagedText.startsWith("Not edited:") && !sabotagedText.contains("I edited that message in place"),
            "text=$sabotagedText"
        )
        check(
            "E11(a): the claimed replacement text is nowhere in the store",
            !NovaChat.messages().toString().contains("The claimed replacement.")
        )

        // (a2) Sabotage: the store file made unwritable — the
        // file at the store path is replaced by a directory,
        // so no write can land there (a permission bit alone
        // would not stop an elevated process; a directory at
        // the file's path stops every writer). The mutation
        // cannot persist, so the post-apply re-read (leg (c))
        // must turn the claim into a failure: the outcome is
        // not Edited. The store file is restored afterwards
        // from the in-memory root.
        val chatW = NovaChat.newChat()
        val chatWId = chatW.optString("id")
        putMsg("h-n2", "nova", "A line behind an unwritable store.")
        NovaStore.saveNow()
        val storeFile = NovaStore.currentFile()!!
        val storePath = storeFile.absolutePath
        storeFile.delete()
        File(storePath).mkdirs()
        val unwritable = NovaChat.editMessageText(
            chatWId, NovaChatEdit.Target.ById("h-n2"), "Text that cannot persist.", "owner", "fx-call-e11b"
        )
        val unwritableText = NovaChatEdit.resultTextFor(unwritable)
        val diskCarries = try {
            diskChat(chatWId)?.let { msgById(it, "h-n2")?.optString("text") } == "Text that cannot persist."
        } catch (e: Exception) {
            false
        }
        File(storePath).delete()
        NovaStore.saveNow()
        check(
            "E11(a/c): store file unwritable — the outcome is NOT Edited and its result text claims no edit (the re-read decides, not the attempt)",
            unwritable !is NovaChatEdit.EditOutcome.Edited &&
                !unwritableText.contains("I edited that message in place"),
            "outcome=$unwritable text=$unwritableText"
        )
        check(
            "E11(c): the disk record at sabotage time did not carry the unpersisted text",
            !diskCarries
        )

        // (b) The result text is derived from the sealed
        // outcome only. ADAPTED to the landed code (the
        // design named the mapping as living in NovaChat.kt;
        // the implementation landed it as the public seam
        // NovaChatEdit.resultTextFor, with the executeTool
        // branch returning it verbatim — the one-site rule
        // is pinned against the landed shape): the success
        // sentence exists at exactly one site, inside
        // resultTextFor in NovaChatEdit.kt, and NovaChat.kt
        // (the executor) contains no success wording of its
        // own at all.
        val successSentence = "I edited that message in place"
        val mappingStart = editSrc.indexOf("fun resultTextFor")
        val mappingEnd = if (mappingStart >= 0) editSrc.indexOf("fun stepFailTextFor", mappingStart) else -1
        val mapping = if (mappingStart >= 0 && mappingEnd > mappingStart) editSrc.substring(mappingStart, mappingEnd) else ""
        check(
            "E11(b): the success sentence exists at exactly one site in the seams file, inside resultTextFor's Edited arm",
            (editSrc.split(successSentence).size - 1) == 1 && mapping.contains(successSentence) &&
                mapping.contains("is EditOutcome.Edited ->"),
            "sites=${editSrc.split(successSentence).size - 1}"
        )
        check(
            "E11(b): the executor holds no success wording — NovaChat.kt never contains the success sentence, and its edit branch returns resultTextFor(outcome) verbatim",
            !chatSrc.contains(successSentence) && chatSrc.contains("NovaChatEdit.resultTextFor(outcome)")
        )
        check(
            "E11(b): every non-Edited outcome maps to a non-success text (refusals and not-found open with \"Not edited:\", failures with the did-not-land form)",
            NovaChatEdit.resultTextFor(NovaChatEdit.EditOutcome.Refused("a reason")).startsWith("Not edited:") &&
                NovaChatEdit.resultTextFor(NovaChatEdit.EditOutcome.NotFound("a target")).startsWith("Not edited:") &&
                NovaChatEdit.resultTextFor(NovaChatEdit.EditOutcome.Ambiguous(emptyList())).startsWith("Not edited:") &&
                NovaChatEdit.resultTextFor(NovaChatEdit.EditOutcome.Failed("a reason")).startsWith("The edit did not land:")
        )

        // (c) Post-apply verification, the positive leg: a
        // landed edit re-reads from the FILE at the new text.
        val chatV = NovaChat.newChat()
        val chatVId = chatV.optString("id")
        putMsg("h-n3", "nova", "Verify me after the edit.")
        val landed = NovaChat.editMessageText(
            chatVId, NovaChatEdit.Target.ById("h-n3"), "Verified after the edit.", "owner", "fx-call-e11c"
        )
        check(
            "E11(c): a landed edit's outcome is Edited AND the post-apply re-read of the store file shows exactly new_text",
            landed is NovaChatEdit.EditOutcome.Edited &&
                diskChat(chatVId)?.let { msgById(it, "h-n3")?.optString("text") } == "Verified after the edit.",
            "outcome=$landed"
        )
    }

    // ---------- E12: render-model seams ----------

    private fun e12RenderSeams() {
        val chatId = NovaStore.store().optString("fx128-e12-chat")
        val chat = chatById(chatId)!!
        val edited = msgById(chat, "e1-nova-1")!!
        val plain = msgById(chat, "e1-user-1")!!
        check(
            "E12: a message with no edits shows NO marker; an edited message's marker reads \"Edited\"",
            NovaChatEdit.editedMarker(plain).isNullOrEmpty() && NovaChatEdit.editedMarker(edited) == "Edited",
            "plain=${NovaChatEdit.editedMarker(plain)} edited=${NovaChatEdit.editedMarker(edited)}"
        )
        check(
            "E12: an unedited message has no history lines",
            NovaChatEdit.historyLines(plain).isEmpty()
        )
        val lines = NovaChatEdit.historyLines(edited)
        val current = lines.firstOrNull() as? NovaChatEdit.HistoryLine.Current
        val original = lines.lastOrNull() as? NovaChatEdit.HistoryLine.Original
        val editHeads = lines.filterIsInstance<NovaChatEdit.HistoryLine.Edit>()
        check(
            "E12: the history opens with the CURRENT text and carries each edit's diff lines",
            current?.text == "The meeting is at 5 pm, in the office." &&
                lines.any {
                    it is NovaChatEdit.HistoryLine.Diff && (it.line.startsWith("+ ") || it.line.startsWith("- "))
                },
            "lines=$lines"
        )
        check(
            "E12: the edit heads run newest-first (the second edit's head precedes the first's, by toolCallId)",
            editHeads.size == 2 && editHeads[0].toolCallId == "fx-call-e2" && editHeads[1].toolCallId == "fx-call-e1",
            "heads=$editHeads"
        )
        check(
            "E12: the ORIGINAL text sits at the foot of the history, folded last, whole",
            original?.text == "The meeting is at 3 pm, in the office.",
            "original=$original"
        )
    }

    // ---------- E8: export follows the record ----------

    private fun e8ExportFollows(chatId: String) {
        NovaStore.store().put("activeChatId", chatId)
        NovaStore.saveNow()
        val chat = chatById(chatId)!!
        val transcript = NovaChatExport.transcriptFor(chat)
        check(
            "E8: transcriptFor after edits renders the EDITED text (exports follow the record with no export change)",
            transcript.contains("Closing nova line, corrected.") && !transcript.contains("Closing nova line.\n") &&
                transcript.contains("A unique walnut sentence, revised."),
            "transcript=$transcript"
        )
        // branchChat deep-copies the LAST message: make an
        // edited message the last one, then branch.
        val lastEdited = NovaChat.messages().let { arr ->
            var found: JSONObject? = null
            for (i in 0 until arr.length()) {
                val m = arr.optJSONObject(i) ?: continue
                if (m.has("edits")) found = m
            }
            found
        }
        check("E8 setup: the active chat holds an edited message to carry", lastEdited != null)
        val branch = NovaChatExport.branchChat()
        val carried = branch.optJSONArray("messages")?.optJSONObject(0)
        check(
            "E8: branchChat on an edited last message carries its edits array into the branch (the history rides the copy)",
            carried != null && carried.has("edits") &&
                (carried.optJSONArray("edits")?.length() ?: 0) >= 1 &&
                carried.optString("text") == lastEdited?.optString("text"),
            "carried=$carried"
        )
    }
}
