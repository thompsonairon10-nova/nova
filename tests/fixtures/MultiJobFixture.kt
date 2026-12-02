package com.nova.agent

import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.json.JSONArray

/**
 * MultiJobFixture — host proof for the multi-job lane
 * (owner order 2026-11-24 23:45 EST: several jobs truly
 * running at the same time, each with its own step line
 * and record; the cleanup build stays pure slimming, this
 * set lands in the next two builds).
 *
 * The registry-level flow mirrors NovaChat's branches the
 * way ConcurrentFixture's does (the send sort's claim
 * roads, admit(), the settle funnel) — but the job bodies
 * run on REAL threads, latch-synchronised, so simultaneity
 * is proven, not asserted: two bodies must be inside at
 * the same time or the rendezvous never trips.
 *
 * What is pinned:
 *
 *  MJ0 THE CAPS: the process-wide work bound stands at 3
 *      (MAX_CONCURRENT_WORK_GLOBAL); the admission seam's
 *      global leg QUEUE_CAPs at it and CLAIMs below it;
 *      the shipped default form (no global count passed)
 *      keeps its per-chat meaning exactly; talk CLAIMs at
 *      a full cap.
 *  MJ1 TRUE CONCURRENCY + PER-JOB RECORDS: two jobs on one
 *      chat run simultaneously (rendezvous), both finish;
 *      each job's step ledger holds only its own steps;
 *      each job's live diffs stand in its own registry
 *      mid-run and consume into only its own settle rider
 *      (Episode 15, per job). (Freeze 2 legs, landed vc165.)
 *  MJ2 CAP + QUEUE + DRAIN: with 3 work jobs running
 *      across 3 chats, a fourth work job QUEUE_CAPs — its
 *      record says so (queueReason "cap", status word
 *      "queued", place 1 in the global queue). When a
 *      running job settles, the drain candidate is that
 *      queued job; it claims, runs on its own thread and
 *      finishes, while the other two jobs run untouched.
 *  MJ3 THE SKIP RULE: a lease-blocked head of the global
 *      queue is skipped by the drain for a later runnable
 *      job (skipped, never failed, never folded), keeps
 *      place 1 with queueReason "lease" + blockedOnLease
 *      named, and becomes the drain's pick when its lease
 *      frees.
 *  MJ4 HARNESS ISOLATION: the loop harness is keyed by
 *      job — job B beginning its run does not reset job
 *      A's singed combination; A's second wall hit parks
 *      A only; B's identical first hit is a singe, not a
 *      park; A's endRun retires A's state only.
 *  MJ5 FAILURE ISOLATION: one job is force-stopped and
 *      settles mid-run; the sibling job's state, step
 *      ledger and harness state are byte-identical across
 *      the failure, and it runs on to its own finish.
 *  MJ6 GUARD ATTRIBUTION: a watchdog-guard stop attempted
 *      by one job is written to the watchdog log naming
 *      that job (job=<turnId>); another job's permitted
 *      call on the sanctioned road flows untouched.
 *  MJ7 SOURCE PINS: NovaChat keys the harness by turnId
 *      at every seam and ends the run at the settle
 *      funnel; the scheduler drain is the one drain on
 *      both drain roads; NovaLiveDiff keeps per-owner
 *      state. (Freeze 2 pin, landed vc165.)
 *  MJ8 DELIVERY SLOT (Freeze 1's contamination fix 1):
 *      NovaDeliver's pending slots carry the producing
 *      turn's id — a sibling job's keyed take reads nulls
 *      and the slot stands; the producing job's own take
 *      hands the pair over, exactly once.
 *  MJ9 PER-JOB EVIDENCE (Freeze 1's contamination fix 2):
 *      NovaSteps.turnEvidence(ownerKey) reads only that
 *      job's own completed steps — never a sibling's —
 *      while the whole-list form still reads all; the
 *      settle-seam reviewers are wired to the keyed form.
 *
 * Usage: MultiJobFixture <tempdir> <treeRoot>
 */
