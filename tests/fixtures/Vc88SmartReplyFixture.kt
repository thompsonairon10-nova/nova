package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * vc88 Change 27 fixture — SMART REPLY (owner order
 * 2026-11-18 15:49 EST, style line confirmed 15:52 EST).
 *
 * Pins:
 *  (i) a message-notification relay carries the 3 styled
 *      suggestions — the pure seams evaluated: the drafting
 *      prompt builder includes the incoming text + the
 *      conversation context (app + sender) + the style
 *      samples; the relay-composition seam appends the
 *      numbered suggestions block (1/2/3 + the plain pick
 *      line); the drafting reply parser yields exactly the
 *      three styled replies and the draft system names the
 *      three styles in his verbatim block's words;
 *  (ii) the style profile is consulted — the prompt builder
 *      reads the samples (the store key is
 *      "textingStyleSamples", written by the sendUser seat);
 *      with an empty profile the fallback line is present
 *      instead (and absent when samples exist);
 *  (iii) no send without the gate — source-order pin: in
 *      NovaSmartReply.sendPicked the NovaGate check under
 *      cap "messages" (the SAME cap the existing reply leg
 *      in NovaPhoneTools uses) appears BEFORE the
 *      deliverReply call; the pick door exists in
 *      NovaChatDoors with its grammar, evaluated against
 *      NovaSmartReply.matchPick (1/2/3, exact text,
 *      "send: …", cancel, non-picks -> None, the standing
 *      "send it" door NOT swallowed);
 *  (iv) drafting failure leaves the relay intact — the
 *      composition seam treats suggestions as optional
 *      (null -> byte-identical relay) and an unparseable
 *      draft parses to null.
 *  Plus: the message classifier's truth table, the sample
 *  collector's cap, and the pending set's NovaPendingCards
 *  registration (kind "smartreply") evaluated live.
 *
 * Usage: Vc88SmartReplyFixture <tempdir> <lane-root>
 */
