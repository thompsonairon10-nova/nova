package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * Vc75DisplayFixture — host proof for the vc75 WORK DISPLAY
 * build (owner orders 2026-11-18; thinking folds-and-stays
 * 07:48 EST; build apart from vc74 by the 07:53 EST decision):
 *  - stepRendersInThread: every step type renders in the
 *    thread again EXCEPT "brain" (the removed model-disclosure
 *    lines never render, from any source);
 *  - NovaSteps.thinkingSegments: her thinking text segmented
 *    for display — whitespace normalized, sentences split
 *    after [.!?] + space (no abbreviation exceptions),
 *    grouped at most 3 sentences per segment, title = the
 *    first sentence (or its leading words to the last word
 *    boundary at or under 80 chars, no ellipsis; a first word
 *    alone over 80 chars falls back to the plain 80-char
 *    prefix), body = the remaining sentences — with the FULL
 *    first sentence leading the body whenever the title was
 *    shortened, so no word is lost or invented;
 *  - Step diff lines: a step's diffLines serialize under
 *    "diff" (only when non-empty) and a remote frame's or a
 *    result bundle's "diff" lands on the step;
 *  - the grouped persisted record: snapshotEpisodes() keeps
 *    thinking (settled, open=false, full text) and steps in
 *    the order they happened — including a thinking-only
 *    turn — while snapshotJson() stays steps-only.
 *
 * Usage: Vc75DisplayFixture [tempdir] [lane-root] — the lane
 * root is optional; when given, the appendNovaWithSteps
 * wiring that carries the record onto the message is pinned
 * by source shape (that function is private and store-bound,
 * so its NovaSteps inputs are pinned behaviourally below and
 * the gate itself by shape, in the ThinkingFixture style).
 */
