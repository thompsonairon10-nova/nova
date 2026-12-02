package com.nova.agent

import java.io.File

/**
 * StarFixture — host proof for vc62 J3 (owner device report
 * 2026-11-16 17:24 EST: a STAR glyph still rendered beside
 * messages on shipped vc61, despite vc60 G4 and vc61 H1).
 *
 * Root cause (work/track-J3.md): G4 cleaned the TEXT glyph path
 * (NovaUi.iconGlyph) and H1 removed one emitter, but the
 * DRAWABLE path kept three star routes in NovaStepsView — the
 * thinking header's hard-coded ic_step_spark, and the
 * stepIconRes mappings brain/model + flash/flashlight → the
 * same 4-point star vector — plus a catch-all spark fallback
 * in NovaPanelLogic.tabIcon.
 *
 * Proves, through the production entry points and the real
 * lane sources:
 *  - no step icon resolution (icon name, type name, or the
 *    "spark" name itself) ever yields ic_step_spark;
 *  - a flashlight door step (type "tool", icon "flash") wears
 *    its type's wrench, never the star;
 *  - tabIcon's unknown-id fallback is null (no icon), while
 *    known tabs keep their icons;
 *  - the text glyph path stays star-free (G4 regression pin);
 *  - the thinking header region carries no spark call — the
 *    bare "Thinking" title (which itself pulses while live)
 *    and the chevron are what remain;
 *  - (vc74 form) NO quoted ic_step_spark remains in
 *    NovaScreens.kt: the named SPACE_LINE_ICONS catalogue site
 *    is deleted with Spaces (charter item 2).
 *
 * Usage: StarFixture <tempdir> <lane-root>
 */
object StarFixture {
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
        val lane = File(args[1])
        fun src(name: String) =
            File(lane, "project/src/com/nova/agent/$name").readText()

        // ---------- behaviour: step icon resolution ----------
        check(
            "vc62 J3: a brain step resolves to no spark drawable",
            NovaStepsView.stepIconResFor("brain", "brain") != "ic_step_spark"
        )
        check(
            // THINKING-ICON RE-PIN (owner order, 2026-11-26
            // 18:06 EST): a brain step now resolves to the
            // THOUGHT MARK for the under-logo pill. Was: no
            // drawable at all (== null). The J3 subject is
            // untouched — what the pair resolves to is
            // ic_step_think, never the retired star (the leg
            // above stands as its proof).
            "vc62 J3: a brain step resolves to the thought mark, never the star (thinking-icon re-pin, 2026-11-26)",
            NovaStepsView.stepIconResFor("brain", "brain") == "ic_step_think"
        )
        check(
            "vc62 J3: a model step resolves to no spark drawable",
            NovaStepsView.stepIconResFor("model", "model") != "ic_step_spark"
        )
        check(
            // THINKING-ICON RE-PIN (owner order, 2026-11-26
            // 18:06 EST): same re-pin as the brain leg above.
            // Was: no drawable at all (== null).
            "vc62 J3: a model step resolves to the thought mark, never the star (thinking-icon re-pin, 2026-11-26)",
            NovaStepsView.stepIconResFor("model", "model") == "ic_step_think"
        )
        check(
            "vc62 J3: a brain icon on a tool step never yields the spark",
            NovaStepsView.stepIconResFor("tool", "brain") != "ic_step_spark"
        )
        check(
            "vc62 J3: a model icon on a tool step never yields the spark",
            NovaStepsView.stepIconResFor("tool", "model") != "ic_step_spark"
        )
        check(
            "vc62 J3: the flashlight door step wears its tool type's wrench, never the spark",
            NovaStepsView.stepIconResFor("tool", "flash") == "ic_step_wrench"
        )
        check(
            "vc62 J3: a flashlight-named step never yields the spark",
            NovaStepsView.stepIconResFor("tool", "flashlight") != "ic_step_spark"
        )
        check(
            "vc62 J3: the name \"spark\" itself is unmapped (no drawable)",
            NovaStepsView.stepIconResFor("step", "spark") == null
        )

        // ---------- behaviour: tab icon fallback ----------
        check(
            "vc62 J3: an unknown tab id gets NO icon (null), never the spark",
            NovaPanelLogic.tabIcon("definitely-unknown") == null
        )
        check(
            "vc62 J3: known tabs keep their icons",
            NovaPanelLogic.tabIcon("chat") == "ic_tab_chat" &&
                NovaPanelLogic.tabIcon("ideas") == "ic_tab_ideas" &&
                NovaPanelLogic.tabIcon("her") == "ic_tab_her" &&
                NovaPanelLogic.tabIcon("feeds") == "ic_tab_feeds"
        )

        // ---------- behaviour: text glyph path (G4 pin) ----------
        check(
            "vc62 J3: the text glyph path stays star-free (G4 pin)",
            NovaUi.iconGlyph("spark") == "" && NovaUi.iconGlyph("definitely-unmapped") == ""
        )

