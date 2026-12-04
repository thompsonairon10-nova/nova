package com.nova.agent

import java.io.File

// LANE C — the FULL APK ROAD fixture (owner order 2026-11-29).
//
// The pure core of the road (NovaApkRoad) plus the source
// pins that hold the road's shape in the shipped tree:
//   - the output stamps: an unsigned or test-stamped package
//     is NAMED for what it is, and no stamp word ever reads
//     as the workshop's signature;
//   - the intake ladder: scaffold / Gradle app module /
//     plain root layouts, in the pipeline's decision order;
//   - the hand-off facts + record: what the workshop loop
//     carries, round-tripped exactly;
//   - the return verdict: the signer of record (referenced
//     from NovaRecovery's identity constant, never re-typed
//     in the core) or a named refusal — wrong signer, no
//     signature, a different app;
//   - the toolchain wiring: the payload's build script
//     carries the full-road gates with the shipped defaults
//     untouched, the Linux job script composes the full-road
//     rung, both tools are registered on every surface, and
//     the payload pin stands at v10.
//
// RED ON BASE (vc188): NovaApkRoad does not exist there, so
// this fixture does not compile against the base tree at
// all — that is the red. Every source pin below also names
// a token the base tree lacks (the v2 script gates, the
// apkRoadBuildScript, the two tools, PAYLOAD_VERSION v10).

