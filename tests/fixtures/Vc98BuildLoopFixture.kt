package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Vc98BuildLoopFixture — host proof for vc98 Lane W6 (owner
 * steer 2026-11-19 13:28 EST): NovaAutoRun's build record
 * (NovaBuildLoop) adopts the owner's app-building loop.
 * A staged run against the NovaBuildLoop / NovaDiagnose
 * seams in a temp dir (the W6 host-smoke shape, as a real
 * fixture — it does NOT drive NovaAutoRun itself, whose
 * wiring W6 proved against BatchFixture / Vc97 fixtures):
 *
 *  - GOAL + ENVIRONMENT FIRST (loop steps 1+2): start()
 *    lands the record with the goal and the measured Env
 *    before any step stands. (The vc97 run-start snapshot
 *    stood here until 2026-11-26 — RE-PINNED below.)
 *  - PLAN PINNED (step 1): the batch's actions are pinned
 *    as the record's acceptance checks before the steps run.
 *  - SLICES (steps 3+4): a PASS step is marked knownGood,
 *    with no diagnosis; a FAIL-BLOCKED step records its
 *    REAL error text
 *    verbatim in the record AND in the journals (the
 *    NovaJournal build-loop line and NovaLog's error
 *    journal, read back through NovaErrorJournal), is NOT
 *    known-good, and opens a NovaDiagnose session whose
 *    file exists under archive/diagnoses/ and whose id the
 *    step cites.
 *  - SETTLE (steps 6+7): finish() re-reads the checks it
 *    can from the action records, names the ones it cannot
 *    in notRechecked with reasons, and the final report
 *    states what ran and what didn't, with gaps named
 *    (the diagnosis cited, the not-re-checked check named).
 *  - The record round-trips through load().
 *
 * Usage: Vc98BuildLoopFixture <tempdir> <treeRoot>
 */
object Vc98BuildLoopFixture {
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

    private fun journalHas(kind: String, stage: String, needle: String): Boolean {
        val entries = NovaJournal.entries()
        for (i in 0 until entries.length()) {
            val e = entries.optJSONObject(i) ?: continue
            if (e.optString("kind") == kind && e.optString("stage") == stage &&
                e.optString("text").contains(needle)
            ) return true
        }
        return false
    }

    private fun storeBody(userName: String): String =
        JSONObject()
            .put("settings", JSONObject().put("userName", userName).put("novaName", "Nova"))
            .put("memories", JSONArray()).put("transcript", JSONArray())
            .put("goals", JSONArray()).put("ideas", JSONArray()).put("journal", JSONArray())
            .toString()

    private fun recordJson(storeDir: File, runId: String): JSONObject =
        JSONObject(NovaBuildLoop.recordFile(storeDir, runId)!!.readText(Charsets.UTF_8))

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()

        // A loaded "home" store (the journal's home, and
        // NovaLog's error-journal home via NovaLog.init).
        NovaStore.initForAccount(dir, "fx98buildhome")
        val homeDir = NovaStore.currentFile()!!.parentFile!!
        NovaStore.settings().put("userName", "Build Home")
        NovaStore.saveNow()
        check("setup: the home store is loaded and its file stands", NovaStore.currentFile()!!.isFile)

        // The foreign storeDir under test.
        val bDir = File(dir, "build-store").apply { mkdirs() }
        File(bDir, NovaStore.STORE_FILE).writeText(storeBody("Build Worker"), Charsets.UTF_8)

        val env = NovaBuildLoop.Env(
            appVersion = "15.5.11 (code 98)",
            osVersion = "Android 17 (API 37)",
            sdkInt = 37,
            deviceLabel = "Fixture Phone",
            abi = "arm64-v8a",
            abis = listOf("arm64-v8a", "armeabi-v7a")
        )
        val runId = "run-fx98-build-1"

