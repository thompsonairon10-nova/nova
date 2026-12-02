package com.nova.agent

import java.io.File

/**
 * VcLoopFixture — host proof for the unified loop build
 * (owner charter 2026-11-21 "Build it all"; design of record:
 * ~/workspace/nova-unified-loop/UNIFIED-LOOP.md; lane design:
 * INSPECTION-AND-DESIGN.md §2). One loop governs every coding
 * and debugging turn; this fixture drives NovaLoop's pure
 * seams directly, in seven groups mirroring the beats, plus
 * the wiring pins over the shipped sources:
 *
 *  1 ingest   — classifySend over the closed grammar: an
 *               upload or a link with no work word is a
 *               read-only SEND; a work word lifts it; machine
 *               sends are WORK; ordinary conversation is WORK;
 *               the defect case of record (a screenshot +
 *               "check for any ui issues") is SEND_READ_ONLY.
 *               sendRefusalFor refuses work tools on a send
 *               (aliases resolved) and passes reading tools.
 *  2 door     — doorRefusalFor over the closed set;
 *               offeredNames states the step's door set.
 *  3 observe  — observationFor: at/under the bound verbatim;
 *               over it head + fold line (count, hash, the
 *               tool-record pointer) + tail, bounded length.
 *  4 caps     — MAX_STEPS / MAX_REWINDS stand; the guard's
 *               cap predicate trips at the cap.
 *  5 snapshot — a snapshot after every step: step 0 at begin,
 *               one per noted step, hashes and lengths only
 *               (the record's shape is pinned at source).
 *  6 rollback — the guard's verdicts: distinct steps Continue;
 *               a same-call-same-result repeat Rewinds to the
 *               first-occurrence step; rollbackTo truncates
 *               the snapshots and returns the message length;
 *               a rewound state may be re-entered fresh; the
 *               budget spent, a further repeat Stops. Call
 *               identity is canonical (argument key order does
 *               not matter).
 *  7 claims   — claimFindings against the turn's outcomes: a
 *               completion claim with no tool record flags;
 *               a claim with every outcome failed/refused
 *               flags; a claim beside a success passes; no
 *               claim, no findings. outcomeOk's reads.
 *  8 wiring   — source pins: the funnel order (send door →
 *               send door → step door → dispatch); capture
 *               before the bounded observation in the loop;
 *               the SEND note, the guard begin/noteStep, and
 *               the claim merge at the settle seam stand in
 *               NovaChat; the context carries the seal + guard
 *               + door + outcomes; the documents legs (the
 *               unified-loop document stands, the two loops
 *               it supersedes are gone, the census is 61, the
 *               map names the new document in backticked form
 *               and the deleted two nowhere).
 *  9 rider    — the owner rider of 2026-11-21 (17:27 EST)
 *               carried in this lane: the logo page/panel is
 *               gone (surface, tap handler, Settings door),
 *               and the chat Open menu's rows are Share /
 *               Download / SOUL.md — Branch gone, the branch
 *               machinery standing door-less.
 *
 * Args: [scratchDir, treeDir]. Exit 0 = all legs pass.
 */
object VcLoopFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, ok: Boolean, detail: String = "") {
        checks++
        if (ok) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name ${if (detail.isEmpty()) "" else "— $detail"}")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        val src = File(tree, "project/src/com/nova/agent")
        val docs = File(tree, "project/assets/docs")

        // ---------- group 1: ingest classification ----------
        check(
            "1.1 upload with no work word is a read-only send",
            NovaLoop.classifySend("look at this", hasAttachment = true, machine = false) ==
                NovaLoop.SendClass.SEND_READ_ONLY
        )
        check(
            "1.2 a bare upload (no text) is a read-only send",
            NovaLoop.classifySend("", hasAttachment = true, machine = false) ==
                NovaLoop.SendClass.SEND_READ_ONLY
        )
        check(
            "1.3 a bare link is a read-only send",
            NovaLoop.classifySend("https://example.com/spec/page", hasAttachment = false, machine = false) ==
                NovaLoop.SendClass.SEND_READ_ONLY
        )
        check(
            "1.4 a whole-message bare domain is a read-only send",
            NovaLoop.classifySend("example.com/spec", hasAttachment = false, machine = false) ==
                NovaLoop.SendClass.SEND_READ_ONLY
        )
        check(
            "1.5 the defect case of record: a screenshot + 'check for any ui issues' is a read-only send",
            NovaLoop.classifySend("check for any ui issues", hasAttachment = true, machine = false) ==
                NovaLoop.SendClass.SEND_READ_ONLY
        )
        check(
            "1.6 a question about an upload is a read-only send",
            NovaLoop.classifySend("what is this?", hasAttachment = true, machine = false) ==
                NovaLoop.SendClass.SEND_READ_ONLY
        )
        check(
            "1.7 a work word lifts an upload to WORK",
            NovaLoop.classifySend("fix this", hasAttachment = true, machine = false) ==
                NovaLoop.SendClass.WORK
        )
        check(
            "1.8 a work word lifts a link to WORK",
            NovaLoop.classifySend("build it from this https://example.com/spec", hasAttachment = false, machine = false) ==
                NovaLoop.SendClass.WORK
        )
        check(
            "1.9 the 'set up' phrase lifts a send to WORK",
            NovaLoop.classifySend("please set up the project from this file", hasAttachment = true, machine = false) ==
                NovaLoop.SendClass.WORK
        )
        check(
            "1.10 ordinary conversation (no send) is WORK",
            NovaLoop.classifySend("hello, how are you", hasAttachment = false, machine = false) ==
                NovaLoop.SendClass.WORK
        )
        check(
            "1.11 a machine send is WORK even with an attachment",
            NovaLoop.classifySend("Scheduled job “nightly”: run the report", hasAttachment = true, machine = true) ==
                NovaLoop.SendClass.WORK
        )
        check(
            "1.12 the send door refuses a work tool on a send",
            NovaLoop.sendRefusalFor(NovaLoop.SendClass.SEND_READ_ONLY, "shell") == NovaLoop.SEND_REFUSAL_TEXT
        )
        check(
            "1.13 the send door resolves aliases (bash is shell)",
            NovaLoop.sendRefusalFor(NovaLoop.SendClass.SEND_READ_ONLY, "bash") == NovaLoop.SEND_REFUSAL_TEXT
        )
        check(
            "1.14 the send door passes a reading tool on a send",
            NovaLoop.sendRefusalFor(NovaLoop.SendClass.SEND_READ_ONLY, "web_fetch") == null &&
                NovaLoop.sendRefusalFor(NovaLoop.SendClass.SEND_READ_ONLY, "device_files") == null
        )
        check(
            "1.15 the send door is silent on a WORK turn",
            NovaLoop.sendRefusalFor(NovaLoop.SendClass.WORK, "shell") == null
        )

