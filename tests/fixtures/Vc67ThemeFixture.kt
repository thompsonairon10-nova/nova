package com.nova.agent

import java.io.File

/**
 * Vc67ThemeFixture — host proof for vc67 Workstream M (owner
 * adoptions 2026-11-17 06:04 + 06:07 EST): the PROFESSIONAL
 * theme pair as complete token sets, the Appearance
 * setting, the button-class audit, the retired-palette audit,
 * and the stay-dark exception.
 *
 * vc80 form (gate-expectation corrections, pre-freeze,
 * owner order 2026-11-18 08:27 EST superseding the vc73
 * Amendments 12/13 fixed-dark pin): the Professional pair
 * is REPLACED by the standard look in BOTH themes; the
 * light halves and the Appearance pick are RESTORED. The
 * M1 checks below pin the dark values and the true light
 * values per mode. The M3 section asserts the restored
 * pick's shape: the theme branch present and the pick
 * persisted by the Appearance page. Token values are still
 * resolved from the NovaTheme SOURCE (the
 * Vc66ThemeFixture resolver pattern).
 *
 * vc93 A4-16(a) gate-expectation correction, pre-freeze
 * (2026-11-19): the vc80-era M3 prose claimed "no System
 * mode" — factually false against the shipped code since
 * vc88 Change 9: the Appearance pick is THREE-WAY (Dark /
 * Light / System), and NovaTheme.applyFromStore implements
 * "system" -> deviceNight() (pinned behaviourally by
 * Vc88ThemeFixture). M3 is reworded to that truth below;
 * no value pin is weakened. Provenance correction in the
 * same pass: the DARK values the M1 pins hold are the
 * vc73 Amendment 8 STANDARD-LOOK values (the shipped
 * values), NOT the vc67 Midnight Professional values the
 * old section heading named. Whether Midnight or
 * Standard-Look SHOULD be the dark of record (audit
 * question A4-1) is an open owner decision — this fixture
 * pins the shipped values and settles nothing about it.
 *
 * Usage: Vc67ThemeFixture <tempdir> <lane-root>
 */
object Vc67ThemeFixture {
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
        val themeSrc = File(srcDir, "NovaTheme.kt").readText()

        // ---------- source token resolver (Vc66 pattern) ----------
        val funBodies = HashMap<String, String>()
        for (m in Regex("""fun (\w+)\(\): Int = (.+)""").findAll(themeSrc)) {
            funBodies[m.groupValues[1]] = m.groupValues[2].trim()
        }
        fun rgbOf(r: Int, g: Int, b: Int): Int = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
        fun evalToken(name: String, dark: Boolean, depth: Int = 0): Int {
            if (depth > 6) return Int.MIN_VALUE
            var body = funBodies[name] ?: return Int.MIN_VALUE
            val ifM = Regex("""if \(dark\) (.+) else (.+)""").find(body)
            if (ifM != null) body = if (dark) ifM.groupValues[1].trim() else ifM.groupValues[2].trim()
            val rgbM = Regex("""Color\.rgb\((\d+), (\d+), (\d+)\)""").find(body)
            if (rgbM != null) return rgbOf(rgbM.groupValues[1].toInt(), rgbM.groupValues[2].toInt(), rgbM.groupValues[3].toInt())
            val argbM = Regex("""Color\.argb\((\d+), (\d+), (\d+), (\d+)\)""").find(body)
            if (argbM != null) return (argbM.groupValues[1].toInt() shl 24) or (argbM.groupValues[2].toInt() shl 16) or (argbM.groupValues[3].toInt() shl 8) or argbM.groupValues[4].toInt()
            if (body.startsWith("Color.WHITE")) return -1
            if (body.startsWith("Color.BLACK")) return -16777216
            val delM = Regex("""(\w+)\(\)""").find(body)
            if (delM != null) return evalToken(delM.groupValues[1], dark, depth + 1)
            return Int.MIN_VALUE
        }

