package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * Vc92SelfWatchFixture — host proof for vc92 Fix 11 (owner
 * 2026-11-19 00:19 EST): her self-observation pass over her
 * OWN rendered surfaces (NovaSelfWatch), extending — never
 * duplicating — the standing state-level heal engine
 * (NovaSelfHeal, pinned by SelfHealFixture).
 *
 * The pass is pure over a view-state snapshot, so every
 * fault is seeded here without a device:
 *  - (a) COLLAPSED_TEXT_WIDTH: a long message text measured
 *    at a fraction of the thread width — named exactly with
 *    its measured values, classified a CODE defect, reported
 *    as a defect and NOT healed over (no repair seam runs);
 *  - (b) OCCLUDING_OVERLAY: a floating view's bounds
 *    intersecting a message's bounds — code defect, exact
 *    bounds + overlap area in the tell;
 *  - (c) OFFSCREEN_OVERFLOW: a thread child extending past
 *    the viewport's right edge — code defect, excess px in
 *    the tell; vertical extent (scroll) never faults;
 *  - (d) DUPLICATE_THINKING_IN_TURN: two thinking tabs for
 *    one turn — STATE-repairable: the drain seam runs, the
 *    fault is reported HEALED; when the drain does not land
 *    it escalates to a defect, never a healed claim;
 *  - (e) HUNG_STEP_AFTER_TURN_END: a step still "running"
 *    after the turn ended — STATE-repairable through the
 *    settle seam (named ids); the same step mid-turn (turn
 *    not ended) is legitimate and never faulted.
 *  - A healthy snapshot produces no faults, no reports, no
 *    repair calls; short texts in narrow measures (a chip,
 *    a badge) never trip the collapse check; every fault's
 *    tell carries its name + measured evidence (Fix 10).
 *  - Wiring shape: NovaSelfWatch carries no Android / UI
 *    vocabulary and names no chat or heal class (the report
 *    door is a seam); NovaSelfHeal installs the reporter
 *    (its start installs NovaSelfWatch's Reporter and its
 *    queue helper journals under the heal kind).
 *
 * AUDIT ADDENDUM (vc92 audit — AUDIT-REPORT.md + LANE3):
 *  - E-S2 seam (i) / P-13: the CONTENT post-condition over
 *    the episode model — a thinking body or step field that
 *    is the literal string "null" (E-1's species), and a
 *    one-word-per-line body shape, are caught where episodes
 *    settle (episodesFromJson → inspectContent →
 *    runContentPass), named exactly as CODE defects;
 *  - E-S2 seam (ii): the layout read-back entry point
 *    (runLayoutReadBack) the post-render hook calls;
 *  - E-4 / E-S1: NovaSelfHeal's bundled-asset verification —
 *    the core / contract / catalog / roster / skills-index
 *    assets must load non-empty in shipped shape; a fake
 *    loader seeds empty, unparseable and missing assets and
 *    each is named, journalled (stage "asset-verify") and
 *    queued — never silently cached, never "repaired";
 *  - P-12: the healer journals its own pass failures —
 *    notePassFailure lands a kind-"selfheal" / stage-
 *    "pass-failure" journal entry naming the error, and the
 *    source pin counts its call sites in the pass guards.
 *
 * NOT proven here (named in the lane report): the live
 * snapshot collector over her real view tree and the two
 * coordinator hooks (content pass at the settle site,
 * layout read-back after the render) — integration wiring
 * over the seams pinned here; the production StepsSeam
 * adapter over the steps model rides the same integration.
 * The NovaContext / NovaRoster loader change (never cache
 * an empty load) is another lane's file — defined exactly
 * in the lane report for the coordinator to apply.
 *
 * Usage: Vc92SelfWatchFixture <tempdir> <treeRoot>
 */
object Vc92SelfWatchFixture {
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
    }

    private class FakeSteps(var drainLands: Boolean = true) : NovaSelfWatch.StepsSeam {
        val settleCalls = mutableListOf<List<String>>()
        var drainCalls = 0
        override fun settleRunningSteps(ids: List<String>): List<String> {
            settleCalls.add(ids)
            return ids
        }
        override fun drainStaleEpisodes(): Boolean {
            drainCalls++
            return drainLands
        }
    }

    private val LONG_TEXT =
        "Here is the full answer with every step spelled out plainly so you can follow " +
            "along at home without guessing what happened or what comes next in the work."

    private fun healthy(): NovaSelfWatch.Snapshot = NovaSelfWatch.Snapshot(
        turnId = "turn-1",
        threadWidthPx = 1056,
        viewport = NovaSelfWatch.Bounds(0, 200, 1056, 1800),
        texts = listOf(NovaSelfWatch.TextSnap("msg-1", LONG_TEXT, 1000)),
        messages = listOf(NovaSelfWatch.ViewSnap("msg-1", "message", NovaSelfWatch.Bounds(24, 300, 1032, 700))),
        overlays = listOf(NovaSelfWatch.ViewSnap("logo", "floating", NovaSelfWatch.Bounds(880, 60, 1000, 180))),
        children = listOf(NovaSelfWatch.ViewSnap("msg-1", "message", NovaSelfWatch.Bounds(24, 300, 1032, 700))),
        thinkingTabsInTurn = 1,
        thinkingEpisodeIds = listOf("th-1"),
        steps = listOf(NovaSelfWatch.StepSnap("st-1", "Reading the file", "done")),
        turnEnded = true
    )

    @JvmStatic
    fun main(args: Array<String>) {
        val reporter = FakeReporter()
        NovaSelfWatch.installReporter(reporter)

        // ---------- healthy: silence ----------
        run {
            val steps = FakeSteps()
            val res = NovaSelfWatch.runPass(healthy(), steps)
            check("vc92 watch: a healthy snapshot produces no faults", res.faults.isEmpty())
            check(
                "vc92 watch: a healthy pass reports nothing and repairs nothing",
                reporter.healedLines.isEmpty() && reporter.defectLines.isEmpty() &&
                    steps.settleCalls.isEmpty() && steps.drainCalls == 0
            )
        }

        // ---------- (a) collapsed text: code defect, exact tell, not healed ----------
        run {
            val steps = FakeSteps()
            val snap = healthy().copy(
                texts = listOf(NovaSelfWatch.TextSnap("msg-3", LONG_TEXT, 92))
            )
            val res = NovaSelfWatch.runPass(snap, steps)
            val f = res.faults.singleOrNull()
            check(
                "vc92 watch (a): a long text at 92px of a 1056px thread is COLLAPSED_TEXT_WIDTH",
                f != null && f.name == NovaSelfWatch.FAULT_COLLAPSED_TEXT
            )
            check(
                "vc92 watch (a): the tell carries the measured evidence (92px, 1056px, 8%, char + word counts)",
                f != null && f.tell().startsWith("COLLAPSED_TEXT_WIDTH:") &&
                    f.tell().contains("92px") && f.tell().contains("1056px") &&
                    f.tell().contains("(8%)") && f.tell().contains("${LONG_TEXT.length} chars")
            )
            check(
                "vc92 watch (a): collapse is a CODE defect — reported as a defect, never healed over (no repair seam ran)",
                f != null && !f.stateRepairable && res.defects.contains(f) && res.healed.isEmpty() &&
                    steps.settleCalls.isEmpty() && steps.drainCalls == 0 &&
                    reporter.defectLines.any { it.contains("COLLAPSED_TEXT_WIDTH") && it.contains("needs the next build") }
            )
            reporter.defectLines.clear()
        }

        // ---------- collapse guards: short / wide-enough texts never fault ----------
        run {
            val chip = healthy().copy(
                texts = listOf(NovaSelfWatch.TextSnap("chip-1", "OK", 92))
            )
            val wideEnough = healthy().copy(
                texts = listOf(NovaSelfWatch.TextSnap("msg-4", LONG_TEXT, 500))
            )
            check(
                "vc92 watch (a): a short text in a narrow measure (a chip) is not a collapse",
                NovaSelfWatch.inspect(chip).none { it.name == NovaSelfWatch.FAULT_COLLAPSED_TEXT }
            )
            check(
                "vc92 watch (a): a long text at 500px of 1056px (47%) is not a collapse",
                NovaSelfWatch.inspect(wideEnough).none { it.name == NovaSelfWatch.FAULT_COLLAPSED_TEXT }
            )
        }

        // ---------- (b) occluding overlay: code defect, exact bounds ----------
        run {
            val steps = FakeSteps()
            val snap = healthy().copy(
                overlays = listOf(
                    NovaSelfWatch.ViewSnap("float-x", "floating", NovaSelfWatch.Bounds(800, 600, 1040, 760))
                )
            )
            val res = NovaSelfWatch.runPass(snap, steps)
            val f = res.faults.singleOrNull { it.name == NovaSelfWatch.FAULT_OCCLUDING_OVERLAY }
            check(
                "vc92 watch (b): an overlay intersecting a message is OCCLUDING_OVERLAY with its bounds + the message's + the overlap area",
                f != null && f.tell().contains("'float-x'") && f.tell().contains("[800,600,1040,760]") &&
                    f.tell().contains("'msg-1'") && f.tell().contains("[24,300,1032,700]") &&
                    f.tell().contains("23200 px2")
            )
            check(
                "vc92 watch (b): occlusion is a CODE defect — defect-reported, not healed over",
                f != null && !f.stateRepairable && res.defects.contains(f) && res.healed.isEmpty() &&
                    reporter.defectLines.any { it.contains("OCCLUDING_OVERLAY") }
            )
            reporter.defectLines.clear()
        }

        // ---------- (c) off-screen overflow: horizontal only ----------
        run {
            val steps = FakeSteps()
            val snap = healthy().copy(
                children = listOf(
                    NovaSelfWatch.ViewSnap("row-7", "message", NovaSelfWatch.Bounds(24, 300, 1104, 700)),
                    // Taller than the viewport is scroll, not a fault.
                    NovaSelfWatch.ViewSnap("msg-9", "message", NovaSelfWatch.Bounds(24, 300, 1032, 4200))
                )
            )
            val res = NovaSelfWatch.runPass(snap, steps)
            val f = res.faults.singleOrNull()
            check(
                "vc92 watch (c): a child 48px past the viewport's right edge is OFFSCREEN_OVERFLOW (vertical extent never faults)",
                f != null && f.name == NovaSelfWatch.FAULT_OFFSCREEN_OVERFLOW &&
                    f.tell().contains("'row-7'") && f.tell().contains("48px") && f.tell().contains("on the right")
            )
            check(
                "vc92 watch (c): overflow is a CODE defect — defect-reported, not healed over",
                f != null && !f.stateRepairable && res.defects.contains(f) && res.healed.isEmpty() &&
                    reporter.defectLines.any { it.contains("OFFSCREEN_OVERFLOW") }
            )
            reporter.defectLines.clear()
        }

        // ---------- (d) duplicate thinking: state fault, healed via the drain ----------
        run {
            val steps = FakeSteps()
            val snap = healthy().copy(thinkingTabsInTurn = 2, thinkingEpisodeIds = listOf("th-1", "th-1b"))
            val res = NovaSelfWatch.runPass(snap, steps)
            val f = res.faults.singleOrNull()
            check(
                "vc92 watch (d): two thinking tabs in one turn is DUPLICATE_THINKING_IN_TURN with the count + episode ids",
                f != null && f.name == NovaSelfWatch.FAULT_DUPLICATE_THINKING &&
                    f.tell().contains("rendered 2 thinking tabs") && f.tell().contains("th-1b")
            )
            check(
                "vc92 watch (d): the drain seam ran once and the fault is reported HEALED in chat",
                steps.drainCalls == 1 && res.healed.contains(f) && res.defects.isEmpty() &&
                    reporter.healedLines.any { it.contains("DUPLICATE_THINKING_IN_TURN") && it.contains("fixed it") }
            )
            reporter.healedLines.clear()
        }

        // ---------- (d) escalation: a drain that does not land is a defect, never a healed claim ----------
        run {
            val steps = FakeSteps(drainLands = false)
            val snap = healthy().copy(thinkingTabsInTurn = 3, thinkingEpisodeIds = listOf("th-1", "th-2", "th-3"))
            val res = NovaSelfWatch.runPass(snap, steps)
            val f = res.faults.singleOrNull()
            check(
                "vc92 watch (d): when the drain does not land, the fault escalates to a defect — no healed claim",
                f != null && res.healed.isEmpty() && res.defects.contains(f) &&
                    reporter.defectLines.any { it.contains("DUPLICATE_THINKING_IN_TURN") && it.contains("did not land") }
            )
            reporter.defectLines.clear()
        }

        // ---------- (e) hung step: state fault, settled by name; mid-turn running is fine ----------
        run {
            val steps = FakeSteps()
            val snap = healthy().copy(
                steps = listOf(
                    NovaSelfWatch.StepSnap("st-1", "Reading the file", "done"),
                    NovaSelfWatch.StepSnap("st-9", "Running the builder", "running")
                ),
                turnEnded = true
            )
            val res = NovaSelfWatch.runPass(snap, steps)
            val f = res.faults.singleOrNull()
            check(
                "vc92 watch (e): a step still running after the turn ended is HUNG_STEP_AFTER_TURN_END naming the step + its title",
                f != null && f.name == NovaSelfWatch.FAULT_HUNG_STEP &&
                    f.tell().contains("'st-9'") && f.tell().contains("Running the builder")
            )
            check(
                "vc92 watch (e): the settle seam received exactly the running ids and the fault is reported HEALED",
                steps.settleCalls == listOf(listOf("st-9")) && res.healed.contains(f) &&
                    reporter.healedLines.any { it.contains("HUNG_STEP_AFTER_TURN_END") }
            )
            reporter.healedLines.clear()
            val midTurn = snap.copy(turnEnded = false)
            check(
                "vc92 watch (e): the same running step MID-turn is legitimate — no fault",
                NovaSelfWatch.inspect(midTurn).none { it.name == NovaSelfWatch.FAULT_HUNG_STEP }
            )
        }

        // ---------- combined: every fault in one snapshot is named ----------
        run {
            val steps = FakeSteps()
            val snap = healthy().copy(
                texts = listOf(NovaSelfWatch.TextSnap("msg-3", LONG_TEXT, 92)),
                overlays = listOf(NovaSelfWatch.ViewSnap("float-x", "floating", NovaSelfWatch.Bounds(800, 600, 1040, 760))),
                children = listOf(NovaSelfWatch.ViewSnap("row-7", "message", NovaSelfWatch.Bounds(24, 300, 1104, 700))),
                thinkingTabsInTurn = 2,
                steps = listOf(NovaSelfWatch.StepSnap("st-9", "Running the builder", "running")),
                turnEnded = true
            )
            val res = NovaSelfWatch.runPass(snap, steps)
            check(
                "vc92 watch: one pass names all five fault classes at once",
                res.faults.map { it.name }.toSet() == setOf(
                    NovaSelfWatch.FAULT_COLLAPSED_TEXT, NovaSelfWatch.FAULT_OCCLUDING_OVERLAY,
                    NovaSelfWatch.FAULT_OFFSCREEN_OVERFLOW, NovaSelfWatch.FAULT_DUPLICATE_THINKING,
                    NovaSelfWatch.FAULT_HUNG_STEP
                )
            )
            check(
                "vc92 watch: the split is honest — the two state faults healed, the three code defects named as defects",
                res.healed.map { it.name }.toSet() == setOf(
                    NovaSelfWatch.FAULT_DUPLICATE_THINKING, NovaSelfWatch.FAULT_HUNG_STEP
                ) && res.defects.map { it.name }.toSet() == setOf(
                    NovaSelfWatch.FAULT_COLLAPSED_TEXT, NovaSelfWatch.FAULT_OCCLUDING_OVERLAY,
                    NovaSelfWatch.FAULT_OFFSCREEN_OVERFLOW
                )
            )
            reporter.healedLines.clear()
            reporter.defectLines.clear()
        }

        // ---------- the turn-end entry: capture seam ----------
        run {
            val steps = FakeSteps()
            val src = object : NovaSelfWatch.SnapshotSource {
                override fun capture(): NovaSelfWatch.Snapshot? = healthy()
            }
            val nullSrc = object : NovaSelfWatch.SnapshotSource {
                override fun capture(): NovaSelfWatch.Snapshot? = null
            }
            check(
                "vc92 watch: runTurnEndPass runs the captured snapshot; a null capture is a no-pass (null result), never a fault",
                NovaSelfWatch.runTurnEndPass(src, steps)?.faults?.isEmpty() == true &&
                    NovaSelfWatch.runTurnEndPass(nullSrc, steps) == null
            )
        }

        // ---------- E-S2 seam (i): the content post-condition ----------
        run {
            val record = JSONArray()
                .put(JSONObject().put("kind", "thinking").put("id", "th-null").put("text", "null").put("open", false))
                .put(JSONObject().put("kind", "step").put("id", "st-null").put("title", "Reading").put("tell", "null").put("state", "done"))
                .put(JSONObject().put("kind", "thinking").put("id", "th-ok").put("text", "Weighing the options before I pick the tool.").put("open", false))
            val episodes = NovaSelfWatch.episodesFromJson(record)
            check(
                "vc92 content: episodesFromJson converts the settled record (kinds, ids, body + step fields)",
                episodes.size == 3 && episodes[0].kind == "thinking" && episodes[0].text == "null" &&
                    episodes[1].tell == "null" && episodes[2].id == "th-ok"
            )
            val faults = NovaSelfWatch.inspectContent(episodes)
            check(
                "vc92 content (E-1 species): a literal-\"null\" thinking body AND a literal-\"null\" step tell are both NULL_EPISODE_CONTENT, naming episode + field",
                faults.size == 2 && faults.all { it.name == NovaSelfWatch.FAULT_NULL_CONTENT } &&
                    faults.any { it.tell().contains("'th-null'") && it.tell().contains("body") } &&
                    faults.any { it.tell().contains("'st-null'") && it.tell().contains("'tell'") }
            )
            check(
                "vc92 content: null content is a CODE defect — never state-repairable",
                faults.all { !it.stateRepairable }
            )
            val res = NovaSelfWatch.runContentPass(episodes)
            check(
                "vc92 content: the content pass reports each null as a defect in chat and heals nothing",
                res.defects.size == 2 && res.healed.isEmpty() &&
                    reporter.defectLines.count { it.contains("NULL_EPISODE_CONTENT") } == 2
            )
            reporter.defectLines.clear()
        }
        run {
            val oneWord = (1..10).joinToString("\n") { "word$it" }
            val episodes = listOf(
                NovaSelfWatch.EpisodeSnap(kind = "thinking", id = "th-lines", text = oneWord),
                NovaSelfWatch.EpisodeSnap(kind = "thinking", id = "th-prose", text = LONG_TEXT),
                NovaSelfWatch.EpisodeSnap(kind = "thinking", id = "th-short", text = "one\ntwo\nthree")
            )
            val faults = NovaSelfWatch.inspectContent(episodes)
            check(
                "vc92 content: a 10-line / 10-word thinking body is ONE_WORD_PER_LINE_CONTENT with its line + word counts; prose and short bodies are clean",
                faults.size == 1 && faults[0].name == NovaSelfWatch.FAULT_ONE_WORD_PER_LINE &&
                    faults[0].tell().contains("'th-lines'") && faults[0].tell().contains("10 lines carrying 10 words")
            )
        }

        // ---------- E-S2 seam (ii): the layout read-back entry ----------
        run {
            val steps = FakeSteps()
            val hungSrc = object : NovaSelfWatch.SnapshotSource {
                override fun capture(): NovaSelfWatch.Snapshot? = healthy().copy(
                    steps = listOf(NovaSelfWatch.StepSnap("st-9", "Running the builder", "running")),
                    turnEnded = true
                )
            }
            val res = NovaSelfWatch.runLayoutReadBack(hungSrc, steps)
            check(
                "vc92 layout: runLayoutReadBack is the post-render entry — it captures, detects and heals through the same seams",
                res != null && res.healed.map { it.name } == listOf(NovaSelfWatch.FAULT_HUNG_STEP) &&
                    steps.settleCalls == listOf(listOf("st-9"))
            )
            reporter.healedLines.clear()
        }

        // ---------- E-4 / E-S1: bundled-asset verification + P-12 pass failures ----------
        run {
            val dir = File(args[0])
            dir.mkdirs()
            // The gated app's real condition (the SelfHealFixture
            // pattern): a signed-in account whose id is the store
            // partition id, so accountScope == sessionId and the
            // report door's scope rule passes the queued lines.
            val regW = NovaAccounts.reg()
            val acctW = NovaLoginLogic.createAccount(
                regW, "Watch Dub", "dub@example.com", "1234", 0, false, 1700000003000L, "fxwatchw"
            )!!
            NovaLoginLogic.signIn(regW, acctW.optString("id"))
            NovaStore.initForAccount(dir, acctW.optString("id"))
            fun journalHas(stage: String, needle: String): Boolean {
                val entries = NovaJournal.entries()
                for (i in 0 until entries.length()) {
                    val e = entries.optJSONObject(i) ?: continue
                    if (e.optString("kind") == "selfheal" && e.optString("stage") == stage &&
                        e.optString("text").contains(needle)
                    ) return true
                }
                return false
            }
            // RP-105R (build 105 freeze — owner's restore,
            // 2026-11-29 21:34 EST): this section stands in
            // its pre-strip (vc194) form again. Through the
            // strip builds the RP-103S-1 re-pin cut the maps
            // to the two shipped specs; the catalogue, the
            // roster index and the skills index ship again
            // from build 105, so the five-spec maps and the
            // three-failure broken case stand again.
            val good = mapOf(
                "phone-core.txt" to "core ".repeat(200),
                "nova-contract.txt" to "contract ".repeat(200),
                "model-catalogs.json" to "{\"version\":2,\"sources\":{}}",
                "roster/index.json" to "[{\"slug\":\"a\"},{\"slug\":\"b\"}]",
                "nova-skills-index.json" to "{\"library\":\"skills\"}" // vc92 Lane G: index renamed hers
            )
            check(
                "vc92 assets: every bundled asset loading in shipped shape produces NO failure",
                NovaSelfHeal.bundledAssetFailures { name -> good[name] }.isEmpty()
            )
            val broken = good.toMutableMap()
            broken["phone-core.txt"] = ""
            broken["model-catalogs.json"] = "{not json"
            broken.remove("roster/index.json")
            val failures = NovaSelfHeal.bundledAssetFailures { name -> broken[name] }
            check(
                "vc92 assets (E-4): an empty core, an unparseable catalog and a missing roster index are each named exactly (asset + what happened + consequence)",
                failures.size == 3 &&
                    failures.any { it.contains("'phone-core.txt'") && it.contains("read back empty") && it.contains("steers every turn") } &&
                    failures.any { it.contains("'model-catalogs.json'") && it.contains("did not parse as a JSON object") } &&
                    failures.any { it.contains("'roster/index.json'") && it.contains("could not be read at all") }
            )
            check(
                "vc92 assets: a failure line never claims a repair — bundled files are named as needing a fixed build",
                failures.all { it.contains("cannot repair this myself") && it.contains("needs a fixed build") }
            )
            val repAssets = NovaSelfHeal.checkBundledAssets { name -> broken[name] }
            check(
                "vc92 assets: the pass returns its failures and journals each under stage asset-verify",
                (repAssets.optJSONArray("failures")?.length() ?: 0) == 3 &&
                    journalHas("asset-verify", "'phone-core.txt'") && journalHas("asset-verify", "'roster/index.json'")
            )
            // SO-161-3 (parent sign-off, pre-freeze, 2026-11-24):
            // RE-PIN in SO-161-1's form — item 1's silence
            // reroute moved the pending-report queue's
            // destination from the chat report door to the
            // watchdog log, so this leg asserts the failure's
            // record lands in NovaWatchdogLog (kind +
            // timestamp), nothing surfaces to chat, and the
            // queue drains. The drain is driven explicitly
            // first, so a failure still queued at this point
            // lands deterministically.
            NovaSelfHeal.deliverReports()
            check(
                "vc92 assets: the failure's record landed in the watchdog log (kind + timestamp), never in chat",
                NovaWatchdogLog.entries().any {
                    it.kind == NovaWatchdogLog.KIND_HOUSEKEEPING &&
                        it.line.contains("'phone-core.txt'") && it.ts > 0L
                } && !(0 until NovaChat.messages().length()).any {
                    NovaChat.messages().optJSONObject(it)?.optString("text")?.contains("'phone-core.txt'") == true
                }
            )
            check(
                "vc92 assets: the failure left the queue (drained to the log)",
                NovaSelfHeal.pendingReports().none { it.contains("'phone-core.txt'") }
            )
            NovaSelfHeal.notePassFailure("derived-check", RuntimeException("fixture boom"))
            check(
                "vc92 heal (P-12): a pass failure is journalled — kind selfheal, stage pass-failure, naming the check + the error",
                journalHas("pass-failure", "derived-check") && journalHas("pass-failure", "fixture boom")
            )
        }

        // ---------- wiring shape (tree root given) ----------
        if (args.size >= 2) {
            val root = File(args[1])
            val watchSrc = File(root, "project/src/com/nova/agent/NovaSelfWatch.kt")
            check("vc92 wiring: NovaSelfWatch source present", watchSrc.exists())
            val watchText = if (watchSrc.exists()) watchSrc.readText() else ""
            val uiTokens = listOf(
                "Button", "TextView", "EditText", "setOnClickListener", "LinearLayout",
                "FrameLayout", "ScrollView", "Toast", "Dialog", "CheckBox", "RadioButton",
                "android.view", "android.widget"
            )
            check(
                "vc92 wiring: the watch module carries no UI vocabulary and no Android view types (pure snapshot functions)",
                uiTokens.none { watchText.contains(it) }
            )
            check(
                "vc92 wiring: the watch module names no chat / steps-view class — reports and step repairs are seams only",
                !watchText.contains("NovaChat") && !watchText.contains("NovaStepsView") &&
                    watchText.contains("interface SnapshotSource") &&
                    watchText.contains("interface StepsSeam") &&
                    watchText.contains("interface Reporter")
            )
            val healText = File(root, "project/src/com/nova/agent/NovaSelfHeal.kt").readText()
            check(
                "vc92 wiring: the heal engine installs the watch reporter at start and queues its lines through its own machinery",
                healText.contains("NovaSelfWatch.installReporter(watchReporter)") &&
                    healText.contains("queueWatchReport") &&
                    healText.contains("\"selfwatch-healed\"") && healText.contains("\"selfwatch-defect\"")
            )
            check(
                "vc92 wiring (P-12): the pass guards journal their own failures — notePassFailure is defined once and called from at least five guard sites",
                healText.contains("fun notePassFailure(stage: String, e: Exception)") &&
                    healText.split("notePassFailure(").size - 1 >= 6
            )
            check(
                "vc92 wiring (E-4/E-S1): the asset pass is defined over a loader seam and wired beside the model-file check on the periodic thread",
                healText.contains("fun bundledAssetFailures(load: (String) -> String?)") &&
                    healText.contains("fun checkBundledAssets(ctx: Context)") &&
                    healText.contains("appCtx?.let { checkBundledAssets(it) }")
            )
            check(
                "vc92 wiring (E-S2): both watch seams exist in the module — content post-condition + layout read-back",
                watchText.contains("fun inspectContent(episodes: List<EpisodeSnap>)") &&
                    watchText.contains("fun runContentPass(episodes: List<EpisodeSnap>)") &&
                    watchText.contains("fun episodesFromJson(arr: JSONArray)") &&
                    watchText.contains("fun runLayoutReadBack(source: SnapshotSource, steps: StepsSeam?)")
            )
        }

        if (failures > 0) {
            println("VC92 SELF-WATCH FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC92 SELF-WATCH FIXTURE: ALL PASS")
    }
}
