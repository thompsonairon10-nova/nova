package com.nova.agent

import java.io.File
import java.util.zip.ZipFile

/**
 * Vc124ApkFixture — host proof for vc124 (direct on-phone APK
 * packaging), design INSPECTION-AND-DESIGN §10 groups 1
 * (version evidence + Door 2 intake), 2 (scaffold census),
 * 5 (SHELL_DESC budget re-measure), 6 (signing gates),
 * 7 (landing pins) and 8 (per-tool run proofs — declared
 * NOT-RUN here; they execute in track-f/harness, never in
 * this fixture, and a NOT-RUN is never a pass).
 *
 * Companion to the vc124-amended Vc107LinuxFixture, which
 * carries groups 1 (census + pins), 2 (ladder order + the
 * three refusal forms), 3 (self-test gate order + TMPDIR
 * throwaway-key pin) and 4 (env 15->16 re-pin).
 *
 * Honesty rules, same as the lane's: a subject that has not
 * landed yet (Track P payload/script, Track I integration,
 * Track DOC surfaces) prints WAITING with the dependency
 * named and counts against the exit code. Nothing here
 * passes by absence.
 *
 * Usage: Vc124ApkFixture [section] [treeRoot] [extra...]
 * Sections: evidence | scaffold | budget | signing |
 * landing | identity | tools | all (default).
 * Extra args: a .zip file overrides the payload asset; a
 * Nova .apk file feeds the signing negative gate; a
 * directory (or INTAKE file) feeds the intake-records leg.
 *
 * Amendments after Track P/I landed (PRE-FREEZE,
 * 2026-11-20; reasons in track-f/REPORT.md addendum):
 *  - intake records are read in Track P's landed form
 *    (PATCHES.md + the intake JSON records + PAYLOAD-PINS.md), not a
 *    hypothetical INTAKE.md;
 *  - the scaffold census ALSO reads the templates inside
 *    the payload zip (Track I cross-check §3.2/§3.3(a):
 *    the templates ship in the payload, where a tree walk
 *    cannot see them);
 *  - RULING-hfix pin resolutions (coordinator, 2026-11-20;
 *    Track H's script FINAL, sha256 43824dcc…, 16,054 B):
 *    the signing pins check the final script's actual
 *    equivalent forms — constructed signing paths +
 *    APK_SIGNING_DIR, `:file` password references — and
 *    the no-own-package pin pins the G-2 GUARD's presence
 *    (com.nova.agent hard refusal + com.nova.built.* gate
 *    at step 0), not the string's absence; the scaffold
 *    census pins templates via the payload-zip census.
 *  - the self-test/rung script-identity pin (Track I
 *    §3.3(c)) and the landing seam VALUE pins (Track I
 *    §3.3(b)) are adopted; the seam pins run reflectively
 *    so this fixture still compiles against an unpatched
 *    base (absent seam = WAITING, never a compile break).
 */
object Vc124ApkFixture {
    private var failures = 0
    private var passes = 0
    private var waiting = 0
    private var notrun = 0

    private fun check(name: String, ok: Boolean, detail: Any? = "") {
        if (ok) { passes++; println("PASS $name") }
        else { failures++; println("FAIL $name $detail") }
    }

    private fun wait(name: String, dependency: String) {
        waiting++; println("WAITING $name dependency=$dependency")
    }

    private fun notRun(name: String, harness: String) {
        notrun++; println("NOTRUN $name harness=$harness")
    }

