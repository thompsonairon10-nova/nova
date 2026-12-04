package com.nova.agent

import java.io.File
import kotlin.system.exitProcess
import org.json.JSONObject

/**
 * vc225 (build 34) — LEG 4 PERSISTENT JOBS fixture.
 *
 * Proves the durable jobs (NovaJobs on NovaStore):
 *  - create is idempotent by key (same key, same job,
 *    never a duplicate side effect);
 *  - the state table refuses illegal moves and terminal
 *    states never move;
 *  - the event sequence is monotonic and resumable
 *    (eventsAfter);
 *  - reconcile after a restart: RUNNING → INTERRUPTED
 *    with a review (uncertain side effects never
 *    auto-replayed), QUEUED stays queued,
 *    WAITING_APPROVAL stays waiting.
 *
 * Usage: PersistentJobsFixture <tempdir> <laneRoot>
 */
object PersistentJobsFixture {
    private var checks = 0
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) println("PASS $name") else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0])
        val lane = File(args[1])
        NovaStore.init(File(tmp, "store"))

        // ---------- create + idempotency ----------
        val j1 = NovaJobs.create("key-1", "build", """{"project":"demo"}""", "c1")
        check("jobs.create-ok", j1 != null && j1.optString("state") == "QUEUED")
        val j1b = NovaJobs.create("key-1", "build", """{"project":"other"}""", "c1")
        check("jobs.idempotent-same-id", j1b != null && j1b.optString("id") == j1?.optString("id"))
        check("jobs.idempotent-same-payload", j1b?.optJSONObject("payload")?.optString("project") == "demo")
        check("jobs.blank-key-refused", NovaJobs.create("", "build", "{}") == null)
        check("jobs.blank-kind-refused", NovaJobs.create("key-x", "", "{}") == null)
        check("jobs.list-one", NovaJobs.listJobs().size == 1)

        // ---------- state table ----------
        val id = j1!!.optString("id")
        check("jobs.illegal-queued-succeeded", !NovaJobs.transition(id, NovaJobs.JobState.SUCCEEDED, "x"))
        check("jobs.still-queued", NovaJobs.findById(id)?.optString("state") == "QUEUED")
        check("jobs.queued-running", NovaJobs.transition(id, NovaJobs.JobState.RUNNING, "started"))
        check("jobs.running-attempts", NovaJobs.findById(id)?.optInt("attempts") == 1)
        check("jobs.running-waiting", NovaJobs.transition(id, NovaJobs.JobState.WAITING_APPROVAL, "needs owner"))
        check("jobs.waiting-running", NovaJobs.transition(id, NovaJobs.JobState.RUNNING, "approved"))
        check("jobs.running-succeeded", NovaJobs.transition(id, NovaJobs.JobState.SUCCEEDED, "exit 0"))
        check("jobs.terminal-frozen", !NovaJobs.transition(id, NovaJobs.JobState.RUNNING, "again"))
        check("jobs.unknown-id", !NovaJobs.transition("no-such-id", NovaJobs.JobState.RUNNING))
        check("jobs.evidence-kept", NovaJobs.findById(id)?.optString("evidence") == "exit 0")

        // ---------- events ----------
        val evs = NovaJobs.eventsAfter(0)
        check("jobs.events-exist", evs.isNotEmpty())
        val seqs = evs.map { it.optLong("seq") }
        check("jobs.events-monotonic", seqs == seqs.sorted() && seqs.toSet().size == seqs.size)
        val lastSeq = seqs.maxOrNull() ?: 0L
        check("jobs.events-after-none", NovaJobs.eventsAfter(lastSeq).isEmpty())
        val ev = NovaJobs.appendEvent(id, "c1", "job.progress", JSONObject().put("pct", 50))
        check("jobs.event-shape", ev.optString("type") == "job.progress" && ev.optLong("seq") > lastSeq)
        check("jobs.event-envelope", ev.has("event_id") && ev.has("job_id") && ev.has("timestamp"))

        // ---------- reconcile after a restart ----------
        val run = NovaJobs.create("key-2", "deploy", "{}", "c1")!!
        NovaJobs.transition(run.optString("id"), NovaJobs.JobState.RUNNING)
        val queued = NovaJobs.create("key-3", "backup", "{}", "c1")!!
        val waiting = NovaJobs.create("key-4", "publish", "{}", "c1")!!
        NovaJobs.transition(waiting.optString("id"), NovaJobs.JobState.RUNNING)
        NovaJobs.transition(waiting.optString("id"), NovaJobs.JobState.WAITING_APPROVAL)
        val report = NovaJobs.reconcileOnStart()
        check("jobs.reconcile-interrupted-one", report.interrupted == 1)
        check("jobs.reconcile-running-interrupted", NovaJobs.findById(run.optString("id"))?.optString("state") == "INTERRUPTED")
        check("jobs.reconcile-review-named", (NovaJobs.findById(run.optString("id"))?.optString("evidence") ?: "").contains("uncertain"))
        check("jobs.reconcile-queued-kept", NovaJobs.findById(queued.optString("id"))?.optString("state") == "QUEUED")
        check("jobs.reconcile-waiting-kept", NovaJobs.findById(waiting.optString("id"))?.optString("state") == "WAITING_APPROVAL")
        check("jobs.reconcile-kept-counts", report.keptQueued == 1 && report.keptWaitingApproval == 1)
        check("jobs.reconcile-no-replay", NovaJobs.findById(run.optString("id"))?.optString("state") != "RUNNING")

        // ---------- source shape: no Room, store is the db ----------
        val srcDir = File(lane, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        val jobsSrc = src("NovaJobs.kt")
        val activitySrc = src("NovaMainActivity.kt")
        check("jobs.src-states", listOf("QUEUED", "RUNNING", "WAITING_APPROVAL", "SUCCEEDED", "FAILED", "CANCELLED", "INTERRUPTED").all { jobsSrc.contains(it) })
        check("jobs.src-no-room", !jobsSrc.contains("androidx.room") && !jobsSrc.contains("RoomDatabase"))
        check("jobs.src-store-backed", jobsSrc.contains("NovaStore.mutate"))
        check("jobs.src-startup-reconcile-after-account-store-load",
            activitySrc.contains("NovaStore.initForAccount(filesDir, id)") &&
                activitySrc.contains("reconcileJobsOnceForProcess(id)") &&
                activitySrc.contains("NovaJobs.reconcileOnStart()") &&
                activitySrc.contains("reconciledJobAccounts"))
        val storeSrc = src("NovaStore.kt")
        check("jobs.src-seeded", storeSrc.contains("\"jobs\"") && storeSrc.contains("\"events\"") && storeSrc.contains("\"callRecords\""))

        println("PersistentJobsFixture: $checks checks, $failures failures")
        if (failures > 0) exitProcess(1)
    }
}
