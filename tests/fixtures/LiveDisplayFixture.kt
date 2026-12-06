package com.nova.agent

import java.io.File

/**
 * LiveDisplayFixture — vc235 (build 143) §LIVE-DISPLAY:
 * the live phone display's checks (handoff of record:
 * workshop-records/for-codex/Nova-Live-Phone-Display.md;
 * placement + card controls by the owner's direction,
 * 2026-12-06 12:13 EST).
 *
 * Host proof over the pure session machine
 * (NovaLiveDisplayMachine) for every acceptance item
 * the handoff names that a host can prove, plus source
 * pins for the Android glue a host cannot run (the
 * consent intent's single door, the projection
 * callback, the service's manifest shape, the
 * accessibility gate, the automation fences, the
 * card's controls). The device-only items — real
 * changing frames on a phone, Android's actual revoke
 * — are NOT claimed here; they are owed to the owner's
 * phone and reported as such.
 *
 * Usage: LiveDisplayFixture <tempdir> <checkoutRoot>
 */
object LiveDisplayFixture {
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
        val lane = args[1]

        // ---------- rest state ----------
        val m = NovaLiveDisplayMachine()
        check("display.rest-idle", m.state == NovaLiveDisplayMachine.State.IDLE)
        check("display.rest-label", m.stateLabel() == "Not sharing")
        check("display.rest-not-capturing", !m.capturing())
        check("display.rest-not-blocked", !m.automationBlocked())
        check("display.rest-screen-capture-refused", !m.screenCaptureAllowed())

        // ---------- consent only after the owner's tap ----------
        check("display.grant-without-tap-refused", !m.consentGranted())
        check("display.grant-without-tap-state-held", m.state == NovaLiveDisplayMachine.State.IDLE)
        check("display.deny-without-tap-refused", !m.consentDenied())
        check("display.stop-at-rest-refused", !m.stopSharing())
        check("display.owner-start", m.ownerStart())
        check("display.awaiting-consent", m.state == NovaLiveDisplayMachine.State.AWAITING_CONSENT)
        check("display.awaiting-label", m.stateLabel() == "Waiting for your permission")
        check("display.double-start-refused", !m.ownerStart())
        check("display.frame-before-grant-refused", !m.frame(1_000L))

        // ---------- denial: exact state, nothing queued behind it ----------
        check("display.deny", m.consentDenied())
        check("display.denied-state", m.state == NovaLiveDisplayMachine.State.DENIED)
        check("display.denied-label", m.stateLabel() == "Permission denied — sharing is off")
        check("display.denied-not-capturing", !m.capturing() && !m.screenCaptureAllowed())
        check("display.denied-frame-refused", !m.frame(2_000L))

        // ---------- a granted session: Live only with real frames ----------
        val firstSession = m.sessionId
        check("display.restart-after-denial", m.ownerStart())
        check("display.new-session-id", m.sessionId == firstSession + 1)
        check("display.grant", m.consentGranted())
        check("display.starting-not-live-yet", m.state == NovaLiveDisplayMachine.State.STARTING && m.stateLabel() == "Starting…")
        check("display.takeover-before-live-refused", !m.takeOver())
        check("display.first-frame", m.frame(3_000L))
        check("display.live-after-frame", m.state == NovaLiveDisplayMachine.State.LIVE && m.stateLabel() == "Live")
        check("display.frames-counted", m.framesSeen == 1L && m.lastFrameAt == 3_000L)
        check("display.screen-capture-allowed-on-consented-path", m.screenCaptureAllowed())

        // ---------- take over: automation blocks at once ----------
        check("display.return-before-takeover-refused", !m.returnToNova())
        check("display.takeover", m.takeOver())
        check("display.taken-over-state", m.state == NovaLiveDisplayMachine.State.TAKEN_OVER)
        check("display.taken-over-label", m.stateLabel() == "Paused — you have control")
        check("display.taken-over-blocks-automation", m.automationBlocked())
        check("display.taken-over-still-capturing", m.capturing() && m.screenCaptureAllowed())
        check("display.frames-continue-under-takeover", m.frame(4_000L) && m.framesSeen == 2L)

