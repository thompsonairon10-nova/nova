package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * StepsFadeFixture — vc233 §STEPS-FADE-LIVE + §SHEET-EXIT
 * (owner's orders, 2026-12-04; preview of record: artifact
 * nova-steps-fade-form-preview, approved "Perfect", then
 * his three corrections: no check mark, spinner on the
 * LEFT, an exit on every sheet pulled up; then: the bubble
 * off the icon, the colour IN the icon).
 *
 * Host proof over the fade form's pure seams
 * (NovaStepsView.railLiveSlot / railLiveNextChangeMs /
 * railLiveSlotStamp / codexIconColorHex / codexSheetExitGlyph)
 * on a synthetic job in the persisted shape, plus
 * source-shape legs for the render roads the seams feed
 * (the slot row's spinner-left order, the sheet's exit,
 * the bare icon road). What it pins:
 *  - while a job runs, exactly ONE step line stands at any
 *    instant — the slot never shows two, never shows one
 *    before its paced reveal, and the standing line changes
 *    in record order;
 *  - the fade is sequential: the outgoing line fades out,
 *    THEN the incoming line fades in (never both at once);
 *  - a running step stands full in the slot (alpha 1 once
 *    faded in) and the spinner seams carry his frames in
 *    his order and her logo colours;
 *  - NO check glyph (✓ / ✕) stands in any formed line —
 *    live slot, settled record, sheet title / footer /
 *    breakdown;
 *  - icons are BARE (the NovaUi.lineIcon road carries no
 *    background) with a distinct colour IN the glyph per
 *    kind — the owner's seven named kinds at his palette;
 *  - the sheet carries its ✕ exit (the glyph seam + the
 *    dismiss wiring in showCodexSheet);
 *  - the settled record is untouched by the fade: at the
 *    end of time every step still forms its own line.
 *
 * Usage: StepsFadeFixture <tempdir> <laneRoot>
 */
object StepsFadeFixture {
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

    private fun step(
        id: String, icon: String, title: String, doing: String,
        state: String = "done", ts: Long, settledTs: Long,
        target: String = ""
    ): JSONObject {
        val o = JSONObject()
            .put("kind", "step").put("id", id).put("type", "tool").put("icon", icon)
            .put("title", title).put("doing", doing).put("state", state)
            .put("ts", ts).put("settledTs", settledTs)
        if (target.isNotEmpty()) o.put("target", target)
        return o
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }

        // ---------- the job: five steps, well spaced ----------
        val plan = JSONObject().put("kind", "thinking").put("id", "t1")
            .put("text", "I will read the skill file, search the shelf, then run the fix.")
            .put("open", false).put("ts", 1_000L)
        val s1 = step("s1", "read", "Read SKILL.md", "Reading the skill file", ts = 2_000L, settledTs = 4_000L, target = "/work/SKILL.md")
        val s2 = step("s2", "search", "Search the marketplace", "Searching the marketplace", state = "fail", ts = 6_000L, settledTs = 8_000L)
        val s3 = step("s3", "terminal", "Run git clone", "Running that in the terminal", ts = 10_000L, settledTs = 12_000L)
        val s4 = step("s4", "edit", "Edit NovaStepsView.kt", "Patching the steps view", ts = 14_000L, settledTs = 16_000L, target = "/work/NovaStepsView.kt")
        val s5 = step("s5", "terminal", "Run the check", "Running the check", state = "running", ts = 18_000L, settledTs = 0L)
        val eps = JSONArray().put(plan).put(s1).put(s2).put(s3).put(s4).put(s5)
        val reveals = NovaStepsView.railRevealTimes(eps)
        val lines = NovaStepsView.railLines(eps)
        val stepLines = lines.filter { it.kind == "step" }
        // The step lines' reveal instants, in order (formation
        // order == record order here).
        val stepReveals = ArrayList<Long>()
        for ((i, l) in lines.withIndex()) if (l.kind == "step") stepReveals.add(reveals[i])
        check("five step lines form", stepLines.size == 5 && stepReveals.size == 5)

