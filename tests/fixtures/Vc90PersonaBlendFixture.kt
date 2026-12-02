package com.nova.agent

import java.io.File

/**
 * Vc90PersonaBlendFixture — host proof for vc90 Change 7
 * (owner order 2026-11-18 20:57 EST, emphasis 20:58 EST):
 * the switchable personality MODES are out; her personality
 * is the single all-at-once BLEND, always on, hers from
 * first run — no switch, no prompt, no setup step, no user
 * action of any kind.
 *
 * Pins:
 *  (a) The shipped personality text states the blend: the
 *      HER ONE VOICE — THE BLEND section names every
 *      register the modes carried (best-friend warmth,
 *      wit, sass, professional polish, romantic warmth,
 *      seriousness — each with its file-of-record tone
 *      words) as ONE voice at the same time; all seven
 *      traits of record stand in WHO SHE IS; the text
 *      carries NO modes section and no switching words.
 *  (b) Census (code, comments stripped, whole src tree):
 *      no mode-switch mechanism or mode state remains —
 *      no "personaMode" store key, no modeKey / modeTone /
 *      modeLabel / activeToneLine / confirmationFor /
 *      normalizeKey on NovaPersona, no STORE_KEY /
 *      DEFAULT_KEY / KEYS, no persona door in the chat
 *      doors, no mode default seeded in NovaStore.
 *  (c) Both brains load the blend: the local composition
 *      (NovaFallback.localSystem) opens with PERSONA_TEXT
 *      and carries no tone line; NovaContext's prompt
 *      assembly appends PERSONA_TEXT with no mode read.
 *
 * vc118 AMENDMENT (owner order 2026-11-20, Track C §2.4):
 * the de-owner pass rewords PERSONA_TEXT's user-referring
 * pronouns; the one blend pin that quoted the old wording
 * ("no action of his") is re-based pre-freeze to the
 * de-owned wording below, with this citation as the fence
 * sign-off. Every other blend pin stands verbatim.
 *
 * What this does NOT prove: her tone as it lands on his
 * phone — his ear is the device gate.
 *
 * Usage: Vc90PersonaBlendFixture <tempdir> <treeRoot>
 */
object Vc90PersonaBlendFixture {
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
            println("Vc90PersonaBlendFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        val allCode = StringBuilder()
        srcDir.listFiles()?.filter { it.name.endsWith(".kt") }?.sortedBy { it.name }?.forEach {
            allCode.append(stripComments(it.readText())).append('\n')
        }
        val code = allCode.toString()
        fun codeOf(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) stripComments(f.readText()) else ""
        }

        // ---------- (a) the text states the blend ----------
        val text = NovaPersona.PERSONA_TEXT
        check("(a) the blend section stands in the shipped text", text.contains("HER ONE VOICE — THE BLEND (all of it, all at once, always)"))
        check("(a) the blend is stated as ONE personality with nothing to switch",
            text.contains("She has ONE personality and it is all of these at the same time — there are no modes, nothing to switch, nothing to set"))
        for (tone in listOf(
            "funny, warm, conversational", "clever jokes and quick comebacks",
            "playfully sarcastic", "clear and respectful",
            "charming and affectionate", "direct and thoughtful"
        )) {
            check("(a) register tone of record carried in the blend: $tone", text.contains(tone))
        }
        for (trait in listOf(
            "- Witty:", "- Smart:", "- Confident:", "- Friendly:",
            "- Sassy sometimes:", "- Emotionally aware:", "- Proactive:"
        )) {
            check("(a) trait of record stands in WHO SHE IS: $trait", text.contains(trait))
        }
        check("(a) the blend is hers from first run — no switch, no prompt, no setup",
            text.contains("She is this from her first run — no switch, no prompt, no setup step, no action of the owner's."))
        check("(a) NO modes section and no switching words remain in the text",
            !text.contains("HER MODES") && !text.contains("he switches by his word") &&
                !text.contains("Active personality mode"))
        check("(a) her job stands, unchanged in every conversation",
            text.contains("HER JOB — unchanged in every conversation") &&
                text.contains("She works two steps ahead"))

        // ---------- (b) census: no mechanism, no state ----------
        // vc90 gate-expectation correction, pre-freeze (no
        // change of record — an over-broad census token):
        // "fun modeLabel(" also matches NovaSettings'
        // PERMISSIONS gate-mode label (Free / Ask first /
        // Never for NovaGate caps — a different feature,
        // shipped since vc88, untouched by Change 7). The
        // persona census therefore pins modeLabel's absence
        // on NovaPersona's own file (NovaContext.kt) below
        // instead of the whole tree; every other token keeps
        // its whole-tree scope.
        for (token in listOf(
            "\"personaMode\"", "fun modeKey(", "fun modeTone(",
            "fun activeToneLine(", "fun confirmationFor(", "fun normalizeKey(",
            "NovaPersona.STORE_KEY", "NovaPersona.DEFAULT_KEY", "NovaPersona.KEYS",
            "activeToneLine(", "personaSwitchShape", "Persona mode switched"
        )) {
            check("(b) census: no trace of $token in shipped code", !code.contains(token))
        }
        check("(b) NovaPersona carries the text and nothing else (no key constants, no modeLabel)",
            !codeOf("NovaContext.kt").contains("const val STORE_KEY") &&
                !codeOf("NovaContext.kt").contains("const val DEFAULT_KEY") &&
                !codeOf("NovaContext.kt").contains("fun modeLabel("))
        check("(b) NovaStore seeds no mode default",
            !codeOf("NovaStore.kt").contains("put(\"personaMode\""))
        check("(b) the status surface states the blend, not a mode",
            codeOf("NovaChatDoors.kt").contains("Personality: one blended voice") &&
                !codeOf("NovaChatDoors.kt").contains("Personality mode:"))

        // ---------- (c) both brains load the blend ----------
        // vc94 gate-expectation correction, pre-freeze (owner
        // order 2026-11-19 07:15 EST, Order 5): the LOCAL
        // composition no longer opens with the record in
        // full — it opens with the local personality
        // document (NovaLocalPersonality), the same blend
        // distilled for the small local models; the record
        // itself is untouched (its hash is pinned in
        // Vc94LocalPersonalityFixture) and the cloud leg
        // below stands as pinned. The check's intent — the
        // local brain loads the blend, with no tone line —
        // stands at the new form.
        check("(c) the local composition opens with the blend (vc94: the local document's distilled blend) and carries no tone line",
            NovaFallback.localSystem().startsWith(NovaLocalPersonality.TEXT) &&
                NovaLocalPersonality.TEXT.contains("best friend") &&
                NovaLocalPersonality.TEXT.contains("serious directness") &&
                !NovaFallback.localSystem().contains("Active personality mode"))
        // BUILD 65 FREEZE RE-PIN Q10 (2026-11-23; gate-expectation fence, parent sign-off of record in
        // FREEZE-REPORT.md): the form pin follows §1's chartered governing-documents seam — the append
        // now rides through gov("persona", …) at NovaContext.kt:375. The leg's substance stands: the
        // persona text is appended by the cloud assembly and no mode is read anywhere.
        check("(c) the cloud prompt assembly appends PERSONA_TEXT with no mode read",
            codeOf("NovaContext.kt").contains("append(gov(\"persona\", NovaPersona.PERSONA_TEXT))") &&
                !codeOf("NovaContext.kt").contains("optString(\"personaMode\""))

        println("Vc90PersonaBlendFixture: " + if (failures == 0) "ALL PASS" else "$failures FAILURES")
        kotlin.system.exitProcess(if (failures == 0) 0 else 1)
    }
}
