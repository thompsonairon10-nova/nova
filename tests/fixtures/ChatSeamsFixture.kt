package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * ChatSeamsFixture — host proof for the W-CHATSEAMS pass
 * (the NovaChat/NovaBrains seam landings), the parts the
 * harness can honestly reach:
 *  - SELF-KNOWLEDGE TOOL: REMOVED (vc90 Change 3b, owner order
 *    2026-11-18 20:45 EST) — the F-AF §1 pins that stood here
 *    (toolOaSelf/toolGSelf shapes, the consult_self dispatch
 *    branch, the S3 prompt line, the consultSelf routing body)
 *    are replaced by negative pins proving no declaration,
 *    dispatch branch or call site remains;
 *  - CONTEXT WINDOW (F-AG, close-selfheal.md §5.3):
 *    historyMessages returns the FULL history (the last-21 cut
 *    is gone), and NovaChat.windowHistory — the exact helper
 *    runTurn sends through — across offered < ceiling,
 *    offered > ceiling, unstated = untrimmed, and the local
 *    brain's unstated case, with the stored transcript
 *    byte-identical afterwards;
 *  - STOREDNOTE LINE (F-AC, close-uploads.md): a single binary
 *    attachment's storedNote is visible in NovaChat.userContent
 *    when the record carries no text;
 *  - FALLBACK DIRECTIVE (F-AB, close-chatmsg.md §6.1): the
 *    local brain's prompt assembly carries NovaChat
 *    .REACTION_PROMPT (source-level proof — the engine leg
 *    itself is device-only; the parse/store leg is proven by
 *    ChatMsgFixture);
 *  - SELF-HEAL REPORT PATH (verify only): NovaChat.surfaceNote
 *    — the door NovaSelfHeal.deliverReports lands through —
 *    appends the report as a note in chat.
 *
 * Usage: ChatSeamsFixture <tempdir> <laneRoot>
 */
object ChatSeamsFixture {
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
        val lane = File(args[1])
        val srcDir = File(lane, "project/src/com/nova/agent")
        val brainsSrc = File(srcDir, "NovaBrains.kt").readText(Charsets.UTF_8)
        val chatSrc = File(srcDir, "NovaChat.kt").readText(Charsets.UTF_8)
        val fallbackSrc = File(srcDir, "NovaFallback.kt").readText(Charsets.UTF_8)
        val actSrc = File(srcDir, "NovaMainActivity.kt").readText(Charsets.UTF_8)

        // ---------- 1. self-knowledge tool: REMOVED (vc90 Change 3b) ----------
        // vc90 gate-expectation correction, pre-freeze (owner order
        // 2026-11-18 20:45 EST, Change 3): the consult_self tool, its
        // NovaBrains definitions, its executeTool dispatch branch,
        // the S3 prompt line and the NovaChat.consultSelf routing
        // body are REMOVED root-and-branch with the self-knowledge
        // corpus. The pins below prove the absence at code shape
        // (the removal comments in the sources name the tool in
        // prose; no declaration, dispatch branch or call site
        // remains), and Vc90RemovalCensusFixture carries the
        // shipped-file census.
        check(
            "vc90 change3b: NovaBrains declares no self tool (no toolOaSelf/toolGSelf/SELF_DESC)",
            !brainsSrc.contains("fun toolOaSelf") && !brainsSrc.contains("fun toolGSelf") &&
                !brainsSrc.contains("SELF_DESC =")
        )
        check(
            "vc90 change3b: NovaChat has no consult_self dispatch branch and no consultSelf body",
            !chatSrc.contains("\"consult_self\" ->") && !chatSrc.contains("fun consultSelf") &&
                !chatSrc.contains("consultSelf(NovaSelf.load")
        )
        check(
            "vc90 change3b: NovaFallback's self-consult leg is gone (no selfConsultText/promptWithSelfExcerpt)",
            !fallbackSrc.contains("fun selfConsultText") && !fallbackSrc.contains("fun promptWithSelfExcerpt")
        )
        check(
            "vc90 change3b: a stale consult_self call lands on the plain unknown-tool refusal",
            chatSrc.contains("Unknown tool: ") && !chatSrc.contains("\"consult_self\" ->")
        )