        // ---------- steps 1+2: goal + environment before the first step ----------
        val rec = NovaBuildLoop.start(bDir, runId, "batch", "Build the fixture thing", env, emptyList())
        check("vc98 buildloop: start() lands a record", rec != null)
        val atStart = recordJson(bDir, runId)
        check(
            "vc98 buildloop: goal + environment are recorded BEFORE the first step (goal text, appVersion, osVersion, sdkInt, deviceLabel, abi all in the on-disk record; no steps yet)",
            atStart.optString("goal") == "Build the fixture thing" &&
                atStart.optJSONObject("environment")?.optString("appVersion") == "15.5.11 (code 98)" &&
                atStart.optJSONObject("environment")?.optString("osVersion") == "Android 17 (API 37)" &&
                atStart.optJSONObject("environment")?.optInt("sdkInt") == 37 &&
                atStart.optJSONObject("environment")?.optString("deviceLabel") == "Fixture Phone" &&
                atStart.optJSONObject("environment")?.optString("abi") == "arm64-v8a" &&
                (atStart.optJSONArray("steps")?.length() ?: -1) == 0 &&
                !atStart.has("finalReport")
        )
        // RE-PINNED 2026-11-26 (owner's word "No snapshot",
        // Ep35 charter extension): the wiring's next move was
        // the vc97 run-start snapshot, its id noted into the
        // record via noteStartSnapshot. The owner removed
        // snapshots from the loop outright, so a run now
        // starts with NO snapshot: the record carries no
        // startSnapshotId at all, and no snapshot stands in
        // the store for the run. (The bare assertion below
        // stands where the old noteStartSnapshot call stood:
        // it is the non-null assertion the legs below rely
        // on, as the original's was.)
        rec!!
        check(
            "vc98 buildloop: NO run-start snapshot (owner's 2026-11-26 removal) — the record carries no startSnapshotId and the store holds no snapshot",
            !recordJson(bDir, runId).has("startSnapshotId") &&
                NovaSnapshots.list(bDir).isEmpty()
        )

        // ---------- step 1: the batch's actions pinned as acceptance checks ----------
        rec.recordPlan(
            listOf(
                NovaBuildLoop.Check("tap", "Open"),
                NovaBuildLoop.Check("readScreen", "Results")
            )
        )
        val checksArr = recordJson(bDir, runId).optJSONArray("acceptanceChecks")
        check(
            "vc98 buildloop: the batch's actions are pinned as acceptance checks (tool/label/expected PASS/plain-words text, in plan order)",
            checksArr != null && checksArr.length() == 2 &&
                checksArr.optJSONObject(0)?.optString("tool") == "tap" &&
                checksArr.optJSONObject(0)?.optString("label") == "Open" &&
                checksArr.optJSONObject(0)?.optString("expected") == "PASS" &&
                checksArr.optJSONObject(0)?.optString("text") == "tap 'Open' completes with outcome PASS" &&
                checksArr.optJSONObject(1)?.optString("text") == "readScreen 'Results' completes with outcome PASS" &&
                rec.checks.size == 2
        )

        // ---------- step 3: a PASS slice — known-good, NO snapshot (re-pinned 2026-11-26) ----------
        val passStep = rec.recordStep("tap", "Open", "PASS", "opened the panel")
        check(
            "vc98 buildloop: a PASS step is marked knownGood and takes NO snapshot (owner's 2026-11-26 removal: null id + the standing note), with no diagnosis started",
            passStep.snapshotId == null && passStep.knownGood &&
                passStep.diagnosisId == null &&
                passStep.snapshotNote.contains("removed from the loop") &&
                NovaSnapshots.list(bDir).isEmpty()
        )

