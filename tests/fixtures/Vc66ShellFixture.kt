package com.nova.agent

import java.io.File

/**
 * Vc66ShellFixture — host proof for vc66 SHELL (F2 handles,
 * F3 panel docking, F4 chrome over panels, the THEME R1-R5
 * re-pointings in the shell's files, the F9 bare face, and
 * the composer-invariance restructure). vc73 Amendment 12:
 * the work/preview-panel legs (F1/F3/F7-WORKPANEL, the work
 * width pins, the right-dock cases) are EXCISED with the
 * panels (Amendment 9); the shell is two docks now.
 * Owner directive: "Make it mobile style — make it easy for
 * people." Reference of record for forms: the owner's
 * approved prototype (2026-11-17, layout-preview/
 * nova-touch.html) — 26px side grabs with 4x44px pills,
 * 24px terminal grab with a 44x4px pill, .28s dock
 * animation, logo hidden while any side panel is open.
 *
 * Pure pins run against NovaLayoutState directly (the layout
 * core is Android-free by charter). Source-shape pins read
 * the landed sources: NovaMainActivity.kt and
 * NovaTerminalPanel.kt.
 *
 * Usage: Vc66ShellFixture <tempdir> <lane-root>
 *   <lane-root> is the lane dir whose project/src holds the
 *   LANDED sources (the coordinator lands the track's scratch
 *   tree into project/ before running the battery — the same
 *   convention LayoutFixture uses). As a convenience for
 *   pre-landing checks, a root whose src/ holds the sources
 *   directly (the track scratch tree) is also accepted.
 */