        // ---------- 3. storedNote in userContent ----------
        val note = "stored exactly on this phone as attachment a1 (3 KB, SHA-256 abcd…); its bytes are kept whole and can be read back"
        val binAtt = JSONObject().put("name", "firmware.bin").put("storedNote", note)
        check(
            "userContent: a single binary's storedNote is visible when it carries no text",
            NovaChat.userContent("Here is the file", binAtt) == "Here is the file\n\n[Attachment: firmware.bin]\n$note"
        )
        val textAtt = JSONObject().put("name", "notes.txt").put("text", "hello text").put("storedNote", note)
        val textOut = NovaChat.userContent("Here", textAtt)
        check(
            "userContent: a text record still rides its text (storedNote is the no-text seam only)",
            textOut == "Here\n\n[Attachment: notes.txt]\nhello text"
        )
        check(
            "userContent: a binary with no storedNote keeps the plain attachment line",
            NovaChat.userContent("Here", JSONObject().put("name", "firmware.bin")) == "Here\n\n[Attachment: firmware.bin]"
        )
        check(
            "userContent: no attachment is the text untouched",
            NovaChat.userContent("plain", null) == "plain"
        )

        // ---------- 4. fallback directive teaching (source-level) ----------
        // vc89 Change 11 re-pin (pre-freeze, coordinator sign-off,
        // reason of record): the pinned call shape below replaced
        // "bridge.localBrainStart(p, LM_SYSTEM + NovaChat.REACTION_PROMPT, userText)"
        // because Change 11 composes the local system prompt as
        // localSystem(ctx) — the personality first, the
        // local scope, and REACTION_PROMPT inside the
        // composition. (vc90 Change 7: the vc88 mode line that
        // once stood in the composition is removed with the
        // modes layer; the blend is inside PERSONA_TEXT. vc94 Order 5: the personality the composition leads with is the local document, NovaLocalPersonality — the record untouched.) The pin's underlying truth is unchanged:
        // the local leg is taught the reaction directive.
        // vc108 Leg 4 re-pin (pre-freeze, chartered — LEG4-
        // INSPECTION §2.4): engineAnswer's call now composes
        // through localSystemWithTools(ctx), which IS
        // localSystem(ctx) byte-identical while the LFM3 tool
        // route is dark, and appends the LOCAL seat's tool
        // declarations only when that gate is open. The truth
        // below is unchanged (the composition still leads with
        // localSystem); the needle names the new composing call
        // and pins that it is built on localSystem(ctx).
        check(
            "fallback prompt assembly: engineAnswer teaches the localSystem composition (personality first, reaction directive inside)",
            fallbackSrc.contains("bridge.localBrainStart(p, localSystemWithTools(ctx), prompt)") &&
                fallbackSrc.contains("fun localSystemWithTools") &&
                fallbackSrc.contains("val base = localSystem(ctx)") &&
                fallbackSrc.contains("fun localSystem(") &&
                fallbackSrc.contains("NovaChat.REACTION_PROMPT")
        )
        check(
            "the taught line is the reaction directive itself",
            NovaChat.REACTION_PROMPT.contains("[[react:") && NovaChat.REACTION_PROMPT.contains("Emoji reactions:")
        )

        // ---------- store-backed: context window + report door ----------
        val dir = File(args[0])
        dir.mkdirs()
        File(dir, "nova_store").mkdirs()
        NovaStore.init(dir)
        NovaChat.newChat()
        // 31 stored messages (alternating his/hers, 400 chars
        // each); the last is the just-added user message the
        // history builder excludes.
        for (i in 0 until 31) {
            val kind = if (i % 2 == 0) "user" else "nova"
            val text = "m%02d".format(i) + "x".repeat(397)
            NovaChat.messages().put(
                JSONObject().put("id", "fx-$i").put("kind", kind).put("text", text).put("ts", i.toLong())
            )
        }
        val storedBefore = NovaChat.messages().toString()
        check("the old last-21 hard cut is gone from the source", !chatSrc.contains("msgs.length() - 21"))
        val full = NovaChat.historyMessages()
        check(
            "historyMessages: FULL history (30 of 31, just-added excluded), not the old 20",
            full.length() == 30
        )