        // ---------- group 2: the per-step door ----------
        check(
            "2.1 a closed tool is refused, naming itself",
            NovaLoop.doorRefusalFor(setOf("shell"), "shell") == NovaLoop.doorClosedText("shell")
        )
        check(
            "2.2 an open tool passes the door",
            NovaLoop.doorRefusalFor(setOf("shell"), "web_fetch") == null
        )
        check(
            "2.3 the door resolves aliases (exec is shell)",
            NovaLoop.doorRefusalFor(setOf("shell"), "exec") == NovaLoop.doorClosedText("shell")
        )
        check(
            "2.4 the step's door set is the advertised set minus the closed set",
            NovaLoop.offeredNames(setOf("shell", "web_fetch", "speak"), setOf("shell")) ==
                setOf("web_fetch", "speak")
        )

        // ---------- group 3: bounded observations ----------
        val short = "ran: ls — 3 files"
        check(
            "3.1 a result at/under the bound rides verbatim",
            NovaLoop.observationFor("shell", short, "chat1", "call1") == short
        )
        val headMark = "HEAD" + "a".repeat(3000)
        val tailMark = "z".repeat(700) + "TAIL"
        val long = headMark + "m".repeat(6000) + tailMark
        val observed = NovaLoop.observationFor("shell", long, "chat1", "call1")
        check(
            "3.2 an over-bound result is bounded (head + fold + tail only)",
            observed.length < long.length && observed.length <=
                NovaLoop.OBSERVATION_LIMIT + 400,
            "observed=${observed.length} full=${long.length}"
        )
        check(
            "3.3 the bounded form keeps the head and the tail",
            observed.startsWith(long.substring(0, NovaLoop.OBSERVATION_HEAD)) &&
                observed.endsWith(long.substring(long.length - NovaLoop.OBSERVATION_TAIL))
        )
        check(
            "3.4 the fold line names the count, the hash and the tool-record pointer",
            observed.contains("characters folded") &&
                observed.contains("sha256:" + NovaLoop.sha256Hex(long).take(16)) &&
                observed.contains("her tool record chat1/call1"),
            observed.take(0)
        )
        check(
            "3.5 the raw middle has no road in",
            !observed.contains("m".repeat(1000))
        )
        check(
            "3.6 the hash is the real SHA-256",
            NovaLoop.sha256Hex("abc") ==
                "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"
        )

        // ---------- group 4 + 5 + 6: the guard ----------
        check(
            "4.1 the caps stand (32 steps, 2 rewinds)",
            NovaLoop.MAX_STEPS == 32 && NovaLoop.MAX_REWINDS == 2
        )
        val g = NovaLoop.Guard(NovaLoop.sha256Hex("the goal"))
        g.begin(10)
        check(
            "5.1 step 0 stands at begin, carrying the goal digest",
            g.snapshots().size == 1 && g.snapshots()[0].step == 0 &&
                g.snapshots()[0].stateHash == g.goalDigest &&
                g.snapshots()[0].msgsLengthBefore == 10
        )
        var lastVerdict: NovaLoop.Guard.Verdict = NovaLoop.Guard.Verdict.Continue
        for (i in 1..3) {
            lastVerdict = g.noteStep(1, 10 + i, 11 + i, "shell", "{\"cmd\":\"ls $i\"}", "result $i")
        }
        check(
            "5.2 a snapshot stands after every step",
            g.snapshots().size == 4 && g.stepsTaken == 3 &&
                lastVerdict == NovaLoop.Guard.Verdict.Continue,
            "snapshots=${g.snapshots().size} steps=${g.stepsTaken}"
        )
        check(
            "5.3 snapshots carry lengths and hashes, in order",
            g.snapshots()[3].msgsLengthBefore == 13 && g.snapshots()[3].msgsLengthAfter == 14 &&
                g.snapshots()[3].resultHash == NovaLoop.sha256Hex("result 3") &&
                g.snapshots()[3].stateHash ==
                NovaLoop.stateHash(g.snapshots()[3].callKey, g.snapshots()[3].resultHash)
        )
        val loopSrc = File(src, "NovaLoop.kt").readText()
        val snapBlock = loopSrc.substringAfter("data class StepSnapshot(").substringBefore(")")
        check(
            "5.4 the snapshot record holds no message copy (hashes + lengths only)",
            snapBlock.contains("callKey: String") && snapBlock.contains("stateHash: String") &&
                !snapBlock.contains("JSONArray") && !snapBlock.contains("JSONObject") &&
                !snapBlock.contains("content"),
            snapBlock.take(120)
        )