        println("== the slot: one line at a time ==")
        check("no slot before the first step lands",
            NovaStepsView.railLiveSlot(eps, stepReveals[0] - 1).line == null)
        var sweepOk = true
        var orderOk = true
        var lastPos = -1
        var t = stepReveals[0] - 500L
        val end = stepReveals.last() + 5_000L
        while (t <= end) {
            val slot = NovaStepsView.railLiveSlot(eps, t)
            val line = slot.line
            if (line != null) {
                if (slot.alpha < 0f || slot.alpha > 1f) sweepOk = false
                val pos = stepLines.indexOfFirst { it.id == line.id }
                if (pos < 0) sweepOk = false
                // The standing line's own reveal has landed
                // (the fading-out line is the previous one —
                // its reveal landed even earlier).
                if (pos >= 0 && stepReveals[pos] > t) sweepOk = false
                if (pos < lastPos) orderOk = false
                if (pos > lastPos) lastPos = pos
            }
            t += 25L
        }
        check("the sweep: alpha always in range, line always a formed step", sweepOk)
        check("the standing line only ever moves forward in record order", orderOk && lastPos == 4)

        println("== the fade: out, then in — never both ==")
        val r2 = stepReveals[1]
        val outMid = NovaStepsView.railLiveSlot(eps, r2 + NovaStepsView.FADE_OUT_MS / 2)
        check("mid fade-out the slot still shows the previous line",
            outMid.line?.id == "s1" && outMid.alpha > 0f && outMid.alpha < 1f)
        val inMid = NovaStepsView.railLiveSlot(eps, r2 + NovaStepsView.FADE_OUT_MS + NovaStepsView.FADE_IN_MS / 2)
        check("mid fade-in the slot shows the new line",
            inMid.line?.id == "s2" && inMid.alpha > 0f && inMid.alpha < 1f)
        val landed = NovaStepsView.railLiveSlot(eps, r2 + NovaStepsView.FADE_OUT_MS + NovaStepsView.FADE_IN_MS + 50L)
        check("after the fade the new line stands full", landed.line?.id == "s2" && landed.alpha == 1f)
        val firstIn = NovaStepsView.railLiveSlot(eps, stepReveals[0] + NovaStepsView.FADE_IN_MS / 2)
        check("the first line fades in (no previous to fade out)",
            firstIn.line?.id == "s1" && firstIn.alpha > 0f && firstIn.alpha < 1f)

        println("== the running step stands in the slot ==")
        val runSlot = NovaStepsView.railLiveSlot(eps, stepReveals.last() + NovaStepsView.FADE_OUT_MS + NovaStepsView.FADE_IN_MS + 500L)
        check("the running step is the slot's line, standing full",
            runSlot.line?.id == "s5" && runSlot.line?.state == "running" && runSlot.alpha == 1f)
        check("the spinner's frames are his, in his order",
            NovaStepsView.railSpinnerFrames() == listOf("⠋", "⠙", "⠹", "⠸", "⠼", "⠴", "⠦", "⠧", "⠇", "⠏"))
        check("the spinner turns through her logo colours",
            NovaStepsView.railSpinnerPalette() == NovaTheme.LOGO_CYCLE_HEX &&
                (0L..900L step 90L).map { NovaStepsView.railSpinnerColorAt(it) }.distinct().size > 1)
        check("the fade boundaries are positive and the scheduler reads them",
            NovaStepsView.FADE_OUT_MS > 0L && NovaStepsView.FADE_IN_MS > 0L &&
                NovaStepsView.railLiveNextChangeMs(eps, r2) == r2 + NovaStepsView.FADE_OUT_MS)
        check("the slot stamp moves mid-fade (the version fold's fuel)",
            NovaStepsView.railLiveSlotStamp(eps, r2 + 20L) != NovaStepsView.railLiveSlotStamp(eps, r2 + 120L))

