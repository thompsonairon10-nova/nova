package com.nova.agent

import java.io.File

/**
 * SecureSettingsFixture — host proof for the direct-doors lane
 * (2026-11-23), narrowed by the owner's word the same morning
 * (07:09 EST) to THE ONE PIECE: the rooted permission
 * (WRITE_SECURE_SETTINGS) in Nova herself.
 *
 * Pure logic + source legs only — the Android glue in
 * NovaSecureSettings (the grant read, the settings-layer flips)
 * is exercised on-device, never here; every pin below drives
 * NovaSecureSettingsCore's pure API, the shipped constants it
 * must agree with, and the wiring's shape in the tree's sources.
 *
 * Pins:
 *  A. The carried table — the settings layer carries airplane +
 *     location; bluetooth / wifi / data / nfc / hotspot are
 *     named NOT carried (the honesty table).
 *  B. pieceFor — held+carried = FLIP; absent+carried =
 *     WALKTHROUGH; any state + not-carried = NOT_THE_PIECE.
 *  C. flipOutcome — a claim only when the re-read IS the
 *     target; the not-landed and unreadable forms claim nothing.
 *  D. walkthroughOffer — names the kind, the permission, the
 *     walkthrough door, and that nothing was changed.
 *  E. The walkthrough text — the starter act verbatim, the
 *     take-back verbatim, "hers alone", and the Bluetooth
 *     honesty line.
 *  F. Settings words — HELD / NOT YET GRANTED + the sentences.
 *  G. Constants — PERMISSION is the platform's string;
 *     OWN_PACKAGE agrees with NovaDirectApi.OWN_PACKAGE.
 *  H. Manifest — the permission stands declared in the tree's
 *     AndroidManifest.xml (a declaration is not a grant; the
 *     piece's detection is the grant read, in the glue).
 *  I. Wiring shape (source legs) — the piece block in
 *     phoneSettingsSet stands after the automation gate and
 *     BEFORE the manner park (the ask-path ordering the
 *     Bluetooth diagnosis demands); the chat door carries the
 *     walkthrough door + the piece consult; Settings carries
 *     the rooted-permission card.
 *  J. The cut, pinned — no Shizuku / bridge-seat residue
 *     anywhere in the sources, and the cut router file
 *     (NovaDirectDoors.kt) does not exist.
 *  K. The tool description names the piece (compiled constant).
 *
 * THE SUPPLEMENT (2026-11-23 — the owner's correction + his
 * consolidated both-manners word):
 *  L. The adapter road core (NovaBluetoothAdapterCore) — the
 *     road table, the runtime-gate matrix, the attempt
 *     decision (LIVE never takes it), the outcome forms.
 *  M. Adapter wiring (source legs) — the glue calls the
 *     adapter, judged by its re-read; the tool path consults
 *     it QUIET-gated and BEFORE the manner park; the door
 *     consults it when the grant stands and suppresses the
 *     direct route under LIVE; Settings names its state.
 *  N. The bounded manner wait (defect b) — the 120-second
 *     bound pinned, the unbounded await gone, the tool path
 *     honoring the wait's return with the named outcome.
 *  O. The widened door grammar (defect c) — the natural-form
 *     matrix reaches the deterministic door; questions,
 *     statements and unknown kinds match nothing.
 *  P. The live hands-state read (defect a) — the enabled
 *     parse in both forms; the Settings hands card reads
 *     handsState(), never the stale instance flag.
 *  Q. The tapping routes' order (defect d, source legs) —
 *     tile -> detail-panel switch -> Settings screen -> the
 *     named BLOCKED; no silent return in toggleKind.
 */
object SecureSettingsFixture {