        // rollback sequence: A, B, then A again -> Rewind(1)
        val g2 = NovaLoop.Guard(NovaLoop.sha256Hex("goal"))
        g2.begin(5)
        g2.noteStep(1, 5, 6, "shell", "{\"cmd\":\"cat x\"}", "same result")
        g2.noteStep(1, 6, 7, "web_fetch", "{\"url\":\"https://e.com\"}", "page text")
        val repeat = g2.noteStep(2, 7, 8, "shell", "{\"cmd\":\"cat x\"}", "same result")
        check(
            "6.1 a same-call-same-result repeat rewinds to the first occurrence",
            repeat is NovaLoop.Guard.Verdict.Rewind && repeat.targetStep == 1 &&
                repeat.toolName == "shell",
            "$repeat"
        )
        val truncateTo = g2.rollbackTo(1)
        check(
            "6.2 rollback returns the pre-step message length and truncates the record",
            truncateTo == 5 && g2.snapshots().size == 1 && g2.stepsTaken == 0 &&
                g2.rewindsSpent == 1,
            "truncateTo=$truncateTo snapshots=${g2.snapshots().size}"
        )
        check(
            "6.3 a rewound state may be re-entered fresh (its snapshot was truncated)",
            g2.noteStep(2, 5, 6, "shell", "{\"cmd\":\"cat x\"}", "same result") ==
                NovaLoop.Guard.Verdict.Continue
        )
        val repeat2 = g2.noteStep(3, 6, 7, "shell", "{\"cmd\":\"cat x\"}", "same result")
        check(
            "6.4 the second repeat spends the second rewind",
            repeat2 is NovaLoop.Guard.Verdict.Rewind && g2.rollbackTo(1) == 5 &&
                g2.rewindsSpent == 2,
            "$repeat2"
        )
        g2.noteStep(3, 5, 6, "shell", "{\"cmd\":\"cat x\"}", "same result")
        val repeat3 = g2.noteStep(4, 6, 7, "shell", "{\"cmd\":\"cat x\"}", "same result")
        check(
            "6.5 with the budget spent, a further repeat stops the turn",
            repeat3 is NovaLoop.Guard.Verdict.Stop && repeat3.toolName == "shell",
            "$repeat3"
        )
        val g5 = NovaLoop.Guard(NovaLoop.sha256Hex("g"))
        g5.begin(0)
        g5.noteStep(1, 0, 1, "shell", "{\"cmd\":\"a\"}", "same result")
        check(
            "6.6 the same tool with different arguments is not a repeat",
            g5.noteStep(1, 1, 2, "shell", "{\"cmd\":\"b\"}", "same result") ==
                NovaLoop.Guard.Verdict.Continue
        )
        val g3 = NovaLoop.Guard(NovaLoop.sha256Hex("g"))
        g3.begin(0)
        g3.noteStep(1, 0, 1, "shell", "{\"cmd\":\"a\"}", "r1")
        check(
            "6.7 the same call with a different result is not a repeat",
            g3.noteStep(1, 1, 2, "shell", "{\"cmd\":\"a\"}", "r2") ==
                NovaLoop.Guard.Verdict.Continue
        )
        check(
            "6.8 call identity is canonical: argument key order does not matter",
            NovaLoop.callKey("shell", "{\"b\":1,\"a\":2}") ==
                NovaLoop.callKey("shell", "{\"a\":2,\"b\":1}")
        )
        val g4 = NovaLoop.Guard(NovaLoop.sha256Hex("g"))
        g4.begin(0)
        var capOk = !g4.capReached()
        for (i in 1..NovaLoop.MAX_STEPS) {
            g4.noteStep(1, i, i + 1, "shell", "{\"cmd\":\"c$i\"}", "r$i")
        }
        check(
            "4.2 the step cap trips at MAX_STEPS noted steps",
            capOk && g4.capReached() && g4.stepsTaken == NovaLoop.MAX_STEPS,
            "steps=${g4.stepsTaken}"
        )

