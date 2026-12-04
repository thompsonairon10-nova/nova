package com.nova.agent

import java.io.File

/**
 * GroupBubbleFixture — build 33 leg B §GROUP-BUBBLE +
 * §GROUP-ICON (NovaMainActivity + NovaGroupChat).
 *
 * The group room leaves the chat column and rides as a
 * BUBBLE on the root FrameLayout, above a scrim:
 *  - Pure seam: memberArrivalPops — a line pops the
 *    room exactly when its speaker is a MEMBER arriving
 *    (anyone but him and Nova).
 *  - Pop watch: tickChrome tracks all three thread
 *    versions (room, DM, OpenCode-direct), primed on the
 *    first tick so history never pops; on a move while
 *    the panel is closed on the chat screen the newest
 *    message across the three threads decides — a member
 *    arrival newer than the watermark opens the bubble
 *    (into the member's DM when the newest is a DM),
 *    anything else newer accrues unread for the badge.
 *    The watermark + unread clear on open.
 *  - Bubble: 12dp side margins, 12dp off the bottom,
 *    66% of the display high; rounded(surfaceElevated,
 *    28, hairline) + clipToOutline; scrim ~0.28 black,
 *    tap closes; header = centred grab handle (36×4) +
 *    32dp close circle ("Close group room"), drag-down
 *    >56dp closes.
 *  - Motion: open = scrim fade 300ms + panel from 26dp /
 *    .94 / transparent to identity, 540ms
 *    OvershootInterpolator, pivot bottom-centre; close =
 *    380ms to 18dp / .97 / transparent, then GONE with
 *    the transforms reset; open cancels running motion;
 *    every shipped close caller keeps working.
 *  - §GROUP-ICON: a top-bar Group room button in
 *    rightZone immediately after Open — 48dp hit box,
 *    ic_tab_chat at 15dp ("👥" only if the artwork is
 *    absent), pressClean, NO background, tap toggles the
 *    room; a 16dp primary circle count badge at the
 *    glyph's top-right, GONE at 0, driven by the pop
 *    watch via refreshGroupBtn; chat-only stand-down in
 *    show() beside openBtn's.
 *  - TAB ROW at the head of the panel body in both the
 *    floor and the DM views: "Group" + one tab per
 *    DM-able member; §GROUP-DM machinery unchanged.
 *  - Everything inside the room stands: refresh /
 *    composer / job board / mentions / approvals / mute.
 *  - NO SHARE CHANGES: the share surface
 *    (NovaChatExport.kt) is byte-identical to the
 *    build-32 base.
 *
 * Behaviour legs run the pure seams (memberArrivalPops,
 * newestArrival, dmMembers) over synthetic threads and a
 * real vault round-trip; source-shape legs pin the
 * wiring in NovaMainActivity / NovaGroupChat.
 *
 * Usage: GroupBubbleFixture <tempdir> <laneRoot> <baseRoot>
 */
object GroupBubbleFixture {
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

