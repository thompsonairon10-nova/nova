package com.nova.agent

import java.io.File
import org.json.JSONObject

/**
 * AgentBrowserFixture — the agent-browser strengthening legs
 * over the shipped Slot 65 engine and scripted hands:
 *
 * A1  stable element identity: a content-section insertion
 *     moves the Email field and changes its snapshot
 *     position, but its semantic key survives and the fill
 *     acts on the FRESH field, not the planned bounds.
 * A2  page mutation recovery: after the fill, the page
 *     changes again and the next planned element is gone;
 *     the engine replans without tapping stale bounds.
 * A3  tabs + transfers + long-job state: a named tab switch,
 *     a download verified by bytes + SHA-256 at the fixture
 *     directory the job expects, an upload whose file name
 *     lands back on the page, and the durable checkpoint
 *     surviving a BrowserJobRecord JSON round-trip.
 * A4  D2 stays shut: an element tap on a purchases control
 *     is refused, and a staged commit with the gate denied
 *     spends nothing and taps nothing.
 * A5  pure seams: the enriched structured-read parser, page
 *     recovery decisions (re-resolve / replan / wall), and
 *     transfer verification rejecting a wrong hash.
 */
object AgentBrowserFixture {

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

    private fun fl(
        idx: Int, label: String, text: String = "",
        editable: Boolean = false, clickable: Boolean = false,
        reserved: String = "none", cls: String = "android.widget.TextView",
        viewId: String = "", selected: Boolean? = null, top: Int = idx * 100
    ): NovaAutoRun.FieldLine = NovaAutoRun.FieldLine(
        idx = idx,
        cls = cls,
        editable = editable,
        clickable = clickable,
        reserved = reserved,
        label = label,
        hint = "",
        text = text,
        bounds = intArrayOf(0, top, 800, top + 90),
        viewId = viewId,
        selected = selected
    )

    private fun readOf(
        surface: String, fields: List<NovaAutoRun.FieldLine>
    ): NovaBrowserJob.Read = NovaBrowserJob.Read(
        fields = fields,
        banners = emptyList(),
        flat = fields.joinToString("\n") {
            listOf(it.label, it.text).filter { s -> s.isNotBlank() }.joinToString(" ")
        },
        surface = surface
    )

    private fun catalogueBase(emailTop: Int, emailText: String, withOffer: Boolean, shifted: Boolean): NovaBrowserJob.Read {
        val fields = ArrayList<NovaAutoRun.FieldLine>()
        var i = 0
        fields.add(fl(i++, "Portal — Catalogue", "Portal — Catalogue"))
        if (shifted) {
            // A plain content section inserted above the form —
            // deliberately NOT a nuisance overlay (no dismiss
            // control, no cookie/promo phrase), so the shipped
            // overlay road leaves it to the planner.
            fields.add(fl(i++, "Delivery information", "Delivery information"))
            fields.add(fl(i++, "Delivery window", "Delivery window: Tuesday 9-12"))
        }
        fields.add(
            fl(
                i++, "Catalogue", "Catalogue", clickable = true,
                cls = "android.widget.TabWidget", viewId = "tab_catalogue", selected = true
            )
        )
        fields.add(
            fl(
                i++, "Invoice", "Invoice", clickable = true,
                cls = "android.widget.TabWidget", viewId = "tab_invoice", selected = false
            )
        )
        fields.add(fl(i++, "New tab", "New tab", clickable = true, cls = "android.widget.Button", viewId = "new_tab"))
        fields.add(
            fl(
                i++, "Email", emailText, editable = true,
                cls = "android.widget.EditText", viewId = "email_input", top = emailTop
            )
        )
        if (withOffer) {
            fields.add(
                fl(
                    i++, "Seasonal offer", "Seasonal offer", clickable = true,
                    cls = "android.widget.Button", viewId = "seasonal_offer"
                )
            )
        }
        fields.add(fl(i, "Continue", "Continue", clickable = true, cls = "android.widget.Button", viewId = "continue_button"))
        return readOf("com.android.chrome", fields)
    }

