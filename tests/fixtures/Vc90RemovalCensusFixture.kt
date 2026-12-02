package com.nova.agent

import java.io.File

/**
 * Vc90RemovalCensusFixture — host-side negative census for
 * vc90's removals (owner orders 2026-11-18 20:44–20:46
 * EST, Changes 2, 3 and 4), run against the tree the
 * shipped APK is built from; the fence record carries the
 * same censuses run against the shipped APK itself.
 *
 *  Change 2 (logo glow out): no working-state colour
 *  cycle / glow drives the floating logo — the removed
 *  identifiers (logoGlow, logoPhase, haloBitmap,
 *  hueCycleFilter) appear in no shipped code, and the
 *  chrome tick carries the standing clearColorFilter
 *  guard instead.
 *  Change 3a (in-chat voice call out entire): NovaCall.kt
 *  and NovaCallReadout.kt are absent; no startCall, no
 *  call overlay/scrim machinery, no surfaceCallGreeting.
 *  (vc92 CORRECTION, pre-freeze, Lane F, audit P-10, owner
 *  order 2026-11-19 "fix everything": the vc90 form of this
 *  census also banned TextToSpeech tree-wide, because the
 *  call was then the tree's only TTS user. vc92 ships a
 *  STANDALONE speech engine (NovaSpeech.kt) by the owner's
 *  fix order — the call stays removed entire, so the census
 *  now pins the engine's confinement instead: TextToSpeech
 *  may appear ONLY in NovaSpeech.kt. See the c3a pins.)
 *  (BUILD 93 RE-PIN, 2026-11-27: the voice strip deletes
 *  NovaSpeech.kt entire — the phone engine voice is cut by
 *  the owner's word — so the vc92 confinement pin INVERTS:
 *  TextToSpeech is now confined to NOTHING, and zero
 *  android.speech.tts consumers stand tree-wide. Build 93 /
 *  the voice strip is the authority for this re-pin; see
 *  the c3a pins in their build-93 form below.)
 *  (Speech recognition for dictation and the real Calls &
 *  texts capability are separate systems and stay.)
 *  Change 3b (self-knowledge corpus out entire):
 *  NovaSelf.kt absent, project/assets/self absent,
 *  gates/gen_self_bundle.py absent; no consult_self tool
 *  (no toolOaSelf / toolGSelf / SELF_DESC, no dispatch,
 *  no gate exercise item); her standalone start texts
 *  (phone-core.txt, nova-contract.txt) STAND, and the
 *  contract no longer names the removed tool.
 *  Change 4 (work panel + app preview out): NovaAppFlow.kt
 *  absent; no preview host (showAppFlowPreview /
 *  appPreviewOverlay) anywhere; NovaLayout knows only the
 *  LEFT and BOTTOM panels — no right dock, no work panel
 *  (the vc73 Amendment 9 removal stands, verified here);
 *  the steps-in-chat machinery is untouched (NovaSteps
 *  stands — steps are chat, not panel).
 *
 * Usage: Vc90RemovalCensusFixture <tempdir> <treeRoot>
 */
