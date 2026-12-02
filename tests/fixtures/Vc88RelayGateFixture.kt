package com.nova.agent

import java.io.File

/**
 * vc88 Change 4b fixture — the RELAYS audit (owner order
 * 2026-11-18 13:44 EST: "check for all automations relays
 * errors and issues — and fix them").
 *
 * The audit found the notify-only-when-he's-not-in-the-app
 * gate honoured on only some posting paths. The fix made
 * every shade-posting path consult BOTH the foreground
 * marker (any screen, cross-process) and the Settings
 * notifications toggle. Pinned here:
 *  - the pure gate seams on both Java receivers (cron
 *    alerts + blueprint alerts): post only when the marker
 *    is stale/absent AND the toggle is on; the marker is
 *    fresh inside 60 s and never fresh when absent/ancient;
 *  - source pins that each of the eight posting paths
 *    consults the gate (NovaNotify's ack/wasn't-sent posts,
 *    the bridge notify leg, the reminder receiver's
 *    toggle-off "delivered-in-app" write-back, both Java
 *    receivers' post paths);
 *  - the listener's EXTRA_TEXT_LINES fallback (a relay
 *    whose body rides the lines extra is no longer dropped
 *    title-only).
 *
 * The vc83 plain-relay wording rule stands as written
 * (relays carry their app attribution — NovaContext
 * .relayCompose); this fixture does not re-pin wording.
 *
 * Usage: Vc88RelayGateFixture <tempdir> <lane-root>
 */
object Vc88RelayGateFixture {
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
        val tree = File(args[1])
        fun src(rel: String) = File(tree, rel).readText()

        // ---------- the gate seams (both receivers) ----------
        check(
            "vc88 relays: cron alert posts only when he is OUT of the app and notifications are ON",
            NovaCronReceiver.alertShouldPost(false, true) &&
                !NovaCronReceiver.alertShouldPost(true, true) &&
                !NovaCronReceiver.alertShouldPost(false, false) &&
                !NovaCronReceiver.alertShouldPost(true, false)
        )
        check(
            "vc88 relays: blueprint alert carries the SAME gate (it had none before the audit)",
            NovaBlueprintReceiver.alertShouldPost(false, true) &&
                !NovaBlueprintReceiver.alertShouldPost(true, true) &&
                !NovaBlueprintReceiver.alertShouldPost(false, false)
        )
        val now = 1_700_000_000_000L
        check(
            "vc88 relays: the foreground marker is fresh within 60 s, stale past it, never fresh when absent (0)",
            NovaCronReceiver.isForegroundMarkerFresh(now - 30_000L, now) &&
                !NovaCronReceiver.isForegroundMarkerFresh(now - 61_000L, now) &&
                !NovaCronReceiver.isForegroundMarkerFresh(0L, now) &&
                NovaBlueprintReceiver.isForegroundMarkerFresh(now - 1_000L, now) &&
                !NovaBlueprintReceiver.isForegroundMarkerFresh(now - 120_000L, now)
        )

        // ---------- every posting path consults the gate ----------
        val notify = src("project/src/com/nova/agent/NovaNotify.kt")
        // vc88 gate-expectation correction, pre-freeze (Change 21): NovaNotify.notificationsOn() was widened private -> public so the pending-cards wiring can consult the same toggle; the pin drops the "private" qualifier — behaviour identical.
        check(
            "vc88 relays: NovaNotify's reply-ack and wasn't-sent posts consult the notifications toggle (they posted ungated before)",
            notify.contains("fun notificationsOn()") &&
                notify.split("if (!notificationsOn())").size - 1 >= 2
        )
        val bridge = src("project/src/com/nova/agent/NovaBridge.java")
        check(
            "vc88 relays: the bridge notify leg reads the Settings notifications toggle before posting",
            bridge.contains("optBoolean(\"notifications\", true)")
        )
        val reminderRx = src("project/src/com/nova/agent/NovaReminderReceiver.java")
        check(
            "vc88 relays: with the toggle off, a fired reminder is written back delivered-in-app instead of posting (the face still tells him in the thread)",
            reminderRx.contains("\"delivered-in-app\"")
        )
        val cronRx = src("project/src/com/nova/agent/NovaCronReceiver.java")
        val bpRx = src("project/src/com/nova/agent/NovaBlueprintReceiver.java")
        check(
            "vc88 relays: both Java receivers gate their post on the marker + toggle seam",
            cronRx.contains("alertShouldPost(") && cronRx.contains("isForegroundMarkerFresh(") &&
                bpRx.contains("alertShouldPost(") && bpRx.contains("isForegroundMarkerFresh(")
        )

        // ---------- listener intake ----------
        val listener = src("project/src/com/nova/agent/NovaNotificationListener.java")
        check(
            "vc88 relays: the listener reads the EXTRA_TEXT_LINES fallback (bodies that ride the lines extra are relayed, not dropped)",
            listener.contains("Notification.EXTRA_TEXT_LINES")
        )

        if (failures > 0) {
            println("VC88-RELAYGATE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC88-RELAYGATE: ALL PASS")
    }
}
