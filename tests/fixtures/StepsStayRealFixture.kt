package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * StepsStayRealFixture — vc232 §STEPS-STAY-REAL (owner's
 * phone report on build 33, 2026-12-03 13:25 EST: "when
 * her message finishes, the steps disappear").
 *
 * The vc224 §STEPS-STAY fixture (StepsStayFixture) proved
 * the formation on a HAND-BUILT record and the source
 * shape of the wiring — it never drove the live → settle
 * handoff the phone actually runs, which is how the leg
 * passed its fixture and failed on his phone. THIS fixture
 * drives the app's own roads, end to end, host-side:
 *
 *  1. A turn is composed the way the activity does it: the
 *     live model under withOwner (beginTurn, thinking,
 *     emitted steps — read, edit with counts, a failure),
 *     plus the episodes a real turn also produces outside
 *     the turn's owner scope (a door/background step stamped
 *     "idle", an idle thinking episode), a wire step from
 *     the PC stream, and another still-running turn's step.
 *  2. The turn settles through the settle seam's own steps,
 *     in its order (turn-end sweep, owner snapshot, the
 *     face-read extras merge, the owner drain + the extras
 *     drain) and the message is built the way
 *     appendNovaWithSteps builds it (episodes + runSettledTs).
 *  3. The list model is driven across the boundary
 *     (NovaChatListModel.buildItems + diff): the live STEPS
 *     item leaves and the settled MESSAGE item arrives.
 *  4. The settled record is formed the way messageView
 *     forms it (railLines at the end of time, the pill
 *     tally), then again after a store round-trip
 *     (serialize + re-parse — the leave-and-re-enter road).
 *
 * What it pins: the settled record IS what stood live —
 * every step of the job, failures on their own lines, the
 * pill tally as it settled (including the out-of-scope
 * edit's counts), the wire step and the other turn's step
 * NOT in the record (their own roads own them), the taken
 * episodes gone from the live list (nothing paints twice),
 * and the record standing whole after reload. The
 * toggle plays no part in any of these legs: the record
 * stands regardless of "Show her work live" (the switch
 * governs the LIVE displays only).
 *
 * Boundary, stated plainly: the message envelope
 * (id/kind/text/ts) is built here by hand in
 * appendNovaWithSteps' shape — appendMessage itself needs
 * the store/active chat and is not host-drivable — and the
 * activity's private messageVersion fold is pinned by
 * StepsStayFixture's source legs, not driven here; the
 * model road below is driven with the snap the activity
 * builds. Everything else runs through the real seams.
 *
 * Usage: StepsStayRealFixture <tempdir> <laneRoot>
 */
object StepsStayRealFixture {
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

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }

        // ---------- 1. compose the turn the way the activity does ----------
        val born = System.currentTimeMillis()
        val turnId = "turn-stayreal-1"
        NovaSteps.beginTurn(turnId)
        NovaSteps.withOwner(turnId) {
            val th = NovaSteps.beginThinking()
            th.text = "I will read the config, patch the loader, then run the check."
            NovaSteps.emitTool("tool", "folder", "Read config.json", target = "/work/config.json", tell = "Reading the config.").done()
            val edit = NovaSteps.emitTool("tool", "edit", "Edit loader.kt", target = "/work/loader.kt", tell = "Patching the loader.")
            edit.adds = 4
            edit.dels = 1
            edit.done()
        }
        // An episode the turn produced OUTSIDE its owner scope
        // (a door / background leg on a thread without
        // withOwner — stamped "idle"): an edit with counts,
        // emitted BETWEEN the turn's own steps in ledger
        // order, plus an idle thinking episode with words.
        // The merge must land them between, not at the end.
        val idleEdit = NovaSteps.emitTool("tool", "edit", "Edit idle.kt", target = "/work/idle.kt", tell = "Tidying the idle file.")
        idleEdit.adds = 10
        idleEdit.dels = 3
        idleEdit.done()
        val idleThinking = NovaSteps.beginThinking()
        idleThinking.text = "Also checking the docs while I work."
        NovaSteps.withOwner(turnId) {
            val fail = NovaSteps.emitTool("tool", "terminal", "Run the check", target = "python3 check.py", tell = "Running the check.")
            fail.fail("the check failed: exit 1")
        }
        // A wire step from the PC stream, standing live.
        val wireFrame = JSONObject()
            .put("tool", "terminal").put("icon", "terminal")
            .put("title", "Run the PC check").put("detail", "pc check output")
            .put("path", "/pc/work/check.log").put("state", "done")
            .put("adds", 7).put("dels", 2).put("ts", System.currentTimeMillis())
        NovaSteps.emitRemote(wireFrame)
        // Another still-running turn's step — never this turn's.
        NovaSteps.emitOwned("turn-stayreal-2", "tool", "folder", "Read other.txt", doing = "Reading the other file.")

        // The live rail, as the activity binds it: the face
        // read. (Host-side there is no UI owner, so the face
        // read carries steps only — a thinking episode
        // renders in its own thread's surface, vc212 §THINK;
        // the ledger below is the order authority.)
        val liveSteps = NovaSteps.episodes()
        val liveArr = JSONArray()
        for (ep in liveSteps) liveArr.put(ep.toJson())
        val liveLines = NovaStepsView.railLines(liveArr)
        check("real.live-rail-stands", liveLines.isNotEmpty())
        check(
            "real.live-rail-holds-the-turn",
            liveLines.count { it.kind == "step" } >= 3
        )
        // The ledger, in the order the episodes happened —
        // the order the merged record must match.
        val ledgerArr = JSONArray()
        for (ep in NovaSteps.live) ledgerArr.put(ep.toJson())

        // ---------- 2. settle through the settle seam's own steps ----------
        val swept = NovaSteps.settleInFlightAtTurnEnd(turnId, "done")
        check("real.sweep-settles-nothing-still-running", swept == 0)
        val steps = NovaSteps.snapshotJson(turnId)
        val episodes = NovaSteps.snapshotEpisodes(turnId)
        val snapshotIds = HashSet<String>()
        for (i in 0 until episodes.length()) {
            snapshotIds.add(episodes.optJSONObject(i)?.optString("id") ?: "")
        }
        // The merge, exactly as appendNovaWithSteps does it:
        // this turn ran on the visible chat, so the face
        // read's extras join; the other running turn is excluded.
        val extras = NovaSteps.settleExtras(turnId, snapshotIds, born, setOf("turn-stayreal-2"))
        val extraIds = HashSet<String>()
        for (i in 0 until extras.length()) {
            extras.optJSONObject(i)?.optString("id")?.takeIf { it.isNotEmpty() }?.let { extraIds.add(it) }
        }
        check("real.extras-are-the-idle-episodes", extras.length() == 2)
        val merged = NovaSteps.mergeSettleRecord(episodes, extras)
        while (episodes.length() > 0) episodes.remove(0)
        for (i in 0 until merged.length()) episodes.put(merged.optJSONObject(i))
        NovaSteps.drainSettledEpisodes(turnId)
        if (extraIds.isNotEmpty()) NovaSteps.drainEpisodesByIds(extraIds)

        // The message, built the way appendNovaWithSteps builds it.
        val msg = JSONObject()
            .put("id", novaNewId()).put("kind", "nova")
            .put("text", "Done — the loader is patched and the check ran.")
            .put("ts", System.currentTimeMillis())
        if (episodes.length() == 0 && steps.length() > 0) msg.put("steps", steps)
        if (episodes.length() > 0) msg.put("episodes", episodes)
        if (steps.length() > 0 || episodes.length() > 0) {
            msg.put("runSettledTs", System.currentTimeMillis())
        }

        // ---------- the record IS what stood live ----------
        val record = msg.optJSONArray("episodes")
        check("real.record-stands", record != null && record.length() == 6)
        val recordIds = (0 until (record?.length() ?: 0)).map { record!!.optJSONObject(it).optString("id") }
        val ledgerIds = (0 until ledgerArr.length()).map { ledgerArr.optJSONObject(it).optString("id") }
        // Ledger order minus what is not this turn's: the wire
        // step (origin pc) and the other turn's step stay out.
        val expectedIds = ledgerIds.filter { id ->
            val e = ledgerArr.optJSONObject(ledgerIds.indexOf(id))
            e.optString("origin") != "pc" && e.optString("title") != "Read other.txt"
        }
        check("real.record-in-ledger-order", recordIds == expectedIds)
        val lines = NovaStepsView.railLines(record!!)
        check("real.formation-every-step-stands", lines.count { it.kind == "step" } == 4)
        check(
            // vc233 RE-FREEZE §NARRATION-BLOCK-ONLY-STAYS
            // SUPERSEDES the two-prose-lines pin that stood
            // here: the record's two thinking episodes (the
            // turn's own + the idle extra the merge landed)
            // now form the ONE narration block, carrying
            // both episodes' words in ledger order — the
            // block stands, whole, exactly as the steps do.
            "real.formation-prose-lines-stand",
            lines.count { it.kind == "prose" } == 1 &&
                lines.first { it.kind == "prose" }.text ==
                "I will read the config, patch the loader, then run the check.\n\nAlso checking the docs while I work."
        )
        check(
            "real.failure-own-line",
            lines.any { it.state == "fail" && it.text.contains("failed") }
        )
        check(
            "real.no-line-left-running",
            lines.none { it.state == "running" }
        )
        val visibleAtEnd = NovaStepsView.railVisibleLines(record, Long.MAX_VALUE)
        check("real.visible-at-end-of-time", visibleAtEnd.size == lines.size)
        // The pill as it settled: loader.kt + idle.kt — the
        // out-of-scope edit's counts ride the tally; the wire
        // step's +7 −2 does NOT.
        val summary = NovaStepsView.filesSummaryFor(record)
        check("real.pill-as-settled", summary == Triple(2, 14, 4))
        check(
            "real.pill-text",
            NovaStepsView.filesBarText(summary.first, summary.second, summary.third) == "2 files changed +14 −4"
        )

        // ---------- the live list after settle: only the wire + other turn ----------
        val remaining = NovaSteps.episodes()
        check(
            "real.live-keeps-only-wire-and-other-turn",
            remaining.size == 2 &&
                remaining.any { it is NovaSteps.Step && it.origin == "pc" } &&
                remaining.any { it is NovaSteps.Step && it.ownerKey == "turn-stayreal-2" }
        )
        check(
            "real.taken-episodes-left-live",
            NovaSteps.live.none { ep ->
                val id = when (ep) {
                    is NovaSteps.Step -> ep.id
                    is NovaSteps.Thinking -> ep.id
                }
                id in recordIds
            }
        )

        // ---------- 3. the list model across the boundary ----------
        val liveInput = NovaChatListModel.Input(
            chatId = "chat-1",
            messages = listOf(NovaChatListModel.MsgSnap("u1", 1L)),
            askIds = emptyList(), mannerIds = emptyList(), sizeCardKey = null,
            turnLive = true, thinkingVersion = 0L, streamVersion = 0L,
            diffsVersion = 0L, stepsVersion = 7L
        )
        val liveItems = NovaChatListModel.buildItems(liveInput)
        check("real.model-live-has-steps-item", liveItems.any { it.kind == NovaChatListModel.Kind.STEPS })
        val settledInput = liveInput.copy(
            messages = listOf(
                NovaChatListModel.MsgSnap("u1", 1L),
                NovaChatListModel.MsgSnap(msg.optString("id"), 9L)
            ),
            turnLive = false, stepsVersion = 0L
        )
        val settledItems = NovaChatListModel.buildItems(settledInput)
        check("real.model-settled-has-no-steps-item", settledItems.none { it.kind == NovaChatListModel.Kind.STEPS })
        check(
            "real.model-settled-has-the-message",
            settledItems.any {
                it.kind == NovaChatListModel.Kind.MESSAGE &&
                    it.id == NovaChatListModel.stableIdFor(NovaChatListModel.Kind.MESSAGE, msg.optString("id"))
            }
        )
        val ops = NovaChatListModel.diff("chat-1", liveItems, "chat-1", settledItems)
        check(
            "real.model-diff-removes-steps-inserts-message",
            ops.any { it is NovaChatListModel.Op.Remove } &&
                ops.any { it is NovaChatListModel.Op.Insert }
        )

        // ---------- 4. the record after a store round-trip (leave + re-enter) ----------
        val reloaded = JSONObject(msg.toString())
        val reRecord = reloaded.optJSONArray("episodes")
        check("real.reload-record-stands", reRecord != null && reRecord.length() == 6)
        val reLines = NovaStepsView.railLines(reRecord!!)
        check("real.reload-formation-whole", reLines.size == lines.size)
        check(
            "real.reload-pill-whole",
            NovaStepsView.filesSummaryFor(reRecord) == Triple(2, 14, 4)
        )
        check(
            "real.reload-still-tappable",
            src("NovaStepsView.kt").contains("row.setOnClickListener { showCodexSheet(act, line) }")
        )

        // ---------- the toggle plays no part: the record stands regardless ----------
        val mainSrc = src("NovaMainActivity.kt")
        val railHead = mainSrc.indexOf("THE SETTLED RAIL")
        check("real.settled-rail-present", railHead >= 0)
        if (railHead >= 0) {
            val railSeg = mainSrc.substring(railHead, minOf(mainSrc.length, railHead + 2600))
            check("real.settled-rail-no-switch-gate", !railSeg.contains("savedLive"))
        }

        println("StepsStayRealFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
