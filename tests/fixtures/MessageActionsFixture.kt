package com.nova.agent

import java.io.File

/**
 * MessageActionsFixture — host proof for the SMALL MESSAGE
 * ACTIONS (BUILD 92, message-actions-small lane; owner's word
 * 2026-11-27: "Make the copy share and delete small so it can
 * fit and the messages"): the Copy / Share / Reply / Delete
 * pill row under a message shrinks so the four pills sit
 * small against the message instead of wearing a tall band
 * of their own.
 *
 * The change is numbers only, all inside
 * NovaMainActivity.addMessageActionsRow:
 *   BEFORE -> AFTER
 *   pill text        12f  -> 11f
 *   pill padding     10dp sides / 2dp top / 3dp bottom
 *                    -> 8dp sides / 1dp top / 2dp bottom
 *   gap between pills 6dp -> 5dp (rightMargin)
 *   row minimumHeight 40dp band -> GONE (no minimumHeight)
 *   row top padding  8dp  -> 4dp
 * Everything else stands: the four actions in their order,
 * their behaviour (clipboard / share sheet / reply anchor /
 * delete), the Delete confirm dialog word for word and pill
 * for pill, and the end-aligned form his messages take.
 *
 * Source-needle legs over the addMessageActionsRow REGION of
 * NovaMainActivity.kt. REGION CUT: from the index of
 * "private fun addMessageActionsRow" to the start of the
 * next top-level member after it — the earliest following
 * occurrence of "\n    private fun ", "\n    fun " or
 * "\n    override fun " (the nested `fun action` helper is
 * indented deeper and never matches); the cut includes the
 * full Delete confirm dialog, which lives inside the region.
 *
 * Legs:
 *  1. SMALL TEXT: the pill label is drawn at 11f; no 12f
 *     label remains in the region.
 *  2. SMALL PILL PADDING: the pill padding is 8/1/8/2 dp;
 *     the old 10/2/10/3 padding string is absent.
 *  3. SMALL GAP: the pill rightMargin is 5dp, not 6dp.
 *  4. NO ROW BAND: the region carries no "minimumHeight"
 *     at all — the vc93 40dp row band is gone.
 *  5. ROW TOP PADDING: the row's top padding is 4dp, not 8dp.
 *  6. FOUR ACTIONS IN ORDER: Copy, Share, Reply, Delete —
 *     all present, indices strictly increasing.
 *  7. BEHAVIOUR STANDS: Copy still sets the primary clip and
 *     notes "Copied."; Share still fires ACTION_SEND with the
 *     "Share message" chooser; Reply still anchors through
 *     anchorReply + showReplyChip; Delete still routes
 *     through NovaChat.deleteMessage and notes "Deleted.".
 *  8. DIALOG UNTOUCHED: the confirm still asks
 *     "Delete this message?" at 16f, and the dialog pill
 *     padding (12/5/12/6 dp) occurs exactly twice — the Keep
 *     button and the Delete button, unmoved by the shrink.
 *  9. END-ALIGNED FORM STANDS: the region still end-aligns
 *     on `endAligned`, and the full source still carries both
 *     call sites (his messages end-aligned, hers default).
 *
 * Usage: MessageActionsFixture <tempdir> <tree-root>
 */
object MessageActionsFixture {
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
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        val actFile = File(srcDir, "NovaMainActivity.kt")
        val act = if (actFile.isFile) actFile.readText() else ""

        // ---------- REGION CUT ----------
        val start = act.indexOf("private fun addMessageActionsRow")
        val cuts = listOf("\n    private fun ", "\n    fun ", "\n    override fun ")
            .map { if (start >= 0) act.indexOf(it, start + 1) else -1 }
            .filter { it > start }
        val end = cuts.minOrNull() ?: act.length
        val region = if (start >= 0) act.substring(start, end) else ""

        check("0.1 the addMessageActionsRow region is found", start >= 0 && region.isNotEmpty())
        check(
            "0.2 the region cut includes the full Delete dialog (dlg.show stands inside it)",
            region.contains("dlg.show()")
        )

        // ---------- 1. SMALL TEXT ----------
        check(
            "1.1 the pill label is drawn small — NovaUi.text(this, label, 11f, theme.muted)",
            region.contains("NovaUi.text(this, label, 11f, theme.muted)")
        )
        check(
            "1.2 no 12f pill label remains in the region",
            !region.contains("label, 12f")
        )

