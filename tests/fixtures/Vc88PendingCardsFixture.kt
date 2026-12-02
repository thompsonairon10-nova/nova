package com.nova.agent

import java.io.File

/**
 * vc88 Change 21 fixture — owner orders 2026-11-18 15:07–15:11
 * EST: ONE pending-card mechanism for ALL her cards.
 *
 * The owner's sequence: (1) a card becomes pending while he
 * is NOT in the app → a NOTIFICATION says a card is waiting;
 * (2) in the app, a REVIEW ICON sits on the chat header while
 * any card waits and clears when nothing is pending; (3) he
 * taps review → the card shows in the chat thread for his
 * choice. Nothing is approved or blocked silently in the
 * background.
 *
 * Pinned here:
 *  (a) BEHAVIOUR of the pure seams — NovaPendingCards
 *      .shouldNotify's full truth table, and the registry
 *      itself across TWO kinds (approval + setup), proving
 *      the mechanism is card-type-agnostic;
 *  (b) BEHAVIOUR end-to-end for the approval family: a real
 *      parked NovaGate ask registers an "approval" entry and
 *      answering it clears the entry;
 *  (c) SOURCE pins for every family's wiring — approval
 *      (NovaGate), setup (NovaAgentMailDoor), secure tab
 *      (NovaChatDoors), job cards (NovaJobCards) — the
 *      notification's shape (own fixed id 4401, nova_chat
 *      channel, the shouldNotify gate consulted at the one
 *      wiring site in NovaMainActivity), the review icon
 *      (header build, count-driven visibility, tap route to
 *      chat + thread end), and the in-thread approval-card
 *      rendering staying intact;
 *  (d) the OPTIONS distinction: [[options:]] cards ride a
 *      settled message and block nothing — NovaChat (their
 *      home) never touches the registry.
 *
 * Usage: Vc88PendingCardsFixture <tempdir> <lane-root>
 */
object Vc88PendingCardsFixture {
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
        val dir = File(args[0])
        val tree = File(args[1])
        fun src(rel: String) = File(tree, rel).readText()

        // ---------- (a) shouldNotify truth table ----------
        check(
            "vc88 pendingcards: shouldNotify fires ONLY for pending + not-in-app + notifications-on",
            NovaPendingCards.shouldNotify(1, markerFresh = false, notificationsOn = true) &&
                NovaPendingCards.shouldNotify(3, markerFresh = false, notificationsOn = true) &&
                !NovaPendingCards.shouldNotify(0, markerFresh = false, notificationsOn = true) &&
                !NovaPendingCards.shouldNotify(1, markerFresh = true, notificationsOn = true) &&
                !NovaPendingCards.shouldNotify(1, markerFresh = false, notificationsOn = false) &&
                !NovaPendingCards.shouldNotify(0, markerFresh = true, notificationsOn = false) &&
                !NovaPendingCards.shouldNotify(2, markerFresh = true, notificationsOn = false)
        )

        // ---------- (a) registry behaviour, two kinds ----------
        check(
            "vc88 pendingcards: the registry starts empty",
            NovaPendingCards.isEmpty() && NovaPendingCards.count() == 0 && NovaPendingCards.snapshot().isEmpty()
        )
        var changes = 0
        NovaPendingCards.onChanged = { changes++ }
        NovaPendingCards.register("ask-1", "approval", "Call Mom?")
        NovaPendingCards.register("mail-1", "setup", "AgentMail setup")
        check(
            "vc88 pendingcards: two kinds coexist — the registry is card-type-agnostic (count 2, kinds approval + setup in order)",
            NovaPendingCards.count() == 2 &&
                NovaPendingCards.snapshot().map { it.kind } == listOf("approval", "setup") &&
                NovaPendingCards.snapshot()[0].label == "Call Mom?" &&
                NovaPendingCards.snapshot()[1].label == "AgentMail setup"
        )
        NovaPendingCards.register("ask-1", "approval", "Call Mom?")
        check(
            "vc88 pendingcards: re-registering the same id/kind/label is a no-op (no duplicate, no extra change event)",
            NovaPendingCards.count() == 2 && changes == 2
        )
        NovaPendingCards.register("ask-1", "approval", "Call Mom about dinner?")
        check(
            "vc88 pendingcards: re-registering an id with a new label refreshes in place (still count 2)",
            NovaPendingCards.count() == 2 &&
                NovaPendingCards.snapshot().first { it.id == "ask-1" }.label == "Call Mom about dinner?" &&
                changes == 3
        )
        NovaPendingCards.clear("no-such-id")
        check(
            "vc88 pendingcards: clearing an unknown id changes nothing and fires nothing",
            NovaPendingCards.count() == 2 && changes == 3
        )
        NovaPendingCards.clear("ask-1")
        check(
            "vc88 pendingcards: clear(id) removes exactly that entry — the other kind still waits",
            NovaPendingCards.count() == 1 && NovaPendingCards.snapshot()[0].kind == "setup" && changes == 4
        )
        NovaPendingCards.clearKind("setup")
        check(
            "vc88 pendingcards: clearKind empties the registry",
            NovaPendingCards.isEmpty() && NovaPendingCards.count() == 0 && changes == 5
        )
        NovaPendingCards.onChanged = null