object Vc88SmartReplyFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        fun src(rel: String) = File(tree, rel).readText()
        val smartSrc = src("project/src/com/nova/agent/NovaSmartReply.kt")
        val chatSrc = src("project/src/com/nova/agent/NovaChat.kt")
        val doorsSrc = src("project/src/com/nova/agent/NovaChatDoors.kt")
        val phoneToolsSrc = src("project/src/com/nova/agent/NovaPhoneTools.kt")

        val suggestions = listOf("On my way, give me ten", "Traffic's undefeated, I swear", "I'll be there at 7.")

        // ---------- (i) the prompt builder ----------
        val samples = listOf("lol bet", "omw, 5 out")
        val prompt = NovaSmartReply.buildDraftPrompt("WhatsApp", "Mum", "Running late, where are you?", samples)
        check(
            "vc88 smartreply: prompt carries the incoming text + conversation context (app + sender)",
            prompt.contains("Running late, where are you?") && prompt.contains("WhatsApp") && prompt.contains("Mum")
        )
        check(
            "vc88 smartreply: prompt presents his samples as how he writes",
            prompt.contains("How he writes") && prompt.contains("lol bet") && prompt.contains("omw, 5 out")
        )
        check(
            "vc88 smartreply: prompt names the three styles in his verbatim block's words and order",
            prompt.contains("1. Natural and casual. 2. Funny and witty. 3. Confident and direct.") &&
                NovaSmartReply.STYLE_NAMES == listOf("Natural and casual", "Funny and witty", "Confident and direct") &&
                NovaSmartReply.DRAFT_SYSTEM.contains("Natural and casual") &&
                NovaSmartReply.DRAFT_SYSTEM.contains("Funny and witty") &&
                NovaSmartReply.DRAFT_SYSTEM.contains("Confident and direct")
        )

        // ---------- (i) the relay-composition seam ----------
        // vc140 (A4) RE-PIN (owner order 2026-11-21): the
        // canned relay sample carries the plain tail phrase.
        val relay = "Real quick — one thing came in that I haven't told you yet:\n- Heads up — from WhatsApp, just now: “Mum — Running late, where are you?” — still in your notifications."
        val carried = NovaSmartReply.relayWithSuggestions(relay, suggestions)
        check(
            "vc88 smartreply: the relay carries the 3 numbered suggestions + the plain pick line",
            carried.startsWith(relay) &&
                carried.contains("1. On my way, give me ten") &&
                carried.contains("2. Traffic's undefeated, I swear") &&
                carried.contains("3. I'll be there at 7.") &&
                carried.contains("Reply 1, 2 or 3 to send one — or write your own.") &&
                carried.indexOf("1. On my way") < carried.indexOf("2. Traffic") &&
                carried.indexOf("2. Traffic") < carried.indexOf("3. I'll be there")
        )
        check(
            "vc88 smartreply: the drafting parser yields exactly the three numbered replies",
            NovaSmartReply.parseSuggestions("1. On my way, give me ten\n2. Traffic's undefeated, I swear\n3. I'll be there at 7.") == suggestions
        )

        // ---------- (ii) the style profile ----------
        check(
            "vc88 smartreply: empty profile -> the plain fallback line is in the prompt (and samples are not claimed)",
            NovaSmartReply.buildDraftPrompt("WhatsApp", "Mum", "Hi", emptyList()).contains(NovaSmartReply.FALLBACK_STYLE_LINE) &&
                NovaSmartReply.FALLBACK_STYLE_LINE.contains("write like a real person texting, short and natural")
        )
        check(
            "vc88 smartreply: with samples the fallback line is gone",
            !prompt.contains(NovaSmartReply.FALLBACK_STYLE_LINE)
        )
        check(
            "vc88 smartreply: the samples live under the named store key and sendUser records them there",
            NovaSmartReply.SAMPLES_KEY == "textingStyleSamples" &&
                smartSrc.contains("root.optJSONArray(SAMPLES_KEY)") &&
                chatSrc.contains("NovaSmartReply.recordUserSample(intake.textToStore)")
        )
        val arr = JSONArray()
        for (i in 1..15) NovaSmartReply.collectSample(arr, "sample $i")
        check(
            "vc88 smartreply: the sample collector caps at 12, newest kept, blanks and slash commands skipped",
            arr.length() == NovaSmartReply.SAMPLES_CAP && arr.optString(0) == "sample 4" &&
                NovaSmartReply.collectSample(JSONArray(), "  ").length() == 0 &&
                NovaSmartReply.collectSample(JSONArray(), "/model").length() == 0 &&
                NovaSmartReply.samplesFrom(arr).size == 12
        )

        // ---------- classifier ----------
        check(
            "vc88 smartreply: message classification — msg category or a reply action is a message; neither is not",
            NovaSmartReply.isMessageNotification("msg", false) &&
                NovaSmartReply.isMessageNotification("", true) &&
                !NovaSmartReply.isMessageNotification("", false) &&
                !NovaSmartReply.isMessageNotification("alert", false) &&
                NovaSmartReply.isMessageRecord(JSONObject().put("category", "msg").put("canReply", false))
        )

        // ---------- (iii) no send without the gate ----------
        val sendPickedBody = smartSrc.substringAfter("fun sendPicked(").substringBefore("fun tryHandlePick(")
        check(
            "vc88 smartreply: sendPicked consults NovaGate under cap \"messages\" BEFORE deliverReply (source order)",
            sendPickedBody.contains("NovaGate.awaitApproval(") &&
                sendPickedBody.contains("\"messages\"") &&
                sendPickedBody.indexOf("NovaGate.awaitApproval(") in 0 until sendPickedBody.indexOf("deliverReply(set.notifKey") &&
                sendPickedBody.indexOf("deliverReply(set.notifKey") > 0
        )
        check(
            "vc88 smartreply: the gate cap is the SAME cap the existing notification-reply leg uses",
            phoneToolsSrc.contains("gateRefusal(\"messages\"")
        )
        check(
            "vc88 smartreply: deliverReply is the shipped listener reply plumbing, reached only from the gated leg",
            smartSrc.contains("NovaNotificationListener.reply(key, text)") &&
                smartSrc.split("deliverReply(set.notifKey").size - 1 == 1
        )
        check(
            "vc88 smartreply: the pick door is wired in NovaChatDoors behind the pending check",
            doorsSrc.contains("NovaSmartReply.hasPending() && NovaSmartReply.tryHandlePick(t)")
        )

        // ---------- (iii) the pick grammar, evaluated ----------
        check(
            "vc88 smartreply: grammar — 1/2/3 pick the numbered suggestion",
            NovaSmartReply.matchPick("1", suggestions) == NovaSmartReply.Pick.Chosen(suggestions[0]) &&
                NovaSmartReply.matchPick("2", suggestions) == NovaSmartReply.Pick.Chosen(suggestions[1]) &&
                NovaSmartReply.matchPick(" 3 ", suggestions) == NovaSmartReply.Pick.Chosen(suggestions[2])
        )
        check(
            "vc88 smartreply: grammar — the exact suggestion text picks it (case-insensitive)",
            NovaSmartReply.matchPick("on my way, give me ten", suggestions) == NovaSmartReply.Pick.Chosen(suggestions[0])
        )
        check(
            "vc88 smartreply: grammar — send: <his words> is a custom send; cancel drops the set",
            NovaSmartReply.matchPick("send: nah I'm staying in", suggestions) == NovaSmartReply.Pick.Custom("nah I'm staying in") &&
                NovaSmartReply.matchPick("cancel", suggestions) == NovaSmartReply.Pick.Cancel
        )
        check(
            "vc88 smartreply: grammar — ordinary talk and the standing send-it door are NOT picks",
            NovaSmartReply.matchPick("what's the weather", suggestions) == NovaSmartReply.Pick.None &&
                NovaSmartReply.matchPick("send it", suggestions) == NovaSmartReply.Pick.None &&
                NovaSmartReply.matchPick("4", suggestions) == NovaSmartReply.Pick.None
        )

        // ---------- pending set + Change 21 registration ----------
        NovaSmartReply.clearPending()
        val set = NovaSmartReply.PendingSet("key-1", "com.whatsapp", "WhatsApp", "Mum", suggestions, canReply = true)
        NovaSmartReply.setPending(set)
        check(
            "vc88 smartreply: the pending set registers with NovaPendingCards as kind smartreply",
            NovaSmartReply.hasPending() && NovaSmartReply.pending == set &&
                NovaPendingCards.snapshot().any { it.id == NovaSmartReply.PENDING_ID && it.kind == "smartreply" } &&
                NovaSmartReply.PENDING_KIND == "smartreply"
        )
        NovaSmartReply.clearPending()
        check(
            "vc88 smartreply: clearing the set clears its pending-card registration",
            !NovaSmartReply.hasPending() &&
                NovaPendingCards.snapshot().none { it.id == NovaSmartReply.PENDING_ID }
        )
        check(
            "vc88 smartreply: the relay door drafts in NovaChat only for message records, off the synchronous path",
            chatSrc.contains("NovaSmartReply.isMessageRecord(e)") &&
                chatSrc.contains("NovaSmartReply.draftForRecord(ctx, msgRec)") &&
                chatSrc.contains("NovaSmartReply.relayWithSuggestions(")
        )

        // ---------- (iv) drafting failure leaves the relay intact ----------
        check(
            "vc88 smartreply: suggestions optional in composition — null/empty leaves the relay byte-identical",
            NovaSmartReply.relayWithSuggestions(relay, null) == relay &&
                NovaSmartReply.relayWithSuggestions(relay, emptyList()) == relay &&
                NovaSmartReply.suggestionsBlock(null).isEmpty()
        )
        check(
            "vc88 smartreply: an unparseable or short draft parses to null (no suggestions, relay untouched)",
            NovaSmartReply.parseSuggestions("sure thing!") == null &&
                NovaSmartReply.parseSuggestions("1. only one\n2. only two") == null &&
                NovaSmartReply.parseSuggestions("") == null &&
                NovaSmartReply.parseSuggestions(null) == null
        )
        check(
            "vc88 smartreply: case (b) is honest in the send leg — no reply action short-circuits before any send",
            sendPickedBody.contains("NO_REPLY_ACTION") &&
                sendPickedBody.indexOf("NO_REPLY_ACTION") < sendPickedBody.indexOf("NovaGate.awaitApproval(")
        )

        if (failures > 0) {
            println("VC88-SMARTREPLY: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC88-SMARTREPLY: ALL PASS")
    }
}
