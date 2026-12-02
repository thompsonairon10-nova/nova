package com.nova.agent

import java.io.File

/**
 * STEPS FEED — the fixture for the under-logo doing pill's
 * FEED (steps-feed lane, 2026-11-25; monitor Episode 25).
 *
 * The owner's device diagnosis on build 74 (2026-11-25
 * 13:54 EST): "What it was it was in parallel so no steps
 * came for them — only Nova." The step line DID come for
 * Nova's own foreground turn; for jobs running in
 * parallel, no steps reached the line.
 *
 * The source agrees with him. The zone block in
 * NovaMainActivity (tickChrome) reads ONLY the
 * face-scoped UI read, NovaSteps.steps(): its first
 * branch returns the ACTIVE owner's steps alone. A job
 * running in parallel behind the face's own turn writes
 * its steps into its per-job record
 * (NovaSteps.steps(ownerKey) over the live ledger) and
 * nothing mirrors them into the face's feed. The
 * codebase's own proof: NovaChat.liveDoingFor reads the
 * live ledger DIRECTLY per job — the concurrent talk
 * note bypasses steps() precisely because the feed does
 * not carry parallel jobs. And the shipped composite
 * seam — NovaUnderLogo.workDisplayState, whose doc names
 * it the under-logo line's source ("its running line =
 * the first running job's current step") — has no
 * production caller: tickChrome never wired it.
 *
 * The fix this fixture pins: NovaChat.zoneStepFor(chatId)
 * feeds the zone — the composite rule over the chat's
 * running work turns in registry (claim) order: the
 * first work turn holding a running renderable step in
 * its per-job record feeds the line; when it settles,
 * the next running job takes the top (jobs show one
 * after the other until all complete — the owner's
 * sequential ruling, 2026-11-25). tickChrome takes the
 * feeder first and keeps the shipped steps() read as
 * fallback; zoneLine / shouldShow / the hold, NovaSteps,
 * NovaUnderLogo and NovaStepsView are untouched, and
 * multi-job separation (per-job records, turnId-keyed
 * takes) stands.
 *
 * What is pinned:
 *
 *  SF1 THE PARALLEL LEG (the leg whose absence let the
 *      defect ship): two jobs on one chat. The first
 *      job's running step is held open; the second job
 *      claims (the face moves to it, per the shipped
 *      claim funnel) and runs its own step. The shipped
 *      UI read carries ONLY the face job's step — the
 *      parallel job's step is not in the feed (the hole,
 *      pinned as shipped behaviour). The feeder returns
 *      the FIRST job's running step, the zone line names
 *      its doing, and when the first job settles the
 *      feeder hands the line to the second job.
 *  SF2 READS FLOW (control): the main turn's read-class
 *      calls return null at the permissions funnel, as
 *      they always did.
 *  SF3 THE AGENT ROADS STILL GOVERN: a roster worker's
 *      call under the BGJOBS mark (mayAsk = false) is
 *      refused at Read-only; the tool-implied agent tools
 *      (build_project → Coding & debugging jobs,
 *      phone_hands → Phone hands) still meet their
 *      agent's state — on the host the ask fails closed
 *      (no asker installed), so the refusal stands.
 *      (Set 5 is untouched by this lane.)
 *  SF4 THE FEED ITSELF: a production-shaped turn (the
 *      claim funnel, the body under the turn's owner
 *      scope, beginTurn, then the shell branch's own
 *      emit, NovaChatDoors.kt's form) puts a RUNNING step
 *      in NovaSteps.steps(); the zone's shipped read —
 *      lastOrNull running + renderable, lineFor,
 *      zoneLine — yields the step's doing line,
 *      non-empty. The negative: once the step settles,
 *      no running step stands and the zone line is "".
 *  SF5 FOREGROUND PARITY THROUGH THE FEEDER: a lone
 *      job's running step is what the feeder returns,
 *      and the zone line computed the new tickChrome way
 *      (feeder first, steps() fallback) names its doing —
 *      the foreground road the owner confirmed on device
 *      keeps working through the new feed order.
 *  SF6 MULTI-JOB STANDS: two jobs on one chat keep
 *      separate step records (steps(ownerKey)); the UI
 *      read follows the ACTIVE job, and when the active
 *      job settles the face hands back to the next
 *      running job — the zone line names that job's
 *      doing. The fix collapses nothing.
 *  SF7 SOURCE PINS: the simulation's fidelity — runTurn
 *      wraps the body in the turn's owner scope, the
 *      claim funnel takes the face for a work turn, the
 *      feeder reads the per-job records, and the zone
 *      consults the feeder with the steps() read
 *      standing behind it.
 *  SF8 THE THINKING LEGS (steps-fix-all lane, 2026-11-25
 *      — Gap 2 of the owner's fix-all order): the shipped
 *      zone read counts only thread-renderable steps, so
 *      a job in a thinking/model phase — a running
 *      brain/model step (the answering pass, the local
 *      brain), or the deciding phase, which wears NO step
 *      (the vc89 deciding step was removed at the source
 *      in vc92; the phase is the turn's open thinking
 *      episode) — fed the line NOTHING, above all at a
 *      job's start. The fix: NovaChat.zoneThinkingStepFor
 *      stands behind both tool reads (the feeder, then
 *      the steps() fallback) in tickChrome's chain — the
 *      first running work job's live phase feeds the
 *      line: its running brain/model step, named by
 *      lineFor as any step; else its open thinking
 *      episode, carried as a detached phase step under
 *      the codebase's own word for the phase ("Thinking",
 *      the live episode's header word in NovaStepsView),
 *      wearing no icon, as the thread form gives these
 *      steps none. (EPISODE 39, owner order 2026-11-26
 *      07:17 EST: the episode-only job's line is the phase
 *      word ALONE — the bubble item's name leg of
 *      2026-11-25 23:05 EST, which composed the line from
 *      the job's name over the turn's ask, is removed
 *      because the name was his own sentence standing as
 *      her headline; the SF8 pins below carry the re-pin
 *      at each leg.) Pinned: a
 *      brain/model-only job feeds
 *      the line while both shipped reads yield ""; an
 *      episode-only job holds the phase word on the line; a
 *      real tool deed anywhere outranks a phase; phases
 *      hand over in claim order like steps do; and the
 *      negative — no live work, no line. TALK turns never
 *      feed the thinking tier (they are not jobs; a
 *      straight answer keeps its no-line form).
 *
 * Usage: StepsFeedFixture <tempdir> <treeRoot>
 */
