package com.nova.agent

import java.io.File
import kotlin.system.exitProcess

/**
 * vc225 (build 34) — LEG 5 CAMERA/SCREEN consent fixture.
 *
 * Proves the capture consent machine (NovaLiveCapture):
 *  - nothing is consented in a fresh session;
 *  - a grant consents one kind only; a revocation stops
 *    that kind; ending the session revokes everything;
 *  - capture is allowed ONLY while the session is live
 *    AND the kind is consented — a dead session allows
 *    nothing, whatever its record says;
 *  - requestCapture refuses with no live session, and
 *    records exactly one pending request inside a live
 *    session, consumed exactly once (a stale request can
 *    never fire a later capture);
 *  - the activity tick fires a pending camera request
 *    through the existing camera road (source shape).
 *
 * Usage: LiveCaptureFixture <tempdir> <laneRoot>
 */
object LiveCaptureFixture {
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

        // ---------- pure consent machine ----------
        val fresh = NovaLiveCapture.Consent("s1")
        check("capture.fresh-nothing", !fresh.isConsented("camera") && !fresh.isConsented("screen"))
        check("capture.unknown-kind-never", !fresh.isConsented("thermal"))
        val granted = fresh.grant("camera")
        check("capture.grant-one-kind", granted.isConsented("camera") && !granted.isConsented("screen"))
        check("capture.grant-immutable", !fresh.isConsented("camera"))
        check("capture.allow-live-consented", NovaLiveCapture.canCapture(granted, true, "camera"))
        check("capture.deny-dead-session", !NovaLiveCapture.canCapture(granted, false, "camera"))
        check("capture.deny-unconsented-kind", !NovaLiveCapture.canCapture(granted, true, "screen"))
        val revoked = granted.revoke("camera")
        check("capture.revoke-stops", !revoked.isConsented("camera"))
        check("capture.deny-after-revoke", !NovaLiveCapture.canCapture(revoked, true, "camera"))
        val both = fresh.grant("camera").grant("screen")
        check("capture.revoke-all", !both.revokeAll().isConsented("camera") && !both.revokeAll().isConsented("screen"))

        // ---------- request without a live session ----------
        check("capture.no-live-no-capture", !NovaLiveService.isLive())
        check("capture.request-refused-dead", !NovaLiveCapture.requestCapture(null, "camera"))
        check("capture.request-refused-kind", !NovaLiveCapture.requestCapture(null, "thermal"))
        check("capture.no-pending", NovaLiveCapture.takePending() == null)

        // ---------- request inside a live (loopback) session ----------
        val engine = NovaRealtimeClient.startLoopback("c1")
        check("capture.session-live", engine != null && NovaLiveService.isLive())
        check("capture.request-granted", NovaLiveCapture.requestCapture(null, "camera"))
        val pending = NovaLiveCapture.takePending()
        check("capture.pending-recorded", pending != null && pending.optString("kind") == "camera")
        check("capture.pending-once", NovaLiveCapture.takePending() == null)
        check("capture.screen-refused-without-mediaprojection", !NovaLiveCapture.requestCapture(null, "screen"))
        check("capture.screen-refusal-does-not-queue", NovaLiveCapture.takePending() == null)
        NovaLiveCapture.endSession()
        check("capture.end-clears", NovaLiveCapture.takePending() == null)
        NovaRealtimeClient.stop()
        check("capture.session-ended", !NovaLiveService.isLive())
        check("capture.request-refused-ended", !NovaLiveCapture.requestCapture(null, "camera"))

        // ---------- source shape: the tick fires the camera road ----------
        val srcDir = File(lane, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        val mainSrc = src("NovaMainActivity.kt")
        check("capture.tick-consumes", mainSrc.contains("NovaLiveCapture.takePending()"))
        check("capture.tick-fires-camera", mainSrc.contains("startCameraCapture()"))
        check("capture.screen-has-no-fake-success-note", !mainSrc.contains("screen-share flow completes it"))
        val capSrc = src("NovaLiveCapture.kt")
        // vc235 (build 143) §LIVE-DISPLAY re-pin, by the
        // owner's order: the blanket screen refusal stood
        // while no MediaProjection consent flow existed.
        // The flow is now wired (the live display's
        // owner-granted session), so the pin re-forms to
        // the new rule — the refusal stands in every state
        // except that consented path. The behavioural
        // checks above (refused + never queued with no
        // session standing) are unmoved.
        check("capture.screen-refuses-without-consented-display", capSrc.contains("if (kind == \"screen\" && !NovaLiveDisplay.screenCaptureAllowed()) return false"))
        check("capture.src-no-hidden", capSrc.contains("No hidden") || capSrc.contains("no capture without"))
        check("capture.src-revoke-stops", capSrc.contains("revoke"))

        println("LiveCaptureFixture: $checks checks, $failures failures")
        if (failures > 0) exitProcess(1)
    }
}