        // ---------- group 7: the claim check ----------
        check(
            "7.1 a completion claim with no tool record flags",
            NovaLoop.claimFindings(
                "I built the app and it works.",
                emptyList()
            ).any { it.contains("no tool record") }
        )
        check(
            "7.2 a completion claim with every outcome failed flags",
            NovaLoop.claimFindings(
                "I fixed it.",
                listOf(NovaLoop.ToolOutcome("shell", false))
            ).any { it.contains("every tool call") }
        )
        check(
            "7.3 a completion claim beside a success passes",
            NovaLoop.claimFindings(
                "I fixed it.",
                listOf(NovaLoop.ToolOutcome("shell", true))
            ).isEmpty()
        )
        check(
            "7.4 no claim, no findings — even with no outcomes",
            NovaLoop.claimFindings(
                "Here is what I found in the file.",
                emptyList()
            ).isEmpty()
        )
        check(
            "7.5 the contracted form claims too (I've installed it)",
            NovaLoop.claimFindings(
                "I've installed it.",
                listOf(NovaLoop.ToolOutcome("shell", false), NovaLoop.ToolOutcome("web_fetch", false))
            ).size == 1
        )
        check(
            "7.6 outcomeOk reads refusals, walls and unknowns as not-ok, plain success as ok",
            !NovaLoop.outcomeOk(NovaLoop.SEND_REFUSAL_TEXT) &&
                !NovaLoop.outcomeOk(NovaLoop.doorClosedText("shell")) &&
                !NovaLoop.outcomeOk(NovaLoop.sendRefusalFor(NovaLoop.SendClass.SEND_READ_ONLY, "shell") ?: "") &&
                !NovaLoop.outcomeOk("Unknown tool: frobnicate. Work tools on this phone are…") &&
                NovaLoop.outcomeOk("ran: ls — 3 files listed")
        )

        // ---------- group 8: wiring pins ----------
        // Re-pinned at the mode removal (owner rider
        // 2026-11-21 19:59 EST): the Plan/Build gate is gone
        // from the funnel — the loop's doors are its FIRST
        // checks, standing on the classification + the valve.
        val chatSrc = File(src, "NovaChat.kt").readText()
        val sendIdx = chatSrc.indexOf("NovaLoop.sendRefusalFor(ctx.sendClass, call.name)")
        val doorIdx = chatSrc.indexOf("NovaLoop.doorRefusalFor(ctx.loopDoorClosed, call.name)")
        val whenIdx = chatSrc.indexOf("return when (call.name)", sendIdx)
        check(
            "8.1 the funnel order stands: send door → step door → dispatch (no mode gate anywhere in NovaChat)",
            !chatSrc.contains("NovaWorkMode") && sendIdx >= 0 && doorIdx > sendIdx && whenIdx > doorIdx,
            "send=$sendIdx door=$doorIdx when=$whenIdx"
        )
        val loopStart = chatSrc.indexOf("while (rounds < 8)")
        val captureIdx = chatSrc.indexOf("NovaToolRecord.capture", loopStart)
        val observeIdx = chatSrc.indexOf("NovaLoop.observationFor", loopStart)
        check(
            "8.2 capture still precedes the bounded observation in the loop",
            loopStart >= 0 && captureIdx > loopStart && observeIdx > captureIdx,
            "capture=$captureIdx observe=$observeIdx"
        )
        check(
            "8.3 the loop wiring stands in NovaChat (note, begin, noteStep, claim merge)",
            chatSrc.contains("NovaLoop.SEND_NOTE") &&
                chatSrc.contains("ctx.loopGuard.begin(msgs.length())") &&
                chatSrc.contains("ctx.loopGuard.noteStep(") &&
                chatSrc.contains("NovaLoop.claimFindings(text, ctx.loopOutcomes())") &&
                chatSrc.contains("ctx.loopGuard.capReached()")
        )
        val ctxSrc = File(src, "NovaTurnContext.kt").readText()
        check(
            "8.4 the context carries the seal, the guard, the door and the outcomes",
            ctxSrc.contains("val sendClass: NovaLoop.SendClass") &&
                ctxSrc.contains("NovaLoop.classifySend(") &&
                ctxSrc.contains("val loopGuard: NovaLoop.Guard") &&
                ctxSrc.contains("val loopDoorClosed") &&
                ctxSrc.contains("fun noteLoopOutcome(") &&
                ctxSrc.contains("fun loopOutcomes()")
        )
        check(
            // RP-105S-1 (build 105 freeze, strip-forced): the
            // documents library this leg pinned was removed
            // by the owner's strip (build 103) and stays out
            // by his standing order — the loop documents
            // stand in the workshop's records
            // (~/workspace/nova-unified-loop/), not in the
            // app. The leg now pins the shipped truth: no
            // loop documents ship, and docs/ carries only
            // the Soul.
            "8.5 the loop documents (strip form, RP-105S-1): no loop documents ship — they stand in the workshop's records; docs/ carries only the Soul",
            !File(docs, "quality/unified-loop.md").exists() &&
                !File(docs, "quality/debugging.md").exists() &&
                !File(docs, "quality/coding-loop.md").exists() &&
                File(docs, "prompts/soul.md").isFile
        )
        val docCount = docs.walkTopDown().count { it.isFile && it.name.endsWith(".md") }
        val mapFile = File(docs, "documentation-map.md")
        val mapText = if (mapFile.isFile) mapFile.readText() else ""
        // Build 58 re-pin (pre-freeze, 2026-11-23): the census is
        // 62 — product/autonomous-reply.md lands as a maintained
        // document with this freeze's autonomous-reply scope, and
        // the map's set statement reads "(60 maintained documents".
        // Build 61 re-pin (pre-freeze, 2026-11-23): the census is
        // 63 — product/cli-hub.md lands as a maintained document
        // with this freeze's CLI-Anything scope, and the map's
        // set statement reads "(61 maintained documents".
        // Build 64 re-pin (pre-freeze, 2026-11-23): the census is
        // 66 — the Slot 64 document set lands as maintained
        // documents with this freeze's concurrency scope, and the
        // map's set statement reads "(64 maintained documents".
        check(
            // Build 65 re-pin (pre-freeze, 2026-11-23): the census
            // is 70 — the full-app build's four documents land,
            // and the map's set statement reads "(68 maintained
            // documents".
            // Build 68 (vc160) re-pin (pre-freeze, 2026-11-24):
            // the census is 71 — Slot 65's document lands as a
            // maintained document, and the map's set statement
            // reads "(69 maintained documents".
            // Build 73 (vc165) re-pin (pre-freeze, 2026-11-25,
            // under parent sign-off SO-DOC-1 — the combined
            // freeze): the census is 72 — product/html-engine.md
            // lands as a maintained document, and the map's set
            // statement reads "(70 maintained documents".
            // RP-105S-1 (build 105 freeze, strip-forced):
            // the maintained-documents census and its map
            // were the stripped library's own record; the
            // library does not ship, so the shipped census
            // is exactly one document — her Soul — and no
            // map ships. The historical census re-pins
            // above stand as the library's history.
            "8.6 the census (strip form, RP-105S-1): exactly one document ships — the Soul — and no documentation map ships",
            docCount == 1 &&
                !mapFile.exists() &&
                File(docs, "prompts/soul.md").isFile,
            "count=$docCount"
        )