object Vc90RemovalCensusFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    private fun stripComments(src: String): String {
        val out = StringBuilder()
        var i = 0
        var depth = 0
        var lineComment = false
        while (i < src.length) {
            val c = src[i]
            val n = if (i + 1 < src.length) src[i + 1] else ' '
            when {
                lineComment -> {
                    if (c == '\n') { lineComment = false; out.append(c) }
                    i++
                }
                depth > 0 -> {
                    if (c == '/' && n == '*') { depth++; i += 2 }
                    else if (c == '*' && n == '/') { depth--; i += 2 }
                    else i++
                }
                c == '/' && n == '/' -> { lineComment = true; i += 2 }
                c == '/' && n == '*' -> { depth = 1; i += 2 }
                else -> { out.append(c); i++ }
            }
        }
        return out.toString()
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(if (args.size >= 2) args[1] else args[0])
        val srcDir = File(root, "project/src/com/nova/agent")
        check("T0 src tree exists at project/src/com/nova/agent/", srcDir.isDirectory)
        if (!srcDir.isDirectory) {
            println("Vc90RemovalCensusFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        val allCode = StringBuilder()
        srcDir.listFiles()?.filter { it.name.endsWith(".kt") || it.name.endsWith(".java") }?.sortedBy { it.name }?.forEach {
            allCode.append(stripComments(it.readText())).append('\n')
        }
        val code = allCode.toString()
        fun codeOf(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) stripComments(f.readText()) else ""
        }

        // ---------- Change 2: the logo glow ----------
        for (token in listOf("logoGlow", "logoPhase", "haloBitmap", "hueCycleFilter")) {
            check("c2 census: no $token in shipped code", !code.contains(token))
        }
        // BUILD 65 RE-PIN (2026-11-23, pre-freeze; parent sign-off —
        // vc131's stale pins): the no-filter guard stood on the
        // floating logo's tick; vc131 retires the overlay entire and
        // her mark is shown as the shipped bitmap, unfiltered, in
        // the bar. The guard's merged form: no color filter is set
        // or cleared on the mark anywhere in the activity (the
        // talk-back chip's glyph ink is a different view, by its
        // own design).
        check("c2 (build-65 form): the mark carries no color filter — no setColorFilter/clearColorFilter touches headerMark in the activity",
            !codeOf("NovaMainActivity.kt").contains("headerMark.setColorFilter") &&
                !codeOf("NovaMainActivity.kt").contains("headerMarkImg?.setColorFilter") &&
                !codeOf("NovaMainActivity.kt").contains("clearColorFilter()"))

        // ---------- Change 3a: the voice call ----------
        check("c3a NovaCall.kt absent", !File(srcDir, "NovaCall.kt").exists())
        check("c3a NovaCallReadout.kt absent", !File(srcDir, "NovaCallReadout.kt").exists())
        for (token in listOf("startCall()", "surfaceCallGreeting", "callScrimAlpha", "NovaCall.")) {
            check("c3a census: no $token in shipped code", !code.contains(token))
        }
        // vc92 correction (pre-freeze, Lane F, audit P-10): the
        // standalone speech engine is the ONE permitted
        // TextToSpeech user — it lives in NovaSpeech.kt and
        // nowhere else, and the call files stay absent above.
        // BUILD 93 RE-PIN (2026-11-27): that confinement pin
        // INVERTS — the voice strip deletes NovaSpeech.kt
        // entire (the phone engine voice is cut; her speaker
        // is ElevenLabs served from her Linux, through
        // NovaVoiceStack.speak). TextToSpeech is now confined
        // to nothing: no file may carry it, NovaSpeech.kt is
        // absent, and zero android.speech.tts consumers stand
        // tree-wide. Build 93 / the voice strip is the
        // authority for this re-pin.
        val ttsFiles = srcDir.listFiles()
            ?.filter { (it.name.endsWith(".kt") || it.name.endsWith(".java")) && it.readText().contains("TextToSpeech") }
            ?.map { it.name } ?: emptyList()
        check(
            "c3a census (build 93 form): TextToSpeech lives NOWHERE — the vc92 confinement inverts, no shipped file carries it (offenders: $ttsFiles)",
            ttsFiles.isEmpty()
        )
        check(
            "c3a census (build 93 form): NovaSpeech.kt absent — the phone engine voice is deleted entire",
            !File(srcDir, "NovaSpeech.kt").exists()
        )
        check(
            "c3a census (build 93 form): zero android.speech.tts consumers tree-wide (comment-stripped code)",
            !code.contains("android.speech.tts")
        )

        // ---------- Change 3b: the knowledge corpus ----------
        check("c3b NovaSelf.kt absent", !File(srcDir, "NovaSelf.kt").exists())
        check("c3b the bundle assets are absent", !File(root, "project/assets/self").exists())
        check("c3b the bundle generator is absent", !File(root, "gates/gen_self_bundle.py").exists())
        // BUILD 60 NOTE (2026-11-23, pre-freeze): the two
        // builder tokens are pinned in their callable form
        // (toolOaSelf( / toolGSelf() — the removed vc90
        // declarations' own shape, the form consultSelf(
        // already carries in this list. The bare prefixes
        // false-positive on build 60's chartered self_view
        // builders (NovaSelfView.toolOaSelfView /
        // toolGSelfView — a different feature entire: the
        // tool that looks at her own window); the census's
        // intent (the removed self-corpus machinery stays
        // out entire) stands at the exact forms.
        for (token in listOf("consult_self", "toolOaSelf(", "toolGSelf(", "SELF_DESC", "NovaSelf.", "consultSelf(")) {
            check("c3b census: no $token in shipped code", !code.contains(token))
        }
        val core = File(root, "project/assets/phone-core.txt")
        val contract = File(root, "project/assets/nova-contract.txt")
        check("c3b her start texts STAND (standalone, never the corpus)",
            core.isFile && contract.isFile && core.length() > 1000 && contract.length() > 1000)
        check("c3b the contract no longer names the removed tool",
            contract.isFile && !contract.readText().contains("consult_self"))

        // ---------- Change 4: work panel + app preview ----------
        check("c4 NovaAppFlow.kt absent", !File(srcDir, "NovaAppFlow.kt").exists())
        for (token in listOf("NovaAppFlow", "showAppFlowPreview", "appPreviewOverlay", "isAppFlowPreviewOpen")) {
            check("c4 census: no $token in shipped code", !code.contains(token))
        }
        val layout = codeOf("NovaLayout.kt")
        // vc107 gate correction, pre-freeze (owner Amendment 1,
        // 2026-11-19 20:01 EST — the terminal panel removed
        // entire): the bottom seat was deleted with the panel
        // (W3b), so the layout's seat set is the left panel only.
        check("c4 NovaLayout knows only the left panel (no bottom dock, no right dock, no work panel)",
            layout.contains("const val LEFT") && !layout.contains("const val BOTTOM") &&
                !layout.contains("const val RIGHT"))
        check("c4 the steps machinery stands (steps are chat, not panel)",
            File(srcDir, "NovaSteps.kt").exists() && codeOf("NovaSteps.kt").contains("object NovaSteps"))

        println("Vc90RemovalCensusFixture: " + if (failures == 0) "ALL PASS" else "$failures FAILURES")
        kotlin.system.exitProcess(if (failures == 0) 0 else 1)
    }
}
