package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * MessageFormFixture — vc233 RE-FREEZE §MESSAGE-CHANGE-OBEDIENCE
 * (owner, 2026-12-04 19:08 EST: "make sure when I tell her
 * to change something with her messages she does it").
 *
 * Host proof over the door's pure seams
 * (NovaMessageForm.instructionFor / replyFor) plus the
 * formation seam the setting governs, and source pins for
 * the wiring. What it pins:
 *  - recognition: the owner's own instruction shapes —
 *    including his words of record this session ("Take it
 *    out completely no thoughts", "make her thoughts 2
 *    lines") — resolve to the right instruction;
 *  - non-claims: ordinary conversation, questions and
 *    work orders are NOT claimed (null) — including his
 *    "I want that only and it doesn't disappear", which
 *    names no form referent and must fall through;
 *  - the gaps are claimed and answered plain: the
 *    Appearance family (real settings, no chat road) and
 *    the thoughts' length (no setting anywhere);
 *  - the reply states what stands, from the read-back:
 *    a change that did not land is never claimed done;
 *  - the rendered output follows the setting: formation
 *    with narration OFF forms no narration line (steps
 *    untouched); with it ON the block stands;
 *  - the wiring: the door is registered in localRoute,
 *    the formation reads the door's own seam, and the
 *    key the door writes is the key the formation reads.
 *
 * Usage: MessageFormFixture <tempdir> <laneRoot>
 */
object MessageFormFixture {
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

    private fun thinking(id: String, text: String, open: Boolean, ts: Long): JSONObject =
        JSONObject().put("kind", "thinking").put("id", id)
            .put("text", text).put("open", open).put("ts", ts)

    private fun step(id: String, icon: String, title: String, ts: Long, settledTs: Long): JSONObject =
        JSONObject().put("kind", "step").put("id", id).put("type", "tool").put("icon", icon)
            .put("title", title).put("doing", title).put("state", "done")
            .put("ts", ts).put("settledTs", settledTs)

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        val I = NovaMessageForm.Instruction.values().associateBy { it.name }
        fun instr(text: String): String? = NovaMessageForm.instructionFor(text)?.name

        // ---------- recognition: narration off ----------
        check("'Take it out completely no thoughts' (his words) → NARRATION_OFF",
            instr("Take it out completely no thoughts") == "NARRATION_OFF")
        check("'take the thoughts out' → NARRATION_OFF", instr("take the thoughts out") == "NARRATION_OFF")
        check("'remove the narration block' → NARRATION_OFF", instr("remove the narration block") == "NARRATION_OFF")
        check("'no thoughts' → NARRATION_OFF", instr("no thoughts") == "NARRATION_OFF")
        check("'hide her thinking' → NARRATION_OFF", instr("hide her thinking") == "NARRATION_OFF")
        check("'please take the thoughts out' → NARRATION_OFF",
            instr("please take the thoughts out") == "NARRATION_OFF")
        check("'stop showing her thoughts' → NARRATION_OFF",
            instr("stop showing her thoughts") == "NARRATION_OFF")

        // ---------- recognition: narration on ----------
        check("'show her thoughts' → NARRATION_ON", instr("show her thoughts") == "NARRATION_ON")
        check("'keep the block' → NARRATION_ON", instr("keep the block") == "NARRATION_ON")
        check("'bring the narration back' → NARRATION_ON", instr("bring the narration back") == "NARRATION_ON")

        // ---------- recognition: her work standing live ----------
        check("'show her work live' → WORK_LIVE_ON", instr("show her work live") == "WORK_LIVE_ON")
        check("'stop showing her work' → WORK_LIVE_OFF", instr("stop showing her work") == "WORK_LIVE_OFF")

        // ---------- the gaps: claimed, answered plain ----------
        check("'make her thoughts 2 lines' (his words) → GAP_THOUGHT_LENGTH",
            instr("make her thoughts 2 lines") == "GAP_THOUGHT_LENGTH")
        check("'make her thoughts shorter' → GAP_THOUGHT_LENGTH",
            instr("make her thoughts shorter") == "GAP_THOUGHT_LENGTH")
        check("'change the colour of her messages' → GAP_APPEARANCE",
            instr("change the colour of her messages") == "GAP_APPEARANCE")
        check("'make the font in her messages bigger' → GAP_APPEARANCE",
            instr("make the font in her messages bigger") == "GAP_APPEARANCE")

        // ---------- non-claims: conversation and work fall through ----------
        check("'what is that grey wording' is not claimed", instr("what is that grey wording") == null)
        check("'I want that only and it doesn't disappear' is not claimed",
            instr("I want that only and it doesn't disappear") == null)
        check("'i was thinking about the game' is not claimed", instr("i was thinking about the game") == null)
        check("'remove the file NovaChat.kt' is not claimed", instr("remove the file NovaChat.kt") == null)
        check("'take out the trash reminder' is not claimed", instr("take out the trash reminder") == null)
        check("'show me the report' is not claimed", instr("show me the report") == null)
        check("'write an essay about narration in films' is not claimed",
            instr("write an essay about narration in films") == null)

        // ---------- the reply states what stands ----------
        val offDone = NovaMessageForm.replyFor(I.getValue("NARRATION_OFF"), narrationOnNow = false, liveNow = false)
        check("the off reply claims the change only when the setting stands off",
            offDone.startsWith("Done —") && offDone.contains("narration block is out"))
        val offFailed = NovaMessageForm.replyFor(I.getValue("NARRATION_OFF"), narrationOnNow = true, liveNow = false)
        check("a write that did not land is never claimed done",
            offFailed.contains("didn't take") && !offFailed.startsWith("Done"))
        val onDone = NovaMessageForm.replyFor(I.getValue("NARRATION_ON"), narrationOnNow = true, liveNow = false)
        check("the on reply names the block standing again", onDone.startsWith("Done —") && onDone.contains("back in the chat"))
        val gapAppearance = NovaMessageForm.replyFor(I.getValue("GAP_APPEARANCE"), narrationOnNow = true, liveNow = false)
        check("the appearance gap names the real page (Settings › Appearance)",
            gapAppearance.contains("Settings › Appearance") && gapAppearance.contains("can't do from a chat message"))
        val gapLength = NovaMessageForm.replyFor(I.getValue("GAP_THOUGHT_LENGTH"), narrationOnNow = true, liveNow = false)
        check("the length gap says plainly that no such setting exists",
            gapLength.contains("no setting anywhere"))

        // ---------- the rendered output follows the setting ----------
        val eps = JSONArray()
            .put(thinking("t1", "First I check the file.", false, 1_000L))
            .put(step("s1", "read", "Read NovaChat.kt", 2_000L, 4_000L))
            .put(thinking("t2", "Then I run the build.", false, 5_000L))
        val onLines = NovaStepsView.railLines(eps, narrationOn = true)
        check("narration ON: the block stands in formation",
            onLines.count { it.kind == "prose" } == 1 && onLines.count { it.kind == "step" } == 1)
        val offLines = NovaStepsView.railLines(eps, narrationOn = false)
        check("narration OFF: no narration line forms — the block is out",
            offLines.none { it.kind == "prose" || it.kind == "thought" })
        check("narration OFF: her steps are untouched",
            offLines.count { it.kind == "step" } == 1)
        val liveOff = NovaStepsView.railLines(
            JSONArray().put(thinking("t1", "Deciding.", true, 1_000L)), narrationOn = false
        )
        check("narration OFF: the live thought line is out too",
            liveOff.none { it.kind == "thought" || it.kind == "prose" })

        // ---------- the wiring ----------
        check("the setting's key is the one named constant",
            NovaMessageForm.NARRATION_KEY == "narrationBlock")
        check("formation resolves the door's own seam by default",
            src("NovaStepsView.kt").contains("NovaMessageForm.narrationOn()"))
        check("the door writes the settings leg of the store",
            src("NovaMessageForm.kt").contains("NovaStore.settings().put(NARRATION_KEY, on)"))
        check("the door is registered in NovaChat.localRoute",
            src("NovaChat.kt").contains("NovaMessageForm.tryHandle(text)"))
        check("the work-live instructions write through the standing switch's writer",
            src("NovaMessageForm.kt").contains("NovaPhoneHands.setSavedLive"))

        println("MessageFormFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
