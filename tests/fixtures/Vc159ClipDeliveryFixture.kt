package com.nova.agent

import org.json.JSONArray
import java.io.File

/**
 * Vc159ClipDeliveryFixture — host proof for BUILD 67, the
 * carried item: THE CLIP DELIVERY LEG (named in 66's
 * freeze report; design: the lane's DESIGN.md, carried
 * item). The pure seam is NovaVideoDelivery.ingest over
 * the shipped record law (NovaVideoJobs).
 *
 *  E1  the sidecar parses (job id + the clip resolved as
 *      its sibling); a malformed record parses to null.
 *  E2  THE CARRIED LEG: a delivery record + the clip file
 *      present → LANDED: the path joins the job's
 *      queuePaths, the status reads a finished state, and
 *      watchState reads Playable — the watch screen shows
 *      the package-made clip at last.
 *  E3  the clip absent → ClipNotOnDevice and the job is
 *      untouched; an unknown job → NoSuchJob.
 *  E4  a second ingest of the same delivery →
 *      AlreadyLanded, no duplicate path.
 *  E5  THE 66 LAW STANDS after a landing: the job is
 *      still unchosen, and the post gate still refuses it
 *      (cut list first, then the pick — an unchosen landed
 *      clip does not upload); once he picks it and the
 *      cut list stands approved, the post gate approves.
 *  E6  the tab opens the leg: NovaVideoPage runs the
 *      Downloads scan at its refresh.
 */
object Vc159ClipDeliveryFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean, detail: Any? = "") {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        File(dir, "nova_store").mkdirs()
        NovaStore.init(dir)
        val tree = File(args[1])
        val page = File(tree, "project/src/com/nova/agent/NovaVideoPage.kt").readText()

        // ---------- E1: the sidecar ----------
        val parsed = NovaVideoDelivery.parseSidecar(
            "{\"jobId\":\"video-1\",\"file\":\"clip-final.mp4\"}", "/storage/emulated/0/Download"
        )
        check("E1 the sidecar parses to its job and the clip's on-device path",
            parsed == NovaVideoDelivery.Delivery("video-1", "/storage/emulated/0/Download/clip-final.mp4"),
            parsed.toString())
        check("E1 a malformed sidecar parses to null",
            NovaVideoDelivery.parseSidecar("{\"file\":\"x.mp4\"}", "/d") == null &&
                NovaVideoDelivery.parseSidecar("not json", "/d") == null)

        // ---------- E2: the landing ----------
        val job = NovaVideoJobs.createJob("video-1", "a cat video", 1_000L)
        val jobs = listOf(job)
        val delivery = NovaVideoDelivery.Delivery("video-1", "/storage/emulated/0/Download/clip-final.mp4")
        val outcomes = NovaVideoDelivery.ingest(jobs, listOf(delivery), 2_000L) { true }
        check("E2 a present clip lands",
            outcomes.single().verdict == NovaVideoDelivery.Verdict.LANDED, outcomes.toString())
        check("E2 the job's queuePaths carry the landed path",
            job.optJSONArray("queuePaths")?.optString(0) == delivery.clipPath, job.toString())
        check("E2 the job reads a finished state",
            job.optString("status") == NovaVideoJobs.STATE_QUEUED, job.optString("status"))
        check("E2 the watch state reads Playable from the standing record law",
            NovaVideoJobs.watchState(job) { true } is NovaVideoJobs.WatchState.Playable)

        // ---------- E3: the refusals ----------
        val job2 = NovaVideoJobs.createJob("video-2", "a dog video", 1_000L)
        val absent = NovaVideoDelivery.ingest(
            listOf(job2),
            listOf(NovaVideoDelivery.Delivery("video-2", "/storage/emulated/0/Download/gone.mp4")),
            2_000L
        ) { false }
        check("E3 an absent clip reads ClipNotOnDevice",
            absent.single().verdict == NovaVideoDelivery.Verdict.CLIP_NOT_ON_DEVICE)
        check("E3 the job is untouched by a failed landing",
            job2.optJSONArray("queuePaths")?.length() == 0 &&
                job2.optString("status") == NovaVideoJobs.STATE_AWAITING_GPU_SEAT, job2.toString())
        val unknown = NovaVideoDelivery.ingest(
            jobs, listOf(NovaVideoDelivery.Delivery("video-zzz", "/x.mp4")), 2_000L
        ) { true }
        check("E3 an unknown job reads NoSuchJob",
            unknown.single().verdict == NovaVideoDelivery.Verdict.NO_SUCH_JOB)

        // ---------- E4: idempotent ----------
        val again = NovaVideoDelivery.ingest(jobs, listOf(delivery), 3_000L) { true }
        check("E4 a second ingest reads AlreadyLanded",
            again.single().verdict == NovaVideoDelivery.Verdict.ALREADY_LANDED)
        check("E4 the path is never duplicated",
            job.optJSONArray("queuePaths")?.length() == 1, job.toString())

        // ---------- E5: the 66 law stands ----------
        check("E5 a landed job is still unchosen",
            !NovaVideoJobs.isPicked(job))
        check("E5 the post gate refuses the landed job before the cut list",
            !NovaVideoJobs.approve(job, NovaVideoJobs.GATE_POST) &&
                job.optJSONObject("gates").optString(NovaVideoJobs.GATE_POST) == "waiting")
        check("E5 the cut list approves, and the post gate STILL refuses the unchosen clip",
            NovaVideoJobs.approve(job, NovaVideoJobs.GATE_CUT_LIST) &&
                !NovaVideoJobs.approve(job, NovaVideoJobs.GATE_POST) &&
                job.optJSONObject("gates").optString(NovaVideoJobs.GATE_POST) == "waiting")
        NovaVideoJobs.setPick(job, true)
        check("E5 once he picks it, the post gate approves — the choice was his throughout",
            NovaVideoJobs.approve(job, NovaVideoJobs.GATE_POST) &&
                job.optJSONObject("gates").optString(NovaVideoJobs.GATE_POST) == "approved")

        // ---------- E6: the tab opens the leg ----------
        check("E6 the Video tab runs the delivery scan at its open",
            page.contains("NovaVideoDelivery.scanDownloads"))

        println("VC159 CLIPDELIVERY SUMMARY: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
