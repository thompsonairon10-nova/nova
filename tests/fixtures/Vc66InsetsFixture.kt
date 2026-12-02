package com.nova.agent

import java.io.File

/**
 * Vc66InsetsFixture — host proof for vc66 F1 (owner's A16
 * screenshots, 2026-11-17): every surface's bottom controls
 * buried under the Android navigation bar.
 *
 * Two halves, mirroring the tree's fixture idiom:
 *
 * (1) PURE DECISION PINS against the production NovaInsets
 * object (compiled from the real source — no mirror): for
 * EACH named surface, with nav inset N > 0 and the IME down,
 * the effective bottom clearance is >= N (exactly N for the
 * container-padding surfaces; max(base, N) for the login
 * shell's designed-padding form); with the IME up, the IME
 * rules (clearance == the IME inset when it exceeds N — the
 * max form, never the N + IME sum, which would double-count
 * the nav strip the IME inset already covers); with N = 0
 * and the IME down, nothing changes (clearance 0 / the
 * designed base padding restored exactly).
 *
 * (2) SOURCE-SHAPE PINS: each surface's production site
 * actually calls the NovaInsets decision (the pure pins are
 * worthless if a surface re-derives its own arithmetic), and
 * the vc61 IME-only column lift is gone. These read the real
 * sources under the source root passed as args[0]
 * (the directory containing com/nova/agent). When args[0] is
 * absent the source pins are skipped and said so.
 *
 * Surfaces pinned: face column (chat composer stack + docked
 * panels + bottom/terminal dock + screenBox pages), the
 * slide-over drawer, the Her overlay, the Monitor overlay,
 * the login gate shell. The work panel's root belongs to
 * another worker's file (NovaWorkPanel.kt): its fix consumes
 * the same decision + the activity's captured-inset accessors,
 * so the accessors' existence is pinned here and the panel
 * site itself is recorded in work/track-VC66-INSETS.md.
 *
 * Usage: Vc66InsetsFixture [sourceRoot]
 * Compile with the production NovaInsets.kt alongside:
 *   kotlinc NovaInsets.kt Vc66InsetsFixture.kt
 */
