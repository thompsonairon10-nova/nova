package com.nova.agent

/**
 * Vc81ShellToolFixture — host proof for vc81 Track B (Nova's
 * own shell tool, charter item 2), in
 * the lane's fixture style (check/finish tally; PURE seams
 * only — the gated runner in NovaChatDoors.runShellTool, the
 * bridge glue and the gate itself are exercised on-device,
 * never here).
 *
 * Pins:
 *  1. tools — the tool JSON shapes: toolOaShell() is an
 *     OpenAI function named "shell" whose parameters REQUIRE
 *     "command" (a STRING) and offer "label"; toolGShell() is
 *     the Google functionDeclaration of the same name, type
 *     OBJECT parameters, "command" required, STRING-typed.
 *     Both descriptions tell the model the truth (her own
 *     Linux inside the app on this phone, the bounded wait
 *     named). vc107: SHELL_DESC is inside-engine text now —
 *     the wording pins below were replaced pre-freeze
 *     (design §6) from the Termux form to the shipped
 *     NovaLinux form.
 *  2. result — NovaChatDoors.shellResultText, the pure
 *     result-text seam: OK exit 0 leads with the finished
 *     line and carries the tail; FAILED exit≠0 leads with
 *     the exit code and carries the outcome's headline (the
 *     log's own words) plus the tail; KILLED says killed and
 *     carries the outcome's detail; the timeout leg (a
 *     RUNNING outcome with timedOut set) says the command is
 *     still running in her Linux, was NOT killed, and names its
 *     log file in Downloads; tail capping cuts the HEAD,
 *     keeps the tail's end, says so with the
 *     "…(earlier output cut)" marker, and lands exactly on
 *     SHELL_TAIL_CAP for the capped tail.
 *
 * Usage: Vc81ShellToolFixture [section]
 * Sections: tools | result | all (default).
 */