    private fun finish(section: String) {
        println("VC124-APK[$section]: $passes passed, $failures failed, $waiting waiting, $notrun not-run")
        if (failures > 0 || waiting > 0 || notrun > 0) kotlin.system.exitProcess(1)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val section = if (args.isNotEmpty() && !File(args[0]).exists()) args[0] else "all"
        val rest = if (section == "all" && args.isNotEmpty() && File(args[0]).exists()) args else args.drop(1).toTypedArray()
        val tree = rest.firstOrNull { File(it, "project/src/com/nova/agent/NovaLinux.kt").isFile }?.let { File(it) }
            ?: rest.firstOrNull { File(it).isDirectory }?.let { File(it) }
        val payloadZip = rest.firstOrNull { it.endsWith(".zip") }?.let { File(it) }
            ?: tree?.let { File(it, "project/assets/linux-payload.zip") }
        val novaApk = rest.firstOrNull { it.endsWith(".apk") }?.let { File(it) }
        val scriptFile = rest.firstOrNull { it.endsWith(".sh") }?.let { File(it) }
        // Intake records in Track P's landed form: a worker
        // directory carrying PATCHES.md + intake/*.json +
        // PAYLOAD-PINS.md (or a single INTAKE-named file).
        val intake = rest.firstOrNull {
            File(it, "PATCHES.md").isFile || File(it, "intake/artefact-verify.json").isFile ||
                File(it).name.contains("INTAKE", ignoreCase = true)
        }?.let { arg ->
            val f = File(arg)
            when {
                f.isFile -> f
                File(f, "PATCHES.md").isFile -> f // directory: read in intakeText()
                else -> File(f, "INTAKE.md")
            }
        }
        when (section) {
            "evidence" -> { evidenceSection(payloadZip, intake); finish(section) }
            "scaffold" -> { scaffoldSection(tree, payloadZip); finish(section) }
            "budget" -> { budgetSection(); finish(section) }
            "signing" -> { signingSection(tree, payloadZip, novaApk, scriptFile); finish(section) }
            "landing" -> { landingSection(tree); finish(section) }
            "identity" -> { identitySection(); finish(section) }
            "tools" -> { toolsSection(); finish(section) }
            else -> {
                evidenceSection(payloadZip, intake); scaffoldSection(tree, payloadZip)
                budgetSection(); signingSection(tree, payloadZip, novaApk, scriptFile)
                landingSection(tree); identitySection(); toolsSection()
                finish("all")
            }
        }
    }

    // ---------- group 1: version evidence from the files themselves ----------

    private fun zipBytes(zip: ZipFile, name: String): ByteArray? =
        zip.getEntry(name)?.let { e -> zip.getInputStream(e).readBytes() }

    private fun elfAarch64(bytes: ByteArray?): Boolean {
        if (bytes == null || bytes.size < 20) return false
        return bytes[0] == 0x7f.toByte() && bytes[1] == 'E'.code.toByte() &&
            bytes[2] == 'L'.code.toByte() && bytes[3] == 'F'.code.toByte() &&
            (bytes[18].toInt() and 0xff) == 0xb7 && bytes[19] == 0.toByte()
    }

    private fun firstClassMajor(jarBytes: ByteArray?, tmp: File): Int {
        if (jarBytes == null) return -1
        val f = File(tmp, "jar-${jarBytes.size}.bin"); f.writeBytes(jarBytes)
        ZipFile(f).use { z ->
            val e = z.entries().toList().firstOrNull { it.name.endsWith(".class") } ?: return -1
            val b = z.getInputStream(e).readBytes()
            if (b.size < 8) return -1
            return ((b[6].toInt() and 0xff) shl 8) or (b[7].toInt() and 0xff)
        }
    }

