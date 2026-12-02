package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * THE UNIVERSAL LEARNING LAW (owner, voice call
 * 2026-11-23 07:55 EST; six refinements adopted 07:58):
 * the fixture for NovaLearning — phase 1 of the vaultfull
 * lane, build 58's fifth scope.
 *
 * U1  The lesson check fires mechanically on a repeat job
 *     (refinement 1): after a first job files a fail
 *     lesson, checkpoint() for the same job home returns
 *     it in the steering set, and useLines speaks it
 *     (refinement 6's shape).
 * U2  Take-away discipline (refinement 2): a lesson with
 *     no take-away is refused; a bad lesson with no cause
 *     is refused.
 * U3  Corrections outrank and survive (refinement 3): a
 *     correction-grade lesson sorts first in the check,
 *     and no cull in this fixture deletes any lesson node.
 * U4  Supersede (refinement 4): a superseded lesson stops
 *     steering but stays readable; an outcome never
 *     supersedes a correction.
 * U5  Cause tags (refinement 5): an environment fail is
 *     kept but lands in the non-steering bucket.
 * U6  The cull on a clean 8-step job: outcome node only,
 *     the final step's store snapshot kept, the other 7
 *     deleted; the journal carries the aggregate.
 * U7  The cull on a job with a failed step: the fail's
 *     node + its snapshot are kept; a diagnosis-family
 *     snapshot handed to the pass is NEVER culled.
 * U8  A later success on the road supersedes the earlier
 *     fail lesson (refinement 4's trigger), while the
 *     in-job fail of a job that itself succeeded is not
 *     superseded by its own close.
 *
 * main(args): args[0] = temp dir. Exits 1 on any failure.
 */
object LearningLawFixture {

    private var passes = 0
    private var failures = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        if (cond) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name ${if (detail.isNotEmpty()) "— $detail" else ""}")
        }
    }

    private fun freshStore(tmp: File, name: String): File {
        val storeDir = File(tmp, name); storeDir.mkdirs()
        // A settled, parseable store body so NovaSnapshots.take can work.
        File(storeDir, NovaStore.STORE_FILE).writeText("{\"version\":1,\"fixture\":\"$name\"}", Charsets.UTF_8)
        val root = JSONObject()
            .put("memories", JSONArray()).put("goals", JSONArray())
            .put("people", JSONArray()).put("chats", JSONArray())
            .put("mdDocs", JSONArray())
        NovaMemoryVault.migrate(storeDir, root)
        return storeDir
    }

    private fun takeSteps(storeDir: File, runId: String, points: List<String>): List<String?> =
        points.map { p -> NovaSnapshots.take(storeDir, "auto-$runId-$p", "fixture step $p") }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0]); tmp.mkdirs()
        val now = 1763832000000L
        val job = "build the weather app"

        // ---- U2: the filing door's refusals ----
        val s0 = freshStore(tmp, "s0")
        check(
            "U2 no-takeaway lesson refused",
            NovaLearning.recordLesson(s0, job, NovaLearning.Verdict.BAD, "tried x", "it failed", "", NovaLearning.Cause.HERS, NovaLearning.Grade.OUTCOME, "", now) == null
        )
        check(
            "U2 causeless bad lesson refused",
            NovaLearning.recordLesson(s0, job, NovaLearning.Verdict.BAD, "tried x", "it failed", "next time, do y", null, NovaLearning.Grade.OUTCOME, "", now) == null
        )

        // ---- U6: clean 8-step job culls to the named residue ----
        val s1 = freshStore(tmp, "s1")
        val snaps = takeSteps(s1, "run-clean", (1..8).map { "step-$it" })
        check("U6 all 8 step snapshots taken", snaps.all { it != null }, "$snaps")
        val steps = (1..8).map { i ->
            NovaLearning.StepFact("step-$i", NovaLearning.Verdict.GOOD, null, "", snaps[i - 1])
        }
        val close1 = NovaLearning.closeJob(
            s1, job, true, "build run run-clean", "the run settled done",
            "next time, this road landed — the record is the map", steps, now
        )
        val remaining = NovaSnapshots.list(s1).map { it.id }
        check("U6 outcome node filed", close1.outcomeNodeId != null && close1.lessonIds.size == 1,
            "lessons=${close1.lessonIds}")
        check("U6 final snapshot kept", remaining == listOf(snaps[7]), "remaining=$remaining")
        check("U6 seven deleted", close1.snapshotsDeleted == 7 && close1.snapshotsKept == 1,
            "kept=${close1.snapshotsKept} deleted=${close1.snapshotsDeleted}")

        // ---- U1 + U7: a job with a failed step; the repeat check ----
        val s2 = freshStore(tmp, "s2")
        val snaps2 = takeSteps(s2, "run-fail", (1..8).map { "step-$it" })
        val diagSnap = NovaSnapshots.take(s2, "diagnosis-baseline", "diagnosis 1: baseline")
        val steps2 = (1..8).map { i ->
            if (i == 5) {
                NovaLearning.StepFact("step-5", NovaLearning.Verdict.BAD, NovaLearning.Cause.ROAD, "next time, pin the dependency version before compiling", snaps2[i - 1])
            } else {
                NovaLearning.StepFact("step-$i", NovaLearning.Verdict.GOOD, null, "", snaps2[i - 1])
            }
        } + NovaLearning.StepFact("diagnosis", null, null, "", diagSnap)
        val close2 = NovaLearning.closeJob(
            s2, job, false, "build run run-fail", "the run settled failed",
            "next time, read the fail lessons before retrying", steps2, now + 1000,
            outcomeCause = NovaLearning.Cause.ROAD
        )
        val remaining2 = NovaSnapshots.list(s2).map { it.id }.toSet()
        check("U7 fail snapshot kept", snaps2[4] in remaining2, "remaining=$remaining2")
        check("U7 final snapshot kept", snaps2[7] in remaining2)
        check("U7 diagnosis snapshot never culled", diagSnap != null && diagSnap in remaining2)
        check("U7 the rest deleted", remaining2.size == 3, "remaining=$remaining2")
        val check2 = NovaLearning.checkpoint(s2, job)
        check("U1 repeat check finds the fail lesson", check2.steering.any { it.takeAway.contains("pin the dependency version") },
            "steering=${check2.steering.map { it.takeAway }}")
        check("U1 use-line speaks it", NovaLearning.useLines(check2).any { it.startsWith("Used the lesson from") && it.contains("pin the dependency version") },
            "${NovaLearning.useLines(check2)}")
        val lessonCountAfterFail = NovaLearning.allLessons(s2).size

        // ---- U5: environment fail kept, non-steering ----
        NovaLearning.recordLesson(
            s2, job, NovaLearning.Verdict.BAD, "called the network", "the network was down",
            "next time, do not retry a dead network blind", NovaLearning.Cause.ENVIRONMENT,
            NovaLearning.Grade.OUTCOME, "", now + 2000
        )
        val check3 = NovaLearning.checkpoint(s2, job)
        check("U5 environment fail non-steering", check3.nonSteering.any { it.cause == NovaLearning.Cause.ENVIRONMENT } &&
            check3.steering.none { it.cause == NovaLearning.Cause.ENVIRONMENT },
            "nonSteering=${check3.nonSteering.size} steering=${check3.steering.size}")

        // ---- U3: the correction outranks + survives ----
        val correctionId = NovaLearning.recordLesson(
            s2, job, NovaLearning.Verdict.BAD, "answered from the summary", "he corrected: read the record first",
            "next time, read the record before answering", NovaLearning.Cause.HERS,
            NovaLearning.Grade.CORRECTION, "his correction in chat", now + 3000
        )
        val check4 = NovaLearning.checkpoint(s2, job)
        check("U3 correction sorts first", check4.steering.firstOrNull()?.grade == NovaLearning.Grade.CORRECTION,
            "first=${check4.steering.firstOrNull()?.grade}")
        check(
            "U4 outcome cannot supersede a correction",
            correctionId != null && !NovaLearning.supersede(s2, correctionId, "a later success", NovaLearning.Grade.OUTCOME, now + 4000)
        )
        // Another cull runs; lesson nodes are never deleted by it.
        NovaLearning.closeJob(s2, job, false, "another run", "failed again", "next time, read the lessons", emptyList(), now + 5000)
        check("U3 correction survives culls", NovaLearning.allLessons(s2).any { it.id == correctionId },
            "lessons=${NovaLearning.allLessons(s2).size} (was $lessonCountAfterFail + env + correction + outcome)")

        // ---- U8 + U4: a later success supersedes the road's fail; the note stays readable ----
        val failLesson = check2.steering.first { it.takeAway.contains("pin the dependency version") }
        val closeOk = NovaLearning.closeJob(
            s2, job, true, "build run run-fixed", "the run settled done",
            "next time, this road landed", emptyList(), now + 6000
        )
        check("U8 success supersedes the earlier fail", closeOk.superseded >= 1, "superseded=${closeOk.superseded}")
        val after = NovaLearning.lessonsFor(s2, job)
        check("U4 superseded stops steering", after.steering.none { it.id == failLesson.id } && after.supersededCount >= 1,
            "steering=${after.steering.map { it.id }} superseded=${after.supersededCount}")
        val stillThere = NovaVaultNotes.findById(s2, "lessons", failLesson.id)
        check("U4 superseded stays readable", stillThere != null && stillThere.body.contains("superseded by"),
            stillThere?.body?.lines()?.firstOrNull { it.startsWith("Status:") } ?: "missing")
        check("U3 correction still steering after success", NovaLearning.lessonsFor(s2, job).steering.firstOrNull()?.grade == NovaLearning.Grade.CORRECTION)

        println("LearningLawFixture: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