object MultiJobFixture {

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

    private fun create(chatId: String, text: String, role: ConcurrentRole): NovaTurnContext {
        // The live generation + scope, the way NovaChat's own
        // creations pass them — a context minted with stale
        // values settles as DROPPED_BY_SWITCH, not SETTLED.
        val ctx = NovaTurnRegistry.create(
            chatId, NovaChat.accountGeneration(), NovaStore.accountScope,
            TurnOrigin.OWNER, text, false, null
        )
        ctx.concurrentRole = role
        return ctx
    }

    /** NovaChat.admit, replicated at registry level (the
     *  same verdict + record stamping the branch performs):
     *  reclaim is a no-op here (no expired leases stand in
     *  this fixture's roads), the verdict is the pure seam
     *  over the live counts, CLAIM acquires declared
     *  leases onto the context. */
    private fun admitSim(ctx: NovaTurnContext): NovaTurnRegistry.Admission {
        val block = if (ctx.declaredLeases.isEmpty()) null
            else NovaJobLeases.firstBlock(ctx.turnId, ctx.declaredLeases)
        val verdict = NovaTurnRegistry.admission(
            ctx.concurrentRole == ConcurrentRole.TALK,
            NovaTurnRegistry.workRunningCount(ctx.chatId),
            block != null,
            NovaTurnRegistry.workRunningCountGlobal()
        )
        when (verdict) {
            NovaTurnRegistry.Admission.CLAIM -> {
                ctx.blockedOnLease = null
                ctx.queueReason = ""
                for (req in ctx.declaredLeases) {
                    val r = NovaJobLeases.acquire(req.resourceKey, req.mode, ctx.turnId, req.ttlSeconds)
                    if (r is NovaJobLeases.AcquireResult.Granted &&
                        r.lease.leaseId !in ctx.heldLeaseIds
                    ) {
                        ctx.heldLeaseIds.add(r.lease.leaseId)
                    }
                }
            }
            NovaTurnRegistry.Admission.QUEUE_LEASE -> {
                ctx.queueReason = "lease"
                ctx.blockedOnLease = block?.resourceKey
            }
            NovaTurnRegistry.Admission.QUEUE_CAP -> {
                ctx.queueReason = "cap"
                ctx.blockedOnLease = null
            }
        }
        return verdict
    }

    private fun leaseBlocked(ctx: NovaTurnContext): Boolean =
        ctx.declaredLeases.isNotEmpty() &&
            NovaJobLeases.firstBlock(ctx.turnId, ctx.declaredLeases) != null

    /** A job running on its own thread, the way runTurn
     *  does: claim at the body head, the body under the
     *  job's owner scope, settle at the end — the settle
     *  funnel's registry + lease legs replicated. */
    private class SimJob(
        val ctx: NovaTurnContext,
        val body: (NovaTurnContext) -> Unit
    ) {
        @Volatile var finished = false
        @Volatile var error: Throwable? = null
        val thread = Thread {
            try {
                NovaTurnRegistry.markClaimed(ctx)
                NovaSteps.withOwner(ctx.turnId) { body(ctx) }
            } catch (t: Throwable) {
                error = t
            } finally {
                try { NovaJobLeases.releaseAll(ctx.turnId) } catch (t: Throwable) { }
                try { NovaTurnRegistry.markSettled(ctx) } catch (t: Throwable) { }
                finished = true
            }
        }
        fun start() = thread.start()
        fun join(ms: Long = 30000) = thread.join(ms)
    }

    private fun stepsSer(ctx: NovaTurnContext): String =
        NovaSteps.steps(ctx.turnId).joinToString(",") {
            "${it.id}|${it.ownerKey}|${it.type}|${it.title}|${it.detail}|${it.state}"
        }

