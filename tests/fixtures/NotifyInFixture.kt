package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * NotifyInFixture — host proof for G22 (vc60/v15.2.3), INBOUND
 * notifications ("she gets all notifications from any app"),
 * the parts the harness can honestly reach:
 *  - the access truth + honest wording (pure:
 *    NovaNotificationListener.accessGranted / accessStatusText) —
 *    granted names what she receives, not-granted says NOT
 *    granted and never claims access;
 *  - the retention seal (pure: shouldRetain) — fail-closed:
 *    no loaded store, no session, or a partition that is not
 *    the session's own all retain NOTHING;
 *  - the capture rules (pure: recordJson / captureInto /
 *    markRemoved over a JSONArray) — add, dedupe-update in
 *    place, skip own-package / group-summary / empty, the
 *    INBOX_CAP trim, removal marking;
 *  - the "what did I miss" digest (pure: NovaContext
 *    .notifDigest) — window, newest-first, item cap with an
 *    honest "and N more", gone marking, char bounds, empty
 *    record → no block at all;
 *  - the store level: captures folded into the store root's
 *    `notifInbox` survive saveNow() on disk (the account
 *    partition file) and the digest reads back from the disk
 *    copy;
 *  - G22-RELAY (owner refinement, 2026-11-16 12:31 EST): the
 *    `relayed` flag (false at capture, preserved by re-post
 *    updates — NovaNotificationListener.isRelayPending /
 *    markRelayed), the relay composer in her voice (pure:
 *    NovaContext.relayCompose — frame + attribution per item,
 *    never the raw title+text concatenation, derivable
 *    meaning framing only, ≤8 spoken + counted remainder,
 *    gone excluded, empty/all-told → null), and source greps
 *    for the single chat door (NovaChat
 *    .relayPendingNotifications + its sendUser call). The
 *    door's live legs (accessGrantedNow against a real
 *    Context, appendMessage into a live thread) are NOT
 *    host-runnable, same limit as the capture path above;
 *  - source-grep proofs over THIS TRACK'S OWN files + the
 *    manifest only.
 *
 * HONEST LIMIT, stated plainly: the live capture path
 * (onNotificationPosted on a real phone, the system grant
 * flow, the cold-process seal via the SecureKeyStore vault)
 * is NOT host-runnable — android.jar host stubs cannot bind
 * a NotificationListenerService or read the vault. The pure
 * decision layer + the store seam below are the deepest
 * reachable proofs; the live grant + first captured
 * notification on his phone is the device gate, named in
 * work/track-g22.md and never claimed here.
 *
 * Usage: NotifyInFixture <tempdir> [laneRoot]
 */
object NotifyInFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun rec(
        pkg: String, app: String, key: String, title: String, text: String,
        whenTs: Long, group: Boolean = false
    ): JSONObject = NovaNotificationListener.recordJson(
        pkg, app, key, title, text, whenTs, "", true, true, group, whenTs
    )

    @JvmStatic
    fun main(args: Array<String>) {
        val now = 1_700_000_000_000L
        val hour = 3_600_000L

        // ---------- access truth + honest wording ----------
        check("access: connected → granted", NovaNotificationListener.accessGranted(true, false))
        check("access: in enabled list → granted", NovaNotificationListener.accessGranted(false, true))
        check("access: both → granted", NovaNotificationListener.accessGranted(true, true))
        check("access: neither → NOT granted", !NovaNotificationListener.accessGranted(false, false))
        val grantedText = NovaNotificationListener.accessStatusText(true)
        val deniedText = NovaNotificationListener.accessStatusText(false)
        check(
            "access wording: granted names the capture",
            grantedText.contains("is on") && grantedText.contains("every app")
        )
        check(
            "access wording: not granted is honest and offers the fix, never claims access",
            deniedText.contains("NOT granted") && deniedText.contains("cannot receive") && deniedText != grantedText
        )

        // ---------- retention seal (fail-closed) ----------
        check("seal: loaded + session == scope → retain", NovaNotificationListener.shouldRetain(true, "acct-A", "acct-A"))
        check("seal: store not loaded → retain nothing", !NovaNotificationListener.shouldRetain(false, "acct-A", "acct-A"))
        check("seal: signed out (no session) → retain nothing", !NovaNotificationListener.shouldRetain(true, "", "acct-A"))
        check("seal: another account's partition loaded → retain nothing", !NovaNotificationListener.shouldRetain(true, "acct-A", "acct-B"))
        check("seal: legacy unscoped store under a session → retain nothing", !NovaNotificationListener.shouldRetain(true, "acct-A", ""))

        // ---------- dedupe key ----------
        check(
            "dedupeKey: shade key wins when present",
            NovaNotificationListener.dedupeKey("com.example", "0|com.example|42", 99L) == "0|com.example|42"
        )
        check(
            "dedupeKey: falls back to pkg|when",
            NovaNotificationListener.dedupeKey("com.example", "", 99L) == "com.example|99"
        )

        // ---------- capture rules ----------
        val inbox = JSONArray()
        check(
            "capture: first post is added",
            NovaNotificationListener.captureInto(inbox, rec("com.chat", "Chat", "k1", "Mum", "Running late", now)) == "added" &&
                inbox.length() == 1
        )
        check(
            "capture: re-post of the same key updates in place, never duplicates",
            NovaNotificationListener.captureInto(inbox, rec("com.chat", "Chat", "k1", "Mum", "Running very late", now + 1000)) == "updated" &&
                inbox.length() == 1 && inbox.optJSONObject(0)?.optString("text") == "Running very late"
        )
        check(
            "capture: Nova's own package is skipped (her outbound is not inbound)",
            NovaNotificationListener.captureInto(inbox, rec(NovaNotificationListener.OWN_PACKAGE, "Nova", "k9", "Nova", "reply", now)) == "skipped-own" &&
                inbox.length() == 1
        )
        check(
            "capture: a group summary is skipped (children capture individually)",
            NovaNotificationListener.captureInto(inbox, rec("com.chat", "Chat", "k2", "3 messages", "", now, group = true)) == "skipped-group" &&
                inbox.length() == 1
        )
        check(
            "capture: no title and no text is skipped (nothing readable was said)",
            NovaNotificationListener.captureInto(inbox, rec("com.x", "X", "k3", "", "", now)) == "skipped-empty" &&
                inbox.length() == 1
        )
        val big = JSONArray()
        for (i in 0 until NovaNotificationListener.INBOX_CAP + 5) {
            NovaNotificationListener.captureInto(big, rec("com.a$i", "A$i", "key$i", "T$i", "body", now + i))
        }
        check(
            "capture: the record trims to INBOX_CAP, oldest dropped first",
            big.length() == NovaNotificationListener.INBOX_CAP &&
                big.optJSONObject(0)?.optString("dkey") == "key5"
        )
        check(
            "capture: removal marks the entry gone, unknown keys mark nothing",
            NovaNotificationListener.markRemoved(inbox, "k1") &&
                inbox.optJSONObject(0)?.optBoolean("gone") == true &&
                !NovaNotificationListener.markRemoved(inbox, "no-such-key")
        )

        // ---------- digest: "what did I miss" ----------
        check("digest: no record → no block", NovaContext.notifDigest(null, now).isEmpty())
        check("digest: empty record → no block", NovaContext.notifDigest(JSONArray(), now).isEmpty())
        val stale = JSONArray()
        NovaNotificationListener.captureInto(stale, rec("com.old", "Old", "o1", "Ancient", "two days old", now - 48 * hour))
        check("digest: everything outside the 24h window → no block", NovaContext.notifDigest(stale, now).isEmpty())

        val ten = JSONArray()
        for (i in 0 until 10) {
            NovaNotificationListener.captureInto(ten, rec("com.app$i", "App$i", "d$i", "Title$i", "text $i", now - (10 - i) * hour))
        }
        val digest = NovaContext.notifDigest(ten, now)
        val namedLines = digest.split("\n").count { it.startsWith("- ") }
        check("digest: header counts all in-window captures", digest.startsWith("10 notifications captured"))
        check("digest: at most NOTIF_MAX_ITEMS are named", namedLines == NovaContext.NOTIF_MAX_ITEMS)
        check("digest: the overflow is counted honestly, never dropped silently", digest.contains("and 2 more"))
        check(
            "digest: newest first",
            digest.indexOf("App9") in 0 until digest.indexOf("App8")
        )
        val one = JSONArray()
        NovaNotificationListener.captureInto(one, rec("com.solo", "Solo", "s1", "Hi", "there", now - hour))
        check(
            "digest: singular header for one capture",
            NovaContext.notifDigest(one, now).startsWith("1 notification captured")
        )
        val goneArr = JSONArray()
        NovaNotificationListener.captureInto(goneArr, rec("com.g", "Gone", "g1", "Was here", "briefly", now - hour))
        NovaNotificationListener.markRemoved(goneArr, "g1")
        check(
            "digest: a gone entry is still named — he missed it either way — and marked",
            NovaContext.notifDigest(goneArr, now).contains("(gone)")
        )
        val huge = JSONArray()
        NovaNotificationListener.captureInto(huge, rec("com.big", "Big", "b1", "T", "x".repeat(5000), now - hour))
        check(
            "digest: a huge notification stays inside the char bounds",
            NovaContext.notifDigest(huge, now).length <= NovaContext.NOTIF_DIGEST_CAP + 1
        )

        // ---------- G22-RELAY: relayed flag + composer + told-once ----------
        check(
            "relay: a fresh capture record starts unrelayed",
            rec("com.chat", "Chat", "rx", "Mum", "Hi", now).let {
                it.has("relayed") && !it.optBoolean("relayed")
            }
        )
        check("relay: no record → nothing to say", NovaContext.relayCompose(null, now) == null)
        check("relay: empty record → nothing to say", NovaContext.relayCompose(JSONArray(), now) == null)

        val relay = JSONArray()
        NovaNotificationListener.captureInto(relay, rec("com.chat", "Chat", "r1", "Mum", "Running late", now - hour))
        NovaNotificationListener.captureInto(relay, rec("com.chat", "Chat", "r2", "Dad", "Call when you can", now - 30 * 60_000L))
        NovaNotificationListener.captureInto(relay, rec("com.mail", "Mail", "r3", "Receipt", "Your order shipped", now - 5 * 60_000L))
        val composed = NovaContext.relayCompose(relay, now)
        check("relay: pending records compose ONE message", composed != null)
        val spoken = (composed ?: "").split("\n").filter { it.startsWith("- ") }
        check(
            "relay: her framing opens the message (not a system dump)",
            (composed ?: "").startsWith("Real quick —") && (composed ?: "").contains("haven't told you yet")
        )
        check("relay: all three pending records are spoken", spoken.size == 3)
        check(
            "relay: each spoken line is HER sentence — frame + attribution, never the raw title+text",
            spoken.isNotEmpty() && spoken.all { it.startsWith("- Heads up — from ") } &&
                spoken.none { line ->
                    line == "MumRunning late" || line == "Mum — Running late" || line == "Mum: Running late" ||
                        line == "Chat — Mum: Running late" || line.removePrefix("- ") == "Mum — Running late"
                } &&
                spoken[0].contains("Chat") && spoken[0].contains("Running late")
        )
        check(
            "relay: content from every sender is carried",
            (composed ?: "").contains("Call when you can") && (composed ?: "").contains("Your order shipped")
        )
        check(
            // vc140 (A4) RE-PIN (owner order 2026-11-21): the
            // tail phrase is now the plain form; the banned
            // phrase is pinned ABSENT below.
            "relay: meaning framing is derivable only — age, same-app batch count, still in his notifications",
            (composed ?: "").contains("1 hour ago") && (composed ?: "").contains("one of 2 from Chat") &&
                (composed ?: "").contains("still in your notifications")
        )
        check(
            "relay: the banned shade phrase never appears (vc140 A4)",
            !(composed ?: "").contains("still standing in your shade")
        )
        check(
            "relay: oldest first",
            (composed ?: "").indexOf("Running late") in 0 until (composed ?: "").indexOf("Call when you can") &&
                (composed ?: "").indexOf("Call when you can") < (composed ?: "").indexOf("Your order shipped")
        )
        check(
            "relay: told-once — marking marks exactly the pending set, then there is nothing to say",
            NovaNotificationListener.markRelayed(relay) == 3 &&
                relay.optJSONObject(0)?.optBoolean("relayed") == true &&
                NovaContext.relayCompose(relay, now) == null &&
                NovaNotificationListener.markRelayed(relay) == 0
        )
        check(
            "relay: a re-post update does NOT un-relay (not a new telling)",
            NovaNotificationListener.captureInto(relay, rec("com.chat", "Chat", "r1", "Mum", "Running very late", now)) == "updated" &&
                relay.optJSONObject(0)?.optBoolean("relayed") == true &&
                relay.optJSONObject(0)?.optString("text") == "Running very late" &&
                NovaContext.relayCompose(relay, now) == null
        )

        val many = JSONArray()
        for (i in 0 until 12) {
            NovaNotificationListener.captureInto(many, rec("com.app$i", "App$i", "cap$i", "Title$i", "body $i", now - (12 - i) * 60_000L))
        }
        val manyComposed = NovaContext.relayCompose(many, now) ?: ""
        val manySpoken = manyComposed.split("\n").filter { it.startsWith("- ") }
        check(
            "relay: caps — 12 records → at most RELAY_MAX_ITEMS spoken",
            manySpoken.size == NovaContext.RELAY_MAX_ITEMS && manySpoken.size <= 8
        )
        check(
            "relay: caps — the remainder is counted in one closing line, not dropped silently",
            manyComposed.contains("Plus 4 more")
        )
        check(
            "relay: caps — spoken+counted are all marked together (12), then silence",
            NovaNotificationListener.markRelayed(many) == 12 && NovaContext.relayCompose(many, now) == null
        )

        val goneRelay = JSONArray()
        NovaNotificationListener.captureInto(goneRelay, rec("com.stay", "Stay", "gr1", "StillHere", "waiting", now - hour))
        NovaNotificationListener.captureInto(goneRelay, rec("com.was", "Was", "gr2", "WasHere", "briefly", now - hour))
        NovaNotificationListener.markRemoved(goneRelay, "gr2")
        val goneComposed = NovaContext.relayCompose(goneRelay, now) ?: ""
        check(
            "relay: gone records are excluded from the telling",
            goneComposed.contains("StillHere") && !goneComposed.contains("WasHere")
        )
        check(
            "relay: marking never marks a gone record (it was not told)",
            NovaNotificationListener.markRelayed(goneRelay) == 1 &&
                goneRelay.optJSONObject(1)?.optBoolean("relayed") == false
        )
        val goneOnly = JSONArray()
        NovaNotificationListener.captureInto(goneOnly, rec("com.was", "Was", "go1", "WasHere", "briefly", now - hour))
        NovaNotificationListener.markRemoved(goneOnly, "go1")
        check("relay: only gone records → nothing to say", NovaContext.relayCompose(goneOnly, now) == null)

        val hugeRelay = JSONArray()
        NovaNotificationListener.captureInto(hugeRelay, rec("com.big", "Big", "hr1", "T", "x".repeat(5000), now - hour))
        val hugeComposed = NovaContext.relayCompose(hugeRelay, now) ?: ""
        val hugeLine = hugeComposed.split("\n").firstOrNull { it.startsWith("- ") } ?: ""
        check(
            "relay: a huge notification stays inside the per-line cap",
            hugeLine.length <= NovaContext.RELAY_LINE_CAP + 1
        )

        // ---------- G22-RELAY vc83: the PLAIN relay (boundary) ----------
        // vc83 (owner boundary, 2026-11-18) STRUCK the J7R
        // assistant-read closing this section used to pin: the
        // relay now ends after the items (or the counted
        // remainder line) and suggests NOTHING — who it's from,
        // how long ago, what it says. The offer, with the
        // actual words, is her separate assistant work.
        // GATE-EXPECTATION CORRECTION of record: owner boundary
        // vc83 item 5 (2026-11-18), listed in FENCE-RECORD-VC83.
        val closeBatch = JSONArray()
        NovaNotificationListener.captureInto(closeBatch, rec("com.chat", "Chat", "c1", "Mum", "Running late", now - hour))
        NovaNotificationListener.captureInto(closeBatch, rec("com.chat", "Chat", "c2", "Dad", "Call when you can", now - 30 * 60_000L))
        NovaNotificationListener.captureInto(closeBatch, rec("com.mail", "Mail", "c3", "Receipt", "Your order shipped", now - 5 * 60_000L))
        val closeComposed = NovaContext.relayCompose(closeBatch, now) ?: ""
        val closeLines = closeComposed.split("\n")
        check(
            "relay(vc83): the telling ends with the items — header + items, no closing line",
            closeLines.size == 4 && closeLines.last().startsWith("- ")
        )
        check(
            "relay(vc83): no offer anywhere in the relay (no 'say the word', no standing-count closing)",
            !closeComposed.contains("say the word") && !closeComposed.contains("standing in your shade —")
        )
        check(
            "relay(vc83): caps case — the counted remainder line is the LAST line, byte-identical, spoken count unchanged",
            manyComposed.contains("\nPlus 4 more on top of that — they're saved in your captured record in the Notifications view, and I'm counting them told here so I don't run them back to you twice.") &&
                manyComposed.split("\n").filter { it.startsWith("- ") }.size == NovaContext.RELAY_MAX_ITEMS &&
                manyComposed.split("\n").last().startsWith("Plus 4 more on top of that")
        )
        val soloBatch = JSONArray()
        NovaNotificationListener.captureInto(soloBatch, rec("com.chat", "Chat", "s9", "Mum", "Running late", now - hour))
        val soloComposed = NovaContext.relayCompose(soloBatch, now) ?: ""
        check(
            "relay(vc83): a singular batch is header + one item, nothing after",
            soloComposed.split("\n").size == 2 && soloComposed.split("\n").last().startsWith("- ")
        )
        check(
            "relay(vc83): plain telling changes nothing about told-once — mark the batch and the composer is silent",
            NovaNotificationListener.markRelayed(closeBatch) == 3 && NovaContext.relayCompose(closeBatch, now) == null
        )
        // The relay never reads the reminder-side words: a
        // notification record carrying suggestion-shaped keys
        // composes byte-identically to the same record without
        // them, and none of their content leaks into the text.
        val plainBatch = JSONArray()
        NovaNotificationListener.captureInto(plainBatch, rec("com.chat", "Chat", "p1", "Mum", "Running late", now - hour))
        val loadedBatch = JSONArray()
        NovaNotificationListener.captureInto(loadedBatch, rec("com.chat", "Chat", "p1", "Mum", "Running late", now - hour))
        loadedBatch.optJSONObject(0)?.put("suggestedReply", "ZZZ-WORDS-MARKER")
        loadedBatch.optJSONObject(0)?.put("suggestion", "ZZZ-SUGGESTION-MARKER")
        check(
            "relay(vc83): suggestion-shaped keys on a record change nothing and leak nothing",
            NovaContext.relayCompose(loadedBatch, now) == NovaContext.relayCompose(plainBatch, now) &&
                !(NovaContext.relayCompose(loadedBatch, now) ?: "").contains("ZZZ-")
        )

        // ---------- G22 whole-phone scope (owner, 2026-11-16 12:38 EST) ----------
        // "ALL messages from the WHOLE phone" — no app-class or
        // package narrowing in capture → relay → digest. Every
        // package below must be ADDED at capture and SPOKEN at
        // relay: messaging (Messenger / WhatsApp / SMS), social
        // (Instagram), NON-messaging (Gmail, Phone/calls,
        // Google Play) and a system notification (Android
        // System) alike.
        val whole = JSONArray()
        val wholePkgs = listOf(
            Triple("com.facebook.orca", "Messenger", "orca1"),
            Triple("com.whatsapp", "WhatsApp", "wa1"),
            Triple("com.instagram.android", "Instagram", "ig1"),
            Triple("com.google.android.gm", "Gmail", "gm1"),
            Triple("com.google.android.apps.messaging", "Messages", "sms1"),
            Triple("com.google.android.dialer", "Phone", "call1"),
            Triple("com.android.vending", "Google Play", "play1"),
            Triple("android", "Android System", "sys1")
        )
        var wholeTitles = listOf("Ana", "Ben", "cora.jpg", "Your receipt", "Sam", "Missed call", "Update available", "Software update ready")
        var wholeTexts = listOf("on my way", "sent a photo", "liked your post", "Your order receipt is here", "Running late", "From an unknown number", "3 apps have updates", "A system update is ready to install")
        var allAdded = true
        for ((idx, p) in wholePkgs.withIndex()) {
            val outcome = NovaNotificationListener.captureInto(
                whole, rec(p.first, p.second, p.third, wholeTitles[idx], wholeTexts[idx], now - (8 - idx) * 60_000L)
            )
            if (outcome != "added") allAdded = false
        }
        check("scope: every app class is captured — messaging, social, Gmail, calls, Play, system (no narrowing)", allAdded && whole.length() == 8)
        val wholeComposed = NovaContext.relayCompose(whole, now) ?: ""
        check(
            "scope: the relay speaks non-messaging items too — Gmail, Phone and the system update are told",
            wholeComposed.contains("from Gmail") && wholeComposed.contains("Your order receipt is here") &&
                wholeComposed.contains("from Phone") && wholeComposed.contains("Missed call") &&
                wholeComposed.contains("from Android System") && wholeComposed.contains("Software update ready")
        )
        check(
            "scope: the relay speaks the messaging/social items in the same telling",
            wholeComposed.contains("from Messenger") && wholeComposed.contains("from WhatsApp") &&
                wholeComposed.contains("from Instagram") && wholeComposed.contains("from Messages")
        )
        check(
            "scope: the digest names the whole phone too (Gmail + system, not just messaging)",
            NovaContext.notifDigest(whole, now).contains("Gmail") &&
                NovaContext.notifDigest(whole, now).contains("Android System")
        )
        // ---------- store level: the partition file holds the record ----------
        val dir = File(args[0])
        dir.mkdirs()
        File(dir, "nova_store").mkdirs()
        NovaStore.init(dir)
        val storeInbox = JSONArray()
        NovaStore.store().put(NovaNotificationListener.INBOX_KEY, storeInbox)
        NovaNotificationListener.captureInto(storeInbox, rec("com.mail", "Mail", "m1", "Receipt", "Your order shipped", now - hour))
        NovaStore.saveNow()
        val diskFile = File(File(dir, "nova_store"), "nova_state_v1.json")
        check("store: the store file exists after saveNow", diskFile.exists())
        val diskRoot = JSONObject(diskFile.readText(Charsets.UTF_8))
        val diskInbox = diskRoot.optJSONArray(NovaNotificationListener.INBOX_KEY)
        check(
            "store: the captured record persisted in the partition file",
            diskInbox != null && diskInbox.length() == 1 && diskInbox.optJSONObject(0)?.optString("app") == "Mail"
        )
        check(
            "store: the digest reads back from the disk copy",
            NovaContext.notifDigest(diskInbox, now).contains("Mail")
        )

        // ---------- source-grep proofs (own files + manifest ONLY) ----------
        val lane = if (args.size > 1) File(args[1]) else File(System.getProperty("user.home"), "workspace/nova-muse-look-fix4")
        val listenerSrc = File(lane, "project/src/com/nova/agent/NovaNotificationListener.java").readText(Charsets.UTF_8)
        val contextSrc = File(lane, "project/src/com/nova/agent/NovaContext.kt").readText(Charsets.UTF_8)
        val screensSrc = File(lane, "project/src/com/nova/agent/NovaScreens.kt").readText(Charsets.UTF_8)
        val settings2Src = File(lane, "project/src/com/nova/agent/NovaSettings2.kt").readText(Charsets.UTF_8)
        val manifest = File(lane, "project/AndroidManifest.xml").readText(Charsets.UTF_8)

        check(
            "grep: listener captures on post and marks on removal",
            listenerSrc.contains("capturePosted(sbn)") && listenerSrc.contains("captureRemoved(sbn)")
        )
        check(
            "grep: capture writes the store record + one journal line per ADD",
            listenerSrc.contains("INBOX_KEY = \"notifInbox\"") && listenerSrc.contains("\"notify-in\"") &&
                listenerSrc.contains("NovaStore.INSTANCE.saveSoon()")
        )
        check(
            "grep: granted read is the connected state + enabled-listener packages",
            listenerSrc.contains("NotificationManagerCompat.getEnabledListenerPackages")
        )
        check(
            "grep: the seal is gate + session against the loaded scope",
            listenerSrc.contains("NovaLoginLogic.Gate.UNLOCKED") && listenerSrc.contains("shouldRetain")
        )
        check(
            "grep: context folds the bounded digest into the system prompt",
            contextSrc.contains("notifDigest") && contextSrc.contains("NovaNotificationListener.INBOX_KEY")
        )
        check(
            // vc73 Amendment 12 re-point (W10): the Notifications Settings
            // page died with Settings; the inbox surface (NovaScreens
            // notificationsInbox) now carries the access row itself.
            "grep: the inbox access row asks at the exact Android page with the honest wording",
            screensSrc.contains("ACTION_NOTIFICATION_LISTENER_SETTINGS") && screensSrc.contains("accessStatusText")
        )
        check(
            "grep: the Notifications view exists and its dismiss emits a step",
            screensSrc.contains("fun notificationsInbox") && screensSrc.contains("NovaSteps.emit") &&
                screensSrc.contains("NovaNotificationListener.dismiss")
        )
        check(
            "grep: manifest still declares the listener service under its system permission",
            manifest.contains(".NovaNotificationListener") && manifest.contains("BIND_NOTIFICATION_LISTENER_SERVICE")
        )

        // ---------- G22-RELAY source greps (own files + the chat door) ----------
        val chatSrc = File(lane, "project/src/com/nova/agent/NovaChat.kt").readText(Charsets.UTF_8)
        check(
            "grep(relay): records carry the relayed flag, default false at capture",
            listenerSrc.contains("o.put(\"relayed\", false)") && listenerSrc.contains("isRelayPending") &&
                listenerSrc.contains("markRelayed")
        )
        check(
            "grep(relay): the composer lives in NovaContext beside the digest, capped like it",
            contextSrc.contains("fun relayCompose") && contextSrc.contains("RELAY_MAX_ITEMS") &&
                contextSrc.contains("isRelayPending")
        )
        check(
            "grep(scope): no category filter hides anywhere in the capture/relay path (whole-phone remit)",
            !listenerSrc.contains("CATEGORY_MSG") && !listenerSrc.contains("CATEGORY_CALL") &&
                !contextSrc.contains("CATEGORY_")
        )
        check(
            "grep(relay): one chat door — access-gated, her message, marks + persists, called at sendUser's head",
            chatSrc.contains("fun relayPendingNotifications()") && chatSrc.contains("accessGrantedNow") &&
                chatSrc.contains("appendMessage(\"nova\", composed)") && chatSrc.contains("NovaNotificationListener.markRelayed") &&
                chatSrc.contains("relayInFlight") && chatSrc.contains("\n        relayPendingNotifications()\n")
        )

        if (failures == 0) {
            println("NOTIFY-IN FIXTURE: ALL PASS")
        } else {
            println("NOTIFY-IN FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
