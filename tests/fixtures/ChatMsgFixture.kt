package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * ChatMsgFixture — host proof for the owner's chat-message spec
 * (2026-11-16 05:18 EST, fence F-AB), the parts the harness can
 * honestly reach:
 *  - the [[react:]] directive: parse + strip (present / absent /
 *    malformed), emoji validation;
 *  - the streaming guard: a leading directive is held out of the
 *    visible stream in ANY chunk split and never flashes, a
 *    non-directive head passes through verbatim, an incomplete
 *    head is released by flush() as ordinary text;
 *  - the reaction store: set / replace / clear on the message
 *    model through NovaChat.setReaction, her directive path
 *    landing on HIS last message only (applyReactionToLastUser /
 *    stripAndApplyReaction end to end);
 *  - the reply anchor: anchorReply sets the composer's pending
 *    quote, consumeReplyAnchor hands it to exactly one send,
 *    and the replyTo field rides the stored message;
 *  - bubble asymmetry as a render-model fact: NovaChat
 *    .isBubbleKind — the exact predicate messageView renders.
 *
 * vc59 additions (2026-11-16): F7 — the PC route
 * (surfaceResult) honours the directive end to end, reaction
 * calls partition out of the work round, and the taught line
 * strikes the contract's tool-call form; F8 — the message-
 * actions gate (NovaChat.showsMessageActions) is hers only.
 *
 * NOT proven here (census/device lines, named in
 * work/close-chatmsg.md): the system share sheet firing,
 * native text selection handles, the action row's pixels,
 * and the bubble/badge pixels. (The 2000 ms hold timing line
 * is RETIRED with the gesture itself — vc59 F8 supersedes the
 * 05:18 hold spec, owner 2026-11-16 09:56 EST.)
 *
 * Usage: ChatMsgFixture <tempdir> — hosts a throwaway NovaStore.
 */
object ChatMsgFixture {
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
        // ---------- directive parse + strip ----------
        val p1 = NovaChat.parseReactionDirective("[[react:❤️]] Great news!")
        check("directive present: emoji extracted", p1.emoji == "❤️")
        check("directive present: stripped, reply text kept", p1.text == "Great news!")
        val p2 = NovaChat.parseReactionDirective("[[react:👍]]")
        check("directive-only reply: emoji extracted, text empty", p2.emoji == "👍" && p2.text == "")
        val p3 = NovaChat.parseReactionDirective("Plain reply, no directive.")
        check("directive absent: text untouched, no emoji", p3.emoji == null && p3.text == "Plain reply, no directive.")
        val p4 = NovaChat.parseReactionDirective("[[react:]] hi")
        check("malformed (empty): not stripped, no emoji", p4.emoji == null && p4.text == "[[react:]] hi")
        val p5 = NovaChat.parseReactionDirective("[[react:hello]] hi")
        check("malformed (word, not emoji): not stripped, no emoji", p5.emoji == null && p5.text == "[[react:hello]] hi")
        val p6 = NovaChat.parseReactionDirective("[[react:❤️] hi")
        check("malformed (unclosed): not stripped, no emoji", p6.emoji == null && p6.text == "[[react:❤️] hi")
        val p7 = NovaChat.parseReactionDirective("[[options: Yes | No]]")
        check("a different directive is not a reaction", p7.emoji == null && p7.text == "[[options: Yes | No]]")
        val p8 = NovaChat.parseReactionDirective("Sure! [[react:❤️]]")
        check("directive not at the head is not a reaction", p8.emoji == null && p8.text == "Sure! [[react:❤️]]")
        check(
            "emoji validation: pictographs pass, words/blank fail",
            NovaChat.isReactionEmoji("😂") && NovaChat.isReactionEmoji("❤️") && NovaChat.isReactionEmoji("🙏") &&
                !NovaChat.isReactionEmoji("hello") && !NovaChat.isReactionEmoji("") && !NovaChat.isReactionEmoji("👍 👍")
        )