        // ---------- (b) approval family, end to end ----------
        NovaStore.init(dir)
        NovaGate.setMode("automation", "ask")
        val box = arrayOfNulls<NovaGate.Verdict>(1)
        val th = Thread { box[0] = NovaGate.awaitApproval("automation", "Fixture ask — pending cards") }
        th.isDaemon = true
        th.start()
        val deadline = System.currentTimeMillis() + 10_000
        var registered = false
        while (System.currentTimeMillis() < deadline) {
            val snap = NovaPendingCards.snapshot()
            if (snap.size == 1 && snap[0].kind == "approval" && snap[0].label == "Fixture ask — pending cards") {
                registered = true
                break
            }
            Thread.sleep(10)
        }
        check(
            "vc88 pendingcards: a parked NovaGate ask registers ONE approval entry naming the ask",
            registered
        )
        val askId = NovaPendingCards.snapshot().firstOrNull()?.id ?: ""
        NovaGate.answer(askId, "once")
        th.join(10_000)
        check(
            "vc88 pendingcards: answering the ask clears its registry entry (nothing left waiting)",
            box[0] == NovaGate.Verdict.ALLOW && NovaPendingCards.isEmpty()
        )
        NovaGate.setMode("automation", "ask")

        // ---------- (c) source pins: the registry + gate seam ----------
        val pending = src("project/src/com/nova/agent/NovaPendingCards.kt")
        check(
            "vc88 pendingcards: the registry's pure seam ships with the exact shouldNotify signature and body shape",
            pending.contains("fun shouldNotify(pendingCount: Int, markerFresh: Boolean, notificationsOn: Boolean): Boolean") &&
                pending.contains("pendingCount > 0 && !markerFresh && notificationsOn")
        )
        check(
            "vc88 pendingcards: the marker freshness read sits behind the registry seam (NovaForegroundMarker file + NovaNotify.isAppForeground), not at call sites",
            pending.contains("NovaForegroundMarker.markerFile") &&
                pending.contains("NovaNotify.isAppForeground(") &&
                pending.contains("fun markerFresh(ctx: Context): Boolean")
        )

        val gate = src("project/src/com/nova/agent/NovaGate.kt")
        check(
            "vc88 pendingcards: NovaGate registers approval entries on BOTH ask paths (awaitApproval + awaitExplicitAsk)",
            gate.split("NovaPendingCards.register(ask.id, \"approval\", ask.label)").size - 1 == 2
        )
        // vc111 re-pin 2026-11-20: B3's stop race added gate exits and every new exit clears too — the shipped census is 12 (NovaGate.kt), the protective intent strengthened.
        check(
            "vc88 pendingcards: NovaGate clears approval entries on every exit (both latch paths x2, answer, withdraw, plus vc111's B3 stop-race exits — 12 sites)",
            gate.split("NovaPendingCards.clear(ask.id)").size - 1 == 12
        )

        val mail = src("project/src/com/nova/agent/NovaAgentMailCard.kt")
        check(
            "vc88 pendingcards: the AgentMail door registers the setup kind through ONE sync site (kind \"setup\", label \"AgentMail setup\")",
            mail.split("NovaPendingCards.register(PENDING_ID, \"setup\", \"AgentMail setup\")").size - 1 == 1 &&
                mail.contains("NovaPendingCards.clear(PENDING_ID)")
        )
        check(
            "vc88 pendingcards: the setup card's waiting phases are path/key/signup — connecting is transient and never in the waiting set",
            mail.contains("phase == \"path\" || phase == \"key\" || phase == \"signup\"") &&
                !mail.contains("phase == \"connecting\" ||")
        )
        check(
            "vc88 pendingcards: the setup sync runs on every phase-changing door call (postCard/choosePath/connect/verifySaved/disconnect + both async callbacks — 7 calls + the definition)",
            mail.split("syncPendingCard()").size - 1 == 8
        )

        val doors = src("project/src/com/nova/agent/NovaChatDoors.kt")
        check(
            "vc88 pendingcards: the secure tab registers the secure kind through its one sync (open/consume/save/dismiss/expire/seal — 8 calls + the definition)",
            doors.contains("NovaPendingCards.register(SECURE_PENDING_ID, \"secure\"") &&
                doors.contains("NovaPendingCards.clear(SECURE_PENDING_ID)") &&
                doors.split("syncSecurePendingCard()").size - 1 == 9
        )

        val jobs = src("project/src/com/nova/agent/NovaJobCards.kt")
        check(
            "vc88 pendingcards: a job-card draft registers the job kind at creation and clears when it arms or closes (1 register, 5 clears)",
            jobs.split("NovaPendingCards.register(").size - 1 == 1 && jobs.contains("\"job\"") &&
                jobs.split("NovaPendingCards.clear(cardId)").size - 1 == 5
        )

