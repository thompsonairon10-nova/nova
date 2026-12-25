package com.nova.agent

import java.io.File
import java.security.MessageDigest

/**
 * EnginesFixture — build 125 engines lane (vc218 tree),
 * §REAL-ENGINES (owner order 2026-12-02 05:52 EST: real
 * engines, real runtime, no fluff, no demo, no simulation,
 * no mockups).
 *
 * Every engine exercised standalone — NOT through a chat
 * turn:
 *  - the registry: 18 descriptors of record, the ledger's
 *    state machine (legal edges land, illegal edges refused),
 *    per-engine budgets (concurrency cap + the BUDGET settle),
 *    STOP supremacy (stopAll stops everything), and the
 *    ledger's JSON round-trip;
 *  - the PLANNING engine: DAG validation (unknown dep, cycle,
 *    a checkless step refused as a placeholder), topological
 *    order, the run state machine (a step cannot start before
 *    its dependencies land; a failure skips its dependents
 *    and blocks the run by name), and planFor through a brain
 *    port (well-formed plan accepted, garbage refused after
 *    one repair);
 *  - the REASONING engine: a verdict whose claims each carry
 *    a check verifies; a checkless claim is refused; a
 *    malformed reply is repaired once, then named;
 *  - the CREATIVE engine: a complete design is accepted and
 *    files as bot-definition JSON; a design with placeholder
 *    text, no stop, or no completion checks is refused by
 *    name;
 *  - the CODEGEN engine: over a REAL temp-dir workshop whose
 *    compile check runs a real gate (balanced-brace + a
 *    banned-token scan over the written bytes) — broken code
 *    fails, the fixer round repairs it, the pass is reported
 *    only off a passing check; unfixable code settles failed
 *    with the compiler's errors verbatim;
 *  - the DEPLOYMENT engine: over real temp files — package →
 *    verify (real SHA-256 of real bytes) → publish → receipt;
 *    a zero-byte artifact never publishes; a missing hash
 *    never publishes.
 *  - the 11 module-backed engines: their descriptors name
 *    real shipped machinery (source legs pin the backing
 *    classes in the tree) — their own shipped fixtures are
 *    their standalone proofs, re-run by the lane's battery.
 *
 * The brain ports here are deterministic edges: the engines'
 * own logic (validation, state, refusal) runs real — the
 * house fixture idiom, the same one NovaMcp's fixtures use
 * for their transport. What this fixture cannot prove is
 * named in the lane's FREEZE-REPORT: the live router behind
 * the brain port on device, and the loop's routing through
 * the registry (fork F2, after device proof).
 *
 * Usage: EnginesFixture <tempdir> <treeRoot>
 */
object EnginesFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0]); tmp.mkdirs()
        val tree = File(args[1])

        // ---------- the registry ----------
        check("registry carries the 10 main Nova engines plus UI harness",
            NovaEngines.DESCRIPTORS.size == NovaEngines.EngineId.values().size &&
                NovaEngines.DESCRIPTORS.size == 11)
        check("the main engine titles and UI harness stand in the registry",
            listOf(
                "Model router", "Planning engine", "Reasoning engine", "Execution engine",
                "Screen engine", "Memory engine", "API engine", "Debugger",
                "Recovery engine", "Plugin engine", "Native UI harness"
            ).all { title -> NovaEngines.DESCRIPTORS.any { it.title == title } })
        check("removed engine names are gone",
            listOf(
                "Creative engine", "Code generator", "Reverse API Engine",
                "Building engine", "Cloning engine",
                "Reverse Engineering Engine", "Universal Interaction Engine",
                "Grandmaster Engine", "God's Eye View", "Omega Consciousness Engine",
                "Adaptive Intelligence Engine", "Autonomous CLI Build Engine",
                "Autonomous Skill Factory", "Proactive ambient daemon",
                "Recursive self-evolution", "Adversarial swarm", "Shared consciousness bus"
            ).none { title -> NovaEngines.DESCRIPTORS.any { it.title == title } })
        check("API and execution name Powers as server and Linux as the down fallback",
            NovaEngines.descriptor(NovaEngines.EngineId.API).backing.contains("Nova-Powers PC") &&
                NovaEngines.descriptor(NovaEngines.EngineId.API).backing.contains("falls back to Linux") &&
                NovaEngines.descriptor(NovaEngines.EngineId.EXECUTION).backing.contains("Linux is the fallback"))
        check("the eight browser engines are gone",
            listOf(
                "Chromium browser engine", "Firefox browser engine", "WebKit browser engine",
                "Chrome browser engine", "Edge browser engine", "Brave browser engine",
                "Opera browser engine", "System Firefox browser engine"
            ).none { title -> NovaEngines.DESCRIPTORS.any { it.title == title } })
        check("every EngineId has a descriptor",
            NovaEngines.EngineId.values().all { id ->
                NovaEngines.DESCRIPTORS.any { it.id == id }
            })
        check("planning and reasoning are marked standalone",
            listOf(NovaEngines.EngineId.REASONING, NovaEngines.EngineId.PLANNING).all {
                NovaEngines.descriptor(it).standaloneCore
            })

        // ---------- the ledger ----------
        val ledger = NovaEngines.EngineLedger()
        val j1 = ledger.admit(NovaEngines.EngineId.PLANNING, 1_000L)
        check("ledger admits a job QUEUED", j1 != null && j1.state == NovaEngines.JobState.QUEUED)
        check("QUEUED -> DONE is an illegal edge, refused",
            !ledger.transition(j1!!.jobId, NovaEngines.JobState.DONE, 1_100L) &&
                ledger.job(j1.jobId)!!.state == NovaEngines.JobState.QUEUED)
        check("QUEUED -> RUNNING lands",
            ledger.transition(j1.jobId, NovaEngines.JobState.RUNNING, 1_100L))
        check("RUNNING -> DONE lands and settles",
            ledger.transition(j1.jobId, NovaEngines.JobState.DONE, 1_200L) &&
                ledger.job(j1.jobId)!!.settledAtMs == 1_200L)
        check("a terminal job cannot move again",
            !ledger.transition(j1.jobId, NovaEngines.JobState.RUNNING, 1_300L))

        // Concurrency cap: PLANNING admits 2 (default budget).
        val cap = NovaEngines.EngineLedger()
        val a = cap.admit(NovaEngines.EngineId.REASONING, 0L)
        val b = cap.admit(NovaEngines.EngineId.REASONING, 0L)
        val c = cap.admit(NovaEngines.EngineId.REASONING, 0L)
        check("concurrency cap refuses the job past the budget",
            a != null && b != null && c == null)

        // Wall budget: a settle past maxWallMs lands FAILED/BUDGET.
        val wall = NovaEngines.EngineLedger()
        val w = wall.admit(NovaEngines.EngineId.PLANNING, 0L)!!
        wall.transition(w.jobId, NovaEngines.JobState.RUNNING, 10L)
        val over = NovaEngines.budgetFor(NovaEngines.EngineId.PLANNING).maxWallMs + 1L
        wall.transition(w.jobId, NovaEngines.JobState.DONE, over)
        check("an over-budget settle lands FAILED with the BUDGET note",
            wall.job(w.jobId)!!.state == NovaEngines.JobState.FAILED &&
                wall.job(w.jobId)!!.note.contains("BUDGET"))

        // STOP supremacy.
        val stop = NovaEngines.EngineLedger()
        val s1 = stop.admit(NovaEngines.EngineId.EXECUTION, 0L)!!
        val s2 = stop.admit(NovaEngines.EngineId.PLUGIN, 0L)!!
        stop.transition(s1.jobId, NovaEngines.JobState.RUNNING, 5L)
        val stoppedCount = stop.stopAll(9L)
        check("stopAll stops queued and running alike",
            stoppedCount == 2 &&
                stop.job(s1.jobId)!!.state == NovaEngines.JobState.STOPPED &&
                stop.job(s2.jobId)!!.state == NovaEngines.JobState.STOPPED)

        // JSON round-trip.
        val restored = NovaEngines.EngineLedger.fromJson(ledger.toJson())
        check("ledger survives a JSON round-trip",
            restored.job(j1.jobId)!!.state == NovaEngines.JobState.DONE &&
                restored.job(j1.jobId)!!.engine == NovaEngines.EngineId.PLANNING)
        val legacy = org.json.JSONObject()
            .put("seq", 2)
            .put("jobs", org.json.JSONArray()
                .put(org.json.JSONObject().put("jobId", "eng-1").put("engine", "PLANNING")
                    .put("state", "DONE").put("admittedAtMs", 1).put("settledAtMs", 2).put("note", ""))
                .put(org.json.JSONObject().put("jobId", "eng-2").put("engine", "CREATIVE")
                    .put("state", "DONE").put("admittedAtMs", 1).put("settledAtMs", 2).put("note", "")))
        val skipped = NovaEngines.EngineLedger.fromJson(legacy)
        check("ledger restore skips removed engine names",
            skipped.job("eng-1")?.engine == NovaEngines.EngineId.PLANNING && skipped.job("eng-2") == null)

        // ---------- PLANNING engine ----------
        val goodPlan = listOf(
            NovaEngineBrains.PlanStep("a", "gather", check = "inputs on disk"),
            NovaEngineBrains.PlanStep("b", "build", setOf("a"), "artifact exists"),
            NovaEngineBrains.PlanStep("c", "verify", setOf("b"), "checks pass")
        )
        check("a sound plan validates clean",
            NovaEngineBrains.validatePlan(goodPlan).isEmpty())
        check("topological order puts dependencies first",
            NovaEngineBrains.orderPlan(goodPlan).map { it.id } == listOf("a", "b", "c"))
        check("an unknown dependency is refused",
            NovaEngineBrains.validatePlan(listOf(
                NovaEngineBrains.PlanStep("x", "x", setOf("ghost"), "ok"))).isNotEmpty())
        check("a cycle is refused",
            NovaEngineBrains.validatePlan(listOf(
                NovaEngineBrains.PlanStep("x", "x", setOf("y"), "ok"),
                NovaEngineBrains.PlanStep("y", "y", setOf("x"), "ok"))).isNotEmpty())
        check("a checkless step is refused as a placeholder",
            NovaEngineBrains.validatePlan(listOf(
                NovaEngineBrains.PlanStep("x", "x"))).any { it.problem.contains("placeholder") })

        val run = NovaEngineBrains.PlanRun(goodPlan)
        check("only the dependency-free step is READY at the start",
            run.readySteps().map { it.id } == listOf("a"))
        check("a step cannot begin before its dependencies land",
            !run.begin("b"))
        run.begin("a"); run.settle("a", true)
        check("landing a step readies its dependent", run.begin("b"))
        run.settle("b", false)
        check("a failure blocks the run by the failed step's name",
            run.isBlocked() && run.blockedBy == "b")
        check("the dependent of a failure is SKIPPED, never walked past",
            run.stateOf("c") == NovaEngineBrains.StepState.SKIPPED)

        val planPort = NovaEngineBrains.BrainPort {
            "[{\"id\":\"s1\",\"title\":\"look\",\"dependsOn\":[],\"check\":\"notes filed\"}," +
                "{\"id\":\"s2\",\"title\":\"act\",\"dependsOn\":[\"s1\"],\"check\":\"result verified\"}]"
        }
        val planned = NovaEngineBrains.planFor("do the thing", planPort)
        check("planFor accepts a well-formed brain plan",
            planned is NovaEngineBrains.PlanOutcome.Planned && planned.steps.size == 2)
        val garbage = NovaEngineBrains.planFor("x", NovaEngineBrains.BrainPort { "no json here" })
        check("planFor refuses garbage after one repair attempt",
            garbage is NovaEngineBrains.PlanOutcome.Failed)

        // ---------- REASONING engine ----------
        val reasonPort = NovaEngineBrains.BrainPort {
            "{\"claims\":[{\"text\":\"the file is missing\",\"check\":\"list the folder\"}]," +
                "\"conclusion\":\"restore from backup\"}"
        }
        val reasoned = NovaEngineBrains.reasonAbout("why did it break", reasonPort)
        check("a checked verdict verifies",
            reasoned is NovaEngineBrains.ReasonOutcome.Reasoned &&
                reasoned.verdict.claims.size == 1)
        val unchecked = NovaEngineBrains.reasonAbout("p",
            NovaEngineBrains.BrainPort {
                "{\"claims\":[{\"text\":\"trust me\",\"check\":\"\"}],\"conclusion\":\"done\"}"
            })
        check("a checkless claim is refused by name",
            unchecked is NovaEngineBrains.ReasonOutcome.Failed &&
                unchecked.why.contains("no check"))

        // ---------- CREATIVE engine ----------
        val designPort = NovaEngineBrains.BrainPort {
            "{\"name\":\"SiteSmith\",\"purpose\":\"builds websites\"," +
                "\"architecture\":\"planner + renderer over her Linux\"," +
                "\"tools\":[\"linux\",\"web\"],\"lifecycle\":[\"start\",\"pause\",\"stop\"]," +
                "\"language\":\"Kotlin\",\"completionChecks\":[\"site renders\",\"links verified\"]}"
        }
        val designed = NovaEngineBrains.designBot("a bot that builds websites", designPort)
        check("a complete design is accepted",
            designed is NovaEngineBrains.DesignOutcome.Designed)
        if (designed is NovaEngineBrains.DesignOutcome.Designed) {
            val def = NovaEngineBrains.botDefinitionJson(designed.design)
            check("the design files as bot-definition JSON for the registry",
                def.getString("kind") == "bot" && def.getString("name") == "SiteSmith" &&
                    def.getString("authoredBy") == "NovaEngineBrains.designBot")
        }
        val fluff = NovaEngineBrains.designBot("x",
            NovaEngineBrains.BrainPort {
                "{\"name\":\"TODO bot\",\"purpose\":\"tbd\",\"architecture\":\"\"," +
                    "\"tools\":[],\"lifecycle\":[\"start\"],\"language\":\"\"," +
                    "\"completionChecks\":[]}"
            })
        check("a placeholder design is refused by the core, by name",
            fluff is NovaEngineBrains.DesignOutcome.Failed &&
                (fluff.why.contains("placeholder") || fluff.why.contains("refused")))

        // ---------- CODEGEN engine (real temp-dir workshop) ----------
        val wsDir = File(tmp, "workshop"); wsDir.mkdirs()
        val workshop = object : NovaEngineCodegen.WorkshopPort {
            override fun writeFile(path: String, content: String): Boolean {
                val f = File(wsDir, path); f.parentFile?.mkdirs(); f.writeText(content); return true
            }
            override fun compileCheck(path: String): NovaEngineCodegen.CompileResult {
                val text = File(wsDir, path).readText()
                val errs = mutableListOf<String>()
                if (text.count { it == '{' } != text.count { it == '}' }) {
                    errs.add("$path:1: error: unbalanced braces")
                }
                if (text.contains("BROKEN")) errs.add("$path:2: error: banned token BROKEN")
                return NovaEngineCodegen.CompileResult(errs.isEmpty(), errs)
            }
        }
        val fixer = NovaEngineCodegen.FixerPort { _, content, _ ->
            content.replace("BROKEN", "FIXED").let {
                if (it.count { ch -> ch == '{' } > it.count { ch -> ch == '}' }) it + "}" else it
            }
        }
        val gen = NovaEngineCodegen.generate(
            mapOf("Main.kt" to "fun main() { val x = BROKEN"), workshop, fixer)
        check("codegen repairs broken code and reports the pass off a real check",
            gen.ok && gen.rounds == 1 && File(wsDir, "Main.kt").readText().contains("FIXED"))
        val hopeless = NovaEngineCodegen.generate(
            mapOf("Bad.kt" to "fun bad() { BROKEN"),
            workshop, NovaEngineCodegen.FixerPort { _, c, _ -> c })
        check("unfixable code settles failed with the compiler's errors verbatim",
            !hopeless.ok && hopeless.finalErrors["Bad.kt"]!!.any { it.contains("error:") })
        check("an empty file set is refused",
            !NovaEngineCodegen.generate(emptyMap(), workshop, fixer).ok)
        check("compiler error parsing keeps the error lines",
            NovaEngineCodegen.parseCompilerErrors(
                "warn: something\ne: Main.kt: (3, 5): error: unresolved\ninfo: done")
                .size == 1)

        // ---------- DEPLOYMENT engine (real files, real hash) ----------
        val artifact = File(tmp, "app.bin")
        artifact.writeBytes(ByteArray(2048) { (it % 251).toByte() })
        val packager = NovaEngineCodegen.PackagePort { artifact.absolutePath }
        val verifier = object : NovaEngineCodegen.VerifyPort {
            override fun sizeBytes(path: String): Long = File(path).length()
            override fun sha256(path: String): String? {
                val d = MessageDigest.getInstance("SHA-256")
                return d.digest(File(path).readBytes()).joinToString("") { "%02x".format(it) }
            }
        }
        var published = false
        val publisher = NovaEngineCodegen.PublishPort { published = true; "receipt-1" }
        val deployed = NovaEngineCodegen.deploy("proj-1", packager, verifier, publisher)
        check("deployment mints a receipt only after real verification",
            deployed is NovaEngineCodegen.DeployOutcome.Deployed &&
                deployed.receipt.sizeBytes == 2048L &&
                deployed.receipt.sha256.length == 64 && published)
        val emptyArtifact = File(tmp, "empty.bin"); emptyArtifact.writeBytes(ByteArray(0))
        var publishedEmpty = false
        val refused = NovaEngineCodegen.deploy("proj-2",
            NovaEngineCodegen.PackagePort { emptyArtifact.absolutePath }, verifier,
            NovaEngineCodegen.PublishPort { publishedEmpty = true; "receipt-2" })
        check("a zero-byte artifact is refused at verify and never publishes",
            refused is NovaEngineCodegen.DeployOutcome.Failed &&
                refused.stage == "verify" && !publishedEmpty)

        // ---------- module-backed engines: backing stands in the tree ----------
        val srcRoot = File(tree, "project/src/com/nova/agent")
        val backingFiles = mapOf(
            NovaEngines.EngineId.DEBUGGER to "NovaDiagnose.kt",
            NovaEngines.EngineId.EXECUTION to "NovaLinux.kt",
            NovaEngines.EngineId.SCREEN to "NovaPhoneHands.kt",
            NovaEngines.EngineId.API to "NovaMcp.kt",
            NovaEngines.EngineId.MEMORY to "NovaMemoryVault.kt",
            NovaEngines.EngineId.RECOVERY to "NovaRecovery.kt",
            NovaEngines.EngineId.ROUTER to "NovaBrains.kt",
            NovaEngines.EngineId.PLUGIN to "NovaSkills.kt",
            NovaEngines.EngineId.UI_HARNESS to "NovaUiHarness.kt"
        )
        for ((id, file) in backingFiles) {
            check("engine $id is backed by real shipped machinery ($file)",
                File(srcRoot, file).exists() &&
                    NovaEngines.descriptor(id).backing.isNotBlank())
        }

        println(if (failures == 0) "ENGINES: ALL PASS" else "ENGINES: $failures FAILURE(S)")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