    private fun evidenceSection(payloadZip: File?, intake: File?) {
        if (payloadZip == null || !payloadZip.isFile) {
            wait("evidence.payload-zip-readable", "Track P assembled payload (no payload zip located)")
            return
        }
        ZipFile(payloadZip).use { zip ->
            val names = zip.entries().toList().map { it.name }
            if (names.none { it.startsWith("usr/opt/android/") }) {
                wait("evidence.additions-version-evidence (aapt2/aapt/zipalign ELF, d8/apksigner bytecode, android.jar, kotlinc 2.2.21)", "Track P assembled payload")
            } else {
                check("evidence.aapt2-elf-aarch64", elfAarch64(zipBytes(zip, "usr/opt/android/bin/aapt2")))
                check("evidence.aapt-elf-aarch64", elfAarch64(zipBytes(zip, "usr/opt/android/bin/aapt")))
                check("evidence.zipalign-elf-aarch64 (build-tools 37.0.0 — owner-ordered SDK addition, 2026-11-20)", elfAarch64(zipBytes(zip, "usr/opt/android/bin/zipalign")))
                val tmp = File(System.getProperty("java.io.tmpdir"))
                check(
                    "evidence.d8-bytecode-major-55 (Java 11 — the JDK-17 fit proof of record, R-2)",
                    firstClassMajor(zipBytes(zip, "usr/opt/android/lib/d8.jar"), tmp) == 55,
                    ""
                )
                check(
                    "evidence.apksigner-bytecode-major-52 (Java 8 — R-2)",
                    firstClassMajor(zipBytes(zip, "usr/opt/android/lib/apksigner.jar"), tmp) == 52,
                    ""
                )
                val aj = zipBytes(zip, "usr/opt/android/platforms/android-34/android.jar")
                check("evidence.androidjar-present", aj != null && aj.isNotEmpty())
                if (aj != null) {
                    val f = File(tmp, "android-jar.bin"); f.writeBytes(aj)
                    ZipFile(f).use { az ->
                        check(
                            "evidence.androidjar-is-api34-platform (carries android/app/Activity.class)",
                            az.getEntry("android/app/Activity.class") != null
                        )
                    }
                }
                // kotlinc 2.2.21 evidence: the stdlib jar's
                // pinned size (1,761,445 B, design §1.1) or a
                // version string in the distribution's own
                // manifest / build record.
                val stdlib = zip.getEntry("usr/opt/android/kotlin/lib/kotlin-stdlib.jar")
                val manifest = zipBytes(zip, "usr/opt/android/kotlin/lib/kotlin-stdlib.jar")
                    ?.let { b ->
                        val f = File(tmp, "stdlib.bin"); f.writeBytes(b)
                        ZipFile(f).use { sz -> zipBytes(sz, "META-INF/MANIFEST.MF")?.toString(Charsets.UTF_8) }
                    } ?: ""
                val buildTxt = zipBytes(zip, "usr/opt/android/kotlin/build.txt")?.toString(Charsets.UTF_8) ?: ""
                check(
                    "evidence.kotlinc-2.2.21 (stdlib size pin 1761445 or the distribution's own version record)",
                    (stdlib != null && stdlib.size == 1_761_445L) || manifest.contains("2.2.21") || buildTxt.contains("2.2.21"),
                    "stdlibSize=${stdlib?.size} manifest=${manifest.take(80)} buildTxt=${buildTxt.take(80)}"
                )
            }
        }
        // Door 2 intake records (P-3): each loose-file member
        // named with its pre-copy SHA-256.
        val intakeText = if (intake == null) "" else intakeText(intake)
        if (intakeText.isEmpty()) {
            wait("evidence.door2-intake-records (d8.jar, apksigner.jar, android.jar, Kotlin zip — source, version, licence, pre-copy SHA-256)", "Track P intake records")
        } else {
            val text = intakeText
            val shaCount = Regex("[0-9a-f]{64}").findAll(text).count()
            check(
                "evidence.door2-intake-records (every Door 2 member named, >=4 distinct pre-copy SHA-256 values)",
                listOf("d8.jar", "apksigner.jar", "android.jar", "kotlin").all { text.contains(it, ignoreCase = true) } && shaCount >= 4,
                "sha256count=$shaCount"
            )
            check(
                "evidence.intake-licences-named (Apache-2.0 for the jars/kotlinc; SDK licence for android.jar, P-2)",
                text.contains("Apache", ignoreCase = true) && text.contains("SDK", ignoreCase = true),
                ""
            )
        }
    }

    /** Intake records in Track P's landed form: PATCHES.md,
     *  PAYLOAD-PINS.md and the intake JSON records under one
     *  directory, or a single file. Bounded reads. */
    private fun intakeText(intake: File): String {
        if (intake.isFile) return intake.readTextSafe()
        val sb = StringBuilder()
        for (name in listOf("PATCHES.md", "PAYLOAD-PINS.md", "REPORT.md")) {
            val f = File(intake, name)
            if (f.isFile) sb.append(f.readTextSafe()).append('\n')
        }
        val dir = File(intake, "intake")
        if (dir.isDirectory) {
            dir.listFiles()?.filter { it.extension == "json" }?.sortedBy { it.name }?.forEach {
                sb.append(it.readTextSafe()).append('\n')
            }
        }
        return sb.toString()
    }

    private fun File.readTextSafe(): String =
        try { readText(Charsets.UTF_8) } catch (e: Exception) { "" }

    // ---------- group 2: scaffold census (the dead-rung trap) ----------