        // ---------- return: no resume without the fresh read ----------
        check("display.return", m.returnToNova())
        check("display.returning-state", m.state == NovaLiveDisplayMachine.State.RETURNING)
        check("display.returning-still-blocked", m.automationBlocked() && m.awaitingFreshRead())
        check("display.returning-label", m.stateLabel() == "Handing back — reading the screen…")
        check("display.fresh-read-completes-handback", m.freshReadDone())
        check("display.live-again", m.state == NovaLiveDisplayMachine.State.LIVE && !m.automationBlocked())
        check("display.fresh-read-twice-refused", !m.freshReadDone())

        // ---------- stop sharing: session ends whole, nothing stuck ----------
        check("display.takeover-again", m.takeOver())
        check("display.stop-from-takeover", m.stopSharing())
        check("display.stopped-state", m.state == NovaLiveDisplayMachine.State.STOPPED)
        check("display.stopped-label", m.stateLabel() == "Sharing stopped")
        check("display.stopped-unblocks", !m.automationBlocked() && !m.capturing())
        check("display.frame-after-stop-refused", !m.frame(5_000L) && m.framesSeen == 2L)

        // ---------- revoke: Android's stop lands terminal ----------
        val r = NovaLiveDisplayMachine()
        r.ownerStart(); r.consentGranted(); r.frame(1_000L); r.takeOver()
        check("display.revoke", r.revoked())
        check("display.revoked-state", r.state == NovaLiveDisplayMachine.State.REVOKED && !r.automationBlocked() && !r.capturing())
        check("display.revoked-label", r.stateLabel() == "Sharing was stopped by Android")

        // ---------- service failure: named, terminal, nothing stuck ----------
        val f = NovaLiveDisplayMachine()
        f.ownerStart(); f.consentGranted(); f.frame(1_000L)
        check("display.service-failure", f.serviceFailed("the display service stopped"))
        check("display.failed-state", f.state == NovaLiveDisplayMachine.State.FAILED && !f.capturing() && !f.automationBlocked())
        check("display.failed-label-names-reason", f.stateLabel() == "Sharing failed: the display service stopped")
        check("display.restart-after-failure", f.ownerStart() && f.state == NovaLiveDisplayMachine.State.AWAITING_CONSENT)

        // ---------- unavailable: the exact state from the consent seat ----------
        val u = NovaLiveDisplayMachine()
        u.ownerStart()
        check("display.unavailable", u.consentUnavailable("this phone has no screen-capture service"))
        check("display.unavailable-label", u.stateLabel() == "Live display unavailable: this phone has no screen-capture service")
        check("display.unavailable-not-capturing", !u.capturing() && !u.screenCaptureAllowed())

        // ---------- the card: open / resize / exit ----------
        val c = NovaLiveDisplayMachine()
        c.ownerStart(); c.consentGranted(); c.frame(1_000L)
        check("display.card-starts-detached", !c.cardAttached)
        c.openCard()
        check("display.card-open", c.cardAttached)
        check("display.card-default-size", c.sizeStep == 1 && c.frameHeightDp() == 360 && c.sizeLabel() == "Medium")
        check("display.card-resize-cycles", c.resize() == 2 && c.frameHeightDp() == 560 && c.resize() == 0 && c.frameHeightDp() == 200 && c.resize() == 1)
        check("display.card-resize-clamps", c.resizeTo(99) == 2 && c.resizeTo(-5) == 0 && c.resizeTo(1) == 1)
        val genBefore = c.viewGeneration
        val sidBefore = c.sessionId
        c.exitCard()
        check("display.card-exit-detaches", !c.cardAttached)
        check("display.card-exit-drops-view-frames", c.viewGeneration == genBefore + 1)
        check("display.card-exit-keeps-session", c.sessionId == sidBefore && c.state == NovaLiveDisplayMachine.State.LIVE && c.capturing())
        check("display.card-exit-is-not-stop", c.screenCaptureAllowed())
        check("display.stop-after-exit-still-works", c.stopSharing() && !c.capturing())