        // ---------- DARK values: the vc73 Amendment 8 STANDARD-LOOK values, as shipped ----------
        // (Provenance corrected vc93 A4-16(a), pre-freeze,
        // 2026-11-19: these pins hold the shipped
        // Standard-Look dark values exactly. They are NOT
        // the vc67 Midnight Professional values, and the
        // Midnight-vs-Standard-Look question (A4-1) stays
        // an open owner decision — see the header.)
        // CORRECTION, PRE-FREEZE (vc99, owner's premium-themes
        // spec, 2026-11-19, supersedes the pinned palette —
        // the long-open A4-1 palette question closes by
        // replacement): the M1 pins below hold the SPEC
        // values in both modes. Dark: bg/surface #212121,
        // secondary/input #2F2F2F, divider #424242, primary
        // the near-white step. Light: bg #FFFFFF, secondary/
        // input #F7F7F8, divider #E5E5E5. Values the spec
        // does not name (text, muted, primaryPressed,
        // secondaryText, the dark semantic set, the badge
        // grounds) are KEPT at their pins; faint,
        // borderStrong and the light ok/warn inks were
        // re-based by the token lane against the new
        // grounds (contrast proper) and their pins follow
        // the landed values, noted at each pin.
        check(
            "M1 premium grounds (dark): bg #212121, surface #212121, card = the elevated step #303030 (card delegates to the spec's new surfaceElevated), input #2F2F2F (vc99 — CORRECTION, pre-freeze, premium-themes spec 2026-11-19)",
            evalToken("bg", true) == rgbOf(33, 33, 33) &&
                evalToken("surface", true) == rgbOf(33, 33, 33) &&
                evalToken("card", true) == rgbOf(48, 48, 48) &&
                evalToken("inputBg", true) == rgbOf(47, 47, 47) &&
                evalToken("composerFill", true) == rgbOf(47, 47, 47)
        )
        check(
            "M1 premium actions (dark): primary the near-white step #ECEEF0, secondary fill = the secondary surface #2F2F2F, secondary surface #2F2F2F, divider #424242 (vc99 — CORRECTION, pre-freeze, premium-themes spec 2026-11-19)",
            evalToken("primary", true) == rgbOf(236, 238, 240) &&
                evalToken("secondaryFill", true) == rgbOf(47, 47, 47) &&
                evalToken("surfaceAlt", true) == rgbOf(47, 47, 47) &&
                evalToken("hairline", true) == rgbOf(66, 66, 66)
        )
        check(
            "M1 standard-look inks + semantics: text #ECEEF0, secondary #9AA3AB, success #43B98B, warning #E6B65F",
            evalToken("text", true) == rgbOf(236, 238, 240) &&
                evalToken("muted", true) == rgbOf(154, 163, 171) &&
                evalToken("ok", true) == rgbOf(67, 185, 139) &&
                evalToken("warn", true) == rgbOf(230, 182, 95)
        )

