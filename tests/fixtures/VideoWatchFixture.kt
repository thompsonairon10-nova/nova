package com.nova.agent

import org.json.JSONArray
import java.io.File

/**
 * VideoWatchFixture — host proof for BUILD 66, item 3: the
 * Video tab's watch screen, its own chat bar, and the
 * upload choice (charter: nova-66-charter/
 * VIDEO-TAB-PREVIEW-SCREEN.md; design: the lane's
 * DESIGN.md). Everything here is the pure record core
 * (NovaVideoJobs) or a source pin: the player itself, the
 * bar's live send, and the package's post leg are DEVICE
 * PROOF PENDING — nothing in this fixture pretends to have
 * run them.
 *
 *  W1  the choice defaults: a fresh job is unchosen; a
 *      record written before build 66 (no pick key) reads
 *      unchosen.
 *  W2  THE CHARTER LEGS (owner's word 2026-11-23 22:31
 *      EST): cut list approved + UNCHOSEN → the post gate
 *      refuses and its field still reads "waiting" (an
 *      unchosen clip does not upload); CHOSEN → the post
 *      gate approves and its field reads "approved" (a
 *      chosen one does).
 *  W3  the gate order stands under the new law: chosen but
 *      cut list unapproved → the post still refuses.
 *  W4  the choice is his until it is spent: un-picking a
 *      chosen job makes the post refuse again.
 *  W5  the watch decision (NovaVideoJobs.watchState): not
 *      finished → NotFinished; finished + paths the
 *      witness confirms → Playable with exactly those;
 *      finished + paths, none confirmed → NotOnThisPhone;
 *      finished + no paths → FinishedNoClip; posted +
 *      confirmed path → Playable.
 *  W6  a redo (the watch screen's "send it back") carries
 *      prompt/platforms/voice/captions, rests at the seat
 *      with no clips, and starts UNCHOSEN even when the
 *      original was chosen.
 *  W7  source shape: the page builds a VideoView and its
 *      bar sends through NovaChat.sendUser; the chat door
 *      still claims handleChatAsk in NovaChat's send path
 *      (one job behind both doors).
 */
object VideoWatchFixture {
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