        // ---------- source pins: the Android glue ----------
        val srcDir = File(lane, "project/src/com/nova/agent")
        fun src(name: String): String {
            val fl = File(srcDir, name)
            return if (fl.isFile) fl.readText() else ""
        }
        val manifest = File(lane, "project/AndroidManifest.xml").let {
            if (it.isFile) it.readText() else ""
        }
        check("pin.manifest-projection-permission", manifest.contains("android.permission.FOREGROUND_SERVICE_MEDIA_PROJECTION"))
        check("pin.manifest-service-declared", manifest.contains("android:name=\".NovaLiveDisplayService\"") &&
            manifest.contains("android:foregroundServiceType=\"mediaProjection\""))
        check("pin.manifest-service-not-exported",
            manifest.indexOf(".NovaLiveDisplayService").let { i ->
                i >= 0 && manifest.substring(i, minOf(i + 200, manifest.length)).contains("android:exported=\"false\"")
            })

        val svcSrc = src("NovaLiveDisplayService.kt")
        check("pin.service-registers-revoke-callback", svcSrc.contains("registerCallback") && svcSrc.contains("MediaProjection.Callback"))
        check("pin.service-revoke-ends-session", svcSrc.contains("NovaLiveDisplay.onProjectionRevoked()"))
        check("pin.service-creates-virtual-display", svcSrc.contains("createVirtualDisplay"))
        check("pin.service-foreground-typed", svcSrc.contains("FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION"))
        check("pin.service-never-restarts-itself", svcSrc.contains("START_NOT_STICKY"))
        check("pin.service-frames-not-persisted", !svcSrc.contains("FileOutputStream") && !svcSrc.contains("MediaStore") && !svcSrc.contains("Base64"))

        // The consent intent has exactly ONE door in the
        // whole tree: the activity's owner-tap road.
        var consentDoors = 0
        srcDir.listFiles()?.forEach { fl ->
            if (fl.isFile && (fl.name.endsWith(".kt") || fl.name.endsWith(".java"))) {
                consentDoors += fl.readText().split("createScreenCaptureIntent").size - 1
            }
        }
        check("pin.consent-intent-single-door", consentDoors == 1)
        val mainSrc = src("NovaMainActivity.kt")
        check("pin.activity-consent-from-card-tap", mainSrc.contains("fun startLiveDisplayConsent()") &&
            mainSrc.contains("NovaLiveDisplay.ownerStart()"))
        check("pin.activity-result-leg", mainSrc.contains("LIVE_DISPLAY_CONSENT_REQUEST") &&
            mainSrc.contains("NovaLiveDisplay.consentDenied()") &&
            mainSrc.contains("NovaLiveDisplayService.startIntent"))
        check("pin.activity-renders-card", mainSrc.contains("NovaLiveDisplayCard.view(this, noteLiveDisplay)") &&
            mainSrc.contains("NovaLiveDisplayCard.view(this, herLiveDisplay)"))
        check("pin.activity-screen-capture-delivers-frame", mainSrc.contains("deliverLiveDisplayCapture()") &&
            mainSrc.contains("NovaLiveDisplayFrames.latest()"))

        val cardSrc = src("NovaLiveDisplayCard.kt")
        check("pin.card-controls", cardSrc.contains("\"Start sharing\"") && cardSrc.contains("\"Take over\"") &&
            cardSrc.contains("\"Return to Nova\"") && cardSrc.contains("\"Stop sharing\"") &&
            cardSrc.contains("\"Size: ") && cardSrc.contains("\"✕\""))
        check("pin.card-posts-note-rider", cardSrc.contains("NovaChat.appendMessage") && cardSrc.contains("RIDER_KEY"))
        check("pin.card-frames-never-text", !cardSrc.contains("Base64"))

