package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * Vc118MailFixture — host proof for vc118-A Track M (full
 * AgentMail; design INSPECTION-AND-DESIGN.md §2 + track-b-mail
 * §8.1): NovaMail's six tools over the generalised door.
 *
 * What is pinned here:
 *  - Parser truth tables (the parseVerifyResponse mould):
 *    list shapes (messages array / data array / bare array /
 *    empty-is-not-an-error / missing fields survive /
 *    malformed is a named failure / 401-429-500 reasons);
 *    read body preference (extracted_text, then text, then
 *    the named no-plain-text result) and the truncation
 *    edges at 7,999 / 8,000 / 8,001 with the exact marker;
 *    search shape with highlights never reaching the
 *    formatted result, and the fallback header wording;
 *    send/reply/draft-send success naming only what the
 *    response names; draft round-trip shapes + the 409
 *    reason.
 *  - Caps as behaviour (pure seams): 50 recipients pass, 51
 *    refused locally; subject 201 and text 20,001 refused;
 *    and SOURCE pins that the cap check runs before the gate
 *    and the gate before the send transport in every send
 *    path (the gate itself is centralised in NovaMail's
 *    gateOrRefusal helper — the pins follow the helper:
 *    gateOrRefusal holds the one
 *    NovaGate.awaitApproval("messages", …) call, and each
 *    send path invokes it before its POST).
 *  - Draft discipline: the non-send draft actions contain
 *    no gate call at all, and the scheduled-send parameter
 *    name appears nowhere in NovaMail.kt (schema or
 *    executor) — scheduled drafts are excluded by design.
 *  - Identity: parseInboxList over a 3-inbox body (first +
 *    count 2 + both others), a 1-inbox body (no other-inbox
 *    wording anywhere), the recorded other-inboxes note,
 *    and every tool's not-connected result with a counting
 *    transport seam proving no HTTP happens in that state.
 *  - The retired door wording: the strings "NOT an email
 *    client" / "not an email client" appear nowhere in
 *    shipped src (this fixture scans project/src; the docs
 *    side of the same pin lands with Track DOC's pass —
 *    recorded here as a dependency, not discharged here).
 *
 * Live proof is NOT discharged by this fixture (track-b-mail
 * §8.2): door verified live on the phone, first send/read/
 * reply/draft round-trip/search call, and the gate live on
 * Ask/Never all remain DEVICE PROOF PENDING.
 *
 * Usage: Vc118MailFixture <tempdir> <treeRoot>
 */
object Vc118MailFixture {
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

