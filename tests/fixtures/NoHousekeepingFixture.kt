package com.nova.agent

import java.io.File

/**
 * NoHousekeepingFixture — host proof for §NO-HOUSEKEEPING
 * (build 147; owner's order 2026-12-06: "I dont want no house
 * keeping notes in the chat", pulled forward out of the held
 * build 142 list on 2026-12-07).
 *
 * The rule: system housekeeping — the permanent-budget demotion
 * ("Filed some standing memory — my permanent context passed
 * its limit…") — still HAPPENS and still RECORDS (the demotion
 * in NovaContext.systemPrompt, its one ("memory","demote")
 * journal record, the cabinet/logs), but it must NOT render as
 * an item in the chat thread. The stop is at the paint seam in
 * NovaChat: the pending line is still consumed (drained, so it
 * never lingers), and nothing is appended.
 *
 * Pins are source pins on the shipped seams plus pure-text pins
 * on the surviving machinery (the assembly itself needs an
 * Android Context and cannot run host-side — the same limit
 * Vc108PermanentBudgetFixture records for its glue legs).
 *
 * Usage: NoHousekeepingFixture <tempdir> <tree-root>
 */
object NoHousekeepingFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, ok: Boolean, detail: Any? = "") {
        if (ok) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    private fun treeRoot(args: Array<String>): File? {
        val candidates = ArrayList<File>()
        for (a in args) {
            candidates.add(File(a))
            candidates.add(File(a, "tree"))
        }
        for (c in candidates) {
            if (File(c, "project/src/com/nova/agent/NovaChat.kt").isFile) return c
        }
        return null
    }

    @JvmStatic
    fun main(args: Array<String>) {
        // ---- the machinery still stands (pure-text pins) ----
        check(
            "hk.demoted-line-text-unchanged",
            NovaPermanentBudget.demotedLine(3, 300).let {
                it.contains("Filed some standing memory") &&
                    it.contains("oldest 3 item(s)") && it.contains("Nothing is deleted")
            }
        )
        check(
            "hk.journal-text-unchanged",
            NovaPermanentBudget.journalText(3, 300, listOf("T1"), false).let {
                it.contains("demoted 3 item(s)") && it.contains("still on file, retrievable by search")
            }
        )
        check(
            "hk.consume-on-empty-is-null",
            NovaContext.consumeDemotionLine() == null
        )

        // ---- source pins on the shipped seams ----
        val root = treeRoot(args)
        if (root == null) {
            println("SKIP hk source legs: production source tree not readable from the harness host")
            println("NO-HOUSEKEEPING: $passes passed, $failures failed")
            if (failures > 0) kotlin.system.exitProcess(1)
            return
        }
        val chatSrc = File(root, "project/src/com/nova/agent/NovaChat.kt").readText()
        val ctxSrc = File(root, "project/src/com/nova/agent/NovaContext.kt").readText()

        check(
            "hk.chat-no-longer-paints-the-demotion-line",
            !chatSrc.contains("appendMessage(\"note\", line, chatId = ctx.chatId)"),
            "the demotion line is still appended as a chat note"
        )
        check(
            "hk.chat-still-drains-the-pending-line",
            chatSrc.contains("NovaContext.consumeDemotionLine()"),
            "the paint seam no longer consumes the pending line"
        )
        check(
            "hk.no-chat-site-appends-the-filed-line",
            !chatSrc.contains("demotedLine("),
            "NovaChat builds the housekeeping line itself"
        )
        check(
            "hk.context-still-files-and-journals",
            ctxSrc.contains("pendingDemotionLine = NovaPermanentBudget.demotedLine(demotedCount, demotedChars)") &&
                ctxSrc.split("\"memory\", \"demote\"").size - 1 == 1,
            "the demotion machinery or its one journal site moved"
        )
        check(
            "hk.context-still-applies-demotions",
            ctxSrc.contains("NovaPermanentBudget.applyDemotions(mems, goals, plan.demoteIds)"),
            "the demotion itself no longer happens"
        )

        println("NO-HOUSEKEEPING: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