    @JvmStatic
    fun main(args: Array<String>) {
        val treeRoot = File(args[1])
        NovaStore.initForAccount(File(args[0]), "multijob-fixture")

        // ---------------- MJ0: the caps ----------------
        check("MJ0 the process-wide work bound stands at 3",
            NovaTurnRegistry.MAX_CONCURRENT_WORK_GLOBAL == 3)
        check("MJ0 admission QUEUE_CAPs at the global bound",
            NovaTurnRegistry.admission(false, 0, false, 3) ==
                NovaTurnRegistry.Admission.QUEUE_CAP)
        check("MJ0 admission CLAIMs below the global bound",
            NovaTurnRegistry.admission(false, 0, false, 2) ==
                NovaTurnRegistry.Admission.CLAIM)
        check("MJ0 the shipped default form keeps its per-chat meaning",
            NovaTurnRegistry.admission(false, 1, false) ==
                NovaTurnRegistry.Admission.CLAIM &&
                NovaTurnRegistry.admission(false, 2, false) ==
                NovaTurnRegistry.Admission.QUEUE_CAP)
        check("MJ0 talk CLAIMs at a full global cap",
            NovaTurnRegistry.admission(true, 2, true, 3) ==
                NovaTurnRegistry.Admission.CLAIM)

        // ---------------- MJ1: true concurrency + per-job records ----------------
        val j1 = create("mj-chat-1", "build the first thing", ConcurrentRole.JOB)
        val j2 = create("mj-chat-1", "build the second thing", ConcurrentRole.JOB)
        check("MJ1 both jobs CLAIM under the caps",
            admitSim(j1) == NovaTurnRegistry.Admission.CLAIM &&
                admitSim(j2) == NovaTurnRegistry.Admission.CLAIM)
        NovaLoopHarness.beginRun(j1.turnId)
        NovaLoopHarness.beginRun(j2.turnId)
        val rendezvous = CountDownLatch(2)
        val hold = CountDownLatch(1)
        val met = java.util.concurrent.atomic.AtomicInteger(0)
        val rider1 = arrayOfNulls<JSONArray>(1)
        val rider2 = arrayOfNulls<JSONArray>(1)
        val body = { ctx: NovaTurnContext, tag: String, file: String, rider: Array<JSONArray?> ->
            NovaSteps.emit("work", "tool", "step one of $tag", detail = "detail-$tag")
            NovaLiveDiff.offerEdit(file, "val v = 1\n", "val v = 2\n")
            rendezvous.countDown()
            if (rendezvous.await(15, TimeUnit.SECONDS)) met.incrementAndGet()
            hold.await(15, TimeUnit.SECONDS)
            NovaSteps.emit("work", "tool", "step two of $tag", detail = "detail-$tag")
            rider[0] = NovaLiveDiff.consumeForSettle()
            Unit
        }
        val s1 = SimJob(j1) { c -> body(c, "job-one", "src/One.kt", rider1) }
        val s2 = SimJob(j2) { c -> body(c, "job-two", "src/Two.kt", rider2) }
        s1.start(); s2.start()
        // Both bodies block on `hold` after the rendezvous:
        // wait until both are inside (running set reads 2).
        val deadline = System.currentTimeMillis() + 15000
        while (NovaTurnRegistry.workRunningCountGlobal() < 2 &&
            System.currentTimeMillis() < deadline
        ) {
            Thread.sleep(25)
        }
        check("MJ1 two jobs RUNNING at once across the registry",
            NovaTurnRegistry.workRunningCountGlobal() == 2,
            "global=${NovaTurnRegistry.workRunningCountGlobal()}")
        val d1 = System.currentTimeMillis() + 15000
        while ((NovaLiveDiff.turnStreamsSnapshot(j1.turnId).isEmpty() ||
                NovaLiveDiff.turnStreamsSnapshot(j2.turnId).isEmpty()) &&
            System.currentTimeMillis() < d1
        ) {
            Thread.sleep(25)
        }
        check("MJ1 each job's live diffs stand in its own registry mid-run",
            NovaLiveDiff.turnStreamsSnapshot(j1.turnId).map { it.path } == listOf("src/One.kt") &&
                NovaLiveDiff.turnStreamsSnapshot(j2.turnId).map { it.path } == listOf("src/Two.kt"),
            "j1=${NovaLiveDiff.turnStreamsSnapshot(j1.turnId).map { it.path }} " +
                "j2=${NovaLiveDiff.turnStreamsSnapshot(j2.turnId).map { it.path }}")
        hold.countDown()
        s1.join(); s2.join()
        check("MJ1 the rendezvous tripped — both bodies were inside at the same time",
            met.get() == 2, "met=${met.get()}")
        check("MJ1 both jobs reached their finish lines",
            s1.finished && s2.finished && s1.error == null && s2.error == null &&
                j1.state == TurnState.SETTLED && j2.state == TurnState.SETTLED,
            "s1.error=${s1.error} s2.error=${s2.error}")
        check("MJ1 each job's step ledger holds only its own steps",
            NovaSteps.steps(j1.turnId).map { it.title } ==
                listOf("step one of job-one", "Correcting the diff", "step two of job-one") &&
                NovaSteps.steps(j2.turnId).map { it.title } ==
                listOf("step one of job-two", "Correcting the diff", "step two of job-two"),
            "j1=${NovaSteps.steps(j1.turnId).map { it.title }} j2=${NovaSteps.steps(j2.turnId).map { it.title }}")
        check("MJ1 each job's diff consumed into only its own settle rider",
            rider1[0]?.length() == 1 &&
                rider1[0]?.optJSONObject(0)?.optString("path") == "src/One.kt" &&
                rider2[0]?.length() == 1 &&
                rider2[0]?.optJSONObject(0)?.optString("path") == "src/Two.kt",
            "rider1=${rider1[0]} rider2=${rider2[0]}")
        NovaLoopHarness.endRun(j1.turnId)
        NovaLoopHarness.endRun(j2.turnId)

        // ---------------- MJ2: cap + queue + drain ----------------
        val ja = create("mj-a", "job on chat a", ConcurrentRole.JOB)
        val jb = create("mj-b", "job on chat b", ConcurrentRole.JOB)
        val jc = create("mj-c", "job on chat c", ConcurrentRole.JOB)
        admitSim(ja); admitSim(jb); admitSim(jc)
        val latchA = CountDownLatch(1)
        val latchBC = CountDownLatch(1)
        val sa = SimJob(ja) { latchA.await(20, TimeUnit.SECONDS); Unit }
        val sb = SimJob(jb) { latchBC.await(20, TimeUnit.SECONDS); Unit }
        val sc = SimJob(jc) { latchBC.await(20, TimeUnit.SECONDS); Unit }
        sa.start(); sb.start(); sc.start()
        val d2 = System.currentTimeMillis() + 15000
        while (NovaTurnRegistry.workRunningCountGlobal() < 3 &&
            System.currentTimeMillis() < d2
        ) {
            Thread.sleep(25)
        }
        check("MJ2 three work jobs run at once across three chats",
            NovaTurnRegistry.workRunningCountGlobal() == 3,
            "global=${NovaTurnRegistry.workRunningCountGlobal()}")
        val jd = create("mj-a", "the fourth job", ConcurrentRole.JOB)
        check("MJ2 the fourth work job QUEUE_CAPs at the global bound",
            admitSim(jd) == NovaTurnRegistry.Admission.QUEUE_CAP)
        check("MJ2 the queued job's record says so — reason cap, status queued, place 1",
            jd.queueReason == "cap" && jd.jobStatusWord() == "queued" &&
                NovaTurnRegistry.queuePositionOf(jd.turnId) == 1 &&
                NovaTurnRegistry.pendingWorkQueue().map { it.turnId } == listOf(jd.turnId),
            "reason=${jd.queueReason} status=${jd.jobStatusWord()} " +
                "pos=${NovaTurnRegistry.queuePositionOf(jd.turnId)}")
        check("MJ2 a running job's record reads running",
            ja.jobStatusWord() == "running")
        val talk = create("mj-b", "quick question while jobs run", ConcurrentRole.TALK)
        check("MJ2 a talk turn CLAIMs while the work lanes are full — the chat stays answerable",
            admitSim(talk) == NovaTurnRegistry.Admission.CLAIM)
        NovaTurnRegistry.markClaimed(talk)
        NovaTurnRegistry.markSettled(talk)
        // One running job settles: the drain wakes the queue.
        latchA.countDown()
        sa.join()
        check("MJ2 the settled job freed its lane",
            ja.state == TurnState.SETTLED &&
                NovaTurnRegistry.workRunningCountGlobal() == 2)
        val cand = NovaTurnRegistry.drainCandidate { c -> leaseBlocked(c) }
        check("MJ2 the drain's pick is the queued job",
            cand?.turnId == jd.turnId, "cand=${cand?.turnId} want=${jd.turnId}")
        check("MJ2 the drained job CLAIMs and its record clears the queue reason",
            cand != null && admitSim(cand) == NovaTurnRegistry.Admission.CLAIM &&
                jd.queueReason == "")
        val sd = SimJob(jd) { NovaSteps.emit("work", "tool", "the fourth job runs", detail = "drained"); Unit }
        sd.start(); sd.join()
        check("MJ2 the drained job ran on its own thread and finished",
            sd.finished && sd.error == null && jd.state == TurnState.SETTLED,
            "error=${sd.error}")
        check("MJ2 the other two jobs ran untouched throughout",
            jb.state == TurnState.RUNNING && jc.state == TurnState.RUNNING)
        latchBC.countDown()
        sb.join(); sc.join()
        check("MJ2 all jobs settled at the end",
            jb.state == TurnState.SETTLED && jc.state == TurnState.SETTLED)

        // ---------------- MJ3: the skip rule ----------------
        val jh = create("mj-h", "the lease holder job", ConcurrentRole.JOB)
        admitSim(jh)
        NovaTurnRegistry.markClaimed(jh)
        val grant = NovaJobLeases.acquire(
            "mj-shared-file", NovaJobLeases.Mode.EXCLUSIVE_WRITE, jh.turnId
        )
        check("MJ3 the holder takes its lease", grant is NovaJobLeases.AcquireResult.Granted)
        val qh = create("mj-q1", "the job waiting on the file", ConcurrentRole.JOB)
        qh.declaredLeases = listOf(
            NovaJobLeases.LeaseRequest("mj-shared-file", NovaJobLeases.Mode.EXCLUSIVE_WRITE)
        )
        val qs = create("mj-q2", "the job behind it, needing nothing", ConcurrentRole.JOB)
        check("MJ3 the queue stands in FIFO order",
            NovaTurnRegistry.pendingWorkQueue().map { it.turnId } ==
                listOf(qh.turnId, qs.turnId),
            NovaTurnRegistry.pendingWorkQueue().map { it.turnId }.toString())
        check("MJ3 the blocked head reads QUEUE_LEASE with its record stamped",
            admitSim(qh) == NovaTurnRegistry.Admission.QUEUE_LEASE &&
                qh.queueReason == "lease" &&
                qh.blockedOnLease == "mj-shared-file" &&
                NovaTurnRegistry.queuePositionOf(qh.turnId) == 1)
        val skipped = NovaTurnRegistry.drainCandidate { c -> leaseBlocked(c) }
        check("MJ3 the drain SKIPS the blocked head for the later runnable job",
            skipped?.turnId == qs.turnId, "pick=${skipped?.turnId}")
        check("MJ3 the skipped job keeps its place and is not failed or claimed",
            qh.state == TurnState.PENDING &&
                NovaTurnRegistry.queuePositionOf(qh.turnId) == 1)
        NovaJobLeases.releaseAll(jh.turnId)
        NovaTurnRegistry.markSettled(jh)
        val after = NovaTurnRegistry.drainCandidate { c -> leaseBlocked(c) }
        check("MJ3 once the lease frees, the drain's pick is the formerly blocked job",
            after?.turnId == qh.turnId, "pick=${after?.turnId}")
        NovaTurnRegistry.markSettled(qh)
        NovaTurnRegistry.markSettled(qs)

        // ---------------- MJ4: harness isolation ----------------
        val ha = create("mj-harness", "job a harness", ConcurrentRole.JOB)
        val hb = create("mj-harness", "job b harness", ConcurrentRole.JOB)
        val wallArgs = """{"path":"/x"}"""
        val wall = { n: Int -> "Error: daemon dispatch refused (attempt $n) at 2026-11-24T14:0$n:00" }
        NovaLoopHarness.beginRun(ha.turnId)
        check("MJ4 job A's first wall hit is a singe, not a park",
            NovaLoopHarness.afterCall(ha.turnId, "tool_x", wallArgs, wall(1)) == null)
        NovaLoopHarness.beginRun(hb.turnId)
        check("MJ4 job B beginning its run does NOT reset job A's singed combination",
            NovaLoopHarness.beforeCall(ha.turnId, "tool_x", wallArgs) != null)
        check("MJ4 job B's identical first hit is its own singe, not A's park",
            NovaLoopHarness.afterCall(hb.turnId, "tool_x", wallArgs, wall(2)) == null &&
                NovaLoopHarness.beforeCall(hb.turnId, "tool_x", wallArgs) != null)
        check("MJ4 job A's second wall hit parks A",
            NovaLoopHarness.afterCall(ha.turnId, "tool_x", """{"path":"/y"}""", wall(3)) != null)
        check("MJ4 A's park leaves B's fuse and flow untouched",
            NovaLoopHarness.afterCall(hb.turnId, "tool_y", "{}", "fresh data for B") == null &&
                NovaLoopHarness.fuseOf(hb.turnId) == 0)
        NovaLoopHarness.endRun(ha.turnId)
        check("MJ4 A's settle retires A's harness state only",
            NovaLoopHarness.beforeCall(ha.turnId, "tool_x", wallArgs) == null &&
                NovaLoopHarness.beforeCall(hb.turnId, "tool_x", wallArgs) != null)
        NovaLoopHarness.endRun(hb.turnId)
        NovaTurnRegistry.markSettled(ha)
        NovaTurnRegistry.markSettled(hb)

        // ---------------- MJ5: failure isolation ----------------
        val f1 = create("mj-f", "the surviving job", ConcurrentRole.JOB)
        val f2 = create("mj-f", "the job that will fail", ConcurrentRole.JOB)
        admitSim(f1); admitSim(f2)
        NovaLoopHarness.beginRun(f1.turnId)
        NovaLoopHarness.afterCall(f1.turnId, "tool_x", wallArgs, wall(1))
        val f1Latch = CountDownLatch(1)
        val f2Latch = CountDownLatch(1)
        val sf1 = SimJob(f1) { c ->
            NovaSteps.emit("work", "tool", "survivor step", detail = "f1")
            f1Latch.await(20, TimeUnit.SECONDS)
            Unit
        }
        val sf2 = SimJob(f2) { c ->
            NovaSteps.emit("work", "tool", "doomed step", detail = "f2")
            f2Latch.await(20, TimeUnit.SECONDS)
            Unit
        }
        sf1.start(); sf2.start()
        val d5 = System.currentTimeMillis() + 15000
        while ((NovaSteps.steps(f1.turnId).isEmpty() || NovaSteps.steps(f2.turnId).isEmpty()) &&
            System.currentTimeMillis() < d5
        ) {
            Thread.sleep(25)
        }
        val f1Before = stepsSer(f1)
        // Force-fail f2: the shipped stop flag, then its body
        // returns and its thread settles it — one job down.
        f2.stopRequested = true
        f2Latch.countDown()
        sf2.join()
        check("MJ5 the failed job settled on its own thread",
            sf2.finished && f2.state == TurnState.SETTLED)
        check("MJ5 the surviving job is still RUNNING, its ledger byte-identical",
            f1.state == TurnState.RUNNING && stepsSer(f1) == f1Before,
            "state=${f1.state}")
        check("MJ5 the surviving job's harness state is untouched by the failure",
            NovaLoopHarness.beforeCall(f1.turnId, "tool_x", wallArgs) != null)
        f1Latch.countDown()
        sf1.join()
        check("MJ5 the surviving job ran on to its own finish",
            sf1.finished && sf1.error == null && f1.state == TurnState.SETTLED,
            "error=${sf1.error}")
        NovaLoopHarness.endRun(f1.turnId)

        // ---------------- MJ6: guard attribution ----------------
        val gj = create("mj-g", "the job that reaches for money", ConcurrentRole.JOB)
        val refusal = NovaSteps.withOwner(gj.turnId) {
            NovaWatchdogGuard.enforceCall(
                "plaid", """{"operation":"make_transfer"}""", gj.chatId
            )
        }
        check("MJ6 the forbidden call is stopped cold at the funnel",
            refusal != null)
        check("MJ6 the stop is written to the watchdog log naming the job",
            NovaWatchdogLog.entries().any {
                it.kind == NovaWatchdogLog.KIND_STOP && it.ids.contains("job=${gj.turnId}")
            },
            NovaWatchdogLog.entries().map { it.ids }.toString())
        val okOp = NovaToolPlaid.OP_TABLE.first().name
        val flowed = NovaSteps.withOwner(gj.turnId) {
            NovaWatchdogGuard.enforceCall(
                "plaid", """{"operation":"$okOp"}""", gj.chatId
            )
        }
        check("MJ6 a permitted call on the sanctioned road flows untouched",
            flowed == null)
        NovaTurnRegistry.markSettled(gj)

        // ---------------- MJ7: source pins ----------------
        val chatSrc = File(treeRoot, "project/src/com/nova/agent/NovaChat.kt").readText()
        check("MJ7 NovaChat keys the harness by the job at every seam",
            chatSrc.contains("NovaLoopHarness.beginRun(ctx.turnId)") &&
                chatSrc.contains("NovaLoopHarness.beforeCall(ctx.turnId") &&
                chatSrc.contains("NovaLoopHarness.afterCall(ctx.turnId") &&
                chatSrc.contains("NovaLoopHarness.noteBlankTerminal(ctx.turnId") &&
                !chatSrc.contains("NovaLoopHarness.beginRun(ctx.chatId)") &&
                !chatSrc.contains("NovaLoopHarness.beforeCall(ctx.chatId") &&
                !chatSrc.contains("NovaLoopHarness.afterCall(ctx.chatId"))
        check("MJ7 the settle funnel ends the job's harness run",
            chatSrc.contains("NovaLoopHarness.endRun(ctx.turnId)"))
        check("MJ7 admission reads the global count and the drain is the one drain",
            chatSrc.contains("NovaTurnRegistry.workRunningCountGlobal()") &&
                chatSrc.split("drainScheduler()").size - 1 >= 3 &&
                !chatSrc.contains("val next = NovaTurnRegistry.nextPending(sortChatId)"))
        check("MJ7 the idle road passes admission too — a work-shaped fresh send cannot jump the bound or the queue",
            chatSrc.contains("when (admit(freshCtx))") &&
                chatSrc.contains("idleClass == \"QUERY\""))
        val diffSrc = File(treeRoot, "project/src/com/nova/agent/NovaLiveDiff.kt").readText()
        check("MJ7 the live-diff registry is keyed per owner",
            diffSrc.contains("byOwner") && diffSrc.contains("turnStreamsSnapshot(ownerKey: String)"))
        val regSrc = File(treeRoot, "project/src/com/nova/agent/NovaTurnContext.kt").readText()
        check("MJ7 the registry carries the global cap, the queue and the drain pick",
            regSrc.contains("MAX_CONCURRENT_WORK_GLOBAL = 3") &&
                regSrc.contains("fun pendingWorkQueue()") &&
                regSrc.contains("fun drainCandidate(") &&
                regSrc.contains("fun queuePositionOf("))

        // ---------------- MJ8: the delivery slot ----------------
        val dA = create("mj-d", "the job that builds", ConcurrentRole.JOB)
        val dB = create("mj-d", "the sibling job", ConcurrentRole.JOB)
        val exportsA = File(args[0], "exports-a")
        NovaSteps.withOwner(dA.turnId) {
            NovaDeliver.noteBuildDelivery("app-a.apk", exportsA)
        }
        val sibTake = NovaDeliver.takeBuildDelivery(dB.turnId)
        check("MJ8 a sibling job's take reads nulls — the delivery is not its to consume",
            sibTake.first == null && sibTake.second == null)
        val ownTake = NovaDeliver.takeBuildDelivery(dA.turnId)
        check("MJ8 the producing job's own take hands the pair over",
            ownTake.first == "app-a.apk" && ownTake.second == exportsA)
        check("MJ8 the pair is consumed exactly once — a second take reads nulls",
            NovaDeliver.takeBuildDelivery(dA.turnId).first == null)
        val shellDirA = File(args[0], "shell-a").apply { mkdirs() }
        File(shellDirA, "built.txt").writeText("x")
        val shellDirB = File(args[0], "shell-b").apply { mkdirs() }
        val idxBefore = NovaDeliver.snapshotIndex(shellDirB)
        val idxAfter = NovaDeliver.snapshotIndex(shellDirA)
        NovaSteps.withOwner(dA.turnId) {
            NovaDeliver.noteShellDelta(idxBefore, idxAfter)
        }
        val sibShell = NovaDeliver.takeShellDelta(dB.turnId)
        check("MJ8 a sibling's shell-delta take reads nulls and the slot stands",
            sibShell.first == null && sibShell.second == null)
        val ownShell = NovaDeliver.takeShellDelta(dA.turnId)
        check("MJ8 the producing job's shell-delta take hands the pair over",
            ownShell.first == idxBefore && ownShell.second == idxAfter)
        check("MJ8 the settle seam takes both slots by the settling turn's id",
            chatSrc.contains("NovaDeliver.takeShellDelta(ctx.turnId)") &&
                chatSrc.contains("NovaDeliver.takeBuildDelivery(ctx.turnId)"))
        NovaTurnRegistry.markSettled(dA)
        NovaTurnRegistry.markSettled(dB)

        // ---------------- MJ9: per-job evidence ----------------
        val eA = create("mj-e", "evidence job a", ConcurrentRole.JOB)
        val eB = create("mj-e", "evidence job b", ConcurrentRole.JOB)
        NovaSteps.withOwner(eA.turnId) {
            NovaSteps.emit("work", "tool", "alpha evidence step", detail = "alpha-detail")
                .settle("done")
        }
        NovaSteps.withOwner(eB.turnId) {
            NovaSteps.emit("work", "tool", "beta evidence step", detail = "beta-detail")
                .settle("done")
        }
        val evA = NovaSteps.turnEvidence(eA.turnId)
        val evB = NovaSteps.turnEvidence(eB.turnId)
        check("MJ9 a job's evidence holds its own completed steps",
            evA.contains("alpha evidence step") && evB.contains("beta evidence step"),
            "evA=$evA evB=$evB")
        check("MJ9 a job's evidence never carries a sibling's steps",
            !evA.contains("beta") && !evB.contains("alpha"),
            "evA=$evA evB=$evB")
        check("MJ9 the whole-list form still reads every job's steps",
            NovaSteps.turnEvidence().contains("alpha evidence step") &&
                NovaSteps.turnEvidence().contains("beta evidence step"))
        check("MJ9 the settle-seam reviewers read the keyed evidence",
            chatSrc.contains("NovaSteps.turnEvidence(ctx.turnId)") &&
                chatSrc.contains("NovaSteps.turnEvidence(ownerKey)"))
        NovaTurnRegistry.markSettled(eA)
        NovaTurnRegistry.markSettled(eB)

        println("MULTIJOB CHECKS: $checks, FAILURES: $failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
