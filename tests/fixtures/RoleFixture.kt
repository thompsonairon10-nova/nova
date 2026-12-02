package com.nova.agent

/**
 * RoleFixture — host proof for vc60 G17 (INV-070 live): the
 * pure turn-dispatch decision NovaChat's turn loop consumes
 * (NovaBrains.decideTurnDispatch / needsAnsweringPass /
 * turnPhaseLine) plus the role tier rule it sits on.
 *
 * Proven here (no Context, no vault, no provider call — the
 * decision is pure by construction):
 *  - normal turn: role assignment == pick and both available
 *    → deciding == answering == pick, no fallback note;
 *  - distinct role model: deciding takes the ROLE assignment,
 *    answering keeps the owner's pick — the pick is never
 *    overridden by dispatch;
 *  - role model unavailable → deciding substitutes the first
 *    available chain entry and the note NAMES both models;
 *  - pick unavailable → answering substitutes via the chain
 *    and the note names it; deciding is untouched;
 *  - only one chain entry available → both phases land on it,
 *    note names both fallbacks;
 *  - nothing available → seats keep their first choices (no
 *    invented model) and the note says the real error will
 *    surface;
 *  - local pick → both phases collapse to local, no note;
 *  - needsAnsweringPass: false when the actual terminal model
 *    IS the answering seat, true when a chain step answered
 *    instead — the exact trigger for NovaChat's answering pass;
 *  - turnPhaseLine: one seat named once when both phases share
 *    a model; both seats named when they differ; a fallback
 *    note is carried into the step line verbatim;
 *  - tierForRole: planner/reviewer are deciding, executor is
 *    executor (the assignment tiers the decision sits on).
 *
 * vc110 RE-PIN, pre-freeze (chartered): decideTurnDispatch
 * gains the turn's class (NovaBrains.TurnClass). Every call
 * below passes turnClass = WORK — these cases are the
 * non-router / local decisions, whose shipped semantics the
 * class does not change; the router pick's TALK-vs-WORK
 * dispatch (talk = ERNIE deciding AND answering, no
 * answering pass) is pinned in Vc110TalkRoutingFixture.
 *
 * NOT proven here (named in work/track-g17.md): a live provider
 * call actually being answered by the named model, the chain
 * walk against a real failing provider, and the answering
 * pass's on-device step rendering — those need a device +
 * keys. The coordinator wires this fixture into the battery.
 */
object RoleFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val chain = listOf(
            "openrouter" to "acme/big",
            "google" to "gemini-pick",
            "abliteration" to "abl-pick"
        )
        val allUp = setOf("google", "openrouter", "abliteration")

        // ---------- tiers ----------
        check(
            "tier: planner and reviewer are deciding, executor is executor",
            NovaBrains.tierForRole("planner") == "deciding" &&
                NovaBrains.tierForRole("reviewer") == "deciding" &&
                NovaBrains.tierForRole("executor") == "executor"
        )

        // ---------- normal turn: role == pick, all available ----------
        val d1 = NovaBrains.decideTurnDispatch(
            pickedProvider = "openrouter", pickedModel = "acme/big",
            roleProvider = "openrouter", roleModel = "acme/big",
            chain = chain, available = allUp,
            turnClass = NovaBrains.TurnClass.WORK
        )
        check("normal: deciding is the role assignment", d1.decidingProvider == "openrouter" && d1.decidingModel == "acme/big")
        check("normal: answering is the pick", d1.answeringProvider == "openrouter" && d1.answeringModel == "acme/big")
        check("normal: no fallback note", d1.fallbackNote == null)

        // ---------- distinct role model: pick never overridden ----------
        val d2 = NovaBrains.decideTurnDispatch(
            pickedProvider = "openrouter", pickedModel = "acme/big",
            roleProvider = "openrouter", roleModel = "acme/cheap",
            chain = listOf("openrouter" to "acme/cheap", "openrouter" to "acme/big"),
            available = allUp,
            turnClass = NovaBrains.TurnClass.WORK
        )
        check("distinct role: deciding takes the role model", d2.decidingModel == "acme/cheap" && d2.decidingProvider == "openrouter")
        check("distinct role: answering keeps the owner's pick", d2.answeringModel == "acme/big" && d2.answeringProvider == "openrouter")
        check("distinct role: no fallback note when both are available", d2.fallbackNote == null)

        // ---------- role provider down (no key): chain substitution, named ----------
        val d3 = NovaBrains.decideTurnDispatch(
            pickedProvider = "google", pickedModel = "gemini-pick",
            roleProvider = "openrouter", roleModel = "acme/big",
            chain = chain, available = setOf("google"),
            turnClass = NovaBrains.TurnClass.WORK
        )
        check("role down: deciding substitutes the first available chain entry", d3.decidingProvider == "google" && d3.decidingModel == "gemini-pick")
        check(
            "role down: the note names the role model and the substitute",
            d3.fallbackNote != null && d3.fallbackNote.contains("acme/big") && d3.fallbackNote.contains("gemini-pick")
        )
        check("role down: answering (the pick) is untouched", d3.answeringProvider == "google" && d3.answeringModel == "gemini-pick")

        // ---------- pick down, role up: answering substitutes, named ----------
        val d4 = NovaBrains.decideTurnDispatch(
            pickedProvider = "google", pickedModel = "gemini-pick",
            roleProvider = "openrouter", roleModel = "acme/big",
            chain = chain, available = setOf("openrouter"),
            turnClass = NovaBrains.TurnClass.WORK
        )
        check("pick down: deciding keeps the role model", d4.decidingProvider == "openrouter" && d4.decidingModel == "acme/big")
        check("pick down: answering substitutes via the chain", d4.answeringProvider == "openrouter" && d4.answeringModel == "acme/big")
        check(
            "pick down: the note names the pick and the substitute",
            d4.fallbackNote != null && d4.fallbackNote.contains("gemini-pick") && d4.fallbackNote.contains("answering fell back")
        )

        // ---------- only one provider available: both phases land on it ----------
        val d5 = NovaBrains.decideTurnDispatch(
            pickedProvider = "google", pickedModel = "gemini-pick",
            roleProvider = "openrouter", roleModel = "acme/big",
            chain = chain, available = setOf("abliteration"),
            turnClass = NovaBrains.TurnClass.WORK
        )
        check(
            "one up: both phases land on the only available chain entry",
            d5.decidingProvider == "abliteration" && d5.decidingModel == "abl-pick" &&
                d5.answeringProvider == "abliteration" && d5.answeringModel == "abl-pick"
        )
        check(
            "one up: the note names both fallbacks",
            d5.fallbackNote != null && d5.fallbackNote.contains("deciding fell back") && d5.fallbackNote.contains("answering fell back")
        )

        // ---------- nothing available: no invented model ----------
        val d6 = NovaBrains.decideTurnDispatch(
            pickedProvider = "google", pickedModel = "gemini-pick",
            roleProvider = "openrouter", roleModel = "acme/big",
            chain = chain, available = emptySet(),
            turnClass = NovaBrains.TurnClass.WORK
        )
        check(
            "none up: seats keep their first choices",
            d6.decidingProvider == "openrouter" && d6.decidingModel == "acme/big" &&
                d6.answeringProvider == "google" && d6.answeringModel == "gemini-pick"
        )
        check(
            "none up: the note says the real error will surface",
            d6.fallbackNote != null && d6.fallbackNote.contains("no provider with a saved key")
        )

        // ---------- local collapse ----------
        val d7 = NovaBrains.decideTurnDispatch(
            pickedProvider = "local", pickedModel = "local",
            roleProvider = "local", roleModel = "",
            chain = emptyList(), available = emptySet(),
            turnClass = NovaBrains.TurnClass.WORK
        )
        check(
            "local: both phases collapse to the local brain, no note",
            d7.decidingProvider == "local" && d7.answeringProvider == "local" && d7.fallbackNote == null
        )

        // ---------- the answering-pass trigger ----------
        check(
            "answering pass: not needed when the pick itself answered",
            !NovaBrains.needsAnsweringPass("openrouter", "acme/big", d1)
        )
        check(
            "answering pass: needed when a chain step answered the deciding call instead",
            NovaBrains.needsAnsweringPass("google", "gemini-pick", d1)
        )
        check(
            "answering pass: not needed when the substitute IS the answering seat",
            !NovaBrains.needsAnsweringPass("abliteration", "abl-pick", d5)
        )

        // ---------- the step line ----------
        val l1 = NovaBrains.turnPhaseLine("openrouter", "acme/big", "openrouter", "acme/big", null)
        check(
            "step line: one shared model named once, role planner (deciding) stated",
            l1.contains("deciding + answering: openrouter / acme/big") && l1.contains("role planner (deciding)")
        )
        val l2 = NovaBrains.turnPhaseLine("google", "gemini-pick", "openrouter", "acme/big", null)
        check(
            "step line: distinct phases name both models, answering marked as the pick",
            l2.contains("deciding: google / gemini-pick") && l2.contains("answering: openrouter / acme/big") && l2.contains("your pick")
        )
        val l3 = NovaBrains.turnPhaseLine("google", "gemini-pick", "google", "gemini-pick", "the role model didn't answer — fallback chain step 2 answered")
        check(
            "step line: a fallback note rides the line verbatim",
            l3.contains("fallback chain step 2 answered")
        )

        if (failures > 0) {
            println("ROLE FIXTURES: $failures FAILURE(S)")
            kotlin.system.exitProcess(1)
        }
        println("ROLE FIXTURES: ALL PASS")
    }
}