    private fun scaffoldSection(tree: File?, payloadZip: File?) {
        // Zip census first (Track I §3.3(a)): the templates
        // ship INSIDE the payload at usr/opt/android/templates.
        if (payloadZip != null && payloadZip.isFile) {
            ZipFile(payloadZip).use { zip ->
                val names = zip.entries().toList().map { it.name }
                if (names.none { it.startsWith("usr/opt/android/templates/") }) {
                    wait("scaffold.zip-census (templates inside the payload zip)", "integration assembly — Track P assembles Track I prepared/payload entries (apk-build.sh + templates) into the final zip")
                } else {
                    check(
                        "scaffold.zip-templates-no-higher-rung-entry (no build.sh / Makefile / package.json under the templates)",
                        names.none {
                            it.startsWith("usr/opt/android/templates/") &&
                                (it.endsWith("/build.sh") || it.endsWith("/Makefile") ||
                                    it.endsWith("/makefile") || it.endsWith("/package.json"))
                        }
                    )
                    for (tpl in listOf("hello-world", "kotlin-xml", "java-xml")) {
                        check(
                            "scaffold.zip-template-$tpl-carries-both-rung-legs",
                            zip.getEntry("usr/opt/android/templates/$tpl/nova-apk.project") != null &&
                                zip.getEntry("usr/opt/android/templates/$tpl/AndroidManifest.xml") != null
                        )
                        val marker = zipBytes(zip, "usr/opt/android/templates/$tpl/nova-apk.project")?.toString(Charsets.UTF_8) ?: ""
                        check(
                            "scaffold.zip-template-$tpl-namespace (marker declares a com.nova.built.* package)",
                            marker.contains("com.nova.built."), marker.take(120)
                        )
                    }
                }
            }
        }
        if (tree == null) { wait("scaffold.tree-census", "tree root not located"); return }
        val assets = File(tree, "project/assets")
        val markers = ArrayList<File>()
        assets.walkTopDown().forEach { if (it.isFile && it.name == "nova-apk.project") markers.add(it) }
        if (markers.isEmpty()) {
            println("INFO scaffold.tree-census: no tree-asset templates (of record: templates ship in the payload — the zip census above is the gate)")
            return
        }
        for (m in markers) {
            val dir = m.parentFile
            check("scaffold.${dir.name}-has-manifest", File(dir, "AndroidManifest.xml").isFile)
            check(
                "scaffold.${dir.name}-no-higher-rung-entry (no build.sh / Makefile / package.json — the dead-rung trap, design §5.1)",
                !File(dir, "build.sh").exists() && !File(dir, "Makefile").exists() && !File(dir, "package.json").exists()
            )
            check(
                "scaffold.${dir.name}-namespace (marker declares a com.nova.built.* package, design §4)",
                m.readText().contains("com.nova.built."),
                m.readText().take(120)
            )
        }
    }

    // ---------- group 5: SHELL_DESC budget re-measure ----------

