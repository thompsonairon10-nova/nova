package com.nova.agent

import java.io.File

/**
 * AppBuildFixture — host proof for the APP-BUILD lane
 * (2026-11-23): the fixes for the owner's phone report on her
 * on-phone app building (voice call 2026-11-23 07:19–07:27
 * EST) — D-1 the wall/spinning, D-2 the delivery order + no
 * code in chat, D-3 the silent web default, D-4 the
 * delegation/email-fishing defect and the Pinpoint Rule.
 *
 * Pure logic only — the Android seams (buildProjectTool's job
 * submit/poll, the narration thread, the settle seam) are
 * exercised on-device, never here; every pin below drives
 * NovaAppBuild's pure API, NovaTurnWall's classifier/report
 * pair, and the tool registration's pure declarations.
 *
 * Pins:
 *  A. routeFor — "app" is an APK ask; web only when asked.
 *  B. wallLineFor — every not-ready state names its wall +
 *     next step, and the text round-trips through kindFor.
 *  C. kindFor on the shell tool's exact not-run strings for
 *     ALL FOUR not-ready states (the RC-3 gap: SETTING_UP /
 *     NO_ANSWER matched nothing before this lane).
 *  D. reportFor / pivot class for the two new wall kinds.
 *  E. chatCodeFindings — the no-code guard.
 *  F. deliveryGaps — the complete-package checklist.
 *  G. projectFilesPresent — the package's on-disk half.
 *  H. D-4 — direct build asks are never staffed; the
 *     pinpoint mail gate; the pinpoint text's four points.
 *  I. The build_project tool registration.
 */
object AppBuildFixture {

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

