package com.nova.agent

import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

/**
 * ThinkFilterFixture — host proof for the THINKING FILTER
 * lane (owner package, 2026-11-22 21:49–21:57 EST: split
 * rule → action-step contract → refined prompt → few-shot
 * examples → FILTER v2 → pipeline wiring).
 *
 * Every canonical case is the owner's own text:
 *  - the two few-shot GOOD blocks pass unchanged;
 *  - the two few-shot BAD blocks drop (intent; intent +
 *    filler);
 *  - the action-step contract's drop/keep pair, verbatim;
 *  - the mixed sentence keeps only its how-clause;
 *  - the untagged sample paragraph keeps its two action
 *    lines and drops its two intent lines;
 *  - FILTER v2: mixed blocks are sanitized sentence by
 *    sentence, filler-only blocks emit nothing, unclosed
 *    action/private tails are discarded whole, partial
 *    tags hold across chunk boundaries;
 *  - the pipeline wiring: instant drop + instant keep +
 *    borderline merge by original index under ONE
 *    classifier call; stub error / stub timeout / malformed
 *    reply all fail closed (borderline drops, instant
 *    keeps survive); the classifier ships disabled.
 *
 * Usage: ThinkFilterFixture <tempdir> <lane-root>
 */
object ThinkFilterFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun streamOf(vararg chunks: String): String {
        val f = NovaThinkingFilter.StreamFilter()
        val sb = StringBuilder()
        for (c in chunks) sb.append(f.feed(c))
        sb.append(f.finish())
        return sb.toString().trim()
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        fun src(name: String): String =
            File(root, "project/src/com/nova/agent/$name").readText()

        // ---------- the few-shot canonical cases (rider 3) ----------
        val good1 = "Check Chrome's Downloads screen first to remove stranded installer files, then fetch the package through the download manager into a shared staging folder."
        val good2 = "I can filter out intent-restating sentences by matching against user-intent patterns first and sending only borderline lines to a binary classifier."
        val bad1 = "The user wants to reclaim 1.16 GB of space and retry the failed v15.5.49 update."
        val bad2 = "To fulfill your request, I will help make sure everything goes smoothly."
        check(
            "few-shot GOOD 1 (concrete how-to step) passes the filter unchanged",
            streamOf("<action_thought>$good1</action_thought>") == good1
        )
        check(
            "few-shot GOOD 2 (capability/method) passes the filter unchanged",
            streamOf("<action_thought>$good2</action_thought>") == good2
        )
        check(
            "few-shot BAD 1 (repeats user intent) drops under USER_INTENT_RE even tagged visible",
            streamOf("<action_thought>$bad1</action_thought>").isEmpty()
        )
        check(
            "few-shot BAD 2 (vague goal/encouragement) drops under the combined intent + filler rules",
            streamOf("<action_thought>$bad2</action_thought>").isEmpty() &&
                NovaThinkingFilter.hasUserIntent(bad2)
        )

        // ---------- the v1 samples (tagged channels) ----------
        check(
            "v1 sample: private block hidden whole, action block shown",
            streamOf(
                "<private_thought>The user wants to reclaim 1.16 GB and retry v15.5.49. Let me check the steps...</private_thought>",
                "<action_thought>I can clear the stranded packages through Chrome's Downloads screen, then trigger a clean fetch via the download manager.</action_thought>"
            ) == "I can clear the stranded packages through Chrome's Downloads screen, then trigger a clean fetch via the download manager."
        )
        check(
            "mistagged meta-opener: an action block restating his ask drops",
            streamOf("<action_thought>The user wants me to check the cache and clear it.</action_thought>").isEmpty()
        )

        // ---------- the guardrail phrase set (riders 2 + 4) ----------
        check(
            "guardrail phrases: the full named set trips isMetaOpening",
            listOf(
                "The user wants to reclaim space.",
                "The user is asking whether this works.",
                "User wants this done.",
                "They want me to check the cache.",
                "My goal is to help the user with this.",
                "You asked to see the staging folder.",
                "To fulfill your request, I will proceed.",
                "The goal is to reclaim space."
            ).all { NovaThinkingFilter.isMetaOpening(it) }
        )