    private fun budgetSection() {
        val desc = NovaChatDoors.SHELL_DESC
        println("INFO shell-desc-chars=${desc.length}")
        // Expectation note (PRE-FREEZE, recorded in track-f
        // REPORT.md): design §10 names a 14,000-char budget,
        // but the base of record (vc118-A) re-derived
        // TOOLS_BUDGET_CHARS to 17,500 pre-freeze on its own
        // measurement (Vc108ToolLoadingFixture V7). vc124
        // therefore pins against the base constant, not the
        // superseded 14,000 figure — the Android-packaging
        // truth in SHELL_DESC is the non-negotiable part.
        // Re-derived 2026-11-21 under parent sign-off (FREEZE-REPORT-VC127.md,
        // "PARENT SIGN-OFF — vc124-apk-check budget pin"): the merged tree
        // ships vc133's measured 20,850, not the vc118-A base's 17,500.
        // Re-derived again at the vc118-B freeze (pre-freeze, this
        // freeze): the constant is re-derived on the all-connected
        // maximum the connector set creates — measured WORKING
        // 41,433 by Vc108ToolLoadingFixture, budget 41,700 by the
        // vc129 rule; the pin follows the base constant, as its
        // own note above prescribes.
        // PHONE HANDS re-pin (2026-11-21, pre-freeze): the
        // constant is re-derived on this build's measured
        // all-connected WORKING maximum 44,508 (phone_hands +
        // phone_settings on the chat seats) by the vc129
        // rule — budget 44,750; the pin follows the base
        // constant, as its own note above prescribes.
        check(
            // CHAT-RENDER FREEZE RE-PIN (2026-11-22, pre-freeze): re-derived again on this freeze's all-connected maximum — measured WORKING 41,828 by Vc108ToolLoadingFixture (the TURN GATE's mandated sentence in device_files's description), budget 42,100 by the vc129 rule; the pin follows the base constant, as its own note above prescribes.
            // PHONE HANDS FREEZE RE-PIN (2026-11-22, pre-freeze): re-derived again on this freeze's all-connected maximum — phone_hands joins PLANNING/WORKING/PHONE/VOICE and phone_settings joins PLANNING/WORKING on the chat-render base; budget 45,050 by the vc129 rule on Vc108ToolLoadingFixture's measured readout at this freeze (all-connected WORKING 44,817); the pin follows the base constant, as its own note above prescribes.
            // SELF-VIEW FREEZE RE-PIN (2026-11-23, pre-freeze): re-derived again on this freeze's all-connected maximum — self_view joins TOOL_CORE, the core set every seat carries; budget 47,250 by the vc129 rule on Vc108ToolLoadingFixture's measured readout at this freeze (all-connected WORKING 47,013); the pin follows the base constant, as its own note above prescribes.
            // CLI-ANYTHING FREEZE RE-PIN (2026-11-23, pre-freeze): re-derived again on this freeze's all-connected maximum — cli_hub joins TOOL_CORE, the core set every seat carries; budget 48,400 by the vc129 rule on Vc108ToolLoadingFixture's measured readout at this freeze (all-connected WORKING 48,140); the pin follows the base constant, as its own note above prescribes.
            // SNAGA FREEZE RE-PIN (2026-11-23, pre-freeze): re-derived again on this freeze's all-connected maximum — snaga_bridge joins TOOL_CORE, the core set every seat carries; budget 50,850 by the vc129 rule on Vc108ToolLoadingFixture's measured readout at this freeze (all-connected WORKING 50,613); the pin follows the base constant, as its own note above prescribes.
            "budget.constant-is-the-base-re-derived-84050 (vc218 re-pin — §ENGINE-WIRING: the constant is re-derived by the vc129 rule on the measured all-connected WORKING maximum 83,798 -> 84,050; the engines door joins the roster + the deciding seats; the vc211 figure 82,950 superseded)",
            NovaBrains.TOOLS_BUDGET_CHARS == 84_050, NovaBrains.TOOLS_BUDGET_CHARS.toString()
        )
        if (desc.contains("Android SDK are not bundled") || desc.contains("Gradle Android builds cannot run here")) {
            wait("budget.shell-desc-new-truth (T-1 replacement text)", "Track I/DOC T-1 SHELL_DESC rewrite")
        } else {
            check(
                "budget.shell-desc-new-truth (Android packaging tools stated as bundled; the old false clause is gone)",
                desc.contains("Android") && desc.contains("packag", ignoreCase = true) &&
                    !desc.contains("Android SDK are not bundled") && !desc.contains("cannot run here"),
                desc.take(160)
            )
            check(
                "budget.shell-desc-gradle-still-honest (Gradle itself is still not bundled — T-1 keeps that truth)",
                desc.contains("Gradle") && (desc.contains("Gradle itself is still not") || desc.contains("Gradle is still not") || desc.contains("Gradle and the Android SDK are not") || desc.contains("Gradle is not")),
                desc.take(160)
            )
        }
        for (seat in NovaBrains.ToolSeat.values()) {
            val len = NovaBrains.oaToolsForSeat(seat, fullSet = false).toString().length
            println("INFO seat $seat OA array chars: $len")
            check("budget.seat-$seat-fits", len <= NovaBrains.TOOLS_BUDGET_CHARS, "len=$len")
        }
    }

    // ---------- group 6: signing gates ----------

    private fun findPipelineScript(tree: File?, payloadZip: File?, explicit: File?): String? {
        if (explicit != null && explicit.isFile) return explicit.readTextSafe()
        if (payloadZip != null && payloadZip.isFile) {
            try {
                ZipFile(payloadZip).use { zip ->
                    val e = zip.entries().toList().firstOrNull { it.name.endsWith("apk-build.sh") }
                    if (e != null) return zip.getInputStream(e).readBytes().toString(Charsets.UTF_8)
                }
            } catch (ex: Exception) { /* fall through to tree search */ }
        }
        if (tree != null) {
            val hits = ArrayList<File>()
            File(tree, "project").walkTopDown().forEach {
                if (it.isFile && it.length() < 2_000_000 && it.readTextSafe().contains("nova-app.keystore")) hits.add(it)
            }
            if (hits.isNotEmpty()) return hits.first().readTextSafe()
        }
        return null
    }

