package com.nova.agent

import java.io.File

/**
 * vc135 — WHOLE-MESSAGE COVERAGE fixture (the "chat leakage"
 * fix; owner defect report 2026-11-20 20:56 EST).
 *
 * House pattern: the shipped mechanism's pure core
 * (NovaCoverage) is host-EVALUATED with scripted inputs —
 * including the owner's screenshot message verbatim — and the
 * wiring is source-pinned (seam placement, latch, deadline,
 * journal, door threading, wire carry-forward).
 *
 * Base note (Phase 2, on the vc133 frozen base): vc111 and
 * vc132 have NOT landed in this base — the queue leg below
 * pins the CURRENT base's queue shape (the single-slot
 * queuedText) as the baseline the freeze-era re-check reads,
 * and the mode leg pins the check's mode-blindness (no mode
 * state exists in this base to read). Both re-checks are
 * freeze debts, named in the lane fence. vc115 has not landed
 * either: withGoldfish still stands in appendMessage on this
 * base — the legs pin that the coverage check is a SEPARATE
 * mechanism that neither lives there nor writes any review
 * text, and does not touch outputCheck.
 *
 * Usage: Vc135CoverageFixture <tempdir> <lane-root>
 */
object Vc135CoverageFixture {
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
        val chatSrc = src("project/src/com/nova/agent/NovaChat.kt")
        val brainsSrc = src("project/src/com/nova/agent/NovaBrains.kt")
        val contextSrc = src("project/src/com/nova/agent/NovaContext.kt")
        // vc212 (RP-212-4): the NovaFallback.kt source load is out —
        // the file is deleted whole and its last consumers (the
        // LOCAL_SCOPE legs) retired with it.
        val coverageSrc = src("project/src/com/nova/agent/NovaCoverage.kt")
        val phoneCore = src("project/assets/phone-core.txt")
        // FREEZE RE-POINT (build 65): the merged base's docs are
        // categorized — chat.md under product/, updates.md
        // under product/. Content checks stand unchanged.
        // RP-105S-2 (build 105 freeze, strip-forced): the
        // documents library was removed by the owner's strip
        // (build 103) and stays out — neither document ships,
        // so the reads below no longer throw on their
        // absence; section 14 pins the shipped truth.
        fun srcOrEmpty(rel: String): String {
            val f = File(tree, rel)
            return if (f.isFile) f.readText() else ""
        }
        val chatDoc = srcOrEmpty("project/assets/docs/product/chat.md")
        val updatesDoc = srcOrEmpty("project/assets/docs/product/updates.md")

        // ---------- 1. THE OWNER'S SCREENSHOT SCENARIO (named case) ----------
        // His message verbatim (2026-11-20 20:44 EST): greeting +
        // his day + the real ask; a notifications check fired
        // mid-turn and the ask was never answered.
        val shot = "We good but I had a good day trying to stay focused on the big picture...this app is all I got ...what can u do so it can run smooth"
        check(
            "vc135 coverage screenshot: the gate fires on the screenshot message with tool activity (the displacement case)",
            NovaCoverage.gateFires(shot, toolActivity = true, doorRemainder = false)
        )
        check(
            "vc135 coverage screenshot: the gate ALSO fires on the message's own shape alone (>=2 signals, no tools)",
            NovaCoverage.gateFires(shot, toolActivity = false, doorRemainder = false) &&
                NovaCoverage.gateSignals(shot, doorRemainder = false) >= 2
        )
        check(
            "vc135 coverage screenshot: the part estimate is >= 2 (journal count)",
            NovaCoverage.partEstimate(shot) >= 2
        )
        val shotDraft = "Good to hear it — glad the day went well."
        val shotCompleted = "Good to hear it — glad the day went well. For running smooth: I keep her background work lean, fold old chats before they get heavy, and keep the Linux workspace tidy — the big wins are closing what she is not using and letting the fold do its work."
        val shotSettle = NovaCoverage.settle(shotDraft, shotCompleted, null)
        check(
            "vc135 coverage screenshot: a completion replaces the greeting-only draft before the send, byte-for-byte the completion's own text",
            shotSettle.text == shotCompleted && shotSettle.fromContinuation &&
                shotSettle.journalTail == "completed=1 via=continuation"
        )
        check(
            "vc135 coverage screenshot: the continuation prompt carries his message verbatim, the draft, and the decomposition order",
            NovaCoverage.continuationPrompt(shot, shotDraft).contains(shot) &&
                NovaCoverage.continuationPrompt(shot, shotDraft).contains(shotDraft) &&
                NovaCoverage.continuationPrompt(shot, shotDraft).contains("List every part of his message")
        )

