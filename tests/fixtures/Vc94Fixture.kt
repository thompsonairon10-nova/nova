package com.nova.agent

import java.io.File

/**
 * Vc94Fixture — host proof for vc94 (owner orders
 * 2026-11-19 06:42–06:48 EST), the two-defect repair build:
 *
 *  DEFECT 1 — the floating logo occluding thread messages
 *  (her own self-watch named OCCLUDING_OVERLAY against the
 *  logo's bounds [265,146,815,696] on his phone), as
 *  corrected by the owner's Order 13 (2026-11-19 07:55
 *  EST; size correction 08:10 EST; the pulled-up preview
 *  approved "Perfect" 08:15 EST — the reference of record):
 *   - the defect was the SIZE: the geometry proof runs the
 *     PRODUCTION seams (NovaLayoutState
 *     .floatingLogoImageBottom / chatTopClearance) at the
 *     placement's own numbers — Muse-avatar width (40 at
 *     unit scale), the 52 top margin (high, as shipped),
 *     the shipped emblem's 1043x711 aspect, the box IS the
 *     mark — and at that size the mark's bottom sits inside
 *     the header band, the shipped list-padding clearance
 *     resolving to the plain 12 gap; the seam still clears
 *     a lower-hanging mark exactly. NO thread reserve: an
 *     interim reserve form was removed before freeze on
 *     the owner's correction;
 *   - messages flowing UNDERNEATH the mark are the design:
 *     a thread whose raw bounds demonstrably cross the
 *     mark's zone produces ZERO occlusion faults, because
 *     the watch exempts the floating logo by identity;
 *   - the controls prove the guard still bites every other
 *     overlay: a generic overlay over the same thread is
 *     ONE aggregated fault naming the count, and the old
 *     550 box as a generic overlay faults at rest;
 *   - source pins: no thread reserve remains, chatTopInset
 *     carries the restored clearance composition, the
 *     size/placement/aspect of record are pinned, and the
 *     watch's exemption is pinned at both ends.
 *
 *  DEFECT 2 — the self-watch flooding chat (one defect,
 *  six-plus identical posts, re-firing per pass):
 *   - the owner's exact seed (the 550x550 overlay over
 *     msg-9..msg-14) with the logo itself yields NOTHING —
 *     the mark is exempt (Order 13, above); re-cast with a
 *     generic overlay culprit it yields ONE fault naming
 *     the count and ONE chat line;
 *   - the D9 lifecycle: an identical second pass is silent,
 *     a clearing pass posts exactly one cleared line, a
 *     re-appearance posts once more;
 *   - aggregation is proven for a second fault kind (hung
 *     steps: three running steps at turn end = ONE fault,
 *     ONE seam call, ONE healed line; a settle that does
 *     not land = ONE defect line, then silence, and a later
 *     heal leaves no cleared line behind it);
 *   - the ledger's dedupe is proven for a third kind
 *     (collapsed text: appear / silent / cleared), and the
 *     two pass families are independent (a layout pass
 *     never clears a content defect).
 *
 * Usage: Vc94Fixture <tempdir> <treeRoot>
 */
