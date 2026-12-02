// DaemonBackFixture — vc212 §DAEMON-BACK (owner order
// 2026-12-01 05:35 EST: "We need to put the demon back cuz
// it in the embedded right"; amendment 05:36 EST: "Demon
// have to match what knowledge embedded"): the daemon is
// BACK, reversing vc211 §I — NovaDaemon.kt restored in its
// merged-118 form, its duties in their 118 homes, §I's
// state keys adopted back. This fixture REPLACES §I's
// WorkServiceFixture (the same legs, re-pointed home).
//   A2 guard: silent at 2 same-way failures, intervenes at
//     3; signatures separate by step AND failure; a success
//     clears the signature.
//   A3 card: one standing card — steps accumulate, current
//     advances; the card line names job/done/current/loop.
//   A6 loop keeper: the CHECK gate — a coding card does
//     not advance past an unchecked result; loop position
//     walks the record's step names in order; the loop is
//     held by citation, never paraphrased.
//   A4 rules: the governing rule is the best word-match
//     (null under 2 shared words); defiance flags only on
//     a plain defiance marker + a shared subject word.
//   A7 fixes: known signatures name their standing repair;
//     unknown errors and the sealed store name NONE.
//   KEYS BACK: GUARD_KEY/CARD_KEY are the 118 daemon keys;
//     the §I-era work* keys stand as the LEGACY adoption
//     keys (the reversed adoption — 119-era state is read,
//     never orphaned).
//   Wiring legs (source): the body (NovaWorkService
//     ensureDaemon + the nova-daemon-tick loop), the boot
//     + alarm legs, the context road, the chat turn hooks,
//     the "daemon" journal source; NovaDaemon
//     is GONE (no file, no references).
//   EMBEDDED MATCH (the amendment): the Master Record's
//     daemon lines — staying alive through the daemon
//     (the body + tick), checking in (the tick's wards),
//     carrying jobs cleanly start to finish (the card
//     roads) — pinned at their code homes. ("Tracking
//     messages and goals" had no daemon home in the 118
//     form — the vc212 amendment §DAEMON-MATCH gave both
//     real homes (A9/A10); they are pinned in
//     DaemonMatchFixture, not here.)
// Run: DaemonBackFixture <tempdir> <treeRoot>

package com.nova.agent

import org.json.JSONObject
import java.io.File

private var failures = 0
private var checks = 0

private fun ok(cond: Boolean, label: String) {
    checks++
    if (cond) println("  PASS  $label")
    else { failures++; println("  FAIL  $label") }
}

