package com.nova.agent

import java.io.File

/**
 * vc88 Change 14 fixture — persistent presence notification
 * (owner order 2026-11-18 14:39 EST: a persistent notification
 * stays up while Nova runs — ongoing, non-dismissible, reading
 * "Nova is running in the background"; tapping it opens the app).
 *
 * Source-reading pins (plus the compiled constant):
 *  - PRESENCE_LABEL constant with the exact sentence;
 *  - startPresence exists, rides ACTION_START with the presence
 *    label, and sets the persisted presence flag;
 *  - buildNotification's presence branch yields the exact text
 *    and setOngoing(true), content intent unchanged;
 *  - the job-leg settle step re-posts presence instead of
 *    stopping when presence is on, and keeps stopSelf when off;
 *  - NovaMainActivity calls startPresence on resume;
 *  - the manifest still declares NovaWorkService with its
 *    shipped foregroundServiceType.
 *
 * Coexistence (owner confirmation 2026-11-18 14:41 EST):
 * with the standing presence notification up, her OTHER
 * notifications still post on top as their own (alerts, cron
 * results, relays), unchanged and unblocked by the standing
 * one, and the only-when-not-in-the-app gate still governs
 * those event notifications. Pinned below: presence uses its
 * own id/channel (4201 / "nova_work") while event paths keep
 * distinct ids/channels and never route through, cancel, or
 * replace 4201; and the vc88 relay-audit gate seams
 * (alertShouldPost / NovaNotify.notificationsOn + foreground
 * marker) are untouched by the presence code in either
 * direction.
 *
 * Usage: Vc88PresenceFixture <tempdir> <lane-root>
 */
object Vc88PresenceFixture {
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

        val work = src("project/src/com/nova/agent/NovaWorkService.java")

        // ---------- PRESENCE_LABEL constant ----------
        check(
            "vc88 presence: PRESENCE_LABEL constant holds the exact sentence (compiled value)",
            NovaWorkService.PRESENCE_LABEL == "Nova is running in the background"
        )
        check(
            "vc88 presence: PRESENCE_LABEL constant is declared with the exact sentence in source",
            work.contains("public static final String PRESENCE_LABEL = \"Nova is running in the background\";")
        )

        // ---------- startPresence + persisted flag ----------
        check(
            "vc88 presence: startPresence exists, rides ACTION_START with the presence label, and sets the presence flag",
            work.contains("public static boolean startPresence(Context ctx)") &&
                work.contains("i.setAction(ACTION_START);") &&
                work.contains("i.putExtra(EXTRA_JOB_LABEL, PRESENCE_LABEL);") &&
                work.contains("setPresenceOn(ctx, true)")
        )
        check(
            "vc88 presence: persisted presence flag uses PREFS with the distinct \"presence\" key and isPresenceOn/setPresenceOn helpers",
            work.contains("public static final String KEY_PRESENCE = \"presence\";") &&
                work.contains("public static boolean isPresenceOn(Context ctx)") &&
                work.contains("setPresenceOn") &&
                work.contains("getBoolean(KEY_PRESENCE, false)") &&
                work.contains("putBoolean(KEY_PRESENCE, on)")
        )
        check(
            "vc88 presence: ACTION_STOP clears presence too",
            work.contains("setPresenceOn(this, false)")
        )

        // ---------- buildNotification presence branch ----------
        check(
            "vc88 presence: buildNotification presence branch yields the exact text (title Nova, text = PRESENCE_LABEL)",
            work.contains("PRESENCE_LABEL.equals(label)") &&
                work.contains("? PRESENCE_LABEL") &&
                work.contains("presence ? \"Nova\" : \"Nova is working in the background\"")
        )
        check(
            "vc88 presence: buildNotification is ongoing and its content intent opens the app",
            work.contains(".setOngoing(true)") &&
                work.contains("setContentIntent(content)") &&
                work.contains("com.nova.agent.NovaMainActivity")
        )

        // ---------- job-leg settle ----------
        check(
            "vc88 presence: settleAfterJob re-posts presence instead of stopping when presence is on, and keeps stopSelf when off",
            work.contains("private void settleAfterJob(int sid)") &&
                work.contains("isPresenceOn(getApplicationContext())") &&
                work.contains("startForegroundWithLabel(PRESENCE_LABEL)") &&
                work.contains("currentJobLabel = PRESENCE_LABEL;")
        )
        val settleStart = work.indexOf("private void settleAfterJob(int sid)")
        val settleBody = if (settleStart >= 0) work.substring(settleStart, minOf(settleStart + 500, work.length)) else ""
        check(
            "vc88 presence: settle body keeps stopSelf(sid) on the presence-off leg",
            settleBody.contains("stopSelf(sid)")
        )
        check(
            "vc88 presence: both job legs (chat-reply and cron-run) complete via settleAfterJob",
            work.split("settleAfterJob(sid)").size - 1 >= 2
        )

        // ---------- started from the face on resume ----------
        val mainActivity = src("project/src/com/nova/agent/NovaMainActivity.kt")
        check(
            "vc88 presence: NovaMainActivity calls startPresence (vc88 Change 14 call site)",
            mainActivity.contains("NovaWorkService.startPresence(this)") &&
                mainActivity.contains("vc88 Change 14")
        )

