package com.nova.agent

import java.io.File
import java.util.zip.ZipFile

/**
 * Vc69LegacyFaceFixture — vc69 Track T9 proof, FROM THE BUILT APK
 * (UI review v15.3.1 Findings 6.1 / 3.1 / 1.1 / 6.3):
 *
 *  (i) manifest census (aapt2 xmltree + badging on the shipped
 *      file): .NovaMainActivity is the LAUNCHER; the legacy
 *      .MainActivity survives ONLY as the exported BROWSABLE
 *      OAuth trampoline (no MAIN/LAUNCHER of its own);
 *      NovaVoiceSessionService is declared.
 *  (ii) dex census (dexdump per-class sections + raw string
 *      pool): the voice session's start target is
 *      .NovaMainActivity; NO dotted "com.nova.agent.MainActivity"
 *      intent literal survives anywhere in dex (the shortcut,
 *      settings return-to-self, reminder and work-service
 *      notification doors all re-pointed); .MainActivity's own
 *      class carries the postbox + bounce and NO WebView /
 *      loadUrl / index.html / setContentView (the retired face
 *      has no rendering code left); the ONLY class referencing
 *      android_asset/index.html is NovaMigration — the named,
 *      load-bearing headless localStorage reader.
 *  (iii) source-level pins for the two divergences: the work
 *      panel's Expand hosts at NovaLayoutState.workPanelWidthDp
 *      (never full width; pure sweep of the width law), and the
 *      send circle + preview panel primary fills wear
 *      NovaTheme.primary() while the accent token itself keeps
 *      its pinned values (fix at the call sites, not the token).
 *
 * Usage: Vc69LegacyFaceFixture <tempdir> <tree-root> <apk> <aapt2>
 *   <aapt2> also locates dexdump (same build-tools directory).
 */