    private fun invoice(uploaded: Boolean): NovaBrowserJob.Read = readOf(
        "com.android.chrome",
        listOf(
            fl(0, "Portal — Invoice", "Portal — Invoice"),
            fl(
                1, "Catalogue", "Catalogue", clickable = true,
                cls = "android.widget.TabWidget", viewId = "tab_catalogue", selected = false
            ),
            fl(
                2, "Invoice", "Invoice", clickable = true,
                cls = "android.widget.TabWidget", viewId = "tab_invoice", selected = true
            ),
            fl(3, "New tab", "New tab", clickable = true, cls = "android.widget.Button", viewId = "new_tab"),
            fl(
                4, "Receipt upload", if (uploaded) "receipt.txt" else "Choose file",
                clickable = true, cls = "android.widget.Button", viewId = "receipt_upload"
            ),
            fl(
                5, "Download field guide", "Download field guide",
                clickable = true, cls = "android.widget.Button", viewId = "download_guide"
            ),
            fl(6, "Invoice total", "Invoice total: $42.00")
        )
    )

    private class AgentHands(
        var current: NovaBrowserJob.Read,
        private val filledPage: NovaBrowserJob.Read,
        private val mutatedPage: NovaBrowserJob.Read,
        private val invoicePage: NovaBrowserJob.Read,
        private val shiftPage: NovaBrowserJob.Read? = null
    ) : NovaBrowserJob.Hands {
        val tapLog = ArrayList<NovaAutoRun.FieldLine>()
        val typeLog = ArrayList<Pair<NovaAutoRun.FieldLine, String>>()
        var downloadTapped: Boolean = false
        private var pendingMutation: NovaBrowserJob.Read? = null
        private var readsSinceAction: Int = 0
        private var readCount: Int = 0

        override fun read(): NovaBrowserJob.Read {
            readCount++
            // The page moves between the engine's first read
            // (what the planner planned against) and the
            // pre-action fresh read: the second read serves
            // the shifted page.
            if (readCount == 2 && shiftPage != null) current = shiftPage
            readsSinceAction++
            val pending = pendingMutation
            if (pending != null && readsSinceAction >= 2) {
                current = pending
                pendingMutation = null
            }
            return current
        }

        override fun tap(field: NovaAutoRun.FieldLine): Boolean {
            tapLog.add(field)
            readsSinceAction = 0
            when (field.viewId) {
                "tab_invoice" -> current = invoicePage
                "download_guide" -> downloadTapped = true
            }
            return true
        }

        override fun type(field: NovaAutoRun.FieldLine, value: String, credential: Boolean): Boolean {
            typeLog.add(field to value)
            readsSinceAction = 0
            if (field.viewId == "email_input") {
                current = filledPage
                pendingMutation = mutatedPage
            }
            return true
        }

        override fun scrollDown(): Boolean = true
    }

    private class ScriptedPlanner(
        private val actions: List<NovaBrowserJob.PlannedAction>
    ) : NovaBrowserJob.Planner {
        private var i = 0
        override fun next(
            read: NovaBrowserJob.Read, summary: String, history: List<String>
        ): NovaBrowserJob.PlannedAction? =
            if (i < actions.size) actions[i++]
            else NovaBrowserJob.PlannedAction.Done("script exhausted")
    }

    private object NoInputParks : NovaBrowserJob.Parks {
        override fun approval(rec: NovaBrowserJob.BrowserJobRecord, label: String): Boolean = false
        override fun userInput(
            rec: NovaBrowserJob.BrowserJobRecord, challengeType: String, question: String
        ): NovaBrowserJob.ParkResult = NovaBrowserJob.ParkResult.Expired
    }

    private val FIXTURE_KEY: ByteArray = "agent-browser-fixture-key-not-real".toByteArray()