        // ---------- group 9: the rider (logo page removed, SOUL.md door) ----------
        // Owner rider 2026-11-21 17:27 EST, carried in this
        // lane as a named rider: the logo page/panel is
        // removed entire (surface + tap handler), and the
        // chat Open menu loses Branch and gains SOUL.md.
        val actSrc = File(src, "NovaMainActivity.kt").readText()
        val screensSrc = File(src, "NovaScreens.kt").readText()
        val exportSrc = File(src, "NovaChatExport.kt").readText()
        val moreSrc = File(src, "NovaSettingsMore.kt").readText()
        check(
            "9.1 the logo page is gone: no herPage / herIdentityPane / herProfileEdit in NovaScreens",
            !screensSrc.contains("fun herPage(") && !screensSrc.contains("fun herIdentityPane") &&
                !screensSrc.contains("fun herProfileEdit")
        )
        check(
            "9.2 the tap handler is gone: no openHer/closeHer, no click listener on the floating logo",
            !actSrc.contains("fun openHer()") && !actSrc.contains("fun closeHer()") &&
                !actSrc.contains("nImg.setOnClickListener")
        )
        check(
            // Comment-aware: NovaSettingsMore carries a dated
            // removal-note comment naming the button that
            // stood there — the pin guards CODE, not records.
            "9.3 the Settings door is gone: no openHer call, no 'Open her page' button in NovaSettingsMore's code",
            !moreSrc.contains("act.openHer()") &&
                moreSrc.lines().filter { !it.trim().startsWith("//") }.none { it.contains("\"Open her page\"") }
        )
        val riderRowsStart = exportSrc.indexOf("fun buildOpenMenuRows")
        val riderRowsEnd = exportSrc.indexOf("fun showFormatChoices")
        val riderRows = if (riderRowsStart >= 0 && riderRowsEnd > riderRowsStart)
            exportSrc.substring(riderRowsStart, riderRowsEnd) else ""
        check(
            "9.4 the Open menu: Share and Download stand, Branch is gone, SOUL.md stands in its place",
            riderRows.contains("\"Share\"") && riderRows.contains("\"Download\"") &&
                !riderRows.contains("\"Branch\"") && riderRows.contains("\"SOUL.md\"") &&
                riderRows.contains("act.show(\"mddocs\", \"SOUL.md\")")
        )
        check(
            "9.5 the branch machinery stands door-less (kept, unreached by the menu)",
            exportSrc.contains("fun branchChat()") && !riderRows.contains("branchAndNote()")
        )

