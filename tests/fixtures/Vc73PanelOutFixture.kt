package com.nova.agent

import java.io.File

/**
 * Vc73PanelOutFixture — host proof for vc73 Amendment 9
 * (owner order 2026-11-18 04:52 EST: "Delete where my steps
 * going to from the right side panel — delete everything
 * that goes to the right panel").
 *
 * The right-side panels are REMOVED: the work panel (the
 * steps panel, docked at the right of the dock row) and the
 * preview panel (the RIGHT dock), with every summon, route
 * and content feed into either of them. This fixture asserts
 * the ABSENCE census over the shipped sources and assets,
 * and the SURVIVAL of what the amendment's keep line protects.
 *
 * Method: every .kt/.java file under project/src and every
 * text asset under project/assets is read and searched for
 * each removed carrier token; zero hits are required.
 *
 * ALLOWLIST: STRUCK (vc73 Amendment 12 sweep, W9). The one
 * formerly allowlisted occurrence — the removed preview
 * panel's class name inside a historical comment in
 * NovaTerminalPanel.kt — was corrected in the same pass that
 * struck this entry (W6 §5 item I-4), so the pin now reads 0:
 * the token must occur NOWHERE in the shipped sources. The
 * allowlist mechanism stays in the code with count 0 so the
 * strike is visible in the record, per the gate-fence.
 *
 * The generated self-knowledge bundle (assets/self/
 * self-bundle.txt) is EXCLUDED from the asset census: it is
 * a build-generated mirror of the shipped sources, so its
 * contents are exactly the source census above (allowlist
 * included); build.sh regenerates it from the landed
 * sources on every build and gates its hash separately.
 *
 * Positive controls (must be PRESENT, or the census is
 * vacuous / the keep line broken):
 *  - the in-chat thinking path: NovaSteps' Thinking episode
 *    + phase/text channels, NovaStepsView's in-chat thinking
 *    rendering, and the activity's wiring of both;
 *  - the steps DATA machinery the chat itself uses (emit,
 *    the live feed, the files summary);
 *  - the surviving dock (left — vc107: the bottom/terminal
 *    dock is removed with the panel in that build, and its
 *    KEEP leg below is re-pinned to the one-dock truth) and
 *    the notifications inbox (whose doors were never the
 *    panel: Settings row + chat doors + relay).
 *
 * Usage: Vc73PanelOutFixture <tempdir> <lane-root>
 *   <lane-root> is the lane dir whose project/ holds the
 *   landed sources/assets (the Vc66ShellFixture convention).
 */