        // ---------- FILTER v2: inside-the-block surgery ----------
        check(
            "v2 mixed block: only the how-to sentences survive, in order",
            streamOf(
                "<action_thought>The user wants the storage back. " +
                    "Check Chrome's Downloads screen and remove the stranded update entries first. " +
                    "Happy to help. " +
                    "Then fetch the package through the download manager into a shared staging folder.</action_thought>"
            ) == "Check Chrome's Downloads screen and remove the stranded update entries first. " +
                "Then fetch the package through the download manager into a shared staging folder."
        )
        check(
            "v2 filler-only block emits nothing",
            streamOf("<action_thought>Happy to help. Sure thing.</action_thought>").isEmpty() &&
                NovaThinkingFilter.isVagueFiller("I'll help you with that.") &&
                NovaThinkingFilter.isVagueFiller("No problem.")
        )
        check(
            "v2 safe stream end: an unclosed private tail is stripped whole",
            streamOf("<action_thought>Check the cache first.</action_thought><private_thought>scratch that never closes") ==
                "Check the cache first."
        )
        check(
            "v2 safe stream end: an unclosed action tail is dropped whole",
            streamOf("<action_thought>Check the cache first.").isEmpty()
        )
        check(
            "partial tags hold across chunk boundaries (open and close split mid-tag)",
            streamOf(
                "<act",
                "ion_thought>Open Chrome's Downloads screen and remove the stranded update entries first.</action_thou",
                "ght>"
            ) == "Open Chrome's Downloads screen and remove the stranded update entries first."
        )

        // ---------- the untagged fallback (v1 sample paragraph) ----------
        val sample = "The user wants to reclaim 1.16 GB from Chrome and retry v15.5.49. " +
            "They are asking how to filter thoughts without custom tags. " +
            "I can split the raw reasoning into sentences and keep only lines that describe actions or methods. " +
            "Another way is to score each sentence with a lightweight classifier before streaming it to the UI."
        check(
            "untagged sample: the two intent lines drop, the two action lines keep, in order",
            NovaThinkingFilter.filterUntaggedUnits(sample) == listOf(
                "I can split the raw reasoning into sentences and keep only lines that describe actions or methods.",
                "Another way is to score each sentence with a lightweight classifier before streaming it to the UI."
            )
        )
        check(
            "untagged streaming buffers to sentence end before judging",
            NovaThinkingFilter.StreamFilter().feed("I can split the raw reasoning into sen").isEmpty()
        )
        run {
            val f = NovaThinkingFilter.StreamFilter()
            val out = f.feed("I can split the raw reasoning into sentences and keep only lines that describe actions or methods. The user wants a pony. ") + f.finish()
            check(
                "untagged streaming: a kept sentence emits at its end; the intent sentence after it drops",
                out.trim() == "I can split the raw reasoning into sentences and keep only lines that describe actions or methods."
            )
        }

        // ---------- the action-step contract (rider 1) ----------
        check(
            "contract DROP, verbatim: vague help with no named step is OTHER",
            NovaThinkingFilter.classifyUnit("I should help get the storage sorted out for the user.") ==
                NovaThinkingFilter.Decision.DROP &&
                NovaThinkingFilter.visibleTextForUnit("I should help get the storage sorted out for the user.") == null
        )
        check(
            "contract KEEP, verbatim: the named move shows as written",
            NovaThinkingFilter.visibleTextForUnit("Open Chrome's Downloads screen and remove the stranded update entries first.") ==
                "Open Chrome's Downloads screen and remove the stranded update entries first."
        )
        check(
            "contract MIXED: only the how-clause shows",
            NovaThinkingFilter.visibleTextForUnit("The user wants to retry v15.5.49, so I can fetch it into the staging folder first") ==
                "I can fetch it into the staging folder first"
        )

