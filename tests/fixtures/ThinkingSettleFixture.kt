package com.nova.agent

import java.io.File

/**
 * ThinkingSettleFixture — vc212 §THINK (owner order
 * 2026-12-01: the duplicate-thinking fix; defect of record
 * NovaWatchdogLog DUPLICATE_THINKING_IN_TURN — two thinking
 * tabs in one turn): host proof of the fix's three seams on
 * the live steps model:
 *  - ONE EPISODE PER OWNER UNDER CONCURRENCY: many threads
 *    carrying the SAME owner key call beginThinking at
 *    once; exactly one episode is minted (the atomic
 *    check-and-mint).
 *  - ONE TAB PER TURN AT THE RENDER SEAM: with two owners'
 *    episodes live, the face read for the followed turn
 *    (episodes(ownerKey), and episodes() under its UI
 *    owner) carries exactly that turn's one episode; the
 *    other owner's episode never renders into its view.
 *  - FOLD ON SETTLE + THE RECORD + THE DRAIN: finishTurn
 *    (owner) folds that owner's episode in the settle
 *    motion; the settled record (snapshotEpisodes) still
 *    holds it, folded (vc92's one-tab contract — the
 *    record reads after the fold); the terminal append's
 *    drain (drainSettledEpisodes) is the motion that
 *    clears the live set, sparing every other owner.
 *  - THE NET STILL COUNTS TRUE DUPLICATES: the self-watch
 *    count weighs per owner, so two owners are never a
 *    fault and two episodes of ONE owner still are.
 *
 * Usage: ThinkingSettleFixture <tempdir> <laneRoot>
 */
object ThinkingSettleFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun liveThinking(owner: String): Int =
        NovaSteps.live.filterIsInstance<NovaSteps.Thinking>().count { it.ownerKey == owner }

    @JvmStatic
    fun main(args: Array<String>) {
        // ---------- 1. two owners live; the render seam shows one per turn ----------
        NovaSteps.beginTurn("turnA")
        NovaSteps.beginTurn("turnB")
        // The episodes carry thinking text, as a real turn's do —
        // the record seam excludes text-less episodes by design
        // (vc92 fix 3), and the record leg below reads that seam.
        NovaSteps.withOwner("turnA") { NovaSteps.beginThinking(); NovaSteps.thought("turnA thinking") }
        NovaSteps.withOwner("turnB") { NovaSteps.beginThinking(); NovaSteps.thought("turnB thinking") }
        check(
            "think.two-owners-live",
            liveThinking("turnA") == 1 && liveThinking("turnB") == 1
        )
        check(
            "think.render-seam-one-per-turn",
            NovaSteps.episodes("turnA").filterIsInstance<NovaSteps.Thinking>().size == 1 &&
                NovaSteps.episodes("turnB").filterIsInstance<NovaSteps.Thinking>().size == 1
        )
        NovaSteps.uiOwnerKey = "turnA"
        check(
            "think.face-read-follows-owner",
            NovaSteps.episodes().filterIsInstance<NovaSteps.Thinking>().let {
                it.size == 1 && it[0].ownerKey == "turnA"
            }
        )
        NovaSteps.uiOwnerKey = null
        check(
            "think.face-read-no-owner-no-thinking",
            NovaSteps.episodes().filterIsInstance<NovaSteps.Thinking>().isEmpty()
        )

        // ---------- 2. the atomic mint: one episode under concurrency ----------
        val threads = (1..8).map {
            Thread {
                NovaSteps.withOwner("turnRace") { NovaSteps.beginThinking() }
            }
        }
        threads.forEach { it.start() }
        threads.forEach { it.join() }
        check("think.atomic-mint", liveThinking("turnRace") == 1)

        // ---------- 3. fold on settle, the record, and the drain ----------
        NovaSteps.finishTurn("turnA")
        check(
            "think.settle-folds-own",
            NovaSteps.turnThinking("turnA")?.open == false
        )
        val recA = NovaSteps.snapshotEpisodes("turnA")
        var recThinking = 0
        var recFolded = false
        for (i in 0 until recA.length()) {
            val e = recA.optJSONObject(i) ?: continue
            if (e.optString("kind") == "thinking") {
                recThinking++
                recFolded = !e.optBoolean("open", true)
            }
        }
        check(
            "think.record-holds-the-folded-episode",
            recThinking == 1 && recFolded
        )
        check(
            "think.settle-spares-other",
            liveThinking("turnB") == 1 &&
                NovaSteps.turnThinking("turnB")?.open == true
        )
        NovaSteps.drainSettledEpisodes("turnA")
        check(
            "think.drain-clears-own-spares-other",
            liveThinking("turnA") == 0 && liveThinking("turnB") == 1
        )
        NovaSteps.finishTurn("turnRace")
        NovaSteps.drainSettledEpisodes("turnRace")
        check("think.settle-drains-race", liveThinking("turnRace") == 0)
        NovaSteps.finishTurn("turnB")
        NovaSteps.drainSettledEpisodes("turnB")
        check(
            "think.all-settled-none-live",
            NovaSteps.live.filterIsInstance<NovaSteps.Thinking>().isEmpty()
        )

        // ---------- 4. the net still counts a true duplicate ----------
        check(
            "think.watch-count-per-owner",
            NovaSelfWatch.thinkingTabsInTurn(listOf("turnA", "turnB"), 0) == 1 &&
                NovaSelfWatch.thinkingTabsInTurn(listOf("turnA", "turnA"), 0) == 2 &&
                NovaSelfWatch.thinkingTabsInTurn(emptyList(), 1) == 1
        )

        if (failures == 0) {
            println("THINKINGSETTLE FIXTURE: ALL PASS")
        } else {
            println("THINKINGSETTLE FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