    private fun signingSection(tree: File?, payloadZip: File?, novaApk: File?, scriptFile: File? = null) {
        val script = findPipelineScript(tree, payloadZip, scriptFile)
        if (script == null) {
            wait("signing.script-gates (keystore paths, file-reference passwords, fingerprint discipline, G-2/G-3 guards)", "the final script (sha256 43824dcc…) reaching this fixture — inside the integration-assembled payload zip, or as an explicit .sh arg")
        } else {
            check(
                "signing.keystore-lives-in-home-signing (constructed path of record: SIGN_DIR default \$HOME/.nova-android/signing + nova-app.keystore, with the APK_SIGNING_DIR override the self-test's TMPDIR leg uses — RULING-hfix form)",
                script.contains(".nova-android/signing") && script.contains("nova-app.keystore") &&
                    script.contains("APK_SIGNING_DIR"), ""
            )
            check(
                "signing.no-keystore-under-prefix (no keystore path under \$PREFIX / usr/ — payload re-extract must never touch the key)",
                !Regex("(\\u0024PREFIX|usr/)[^\"\n]*\\.keystore").containsMatchIn(script), ""
            )
            check(
                "signing.password-via-file-references-only (keytool -storepass:file / -keypass:file and apksigner file: sources — the final script's equivalent forms under RULING-hfix; never a password value on a command line)",
                (script.contains("pass:file") || script.contains("pass:file:")) && script.contains("file:") &&
                    script.contains("ks.pass") && !script.contains("--ks-pass pass:") && !script.contains("pass:pass"),
                ""
            )
            check(
                "signing.key-generation-shape (keytool, RSA-2048, alias nova-app, DN of record, 10000 days)",
                script.contains("keytool") && script.contains("RSA") && script.contains("2048") &&
                    script.contains("nova-app") && script.contains("CN=Nova Built App, O=Nova, C=US") && script.contains("10000"),
                ""
            )
            check(
                "signing.fingerprint-discipline (fingerprint.txt compared before signing; a mismatch fails the build)",
                script.contains("fingerprint.txt") && script.contains("fingerprint", ignoreCase = true) &&
                    (script.contains("mismatch", ignoreCase = true) || script.contains("does not match", ignoreCase = true)),
                ""
            )
            check(
                "signing.g3-asymmetry-guards (fingerprint-without-keystore fails as a lost key; keystore-without-fingerprint fails as unverifiable — RULING-hfix G-3)",
                script.contains("the signing key is lost") && script.contains("cannot be verified against its record"),
                ""
            )
            check(
                "signing.g2-scope-guard (step 0 hard-refuses her own package by name and gates the com.nova.built.* namespace — the scope line, mechanical, RULING-hfix G-2 form)",
                script.contains("com.nova.agent") && script.contains("never built on the phone") &&
                    script.contains("com.nova.built.*"),
                ""
            )
            check(
                "signing.namespace-gate (built apps live under com.nova.built.*)",
                script.contains("com.nova.built"), ""
            )
        }
        // Negative gate against the shipped Nova APK itself:
        // its signer is the lineage signer; the on-device
        // pipeline's key (DN of record above) is a different
        // keypair, so the fingerprints necessarily differ.
        if (novaApk == null || !novaApk.isFile) {
            wait("signing.negative-gate-vs-shipped-apk (lineage fingerprint != anything the pipeline can produce)", "coordinator staging of the frozen Nova APK at freeze")
        } else {
            val keytool = File(System.getProperty("java.home"), "bin/keytool")
            val out = try {
                val pb = ProcessBuilder(keytool.absolutePath, "-printcert", "-jarfile", novaApk.absolutePath)
                pb.redirectErrorStream(true)
                val proc = pb.start()
                val text = proc.inputStream.readBytes().toString(Charsets.UTF_8)
                proc.waitFor(); text
            } catch (e: Exception) { "" }
            val sha = Regex("SHA256:\\s*([0-9A-Fa-f:]+)").find(out)?.groupValues?.get(1) ?: ""
            val owner = Regex("Owner:\\s*(.+)").find(out)?.groupValues?.get(1) ?: ""
            println("INFO shipped-apk-signer sha256=$sha owner=$owner")
            check("signing.shipped-apk-signer-readable", sha.isNotEmpty(), out.take(200))
            check(
                "signing.negative-gate (the shipped APK's signer is NOT the built-app key: owner is not the Nova Built App DN)",
                owner.isNotEmpty() && !owner.contains("Nova Built App"), owner
            )
        }
        notRun("signing.fingerprint-mismatch-fires (doctored fingerprint.txt fails the build before any APK is produced)", "track-f/harness/host-e2e.sh (needs the shipped script + a runnable toolchain)")
    }

    // ---------- group 7: landing pins ----------