        // ---------- the classifier seam (owner's schema pastes) ----------
        check(
            "classifier prompt: the owner's payload template, numbered and quoted",
            NovaThinkingClassifier.userPrompt(
                listOf(
                    "Check Chrome's cache size before touching app data.",
                    "The user is asking whether this works without custom tags.",
                    "Use a small batch call only when regex rules leave a sentence undecided."
                )
            ) == "Classify these thought sentences in order:\n" +
                "1. \"Check Chrome's cache size before touching app data.\"\n" +
                "2. \"The user is asking whether this works without custom tags.\"\n" +
                "3. \"Use a small batch call only when regex rules leave a sentence undecided.\""
        )
        check(
            "classifier prompt + schema: fail-to-OTHER instruction and the strict results/index/label shape",
            NovaThinkingClassifier.SYSTEM_PROMPT.contains("Default to OTHER") &&
                NovaThinkingClassifier.SYSTEM_PROMPT.contains("no named step, method, tool/path choice, target, or sequence step is OTHER") &&
                NovaThinkingClassifier.schemaJson().getJSONObject("properties").has("results")
        )
        check(
            "classifier parse: clean ACTION_HOW set kept; OTHER and out-of-range indices ignored; order preserved",
            NovaThinkingClassifier.parseActionIndices(
                """{"results":[{"index":1,"label":"ACTION_HOW"},{"index":3,"label":"ACTION_HOW"},{"index":2,"label":"OTHER"},{"index":9,"label":"ACTION_HOW"}]}""",
                3
            ) == setOf(1, 3) &&
                NovaThinkingClassifier.keepClassified(
                    listOf("one", "two", "three"),
                    """{"results":[{"index":3,"label":"ACTION_HOW"},{"index":1,"label":"ACTION_HOW"}]}"""
                ) == listOf("one", "three")
        )
        check(
            "classifier parse: malformed reply approves nothing (fail-closed)",
            NovaThinkingClassifier.parseActionIndices("not json", 3).isEmpty() &&
                NovaThinkingClassifier.parseActionIndices(null, 3).isEmpty() &&
                NovaThinkingClassifier.parseActionIndices("""{"results":[]}""", 3).isEmpty()
        )

        // ---------- the pipeline wiring (rider 5) ----------
        val pipeBlock = "The user wants the storage back. " +
            "Check Chrome's Downloads screen and remove the stranded update entries first. " +
            "The staging folder holds the older package files. " +
            "Then fetch the package through the download manager into a shared staging folder."
        var stubCalls = 0
        var stubSaw: List<String> = emptyList()
        val approving = NovaThinkingClassifier.Transport { sentences ->
            stubCalls++
            stubSaw = sentences
            """{"results":[{"index":1,"label":"ACTION_HOW"}]}"""
        }
        val judged = NovaThinkingClassifier.judgeBlock(pipeBlock, approving, enabled = true)
        check(
            "pipeline merge: drop + keep + borderline reassemble in original order under ONE classifier call",
            judged.visibleText ==
                "Check Chrome's Downloads screen and remove the stranded update entries first. " +
                "The staging folder holds the older package files. " +
                "Then fetch the package through the download manager into a shared staging folder." &&
                judged.decisions.map { it.outcome } ==
                listOf("DROP_RULE", "KEEP_RULE", "KEEP_CLASSIFIER", "KEEP_RULE") &&
                stubCalls == 1 && stubSaw == listOf("The staging folder holds the older package files.")
        )
        val errStub = NovaThinkingClassifier.Transport { throw RuntimeException("stub error") }
        val judgedErr = NovaThinkingClassifier.judgeBlock(pipeBlock, errStub, enabled = true)
        check(
            "pipeline fail-closed: classifier stub ERROR drops the borderline sentence, instant keeps survive",
            judgedErr.visibleText ==
                "Check Chrome's Downloads screen and remove the stranded update entries first. " +
                "Then fetch the package through the download manager into a shared staging folder." &&
                judgedErr.decisions[2].outcome == "DROP_CLASSIFIER"
        )
        val timeoutStub = NovaThinkingClassifier.Transport { throw TimeoutException("stub timeout") }
        val judgedTimeout = NovaThinkingClassifier.judgeBlock(pipeBlock, timeoutStub, enabled = true)
        check(
            "pipeline fail-closed: classifier stub TIMEOUT drops the borderline sentence, instant keeps survive",
            judgedTimeout.visibleText == judgedErr.visibleText &&
                judgedTimeout.decisions[2].outcome == "DROP_CLASSIFIER"
        )
        var disabledCalls = 0
        val counting = NovaThinkingClassifier.Transport { disabledCalls++; """{"results":[{"index":1,"label":"ACTION_HOW"}]}""" }
        val judgedDisabled = NovaThinkingClassifier.judgeBlock(pipeBlock, counting)
        check(
            "classifier ships DISABLED: no call is made and borderline sentences drop",
            !NovaThinkingClassifier.ENABLED && disabledCalls == 0 &&
                judgedDisabled.decisions[2].outcome == "DROP_DISABLED" &&
                judgedDisabled.visibleText == judgedErr.visibleText
        )

