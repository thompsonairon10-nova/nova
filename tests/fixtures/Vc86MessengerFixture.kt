package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Vc86MessengerFixture — host proof for the vc86 `messenger` tool
 * (NovaMessenger.kt, W2):
 *  (a) both schema builders produce a tool named `messenger`
 *      documenting all four actions (conversations / read_thread /
 *      send / unread) with contact + message parameters;
 *  (b) the PURE extraction core turns recorded-shape structured
 *      reads (the exact FIELD-line shape
 *      NovaAccessibilityService.readScreenStructured returns,
 *      parsed by the shipped NovaAutoRun.parseStructured) into
 *      the right conversation list and thread messages, detects
 *      a login wall, and filters the notification inbox to
 *      Messenger entries only;
 *  (c) executor paths with a null/absent bridge return the
 *      honest named failures, not exceptions — including the
 *      send gate: Never refuses by name before anything runs,
 *      and with the gate satisfied the absent bridge is still
 *      reported honestly (the fixture writes the approvals store
 *      directly — the stored value is what mode() reads. vc88
 *      note: the vc86-era clamp it originally cited, NovaGate
 *      .setMode forcing callsTexts away from 'free', is REMOVED
 *      by the owner's Change 8 order, 2026-11-18 14:03 EST;
 *      the direct-write pattern stands as the fixture's own
 *      choice, and Change 8's gate behaviour is pinned in
 *      Vc88CallsTextsFixture).
 *
 * What the host cannot prove (device-only, named in the worker
 * note): real Messenger layouts, the live tap/type/send legs.
 *
 * Usage: Vc86MessengerFixture <tempdir>
 */
object Vc86MessengerFixture {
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

    // A recorded-shape Chats list: search box + "Chats" chrome,
    // then two rows (name / snippet / time stacked per row).
    private val LIST_RAW = listOf(
        "OK: structured screen read",
        field(0, "EditText", 1, 1, "Search", "Search", "", "40,120,1000,190"),
        field(1, "TextView", 0, 0, "Chats", "", "Chats", "40,40,300,100"),
        field(2, "TextView", 0, 1, "Alice Smith", "", "Alice Smith", "200,220,620,280"),
        field(3, "TextView", 0, 0, "See you at 7", "", "See you at 7", "200,285,760,335"),
        field(4, "TextView", 0, 0, "9:41 AM", "", "9:41 AM", "900,225,1040,265"),
        field(5, "TextView", 0, 1, "Bob Jones · Unread", "", "Bob Jones", "200,380,620,440"),
        field(6, "TextView", 0, 0, "Are we still on?", "", "Are we still on?", "200,445,760,495"),
        field(7, "TextView", 0, 0, "Tue", "", "Tue", "950,385,1040,425")
    ).joinToString("\n")

    // A recorded-shape open thread: header name, two incoming
    // (left) bubbles, one outgoing (right) bubble, the composer.
    private val THREAD_RAW = listOf(
        "OK: structured screen read",
        field(0, "TextView", 0, 0, "Alice Smith", "", "Alice Smith", "300,60,700,120"),
        field(1, "TextView", 0, 0, "Hey, are you coming tonight?", "", "Hey, are you coming tonight?", "40,300,640,380"),
        field(2, "TextView", 0, 0, "Yes, leaving in 10", "", "Yes, leaving in 10", "480,430,1040,510"),
        field(3, "TextView", 0, 0, "Perfect, see you there", "", "Perfect, see you there", "40,560,640,640"),
        field(4, "EditText", 1, 1, "Type a message", "Type a message", "", "40,1300,900,1380")
    ).joinToString("\n")

    private val WALL_RAW = listOf(
        "OK: structured screen read",
        field(0, "EditText", 1, 1, "Email or phone", "", "", "40,300,1000,380"),
        field(1, "EditText", 1, 1, "Password", "", "", "40,420,1000,500")
    ).joinToString("\n")
    private const val WALL_FLAT = "OK: On screen I can see: Facebook | Log in | Password | Create new account | Forgot password?"

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        NovaStore.init(dir)