object Vc66InsetsFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    /** The surfaces F1 names, in charter order. */
    private val surfaces = listOf(
        "faceColumn (chat composer/dock stack, docked panels, terminal dock, screenBox pages)",
        "panelDrawer (slide-over drawer bottom row)",
        "herOverlay (Her page sheet)",
        // vc92 (owner fix-everything order 2026-11-19 + audit
        // P-9/E-7): the monitorOverlay surface is DELETED with
        // the Monitor surface — it leaves the F1 surface list;
        // the pure NovaInsets decision pins are surface-agnostic
        // and unchanged for the surviving surfaces.
        "loginShell (account gate)"
    )

    @JvmStatic
    fun main(args: Array<String>) {
        // ---------- (1) pure decision pins, per surface ----------
        // Nav insets seen on real devices: a small gesture strip
        // and a full 3-button bar. IME heights: a typical
        // keyboard. All in px — the decision is unit-blind.
        val navSmall = 42
        val navTall = 126
        val imeUp = 840
        for (surface in surfaces) {
            for (n in listOf(navSmall, navTall)) {
                check(
                    "F1 $surface: IME down, nav inset $n -> clearance >= $n",
                    NovaInsets.bottomClearance(n, 0) >= n
                )
                check(
                    "F1 $surface: IME down, nav inset $n -> clearance is exactly $n (no invented extra)",
                    NovaInsets.bottomClearance(n, 0) == n
                )
                check(
                    "F1 $surface: IME up ($imeUp) over nav $n -> the IME rules (clearance == IME, not nav+IME)",
                    NovaInsets.bottomClearance(n, imeUp) == imeUp
                )
            }
            check(
                "F1 $surface: no insets at all -> clearance 0 (shipped geometry restored, never a double pad)",
                NovaInsets.bottomClearance(0, 0) == 0
            )
            check(
                "F1 $surface: IME up with no nav inset -> clearance == IME",
                NovaInsets.bottomClearance(0, imeUp) == imeUp
            )
            check(
                "F1 $surface: a small IME (split/floating keyboard, 100) still clears the tall nav bar",
                NovaInsets.bottomClearance(navTall, 100) == navTall
            )
            check(
                "F1 $surface: negative inputs floor at 0 (decision is total)",
                NovaInsets.bottomClearance(-5, -1) == 0
            )
        }

        // The designed-padding form (login shell: 24dp base,
        // here in px): the inset may only grow the base.
        val base = 72
        check(
            "F1 loginShell form: nav inset below the base keeps the base exactly",
            NovaInsets.bottomPadding(navSmall, 0, base) == base
        )
        check(
            "F1 loginShell form: nav inset above the base grows padding to the inset",
            NovaInsets.bottomPadding(navTall, 0, base) == navTall
        )
        check(
            "F1 loginShell form: IME up grows padding to the IME inset",
            NovaInsets.bottomPadding(navSmall, imeUp, base) == imeUp
        )
        check(
            "F1 loginShell form: no insets -> the designed base, unchanged",
            NovaInsets.bottomPadding(0, 0, base) == base
        )

        // ---------- (2) source-shape pins ----------
        val srcRoot = args.getOrNull(0)
        if (srcRoot == null) {
            println("SKIP source pins: no source root argument")
        } else {
            fun src(name: String): String {
                val f = File(srcRoot, "com/nova/agent/$name")
                return if (f.isFile) f.readText() else ""
            }
            val main = src("NovaMainActivity.kt")
            val login = src("NovaLogin.kt")
            check("F1 source: NovaMainActivity.kt is readable at the given root", main.isNotEmpty())
            check("F1 source: NovaLogin.kt is readable at the given root", login.isNotEmpty())
            check(
                "F1 source: the face column's bottom padding is the NovaInsets decision",
                main.contains("NovaInsets.bottomClearance(sysBottomInset, imeBottom)")
            )
            check(
                "F1 source: the vc61 IME-only column lift is GONE (no max(0, imeBottom) column pad remains)",
                !main.contains("val lift = kotlin.math.max(0, imeBottom)")
            )
            check(
                "F1 source: the drawer takes the NovaInsets decision (S-2 flow, F1 form)",
                main.contains("val drBottom = NovaInsets.bottomClearance(sysBottomInset, imeBottom)")
            )
            check(
                // RE-PIN (owner rider 1, 2026-11-21 17:27 EST,
                // unified-loop build): the Her overlay is
                // REMOVED entire with her page — there is no
                // box left to pad; the pin inverts to the
                // machinery's absence (the rider-form leg
                // below pins the same truth for openHer).
                "F1 source (rider-1 form): no Her overlay box remains to pad in applyWindowInsetsToChrome",
                main.lines().filter { !it.trim().startsWith("//") }.none { it.contains("herOverlay") }
            )
            check(
                // vc92 gate correction, pre-freeze (owner
                // fix-everything order 2026-11-19 + audit P-9/E-7):
                // the Monitor overlay is deleted; the pin inverts
                // to the machinery's absence.
                "F1 source (vc92 form): the Monitor overlay machinery is GONE — no monitorOverlay remains to pad",
                !main.contains("monitorOverlay")
            )
            fun region(from: String, to: String): String {
                val a = main.indexOf(from)
                val b = if (a >= 0) main.indexOf(to, a) else -1
                return if (a >= 0 && b > a) main.substring(a, b) else ""
            }
            check(
                // RIDER RE-PIN (owner rider 2026-11-21): her page
                // and its overlay are DELETED entire — the F1
                // openHer leg inverts to the machinery's absence
                // (the vc92 Monitor form, above).
                "F1 source (rider form): the Her overlay machinery is GONE — no openHer remains to re-apply insets, and its inset block is deleted with it",
                !main.contains("fun openHer()") && !main.contains("var herOverlay")
            )
            check(
                "F1 source (vc92 form): no openMonitorScreen remains to re-apply insets (Monitor surface deleted, audit P-9/E-7)",
                !main.contains("fun openMonitorScreen")
            )
            check(
                "F1 source: captured-inset accessors exist for out-of-column surfaces (login, work panel)",
                main.contains("fun sysBottomInsetPx(): Int = sysBottomInset") &&
                    main.contains("fun sysTopInsetPx(): Int = sysTopInset") &&
                    main.contains("fun imeBottomPx(): Int = imeBottom")
            )
            check(
                "F1 source: the login shell installs its own insets listener (its content view replaces the face root)",
                login.contains("scroll.setOnApplyWindowInsetsListener")
            )
            check(
                "F1 source: the login shell pads through the NovaInsets designed-padding form",
                login.contains("NovaInsets.bottomPadding(sysBottom, imeBottom, basePad)")
            )
            check(
                "F1 source: the login shell seeds from the activity's captured insets",
                login.contains("padGate(act.sysTopInsetPx(), act.sysBottomInsetPx(), act.imeBottomPx())")
            )
        }

        if (failures == 0) {
            println("VC66 INSETS FIXTURE: ALL PASS")
        } else {
            println("VC66 INSETS FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