        println("== no check glyphs anywhere a step stands ==")
        var glyphFree = true
        for (l in lines) {
            if (l.text.contains("✓") || l.text.contains("✕")) glyphFree = false
            if (l.sheetTitle.contains("✓") || l.sheetTitle.contains("✕")) glyphFree = false
            if (l.footer.contains("✓") || l.footer.contains("✕")) glyphFree = false
            for (b in l.breakdown) if (b.contains("✓") || b.contains("✕")) glyphFree = false
        }
        var tt = stepReveals[0]
        while (tt <= end) {
            val l = NovaStepsView.railLiveSlot(eps, tt).line
            if (l != null && (l.text.contains("✓") || l.text.contains("✕"))) glyphFree = false
            tt += 100L
        }
        check("no ✓ / ✕ in any formed line, slot line, sheet title, footer or breakdown", glyphFree)
        check("the failed step's line still names its failure in words",
            stepLines.first { it.id == "s2" }.text.contains("failed"))

        println("== icons: bare, colour in the glyph, one per kind ==")
        val kinds = listOf(
            "think", "plan", "read", "search", "fetch", "terminal", "edit",
            "download", "verify", "verdict", "speak", "listen", "list", "wait", "other"
        )
        check("every kind has its own colour", kinds.map { NovaStepsView.codexIconColorHex(it) }.distinct().size == kinds.size)
        check("every kind has its own drawable", kinds.mapNotNull { NovaStepsView.codexIconRes(it) }.distinct().size == kinds.size)
        check("the owner's seven stand at his palette",
            NovaStepsView.codexIconColorHex("plan") == "#22D3EE" &&
                NovaStepsView.codexIconColorHex("read") == "#38BDF8" &&
                NovaStepsView.codexIconColorHex("search") == "#A78BFA" &&
                NovaStepsView.codexIconColorHex("other") == "#F59E0B" &&
                NovaStepsView.codexIconColorHex("terminal") == "#22C55E" &&
                NovaStepsView.codexIconColorHex("edit") == "#818CF8" &&
                NovaStepsView.codexIconColorHex("list") == "#2DD4BF")
        check("the job's lines wear their own kinds",
            NovaStepsView.codexIconKind(stepLines.first { it.id == "s1" }) == "read" &&
                NovaStepsView.codexIconKind(stepLines.first { it.id == "s2" }) == "search" &&
                NovaStepsView.codexIconKind(stepLines.first { it.id == "s3" }) == "terminal" &&
                NovaStepsView.codexIconKind(stepLines.first { it.id == "s4" }) == "edit")
        val uiSrc = src("NovaUi.kt")
        val lineIconBody = uiSrc.substringAfter("fun lineIcon(").substringBefore("fun lineIconPair(")
        check("the icon road is bare (no background drawn in lineIcon)",
            lineIconBody.isNotEmpty() && !lineIconBody.contains("background", ignoreCase = true))

        println("== the sheet and its exit ==")
        check("the exit glyph seam stands", NovaStepsView.codexSheetExitGlyph() == "✕")
        val viewSrc = src("NovaStepsView.kt")
        val sheetBody = viewSrc.substringAfter("fun showCodexSheet(")
        check("the sheet wears the exit, wired to dismiss",
            sheetBody.contains("codexSheetExitGlyph()") && sheetBody.contains("dlg.dismiss()"))
        check("the sheet head wears the step's bare coloured icon",
            sheetBody.contains("codexIconColor(codexIconKind(line))"))

        println("== source shape: the slot row's order ==")
        val slotBody = viewSrc.substringAfter("fun codexSlotRowView(").substringBefore("fun railView(")
        check("the slot row exists and sets the fade alpha",
            slotBody.isNotEmpty() && slotBody.contains("row.alpha = alpha"))
        check("in the slot row the spinner stands LEFT of the icon",
            slotBody.indexOf("BrailleSpinnerView(act)") >= 0 &&
                slotBody.indexOf("BrailleSpinnerView(act)") < slotBody.indexOf("NovaUi.lineIcon("))
        check("the live rail routes step lines through the slot",
            viewSrc.contains("if (live && line.kind == \"step\")") &&
                viewSrc.contains("col.addView(codexSlotRowView(act, slot.line, slot.alpha))"))
        val actSrc = src("NovaMainActivity.kt")
        val workingBody = actSrc.substringAfter("fun buildWorkingLine(").substringBefore("fun headerMarkBitmap(")
        check("the doing line's spinner stands at its left (the work-live OFF form)",
            workingBody.indexOf("BrailleSpinnerView(this)") >= 0 &&
                workingBody.indexOf("BrailleSpinnerView(this)") < workingBody.indexOf("WorkingLineView(this)"))