    @JvmStatic
    fun main(args: Array<String>) {
        val tmpDir = if (args.isNotEmpty()) File(args[0]) else File("/tmp")
        tmpDir.mkdirs()
        legPure()
        legMainFlow(tmpDir)
        legD2()
        println("AgentBrowserFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    private fun legPure() {
        val raw = "OK: structured screen read\n" +
            "FIELD idx=7 class=EditText editable=1 clickable=1 reserved=none label=\"Email\" hint=\"\" text=\"\" selected=0 enabled=1 focused=1 id=\"com.example:id/email_input\" bounds=0,600,800,690"
        val parsed = NovaAutoRun.parseStructured(raw)
        check(
            "A5: the structured parser carries view id + selected/enabled/focused",
            parsed.size == 1 && parsed[0].viewId == "com.example:id/email_input" &&
                parsed[0].selected == false && parsed[0].enabled && parsed[0].focused,
            parsed.toString()
        )

        val a1 = catalogueBase(emailTop = 400, emailText = "", withOffer = true, shifted = false)
        val a2 = catalogueBase(emailTop = 700, emailText = "", withOffer = true, shifted = true)
        val emailKeyA1 = NovaAgentBrowser.pageOf(a1).elements.first { it.viewId == "email_input" }.key
        val emailKeyA2 = NovaAgentBrowser.pageOf(a2).elements.first { it.viewId == "email_input" }.key
        check(
            "A5: an element key survives insertion + movement (no bounds, no snapshot idx)",
            emailKeyA1 == emailKeyA2,
            "$emailKeyA1 vs $emailKeyA2"
        )
        check(
            "A5: the agent page summary names elements by stable key",
            NovaAgentBrowser.pageOf(a1).summary().contains("[$emailKeyA1]")
        )

        val stillThere = NovaAgentBrowser.recovery(
            NovaAgentBrowser.pageOf(a1), NovaAgentBrowser.pageOf(a2), emailKeyA1
        )
        check(
            "A5: recovery re-resolves a surviving element from the fresh page",
            stillThere.decision == NovaAgentBrowser.RecoveryDecision.RE_RESOLVE &&
                stillThere.target?.field?.bounds?.get(1) == 700,
            stillThere.toString()
        )
        val gone = NovaAgentBrowser.recovery(
            NovaAgentBrowser.pageOf(a1),
            NovaAgentBrowser.pageOf(catalogueBase(400, "", withOffer = false, shifted = false)),
            NovaAgentBrowser.pageOf(a1).elements.first { it.viewId == "seasonal_offer" }.key
        )
        check(
            "A5: recovery replans when the element vanishes from a recognisable page",
            gone.decision == NovaAgentBrowser.RecoveryDecision.REPLAN && gone.target == null,
            gone.toString()
        )
        val alien = readOf(
            "com.android.chrome",
            listOf(
                fl(0, "Bank sign in", "Bank sign in"),
                fl(1, "Username", "", editable = true, viewId = "bank_user"),
                fl(2, "Password", "", editable = true, reserved = "password", viewId = "bank_pass")
            )
        )
        val wall = NovaAgentBrowser.recovery(
            NovaAgentBrowser.pageOf(a1), NovaAgentBrowser.pageOf(alien), emailKeyA1
        )
        check(
            "A5: recovery names a wall when the surface is no longer recognisable",
            wall.decision == NovaAgentBrowser.RecoveryDecision.WALL && wall.target == null,
            wall.toString()
        )

        val bytes = "fixture".toByteArray()
        val expectation = NovaAgentBrowser.TransferExpectation(
            NovaAgentBrowser.TransferKind.DOWNLOAD, "field-guide.pdf",
            expectedBytes = bytes.size.toLong(), expectedSha256 = NovaAgentBrowser.sha256(bytes)
        )
        check(
            "A5: transfer verification accepts exact name + bytes + hash and rejects a wrong hash",
            NovaAgentBrowser.transferVerified(
                expectation,
                NovaAgentBrowser.TransferObservation(
                    NovaAgentBrowser.TransferState.COMPLETE, "field-guide.pdf",
                    bytes.size.toLong(), NovaAgentBrowser.sha256(bytes)
                )
            ) && !NovaAgentBrowser.transferVerified(
                expectation,
                NovaAgentBrowser.TransferObservation(
                    NovaAgentBrowser.TransferState.COMPLETE, "field-guide.pdf",
                    bytes.size.toLong(), NovaAgentBrowser.sha256("other".toByteArray())
                )
            )
        )
    }

    private fun legMainFlow(tmpDir: File) {
        val a1 = catalogueBase(emailTop = 400, emailText = "", withOffer = true, shifted = false)
        val shiftedPage = catalogueBase(emailTop = 700, emailText = "", withOffer = true, shifted = true)
        val filled = catalogueBase(emailTop = 700, emailText = "ada@example.invalid", withOffer = true, shifted = true)
        val mutated = catalogueBase(emailTop = 700, emailText = "ada@example.invalid", withOffer = false, shifted = true)
        val invoicePage = invoice(uploaded = false)
        val uploadedPage = invoice(uploaded = true)
        val hands = AgentHands(a1, filled, mutated, invoicePage, shiftPage = shiftedPage)

        val emailKey = NovaAgentBrowser.pageOf(a1).elements.first { it.viewId == "email_input" }.key
        val offerKey = NovaAgentBrowser.pageOf(filled).elements.first { it.viewId == "seasonal_offer" }.key
        val uploadKey = NovaAgentBrowser.pageOf(invoicePage).elements.first { it.viewId == "receipt_upload" }.key
        val downloadBytes = "agent browser download fixture".toByteArray()
        val downloadSha = NovaAgentBrowser.sha256(downloadBytes)

        val transfers = object : NovaAgentBrowser.TransferPort {
            override fun observe(
                expectation: NovaAgentBrowser.TransferExpectation
            ): NovaAgentBrowser.TransferObservation {
                if (!hands.downloadTapped) {
                    return NovaAgentBrowser.TransferObservation(
                        NovaAgentBrowser.TransferState.IN_PROGRESS,
                        expectation.displayName, detail = "the fixture download has not started"
                    )
                }
                val out = File(tmpDir, expectation.displayName)
                out.writeBytes(downloadBytes)
                return NovaAgentBrowser.TransferObservation(
                    NovaAgentBrowser.TransferState.COMPLETE,
                    expectation.displayName, downloadBytes.size.toLong(), downloadSha,
                    "landed in the fixture download directory"
                )
            }

            override fun chooseUpload(displayName: String): Boolean {
                if (displayName != "receipt.txt") return false
                hands.current = uploadedPage
                return true
            }
        }

        val events = ArrayList<JSONObject>()
        val rec = NovaBrowserJob.BrowserJobRecord(
            jobId = "job-agent-browser", profile = NovaBrowserJob.DEFAULT_PROFILE,
            target = "fixture portal"
        )
        val engine = NovaBrowserJob.Engine(
            hands = hands,
            planner = ScriptedPlanner(
                listOf(
                    NovaBrowserJob.PlannedAction.ElementFill(emailKey, "ada@example.invalid"),
                    NovaBrowserJob.PlannedAction.ElementTap(offerKey),
                    NovaBrowserJob.PlannedAction.SwitchTab("Invoice"),
                    NovaBrowserJob.PlannedAction.Download("field-guide.pdf", downloadBytes.size.toLong(), downloadSha),
                    NovaBrowserJob.PlannedAction.Upload(uploadKey, "receipt.txt"),
                    NovaBrowserJob.PlannedAction.Done("agent browser flow complete")
                )
            ),
            parks = NoInputParks,
            transfers = transfers,
            approvalKey = FIXTURE_KEY,
            audit = { events.add(it) },
            heartbeat = {},
            sleep = {}
        )
        val result = engine.run(rec)

        check(
            "A1/A2/A3: the agent-browser flow completes end to end",
            result.outcome == NovaBrowserJob.OUTCOME_DONE, result.detail
        )
        check(
            "A1: the fill acted on the fresh moved Email field (top=700), not the planned one (top=400)",
            hands.typeLog.size == 1 && hands.typeLog[0].first.bounds[1] == 700 &&
                hands.typeLog[0].second == "ada@example.invalid",
            hands.typeLog.toString()
        )
        check(
            "A2: the vanished offer was never tapped after the page changed",
            hands.tapLog.none { it.viewId == "seasonal_offer" },
            hands.tapLog.map { it.viewId }.toString()
        )
        check(
            "A3: the named Invoice tab was switched by its element",
            hands.tapLog.any { it.viewId == "tab_invoice" },
            hands.tapLog.map { it.viewId }.toString()
        )
        val landed = File(tmpDir, "field-guide.pdf")
        check(
            "A3: the download landed where the job expects it, byte-for-byte",
            landed.isFile && landed.readBytes().contentEquals(downloadBytes),
            landed.absolutePath
        )
        check(
            "A3: the checkpoint records download + upload complete and the Invoice tab active",
            rec.agentCheckpoint.downloadState == "COMPLETE" &&
                rec.agentCheckpoint.uploadState == "COMPLETE" &&
                rec.agentCheckpoint.activeTabTitle == "Invoice" &&
                rec.agentCheckpoint.recoveryCount >= 1,
            rec.agentCheckpoint.toString()
        )
        val roundTripped = NovaBrowserJob.BrowserJobRecord.fromJson(rec.toJson())
        check(
            "A3: the long-job checkpoint survives the record's JSON round-trip",
            roundTripped.agentCheckpoint.downloadState == "COMPLETE" &&
                roundTripped.agentCheckpoint.uploadState == "COMPLETE" &&
                roundTripped.agentCheckpoint.activeTabTitle == "Invoice" &&
                roundTripped.agentCheckpoint.lastAction == "upload",
            roundTripped.agentCheckpoint.toString()
        )
        check(
            "A3: verified step audit events were emitted and validate",
            events.isNotEmpty() && events.all { NovaSlot65Audit.validate(it).isEmpty() } &&
                events.any { it.optString("event") == "browser_step_executed" && it.optBoolean("verified") },
            events.toString()
        )
    }

    private fun legD2() {
        val checkout = readOf(
            "com.android.chrome",
            listOf(
                fl(0, "Fixture Store — Checkout", "Fixture Store — Checkout"),
                fl(1, "Total", "Total: $42.00"),
                fl(2, "Order now", "Order now", clickable = true, cls = "android.widget.Button", viewId = "order_now")
            )
        )
        val orderKey = NovaAgentBrowser.pageOf(checkout).elements.first { it.viewId == "order_now" }.key

        run {
            val hands = AgentHands(checkout, checkout, checkout, checkout)
            val rec = NovaBrowserJob.BrowserJobRecord(
                jobId = "job-agent-d2-tap", profile = NovaBrowserJob.DEFAULT_PROFILE,
                target = "fixture store"
            )
            val result = NovaBrowserJob.Engine(
                hands = hands,
                planner = ScriptedPlanner(listOf(NovaBrowserJob.PlannedAction.ElementTap(orderKey))),
                parks = NoInputParks,
                approvalKey = FIXTURE_KEY,
                audit = {},
                heartbeat = {},
                sleep = {}
            ).run(rec)
            check(
                "A4: an element tap on the order control is refused — no hand moves",
                result.outcome == NovaBrowserJob.OUTCOME_BLOCKED && hands.tapLog.isEmpty(),
                "outcome=${result.outcome} taps=${hands.tapLog}"
            )
        }

        run {
            val hands = AgentHands(checkout, checkout, checkout, checkout)
            val rec = NovaBrowserJob.BrowserJobRecord(
                jobId = "job-agent-d2-commit", profile = NovaBrowserJob.DEFAULT_PROFILE,
                target = "fixture store"
            )
            val commit = NovaBrowserJob.PlannedAction.Commit(
                target = "Order now", merchant = "Fixture Store",
                totalText = "$42.00", totalUsd = 42.0,
                destination = "1 Main St", paymentSummary = "•••• 4242"
            )
            val result = NovaBrowserJob.Engine(
                hands = hands,
                planner = ScriptedPlanner(listOf(commit)),
                parks = NoInputParks,
                approvalKey = FIXTURE_KEY,
                audit = {},
                heartbeat = {},
                sleep = {}
            ).run(rec)
            check(
                "A4: a staged commit with the gate denied settles blocked and taps nothing",
                result.outcome == NovaBrowserJob.OUTCOME_BLOCKED && hands.tapLog.isEmpty(),
                "outcome=${result.outcome} taps=${hands.tapLog}"
            )
        }
    }
}