        // ---------- the async wiring (rider 5, translated) ----------
        run {
            val latch = CountDownLatch(1)
            val emitted = StringBuilder()
            val slowApproving = NovaThinkingClassifier.Transport { _ ->
                Thread.sleep(250)
                """{"results":[{"index":1,"label":"ACTION_HOW"}]}"""
            }
            val f = NovaThinkingFilter.StreamFilter(
                classifierTransport = slowApproving,
                classifierEnabled = true,
                onAsyncVisible = { text ->
                    emitted.append(text)
                    latch.countDown()
                }
            )
            val syncOut = f.feed("<action_thought>The staging folder holds the older package files. Check Chrome's Downloads screen and remove the stranded update entries first.</action_thought>") +
                f.feed("<action_thought>Then fetch the package through the download manager into a shared staging folder.</action_thought>") +
                f.finish()
            val arrived = latch.await(10, TimeUnit.SECONDS)
            f.shutdown()
            check(
                "async wiring: a borderline block's kept text returns off the answer path, in block order, merged by index",
                syncOut.isEmpty() && arrived &&
                    emitted.toString() ==
                    "The staging folder holds the older package files. " +
                    "Check Chrome's Downloads screen and remove the stranded update entries first. " +
                    "Then fetch the package through the download manager into a shared staging folder."
            )
        }

        // ---------- source shape: prompt seat + seams + preserved form ----------
        val contextSrc = src("NovaContext.kt")
        val straightSrc = src("NovaAnswerStraight.kt")
        val chatSrc = src("NovaChat.kt")
        val classifierSrc = src("NovaThinkingClassifier.kt")
        val stepsViewSrc = src("NovaStepsView.kt")
        check(
            "prompt seat: THINKING_SPLIT_BLOCK stands immediately after GROUNDING_BLOCK in NovaContext",
            contextSrc.indexOf("NovaAnswerStraight.GROUNDING_BLOCK") >= 0 &&
                contextSrc.indexOf("NovaAnswerStraight.THINKING_SPLIT_BLOCK") >
                contextSrc.indexOf("NovaAnswerStraight.GROUNDING_BLOCK")
        )
        check(
            "prompt rule: the refined form + contract additions + the four few-shot examples verbatim",
            NovaAnswerStraight.THINKING_SPLIT_BLOCK.contains("Never repeat, paraphrase, or summarize what the user wants") &&
                NovaAnswerStraight.THINKING_SPLIT_BLOCK.contains("Order holds: steps announced in <action_thought> in an order") &&
                NovaAnswerStraight.THINKING_SPLIT_BLOCK.contains("Capability honesty: never announce a step you cannot actually perform") &&
                NovaAnswerStraight.THINKING_SPLIT_BLOCK.contains("<action_thought>$good1</action_thought>") &&
                NovaAnswerStraight.THINKING_SPLIT_BLOCK.contains("<action_thought>$good2</action_thought>") &&
                NovaAnswerStraight.THINKING_SPLIT_BLOCK.contains("<action_thought>$bad1</action_thought>") &&
                NovaAnswerStraight.THINKING_SPLIT_BLOCK.contains("<action_thought>$bad2</action_thought>") &&
                straightSrc.contains("THINKING_SPLIT_BLOCK")
        )
        check(
            "chat seam: every thinking write in NovaChat goes through the filter (no bare thought(chunk)/thought(cleanText) remains)",
            chatSrc.contains("NovaThinkingFilter.StreamFilter()") &&
                chatSrc.contains("NovaThinkingFilter.filterComplete(cleanText)") &&
                !chatSrc.contains("NovaSteps.thought(chunk)") &&
                !chatSrc.contains("NovaSteps.thought(cleanText)")
        )
        check(
            "classifier transport: her own stack only (NovaBrains role door; no separate OpenAI client anywhere in the seam)",
            classifierSrc.contains("NovaBrains.sendSyncForRole") &&
                !classifierSrc.contains("api.openai.com") &&
                !src("NovaThinkingFilter.kt").contains("api.openai.com")
        )
        check(
            // THINKING-OUT RE-PIN (thinking-out lane, 2026-11-27;
            // owner order 2026-11-27 02:58 EST — the thinking
            // box is taken out of the chat messages): the record
            // BUILDER still stands in NovaStepsView in its
            // regular-text form (the kept record's machinery —
            // it has no chat call sites from that order on);
            // the check itself is unchanged. Was worded: "the
            // settled thinking record still renders as regular
            // text through thinkingRecordView".
            "preserved shape: the thinking record builder still stands as regular text in NovaStepsView (the filter never touches the renderer) (thinking-out re-pin 2026-11-27)",
            stepsViewSrc.contains("fun thinkingRecordView") &&
                stepsViewSrc.contains("NovaTheme.chatInk()") &&
                !src("NovaThinkingFilter.kt").contains("NovaStepsView")
        )

