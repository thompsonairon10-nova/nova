package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * ContextStripFixture — the Cabinet build's Episode 14
 * correction (owner ruling, 2026-11-24): the BUILD 69
 * context bubble strip counted the WRONG thing (messages)
 * and carried a Clear door he never asked for. The
 * corrected readout:
 *
 *  - the strip's number is TOKENS — the live context's
 *    counted tokens by the estimator of record
 *    (NovaChat.carriedTokensOf: NovaContextWindow
 *    .estimateTokens + per-message framing), asserted
 *    here against a known fixture context, by hand;
 *  - NO bubble: the readout sits FLAT on the model bar's
 *    one line — picker at one end, token count at the
 *    other (source-pinned order inside modelBar);
 *  - NO Clear/delete control anywhere on the readout;
 *    per-message Delete stands on its own road;
 *  - + / stop / send are ONE size (48dp boxes, source
 *    pinned equal), and send/stop render bare (no bubble
 *    behind them).
 *
 * Usage: ContextStripFixture <tempdir> <treeRoot>
 */
object ContextStripFixture {

    private var pass = 0
    private var fail = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        if (cond) {
            pass++
            println("PASS $name")
        } else {
            fail++
            println("FAIL $name :: $detail")
        }
    }

    private fun msg(kind: String, text: String): JSONObject =
        JSONObject().put("kind", kind).put("text", text)

    @JvmStatic
    fun main(args: Array<String>) {
        // ---------- CS1: the number is the counted tokens ----------
        // By hand: estimateTokens(t) = (len + 3) / 4, plus 4
        // framing per carried message (user/nova kinds only).
        // user, 40 chars -> 43/4 = 10, +4 = 14.
        // nova, 8 chars -> 11/4 = 2, +4 = 6.
        // a note-kind entry is not carried context: 0.
        val msgs = JSONArray()
            .put(msg("user", "x".repeat(40)))
            .put(msg("nova", "y".repeat(8)))
            .put(msg("note", "z".repeat(400)))
        check("CS1 carriedTokensOf counts the estimator of record over the carried kinds",
            NovaChat.carriedTokensOf(msgs) == 20L, "got ${NovaChat.carriedTokensOf(msgs)}")
        check("CS1 the strip line is that count, as tokens",
            NovaChat.contextTokenLine(msgs) == "20 tokens", NovaChat.contextTokenLine(msgs))

        // ---------- CS2: grouping + the empty context ----------
        val big = JSONArray().put(msg("user", "x".repeat(40_000)))
        check("CS2 a large count groups its thousands",
            NovaChat.contextTokenLine(big) == "10,004 tokens", NovaChat.contextTokenLine(big))
        check("CS2 an empty context reads zero",
            NovaChat.contextTokenLine(JSONArray()) == "0 tokens", NovaChat.contextTokenLine(JSONArray()))

        // ---------- CS3..CS7: the face, from the shipped source ----------
        val tree = if (args.size > 1) File(args[1]) else null
        check("CS3 the tree resolves for the census", tree != null && File(tree, "project/src/com/nova/agent/NovaMainActivity.kt").isFile, "args=${args.toList()}")
        if (tree != null) {
            val act = File(tree, "project/src/com/nova/agent/NovaMainActivity.kt").readText()
            check("CS3 the bubble strip is gone (no strip view, no Clear door, no message-count face)",
                !act.contains("contextStripView") && !act.contains("onContextClearTap") && !act.contains("Context · 0 messages"))
            val iRow = act.indexOf("modelBar.addView(modelRow)")
            val iSpacer = act.indexOf("modelBar.addView(ctxSpacer")
            val iToken = act.indexOf("modelBar.addView(contextTokenView)")
            check("CS4 picker and token count stand on the model bar's one line, at opposite ends",
                iRow >= 0 && iSpacer > iRow && iToken > iSpacer,
                "row=$iRow spacer=$iSpacer token=$iToken")
            check("CS5 the readout refreshes from the live chat's token line",
                act.contains("NovaChat.contextTokenLine(NovaChat.messages())"))
            check("CS6 + and send/stop boxes are one size (48dp), and send/stop render bare",
                act.contains("inputRow.addView(attachBtn, LinearLayout.LayoutParams(NovaUi.dp(this, 48), NovaUi.dp(this, 48)))") &&
                    act.contains("inputRow.addView(sendBtn, LinearLayout.LayoutParams(NovaUi.dp(this, 48), NovaUi.dp(this, 48)))") &&
                    !act.contains("inputRow.addView(sendBtn, LinearLayout.LayoutParams(NovaUi.dp(this, 56)") &&
                    act.contains("sendBtn.background = null"))
            check("CS7 per-message Delete stands on its own road",
                act.contains("action(\"Delete\")") &&
                    File(tree, "project/src/com/nova/agent/NovaChat.kt").readText().contains("fun deleteMessage(id: String)"))
        }

        println("CONTEXTSTRIP: $pass passed, $fail failed")
        if (fail > 0) System.exit(1)
    }
}
