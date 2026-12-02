package com.nova.agent

import java.io.File
import org.json.JSONObject

/**
 * Vc89StepsEverywhereFixture — host proof for vc89 Change 6
 * (owner rule change, 2026-11-18 17:06 EST): "make it i will
 * see steps on any model I use and anything I talk about
 * even regular conversation."
 *
 * THE TRACE (of record, per turn type, on the pre-fix tree):
 *  (a) Cloud plain-chat turn (no tools): EMPTY. NovaBrains'
 *      dispatch legs emit no NovaSteps at all (grep: zero
 *      NovaSteps references in NovaBrains.kt), and the chat
 *      loop's only step sources were executeTool's per-tool
 *      steps — a terminal reply with no tool calls landed
 *      via appendNovaWithSteps with an empty steps snapshot
 *      (a text-less or text-carrying thinking episode is not
 *      a step; snapshotJson is steps-only).
 *  (b) Cloud tool turn: EMITTED end-to-end already —
 *      executeTool emits a settled step per tool (consult_self,
 *      google_workspace, nova_calendar, nova_tabs, skill_shelf,
 *      messenger; the shell names delegate to
 *      NovaChatDoors.runShellTool, which emits its own
 *      terminal step; phone_batch delegates to the doors'
 *      emitTool batch steps; the phone tools delegate to
 *      NovaPhoneTools' door steps). Unchanged, except the
 *      round-1 dispatch step now rides along.
 *  (c) Direct local leg (provider == "local"): EMPTY — the
 *      leg opened a thinking episode and called
 *      NovaFallback.engineAnswer with no emit anywhere
 *      (the owner's v15.5.1 screenshot: a local-brain turn
 *      with zero steps visible). The specialist sub-leg and
 *      the router-gate queue return were likewise step-less.
 *  (d) fallbackPath leg: EMPTY — classify + engineAnswer /
 *      enqueue / unavailable with no emit anywhere.
 *  (e) Cron/job turns: they ARE ordinary chat turns —
 *      NovaWorkService.runCronJob delivers through
 *      NovaChat.sendUser, the one door into runTurn — so the
 *      runTurn fixes cover them; no separate cron emission
 *      exists or is needed.
 *
 * THE FIX (all emission points in NovaChat.kt, beside the
 * real actions; NovaFallback.kt and NovaBrains.kt are
 * untouched — the gaps were in the chat legs, not in the
 * engine or the dispatch legs):
 *  - cloud: a deciding-dispatch step naming provider ·
 *    model · role at round 1 (done on answer, failed on
 *    error/stop/throw), and an answering step for the
 *    separate answering pass when it runs.
 *  - local legs: a consult step when the self-consult
 *    applies, an engine step for the local run, a queue
 *    step where an ask is really queued (router gate,
 *    engineAnswer drive gate, fallback queued classes), a
 *    specialist step at the photo dispatch, and a failed
 *    classification step on fallbackPath's unavailable leg.
 *  Every emitted step is settled before the reply's
 *  appendNovaWithSteps snapshot, so no persisted record
 *  carries a live spinner.
 *
 * Pins:
 *  (a) Functional: the episode machinery the wiring uses —
 *      a thinking-only turn snapshots ZERO steps (the defect
 *      shape), while emit+settle steps snapshot as done, and
 *      cleanStepTitle still normalises "null" to "Working".
 *  (b) Source pins: every emission point above exists in
 *      NovaChat.kt beside its real action, with its settling.
 *  (c) Source pins: the already-covered legs stay covered —
 *      executeTool's tool steps, the doors' shell step, and
 *      the cron door (NovaWorkService → NovaChat.sendUser).
 *
 * What this does NOT prove: steps as rendered on his phone —
 * his eyeball is the device gate.
 *
 * Usage: Vc89StepsEverywhereFixture <tempdir> <treeRoot>
 * (a single argument is also accepted and read as treeRoot)
 */