        // ---------- streaming guard ----------
        val f1 = NovaChat.ReactionStreamFilter()
        var visible1 = ""
        var flashed = false
        for (ch in "[[react:😂]]Hello world") {
            val out = f1.feed(ch.toString())
            if (out.contains("[[")) flashed = true
            visible1 += out
        }
        visible1 += f1.flush()
        check("stream char-by-char: directive never flashes", !flashed)
        check("stream char-by-char: visible text is the reply only", visible1 == "Hello world")
        check("stream char-by-char: emoji captured", f1.reactionEmoji == "😂")
        val f2 = NovaChat.ReactionStreamFilter()
        val v2 = f2.feed("[[rea") + f2.feed("ct:👍]]") + f2.feed("Done") + f2.flush()
        check("stream split chunks: stripped, emoji captured", v2 == "Done" && f2.reactionEmoji == "👍")
        val f3 = NovaChat.ReactionStreamFilter()
        val v3 = f3.feed("Hello ") + f3.feed("[[world]]") + f3.flush()
        check("stream non-directive head passes through verbatim", v3 == "Hello [[world]]" && f3.reactionEmoji == null)
        val f4 = NovaChat.ReactionStreamFilter()
        val v4 = f4.feed("[[react:hello]] hi") + f4.flush()
        check("stream malformed directive is ordinary text", v4 == "[[react:hello]] hi" && f4.reactionEmoji == null)
        val f5 = NovaChat.ReactionStreamFilter()
        val v5 = f5.feed("[[react:❤") + f5.flush()
        check("stream incomplete head flushes as text, no reaction", v5 == "[[react:❤" && f5.reactionEmoji == null)

        // ---------- bubbles on both message kinds (render-model fact) ----------
        // vc62 J5 correction C4 (Amendment 3, owner 2026-11-16
        // 17:32 EST, fence-recorded): the F-AB asymmetry is
        // superseded — her messages bubble too (flat grey);
        // notes still never bubble.
        check(
            "bubbles on his and her messages: user and nova bubble, note does not",
            NovaChat.isBubbleKind("user") && NovaChat.isBubbleKind("nova") && !NovaChat.isBubbleKind("note")
        )

        // ---------- store-backed behaviour ----------
        val dir = File(args[0])
        dir.mkdirs()
        File(dir, "nova_store").mkdirs()
        NovaStore.init(dir)
        NovaChat.newChat()
        val his = NovaChat.appendMessage("user", "I got the job!")
        // A Nova message straight onto the store array (the
        // funnel in appendMessage is a brain-reply concern, not
        // the message model's).
        val hers = JSONObject().put("id", "fx-nova-1").put("kind", "nova").put("text", "That is wonderful.").put("ts", 1L)
        NovaChat.messages().put(hers)

        // Her directive path lands on HIS message, not hers.
        val clean = NovaChat.stripAndApplyReaction("[[react:🎉]] So proud of you.")
        check("stripAndApplyReaction returns the clean reply", clean == "So proud of you.")
        check("her reaction stored on his message", his.optString("reaction") == "🎉")
        check("her reaction NOT stored on her own message", hers.optString("reaction", "") == "")

        // Owner path: set / replace / clear on any message.
        check("setReaction sets on her message (owner path, any message)", NovaChat.setReaction("fx-nova-1", "👍") && hers.optString("reaction") == "👍")
        check("setReaction replaces (one per message)", NovaChat.setReaction("fx-nova-1", "❤️") && hers.optString("reaction") == "❤️")
        check("setReaction clears with null", NovaChat.setReaction("fx-nova-1", null) && !hers.has("reaction"))
        check("setReaction on an unknown id is false", !NovaChat.setReaction("nope", "👍"))
        check("applyReactionToLastUser replaces her earlier pick", NovaChat.applyReactionToLastUser("🙏") && his.optString("reaction") == "🙏")
        check("reaction field rides the stored message JSON", NovaChat.messages().toString().contains("\"reaction\":\"🙏\""))

