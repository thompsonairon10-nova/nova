// Under-logo step line — the STEPS + HEADER DISPLAY law's
// second surface, proven at the seams the lane design names
// (~/workspace/nova-underlogo/INSPECTION-AND-DESIGN.md §3.1):
//   Leg 1 — the WORDING STANDARD (re-pinned 2026-11-22,
//     owner's order 2026-11-22 10:03 EST: SHORT BUT TO THE
//     POINT; gate-expectation fence sign-off = his named
//     order here): the line is a few plain words, verb-first,
//     naming exactly what she is doing — the step's doing
//     phrase standing WHOLE as authored. Nothing is appended
//     (no file or part names — the five-word FLOOR of
//     2026-11-22 04:36 EST, which extended a short phrase
//     with its step's object words, is SUPERSEDED entire:
//     the floor construction, its MIN_WORDS constant and its
//     extension legs are removed) and nothing is cut (no
//     cap). The owner's four approved examples under the
//     standard — three words each — stand unchanged.
//   Leg 2 — the chain: doing wins; a banned title never
//     surfaces; the tool name is the last resort; nothing
//     nameable reads "".
//   Leg 3 — the predicate: the zone shows only for (chat,
//     logo standing, a step running); each term flipped hides
//     it; idle hides it. NO mode term exists (owner, 2026-11-21
//     19:59 EST: the Plan/Build mode is removed — the line
//     shows whenever she works), and Leg 4 censuses that the
//     zone's drive consults no mode state.
//   Leg 4 — the wiring census over the shipped sources: the
//     logo's size of record, the zone's 13sp line in the
//     step-line law's dress (the bubble, the silver, her blue
//     on the icon, the whole sentence — re-pinned 2026-11-22,
//     owner's STEP-LINE LAW below), tickChrome drives it, and
//     the in-chat render paths carry no under-logo reference.
// Run: VcUnderLogoFixture <tempdir> <treeRoot>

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

private fun words(s: String): Int =
    s.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.size

object VcUnderLogoFixture {
    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        val srcRoot = File(tree, "project/src/com/nova/agent")

        println("== Leg 1: the WORDING STANDARD - short but to the point ==")
        // RE-PIN (2026-11-22) — OWNER'S ORDER (2026-11-22
        // 10:03 EST: the top step line's wording standard is
        // SHORT BUT TO THE POINT — a few plain words,
        // verb-first, naming exactly what she is doing, no
        // file/part names appended; gate-expectation fence
        // sign-off = his named order here): this SUPERSEDES
        // the five-word floor of 04:36 EST entire — the floor
        // construction (floorLine), its MIN_WORDS constant
        // and every extension leg below their floor forms are
        // REMOVED. The line is the phrase as authored: short
        // phrases STAND (no floor, no padding), long phrases
        // stand WHOLE (no cap — the bubble wraps them), and
        // nothing from the step's object is ever woven in.
        // The owner's approved examples under the standard
        // (2026-11-22 10:03 EST) — three words each, verb-first.
        val approved = listOf(
            "Reading your instructions",
            "Writing the code",
            "Correcting the diff",
            "Checking the build"
        )
        for (a in approved) {
            eq(NovaUnderLogo.lineFor(a, "", "", ""), a, "approved example stands as authored: '$a'")
            eq(NovaUnderLogo.lineFor(a, "ignored title", "tool", "file"), a, "lineFor carries the approved doing: '$a'")
            ok(words(a) <= 4, "the standard's examples are a few plain words: '$a'")
        }
        // (a) A SHORT phrase stands as authored — the floor
        // is gone: three words is a complete line, and a
        // single word stands too when it names the deed.
        eq(
            NovaUnderLogo.lineFor("Reading the book", "", "", ""),
            "Reading the book",
            "short stands: a three-word phrase is the whole line - no floor, no padding (the floor form read \"\" here)"
        )
        eq(NovaUnderLogo.lineFor("One", "", "", ""), "One", "a single word stands as authored (the floor's empty reading is superseded)")
        // (b) NOTHING IS APPENDED: the step's object never
        // enters the line. The seam takes no target/title-
        // surplus/site input at all any more — the title in
        // the chain is a fallback phrase, never a word bank:
        // a doing phrase beside a wordy title returns the
        // doing phrase alone, word for word.
        eq(
            NovaUnderLogo.lineFor("Reading the book", "Store File Morning Walk Reminder Notes", "tool", "file"),
            "Reading the book",
            "no append: the title's surplus words are NOT woven into the doing line (the floor form extended with them)"
        )
        eq(
            NovaUnderLogo.lineFor("Saving a reminder", "Morning walk reminder notes", "tool", "edit"),
            "Saving a reminder",
            "no append: the doing phrase stands alone, exactly as authored"
        )
        // (c) Long phrases stand WHOLE and UNCAPPED — there
        // is no cap: a line of six, ten or thirteen words
        // returns itself entire (the bubble wraps it; the
        // whole-sentence law is Leg 4's).
        val long = listOf(
            "Writing the new settings screen for the provider page today",
            "Searching the web for a much warmer greeting for the book",
            "Reading through all of the saved conversations from last week",
            "Running the full check run against the baked binary now",
            "Opening the file with the greeting in the book folder",
            "Checking every saved conversation from the last three weeks"
        )
        for (p in long) {
            eq(NovaUnderLogo.lineFor(p, "", "", ""), p, "no cap: a longer phrase stands WHOLE as authored: '$p'")
        }
        // The owner's earlier length-rule examples stand
        // whole under the standard too — as authored phrases,
        // neither extended nor cut.
        eq(
            NovaUnderLogo.lineFor("Reading the store file to find the fault", "", "", ""),
            "Reading the store file to find the fault",
            "the 04:36 flip example stands whole as authored (8 words, uncapped, unextended)"
        )
        eq(
            NovaUnderLogo.lineFor("Running the book check on the build", "", "", ""),
            "Running the book check on the build",
            "the 04:36 flip example stands whole as authored (7 words, uncapped, unextended)"
        )
        eq(NovaUnderLogo.lineFor("", "", "", ""), "", "empty fields read empty")
        eq(NovaUnderLogo.lineFor("   ", "", "", ""), "", "blank fields read empty")

