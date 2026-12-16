package com.nova.agent

import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipFile

/**
 * Vc107LinuxFixture — host proof for vc107 / Nova v15.5.20:
 * her builder is a Linux INSIDE the app (NovaLinux /
 * NovaLinuxCore), replacing the removed Termux bridge
 * entire. Ported from vc95's vc95-linux-check
 * (Nova AI's suite) and ADAPTED to the main line, per
 * INSPECTION-AND-DESIGN §6: package com.nova.agent,
 * PAYLOAD_VERSION "v4", the re-derived payload pin, the
 * 15-key env contract (vc107 adds JAVA_HOME; PATH names
 * the JVM bin dir), and the self-test's JVM leg as a
 * second hard gate (owner amendment 2026-11-19 21:05 EST).
 * Pure logic only — the Android glue in NovaLinux is
 * exercised on-device, never here; every pin below drives
 * NovaLinuxCore's pure API against the shipped source,
 * plus census-level legs over the shipped payload asset.
 *
 * Pins:
 *  1. env — envFor's exact key set (15 keys, in contract
 *     order) and every prefix-aimed value (PATH incl. the
 *     JVM bin dir, JAVA_HOME, LD_LIBRARY_PATH, PYTHONHOME,
 *     SSL_CERT_FILE, GIT_EXEC_PATH, GIT_TEMPLATE_DIR, the
 *     compiler paths, NOVA_JOBS, TMPDIR, LANG).
 *  2. setup — selfTestScript: the probe line stands,
 *     python3 is the HARD gate (its failure writes DONE
 *     exit=1 before any DONE exit=0 can land), the JVM leg
 *     is the SECOND hard gate (java -version, javac
 *     compiles NovaJvmHello, the class prints
 *     nova-jvm-ok; every JVM failure writes DONE exit=1
 *     before DONE exit=0), the rest only reports.
 *  3. build — buildScript's entry order (build.sh, then
 *     Makefile, then the Android rung, then Gradle; the npm
 *     rung was cut by cleanup Class 5, owner order
 *     2026-11-24), the Gradle honest-refusal line
 *     verbatim, DONE on every path, the exports copy.
 *  4. term — termScript: cwd capture (RC first, then the
 *     cwd file in her jobs folder, then DONE), the caller's
 *     command verbatim, DONE on the cd-failure path.
 *  5. adapt — adaptText: text carrying the baked prefix is
 *     rewritten to her prefix; a binary (NUL) is untouched
 *     (null); text without the prefix is untouched (null).
 *  6. status — parseStatusFile's grammar + classifyJob
 *     and classifyTerm's sibling table (as vc95).
 *  7. probe — probeDue's freshness table + probeState's
 *     readiness ladder.
 *  8. text — userText's exact line for all ten
 *     BuilderStates (and the enum carries exactly ten).
 *  9. prompt — promptFor(cwd, home) both legs + parseCwdFile.
 * 10. dedupe — parseDedupeIndex / dedupeIndexError /
 *     isSafePayloadPath (as vc95).
 * 11. marker — the extraction marker grammar: the marker
 *     name, the pinned version+sha the glue's isInstalled
 *     matches on (absent marker -> not installed; a stale
 *     version:sha prefix -> not installed; the matching
 *     prefix -> installed), pinned at the shipped source
 *     + the core constants.
 * 12. payload — census/metadata legs over the SHIPPED
 *     asset (project/assets/linux-payload.zip): its
 *     SHA-256 equals NovaLinuxCore.PAYLOAD_SHA256 (the pin
 *     of record, also literal-pinned here); the JVM
 *     entries usr/lib/jvm/java-17-openjdk/bin/java and
 *     .../javac exist as entries in the zip, and the
 *     JVM's release file names 17.0.21.1. CENSUS LEVEL
 *     ONLY: no java/javac execution is claimed here —
 *     execution is the on-device self-test's DEVICE PROOF.
 * 13. gating — READY gating on all three doors (status/
 *     setup door's sendable states, the build door, the
 *     shell door, the /term door), pinned at the shipped
 *     NovaChatDoors source.
 *
 * vc124 AMENDMENTS (Track F, PRE-FREEZE, 2026-11-20; design
 * INSPECTION-AND-DESIGN §10 groups 1-4): env 15->16 keys
 * (tools-home, §1.2); build ladder gains the Android rung
 * between npm and gradlew + the three refusal forms (§5.1);
 * setup gains the APK leg as third hard gate (§5.2, R-5);
 * payload census gains the §1.1 additions; the marker
 * version pin moves off "v4" and the payload SHA literal
 * becomes a freeze-staging slot (the new pin is only known
 * when Track P's assembled payload is re-pinned by Track I;
 * the slot is filled PRE-FREEZE at freeze staging, never
 * after). A vc124 leg whose subject has not landed yet
 * prints WAITING (dependency named) and counts as a failure
 * for exit purposes -- never a silent pass.
 *
 * Usage: Vc107LinuxFixture [section] [treeRoot]
 * Sections: env | setup | build | term | adapt | status |
 * probe | text | prompt | dedupe | marker | payload |
 * gating | all (default). The payload/gating/marker
 * source legs locate the tree from any arg that resolves;
 * with no resolvable root they are SKIPPED and said so.
 */
object Vc107LinuxFixture {
    private var failures = 0
    private var passes = 0
    private var waiting = 0

