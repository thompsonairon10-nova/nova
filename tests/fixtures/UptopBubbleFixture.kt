package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * UPTOP-BUBBLE FIXTURE — BUILD 149 §UPTOP-BUBBLE-STAYS +
 * §UPTOP-SPECIFIC (owner, 2026-12-07 13:26 EST, from his
 * phone on build 148: "when it goes to the next step the
 * whole bubble disappears... it should act like urs
 * uptop" and "the top doesn't show my steps at all only
 * generics"; trace ordered 13:27 EST: "You need to
 * trace it.").
 *
 * THE TRACE (148 tree, one terminal step end to end):
 * emit — NovaChatDoors.runShellTool calls NovaSteps.emit
 * ("tool", "terminal", label, firstLine, doing = "Running
 * that in the terminal"); the record carries type/icon/
 * title/detail(doing target in `detail`)/doing, and
 * NovaSteps.Step.toJson carries all of it to both paint
 * sites. Registry — NovaStepsView.stepKindOf reads the
 * record's icon "terminal" -> TERMINAL, and stepLineText
 * composes "Running terminal <first word of detail>
 * command" from the record — specific, and IDENTICAL at
 * both sites: the in-chat live line (RailLine.lineText)
 * and the up-top zone both read stepLineText of the same
 * record. The specifics were lost in tickChrome's DRIVE,
 * not in composition: (1) the zone's step read folded
 * the thinking feeder in as a plain fallback, so every
 * gap between tool steps (a model round — most of a
 * job's wall-clock) fed the zone NovaUnderLogo.lineFor's
 * generic phase words, or "" when no feeder step stood —
 * and "" GONEs the zone (the vanish at every step
 * transition, §UPTOP-BUBBLE-STAYS); (2) the swap hold
 * (MIN_HOLD_MS, 3000 ms) ran from the feeder line's
 * stamp, so a short step's own specific line could live
 * and settle entirely inside the feeder's hold and never
 * stand up top (§UPTOP-SPECIFIC).
 *
 * THE FIX (at those seams only): NovaUnderLogo.gapLine
 * chooses the tick's line — the running step's own line;
 * the standing line held across the gap while the job is
 * open; the feeder's line only before the job's first
 * step has stood — and NovaUnderLogo.swapDue lets a
 * step's own line take the bubble at once when the
 * standing line is a feeder line, the hold still
 * governing step-to-step swaps. tickChrome reads the
 * step and the feeder separately and drives both seams.
 *
 * Run: compiled against the app classes + android.jar
 * stubs, executed on the JVM.
 */
object UptopBubbleFixture {
    private var passes = 0
    private var failures = 0

    private fun check(name: String, ok: Boolean) {
        if (ok) { passes++; println("PASS $name") }
        else { failures++; println("FAIL $name") }
    }

    private fun readSrc(args: Array<String>, rel: String): String {
        val roots = ArrayList<File>()
        for (a in args) { roots.add(File(a)); roots.add(File(a, "tree")) }
        roots.add(File("."))
        for (r in roots) {
            val f = File(r, "project/src/com/nova/agent/$rel")
            if (f.isFile) return f.readText()
        }
        return ""
    }

    /** A record shaped exactly as runShellTool's emit makes it. */
    private fun terminalStep(detail: String): JSONObject = JSONObject()
        .put("kind", "step")
        .put("id", "t1").put("type", "tool").put("icon", "terminal")
        .put("title", "Run in her Linux").put("detail", detail)
        .put("doing", "Running that in the terminal")
        .put("target", "").put("state", "running").put("ts", 1_000L)

    @JvmStatic
    fun main(args: Array<String>) {
        val NL = com.nova.agent.NovaUnderLogo
        val SV = com.nova.agent.NovaStepsView

        // ---------- leg 4: the same specific line, both surfaces ----------
        val rec = terminalStep("ls -la ~/workspace")
        val inChat = SV.stepLineText(rec)
        check("SPECIFIC a terminal record composes its own deed + target up top",
            inChat == "Running terminal ls command")
        check("SPECIFIC the up-top line IS the in-chat line (one function, one record)",
            NL.gapLine(inChat, "", true, "Thinking about it") == inChat &&
                SV.liveStepLine(org.json.JSONArray().put(rec), 5_000L)?.lineText == inChat)
        val bare = JSONObject()
            .put("id", "b1").put("type", "tool").put("icon", "")
            .put("title", "").put("detail", "").put("doing", "")
            .put("target", "").put("state", "running").put("ts", 1_000L)
        check("SPECIFIC generic stands only when the record honestly carries nothing",
            SV.stepLineText(bare) == "Working")

        // ---------- leg 4: the swap is due at once off a feeder line ----------
        check("DUE a step's line takes the bubble at once over a feeder line",
            NL.swapDue(10_000L, 10_500L, incomingStepLine = true, shownStepLine = false))
        check("DUE step-to-step swaps still wait out the hold",
            !NL.swapDue(10_000L, 10_500L, incomingStepLine = true, shownStepLine = true))
        check("DUE step-to-step swaps land once the hold expires",
            NL.swapDue(10_000L, 13_500L, incomingStepLine = true, shownStepLine = true))
        check("DUE the first line of a job shows at once (nothing stood)",
            NL.swapDue(0L, 60_000L, incomingStepLine = false, shownStepLine = false))

        // ---------- leg 3: the bubble stands across the whole job ----------
        val stepA = "Running terminal ls command"
        val stepB = "Searching GitHub for automation"
        val feeder = "Thinking about it"
        var shown = ""
        val seen = mutableListOf<String>()
        // tick script: feeder breath, step A, gap, gap, step B, gap, finish
        val ticks = listOf(
            Triple("", true, feeder),
            Triple(stepA, true, feeder),
            Triple("", true, feeder),
            Triple("", true, feeder),
            Triple(stepB, true, feeder),
            Triple("", true, feeder),
            Triple("", false, "")
        )
        for ((stepLine, open, feed) in ticks) {
            val line = NL.gapLine(stepLine, shown, open, feed)
            if (line.isNotEmpty()) shown = line
            seen.add(line)
            if (!open) shown = ""
        }
        check("STAYS the chosen line never empties mid-job once a step has stood",
            seen[2].isNotEmpty() && seen[3].isNotEmpty() && seen[5].isNotEmpty())
        check("STAYS the gap holds the last step's words — no generic takes the bubble",
            seen[2] == stepA && seen[3] == stepA && seen[5] == stepB)
        check("STAYS the next step's words take over the standing bubble in place",
            seen[1] == stepA && seen[4] == stepB)
        check("STAYS the feeder stands only before the job's first step",
            seen[0] == feeder)
        check("STAYS the line clears at the finish, exactly as settled",
            seen[6].isEmpty())
        check("STAYS zoneLine itself is untouched (Episode-60 form stands)",
            NL.zoneLine("", "Done — 20 sources gathered", true, true) == "" &&
                NL.zoneLine(stepA, "", true, false) == stepA)

        // ---------- the drive's wiring (source pins) ----------
        val mainSrc = readSrc(args, "NovaMainActivity.kt")
        val tickStart = mainSrc.indexOf("private fun tickChrome()")
        val tickEnd = mainSrc.indexOf("\n    private fun ", tickStart + 10)
        val tick = if (tickStart >= 0 && tickEnd > tickStart)
            mainSrc.substring(tickStart, tickEnd) else ""
        check("PIN tickChrome found", tick.isNotEmpty())
        check("PIN the drive chooses the tick's line through gapLine",
            tick.contains("NovaUnderLogo.gapLine("))
        check("PIN the drive reads the step's line through stepLineText of its record",
            tick.contains("NovaStepsView.stepLineText(it.toJson())"))
        check("PIN the drive reads the feeder separately (zoneThinkingStepFor stands apart)",
            tick.contains("NovaChat.zoneThinkingStepFor(zoneChatId)"))
        check("PIN the swap runs through swapDue with the standing line's provenance",
            tick.contains("NovaUnderLogo.swapDue(") &&
                tick.contains("underLogoShownStepLine"))
        check("PIN the zone view is built once (the container is never rebuilt per step)",
            mainSrc.split("underLogoZone = zone").size - 1 == 1)
        check("PIN the clear still resets the hold stamps (finish clearing as settled)",
            tick.contains("underLogoShownSince = 0L"))

        println("UPTOP-BUBBLE: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
