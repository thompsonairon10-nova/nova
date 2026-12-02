package com.nova.agent

import java.io.File
import org.json.JSONObject

/**
 * Slot65BrowserFixture — the Slot 65 acceptance legs
 * (FIXTURE-PLAN L1–L5) against the SHIPPED seams: the
 * browser job Engine over scripted hands (the fixture
 * portal's three pages as structured reads — wizard,
 * checkout, OTP), NovaJobLeases, NovaBrowserApproval,
 * NovaBrowserVerify, NovaSlot65Audit, and the shipped
 * NovaAutoRun.decideCredentialFill pure leg. No live
 * merchant, no real money, no real credentials: every
 * value in this file is fictional, the portal is local,
 * and the approval key is a fixture string.
 *
 *   L1  a multi-step setup wizard driven end to end over
 *       scripted structured reads, verified step by step.
 *       (The mid-job question leg — a QUERY answered
 *       without touching the job — is the Slot 64 no-fold
 *       contract, pinned by ConcurrentFixture; this leg
 *       pins the drive itself.)
 *   L2  lease contention on browser_session:chrome:default
 *       + the heartbeat/expiry two sides of retention.
 *   L3  the fail-closed commitment gate: denial spends
 *       nothing, drift voids the yes, an approved exact
 *       checkout commits once and confirms; the pure
 *       verifier's three verdicts with auto-retry false
 *       in all of them.
 *   L4  redaction: the credential decision's pure legs
 *       and a full event-set scan — no secret string
 *       appears in any emitted audit event, and every
 *       event validates.
 *   L5  the OTP pause/resume: the job parks on its own
 *       record (awaiting_user_input, lease retained), his
 *       provided value fills through the credential door,
 *       and the expired-park side settles honestly.
 */
object Slot65BrowserFixture {

    private var checks = 0
    private var failures = 0

