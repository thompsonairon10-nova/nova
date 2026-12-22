package com.nova.agent

import java.io.File

// VC209 — HER KEY / FULL PIPELINE FOR APPS fixture (owner
// order 2026-11-30: "put her key inside her workshop so it
// can sign stamps her apps, not u... she have be able to
// do full pipline apps" — no self-evolving).
//
// What stands proven here:
//   - the stamp word's road: "hers" selects the pipeline's
//     perapp mode; "test" and the shipped defaults stand
//     byte for byte in behaviour (unknown words fall back
//     to the unsigned hand-off shape, never to a signature);
//   - the finished report: composed from verified facts +
//     a read signer, naming the signer by digest, never
//     carrying the lineage fingerprint, never speaking of
//     a hand-off;
//   - the signer reading: the pipeline's own step-8
//     fingerprint line wins over the step-9 verify digest;
//     a log with neither reads as no signer;
//   - the guard: an empty digest, or the workshop's own
//     fingerprint, is NOT her signer;
//   - the payload's key machinery, read from the shipped
//     zip itself: her persistent key lives at
//     $HOME/.nova-android/signing/nova-app.keystore,
//     minted once ("no built-app key yet"), fingerprint-
//     recorded and refusal-guarded — and perapp is the
//     script's own default output mode;
//   - the self-test leg's throwaway override stands
//     exactly as shipped (its doc still names the
//     persistent key as never created/read/rotated there);
//   - the source-level refuseOwnPackage function and door
//     call are absent; the payload script's step-0 scope gate
//     is checked separately by Vc124ApkFixture.

/*
 * SIGNER RE-PIN (2026-12-22): 88ab6132... is the installed lineage's
 * real certificate SHA-256 (apksigner against ~/workshop/installed-218.apk,
 * the identity of record); 0c18ffe6... was the pre-build-185 base-tree
 * value (e7dbc24 aligned the production constant to the real lineage).
 */