object StepsFeedFixture {

    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name :: $detail")
        }
    }

    private fun create(chatId: String, text: String): NovaTurnContext {
        val ctx = NovaTurnRegistry.create(
            chatId, NovaChat.accountGeneration(), NovaStore.accountScope,
            TurnOrigin.OWNER, text, false, null
        )
        ctx.concurrentRole = ConcurrentRole.JOB
        return ctx
    }

    /** The zone's shipped read, replicated from tickChrome
     *  (NovaMainActivity): the last running renderable step
     *  of the UI read, its line through NovaUnderLogo's
     *  seam. "" when the pill would not show. */
    private fun zoneLineNow(): String {
        val running = NovaSteps.steps().lastOrNull {
            it.state == "running" && NovaStepsView.stepRendersInThread(it.type)
        } ?: return ""
        val line = NovaUnderLogo.lineFor(running.doing, running.title, running.type, running.icon)
        return NovaUnderLogo.zoneLine(line, "", true, false)
    }

    /** The zone's read AFTER the fix, replicated from
     *  tickChrome: the feeder (NovaChat.zoneStepFor over
     *  the chat's running jobs' per-job records) first,
     *  the shipped steps() read as fallback. */
    private fun zoneLineViaFeeder(chatId: String): String {
        val running = NovaChat.zoneStepFor(chatId) ?: NovaSteps.steps().lastOrNull {
            it.state == "running" && NovaStepsView.stepRendersInThread(it.type)
        } ?: return ""
        val line = NovaUnderLogo.lineFor(running.doing, running.title, running.type, running.icon)
        return NovaUnderLogo.zoneLine(line, "", true, false)
    }

    /** The zone's read AFTER the fix-all order, replicated
     *  from tickChrome: the feeder, the shipped steps()
     *  read as fallback, then the thinking feeder
     *  (NovaChat.zoneThinkingStepFor) — a live job's
     *  thinking/model phase holds the line only when no
     *  tool step runs anywhere the zone reads. */
    private fun zoneLineFull(chatId: String): String {
        val running = NovaChat.zoneStepFor(chatId) ?: NovaSteps.steps().lastOrNull {
            it.state == "running" && NovaStepsView.stepRendersInThread(it.type)
        } ?: NovaChat.zoneThinkingStepFor(chatId) ?: return ""
        val line = NovaUnderLogo.lineFor(running.doing, running.title, running.type, running.icon)
        return NovaUnderLogo.zoneLine(line, "", true, false)
    }

    /** A claimed turn on the visible chat, the production
     *  shape: NovaChat's claim funnel (its face assignments
     *  are guarded on host — the face does not stand in a
     *  fixture — so the keys it sets on device are set
     *  here directly, the SmoothSetFixture i9 pattern;
     *  SF7 pins the funnel's own lines). */
    private fun claimVisible(ctx: NovaTurnContext) {
        NovaChat.markClaimedAndNotify(ctx)
        NovaSteps.uiRunningKeys = NovaTurnRegistry.runningTurnsFor(ctx.chatId).map { it.turnId }.toSet()
        NovaSteps.activeOwnerKey = ctx.turnId
        NovaSteps.uiOwnerKey = ctx.turnId
    }

    private fun settle(ctx: NovaTurnContext) {
        try { NovaTurnRegistry.markSettled(ctx) } catch (e: Exception) { }
        if (NovaSteps.activeOwnerKey == ctx.turnId) {
            NovaSteps.activeOwnerKey = NovaTurnRegistry.runningTurnsFor(ctx.chatId)
                .firstOrNull { it.concurrentRole != ConcurrentRole.TALK }?.turnId
        }
        NovaSteps.uiRunningKeys = NovaTurnRegistry.runningTurnsFor(ctx.chatId).map { it.turnId }.toSet()
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val treeRoot = File(args[1])
        NovaStore.initForAccount(File(args[0]), "stepsfeed-fixture")
        val root = NovaStore.store()

        // ---------------- SF0: the shipped standing state ----------------
        check(
            "SF0 every agent starts Read-only (the shipped standing state)",
            NovaAgentPerms.standingState(root, NovaAgentPerms.AGENT_CODEJOBS) == NovaAgentPerms.STATE_READONLY &&
                NovaAgentPerms.standingState(root, NovaAgentPerms.AGENT_PHONEHANDS) == NovaAgentPerms.STATE_READONLY &&
                NovaAgentPerms.standingState(root, NovaAgentPerms.AGENT_BGJOBS) == NovaAgentPerms.STATE_READONLY
        )

        val ctx = create("stepsfeed-chat", "check the project state on disk")

        // ---------------- SF1: the parallel leg ----------------
        val parChat = "stepsfeed-parallel"
        val jobFirst = create(parChat, "build the Chatti preview")
        val jobSecond = create(parChat, "read the manifest")
        claimVisible(jobFirst)
        var firstStep: NovaSteps.Step? = null
        NovaSteps.withOwner(jobFirst.turnId) {
            NovaSteps.beginTurn(jobFirst.turnId)
            firstStep = NovaSteps.emit(
                "tool", "folder", "Read files", "",
                doing = "Looking through your files"
            )
        }
        claimVisible(jobSecond)
        var secondStep: NovaSteps.Step? = null
        NovaSteps.withOwner(jobSecond.turnId) {
            NovaSteps.beginTurn(jobSecond.turnId)
            secondStep = NovaSteps.emit(
                "tool", "terminal", "make", "",
                doing = "Building the preview"
            )
        }
        val uiReadIds = NovaSteps.steps().map { it.id }
        check(
            "SF1 the shipped UI read carries the face job's step and NOT the parallel job's (the hole)",
            secondStep != null && secondStep!!.id in uiReadIds &&
                firstStep != null && firstStep!!.id !in uiReadIds,
            "ui read ids = $uiReadIds, first = ${firstStep?.id}, second = ${secondStep?.id}"
        )
        check(
            "SF1 the feeder returns the FIRST (parallel) job's running step",
            NovaChat.zoneStepFor(parChat)?.id == firstStep?.id,
            "feeder = ${NovaChat.zoneStepFor(parChat)?.id}, first = ${firstStep?.id}"
        )
        check(
            "SF1 the zone line (feeder first) names the parallel job's doing",
            zoneLineViaFeeder(parChat) == "Looking through your files",
            "zone line = '${zoneLineViaFeeder(parChat)}'"
        )
        firstStep?.done()
        settle(jobFirst)
        check(
            "SF1 when the first job settles the feeder hands the line to the second job",
            NovaChat.zoneStepFor(parChat)?.id == secondStep?.id &&
                zoneLineViaFeeder(parChat) == "Building the preview",
            "feeder = ${NovaChat.zoneStepFor(parChat)?.id}, line = '${zoneLineViaFeeder(parChat)}'"
        )
        secondStep?.done()
        settle(jobSecond)

        // ---------------- SF2: reads flow (control) ----------------
        check(
            "SF2 read-class calls flow at Read-only",
            NovaAgentPerms.enforceCall(ctx, "device_files", "{}") == null &&
                NovaAgentPerms.enforceCall(ctx, "web_search", "{\"query\":\"x\"}") == null
        )

        // ---------------- SF3: the agent roads still govern ----------------
        val workerRefusal = NovaAgentPerms.withAgent(NovaAgentPerms.AGENT_BGJOBS, mayAsk = false) {
            NovaAgentPerms.enforceCall(ctx, "bash", "{\"command\":\"ls\"}")
        }
        check(
            "SF3 a roster worker's Edit-class call is still refused at Read-only (BGJOBS governs its road)",
            workerRefusal != null && workerRefusal.contains("Read-only"),
            "workerRefusal = $workerRefusal"
        )
        check(
            "SF3 build_project still meets the Coding & debugging jobs state (tool-implied agent)",
            NovaAgentPerms.enforceCall(ctx, "build_project", "{}") != null
        )
        check(
            "SF3 phone_hands still meets the Phone hands state (tool-implied agent)",
            NovaAgentPerms.enforceCall(ctx, "phone_hands", "{\"action\":\"tap\"}") != null
        )

        // ---------------- SF4: the feed itself ----------------
        val turn = create("stepsfeed-chat", "run the disk check")
        claimVisible(turn)
        var feedLine = ""
        var feedStep: NovaSteps.Step? = null
        NovaSteps.withOwner(turn.turnId) {
            NovaSteps.beginTurn(turn.turnId)
            val step = NovaSteps.emit(
                "tool", "terminal", "ls", "ls",
                tell = "I'm running “ls” in the terminal on your phone now.",
                doing = "Running that in the terminal"
            )
            feedStep = step
            feedLine = zoneLineNow()
            step.done()
        }
        check(
            "SF4 a live turn's running step reaches steps() and the zone line names its doing",
            feedStep != null && feedLine == "Running that in the terminal",
            "zone line = '$feedLine'"
        )
        check(
            "SF4 negative: the step settled, no running step stands, the zone line is empty",
            NovaSteps.steps().none { it.state == "running" } && zoneLineNow() == ""
        )
        settle(turn)

        // ---------------- SF5: foreground parity through the feeder ----------------
        val turn2 = create("stepsfeed-chat", "check the Chatti project state on disk")
        claimVisible(turn2)
        var fgStep: NovaSteps.Step? = null
        var fgLine = ""
        var fgFeederId: String? = null
        NovaSteps.withOwner(turn2.turnId) {
            NovaSteps.beginTurn(turn2.turnId)
            val step = NovaSteps.emit(
                "tool", "terminal", "ls", "ls",
                tell = "I'm running “ls” in the terminal on your phone now.",
                doing = "Running that in the terminal"
            )
            fgStep = step
            fgFeederId = NovaChat.zoneStepFor("stepsfeed-chat")?.id
            fgLine = zoneLineViaFeeder("stepsfeed-chat")
            step.done()
        }
        check(
            "SF5 the feeder returns the lone foreground job's running step",
            fgStep != null && fgFeederId == fgStep?.id,
            "feeder = $fgFeederId, step = ${fgStep?.id}"
        )
        check(
            "SF5 the zone line through the feeder names the foreground job's doing",
            fgLine == "Running that in the terminal",
            "zone line = '$fgLine'"
        )
        settle(turn2)

        // ---------------- SF6: multi-job stands ----------------
        val jobA = create("stepsfeed-chat", "first job")
        val jobB = create("stepsfeed-chat", "second job")
        claimVisible(jobA)
        claimVisible(jobB)
        var stepA: NovaSteps.Step? = null
        var stepB: NovaSteps.Step? = null
        NovaSteps.withOwner(jobA.turnId) {
            NovaSteps.beginTurn(jobA.turnId)
            stepA = NovaSteps.emit("tool", "folder", "Read files", "", doing = "Looking through your files")
        }
        NovaSteps.withOwner(jobB.turnId) {
            NovaSteps.beginTurn(jobB.turnId)
            stepB = NovaSteps.emit("tool", "terminal", "make", "", doing = "Building the preview")
        }
        check(
            "SF6 per-job records stay separate",
            NovaSteps.steps(jobA.turnId).map { it.id } == listOf(stepA?.id) &&
                NovaSteps.steps(jobB.turnId).map { it.id } == listOf(stepB?.id)
        )
        check(
            "SF6 the zone follows the ACTIVE job (the second job holds the face)",
            zoneLineNow() == "Building the preview",
            "zone line = '${zoneLineNow()}'"
        )
        stepB?.done()
        settle(jobB)
        check(
            "SF6 when the active job settles the face hands back to the first job",
            zoneLineNow() == "Looking through your files",
            "zone line = '${zoneLineNow()}'"
        )
        stepA?.done()
        settle(jobA)

        // ---------------- SF8: the thinking legs (fix-all, Gap 2) ----------------
        val thinkChat = "stepsfeed-thinking"

        // SF8a: a job whose only live step is a running
        // brain/model step (the answering pass's own form).
        val jobBrain = create(thinkChat, "answer with the picked model")
        claimVisible(jobBrain)
        var brainStep: NovaSteps.Step? = null
        NovaSteps.withOwner(jobBrain.turnId) {
            NovaSteps.beginTurn(jobBrain.turnId)
            brainStep = NovaSteps.emit(
                "model", "brain", "Answering", "Your pick",
                tell = "I'm putting your answer together myself now, in full."
            )
        }
        check(
            "SF8 the tool tier is empty for a brain/model-only job (the feeder returns null)",
            NovaChat.zoneStepFor(thinkChat) == null,
            "feeder = ${NovaChat.zoneStepFor(thinkChat)?.id}"
        )
        check(
            "SF8 the shipped reads yield no line for a brain/model-only job (the gap)",
            zoneLineViaFeeder(thinkChat) == "",
            "zone line (shipped reads) = '${zoneLineViaFeeder(thinkChat)}'"
        )
        check(
            "SF8 the thinking feeder returns the job's running brain/model step",
            NovaChat.zoneThinkingStepFor(thinkChat)?.id == brainStep?.id,
            "thinking feeder = ${NovaChat.zoneThinkingStepFor(thinkChat)?.id}, step = ${brainStep?.id}"
        )
        check(
            "SF8 the zone line (full chain) names the phase through lineFor",
            zoneLineFull(thinkChat) == "Answering",
            "zone line = '${zoneLineFull(thinkChat)}'"
        )
        // THINKING-ICON RE-PIN (owner order, 2026-11-26
        // 18:06 EST: "The thinking needs a icon where it
        // shows up top underneath the logo"): the thinking
        // step DOES wear an icon on the under-logo line —
        // the pill resolves its icon through stepIconResFor,
        // and the brain/model pair now resolves to the
        // thought mark, ic_step_think. The pre-pin form
        // (stepIconResFor("model", "brain") == null, "the
        // thread form gives it none") is superseded for the
        // pill; the THREAD form stands exactly as it was —
        // stepShowsIcon still gives a brain/model row no
        // icon and stepRendersInThread still keeps the step
        // out of the thread entirely (third leg below).
        check(
            "SF8 the thinking step wears the thought mark on the under-logo line (thinking-icon re-pin, 2026-11-26)",
            NovaStepsView.stepIconResFor("model", "brain") == "ic_step_think"
        )
        check(
            "SF8 the synthetic phase step's own pair (brain/brain) resolves to the same thought mark",
            NovaStepsView.stepIconResFor("brain", "brain") == "ic_step_think"
        )
        check(
            "SF8 the thread form is unchanged: a brain/model step still renders nothing in the thread and its row still shows no icon",
            !NovaStepsView.stepShowsIcon("model", "brain") &&
                !NovaStepsView.stepRendersInThread("model") &&
                !NovaStepsView.stepRendersInThread("brain")
        )
        check(
            "SF8 the thought-mark drawable stands in the tree's resources in the step set's form (24dp vector)",
            File(treeRoot, "project/res/drawable/ic_step_think.xml").let {
                it.exists() && it.readText().contains("android:viewportWidth=\"24\"")
            }
        )
        brainStep?.done()
        settle(jobBrain)

        // SF8b: a job in its deciding phase — no step at
        // all, only its open thinking episode.
        val jobThink = create(thinkChat, "work out the plan")
        claimVisible(jobThink)
        NovaSteps.withOwner(jobThink.turnId) {
            NovaSteps.beginTurn(jobThink.turnId)
            NovaSteps.beginThinking()
        }
        check(
            "SF8 the job stands in its thinking phase (its episode is open)",
            NovaSteps.isThinkingPhase(jobThink.turnId)
        )
        val phaseStep = NovaChat.zoneThinkingStepFor(thinkChat)
        check(
            "SF8 the thinking feeder carries the episode job's phase, owned by that job",
            phaseStep != null && phaseStep.ownerKey == jobThink.turnId && phaseStep.type == "brain",
            "phase step = $phaseStep"
        )
        check(
            // EPISODE 39 RE-PIN (owner order, 2026-11-26 07:17
            // EST): the thinking line is the phase word ALONE
            // while the job thinks. The bubble item re-pin of
            // 2026-11-25 (the phase word and the job's own name
            // — "Thinking — work out the plan") is superseded:
            // the job's name was the turn's own ask, so the
            // pill wore his sentence as her headline, and for
            // a document-length message the entire text
            // (Episode 39, his screenshots). The composition
            // is NovaUnderLogo.thinkingLineFor, which takes no
            // text. Was: "Thinking — work out the plan" (the
            // 2026-11-25 form); before it, the bare "Thinking"
            // this re-pin returns to.
            "SF8 the zone line holds the phase word alone while the job thinks (Episode 39 re-pin, 2026-11-26)",
            zoneLineFull(thinkChat) == "Thinking",
            "zone line = '${zoneLineFull(thinkChat)}'"
        )

        // SF8c: a second job's real tool deed outranks the
        // first job's phase — the thinking tier stands
        // behind every tool read.
        val jobTool = create(thinkChat, "build the preview")
        claimVisible(jobTool)
        var toolStep: NovaSteps.Step? = null
        NovaSteps.withOwner(jobTool.turnId) {
            NovaSteps.beginTurn(jobTool.turnId)
            toolStep = NovaSteps.emit(
                "tool", "terminal", "make", "",
                doing = "Building the preview"
            )
        }
        check(
            "SF8 a running tool deed outranks a thinking phase (the full chain names the deed)",
            zoneLineFull(thinkChat) == "Building the preview",
            "zone line = '${zoneLineFull(thinkChat)}'"
        )
        toolStep?.done()
        settle(jobTool)

        // SF8d: phases hand over in claim order — the first
        // job still thinks; a third job thinks too; when
        // the first job's phase ends, the next job's phase
        // takes the line.
        val jobThink2 = create(thinkChat, "work out the second plan")
        claimVisible(jobThink2)
        NovaSteps.withOwner(jobThink2.turnId) {
            NovaSteps.beginTurn(jobThink2.turnId)
            NovaSteps.beginThinking()
        }
        check(
            "SF8 the first thinking job's phase holds the line ahead of the later job's",
            NovaChat.zoneThinkingStepFor(thinkChat)?.ownerKey == jobThink.turnId,
            "thinking feeder owner = ${NovaChat.zoneThinkingStepFor(thinkChat)?.ownerKey}"
        )
        NovaSteps.foldThinking(jobThink.turnId)
        settle(jobThink)
        check(
            // EPISODE 39 RE-PIN (owner order, 2026-11-26 07:17
            // EST; the handover leg, missed by this lane's
            // first re-pin pass and caught by its battery):
            // the handed-over line is the phase word ALONE, as
            // at the SF8 leg above — the leg's intent stands
            // (the feeder hands the line to the NEXT job's
            // phase when the first job's phase ends, proven by
            // the owner key); only the line's content changes,
            // because the name leg it carried was the turn's
            // own ask standing as her headline. Was: "Thinking
            // — work out the second plan" (the bubble item
            // re-pin, 2026-11-25 23:05 EST).
            "SF8 when the first job's phase ends the feeder hands the line to the next job's phase — the phase word alone (Episode 39 re-pin, 2026-11-26)",
            NovaChat.zoneThinkingStepFor(thinkChat)?.ownerKey == jobThink2.turnId &&
                zoneLineFull(thinkChat) == "Thinking",
            "thinking feeder owner = ${NovaChat.zoneThinkingStepFor(thinkChat)?.ownerKey}, line = '${zoneLineFull(thinkChat)}'"
        )
        NovaSteps.foldThinking(jobThink2.turnId)
        settle(jobThink2)

        // SF8e: the negative — no live work on the chat,
        // no phase feeds, no line.
        check(
            "SF8 negative: no live work, the thinking feeder returns null",
            NovaChat.zoneThinkingStepFor(thinkChat) == null
        )
        check(
            "SF8 negative: no live work, the zone line is empty",
            zoneLineFull(thinkChat) == ""
        )

        // SF8f: source pins for the thinking tier.
        val chatSrc8 = File(treeRoot, "project/src/com/nova/agent/NovaChat.kt").readText()
        val actSrc8 = File(treeRoot, "project/src/com/nova/agent/NovaMainActivity.kt").readText()
        check(
            "SF8 the thinking feeder reads the per-job records and the open episode, in registry order",
            chatSrc8.contains("fun zoneThinkingStepFor") &&
                chatSrc8.contains("NovaSteps.isThinkingPhase(turn.turnId)")
        )
        check(
            "SF8 the zone consults the thinking feeder behind the feeder and the steps() read",
            actSrc8.contains("NovaChat.zoneThinkingStepFor(zoneChatId)")
        )

        // ---------------- SF7: source pins ----------------
        val chatSrc = File(treeRoot, "project/src/com/nova/agent/NovaChat.kt").readText()
        val actSrc = File(treeRoot, "project/src/com/nova/agent/NovaMainActivity.kt").readText()
        check(
            "SF7 runTurn wraps the body in the turn's owner scope",
            chatSrc.contains("NovaSteps.withOwner(ctx.turnId)")
        )
        check(
            "SF7 the claim funnel takes the face for a work turn",
            chatSrc.contains("NovaSteps.activeOwnerKey = ctx.turnId")
        )
        check(
            "SF7 the feeder reads the per-job records in registry order",
            chatSrc.contains("fun zoneStepFor") &&
                chatSrc.contains("NovaTurnRegistry.runningTurnsFor(chatId)") &&
                chatSrc.contains("NovaSteps.steps(turn.turnId)")
        )
        check(
            "SF7 the zone consults the feeder with the steps() read standing behind it",
            actSrc.contains("NovaChat.zoneStepFor") &&
                actSrc.contains("NovaSteps.steps().lastOrNull")
        )

        // Restore the shipped read state.
        NovaSteps.activeOwnerKey = null
        NovaSteps.uiRunningKeys = emptySet()
        NovaSteps.uiOwnerKey = null

        println("STEPS FEED FIXTURE: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