        val small = NovaChat.windowHistory(full, "", 1_000L, localBrain = false)
        check(
            "window offered < ceiling (1,000): newest 9 fit at ~104 tokens each, 21 dropped",
            small.messages.length() == 9 && small.droppedCount == 21
        )
        check(
            "window offered < ceiling: the kept messages are the NEWEST",
            small.messages.optJSONObject(0)?.optString("content")?.startsWith("m21") == true &&
                small.messages.optJSONObject(8)?.optString("content")?.startsWith("m29") == true
        )
        val withSystem = NovaChat.windowHistory(full, "s".repeat(400), 1_000L, localBrain = false)
        check(
            "window budget: the system prompt's estimate comes off the offered window (900 left, 8 fit)",
            withSystem.messages.length() == 8 && withSystem.droppedCount == 22
        )
        // Panel seat-4 M4: a STATED window at or below the system
        // estimate must still trim. Before the fix the budget
        // floored to 0 — trimToWindow's unstated sentinel — and
        // the whole 30-message history went out over the window.
        val squeezed = NovaChat.windowHistory(full, "s".repeat(4_000), 1_000L, localBrain = false)
        check(
            "window stated <= system estimate (M4): budget clamps to >=1, history TRIMS to the newest whole message — not sent untrimmed",
            squeezed.messages.length() == 1 && squeezed.droppedCount == 29 &&
                squeezed.messages.optJSONObject(0)?.optString("content")?.startsWith("m29") == true
        )
        val big = NovaChat.windowHistory(full, "", 2_000_000L, localBrain = false)
        check(
            "window offered > ceiling: the 1,100,000 ceiling applies and everything fits",
            big.messages.length() == 30 && big.droppedCount == 0
        )
        val unstated = NovaChat.windowHistory(full, "", 0L, localBrain = false)
        check(
            "window unstated (0): NO app-side trim",
            unstated.messages.length() == 30 && unstated.droppedCount == 0
        )
        val local = NovaChat.windowHistory(full, "", 0L, localBrain = true)
        check(
            "window local brain (unstated): NO app-side trim, its own window governs",
            local.messages.length() == 30 && local.droppedCount == 0
        )
        check(
            "the local case stays honestly distinguishable in the selection note",
            NovaContextWindow.selectWindow(0L, localBrain = true).localBrain &&
                NovaContextWindow.selectWindow(0L, localBrain = true).note.contains("local brain") &&
                !NovaContextWindow.selectWindow(0L, localBrain = false).localBrain
        )
        check(
            "offeredCtx: a listed model resolves its catalogued ctx; unlisted/unstated is 0",
            NovaChat.offeredCtx(
                listOf(
                    NovaBrains.ModelEntry("abliteration", "m-big", "m-big", 262_144L, null, null, null, "abliteration", "", "", null, false, false, emptyList(), emptyList()),
                    NovaBrains.ModelEntry("google", "g-1", "g-1", 0L, null, null, null, "google", "", "", null, false, false, emptyList(), emptyList())
                ), "m-big"
            ) == 262_144L &&
                NovaChat.offeredCtx(emptyList(), "m-big") == 0L
        )
        check(
            "stored transcript untouched by every window case (byte-identical, 31 messages)",
            NovaChat.messages().toString() == storedBefore && NovaChat.messages().length() == 31
        )

        // ---------- 5. self-heal report door (verify only) ----------
        NovaChat.surfaceNote("Unrepairable-damage report fixture line.")
        val last = NovaChat.messages().optJSONObject(NovaChat.messages().length() - 1)
        check(
            "self-heal report path: NovaChat.surfaceNote lands the report as a chat note (NovaSelfHeal.deliverReports' door)",
            last?.optString("kind") == "note" && last.optString("text") == "Unrepairable-damage report fixture line."
        )

