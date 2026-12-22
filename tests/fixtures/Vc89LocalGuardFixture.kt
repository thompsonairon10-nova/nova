package com.nova.agent

import java.io.File

/**
 * vc89 local-guard fixture — owner orders 2026-11-18
 * 17:00 / 17:38–17:39 EST (Changes 1 + 11), pinned against
 * the real seams.
 *
 * CHANGE 1 — the local-brain guardrail, in code:
 *  NovaFallback.driveClass catches DRIVE asks in any
 *  phrasing (imperative or interrogative) — build/create
 *  an app for real execution, installs, set up a
 *  service/builder/account connection, connect a service,
 *  run a build, Termux setup — and does NOT catch drafts
 *  ("write a poem/story/email"), summaries, knowledge
 *  questions ("what is termux", "how does an app work")
 *  or memory asks ("remember this"). classify never
 *  returns chat/draft/memory for a drive ask, and
 *  engineAnswer's source carries the drive gate (enqueue
 *  + the queue line) BEFORE the engine start — the one
 *  door both local legs pass through.
 *  Her-files-first is pinned on the pure seams:
 *  selfExcerpt (relevance + the 1200-char cap),
 *  promptWithSelfExcerpt (the label + the prepend, prompt
 *  unchanged when the consult finds nothing) and
 *  selfConsultApplies (short asks only).
 *
 * CHANGE 11 — personality FIRST on local:
 *  NovaFallback.localSystem composes the personality
 *  first (vc89/90: PERSONA_TEXT in full; vc94 Order 5:
 *  the local personality document, NovaLocalPersonality —
 *  the record itself untouched), then the Change-1
 *  scope text (READ / WRITE / SUMMARIZE; ALL documents;
 *  her files first; no self-install offer; the vc83 floor
 *  duties carried forward), then REACTION_PROMPT. The
 *  composition is pinned at both local system-prompt
 *  sites (engineAnswer's localSystem(ctx) call and
 *  NovaLfm3Runner.Input's default), LM_SYSTEM survives
 *  for compatibility, and NovaContext's cloud prompt
 *  carries the no-self-install passage.
 *
 * Usage: Vc89LocalGuardFixture <tempdir> <tree-root>
 */
object Vc89LocalGuardFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        fun src(rel: String) = File(tree, rel).readText()

        // Comment stripper (mirrors Vc90RemovalCensusFixture):
        // block comments nest, line comments end at newline.
        fun stripComments(srcText: String): String {
            val out = StringBuilder()
            var i = 0
            var depth = 0
            var lineComment = false
            while (i < srcText.length) {
                val c = srcText[i]
                val n = if (i + 1 < srcText.length) srcText[i + 1] else ' '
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
        val contextSrc = src("project/src/com/nova/agent/NovaContext.kt")

        // ---------- vc212 retirement / active-prompt preservation ----------
        // NovaFallback/NovaLocalPersonality/LFM3 local brain were removed (vc212/RP-212-9).
        // Preserve guardrail intent without restoring retired systems:
        // active prompt/context must keep READ/WRITE/SUMMARIZE scope, turn-gate,
        // no-self-install rule, and floor duties; retired local composition files stay absent.
        val persona = NovaPersona.PERSONA_TEXT
        val fallbackFile = File(tree, "project/src/com/nova/agent/NovaFallback.kt")
        val localPersonalityFile = File(tree, "project/src/com/nova/agent/NovaLocalPersonality.kt")
        val lfm3RunnerFile = File(tree, "project/src/com/nova/agent/NovaLfm3Runner.kt")
        val promptFile = File(tree, "project/src/com/nova/agent/NovaPrompt.kt")
        val activePromptSrc = (if (promptFile.exists()) promptFile.readText() else "") + "\n" + contextSrc
        check("vc212: retired local-brain composition files are absent",
            !fallbackFile.exists() && !localPersonalityFile.exists() && !lfm3RunnerFile.exists())
        check("vc212: persona blend remains source of truth (no mode line)",
            persona.contains("best friend") && persona.contains("witty") &&
                persona.contains("playfully sassy") && persona.contains("serious directness") &&
                persona.contains("Proactive:") && !persona.contains("Active personality mode"))
        check("vc89 guardrails survive in active prompt/context source",
            activePromptSrc.contains("READ, WRITE, SUMMARIZE") &&
                activePromptSrc.contains("read in parts and summarized") &&
                activePromptSrc.contains("never refused for being long or for being a document") &&
                activePromptSrc.contains("The turn gate holds on this brain too") &&
                activePromptSrc.contains("active chat, memory, conversations, phone storage last") &&
                activePromptSrc.contains("NEVER offer the owner a self-install option") &&
                activePromptSrc.contains("Close every report of finished work with one suggestion") &&
                activePromptSrc.contains("give them the actual words, ready to send or say as-is"))

        // ---------- Change 1 (cloud leg): NovaContext's no-self-install passage ----------
        val iNoOffer = contextSrc.indexOf("No self-install offers (never break this)")
        check(
            "vc89 cloud: NovaContext carries the no-self-install passage — never a self-install / install-it-yourself / pre-installed offer, she drives setup herself in chat",
            iNoOffer >= 0 &&
                contextSrc.substring(iNoOffer, minOf(iNoOffer + 700, contextSrc.length))
                    .contains("install-it-yourself / pre-installed choice") &&
                contextSrc.substring(iNoOffer, minOf(iNoOffer + 700, contextSrc.length))
                    .contains("drive yourself in chat")
        )
        check(
            "vc89 cloud: the passage sits beside the Builder truth passage",
            iNoOffer > contextSrc.indexOf("Builder truth (never break this)") &&
                contextSrc.indexOf("Builder truth (never break this)") >= 0
        )

        if (failures == 0) {
            println("VC89-LOCAL-GUARD FIXTURE: ALL PASS")
        } else {
            println("VC89-LOCAL-GUARD FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