object ApkRoadFixture {

private var failures = 0
private var checks = 0
private var root = "."

private fun check(name: String, cond: Boolean, detail: String = "") {
    checks++
    if (!cond) {
        failures++
        println("FAIL: $name ${if (detail.isNotEmpty()) "— $detail" else ""}")
    } else {
        println("ok: $name")
    }
}

private fun eq(name: String, got: Any?, want: Any?) =
    check(name, got == want, "got=$got want=$want")

private fun src(path: String): String {
    val f = File(root, "project/src/com/nova/agent/$path")
    return if (f.isFile) f.readText() else ""
}

@JvmStatic
fun main(args: Array<String>) {
    root = args.getOrElse(1) { "." }
    // ---------- fingerprints ----------
    eq("fingerprint: colon form normalizes",
        NovaApkRoad.normalizeFingerprint("0C:18:FF:E6:35:BB:FD:B6:CF:69:F1:4D:94:2B:74:20:70:C3:70:47:E2:0F:CC:69:72:25:B8:84:C9:DE:60:E6"),
        "0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6")
    eq("fingerprint: bare form passes through",
        NovaApkRoad.normalizeFingerprint("0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6"),
        "0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6")
    eq("fingerprint: short form refused", NovaApkRoad.normalizeFingerprint("0c18ffe6"), "")
    eq("fingerprint: non-hex refused", NovaApkRoad.normalizeFingerprint("z".repeat(64)), "")
    eq("fingerprint: blank refused", NovaApkRoad.normalizeFingerprint(""), "")
    eq("signer of record is the identity constant",
        NovaApkRoad.WORKSHOP_SIGNER_SHA256,
        "0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6")

    // ---------- stamps and output names ----------
    eq("stamp: unsigned output name", NovaApkRoad.unsignedName("Lantern"), "Lantern-UNSIGNED.apk")
    eq("stamp: test output name", NovaApkRoad.testStampName("Lantern"), "Lantern-TEST-STAMP.apk")
    eq("stamp: unsigned read back", NovaApkRoad.stampForOutputName("Lantern-UNSIGNED.apk"), NovaApkRoad.Stamp.UNSIGNED)
    eq("stamp: test read back", NovaApkRoad.stampForOutputName("Lantern-TEST-STAMP.apk"), NovaApkRoad.Stamp.TEST_STAMP)
    eq("stamp: a plain name declares no stamp in its name", NovaApkRoad.stampForOutputName("Lantern.apk"), NovaApkRoad.Stamp.UNKNOWN)
    eq("stamp: the per-app facts word reads back",
        NovaApkRoad.stampForFactsWord("perapp"), NovaApkRoad.Stamp.PER_APP)
    check("stamp: unsigned words never claim signed",
        NovaApkRoad.stampLine(NovaApkRoad.Stamp.UNSIGNED).contains("UNSIGNED") &&
            NovaApkRoad.stampLine(NovaApkRoad.Stamp.UNSIGNED).contains("signed by no one"))
    check("stamp: test words deny the workshop signature",
        NovaApkRoad.stampLine(NovaApkRoad.Stamp.TEST_STAMP).contains("TEST STAMP") &&
            NovaApkRoad.stampLine(NovaApkRoad.Stamp.TEST_STAMP).contains("NOT the workshop"))
    eq("stamp: facts word round-trips",
        NovaApkRoad.stampForFactsWord("test"), NovaApkRoad.Stamp.TEST_STAMP)
    eq("stamp: unknown facts word is UNKNOWN", NovaApkRoad.stampForFactsWord("workshop"), NovaApkRoad.Stamp.UNKNOWN)

    // ---------- intake ----------
    eq("intake: marker + manifest is scaffold",
        NovaApkRoad.intakeFor(hasRootMarker = true, hasRootManifest = true, hasGradleAppManifest = false),
        NovaApkRoad.Intake.SCAFFOLD)
    eq("intake: a Gradle app module is the Gradle layout",
        NovaApkRoad.intakeFor(hasRootMarker = false, hasRootManifest = false, hasGradleAppManifest = true),
        NovaApkRoad.Intake.GRADLE_APP)
    eq("intake: bare root manifest is the plain layout",
        NovaApkRoad.intakeFor(hasRootMarker = false, hasRootManifest = true, hasGradleAppManifest = false),
        NovaApkRoad.Intake.PLAIN_ROOT)
    eq("intake: marker without a manifest is nothing",
        NovaApkRoad.intakeFor(hasRootMarker = true, hasRootManifest = false, hasGradleAppManifest = false),
        NovaApkRoad.Intake.NONE)
    eq("intake: nothing is nothing",
        NovaApkRoad.intakeFor(hasRootMarker = false, hasRootManifest = false, hasGradleAppManifest = false),
        NovaApkRoad.Intake.NONE)

    // ---------- facts, hand-off, record ----------
    val factsText = """
        app=Lantern
        package=com.example.lantern
        versionCode=7
        versionName=2.1
        file=Lantern-UNSIGNED.apk
        stamp=unsigned
        sha256=${"a".repeat(64)}
        md5=${"b".repeat(32)}
        bytes=123456
    """.trimIndent()
    val facts = NovaApkRoad.parseFacts(factsText)
    check("facts: complete parse", NovaApkRoad.factsComplete(facts))
    eq("facts: package", facts.pkg, "com.example.lantern")
    eq("facts: versionCode", facts.versionCode, "7")
    eq("facts: stamp word carried raw", facts.stamp, "unsigned")
    check("facts: incomplete facts refuse",
        !NovaApkRoad.factsComplete(NovaApkRoad.parseFacts("app=Lantern\npackage=com.example.lantern\n")))
    val handoff = NovaApkRoad.handoffText(facts)
    check("handoff: names the app and package",
        handoff.contains("Lantern") && handoff.contains("com.example.lantern"))
    check("handoff: carries both hashes",
        handoff.contains("a".repeat(64)) && handoff.contains("b".repeat(32)))
    check("handoff: stamp line in plain words", handoff.contains("signed by no one"))
    check("handoff: the road back is stated",
        handoff.contains("by your hand") && handoff.contains("verifies its signer"))
    val record = NovaApkRoad.handoffRecordText(facts, "projects/lantern", 1700000000000L)
    val roundTrip = NovaApkRoad.parseHandoffRecord(record)
    check("record: round-trips the carried facts",
        roundTrip.app == facts.app && roundTrip.pkg == facts.pkg &&
            roundTrip.versionCode == facts.versionCode && roundTrip.file == facts.file &&
            roundTrip.stamp == facts.stamp && roundTrip.sha256 == facts.sha256 &&
            NovaApkRoad.factsComplete(roundTrip))
    eq("record: round-trips the project", NovaApkRoad.handoffRecordProject(record), "projects/lantern")
    eq("record: garbage parses to empty facts", NovaApkRoad.parseHandoffRecord(""), NovaApkRoad.Facts())

    // ---------- the return verdict ----------
    eq("verdict: the signer of record verifies",
        NovaApkRoad.verdictFor("0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6"),
        NovaApkRoad.Verdict.WORKSHOP_SIGNED)
    eq("verdict: the colon form verifies too",
        NovaApkRoad.verdictFor("0C:18:FF:E6:35:BB:FD:B6:CF:69:F1:4D:94:2B:74:20:70:C3:70:47:E2:0F:CC:69:72:25:B8:84:C9:DE:60:E6"),
        NovaApkRoad.Verdict.WORKSHOP_SIGNED)
    eq("verdict: any other signer refuses",
        NovaApkRoad.verdictFor("f".repeat(64)), NovaApkRoad.Verdict.WRONG_SIGNER)
    eq("verdict: no signature refuses",
        NovaApkRoad.verdictFor(null), NovaApkRoad.Verdict.NOT_SIGNED)
    eq("verdict: an unreadable digest refuses as no signature",
        NovaApkRoad.verdictFor("not a digest"), NovaApkRoad.Verdict.NOT_SIGNED)
    check("verdict: workshop line says verified",
        NovaApkRoad.verdictLine(NovaApkRoad.Verdict.WORKSHOP_SIGNED, "Lantern.apk", "0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6")
            .contains("is back and verified"))
    check("verdict: wrong-signer line never calls it signed",
        NovaApkRoad.verdictLine(NovaApkRoad.Verdict.WRONG_SIGNER, "Lantern.apk", "f".repeat(64))
            .contains("won't call it signed"))
    check("verdict: unsigned line says so plainly",
        NovaApkRoad.verdictLine(NovaApkRoad.Verdict.NOT_SIGNED, "Lantern.apk", "")
            .contains("carries no signature"))
    check("return: the same app matches", NovaApkRoad.returnMatches(facts, "com.example.lantern", "7"))
    check("return: a different version refuses", !NovaApkRoad.returnMatches(facts, "com.example.lantern", "8"))
    check("return: a different package refuses", !NovaApkRoad.returnMatches(facts, "com.example.other", "7"))
    check("return: an unreadable badging refuses", !NovaApkRoad.returnMatches(facts, "", ""))

    // ---------- tool-output parsing ----------
    val verifyOut = """
        Signer #1 certificate DN: CN=Workshop
        Signer #1 certificate SHA-256 digest: 0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6
        Signer #1 certificate SHA-1 digest: 00112233445566778899aabbccddeeff00112233
        package: name='com.example.lantern' versionCode='7' versionName='2.1' platformBuildVersionName='15'
    """.trimIndent()
    eq("parse: signer digest read", NovaApkRoad.signerDigestFromVerifyOutput(verifyOut),
        "0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6")
    eq("parse: badging read", NovaApkRoad.badgingFromOutput(verifyOut), Pair("com.example.lantern", "7"))
    eq("parse: no signer line is empty", NovaApkRoad.signerDigestFromVerifyOutput("DOES NOT VERIFY"), "")
    eq("parse: no badging is empty", NovaApkRoad.badgingFromOutput("no badging here"), Pair("", ""))

    // ---------- source pins: the core itself ----------
    val core = src("NovaApkRoad.kt")
    check("core: the core file stands", core.isNotEmpty())
    check("core: the signer comes from the identity record constant",
        core.contains("NovaRecovery.LINEAGE_CERT_SHA256"))
    check("core: the fingerprint hex is never re-typed in the core",
        !core.contains("0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6"))

    // ---------- source pins: the job script + glue ----------
    val linux = src("NovaLinux.kt")
    check("linux: the full-road script stands", linux.contains("fun apkRoadBuildScript("))
    check("linux: the rung carries the full-road gates",
        linux.contains("APK_ROAD=full APK_OUT_MODE="))
    check("linux: the rung calls the shipped pipeline script",
        linux.contains("APK_TOOLS_HOME/apk-build.sh"))
    check("linux: the submit door stands", linux.contains("fun submitApkRoadBuild("))
    check("linux: the payload pin stands at v10", linux.contains("PAYLOAD_VERSION: String = \"v10\""))

    // ---------- source pins: the tools ----------
    val doors = src("NovaChatDoors.kt")
    check("doors: build_app tool stands", doors.contains("fun buildAppTool("))
    check("doors: build_app guides app creation before packaging",
        NovaChatDoors.BUILD_APP_DESC.contains("APP-CREATION WORKFLOW") &&
            NovaChatDoors.BUILD_APP_DESC.contains("implement the requested app") &&
            NovaChatDoors.BUILD_APP_DESC.contains("retry at most once"))
    check("doors: verify_signed_app tool stands", doors.contains("fun verifySignedAppTool("))
    check("doors: the hand-off is composed from the core", doors.contains("NovaApkRoad.handoffText(facts)"))
    check("doors: the pending record key stands", doors.contains("\"apkRoadPending\""))
    check("doors: the verify leg reads the signer with her own toolchain",
        doors.contains("com.android.apksigner.ApkSignerTool verify --print-certs"))
    val chat = src("NovaChat.kt")
    check("chat: build_app dispatched", chat.contains("\"build_app\" -> NovaChatDoors.buildAppTool(args)"))
    check("chat: verify_signed_app dispatched", chat.contains("\"verify_signed_app\" -> NovaChatDoors.verifySignedAppTool(args)"))
    val brains = src("NovaBrains.kt")
    check("brains: build_app registered", brains.contains("\"build_app\" -> NovaChatDoors.toolOaBuildApp()"))
    check("brains: verify_signed_app registered", brains.contains("\"verify_signed_app\" -> NovaChatDoors.toolOaVerifySignedApp()"))
    check("brains: both tools ride the core set",
        brains.contains("\"build_app\", \"verify_signed_app\""))

    // ---------- source pins: the payload's build script ----------
    val scriptFile = File(root, "project/assets/apk-build.sh")
    check("packager: the standalone script asset stands", scriptFile.isFile)
    val entryText = if (scriptFile.isFile) scriptFile.readText() else ""
    check("packager script: the full-road gate stands", entryText.contains("APK_ROAD:-scaffold"))
    check("packager script: the output modes stand", entryText.contains("APK_OUT_MODE:-perapp"))
    check("packager script: the intake staging stands", entryText.contains("apk-road-stage"))
    check("packager script: the test key is a named test key", entryText.contains("nova-test.keystore"))
    check("packager script: the unsigned name stands", entryText.contains("-UNSIGNED.apk"))
    check("packager script: the test-stamp name stands", entryText.contains("-TEST-STAMP.apk"))
    check("packager script: the shipped default is untouched",
        entryText.contains("ROAD=\"\${APK_ROAD:-scaffold}\"") && entryText.contains("if [ \"\$ROAD\" = \"full\" ]; then"))
    check("packager script: self package refusal is removed",
        entryText.contains("com.nova.agent|com.nova.built.*") &&
            !entryText.contains("never built on the phone") && !entryText.contains("hard refusal"))

    println("ApkRoadFixture: $checks checks, $failures failures")
    if (failures > 0) kotlin.system.exitProcess(1)
}
}