        // ---------- (a) schema builders ----------
        val oa = NovaMessenger.toolOaMessenger()
        val oaFn = oa.optJSONObject("function")
        val oaProps = oaFn?.optJSONObject("parameters")?.optJSONObject("properties")
        val oaEnum = oaProps?.optJSONObject("action")?.optJSONArray("enum")
        val oaActions = (0 until (oaEnum?.length() ?: 0)).map { oaEnum!!.optString(it) }
        check(
            "a.oa-name-and-actions",
            oaFn?.optString("name") == "messenger" &&
                oaActions == listOf("conversations", "read_thread", "send", "unread")
        )
        check(
            "a.oa-params",
            oaProps?.has("contact") == true && oaProps.has("message") && oaProps.has("scrolls") &&
                (oaFn?.optString("description") ?: "").let {
                    it.contains("conversations") && it.contains("read_thread") && it.contains("send") && it.contains("unread")
                }
        )
        val g = NovaMessenger.toolGMessenger()
        val gProps = g.optJSONObject("parameters")?.optJSONObject("properties")
        val gEnum = gProps?.optJSONObject("action")?.optJSONArray("enum")
        val gActions = (0 until (gEnum?.length() ?: 0)).map { gEnum!!.optString(it) }
        check(
            "a.g-name-and-actions",
            g.optString("name") == "messenger" &&
                g.optJSONObject("parameters")?.optString("type") == "OBJECT" &&
                gActions == listOf("conversations", "read_thread", "send", "unread")
        )
        check("a.g-params", gProps?.has("contact") == true && gProps.has("message"))

        // ---------- (b) pure extraction ----------
        val convs = NovaMessenger.extractConversations(LIST_RAW)
        check("b.conversations-count", convs.size == 2)
        check(
            "b.conversation-alice",
            convs.getOrNull(0)?.name == "Alice Smith" && convs[0].snippet == "See you at 7" &&
                convs[0].timeText == "9:41 AM" && !convs[0].unread
        )
        check(
            "b.conversation-bob-unread",
            convs.getOrNull(1)?.name == "Bob Jones" && convs[1].snippet == "Are we still on?" &&
                convs[1].timeText == "Tue" && convs[1].unread
        )
        check("b.conversations-blocked-empty", NovaMessenger.extractConversations("BLOCKED: no window").isEmpty())
        check("b.conversations-null-empty", NovaMessenger.extractConversations(null).isEmpty())

        val msgs = NovaMessenger.extractThreadMessages(THREAD_RAW)
        check("b.thread-count", msgs.size == 3)
        check(
            "b.thread-order-and-senders",
            msgs.getOrNull(0)?.sender == "Alice Smith" && msgs[0].text == "Hey, are you coming tonight?" && !msgs[0].outgoing &&
                msgs.getOrNull(1)?.sender == "You" && msgs[1].text == "Yes, leaving in 10" && msgs[1].outgoing &&
                msgs.getOrNull(2)?.sender == "Alice Smith" && msgs[2].text == "Perfect, see you there"
        )
        check(
            "b.thread-hint-wins",
            NovaMessenger.extractThreadMessages(THREAD_RAW, "Alice S.").firstOrNull()?.sender == "Alice S."
        )
        check("b.wall-login", NovaMessenger.detectWall(WALL_RAW, WALL_FLAT) == "login wall")
        check("b.wall-none-on-list", NovaMessenger.detectWall(LIST_RAW, "") == null)
        check("b.wall-none-on-thread", NovaMessenger.detectWall(THREAD_RAW, "") == null)