        println("== leg 3: the same step rides up top ==")
        check("the top mode matrix: live / doing / settled / off",
            NovaUnderLogo.upTopMode(true, true, false) == "live" &&
                NovaUnderLogo.upTopMode(true, true, true) == "live" &&
                NovaUnderLogo.upTopMode(false, true, false) == "doing" &&
                NovaUnderLogo.upTopMode(false, true, true) == "doing" &&
                NovaUnderLogo.upTopMode(true, false, true) == "settled" &&
                NovaUnderLogo.upTopMode(false, false, true) == "off" &&
                NovaUnderLogo.upTopMode(true, false, false) == "off" &&
                NovaUnderLogo.upTopMode(false, false, false) == "off")
        var bothOk = true
        var tt2 = stepReveals[0] - 200L
        while (tt2 <= end) {
            val top = NovaUnderLogo.upTopLiveLine(eps, tt2)
            val chat = NovaStepsView.railLiveSlot(eps, tt2).line
            if (top?.id != chat?.id || top?.text != chat?.text) bothOk = false
            tt2 += 40L
        }
        check("both surfaces name the same step at the same time, in the same words", bothOk)
        check("the top line is the slot line (not the old doing chain)",
            NovaUnderLogo.upTopLiveLine(eps, stepReveals.last() + 1_000L)?.id == "s5")

        println("== leg 3: the settled block up top ==")
        val tallyEps = JSONArray()
            .put(step("e1", "edit", "Edit a.kt", "Editing a", ts = 1_000L, settledTs = 1_500L, target = "/w/a.kt").put("adds", 10).put("dels", 3))
            .put(step("e2", "edit", "Edit b.kt", "Editing b", ts = 2_000L, settledTs = 2_500L, target = "/w/b.kt").put("adds", 4).put("dels", 1))
        check("the finished pill's words ride the rail's own accounting",
            NovaStepsView.recordPillText(tallyEps) == "2 files changed +14 −4")
        check("no file changes, no pill", NovaStepsView.recordPillText(eps) == "")
        check("her closing words stand trimmed, whole",
            NovaUnderLogo.closingWordsFor("  Done — the check passes.  ") == "Done — the check passes." &&
                NovaUnderLogo.closingWordsFor("   ") == "")
        val recordSheetBody = viewSrc.substringAfter("fun showRecordSheet(")
        check("the record sheet stands with its own exit",
            recordSheetBody.isNotEmpty() && recordSheetBody.contains("codexSheetExitGlyph()") &&
                recordSheetBody.contains("dlg.dismiss()"))
        check("the record sheet wears the bare coloured icons, breakdown behind each tap",
            recordSheetBody.contains("codexIconColor(codexIconKind(line))") &&
                recordSheetBody.contains("detail.visibility"))
        val actSrc2 = src("NovaMainActivity.kt")
        check("the zone drive decides through the mode seam and opens the record sheet",
            actSrc2.contains("NovaUnderLogo.upTopMode(") &&
                actSrc2.contains("NovaStepsView.showRecordSheet(this, eps)"))
        check("the zone's live dress seats the spinner before the kind icon",
            actSrc2.indexOf("iconRow.addView(BrailleSpinnerView(this), spinLp)") >= 0 &&
                actSrc2.indexOf("iconRow.addView(BrailleSpinnerView(this), spinLp)") <
                    actSrc2.indexOf("underLogoIconHost?.addView(iconRow)"))

        println("== the settled record is untouched by the fade ==")
        check("at the end of time every step still forms its own line",
            NovaStepsView.railLines(eps).count { it.kind == "step" } == 5)
        val settledSlot = NovaStepsView.railLiveSlot(eps, Long.MAX_VALUE)
        check("the slot seam is total at the end of time (last line, full)",
            settledSlot.line?.id == "s5" && settledSlot.alpha == 1f)

        println("StepsFadeFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
