package com.nova.agent

import java.io.File

/**
 * PinpointFixture — host proof for the PINPOINT RULE as shipped
 * at build 58 (owner, 2026-11-23 07:27 EST; placement 07:42;
 * refined order 07:44). The mechanism, and only the mechanism,
 * freezes here — lifted from the APP-BUILD lane's reference
 * implementation (its AppBuildFixture §H legs, carried verbatim
 * as P1–P12 below; the lane's remaining sections — the build
 * road, the wall kinds, the delivery guard — freeze with that
 * lane and are not this fixture's subject):
 *
 *  - CLASSIFY BEFORE STAFFING: a direct build ask is Nova's own
 *    work; roster staffing skips it in code before any scoring
 *    (NovaChat.rosterStaffingBlock consults
 *    NovaAppBuild.isDirectBuildAsk first).
 *  - THE GATE AT THE TOOL-EXECUTION SEAM: a roster worker's
 *    email_* calls meet the pinpoint refusal unless the job
 *    itself is a mail job (NovaChat.executeWorkerTool consults
 *    NovaAppBuild.workerMailAllowed on every mail branch).
 *  - THE TEXT ON EVERY WORKER: PINPOINT_WORKER_TEXT rides
 *    every roster worker's system text, carrying the owner's
 *    refined order — (1) the memory vault first; (2) not
 *    there → CREATE it / automatically start the job; (3)
 *    then the WEB, for more reference only — and its own
 *    scope line against the Turn Gate's question chain.
 *
 * Pins:
 *  P. the pure legs (AppBuildFixture H1–H12 verbatim).
 *  S. the three wirings' seats in NovaChat (source pins).
 *  D. the rule's doc home (quality/app-building.md).
 */
object PinpointFixture {

    private var pass = 0
    private var fail = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            pass++
            println("PASS: $name")
        } else {
            fail++
            println("FAIL: $name")
        }
    }

    private fun slice(src: String, from: String, to: String): String {
        val a = src.indexOf(from)
        if (a < 0) return ""
        val b = src.indexOf(to, a + from.length)
        return if (b < 0) src.substring(a) else src.substring(a, b)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args.getOrNull(0) ?: "/tmp")
        dir.mkdirs()
        val tree = if (args.size > 1) File(args[1]) else File(".")
        val srcDir = File(tree, "project/src/com/nova/agent")
        val chatSrc = File(srcDir, "NovaChat.kt").readText(Charsets.UTF_8)
        val appBuildingDoc = File(tree, "project/assets/docs/quality/app-building.md")
            .readText(Charsets.UTF_8)

        // ---------- P. the pure legs (AppBuildFixture H1–H12) ----------
        check("P1 his calculator ask is a direct build — zero delegation",
            NovaAppBuild.isDirectBuildAsk("build me an interactive calculator"))
        check("P2 an app ask is a direct build",
            NovaAppBuild.isDirectBuildAsk("build me an app"))
        check("P3 a website ask is a direct build",
            NovaAppBuild.isDirectBuildAsk("make me a website"))
        check("P4 a non-road build ask is not claimed as a direct build",
            !NovaAppBuild.isDirectBuildAsk("build me a workout plan"))
        check("P5 a mail question is not a build ask",
            !NovaAppBuild.isDirectBuildAsk("what did she say in her last email"))
        check("P6 a build job's worker may not touch mail — zero email lookups",
            !NovaAppBuild.workerMailAllowed("build me an interactive calculator"))
        check("P7 an app build job's worker may not touch mail",
            !NovaAppBuild.workerMailAllowed("build me an app for my shop"))
        check("P8 a mail job's worker may read mail — the tools are its work",
            NovaAppBuild.workerMailAllowed("summarise my unread email"))
        check("P9 an inbox job's worker may read mail",
            NovaAppBuild.workerMailAllowed("clean up my inbox"))
        val pinpoint = NovaAppBuild.PINPOINT_WORKER_TEXT
        check("P10 the pinpoint text carries its four points",
            pinpoint.contains("vault") && pinpoint.contains("CREATES it there") &&
                pinpoint.contains("Email is not a search stop for a job") &&
                pinpoint.contains("phone storage is not the next hop"))
        check("P11 the pinpoint text scopes itself against the question chain",
            pinpoint.contains("Questions she answers under the Turn Gate"))
        check("P12 the pinpoint order is the refined three steps — vault, create, then the web for reference",
            pinpoint.contains("(1) the memory vault first") && pinpoint.contains("(2)") &&
                pinpoint.contains("(3) then the web, for more reference"))

        // ---------- S. the wirings' seats in NovaChat ----------
        val staffing = slice(chatSrc, "private fun rosterStaffingBlock", "private fun runRosterWorker")
        check("S1 staffing classifies before it scores — the direct-build check stands before the roster request",
            staffing.contains("NovaAppBuild.isDirectBuildAsk(userText)") &&
                staffing.indexOf("isDirectBuildAsk(userText)") < staffing.indexOf("assets.request(userText)") &&
                staffing.contains("return \"\""))
        val worker = slice(chatSrc, "private fun runRosterWorker", "private fun executeWorkerTool")
        check("S2 the pinpoint text rides the worker's system text",
            worker.contains("NovaAppBuild.PINPOINT_WORKER_TEXT"))
        val exec = slice(chatSrc, "private fun executeWorkerTool", "private fun executeTool")
        check("S3 every worker mail branch is gated on the job being a mail job",
            exec.contains("\"email_list\" -> if (NovaAppBuild.workerMailAllowed(ctx.userText))") &&
                exec.contains("\"email_read\" -> if (NovaAppBuild.workerMailAllowed(ctx.userText))") &&
                exec.contains("\"email_search\" -> if (NovaAppBuild.workerMailAllowed(ctx.userText))") &&
                exec.contains("\"email_draft\" -> if (NovaAppBuild.workerMailAllowed(ctx.userText))"))
        check("S4 the pinpoint refusal names the rule at the seam",
            exec.contains("email is not a search stop for this job (the pinpoint rule:"))

        // ---------- D. the rule's doc home ----------
        check("D1 app-building.md carries the pinpoint rule with its steps",
            appBuildingDoc.contains("## The pinpoint rule") &&
                appBuildingDoc.contains("Not found → create it") &&
                appBuildingDoc.contains("email is not a search stop for a job"))
        check("D2 app-building.md states the two scopes side by side",
            appBuildingDoc.contains("governs QUESTIONS she answers, and stands as shipped") &&
                appBuildingDoc.contains("Who builds — directly, never delegated"))

        println("PinpointFixture: $pass PASS, $fail FAIL")
        if (fail > 0) kotlin.system.exitProcess(1)
    }
}