        println("== Leg 2: the line chain ==")
        // RE-PIN (2026-11-22) — OWNER'S ORDER (2026-11-22
        // 10:03 EST: SHORT BUT TO THE POINT; gate-expectation
        // fence sign-off = his named order here): the chain
        // order stands (doing -> guarded title -> tool name);
        // every output is now the chosen phrase standing whole
        // as authored — the floor construction's extensions
        // (title surplus, target words) are removed entire.
        eq(
            NovaUnderLogo.lineFor("Writing the code", "Some Title", "tool", "edit"),
            "Writing the code",
            "doing wins over title: the doing phrase serves, standing whole as authored - nothing appended from the title"
        )
        eq(
            NovaUnderLogo.lineFor("", "Fixing the greeting", "tool", "edit"),
            "Fixing the greeting",
            "title serves when doing is blank: the guarded title is the phrase, standing as authored (the floor form extended it with the target's words)"
        )
        // A banned title never surfaces: the chain falls to the
        // deed's doing-word, never to the word the law bans and
        // never to the tool's name. BUILD 67 RE-PIN (2026-11-24,
        // item 2 — steps are her doing-words only, owner's report
        // 2026-11-24 00:04 EST): the fallback leg of lineFor was
        // NovaStepsView.toolNameFor (the tool's name as the line);
        // it is now NovaSteps.doingWordFor — the gerund naming
        // the deed ("Searching the web", "Working in my Linux").
        // The banned-word legs above and below stand unmoved.
        val banned = NovaUnderLogo.lineFor("", "Working", "search", "search")
        ok(banned != "Working", "banned title 'Working' never surfaces (got '$banned')")
        eq(banned, "Searching the web", "banned title falls to the doing-word, which stands as the line under the short standard (build 67 re-pin)")
        val banned2 = NovaUnderLogo.lineFor("", "Working on your PC", "tool", "terminal")
        eq(banned2, "Working in my Linux", "the wire fallback title never surfaces: the doing-word stands as the line (build 67 re-pin)")
        eq(NovaUnderLogo.lineFor("", "", "", ""), "", "nothing nameable reads empty")
        eq(NovaUnderLogo.lineFor("null", "null", "", ""), "", "literal null fields read empty, never the word")