    private fun wait(name: String, dependency: String) {
        waiting++
        println("WAITING $name dependency=$dependency")
    }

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
        println("VC107-LINUX[$section]: $passes passed, $failures failed, $waiting waiting")
        if (failures > 0 || waiting > 0) kotlin.system.exitProcess(1)
    }

    // vc124: filled at freeze staging with the re-pinned
    // payload SHA-256 literal (Track P assembly + Track I
    // re-pin). Empty = not yet staged -> WAITING, not a pass.
    // CLEANUP RE-PIN (2026-11-24): the literal now carries the
    // v9 slimmed payload's measured SHA-256 — the chartered
    // cleanup cuts (222 proven-dead entries out in Class 2,
    // then the Class 6 census promotions: libclang.so, the
    // clang/latest alias tree, man+info docs) changed the
    // payload, and NovaLinux's PAYLOAD_SHA256 was re-pinned in
    // the same changes; this literal is that pin's fixture copy.
    private val VC124_PAYLOAD_SHA_LITERAL = "f4c1f97358e6a6344e8f7031e005f9ad13963c8a70f19cbede560ac75e58f6a2"


    @JvmStatic
    fun main(args: Array<String>) {
        val section = if (args.isNotEmpty() && !File(args[0]).exists()) args[0] else "all"
        when (section) {
            "env" -> { envSection(); finish(section) }
            "setup" -> { setupSection(); finish(section) }
            "build" -> { buildSection(); finish(section) }
            "term" -> { termSection(); finish(section) }
            "adapt" -> { adaptSection(); finish(section) }
            "status" -> { statusSection(); finish(section) }
            "probe" -> { probeSection(); finish(section) }
            "text" -> { textSection(); finish(section) }
            "prompt" -> { promptSection(); finish(section) }
            "dedupe" -> { dedupeSection(); finish(section) }
            "marker" -> { markerSection(args); finish(section) }
            "payload" -> { payloadSection(args); finish(section) }
            "gating" -> { gatingSection(args); finish(section) }
            else -> {
                envSection(); setupSection(); buildSection(); termSection()
                adaptSection(); statusSection(); probeSection(); textSection()
                promptSection(); dedupeSection()
                markerSection(args); payloadSection(args); gatingSection(args)
                finish("all")
            }
        }
    }

    private fun treeRoot(args: Array<String>): File? {
        val candidates = ArrayList<File>()
        for (a in args) {
            candidates.add(File(a))
            candidates.add(File(a, "tree"))
        }
        candidates.add(File("."))
        candidates.add(File("tree"))
        for (cand in candidates) {
            if (File(cand, "project/src/com/nova/agent/NovaLinux.kt").isFile) return cand
        }
        return null
    }

    // ---------- 11. the extraction marker grammar ----------

    private fun markerSection(args: Array<String>) {
        check("marker.name", c.MARKER_NAME == ".payload-marker")
        // vc124 PRE-FREEZE expectation change (design §1.2):
        // the new payload bumps PAYLOAD_VERSION off "v4" and
        // re-pins PAYLOAD_SHA256. Reason recorded in track-f
        // REPORT.md. Until Track I lands the re-pin these legs
        // are WAITING, not failing against the old payload.
        if (c.PAYLOAD_VERSION == "v4") {
            wait("marker.payload-version-bumped (vc124 payload carries a new PAYLOAD_VERSION)", "Track I re-pin on Track P payload")
            wait("marker.payload-sha-pin-of-record (vc124 literal)", "Track I re-pin + freeze staging fills VC124_PAYLOAD_SHA_LITERAL")
        } else {
            check("marker.payload-version-bumped (vc124 payload carries a new PAYLOAD_VERSION)", c.PAYLOAD_VERSION != "v4", c.PAYLOAD_VERSION)
            if (VC124_PAYLOAD_SHA_LITERAL.isEmpty()) {
                wait("marker.payload-sha-pin-of-record (vc124 literal)", "freeze staging fills VC124_PAYLOAD_SHA_LITERAL pre-freeze")
            } else {
                check(
                    "marker.payload-sha-pin-of-record",
                    c.PAYLOAD_SHA256 == VC124_PAYLOAD_SHA_LITERAL,
                    c.PAYLOAD_SHA256
                )
            }
        }
        val root = treeRoot(args)
        if (root == null) {
            println("SKIP marker source legs: production source tree not readable from the harness host")
            return
        }
        val glue = File(root, "project/src/com/nova/agent/NovaLinux.kt").readText()
        check(
            "marker.absent-means-not-installed (the glue's isInstalled returns false when the marker file is absent)",
            glue.contains("fun isInstalled") && glue.contains("if (!marker.isFile) return false")
        )
        check(
            "marker.grammar-is-version-colon-sha-prefix (a stale version or a foreign sha fails the prefix match -> re-extract; only the matching prefix reads installed)",
            glue.contains("text.startsWith(") && glue.contains("PAYLOAD_VERSION}:") && glue.contains("PAYLOAD_SHA256}:")
        )
        check(
            "marker.written-last-with-version-and-sha (the marker write carries version:sha:adapted:linked:ts, after extraction)",
            glue.contains("PAYLOAD_SHA256}:") && glue.contains("adapted") && glue.contains("MARKER_NAME")
        )
        check(
            "marker.checksum-verified-before-unpack (the glue refuses a payload whose sha differs from the pin)",
            glue.contains("if (sha != NovaLinuxCore.PAYLOAD_SHA256)")
        )
    }

    // ---------- 12. the shipped payload asset (census level) ----------

    private fun payloadSection(args: Array<String>) {
        val root = treeRoot(args)
        if (root == null) {
            println("SKIP payload legs: production source tree not readable from the harness host")
            return
        }
        val zipFile = File(root, "project/assets/linux-payload.zip")
        check("payload.asset-exists", zipFile.isFile, zipFile.path)
        if (!zipFile.isFile) return
        val digest = MessageDigest.getInstance("SHA-256")
        zipFile.inputStream().use { input ->
            val buf = ByteArray(1 shl 20)
            while (true) {
                val n = input.read(buf)
                if (n < 0) break
                digest.update(buf, 0, n)
            }
        }
        val sha = digest.digest().joinToString("") { "%02x".format(it) }
        check(
            "payload.sha256-equals-the-code-pin (the shipped asset IS the payload NovaLinuxCore.PAYLOAD_SHA256 names)",
            sha == c.PAYLOAD_SHA256, sha
        )
        // JVM payload legs — census/metadata level, honestly
        // named: the entries' PRESENCE in the shipped zip and
        // the release file's version string. No execution is
        // claimed; execution is the on-device self-test's
        // DEVICE PROOF.
        ZipFile(zipFile).use { zip ->
            val javaEntry = zip.getEntry("usr/lib/jvm/java-17-openjdk/bin/java")
            val javacEntry = zip.getEntry("usr/lib/jvm/java-17-openjdk/bin/javac")
            check(
                "payload.jvm-java-entry-present (usr/lib/jvm/java-17-openjdk/bin/java is an entry in the shipped payload zip)",
                javaEntry != null && javaEntry.size > 0
            )
            check(
                "payload.jvm-javac-entry-present (usr/lib/jvm/java-17-openjdk/bin/javac is an entry in the shipped payload zip)",
                javacEntry != null && javacEntry.size > 0
            )
            val releaseEntry = zip.getEntry("usr/lib/jvm/java-17-openjdk/release")
            val releaseText = releaseEntry?.let { e ->
                zip.getInputStream(e).readBytes().toString(Charsets.UTF_8)
            } ?: ""
            check(
                "payload.jvm-release-names-17.0.21.1 (the JVM's release file names JAVA_VERSION 17.0.21.1)",
                releaseText.contains("JAVA_VERSION=\"17.0.21.1\""), releaseText.lineSequence().firstOrNull { it.startsWith("JAVA_VERSION") } ?: "no release entry"
            )
            check(
                "payload.dedupe-index-present (dedupe.idx rides the payload; its grammar is pinned in the dedupe section)",
                zip.getEntry(c.DEDUPE_INDEX_NAME) != null
            )
            // vc124 §1.1 additions census (design §10 group 1).
            // Root absent entirely -> Track P has not assembled
            // the new payload yet: WAITING, not FAIL.
            val androidRoot = "usr/opt/android/"
            val hasAndroidRoot = zip.entries().toList().any { it.name.startsWith(androidRoot) }
            if (!hasAndroidRoot) {
                wait("payload.android-root (usr/opt/android additions census)", "Track P assembled payload")
            } else {
                for (e in listOf(
                    "usr/opt/android/bin/aapt2", "usr/opt/android/bin/aapt",
                    "usr/opt/android/bin/zipalign", "usr/opt/android/bin/adb",
                    "usr/opt/android/bin/fastboot", "usr/opt/android/lib/d8.jar",
                    "usr/opt/android/lib/apksigner.jar",
                    "usr/opt/android/lib/core-lambda-stubs.jar",
                    "usr/opt/android/platforms/android-34/android.jar",
                    "usr/opt/android/platforms/android-35/android.jar",
                    "usr/opt/android/kotlin/lib/kotlin-stdlib.jar"
                )) {
                    val entry = zip.getEntry(e)
                    check("payload.addition-present $e", entry != null && entry.size > 0, e)
                }
                val platforms = zip.entries().toList()
                    .map { it.name }
                    .filter { it.startsWith("usr/opt/android/platforms/") && it.endsWith("/android.jar") }
                // vc124 freeze correction (pre-freeze; fence sign-off:
                // OWNER ORDER 2026-11-20 08:10 EST — the ARM64 SDK
                // addition carries the API 35 platform alongside API
                // 34). The leg stays an EXACT-set assertion: the two
                // chartered platform jars and no others.
                check(
                    "payload.platforms-are-api34-and-api35 (exact set; owner-ordered SDK addition)",
                    platforms.sorted() == listOf(
                        "usr/opt/android/platforms/android-34/android.jar",
                        "usr/opt/android/platforms/android-35/android.jar"
                    ),
                    platforms.toString()
                )
                check(
                    "payload.no-keystore-entry (group 6 negative gate: no keystore asset ships in the payload)",
                    zip.entries().toList().none {
                        val n = it.name.lowercase()
                        n.endsWith(".keystore") || n.endsWith(".jks") || n.endsWith(".p12")
                    }
                )
            }
        }
    }

    // ---------- 13. READY gating on the doors ----------

    private fun gatingSection(args: Array<String>) {
        val root = treeRoot(args)
        if (root == null) {
            println("SKIP gating legs: production source tree not readable from the harness host")
            return
        }
        val doors = File(root, "project/src/com/nova/agent/NovaChatDoors.kt").readText()
        check(
            "gating.build-door-ready (phoneBuild refuses unless the ladder reads READY)",
            doors.split("state != NovaLinuxCore.BuilderState.READY").size - 1 >= 3,
            "ready-gates=${doors.split("state != NovaLinuxCore.BuilderState.READY").size - 1}"
        )
        check(
            "gating.all-doors-read-the-ladder (status/build/shell/term doors all read NovaLinux.currentState — no other engine state source remains)",
            doors.split("NovaLinux.currentState").size - 1 >= 4 &&
                !doors.contains("NovaTermuxBridge") && !doors.contains("NovaPermDoor")
        )
        check(
            "gating.setup-door-sendable-states (setup is sendable from READY / NO_ANSWER / NOT_SET_UP / SETUP_FAILED, via NovaLinux.submitSetup)",
            doors.contains("NovaLinux.submitSetup(ctx)") &&
                doors.contains("NovaLinuxCore.BuilderState.NOT_SET_UP") &&
                doors.contains("NovaLinuxCore.BuilderState.SETUP_FAILED")
        )
    }

    private val c = NovaLinuxCore
    private val paths = NovaLinuxCore.LinuxPaths(
        prefix = "/data/user/0/com.nova.agent/files/linux/usr",
        home = "/data/user/0/com.nova.agent/files/linux/home",
        jobs = "/data/user/0/com.nova.agent/files/linux/jobs",
        tmp = "/data/user/0/com.nova.agent/files/linux/tmp",
        exports = "/data/user/0/com.nova.agent/files/exports"
    )

    // ---------- 1. the environment contract ----------

    private fun envSection() {
        check("identity.app-package", c.APP_PACKAGE == "com.nova.agent")
        check("identity.baked-prefix", c.BAKED_PREFIX == "/data/data/com.termux/files/usr")
        // vc207 (RP-207-P1): the probe gains its third leg —
        // aapt2 under $APK_TOOLS_HOME answering a version
        // call — so a bitless opt/ tool fails the probe
        // instead of reading READY (the Linux repair).
        check("identity.probe-script", c.PROBE_SCRIPT == "echo nova-probe && python3 --version && \"${'$'}APK_TOOLS_HOME/bin/aapt2\" version")
        val env = c.envFor(paths.prefix, paths.home, paths.jobs, paths.tmp)
        // vc124 PRE-FREEZE expectation change (design §1.2 +
        // §10 group 4): envFor gains exactly ONE key -- a
        // tools-home variable naming $PREFIX/opt/android --
        // appended after the 15-key contract, whose order is
        // unchanged. Reason recorded in track-f REPORT.md.
        // The 16th key's NAME is Track I's to land; this pin
        // holds its value and position (the name is printed
        // as INFO and pinned by name in Vc124ApkFixture once
        // landed). 15 keys on the prepared base = WAITING.
        val legacy15 = listOf(
            "PREFIX", "HOME", "PATH", "JAVA_HOME", "LD_LIBRARY_PATH", "PYTHONHOME", "TMPDIR",
            "LANG", "SSL_CERT_FILE", "GIT_EXEC_PATH", "GIT_TEMPLATE_DIR",
            "C_INCLUDE_PATH", "CPLUS_INCLUDE_PATH", "LIBRARY_PATH", "NOVA_JOBS"
        )
        if (env.size == 15) {
            wait("env.key-set-and-order-16 (15->16 tools-home re-pin)", "Track I envFor tools-home key")
        } else {
            check(
                "env.key-set-and-order-16",
                env.size == 16 && env.keys.toList().subList(0, 15) == legacy15 &&
                    env.values.toList()[15] == "${paths.prefix}/opt/android",
                env.keys.toString()
            )
            println("INFO env.tools-home-key-name=${env.keys.toList()[15]}")
        }
        check("env.prefix", env["PREFIX"] == paths.prefix)
        check("env.home", env["HOME"] == paths.home)
        check("env.path", env["PATH"] == "${paths.prefix}/bin:${paths.prefix}/lib/jvm/java-17-openjdk/bin:/system/bin:${paths.prefix}/opt/android/bin", env["PATH"] ?: "")
        check("env.java-home", env["JAVA_HOME"] == "${paths.prefix}/lib/jvm/java-17-openjdk", env["JAVA_HOME"] ?: "")
        check("env.ld-library-path", env["LD_LIBRARY_PATH"] == "${paths.prefix}/lib")
        check("env.pythonhome", env["PYTHONHOME"] == paths.prefix)
        check("env.tmpdir", env["TMPDIR"] == paths.tmp)
        check("env.lang", env["LANG"] == "C.UTF-8")
        check("env.ssl-cert-file", env["SSL_CERT_FILE"] == "${paths.prefix}/etc/tls/cert.pem")
        check("env.git-exec-path", env["GIT_EXEC_PATH"] == "${paths.prefix}/libexec/git-core")
        check("env.git-template-dir", env["GIT_TEMPLATE_DIR"] == "${paths.prefix}/share/git-core/templates")
        check("env.c-include-path", env["C_INCLUDE_PATH"] == "${paths.prefix}/include")
        check("env.cplus-include-path", env["CPLUS_INCLUDE_PATH"] == "${paths.prefix}/include")
        check("env.library-path", env["LIBRARY_PATH"] == "${paths.prefix}/lib")
        check("env.nova-jobs", env["NOVA_JOBS"] == paths.jobs)
    }

    // ---------- 2. the setup (self-test) script ----------

    private fun setupSection() {
        val s = c.selfTestScript(paths)
        check("setup.witness-names", s.contains("nova-setup.log") && s.contains("nova-setup.status"))
        check("setup.running-first", s.contains("echo \"RUNNING \$(date +%s)\" > \"\$STATUS\"") &&
            s.contains("exec >>\"\$LOG\" 2>&1"))
        check("setup.probe-line", s.contains("\necho nova-probe\n"))
        check("setup.python-hard-gate", s.contains("python3 --version || {") &&
            s.contains("Nova: Python did not run — her Linux failed its self-test."))
        check(
            "setup.gate-before-success-done",
            s.indexOf("python3 --version") in 0 until s.indexOf("DONE exit=0") &&
                s.indexOf("DONE exit=1") in s.indexOf("python3 --version") until s.indexOf("DONE exit=0"),
            "py=${s.indexOf("python3 --version")} d1=${s.indexOf("DONE exit=1")} d0=${s.indexOf("DONE exit=0")}"
        )
        check("setup.toolchain-reports-only", s.contains("bash --version | head -n 1 || true") &&
            s.contains("git --version || true") && s.contains("node --version || true") &&
            s.contains("make --version | head -n 1 || true") && s.contains("clang --version | head -n 1 || true"))
        // The JVM leg (vc107 amendment): a SECOND hard gate.
        check("setup.jvm-leg-announced", s.contains("Nova JVM leg: checking java, javac and a compiled hello class"))
        check("setup.jvm-java-version-gate", s.contains("java -version || {") &&
            s.contains("JVM leg FAILED: no working java in her Linux"))
        check("setup.jvm-javac-compiles-hello", s.contains("NovaJvmHello.java") &&
            s.contains("javac -d \"\$JVM_DIR\" \"\$JVM_DIR/NovaJvmHello.java\"") &&
            s.contains("JVM leg FAILED: no working javac in her Linux"))
        check("setup.jvm-class-prints-marker", s.contains("java -cp \"\$JVM_DIR\" NovaJvmHello") &&
            s.contains("nova-jvm-ok") && s.contains("did not print its marker (nova-jvm-ok)"))
        check(
            "setup.jvm-gate-before-success-done (every JVM failure writes DONE exit=1 ahead of DONE exit=0 — DONE exit=0 requires BOTH gates)",
            s.indexOf("java -version") in 0 until s.indexOf("DONE exit=0") &&
                s.lastIndexOf("JVM leg FAILED") in s.indexOf("java -version") until s.indexOf("DONE exit=0") &&
                s.indexOf("Nova JVM leg: OK") in s.indexOf("java -version") until s.indexOf("DONE exit=0"),
            "java=${s.indexOf("java -version")} d0=${s.indexOf("DONE exit=0")}"
        )
        check("setup.ends-on-success", s.trimEnd().endsWith("exit 0"))
        // vc124 (design §5.2, R-5): the APK leg is the THIRD
        // hard gate -- after the JVM gate's OK line, before
        // the report-only tail. Absent on the prepared base =
        // WAITING on Track I, not a pass.
        if (!s.contains("Nova APK leg")) {
            wait("setup.apk-leg-third-hard-gate (gate order, failure shapes, TMPDIR throwaway key)", "Track I selfTestScript APK leg")
        } else {
            check(
                "setup.apk-gate-order (probe -> python -> JVM -> APK -> report tail)",
                s.indexOf("echo nova-probe") in 0 until s.indexOf("python3 --version") &&
                    s.indexOf("python3 --version") in 0 until s.indexOf("java -version") &&
                    s.indexOf("java -version") in 0 until s.indexOf("Nova APK leg") &&
                    s.indexOf("Nova APK leg: OK") in 0 until s.indexOf("bash --version | head -n 1"),
                "apk=${s.indexOf("Nova APK leg")} tail=${s.indexOf("bash --version | head -n 1")}"
            )
            val apkRegion = s.substring(s.indexOf("Nova APK leg"), s.indexOf("DONE exit=0"))
            check(
                "setup.apk-failures-write-done-exit1-before-success (every APK-leg failure shape gates)",
                apkRegion.contains("APK leg: FAILED") && apkRegion.contains("Nova APK leg: FAILED") && apkRegion.contains("DONE exit=1"),
                apkRegion.take(200)
            )
            check(
                "setup.apk-staging-is-tmpdir (hello-world staged fresh under TMPDIR)",
                s.contains("\$TMPDIR/nova-apk-selftest") || s.contains("TMPDIR}/nova-apk-selftest") || s.contains("/nova-apk-selftest"),
                ""
            )
            check(
                "setup.apk-no-persistent-key-path (throwaway TMPDIR key only, R-6: the leg never names the persistent signing home)",
                !s.contains(".nova-android"),
                ""
            )
            check(
                "setup.apk-ok-line-form (the JVM leg's grammar)",
                s.contains("Nova APK leg: OK (the packaging tools ran, a hello-world project packaged end to end, and the result verified as "),
                ""
            )
        }
    }

    // ---------- 3. the build script ----------

    private fun buildSection() {
        val s = c.buildScript("myapp", NovaLinuxCore.BuildType.DEBUG, "job-1", paths)
        check("build.witness-names", s.contains("nova-build-job-1.log") && s.contains("nova-build-job-1.status"))
        check("build.cd-quoted", s.contains("cd '/data/user/0/com.nova.agent/files/linux/home/myapp'") ||
            s.contains("cd 'myapp'"), s.lines().firstOrNull { it.trim().startsWith("cd ") } ?: "")
        // The glue resolves the project path before composing;
        // the core quotes whatever path it is handed, verbatim.
        val abs = c.buildScript("/data/user/0/com.nova.agent/files/linux/home/myapp", NovaLinuxCore.BuildType.DEBUG, "job-1", paths)
        check("build.cd-absolute-quoted", abs.contains("cd '/data/user/0/com.nova.agent/files/linux/home/myapp'"),
            abs.lines().firstOrNull { it.trim().startsWith("cd ") } ?: "")
        check("build.type-export-debug", abs.contains("export BUILD_TYPE=debug"))
        val rel = c.buildScript("/x/p", NovaLinuxCore.BuildType.RELEASE, "job-2", paths)
        check("build.type-export-release", rel.contains("export BUILD_TYPE=release") &&
            rel.contains("nova-build-job-2.log"))
        val iSh = abs.indexOf("if [ -f build.sh ]")
        val iMake = abs.indexOf("elif [ -f Makefile ]")
        // Cleanup Class 5 re-pin (owner order 2026-11-24): the
        // npm rung is CUT (Node ships bare; the leg could never
        // succeed). The order pins below assert the ladder
        // without it, and its absence is pinned outright.
        val iNpm = abs.indexOf("elif [ -f package.json ]")
        val iGradle = abs.indexOf("elif [ -f gradlew ]")
        check(
            "build.entry-order-buildsh-makefile-gradle (npm leg cut — cleanup Class 5, 2026-11-24)",
            iSh >= 0 && iMake > iSh && iGradle > iMake && iNpm < 0,
            "sh=$iSh make=$iMake npm=$iNpm gradle=$iGradle"
        )
        check("build.entry-commands", abs.contains("bash build.sh") &&
            abs.lines().any { it.trim() == "make" } && !abs.contains("npm run build"))
        // vc124 (design §5.1): the ladder gains the Android
        // rung between make and gradlew, and the single Gradle
        // refusal becomes three forms. Absent on the prepared
        // base = WAITING on Track I.
        val iApk = abs.indexOf("nova-apk.project")
        if (iApk < 0) {
            wait("build.android-rung-order + three refusal forms", "Track I buildScript Android rung")
        } else {
            check(
                "build.entry-order-buildsh-makefile-android-gradle (npm leg cut — cleanup Class 5, 2026-11-24)",
                iSh >= 0 && iMake > iSh && iApk > iMake && iGradle > iApk,
                "sh=$iSh make=$iMake apk=$iApk gradle=$iGradle"
            )
            check(
                "build.android-rung-needs-marker-and-manifest (marker without manifest, or manifest without marker, is not a rung hit)",
                abs.substring(iApk, minOf(iApk + 200, abs.length)).contains("AndroidManifest.xml") ||
                    abs.substring(maxOf(0, iApk - 200), iApk).contains("AndroidManifest.xml"),
                abs.substring(maxOf(0, iApk - 120), minOf(iApk + 120, abs.length))
            )
            check(
                "build.android-rung-calls-the-shipped-script (apk-build script under the tools home)",
                abs.contains("apk-build") && abs.contains("opt/android"),
                ""
            )
            check(
                "build.refusal-form1-out-of-scope-android (template of record, Track D (iv)1: the missing piece is named)",
                abs.contains("Nova: this Android project needs ") &&
                    abs.contains(", which her on-phone packaging does not carry — nothing was built."),
                ""
            )
            check(
                "build.refusal-form3-non-android-gradle-updated (tool list updated to the new truth; Gradle itself still refused)",
                abs.contains("Nova: this project builds with Gradle, and Gradle is not part of her Linux — nothing was built. Her Linux carries Python, Node, git, make and clang, and packages Android projects in the shapes her Linux document records; a project with a build.sh or a Makefile can be built here."),
                ""
            )
        }
        check(
            "build.no-entry-honest-line",
            abs.contains("Nova: no build entry was found in this project (no build.sh, no Makefile) — nothing was built.")
        )
        check("build.done-line", abs.contains("echo \"DONE exit=\$RC apk=\$APKNAME\" > \"\$STATUS\""))
        check("build.done-on-cd-failure", abs.indexOf("DONE exit=1") in 0 until abs.indexOf("if [ -f build.sh ]"))
        check("build.apk-to-exports", abs.contains("cp \"\$APK\" '${paths.exports}'/") &&
            abs.contains("APKNAME=\$(basename \"\$APK\")"))
        check("build.exit-rc", abs.trimEnd().endsWith("exit \$RC"))
        val quoted = c.buildScript("we'ird \$dir", NovaLinuxCore.BuildType.DEBUG, "j", paths)
        check("build.quote-escaped", quoted.contains("cd 'we'\\''ird \$dir'"),
            quoted.lines().firstOrNull { it.trim().startsWith("cd ") } ?: "")
        check("build.stem-sanitised", c.jobFileStem("a/b c:d") == "a_b_c_d" &&
            c.logFileName("a/b") == "nova-build-a_b.log" && c.statusFileName("a/b") == "nova-build-a_b.status")
    }

    // ---------- 4. the terminal script ----------

    private fun termSection() {
        check("term.log-name", c.termLogFileName("term-1") == "nova-term-term-1.log")
        check("term.status-name", c.termStatusFileName("term-1") == "nova-term-term-1.status")
        check("term.cwd-file-name", c.TERM_CWD_FILE == "nova-term-cwd.txt")
        val script = c.termScript("ls -la", paths.home, "term-1", paths)
        check("term.prelude-files", script.contains("nova-term-term-1.log") &&
            script.contains("nova-term-term-1.status") &&
            script.contains("echo \"RUNNING \$(date +%s)\" > \"\$STATUS\"") &&
            script.contains("exec >>\"\$LOG\" 2>&1"))
        check("term.prelude-env", script.contains("export LD_LIBRARY_PATH='${paths.prefix}/lib'") &&
            script.contains("export PYTHONHOME='${paths.prefix}'"), "")
        check("term.cd-quoted", script.contains("cd '${paths.home}'"),
            script.lines().firstOrNull { it.trim().startsWith("cd ") } ?: "")
        check("term.command-verbatim", script.lines().contains("ls -la") && script.contains("\nls -la\n"))
        val multi = c.termScript("echo one\necho two", paths.home, "term-2", paths)
        check("term.command-multiline-verbatim", multi.contains("\necho one\necho two\n"))
        check("term.rc-before-pwd", script.indexOf("RC=\$?") >= 0 &&
            script.indexOf("RC=\$?") < script.indexOf("pwd >"))
        check("term.cwd-file-into-jobs", script.contains("pwd > \"\$JOBS/nova-term-cwd.txt\""))
        check("term.done-line", script.contains("echo \"DONE exit=\$RC apk=\" > \"\$STATUS\""))
        check("term.done-on-cd-failure", script.indexOf("DONE exit=1") in 0 until script.indexOf("ls -la"))
        check("term.exit-rc", script.trimEnd().endsWith("exit \$RC"))
        val quoted = c.termScript("pwd", "we'ird \$dir", "term-3", paths)
        check("term.cd-quote-escaped", quoted.contains("cd 'we'\\''ird \$dir'"),
            quoted.lines().firstOrNull { it.trim().startsWith("cd ") } ?: "")
    }

    // ---------- 5. prefix adaptation ----------

    private fun adaptSection() {
        val her = paths.prefix
        val text = "#!${c.BAKED_PREFIX}/bin/sh\nexport LIB=${c.BAKED_PREFIX}/lib\n".toByteArray(Charsets.UTF_8)
        val adapted = c.adaptText(text, her)
        check("adapt.text-rewritten", adapted != null &&
            String(adapted, Charsets.UTF_8) == "#!$her/bin/sh\nexport LIB=$her/lib\n",
            adapted?.let { String(it, Charsets.UTF_8) } ?: "null")
        val binary = c.BAKED_PREFIX.toByteArray(Charsets.UTF_8) + byteArrayOf(0, 1, 2)
        check("adapt.binary-with-nul-untouched", c.adaptText(binary, her) == null &&
            !c.isTextContent(binary))
        val plain = "echo hello, no baked path here\n".toByteArray(Charsets.UTF_8)
        check("adapt.text-without-prefix-untouched", c.adaptText(plain, her) == null &&
            c.isTextContent(plain))
        check("adapt.empty-untouched", c.adaptText(ByteArray(0), her) == null)
    }

    // ---------- 6. status grammar + classification ----------

    private fun statusSection() {
        val now = 1_763_000_000_000L
        val running = c.parseStatusFile("RUNNING 1763000000\n")
        check("status.running", running != null && running.running && running.startedAtMs == 1_763_000_000_000L, running.toString())
        val done = c.parseStatusFile("DONE exit=0 apk=app-debug.apk")
        check("status.done-ok", done != null && !done.running && done.exitCode == 0 && done.apkName == "app-debug.apk")
        val doneFail = c.parseStatusFile("DONE exit=1 apk=")
        check("status.done-fail", doneFail != null && doneFail.exitCode == 1 && doneFail.apkName.isEmpty())
        check("status.garbage-null", c.parseStatusFile("hello world") == null &&
            c.parseStatusFile("") == null && c.parseStatusFile(null) == null &&
            c.parseStatusFile("DONE apk=x") == null)

        val log = "...\n* What went wrong:\nExecution failed for task ':app:mergeDebugResources'.\n> A failure occurred\n"
        val tail = c.logTail(log)
        check("status.headline-logs-own-words", c.failureHeadline(tail) ==
            "Execution failed for task ':app:mergeDebugResources'.", c.failureHeadline(tail))

        // classifyJob, in the shipped trust order.
        val okOutcome = c.classifyJob(null, done, "", now - 1000, null, now)
        check("job.done-ok", okOutcome.state == NovaLinuxCore.BuilderState.BUILD_OK && okOutcome.apkName == "app-debug.apk")
        val failOutcome = c.classifyJob(null, doneFail, tail, now - 1000, null, now)
        check("job.done-fail-headline", failOutcome.state == NovaLinuxCore.BuilderState.BUILD_FAILED &&
            failOutcome.detail == "Execution failed for task ':app:mergeDebugResources'.", failOutcome.detail)
        val errResult = NovaLinuxCore.LinuxResult(true, "", "", null, "bash is missing from her Linux")
        val errOutcome = c.classifyJob(errResult, running, "", now - 1000, now - 1000, now)
        check("job.exec-error-verbatim", errOutcome.state == NovaLinuxCore.BuilderState.BUILD_FAILED &&
            errOutcome.detail == "bash is missing from her Linux", errOutcome.detail)
        val building = c.classifyJob(null, running, "", now - 60_000, now - 60_000, now)
        check("job.building-fresh", building.state == NovaLinuxCore.BuilderState.BUILDING)
        val oldRunning = c.parseStatusFile("RUNNING 1762999000")
        check("status.old-running-parsed", oldRunning != null && oldRunning.startedAtMs == now - 1_000_000L)
        val killed = c.classifyJob(null, oldRunning, "", now - 60_000, now - c.STALE_AFTER_MS - 1, now)
        check("job.killed-stale-and-silent", killed.state == NovaLinuxCore.BuilderState.BUILD_KILLED, killed.state.name)
        val stillBuilding = c.classifyJob(null, oldRunning, "", now - 60_000, now - 5_000, now)
        check("job.stale-status-but-log-alive", stillBuilding.state == NovaLinuxCore.BuilderState.BUILDING)
        val noWitness = c.classifyJob(null, null, "", now - c.STALE_AFTER_MS - 1, null, now)
        check("job.killed-no-witness", noWitness.state == NovaLinuxCore.BuilderState.BUILD_KILLED)
        // The BUILD_EMPTY rule as shipped (vc92 Lane B2, audit
        // E-6, carried): a recorded bare exit 0 with NO DONE
        // line behind it and no APK name is an empty result —
        // never BUILD_OK.
        val bareOk = NovaLinuxCore.LinuxResult(true, "", "", 0, "")
        val emptyOutcome = c.classifyJob(bareOk, null, "", now, null, now)
        check("job.bare-exit0-is-build-empty", emptyOutcome.state == NovaLinuxCore.BuilderState.BUILD_EMPTY &&
            emptyOutcome.state != NovaLinuxCore.BuilderState.BUILD_OK && emptyOutcome.apkName == "" &&
            emptyOutcome.detail.contains("no DONE line and no APK name"), emptyOutcome.toString())
        val bareFail = NovaLinuxCore.LinuxResult(true, "", "", 3, "")
        check("job.bare-exit3-is-build-failed",
            c.classifyJob(bareFail, null, "", now, null, now).state == NovaLinuxCore.BuilderState.BUILD_FAILED)

        // classifyTerm, the sibling table.
        val doneOkT = c.parseStatusFile("DONE exit=0 apk=")
        val doneFailT = c.parseStatusFile("DONE exit=3 apk=")
        val tOk = c.classifyTerm(status = doneOkT, result = null, tail = "",
            jobStartedAtMs = now - 1000, logModifiedMs = null, nowMs = now)
        check("termclassify.done-ok", tOk.state == NovaLinuxCore.TermState.OK && tOk.exitCode == 0, tOk.toString())
        val tFail = c.classifyTerm(status = doneFailT, result = null, tail = tail,
            jobStartedAtMs = now - 1000, logModifiedMs = null, nowMs = now)
        check("termclassify.done-fail-headline", tFail.state == NovaLinuxCore.TermState.FAILED && tFail.exitCode == 3 &&
            tFail.detail == "Execution failed for task ':app:mergeDebugResources'.", tFail.detail)
        val tErr = c.classifyTerm(status = running, result = errResult, tail = "",
            jobStartedAtMs = now - 1000, logModifiedMs = now - 1000, nowMs = now)
        check("termclassify.exec-error-verbatim", tErr.state == NovaLinuxCore.TermState.FAILED &&
            tErr.detail == "bash is missing from her Linux", tErr.detail)
        val tBareOk = c.classifyTerm(status = null, result = bareOk, tail = "",
            jobStartedAtMs = now - 1000, logModifiedMs = null, nowMs = now)
        check("termclassify.bare-exit0-is-ok", tBareOk.state == NovaLinuxCore.TermState.OK && tBareOk.exitCode == 0)
        val tFresh = c.classifyTerm(status = running, result = null, tail = "",
            jobStartedAtMs = now - 60_000, logModifiedMs = now - 60_000, nowMs = now)
        check("termclassify.running-fresh", tFresh.state == NovaLinuxCore.TermState.RUNNING)
        val tKilled = c.classifyTerm(status = oldRunning, result = null, tail = "",
            jobStartedAtMs = now - 60_000, logModifiedMs = now - c.STALE_AFTER_MS - 1, nowMs = now)
        check("termclassify.killed-stale-and-silent", tKilled.state == NovaLinuxCore.TermState.KILLED &&
            tKilled.detail.contains("mid-command"), tKilled.toString())
        val tAlive = c.classifyTerm(status = oldRunning, result = null, tail = "",
            jobStartedAtMs = now - 60_000, logModifiedMs = now - 5_000, nowMs = now)
        check("termclassify.stale-status-but-log-alive", tAlive.state == NovaLinuxCore.TermState.RUNNING)
    }

    // ---------- 7. probe: due table + readiness ladder ----------

    private fun probeSection() {
        val now = 1_763_000_000_000L
        check(
            "probe.due-table",
            c.probeDue(0L, 0L, now) &&
                !c.probeDue(now, 0L, now) &&
                !c.probeDue(0L, now, now) &&
                !c.probeDue(now - 10_000L, 0L, now) &&
                c.probeDue(now - 16_000L, now - 16_000L, now) &&
                !c.probeDue(now - 16_000L, now - 16_000L, now, timeoutMs = 60_000L)
        )
        val okProbe = NovaLinuxCore.LinuxResult(true, "nova-probe\nPython 3.14.10\n", "", 0, "")
        val badProbe = NovaLinuxCore.LinuxResult(true, "", "", 1, "")
        check("probe.not-set-up", c.probeState(false, false, false, null, false) ==
            NovaLinuxCore.BuilderState.NOT_SET_UP)
        check("probe.setting-up", c.probeState(false, true, false, null, false) ==
            NovaLinuxCore.BuilderState.SETTING_UP)
        check("probe.setup-failed-flag", c.probeState(true, false, true, okProbe, false) ==
            NovaLinuxCore.BuilderState.SETUP_FAILED)
        check("probe.ready", c.probeState(true, false, false, okProbe, false) ==
            NovaLinuxCore.BuilderState.READY)
        check("probe.failed-probe-is-setup-failed", c.probeState(true, false, false, badProbe, false) ==
            NovaLinuxCore.BuilderState.SETUP_FAILED)
        check("probe.no-answer", c.probeState(true, false, false, null, true) ==
            NovaLinuxCore.BuilderState.NO_ANSWER)
    }

    // ---------- 8. userText: the ten states, exact ----------

    private fun textSection() {
        check("text.state-count", NovaLinuxCore.BuilderState.values().size == 10,
            NovaLinuxCore.BuilderState.values().joinToString())
        check("text.not-set-up", c.userText(NovaLinuxCore.BuilderState.NOT_SET_UP) == "Her Linux isn't set up yet")
        check("text.setting-up", c.userText(NovaLinuxCore.BuilderState.SETTING_UP) == "Her Linux is setting up…")
        check("text.setup-failed", c.userText(NovaLinuxCore.BuilderState.SETUP_FAILED) == "Her Linux didn't pass its self-test")
        check("text.no-answer", c.userText(NovaLinuxCore.BuilderState.NO_ANSWER) == "Her Linux hasn't answered yet")
        check("text.ready", c.userText(NovaLinuxCore.BuilderState.READY) == "Ready")
        check("text.building", c.userText(NovaLinuxCore.BuilderState.BUILDING) == "Building…")
        check("text.build-ok", c.userText(NovaLinuxCore.BuilderState.BUILD_OK) == "Build finished")
        check("text.build-failed", c.userText(NovaLinuxCore.BuilderState.BUILD_FAILED) == "Build didn't finish")
        check("text.build-killed", c.userText(NovaLinuxCore.BuilderState.BUILD_KILLED) == "The build was stopped by the phone")
        check("text.build-empty", c.userText(NovaLinuxCore.BuilderState.BUILD_EMPTY) == "Build ended with no result")
    }

    // ---------- 9. prompt + cwd file ----------

    private fun promptSection() {
        val home = paths.home
        check("prompt.home", c.promptFor(home, home) == "phone ›")
        check("prompt.home-trailing-slash", c.promptFor("$home/", home) == "phone ›")
        check("prompt.home-arg-trailing-slash", c.promptFor(home, "$home/") == "phone ›")
        check("prompt.subdir", c.promptFor("$home/projects", home) == "phone projects ›")
        check("prompt.subdir-trailing-slash", c.promptFor("$home/projects/", home) == "phone projects ›")
        check("prompt.deep-last-segment", c.promptFor("/sdcard/Download/nova", home) == "phone nova ›")
        check("cwd.absolute", c.parseCwdFile("$home\n") == home)
        check("cwd.first-nonblank", c.parseCwdFile("\n\n$home/projects\n") == "$home/projects")
        check("cwd.home-relative-null", c.parseCwdFile("home/projects") == null &&
            c.parseCwdFile("storage/downloads") == null)
        check("cwd.garbage-null", c.parseCwdFile("hello world") == null &&
            c.parseCwdFile("") == null && c.parseCwdFile(null) == null &&
            c.parseCwdFile("\n\n") == null)
    }

    // ---------- 10. the dedupe index ----------

    private fun dedupeSection() {
        check("dedupe.index-name", c.DEDUPE_INDEX_NAME == "dedupe.idx")
        val valid = "# payload dedupe\t2\nusr/bin/foo\tusr/bin/bar\nusr/lib/libx.so.1\tusr/lib/libx.so\n"
        val pairs = c.parseDedupeIndex(valid)
        check("dedupe.valid-pairs", pairs == listOf(
            "usr/bin/foo" to "usr/bin/bar",
            "usr/lib/libx.so.1" to "usr/lib/libx.so"
        ), pairs.toString())
        check("dedupe.ok-no-error", c.dedupeIndexError(valid, pairs.size) == "")
        check("dedupe.empty-text-parses-empty", c.parseDedupeIndex("").isEmpty() &&
            c.parseDedupeIndex("# only a header\t0\n").isEmpty())
        check("dedupe.malformed-line-fails-whole-parse",
            c.parseDedupeIndex("usr/bin/foo usr/bin/bar\n").isEmpty() &&
                c.parseDedupeIndex("usr/bin/foo\tusr/bin/bar\nnot-a-pair\n").isEmpty())
        check("dedupe.escaping-path-fails-whole-parse",
            c.parseDedupeIndex("usr/bin/../../etc/passwd\tusr/bin/bar\n").isEmpty() &&
                c.parseDedupeIndex("usr/bin/foo\t../outside\n").isEmpty() &&
                c.parseDedupeIndex("/abs/path\tusr/bin/bar\n").isEmpty())
        check("dedupe.count-mismatch-named",
            c.dedupeIndexError("# payload dedupe\t3\nusr/bin/foo\tusr/bin/bar\n", 1) ==
                "the dedupe index declares 3 duplicates but parses to 1")
        check("dedupe.missing-header-named",
            c.dedupeIndexError("usr/bin/foo\tusr/bin/bar\n", 1) == "the dedupe index carries no header")
        check("dedupe.header-without-count-named",
            c.dedupeIndexError("# payload dedupe\nusr/bin/foo\tusr/bin/bar\n", 1) ==
                "the dedupe index header carries no count")
        check("path.safe-table",
            c.isSafePayloadPath("usr/bin/bash") && c.isSafePayloadPath("usr/lib/libx.so.1") &&
                !c.isSafePayloadPath("") && !c.isSafePayloadPath("/usr/bin/bash") &&
                !c.isSafePayloadPath("bin/bash") && !c.isSafePayloadPath("usr") &&
                !c.isSafePayloadPath("usr/../etc/passwd") && !c.isSafePayloadPath("usr/./bin") &&
                !c.isSafePayloadPath("usr//bin") && !c.isSafePayloadPath("usr/bin\\bash"))
        check("quote.shell-quote", c.shellQuote("we'ird \$dir") == "'we'\\''ird \$dir'" &&
            c.shellQuote("plain") == "'plain'")
    }
}
