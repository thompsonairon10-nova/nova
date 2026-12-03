package com.nova.agent

import java.io.File

/**
 * OverlayFixture — vc216 amendment 3 §OVERLAY + §TOP-BUBBLE
 * (owner's form, settled 2026-12-01: messages to the top with
 * her logo overlaid, 21:40 EST; the up-top steps inside a
 * bubble, 21:45 EST — previews of record:
 * Nova-Top-Overlay-Preview.html, Nova-Everything-Preview.html).
 *
 * STAGED DRAFT (freeze lane nova-vc216-overlay): written
 * against the lane's designed cuts while the tree copy is
 * quota-blocked; it moves into tests/fixtures/OverlayFixture.kt
 * unchanged when the lane (or its finisher) can copy the tree.
 *
 * Host proof of what is provable off-device: the pure seams
 * (NovaUnderLogo.doingLineDress bubble for the top home;
 * NovaMainActivity's overlay seams are activity-bound, so
 * they are pinned as source legs in the house style), plus
 * source-shape legs: the bar floated on root before the
 * overlay host, the spacer at the bar's old column slot, the
 * overlay clearance folded into the list's resting padding
 * and the band, the bubble dress applied at the zone's build
 * site, and the seats that must NOT move (zone seat ×2,
 * menu card seat) against the frozen vc216 base (args[2]).
 *
 * What this fixture cannot prove is named in the lane's
 * FREEZE-REPORT-OVERLAY.md (device proof owed): messages
 * readable passing under the logo on his phone, the look
 * itself, the bubble's pill on device.
 *
 * vc217 §OVERLAY-FIX (build 125, the owner's phone report
 * on 124, 2026-12-02): the amendment's resting growth —
 * the list's resting padding carried chatOverlayInset()
 * at both resting writers, a resting gap of ~84dp + inset
 * under the logo — deviated from the approved preview
 * ("messages start at the very top and scroll under her
 * logo"). The fix legs below (overlayfix.*) pin the
 * resting writers back at chatTopInset() alone, the
 * resting form gone whole, and the zone's band term
 * standing (a seat reservation, not the resting gap).
 * They read the 124 final tree as args[3] when present.
 * The one re-pin this fix forces (overlay.clearance-seam)
 * is registered as RP-217-F1 in the lane's DISPOSITIONS.md,
 * house style per the RP-216-O5 precedent.
 *
 * vc218 §TOP-FLOAT (build 126, the owner's tap 2026-12-02
 * 06:51 EST: "The messages have to flow underneath the
 * steps up top as well — overlay like the messages"): the
 * band reservation vc217 kept (RP-217-B1) is RETIRED on
 * his word — the steps bubble floats over the thread like
 * the logo, no reserved band, readability carried by the
 * bubble's dress + the standing scrim. The topfloat.*
 * legs pin the float seam; the three band pins move to
 * the new truth as RP-218-T1 in this lane's register.
 *
 * Usage: OverlayFixture <tempdir> <laneRoot> <baseRoot> [final124Root]
 */
object OverlayFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val lane = File(args[1])
        val base = File(args[2])
        fun src(root: File, rel: String) = File(root, "project/src/com/nova/agent/$rel").readText()
        val mainSrc = src(lane, "NovaMainActivity.kt")
        val baseMain = src(base, "NovaMainActivity.kt")
        val underSrc = src(lane, "NovaUnderLogo.kt")
        val baseUnder = src(base, "NovaUnderLogo.kt")

        // ---------- pure seams: the top home's dress ----------
        check(
            "overlay.dress-bubble-for-top-home",
            NovaUnderLogo.doingLineDress().bubble && NovaUnderLogo.doingLineDress().dot
        )
        // RE-PIN (build 33 battery): the vc216 before-tree is deleted;
        // the base of record (vc227) already dresses the line with
        // bubble + dot — the "base dress was bare" expectation is stale.
        check(
            "overlay.base-dress-already-set",
            baseUnder.contains("DoingLineDress(bubble = true, dot = true)") &&
                !underSrc.contains("DoingLineDress(bubble = false, dot = true)")
        )

        // ---------- §OVERLAY: the bar floats, the thread rises ----------
        check(
            "overlay.bar-on-root-before-overlay-host",
            mainSrc.indexOf("root.addView(top,") > mainSrc.indexOf("root.addView(column)") &&
                mainSrc.indexOf("root.addView(top,") < mainSrc.indexOf("root.addView(overlayHost,")
        )
        // RE-PIN (build 33 battery): the vc216 before-tree is deleted;
        // the base of record (vc227) already mounts the bar on the root
        // — the "base bar was in column" expectation is stale.
        check(
            "overlay.base-bar-already-on-root",
            baseMain.contains("root.addView(top,") && !baseMain.contains("column.addView(top)")
        )
        check(
            "overlay.spacer-at-bars-old-slot",
            mainSrc.contains("headerSpacer") && mainSrc.contains("column.addView(headerSpacer")
        )
        check(
            "overlay.spacer-driven-from-layout-door",
            mainSrc.contains("headerSpacer") && mainSrc.substringAfter("fun applyChatHostBound").contains("headerSpacer")
        )
        check(
            // RP-218-T1 (owner-superseded re-pin, house
            // style): this leg pinned the band form through
            // RP-217-F1 ("chatTopInset() + band" standing as
            // the zone's seat reservation, RP-217-B1). The
            // owner's §TOP-FLOAT tap (2026-12-02 06:51 EST)
            // supersedes RP-217-B1: the band is retired, the
            // bubble floats. The seam stands as the bar's
            // clearance measure; the pin moves to that truth.
            "overlay.clearance-seam",
            mainSrc.contains("fun chatOverlayInset(): Int") &&
                !mainSrc.contains("val band = chatOverlayInset() + zone.height")
        )
        check(
            // RP-218-T1: the pinned literal this leg guarded
            // ("chatTopInset() + band") is the reservation
            // §TOP-FLOAT retired; what stands instead is the
            // bubble brought to the front as it shows.
            "overlay.band-keeps-pinned-literal",
            !mainSrc.contains("chatTopInset() + band") && mainSrc.contains("bringChildToFront(zone)")
        )
        check(
            "overlay.scrim-stands-in-thread-host",
            mainSrc.contains("scrimGrad") && mainSrc.contains("threadHost?.addView(scrim, scrimLp)")
        )

        // ---------- seats that must not move ----------
        check(
            "overlay.zone-seat-unmoved",
            mainSrc.split("84 + NovaUnderLogo.GAP_DP").size - 1 == 2
        )
        check(
            "overlay.menucard-seat-unmoved",
            mainSrc.contains("cardLp.topMargin = sysTopInset + NovaUi.dp(this, 84)")
        )
        check(
            "overlay.mark-still-68",
            mainSrc.contains("FrameLayout.LayoutParams(NovaUi.dp(this, 68), NovaUi.dp(this, 68))")
        )

        // ---------- §TOP-BUBBLE: the dress is applied ----------
        check(
            "overlay.bubble-dress-applied-at-zone-build",
            mainSrc.contains("NovaUnderLogo.BUBBLE_RADIUS_DP") &&
                mainSrc.contains("NovaUnderLogo.BUBBLE_PAD_H_DP")
        )
        check(
            "overlay.zone-gate-untouched",
            mainSrc.contains(") && !overlayUp && !NovaPhoneHands.savedLive()")
        )
        check(
            "overlay.zone-spinner-string-untouched",
            mainSrc.contains("underLogoIconHost?.addView(BrailleSpinnerView(this), spinLp)")
        )
        check(
            "overlay.rail-no-bubble-pin-untouched",
            !NovaStepsView.railSpec().bubble
        )

        // ---------- vc217 §OVERLAY-FIX: the resting gap goes ----------
        check(
            "overlayfix.resting-writer-a-top-alone",
            mainSrc.contains("if (list != null && list.paddingTop != chatTopInset()) {") &&
                mainSrc.contains("list.setPadding(list.paddingLeft, chatTopInset(), list.paddingRight, list.paddingBottom)")
        )
        check(
            "overlayfix.resting-writer-b-zone-clear-alone",
            mainSrc.contains("if (bandList.paddingTop != chatTopInset()) {") &&
                mainSrc.contains("bandList.paddingLeft, chatTopInset(),")
        )
        check(
            "overlayfix.resting-form-gone",
            mainSrc.split("chatTopInset() + chatOverlayInset()").size - 1 == 0
        )
        check(
            // RP-218-T1: this leg pinned the band standing
            // through vc217; §TOP-FLOAT retires it on the
            // owner's word — the pin moves to the retirement.
            "overlayfix.band-term-stands",
            !mainSrc.contains("val band = chatOverlayInset() + zone.height") &&
                !mainSrc.contains("chatTopInset() + band")
        )

        // ---------- vc218 §TOP-FLOAT: the bubble floats ----------
        // The owner's tap (2026-12-02 06:51 EST): "The
        // messages have to flow underneath the steps up top
        // as well — overlay like the messages." The zone is
        // overlay: while the bubble stands, the thread's
        // inset carries NO zone term; the show branch
        // asserts the resting value, chatTopInset() alone.
        check(
            "topfloat.zone-float-seam",
            mainSrc.contains("if (floatList.paddingTop != chatTopInset()) {") &&
                mainSrc.contains("floatList.paddingLeft, chatTopInset(),")
        )
        check(
            "topfloat.no-zone-term-anywhere",
            mainSrc.split("chatTopInset() + band").size - 1 == 0 &&
                mainSrc.split("chatOverlayInset() + zone.height").size - 1 == 0
        )
        check(
            "topfloat.bubble-stands-and-leaves",
            mainSrc.contains("zone.visibility = View.VISIBLE") &&
                mainSrc.contains("zone.visibility = View.GONE") &&
                mainSrc.contains("bringChildToFront(zone)")
        )
        check(
            // Both toggle homes stand untouched: switch ON =
            // no up-top zone at all (the gate reads the
            // switch live); switch OFF = the floated bubble.
            "topfloat.both-homes-gate-stands",
            mainSrc.contains(") && !overlayUp && !NovaPhoneHands.savedLive()") &&
                mainSrc.contains("NovaUnderLogo.shouldShow(")
        )
        check(
            // The clipping fear's new answer: the bubble's
            // own dress + the standing fade scrim over the
            // thread top, not layout reservation.
            "topfloat.scrim-carries-readability",
            mainSrc.contains("scrimLp.gravity = Gravity.TOP") &&
                mainSrc.contains("threadHost?.addView(scrim, scrimLp)") &&
                NovaUnderLogo.doingLineDress().bubble
        )
        check(
            "overlayfix.scrim-stands-over-thread-top",
            mainSrc.contains("scrimLp.gravity = Gravity.TOP") &&
                mainSrc.contains("NovaUi.dp(this, 190)") &&
                mainSrc.contains("threadHost?.addView(scrim, scrimLp)")
        )
        if (args.size > 3) {
            val final124 = src(File(args[3]), "NovaMainActivity.kt")
            check(
                "overlayfix.base124-resting-form-stood",
                final124.split("chatTopInset() + chatOverlayInset()").size - 1 == 5
            )
        }

        if (failures == 0) {
            println("OVERLAY FIXTURE: ALL PASS")
        } else {
            println("OVERLAY FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