        // ---------- 2. Multi-part, no tools ----------
        val three = "What's my balance? Did the invoice get paid? And when is the Martinez delivery due?"
        check(
            "vc135 coverage multipart: three asks fire the gate on shape alone (no tool activity)",
            NovaCoverage.gateFires(three, toolActivity = false, doorRemainder = false) &&
                NovaCoverage.partEstimate(three) == 3
        )
        val oneAnswered = "Your balance is \$412."
        val allAnswered = "Your balance is \$412. The invoice was paid Tuesday. The Martinez delivery is due Friday."
        check(
            "vc135 coverage multipart: the settled answer is the completion covering all three parts",
            NovaCoverage.settle(oneAnswered, allAnswered, null).text == allAnswered
        )
        check(
            "vc135 coverage multipart: a continuation equal to the draft means the draft already covered it (via=draft, draft settles)",
            NovaCoverage.settle(allAnswered, allAnswered, null).let {
                it.text == allAnswered && !it.fromContinuation && it.journalTail == "answered in full via=draft"
            }
        )

        // ---------- 3. Gate negative ----------
        check(
            "vc135 coverage gate-negative: a short single-part message never fires the check (no round, no journal)",
            !NovaCoverage.gateFires("ok thanks", toolActivity = false, doorRemainder = false) &&
                NovaCoverage.partEstimate("ok thanks") == 1 &&
                !NovaCoverage.gateFires("Sounds good", toolActivity = false, doorRemainder = false)
        )

        // ---------- 4. Soft-fail ----------
        check(
            "vc135 coverage soft-fail: an errored continuation settles the standing draft, journalled",
            NovaCoverage.settle(oneAnswered, null, "timeout").let {
                it.text == oneAnswered && !it.fromContinuation && it.journalTail.contains("soft-failed")
            }
        )
        check(
            "vc135 coverage soft-fail: a blank continuation settles the standing draft the same way — the check never eats an answer",
            NovaCoverage.settle(oneAnswered, "", null).text == oneAnswered &&
                NovaCoverage.settle(oneAnswered, "   ", null).text == oneAnswered &&
                NovaCoverage.settle(oneAnswered, null, null).text == oneAnswered
        )

        // ---------- 5. Once-latch + seam (source pins) ----------
        val iVoiceClean = chatSrc.indexOf("val voiceClean = NovaVoiceCheck.stripLeadingGeneric(answerText)")
        val iGate = chatSrc.indexOf("NovaCoverage.gateFires(userText, turnToolActivity, ctx.doorNote != null)", iVoiceClean)
        val iLatchSet = chatSrc.indexOf("coverageSpent = true", iGate)
        // FREEZE RE-PIN (build 65): the merged runTurn seals its
        // turn on a NovaTurnContext — coverageComplete takes
        // (ctx, ...) and the settle append carries ctx.
        val iComplete = chatSrc.indexOf("coverageComplete(ctx, userText, voiceClean, msgs, system, deadline)", iLatchSet)
        val iSettleAppend = chatSrc.indexOf("appendNovaWithSteps(ctx, prefix + honestyPass(ctx, userText, settledText), reveal = true, reviewEligible = true)", iComplete)
        check(
            "vc135 coverage seam: the check sits in runTurn's terminal block — after voiceClean, before the settle append, which settles settledText",
            iVoiceClean >= 0 && iGate > iVoiceClean && iComplete > iGate && iSettleAppend > iComplete
        )
        check(
            "vc135 coverage latch: the once-latch is declared per turn, gates the seam, and is set BEFORE the completion round runs (exactly one round)",
            chatSrc.contains("var coverageSpent = false") &&
                chatSrc.contains("!coverageSpent &&") &&
                iLatchSet > iGate && iLatchSet < iComplete &&
                chatSrc.split("coverageComplete(ctx, userText, voiceClean").size - 1 == 1
        )
        val iCovFn = chatSrc.indexOf("private fun coverageComplete(")
        val covFn = if (iCovFn >= 0) chatSrc.substring(iCovFn, minOf(iCovFn + 2600, chatSrc.length)) else ""
        check(
            "vc135 coverage round: the completion travels the answering door (requestAnsweringReply — no tools, not a loop round), over the turn's own history plus the coverage instruction",
            covFn.contains("requestAnsweringReply(ctx, system, cMsgs)") &&
                covFn.contains("NovaCoverage.continuationPrompt(userText, draft)")
        )
        check(
            "vc135 coverage deadline: the round is deadline-checked before firing, with NovaCoverage's reserve, and the skip is journalled",
            covFn.contains("deadline - NovaCoverage.DEADLINE_RESERVE_MS") &&
                covFn.contains("check skipped: deadline") &&
                NovaCoverage.DEADLINE_RESERVE_MS == 30_000L
        )
        check(
            "vc135 coverage journal: the seam writes the one chat/coverage record (parts + outcome tail) and nothing else surfaces",
            covFn.contains("NovaJournal.write(\"chat\", \"coverage\", \"parts=\$parts \${outcome.journalTail}\")") &&
                !covFn.contains("appendMessage") && !covFn.contains("appendNovaWithSteps")
        )

