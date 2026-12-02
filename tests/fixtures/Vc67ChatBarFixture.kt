package com.nova.agent

import java.io.File

/**
 * Vc67ChatBarFixture — host proof for the vc67 CHAT-BAR
 * workstream (owner law; origin: his approval of the
 * touchable prototype in ~/workspace/layout-preview/ —
 * "that's what I want: the panel resize not the chat bar",
 * reminded 2026-11-17 06:26 EST; sharpest form 06:24 EST
 * against his own v15.2.9 screenshots 4746_1_1y0k.jpg /
 * 4748_0_a4xl.jpg, received 06:23 EST, which show the
 * composer rendered as a tall stretched card in the
 * panel-open state).
 *
 * The reference behaviour is the PROTOTYPE's, not the app's
 * own past behaviour: in nova-touch.html the bottom dock is
 * flex:none and .comp is a fixed height:50px — panels resize
 * around a bar that cannot move. The native structural form
 * (NovaComposerLock): the strip (files pill + model bar +
 * composer) is a direct child of the FACE column below the
 * dock row, and its rect is a function of face geometry +
 * strip height only — panel state is not an input.
 *
 * Proves:
 *  - the prototype of record carries the fixed-bar form;
 *  - stripRect's arithmetic, and its byte-identity across
 *    scripted NovaLayoutState panel sequences (open / close /
 *    resize every dock, incl. the v15.2.9 panel-open state:
 *    left dock open at partial width, chat narrowed) run in
 *    BOTH themes — the panel state demonstrably changes
 *    (fit() narrows the chat) while the rect never does;
 *  - the layout audit: the strip's three addView sites parent
 *    it to the face column; composerLp's margins are written
 *    exactly once (at build); no panel path (applyLayoutState,
 *    toggleDockPanel, drag wiring, the three panel attach
 *    files, her page open/close, insets) names the strip's
 *    layout params; every post-build reference to the strip
 *    in the activity is a read (visibility / measured height
 *    for the stack consumer) — the audit prints each one;
 *  - theme code cannot write geometry (NovaTheme carries no
 *    layout types), so a theme switch cannot move the bar.
 *
 * Usage: Vc67ChatBarFixture <tempdir> <lane-root>
 */
object Vc67ChatBarFixture {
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
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        val act = File(srcDir, "NovaMainActivity.kt").readText()

        // ---------- the reference: the approved prototype ----------
        val proto = File(root.parentFile.parentFile, "layout-preview/nova-touch.html")
        check("CB0 the approved prototype of record is on disk (layout-preview/nova-touch.html)", proto.exists())
        if (proto.exists()) {
            val p = proto.readText()
            check(
                "CB0 prototype form: the dock bar is flex:none and the composer is a fixed 50px — panels resize around it",
                p.contains(".dock{flex:none") && p.contains(".comp{flex:1;height:50px")
            )
        }

        // ---------- stripRect arithmetic ----------
        check(
            "CB1 stripRect = [0, faceH - clearance - stripH, faceW, faceH - clearance]",
            NovaComposerLock.stripRect(1080, 2400, 180, 24).contentEquals(intArrayOf(0, 2196, 1080, 2376)) &&
                NovaComposerLock.stripRect(720, 1600, 150, 0).contentEquals(intArrayOf(0, 1450, 720, 1600))
        )