object Vc69LegacyFaceFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    private fun run(vararg cmd: String): String {
        val pb = ProcessBuilder(*cmd).redirectErrorStream(true)
        val p = pb.start()
        val out = p.inputStream.readBytes().toString(Charsets.UTF_8)
        p.waitFor()
        return out
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0]); tmp.mkdirs()
        val root = File(args[1])
        val apk = File(args[2])
        val aapt2 = args[3]
        val dexdump = File(File(aapt2).parentFile, "dexdump").absolutePath
        val srcDir = File(root, "project/src/com/nova/agent")
        check("inputs present (apk, aapt2, dexdump, sources)", apk.exists() && File(aapt2).exists() && File(dexdump).exists() && srcDir.isDirectory)

        // ---------- (i) manifest census ----------
        val badging = run(aapt2, "dump", "badging", apk.absolutePath)
        check(
            "M1 badging: launchable activity is the native face",
            badging.contains("launchable-activity: name='com.nova.agent.NovaMainActivity'")
        )
        val xml = run(aapt2, "dump", "xmltree", apk.absolutePath, "--file", "AndroidManifest.xml")
        val blocks = xml.split(Regex("(?=\\n\\s*E: activity )"))
        fun blockFor(suffix: String): String =
            blocks.firstOrNull { it.contains("android:name") && it.contains("\"$suffix\"") } ?: ""
        val novaBlock = blockFor(".NovaMainActivity")
        val legacyBlock = blockFor(".MainActivity")
        check(
            "M2 manifest: .NovaMainActivity carries MAIN + LAUNCHER",
            novaBlock.isNotEmpty() && novaBlock.contains("android.intent.action.MAIN") &&
                novaBlock.contains("android.intent.category.LAUNCHER")
        )
        check(
            "M3 manifest: .MainActivity survives only as the OAuth trampoline (VIEW + BROWSABLE + /oauth2redirect, NO MAIN/LAUNCHER of its own)",
            legacyBlock.isNotEmpty() && legacyBlock.contains("/oauth2redirect") &&
                legacyBlock.contains("android.intent.category.BROWSABLE") &&
                legacyBlock.contains("android.intent.action.VIEW") &&
                !legacyBlock.contains("android.intent.category.LAUNCHER") &&
                !legacyBlock.contains("android.intent.action.MAIN")
        )
        check(
            "M4 manifest: NovaVoiceSessionService is declared (the assistant door exists; its target is proven in dex, D2 below)",
            xml.contains("NovaVoiceSessionService")
        )

        // ---------- (ii) dex census ----------
        val dexDir = File(tmp, "dex"); dexDir.mkdirs()
        val dexFiles = mutableListOf<File>()
        ZipFile(apk).use { z ->
            for (e in z.entries()) {
                if (e.name.matches(Regex("classes\\d*\\.dex"))) {
                    val f = File(dexDir, e.name)
                    z.getInputStream(e).use { input -> f.outputStream().use { input.copyTo(it) } }
                    dexFiles.add(f)
                }
            }
        }
        check("D0 dex parts extracted from the built APK (${dexFiles.size})", dexFiles.isNotEmpty())
        val legacyLiteral = "com.nova.agent." + "MainActivity"
        val nativeLiteral = "com.nova.agent.NovaMainActivity"
        var legacyLiteralSeen = false
        var nativeLiteralSeen = false
        for (dex in dexFiles) {
            val bytes = dex.readBytes().toString(Charsets.ISO_8859_1)
            // The legacy dotted literal is NOT a substring of the
            // native one ("agent." is followed by "Nova", not
            // "Main"), so a plain contains() is exact. (The dex
            // string pool dedupes, so presence — not count — is
            // the signal; per-door proof is D2/D6 below.)
            if (bytes.contains(legacyLiteral)) legacyLiteralSeen = true
            if (bytes.contains(nativeLiteral)) nativeLiteralSeen = true
        }
        check(
            "D1 dex string pool: NO dotted intent literal targets the legacy activity, and the native literal is present (doors re-pointed)",
            !legacyLiteralSeen && nativeLiteralSeen
        )
        // Per-class sections, streamed from dexdump -d output
        // files (the full disassembly is far too large to hold).
        val wanted = setOf(
            "Lcom/nova/agent/NovaVoiceSessionService\$Session;",
            "Lcom/nova/agent/MainActivity;",
            "Lcom/nova/agent/NovaReminderReceiver;",
            "Lcom/nova/agent/NovaWorkService;"
        )
        val sections = HashMap<String, StringBuilder>()
        val indexHolders = mutableSetOf<String>()
        val descRe = Regex("""Class descriptor\s+: '(L[^']+;)'""")
        for ((di, dex) in dexFiles.withIndex()) {
            val dumpFile = File(tmp, "dexdump-$di.txt")
            val pb = ProcessBuilder(dexdump, "-d", dex.absolutePath).redirectErrorStream(true)
            pb.redirectOutput(dumpFile)
            val proc = pb.start(); proc.waitFor()
            var current: String? = null
            dumpFile.bufferedReader().useLines { lines ->
                for (line in lines) {
                    val m = descRe.find(line)
                    if (m != null) current = m.groupValues[1]
                    val cur = current ?: continue
                    if (line.contains("android_asset/index.html")) indexHolders.add(cur)
                    if (cur in wanted) sections.getOrPut(cur) { StringBuilder() }.append(line).append('\n')
                }
            }
            dumpFile.delete()
        }
        fun section(desc: String): String = sections[desc]?.toString() ?: ""
        val voice = section("Lcom/nova/agent/NovaVoiceSessionService\$Session;")
        check(
            "D2 dex: the voice session starts the NATIVE face (NovaMainActivity descriptor present, legacy descriptor absent)",
            voice.isNotEmpty() && voice.contains("Lcom/nova/agent/NovaMainActivity;") &&
                !voice.contains("Lcom/nova/agent/MainActivity;")
        )
        val legacy = section("Lcom/nova/agent/MainActivity;")
        check(
            "D3 dex: .MainActivity is the trampoline - postbox (NovaBridgeHost) + bounce (NovaMainActivity) present",
            legacy.isNotEmpty() && legacy.contains("NovaBridgeHost") && legacy.contains("NovaMainActivity")
        )
        check(
            "D4 dex: .MainActivity carries NO face-rendering code (no WebView, no loadUrl, no index.html, no setContentView)",
            legacy.isNotEmpty() && !legacy.contains("WebView") && !legacy.contains("loadUrl") &&
                !legacy.contains("index.html") && !legacy.contains("setContentView")
        )
        // vc92 gate-expectation correction (pre-freeze, audit
        // D-6): D5's premise — NovaMigration as the one named
        // headless migration reader of index.html — was
        // deleted with the migration WebView leg in vc92;
        // the true invariant now is total absence, matching
        // the vc92 S7 source leg in this fixture.
        check(
            "D5 dex: NO class references android_asset/index.html — the WebView face is gone and the migration reader's WebView leg was deleted with it (vc92 audit D-6; found: $indexHolders)",
            indexHolders.isEmpty()
        )
        for ((desc, label) in listOf(
            "Lcom/nova/agent/NovaReminderReceiver;" to "reminder notification",
            "Lcom/nova/agent/NovaWorkService;" to "work-service notification"
        )) {
            val sec = section(desc)
            check(
                "D6 dex: the $label door opens the native face (dotted NovaMainActivity literal in its class)",
                sec.isNotEmpty() && sec.contains(nativeLiteral)
            )
        }

        // ---------- (iii) source pins: Expand cap + send fill ----------
        // vc73 Amendment 12 (W6 \u00a77): S1/S2 (work-panel Expand cap,
        // workPanelWidthDp) EXCISED — NovaWorkPanel and the capped
        // width died with the work panel (Amendment 9).
        val act = File(srcDir, "NovaMainActivity.kt").readText()
        check(
            "S3 send fill (vc87 union form — gate-expectation correction, pre-freeze: vc82's face of record makes Send/Stop BARE, superseding the vc73 circle): the send button wears NO background (background = null) with NovaTheme.sendInk() ink, not the accent token and not the primary fill",
            act.contains("sendBtn.background = null") &&
                act.contains("sendBtn.setTextColor(NovaTheme.sendInk())") &&
                !act.contains("sendBtn.background = NovaUi.flatCircleSend(this)") &&
                !act.contains("sendBtn.background = NovaUi.circle(this, NovaTheme.accent())") &&
                !act.contains("sendBtn.background = NovaUi.circle(this, NovaTheme.primary())")
        )
        // vc73 Amendment 12: S4 (preview panel's primary fills)
        // EXCISED — NovaPreviewPanel was deleted with the preview
        // panel (Amendment 9).
        val theme = File(srcDir, "NovaTheme.kt").readText()
        check(
            // CORRECTION, PRE-FREEZE (vc99, owner's premium-themes
            // spec, 2026-11-19, supersedes the pinned palette):
            // the source-literal lines are re-pinned to the new
            // literal text in NovaTheme.kt — primary() and
            // accent() now carry the SAME mode pair (dark the
            // near-white step rgb(236, 238, 240), light the
            // charcoal rgb(37, 43, 53)) and the chat-accent
            // preset seam (chatAccentOr) no longer wraps either
            // — the presets are retired.
            "S5 tokens (vc99 premium-themes form — CORRECTION, pre-freeze, owner's premium-themes spec 2026-11-19): primary() BRANCHES by theme — Dark the near-white step #ECEEF0, Light CHARCOAL #252B35 — and accent() carries the same pair; neither passes through the retired preset seam",
            theme.contains("fun primary(): Int = if (dark) Color.rgb(236, 238, 240) else Color.rgb(37, 43, 53)") &&
                theme.contains("fun accent(): Int = if (dark) Color.rgb(236, 238, 240) else Color.rgb(37, 43, 53)")
        )
        val voiceSrc = File(srcDir, "NovaVoiceSessionService.java").readText()
        check(
            "S6 voice door (source twin of D2): the session builds its intent on NovaMainActivity.class",
            voiceSrc.contains("new Intent(getContext(), NovaMainActivity.class)") &&
                !voiceSrc.contains("Intent(getContext(), MainActivity.class)")
        )
        val mig = File(srcDir, "NovaMigration.kt").readText()
        check(
            // vc92 gate correction, pre-freeze (owner fix-everything
            // order 2026-11-19 + audit D-6): the named exception is
            // RETIRED — the WebView localStorage leg is deleted from
            // NovaMigration (its page asset was removed in vc73, so
            // the leg could never fire); the pin now asserts the
            // leg's absence and the live EB-cleanup entry's presence.
            "vc92 S7: NovaMigration carries no WebView localStorage leg (PAGE_URL / loadUrl / WebView gone, audit D-6)",
            !mig.contains("file:///android_asset/index.html") && !mig.contains("webView.loadUrl(PAGE_URL)") &&
                !mig.contains("android.webkit") && !mig.contains("loadUrl(") && mig.contains("NovaEbCleanup.runOnce")
        )

        println("Vc69LegacyFaceFixture: $checks checks, $failures FAILURES")
        if (failures > 0) {
            println("Vc69LegacyFaceFixture: FAILURES PRESENT")
            kotlin.system.exitProcess(1)
        }
        println("Vc69LegacyFaceFixture: ALL PASS")
    }
}