        // ---------- (c) source pins: the notification ----------
        val notify = src("project/src/com/nova/agent/NovaNotify.kt")
        val postStart = notify.indexOf("fun postCardWaiting")
        val postEnd = notify.indexOf("fun cancelCardWaiting", postStart)
        val postRegion = if (postStart >= 0 && postEnd > postStart) notify.substring(postStart, postEnd) else ""
        check(
            "vc88 pendingcards: postCardWaiting ships with its OWN fixed id 4401 (never a chat id, never 4201)",
            notify.contains("const val CARD_WAITING_ID = 4401") &&
                postRegion.contains("nm.notify(CARD_WAITING_ID, b.build())") &&
                !postRegion.contains("4201") && !postRegion.contains("notificationId(")
        )
        check(
            "vc88 pendingcards: postCardWaiting posts on the nova_chat channel, titled \"A card is waiting in Nova\", naming the waiting card, opening NovaMainActivity",
            postRegion.contains("Notification.Builder(appCtx, CHANNEL_ID)") &&
                postRegion.contains(".setContentTitle(\"A card is waiting in Nova\")") &&
                postRegion.contains("is waiting for your choice in the chat.") &&
                postRegion.contains("NovaMainActivity::class.java")
        )
        check(
            "vc88 pendingcards: the registry emptying cancels exactly id 4401",
            notify.contains("nm.cancel(CARD_WAITING_ID)")
        )

        // ---------- (c) source pins: the wiring site + review icon ----------
        val main = src("project/src/com/nova/agent/NovaMainActivity.kt")
        val wireStart = main.indexOf("NovaPendingCards.onChanged = {")
        val wireRegion = if (wireStart >= 0) main.substring(wireStart, minOf(wireStart + 1600, main.length)) else ""
        check(
            "vc88 pendingcards: the ONE wiring site consults shouldNotify(count, markerFresh, notificationsOn) before posting, and cancels on empty",
            wireRegion.contains("NovaPendingCards.shouldNotify(") &&
                wireRegion.contains("NovaPendingCards.markerFresh(appCtx)") &&
                wireRegion.contains("NovaNotify.notificationsOn()") &&
                wireRegion.contains("NovaNotify.postCardWaiting(") &&
                wireRegion.contains("NovaNotify.cancelCardWaiting(appCtx)") &&
                wireRegion.contains("NovaPendingCards.isEmpty()")
        )
        val btnStart = main.indexOf("val reviewButton = LinearLayout(this)")
        val btnEnd = main.indexOf("reviewBtn = reviewButton", btnStart)
        val btnRegion = if (btnStart >= 0 && btnEnd > btnStart) main.substring(btnStart, btnEnd) else ""
        check(
            "vc88 pendingcards: the review icon is built in the header with the line-family shield glyph and the \"Review waiting cards\" description, starting GONE",
            btnRegion.contains("NovaUi.lineIcon(this, \"ic_step_shield\", 15, hdrInk)") &&
                btnRegion.contains("reviewButton.contentDescription = \"Review waiting cards\"") &&
                btnRegion.contains("reviewButton.visibility = View.GONE") &&
                main.contains("private var reviewBtn: LinearLayout? = null")
        )
        check(
            "vc88 pendingcards: the review icon's tap routes to the chat at the thread's live end (show(\"chat\") if needed, chatWasAtBottom, renderChat)",
            btnRegion.contains("if (screen != \"chat\") show(\"chat\")") &&
                btnRegion.contains("chatWasAtBottom = true") &&
                btnRegion.contains("renderChat()")
        )
        check(
            "vc88 pendingcards: the icon's visibility derives from NovaPendingCards.count() on the chat screen (refreshReviewBtn), re-derived in renderChat and stood down in show()",
            main.contains("if (screen == \"chat\" && NovaPendingCards.count() > 0) View.VISIBLE else View.GONE") &&
                main.split("refreshReviewBtn()").size - 1 >= 3
        )
        check(
            // Scrollfix gate-expectation correction, pre-freeze
            // (2026-11-22, Stage B lane): the askCard loop moved
            // into the model + bind — NovaGate.pending feeds the
            // ASK items and the bind builds the same card in the
            // thread. The pinned truth (cards render IN the
            // thread from the live pending list) stands.
            "vc88 pendingcards: approval cards still render IN the thread (Stage B form: NovaGate.pending feeds the model's ASK items in chatModelInput, and the ASK bind builds NovaCards.askCard in the thread)",
            main.contains("askIds = NovaGate.pending.map { it.id }") &&
                main.contains("NovaCards.askCard(this, ask)")
        )

        // ---------- (d) the options distinction ----------
        val chat = src("project/src/com/nova/agent/NovaChat.kt")
        check(
            "vc88 pendingcards: options cards are NOT registered — NovaChat (home of [[options:]] / splitOptions) never touches the registry; they ride a settled message and block nothing",
            chat.contains("fun splitOptions(") && !chat.contains("NovaPendingCards")
        )

        if (failures > 0) {
            println("VC88-PENDINGCARDS: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC88-PENDINGCARDS: ALL PASS")
    }
}