        // ---------- source shape: NovaStepsView ----------
        val stepBox = src("NovaStepsView.kt")
        check(
            "vc62 J3: no quoted ic_step_spark value remains in NovaStepsView.kt",
            !stepBox.contains("\"ic_step_spark\"")
        )
        val thinkStart = stepBox.indexOf("fun thinkingOpen")
        // vc91 gate-expectation correction, pre-freeze: askCard moved to NovaCards.kt; thinkingOpen is NovaStepsView's last builder and its region ends where the file's spinner class begins.
        // vc215 gate-expectation correction (§ICON, owner's settled form 2026-12-01): the spinner class is the BrailleSpinnerView now — the ring class is deleted; the region boundary is the same slot in the file.
        val thinkEnd = stepBox.indexOf("\nclass BrailleSpinnerView", thinkStart)
        val thinkRegion =
            if (thinkStart >= 0 && thinkEnd > thinkStart) stepBox.substring(thinkStart, thinkEnd) else ""
        check(
            "vc62 J3: the thinking header region exists",
            thinkRegion.isNotEmpty()
        )
        check(
            "vc62 J3: thinkingOpen carries no spark view and no spark drawable call",
            !thinkRegion.contains("ic_step_spark") && !thinkRegion.contains("val spark")
        )
        check(
            "vc62 J3: the thinking header is the bare \"Thinking\" title + chevron",
            thinkRegion.contains("\"Thinking\"") && thinkRegion.contains("ic_line_chevron_down")
        )
        // vc91 gate-expectation correction, pre-freeze (owner LAW 2026-11-18 22:23 EST): the approved preview's header carries a pulsing DOT beside "Thinking" — the vc62 title-text pulse is superseded by the law's form; the pin now asserts the dot.
        check(
            // vc93 gate-expectation correction, pre-freeze
            // (2026-11-19, Lane B6): the vc93 A2-2/A4-7 repair
            // replaced the startAnimation pulse with the
            // clock-drawn PulsingDotView (phase from
            // SystemClock.uptimeMillis(), no view animation)
            // — the dot beside the title stands, its engine
            // is the new one (pinned in Vc93UiFixture).
            "vc62 J3 (vc91 law form; vc93 A2-2 engine form): the live pulse is the header dot beside the title (the preview of record) — a PulsingDotView, clock-drawn while live, no dot.startAnimation call (the region's comment names the struck API in prose; the call form is the census)",
            thinkRegion.contains("PulsingDotView(act)") && !thinkRegion.contains("dot.startAnimation")
        )

        // ---------- source shape: NovaScreens ----------
        val screens = src("NovaScreens.kt")
        // vc74 (companion re-pin to R-5, same removal order): the
        // SPACE_LINE_ICONS catalogue — the one named ic_step_spark
        // site — is DELETED with Spaces (charter item 2), so
        // NovaScreens now holds ZERO quoted ic_step_spark.
        check(
            "vc62 J3 (vc74 form): NovaScreens holds zero quoted ic_step_spark — the SPACE_LINE_ICONS catalogue is deleted with Spaces",
            screens.split("\"ic_step_spark\"").size - 1 == 0
        )
        check(
            "vc62 J3 (vc74 form): the SPACE_LINE_ICONS catalogue itself is gone from NovaScreens",
            !screens.contains("SPACE_LINE_ICONS")
        )
        val tabStart = screens.indexOf("fun tabIcon")
        // vc205 (RP-113-4 pre-freeze re-pin, 2026-11-30): the
        // slice's end marker was "fun tabOrder" — NovaPanelLogic's
        // tabOrder is deleted with the panel's TABS section (owner
        // order). The slice now ends at the next surviving seam,
        // panelOpenSwipe (the vc205 swipe seam that stands where
        // the tab-order machinery stood); the assertion below
        // stands verbatim against the same builder.
        val tabEnd = screens.indexOf("fun panelOpenSwipe", tabStart)
        val tabRegion =
            if (tabStart >= 0 && tabEnd > tabStart) screens.substring(tabStart, tabEnd) else ""
        check(
            "vc62 J3: tabIcon's fallback is no-icon (null), with no spark value in its region",
            tabRegion.isNotEmpty() && !tabRegion.contains("\"ic_step_spark\"") &&
                tabRegion.contains("else -> null")
        )

        // ---------- source shape: emission side ----------
        check(
            "vc62 J3: NovaChat.kt carries no spark drawable reference",
            !src("NovaChat.kt").contains("\"ic_step_spark\"")
        )
        check(
            "vc62 J3: NovaSteps.kt carries no spark drawable reference",
            !src("NovaSteps.kt").contains("\"ic_step_spark\"")
        )
        check(
            "vc62 J3: NovaUi.kt carries no spark drawable reference",
            !src("NovaUi.kt").contains("\"ic_step_spark\"")
        )

        if (failures == 0) {
            println("STAR FIXTURE: ALL PASS")
        } else {
            println("STAR FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
