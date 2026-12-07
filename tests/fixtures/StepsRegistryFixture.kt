package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * StepsRegistryFixture — the vc238 §REGISTRY +
 * §DEEP-PARTS checks (build 146 — owner, 2026-12-07:
 * "So u need to update the registry right" / "Add
 * this to this build", on the diagnosis reported to
 * him from the 145 tree: the live line composed only
 * for the six standing kinds, so most steps read the
 * bare "Working" with the wrench; and the dropdown's
 * deep parts starved — no source detail for terminal
 * or edit steps, no target stamped at the seams).
 *
 * Host proof over the pure seams:
 *  - REGISTRY: every producer stamp the census counted
 *    resolves to a kind (NovaStepsView.stepKindOf), and
 *    a kinded record composes its real phrase — a
 *    calendar step reads "Reading your calendar", a
 *    reminder its own phrase, a phone-automation step
 *    its own — never the bare "Working".
 *  - FALLBACK: a record whose stamp maps to no kind
 *    composes from its own deed phrase (compressed
 *    honestly to four words), then from its target;
 *    "Working" stands only for a record carrying no
 *    kind, no deed phrase and no target.
 *  - STANDING: the six standing kinds' example lines
 *    are byte-identical to 145's (his examples of
 *    record).
 *  - DEEP PARTS: a terminal record's dropdown carries
 *    its full command as the source detail; an edit
 *    record's carries its full path; a settled tool
 *    step's dropdown carries its stamped result line
 *    (the record's `found`, as the step engine's
 *    settle seam stamps it).
 *  - SEAMS (source pins): the step engine stamps the
 *    target from the call's own arguments; the phone
 *    tools / hands / self-view plumbing stamps its
 *    detail as the target.
 *
 * Usage: StepsRegistryFixture <tempdir> <checkoutRoot>
 */
object StepsRegistryFixture {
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

    private fun rec(
        id: String, type: String, icon: String, title: String, doing: String,
        state: String = "done", detail: String = "", target: String = "",
        extra: (JSONObject) -> Unit = {}
    ): JSONObject {
        val o = JSONObject()
            .put("kind", "step").put("id", id).put("type", type).put("icon", icon)
            .put("title", title).put("doing", doing).put("state", state)
            .put("ts", 1_000L).put("settledTs", 2_000L)
        if (detail.isNotEmpty()) o.put("detail", detail)
        if (target.isNotEmpty()) o.put("target", target)
        extra(o)
        return o
    }

    private fun words(s: String): Int =
        s.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.size

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        val viewSrc = src("NovaStepsView.kt")
        val engineSrc = src("NovaStepEngine.kt")
        val phoneToolsSrc = src("NovaPhoneTools.kt")
        val phoneHandsSrc = src("NovaPhoneHands.kt")
        val selfViewSrc = src("NovaSelfView.kt")
        val autoRunSrc = src("NovaAutoRun.kt")

        // ---------- records, in the emit sites' shapes ----------
        // NovaChat's calendar branch shape (emit "tool"/"calendar").
        val calendarRec = rec(
            "r1", "tool", "calendar", "Read your calendar", "Reading your calendar"
        )
        // NovaChat's reminder shape (emit "reminder"/"clock",
        // the reminder text as the detail).
        val reminderRec = rec(
            "r2", "reminder", "clock", "Setting a reminder", "Setting your reminder",
            detail = "buy milk"
        )
        // NovaAutoRun's action shape (emitTool "tool"/iconFor,
        // the action's label now stamped as the target).
        val phoneAutoRec = rec(
            "r3", "tool", "tap", "Tap on your phone", "Tapping on your phone",
            detail = "Running on your phone", target = "Settings"
        )
        // The step engine's own stamp for a phone_batch call
        // (iconFor -> "automation", doing from doingWordFor).
        val automationRec = rec(
            "r4", "tool", "automation", "Working on your phone", "Working on your phone"
        )
        // The step engine's stamp for an email call, with the
        // seam's arg target (the call's title field).
        val mailRec = rec(
            "r5", "tool", "mail", "Working on your mail", "Working on your mail",
            target = "Weekly report"
        )
        // NovaAttach's download shape (emit "download"/"download",
        // the url as the detail).
        val downloadRec = rec(
            "r6", "download", "download", "Downloading Nova-v15.5.146.apk",
            "Downloading Nova-v15.5.146.apk",
            detail = "https://example.com/files/Nova-v15.5.146.apk"
        )
        // An unmapped stamp carrying its own deed phrase.
        val doingFallbackRec = rec(
            "r7", "tool", "gadget", "Polish the fittings", "Polishing the brass fittings today"
        )
        // An unmapped stamp carrying nothing at all.
        val bareRec = rec("r8", "tool", "gadget", "Step", "")
        // An unmapped stamp carrying only a target.
        val targetOnlyRec = rec(
            "r9", "tool", "gadget", "Step", "",
            target = "/sdcard/Download/report.pdf"
        )

