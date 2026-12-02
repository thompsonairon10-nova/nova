package com.nova.agent

import java.io.File

/**
 * ThemeFixture — host proof for theme APPLICATION (panel seat-1
 * Blocker B1: through vc56 NovaTheme.applyFromStore had no call
 * site in any shipped build, so the Appearance pick drove
 * nothing and the app rendered Light forever; the settings
 * default also seeded "dark" against the owner's LIGHT no-pick
 * default, fence F-Z).
 *
 * Proves, through the production entry points (vc80 form —
 * the Appearance restore, owner order 2026-11-18 08:27 EST
 * superseding the vc73 Amendments 12/13 fixed-dark pin;
 * gate-expectation corrections pre-freeze under that order):
 *  - a fresh store seeds the theme key at its "dark"
 *    default (the Appearance pick and its stored key are
 *    restored with Settings);
 *  - applyFromStore applies the stored pick: "dark" applies
 *    Dark, "light" applies Light, the legacy value "white"
 *    reads as Light, an absent key falls back to the Dark
 *    default; "system" follows the device night mode
 *    (vc88 Change 9 restored the System leg — the three-way
 *    Appearance of record; on the host there is no device
 *    read, so the named fallback applies: Dark);
 *  - the wiring shape: THREE applyFromStore() call sites in
 *    total (vc93 A4-16(b) gate-expectation correction,
 *    pre-freeze, 2026-11-19 — the old pin claimed exactly
 *    one, in NovaMainActivity only; the vc88 behaviour
 *    added the Appearance page's two re-apply sites in
 *    NovaSettingsLook): one in NovaMainActivity, inside the
 *    signed-in load path (after initForAccount, before the
 *    face machinery starts), and two in NovaSettingsLook;
 *    vc99 distribution correction, pre-freeze, 2026-11-19:
 *    the accent-pick site retired with the chat-accent
 *    presets (NovaSettingsLook: one site, in setTheme) and
 *    NovaMainActivity gained the System leg's onResume
 *    live update — two in the activity, one in the page,
 *    the total of three stands;
 *  - the signed-out gate follows the Appearance pick
 *    through resolveGateTheme() (vc93 A4-2; the vc73
 *    fixed-dark gate pin is superseded — see the check).
 *
 * vc59 face section (F1/F2/F3, 2026-11-16): source-shape proof
 * for the face fixes, read from the same lane source — the
 * capsule card is gone from the chat header and the logo
 * stands alone over bare status text (F1); the call pill is a
 * fielded, chat-driven, always-light control (F2); a window-
 * insets listener pads the chrome clear of the system bars
 * (F3). Every face case FAILS against the vc58 composition.
 *
 * Usage: ThemeFixture <tempdir> <lane-root>
 */
object ThemeFixture {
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
        dir.mkdirs()
        File(dir, "nova_store").mkdirs()
        NovaStore.initForAccount(dir, "theme-fixture")

        // ---------- seed + application ----------
        check(
            "fresh store seeds the theme key at its dark default (vc80: the Appearance pick and its stored key are restored)",
            NovaStore.settings().optString("theme", "") == "dark"
        )
        NovaTheme.applyFromStore()
        check("seeded store applies DARK (the default)", NovaTheme.dark)

        NovaStore.settings().put("theme", "dark")
        NovaTheme.applyFromStore()
        check("stored pick \"dark\" applies DARK", NovaTheme.dark)

        NovaStore.settings().put("theme", "light")
        NovaTheme.applyFromStore()
        check("stored pick \"light\" applies LIGHT (vc80: the light path is restored)", !NovaTheme.dark)

        NovaStore.settings().put("theme", "white")
        NovaTheme.applyFromStore()
        check("legacy stored pick \"white\" applies LIGHT (the legacy name for the light pick)", !NovaTheme.dark)

        NovaStore.settings().put("theme", "system")
        NovaTheme.applyFromStore()
        check("stored pick \"system\" follows the device night mode — host has no device read, so the named fallback applies DARK (vc88 Change 9: System is a real mode)", NovaTheme.dark)

        NovaStore.settings().remove("theme")
        NovaTheme.applyFromStore()
        check("absent theme key applies DARK (the default)", NovaTheme.dark)

        // ---------- wiring shape ----------
        // vc93 A4-16(b) gate-expectation correction, pre-freeze
        // (2026-11-19): the old pin claimed exactly one
        // applyFromStore() call site, in NovaMainActivity.
        // That is factually stale against the shipped code:
        // the vc88 Appearance behaviour re-applies through
        // applyFromStore at TWO further sites in
        // NovaSettingsLook (the theme pick and the accent
        // pick). The pin now counts all three call sites
        // across both files. A call site is a bare statement
        // line (trimmed line equals the call), so prose
        // mentions of the call in comments are never counted.
        fun callSites(src: String): Int =
            src.lines().count { it.trim() == "NovaTheme.applyFromStore()" }
        val act = File(args[1], "project/src/com/nova/agent/NovaMainActivity.kt").readText()
        val look = File(args[1], "project/src/com/nova/agent/NovaSettingsLook.kt").readText()
        val actCalls = callSites(act)
        val lookCalls = callSites(look)
        check(
            // vc99 gate-expectation correction, pre-freeze
            // (2026-11-19, recorded for the fence): the TOTAL
            // stands at three, but vc99's own changes moved
            // one site — the Appearance page's accent-pick
            // re-apply is GONE with the retired chat-accent
            // presets (NovaSettingsLook keeps its one site, in
            // setTheme), and NovaMainActivity gained the
            // System leg's live update in onResume (re-apply
            // when the device night mode flipped while
            // backgrounded). The distribution is now two in
            // NovaMainActivity (signed-in load path + the
            // onResume System update), one in NovaSettingsLook.
            "applyFromStore() call sites: exactly three in total — two in NovaMainActivity (signed-in load + vc99 onResume System update), one in NovaSettingsLook (vc99 distribution; vc93 A4-16(b) total stands)",
            actCalls == 2 && lookCalls == 1 && actCalls + lookCalls == 3
        )
        // vc93 gate-expectation correction, pre-freeze
        // (2026-11-19, Lane B6): the position is read from
        // the bare CALL line, not the first text mention —
        // the vc93 A4-2 persistence doc comment above the
        // call mentions applyFromStore() in prose and would
        // otherwise be mistaken for the site. The pinned
        // truth (the call sits in the signed-in load path)
        // is unchanged.
        val iApply = Regex("(?m)^\\s*NovaTheme\\.applyFromStore\\(\\)\\s*$").find(act)?.range?.first ?: -1
        check(
            "applyFromStore sits in the signed-in load path (after initForAccount, before NovaSelfHeal.start)",
            iApply > act.indexOf("NovaStore.initForAccount") &&
                iApply < act.indexOf("NovaSelfHeal.start")
        )
        check(
            // vc93 gate-expectation correction, pre-freeze
            // (2026-11-19, Lane B6, recorded for the fence):
            // the vc73 fixed-dark gate pin is factually stale
            // against the shipped vc93 A4-2 repair — the gate
            // no longer pins Dark; it resolves the owner's
            // Appearance pick through resolveGateTheme(), and
            // no literal NovaTheme.dark = true assignment
            // remains anywhere in the activity.
            "signed-out gate follows the Appearance pick (vc93 A4-2): resolveGateTheme() is called after the gate check, and no literal NovaTheme.dark = true / = false assignment remains",
            act.indexOf("resolveGateTheme()") > act.indexOf("NovaAccounts.gate()") &&
                !act.contains("NovaTheme.dark = true") &&
                !act.contains("NovaTheme.dark = false")
        )