object Vc73PanelOutFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    /** Removed carrier tokens: zero hits required in the
     *  shipped sources (and, except where the allowlist
     *  applies, anywhere). Each token's only referent was
     *  the removed right-side panels, a summon for one, a
     *  route/feed into one, or state that existed only to
     *  serve one. */
    private val REMOVED = listOf(
        // the panel surfaces themselves
        "NovaWorkPanel", "NovaPreviewPanel",
        "NovaWorkStrip", "NovaPreviewKind",
        // their docks, hosts and summon state in the shell
        "workDock", "rightDock", "headerPanelBtn",
        "workPanelWidthDp", "workChatWidthDp",
        "NovaLayoutState.RIGHT",
        // the auto-open route out of the step feed
        "onPanelStep", "isPanelClassified",
        // the in-chat doors into the panels
        "stripView", "thinkingFoldView",
        // the preview offers (shell + app-flow producers)
        "pendingDockOffer", "lastOfferedPreviewKey",
        // the summon's drawable
        "ic_panel_right"
    )

    private val ALLOWLIST_FILE = "NovaTerminalPanel.kt"
    private val ALLOWLIST_TOKEN = "NovaPreviewPanel"
    private val ALLOWLIST_COUNT = 0 // struck in Amendment 12 (was 1: the TerminalPanel comment, since corrected)

    @JvmStatic
    fun main(args: Array<String>) {
        val lane = File(args[1])
        val srcRoot = File(lane, "project/src/com/nova/agent")
        val project = File(lane, "project")
        check("census target exists (landed sources)", srcRoot.isDirectory, srcRoot.path)

        val sourceFiles = srcRoot.walkTopDown()
            .filter { it.isFile && (it.name.endsWith(".kt") || it.name.endsWith(".java")) }
            .toList()
        check("census read the source tree", sourceFiles.size >= 50, "files=${sourceFiles.size}")
        val sourceText = HashMap<String, String>()
        for (f in sourceFiles) sourceText[f.name] = f.readText()

        // ---------- absence: the panel files themselves ----------
        for (gone in listOf("NovaWorkPanel.kt", "NovaPreviewPanel.kt", "NovaPreviewKind.kt")) {
            check("removed panel file is absent: $gone", !File(srcRoot, gone).exists())
        }
        check(
            "removed summon drawable is absent: ic_panel_right.xml",
            !File(project, "res/drawable/ic_panel_right.xml").exists()
        )

        // ---------- absence: carrier tokens over the sources ----------
        for (token in REMOVED) {
            var total = 0
            var allowlisted = 0
            val offenders = mutableListOf<String>()
            for ((name, text) in sourceText) {
                val hits = text.split(token).size - 1
                if (hits == 0) continue
                total += hits
                if (name == ALLOWLIST_FILE && token == ALLOWLIST_TOKEN) {
                    allowlisted += hits
                } else {
                    offenders.add("$name×$hits")
                }
            }
            if (token == ALLOWLIST_TOKEN) {
                check(
                    "absence census: $token — zero occurrences (allowlist struck, Amendment 12)",
                    offenders.isEmpty() && allowlisted == ALLOWLIST_COUNT && total == ALLOWLIST_COUNT,
                    "total=$total allowlisted=$allowlisted offenders=$offenders"
                )
            } else {
                check(
                    "absence census: $token — zero live references in sources",
                    total == 0,
                    "total=$total offenders=$offenders"
                )
            }
        }

        // ---------- absence: carrier tokens over the assets ----------
        val assetRoot = File(project, "assets")
        val assetFiles = if (assetRoot.isDirectory) {
            assetRoot.walkTopDown().filter { it.isFile }.toList()
        } else {
            emptyList()
        }
        check("census read the asset tree", assetFiles.isNotEmpty(), "assets=${assetFiles.size}")
        for (token in REMOVED) {
            val offenders = mutableListOf<String>()
            for (f in assetFiles) {
                // The generated self-bundle mirrors the sources;
                // it is excluded here (see the header) — every
                // other asset must be clean outright.
                if (f.name == "self-bundle.txt") continue
                val text = try {
                    String(f.readBytes(), Charsets.ISO_8859_1)
                } catch (e: Exception) {
                    continue
                }
                if (text.contains(token)) offenders.add(f.name)
            }
            check(
                "absence census (assets): $token — zero references outside the generated self-bundle",
                offenders.isEmpty(),
                "offenders=$offenders"
            )
        }

        // ---------- survivors: the keep line ----------
        val steps = sourceText["NovaSteps.kt"] ?: ""
        val stepBox = sourceText["NovaStepsView.kt"] ?: ""
        val cards = sourceText["NovaCards.kt"] ?: ""
        val act = sourceText["NovaMainActivity.kt"] ?: ""
        val layout = sourceText["NovaLayout.kt"] ?: ""
        val screens = sourceText["NovaScreens.kt"] ?: ""

        check(
            "KEEP (RIDER 2 label correction 2026-11-22): the thinking episode RECORD model survives as machinery (NovaSteps Thinking + its paint channels) - kept whole, unrendered in the chat under Rider 2",
            steps.contains("class Thinking") &&
                steps.contains("onThinkingPhaseChanged") &&
                steps.contains("onThinkingTextChanged")
        )
        check(
            "KEEP (RIDER 2 label correction 2026-11-22): the thinking box RECORD renderer machinery survives (NovaStepsView thinking rendering + ask cards) - kept whole, unrendered in the chat under Rider 2",
            // vc91 gate-expectation correction, pre-freeze: askCard was re-homed to NovaCards.kt when the old step box was deleted; the card survives, in its own file.
            stepBox.contains("fun thinkingOpen") &&
                cards.contains("fun askCard") &&
                stepBox.contains("fun episodesView")
        )
        check(
            "KEEP: the activity still wires the in-chat thinking paints",
            act.contains("NovaSteps.onThinkingPhaseChanged") &&
                act.contains("NovaSteps.onThinkingTextChanged") &&
                act.contains("NovaCards.askCard")
        )
        check(
            "KEEP: the steps data machinery the chat uses survives (emit paths, live feed, files summary)",
            steps.contains("fun emit(") &&
                steps.contains("fun emitTool(") &&
                steps.contains("fun emitRemote(") &&
                steps.contains("fun liveFilesSummary()") &&
                steps.contains("val live")
        )
        check(
            // vc107 form, pre-freeze (design §6): the bottom/
            // terminal dock joins the removed set in this
            // build — the keep line is the LEFT dock alone,
            // and the bottom seat's absence is pinned beside
            // it (its own removal census is vc107-removal-check).
            "KEEP (vc107 form): the surviving dock stands (left), and the bottom/terminal dock is REMOVED with the panel",
            layout.contains("const val LEFT") &&
                act.contains("toggleDockPanel(NovaLayoutState.LEFT)") &&
                !layout.contains("const val BOTTOM") &&
                !act.contains("NovaTerminalPanel.attach") &&
                !act.contains("toggleDockPanel(NovaLayoutState.BOTTOM)")
        )
        check(
            "KEEP: the notifications inbox survives (its doors were Settings/chat, never the right panel)",
            screens.contains("fun notificationsInbox")
        )
        // vc90 gate-expectation correction, pre-freeze (owner order
        // 2026-11-18 20:46 EST, Change 4): the vc73 KEEP pin that
        // stood here (NovaAppFlow's preview pane survives) is
        // SUPERSEDED — NovaAppFlow and the app preview are REMOVED
        // entire in vc90. The pin now proves the removal.
        check(
            "vc90 change4: NovaAppFlow and its preview pane are REMOVED entire (the vc73 KEEP is superseded)",
            !sourceText.containsKey("NovaAppFlow.kt") && !act.contains("fun showAppFlowPreview")
        )

        if (failures == 0) {
            println("VC73 PANEL-OUT FIXTURE: ALL PASS")
        } else {
            println("VC73 PANEL-OUT FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
