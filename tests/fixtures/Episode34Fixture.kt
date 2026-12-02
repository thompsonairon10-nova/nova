package com.nova.agent

import java.io.File

/**
 * Episode34Fixture — host proof for the Episode 34 fix lane
 * (owner screenshot 2026-11-26 04:23 EST, build 78 on his
 * phone, white theme; owner's fold-in order, main chat
 * 2026-11-26 04:29 EST: both fixes ride the rebuild-door
 * build).
 *
 * DEFECT 1 — HIS MESSAGE TEXT CLIPPED AT THE LEFT.
 * His long bubble lost the first ~3 characters of every line
 * ("…eduled job", "…ning now"). Root cause, from the shipped
 * construction (NovaMainActivity.messageView, the appearance
 * restructure): his body stands in a horizontal END-gravity
 * row, added FIRST as WRAP_CONTENT, his icon circle (28dp +
 * 8dp margin) added SECOND. A horizontal LinearLayout
 * measures children in add order against a running total, so
 * the body is capped only by the row's FULL width; the row's
 * content overflows by the circle's 36dp share; END-gravity
 * layout anchors from the right and pushes the body's left
 * edge 36dp past the row's left edge, where the item clips
 * it; his text, standing 12dp inside the body, loses
 * 36 − 12 = 24dp a line. The fix: the body rides inside a
 * bound container (LayoutParams(0, WRAP_CONTENT, weight 1f),
 * END gravity) measured at exactly the row's remaining
 * space — NovaHisRow carries the arithmetic. Legs:
 *   D1a the seam's numbers are the settled construction's
 *       (circle 28, margin 8, body padding 12);
 *   D1b the BASE measure modelled on the seam: at the shot's
 *       proportions the body's left edge lands at −36 and
 *       the text clip is 24 — the defect, stated in numbers;
 *   D1c the FIXED measure swept over row widths and desired
 *       widths: the body's left edge never goes negative and
 *       the text clip is always zero;
 *   D1d a short message still hugs its text (its measured
 *       width is its desired width, END-anchored beside the
 *       circle) — the settled form preserved;
 *   D1e source pins: the shipped row builds the bound, the
 *       circle's size and margin are read from the seam, the
 *       body is no longer added straight into the row, and
 *       the no-account branch stands untouched.
 *
 * DEFECT 2 — NO ICONS ON THE STEP LINE.
 * The under-logo pill showed no kind icon. The zone's icon
 * is NovaStepsView.stepIconResFor(type, icon) (the tick's
 * drive). A census of every (type, icon) pair the tree's
 * emitters produce shows exactly one zone-reachable pair
 * resolving to NO drawable: the scheduled-job step —
 * NovaWorkService.java emits it as ("job", "⏰"), an emoji
 * standing where an icon NAME belongs, and neither the emoji
 * nor the kind "job" stood in stepIconRes's map; the zone,
 * unlike the thread's badge, carries no glyph fallback, so
 * the pill's standing line for any scheduled job (the step
 * stands for the job's whole run) wore nothing. The fix
 * restores the kind's mapping: "job" joins the clock branch
 * (ic_step_clock — the schedule kind; the emitter's own
 * glyph is an alarm clock). Legs:
 *   D2a the shipped emitter pair ("job", "⏰") resolves to
 *       the kind's home, ic_step_clock;
 *   D2b the whole harvested census of emit pairs resolves
 *       (the zone can name an icon for every kind it can
 *       show);
 *   D2c brain/model steps resolve to the thought mark
 *       (ic_step_think) since the owner's thinking-icon
 *       order of 2026-11-26 18:06 EST — the under-logo line
 *       is the surface that wears it; in the thread they
 *       still wear none (stepShowsIcon stands false for
 *       them and true for the job kind). Was: resolved to
 *       no icon at all, by design;
 *   D2d source pins: the emitter of record stands as shipped
 *       (the fix is in the mapping, not in a renamed step),
 *       and the mapping carries the job kind on the clock
 *       branch.
 */
