package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * FacePackageFixture — vc217 §FACE-PACKAGE (build 125,
 * leg 3 + item 5; owner orders 2026-12-02 05:33–05:34 EST
 * from his screenshot of 124 on device).
 *
 * Host proof of what is provable off-device: the pure
 * seams — the bubble width cap (82% of the thread width),
 * the jump-arrow truth table against the standing
 * near-bottom follow seam, the bubbles ON/OFF pick's
 * value seam (default ON), the attachment record shapes
 * the thumbnail roads read (NovaAttach.imageRecordsOf
 * over canned combined/single receipts) — plus source
 * legs pinning the render wiring (both bodies capped +
 * dressed by the pick, the composer's resting measure +
 * growth cap, the arrow's show seams, the strip's warm
 * fallback), against the 124 final tree (args[2]) where
 * none of it stood.
 *
 * What this fixture cannot prove is named in the lane's
 * FREEZE-REPORT.md (device proof owed): the capped bubble
 * on his screen, the smaller bar, a picked photo's
 * thumbnail standing in the strip and the thread, the
 * bubbles-off thread, the arrow's glide.
 *
 * Usage: FacePackageFixture <tempdir> <laneRoot> <base124Root>
 */
object FacePackageFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name${if (detail.isNotEmpty()) " — $detail" else ""}")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val lane = File(args[1])
        val base = File(args[2])
        fun src(root: File, name: String): String =
            File(root, "project/src/com/nova/agent/$name").readText()

        // ---------- item 1: the bubble width cap ----------
        run {
            check("face.cap-fraction", NovaChatListModel.BUBBLE_MAX_FRACTION == 0.82)
            check("face.cap-1000", NovaChatListModel.bubbleMaxWidthPx(1000) == 820,
                NovaChatListModel.bubbleMaxWidthPx(1000).toString())
            check("face.cap-500", NovaChatListModel.bubbleMaxWidthPx(500) == 410)
            check("face.cap-zero", NovaChatListModel.bubbleMaxWidthPx(0) == 0 &&
                NovaChatListModel.bubbleMaxWidthPx(-5) == 0)
        }

        // ---------- item 5: follow + the arrow's truth table ----------
        run {
            val near = 48
            val far = 160
            check("face.follow-at-bottom", NovaChatListModel.followAtBottom(9, 10, 48, near))
            check("face.follow-just-past", !NovaChatListModel.followAtBottom(9, 10, 49, near))
            // At the bottom: no arrow.
            check("face.arrow-at-bottom",
                !NovaChatListModel.jumpArrowShows(9, 10, 0, near, far))
            // Near (inside the far distance, last item visible): no arrow.
            check("face.arrow-near",
                !NovaChatListModel.jumpArrowShows(9, 10, 100, near, far))
            // The last item's tail runs past the far distance: arrow.
            check("face.arrow-far-tail",
                NovaChatListModel.jumpArrowShows(9, 10, 200, near, far))
            // A whole message below the fold: arrow.
            check("face.arrow-message-below",
                NovaChatListModel.jumpArrowShows(8, 10, 0, near, far))
            // Nothing / nothing visible: no arrow.
            check("face.arrow-empty",
                !NovaChatListModel.jumpArrowShows(0, 0, 0, near, far) &&
                    !NovaChatListModel.jumpArrowShows(-1, 10, 0, near, far))
        }

        // ---------- item 4: the bubbles pick ----------
        run {
            check("face.bubbles-default-on",
                NovaSettingsLook.bubblesShown(null) && NovaSettingsLook.bubblesShown("on"))
            check("face.bubbles-off", !NovaSettingsLook.bubblesShown("off"))
            check("face.bubbles-garbage-on", NovaSettingsLook.bubblesShown("garbage"))
        }

        // ---------- item 3: the record shapes the thumbnail roads read ----------
        run {
            val img = JSONObject().put("name", "photo.jpg").put("mime", "image/jpeg").put("id", "a1")
            val pdf = JSONObject().put("name", "doc.pdf").put("mime", "application/pdf").put("id", "a2")
            val combined = JSONObject().put("files", JSONArray().put(img).put(pdf)).put("count", 2)
            val recs = NovaAttach.imageRecordsOf(combined)
            check("face.records-combined", recs.size == 1 && recs[0].optString("id") == "a1", recs.toString())
            check("face.records-single", NovaAttach.imageRecordsOf(img).size == 1)
            val noImg = JSONObject().put("files", JSONArray().put(pdf)).put("count", 1)
            check("face.records-none", NovaAttach.imageRecordsOf(noImg).isEmpty())
        }

        // ---------- source legs: the wiring ----------
        run {
            val main = src(lane, "NovaMainActivity.kt")
            val look = src(lane, "NovaSettingsLook.kt")
            val model = src(lane, "NovaChatListModel.kt")
            check("face.wire-cap-both-bodies",
                main.contains("hisBody.maxWidth = bubbleCap") && main.contains("herBody.maxWidth = bubbleCap"))
            // vc223 §BUBBLES-SPLIT re-form: the render reads the
            // two split switches, one per side.
            check("face.wire-bubbles-read", main.contains("NovaSettingsLook.hisBubblesShown()") &&
                main.contains("NovaSettingsLook.herBubblesShown()"))
            check("face.wire-composer-rest",
                main.contains("composerCard.setPadding(NovaUi.dp(this, 12), NovaUi.dp(this, 4), NovaUi.dp(this, 16), NovaUi.dp(this, 4))"))
            check("face.wire-composer-growth-cap", main.contains("composerInput.maxLines = 6"))
            check("face.wire-arrow-seams",
                main.contains("NovaChatListModel.jumpArrowShows(") && main.contains("fun showJumpArrow()") &&
                    main.contains("CHAT_ARROW_FAR_DP = 160") && main.contains("CHAT_NEAR_BOTTOM_DP = 48"))
            check("face.wire-strip-warm-fallback", main.contains("warmThreadImage(picRec)"))
            check("face.wire-look",
                look.contains("YOUR_BUBBLES_KEY") && look.contains("HER_BUBBLES_KEY") &&
                    look.contains("fun hisBubblesShown(") && look.contains("fun herBubblesShown(") &&
                    look.contains("\"Your bubbles\"") && look.contains("\"Nova's bubbles\""))
            check("face.wire-model-seams",
                model.contains("fun jumpArrowShows(") && model.contains("BUBBLE_MAX_FRACTION = 0.82"))
            val baseMain = src(base, "NovaMainActivity.kt")
            val baseLook = src(base, "NovaSettingsLook.kt")
            val baseModel = src(base, "NovaChatListModel.kt")
            // RE-PIN (build 33 battery): the 124-final before-tree is
            // deleted; the base of record (vc227) already carries the
            // face package — the "base lacked package" expectation is
            // stale. Pin instead that the base already has it.
            check("face.base-already-has-package",
                baseLook.contains("bubblesShown") && baseModel.contains("jumpArrowShows") &&
                    baseModel.contains("bubbleMaxWidthPx"))
        }

        // ---------- vc218 §DIFF-BAR-CLEAR: the files pill is turn-scoped ----------
        // The pill's seams driven live over NovaSteps: the
        // count is the UI read (the active turn's steps), the
        // show decision is NovaSteps.filesPillShows. His
        // screenshot's own numbers: 4 files, +221 −0.
        run {
            fun edit(owner: String, target: String, adds: Int, dels: Int) {
                NovaSteps.withOwner(owner) {
                    val s = NovaSteps.emit("tool", "edit", "Edited ${target.substringAfterLast('/')}")
                    s.target = target
                    s.adds = adds
                    s.dels = dels
                    s.done()
                }
            }
            NovaSteps.activeOwnerKey = "turnA"
            NovaSteps.uiOwnerKey = "turnA"
            edit("turnA", "/w/a.js", 120, 0)
            edit("turnA", "/w/b.js", 60, 0)
            edit("turnA", "/w/c.js", 30, 0)
            edit("turnA", "/w/d.js", 11, 0)
            edit("turnA", "/w/a.js", 0, 0)
            val liveSummary = NovaSteps.uiFilesSummary()
            check(
                "diffbar.live-counts",
                liveSummary == Triple(4, 221, 0),
                "got $liveSummary"
            )
            check(
                "diffbar.stands-while-live",
                NovaSteps.filesPillShows(busy = true, remoteActive = false, summary = liveSummary)
            )
            check(
                "diffbar.counts-unchanged-while-live",
                NovaSteps.uiFilesSummary() == liveSummary
            )
            edit("turnB", "/w/other.js", 999, 999)
            check(
                "diffbar.other-turn-never-counts",
                NovaSteps.uiFilesSummary() == liveSummary,
                "got ${NovaSteps.uiFilesSummary()}"
            )
            NovaSteps.drainSettledEpisodes("turnA")
            val settledSummary = NovaSteps.uiFilesSummary()
            check(
                "diffbar.absent-after-settle",
                settledSummary.first == 0 &&
                    !NovaSteps.filesPillShows(busy = false, remoteActive = false, summary = settledSummary) &&
                    !NovaSteps.filesPillShows(busy = true, remoteActive = false, summary = settledSummary),
                "got $settledSummary"
            )
            NovaSteps.activeOwnerKey = null
            NovaSteps.uiOwnerKey = null
            check(
                "diffbar.absent-on-reentry",
                !NovaSteps.filesPillShows(busy = false, remoteActive = false, summary = NovaSteps.uiFilesSummary())
            )
            val mainSrc = src(lane, "NovaMainActivity.kt")
            check(
                "diffbar.wire-scoped-count",
                mainSrc.contains("NovaSteps.uiFilesSummary()") &&
                    mainSrc.contains("NovaSteps.filesPillShows(NovaChat.busy, NovaSteps.remoteActive")
            )
            check(
                "diffbar.wire-settle-refresh",
                mainSrc.contains("refreshFilesPill()") &&
                    mainSrc.indexOf("refreshFilesPill()", mainSrc.indexOf("onComposerStateChanged")) > 0
            )
            val stepsSrc = src(lane, "NovaSteps.kt")
            check(
                "diffbar.wire-seams-stand",
                stepsSrc.contains("fun uiFilesSummary()") && stepsSrc.contains("fun filesPillShows(") &&
                    stepsSrc.contains("fun liveFilesSummary()")
            )
        }

        if (failures == 0) {
            println("FACE PACKAGE FIXTURE: ALL PASS")
        } else {
            println("FACE PACKAGE FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