        // ---------- vc59 face section (F1/F2/F3) ----------
        val iFace = act.indexOf("private fun buildFace()")
        val iAfterFace = act.indexOf("private val renderHandler", iFace)
        check("face section: buildFace region located", iFace >= 0 && iAfterFace > iFace)
        val face = if (iFace >= 0 && iAfterFace > iFace) act.substring(iFace, iAfterFace) else ""

        // F1 — capsule off the logo.
        check(
            "F1a: no capsule card composition remains in buildFace (no capCard, no capsule container)",
            !face.contains("capCard") && !face.contains("val capsule") && !face.contains("capsule.addView")
        )
        val iHeader = face.indexOf("val header = LinearLayout(this)")
        val iHeaderEnd = if (iHeader >= 0) face.indexOf("root.addView(logoView, logoLp)", iHeader) else -1
        val headerSrc = if (iHeader >= 0 && iHeaderEnd > iHeader) face.substring(iHeader, iHeaderEnd) else ""
        check(
            "F1c (vc60 G3 rewrite, fence record): the status line's writer is deleted with it — no refreshStatus remains in the activity",
            !act.contains("refreshStatus")
        )
        check(
            // vc92 gate-expectation correction, pre-freeze
            // (fix 8, owner screenshots 2026-11-19 — the
            // floating logo sat on top of messages): the
            // clipToPadding leg flips ON so scrolled text can
            // never paint into the logo's cleared band; the
            // rest of the top-inset law stands.
            "F1d (vc60 G7 rewrite, fence record; vc92 fix 8 form): the chat top-inset law — full-screen chat host, clipToPadding ON, chatTopInset() composes the inset, tickChrome no longer rewrites list padding",
            // Build 54 freeze re-pin P-1 (parent sign-off
            // 2026-11-23, FENCE-RECORD): location only — the
            // clip assignment now lives on the standing
            // RecyclerView in ensureChatRecycler; the law and
            // every other leg are unchanged.
            act.contains("chatHost") &&
                act.contains("recycler.clipToPadding = true") &&
                act.contains("fun chatTopInset()") &&
                !act.substring(act.indexOf("private fun tickChrome()"), act.indexOf("override fun onDestroy()")).contains("list.setPadding")
        )

        // F2 — vc66 F9 (bare-face ruling, owner 2026-11-17
        // 03:17 EST): the header call pill is REMOVED from the
        // face entirely — no field, no composition site, no
        // visibility driver. Its doors live in the left panel
        // as labeled rows (Share chat / Call; Search + Settings
        // are the panel's bottom row). Gate-expectation
        // correction, pre-freeze, sign-off = the owner's
        // 03:17 ruling (gate-expectation fence).
        check(
            "F2a (vc66 F9): the call pill field is GONE — no callBtn remains in the activity",
            !act.contains("callBtn")
        )
        check(
            "F2b (vc66 F9): no pill composition site remains in buildFace",
            !face.contains("voiceBtn") && !act.contains("voiceBtn")
        )
        check(
            "F2c (vc66 F9): no pill visibility driver remains",
            !act.contains("callBtn?.visibility")
        )
        // UI C-1 (R-1(b), owner orders 2026-11-16 19:40/19:41
        // EST — "straight Muse UI element by element, same
        // color light and dark"): the vc60 G8 bare bright glyph
        // is SUPERSEDED. Gate-expectation correction, pre-freeze,
        // sign-off = the owner's 19:40/19:41 orders + UI spec
        // §5.2 C-1 / §9.1 (gate-expectation fence). The control
        // is now an ink glyph inside a thin hairline pill; the
        // strong site pins (ink tint token, hairline stroke at
        // 1.5dp, surface-family interior) live in UiFlatFixture.
        check(
            "F2d (vc66 F9): the call control itself is struck from the face (not merely restyled) — and the vc60 bright-blue glyph literal stays struck",
            !face.contains("voiceBtn.background") &&
                !face.contains("val callGlyphInk = android.graphics.Color.rgb(41, 121, 255)")
        )