        // ---------- 6. Door-route remainder ----------
        check(
            "vc135 doors: a remember save carrying a question continues (fact + 'Also <question>?')",
            NovaCoverage.doorContinues("remember: the gate code is 4419. Also what's the weather tomorrow?")
        )
        check(
            "vc135 doors gate-negative: a pure one-part save does NOT continue — save + echo, no brain round",
            !NovaCoverage.doorContinues("remember: the gate code is 4419") &&
                !NovaCoverage.doorContinues("idea: a red bike") &&
                !NovaCoverage.doorContinues("remember: bread and milk")
        )
        check(
            "vc135 doors wiring: saveLine sets the continuation note under doorContinues; memoryOff sets it ungated (refusal release)",
            chatSrc.contains("if (NovaCoverage.doorContinues(t)) {") &&
                chatSrc.contains("doorContinuationNote = \"The opening of his message was just saved as a \$kind") &&
                chatSrc.indexOf("doorContinuationNote = \"Memory is off") > chatSrc.indexOf("fun memoryOff")
        )
        check(
            "vc135 doors wiring: sendUser ends the turn only when no continuation note stands, and the note rides runTurn as a trailing SENT message (never stored)",
            // FREEZE RE-PIN (build 65): the merged send path wraps
                // localRoute in the vc140 doorMachineSend try/finally, so
                // the end-turn condition reads the captured doorHandled;
                // the note rides the turn's NovaTurnContext (ctx.doorNote)
                // instead of a runTurn parameter. Same facts asserted.
                chatSrc.contains("if (doorHandled && doorContinuationNote == null) return") &&
                chatSrc.contains("if (ctx.doorNote != null) {") &&
                chatSrc.indexOf("msgs.put(JSONObject().put(\"role\", \"user\").put(\"content\", ctx.doorNote))") >
                chatSrc.indexOf("msgs.put(userMsg)")
        )
        check(
            "vc135 doors wiring: the note survives queueing — it rides the turn context, attached at all five creation sites of the send path",
            // FREEZE RE-PIN (build 65): vc111's registry replaced the
                // single-slot queue this pin was written against — the
                // note now rides the turn's own NovaTurnContext, attached
                // at every context-creation site of the send path (the
                // hygiene lane, the machine-pending lane, the concurrent
                // TALK and JOB lanes, and the fresh-turn lane), so it
                // survives any queueing by construction.
                chatSrc.split("doorNote = doorNote").size - 1 == 5 &&
                !chatSrc.contains("queuedDoorNote")
        )

        // ---------- 7. Remind remainder ----------
        check(
            "vc135 doors remind: 'remind me at 6 to call Jo — and what's on my calendar tomorrow?' continues after the set",
            NovaCoverage.doorContinues("remind me at 6 to call Jo — and what's on my calendar tomorrow?")
        )
        val iRemind = chatSrc.indexOf("private fun remindRoute(")
        val remindRegion = if (iRemind >= 0) chatSrc.substring(iRemind, minOf(iRemind + 4200, chatSrc.length)) else ""
        check(
            "vc135 doors remind wiring: the timed create continues gated on the ORIGINAL text; the past-time refusal releases ungated",
            remindRegion.contains("if (NovaCoverage.doorContinues(t)) {") &&
                remindRegion.contains("doorContinuationNote = \"His reminder was just set") &&
                remindRegion.contains("doorContinuationNote = \"The reminder in his message was refused")
        )