        // ---------- group 10: rider 2 (the steps display, FINAL FORM) ----------
        // Owner rider 2026-11-21 17:35 EST; five-word cap
        // settled 18:00 EST; FINAL FORM settled 18:41 EST the
        // same day (his 👍), superseding the correspondent
        // object line: UP TOP under the header/logo the
        // doing-line (one plain doing phrase, five words max
        // AS SETTLED THEN — FLIPPED 2026-11-22, owner's order
        // 2026-11-22 04:36 EST: "It should be at least five
        // words"; gate-expectation fence sign-off = his named
        // order here: the line is now AT LEAST five words, a
        // full doing phrase built from the phrase + its
        // object by NovaUnderLogo.floorLine, with no cap;
        // legs 10.3–10.7 below are re-pinned to the floor
        // form — SUPERSEDED AGAIN the same morning, owner's
        // order 2026-11-22 10:03 EST: SHORT BUT TO THE POINT;
        // gate-expectation fence sign-off = his named order
        // here: the wording standard is now a few plain
        // words, verb-first, no file/part names appended —
        // the phrase stands whole as authored, the floor
        // construction and MIN_WORDS are removed entire, and
        // legs 10.3–10.7 + 10.9 below are re-pinned to the
        // short form),
        // never "Working", gone at finish); INSIDE THE CHAT
        // the steps in the vc105 fade form — the shipped form
        // (steps form corrected 19:35–19:41 EST the same day:
        // the "Nova is working" line does not stand, and the
        // conflict is resolved — both surfaces stand).
        // FREEZE RECONCILIATION (2026-11-21, the unified-loop
        // freeze): the under-logo line was carved into its own
        // lane (owner, 2026-11-21 19:46 EST) AFTER this lane
        // built its own version of it. The frozen tree carries
        // ONE under-logo implementation — the settled one
        // (NovaUnderLogo's pure seam + the tickChrome drive in
        // NovaMainActivity, 56dp at the one size point); this
        // lane's stepsLiveLine machinery and its NovaSteps /
        // NovaStepsView live-line seams are REMOVED. The legs
        // below that pinned the loop lane's own wiring are
        // re-pinned here to the settled implementation; the
        // zone's own suite of record is VcUnderLogoFixture
        // (44 checks). Legs 10.2 / 10.2a / 10.8 pin forms that
        // stand unchanged in the merged tree and are kept
        // verbatim.
        val stepsViewSrc = File(src, "NovaStepsView.kt").readText()
        val stepsSrc = File(src, "NovaSteps.kt").readText()
        check(
            // Re-pinned at the freeze reconciliation (above):
            // the settled zone's wiring — the zone fields, the
            // tickChrome drive through NovaUnderLogo's seam.
            "10.1 the top line's wiring stands in NovaMainActivity (the settled under-logo zone: fields, tickChrome drive, NovaUnderLogo seam)",
            actSrc.contains("private var underLogoZone") &&
                actSrc.contains("NovaUnderLogo.shouldShow(") &&
                actSrc.contains("NovaUnderLogo.lineFor(") &&
                !actSrc.contains("stepsLiveLine") &&
                !actSrc.contains("updateStepsLiveLine")
        )
        check(
            // RE-PIN (2026-11-22) - OWNER RIDER 2 (2026-11-22, owner's order 2026-11-22 04:20-04:24 EST at the tab build freeze, pointing at the 2026-11-21 18:41 preview - 'This what I want'; gate-expectation fence satisfied by his named order here): this SUPERSEDES
            // the 2026-11-21 19:35-19:41 "both surfaces" form
            // below wherever they conflict - inside the chat
            // there are NO step blocks; the working line IS
            // built (in NovaMainActivity, not as a steps seam).
            "10.2 (RIDER 2 form, 2026-11-22): inside the chat NO step blocks render - NovaMainActivity holds no episodesView call, and the 'Nova is working' line is built at the live position (buildWorkingLine)",
            !actSrc.contains("NovaStepsView.episodesView(") && actSrc.contains("buildWorkingLine()") &&
                actSrc.contains("\"Nova is working\"") &&
                !stepsViewSrc.contains("if (liveMode) return")
        )
        check(
            "10.2a the superseded object line is NOT built (no object seam anywhere)",
            !stepsSrc.contains("liveObjectLineFor") && !stepsViewSrc.contains("liveObjectLineFor")
        )
        // Header refinement (owner settlement 2026-11-21
        // 18:45–18:48 EST, his verdict on the preview "It look
        // great"): the chat header carries JUST the logo — no
        // name text, no "is ready" status text (the vc59
        // capsule stays gone: capName is never initialised) —
        // and the doing-line pops up under the logo in REGULAR
        // text (normal weight, full-strength colour).
        check(
            "10.8 the chat header carries just the logo: the name capsule is never initialised and the bar title stands down on chat",
            !actSrc.contains("capName = NovaUi") && !actSrc.contains("capName = Nova") &&
                actSrc.contains("topTitle.visibility = if (name == \"chat\") View.INVISIBLE else View.VISIBLE")
        )
        check(
            // Re-pinned at the freeze reconciliation: the
            // settled zone's line creation (13sp, theme muted,
            // regular weight by NovaUi.text's default).
            // RE-PINNED 2026-11-22 — OWNER'S STEP-LINE LAW
            // (2026-11-22 09:24–09:35 EST, closed with his
            // word "Law"; gate-expectation fence sign-off =
            // his named order here): the grey is superseded —
            // the line's words stand in LIGHT SILVER #C9C9C9
            // (the NovaUnderLogo.TEXT_ARGB seam, its token in
            // NovaTheme), inside the soft pill bubble; the
            // 13sp size and regular weight stand.
            "10.9 the doing-line's styling (step-line law form, 2026-11-22): light silver, regular weight, smaller than body text, in the bubble",
            actSrc.contains("NovaUi.text(this, \"\", 13f, NovaUnderLogo.TEXT_ARGB)")
        )
        check(
            // Re-pinned at the freeze reconciliation: the
            // settled size of record is 56dp at the one size
            // point (the under-logo lane's reading of the same
            // 18:54 EST settlement — 56 preview units as 56dp;
            // this lane's proportional 62dp reading is
            // superseded and removed).
            // BUILD 65 RE-PIN (2026-11-23, pre-freeze; parent
            // sign-off — vc131's stale pins): vc131 retires the
            // floating mark and its width seam entire; her mark
            // sits in the chat top bar at vc131's fixed 52dp.
            // The size of record is 52dp, in the bar.
            "10.10 (build-65 form): her mark's size of record is 52dp, seated in the chat top bar (vc131) — the floating width seam is deleted",
            actSrc.contains("FrameLayout.LayoutParams(NovaUi.dp(this, 52), NovaUi.dp(this, 52))") &&
                !actSrc.contains("private fun floatingLogoWidthPx(): Int")
        )
        // The kind icon (owner addition 2026-11-21 19:07 EST,
        // his 👍): each live doing-line carries the step's
        // kind mark, bare, in the line's grey — resolved by
        // the record's own stepIconResFor mapping.
        val termIconStep = org.json.JSONObject()
            .put("kind", "step").put("type", "tool").put("icon", "terminal").put("state", "running")
            .put("doing", "Running that in the terminal").put("title", "Run in her Linux")
        val editIconStep = org.json.JSONObject()
            .put("kind", "step").put("type", "tool").put("icon", "edit").put("state", "running")
            .put("doing", "Editing the file").put("title", "Edit")
        val folderIconStep = org.json.JSONObject()
            .put("kind", "step").put("type", "tool").put("icon", "folder").put("state", "running")
            .put("doing", "Reading the book").put("title", "Files: read_text")
        check(
            // Re-pinned at the freeze reconciliation: the
            // settled drive resolves the icon through the
            // record's own stepIconResFor directly (the loop
            // lane's liveLineIconResFor seam is removed).
            "10.11 the line's icon is the step's kind mark (terminal / pencil / folder), wired into the settled drive",
            NovaStepsView.stepIconResFor(termIconStep.optString("type"), termIconStep.optString("icon")) == "ic_step_terminal" &&
                NovaStepsView.stepIconResFor(editIconStep.optString("type"), editIconStep.optString("icon")) == "ic_line_pencil" &&
                NovaStepsView.stepIconResFor(folderIconStep.optString("type"), folderIconStep.optString("icon")) == "ic_step_folder" &&
                actSrc.contains("NovaStepsView.stepIconResFor(running.type, running.icon)")
        )
        // RE-PIN (2026-11-22) — OWNER'S ORDER (2026-11-22
        // 04:36 EST: "It should be at least five words";
        // gate-expectation fence sign-off = his named order
        // here): the synthetic steps below gain their true
        // "target" keys (the object each step's deed already
        // names — the book's saved greeting for the read, the
        // morning-walk reminder for the save), passed to
        // lineFor in the fixture's existing idiom, because
        // under the floor a short phrase is extended by its
        // object or honestly reads "".
        // SUPERSEDED (2026-11-22, owner's order 2026-11-22
        // 10:03 EST: SHORT BUT TO THE POINT; sign-off = his
        // named order here): lineFor no longer takes the
        // target at all — the steps keep their target keys
        // (the record carries them; the LINE never reads
        // them), and the calls below drop the object args.
        val doingStep = org.json.JSONObject()
            .put("kind", "step").put("type", "tool").put("state", "running")
            .put("doing", "Reading the book").put("title", "Reading the book")
            .put("target", "/data/books/SavedGreeting.txt")
        val titleStep = org.json.JSONObject()
            .put("kind", "step").put("type", "tool").put("state", "running")
            .put("doing", "").put("title", "Saving a reminder")
            .put("target", "/data/reminders/MorningWalk.txt")
        val bareStep = org.json.JSONObject()
            .put("kind", "step").put("type", "shell").put("icon", "shell").put("state", "running")
            .put("doing", "").put("title", "")
        check(
            // Re-pinned at the freeze reconciliation to the
            // settled seam (NovaUnderLogo.lineFor — the same
            // chain the zone renders: doing, else the guarded
            // title, then the tool name), and re-pinned again
            // 2026-11-22 to the FLOOR form (owner's order
            // 2026-11-22 04:36 EST, above): the chain order
            // stands; each short phrase is extended to the
            // floor by its step's target — the read's target
            // contributes Saved Greeting, the save's target
            // contributes Morning Walk. RE-PINNED AGAIN
            // 2026-11-22 to the SHORT form (owner's order
            // 2026-11-22 10:03 EST, above): the chain order
            // stands; each phrase stands whole as authored
            // and the target contributes NOTHING to the line.
            "10.3 (short form, 2026-11-22) the line's phrase is the doing phrase, else the guarded title - each standing whole as authored, the step's object never appended",
            NovaUnderLogo.lineFor(doingStep.optString("doing"), doingStep.optString("title"), doingStep.optString("type"), doingStep.optString("icon")) == "Reading the book" &&
                NovaUnderLogo.lineFor(titleStep.optString("doing"), titleStep.optString("title"), titleStep.optString("type"), titleStep.optString("icon")) == "Saving a reminder"
        )
        check(
            // Re-pinned at the freeze reconciliation: the
            // settled chain's last leg is the title-cased tool
            // name (it mirrors NovaSteps.headerPhraseFor, so
            // the line and the in-chat header name the same
            // deed) — the loop lane's no-fallback form is
            // superseded by the settled seam. RE-PINNED
            // 2026-11-22 to the FLOOR form (owner's order
            // 2026-11-22 04:36 EST; gate-expectation fence
            // sign-off = his named order here): the chain
            // still falls to the tool name (TERMINAL,
            // title-cased), but a bare tool name is ONE word
            // and this step carries no target or site, so it
            // cannot honestly reach the five-word floor —
            // the line is "" (no filler that lies). "" also
            // when nothing is nameable at all. RE-PINNED AGAIN
            // 2026-11-22 to the SHORT form (owner's order
            // 2026-11-22 10:03 EST; sign-off = his named order
            // here): under the short standard the bare tool
            // name STANDS as the line — a plain word naming
            // the deed is the standard's own form.
            // RE-PIN (build 67, 2026-11-24; parent sign-off
            // listed in the lane FINAL-REPORT): the settled
            // chain's last leg is no longer the tool name —
            // the owner's report of 2026-11-24 00:04 EST
            // retires tool identity from the step line, here
            // as in NovaSteps.headerPhraseFor which this
            // mirrors. The last leg is the kind's DOING-WORD
            // (NovaSteps.doingWordFor): a bare shell step
            // reads "Working in my Linux". "" still when
            // nothing is nameable at all.
            "10.4 (build 67 form) the settled chain's last leg: a step with neither doing nor title falls to its kind's doing-word; no line only when nothing is nameable at all",
            NovaUnderLogo.lineFor(bareStep.optString("doing"), bareStep.optString("title"), bareStep.optString("type"), bareStep.optString("icon")) == "Working in my Linux" &&
                NovaUnderLogo.lineFor("", "", "", "") == ""
        )
        // The five-word FLOOR (owner's order 2026-11-22
        // 04:36 EST, flipping the 2026-11-21 18:00 EST cap):
        // a generated line UNDER five words fails; a phrase
        // over five words stands WHOLE — there is no cap.
        // SUPERSEDED (owner's order 2026-11-22 10:03 EST:
        // SHORT BUT TO THE POINT): no floor and no cap — the
        // phrase stands whole as authored at any length; the
        // legs below keep the no-cap half (a longer phrase
        // stands whole) and drop the floor half entire.
        val longStep = org.json.JSONObject()
            .put("kind", "step").put("type", "tool").put("state", "running")
            .put("doing", "Searching the web for a warmer greeting").put("title", "Searching")
        val fiveStep = org.json.JSONObject()
            .put("kind", "step").put("type", "tool").put("state", "running")
            .put("doing", "Editing file with new greeting").put("title", "Editing")
        check(
            // Re-pinned 2026-11-22 to the FLOOR form (owner's
            // order 2026-11-22 04:36 EST: "It should be at
            // least five words"; gate-expectation fence
            // sign-off = his named order here), superseding
            // the freeze-reconciliation cap pin
            // (the cap construction and its MAX constant,
            // both gone): a
            // seven-word doing phrase stands WHOLE and
            // UNCAPPED — no filler drops, nothing is cut —
            // and the standing constant is MIN_WORDS == 5.
            // RE-PINNED AGAIN 2026-11-22 to the SHORT form
            // (owner's order 2026-11-22 10:03 EST; sign-off =
            // his named order here): the whole-phrase half
            // stands; the MIN_WORDS term is dropped — the
            // constant is removed with the floor.
            "10.5 (short form, 2026-11-22) the short standard: a seven-word doing phrase stands whole as authored - no cap, and no floor beneath it (MIN_WORDS is removed entire)",
            NovaUnderLogo.lineFor(longStep.optString("doing"), longStep.optString("title"), longStep.optString("type"), longStep.optString("icon")) == "Searching the web for a warmer greeting",
            NovaUnderLogo.lineFor(longStep.optString("doing"), longStep.optString("title"), longStep.optString("type"), longStep.optString("icon"))
        )
        check(
            "10.6 a five-word doing phrase renders whole as authored (length is the phrase's own - the standard governs wording, not a count)",
            NovaUnderLogo.lineFor(fiveStep.optString("doing"), fiveStep.optString("title"), fiveStep.optString("type"), fiveStep.optString("icon")) == "Editing file with new greeting"
        )
        check(
            // Re-pinned 2026-11-22 (owner's order 2026-11-22
            // 04:36 EST; gate-expectation fence sign-off =
            // his named order here): the document now carries
            // the floor form of the rule. RE-PINNED AGAIN
            // 2026-11-22 (owner's order 2026-11-22 10:03 EST;
            // sign-off = his named order here): the document
            // now carries the SHORT form of the standard.
            // RP-105S-1 (build 105 freeze, strip-forced):
            // the steps form document itself was removed
            // with the documents library (owner's strip,
            // build 103) and stays out. The standard it
            // carried stands in the shipped code's own
            // record — NovaUnderLogo.lineFor's KDoc carries
            // the SHORT BUT TO THE POINT standard in so
            // many words — and that seat is what this leg
            // now pins, with the document's absence beside
            // it.
            "10.7 (short form, 2026-11-22; strip form, RP-105S-1) the short-but-to-the-point standard stands in the shipped code's record; the steps form document no longer ships",
            !File(docs, "product/steps-and-thinking.md").exists() &&
                File(src, "NovaUnderLogo.kt").readText().contains("SHORT BUT TO THE POINT")
        )

        println("VC LOOP FIXTURE: ${checks - failures}/$checks checks passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
        println("VC LOOP FIXTURE: ALL PASS")
    }
}