object Vc66ShellFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    // vc107: ONE dock (left). The helper is the 2-arg form;
    // the bottom pair died with the terminal dock (W3b).
    private fun layoutState(lOpen: Boolean, lSize: Int) =
        NovaLayoutState.State(
            NovaLayoutState.Panel(lOpen, lSize)
        )

    private fun fittedChatW(fitted: NovaLayoutState.State, availW: Int): Int =
        availW - (if (fitted.left.open) fitted.left.sizeDp else 0)

    private fun srcRoot(laneRoot: String): File {
        val landed = File(laneRoot, "project/src/com/nova/agent")
        if (landed.isDirectory) return landed
        val scratch = File(laneRoot, "src/com/nova/agent")
        if (scratch.isDirectory) return scratch
        return landed
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = srcRoot(args[1])
        val act = File(root, "NovaMainActivity.kt").let { if (it.exists()) it.readText() else "" }
        val layoutSrc = File(root, "NovaLayoutState.kt").let { if (it.exists()) it.readText() else "" }
        val terminal = File(root, "NovaTerminalPanel.kt").let { if (it.exists()) it.readText() else "" }
        check("vc66-shell source section: the shell source is located, and the terminal panel source is GONE (vc107: the panel is removed entire)", act.isNotEmpty() && terminal.isEmpty() && !File(root, "NovaTerminalPanel.kt").exists())

        // ---------- F3: fit() — single docks at phone widths ----------
        // For each single dock open at DEFAULT and at MAX stored
        // size, on 360dp and 411dp widths: the fitted chat keeps
        // >= CHAT_MIN_W and the fitted panel is strictly narrower
        // than the full width (a dock, not a page). RIGHT_MAX
        // (420dp) exceeds a 360dp screen — the fit must still
        // leave the chat its minimum.
        for (availW in listOf(360, 411)) {
            val availH = if (availW == 360) 800 else 891
            val cases = listOf(
                Triple("left-default", layoutState(true, NovaLayoutState.LEFT_DEFAULT), "left"),
                Triple("left-max", layoutState(true, NovaLayoutState.LEFT_MAX), "left")
            )
            for ((name, st, side) in cases) {
                val f = NovaLayoutState.fit(st, availW, availH)
                val panelW = f.left.sizeDp
                val panelOpen = f.left.open
                check(
                    "F3 fit ${availW}dp single $name: chat >= CHAT_MIN_W (${fittedChatW(f, availW)} >= ${NovaLayoutState.CHAT_MIN_W})",
                    fittedChatW(f, availW) >= NovaLayoutState.CHAT_MIN_W
                )
                check(
                    "F3 fit ${availW}dp single $name: fitted panel ($panelW) < full width ($availW) and panel open",
                    panelOpen && panelW < availW && panelW > 0
                )
            }
            // vc107: the bottom dock's fit legs are RETIRED
            // with the dock — fit() no longer divides height
            // at all (its guarantee (3)); the fitted state is
            // height-invariant, pinned here in their place.
            check(
                "F3 fit ${availW}x${availH} (vc107): fit is height-invariant — the same fitted state at availH 400 and at the full height",
                NovaLayoutState.fit(layoutState(true, NovaLayoutState.LEFT_DEFAULT), availW, 400).let { x ->
                    NovaLayoutState.fit(layoutState(true, NovaLayoutState.LEFT_DEFAULT), availW, availH).let { y ->
                        x.left.open == y.left.open && x.left.sizeDp == y.left.sizeDp
                    }
                }
            )
            // vc73 Amendment 12: the both-side-docks regression is
            // excised with the right dock — the left dock is the only
            // side dock; its single-dock cases above carry the fit law.
        }

        // vc73 Amendment 12: the F3 work-width pins are EXCISED —
        // workPanelWidthDp/workChatWidthDp were removed with the work
        // panel (Amendment 9).

        // ---------- F2: grab targets + prototype drag geometry ----------
        // CLONE ruling (owner, 2026-11-17 03:22 EST): where the
        // charter's F2 text (snap/rest basics, 32-40dp grab band,
        // shipped defaults) differs from the prototype IN
        // DETAIL, the prototype wins — plain live clamp drags
        // with NO snap-shut, 26/24dp grabs, prototype defaults
        // and minimums. The pins below prove the cloned form.
        check(
            "F2 grab constants (prototype of record, owner ruling 2026-11-17): GRAB_SIDE_DP == 26 (the prototype's 26px grab strip), GRAB_BOTTOM_DP == 24 (its 24px terminal grab)",
            NovaLayoutState.GRAB_SIDE_DP == 26 &&
                NovaLayoutState.GRAB_BOTTOM_DP == 24 &&
                NovaLayoutState.GRAB_SIDE_DP > 12 && NovaLayoutState.GRAB_BOTTOM_DP > 12
        )
        check(
            // vc104 gate correction, pre-freeze (owner order
            // 2026-11-19 18:22 EST, Scope A): the prototype's
            // BOTTOM 120 floor was never re-derived after vc70
            // (header 40dp) and vc93 (Run chip 40dp minimum) grew
            // the terminal's fixed rows past it — at 120 the
            // panel's own input row clips. The floor is now the
            // panel's usable minimum; every other cloned value
            // below is unchanged.
            "F2 prototype dock geometry cloned (vc107 one-dock form): default LEFT 272; minimum LEFT 180; LEFT_MAX 340 (the BOTTOM values retired with the terminal dock)",
            NovaLayoutState.LEFT_DEFAULT == 272 &&
                NovaLayoutState.LEFT_MIN == 180 && NovaLayoutState.LEFT_MAX == 340
        )
        check(
            "F2 drag rest behaviour is the plain clamp (the prototype's setSize/clamp): below min rests at min, in-range identity, above max rests at max",
            NovaLayoutState.clamp(NovaLayoutState.LEFT, 150) == NovaLayoutState.LEFT_MIN &&
                NovaLayoutState.clamp(NovaLayoutState.LEFT, 264) == 264 &&
                NovaLayoutState.clamp(NovaLayoutState.LEFT, 999) == NovaLayoutState.LEFT_MAX
        )
        check(
            "F2 source: NO snap-shut survives anywhere in the shell (the clone ruling removed the charter-steer snap helpers from the layout core and the DragHandlers)",
            !act.contains("shouldSnapClosed")
        )

        // ---------- F4: chrome predicate (prototype form) ----------
        check(
            "F4 anySideOpen (vc107 one-dock form): the left dock open counts — it is the only dock",
            NovaLayoutState.anySideOpen(layoutState(true, 264)) &&
                !NovaLayoutState.anySideOpen(layoutState(false, 264))
        )
        // vc90 gate-expectation correction, pre-freeze (owner order
        // 2026-11-18 20:46 EST, Change 4): the app preview is REMOVED
        // entire, so the seam's app-preview term leaves with it —
        // floatingLogoVisible is the 3-term form below.
        // BUILD 65 RE-PIN (2026-11-23, pre-freeze; parent sign-off —
        // vc131's stale pins): vc131 retires the floating mark
        // entire and deletes the floatingLogoVisible seam with it;
        // her mark sits in the chat top bar in the flow. The leg
        // now guards the removal: the seam is absent from the
        // layout core's source, and the in-bar truth is pinned by
        // Vc131HeaderFixture.
        check(
            "F4 the floating-logo seam is REMOVED entire (vc131, build 65): no floatingLogoVisible in NovaLayoutState",
            !layoutSrc.contains("floatingLogoVisible")
        )

        // ---------- source shape: F2 handles ----------
        check(
            // vc94 gate-expectation correction, pre-freeze
            // (Order 10, owner 2026-11-19 07:45 EST): the left
            // panel's adjustable handle is REMOVED — "The
            // adjustable hands on the left panel remove it" —
            // buildLeftDragHandle is DELETED entire and never
            // inserted; the panel keeps its set size. The
            // GRAB_SIDE_DP constant stands as the constant of
            // record (pinned in the F2 constants check above);
            // the bottom/terminal handle is untouched (next
            // checks).
            "F2 source / vc94 order 10: the left drag handle is DELETED — no buildLeftDragHandle exists and buildFace never inserts one",
            !act.contains("private fun buildLeftDragHandle") &&
                !act.contains("lOuter.addView(buildLeftDragHandle()")
        )
        // vc73 Amendment 12: the preview (right) handle check is
        // EXCISED with the preview panel.
        check(
            // vc107: the terminal handle + pill legs DIE with
            // the panel — replaced by the absence pin.
            "F2 source (vc107 absence): no terminal handle or pill survives — NovaTerminalPanel.kt is deleted and the activity builds no bottom dock",
            !File(root, "NovaTerminalPanel.kt").exists() &&
                !act.contains("NovaTerminalPanel") &&
                !act.contains("NovaUi.dp(this, 4), NovaUi.dp(this, 44)")
        )

        // vc73 Amendment 12: the F3 work-docking source section and
        // the F1-WORKPANEL insets section are EXCISED with
        // NovaWorkPanel (Amendment 9).

        // ---------- source shape: F4 chrome + F3 animation ----------
        val iTick = act.indexOf("private fun tickChrome()")
        val iTickEnd = act.indexOf("override fun onRequestPermissionsResult", iTick)
        val tickSrc = if (iTick >= 0 && iTickEnd > iTick) act.substring(iTick, iTickEnd) else ""
        check("F4 source: tickChrome region located", tickSrc.isNotEmpty())
        check(
            // vc90 gate-expectation correction, pre-freeze
            // (Change 4): the AppFlow preview is deleted
            // entire, so its predicate term leaves tickChrome
            // with it — the predicate is the 3-term form
            // (chat && !anyOverlayOpen() && !anySideOpen),
            // the same form step-8 pinned for
            // NovaLayoutState.floatingLogoVisible.
            // BUILD 65 RE-PIN (2026-11-23, pre-freeze; parent
            // sign-off — vc131's stale pins): the floating logo
            // is retired entire; tickChrome's drive now keys off
            // the in-bar mark's visibility. The leg's surviving
            // substance — no AppFlow preview term, no work-panel
            // terms in the tick — stands unchanged.
            "F4 source (build-65 form): tickChrome's drive keys off the in-bar mark (headerMarkImg visibility) — no floating-logo predicate, no AppFlow preview term and no work-panel terms survive",
            tickSrc.contains("headerMarkImg?.visibility") && !tickSrc.contains("logoView.visibility") &&
                !tickSrc.contains("appPreviewOverlay") &&
                !tickSrc.contains("NovaWorkPanel")
        )
        check(
            "F3 source (vc107 one-dock form): dock open/close animates through applyDockLeg + animateDockSize at the prototype's 280ms, and applyLayoutState routes the ONE dock (left) through the leg",
            act.contains("private fun animateDockSize(") && act.contains("anim.duration = 280") &&
                act.contains("private fun applyDockLeg(") &&
                act.substringAfter("fun applyLayoutState()").substringBefore("fun toggleDockPanel")
                    .let { it.split("applyDockLeg(").size - 1 == 1 }
        )

        // vc73 Amendment 12: the F7-WORKPANEL section is EXCISED with
        // NovaWorkPanel (Amendment 9).

        // ---------- composer invariance under drags ----------
        // Owner ruling 2026-11-17 03:23 EST: the adjustable
        // handles never touch the chat bar — every drag resizes
        // only its own region; the composer strip's height and
        // bottom-edge screen position are invariant. Native
        // form: the terminal dock lives INSIDE the chat column
        // above the composer strip, so its height comes out of
        // the thread host only, and fit() caps it at
        // availH - CHAT_MIN_H (the reserve the strip + thread
        // foot live in).
        // vc107: the drag-invariance sweep's subject (the
        // terminal dock eating the column's height) is gone
        // with the dock — fit() never divides height, so the
        // composer strip's position cannot be eaten by any
        // dock. The sweep is replaced by the height-
        // invariance sweep over the one surviving dock.
        var invSweepOk = true
        for (stored in listOf(180, 220, 272, 340, 999)) {
            val f400 = NovaLayoutState.fit(layoutState(true, stored), 360, 400)
            val f800 = NovaLayoutState.fit(layoutState(true, stored), 360, 800)
            if (f400.left.sizeDp != f800.left.sizeDp || f400.left.open != f800.left.open) invSweepOk = false
        }
        check(
            "composer invariance (vc107 form): fit is height-invariant for every stored left size — no dock can eat the reserve the composer strip sits in, because height is not divided",
            invSweepOk
        )
        check(
            "composer invariance under drags (source, vc107 form): no bottom dock exists in the activity — no bDock build, no bottomDock field, composerStackHeight carries no bottomDock term",
            !act.contains("cc.addView(bDock,") && !act.contains("column.addView(bDock,") &&
                act.substringAfter("private fun composerStackHeight()").substringBefore("private fun tickChrome()")
                    .let { it.isNotEmpty() && !it.contains("bottomDock") } &&
                !act.contains("rowH + (bottomDock?.height")
        )

        // ---------- source shape: THEME R1-R5 + F9 in the shell ----------
        check(
            "R1 source: the thread host paints NovaUi.spaceGround(panel = false) and the header scrim starts from NovaTheme.spaceTop()",
            act.contains("th.background = NovaUi.spaceGround(this, false)") &&
                act.contains("intArrayOf(NovaTheme.spaceTop(), android.graphics.Color.TRANSPARENT)")
        )
        check(
            "R2 source: the header chips' fill is NovaTheme.composerFill() (hdrFill re-pointed, the V14_PANEL_FILL ternary is gone)",
            act.contains("val hdrFill = NovaTheme.composerFill()") &&
                !act.contains("if (NovaTheme.dark) V14_PANEL_FILL_DARK else V14_PANEL_FILL_LIGHT")
        )
        check(
            "R3 source: the three composer strip views (filesPillBar, composerBar, modelBar) are painted NovaTheme.chatStripGround()",
            act.split("setBackgroundColor(NovaTheme.chatStripGround())").size - 1 == 3
        )
        // vc88 gate-expectation corrections, pre-freeze (Change 23(i), owner order 2026-11-18 15:13 EST; Change 26, 15:32 EST): her selectableBody call site now carries the markedUp = true flag (her messages render through NovaMark) and takes herText (NovaChat.revealDisplayText's output) instead of the raw stored text; the pinned intent — her body reads the chatInk token at that site — is unchanged.
        // vc170 FREEZE correction, pre-freeze (the appearance set, items 2+4): HIS selectableBody call site is restructured over lines — his ink reads inkOn(hisFill) when his stored colour stands, else hisInk(); the pinned intent (message bodies read the mode ink tokens at the selectableBody sites) is unchanged, only the his-site literal's shape moved.
        // MESSAGE-COLOURS correction, pre-freeze (owner orders 2026-11-26 06:43–06:44 EST): HER selectableBody call site now passes herInk — the message-colours resolution whose standing default is the chatInk token passed into the seam; the pinned intent (her body reads the mode ink at that site) is unchanged, only the her-site literal's shape moved.
        check(
            "R4 source: message bodies read the mode ink tokens (hisInk/chatInk at the selectableBody sites), options read optChip tokens, and no V14_ literal definition survives",
            act.contains("val hisBody = selectableBody(") &&
                act.contains("if (hisFill != null) NovaUserIconLogic.inkOn(hisFill) else NovaTheme.hisInk()") &&
                act.contains("selectableBody(herText, 16f, herInk, 1.5f, markedUp = true)") &&
                act.contains("NovaTheme.optChipBg()") && act.contains("NovaTheme.optChipOn()") &&
                !act.contains("private val V14_")
        )
        check(
            // RE-PIN (owner rider 1, 2026-11-21 17:27 EST,
            // unified-loop build): the her sheet host is
            // DELETED with her page — the pin inverts to its
            // absence; the rgb literal stays gone.
            "R5 source (rider-1 removal form): no her sheet host remains in the activity to paint (the rgb(5,7,15) literal is gone)",
            !act.contains("box.background = NovaUi.herGround(this)") && !act.contains("NovaTheme.herSheetGround()") && !act.contains("Color.rgb(5, 7, 15)")
        )
        check(
            // vc90 gate-expectation correction, pre-freeze
            // (Change 3a): startCall is deleted with the
            // voice call — the pin inverts on that leg;
            // showChatMenu stays callable for the panel's
            // labeled rows (Share chat among them).
            "F9 source (vc90 Change 3a form): the header call pill is fully unwired — no call field, no pill construction, no visibility driver, and startCall is deleted with the voice call (showChatMenu stays callable)",
            !act.contains("callBtn") && !act.contains("voiceBtn") &&
                !act.contains("fun startCall()") && act.contains("fun showChatMenu()")
        )
        check(
            "F9 source (vc73 form): the header carries the menu/back chip at the left only — the preview summon and its right-dock toggle are GONE with the panels; the surviving chip is 32dp",
            !act.contains("NovaLayoutState.RIGHT") &&
                act.contains("LinearLayout.LayoutParams(NovaUi.dp(this, 32), NovaUi.dp(this, 32))")
        )

        // ---------- F11: RETIRED in vc73 ----------
        // The SSH door section (panel row, show() branches,
        // seeded pc-watson profile) is retired with the
        // built-in SSH client (owner order 2026-11-18). The
        // ConnectBot-absence expectation is subsumed: no SSH
        // door of any kind ships in vc73.

        if (failures == 0) {
            println("VC66 SHELL FIXTURE: ALL PASS")
        } else {
            println("VC66 SHELL FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
