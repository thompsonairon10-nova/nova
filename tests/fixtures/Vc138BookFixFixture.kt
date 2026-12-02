package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * vc138 (THE BOOK FIX) fixture — pins the owner's
 * 2026-11-21 rulings against the landed seams:
 *
 *  C1 the tab form's finish: a form draft lands a record
 *     through NovaBookFlow's OWN finish (formDuplicate →
 *     formCreate → createRecordFromDraft), carrying the
 *     form's fields (phone, email, address, notes, first
 *     job, next step) and source "tab".
 *  C2 the form's duplicate decision: formDuplicate finds
 *     the existing record; formMerge folds the draft into
 *     it (one record stands); formCreate (add anyway)
 *     stands both.
 *  C3 edit: formDuplicate with the record's own id
 *     excluded never self-collides; formEdit writes the
 *     fields, the deal (updateDeal) and a changed next
 *     step, and the edit is named on the timeline.
 *  C4 consumption is dead: with a live add flow standing
 *     at ASK_COMPANY, a typed instruction ("Turn off
 *     Bluetooth"), a greeting and a plausible value ALL
 *     return false from tryHandle, and the draft and the
 *     step are untouched — a typed chat message is never
 *     a flow answer.
 *  C5 the cancel family releases through tryHandle:
 *     "never mind", "drop it" and "cancel this flow" each
 *     claim (true) and clear the flow.
 *  C6 the stop door is un-shadowed: NovaStopTrigger
 *     matches "stop" (pure seam); NovaChat's stop-door
 *     block cancels a live book flow on its idle leg
 *     (source pin, the Vc88StopFixture form — the door
 *     itself is sendInternal's head and is not driven
 *     whole on the host); the seam it calls (cancelFlow
 *     on an active flow) clears the flow and tells the
 *     thread.
 *  C7 the card road: handleAnswer (taps + the card's
 *     field) walks the add machine to CONFIRM; NO record
 *     exists before Create; summaryLines names the record
 *     that will be created; confirmCreate creates it.
 *  C8 standing drafts: standingAddSummary names a parked
 *     draft honestly; adoptStandingAddDraft hands the
 *     draft over and clears its seat; discardStandingAddDraft
 *     clears without creating anything.
 *  C9 the duplicate decision still stands on the card
 *     road: CONFIRM → confirmCreate parks at DUP_DECIDE;
 *     "add anyway" stands both records.
 *  C10 surface pins: the tab button opens the form
 *     (bookAdd), the record page carries Edit (bookEdit),
 *     the activity dispatches both screens, and book.md
 *     tells the new truth (the form in the tab; a typed
 *     message never taken as an answer).
 *
 * The store is a throwaway NovaStore in a temp dir — the
 * house pattern (Vc129BookFixture).
 *
 * Usage: Vc138BookFixFixture <tempdir> <treeRoot>
 */
object Vc138BookFixFixture {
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

    private fun src(name: String): String = File(srcDir, name).readText(Charsets.UTF_8)

    private fun seedFlow(kind: String, step: String, draft: JSONObject, parked: Boolean = false) {
        NovaStore.root().put(
            "bookFlow",
            JSONObject().put("kind", kind).put("step", step)
                .put("draft", draft).put("chatId", chatId).put("parked", parked)
        )
        NovaStore.saveNow()
    }

    private fun liveDraft(): JSONObject =
        NovaStore.root().getJSONObject("bookFlow").getJSONObject("draft")

    private fun formDraft(
        name: String, company: String, email: String, phone: String
    ): JSONObject = JSONObject()
        .put("name", name)
        .put("company", company)
        .put("emails", JSONArray(listOf(email)))
        .put("phones", JSONArray(listOf(phone)))
        .put("address", "1 Main Street")
        .put("notes", "Form notes")
        .put("hasDeal", true)
        .put("dealTitle", "Form job")
        .put("stageIdx", 1)
        .put("amountSet", true)
        .put("amountCents", 250_000L)
        .put("nextText", "Call to confirm")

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
        NovaBook.profile().put(
            "stages",
            JSONArray(listOf("New", "Quoted", "Booked", "Done"))
        )
        NovaBook.profile().put("setupDone", true)
        NovaStore.saveNow()

        c1FormCreate()
        c2FormDuplicate()
        c3Edit()
        c4ConsumptionDead()
        c5CancelFamily()
        c6StopDoor()
        c7CardRoadConfirm()
        c8StandingDraft()
        c9DupOnCardRoad()
        c10SurfacePins()

        println("VC138-BOOK-FIX: $checks checks, $failures failures")
        if (failures > 0) {
            println("VC138-BOOK-FIX: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC138-BOOK-FIX FIXTURE: ALL PASS")
    }

    // ---------- C1: the form's finish ----------

    private fun c1FormCreate() {
        val d = formDraft("Form Person", "Form Co", "Form@X.com", "555-2000")
        check(
            "C1: a fresh form draft duplicates nothing",
            NovaBookFlow.formDuplicate(d) == null
        )
        val id = NovaBookFlow.formCreate(d)
        val rec = if (id.isEmpty()) null else NovaBook.customerById(id)
        check(
            "C1: formCreate lands the record through the real finish",
            rec != null && rec.optString("name") == "Form Person" &&
                rec.optString("company") == "Form Co",
            "id=$id rec=$rec"
        )
        if (rec == null) return
        check(
            "C1: the record carries the form's fields — email normalised, phone, address, notes, source tab",
            rec.optJSONArray("emails")?.optString(0) == "form@x.com" &&
                rec.optJSONArray("phones")?.optString(0) == "555-2000" &&
                rec.optString("address") == "1 Main Street" &&
                rec.optString("notes") == "Form notes" &&
                rec.optString("source") == "tab",
            "rec=$rec"
        )
        val deal = rec.optJSONArray("deals")?.optJSONObject(0)
        val task = rec.optJSONArray("tasks")?.optJSONObject(0)
        check(
            "C1: the first job lands with its stage and stated amount; the next step lands as a task",
            deal != null && deal.optString("title") == "Form job" &&
                deal.optInt("stage") == 1 &&
                NovaBook.dealAmountCents(deal) == 250_000L &&
                task != null && task.optString("text") == "Call to confirm",
            "deal=$deal task=$task"
        )
    }

    // ---------- C2: the form's duplicate decision ----------

    private fun c2FormDuplicate() {
        val d = formDraft("Form Person", "Form Co", "form@x.com", "555-2000")
        val hit = NovaBookFlow.formDuplicate(d)
        check(
            "C2: the form's duplicate check finds the existing record (shared email)",
            hit != null && hit.optString("name") == "Form Person",
            "hit=$hit"
        )
        if (hit == null) return
        val merged = NovaBookFlow.formMerge(d, hit)
        val all = NovaBook.search("Form Person")
        check(
            "C2: merge folds the form draft into the existing record — one record stands",
            merged && all.size == 1,
            "merged=$merged count=${all.size}"
        )
        val again = NovaBookFlow.formCreate(d)
        check(
            "C2: add-anyway (formCreate after the decision) stands both records",
            again.isNotEmpty() && NovaBook.search("Form Person").size == 2,
            "count=${NovaBook.search("Form Person").size}"
        )
    }

    // ---------- C3: edit ----------

    private fun c3Edit() {
        // A dedicated record: C2 leaves TWO identical records
        // standing, so an edit leg aimed at one of them would
        // meet the other as a TRUE duplicate — the exclusion
        // is proven against a record nothing else matches.
        val seedId = NovaBookFlow.formCreate(
            formDraft("Edit Person", "Edit Co", "edit@x.com", "555-3000")
        )
        val target = NovaBook.customerById(seedId)
        check("C3: the edit target record stands", target != null, "seedId=$seedId")
        if (target == null) return
        val id = target.optString("id")
        val dealId = target.optJSONArray("deals")?.optJSONObject(0)?.optString("id", "") ?: ""
        val d = formDraft("Edit Person", "Edit Co", "edit@x.com", "555-3000")
        check(
            "C3: the edit duplicate check excludes the record itself — no self-collision",
            NovaBookFlow.formDuplicate(d, excludeId = id) == null
        )
        d.put("company", "Edit Co Renamed")
        d.put("phones", JSONArray(listOf("555-2999")))
        d.put("address", "9 Side Road")
        d.put("notes", "Edited notes")
        d.put("stageIdx", 2)
        d.put("amountSet", false)
        d.put("editDealId", dealId)
        d.put("nextText", "A new next step")
        d.put("origNextText", "Call to confirm")
        val ok = NovaBookFlow.formEdit(id, d)
        val rec = NovaBook.customerById(id)
        check(
            "C3: formEdit writes the record's fields",
            ok && rec != null && rec.optString("company") == "Edit Co Renamed" &&
                rec.optJSONArray("phones")?.optString(0) == "555-2999" &&
                rec.optString("address") == "9 Side Road" &&
                rec.optString("notes") == "Edited notes",
            "ok=$ok rec=$rec"
        )
        if (rec == null) return
        val deal = rec.optJSONArray("deals")?.optJSONObject(0)
        check(
            "C3: the deal leg writes stage and clears the amount (blank = no amount, never 0)",
            deal != null && deal.optInt("stage") == 2 &&
                NovaBook.dealAmountCents(deal) == null,
            "deal=$deal"
        )
        val texts = mutableListOf<String>()
        val tasks = rec.optJSONArray("tasks")
        if (tasks != null) for (i in 0 until tasks.length()) texts.add(tasks.optJSONObject(i)?.optString("text", "") ?: "")
        val timelineTexts = mutableListOf<String>()
        val timeline = rec.optJSONArray("timeline")
        if (timeline != null) for (i in 0 until timeline.length()) {
            timelineTexts.add(timeline.optJSONObject(i)?.optString("text", "") ?: "")
        }
        check(
            "C3: a changed next step lands as a new task, and the edit is named on the timeline",
            texts.contains("A new next step") &&
                timelineTexts.any { it.contains("Record edited") },
            "tasks=$texts timeline=$timelineTexts"
        )
    }

    // ---------- C4: consumption is dead ----------

    private fun c4ConsumptionDead() {
        seedFlow(
            "add", NovaBookFlow.ASK_COMPANY,
            JSONObject().put("name", "Device Person")
        )
        check(
            "C4: an instruction mid-flow is NOT consumed",
            !NovaBookFlow.tryHandle("Turn off Bluetooth")
        )
        check(
            "C4: the instruction never reached the draft — no company stored, the step stands",
            !liveDraft().has("company") && NovaBookFlow.currentStep() == NovaBookFlow.ASK_COMPANY,
            "draft=${liveDraft()} step=${NovaBookFlow.currentStep()}"
        )
        check(
            "C4: a greeting and a plausible value are not consumed either — chat text is never an answer",
            !NovaBookFlow.tryHandle("Hey") && !NovaBookFlow.tryHandle("Device Co") &&
                NovaBookFlow.currentStep() == NovaBookFlow.ASK_COMPANY
        )
    }

    // ---------- C5: the cancel family ----------

    private fun c5CancelFamily() {
        // The ASK_COMPANY flow from C4 still stands.
        check(
            "C5: \"never mind\" is claimed by the hook and clears the flow",
            NovaBookFlow.tryHandle("never mind") && NovaBookFlow.currentStep().isEmpty(),
            "step=${NovaBookFlow.currentStep()}"
        )
        seedFlow("add", NovaBookFlow.ASK_DEAL, JSONObject().put("name", "Drop Person"))
        check(
            "C5: \"drop it\" releases the flow the same way",
            NovaBookFlow.tryHandle("drop it") && NovaBookFlow.currentStep().isEmpty()
        )
        seedFlow("setup", NovaBookFlow.ASK_NAME, JSONObject())
        check(
            "C5: \"cancel this flow\" releases a setup flow too (one hook, both kinds)",
            NovaBookFlow.tryHandle("cancel this flow") && NovaBookFlow.currentStep().isEmpty()
        )
    }

    // ---------- C6: the stop door ----------

    private fun c6StopDoor() {
        check(
            "C6: the pure stop matcher still matches a bare \"stop\"",
            NovaStopTrigger.match("stop") == NovaStopTrigger.Result.STOP
        )
        val chatSrc = src("NovaChat.kt")
        val doorStart = chatSrc.indexOf("THE STOP DOOR")
        val doorEnd = chatSrc.indexOf("SLASH DISPATCH", doorStart)
        val door = if (doorStart >= 0 && doorEnd > doorStart) chatSrc.substring(doorStart, doorEnd) else ""
        check(
            "C6: the stop door's idle leg cancels a live book flow before returning (un-shadowed)",
            door.contains("NovaBookFlow.isActive()") && door.contains("NovaBookFlow.cancelFlow()"),
            "door-head=${door.take(80)}"
        )
        seedFlow("add", NovaBookFlow.ASK_WHO, JSONObject())
        val wasActive = NovaBookFlow.isActive()
        NovaBookFlow.cancelFlow()
        check(
            "C6: the seam the door calls clears a live flow",
            wasActive && !NovaBookFlow.isActive() && NovaBookFlow.currentStep().isEmpty()
        )
    }

    // ---------- C7: the card road + CONFIRM ----------

    private fun c7CardRoadConfirm() {
        NovaBookFlow.startAddInChat(chatId)
        NovaBookFlow.handleAnswer("Card Person")
        NovaBookFlow.handleAnswer("Card Co")
        NovaBookFlow.handleAnswer("Card job")
        NovaBookFlow.handleAnswer("1")
        NovaBookFlow.handleAnswer("1200")
        NovaBookFlow.handleAnswer("skip")
        check(
            "C7: the card walk lands on CONFIRM — and NO record exists before Create",
            NovaBookFlow.currentStep() == NovaBookFlow.CONFIRM &&
                NovaBook.search("Card Person").isEmpty(),
            "step=${NovaBookFlow.currentStep()} found=${NovaBook.search("Card Person").size}"
        )
        val summary = NovaBookFlow.summaryLines(liveDraft())
        check(
            "C7: the review names the record that will be created",
            summary.any { it.contains("Card Person") } &&
                summary.any { it.contains("Card job") && it.contains("$1,200") },
            "summary=$summary"
        )
        NovaBookFlow.confirmCreate()
        val rec = NovaBook.search("Card Person")
        val deal = rec.firstOrNull()?.optJSONArray("deals")?.optJSONObject(0)
        check(
            "C7: Create runs the finish — the record stands with the stated amount, the flow is cleared",
            rec.size == 1 && deal != null && NovaBook.dealAmountCents(deal) == 120_000L &&
                NovaBookFlow.currentStep().isEmpty(),
            "found=${rec.size} deal=$deal step=${NovaBookFlow.currentStep()}"
        )
    }

    // ---------- C8: standing drafts ----------

    private fun c8StandingDraft() {
        seedFlow(
            "add", NovaBookFlow.ASK_STAGE,
            JSONObject().put("name", "Left Person").put("company", "Left Co")
                .put("hasDeal", true).put("dealTitle", "Left job"),
            parked = true
        )
        val summary = NovaBookFlow.standingAddSummary()
        check(
            "C8: a parked draft is named honestly — whose it is, its step, parked",
            summary != null && summary.contains("Left Person") &&
                summary.contains("stage") && summary.contains("parked"),
            "summary=$summary"
        )
        val adopted = NovaBookFlow.adoptStandingAddDraft()
        check(
            "C8: adopting hands the draft to the form and clears its seat",
            adopted != null && adopted.optString("company") == "Left Co" &&
                NovaBookFlow.standingAddSummary() == null &&
                NovaBook.search("Left Person").isEmpty(),
            "adopted=$adopted"
        )
        seedFlow(
            "add", NovaBookFlow.ASK_COMPANY,
            JSONObject().put("name", "Clear Person")
        )
        NovaBookFlow.discardStandingAddDraft()
        check(
            "C8: discarding clears the draft and creates nothing",
            NovaBookFlow.standingAddSummary() == null &&
                NovaBook.search("Clear Person").isEmpty() &&
                NovaBookFlow.currentStep().isEmpty()
        )
    }

    // ---------- C9: DUP_DECIDE on the card road ----------

    private fun c9DupOnCardRoad() {
        NovaBookFlow.startAddInChat(chatId)
        NovaBookFlow.handleAnswer("Card Person")
        NovaBookFlow.handleAnswer("Card Co")
        NovaBookFlow.handleAnswer("Second job")
        NovaBookFlow.handleAnswer("2")
        NovaBookFlow.handleAnswer("skip")
        NovaBookFlow.handleAnswer("skip")
        check(
            "C9: the card walk reaches CONFIRM for a duplicate too",
            NovaBookFlow.currentStep() == NovaBookFlow.CONFIRM,
            "step=${NovaBookFlow.currentStep()}"
        )
        NovaBookFlow.confirmCreate()
        check(
            "C9: Create runs the duplicate check — the machine parks at DUP_DECIDE",
            NovaBookFlow.currentStep() == NovaBookFlow.DUP_DECIDE,
            "step=${NovaBookFlow.currentStep()}"
        )
        NovaBookFlow.handleAnswer("add anyway")
        check(
            "C9: add-anyway stands both records and clears the flow",
            NovaBook.search("Card Person").size == 2 && NovaBookFlow.currentStep().isEmpty(),
            "count=${NovaBook.search("Card Person").size}"
        )
    }

    // ---------- C10: surface pins ----------

    private fun c10SurfacePins() {
        val pageSrc = src("NovaBookPage.kt")
        val actSrc = src("NovaMainActivity.kt")
        val formSrc = src("NovaBookForm.kt")
        // FREEZE RE-POINT (build 65): the book doc lives at
        // docs/product/book.md on the merged base (the docs
        // reorganization landed after this lane's base); the
        // pinned content checks below stand unchanged.
        val bookMd = File(tree, "project/assets/docs/product/book.md").readText(Charsets.UTF_8)
        check(
            "C10: the tab's + New customer opens the in-tab form, not the chat bounce",
            pageSrc.contains("show(\"bookAdd\")") && !pageSrc.contains("NovaBookFlow.startAdd(act)")
        )
        check(
            "C10: the record page carries Edit and the activity dispatches both form screens",
            pageSrc.contains("show(\"bookEdit\"") &&
                actSrc.contains("\"bookAdd\" ->") && actSrc.contains("\"bookEdit\" ->") &&
                formSrc.contains("NovaBookFlow.formCreate") &&
                formSrc.contains("NovaBookFlow.formDuplicate")
        )
        check(
            "C10: book.md tells the new truth — the form in the tab; a typed message never taken as an answer",
            bookMd.contains("the form in the tab, the card in chat") &&
                bookMd.contains("never taken as an answer") &&
                !bookMd.contains("buttons are doors into these same flows in chat")
        )
    }
}
