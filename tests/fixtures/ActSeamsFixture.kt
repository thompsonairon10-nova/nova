package com.nova.agent

/**
 * ActSeamsFixture — host proof for the NovaMainActivity seam
 * package (W-ACTSEAMS): the parts the harness can honestly reach.
 * Every check runs through NovaFaceLogic — the EXACT pure
 * functions the activity and the call overlay render from —
 * plus the published NovaAttach.ReceiptProgress:
 *  - ATTACH MENU (F-AC phase 2): the Files intent's unfiltered
 *    shape from the spec the firing code path consumes
 *    (ACTION_OPEN_DOCUMENT + CATEGORY_OPENABLE + the all-types
 *    MIME string + allow-multiple, NO MIME list — the
 *    EXTRA_MIME_TYPES extra
 *    is modelled as a null field and asserted absent), the
 *    Photos / Videos media doors, and the camera action;
 *  - TWO-LINES RULE (F-U): the button is visible only on the
 *    main chat; the top bar is gone while the panel is open;
 *    the two invariants together over every face screen;
 *  - CALL READOUTS (F-V + F-AD): the state → displayed
 *    timer/meter mapping the overlay renders (live ticking
 *    values, ringing zeroes, ended/idle hidden);
 *  - RECEIPT LINE (F-AH): the percent mapping, asserted
 *    against the published ReceiptProgress.percent it mirrors.
 *    (vc69 T2: the upload WORDING check that rode here pinned
 *    the removed island sentence table; it is deleted with
 *    that table — fence entry in the T2 integration record.
 *    The percent mapping and the receipt events below are the
 *    live seam and stay pinned.)
 *  - CALL SCRIM (F-X, census T2 / F-AL fix pass): the scrim
 *    alpha value the overlay renders, pinned to the genuinely
 *    translucent dim (the site — NovaCall rendering exactly
 *    this value, with no argb(232) left — is source-checked in
 *    KitWireFixture).
 *
 * NOT proven here (device gates, named in
 * work/close-actseams.md): the real picker presenting, the
 * camera app capturing, the overlay on a phone, the two-lines
 * pixels. Intent CONSTRUCTION from a spec is Android-side; the
 * spec is the code path's input, asserted field for field.
 */
object ActSeamsFixture {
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
        // ---------- attach menu: the Files intent shape (F-AC) ----------
        val files = NovaFaceLogic.filesSpec()
        check(
            "files door: ACTION_OPEN_DOCUMENT",
            files.action == "android.intent.action.OPEN_DOCUMENT"
        )
        check(
            "files door: CATEGORY_OPENABLE, and only that category",
            files.categories == setOf("android.intent.category.OPENABLE")
        )
        check("files door: type is */* — no type filter", files.type == "*/*")
        check("files door: multiple picks allowed", files.allowMultiple)
        check(
            "files door: NO MIME list — EXTRA_MIME_TYPES is never put (no filter of any kind)",
            files.mimeTypes == null
        )

        // ---------- attach menu: the media doors + camera ----------
        val photos = NovaFaceLogic.photosSpec()
        check(
            "photos door: same picker action/category, image type, multiple, no MIME list",
            photos.action == files.action && photos.categories == files.categories &&
                photos.type == "image/*" && photos.allowMultiple && photos.mimeTypes == null
        )
        val videos = NovaFaceLogic.videosSpec()
        check(
            "videos door: same picker action/category, video type, multiple, no MIME list",
            videos.action == files.action && videos.categories == files.categories &&
                videos.type == "video/*" && videos.allowMultiple && videos.mimeTypes == null
        )
        check(
            "camera door: the delegated capture action",
            NovaFaceLogic.cameraAction() == "android.media.action.IMAGE_CAPTURE"
        )

        // ---------- two-lines rule (F-U) ----------
        check("two-lines: visible on the main chat", NovaFaceLogic.twoLinesVisible("chat"))
        check(
            "two-lines: GONE in the open panel",
            !NovaFaceLogic.twoLinesVisible("chats")
        )
        check(
            "two-lines: gone on every other screen (it lives ONLY on the main chat)",
            listOf("ideas", "goals", "library", "feeds", "her", "settings", "setpage", "search", "spaces", "space", "connectors", "monitor", "lock")
                .all { !NovaFaceLogic.twoLinesVisible(it) }
        )
        check(
            "top bar: gone while the panel is open (full-bleed, nothing rides over it)",
            !NovaFaceLogic.topBarVisible("chats")
        )
        check(
            "top bar: present on the main chat and the other screens",
            NovaFaceLogic.topBarVisible("chat") && NovaFaceLogic.topBarVisible("settings") &&
                NovaFaceLogic.topBarVisible("her")
        )
        check(
            "invariant over all screens: two-lines showing ⇒ that screen is the main chat; panel open ⇒ no two-lines and no top bar",
            listOf("chat", "chats", "ideas", "goals", "library", "her", "settings")
                .all { s -> (!NovaFaceLogic.twoLinesVisible(s) || s == "chat") } &&
                (!NovaFaceLogic.twoLinesVisible("chats") && !NovaFaceLogic.topBarVisible("chats"))
        )