object Vc94Fixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private class FakeReporter : NovaSelfWatch.Reporter {
        val healedLines = mutableListOf<String>()
        val defectLines = mutableListOf<String>()
        override fun healed(text: String) { healedLines.add(text) }
        override fun defect(text: String) { defectLines.add(text) }
        fun defectsContaining(needle: String): Int = defectLines.count { it.contains(needle) }
    }

    private class FakeSteps(var settleAll: Boolean = true) : NovaSelfWatch.StepsSeam {
        val settleCalls = mutableListOf<List<String>>()
        var drainCalls = 0
        override fun settleRunningSteps(ids: List<String>): List<String> {
            settleCalls.add(ids)
            return if (settleAll) ids else emptyList()
        }
        override fun drainStaleEpisodes(): Boolean {
            drainCalls++
            return true
        }
    }

    private fun healthy(): NovaSelfWatch.Snapshot = NovaSelfWatch.Snapshot(
        turnId = "turn-1",
        threadWidthPx = 1056,
        viewport = NovaSelfWatch.Bounds(0, 200, 1056, 1800),
        messages = listOf(NovaSelfWatch.ViewSnap("msg-1", "message", NovaSelfWatch.Bounds(24, 300, 1032, 700))),
        overlays = listOf(NovaSelfWatch.ViewSnap("floating-logo", "floating", NovaSelfWatch.Bounds(880, 60, 1000, 180))),
        children = listOf(NovaSelfWatch.ViewSnap("msg-1", "message", NovaSelfWatch.Bounds(24, 300, 1032, 700))),
        thinkingTabsInTurn = 1,
        thinkingEpisodeIds = listOf("th-1"),
        steps = listOf(NovaSelfWatch.StepSnap("st-1", "Reading the file", "done")),
        turnEnded = true
    )

    @JvmStatic
    fun main(args: Array<String>) {
        // ---------- Defect 1: the geometry proof ----------
        // BUILD 65 RE-PIN (2026-11-23, pre-freeze; parent sign-off —
        // vc131's stale pins, d1): vc131 retires the floating mark
        // entire — the geometry seams (floatingLogoImageBottom /
        // chatTopClearance), the FLOATING_LOGO_ID identity and its
        // occlusion exemption are all deleted with the overlay.
        // Her mark sits in the chat top bar in the flow, where it
        // cannot occlude the thread at all. The d1 legs below pin
        // the merged truth: the removal stands in the sources, and
        // the watch's occlusion guard now faults ANY floating
        // overlay over the thread — no identity is exempt, because
        // no floating mark exists to exempt.
        run {
            val root = File(args[1])
            val layout = File(root, "project/src/com/nova/agent/NovaLayout.kt").readText()
            val watch = File(root, "project/src/com/nova/agent/NovaSelfWatch.kt").readText()
            val act = File(root, "project/src/com/nova/agent/NovaMainActivity.kt").readText()
            check(
                "vc94 d1 (build-65 form): the floating-logo geometry seams are REMOVED entire — no floatingLogoImageBottom, no chatTopClearance in NovaLayout",
                !layout.contains("fun floatingLogoImageBottom(") && !layout.contains("fun chatTopClearance(")
            )
            check(
                "vc94 d1 (build-65 form): the watch carries no floating-logo identity — FLOATING_LOGO_ID is deleted from NovaSelfWatch",
                !watch.contains("FLOATING_LOGO_ID")
            )
            check(
                "vc94 d1 (build-65 form): the thread's top clearance is the plain 12dp gap — chatTopInset() is NovaUi.dp(this, 12)",
                act.contains("private fun chatTopInset(): Int = NovaUi.dp(this, 12)")
            )
            // The flow proof, in its merged form: a thread whose
            // messages cross the old mark's zone under a floating
            // overlay — even one carrying the old logo id — faults:
            // the exemption is gone with the overlay itself.
            val sysTop = 24
            val headerBottom = sysTop + 64
            val logoW = 40
            val logoH = (logoW * 711f / 1043f).toInt()
            val logoBottom = 52 + logoH
            val screenW = 1080
            val logoLeft = (screenW - logoW) / 2
            val logo = NovaSelfWatch.Bounds(logoLeft, 52, logoLeft + logoW, logoBottom)
            var rawCrossings = 0
            var faulted = false
            for (scroll in listOf(0, 137, 400, 999, 2000, 3300)) {
                val msgs = (0 until 12).map { i ->
                    val top = 12 + i * 276 - scroll
                    val b = NovaSelfWatch.Bounds(45, top, 1035, top + 260)
                    if (b.intersectArea(logo) > 0) rawCrossings++
                    NovaSelfWatch.ViewSnap("msg-$i", "message", b)
                }
                val snap = NovaSelfWatch.Snapshot(
                    threadWidthPx = screenW,
                    viewport = NovaSelfWatch.Bounds(0, 0, screenW, 2200),
                    messages = msgs,
                    overlays = listOf(NovaSelfWatch.ViewSnap("floating-logo", "floating", logo))
                )
                if (NovaSelfWatch.inspect(snap).any { it.name == NovaSelfWatch.FAULT_OCCLUDING_OVERLAY }) {
                    faulted = true
                }
            }
            check(
                "vc94 d1 (build-65 form): the seed is real — raw message bounds DO cross the old mark's zone at scrolled positions",
                rawCrossings > 0
            )
            check(
                "vc94 d1 (build-65 form): a floating overlay over the flowing thread faults at the crossed positions — no identity is exempt any more (the exemption was deleted with the overlay, vc131)",
                faulted
            )
            // Control: the guard still bites every OTHER
            // overlay — the same thread under a generic
            // floating overlay at the mark's own bounds is
            // ONE aggregated fault naming the crossed count
            // (two messages straddle the band at this offset).
            val ctrlMsgs = (0 until 12).map { i ->
                val top = 12 + i * 276 - 215
                NovaSelfWatch.ViewSnap("msg-$i", "message", NovaSelfWatch.Bounds(45, top, 1035, top + 260))
            }
            val ctrlSnap = NovaSelfWatch.Snapshot(
                threadWidthPx = screenW,
                viewport = NovaSelfWatch.Bounds(0, 0, screenW, 2200),
                messages = ctrlMsgs,
                overlays = listOf(NovaSelfWatch.ViewSnap("open-menu", "floating", logo))
            )
            val ctrlFaults = NovaSelfWatch.inspect(ctrlSnap).filter { it.name == NovaSelfWatch.FAULT_OCCLUDING_OVERLAY }
            check(
                "vc94 d1 control: a NON-logo overlay over the same thread still faults — ONE aggregated fault naming the crossed count",
                ctrlFaults.size == 1 && ctrlFaults[0].count == 2
            )
            // Old-geometry control: the 550 halo box, as any
            // other overlay, faults at rest — the size was
            // the defect; the check was never silenced.
            val oldSnap = NovaSelfWatch.Snapshot(
                threadWidthPx = screenW,
                viewport = NovaSelfWatch.Bounds(0, headerBottom, screenW, 2200),
                messages = listOf(
                    NovaSelfWatch.ViewSnap("msg-1", "message", NovaSelfWatch.Bounds(45, headerBottom + 12, 1035, headerBottom + 12 + 260))
                ),
                overlays = listOf(NovaSelfWatch.ViewSnap("old-logo-box", "floating", NovaSelfWatch.Bounds(265, 146, 815, 696)))
            )
            val oldFaults = NovaSelfWatch.inspect(oldSnap).filter { it.name == NovaSelfWatch.FAULT_OCCLUDING_OVERLAY }
            check(
                "vc94 d1 control: the OLD 550 box (as any other overlay) faults at rest — the guard was repaired by the size, not silenced",
                oldFaults.size == 1
            )
        }

        // ---------- Defect 2: the owner's seed, aggregated ----------
        // The screenshot's own numbers: the 550x550 overlay
        // over msg-9..msg-14. As the LOGO (its true identity)
        // the seed is exempt under Order 13 — proven first;
        // the aggregation lifecycle below re-casts the same
        // geometry with a generic culprit ("her-sheet").
        val floodSnapLogo = NovaSelfWatch.Snapshot(
            turnId = "turn-9",
            threadWidthPx = 1080,
            viewport = NovaSelfWatch.Bounds(0, 0, 1080, 2400),
            messages = listOf(
                NovaSelfWatch.ViewSnap("msg-9", "message", NovaSelfWatch.Bounds(45, 5, 1035, 431)),
                NovaSelfWatch.ViewSnap("msg-10", "message", NovaSelfWatch.Bounds(45, 431, 1035, 586)),
                NovaSelfWatch.ViewSnap("msg-11", "message", NovaSelfWatch.Bounds(45, 586, 1035, 720)),
                NovaSelfWatch.ViewSnap("msg-12", "message", NovaSelfWatch.Bounds(45, -60, 1035, 200)),
                NovaSelfWatch.ViewSnap("msg-13", "message", NovaSelfWatch.Bounds(45, 200, 1035, 460)),
                NovaSelfWatch.ViewSnap("msg-14", "message", NovaSelfWatch.Bounds(45, 460, 1035, 720))
            ),
            overlays = listOf(
                NovaSelfWatch.ViewSnap("floating-logo", "floating", NovaSelfWatch.Bounds(265, 146, 815, 696))
            ),
            thinkingTabsInTurn = 1,
            turnEnded = true
        )
        val floodSnap = floodSnapLogo.copy(
            overlays = listOf(
                NovaSelfWatch.ViewSnap("her-sheet", "floating", NovaSelfWatch.Bounds(265, 146, 815, 696))
            )
        )
        run {
            // Order 13: the owner's exact seed, as the logo,
            // yields NOTHING — no fault, no chat line.
            val reporter0 = FakeReporter()
            NovaSelfWatch.installReporter(reporter0)
            val res0 = NovaSelfWatch.runPass(floodSnapLogo, FakeSteps())
            check(
                // BUILD 65 RE-PIN (2026-11-23, pre-freeze; parent
                // sign-off — vc131's stale pins, d1): the identity
                // exemption is deleted with the floating overlay
                // (vc131); the owner's exact seed, presented as a
                // floating overlay, now faults like any other —
                // in production the seed's situation cannot arise,
                // because her mark is in the bar's flow, never an
                // overlay.
                "vc94 d1/d2 (build-65 form): the owner's exact seed as a floating overlay yields the occlusion fault — no identity is exempt any more (vc131)",
                res0.faults.any { it.name == NovaSelfWatch.FAULT_OCCLUDING_OVERLAY }
            )
        }
        run {
            val reporter = FakeReporter()
            NovaSelfWatch.installReporter(reporter)
            val steps = FakeSteps()
            val res = NovaSelfWatch.runPass(floodSnap, steps)
            val occ = res.faults.filter { it.name == NovaSelfWatch.FAULT_OCCLUDING_OVERLAY }
            check(
                "vc94 d2: one overlay crossing six messages is ONE fault, naming the count",
                occ.size == 1 && occ[0].count == 6 && occ[0].subject == "her-sheet" &&
                    occ[0].tell().contains("overlaps 6 messages") && occ[0].tell().contains("[265,146,815,696]")
            )
            check(
                "vc94 d2: one fault is ONE chat line (the pre-vc94 form posted six)",
                reporter.defectsContaining("OCCLUDING_OVERLAY") == 1 &&
                    reporter.defectLines.size == 1 && reporter.healedLines.isEmpty()
            )
            // D9 lifecycle: identical pass — silence.
            val res2 = NovaSelfWatch.runPass(floodSnap, steps)
            check(
                "vc94 d2: a second identical pass detects the fault but tells NOTHING (dedupe on the state itself)",
                res2.defects.size == 1 && reporter.defectLines.size == 1
            )
            // Clearing pass — exactly one cleared line.
            NovaSelfWatch.runPass(healthy(), steps)
            check(
                "vc94 d2: when the defect clears, exactly one cleared line posts, naming the same defect",
                reporter.defectLines.size == 2 &&
                    reporter.defectLines[1].contains("OCCLUDING_OVERLAY") &&
                    reporter.defectLines[1].contains("not there any more")
            )
            // Re-appearance — told once more.
            NovaSelfWatch.runPass(floodSnap, steps)
            check(
                "vc94 d2: a re-appearance is a new state change — told once more, then silent again",
                reporter.defectsContaining("OCCLUDING_OVERLAY") == 3 &&
                    reporter.defectLines.size == 3
            )
            NovaSelfWatch.runPass(floodSnap, steps)
            check(
                "vc94 d2: and the re-appeared defect is silent while it persists",
                reporter.defectLines.size == 3
            )
        }

        // ---------- Defect 2: aggregation, second kind (hung steps) ----------
        run {
            val reporter = FakeReporter()
            NovaSelfWatch.installReporter(reporter)
            val steps = FakeSteps(settleAll = true)
            val hungSnap = healthy().copy(
                steps = listOf(
                    NovaSelfWatch.StepSnap("st-1", "Reading the file", "done"),
                    NovaSelfWatch.StepSnap("st-7", "Running the builder", "running"),
                    NovaSelfWatch.StepSnap("st-8", "Fetching the page", "running"),
                    NovaSelfWatch.StepSnap("st-9", "Writing the file", "running")
                ),
                turnEnded = true
            )
            val res = NovaSelfWatch.runPass(hungSnap, steps)
            val hung = res.faults.filter { it.name == NovaSelfWatch.FAULT_HUNG_STEP }
            check(
                "vc94 d2: three hung steps are ONE aggregated fault naming all three",
                hung.size == 1 && hung[0].count == 3 &&
                    hung[0].tell().contains("3 steps are still in state 'running'") &&
                    hung[0].tell().contains("'st-7'") && hung[0].tell().contains("'st-9'")
            )
            check(
                "vc94 d2: the settle seam ran ONCE with all three ids, and ONE healed line posted",
                steps.settleCalls == listOf(listOf("st-7", "st-8", "st-9")) &&
                    reporter.healedLines.count { it.contains("HUNG_STEP_AFTER_TURN_END") } == 1 &&
                    reporter.defectLines.isEmpty()
            )
            // A settle that does not land: ONE defect line,
            // then silence, then a heal that leaves no
            // cleared line behind it.
            val steps2 = FakeSteps(settleAll = false)
            NovaSelfWatch.runPass(hungSnap, steps2)
            val defectCountAfterFail = reporter.defectLines.size
            NovaSelfWatch.runPass(hungSnap, steps2)
            check(
                "vc94 d2: a hung set the seam cannot settle is ONE defect line (not three), then silence while it persists",
                defectCountAfterFail == 1 &&
                    reporter.defectLines.count { it.contains("HUNG_STEP_AFTER_TURN_END") && it.contains("did not land") } == 1 &&
                    reporter.defectLines.size == 1
            )
            NovaSelfWatch.runPass(hungSnap, FakeSteps(settleAll = true))
            NovaSelfWatch.runPass(healthy(), FakeSteps())
            check(
                "vc94 d2: when the hung set later heals, the healed line is its resolution — no cleared line follows it",
                reporter.healedLines.count { it.contains("HUNG_STEP_AFTER_TURN_END") } == 2 &&
                    reporter.defectLines.none { it.contains("HUNG_STEP_AFTER_TURN_END") && it.contains("not there any more") }
            )
        }

        // ---------- Defect 2: ledger dedupe, third kind + family independence ----------
        run {
            val reporter = FakeReporter()
            NovaSelfWatch.installReporter(reporter)
            val steps = FakeSteps()
            val longText = "Here is the full answer with every step spelled out plainly so you can follow " +
                "along at home without guessing what happened or what comes next in the work."
            val collapsedSnap = healthy().copy(
                texts = listOf(NovaSelfWatch.TextSnap("msg-3", longText, 92))
            )
            NovaSelfWatch.runPass(collapsedSnap, steps)
            NovaSelfWatch.runPass(collapsedSnap, steps)
            check(
                "vc94 d2: a collapsed text is told once, then silent while it persists (the ledger covers every fault kind, not just occlusion)",
                reporter.defectsContaining("COLLAPSED_TEXT_WIDTH") == 1 && reporter.defectLines.size == 1
            )
            NovaSelfWatch.runPass(healthy(), steps)
            check(
                "vc94 d2: its clearing posts exactly one cleared line",
                reporter.defectLines.size == 2 &&
                    reporter.defectLines[1].contains("COLLAPSED_TEXT_WIDTH") &&
                    reporter.defectLines[1].contains("not there any more")
            )
            // Family independence: a content defect is not
            // cleared by a layout pass, and clears only in
            // its own family.
            val nullEpisodes = listOf(
                NovaSelfWatch.EpisodeSnap(kind = "thinking", id = "th-null", text = "null")
            )
            NovaSelfWatch.runContentPass(nullEpisodes)
            NovaSelfWatch.runPass(healthy(), steps)
            check(
                "vc94 d2: a content defect survives a clean layout pass untold-again and uncleared (families diff independently)",
                reporter.defectsContaining("NULL_EPISODE_CONTENT") == 1 &&
                    reporter.defectLines.none { it.contains("NULL_EPISODE_CONTENT") && it.contains("not there any more") }
            )
            NovaSelfWatch.runContentPass(emptyList())
            check(
                "vc94 d2: the content defect clears in its own family's pass, with one cleared line",
                reporter.defectLines.count {
                    it.contains("NULL_EPISODE_CONTENT") && it.contains("not there any more")
                } == 1
            )
        }

        // ---------- source pins (tree root given) ----------
        if (args.size >= 2) {
            val root = File(args[1])
            val act = File(root, "project/src/com/nova/agent/NovaMainActivity.kt").readText()
            val watch = File(root, "project/src/com/nova/agent/NovaSelfWatch.kt").readText()
            check(
                "vc94 d1 wiring: NO thread reserve remains — the reserve function and its thread-host margin assertion are gone (Order 13 correction)",
                !act.contains("private fun chatLogoReservePx") &&
                    !act.contains("tlp.topMargin = reserve")
            )
            check(
                // BUILD 65 RE-PIN (as above): the composition is
                // deleted with the seams; chatTopInset is the
                // plain 12dp gap in one line.
                "vc94 d1 wiring (build-65 form): chatTopInset is the plain 12dp gap — no clearance composition survives",
                act.contains("private fun chatTopInset(): Int = NovaUi.dp(this, 12)") &&
                    !act.contains("chatTopClearance")
            )
            check(
                // nova-underlogo gate-expectation correction,
                // pre-freeze (2026-11-21, recorded for the
                // fence): the width term follows the size of
                // record's change — the owner's STEPS + HEADER
                // DISPLAY law (2026-11-21 18:50 EST) sets the
                // chat mark at 56dp, superseding the vc94
                // avatar-size call. Placement and aspect pins
                // stand unchanged.
                // BUILD 65 RE-PIN (as above): size and placement
                // of record are vc131's — the mark is a fixed
                // 52dp in-flow child of the chat top bar's centre
                // zone, from the shipped header-mark asset; the
                // floating placement strings are gone.
                "vc94 d1 wiring (build-65 form): the mark's size and seat of record — a fixed 52dp in-flow child of the chat top bar (vc131); no floating placement survives",
                act.contains("val headerMark = android.widget.ImageView(this)") &&
                    act.contains("NovaUi.dp(this, 52)") &&
                    !act.contains("logoBoxLp") &&
                    !act.contains("floatingLogoWidthPx")
            )
            check(
                // BUILD 65 RE-PIN (as above): the exemption and
                // its constant are deleted entire.
                "vc94 d1 wiring (build-65 form): no floating-logo exemption survives — FLOATING_LOGO_ID is absent from the watch and the activity",
                !watch.contains("FLOATING_LOGO_ID") &&
                    !act.contains("FLOATING_LOGO_ID")
            )
            check(
                "vc94 d2 wiring: the watch carries the aggregation + ledger (one fault per culprit, appear/clear/silent telling)",
                watch.contains("private class DefectLedger") &&
                    watch.contains("fun defectClearedLine(f: Fault): String") &&
                    watch.contains("defectLedger.diff(\"layout\"") &&
                    watch.contains("defectLedger.diff(\"content\"")
            )
        }

        if (failures > 0) {
            println("VC94 FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC94 FIXTURE: ALL PASS")
    }
}