        // ---------- 6. vc59 chat track (F7 / F8 / F9 / F5-door, 2026-11-16) ----------
        // F7: the cloud assembly DOES carry the teaching line
        // (ruled in — the breaks were the conflicting contract
        // form, the work-round diversion and the PC route, all
        // pinned below and behaviour-proved in ChatMsgFixture).
        // vc111 re-pin 2026-11-20: actx rename — the cloud assembly reads NovaContext.systemPrompt(actx) (shipped NovaChat.kt:3862, order intact).
        check(
            "vc59 F7: cloud system assembly carries REACTION_PROMPT after NovaContext.systemPrompt",
            chatSrc.contains("NovaContext.systemPrompt(actx) + REACTION_PROMPT")
        )
        check(
            "vc59 F7: the PC route parses the directive (surfaceResult strips + applies before storing)",
            chatSrc.contains("val text = stripAndApplyReaction(resolveResultText(result))")
        )
        check(
            "vc59 F7: runTurn partitions reaction calls out of the work round",
            chatSrc.contains("splitReactionCalls(reply.toolCalls + textCalls)")
        )
        // F8: the hold trigger is gone from the face entirely,
        // and the completion row is composed under the gate.
        check(
            "vc59 F8: no hold trigger remains wired to message actions (detector, sheet and hold constant all gone)",
            !actSrc.contains("wireMessageActions") && !actSrc.contains("showMessageActions") && !actSrc.contains("messageHoldMs")
        )
        check(
            "vc59 F8: messageView composes the action row under NovaChat.showsMessageActions' gate",
            actSrc.contains("if (NovaChat.showsMessageActions(kind)) addMessageActionsRow(wrap, m)")
        )
        // F9: on the shipped local route, beginThinking sat
        // directly before the brain emit that folds it; the fix
        // opens the episode between the emit and the engine call.
        check(
            "vc59 F9: the shipped fold-instantly order (beginThinking directly before the local brain emit) is gone",
            !chatSrc.contains("NovaSteps.beginThinking()\n                val step = NovaSteps.emit(\"brain\", \"brain\", \"Answering on my local brain\"")
        )
        // vc61 H1 (owner order 2026-11-16 15:33 EST — "It should
        // be just the messages / Nothing over top of it"): the
        // per-message brain step is REMOVED on every route, so the
        // vc59 F9 "between the brain step and the engine call"
        // anchor no longer exists by the owner's order. The F9
        // substance stands and is what is pinned now: on the local
        // route the thinking episode opens after the pick and
        // before the engine call, with no brain step over the
        // message. Correction recorded in the lane fence record.
        check(
            "vc61 H1: no per-message brain line remains in NovaChat (local title, cloud title and step handle all gone)",
            !chatSrc.contains("Answering on my local brain") && !chatSrc.contains("turnPhaseLine") && !chatSrc.contains("brainStep")
        )
        // vc111 re-pin 2026-11-20: local-route pins follow the actx rename; engineAnswer gained vc111's B4 stopRequested argument (shipped NovaChat.kt:3668 pick / :3713 think / :3744 engine, order intact).
        val localPickIdx = chatSrc.indexOf("NovaFallback.ensurePick(actx)")
        val localThinkIdx = if (localPickIdx >= 0) chatSrc.indexOf("NovaSteps.beginThinking()", localPickIdx) else -1
        val localEngineIdx = if (localPickIdx >= 0) chatSrc.indexOf("NovaFallback.engineAnswer(actx, userText, stopRequested = { ctx.stopRequested })", localPickIdx) else -1
        check(
            "vc61 H1 (was vc59 F9): local route opens its thinking episode between the pick and the engine call",
            localPickIdx >= 0 && localThinkIdx > localPickIdx && localEngineIdx > localThinkIdx
        )
        // F5 chat door — vc73 form (Amendment 12): the /connect +
        // /disconnect link doors are REMOVED with the link layer
        // (NovaLinkStream deleted, owner order 2026-11-18); the
        // interception checks are replaced by absence pins.
        check(
            "vc59 F5 (vc73): no link doors survive in sendUser — no NovaLinkStream reference, no /connect or /disconnect door",
            !chatSrc.contains("NovaLinkStream") && !chatSrc.contains("\"/connect\" ->") &&
                !chatSrc.contains("\"/disconnect\" ->")
        )

        // F11: the composer action state machine — the mode
        // seam decides glyph + tap; busy alone decided both on
        // the shipped face (working+typed still stopped).
        val iRefresh = actSrc.indexOf("private fun refreshComposerActions()")
        val iRender = actSrc.indexOf("private fun renderChat()")
        val refreshSrc = if (iRefresh >= 0 && iRender > iRefresh) actSrc.substring(iRefresh, iRender) else ""
        check(
            "vc59 F11: the mode seam exists and the face renders it (composerModeNow → NovaChat.composerAction)",
            chatSrc.contains("fun composerAction(") &&
                actSrc.contains("NovaChat.composerAction(") &&
                actSrc.contains("when (composerModeNow())")
        )
        check(
            "vc59 F11: both tap handlers decide by mode — the busy-alone stop routing is gone",
            actSrc.contains("if (composerModeNow() == \"stop\") NovaChat.requestStop() else sendCurrent()") &&
                !actSrc.contains("if (NovaChat.busy) NovaChat.requestStop() else sendCurrent()")
        )
        check(
            "vc59 F11: the glyph is owned by refreshComposerActions (mode-driven), not by renderChat's busy check",
            refreshSrc.contains("sendBtn.text = \"■\"") && refreshSrc.contains("sendBtn.text = \"↑\"") &&
                !actSrc.substring(iRender, minOf(iRender + 700, actSrc.length)).contains("sendBtn.text = \"■\"")
        )

        if (failures == 0) {
            println("CHATSEAMS FIXTURE: ALL PASS")
        } else {
            println("CHATSEAMS FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
