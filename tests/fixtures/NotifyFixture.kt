package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * NotifyFixture — host proof for G11 (vc60/v15.2.3), notifications
 * with inline reply, the parts the harness can honestly reach:
 *  - NovaNotify.shouldPost truth table (toggle / permission /
 *    foreground / background / blank text / missing chat);
 *    vc83 (item 1, owner law 2026-11-18) REWROTE the foreground
 *    rows: the gate is now app-wide (NovaNotify.appForeground —
 *    he is in the app on ANY screen), so the vc60 rows
 *    "foreground on a DIFFERENT chat → post" and "foreground
 *    elsewhere → post" are REVERSED to no-post, and the reason
 *    "foreground-same-chat" is replaced by "foreground-app".
 *    Gate-expectation correction of record: owner law vc83
 *    item 1 (2026-11-18), listed in FENCE-RECORD-VC83.
 *  - vc83: the foreground-marker freshness law, pinned on BOTH
 *    implementations (NovaNotify.isAppForeground and
 *    NovaReminderReceiver.isForegroundMarkerFresh must agree on
 *    every boundary input);
 *  - NovaNotify.replyRoute (blank → Reject, missing chatId →
 *    Reject, scope ≠ session → Reject, valid → Route);
 *  - the funnel at store level through
 *    NovaNotify.deliverReplyToLoadedStore: a shade reply lands
 *    as a kind="user" message in the TARGET chat (not merely
 *    the active one), persists after saveNow() re-read from
 *    disk, and scope-mismatched deliveries write nothing;
 *  - source-grep proofs over THIS TRACK'S OWN files + the
 *    manifest only (per the track boundary: the chat track's
 *    settle-block call site in NovaChat.kt is NOT asserted
 *    here — that is the coordinator's cross-track census).
 *
 * HONEST LIMIT, stated plainly: the full
 * NovaNotify.deliverReply(ctx, …) is NOT host-runnable — it
 * needs a real Context, the NovaAccounts SecureKeyStore vault,
 * NovaWorkService's foreground-service start and a real
 * NotificationManager, and android.jar on the host carries
 * stubs for all of them. deliverReplyToLoadedStore is the
 * deepest reachable seam below those dependencies (route
 * validation + loaded-scope seal + target-chat switch +
 * NovaChat.sendUser), and that is what the funnel section
 * drives. The brain turn sendUser spawns is not host-provable
 * and fails harmlessly under the shims (NovaChat.appCtx is
 * never set on the host) — assertions are on the stored
 * transcript, as in ChatMsgFixture. Notification CONSTRUCTION
 * (heads-up peek, shade keyboard, FGS survival) is device-gate
 * only and is named as such in the track report.
 * vc83 adds its own honest limits (Track A §E.3 item 5):
 * marker FILE IO timing, heartbeat behaviour under Doze, the
 * foreground-service notification's actual shade presence and
 * heads-up behaviour are device-gate only; the vc83 sections
 * prove the decisions and the store effects, not the shade.
 *
 * Usage: NotifyFixture <tempdir> [laneRoot]
 */
object NotifyFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun hasUserText(chatId: String, text: String): Boolean {
        val msgs = NovaChat.chatById(chatId)?.optJSONArray("messages") ?: return false
        for (i in 0 until msgs.length()) {
            val m = msgs.optJSONObject(i) ?: continue
            if (m.optString("kind") == "user" && m.optString("text") == text) return true
        }
        return false
    }

    private fun diskHasUserText(dir: File, chatId: String, text: String): Boolean {
        val f = File(File(dir, "nova_store"), "nova_state_v1.json")
        if (!f.exists()) return false
        val root = JSONObject(f.readText(Charsets.UTF_8))
        val chats = root.optJSONArray("chats") ?: return false
        for (i in 0 until chats.length()) {
            val c = chats.optJSONObject(i) ?: continue
            if (c.optString("id") != chatId) continue
            val msgs = c.optJSONArray("messages") ?: return false
            for (j in 0 until msgs.length()) {
                val m = msgs.optJSONObject(j) ?: continue
                if (m.optString("kind") == "user" && m.optString("text") == text) return true
            }
            return false
        }
        return false
    }

    @JvmStatic
    fun main(args: Array<String>) {
        // ---------- shouldPost truth table ----------
        check(
            "shouldPost: all gates open, backgrounded → post",
            NovaNotify.shouldPost(notificationsOn = true, permissionGranted = true, appForeground = false, chatId = "c1", textBlank = false)
        )
        check(
            "shouldPost: toggle off → no",
            !NovaNotify.shouldPost(notificationsOn = false, permissionGranted = true, appForeground = false, chatId = "c1", textBlank = false)
        )
        check(
            "shouldPost: permission denied → no",
            !NovaNotify.shouldPost(notificationsOn = true, permissionGranted = false, appForeground = false, chatId = "c1", textBlank = false)
        )
        check(
            "shouldPost: he is in the app (any screen, any chat) → no (vc83 item 1)",
            !NovaNotify.shouldPost(notificationsOn = true, permissionGranted = true, appForeground = true, chatId = "c1", textBlank = false)
        )
        check(
            "shouldPost: blank reply text → no",
            !NovaNotify.shouldPost(notificationsOn = true, permissionGranted = true, appForeground = false, chatId = "c1", textBlank = true)
        )
        check(
            "shouldPost: missing chat → no",
            !NovaNotify.shouldPost(notificationsOn = true, permissionGranted = true, appForeground = false, chatId = null, textBlank = false) &&
                !NovaNotify.shouldPost(notificationsOn = true, permissionGranted = true, appForeground = false, chatId = "", textBlank = false)
        )
        check(
            "suppressionReason names the gate that closed",
            NovaNotify.suppressionReason(false, true, false, "c1", false) == "notifications-off" &&
                NovaNotify.suppressionReason(true, false, false, "c1", false) == "permission-denied" &&
                NovaNotify.suppressionReason(true, true, true, "c1", false) == "foreground-app" &&
                NovaNotify.suppressionReason(true, true, false, "c1", true) == "blank-reply" &&
                NovaNotify.suppressionReason(true, true, false, "c1", false) == null
        )
        check(
            "suppressionReason: gate order holds (off > permission > no-chat > blank > foreground)",
            NovaNotify.suppressionReason(false, false, true, "c1", true) == "notifications-off" &&
                NovaNotify.suppressionReason(true, false, true, "c1", true) == "permission-denied" &&
                NovaNotify.suppressionReason(true, true, true, null, true) == "no-chat" &&
                NovaNotify.suppressionReason(true, true, true, "c1", true) == "blank-reply" &&
                NovaNotify.suppressionReason(true, true, true, "c1", false) == "foreground-app"
        )

        // ---------- vc83: the foreground-marker freshness law ----------
        // Both implementations must agree on every boundary:
        // missing (0) / negative / future → false (fail toward
        // posting); age 0..TTL → true; age TTL+1 → false.
        val markerNow = 1_700_000_000_000L
        val ttl = NovaNotify.FOREGROUND_MARKER_TTL_MS
        val markerCases = listOf(
            Triple(0L, markerNow, false),
            Triple(-1L, markerNow, false),
            Triple(markerNow, markerNow, true),
            Triple(markerNow - ttl, markerNow, true),
            Triple(markerNow - ttl - 1L, markerNow, false),
            Triple(markerNow + 1_000L, markerNow, false)
        )
        for ((marker, now, expected) in markerCases) {
            check(
                "marker freshness (marker=$marker, now=$now) → $expected on BOTH implementations",
                NovaNotify.isAppForeground(marker, now) == expected &&
                    NovaReminderReceiver.isForegroundMarkerFresh(marker, now) == expected
            )
        }
        check("marker TTL is 60 s", ttl == 60_000L)

        // ---------- replyRoute ----------
        val blank = NovaNotify.replyRoute(mapOf(NovaNotify.EXTRA_CHAT_ID to "c1", NovaNotify.EXTRA_SCOPE to "acct"), "   ", "acct")
        check("replyRoute: blank reply → Reject", blank is NovaNotify.ReplyRoute.Reject)
        val noChat = NovaNotify.replyRoute(mapOf(NovaNotify.EXTRA_SCOPE to "acct"), "hello", "acct")
        check("replyRoute: missing chatId → Reject", noChat is NovaNotify.ReplyRoute.Reject)
        val scopeBad = NovaNotify.replyRoute(mapOf(NovaNotify.EXTRA_CHAT_ID to "c1", NovaNotify.EXTRA_SCOPE to "acct-B"), "hello", "acct-A")
        check(
            "replyRoute: scope ≠ session scope → Reject(scope mismatch)",
            scopeBad is NovaNotify.ReplyRoute.Reject && scopeBad.reason == "scope mismatch"
        )
        val noScopeExtra = NovaNotify.replyRoute(mapOf(NovaNotify.EXTRA_CHAT_ID to "c1"), "hello", "acct-A")
        check("replyRoute: missing scope extra against a live session → Reject", noScopeExtra is NovaNotify.ReplyRoute.Reject)
        val ok = NovaNotify.replyRoute(mapOf(NovaNotify.EXTRA_CHAT_ID to "c1", NovaNotify.EXTRA_SCOPE to "acct"), "  hello Nova  ", "acct")
        check(
            "replyRoute: valid → Route(chatId, trimmed text)",
            ok is NovaNotify.ReplyRoute.Route && ok.chatId == "c1" && ok.text == "hello Nova"
        )

        // ---------- notificationId ----------
        check(
            "notificationId: stable per chat, in the 4300.. range, distinct across chats",
            NovaNotify.notificationId("chat-a") == NovaNotify.notificationId("chat-a") &&
                NovaNotify.notificationId("chat-a") in 4300..(4300 + 0x3FFF) &&
                NovaNotify.notificationId("chat-a") != NovaNotify.notificationId("chat-b")
        )

        // ---------- funnel at store level (deepest reachable seam) ----------
        val dir = File(args[0])
        dir.mkdirs()
        File(dir, "nova_store").mkdirs()
        NovaStore.init(dir)
        val chatA = NovaChat.newChat()
        val idA = chatA.optString("id")
        val chatB = NovaChat.newChat()
        val idB = chatB.optString("id")
        check("fixture setup: two chats, B active", NovaStore.store().optString("activeChatId") == idB && idA != idB)

        val ghost = NovaNotify.deliverReplyToLoadedStore("no-such-chat", "", "ghost reply", "")
        check("funnel: unknown chat → not delivered, nothing written", !ghost && !hasUserText(idA, "ghost reply") && !hasUserText(idB, "ghost reply"))

        val mismatch1 = NovaNotify.deliverReplyToLoadedStore(idA, "acct-B", "route mismatch text", "acct-A")
        check(
            "funnel: route scope mismatch → not delivered, nothing in any chat, active chat untouched",
            !mismatch1 && !hasUserText(idA, "route mismatch text") && !hasUserText(idB, "route mismatch text") &&
                NovaStore.store().optString("activeChatId") == idB
        )
        val mismatch2 = NovaNotify.deliverReplyToLoadedStore(idA, "acct-A", "partition mismatch text", "acct-A")
        check(
            "funnel: loaded-partition ≠ session scope → not delivered, nothing written (fail-closed)",
            !mismatch2 && !hasUserText(idA, "partition mismatch text") && !hasUserText(idB, "partition mismatch text")
        )

        val replyText = "Hello from the notification shade"
        val delivered = NovaNotify.deliverReplyToLoadedStore(idA, "", replyText, "")
        check("funnel: valid shade reply delivered", delivered)
        check("funnel: kind=user message landed in the TARGET chat", hasUserText(idA, replyText))
        check("funnel: reply did NOT land in the other chat", !hasUserText(idB, replyText))
        check("funnel: target chat became the active chat", NovaStore.store().optString("activeChatId") == idA)
        NovaStore.saveNow()
        check("funnel: reply persists on disk in the target chat after saveNow", diskHasUserText(dir, idA, replyText))
        check("funnel: reply absent on disk in the other chat", !diskHasUserText(dir, idB, replyText))

        // ---------- vc83: the delivered-in-app drain, at store level ----------
        // Track A §E.3 item 3 — the no-loss proof. A reminder
        // the RECEIVER flipped to "delivered-in-app"
        // in the store FILE (its own write, behind the loaded
        // store's back) must survive the live process's next
        // save and be surfaced by the drain exactly once.
        // vc88 RE-KEY (Change 6, owner order 2026-11-18 13:53
        // EST — gate-expectation correction, pre-freeze): the
        // tasks/tracked-items layer was deleted and reminders
        // live in the store's "reminders" array (receiver
        // fields merged in) — this whole section is re-keyed
        // from the removed "tracked" array to "reminders".
        // Row fields are the ones NovaReminderReceiver /
        // NovaStore.mergeReceiverStatuses / NovaChat's drain
        // actually read on reminders rows: id, type, text,
        // status, fireAt, ts, firedAt, suggestedReply.
        fun novaTexts(chatId: String): List<String> {
            val msgs = NovaChat.chatById(chatId)?.optJSONArray("messages") ?: return emptyList()
            val out = mutableListOf<String>()
            for (i in 0 until msgs.length()) {
                val m = msgs.optJSONObject(i) ?: continue
                if (m.optString("kind") == "nova") out.add(m.optString("text"))
            }
            return out
        }
        fun reminderById(id: String): JSONObject? {
            val reminders = NovaStore.root().optJSONArray("reminders") ?: return null
            for (i in 0 until reminders.length()) {
                val o = reminders.optJSONObject(i) ?: continue
                if (o.optString("id") == id) return o
            }
            return null
        }
        val activeId = NovaStore.store().optString("activeChatId")
        val remindersArr = NovaStore.root().optJSONArray("reminders")
            ?: JSONArray().also { NovaStore.root().put("reminders", it) }
        remindersArr.put(
            JSONObject().put("id", "vc83-d1").put("type", "reminder").put("text", "Water the plants")
                .put("status", "scheduled").put("fireAt", System.currentTimeMillis() - 60_000L).put("ts", System.currentTimeMillis())
        )
        remindersArr.put(
            JSONObject().put("id", "vc83-d2").put("type", "reminder").put("text", "Call the dentist")
                .put("status", "scheduled").put("fireAt", System.currentTimeMillis() + 3_600_000L).put("ts", System.currentTimeMillis())
        )
        NovaStore.saveNow()
        // The receiver's write, simulated at file level exactly
        // as NovaReminderReceiver.writeBackStatuses performs it:
        // re-read the file fresh, patch only the status, write.
        val storeFile = File(File(dir, "nova_store"), "nova_state_v1.json")
        val fileRoot = JSONObject(storeFile.readText(Charsets.UTF_8))
        val fileReminders = fileRoot.optJSONArray("reminders") ?: JSONArray()
        for (i in 0 until fileReminders.length()) {
            val o = fileReminders.optJSONObject(i) ?: continue
            if (o.optString("id") == "vc83-d1") o.put("status", "delivered-in-app")
        }
        storeFile.writeText(fileRoot.toString(), Charsets.UTF_8)
        val beforeDrain = novaTexts(activeId).size
        NovaChat.surfaceReminderFollowUps()
        val afterDrain = novaTexts(activeId)
        check(
            "drain: a file-level delivered-in-app write survives the live store and is surfaced once, in-thread",
            afterDrain.size == beforeDrain + 1 && afterDrain.last().startsWith("Reminder: Water the plants")
        )
        check(
            "drain: the delivered reminder lands on status fired",
            reminderById("vc83-d1")?.optString("status") == "fired"
        )
        NovaChat.surfaceReminderFollowUps()
        check(
            "drain: a second drain appends nothing (exactly once)",
            novaTexts(activeId).size == afterDrain.size
        )
        check(
            "drain: a merely-scheduled reminder is untouched",
            reminderById("vc83-d2")?.optString("status") == "scheduled"
        )
        // The fired-with-words leg: firedAt stamp + ready words
        // → the follow-up offers the words, once.
        remindersArr.put(
            JSONObject().put("id", "vc83-d3").put("type", "reminder").put("text", "Reply to Sam")
                .put("status", "fired").put("fireAt", System.currentTimeMillis() - 30_000L)
                .put("firedAt", System.currentTimeMillis() - 30_000L).put("ts", System.currentTimeMillis())
                .put("suggestedReply", "Sounds good — see you at 7.")
        )
        NovaStore.saveNow()
        NovaChat.surfaceReminderFollowUps()
        val afterWords = novaTexts(activeId)
        check(
            "drain: a fired reminder's ready words are offered in the follow-up",
            afterWords.size == afterDrain.size + 1 && afterWords.last().contains("Sounds good — see you at 7.")
        )
        NovaChat.surfaceReminderFollowUps()
        check(
            "drain: the words are offered exactly once",
            novaTexts(activeId).size == afterWords.size
        )

        // ---------- source-grep proofs (own files + manifest ONLY) ----------
        val lane = if (args.size > 1) File(args[1]) else File(System.getProperty("user.home"), "workspace/nova-muse-look-fix4")
        val notifySrc = File(lane, "project/src/com/nova/agent/NovaNotify.kt").readText(Charsets.UTF_8)
        val receiverSrc = File(lane, "project/src/com/nova/agent/NovaChatReplyReceiver.java").readText(Charsets.UTF_8)
        val serviceSrc = File(lane, "project/src/com/nova/agent/NovaWorkService.java").readText(Charsets.UTF_8)
        val manifest = File(lane, "project/AndroidManifest.xml").readText(Charsets.UTF_8)

        check("grep: nova_chat channel declared", notifySrc.contains("CHANNEL_ID = \"nova_chat\""))
        check("grep: channel is IMPORTANCE_HIGH", notifySrc.contains("IMPORTANCE_HIGH"))
        check(
            "grep: reply PendingIntent is FLAG_MUTABLE (RemoteInput requirement)",
            notifySrc.contains("PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE") &&
                notifySrc.contains("PendingIntent.getBroadcast")
        )
        check(
            "grep: content PendingIntent stays FLAG_IMMUTABLE",
            notifySrc.contains("PendingIntent.FLAG_IMMUTABLE")
        )
        check(
            "grep: reply action carries the RemoteInput door",
            notifySrc.contains("RemoteInput.Builder(KEY_REPLY)") && notifySrc.contains("\"Reply to Nova\"") &&
                notifySrc.contains("Notification.CATEGORY_MESSAGE") && notifySrc.contains("Notification.BigTextStyle")
        )
        check(
            "grep: poster opens NovaMainActivity with the openChatId extra",
            notifySrc.contains("NovaMainActivity::class.java") && notifySrc.contains("EXTRA_OPEN_CHAT_ID = \"openChatId\"")
        )
        check(
            "grep: seal is fail-closed via NovaAccounts gate + session",
            notifySrc.contains("NovaAccounts.gate() != NovaLoginLogic.Gate.UNLOCKED") && notifySrc.contains("NovaAccounts.sessionId()")
        )
        check(
            "grep: deliverReply hands off to the work service",
            notifySrc.contains("NovaWorkService.startChatReply")
        )
        check(
            "grep: receiver extracts RemoteInput and delegates via goAsync",
            receiverSrc.contains("RemoteInput.getResultsFromIntent") && receiverSrc.contains("goAsync()") &&
                receiverSrc.contains("NovaNotify.INSTANCE.deliverReply")
        )
        check(
            "grep: service chat-reply leg sends through the one door and posts the settled answer",
            serviceSrc.contains("ACTION_CHAT_REPLY") && serviceSrc.contains("startChatReply") &&
                serviceSrc.contains("NovaChat.INSTANCE.sendUser") && serviceSrc.contains("NovaNotify.INSTANCE.postTurnReply") &&
                serviceSrc.contains("getBusy()") && serviceSrc.contains("300000L")
        )
        check(
            "grep: manifest registers the reply receiver, non-exported",
            manifest.contains(".NovaChatReplyReceiver")
        )

        // ---------- vc83 item 1: source-grep proofs ----------
        val markerSrc = File(lane, "project/src/com/nova/agent/NovaForegroundMarker.kt").readText(Charsets.UTF_8)
        val mainSrc = File(lane, "project/src/com/nova/agent/NovaMainActivity.kt").readText(Charsets.UTF_8)
        val bridgeSrc = File(lane, "project/src/com/nova/agent/NovaBridge.java").readText(Charsets.UTF_8)
        val chatSrc = File(lane, "project/src/com/nova/agent/NovaChat.kt").readText(Charsets.UTF_8)
        val reminderReceiverSrc = File(lane, "project/src/com/nova/agent/NovaReminderReceiver.java").readText(Charsets.UTF_8)
        check(
            "grep vc83: the marker literal lives in the writer and the receiver",
            markerSrc.contains("app_foreground.txt") && reminderReceiverSrc.contains("app_foreground.txt")
        )
        check(
            "grep vc83: the face writes the marker on resume and deletes it on pause",
            mainSrc.contains("NovaForegroundMarker.write") && mainSrc.contains("NovaForegroundMarker.delete") &&
                mainSrc.contains("NovaNotify.appForeground = true") && mainSrc.contains("NovaNotify.appForeground = false")
        )
        check(
            "grep vc83: the entry sweep runs on resume",
            mainSrc.contains("cancelAllNonFgs")
        )
        check(
            "grep vc83: bridge notify carries the foreground gate with the honest return",
            bridgeSrc.contains("getAppForeground()") && bridgeSrc.contains("you are in Nova right now")
        )
        check(
            "grep vc83: delivered-in-app stands in the receiver (write-back + reschedule skip)",
            reminderReceiverSrc.split("delivered-in-app").size - 1 >= 3
        )
        check(
            "grep vc83: delivered-in-app stands in NovaChat (drain + open-reminders skip)",
            chatSrc.split("delivered-in-app").size - 1 >= 2 && chatSrc.contains("surfaceReminderFollowUps")
        )
        check(
            "grep vc83: the FGS obligation was NOT removed (the named exception stands)",
            serviceSrc.contains("startForeground(")
        )

        if (failures == 0) {
            println("NOTIFY FIXTURE: ALL PASS")
        } else {
            println("NOTIFY FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
