package com.nova.agent

import java.io.File
import org.json.JSONObject

/**
 * Vc92BehaviourFixture — host proof for vc92 / v15.5.5
 * Lane B (owner device report 2026-11-19; PROVENANCE
 * CORRECTION, owner 2026-11-19 00:03 EST: the screenshots
 * were taken on v15.5.2 (vc89), NOT the vc91 base — each fix
 * below was first verified against this base; both defects
 * were still LIVE in it).
 *
 * FIX 4 — one thinking tab per turn + walls stop her:
 *  - behaviour (the real NovaSteps model): a simulated
 *    three-round tool turn (beginThinking → thought → emit,
 *    three times, the NovaChat loop's own shape) holds
 *    EXACTLY ONE thinking episode — same id every round, the
 *    later rounds' thoughts appended into it — in the live
 *    list and in the settled snapshot alike, beside all
 *    three tool steps.
 *  - the wall seam (NovaTurnWall, pure): the shipped wall
 *    wordings classify to their kinds (gate "Not approved",
 *    the engine ladder's Linux lines — vc107 successor of
 *    the bridge/Termux wordings — accessibility off, permission denied / not
 *    granted, an outright block); ordinary results — even
 *    ones merely mentioning a permission — classify null;
 *    the per-turn Registry reports a wall exactly once.
 *  - the loop wiring (source): NovaChat's tool loop reads
 *    the classifier on every tool result, notes the wall in
 *    the registry, appends the one plain-words report and
 *    returns — before the result is fed back and before any
 *    further call of the round can run; the registry clears
 *    at turn start.
 *
 * FIX 5 — builder readiness (vc107 INVERTED form,
 * pre-freeze, design §6): vc92's Fix 5 pinned the Termux
 * permission machinery (requestTermuxPermission's caller
 * census, the RUN_COMMAND manifest census, the bridge's
 * live permission read, the RUN_COMMAND preflight). That
 * machinery is DELETED ENTIRE in vc107 — the builder is
 * her inside Linux (NovaLinux) and there is no permission
 * to ask for. The section below inverts the census: ZERO
 * permission-ask sites survive, the manifest declares NO
 * RUN_COMMAND / com.termux / result service, the doors
 * read the engine ladder (NovaLinux.currentState) BEFORE
 * any submit and submit only past the READY check,
 * "Not approved" remains the approvals GATE's settle
 * ahead of the state read, and the probe-freshness legs
 * (probeDue / probeIfDue / lastProbeReceivedAtMs) carry
 * over to NovaLinuxCore / NovaLinux — a stale NO_ANSWER /
 * SETUP_FAILED verdict cannot stand forever.
 *
 * FIX 10 — exact failure telling (owner order 2026-11-19
 * 00:18 EST):
 *  - the pure composers (NovaFailureTell): a forced tool
 *    failure's exact error text rides the round-cap reply;
 *    the cap line names HER looping ("I looped on that one")
 *    and the last failure; the deadline line names the last
 *    step + its words; the brain-failure line carries the
 *    system's exact error; the exception line names class +
 *    message, never a bare "null"; carried reasons are
 *    clipped with the cut shown.
 *  - the wall report (NovaTurnWall.reportFor with detail):
 *    a wall hit names the wall itself AND what the system
 *    said, verbatim; a wall she worked into names the
 *    behaviour as hers, a first-hit wall does not.
 *  - the wiring (source): NovaChat's cap / deadline /
 *    catch-all exits speak through the composers with the
 *    tracked last tool + result; the wall leg passes the
 *    result's own words; fallbackPath carries cloudErr into
 *    all its reply legs (it was an unused parameter); the
 *    old generic cover lines are gone from NovaChat.
 *
 * LANE B2 — audit follow-on (full audit of the frozen vc91
 * tree, LANE3-ERRORS E-1 / E-F kin / E-6 / E-8):
 *  - E-1: NovaBrains.optText — a JSON-null (or literal
 *    "null") reasoning/text value yields ABSENT, never the
 *    string "null", on both the thought and answer paths;
 *    every audited leg (sync / streaming / Anthropic /
 *    Google, incl. the Google answer append) reads through
 *    the seam (source pins).
 *  - E-1 kin: NovaSteps.cleanStepText guards tell / detail /
 *    target at construction, on assignment, and at render
 *    (NovaStepsView.stepTell + the row reads) — "null" can
 *    neither persist nor render in the three fields.
 *  - E-1 kin: NovaContext.userNameSentence — the prompt's
 *    name sentence is ABSENT when the name is missing /
 *    JSON-null / literal "null"; a real name rides verbatim.
 *  - E-F3 kin: the dispatch settle and the google_workspace
 *    settle carry the concrete reason they already held.
 *    (Merge ruling 2026-11-19: Lane A's Fix 1 deleted the
 *    dispatch step entire, so the dispatch-settle pin is
 *    now an ABSENCE pin — see the pin itself for the ruling
 *    text; the google_workspace pin stands.)
 *  - E-F5: both voice-note bridge lines carry the concrete
 *    bridge state (source pins).
 *  - E-6: classifyJob on a bare exit-0 bundle (no DONE line,
 *    no APK name) is BUILD_EMPTY — not BUILD_OK; a DONE-line
 *    exit 0 still classifies BUILD_OK; the narration
 *    consumers speak the new state truthfully (source pins).
 *  - E-8: the bridge header no longer claims a NovaStore
 *    mirror that does not exist (source pin).
 *
 * LANE K — error-telling remainder (audit LANE3 E-5 /
 * E-F4 / E-F5 remainder; owner Fix 10, 2026-11-19 00:18
 * EST — every failure told exactly):
 *  - E-5: NovaCronDoor.clockReadFailureText — a failed
 *    blueprints/reminders store read is journalled
 *    (kind/stage naming the read + the error) and the
 *    "what's on the clock" answer states it could not be
 *    fully read and why (source pins); NovaChat's
 *    micro-compact failure is journalled once per failure
 *    state (microCompactFailureJournal dedupe, D9) — the
 *    seam's table + the autoCompact wiring (source pins).
 *  - E-F4: NovaAutoRun.noResultLine — all 22 bridge-null
 *    settles name the action + its identifying detail +
 *    the live accessibility state for hands tools, and the
 *    generic "BLOCKED: no result" is gone from the source
 *    (census pin); the NovaChatDoors kin lines (email
 *    bridge, app-context reach, Linux send refusal via
 *    NovaLinux.lastSendRefusal) carry the concrete
 *    state/exception they hold (source pins).
 *  - E-F5 remainder: NovaChatDoors.emptyNotificationsLine
 *    — an empty shade and a permission wall are told
 *    apart exactly, from the payload's own BLOCKED reason
 *    or the live access read (seam table + source pins).
 *  - Merge ruling (2026-11-19): the B2 dispatch-settle
 *    pin is an ABSENCE pin — see auditB2Section.
 *
 * Usage: Vc92BehaviourFixture <tempdir> <treeRoot>
 */