        // ---------- LIGHT (vc80 restored): the light evaluation returns the standard-look LIGHT values ----------
        check(
            "M1 premium light grounds (vc99 — CORRECTION, pre-freeze, owner's premium-themes spec 2026-11-19 superseding White Professional): bg #FFFFFF, card #FFFFFF (the elevated step is white in light), input #F7F7F8",
            evalToken("bg", false) == rgbOf(255, 255, 255) &&
                evalToken("surface", false) == rgbOf(255, 255, 255) &&
                evalToken("card", false) == rgbOf(255, 255, 255) &&
                evalToken("inputBg", false) == rgbOf(247, 247, 248) &&
                evalToken("composerFill", false) == rgbOf(247, 247, 248)
        )
        check(
            "M1 premium light actions (vc99 — CORRECTION, pre-freeze, premium-themes spec 2026-11-19): primary CHARCOAL #252B35 (pressed #111827, kept), secondary fill #F7F7F8 (text #273142, kept); onPrimary FOLLOWS the mode — white on the light charcoal primary, charcoal #171B22 on the dark near-white primary (was white in both evaluations)",
            evalToken("primary", false) == rgbOf(37, 43, 53) &&
                evalToken("primaryPressed", false) == rgbOf(17, 24, 39) &&
                evalToken("secondaryFill", false) == rgbOf(247, 247, 248) &&
                evalToken("secondaryText", false) == rgbOf(39, 49, 66) &&
                evalToken("onPrimary", false) == -1 && evalToken("onPrimary", true) == rgbOf(23, 27, 34)
        )
        check(
            "M1 premium light borders + inks (vc99 — CORRECTION, pre-freeze, premium-themes spec 2026-11-19): divider #E5E5E5, strong #D5D5D5 (re-based on the new divider), text #171B22 and muted #667085 (kept), faint #687287 (nudged for contrast-proper on the new grounds)",
            evalToken("hairline", false) == rgbOf(229, 229, 229) &&
                evalToken("borderStrong", false) == rgbOf(213, 213, 213) &&
                evalToken("text", false) == rgbOf(23, 27, 34) &&
                evalToken("muted", false) == rgbOf(102, 112, 133) &&
                evalToken("faint", false) == rgbOf(104, 114, 135)
        )
        check(
            "M1 light semantics + badge grounds (vc99 — CORRECTION, pre-freeze, premium-themes spec 2026-11-19): success #157D56/#E8F7EF and warning #9F6108/#FFF5DF (inks nudged for contrast-proper on the new grounds; badge grounds kept), danger #B42318/#FEECEB (kept), info #315D9C/#EAF2FF (kept)",
            evalToken("ok", false) == rgbOf(21, 125, 86) && evalToken("okBg", false) == rgbOf(232, 247, 239) &&
                evalToken("warn", false) == rgbOf(159, 97, 8) && evalToken("warnBg", false) == rgbOf(255, 245, 223) &&
                evalToken("danger", false) == rgbOf(180, 35, 24) && evalToken("dangerBg", false) == rgbOf(254, 236, 235) &&
                evalToken("info", false) == rgbOf(49, 93, 156) && evalToken("infoBg", false) == rgbOf(234, 242, 255)
        )
        check(
            // CORRECTION, PRE-FREEZE (vc99, owner's premium-themes
            // spec, 2026-11-19): the teal accent family is
            // retired entire — accent() now FOLLOWS the primary
            // pair in both modes (near-white step in Dark,
            // charcoal in Light), so the old inequality pin
            // inverts to equality.
            "M1 accent discipline (vc99 — CORRECTION, pre-freeze, premium-themes spec 2026-11-19): accent() follows the primary pair — #ECEEF0 in Dark and charcoal #252B35 in Light — accent == primary in BOTH modes (the teal accent and the old inequality pin are retired)",
            evalToken("accent", true) == rgbOf(236, 238, 240) &&
                evalToken("accent", false) == rgbOf(37, 43, 53) &&
                evalToken("accent", true) == evalToken("primary", true) &&
                evalToken("accent", false) == evalToken("primary", false)
        )

        // ---------- geometry scales ----------
        check(
            "M2 radius scale 10/16/22/28/pill and spacing scale 4/8/12/16/24/32 are defined in NovaTheme",
            listOf(
                "const val SMALL: Int = 10", "const val MEDIUM: Int = 16", "const val LARGE: Int = 22",
                "const val XLARGE: Int = 28", "const val PILL: Int = 999",
                "const val XS: Int = 4", "const val SM: Int = 8", "const val MD: Int = 12",
                "const val LG: Int = 16", "const val XL: Int = 24", "const val XXL: Int = 32"
            ).all { themeSrc.contains(it) }
        )

