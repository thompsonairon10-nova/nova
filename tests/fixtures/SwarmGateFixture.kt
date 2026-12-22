package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * SwarmGateFixture — host proof for LEVEL 5 Lane F
 * (owner order 2026-11-29, adversarial swarm), modernized
 * 2026-12-22 to the current tree.
 *
 * vc-evolution of record: the SEPARATE swarm verification
 * gate (NovaSwarmGate — parseVerdict/assignVerifiers/
 * verifyParts/parsePartsArg, the adversarial_verify tool,
 * his switch) was REMOVED whole in commit c59a507 ("Remove
 * separate swarm verification gate"): worker results stand
 * on their own named failures, and the staffing fold routes
 * ungated. Those assertions stand here as RETIREMENT PINS —
 * absence is the contract, never a restoration — and the
 * ACTIVE behavior keeps full behavioral coverage through the
 * REAL shipped road (RosterExecutor.execute with scripted
 * worker brains, exactly as NovaChat's runtime drives it;
 * the brain is the only fake, and it is the seam every
 * worker road in this app is fixture-driven through):
 *
 *  1. THE EXECUTOR END TO END (real RosterExecutor): a
 *     success stands with its text; a thrown runner and an
 *     empty result land the failure, named, in the
 *     worker's own slot; an unknown slug and an unreadable
 *     roster document are refused, named; every result
 *     carries its subtask order.
 *  2. THE FOLD: every worker's result, in subtask order,
 *     under its specialist's name — failures included,
 *     named, never dropped.
 *  3. THE BUS TOOL (active Lane F surface): bus_sync is
 *     declared and dispatched on both provider forms.
 *  4. RETIREMENT PINS: NovaSwarmGate absent from sources;
 *     the staffing fold ungated (gatedFold + empty
 *     gateNote); the adversarial_verify tool absent; the
 *     worker door names no gate.
 *
 * Usage: SwarmGateFixture <tempdir> <tree-root>
 */
object SwarmGateFixture {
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

    private fun entry(slug: String, name: String) =
        NovaRoster.Entry(rank = 1, name = name, slug = slug, division = "Gate fixture", description = "")

    private fun part(slug: String, name: String, task: String, ok: Boolean, text: String) =
        RosterExecutor.WorkerResult(slug, name, task, ok, text)

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }

        // ---------- 1. THE EXECUTOR END TO END (real RosterExecutor) ----------
        val entries = listOf(
            entry("maker-a", "Maker A"), entry("maker-b", "Maker B"),
            entry("maker-c", "Maker C"), entry("maker-d", "Maker D"),
            entry("maker-e", "Maker E"),
            entry("checker-1", "Checker One"), entry("checker-2", "Checker Two"),
            entry("checker-3", "Checker Three")
            // "ghost" deliberately absent: a slug not in the roster.
        )
        val brain = RosterExecutor.WorkerRunner { st, e, instructions ->
            when (e.slug) {
                "maker-b" -> throw RuntimeException("the pool is down")
                "maker-c" -> ""
                "maker-d" -> {
                    check("1.4a the roster document reaches the runner", st.slug == "maker-d" && instructions.isNotBlank())
                    "result D — the unchecked answer"
                }
                "checker-1" -> "I checked every claim against the task.\nVERDICT: PASS"
                else -> "result A — the checked answer"
            }
        }
        val subs = listOf(
            RosterExecutor.Subtask("maker-a", "task a"),
            RosterExecutor.Subtask("maker-b", "task b"),
            RosterExecutor.Subtask("maker-c", "task c"),
            RosterExecutor.Subtask("maker-d", "task d"),
            RosterExecutor.Subtask("maker-e", "task e")
        )
        val outcome = RosterExecutor.execute(
            subs, entries, { "the worker's document" }, brain, poolSize = 3
        )
        check(
            "1.1 a success stands with its text, named",
            outcome[0].ok && outcome[0].text == "result A — the checked answer" &&
                outcome[0].name == "Maker A" && outcome[0].slug == "maker-a"
        )
        check(
            "1.2 a thrown runner lands the failure, named, in the worker's own slot — never a crash",
            !outcome[1].ok && outcome[1].text.contains("Maker B") &&
                outcome[1].text.contains("the pool is down")
        )
        check(
            "1.3 an empty result lands the named nothing-returned failure",
            !outcome[2].ok && outcome[2].text.contains("returned nothing")
        )
        check(
            "1.4 the roster document reaches the runner (the real instructions seam)",
            outcome[3].ok && outcome[3].text == "result D — the unchecked answer"
        )

        check(
            "1.5 every result rides in its subtask order, with its task text",
            outcome.map { it.slug } == subs.map { it.slug } &&
                outcome.all { r -> r.task == subs.first { it.slug == r.slug }.task }
        )

        val unknown = RosterExecutor.execute(
            listOf(RosterExecutor.Subtask("ghost", "task g")),
            entries, { "doc" }, brain
        )
        check(
            "1.6 a slug not in the roster is refused, named",
            !unknown[0].ok && unknown[0].text.contains("not in the roster")
        )

        val unreadable = RosterExecutor.execute(
            listOf(RosterExecutor.Subtask("maker-a", "task a")),
            entries, { null }, brain
        )
        check(
            "1.7 an unreadable roster document is refused, named",
            !unreadable[0].ok && unreadable[0].text.contains("could not be read")
        )

        val thrownRoad = RosterExecutor.execute(
            listOf(RosterExecutor.Subtask("maker-a", "task a")),
            entries, { "doc" },
            RosterExecutor.WorkerRunner { _, _, _ -> throw RuntimeException("the pool is down") }
        )
        check(
            "1.8 a runner road that throws lands the part failed and named — never passed",
            !thrownRoad[0].ok && thrownRoad[0].text.contains("the pool is down")
        )

        // ---------- 2. THE FOLD ----------
        val fold = RosterExecutor.foldText(
            listOf(
                part("maker-a", "Maker A", "task a", true, "result A — the checked answer"),
                part("maker-b", "Maker B", "task b", false, "Worker failed — Maker B: the pool is down"),
                part("maker-e", "Maker E", "task e", false, "Worker failed — Maker E: the worker returned nothing.")
            )
        )
        check(
            "2.1 the fold carries every result in order, under its specialist's name",
            fold.contains("Worker result — Maker A (maker-a)") &&
                fold.contains("Worker result — Maker B (maker-b)") &&
                fold.indexOf("Maker A") < fold.indexOf("Maker B")
        )
        check(
            "2.2 the fold names failures plainly, never dropping them",
            fold.contains("Worker failed — Maker B: the pool is down") &&
                fold.contains("Worker failed — Maker E")
        )

        // ---------- 3. THE BUS TOOL (active Lane F surface) ----------
        val brainsSrc = src("NovaBrains.kt")
        val chatSrc = src("NovaChat.kt")
        // (host note: the OA tool object is built through the android.jar's
        // compile-time JSON stubs at fixture runtime — the declaration pin
        // below is the host-provable form; the tool object's runtime shape
        // is device-verified.)
        check(
            "3.1 bus_sync's OA builder stands in NovaBus (the name and schema are NovaBus's own)",
            src("NovaBus.kt").contains("fun oaBusTool()") && src("NovaBus.kt").contains("fun gBusTool()")
        )
        check(
            "3.2 bus_sync is dispatched and declared on both provider forms",
            brainsSrc.contains("\"bus_sync\" -> NovaBus.oaBusTool()") &&
                brainsSrc.contains("\"bus_sync\" -> NovaBus.gBusTool()") &&
                brainsSrc.contains(".put(NovaBus.oaBusTool())") &&
                brainsSrc.contains(".put(NovaBus.gBusTool())")
        )

        // ---------- 4. RETIREMENT PINS (c59a507) ----------
        check(
            "4.1 NovaSwarmGate is removed whole from the shipped sources",
            !File(srcDir, "NovaSwarmGate.kt").isFile
        )
        check(
            "4.2 the staffing fold routes ungated: gatedFold + an empty gateNote (c59a507)",
            chatSrc.contains("val gatedFold = RosterExecutor.foldText(results)") &&
                chatSrc.contains("val gateNote = \"\"")
        )
        check(
            "4.3 the adversarial_verify tool is absent from the declarations and the dispatch",
            !brainsSrc.contains("adversarial_verify") && !chatSrc.contains("\"adversarial_verify\" ->")
        )
        check(
            "4.4 no shipped source references the gate's machinery",
            !chatSrc.contains("NovaSwarmGate.") && !brainsSrc.contains("NovaSwarmGate.")
        )
        check(
            "4.5 the worker door names no gate — a worker never gates (the standing law)",
            chatSrc.contains("executeWorkerTool") &&
                !chatSrc.substringAfter("executeWorkerTool", "").substringBeforeLast("fun ").contains("verifyParts")
        )
        check(
            "4.6 no shipped class carries the gate's switch (the idiom note survives, the switch does not)",
            !src("NovaGateSwitches.kt").contains("NovaSwarmGate.gateEnabled")
        )

        println("SWARMGATE SUMMARY: $checks checks, $failures failures")
        if (failures == 0) {
            println("SWARMGATE FIXTURE: ALL PASS")
        } else {
            println("SWARMGATE FIXTURE: $failures FAIL")
            kotlin.system.exitProcess(1)
        }
    }
}