object Vc92BehaviourFixture {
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

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(if (args.size >= 2) args[1] else args[0])
        val srcDir = File(root, "project/src/com/nova/agent")
        check("T0 src tree exists", srcDir.isDirectory, srcDir.path)
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }

        thinkingSection()
        wallSection()
        builderSection(root, src("NovaChat.kt"), src("NovaChatDoors.kt"), src("NovaLinux.kt"))
        fix10Section(src("NovaChat.kt"))
        auditB2Section(
            src("NovaBrains.kt"), src("NovaSteps.kt"), src("NovaStepsView.kt"),
            src("NovaContext.kt"), src("NovaChat.kt"), src("NovaChatDoors.kt"),
            src("NovaLinux.kt")
        )
        laneKSection(
            src("NovaCronDoor.kt"), src("NovaChat.kt"), src("NovaAutoRun.kt"),
            src("NovaChatDoors.kt"), src("NovaLinux.kt")
        )

        println("VC92-BEHAVIOUR: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
        println("VC92-BEHAVIOUR: ALL PASS")
    }

    // ---------- Fix 4a: one thinking episode per turn ----------

    private fun thinkingSection() {
        NovaSteps.beginTurn()
        val ids = mutableSetOf<String>()
        var phaseOk = true
        for (round in 1..3) {
            val ep = NovaSteps.beginThinking()
            ids.add(ep.id)
            if (!NovaSteps.isThinkingPhase()) phaseOk = false
            NovaSteps.thought("round $round thinking")
            NovaSteps.emit("tool", "terminal", "Tool $round", "cmd $round")
            if (NovaSteps.isThinkingPhase()) phaseOk = false
        }
        check(
            "vc92 one-tab: the thinking phase opens and folds around each round's tool on the ONE episode",
            phaseOk
        )
        check(
            "vc92 one-tab: every round's beginThinking returns the SAME episode (one id for the whole turn)",
            ids.size == 1, ids.toString()
        )
        val live = NovaSteps.liveEpisodes()
        var liveThinking = 0
        for (i in 0 until live.length()) {
            if (live.optJSONObject(i)?.optString("kind") == "thinking") liveThinking++
        }
        check(
            "vc92 one-tab: the live list holds exactly ONE thinking episode after three rounds",
            liveThinking == 1, "liveThinking=$liveThinking kinds=${live.length()}"
        )
        NovaSteps.finishTurn()
        val record = NovaSteps.snapshotEpisodes()
        var recThinking: JSONObject? = null
        var recThinkingCount = 0
        for (i in 0 until record.length()) {
            val e = record.optJSONObject(i) ?: continue
            if (e.optString("kind") == "thinking") {
                recThinkingCount++
                recThinking = e
            }
        }
        check(
            "vc92 one-tab: the settled record holds exactly ONE thinking episode beside the three tool steps",
            recThinkingCount == 1 && NovaSteps.snapshotJson().length() == 3,
            "thinking=$recThinkingCount steps=${NovaSteps.snapshotJson().length()}"
        )
        val text = recThinking?.optString("text") ?: ""
        check(
            "vc92 one-tab: the one episode carries EVERY round's thinking, appended in order",
            text.contains("round 1 thinking") && text.contains("round 2 thinking") &&
                text.contains("round 3 thinking") &&
                text.indexOf("round 1 thinking") < text.indexOf("round 2 thinking") &&
                text.indexOf("round 2 thinking") < text.indexOf("round 3 thinking"),
            text
        )
        check(
            "vc92 one-tab: the settled episode is folded (open=false in the record)",
            recThinking != null && !recThinking.optBoolean("open", true)
        )
        NovaSteps.beginTurn()
    }

    // ---------- Fix 4b: the wall seam + loop wiring ----------

    private fun wallSection() {
        val w = NovaTurnWall
        check(
            "vc92 wall: the shell gate's result is the APPROVAL wall (\"Not approved\" / set to Never)",
            w.kindFor("Not run: the shell command was not approved — Phone automation is set to Never on this phone. Nothing was run in her Linux.") == NovaTurnWall.APPROVAL_REFUSED
        )
        check(
            "vc107 wall: the engine ladder's not-set-up line is the LINUX NOT SET UP wall (vc92's Termux-permission wall successor — the shell tool's not-ready result carries the ladder line)",
            w.kindFor("Not run: her Linux isn't set up yet. That is the one thing missing.") == NovaTurnWall.LINUX_NOT_SET_UP
        )
        check(
            "vc107 wall: the setup-failed line is the LINUX SETUP FAILED wall, and an engine-killed result is the LINUX ENGINE KILLED wall",
            w.kindFor("Not run: her Linux didn't pass its self-test. That is the one thing missing.") == NovaTurnWall.LINUX_SETUP_FAILED &&
                w.kindFor("Shell command was killed before it finished — no exit code came back. The build was stopped by the phone.") == NovaTurnWall.LINUX_ENGINE_KILLED
        )
        check(
            "vc92 wall: accessibility off is a wall",
            w.kindFor("Messenger: accessibility is off — Nova's hands can't tap or type until you turn on accessibility.") == NovaTurnWall.ACCESSIBILITY_OFF
        )
        check(
            "vc92 wall: permission denied / not granted are walls",
            w.kindFor("Permission denied: that file could not be read.") == NovaTurnWall.PERMISSION_DENIED &&
                w.kindFor("The calendar permission has not been granted on this phone.") == NovaTurnWall.PERMISSION_NOT_GRANTED
        )
        check(
            "vc92 wall: an outright block is a wall",
            w.kindFor("That action was blocked by the phone's safety policy.") == NovaTurnWall.BLOCKED
        )
        check(
            "vc92 wall: ordinary results are NOT walls — a success, a retryable failure, a bare permission mention",
            w.kindFor("Shell command finished — exit 0.") == null &&
                w.kindFor("Shell command failed — exit 3. Execution failed for task ':app:mergeDebugResources'.") == null &&
                w.kindFor("Saved: permission-slip.pdf (the form you asked for).") == null &&
                w.kindFor("") == null
        )
        // The registry: a wall is reported exactly once per turn.
        val reg = NovaTurnWall.Registry()
        check(
            "vc92 wall: the registry's first note of a wall reports (true), its repeat stays silent (false)",
            reg.note(NovaTurnWall.LINUX_NOT_SET_UP) && !reg.note(NovaTurnWall.LINUX_NOT_SET_UP) &&
                reg.has(NovaTurnWall.LINUX_NOT_SET_UP) && reg.count() == 1
        )
        check(
            "vc92 wall: a different wall still reports; a cleared registry reports again (a new turn is never silenced)",
            reg.note(NovaTurnWall.ACCESSIBILITY_OFF) && reg.count() == 2 &&
                run { reg.clear(); reg.note(NovaTurnWall.LINUX_NOT_SET_UP) && reg.count() == 1 }
        )
        check(
            "vc92 wall: every wall kind has a plain-words report that says she stopped",
            listOf(
                NovaTurnWall.ACCESSIBILITY_OFF, NovaTurnWall.LINUX_NOT_SET_UP,
                NovaTurnWall.LINUX_SETUP_FAILED, NovaTurnWall.LINUX_ENGINE_KILLED,
                NovaTurnWall.PERMISSION_DENIED, NovaTurnWall.PERMISSION_NOT_GRANTED,
                NovaTurnWall.APPROVAL_REFUSED, NovaTurnWall.BLOCKED
            ).all { k -> w.reportFor(k).contains("I stopped on that one") }
        )
        check(
            // vc107 SUCCESSOR, pre-freeze (design §5/§6): the
            // vc106 F2 pins asserted the report carries the
            // PermDoor line at UNDEFINED/PERMANENT. The door
            // is deleted; the seam's successor is
            // carriedLinuxLine — the report's wall part IS
            // the ladder's carried line at NOT_SET_UP /
            // SETUP_FAILED, and no pop-up promise stands in
            // any Linux report (the full F2 case also rides
            // Vc106PivotFixture in its vc107 form).
            "vc107 F2: the Linux reports carry the ladder line as their wall part, and promise no pop-up",
            w.reportFor(
                NovaTurnWall.LINUX_NOT_SET_UP,
                "Not run: her Linux isn't set up yet. That is the one thing missing."
            ).contains("I stopped on that one: Her Linux isn't set up yet — so nothing can run in the builder.") &&
                w.reportFor(
                    NovaTurnWall.LINUX_SETUP_FAILED,
                    "Not run: her Linux didn't pass its self-test. That is the one thing missing."
                ).contains("I stopped on that one: Her Linux didn't pass its self-test — so the builder can't run yet.") &&
                !w.reportFor(NovaTurnWall.LINUX_NOT_SET_UP).contains("pop-up") &&
                !w.reportFor(NovaTurnWall.LINUX_SETUP_FAILED).contains("pop-up")
        )
    }

    // ---------- Fix 5 + the loop wiring (source census) ----------

    private fun builderSection(root: File, chat: String, doors: String, bridge: String) {
        // ----- the wall loop wiring in NovaChat -----
        // vc111 re-pin 2026-11-20: the loop anchor follows the ctx-threaded executeTool (shipped NovaChat.kt:4263) — this also restores the classifier / wall-order pins below, which read this region.
        val loopStart = chat.indexOf("val resultText = executeToolStepped(ctx, c)")
        val loopEnd = if (loopStart >= 0) chat.indexOf("NovaFailureTell.capLine", loopStart) else -1
        val loop = if (loopStart >= 0 && loopEnd > loopStart) chat.substring(loopStart, loopEnd) else ""
        check("vc92 wiring: the tool loop region is found", loop.isNotEmpty())
        check(
            "vc92 wiring: every tool result passes the wall classifier inside the loop",
            loop.contains("NovaTurnWall.kindFor(resultText)")
        )
        // vc111 re-pin 2026-11-20: the wall registry moved onto the turn context (ctx.walls.note, shipped NovaChat.kt:4344); kindFor / reportFor order intact (:4337 / :4348).
        check(
            "vc92 wiring: a wall is noted in the per-turn registry, reported once through reportFor, and the turn returns — all before the result is fed back (msgs.put follows the wall leg)",
            loop.contains("ctx.walls.note(wallKind)") &&
                loop.contains("NovaTurnWall.reportFor(") &&
                loop.indexOf("NovaTurnWall.kindFor(resultText)") in 0 until loop.indexOf("msgs.put(") &&
                loop.indexOf("NovaTurnWall.reportFor(") < loop.indexOf("msgs.put(")
        )
        // vc111 re-pin 2026-11-20: the registry clear is the context's (ctx.walls.clear(), shipped NovaChat.kt:3613).
        check(
            "vc92 wiring: the registry is cleared at turn start (ctx.walls.clear() in runTurn)",
            chat.contains("ctx.walls.clear()")
        )

        // ----- (a) the caller census — vc107 INVERTED -----
        // vc92/vc102 pinned the permission ask's call sites
        // (direct requests, then the diagnosis door's). vc107
        // deletes the ask entire: the census inverts — ZERO
        // ask sites of either form survive in the doors, and
        // the doors' builder legs read the engine ladder.
        check(
            "vc107 builder inverted: NO permission-ask site survives in NovaChatDoors — no diagnosis door, no direct request, no Termux permission string",
            !doors.contains("NovaPermDoor") && !doors.contains("requestOrDiagnose") &&
                !doors.contains("requestTermuxPermission") && !doors.contains("com.termux.permission")
        )
        check(
            "vc107 builder: the doors read the engine ladder at every builder seat (status / build / shell / term doors read NovaLinux.currentState)",
            doors.split("NovaLinux.currentState").size - 1 >= 4,
            "reads=${doors.split("NovaLinux.currentState").size - 1}"
        )

        // ----- (b) the manifest census — vc107 INVERTED -----
        val manifestFile = File(root, "project/AndroidManifest.xml")
        val manifest = if (manifestFile.isFile) manifestFile.readText() else ""
        check(
            "vc107 builder inverted: the manifest declares NO RUN_COMMAND uses-permission",
            manifest.isNotEmpty() && !manifest.contains("RUN_COMMAND")
        )
        check(
            "vc107 builder inverted: the manifest declares NO com.termux <queries> package and NO result service",
            !manifest.contains("com.termux") && !manifest.contains("NovaTermuxResultService")
        )

        // ----- (c) live state, and the wall ahead of execution -----
        check(
            "vc107 builder: the ladder's probe verdict is honest — an extracted, unfailed engine with a good probe reads READY; the setup-failed flag reads SETUP_FAILED; nothing extracted reads NOT_SET_UP",
            NovaLinuxCore.probeState(true, false, false, NovaLinuxCore.LinuxResult(true, "nova-probe\nPython 3.14.10\n", "", 0, ""), false) ==
                NovaLinuxCore.BuilderState.READY &&
                NovaLinuxCore.probeState(true, false, true, NovaLinuxCore.LinuxResult(true, "nova-probe\n", "", 0, ""), false) ==
                NovaLinuxCore.BuilderState.SETUP_FAILED &&
                NovaLinuxCore.probeState(false, false, false, null, false) == NovaLinuxCore.BuilderState.NOT_SET_UP &&
                NovaLinuxCore.userText(NovaLinuxCore.BuilderState.NOT_SET_UP) == "Her Linux isn't set up yet"
        )
        // runShellTool: state read + READY gate ahead of the submit.
        val shellStart = doors.indexOf("fun runShellTool")
        val shellEnd = if (shellStart >= 0) doors.indexOf("private fun gateAsk", shellStart) else -1
        val shell = if (shellStart >= 0 && shellEnd > shellStart) doors.substring(shellStart, shellEnd) else ""
        check("vc92 builder: the runShellTool region is found", shell.isNotEmpty())
        check(
            "vc107 builder: the shell tool reads the LIVE engine state and submits only past the READY gate (currentState → READY check → submitTermCommand, in that order)",
            shell.indexOf("NovaLinux.currentState(ctx)") in 0 until shell.indexOf("state != NovaLinuxCore.BuilderState.READY") &&
                shell.indexOf("state != NovaLinuxCore.BuilderState.READY") in 0 until shell.indexOf("NovaLinux.submitTermCommand")
        )
        // phoneBuild: same shape.
        val buildStart = doors.indexOf("private fun phoneBuild")
        val buildEnd = if (buildStart >= 0) doors.indexOf("private fun narratePhoneBuild", buildStart) else -1
        val build = if (buildStart >= 0 && buildEnd > buildStart) doors.substring(buildStart, buildEnd) else ""
        check("vc92 builder: the phoneBuild region is found", build.isNotEmpty())
        check(
            "vc107 builder: the build door submits only past the READY gate (READY check → submitBuild, in that order)",
            build.indexOf("state != NovaLinuxCore.BuilderState.READY") in 0 until build.indexOf("NovaLinux.submitBuild")
        )

        // ----- (d) "Not approved" is the gate, not a permission -----
        check(
            "vc92 builder: \"Not approved\" is the approvals gate's settle — gateAsk(\"automation\") and its \"Not approved\" settle both run BEFORE the engine state is read in runShellTool",
            shell.indexOf("gateAsk(") in 0 until shell.indexOf("\"Not approved\"") &&
                shell.indexOf("\"Not approved\"") in 0 until shell.indexOf("NovaLinux.currentState(ctx)")
        )

        // ----- (e) preconditions checked and named -----
        check(
            "vc107 builder: the engine verifies the payload's checksum before unpacking (a mismatched payload is a refused extraction, never a silent pass)",
            bridge.contains("if (sha != NovaLinuxCore.PAYLOAD_SHA256)")
        )
        val now = 1_763_000_000_000L
        check(
            "vc92 builder: probeDue — never probed is due; a fresh sent/answered probe is not; an old one is (NovaLinuxCore form)",
            NovaLinuxCore.probeDue(0L, 0L, now) &&
                !NovaLinuxCore.probeDue(now, 0L, now) &&
                !NovaLinuxCore.probeDue(0L, now, now) &&
                !NovaLinuxCore.probeDue(now - 10_000L, 0L, now) &&
                NovaLinuxCore.probeDue(now - 16_000L, now - 16_000L, now)
        )
        check(
            "vc107 builder: the due-probe refresh exists in the glue and the doors call it (a stale NO_ANSWER / SETUP_FAILED verdict cannot stand forever)",
            bridge.contains("fun probeIfDue") &&
                doors.split("NovaLinux.probeIfDue(ctx)").size - 1 >= 3,
            "calls=${doors.split("NovaLinux.probeIfDue(ctx)").size - 1}"
        )
        check(
            "vc92 builder: probe results stamp the freshness clock (lastProbeReceivedAtMs) the due check reads",
            bridge.contains("lastProbeReceivedAtMs = System.currentTimeMillis()")
        )
    }

    // ---------- Fix 10: exact failure telling ----------

    private fun fix10Section(chat: String) {
        val f = NovaFailureTell
        val forced = "Shell command failed — exit 3. Execution failed for task ':app:mergeDebugResources'."

        // RE-PIN (build 67, 2026-11-24; parent sign-off listed
        // in the lane FINAL-REPORT): the owner's order of
        // 2026-11-23 23:43 EST — pasting the wall report from
        // his phone, "it has to stop showing code and doing
        // this" — supersedes Fix 10's answer-surface carry.
        // The failure lines now name the failure by its class
        // in her words and carry NONE of the raw payload; the
        // payload stays in the journal and the tool record.
        // The four checks below pin the new law at the same
        // strength the old ones pinned the carry.
        val cap = f.capLine(8, "shell", forced)
        check(
            "vc92 fix10 (build 67 form): a forced tool failure renders NO raw error text in her reply (the cap line names the failure by class; the payload stays in the record)",
            !cap.contains(forced) && !cap.contains("Shell command failed"), cap
        )
        check(
            "vc92 fix10: the loop-cap stop names HER looping as hers — \"I looped on that one\" — and the round count",
            cap.contains("I looped on that one") && cap.contains("8 times") && cap.contains("that's on me"), cap
        )
        val timeout = f.timeoutLine("shell", forced)
        check(
            "vc92 fix10 (build 67 form): the deadline stop names the stop and carries NO raw returned words",
            timeout.contains("ran past the time") && !timeout.contains(forced) && !timeout.contains("The last step was shell"), timeout
        )
        check(
            "vc92 fix10 (build 67 form): the brain failure line names the failure by class and carries NO raw provider error; a blank reason still reads \"no reason was returned\"",
            !f.brainFailureLine("HTTP 401: invalid API key (provider openai)").contains("HTTP 401") &&
                f.brainFailureLine("HTTP 401: invalid API key (provider openai)").contains("My full brain failed on that one") &&
                f.brainFailureLine("").contains("no reason was returned")
        )
        check(
            "vc92 fix10: the exception line names class + message exactly, and never a bare \"null\" for a messageless throw",
            f.exceptionLine(IllegalStateException("boom state")).contains("IllegalStateException: boom state") &&
                f.exceptionLine(RuntimeException()).contains("RuntimeException") &&
                !f.exceptionLine(RuntimeException()).contains("null")
        )
        check(
            "vc92 fix10: a carried reason is clipped to one line with the cut SHOWN (ellipsis), words otherwise verbatim",
            f.clip("x".repeat(500)).length == 401 && f.clip("x".repeat(500)).endsWith("…") &&
                f.clip("line one\nline   two") == "line one line two" &&
                f.clip("short") == "short"
        )

        // A wall hit names the wall itself AND what the system
        // said (the result's own words ride the report).
        val wallResult = "Not run: her Linux isn't set up yet. That is the one thing missing."
        val wallReport = NovaTurnWall.reportFor(NovaTurnWall.LINUX_NOT_SET_UP, wallResult)
        check(
            "vc92 fix10 (vc107 form): a wall hit names the wall itself (her Linux not set up, the setup hers to run) in her reply",
            wallReport.contains("Her Linux isn't set up yet") && wallReport.contains("the whole setup lives inside this app"), wallReport
        )
        // RE-PIN (build 67, 2026-11-24; same sign-off as
        // above): the wall report no longer carries the
        // quoted system text at all — the sentence the owner
        // pasted from his phone is retired. The wall itself
        // is still named (the check above), in her own words.
        check(
            "vc92 fix10 (build 67 form): a wall hit carries NO quoted system text — the \"What the system said\" form is retired from the answer surface",
            !wallReport.contains("What the system said") && !wallReport.contains("“$wallResult”"), wallReport
        )
        check(
            "vc92 fix10: a wall she worked into names the behaviour as hers (\"I kept going into a wall… that's on me\")",
            NovaTurnWall.reportFor(NovaTurnWall.LINUX_NOT_SET_UP, wallResult, workedInto = true)
                .startsWith("I kept going into a wall on that one — that's on me"),
            NovaTurnWall.reportFor(NovaTurnWall.LINUX_NOT_SET_UP, wallResult, workedInto = true)
        )
        check(
            "vc92 fix10: a first-hit wall report carries NO self-blame prefix (she stopped at the first wall — the naming matches what happened)",
            !wallReport.startsWith("I kept going into a wall")
        )

        // The wiring: every failure exit in NovaChat speaks
        // through the seam, and the old cover lines are gone.
        // vc111 re-pin 2026-11-20: the fix10 exits append through the ctx-first append (shipped NovaChat.kt:4391 timeoutLine / :4405 capLine / :4417 exceptionLine).
        check(
            "vc92 fix10 wiring: the round-cap and deadline exits speak through capLine / timeoutLine with the tracked last tool + result",
            chat.contains("appendNovaWithSteps(ctx, NovaFailureTell.capLine(rounds, lastToolName, lastToolResult))") &&
                chat.contains("appendNovaWithSteps(ctx, NovaFailureTell.timeoutLine(lastToolName, lastToolResult))") &&
                chat.contains("lastToolResult = resultText")
        )
        check(
            "vc92 fix10 wiring: the catch-all speaks through exceptionLine(e)",
            chat.contains("appendNovaWithSteps(ctx, NovaFailureTell.exceptionLine(e))")
        )
        check(
            "vc92 fix10 wiring: the wall leg passes the result's own words into the report (reportFor(wallKind, resultText, workedInto = …))",
            chat.contains("NovaTurnWall.reportFor(") && chat.contains("wallKind, resultText,") &&
                chat.contains("workedInto = rounds > 1 || callIndex > 0")
        )
        val fbStart = chat.indexOf("private fun fallbackPath")
        // vc212 (RP-212-7): the slice's end marker was ramAskSuffix —
        // deleted with the local brain. The slice now ends at the
        // next declaration after fallbackPath.
        val fbEnd = if (fbStart >= 0) chat.indexOf("\n    private fun ", fbStart + 10) else -1
        val fb = if (fbStart >= 0 && fbEnd > fbStart) chat.substring(fbStart, fbEnd) else ""
        // vc110 GATE CORRECTION, pre-freeze (design §3, the talk
        // road's free ceiling): fallbackPath now computes ONE
        // lead — the failure line verbatim, or "" on a capped
        // talk turn whose ceiling telling is damped for the day
        // — and every reply leg prepends it. The vc92
        // literal-count pin is therefore re-pointed at the
        // mechanism at the same strength: the lead's definition
        // (cloudErr -> brainFailureLine(cloudErr), verbatim when
        // undamped) plus at least three legs carrying "lead +".
        check(
            "vc92 fix10 wiring: fallbackPath carries cloudErr into its reply — the failure line leads the one honest settle through the computed lead (vc110 re-pin: undamped, the lead IS brainFailureLine(cloudErr) verbatim; vc212 re-pin RP-212-7: the local-answer and queued legs are gone with the local brain — one settle stands, carrying the lead)",
            fb.isNotEmpty() &&
                fb.contains("val lead = if (damped) \"\" else NovaFailureTell.brainFailureLine(cloudErr) + \"\\n\\n\"") &&
                fb.split("lead +").size - 1 >= 1,
            "legs=${if (fb.isEmpty()) -1 else fb.split("lead +").size - 1}"
        )
        check(
            "vc92 fix10 wiring: the old generic cover lines are GONE from NovaChat (the loop-cap cover, the deadline cover)",
            !chat.contains("too many times on that one and stopped rather than loop forever") &&
                !chat.contains("That ran past the time I give one job — I stopped there. What's done is in the steps above")
        )
    }

    // ---------- Lane B2: audit follow-on (E-1 legs, E-F kin, E-6, E-8) ----------

    private fun auditB2Section(
        brains: String, stepsSrc: String, stepsView: String,
        context: String, chat: String, doors: String, bridge: String
    ) {
        // ----- E-1: the optText seam, thought + answer paths -----
        val nullMsg = JSONObject()
            .put("reasoning_content", JSONObject.NULL)
            .put("reasoning", JSONObject.NULL)
        val syncReasoning = NovaBrains.optText(nullMsg, "reasoning_content")
            .ifEmpty { NovaBrains.optText(nullMsg, "reasoning") }
        check(
            "vc92 B2 E-1 thought path: JSON-null reasoning fed through the guard seam yields absent, never \"null\" (sync-leg shape)",
            syncReasoning.isEmpty() && syncReasoning != "null", "got='$syncReasoning'"
        )
        val nullPart = JSONObject().put("text", JSONObject.NULL)
        val litPart = JSONObject().put("text", "null")
        val realPart = JSONObject().put("text", "a real answer")
        check(
            "vc92 B2 E-1 answer path: a JSON-null text part and a literal-\"null\" text part both yield absent through the seam (the Google answer append can never gain \"null\")",
            NovaBrains.optText(nullPart, "text").isEmpty() && NovaBrains.optText(litPart, "text").isEmpty()
        )
        check(
            "vc92 B2 E-1: real text passes the seam verbatim, and the fallback stands for missing / JSON-null keys",
            NovaBrains.optText(realPart, "text") == "a real answer" &&
                NovaBrains.optText(realPart, "missing", "fb") == "fb" &&
                NovaBrains.optText(nullPart, "text", "fb") == "fb"
        )
        check(
            // vc130 FREEZE RE-PIN (2026-11-21; fence §6g): the Anthropic legs left
            // with their provider — their four optText pins (the b/thinking sync
            // reads and the delta text/thinking stream reads) are retired with
            // them; the six surviving legs' pins stand.
            "vc92 B2 E-1 wiring: every audited leg reads thought/answer text through optText (sync, streaming, Google sync + streaming — the Anthropic legs removed with their provider, vc130)",
            brains.contains("fun optText(o: JSONObject, name: String") &&
                brains.contains("optText(msg, \"reasoning_content\")") &&
                brains.contains("sb.append(optText(part, \"text\"))") &&
                brains.contains("val partText = optText(p, \"text\")") &&
                brains.contains("optText(delta, \"reasoning_content\")") &&
                brains.contains("val chunk = optText(p, \"text\")") &&
                !brains.contains("val t = optText(b, \"thinking\")") &&
                !brains.contains("val chunk = optText(delta, \"thinking\")")
        )
        check(
            "vc92 B2 E-1 wiring: no getString(\"text\") coercion remains anywhere in NovaBrains (the Google legs were its only sites)",
            !brains.contains("getString(\"text\")")
        )

        // ----- E-1 kin: tell / detail / target reject "null" -----
        check(
            "vc92 B2 E-1 kin: cleanStepText maps null / blank-of-null / literal \"null\" to absent and passes real text verbatim",
            NovaSteps.cleanStepText(null) == "" && NovaSteps.cleanStepText("null") == "" &&
                NovaSteps.cleanStepText("  null ") == "" &&
                NovaSteps.cleanStepText("/sdcard/Download/app.apk") == "/sdcard/Download/app.apk"
        )
        val guarded = NovaSteps.Step(
            "b2-step", "tool", "generic", "Working on it",
            detail = "null", target = "null", tell = "null"
        )
        val guardedJson = guarded.toJson()
        check(
            "vc92 B2 E-1 kin: a Step built with \"null\" tell/detail/target persists NONE of them (fields empty, tell omitted from the record)",
            guarded.detail == "" && guarded.target == "" && guarded.tell == "" &&
                guardedJson.optString("detail") == "" && guardedJson.optString("target") == "" &&
                !guardedJson.has("tell"),
            guardedJson.toString()
        )
        guarded.done("null")
        guarded.tell = "null"
        check(
            "vc92 B2 E-1 kin: later assignments are guarded too — a settle or tell written as \"null\" never lands",
            guarded.detail == "" && guarded.tell == ""
        )
        check(
            "vc92 B2 E-1 kin render: stepTell reads a JSON-null / literal-\"null\" tell back as absent, a real tell verbatim",
            NovaStepsView.stepTell(JSONObject().put("tell", JSONObject.NULL)) == "" &&
                NovaStepsView.stepTell(JSONObject().put("tell", "null")) == "" &&
                NovaStepsView.stepTell(JSONObject().put("tell", "I'm reading that file now.")) == "I'm reading that file now."
        )
        check(
            "vc92 B2 E-1 kin wiring: NovaStepsView's row detail/target reads go through cleanStepText, and Step stores the three fields through it",
            stepsView.contains("NovaSteps.cleanStepText(s.optString(\"detail\"))") &&
                stepsView.contains("NovaSteps.cleanStepText(s.optString(\"target\"))") &&
                stepsSrc.contains("var detail: String = cleanStepText(detail)") &&
                stepsSrc.contains("var target: String = cleanStepText(target)") &&
                // BUILD 67 RE-PIN (2026-11-24, item 2): the tell
                // initializer additionally passes the identity
                // scrub (a seat/tool name in her doing-words is
                // rewritten before it can render); cleanStepText
                // remains the inner guard, and detail/target keep
                // the plain guard alone — they carry file paths,
                // which must stay byte-exact.
                stepsSrc.contains("var tell: String = scrubIdentityInText(cleanStepText(tell))")
        )

        // ----- E-1 kin: the prompt name sentence -----
        check(
            "vc92 B2 E-1 kin prompt: the name sentence is ABSENT when the name is missing, JSON-null, or the literal \"null\"",
            NovaContext.userNameSentence(JSONObject()) == "" &&
                NovaContext.userNameSentence(JSONObject().put("userName", JSONObject.NULL)) == "" &&
                NovaContext.userNameSentence(JSONObject().put("userName", "null")) == ""
        )
        val namedSentence = NovaContext.userNameSentence(JSONObject().put("userName", "Airon"))
        check(
            "vc92 B2 E-1 kin prompt: a real name rides the sentence verbatim — and the sentence never contains the word null",
            namedSentence.contains("The user's name is Airon.") && !namedSentence.contains("null"),
            namedSentence
        )
        check(
            "vc92 B2 E-1 kin prompt wiring: systemPrompt appends userNameSentence and reads character/vibe through promptText; no getString(\"userName\") remains",
            context.contains("sb.append(userNameSentence(s))") &&
                context.contains("val character = promptText(s, \"character\")") &&
                context.contains("val vibe = promptText(s, \"vibe\")") &&
                !context.contains("getString(\"userName\")")
        )

        // ----- E-F3 kin: step settles carry the reason -----
        // vc92 merge ruling 2026-11-19 — Fix 1 deletes the dispatch step and its settles entire (owner order 2026-11-19 00:01 EST); the E-F3 settle pin's subject no longer exists; E-F3's substance stands in the google_workspace leg and the Fix-10 loop exits.
        // The B2 pin here asserted the dispatch settle's call
        // form in NovaChat source; Lane A's Fix 1 deleted
        // NovaChat's dispatchStep root-and-branch, so there
        // is no dispatch settle left to carry a reason. The
        // pin is replaced with an ABSENCE pin — a stronger
        // check, not a relaxed one: no "dispatchStep" may
        // exist anywhere in NovaChat.kt. (The google_workspace
        // settle pin below stands unchanged — that leg's
        // E-F3 substance is untouched by the ruling.)
        check(
            "vc92 merge ruling (2026-11-19): no dispatchStep exists anywhere in NovaChat — Fix 1 deleted the dispatch step and its settles entire, so the B2 E-F3 dispatch-settle pin's subject is gone (absence pin, stronger than the call-form pin it replaces)",
            !chat.contains("dispatchStep")
        )
        // vc94 gate-expectation correction, pre-freeze (Order 12):
        // the google_workspace branch this leg read is REMOVED with
        // the Google connector. The E-F3 substance — a tool leg's
        // settle carries the result's own words — stands in the
        // surviving nova_calendar branch, built on the same mould
        // with the identical settle idiom; the leg re-points there.
        val gwStart = chat.indexOf("\"nova_calendar\" -> {")
        val gwEnd = if (gwStart >= 0) chat.indexOf("\"nova_tabs\" -> {", gwStart) else -1
        val gw = if (gwStart >= 0 && gwEnd > gwStart) chat.substring(gwStart, gwEnd) else ""
        check(
            "vc92 B2 E-F3 kin (vc94 Order 12: re-pointed to the surviving nova_calendar leg): the tool settle carries the result's own words (clip(out)) and the generic \"Not done — see the reply\" is gone from that leg",
            gw.isNotEmpty() && gw.contains("step.fail(NovaFailureTell.clip(out, 240))") &&
                !gw.contains("Not done — see the reply")
        )

        // ----- E-F5: voice-note lines carry the reason -----
        check(
            "vc92 B2 E-F5: both voice-note bridge lines carry the concrete bridge state (no live bridge in NovaBridgeHost), and the bare reasonless forms are gone",
            chat.split("NovaBridgeHost holds no live bridge in this process").size - 1 == 2 &&
                !chat.contains("the phone bridge is not ready, so nothing was recorded") &&
                !chat.contains("The phone bridge is not ready, so I cannot stop that recording cleanly")
        )

        // ----- E-6: an empty result is not a build success -----
        val nowB2 = 1_763_000_000_000L
        // vc107 form: the bundle seam is NovaLinuxCore's
        // LinuxResult + classifyJob (the vc95-carried rule).
        val bareResult = NovaLinuxCore.LinuxResult(true, "", "", 0, "")
        val emptyOutcome = NovaLinuxCore.classifyJob(bareResult, null, "", nowB2, null, nowB2)
        check(
            "vc92 B2 E-6 (vc107 form): a bare exit-0 result with no DONE line classifies BUILD_EMPTY — not BUILD_OK — with no APK name",
            emptyOutcome.state == NovaLinuxCore.BuilderState.BUILD_EMPTY &&
                emptyOutcome.state != NovaLinuxCore.BuilderState.BUILD_OK &&
                emptyOutcome.apkName == "",
            emptyOutcome.state.name
        )
        val doneStatus = NovaLinuxCore.parseStatusFile("DONE exit=0 apk=app-debug.apk")
        val doneOutcome = NovaLinuxCore.classifyJob(null, doneStatus, "", nowB2, null, nowB2)
        val failOutcome = NovaLinuxCore.classifyJob(
            NovaLinuxCore.LinuxResult(true, "", "", 3, ""), null, "", nowB2, null, nowB2
        )
        check(
            "vc92 B2 E-6 controls: a witnessed DONE exit=0 still classifies BUILD_OK with its APK, and a bare exit 3 still classifies BUILD_FAILED",
            doneOutcome.state == NovaLinuxCore.BuilderState.BUILD_OK && doneOutcome.apkName == "app-debug.apk" &&
                failOutcome.state == NovaLinuxCore.BuilderState.BUILD_FAILED
        )
        check(
            "vc92 B2 E-6 narration: the new state's userText speaks truthfully (never \"Build finished\"), builderNarration carries it, and narratePhoneBuild settles it as its own branch",
            NovaLinuxCore.userText(NovaLinuxCore.BuilderState.BUILD_EMPTY) == "Build ended with no result" &&
                doors.contains("NovaLinuxCore.BuilderState.BUILD_EMPTY ->\n            \"The last build ended without leaving a result") &&
                doors.contains("NovaLinuxCore.BuilderState.BUILD_EMPTY -> {") &&
                doors.contains("settleStep(step, false, \"Build ended with no result\")")
        )

        // ----- E-8: the header tells the truth -----
        check(
            // vc107 form: the header under audit is NovaLinux's
            // (the bridge is deleted). Its job-record header
            // states results are kept in memory only, plainly.
            "vc92 B2 E-8 (vc107 form): the engine header states job results are kept in memory only — no NovaStore mirror is claimed",
            !bridge.contains("mirrored into NovaStore settings") &&
                bridge.contains("kept") && bridge.contains("in memory only")
        )
    }

    // ---------- Lane K: error-telling remainder (E-5, E-F4, E-F5) ----------

    private fun laneKSection(cron: String, chat: String, autoRun: String, doors: String, bridge: String) {
        // ----- E-5a: the clock list's swallowed store reads -----
        val bpFail = NovaCronDoor.clockReadFailureText("armed blueprints", IllegalStateException("store file unreadable"))
        check(
            "vc92 K E-5: a failed clock read is told exactly — the section that failed and the error itself (class + message)",
            bpFail == "the armed blueprints read failed (IllegalStateException: store file unreadable)", bpFail
        )
        check(
            "vc92 K E-5: a messageless clock-read throw names its class and never prints a bare \"null\" as the reason",
            NovaCronDoor.clockReadFailureText("open reminders", RuntimeException())
                .let { it.contains("RuntimeException") && !it.contains("null") },
            NovaCronDoor.clockReadFailureText("open reminders", RuntimeException())
        )
        val listStart = cron.indexOf("private fun listJobs")
        val listEnd = if (listStart >= 0) cron.indexOf("private fun listHooks", listStart) else -1
        val listJobs = if (listStart >= 0 && listEnd > listStart) cron.substring(listStart, listEnd) else ""
        check(
            "vc92 K E-5 wiring: both clock reads journal their failure (kind/stage naming the read) and collect it for the answer — no empty catch remains in listJobs",
            listJobs.isNotEmpty() &&
                listJobs.contains("\"clock-blueprints-read\"") &&
                listJobs.contains("\"clock-reminders-read\"") &&
                listJobs.contains("clockReadFailureText(\"armed blueprints\", e)") &&
                listJobs.contains("clockReadFailureText(\"open reminders\", e)") &&
                !listJobs.contains("catch (e: Exception) { }"),
            "region=${listJobs.length}"
        )
        check(
            "vc92 K E-5 wiring: the clock answer states it could not be fully read and why — a partial list is never presented as complete",
            listJobs.contains("I could not read everything on the clock:") &&
                listJobs.contains("it is not the whole picture")
        )

        // ----- E-5b: the micro-compact failure dedupe -----
        check(
            "vc92 K E-5: the micro-compact failure state names class + message exactly, never a bare \"null\"",
            NovaChat.microCompactFailureStateOf(IllegalStateException("prune blew up")) == "IllegalStateException: prune blew up" &&
                NovaChat.microCompactFailureStateOf(RuntimeException()) == "RuntimeException"
        )
        check(
            "vc92 K E-5: the failure journal dedupes on the state (D9) — a new state journals, the identical state stays silent, a different state journals again",
            NovaChat.microCompactFailureJournal("IllegalStateException: prune blew up", null)
                ?.contains("Micro-compaction failed (IllegalStateException: prune blew up)") == true &&
                NovaChat.microCompactFailureJournal("IllegalStateException: prune blew up", "IllegalStateException: prune blew up") == null &&
                NovaChat.microCompactFailureJournal("RuntimeException", "IllegalStateException: prune blew up") != null
        )
        check(
            "vc92 K E-5 wiring: autoCompactIfNeeded journals through the dedupe seam and clears the state on success — the silent swallow is gone from that leg",
            chat.contains("microCompactFailureJournal(state, microCompactFailureState)") &&
                chat.contains("NovaJournal.logAction(line, \"failed\")") &&
                chat.contains("microCompactFailureState = null") &&
                !chat.contains("try { microCompactIfNeeded(c, window) } catch (e: Exception) { }")
        )

        // ----- E-F4: automation bridge null settles -----
        val handsOn = NovaAutoRun.noResultLine("tap", "the tap at (120, 340)", true)
        check(
            "vc92 K E-F4: a hands-tool null settle names the action + its detail and the live accessibility state (ENABLED), and is not the generic \"BLOCKED: no result\"",
            handsOn.contains("tap returned no result") && handsOn.contains("the tap at (120, 340)") &&
                handsOn.contains("accessibility) read ENABLED") && !handsOn.contains("BLOCKED: no result"),
            handsOn
        )
        check(
            "vc92 K E-F4: a hands-tool null settle with accessibility OFF names that wall exactly",
            NovaAutoRun.noResultLine("readScreen", "reading the screen", false).contains("accessibility) read OFF")
        )
        val deviceLine = NovaAutoRun.noResultLine("setVolume", "setting the volume to 40%", null)
        check(
            "vc92 K E-F4: a device-tool null settle names the action + its value and claims no accessibility state it did not read",
            deviceLine.contains("setVolume returned no result") && deviceLine.contains("setting the volume to 40%") &&
                !deviceLine.contains("accessibility"),
            deviceLine
        )
        check(
            "vc92 K E-F4 census: the generic \"BLOCKED: no result\" is GONE from NovaAutoRun and every one of the 22 null sites settles through noResult(b, a, …)",
            !autoRun.contains("\"BLOCKED: no result\"") &&
                autoRun.split("?: noResult(b, a,").size - 1 == 22,
            "sites=${autoRun.split("?: noResult(b, a,").size - 1}"
        )
        check(
            "vc92 K E-F4 wiring: the settle reads the accessibility state live from the bridge for hands tools only",
            autoRun.contains("try { b.isAccessibilityEnabled() } catch (e: Exception) { null }") &&
                autoRun.contains("a.tool in HANDS_RESULT_TOOLS")
        )

        // ----- E-F4 kin: the NovaChatDoors lines -----
        check(
            // vc94 gate-expectation correction, pre-freeze
            // (2026-11-19, Order 12): the pinned line lived
            // in the Gmail read door, which Order 12 removed
            // root-and-branch. The check is re-pointed at
            // the surviving email truth in the same file —
            // the removal line the chat door now answers
            // with — and the bare "bridge is not ready"
            // prohibition stands verbatim.
            "vc92 K E-F4 kin (vc94 Order 12 form): the email door's line is the concrete removal truth, and the bare \"bridge is not ready\" form is gone",
            doors.contains("the Gmail and Google connectors were removed, and I will not pretend to read an inbox I cannot reach") &&
                !doors.contains("Nova's bridge is not ready, so I can't read it right now")
        )
        check(
            "vc92 K E-F4 kin: the shell tool's app-context line carries the exception it caught, and the bare \"not in a state to reach Termux\" form is gone",
            doors.contains("reading Nova's app context failed — \${e.javaClass.simpleName}: \${e.message ?: \"no message given\"}") &&
                !doors.contains("Nova is not in a state to reach Termux just now")
        )
        check(
            // vc107 form: the refusal channel is NovaLinux's.
            "vc92 K E-F4 kin (vc107 form): the Linux send-refusal line and settle carry the reason — the submit leg's own exception or the engine's lastSendRefusal channel",
            doors.contains("?: NovaLinux.lastSendRefusal") &&
                doors.contains("return \"Not run: her Linux didn't accept that command — \$reason. Nothing was started, so nothing ran.\"") &&
                doors.contains("settleStep(step, false, \"Her Linux didn't accept that command — \$reason\")")
        )
        check(
            "vc92 K E-F4 kin wiring (vc107 form): the engine sets lastSendRefusal at its refusal sites (not set up, bash missing) and clears it on a successful submit",
            bridge.split("lastSendRefusal = \"her Linux isn't set up yet").size - 1 == 1 &&
                bridge.split("lastSendRefusal = \"her Linux is damaged").size - 1 == 1 &&
                bridge.contains("lastSendRefusal = null")
        )

        // ----- E-F5 remainder: notifications, empty vs wall -----
        check(
            "vc92 K E-F5: a BLOCKED payload's own reason is carried into the line verbatim (the permission wall names itself)",
            NovaChatDoors.emptyNotificationsLine(
                "Notification access is not granted yet — open notification access settings and allow Nova, then ask me again.", null
            ).contains("Notification access is not granted yet — open notification access settings and allow Nova, then ask me again.")
        )
        val emptyShade = NovaChatDoors.emptyNotificationsLine(null, true)
        check(
            "vc92 K E-F5: an empty shade with access granted says exactly that — access on, shade empty — and the conflated old line is gone",
            emptyShade.contains("notification access is on") && emptyShade.contains("shade is empty") &&
                !doors.contains("No notifications right now (or notification access is off)"),
            emptyShade
        )
        check(
            "vc92 K E-F5: an empty result with access NOT granted says the wall is the wall — it never reads as an empty shade",
            NovaChatDoors.emptyNotificationsLine(null, false).contains("notification access is off") &&
                !NovaChatDoors.emptyNotificationsLine(null, false).contains("shade is empty")
        )
        check(
            "vc92 K E-F5: when the access state itself could not be re-read, the line says so instead of guessing either way",
            NovaChatDoors.emptyNotificationsLine(null, null).contains("could not re-read the notification-access state")
        )
        check(
            "vc92 K E-F5 wiring: renderNotifications tells the two apart from the payload shape and the live accessGrantedNow read",
            doors.contains("fun emptyNotificationsLine(payloadReason: String?, accessGranted: Boolean?)") &&
                doors.contains("NovaNotificationListener.accessGrantedNow(NovaChat.appCtx)") &&
                doors.contains("return emptyNotificationsLine(payloadReason, access)")
        )
    }
}
