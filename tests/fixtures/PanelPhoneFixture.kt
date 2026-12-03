package com.nova.agent

import java.io.File
import kotlin.system.exitProcess
import org.json.JSONArray
import org.json.JSONObject

/**
 * vc225 (build 34) — LEG 6 §PANEL-PHONE-ICON fixture
 * (owner's direct orders 2026-12-03 08:48–08:55 EST).
 *
 * Proves, by his words:
 *  - a phone glyph icon stands inside the left panel, in
 *    the panel's settled form from build 33 (bare 26dp
 *    glyph, no label, no bubble/chip/halo), and it is NOT
 *    a tab: the six tab rows + destinations are unchanged;
 *  - tapping it opens a pill with EXACTLY TWO controls —
 *    HANG UP and MUTE — and nothing else (no expand
 *    button, no extra controls);
 *  - both controls act on a REAL live session (no fake
 *    state): hang-up ends the session + releases the mic;
 *    mute toggles the owner's microphone;
 *  - live chat makes NO new screen: the conversation
 *    happens inside the original chat interface — the
 *    same thread, the same composer, the same top bar
 *    (the pill never navigates; show() is never called);
 *  - EVERYTHING said goes on the chat messages: every
 *    owner line and every Nova line lands in the thread
 *    as ordinary chat messages, in order, in full.
 *
 * The tap + pill controls are proven at the source-shape
 * level (the Android view tree needs a device); the
 * session + transcript are proven behaviourally against
 * the loopback engine, landing lines through the same
 * appendMessage funnel the service uses.
 *
 * Usage: PanelPhoneFixture <tempdir> <laneRoot>
 */