        // ---------- coexistence: distinct ids/channels ----------
        val notify = src("project/src/com/nova/agent/NovaNotify.kt")
        val cronRx = src("project/src/com/nova/agent/NovaCronReceiver.java")
        val bpRx = src("project/src/com/nova/agent/NovaBlueprintReceiver.java")
        val reminderRx = src("project/src/com/nova/agent/NovaReminderReceiver.java")
        val bridge = src("project/src/com/nova/agent/NovaBridge.java")
        check(
            "vc88 presence coexistence: presence uses its own id/channel (4201 / nova_work, posted via startForeground)",
            work.contains("public static final String CHANNEL_ID = \"nova_work\";") &&
                work.contains("public static final int NOTIFICATION_ID = 4201;") &&
                work.contains("startForeground(NOTIFICATION_ID, n")
        )
        check(
            "vc88 presence coexistence: chat event notifications keep their distinct channel/id (nova_chat, per-chat 4300+hash) and post via nm.notify",
            notify.contains("const val CHANNEL_ID = \"nova_chat\"") &&
                notify.contains("fun notificationId(chatId: String): Int = 4300 + (chatId.hashCode() and 0x3FFF)") &&
                notify.contains("nm.notify(id, b.build())")
        )
        check(
            "vc88 presence coexistence: cron/blueprint/reminder alerts keep their distinct channel/id (nova_reminders, per-id requestCode) and post via nm.notify",
            cronRx.contains("\"nova_reminders\"") && cronRx.contains("nm.notify(requestCode(id), b.build())") &&
                bpRx.contains("\"nova_reminders\"") && bpRx.contains("nm.notify(requestCode(id), b.build())") &&
                reminderRx.contains("\"nova_reminders\"") && reminderRx.contains("nm.notify(requestCode(id), b.build())") &&
                bridge.contains("\"nova_reminders\"")
        )

        // ---------- coexistence: no routing/cancel/replace of 4201 ----------
        check(
            "vc88 presence coexistence: no event path references the presence id/channel (no 4201, no NOTIFICATION_ID, no quoted nova_work channel)",
            !notify.contains("4201") && !notify.contains("NOTIFICATION_ID") && !notify.contains("\"nova_work\"") &&
                !cronRx.contains("4201") && !cronRx.contains("NOTIFICATION_ID") && !cronRx.contains("\"nova_work\"") &&
                !bpRx.contains("4201") && !bpRx.contains("NOTIFICATION_ID") && !bpRx.contains("\"nova_work\"") &&
                !reminderRx.contains("4201") && !reminderRx.contains("NOTIFICATION_ID") && !reminderRx.contains("\"nova_work\"") &&
                !bridge.contains("4201") && !bridge.contains("NOTIFICATION_ID")
        )
        check(
            "vc88 presence coexistence: NovaNotify's per-chat cancel targets only that chat's id, never the presence id",
            notify.contains("nm.cancel(notificationId(chatId))") &&
                !notify.contains("nm.cancel(4201") && !notify.contains("nm.cancel(NovaWorkService")
        )
        check(
            "vc88 presence coexistence: the entry sweep is the documented FGS exception (cancelAll cannot dismiss the nova_work FGS notice) and onResume sweeps BEFORE (re)starting presence",
            notify.contains("cancelAll cannot dismiss it") &&
                notify.contains("fun cancelAllNonFgs") &&
                mainActivity.indexOf("NovaNotify.cancelAllNonFgs(this)") >= 0 &&
                mainActivity.indexOf("NovaNotify.cancelAllNonFgs(this)") < mainActivity.indexOf("NovaWorkService.startPresence(this)")
        )

        // ---------- coexistence: event gate untouched both ways ----------
        check(
            "vc88 presence coexistence: presence code in NovaWorkService references no event-gate seam (no alertShouldPost / isForegroundMarkerFresh / notificationsOn)",
            !work.contains("alertShouldPost") &&
                !work.contains("isForegroundMarkerFresh") &&
                !work.contains("notificationsOn")
        )
        check(
            "vc88 presence coexistence: event-gate code references no presence symbol (no PRESENCE_LABEL / startPresence / isPresenceOn in NovaNotify or the receivers)",
            !notify.contains("PRESENCE_LABEL") && !notify.contains("startPresence") && !notify.contains("isPresenceOn") &&
                !cronRx.contains("PRESENCE_LABEL") && !cronRx.contains("startPresence") && !cronRx.contains("isPresenceOn") &&
                !bpRx.contains("PRESENCE_LABEL") && !bpRx.contains("startPresence") && !bpRx.contains("isPresenceOn") &&
                !reminderRx.contains("PRESENCE_LABEL") && !reminderRx.contains("startPresence") && !reminderRx.contains("isPresenceOn")
        )
        // vc88 gate-expectation correction, pre-freeze (Change 21): NovaNotify.notificationsOn() was widened private -> public so the pending-cards wiring can consult the same toggle; the pin drops the "private" qualifier — behaviour identical.
        check(
            "vc88 presence coexistence: the event gate still governs event notifications (relay-audit seams intact in NovaNotify and both receivers)",
            notify.contains("fun notificationsOn()") &&
                cronRx.contains("alertShouldPost(") && cronRx.contains("isForegroundMarkerFresh(") &&
                bpRx.contains("alertShouldPost(") && bpRx.contains("isForegroundMarkerFresh(") &&
                reminderRx.contains("isForegroundMarkerFresh(")
        )

        // ---------- manifest declaration ----------
        val manifest = src("project/AndroidManifest.xml")
        check(
            "vc88 presence: manifest still declares NovaWorkService with foregroundServiceType specialUse as shipped",
            manifest.contains("android:name=\".NovaWorkService\"") &&
                manifest.contains("android:foregroundServiceType=\"specialUse\"")
        )

        if (failures > 0) {
            println("VC88-PRESENCE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC88-PRESENCE: ALL PASS")
    }
}
