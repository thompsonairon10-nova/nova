package com.nova.agent

/**
 * NovaMessageForm — vc233 RE-FREEZE §MESSAGE-CHANGE-OBEDIENCE
 * (owner, 2026-12-04 19:08 EST: "make sure when I tell her
 * to change something with her messages she does it").
 *
 * The chat door for MESSAGE-FORM instructions: when he
 * tells her in chat to change something about HER MESSAGES
 * — whether her thoughts/narration stand in the chat, the
 * narration block, whether her work shows live — the
 * instruction is DONE, not just acknowledged: it writes the
 * real setting her rendering reads, the change stands from
 * that message on, and her reply names what changed.
 *
 * The settings bound here are the standing ones, in the
 * standing stores — no parallel store:
 *  - the narration block: [NARRATION_KEY] on the Settings
 *    store's settings leg (the same leg the Appearance
 *    sliders live on). The renderer reads it at rail
 *    formation time (NovaStepsView.railLineRecords'
 *    narration gate): OFF, thinking episodes form no line
 *    at all — live or settled; ON (the default, and the
 *    shipped behaviour before this door existed), the
 *    turn's narration stands as the ONE block of
 *    §NARRATION-BLOCK-ONLY-STAYS.
 *  - her work standing live: NovaPhoneHands.LIVE_KEY
 *    ("Show her work live"), written through
 *    NovaPhoneHands.setSavedLive — the Settings switch's
 *    own writer, so the switch and the chat door can never
 *    disagree.
 *
 * A message-form change her rendering has NO setting for
 * is claimed too, and answered plainly — never pretended
 * done (the master law: no fluff, all real runtime):
 *  - the Appearance family (ink/colour, font size, fade,
 *    bubbles, spacing, roundness) HAS settings — the
 *    Settings › Appearance sliders — but no chat road
 *    writes them; the reply says so and names the page.
 *  - the narration's LENGTH has no setting anywhere —
 *    the reply says so plain.
 *
 * Recognition is deliberately narrow (the localRoute
 * doors' discipline): a short message, a change verb, and
 * a message-form referent. Ordinary conversation and work
 * orders fall through to the brain untouched.
 */
object NovaMessageForm {

    /** The narration block's setting key — the Settings
     *  store's settings leg, beside the Appearance keys. */
    const val NARRATION_KEY = "narrationBlock"

    /** Whether the narration block stands in her messages.
     *  Default TRUE — the shipped form; an unreadable store
     *  reads as the shipped form, never as a hidden change. */
    fun narrationOn(): Boolean = try {
        NovaStore.settings().optBoolean(NARRATION_KEY, true)
    } catch (t: Throwable) {
        true
    }

    /** Write the narration setting (the settings leg's own
     *  save road, as NovaSettingsLook.setSetting writes). */
    fun setNarrationOn(on: Boolean) {
        try {
            NovaStore.settings().put(NARRATION_KEY, on)
            NovaStore.saveNow()
        } catch (t: Throwable) {
            // A failed save never breaks the chat; the reply
            // is formed from the read-back in tryHandle, so a
            // write that did not land is never claimed.
        }
    }

    /** What a message-form instruction asks for. */
    enum class Instruction {
        NARRATION_OFF, NARRATION_ON,
        WORK_LIVE_OFF, WORK_LIVE_ON,
        GAP_APPEARANCE, GAP_THOUGHT_LENGTH
    }

    /** Normalize an owner message for recognition:
     *  lowercased, whitespace collapsed, a leading "please"
     *  and trailing sentence punctuation stripped. Pure. */
    fun normalize(text: String): String {
        var t = text.trim().lowercase().replace(Regex("\\s+"), " ")
        if (t.startsWith("please ")) t = t.substring("please ".length)
        return t.trimEnd('.', '!', ' ').trim()
    }

    private val NARRATION_WORDS = listOf("thoughts", "thought", "thinking", "narration")

    private fun mentionsNarration(t: String): Boolean =
        NARRATION_WORDS.any { t.contains(it) } || t.contains("narration block")

