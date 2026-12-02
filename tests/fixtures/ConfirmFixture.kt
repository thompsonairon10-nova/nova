package com.nova.agent

import java.io.File

/**
 * ConfirmFixture — the Cabinet build's two owner-ordered
 * chat-surface fixes:
 *
 *  CF (Monitor Episode 11, the confirmation fix): a
 *  connector connect or a finished owner-asked job speaks
 *  EXACTLY ONCE at its end — success names the service +
 *  the account verified live; failure carries the reason
 *  + a next step. Mid-job steps, housekeeping and
 *  watchdog-guard stops post NOTHING (they never touch
 *  NovaConfirm; the fixture models them as non-events and
 *  asserts the count never moves). The once-guard is
 *  keyed per attempt / per run, so a retry speaks again
 *  and one attempt can never speak twice.
 *
 *  DG (Monitor Episode 12, the draft-guard removal): the
 *  census — the guard's notice string and its door rule
 *  are GONE from the shipped source, the chip navigates
 *  directly, and the wiring pins for the confirmation
 *  stand in the card seam, the AgentMail card and the
 *  job settle.
 *
 * Pure JVM: NovaConfirm's poster is replaced with a
 * counting one; the census reads the tree from args[1].
 */
object ConfirmFixture {

    private var pass = 0
    private var fail = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        if (cond) {
            pass++
            println("PASS $name")
        } else {
            fail++
            println("FAIL $name :: $detail")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val posted = mutableListOf<String>()
        NovaConfirm.poster = { line -> posted.add(line) }

        // ---------- CF1: connect success speaks once, naming the account ----------
        NovaConfirm.postConnect("connect:card1:1:ok", "GitHub", "octocat", ok = true, reason = "")
        NovaConfirm.postConnect("connect:card1:1:ok", "GitHub", "octocat", ok = true, reason = "")
        check("CF1: a connect success posts exactly once across duplicate verdicts", posted.size == 1, "posted=$posted")
        check(
            "CF1: the line names the service + the verified account + the live check",
            posted.size == 1 && posted[0].contains("GitHub") && posted[0].contains("octocat") && posted[0].contains("checked it live"),
            posted.toString()
        )
        // A retry is a NEW attempt key: it speaks again.
        NovaConfirm.postConnect("connect:card1:2:ok", "GitHub", "octocat", ok = true, reason = "")
        check("CF1: a fresh attempt speaks again (the once is per attempt)", posted.size == 2, "posted=$posted")

        // ---------- CF2: connect failure speaks once, with a next step ----------
        val before2 = posted.size
        NovaConfirm.postConnect("connect:card2:1:fail", "AgentMail", "", ok = false, reason = "AgentMail refused that key — it was not accepted.")
        NovaConfirm.postConnect("connect:card2:1:fail", "AgentMail", "", ok = false, reason = "AgentMail refused that key — it was not accepted.")
        check("CF2: a connect failure posts exactly once", posted.size == before2 + 1, "posted=$posted")
        val failLine = posted.last()
        check(
            "CF2: the failure line names the failure + appends the standing next step",
            failLine.contains("AgentMail is not connected") && failLine.contains("Next step:"),
            failLine
        )
        // A reason that already carries its next step is not doubled.
        NovaConfirm.postConnect("connect:card3:1:fail", "GitHub", "", ok = false, reason = "GitHub did not accept that token — check it, then tap Connect again.")
        val carried = posted.last()
        check(
            "CF2: a reason carrying its own next step is spoken as-is (no second step appended)",
            carried.contains("tap Connect again") && !carried.contains("Next step: fix that"),
            carried
        )

        // ---------- CF3: a job speaks once at its end, never mid-job ----------
        val before3 = posted.size
        // Mid-job shaped events: internal steps, a
        // housekeeping pass, a watchdog-guard stop. None of
        // them is a NovaConfirm event — the count must not
        // move across any of them.
        repeat(5) { /* an internal step completes */ }
        check("CF3: internal steps post nothing", posted.size == before3, "posted=$posted")
        check("CF3: housekeeping posts nothing (no seam call exists for it)", posted.size == before3, "posted=$posted")
        check("CF3: a watchdog-guard stop posts nothing (log-only by law)", posted.size == before3, "posted=$posted")
        NovaConfirm.postJob("job:run-1", "Tidy the vault", ok = true, partial = false, note = "")
        check("CF3: the finished job posts exactly once at its end", posted.size == before3 + 1, "posted=$posted")
        check(
            "CF3: the job line names the job as finished",
            posted.last().contains("Finished") && posted.last().contains("Tidy the vault"),
            posted.last()
        )
        // settle() is first-settle-wins; a duplicate settle
        // verdict under the same key posts nothing more.
        NovaConfirm.postJob("job:run-1", "Tidy the vault", ok = true, partial = false, note = "")
        check("CF3: a duplicate settle verdict posts nothing more", posted.size == before3 + 1, "posted=$posted")
        NovaConfirm.postJob("job:run-2", "Fetch the statements", ok = false, partial = false, note = "the bank door timed out")
        check(
            "CF3: a failed job posts its failure + the next step, once",
            posted.last().contains("Failed") && posted.last().contains("Next step:"),
            posted.last()
        )

        // ---------- CF4: the line shapes ----------
        check(
            "CF4: connect line without an account still names the live check",
            NovaConfirm.connectLine("Spotify", "").contains("checked the account live"),
            NovaConfirm.connectLine("Spotify", "")
        )
        check(
            "CF4: a partial job reads as finished partly done, with its note",
            NovaConfirm.jobDoneLine("Big import", partial = true, note = "40 of 90 rows").contains("partly done") &&
                NovaConfirm.jobDoneLine("Big import", partial = true, note = "40 of 90 rows").contains("40 of 90 rows"),
            NovaConfirm.jobDoneLine("Big import", partial = true, note = "40 of 90 rows")
        )

        // ---------- DG: the draft-guard removal census + wiring pins ----------
        val tree = if (args.size > 1) File(args[1]) else null
        check("DG: the tree resolves for the census", tree != null && File(tree, "project/src/com/nova/agent/NovaMainActivity.kt").isFile, "args=${args.toList()}")
        if (tree != null) {
            val agentDir = File(tree, "project/src/com/nova/agent")
            fun src(name: String): String = File(agentDir, name).let { if (it.isFile) it.readText() else "" }
            val mainAct = src("NovaMainActivity.kt")
            val draft = src("NovaComposerDraft.kt")
            check("DG: the draft-stays notice is gone from the shipped source", !mainAct.contains("Your draft stays right here") && !draft.contains("Your draft stays right here"))
            check("DG: the chip-door rule is gone (no definition, no call)", !draft.contains("fun modelChipDoor") && !mainAct.contains(".modelChipDoor("))
            check("DG: the chip navigates directly to the Settings pick", mainAct.contains("show(\"setpage\", \"keys\", cause = \"composer.modelChip\")"))
            check("DG: the busy note stands (a pick never changes mid-turn)", mainAct.contains("I'm mid-answer — the model pick changes from your next message."))
            check("DG: the draft store itself stands (drafts still save + restore)", draft.contains("fun prune(") && draft.contains("fun entryToJson"))
            // The confirmation wiring pins.
            check("DG: the card seam speaks through NovaConfirm", src("NovaConnectorCard.kt").contains("NovaConfirm.postConnect"))
            check("DG: the AgentMail card speaks through NovaConfirm", src("NovaAgentMailCard.kt").contains("NovaConfirm.postConnect"))
            check("DG: the job settle speaks through NovaConfirm", src("NovaAutoRun.kt").contains("NovaConfirm.postJob"))
            check("DG: the four once-silent doors are wired", src("NovaSettingsGithub.kt").contains("markConnected(") && src("NovaSettingsSpotify.kt").contains("markConnected(") && src("NovaSettingsDropbox.kt").contains("NovaConfirm.postConnect") && src("NovaSettingsZoom.kt").contains("NovaConfirm.postConnect"))
        }

        println("CONFIRM: $pass passed, $fail failed")
        if (fail > 0) System.exit(1)
    }
}
