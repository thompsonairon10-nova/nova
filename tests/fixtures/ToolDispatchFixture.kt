package com.nova.agent

import java.io.File
import kotlin.system.exitProcess
import org.json.JSONArray
import org.json.JSONObject

/**
 * vc225 (build 34) — LEG 3 TOOL DISPATCH fixture.
 *
 * Proves the registry (NovaToolRegistry):
 *  - schema validation refuses missing / unknown /
 *    mistyped / out-of-enum arguments, outside the model;
 *  - argument arrays join with quoting (no shell
 *    interpolation);
 *  - an unknown tool is refused, never run;
 *  - approval binds the exact action: a "never" cap
 *    means the handler NEVER runs; a "free" cap lets it
 *    run — the gate's verdict, not the model's word;
 *  - results carry real exit status + evidence;
 *  - a timeout ends the wait with status 124, never a
 *    fake result;
 *  - the builtins register and dispatch (files.list,
 *    jobs.create with idempotency, calls.list).
 *
 * Usage: ToolDispatchFixture <tempdir> <laneRoot>
 */
object ToolDispatchFixture {
    private var checks = 0
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) println("PASS $name") else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0])
        val lane = File(args[1])
        NovaStore.init(File(tmp, "store"))
        NovaToolRegistry.clearForTests()

        // ---------- schema validation ----------
        val schema = NovaToolRegistry.schema(
            "t.echo", "Echo.",
            JSONObject()
                .put("word", NovaToolRegistry.strProp("A word."))
                .put("n", JSONObject().put("type", "integer").put("description", "A count."))
                .put("mode", NovaToolSchema.oaEnum("a", "b")),
            listOf("word")
        )
        check("tool.valid-args", NovaToolRegistry.validateArgs(schema, JSONObject().put("word", "hi").put("n", 2)) == null)
        check("tool.missing-required", (NovaToolRegistry.validateArgs(schema, JSONObject()) ?: "").contains("word"))
        check("tool.unknown-arg", (NovaToolRegistry.validateArgs(schema, JSONObject().put("word", "hi").put("nope", 1)) ?: "").contains("unknown"))
        check("tool.wrong-type", (NovaToolRegistry.validateArgs(schema, JSONObject().put("word", 5)) ?: "").contains("string"))
        check("tool.enum-bad", (NovaToolRegistry.validateArgs(schema, JSONObject().put("word", "hi").put("mode", "z")) ?: "").contains("one of"))

        // ---------- argument-array joining ----------
        check("tool.join-quotes", NovaToolRegistry.joinArgs(listOf("a'b", "x y")) == "'a'\\''b' 'x y'")
        check("tool.join-empty", NovaToolRegistry.joinArgs(emptyList()) == "")
        check("tool.join-plain", NovaToolRegistry.joinArgs(listOf("ls", "-la")) == "'ls' '-la'")

        // ---------- unknown tool ----------
        val unknown = NovaToolRegistry.dispatch("no.such.tool", JSONObject(), NovaToolRegistry.ToolContext("c1", "test"))
        check("tool.unknown-refused", !unknown.ok && unknown.exitStatus == 3)

        // ---------- approval binding (test tool) ----------
        var ran = false
        NovaToolRegistry.register(
            NovaToolRegistry.Registration(
                name = "test.destructive",
                description = "A destructive test tool.",
                inputSchema = NovaToolRegistry.schema("test.destructive", "Test.", JSONObject(), null),
                outputSchema = null,
                permission = null,
                timeoutMs = 5_000,
                sideEffects = setOf(NovaToolRegistry.SideEffect.DESTRUCTIVE),
                location = NovaToolRegistry.Location.ON_DEVICE,
                cancellable = false,
                handler = { _, _ ->
                    ran = true
                    NovaToolRegistry.ToolResult(true, 0, "ran")
                }
            )
        )
        // Cap "never": the handler must NEVER run.
        val appr = NovaStore.settings().optJSONObject("approvals") ?: JSONObject().also {
            NovaStore.settings().put("approvals", it)
        }
        appr.put("tool:test.destructive", "never")
        NovaStore.saveNow()
        ran = false
        val denied = NovaToolRegistry.dispatch("test.destructive", JSONObject(), NovaToolRegistry.ToolContext("c1", "test"))
        check("tool.denied-never-runs", !denied.ok && denied.exitStatus == 2 && !ran)
        check("tool.denied-named", (denied.error ?: "").contains("never ran") || (denied.error ?: "").contains("did not approve"))
        // Cap "free": the handler runs.
        appr.put("tool:test.destructive", "free")
        NovaStore.saveNow()
        ran = false
        val allowed = NovaToolRegistry.dispatch("test.destructive", JSONObject(), NovaToolRegistry.ToolContext("c1", "test"))
        check("tool.free-runs", allowed.ok && allowed.exitStatus == 0 && ran)
        // Back to ask (the standing default): the gate would
        // park — the fixture never dispatches in ask mode.
        appr.put("tool:test.destructive", "ask")
        NovaStore.saveNow()

        // ---------- timeout ----------
        NovaToolRegistry.register(
            NovaToolRegistry.Registration(
                name = "test.slow",
                description = "A slow test tool.",
                inputSchema = NovaToolRegistry.schema("test.slow", "Test.", JSONObject(), null),
                outputSchema = null,
                permission = null,
                timeoutMs = 200,
                sideEffects = setOf(NovaToolRegistry.SideEffect.READ),
                location = NovaToolRegistry.Location.ON_DEVICE,
                cancellable = true,
                handler = { _, _ ->
                    Thread.sleep(5_000)
                    NovaToolRegistry.ToolResult(true, 0, "slow done")
                }
            )
        )
        val timedOut = NovaToolRegistry.dispatch("test.slow", JSONObject(), NovaToolRegistry.ToolContext("c1", "test"))
        check("tool.timeout-124", !timedOut.ok && timedOut.exitStatus == 124)
        check("tool.timeout-named", (timedOut.error ?: "").contains("timed out"))

        // ---------- handler failure is a result, not a crash ----------
        NovaToolRegistry.register(
            NovaToolRegistry.Registration(
                name = "test.boom",
                description = "A failing test tool.",
                inputSchema = NovaToolRegistry.schema("test.boom", "Test.", JSONObject(), null),
                outputSchema = null,
                permission = null,
                timeoutMs = 5_000,
                sideEffects = setOf(NovaToolRegistry.SideEffect.READ),
                location = NovaToolRegistry.Location.ON_DEVICE,
                cancellable = false,
                handler = { _, _ -> throw RuntimeException("kaboom") }
            )
        )
        val boom = NovaToolRegistry.dispatch("test.boom", JSONObject(), NovaToolRegistry.ToolContext("c1", "test"))
        check("tool.failure-result", !boom.ok && boom.exitStatus == 1 && (boom.error ?: "").contains("kaboom"))

        // ---------- builtins ----------
        NovaToolRegistry.registerBuiltins()
        val listed = NovaToolRegistry.dispatch("files.list", JSONObject(), NovaToolRegistry.ToolContext("c1", "test"))
        check("tool.builtin-files-list", listed.ok && listed.exitStatus == 0 && listed.evidence.contains("held files: 0"))
        val job1 = NovaToolRegistry.dispatch(
            "jobs.create", JSONObject().put("key", "k1").put("kind", "test"),
            NovaToolRegistry.ToolContext("c1", "test")
        )
        check("tool.builtin-jobs-create", job1.ok && job1.evidence.contains("QUEUED"))
        val job2 = NovaToolRegistry.dispatch(
            "jobs.create", JSONObject().put("key", "k1").put("kind", "test"),
            NovaToolRegistry.ToolContext("c1", "test")
        )
        check("tool.builtin-jobs-idempotent", job2.ok && job1.evidence == job2.evidence)
        val calls = NovaToolRegistry.dispatch("calls.list", JSONObject(), NovaToolRegistry.ToolContext("c1", "test"))
        check("tool.builtin-calls-list", calls.ok && calls.evidence.contains("call records: 0"))
        val badJob = NovaToolRegistry.dispatch(
            "jobs.create", JSONObject().put("kind", "test"),
            NovaToolRegistry.ToolContext("c1", "test")
        )
        check("tool.builtin-jobs-requires-key", !badJob.ok && badJob.exitStatus == 3)

        // ---------- source shape ----------
        val srcDir = File(lane, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        val regSrc = src("NovaToolRegistry.kt")
        check("tool.src-approval-gate", regSrc.contains("NovaGate.awaitApproval"))
        check("tool.src-no-model-success", regSrc.contains("never model text") || regSrc.contains("never reported from"))
        check("tool.src-boot-wired", src("NovaMainActivity.kt").contains("NovaToolRegistry.registerBuiltins()"))

        println("ToolDispatchFixture: $checks checks, $failures failures")
        if (failures > 0) exitProcess(1)
    }
}