        // ---------- 8. Mode-blindness (this base has no mode state) ----------
        check(
            "vc135 modes: the mechanism is mode-blind by construction — NovaCoverage reads no mode state and the seam reads none (freeze-era re-check owed against vc132's landed gate)",
            !coverageSrc.contains("workMode") && !coverageSrc.contains("NovaWorkMode") &&
                !covFn.contains("workMode")
        )

        // ---------- 9. Queue shape on THIS base (pre-vc111 baseline) ----------
        check(
            "vc135 queue baseline: the re-check this pin owed is discharged — vc111's registry queue has landed; no single slot remains",
            // FREEZE RE-PIN (build 65): this pin carried its own
                // "freeze-era re-check owed" against vc111 — discharged
                // here: vc111's registry HAS landed on this base; the
                // single-slot queue is gone and sends ride contexts.
                !chatSrc.contains("@Volatile var queuedText: String? = null") &&
                chatSrc.contains("NovaTurnRegistry.create(") &&
                chatSrc.contains("fun runTurn(ctx: NovaTurnContext)")
        )

        // ---------- 10. Prompt shape ----------
        val iAnswering = contextSrc.indexOf("sb.append(\"\\n\\nAnswer the user's latest message helpfully and plainly.\")")
        val iCoverage = contextSrc.indexOf("Answer the owner's latest message whole. Read all of it before you answer")
        val iBuildReports = contextSrc.indexOf("sb.append(\"\\n\\nBuild and fix reports in chat are plain words only.")
        check(
            "vc135 prompt: the coverage rule stands in assemblePrompt IMMEDIATELY after the answering instruction (and before the build-reports rule)",
            iAnswering >= 0 && iCoverage > iAnswering && iBuildReports > iCoverage
        )
        check(
            "vc135 prompt: the rule's composition sentence stands — brevity ranks length, never selection; unanswered parts are named",
            contextSrc.contains("Brevity governs how long each part's answer runs — never which parts get answered.") &&
                contextSrc.contains("A part you cannot answer, name as unanswered and say why; never let a part fall out silently.")
        )
        // Wording note: the design's §1.3 twin sentence opens "Read his whole
        // message…" — landed WITHOUT the pronoun, because the standing vc118
        // de-owner gate (F-C2) forbids user-referring his/him/he in
        // LOCAL_SCOPE entire. The gate wins; the rule's force is unchanged.
        // vc212 (RP-212-4): the LOCAL_SCOPE twin legs retired with the
        // local brain — NovaFallback.kt is deleted whole and the local
        // seat the twin served no longer exists. The coverage rule's
        // standing form is the assemblePrompt one pinned above.
        check(
            "vc135 prompt: NO brevity site was edited — the standing brevity lines stand byte-identical (core B-1, the format block)",
            phoneCore.contains("Lead with the answer; short first, detail after.") &&
                contextSrc.contains("Message format (standing, every reply): keep a professional tone throughout. Write in clean bullet points — short lines, one point each — never walls of text.")
        )

        // ---------- 11. No annotation / composition fences ----------
        check(
            "vc135 no-annotation: the settled text is the model's own — settle returns the completion byte-for-byte and the mechanism synthesizes no text of its own",
            NovaCoverage.settle("draft", "the complete answer, in her own words", null).text == "the complete answer, in her own words" &&
                !coverageSrc.contains("appendMessage") && !coverageSrc.contains("NovaSteps")
        )
        check(
            "vc135 composition: the coverage mechanism is separate from the review machinery — NovaCoverage names no Egm symbol, and outputCheck stands untouched in NovaEgm",
            !coverageSrc.contains("Egm") && !coverageSrc.contains("Goldfish") &&
                src("project/src/com/nova/agent/NovaEgm.kt").contains("fun outputCheck(text: String, turnEvidence: String)")
        )
        check(
            "vc135 composition: vc110's serving-field residual untouched — this build writes no servingKind (the continuation travels the same non-writing answering door)",
            !coverageSrc.contains("servingKind") && !covFn.contains("servingKind")
        )