    private fun finishedJob(id: String, paths: List<String>): org.json.JSONObject {
        val job = NovaVideoJobs.createJob(id, "a finished clip", 1_000L)
        job.put("status", NovaVideoJobs.STATE_QUEUED)
        job.put("queuePaths", JSONArray(paths))
        return job
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        File(dir, "nova_store").mkdirs()
        val tree = File(args[1])
        NovaStore.init(dir)

        // ---------- W1: the choice defaults ----------
        val fresh = NovaVideoJobs.createJob("video-w1", "a cat", 1_000L)
        check("W1 a new job carries the pick, unchosen",
            fresh.has(NovaVideoJobs.UPLOAD_PICK_KEY) && !NovaVideoJobs.isPicked(fresh))
        val legacy = NovaVideoJobs.createJob("video-w1b", "an old job", 1_000L)
        legacy.remove(NovaVideoJobs.UPLOAD_PICK_KEY)
        check("W1 a pre-66 record (no pick key) reads unchosen", !NovaVideoJobs.isPicked(legacy))

        // ---------- W2: the charter legs ----------
        val job = finishedJob("video-w2", listOf("/queue/clip.mp4"))
        check("W2 cut list approves", NovaVideoJobs.approve(job, NovaVideoJobs.GATE_CUT_LIST))
        check("W2 an UNCHOSEN clip's post refuses",
            !NovaVideoJobs.approve(job, NovaVideoJobs.GATE_POST))
        check("W2 the refused post gate is untouched",
            job.optJSONObject("gates")?.optString(NovaVideoJobs.GATE_POST) == "waiting",
            job.optJSONObject("gates"))
        NovaVideoJobs.setPick(job, true)
        check("W2 the pick reads chosen", NovaVideoJobs.isPicked(job))
        check("W2 a CHOSEN clip's post approves",
            NovaVideoJobs.approve(job, NovaVideoJobs.GATE_POST))
        check("W2 the approved post gate reads approved",
            job.optJSONObject("gates")?.optString(NovaVideoJobs.GATE_POST) == "approved",
            job.optJSONObject("gates"))

        // ---------- W3: gate order under the new law ----------
        val early = finishedJob("video-w3", listOf("/queue/clip.mp4"))
        NovaVideoJobs.setPick(early, true)
        check("W3 chosen but cut list first: post refuses",
            !NovaVideoJobs.approve(early, NovaVideoJobs.GATE_POST))
        check("W3 its post gate is untouched",
            early.optJSONObject("gates")?.optString(NovaVideoJobs.GATE_POST) == "waiting")

        // ---------- W4: un-pick refuses again ----------
        val flip = finishedJob("video-w4", listOf("/queue/clip.mp4"))
        NovaVideoJobs.approve(flip, NovaVideoJobs.GATE_CUT_LIST)
        NovaVideoJobs.setPick(flip, true)
        NovaVideoJobs.setPick(flip, false)
        check("W4 an un-picked clip's post refuses again",
            !NovaVideoJobs.approve(flip, NovaVideoJobs.GATE_POST))

        // ---------- W5: the watch decision ----------
        val waiting = NovaVideoJobs.createJob("video-w5a", "not finished", 1_000L)
        check("W5 an unfinished job is NotFinished",
            NovaVideoJobs.watchState(waiting) { true } is NovaVideoJobs.WatchState.NotFinished)
        val two = finishedJob("video-w5b", listOf("/q/a.mp4", "/q/b.mp4"))
        val some = NovaVideoJobs.watchState(two) { it == "/q/b.mp4" }
        check("W5 Playable carries exactly the confirmed paths",
            some is NovaVideoJobs.WatchState.Playable && some.paths == listOf("/q/b.mp4"), some)
        val none = NovaVideoJobs.watchState(two) { false }
        check("W5 none on this phone is NotOnThisPhone",
            none is NovaVideoJobs.WatchState.NotOnThisPhone && none.paths == listOf("/q/a.mp4", "/q/b.mp4"), none)
        val bare = finishedJob("video-w5c", emptyList())
        check("W5 finished with no paths is FinishedNoClip",
            NovaVideoJobs.watchState(bare) { true } is NovaVideoJobs.WatchState.FinishedNoClip)
        val posted = finishedJob("video-w5d", listOf("/q/a.mp4"))
        posted.put("status", NovaVideoJobs.STATE_POSTED)
        check("W5 a posted job with its clip here is Playable",
            NovaVideoJobs.watchState(posted) { true } is NovaVideoJobs.WatchState.Playable)

        // ---------- W6: redo starts unchosen ----------
        val orig = finishedJob("video-w6", listOf("/q/a.mp4"))
        orig.put("voice", "chatterbox")
        orig.put("captions", false)
        orig.put("platforms", JSONArray(listOf("tiktok")))
        NovaVideoJobs.setPick(orig, true)
        val fresh2 = NovaVideoJobs.redo(orig, 9_000L)
        check("W6 redo carries the prompt", fresh2.optString("prompt") == "a finished clip")
        check("W6 redo carries the modifiers",
            fresh2.optString("voice") == "chatterbox" && !fresh2.optBoolean("captions", true) &&
                fresh2.optJSONArray("platforms")?.optString(0) == "tiktok")
        check("W6 redo rests at the seat with no clips",
            fresh2.optString("status") == NovaVideoJobs.STATE_AWAITING_GPU_SEAT &&
                (fresh2.optJSONArray("queuePaths")?.length() ?: -1) == 0)
        check("W6 redo starts UNCHOSEN though the original was chosen", !NovaVideoJobs.isPicked(fresh2))

        // ---------- W7: source shape ----------
        val srcDir = File(tree, "project/src/com/nova/agent")
        val page = File(srcDir, "NovaVideoPage.kt").readText()
        check("W7 the watch screen builds a VideoView", page.contains("VideoView"))
        check("W7 the tab's bar sends through the composer's door", page.contains("NovaChat.sendUser"))
        check("W7 the page writes the pick through the record seam", page.contains("NovaVideoJobs.setPick"))
        val chat = File(srcDir, "NovaChat.kt").readText()
        check("W7 the chat door still claims the video ask in the send path",
            chat.contains("NovaVideoJobs.handleChatAsk"))

        println("VIDEOWATCH SUMMARY: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
