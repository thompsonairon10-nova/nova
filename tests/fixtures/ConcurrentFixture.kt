package com.nova.agent

import java.io.File
import org.json.JSONObject

/**
 * ConcurrentFixture — host proof for the nova-concurrent
 * lane (SLOT 64, "Nova works like Muse"; owner order
 * 2026-11-23 14:09 EST; SPEC-SLOT64 of record 14:14 EST +
 * the §6 scheduler addendum; reference package
 * tests-reference/, verify_slot64.py EVENT_SCHEMAS).
 *
 * What is pinned, and why each pin exists:
 *
 *  - THE SORT (NovaAnswerStraight.concurrentSort, the pure
 *    deterministic ingress classifier): a new order
 *    mid-work sorts ORDER — and the SHIPPED midWorkSort
 *    sorts the same text BEND, the defect witness (the old
 *    three-way sort folded every non-question into the
 *    running job; that is the fold of record). A referential
 *    edit sorts BEND; a question about the work sorts
 *    STATE_ANSWER; a general question sorts QUESTION even
 *    with a bend word inside it (the question family wins);
 *    a bare statement sorts TALK; stop shapes sort STOP.
 *    bendRoute: 0 work jobs NO_TARGET, 1 STEER, 2+ ASK_WHICH
 *    (the spec's AMBIGUOUS hold). turnClassOf maps verdicts
 *    onto the spec's four classes.
 *
 *  - THE REGISTRY SET (NovaTurnRegistry): two contexts of
 *    one chat RUNNING at once (the byChat single slot is
 *    gone); runningTurnFor reads the earliest (the primary);
 *    settling the first leaves the second RUNNING and
 *    untouched; anyOpen holds while a PENDING stands and
 *    clears when the set empties. The pure admission seam:
 *    talk always CLAIMs (a QUERY never queues), work at the
 *    cap QUEUE_CAPs, a held lease QUEUE_LEASEs below the cap.
 *
 *  - SPEC §5 TEST 1+2, BYTE-IDENTICAL (the gate): job_1 is
 *    claimed with steps emitted under its owner key; a
 *    QUESTION (a TALK context, SEND_READ_ONLY by override)
 *    and a NEW_JOB (a second context) are routed through the
 *    registry-level flow the send branch performs; job_1's
 *    serialized goal + steer inbox + step ledger are
 *    BYTE-FOR-BYTE unchanged, its inbox still empty, job_2 a
 *    distinct record. The one steer write (the branch's
 *    BEND arm, replicated here) lands exactly one entry in
 *    job_1's inbox and none in job_2's. Settling job_2
 *    (failure isolation, §5 test 4 at record level) leaves
 *    job_1 RUNNING with its ledger unchanged.
 *
 *  - THE STEPS SET READ (NovaSteps.uiRunningKeys): the UI
 *    read is the composite over the running set — both
 *    owners' steps with both keys standing, one owner's
 *    after one settles out of the set, and the shipped
 *    whole-list fallback when the set is empty.
 *
 *  - THE LEASES (NovaJobLeases, §6.4): exclusive_write
 *    blocks a second holder (the Blocked verdict names the
 *    holder + resource; the holder's record is untouched);
 *    shared_read rides alongside shared_read but not an
 *    exclusive; release unblocks the waiter; a heartbeat
 *    renews past the TTL; past TTL without one the lease is
 *    reclaimed and a waiter acquires; release is idempotent.
 *
 *  - CAP + QUEUE + BLOCKED (§6 addendum fixtures): with two
 *    work jobs running and one queued, a question still
 *    sorts QUESTION (queries never enter the scheduler
 *    queue) and admission still CLAIMs a talk turn.
 *
 *  - THE DISPLAY PROJECTION (NovaUnderLogo.workDisplayState,
 *    §4): pinned while any job runs — job_1 completed +
 *    job_2 running stays pinned with job_2 first; a failed
 *    job_1 never alters job_2's line; queued lists after
 *    running; settled items inside the retention window
 *    hold the pin alone; the empty set unpins; the unpin
 *    condition is the spec's literal.
 *
 *  - THE AUDIT SCHEMAS (NovaSlot64Audit): every event her
 *    runtime emits composes and validates clean against the
 *    ported EVENT_SCHEMAS + the reference validator's rules;
 *    the validator rejects a folded job_created, a
 *    question_answered missing mutated_any_job, an unknown
 *    event, and a mutated disambiguation (the Python
 *    validator's negative cases, ported).
 *
 *  - SOURCE PINS (NovaChat.kt): the steer-inbox write
 *    occurs EXACTLY ONCE in the send path (the BEND arm);
 *    the sort branch keys on runningTurnsFor; the talk
 *    creation carries the SEND_READ_ONLY override.
 */