        // ---------- Appearance machinery: the THREE-WAY pick (Dark / Light / System) ----------
        // vc93 A4-16(a) gate-expectation correction,
        // pre-freeze (2026-11-19): the vc80-era expectation
        // "no System mode survives the restore" is factually
        // false against the shipped code — vc88 Change 9
        // restored System as the third pick, resolved
        // through NovaTheme.deviceNight() inside
        // applyFromStore (the leg Vc88ThemeFixture pins).
        // M3 now asserts the three-way truth; the vc73-era
        // absence pins that are still true (no resolveDark /
        // systemNight machinery — deviceNight() is the seam)
        // stand unchanged.
        check(
            "M3 (vc93 three-way form): NovaTheme carries the theme branch and the System leg — applyFromStore routes \"system\" to deviceNight(); the struck vc73 machinery (resolveDark / systemNight) stays absent",
            themeSrc.contains("if (dark)") &&
                themeSrc.contains("\"system\" -> deviceNight()") &&
                themeSrc.contains("fun deviceNight(): Boolean") &&
                !themeSrc.contains("fun resolveDark") && !themeSrc.contains("var systemNight")
        )
        val act = File(srcDir, "NovaMainActivity.kt").readText()
        check(
            "M3 (vc93 three-way form): the activity writes no device-night flag of its own — the gate resolves System through NovaTheme.deviceNight() (resolveGateTheme), never a local UI_MODE read",
            !act.contains("NovaTheme.systemNight") && !act.contains("UI_MODE_NIGHT_YES") &&
                act.contains("NovaTheme.deviceNight()")
        )
        check(
            "M3 (vc80): the theme pick IS persisted — by the Appearance page (NovaSettingsLook writes the theme key and re-applies through applyFromStore)",
            File(srcDir, "NovaSettingsLook.kt").exists() &&
                File(srcDir, "NovaSettingsLook.kt").readText().contains("put(\"theme\"") &&
                File(srcDir, "NovaSettingsLook.kt").readText().contains("NovaTheme.applyFromStore()")
        )
        val screens = File(srcDir, "NovaScreens.kt").readText()
        val idPane = screens.substring(
            screens.indexOf("private fun herIdentityPane("),
            screens.indexOf("private fun herProfileEdit(")
        )
        check(
            "M3 fixed dark (vc73): her Identity page carries NO Appearance card (the pick's second home is removed with the pick)",
            !idPane.contains("\"Appearance\"") && !idPane.contains("put(\"theme\"")
        )
        val faceRegion = act.substring(act.indexOf("private fun buildFace()"), act.indexOf("private val renderHandler"))
        check(
            "M3 no theme control on the chat face itself (buildFace writes no theme pick)",
            !faceRegion.contains("put(\"theme\"")
        )