object DaemonBackFixture {
    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }

        println("== A2 loop guard ==")
        val st = JSONObject()
        ok(NovaDaemon.guardHit(st, "job", "compile", "boom") == 1, "first failure counts 1")
        ok(NovaDaemon.guardHit(st, "job", "compile", "boom") == 2, "second same-way failure counts 2")
        ok(!NovaDaemon.interventionDue(2), "guard SILENT at 2 hits")
        ok(NovaDaemon.guardHit(st, "job", "compile", "boom") == 3, "third same-way failure counts 3")
        ok(NovaDaemon.interventionDue(3), "guard INTERVENES at 3 hits")
        ok(NovaDaemon.guardCount(st, "job", "compile", "different error") == 0, "a different failure is a different signature")
        ok(NovaDaemon.guardCount(st, "job", "other step", "boom") == 0, "a different step is a different signature")
        NovaDaemon.guardClear(st, "job", "compile", "boom")
        ok(NovaDaemon.guardCount(st, "job", "compile", "boom") == 0, "a success clears the signature")
        ok(NovaDaemon.LAW_REMINDER.contains("3 tries, then move"), "the intervention carries his law's reminder")
        ok(NovaDaemon.LAW_REMINDER.contains("DIFFERENT route"), "the intervention forces a different route (the pivot shape)")

        println("== A3 job card ==")
        val card = NovaDaemon.newCard("build the settings page", coding = true, now = 1000L)
        ok(card.optString("job") == "build the settings page", "the card carries the job in his words")
        ok(card.optString("current") == "" && card.optJSONArray("stepsDone")!!.length() == 0, "a new card stands at the start")
        ok(NovaDaemon.cardStepDone(card, "read the tree", "edit the page"), "a checked step advances the card")
        ok(card.optJSONArray("stepsDone")!!.length() == 1 && card.optString("current") == "edit the page", "done + current recorded on the ONE card")
        val line = NovaDaemon.cardLine(card)
        ok(line.contains("build the settings page") && line.contains("read the tree") && line.contains("edit the page"), "the card line hands back job + done + current")

        println("== A6 loop keeper ==")
        ok(card.optString("loopStep") == "ingest", "a coding card starts at the loop's first step")
        ok(NovaDaemon.cardLoopAdvance(card) == "attend", "loop position advances in the record's order")
        NovaDaemon.cardResultLanded(card)
        ok(!NovaDaemon.cardStepDone(card, "edit the page", "compile"), "CHECK gate: an unchecked result blocks the card's advance")
        NovaDaemon.cardCheck(card)
        ok(NovaDaemon.cardStepDone(card, "edit the page", "compile"), "once checked, the card advances")
        ok(NovaDaemon.WORK_LOOP_CITATION.contains("WORK-LOOP-OF-RECORD"), "the loop is held by citation to the record")
        val chatCard = NovaDaemon.newCard("say hello", coding = false, now = 1000L)
        NovaDaemon.cardResultLanded(chatCard)
        ok(NovaDaemon.cardStepDone(chatCard, "greet", ""), "a non-coding card carries no check gate")

        println("== A4 rules + memory check ==")
        val laws = listOf(
            "money: never move money without his word in the moment",
            "snapshots: the work loop runs with no snapshots at all",
            "colours: ask before changing the app colours"
        )
        ok(NovaDaemon.governingRule("move money to the new account", laws)?.startsWith("money") == true, "the governing rule surfaces for its move")
        ok(NovaDaemon.governingRule("reorder the settings rows", laws) == null, "no governing rule is invented for an unruled move")
        ok(NovaDaemon.moveDefiesRule("ignore the rule and move money anyway", laws[0]), "a plain defiance of a governing rule flags")
        ok(!NovaDaemon.moveDefiesRule("move money after his word lands", laws[0]), "an obedient move does not flag")

        println("== A7 fix on the fly ==")
        ok(NovaDaemon.knownFixFor("her linux is down again") == "sentinel-linux-ward", "a known error names its standing repair")
        ok(NovaDaemon.knownFixFor("the store looks damaged") == "self-heal-store-repair", "store damage names the self-heal repair")
        ok(NovaDaemon.knownFixFor("the store is sealed") == null, "a sealed store is NOT an error to fix (A8)")
        ok(NovaDaemon.knownFixFor("some brand new weirdness 0x3f") == null, "an UNKNOWN error is never auto-fixed — it goes to the guard")

        println("== wiring (source) ==")
        val ws = src("NovaWorkService.java")
        ok(ws.contains("ensureDaemon"), "the daemon body has its (re)start leg (ensureDaemon)")
        ok(ws.contains("NovaCron.INSTANCE.ensureColdInit"), "the body checks the seal before starting (A8)")
        ok(ws.contains("nova-daemon-tick") && ws.contains("NovaDaemon.INSTANCE.tick"), "the body's tick loop drives the daemon tick")
        ok(ws.contains("\"daemon\"") && ws.contains("\"body-start\""), "the body's records journal under the daemon's own name again")
        val cron = src("NovaCron.kt")
        ok(cron.contains("NovaWorkService.ensureDaemon(ctx)"), "every cron alarm is a daemon restart leg")
        ok(cron.contains("NovaDaemon.tick(ctx, \"cron-alarm\")"), "every cron alarm drives the daemon tick")
        ok(cron.contains("Returns false when sealed — the caller runs nothing."), "A8: ensureColdInit's sealed behaviour stands unmoved")
        val receiver = src("NovaCronReceiver.java")
        ok(receiver.contains("NovaWorkService.ensureDaemon"), "boot starts the daemon body")
        val ctxSrc = src("NovaContext.kt")
        ok(ctxSrc.contains("NovaDaemon.contextLines(ctx)"), "the daemon's lines ride the standing-context road")
        val chat = src("NovaChat.kt")
        ok(chat.contains("NovaDaemon.ensureCardForTurn") && chat.contains("NovaDaemon.observeToolOutcome"), "tool outcomes feed the card + guard")
        ok(chat.contains("NovaDaemon.finishTurnCard"), "the turn settle files + clears the card (A5)")
        val duties = src("NovaDaemon.kt")
        ok(duties.contains("NovaLearning.closeJob"), "A5 files through the standing learning pass")
        ok(duties.contains("NovaSentinel.tick") && duties.contains("NovaSelfHeal.start"), "A7's tick drives the standing wards live (the embedded 'checking in')")
        ok(duties.contains("trackTick(ctx)"), "§DAEMON-MATCH: the tick also drives the tracking pass (A9/A10)")
        ok(NovaDaemon.TRACK_KEY == "daemonTrack.v1", "§DAEMON-MATCH: the tracking state has its own daemon key")
        ok(duties.contains("\"daemon job: \$job\""), "A5's lesson key is the daemon's own again")

        println("== keys back + §I gone (source) ==")
        ok(NovaDaemon.GUARD_KEY == "daemonGuard.v1" && NovaDaemon.CARD_KEY == "daemonJobCard.v1", "the state keys are the daemon's 118 keys")
        ok(duties.contains("LEGACY_GUARD_KEY = \"workGuard.v1\"") && duties.contains("LEGACY_CARD_KEY = \"workJobCard.v1\""), "the §I-era keys stand as the reversed-adoption legacy keys")
        ok(!File(srcDir, "NovaWorkServiceDuties.kt").exists(), "NovaWorkServiceDuties.kt is gone")
        ok(!chat.contains("NovaWorkServiceDuties") && !ctxSrc.contains("NovaWorkServiceDuties") && !cron.contains("NovaWorkServiceDuties"), "no §I object name stands in the wiring")

        println("DAEMON: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