object Episode34Fixture {

    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) {
            println("PASS: $name")
        } else {
            failures++
            println("FAIL: $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val srcDir = listOf(
            if (args.size > 1) File(args[1], "project/src") else null,
            File("project/src"),
            File("tree/project/src")
        ).filterNotNull().firstOrNull { File(it, "com/nova/agent/NovaStepsView.kt").exists() }
        val mainSrc = srcDir?.let { File(it, "com/nova/agent/NovaMainActivity.kt").readText() } ?: ""
        val stepsViewSrc = srcDir?.let { File(it, "com/nova/agent/NovaStepsView.kt").readText() } ?: ""
        val workSrc = srcDir?.let { File(it, "com/nova/agent/NovaWorkService.java").readText() } ?: ""

        // ---------------- DEFECT 1: the row arithmetic ----------------

        check(
            "D1a seam constants are the settled construction's numbers (circle 28dp, margin 8dp, body side padding 12dp)",
            NovaHisRow.CIRCLE_DP == 28 && NovaHisRow.CIRCLE_MARGIN_DP == 8 && NovaHisRow.BODY_PAD_H_DP == 12
        )

        // The shot's proportions, in dp units: the message
        // item spans the chat column; the row inside it is the
        // full item width. Any row width W shows the same
        // shape; 379 stands for the column his phone showed.
        val rowW = 379
        val circle = NovaHisRow.CIRCLE_DP
        val margin = NovaHisRow.CIRCLE_MARGIN_DP
        val pad = NovaHisRow.BODY_PAD_H_DP
        run {
            // The base measure: the body is measured first,
            // capped by the row's full width; a long message
            // takes it all.
            val cap = NovaHisRow.baseBodyCapPx(rowW)
            val bodyW = NovaHisRow.bodyWidthPx(5000, cap)
            val left = NovaHisRow.bodyLeftPx(rowW, circle, margin, bodyW)
            val clip = NovaHisRow.textClipPx(left, pad)
            check(
                "D1b the shipped measure, modelled: a full-width body lands its left edge at −36 (the circle's unreserved share)",
                cap == rowW && bodyW == rowW && left == -36
            )
            check(
                "D1b the shipped measure, modelled: the text clip is 24 — the padding absorbs 12 of the 36 (the shot's ~3 characters a line)",
                clip == 24
            )
        }
        run {
            var swept = true
            var w = 160
            while (w <= 1440) {
                for (desired in intArrayOf(40, 137, 379, 640, 5000)) {
                    val cap = NovaHisRow.bodyCapPx(w, circle, margin)
                    val bodyW = NovaHisRow.bodyWidthPx(desired, cap)
                    val left = NovaHisRow.bodyLeftPx(w, circle, margin, bodyW)
                    if (bodyW > cap || left < 0 || NovaHisRow.textClipPx(left, pad) != 0) swept = false
                }
                w += 37
            }
            check(
                "D1c the bound measure swept (row 160..1440, desired 40..5000): the body never exceeds its cap, its left edge never goes negative, the text clip is always zero",
                swept
            )
            val shortW = NovaHisRow.bodyWidthPx(120, NovaHisRow.bodyCapPx(rowW, circle, margin))
            check(
                "D1d a short message hugs its text under the bound (measured width = its desired 120, END-anchored beside the circle)",
                shortW == 120 && NovaHisRow.bodyLeftPx(rowW, circle, margin, shortW) == rowW - 36 - 120
            )
        }
        check(
            "D1e source pin: the row bounds the body's measure — the body rides a weighted bound (0dp, weight 1f) inside the row",
            mainSrc.contains("LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)")
        )
        check(
            "D1e source pin: the body is no longer added straight into the row (the measure-order hole is closed at the site)",
            !mainSrc.contains("hisRow.addView(hisBody")
        )
        check(
            "D1e source pin: the circle's size and margin are read from the seam (the pinned numbers are the shipped numbers)",
            mainSrc.contains("NovaUi.dp(this, NovaHisRow.CIRCLE_DP)") && mainSrc.contains("NovaUi.dp(this, NovaHisRow.CIRCLE_MARGIN_DP)")
        )
        check(
            "D1e source pin: the body's dress stands — his colour fill (or the neutral bubble) and its 12dp side padding unchanged",
            mainSrc.contains("hisBody.background = if (hisFill != null) NovaUi.bubbleMe(this, hisFill) else NovaUi.bubbleMe(this)") &&
                mainSrc.contains("hisBody.setPadding(NovaUi.dp(this, 12), NovaUi.dp(this, 9), NovaUi.dp(this, 12), NovaUi.dp(this, 9))")
        )
        check(
            "D1e source pin: the no-account branch stands untouched (body direct in the wrap, END gravity — the form that never clipped)",
            mainSrc.contains("hisLp.gravity = Gravity.END")
        )

        // ---------------- DEFECT 2: the kind → icon mapping ----------------

        check(
            "D2a the scheduled-job step's shipped pair (\"job\", \"⏰\") resolves to its kind's home, ic_step_clock",
            NovaStepsView.stepIconResFor("job", "⏰") == "ic_step_clock"
        )
        check(
            "D2a the job kind resolves by its type name as well (a job step wearing a clock-named icon lands on the same home)",
            NovaStepsView.stepIconResFor("job", "clock") == "ic_step_clock"
        )
        run {
            // Every (type, icon) pair the tree's emitters
            // produce (harvested from the emit / emitTool /
            // doorStep / runTool / runHands / iconFor call
            // sites, 2026-11-26): each must resolve to a
            // drawable, or the zone shows that kind iconless.
            val pairs = listOf(
                "tool" to "terminal", "tool" to "calendar", "tool" to "book", "tool" to "photo",
                "tool" to "clock", "tool" to "mail", "tool" to "folder", "tool" to "shield",
                "tool" to "video", "tool" to "apps", "tool" to "call", "tool" to "search",
                "tool" to "wrench", "tool" to "flash", "tool" to "tap", "tool" to "swipe",
                "tool" to "link", "tool" to "location", "tool" to "package", "tool" to "keyboard",
                "tool" to "eye", "tool" to "automation", "tool" to "edit",
                "reminder" to "clock", "download" to "download",
                "voicenote" to "generic", "option" to "generic", "note" to "edit", "edit" to "edit",
                "job" to "⏰"
            )
            val unmapped = pairs.filter { NovaStepsView.stepIconResFor(it.first, it.second) == null }
            check(
                "D2b the emit census: every zone-reachable (type, icon) pair resolves to a drawable (unmapped: $unmapped)",
                unmapped.isEmpty()
            )
        }
        check(
            // THINKING-ICON RE-PIN (owner order, 2026-11-26
            // 18:06 EST): the brain/model pair resolves to
            // the thought mark for the under-logo line. Was:
            // stepIconResFor("model", "brain") == null (no
            // icon by design). The stepShowsIcon half of the
            // shipped leg stands verbatim — the thread row
            // still wears no icon for the pair.
            "D2c brain/model steps resolve to the thought mark on the zone's read, the thread still gives them no icon, and the job kind is an icon-wearing kind (thinking-icon re-pin, 2026-11-26)",
            NovaStepsView.stepIconResFor("model", "brain") == "ic_step_think" &&
                !NovaStepsView.stepShowsIcon("model", "brain") &&
                NovaStepsView.stepShowsIcon("job", "⏰")
        )
        check(
            "D2e source pin: the mapping carries the thinking pair on the thought-mark branch",
            stepsViewSrc.contains("\"brain\", \"model\" -> \"ic_step_think\"")
        )
        check(
            "D2d source pin: the emitter of record stands as shipped — the work service emits the job step under its own kind (the fix lives in the mapping, not in a renamed step)",
            workSrc.contains("NovaSteps.INSTANCE.emit(\"job\", \"⏰\"")
        )
        check(
            "D2d source pin: the mapping carries the job kind on the clock branch",
            stepsViewSrc.contains("\"clock\", \"wait\", \"job\" -> \"ic_step_clock\"")
        )

        println("EPISODE 34 FIXTURE: $checks checks, $failures failures")
        if (failures == 0) {
            println("EPISODE 34 FIXTURE: ALL PASS")
        } else {
            println("EPISODE 34 FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
