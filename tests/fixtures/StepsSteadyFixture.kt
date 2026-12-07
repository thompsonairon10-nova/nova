package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * StepsSteadyFixture — the vc233 §STEPS-STEADY form's
 * checks (owner, 2026-12-06 — build 141, shaped in his
 * previews and approved "Perfect", with the
 * §STEPS-ATTACHED addition of the same morning).
 *
 * Host proof over the steady formation seams in
 * NovaStepsView (stepLineText and the RailLine.lineText
 * carriage), NovaUnderLogo (the 3000 ms hold, the
 * dot-less dress, the neck seat arithmetic) and source
 * pins for the view behaviour formation alone cannot
 * prove:
 *  - FOUR WORDS: every live step line is the SAME
 *    string on both live surfaces (the up-top bubble
 *    and the in-chat live line), formed from the
 *    record's own deed + object, capped at four words;
 *    his examples of record stand as the table.
 *  - THE COMPOSITION RULE (owner, 2026-12-06): the
 *    line builds from the record's stamped KIND +
 *    TARGET only (stepKindOf, §KIND-REGISTRY); his
 *    example stands verbatim ("GitHub automation" →
 *    "Searching GitHub for automation"); a record with
 *    no target genuinely available reads "Working",
 *    and only then.
 *  - NO FADE: no alpha drive stands on the live step
 *    in either place (the up-top swap's animation and
 *    the in-chat icon pulse are gone); step changes
 *    are hard cuts by whole rebuild.
 *  - NO SPINNER UP TOP: the dress carries no dot and
 *    the drive's seating leg is gated on the dress, so
 *    no spinner can stand in the under-logo slot; the
 *    bubble carries the four words alone.
 *  - PACE: 3000 ms on both clocks.
 *  - ATTACHED: the bubble ITSELF is pulled up to the
 *    WORD of her logo — its seat is the wordmark's
 *    baseline (wordBottomDp, measured on the shipped
 *    artwork) less a 2 dp tuck, and NO connector piece
 *    (no neck, stub or tab) stands anywhere in the
 *    activity (his correction 2026-12-06 05:07 EST:
 *    "It needs to be attached"; his precision 05:14
 *    EST: "The bubble should attach to the word nova";
 *    his join detail 05:36 EST: no visible connector —
 *    the bubble's own surface meets the word).
 *  - REGISTRY (vc238, build 146 — owner, 2026-12-07:
 *    "So u need to update the registry right" / "Add
 *    this to this build"): the kind registry widened
 *    to every producer stamp; two pins here are
 *    re-pinned for that reason, each named at its
 *    check — the bare plan record resolves PLAN and
 *    reads its kind's bare deed. The standing six
 *    kinds' example lines are unmoved, word for word.
 *    The widened registry's own checks stand in
 *    StepsRegistryFixture.
 *  - DROPPED (vc237, build 145 — owner, 2026-12-06
 *    22:56 EST: "Build it — drop the up-top steps in
 *    the app"; his reason in his words: "right now
 *    its covering the logo"): the seat DROPS — the
 *    bubble's top edge hangs 6 dp BELOW the word's
 *    baseline (seat 68 = wordBottomDp 62 +
 *    ZONE_WORD_GAP_DP 6), so the emblem and the word
 *    stand fully visible, never covered. The 2 dp
 *    tuck of the vc233 form stands superseded by
 *    this word; the ATTACH pin below is re-pinned to
 *    the dropped seat for this reason. No connector
 *    piece stands anywhere in the activity, as
 *    before.
 *  - RESEARCH: the progress section is one of the
 *    steps for the rule — its live line is four words
 *    and its full progress sentence stands in its
 *    breakdown (and so in its live dropdown).
 *  - SETTLE: the standing formations are unmoved —
 *    the zone clears when no step stands (no parking),
 *    and the settled rail stands no step lines.
 *
 * Usage: StepsSteadyFixture <tempdir> <checkoutRoot>
 */
object StepsSteadyFixture {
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

    private fun rec(
        id: String, icon: String, title: String, doing: String,
        state: String = "done", detail: String = "", target: String = "",
        ts: Long = 1_000L, settledTs: Long = 2_000L,
        extra: (JSONObject) -> Unit = {}
    ): JSONObject {
        val o = JSONObject()
            .put("kind", "step").put("id", id).put("type", "tool").put("icon", icon)
            .put("title", title).put("doing", doing).put("state", state)
            .put("ts", ts).put("settledTs", settledTs)
        if (detail.isNotEmpty()) o.put("detail", detail)
        if (target.isNotEmpty()) o.put("target", target)
        extra(o)
        return o
    }

    private fun words(s: String): Int =
        s.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.size

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        val viewSrc = src("NovaStepsView.kt")
        val mainSrc = src("NovaMainActivity.kt")

        // ---------- records, in the emit sites' shapes ----------
        val searchGitHub = rec(
            "t1", "search", "Search the web", "Searching the web",
            detail = "android sdk phone automation"
        ) { it.put("sites", JSONArray().put("https://github.com/search?q=android")) }
        val readCanon = rec(
            "t2", "book", "Read android-sdk-automation.md", "Reading the file",
            detail = "lines 1 to 40",
            target = "/home/nova/knowledge/android-sdk-automation.md"
        )
        val terminalLs = rec(
            "t3", "terminal", "Run ls", "Running that in the terminal",
            detail = "ls -la ~/knowledge"
        )
        val editDisplay = rec(
            "t4", "edit", "Edit NovaMainActivity.kt", "Editing display",
            target = "/app/src/NovaMainActivity.kt"
        ) { it.put("adds", 12).put("dels", 3) }
        val fetchTube = rec(
            "t5", "fetch", "Fetch a page", "Fetching that page",
            detail = "https://www.youtube.com/watch?v=x"
        )
        val failRun = rec(
            "t6", "terminal", "Run make", "Running that in the terminal",
            state = "fail", detail = "make all"
        )
        val planBare = rec(
            "t7", "plan", "Plan", "No engine-held plan for this turn"
        )
        val bareSearch = rec("t8", "search", "Search the web", "Searching the web")

        // ---------- the table: his examples of record ----------
        check("STEADY web search: Searching GitHub for automation",
            NovaStepsView.stepLineText(searchGitHub) == "Searching GitHub for automation")
        check("STEADY read: Reading android automation file",
            NovaStepsView.stepLineText(readCanon) == "Reading android automation file")
        check("STEADY terminal: Running terminal ls command",
            NovaStepsView.stepLineText(terminalLs) == "Running terminal ls command")
        check("STEADY edit: Editing the display file",
            NovaStepsView.stepLineText(editDisplay) == "Editing the display file")
        check("STEADY fetch: the site word and the page",
            NovaStepsView.stepLineText(fetchTube) == "Fetching YouTube page")
        check("STEADY a failed step keeps its shipped failure form",
            NovaStepsView.stepLineText(failRun) == "\"Run\" failed")

        // ---------- the owner's implementation rule ----------
        // (2026-12-06: kind + target compose the line; one
        // shared registry; "Working" only when a target
        // genuinely isn't available.)
        val kindTarget = rec(
            "k1", "search", "Search the web", "Searching the web",
            target = "GitHub automation"
        )
        check("RULE kind + target compose the line (his example, verbatim)",
            NovaStepsView.stepLineText(kindTarget) == "Searching GitHub for automation")
        check("RULE the kind resolves from the producer's stamp alone",
            NovaStepsView.stepKindOf(searchGitHub) == "SEARCH" &&
                NovaStepsView.stepKindOf(readCanon) == "READ" &&
                NovaStepsView.stepKindOf(terminalLs) == "TERMINAL" &&
                NovaStepsView.stepKindOf(editDisplay) == "EDIT" &&
                NovaStepsView.stepKindOf(fetchTube) == "FETCH" &&
                // vc238 §REGISTRY re-pin (build 146 — owner,
                // 2026-12-07, the registry update he ordered):
                // plan is a stamped kind now, so the bare plan
                // record resolves PLAN, not OTHER. The pin's
                // old form pinned the pre-registry resolution.
                NovaStepsView.stepKindOf(planBare) == "PLAN")
        check("RULE the registry's icon leg agrees with the kind leg on the same stamp",
            NovaStepsView.stepIconResFor("tool", "search") == "ic_step_search" &&
                NovaStepsView.stepIconResFor("tool", "book") == "ic_step_book" &&
                NovaStepsView.stepIconResFor("tool", "terminal") == "ic_step_terminal" &&
                NovaStepsView.stepIconResFor("tool", "edit") == "ic_line_pencil")
        // vc238 §REGISTRY re-pin (build 146 — owner,
        // 2026-12-07): this check pinned the bare plan
        // record's line as "Working". Under the widened
        // registry the record carries a kind (PLAN), and a
        // kinded record reads its kind's bare deed — its
        // doing field is a status sentence, not a deed
        // phrase, and it names no target, so the deed
        // stands alone. "Working" is reserved for a record
        // with no kind, no deed phrase and no target (the
        // bare search below, and StepsRegistryFixture's
        // unstamped record).
        check("RULE a plan with no target and no deed phrase reads its kind's bare deed (re-pinned, build 146)",
            NovaStepsView.stepLineText(planBare) == "Planning" &&
                NovaStepsView.stepLineText(planBare) != NovaStepsView.WORKING_LINE)
        check("RULE a search stamped with no target yet: Working, not an invented object",
            NovaStepsView.stepLineText(bareSearch) == "Working")

        // ---------- the cap is hard, whatever the record carries ----------
        val longQuery = rec(
            "c1", "search", "Search the web", "Searching the web",
            detail = "one two three four five six seven eight nine ten eleven twelve"
        ) { it.put("sites", JSONArray().put("https://github.com/x")) }
        val longName = rec(
            "c2", "book", "Read a file", "Reading the file",
            target = "/x/alpha-beta-gamma-delta-epsilon-zeta.md"
        )
        val stackSearch = rec(
            "c3", "search", "Search the web", "Searching the web",
            detail = "kotlin android room database migration"
        ) { it.put("sites", JSONArray().put("https://stackoverflow.com/q/1")) }
        val capSet = listOf(
            searchGitHub, readCanon, terminalLs, editDisplay, fetchTube,
            planBare, bareSearch, longQuery, longName, stackSearch
        )
        check("STEADY every formed line stands at four words or fewer",
            capSet.all { words(NovaStepsView.stepLineText(it)) in 1..4 })

        // ---------- the same string on both live surfaces ----------
        val formed = NovaStepsView.railLines(JSONArray().put(searchGitHub))
        check("STEADY formation carries the line on the RailLine",
            formed.size == 1 &&
                formed[0].lineText == "Searching GitHub for automation" &&
                formed[0].lineText == NovaStepsView.stepLineText(searchGitHub))
        check("STEADY the live standing line carries the same string",
            NovaStepsView.liveStepLine(JSONArray().put(searchGitHub), 5_000L)
                ?.lineText == "Searching GitHub for automation")
        val rowStart = viewSrc.indexOf(
            "private fun stepRowView(\n        act: NovaMainActivity,\n        line: RailLine,")
        val rowEnd = viewSrc.indexOf("fun railView(", rowStart)
        val row = if (rowStart >= 0 && rowEnd > rowStart)
            viewSrc.substring(rowStart, rowEnd) else ""
        check("PIN stepRowView found", row.isNotEmpty())
        check("PIN the live row's title is the line's steady text",
            row.contains("live && line.lineText.isNotEmpty()") &&
                row.contains("line.lineText"))

        // ---------- no fade on the live step, either place ----------
        check("PIN no alpha animation stands in the live row",
            row.isNotEmpty() && !row.contains("animate()"))
        check("PIN the formation carries no fade drive (no live-slot alpha seam)",
            !viewSrc.contains("railLiveSlot") &&
                viewSrc.contains("fun stepLineText(e: JSONObject)"))

        // ---------- no spinner up top ----------
        check("STEADY the dress: the bubble stands, the dot is gone",
            NovaUnderLogo.doingLineDress().bubble &&
                !NovaUnderLogo.doingLineDress().dot)
        val tickStart = mainSrc.indexOf("private fun tickChrome()")
        val tickEnd = mainSrc.indexOf("\n    private fun ", tickStart + 10)
        val tick = if (tickStart >= 0 && tickEnd > tickStart)
            mainSrc.substring(tickStart, tickEnd) else ""
        check("PIN tickChrome found", tick.isNotEmpty())
        check("PIN the drive seats the spinner only under the dress's dot",
            tick.contains("NovaUnderLogo.doingLineDress().dot"))
        check("PIN the zone's icon host collapses at build under the dot-less dress",
            mainSrc.contains("zoneIconHost.visibility = View.GONE"))

        // ---------- pace: 3000 on both clocks ----------
        check("STEADY pace is 3000 ms on both clocks",
            NovaStepsView.RAIL_CHAT_PACE_MS == 3000L &&
                NovaUnderLogo.MIN_HOLD_MS == 3000L)

        // ---------- dropped: the bubble hangs below the word ----------
        check("ATTACH the anchor is the word: its baseline inside the frame reads 62",
            NovaUnderLogo.wordBottomDp() == 62)
        check("DROP the bubble hangs below the word: its seat is the baseline plus the 6 dp gap, top edge clear of the word's bottom so the logo cannot be covered",
            NovaUnderLogo.ZONE_WORD_GAP_DP == 6 &&
                NovaUnderLogo.zoneSeatDp() == 68 &&
                NovaUnderLogo.zoneSeatDp() ==
                    NovaUnderLogo.wordBottomDp() + NovaUnderLogo.ZONE_WORD_GAP_DP &&
                NovaUnderLogo.zoneSeatDp() > NovaUnderLogo.wordBottomDp() &&
                NovaUnderLogo.zoneSeatDp() < 84)
        check("PIN no connector piece exists in the activity (no neck, no stub, no tab)",
            !mainSrc.contains("underLogoNeck") && !mainSrc.contains("NECK_"))
        check("PIN the activity seats the bubble itself at the seam's seat",
            mainSrc.contains("NovaUnderLogo.zoneSeatDp()"))
        check("PIN the activity builds the glow beside the zone",
            mainSrc.contains("underLogoGlow") &&
                mainSrc.contains("GradientDrawable.RADIAL_GRADIENT"))

        // ---------- settle: the zone still clears, no parking ----------
        check("SETTLE the zone line is the running line or nothing (no closing park)",
            NovaUnderLogo.zoneLine("", "Done — 20 sources gathered", true, true) == "" &&
                NovaUnderLogo.zoneLine("Searching GitHub for automation", "", true, false) ==
                    "Searching GitHub for automation")

        // ---------- research: one of the steps for the rule ----------
        val g1 = rec(
            "g1", "search", "Search the web", "Searching the web",
            detail = "android sdk", ts = 1_000L, settledTs = 1_500L
        ) { it.put("sites", JSONArray().put("https://github.com/a")) }
        val g2 = rec(
            "g2", "search", "Search the web", "Searching the web",
            detail = "android automation", ts = 2_000L, settledTs = 2_500L
        ) { it.put("sites", JSONArray().put("https://github.com/b")) }
        val group = NovaStepsView.railLines(JSONArray().put(g1).put(g2))
        check("RESEARCH two searches form the one section",
            group.size == 1)
        val gLine = group.first()
        check("RESEARCH the section's text is the latest progress sentence",
            gLine.text == "Search returned the same source again — github.com")
        check("RESEARCH the section's live line is four words",
            gLine.lineText == "Searching GitHub for automation" &&
                words(gLine.lineText) == 4)
        check("RESEARCH the full progress text stands in the section's breakdown",
            gLine.breakdown.contains("Search returned the same source again — github.com"))
        check("RESEARCH the live dropdown carries the progress sentence; the settled row's does not double it",
            NovaStepsView.stepDetailLines(gLine, gLine.lineText)
                .contains("Search returned the same source again — github.com") &&
                !NovaStepsView.stepDetailLines(gLine)
                    .contains("Search returned the same source again — github.com"))

        // ---------- the live dropdown keeps the whole detail ----------
        val termLine = NovaStepsView.railLines(JSONArray().put(terminalLs)).first()
        check("STEADY the whole command stands in the live line's dropdown",
            NovaStepsView.stepDetailLines(termLine, termLine.lineText)
                .contains("ls -la ~/knowledge"))

        println("StepsSteadyFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
