package com.nova.agent

import java.io.File

/**
 * ThinkingOutFixture — host proof for the thinking-out
 * build (owner order 2026-11-27 02:58 EST: "Now take out
 * the thinking box from the chat messages").
 *
 * The order names ONE surface: the thinking box in the
 * chat messages — the bullet-summary box that rendered
 * her thinking live at the chat list's tail (the THINKING
 * item) and settled above her bubble in messageView.
 * Both renderings are removed. Everything else stands:
 * her thinking still happens and the record still keeps
 * it (NovaChat.liveThinkingEpisodes, each message's
 * episodes, NovaStepsView's record seams), and the
 * under-logo STEP LINE — a different surface, his design —
 * still renders its thinking tier (NovaChat
 * .zoneThinkingStepFor → NovaUnderLogo.thinkingLineFor).
 *
 * Pins:
 *  (a) behaviour, host-evaluated on the pure list model:
 *      a live input carrying a thinking version builds NO
 *      THINKING item — the live tail is messages, WORKING,
 *      STREAM, DIFFS and nothing else; a thinking version
 *      without a live turn raises no box either. (These
 *      legs FAIL on the vc174 base, which emits THINKING.)
 *  (b) the id space stands: Kind.THINKING and its stable
 *      id stay kind-separated (the HELLO precedent — the
 *      emission is gone, the Kind is not).
 *  (c) source shape: NovaMainActivity carries ZERO
 *      thinkingRecordView call sites (the live bind arm
 *      binds an empty view; messageView adds no thinking
 *      record above her bubble), and NovaChatListModel's
 *      buildItems carries no THINKING emission.
 *  (d) the step line's thinking tier stands: NovaChat
 *      still feeds zoneThinkingStepFor from
 *      NovaUnderLogo.thinkingLineFor, and the line itself
 *      still reads "Thinking", host-evaluated.
 *  (e) the record stands: NovaStepsView still carries
 *      thinkingTexts + thinkingRecordView (the kept
 *      record's machinery), and NovaChat still carries
 *      liveThinkingEpisodes.
 *
 * What this does NOT prove: the chat face on his phone —
 * his eye is the device gate.
 *
 * Usage: ThinkingOutFixture <tempdir> <treeRoot>
 */
object ThinkingOutFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            println("FAIL $name")
            failures++
        }
    }

    private fun input(
        msgs: List<NovaChatListModel.MsgSnap> = emptyList(),
        live: Boolean = false,
        think: Long = 0L,
        stream: Long = 0L,
        diffs: Long = 0L
    ) = NovaChatListModel.Input(
        "chat-a", msgs, emptyList(), emptyList(), null, null, 0L,
        live, think, stream, diffs
    )

    private fun snap(id: String, v: Long = 1L) = NovaChatListModel.MsgSnap(id, v)

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        fun src(name: String): String =
            File(root, "project/src/com/nova/agent/$name").readText()
        val mainSrc = src("NovaMainActivity.kt")
        val modelSrc = src("NovaChatListModel.kt")
        val chatSrc = src("NovaChat.kt")
        val stepsViewSrc = src("NovaStepsView.kt")

        // ---------- (a) behaviour: the box never builds ----------
        check(
            "behaviour: a live turn with thinking builds NO thinking item — the tail is messages, WORKING, STREAM, DIFFS only",
            NovaChatListModel.buildItems(
                input(msgs = listOf(snap("m1")), live = true, think = 5L, stream = 7L, diffs = 9L)
            ).map { it.kind } == listOf(
                NovaChatListModel.Kind.MESSAGE, NovaChatListModel.Kind.WORKING,
                NovaChatListModel.Kind.STREAM, NovaChatListModel.Kind.DIFFS
            )
        )
        check(
            "behaviour: a thinking version with no live turn raises no box either",
            NovaChatListModel.buildItems(
                input(msgs = listOf(snap("m1")), live = false, think = 5L)
            ).map { it.kind } == listOf(NovaChatListModel.Kind.MESSAGE)
        )
        check(
            "behaviour: a settled thread is exactly its messages (no thinking item at rest)",
            NovaChatListModel.buildItems(
                input(msgs = listOf(snap("m1"), snap("m2")), think = 3L)
            ).all { it.kind == NovaChatListModel.Kind.MESSAGE }
        )

        // ---------- (b) the id space stands ----------
        check(
            "id space: Kind.THINKING's stable id still stands kind-separated from a message id",
            NovaChatListModel.stableIdFor(NovaChatListModel.Kind.THINKING, "x") !=
                NovaChatListModel.stableIdFor(NovaChatListModel.Kind.MESSAGE, "x")
        )

        // ---------- (c) source shape: no render site survives ----------
        check(
            "wiring: NovaMainActivity carries ZERO thinkingRecordView call sites (live arm + settled message alike)",
            mainSrc.split("NovaStepsView.thinkingRecordView(this").size - 1 == 0
        )
        check(
            "wiring: buildItems carries no THINKING emission",
            !modelSrc.contains("out.add(Item(Kind.THINKING")
        )

        // ---------- (d) the step line's thinking tier stands ----------
        check(
            "step line: NovaChat still feeds the zone's thinking tier (zoneThinkingStepFor stands)",
            chatSrc.contains("fun zoneThinkingStepFor") &&
                chatSrc.contains("NovaUnderLogo.thinkingLineFor()")
        )
        check(
            "step line: the under-logo thinking line still reads \"Thinking\", host-evaluated",
            NovaUnderLogo.thinkingLineFor() == "Thinking"
        )

        // ---------- (e) the record stands ----------
        check(
            "record: NovaStepsView still carries the kept record's machinery (thinkingTexts + the record builder)",
            stepsViewSrc.contains("fun thinkingTexts") &&
                stepsViewSrc.contains("fun thinkingRecordView")
        )
        check(
            "record: NovaChat still carries the live thinking record (liveThinkingEpisodes)",
            chatSrc.contains("liveThinkingEpisodes")
        )

        if (failures == 0) {
            println("THINKING-OUT FIXTURE: ALL PASS")
        } else {
            println("THINKING-OUT FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