    /** The source slice of one function: from its declaration
     *  to the next top-level member declaration. */
    private fun slice(src: String, decl: String): String {
        val start = src.indexOf(decl)
        if (start < 0) return ""
        val rest = src.substring(start + decl.length)
        val next = Regex("""\n    (private fun|fun|const val|val|data class|@Volatile) """).find(rest)
        return if (next != null) src.substring(start, start + decl.length + next.range.first) else src.substring(start)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        val tree = if (args.size > 1) File(args[1]) else File(".")
        val srcDir = File(tree, "project/src/com/nova/agent")
        val mailSrc = File(srcDir, "NovaMail.kt").readText(Charsets.UTF_8)
        val doorSrc = File(srcDir, "NovaSettingsEmail.kt").readText(Charsets.UTF_8)

        // ---------- caps + constants ----------
        check(
            "caps: the stated budgets are the constants of record",
            NovaMail.LIST_DEFAULT == 10 && NovaMail.LIST_MAX == 25 && NovaMail.PREVIEW_CAP == 200 &&
                NovaMail.BODY_CAP == 8_000 && NovaMail.SUBJECT_CAP == 200 && NovaMail.TEXT_CAP == 20_000 &&
                NovaMail.RECIPIENT_CAP == 50 && NovaMail.BASE_URL == "https://api.agentmail.to/v0"
        )
        check(
            "encoding: path segments are quote(safe='')-encoded (@ and Message-ID brackets)",
            NovaMail.encodeSegment("airon-718@agentmail.to") == "airon-718%40agentmail.to" &&
                NovaMail.encodeSegment("<abc@agentmail.to>") == "%3Cabc%40agentmail.to%3E"
        )

        // ---------- list parser truth table ----------
        val full = NovaMail.parseMessageList(
            200,
            """{"messages":[{"message_id":"<a@x>","thread_id":"t1","from":"a@b.c","to":"d@e.f","subject":"Hi","preview":"hello there","timestamp":"2026-11-20 09:00","labels":["inbox","work"]}]}"""
        )
        check(
            "list: messages array round-trips every named field",
            full.ok && full.items.size == 1 && full.items[0].messageId == "<a@x>" &&
                full.items[0].threadId == "t1" && full.items[0].from == "a@b.c" &&
                full.items[0].to == "d@e.f" && full.items[0].subject == "Hi" &&
                full.items[0].preview == "hello there" && full.items[0].labels == listOf("inbox", "work")
        )
        check(
            "list: data-array shape parses",
            NovaMail.parseMessageList(200, """{"data":[{"message_id":"<d@x>","subject":"D"}]}""").let {
                it.ok && it.items.size == 1 && it.items[0].messageId == "<d@x>"
            }
        )
        check(
            "list: bare-array shape parses",
            NovaMail.parseMessageList(200, """[{"message_id":"<b@x>","subject":"B"}]""").let {
                it.ok && it.items.size == 1 && it.items[0].subject == "B"
            }
        )
        check(
            "list: an empty array is an EMPTY list, not an error (an empty inbox is a truth)",
            NovaMail.parseMessageList(200, """{"messages":[]}""").let { it.ok && it.items.isEmpty() } &&
                NovaMail.parseMessageList(200, """{}""").let { it.ok && it.items.isEmpty() }
        )
        check(
            "list: missing preview/labels/thread_id leave empty fields and the item survives",
            NovaMail.parseMessageList(200, """{"messages":[{"message_id":"<m@x>","from":"a@b.c","subject":"S"}]}""").let {
                it.ok && it.items.size == 1 && it.items[0].preview.isEmpty() &&
                    it.items[0].labels.isEmpty() && it.items[0].threadId.isEmpty()
            }
        )
        check(
            "list: malformed JSON is a named failure, never an empty list",
            !NovaMail.parseMessageList(200, "not json").ok &&
                NovaMail.parseMessageList(200, "not json").reason.contains("could not be read")
        )
        check(
            "errors: 401/403 name the refused key, 404 the missing id, 429 the rate limit, 500 the status — one shared wording",
            NovaMail.parseMailError(401, "{}") == "AgentMail refused the saved key (HTTP 401)" &&
                NovaMail.parseMailError(403, "{}").startsWith("AgentMail refused the saved key (HTTP 403)") &&
                NovaMail.parseMailError(404, "{}") == "AgentMail found nothing with that id in your inbox (HTTP 404)" &&
                NovaMail.parseMailError(429, "{}").startsWith("AgentMail rate limit (HTTP 429)") &&
                NovaMail.parseMailError(500, "{}") == "AgentMail answered HTTP 500" &&
                !NovaMail.parseMessageList(401, "{}").ok &&
                NovaMail.parseMessageList(401, "{}").reason == NovaMail.parseMailError(401, "{}")
        )
        check(
            "list format: the header names the inbox worked and the previews-only truth; the preview clips at 200",
            NovaMail.formatMessageList("me@agentmail.to", full.items, emptyList()).let {
                it.startsWith("Email in me@agentmail.to") && it.contains("Previews only") && it.contains("<a@x>")
            } &&
                NovaMail.clipPreview("y".repeat(250)).length == 200 &&
                NovaMail.formatMessageList("me@agentmail.to", emptyList(), emptyList()) == "Email in me@agentmail.to: no messages."
        )

        // ---------- read: body preference + truncation ----------
        val both = NovaMail.parseMessage(
            200,
            """{"message_id":"<m@x>","from":"a@b.c","to":"d@e.f","subject":"S","text":"the plain text","extracted_text":"the extracted text"}"""
        )
        check(
            "read: extracted_text is preferred when present, and the formatter names the extraction (forwarded-mail caveat rides)",
            both.ok && NovaMail.chosenBody(both.message!!)?.first == "extracted" &&
                NovaMail.formatMessage("me@agentmail.to", both.message!!).contains("the extracted text") &&
                NovaMail.formatMessage("me@agentmail.to", both.message!!).contains("forwarded")
        )
        val plainOnly = NovaMail.parseMessage(
            200,
            """{"message_id":"<m@x>","from":"a@b.c","to":"d@e.f","subject":"S","text":"the plain text"}"""
        )
        check(
            "read: text is the fallback when extracted_text is absent",
            plainOnly.ok && NovaMail.chosenBody(plainOnly.message!!)?.first == "text" &&
                NovaMail.formatMessage("me@agentmail.to", plainOnly.message!!).contains("the plain text")
        )
        val htmlOnly = NovaMail.parseMessage(
            200,
            """{"message_id":"<m@x>","from":"a@b.c","to":"d@e.f","subject":"S","html":"<p>hi</p>"}"""
        )
        check(
            "read: HTML-only mail gets the named no-plain-text result, never a raw HTML dump",
            htmlOnly.ok && NovaMail.chosenBody(htmlOnly.message!!) == null &&
                NovaMail.formatMessage("me@agentmail.to", htmlOnly.message!!).contains("no plain-text body") &&
                !NovaMail.formatMessage("me@agentmail.to", htmlOnly.message!!).contains("<p>hi</p>")
        )
        check(
            "read: truncation edges — 7,999 and 8,000 ride whole; 8,001 is cut with the exact marker naming N",
            NovaMail.capBody("x".repeat(7_999)).length == 7_999 &&
                NovaMail.capBody("x".repeat(8_000)).length == 8_000 &&
                NovaMail.capBody("x".repeat(8_001)).let {
                    it.length > 8_000 && it.endsWith("[… body truncated at 8,000 of 8001 chars — the rest is not in this result]")
                }
        )
        val longMsg = NovaMail.parseMessage(
            200,
            """{"message_id":"<m@x>","from":"a@b.c","to":"d@e.f","subject":"S","text":"${"z".repeat(8_001)}"}"""
        )
        check(
            "read: the truncation happens in the formatter, before the result exists (the record holds what the model saw)",
            longMsg.ok && NovaMail.formatMessage("me@agentmail.to", longMsg.message!!)
                .contains("[… body truncated at 8,000 of 8001 chars — the rest is not in this result]")
        )

        // ---------- search ----------
        val searchBody = """{"messages":[{"message_id":"<s@x>","from":"a@b.c","to":"d@e.f","subject":"Report","preview":"quarterly numbers","highlights":{"subject":"**Report**"}}]}"""
        val searchParsed = NovaMail.parseSearchResults(200, searchBody)
        check(
            "search: the search shape parses through the list parser, and highlights never reach the formatted result",
            searchParsed.ok && searchParsed.items.size == 1 &&
                !NovaMail.formatSearchResults("me@agentmail.to", "Report", searchParsed.items).contains("**")
        )
        check(
            "search: the fallback header SAYS it searched the recent list locally",
            NovaMail.formatSearchFallback("me@agentmail.to", "rent", searchParsed.items).let {
                it.startsWith("Email search in me@agentmail.to") && it.contains("searched the recent list locally") &&
                    it.contains("newest 25")
            }
        )

        // ---------- send / reply success honesty + caps ----------
        val sendBoth = NovaMail.parseSendResult(200, """{"message_id":"<s@x>","thread_id":"th-1"}""")
        check(
            "send: a 2xx naming message_id + thread_id — the success string names both, from the response only",
            sendBoth.ok && NovaMail.formatSendSuccess("me@agentmail.to", "you@x.io", "Hi", sendBoth) ==
                "Email sent from me@agentmail.to to you@x.io — subject \"Hi\". AgentMail named it message <s@x> in thread th-1."
        )
        check(
            "send: a 2xx naming neither id claims neither (no invented ids)",
            NovaMail.parseSendResult(200, """{}""").let {
                it.ok && NovaMail.formatSendSuccess("me@agentmail.to", "you@x.io", "Hi", it) ==
                    "Email sent from me@agentmail.to to you@x.io — subject \"Hi\"."
            }
        )
        check(
            "send: a non-2xx is not sent, with the shared reason",
            !NovaMail.parseSendResult(500, "{}").ok &&
                NovaMail.parseSendResult(500, "{}").reason == "AgentMail answered HTTP 500"
        )
        check(
            "caps: 50 recipients pass locally, 51 are refused locally with the count named",
            NovaMail.sendCapRefusal(50, "s", "t") == null &&
                NovaMail.sendCapRefusal(51, "s", "t")!!.contains("51 recipients") &&
                NovaMail.sendCapRefusal(51, "s", "t")!!.contains("Nothing was sent")
        )
        check(
            "caps: subject 201 and text 20,001 are refused; at-cap values pass; the reply cap matches on text",
            NovaMail.sendCapRefusal(1, "s".repeat(201), "t")!!.contains("201 chars") &&
                NovaMail.sendCapRefusal(1, "s".repeat(200), "t") == null &&
                NovaMail.sendCapRefusal(1, "s", "t".repeat(20_001))!!.contains("20001 chars") &&
                NovaMail.sendCapRefusal(1, "s", "t".repeat(20_000)) == null &&
                NovaMail.replyCapRefusal("t".repeat(20_001)) != null &&
                NovaMail.replyCapRefusal("t".repeat(20_000)) == null
        )
        check(
            "send body: {to, subject, text} with cc/bcc only when present, one recipient as the bare address (helper shape), no html field",
            NovaMail.buildSendBody(listOf("a@x.io"), emptyList(), emptyList(), "S", "T").let {
                it.optString("to") == "a@x.io" && it.optString("subject") == "S" &&
                    it.optString("text") == "T" && !it.has("cc") && !it.has("bcc") && !it.has("html")
            } &&
                NovaMail.buildSendBody(listOf("a@x.io", "b@x.io"), listOf("c@x.io"), emptyList(), "S", "T").let {
                    it.optJSONArray("to")?.length() == 2 && it.optString("cc") == "c@x.io"
                }
        )

        // ---------- drafts ----------
        val draftBody = """{"draft_id":"dr-1","to":"a@x.io","subject":"Draft S","text":"draft body","in_reply_to":"<m@x>","created_at":"2026-11-20 08:00","updated_at":"2026-11-20 09:00"}"""
        val draft = NovaMail.parseDraft(200, draftBody)
        check(
            "drafts: a create/get body round-trips (id, to, subject, text, in_reply_to, timestamps)",
            draft.ok && draft.draft!!.draftId == "dr-1" && draft.draft.to == "a@x.io" &&
                draft.draft.subject == "Draft S" && draft.draft.text == "draft body" &&
                draft.draft.inReplyTo == "<m@x>" && draft.draft.updatedAt == "2026-11-20 09:00"
        )
        check(
            "drafts: the list shape parses and formats with draft ids",
            NovaMail.parseDraftList(200, """{"drafts":[$draftBody]}""").let {
                it.ok && it.drafts.size == 1 &&
                    NovaMail.formatDraftList("me@agentmail.to", it.drafts).contains("draft_id: dr-1")
            }
        )
        check(
            "drafts: update carries only the fields the args carry (omit = unchanged)",
            NovaMail.buildDraftUpdateBody(JSONObject().put("subject", "New")).let {
                it.has("subject") && !it.has("to") && !it.has("text")
            } &&
                NovaMail.buildDraftCreateBody(JSONObject().put("to", "a@x.io").put("in_reply_to", "<m@x>")).let {
                    it.optString("to") == "a@x.io" && it.optString("in_reply_to") == "<m@x>"
                }
        )
        check(
            "drafts: a 409 on update-while-sending is the named shared reason",
            NovaMail.parseDraft(409, "{}").let {
                !it.ok && it.reason.contains("HTTP 409") && it.reason.contains("sending")
            }
        )
        check(
            "drafts: draft-send success names the message it became and states the draft is gone",
            NovaMail.formatDraftSendSuccess("me@agentmail.to", sendBoth).let {
                it.contains("message <s@x>") && it.contains("draft is gone")
            }
        )

        // ---------- gate order (source pins) ----------
        // LD-4 re-pin (2026-11-22, prepared lane): the gate
        // helper split in two — gateVerdict carries the
        // awaitApproval call (the send packet needs the verdict
        // itself), and gateOrRefusal delegates to it, keeping
        // the mandated refusal shape byte-identical. The pin
        // asserts the same facts at their new seats.
        val gateHelper = slice(mailSrc, "private fun gateVerdict(")
        val refusalHelper = slice(mailSrc, "private fun gateOrRefusal(")
        check(
            "gate: the one gate helper calls NovaGate.awaitApproval on the messages cap, with the mandated refusal shape",
            gateHelper.contains("NovaGate.awaitApproval(\"messages\",") &&
                refusalHelper.contains("gateVerdict(label)") &&
                refusalHelper.contains("Email not sent — \${NovaGate.refusalText(verdict, \"Sending messages & email\")}.")
        )
        val sendSlice = slice(mailSrc, "fun runEmailSendTool(")
        // vc129 re-pin: the design's §7.1 seam extraction moved
        // the send path's caps/gate/transport into the one
        // sendMessageInternal the tool executor and the book's
        // send both ride; the ORDER pinned here is unchanged —
        // it is asserted at its new seat, and the executor is
        // pinned as a formatter over the seam with no transport
        // of its own.
        val sendInternalSlice = slice(mailSrc, "private fun sendMessageInternal(")
        // LD-4 re-pin (2026-11-22): the gate token at this seat
        // is gateVerdict( (see the gate-helper re-pin above);
        // the ORDER — caps, gate, transport — is unchanged,
        // with the LD-4 packet mint standing inside the gate's
        // wait between the caps and the verdict.
        check(
            "gate order (send): caps run before the gate, the gate before the send transport",
            sendInternalSlice.indexOf("sendCapRefusal(") >= 0 &&
                sendInternalSlice.indexOf("sendCapRefusal(") < sendInternalSlice.indexOf("gateVerdict(") &&
                sendInternalSlice.indexOf("gateVerdict(") < sendInternalSlice.indexOf("callMail(\"POST\"")
        )
        check(
            "gate order (send): the tool executor rides the one seam — it calls sendMessageInternal and carries no transport of its own (vc129)",
            sendSlice.contains("sendMessageInternal(") && !sendSlice.contains("callMail(")
        )
        val replySlice = slice(mailSrc, "fun runEmailReplyTool(")
        // LD-4 re-pin (2026-11-22): gateVerdict( is the gate
        // token at these seats too; the order is unchanged.
        check(
            "gate order (reply): cap before the gate, the gate before the reply transport",
            replySlice.indexOf("replyCapRefusal(") >= 0 &&
                replySlice.indexOf("replyCapRefusal(") < replySlice.indexOf("gateVerdict(") &&
                replySlice.indexOf("gateVerdict(") < replySlice.indexOf("callMail(\"POST\"")
        )
        val draftSendSlice = slice(mailSrc, "private fun runDraftSend(")
        check(
            "gate order (draft send): the gate runs before the draft-send transport (after the ungated draft read that names the label)",
            draftSendSlice.indexOf("gateVerdict(") >= 0 &&
                draftSendSlice.indexOf("gateVerdict(") < draftSendSlice.indexOf("callMail(\"POST\"")
        )
        var nonSendClean = true
        for (fn in listOf("private fun runDraftCreate(", "private fun runDraftList(", "private fun runDraftGet(", "private fun runDraftUpdate(", "private fun runDraftDelete(")) {
            val s = slice(mailSrc, fn)
            if (s.contains("gateOrRefusal") || s.contains("awaitApproval")) nonSendClean = false
        }
        check(
            "gate: draft create/list/get/update/delete contain NO gate call — only draft send is gated",
            nonSendClean
        )
        check(
            "drafts: the scheduled-send parameter name appears NOWHERE in NovaMail.kt (schema or executor) — excluded by design",
            !mailSrc.contains("send" + "_at") &&
                !NovaMail.toolOaEmailDraft().toString().contains("send" + "_at")
        )
        check(
            "schemas: the six builders name the six tools, in the ruled order, on both forms",
            listOf(
                NovaMail.toolOaEmailList(), NovaMail.toolOaEmailRead(), NovaMail.toolOaEmailSearch(),
                NovaMail.toolOaEmailSend(), NovaMail.toolOaEmailReply(), NovaMail.toolOaEmailDraft()
            ).map { it.getJSONObject("function").optString("name") } ==
                listOf("email_list", "email_read", "email_search", "email_send", "email_reply", "email_draft") &&
                listOf(
                    NovaMail.toolGEmailList(), NovaMail.toolGEmailRead(), NovaMail.toolGEmailSearch(),
                    NovaMail.toolGEmailSend(), NovaMail.toolGEmailReply(), NovaMail.toolGEmailDraft()
                ).map { it.optString("name") } ==
                listOf("email_list", "email_read", "email_search", "email_send", "email_reply", "email_draft")
        )
        for ((n, d) in listOf(
            "email_list" to NovaMail.EMAIL_LIST_DESC, "email_read" to NovaMail.EMAIL_READ_DESC,
            "email_search" to NovaMail.EMAIL_SEARCH_DESC, "email_send" to NovaMail.EMAIL_SEND_DESC,
            "email_reply" to NovaMail.EMAIL_REPLY_DESC, "email_draft" to NovaMail.EMAIL_DRAFT_DESC
        )) {
            println("INFO DESC $n = ${d.length} chars")
        }
        for ((n, t) in listOf(
            "email_list" to NovaMail.toolOaEmailList(), "email_read" to NovaMail.toolOaEmailRead(),
            "email_search" to NovaMail.toolOaEmailSearch(), "email_send" to NovaMail.toolOaEmailSend(),
            "email_reply" to NovaMail.toolOaEmailReply(), "email_draft" to NovaMail.toolOaEmailDraft()
        )) {
            println("INFO OA $n = ${t.toString().length} chars")
        }

        // ---------- identity / multi-inbox ----------
        val three = NovaSettingsEmail.parseInboxList(
            """{"inboxes":[{"address":"one@agentmail.to"},{"address":"two@agentmail.to"},{"email":"three@agentmail.to"}]}"""
        )
        check(
            "identity: a 3-inbox body parses to first + count 2 + both other addresses, in order",
            three.first == "one@agentmail.to" && three.otherCount == 2 &&
                three.others == listOf("two@agentmail.to", "three@agentmail.to")
        )
        check(
            "identity: a 1-inbox body has no others (and the verify path still names the first)",
            NovaSettingsEmail.parseInboxList("""{"inboxes":[{"address":"one@agentmail.to"}]}""").let {
                it.otherCount == 0 && it.others.isEmpty()
            } &&
                NovaSettingsEmail.parseVerifyResponse(200, """{"inboxes":[{"address":"one@agentmail.to"},{"address":"two@agentmail.to"}]}""").let {
                    it.ok && it.address == "one@agentmail.to"
                }
        )
        // The recorded note (settings-backed): init a host store.
        val storeDir = File(dir, "store")
        storeDir.mkdirs()
        NovaStore.init(storeDir)
        check(
            "identity: with no other inboxes recorded, the note is empty — no other-inbox wording anywhere",
            NovaSettingsEmail.otherInboxesNote().isEmpty() && NovaSettingsEmail.otherAddresses().isEmpty()
        )
        try {
            val s = NovaStore.settings()
            s.put(NovaSettingsEmail.KEY_INBOX_COUNT, 2)
            s.put(NovaSettingsEmail.KEY_OTHER_ADDRESSES, "[\"two@agentmail.to\",\"three@agentmail.to\"]")
            NovaStore.saveNow()
        } catch (e: Exception) {
        }
        check(
            "identity: with two others recorded, status and note name them as unseen (Track B §5 wording)",
            NovaSettingsEmail.otherAddresses() == listOf("two@agentmail.to", "three@agentmail.to") &&
                NovaSettingsEmail.otherInboxCount() == 2 &&
                NovaSettingsEmail.otherInboxesNote() ==
                "This account also holds 2 other inbox(es) — two@agentmail.to, three@agentmail.to — which Nova does not read or send from in this build."
        )

        // ---------- not-connected: pinned, with NO HTTP ----------
        var httpCalls = 0
        NovaMail.transportOverride = { _, _, _ -> httpCalls++; 200 to "{}" }
        val nc = NovaMail.NOT_CONNECTED_RESULT
        check(
            "not-connected: every tool returns the exact not-connected result in that state",
            NovaMail.runEmailListTool(JSONObject()) == nc &&
                NovaMail.runEmailReadTool(JSONObject().put("message_id", "<a@x>")) == nc &&
                NovaMail.runEmailSearchTool(JSONObject().put("query", "rent")) == nc &&
                NovaMail.runEmailSendTool(
                    JSONObject().put("to", "a@x.io").put("subject", "S").put("text", "T")
                ) == nc &&
                NovaMail.runEmailReplyTool(JSONObject().put("message_id", "<a@x>").put("text", "T")) == nc &&
                NovaMail.runEmailDraftTool(JSONObject().put("action", "list")) == nc &&
                NovaMail.runEmailDraftTool(JSONObject().put("action", "create").put("to", "a@x.io")) == nc &&
                NovaMail.runEmailDraftTool(JSONObject().put("action", "send").put("draft_id", "dr-1")) == nc
        )
        check(
            "not-connected: NO HTTP happened in that state (the counting transport seam never fired, the gate never parked)",
            httpCalls == 0
        )
        NovaMail.transportOverride = null

        // ---------- the door: transport + retired wording ----------
        check(
            "door: httpBearer is the generalised transport, mailKey is the door-owned accessor, verify rides httpBearer, the old GET-only caller is gone",
            doorSrc.contains("fun httpBearer(method: String, url: String, key: String, jsonBody: String? = null)") &&
                doorSrc.contains("fun mailKey()") &&
                doorSrc.contains("httpBearer(\"GET\", INBOXES_URL, key)") &&
                !doorSrc.contains("httpGetBearer") &&
                doorSrc.contains("fun parseInboxList(") &&
                doorSrc.contains("KEY_INBOX_COUNT") && doorSrc.contains("KEY_OTHER_ADDRESSES")
        )
        var retiredFound = false
        srcDir.listFiles()?.forEach { f ->
            if (f.isFile && (f.name.endsWith(".kt") || f.name.endsWith(".java"))) {
                val t = f.readText(Charsets.UTF_8)
                if (t.contains("NOT an email client") || t.contains("not an email client")) retiredFound = true
            }
        }
        check(
            "wording: the retired door wording appears NOWHERE in shipped src (docs side lands with Track DOC)",
            !retiredFound
        )

        if (failures > 0) {
            println("Vc118MailFixture: $failures FAILURES of $checks checks")
            kotlin.system.exitProcess(1)
        }
        println("Vc118MailFixture: ALL PASS ($checks checks)")
    }
}