object Vc81ShellToolFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, ok: Boolean, detail: Any? = "") {
        if (ok) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    private fun finish(section: String) {
        println("VC81-SHELLTOOL[$section]: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val section = if (args.isNotEmpty()) args[0] else "all"
        when (section) {
            "tools" -> { toolsSection(); finish(section) }
            "result" -> { resultSection(); finish(section) }
            else -> {
                toolsSection(); resultSection()
                finish("all")
            }
        }
    }

    // ---------- 1. tool JSON shapes ----------

    private fun toolsSection() {
        val oa = NovaChatDoors.toolOaShell()
        check("oa.type", oa.optString("type") == "function", oa.toString())
        val fn = oa.optJSONObject("function")
        check("oa.function-present", fn != null)
        if (fn != null) {
            check("oa.name", fn.optString("name") == "shell", fn.optString("name"))
            val desc = fn.optString("description")
            check(
                "oa.description-truth", desc.contains("Nova's own Linux") && desc.contains("this phone", ignoreCase = true) &&
                    desc.contains("120 seconds") && desc.contains("NOT killed"), desc.take(120)
            )
            val params = fn.optJSONObject("parameters")
            check("oa.params-present", params != null)
            if (params != null) {
                check("oa.params-type", params.optString("type") == "object", params.optString("type"))
                val props = params.optJSONObject("properties")
                check("oa.props-present", props != null)
                if (props != null) {
                    check(
                        "oa.command-string", props.optJSONObject("command")?.optString("type") == "string",
                        props.optJSONObject("command")?.toString() ?: ""
                    )
                    check(
                        "oa.label-string", props.optJSONObject("label")?.optString("type") == "string",
                        props.optJSONObject("label")?.toString() ?: ""
                    )
                }
                val req = params.optJSONArray("required")
                check(
                    "oa.command-required", req != null && req.length() == 1 && req.optString(0) == "command",
                    req?.toString() ?: ""
                )
            }
        }

        val g = NovaChatDoors.toolGShell()
        check("g.name", g.optString("name") == "shell", g.optString("name"))
        check(
            "g.description-truth", g.optString("description").contains("Nova's own Linux") &&
                g.optString("description").contains("120 seconds"), g.optString("description").take(120)
        )
        val gParams = g.optJSONObject("parameters")
        check("g.params-present", gParams != null)
        if (gParams != null) {
            check("g.params-type", gParams.optString("type") == "OBJECT", gParams.optString("type"))
            val gProps = gParams.optJSONObject("properties")
            check("g.props-present", gProps != null)
            if (gProps != null) {
                check(
                    "g.command-string", gProps.optJSONObject("command")?.optString("type") == "STRING",
                    gProps.optJSONObject("command")?.toString() ?: ""
                )
                check(
                    "g.label-string", gProps.optJSONObject("label")?.optString("type") == "STRING",
                    gProps.optJSONObject("label")?.toString() ?: ""
                )
            }
            val gReq = gParams.optJSONArray("required")
            check(
                "g.command-required", gReq != null && gReq.length() == 1 && gReq.optString(0) == "command",
                gReq?.toString() ?: ""
            )
        }
    }

    // ---------- 2. shellResultText ----------

    private fun resultSection() {
        val d = NovaChatDoors
        val c = NovaLinuxCore

        val ok = d.shellResultText(
            NovaLinuxCore.TermOutcome(NovaLinuxCore.TermState.OK, "", 0),
            "hello from her linux\nsecond line"
        )
        check("result.ok-headline", ok.startsWith("Shell command finished — exit 0."), ok)
        check("result.ok-tail", ok.contains("hello from her linux") && ok.contains("second line"), ok)

        val okNoTail = d.shellResultText(NovaLinuxCore.TermOutcome(NovaLinuxCore.TermState.OK, "", 0), "")
        check(
            "result.ok-no-tail", okNoTail == "Shell command finished — exit 0.", okNoTail
        )

        val fail = d.shellResultText(
            NovaLinuxCore.TermOutcome(NovaLinuxCore.TermState.FAILED, "Execution failed for task ':app:mergeDebugResources'.", 3),
            "some log\nExecution failed for task ':app:mergeDebugResources'.\n"
        )
        check("result.failed-headline", fail.startsWith("Shell command failed — exit 3."), fail)
        check(
            "result.failed-detail-verbatim",
            fail.contains("Execution failed for task ':app:mergeDebugResources'."), fail
        )
        check("result.failed-tail", fail.contains("some log"), fail)

        val failNoCode = d.shellResultText(
            NovaLinuxCore.TermOutcome(NovaLinuxCore.TermState.FAILED, "bash is missing from her Linux", null), ""
        )
        check(
            "result.failed-no-code", failNoCode.contains("no exit code came back") &&
                failNoCode.contains("bash is missing from her Linux"), failNoCode
        )

        val killed = d.shellResultText(
            NovaLinuxCore.TermOutcome(
                NovaLinuxCore.TermState.KILLED,
                "No result came back and the log has been silent — the phone most likely stopped Nova mid-command.",
                null
            ),
            "partial output"
        )
        check("result.killed-headline", killed.startsWith("Shell command was killed"), killed)
        check("result.killed-detail", killed.contains("mid-command"), killed)
        check("result.killed-tail", killed.contains("partial output"), killed)

        val timeout = d.shellResultText(
            NovaLinuxCore.TermOutcome(NovaLinuxCore.TermState.RUNNING, "", null),
            "still working…",
            timedOut = true,
            logFileName = "nova-term-shell-1.log"
        )
        check("result.timeout-still-running", timeout.contains("still running in her Linux"), timeout)
        check("result.timeout-not-killed", timeout.contains("NOT killed"), timeout)
        check(
            "result.timeout-names-log", timeout.contains("her jobs folder") &&
                timeout.contains("nova-term-shell-1.log"), timeout
        )
        check("result.timeout-tail", timeout.contains("still working…"), timeout)

        // A RUNNING outcome reads as still-running even without
        // the explicit flag — the runner only ever surfaces a
        // RUNNING outcome through the timeout leg.
        val running = d.shellResultText(
            NovaLinuxCore.TermOutcome(NovaLinuxCore.TermState.RUNNING, "", null), "", logFileName = "nova-term-shell-2.log"
        )
        check(
            "result.running-is-timeout-wording", running.contains("still running in her Linux") &&
                running.contains("nova-term-shell-2.log"), running
        )

        // Tail capping: the HEAD is cut, the tail's end survives,
        // the cut is announced, and the capped tail lands
        // exactly on the cap.
        val longTail = "HEAD-SENTINEL\n" + "x".repeat(5000) + "\nTAIL-END"
        val capped = d.capShellTail(longTail)
        check("cap.length", capped.length == NovaChatDoors.SHELL_TAIL_CAP, capped.length)
        check("cap.marker", capped.startsWith("…(earlier output cut)"), capped.take(40))
        check("cap.head-cut", !capped.contains("HEAD-SENTINEL"))
        check("cap.tail-kept", capped.endsWith("TAIL-END"))
        val cappedResult = d.shellResultText(NovaLinuxCore.TermOutcome(NovaLinuxCore.TermState.OK, "", 0), longTail)
        check(
            "cap.in-result", cappedResult.contains("…(earlier output cut)") &&
                !cappedResult.contains("HEAD-SENTINEL") && cappedResult.endsWith("TAIL-END"),
            cappedResult.take(80)
        )
        check("cap.short-untouched", d.capShellTail("short tail") == "short tail")
        check(
            "cap.at-cap-untouched",
            d.capShellTail("y".repeat(NovaChatDoors.SHELL_TAIL_CAP)).length == NovaChatDoors.SHELL_TAIL_CAP
        )
    }
}
