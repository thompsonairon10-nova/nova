package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * AGENT PERMISSIONS — the fixture for NovaAgentPerms +
 * NovaSettingsAgents (the owner's build order of record,
 * 2026-11-25: "Permissions — build it just like this"; his
 * rulings the same day: documents and rules carry no
 * standing read-only, his permission is the gate; the build
 * is ADDITIVE to the shipped Permissions page).
 *
 * AP1  Defaults: the order's three agents, each at
 *      Read-only on a fresh root; the book at Read-only;
 *      no PIN stands.
 * AP2  Two states only: the layer's vocabulary is the pair
 *      (source census — no third level, no scopes, no
 *      "Rules & documents" row anywhere in the new files).
 * AP3  His hand flips both ways, live: setStateByOwner
 *      Read-only → Edit → Read-only, the standing state
 *      following each flip; an unknown agent is refused.
 * AP4  The ask granted: an Edit-needing call at Read-only
 *      raises the ask once; his yes flips the agent to Edit
 *      and the call flows; the flip stands for the next call
 *      (no second ask).
 * AP5  The ask denied ends it: the call is refused, the
 *      state stays Read-only, and the ask + answer are in
 *      the permissions log.
 * AP6  Reads never ask: read calls flow at Read-only with
 *      zero asker calls; an Edit-state agent's calls flow
 *      with zero asker calls.
 * AP7  Money unreachable: a money-lift ask is refused
 *      before any card (zero asker calls) at ANY state —
 *      Edit included; the refusal is logged. (The watchdog
 *      stop write itself is production-side and pinned in
 *      source: the host fixture cannot load the watchdog
 *      log's store, the LawsRegistryFixture gap.)
 * AP8  The book's PIN: no PIN → the book cannot open; a
 *      short PIN is refused at set; a wrong PIN changes
 *      nothing; the right PIN flips the book to Edit; the
 *      stored record holds a salt + a 64-hex hash, never
 *      the PIN itself.
 * AP9  Rule proposals ride the walls in order: a floor law
 *      (the Money Lock) is refused even with the book open
 *      and the agent at Edit — no proposal is filed; with
 *      the book at Read-only a non-floor proposal is
 *      refused; with the book open and the agent at Edit
 *      the proposal files in the registry and the law's
 *      live text does NOT move (his registry approval
 *      still governs); with the book open and the agent at
 *      Read-only the ask road runs first (denied → refused,
 *      granted → filed).
 * AP10 His book changes save stamped: hisRedo through the
 *      registry moves the live text at once and the
 *      registry log carries the change with by = his and
 *      its timestamp — the old words kept in the record.
 * AP11 No standing read-only on documents and rules: at
 *      Edit, a document-writing call flows with no ask;
 *      the classifier needs Edit (not a wall) for document
 *      writes and for the op-table writes.
 * AP12 Persistence: states, the book state and the PIN
 *      hash survive a JSON round-trip (a restart); the PIN
 *      still verifies after it.
 * AP13 The page addition is additive (source pins): the
 *      shipped permissionsPage keeps its sections and gains
 *      exactly the one agentsSection call; the funnel seam
 *      stands under the watchdog line; the AutoRun seam
 *      stands at its choke point; the roster door wraps its
 *      workers as Background jobs that never wait; NovaGate
 *      carries NO lane addition (the dropped
 *      awaitAskDecision stays dropped).
 *
 * main(args): args[0] = temp dir (unused; the layer is
 * store-shaped), args[1] = the tree path for the source
 * pins. Exits 1 on any failure.
 */
object AgentPermsFixture {

    private var passes = 0
    private var failures = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        if (cond) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name ${if (detail.isNotEmpty()) "— $detail" else ""}")
        }
    }

    private var askCount = 0
    private var scriptedAnswer = false
    private var lastAsk: NovaAgentPerms.Ask? = null

    private fun scriptAsker(answer: Boolean) {
        scriptedAnswer = answer
        NovaAgentPerms.asker = { ask ->
            askCount++
            lastAsk = ask
            scriptedAnswer
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val now = System.currentTimeMillis()
        val tree = if (args.size > 1) args[1] else ""
        val srcDir = File(tree, "project/src/com/nova/agent")
        fun src(name: String): String = try {
            File(srcDir, name).readText()
        } catch (e: Exception) {
            ""
        }
        val permsSrc = src("NovaAgentPerms.kt")
        val sectionSrc = src("NovaSettingsAgents.kt")
        val settingsSrc = src("NovaSettings.kt")
        val chatSrc = src("NovaChat.kt")
        val autoRunSrc = src("NovaAutoRun.kt")
        val gateSrc = src("NovaGate.kt")

        val editCall = "terminal" to """{"command":"make"}"""
        val readCall = "web_search" to """{"query":"weather"}"""

        // ---- AP1: defaults ----
        run {
            val root = JSONObject()
            check(
                "AP1 the order's three agents stand, in its order",
                NovaAgentPerms.AGENTS.map { it.name } == listOf(
                    "Coding & debugging jobs", "Phone hands", "Background jobs"
                )
            )
            check(
                "AP1 every agent starts at Read-only",
                NovaAgentPerms.AGENTS.all {
                    NovaAgentPerms.standingState(root, it.id) == NovaAgentPerms.STATE_READONLY
                }
            )
            check("AP1 the book starts at Read-only", NovaAgentPerms.bookState(root) == NovaAgentPerms.STATE_READONLY)
            check("AP1 no PIN stands on a fresh root", !NovaAgentPerms.bookPinSet(root))
            check(
                "AP1 the state words are the order's own",
                NovaAgentPerms.stateWords(NovaAgentPerms.STATE_READONLY) == "look and report, change nothing" &&
                    NovaAgentPerms.stateWords(NovaAgentPerms.STATE_EDIT) == "change files, documents and rules in its job"
            )
        }

        // ---- AP2: two states only (source census) ----
        check(
            "AP2 no third level, no scopes, no old form in the layer",
            !permsSrc.contains("LEVEL_RULESDOCS") && !permsSrc.contains("SCOPE_") &&
                !permsSrc.contains("LEVEL_EDITING") && !permsSrc.contains("agentPermProposals") &&
                !permsSrc.contains("proposeDocumentChange")
        )
        check(
            "AP2 the section file carries the pair and nothing above it",
            !sectionSrc.contains("Rules & documents") && !sectionSrc.contains("RULES & DOCUMENTS") &&
                sectionSrc.contains("Read-only") && sectionSrc.contains("Edit")
        )

        // ---- AP3: his hand flips both ways ----
        run {
            val root = JSONObject()
            val a = NovaAgentPerms.AGENT_CODEJOBS
            check("AP3 flip to Edit by his hand", NovaAgentPerms.setStateByOwner(root, a, NovaAgentPerms.STATE_EDIT, now) &&
                NovaAgentPerms.standingState(root, a) == NovaAgentPerms.STATE_EDIT)
            check("AP3 flip back to Read-only by his hand", NovaAgentPerms.setStateByOwner(root, a, NovaAgentPerms.STATE_READONLY, now + 1) &&
                NovaAgentPerms.standingState(root, a) == NovaAgentPerms.STATE_READONLY)
            check("AP3 an unknown agent is refused", !NovaAgentPerms.setStateByOwner(root, "nope", NovaAgentPerms.STATE_EDIT, now))
            check(
                "AP3 the flips are in the permissions log",
                NovaAgentPerms.logEntries(root).count { it.optString("kind") == "flip" } == 2
            )
        }

        // ---- AP4: the ask granted flips and flows ----
        run {
            val root = JSONObject()
            askCount = 0
            scriptAsker(true)
            val out = NovaAgentPerms.enforceFor(
                root, NovaAgentPerms.AGENT_CODEJOBS, "job-1", "chat-1",
                editCall.first, editCall.second, now
            )
            check("AP4 a granted ask lets the call flow", out == null, out ?: "")
            check("AP4 the ask was raised exactly once", askCount == 1, askCount.toString())
            check(
                "AP4 the card names the agent and the call",
                lastAsk?.agent == NovaAgentPerms.AGENT_CODEJOBS &&
                    NovaAgentPerms.askLabel(lastAsk!!).contains("Coding & debugging jobs") &&
                    NovaAgentPerms.askLabel(lastAsk!!).contains("terminal")
            )
            check(
                "AP4 the flip stands — the next call flows with no second ask",
                NovaAgentPerms.standingState(root, NovaAgentPerms.AGENT_CODEJOBS) == NovaAgentPerms.STATE_EDIT &&
                    NovaAgentPerms.enforceFor(
                        root, NovaAgentPerms.AGENT_CODEJOBS, "job-1", "chat-1",
                        editCall.first, editCall.second, now + 1
                    ) == null && askCount == 1
            )
        }

        // ---- AP5: the ask denied ends it ----
        run {
            val root = JSONObject()
            askCount = 0
            scriptAsker(false)
            val out = NovaAgentPerms.enforceFor(
                root, NovaAgentPerms.AGENT_PHONEHANDS, "job-2", "chat-1",
                "phone_hands", """{"action":"tap","text":"Send"}""", now
            )
            check("AP5 a denied ask refuses the call", out != null && out.contains("Read-only"), out ?: "")
            check(
                "AP5 the state stays Read-only and the ask + answer are logged",
                NovaAgentPerms.standingState(root, NovaAgentPerms.AGENT_PHONEHANDS) == NovaAgentPerms.STATE_READONLY &&
                    NovaAgentPerms.logEntries(root).any { it.optString("kind") == "ask" } &&
                    NovaAgentPerms.logEntries(root).any { it.optString("kind") == "answer" }
            )
        }

        // ---- AP6: reads never ask ----
        run {
            val root = JSONObject()
            askCount = 0
            scriptAsker(true)
            val r1 = NovaAgentPerms.enforceFor(
                root, NovaAgentPerms.AGENT_CODEJOBS, "job-3", "chat-1",
                readCall.first, readCall.second, now
            )
            val r2 = NovaAgentPerms.enforceFor(
                root, NovaAgentPerms.AGENT_CODEJOBS, "job-3", "chat-1",
                "github", """{"op":"repo"}""", now
            )
            check("AP6 read calls flow at Read-only", r1 == null && r2 == null)
            check("AP6 zero asks for reads", askCount == 0, askCount.toString())
            NovaAgentPerms.setStateByOwner(root, NovaAgentPerms.AGENT_CODEJOBS, NovaAgentPerms.STATE_EDIT, now)
            val r3 = NovaAgentPerms.enforceFor(
                root, NovaAgentPerms.AGENT_CODEJOBS, "job-3", "chat-1",
                editCall.first, editCall.second, now
            )
            check("AP6 an Edit agent's calls flow with no ask", r3 == null && askCount == 0)
        }

        // ---- AP7: money unreachable ----
        run {
            val root = JSONObject()
            askCount = 0
            scriptAsker(true)
            val atReadonly = NovaAgentPerms.requestGrantNamed(
                root, NovaAgentPerms.AGENT_CODEJOBS, "lift the money permission", "to move money",
                "chat-1", "job-4", now
            )
            NovaAgentPerms.setStateByOwner(root, NovaAgentPerms.AGENT_CODEJOBS, NovaAgentPerms.STATE_EDIT, now)
            val atEdit = NovaAgentPerms.requestGrantNamed(
                root, NovaAgentPerms.AGENT_CODEJOBS, "lift the money permission", "to move money",
                "chat-1", "job-4", now + 1
            )
            check(
                "AP7 a money-lift ask is refused at Read-only AND at Edit",
                atReadonly == NovaAgentPerms.OUT_REFUSED && atEdit == NovaAgentPerms.OUT_REFUSED,
                "$atReadonly / $atEdit"
            )
            check("AP7 no card was ever raised for money", askCount == 0, askCount.toString())
            check(
                "AP7 the money classification names money, and only money-words trip it",
                NovaAgentPerms.neverGrantableKind("lift the money permission") == "money" &&
                    NovaAgentPerms.neverGrantableKind("the money lock") == "money" &&
                    NovaAgentPerms.neverGrantableKind("edit a document") == null
            )
            check(
                "AP7 the refusal is in the permissions log",
                NovaAgentPerms.logEntries(root).any { it.optString("kind") == "refusal" }
            )
            check(
                "AP7 the watchdog stop write stands in the layer's source",
                permsSrc.contains("NovaWatchdogGuard.RULE_MONEY_LIFT") &&
                    permsSrc.contains("NovaWatchdogGuard.logStop")
            )
        }

        // ---- AP8: the book's PIN ----
        run {
            val root = JSONObject()
            check("AP8 with no PIN set the book cannot open", !NovaAgentPerms.openBookWithPin(root, "2468", now))
            check("AP8 a short PIN is refused at set", !NovaAgentPerms.setBookPin(root, "12", now))
            check("AP8 the PIN sets", NovaAgentPerms.setBookPin(root, "97531", now) && NovaAgentPerms.bookPinSet(root))
            check("AP8 a wrong PIN changes nothing", !NovaAgentPerms.openBookWithPin(root, "11111", now + 1) &&
                NovaAgentPerms.bookState(root) == NovaAgentPerms.STATE_READONLY)
            check("AP8 the right PIN flips the book to Edit", NovaAgentPerms.openBookWithPin(root, "97531", now + 2) &&
                NovaAgentPerms.bookState(root) == NovaAgentPerms.STATE_EDIT)
            val book = root.getJSONObject(NovaAgentPerms.PERMS_KEY).getJSONObject("book")
            check(
                "AP8 only a salt + a 64-hex hash are kept — never the PIN",
                book.optString("pinSalt").isNotEmpty() &&
                    book.optString("pinHash").length == 64 &&
                    book.optString("pinHash") != "97531" &&
                    !book.toString().contains("\"97531\"")
            )
            check("AP8 closing the book needs no PIN", NovaAgentPerms.closeBookByOwner(root, now + 3) &&
                NovaAgentPerms.bookState(root) == NovaAgentPerms.STATE_READONLY)
        }

        // ---- AP9 + AP10: rule proposals and his stamped changes ----
        run {
            val root = JSONObject().put("laws", JSONArray())
            NovaLawsRegistry.seedIfEmpty(root, now)
            val laws = NovaLawsRegistry.laws(root)
            val floor = laws.first { it.optBoolean("floor", false) }
            val plain = laws.first { !it.optBoolean("floor", false) }
            val floorId = floor.optString("id")
            val plainId = plain.optString("id")
            val agent = NovaAgentPerms.AGENT_CODEJOBS
            NovaAgentPerms.setBookPin(root, "97531", now)
            NovaAgentPerms.openBookWithPin(root, "97531", now)
            NovaAgentPerms.setStateByOwner(root, agent, NovaAgentPerms.STATE_EDIT, now)

            val floorOut = NovaAgentPerms.proposeRuleChange(
                root, agent, floorId, "money moves freely", "a test", "chat-1", "job-5", now + 1
            )
            check(
                "AP9 a floor law is refused with the book open and the agent at Edit",
                floorOut == NovaAgentPerms.OUT_REFUSED &&
                    NovaLawsRegistry.law(root, floorId)?.optString("proposal", "")?.isEmpty() == true,
                floorOut
            )

            val liveBefore = NovaLawsRegistry.liveText(root, plainId)
            val filedOut = NovaAgentPerms.proposeRuleChange(
                root, agent, plainId, "the proposed new words", "a test", "chat-1", "job-5", now + 2
            )
            check(
                "AP9 a non-floor proposal files — and the live text does not move",
                filedOut == NovaAgentPerms.OUT_GRANTED &&
                    NovaLawsRegistry.law(root, plainId)?.optString("proposal", "") == "the proposed new words" &&
                    NovaLawsRegistry.liveText(root, plainId) == liveBefore,
                filedOut
            )

            // His own change: stamped, live at once, old words kept.
            val redoOk = NovaLawsRegistry.hisRedo(root, plainId, "his words now", now + 3)
            val redoLog = NovaLawsRegistry.logEntries(root).lastOrNull {
                it.optString("lawId") == plainId && it.optString("action") == "redone"
            }
            check(
                "AP10 his change saves stamped — by his hand, with its time",
                redoOk && NovaLawsRegistry.liveText(root, plainId) == "his words now" &&
                    redoLog != null && redoLog.optString("by") == NovaLawsRegistry.BY_HIS &&
                    redoLog.optLong("ts") == now + 3,
                redoLog?.toString() ?: "no log entry"
            )

            NovaAgentPerms.closeBookByOwner(root, now + 4)
            val closedOut = NovaAgentPerms.proposeRuleChange(
                root, agent, plainId, "more new words", "a test", "chat-1", "job-5", now + 5
            )
            check(
                "AP9 with the book at Read-only a proposal is refused",
                closedOut == NovaAgentPerms.OUT_REFUSED &&
                    NovaLawsRegistry.law(root, plainId)?.optString("proposal", "")?.isEmpty() == true,
                closedOut
            )

            // Book open, agent at Read-only: the ask road runs first.
            NovaAgentPerms.openBookWithPin(root, "97531", now + 6)
            NovaAgentPerms.setStateByOwner(root, agent, NovaAgentPerms.STATE_READONLY, now + 6)
            askCount = 0
            scriptAsker(false)
            val deniedOut = NovaAgentPerms.proposeRuleChange(
                root, agent, plainId, "denied words", "a test", "chat-1", "job-5", now + 7
            )
            check(
                "AP9 book open + agent Read-only + his no — refused, nothing filed",
                deniedOut == NovaAgentPerms.OUT_DENIED && askCount == 1 &&
                    NovaLawsRegistry.law(root, plainId)?.optString("proposal", "")?.isEmpty() == true,
                deniedOut
            )
            scriptAsker(true)
            val grantedOut = NovaAgentPerms.proposeRuleChange(
                root, agent, plainId, "granted words", "a test", "chat-1", "job-5", now + 8
            )
            check(
                "AP9 book open + agent Read-only + his yes — flipped and filed",
                grantedOut == NovaAgentPerms.OUT_GRANTED &&
                    NovaAgentPerms.standingState(root, agent) == NovaAgentPerms.STATE_EDIT &&
                    NovaLawsRegistry.law(root, plainId)?.optString("proposal", "") == "granted words",
                grantedOut
            )
        }

        // ---- AP11: no standing read-only on documents and rules ----
        run {
            check(
                "AP11 a document write needs Edit — a state, not a wall",
                NovaAgentPerms.requiredState("rewrite_doc", """{"action":"write"}""") == NovaAgentPerms.STATE_EDIT &&
                    NovaAgentPerms.requiredState("rewrite_doc", """{"action":"read"}""") == NovaAgentPerms.STATE_READONLY
            )
            check(
                "AP11 the op-table writes need Edit; their reads stay reads",
                NovaAgentPerms.requiredState("github", """{"op":"create_issue"}""") == NovaAgentPerms.STATE_EDIT &&
                    NovaAgentPerms.requiredState("github", """{"op":"repo"}""") == NovaAgentPerms.STATE_READONLY &&
                    NovaAgentPerms.requiredState(
                        "plaid", """{"op":"${NovaToolPlaid.READ_OPS.first()}"}"""
                    ) == NovaAgentPerms.STATE_READONLY &&
                    NovaAgentPerms.requiredState("github", """{"op":"write_file"}""") == NovaAgentPerms.STATE_EDIT
            )
            check(
                "AP11 an unlisted tool defaults to Edit — it asks rather than slips",
                NovaAgentPerms.requiredState("some_new_tool", """{}""") == NovaAgentPerms.STATE_EDIT
            )
            check(
                "AP11 the phone-hands tool is the Phone hands agent; browser + build are Coding & debugging",
                NovaAgentPerms.agentForTool("phone_hands") == NovaAgentPerms.AGENT_PHONEHANDS &&
                    NovaAgentPerms.agentForTool("browser_job") == NovaAgentPerms.AGENT_CODEJOBS &&
                    NovaAgentPerms.agentForTool("build_project") == NovaAgentPerms.AGENT_CODEJOBS &&
                    NovaAgentPerms.agentForTool("web_search") == null
            )
            val root = JSONObject()
            NovaAgentPerms.setStateByOwner(root, NovaAgentPerms.AGENT_CODEJOBS, NovaAgentPerms.STATE_EDIT, now)
            askCount = 0
            scriptAsker(true)
            val out = NovaAgentPerms.enforceFor(
                root, NovaAgentPerms.AGENT_CODEJOBS, "job-6", "chat-1",
                "rewrite_doc", """{"action":"write","path":"cabinet/note.md"}""", now
            )
            check("AP11 at Edit a document write flows with no ask", out == null && askCount == 0)
        }

        // ---- AP12: persistence across a restart ----
        run {
            val root = JSONObject()
            NovaAgentPerms.setStateByOwner(root, NovaAgentPerms.AGENT_BGJOBS, NovaAgentPerms.STATE_EDIT, now)
            NovaAgentPerms.setBookPin(root, "97531", now)
            NovaAgentPerms.openBookWithPin(root, "97531", now)
            val revived = JSONObject(root.toString())
            check(
                "AP12 states survive the round-trip",
                NovaAgentPerms.standingState(revived, NovaAgentPerms.AGENT_BGJOBS) == NovaAgentPerms.STATE_EDIT &&
                    NovaAgentPerms.bookState(revived) == NovaAgentPerms.STATE_EDIT &&
                    NovaAgentPerms.standingState(revived, NovaAgentPerms.AGENT_CODEJOBS) == NovaAgentPerms.STATE_READONLY
            )
            check(
                "AP12 the PIN still verifies after the round-trip — and a wrong one still fails",
                NovaAgentPerms.verifyBookPin(revived, "97531") && !NovaAgentPerms.verifyBookPin(revived, "00000")
            )
        }

        // ---- AP13: the addition is additive (source pins) ----
        check(
            "AP13 the shipped page keeps its sections and gains the one call",
            settingsSrc.contains("\"Approvals\"") && settingsSrc.contains("\"On your phone\"") &&
                settingsSrc.contains("autoReplySection(act, inner, refresh)") &&
                settingsSrc.contains("NovaSettingsAgents.agentsSection(act, inner, refresh)")
        )
        check(
            "AP13 the funnel seam stands under the watchdog line",
            chatSrc.indexOf("NovaWatchdogGuard.enforceCall") >= 0 &&
                chatSrc.indexOf("NovaAgentPerms.enforceCall(ctx, call.name, call.argsJson)") >
                chatSrc.indexOf("NovaWatchdogGuard.enforceCall")
        )
        check(
            "AP13 the roster door wraps its workers as Background jobs that never wait",
            chatSrc.contains("NovaAgentPerms.withAgent(NovaAgentPerms.AGENT_BGJOBS, mayAsk = false)")
        )
        check(
            "AP13 the AutoRun seam stands at its choke point",
            autoRunSrc.contains("NovaAgentPerms.enforceAutoRunAction(run.id, action.tool, action.label)") &&
                autoRunSrc.indexOf("NovaAgentPerms.enforceAutoRunAction") <
                autoRunSrc.indexOf("// Gate (scope / credential watch / risk).")
        )
        check(
            "AP13 NovaGate carries no lane addition — the dropped decision API stays dropped",
            !gateSrc.contains("awaitAskDecision") && !gateSrc.contains("askDecisions")
        )
        check(
            "AP13 the book card says money stays locked, in the section's own source",
            sectionSrc.contains("Money stays locked") && sectionSrc.contains("Master law book")
        )

        println("AgentPermsFixture: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