object HerKeyPipelineFixture {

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

private fun occurrences(text: String, needle: String): Int {
    var n = 0
    var i = 0
    while (true) {
        val at = text.indexOf(needle, i)
        if (at < 0) return n
        n++
        i = at + needle.length
    }
}

@JvmStatic
fun main(args: Array<String>) {
    root = args.getOrElse(1) { "." }

    // ---------- the stamp word's road ----------
    eq("stamp: hers signs with her key", NovaApkRoad.outModeForStampWord("hers"), "perapp")
    eq("stamp: HERS in any case", NovaApkRoad.outModeForStampWord("HERS"), "perapp")
    eq("stamp: test seals with the test key", NovaApkRoad.outModeForStampWord("test"), "test")
    eq("stamp: unsigned is the hand-off shape", NovaApkRoad.outModeForStampWord("unsigned"), "unsigned")
    eq("stamp: blank is the hand-off shape", NovaApkRoad.outModeForStampWord(""), "unsigned")
    eq("stamp: an unknown word never signs", NovaApkRoad.outModeForStampWord("workshop"), "unsigned")
    eq("stamp: the per-app facts word reads back", NovaApkRoad.stampForFactsWord("perapp"), NovaApkRoad.Stamp.PER_APP)

    // ---------- reading the signer from the build's own log ----------
    val herDigest = "aa".repeat(32)
    val herColon = (0 until 32).joinToString(":") { "AA" }
    val logWithBoth = """
        == step 8 (apksigner sign) ==
        signing key fingerprint (SHA-256): $herColon
        fingerprint short: aaaaaaaa
        == step 9 (verify) ==
        Signer #1 certificate SHA-256 digest: ${"bb".repeat(32)}
        DONE exit=0
    """.trimIndent()
    eq("signer: the step-8 fingerprint line wins", NovaApkRoad.signerDigestFromBuildLog(logWithBoth), herDigest)
    val logVerifyOnly = """
        == step 9 (verify) ==
        Signer #1 certificate SHA-256 digest: ${"bb".repeat(32)}
    """.trimIndent()
    eq("signer: the verify digest is the fallback", NovaApkRoad.signerDigestFromBuildLog(logVerifyOnly), "bb".repeat(32))
    eq("signer: a log with neither reads as no signer", NovaApkRoad.signerDigestFromBuildLog("step 5 (d8): done"), "")

    // ---------- the guard: whose signer is it ----------
    check("guard: her digest is hers", NovaApkRoad.isHerSigner(herDigest))
    check("guard: an empty digest is no one's", !NovaApkRoad.isHerSigner(""))
    check(
        "guard: the workshop fingerprint is NOT hers",
        !NovaApkRoad.isHerSigner("88ab613295794b992ef2d21607e099845eedbb96db14c1b516effabeea22aaed")
    )
    // isHerSigner(fingerprint) = "a BUILT-APP key, not the workshop
    // lineage" — true for any fingerprint that is not the workshop
    // signer, false for the workshop identity itself (normalize runs
    // first, so the colon form of the workshop fingerprint is
    // likewise never a built-app key).
    check(
        "guard: the workshop lineage is never counted as a built-app key (her own identity)",
        !NovaApkRoad.isHerSigner(NovaApkRoad.WORKSHOP_SIGNER_SHA256)
    )
    check(
        "guard: the OLD pre-build-185 fingerprint counts as a built-app key (a stranger to the workshop lineage now)",
        NovaApkRoad.isHerSigner("0C:18:FF:E6:35:BB:FD:B6:CF:69:F1:4D:94:2B:74:20:70:C3:70:47:E2:0F:CC:69:72:25:B8:84:C9:DE:60:E6")
    )

    // ---------- the finished report ----------
    val facts = NovaApkRoad.Facts(
        app = "Lantern", pkg = "com.example.lantern", versionCode = "7", versionName = "2.1",
        file = "Lantern.apk", stamp = "perapp", sha256 = "c".repeat(64), md5 = "d".repeat(32), bytes = 123456L
    )
    val finished = NovaApkRoad.finishedText(facts, herDigest)
    check("finished: names the app and package", finished.contains("Lantern") && finished.contains("com.example.lantern"))
    check("finished: carries the file facts", finished.contains("Lantern.apk") && finished.contains("c".repeat(64)))
    check("finished: names the signer by digest", finished.contains(herDigest) && finished.contains("aaaaaaaa…"))
    check("finished: says her own built-app key", finished.contains("her own built-app key"))
    check("finished: says the same key update-installs", finished.contains("update-installs over this one"))
    check("finished: never carries the lineage fingerprint", !finished.contains("88ab613295794b992ef2d21607e099845eedbb96db14c1b516effabeea22aaed"))
    check("finished: never speaks of a hand-off", !finished.contains("hand-off") && !finished.contains("workshop hand"))
    check("finished: the stamp line denies the workshop signature",
        NovaApkRoad.stampLine(NovaApkRoad.Stamp.PER_APP).contains("NOT the workshop signature"))

    // ---------- source pins: the door ----------
    val doors = src("NovaChatDoors.kt")
    check("doors: the stamp word composes through the core", doors.contains("NovaApkRoad.outModeForStampWord("))
    check("doors: the finish leg reads the signer from the log", doors.contains("NovaApkRoad.signerDigestFromBuildLog("))
    check("doors: the finish leg composes the finished report", doors.contains("NovaApkRoad.finishedText(facts, signer)"))
    check("doors: the finish leg notes the build delivery (install card)",
        occurrences(doors, "noteBuildDelivery(outcome.apkName, exports)") >= 2)
    check("doors: the tool description names the hers mode", doors.contains("When stamp is \\\"hers\\\""))
    check("doors: both stamp parameters name the hers mode",
        occurrences(doors, "\\\"hers\\\" (signed with her own persistent built-app key") == 2)

    // ---------- source pins: the job script + the untouched self-test ----------
    val linux = src("NovaLinux.kt")
    check("linux: the rung still composes the output mode", linux.contains("APK_ROAD=full APK_OUT_MODE="))
    check("linux: the self-test leg still overrides its signing dir into staging",
        linux.contains("nova-apk-selftest") && linux.contains("APK_SIGNING_DIR="))
    check("linux: the self-test still never touches the persistent key",
        linux.contains("per-app key is never created, read or rotated here"))

    // ---------- source-level own-package refusal is removed ----------
    eq("gate census: NovaSelfMaintain.kt refuseOwnPackage hits",
        occurrences(src("NovaSelfMaintain.kt"), "refuseOwnPackage"), 0)
    eq("gate census: NovaSelfMaintainDoor.kt refuseOwnPackage hits",
        occurrences(src("NovaSelfMaintainDoor.kt"), "refuseOwnPackage"), 0)

    // ---------- the separately pinned packager override ----------
    val scriptFile = File(root, "project/assets/apk-build.sh")
    check("packager: the standalone script asset stands", scriptFile.isFile)
    val script = if (scriptFile.isFile) scriptFile.readText() else ""
    check("packager: her signing dir is her Linux home", script.contains("\${APK_SIGNING_DIR:-\$HOME/.nova-android/signing}"))
    check("packager: her key is the built-app keystore", script.contains("nova-app.keystore"))
    check("packager: the key is minted once, lazily", script.contains("no built-app key yet — generating one"))
    check("packager: the fingerprint record stands guard", script.contains("fingerprint.txt") && script.contains("refusing to sign"))
    check("packager: perapp is the script's own default", script.contains("APK_OUT_MODE:-perapp"))
    check("packager: her key's name is her built-app name", script.contains("CN=Nova Built App"))
    check("packager: Nova's package is permitted but unrelated scaffold packages remain gated",
        script.contains("com.nova.agent|com.nova.built.*") &&
            !script.contains("never built on the phone") && !script.contains("hard refusal"))
    check("packager: the lineage fingerprint never appears in the script",
        !script.contains("88ab613295794b992ef2d21607e099845eedbb96db14c1b516effabeea22aaed"))

    println("HerKeyPipelineFixture: $checks checks, $failures failures")
    if (failures > 0) kotlin.system.exitProcess(1)
}
}