        // ---------- 12. Turn-shape carry-forward ----------
        val iOa = brainsSrc.indexOf("private fun buildOaWire(")
        val oaRegion = if (iOa >= 0) brainsSrc.substring(iOa, minOf(iOa + 3200, brainsSrc.length)) else ""
        check(
            "vc135 carry-forward: the OpenAI-shaped wire carries tool-round prose as the message content (NULL only when blank)",
            oaRegion.contains("if (prose.isNotBlank()) w.put(\"content\", prose) else w.put(\"content\", JSONObject.NULL)")
        )
        val iGoogle = brainsSrc.indexOf("private fun buildGoogleContents(")
        val googleRegion = if (iGoogle >= 0) brainsSrc.substring(iGoogle, minOf(iGoogle + 5600, brainsSrc.length)) else ""
        check(
            "vc135 carry-forward: the Google wire carries tool-round prose as a text part BEFORE the functionCall parts",
            googleRegion.contains("if (prose.isNotEmpty()) parts.put(JSONObject().put(\"text\", prose))") &&
                googleRegion.indexOf("parts.put(JSONObject().put(\"text\", prose))") <
                googleRegion.indexOf("\"functionCall\"")
        )
        check(
            "vc135 carry-forward: the Anthropic form's standing text block is unchanged, and the round's prose enters msgs as the assistant message's content",
            // FREEZE RE-PIN (build 65): the Anthropic provider was
                // removed from the registry entire by a later build on
                // this base (the owner's standing direction) — there is
                // no Anthropic wire form left to carry or lose prose.
                // The leg's surviving fact is the assistant message's
                // content, asserted unchanged.
                !brainsSrc.contains("blocks.put(JSONObject().put(\"type\", \"text\").put(\"text\", text))") &&
                chatSrc.contains("val assistantMsg = JSONObject().put(\"role\", \"assistant\").put(\"content\", cleanText)")
        )
        check(
            "vc135 tool-activity: the displacement gate's flag is set in the tool-execution loop, beside the call holder",
            chatSrc.indexOf("turnToolActivity = true") > chatSrc.indexOf("for ((callIndex, c) in calls.withIndex())") &&
                chatSrc.indexOf("turnToolActivity = true") < chatSrc.indexOf("val resultText = executeToolStepped(ctx, c)")
        )

        // ---------- 13. Local seat (D4) — RETIRED (vc212, RP-212-4) ----------
        // The section pinned journalCoverageSkippedLocal and its two
        // local landings (engineAnswer + the specialist leg). Both
        // landings and the helper are deleted with the local brain;
        // there is no local landing left to skip the gate.

        // ---------- 14. Documents ----------
        val docsDir = File(tree, "project/assets/docs")
        val docCount = docsDir.listFiles { f -> f.extension == "md" }?.size ?: -1
        // RE-PIN (build 65 freeze registration, 2026-11-23): the census is
        // re-derived on the merged tree — categorized at vc139, the docs root
        // holds 3 .md files; the index is documentation-map.md and its set
        // line (68 maintained / 70 files) is the census of record.
        // RE-PIN (build 68 (vc160) freeze registration, 2026-11-24): Slot 65's
        // document lands as a maintained document — the set line reads
        // (70 maintained / 72 files).
        check(
            // RP-105S-2 (build 105 freeze, strip-forced): the
            // census this leg re-derived was the stripped
            // library's own; the library does not ship, so
            // the docs root holds no .md at all, no map
            // ships, and the one document under docs/ is
            // the Soul.
            // VC210 §A RE-PIN (RP-210-7, 2026-11-30): the
            // owner's Master Record takes its ordered Docs
            // seat at the docs root (master-record.md) — it
            // is not the stripped library (no map, no library
            // tree returns); the census moves with it: the
            // root holds exactly that one .md, and docs/
            // holds two documents in all, the Soul and the
            // master.
            "vc135 docs (strip form, RP-105S-2; vc210 §A form, RP-210-7): the documents library does not ship — docs root holds only the Master Record, no map, the Soul under docs/prompts/",
            docCount == 1 && File(docsDir, "master-record.md").isFile && !File(docsDir, "documentation-map.md").exists() &&
                docsDir.walkTopDown().count { it.isFile && it.extension == "md" } == 2 &&
                File(docsDir, "prompts/soul.md").isFile
        )
        check(
            // RP-105S-2: chat.md / updates.md do not ship;
            // the coverage account they carried stands in
            // the code the sections above pin (NovaCoverage
            // + the NovaChat roads), not in a shipped
            // document.
            "vc135 docs (strip form, RP-105S-2): chat.md and updates.md do not ship — the coverage account stands in the code",
            chatDoc.isEmpty() && updatesDoc.isEmpty() &&
                !File(docsDir, "product/chat.md").exists() && !File(docsDir, "product/updates.md").exists()
        )

        if (failures == 0) {
            println("VC135-COVERAGE FIXTURE: ALL PASS")
        } else {
            println("VC135-COVERAGE FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