    /**
     * Recognize a message-form instruction, or null — the
     * message is ordinary conversation or a work order and
     * falls through untouched. Pure.
     */
    fun instructionFor(text: String): Instruction? {
        val t = normalize(text)
        if (t.isEmpty() || t.length > 160) return null
        // ---- her work standing live (the standing switch) ----
        if (t == "show her work live" || t == "turn on show her work live" ||
            t == "show her work" || t == "turn on her work live"
        ) return Instruction.WORK_LIVE_ON
        if (t == "hide her work" || t == "stop showing her work" ||
            t == "turn off show her work live" || t == "show her work live off" ||
            t == "don't show her work" || t == "do not show her work"
        ) return Instruction.WORK_LIVE_OFF
        // ---- the narration block by its session name ----
        // "Keep the block" names the narration block with no
        // narration word in it (his words, 2026-12-04 19:06
        // EST — "I want that only": that = the block).
        if (Regex("^keep the (narration )?block\\b").containsMatchIn(t)) return Instruction.NARRATION_ON
        // ---- the narration block / her thoughts ----
        if (mentionsNarration(t)) {
            val off = Regex("^(take|get) (the |her |your |all )?(thoughts|thinking|narration)( block)? out\\b").containsMatchIn(t) ||
                Regex("^(remove|hide|drop|delete) (the |her |your )?(thoughts|thinking|narration)( block)?\\b").containsMatchIn(t) ||
                Regex("^no (more )?(thoughts|thinking|narration)\\b").containsMatchIn(t) ||
                Regex("^(stop|don't|do not|never) show(ing)? (me )?(the |her |your )?(thoughts|thinking|narration)\\b").containsMatchIn(t) ||
                Regex("^turn off (the )?(thoughts|thinking|narration)( block)?\\b").containsMatchIn(t) ||
                (t.contains("no thoughts") && (t.contains("take") || t.contains("remove") || t.contains("out")))
            if (off) return Instruction.NARRATION_OFF
            val on = Regex("^(show|restore) (me )?(the |her |your )?(thoughts|thinking|narration)( block)?\\b").containsMatchIn(t) ||
                Regex("^bring (the |her |your )?(thoughts|thinking|narration)( block)? back\\b").containsMatchIn(t) ||
                Regex("^put (the )?(thoughts|narration)( block)? back\\b").containsMatchIn(t) ||
                Regex("^turn on (the )?(thoughts|thinking|narration)( block)?\\b").containsMatchIn(t) ||
                t.contains("show her thoughts") || t.contains("show the narration")
            if (on) return Instruction.NARRATION_ON
            // A narration change with no visibility setting
            // behind it: its LENGTH. Claimed and answered
            // plain (no such setting exists anywhere).
            if (Regex("\\b(shorter|longer|shorten|lengthen|brief|2 lines|two lines|one line|fewer lines)\\b").containsMatchIn(t) &&
                Regex("\\b(make|keep|get|set|change)\\b").containsMatchIn(t)
            ) return Instruction.GAP_THOUGHT_LENGTH
        }
        // ---- the Appearance family: real settings, no chat road ----
        val formReferent = listOf(
            "her messages", "your messages", "her answers", "her replies",
            "her chat", "the chat", "her bubbles", "the bubbles"
        ).any { t.contains(it) }
        val formNoun = listOf(
            "color", "colour", "ink", "font", "fade", "bubble", "spacing", "roundness", "bigger", "smaller"
        ).any { t.contains(it) }
        val changeVerb = Regex("\\b(make|change|set|turn|put|give)\\b").containsMatchIn(t)
        if (formReferent && formNoun && changeVerb) return Instruction.GAP_APPEARANCE
        return null
    }

    /** The reply for an instruction, formed from the
     *  setting's state AFTER the write — a change that did
     *  not land is never claimed. Pure in (instruction,
     *  standing state). */
    fun replyFor(instr: Instruction, narrationOnNow: Boolean, liveNow: Boolean): String =
        when (instr) {
            Instruction.NARRATION_OFF ->
                if (!narrationOnNow)
                    "Done — the narration block is out of the chat. My thoughts no longer stand in my messages; my steps and my answers stand as before, and it stays out until you tell me to show my thoughts again."
                else
                    "I couldn't put that change down — the setting didn't take. Nothing changed; my narration block still stands."
            Instruction.NARRATION_ON ->
                if (narrationOnNow)
                    "Done — the narration block is back in the chat: one block for the turn's thoughts, standing with my steps, and it stays when the turn finishes."
                else
                    "I couldn't put that change down — the setting didn't take. Nothing changed; the narration block still stands out of the chat."
            Instruction.WORK_LIVE_ON ->
                if (liveNow)
                    "Done — \"Show her work live\" is on: my work stands in the chat as I do it. The same switch lives in Settings (Permissions, \"On your phone\")."
                else
                    "I couldn't put that change down — the setting didn't take. Nothing changed."
            Instruction.WORK_LIVE_OFF ->
                if (!liveNow)
                    "Done — \"Show her work live\" is off: my work no longer stands in the chat while I do it; the doing-line still runs, and my settled steps record still stands on the message. The same switch lives in Settings (Permissions, \"On your phone\")."
                else
                    "I couldn't put that change down — the setting didn't take. Nothing changed."
            Instruction.GAP_APPEARANCE ->
                "That one I can't do from a chat message. How my messages look — colour, font size, fade, bubbles, spacing — is set on the sliders in Settings › Appearance, and no chat road writes those. Set it there and it stands; tell me here about the narration block or my work standing live and I do those on the spot."
            Instruction.GAP_THOUGHT_LENGTH ->
                "That one I can't do: there's no setting anywhere for how long my thoughts run — no chat road and no Settings page writes one. What I can change right here is whether the narration block stands in the chat at all."
        }

    /**
     * The door: recognize a message-form instruction,
     * apply it to the real setting, and return her reply
     * (null — not claimed — for anything else). The reply
     * is formed from the read-back, so it states what
     * actually stands.
     */
    fun tryHandle(text: String): String? {
        val instr = instructionFor(text) ?: return null
        when (instr) {
            Instruction.NARRATION_OFF -> setNarrationOn(false)
            Instruction.NARRATION_ON -> setNarrationOn(true)
            Instruction.WORK_LIVE_OFF -> NovaPhoneHands.setSavedLive(false)
            Instruction.WORK_LIVE_ON -> NovaPhoneHands.setSavedLive(true)
            Instruction.GAP_APPEARANCE, Instruction.GAP_THOUGHT_LENGTH -> {
                // Nothing to write — the claim IS the answer.
            }
        }
        return replyFor(instr, narrationOn(), NovaPhoneHands.savedLive())
    }
}