object Vc75DisplayFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    /** Fixture-side sentence split, mirroring the chartered rule. */
    private fun splitSentences(normalized: String): List<String> {
        if (normalized.isEmpty()) return emptyList()
        val out = mutableListOf<String>()
        var start = 0
        var i = 0
        while (i < normalized.length) {
            val c = normalized[i]
            if ((c == '.' || c == '!' || c == '?') && i + 1 < normalized.length && normalized[i + 1] == ' ') {
                out.add(normalized.substring(start, i + 1))
                start = i + 2
                i = start
            } else {
                i++
            }
        }
        if (start < normalized.length) out.add(normalized.substring(start))
        return out
    }

    @JvmStatic
    fun main(args: Array<String>) {
        // ---------- stepRendersInThread ----------
        check("vc75 display (RIDER 2 label correction 2026-11-22): stepRendersInThread gate admits tool steps - record machinery only, never rendered into the chat (Rider 2)", NovaStepsView.stepRendersInThread("tool"))
        check("vc75 display (RIDER 2 label correction 2026-11-22): stepRendersInThread gate admits edit steps - record machinery only", NovaStepsView.stepRendersInThread("edit"))
        check("vc75 display (RIDER 2 label correction 2026-11-22): stepRendersInThread gate admits terminal steps - record machinery only", NovaStepsView.stepRendersInThread("terminal"))
        check("vc75 display (RIDER 2 label correction 2026-11-22): stepRendersInThread gate admits search steps - record machinery only", NovaStepsView.stepRendersInThread("search"))
        check(
            "vc75 display (RIDER 2 label correction 2026-11-22): stepRendersInThread gate admits step/pc steps - record machinery only",
            NovaStepsView.stepRendersInThread("step") && NovaStepsView.stepRendersInThread("pc")
        )
        check(
            "vc75 display (RIDER 2 label correction 2026-11-22): stepRendersInThread gate excludes brain steps (removed model-disclosure lines) - record machinery only",
            !NovaStepsView.stepRendersInThread("brain")
        )

        // ---------- thinkingSegments ----------
        check("vc75 segments: empty text yields no segments", NovaSteps.thinkingSegments("").isEmpty())
        check("vc75 segments: whitespace-only text yields no segments", NovaSteps.thinkingSegments("  \n \n  ").isEmpty())
        val single = NovaSteps.thinkingSegments("She checked the build.")
        check(
            "vc75 segments: a single short sentence is one segment titled by it, body empty",
            single.size == 1 && single[0].first == "She checked the build." && single[0].second.isEmpty()
        )
        val four = NovaSteps.thinkingSegments(
            "First she reads the file. Then she weighs the change. Next she runs the check. Finally she reports back."
        )
        check(
            "vc75 segments: four sentences group 3 + 1 (title = first sentence, body = the rest)",
            four.size == 2 &&
                four[0].first == "First she reads the file." &&
                four[0].second == "Then she weighs the change. Next she runs the check." &&
                four[1].first == "Finally she reports back." && four[1].second.isEmpty()
        )
        val sevenText = (1..7).joinToString(" ") { "Sentence number $it lands." }
        val seven = NovaSteps.thinkingSegments(sevenText)
        check(
            "vc75 segments: seven sentences group 3 + 3 + 1, no group over three sentences",
            seven.size == 3 &&
                seven.map { seg -> 1 + if (seg.second.isEmpty()) 0 else splitSentences(seg.second).size } == listOf(3, 3, 1)
        )
        val messy = NovaSteps.thinkingSegments("  First thought here.  \n\n   Second thought follows. \n Third one lands.  ")
        check(
            "vc75 segments: whitespace is normalized (lines trimmed, empties dropped, single-space join)",
            messy.size == 1 && messy[0].first == "First thought here." &&
                messy[0].second == "Second thought follows. Third one lands."
        )
        check(
            "vc75 segments: no abbreviation exceptions — a boundary after [.!?] + space always splits",
            NovaSteps.thinkingSegments("e.g. x") == listOf("e.g." to "x")
        )
        // Long first sentence: title at the last word boundary
        // at or under 80 chars (the 75-char prefix below; the
        // next word "forest" would take it to 82), no ellipsis,
        // and the sentence's REMAINDER after the title cut leads
        // the body. (vc88 gate-expectation correction, pre-freeze,
        // Change 23, owner order 2026-11-18 15:13 EST: the body
        // formerly carried the FULL first sentence, so the title
        // repeated as the body's opening — the duplication he
        // reported; the split now carries each word once.)
        val longFirst = "The quick brown fox jumps over the lazy dog and then runs through the green forest toward the river bank today."
        val longTitle = "The quick brown fox jumps over the lazy dog and then runs through the green"
        val longSegs = NovaSteps.thinkingSegments("$longFirst She paused. Then she continued.")
        check(
            "vc75 segments: a first sentence over 80 chars titles at the last word boundary within 80 (no ellipsis)",
            longSegs.size == 1 && longSegs[0].first == longTitle && longSegs[0].first.length <= 80 &&
                !longSegs[0].first.contains("…") && !longSegs[0].first.contains("...")
        )
        check(
            "vc75 segments: the long first sentence's remainder leads the body, the rest follow (vc88 Change 23: no title duplication)",
            longSegs.getOrNull(0)?.second == "forest toward the river bank today. She paused. Then she continued."
        )
        // Corner (W1 landed behaviour): the first WORD alone
        // exceeds 80 chars — no word boundary at or under 80 —
        // so the title is the plain 80-char prefix (no
        // ellipsis) and the body carries the word's remainder
        // after the cut + rest: word preservation holds across
        // title + body together (vc88 Change 23 split).
        val longWord = "a".repeat(90) + "."
        val corner = NovaSteps.thinkingSegments("$longWord Short one follows.")
        check(
            "vc75 segments: a first word over 80 chars titles as the plain 80-char prefix (no ellipsis)",
            corner.size == 1 && corner[0].first == "a".repeat(80) && corner[0].first.length == 80 &&
                !corner[0].first.contains("…")
        )
        check(
            "vc75 segments: the corner case body is the first word's remainder plus the rest (vc88 Change 23: no title duplication)",
            corner.getOrNull(0)?.second == "aaaaaaaaaa. Short one follows."
        )
        // Word-preservation sweep over a paragraph: every
        // sentence of the input appears in a title or a body,
        // in order — and titles + bodies rebuild the input's
        // sentences exactly (nothing lost, nothing invented).
        val paragraph = "She opens the report and reads the first line twice. The numbers do not match the summary she wrote yesterday. She checks the source file to see which one is stale. It turns out the export ran before the last fix landed. She reruns the export and watches the totals change. Now the summary and the detail agree with each other. She writes a short note so the gap is not repeated. Then she sends the corrected report on its way."
        val expectedSentences = splitSentences(paragraph)
        val sweep = NovaSteps.thinkingSegments(paragraph)
        var segIdx = 0
        var inOrder = expectedSentences.size == 8
        if (inOrder) {
            for (sentence in expectedSentences) {
                var found = false
                while (segIdx < sweep.size) {
                    val seg = sweep[segIdx]
                    val bodySentences = if (seg.second.isEmpty()) emptyList() else splitSentences(seg.second)
                    if (seg.first == sentence || bodySentences.contains(sentence)) {
                        found = true
                        break
                    }
                    segIdx++
                }
                if (!found) {
                    inOrder = false
                    break
                }
            }
        }
        check("vc75 segments: word-preservation sweep — every sentence appears in a title or body, in order", inOrder)
        val rebuilt = sweep.flatMap { seg -> listOf(seg.first) + if (seg.second.isEmpty()) emptyList() else splitSentences(seg.second) }
        check(
            "vc75 segments: titles and bodies rebuild the paragraph's sentences exactly (nothing lost, nothing invented)",
            rebuilt == expectedSentences
        )

        // ---------- diff lines ----------
        NovaSteps.freezeRemote()
        NovaSteps.beginTurn()
        val localDiff = listOf("+ val total = items.sum()", "- val total = 0", "  return total")
        val localStep = NovaSteps.emitTool("tool", "edit", "Editing Report.kt", target = "/x/Report.kt")
        localStep.adds = 1
        localStep.dels = 1
        localStep.diffLines.addAll(localDiff)
        val localJson = localStep.toJson()
        val localDiffJson = localJson.optJSONArray("diff")
        check(
            "vc75 diff: a step with adds/dels + diffLines serializes \"diff\" in order, beside the counts",
            localDiffJson != null && localDiffJson.length() == 3 &&
                localDiffJson.optString(0) == localDiff[0] && localDiffJson.optString(1) == localDiff[1] &&
                localDiffJson.optString(2) == localDiff[2] &&
                localJson.optInt("adds") == 1 && localJson.optInt("dels") == 1
        )
        val plainStep = NovaSteps.emitTool("tool", "terminal", "Running a check", target = "")
        check(
            "vc75 diff: a step with no diff lines serializes no \"diff\" key (emitted only when non-empty)",
            !plainStep.toJson().has("diff")
        )
        // A remote frame's diff lands on its step (create path),
        // and a named-step update dedupes entries it re-sends.
        NovaSteps.freezeRemote()
        NovaSteps.beginTurn()
        val wireStep = NovaSteps.emitRemote(
            JSONObject().put("type", "step").put("job", "j75").put("step", "Patching file")
                .put("kind", "start").put("ts", 1700000700000L)
                .put("diff", JSONArray().put("+ first added line"))
        )
        check("vc75 diff: a remote frame's diff lands on the created step", wireStep.diffLines == listOf("+ first added line"))
        NovaSteps.emitRemote(
            JSONObject().put("type", "step").put("job", "j75").put("step", "Patching file")
                .put("kind", "step").put("ts", 1700000701000L)
                .put("diff", JSONArray().put("+ first added line").put("- one removed line"))
        )
        check(
            "vc75 diff: a named-step update dedupes re-sent diff entries",
            wireStep.diffLines == listOf("+ first added line", "- one removed line")
        )
        NovaSteps.collectRemoteForResult()
        // A result bundle carrying "diff" lands it via
        // ingestResultSteps, and the frozen record carries it.
        NovaSteps.freezeRemote()
        NovaSteps.beginTurn()
        val bundleDiff = listOf("+ patched line", "- stale line", "  untouched line")
        val bundle = JSONArray().put(
            JSONObject().put("kind", "step").put("type", "tool").put("icon", "terminal")
                .put("title", "Bundled patch step").put("detail", "patched from the result payload")
                .put("state", "done").put("target", "/x/Patched.kt").put("ts", 1700000702000L)
                .put("adds", 1).put("dels", 1)
                .put("diff", JSONArray(bundleDiff))
        )
        val ingested = NovaSteps.ingestResultSteps(bundle)
        check("vc75 diff: a result bundle carrying diff ingests its step", ingested == 1 && NovaSteps.steps().size == 1)
        check("vc75 diff: the bundled diff lands on the ingested step", NovaSteps.steps().getOrNull(0)?.diffLines == bundleDiff)
        val frozen = NovaSteps.collectRemoteForResult()
        val frozenDiff = frozen.optJSONObject(0)?.optJSONArray("diff")
        check(
            "vc75 diff: the frozen record carries the bundled diff",
            frozen.length() == 1 && frozenDiff != null && frozenDiff.length() == 3 &&
                frozenDiff.optString(0) == bundleDiff[0] && frozenDiff.optString(1) == bundleDiff[1] &&
                frozenDiff.optString(2) == bundleDiff[2]
        )

        // ---------- grouped record ----------
        NovaSteps.beginTurn()
        NovaSteps.beginThinking()
        NovaSteps.thought("First she weighs the options. Then she picks the tool.")
        NovaSteps.emit("tool", "terminal", "Running the check", "ls")
        NovaSteps.finishTurn()
        val record = NovaSteps.snapshotEpisodes()
        val recThinking = record.optJSONObject(0)
        val recStep = record.optJSONObject(1)
        check(
            "vc75 record: the grouped record holds thinking first, then the step (live order preserved)",
            record.length() == 2 && recThinking?.optString("kind") == "thinking" && recStep?.optString("kind") == "step"
        )
        check(
            "vc75 record: the recorded thinking is settled (open=false) with its full text",
            recThinking?.optBoolean("open", true) == false &&
                recThinking?.optString("text") == "First she weighs the options. Then she picks the tool."
        )
        check("vc75 record: the recorded step is the emitted step", recStep?.optString("title") == "Running the check")
        val stepsOnlyRec = NovaSteps.snapshotJson()
        check(
            "vc75 record: snapshotJson of the same turn stays steps-only",
            stepsOnlyRec.length() == 1 && stepsOnlyRec.optJSONObject(0)?.optString("kind") == "step"
        )
        // Thinking-only turn: no steps, but the record still
        // carries the thinking episode — these are the two
        // inputs appendNovaWithSteps gates on (steps length 0,
        // episodes length 1), so its "episodes" field fires
        // for a thinking-only turn.
        NovaSteps.beginTurn()
        NovaSteps.beginThinking()
        NovaSteps.thought("Thinking it through with no tools this time.")
        NovaSteps.finishTurn()
        val thinkingOnly = NovaSteps.snapshotEpisodes()
        check(
            "vc75 record: a thinking-only turn records exactly one episode — the thinking, settled, full text",
            thinkingOnly.length() == 1 && thinkingOnly.optJSONObject(0)?.optString("kind") == "thinking" &&
                thinkingOnly.optJSONObject(0)?.optBoolean("open", true) == false &&
                thinkingOnly.optJSONObject(0)?.optString("text") == "Thinking it through with no tools this time." &&
                NovaSteps.snapshotJson().length() == 0
        )
        // Text-less thinking leaves no record.
        NovaSteps.beginTurn()
        NovaSteps.beginThinking()
        NovaSteps.emit("tool", "terminal", "Quiet step", "true")
        NovaSteps.finishTurn()
        val quiet = NovaSteps.snapshotEpisodes()
        check(
            "vc75 record: a text-less thinking episode is excluded from the record",
            quiet.length() == 1 && quiet.optJSONObject(0)?.optString("kind") == "step"
        )

        // ---------- source shape: appendNovaWithSteps (optional) ----------
        if (args.size >= 2) {
            val chatSrc = File(args[1], "project/src/com/nova/agent/NovaChat.kt").readText()
            val iAppend = chatSrc.indexOf("private fun appendNovaWithSteps")
            // vc115 freeze correction, pre-freeze (2026-11-21):
            // the window widens 1500 -> 2000, measured on the
            // composed tree — vc115's settle block at the
            // function's head (the quiet-review pass) moves the
            // pinned episodes gate to offset 1838 of the window
            // (chain base: 1323, inside 1500). The pinned lines
            // themselves are byte-unchanged in the shipped source.
            // DEFECT-FIX FREEZE CORRECTION, pre-freeze (2026-11-22): the window widens 2000 -> 3600, measured on the
            // composed tree — the defect-fix settle seam (delivery + grounding at the function's head) moves the
            // pinned episodes gate to offset 2508 and the episodes/steps puts to 3396/3338. The pinned lines
            // themselves are byte-unchanged in the shipped source; order intact (snapshot before the puts).
            // MEMORY BUILD 52 FREEZE CORRECTION, pre-freeze (2026-11-22; gate-expectation fence, reason +
            // parent sign-off in the lane's FENCE-RECORD.md): the window widens 3600 -> 4200, measured on the
            // composed 144 tree — the memory-law dedup comment + gate at the settle writer move the steps put
            // to offset 3682 and the episodes put to 3766 (the snapshot line stands at 2508, byte-unchanged).
            // BUILD 53 FREEZE CORRECTION, pre-delivery (2026-11-23; gate-expectation fence, reason +
            // sign-off in the lane's FENCE-RECORD.md): the window widens 4200 -> 6600, measured on the
            // composed 145 tree — the chartered HUNG_STEP turn-end sweep at the function's head moves the
            // snapshot line to offset 4848, the steps put to 6022 and the episodes put to 6106. The pinned
            // lines themselves are byte-unchanged; order intact (sweep, then snapshot, then the puts).
            // BUILD 65 FREEZE RE-PIN Q1 (2026-11-23; gate-expectation fence, parent sign-off of record in
            // FREEZE-REPORT.md): the window widens 6600 -> 7600, measured on the merged 157 tree — build 65's
            // chartered head growth in appendNovaWithSteps moves the snapshot line to offset 6026, the steps
            // put to 7200 and the episodes put to 7284. The pinned lines themselves are byte-verbatim in the
            // shipped source; order intact (snapshot before the puts). Assertions unchanged.
            // BUILD 68 (vc160) FREEZE RE-PIN (2026-11-24; gate-expectation fence, parent sign-off 9 in
            // ~/workspace/nova-67build/SIGN-OFFS.md, reassigned to this freeze's prep by the freeze-order
            // change): the window widens 7600 -> 8600, measured on the merged 160 tree — build 67's
            // chartered settle-path growth in appendNovaWithSteps (the WallPark settle + the
            // WALL_NARRATION_REPEAT pass) moves the steps put to offset 7976 and the episodes put to
            // 8037 (frozen 158: 7200/7284, inside the old window; frozen 159: 7926/8010, past it). The
            // pinned lines themselves are byte-verbatim in the shipped source; order intact (snapshot
            // before the puts). Assertions unchanged.
            val appendRegion = if (iAppend >= 0) chatSrc.substring(iAppend, minOf(iAppend + 8600, chatSrc.length)) else ""
            check("vc75 record: appendNovaWithSteps region located", appendRegion.isNotEmpty())
            // vc111 re-pin 2026-11-20: E3 owner-keyed snapshots — appendNovaWithSteps snapshots with (ctx.turnId) (shipped NovaChat.kt:4618-4619).
            check(
                "vc75 record: the message carries \"episodes\" whenever the record is non-empty (thinking-only turns included)",
                appendRegion.contains("val episodes = NovaSteps.snapshotEpisodes(ctx.turnId)") &&
                    appendRegion.contains("if (episodes.length() > 0) extra.put(\"episodes\", episodes)")
            )
            // MEMORY BUILD 52 RE-PIN, pre-freeze (2026-11-22; gate-expectation fence in the lane's
            // FENCE-RECORD.md): the owner's memory law (2026-11-22 18:46 EST) and 52's chartered
            // steps/episodes dedup supersede the beside-it shape — the episodes array already carries
            // every step, so a duplicate "steps" key is no longer stored beside it. The record law's
            // substance stands: episodes ride whenever non-empty (the leg above), and "steps" is
            // stored exactly when it is the only record; the display reader reads episodes ?: steps
            // (NovaMainActivity), so no reader loses the record.
            check(
                "vc75 record: the \"steps\" field is stored exactly when it is the only record (memory-law dedup; episodes carry the steps when they stand)",
                appendRegion.contains("if (episodes.length() == 0 && steps.length() > 0) extra.put(\"steps\", steps)")
            )
        }

        if (failures > 0) {
            println("VC75 DISPLAY FIXTURES: $failures FAILURE(S)")
            kotlin.system.exitProcess(1)
        }
        println("VC75 DISPLAY FIXTURES: ALL PASS")
    }
}
