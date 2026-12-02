package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * StepsVscodeFixture — vc215 §STEPS-VSCODE + §ICON (owner's
 * settled form, 2026-12-01 evening: the VS Code Copilot
 * photos 18:43 EST — "Give me the vs code look"; the dotted
 * side line OUT and per-tool dropdowns 19:07 EST; the
 * braille spinner in each step's slot 19:23 EST,
 * 👍-confirmed on the preview of record,
 * ~/workspace/your_files/Nova-Everything-Preview.html).
 *
 * Host proof of the reshaped rail's pure seams
 * (NovaStepsView's formation / segments / chips / spinner /
 * foot, NovaBrains.promotedChain) over synthetic episode
 * records in the persisted shape, plus the house-style
 * source-shape legs pinning the wiring: the per-step
 * spinner slot, the braille-only working icon (the ring's
 * absence), the toggle-home exclusivity at the zone gate,
 * the band reservation, the seat dropdown over the standing
 * chain writers, and the bigger header mark against the
 * vc214 base (args[2]).
 *
 * What this fixture cannot prove is named in the lane's
 * FREEZE-REPORT.md (device proof owed): the rail standing
 * live on his phone in this form, the toggle's two homes on
 * device, the up-top line never clipped on device, the
 * glyphs' font coverage (braille / ⌄ / ⌃), the logo's size
 * on device.
 *
 * Usage: StepsVscodeFixture <tempdir> <laneRoot> <baseRoot>
 */
object StepsVscodeFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun step(
        id: String, type: String = "tool", icon: String, title: String,
        detail: String = "", target: String = "", tell: String = "",
        doing: String = "", state: String = "done",
        ts: Long, settledTs: Long,
        adds: Int? = null, dels: Int? = null,
        sites: List<String> = emptyList(), docs: List<String> = emptyList()
    ): JSONObject {
        val o = JSONObject()
            .put("kind", "step").put("id", id).put("type", type).put("icon", icon)
            .put("title", title).put("detail", detail).put("target", target)
            .put("tell", tell).put("doing", doing).put("state", state)
            .put("ts", ts).put("settledTs", settledTs)
        if (adds != null) o.put("adds", adds)
        if (dels != null) o.put("dels", dels)
        if (sites.isNotEmpty()) o.put("sites", JSONArray(sites))
        if (docs.isNotEmpty()) o.put("docs", JSONArray(docs))
        return o
    }

    private fun thinking(id: String, text: String, open: Boolean, ts: Long): JSONObject =
        JSONObject().put("kind", "thinking").put("id", id).put("text", text)
            .put("open", open).put("ts", ts)

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val base = File(args[2])
        fun src(name: String): String =
            File(root, "project/src/com/nova/agent/$name").readText()
        fun baseSrc(name: String): String =
            File(base, "project/src/com/nova/agent/$name").readText()

        // ---------- formation: the edits summary ----------
        val twoEdits = JSONArray()
            .put(thinking("t1", "I will fix the store and the bridge.", open = false, ts = 1000))
            .put(step("e1", icon = "edit", title = "Edited a.js", target = "/w/a.js", ts = 2000, settledTs = 3000, adds = 4, dels = 1))
            .put(step("e2", icon = "edit", title = "Edited b.js", target = "/w/b.js", ts = 4000, settledTs = 5000, adds = 2, dels = 2))
        val twoEditLines = NovaStepsView.railLines(twoEdits)
        check(
            "vscode.edits-summary-under-head",
            twoEditLines.size >= 2 && twoEditLines[0].kind == "thought" &&
                twoEditLines[1].kind == "edits" &&
                twoEditLines[1].text == "Edited 2 files +6 −3"
        )
        check(
            "vscode.edits-summary-breakdown-per-file",
            twoEditLines[1].breakdown == listOf("a.js +4 −1", "b.js +2 −2")
        )
        val oneEdit = JSONArray()
            .put(step("e1", icon = "edit", title = "Edited a.js", target = "/w/a.js", ts = 1000, settledTs = 2000, adds = 1, dels = 1))
        check(
            "vscode.lone-edit-no-summary",
            NovaStepsView.railLines(oneEdit).none { it.kind == "edits" } &&
                NovaStepsView.railLines(oneEdit).first().text == "Edited a.js +1 −1"
        )
        val sameFileTwice = JSONArray()
            .put(step("e1", icon = "edit", title = "Edited a.js", target = "/w/a.js", ts = 1000, settledTs = 2000, adds = 1, dels = 1))
            .put(step("e2", icon = "edit", title = "Edited a.js", target = "/w/a.js", ts = 3000, settledTs = 4000, adds = 2, dels = 0))
        check(
            "vscode.edits-summary-one-file",
            NovaStepsView.railLines(sameFileTwice).firstOrNull { it.kind == "edits" }?.text == "Edited 1 file +3 −1"
        )

        // ---------- formation: her prose between the steps ----------
        val prose = JSONArray()
            .put(thinking("t1", "First I will read the store.", open = false, ts = 1000))
            .put(step("r1", icon = "folder", title = "Read store.cjs", target = "/w/store.cjs", ts = 2000, settledTs = 3000))
            .put(thinking("t2", "The key read is the fault. Now I will fix it.", open = false, ts = 4000))
            .put(step("e1", icon = "edit", title = "Edited store.cjs", target = "/w/store.cjs", ts = 5000, settledTs = 6000, adds = 1, dels = 1))
        val proseLines = NovaStepsView.railLines(prose)
        check(
            "vscode.prose-line-stands",
            proseLines.any { it.kind == "prose" && it.text == "The key read is the fault. Now I will fix it." }
        )
        check(
            "vscode.one-thought-head-only",
            proseLines.count { it.kind == "thought" } == 1 &&
                proseLines.none { it.kind == "prose" && it.text.startsWith("Thought for") }
        )

        // ---------- formation: the timed heads, the photos' dash ----------
        fun timed(doing: String): String = NovaStepsView.railLines(
            JSONArray().put(
                step("i1", icon = "eye", title = doing, doing = doing, ts = 1000, settledTs = 3000)
            )
        ).first().text
        check("vscode.timed-planning", timed("Planning file inspection") == "Planning file inspection - 2s")
        check("vscode.timed-analyzing", timed("Analyzing script implementation") == "Analyzing script implementation - 2s")
        check("vscode.timed-fixing", timed("Fixing bugs in model server") == "Fixing bugs in model server - 2s")

        // ---------- chips + segments ----------
        check(
            "vscode.badge-forms",
            NovaStepsView.railFileBadge("File.kt") == "Kt" &&
                NovaStepsView.railFileBadge("store.cjs") == "CJS" &&
                NovaStepsView.railFileBadge("notes.md") == "Md" &&
                NovaStepsView.railFileBadge("app.js") == "JS" &&
                NovaStepsView.railFileBadge("build.apk") == "APK" &&
                NovaStepsView.railFileBadge("data.json") == "JSON" &&
                NovaStepsView.railFileBadge("script.py") == "Py" &&
                NovaStepsView.railFileBadge("noext") == ""
        )
        val editLine = NovaStepsView.railLines(
            JSONArray().put(
                step("e1", icon = "edit", title = "Edited File.kt", target = "/w/File.kt", ts = 1000, settledTs = 2000, adds = 0, dels = 9)
            )
        ).first()
        val editChip = NovaStepsView.railChipSegs(editLine)
        check(
            "vscode.edit-chip-counts-inside",
            editChip != null &&
                editChip.first().let { it.text == "Kt" && it.role == "badge" } &&
                editChip.any { it.text == " +0" && it.role == "add" } &&
                editChip.any { it.text == " −9" && it.role == "del" }
        )
        check(
            "vscode.edit-segments-label",
            NovaStepsView.railStyledSegments(editLine) == listOf(NovaStepsView.RailSeg("Edited", "label"))
        )
        val readLine = NovaStepsView.railLines(
            JSONArray().put(
                step("r1", icon = "folder", title = "Read File.kt", detail = "lines 40 to 96", target = "/w/File.kt", ts = 1000, settledTs = 2000)
            )
        ).first()
        val readSegs = NovaStepsView.railStyledSegments(readLine)
        check(
            "vscode.read-chip-and-range-outside",
            NovaStepsView.railChipSegs(readLine) != null &&
                readSegs.first().let { it.text == "Read" && it.role == "label" } &&
                readSegs.drop(1).joinToString("") { it.text } == ", lines 40 to 96" &&
                readLine.text == "Read File.kt, lines 40 to 96"
        )
        // The segments of a non-chip line concatenate to its
        // exact text — the colours render the formed line,
        // they never re-form it.
        fun segsConcat(eps: JSONArray): Boolean =
            NovaStepsView.railLines(eps).all { line ->
                NovaStepsView.railChipSegs(line) != null ||
                    NovaStepsView.railStyledSegments(line).joinToString("") { it.text } == line.text
            }
        check(
            "vscode.segments-concatenate-exact",
            segsConcat(twoEdits) && segsConcat(prose) &&
                segsConcat(
                    JSONArray()
                        .put(step("s1", icon = "search", title = "Searching", detail = "setProviderSettings", ts = 1000, settledTs = 2000))
                        .put(step("f1", icon = "fetch", title = "Fetching", ts = 2000, settledTs = 3000, sites = listOf("https://example.com/x")))
                )
        )
        val totalsSegs = NovaStepsView.railStyledSegments(twoEditLines.last())
        check(
            "vscode.totals-counts-coloured",
            twoEditLines.last().kind == "totals" &&
                totalsSegs.any { it.text == "+6" && it.role == "add" } &&
                totalsSegs.any { it.text == "−3" && it.role == "del" }
        )
        val batchFailSegs = NovaStepsView.railStyledSegments(
            NovaStepsView.railLines(
                JSONArray()
                    .put(step("b1", icon = "folder", title = "Read a.js", target = "/w/a.js", ts = 1000, settledTs = 2000))
                    .put(step("b2", icon = "folder", title = "Read b.js", target = "/w/b.js", state = "fail", ts = 1500, settledTs = 2500))
                    .put(step("b3", icon = "folder", title = "Read c.js", target = "/w/c.js", ts = 2000, settledTs = 3000))
            ).first()
        )
        check(
            "vscode.batch-fail-suffix-role",
            batchFailSegs.last().let { it.text == ", 1 tool call failed" && it.role == "fail" } &&
                batchFailSegs.joinToString("") { it.text } == "Read 2 files, 1 tool call failed"
        )

        // ---------- per-tool dropdown payloads ----------
        val readBreak = NovaStepsView.railStepBreakdown(
            step("r1", icon = "folder", title = "Read File.kt", detail = "lines 40 to 96", target = "/w/File.kt", ts = 1000, settledTs = 2000)
        )
        check(
            "vscode.dropdown-read",
            readBreak.first() == "Read from:" && readBreak.contains("/w/File.kt") &&
                readBreak.contains("lines 40 to 96")
        )
        val webSearchBreak = NovaStepsView.railStepBreakdown(
            step("s1", icon = "web", title = "Searching the web", detail = "nova steps rail", ts = 1000, settledTs = 2000, sites = listOf("https://example.com/a"))
        )
        check(
            "vscode.dropdown-search-web",
            webSearchBreak.first() == "Searched the web:" &&
                webSearchBreak.contains("nova steps rail") &&
                webSearchBreak.contains("https://example.com/a")
        )
        val fileSearchBreak = NovaStepsView.railStepBreakdown(
            step("s2", icon = "search", title = "Searching", detail = "providerSettings", ts = 1000, settledTs = 2000)
        )
        check(
            "vscode.dropdown-search-files",
            fileSearchBreak.first() == "Searched her files:" &&
                fileSearchBreak.contains("providerSettings")
        )
        val editBreak = NovaStepsView.railStepBreakdown(
            step("e1", icon = "edit", title = "Edited store.cjs", target = "/w/store.cjs", tell = "Fixed the vault key read.", ts = 1000, settledTs = 2000, adds = 1, dels = 1)
                .put("diff", JSONArray(listOf("+ val key = readKey()", "- val key = \"\"")))
        )
        check(
            "vscode.dropdown-edit",
            editBreak.first() == "Changed:" && editBreak.contains("store.cjs +1 −1") &&
                editBreak.contains("/w/store.cjs") && editBreak.contains("+ val key = readKey()")
        )
        val fetchBreak = NovaStepsView.railStepBreakdown(
            step("f1", icon = "fetch", title = "Fetching", ts = 1000, settledTs = 2000, sites = listOf("https://example.com/models"))
        )
        check("vscode.dropdown-fetch", fetchBreak.first() == "Fetched from:" && fetchBreak.contains("https://example.com/models"))

        // ---------- §ICON: the spinner seams ----------
        check(
            "vscode.spinner-frames",
            NovaStepsView.railSpinnerFrames() ==
                listOf("⠋", "⠙", "⠹", "⠸", "⠼", "⠴", "⠦", "⠧", "⠇", "⠏")
        )
        check(
            "vscode.spinner-palette",
            NovaStepsView.railSpinnerPalette() ==
                listOf("#8B7CF6", "#A78BFA", "#C4B5FD", "#E8EAF2", "#6D5DF0")
        )
        check(
            "vscode.spinner-frame-clock",
            NovaStepsView.railSpinnerFrameAt(0) == "⠋" &&
                NovaStepsView.railSpinnerFrameAt(89) == "⠋" &&
                NovaStepsView.railSpinnerFrameAt(90) == "⠙" &&
                NovaStepsView.railSpinnerFrameAt(180) == "⠹" &&
                NovaStepsView.railSpinnerFrameAt(900) == "⠋"
        )
        check(
            "vscode.spinner-colour-clock",
            NovaStepsView.railSpinnerColorAt(0) == NovaTheme.LOGO_CYCLE[0] &&
                NovaStepsView.railSpinnerColorAt(90) == NovaTheme.LOGO_CYCLE[1] &&
                NovaStepsView.railSpinnerColorAt(450) == NovaTheme.LOGO_CYCLE[0]
        )
        check("vscode.spinner-frame-pace", NovaStepsView.SPINNER_FRAME_MS == 90L)

        // ---------- the live foot ----------
        val liveGap = JSONArray()
            .put(thinking("t1", "Working it out.", open = false, ts = 1000))
            .put(step("r1", icon = "folder", title = "Read a.js", target = "/w/a.js", ts = 2000, settledTs = 3000))
            .put(step("r2", icon = "folder", title = "Read b.js", target = "/w/b.js", state = "running", ts = 4000, settledTs = 0))
        check(
            "vscode.foot-between-actions",
            NovaStepsView.railFootShows(liveGap, NovaStepsView.railVisibleLines(liveGap, 3500)) &&
                !NovaStepsView.railFootShows(liveGap, NovaStepsView.railVisibleLines(liveGap, 60000)) &&
                NovaStepsView.railFootText() == "Evaluating"
        )
        val settledAll = JSONArray()
            .put(thinking("t1", "Done thinking.", open = false, ts = 1000))
            .put(step("r1", icon = "folder", title = "Read a.js", target = "/w/a.js", ts = 2000, settledTs = 3000))
        check(
            "vscode.foot-settled-none",
            !NovaStepsView.railFootShows(settledAll, NovaStepsView.railVisibleLines(settledAll, 60000))
        )

        // ---------- the seat machinery ----------
        check(
            "vscode.seat-promote",
            NovaBrains.promotedChain(listOf("a", "b", "c"), "c") == listOf("c", "a", "b") &&
                NovaBrains.promotedChain(listOf("a", "b"), "a") == listOf("a", "b") &&
                NovaBrains.promotedChain(listOf("a", "b"), "x") == listOf("a", "b")
        )

        // ---------- source shape: the wiring stands ----------
        val mainSrc = src("NovaMainActivity.kt")
        val stepsViewSrc = src("NovaStepsView.kt")
        val railRegion = stepsViewSrc.substringAfter("fun railView")
        check(
            "vscode.wire-per-step-spinner-slot",
            railRegion.contains("BrailleSpinnerView(act)") &&
                railRegion.contains("railFootShows(episodes, visible)")
        )
        check(
            "vscode.wire-braille-only-icon",
            !stepsViewSrc.contains("class RingSpinnerView") &&
                !stepsViewSrc.contains("RingSpinnerView(act)") &&
                !mainSrc.contains("RingSpinnerView") &&
                stepsViewSrc.contains("class BrailleSpinnerView")
        )
        check(
            "vscode.wire-working-line-spinner",
            mainSrc.contains("row.addView(BrailleSpinnerView(this), spinLp)") &&
                mainSrc.contains("underLogoIconHost?.addView(BrailleSpinnerView(this), spinLp)")
        )
        check(
            "vscode.wire-toggle-homes-exclusive",
            mainSrc.contains(") && !overlayUp && !NovaPhoneHands.savedLive()") &&
                mainSrc.contains("turnLive && NovaPhoneHands.savedLive()")
        )
        check(
            // vc218 §TOP-FLOAT (RP-218-T1) re-pin: the band
            // reservation this leg once pinned is REMOVED by
            // the owner's word — the zone floats; the leg now
            // pins the float truth (band term gone, the bubble
            // still brought to front as it shows).
            "vscode.wire-zone-floats",
            !mainSrc.contains("chatTopInset() + band") &&
                mainSrc.contains("bringChildToFront(zone)")
        )
        check(
            "vscode.wire-seat-dropdown",
            mainSrc.contains("private fun toggleSeatDrop()") &&
                mainSrc.contains("NovaBrains.pickChain(NovaBrains.Pick.MAIN)") &&
                mainSrc.contains("NovaBrains.promotedChain(") &&
                mainSrc.contains("NovaBrains.setPickChain(") &&
                mainSrc.contains("I'm mid-answer — the model pick changes from your next message.") &&
                mainSrc.contains("\"ic_line_chevron_down\", 9, NovaTheme.logoLabel()")
        )
        check(
            "vscode.wire-no-side-line",
            !NovaStepsView.railSpec().connectorLine && !NovaStepsView.railSpec().bubble &&
                !NovaStepsView.railSpec().breakdownBoxed
        )
        // §ICON: the bigger mark — the base wore 52dp; this
        // tree wears 68dp, and the seats derived from the
        // bar's bottom moved with it (84 + the gap, twice).
        val baseMain = baseSrc("NovaMainActivity.kt")
        check(
            "vscode.logo-bigger-than-base",
            baseMain.contains("FrameLayout.LayoutParams(NovaUi.dp(this, 52), NovaUi.dp(this, 52))") &&
                mainSrc.contains("FrameLayout.LayoutParams(NovaUi.dp(this, 68), NovaUi.dp(this, 68))") &&
                mainSrc.split("84 + NovaUnderLogo.GAP_DP").size - 1 == 2
        )

        // ---------- vc218 §FOLD-FIX (RP-218-F1): the fold-toggle exercise ----------
        // The proven root: expansion lived in NO item version,
        // so the chat list's reconcile never rebound a tapped
        // row. The fix folds NovaStepsView.railExpansionStamp
        // into both version seams. This section exercises the
        // stamp at that seam with the rail's real id derivation:
        // toggle twice across a simulated re-render (the record
        // re-read from its stored JSON, as at chat re-entry)
        // must open, then fold, with the stamp returning to its
        // exact starting value.
        val foldRecord = JSONArray()
            .put(thinking("ft1", "I will read both files, fix the store, then run it.", open = false, ts = 1000))
            .put(step("fr1", icon = "folder", title = "Read a.js", target = "/w/a.js", ts = 2000, settledTs = 3000))
            .put(step("fr2", icon = "folder", title = "Read b.js", target = "/w/b.js", ts = 4000, settledTs = 5000))
            .put(step("fe1", icon = "edit", title = "Edited store.cjs", target = "/w/store.cjs", ts = 6000, settledTs = 7000, adds = 3, dels = 1))
            .put(step("fx1", icon = "terminal", title = "Running that in the terminal", ts = 8000, settledTs = 9000))
        val foldLines = NovaStepsView.railLines(foldRecord)
        val batchId = foldLines.first { it.kind == "batch" }.id
        check("fold.batch-id-is-first-step", batchId == "fr1")
        val expanded = HashSet<String>()
        val stamp0 = NovaStepsView.railExpansionStamp(foldRecord, expanded)
        // Tap 1 — open (the toggleRailLine arithmetic: add).
        expanded.add(batchId)
        val stampOpen = NovaStepsView.railExpansionStamp(foldRecord, expanded)
        check("fold.open-moves-stamp", stampOpen != stamp0)
        // The re-render in between: the record re-read from its
        // stored form (chat re-entry) stamps identically.
        val reread = JSONArray(foldRecord.toString())
        check(
            "fold.stamp-stable-across-reread",
            NovaStepsView.railExpansionStamp(reread, expanded) == stampOpen &&
                NovaStepsView.railExpansionStamp(reread, HashSet<String>()) == stamp0
        )
        // Tap 2 — fold (the arithmetic: the add fails, remove).
        if (!expanded.add(batchId)) expanded.remove(batchId)
        check(
            "fold.second-tap-folds",
            NovaStepsView.railExpansionStamp(foldRecord, expanded) == stamp0 && expanded.isEmpty()
        )
        check(
            "fold.orphan-id-inert",
            NovaStepsView.railExpansionStamp(foldRecord, setOf("no-such-line-id")) == stamp0
        )
        check(
            "fold.every-family-moves-stamp",
            foldLines.filter { it.breakdown.isNotEmpty() }.all { line ->
                NovaStepsView.railExpansionStamp(foldRecord, setOf(line.id)) != stamp0
            }
        )
        // A lone step expanded before its run grows keeps its
        // expansion as the batch: the batch's id IS its first
        // step's id.
        val lone = JSONArray()
            .put(step("fr1", icon = "folder", title = "Read a.js", target = "/w/a.js", ts = 2000, settledTs = 3000))
        val grown = JSONArray()
            .put(step("fr1", icon = "folder", title = "Read a.js", target = "/w/a.js", ts = 2000, settledTs = 3000))
            .put(step("fr2", icon = "folder", title = "Read b.js", target = "/w/b.js", ts = 4000, settledTs = 5000))
        check(
            "fold.lone-to-batch-carries",
            NovaStepsView.railLines(lone).first().id == "fr1" &&
                NovaStepsView.railLines(grown).first { it.kind == "batch" }.id == "fr1" &&
                NovaStepsView.railExpansionStamp(grown, setOf("fr1")) != NovaStepsView.railExpansionStamp(grown, emptySet())
        )
        // The two version seams carry the stamp; the base
        // tree's seams do not (the seam is this build's).
        check(
            "fold.wire-message-version-folds-stamp",
            mainSrc.contains("NovaStepsView.railExpansionStamp(railEps, railExpanded)")
        )
        check(
            "fold.wire-live-version-folds-stamp",
            mainSrc.contains("NovaStepsView.railExpansionStamp(arr, railExpanded)")
        )
        check(
            "fold.wire-stamp-absent-in-base",
            !baseMain.contains("railExpansionStamp")
        )

        if (failures == 0) {
            println("STEPSVSCODE FIXTURE: ALL PASS")
        } else {
            println("STEPSVSCODE FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