        // ---------- reply anchor ----------
        check("quoteForReply caps at 120 chars + ellipsis", NovaChat.quoteForReply("x".repeat(200)).length == 121 && NovaChat.quoteForReply("short") == "short")
        val snippet = NovaChat.anchorReply(his.optString("id"))
        check("anchorReply returns the source snippet", snippet == "I got the job!")
        check("anchorReply sets the pending quote the chip shows", NovaChat.pendingReplyQuote == "I got the job!")
        check("consumeReplyAnchor hands it to one send, then clears", NovaChat.consumeReplyAnchor() == "I got the job!" && NovaChat.consumeReplyAnchor() == null)
        check("anchorReply on an unknown id is null and sets nothing", NovaChat.anchorReply("nope") == null && NovaChat.pendingReplyQuote == null)
        NovaChat.anchorReply(his.optString("id"))
        val extra = JSONObject()
        NovaChat.consumeReplyAnchor()?.let { extra.put("replyTo", it) }
        val replyMsg = NovaChat.appendMessage("user", "Thank you!", extra)
        check("sent reply carries its source in the stored replyTo field", replyMsg.optString("replyTo") == "I got the job!")

        // ---------- vc59 (F7): reaction calls are chat acts, not work ----------
        val reactCall = NovaBrains.ToolCall("fx-c1", NovaChat.REACTION_TOOL_NAME, "{\"emoji\":\"❤️\"}")
        val workCall = NovaBrains.ToolCall("fx-c2", "sendToPC", "{\"task\":\"build it\"}")
        val (rOnly, wOnly) = NovaChat.splitReactionCalls(listOf(reactCall))
        check("vc59 F7: a reaction-only round partitions to zero work calls", rOnly.size == 1 && wOnly.isEmpty())
        val (rMix, wMix) = NovaChat.splitReactionCalls(listOf(reactCall, workCall))
        check(
            "vc59 F7: a mixed round keeps exactly the work call as work",
            rMix.size == 1 && wMix.size == 1 && wMix[0].name == "sendToPC" && !NovaChat.isReactionCall(workCall)
        )
        check(
            "vc59 F7: the taught line strikes the contract's tool-call form by name",
            NovaChat.REACTION_PROMPT.contains("nova.react_to_user_message") && NovaChat.REACTION_PROMPT.contains("superseded")
        )

        // ---------- vc59 (F7): the PC route honours the directive end to end ----------
        // On the shipped wiring surfaceResult stored the PC's
        // answer verbatim: the directive below would have shown
        // as raw text and no reaction would have landed.
        val hisPc = NovaChat.appendMessage("user", "The PC job finished!")
        NovaChat.surfaceResult(JSONObject().put("answer", "[[react:🎉]] All done on the PC.").put("status", "done"), "wifi")
        check("vc59 F7: PC-route directive lands on his latest message", hisPc.optString("reaction") == "🎉")
        val pcMsg = NovaChat.messages().optJSONObject(NovaChat.messages().length() - 1)
        check(
            "vc59 F7: PC-route stored text is clean (prefix kept, directive gone)",
            pcMsg?.optString("kind") == "nova" && pcMsg.optString("text") == "From your PC: All done on the PC."
        )
        val hisPc2 = NovaChat.appendMessage("user", "And the other job?")
        NovaChat.surfaceResult(JSONObject().put("answer", "Plain PC answer.").put("status", "done"), "wifi")
        check("vc59 F7: no-directive PC answer sets no reaction", hisPc2.optString("reaction", "") == "")
        val pcMsg2 = NovaChat.messages().optJSONObject(NovaChat.messages().length() - 1)
        check(
            "vc59 F7: no-directive PC answer stored untouched",
            pcMsg2?.optString("text") == "From your PC: Plain PC answer."
        )

        // ---------- vc59 (F8): the action-row gate ----------
        // DEFECT-FIX FREEZE RE-PIN, pre-freeze (2026-11-22): defect 1's chartered widening — the owner's
        // defect package gives his messages the one Copy/Share/Reply/Delete set too (the vc59 hers-only
        // form is superseded in place, as the implementation recorded). Notes never carry the row.
        check(
            "vc59 F8: action row gate — hers and his (nova yes; user yes; note never)",
            NovaChat.showsMessageActions("nova") && NovaChat.showsMessageActions("user") && !NovaChat.showsMessageActions("note")
        )

