package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Vc129BookFixture — host proof for vc129 (THE BOOK;
 * INSPECTION-AND-DESIGN.md §11, legs B1–B14):
 *
 *  B1 store truth (records created through the seams; a
 *     FRESH load of the store file on disk shows each
 *     record whole — deals, tasks, timeline);
 *  B2 derivations exact (pipeline stage totals + worth in
 *     cents, last stage excluded; null-amount deals counted
 *     and adding 0; gone-quiet at the 7-day boundary ±1 ms;
 *     contact kinds only — a system entry never refreshes
 *     contact; a Done-stage (last-stage) customer never
 *     reads quiet);
 *  B3 due lines (today / overdue / done filtering under
 *     NovaDueDate.readDueAt's law; a 0 or absent dueAt
 *     never surfaces as a date);
 *  B4 planner leg (planBookDueReminders + the 5-arg pass:
 *     deterministic due-<taskId> ids; a cancelled plan
 *     stays cancelled; past-due counted skipped-past;
 *     timeMin replaces the 09:00 offset for book tasks
 *     ONLY — a goal keeps 09:00; syncPlannedReminders
 *     creates through the shipped path and the created
 *     row carries source "book" through the
 *     NovaReminderSource write/read round-trip. The bridge
 *     alarm + wake legs of the creation path are
 *     device-side: the host bridge is a shim that records
 *     no alarm, so the host pin is the planner + the
 *     created reminders[] row, named here plainly);
 *  B5 mail classify + idempotency (exact address match
 *     files; case/whitespace variants normalize to the
 *     same match; a name-only from files NOTHING and
 *     suggests nothing — classify reads Ignore; one
 *     address on two records → Suggest, files nowhere;
 *     thread match onto a single-record thread files; a
 *     split thread suggests; her own verified address
 *     ignores; the same item filed twice files ONCE via
 *     bookFiledMail);
 *  B6 THE HONESTY GATE: (a) a book send whose mail seam
 *     refuses files NO timeline entry and the refusal IS
 *     the result — driven through NovaBookTool's send op
 *     on host. HOST LIMIT, named plainly: the host vault
 *     yields no mail key (the shim bridge's decrypt reads
 *     BLOCKED by design), so NovaMail.sendMessage refuses
 *     at its precondition, BEFORE NovaGate is reached —
 *     the gate-refusal sub-leg is therefore seam-pinned
 *     (NovaGate set to "never" reads DENY_NEVER through
 *     the real awaitApproval, and NovaMail's source pins
 *     the gate inside sendMessageInternal ahead of any
 *     HTTP), while the executed sub-leg proves the rule
 *     that matters on every refusal flavour: a Refused
 *     result files nothing. (b) The HTTP-500 sub-leg is
 *     seam-pinned for the same host reason (no key, no
 *     transport is ever reached — a counting
 *     transportOverride proves zero HTTP on the refusal
 *     path); the source pins show a parse/HTTP failure
 *     returns Refused and the tool files only in its Ok
 *     arm. (c) Every email_in entry's mailMessageId is a
 *     member of the parsed item set the filing seam
 *     received. (d) A log call naming an email kind is
 *     refused with its reason, nothing written — and
 *     NovaBook.appendEntry itself refuses the email kinds
 *     (null, no write). (e) SOURCE SCAN (the
 *     ChatSeamsFixture precedent): the construction sites
 *     for email_out / email_in timeline entries are
 *     exactly NovaBook.fileEmailOut and
 *     NovaBookMail.fileInbound — the scan counts the
 *     entry-building `.put("kind", "email_*")` sites
 *     across the whole source tree and fails if a third
 *     construction appears;
 *  B7 unknown-sender gate (a suggestion row exists; NO
 *     customer created; NO timeline entry anywhere;
 *     dismissal stored — the same message never
 *     re-suggests);
 *  B8 CARD PARITY (for a fixed book, NovaBookCardLines
 *     output for customer / record / pipeline / due; the
 *     tab page and the chat card both consume the seam
 *     and neither shapes lines privately — source scans;
 *     a record mutated between two renders changes the
 *     card's lines — the live-read proof);
 *  B9 flows (the setup machine walks every state incl.
 *     the rename branch and the contacts-no branch; a
 *     half-done draft resumes at its step; the add
 *     machine incl. all three DUP_DECIDE legs; merge
 *     preserves both timelines on the survivor with the
 *     merge named). HOST LIMIT, named plainly: the flow
 *     entries that take an Activity (startSetup /
 *     startAdd / startAddFromSuggestion — the tab doors
 *     and the suggestion card's button) are out of host
 *     reach, so the machines are driven at their seam
 *     level: chat answers through NovaBookFlow.handleAnswer (build 65 re-drive: tryHandle is the cancel-claiming door)
 *     (the shipped door hook), flows seeded through the
 *     store-backed draft the machine itself persists, and
 *     the suggestion-prefilled entry pinned by source
 *     scan + a draft seeded exactly as that entry seeds
 *     it, walked to completion;
 *  B10 permission gates (the contactsReader seam: Gate 1
 *     "no" → the reader is never invoked (counting fake);
 *     Gate 2 Blocked fake → no customers, setup completes,
 *     the refusal text in chat is the fake's own wording;
 *     a record with no number → the data seam carries no
 *     number, the page carries the disabled-reason line
 *     "No number on this record", and the tool layer
 *     holds no dialling path);
 *  B11 notification leg (a due book task plans + creates
 *     with source "book" — the B4 sync leg; the pure
 *     parsing seam NovaNotify.openBookCustomerFor: a book
 *     ref → its customerId, non-book / malformed → null;
 *     NovaReminderReceiver carries the extra — source
 *     scan, the receiver itself being device-side);
 *  B12 seats + budget (toolNamesForSeat contains book
 *     for PLANNING / WORKING / PHONE / VOICE / LOCAL, NOT
 *     WORKER; ALL_TOOL_NAMES counts 26 on this base with
 *     book last; OA + Gemini declarations resolve for
 *     book and declare every argument NovaBookTool's
 *     executor reads; every seat's measured OA total ≤
 *     TOOLS_BUDGET_CHARS, recomputed in-fixture through
 *     NovaBrains.oaToolsForSeat — the same measurement
 *     the integration harness ran; classifyToolCall valve
 *     coherence for book; the LOCAL leg in vc128's form:
 *     advertised in the local declarations, the on-device
 *     gate not yet re-run for book — pinned as-is);
 *  B13 regressions ride the battery (the runner runs all
 *     suites) — no legs here;
 *  B14 standing gates (prohibited-name scan over the
 *     book sources + book.md, in Vc98NoMuseDocsFixture's
 *     form with its functional-form dispositions; census:
 *     assets/docs counts 38 in THIS tree and index.md
 *     lists book.md — the freeze-time 39 is the fence's
 *     note, not this fixture's claim; the "four tabs"
 *     grep leg clean outside updates.md's dated history;
 *     the ic_tab_book drawable exists).
 *
 * The store is a throwaway NovaStore in a temp dir — the
 * house pattern (ChatMsgFixture / Vc128ChatEditFixture).
 *
 * Usage: Vc129BookFixture <tempdir> <treeRoot>
 */
object Vc129BookFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean, detail: Any? = "") {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    private lateinit var tree: File
    private lateinit var srcDir: File
    private var chatId: String = ""

    private fun timeline(c: JSONObject): JSONArray =
        c.optJSONArray("timeline") ?: JSONArray()

    private fun entriesOfKind(c: JSONObject, kind: String): List<JSONObject> {
        val out = mutableListOf<JSONObject>()
        val arr = timeline(c)
        for (i in 0 until arr.length()) {
            val e = arr.optJSONObject(i) ?: continue
            if (e.optString("kind", "") == kind) out.add(e)
        }
        return out
    }

    private fun allCustomers(): List<JSONObject> {
        val out = mutableListOf<JSONObject>()
        val arr = NovaBook.customers()
        for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { out.add(it) }
        return out
    }

    private fun mailItem(
        id: String, thread: String, from: String,
        subject: String = "Hello", preview: String = "a preview"
    ): NovaMail.MailItem =
        NovaMail.MailItem(id, thread, from, "nova@agentmail.to", subject, "2026-11-20", emptyList(), preview)

    private fun src(name: String): String = File(srcDir, name).readText(Charsets.UTF_8)

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        File(dir, "nova_store").mkdirs()
        tree = File(args[1])
        srcDir = File(tree, "project/src/com/nova/agent")

        NovaStore.init(dir)
        val chat = NovaChat.newChat()
        chatId = chat.optString("id", "")

        // The business's stages — setup's usual four, put
        // through the profile object the seams read.
        NovaBook.profile().put(
            "stages",
            JSONArray(listOf("New", "Quoted", "Booked", "Done"))
        )
        // Her own verified address, through the settings
        // surface NovaSettingsEmail.verifiedAddress reads —
        // classify's own-address leg (B5) keys on it.
        NovaStore.settings().put(NovaSettingsEmail.KEY_ADDRESS, "nova@agentmail.to")
        NovaStore.saveNow()

        val maria = b1StoreTruth()
        b2Derivations()
        b3DueLines()
        b5Classify(maria)
        b6HonestyGate(maria)
        b7UnknownSender()
        b8CardParity(maria)
        b4Planner()
        b11NotificationParsing()
        b9Flows()
        b10PermissionGates()
        b12SeatsAndBudget()
        b14StandingGates()

        println("VC129-BOOK: $checks checks, $failures failures")
        if (failures > 0) {
            println("VC129-BOOK: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC129-BOOK FIXTURE: ALL PASS")
    }

    // ---------- B1: store truth ----------

    private fun b1StoreTruth(): JSONObject {
        val c = NovaBook.addCustomer(
            "Maria Lopez", "Bright Corner Café",
            listOf(" Maria@Cafe.com "), listOf("555-0100"), "chat", null
        )
        val cid = c.optString("id", "")
        check("B1: addCustomer returns a record with an id", cid.isNotEmpty())
        check(
            "B1: the stored email is normalised (trimmed, lowercased)",
            c.optJSONArray("emails")?.optString(0) == "maria@cafe.com",
            "emails=${c.optJSONArray("emails")}"
        )
        val deal = NovaBook.addDeal(cid, "Patio install", 1, 250_000L, null)
        check("B1: addDeal lands on the record", deal != null && deal.optString("title") == "Patio install")
        val task = NovaBook.addTask(cid, "Call to confirm", NovaDueDate.startOfDay(System.currentTimeMillis()), null)
        check("B1: addTask lands on the record", task != null)
        val entry = NovaBook.appendEntry(c, "call", "Spoke about the patio", "owner", null)
        check("B1: appendEntry files a call entry", entry != null && entry.optString("kind") == "call")

        // A FRESH load from the file on disk — never the
        // in-memory root.
        val disk = JSONObject(NovaStore.currentFile()!!.readText(Charsets.UTF_8))
        val arr = disk.optJSONArray("bookCustomers")
        var found: JSONObject? = null
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val r = arr.optJSONObject(i) ?: continue
                if (r.optString("id") == cid) found = r
            }
        }
        check("B1: a fresh load of the store file shows the record", found != null)
        val f = found!!
        check(
            "B1: the disk record is whole — deal with its amount in cents",
            f.optJSONArray("deals")?.length() == 1 &&
                f.optJSONArray("deals")?.optJSONObject(0)?.optString("title") == "Patio install" &&
                NovaBook.dealAmountCents(f.optJSONArray("deals")!!.optJSONObject(0)) == 250_000L
        )
        check(
            "B1: the disk record is whole — task and timeline ride it",
            f.optJSONArray("tasks")?.length() == 1 &&
                f.optJSONArray("tasks")?.optJSONObject(0)?.optString("text") == "Call to confirm" &&
                f.optJSONArray("timeline")?.length() == 1 &&
                f.optJSONArray("timeline")?.optJSONObject(0)?.optString("kind") == "call"
        )
        return c
    }

    // ---------- B2: derivations exact ----------

    private fun b2Derivations() {
        val stripBefore = NovaBook.pipelineStripData()
        val worthBefore = NovaBook.pipelineWorthCents()
        val c = NovaBook.addCustomer("Totals Case", "Totals Co", emptyList(), emptyList(), "chat", null)
        val cid = c.optString("id", "")
        NovaBook.addDeal(cid, "Stage zero priced", 0, 10_000L, null)
        NovaBook.addDeal(cid, "Stage zero unpriced", 0, null, null)
        NovaBook.addDeal(cid, "Stage one priced", 1, 5_000L, null)
        NovaBook.addDeal(cid, "Won deal", 3, 99_900L, null)
        val strip = NovaBook.pipelineStripData()
        check(
            "B2: stage totals exact in cents — a null-amount deal counts in its stage and adds 0",
            strip[0].count - stripBefore[0].count == 2 &&
                strip[0].totalCents - stripBefore[0].totalCents == 10_000L &&
                strip[1].count - stripBefore[1].count == 1 &&
                strip[1].totalCents - stripBefore[1].totalCents == 5_000L,
            "strip=$strip before=$stripBefore"
        )
        check(
            "B2: the pipeline worth excludes the last stage exactly",
            NovaBook.pipelineWorthCents() - worthBefore == 15_000L,
            "worth=${NovaBook.pipelineWorthCents()} before=$worthBefore"
        )

        // Gone quiet at the boundary, ±1 ms.
        val t0 = 1_700_000_000_000L
        val q = NovaBook.addCustomer("Quiet Case", "", emptyList(), emptyList(), "chat", null)
        NovaBook.addDeal(q.optString("id", ""), "Open deal", 0, 1_000L, null)
        timeline(q).put(
            JSONObject().put("id", "fx-q1").put("ts", t0).put("kind", "call")
                .put("text", "A call").put("by", "owner").put("ref", JSONObject())
        )
        check(
            "B2: lastContactAt is the contact entry's ts",
            NovaBook.lastContactAt(q) == t0, "last=${NovaBook.lastContactAt(q)}"
        )
        check(
            "B2: at exactly 7 days the customer is NOT quiet; 1 ms past, quiet",
            !NovaBook.isQuiet(q, t0 + NovaBook.QUIET_MS) &&
                NovaBook.isQuiet(q, t0 + NovaBook.QUIET_MS + 1)
        )
        // A system entry never refreshes contact.
        timeline(q).put(
            JSONObject().put("id", "fx-q2").put("ts", t0 + NovaBook.QUIET_MS + 5_000L)
                .put("kind", "system").put("text", "Bookkeeping").put("by", "nova").put("ref", JSONObject())
        )
        check(
            "B2: a system entry never refreshes contact — lastContactAt stands, quiet stands",
            NovaBook.lastContactAt(q) == t0 &&
                NovaBook.isQuiet(q, t0 + NovaBook.QUIET_MS + 5_000L)
        )
        // No contact entries at all reads from createdAt.
        val fresh = NovaBook.addCustomer("Fresh Case", "", emptyList(), emptyList(), "chat", null)
        NovaBook.addDeal(fresh.optString("id", ""), "Open deal", 0, null, null)
        val created = fresh.optLong("createdAt", 0L)
        check(
            "B2: with no contact entries, quiet is measured from createdAt",
            NovaBook.lastContactAt(fresh) == created &&
                !NovaBook.isQuiet(fresh, created + NovaBook.QUIET_MS) &&
                NovaBook.isQuiet(fresh, created + NovaBook.QUIET_MS + 1)
        )
        // A Done-stage (last-stage) customer never reads quiet.
        val done = NovaBook.addCustomer("Done Case", "", emptyList(), emptyList(), "chat", null)
        NovaBook.addDeal(done.optString("id", ""), "Won deal", 3, 2_000L, null)
        timeline(done).put(
            JSONObject().put("id", "fx-q3").put("ts", t0).put("kind", "call")
                .put("text", "An old call").put("by", "owner").put("ref", JSONObject())
        )
        check(
            "B2: a customer whose only deal is in the last stage never reads quiet",
            !NovaBook.hasOpenDeal(done) && !NovaBook.isQuiet(done, t0 + NovaBook.QUIET_MS * 10)
        )
    }

    // ---------- B3: due lines ----------

    private fun b3DueLines() {
        val now = System.currentTimeMillis()
        val today = NovaDueDate.startOfDay(now)
        val c = NovaBook.addCustomer("Due Case", "", emptyList(), emptyList(), "chat", null)
        val cid = c.optString("id", "")
        NovaBook.addTask(cid, "Due today task", today, null)
        NovaBook.addTask(cid, "Overdue task", today - 86_400_000L, null)
        NovaBook.addTask(cid, "Future task", today + 86_400_000L, null)
        val doneTask = NovaBook.addTask(cid, "Done today task", today, null)!!
        NovaBook.completeTask(cid, doneTask.optString("id", ""))
        NovaBook.addTask(cid, "Undated task", null, null)
        val zeroTask = NovaBook.addTask(cid, "Zero-dated task", null, null)!!
        zeroTask.put("dueAt", 0)

        val due = NovaBook.dueTasks(now).filter { it.customer.optString("id") == cid }
        check(
            "B3: dueTasks surfaces exactly today's + the overdue task for the record",
            due.size == 2 && due.map { it.task.optString("text") }.toSet() ==
                setOf("Due today task", "Overdue task"),
            "due=${due.map { it.task.optString("text") }}"
        )
        check(
            "B3: the overdue flag marks only the past-due task",
            due.first { it.task.optString("text") == "Overdue task" }.overdue &&
                !due.first { it.task.optString("text") == "Due today task" }.overdue
        )
        check(
            "B3: readDueAt's law — 0 and absent never read as a date",
            NovaDueDate.readDueAt(JSONObject().put("dueAt", 0)) == null &&
                NovaDueDate.readDueAt(JSONObject()) == null &&
                NovaDueDate.readDueAt(zeroTask) == null
        )
        val lines = NovaBookCardLines.dueLines(now).filter { it.contains("Due Case") }
        check(
            "B3: the due lines name both tasks, the overdue one said as overdue",
            lines.size == 2 && lines.any { it.contains("Overdue task") && it.contains("overdue") } &&
                lines.any { it.contains("Due today task") },
            "lines=$lines"
        )
    }

    // ---------- B5: classify + idempotency ----------

    private fun b5Classify(maria: JSONObject) {
        val mariaId = maria.optString("id", "")
        val received = mutableListOf<String>()

        val exact = mailItem("m1", "", "Maria Lopez <Maria@Cafe.com>")
        received.add(exact.messageId)
        val clsExact = NovaBookMail.classify(exact)
        check(
            "B5: an exact address match classifies File onto the record",
            clsExact is NovaBookMail.Classify.File && clsExact.customerId == mariaId,
            "classify=$clsExact"
        )
        check(
            "B5: filing the exact match lands an email_in entry carrying the item's message id",
            NovaBookMail.fileInbound(exact, maria) &&
                entriesOfKind(maria, "email_in").any {
                    it.optJSONObject("ref")?.optString("mailMessageId") == "m1"
                }
        )
        check(
            "B5: the same item filed twice files ONCE (bookFiledMail idempotency)",
            !NovaBookMail.fileInbound(exact, maria) &&
                entriesOfKind(maria, "email_in").count {
                    it.optJSONObject("ref")?.optString("mailMessageId") == "m1"
                } == 1
        )

        val variant = mailItem("m2", "", "  MARIA@CAFE.COM ")
        received.add(variant.messageId)
        val clsVariant = NovaBookMail.classify(variant)
        check(
            "B5: case/whitespace variants normalize to the same match",
            clsVariant is NovaBookMail.Classify.File && clsVariant.customerId == mariaId,
            "classify=$clsVariant"
        )
        NovaBookMail.fileInbound(variant, maria)

        val nameOnly = mailItem("m3", "", "Maria Lopez")
        received.add(nameOnly.messageId)
        val suggBefore = NovaBook.suggestions().length()
        check(
            "B5: a name-only from files NOTHING and suggests nothing (Ignore — no address, no thread)",
            NovaBookMail.classify(nameOnly) is NovaBookMail.Classify.Ignore &&
                NovaBook.suggestions().length() == suggBefore &&
                allCustomers().none { cust ->
                    (0 until timeline(cust).length()).any {
                        timeline(cust).optJSONObject(it)?.optJSONObject("ref")
                            ?.optString("mailMessageId") == "m3"
                    }
                }
        )

        val dupA = NovaBook.addCustomer("Shared A", "", listOf("shared@x.com"), emptyList(), "chat", null)
        val dupB = NovaBook.addCustomer("Shared B", "", listOf("shared@x.com"), emptyList(), "chat", null)
        val amb = mailItem("m4", "", "Someone <shared@x.com>")
        received.add(amb.messageId)
        check(
            "B5: one address on two records → Suggest, files nowhere",
            NovaBookMail.classify(amb) is NovaBookMail.Classify.Suggest &&
                entriesOfKind(dupA, "email_in").isEmpty() && entriesOfKind(dupB, "email_in").isEmpty()
        )

        // Thread match: a filed entry carries thread th-1
        // on Maria's record alone — a reply from a
        // colleague's address files there.
        val seedThread = mailItem("m6", "th-1", "Maria <maria@cafe.com>")
        received.add(seedThread.messageId)
        NovaBookMail.fileInbound(seedThread, maria)
        val reply = mailItem("m7", "th-1", "Colleague <colleague@other.com>")
        received.add(reply.messageId)
        val clsThread = NovaBookMail.classify(reply)
        check(
            "B5: a thread match onto a single-record thread files onto that record",
            clsThread is NovaBookMail.Classify.File && clsThread.customerId == mariaId,
            "classify=$clsThread"
        )
        NovaBookMail.fileInbound(reply, maria)
        // Split the thread across a second record — now it
        // suggests.
        val splitSeed = mailItem("m8", "th-1", "Shared A <shared@x.com>")
        received.add(splitSeed.messageId)
        NovaBookMail.fileInbound(splitSeed, dupA)
        val splitItem = mailItem("m9", "th-1", "Third <third@other.com>")
        received.add(splitItem.messageId)
        check(
            "B5: a thread split across records suggests, files nowhere",
            NovaBookMail.classify(splitItem) is NovaBookMail.Classify.Suggest,
            "classify=${NovaBookMail.classify(splitItem)}"
        )

        val own = mailItem("m10", "", "Nova <nova@agentmail.to>")
        received.add(own.messageId)
        check(
            "B5: her own verified address ignores",
            NovaBookMail.classify(own) is NovaBookMail.Classify.Ignore
        )

        // B6(c) rides here, where the filing happened: every
        // email_in entry in the book names a message id from
        // the parsed item set this seam received.
        val filedIds = mutableListOf<String>()
        for (cust in allCustomers()) {
            for (e in entriesOfKind(cust, "email_in")) {
                filedIds.add(e.optJSONObject("ref")?.optString("mailMessageId") ?: "")
            }
        }
        check(
            "B6(c): every email_in entry's mailMessageId is a member of the parsed item set the hook received",
            filedIds.isNotEmpty() && filedIds.all { it in received },
            "filed=$filedIds received=$received"
        )
    }

    // ---------- B6: THE HONESTY GATE ----------

    private fun b6HonestyGate(maria: JSONObject) {
        // (d) A log call naming an email kind is refused
        // with its reason, nothing written.
        val beforeD = timeline(maria).length()
        val logOut = NovaBookTool.execute(
            JSONObject().put("operation", "log").put("customer", "Maria Lopez")
                .put("kind", "email_out").put("text", "a send that never happened"),
            chatId
        )
        val logIn = NovaBookTool.execute(
            JSONObject().put("operation", "log").put("customer", "Maria Lopez")
                .put("kind", "email_in").put("text", "a receipt that never happened"),
            chatId
        )
        check(
            "B6(d): a log naming an email kind is refused with its reason, nothing filed",
            logOut.startsWith("Book: ") && logOut.contains("email entries are born only in the mail seams") &&
                logIn.startsWith("Book: ") && timeline(maria).length() == beforeD,
            "out=$logOut in=$logIn"
        )
        check(
            "B6(d): NovaBook.appendEntry itself refuses the email kinds (null, no write) — the backstop seam",
            NovaBook.appendEntry(maria, "email_out", "x", "owner", null) == null &&
                NovaBook.appendEntry(maria, "email_in", "x", "owner", null) == null &&
                timeline(maria).length() == beforeD
        )

        // (a) A book send whose seam refuses files NO entry
        // and the refusal IS the result. The gate sub-leg is
        // driven at its real seam (NovaGate in its refused
        // state reads DENY_NEVER); the tool-level drive runs
        // in the host's forced refusal state — see the file
        // header for the named host limit.
        NovaGate.setMode("messages", "never")
        check(
            "B6(a): the gate seam in its refused state — awaitApproval(messages) reads DENY_NEVER",
            NovaGate.awaitApproval("messages", "fixture send") == NovaGate.Verdict.DENY_NEVER
        )
        NovaStore.settings().put("agentMailKey", "fx-key")
        NovaStore.settings().put(NovaSettingsEmail.KEY_VERIFIED, true)
        NovaStore.saveNow()
        var httpCalls = 0
        NovaMail.transportOverride = { _, _, _ -> httpCalls++; 500 to "{}" }
        val beforeA = entriesOfKind(maria, "email_out").size
        val sendResult = NovaBookTool.execute(
            JSONObject().put("operation", "send").put("customer", "Maria Lopez")
                .put("subject", "Following up").put("text", "Checking in on the patio."),
            chatId
        )
        check(
            "B6(a): a refused book send files NO email_out entry — the refusal is the result",
            entriesOfKind(maria, "email_out").size == beforeA &&
                (sendResult == NovaMail.NOT_CONNECTED_RESULT || sendResult.contains("not sent", ignoreCase = true)),
            "result=$sendResult"
        )
        check(
            "B6(b): no HTTP was reached on the refusal path (the counting transport seam never fired)",
            httpCalls == 0, "httpCalls=$httpCalls"
        )
        NovaMail.transportOverride = null
        NovaGate.setMode("messages", "ask")

        // (a)/(b) source pins: the tool files only in the
        // send seam's Ok arm, and the seam returns Refused
        // on gate refusal and on a failed/unparsed send,
        // ahead of any filing.
        val toolSrc = src("NovaBookTool.kt")
        val okArm = toolSrc.indexOf("is NovaMail.SendMessageResult.Ok")
        check(
            "B6(a): NovaBookTool files email_out exactly once, inside the send seam's Ok arm only",
            toolSrc.split("fileEmailOut").size - 1 == 1 && okArm >= 0 &&
                toolSrc.indexOf("fileEmailOut", okArm) > okArm,
            "sites=${toolSrc.split("fileEmailOut").size - 1}"
        )
        val mailSrc = src("NovaMail.kt")
        // LD-4 re-pin (2026-11-22, prepared lane): the seam's
        // gate call is gateVerdict(label) since LD-4 (the send
        // packet needs the verdict itself; gateOrRefusal
        // delegates to it). The pinned fact is unchanged: the
        // seam refuses on the gate's verdict — with the shipped
        // refusal text — and on a failed/unparsed send, ahead
        // of any filing.
        check(
            "B6(b): the send seam refuses on the gate and on a failed send before any filing (gateOrRefusal + parse Refused inside sendMessageInternal)",
            mailSrc.contains("val verdict = gateVerdict(label)") &&
                mailSrc.contains("return SendMessageResult.Refused(\"Email not sent — \${NovaGate.refusalText(verdict, \"Sending messages & email\")}.\")") &&
                mailSrc.contains("return SendMessageResult.Refused(\"Email not sent — \${parsed.reason}.")
        )

        // (e) SOURCE SCAN: the construction sites for
        // email_out / email_in timeline entries are exactly
        // the two mail seams. The scan counts the
        // entry-building puts across every Kotlin source in
        // the tree and fails if a third construction
        // appears anywhere.
        val outSites = mutableListOf<String>()
        val inSites = mutableListOf<String>()
        srcDir.listFiles { f -> f.extension == "kt" }?.forEach { f ->
            val text = f.readText(Charsets.UTF_8)
            repeat(text.split(".put(\"kind\", \"email_out\")").size - 1) { outSites.add(f.name) }
            repeat(text.split(".put(\"kind\", \"email_in\")").size - 1) { inSites.add(f.name) }
        }
        check(
            "B6(e): the email_out construction site is exactly NovaBook.fileEmailOut (one site, NovaBook.kt)",
            outSites == listOf("NovaBook.kt"), "sites=$outSites"
        )
        check(
            "B6(e): the email_in construction site is exactly NovaBookMail.fileInbound (one site, NovaBookMail.kt)",
            inSites == listOf("NovaBookMail.kt"), "sites=$inSites"
        )
    }

    // ---------- B7: unknown-sender gate ----------

    private fun b7UnknownSender() {
        val item = mailItem("u1", "", "New Person <new@person.com>", subject = "Quote please")
        check(
            "B7: an unknown address classifies Suggest",
            NovaBookMail.classify(item) is NovaBookMail.Classify.Suggest
        )
        val customersBefore = NovaBook.customers().length()
        val suggBefore = NovaBook.suggestions().length()
        check(
            "B7: the suggestion is stored (NovaBookDoor.addSuggestion, newly added)",
            NovaBookDoor.addSuggestion(item) && NovaBook.suggestions().length() == suggBefore + 1
        )
        check(
            "B7: NO customer was created and NO timeline entry exists anywhere for the message",
            NovaBook.customers().length() == customersBefore &&
                allCustomers().none { cust ->
                    (0 until timeline(cust).length()).any {
                        timeline(cust).optJSONObject(it)?.optJSONObject("ref")
                            ?.optString("mailMessageId") == "u1"
                    }
                }
        )
        check(
            "B7: the same message suggested twice adds nothing (dedupe by message id)",
            !NovaBookDoor.addSuggestion(item) && NovaBook.suggestions().length() == suggBefore + 1
        )
        check(
            "B7: dismissal removes the row and stores the dismissal",
            NovaBookDoor.dismissSuggestion("u1") && NovaBook.suggestions().length() == suggBefore
        )
        check(
            "B7: a dismissed message never re-suggests",
            !NovaBookDoor.addSuggestion(item) && NovaBook.suggestions().length() == suggBefore
        )
    }

    // ---------- B8: card parity ----------

    private fun b8CardParity(maria: JSONObject) {
        val customerLines = NovaBookCardLines.customerLines(maria)
        check(
            "B8: customerLines shapes name, company, stage, last-contact and open-deal lines",
            customerLines.size == 5 && customerLines[0] == "Maria Lopez" &&
                customerLines[1] == "Bright Corner Café",
            "lines=$customerLines"
        )
        val cardRecord = NovaBookCardLines.recordLines(maria, full = false)
        val fullRecord = NovaBookCardLines.recordLines(maria, full = true)
        check(
            "B8: the card record is a window (last three timeline lines + the foot line); the tab's full record carries them all",
            cardRecord.last() == "Full record in the Book tab" &&
                fullRecord.size > cardRecord.size,
            "card=${cardRecord.size} full=${fullRecord.size}"
        )
        val pipeline = NovaBookCardLines.pipelineLines()
        check(
            "B8: pipelineLines ends with the worth line (In play)",
            pipeline.isNotEmpty() && pipeline.last().startsWith("In play: "),
            "lines=$pipeline"
        )
        check(
            "B8: dueLines resolves through the one seam (NovaBookCardLines.dueLines)",
            NovaBookCardLines.dueLines(System.currentTimeMillis()).isNotEmpty()
        )

        val pageSrc = src("NovaBookPage.kt")
        val cardSrc = src("NovaBookCard.kt")
        check(
            "B8 parity: the tab page consumes NovaBookCardLines (customer / record / due)",
            pageSrc.contains("NovaBookCardLines.customerLines(") &&
                pageSrc.contains("NovaBookCardLines.recordLines(") &&
                pageSrc.contains("NovaBookCardLines.dueLines(")
        )
        check(
            "B8 parity: the chat card consumes the same seam (customer / record / pipeline / due)",
            cardSrc.contains("NovaBookCardLines.customerLines(") &&
                cardSrc.contains("NovaBookCardLines.recordLines(") &&
                cardSrc.contains("NovaBookCardLines.pipelineLines(") &&
                cardSrc.contains("NovaBookCardLines.dueLines(")
        )
        val seamPrefixes = listOf("\"Deal: ", "\"Task: ", "\"Stage: ", "\"Last contact:", "\"In play: ")
        val rendererSrc = cardSrc.substringAfter("object NovaBookCard ")
        check(
            "B8 parity: neither the page nor the card renderer shapes seam lines privately (no seam line prefixes outside NovaBookCardLines)",
            seamPrefixes.none { pageSrc.contains(it) } && seamPrefixes.none { rendererSrc.contains(it) }
        )

        // Live-read proof: a mutation between two renders
        // changes the card's lines.
        val beforeLines = NovaBookCardLines.recordLines(maria, full = false)
        NovaBook.appendEntry(maria, "note", "Live-read proof note", "owner", null)
        val afterLines = NovaBookCardLines.recordLines(maria, full = false)
        check(
            "B8: a record mutated between two renders changes the card's lines (live read, no snapshot)",
            afterLines != beforeLines && afterLines.any { it.contains("Live-read proof note") }
        )
    }

    // ---------- B4: planner leg ----------

    private fun b4Planner() {
        val today = NovaDueDate.startOfDay(System.currentTimeMillis())
        val tomorrow = today + 86_400_000L
        val nowMs = today + 12L * 3600L * 1000L

        val bookTasks = JSONArray()
            .put(
                JSONObject().put("id", "bt-a").put("text", "Book: Call — Maria")
                    .put("dueAt", tomorrow).put("sourceRef", "custA/bt-a")
            )
            .put(
                JSONObject().put("id", "bt-b").put("text", "Book: Visit — Maria")
                    .put("dueAt", tomorrow).put("timeMin", 570).put("sourceRef", "custA/bt-b")
            )
            .put(
                JSONObject().put("id", "bt-c").put("text", "Book: Cancelled — Maria")
                    .put("dueAt", tomorrow).put("sourceRef", "custA/bt-c")
            )
            .put(
                JSONObject().put("id", "bt-d").put("text", "Book: Past — Maria")
                    .put("dueAt", today - 86_400_000L).put("sourceRef", "custA/bt-d")
            )
        val existing = JSONArray().put(
            JSONObject().put("type", "reminder").put("id", "due-bt-c").put("status", "cancelled")
        )
        val plan = NovaReminderPlanner.planBookDueReminders(bookTasks, existing, nowMs)
        val byId = plan.create.associateBy { it.id }
        check(
            "B4: book plans carry deterministic due-<taskId> ids (a re-plan derives the same ids)",
            byId.keys == setOf("due-bt-a", "due-bt-b") &&
                NovaReminderPlanner.planBookDueReminders(bookTasks, existing, nowMs).create.map { it.id } ==
                plan.create.map { it.id },
            "create=${plan.create.map { it.id }}"
        )
        check(
            "B4: a book task without timeMin fires at dueAt + the 09:00 offset",
            byId["due-bt-a"]?.fireAt == tomorrow + NovaReminderPlanner.DUE_FIRE_OFFSET_MS,
            "fire=${byId["due-bt-a"]?.fireAt}"
        )
        check(
            "B4: timeMin REPLACES the offset for a book task (09:30 fires at 09:30)",
            byId["due-bt-b"]?.fireAt == tomorrow + 570L * 60_000L,
            "fire=${byId["due-bt-b"]?.fireAt}"
        )
        check(
            "B4: a cancelled plan stays cancelled (skipped-existing) and a past-due plan counts skipped-past",
            plan.skippedExisting == 1 && plan.skippedPast == 1,
            "existing=${plan.skippedExisting} past=${plan.skippedPast}"
        )
        check(
            "B4/B11: every book plan carries source \"book\" and its sourceRef verbatim",
            plan.create.all { it.source == "book" } &&
                byId["due-bt-a"]?.sourceRef == "custA/bt-a"
        )

        // The 5-arg pass: a goal keeps 09:00 — timeMin is a
        // book-only extension, the goal leg never reads it.
        val goals = JSONArray().put(
            JSONObject().put("id", "g1").put("text", "A goal").put("dueAt", tomorrow).put("timeMin", 570)
        )
        val pass = NovaReminderPlanner.planDueReminders(goals, null, null, existing, nowMs)
        check(
            "B4: the 5-arg pass keeps a goal at dueAt + 09:00 (timeMin replaces the offset for book tasks ONLY)",
            pass.create.size == 1 &&
                pass.create[0].fireAt == tomorrow + NovaReminderPlanner.DUE_FIRE_OFFSET_MS &&
                pass.create[0].source == "goal",
            "create=${pass.create}"
        )

        // The NovaReminderSource round-trip for "book".
        val row = JSONObject()
        NovaReminderSource.writeSource(row, "book", "custA/bt-a")
        check(
            "B4: NovaReminderSource write/read round-trip keeps source \"book\" and its ref",
            NovaReminderSource.readSource(row) == "book" &&
                NovaReminderSource.readSourceRef(row) == "custA/bt-a"
        )
        val bogus = JSONObject()
        NovaReminderSource.writeSource(bogus, "not-a-source", null)
        check(
            "B4: an unknown source writes as the legacy default (chat), a blank ref removes the key",
            NovaReminderSource.readSource(bogus) == "chat" && !bogus.has("sourceRef")
        )

        // The sync leg: a real book task, created through
        // the shipped syncPlannedReminders path; the
        // reminders[] row it creates carries source "book".
        val maria = NovaBook.search("Maria Lopez").first()
        val task = NovaBook.addTask(maria.optString("id", ""), "Sync leg task", tomorrow, null)!!
        val taskId = task.optString("id", "")
        // vc140 (A5) RE-PIN (pre-freeze, this freeze, with
        // reason): the Book leg of syncPlannedReminders
        // plans only when the owner's Book-in-chat setting
        // is on (default off — the A5 fix for the Book
        // popping up in chat uninvited). This leg's subject
        // is the shipped planning path itself, so it turns
        // the owner's setting on first; the default-off
        // gate is pinned in Vc140BuilderSetupFixture.
        NovaStore.settings().put("bookChatProactive", true)
        NovaChat.syncPlannedReminders()
        val rems = NovaStore.store().optJSONArray("reminders") ?: JSONArray()
        var syncRow: JSONObject? = null
        for (i in 0 until rems.length()) {
            val r = rems.optJSONObject(i) ?: continue
            if (r.optString("id") == "due-$taskId") syncRow = r
        }
        check(
            "B4/B11: syncPlannedReminders creates the book task's reminder through the shipped path, source \"book\" on the row",
            syncRow != null && NovaReminderSource.readSource(syncRow) == "book" &&
                NovaReminderSource.readSourceRef(syncRow) == "${maria.optString("id", "")}/$taskId",
            "row=$syncRow"
        )
    }

    // ---------- B11: notification parsing ----------

    private fun b11NotificationParsing() {
        check(
            "B11: openBookCustomerFor parses a book ref to its customerId",
            NovaNotify.openBookCustomerFor("book", "custA/bt-a") == "custA"
        )
        check(
            "B11: openBookCustomerFor reads null for non-book sources and malformed refs",
            NovaNotify.openBookCustomerFor("goal", "custA/bt-a") == null &&
                NovaNotify.openBookCustomerFor("book", "noslash") == null &&
                NovaNotify.openBookCustomerFor("book", "/bt-a") == null &&
                NovaNotify.openBookCustomerFor("book", "custA/") == null &&
                NovaNotify.openBookCustomerFor("book", "") == null &&
                NovaNotify.openBookCustomerFor(null, null) == null
        )
        val receiverSrc = File(srcDir, "NovaReminderReceiver.java").readText(Charsets.UTF_8)
        check(
            "B11: NovaReminderReceiver carries the openBookCustomer extra (parses via the seam, puts the extra on the post)",
            receiverSrc.contains("openBookCustomerFor") &&
                receiverSrc.contains("NovaNotify.EXTRA_OPEN_BOOK_CUSTOMER")
        )
        val actSrc = src("NovaMainActivity.kt")
        check(
            "B11: the tap landing is read in NovaMainActivity (the extra routes to the book record screen)",
            actSrc.contains("NovaNotify.EXTRA_OPEN_BOOK_CUSTOMER") &&
                actSrc.contains("show(\"bookCustomer\"")
        )
    }

    // ---------- B9: flows ----------
    // BUILD 65 RE-DRIVE (2026-11-23, pre-freeze; parent sign-off —
    // vc138's Vc129 B9 re-pin): on the merged tree tryHandle is the
    // router door — it claims ONLY a cancel word and returns every
    // other message onward untouched (vc138's law: what the form
    // asks is never taken as an answer by the door). Answers advance
    // the machine through handleAnswer, the entry both the card's
    // fields and the chat's pending-question road land on. B9's
    // answer drives are therefore re-driven through handleAnswer;
    // the cancel leg below stands on tryHandle, whose claiming of
    // the cancel word is its subject. B10's two drives take the
    // same correction (same mechanism, same reason).

    private fun seedFlow(kind: String, step: String, draft: JSONObject) {
        NovaStore.root().put(
            "bookFlow",
            JSONObject().put("kind", kind).put("step", step)
                .put("draft", draft).put("chatId", chatId).put("parked", false)
        )
        NovaStore.saveNow()
    }

    private fun chatTexts(): List<String> {
        val out = mutableListOf<String>()
        val msgs = NovaChat.messages()
        for (i in 0 until msgs.length()) {
            msgs.optJSONObject(i)?.let { out.add(it.optString("text", "")) }
        }
        return out
    }

    private fun b9Flows() {
        // --- setup machine: rename branch + contacts-no ---
        seedFlow("setup", NovaBookFlow.ASK_NAME, JSONObject())
        check(
            "B9 setup: the machine starts at ASK_NAME",
            NovaBookFlow.currentStep() == NovaBookFlow.ASK_NAME
        )
        NovaBookFlow.handleAnswer("Bright Bakery")
        NovaBookFlow.handleAnswer("Sourdough and cakes")
        check(
            "B9 setup: name → sells → stages, one question at a time",
            NovaBookFlow.currentStep() == NovaBookFlow.ASK_STAGES,
            "step=${NovaBookFlow.currentStep()}"
        )
        NovaBookFlow.handleAnswer("rename")
        check(
            "B9 setup: the rename branch opens ASK_STAGE_NAMES",
            NovaBookFlow.currentStep() == NovaBookFlow.ASK_STAGE_NAMES
        )
        NovaBookFlow.handleAnswer("Leads")
        NovaBookFlow.handleAnswer("Quotes")
        check(
            "B9 setup: stage names collect one by one (still collecting at 2 of 4)",
            NovaBookFlow.currentStep() == NovaBookFlow.ASK_STAGE_NAMES,
            "step=${NovaBookFlow.currentStep()}"
        )
        NovaBookFlow.handleAnswer("keep the rest")
        check(
            "B9 setup: \"keep the rest\" fills the remaining stages and moves to contacts",
            NovaBookFlow.currentStep() == NovaBookFlow.ASK_CONTACTS,
            "step=${NovaBookFlow.currentStep()}"
        )
        NovaBookFlow.handleAnswer("no")
        val profile = NovaBook.profile()
        check(
            "B9 setup: the contacts-no branch completes setup — profile lands with the renamed stages",
            profile.optBoolean("setupDone", false) &&
                profile.optString("businessName") == "Bright Bakery" &&
                NovaBook.stages() == listOf("Leads", "Quotes", "Booked", "Done") &&
                NovaBookFlow.currentStep().isEmpty(),
            "stages=${NovaBook.stages()} step=${NovaBookFlow.currentStep()}"
        )

        // --- a half-done draft resumes at its step ---
        seedFlow(
            "setup", NovaBookFlow.ASK_SELLS,
            JSONObject().put("businessName", "Resumed Biz")
        )
        NovaBookFlow.handleAnswer("Widgets")
        check(
            "B9: a half-done draft resumes at its step (sells answered → stages, never back to name)",
            NovaBookFlow.currentStep() == NovaBookFlow.ASK_STAGES,
            "step=${NovaBookFlow.currentStep()}"
        )
        NovaBookFlow.tryHandle("cancel")
        check(
            "B9: cancelling a resumed flow clears it (the draft is dropped on his word)",
            NovaBookFlow.currentStep().isEmpty()
        )

        // --- the add machine, plain entry ---
        NovaBookFlow.startAddInChat(chatId)
        NovaBookFlow.handleAnswer("New Guy")
        NovaBookFlow.handleAnswer("Guy Co")
        NovaBookFlow.handleAnswer("Big job")
        NovaBookFlow.handleAnswer("1")
        NovaBookFlow.handleAnswer("1200")
        NovaBookFlow.handleAnswer("skip")
        // BUILD 65 RE-DRIVE (continued): vc138's machine inserts
        // the CONFIRM step before the create — the summary is
        // shown and the create is the card's Create tap, never a
        // chat answer; the walk completes through the machine's
        // own confirmCreate() entry, the tap's target.
        NovaBookFlow.confirmCreate()
        val newGuy = NovaBook.search("New Guy")
        check(
            "B9 add: the machine walks who → company → deal → stage → amount → next and creates the record",
            newGuy.size == 1 && NovaBookFlow.currentStep().isEmpty(),
            "found=${newGuy.size} step=${NovaBookFlow.currentStep()}"
        )
        val guyDeal = newGuy.first().optJSONArray("deals")?.optJSONObject(0)
        check(
            "B9 add: the deal carries the stated amount in cents (1200 → 120000), never an invented figure",
            guyDeal != null && NovaBook.dealAmountCents(guyDeal) == 120_000L &&
                guyDeal.optString("title") == "Big job",
            "deal=$guyDeal"
        )
        var postedRecordCard = false
        val msgs = NovaChat.messages()
        for (i in 0 until msgs.length()) {
            val rider = msgs.optJSONObject(i)?.optJSONObject(NovaBookDoor.RIDER_KEY) ?: continue
            if (rider.optString("card") == "record") postedRecordCard = true
        }
        check(
            "B9 add: completion posts the new record's card into the chat",
            postedRecordCard
        )

        // --- the add machine, prefilled suggestion entry ---
        // Host limit (see header): startAddFromSuggestion
        // takes an Activity, so the entry is pinned by
        // source scan and the machine is walked from a
        // draft seeded exactly as that entry seeds it.
        val flowSrc = src("NovaBookFlow.kt")
        val suggStart = flowSrc.indexOf("fun startAddFromSuggestion")
        val suggBody = if (suggStart >= 0) flowSrc.substring(suggStart, minOf(suggStart + 1600, flowSrc.length)) else ""
        check(
            "B9 add: the suggestion entry prefills name + the sender's address as the first email and enters at ASK_DEAL",
            suggBody.contains("ASK_DEAL") && suggBody.contains("\"emails\"") &&
                suggBody.contains("suggestionMessageId"),
            "body-head=${suggBody.take(120)}"
        )
        val suggItem = mailItem("u-prefill", "", "Sug Person <sug@person.com>")
        NovaBookDoor.addSuggestion(suggItem)
        seedFlow(
            "add", NovaBookFlow.ASK_DEAL,
            JSONObject().put("name", "Sug Person").put("company", "")
                .put("emails", JSONArray(listOf("sug@person.com")))
                .put("source", "mail").put("suggestionMessageId", "u-prefill")
        )
        NovaBookFlow.handleAnswer("First deal")
        NovaBookFlow.handleAnswer("2")
        NovaBookFlow.handleAnswer("skip")
        NovaBookFlow.handleAnswer("skip")
        NovaBookFlow.confirmCreate()
        val sug = NovaBook.search("Sug Person")
        check(
            "B9 add: the prefilled walk creates the record carrying the mail's address, and consumes the suggestion",
            sug.size == 1 &&
                sug.first().optJSONArray("emails")?.optString(0) == "sug@person.com" &&
                NovaBookDoor.suggestionByMessageId("u-prefill") == null,
            "found=${sug.size}"
        )

        // --- DUP_DECIDE: all three legs ---
        val existing = NovaBook.addCustomer("Dup Name", "Dup Co", listOf("dup@x.com"), emptyList(), "chat", null)
        NovaBook.appendEntry(existing, "note", "Original note stays", "owner", null)
        fun walkDupToDecide() {
            NovaBookFlow.startAddInChat(chatId)
            NovaBookFlow.handleAnswer("Dup Name")
            NovaBookFlow.handleAnswer("Dup Co")
            NovaBookFlow.handleAnswer("Dup deal")
            NovaBookFlow.handleAnswer("1")
            NovaBookFlow.handleAnswer("skip")
            NovaBookFlow.handleAnswer("skip")
            // vc138's CONFIRM: the Create tap runs the duplicate
            // check — the walk lands at DUP_DECIDE through it.
            NovaBookFlow.confirmCreate()
        }
        walkDupToDecide()
        check(
            "B9 dup: the duplicate check parks the machine at DUP_DECIDE before the record is finalised",
            NovaBookFlow.currentStep() == NovaBookFlow.DUP_DECIDE,
            "step=${NovaBookFlow.currentStep()}"
        )
        NovaBookFlow.handleAnswer("merge")
        val afterMerge = NovaBook.search("Dup Name")
        val survivor = afterMerge.firstOrNull { it.optString("id") == existing.optString("id") } ?: afterMerge.first()
        check(
            "B9 dup merge leg: merging keeps ONE record — the draft folds into the existing record",
            afterMerge.size == 1 && NovaBookFlow.currentStep().isEmpty(),
            "count=${afterMerge.size}"
        )
        check(
            "B9 dup merge leg: the survivor holds the draft's deal and its own timeline, with the merge named",
            (0 until (survivor.optJSONArray("deals")?.length() ?: 0)).any {
                survivor.optJSONArray("deals")?.optJSONObject(it)?.optString("title") == "Dup deal"
            } &&
                entriesOfKind(survivor, "note").any { it.optString("text") == "Original note stays" } &&
                entriesOfKind(survivor, "system").any { it.optString("text").contains("Records merged") },
            "timeline=${timeline(survivor)}"
        )
        walkDupToDecide()
        NovaBookFlow.handleAnswer("add anyway")
        check(
            "B9 dup add-anyway leg: both records stand",
            NovaBook.search("Dup Name").size == 2,
            "count=${NovaBook.search("Dup Name").size}"
        )
        walkDupToDecide()
        check(
            "B9 dup: the third walk reaches DUP_DECIDE again",
            NovaBookFlow.currentStep() == NovaBookFlow.DUP_DECIDE
        )
        NovaBookFlow.handleAnswer("cancel")
        check(
            "B9 dup cancel leg: nothing added, the flow is cleared",
            NovaBook.search("Dup Name").size == 2 && NovaBookFlow.currentStep().isEmpty()
        )

        // --- merge preserves both timelines (the seam) ---
        val a = NovaBook.addCustomer("Merge Alpha", "", emptyList(), emptyList(), "chat", null)
        val b = NovaBook.addCustomer("Merge Beta", "", emptyList(), emptyList(), "chat", null)
        NovaBook.appendEntry(a, "note", "Alpha timeline entry", "owner", null)
        NovaBook.appendEntry(b, "call", "Beta timeline entry", "owner", null)
        val merged = NovaBook.mergeCustomers(a.optString("id", ""), b.optString("id", ""))
        val survTexts = (0 until timeline(a).length()).map { timeline(a).optJSONObject(it)?.optString("text") ?: "" }
        check(
            "B9 merge: both timelines live on the survivor, the merge is named, the loser is gone",
            merged && survTexts.contains("Alpha timeline entry") &&
                survTexts.contains("Beta timeline entry") &&
                survTexts.any { it.contains("Records merged") && it.contains("Merge Beta") } &&
                NovaBook.customerById(b.optString("id", "")) == null,
            "texts=$survTexts"
        )
    }

    // ---------- B10: permission gates ----------

    private fun b10PermissionGates() {
        var readerCalls = 0
        // Gate 1 "no": the reader is never invoked.
        NovaBookFlow.contactsReader = {
            readerCalls++
            NovaBookFlow.PullOutcome.Ok(listOf(NovaBookFlow.Candidate("X", listOf("1"), "")))
        }
        seedFlow(
            "setup", NovaBookFlow.ASK_CONTACTS,
            JSONObject().put("businessName", "Gate Biz").put("sells", "Things")
                .put("stages", JSONArray(NovaBookFlow.USUAL_STAGES))
        )
        NovaBookFlow.handleAnswer("no")
        check(
            "B10 Gate 1: a \"no\" at ASK_CONTACTS never invokes the contacts reader, and setup still completes",
            readerCalls == 0 && NovaBook.profile().optBoolean("setupDone", false),
            "calls=$readerCalls"
        )
        // Gate 2 BLOCKED: no customers, setup completes,
        // the refusal text is the fake's own wording.
        NovaBookFlow.contactsReader = {
            readerCalls++
            NovaBookFlow.PullOutcome.Blocked("BLOCKED: fake bridge wording for the fixture")
        }
        val customersBefore = NovaBook.customers().length()
        seedFlow(
            "setup", NovaBookFlow.ASK_CONTACTS,
            JSONObject().put("businessName", "Blocked Biz").put("sells", "Things")
                .put("stages", JSONArray(NovaBookFlow.USUAL_STAGES))
        )
        NovaBookFlow.handleAnswer("yes")
        check(
            "B10 Gate 2: a BLOCKED pull creates no customers and setup completes",
            readerCalls == 1 && NovaBook.customers().length() == customersBefore &&
                NovaBook.profile().optBoolean("setupDone", false) &&
                NovaBook.profile().optString("businessName") == "Blocked Biz",
            "calls=$readerCalls customers=${NovaBook.customers().length()} before=$customersBefore"
        )
        check(
            "B10 Gate 2: the refusal said in chat is the bridge fake's own wording",
            chatTexts().any { it.contains("fake bridge wording for the fixture") }
        )
        // A record with no number.
        val noNum = NovaBook.addCustomer("No Num", "", emptyList(), emptyList(), "chat", null)
        val pageSrc = src("NovaBookPage.kt")
        val toolSrc = src("NovaBookTool.kt")
        check(
            "B10: a record with no number carries no number at the data seam, the page carries the disabled-reason line, and the tool layer holds no dialling path",
            (noNum.optJSONArray("phones")?.length() ?: 0) == 0 &&
                pageSrc.contains("No number on this record") &&
                !toolSrc.contains("call_phone"),
            "phones=${noNum.optJSONArray("phones")}"
        )
    }

    // ---------- B12: seats + budget ----------

    private fun b12SeatsAndBudget() {
        // vc129-freeze re-pin (fence §12: census 39 / tools 27 at freeze):
        // ALL_TOOL_NAMES is 27 on the merged freeze tree (edit_chat_message
        // 26th, book 27th/last).
        // vc118-B freeze re-pin (gate-expectation change, pre-freeze,
        // recorded in FREEZE-REPORT-B.md): on this tree the census is
        // 34 — the seven connector tools append after book in the
        // merged order, so book is 27th of 34, no longer last; the
        // shipped order of the 27 stands untouched.
        // PHONE HANDS re-pin (2026-11-21, pre-freeze): the
        // registry grows by phone_hands, appended after
        // facebook — 34 -> 35; book keeps index 26 and the
        // seven connector tools keep their order behind it
        // (indices 27..33); phone_hands stands last. The
        // shipped order of the 34 is untouched.
        // SELF-VIEW re-pin (2026-11-23, build 60,
        // pre-freeze): the registry grows by self_view,
        // appended after phone_hands — 35 -> 36; book keeps
        // index 26 and the seven connector tools keep their
        // order behind it (indices 27..33); self_view stands
        // last. The shipped order of the 35 is untouched.
        // CLI-ANYTHING re-pin (2026-11-23, build 61,
        // pre-freeze): the registry grows by cli_hub,
        // appended after self_view — 36 -> 37; book keeps
        // index 26 and the seven connector tools keep their
        // order behind it (indices 27..33); snaga_bridge stands
        // last. The shipped order of the 37 is untouched.
        check(
            // BUILD 65 RE-PIN (2026-11-23, pre-freeze): the census
            // is re-derived on the merged tree — 43 names, the
            // merged landing order appended after snaga_bridge:
            // rewrite_doc, self_drive, build_project,
            // self_maintain, nova_update last. Book's index and
            // the connector block stand untouched.
            "B12: ALL_TOOL_NAMES counts 44 on this tree, book at index 26 with the seven connector tools appended after it, the build-65 landing order after snaga_bridge — rewrite_doc, self_drive, build_project, self_maintain, nova_update — and browser_job last (build-65 re-pin; vc118-B freeze re-pin; phone-hands re-pin; self-view re-pin 2026-11-23; cli-anything re-pin 2026-11-23; snaga re-pin 2026-11-23; build-68 (vc160) re-pin 2026-11-24: browser_job appends after nova_update)",
            NovaBrains.ALL_TOOL_NAMES.size == 44 &&
                NovaBrains.ALL_TOOL_NAMES[26] == "book" &&
                NovaBrains.ALL_TOOL_NAMES.subList(27, 34) == NovaConnectorTools.CONNECTOR_TOOLS &&
                NovaBrains.ALL_TOOL_NAMES.subList(38, 43) == listOf("rewrite_doc", "self_drive", "build_project", "self_maintain", "nova_update") &&
                NovaBrains.ALL_TOOL_NAMES.last() == "browser_job" &&
                NovaBrains.ALL_TOOL_NAMES.first() == "download_file",
            "names=${NovaBrains.ALL_TOOL_NAMES}"
        )
        val talkSeats = listOf(
            NovaBrains.ToolSeat.PLANNING, NovaBrains.ToolSeat.WORKING, NovaBrains.ToolSeat.PHONE,
            NovaBrains.ToolSeat.VOICE, NovaBrains.ToolSeat.LOCAL
        )
        check(
            "B12: toolNamesForSeat contains book for PLANNING / WORKING / PHONE / VOICE / LOCAL",
            talkSeats.all { "book" in NovaBrains.toolNamesForSeat(it, fullSet = false) }
        )
        check(
            "B12: WORKER does not carry book — roster workers do not keep his book",
            "book" !in NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.WORKER, fullSet = false)
        )
        // Every argument the executor reads is declared —
        // the Part 0 widening, asserted against both forms.
        val executorArgs = listOf(
            "operation", "op", "customer", "name", "company", "query", "kind", "text",
            "stage", "amount_cents", "due_at", "dueAt", "due", "time_min", "timeMin",
            "task_id", "deal_id", "deal", "done", "action", "subject"
        )
        val oaProps = NovaBook.oaBookTool().getJSONObject("function")
            .getJSONObject("parameters").getJSONObject("properties")
        val gProps = NovaBook.gBookTool().getJSONObject("parameters").getJSONObject("properties")
        check(
            "B12: the OA declaration resolves for book and declares every executor-read argument",
            NovaBook.oaBookTool().getJSONObject("function").optString("name") == "book" &&
                executorArgs.all { oaProps.has(it) },
            "props=${oaProps.keys().asSequence().toList()}"
        )
        check(
            "B12: the Gemini declaration resolves for book and declares every executor-read argument",
            NovaBook.gBookTool().optString("name") == "book" &&
                executorArgs.all { gProps.has(it) },
            "props=${gProps.keys().asSequence().toList()}"
        )
        fun oaNames(arr: JSONArray): List<String> {
            val out = mutableListOf<String>()
            for (i in 0 until arr.length()) out.add(arr.getJSONObject(i).getJSONObject("function").optString("name"))
            return out
        }
        fun gNames(arr: JSONArray): List<String> {
            val out = mutableListOf<String>()
            for (i in 0 until arr.length()) out.add(arr.getJSONObject(i).optString("name"))
            return out
        }
        check(
            "B12: the full OA + Gemini arrays are all 26 in shipped order",
            oaNames(NovaBrains.allOaTools()) == NovaBrains.ALL_TOOL_NAMES &&
                gNames(NovaBrains.allGTools()) == NovaBrains.ALL_TOOL_NAMES
        )
        for (seat in NovaBrains.ToolSeat.values()) {
            val len = NovaBrains.oaToolsForSeat(seat, fullSet = false).toString().length
            println("INFO B12 seat $seat OA array chars: $len (budget ${NovaBrains.TOOLS_BUDGET_CHARS})")
            check(
                "B12 budget: seat $seat's measured OA total fits TOOLS_BUDGET_CHARS",
                len <= NovaBrains.TOOLS_BUDGET_CHARS, "len=$len"
            )
        }
        check(
            "B12: valve coherence — book against WORKER's set classifies KNOWN_UNSENT, against PLANNING's SENT",
            NovaBrains.classifyToolCall(
                "book", NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.WORKER, fullSet = false)
            ) == NovaBrains.ToolCallClass.KNOWN_UNSENT &&
                NovaBrains.classifyToolCall(
                    "book", NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.PLANNING, fullSet = false)
                ) == NovaBrains.ToolCallClass.SENT
        )
        // The LOCAL leg, in vc128's form: advertised in the
        // local declarations; the on-device gate has not
        // been re-run for book — the fact pinned as-is, and
        // the route dark on a fresh store, so no book claim
        // can ride the local prompt until a real pass.
        val fallbackSrc = src("NovaFallback.kt")
        check(
            "B12 LOCAL: the local seat's text-call declarations carry book",
            NovaBrains.localToolDeclarations().contains("\"name\":\"book\"")
        )
        check(
            "B12 LOCAL gate: the shipped drill carries no book item — the on-device gate has not been re-run for this tool, pinned as-is",
            !NovaLfm3ToolcallGate.exerciseTools().contains("book") &&
                NovaLfm3ToolcallGate.EXERCISE.none { it.tool == "book" },
            "tools=${NovaLfm3ToolcallGate.exerciseTools()}"
        )
        check(
            "B12 LOCAL gate: the route reads dark on this store and NovaFallback composes the local declarations only when the route is open",
            !NovaLfm3ToolcallGate.toolRouteOpen() &&
                fallbackSrc.contains("fun localSystemWithTools") &&
                fallbackSrc.contains("NovaLfm3ToolcallGate.toolRouteOpen()") &&
                fallbackSrc.contains("if (!open) return base")
        )
    }

    // ---------- B14: standing gates ----------

    private fun b14StandingGates() {
        // Prohibited-name scan over the book sources +
        // book.md, in Vc98NoMuseDocsFixture's form (its
        // functional-form dispositions at equal strength).
        val token = Regex("\\bmuse\\b", RegexOption.IGNORE_CASE)
        val functionalForms = listOf("meta/muse-image", "Muse Image")
        fun dispositioned(line: String): String {
            var out = line
            for (form in functionalForms) out = out.replace(form, "")
            return out
        }
        val bookSources = listOf(
            "NovaBook.kt", "NovaBookMail.kt", "NovaBookTool.kt", "NovaBookCard.kt",
            "NovaBookDoor.kt", "NovaBookFlow.kt", "NovaBookPage.kt"
        )
        var nameHits = 0
        for (name in bookSources) {
            File(srcDir, name).readLines(Charsets.UTF_8).forEach { line ->
                if (token.containsMatchIn(dispositioned(line))) nameHits++
            }
        }
        val docsDir = File(tree, "project/assets/docs")
        // vc139 RE-PIN, pre-freeze: tree branch (product/).
        val bookDoc = File(docsDir, "product/book.md")
        bookDoc.readLines(Charsets.UTF_8).forEach { line ->
            if (token.containsMatchIn(dispositioned(line))) nameHits++
        }
        check(
            "B14: prohibited-name scan is 0 across the book sources + book.md",
            nameHits == 0, "hits=$nameHits"
        )

        // vc139 RE-PIN, pre-freeze: the census walks the
        // documents tree recursively.
        val docs = docsDir.walkTopDown().filter { it.isFile && it.extension == "md" }.toList()
        // vc129-freeze re-pin (fence §12: census 39 / tools 27 at freeze):
        // assets/docs counts 39 on the merged freeze tree (37 + chat.md + book.md).
        // vc133-freeze correction (parent sign-off, 2026-11-20, gate-expectation fence):
        // census is 40 on this tree — vc133's chartered soul document (soul.md) is the +1;
        // the 39 pin is vc129's freeze truth, stale on the vc133 base by vc133's own charter.
        // vc137-freeze correction (pre-freeze, 2026-11-21, vc137 charter):
        // census is 41 on this tree — vc137's chartered indexes document (indexes.md)
        // is the +1; the 40 pin is the vc115 base's truth, stale here by vc137's own charter.
        // vc139-freeze correction (pre-freeze, 2026-11-21, vc139 charter):
        // census is 61 on this tree — the documents tree (59 maintained +
        // 2 generated surfaces, the nine connector docs at their branch);
        // the 41 pin is the vc130 base's truth, stale here by vc139's own charter.
        // vc141-freeze correction (pre-freeze, 2026-11-21, vc141 freeze
        // charter): census is 62 on this tree — the sweep lands
        // architecture/layers.md (the L0–L8 layer view) as a maintained
        // document; the 61 pin is the vc140 base's truth, stale here by
        // vc141's own charter.
        check(
            // Unified loop re-pin (2026-11-21): the census is 61 — the
            // loop build replaces quality/debugging.md +
            // quality/coding-loop.md with the one
            // quality/unified-loop.md.
            // Build 64 re-pin (pre-freeze, 2026-11-23): the census is
            // 66 — the Slot 64 document set lands as maintained
            // documents with this freeze's concurrency scope.
            "B14 census: assets/docs tree counts 72 in the merged freeze tree (build-58 re-pin: product/autonomous-reply.md lands; build-61 re-pin: product/cli-hub.md lands; build-64 re-pin: the three Slot 64 documents land; build-65 re-pin: the full-app build's four documents land; build-68 re-pin: the Slot 65 document lands; build-73 re-pin: product/html-engine.md lands)",
            docs.size == 72, "count=${docs.size}"
        )
        check(
            // vc139 RE-PIN: the index is the documentation map,
            // which names book.md by its tree path.
            // Unified loop re-pin (2026-11-21): the map names documents
            // in backticked form (the parent's verify_docs_map form
            // decision, 2026-11-21) — the named form is (`path`).
            "B14 census: the documentation map lists book.md and book.md exists",
            bookDoc.isFile && File(docsDir, "documentation-map.md").readText(Charsets.UTF_8).contains("(`product/book.md`)")
        )
        var fourTabsOutsideHistory = 0
        for (f in docs) {
            if (f.name == "updates.md") continue
            if (f.readText(Charsets.UTF_8).contains("four tabs", ignoreCase = true)) fourTabsOutsideHistory++
        }
        check(
            "B14: the \"four tabs\" grep is clean outside updates.md's dated history (which keeps it, as history)",
            fourTabsOutsideHistory == 0 &&
                File(docsDir, "product/updates.md").readText(Charsets.UTF_8).contains("four tabs", ignoreCase = true),
            "outside=$fourTabsOutsideHistory"
        )
        check(
            "B14: the ic_tab_book drawable exists in project/res/drawable",
            File(tree, "project/res/drawable/ic_tab_book.xml").isFile
        )
    }
}
