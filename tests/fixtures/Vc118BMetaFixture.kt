package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * Vc118BMetaFixture — host proof for vc118-B Track C6 (the
 * Meta three: Instagram + Facebook app-driving drivers + the
 * three registration doors; Messenger is registration only —
 * its machinery already ships and is pinned by
 * Vc86MessengerFixture):
 *  (a) both drivers' schema builders produce tools named
 *      `instagram` / `facebook` whose operation enums are
 *      exactly the chartered censuses — Instagram 5 read /
 *      4 write, Facebook 4 read / 4 write — and every write
 *      maps to cap "callsTexts" in the drivers' pure cap
 *      tables (reads map to no cap);
 *  (b) the PURE extraction cores turn recorded-shape
 *      structured reads (the exact FIELD-line shape
 *      NovaAccessibilityService.readScreenStructured returns)
 *      into the right profile / post / DM / feed / comment /
 *      notification rows, detect login and checkpoint walls,
 *      and never invent attribution (DM geometry only);
 *  (c) the three doors' two-state truth tables (installed ×
 *      accessibility → CONNECTED / NOT_CONNECTED) and their
 *      honest status lines, plus the live fail-safe: with no
 *      bridge on the host, every door reads NOT_CONNECTED
 *      with the not-installed line, never an exception;
 *  (d) package resolution: the canonical id wins, a
 *      launcher-label match is the fallback, no match is
 *      null (not installed);
 *  (e) the NovaChatDoors social re-rule, through its pure
 *      seam (NovaSocialDoors): a connected instagram /
 *      facebook / messenger ask FALLS THROUGH (null), a
 *      disconnected one names the Connectors door, and the
 *      Threads refusal survives with corrected wording; a
 *      source pin proves backendNote delegates to the seam
 *      and the old canned line is gone from the shipped file;
 *  (f) executor paths with a null bridge return the honest
 *      named failures — including the write gates: Never
 *      refuses by name before the app is opened, and with the
 *      gate satisfied the absent bridge is still reported
 *      honestly (the fixture writes the approvals store
 *      directly, the Vc86MessengerFixture idiom);
 *  (g) the Meta three hold NO vault slot: NovaVault names no
 *      instagram / facebook / messenger slot.
 *
 * What the host cannot prove (device-only, named in the
 * track report): real Instagram / Facebook layouts, the live
 * tap/type/verify legs, post_create's create flow end to end.
 *
 * Usage: Vc118BMetaFixture <tempdir> <treeRoot>
 */
