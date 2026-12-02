// PHONE HANDS (lane fixture, 2026-11-21) — the owner's defect of
// 21:14 EST ("Turn off Bluetooth" answered with manual instructions
// from a chat seat that never carried the tool, plus a leaked
// "Skills not used" line) pinned shut at the seams the design names
// (INSPECTION-AND-DESIGN.md §§3–4 + riders 1–2):
//   P1 — the accessibility service is declared with its config.
//   P2 — a scripted screen transcript resolves a named target; the
//     ambiguous, vanished and reserved cases BLOCK, never guess.
//   P3 — the screen summary is bounded and masks reserved fields.
//   P4 — the consequential classifier (buys stop harder).
//   P5 — the hands-off line carries no manual instructions.
//   P6 — the skills-footer seal strips the screenshot's exact leak
//     and leaves clean replies byte-identical.
//   P7 — seats: phone_settings + phone_hands ride the chat seats.
//     (The lane's work-mode classification leg is re-pinned at
//     the phone-hands freeze: the Plan/Build mode was removed
//     entire in the unified-loop build, so no mode map stands
//     to classify anything — the leg now pins the absence and
//     the standing gate, NovaGate, on the consequential path.)
//   P8 — manners: quiet/live resolution, one-ask override, the
//     per-toggle road plans, the same-road notes.
//   P9 — the tool budget holds on every seat (numbers printed).
//   P10 — the automation pick drives: the learner role maps to
//     Pick.AUTOMATION (the Hands section's machinery name — the
//     lane's Route.AUTOMATION form re-pinned at the freeze to
//     the base's pick machinery, same intent); the driving
//     source names no model id; the drive-decision parser
//     accepts only its action set.
//   P11 — the manner card (owner rider 2026-11-22 05:36 EST,
//     landed at the freeze): the three surfaces over ONE
//     setting — the Settings master switch ("How she works
//     on your phone"), the first-drive card (exists, renders,
//     answers through the one write door), and the hooks that
//     raise it (the drive loop; a screen-road settings set
//     whose words don't already answer it).
// Run: PhoneHandsFixture <tempdir> <treeRoot>

package com.nova.agent

import java.io.File

private var failures = 0
private var checks = 0

private fun ok(cond: Boolean, label: String) {
    checks++
    if (cond) println("  PASS  $label")
    else { failures++; println("  FAIL  $label") }
}

private fun eq(got: Any?, want: Any?, label: String) {
    checks++
    if (got == want) println("  PASS  $label")
    else { failures++; println("  FAIL  $label — got=<$got> want=<$want>") }
}

private fun field(
    idx: Int, cls: String, label: String, text: String = "",
    clickable: Boolean = true, editable: Boolean = false, reserved: String = "none",
    hint: String = ""
): NovaAutoRun.FieldLine =
    NovaAutoRun.FieldLine(idx, cls, editable, clickable, reserved, label, hint, text, intArrayOf(0, idx * 10, 100, idx * 10 + 10))

object PhoneHandsFixture {
    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        println("PHONE HANDS FIXTURE")
        val handsSrcEarly = File(tree, "project/src/com/nova/agent/NovaPhoneHands.kt").readText()

        // ---------- P1: declaration + config ----------
        val manifest = File(tree, "project/AndroidManifest.xml").readText()
        ok(manifest.contains("NovaAccessibilityService"), "P1 manifest declares NovaAccessibilityService")
        ok(manifest.contains("android.permission.BIND_ACCESSIBILITY_SERVICE"), "P1 manifest binds with BIND_ACCESSIBILITY_SERVICE")
        ok(manifest.contains("@xml/nova_accessibility_service"), "P1 manifest names the service config")
        val config = File(tree, "project/res/xml/nova_accessibility_service.xml").readText()
        ok(config.contains("canRetrieveWindowContent=\"true\""), "P1 config retrieves window content")
        ok(config.contains("canPerformGestures=\"true\""), "P1 config performs gestures")