        // ---------- vc59 (F11): the composer action state machine ----------
        // Muse's behaviour, transition by transition. On the
        // vc58 face these modes did not exist: the glyph and
        // the tap were decided by busy alone, so working+typed
        // still stopped instead of sending.
        check(
            "vc59 F11: working + empty field → stop shown",
            NovaChat.composerAction(busy = true, hasText = false, hasAttachment = false, voiceActive = false) == "stop"
        )
        check(
            "vc59 F11: working + he types → flips back to send",
            NovaChat.composerAction(busy = true, hasText = true, hasAttachment = false, voiceActive = false) == "send"
        )
        check(
            "vc59 F11: working + attachment staged → send (attachment alone is sendable)",
            NovaChat.composerAction(busy = true, hasText = false, hasAttachment = true, voiceActive = false) == "send"
        )
        check(
            "vc59 F11: idle + text → send; idle + attachment → send",
            NovaChat.composerAction(busy = false, hasText = true, hasAttachment = false, voiceActive = false) == "send" &&
                NovaChat.composerAction(busy = false, hasText = false, hasAttachment = true, voiceActive = false) == "send"
        )
        check(
            "vc59 F11: idle + empty → the mic (D2 swap)",
            NovaChat.composerAction(busy = false, hasText = false, hasAttachment = false, voiceActive = false) == "mic"
        )
        check(
            "vc59 F11: a live voice note holds the mic slot in every state",
            NovaChat.composerAction(busy = true, hasText = false, hasAttachment = false, voiceActive = true) == "voice" &&
                NovaChat.composerAction(busy = false, hasText = true, hasAttachment = false, voiceActive = true) == "voice"
        )

        // ---------- vc60 G6: the scroll decision truth table ----------
        // Host proves the pure decision only; the after-layout
        // fullScroll timing / pixels are a device gate (named in
        // investigate-chat.md), exactly as F8's pixels are above.
        check(
            "vc60 G6: landing message + at bottom → bottom",
            NovaChat.scrollDecision(3, 4, 0, 0, wasAtBottom = true, chatChanged = false) == "bottom"
        )
        check(
            "vc60 G6: landing message + scrolled up → none (pill case)",
            NovaChat.scrollDecision(3, 4, 0, 0, wasAtBottom = false, chatChanged = false) == "none"
        )
        check(
            "vc60 G6: same counts → restore (plain re-render never moves him)",
            NovaChat.scrollDecision(4, 4, 1, 1, wasAtBottom = true, chatChanged = false) == "restore" &&
                NovaChat.scrollDecision(4, 4, 1, 1, wasAtBottom = false, chatChanged = false) == "restore"
        )
        check(
            "vc60 G6: live-only growth + at bottom → bottom (steps/thinking/dots stay in view)",
            NovaChat.scrollDecision(4, 4, 0, 1, wasAtBottom = true, chatChanged = false) == "bottom"
        )
        check(
            "vc60 G6: live-only growth + scrolled up → none",
            NovaChat.scrollDecision(4, 4, 0, 1, wasAtBottom = false, chatChanged = false) == "none"
        )
        check(
            "vc60 G6: chat switch → none, even with growth at bottom",
            NovaChat.scrollDecision(0, 9, 0, 2, wasAtBottom = true, chatChanged = true) == "none"
        )

        // ---------- UI DOTS-1 (owner order 2026-11-16
        // 20:40 EST): the vc60 G13 typing-dot phase-math block
        // is STRUCK with the dots themselves — NovaChat.
        // typingDotAlpha is removed from the tree (the Thinking
        // box is the working signal now). Gate-expectation
        // correction, pre-freeze; sign-off: the owner's DOTS-1
        // order. Recorded in FENCE-RECORD-UI.md. ----------

        if (failures == 0) {
            println("CHATMSG FIXTURE: ALL PASS")
        } else {
            println("CHATMSG FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