        // ---------- vc60 face additions (G1/G2, G12, G15) ----------
        check(
            // vc93 gate-expectation correction, pre-freeze
            // (2026-11-19, Lane B6): the width formula moved
            // into the floatingLogoWidthPx() seam (the vc92
            // fix-8 geometry reads it from there); buildFace
            // now takes logoW from the seam. The pinned
            // geometry — min(34vw, 150dp) at the 512x420
            // aspect — is unchanged and pinned at the seam.
            // vc94 gate-expectation correction, pre-freeze
            // (2026-11-19, Defect 1, recorded for the fence):
            // the owner's Defect-1 order supersedes DP-18's
            // size — the floating mark is SMALL by his
            // standing call (a presence mark, not a
            // centrepiece), so the seam now yields the 68dp
            // size of record. The 68dp HEADER TILE remains
            // struck (the mark still floats at root level;
            // only its size takes the header form's value).
            // nova-underlogo gate-expectation correction,
            // pre-freeze (2026-11-21, lane nova-underlogo,
            // recorded for the fence): the owner's STEPS +
            // HEADER DISPLAY law (2026-11-21 18:50 EST, final
            // 👍 on the 56-unit preview) supersedes the vc94
            // Order-13 avatar-size call for the chat mark — the
            // seam now yields 56dp, the bigger size he approved
            // for the logo-only header. The pin's intent (the
            // width comes from floatingLogoWidthPx, at the size
            // of record) stands unchanged.
            // BUILD 65 RE-PIN (2026-11-23, pre-freeze; parent
            // sign-off — vc131's stale pins): vc131 retires the
            // floating emblem entire and seats her mark in the
            // chat top bar at a fixed 52dp, from the shipped
            // header-mark asset (assets/nova-header-mark.png);
            // the floating width seam and the emblem geometry
            // are deleted with the overlay. G1's intent — the
            // mark's size is the owner's call, of record — stands
            // in the new form: 52dp, vc131's size of record.
            "G1 (build-65 form, vc131): her mark sits in the chat top bar at a fixed 52dp — the headerMark ImageView with its 52dp LayoutParams from the shipped header-mark asset; no floating seam, no header tile",
            act.contains("val headerMark = android.widget.ImageView(this)") &&
                act.contains("FrameLayout.LayoutParams(NovaUi.dp(this, 52), NovaUi.dp(this, 52))") &&
                !act.contains("fun floatingLogoWidthPx(): Int =") &&
                !face.contains("NovaUi.logoTile(this, 68, 0)")
        )
        check(
            // BUILD 64 GATE CORRECTION, pre-freeze (gate-expectation
            // fence; the parent's sign-off is recorded in
            // reports/63-snaga/FREEZE-REPORT.md, landing at this
            // freeze's battery registration): build 63's chartered
            // blank-screen fix writes show()'s chatHost leg as ONE
            // conditional assignment (visibility-only navigation —
            // the standing RecyclerView is never detached), so the
            // two literal assignment strings this pin demanded no
            // longer stand in the source. The pin's substance —
            // show() drives chatHost's visibility with the chat
            // screen, VISIBLE on chat and GONE elsewhere — stands
            // verbatim in the conditional form and is what the pin
            // now names. The fix's own shape is pinned in
            // BlankReturnFixture.
            "G7b (V14 correction, L1; build 64 form re-pin): the chat host is homed IN FLOW inside the chat column's thread host at MATCH_PARENT, and show() drives its visibility with the chat screen (the build-63 conditional-assignment form)",
            face.contains("threadHost?.addView(chatHost, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))") &&
                act.contains("chatHost.visibility = if (name == \"chat\") View.VISIBLE else View.GONE")
        )
        check(
            "G12a: the composer field is explicitly multiline, capped at 6 lines",
            face.contains("composerInput.maxLines = 6") && face.contains("TYPE_TEXT_FLAG_MULTI_LINE") &&
                face.contains("composerInput.isSingleLine = false")
        )
        check(
            "G12b: the input row pins its controls to the BOTTOM line as the field grows",
            face.contains("inputRow.gravity = Gravity.BOTTOM")
        )
        val themeSrc = File(args[1], "project/src/com/nova/agent/NovaTheme.kt").readText()
        check(
            "G15a: NovaTheme carries all six tab 3D tokens",
            listOf("tabCellTop", "tabCellBottom", "tabCellHighlight", "tabCellShadow", "tabIconLight", "tabIconShade")
                .all { themeSrc.contains(it) }
        )
        val iTabs = act.indexOf("private fun renderTabs()")
        val iTabsEnd = if (iTabs >= 0) act.indexOf("private fun wireDrawerGestures", iTabs) else -1
        val tabsSrc = if (iTabs >= 0 && iTabsEnd > iTabs) act.substring(iTabs, iTabsEnd) else ""
        // vc61 AMENDMENT (owner order 2026-11-16 16:04 EST —
        // "The box around whole icon list at the bottom remove it
        // and the bubble from the icons and tabs"): the tab-key
        // half of vc60 G15 is SUPERSEDED. The cells are bare, the
        // bar carries no container, and the light lives on the
        // glyph itself. G15a above still pins the six tokens as
        // DEFINED in NovaTheme. Correction recorded in the lane
        // fence record.
        check(
            // vc92 gate correction, pre-freeze (owner fix-everything
            // order 2026-11-19 + app inspection §3): the bottom tab
            // bar's renderer is DELETED (renderTabs always no-opped —
            // its tabBar was never mounted; tab switching lives in
            // the panel/dock by design). G15b is re-pinned from the
            // renderer's cell rules to the renderer's ABSENCE; the
            // six tab tokens stay pinned as DEFINED by G15a above.
            "G15b (vc92 form): the bottom tab-bar renderer is GONE — no renderTabs, no tabBar, no wireDrawerGestures in the activity",
            !act.contains("fun renderTabs()") && !act.contains("lateinit var tabBar") && !act.contains("fun wireDrawerGestures")
        )
        check(
            // vc92 gate correction, pre-freeze (owner fix-everything
            // order 2026-11-19 + inspection §3): with the tab-bar
            // renderer deleted, G15c's glyph/glow pins move to the
            // surface that actually renders tab rows now — the left
            // panel (NovaScreens), whose active row wears the pale
            // glow bed through NovaUi.tabGlowHalo over
            // NovaTheme.tabGlow. The no-lit / no-pair-helper halves
            // stand over the whole activity.
            // vc205 (RP-113-5 pre-freeze re-pin, 2026-11-30): the
            // panel's tab rows are DELETED with the TABS section
            // (owner order) — no surface renders a tab row, so no
            // tabGlowHalo call site stands; the token (G15a) and
            // the NovaUi.tabGlowHalo primitive stand DEFINED,
            // uncalled. The leg re-pins to that truth; the no-lit /
            // no-pair-helper halves stand verbatim.
            "G15c (vc205 form): no tab rows render anywhere — no tabGlowHalo call site in the panel; the tabGlow token and the halo primitive stand defined; no tabLit, no lineIconPair anywhere in the activity",
            !File(args[1], "project/src/com/nova/agent/NovaScreens.kt").readText().contains("NovaUi.tabGlowHalo(") &&
                File(args[1], "project/src/com/nova/agent/NovaUi.kt").readText().contains("fun tabGlowHalo(") && !act.contains("NovaTheme.tabLit()") &&
                !act.contains("lineIconPair")
        )