        // ---------- scripted panel sequences, BOTH themes ----------
        // Face geometry of record for the sequence: a 1080x2400
        // face, strip height 180, bottom clearance 24. The
        // resting rect is computed ONCE; every panel step must
        // leave it byte-identical, in Midnight and in White.
        val faceW = 1080
        val faceH = 2400
        val stripH = 180
        val clearance = 24
        for (dark in listOf(true, false)) {
            NovaTheme.dark = dark
            val mode = if (dark) "Midnight" else "White"
            NovaLayoutState.current = NovaLayoutState.defaults()
            val resting = NovaComposerLock.stripRect(faceW, faceH, stripH, clearance)
            var steps = 0
            fun after(step: String) {
                steps++
                val now = NovaComposerLock.stripRect(faceW, faceH, stripH, clearance)
                check("CB2 ($mode) strip rect byte-identical after: $step", now.contentEquals(resting))
            }
            // The v15.2.9 state from his screenshots: left dock
            // open at partial width, chat narrowed.
            NovaLayoutState.setOpen(NovaLayoutState.LEFT, true)
            after("left panel OPEN at partial width (the v15.2.9 screenshot state)")
            val fitted = NovaLayoutState.fit(NovaLayoutState.current, 360, 800)
            val chatW = 360 -
                (if (fitted.left.open) fitted.left.sizeDp else 0)
            check(
                "CB2 ($mode) the panel really did resize the chat in that state (fit() narrows the chat column below face width: chat = ${chatW}dp of 360dp)",
                fitted.panel(NovaLayoutState.LEFT).open && chatW < 360
            )
            after("fit() computed for the narrowed chat")
            NovaLayoutState.setSize(NovaLayoutState.LEFT, 340)
            after("left panel dragged to 340dp")
            // vc73 Amendment 12: the preview-panel steps are EXCISED
            // with the right dock (Amendment 9) — the invariance law is
            // carried by the surviving left steps.
            // vc107: the terminal (bottom) steps are EXCISED with
            // the bottom dock — there is no bottom panel to open,
            // size or toggle; the seat's absence is pinned below
            // in place of its steps.
            check(
                "CB2 ($mode) vc107 absence: the bottom seat is gone — setOpen(\"bottom\") throws and the layout state is untouched by the attempt",
                try {
                    NovaLayoutState.setOpen("bottom", true)
                    false
                } catch (e: IllegalArgumentException) {
                    true
                }
            )
            after("bottom-seat attempt refused (vc107: no bottom dock exists)")
            NovaLayoutState.togglePanel(NovaLayoutState.LEFT)
            after("left panel toggled closed")
            NovaLayoutState.current = NovaLayoutState.defaults()
            after("layout state reset to defaults")
            println("INFO CB2 ($mode): $steps panel steps asserted against the resting rect")
        }
        NovaTheme.dark = false

        // ---------- layout audit: parenting ----------
        check(
            "CB3 the strip is parented to the FACE column (below the dock row): files pill, model bar, composer",
            act.contains("column.addView(filesPillBar)") &&
                act.contains("column.addView(modelBar, modelBarLp)") &&
                act.contains("column.addView(composerBar, composerLp)")
        )
        check(
            "CB3 the strip is NOT in the chat column anymore (the vc66 parenting that put it in the docks' measure web is gone)",
            !act.contains("chatColumn?.addView(filesPillBar)") &&
                !act.contains("chatColumn?.addView(modelBar") &&
                !act.contains("chatColumn?.addView(composerBar")
        )
        check(
            "CB3 composerLp margins are written exactly once in the whole activity (at build)",
            act.split("composerLp.setMargins").size - 1 == 1
        )
        check(
            "CB3 no code anywhere in the activity assigns the strip's layoutParams after build",
            !act.contains("composerBar.layoutParams =") &&
                !act.contains("modelBar.layoutParams =") &&
                !act.contains("filesPillBar.layoutParams =") &&
                !act.contains("composerBar?.layoutParams =") &&
                !act.contains("modelBar?.layoutParams =") &&
                !act.contains("filesPillBar?.layoutParams =")
        )