        // ---------- button-class audit ----------
        check(
            "M4 the three button treatments are flat-built in NovaScreens (flatPrimary / flatSecondary / flatDanger — vc73 flat form — gate-expectation correction, pre-freeze, Amendment 8)",
            screens.contains("fun actionButton(") &&
                screens.contains("b.background = NovaUi.flatPrimary(act, NovaTheme.Radius.MEDIUM)") &&
                screens.contains("fun secondaryButton(") &&
                screens.contains("b.background = NovaUi.flatSecondary(act, NovaTheme.Radius.MEDIUM)") &&
                screens.contains("fun dangerButton(") &&
                screens.contains("b.background = NovaUi.flatDanger(act, NovaTheme.Radius.MEDIUM)") &&
                screens.contains("b.setTextColor(NovaTheme.danger())")
        )
        val appFiles = srcDir.listFiles { f -> f.extension == "kt" } ?: emptyArray()
        val secondaryPrefixes = listOf(
            "Open ", "Load ", "List ", "Search", "Test", "Close menu", "Share this report",
            "Send a test", "Run the check", "Use automatic", "New project", "Done reordering",
            "Edit profile", "Export "
        )
        val dangerPrefixes = listOf(
            "Sign out", "Log out", "Switch account", "Disconnect", "Unpair", "Remove ",
            "Revoke", "Dismiss", "End the session", "Forget ", "Delete", "Clear "
        )
        val misclassified = mutableListOf<String>()
        var primaryCount = 0
        var secondaryCount = 0
        var dangerCount = 0
        for (f in appFiles) {
            for (line in f.readLines()) {
                val t = line.trim()
                if (t.contains("fun secondaryButton(") || t.contains("fun dangerButton(")) continue
                if (t.contains("secondaryButton(")) secondaryCount++
                if (t.contains("dangerButton(")) dangerCount++
                if (t.contains("actionButton(") && !t.contains("fun actionButton(")) {
                    primaryCount++
                    val lm = Regex("""actionButton\([^,]+,[^,]+,\s*(?:if \([^\"]*)?"([^"]+)"""").find(t)
                    val label = lm?.groupValues?.get(1) ?: ""
                    if (secondaryPrefixes.any { label.startsWith(it) } || dangerPrefixes.any { label.startsWith(it) }) {
                        misclassified.add("${f.name}: $label")
                    }
                }
            }
        }
        check(
            "M4 button census: no Open/Load/List/Test/Export-class or Remove/Disconnect/Forget-class label still rides the primary button (violations: $misclassified)",
            misclassified.isEmpty()
        )
        println("INFO button census: primary=$primaryCount secondary=$secondaryCount danger=$dangerCount")
        check(
            "M4 button census is non-trivial (the conversion actually landed: secondary and danger sites exist; the danger floor is 10 in vc73 — Settings deletion removed its sign-out/delete rows, census at sweep time: secondary=37 danger=11)",
            secondaryCount >= 30 && dangerCount >= 10
        )

        // ---------- retired-palette audit ----------
        // The vc66 #060607 family and the v14/iOS-grey families
        // are RETIRED on the phone: no rgb()/argb() literal or
        // hex constant from those families may survive in ANY
        // app source (NovaTheme included — its values are the
        // Professional pair now). Content palettes that are not
        // chrome (terminal ANSI set, third-party brand colours,
        // account avatar hues, the logo artwork family) carry
        // none of these triples by construction.
        // (vc73: the former termLo exception is moot — termLo was
        // removed with the glass family; the exception test below
        // simply never matches now.)
        // vc80 correction (pre-freeze, owner order 2026-11-18
        // 08:27 EST): "242,243,245" leaves the retired list —
        // it is the standard look LIGHT surface-2 #F2F3F5,
        // restored as NovaTheme surfaceAlt light value by
        // the Appearance restore; it is a colour of record
        // now, not an iOS-grey straggler.
        val retired = listOf(
            "6,6,7", "14,14,17", "29,29,34", "23,23,28", "23,26,38", "10,132,255", "10,98,196",
            "250,251,254", "237,241,248", "245,246,250", "242,242,245", "155,155,164", "152,160,180",
            "28,28,30", "38,38,43", "58,58,60", "44,44,46", "7,11,24", "201,214,255", "255,180,84",
            "142,142,147", "8,11,20", "17,17,17", "51,51,51", "85,85,85", "199,199,204", "229,229,234",
            "233,235,239", "223,227,234", "238,240,244", "167,173,187", "147,169,207",
            "201,219,246", "219,231,253", "232,238,252", "62,213,152", "14,122,74", "255,194,77",
            "154,98,0", "194,46,31", "143,193,255", "29,78,216", "225,230,240"
        )
        val stragglers = mutableListOf<String>()
        for (f in appFiles) {
            f.readLines().forEachIndexed { i, line ->
                val norm = line.replace(Regex("\\s+"), "")
                for (trip in retired) {
                    val termLoException = f.name == "NovaTheme.kt" && trip == "7,11,24" &&
                        line.contains("fun termLo(): Int = Color.rgb(7, 11, 24)")
                    if (!termLoException && (norm.contains("rgb($trip)") || norm.contains(",$trip)"))) {
                        stragglers.add("${f.name}:${i + 1}: $trip")
                    }
                }
            }
        }
        check(
            "M5 retired-palette audit: zero stragglers from the #060607 / v14 / iOS-grey families in app sources (found: $stragglers)",
            stragglers.isEmpty()
        )

        // ---------- stay-dark exception ----------
        // CORRECTION, PRE-FREEZE (vc99, owner's premium-themes
        // spec, 2026-11-19; token-core lane W5, landed): the
        // stay-dark families are RE-BASED onto the new dark
        // tokens — constant in both modes as before, but the
        // constants now ARE the premium dark steps: termBg
        // #212121 (was #121417), termAccent #7FA8E0 (was the
        // teal #2EA89A; the dark info step), monFill #2F2F2F
        // (was #1C1F24), monStroke #424242 (was #33373E).
        // termText #ECEEF0 is kept. The constancy assertion
        // (same value in both evaluations) stands unchanged.
        check(
            "M6 terminal set is CONSTANT in both modes, re-based on the premium dark steps (termBg #212121, termText #ECEEF0 kept, termAccent #7FA8E0 — vc99 CORRECTION, pre-freeze, premium-themes spec 2026-11-19)",
            evalToken("termBg", true) == rgbOf(33, 33, 33) && evalToken("termBg", false) == rgbOf(33, 33, 33) &&
                evalToken("termText", true) == rgbOf(236, 238, 240) && evalToken("termText", false) == rgbOf(236, 238, 240) &&
                evalToken("termAccent", true) == rgbOf(127, 168, 224) && evalToken("termAccent", false) == rgbOf(127, 168, 224)
        )
        check(
            "M6 Monitor fill/stroke are CONSTANT in both modes, re-based on the premium dark steps (monFill/monStroke carry no mode branch; solid rgb(47, 47, 47) / rgb(66, 66, 66) — vc99 CORRECTION, pre-freeze, premium-themes spec 2026-11-19)",
            (funBodies["monFill"] ?: "").let { !it.contains("if (dark)") && it.contains("rgb(47, 47, 47)") } &&
                (funBodies["monStroke"] ?: "").let { !it.contains("if (dark)") && it.contains("rgb(66, 66, 66)") } &&
                evalToken("monFill", true) == rgbOf(47, 47, 47) &&
                evalToken("monFill", false) == rgbOf(47, 47, 47) &&
                evalToken("monStroke", true) == rgbOf(66, 66, 66) &&
                evalToken("monStroke", false) == rgbOf(66, 66, 66)
        )
        // CLEANUP (2026-11-24): the M6 terminal-emulator leg that
        // stood here is REMOVED with its file — NovaTermEmu.kt is
        // deleted in the cleanup pass (proven unused: zero
        // references; the terminal panel it served was removed in
        // vc107), so the leg's subject no longer exists. The M6
        // Monitor leg above stands untouched.

        // ---------- vc70 contrast gate (owner order 2026-11-17) ----------
        // WCAG contrast computed host-side from the tokens' own
        // resolved values (the evalToken resolver above), the way
        // this fixture reads every other token. The lightened
        // Midnight primary must clear 4.5:1 against BOTH Midnight
        // grounds it is painted on. (White-on-primary is NOT
        // asserted here — it falls to ~2.90:1 under the ordered
        // lightening and is reported in the THEME track NOTES
        // as a known consequence, not silently gated away.)
        fun lumOf(packed: Int): Double {
            fun lin(c: Int): Double {
                val s = c / 255.0
                return if (s <= 0.03928) s / 12.92 else Math.pow((s + 0.055) / 1.055, 2.4)
            }
            val r = (packed shr 16) and 0xFF
            val g = (packed shr 8) and 0xFF
            val b = packed and 0xFF
            return 0.2126 * lin(r) + 0.7152 * lin(g) + 0.0722 * lin(b)
        }
        fun contrastOf(a: Int, b: Int): Double {
            val la = lumOf(a)
            val lb = lumOf(b)
            return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
        }
        check(
            // Wording-only correction (vc99, pre-freeze): the
            // pairings and the >= 4.5 assertion are unchanged —
            // only the palette names in this label moved with
            // the premium-themes spec (2026-11-19): onPrimary
            // is now the charcoal step on the near-white dark
            // primary, and the dark accent is that same step
            // on the #212121 ground.
            "M7 (vc99 premium values) the shipped pairings meet >= 4.5:1: onPrimary on the dark primary, and the accent on the page bg (tokens' own values)",
            contrastOf(evalToken("onPrimary", true), evalToken("primary", true)) >= 4.5 &&
                contrastOf(evalToken("accent", true), evalToken("bg", true)) >= 4.5
        )

        if (failures > 0) {
            println("Vc67ThemeFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("Vc67ThemeFixture: ALL PASS")
    }
}
