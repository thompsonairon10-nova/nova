package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Vc159OptionsCardFixture — host proof for BUILD 67, item 4:
 * SUGGESTION CARDS RESTORE (charter:
 * nova-67-charter/DEFECT-suggestion-cards-not-showing.md;
 * design + diagnosis: the lane's DESIGN.md item 4).
 *
 * The diagnosis of record: the card machinery stands whole
 * (parse → append door → render → tap); the SUPPLY dried
 * up — no shipped prompt source taught the [[options:]]
 * form. The restore re-teaches it (OPTIONS_PROMPT) and this
 * fixture pins the whole road end to end at the pure seams:
 *
 *  C1  the teaching stands in both assemblies (the cloud
 *      runTurn system and the local brain's localSystem,
 *      both NovaFallback compositions).
 *  C2  a model-style answer raises the card: splitOptions
 *      lifts the options out and the visible text carries
 *      no markup; a plain answer raises nothing.
 *  C3  THE CHARTER LEG (record level): a suggestion raised
 *      in a turn lands on the stored message through the
 *      real append door — the record carries `options`,
 *      the text is markup-free — so the card renders; and
 *      the record still carries the card after a settle-
 *      shaped round trip (the settle review's markup
 *      protection is source-pinned: a markup answer is
 *      recorded, never rewritten).
 *  C4  the tap lands: an unanswered card reads as the
 *      chat's live marker; recording his pick
 *      (`chosenOption`, the write chooseOption makes)
 *      clears it — and chooseOption's own seams (the pick
 *      recorded, the reminder branch, the sendUser
 *      re-entry) are source-pinned.
 *  C5  the render seam stands: both messageView branches
 *      call addOptionsRow and `options` rides the
 *      message-version stamp's array riders.
 */
object Vc159OptionsCardFixture {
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

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        File(dir, "nova_store").mkdirs()
        NovaStore.init(dir)
        val tree = File(args[1])
        val srcDir = File(tree, "project/src/com/nova/agent")
        val chat = File(srcDir, "NovaChat.kt").readText()
        val fallback = File(srcDir, "NovaFallback.kt").readText()
        val activity = File(srcDir, "NovaMainActivity.kt").readText()

        // ---------- C1: the teaching ----------
        check("C1 OPTIONS_PROMPT teaches the card form (the markup, his tap is the answer)",
            NovaChat.OPTIONS_PROMPT.contains("[[options:") && NovaChat.OPTIONS_PROMPT.contains("his tap IS his answer"))
        check("C1 the cloud assembly appends it beside the reaction directive",
            chat.contains("REACTION_PROMPT + OPTIONS_PROMPT"))
        check("C1 the local assembly appends it in both localSystem compositions",
            fallback.split("NovaChat.OPTIONS_PROMPT").size - 1 >= 2,
            "count=${fallback.split("NovaChat.OPTIONS_PROMPT").size - 1}")

        // ---------- C2: the parse raises the card ----------
        val (visible, opts) = NovaChat.splitOptions(
            "I can post that clip now, or hold it for the morning. [[options: Post it now | Hold it for the morning]]"
        )
        check("C2 a model-style answer raises the card's options",
            opts == listOf("Post it now", "Hold it for the morning"), opts.toString())
        check("C2 the visible text carries no markup",
            !visible.contains("[[options:") && visible.contains("or hold it for the morning"), visible)
        val (plainVisible, plainOpts) = NovaChat.splitOptions("The file is saved in Downloads.")
        check("C2 a plain answer raises nothing and passes untouched",
            plainOpts.isEmpty() && plainVisible == "The file is saved in Downloads.")

        // ---------- C3: the append door + settle survival ----------
        NovaChat.appendMessage(
            "nova",
            "Want me to post it now?[[options: Post it now | Not yet]]"
        )
        val msgs = NovaChat.messages()
        val last = msgs.optJSONObject(msgs.length() - 1)
        check("C3 the append door stores the card on the message record",
            last != null && last.optJSONArray("options")?.length() == 2 &&
                last.optJSONArray("options")?.optString(0) == "Post it now",
            last?.toString() ?: "no message")
        check("C3 the stored text is markup-free (the card is the form, not text)",
            last != null && !last.optString("text").contains("[[options:"), last?.optString("text") ?: "")
        // A settle-shaped round trip: the record is re-read
        // from its own JSON (the store's persistence shape) —
        // the card must still stand, unchosen.
        val roundTripped = JSONObject(last.toString())
        check("C3 the card survives a record round trip, still unchosen",
            roundTripped.optJSONArray("options")?.length() == 2 && !roundTripped.has("chosenOption"))
        check("C3 the settle review protects markup answers (recorded, never rewritten)",
            chat.contains("reviewMarkupCarrying") &&
                chat.contains("It carries card/attachment markup, so it was recorded, not rewritten"))

        // ---------- C4: the tap lands ----------
        val chatRecord = JSONObject()
            .put("id", "chat-c4")
            .put("messages", JSONArray().put(
                JSONObject().put("kind", "nova").put("text", "Want me to post it now?")
                    .put("options", JSONArray(listOf("Post it now", "Not yet")))
            ))
        check("C4 an unanswered card is the chat's live marker",
            NovaChatSummaries.liveMarkers(chatRecord, System.currentTimeMillis())
                .contains("unanswered-options-card"))
        val picked = JSONObject(chatRecord.toString())
        picked.optJSONArray("messages").optJSONObject(0).put("chosenOption", "Post it now")
        check("C4 recording his pick clears the live marker",
            !NovaChatSummaries.liveMarkers(picked, System.currentTimeMillis())
                .contains("unanswered-options-card"))
        check("C4 chooseOption records the pick and re-enters it as his message",
            chat.contains("fun chooseOption(") && chat.contains("put(\"chosenOption\", option)") &&
                chat.contains("sendUser(option)"))
        check("C4 the untimed-reminder pick completes through the same tap",
            chat.contains("pendingReminderMsgId == messageId"))

        // ---------- C5: the render seam ----------
        check("C5 both messageView branches render the options row",
            activity.split("addOptionsRow(wrap, m)").size - 1 >= 2,
            "count=${activity.split("addOptionsRow(wrap, m)").size - 1}")
        check("C5 the options rider rides the message-version stamp",
            activity.contains("MESSAGE_ARRAY_RIDERS") && activity.contains("\"options\""))

        println("VC159 OPTIONSCARD SUMMARY: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
