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
        val fallbackSrc = src("project/src/com/nova/agent/NovaFallback.kt")
        val runnerSrc = src("project/src/com/nova/agent/NovaLfm3Runner.kt")
        val contextSrc = src("project/src/com/nova/agent/NovaContext.kt")

        // ---------- Change 1: driveClass catches drives ----------
        val drives = listOf(
            // vc107 re-point (design §6): the setup leg's
            // noun is now "linux" (W3a's NovaFallback
            // rewires); the Termux phrasings still classify
            // through the generic install legs, as W3a
            // verified — both forms stay pinned.
            "install linux",
            "Install Linux.",
            "please install linux",
            "set up her linux",
            "install termux",
            "Install Termux.",
            "please install termux",
            "set up the phone builder",
            "set up the phone builder for me",
            "can I build apps",
            "Can I build apps?",
            "can you build me a calculator app",
            "build me a calculator",
            "build me a calculator app",
            "connect my email",
            "download and install X",
            "download and install the app",
            "I want to build an app",
            "i need you to install termux",
            "run a build",
            "create an app",
            "set up my email account",
            "connect my gmail account"
        )
        for (d in drives) {
            val dc = NovaFallback.driveClass(d)
            check(
                "vc89 drive: driveClass catches \"$d\" as a queued class",
                dc != null && dc in NovaFallback.FB_QUEUED_CLASSES
            )
        }

        // ---------- Change 1: driveClass leaves local scope alone ----------
        val allowed = listOf(
            "write a poem",
            "write a story",
            "write an email",
            "write a poem about the sea",
            "summarize this",
            "summarize this article for me",
            "what is termux",
            "what is termux?",
            "how does an app work",
            "remember this",
            "remember this for later",
            "what time is it",
            "tell me a joke"
        )
        for (a in allowed) {
            check(
                "vc89 drive: driveClass does NOT catch \"$a\"",
                NovaFallback.driveClass(a) == null
            )
        }

        // ---------- Change 1: classify never parks a drive in chat/draft/memory ----------
        for (d in drives) {
            val cls = NovaFallback.classify(d, false)
            check(
                "vc89 classify: \"$d\" classifies $cls — never chat/draft/memory",
                cls != "chat" && cls != "draft" && cls != "memory" && cls in NovaFallback.FB_QUEUED_CLASSES
            )
        }
        check(
            "vc89 classify: the allowed local classes still classify as themselves",
            NovaFallback.classify("summarize this", false) == "summary" &&
                NovaFallback.classify("remember this", false) == "memory" &&
                NovaFallback.classify("what is termux", false) == "chat"
        )

        // ---------- Change 1: the engineAnswer gate (source pins) ----------
        val iEngine = fallbackSrc.indexOf("fun engineAnswer")
        val iGate = if (iEngine >= 0) fallbackSrc.indexOf("val driveCls = driveClass(userText)", iEngine) else -1
        val iStart = if (iEngine >= 0) fallbackSrc.indexOf("bridge.localBrainStart", iEngine) else -1
        check(
            "vc89 gate: engineAnswer computes driveClass(userText) before the engine start",
            iEngine >= 0 && iGate > iEngine && iStart > iGate
        )
        check(
            "vc89 gate: a drive ask is enqueued under its class and answered with the queue line, before the engine start",
            iGate >= 0 && fallbackSrc.indexOf("enqueue(userText, driveCls)", iGate) in (iGate until iStart) &&
                fallbackSrc.indexOf("return fbQueuedText(userText.take(80))", iGate) in (iGate until iStart)
        )
        check(
            "vc89 gate: classify consults driveClass before its chat fall-through",
            fallbackSrc.contains("driveClass(text)?.let { return it }")
        )

        // ---------- Change 1: her files first — RETIRED in vc90 ----------
        // vc90 gate-expectation retirement, pre-freeze (owner order
        // 2026-11-18 20:45 EST, vc90 Change 3b): the self-knowledge
        // corpus and its consult machinery are REMOVED root-and-branch,
        // so the vc89 "her files first" checks (promptWithSelfExcerpt /
        // selfConsultText / selfConsultApplies / SELF_EXCERPT_CAP) are
        // retired with the feature — replaced by the negative pin that
        // the machinery stays out of the fallback brain.
        check(
            // The census runs over comment-stripped code:
            // NovaFallback's own removal note names the struck
            // machinery in prose (as removal comments do
            // throughout the tree — cf. Vc90RemovalCensusFixture,
            // which strips for the same reason). The claim is
            // about CODE: no machinery remains.
            "vc90 3b: the local brain carries NO self-consult machinery (the corpus leg is out root-and-branch)",
            !stripComments(fallbackSrc).contains("promptWithSelfExcerpt") &&
                !stripComments(fallbackSrc).contains("selfConsultText") &&
                !stripComments(fallbackSrc).contains("NovaSelf") &&
                !stripComments(fallbackSrc).contains("consultSelf")
        )

        // ---------- Change 11: the local system composition ----------
        // vc90 gate-expectation correction, pre-freeze (owner order 2026-11-18 20:57 EST, Change 7): the switchable modes are OUT — localSystem() takes no mode key and appends no tone line; the composition is the blended PERSONA_TEXT, then the scope, then REACTION_PROMPT. The pins below are reworked to that truth; the underlying guarantee (personality of record FIRST and IN FULL on the local brain) is unchanged.
        // vc94 gate-expectation correction, pre-freeze (owner order 2026-11-19 07:15 EST, Order 5): the local brain's personality is now the LOCAL DOCUMENT (NovaLocalPersonality.TEXT — the same blend distilled for a small model), NOT the record in full; the record is untouched and remains the bigger brains' text (its hash is pinned in Vc94LocalPersonalityFixture). The pins below are reworked to that truth; the surviving guarantee is personality FIRST on the local brain, then the scope, then REACTION_PROMPT, one composition, no tone line.
        val sys = NovaFallback.localSystem()
        check(
            "vc94 persona: the local system STARTS with the local personality document, whole and first",
            sys.startsWith(NovaLocalPersonality.TEXT)
        )
        val iScope = sys.indexOf(NovaFallback.LOCAL_SCOPE)
        val iReact = sys.indexOf(NovaChat.REACTION_PROMPT)
        check(
            "vc94 persona: order is the local document, then the scope, then REACTION_PROMPT — no tone line anywhere",
            iScope > NovaLocalPersonality.TEXT.length && iReact > iScope &&
                !sys.contains("Active personality mode")
        )
        check(
            "vc94 persona: the one composition carries the blend (best friend / wit / sass / polish / romantic warmth / serious directness, two steps ahead) and there is no second composition",
            sys.contains("best friend") && sys.contains("quick wit") &&
                sys.contains("playful sass") && sys.contains("professional polish") &&
                sys.contains("romantic warmth") && sys.contains("serious directness") &&
                sys.contains("two steps ahead") &&
                NovaFallback.localSystem() == sys
        )
        check(
            "vc89 scope: the scope text states READ / WRITE / SUMMARIZE as the whole local job",
            NovaFallback.LOCAL_SCOPE.contains("READ, WRITE, SUMMARIZE") &&
                sys.contains("READ, WRITE, SUMMARIZE")
        )
        check(
            "vc89 scope: READ covers ALL documents — long ones read in parts and summarized, never refused for being long or a document",
            NovaFallback.LOCAL_SCOPE.contains("READ means ALL documents") &&
                NovaFallback.LOCAL_SCOPE.contains("read in parts and summarized") &&
                NovaFallback.LOCAL_SCOPE.contains("never refused for being long or for being a document")
        )
        check(
            // CHAT-RENDER FREEZE RE-PIN (2026-11-22, gate-expectation correction, pre-freeze): the owner's TURN GATE (his texts 2026-11-22 10:34 + 10:36 EST) superseded the files-first order — its conflict cleanup rewrote this scope passage to the gate's form (the lane fence records it as the one true override in the prompt set). The pin follows the gate.
            "vc89 scope: the turn gate holds on the local brain — straight answers first, scoped reads in the gate's short-circuit order",
            NovaFallback.LOCAL_SCOPE.contains("The turn gate holds on this brain too") &&
                NovaFallback.LOCAL_SCOPE.contains("active chat, memory, conversations, phone storage last") &&
                !NovaFallback.LOCAL_SCOPE.contains("HER OWN FILES COME FIRST")
        )
        check(
            "vc89 scope: no self-install offer, on any brain; drives wait for her full brain, said in one plain line",
            NovaFallback.LOCAL_SCOPE.contains("NEVER offer the owner a self-install option") &&
                NovaFallback.LOCAL_SCOPE.contains("install-it-yourself / pre-installed choice, on any brain") &&
                NovaFallback.LOCAL_SCOPE.contains("they wait for your full brain")
        )
        check(
            "vc89 scope: the vc83 floor duties survive inside the new composition (closing suggestion / standing watch / ready-words)",
            NovaFallback.LOCAL_SCOPE.contains("Close every report of finished work with one suggestion") &&
                NovaFallback.LOCAL_SCOPE.contains("Watch what comes in against the owner's open goals and ideas") &&
                NovaFallback.LOCAL_SCOPE.contains("give them the actual words, ready to send or say as-is")
        )
        // vc108 Leg 4 re-pin (pre-freeze, chartered — LEG4-
        // INSPECTION §2.4): engineAnswer's start call composes
        // through localSystemWithTools(ctx) since Leg 4 — which
        // IS localSystem(ctx) byte-identical while the LFM3 tool
        // route is dark, appending the LOCAL seat's declarations
        // only when that gate is open. The wiring truth below is
        // unchanged (the engine starts from the one blended
        // composition); the needle names the composing call and
        // pins that it is built on localSystem(ctx).
        check(
            "vc89 persona wiring: engineAnswer starts the engine with localSystem(ctx) — the one blended composition (vc108: composed via localSystemWithTools)",
            fallbackSrc.contains("bridge.localBrainStart(p, localSystemWithTools(ctx), prompt)") &&
                fallbackSrc.contains("val base = localSystem(ctx)")
        )
        check(
            "vc89 persona wiring: NovaLfm3Runner.Input's default system is the composed localSystem, not the bare LM_SYSTEM",
            runnerSrc.contains("val system: String = NovaFallback.localSystem()") &&
                !runnerSrc.contains("val system: String = NovaFallback.LM_SYSTEM")
        )
        check(
            "vc89 compat: LM_SYSTEM itself still stands (the toolcall gate builds on it) and still carries the floor duties",
            NovaFallback.LM_SYSTEM.contains("Close every report of finished work") &&
                NovaFallback.LM_SYSTEM.contains("give him the actual words")
        )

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