        // ---------- 2. SMALL PILL PADDING ----------
        check(
            "2.1 the pill padding is small — 8/1/8/2 dp",
            region.contains("v.setPadding(NovaUi.dp(this, 8), NovaUi.dp(this, 1), NovaUi.dp(this, 8), NovaUi.dp(this, 2))")
        )
        check(
            "2.2 the old 10/2/10/3 pill padding is absent",
            !region.contains("(this, 10), NovaUi.dp(this, 2), NovaUi.dp(this, 10), NovaUi.dp(this, 3)")
        )

        // ---------- 3. SMALL GAP ----------
        check(
            "3.1 the gap between pills is 5dp — lp.rightMargin = NovaUi.dp(this, 5)",
            region.contains("lp.rightMargin = NovaUi.dp(this, 5)")
        )
        check(
            "3.2 the old 6dp gap is absent",
            !region.contains("lp.rightMargin = NovaUi.dp(this, 6)")
        )

        // ---------- 4. NO ROW BAND ----------
        check(
            "4.1 the region carries no minimumHeight — the 40dp row band is gone",
            !region.contains("minimumHeight")
        )

        // ---------- 5. ROW TOP PADDING ----------
        check(
            "5.1 the row top padding is 4dp — row.setPadding(0, NovaUi.dp(this, 4), 0, 0)",
            region.contains("row.setPadding(0, NovaUi.dp(this, 4), 0, 0)")
        )
        check(
            "5.2 the old 8dp row top padding is absent",
            !region.contains("row.setPadding(0, NovaUi.dp(this, 8), 0, 0)")
        )

        // ---------- 6. FOUR ACTIONS IN ORDER ----------
        val iCopy = region.indexOf("action(\"Copy\")")
        val iShare = region.indexOf("action(\"Share\")")
        val iReply = region.indexOf("action(\"Reply\")")
        val iDelete = region.indexOf("action(\"Delete\")")
        check(
            "6.1 all four actions stand — Copy, Share, Reply, Delete",
            iCopy >= 0 && iShare >= 0 && iReply >= 0 && iDelete >= 0
        )
        check(
            "6.2 the four actions stand in order (indices strictly increasing)",
            iCopy >= 0 && iCopy < iShare && iShare < iReply && iReply < iDelete
        )

        // ---------- 7. BEHAVIOUR STANDS ----------
        check(
            "7.1 Copy still sets the primary clip and notes \"Copied.\"",
            region.contains("setPrimaryClip") && region.contains("Copied.")
        )
        check(
            "7.2 Share still fires ACTION_SEND with the \"Share message\" chooser",
            region.contains("Intent.ACTION_SEND") && region.contains("Share message")
        )
        check(
            "7.3 Reply still anchors through anchorReply + showReplyChip",
            region.contains("anchorReply") && region.contains("showReplyChip")
        )
        check(
            "7.4 Delete still routes through NovaChat.deleteMessage and notes \"Deleted.\"",
            region.contains("NovaChat.deleteMessage(id)") && region.contains("Deleted.")
        )

        // ---------- 8. DIALOG UNTOUCHED ----------
        check(
            "8.1 the confirm still asks \"Delete this message?\" at 16f",
            region.contains("\"Delete this message?\", 16f")
        )
        val dialogPad = "NovaUi.dp(this, 12), NovaUi.dp(this, 5), NovaUi.dp(this, 12), NovaUi.dp(this, 6)"
        check(
            "8.2 the dialog pill padding (12/5/12/6 dp) occurs exactly twice — Keep + Delete",
            region.split(dialogPad).size - 1 == 2
        )

        // ---------- 9. END-ALIGNED FORM STANDS ----------
        check(
            "9.1 the region still end-aligns on endAligned",
            region.contains("if (endAligned) row.gravity = Gravity.END")
        )
        check(
            "9.2 both call sites stand — his messages end-aligned, hers default",
            act.contains("addMessageActionsRow(wrap, m, endAligned = true)") &&
                act.contains("if (NovaChat.showsMessageActions(kind)) addMessageActionsRow(wrap, m)")
        )

        if (failures == 0) {
            println("MESSAGE-ACTIONS FIXTURE: ALL PASS")
        } else {
            println("MESSAGE-ACTIONS FIXTURE: $failures FAIL")
            kotlin.system.exitProcess(1)
        }
    }
}