        // ---------- call readout mapping: REMOVED (vc90 Change 3a) ----------
        // vc90 gate-expectation correction, pre-freeze (owner order
        // 2026-11-18 20:45 EST, Change 3): the in-chat voice call is
        // REMOVED entire — NovaFaceLogic.callDisplay left with it, so
        // the F-V/F-AD readout pins that stood here are retired with
        // the surface they pinned. Absence on the shipped file is
        // carried by Vc90RemovalCensusFixture.

        // ---------- receipt-progress line (F-AH) ----------
        check(
            "receipt percent: knowable totals map 0..100, clamped",
            NovaFaceLogic.receiptPercent(0, 100) == 0 &&
                NovaFaceLogic.receiptPercent(50, 100) == 50 &&
                NovaFaceLogic.receiptPercent(100, 100) == 100 &&
                NovaFaceLogic.receiptPercent(150, 100) == 100
        )
        check(
            "receipt percent: unknowable total is -1 (bytes-so-far wording, never an invented percent)",
            NovaFaceLogic.receiptPercent(10, -1) == -1 && NovaFaceLogic.receiptPercent(10, 0) == -1
        )
        check(
            "receipt percent agrees with the published ReceiptProgress.percent on every shape",
            listOf(0L to 100L, 50L to 100L, 100L to 100L, 150L to 100L, 10L to -1L, 10L to 0L, 1L to 3L)
                .all { (b, t) ->
                    NovaFaceLogic.receiptPercent(b, t) ==
                        NovaAttach.ReceiptProgress("f.bin", b, t).percent
                }
        )
        val prog = NovaAttach.ReceiptProgress("big.apk", 25, 100)
        val progDone = NovaAttach.ReceiptProgress("big.apk", 100, 100, done = true)
        val progFail = NovaAttach.ReceiptProgress("big.apk", 10, 100, failed = true, reason = "out of room")
        check(
            "receipt events carry their terminal shapes (progress / done / failed+reason)",
            !prog.done && !prog.failed && prog.percent == 25 &&
                progDone.done && progDone.percent == 100 &&
                progFail.failed && progFail.reason == "out of room"
        )
        // ---------- call overlay scrim: REMOVED (vc90 Change 3a) ----------
        // vc90 gate-expectation correction, pre-freeze (same order):
        // NovaFaceLogic.callScrimAlpha left with the call overlay;
        // the F-X/F-AL alpha pins are retired with the surface.