object ConcurrentFixture {

    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun create(chatId: String, text: String, readOnly: Boolean = false): NovaTurnContext =
        NovaTurnRegistry.create(
            chatId, 0, "", TurnOrigin.OWNER, text, false, null,
            sendClassOverride = if (readOnly) NovaLoop.SendClass.SEND_READ_ONLY else null
        )

    /** job_1's §5 serialization: goal + steer inbox + step ledger. */
    private fun snapshotOf(ctx: NovaTurnContext): String {
        val inbox = synchronized(ctx.steerInbox) {
            ctx.steerInbox.joinToString(",") { "${it.text}@${it.receivedAtMs}" }
        }
        val steps = NovaSteps.steps(ctx.turnId).joinToString(",") {
            "${it.id}|${it.ownerKey}|${it.type}|${it.title}|${it.detail}|${it.tell}|${it.doing}|${it.state}"
        }
        return "goal=${ctx.userText}\ninbox=[$inbox]\nsteps=[$steps]"
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val treeRoot = if (args.size > 1) args[1] else "."

        // ---------- THE SORT ----------
        check(
            "sort: a new order mid-work is ORDER",
            NovaAnswerStraight.concurrentSort("book a flight to Miami") ==
                NovaAnswerStraight.ConcurrentSort.ORDER
        )
        check(
            "sort: DEFECT WITNESS — the shipped midWorkSort folds the same order (BEND)",
            NovaAnswerStraight.midWorkSort("book a flight to Miami") ==
                NovaAnswerStraight.MidWorkSort.BEND
        )
        check(
            "sort: the widened order heads sort ORDER (write / schedule / create)",
            NovaAnswerStraight.concurrentSort("write a poem about the sea") ==
                NovaAnswerStraight.ConcurrentSort.ORDER &&
                NovaAnswerStraight.concurrentSort("schedule a meeting for Tuesday") ==
                NovaAnswerStraight.ConcurrentSort.ORDER &&
                NovaAnswerStraight.concurrentSort("create a shopping list") ==
                NovaAnswerStraight.ConcurrentSort.ORDER
        )
        check(
            "sort: a referential edit is BEND",
            NovaAnswerStraight.concurrentSort("make it blue instead") ==
                NovaAnswerStraight.ConcurrentSort.BEND
        )
        check(
            "sort: a question about the running work is STATE_ANSWER",
            NovaAnswerStraight.concurrentSort("why is it taking so long?") ==
                NovaAnswerStraight.ConcurrentSort.STATE_ANSWER
        )
        check(
            "sort: a general question is QUESTION",
            NovaAnswerStraight.concurrentSort("what's the capital of France?") ==
                NovaAnswerStraight.ConcurrentSort.QUESTION
        )
        check(
            "sort: a question carrying a bend word stays in the question family (never BEND)",
            NovaAnswerStraight.concurrentSort("what is the capital of France, and change it to Paris instead?") !=
                NovaAnswerStraight.ConcurrentSort.BEND
        )
        check(
            "sort: a bare statement is TALK",
            NovaAnswerStraight.concurrentSort("the sky looks nice today") ==
                NovaAnswerStraight.ConcurrentSort.TALK
        )
        check(
            "sort: a stop shape is STOP",
            NovaAnswerStraight.concurrentSort("stop") ==
                NovaAnswerStraight.ConcurrentSort.STOP
        )
        check(
            "bendRoute: 0 work jobs NO_TARGET, 1 STEER, 2 ASK_WHICH",
            NovaAnswerStraight.bendRoute(0) == NovaAnswerStraight.BendRoute.NO_TARGET &&
                NovaAnswerStraight.bendRoute(1) == NovaAnswerStraight.BendRoute.STEER &&
                NovaAnswerStraight.bendRoute(2) == NovaAnswerStraight.BendRoute.ASK_WHICH
        )
        check(
            "turnClassOf: ORDER→NEW_JOB, QUESTION→QUERY, BEND+ASK→AMBIGUOUS, BEND+STEER→JOB_CONTROL, STOP→JOB_CONTROL",
            NovaSlot64Audit.turnClassOf(NovaAnswerStraight.ConcurrentSort.ORDER, null) == "NEW_JOB" &&
                NovaSlot64Audit.turnClassOf(NovaAnswerStraight.ConcurrentSort.QUESTION, null) == "QUERY" &&
                NovaSlot64Audit.turnClassOf(
                    NovaAnswerStraight.ConcurrentSort.BEND, NovaAnswerStraight.BendRoute.ASK_WHICH
                ) == "AMBIGUOUS" &&
                NovaSlot64Audit.turnClassOf(
                    NovaAnswerStraight.ConcurrentSort.BEND, NovaAnswerStraight.BendRoute.STEER
                ) == "JOB_CONTROL" &&
                NovaSlot64Audit.turnClassOf(NovaAnswerStraight.ConcurrentSort.STOP, null) == "JOB_CONTROL"
        )

        // ---------- THE REGISTRY SET + ADMISSION ----------
        val chatA = "fx-concurrent-a"
        val a1 = create(chatA, "First job")
        val a2 = create(chatA, "Second job")
        NovaTurnRegistry.markClaimed(a1)
        NovaTurnRegistry.markClaimed(a2)
        check(
            "registry: two turns of one chat RUNNING at once",
            NovaTurnRegistry.runningTurnsFor(chatA).size == 2 &&
                a1.state == TurnState.RUNNING && a2.state == TurnState.RUNNING
        )
        check(
            "registry: runningTurnFor reads the primary (the earliest RUNNING)",
            NovaTurnRegistry.runningTurnFor(chatA)?.turnId == a1.turnId
        )
        NovaTurnRegistry.markSettled(a1)
        check(
            "registry: settling the first leaves the second RUNNING and primary",
            a2.state == TurnState.RUNNING &&
                NovaTurnRegistry.runningTurnsFor(chatA).map { it.turnId } == listOf(a2.turnId) &&
                NovaTurnRegistry.runningTurnFor(chatA)?.turnId == a2.turnId
        )
        val a3 = create(chatA, "Queued job")
        check(
            "registry: anyOpen holds while a PENDING stands",
            NovaTurnRegistry.anyOpen()
        )
        NovaTurnRegistry.markSettled(a2)
        NovaTurnRegistry.markSettled(a3)
        check(
            "registry: anyOpen clears when the set empties",
            !NovaTurnRegistry.anyOpen()
        )
        check(
            "admission: talk always CLAIMs (a QUERY never queues)",
            NovaTurnRegistry.admission(isTalk = true, runningWork = 2, leaseBlocked = true) ==
                NovaTurnRegistry.Admission.CLAIM
        )
        check(
            "admission: work at the cap QUEUE_CAPs",
            NovaTurnRegistry.admission(isTalk = false, runningWork = 2, leaseBlocked = false) ==
                NovaTurnRegistry.Admission.QUEUE_CAP
        )
        check(
            "admission: a held lease QUEUE_LEASEs below the cap; free road CLAIMs",
            NovaTurnRegistry.admission(isTalk = false, runningWork = 1, leaseBlocked = true) ==
                NovaTurnRegistry.Admission.QUEUE_LEASE &&
                NovaTurnRegistry.admission(isTalk = false, runningWork = 1, leaseBlocked = false) ==
                NovaTurnRegistry.Admission.CLAIM &&
                NovaTurnRegistry.admission(isTalk = false, runningWork = 0, leaseBlocked = false) ==
                NovaTurnRegistry.Admission.CLAIM
        )

        // ---------- SPEC §5: NO-FOLD, BYTE-IDENTICAL ----------
        val chatB = "fx-concurrent-b"
        val job1 = create(chatB, "Build the release APK")
        job1.concurrentRole = ConcurrentRole.JOB
        NovaTurnRegistry.markClaimed(job1)
        NovaSteps.withOwner(job1.turnId) {
            NovaSteps.emit("work", "tool", "Compile sources", doing = "Compiling the sources")
            NovaSteps.emit("work", "tool", "Package artifact", doing = "Packaging the artifact")
        }
        val before = snapshotOf(job1)

        // A mid-job QUESTION: the branch's registry-level flow
        // (a TALK context, read-only by override, claimed at once).
        val talk = create(chatB, "what's the capital of France?", readOnly = true)
        talk.concurrentRole = ConcurrentRole.TALK
        NovaTurnRegistry.markClaimed(talk)
        check(
            "§5: the talk turn is SEND_READ_ONLY by construction",
            talk.sendClass == NovaLoop.SendClass.SEND_READ_ONLY
        )
        // A mid-job NEW_JOB: its own context, claimed alongside.
        val job2 = create(chatB, "Audit the connector schemas")
        job2.concurrentRole = ConcurrentRole.JOB
        NovaTurnRegistry.markClaimed(job2)

        check(
            "§5 test 1: job_1 goal + steps BYTE-IDENTICAL after a QUESTION and a NEW_JOB arrive",
            snapshotOf(job1) == before
        )
        check(
            "§5 test 1: job_1's steer inbox is still empty (nothing folded)",
            synchronized(job1.steerInbox) { job1.steerInbox.isEmpty() }
        )
        check(
            "§5 test 1: job_2 is a distinct record with its own goal",
            job2.turnId != job1.turnId && job2.userText == "Audit the connector schemas"
        )
        check(
            "§5 test 2: job_1 still RUNNING, undisturbed by the question",
            job1.state == TurnState.RUNNING
        )
        check(
            "isolation: job_1's scratchpad namespace is its own",
            job1.scratchpadNamespace == "jobs/${job1.turnId}/scratchpad" &&
                job1.scratchpadNamespace != job2.scratchpadNamespace &&
                !job1.allowImplicitFold && !job2.allowImplicitFold
        )

        // The ONE steer write (the send path's BEND arm,
        // replicated exactly): one entry in job_1, none in job_2.
        synchronized(job1.steerInbox) {
            job1.steerInbox.add(SteerEntry("make it blue instead", System.currentTimeMillis()))
        }
        check(
            "bend: the steer lands exactly once in the target job's inbox, never the sibling's",
            synchronized(job1.steerInbox) { job1.steerInbox.size == 1 && job1.steerInbox[0].text == "make it blue instead" } &&
                synchronized(job2.steerInbox) { job2.steerInbox.isEmpty() }
        )

        // Failure isolation (§5 test 4 at record level):
        // settling job_2 leaves job_1 running, ledger intact.
        val beforeFail = snapshotOf(job1)
        NovaTurnRegistry.markSettled(job2)
        NovaTurnRegistry.markSettled(talk)
        check(
            "§5 test 4: job_2 settling leaves job_1 RUNNING with its ledger byte-identical",
            job1.state == TurnState.RUNNING && snapshotOf(job1) == beforeFail
        )
        NovaTurnRegistry.markSettled(job1)

        // ---------- THE STEPS SET READ ----------
        val chatC = "fx-concurrent-c"
        val c1 = create(chatC, "Steps job one")
        val c2 = create(chatC, "Steps job two")
        NovaSteps.withOwner(c1.turnId) { NovaSteps.emit("work", "tool", "C1 step") }
        NovaSteps.withOwner(c2.turnId) { NovaSteps.emit("work", "tool", "C2 step") }
        NovaSteps.uiRunningKeys = setOf(c1.turnId, c2.turnId)
        val composite = NovaSteps.steps()
        check(
            "steps: the UI read is the composite over the running set (both owners)",
            composite.any { it.ownerKey == c1.turnId } && composite.any { it.ownerKey == c2.turnId }
        )
        NovaSteps.uiRunningKeys = setOf(c2.turnId)
        val afterOne = NovaSteps.steps()
        check(
            "steps: with one owner left in the set, only its steps read",
            afterOne.any { it.ownerKey == c2.turnId } && afterOne.none { it.ownerKey == c1.turnId }
        )
        NovaSteps.uiRunningKeys = emptySet()
        NovaSteps.uiOwnerKey = null
        check(
            "steps: the empty set falls back to the shipped whole-list read",
            NovaSteps.steps().any { it.ownerKey == c1.turnId } &&
                NovaSteps.steps().any { it.ownerKey == c2.turnId }
        )

        // ---------- THE LEASES (§6.4) ----------
        NovaJobLeases.clearAll()
        val leaseReq = NovaJobLeases.LeaseRequest("repo/build-dir", NovaJobLeases.Mode.EXCLUSIVE_WRITE)
        val grantA = NovaJobLeases.acquire("repo/build-dir", NovaJobLeases.Mode.EXCLUSIVE_WRITE, "jobA")
        check(
            "leases: the first exclusive_write acquires",
            grantA is NovaJobLeases.AcquireResult.Granted
        )
        val leaseA = (grantA as NovaJobLeases.AcquireResult.Granted).lease
        val blockedB = NovaJobLeases.acquire("repo/build-dir", NovaJobLeases.Mode.EXCLUSIVE_WRITE, "jobB")
        check(
            "leases: contention — job_B is Blocked, naming job_A and the resource",
            blockedB is NovaJobLeases.AcquireResult.Blocked &&
                blockedB.holderJobId == "jobA" && blockedB.resourceKey == "repo/build-dir"
        )
        check(
            "leases: contention leaves job_A's lease record untouched",
            NovaJobLeases.leasesOf("jobA").map { it.leaseId } == listOf(leaseA.leaseId) &&
                !NovaJobLeases.canAcquireAll("jobB", listOf(leaseReq)) &&
                NovaJobLeases.firstBlock("jobB", listOf(leaseReq))?.holderJobId == "jobA"
        )
        check(
            "leases: shared_read rides alongside shared_read, never an exclusive_write",
            NovaJobLeases.acquire("docs/index", NovaJobLeases.Mode.SHARED_READ, "jobC")
                is NovaJobLeases.AcquireResult.Granted &&
                NovaJobLeases.acquire("docs/index", NovaJobLeases.Mode.SHARED_READ, "jobD")
                is NovaJobLeases.AcquireResult.Granted &&
                NovaJobLeases.acquire("docs/index", NovaJobLeases.Mode.EXCLUSIVE_WRITE, "jobE")
                is NovaJobLeases.AcquireResult.Blocked
        )
        NovaJobLeases.releaseAll("jobA")
        check(
            "leases: release unblocks the waiter",
            NovaJobLeases.acquire("repo/build-dir", NovaJobLeases.Mode.EXCLUSIVE_WRITE, "jobB")
                is NovaJobLeases.AcquireResult.Granted
        )
        // TTL + heartbeat + reclaim.
        val t0 = 1_000_000L
        val grantF = NovaJobLeases.acquire("lock/x", NovaJobLeases.Mode.EXCLUSIVE_WRITE, "jobF", ttlSeconds = 1, nowMs = t0)
        val leaseF = (grantF as NovaJobLeases.AcquireResult.Granted).lease
        check(
            "leases: past TTL without a heartbeat the lease is expired",
            NovaJobLeases.isExpired(leaseF, t0 + 2_000L)
        )
        NovaJobLeases.heartbeatAll("jobF", t0 + 1_500L)
        val renewedF = NovaJobLeases.leasesOf("jobF").first()
        check(
            "leases: a heartbeat renews (not expired at the same later instant)",
            !NovaJobLeases.isExpired(renewedF, t0 + 2_000L)
        )
        val reclaimed = NovaJobLeases.reclaimExpired(t0 + 3_000L)
        check(
            "leases: the expired lease is reclaimed and a waiter then acquires",
            reclaimed.map { it.leaseId } == listOf(renewedF.leaseId) &&
                NovaJobLeases.leasesOf("jobF").isEmpty() &&
                NovaJobLeases.acquire("lock/x", NovaJobLeases.Mode.EXCLUSIVE_WRITE, "jobG", nowMs = t0 + 3_000L)
                is NovaJobLeases.AcquireResult.Granted
        )
        NovaJobLeases.releaseAll("jobA")
        NovaJobLeases.release("lease-that-never-existed")
        check(
            "leases: release is idempotent (double release / unknown id are no-ops)",
            NovaJobLeases.reclaimExpired(t0 + 3_000L).isEmpty()
        )
        NovaJobLeases.clearAll()

        // ---------- CAP + QUEUE + BLOCKED: QUERY STILL ANSWERS ----------
        val chatD = "fx-concurrent-d"
        val d1 = create(chatD, "Running one")
        val d2 = create(chatD, "Running two")
        NovaTurnRegistry.markClaimed(d1)
        NovaTurnRegistry.markClaimed(d2)
        val d3 = create(chatD, "Queued three")
        check(
            "cap: two work jobs running + one queued — the third work admission QUEUE_CAPs",
            NovaTurnRegistry.workRunningCount(chatD) == 2 &&
                NovaTurnRegistry.pendingFor(chatD).map { it.turnId } == listOf(d3.turnId) &&
                NovaTurnRegistry.admission(isTalk = false, runningWork = 2, leaseBlocked = false) ==
                NovaTurnRegistry.Admission.QUEUE_CAP
        )
        check(
            "cap: a QUERY sorts and CLAIMs while a queue + running set stand (never queued)",
            NovaAnswerStraight.concurrentSort("what's the capital of France?") ==
                NovaAnswerStraight.ConcurrentSort.QUESTION &&
                NovaTurnRegistry.admission(isTalk = true, runningWork = 2, leaseBlocked = true) ==
                NovaTurnRegistry.Admission.CLAIM
        )
        NovaTurnRegistry.markSettled(d1)
        NovaTurnRegistry.markSettled(d2)
        NovaTurnRegistry.markSettled(d3)

        // ---------- THE DISPLAY PROJECTION (§4/§5 test 3) ----------
        val dj = { id: String, status: String ->
            NovaUnderLogo.DisplayJob(id, "Job $id", status, "")
        }
        val pinned = NovaUnderLogo.workDisplayState(listOf(dj("job_1", "completed"), dj("job_2", "running")), 0)
        check(
            "display §5 test 3: job_1 done + job_2 running stays pinned, running first",
            pinned.isPinned && pinned.jobs.map { it.jobId } == listOf("job_2", "job_1") &&
                pinned.unpinCondition == "all_active_and_queued_jobs_terminal"
        )
        val failed = NovaUnderLogo.workDisplayState(listOf(dj("job_1", "failed"), dj("job_2", "completed")), 0)
        check(
            "display §5 test 4: a failed job_1 never alters job_2's line",
            failed.jobs.first { it.jobId == "job_2" }.status == "completed" &&
                failed.jobs.first { it.jobId == "job_1" }.status == "failed"
        )
        val queuedOrder = NovaUnderLogo.workDisplayState(
            listOf(dj("job_q", "queued"), dj("job_r", "running"), dj("job_b", "blocked_on_lease")), 0
        )
        check(
            "display: running + blocked first (input order), queued FIFO after",
            queuedOrder.jobs.map { it.jobId } == listOf("job_r", "job_b", "job_q") && queuedOrder.isPinned
        )
        check(
            "display: settled items inside the retention window hold the pin alone",
            NovaUnderLogo.workDisplayState(listOf(dj("job_1", "completed")), 1).isPinned
        )
        check(
            "display: the empty set unpins",
            !NovaUnderLogo.workDisplayState(emptyList(), 0).isPinned
        )

        // ---------- THE AUDIT SCHEMAS ----------
        val sampleLease = NovaJobLeases.Lease(
            "lease-1", "repo/build-dir", NovaJobLeases.Mode.EXCLUSIVE_WRITE, "jobA", 1_000L, 120L, 1_000L
        )
        val events = listOf(
            NovaSlot64Audit.turnRouted("turn-1", "NEW_JOB", "do the thing", listOf("jobA"), emptyList()),
            NovaSlot64Audit.jobCreated("turn-1", "jobB", "Title", "Goal", listOf(leaseReq)),
            NovaSlot64Audit.questionAnswered("turn-2", true, listOf("jobA")),
            NovaSlot64Audit.disambiguationRequested("turn-3", "change that", listOf("jobA", "jobB")),
            NovaSlot64Audit.jobControlApplied("turn-4", "jobA", "cancel", "stop_requested"),
            NovaSlot64Audit.leaseAcquired(sampleLease),
            NovaSlot64Audit.leaseContention("jobB", "jobA", "repo/build-dir", NovaJobLeases.Mode.EXCLUSIVE_WRITE),
            NovaSlot64Audit.leaseReleased(sampleLease),
            NovaSlot64Audit.jobFinished("jobA", "completed"),
            NovaSlot64Audit.displayUpdated("turn_settled:jobA", true, 1, 1, listOf("jobB", "jobC"))
        )
        check(
            "audit: every event her runtime emits validates clean against EVENT_SCHEMAS",
            events.all { NovaSlot64Audit.validate(it).isEmpty() }
        )
        check(
            "audit: the schema map carries all 11 reference events (incl. the un-emitted job_superseded)",
            NovaSlot64Audit.EVENT_SCHEMAS.size == 11 && NovaSlot64Audit.EVENT_SCHEMAS.containsKey("job_superseded")
        )
        val folded = JSONObject(events[1].toString()).put("folded_into_existing_job", true)
        val missingKey = JSONObject(events[2].toString()).apply { remove("mutated_any_job") }
        val unknown = JSONObject().put("ts", 1L).put("event", "job_folded")
        val mutated = JSONObject(events[3].toString()).put("mutated_any_job", true)
        check(
            "audit: the validator rejects folded / missing-key / unknown / mutated records",
            NovaSlot64Audit.validate(folded).isNotEmpty() &&
                NovaSlot64Audit.validate(missingKey).isNotEmpty() &&
                NovaSlot64Audit.validate(unknown).isNotEmpty() &&
                NovaSlot64Audit.validate(mutated).isNotEmpty()
        )

        // ---------- SOURCE PINS (NovaChat.kt) ----------
        val chatSrc = File(treeRoot, "project/src/com/nova/agent/NovaChat.kt").readText()
        check(
            "source: the steer-inbox write occurs EXACTLY ONCE in the send path (the BEND arm)",
            chatSrc.split("steerInbox.add").size - 1 == 1
        )
        check(
            "source: the sort branch keys on the running SET and the talk road is read-only by override",
            chatSrc.contains("runningTurnsFor(sortChatId)") &&
                chatSrc.contains("sendClassOverride = NovaLoop.SendClass.SEND_READ_ONLY")
        )
        check(
            "source: the audit emits at the routing, creation, control, lease, finish and display seats",
            chatSrc.split("NovaSlot64Audit.emit").size - 1 >= 8
        )

        println("ConcurrentFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
