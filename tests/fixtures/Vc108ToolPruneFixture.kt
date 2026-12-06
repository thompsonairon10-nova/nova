package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Vc108ToolPruneFixture — host proof for vc108 Mechanism 3
 * (TOOL-RESULT PRUNING, Track C §6 P1..P12, in their vc108
 * re-verified form):
 *
 *  P1 stale + large prunes to the exact marker byte-for-byte
 *      (ids and the paired assistant toolCalls byte-identical).
 *  P2 the latest round never prunes, at every round index.
 *  P3 small (<=1,200 chars) never prunes, at any age.
 *  P4 aggregate gate: a turn at <=8,000 total tool chars is
 *      byte-identical after the pass.
 *  P5 walls untouched — EXTENDED with the vc106 pivot path: an
 *      appended pivot wall result (construction-marked, pivot
 *      directive included) is never pruned; a wall-classified
 *      text is never pruned either; lastToolResult's evidence
 *      (the input array / the captured local) keeps the
 *      unpruned text after a later pass.
 *  P6 capture before prune: the NovaToolRecord record holds
 *      the full original (header round-trip + the bare-plant
 *      form F-B3 depends on); a forced write failure means the
 *      result is NOT pruned (no capture mark, no prune).
 *  P7 pointer legs, pinned to the vc108 rule: a shell result
 *      whose own text names the inside-engine job log
 *      (files/linux/jobs/nova-term-<jobId>.log — the timeout
 *      form) points at that job log; a completed shell result
 *      naming no log points at the tool record.
 *  P8 no double-processing / shape separation: cleanupPhase1
 *      over a pruned turn array changes nothing tool-shaped;
 *      the seam over a stored-shape array changes nothing and
 *      compactTranscript is identical either way.
 *  P9 trigger independence: the seam region contains no
 *      window-fraction / compressor-accounting reference, and
 *      Rider 3's frozen form stands untouched in NovaChat.kt:
 *      compactPrepareThreshold at its shipped line form,
 *      windowTokens * 35 / 100.
 *  P10 answering-pass inheritance: aMsgs built from a pruned
 *      msgs (the loop's construction) carries the markers,
 *      exactly one copy each, and none of the full results.
 *  P11 worker-loop parity: both loops route through the one
 *      seam (source pins: two detailed-seam call sites, the
 *      worker's before its NovaBrains.sendSync; two capture
 *      sites), and the seam prunes a worker-shaped array.
 *  P12 the record keeps everything: after a simulated turn
 *      with pruning, the stored chat is byte-identical to the
 *      no-pruning run, the steps snapshot carries the
 *      toolCallId (the current-call holder seam), the tool
 *      record holds every pruned result's full text, and the
 *      accounting (count + folded chars) matches the markers.
 *  Plus the store lifecycle: the 64 MB cap constant, and
 *  pruneToCap oldest-first with the live chat protected.
 *
 * Usage: Vc108ToolPruneFixture <tempdir> <treeRoot>
 */
object Vc108ToolPruneFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun write(f: File, body: String) {
        f.parentFile?.mkdirs()
        f.writeText(body, Charsets.UTF_8)
    }

    private fun user(text: String): JSONObject =
        JSONObject().put("role", "user").put("content", text)

    private fun assistant(calls: List<Pair<String, String>>): JSONObject {
        val o = JSONObject().put("role", "assistant").put("content", "")
        if (calls.isNotEmpty()) {
            val tcs = JSONArray()
            for ((id, name) in calls) {
                tcs.put(JSONObject().put("id", id).put("name", name).put("argsJson", "{}"))
            }
            o.put("toolCalls", tcs)
        }
        return o
    }

    private fun tool(id: String, name: String, content: String, recorded: Boolean = true, chatId: String = "chat-p"): JSONObject {
        val o = JSONObject().put("role", "tool").put("toolCallId", id)
            .put("name", name).put("content", content)
        if (recorded) {
            o.put("toolRecorded", true)
            o.put("recordChatId", chatId)
        }
        return o
    }

    private fun toolContent(msgs: JSONArray, toolCallId: String): String {
        for (i in 0 until msgs.length()) {
            val m = msgs.optJSONObject(i) ?: continue
            if (m.optString("role") == "tool" && m.optString("toolCallId") == toolCallId) {
                return m.optString("content", "")
            }
        }
        return "<missing>"
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        val tree = if (args.size > 1) File(args[1]) else File(".")
        val chatFile = File(tree, "project/src/com/nova/agent/NovaChat.kt")
        val chatSrc = if (chatFile.exists()) chatFile.readText(Charsets.UTF_8) else ""
        check("fixture: NovaChat.kt present for the source pins", chatFile.exists())

        // A loaded store world for the no-dir contract doors.
        val storeWorld = File(dir, "storeWorld")
        storeWorld.mkdirs()
        NovaStore.init(storeWorld)
        val storeDir = NovaStore.currentFile()!!.parentFile!!

        // ================================================================
        // P1 — stale + large prunes to the exact marker
        // ================================================================
        val bigFetch = "F".repeat(12_000)
        val shellTail = "S".repeat(4_000)
        val msgs = JSONArray()
            .put(user("fetch the page, run the thing, check the tabs"))
            .put(assistant(listOf("call-1" to "web_fetch")))
            .put(tool("call-1", "web_fetch", bigFetch))
            .put(assistant(listOf("call-2" to "shell")))
            .put(tool("call-2", "shell", shellTail))
            .put(assistant(listOf("call-3" to "nova_tabs")))
            .put(tool("call-3", "nova_tabs", "T".repeat(300)))
        val asst1Before = msgs.optJSONObject(1).toString()
        val asst2Before = msgs.optJSONObject(3).toString()
        val latest = NovaChat.latestRoundStartOf(msgs)
        check("P1 latestRoundStartOf finds the newest round's assistant entry", latest == 5)
        val (pruned, changed) = NovaChat.pruneStaleToolResults(msgs, latest)
        check("P1 two stale large results prune", changed == 2)
        check(
            "P1 the marker is byte-for-byte the chartered form (tool-record pointer)",
            toolContent(pruned, "call-1") ==
                "[Tool result pruned — web_fetch ran earlier in this turn and its result was used; " +
                "12000 characters folded. Full output: her tool record chat-p/call-1 — " +
                "re-read it with device_files search \"call-1\".]"
        )
        check(
            "P1 role/toolCallId/name of a pruned entry are untouched",
            pruned.optJSONObject(2)?.optString("role") == "tool" &&
                pruned.optJSONObject(2)?.optString("toolCallId") == "call-1" &&
                pruned.optJSONObject(2)?.optString("name") == "web_fetch"
        )
        check(
            "P1 the paired assistant toolCalls entries are byte-identical",
            pruned.optJSONObject(1).toString() == asst1Before &&
                pruned.optJSONObject(3).toString() == asst2Before
        )
        check(
            "P1 the seam is copy-in/copy-out (the input array still holds the full results)",
            toolContent(msgs, "call-1") == bigFetch && toolContent(msgs, "call-2") == shellTail
        )

        // ================================================================
        // P2 — latest round never prunes (at every round index)
        // ================================================================
        run {
            val m2 = JSONArray()
                .put(user("two rounds"))
                .put(assistant(listOf("r1" to "web_fetch")))
                .put(tool("r1", "web_fetch", "A".repeat(5_000)))
                .put(assistant(listOf("r2" to "web_fetch")))
                .put(tool("r2", "web_fetch", "B".repeat(12_000)))
            val (p2, c2) = NovaChat.pruneStaleToolResults(m2, NovaChat.latestRoundStartOf(m2))
            check(
                "P2 the latest round's 12,000-char result rides verbatim (only the stale one folds)",
                c2 == 1 && toolContent(p2, "r2") == "B".repeat(12_000) &&
                    toolContent(p2, "r1").startsWith(NovaChat.TOOL_PRUNE_MARKER_PREFIX)
            )
            val m1 = JSONArray()
                .put(user("one round"))
                .put(assistant(listOf("only" to "web_fetch")))
                .put(tool("only", "web_fetch", "C".repeat(12_000)))
            val (p1, c1) = NovaChat.pruneStaleToolResults(m1, NovaChat.latestRoundStartOf(m1))
            check(
                "P2 a single-round turn prunes nothing (nothing is stale yet)",
                c1 == 0 && toolContent(p1, "only") == "C".repeat(12_000)
            )
        }

        // ================================================================
        // P3 — small never prunes
        // ================================================================
        run {
            val m = JSONArray()
                .put(user("small first"))
                .put(assistant(listOf("s1" to "nova_tabs")))
                .put(tool("s1", "nova_tabs", "D".repeat(300)))
                .put(assistant(listOf("s2" to "web_fetch")))
                .put(tool("s2", "web_fetch", "E".repeat(12_000)))
                .put(assistant(listOf("s3" to "nova_tabs")))
                .put(tool("s3", "nova_tabs", "F".repeat(100)))
            val (p, c) = NovaChat.pruneStaleToolResults(m, NovaChat.latestRoundStartOf(m))
            check(
                "P3 the 300-char stale confirmation survives verbatim; only the large stale result folds",
                c == 1 && toolContent(p, "s1") == "D".repeat(300) &&
                    toolContent(p, "s2").startsWith(NovaChat.TOOL_PRUNE_MARKER_PREFIX)
            )
            // Exactly at the bound: 1,200 is NOT > 1,200.
            val mB = JSONArray()
                .put(user("boundary"))
                .put(assistant(listOf("b1" to "web_fetch")))
                .put(tool("b1", "web_fetch", "G".repeat(1_200)))
                .put(assistant(listOf("b2" to "web_fetch")))
                .put(tool("b2", "web_fetch", "H".repeat(12_000)))
                .put(assistant(listOf("b3" to "nova_tabs")))
                .put(tool("b3", "nova_tabs", "I".repeat(50)))
            val (pB, cB) = NovaChat.pruneStaleToolResults(mB, NovaChat.latestRoundStartOf(mB))
            check(
                "P3 a result of exactly 1,200 chars never prunes (the bound is strictly over)",
                cB == 1 && toolContent(pB, "b1") == "G".repeat(1_200)
            )
        }

        // ================================================================
        // P4 — aggregate gate
        // ================================================================
        run {
            val m = JSONArray()
                .put(user("light turn"))
                .put(assistant(listOf("a1" to "web_fetch")))
                .put(tool("a1", "web_fetch", "J".repeat(5_000)))
                .put(assistant(listOf("a2" to "web_fetch")))
                .put(tool("a2", "web_fetch", "K".repeat(2_000)))
                .put(assistant(listOf("a3" to "nova_tabs")))
                .put(tool("a3", "nova_tabs", "L".repeat(100)))
            val before = m.toString()
            val (p, c) = NovaChat.pruneStaleToolResults(m, NovaChat.latestRoundStartOf(m))
            check(
                "P4 a turn at <=8,000 total tool chars is byte-identical after the pass",
                c == 0 && p.toString() == before
            )
        }

        // ================================================================
        // P5 — walls untouched (incl. the vc106 pivot path)
        // ================================================================
        run {
            val wallBase = "Not run: her Linux isn't set up yet. That is the one thing missing. " +
                "Detail from the engine ladder follows. ".repeat(30)
            val directive = NovaTurnWall.pivotDirective(NovaTurnWall.LINUX_NOT_SET_UP, wallBase) ?: ""
            check("P5 the pivot directive composes for the Linux wall", directive.isNotEmpty())
            val pivotContent = wallBase + "\n\n" + directive
            val pivotEntry = tool("w1", "shell", pivotContent)
                .put("wall", true).put("wallKind", NovaTurnWall.LINUX_NOT_SET_UP)
            val m = JSONArray()
                .put(user("install it"))
                .put(assistant(listOf("w1" to "shell")))
                .put(pivotEntry)
                .put(assistant(listOf("w2" to "web_fetch")))
                .put(tool("w2", "web_fetch", "M".repeat(9_000)))
                .put(assistant(listOf("w3" to "nova_tabs")))
                .put(tool("w3", "nova_tabs", "N".repeat(80)))
            // The failure-exit evidence pair, captured from the
            // unpruned text exactly as the loop captures it.
            val lastToolResult = pivotContent
            val (p, c) = NovaChat.pruneStaleToolResults(m, NovaChat.latestRoundStartOf(m))
            check(
                "P5 (pivot path) the appended pivot wall result survives byte-identical, directive included",
                toolContent(p, "w1") == pivotContent && c == 1 &&
                    toolContent(p, "w2").startsWith(NovaChat.TOOL_PRUNE_MARKER_PREFIX)
            )
            check(
                "P5 lastToolResult still holds the unpruned wall text after the pass",
                lastToolResult == pivotContent && toolContent(m, "w1") == pivotContent
            )
            // Wall-classified text with NO construction marks:
            // the classifier leg still excludes it.
            val bareWall = "That action was not approved, so nothing ran. " + "O".repeat(2_000)
            val mBare = JSONArray()
                .put(user("do the gated thing"))
                .put(assistant(listOf("bw" to "shell")))
                .put(tool("bw", "shell", bareWall))
                .put(assistant(listOf("bw2" to "web_fetch")))
                .put(tool("bw2", "web_fetch", "P".repeat(9_000)))
                .put(assistant(listOf("bw3" to "nova_tabs")))
                .put(tool("bw3", "nova_tabs", "Q".repeat(80)))
            val (pBare, _) = NovaChat.pruneStaleToolResults(mBare, NovaChat.latestRoundStartOf(mBare))
            check(
                "P5 a wall-classified result is never pruned even without construction marks",
                toolContent(pBare, "bw") == bareWall
            )
            // Source pin: non-pivot walls + APPROVAL_REFUSED
            // settle BEFORE the append in the loop (they never
            // reach the array) — the wall leg precedes the append.
            // SO-179-2 re-pin 2026-11-27 (parent grant at the vc179 bake):
            // build 87's Part 4 changed the seam call itself — it now
            // carries NovaWallMechanics.loadEntries() as the third
            // argument; the needle is the exact new call text (the same
            // seam Vc106PivotFixture F7 pins under SO-179-1).
            // SO-183-2 re-pin 2026-11-27 (parent grant at the vc183 bake):
            // build 91 hoisted the entries load into a wallEntries local
            // beside the new display load; the needle is the exact new
            // call text carrying that local.
            val wallLeg = chatSrc.indexOf("NovaTurnWall.pivotDirective(\n                            wallKind, resultText, wallEntries\n                        )")
            val appendLeg = chatSrc.indexOf("msgs.put(toolEntry)")
            check(
                "P5 source pin: the loop's wall leg precedes the tool append (non-pivot walls never reach the array)",
                wallLeg >= 0 && appendLeg > wallLeg &&
                    chatSrc.contains("toolEntry.put(\"wall\", true)")
            )
        }

        // ================================================================
        // P6 — capture before prune (the NovaToolRecord store)
        // ================================================================
        run {
            val full = "web_fetch full output line\n" + "R".repeat(5_000)
            check(
                "P6 capture through the loaded-store doors lands",
                NovaToolRecord.capture("chat-p6", "call-cap", "web_fetch", full)
            )
            check(
                "P6 the record reads back byte-identical (header stripped)",
                NovaToolRecord.read("chat-p6", "call-cap") == full
            )
            val listed = NovaToolRecord.listNewest(50)
            val entry = listed.firstOrNull { it.chatId == "chat-p6" && it.toolCallId == "call-cap" }
            check(
                "P6 listNewest surfaces the record with header tool name, ts and chars",
                entry != null && entry.toolName == "web_fetch" && entry.chars == full.length && entry.ts > 0
            )
            // The bare plant (F-B3's form): no header at all.
            val bareBody = "shell ran: gradle assembleDebug\nBUILD-OK-1234 finished in 42s\n"
            write(File(storeDir, "archive/tool-results/chat-bare/call-bare.txt"), bareBody)
            val bare = NovaToolRecord.listNewest(50)
                .firstOrNull { it.chatId == "chat-bare" && it.toolCallId == "call-bare" }
            check(
                "P6 a bare .txt planted at the contract path surfaces, tool name derived from its first line",
                bare != null && bare.toolName == "shell" && bare.chars == bareBody.length &&
                    NovaToolRecord.read("chat-bare", "call-bare") == bareBody
            )
            check(
                "P6 an unknown record reads as null",
                NovaToolRecord.read("chat-p6", "no-such-call") == null &&
                    NovaToolRecord.read("../chat-p6", "call-cap") == null
            )
            // Forced write failure: a path-shaped id is refused,
            // and a store whose archive path is a file cannot be
            // written — both read as capture failure.
            val badDir = File(dir, "badStore")
            badDir.mkdirs()
            write(File(badDir, "archive"), "not a directory")
            check(
                "P6 forced write failures report false (path-shaped id; unwritable store)",
                !NovaToolRecord.write(storeDir, "../evil", "call-x", "shell", "boom") &&
                    !NovaToolRecord.write(badDir, "chat-x", "call-x", "shell", "boom")
            )
            // ...and an uncaptured result is never pruned.
            val m = JSONArray()
                .put(user("uncaptured"))
                .put(assistant(listOf("u1" to "web_fetch")))
                .put(tool("u1", "web_fetch", "S".repeat(9_000), recorded = false))
                .put(assistant(listOf("u2" to "web_fetch")))
                .put(tool("u2", "web_fetch", "T".repeat(9_000)))
                .put(assistant(listOf("u3" to "nova_tabs")))
                .put(tool("u3", "nova_tabs", "U".repeat(60)))
            val (p, c) = NovaChat.pruneStaleToolResults(m, NovaChat.latestRoundStartOf(m))
            check(
                "P6 the uncaptured stale result rides verbatim; only the captured one folds",
                c == 1 && toolContent(p, "u1") == "S".repeat(9_000) &&
                    toolContent(p, "u2").startsWith(NovaChat.TOOL_PRUNE_MARKER_PREFIX)
            )
        }

        // ================================================================
        // P7 — pointer legs (the vc108 rule)
        // ================================================================
        run {
            val timeoutText = NovaChatDoors.shellResultText(
                NovaLinuxCore.TermOutcome(NovaLinuxCore.TermState.RUNNING, "", null),
                "working…\n" + "V".repeat(3_000),
                timedOut = true,
                logFileName = "nova-term-shell-7.log"
            )
            check(
                "P7 the timeout shell text names its job log (the leg's precondition)",
                timeoutText.contains("nova-term-shell-7.log") && timeoutText.length > 1_200
            )
            val m = JSONArray()
                .put(user("run it"))
                .put(assistant(listOf("t1" to "shell")))
                .put(tool("t1", "shell", timeoutText))
                .put(assistant(listOf("t2" to "web_fetch")))
                .put(tool("t2", "web_fetch", "W".repeat(9_000)))
                .put(assistant(listOf("t3" to "nova_tabs")))
                .put(tool("t3", "nova_tabs", "X".repeat(60)))
            val (p, _) = NovaChat.pruneStaleToolResults(m, NovaChat.latestRoundStartOf(m))
            check(
                "P7 a pruned timeout shell result points at the inside-engine job log, not the tool record",
                toolContent(p, "t1") ==
                    "[Tool result pruned — shell ran earlier in this turn and its result was used; " +
                    "${timeoutText.length} characters folded. Full output: her Linux's jobs folder " +
                    "(files/linux/jobs), log nova-term-shell-7.log.]"
            )
            // A completed shell result names no log: the tool
            // record is its pointer.
            val doneText = NovaChatDoors.shellResultText(
                NovaLinuxCore.TermOutcome(NovaLinuxCore.TermState.OK, "", 0),
                "Y".repeat(3_000)
            )
            val mD = JSONArray()
                .put(user("run it"))
                .put(assistant(listOf("d1" to "shell")))
                .put(tool("d1", "shell", doneText))
                .put(assistant(listOf("d2" to "web_fetch")))
                .put(tool("d2", "web_fetch", "Z".repeat(9_000)))
                .put(assistant(listOf("d3" to "nova_tabs")))
                .put(tool("d3", "nova_tabs", "1".repeat(60)))
            val (pD, _) = NovaChat.pruneStaleToolResults(mD, NovaChat.latestRoundStartOf(mD))
            check(
                "P7 a completed shell result (no log named) points at the tool record",
                toolContent(pD, "d1").contains("her tool record chat-p/d1") &&
                    !toolContent(pD, "d1").contains("jobs folder")
            )
        }

        // ================================================================
        // P8 — no double-processing / shape separation
        // ================================================================
        run {
            val m = JSONArray()
                .put(user("shapes"))
                .put(assistant(listOf("h1" to "web_fetch")))
                .put(tool("h1", "web_fetch", "2".repeat(9_000)))
                .put(assistant(listOf("h2" to "web_fetch")))
                .put(tool("h2", "web_fetch", "3".repeat(9_000)))
                .put(assistant(listOf("h3" to "nova_tabs")))
                .put(tool("h3", "nova_tabs", "4".repeat(60)))
            val (p, _) = NovaChat.pruneStaleToolResults(m, NovaChat.latestRoundStartOf(m))
            val (cleaned, _) = NovaChat.cleanupPhase1(p)
            var toolShapeStable = cleaned.length() == p.length()
            for (i in 0 until p.length()) {
                val a = p.optJSONObject(i) ?: continue
                if (a.optString("role") != "tool") continue
                val b = cleaned.optJSONObject(i)
                if (b == null || b.optString("content") != a.optString("content") ||
                    b.optString("toolCallId") != a.optString("toolCallId")
                ) {
                    toolShapeStable = false
                }
            }
            check(
                "P8 cleanupPhase1 over a pruned turn array changes nothing tool-shaped",
                toolShapeStable
            )
            val stored = JSONArray()
                .put(JSONObject().put("id", "m1").put("kind", "user").put("text", "hello there").put("ts", 1L))
                .put(JSONObject().put("id", "m2").put("kind", "nova").put("text", "a stored answer " + "5".repeat(300)).put("ts", 2L))
                .put(JSONObject().put("id", "m3").put("kind", "user").put("text", "and again").put("ts", 3L))
            val storedBefore = stored.toString()
            val transcriptBefore = NovaChat.compactTranscript(stored)
            val (pS, cS) = NovaChat.pruneStaleToolResults(stored, NovaChat.latestRoundStartOf(stored))
            check(
                "P8 the seam over a stored-shape array changes nothing; compactTranscript is identical",
                cS == 0 && pS.toString() == storedBefore &&
                    NovaChat.compactTranscript(pS) == transcriptBefore
            )
            // Idempotence: a second pass over a pruned array
            // folds nothing more.
            val (p2, c2) = NovaChat.pruneStaleToolResults(p, NovaChat.latestRoundStartOf(p))
            check("P8 a second pass over a pruned array is a no-op", c2 == 0 && p2.toString() == p.toString())
        }

        // ================================================================
        // P9 — trigger independence (Rider 3 composition)
        // ================================================================
        run {
            val seamStart = chatSrc.indexOf("fun toolResultPointer")
            val seamEnd = chatSrc.indexOf("The protected head's end index", seamStart)
            val seam = if (seamStart >= 0 && seamEnd > seamStart) chatSrc.substring(seamStart, seamEnd) else ""
            check("P9 the seam region is found in NovaChat.kt", seam.isNotEmpty())
            check(
                "P9 the seam holds no window-fraction or compressor-accounting reference",
                seam.isNotEmpty() &&
                    !seam.contains("compactThreshold") && !seam.contains("usageAnchor") &&
                    !seam.contains("carriedTokensOf") && !seam.contains("windowTokens") &&
                    !seam.contains("compactPrepareThreshold")
            )
            check(
                // RE-PIN (vc140 freeze, owner order
                // 2026-11-21 — freeze addition A1):
                // preparation moves 35% → 20% of the window.
                "P9 Rider 3's form as amended by vc140 A1 (20% of the window, per model)",
                chatSrc.contains("fun compactPrepareThreshold(windowTokens: Long): Long = windowTokens * 20 / 100")
            )
            check(
                "P9 the seam's own constants are the chartered round-age + size numbers",
                NovaChat.TOOL_PRUNE_MIN_CHARS == 1_200 && NovaChat.TOOL_PRUNE_AGGREGATE_CHARS == 8_000
            )
        }

        // ================================================================
        // P10 — answering-pass inheritance
        // ================================================================
        run {
            val m = JSONArray()
                .put(user("inherit"))
                .put(assistant(listOf("i1" to "web_fetch")))
                .put(tool("i1", "web_fetch", "CANARY-FULL-108 " + "6".repeat(9_000)))
                .put(assistant(listOf("i2" to "shell")))
                .put(tool("i2", "shell", "7".repeat(9_000)))
            // Prune at the deciding round's boundary first (as
            // the loop does — the latest completed round, i2,
            // stands; i1 folds), THEN the deciding draft lands
            // and aMsgs is built exactly as the loop's answering
            // pass builds it (msgs minus the draft + the
            // answer-now instruction).
            val outcome = NovaChat.pruneStaleToolResultsDetailed(m, NovaChat.latestRoundStartOf(m))
            val withDraft = JSONArray()
            for (i in 0 until outcome.msgs.length()) withDraft.put(outcome.msgs.get(i))
            withDraft.put(assistant(listOf()))
            val aMsgs = JSONArray()
            for (i in 0 until withDraft.length() - 1) aMsgs.put(withDraft.get(i))
            aMsgs.put(JSONObject().put("role", "user").put("content", "Answer my last message now, in full, yourself."))
            // Counted per entry, not over the serialized array:
            // the host org.json jar escapes non-ASCII in
            // toString, so a text split on the marker's em dash
            // would count nothing — the entries are the truth.
            var markerCount = 0
            var canaryRides = false
            for (i in 0 until aMsgs.length()) {
                val c = aMsgs.optJSONObject(i)?.optString("content", "") ?: ""
                if (c.startsWith(NovaChat.TOOL_PRUNE_MARKER_PREFIX)) markerCount++
                if (c.contains("CANARY-FULL-108")) canaryRides = true
            }
            check(
                "P10 the answering pass inherits the pruned copy (marker exactly once, no full stale result, latest round verbatim)",
                outcome.prunedCount == 1 && markerCount == 1 && !canaryRides &&
                    toolContent(aMsgs, "i2") == "7".repeat(9_000)
            )
        }

        // ================================================================
        // P11 — worker-loop parity (source pins + the seam itself)
        // ================================================================
        run {
            val seamCalls = chatSrc.split("pruneStaleToolResultsDetailed(msgs, latestRoundStartOf(msgs))").size - 1
            check(
                "P11 both loops call the ONE seam (main loop + roster worker loop)",
                seamCalls == 2
            )
            val captureCalls = chatSrc.split("NovaToolRecord.capture(recordChatId, c.id, c.name, resultText)").size - 1
            check(
                "P11 both append sites capture before append (main + worker)",
                captureCalls == 2
            )
            val workerStart = chatSrc.indexOf("private fun runRosterWorker(")
            val workerEnd = chatSrc.indexOf("private fun executeWorkerTool(", workerStart)
            val worker = if (workerStart >= 0 && workerEnd > workerStart) chatSrc.substring(workerStart, workerEnd) else ""
            // vc108 GATE CORRECTION, pre-freeze (Leg 4 — chartered
            // per-seat tool selection, LEG4-INSPECTION §2.4): the
            // needle below named the worker send's pre-vc108 line
            // shape ("val reply = NovaBrains.sendSync"); Leg 4
            // stashes the WORKER tool seat around that same plain
            // sendSync door (withToolSeat), so the statement now
            // opens with the stash call. The pin's truth is
            // unchanged — the prune still precedes the send, and
            // the loop still never goes through requestBrainReply
            // — so the needle re-binds to the sendSync call text
            // itself (the same text Vc101RouterFixture pins).
            // BUILD 144 GATE CORRECTION: the send needle re-binds
            // to the shipped call shape — the worker send grew a
            // withPick wrapper (pre-144; the one-line needle was
            // already absent, and this check already red, on the
            // untouched base). The pinned truth is unchanged: the
            // prune still precedes the send on both roads of the
            // loop, and the loop never goes through
            // requestBrainReply.
            check(
                "P11 the worker loop prunes before its NovaBrains.sendSync calls (it never goes through requestBrainReply)",
                worker.isNotEmpty() &&
                    worker.indexOf("pruneStaleToolResultsDetailed") in 0 until worker.indexOf("system, msgs, withTools = true,") &&
                    !worker.contains("requestBrainReply(")
            )
            val wm = JSONArray()
                .put(user("worker subtask"))
                .put(assistant(listOf("wk1" to "device_files")))
                .put(tool("wk1", "device_files", "8".repeat(9_000)))
                .put(assistant(listOf("wk2" to "device_files")))
                .put(tool("wk2", "device_files", "9".repeat(9_000)))
                .put(assistant(listOf("wk3" to "contacts")))
                .put(tool("wk3", "contacts", "0".repeat(60)))
            val (wp, wc) = NovaChat.pruneStaleToolResults(wm, NovaChat.latestRoundStartOf(wm))
            check(
                "P11 the seam prunes a worker-shaped array the same way (stale rounds fold, latest stands)",
                wc == 2 && toolContent(wp, "wk1").startsWith(NovaChat.TOOL_PRUNE_MARKER_PREFIX) &&
                    toolContent(wp, "wk2").startsWith(NovaChat.TOOL_PRUNE_MARKER_PREFIX) &&
                    toolContent(wp, "wk3") == "0".repeat(60)
            )
        }

        // ================================================================
        // P12 — the record keeps everything
        // ================================================================
        run {
            // Stored chat: user/nova kinds only — a simulated
            // turn must leave it byte-identical.
            val stored = JSONArray()
                .put(JSONObject().put("id", "s1").put("kind", "user").put("text", "build the thing").put("ts", 10L))
                .put(JSONObject().put("id", "s2").put("kind", "nova").put("text", "On it.").put("ts", 11L))
            val storedBefore = stored.toString()

            // Simulated turn: capture each result at production,
            // append, prune at the boundary.
            val r1 = "first result body " + "a".repeat(9_000)
            val r2 = "second result body " + "b".repeat(9_000)
            val cap1 = NovaToolRecord.capture("chat-p12", "call-s1", "web_fetch", r1)
            val cap2 = NovaToolRecord.capture("chat-p12", "call-s2", "shell", r2)
            val m = JSONArray()
                .put(user("build the thing"))
                .put(assistant(listOf("call-s1" to "web_fetch")))
                .put(tool("call-s1", "web_fetch", r1, recorded = cap1, chatId = "chat-p12"))
                .put(assistant(listOf("call-s2" to "shell")))
                .put(tool("call-s2", "shell", r2, recorded = cap2, chatId = "chat-p12"))
                .put(assistant(listOf("call-s3" to "nova_tabs")))
                .put(tool("call-s3", "nova_tabs", "c".repeat(60), chatId = "chat-p12"))
            val outcome = NovaChat.pruneStaleToolResultsDetailed(m, NovaChat.latestRoundStartOf(m))
            check(
                "P12 the stored chat is byte-identical after a turn with pruning (transcript untouched)",
                stored.toString() == storedBefore
            )
            check(
                "P12 the tool record holds every pruned result's full text",
                NovaToolRecord.read("chat-p12", "call-s1") == r1 &&
                    NovaToolRecord.read("chat-p12", "call-s2") == r2
            )
            check(
                "P12 accounting matches the markers (count + folded chars)",
                outcome.prunedCount == 2 && outcome.foldedChars == r1.length + r2.length &&
                    toolContent(outcome.msgs, "call-s1").contains("${r1.length} characters folded") &&
                    toolContent(outcome.msgs, "call-s2").contains("${r2.length} characters folded")
            )
            // The step seam: the holder stamps the call id onto
            // the steps its production emits, and the snapshot
            // carries it.
            NovaSteps.beginTurn()
            NovaSteps.beginToolCall("call-s1")
            val step = NovaSteps.emitTool("tool", "globe", "web_fetch", target = "https://example.com")
            NovaSteps.endToolCall()
            val plain = NovaSteps.emit("tool", "clock", "Queued")
            val snap = NovaSteps.snapshotJson()
            var snapHasId = false
            for (i in 0 until snap.length()) {
                val o = snap.optJSONObject(i) ?: continue
                if (o.optString("toolCallId") == "call-s1") snapHasId = true
            }
            check(
                "P12 steps carry the toolCallId through the holder seam; steps outside a call carry none",
                step.toolCallId == "call-s1" && plain.toolCallId.isEmpty() && snapHasId &&
                    !plain.toJson().has("toolCallId")
            )
            NovaSteps.takeLiveSnapshot()
            check(
                "P12 the per-turn accounting journal line exists at both loops (source pin)",
                chatSrc.split("Tool-result pruning folded").size - 1 == 2 &&
                    chatSrc.contains("toolPruneCount") && chatSrc.contains("workerPruneCount")
            )
        }

        // ================================================================
        // Store lifecycle — the cap idiom
        // ================================================================
        run {
            check(
                "lifecycle: the cap is the NovaArchive idiom number (64 MB)",
                NovaToolRecord.CAP_BYTES == 64L * 1024 * 1024 &&
                    NovaToolRecord.CAP_BYTES == NovaArchive.SNAPSHOT_CAP_BYTES
            )
            val dirL = File(dir, "lifecycleStore")
            dirL.mkdirs()
            val body = "d".repeat(1_000)
            NovaToolRecord.write(dirL, "chat-old", "call-o1", "shell", body, ts = 1_000L, liveChatId = "chat-old")
            NovaToolRecord.write(dirL, "chat-old", "call-o2", "shell", body, ts = 2_000L, liveChatId = "chat-old")
            NovaToolRecord.write(dirL, "chat-old", "call-o3", "shell", body, ts = 3_000L, liveChatId = "chat-old")
            NovaToolRecord.write(dirL, "chat-new", "call-n1", "shell", body, ts = 4_000L, liveChatId = "chat-new")
            NovaToolRecord.write(dirL, "chat-new", "call-n2", "shell", body, ts = 5_000L, liveChatId = "chat-new")
            val totalBefore = NovaToolRecord.totalBytes(dirL)
            val prunedRefs = NovaToolRecord.pruneToCap(dirL, liveChatId = "chat-new", capBytes = 2_500L)
            val remaining = NovaToolRecord.listNewest(dirL, 50)
            check(
                "lifecycle: pruneToCap prunes oldest-first and never the live (newest) chat's records",
                prunedRefs == listOf("chat-old/call-o1", "chat-old/call-o2", "chat-old/call-o3") &&
                    remaining.size == 2 && remaining.all { it.chatId == "chat-new" } &&
                    NovaToolRecord.totalBytes(dirL) <= 2_500L && totalBefore > 2_500L
            )
        }

        if (failures == 0) {
            println("VC108 TOOL PRUNE FIXTURE: ALL PASS ($checks checks)")
        } else {
            println("VC108 TOOL PRUNE FIXTURE: $failures FAILURES of $checks checks")
            kotlin.system.exitProcess(1)
        }
    }
}
