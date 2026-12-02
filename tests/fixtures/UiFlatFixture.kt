package com.nova.agent

import java.io.File

/**
 * UiFlatFixture — host proof for the UI build (owner orders
 * 2026-11-16 19:40/19:41 EST; UI-BUILD-SPEC §5 / §9.1, written
 * against the TARGET post-fix state, plus the K-2 pin from
 * W-DISCLOSE and the F-B1..F-B10 pins from W-BEHAVIOR §(c)).
 * Source-assertion style, like StarFixture/ThemeFixture: the
 * token VALUE pins live in ThemeFixture's UI section; this
 * fixture pins CALL SITES, constructions and mechanisms.
 *
 * Groups:
 *  - Call-site strikes (§5): herGradient, accentDeep (both
 *    access forms), ic_set_spark, serifText.
 *  - accent() (R-6 / P-4): the surviving allowed set cannot
 *    be enumerated mechanically with confidence — property-
 *    form TEXT sites (link spans, picker/step-detail text,
 *    the create-space row) are judgement calls the build
 *    report must name one by one. So this fixture (a) PRINTS
 *    every accent site outside NovaTheme.kt as INFO lines
 *    for the report, and (b) hard-asserts ZERO accent at the
 *    mechanically named button/toggle sites: the shared
 *    NovaUi.button primary, the NovaStepsView ask-card primary
 *    (+ the whole of NovaStepsView, which has no text-link
 *    sites at all), the jump-to-latest pill, NovaScreens'
 *    styledButton helper, and the furniture checkmark toggle.
 *  - Site constructions (§5): composer + (C-3), call pill
 *    (C-1, R-1(b) as RULED), identity cards (H-1), message
 *    rhythm (C-4), tab glyph families (C-7).
 *  - Elevation census (§9.1): every `.elevation =` assignment
 *    in project/src, printed, valued, and allow-listed.
 *  - Motion symmetry (H-6): the exact animator entries named
 *    in work/track-MOTION.md (open entry == close entry, per
 *    overlay, durations mirrored from open).
 *  - K-1 (header logo parentage): work/track-CHAT.md was NOT
 *    in the lane when this fixture was written, so the pin
 *    takes the strongest structural form available — the
 *    logo's parent chain is header -> root, and logoView is
 *    added exactly once, to root, never to the thread
 *    containers. Flagged as a dependency in the worker
 *    summary; if W-CHAT's note names a different root cause,
 *    this pin may need a companion.
 *  - K-2 (W-DISCLOSE, track-DISCLOSE.md): the render-side
 *    suppression of stored brain/disclosure step episodes.
 *    ChatSeamsFixture already pins NovaChat.kt (no
 *    "Answering on my local brain" / turnPhaseLine /
 *    brainStep there); this fixture asserts the K-2 gate
 *    itself — behaviourally, through the pure predicate —
 *    and the string's absence from CODE lines project-wide.
 *    Complementary, not a duplicate.
 *  - THINK-FIX (owner correction 2026-11-16 20:41 EST,
 *    striking the 20:38 THINK-1 model-name rule in full):
 *    the Thinking box body renders the real reasoning
 *    stream (J4 behaviour) and no model-name/brain-label
 *    supplier feeds it (see the THINK-FIX section for the
 *    dependency note).
 *  - Behavior pins (W-BEHAVIOR §(c) F-B1..F-B10): drawer
 *    doors, settings/show() dispatch completeness, scrim +
 *    footer structure, funnel integrity, the call overlay's
 *    two controls, the attach menu — and F-B9, written
 *    against the S-1/S-3 FIXES (red until W-CHAT lands them,
 *    per the gate-expectation fence). F-B2 carries ONE named
 *    exception: the "connectors" SRow key has no TITLES
 *    entry because NovaSettings.page delegates it straight
 *    to show("connectors"), whose screen carries its own
 *    title; its page-branch resolution is still asserted.
 *    NOT pinned (no honest mechanical form — they stay
 *    device gates DG-B1..B16 in track-BEHAVIOR.md): S-2
 *    inset geometry, S-4's pinned-row judgement, S-5's
 *    selection-ring re-render, S-6's hit-target feel, and
 *    every live-engine / touch-consumption behaviour.
 *
 * Usage: UiFlatFixture <tempdir> <lane-root>
 */
object UiFlatFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    /** Region from the first [start] marker to the first
     *  [end] marker after it; "" when either is absent. */
    private fun region(src: String, start: String, end: String): String {
        val i = src.indexOf(start)
        if (i < 0) return ""
        val j = src.indexOf(end, i + start.length)
        return if (j > i) src.substring(i, j) else ""
    }

    /** A top-level function's body: from its header to the
     *  next top-level fun. */
    private fun funRegion(src: String, header: String): String {
        val i = src.indexOf(header)
        if (i < 0) return ""
        val j = src.indexOf("\n    fun ", i + header.length)
        return if (j > i) src.substring(i, j) else src.substring(i)
    }

    private fun occurrences(src: String, needle: String): Int =
        src.split(needle).size - 1

    @JvmStatic
    fun main(args: Array<String>) {
        val lane = File(args[1])
        val srcRoot = File(lane, "project/src")
        val allFiles = srcRoot.walkTopDown()
            .filter { it.isFile && (it.extension == "kt" || it.extension == "java") }
            .toList()
        val texts = allFiles.associate { it.name to it.readText() }
        fun src(name: String) = texts[name] ?: ""

        val act = src("NovaMainActivity.kt")
        // UI integration (coordinator): tree-wide text + the
        // engineAnswer region for the THINK-FIX feed-side pins
        // at the end of main().
        val allCode = allFiles.joinToString("\n") { it.readText() }
        val fbText = src("NovaFallback.kt")
        val iFbE = fbText.indexOf("fun engineAnswer")
        val engineFb = if (iFbE >= 0) fbText.substring(iFbE, minOf(iFbE + 6000, fbText.length)) else ""
        val screens = src("NovaScreens.kt")
        val stepBox = src("NovaStepsView.kt")
        val ui = src("NovaUi.kt")
        val settings = src("NovaSettings.kt")
        val call = src("NovaCall.kt")

        val accentPattern = Regex("""\.accent\b|accent\s*\(\s*\)""")

        // ---------- call-site strikes (§5) ----------
        val herGradLines = allFiles.flatMap { f ->
            f.readText().lines().filter { it.contains("herGradient(") }
        }
        check(
            "UI H-1: herGradient( has zero call sites in project/src — herGradient appears nowhere in NovaScreens.kt (no definition, no call sites) [vc71 glass fence correction — sign-off = owner adoption 2026-11-17 15:51 EST]",
            herGradLines.isEmpty() && !screens.contains("fun herGradient(")
        )
        val nonThemeText = allFiles.filter { it.name != "NovaTheme.kt" }
            .joinToString("\n") { it.readText() }
        check(
            "UI P-3: accentDeep() (function-call form) has zero call sites in project/src outside its NovaTheme.kt definition",
            !Regex("""accentDeep\s*\(\s*\)""").containsMatchIn(nonThemeText)
        )
        check(
            "UI P-3: .accentDeep (property form — t.accentDeep / theme.accentDeep) has zero call sites in project/src outside NovaTheme.kt",
            !Regex("""\.accentDeep\b""").containsMatchIn(nonThemeText)
        )
        check(
            "UI P-5: ic_set_spark has zero references in project/src (both Settings rows re-pointed to the neutral ic_set_* family)",
            allFiles.sumOf { occurrences(it.readText(), "ic_set_spark") } == 0
        )
        val serifLines = allFiles.flatMap { f ->
            f.readText().lines().filter { it.contains("serifText(") }
        }
        check(
            "UI P-7: serifText( has zero call sites in project/src — the only remaining occurrence is its definition in NovaUi.kt (defined, uncalled)",
            serifLines.size == 1 && serifLines.single().contains("fun serifText(")
        )

        // ---------- accent() (R-6 / P-2 / P-4) ----------
        // Every surviving site is printed for the build
        // report's allowed-set census (see the header note on
        // why the allowed set is not hard-coded).
        for (f in allFiles) {
            if (f.name == "NovaTheme.kt") continue
            f.readText().lines().forEachIndexed { idx, line ->
                if (accentPattern.containsMatchIn(line)) {
                    println("INFO accent-site ${f.name}:${idx + 1}: ${line.trim().take(110)}")
                }
            }
        }
        // UI PANEL F1–F4 (Goldfish FACE seat): the accent
        // allowed set is now ENUMERATED — the battery may never
        // again pass over an unlisted survivor. Allowed, and
        // only these (vc71 glass census, grep-verified against
        // project/src): the URLSpan link colour in
        // NovaMainActivity.selectableBody (P-4/G23, real
        // tappable links), NovaConnectors' LINK_BLUE (the
        // row-action text link), and NovaScreens' active
        // chat-row rim (glassPanel(act, 16, NovaTheme.accent())).
        // Removed in vc71: the composer send button (now
        // NovaUi.glassCircleMic + NovaTheme.micInk()), the vc70
        // herPage pill tint/stroke builders (deleted; her seg
        // pills now glassPrimary/glassPanel), and the preview
        // panel entry (its ACCENT now reads NovaTheme.primary(),
        // not accent()).
        val accentAllowed = mapOf(
            // BUILD 65 addition (the self-drive + voice build):
            // the header talk-back phone's idle ink — the chip
            // wears the theme accent at rest (danger red in call,
            // text ink muted) through NovaTalkBack.headerFace's
            // ink role, rendered in renderTalkBackChips. A
            // chartered lane surface in the theme accent, added
            // to the enumerated set with reason, in the vc87 form.
            // BUILD 90 addition (parent sign-off SO-182-3, granted
            // 2026-11-27 at the vc182 bake): the call-sight camera
            // face's ink in NovaMainActivity — :1789 the Flip
            // control's text colour and :5143 the camera chip's
            // on-state ink. A chartered lane surface in the theme
            // accent, added to the enumerated set with reason, in
            // the vc87 form.
            // BUILD 93 RE-PIN (2026-11-27): the voice strip
            // deletes the live call entire — NovaTalkBack and
            // the call-sight face are GONE, and with them the
            // two NovaMainActivity accent sites those additions
            // enumerated (the Flip control's text colour and
            // the camera chip's on-state ink). The enumerated
            // set shrinks by exactly those two sites; the link
            // colour sites stand. Build 93 / the voice strip
            // is the authority for this re-pin.
            "NovaMainActivity.kt" to listOf("setLinkTextColor(theme.accent)", "\"accent\" -> theme.accent"),
            "NovaConnectors.kt" to listOf("NovaTheme.accent()"),
            "NovaScreens.kt" to listOf("rowLayout.background = NovaUi.flatPanel(act, 16, NovaTheme.accent())"),
            // vc87 union addition: vc83's calendar card count dots
            // (NovaCalendarCard) — a chartered lane surface in the
            // theme accent, added to the enumerated set with reason.
            "NovaCalendarCard.kt" to listOf("NovaTheme.accent()"),
            // vc99 CORRECTION, pre-freeze (premium-themes charter,
            // owner's spec 2026-11-19; platform-leakage fix, W1
            // landmine 7c): NovaMark's Markdown link colour —
            // NovaMark overlays every URLSpan's range with a
            // ForegroundColorSpan in the theme accent, so markup
            // links wear NovaTheme.accent() instead of the
            // platform URLSpan colour. The site is NovaMark's
            // URLSpan overlay, enumerated by its exact
            // construction; any other NovaMark accent site
            // still fails this check. The gate's intent — no
            // unenumerated accent consumers — is unchanged.
            "NovaMark.kt" to listOf("ForegroundColorSpan(NovaTheme.accent())")
        )
        val accentViolations = mutableListOf<String>()
        for (f in allFiles) {
            if (f.name == "NovaTheme.kt") continue
            f.readText().lines().forEachIndexed { idx, line ->
                val t = line.trim()
                // V14 adjudication: block-comment OPENERS (/** …)
                // are comments too — the v14 tree carries two doc
                // comments that NAME accent() (NovaScreens' DP-8
                // contract note, NovaMainActivity's token note);
                // they are not call sites. The set-equality below
                // still governs every CODE line at full strictness.
                if (t.startsWith("//") || t.startsWith("*") || t.startsWith("/*")) return@forEachIndexed
                if (accentPattern.containsMatchIn(line)) {
                    val ok = accentAllowed[f.name]?.any { line.contains(it) } == true
                    if (!ok) accentViolations.add("${f.name}:${idx + 1}: ${t.take(90)}")
                }
            }
        }
        accentViolations.forEach { println("INFO accent-violation $it") }
        check(
            "UI PANEL: the accent() call-site set EQUALS the enumerated allowed set — selectableBody's link colour + Connectors LINK_BLUE + NovaScreens' active chat-row flatPanel rim (NovaUi.flatPanel(act, 16, NovaTheme.accent())) + NovaMark's Markdown-link overlay (ForegroundColorSpan(NovaTheme.accent()), vc99 premium-themes correction, pre-freeze); any new accent site anywhere fails this check [vc71 glass fence correction — sign-off = owner adoption 2026-11-17 15:51 EST]",
            accentViolations.isEmpty()
        )
        val buttonRegion = region(ui, "fun button(", "\n    fun input(")
        check(
            "UI P-2: accent is gone from the shared primary-button helper NovaUi.button (no accent in the helper at all)",
            buttonRegion.isNotEmpty() && !buttonRegion.contains("accent")
        )
        val primaryBlock = region(buttonRegion, "if (primary)", "} else")
        check(
            "UI P-2 (vc73 flat form — gate-expectation correction, pre-freeze, Amendment 8): NovaUi.button delegates — primary wears flatPrimary(ctx, NovaTheme.Radius.MEDIUM) with onPrimary ink, secondary wears flatSecondary(ctx, NovaTheme.Radius.MEDIUM)",
            primaryBlock.contains("b.background = flatPrimary(ctx, NovaTheme.Radius.MEDIUM)") &&
                primaryBlock.contains("b.setTextColor(NovaTheme.onPrimary())") &&
                buttonRegion.contains("b.background = flatSecondary(ctx, NovaTheme.Radius.MEDIUM)")
        )
        check(
            "UI P-2/P-3: NovaStepsView carries zero accent in any form (no text-link sites exist in the steps renderer; its primaries and running state are chrome and re-point to ink)",
            !accentPattern.containsMatchIn(stepBox) && !Regex("""\.accentDeep\b""").containsMatchIn(stepBox)
        )
        // vc91 gate-expectation correction, pre-freeze: the ask card moved to NovaCards.kt (verbatim) in the vc91 renderer split; its region ends at secureTabCard there.
        val askRegion = region(src("NovaCards.kt"), "fun askCard(", "fun secureTabCard(")
        check(
            "UI P-2 (vc73 flat form — gate-expectation correction, pre-freeze, Amendment 8): the ask-card primary button wears NovaUi.flatPrimary at the scale radius — NovaUi.flatPrimary(act, NovaTheme.Radius.MEDIUM) at the NovaCards primary site (vc91: re-homed from the deleted step box)",
            askRegion.contains("b.background = NovaUi.flatPrimary(act, NovaTheme.Radius.MEDIUM)")
        )
        val nmpRegion = region(act, "val nmp = ", "newMsgPill = nmp")
        check(
            "UI P-2: accent is gone from the jump-to-latest pill site (val nmp … newMsgPill = nmp) — a filled control is not a text link",
            nmpRegion.isNotEmpty() && !accentPattern.containsMatchIn(nmpRegion)
        )
        val styledRegion = funRegion(screens, "fun styledButton(")
        check(
            "UI P-2: accent is gone from NovaScreens.styledButton (the screens' hand-rolled button helper)",
            styledRegion.isNotEmpty() && !accentPattern.containsMatchIn(styledRegion)
        )
        val toggleLines = screens.lines().filter { it.contains("\"✓\"") || it.contains("↩") }
        check(
            "UI P-2: the NovaScreens furniture checkmark toggle glyph (✓/↩) exists and no such line carries accent (toggle-ON re-pointed to ink)",
            toggleLines.isNotEmpty() && toggleLines.none { it.contains("accent") }
        )

        // ---------- site constructions (§5) ----------
        val plusRegion = region(act, "val attachBtn", "inputRow.addView(attachBtn")
        check(
            "UI C-3: the composer + site carries NO background construction — no .background assignment, no NovaUi.circle(, no NovaUi.rounded( at the attachBtn site",
            plusRegion.isNotEmpty() && !plusRegion.contains(".background") &&
                !plusRegion.contains("NovaUi.circle(") && !plusRegion.contains("NovaUi.rounded(")
        )
        val plusDecl = plusRegion.lines().firstOrNull { it.contains("val attachBtn") } ?: ""
        check(
            "UI C-3: the composer + glyph itself is bare ink at 24 — its declaration line reads the ink token (theme.text / NovaTheme.text()) at size 24, not muted at 20",
            plusDecl.contains("\"+\"") && plusDecl.contains("24") &&
                (plusDecl.contains("theme.text") || plusDecl.contains("NovaTheme.text()"))
        )
        // Region bound note (V14 adjudication): the pill now joins
        // the bar WITH layout params — top.addView(voiceBtn, …) —
        // so the old ")" end marker never matched and the region
        // read empty. Bound at the real call form.
        val voiceRegion = region(act, "val voiceBtn = LinearLayout(this)", "top.addView(voiceBtn,")
        // V14 correction (pre-freeze, fence FENCE-RECORD-V14-FACE.md):
        // DP-16 (2026-11-16 22:26 EST) strikes the R-1(b) hairline
        // pill — the call control is v14's FILLED pill (#26262B dark
        // / #ECEEF2 light) holding TWO halves, phone + "…". The three
        // pins below assert that form at the same strictness.
        check(
            "UI C-1 (vc66 F9 form — the call pill is REMOVED from the header, owner ruling 2026-11-17 03:17 EST): no voiceBtn site exists to tint a glyph, and the bright literal rgb(41, 121, 255) stays struck from the whole activity",
            !act.contains("voiceBtn") &&
                !act.contains("Color.rgb(41, 121, 255)")
        )
        check(
            "UI C-1 (vc67 form): the header chips' fill is the composer token — hdrFill = NovaTheme.composerFill() (the input ground: #0C1018 dark / #F8FAFC light), and the V14_PANEL_FILL_* literal definitions are DELETED",
            act.contains("val hdrFill = NovaTheme.composerFill()") &&
                !act.contains("private val V14_PANEL_FILL_DARK") &&
                !act.contains("private val V14_PANEL_FILL_LIGHT")
        )
        check(
            // vc90 gate-expectation correction, pre-freeze
            // (Change 3a): startCall is deleted with the
            // in-chat voice call entire — it no longer
            // "stays callable"; showChatMenu survives and
            // Share chat remains a labeled panel row (the
            // Call row is gone — Vc88OpenMenuFixture pins
            // that side).
            "UI C-1 (vc66 F9 form; vc90 Change 3a form): the pill construction is gone entirely, and startCall is gone with the voice call — showChatMenu survives as a function",
            !act.contains("voiceBtn.background") &&
                !act.contains("callHalf") && !act.contains("dotsHalf") &&
                !act.contains("fun startCall()") && act.contains("private fun showChatMenu()")
        )
        // V14 correction (DP-12): herCard is DELETED — the identity
        // cards are v14Card (page card: v14 page ramp fill + hairline
        // border, radius 14). The pins follow the new helper at the
        // same strictness (exact construction + exact fill/border
        // values at their definition sites).
        val herCardRegion = region(screens, "fun v14Card(", "parent.addView(card, lp)")
        val idPaneForH1 = region(screens, "private fun herIdentityPane(", "private fun herProfileEdit(")
        check(
            "UI H-1 (vc73 flat form — gate-expectation correction, pre-freeze, Amendment 8): the identity-card site's background delegates to the flat card — NovaUi.flatCard(act, NovaTheme.Radius.MEDIUM) at the v14Card site",
            herCardRegion.contains("card.background = NovaUi.flatCard(act, NovaTheme.Radius.MEDIUM)")
        )
        check(
            // vc92 gate correction, pre-freeze (owner fix-everything
            // order 2026-11-19 + audit D-12): pageCardColor /
            // pageCardBorder were definition-only helpers (zero
            // callers) and are DELETED; v14Card's fill/border live
            // in NovaUi.flatCard itself (pinned by the check above).
            // The gradient/ink halves of this pin stand unchanged.
            // RE-PIN (owner rider 1, 2026-11-21 17:27 EST,
            // unified-loop build): the identity pane is
            // DELETED with her page, so the pane-contents
            // clause retires; the card halves stand (v14Card
            // is a keeper, used by other surfaces).
            "UI H-1 (vc92 form; rider-1 re-pin): the cards carry no gradient — v14Card has no herGradient and delegates to NovaUi.flatCard; the dead pageCardColor/pageCardBorder helpers are GONE",
            herCardRegion.isNotEmpty() && !herCardRegion.contains("herGradient") &&
                !screens.contains("fun pageCardColor(") && !screens.contains("fun pageCardBorder(") &&
                idPaneForH1.isEmpty()
        )
        val msgRegion = funRegion(act, "private fun messageView(")
        val padIdx = msgRegion.indexOf("wrap.setPadding(")
        val padCall = if (padIdx >= 0) msgRegion.substring(padIdx, minOf(padIdx + 110, msgRegion.length)) else ""
        val padDpNums = Regex("""NovaUi\.dp\(this, (\d+)\)""").findAll(padCall)
            .map { it.groupValues[1].toInt() }.toList()
        val rhythmConsts = Regex("""val ([A-Z][A-Z_0-9]*)\s*=\s*26\b""").findAll(act)
            .map { it.groupValues[1] }.toList()
        check(
            "UI C-4 (V14 correction, DP-1): the message rhythm at the plain-row wrap site sums to 16dp — wrap.setPadding's NovaUi.dp values total 16 (8 above + 8 below; bubbles are gone, rows are plain text)",
            padDpNums.isNotEmpty() && padDpNums.sum() == 16 && padDpNums == listOf(8, 8)
        )
        // C-7: the tab icons pin filled-when-active /
        // outline-when-inactive. vc92 form below: the pins sit on
        // the panel (the only tab-row renderer left).
        // vc92 gate correction, pre-freeze (owner fix-everything
        // order 2026-11-19 + app inspection §3): renderTabs is
        // DELETED (it always no-opped — its tabBar was never
        // mounted), so the C-7 pins move to the surface that
        // renders tab rows now: the left panel in NovaScreens,
        // which resolves each tab's icon through
        // NovaPanelLogic.tabIcon (filled base for chat/ideas when
        // current, the base name otherwise) — and the activity
        // carries no tab-bar renderer at all.
        check(
            "UI C-7 (vc92 form): tab rows render in the PANEL — NovaScreens resolves icons via NovaPanelLogic.tabIcon with the chat/ideas filled forms, and NovaMainActivity has no renderTabs/tabBar left",
            !act.contains("fun renderTabs()") && !act.contains("lateinit var tabBar") &&
                screens.contains("NovaPanelLogic.tabIcon(id)") &&
                screens.contains("\"ic_tab_chat_filled\"") && screens.contains("\"ic_tab_ideas_filled\"")
        )

        // ---------- elevation census (§9.1) ----------
        val elevRegex = Regex("""([A-Za-z_][A-Za-z0-9_]*)\.elevation\s*=\s*(.*)""")
        val elevProbe = elevRegex.containsMatchIn("probe.elevation = NovaUi.dp(act, 0).toFloat()")
        data class ElevHit(val file: String, val receiver: String, val value: Int?)
        val elevHits = mutableListOf<ElevHit>()
        for (f in allFiles) {
            for (line in f.readText().lines()) {
                val m = elevRegex.find(line) ?: continue
                val rhs = m.groupValues[2].trim()
                val value = Regex("""dp\([^,]*,\s*(\d+)""").find(rhs)?.groupValues?.get(1)?.toInt()
                    ?: if (rhs in setOf("0", "0f", "0.0f")) 0 else null
                elevHits.add(ElevHit(f.name, m.groupValues[1], value))
                println("INFO elevation-hit ${f.name}: ${m.groupValues[1]}.elevation = $rhs")
            }
        }
        check(
            "UI §9.1 elevation census: every remaining .elevation assignment in project/src parses to value 0 (the census probe matches, so an empty hit list is a true negative, not a broken grep)",
            elevProbe && elevHits.all { it.value == 0 }
        )
        val elevAllowed = mapOf(
            "NovaMainActivity.kt" to setOf("back", "sendBtn"), // vc87 union: vc82's bare send button carries a zero elevation assignment — flat, struck-set member by enumeration
            // vc92 (owner fix-everything order 2026-11-19 + audit
            // P-9/E-7): the Monitor pill + monBack sites leave the
            // struck list with the deleted Monitor surface.
            "NovaScreens.kt" to setOf("panelBack"),
            // DEFECT-FIX FREEZE RE-PIN, pre-freeze (2026-11-22): NovaUi.button gains the vc82 press-lift strip
            // (defect 5, Track 5 §3.3 — b.elevation = 0f beside stateListAnimator = null + pressClean), value 0
            // like every struck site; the site joins the list by name.
            "NovaUi.kt" to setOf("b")
            // vc90 correction, pre-freeze (Change 3a): the NovaCall
            // entry (pill + controls) leaves the struck-site list
            // with the call overlay itself — the file no longer
            // ships, so it can contribute no hits.
        )
        check(
            "UI §9.1 elevation census: every hit sits on the named struck-site list (NovaMainActivity page back disc + vc82 sendBtn; NovaScreens panelBack — the Monitor pill/monBack sites are deleted in vc92) — any other hit fails here and is named in the INFO lines above",
            elevHits.all { elevAllowed[it.file]?.contains(it.receiver) == true }
        )
        check(
            "UI §9.1 elevation census (vc92 form): the hit list is no larger than the struck set — at most 8 assignments total (vc87 union: +1 for vc82's sendBtn, all zero), and ZERO receiver-'pill' hits in NovaScreens (the Monitor pills are deleted)",
            elevHits.size <= 8 &&
                elevHits.count { it.file == "NovaScreens.kt" && it.receiver == "pill" } == 0
        )

        // ---------- H-6 motion symmetry (entries per
        // work/track-MOTION.md) ----------
        val openPanelR = funRegion(act, "fun openPanel()")
        val closePanelR = funRegion(act, "fun closePanel()")
        val openHerR = funRegion(act, "fun openHer()")
        val closeHerR = funRegion(act, "fun closeHer()")
        // vc92 (owner fix-everything order 2026-11-19 + audit
        // P-9/E-7): openMonitorScreen / closeMonitorScreen are
        // DELETED with the Monitor surface — the H-6 Monitor legs
        // below are retired with them.
        check(
            "UI H-6: the drawer close invokes the same animator entry as open — drawer.animate().translationX, setDuration(220) both ways, scrim fading via scrim.animate().alpha(0f) on close",
            openPanelR.contains("drawer.animate().translationX(0f)") && openPanelR.contains("setDuration(220)") &&
                closePanelR.contains("drawer.animate().translationX(-drawerWidth") &&
                closePanelR.contains("setDuration(220)") && closePanelR.contains("scrim?.animate()?.alpha(0f)")
        )
        check(
            // RIDER RE-PIN (owner rider 2026-11-21): her page and
            // its rising-sheet pair are DELETED entire — the H-6
            // her-page symmetry leg retires into the pair's
            // absence (the vc92 Monitor form).
            "UI H-6 (rider form): the her-page open/close pair is GONE with the page — no openHer, no closeHer remains to animate",
            openHerR.isEmpty() && closeHerR.isEmpty() &&
                !act.contains("fun openHer()") && !act.contains("fun closeHer()")
        )
        check(
            "UI H-6 (rider form): the surviving close defers its removeView to the animation's end (withEndAction in closePanel) — the Monitor and Her closes are deleted with their surfaces",
            closePanelR.contains("withEndAction") &&
                !act.contains("fun closeMonitorScreen()") && !act.contains("fun closeHer()")
        )

        // ---------- K-1: header logo parentage (CORRECTED at
        // integration: the original pin described the PRE-fix
        // vc62 construction — W-FIXTURES wrote it before
        // work/track-CHAT.md landed in the lane. The landed K-1
        // fix parents the mark in the top bar's centre frame
        // (headerCentre); the corrected pins live in the
        // THINK-FIX/DOTS-1/SCROLL-1/K-1 block at the end of
        // main(). Gate-expectation correction, pre-freeze;
        // reason + sign-off in FENCE-RECORD-UI.md. ----------

        // ---------- K-2 (W-DISCLOSE): stored brain-step
        // suppression ----------
        check(
            "UI K-2 (RIDER 2 label correction 2026-11-22): stepRendersInThread(\"brain\") == false - a stored brain/disclosure step episode passes no gate (pure record-machinery predicate; Rider 2: no step renders into the chat at all)",
            !NovaStepsView.stepRendersInThread("brain")
        )
        // vc75 GATE-EXPECTATION CORRECTION (coordinator sign-off,
        // pre-freeze): the two DP-9 checks below pinned the V14
        // retirement of in-thread step rendering. The owner's
        // orders of 2026-11-18 07:44–07:53 EST (steps back inside
        // her chat messages; vc75 as its own build) supersede
        // DP-9: the predicate now admits every type except
        // "brain". The brain pin above is unchanged and stands.
        // Listed in FENCE-RECORD-VC75.md with its reason.
        check(
            "UI K-2 (vc75 revival; RIDER 2 label correction 2026-11-22): stepRendersInThread admits tool steps again - \"tool\", \"pc\", \"search\" and \"step\" all pass the record-machinery gate (the vc75 claim of rendering inside her chat messages is superseded by Rider 2: the gate stands as machinery, unrendered in the chat)",
            listOf("tool", "pc", "search", "step").all { NovaStepsView.stepRendersInThread(it) }
        )
        check(
            // vc92 gate-expectation correction, pre-freeze
            // (fix 1, owner screenshots 2026-11-19): the
            // predicate's definition gains the "model"
            // exclusion — the deciding step was emitted with
            // type "model" and slipped past the brain-only
            // exclusion, rendering per turn with the MODEL
            // tag. The vc75 revival's admission of tool steps
            // stands; both planner/model spellings are now
            // excluded.
            "UI K-2 (vc75 revival, vc92 fix 1 form): the predicate's definition is the revival with the brain AND model exclusions standing — fun stepRendersInThread(type: String): Boolean = type != \"brain\" && type != \"model\" in NovaStepsView.kt",
            stepBox.contains("fun stepRendersInThread(type: String): Boolean = type != \"brain\" && type != \"model\"")
        )
        // vc91 gate correction, pre-freeze (2026-11-18, owner
        // LAW 22:23 EST — the steps + thinking form, exact
        // way): the K-2 source-shape check that stood here
        // (episodesView's "step" branch gates
        // col.addView(stepRow(act, e)) through the predicate,
        // in that order) is EXCISED with its surface: the
        // vc91 law deletes the old row renderer
        // root-and-branch; steps now render inside the
        // Working dropdown under the same predicate, whose
        // BEHAVIOUR is pinned by the two K-2 predicate checks
        // directly above and by Vc91StepsLawFixture. No
        // source-shape pin replaces the deleted call.
        val answeringCodeLines = allFiles.flatMap { f ->
            f.readText().lines().filter { line ->
                val t = line.trim()
                line.contains("Answering on") &&
                    !t.startsWith("*") && !t.startsWith("//") && !t.startsWith("/*")
            }
        }
        check(
            "UI K-2: no CODE line in project/src carries \"Answering on\" — the string survives only inside the K-2 doc comment in NovaStepsView.kt (ChatSeamsFixture pins NovaChat.kt; this is the project-wide code-line form)",
            answeringCodeLines.isEmpty()
        )
        check(
            "UI K-2: no brain-typed step emitter survives in project/src — zero emit(\"brain\" / emitTool(\"brain\" occurrences",
            allFiles.sumOf { occurrences(it.readText(), "emit(\"brain\"") + occurrences(it.readText(), "emitTool(\"brain\"") } == 0
        )

        // ---------- Behavior pins (W-BEHAVIOR §(c),
        // F-B1..F-B10) ----------
        val uiFiles12 = listOf(
            "NovaMainActivity.kt", "NovaScreens.kt", "NovaScreens2.kt",
            "NovaSettings.kt", "NovaSettings2.kt", "NovaStepsView.kt",
            "NovaLogin.kt",
            "NovaSettingsPicker.kt", "NovaAttach.kt"
        )
        val panelBottomR = funRegion(screens, "fun panelBottomRow(")
        check(
            "BEHAVIOR F-B1 (vc87 union form): the drawer footer's Search door is wired to its real target — pill.setOnClickListener { act.show(\"search\") } — and the Settings door is PRESENT and wired (vc80's full Settings supersedes the vc73 removal; act.show(\"settings\") lives in NovaScreens)",
            screens.contains("pill.setOnClickListener { act.show(\"search\") }") &&
                screens.contains("show(\"settings\")")
        )
        check(
            "BEHAVIOR F-B1: the drawer footer's pencil starts a new chat and lands on it — NovaChat.newChat() precedes act.show(\"chat\") in panelBottomRow",
            panelBottomR.contains("NovaChat.newChat()") && panelBottomR.contains("act.show(\"chat\")") &&
                panelBottomR.indexOf("NovaChat.newChat()") < panelBottomR.indexOf("act.show(\"chat\")")
        )
        val circleBtnR = funRegion(screens, "fun panelCircleButton(")
        check(
            "BEHAVIOR F-B1: panelCircleButton forwards its tap for real — b.setOnClickListener { onTap() } in its body (the funnel under the footer circles)",
            circleBtnR.contains("b.setOnClickListener { onTap() }")
        )
        // F-B2/F-B3 shared extraction: Settings aliases, page
        // branches and titles, straight from NovaSettings.
        val aliasesRegion = region(settings, "private val ALIASES = mapOf(", ")")
        val aliases = Regex("""\"([a-z]+)\"\s*to\s*\"([a-z]+)\"""").findAll(aliasesRegion)
            .associate { it.groupValues[1] to it.groupValues[2] }
        val settingsPageR = funRegion(settings, "fun page(")
        val pageBranches = Regex("""\"([a-z]+)\"\s*->""").findAll(settingsPageR)
            .map { it.groupValues[1] }.toSet()
        val titlesRegion = region(settings, "private val TITLES = mapOf(", "private val ALIASES")
        val titleKeys = Regex("""\"([a-z]+)\"\s*to\s*\"""").findAll(titlesRegion)
            .map { it.groupValues[1] }.toSet()
        val srowKeys = Regex("""SRow\("([a-z]+)"""").findAll(settings)
            .map { it.groupValues[1] }.toSet()
        val srowUnresolvedBranch = srowKeys.filter { (aliases[it] ?: it) !in pageBranches }
        val srowUnresolvedTitle = srowKeys.filter { (aliases[it] ?: it) !in titleKeys }
        for (k in srowUnresolvedBranch) println("INFO F-B2 unresolved-branch SRow key: $k")
        for (k in srowUnresolvedTitle) println("INFO F-B2 no-TITLES-entry SRow key: $k")
        check(
            "BEHAVIOR F-B2 (vc87 union form — Settings RESTORED by vc80, superseding the vc73 removal): NovaSettings.kt exists and its category machinery is LIVE — every CATEGORIES key resolves to a page() branch and a real pageTitle (the anti-dead-Settings pin, union form; vc80's architecture is CATEGORIES/page/pageTitle, not the vc73 SRow/ALIASES/TITLES form the original pin read)",
            settings.isNotEmpty() && NovaSettings.CATEGORIES.isNotEmpty() &&
                NovaSettings.CATEGORIES.all { cat -> pageBranches.contains(cat.key) && NovaSettings.pageTitle(cat.key) != "Settings" }
        )
        val showR = funRegion(act, "fun show(name: String")
        val showBranches = (
            Regex("""\"([a-zA-Z]+)\"\s*->""").findAll(showR).map { it.groupValues[1] } +
                Regex("""name == "([a-zA-Z]+)"""").findAll(showR).map { it.groupValues[1] }
            ).toSet()
        val showTargets = uiFiles12.flatMap { name ->
            Regex("""show\("([a-zA-Z]+)"""").findAll(src(name)).map { it.groupValues[1] }.toList()
        }.toSet()
        val showUnresolved = showTargets - showBranches
        for (t in showUnresolved) println("INFO F-B3 unresolved show() target: $t")
        check(
            "BEHAVIOR F-B3: every show(\"…\") literal across the UI files of record resolves to a branch (or an overlay intercept) in NovaMainActivity.show — no navigation target renders an empty page",
            showTargets.isNotEmpty() && showUnresolved.isEmpty()
        )
        val setpageTargets = uiFiles12.flatMap { name ->
            Regex("""show\("setpage",\s*"([a-z]+)"""").findAll(src(name)).map { it.groupValues[1] }.toList()
        }.toSet()
        val setpageUnresolved = setpageTargets.filter { (aliases[it] ?: it) !in pageBranches }
        for (t in setpageUnresolved) println("INFO F-B3 unresolved setpage target: $t")
        check(
            // vc92 phase-2 merge gate correction, pre-freeze (2026-11-19): the vc73-form
            // premise — Settings removed, so no setpage door may survive — was superseded
            // by vc80's restored Settings (the F-B2 pin directly above already carries
            // that vc87-union correction); vc92 Lane H's import leg and the Memory page
            // legitimately land through show("setpage", "memory"). The pin now asserts
            // F-B3's surviving substance: every setpage literal target RESOLVES to a
            // real page() branch — no Settings sub-page target renders an empty page.
            "BEHAVIOR F-B3 (vc92 form): every show(\"setpage\", \"…\") literal across the UI files resolves to a page() branch in NovaSettings",
            setpageUnresolved.isEmpty()
        )
        check(
            "BEHAVIOR F-B4 (V14 correction, DP-15): the drawer stack is scrim-then-drawer — openPanel carries scrim.setOnClickListener { closePanel() }, adds the scrim to the host BEFORE the drawer, sizes the drawer at 0.84 of the screen capped at 340dp (v14 drawer), and builds NovaScreens.chatsList(this, drawer) into it",
            openPanelR.contains("scrim.setOnClickListener { closePanel() }") &&
                openPanelR.contains("0.84") && openPanelR.contains("NovaUi.dp(this, 340)") &&
                openPanelR.contains("NovaScreens.chatsList(this, drawer)") &&
                openPanelR.indexOf("host.addView(scrim") >= 0 &&
                openPanelR.indexOf("host.addView(scrim") < openPanelR.indexOf("host.addView(drawer")
        )
        val chatsListR = funRegion(screens, "fun chatsList(")
        check(
            "BEHAVIOR F-B4: the drawer footer is pinned OUTSIDE the scroll — chatsList takes its inner from scrollBox(act, box) and only then box.addView(panelBottomRow(act)), so the footer can never scroll away",
            chatsListR.contains("scrollBox(act, box)") && chatsListR.contains("box.addView(panelBottomRow(act))") &&
                chatsListR.indexOf("scrollBox(act, box)") < chatsListR.indexOf("box.addView(panelBottomRow(act))")
        )
        val tickR = funRegion(act, "private fun tickChrome()")
        check(
            // BUILD 65 RE-PIN (2026-11-23, pre-freeze; parent
            // sign-off — vc131's stale pins): the floating logo
            // is retired entire (vc131); the hazard F-B5 guarded
            // has no subject left. The leg now pins the merged
            // tick: its drive keys off the in-bar mark's
            // visibility, and no logoView predicate survives.
            "BEHAVIOR F-B5 (build-65 form): no floating logo stands in tickChrome — the tick keys off the in-bar mark (headerMarkImg) and no logoView predicate survives",
            tickR.contains("headerMarkImg?.visibility") && !tickR.contains("logoView.visibility")
        )
        val emptyHandler = Regex(
            """setOn(Click|LongClick)Listener\s*\{\s*(//[^\n]*|/\*.*?\*/)?\s*\}""",
            RegexOption.DOT_MATCHES_ALL
        )
        check(
            "BEHAVIOR F-B6: no dead handlers in the UI files of record — zero empty or comment-only setOnClickListener / setOnLongClickListener bodies, and zero TODO markers",
            uiFiles12.all { name ->
                !emptyHandler.containsMatchIn(src(name)) && !src(name).contains("TODO")
            }
        )
        check(
            "BEHAVIOR F-B7: the NovaUi.button funnel wires its lambda — b.setOnClickListener { onClick() } in NovaUi.button (one pin under ~200 funnel call sites)",
            buttonRegion.contains("b.setOnClickListener { onClick() }")
        )
        val rowR = funRegion(screens, "fun row(")
        val actionBtnR = funRegion(screens, "fun actionButton(")
        check(
            "BEHAVIOR F-B7 (vc71 glass form — gate-expectation correction, pre-freeze, sign-off = owner adoption 2026-11-17 15:51 EST): the NovaScreens funnels forward their lambdas — row() carries r.setOnClickListener { onTap() } and actionButton() forwards onTap through its OWN primary button (b.setOnClickListener { onTap() } on the NovaUi.flatPrimary(act, NovaTheme.Radius.MEDIUM) construction; the NovaUi.button delegation is superseded, the forwarding is not)",
            rowR.contains("r.setOnClickListener { onTap() }") &&
                actionBtnR.contains("b.setOnClickListener { onTap() }") &&
                actionBtnR.contains("b.background = NovaUi.flatPrimary(act, NovaTheme.Radius.MEDIUM)")
        )
        // vc90 gate-expectation correction, pre-freeze (owner order
        // 2026-11-18 20:45 EST, Change 3a): BEHAVIOR F-B8 stood here —
        // it pinned the call overlay's exact listener set (hang-up +
        // mute + the scrim's interrupt tap). The overlay is REMOVED
        // entire with the in-chat voice call, so the pin is retired
        // with its surface and replaced by the absence pin below
        // (src() reads "" for a file the tree no longer carries).
        check(
            "BEHAVIOR F-B8 RETIRED (vc90 Change 3a): the call overlay ships no code — NovaCall is removed entire",
            call.isEmpty()
        )
        // F-B9 is written against the S-1/S-3 FIXES (W-CHAT,
        // behind K-4) — red until they land, per the
        // gate-expectation fence; W-BEHAVIOR named both red by
        // design of the audit.
        val renderChatR = funRegion(act, "private fun renderChat()")
        check(
            "BEHAVIOR F-B9 (S-1 fix pin): the jump-to-latest pill is stood down with the overlays — at least one of the renderChat / tickChrome / openPanel regions guards newMsgPill with anyOverlayOpen() (the stand-down the logo already has)",
            listOf(renderChatR, tickR, openPanelR).any {
                it.contains("newMsgPill") && it.contains("anyOverlayOpen()")
            }
        )
        check(
            "BEHAVIOR F-B9 (S-3 fix pin): the drawer container consumes its own gaps — openPanel sets drawer.isClickable = true (the NovaCall scrim pattern), so footer-gap taps no longer fall through to the scrim and close the drawer",
            openPanelR.contains("drawer.isClickable = true")
        )
        // V14 adjudication: the region must start at the ATTACH
        // menu (showAttachMenu) — a second menuRow funnel (the
        // DP-16 chat menu in showChatMenu) now precedes it in the
        // file, and the first-occurrence bound captured that
        // funnel instead. The attach funnel itself is unchanged:
        // dlg.dismiss() still precedes act() in its listener.
        val menuRowR = region(act, "private fun showAttachMenu()", "menuRow(\"ic_line_camera\"")
        check(
            "BEHAVIOR F-B10: the attach menu offers exactly its four real doors — menuRow( calls labelled Camera, Photos, Videos and Files in NovaMainActivity",
            listOf("Camera", "Photos", "Videos", "Files").all { label ->
                Regex("""menuRow\("[^"]+",\s*"[^"]+",\s*"$label"""").containsMatchIn(act)
            }
        )
        check(
            "BEHAVIOR F-B10: the attach-menu funnel dismisses before it acts — dlg.dismiss() precedes act() in menuRow's click listener",
            menuRowR.contains("dlg.dismiss()") && menuRowR.contains("act()") &&
                menuRowR.indexOf("dlg.dismiss()") < menuRowR.indexOf("act()")
        )

        // ---------- THINK-FIX (owner CORRECTION 2026-11-16
        // 20:41 EST, striking THINK-1 in full) ----------
        // The model-name-in-the-Thinking-box rule (20:38 EST)
        // was a misread and is STRUCK — no check in this
        // fixture asserts a model-name display. The corrected
        // rule: the Thinking box body renders the REAL
        // reasoning stream (the vc62 J4 behaviour), and NO
        // model-name / brain-label supplier feeds the thinking
        // body. Pinned at the one display site
        // (NovaStepsView.thinkingOpen) in source-assertion form:
        // the J4 feed stands verbatim, and no assignment-label
        // read of any shape appears in the render path.
        // DEPENDENCY: W-THINKING's corrected note
        // (work/track-THINKING.md, re-investigating the
        // thinking path per route) had NOT landed when this
        // pin was written; if it names a feed-side mechanism
        // (e.g. a route whose thoughtStatus writes a label
        // into the episode), a companion pin belongs beside
        // this one at integration — flagged in the summary.
        val thinkRegion = funRegion(stepBox, "fun thinkingOpen(")
        val labelTokens = listOf(
            "labelOf(", "barLabels(", "providerLabel(", "modelLabel",
            "thinkingModel", "assignedModel", "turnModel", "currentModel",
            "displayModel", "brainLabel", "pick()",
            "optString(\"model\")", "optString(\"modelLabel\")"
        )
        val labelHit = labelTokens.firstOrNull { thinkRegion.contains(it) }
        println("INFO THINK-FIX label-supplier read in thinkingOpen: ${labelHit ?: "none (required)"}")
        check(
            "THINK-FIX: the Thinking box header stays \"Thinking\" — thinkingOpen still builds its title from the \"Thinking\" literal (J4 behaviour)",
            thinkRegion.contains("NovaUi.text(act, \"Thinking\"")
        )
        check(
            // vc90 gate-expectation correction, pre-freeze
            // (Change 10): the body still renders the REAL
            // reasoning stream — the episode's own text — now
            // through the typewriter seam: the visible body is
            // thinkingRevealPrefix(words, elapsed), a literal
            // prefix of that same text, growing to the whole.
            // vc92 gate-expectation correction, pre-freeze
            // (fix 3, owner screenshots 2026-11-19): the read
            // now goes through the null guard — thinkingOpen
            // feeds its body from thinkingWordsFor(e), the
            // seam that reads the episode's text and returns
            // "" for a null/blank/literal-"null" record, so
            // the word "null" can never reach the view. The
            // pin's substance (the body is the episode's real
            // reasoning, through the typewriter) stands.
            "THINK-FIX (vc90 Change 10 form; vc92 fix 3 form): the Thinking box body renders the REAL reasoning stream — thinkingOpen feeds its body from the episode's reasoning text through the vc92 null guard (val words = thinkingWordsFor(e)) and the typewriter reveal prefix",
            thinkRegion.contains("val words = thinkingWordsFor(e)") &&
                thinkRegion.contains("thinkingRevealPrefix(words")
        )
        check(
            "THINK-FIX: no model-name / brain-label supplier feeds the thinking body — thinkingOpen contains no assignment-label read (no labelOf / barLabels / providerLabel / pick() / model-field read of any shape)",
            labelHit == null
        )

        check(
            "UI THINK-FIX (feed side): no status/label supplier feeds the Thinking box — NovaSteps.kt has no thoughtStatus definition or call (the substitution supplier is removed, not just uncalled)",
            !src("NovaSteps.kt").contains("fun thoughtStatus") &&
                !allCode.contains("thoughtStatus(")
        )
        check(
            "UI THINK-FIX (feed side): the local leg feeds the box NOTHING — NovaFallback.engineAnswer's region contains no NovaSteps.thought write and no labelOf( (the engine has no reasoning channel; the box honestly shows the plain header)",
            !engineFb.contains("NovaSteps.thought") && !engineFb.contains("labelOf(")
        )
        check(
            // vc145 gate-expectation correction, pre-delivery (build 53
            // freeze): the chartered thinking filter splits each of the
            // three streaming legs into a visible-chunk write plus a
            // tail-flush write (the filter's per-leg seam, tails flushed
            // at leg end), so the four reasoning feeds of the old pin
            // now write through SEVEN call sites — the same four feeds
            // (3 legs x chunk+tail + the tool-round narration filtered
            // whole), every site writing FILTER OUTPUT ONLY. The pin's
            // intent stands and is strengthened below: no site may write
            // a raw chunk again. Sign-off: the build-53 freeze charter
            // (thinking filter scope); recorded in FREEZE-REPORT.md.
            // EPISODE 39 RE-PIN (owner order, 2026-11-26 07:17 EST):
            // the seven feeds now route through ONE guard helper —
            // NovaChat.thoughtGuarded — which runs the Episode 39
            // echo guard (NovaThinkingFilter.dropEchoes over the
            // turn's read corpus) before the single remaining
            // NovaSteps.thought( write. The pin's intent is
            // strengthened, not relaxed: exactly one write site
            // exists, and the seven feeds reach it only through
            // the guard — any new caller is a new feed and must
            // justify itself as reasoning, through the guard.
            "UI THINK-FIX (feed side): exactly ONE NovaSteps.thought( write stands in NovaChat — inside the Episode 39 guard helper — and the seven reasoning feeds reach it only as thoughtGuarded( calls (6 over a call's corpus + the narration round's own)",
            occurrences(allCode, "NovaSteps.thought(") == 1 &&
                occurrences(src("NovaChat.kt"), "NovaSteps.thought(") == 1 &&
                occurrences(src("NovaChat.kt"), "thoughtGuarded(echoCorpus,") +
                    occurrences(src("NovaChat.kt"), "thoughtGuarded(echoCorpusFor(ctx, msgs),") == 7
        )
        check(
            "UI THINK-FIX (feed side): no thought( site writes raw model text — the old raw writes (thought(chunk) / thought(cleanText)) are GONE; every write carries filter output",
            !src("NovaChat.kt").contains("NovaSteps.thought(chunk)") &&
                !src("NovaChat.kt").contains("NovaSteps.thought(cleanText)")
        )
        check(
            // GATES seat F10 label correction (pre-freeze): the
            // field deliberately SURVIVES as an inert View?
            // declaration (assigned only null); what is struck
            // is the dots class and any live assignment.
            "UI DOTS-1: the animated typing dots are GONE from the face — no TypingDotsView class remains in NovaMainActivity, the retained typingDotsView field is inert (View?-typed, assigned only null), and NovaChat.typingDotAlpha is removed from the tree",
            !act.contains("TypingDotsView") &&
                act.contains("private var typingDotsView: View? = null") &&
                act.lines().filter { it.contains("typingDotsView =") }.all { it.contains("= null") } &&
                !allCode.contains("fun typingDotAlpha")
        )
        check(
            "UI DOTS-1: the live-reply surface renders streamed text only — renderChat's busy branch keys on streamingText.isNotEmpty() with NO typingActive render branch",
            act.contains("if (NovaChat.busy && NovaChat.streamingText.isNotEmpty())") &&
                !act.contains("else if (NovaChat.typingActive)")
        )
        check(
            "UI SCROLL-1: the follow threshold is the named G6 value — NovaMainActivity declares CHAT_NEAR_BOTTOM_DP = 48",
            act.contains("CHAT_NEAR_BOTTOM_DP = 48")
        )
        check(
            "UI SCROLL-1: renderChat routes its scroll application through the pure follow seams — chatFollowAtBottom( is called (sampling + listener) and chatFollowAction( decides the applied action",
            // Build 54 freeze re-pin P-2 (parent sign-off
            // 2026-11-23, FENCE-RECORD): location only — the
            // live follow sampling now lives in the standing
            // RecyclerView's scroll listener in
            // ensureChatRecycler, through the model's
            // followAtBottom seam; chatFollowAction still
            // decides the applied action in renderChat.
            act.contains("NovaChatListModel.followAtBottom(") && act.contains("chatFollowAction(")
        )
        check(
            // BUILD 65 RE-PIN (as at F-B5 above): K-1's subject
            // inverts under vc131 — the mark's parent IS the
            // bar's centre zone; the root-level floating
            // parenting is deleted entire.
            "UI K-1 (build-65 form, vc131): the mark's parent is the chat top bar's centre zone — root.addView(logoBox, logoBoxLp) is DELETED entire",
            !act.contains("root.addView(logoBox, logoBoxLp)") &&
                !act.contains("logoBoxLp") &&
                act.contains("val headerMark = android.widget.ImageView(this)")
        )
        check(
            "UI K-1: logoView is never added to the thread containers — no chatHost / column / scroll addView of logoView",
            !act.contains("chatHost.addView(logoView") &&
                !act.contains("column.addView(logoView") && !act.contains("scroll.addView(logoView")
        )

        val herStatusR = funRegion(screens, "fun herStatus()")
        // V14 adjudication (DP-12): herCard and herIdentityEdit are
        // DELETED (their contents re-homed inline in herIdentityPane),
        // so the old region bounds read empty. The regions are
        // re-bounded at the real next siblings — herIdentityPane ends
        // at herProfileEdit; herProfileEdit ends at the furniture
        // section (storeArray — vc74: the LIB_GROUPS bound died
        // with the Library). identityEditR now names the inline
        // home of the old Edit-door contents (the identity pane
        // itself), which is what I3 pins.
        val identityPaneR = region(screens, "private fun herIdentityPane(", "private fun herProfileEdit(")
        val identityEditR = region(screens, "private fun herIdentityPane(", "private fun herProfileEdit(")
        val profileEditR = region(screens, "private fun herProfileEdit(", "private fun storeArray(")
        val monitorPaneR = region(screens, "private fun herMonitorPane(", "private fun herIdentityPane(")
        val monitorIntoR = funRegion(screens, "fun monitorInto(")
        check(
            "UI F-T1: every platform RadioButton/CheckBox in the settings/connectors/screens files carries the ink toggle tint within 3 lines of construction (platform accent struck), and NovaScreens defines inkToggleTint from theme.text/theme.muted",
            listOf("NovaSettings2.kt", "NovaScreens.kt", "NovaScreens2.kt", "NovaConnectors.kt", "NovaLogin.kt").all { fn ->
                val lines = src(fn).lines()
                lines.withIndex().all { (i, l) ->
                    if (Regex("""(RadioButton\(act\)|CheckBox\(act\))""").containsMatchIn(l)) {
                        (0..3).any { k -> lines.getOrNull(i + k)?.contains("buttonTintList") == true }
                    } else true
                }
            } && screens.contains("fun inkToggleTint(") && screens.contains("intArrayOf(act.theme.text, act.theme.muted)")
        )
        check(
            // vc93 gate-expectation correction, pre-freeze
            // (2026-11-19, Lane B6): the vc93 A3-16 repair
            // moved the connectors catalogue card off the
            // hard-coded 22 literal onto the radius scale
            // (NovaTheme.Radius.MEDIUM); the flat-finish
            // truth stands, the literal is stale.
            "UI F-T2 (vc87 union form; vc93 A3-16 form): the connectors cards wear the flat finish — connectorsCard NovaUi.flatCard(act, NovaTheme.Radius.MEDIUM), connectors search pill NovaUi.flatInput(act, 999); the settingsCard leg is PRESENT with NovaSettings.kt (vc80)",
            settings.isNotEmpty() &&
                src("NovaConnectors.kt").contains("card.background = NovaUi.flatCard(act, NovaTheme.Radius.MEDIUM)") &&
                src("NovaConnectors.kt").contains("searchRow.background = NovaUi.flatInput(act, 999)")
        )
        // vc74 (R-5 pre-freeze re-pin): UI F-T3 (Spaces icon
        // catalogue) and UI F-T4 (Spaces view tabs) are RETIRED —
        // SPACE_LINE_ICONS and spacePage are deleted with Spaces
        // (charter item 2). Absence is censused by
        // Vc74RemovalCensusFixture.
        check(
            "UI F-T5: Connectors tiles are off the logo-blue — no NovaTheme.tile() call in NovaConnectors.kt, and the brandTile fallback is the neutral surfaceAlt",
            src("NovaConnectors.kt").lines().filter { !it.trim().startsWith("//") }.none { it.contains("NovaTheme.tile()") } &&
                region(src("NovaConnectors.kt"), "fun brandTile(", "// ---------- home").contains("surfaceAlt")
        )
        check(
            "UI fix pass (vc73 flat form): the jump-to-latest pill is a flat primary circle with onPrimary ink, not accent — NovaMainActivity builds it with NovaUi.flatCircle(this, NovaTheme.primary()) and NovaUi.text(this, \"↓\", 17f, NovaTheme.onPrimary(), bold = true), and no circle(this, theme.accent) construction remains",
            act.contains("nmp.background = NovaUi.flatCircle(this, NovaTheme.primary())") &&
                act.contains("val nmp = NovaUi.text(this, \"↓\", 17f, NovaTheme.onPrimary(), bold = true)") &&
                !act.contains("NovaUi.circle(this, theme.accent)")
        )
        check(
            // RE-PIN (owner rider 1, 2026-11-21 17:27 EST,
            // unified-loop build): her page is REMOVED
            // entire — herStatus and its status line are
            // deleted with it; the S1/S2 pins invert to the
            // machinery's absence.
            "UI HER-1 S1 (rider-1 removal form): herStatus is GONE with her page — no status function, no \"is ready\" line anywhere in NovaScreens",
            herStatusR.isEmpty() && !screens.contains("fun herStatus(") && !screens.contains("\"is ready\"")
        )
        check(
            "UI HER-1 S2 (rider-1 removal form): no status line is built or refreshed — the live-loop status write is deleted with the page",
            !screens.contains("statusLine.text = herStatus()") &&
                !screens.contains("val statusLine = NovaUi.text(act, herStatus()")
        )
        check(
            // vc94 gate-expectation correction, pre-freeze
            // (Order 9, owner 2026-11-19 07:44 EST): the MEMORY
            // card is REMOVED from her page ("remove the memory
            // from there cuz I have it in settings") — TWO
            // v14Cards (identity / SOUL) and ONE care tag remain;
            // the SOUL card shows the documented soul
            // (mdDoc("SOUL.md")) read-only, no edit option. The
            // memory store and Settings › Memory are untouched
            // (pinned in Vc94HerPageFixture).
            "UI HER-1 I1 (rider-1 removal form, 2026-11-21): the Identity surface is GONE with her page — no identity pane, no inline cards, no Edit-profile door stands in NovaScreens",
            identityPaneR.isEmpty() && !screens.contains("fun herIdentityPane(") &&
                screens.lines().filter { !it.trim().startsWith("//") }.none { it.contains("herEditingProfile") }
        )
        check(
            "UI HER-1 I2 (V14 correction, DP-12 — re-pinned after the region re-bound above made this check read the real pane for the first time): nothing UNCHARTERED renders on the Identity surface — no signed-in block, no account session read, no Google-link door (it lives in the profile editor), no forget zone in herIdentityPane (the inline inputs/memories/SOUL text the old pin forbade ARE the DP-12 surface now, pinned in I1/I3)",
            listOf("Signed in as", "sessionAccount", "pendingFirebaseLink", "Forget").none { identityPaneR.contains(it) }
        )
        check(
            // RE-PIN (owner rider 1, 2026-11-21 17:27 EST):
            // the inline identity editor is deleted with the
            // pane — I3 inverts to its absence. (The named
            // consequence stands in the fence: her name /
            // character edit has no other door; first-run
            // name capture at onboarding is untouched.)
            "UI HER-1 I3 (rider-1 removal form): the inline identity editor is GONE — no identity-edit region stands in NovaScreens",
            identityEditR.isEmpty() &&
                screens.lines().filter { !it.trim().startsWith("//") }.none { it.contains("herEditing") }
        )
        check(
            // RE-PIN (owner rider 1, 2026-11-21 17:27 EST):
            // the profile editor is deleted with her page —
            // P1 inverts to its absence (the named
            // consequence stands in the fence: profile edit
            // had no other door since vc73).
            "UI HER-1 P1 + S-5 (rider-1 removal form): the profile editor is GONE — no profile-edit region, no paintDots ring stands in NovaScreens",
            profileEditR.isEmpty() && !screens.contains("fun herProfileEdit(") &&
                !screens.contains("fun paintDots()")
        )
        check(
            // vc92 gate correction, pre-freeze (owner fix-everything
            // order 2026-11-19 + audit P-9/E-7): the Monitor pane and
            // page are DELETED entire — M1 inverts to their absence.
            "UI HER-1 M1 (vc92 form): the Monitor pane and Monitor page are GONE — no herMonitorPane / monitorInto / monitorSessionsInto regions remain in NovaScreens",
            monitorPaneR.isEmpty() && monitorIntoR.isEmpty() &&
                !screens.contains("fun herMonitorPane(") && !screens.contains("fun monitorInto(") &&
                !screens.contains("monitorSessionsInto")
        )
        check(
            // vc92 gate correction, pre-freeze (owner fix-everything
            // order 2026-11-19 + audit P-9/E-7): her pill lists ONE
            // view now — identity; the monitor pill is deleted.
            // vc93 gate-expectation correction, pre-freeze
            // (2026-11-19, Lane B6): the pill LIST itself is
            // gone with the Monitor pane — herPage now forces
            // herPane to "identity" (the only pane) instead
            // of rendering a one-entry pill row. The pinned
            // truth (identity is the only view) stands in the
            // stronger shipped form.
            // RE-PIN (owner rider 1, 2026-11-21 17:27 EST):
            // her page itself is deleted — there is no pane
            // left to force; M2 inverts to the page's absence.
            "UI HER-1 M2 (rider-1 removal form): her page is GONE entire — no herPage, no forced pane stands in NovaScreens",
            !screens.contains("fun herPage(") &&
                screens.lines().filter { !it.trim().startsWith("//") }.none { it.contains("herPane") }
        )
        // vc73: the three UI MON-1 behavioural pins on
        // NovaMonitor's pure functions were RETIRED with
        // NovaMonitor (PC-remote stack removal, owner order
        // 2026-11-18). vc92: the DP-14 source pin below is itself
        // retired — the status pill view and renderMonStatus are
        // DELETED with the Monitor surface (audit D-8/P-9).

        check(
            // vc92 gate correction, pre-freeze (owner fix-everything
            // order 2026-11-19 + audit D-8/P-9): renderMonStatus and
            // the Monitor status pill are DELETED with the surface.
            "UI MON-1 (vc92 form): the Monitor status machinery is GONE — no renderMonStatus, no monitorStatusView in NovaScreens",
            !screens.contains("renderMonStatus") && !screens.contains("monitorStatusView")
        )

        // ---------- GATES seat pins (Goldfish GATES seat,
        // pre-freeze): owner-ordered constructions that landed
        // with no check now pin at the same strength as the
        // rest of the battery. K-3a / K-4 / F3d / SCROLL-1
        // behaviour / MON-1 wiring / §6 hue-cycle. ----------
        check(
            "UI GATES K-3a (V14 correction, DP-22 — placement semantics verified unchanged in the new paint): the reaction badge renders BELOW his message as its own row in the wrap — badgeLp.topMargin is +3dp and the badge is added to wrap with badgeLp (never to the message body), in its DP-22 mine form reactionBadge(reaction, mine = true)",
            msgRegion.contains("badgeLp.topMargin = NovaUi.dp(this, 3)") &&
                msgRegion.contains("wrap.addView(reactionBadge(reaction, mine = true), badgeLp)")
        )
        check(
            "UI GATES K-3a: the struck on-bubble form is gone — messageView contains no -7dp overlap margin anywhere",
            !msgRegion.contains("dp(this, -7)")
        )
        check(
            // vc104 gate correction, pre-freeze (owner order
            // 2026-11-19 18:22 EST, Scope A — the terminal's
            // command line must be usable keyboard up or down):
            // the DP-6 concession now stands down while the
            // terminal's own input holds focus, so the dock is
            // not hidden from under the field being typed into.
            // The struck K-4 constructions stay absent and the
            // concession's guard is pinned in its new exact form.
            "UI GATES K-4 (V14 correction, DP-6/L2 — K-4 is STRUCK; vc107 form): keyboard UP hides NO tab row (there is none) and NEVER flushes the composer — both K-4 constructions are absent from the tree; the vc104 bottom-dock concession is DELETED with the dock (no dock hides for the IME anymore — there is nothing below the chat column but the composer strip, which simply rides above the keyboard)",
            !act.contains("val wantTabVis = if (imeBottom > 0) View.GONE else View.VISIBLE") &&
                !act.contains("val wantComposerBottom = if (imeBottom > 0) 0 else NovaUi.dp(this, 10)") &&
                !act.contains("NovaTerminalPanel") &&
                // vc107 battery-1 correction, pre-freeze: the
                // fourth leg as first written named a visibility
                // line that exists in no tree (the post-panel
                // chrome function toggles NO visibility at all).
                // Re-pinned to the shipped mechanism that replaced
                // the struck constructions: the face column rides
                // above the IME on the NovaInsets clearance.
                act.contains("val lift = NovaInsets.bottomClearance(sysBottomInset, imeBottom)")
        )
        check(
            "UI GATES K-4 (vc66 form — owner ruling 2026-11-17 03:23 EST, handles never touch the chat bar): the stack does NOT count the bottom (terminal) dock at all — the terminal lives INSIDE the chat column above the composer strip, so composerStackHeight starts from the column's own bottom padding; no bottomDock term and no tab-bar term remains in the sum",
            !act.contains("bottomDock?.let { if (it.visibility == View.VISIBLE) h += it.height }") &&
                !act.contains("h += tabBar.height") &&
                act.contains("faceColumn?.let { h += it.paddingBottom }")
        )
        check(
            "UI GATES F3d (restored): the status-bar inset is APPLIED, not just read — the top bar's top padding is 8dp + sysTopInset, so the thread can never slide under the status bar (K-3b class)",
            act.contains("topBar.setPadding(NovaUi.dp(this, 16), NovaUi.dp(this, 8) + sysTopInset")
        )
        check(
            "UI GATES SCROLL-1 (behavioural): chatFollowAtBottom's truth table — at the bottom and within the 48dp-class threshold follow; beyond it do not (called on the host)",
            NovaMainActivity.chatFollowAtBottom(1000, 500, 1500, 48) &&
                NovaMainActivity.chatFollowAtBottom(960, 500, 1500, 48) &&
                !NovaMainActivity.chatFollowAtBottom(900, 500, 1500, 48) &&
                NovaMainActivity.chatFollowAtBottom(0, 500, 400, 48)
        )
        check(
            "UI GATES SCROLL-1 (behavioural): chatFollowAction's matrix — chat change never forces; a non-following reader is RESTORED (never yanked); following + count growth or in-place growth goes to bottom; following + no growth restores (called on the host)",
            NovaMainActivity.chatFollowAction("bottom", following = true, contentGrewInPlace = false, chatChanged = true) == "none" &&
                NovaMainActivity.chatFollowAction("bottom", following = false, contentGrewInPlace = true, chatChanged = false) == "restore" &&
                NovaMainActivity.chatFollowAction("bottom", following = true, contentGrewInPlace = false, chatChanged = false) == "bottom" &&
                NovaMainActivity.chatFollowAction("restore", following = true, contentGrewInPlace = true, chatChanged = false) == "bottom" &&
                NovaMainActivity.chatFollowAction("restore", following = true, contentGrewInPlace = false, chatChanged = false) == "restore"
        )
        check(
            // vc92 gate correction, pre-freeze (owner fix-everything
            // order 2026-11-19 + audit D-8/P-9/E-7): the whole
            // Monitor status surface is DELETED — the pin now
            // asserts the absence of every one of its parts.
            "UI GATES MON-1 (vc92 form): the Monitor status surface is GONE entire — no MonitorBubble, no status pill view, no renderMonStatus, no monitorStatusView in NovaScreens",
            !screens.contains("MonitorBubble") &&
                !screens.contains("monitorStatusView") &&
                occurrences(screens, "renderMonStatus(") == 0
        )
        check(
            // vc90 gate-expectation correction, pre-freeze
            // (Change 2): the hue cycle was the animation
            // this pin protected; the owner's stop-the-glow
            // order removes it entire — the pin inverts: no
            // hue-cycle call exists at the logo site or
            // anywhere in the activity.
            "UI GATES §6 (vc90 Change 2 form): NO animation drives the logo — the working-state hue cycle call is gone from NovaMainActivity entire",
            !act.contains("logoIv.setColorFilter(NovaUi.hueCycleFilter(") &&
                !act.contains("setColorFilter(NovaUi.hueCycleFilter(")
        )

        if (failures == 0) {
            println("UI FLAT FIXTURE: ALL PASS")
        } else {
            println("UI FLAT FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