        val inbox = JSONArray()
            .put(JSONObject().put("pkg", "com.facebook.orca").put("title", "Alice Smith").put("text", "hi there").put("when", 2000L).put("gone", false))
            .put(JSONObject().put("pkg", "com.whatsapp").put("title", "Someone").put("text", "not messenger").put("when", 9000L).put("gone", false))
            .put(JSONObject().put("pkg", "com.facebook.orca").put("title", "Old").put("text", "dismissed").put("when", 8000L).put("gone", true))
            .put(JSONObject().put("pkg", "com.facebook.orca").put("title", "Bob Jones").put("text", "yo").put("when", 3000L).put("gone", false))
        val items = NovaMessenger.messengerInboxEntries(inbox)
        check(
            "b.inbox-filter-and-order",
            items.size == 2 && items[0].title == "Bob Jones" && items[1].title == "Alice Smith"
        )
        check("b.inbox-null-empty", NovaMessenger.messengerInboxEntries(null).isEmpty())

        // ---------- (c) executor, null bridge ----------
        check("c.bridge-absent-on-host", NovaBridgeHost.bridge == null)
        val rConv = NovaMessenger.runMessengerTool(JSONObject().put("action", "conversations"))
        check("c.conversations-honest-bridge-failure", rConv.contains("phone bridge is not ready"))
        val rThread = NovaMessenger.runMessengerTool(JSONObject().put("action", "read_thread").put("contact", "Alice Smith"))
        check("c.read-thread-honest-bridge-failure", rThread.contains("phone bridge is not ready"))
        val rThreadNoContact = NovaMessenger.runMessengerTool(JSONObject().put("action", "read_thread"))
        check("c.read-thread-no-contact", rThreadNoContact.contains("no contact given"))
        val rUnknown = NovaMessenger.runMessengerTool(JSONObject().put("action", "poke"))
        check("c.unknown-action", rUnknown.startsWith("Unknown messenger action"))

        // unread answers from the store alone — no bridge needed.
        val rUnreadEmpty = NovaMessenger.runMessengerTool(JSONObject().put("action", "unread"))
        check("c.unread-empty-honest", rUnreadEmpty.contains("no Messenger notifications"))
        NovaStore.root().put(NovaNotificationListener.INBOX_KEY, inbox)
        val rUnread = NovaMessenger.runMessengerTool(JSONObject().put("action", "unread"))
        check(
            "c.unread-from-inbox",
            rUnread.contains("Bob Jones") && rUnread.contains("Alice Smith") && !rUnread.contains("not messenger")
        )

        // Send: argument validation precedes the gate (no parking).
        val rSendNoMsg = NovaMessenger.runMessengerTool(JSONObject().put("action", "send").put("contact", "Alice Smith"))
        check("c.send-no-message", rSendNoMsg.contains("no message given"))
        // Gate Never: refused by name, before the bridge is touched.
        val appr = NovaStore.settings().optJSONObject("approvals") ?: JSONObject()
        appr.put("callsTexts", "never")
        NovaStore.settings().put("approvals", appr)
        val rSendNever = NovaMessenger.runMessengerTool(
            JSONObject().put("action", "send").put("contact", "Alice Smith").put("message", "hello")
        )
        check(
            "c.send-gate-never-refuses",
            rSendNever.contains("not sent") && rSendNever.contains("Never")
        )
        // Gate satisfied (stored 'free' — read by mode() directly;
        // setMode's clamp is a UI-write rule, not a read rule):
        // the absent bridge is then the honest failure.
        appr.put("callsTexts", "free")
        val rSendNoBridge = NovaMessenger.runMessengerTool(
            JSONObject().put("action", "send").put("contact", "Alice Smith").put("message", "hello")
        )
        check("c.send-after-gate-honest-bridge-failure", rSendNoBridge.contains("phone bridge is not ready"))
        appr.put("callsTexts", "ask")

        if (failures == 0) {
            println("VC86 MESSENGER FIXTURE: ALL PASS")
        } else {
            println("VC86 MESSENGER FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
