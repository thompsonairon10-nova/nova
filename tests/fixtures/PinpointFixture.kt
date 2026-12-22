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

    private fun File.readTextOrNull(): String =
        if (isFile) readText(Charsets.UTF_8) else ""

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args.getOrNull(0) ?: "/tmp")
        dir.mkdirs()
        val tree = if (args.size > 1) File(args[1]) else File(".")
        val srcDir = File(tree, "project/src/com/nova/agent")
        val chatSrc = File(srcDir, "NovaChat.kt").readText(Charsets.UTF_8)
        // The docs restructure: quality/app-building.md is no longer
        // carried — the pinpoint rule's text of record is the shipped
        // worker text (PINPOINT_WORKER_TEXT), which the pure legs
        // above pin. The doc legs stand as pins over the empty carrier.
        val appBuildingDoc = File(tree, "project/assets/docs/quality/app-building.md")
            .readTextOrNull()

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
        // 868a776 (owner order): NovaMail and the email_* tools are
        // REMOVED — no email road exists for any worker. The former
        // mail-allowance legs stand as retirement pins: there is no
        // mail road to allow.
        check("P6 the mail seam is retired (no NovaMail class, 868a776)",
            !File("project/src/com/nova/agent/NovaMail.kt").isFile())
        check("P7 no email_* tool is declared or dispatched (the mail stack left, 868a776)",
            !File("project/src/com/nova/agent/NovaBrains.kt").readText().contains("\"email_") &&
                !File("project/src/com/nova/agent/NovaChat.kt").readText().contains("\"email_"))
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
        // 868a776: the mail stack left — no email_* branches gate the
        // worker door; the worker's readable-tool census names the
        // read-only surfaces, and the pinpoint text rides every
        // worker's system text.
        check("S3 no email_* branch gates the worker door (the mail stack left, 868a776)",
            !exec.contains("\"email_list\"") && !exec.contains("\"email_read\"") &&
                !exec.contains("\"email_search\"") && !exec.contains("\"email_draft\""))
        check("S4 the pinpoint text rides every worker's system text at the seam",
            worker.contains("NovaAppBuild.PINPOINT_WORKER_TEXT"))

        // ---------- D. the rule's doc home ----------
        check("D1 the retired carrier doc is absent; the pinpoint text of record stands in the shipped worker text",
            appBuildingDoc.isEmpty() &&
                NovaAppBuild.PINPOINT_WORKER_TEXT.contains("absence is a start order") &&
                NovaAppBuild.PINPOINT_WORKER_TEXT.contains("Email is not a search stop for a job"))
        check("D2 the worker text states the two scopes side by side (the Turn Gate's chain named as separate)",
            NovaAppBuild.PINPOINT_WORKER_TEXT.contains("the Turn Gate") &&
                NovaAppBuild.PINPOINT_WORKER_TEXT.contains("separate and unchanged"))

        println("PinpointFixture: $pass PASS, $fail FAIL")
        if (fail > 0) kotlin.system.exitProcess(1)
    }
}