        // ---------- back rule + stack rule (vc60 G5) ----------
        check(
            // RE-PIN (owner rider 1, 2026-11-21 17:27 EST,
            // unified-loop build): the her page is REMOVED
            // entire — "her" is no longer a screen, so the
            // back rule's her clause retires with it.
            "back: hidden on chat (two-lines root) and chats (in-panel chevron)",
            !NovaFaceLogic.backVisible("chat") && !NovaFaceLogic.backVisible("chats")
        )
        check(
            "back: visible on tab pages and sub-pages",
            listOf("ideas", "goals", "library", "feeds", "settings", "setpage", "connectors", "monitor", "monitorScreen", "space", "autolive")
                .all { NovaFaceLogic.backVisible(it) }
        )
        val emptyStack = emptyList<Pair<String, String>>()
        check(
            "stack: a forward navigation pushes the outgoing (screen, arg)",
            NovaFaceLogic.nextStack(emptyStack, "chat" to "", "goals" to "", false) == listOf("chat" to "")
        )
        check(
            "stack: a self-refresh (same screen+arg) is stack-neutral",
            NovaFaceLogic.nextStack(emptyStack, "her" to "", "her" to "", false).isEmpty() &&
                NovaFaceLogic.nextStack(listOf("chat" to ""), "settings" to "", "settings" to "", false) == listOf("chat" to "")
        )
        check(
            "stack: an arg change on the same screen IS a navigation (pane switches stack)",
            NovaFaceLogic.nextStack(emptyStack, "person" to "a|menu", "person" to "b|menu", false) == listOf("person" to "a|menu")
        )
        check(
            "stack: a goBack landing never pushes",
            NovaFaceLogic.nextStack(listOf("chat" to ""), "goals" to "", "chat" to "", true) == listOf("chat" to "")
        )
        // vc60 G5 panel-blocker regression (seat A, 2026-11-16):
        // a ROOT landing starts the stack over — the sequence
        // chat -> Settings sub-page -> sub-page -> Goals tab
        // must leave an EMPTY stack at Goals, so Back there
        // falls to the chat root instead of resurrecting the
        // abandoned sub-page.
        check(
            // RE-PIN (owner rider 1, 2026-11-21 17:27 EST,
            // unified-loop build): her is struck from the
            // roots with her page — the roots are exactly the
            // furniture tabs (vc87 union re-pin history:
            // library struck vc78, feeds in vc79).
            "stack: roots are exactly the furniture tabs (her struck with her page, rider 1)",
            listOf("chat", "ideas", "goals", "feeds").all { NovaFaceLogic.isRootScreen(it) } &&
                !NovaFaceLogic.isRootScreen("her") &&
                !NovaFaceLogic.isRootScreen("library") &&
                !NovaFaceLogic.isRootScreen("settings") && !NovaFaceLogic.isRootScreen("space") &&
                !NovaFaceLogic.isRootScreen("chats") && !NovaFaceLogic.isRootScreen("monitorScreen")
        )
        check(
            "stack: a root landing clears the stack (tab tap after deep sub-pages)",
            NovaFaceLogic.nextStack(
                listOf("chat" to "", "settings" to ""), "setpage" to "", "goals" to "",
                false, rootLanding = NovaFaceLogic.isRootScreen("goals")
            ).isEmpty()
        )
        check(
            "stack: the seat-A sequence composed as show() drives it ends empty at the tab",
            run {
                var s = NovaFaceLogic.nextStack(emptyStack, "chat" to "", "settings" to "", false, NovaFaceLogic.isRootScreen("settings"))
                s = NovaFaceLogic.nextStack(s, "settings" to "", "setpage" to "", false, NovaFaceLogic.isRootScreen("setpage"))
                s == listOf("chat" to "", "settings" to "") &&
                    NovaFaceLogic.nextStack(s, "setpage" to "", "goals" to "", false, NovaFaceLogic.isRootScreen("goals")).isEmpty()
            }
        )
        check(
            "stack: a goBack landing on a root keeps the pop-only rule (navigatingBack wins over rootLanding, stack untouched)",
            NovaFaceLogic.nextStack(listOf("chat" to ""), "setpage" to "", "chat" to "", true, rootLanding = true) == listOf("chat" to "")
        )
        // vc74 (R-5 pre-freeze re-pin): the vc60 G5 F-A1 library
        // cases are RETIRED with the Library — it was the one root
        // that took a navigating arg. No surviving root takes an
        // arg, so a root landing is arg-independent, and a
        // drill-down on a non-root screen pushes as before.
        check(
            "stack: root landings — every surviving root lands at any arg; library and non-roots never (vc87 union)",
            NovaFaceLogic.isRootLanding("chat", "") && NovaFaceLogic.isRootLanding("goals", "") &&
                NovaFaceLogic.isRootLanding("goals", "x") && NovaFaceLogic.isRootLanding("feeds", "") &&
                !NovaFaceLogic.isRootLanding("library", "") && !NovaFaceLogic.isRootLanding("library", "docs") &&
                !NovaFaceLogic.isRootLanding("settings", "")
        )
        check(
            "stack: a non-root drill-down pushes; a Settings cross-link into it pushes Settings",
            NovaFaceLogic.nextStack(emptyStack, "person" to "", "person" to "p1", false, NovaFaceLogic.isRootLanding("person", "p1")) == listOf("person" to "") &&
                NovaFaceLogic.nextStack(emptyStack, "settings" to "", "person" to "p1", false, NovaFaceLogic.isRootLanding("person", "p1")) == listOf("settings" to "")
        )
        check(
            "stack wiring: show() derives rootLanding from the TARGET screen",
            java.io.File(args[0], "project/src/com/nova/agent/NovaMainActivity.kt").readText()
                .contains("rootLanding = NovaFaceLogic.isRootLanding(name, arg)")
        )
        // ---------- vc132 legs RETIRED (owner rider
        // 2026-11-21 19:59 EST): the Plan/Build mode is
        // removed entire — the + menu has no mode row, there
        // is no mode state, she works in one mode. The
        // one-mode pins live in Vc132WorkModeFixture
        // (rewritten to the one-mode form); the face-logic
        // leg here pins the absence. ----------
        check(
            "mode row: the + menu carries no mode row and no mode state exists (one mode)",
            !java.io.File(args[0], "project/src/com/nova/agent/NovaMainActivity.kt").readText()
                .contains("NovaWorkMode") &&
                !java.io.File(args[0], "project/src/com/nova/agent/NovaWorkMode.kt").exists()
        )

        if (failures == 0) {
            println("ACTSEAMS FIXTURE: ALL PASS")
        } else {
            println("ACTSEAMS FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