        // F3 — window insets.
        check(
            "F3a: an OnApplyWindowInsetsListener is installed in buildFace (vc58 had none)",
            face.contains("root.setOnApplyWindowInsetsListener")
        )
        check(
            // vc107 gate correction, pre-freeze (chartered C-9
            // change, W4b spec §3.3): the manual system-bottom leg
            // is gated on target >= 35 — below that the framework
            // owns the nav-bar clearance and the raw read would
            // double the padding. sb.bottom is still read, inside
            // the gate; the pin follows the shipped form.
            "F3b: the listener reads the systemBars insets (top + bottom)",
            face.contains("insets.getInsets(android.view.WindowInsets.Type.systemBars())") &&
                face.contains("sysTopInset = sb.top") && face.contains("sysBottomInset = if (applicationInfo.targetSdkVersion >= 35) sb.bottom else 0")
        )
        check(
            "F3c (vc66 F1 form): the tab bar is REMOVED, so the bottom system inset's chrome home is the drawer — applyWindowInsetsToChrome pads the panel drawer with sysTopInset and the NovaInsets clearance max(sysBottomInset, imeBottom) (the inset is still applied, never just read; the vc66 NovaInsets decision supersedes the raw sysBottomInset form)",
            act.contains("val drBottom = NovaInsets.bottomClearance(sysBottomInset, imeBottom)") &&
                act.contains("dr.setPadding(dr.paddingLeft, sysTopInset, dr.paddingRight, drBottom)") &&
                !act.contains("tabBar.setPadding(NovaUi.dp(this, 10), NovaUi.dp(this, 10), NovaUi.dp(this, 10), NovaUi.dp(this, 6) + sysBottomInset)")
        )
        check(
            // vc92 gate correction, pre-freeze (owner fix-everything
            // order 2026-11-19 + inspection §3): the renderTabs
            // repaint path is deleted with the tab bar; the inset
            // padding is re-applied by the insets listener itself,
            // which lives in buildFace — pinned there now.
            "F3e (vc92 form): the inset padding is re-applied by the insets listener in buildFace (the renderTabs repaint path is deleted)",
            face.contains("applyWindowInsetsToChrome()")
        )

        // F10 — model picker placement (owner order 2026-11-16
        // 10:17 EST): the picker is its own slim bar immediately
        // ABOVE the composer bar, never inside it. Every case
        // FAILS against the vc58 composition (picker row inside
        // inputRow, no modelBar anywhere).
        check(
            "F10a: the picker row is NOT inside the composer input row (vc58 had inputRow.addView(modelRow))",
            !act.contains("inputRow.addView(modelRow)")
        )
        check(
            "F10b: the picker row rides in its own bar (modelBar), composed in buildFace",
            face.contains("modelBar = LinearLayout(this)") && face.contains("modelBar.addView(modelRow)")
        )
        check(
            "F10c (vc67 lock form — gate-expectation correction, pre-freeze, sign-off = owner order 2026-11-17 06:22 EST): modelBar joins the FACE column immediately BEFORE composerBar — the strip is a direct face-column child below the dock row (NovaComposerLock), above the bar, never over the field or thread",
            act.indexOf("column.addView(modelBar, modelBarLp)") >= 0 &&
                act.indexOf("column.addView(modelBar, modelBarLp)") < act.indexOf("column.addView(composerBar, composerLp)")
        )
        check(
            "F10d: the picker bar's visibility is driven with the chat screen, like the composer's",
            act.contains("modelBar.visibility = if (name == \"chat\") View.VISIBLE else View.GONE")
        )
        check(
            "F10e: the picker's function stands — same button, direct door (REMOVAL RE-PIN, the Cabinet build, owner order 2026-11-24: the defect-4 draft guard is removed entire — the tap navigates straight to the Settings picker page; only the busy note stands beside it, a pick never changes mid-turn; the vc118-A truth — the chip's door is the Settings picker page — is unchanged)",
            face.contains("show(\"setpage\", \"keys\", cause = \"composer.modelChip\")") && !face.contains("NovaComposerDraft.modelChipDoor(") && face.contains("if (NovaChat.busy)")
        )

        // ---------- vc62 J5/J6 (owner orders 2026-11-16 17:29 +
        // 17:32 EST; corrections C1–C4 + new checks N1–N4
        // recorded in FENCE-RECORD-MUSE-LOOK-FIX5.md) ----------
        val screensSrc = File(args[1], "project/src/com/nova/agent/NovaScreens.kt").readText()
        // vc92 (owner fix-everything order 2026-11-19 + inspection
        // §3): renderTabs / wireDrawerGestures are DELETED, so the
        // two regions that were cut from them are empty by
        // construction; N3a/N3b below pin the functions' absence
        // instead of their contents.
        val tabsRegion = ""
        val gestureRegion = ""
        val backRegion = act.substring(act.indexOf("override fun onBackPressed()"))