        println("== Leg 3: the visibility predicate ==")
        ok(NovaUnderLogo.shouldShow(true, true, true), "shows: chat + logo + a step running — whenever she works")
        ok(!NovaUnderLogo.shouldShow(false, true, true), "hidden off the chat screen")
        ok(!NovaUnderLogo.shouldShow(true, false, true), "hidden when the logo stands down")
        ok(!NovaUnderLogo.shouldShow(true, true, false), "hidden when idle — gone when she finishes")
        // The placement arithmetic: 52 + (56 * 711/1043 = 38) + 4.
        eq(NovaUnderLogo.zoneTopMarginDp(52, 56), 94, "zone seat computed from the placement's own numbers")

        println("== Leg 4: the wiring census ==")
        val act = File(srcRoot, "NovaMainActivity.kt").readText()
        ok(
            // BUILD 65 FREEZE RE-PIN Q7 (2026-11-23; gate-expectation fence, parent sign-off of record in
            // FREEZE-REPORT.md): re-pinned to the vc131 form — vc131 (§5b) chartered the replacement of
            // the floating-logo overlay: floatingLogoWidthPx was deleted and the in-flow header mark
            // stands at fixed 52dp (NovaMainActivity.kt headerMarkLp, per the owner's 2026-11-21 rider).
            // Registration re-pinned Vc92RenderFixture for the new form and missed this leg.
            act.contains("NovaUi.dp(this, 52)"),
            "the header mark's size of record: the in-flow header mark stands at fixed 52dp (vc131 form; the floating-logo overlay was deleted by vc131)"
        )
        ok(
            act.contains("NovaUnderLogo.shouldShow("),
            "tickChrome's zone is driven through the one predicate seam"
        )
        ok(
            act.contains("NovaUnderLogo.lineFor("),
            "the zone's line comes from the pure seam"
        )
        // BUILD 149 RE-PIN (named, with reason): the
        // §UPTOP-SPECIFIC fix separated tickChrome's step
        // read from the thinking feeder — lineFor is now
        // fed from the feeder read (`it`), not the folded
        // `running`. The pin's substance is unchanged:
        // lineFor still receives ONLY the phrase fields —
        // no target, no site is woven into the line.
        ok(
            act.contains("NovaUnderLogo.lineFor(it.doing, it.title, it.type, it.icon)") &&
                !act.contains("lineFor(it.doing, it.title, it.type, it.icon, it.target"),
            "SHORT-STANDARD WIRING (2026-11-22, owner 10:03 EST): the drive passes ONLY the phrase fields into lineFor - no target, no site: the step's object is never woven into the line (the floor wiring of 04:36 EST is superseded) (build-149 re-pin: feeder read separated)"
        )
        // RE-PIN (2026-11-22) — OWNER'S STEP-LINE LAW
        // (2026-11-22 09:24–09:35 EST, closed with his word
        // "Law"; gate-expectation fence sign-off = his named
        // order here): the zone's dress changes whole — the
        // bare grey line is superseded. The words stand in
        // LIGHT SILVER #C9C9C9 (his final pick, 09:33 EST,
        // over the soft white first suggested), the kind icon
        // in her blue #8AB6FF, the line inside a soft pill
        // bubble, and the bubble always shows the WHOLE
        // sentence (wrap legs below). The 13sp size stands.
        eq(
            NovaUnderLogo.TEXT_ARGB, 0xFFC9C9C9.toInt(),
            "STEP-LINE LAW (2026-11-22, owner 09:33 EST): NovaUnderLogo.TEXT_ARGB == #C9C9C9 - the doing-line's words in light silver"
        )
        eq(
            NovaUnderLogo.ICON_ARGB, 0xFF8AB6FF.toInt(),
            "STEP-LINE LAW (2026-11-22, owner 09:35 EST): NovaUnderLogo.ICON_ARGB == #8AB6FF - the kind icon in her blue"
        )
        ok(
            act.contains("13f, NovaUnderLogo.TEXT_ARGB"),
            "the zone's line is 13sp in the law's silver (smaller than body text)"
        )
        ok(
            act.contains("NovaUi.lineIcon(this, iconRes, 15, NovaUnderLogo.ICON_ARGB)"),
            "STEP-LINE LAW (2026-11-22): the zone's kind icon is drawn in her blue at the drive"
        )
        // No mode state in the zone's drive (owner, 2026-11-21
        // 19:59 EST: the Plan/Build mode is removed; the line
        // shows whenever she works): the whole under-logo block
        // of tickChrome, from its comment to the predicate call,
        // names no mode seam.
        val driveBlock = act.substringAfter("The under-logo step line rides the same tick")
            .substringBefore("val show = NovaUnderLogo.shouldShow(")
        ok(
            !driveBlock.contains("stepsDisplayOn") && !driveBlock.contains("NovaWorkMode"),
            "the zone's drive consults no mode state — it keys off she is working"
        )
        // The zone's dress (RE-PIN 2026-11-22, the STEP-LINE
        // LAW above): the under-logo block of buildFace now
        // sets the soft pill bubble — a rounded background at
        // the seam's radius, with the sentence padded inside
        // it — where the shipped form set none. The old
        // no-background leg is superseded by the law, by name.
        val zoneBlock = act.substringAfter("val zone = LinearLayout(this)").substringBefore("root.addView(zone")
        ok(
            zoneBlock.contains("zone.background = NovaUi.rounded(") && zoneBlock.contains("NovaUnderLogo.BUBBLE_RADIUS_DP"),
            "STEP-LINE LAW (2026-11-22): the zone carries the soft pill bubble - a rounded background at NovaUnderLogo.BUBBLE_RADIUS_DP"
        )
        ok(
            zoneBlock.contains("zone.setPadding(") && zoneBlock.contains("NovaUnderLogo.BUBBLE_PAD_H_DP") && zoneBlock.contains("NovaUnderLogo.BUBBLE_PAD_V_DP"),
            "STEP-LINE LAW (2026-11-22): the bubble pads the sentence inside it (the seam's horizontal + vertical padding)"
        )
        ok(
            !zoneBlock.contains("ellipsize") && !zoneBlock.contains("setSingleLine") && !zoneBlock.contains("maxLines"),
            "STEP-LINE LAW (2026-11-22, owner 09:31 EST): the WHOLE sentence always - the zone's line carries no ellipsis, no single-line clamp and no max-lines cap, so a long step wraps to a second line inside the bubble"
        )
        // The surfaces stay apart: the in-chat render paths
        // carry no under-logo reference at all.
        val stepsView = File(srcRoot, "NovaStepsView.kt").readText()
        ok(!stepsView.contains("NovaUnderLogo"), "NovaStepsView untouched by the under-logo surface")
        val steps = File(srcRoot, "NovaSteps.kt").readText()
        ok(!steps.contains("NovaUnderLogo"), "NovaSteps untouched by the under-logo surface")