object Vc89StepsEverywhereFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(if (args.size >= 2) args[1] else args[0])
        val srcDir = File(root, "project/src/com/nova/agent")
        check("T0 src tree exists at project/src/com/nova/agent/", srcDir.isDirectory)
        if (!srcDir.isDirectory) {
            println("Vc89StepsEverywhereFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        fun srcOf(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        val chat = srcOf("NovaChat.kt")
        check("T1 NovaChat.kt exists", chat.isNotEmpty())

        // ---------- (a) the machinery, functionally ----------
        // The defect shape: a turn that only thinks lands a
        // steps snapshot of ZERO — thinking is not a step.
        NovaSteps.beginTurn()
        NovaSteps.beginThinking()
        NovaSteps.thought("deciding")
        check(
            "(a) a thinking-only turn snapshots zero steps (the pre-fix defect shape)",
            NovaSteps.snapshotJson().length() == 0
        )
        // The wired shape: real steps, settled, snapshot done.
        NovaSteps.beginTurn()
        val s1 = NovaSteps.emit("tool", "book", "Reading my own files first", "")
        val s2 = NovaSteps.emit("model", "brain", "Local brain is answering", "Qwen3.5-0.8B")
        s1.done(); s2.done()
        val snap = NovaSteps.snapshotJson()
        check("(a) two emitted steps snapshot onto the reply", snap.length() == 2)
        check(
            "(a) settled steps persist as done, never running",
            snap.length() == 2 &&
                (snap.get(0) as JSONObject).optString("state") == "done" &&
                (snap.get(1) as JSONObject).optString("state") == "done"
        )
        check(
            "(a) step titles survive cleanStepTitle (never \"null\")",
            NovaSteps.cleanStepTitle("null") == "Working" &&
                NovaSteps.cleanStepTitle("Reading my own files first") == "Reading my own files first"
        )
        val s3 = NovaSteps.emit("tool", "clock", "Queued for my full brain", "install termux")
        s3.done()
        check("(a) an emit+done queue step settles in the same breath", s3.state == "done")

        // ---------- (b) the new emission points ----------
        fun count(needle: String): Int = chat.split(needle).size - 1
        check(
            // vc90 gate-expectation correction, pre-freeze
            // (Change 3b): the local legs' consult step is
            // removed with the self-consult machinery — the
            // pin inverts to its absence.
            "(b) (vc90 Change 3b form): NO consult step remains in the local legs (the self-consult is out root-and-branch)",
            count("NovaSteps.emit(\"tool\", \"book\", \"Reading my own files first\", \"\")") == 0 &&
                !chat.contains("consultStep")
        )
        // vc89 battery run 1 re-pin (pre-freeze, coordinator
        // sign-off, reason of record): the engine step's first
        // title, "Answering on my local brain", collided with
        // the vc61 H1 banned literal of record (UiFlat K-2 /
        // ChatSeams H1: the struck per-message brain line). The
        // step, its two emit sites and its wiring are unchanged;
        // only the title's wording moved to "Local brain is
        // answering".
        check(
            // vc90 gate-expectation correction, pre-freeze
            // (Change 10): the engine step's detail named the
            // local model (labelOf) — Change 10 bars model
            // strings from the turn's furniture; the detail
            // is now the plain "On this phone" at both sites.
            "(b) local legs emit the engine step for the local run (direct leg + fallbackPath; vc90 Change 10 form — plain detail, no model name)",
            count("NovaSteps.emit(\"model\", \"brain\", \"Local brain is answering\", \"On this phone\", tell =") >= 2
        )
        check(
            "(b) queue steps are emitted at every real queueing (router gate, direct-leg drive gate, fallback queued classes)",
            count("NovaSteps.emit(\"tool\", \"clock\", \"Queued for my full brain\", userText.take(80), tell =") >= 3
        )
        check(
            "(b) the router-gate and fallback queue steps settle inline before their queued line's snapshot",
            // vc91 gate-expectation correction, pre-freeze: the settled queue emits gained tell args (Lane B); both still settle inline with .done() on the same line.
            // vc105 gate-expectation correction, pre-freeze
            // (battery-1 disposition, W-dispositions): W1's
            // chartered doing= census added
            // doing = "Lining that up for my full brain"
            // between the tell and the inline .done() at
            // exactly these two emit sites (NovaChat.kt
            // routerGateLocalTurn + fallbackPath queued leg;
            // sign-off of record = owner 2026-11-19 19:10 EST
            // "That's it" + the vc105 charter, Track B §6).
            // The pinned behaviour is unchanged and asserted
            // MORE strongly: the needle now binds the tell's
            // ending, the census phrase and the inline settle
            // in one shape — both sites still settle inline
            // with .done() on the same expression, ahead of
            // their appendNovaWithSteps snapshot.
            // RE-PIN (owner settlement 2026-11-21 18:00 EST —
            // the five-word cap on the live doing-line,
            // applied in the unified-loop build): the census
            // phrase at these emit sites is shortened to
            // "Queuing for my full brain" (five words); the
            // pinned behaviour (inline settle ahead of the
            // snapshot) is unchanged.
            // FLOOR NOTE (2026-11-22, owner's order 2026-11-22
            // 04:36 EST: "It should be at least five words";
            // gate-expectation fence sign-off = his named
            // order here): the cap this note records has
            // FLIPPED to a floor, but no re-pin is needed
            // here — this check censuses the emit sites'
            // source phrase, not a lineFor output, and the
            // phrase is exactly five words, so it meets the
            // floor as written and stands whole.
            // SHORT-STANDARD NOTE (2026-11-22, owner's order
            // 2026-11-22 10:03 EST: SHORT BUT TO THE POINT;
            // sign-off = his named order here): the floor is
            // superseded entire — and still no re-pin is
            // needed here: the censused phrase stands as
            // authored, a few plain words naming the deed
            // with nothing appended, which is the standard's
            // own form.
            count("properly.\", doing = \"Queuing for my full brain\").done()") >= 2
        )
        check(
            // vc90 gate-expectation correction, pre-freeze
            // (Change 3b): the consult step's settle leg left
            // with the consult step itself; the engine step's
            // settle legs stand.
            "(b) the direct local leg settles its steps from engineAnswer's outcome",
            chat.contains("localStep.done()") && chat.contains("localStep.fail(\"My local brain isn't ready\")")
        )
        check(
            "(b) the specialist leg emits its step at the real dispatch",
            chat.contains("NovaSteps.emit(\"tool\", \"photo\", \"Reading that photo on this phone\", \"\", tell =") &&
                chat.contains("if (outcome.ranMember != null) step.done() else step.fail(\"No specialist on this phone could read it\")")
        )
        check(
            // vc92 gate-expectation correction, pre-freeze
            // (fix 1, owner screenshots 2026-11-19): the
            // deciding-dispatch step is REMOVED at the source
            // — the vc89 Change 6 / vc90 Change 10 pins below
            // (plain title and detail at round 1) are inverted
            // to the step's ABSENCE: no deciding emit, no
            // planning-this-turn detail, no round-1 gate, and
            // the named forms stay absent.
            "(b) (vc92 fix 1 form): the cloud leg emits NO deciding-dispatch step — the per-turn planner/model step is gone at the source",
            !chat.contains("\"Deciding\"") && !chat.contains("\"Planning this turn\"") &&
                !chat.contains("Deciding with \${") && !chat.contains("\"Role: \$TURN_ROLE\"") &&
                !chat.contains("if (rounds == 1)")
        )
        check(
            // vc92 gate-expectation correction, pre-freeze
            // (fix 1, as above): with no dispatch step there
            // is nothing to settle — the dispatchStep variable
            // and every settle leg are gone with the emit.
            "(b) (vc92 fix 1 form): no dispatch step exists to settle — no dispatchStep variable or settle leg remains",
            !chat.contains("dispatchStep")
        )
        check(
            // vc90 gate-expectation correction, pre-freeze
            // (Change 10): the answering step no longer names
            // provider / model — plain "Answering" / "Your
            // pick"; the named form is pinned absent.
            "(b) the answering pass wears its own step (vc90 Change 10 form — plain title and detail, no provider/model), settled from its outcome",
            chat.contains("\"Answering\"") && chat.contains("\"Your pick\"") &&
                !chat.contains("Answering with \${") &&
                chat.contains("answerStep.done()") &&
                chat.contains("answerStep.fail(\"Your picked model didn't answer — the deciding answer stands\")")
        )
        check(
            "(b) fallbackPath's unavailable leg emits the classification step, settled failed",
            chat.contains("NovaSteps.emit(\"model\", \"brain\", \"Checked this against my local brain\", cls, tell =") &&
                chat.contains(".fail(\"Not something my local brain can take — see the reply\")")
        )

        // ---------- (c) the already-covered legs stay covered ----------
        check(
            // vc90 gate-expectation correction, pre-freeze
            // (Change 3b): the pinned per-tool step was the
            // consult branch's ("Reading my own source
            // notes") — gone with the branch. The surviving
            // coverage pins on the skill_shelf branch's own
            // emit, and the struck title is pinned absent.
            "(c) executeTool still emits per-tool steps (the cloud tool turn's coverage; vc90 Change 3b form)",
            chat.contains("NovaSteps.emit(\"tool\", \"book\", \"Skill shelf: \$mode\"") &&
                chat.contains("\"nova_calendar\" ->") && chat.contains("\"skill_shelf\" ->") &&
                !chat.contains("Reading my own source notes")
        )
        val doors = srcOf("NovaChatDoors.kt")
        check(
            "(c) the shell names still delegate to the doors' own terminal step",
            doors.contains("NovaSteps.emit(\"tool\", \"terminal\"")
        )
        val work = srcOf("NovaWorkService.java")
        // vc111 re-pin 2026-11-20: job turns deliver through the queued machine-send door (NovaWorkService.java:590), which lands in the same runTurn, so the turn fixes cover them.
        check(
            "(c) cron/job turns still deliver through NovaChat.sendUserQueued — the machine-send door into runTurn, so the turn fixes cover them",
            work.contains("NovaChat.INSTANCE.sendUserQueued(runText")
        )
        val brains = srcOf("NovaBrains.kt")
        check(
            "(c) trace of record: NovaBrains' dispatch legs emit no steps themselves — the dispatch step lives in the chat leg that calls them",
            !brains.contains("NovaSteps.emit")
        )

        if (failures > 0) {
            println("Vc89StepsEverywhereFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("Vc89StepsEverywhereFixture: ALL PASS")
    }
}