        // N1 — the struck face elements are ABSENT from the
        // face's call sites, and the flat constructs are present.
        // (The struck drawable FUNCTIONS stay defined in NovaUi
        // for out-of-face users — C5, no correction; only their
        // chat-face call sites are struck.)
        check(
            // vc90 gate-expectation correction, pre-freeze
            // (Change 2): DP-18's chartered halo is itself
            // removed by the owner's stop-the-glow order —
            // haloBitmap is deleted from NovaUi and NO call
            // survives; the struck-drawables census now
            // covers the halo too.
            "N1a (V14 correction, DP-18; vc90 Change 2 form): no struck drawable is CALLED from NovaMainActivity (gradient ground, glass, aurora, spectrum bubble) — and the haloBitmap call is gone with the glow (Change 2)",
            !act.contains("NovaUi.groundDrawable(") && !act.contains("NovaUi.glassDrawable(") &&
                !act.contains("NovaUi.auroraDrawable(") &&
                !act.contains("NovaUi.userBubbleGradient(") &&
                act.split("NovaUi.haloBitmap(").size - 1 == 0 &&
                !act.contains("NovaUi.haloBitmap(this)?.let { glow.setImageBitmap(it) }")
        )
        check(
            // vc92 gate correction, pre-freeze (owner fix-everything
            // order 2026-11-19 + inspection §3): the tab glow's last
            // activity call site was renderTabs, now deleted; the
            // token survives through the panel's NovaUi.tabGlowHalo.
            // vc205 (RP-113-5 pre-freeze re-pin, 2026-11-30): the
            // panel call site is deleted with the TABS section
            // (owner order); the token and the primitive stand
            // DEFINED, uncalled — the leg's screens half re-pins
            // from the call site's presence to its absence; the
            // activity halves stand verbatim.
            "N1b (vc205 form): the halo/aurora views are gone from the activity and the activity calls no tabGlow directly — and no tabGlowHalo call site stands in the panel (the TABS rows are deleted; token + primitive defined, uncalled)",
            !act.contains("haloView") && !act.contains("auroraView") && !act.contains("NovaTheme.tabGlow()") &&
                !screensSrc.contains("NovaUi.tabGlowHalo(")
        )
        check(
            "N1c (vc73 flat form — gate-expectation correction, pre-freeze, Amendment 8; vc88 corrections pre-freeze — Change 23(i) markedUp flag + Change 26 herText reveal source, owner orders 2026-11-18 15:13/15:32 EST: her call site now reads selectableBody(herText, …, markedUp = true); the pinned intent — her ink via NovaTheme.chatInk() at 16sp/1.5 — is unchanged; vc170 FREEZE correction, pre-freeze — the appearance set (items 2+4) restructures HIS call site: his body is built over lines with his ink read as inkOn(hisFill) when his stored colour stands, else NovaTheme.hisInk() — the pinned intent (his body at 16f/1.5f, his ink the readable ink for his bubble, no markedUp at his site) is unchanged, only the literal's shape moved; MESSAGE-COLOURS correction, pre-freeze (owner orders 2026-11-26 06:43–06:44 EST — the four bubble/text colour picks): HER call site now passes herInk, the message-colours resolution (her font pick exactly when one stands, else inkOn over a picked background, else NovaTheme.chatInk() passed into the seam as the standing ink) — the pinned intent (her body at 16f/1.5f through the markedUp branch, her ink the readable ink for her bubble, chatInk the standing default) is unchanged, only the literal's shape moved): the flat constructs — flat root ground, flat composer card, and bubble rows for both sides (his ink via NovaUserIconLogic.inkOn(hisFill) / NovaTheme.hisInk() / her ink via the herInk resolution at 16sp/1.5; the V14_* literal copies are deleted)",
            act.contains("root.setBackgroundColor(NovaTheme.bg())") &&
                act.contains("composerCard.background = NovaUi.flatInput(this, 29)") &&
                !act.contains("NovaUi.rounded(NovaTheme.composerFill(), 29,") &&
                act.contains("val hisBody = selectableBody(") &&
                act.contains("m.optString(\"text\"), 16f,") &&
                act.contains("if (hisFill != null) NovaUserIconLogic.inkOn(hisFill) else NovaTheme.hisInk()") &&
                act.contains("selectableBody(herText, 16f, herInk, 1.5f, markedUp = true)") &&
                !act.contains("NovaUi.rounded(NovaTheme.hisBubble(), 22,") &&
                !act.contains("NovaUi.rounded(NovaTheme.herBubble(), 22,")
        )
        // N2 — the spec values are pinned in NovaTheme, both
        // themes (source pins: the host android.jar's Color is
        // a stub, so values are proved at the definition site).
        check(
            // CORRECTION, PRE-FREEZE (vc99, owner's premium-themes
            // spec, 2026-11-19, supersedes the pinned palette):
            // both modes re-valued token for token — ground
            // #212121/#FFFFFF, divider #424242/#E5E5E5, her
            // bubble = the primary surface in both modes; ink
            // and muted are KEPT (the spec does not name them).
            "N2a (vc99 premium-themes form — CORRECTION, pre-freeze, owner's premium-themes spec 2026-11-19 superseding the White Professional / Standard-Look pins): the page values as two-theme branches — ground #212121/#FFFFFF, ink #ECEEF0/#171B22 (kept), muted #9AA3AB/#667085 (kept), divider #424242/#E5E5E5, her bubble = the primary surface #212121/#FFFFFF, composer = the input ground",
            themeSrc.contains("fun bg(): Int = if (dark) Color.rgb(33, 33, 33) else Color.rgb(255, 255, 255)") &&
                themeSrc.contains("fun text(): Int = if (dark) Color.rgb(236, 238, 240) else Color.rgb(23, 27, 34)") &&
                themeSrc.contains("fun muted(): Int = if (dark) Color.rgb(154, 163, 171) else Color.rgb(102, 112, 133)") &&
                themeSrc.contains("fun hairline(): Int = if (dark) Color.rgb(66, 66, 66) else Color.rgb(229, 229, 229)") &&
                themeSrc.contains("fun herBubble(): Int = if (dark) Color.rgb(33, 33, 33) else Color.rgb(255, 255, 255)") &&
                themeSrc.contains("fun composerFill(): Int = inputBg()") &&
                themeSrc.contains("if (dark)")
        )
        check(
            // CORRECTION, PRE-FREEZE (vc99, owner's premium-themes
            // spec, 2026-11-19): the chat-accent presets are
            // RETIRED — his bubble no longer passes through the
            // preset seam and is the subtle grey surface in both
            // modes; the tab glow is no longer the unconditional
            // teal — it FOLLOWS the mode at the divider greys
            // (dark #424242 / light #E5E5E5). Faint is kept.
            "N2b (vc99 premium-themes form — CORRECTION, pre-freeze, owner's premium-themes spec 2026-11-19): faint is the derived step in both modes (dark #8F98A0 / light #687287 — nudged by the token lane so the faint pairs clear 4.5 on the new grounds, the spec's contrast-proper requirement), his bubble = the subtle grey surface in both modes (dark #2F2F2F / light #F7F7F8 — the preset seam no longer moves it), tab active = the accent / inactive = muted (colour only), and the tab glow FOLLOWS the mode at the divider greys (dark #424242 / light #E5E5E5 — the unconditional teal is retired)",
            themeSrc.contains("fun faint(): Int = if (dark) Color.rgb(143, 152, 160) else Color.rgb(104, 114, 135)") &&
                themeSrc.contains("fun hisBubble(): Int = if (dark) Color.rgb(47, 47, 47) else Color.rgb(247, 247, 248)") &&
                themeSrc.contains("fun tabGlow(): Int = if (dark) Color.rgb(66, 66, 66) else Color.rgb(229, 229, 229)") &&
                themeSrc.contains("fun tabActive(): Int = accent()") &&
                themeSrc.contains("fun tabInactive(): Int = muted()")
        )
        // N3 — the tab bar carries NO labels and the drawer
        // gesture path carries no name-reveal / lit-glow.
        check(
            "N3a (vc92 form): the tab-bar renderer is deleted — no renderTabs region exists to build label TextViews (owner fix-everything order 2026-11-19 + inspection §3)",
            !act.contains("fun renderTabs()") && tabsRegion.isEmpty()
        )
        check(
            "N3b (vc92 form): the drawer tab-gesture path is deleted with the tab bar — no wireDrawerGestures remains (owner fix-everything order 2026-11-19 + inspection §3)",
            !act.contains("fun wireDrawerGestures") && gestureRegion.isEmpty()
        )
        // N4 — the J6 overlay wiring: doors, builders, the
        // show() intercepts and the Back tier.
        check(
            // RIDER RE-PIN (owner rider 2026-11-21): her page and
            // the logo tap are REMOVED entire — the floating N is
            // a display mark only and opens nothing. The dock /
            // drawer leg of N4a stands verbatim.
            "N4a (rider form): the menu button toggles the LEFT DOCK on chat and keeps the slide-over drawer on other screens; the floating N carries NO tap (her page removed)",
            act.contains("if (screen == \"chat\") toggleDockPanel(NovaLayoutState.LEFT) else openPanel()") &&
                !act.contains("nImg.setOnClickListener") && !act.contains("fun openHer()")
        )
        check(
            // vc92 gate correction, pre-freeze (owner fix-everything
            // order 2026-11-19 + audit P-9/E-7): the Monitor overlay
            // builder/closer are DELETED with the Monitor surface;
            // N4b pins the two surviving overlay pairs and the
            // Monitor pair's absence.
            // RIDER RE-PIN (2026-11-21): the Her overlay pair is
            // DELETED with her page the same way — N4b now pins
            // the panel pair as the one surviving overlay pair
            // and both deleted pairs' absence.
            "N4b (rider form): the overlay builders exist for the surviving surface (chatsList into the drawer) — the Monitor and Her builder/closer pairs are GONE",
            act.contains("fun openPanel()") && act.contains("NovaScreens.chatsList(this, drawer)") &&
                act.contains("fun closePanel()") &&
                !act.contains("fun openHer()") && !act.contains("fun closeHer()") &&
                !act.contains("fun openMonitorScreen(") && !act.contains("fun closeMonitorScreen()")
        )
        check(
            // vc92 gate correction, pre-freeze (owner fix-everything
            // order 2026-11-19 + audit P-9/E-7): the Monitor tier of
            // Back is deleted with its surface; her + panel remain.
            // RIDER RE-PIN (2026-11-21): the Her tier of Back is
            // deleted with her page; the panel tier remains.
            "N4c (rider form): Back dismisses the panel overlay BEFORE the goBack tier — no Monitor tier, no Her tier remains",
            !backRegion.contains("closeMonitorScreen()") && !backRegion.contains("closeHer()") && backRegion.contains("closePanel()") &&
                backRegion.indexOf("closePanel()") < backRegion.indexOf("goBack()")
        )
        check(
            // vc92 gate correction, pre-freeze (owner fix-everything
            // order 2026-11-19 + audit P-9/E-7): the Monitor show()
            // branch and overlay intercept are DELETED with the
            // surface; N4d pins their absence beside the surviving
            // intercepts.
            // RIDER RE-PIN (2026-11-21): the Her show() intercept
            // is DELETED with her page the same way.
            "N4d (rider form): show() intercepts overlay re-renders for the surviving surface only — no monitorScreen branch, no monitorOverlay, no Her intercept remains",
            act.contains("if (name == \"chats\" && panelDrawer != null)") &&
                !act.contains("if (name == \"her\" && herOverlay != null)") &&
                !act.contains("monitorScreen") && !act.contains("monitorOverlay") &&
                screensSrc.contains("if (act.isPanelOpen()) act.closePanel()") &&
                !screensSrc.contains("act.openHer()")
        )

