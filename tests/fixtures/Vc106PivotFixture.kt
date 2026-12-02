package com.nova.agent

import java.io.File

/**
 * Vc106PivotFixture — host proof for vc106 / v15.5.19, "when
 * she's blocked, she pivots" (design: INSPECTION-AND-DESIGN.md
 * §3 + §6; cases: drafts/fixture-cases.md F1–F7).
 *
 * The pins drive the SHIPPED pure seams of record:
 *  - NovaPivot (readOf / alternativesFor / nearestTrueThingFor
 *    / compose) — the reality table as data and the bounded
 *    pure reader;
 *  - NovaLinuxCore.userText — the engine ladder's wall
 *    lines, byte-pinned (vc107 successor of the vc106
 *    PermDoor pins: the door is deleted, its lines retired
 *    with it; the ladder's lines are the diagnosed lines
 *    of record now);
 *  - NovaTurnWall (kindFor / reportFor / carriedLinuxLine /
 *    carriedLinuxState / pivotWallFor / pivotDirective /
 *    isPivotClass / Registry)
 *    — the model-road seam, the F2 correction, pivot-once;
 *  - NovaContext.mdRide — Rider 4: the MEMORY.md ride keeps
 *    the NEWEST facts (last 1,500 chars, line-boundary cut,
 *    the on-file marker), the store body unmodified by
 *    rendering, at/under-cap bodies byte-identical, and the
 *    other riding docs on today's .take(1500) form (the
 *    coordinator's scope ruling);
 *  - the door road's composition is pinned at the same seams
 *    its funnels use (NovaChatDoors.withPivot hands
 *    compose(wallText, readOf(subject), alternativesFor(wall,
 *    goalOriented)) exactly the values composed here), plus
 *    source legs for the one private funnel whose row
 *    selection lives behind it (toggleSettleNote).
 *
 * vc107 SUCCESSORS (pre-freeze, design §5/§6): F1 / F6 /
 * F7(a) and the Termux table pins are RE-DERIVED from the
 * shipped vc107 pivot shape, never copied from the Termux
 * versions: the wall lines are NovaLinuxCore.userText's
 * (NOT_SET_UP / SETUP_FAILED / BUILD_KILLED), the rows are
 * NovaPivot's three Linux rows (W3c), and the F2 seam is
 * carriedLinuxLine / carriedLinuxState (W3a §3). The
 * Termux rows, the fetch-a-Termux cure and the Nova AI
 * alternative are deleted with no successor in this file,
 * exactly as in the shipped table.
 *
 * SHIPPED-FORM NOTE (F6, and F1's read): where the Phase 1
 * draft's wording differs from the shipped implementation,
 * this fixture pins the SHIPPED form. The draft described
 * F6's read of `ls` as "a directory listing — one plain
 * clause"; the shipped bounded reader (§C governs) says
 * "a command for `ls`" — it does not invent a purpose for a
 * bare program name (W1-core.md, fixture note). Pinned as
 * shipped.
 *
 * vc118-A RE-PIN (F8 only, pre-freeze, owner order
 * 2026-11-20 — baked keys): the IMAGE_NO_ROUTE row loses
 * its /key alternative (the /key door is removed entire;
 * the router key is built in, never the user's to save),
 * keeping exactly one alternative — /model, which now
 * routes to Settings › Provider & model — and the row's
 * no-key line + canned report are re-ruled to the
 * built-in-key truth. Every other F8 pin (kind string,
 * pivot-class, 1:1 mapping, negatives) stands unchanged;
 * the re-pin is at equal strength, with the full reason at
 * the F8 section itself.
 *
 * Usage: Vc106PivotFixture <tempdir> <treeRoot>
 */
object Vc106PivotFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, cond: Boolean, detail: Any? = "") {
        if (cond) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    // The diagnosed wall lines, byte-pinned (vc107: the
    // engine ladder's own lines — NovaLinuxCore.userText for
    // the three wall states; these literals are the lines
    // of record the doors embed and the seam carries).
    private val NOT_SET_UP_LINE = "Her Linux isn't set up yet"
    private val SETUP_FAILED_LINE = "Her Linux didn't pass its self-test"
    private val BUILD_KILLED_LINE = "The build was stopped by the phone"

    private val LINUX_NOT_SET_UP_ALT =
        "I run my Linux setup now — it lives inside this app, in my own storage, and running it is mine to do, with no tap needed from you"
    private val LINUX_SETUP_FAILED_ALT =
        "I read the setup's diagnosis from its own record, name the step that failed, and re-run the setup"
    private val LINUX_ENGINE_KILLED_ALT =
        "I open the job's record to see where it stopped, and re-run the job"