        // ---------- P2: scripted transcript resolution ----------
        val settingsScreen = listOf(
            field(0, "TextView", "Bluetooth", "Bluetooth", clickable = false),
            field(1, "Switch", "Bluetooth", "", clickable = true),
            field(2, "TextView", "Wi-Fi", "Wi-Fi", clickable = false),
            field(3, "Switch", "Wi-Fi", "", clickable = true)
        )
        val hit = NovaPhoneHands.resolveTarget(settingsScreen, "Bluetooth")
        ok(hit.field != null && hit.blocked == null, "P2 the named Bluetooth target resolves")
        eq(hit.field?.cls, "Switch", "P2 the tappable switch is preferred over its label")
        val ambiguous = NovaPhoneHands.resolveTarget(
            listOf(field(0, "Button", "Send", "Send"), field(1, "Button", "Send", "Send now")), "Send")
        ok(ambiguous.field == null && ambiguous.blocked != null && ambiguous.blocked.contains("more than one"),
            "P2 an ambiguous target BLOCKS with its candidates")
        val vanished = NovaPhoneHands.resolveTarget(settingsScreen, "Hotspot")
        ok(vanished.field == null && vanished.blocked != null && vanished.blocked.contains("nothing on this screen matches"),
            "P2 a vanished target BLOCKS as not on this screen")
        val reservedHit = NovaPhoneHands.resolveTarget(
            listOf(field(0, "EditText", "Password", "", editable = true, reserved = "password")), "Password")
        ok(reservedHit.field == null && reservedHit.blocked != null && reservedHit.blocked.contains("protected field"),
            "P2 a protected (password) field BLOCKS — she never types into one")

        // ---------- P3: bounded, masked summary ----------
        val big = (0 until 200).map { field(it, "TextView", "Row $it", "value $it") }
        val summary = NovaPhoneHands.summarize(big, true)
        ok(summary.length <= NovaPhoneHands.SUMMARY_CAP + 80, "P3 the summary is bounded by its cap (plus the marker line)")
        ok(summary.contains("TRUNCATED"), "P3 a cut summary carries the TRUNCATED marker")
        val masked = NovaPhoneHands.summarizeField(
            field(0, "EditText", "Password", "hunter2-secret", editable = true, reserved = "password"))
        ok(!masked.contains("hunter2-secret") && masked.contains("protected (password)"),
            "P3 a protected field's value never reaches the summary")

        // ---------- P4: consequential classifier ----------
        eq(NovaPhoneHands.classifyConsequential("tap", "Buy now", ""), "purchases", "P4 a buy target stops under purchases")
        eq(NovaPhoneHands.classifyConsequential("tap", "Send", ""), "automation", "P4 a send target stops under automation")
        eq(NovaPhoneHands.classifyConsequential("long_press", "Delete", ""), "automation", "P4 a delete target stops under automation")
        eq(NovaPhoneHands.classifyConsequential("tap", "Bluetooth", ""), null, "P4 a plain target needs no confirmation stop")
        eq(NovaPhoneHands.classifyConsequential("type", "Buy now", ""), null, "P4 the classifier gates touches, not typing")

        // ---------- P5: the hands-off line ----------
        val line = NovaPhoneHands.HANDS_OFF_LINE
        ok(line.contains("hands are off"), "P5 the hands-off line says the hands are off")
        ok(!line.contains("Swipe down") && !line.contains("Quick Settings") && !line.contains("tile"),
            "P5 the hands-off line carries NO manual instructions")
        val bridgeSrc = File(tree, "project/src/com/nova/agent/NovaBridge.java").readText()
        ok(!bridgeSrc.contains("Enable hands & eyes"), "P5 the dead settings-chip reference is gone from needHands")

        // ---------- P6: the footer seal ----------
        val leaked = "I can't turn Bluetooth off from this chat. Swipe down twice and tap the **Bluetooth** tile if it's on.\n\n- Skills not used: decision-questionnaire, meeting-action-items."
        val sealed = NovaPhoneHands.stripInternalFooters(leaked)
        ok(!sealed.contains("Skills not used") && sealed.startsWith("I can't turn Bluetooth"),
            "P6 the screenshot's exact leaked footer is stripped")
        val clean = "Bluetooth is off now — I read it back after the change."
        eq(NovaPhoneHands.stripInternalFooters(clean), clean, "P6 a clean reply is byte-identical")
        val used = "Done.\nSkills used: web-research."
        ok(!NovaPhoneHands.stripInternalFooters(used).contains("Skills used"), "P6 a 'Skills used' footer is stripped too")