        // ---------- UI build §2 palette of record (owner
        // orders 2026-11-16 19:40/19:41 EST; UI-BUILD-SPEC §2 /
        // §5.1 T-1..T-6, §9.1 token pins) ----------
        // Every §2 value, light AND dark, asserted numerically
        // at the definition site — the same source-pin idiom as
        // N2 above (the host android.jar's Color is a stub, so
        // values are proved where they are defined, never by
        // calling the tokens on the host).
        check(
            // CORRECTION, PRE-FREEZE (vc99, owner's premium-themes
            // spec, 2026-11-19): the dark primary surface is the
            // spec's #212121; the light surface stays #FFFFFF.
            "UI T-3 (vc99 premium-themes form — CORRECTION, pre-freeze, owner's premium-themes spec 2026-11-19): surface() — dark #212121 rgb(33, 33, 33) / light #FFFFFF rgb(255, 255, 255)",
            themeSrc.contains("fun surface(): Int = if (dark) Color.rgb(33, 33, 33) else Color.rgb(255, 255, 255)")
        )
        check(
            "UI T-3 tripwire: the vc62 blue-black #0B1428 rgb(11, 20, 40) is GONE from NovaTheme (surface dark != #0B1428 regression pin)",
            !themeSrc.contains("Color.rgb(11, 20, 40)")
        )
        check(
            // CORRECTION, PRE-FREEZE (vc99, owner's premium-themes
            // spec, 2026-11-19): the spec adds the elevated-panel
            // step the token set did not have — card() now
            // delegates to the NEW surfaceElevated() token
            // (dark #303030 / light #FFFFFF), not surface().
            "UI T-3 (vc99 premium-themes form — CORRECTION, pre-freeze, owner's premium-themes spec 2026-11-19): card() delegates to surfaceElevated() (the spec's new elevated step)",
            themeSrc.contains("fun card(): Int = surfaceElevated()")
        )
        check(
            // CORRECTION, PRE-FREEZE (vc99, owner's premium-themes
            // spec, 2026-11-19): her bubble is the primary
            // surface in both modes (assistant messages wear
            // the ground, per the spec's chat section).
            "UI T-1 (vc99 premium-themes form — CORRECTION, pre-freeze, owner's premium-themes spec 2026-11-19): herBubble() — dark #212121 rgb(33, 33, 33) / light #FFFFFF rgb(255, 255, 255) (the primary surface in both modes)",
            themeSrc.contains("fun herBubble(): Int = if (dark) Color.rgb(33, 33, 33) else Color.rgb(255, 255, 255)")
        )
        check(
            // CORRECTION, PRE-FREEZE (vc99, owner's premium-themes
            // spec, 2026-11-19): the input ground IS the
            // secondary surface in both modes, carried as the
            // spec's explicit pair #2F2F2F / #F7F7F8.
            "UI T-2 (vc99 premium-themes form — CORRECTION, pre-freeze, owner's premium-themes spec 2026-11-19): inputBg() is the secondary surface — dark #2F2F2F rgb(47, 47, 47) / light #F7F7F8 rgb(247, 247, 248)",
            themeSrc.contains("fun composerFill(): Int = inputBg()") &&
                themeSrc.contains("fun inputBg(): Int = if (dark) Color.rgb(47, 47, 47) else Color.rgb(247, 247, 248)")
        )
        check(
            // CORRECTION, PRE-FREEZE (vc99, owner's premium-themes
            // spec, 2026-11-19): the secondary step is the
            // spec's pair — dark #2F2F2F / light #F7F7F8.
            "UI T-4 (vc99 premium-themes form — CORRECTION, pre-freeze, owner's premium-themes spec 2026-11-19): surfaceAlt() — dark #2F2F2F rgb(47, 47, 47) / light #F7F7F8 rgb(247, 247, 248) (the secondary step)",
            themeSrc.contains("fun surfaceAlt(): Int = if (dark) Color.rgb(47, 47, 47) else Color.rgb(247, 247, 248)")
        )
        check(
            // CORRECTION, PRE-FREEZE (vc99, owner's premium-themes
            // spec, 2026-11-19; token-core lane W5, landed): the
            // stay-dark terminal set is RE-BASED onto the new
            // dark tokens — termBg() is now the premium page
            // ground #212121 (the terminal still wears the page
            // ground; the ground itself moved).
            "UI T-5 (vc99 premium-themes form — CORRECTION, pre-freeze, owner's premium-themes spec 2026-11-19): terminalBg() aliases the terminal set — termBg() = the premium dark bg #212121 rgb(33, 33, 33) (the terminal wears the page ground)",
            themeSrc.contains("fun terminalBg(): Int = termBg()") &&
                themeSrc.contains("fun termBg(): Int = Color.rgb(33, 33, 33)")
        )
        check(
            "UI T-5 (vc73 form): terminalText() aliases the terminal set — termText() = the page ink rgb(236, 238, 240)",
            themeSrc.contains("fun terminalText(): Int = termText()") &&
                themeSrc.contains("fun termText(): Int = Color.rgb(236, 238, 240)")
        )
        check(
            "UI T-6 (vc80 form): tileText() stays re-homed on accent() (delegates, so tileText() == accent() by construction); the cyan rgb(125, 211, 252) survives ONLY as the syntaxFn token's dark step, nowhere else in NovaTheme (its light step is the darker sky rgb(3, 105, 161) — the restored light syntax set)",
            themeSrc.contains("fun tileText(): Int = accent()") &&
                themeSrc.split("Color.rgb(125, 211, 252)").size - 1 == 1 &&
                themeSrc.contains("fun syntaxFn(): Int = if (dark) Color.rgb(125, 211, 252) else Color.rgb(3, 105, 161)")
        )
        check(
            // CORRECTION, PRE-FREEZE (vc99, owner's premium-themes
            // spec, 2026-11-19): bg and hairline take the spec
            // values; text/muted/faint are KEPT (not named by
            // the spec).
            "UI §2 (vc99 premium-themes form — CORRECTION, pre-freeze, owner's premium-themes spec 2026-11-19): bg() #212121/#FFFFFF, text() #ECEEF0/#171B22 (kept), muted() #9AA3AB/#667085 (kept), faint() #8F98A0/#687287 (nudged for contrast-proper on the new grounds), hairline() #424242/#E5E5E5 — full definition lines",
            themeSrc.contains("fun bg(): Int = if (dark) Color.rgb(33, 33, 33) else Color.rgb(255, 255, 255)") &&
                themeSrc.contains("fun text(): Int = if (dark) Color.rgb(236, 238, 240) else Color.rgb(23, 27, 34)") &&
                themeSrc.contains("fun muted(): Int = if (dark) Color.rgb(154, 163, 171) else Color.rgb(102, 112, 133)") &&
                themeSrc.contains("fun faint(): Int = if (dark) Color.rgb(143, 152, 160) else Color.rgb(104, 114, 135)") &&
                themeSrc.contains("fun hairline(): Int = if (dark) Color.rgb(66, 66, 66) else Color.rgb(229, 229, 229)")
        )
        check(
            // CORRECTION, PRE-FREEZE (vc99, owner's premium-themes
            // spec, 2026-11-19): the chat-accent presets are
            // RETIRED — the bubbles no longer pass through the
            // preset seam; the user bubble is the subtle grey
            // surface in both modes.
            "UI §2 (vc99 premium-themes form — CORRECTION, pre-freeze, owner's premium-themes spec 2026-11-19): hisBubble()/userBubble() = the subtle grey surface in both modes (dark #2F2F2F / light #F7F7F8 — no preset seam); tabActive() delegates to accent() (colour only); tabInactive() = muted()",
            themeSrc.contains("fun hisBubble(): Int = if (dark) Color.rgb(47, 47, 47) else Color.rgb(247, 247, 248)") &&
                themeSrc.contains("fun userBubble(): Int = if (dark) Color.rgb(47, 47, 47) else Color.rgb(247, 247, 248)") &&
                themeSrc.contains("fun tabActive(): Int = accent()") &&
                themeSrc.contains("fun tabInactive(): Int = muted()")
        )
        check(
            // CORRECTION, PRE-FREEZE (vc99, owner's premium-themes
            // spec, 2026-11-19): accent follows the primary pair
            // and leaves the preset seam with it.
            "UI §2 (vc99 premium-themes form — CORRECTION, pre-freeze, owner's premium-themes spec 2026-11-19): accent() — dark the near-white step rgb(236, 238, 240) / light charcoal rgb(37, 43, 53), no preset seam",
            themeSrc.contains("fun accent(): Int = if (dark) Color.rgb(236, 238, 240) else Color.rgb(37, 43, 53)")
        )
        check(
            // CORRECTION, PRE-FREEZE (vc99, owner's premium-themes
            // spec, 2026-11-19): accentDeep leaves the teal
            // family with the accent — it is now the deep step
            // of the new pair (white in dark, the text charcoal
            // in light).
            "UI §2 (vc99 premium-themes form — CORRECTION, pre-freeze, owner's premium-themes spec 2026-11-19): accentDeep() — dark white rgb(255, 255, 255) / light the text charcoal rgb(23, 27, 34)",
            themeSrc.contains("fun accentDeep(): Int = if (dark) Color.rgb(255, 255, 255) else Color.rgb(23, 27, 34)")
        )
        check(
            // CORRECTION, PRE-FREEZE (vc99, owner's premium-themes
            // spec, 2026-11-19): the dark semantic values and
            // light danger are KEPT; light ok/warn are nudged
            // by the token lane (ok #157D56, warn #9F6108) so
            // their badge pairings clear 4.5 on the new grounds
            // — the spec's contrast-proper requirement.
            "UI §2 (vc99 premium-themes form — CORRECTION, pre-freeze, owner's premium-themes spec 2026-11-19): semantic ok()/danger()/warn() — dark ok #43B98B / light #157D56 (nudged), danger #FF7A6B / #B42318 (kept), warn #E6B65F / #9F6108 (nudged)",
            themeSrc.contains("fun ok(): Int = if (dark) Color.rgb(67, 185, 139) else Color.rgb(21, 125, 86)") &&
                themeSrc.contains("fun danger(): Int = if (dark) Color.rgb(255, 122, 107) else Color.rgb(180, 35, 24)") &&
                themeSrc.contains("fun warn(): Int = if (dark) Color.rgb(230, 182, 95) else Color.rgb(159, 97, 8)")
        )
        check(
            // vc90 gate-expectation correction, pre-freeze
            // (Change 3a): the call scrim's function is
            // deleted with the in-chat voice call entire —
            // the pin inverts to its absence; the drawer
            // scrim leg stands.
            // vc99 CORRECTION, PRE-FREEZE (owner's
            // premium-themes spec, 2026-11-19 — tokenisation):
            // the drawer scrim literal is TOKENISED — the
            // openPanel site now wears NovaTheme.scrimStrong()
            // (the token carries argb(120, 0, 0, 0) in
            // NovaTheme, the one colour source); the literal
            // pin moves to the token + call-site pair.
            "UI §2 keeps (vc99 tokenised form): the drawer scrim is NovaTheme.scrimStrong() at the openPanel site (the token carries argb(120, 0, 0, 0) in NovaTheme); the call scrim is GONE with the voice call (vc90 Change 3a — no callScrimAlpha remains)",
            act.contains("NovaTheme.scrimStrong()") &&
                themeSrc.contains("fun scrimStrong(): Int = Color.argb(120, 0, 0, 0)") &&
                !act.contains("fun callScrimAlpha(): Int = 115")
        )