    private fun landingSection(tree: File?) {
        if (tree == null) { wait("landing.pins", "tree root not located"); return }
        val doors = File(tree, "project/src/com/nova/agent/NovaChatDoors.kt").readTextSafe()
        val linux = File(tree, "project/src/com/nova/agent/NovaLinux.kt").readTextSafe()
        val both = doors + "\n" + linux
        val keys = listOf(
            "linuxLastApk", "linuxLastApkAt", "linuxLastApkPackage",
            "linuxLastApkVersion", "linuxLastApkSize", "linuxLastApkSha256"
        )
        if (!both.contains("linuxLastApkPackage")) {
            wait("landing.six-keys + witnessed note forms", "Track I landing (design §5.3)")
            return
        }
        check("landing.six-keys-present", keys.all { both.contains("\"$it\"") }, keys.filter { !both.contains("\"$it\"") }.toString())
        val idx = keys.map { doors.indexOf(".put(\"$it\"") }.filter { it >= 0 }
        check(
            "landing.six-keys-written-together (all six puts inside one write block, span <= 1500 chars, one saveSoon)",
            idx.size == 6 && (idx.maxOrNull()!! - idx.minOrNull()!!) <= 1500 && doors.contains("saveSoon"),
            "puts=${idx.size} span=${if (idx.size >= 2) idx.maxOrNull()!! - idx.minOrNull()!! else -1}"
        )
        check(
            "landing.note-finished-form (design §5.3 verbatim shape, options markup byte-for-byte as shipped)",
            doors.contains("Build finished — ") && doors.contains(" is ready: ") &&
                doors.contains("SHA-256 ") && doors.contains("is in my exports.") &&
                doors.contains("[[options: Install it | Not now]]"),
            ""
        )
        check(
            "landing.facts-witnessed-from-the-file (getPackageArchiveInfo + streamed MessageDigest over the exports file, never the script's say-so)",
            both.contains("getPackageArchiveInfo") && both.contains("MessageDigest"),
            ""
        )
        check(
            "landing.unread-fact-stated-as-unread (an unreadable fact is stated as unread, never invented)",
            both.contains("unread", ignoreCase = true), ""
        )
        check(
            "landing.pure-seam-exists (a named pure seam composes the note over witnessed inputs)",
            Regex("""fun\s+\w*(apk|Apk)\w*(note|Note|landing|Landing)\w*\s*\(""").containsMatchIn(both) ||
                Regex("""fun\s+\w*(note|Note)\w*(apk|Apk)\w*\s*\(""").containsMatchIn(both),
            ""
        )
        // Seam VALUE pins (Track I §3.3(b), adopted) — run
        // reflectively so this fixture compiles against an
        // unpatched base; an absent seam is WAITING here
        // (its source leg above already gates at freeze).
        try {
            val doorsCls = Class.forName("com.nova.agent.NovaChatDoors")
            // vc124 freeze correction (pre-freeze, reason recorded in
            // the lane register): Kotlin internal seams compile to
            // module-mangled JVM names (apkLandingNote$main), so the
            // lookup resolves the mangled name by exact signature.
            // The invocations and every expected value are unchanged.
            fun seam(name: String, vararg params: Class<*>): java.lang.reflect.Method =
                doorsCls.methods.firstOrNull { m ->
                    (m.name == name || m.name == name + "\$main") &&
                        m.parameterTypes.contentEquals(params)
                } ?: throw NoSuchMethodException(name)
            // javaObjectType, not ::class.java: in Kotlin, Long::class.java
            // is the PRIMITIVE long class, but the seam's JVM signature
            // takes the boxed java.lang.Long (javap-verified) — the
            // fr6c correction's second half, same recorded reason.
            val note = seam(
                "apkLandingNote", String::class.java, String::class.java,
                String::class.java, Long::class.javaObjectType, String::class.java
            )
            val invalid = seam("apkLandingInvalidNote", String::class.java)
            // javaPrimitiveType is typed Class<Long>? (nullable for
            // non-wrapper classes); for Long it is provably the
            // primitive long class, so the assertion cannot fire.
            val sizeText = seam("apkSizeText", Long::class.javaPrimitiveType!!)
            val inst = doorsCls.getField("INSTANCE").get(null)
            check(
                "landing.note-finished-value (Track I §3.3(b) verbatim)",
                note.invoke(inst, "NovaCounter.apk", "Nova Counter", "1.0", 123_456L, "ab12") ==
                    "Build finished — Nova Counter 1.0 is ready: NovaCounter.apk (120 KB, SHA-256 ab12) is in my exports.[[options: Install it | Not now]]",
                note.invoke(inst, "NovaCounter.apk", "Nova Counter", "1.0", 123_456L, "ab12").toString()
            )
            check(
                "landing.note-unread-values (null facts stated as unread, never invented)",
                note.invoke(inst, "X.apk", "X.apk", null, null, null) ==
                    "Build finished — X.apk version unread is ready: X.apk (size unread, SHA-256 unread) is in my exports.[[options: Install it | Not now]]",
                note.invoke(inst, "X.apk", "X.apk", null, null, null).toString()
            )
            val inv = invalid.invoke(inst, "X.apk").toString()
            check(
                "landing.note-invalid-value (plain failed-landing note, NO install offer)",
                inv == "Build finished — but X.apk in my exports is not a valid Android app package, so I will not offer to install it." &&
                    !inv.contains("[[options:"),
                inv
            )
            check(
                "landing.size-text-values",
                sizeText.invoke(inst, 512L) == "512 B" && sizeText.invoke(inst, 2048L) == "2 KB" &&
                    sizeText.invoke(inst, 5_242_880L) == "5.0 MB",
                "${sizeText.invoke(inst, 512L)}/${sizeText.invoke(inst, 2048L)}/${sizeText.invoke(inst, 5_242_880L)}"
            )
        } catch (e: Exception) {
            wait("landing.seam-value-pins (Track I §3.3(b))", "Track I landing seams compiled into the classes under test (${e.javaClass.simpleName})")
        }
    }