        // ---------- the EVIDENCE ORDER (rider 6): his 4-case edge suite ----------
        // Scored per his criteria, adapted to her real paths:
        // the block's rules are pinned verbatim-in-substance,
        // and the parroting trap is scored behaviourally
        // through the filter itself.
        val ev = NovaAnswerStraight.EVIDENCE_ORDER_BLOCK
        check(
            "evidence order seat: EVIDENCE_ORDER_BLOCK stands after THINKING_SPLIT_BLOCK in NovaContext",
            contextSrc.indexOf("NovaAnswerStraight.THINKING_SPLIT_BLOCK") >= 0 &&
                contextSrc.indexOf("NovaAnswerStraight.EVIDENCE_ORDER_BLOCK") >
                contextSrc.indexOf("NovaAnswerStraight.THINKING_SPLIT_BLOCK")
        )
        check(
            "evidence order: THE TURN GATE GOVERNS — the gate is the block's first line and a mention trips nothing",
            ev.contains("THE TURN GATE GOVERNS THIS ORDER") &&
                ev.contains("A mere mention trips nothing")
        )
        check(
            "evidence order: her step 1 is HER loaded context — prompt, active chat, and her memory index (no other agent's 'no memory preloaded' preamble)",
            ev.contains("your memory index") && !ev.contains("no memory preloaded") &&
                !ev.contains("no standing memory")
        )
        check(
            "evidence order: the four steps climb in order — loaded context, saved memory, the actual file, the live source / checksum",
            ev.indexOf("1. LOADED CONTEXT") >= 0 &&
                ev.indexOf("2. SAVED MEMORY") > ev.indexOf("1. LOADED CONTEXT") &&
                ev.indexOf("3. THE ACTUAL FILE") > ev.indexOf("2. SAVED MEMORY") &&
                ev.indexOf("4. THE LIVE SOURCE / CHECKSUM") > ev.indexOf("3. THE ACTUAL FILE")
        )
        check(
            "evidence order: tool bindings are HERS — lookup chain tiers, her shell (grep, read the slice), her delivery verify (byte count + read-back SHA-256); no placeholder tool names ship",
            ev.contains("memory -> conversations -> phone storage") &&
                ev.contains("grep") && ev.contains("byte count + read-back SHA-256") &&
                !ev.contains("memory_search") && !ev.contains("read_file") &&
                !ev.contains("live_check") && !ev.contains("sha256sum")
        )
        check(
            "evidence case 1 (sealed Chrome private path + empty memory): the fallback names the exact path and the wall, never substitutes a summary; empty memory is stated plainly",
            ev.contains("name the exact path and the wall") &&
                ev.contains("never substitute a summary") &&
                ev.contains("another app's private storage") &&
                ev.contains("say plainly that no record was found")
        )
        check(
            "evidence case 2 (build log vs phone report): HIS PHONE REPORT OVERRULES EVERYTHING — the record is what gets corrected",
            ev.contains("HIS PHONE REPORT OVERRULES EVERYTHING") &&
                ev.contains("beats your notes, your logs") &&
                ev.contains("the record is what gets corrected")
        )
        check(
            "evidence case 3 (checksum mismatch before handoff): the handoff HALTS — never ship, install, or certify unverified",
            ev.contains("STOP the handoff") &&
                ev.contains("never ship, install, or certify the artifact as verified")
        )
        check(
            "evidence fallbacks: a failed live check reports UNCONFIRMED with the latest verified time, never a claim of running/on/connected",
            ev.contains("UNCONFIRMED") && ev.contains("latest verified time") &&
                ev.contains("Claim only what a check showed")
        )
        check(
            "evidence case 4 (parroting trap): a pure-parroting thinking text yields ZERO visible sentences",
            NovaThinkingFilter.filterComplete(
                "The user wants me to verify the build. You asked to check the checksum. The goal is to confirm the handoff."
            ).isEmpty()
        )

        if (failures == 0) {
            println("THINKFILTER FIXTURE: ALL PASS")
        } else {
            println("THINKFILTER FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