        // UI K-1 (gate-expectation corrections, pre-freeze —
        // FENCE-RECORD-UI.md): the vc60 F1b / G2 / F3d checks
        // described the PRE-fix logo construction (a root-level
        // header column spanning the width, its own logoLp and
        // margin insets). The K-1 fix (owner evidence
        // 2026-11-16 20:24 EST) DELETED that construction: the
        // mark now lives inside the top bar's centre frame and
        // the thread host is bounded below the bar. The three
        // stale checks are struck here and replaced by the two
        // pins below, which assert the landed construction.
        check(
            // vc94 gate-expectation correction, pre-freeze
            // (2026-11-19, Defect 1): the width leg below
            // duplicated the pre-vc94 width body (34vw/150dp);
            // G1's vc94 correction moved the size of record to
            // 68dp but this duplicate literal was missed in
            // that pass. It is corrected to the same seam form
            // G1 pins — the pin's intent (the width comes from
            // floatingLogoWidthPx, at the size of record)
            // stands unchanged.
            // nova-underlogo (2026-11-21): the width literal
            // below follows G1's re-pin to the 56dp size of
            // record — same reason, same date (see G1).
            // BUILD 65 RE-PIN (as at G1 above): K-1's subject
            // inverts — the mark's parent IS the bar's centre
            // zone now (the in-header form vc131 restores), and
            // the root-level floating parenting is deleted.
            "UI K-1 (build-65 form, vc131): the mark's parent is the chat top bar's centre zone — no root-level floating logoBox survives",
            !act.contains("root.addView(logoBox, logoBoxLp)") &&
                !act.contains("logoBoxLp") &&
                act.contains("val headerMark = android.widget.ImageView(this)")
        )
        check(
            "UI K-3b (V14 correction, L1): the thread host is bounded by FLOW — it sits MATCH_PARENT inside the chat column's thread host (header above, composer below in the same column), and applyChatHostBound re-asserts exactly that (MATCH_PARENT width+height, zero top/bottom margins, no manual stack sum)",
            act.contains("threadHost?.addView(chatHost, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))") &&
                act.contains("lp.height = ViewGroup.LayoutParams.MATCH_PARENT") &&
                act.contains("lp.topMargin = 0") && act.contains("lp.bottomMargin = 0")
        )
        if (failures == 0) {
            println("THEME FIXTURE: ALL PASS")
        } else {
            println("THEME FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