    @JvmStatic
    fun main(args: Array<String>) {
        val scratch = File(args.getOrNull(0) ?: "/tmp")
        scratch.mkdirs()

        // ---------- A. routeFor ----------
        check("A1 a bare app ask routes to the APK road",
            NovaAppBuild.routeFor("build me an app") == NovaAppBuild.Route.APK)
        check("A2 an app ask with a purpose still routes APK",
            NovaAppBuild.routeFor("make me an app for tracking my plants") == NovaAppBuild.Route.APK)
        check("A3 an android ask routes APK",
            NovaAppBuild.routeFor("build me an android app") == NovaAppBuild.Route.APK)
        check("A4 a web app ask routes WEB — he asked for web in words",
            NovaAppBuild.routeFor("build me a web app") == NovaAppBuild.Route.WEB)
        check("A5 a website ask routes WEB",
            NovaAppBuild.routeFor("make me a website for my shop") == NovaAppBuild.Route.WEB)
        check("A6 an interactive calculator routes WEB (his D-4 ask's shape)",
            NovaAppBuild.routeFor("build me an interactive calculator") == NovaAppBuild.Route.WEB)
        check("A7 an html ask routes WEB",
            NovaAppBuild.routeFor("make an interactive html calculator") == NovaAppBuild.Route.WEB)
        check("A8 a plain question is not a build ask at all",
            NovaAppBuild.routeFor("what time is it in Tokyo") == NovaAppBuild.Route.NONE)
        check("A9 a non-app build ask takes no road",
            NovaAppBuild.routeFor("build me a workout plan") == NovaAppBuild.Route.NONE)

        // ---------- B. wallLineFor ----------
        check("B1 READY has no wall",
            NovaAppBuild.wallLineFor(NovaLinuxCore.BuilderState.READY) == null)
        val wallStates = listOf(
            NovaLinuxCore.BuilderState.NOT_SET_UP to NovaTurnWall.LINUX_NOT_SET_UP,
            NovaLinuxCore.BuilderState.SETTING_UP to NovaTurnWall.LINUX_SETTING_UP,
            NovaLinuxCore.BuilderState.SETUP_FAILED to NovaTurnWall.LINUX_SETUP_FAILED,
            NovaLinuxCore.BuilderState.NO_ANSWER to NovaTurnWall.LINUX_NO_ANSWER
        )
        for ((state, kind) in wallStates) {
            val line = NovaAppBuild.wallLineFor(state)
            check("B2 $state names a wall and submits nothing",
                line != null && line.contains("Not built:") && line.contains("Nothing was submitted."))
            check("B3 $state's wall text round-trips through kindFor to $kind",
                line != null && NovaTurnWall.kindFor(line) == kind)
        }

        // ---------- C. kindFor on the shell tool's exact not-run strings ----------
        // runShellTool's shape: "Not run: <ladder line, first
        // letter lowered>. That is the one thing missing.
        // <narration> Nothing was run in her Linux."
        check("C1 NOT_SET_UP's not-run string classifies as before (unmoved)",
            NovaTurnWall.kindFor("Not run: her Linux isn't set up yet. That is the one thing missing. Nothing was run in her Linux.") == NovaTurnWall.LINUX_NOT_SET_UP)
        check("C2 SETUP_FAILED's not-run string classifies as before (unmoved)",
            NovaTurnWall.kindFor("Not run: her Linux didn't pass its self-test. That is the one thing missing. Nothing was run in her Linux.") == NovaTurnWall.LINUX_SETUP_FAILED)
        check("C3 SETTING_UP's not-run string now classifies (the RC-3 gap)",
            NovaTurnWall.kindFor("Not run: her Linux is setting up…. That is the one thing missing. Nothing was run in her Linux.") == NovaTurnWall.LINUX_SETTING_UP)
        check("C4 NO_ANSWER's not-run string now classifies (the RC-3 gap)",
            NovaTurnWall.kindFor("Not run: her Linux hasn't answered yet. That is the one thing missing. Nothing was run in her Linux.") == NovaTurnWall.LINUX_NO_ANSWER)
        check("C5 an ordinary success result is no wall",
            NovaTurnWall.kindFor("Build finished — TipCalc.apk is in my exports") == null)

        // ---------- D. the new kinds' reports + pivot class ----------
        val upReport = NovaTurnWall.reportFor(NovaTurnWall.LINUX_SETTING_UP, "Not run: her Linux is setting up…")
        check("D1 the SETTING_UP report names the state and says she stopped",
            upReport.contains("I stopped on that one:") && upReport.contains("Her Linux is setting up"))
        val naReport = NovaTurnWall.reportFor(NovaTurnWall.LINUX_NO_ANSWER, "Not run: her Linux hasn't answered yet")
        check("D2 the NO_ANSWER report names the state and says she stopped",
            naReport.contains("I stopped on that one:") && naReport.contains("Her Linux hasn't answered yet"))
        check("D3 neither new kind is pivot-class — the first hit settles, no retry spiral",
            !NovaTurnWall.isPivotClass(NovaTurnWall.LINUX_SETTING_UP) &&
                !NovaTurnWall.isPivotClass(NovaTurnWall.LINUX_NO_ANSWER) &&
                NovaTurnWall.pivotWallFor(NovaTurnWall.LINUX_SETTING_UP, "her Linux is setting up") == null &&
                NovaTurnWall.pivotWallFor(NovaTurnWall.LINUX_NO_ANSWER, "her Linux hasn't answered yet") == null)

        // ---------- E. chatCodeFindings ----------
        check("E1 a fenced code block in a delivery text is flagged",
            NovaAppBuild.chatCodeFindings("Your app is ready.\n```kotlin\nfun main() { }\n```").isNotEmpty())
        check("E2 a run of source-shaped lines is flagged",
            NovaAppBuild.chatCodeFindings("Here it is:\npackage com.nova.built.tipcalc\nimport android.os.Bundle\nfun onCreate() {").isNotEmpty())
        check("E3 a pasted HTML document is flagged",
            NovaAppBuild.chatCodeFindings("<!DOCTYPE html>\n<html>\n<head><title>x</title></head>").isNotEmpty())
        check("E4 a plain delivery message is clean",
            NovaAppBuild.chatCodeFindings("Your app is ready — Tip Calculator 1.0 is in your Downloads with its install card above. The project stays filed in my Linux home for whenever you want it.").isEmpty())
        check("E5 a one-line mention of a file is clean",
            NovaAppBuild.chatCodeFindings("The project lives in projects/tipcalc — its MainActivity is the calculator screen.").isEmpty())

        // ---------- F. deliveryGaps ----------
        val cleanText = "Your app is ready — Tip Calculator 1.0, handed over above."
        check("F1 the complete package has no gaps",
            NovaAppBuild.deliveryGaps(apkVerified = true, installCardShown = true, projectPresent = true, deliveryText = cleanText).isEmpty())
        check("F2 a missing APK is named alone",
            NovaAppBuild.deliveryGaps(false, true, true, cleanText).let { it.size == 1 && it[0].contains("APK") })
        check("F3 a missing install card is named alone",
            NovaAppBuild.deliveryGaps(true, false, true, cleanText).let { it.size == 1 && it[0].contains("install card") })
        check("F4 a missing project is named alone",
            NovaAppBuild.deliveryGaps(true, true, false, cleanText).let { it.size == 1 && it[0].contains("project") })
        check("F5 code in the chat is named alone",
            NovaAppBuild.deliveryGaps(true, true, true, "Done.\n```\ncode\n```").let { it.size == 1 && it[0].contains("no-code rule") })

        // ---------- G. projectFilesPresent ----------
        val proj = File(scratch, "tipcalc")
        proj.mkdirs()
        check("G1 an empty folder is not a kept project",
            !NovaAppBuild.projectFilesPresent(proj))
        File(proj, "nova-apk.project").writeText("name=tipcalc\nshape=kotlin-xml\n")
        File(proj, "AndroidManifest.xml").writeText("<manifest package=\"com.nova.built.tipcalc\"/>")
        check("G2 marker + manifest without sources is not complete",
            !NovaAppBuild.projectFilesPresent(proj))
        val srcDir = File(proj, "src/com/nova/built/tipcalc")
        srcDir.mkdirs()
        File(srcDir, "MainActivity.kt").writeText("package com.nova.built.tipcalc\n")
        check("G3 marker + manifest + a source file is the kept project",
            NovaAppBuild.projectFilesPresent(proj))

        // ---------- H. D-4: direct builds + the pinpoint rule ----------
        check("H1 his calculator ask is a direct build — zero delegation",
            NovaAppBuild.isDirectBuildAsk("build me an interactive calculator"))
        check("H2 an app ask is a direct build",
            NovaAppBuild.isDirectBuildAsk("build me an app"))
        check("H3 a website ask is a direct build",
            NovaAppBuild.isDirectBuildAsk("make me a website"))
        check("H4 a non-road build ask is not claimed as a direct build",
            !NovaAppBuild.isDirectBuildAsk("build me a workout plan"))
        check("H5 a mail question is not a build ask",
            !NovaAppBuild.isDirectBuildAsk("what did she say in her last email"))
        check("H6 a build job's worker may not touch mail — zero email lookups",
            !NovaAppBuild.workerMailAllowed("build me an interactive calculator"))
        check("H7 an app build job's worker may not touch mail",
            !NovaAppBuild.workerMailAllowed("build me an app for my shop"))
        check("H8 a mail job's worker may read mail — the tools are its work",
            NovaAppBuild.workerMailAllowed("summarise my unread email"))
        check("H9 an inbox job's worker may read mail",
            NovaAppBuild.workerMailAllowed("clean up my inbox"))
        val pinpoint = NovaAppBuild.PINPOINT_WORKER_TEXT
        check("H10 the pinpoint text carries its four points",
            pinpoint.contains("vault") && pinpoint.contains("CREATES it there") &&
                pinpoint.contains("Email is not a search stop for a job") &&
                pinpoint.contains("phone storage is not the next hop"))
        check("H11 the pinpoint text scopes itself against the question chain",
            pinpoint.contains("Questions she answers under the Turn Gate"))
        check("H12 the pinpoint order is the refined three steps — vault, create, then the web for reference",
            pinpoint.contains("(1) the memory vault first") && pinpoint.contains("(2)") &&
                pinpoint.contains("(3) then the web, for more reference"))

        // ---------- I. the build_project registration ----------
        // BUILD 65 FREEZE RE-PIN Q3 (2026-11-23; gate-expectation fence, parent sign-off of record in
        // FREEZE-REPORT.md): I1's "appended last" was true when §10 landed (S20) and was superseded by
        // §11 (self_maintain) and §9 (nova_update) appending after build_project in the merged landing
        // order (S24). The leg now pins build_project at its merged seat, third from last.
        check("I1 build_project stands in the tool names at its merged seat (self_maintain + nova_update append after it in landing order, browser_job after nova_update — build 68 (vc160) re-pin 2026-11-24; build 102 (vc194) re-pin 2026-11-29: Lane C’s two + Lane A’s five append after browser_job, moving build_project to size - 11)",
            NovaBrains.ALL_TOOL_NAMES[NovaBrains.ALL_TOOL_NAMES.size - 11] == "build_project" && NovaBrains.ALL_TOOL_NAMES.contains("shell"))
        check("I2 the OpenAI declaration names build_project",
            NovaChatDoors.toolOaBuildProject().getJSONObject("function").getString("name") == "build_project")
        check("I3 the Google declaration names build_project",
            NovaChatDoors.toolGBuildProject().getString("name") == "build_project")
        check("I4 build_project guides app creation before packaging",
            NovaChatDoors.BUILD_PROJECT_DESC.contains("APP-CREATION WORKFLOW") &&
                NovaChatDoors.BUILD_PROJECT_DESC.contains("write the real app source") &&
                NovaChatDoors.BUILD_PROJECT_DESC.contains("retry at most once"))

        println("AppBuildFixture: $pass PASS, $fail FAIL")
        if (fail > 0) kotlin.system.exitProcess(1)
    }
}