        // ---------- REGISTRY: the stamps resolve ----------
        check("REGISTRY the widened stamps resolve to their kinds",
            NovaStepsView.stepKindOf(calendarRec) == "CALENDAR" &&
                NovaStepsView.stepKindOf(reminderRec) == "REMINDER" &&
                NovaStepsView.stepKindOf(phoneAutoRec) == "PHONE" &&
                NovaStepsView.stepKindOf(automationRec) == "PHONE" &&
                NovaStepsView.stepKindOf(mailRec) == "MAIL" &&
                NovaStepsView.stepKindOf(downloadRec) == "DOWNLOAD" &&
                NovaStepsView.stepKindOf(
                    rec("k1", "tool", "shield", "Lock the phone", "Locking your phone")
                ) == "VERIFY" &&
                NovaStepsView.stepKindOf(
                    rec("k2", "tool", "agents", "Workflow: Deploy", "Running workflow Deploy")
                ) == "AGENTS" &&
                NovaStepsView.stepKindOf(
                    rec("k3", "voicenote", "generic", "Sending a voice note", "Sending your voice note")
                ) == "SPEAK")

        // ---------- REGISTRY: the phrases are real ----------
        check("REGISTRY a calendar step composes its real phrase, not Working",
            NovaStepsView.stepLineText(calendarRec) == "Reading your calendar")
        check("REGISTRY a reminder step composes its real phrase, not Working",
            NovaStepsView.stepLineText(reminderRec) == "Setting your reminder")
        check("REGISTRY a phone-automation step composes its real phrase, not Working",
            NovaStepsView.stepLineText(phoneAutoRec) == "Tapping on your phone" &&
                NovaStepsView.stepLineText(automationRec) == "Working on your phone" &&
                NovaStepsView.stepLineText(automationRec) != NovaStepsView.WORKING_LINE)
        check("REGISTRY a mail step composes its real phrase, not Working",
            NovaStepsView.stepLineText(mailRec) == "Working on your mail")
        check("REGISTRY a download step composes its real phrase, not Working",
            NovaStepsView.stepLineText(downloadRec) == "Downloading Nova-v15.5.146.apk")

        // ---------- FALLBACK: phrase, then target, then Working ----------
        check("FALLBACK an unmapped record composes from its own deed phrase, compressed honestly",
            NovaStepsView.stepKindOf(doingFallbackRec) == "OTHER" &&
                NovaStepsView.stepLineText(doingFallbackRec) == "Polishing brass fittings today")
        check("FALLBACK an unmapped record with only a target composes from the target",
            NovaStepsView.stepLineText(targetOnlyRec) == "Working report file")
        check("FALLBACK Working stands only for a record with no kind, no phrase and no target",
            NovaStepsView.stepLineText(bareRec) == NovaStepsView.WORKING_LINE &&
                NovaStepsView.stepLineText(bareRec) == "Working")

        // ---------- the cap holds over the widened registry ----------
        val capSet = listOf(
            calendarRec, reminderRec, phoneAutoRec, automationRec, mailRec,
            downloadRec, doingFallbackRec, bareRec, targetOnlyRec
        )
        check("REGISTRY every widened line stands at four words or fewer",
            capSet.all { words(NovaStepsView.stepLineText(it)) in 1..4 })

        // ---------- the icon leg agrees ----------
        check("REGISTRY the icon leg gives the widened families their own glyphs",
            NovaStepsView.codexKindFor(calendarRec) == "calendar" &&
                NovaStepsView.codexIconRes("calendar") == "ic_step_calendar" &&
                NovaStepsView.codexKindFor(mailRec) == "mail" &&
                NovaStepsView.codexIconRes("mail") == "ic_step_mail" &&
                NovaStepsView.codexKindFor(phoneAutoRec) == "tap" &&
                NovaStepsView.codexIconRes("tap") == "ic_step_tap" &&
                NovaStepsView.stepIconResFor("tool", "calendar") == "ic_step_calendar" &&
                NovaStepsView.stepIconResFor("tool", "mail") == "ic_step_mail")