        val svcASrc = src("NovaAccessibilityService.java")
        check("pin.accessibility-gate-covers-mutators", svcASrc.split("handsPaused()").size - 1 >= 10 &&
            svcASrc.contains("NovaLiveDisplay.automationBlocked()"))
        check("pin.accessibility-reads-ungated", !svcASrc.contains("readScreen() {\n        if (handsPaused())"))

        val autoRunSrc = src("NovaAutoRun.kt")
        check("pin.batch-parks-on-takeover", autoRunSrc.contains("parkForTakeover(run)"))
        check("pin.batch-fresh-read-before-invoke", autoRunSrc.contains("NovaLiveDisplay.noteFreshRead()") &&
            autoRunSrc.indexOf("NovaLiveDisplay.noteFreshRead()") < autoRunSrc.indexOf("val result = hands.invoke(action)"))
        check("pin.chat-stop-ends-session", autoRunSrc.contains("NovaLiveDisplay.stopFromChatStop()"))

        val handsSrc = src("NovaPhoneHands.kt")
        check("pin.drive-parks-on-takeover", handsSrc.contains("parkDriveForTakeover(stopRequested)"))
        check("pin.drive-fresh-read-noted", handsSrc.contains("NovaLiveDisplay.noteFreshRead()"))

        // ---------- the dispatch seam (owner, 2026-12-06
        // 12:24 EST: the gate sits IN the dispatch path,
        // and the fresh read is a precondition inside the
        // resume path — pinned at the seams themselves) --
        // (a) an action attempted during takeover is
        // refused AT DISPATCH: in the service, the pause
        // guard stands before the gesture dispatch in tap
        // and before the platform call in global — the two
        // funnels every dispatched action passes.
        val tapIdx = svcASrc.indexOf("public boolean tap(int x, int y)")
        val tapGuard = svcASrc.indexOf("handsPaused()", tapIdx)
        val tapDispatch = svcASrc.indexOf("dispatchGestureConfirmed", tapIdx)
        check("pin.dispatch-gate-before-gesture", tapIdx >= 0 && tapGuard > tapIdx && tapDispatch > tapGuard)
        val globalIdx = svcASrc.indexOf("public boolean global(int action)")
        val globalGuard = svcASrc.indexOf("handsPaused()", globalIdx)
        val globalCall = svcASrc.indexOf("performGlobalAction", globalIdx)
        check("pin.dispatch-gate-before-global", globalIdx >= 0 && globalGuard > globalIdx && globalCall > globalGuard)
        // (b) after Return, the first dispatch is preceded
        // by a completed fresh read: in the drive loop the
        // order inside one step is park → fresh read →
        // hand-back noted → the brain is asked (no decision
        // and no dispatch can precede the read).
        val loopStart = handsSrc.indexOf("private fun runDriveLoop")
        val loop = if (loopStart >= 0) handsSrc.substring(loopStart, minOf(loopStart + 16000, handsSrc.length)) else ""
        val iPark = loop.indexOf("parkDriveForTakeover(stopRequested)")
        val iRead = loop.indexOf("val fields = freshFields(s)")
        val iNote = loop.indexOf("NovaLiveDisplay.noteFreshRead()")
        val iBrain = loop.indexOf("NovaBrains.sendSyncForRole")
        check("pin.resume-read-precedes-first-dispatch",
            iPark >= 0 && iRead > iPark && iNote > iRead && iBrain > iNote)

        val capSrc = src("NovaLiveCapture.kt")
        check("pin.capture-screen-only-on-consented-path",
            capSrc.contains("if (kind == \"screen\" && !NovaLiveDisplay.screenCaptureAllowed()) return false") &&
                !capSrc.contains("if (kind == \"screen\") return false"))

        val doorsSrc = src("NovaChatDoors.kt")
        check("pin.door-posts-card", doorsSrc.contains("NovaLiveDisplayCard.postCard()"))
        val screensSrc = src("NovaScreens.kt")
        check("pin.liveview-page-opens-card", screensSrc.contains("NovaLiveDisplayCard.postCard()") &&
            screensSrc.contains("Live phone display: "))

        println("LiveDisplayFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