    // ---------- group 3: script identity (one string, two call sites) ----------

    private fun identitySection() {
        val paths = NovaLinuxCore.LinuxPaths(
            prefix = "/data/user/0/com.nova.agent/files/linux/usr",
            home = "/data/user/0/com.nova.agent/files/linux/home",
            jobs = "/data/user/0/com.nova.agent/files/linux/jobs",
            tmp = "/data/user/0/com.nova.agent/files/linux/tmp",
            exports = "/data/user/0/com.nova.agent/files/exports"
        )
        val selfTest = NovaLinuxCore.selfTestScript(paths)
        val build = NovaLinuxCore.buildScript("/x/p", NovaLinuxCore.BuildType.DEBUG, "job-9", paths)
        val token = "\"\$APK_TOOLS_HOME/apk-build.sh\""
        if (!selfTest.contains("Nova APK leg") && !build.contains("nova-apk.project")) {
            wait("identity.same-script-path (self-test leg and ladder rung call one script path, design §5.2)", "Track I prepared NovaLinuxCore (APK leg + rung)")
            return
        }
        check(
            "identity.same-script-path (the self-test leg and the ladder rung contain the identical invocation token — identity, not similarity)",
            selfTest.contains(token) && build.contains(token),
            "selfTest=${selfTest.contains(token)} build=${build.contains(token)}"
        )
        check(
            "identity.tools-home-constant (APK_TOOLS_HOME names the §1.2 tools root in both scripts)",
            selfTest.contains("APK_TOOLS_HOME") && build.contains("APK_TOOLS_HOME"), ""
        )
    }

    // ---------- group 8: per-tool run proofs (executed in harness) ----------

    private fun toolsSection() {
        // This fixture executes no tool. The proofs run in
        // track-f/harness/run-tool-proofs.sh (JVM/data legs on
        // this host) and, for the aarch64-native legs, in the
        // named harness below — Bionic binaries do not execute
        // on this x86_64 workshop VM (design §10, Track A G-2).
        notRun("tools.aapt2-version", "qemu-aarch64 + Bionic linker, or the device self-test APK leg")
        notRun("tools.aapt-version", "qemu-aarch64 + Bionic linker, or the device self-test APK leg")
        notRun("tools.zipalign-on-test-zip", "qemu-aarch64 + Bionic linker, or the device self-test APK leg")
        notRun("tools.d8-version-and-class-to-dex", "track-f/harness/run-tool-proofs.sh")
        notRun("tools.apksigner-sign-and-verify", "track-f/harness/run-tool-proofs.sh")
        notRun("tools.kotlinc-hello-against-api34-jar", "track-f/harness/run-tool-proofs.sh")
        notRun("tools.library-resolution-every-dynamic-binary (P-1)", "qemu-aarch64 + Bionic linker, or the device self-test APK leg")
    }
}