        // ---------- P7: seats + gate classification ----------
        // BUILD 65 FREEZE RE-PIN Q3 (2026-11-23; gate-expectation fence, parent sign-off of record in
        // FREEZE-REPORT.md): the registry carries 43 — the five build-65 merge tools append after
        // snaga_bridge in merged landing order (S24); nova_update stands last, self_maintain before it.
        eq(NovaBrains.ALL_TOOL_NAMES.size, 51, "P7 the registry carries 51 tools on this base (build 65 re-pin Q3: the five merge tools append after snaga_bridge in landing order; build 68 (vc160) re-pin 2026-11-24: browser_job appends after nova_update; build 102 (vc194) re-pin 2026-11-29: build_app + verify_signed_app (Lane C) and Lane A’s five append after browser_job in landing order, 44 -> 51)")
        eq(NovaBrains.ALL_TOOL_NAMES.last(), "run_workflow", "P7 run_workflow is appended last (vc108 order discipline; build 102 (vc194) re-pin 2026-11-29: Lane A’s run_workflow closes the census)")
        eq(NovaBrains.ALL_TOOL_NAMES[NovaBrains.ALL_TOOL_NAMES.size - 10], "self_maintain", "P7 self_maintain stands at size - 10, appended at its own landing (vc108 order discipline; build 65; build 102 (vc194) re-pin 2026-11-29: nine appends follow self_maintain (nova_update, browser_job, Lane C’s two, Lane A’s five), moving self_maintain to size - 10)")
        for (seat in listOf(NovaBrains.ToolSeat.PLANNING, NovaBrains.ToolSeat.WORKING)) {
            val names = NovaBrains.toolNamesForSeat(seat, false)
            ok("phone_settings" in names && "phone_hands" in names,
                "P7 the $seat seat carries phone_settings + phone_hands (the chat-seat defect, cured)")
        }
        ok("phone_hands" in NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.PHONE, false), "P7 the PHONE seat carries phone_hands")
        ok("phone_hands" in NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.VOICE, false), "P7 the VOICE seat carries phone_hands")
        ok("phone_hands" !in NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.WORKER, false), "P7 the WORKER seat never carries phone_hands")
        // PHONE HANDS FREEZE RE-PIN (2026-11-22, pre-freeze):
        // the lane's leg pinned NovaWorkMode.classificationFor
        // ("actions") — the mode map itself was removed entire
        // in the unified-loop build (delivered 15.5.44), so the
        // classification's subject no longer exists on this
        // base. The leg's intent — her touches are never
        // ungated — stands in the form this base carries: no
        // mode file stands, and the consequential path stops
        // at NovaGate (P4's classifier feeds it).
        ok(!File(tree, "project/src/com/nova/agent/NovaWorkMode.kt").exists(),
            "P7 no mode map stands on this base (the mode was removed entire)")
        ok(handsSrcEarly.contains("NovaGate.awaitApproval"),
            "P7 consequential touches stop at NovaGate — the standing gate")

        // ---------- P8: manners + roads ----------
        eq(NovaPhoneHands.resolveManner(false, "Turn off Bluetooth"), NovaPhoneHands.Manner.QUIET, "P8 default manner is quiet")
        eq(NovaPhoneHands.resolveManner(true, "Turn off Bluetooth"), NovaPhoneHands.Manner.LIVE, "P8 the saved setting makes it live")
        eq(NovaPhoneHands.resolveManner(false, "show me turn off Bluetooth"), NovaPhoneHands.Manner.LIVE, "P8 'show me' flips this run live")
        eq(NovaPhoneHands.resolveManner(false, "turn it off, live"), NovaPhoneHands.Manner.LIVE, "P8 'live' in his words flips this run live")
        eq(NovaPhoneHands.resolveManner(true, "don't show me, just turn it off"), NovaPhoneHands.Manner.QUIET, "P8 a negation beats the saved live setting for this run")
        eq(NovaPhoneHands.resolveManner(true, "quietly turn it off"), NovaPhoneHands.Manner.QUIET, "P8 'quietly' flips this run quiet")
        val handsSrc = File(tree, "project/src/com/nova/agent/NovaPhoneHands.kt").readText()
        val mannerBody = handsSrc.substringAfter("fun resolveManner").substringBefore("fun savedLive")
        ok(!mannerBody.contains("setSavedLive") && !mannerBody.contains("NovaStore"),
            "P8 the manner resolver is pure — a one-ask override never writes the saved setting")
        eq(NovaPhoneHands.routePlan("bluetooth", NovaPhoneHands.Manner.QUIET).first(), "direct",
            "P8 quiet bluetooth takes the direct road first")
        ok(!NovaPhoneHands.routePlan("bluetooth", NovaPhoneHands.Manner.LIVE).contains("direct"),
            "P8 live bluetooth never takes the direct road — it drives the screen")
        eq(NovaPhoneHands.routePlan("wifi", NovaPhoneHands.Manner.QUIET).last(), "system panel",
            "P8 wifi's quiet road ends at the reserved panel")
        // BUILD 59 FREEZE RE-PIN (2026-11-23, pre-freeze):
        // hotspot is promoted into the direct kinds on the
        // helper-best audit's verdict (its TetheringManager
        // leg, judged by the state read) — it now has two
        // roads like bluetooth, and no same-road note.
        eq(NovaPhoneHands.routePlan("hotspot", NovaPhoneHands.Manner.QUIET).first(), "direct",
            "P8 quiet hotspot takes the direct road first (build 59 re-pin)")
        ok(!NovaPhoneHands.routePlan("hotspot", NovaPhoneHands.Manner.LIVE).contains("direct"),
            "P8 live hotspot never takes the direct road — it drives the screen (build 59 re-pin)")
        eq(NovaPhoneHands.sameRoadNote("hotspot"), null, "P8 hotspot has two roads now — no same-road note (build 59 re-pin)")
        eq(NovaPhoneHands.sameRoadNote("dnd"), NovaPhoneHands.DND_SAME_ROAD_NOTE, "P8 dnd carries its same-road note")
        eq(NovaPhoneHands.sameRoadNote("bluetooth"), null, "P8 bluetooth has two roads — no same-road note")
        val carried = setOf("wifi", "bluetooth", "airplane", "data", "hotspot", "nfc", "location", "dnd")
            .filter { NovaPhoneHands.directCarried(it) }.toSet()
        eq(carried, NovaDirectApi.DIRECT_KINDS.toSet(), "P8 the direct-carried set matches NovaDirectApi.DIRECT_KINDS of record")

        // ---------- P9: the budget holds (numbers printed) ----------
        var worst = 0
        for (seat in NovaBrains.ToolSeat.values()) {
            val len = NovaBrains.oaToolsForSeat(seat, false).toString().length
            if (len > worst) worst = len
            println("  seat $seat OA length = $len")
        }
        println("  worst seat = $worst, budget = ${NovaBrains.TOOLS_BUDGET_CHARS}")
        ok(worst <= NovaBrains.TOOLS_BUDGET_CHARS, "P9 every seat's tool array fits the budget")

        // ---------- P10: the one pick drives ----------
        // PHONE HANDS FREEZE RE-PIN (2026-11-22, pre-freeze):
        // the lane's leg read routeForRole/Route.AUTOMATION —
        // nova1's route machinery, removed entire with nova1
        // in the tab build. On this base the role door is
        // pickForRole and the pick is Pick.AUTOMATION, the
        // Hands section's machinery name — the same intent:
        // the learner role resolves to the automation pick,
        // which IS the Hands chain.
        // ROUTER-DELETION RE-PIN (owner, 2026-11-25): the
        // Hands section is deleted with the router — the
        // learner role now resolves to the ONE section
        // (Pick.MAIN), whose chain IS the driving chain.
        eq(NovaBrains.pickForRole("learner"), NovaBrains.Pick.MAIN,
            "P10 the driving loop's role resolves to Pick.MAIN (the one section — was Pick.AUTOMATION, the Hands section, before the router deletion)")
        ok(handsSrc.contains("sendSyncForRole") && handsSrc.contains("\"learner\""),
            "P10 the driving loop calls through the role machinery")
        val lower = handsSrc.lowercase()
        ok(!lower.contains("openai/") && !lower.contains("gpt-") && !lower.contains("minimax") &&
            !lower.contains("ernie") && !lower.contains("glm-") && !lower.contains("mimo"),
            "P10 no driving-layer source names a model id")
        val decision = NovaPhoneHands.parseDriveDecision("{\"action\":\"tap\",\"target\":\"Bluetooth\"}")
        ok(decision != null && decision.optString("action") == "tap" && decision.optString("target") == "Bluetooth",
            "P10 a well-formed drive decision parses")
        eq(NovaPhoneHands.parseDriveDecision("{\"action\":\"nuke\"}"), null, "P10 an off-set drive action is refused")
        eq(NovaPhoneHands.parseDriveDecision("no json here"), null, "P10 a non-JSON drive reply is refused")
        eq(NovaPhoneHands.MAX_DRIVE_STEPS, 12, "P10 the drive loop is bounded at 12 steps")

        // ---------- P11: the manner card (the rider, at freeze) ----------
        val cardsSrc = File(tree, "project/src/com/nova/agent/NovaCards.kt").readText()
        val activitySrc = File(tree, "project/src/com/nova/agent/NovaMainActivity.kt").readText()
        val settingsSrc = File(tree, "project/src/com/nova/agent/NovaSettings.kt").readText()
        val phoneToolsSrc = File(tree, "project/src/com/nova/agent/NovaPhoneTools.kt").readText()
        ok(handsSrc.contains("fun ensureMannerChosen") && handsSrc.contains("fun answerManner"),
            "P11 the first-drive ask machinery stands in NovaPhoneHands")
        ok(handsSrc.contains("root().has(LIVE_KEY)"),
            "P11 'never been chosen' is the one setting key's absence")
        val answerBody = handsSrc.substringAfter("fun answerManner").substringBefore("fun toolOaPhoneHands")
        ok(answerBody.contains("setSavedLive"),
            "P11 the card's answer writes the ONE setting through the switch's own door")
        ok(cardsSrc.contains("fun mannerCard") && cardsSrc.contains("NovaPhoneHands.answerManner"),
            "P11 the manner card renders with its two answers wired to the write door")
        ok(activitySrc.contains("NovaPhoneHands.pendingManner") && activitySrc.contains("NovaCards.mannerCard"),
            "P11 the face renders the waiting manner card in the thread")
        val driveBody = handsSrc.substringAfter("private fun runDrive").substringBefore("fun runPhoneHandsTool")
        ok(driveBody.contains("ensureMannerChosen()"),
            "P11 a drive run raises the card before its first touch")
        ok(phoneToolsSrc.contains("ensureMannerChosen()") && phoneToolsSrc.contains("wordsFlipManner"),
            "P11 a screen-road settings set raises the card — unless his words already answered it")
        ok(settingsSrc.contains("How she works on your phone"),
            "P11 the Settings master switch carries the rider's plain-words label")
        ok(!NovaPhoneHands.wordsFlipManner("turn off the hotspot") &&
            NovaPhoneHands.wordsFlipManner("show me — turn it off") &&
            NovaPhoneHands.wordsFlipManner("just do it quietly"),
            "P11 the words-flip predicate reads overrides and only overrides")

        // ---------- P12: the manner switch in the Permissions tab ----------
        // Owner rider + placement (2026-11-22 17:51–17:52 EST,
        // sharpening freeze): "I want to be able to change it
        // switch back and forth in the settings as a
        // permission" / "Put it in the permissions tab so I can
        // choose again." The Permissions page carries the same
        // switch on the ONE setting: a flip there is the value
        // the card wrote, the value the Assistant-page switch
        // shows, and the manner the very next drive follows —
        // the drive's manner IS resolveManner(savedLive()),
        // read fresh at the run, never cached.
        ok(NovaPhoneHands.resolveManner(savedLive = true, words = null) == NovaPhoneHands.Manner.LIVE &&
            NovaPhoneHands.resolveManner(savedLive = false, words = null) == NovaPhoneHands.Manner.QUIET &&
            NovaPhoneHands.resolveManner(savedLive = true, words = "") == NovaPhoneHands.Manner.LIVE &&
            NovaPhoneHands.resolveManner(savedLive = false, words = "") == NovaPhoneHands.Manner.QUIET,
            "P12 the drive's manner is the saved setting, read fresh — flipped on, the next drive is LIVE; flipped off, QUIET")
        val permRegion = settingsSrc.substringAfter("fun permissionsPage").substringBefore("fun notificationsPage")
        ok(permRegion.contains("How she works on your phone") &&
            permRegion.contains("NovaPhoneHands.savedLive()") &&
            permRegion.contains("NovaPhoneHands.setSavedLive(on)"),
            "P12 the Permissions tab carries the manner switch on the ONE setting — it shows the card's value and writes the drive's value")
        ok(settingsSrc.substringAfter("fun handsSection").substringBefore("fun openDefaultAppsSettings")
                .contains("NovaPhoneHands.setSavedLive(on)") &&
            handsSrc.substringAfter("fun answerManner").substringBefore("fun toolOaPhoneHands").contains("setSavedLive"),
            "P12 card, Assistant-page switch and Permissions switch all write the one setting through the same door — no surface keeps its own copy")

        println("PHONE HANDS FIXTURE: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
        println("PHONE HANDS FIXTURE: ALL PASS")
    }
}