    private fun msg(speaker: String, ts: Long): NovaGroupChat.Msg =
        NovaGroupChat.Msg(speaker, ts, "line $ts", "m-$ts-$speaker")

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        val root = File(args[1])
        val base = File(args[2])
        val srcDir = File(root, "project/src/com/nova/agent")
        val baseSrc = File(base, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        val mainSrc = src("NovaMainActivity.kt")
        val chatSrc = src("NovaGroupChat.kt")

        // ---------- the pop seam's truth table ----------
        check("pop.empty-no", !NovaGroupChat.memberArrivalPops(""))
        check("pop.you-no", !NovaGroupChat.memberArrivalPops(NovaGroupChat.SPEAKER_YOU))
        check("pop.nova-no", !NovaGroupChat.memberArrivalPops(NovaGroupChat.SPEAKER_NOVA))
        check("pop.pc-yes", NovaGroupChat.memberArrivalPops(NovaGroupChat.SPEAKER_PC))
        check("pop.opencode-yes", NovaGroupChat.memberArrivalPops(NovaGroupChat.SPEAKER_OPENCODE))
        check("pop.agent-yes", NovaGroupChat.memberArrivalPops("agent-researcher"))
        check("pop.bot-yes", NovaGroupChat.memberArrivalPops("bot-nudge"))
        check("pop.parallel-yes", NovaGroupChat.memberArrivalPops("agent-parallel-2"))

        // ---------- the newest-arrival seam ----------
        val room = listOf(msg("you", 1000L), msg("agent-researcher", 3000L))
        val oc = listOf(msg("opencode", 2000L))
        val dm = mapOf("agent-researcher" to listOf(msg("agent-researcher", 2500L), msg("you", 2600L)))
        val newest = NovaGroupChat.newestArrival(room, oc, dm)
        check(
            "pop.newest-is-room-agent",
            newest != null && newest.speaker == "agent-researcher" && newest.ts == 3000L && newest.dmMember == null
        )
        check(
            "pop.newest-pops",
            newest != null && NovaGroupChat.memberArrivalPops(newest.speaker)
        )
        val dmNewest = NovaGroupChat.newestArrival(
            listOf(msg("nova", 1000L)),
            emptyList(),
            mapOf("agent-researcher" to listOf(msg("agent-researcher", 5000L)))
        )
        check(
            "pop.newest-dm-names-member",
            dmNewest != null && dmNewest.speaker == "agent-researcher" &&
                dmNewest.ts == 5000L && dmNewest.dmMember == "agent-researcher"
        )
        val ocNewest = NovaGroupChat.newestArrival(
            listOf(msg("nova", 1000L)),
            listOf(msg("opencode", 4000L)),
            emptyMap()
        )
        check(
            "pop.newest-oc-direct-is-opencode-dm",
            ocNewest != null && ocNewest.speaker == "opencode" &&
                ocNewest.ts == 4000L && ocNewest.dmMember == NovaGroupChat.SPEAKER_OPENCODE
        )
        val novaNewest = NovaGroupChat.newestArrival(
            listOf(msg("nova", 9000L)),
            listOf(msg("opencode", 4000L)),
            mapOf("agent-researcher" to listOf(msg("agent-researcher", 5000L)))
        )
        check(
            "pop.newest-nova-accrues-not-pops",
            novaNewest != null && novaNewest.speaker == "nova" &&
                !NovaGroupChat.memberArrivalPops(novaNewest.speaker)
        )
        check(
            "pop.newest-empty-null",
            NovaGroupChat.newestArrival(emptyList(), emptyList(), emptyMap()) == null
        )
        val tied = NovaGroupChat.newestArrival(
            listOf(msg("agent-a", 7000L)),
            listOf(msg("agent-b", 7000L)),
            emptyMap()
        )
        check(
            "pop.newest-tie-deterministic-room-first",
            tied != null && tied.speaker == "agent-a" && tied.dmMember == null
        )

        // ---------- the tab-row roster seam ----------
        val shapes = listOf(
            NovaSubAgents.Shape("agent-researcher", "Researcher", "research", "docs"),
            NovaSubAgents.Shape("agent-nova-group-seat", NovaGroupChat.NOVA_SEAT_NAME, "group", "seat")
        )
        val membersPaired = NovaGroupChat.dmMembers(shapes, true)
        check(
            "tabs.roster-paired",
            membersPaired.map { it.id } == listOf("nova", "opencode", "agent-researcher")
        )
        val membersUnpaired = NovaGroupChat.dmMembers(shapes, false)
        check(
            "tabs.roster-unpaired-no-opencode",
            membersUnpaired.map { it.id } == listOf("nova", "agent-researcher")
        )
        check(
            "tabs.roster-excludes-you-pc",
            membersPaired.none { it.id == "you" || it.id == "pc" }
        )
        check(
            "tabs.roster-nova-seat-not-doubled",
            membersPaired.count { it.id == "nova" } == 1
        )
        val bots = mapOf("checks-bot" to "Checks Bot")
        val membersWithBots = NovaGroupChat.dmMembers(shapes, true, bots)
        check(
            "tabs.roster-includes-enabled-bot-dm",
            membersWithBots.map { it.id } == listOf("nova", "opencode", "bot-checks-bot", "agent-researcher")
        )

        // ---------- the seam over a real vault round-trip ----------
        val storeDir = File(dir, "vault")
        storeDir.mkdirs()
        check(
            "pop.vault-agent-line-lands",
            NovaGroupChat.append(storeDir, "agent-researcher", "an agent arrives", 1000L)
        )
        check(
            "pop.vault-dm-line-lands",
            NovaGroupDm.append(storeDir, "agent-researcher", "agent-researcher", "a direct answer", 2000L)
        )
        val roomThread = NovaGroupChat.thread(storeDir)
        val dmThread = NovaGroupDm.thread(storeDir, "agent-researcher")
        val vaultNewest = NovaGroupChat.newestArrival(
            roomThread, emptyList(), mapOf("agent-researcher" to dmThread)
        )
        check(
            "pop.vault-newest-is-dm",
            vaultNewest != null && vaultNewest.ts == 2000L &&
                vaultNewest.dmMember == "agent-researcher" &&
                NovaGroupChat.memberArrivalPops(vaultNewest.speaker)
        )

        // ---------- source shape: the bubble's root seat ----------
        // (The seating comment in the panel build site names
        // setContentView(root) too, so the seat is searched
        // from the scrim assignment onward.)
        val scrimSeat = mainSrc.indexOf("groupScrim = gScrim")
        val setContent = if (scrimSeat >= 0) mainSrc.indexOf("setContentView(root)", scrimSeat) else -1
        check("seat.scrim-before-setcontent", scrimSeat >= 0 && setContent > scrimSeat)
        check(
            "seat.scrim-on-root",
            mainSrc.contains("root.addView(gScrim, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))")
        )
        check("seat.panel-on-root", mainSrc.contains("root.addView(gPanelRoot, bubbleLp)"))
        check("seat.no-chat-column-dock", !mainSrc.contains("cc.addView(gPanel"))
        check(
            "seat.margins-12-bottom-12",
            mainSrc.contains("bubbleLp.leftMargin = NovaUi.dp(this, 12)") &&
                mainSrc.contains("bubbleLp.rightMargin = NovaUi.dp(this, 12)") &&
                mainSrc.contains("bubbleLp.bottomMargin = NovaUi.dp(this, 12)")
        )
        check("seat.height-66pct", mainSrc.contains("(resources.displayMetrics.heightPixels * 0.66).toInt()"))
        check(
            "seat.rounded-28-hairline",
            mainSrc.contains("NovaUi.rounded(NovaTheme.surfaceElevated(), 28, this, NovaTheme.hairline())")
        )
        check("seat.clip-to-outline", mainSrc.contains("gPanel.clipToOutline = true"))
        check("seat.scrim-argb-028", mainSrc.contains("0x47000000"))
        check(
            "seat.scrim-tap-closes",
            mainSrc.contains("gScrim.setOnClickListener { closeGroupPanel() }")
        )

        // ---------- source shape: the chrome ----------
        check(
            "chrome.grab-handle-36x4",
            mainSrc.contains("FrameLayout.LayoutParams(NovaUi.dp(this, 36), NovaUi.dp(this, 4))")
        )
        check(
            "chrome.close-circle-32",
            mainSrc.contains("FrameLayout.LayoutParams(NovaUi.dp(this, 32), NovaUi.dp(this, 32))")
        )
        check("chrome.close-description", mainSrc.contains("\"Close group room\""))
        check(
            "chrome.close-tap",
            mainSrc.contains("gClose.setOnClickListener { closeGroupPanel() }")
        )
        val headerStart = mainSrc.indexOf("groupHeaderDragY")
        check("chrome.header-drag-found", headerStart >= 0)
        if (headerStart >= 0) {
            val headerSeg = mainSrc.substring(headerStart, minOf(mainSrc.length, headerStart + 900))
            check(
                "chrome.header-drag-56dp-closes",
                headerSeg.contains("NovaUi.dp(this, 56)") && headerSeg.contains("closeGroupPanel()")
            )
        }

        // ---------- source shape: the motion ----------
        val openStart = mainSrc.indexOf("private fun openGroupPanel()")
        val closeStart = mainSrc.indexOf("private fun closeGroupPanel()")
        check("motion.open-found", openStart >= 0 && closeStart > openStart)
        if (openStart >= 0 && closeStart > openStart) {
            val openSeg = mainSrc.substring(openStart, closeStart)
            check("motion.open-cancels-running", openSeg.contains("cancelGroupPanelAnim()"))
            check("motion.open-overshoot", openSeg.contains("OvershootInterpolator()"))
            check("motion.open-540ms", openSeg.contains("setDuration(540)"))
            check("motion.open-from-26dp", openSeg.contains("NovaUi.dp(this, 26).toFloat()"))
            check("motion.open-from-94", openSeg.contains("0.94f"))
            check("motion.open-scrim-fade-300ms", openSeg.contains("setDuration(300)"))
            check("motion.open-pivot-bottom-centre", openSeg.contains("panel.pivotY = panel.height.toFloat()"))
            check("motion.open-height-66pct", openSeg.contains("(dispH * 0.66).toInt()"))
            check("motion.open-clears-unread-watermark", openSeg.contains("groupUnread = 0") && openSeg.contains("groupSeenWatermark = System.currentTimeMillis()"))
        }
        if (closeStart >= 0) {
            val closeEnd = mainSrc.indexOf("private fun cancelGroupPanelAnim()", closeStart)
            val closeSeg = if (closeEnd > closeStart) mainSrc.substring(closeStart, closeEnd) else ""
            check("motion.close-380ms", closeSeg.contains("setDuration(380)"))
            check("motion.close-to-18dp", closeSeg.contains("NovaUi.dp(this, 18).toFloat()"))
            check("motion.close-to-97", closeSeg.contains("0.97f"))
            check("motion.close-to-transparent", closeSeg.contains("ObjectAnimator.ofFloat(panel, \"alpha\", 0f)"))
            check("motion.close-then-gone", closeSeg.contains("panel.visibility = View.GONE"))
            check("motion.close-resets-transforms", closeSeg.contains("resetGroupPanelTransforms(panel)"))
            check("motion.close-hidden-is-instant", closeSeg.contains("panel.visibility != View.VISIBLE"))
        }
        check("motion.cancel-helper", mainSrc.contains("private fun cancelGroupPanelAnim()"))
        check("motion.reset-helper", mainSrc.contains("private fun resetGroupPanelTransforms(panel: LinearLayout)"))

        // ---------- source shape: the pop watch in tickChrome ----------
        val tickStart = mainSrc.indexOf("private fun tickChrome()")
        check("watch.tick-found", tickStart >= 0)
        if (tickStart >= 0) {
            val tickEnd = mainSrc.indexOf("underLogoZone?.let", tickStart)
            val tickSeg = if (tickEnd > tickStart) mainSrc.substring(tickStart, tickEnd) else ""
            check("watch.primed-first-tick", tickSeg.contains("groupPopPrimed"))
            check(
                "watch.tracks-all-three-versions",
                tickSeg.contains("NovaGroupChat.threadVersion") &&
                    tickSeg.contains("NovaGroupDm.threadVersion") &&
                    tickSeg.contains("NovaOpenCodeDirect.threadVersion")
            )
            check("watch.closed-on-chat-only", tickSeg.contains("!groupPanelOpen && screen == \"chat\""))
            check("watch.newest-across-threads", tickSeg.contains("newestGroupArrival()"))
            check("watch.watermark-gate", tickSeg.contains("newest.ts > groupSeenWatermark"))
            check("watch.pop-gate", tickSeg.contains("NovaGroupChat.memberArrivalPops(newest.speaker)"))
            check("watch.dm-opens-dm-view", tickSeg.contains("openDmView(dm)"))
            check("watch.otherwise-accrues-unread", tickSeg.contains("groupUnread++"))
            check("watch.badge-refresh", tickSeg.contains("refreshGroupBtn()"))
        }

        // ---------- source shape: the close roads keep working ----------
        check(
            "roads.composer-tap-closes",
            mainSrc.contains("closeGroupPanel()\n        composerInput.requestFocus()")
        )
        val swipeStart = mainSrc.indexOf("groupSwipeY")
        check("roads.swipe-down-closes", swipeStart >= 0 && mainSrc.substring(swipeStart, minOf(mainSrc.length, swipeStart + 700)).contains("closeGroupPanel()"))
        check("roads.tick-off-chat-closes", mainSrc.contains("if (screen != \"chat\" && groupPanelOpen) closeGroupPanel()"))
        check("roads.toggle-stands", mainSrc.contains("fun toggleGroupPanelDoor()"))
        check("roads.door-stands", mainSrc.contains("fun openGroupPanelDoor()"))

        // ---------- source shape: everything inside the room stands ----------
        check("room.refresh-stands", mainSrc.contains("private fun refreshGroupPanel(scrollToEnd: Boolean)"))
        check("room.dm-refresh-stands", mainSrc.contains("private fun refreshDmPanel(body: LinearLayout"))
        check("room.composer-posts", mainSrc.contains("NovaChat.postGroupMessage(text)"))
        check("room.dm-composer-posts", mainSrc.contains("NovaChat.postGroupDmMessage(dm, dtext)"))
        check("room.job-board-stands", mainSrc.contains("\"On the board\""))
        check("room.mentions-stands", mainSrc.contains("roomAsksSignature") && mainSrc.contains("renderRoomAsks"))
        check("room.approvals-stands", mainSrc.contains("renderRoomAsks(body, shapes)"))
        check("room.mute-stands", mainSrc.contains("quiet: ON") && mainSrc.contains("quiet: off"))
        check("room.dm-roster-stands", mainSrc.contains("val dmRoster = NovaGroupChat.dmMembers("))
        check("room.enabled-bots-offer-dm-tabs", mainSrc.contains("NovaChat.groupBotNames()") && mainSrc.contains("botNames"))

        // ---------- source shape: §GROUP-ICON ----------
        check("icon.artwork", mainSrc.contains("NovaUi.lineIcon(this, \"ic_tab_chat\", 15, hdrInk)"))
        check("icon.fallback", mainSrc.contains("\"👥\""))
        check("icon.description", mainSrc.contains("\"Group room\""))
        check("icon.press-clean", mainSrc.contains("NovaUi.pressClean(groupButton)"))
        check("icon.no-background", !mainSrc.substring(mainSrc.indexOf("val groupButton"), minOf(mainSrc.length, mainSrc.indexOf("val groupButton") + 1600)).contains("groupButton.background"))
        check("icon.tap-toggles", mainSrc.contains("groupButton.setOnClickListener { toggleGroupPanelDoor() }"))
        check("icon.hit-48dp", mainSrc.contains("rightZone.addView(groupButton, LinearLayout.LayoutParams(NovaUi.dp(this, 48), NovaUi.dp(this, 48)))"))
        check(
            "icon.after-open",
            mainSrc.indexOf("rightZone.addView(groupButton") > mainSrc.indexOf("rightZone.addView(openButton")
        )
        check(
            "icon.badge-16dp-primary",
            mainSrc.contains("FrameLayout.LayoutParams(NovaUi.dp(this, 16), NovaUi.dp(this, 16))") &&
                mainSrc.contains("NovaUi.flatCircle(this, NovaTheme.primary())")
        )
        check("icon.badge-gone-at-zero", mainSrc.contains("badge.visibility = if (groupUnread > 0) View.VISIBLE else View.GONE"))
        check("icon.refresh-btn", mainSrc.contains("private fun refreshGroupBtn()"))
        val showStart = mainSrc.indexOf("if (openBtn != null) {")
        check(
            "icon.show-stand-down-beside-open",
            showStart >= 0 &&
                mainSrc.substring(showStart, minOf(mainSrc.length, showStart + 900)).contains("refreshGroupBtn()")
        )
        check(
            "icon.artwork-shipped",
            File(root, "project/res/drawable/ic_tab_chat.xml").isFile
        )

        // ---------- source shape: the tab row ----------
        check("tabs.builder", mainSrc.contains("private fun buildGroupTabRow(): LinearLayout"))
        check("tabs.group-tab", mainSrc.contains("tabs.add(null to \"Group\")"))
        check("tabs.group-selected-on-floor", mainSrc.contains("if (memberId == null) groupPanelDm == null"))
        check("tabs.tap-opens-dm", mainSrc.contains("openDmView(memberId)"))
        check("tabs.tap-back-to-floor", mainSrc.contains("groupPanelDm = null\n                    refreshGroupPanel(scrollToEnd = true)"))
        val floorStart = mainSrc.indexOf("private fun refreshGroupPanel(scrollToEnd: Boolean)")
        check(
            "tabs.head-of-floor-body",
            floorStart >= 0 &&
                mainSrc.substring(floorStart, minOf(mainSrc.length, floorStart + 1500)).contains("body.addView(buildGroupTabRow())")
        )
        val dmStart = mainSrc.indexOf("private fun refreshDmPanel(body: LinearLayout")
        check(
            "tabs.head-of-dm-body",
            dmStart >= 0 &&
                mainSrc.substring(dmStart, minOf(mainSrc.length, dmStart + 1200)).contains("body.addView(buildGroupTabRow())")
        )
        check("tabs.seam-in-chat", chatSrc.contains("fun dmMembers("))

        // ---------- NO SHARE CHANGES: the share surface is byte-identical ----------
        val exportHere = File(srcDir, "NovaChatExport.kt")
        val exportBase = File(baseSrc, "NovaChatExport.kt")
        check(
            "share.export-byte-identical",
            exportHere.isFile && exportBase.isFile &&
                exportHere.readBytes().contentEquals(exportBase.readBytes())
        )
        check(
            "share.group-row-stands",
            src("NovaChatExport.kt").contains("\"Group\"") &&
                src("NovaChatExport.kt").contains("toggleGroupPanelDoor()")
        )

        println("GroupBubbleFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