        // ---------- steps 4+5: a FAIL-BLOCKED slice — real error text + diagnosis drop-in ----------
        val errText = "FAIL-BLOCKED: element 'Submit' not found on screen (fixture real error 7f3)"
        val failStep = rec.recordStep("tap", "Submit", "FAIL-BLOCKED", errText)
        val stepsArr = recordJson(bDir, runId).optJSONArray("steps")
        check(
            "vc98 buildloop: the FAIL-BLOCKED step records its REAL error text verbatim in the on-disk record",
            stepsArr != null && stepsArr.length() == 2 &&
                stepsArr.optJSONObject(1)?.optString("detail") == errText &&
                stepsArr.optJSONObject(1)?.optString("outcome") == "FAIL-BLOCKED"
        )
        check(
            "vc98 buildloop: the failure step is NOT a known-good point and takes NO snapshot either (owner's 2026-11-26 removal)",
            !failStep.knownGood && failStep.snapshotId == null &&
                failStep.snapshotNote.contains("removed from the loop")
        )
        check(
            "vc98 buildloop: the real error text lands in the build-loop journal line verbatim",
            journalHas("build-loop", "step", errText)
        )
        check(
            "vc98 buildloop: the real error text lands in the error journal (NovaLog, read back via NovaErrorJournal at the home partition)",
            NovaErrorJournal.summary(homeDir).any {
                it.where == "NovaBuildLoop" && (it.sample.contains(errText) || it.newest.contains(errText))
            }
        )
        val diagId = failStep.diagnosisId
        check(
            "vc98 buildloop: the failure opens a NovaDiagnose session, cited on the step, whose file exists under archive/diagnoses/",
            diagId != null && diagId.isNotEmpty() &&
                NovaDiagnose.sessionFile(bDir, diagId!!)?.isFile == true &&
                NovaDiagnose.sessionFile(bDir, diagId)!!.path.replace('\\', '/')
                    .contains("/archive/diagnoses/")
        )
        val diagSession = diagId?.let { NovaDiagnose.load(bDir, it) }
        check(
            "vc98 buildloop: the diagnosis session's symptom IS the failing step + its real error text",
            diagSession != null && diagSession.symptom.errorText == errText &&
                diagSession.symptom.failingStep.contains(runId) &&
                diagSession.symptom.failingStep.contains("Submit")
        )

        // ---------- steps 6+7: settle — re-read what can be re-read, name the rest ----------
        val report = rec.finish(
            "DONE", "fixture settle",
            listOf(
                NovaBuildLoop.ActionOutcome("tap", "Open", "PASS"),
                NovaBuildLoop.ActionOutcome("tap", "Submit", "FAIL-BLOCKED")
            )
        )
        val atEnd = recordJson(bDir, runId)
        val recheck = atEnd.optJSONObject("recheck")
        val checkedArr = recheck?.optJSONArray("checked")
        val notArr = recheck?.optJSONArray("notRechecked")
        check(
            "vc98 buildloop: finish() re-reads the check it can (tap 'Open', outcome PASS from its action record)",
            checkedArr != null && checkedArr.length() == 1 &&
                checkedArr.optJSONObject(0)?.optString("tool") == "tap" &&
                checkedArr.optJSONObject(0)?.optString("label") == "Open" &&
                checkedArr.optJSONObject(0)?.optString("outcome") == "PASS" &&
                recheck.optString("note").contains("actions were not re-executed")
        )
        check(
            "vc98 buildloop: finish() names the check it cannot re-read in notRechecked, with its reason",
            notArr != null && notArr.length() == 1 &&
                notArr.optString(0).contains("readScreen 'Results' completes with outcome PASS") &&
                notArr.optString(0).contains("no action record for this check stands at run end") &&
                notArr.optString(0).contains("could not be re-checked")
        )
        check(
            "vc98 buildloop: the final report states what ran and what didn't, with gaps named (steps ran/passed/failed, checks re-read 1 of 2, the not-re-checked check, the diagnosis cited)",
            report.contains("goal 'Build the fixture thing'") &&
                report.contains("2 step(s) ran: 1 passed, 1 failed") &&
                report.contains("Acceptance checks re-read at run end: 1 of 2") &&
                report.contains("Not re-checked:") &&
                report.contains("readScreen 'Results'") &&
                report.contains("Gaps:") && diagId != null && report.contains(diagId) &&
                report.contains("Build record: archive/builds/$runId.json") &&
                atEnd.optString("finalReport") == report &&
                atEnd.optString("settledState") == "DONE"
        )
        check(
            "vc98 buildloop: the closing statement is journalled (kind build-loop, stage run-finish)",
            journalHas("build-loop", "run-finish", "Build the fixture thing")
        )

        // ---------- load round-trip ----------
        val loaded = NovaBuildLoop.load(bDir, runId)
        check(
            "vc98 buildloop: load() round-trips the finished record (2 steps, 2 checks, final report stands)",
            loaded != null && loaded.steps.size == 2 && loaded.checks.size == 2 &&
                loaded.finalReport == report && loaded.steps[1].diagnosisId == diagId
        )

        println("VC98-BUILDLOOP: $checks checks, $failures failures")
        if (failures > 0) {
            println("VC98-BUILDLOOP: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC98-BUILDLOOP: ALL PASS")
    }
}