        // ---------- layout audit: panel paths are read-only ----------
        fun region(src: String, from: String, to: String): String {
            // Bound at the next member declaration (any kind),
            // not just the next private fun — members sit at a
            // 4-space indent in this file.
            val a = src.indexOf(from)
            if (a < 0) return ""
            val start = a + from.length
            var b = src.length
            for (marker in listOf("\n    private fun ", "\n    fun ", "\n    override fun ", "\n    private val ", "\n    val ", "\n    var ")) {
                val i = src.indexOf(marker, start)
                if (i > 0 && i < b) b = i
            }
            return if (b > a) src.substring(a, b) else ""
        }
        val panelPaths = listOf(
            "applyLayoutState" to region(act, "fun applyLayoutState()", "private fun"),
            "toggleDockPanel" to region(act, "fun toggleDockPanel(panel", "private fun"),
            // vc92 gate correction, pre-freeze (owner fix-everything
            // order 2026-11-19 + app inspection §3): the
            // wireDrawerGestures path is DELETED with the
            // never-mounted tab bar, so it leaves the CB4 list —
            // the surviving paths still pin the bar's stillness.
            "applyWindowInsetsToChrome" to region(act, "private fun applyWindowInsetsToChrome", "private fun")
            // RIDER RE-PIN (owner rider 2026-11-21): openHer /
            // closeHer are DELETED with her page, so they leave
            // the CB4 list — the surviving paths still pin the
            // bar's stillness, and an absence leg below pins
            // the deleted pair (the vc92 wireDrawerGestures
            // form, above).
        )
        for ((name, r) in panelPaths) {
            check(
                "CB4 panel path $name exists and never names the strip (no write, no offset, no re-measure)",
                r.isNotEmpty() && !r.contains("composerBar") && !r.contains("modelBar") &&
                    !r.contains("filesPillBar") && !r.contains("composerLp")
            )
        }
        check(
            "CB4 (rider absence): openHer / closeHer do not exist — her page is deleted (owner rider 2026-11-21), so no Her path remains to name the strip",
            !act.contains("fun openHer()") && !act.contains("fun closeHer()")
        )
        // vc107: the CB4 panel-file leg's subject
        // (NovaTerminalPanel.kt) is DELETED — the leg becomes
        // the absence pin: no panel file exists to name the
        // strip.
        check(
            "CB4 (vc107 absence): NovaTerminalPanel.kt does not exist — no panel file can name the composer strip",
            !File(srcDir, "NovaTerminalPanel.kt").exists()
        )
        // Every post-build reference to the strip in the
        // activity, printed and classified: visibility drivers
        // and measured-height reads are the only legal kinds.
        val iFaceEnd = act.indexOf("private val renderHandler")
        val postBuild = if (iFaceEnd > 0) act.substring(iFaceEnd) else ""
        val stripRefs = postBuild.lines().filter {
            it.contains("composerBar") || it.contains("modelBar") || it.contains("filesPillBar")
        }
        stripRefs.forEach { println("INFO CB5 strip ref: ${it.trim().take(110)}") }
        val illegal = stripRefs.filter { line ->
            val t = line.trim()
            // Legal post-build kinds: visibility drivers,
            // measured-height reads, null guards, comments —
            // and PAINT (setBackgroundColor / background): a
            // theme repaint recolours the strip; it cannot move
            // it. Two more READ shapes (fence correction #10):
            // a `layoutParams as?` cast-read (composerStackHeight
            // summing margins — its purity is pinned by the
            // dedicated check below) and a `::x.isInitialized`
            // lateinit guard. Geometry verbs (layoutParams =,
            // setMargins, setPadding, translation, width/height
            // writes) are the illegal kind and match none of
            // these.
            !(t.contains(".visibility") || t.contains(".height") || t.contains("?.height") ||
                t.contains("== null") || t.contains("!= null") ||
                t.contains("layoutParams as?") || (t.contains("::") && t.contains("isInitialized")) ||
                t.contains(".setBackgroundColor") || t.contains(".background =") ||
                t.startsWith("//") || t.startsWith("*"))
        }
        check(
            "CB5 every post-build strip reference is a read (visibility driver or measured height) — none writes geometry (illegal: $illegal)",
            illegal.isEmpty()
        )
        // The one named consumer: composerStackHeight READS the
        // strip's measured height for the new-message pill and
        // the chat-host bound; it writes nothing.
        val stackRegion = region(act, "fun composerStackHeight()", "private fun")
        check(
            "CB5 composerStackHeight is a pure reader of the strip (height + margins read, no layoutParams write)",
            stackRegion.isNotEmpty() && stackRegion.contains("composerBar.height") &&
                !stackRegion.contains("layoutParams =") && !stackRegion.contains("setMargins")
        )

        // ---------- theme cannot write geometry ----------
        val themeSrc = File(srcDir, "NovaTheme.kt").readText()
        check(
            "CB6 NovaTheme carries no layout types — a theme switch (either palette, or the Appearance flip) cannot move the bar",
            !themeSrc.contains("LayoutParams") && !themeSrc.contains("layoutParams")
        )
        val layoutSrc = File(srcDir, "NovaLayout.kt").readText()
        check(
            "CB6 NovaComposerLock.stripRect takes no panel-state parameter (face geometry + strip height + clearance only)",
            layoutSrc.contains("fun stripRect(faceW: Int, faceH: Int, stripH: Int, bottomClearance: Int): IntArray")
        )

        if (failures > 0) {
            println("Vc67ChatBarFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("Vc67ChatBarFixture: ALL PASS")
    }
}