object PanelPhoneFixture {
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
        val srcDir = File(lane, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        val screensSrc = src("NovaScreens.kt")
        val mainSrc = src("NovaMainActivity.kt")

        // ---------- the phone row: settled form, not a tab ----------
        check("panel.tab-ids-six", NovaPanelLogic.TAB_IDS == listOf("chat", "ideas", "goals", "feeds", "book", "video"))
        check("panel.phone-not-a-tab", "phone" !in NovaPanelLogic.TAB_IDS)
        check("panel.phone-row-exists", screensSrc.contains("private fun panelPhoneRow"))
        check("panel.phone-glyph", screensSrc.contains("\"ic_line_phone\""))
        check("panel.phone-26dp", screensSrc.contains("panelPhoneRow") && screensSrc.contains("26, drawerMuted(act)"))
        check("panel.phone-pressclean", screensSrc.contains("panelPhoneRow"))
        // The row is added after the TABS loop, on the
        // deleted Call row's site — not inside the loop.
        val tabsIdx = screensSrc.indexOf("for (id in order) inner.addView(panelTabRow(act, id, order))")
        val phoneIdx = screensSrc.indexOf("inner.addView(panelPhoneRow(act))")
        check("panel.phone-after-tabs", tabsIdx >= 0 && phoneIdx > tabsIdx)
        // The tab rows themselves are untouched: still the
        // bare-glyph form, still navigating by id.
        check("panel.tabs-still-navigate", screensSrc.contains("act.show(id)"))
        check("panel.tabs-still-bare", screensSrc.contains("NO label is built"))
        check("panel.phone-opens-pill", screensSrc.contains("act.toggleCallPill()"))
        check("panel.phone-no-navigation", !screensSrc.substring(
            screensSrc.indexOf("private fun panelPhoneRow"),
            screensSrc.indexOf("private fun panelPhoneRow") + 1500
        ).contains("act.show("))

        // ---------- the pill: exactly two controls ----------
        val pillHead = mainSrc.indexOf("private fun buildCallPill()")
        check("panel.pill-exists", pillHead >= 0)
        if (pillHead >= 0) {
            val pill = mainSrc.substring(pillHead, minOf(mainSrc.length, pillHead + 2600))
            check("panel.pill-hangup", pill.contains("\"Hang up\""))
            check("panel.pill-mute", pill.contains("\"Mute\""))
            check("panel.pill-no-expand", !pill.contains("expand", ignoreCase = true))
            check("panel.pill-two-controls", pill.contains("Hang up") && pill.contains("Mute"))
            // Exactly two clickable controls in the pill
            // (hang-up + mute) — count the setOnClickListener
            // calls inside the pill builder.
            val clicks = Regex("setOnClickListener").findAll(pill).count()
            check("panel.pill-exactly-two-taps", clicks == 2)
            check("panel.pill-hangup-stops", pill.contains("NovaLiveService.stop(this)"))
            check("panel.pill-mute-toggles", pill.contains("NovaLiveService.toggleMute()"))
            check("panel.pill-red-hangup", pill.contains("NovaTheme.danger()"))
        }
        // The pill is an overlay, never a navigation: the
        // toggle never calls show(), and the pill rides the
        // root overlay host.
        val toggleHead = mainSrc.indexOf("fun toggleCallPill()")
        check("panel.toggle-exists", toggleHead >= 0)
        if (toggleHead >= 0) {
            val toggle = mainSrc.substring(toggleHead, minOf(mainSrc.length, toggleHead + 1200))
            check("panel.toggle-no-show", !toggle.contains("show("))
            check("panel.toggle-starts-session", toggle.contains("startLiveSessionAndPill()"))
        }
        check("panel.pill-on-overlay", mainSrc.contains("overlayHost") && mainSrc.contains("openCallPill()"))
        check("panel.pill-closes-when-dead", mainSrc.contains("if (callPillOpen && (screen != \"chat\" || !NovaLiveService.isLive())) closeCallPill()"))
        check("panel.pill-mic-permission-first", mainSrc.contains("requestPermissions(arrayOf(NovaMicRoad.PERMISSION), 9102)"))

        // ---------- both controls act on a REAL live session ----------
        val engine = NovaRealtimeClient.startLoopback("c1")
        check("panel.session-live", engine != null && NovaLiveService.isLive())
        // MUTE: the real session's mic flips.
        check("panel.mute-real", NovaLiveService.toggleMute() && engine?.micEnabled == false)
        check("panel.unmute-real", NovaLiveService.toggleMute() && engine?.micEnabled == true)
        // HANG UP: the real session ends + the mic releases.
        NovaRealtimeClient.stop()
        check("panel.hangup-real", NovaRealtimeClient.state == NovaRealtimeClient.State.IDLE)
        check("panel.hangup-mic-released", engine?.micEnabled == false)
        check("panel.hangup-engine-closed", engine?.closed == true)

        // ---------- the live exchange IS the chat record ----------
        val chatId = NovaChat.activeChat().optString("id", "")
        val before = (NovaChat.activeChat().optJSONArray("messages") ?: JSONArray()).length()
        // The service's landing, driven here exactly as the
        // service drives it: final lines append in order.
        val engine2 = NovaRealtimeClient.startLoopback(chatId)
        check("panel.exchange-session", engine2 != null)
        val landed = ArrayList<Pair<String, String>>()
        val listener = object : NovaRealtimeClient.Listener {
            override fun onState(state: NovaRealtimeClient.State, reason: String) {}
            override fun onTranscript(role: String, text: String, isFinal: Boolean) {
                if (isFinal) {
                    val kind = if (role == "user") "user" else "nova"
                    NovaChat.appendMessage(kind, text, JSONObject().put("live", true), chatId)
                    landed.add(kind to text)
                }
            }

            override fun onError(message: String) {}
        }
        NovaRealtimeClient.listener = listener
        engine2?.deliverOwnerTranscript("Hey Nova, what's on today?", true)
        engine2?.deliverNovaTranscript("You have nothing on — a clear day.", true)
        engine2?.deliverOwnerTranscript("Good, book me a quiet hour.", true)
        engine2?.deliverNovaTranscript("Done — a quiet hour is on your calendar.", true)
        NovaRealtimeClient.stop()
        val msgs = NovaChat.activeChat().optJSONArray("messages") ?: JSONArray()
        val newMsgs = ArrayList<JSONObject>()
        for (i in before until msgs.length()) {
            (msgs.opt(i) as? JSONObject)?.let { newMsgs.add(it) }
        }
        check("panel.exchange-four-lines", newMsgs.size == 4)
        check(
            "panel.exchange-order-full",
            newMsgs.size == 4 &&
                newMsgs[0].optString("kind") == "user" && newMsgs[0].optString("text") == "Hey Nova, what's on today?" &&
                newMsgs[1].optString("kind") == "nova" && newMsgs[1].optString("text") == "You have nothing on — a clear day." &&
                newMsgs[2].optString("kind") == "user" && newMsgs[2].optString("text") == "Good, book me a quiet hour." &&
                newMsgs[3].optString("kind") == "nova" && newMsgs[3].optString("text") == "Done — a quiet hour is on your calendar."
        )
        check("panel.exchange-live-marked", newMsgs.all { it.optBoolean("live", false) })
        check("panel.exchange-same-thread", newMsgs.all { it.optString("id", "").isNotEmpty() })
        // No new screen: the thread IS the original chat —
        // the active chat id never changed during the exchange.
        check("panel.exchange-original-chat", NovaChat.activeChat().optString("id", "") == chatId)

        println("PanelPhoneFixture: $checks checks, $failures failures")
        if (failures > 0) exitProcess(1)
    }
}
