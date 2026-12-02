package com.nova.agent

import java.io.File

/**
 * VcChatRenderFixture — host proof for the CHAT RENDER lane
 * (owner orders 2026-11-22 09:55–10:06 EST):
 *
 *  A. NovaSyntax — the semantic tokenizer: representative
 *     Kotlin (keyword / function / type / string / number /
 *     comment), Python (keyword / function / comment), JSON
 *     (keys as TYPE, values in kind), the unknown-language
 *     honest fallback (one PLAIN run), and the coverage
 *     invariant (runs contiguous, covering the whole text).
 *  B. NovaMark.spanPlan — the pure plan apply() renders:
 *     markup + bare links planned with their targets; inline
 *     code planned as code with semantic runs and never
 *     linkified; fenced blocks planned as block code with
 *     their language; bold standing.
 *  C. NovaLiveDiff — the diff (LCS alignment), the stream
 *     state machine at reading pace (LINE_MS = 2000; line k
 *     visible at start + k×2000), the "Correcting the diff"
 *     step constant, the record round-trip, and the settle
 *     consume (streams → the message rider; a second consume
 *     is empty — no duplicate record).
 *  D. Source pins — every render path wears linkInk (no
 *     setLinkTextColor(theme.accent) anywhere; NovaMark's
 *     overlay is linkInk, not accent); the note branch routes
 *     through the linkified body; the settle seam consumes
 *     NovaLiveDiff; the theme carries linkInk + syntaxColor;
 *     the chat document states the new truth.
 *
 * NOT proven here (device legs, named in the lane's
 * FINAL-REPORT): the actual blue against the bubble on his
 * handset in both modes, taps firing intents from notes,
 * the live pacing as seen on screen.
 *
 * Usage: VcChatRenderFixture [tempdir] [laneRoot]
 */
object VcChatRenderFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) { passes++; println("PASS $name") }
        else { failures++; println("FAIL $name") }
    }

    private fun kindOf(runs: List<NovaSyntax.Run>, code: String, needle: String): NovaSyntax.Kind? {
        val at = code.indexOf(needle)
        if (at < 0) return null
        return runs.firstOrNull { at >= it.start && at < it.end }?.kind
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val lane = args.firstOrNull { File(it, "project/src/com/nova/agent/NovaMark.kt").exists() }
            ?: "/home/hatch/workspace/nova-chatrender/tree"

        // ---------- A. NovaSyntax ----------
        val kt = "fun loadSteps(count: Int): String {\n    // read the label\n    val label = steps.getOrNull(count)?.title ?: \"Working\"\n    return label + 42\n}"
        val ktRuns = NovaSyntax.runs(kt, "kotlin")
        check("A1 kotlin: 'fun' is KEYWORD", kindOf(ktRuns, kt, "fun") == NovaSyntax.Kind.KEYWORD)
        check("A2 kotlin: 'loadSteps' is FUNCTION", kindOf(ktRuns, kt, "loadSteps") == NovaSyntax.Kind.FUNCTION)
        check("A3 kotlin: 'Int' is TYPE", kindOf(ktRuns, kt, "Int") == NovaSyntax.Kind.TYPE)
        check("A4 kotlin: 'String' is TYPE", kindOf(ktRuns, kt, "String") == NovaSyntax.Kind.TYPE)
        check("A5 kotlin: comment is COMMENT", kindOf(ktRuns, kt, "read the label") == NovaSyntax.Kind.COMMENT)
        check("A6 kotlin: 'val' is KEYWORD", kindOf(ktRuns, kt, "val") == NovaSyntax.Kind.KEYWORD)
        check("A7 kotlin: 'getOrNull' is FUNCTION", kindOf(ktRuns, kt, "getOrNull") == NovaSyntax.Kind.FUNCTION)
        check("A8 kotlin: string is STRING", kindOf(ktRuns, kt, "Working") == NovaSyntax.Kind.STRING)
        check("A9 kotlin: '42' is NUMBER", kindOf(ktRuns, kt, "42") == NovaSyntax.Kind.NUMBER)
        check("A10 kotlin: 'return' is KEYWORD", kindOf(ktRuns, kt, "return") == NovaSyntax.Kind.KEYWORD)

        val py = "def solve(items):\n    total = len(items)  # count them\n    return total"
        val pyRuns = NovaSyntax.runs(py, "python")
        check("A11 python: 'def' is KEYWORD", kindOf(pyRuns, py, "def") == NovaSyntax.Kind.KEYWORD)
        check("A12 python: 'solve' is FUNCTION", kindOf(pyRuns, py, "solve") == NovaSyntax.Kind.FUNCTION)
        check("A13 python: comment is COMMENT", kindOf(pyRuns, py, "count them") == NovaSyntax.Kind.COMMENT)
        check("A14 python: 'len' is FUNCTION", kindOf(pyRuns, py, "len") == NovaSyntax.Kind.FUNCTION)
        check("A15 python: 'return' is KEYWORD", kindOf(pyRuns, py, "return") == NovaSyntax.Kind.KEYWORD)

        val js = "const name = \"nova\";\nconsole.log(name);"
        val jsRuns = NovaSyntax.runs(js, "javascript")
        check("A16 js: 'const' is KEYWORD", kindOf(jsRuns, js, "const") == NovaSyntax.Kind.KEYWORD)
        check("A17 js: string is STRING", kindOf(jsRuns, js, "nova") == NovaSyntax.Kind.STRING)
        check("A18 js: 'log' is FUNCTION", kindOf(jsRuns, js, "log") == NovaSyntax.Kind.FUNCTION)

        val json = "{\"name\": \"nova\", \"count\": 3, \"ok\": true}"
        val jsonRuns = NovaSyntax.runs(json, "json")
        check("A19 json: key is TYPE", kindOf(jsonRuns, json, "\"name\"") == NovaSyntax.Kind.TYPE)
        check("A20 json: value string is STRING", kindOf(jsonRuns, json, "\"nova\"") == NovaSyntax.Kind.STRING)
        check("A21 json: number is NUMBER", kindOf(jsonRuns, json, "3") == NovaSyntax.Kind.NUMBER)
        check("A22 json: 'true' is KEYWORD", kindOf(jsonRuns, json, "true") == NovaSyntax.Kind.KEYWORD)

        val unknown = NovaSyntax.runs("MOVE A TO B.", "cobol")
        check(
            "A23 unknown language: one PLAIN run, whole text",
            unknown.size == 1 && unknown[0].kind == NovaSyntax.Kind.PLAIN &&
                unknown[0].start == 0 && unknown[0].end == "MOVE A TO B.".length
        )
        val nullLang = NovaSyntax.runs("val x = 1", null)
        check("A24 null language: honest PLAIN fallback", nullLang.size == 1 && nullLang[0].kind == NovaSyntax.Kind.PLAIN)

        // coverage invariant on a mixed Kotlin sample
        val mixed = "@Deprecated(\"old\")\nclass Foo : Bar() {\n    val xs = listOf(1, 0xFF, 2.5f) // nums\n}"
        val mRuns = NovaSyntax.runs(mixed, "kotlin")
        var coverOk = mRuns.isNotEmpty() && mRuns.first().start == 0 && mRuns.last().end == mixed.length
        for (k in 1 until mRuns.size) if (mRuns[k].start != mRuns[k - 1].end) coverOk = false
        check("A25 coverage: runs contiguous over the whole text", coverOk)
        check("A26 kotlin: annotation is TYPE", kindOf(mRuns, mixed, "@Deprecated") == NovaSyntax.Kind.TYPE)
        check("A27 kotlin: class name is TYPE", kindOf(mRuns, mixed, "Foo") == NovaSyntax.Kind.TYPE)
        check("A28 kotlin: hex number is NUMBER", kindOf(mRuns, mixed, "0xFF") == NovaSyntax.Kind.NUMBER)
        check("A29 kotlin: float is NUMBER", kindOf(mRuns, mixed, "2.5f") == NovaSyntax.Kind.NUMBER)

        // ---------- B. NovaMark.spanPlan ----------
        val linkText = "See [the guide](https://example.com) and https://nova.example.org/x now"
        val linkPlans = NovaMark.spanPlan(linkText).filter { it.kind == "link" }
        check("B1 links: two link plans", linkPlans.size == 2)
        check(
            "B2 links: markup target kept",
            linkPlans.any { it.link == "https://example.com" && NovaMark.visibleText(linkText).substring(it.start, it.end) == "the guide" }
        )
        check(
            "B3 links: bare URL linkified",
            linkPlans.any { it.link == "https://nova.example.org/x" }
        )

        val inlineText = "Use `val x = 1` here"
        val inlinePlans = NovaMark.spanPlan(inlineText)
        val inlineCode = inlinePlans.firstOrNull { it.kind == "code" }
        check("B4 inline code: a code plan stands", inlineCode != null)
        check(
            "B5 inline code: visible text has no backticks",
            inlineCode != null && NovaMark.visibleText(inlineText) == "Use val x = 1 here"
        )
        check(
            "B6 inline code: semantic runs (val KEYWORD, 1 NUMBER)",
            inlineCode != null &&
                inlineCode.runs.any { it.kind == NovaSyntax.Kind.KEYWORD } &&
                inlineCode.runs.any { it.kind == NovaSyntax.Kind.NUMBER }
        )
        check(
            "B7 code is never linkified",
            NovaMark.spanPlan("`https://x.example`").none { it.kind == "link" } &&
                NovaMark.spanPlan("`https://x.example`").any { it.kind == "code" }
        )

        val fenced = "Before\n```kotlin\nval a = \"s\"\n```\nAfter"
        val fencedPlans = NovaMark.spanPlan(fenced)
        val block = fencedPlans.firstOrNull { it.kind == "code" }
        check("B8 fenced: one code plan", fencedPlans.count { it.kind == "code" } == 1)
        check("B9 fenced: block form + language", block != null && block.block && block.lang == "kotlin")
        check(
            "B10 fenced: visible text keeps prose, drops fences",
            NovaMark.visibleText(fenced) == "Before\nval a = \"s\"\nAfter"
        )
        check(
            "B11 fenced: semantic runs inside the block",
            block != null && block.runs.any { it.kind == NovaSyntax.Kind.KEYWORD } &&
                block.runs.any { it.kind == NovaSyntax.Kind.STRING }
        )
        val unterminated = NovaMark.spanPlan("```python\nprint(1)")
        check(
            "B12 unterminated fence (streaming): still a block code plan",
            unterminated.any { it.kind == "code" && it.block && it.lang == "python" }
        )
        check(
            "B13 bold stands beside code",
            NovaMark.spanPlan("**hi** `x`").any { it.kind == "bold" } &&
                NovaMark.spanPlan("**hi** `x`").any { it.kind == "code" }
        )

        // ---------- C. NovaLiveDiff ----------
        val d = NovaLiveDiff.diffOf("a\nb\nc", "a\nx\nc")
        check(
            "C1 diff: LCS alignment (context, del, add, context)",
            d.size == 4 &&
                d[0].kind == NovaLiveDiff.LineKind.CONTEXT && d[0].text == "a" &&
                d[1].kind == NovaLiveDiff.LineKind.DEL && d[1].text == "b" &&
                d[2].kind == NovaLiveDiff.LineKind.ADD && d[2].text == "x" &&
                d[3].kind == NovaLiveDiff.LineKind.CONTEXT && d[3].text == "c"
        )
        check("C2 pacing: LINE_MS is 2000", NovaLiveDiff.LINE_MS == 2000L)
        check("C3 step words: 'Correcting the diff'", NovaLiveDiff.STEP_DOING == "Correcting the diff")
        val lines5 = (1..5).map { NovaLiveDiff.Line(NovaLiveDiff.LineKind.ADD, "line$it") }
        val stream = NovaLiveDiff.Stream("NovaSteps.kt", "kotlin", lines5, 1000L)
        check("C4 stream: first line at start", stream.visibleCount(1000L) == 1)
        check("C5 stream: still one line before 2s", stream.visibleCount(2999L) == 1)
        check("C6 stream: second line at 2s", stream.visibleCount(3000L) == 2)
        check("C7 stream: all five at 8s", stream.visibleCount(9000L) == 5)
        check("C8 stream: done exactly when the last lands", stream.isDone(9000L) && !stream.isDone(8999L))
        val roundTrip = NovaLiveDiff.fromJson(stream.toJson())
        check(
            "C9 record round-trip: path, lang, lines whole",
            roundTrip.path == "NovaSteps.kt" && roundTrip.lang == "kotlin" &&
                roundTrip.lines == lines5
        )
        check(
            "C10 langForPath: kt → kotlin, unknown → empty",
            NovaLiveDiff.langForPath("a/b/NovaSteps.kt") == "kotlin" &&
                NovaLiveDiff.langForPath("a/b/file.zzz") == ""
        )
        NovaLiveDiff.begin("NovaSteps.kt", "a\nb", "a\nx", 5000L)
        val consumed = NovaLiveDiff.consumeForSettle()
        check(
            "C11 settle consume: the turn's streams become the rider",
            consumed != null && consumed.length() == 1 &&
                consumed.optJSONObject(0)?.optString("path") == "NovaSteps.kt"
        )
        check(
            "C12 settle consume: a second consume is empty (no duplicate record)",
            NovaLiveDiff.consumeForSettle() == null
        )
        NovaLiveDiff.offerEdit("Same.kt", "same", "same")
        check("C13 offerEdit: a no-op edit starts no stream", NovaLiveDiff.consumeForSettle() == null)

        // ---------- D. Source pins ----------
        val srcDir = File(lane, "project/src/com/nova/agent")
        val markSrc = File(srcDir, "NovaMark.kt").readText(Charsets.UTF_8)
        val mainSrc = File(srcDir, "NovaMainActivity.kt").readText(Charsets.UTF_8)
        val chatSrc = File(srcDir, "NovaChat.kt").readText(Charsets.UTF_8)
        val themeSrc = File(srcDir, "NovaTheme.kt").readText(Charsets.UTF_8)
        val chatDoc = File(lane, "project/assets/docs/product/chat.md").readText(Charsets.UTF_8)
        check("D1 NovaMark: link overlay wears linkInk", markSrc.contains("ForegroundColorSpan(NovaTheme.linkInk())"))
        check("D2 NovaMark: no accent-ink overlay remains", !markSrc.contains("ForegroundColorSpan(NovaTheme.accent())"))
        check("D3 MainActivity: no setLinkTextColor(theme.accent) remains", !mainSrc.contains("setLinkTextColor(theme.accent)"))
        check("D4 MainActivity: link ink at the render sites", mainSrc.contains("setLinkTextColor(NovaTheme.linkInk())"))
        check("D5 MainActivity: his links wear the overlay", mainSrc.contains("ForegroundColorSpan(NovaTheme.linkInk())"))
        check("D6 MainActivity: notes route through the linkified body", mainSrc.contains("val note = selectableBody(noteText"))
        check("D7 MainActivity: the settled face renders NO diff block (the Cabinet build — owner display ruling 2026-11-24, Episode 15: the diff leaves the chat at the finish; the record keeps it, D9 stands)", !mainSrc.contains("settledDiffs") && !mainSrc.contains("bubbleBox"))
        check("D8 MainActivity: live diff surface + ticker in renderChat", mainSrc.contains("turnStreamsSnapshot()") && mainSrc.contains("startDiffTicker()"))
        check("D9 NovaChat: the settle consumes the diff streams", chatSrc.contains("NovaLiveDiff.consumeForSettle()"))
        check("D10 NovaTheme: linkInk + syntaxColor stand", themeSrc.contains("fun linkInk()") && themeSrc.contains("fun syntaxColor"))
        check("D11 chat.md states the rendering truth", chatDoc.contains("## How her messages render — links, code, and live diffs"))
        check("D12 NovaSyntax is pure (no Android imports)", !File(srcDir, "NovaSyntax.kt").readText(Charsets.UTF_8).contains("import android"))
        val doorsSrc = File(srcDir, "NovaChatDoors.kt").readText(Charsets.UTF_8)
        check(
            "D13 F-3 adoption: the shell door watches its runs and offers the file edits",
            doorsSrc.contains("diffWatchWalk") && doorsSrc.contains("offerShellDiffs") &&
                doorsSrc.contains("NovaLiveDiff.offerEdit(path, oldText, newText)")
        )

        // ---------- E. ANSWER STRAIGHT rider ----------
        check(
            "E1 straight: a general-knowledge question",
            NovaAnswerStraight.classify("What is the capital of France?") == NovaAnswerStraight.Mode.STRAIGHT
        )
        check(
            "E2 straight: ordinary science chat",
            NovaAnswerStraight.classify("How do black holes form?") == NovaAnswerStraight.Mode.STRAIGHT
        )
        check(
            "E3 straight: an ordinary creative ask",
            NovaAnswerStraight.classify("Write me a haiku about rain") == NovaAnswerStraight.Mode.STRAIGHT
        )
        check(
            "E4 straight: quoting the world, not his records",
            NovaAnswerStraight.classify("Quote some Shakespeare for me") == NovaAnswerStraight.Mode.STRAIGHT
        )
        check(
            "E5 owner: his project",
            NovaAnswerStraight.classify("How is my app build going?") == NovaAnswerStraight.Mode.LOOKUP_OWNER
        )
        check(
            "E6 owner: her own workings (version)",
            NovaAnswerStraight.classify("What version is Nova on?") == NovaAnswerStraight.Mode.LOOKUP_OWNER
        )
        check(
            "E7 owner: his past activity",
            NovaAnswerStraight.classify("Did I finish the freeze yesterday?") == NovaAnswerStraight.Mode.LOOKUP_OWNER
        )
        check(
            "E8 owner: a version stamp is his record",
            NovaAnswerStraight.classify("What changed in 15.5.46?") == NovaAnswerStraight.Mode.LOOKUP_OWNER
        )
        check(
            "E9 quote: exact words he said",
            NovaAnswerStraight.classify("Quote exactly what I said about the domain") == NovaAnswerStraight.Mode.LOOKUP_QUOTE
        )
        check(
            "E10 quote: what did I say",
            NovaAnswerStraight.classify("What did I say about the mailbox?") == NovaAnswerStraight.Mode.LOOKUP_QUOTE
        )
        check(
            "E11 straight block forbids lookup calls",
            NovaAnswerStraight.blockFor("What is the capital of France?")
                .contains("zero lookup tool calls")
        )
        check(
            "E12 looksUp: only the lookup modes look up",
            !NovaAnswerStraight.looksUp(NovaAnswerStraight.Mode.STRAIGHT) &&
                NovaAnswerStraight.looksUp(NovaAnswerStraight.Mode.LOOKUP_OWNER) &&
                NovaAnswerStraight.looksUp(NovaAnswerStraight.Mode.LOOKUP_QUOTE)
        )
        val contextSrc = File(srcDir, "NovaContext.kt").readText(Charsets.UTF_8)
        check("E13 NovaContext carries the owner's drop-in block", contextSrc.contains("The owner's drop-in block (TURN-GATE-SPEC.md §2"))
        check("E14 NovaChat appends the per-turn block", chatSrc.contains("NovaAnswerStraight.blockFor(userText)"))
        check(
            "E15 NovaAnswerStraight is pure (no Android imports)",
            !File(srcDir, "NovaAnswerStraight.kt").readText(Charsets.UTF_8).contains("import android")
        )
        // The superseding rider's tightenings (owner's text,
        // 2026-11-22 10:34 EST):
        check(
            "E16 tightening (a): a general saying takes the direct path",
            NovaAnswerStraight.classify("Give me a quote about perseverance") == NovaAnswerStraight.Mode.STRAIGHT
        )
        check(
            "E17 tightening (b): exact quote → ONE scoped lookup (EXACT_RECORD)",
            NovaAnswerStraight.verdict("Quote exactly what I said about the domain")
                .let { it.mode == NovaAnswerStraight.Mode.LOOKUP_QUOTE && it.scope == NovaAnswerStraight.Scope.EXACT_RECORD }
        )
        check(
            "E18 tightening (b): his project → lookup scoped to that source",
            NovaAnswerStraight.verdict("How is my app build going?")
                .let { it.mode == NovaAnswerStraight.Mode.LOOKUP_OWNER && it.scope == NovaAnswerStraight.Scope.TARGETED_SOURCE }
        )
        check(
            "E19 tightening (b): the scoped block does NOT walk the full chain",
            NovaAnswerStraight.blockFor("How is my app build going?")
                .contains("ONE scoped lookup") &&
                NovaAnswerStraight.blockFor("How is my app build going?")
                    .contains("Do not walk the whole memory")
        )
        check(
            "E20 tightening (b): his history → scoped to the recent chat",
            NovaAnswerStraight.verdict("Did I finish the freeze yesterday?")
                .let { it.mode == NovaAnswerStraight.Mode.LOOKUP_OWNER && it.scope == NovaAnswerStraight.Scope.RECENT_CHAT }
        )
        check(
            "E21 tightening (c): casual 'she' + 'the chat' in a general question → straight",
            NovaAnswerStraight.classify("How should she structure the chat in a messaging app?") == NovaAnswerStraight.Mode.STRAIGHT
        )
        check(
            "E22 tightening (c): casual 'her' in a writing ask → straight",
            NovaAnswerStraight.classify("Write a story about her first day at work") == NovaAnswerStraight.Mode.STRAIGHT
        )
        check(
            "E23 trigger 3: a private/local fact → scoped lookup",
            NovaAnswerStraight.verdict("What is my IP address?")
                .let { it.mode == NovaAnswerStraight.Mode.LOOKUP_OWNER && it.scope == NovaAnswerStraight.Scope.TARGETED_SOURCE }
        )
        check(
            "E24 trigger 1: her own rules/config → scoped lookup",
            NovaAnswerStraight.classify("What are your rules about quoting?") == NovaAnswerStraight.Mode.LOOKUP_OWNER
        )

        // ---------- F. The owner's 4-prompt suite ----------
        // (TURN-GATE-SPEC.md §4, verbatim prompts) + the
        // runtime guardrails of §1 and the cleanup of §3.
        val p1 = NovaAnswerStraight.verdict("What does 'measure twice, cut once' mean?")
        check(
            "F1 owner suite 1: the saying answers straight (0 lookups)",
            p1.mode == NovaAnswerStraight.Mode.STRAIGHT &&
                NovaAnswerStraight.chainFor(p1).isEmpty() &&
                !NovaAnswerStraight.searchUnlocked(p1, modelExplicitlyRequested = false)
        )
        val p2 = NovaAnswerStraight.verdict("Explain how a state-action-observation loop works.")
        check(
            "F2 owner suite 2: the concept answers straight (0 lookups)",
            p2.mode == NovaAnswerStraight.Mode.STRAIGHT &&
                NovaAnswerStraight.chainFor(p2).isEmpty()
        )
        val p3 = NovaAnswerStraight.verdict("Quote the exact retrieval rule from my prompt.")
        check(
            "F3 owner suite 3: the exact-rule quote searches (EXACT_RECORD)",
            p3.mode == NovaAnswerStraight.Mode.LOOKUP_QUOTE &&
                p3.scope == NovaAnswerStraight.Scope.EXACT_RECORD &&
                NovaAnswerStraight.searchUnlocked(p3, modelExplicitlyRequested = false)
        )
        val p4 = NovaAnswerStraight.verdict("What did we decide on the last build?")
        check(
            "F4 owner suite 4: history mode, recent-chat scope",
            p4.mode == NovaAnswerStraight.Mode.LOOKUP_OWNER &&
                p4.scope == NovaAnswerStraight.Scope.RECENT_CHAT
        )
        // Suite 4's stop rule, proven on the gate's chain:
        // memory answers → conversations never probed, and
        // phone storage is not even in this chain.
        val probed = ArrayList<NovaAnswerStraight.Tier>()
        val (hitTier, consulted) = NovaAnswerStraight.shortCircuit(NovaAnswerStraight.chainFor(p4)) { tier ->
            probed.add(tier)
            tier == NovaAnswerStraight.Tier.MEMORY
        }
        check(
            "F5 owner suite 4: short-circuit stops at memory (no conversations/storage probe)",
            hitTier == NovaAnswerStraight.Tier.MEMORY &&
                consulted == listOf(NovaAnswerStraight.Tier.CHAT, NovaAnswerStraight.Tier.MEMORY) &&
                probed == consulted &&
                NovaAnswerStraight.Tier.STORAGE !in NovaAnswerStraight.chainFor(p4)
        )
        check(
            "F6 chain: tier zero is the active chat; storage is last when admitted",
            NovaAnswerStraight.chainFor(p3).first() == NovaAnswerStraight.Tier.CHAT &&
                NovaAnswerStraight.chainFor(p3).last() == NovaAnswerStraight.Tier.STORAGE
        )
        check(
            "F7 router: an explicit model tool request unlocks even a straight turn",
            NovaAnswerStraight.searchUnlocked(p1, modelExplicitlyRequested = true)
        )
        check(
            "F8 preload guard: questions are question-like, work orders are not",
            NovaAnswerStraight.isQuestionLike("What does 'measure twice, cut once' mean?") &&
                NovaAnswerStraight.isQuestionLike("Explain how a state-action-observation loop works.") &&
                !NovaAnswerStraight.isQuestionLike("Build me a calculator app")
        )
        val answerSrc = File(srcDir, "NovaAnswerStraight.kt").readText(Charsets.UTF_8)
        check(
            "F9 the owner's prompt block stands verbatim (heading + fail-closed line)",
            answerSrc.contains("## Turn Discipline & Retrieval Gate") &&
                answerSrc.contains("Fail-closed on local claims") &&
                answerSrc.contains("No pronoun triggers")
        )
        check("F10 NovaContext carries the verbatim block", contextSrc.contains("NovaAnswerStraight.GATE_BLOCK"))
        val fallbackSrc = File(srcDir, "NovaFallback.kt").readText(Charsets.UTF_8)
        check(
            "F11 cleanup: the local brain's 'files come first' override is gone",
            !fallbackSrc.contains("HER OWN FILES COME FIRST") &&
                fallbackSrc.contains("The turn gate holds on this brain too")
        )
        val phoneToolsSrc = File(srcDir, "NovaPhoneTools.kt").readText(Charsets.UTF_8)
        check(
            "F12 cleanup: the search tool's description carries the gate sentence",
            phoneToolsSrc.contains("use ONLY when the user references their own projects/records, asks about your configuration, or requests an exact stored quote. Do not use for general questions.")
        )
        check(
            "F13 guardrail: NovaChat gates the preloads on the router verdict",
            chatSrc.contains("gateStraightQuestion") &&
                chatSrc.contains("NovaAnswerStraight.verdict(userText)")
        )

        println("CHATRENDER FIXTURE: $passes PASS / $failures FAIL")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