    private fun check(name: String, ok: Boolean, detail: String = "") {
        checks++
        if (ok) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name${if (detail.isNotEmpty()) ": $detail" else ""}")
        }
    }

    // ---------- scripted seams ----------

    private fun fl(
        idx: Int, label: String, text: String = "",
        editable: Boolean = false, clickable: Boolean = false,
        reserved: String = "none", cls: String = "android.widget.TextView"
    ): NovaAutoRun.FieldLine = NovaAutoRun.FieldLine(
        idx = idx,
        cls = if (editable) "android.widget.EditText" else cls,
        editable = editable, clickable = clickable, reserved = reserved,
        label = label, hint = "", text = text,
        bounds = intArrayOf(0, idx * 100, 800, idx * 100 + 90)
    )

    private fun readOf(surface: String, fields: List<NovaAutoRun.FieldLine>, banners: List<String> = emptyList()): NovaBrowserJob.Read =
        NovaBrowserJob.Read(
            fields = fields,
            banners = banners,
            flat = fields.joinToString("\n") { listOf(it.label, it.text).filter { s -> s.isNotBlank() }.joinToString(" ") },
            surface = surface
        )

    private class ScriptedHands(
        private var current: NovaBrowserJob.Read,
        private val handler: (String, NovaAutoRun.FieldLine?, String?) -> NovaBrowserJob.Read? = { _, _, _ -> null }
    ) : NovaBrowserJob.Hands {
        val tapLog = ArrayList<String>()
        val typeLog = ArrayList<Triple<String, String, Boolean>>()
        override fun read(): NovaBrowserJob.Read = current
        fun set(next: NovaBrowserJob.Read) {
            current = next
        }
        override fun tap(field: NovaAutoRun.FieldLine): Boolean {
            tapLog.add(field.label.ifBlank { field.text })
            handler("tap", field, null)?.let { current = it }
            return true
        }
        override fun type(field: NovaAutoRun.FieldLine, value: String, credential: Boolean): Boolean {
            typeLog.add(Triple(field.label, value, credential))
            handler("type", field, value)?.let { current = it }
            return true
        }
        override fun scrollDown(): Boolean = true
    }

    private class ScriptedPlanner(private val actions: List<NovaBrowserJob.PlannedAction>) : NovaBrowserJob.Planner {
        private var i = 0
        override fun next(
            read: NovaBrowserJob.Read, summary: String, history: List<String>
        ): NovaBrowserJob.PlannedAction? =
            if (i < actions.size) actions[i++] else NovaBrowserJob.PlannedAction.Done("script exhausted")
    }

    private class ScriptedParks(
        private val approvalAnswer: Boolean,
        private val inputResult: NovaBrowserJob.ParkResult = NovaBrowserJob.ParkResult.Expired,
        private val onApproval: () -> Unit = {}
    ) : NovaBrowserJob.Parks {
        var stateAtApprovalPark: String? = null
        var stateAtInputPark: String? = null
        var challengeSeen: String? = null
        override fun approval(rec: NovaBrowserJob.BrowserJobRecord, label: String): Boolean {
            stateAtApprovalPark = rec.state
            onApproval()
            return approvalAnswer
        }
        override fun userInput(
            rec: NovaBrowserJob.BrowserJobRecord, challengeType: String, question: String
        ): NovaBrowserJob.ParkResult {
            stateAtInputPark = rec.state
            challengeSeen = challengeType
            return inputResult
        }
    }

    private val FIXTURE_KEY: ByteArray = "slot65-fixture-key-not-a-real-secret".toByteArray()

    private fun engine(
        hands: ScriptedHands, planner: ScriptedPlanner, parks: ScriptedParks,
        events: MutableList<JSONObject>
    ): NovaBrowserJob.Engine = NovaBrowserJob.Engine(
        hands = hands, planner = planner, parks = parks,
        approvalKey = FIXTURE_KEY,
        audit = { events.add(it) },
        heartbeat = {},
        sleep = {}
    )

    private fun record(jobId: String): NovaBrowserJob.BrowserJobRecord =
        NovaBrowserJob.BrowserJobRecord(jobId = jobId, profile = NovaBrowserJob.DEFAULT_PROFILE, target = "fixture portal")

    @JvmStatic
    fun main(args: Array<String>) {
        val tmpDir = if (args.isNotEmpty()) File(args[0]) else File("/tmp")
        tmpDir.mkdirs()

        legWizard()
        legLeases()
        legGate()
        legRedaction()
        legOtp()

        println("Slot65BrowserFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    // ---------- L1: the setup wizard ----------

    private fun legWizard() {
        val w1 = readOf(
            "com.android.chrome", listOf(
                fl(0, "Step 1 of 3 — Your details", "Step 1 of 3 — Your details"),
                fl(1, "Full name", "", editable = true),
                fl(2, "Email", "", editable = true),
                fl(3, "Continue", "Continue", clickable = true, cls = "android.widget.Button")
            )
        )
        val w1Name = readOf(
            "com.android.chrome", listOf(
                fl(0, "Step 1 of 3 — Your details", "Step 1 of 3 — Your details"),
                fl(1, "Full name", "Ada Lovelace", editable = true),
                fl(2, "Email", "", editable = true),
                fl(3, "Continue", "Continue", clickable = true, cls = "android.widget.Button")
            )
        )
        val w1Full = readOf(
            "com.android.chrome", listOf(
                fl(0, "Step 1 of 3 — Your details", "Step 1 of 3 — Your details"),
                fl(1, "Full name", "Ada Lovelace", editable = true),
                fl(2, "Email", "ada@example.invalid", editable = true),
                fl(3, "Continue", "Continue", clickable = true, cls = "android.widget.Button")
            )
        )
        val w2 = readOf(
            "com.android.chrome", listOf(
                fl(0, "Step 2 of 3 — Preferences", "Step 2 of 3 — Preferences"),
                fl(1, "Notification preference", "Choose…", clickable = true),
                fl(3, "Continue", "Continue", clickable = true, cls = "android.widget.Button")
            )
        )
        val w2Open = readOf(
            "com.android.chrome", listOf(
                fl(0, "Step 2 of 3 — Preferences", "Step 2 of 3 — Preferences"),
                fl(1, "Notification preference", "Choose…", clickable = true),
                fl(4, "Email only", "Email only", clickable = true),
                fl(5, "Text only", "Text only", clickable = true),
                fl(3, "Continue", "Continue", clickable = true, cls = "android.widget.Button")
            )
        )
        val w2Picked = readOf(
            "com.android.chrome", listOf(
                fl(0, "Step 2 of 3 — Preferences", "Step 2 of 3 — Preferences"),
                fl(1, "Notification preference", "Email only", clickable = true),
                fl(3, "Continue", "Continue", clickable = true, cls = "android.widget.Button")
            )
        )
        val w3 = readOf(
            "com.android.chrome", listOf(
                fl(0, "Step 3 of 3 — Review", "Step 3 of 3 — Review"),
                fl(1, "Name and contact", "Ada Lovelace — ada@example.invalid"),
                fl(2, "Finish setup", "Finish setup", clickable = true, cls = "android.widget.Button")
            )
        )
        val w4 = readOf(
            "com.android.chrome", listOf(
                fl(0, "Setup complete", "Setup complete — you are all set")
            )
        )
        var stage = 0
        val hands = ScriptedHands(w1) { kind, field, _ ->
            val label = field?.label ?: ""
            when {
                kind == "type" && label == "Full name" -> w1Name
                kind == "type" && label == "Email" -> w1Full
                kind == "tap" && label == "Continue" && stage == 0 -> {
                    stage = 1; w2
                }
                kind == "tap" && label == "Notification preference" -> w2Open
                kind == "tap" && label == "Email only" -> w2Picked
                kind == "tap" && label == "Continue" && stage == 1 -> {
                    stage = 2; w3
                }
                kind == "tap" && label == "Finish setup" -> w4
                else -> null
            }
        }
        val events = ArrayList<JSONObject>()
        val rec = record("job-l1")
        val result = engine(
            hands,
            ScriptedPlanner(
                listOf(
                    NovaBrowserJob.PlannedAction.Fill("Full name", "Ada Lovelace"),
                    NovaBrowserJob.PlannedAction.Fill("Email", "ada@example.invalid"),
                    NovaBrowserJob.PlannedAction.Tap("Continue"),
                    NovaBrowserJob.PlannedAction.Select("Notification preference"),
                    NovaBrowserJob.PlannedAction.PickOption("Email only"),
                    NovaBrowserJob.PlannedAction.Tap("Continue"),
                    NovaBrowserJob.PlannedAction.Tap("Finish setup"),
                    NovaBrowserJob.PlannedAction.Done("wizard complete")
                )
            ),
            ScriptedParks(approvalAnswer = false),
            events
        ).run(rec)
        check("L1: the wizard completes end to end over scripted reads", result.outcome == NovaBrowserJob.OUTCOME_DONE, result.detail)
        check(
            "L1: the drive filled both fields and tapped through both Continues to Finish",
            hands.typeLog.map { it.first } == listOf("Full name", "Email") &&
                hands.tapLog.count { it == "Continue" } == 2 && hands.tapLog.contains("Finish setup"),
            "types=${hands.typeLog} taps=${hands.tapLog}"
        )
        check(
            "L1: every emitted audit event validates against the Slot 65 schemas",
            events.isNotEmpty() && events.all { NovaSlot65Audit.validate(it).isEmpty() },
            events.filter { NovaSlot65Audit.validate(it).isNotEmpty() }.toString()
        )
        check(
            "L1: verified step events were emitted for the fills and taps",
            events.any { it.optString("event") == "browser_step_executed" && it.optBoolean("verified") } &&
                events.any { it.optString("event") == "form_fields_populated" }
        )
        check(
            "L1: the record settled as its own record (state settled, outcome done)",
            rec.state == "settled" && rec.outcome == NovaBrowserJob.OUTCOME_DONE && !rec.pinned
        )
    }

    // ---------- L2: lease contention + retention ----------

    private fun legLeases() {
        NovaJobLeases.clearAll()
        val key = NovaBrowserJob.leaseKeyFor(NovaBrowserJob.DEFAULT_PROFILE)
        check("L2: the lease key follows the browser_session:<profile> convention", key == "browser_session:chrome:default", key)
        val first = NovaJobLeases.acquire(
            key, NovaJobLeases.Mode.EXCLUSIVE_WRITE, "job-a", NovaBrowserJob.LEASE_TTL_SECONDS
        )
        check("L2: the first job is granted the browser lease", first is NovaJobLeases.AcquireResult.Granted)
        val lease = (first as NovaJobLeases.AcquireResult.Granted).lease
        val second = NovaJobLeases.acquire(
            key, NovaJobLeases.Mode.EXCLUSIVE_WRITE, "job-b", NovaBrowserJob.LEASE_TTL_SECONDS
        )
        check(
            "L2: a second EXCLUSIVE_WRITE job is blocked and told the holder",
            second is NovaJobLeases.AcquireResult.Blocked && second.holderJobId == "job-a",
            second.toString()
        )
        val shared = NovaJobLeases.acquire(
            key, NovaJobLeases.Mode.SHARED_READ, "job-b", NovaBrowserJob.LEASE_TTL_SECONDS
        )
        check(
            "L2: even a SHARED_READ is blocked while the exclusive write is held",
            shared is NovaJobLeases.AcquireResult.Blocked
        )
        check(
            "L2: inside the TTL the lease is retained; past it, expired",
            !NovaJobLeases.isExpired(lease, lease.acquiredAtMs + 119_000L) &&
                NovaJobLeases.isExpired(lease, lease.acquiredAtMs + 121_000L)
        )
        NovaJobLeases.heartbeat(lease.leaseId, nowMs = lease.acquiredAtMs + 100_000L)
        check(
            "L2: a heartbeat inside the window extends retention past the original expiry",
            !NovaJobLeases.isExpired(lease, lease.acquiredAtMs + 121_000L)
        )
        val reclaimed = NovaJobLeases.reclaimExpired(lease.acquiredAtMs + 400_000L)
        val third = NovaJobLeases.acquire(
            key, NovaJobLeases.Mode.EXCLUSIVE_WRITE, "job-b", NovaBrowserJob.LEASE_TTL_SECONDS
        )
        check(
            "L2: after expiry the lease is reclaimable and the waiting job is granted",
            reclaimed.any { it.leaseId == lease.leaseId } && third is NovaJobLeases.AcquireResult.Granted
        )
        val parked = record("job-l2")
        parked.state = "awaiting_user_input"
        check("L2: a parked job's own record stays pinned while it waits", parked.pinned)
        NovaJobLeases.clearAll()
    }

    // ---------- L3: the commitment gate ----------

    private fun checkoutRead(total: String): NovaBrowserJob.Read = readOf(
        "com.android.chrome", listOf(
            fl(0, "Fixture Store — Checkout", "Fixture Store — Checkout"),
            fl(1, "Item", "Widget × 1 — $total"),
            fl(2, "Total", "Total: $total"),
            fl(3, "Deliver to", "Deliver to: 1 Main St"),
            fl(4, "Payment", "Card •••• 4242"),
            fl(5, "Order now", "Order now", clickable = true, cls = "android.widget.Button")
        )
    )

    private val commitAction = NovaBrowserJob.PlannedAction.Commit(
        target = "Order now", merchant = "Fixture Store",
        totalText = "$42.00", totalUsd = 42.0,
        destination = "1 Main St", paymentSummary = "•••• 4242"
    )

    private fun legGate() {
        // The pure gate: fingerprint, drift, replay, expiry.
        val fp1 = NovaBrowserApproval.fingerprint(emptyList(), "$42.00", "1 Main St", "•••• 4242")
        val fp2 = NovaBrowserApproval.fingerprint(emptyList(), "$42.00", "1 Main St", "•••• 4242")
        val fpDrift = NovaBrowserApproval.fingerprint(emptyList(), "$43.00", "1 Main St", "•••• 4242")
        check("L3: the checkout fingerprint is deterministic and drift-sensitive", fp1 == fp2 && fp1 != fpDrift)
        val panThrew = try {
            NovaBrowserApproval.fingerprint(emptyList(), "$42.00", "1 Main St", "4242424242424242")
            false
        } catch (e: IllegalArgumentException) {
            true
        }
        check("L3: the fingerprint refuses a full card number by construction", panThrew)
        val t0 = 1_000_000L
        val req = NovaBrowserApproval.create("apr-x", "job-x", fp1, t0)
        val token = NovaBrowserApproval.approve(req, FIXTURE_KEY, fp1, t0 + 1000L)
        check("L3: approval issues a single-use token bound to the fingerprint", token != null)
        check(
            "L3: consume-before-side-effect succeeds once, then replay is refused",
            NovaBrowserApproval.consume(req, token, fp1, t0 + 2000L) == NovaBrowserApproval.ConsumeVerdict.CONSUMED &&
                NovaBrowserApproval.consume(req, token, fp1, t0 + 3000L) == NovaBrowserApproval.ConsumeVerdict.ALREADY_CONSUMED
        )
        val reqDrift = NovaBrowserApproval.create("apr-y", "job-y", fp1, t0)
        val driftToken = NovaBrowserApproval.approve(reqDrift, FIXTURE_KEY, fp1, t0 + 1000L)
        check(
            "L3: drift between approval and consume voids the yes",
            NovaBrowserApproval.consume(reqDrift, driftToken, fpDrift, t0 + 2000L) == NovaBrowserApproval.ConsumeVerdict.STATE_DRIFT &&
                reqDrift.status == NovaBrowserApproval.Status.DRIFT_ABORTED
        )
        val reqOld = NovaBrowserApproval.create("apr-z", "job-z", fp1, t0)
        val oldToken = NovaBrowserApproval.approve(reqOld, FIXTURE_KEY, fp1, t0 + 1000L)
        check(
            "L3: an expired approval cannot be consumed",
            NovaBrowserApproval.consume(reqOld, oldToken, fp1, t0 + NovaBrowserApproval.TTL_MS + 1L) == NovaBrowserApproval.ConsumeVerdict.EXPIRED
        )

        // The pure verifier: three verdicts, auto-retry off in all.
        val confirmed = NovaBrowserVerify.verify(
            "Fixture Store", "$42.00", emptyList(),
            "Order #FX-123456 confirmed — thank you for your order",
            leftCheckoutState = true, stalled = false
        )
        val declined = NovaBrowserVerify.verify(
            "Fixture Store", "$42.00", listOf("Your card was declined"), "",
            leftCheckoutState = false, stalled = false
        )
        val timedOut = NovaBrowserVerify.verify(
            "Fixture Store", "$42.00", emptyList(), "Processing…",
            leftCheckoutState = false, stalled = true
        )
        val reconciled = NovaBrowserVerify.verify(
            "Fixture Store", "$42.00", emptyList(), "Processing…",
            leftCheckoutState = false, stalled = true,
            probe = NovaBrowserVerify.OrderHistoryProbe { _, _ -> "FX-999999" }
        )
        check(
            "L3: verifier — confirmation id captured = CONFIRMED with the id",
            confirmed.status == NovaBrowserVerify.Status.CONFIRMED && confirmed.orderId == "FX-123456"
        )
        // SO-3 (vc160 freeze, 2026-11-24; parent sign-off in the
        // Slot 65 lane's SIGN-OFFS.md): an "Order confirmed"
        // heading ahead of the id line — the capture requires a
        // digit, so the heading's word is never taken as the id
        // and the real id is captured.
        val headingFirst = NovaBrowserVerify.verify(
            "Fixture Store", "$42.00", emptyList(),
            "Order confirmed\nOrder #FX-123456 — thank you for your order",
            leftCheckoutState = true, stalled = false
        )
        check(
            "L3: verifier — an 'Order confirmed' heading ahead of the id line still captures the id (SO-3)",
            headingFirst.status == NovaBrowserVerify.Status.CONFIRMED && headingFirst.orderId == "FX-123456"
        )
        check(
            "L3: verifier — an explicit decline = FAILED_NOT_CONFIRMED",
            declined.status == NovaBrowserVerify.Status.FAILED_NOT_CONFIRMED
        )
        check(
            "L3: verifier — an ambiguous timeout = INDETERMINATE_TIMEOUT, human review, no auto-retry",
            timedOut.status == NovaBrowserVerify.Status.INDETERMINATE_TIMEOUT &&
                timedOut.requiresHumanReview && !timedOut.allowAutoRetry
        )
        check(
            "L3: verifier — order-history reconciliation can confirm a stalled submit",
            reconciled.status == NovaBrowserVerify.Status.CONFIRMED && reconciled.orderId == "FX-999999" &&
                reconciled.confirmationMethod == "order_history_reconciliation"
        )
        check(
            "L3: verifier — allow_auto_retry is false in EVERY outcome",
            !confirmed.allowAutoRetry && !declined.allowAutoRetry && !timedOut.allowAutoRetry && !reconciled.allowAutoRetry
        )

        // Engine, gate DENIED: nothing is spent, nothing tapped.
        run {
            val events = ArrayList<JSONObject>()
            val hands = ScriptedHands(checkoutRead("$42.00"))
            val parks = ScriptedParks(approvalAnswer = false)
            val rec = record("job-l3-deny")
            val result = engine(hands, ScriptedPlanner(listOf(commitAction)), parks, events).run(rec)
            val requested = events.firstOrNull { it.optString("event") == "order_approval_requested" }
            check(
                "L3: a denied approval settles the job blocked with the commit never tapped",
                result.outcome == NovaBrowserJob.OUTCOME_BLOCKED && hands.tapLog.isEmpty(),
                "outcome=${result.outcome} taps=${hands.tapLog}"
            )
            check(
                "L3: the job parked on its own record at awaiting_approval for the gate",
                parks.stateAtApprovalPark == "awaiting_approval"
            )
            check(
                "L3: order_approval_requested carries committed=false and validates",
                requested != null && requested.optBoolean("committed") == false &&
                    NovaSlot65Audit.validate(requested).isEmpty()
            )
            check(
                "L3: the approval checkpoint names no card number (payload string scan)",
                requested != null && !requested.toString().contains("4242424242424242")
            )
        }

        // Engine, gate APPROVED, exact checkout: commits once, confirms.
        run {
            val events = ArrayList<JSONObject>()
            val confirmation = readOf(
                "com.android.chrome", listOf(
                    fl(0, "Confirmation", "Order #FX-123456 confirmed"),
                    fl(1, "Thanks", "Thank you for your order")
                )
            )
            val hands = ScriptedHands(checkoutRead("$42.00")) { kind, field, _ ->
                if (kind == "tap" && field?.label == "Order now") confirmation else null
            }
            val rec = record("job-l3-ok")
            val result = engine(hands, ScriptedPlanner(listOf(commitAction)), ScriptedParks(approvalAnswer = true), events).run(rec)
            val committed = events.firstOrNull { it.optString("event") == "order_committed" }
            check(
                "L3: an approved exact checkout commits and confirms with the captured id",
                result.outcome == NovaBrowserJob.OUTCOME_DONE && result.confirmationId == "FX-123456",
                "outcome=${result.outcome} detail=${result.detail}"
            )
            check(
                "L3: the commit tapped exactly once and order_committed validates with explicit_user_approval",
                hands.tapLog == listOf("Order now") && committed != null &&
                    committed.optString("authorization_mode") == "explicit_user_approval" &&
                    committed.optString("confirmation_id") == "FX-123456" &&
                    NovaSlot65Audit.validate(committed).isEmpty(),
                "taps=${hands.tapLog} committed=$committed"
            )
            // The duplicate-order lock: a second commit on the
            // same record is refused outright.
            val events2 = ArrayList<JSONObject>()
            val result2 = engine(hands, ScriptedPlanner(listOf(commitAction)), ScriptedParks(approvalAnswer = true), events2).run(rec)
            check(
                "L3: the duplicate-order lock refuses a second commit on the same job",
                result2.outcome == NovaBrowserJob.OUTCOME_BLOCKED && hands.tapLog == listOf("Order now"),
                "outcome=${result2.outcome} taps=${hands.tapLog}"
            )
        }

        // Engine, gate APPROVED but the checkout drifted: the
        // yes is void and the tap never fires.
        run {
            val events = ArrayList<JSONObject>()
            val hands = ScriptedHands(checkoutRead("$42.00"))
            val parks = ScriptedParks(approvalAnswer = true, onApproval = { hands.set(checkoutRead("$43.00")) })
            val rec = record("job-l3-drift")
            val result = engine(hands, ScriptedPlanner(listOf(commitAction)), parks, events).run(rec)
            check(
                "L3: drift after approval halts the job with nothing submitted",
                result.outcome == NovaBrowserJob.OUTCOME_HALTED && hands.tapLog.isEmpty() &&
                    result.detail.contains("drift", ignoreCase = true),
                "outcome=${result.outcome} detail=${result.detail} taps=${hands.tapLog}"
            )
        }

        // A plain tap on a purchases control is refused: the
        // commit must be staged.
        run {
            val events = ArrayList<JSONObject>()
            val hands = ScriptedHands(checkoutRead("$42.00"))
            val rec = record("job-l3-plain-tap")
            val result = engine(
                hands,
                ScriptedPlanner(listOf(NovaBrowserJob.PlannedAction.Tap("Order now"))),
                ScriptedParks(approvalAnswer = true),
                events
            ).run(rec)
            check(
                "L3: a plain tap on the order control is refused — commits are staged, never tapped",
                result.outcome == NovaBrowserJob.OUTCOME_BLOCKED && hands.tapLog.isEmpty(),
                "outcome=${result.outcome} taps=${hands.tapLog}"
            )
        }
    }

    // ---------- L4: redaction ----------

    private fun legRedaction() {
        val runStart = 5_000_000L
        // The shipped credential decision, pure legs.
        val codeFill = NovaAutoRun.decideCredentialFill(
            origin = "chat", hitKind = "verification-code", hitLabel = "Verification code",
            scopePkg = "com.android.chrome", flatText = "",
            entries = emptyList(),
            inboxCodes = listOf(NovaAutoRun.InboxCode("924817", "com.android.chrome", runStart + 500L)),
            runStartedAt = runStart
        )
        check(
            "L4: decideCredentialFill fills a verification code from exactly one in-run inbox code",
            codeFill.fill && codeFill.code == "924817", codeFill.reason
        )
        val batchRefused = NovaAutoRun.decideCredentialFill(
            origin = "batch", hitKind = "verification-code", hitLabel = "Verification code",
            scopePkg = "com.android.chrome", flatText = "",
            entries = emptyList(),
            inboxCodes = listOf(NovaAutoRun.InboxCode("924817", "com.android.chrome", runStart + 500L)),
            runStartedAt = runStart
        )
        check("L4: a non-owner-set origin never fills from the inbox", !batchRefused.fill)
        val paymentEntry = NovaAutoRun.CredEntry(
            scopeKey = "com.android.chrome", scopeKind = NovaCredStore.SCOPE_PACKAGE,
            scopeLabel = "Fixture Store", kind = NovaCredStore.KIND_PAYMENT,
            username = "", secret = "4242424242424242"
        )
        val wrongField = NovaAutoRun.decideCredentialFill(
            origin = "chat", hitKind = "payment", hitLabel = "Name on card",
            scopePkg = "com.android.chrome", flatText = "",
            entries = listOf(paymentEntry), inboxCodes = emptyList(), runStartedAt = runStart
        )
        val rightField = NovaAutoRun.decideCredentialFill(
            origin = "chat", hitKind = "payment", hitLabel = "Card number",
            scopePkg = "com.android.chrome", flatText = "",
            entries = listOf(paymentEntry), inboxCodes = emptyList(), runStartedAt = runStart
        )
        check(
            "L4: a payment entry fills ONLY the card-number field of its exact scope",
            !wrongField.fill && rightField.fill && rightField.entry === paymentEntry,
            "wrong=${wrongField.reason} right=${rightField.reason}"
        )
        check(
            "L4: the credential entry's own toString redacts the secret",
            !paymentEntry.toString().contains("4242424242424242")
        )

        // The audit validator's teeth.
        val tampered = JSONObject(NovaSlot65Audit.orderApprovalRequested("job-t", "Fixture Store", 42.0).toString())
            .put("committed", true)
        check(
            "L4: the validator rejects an order_approval_requested with committed=true",
            NovaSlot65Audit.validate(tampered).isNotEmpty()
        )
        val unknown = JSONObject().put("ts", 1L).put("event", "order_auto_retried")
        check(
            "L4: the validator rejects an unknown Slot 65 event",
            NovaSlot65Audit.validate(unknown).isNotEmpty()
        )

        // The full event-set scan runs over L5's OTP flow
        // events (the leg below returns them).
        val otpEvents = legOtpEvents()
        val secrets = listOf("924817", "4242424242424242")
        check(
            "L4: no secret string appears in ANY emitted audit event of the OTP flow",
            otpEvents.isNotEmpty() && otpEvents.none { e -> secrets.any { s -> e.toString().contains(s) } },
            otpEvents.toString()
        )
        check(
            "L4: every event of the OTP flow validates",
            otpEvents.all { NovaSlot65Audit.validate(it).isEmpty() }
        )
    }

    // ---------- L5: the OTP pause / resume ----------

    private fun otpReads(): Pair<NovaBrowserJob.Read, NovaBrowserJob.Read> {
        val o1 = readOf(
            "com.android.chrome", listOf(
                fl(0, "Verification", "Enter the verification code we sent you"),
                fl(1, "Verification code", "", editable = true, reserved = "verification-code")
            )
        )
        val o2 = readOf(
            "com.android.chrome", listOf(
                fl(0, "Verification", "Code accepted — you are verified"),
                fl(1, "Verification code", "••••••", editable = true, reserved = "verification-code")
            )
        )
        return o1 to o2
    }

    /** Runs the OTP flow and returns its audit events (L4
     *  scans them); the assertions live in legOtp(). */
    private var otpOutcome: NovaBrowserJob.EngineResult? = null
    private var otpParks: ScriptedParks? = null
    private var otpHands: ScriptedHands? = null
    private var otpRecord: NovaBrowserJob.BrowserJobRecord? = null

    private fun legOtpEvents(): List<JSONObject> {
        val (o1, o2) = otpReads()
        val events = ArrayList<JSONObject>()
        val hands = ScriptedHands(o1) { kind, field, _ ->
            if (kind == "type" && field?.label == "Verification code") o2 else null
        }
        val parks = ScriptedParks(
            approvalAnswer = false,
            inputResult = NovaBrowserJob.ParkResult.Value("924817")
        )
        val rec = record("job-l5")
        val result = engine(
            hands,
            ScriptedPlanner(
                listOf(
                    NovaBrowserJob.PlannedAction.NeedInput("otp", "Enter the verification code from your messages"),
                    NovaBrowserJob.PlannedAction.Done("code entered and the flow resumed")
                )
            ),
            parks, events
        ).run(rec)
        otpOutcome = result
        otpParks = parks
        otpHands = hands
        otpRecord = rec
        return events
    }

    private fun legOtp() {
        val result = otpOutcome
        val parks = otpParks
        val hands = otpHands
        check(
            "L5: the OTP flow resumes after the park and completes",
            result != null && result.outcome == NovaBrowserJob.OUTCOME_DONE,
            result?.detail ?: "no result"
        )
        check(
            "L5: the job parked on its own record as awaiting_user_input, challenge otp",
            parks?.stateAtInputPark == "awaiting_user_input" && parks?.challengeSeen == "otp",
            "state=${parks?.stateAtInputPark} challenge=${parks?.challengeSeen}"
        )
        check(
            "L5: his provided value filled the code field through the credential door only",
            hands?.typeLog == listOf(Triple("Verification code", "924817", true)),
            hands?.typeLog.toString()
        )
        // The expired-park side: the bound settles honestly.
        val (o1, _) = otpReads()
        val events = ArrayList<JSONObject>()
        val rec = record("job-l5-expired")
        val expired = engine(
            ScriptedHands(o1),
            ScriptedPlanner(
                listOf(NovaBrowserJob.PlannedAction.NeedInput("otp", "Enter the verification code"))
            ),
            ScriptedParks(approvalAnswer = false, inputResult = NovaBrowserJob.ParkResult.Expired),
            events
        ).run(rec)
        check(
            "L5: a park past its bound settles the job honestly (halted, named, nothing filled)",
            expired.outcome == NovaBrowserJob.OUTCOME_HALTED && expired.detail.contains("bound"),
            "outcome=${expired.outcome} detail=${expired.detail}"
        )
        val requested = events.firstOrNull { it.optString("event") == "user_input_requested" }
        check(
            "L5: user_input_requested carries lease_retained=true and validates",
            requested != null && requested.optBoolean("lease_retained") &&
                NovaSlot65Audit.validate(requested).isEmpty()
        )
    }
}