object Vc118BMetaFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else {
            failures++
            println("FAIL $name")
        }
    }

    private fun field(
        idx: Int, cls: String, editable: Int, clickable: Int,
        label: String, hint: String, text: String, bounds: String
    ): String =
        "FIELD idx=$idx class=$cls editable=$editable clickable=$clickable reserved=none label=\"$label\" hint=\"$hint\" text=\"$text\" bounds=$bounds"

    // ---------- Instagram recorded-shape reads ----------

    private val IG_PROFILE_RAW = listOf(
        "OK: structured screen read",
        field(0, "TextView", 0, 0, "Profile", "", "Profile", "40,40,300,90"),
        field(1, "TextView", 0, 0, "nova_user", "", "nova_user", "40,120,500,180"),
        field(2, "TextView", 0, 0, "posts", "", "120", "60,300,200,350"),
        field(3, "TextView", 0, 0, "followers", "", "1,240", "300,300,480,350"),
        field(4, "TextView", 0, 0, "following", "", "310", "560,300,720,350"),
        field(5, "TextView", 0, 1, "Sunset at the lake", "", "Sunset at the lake", "40,600,340,760"),
        field(6, "TextView", 0, 1, "Studio day one", "", "Studio day one", "380,600,680,760")
    ).joinToString("\n")

    private val IG_POST_RAW = listOf(
        "OK: structured screen read",
        field(0, "TextView", 0, 0, "nova_user", "", "nova_user", "40,100,500,160"),
        field(1, "TextView", 0, 0, "Sunset at the lake with the crew", "", "Sunset at the lake with the crew", "40,300,1000,380"),
        field(2, "TextView", 0, 0, "alice_w", "", "alice_w", "40,500,300,550"),
        field(3, "TextView", 0, 0, "Beautiful shot", "", "Beautiful shot", "320,500,900,550"),
        field(4, "TextView", 0, 0, "bob.k", "", "bob.k", "40,650,300,700"),
        field(5, "TextView", 0, 0, "Love this light", "", "Love this light", "320,650,900,700")
    ).joinToString("\n")

    private val IG_INBOX_RAW = listOf(
        "OK: structured screen read",
        field(0, "TextView", 0, 0, "Messages", "", "Messages", "40,40,300,100"),
        field(1, "TextView", 0, 1, "Alice Smith", "", "Alice Smith", "200,220,620,280"),
        field(2, "TextView", 0, 0, "See you at 7", "", "See you at 7", "200,285,760,335"),
        field(3, "TextView", 0, 0, "9:41 AM", "", "9:41 AM", "900,225,1040,265"),
        field(4, "TextView", 0, 1, "Bob Jones", "", "Bob Jones", "200,380,620,440"),
        field(5, "TextView", 0, 0, "Are we still on?", "", "Are we still on?", "200,445,760,495"),
        field(6, "TextView", 0, 0, "Tue", "", "Tue", "950,385,1040,425")
    ).joinToString("\n")

    private val IG_THREAD_RAW = listOf(
        "OK: structured screen read",
        field(0, "TextView", 0, 0, "Alice Smith", "", "Alice Smith", "300,60,700,120"),
        field(1, "TextView", 0, 0, "Hey, are you coming tonight?", "", "Hey, are you coming tonight?", "40,300,640,380"),
        field(2, "TextView", 0, 0, "Yes, leaving in 10", "", "Yes, leaving in 10", "480,430,1040,510"),
        field(3, "EditText", 1, 1, "Message...", "Message...", "", "40,1300,900,1380")
    ).joinToString("\n")

    private val IG_NOTIF_RAW = listOf(
        "OK: structured screen read",
        field(0, "TextView", 0, 0, "alice_w", "", "alice_w", "40,200,300,250"),
        field(1, "TextView", 0, 0, "liked your post", "", "liked your post", "320,200,900,250"),
        field(2, "TextView", 0, 0, "bob.k", "", "bob.k", "40,360,300,410"),
        field(3, "TextView", 0, 0, "started following you", "", "started following you", "320,360,900,410")
    ).joinToString("\n")

    private val IG_WALL_RAW = listOf(
        "OK: structured screen read",
        field(0, "EditText", 1, 1, "Phone number, username, or email", "", "", "40,300,1000,380"),
        field(1, "EditText", 1, 1, "Password", "", "", "40,420,1000,500")
    ).joinToString("\n")
    private const val IG_WALL_FLAT = "OK: On screen I can see: Instagram | Log in | Password | Forgot password?"

    // ---------- Facebook recorded-shape reads ----------

    private val FB_FEED_RAW = listOf(
        "OK: structured screen read",
        field(0, "TextView", 0, 0, "Search Facebook", "", "Search Facebook", "40,40,900,100"),
        field(1, "TextView", 0, 1, "Alice Smith", "", "Alice Smith", "40,200,500,250"),
        field(2, "TextView", 0, 0, "9:41 AM", "", "9:41 AM", "40,255,300,300"),
        field(3, "TextView", 0, 0, "Morning hike photos are up", "", "Morning hike photos are up", "40,310,1000,390"),
        field(4, "TextView", 0, 1, "City Bakery", "", "City Bakery", "40,460,500,510"),
        field(5, "TextView", 0, 0, "2h", "", "2h", "40,515,200,560"),
        field(6, "TextView", 0, 0, "Fresh sourdough at noon today", "", "Fresh sourdough at noon today", "40,570,1000,650")
    ).joinToString("\n")

    private val FB_POST_RAW = listOf(
        "OK: structured screen read",
        field(0, "TextView", 0, 0, "Alice Smith", "", "Alice Smith", "40,100,500,150"),
        field(1, "TextView", 0, 0, "Morning hike photos are up", "", "Morning hike photos are up", "40,160,1000,240"),
        field(2, "TextView", 0, 0, "Bob Jones", "", "Bob Jones", "40,400,400,450"),
        field(3, "TextView", 0, 0, "Great shots", "", "Great shots", "420,400,1000,450"),
        field(4, "TextView", 0, 0, "Carol Ray", "", "Carol Ray", "40,550,400,600"),
        field(5, "TextView", 0, 0, "Which trail is this", "", "Which trail is this", "420,550,1000,600")
    ).joinToString("\n")

    private val FB_NOTIF_RAW = listOf(
        "OK: structured screen read",
        field(0, "TextView", 0, 0, "Alice Smith", "", "Alice Smith", "40,200,400,250"),
        field(1, "TextView", 0, 0, "commented on your post", "", "commented on your post", "420,200,1000,250"),
        field(2, "TextView", 0, 0, "City Bakery", "", "City Bakery", "40,360,400,410"),
        field(3, "TextView", 0, 0, "posted a new photo", "", "posted a new photo", "420,360,1000,410")
    ).joinToString("\n")

    private val FB_WALL_RAW = listOf(
        "OK: structured screen read",
        field(0, "EditText", 1, 1, "Email or phone", "", "", "40,300,1000,380"),
        field(1, "EditText", 1, 1, "Password", "", "", "40,420,1000,500")
    ).joinToString("\n")
    private const val FB_WALL_FLAT = "OK: On screen I can see: Facebook | Log in | Password | Create new account | Forgot password?"

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        NovaStore.init(dir)
        val treeRoot = File(args[1])

        // ---------- (a) censuses + cap tables + schemas ----------
        check("a.ig-census", NovaInstagram.READ_OPS.size == 5 && NovaInstagram.WRITE_OPS.size == 4 &&
            NovaInstagram.ALL_OPS.size == 9 && NovaInstagram.ALL_OPS.distinct().size == 9)
        check("a.fb-census", NovaFacebook.READ_OPS.size == 4 && NovaFacebook.WRITE_OPS.size == 4 &&
            NovaFacebook.ALL_OPS.size == 8 && NovaFacebook.ALL_OPS.distinct().size == 8)
        check(
            "a.ig-caps",
            NovaInstagram.WRITE_OPS.all { NovaInstagram.CAP_TABLE[it] == "callsTexts" } &&
                NovaInstagram.READ_OPS.all { NovaInstagram.CAP_TABLE[it] == "" } &&
                NovaInstagram.CAP_TABLE.keys == NovaInstagram.ALL_OPS.toSet()
        )
        check(
            "a.fb-caps",
            NovaFacebook.WRITE_OPS.all { NovaFacebook.CAP_TABLE[it] == "callsTexts" } &&
                NovaFacebook.READ_OPS.all { NovaFacebook.CAP_TABLE[it] == "" } &&
                NovaFacebook.CAP_TABLE.keys == NovaFacebook.ALL_OPS.toSet()
        )
        val igOa = NovaInstagram.toolOaInstagram()
        val igFn = igOa.optJSONObject("function")
        val igEnum = igFn?.optJSONObject("parameters")?.optJSONObject("properties")
            ?.optJSONObject("operation")?.optJSONArray("enum")
        val igOps = (0 until (igEnum?.length() ?: 0)).map { igEnum!!.optString(it) }
        check("a.ig-oa-schema", igFn?.optString("name") == "instagram" && igOps == NovaInstagram.ALL_OPS)
        val igG = NovaInstagram.toolGInstagram()
        val igGEnum = igG.optJSONObject("parameters")?.optJSONObject("properties")
            ?.optJSONObject("operation")?.optJSONArray("enum")
        val igGOps = (0 until (igGEnum?.length() ?: 0)).map { igGEnum!!.optString(it) }
        check(
            "a.ig-g-schema",
            igG.optString("name") == "instagram" &&
                igG.optJSONObject("parameters")?.optString("type") == "OBJECT" && igGOps == NovaInstagram.ALL_OPS
        )
        val fbOa = NovaFacebook.toolOaFacebook()
        val fbFn = fbOa.optJSONObject("function")
        val fbEnum = fbFn?.optJSONObject("parameters")?.optJSONObject("properties")
            ?.optJSONObject("operation")?.optJSONArray("enum")
        val fbOps = (0 until (fbEnum?.length() ?: 0)).map { fbEnum!!.optString(it) }
        check("a.fb-oa-schema", fbFn?.optString("name") == "facebook" && fbOps == NovaFacebook.ALL_OPS)
        val fbG = NovaFacebook.toolGFacebook()
        check("a.fb-g-schema", fbG.optString("name") == "facebook" &&
            fbG.optJSONObject("parameters")?.optString("type") == "OBJECT")
        // The §6.6 limits ride the tool descriptions themselves.
        check(
            "a.ig-desc-limits",
            NovaInstagram.INSTAGRAM_TOOL_DESC.contains("foreground only") &&
                NovaInstagram.INSTAGRAM_TOOL_DESC.contains("visible only") &&
                NovaInstagram.INSTAGRAM_TOOL_DESC.contains("login or checkpoint wall is a stop") &&
                NovaInstagram.INSTAGRAM_TOOL_DESC.contains("fragile")
        )
        check(
            "a.fb-desc-limits",
            NovaFacebook.FACEBOOK_TOOL_DESC.contains("foreground only") &&
                NovaFacebook.FACEBOOK_TOOL_DESC.contains("visible only") &&
                NovaFacebook.FACEBOOK_TOOL_DESC.contains("SAMPLE") &&
                NovaFacebook.FACEBOOK_TOOL_DESC.contains("Like only")
        )

        // ---------- (b) pure extraction ----------
        val profile = NovaInstagram.extractProfile(IG_PROFILE_RAW)
        check("b.ig-profile-name", profile.name == "nova_user")
        check(
            "b.ig-profile-counts",
            profile.counts == listOf("posts" to "120", "followers" to "1,240", "following" to "310")
        )
        check("b.ig-profile-posts", profile.posts == listOf("Sunset at the lake", "Studio day one"))
        val post = NovaInstagram.extractPost(IG_POST_RAW)
        check(
            "b.ig-post",
            post.author == "nova_user" && post.caption == "Sunset at the lake with the crew" &&
                post.comments == listOf("alice_w" to "Beautiful shot", "bob.k" to "Love this light")
        )
        val inbox = NovaInstagram.extractDmInbox(IG_INBOX_RAW)
        check(
            "b.ig-dm-inbox",
            inbox.size == 2 && inbox[0].name == "Alice Smith" && inbox[0].snippet == "See you at 7" &&
                inbox[0].timeText == "9:41 AM" && inbox[1].name == "Bob Jones" && inbox[1].timeText == "Tue"
        )
        val thread = NovaInstagram.extractDmThread(IG_THREAD_RAW, "Alice Smith")
        check(
            "b.ig-dm-thread-geometry",
            thread.size == 2 && thread[0].sender == "Alice Smith" && !thread[0].outgoing &&
                thread[1].sender == "You" && thread[1].outgoing && thread[1].text == "Yes, leaving in 10"
        )
        val igNotifs = NovaInstagram.extractNotifications(IG_NOTIF_RAW)
        check(
            "b.ig-notifications",
            igNotifs.size == 2 && igNotifs[0] == "alice_w — liked your post" &&
                igNotifs[1] == "bob.k — started following you"
        )
        check("b.ig-wall-login", NovaInstagram.detectWall(IG_WALL_RAW, IG_WALL_FLAT) == "login wall")
        check(
            "b.ig-wall-checkpoint",
            NovaInstagram.detectWall("", "OK: Facebook asks you to confirm your identity to continue") == "checkpoint wall"
        )
        check("b.ig-wall-none-on-inbox", NovaInstagram.detectWall(IG_INBOX_RAW, "") == null)
        check("b.ig-blocked-empty", NovaInstagram.extractProfile("BLOCKED: no window").posts.isEmpty() &&
            NovaInstagram.extractDmInbox(null).isEmpty())

        val feed = NovaFacebook.extractPosts(FB_FEED_RAW)
        check(
            "b.fb-feed-sample",
            feed.size == 2 && feed[0].author == "Alice Smith" && feed[0].text == "Morning hike photos are up" &&
                feed[0].timeText == "9:41 AM" && feed[1].author == "City Bakery" &&
                feed[1].text == "Fresh sourdough at noon today" && feed[1].timeText == "2h"
        )
        val fbComments = NovaFacebook.extractComments(FB_POST_RAW)
        check(
            "b.fb-post-comments",
            fbComments == listOf("Bob Jones" to "Great shots", "Carol Ray" to "Which trail is this")
        )
        val fbNotifs = NovaFacebook.extractNotifications(FB_NOTIF_RAW)
        check(
            "b.fb-notifications",
            fbNotifs.size == 2 && fbNotifs[0] == "Alice Smith — commented on your post"
        )
        check("b.fb-wall-login", NovaFacebook.detectWall(FB_WALL_RAW, FB_WALL_FLAT) == "login wall")
        check("b.fb-wall-none-on-feed", NovaFacebook.detectWall(FB_FEED_RAW, "") == null)
        check("b.fb-blocked-empty", NovaFacebook.extractPosts("BLOCKED: no window").isEmpty() &&
            NovaFacebook.extractComments(null).isEmpty())

        // ---------- (c) door-state tables + live fail-safe ----------
        for ((label, st, sl) in listOf(
            Triple("instagram", { a: Boolean, b: Boolean -> NovaSettingsInstagram.doorState(a, b) },
                { a: Boolean, b: Boolean -> NovaSettingsInstagram.statusLine(a, b) }),
            Triple("facebook", { a: Boolean, b: Boolean -> NovaSettingsFacebook.doorState(a, b) },
                { a: Boolean, b: Boolean -> NovaSettingsFacebook.statusLine(a, b) }),
            Triple("messenger", { a: Boolean, b: Boolean -> NovaSettingsMessenger.doorState(a, b) },
                { a: Boolean, b: Boolean -> NovaSettingsMessenger.statusLine(a, b) })
        )) {
            check("c.$label-table", st(true, true) == "CONNECTED" && st(true, false) == "NOT_CONNECTED" &&
                st(false, true) == "NOT_CONNECTED" && st(false, false) == "NOT_CONNECTED")
            val appName = label.replaceFirstChar { it.uppercase() }
            check(
                "c.$label-lines",
                sl(true, true) == "Connected — Nova drives $appName in its own app" &&
                    sl(false, true) == "Not connected — $appName is not installed" &&
                    sl(false, false) == "Not connected — $appName is not installed" &&
                    sl(true, false) == "Not connected — accessibility is off; the setup card turns it on"
            )
        }
        check("c.live-failsafe-ig", NovaSettingsInstagram.doorState() == "NOT_CONNECTED" &&
            NovaSettingsInstagram.statusText() == "Not connected — Instagram is not installed")
        check("c.live-failsafe-fb", NovaSettingsFacebook.doorState() == "NOT_CONNECTED" &&
            NovaSettingsFacebook.statusText() == "Not connected — Facebook is not installed")
        check("c.live-failsafe-msgr", NovaSettingsMessenger.doorState() == "NOT_CONNECTED" &&
            NovaSettingsMessenger.statusText() == "Not connected — Messenger is not installed")
        // The card specs carry the chartered steps, in order.
        check(
            "c.card-steps",
            NovaSettingsInstagram.CARD_SPEC.steps == listOf(
                "Install/open Instagram and sign in yourself — Nova never types passwords",
                "Turn on Nova's accessibility service",
                "Nova verifies the road live"
            ) && NovaSettingsFacebook.CARD_SPEC.connectorId == "facebook" &&
                NovaSettingsMessenger.CARD_SPEC.connectorId == "messenger"
        )

        // ---------- (d) package resolution ----------
        check(
            "d.ig-resolution",
            NovaInstagram.choosePackage(true, listOf("Instagram" to "com.example.clone")) == "com.instagram.android" &&
                NovaInstagram.choosePackage(false, listOf("Other" to "com.x", "instagram" to "com.example.ig")) == "com.example.ig" &&
                NovaInstagram.choosePackage(false, listOf("Facebook" to "com.facebook.katana")) == null &&
                NovaInstagram.choosePackage(false, emptyList()) == null
        )
        check(
            "d.fb-resolution",
            NovaFacebook.choosePackage(true, emptyList()) == "com.facebook.katana" &&
                NovaFacebook.choosePackage(false, listOf("Facebook" to "com.example.fb")) == "com.example.fb" &&
                NovaFacebook.choosePackage(false, listOf("Instagram" to "com.instagram.android")) == null
        )

        // ---------- (e) the NovaChatDoors social re-rule ----------
        check(
            "e.ig-connected-falls-through",
            NovaSocialDoors.refusalFor("post this photo to instagram", true, false, false) == null &&
                NovaSocialDoors.refusalFor("instagram post for the bakery", true, false, false) == null
        )
        check(
            "e.ig-not-connected-names-door",
            NovaSocialDoors.refusalFor("post this photo to instagram", false, false, false) ==
                "Instagram is not connected on this phone — open Connectors and connect it; I drive it in its own app."
        )
        check(
            "e.fb-connected-falls-through",
            NovaSocialDoors.refusalFor("share this on facebook", false, true, false) == null
        )
        check(
            "e.fb-not-connected-names-door",
            NovaSocialDoors.refusalFor("share this on facebook", false, false, false) ==
                "Facebook is not connected on this phone — open Connectors and connect it; I drive it in its own app."
        )
        check(
            "e.msgr-connected-falls-through",
            NovaSocialDoors.refusalFor("share this in messenger", false, false, true) == null &&
                NovaSocialDoors.refusalFor("post to messenger", false, false, true) == null
        )
        check(
            "e.msgr-not-connected-names-door",
            NovaSocialDoors.refusalFor("share this in messenger", false, false, false) ==
                "Messenger is not connected on this phone — open Connectors and connect it; I drive it in its own app."
        )
        val threadsLine = NovaSocialDoors.refusalFor("post this to threads", true, true, true)
        check(
            "e.threads-refusal-survives-corrected",
            threadsLine != null && threadsLine.contains("Threads has no door on this phone") &&
                !threadsLine.contains("social accounts have no door")
        )
        check(
            "e.non-social-untouched",
            NovaSocialDoors.refusalFor("check my email", false, false, false) == null &&
                NovaSocialDoors.refusalFor("post a reminder for tomorrow", false, false, false) == null &&
                NovaSocialDoors.refusalFor("what is on my instagram feed", false, false, false) == null
        )
        val doorsSrc = File(treeRoot, "project/src/com/nova/agent/NovaChatDoors.kt").readText()
        check(
            "e.source-backendnote-delegates",
            doorsSrc.contains("NovaSocialDoors.refusalFor") &&
                !doorsSrc.contains("social accounts have no door on this phone")
        )

        // ---------- (f) executor, null bridge + gates ----------
        check("f.bridge-absent-on-host", NovaBridgeHost.bridge == null)
        val rIgUnknown = NovaInstagram.runInstagramTool(JSONObject().put("operation", "poke"))
        check("f.ig-unknown-op", rIgUnknown.startsWith("Unknown instagram operation"))
        val rIgProfile = NovaInstagram.runInstagramTool(JSONObject().put("operation", "profile"))
        check("f.ig-profile-honest-bridge-failure", rIgProfile.contains("phone bridge is not ready"))
        val rIgNoPhoto = NovaInstagram.runInstagramTool(JSONObject().put("operation", "post_create"))
        check("f.ig-post-create-fragile-named", rIgNoPhoto.contains("fragile") && rIgNoPhoto.contains("no photo named"))
        val rFbUnknown = NovaFacebook.runFacebookTool(JSONObject().put("operation", "poke"))
        check("f.fb-unknown-op", rFbUnknown.startsWith("Unknown facebook operation"))
        val rFbFeed = NovaFacebook.runFacebookTool(JSONObject().put("operation", "feed"))
        check("f.fb-feed-honest-bridge-failure", rFbFeed.contains("phone bridge is not ready"))

        // Gate Never refuses by name BEFORE the app is opened
        // (the result is the gate's, not the bridge's).
        val appr = NovaStore.settings().optJSONObject("approvals") ?: JSONObject()
        appr.put("callsTexts", "never")
        NovaStore.settings().put("approvals", appr)
        val rIgSendNever = NovaInstagram.runInstagramTool(
            JSONObject().put("operation", "dm_send").put("contact", "Alice Smith").put("message", "hello")
        )
        check("f.ig-dm-send-gate-never", rIgSendNever.contains("not done") && rIgSendNever.contains("Never"))
        val rFbPostNever = NovaFacebook.runFacebookTool(
            JSONObject().put("operation", "post_profile").put("message", "hello")
        )
        check("f.fb-post-gate-never", rFbPostNever.contains("not done") && rFbPostNever.contains("Never"))
        // Gate satisfied: the absent bridge is the honest failure.
        appr.put("callsTexts", "free")
        val rIgSendNoBridge = NovaInstagram.runInstagramTool(
            JSONObject().put("operation", "dm_send").put("contact", "Alice Smith").put("message", "hello")
        )
        check("f.ig-dm-send-after-gate-bridge-failure", rIgSendNoBridge.contains("phone bridge is not ready"))
        val rFbPostNoBridge = NovaFacebook.runFacebookTool(
            JSONObject().put("operation", "post_profile").put("message", "hello")
        )
        check("f.fb-post-after-gate-bridge-failure", rFbPostNoBridge.contains("phone bridge is not ready"))
        appr.put("callsTexts", "ask")

        // ---------- (g) no vault slot for the Meta three ----------
        check(
            "g.no-meta-vault-slots",
            NovaVault.fieldFor("instagram") == null && NovaVault.fieldFor("facebook") == null &&
                NovaVault.fieldFor("messenger") == null &&
                !NovaVault.KEY_SLOTS.containsKey("instagram") &&
                !NovaVault.KEY_SLOTS.containsKey("facebook") &&
                !NovaVault.KEY_SLOTS.containsKey("messenger")
        )

        if (failures == 0) {
            println("VC118B META FIXTURE: ALL PASS")
        } else {
            println("VC118B META FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