    private val F1_COMMAND = "curl -fsSL https://dev.meta.ai/install.sh | bash"
    private val F1_READ =
        "What you gave me, as written, is a `curl` download of a script from `dev.meta.ai`, piped straight into `bash` — in plain words: an installer script from that site, run the moment it arrives; nothing of it has been read beyond its address."

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args.getOrElse(1) { args.getOrElse(0) { "." } })
        fun src(name: String): String =
            File(tree, "project/src/com/nova/agent/$name").readText()
        val doorsSrc = src("NovaChatDoors.kt")
        val chatSrc = src("NovaChat.kt")
        val contextSrc = src("NovaContext.kt")
        val phoneCore = File(tree, "project/assets/phone-core.txt").readText()
        val contract = File(tree, "project/assets/nova-contract.txt").readText()

        wallLinesPinned()
        f1DoorLinuxNotSetUp()
        f2ModelRoad()
        f3ToggleBlocked(doorsSrc)
        f4InstructionsDuty(phoneCore, contract)
        f5NoAlternative()
        f6SetupFailedDoor()
        f7Controls(chatSrc)
        f8ImageNoRoute()
        tablePins()
        rider4MemoryRide(contextSrc, File(args.getOrElse(0) { "." }))

        println("VC106-PIVOT: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
        println("VC106-PIVOT FIXTURE: ALL PASS")
    }

    // ---------- the wall lines themselves ----------

    private fun wallLinesPinned() {
        check(
            "vc107 walls: the ladder's NOT_SET_UP line is byte-identical to the line of record",
            NovaLinuxCore.userText(NovaLinuxCore.BuilderState.NOT_SET_UP) == NOT_SET_UP_LINE
        )
        check(
            "vc107 walls: the ladder's SETUP_FAILED line is byte-identical to the line of record",
            NovaLinuxCore.userText(NovaLinuxCore.BuilderState.SETUP_FAILED) == SETUP_FAILED_LINE
        )
        check(
            "vc107 walls: the ladder's BUILD_KILLED line is byte-identical to the line of record",
            NovaLinuxCore.userText(NovaLinuxCore.BuilderState.BUILD_KILLED) == BUILD_KILLED_LINE
        )
    }

    // ---------- F1: /term at LINUX_NOT_SET_UP (the owner's case, door road) ----------

    private fun f1DoorLinuxNotSetUp() {
        val read = NovaPivot.readOf(F1_COMMAND)
        check(
            "vc106 F1: readOf pins the shipped read of the owner's command (a curl download of a script from dev.meta.ai, piped straight into bash; nothing read beyond its address)",
            read == F1_READ, read
        )
        val alts = NovaPivot.alternativesFor(NovaPivot.Wall.LINUX_NOT_SET_UP, goalOriented = true)
        check(
            "vc107 F1: LINUX_NOT_SET_UP carries exactly the one inside-engine road — she runs her Linux setup now, hers to run, no tap needed (re-derived from the shipped vc107 row; the Termux fetch cure and the Nova AI alternative are deleted with no successor)",
            alts == listOf(LINUX_NOT_SET_UP_ALT), alts
        )
        check(
            "vc107 F1: LINUX_NOT_SET_UP offers the same road on the non-goal road (the row does not vary by goalOriented)",
            NovaPivot.alternativesFor(NovaPivot.Wall.LINUX_NOT_SET_UP, goalOriented = false) == alts
        )
        // The chat funnel's settle: withPivot hands compose the
        // wall text "Not run: <the ladder's line>. <narration>"
        // — the ladder line rides verbatim inside it, first.
        val settle = NovaPivot.compose("Not run: $NOT_SET_UP_LINE", read, alts)
        check(
            "vc107 F1: the composed settle carries the NOT_SET_UP wall line verbatim (after the funnel's \"Not run: \" prefix)",
            settle.startsWith("Not run: $NOT_SET_UP_LINE ")
        )
        check(
            "vc107 F1: compose puts the wall line verbatim first when it is the wall line itself (no prefix)",
            NovaPivot.compose(NOT_SET_UP_LINE, read, alts).startsWith("$NOT_SET_UP_LINE ")
        )
        check(
            "vc107 F1: the settle carries the read after the wall, then the one road, asked as one question",
            settle.contains(F1_READ) &&
                settle.indexOf(F1_READ) > settle.indexOf(NOT_SET_UP_LINE) &&
                settle.trimEnd().endsWith("Shall I run my Linux setup now — it lives inside this app, in my own storage, and running it is mine to do, with no tap needed from you?") &&
                settle.count { it == '?' } == 1
        )
        check(
            // vc107 battery-1 correction, pre-freeze (coordinator):
            // the "installer" ban is scoped to the ALTERNATIVES —
            // the negative's subject is an outside road OFFERED as
            // a cure. The read's own descriptive use ("an installer
            // script from that site", of the owner's curl|bash
            // command) is shipped vc106 text, pinned byte-exact by
            // the F1 read check above; banning the word over the
            // whole settle made the two pins contradict each other.
            "vc107 F1 negative: no outside road anywhere in the composed settle (no Termux, no other app, no fetch-an-installer cure, no permission to grant)",
            !settle.contains("Termux") && !settle.contains("Nova AI") &&
                !settle.contains("permission") &&
                !alts.joinToString(" ").contains("installer")
        )
        check(
            "vc106 F1 negative: nothing claims the script was fetched or run (the read is of the command as written)",
            !settle.contains("downloaded the script") &&
                !settle.contains("ran the script") &&
                !settle.contains("I ran") &&
                !settle.contains("installed the script") &&
                read.contains("nothing of it has been read beyond its address")
        )
    }

    // ---------- F2: the same walls on the model road (seam pins + F2 truth) ----------

    private fun shellDetail(line: String): String = "Not run: $line. (the builder narration rides after it)"

    private fun f2ModelRoad() {
        val notSetUpDetail = shellDetail("her Linux isn't set up yet")
        val failedDetail = shellDetail("her Linux didn't pass its self-test")
        // vc107 battery-1: the model tracks the shipped shell
        // outcome text (NovaChatDoors' KILLED branch), which now
        // carries the ladder's BUILD_KILLED line verbatim — the
        // F2 seam below reads exactly that carried line back.
        val killedDetail = "Shell command was killed before it finished — no exit code came back. The build was stopped by the phone."

        check(
            "vc107 F2: kindFor classifies the shell-tool not-ready results as the three Linux wall kinds",
            NovaTurnWall.kindFor(notSetUpDetail) == NovaTurnWall.LINUX_NOT_SET_UP &&
                NovaTurnWall.kindFor(failedDetail) == NovaTurnWall.LINUX_SETUP_FAILED &&
                NovaTurnWall.kindFor(killedDetail) == NovaTurnWall.LINUX_ENGINE_KILLED
        )
        check(
            "vc107 F2: the seam carries the ladder's line out of the result (carriedLinuxLine returns the CANONICAL line; carriedLinuxState reads it back as its state)",
            NovaTurnWall.carriedLinuxLine(notSetUpDetail) == NOT_SET_UP_LINE &&
                NovaTurnWall.carriedLinuxState(notSetUpDetail) == NovaLinuxCore.BuilderState.NOT_SET_UP &&
                NovaTurnWall.carriedLinuxLine(failedDetail) == SETUP_FAILED_LINE &&
                NovaTurnWall.carriedLinuxState(failedDetail) == NovaLinuxCore.BuilderState.SETUP_FAILED &&
                NovaTurnWall.carriedLinuxLine(killedDetail) == BUILD_KILLED_LINE &&
                NovaTurnWall.carriedLinuxState(killedDetail) == NovaLinuxCore.BuilderState.BUILD_KILLED
        )
        val notSetUpReport = NovaTurnWall.reportFor(NovaTurnWall.LINUX_NOT_SET_UP, notSetUpDetail)
        val failedReport = NovaTurnWall.reportFor(NovaTurnWall.LINUX_SETUP_FAILED, failedDetail)
        check(
            "vc107 F2 truth: the report at LINUX_NOT_SET_UP carries the ladder line as its wall part, verbatim, and names the inside setup as the next step",
            notSetUpReport.contains("I stopped on that one: $NOT_SET_UP_LINE — so nothing can run in the builder.") &&
                notSetUpReport.contains("the whole setup lives inside this app and is mine to run")
        )
        check(
            "vc107 F2 truth: the report at LINUX_SETUP_FAILED carries the ladder line as its wall part, verbatim",
            failedReport.contains("I stopped on that one: $SETUP_FAILED_LINE — so the builder can't run yet.")
        )
        check(
            "vc107 F2 truth negative: NO pop-up promise and NO outside cure in any Linux report (the vc102 false promise stays deleted at root; no Termux, no Settings grant, no other app)",
            !notSetUpReport.contains("pop-up") && !failedReport.contains("pop-up") &&
                !notSetUpReport.contains("Termux") && !failedReport.contains("Termux") &&
                !NovaTurnWall.reportFor(NovaTurnWall.LINUX_NOT_SET_UP).contains("Additional permissions")
        )
        check(
            "vc107 F2: the three Linux kinds are pivot-class, each mapping 1:1 to its reality-table row, with a directive carrying the table entry verbatim + the duty",
            NovaTurnWall.isPivotClass(NovaTurnWall.LINUX_NOT_SET_UP) &&
                NovaTurnWall.isPivotClass(NovaTurnWall.LINUX_SETUP_FAILED) &&
                NovaTurnWall.isPivotClass(NovaTurnWall.LINUX_ENGINE_KILLED) &&
                NovaTurnWall.pivotWallFor(NovaTurnWall.LINUX_NOT_SET_UP, notSetUpDetail) == NovaPivot.Wall.LINUX_NOT_SET_UP &&
                NovaTurnWall.pivotWallFor(NovaTurnWall.LINUX_SETUP_FAILED, failedDetail) == NovaPivot.Wall.LINUX_SETUP_FAILED &&
                NovaTurnWall.pivotWallFor(NovaTurnWall.LINUX_ENGINE_KILLED, killedDetail) == NovaPivot.Wall.LINUX_ENGINE_KILLED &&
                (NovaTurnWall.pivotDirective(NovaTurnWall.LINUX_NOT_SET_UP, notSetUpDetail) ?: "").let { d ->
                    d.contains("wall kind: ${NovaTurnWall.LINUX_NOT_SET_UP}") &&
                        d.contains(LINUX_NOT_SET_UP_ALT) &&
                        d.contains("offer only the attached alternatives, as a question")
                }
        )
        // Pivot-once, at the registry seam NovaChat's wall branch
        // consults: the first hit of a kind notes (the seam opens
        // and the directive rides to the brain); a second hit of
        // the same kind in the same turn cannot note again, so
        // the branch falls to the canned report and ends the turn.
        val turnPivots = NovaTurnWall.Registry()
        val kind = NovaTurnWall.LINUX_NOT_SET_UP
        val firstOpens = NovaTurnWall.pivotDirective(kind, notSetUpDetail) != null && turnPivots.note(kind)
        val secondOpens = NovaTurnWall.pivotDirective(kind, notSetUpDetail) != null && turnPivots.note(kind)
        check(
            "vc106 F2/F7e pivot-once: the pivot registry notes a wall kind exactly once per turn — the second hit of the same kind settles canned (reportFor is the settle the seam falls to)",
            firstOpens && !secondOpens &&
                NovaTurnWall.reportFor(kind, notSetUpDetail).contains("I stopped on that one:")
        )
    }

    // ---------- F3: toggle BLOCKED, helper down (evidence-gated offers) ----------

    private fun f3ToggleBlocked(doorsSrc: String) {
        // The shipped terminal BLOCKED string (NovaBridge's step-6
        // form), state as last re-read: bluetooth still on.
        val blockedBase =
            "BLOCKED: I tried every tile attempt (bounded retries, the state re-read by me before each tap) and the Settings screen route — the state currently reads on for Bluetooth, not the off I was asked for (tile attempts used: 3 of 3, last re-read by me just now)."
        val blockedWithEvidence = blockedBase + " Direct route: the helper answered, but the state did not change."

        check(
            "vc106 F3: kindFor classifies the terminal BLOCKED string as BLOCKED, with and without its evidence line",
            NovaTurnWall.kindFor(blockedBase) == NovaTurnWall.BLOCKED &&
                NovaTurnWall.kindFor(blockedWithEvidence) == NovaTurnWall.BLOCKED
        )
        check(
            "vc106 F3: row selection at the seam — a BLOCKED string WITHOUT a \"Direct route:\" evidence line keys TOGGLE_BLOCKED_HELPER_DOWN (helper down, route untried)",
            NovaTurnWall.pivotWallFor(NovaTurnWall.BLOCKED, blockedBase) == NovaPivot.Wall.TOGGLE_BLOCKED_HELPER_DOWN
        )
        check(
            "vc106 F3: row selection at the seam — WITH the \"Direct route:\" evidence line it keys TOGGLE_BLOCKED (the direct route was attempted)",
            NovaTurnWall.pivotWallFor(NovaTurnWall.BLOCKED, blockedWithEvidence) == NovaPivot.Wall.TOGGLE_BLOCKED
        )
        val helperAlts = NovaPivot.alternativesFor(NovaPivot.Wall.TOGGLE_BLOCKED_HELPER_DOWN, goalOriented = false)
        val blockedAlts = NovaPivot.alternativesFor(NovaPivot.Wall.TOGGLE_BLOCKED, goalOriented = false)
        check(
            "vc106 F3: the HELPER_DOWN row offers exactly two roads — start her direct route herself, and his own tap (Quick Settings / Settings switch)",
            helperAlts.size == 2 &&
                helperAlts[0].contains("I start my direct route myself") &&
                helperAlts[1].contains("Quick Settings"),
            helperAlts
        )
        check(
            "vc106 F3: the TOGGLE_BLOCKED row offers his own tap ONLY — no direct-route offer where the route was attempted",
            blockedAlts.size == 1 &&
                blockedAlts[0].contains("Quick Settings") &&
                blockedAlts.none { it.contains("direct route", ignoreCase = true) },
            blockedAlts
        )
        // The door funnel's composition, reproduced at the seams
        // toggleSettleNote composes from: wallText = "<kind>
        // <target>: <r>", read = the ask restated with the state
        // as last re-read (from the string's own evidence).
        val wallText = "bluetooth off: $blockedBase"
        val read = "What you asked: turn bluetooth off — as I last read it, bluetooth is still on."
        val helperSettle = NovaPivot.compose(wallText, read, helperAlts)
        check(
            "vc106 F3: the helper-down settle — wall verbatim first, the read restating the ask with the state as last re-read, both offers named, closed as one question",
            helperSettle.startsWith("$wallText ") &&
                helperSettle.contains(read) &&
                helperSettle.contains("I start my direct route myself") &&
                helperSettle.contains("Quick Settings") &&
                helperSettle.trimEnd().endsWith("Which shall it be?")
        )
        val evidenceSettle = NovaPivot.compose("bluetooth off: $blockedWithEvidence", read, blockedAlts)
        check(
            "vc106 F3: the attempted settle — the one offer asked as his own tap, and NO direct-route start offer rides (the wall's own \"Direct route:\" evidence line is the only direct-route wording)",
            evidenceSettle.trimEnd()
                .endsWith("Will you flip it yourself in Quick Settings or on its Settings switch, and I name the state as I read it?") &&
                !evidenceSettle.contains("I start my direct route myself")
        )
        check(
            "vc106 F3 negative: no third alternative on either row, and nothing claims the toggle changed (no OK, no \"is now off\", no \"I changed it\")",
            helperAlts.size == 2 && blockedAlts.size == 1 &&
                !helperSettle.contains("is now off") && !helperSettle.contains("I changed it") &&
                !helperSettle.contains("OK:") &&
                !evidenceSettle.contains("is now off") && !evidenceSettle.contains("I changed it")
        )
        // toggleSettleNote itself is private; its row selection
        // and its OK passthrough are pinned at source, in the
        // region the funnel ships (coordinator-notes item 6:
        // the evidence SELECTS the row — no dead filter).
        val toggleRegion = doorsSrc
            .substringAfter("private fun toggleSettleNote")
            .substringBefore("fun runChatTerminal")
        check(
            "vc106 F3 source: toggleSettleNote selects the row BY the evidence (\"Direct route:\" → TOGGLE_BLOCKED, its absence → TOGGLE_BLOCKED_HELPER_DOWN) and composes through NovaPivot",
            toggleRegion.contains("if (r.contains(\"Direct route:\")) NovaPivot.Wall.TOGGLE_BLOCKED") &&
                toggleRegion.contains("else NovaPivot.Wall.TOGGLE_BLOCKED_HELPER_DOWN") &&
                toggleRegion.contains("NovaPivot.compose(wallText, read, alternatives)") &&
                !toggleRegion.contains("filter")
        )
        check(
            "vc106 F7c source: toggleSettleNote returns a non-BLOCKED string byte-identical (the OK passthrough — the kind/target/result wall text untouched, no pivot)",
            toggleRegion.contains("if (!r.startsWith(\"BLOCKED\")) return wallText") &&
                toggleRegion.contains("val wallText = \"\$kind \$target: \$r\"")
        )
    }

    // ---------- F4: the instructions-duty case (text pins) ----------

    private fun f4InstructionsDuty(phoneCore: String, contract: String) {
        check(
            "vc106 F4 (vc107 re-point: the diagnosed-line clause now names the Linux ladder — W5's shipped wording): phone-core.txt carries THE PIVOT law (three parts and never fewer; the wall in one line, a diagnosed line never reworded)",
            phoneCore.contains("## THE PIVOT - when she is blocked (beside Law 6)") &&
                phoneCore.contains("THE PIVOT (when she is blocked). When a step hits a wall") &&
                phoneCore.contains("her answer has three parts and never fewer") &&
                phoneCore.contains("a diagnosed wall line — her Linux state ladder's own line among them — is spoken as diagnosed, never reworded")
        )
        check(
            "vc106 F4: phone-core.txt carries the WORKAROUND SEARCH section Law 6 references (official sources, GitHub, web, YouTube as leads; a search result is a lead, not the fix)",
            phoneCore.contains("## THE WORKAROUND SEARCH (Law 6, written out)") &&
                phoneCore.contains("official sources first, then GitHub, then the web, then YouTube as leads") &&
                phoneCore.contains("A search result is a lead, not the fix") &&
                phoneCore.contains("A failure she has not searched is not final")
        )
        check(
            "vc106 F4: phone-core's pivot prohibitions stand (a read not done is never claimed; an unlisted cure is never invented; his own refusal never pivoted around; no pop-up re-promised)",
            phoneCore.contains("a read she did not do is never claimed") &&
                phoneCore.contains("an unlisted cure is never invented") &&
                phoneCore.contains("A refusal the owner gave (an approval the owner turned down) is never pivoted around") &&
                phoneCore.contains("no pop-up where the diagnosis says none exists")
        )
        check(
            "vc106 F4: nova-contract.txt CORE carries the compressed pivot duty with the four prohibitions",
            contract.contains("The pivot — when you are blocked") &&
                contract.contains("your answer has three parts and never fewer") &&
                contract.contains("a read you did not do is never claimed") &&
                contract.contains("an unlisted cure is never invented") &&
                contract.contains("Never pivot around a refusal the owner gave") &&
                contract.contains("never re-promise what the wall ruled out: no pop-up where the diagnosis says none exists")
        )
        check(
            "vc106 F4: NovaLocalPersonality TEXT carries the distilled duty — and never claims a search it cannot run (the local brain has no tool loop)",
            NovaLocalPersonality.TEXT.contains("WHEN YOU ARE BLOCKED:") &&
                NovaLocalPersonality.TEXT.contains("never claim a search you cannot run") &&
                NovaLocalPersonality.TEXT.contains("never invent an unlisted cure") &&
                NovaLocalPersonality.TEXT.contains("never re-promise what the wall ruled out") &&
                NovaLocalPersonality.TEXT.contains("never pivot around a refusal the owner gave") &&
                NovaLocalPersonality.TEXT.contains("name the nearest true thing as a statement, not a choice")
        )
    }

    // ---------- F5: a wall with NO real alternative (connection, not-implemented) ----------

    private fun f5NoAlternative() {
        val wall = NovaPivot.Wall.CONNECTION_NOT_IMPLEMENTED
        val nearest = NovaPivot.nearestTrueThingFor(wall)
        check(
            "vc106 F5: CONNECTION_NOT_IMPLEMENTED's table row is NONE, and nearestTrueThingFor states what the connection carries today (pairing, state and presence)",
            NovaPivot.alternativesFor(wall).isEmpty() &&
                NovaPivot.alternativesFor(wall, goalOriented = true).isEmpty() &&
                nearest == "What the connection carries today is pairing, state and presence: I can open it, hold it, show its state and close it.",
            nearest
        )
        val wallLine = "Sending work to the PC is not built on the phone in this build — that is a later build's work."
        val read = "What you asked: send a job to the PC."
        val settle = NovaPivot.compose(wallLine, read, NovaPivot.alternativesFor(wall), nearest)
        check(
            "vc106 F5: the composed settle is the plain no-alternative form + the nearest true thing as a statement, after the wall and the read",
            settle.startsWith("$wallLine $read ") &&
                settle.contains("There's no other road in my documents for this one today.") &&
                settle.trimEnd().endsWith(nearest ?: "<null>")
        )
        check(
            "vc106 F5 negative: NO question is faked where there is nothing to choose, and no cure is invented (no question mark, no Shall I / Will you / Which shall it be)",
            !settle.contains("?") &&
                !settle.contains("Shall I") && !settle.contains("Will you") &&
                !settle.contains("Which shall it be")
        )
    }

    // ---------- F6: SETUP_FAILED via the door (the thin pivot) ----------

    private fun f6SetupFailedDoor() {
        // SHIPPED-FORM PIN (see the header note): the shipped
        // bounded reader reads `ls` as "a command for `ls`" —
        // NOT the draft's "a directory listing".
        val read = NovaPivot.readOf("ls")
        check(
            "vc106 F6: readOf(\"ls\") is the shipped §C-honest form — \"a command for `ls`\" (no purpose invented for a bare program name; differs from the Phase 1 draft's wording, pinned as shipped)",
            read == "What you gave me, as written, is a command for `ls`.", read
        )
        val alts = NovaPivot.alternativesFor(NovaPivot.Wall.LINUX_SETUP_FAILED, goalOriented = true)
        check(
            "vc107 F6: LINUX_SETUP_FAILED carries exactly the one road the wall leaves open — read the diagnosis, name the failing step, re-run the setup (the debugging loop's form; re-derived from the shipped vc107 row)",
            alts == listOf(LINUX_SETUP_FAILED_ALT), alts
        )
        val settle = NovaPivot.compose(SETUP_FAILED_LINE, read, alts)
        check(
            "vc107 F6: the door composition is exact — wall verbatim first, then the shipped read, then exactly the one diagnosis-and-re-run question",
            settle == "$SETUP_FAILED_LINE $read Shall I read the setup's diagnosis from its own record, name the step that failed, and re-run the setup?" &&
                settle.count { it == '?' } == 1,
            settle
        )
        check(
            "vc107 F6: LINUX_ENGINE_KILLED carries exactly its one road — open the job's record, re-run the job — on both goal flags, and nearestTrueThingFor stays null for all three Linux rows (each has a real road)",
            NovaPivot.alternativesFor(NovaPivot.Wall.LINUX_ENGINE_KILLED, goalOriented = true) == listOf(LINUX_ENGINE_KILLED_ALT) &&
                NovaPivot.alternativesFor(NovaPivot.Wall.LINUX_ENGINE_KILLED, goalOriented = false) == listOf(LINUX_ENGINE_KILLED_ALT) &&
                NovaPivot.nearestTrueThingFor(NovaPivot.Wall.LINUX_NOT_SET_UP) == null &&
                NovaPivot.nearestTrueThingFor(NovaPivot.Wall.LINUX_SETUP_FAILED) == null &&
                NovaPivot.nearestTrueThingFor(NovaPivot.Wall.LINUX_ENGINE_KILLED) == null
        )
    }

    // ---------- F7: control cases — the pivot must NOT fire ----------

    private fun f7Controls(chatSrc: String) {
        check(
            "vc107 F7a successor: a READY engine result does NOT pivot (there is no wall) — an ordinary successful shell result classifies as NO wall kind, so no pivot text can attach (the vc106 REQUESTABLE no-pivot control's successor: vc107 has no askable state left to carry)",
            NovaTurnWall.kindFor("Python 3.14.10\nnova-probe") == null
        )
        check(
            "vc106 F7d: APPROVAL_REFUSED is not pivot-class (his own refusal is never pivoted around) — isPivotClass false, no wall row, no directive",
            NovaTurnWall.kindFor("That action was not approved, so nothing ran.") == NovaTurnWall.APPROVAL_REFUSED &&
                !NovaTurnWall.isPivotClass(NovaTurnWall.APPROVAL_REFUSED) &&
                NovaTurnWall.pivotWallFor(NovaTurnWall.APPROVAL_REFUSED, "That action was not approved, so nothing ran.") == null &&
                NovaTurnWall.pivotDirective(NovaTurnWall.APPROVAL_REFUSED, "That action was not approved, so nothing ran.") == null
        )
        check(
            "vc106 F7b/c: success settles untouched at the seam — a successful shell result and a successful toggle string classify as NO wall (kindFor null, so no pivot text can attach)",
            NovaTurnWall.kindFor("total 8\n-rw-r--r-- 1 nova nova 128 file.txt") == null &&
                NovaTurnWall.kindFor("OK: Bluetooth is now off — I changed it through my direct route and verified the change by re-reading the state myself.") == null
        )
        // vc111 re-pin 2026-11-20: the pivot registry moved onto the turn context (ctx.pivots.note NovaChat.kt:4341 / ctx.pivots.clear() :3617); the pivotDirective and directive-append conjuncts stand.
        // Unified-loop re-pin (2026-11-21): beat (c) — the
        // model now receives the BOUNDED observation of the
        // tool result, and the pivot directive appends to
        // that observation exactly as it appended to the raw
        // result before (observed + "\n\n" + pivotDirective);
        // the registry conjuncts stand unchanged.
        // Wall-mechanics re-pin (2026-11-27, Part 4): the seam
        // call now also carries his per-blocker wall mechanics
        // (NovaWallMechanics.loadEntries()) into pivotDirective;
        // the registry and directive-append conjuncts stand.
        check(
            "vc106 F7 source: NovaChat's wall branch opens the seam only through the pivot registry (ctx.pivots.note) with the directive appended to the tool result's bounded observation — the canned settle stands behind it for the second hit",
            chatSrc.contains("NovaTurnWall.pivotDirective(") &&
                chatSrc.contains("NovaWallMechanics.loadEntries()") &&
                chatSrc.contains("ctx.pivots.note(wallKind)") &&
                chatSrc.contains("ctx.pivots.clear()") &&
                chatSrc.contains("observed + \"\\n\\n\" + pivotDirective")
        )
    }

    // ---------- Rider 4: the MEMORY.md ride keeps the NEWEST facts ----------

    private fun rider4MemoryRide(contextSrc: String, tempDir: File) {
        val marker = "[… earlier lines on file …]"
        // Synthetic line-appended MEMORY.md: 60 timestamped-style
        // fact lines, 41 chars each + newline — 2,519 chars, well
        // over the 1,500-char ride cap, the cut falling mid-line.
        val lines = (0 until 60).map { "- fact ${it.toString().padStart(3, '0')} " + "a".repeat(30) }
        val body = lines.joinToString("\n")
        val oldest = lines.first()
        val newest = lines.last()
        val ride = NovaContext.mdRide("MEMORY.md", body)

        check(
            "vc106 Rider4 (a): an over-cap MEMORY.md ride renders its NEWEST facts — the last fact line present, whole, at the ride's end",
            ride.endsWith(newest) && ride.contains(newest) && body.length > 1500,
            "rideTail=${ride.takeLast(60)}"
        )
        check(
            "vc106 Rider4 (a): the ride is marker-prefixed and line-boundary clean — the first kept line is a whole fact line from the body, and the kept tail is at most the 1,500-char cap",
            ride.startsWith("$marker\n") &&
                NovaContext.MD_RIDE_EARLIER_MARKER == marker &&
                ride.split("\n")[1] in lines &&
                ride.length - marker.length - 1 <= 1500,
            ride.take(80)
        )
        check(
            "vc106 Rider4 (a): a cut that lands exactly on a line boundary keeps the full tail (no line dropped past the boundary)",
            NovaContext.mdRide("MEMORY.md", "x".repeat(499) + "\n" + "y".repeat(1500)) ==
                marker + "\n" + "y".repeat(1500)
        )
        check(
            "vc106 Rider4 (b): a fact older than the cut is ABSENT from the ride and PRESENT in the body it came from — and rendering leaves its input byte-identical (the ride is a view)",
            !ride.contains(oldest) && body.contains(oldest) &&
                NovaContext.mdRide("MEMORY.md", body) == ride && body == lines.joinToString("\n")
        )
        // The store leg, at the seam the code exposes: the body
        // mdDocs holds is the body mdRide renders from, and
        // rendering never writes it back.
        NovaStore.init(tempDir)
        NovaScreens2.mdDoc("MEMORY.md")?.put("body", body)
        val storedBefore = NovaScreens2.mdDoc("MEMORY.md")?.optString("body") ?: "<missing>"
        val storeRide = NovaContext.mdRide("MEMORY.md", storedBefore)
        val storedAfter = NovaScreens2.mdDoc("MEMORY.md")?.optString("body") ?: "<missing>"
        check(
            "vc106 Rider4 (b): mdDocs' stored MEMORY.md body is UNMODIFIED by rendering — the old fact stays in the store, absent only from the ride rendered from it",
            storedBefore == body && storedAfter == body &&
                storedAfter.contains(oldest) && !storeRide.contains(oldest) &&
                storeRide.contains(newest),
            "storedAfterLen=${storedAfter.length}"
        )
        check(
            "vc106 Rider4 (c): a MEMORY.md body at or under the cap renders byte-identical, with no marker (short body, exactly-cap body, and empty alike)",
            NovaContext.mdRide("MEMORY.md", "- one fact only") == "- one fact only" &&
                NovaContext.mdRide("MEMORY.md", "z".repeat(1500)) == "z".repeat(1500) &&
                NovaContext.mdRide("MEMORY.md", "") == "" &&
                !NovaContext.mdRide("MEMORY.md", "z".repeat(1500)).contains(marker)
        )
        val soulBody = "S".repeat(1600) + "SOUL-TAIL-UNIQUE"
        check(
            "vc106 Rider4 (d): SOUL.md (a non-MEMORY doc) still renders the .take(1500) form in this build — oldest-kept, no marker, its tail absent (the scope ruling, pinned so vc108's widening is deliberate)",
            NovaContext.mdRide("SOUL.md", soulBody) == soulBody.take(1500) &&
                !NovaContext.mdRide("SOUL.md", soulBody).contains(marker) &&
                !NovaContext.mdRide("SOUL.md", soulBody).contains("SOUL-TAIL-UNIQUE") &&
                NovaContext.mdRide("USER.md", soulBody) == soulBody.take(1500) &&
                NovaContext.mdRide("IDENTITY.md", soulBody) == soulBody.take(1500)
        )
        check(
            "vc106 Rider4 source: NovaContext's ride site renders through mdRide for every riding doc, and the old site form (the body's .take(1500) at the site) is gone",
            contextSrc.contains("mdRide(d.optString(\"name\"), d.optString(\"body\"))") &&
                !contextSrc.contains("d.optString(\"body\").take(1500)") &&
                contextSrc.contains("vc106 Rider 4")
        )
    }

    // ---------- F8: the picture door's no-key wall (vc109) ----------

    private fun f8ImageNoRoute() {
        // vc109 gate-expectation addition, pre-freeze
        // (2026-11-20, the chartered image door, design
        // §4.1): the pivot table gains exactly one row —
        // IMAGE_NO_ROUTE, the picture ask that met no router
        // key. Its pins land here, in the pivot fixture of
        // record, at the same strength as F1–F7.
        //
        // vc118-A RE-PIN, pre-freeze (owner order 2026-11-20
        // — baked keys, Track A §6.3): the /key door is
        // removed entire and the router key is built in, so
        // the row's /key alternative dies with the door and
        // the no-key line + canned report are re-ruled to
        // the built-in-key truth (the router is unavailable
        // because its built-in key is not accepted / not in
        // the build — never a key for the user to save). The
        // row keeps exactly ONE alternative: /model, which
        // now routes to Settings › Provider & model. The
        // kind string, the pivot-class membership, the 1:1
        // row mapping and the negative pins below stand
        // unchanged — the re-pin is at equal strength.
        val noKeyLine =
            "Nova router — the router needs its OpenRouter key first; mine is built in, and it isn't available in this build, so nothing was dispatched. There is no key for you to add — the fix is a new build carrying a working key."
        val altModel =
            "you open /model and pick the Nova router — it now routes to Settings › Providers API, and the picture roads run through the router, so it has to be the picked brain"
        check(
            "vc109 F8 (vc118-A re-pin): the image tool's no-key result is the router's own line, byte-exact (NovaImage.NO_KEY_RESULT is the contract the kindFor leg matches on)",
            NovaImage.NO_KEY_RESULT == noKeyLine
        )
        check(
            "vc109 F8: kindFor classifies the no-key result as IMAGE_NO_ROUTE (the kind string pinned as data)",
            NovaTurnWall.kindFor(noKeyLine) == NovaTurnWall.IMAGE_NO_ROUTE &&
                NovaTurnWall.IMAGE_NO_ROUTE == "image-no-route"
        )
        check(
            "vc109 F8 (vc118-A re-pin): IMAGE_NO_ROUTE is pivot-class and maps 1:1 to its reality-table row, with a directive carrying the one table alternative verbatim + the duty — and no /key anywhere in it (the door is removed)",
            NovaTurnWall.isPivotClass(NovaTurnWall.IMAGE_NO_ROUTE) &&
                NovaTurnWall.pivotWallFor(NovaTurnWall.IMAGE_NO_ROUTE, noKeyLine) == NovaPivot.Wall.IMAGE_NO_ROUTE &&
                (NovaTurnWall.pivotDirective(NovaTurnWall.IMAGE_NO_ROUTE, noKeyLine) ?: "").let { d ->
                    d.contains("wall kind: ${NovaTurnWall.IMAGE_NO_ROUTE}") &&
                        d.contains(altModel) && !d.contains("/key") &&
                        d.contains("offer only the attached alternatives, as a question")
                }
        )
        check(
            "vc109 F8 (vc118-A re-pin): the IMAGE_NO_ROUTE row offers exactly ONE backed road — pick the router with /model (which routes to Settings › Providers API) — at both goal flags (final-form re-pin (2026-11-22): surface renamed Providers API, owner 05:24 EST), and nearestTrueThingFor stays null (the row HAS an alternative)",
            NovaPivot.alternativesFor(NovaPivot.Wall.IMAGE_NO_ROUTE, goalOriented = true) == listOf(altModel) &&
                NovaPivot.alternativesFor(NovaPivot.Wall.IMAGE_NO_ROUTE, goalOriented = false) == listOf(altModel) &&
                NovaPivot.nearestTrueThingFor(NovaPivot.Wall.IMAGE_NO_ROUTE) == null
        )
        check(
            "vc109 F8 (vc118-A re-pin): the second-hit canned report for IMAGE_NO_ROUTE is its own line — the built-in key not accepted, a new build named as the fix, no key for the user to add",
            NovaTurnWall.reportFor(NovaTurnWall.IMAGE_NO_ROUTE)
                .contains("The router still can't run — its built-in key isn't being accepted right now, so I still can't make that picture. A new build carrying a working key is the fix; there's no key for you to add.")
        )
        check(
            "vc109 F8 negative: a picture SUCCESS and an all-roads provider FAILURE classify as NO wall kind (design §4.2 — provider failure is exact telling, never a pivot) (sixpick re-pin (2026-11-21): the sample texts are the Image pick walk's current forms)",
            NovaTurnWall.kindFor("Made that picture with Recraft V4.1 Flash and saved it to your pictures (Pictures/Nova).") == null &&
                NovaTurnWall.kindFor("I couldn't make that picture. Recraft V4.1 Flash didn't answer: HTTP 429. Muse Image didn't answer: HTTP 500.") == null
        )
    }

    // ---------- the reality table, pinned as data ----------

    private fun tablePins() {
        check(
            // vc109 gate-expectation correction, pre-freeze
            // (2026-11-20): the table grows by exactly one
            // row — IMAGE_NO_ROUTE (F8) — 16 -> 17 rows.
            // vc117 gate-expectation correction, pre-freeze
            // (2026-11-20): the table grows by exactly two
            // chartered rows — REPO_UNREACHABLE and
            // REPO_NETWORK (the clone door's failure walls) —
            // 17 -> 19 rows.
            "vc109+vc117 table: the Wall enum carries exactly 19 rows, the vc109 and vc117 rows among them (the census stands at the new membership)",
            NovaPivot.Wall.values().size == 19 &&
                NovaPivot.Wall.values().map { it.name }.containsAll(
                    listOf("IMAGE_NO_ROUTE", "REPO_UNREACHABLE", "REPO_NETWORK")
                )
        )
        check(
            "vc107 table: the three Linux rows stand where the Termux rows stood — the Wall enum carries exactly the three Linux kinds and NO Termux kind (names pinned as data)",
            NovaPivot.Wall.values().map { it.name }.let { names ->
                names.containsAll(listOf("LINUX_NOT_SET_UP", "LINUX_SETUP_FAILED", "LINUX_ENGINE_KILLED")) &&
                    names.none { it.contains("TERMUX") }
            } &&
                NovaTurnWall.LINUX_NOT_SET_UP == "linux-not-set-up" &&
                NovaTurnWall.LINUX_SETUP_FAILED == "linux-setup-failed" &&
                NovaTurnWall.LINUX_ENGINE_KILLED == "linux-engine-killed"
        )
        check(
            "vc107 table: each Linux row returns its road at BOTH goal flags (no row varies by goalOriented after the Termux deletion)",
            NovaPivot.alternativesFor(NovaPivot.Wall.LINUX_NOT_SET_UP, goalOriented = false) ==
                NovaPivot.alternativesFor(NovaPivot.Wall.LINUX_NOT_SET_UP, goalOriented = true) &&
                NovaPivot.alternativesFor(NovaPivot.Wall.LINUX_SETUP_FAILED, goalOriented = false) ==
                NovaPivot.alternativesFor(NovaPivot.Wall.LINUX_SETUP_FAILED, goalOriented = true) &&
                NovaPivot.alternativesFor(NovaPivot.Wall.LINUX_ENGINE_KILLED, goalOriented = false) ==
                NovaPivot.alternativesFor(NovaPivot.Wall.LINUX_ENGINE_KILLED, goalOriented = true)
        )
        check(
            "vc106 table: compose puts the wall line verbatim first for every shape (offers, and the no-alternative form alike)",
            NovaPivot.compose("THE WALL LINE.", null, listOf("I do the thing")).startsWith("THE WALL LINE. ") &&
                NovaPivot.compose("THE WALL LINE.", null, emptyList())
                    .startsWith("THE WALL LINE. There's no other road in my documents for this one today.")
        )
    }
}