        // ---------- STANDING: the six kinds' examples, byte-identical ----------
        val searchGitHub = rec(
            "s1", "tool", "search", "Search the web", "Searching the web",
            detail = "android sdk phone automation"
        ) { it.put("sites", JSONArray().put("https://github.com/search?q=android")) }
        val readCanon = rec(
            "s2", "tool", "book", "Read android-sdk-automation.md", "Reading the file",
            detail = "lines 1 to 40",
            target = "/home/nova/knowledge/android-sdk-automation.md"
        )
        val terminalLs = rec(
            "s3", "tool", "terminal", "Run ls", "Running that in the terminal",
            detail = "ls -la ~/knowledge"
        )
        val editDisplay = rec(
            "s4", "tool", "edit", "Edit NovaMainActivity.kt", "Editing display",
            target = "/app/src/NovaMainActivity.kt"
        ) { it.put("adds", 12).put("dels", 3) }
        val fetchTube = rec(
            "s5", "tool", "fetch", "Fetch a page", "Fetching that page",
            detail = "https://www.youtube.com/watch?v=x"
        )
        check("STANDING the six standing kinds' example lines are byte-identical to 145's",
            NovaStepsView.stepLineText(searchGitHub) == "Searching GitHub for automation" &&
                NovaStepsView.stepLineText(readCanon) == "Reading android automation file" &&
                NovaStepsView.stepLineText(terminalLs) == "Running terminal ls command" &&
                NovaStepsView.stepLineText(editDisplay) == "Editing the display file" &&
                NovaStepsView.stepLineText(fetchTube) == "Fetching YouTube page")

        // ---------- DEEP PARTS: the dropdown carries them ----------
        val terminalDeep = rec(
            "d1", "tool", "terminal", "Run git status", "Running that in the terminal",
            detail = "git -C /repo status --short"
        )
        val termLine = NovaStepsView.railLines(JSONArray().put(terminalDeep)).first()
        check("DEEP a terminal step's source detail is its full command, whole",
            termLine.sourceDetail == "git -C /repo status --short" &&
                NovaStepsView.stepDetailLines(termLine, termLine.lineText)
                    .contains("git -C /repo status --short"))

        val editDeepDetail = rec(
            "d2", "tool", "edit", "Edit NovaMainActivity.kt", "Editing display",
            detail = "/app/src/NovaMainActivity.kt"
        )
        val editLine = NovaStepsView.railLines(JSONArray().put(editDeepDetail)).first()
        check("DEEP an edit step's source detail is its full path, and its dropdown carries it",
            editLine.sourceDetail == "/app/src/NovaMainActivity.kt" &&
                NovaStepsView.stepDetailLines(editLine, editLine.lineText)
                    .contains("/app/src/NovaMainActivity.kt"))
        val editDeepTarget = rec(
            "d3", "tool", "edit", "Edit NovaMainActivity.kt", "Editing display",
            target = "/app/src/NovaMainActivity.kt"
        ) { it.put("adds", 4).put("dels", 1) }
        check("DEEP an edit step's source detail forms from its target as READ forms its own",
            NovaStepsView.stepSourceDetail(editDeepTarget) == "/app/src/NovaMainActivity.kt")

        val settledFound = rec(
            "d4", "tool", "calendar", "Read your calendar", "Reading your calendar"
        ) { it.put("found", "3 events on your calendar today") }
        val foundLine = NovaStepsView.railLines(JSONArray().put(settledFound)).first()
        check("DEEP a settled tool step's dropdown carries its stamped result line",
            foundLine.substance == "3 events on your calendar today" &&
                NovaStepsView.stepDetailLines(foundLine, foundLine.lineText)
                    .contains("3 events on your calendar today"))

        // ---------- SEAMS: the stamping stands in the source ----------
        check("SEAM the step engine stamps the target from the call's own arguments",
            engineSrc.contains("argTargetOf") &&
                engineSrc.contains("\"path\", \"url\", \"query\", \"title\"") &&
                engineSrc.contains("st.target.isEmpty()"))
        check("SEAM the phone plumbing stamps its named object as the target",
            phoneToolsSrc.contains("step?.target = detail") &&
                phoneHandsSrc.contains("step?.target = detail") &&
                selfViewSrc.contains("step?.target = detail") &&
                autoRunSrc.contains("target = action.label"))
        check("SEAM the registry and deep-parts legs stand in the view source",
            viewSrc.contains("§REGISTRY") &&
                viewSrc.contains("steadyFallbackLine") &&
                viewSrc.contains("§DEEP-PARTS") &&
                viewSrc.contains("\"TERMINAL\" -> detail.lineSequence()"))

        println("StepsRegistryFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
