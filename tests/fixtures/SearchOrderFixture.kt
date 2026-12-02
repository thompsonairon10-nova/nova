package com.nova.agent

import java.io.File
import java.security.MessageDigest

/**
 * SearchOrderFixture — vc214 §SEARCH-ORDER (owner order
 * 2026-12-01 13:18 EST: "It needs to work the right way
 * in order so she can search — should search files then
 * websites, all google, openai, github, YouTube and take
 * then know then proceed the next step"; confirmed
 * 13:20 EST: "Build the search order into 122"): host
 * proof that
 *  - NovaStudyRoads.planFor returns THE SWEEP in his
 *    exact order — cabinet → web (Google) → version-check
 *    → openai → github → repo-law → transcript → frames
 *    → align → crosscheck → distill → use → file — for a
 *    GENERAL problem, not only a study problem;
 *  - the sweep is one sweep from every door (the entry
 *    road no longer narrows the plan — never
 *    one-road-at-a-time);
 *  - the OpenAI stop is honest: it names GPT-6 Sol, the
 *    OpenAI seat that truly stands in her router chain
 *    (NovaBrains Pick.MAIN), and its step text carries
 *    the model-answer label — never dressed as a web
 *    result, never a cross-check source;
 *  - the repo law and the whole-video road ride the
 *    sweep whole;
 *  - her general search teaching (NovaContext) states
 *    the same order, in the same sequence, with the
 *    turn-gate boundary named;
 *  - the Turn Gate's text is UNCHANGED: NovaAnswerStraight
 *    .kt is byte-identical to the frozen vc213 base
 *    (sha256 80935808…) and GATE_BLOCK stands in it.
 *
 * Usage: SearchOrderFixture <tempdir> <laneRoot>
 */
object SearchOrderFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun sha256(f: File): String {
        val d = MessageDigest.getInstance("SHA-256").digest(f.readBytes())
        return d.joinToString("") { "%02x".format(it) }
    }

    private val SWEEP = listOf(
        "cabinet", "web", "version-check", "openai", "github", "repo-law",
        "transcript", "frames", "align", "crosscheck", "distill", "use", "file"
    )

    @JvmStatic
    fun main(args: Array<String>) {
        val lane = File(args[1])
        val general = "how do I reset my router's admin password"

        // ---------- the sweep, exact order, on the general road ----------
        val plan = NovaStudyRoads.planFor(general, NovaStudyRoads.Road.WEB)
        check("the general plan is the sweep in his exact order",
            plan.map { it.kind } == SWEEP)
        check("files first: the cabinet step opens the plan and names the problem",
            plan.first().kind == "cabinet" && plan.first().text.contains(general))

        // ---------- one sweep from every door ----------
        check("the GitHub door returns the same sweep",
            NovaStudyRoads.planFor(general, NovaStudyRoads.Road.GITHUB).map { it.kind } == SWEEP)
        check("the YouTube door returns the same sweep",
            NovaStudyRoads.planFor(general, NovaStudyRoads.Road.YOUTUBE).map { it.kind } == SWEEP)
        check("a study problem rides the same sweep",
            NovaStudyRoads.planFor("SSLException: Unsupported or unrecognized SSL message",
                NovaStudyRoads.Road.WEB).map { it.kind } == SWEEP)

        // ---------- the OpenAI stop, honest form ----------
        val oa = plan.firstOrNull { it.kind == "openai" }
        check("the OpenAI stop stands after Google, before GitHub",
            plan.indexOfFirst { it.kind == "openai" } == 3)
        check("the OpenAI step names the seat, GPT-6 Sol",
            oa != null && oa.text.contains("GPT-6 Sol"))
        check("the OpenAI step labels its answer a MODEL ANSWER",
            oa != null && oa.text.contains("MODEL ANSWER"))
        check("the OpenAI step is never dressed as a web result",
            oa != null && oa.text.contains("never dressed as a web result"))
        check("the seat of record is the OpenAI model id",
            NovaStudyRoads.OPENAI_SEAT_MODEL == "openai/gpt-6-sol" &&
                NovaStudyRoads.OPENAI_SEAT_NAME == "GPT-6 Sol")
        check("the seat truly stands in her MAIN router chain",
            NovaBrains.pickDefaultChain(NovaBrains.Pick.MAIN)
                .contains(NovaStudyRoads.OPENAI_SEAT_MODEL))
        check("her router names the seat GPT-6 Sol",
            NovaBrains.pickSlotFriendly(NovaStudyRoads.OPENAI_SEAT_MODEL) == "GPT-6 Sol")

        // ---------- the standing roads ride whole ----------
        val rl = plan.firstOrNull { it.kind == "repo-law" }
        check("the repo law rides the sweep whole",
            rl != null && rl.text.contains("Nothing from a clone is run"))
        val fr = plan.firstOrNull { it.kind == "frames" }
        check("the whole-video road rides the sweep whole",
            fr != null && fr.text.contains("full length") &&
                plan.any { it.kind == "transcript" } && plan.any { it.kind == "align" })
        check("cross-check, take-the-know, proceed, file close the sweep in order",
            plan.takeLast(4).map { it.kind } == listOf("crosscheck", "distill", "use", "file"))
        val use = plan.firstOrNull { it.kind == "use" }
        check("the use step proceeds to the next step with the know in hand",
            use != null && use.text.contains("proceed to the next step"))

        // ---------- the owner's three additions (13:24 EST) ----------
        // The stop rule, in the plan and in the teaching.
        check("the stop rule rides the cabinet step",
            plan.first().text.contains("ends the search here") &&
                plan.first().text.contains("the sweep does not run out of habit"))
        // The scale rule: the quick look is files + one website stop.
        val quick = NovaStudyRoads.quickLookPlan(general)
        check("the quick look is her files plus one website stop",
            quick.map { it.kind } == listOf("cabinet", "web"))
        check("the quick look closes at the one stop when it answers",
            quick.last().text.contains("it closes here"))
        check("the quick look owes the sweep only on empty or fighting stops",
            quick.last().text.contains("come up empty or fight each other"))
        // Model answers labelled: the distill files them as their own kind.
        val distill = plan.firstOrNull { it.kind == "distill" }
        check("the distill files a model answer as a MODEL ANSWER, its own source kind",
            distill != null && distill.text.contains("files as a MODEL ANSWER") &&
                distill.text.contains("its own source kind"))
        // Model answers at the cross-check: never a primary, never an agreement.
        check("a lone model answer never rides, however primary it claims",
            NovaStudyRoads.crossCheck(listOf(
                NovaStudyRoads.Source(true, "pin the version", modelAnswer = true))) ==
                NovaStudyRoads.CrossVerdict.INSUFFICIENT)
        check("two agreeing model answers never ride",
            NovaStudyRoads.crossCheck(listOf(
                NovaStudyRoads.Source(false, "pin the version", modelAnswer = true),
                NovaStudyRoads.Source(false, "pin the version", modelAnswer = true))) ==
                NovaStudyRoads.CrossVerdict.INSUFFICIENT)
        check("a real primary source rides beside a model answer",
            NovaStudyRoads.crossCheck(listOf(
                NovaStudyRoads.Source(true, "pin the version", modelAnswer = true),
                NovaStudyRoads.Source(true, "pin the version"))) ==
                NovaStudyRoads.CrossVerdict.RIDES)
        check("a model answer never breaks a real fight into a ride",
            NovaStudyRoads.crossCheck(listOf(
                NovaStudyRoads.Source(false, "pin the version"),
                NovaStudyRoads.Source(false, "upgrade everything"),
                NovaStudyRoads.Source(true, "pin the version", modelAnswer = true))) ==
                NovaStudyRoads.CrossVerdict.BLOCKED_FIGHT)

        // ---------- the general teaching states the same order ----------
        val ctx = File(lane, "project/src/com/nova/agent/NovaContext.kt").readText()
        val blockStart = ctx.indexOf("The search order (never break this)")
        check("NovaContext carries the search-order teaching", blockStart >= 0)
        val blockEnd = if (blockStart >= 0) ctx.indexOf("sb.append", blockStart + 10) else -1
        val block = if (blockStart >= 0 && blockEnd > blockStart) ctx.substring(blockStart, blockEnd) else ""
        val iFiles = block.indexOf("Your own files first")
        val iGoogle = block.indexOf("Google")
        val iOpenAi = block.indexOf("OpenAI")
        val iGithub = block.indexOf("GitHub")
        val iYoutube = block.indexOf("YouTube")
        val iKnow = block.indexOf("Take the know")
        val iProceed = block.indexOf("proceed to the next step")
        check("the teaching runs files → Google → OpenAI → GitHub → YouTube → know → proceed",
            iFiles >= 0 && iFiles < iGoogle && iGoogle < iOpenAi && iOpenAi < iGithub &&
                iGithub < iYoutube && iYoutube < iKnow && iKnow < iProceed)
        check("the teaching labels the OpenAI answer a model answer",
            block.contains("model answer, labelled as one, never as a web result"))
        check("the teaching names the turn-gate boundary",
            block.contains("the turn gate's call"))
        check("the teaching states the stop rule",
            block.contains("the search ends — the sweep does not run out of habit"))
        check("the teaching states the scale rule",
            block.contains("the full sweep is for real searches") &&
                block.contains("may close after your files plus one website stop") &&
                block.contains("come up empty or fight each other"))
        check("the teaching files model answers as their own kind, never primary",
            block.contains("files as a MODEL ANSWER, its own source kind") &&
                block.contains("never counts as a primary source at the cross-check"))

        // ---------- the Turn Gate's text is unchanged ----------
        val gateFile = File(lane, "project/src/com/nova/agent/NovaAnswerStraight.kt")
        check("NovaAnswerStraight.kt byte-identical to the vc213 base (gate untouched)",
            sha256(gateFile) == "80935808f864c2c721171de89360a2f2c8e0e0b38c51bbf41b4174fe8d495a8c")
        check("GATE_BLOCK stands with its standing text",
            NovaAnswerStraight.GATE_BLOCK.contains("## Turn Discipline & Retrieval Gate") &&
                NovaAnswerStraight.GATE_BLOCK.contains("DEFAULT: Answer directly"))

        if (failures > 0) {
            println("SearchOrderFixture: $failures FAILURE(S)")
            System.exit(1)
        }
        println("SearchOrderFixture: ALL PASS")
    }
}