        println("== Leg 5: OWNER RIDER 2 binding legs (head item of the 138 / 15.5.46 freeze) ==")
        // RE-PIN / NEW PINS (2026-11-22) - OWNER RIDER 2 (2026-11-22, owner's order 2026-11-22 04:20-04:24 EST at the tab build freeze, pointing at the 2026-11-21 18:41 preview - 'This what I want'; gate-expectation fence satisfied by his named order here):
        // the detailed step blocks are OUT of the chat entire;
        // while she works the chat shows ONLY the "Nova is
        // working" line; the record machinery stands whole,
        // unrendered in the chat flow. This fixture is the
        // binding legs' home: it is the Rider surface's own
        // fixture (the under-logo zone + the surfaces-apart
        // census over NovaMainActivity / NovaStepsView /
        // NovaSteps), so the chat-flow census rides its Leg 4
        // wiring census.
        ok(
            !act.contains("NovaStepsView.episodesView("),
            "RIDER 2 (a) (2026-11-22): NovaMainActivity contains NO NovaStepsView.episodesView( call - no step blocks render into the chat, live or settled"
        )
        ok(
            // Scrollfix gate-expectation correction, pre-freeze
            // (2026-11-22, Stage B lane): the construction moved
            // to the model's WORKING item + bind; the pinned
            // truth (only the working line, gated on the turn's
            // actual liveness) stands in the new form.
            act.contains("if (turnLive)") && act.contains("NovaChatListModel.Kind.WORKING -> buildWorkingLine()") && act.contains("turnLive = turnLive") && act.contains("\"Nova is working\""),
            "RIDER 2 (b) (2026-11-22; Stage B surface form): the live position builds ONLY the working line, gated on turnLive - the model input carries the render's turnLive and the WORKING bind builds buildWorkingLine(), text 'Nova is working' in NovaMainActivity"
        )
        ok(
            !act.contains("class WorkingDotsView") && !act.contains("buildWorkingDots") && !act.contains("workingDots"),
            "RIDER 2 (c) (2026-11-22): WorkingDotsView / buildWorkingDots / workingDots are ABSENT entire (no class, no builder, no field)"
        )
        ok(
            stepsView.contains("fun episodesView("),
            "RIDER 2 (d) (2026-11-22): NovaStepsView.episodesView still EXISTS as record machinery (its definition stands in NovaStepsView.kt) - the record is kept, the rendering is gone"
        )
        // PACE - FINAL SPLIT (owner, 2026-11-22 04:31 EST:
        // "The top part make it -.2", then 04:32 EST: "Slow
        // it down the top part speed -1"): the -.2 / -1 dial
        // belongs to the TOP part only. The in-chat blink
        // stays NOMINAL - a 2.0 s cycle. Supersedes the
        // combined figures of 04:26-04:30 EST (~3 s, ~3.8 s,
        // and the combined 2.5 s) wherever they stood.
        val workingLine = act.substringAfter("private class WorkingLineView").substringBefore("object NovaFaceLogic")
        ok(
            workingLine.contains("% 2000L") && workingLine.contains("0.25f + 0.5f * w") &&
                !workingLine.contains("2500L") && !workingLine.contains("3000L") && !workingLine.contains("3800L") && !workingLine.contains("1200"),
            "RIDER 2 BLINK PACE - FINAL SPLIT (2026-11-22, owner 04:31 EST): the 'Nova is working' blink stays NOMINAL - a 2000 ms cycle breathing 0.25 <-> 0.75 in WorkingLineView; 2500L / 3000L / 3800L / 1200L do NOT stand in it"
        )
        // UNDER-LOGO HOLD - TOP PART FINAL (owner,
        // 2026-11-22 04:32 EST: "Slow it down the top part
        // speed -1"; his speed dial: nominal hold 2.0 s,
        // -.2 -> 2.5 s at 04:31 EST, -1 -> 5.0 s at 04:32
        // EST, the standing figure): a shown doing-line
        // holds at least 5.0 s before the next step's line
        // replaces it; the first line shows at once and
        // hiding at finish is immediate. (No leg pinned a
        // timed hold before; added 2026-11-22 - the earlier
        // same-step hold statement of 04:26-04:28 EST is
        // carried into this timed form.)
        eq(
            NovaUnderLogo.MIN_HOLD_MS, 5000L,
            "TOP-LINE HOLD (2026-11-22, owner 04:32 EST speed -1): NovaUnderLogo.MIN_HOLD_MS == 5000L - the 5.0 s minimum hold (2500L does not stand)"
        )
        ok(
            !NovaUnderLogo.holdExpired(1000L, 1000L + 4999L) && NovaUnderLogo.holdExpired(1000L, 1000L + 5000L) &&
                NovaUnderLogo.holdExpired(1000L, 1000L + 9000L) && NovaUnderLogo.holdExpired(0L, 123L),
            "TOP-LINE HOLD (2026-11-22, owner 04:32 EST): holdExpired - not expired before 5000 ms, expired at/after 5000 ms, and no wait when nothing stands (shownSinceMs <= 0)"
        )
        // BUILD 149 RE-PIN (named, with reason): the
        // §UPTOP-SPECIFIC fix routes the swap through
        // NovaUnderLogo.swapDue, whose governing first
        // term IS holdExpired(shownSinceMs, nowMs) — the
        // hold still governs step-to-step swaps; swapDue
        // only adds that a step's own line never waits
        // out a feeder line's hold (the DUE behaviour is
        // pinned purely in UptopBubbleFixture). The
        // stamp-at-swap and reset-on-hide assertions
        // stand exactly as pinned.
        ok(
            act.contains("private var underLogoShownSince") && act.contains("NovaUnderLogo.swapDue(") &&
                act.contains("underLogoShownSince = nowMs") && act.contains("underLogoShownSince = 0L"),
            "TOP-LINE HOLD (2026-11-22, owner 04:32 EST): the under-logo drive swaps the shown (text, icon) pair only when holdExpired(underLogoShownSince) passes, stamps underLogoShownSince at the swap, and resets it when the zone hides (build-149 re-pin: swap routed through swapDue, holdExpired its governing term)"
        )
        // SHARPENING FREEZE re-pin + legs (owner, 2026-11-22
        // 17:47 EST — "But it disappears fast"): the finish is
        // NO LONGER immediate. The shipped driver hid the zone
        // whenever no step was running, so every step gap and
        // every finish blanked the line mid-read and reset
        // the hold stamp — the 5 s hold governed swaps that
        // rarely happened. The claim above keeps its source
        // assertions; its "(finish is immediate, never held)"
        // tail is superseded by his word, and the retention
        // below is the standing form.
        // EPISODE 60 RE-PIN (build 105 — owner, 2026-11-29
        // 16:06 EST: "switch back to the steps or it
        // disappears"): the retention below is SUPERSEDED
        // by his newest word. His build-100 screenshot
        // showed the pill parked on one step line for a
        // whole turn; the pill now shows the running step
        // or nothing — a gap clears it, the settle clears
        // it, rendered or not. The two retention legs flip
        // to "" and the leg is re-named for the new law.
        ok(
            NovaUnderLogo.zoneLine("Writing the code", "Reading your instructions", turnLive = true, answerRendered = false) == "Writing the code" &&
                NovaUnderLogo.zoneLine("", "Reading your instructions", turnLive = true, answerRendered = false) == "" &&
                NovaUnderLogo.zoneLine("", "Reading your instructions", turnLive = false, answerRendered = false) == "" &&
                NovaUnderLogo.zoneLine("", "Reading your instructions", turnLive = false, answerRendered = true) == "" &&
                NovaUnderLogo.zoneLine("", "", turnLive = true, answerRendered = false) == "",
            "EPISODE 60 (2026-11-29, owner 16:06 EST): the pill shows the running step's line or nothing — a step gap clears it mid-turn, the final line never parks after settle, and the zone stands clear whether or not the answer has rendered"
        )
        ok(
            !NovaUnderLogo.answerRendered("m1", "m1") && NovaUnderLogo.answerRendered("m2", "m1") &&
                NovaUnderLogo.answerRendered("m2", "") && !NovaUnderLogo.answerRendered("", ""),
            "TOP-LINE RETENTION: the answer counts as rendered only when her newest completion speech is a new one"
        )
        // EPISODE 51 RE-PIN (2026-11-27; screen-reset lane):
        // the leg above used to close "— notes and his
        // messages never clear the line". That was the
        // shipped driver's nova-only scan, and it is the
        // defect: the screen-automation / background-agent
        // road posts NO "nova" answer — its finish is spoken
        // as a note (NovaConfirm → surfaceNote) — so the
        // pill froze on the last step forever. The driver
        // now scans her completion speech through
        // NovaUnderLogo.isCompletionSpeech (nova + note);
        // HIS messages still never clear the line, and the
        // retention while work is open is untouched (the
        // zoneLine legs above stand unmoved).
        // (Episode 60, build 105: the retention named in
        // that last clause is itself superseded — see the
        // re-pin above. The completion-speech seam and its
        // legs here stand as they were: the scan still runs
        // in the driver and still feeds the zoneLine call;
        // it no longer holds the line.)
        ok(
            NovaUnderLogo.isCompletionSpeech("nova") && NovaUnderLogo.isCompletionSpeech("note") &&
                !NovaUnderLogo.isCompletionSpeech("user") && !NovaUnderLogo.isCompletionSpeech(""),
            "EPISODE 51 RE-PIN (2026-11-27): completion speech is her two kinds — \"nova\" answers and \"note\" finishes (the automation road's spoken finish); his messages never clear the line"
        )
        ok(
            act.contains("NovaUnderLogo.isCompletionSpeech(mm.optString(\"kind\"))"),
            "EPISODE 51 RE-PIN (2026-11-27): tickChrome's zone scan reads message kinds through the completion-speech seam"
        )
        ok(
            act.contains("NovaUnderLogo.zoneLine(") && act.contains("NovaUnderLogo.answerRendered(newestNovaId, underLogoTurnAnchor)"),
            "TOP-LINE DRIVE (form standing after Episode 60): the driver decides the shown line through the pure zoneLine seam, anchored on her newest message at the turn's first show — the anchor and scan still feed the call; the running line alone decides"
        )

        println("VcUnderLogoFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