    private var pass = 0
    private var fail = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            pass++
            println("PASS: $name")
        } else {
            fail++
            println("FAIL: $name")
        }
    }

    private fun src(tree: File, rel: String): String =
        File(tree, rel).readText()

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        val core = NovaSecureSettingsCore

        // ---- A. the carried table ----
        check("A1 airplane is carried by the settings layer", core.carriedBySettingsLayer("airplane"))
        check("A2 location is carried by the settings layer", core.carriedBySettingsLayer("location"))
        check("A3 bluetooth is NOT carried", !core.carriedBySettingsLayer("bluetooth") && core.notCarried("bluetooth"))
        check("A4 wifi is NOT carried", !core.carriedBySettingsLayer("wifi") && core.notCarried("wifi"))
        check("A5 data is NOT carried", !core.carriedBySettingsLayer("data") && core.notCarried("data"))
        check("A6 nfc is NOT carried", !core.carriedBySettingsLayer("nfc") && core.notCarried("nfc"))
        check("A7 hotspot is NOT carried", !core.carriedBySettingsLayer("hotspot") && core.notCarried("hotspot"))
        check("A8 dnd is not a settings-layer kind here", !core.carriedBySettingsLayer("dnd"))
        check(
            "A9 the carried set is exactly airplane + location",
            core.CARRIED_KINDS == listOf("airplane", "location")
        )

        // ---- B. pieceFor ----
        check("B1 held + airplane = FLIP", core.pieceFor("airplane", true) == NovaSecureSettingsCore.Piece.FLIP)
        check("B2 held + location = FLIP", core.pieceFor("location", true) == NovaSecureSettingsCore.Piece.FLIP)
        check("B3 absent + airplane = WALKTHROUGH", core.pieceFor("airplane", false) == NovaSecureSettingsCore.Piece.WALKTHROUGH)
        check("B4 absent + location = WALKTHROUGH", core.pieceFor("location", false) == NovaSecureSettingsCore.Piece.WALKTHROUGH)
        check("B5 held + bluetooth = NOT_THE_PIECE", core.pieceFor("bluetooth", true) == NovaSecureSettingsCore.Piece.NOT_THE_PIECE)
        check("B6 absent + bluetooth = NOT_THE_PIECE", core.pieceFor("bluetooth", false) == NovaSecureSettingsCore.Piece.NOT_THE_PIECE)
        check("B7 held + wifi = NOT_THE_PIECE", core.pieceFor("wifi", true) == NovaSecureSettingsCore.Piece.NOT_THE_PIECE)

        // ---- C. flipOutcome ----
        val okOff = core.flipOutcome("bluetooth", false, false)
        check("C1 a landed flip claims OK", core.flipOutcome("airplane", false, false).startsWith("OK:"))
        check("C2 the landed line names the rooted permission", core.flipOutcome("airplane", false, false).contains("rooted permission"))
        check("C3 the landed line names the re-read", core.flipOutcome("airplane", true, true).contains("re-reading the state"))
        check("C4 a mismatched re-read claims nothing", !core.flipOutcome("airplane", false, true).startsWith("OK:"))
        check("C5 the not-landed line says it did not take", core.flipOutcome("airplane", false, true).contains("did not take"))
        check("C6 an unreadable re-read claims nothing", !core.flipOutcome("location", true, null).startsWith("OK:"))
        check("C7 the unreadable form names it", core.flipOutcome("location", true, null).contains("unreadable"))
        check("C8 outcome builder is kind-generic (no bluetooth special case)", okOff.contains("Bluetooth"))

        // ---- D. walkthroughOffer ----
        val offer = core.walkthroughOffer("airplane", false)
        check("D1 the offer names the kind", offer.contains("Airplane mode"))
        check("D2 the offer names the rooted permission", offer.contains("rooted permission"))
        check("D3 the offer names the chat door", offer.contains("show me the grant"))
        // RP-208-1 (vc208, audit fix 3): this pin named the
        // "Her rooted permission" Settings section as the
        // offer's home — the section was removed in vc206 and
        // the offer's direction to it was audit break B-2.
        // The pin moves: the offer names NO removed section;
        // the chat door (D3) is the only home it names.
        check("D4 the offer names no removed section (RP-208-1)", !offer.contains("Settings › Permissions › Her rooted permission"))
        check("D5 the offer states nothing was changed", offer.contains("Nothing was changed."))
        check("D6 the offer is never silence (substantive text)", offer.length > 120)

        // ---- E. the walkthrough text ----
        val walk = core.walkthroughText()
        check(
            "E1 the starter act is verbatim",
            walk.contains("adb shell pm grant com.nova.agent android.permission.WRITE_SECURE_SETTINGS")
        )
        check(
            "E2 the grant command constant is exact",
            core.GRANT_COMMAND == "adb shell pm grant com.nova.agent android.permission.WRITE_SECURE_SETTINGS"
        )
        check(
            "E3 the take-back is verbatim",
            walk.contains("adb shell pm revoke com.nova.agent android.permission.WRITE_SECURE_SETTINGS")
        )
        check("E4 after it, the permission is hers alone", walk.contains("hers alone"))
        check("E5 nothing else runs", walk.contains("Nothing else runs"))
        check(
            "E6 the Bluetooth honesty line stands (supplement form)",
            walk.contains("Bluetooth is not a settings-layer switch") && walk.contains("its own direct road is the adapter")
        )
        check("E7 no app grants it to herself — named", walk.contains("no app can grant it to herself"))

        // ---- F. Settings words ----
        check("F1 held pill", core.settingsPill(true) == "HELD")
        check("F2 absent pill", core.settingsPill(false) == "NOT YET GRANTED")
        check("F3 held sentence names both carried kinds", core.settingsSentence(true).contains("airplane mode and location"))
        check("F4 absent sentence names the walkthrough", core.settingsSentence(false).contains("walkthrough"))

        // ---- G. constants agree with the shipped record ----
        check("G1 PERMISSION is the platform string", core.PERMISSION == "android.permission.WRITE_SECURE_SETTINGS")
        check("G2 OWN_PACKAGE agrees with NovaDirectApi", core.OWN_PACKAGE == NovaDirectApi.OWN_PACKAGE)

        // ---- H. manifest declaration ----
        val manifest = src(tree, "project/AndroidManifest.xml")
        check(
            "H1 the permission stands declared in the manifest",
            manifest.contains("android.permission.WRITE_SECURE_SETTINGS")
        )

        // ---- I. wiring shape (source legs) ----
        val tools = src(tree, "project/src/com/nova/agent/NovaPhoneTools.kt")
        val setStart = tools.indexOf("private fun phoneSettingsSet")
        val setBody = if (setStart >= 0) tools.substring(setStart) else ""
        val gateIdx = setBody.indexOf("gateRefusal(\"automation\"")
        val pieceIdx = setBody.indexOf("NovaSecureSettingsCore.pieceFor")
        val mannerIdx = setBody.indexOf("ensureMannerChosen()")
        check("I1 the piece is consulted in phoneSettingsSet", pieceIdx >= 0)
        check("I2 the piece stands after the automation gate", gateIdx >= 0 && pieceIdx > gateIdx)
        check("I3 the piece stands BEFORE the manner park", mannerIdx >= 0 && pieceIdx < mannerIdx)
        check(
            "I4 the walkthrough offer is a terminal outcome on the tool path",
            setBody.contains("NovaSecureSettingsCore.walkthroughOffer")
        )
        val doors = src(tree, "project/src/com/nova/agent/NovaChatDoors.kt")
        check("I5 the chat door presents the walkthrough", doors.contains("\"show me the grant\""))
        check("I6 the chat door's toggle legs consult the piece", doors.contains("NovaSecureSettings.flip(pieceKind, on)"))
        val settings = src(tree, "project/src/com/nova/agent/NovaSettings.kt")
        // RP-208-2 (vc208): I7/I8 pinned the "Her rooted
        // permission" section ON the Settings page — the
        // section was removed in vc206 (the owner's order),
        // and both needles are absent from the vc207 base
        // (measured: these checks failed identically before
        // this build's delta). The pins move to the current
        // truth: the section renders nowhere in Settings,
        // and the grant is read live at the door that
        // stands — the chat door (I5's own file).
        check("I7 Settings renders no removed section (RP-208-2)", !settings.contains("\"Her rooted permission\""))
        check("I8 the grant is read live at the standing door (RP-208-2)", doors.contains("NovaSecureSettings.held()"))

        // ---- J. the cut, pinned ----
        val srcDir = File(tree, "project/src/com/nova/agent")
        val residue = srcDir.listFiles()?.filter { it.isFile && it.extension in listOf("kt", "java") }
            ?.filter { f ->
                val txt = f.readText()
                txt.contains("shizuku", ignoreCase = true) || txt.contains("Shizuku")
            } ?: listOf()
        check("J1 no bridge-seat residue in any source", residue.isEmpty())
        check("J2 the cut router file does not exist", !File(srcDir, "NovaDirectDoors.kt").exists())

        // ---- K. the tool description names the piece ----
        check(
            "K1 phone_settings' description names the rooted permission",
            NovaPhoneTools.PHONE_SETTINGS_DESC.contains("rooted settings-write permission")
        )
        check(
            "K2 the description names the carried kinds",
            NovaPhoneTools.PHONE_SETTINGS_DESC.contains("airplane and location")
        )
        check(
            "K3 the description names Bluetooth's adapter road (supplement)",
            NovaPhoneTools.PHONE_SETTINGS_DESC.contains("Bluetooth adapter itself")
        )

        // ================= THE SUPPLEMENT (2026-11-23) =================
        // The Bluetooth adapter road (the owner's correction),
        // both manners for the whole switch class (his
        // consolidated word): the bounded manner wait, the
        // widened door grammar, the live hands-state read, and
        // the tapping routes' order.
        val bt = NovaBluetoothAdapterCore

        // ---- L. the adapter road core ----
        check("L1 the adapter table is exactly bluetooth", bt.ADAPTER_KINDS == listOf("bluetooth") && bt.carriedByAdapter("bluetooth"))
        check("L2 the adapter carries no other kind", !bt.carriedByAdapter("wifi") && !bt.carriedByAdapter("airplane"))
        check("L3 no runtime gate below API 31", !bt.runtimeGateApplies(28) && !bt.runtimeGateApplies(30))
        check("L4 the runtime gate applies at 31+", bt.runtimeGateApplies(31) && bt.runtimeGateApplies(35))
        check("L5 below the gate the road is READY (install-granted)", bt.roadFor(28, false) == NovaBluetoothAdapterCore.Road.READY)
        check("L6 granted at 31+ is READY", bt.roadFor(31, true) == NovaBluetoothAdapterCore.Road.READY)
        check("L7 missing at 31+ is GRANT_NEEDED", bt.roadFor(31, false) == NovaBluetoothAdapterCore.Road.GRANT_NEEDED)
        check("L8 LIVE never takes the adapter road", bt.attemptFor(true, NovaBluetoothAdapterCore.Road.READY) == NovaBluetoothAdapterCore.Attempt.NOT_THIS_ROAD)
        check("L9 LIVE + grant missing still not this road", bt.attemptFor(true, NovaBluetoothAdapterCore.Road.GRANT_NEEDED) == NovaBluetoothAdapterCore.Attempt.NOT_THIS_ROAD)
        check("L10 QUIET + ready = ADAPTER", bt.attemptFor(false, NovaBluetoothAdapterCore.Road.READY) == NovaBluetoothAdapterCore.Attempt.ADAPTER)
        check("L11 QUIET + missing = ASK_GRANT", bt.attemptFor(false, NovaBluetoothAdapterCore.Road.GRANT_NEEDED) == NovaBluetoothAdapterCore.Attempt.ASK_GRANT)
        check("L12 the landed line names the adapter + the re-read", bt.adapterOutcome(true, true).startsWith("OK:") && bt.adapterOutcome(true, true).contains("Bluetooth adapter") && bt.adapterOutcome(true, true).contains("re-reading the state"))
        check("L13 the already form claims only the re-read", bt.alreadyOutcome(false).contains("already off") && bt.alreadyOutcome(false).contains("re-read"))
        check("L14 the ask line names the fired ask + nothing changed", bt.grantAskLine(true, true).contains("I just asked Android for the Bluetooth permission") && bt.grantAskLine(true, true).contains("Nothing was changed."))
        check("L15 the unfired ask never claims a prompt appeared", !bt.grantAskLine(true, false).contains("I just asked") && bt.grantAskLine(true, false).contains("isn't granted yet"))
        check("L16 the Settings line names READY", bt.settingsRoadLine(NovaBluetoothAdapterCore.Road.READY).contains("stands ready"))
        check("L17 the Settings line names GRANT_NEEDED + the ask", bt.settingsRoadLine(NovaBluetoothAdapterCore.Road.GRANT_NEEDED).contains("needs the Bluetooth permission"))
        check("L18 PERMISSION is the platform string", bt.PERMISSION == "android.permission.BLUETOOTH_CONNECT")
        check("L19 the manifest declares BLUETOOTH_CONNECT", manifest.contains("android.permission.BLUETOOTH_CONNECT"))

        // ---- M. adapter wiring (source legs) ----
        val btSrc = src(tree, "project/src/com/nova/agent/NovaBluetoothAdapter.kt")
        check("M1 the glue calls the adapter itself", btSrc.contains("BluetoothAdapter.getDefaultAdapter()") && btSrc.contains("adapter.enable()") && btSrc.contains("adapter.disable()"))
        check("M2 the flip is judged by the adapter re-read", btSrc.contains("adapter.isEnabled") && btSrc.contains("readState(adapter)"))
        val btIdx = setBody.indexOf("NovaBluetoothAdapter.flip(on)")
        check("M3 the tool path consults the adapter road", btIdx >= 0)
        check("M4 the adapter attempt stands BEFORE the manner park", btIdx >= 0 && mannerIdx >= 0 && btIdx < mannerIdx)
        check("M5 grant-missing is a named terminal outcome on the tool path", setBody.contains("NovaBluetoothAdapter.FlipKind.GRANT_MISSING"))
        check("M6 the adapter consult is QUIET-gated on the tool path", setBody.indexOf("NovaPhoneHands.resolveManner") >= 0 && setBody.indexOf("NovaPhoneHands.resolveManner") < btIdx)
        check("M7 the door consults the adapter road when its grant stands", doors.contains("NovaBluetoothAdapter.road()") && doors.contains("NovaBluetoothAdapter.flip(on)"))
        // RP-208-2 (vc208): M8 pinned the helper's
        // direct-route suppression line in the door and M9
        // pinned Bluetooth's card on the Settings page —
        // both left with the helper and the removed section
        // in vc206, and both needles are absent from the
        // vc207 base (measured). The pins move: the door
        // carries no suppression (the route is gone), and
        // Bluetooth's state line stands in its own file —
        // no Settings card carries it now.
        check("M8 the door carries no direct-route suppression (RP-208-2)", !doors.contains("NovaBridge.suppressDirectRoute = true"))
        check("M9 Bluetooth's state line stands in its own file; no Settings card carries it (RP-208-2)", btSrc.contains("fun settingsRoadLine") && !settings.contains("NovaBluetoothAdapter.road()"))

        // ---- N. the bounded manner wait (defect b) ----
        check("N1 the bound is pinned at 120 seconds", NovaPhoneHands.MANNER_WAIT_SECONDS == 120L)
        check("N2 the unanswered line names the wait + nothing changed", NovaPhoneHands.MANNER_UNANSWERED_LINE.contains("wasn't answered") && NovaPhoneHands.MANNER_UNANSWERED_LINE.contains("changed nothing"))
        val handsSrc = src(tree, "project/src/com/nova/agent/NovaPhoneHands.kt")
        check("N3 the park awaits with the bound", handsSrc.contains("ask.latch.await(MANNER_WAIT_SECONDS, TimeUnit.SECONDS)"))
        check("N4 the unbounded await is gone", !handsSrc.contains("ask.latch.await()"))
        check("N5 the tool path honors the wait's return", tools.contains("val answered = NovaPhoneHands.ensureMannerChosen()") && tools.contains("NovaPhoneHands.MANNER_UNANSWERED_LINE"))

        // ---- O. the widened door grammar (defect c) ----
        val g = NovaChatDoors.NovaToggleDoorGrammar
        fun ask(text: String, kind: String, on: Boolean): Boolean {
            val a = g.parse(text)
            return a != null && a.kind == kind && a.on == on
        }
        check("O1 'turn off Bluetooth'", ask("turn off Bluetooth", "bluetooth", false))
        check("O2 'Bluetooth off'", ask("Bluetooth off", "bluetooth", false))
        check("O3 'turn Bluetooth off'", ask("turn Bluetooth off", "bluetooth", false))
        check("O4 'turn on the wifi'", ask("turn on the wifi", "wifi", true))
        check("O5 'kill the wifi'", ask("kill the wifi", "wifi", false))
        check("O6 'wifi on'", ask("wifi on", "wifi", true))
        check("O7 'switch off airplane mode'", ask("switch off airplane mode", "airplane mode", false))
        check("O8 'enable bluetooth'", ask("enable bluetooth", "bluetooth", true))
        check("O9 'disable nfc'", ask("disable nfc", "nfc", false))
        check("O10 'turn mobile data off'", ask("turn mobile data off", "mobile data", false))
        check("O11 'location on'", ask("location on", "location", true))
        check("O12 trailing punctuation tolerated", ask("turn off bluetooth.", "bluetooth", false))
        check("O13 a question is not a door ask", g.parse("is bluetooth on") == null)
        check("O14 a statement is not a door ask", g.parse("bluetooth is on") == null)
        check("O15 an unknown kind matches nothing", g.parse("turn on the tv") == null)
        check("O16 an unrelated question matches nothing", g.parse("what is the wifi password") == null)
        check("O17 a leading please is fine", ask("please turn off bluetooth", "bluetooth", false))
        check("O18 'turn hotspot on'", ask("turn hotspot on", "hotspot", true))
        check("O19 empty matches nothing", g.parse("") == null)
        check("O20 the shipped form still parses", ask("turn wifi on", "wifi", true))

        // ---- P. the live hands-state read (defect a) ----
        val svcCls = "com.nova.agent.NovaAccessibilityService"
        check(
            "P1 the enabled parse reads the long form",
            NovaAccessibilityService.flattenedNamesService("com.nova.agent/com.nova.agent.NovaAccessibilityService", "com.nova.agent", svcCls)
        )
        check(
            "P2 the enabled parse reads the short form",
            NovaAccessibilityService.flattenedNamesService("com.nova.agent/.NovaAccessibilityService", "com.nova.agent", svcCls)
        )
        check(
            "P3 the enabled parse rejects another service",
            !NovaAccessibilityService.flattenedNamesService("com.other/com.other.Service", "com.nova.agent", svcCls)
        )
        check("P4 handsState reads the system's enabled truth", handsSrc.contains("NovaAccessibilityService.systemEnabled(ctx)"))
        // RE-PIN (live-switches build, 2026-11-26; dated for
        // the freeze's sign-off trail): the hands card — the
        // accessibility grant door — moved OUT of handsSection
        // to stand as its own door on the Permissions page
        // (handsGrantCard), under the owner's two-switch
        // build (his correction of record, 2026-11-26 20:01
        // EST). P5–P7 follow the card to its new seat; what
        // they pin — the live read, no stale flag, the honest
        // unbound name — is unchanged.
        val handsCardStart = settings.indexOf("private fun handsGrantCard")
        val handsCard = if (handsCardStart >= 0) settings.substring(handsCardStart, minOf(handsCardStart + 4000, settings.length)) else ""
        check("P5 the Settings hands card reads handsState() (live-switches re-pin, 2026-11-26: the card's seat is the Permissions grant door)", handsCard.contains("NovaPhoneHands.handsState()"))
        check("P6 the Settings hands card no longer reads the stale instance flag (live-switches re-pin, 2026-11-26)", !handsCard.contains("NovaAccessibilityService.isEnabled()"))
        check("P7 the card names the unbound state honestly (live-switches re-pin, 2026-11-26)", handsCard.contains("ON — NOT CONNECTED"))

        // ---- Q. the tapping routes' order (defect d, source legs) ----
        val bridge = src(tree, "project/src/com/nova/agent/NovaBridge.java")
        val tkStart = bridge.indexOf("private String toggleKind")
        val tkEnd = bridge.indexOf("@JavascriptInterface public String toggleWifi")
        val tk = if (tkStart >= 0 && tkEnd > tkStart) bridge.substring(tkStart, tkEnd) else ""
        val tileIdx = tk.indexOf("GLOBAL_ACTION_QUICK_SETTINGS")
        val panelIdx = tk.indexOf("actuateSwitchInCurrentWindow")
        val screenIdx = tk.indexOf("settingsActionFor(kind)")
        val blockedIdx = tk.indexOf("BLOCKED: I tried every tile attempt")
        check("Q1 the route order stands: tile -> panel switch -> settings screen -> named BLOCKED",
            tileIdx >= 0 && panelIdx > tileIdx && screenIdx > panelIdx && blockedIdx > screenIdx)
        check("Q2 toggleKind has no silent return", tk.isNotEmpty() && !tk.contains("return null"))
        check("Q3 needHands names the unbound state, never a false off", bridge.contains("My hands are switched on but not connected"))
        check("Q4 the tile attempts are bounded", tk.contains("MAX_TILE_ATTEMPTS"))
        check("Q5 every route is judged by the stateOf re-read", tk.split("stateOf(kind)").size - 1 >= 4)

        println("SecureSettingsFixture: $pass PASS / $fail FAIL")
        if (fail > 0) kotlin.system.exitProcess(1)
    }
}
