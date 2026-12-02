package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * Vc115ReviewFixture — host proof for vc115, THE REVIEW STAYS
 * BACKSTAGE (owner order 2026-11-20 00:28 EST: "I want it
 * fixed"). The defect: her automatic output check appended its
 * findings to the visible answer ("My review - automatic: …
 * Shown anyway so you can judge …"). The fix, per the design
 * of record (INSPECTION-AND-DESIGN §4–§5):
 *
 *  - the check (NovaEgm.outputCheck) is UNCHANGED — same
 *    classes, same thresholds (F1 pins the matrix);
 *  - at the appendMessage funnel the check is record-only:
 *    findings go to her journal (kind "review", stage
 *    "automatic"), the stored text is byte-identical, always;
 *  - at the settle seam (appendNovaWithSteps, brain-answer
 *    landings only) a flagged answer gets ONE quiet rewrite
 *    on the answering seat before display — driven here
 *    through NovaChat.quietReviewSettle with the
 *    reviewRewriter host seam counting the calls, composed
 *    with appendMessage exactly as appendNovaWithSteps
 *    composes them;
 *  - the annotation and its annotating wrapper are DELETED
 *    entire (F10 census over the source tree).
 *
 * Cases F1–F10 are the design's fixture list, in order.
 * (F11 — the name scan + the documents pass — is a lane gate,
 * not a host case.)
 *
 * Usage: Vc115ReviewFixture <tempdir> <lane-root>
 */
object Vc115ReviewFixture {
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

    private fun reviewJournalCount(): Int {
        val arr = NovaJournal.entries()
        var n = 0
        for (i in 0 until arr.length()) {
            if (arr.optJSONObject(i)?.optString("kind") == "review") n++
        }
        return n
    }

    private fun lastReviewJournalText(): String {
        val arr = NovaJournal.entries()
        var out = ""
        for (i in 0 until arr.length()) {
            val e = arr.optJSONObject(i) ?: continue
            if (e.optString("kind") == "review") out = e.optString("text")
        }
        return out
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        File(dir, "nova_store").mkdirs()
        NovaStore.init(dir)
        NovaChat.newChat()
        NovaSteps.beginTurn()

        val srcDir = File(args[1], "project/src/com/nova/agent")
        val egmSrc = File(srcDir, "NovaEgm.kt").readText(Charsets.UTF_8)
        val chatSrc = File(srcDir, "NovaChat.kt").readText(Charsets.UTF_8)

        // ---------- F1: detection pins (the check itself is unchanged) ----------
        check(
            "vc115 F1: empty output flags the empty class",
            NovaEgm.outputCheck("", "").any { it.contains("empty") }
        )
        check(
            "vc115 F1: a raw code value flags",
            NovaEgm.outputCheck("It came back undefined.", "").any { it.contains("raw code value") }
        )
        check(
            "vc115 F1: a placeholder flags",
            NovaEgm.outputCheck("Here is the draft: TODO finish it.", "").any { it.contains("placeholder") }
        )
        check(
            "vc115 F1: a raw error flags",
            NovaEgm.outputCheck("TypeError: cannot read x", "").any { it.contains("stack trace") }
        )
        check(
            "vc115 F1: hiding behind 'as an AI' flags",
            NovaEgm.outputCheck("As an AI, I cannot do that.", "").any { it.contains("as an AI") }
        )
        check(
            "vc115 F1: a BLOCKED opening is not the 'as an AI' class",
            NovaEgm.outputCheck("BLOCKED — as an AI note in a blocked report.", "").none { it.contains("hides behind") }
        )
        val promo = NovaEgm.outputCheck("A seamless, effortlessly smooth result.", "")
        check(
            "vc115 F1: a promotional word flags — the first hit only",
            promo.count { it.contains("promotional word") } == 1 && promo.any { it.contains("\"seamless\"") }
        )
        check(
            "vc115 F1: two completion verbs with blank evidence flag the bundled claim",
            NovaEgm.outputCheck("I sent the guide and saved the notes.", "")
                .any { it.contains("bundles a completion claim") }
        )
        check(
            "vc115 F1: present evidence suppresses the bundled-claim flag",
            NovaEgm.outputCheck("I sent the guide and saved the notes.", "email_send sent the guide; file saved the notes")
                .none { it.contains("bundles a completion claim") }
        )
        check(
            "vc115 F1: a single completion verb does not flag",
            NovaEgm.outputCheck("I sent the guide.", "").none { it.contains("bundles a completion claim") }
        )
        check(
            "vc115 F1: clean prose does not flag",
            NovaEgm.outputCheck("The capital of France is Paris.", "").isEmpty()
        )
        check(
            "vc115 F1: composed reviews pass the backstage door unchecked",
            NovaEgm.reviewFindings("Goldfish review — a seamless draft, sent and saved.", "").isEmpty() &&
                NovaEgm.reviewFindings("I reviewed the draft cold: seamless, sent and saved.", "").isEmpty()
        )

        // ---------- the funnel: record-only, text always verbatim ----------
        val screenshotText =
            "The Azores are a seamless choice for the trip, and I sent the guide and saved the notes."
        val j0 = reviewJournalCount()
        val landed = NovaChat.appendMessage("nova", screenshotText)
        check(
            "vc115 F2 (funnel): a flagged reply is stored byte-identical — no review text in the stored text",
            landed.optString("text") == screenshotText &&
                !landed.optString("text").contains("My review") &&
                !landed.optString("text").contains("Shown anyway")
        )
        check(
            "vc115 F2 (funnel): the catch is in the journal — kind review, the findings named",
            reviewJournalCount() == j0 + 1 && lastReviewJournalText().contains("seamless")
        )
        val j1 = reviewJournalCount()
        val clean = NovaChat.appendMessage("nova", "The capital of France is Paris.")
        check(
            "vc115 F8 (funnel): an unflagged reply stores byte-identical with NO journal entry",
            clean.optString("text") == "The capital of France is Paris." && reviewJournalCount() == j1
        )
        val j2 = reviewJournalCount()
        val composed = NovaChat.appendMessage("nova", "Goldfish review — five stages, a seamless draft.")
        check(
            "vc115 F9: a composed review (the /egm doors' output) is stored verbatim, never auto-checked",
            composed.optString("text") == "Goldfish review — five stages, a seamless draft." &&
                reviewJournalCount() == j2
        )
        val j3 = reviewJournalCount()
        val preRecorded = JSONObject().put(
            "review",
            JSONObject().put("findings", JSONArray().put("a finding")).put("action", "rewritten")
                .put("residual", JSONArray())
        )
        NovaChat.appendMessage("nova", screenshotText, preRecorded)
        check(
            "vc115 funnel: a landing the settle seam already recorded is not journalled twice",
            reviewJournalCount() == j3
        )

        // ---------- the settle seam: the quiet rewrite ----------
        var rewriteCalls = 0
        NovaChat.reviewRewriter = { _, _, _ -> rewriteCalls++; "The Azores are a fine choice for the trip." }
        val j4 = reviewJournalCount()
        val (shipClean, recClean) = NovaChat.quietReviewSettle("The capital of France is Paris.", false)
        check(
            "vc115 F8: an unflagged eligible answer — no rewrite call, no record, no journal, byte-identical",
            shipClean == "The capital of France is Paris." && recClean == null &&
                rewriteCalls == 0 && reviewJournalCount() == j4
        )
        val (shipRw, recRw) = NovaChat.quietReviewSettle(screenshotText, false)
        check(
            "vc115 F3: a flagged eligible answer is rewritten exactly ONCE and the rewrite is what ships",
            rewriteCalls == 1 && shipRw == "The Azores are a fine choice for the trip."
        )
        check(
            "vc115 F3: the record rides findings + action + residual (residual empty — the rewrite passes)",
            recRw != null && recRw.optString("action") == "rewritten" &&
                (recRw.optJSONArray("findings")?.length() ?: 0) >= 1 &&
                (recRw.optJSONArray("residual")?.length() ?: -1) == 0 &&
                lastReviewJournalText().contains("One quiet rewrite")
        )
        // F2 composed: the settle outcome landing through appendMessage.
        val j5 = reviewJournalCount()
        val extra = JSONObject()
        if (recRw != null) extra.put("review", recRw)
        val settled = NovaChat.appendMessage("nova", shipRw, if (extra.length() > 0) extra else null)
        check(
            "vc115 F2: the settled message stores the clean text and carries the review record — one journal entry for the whole landing",
            settled.optString("text") == shipRw && settled.has("review") &&
                settled.optJSONObject("review")?.optString("action") == "rewritten" &&
                reviewJournalCount() == j5
        )
        NovaChat.reviewRewriter = { _, _, _ -> rewriteCalls++; "A seamless thing — I sent it and saved it." }
        val (shipStill, recStill) = NovaChat.quietReviewSettle(screenshotText, false)
        check(
            "vc115 F5: a rewrite that still flags SHIPS anyway — no second call, residual findings recorded",
            rewriteCalls == 2 && shipStill == "A seamless thing — I sent it and saved it." &&
                recStill != null && recStill.optString("action") == "rewritten" &&
                (recStill.optJSONArray("residual")?.length() ?: 0) >= 1
        )
        NovaChat.reviewRewriter = { _, _, _ -> rewriteCalls++; null }
        val (shipFail, recFail) = NovaChat.quietReviewSettle(screenshotText, false)
        check(
            "vc115 F4: a failed rewrite ships the ORIGINAL, unannotated — the journal names the failure",
            rewriteCalls == 3 && shipFail == screenshotText &&
                recFail != null && recFail.optString("action") == "rewrite-failed" &&
                lastReviewJournalText().contains("produced nothing usable")
        )
        NovaChat.reviewRewriter = { _, _, _ -> rewriteCalls++; "   " }
        val (shipBlank, recBlank) = NovaChat.quietReviewSettle(screenshotText, false)
        check(
            "vc115 F4: a blank rewrite is a failed rewrite — the original ships",
            rewriteCalls == 4 && shipBlank == screenshotText &&
                recBlank != null && recBlank.optString("action") == "rewrite-failed"
        )
        // F6 driven leg (vc115 freeze composition, 2026-11-21): on
        // this chain the streamed state arrives as the settle's
        // parameter — vc111 deleted the turnDecidingStreamed
        // singleton (the state lives on the turn's context, and
        // appendNovaWithSteps passes ctx.decidingStreamed) — so
        // the streamed arm is driven directly here: a flagged
        // answer settled as streamed is recorded, never
        // rewritten, and ships unchanged.
        NovaChat.reviewRewriter = { _, _, _ -> rewriteCalls++; "The Azores are a fine choice for the trip." }
        val (shipStreamed, recStreamed) = NovaChat.quietReviewSettle(screenshotText, true)
        check(
            "vc115 F6: a streamed flagged answer is recorded, never rewritten — the text ships unchanged",
            rewriteCalls == 4 && shipStreamed == screenshotText &&
                recStreamed != null && recStreamed.optString("action") == "recorded-streamed" &&
                lastReviewJournalText().contains("already streamed live")
        )
        // F6 — SOURCE PINS (the Vc88StreamFixture precedent for this exact
        // seam): the arm's ORDER — decided BEFORE the one rewrite call —
        // is a source fact no driven call can prove, so it stays pinned
        // by source, in the composed form: the arm stands in
        // quietReviewSettle on the [streamed] parameter, names its
        // record action, and returns the text unchanged.
        val settleRegion = chatSrc.substring(
            chatSrc.indexOf("internal fun quietReviewSettle"),
            chatSrc.indexOf("fun appendNovaWithSteps", chatSrc.indexOf("internal fun quietReviewSettle"))
        )
        check(
            "vc115 F6: the settle's streamed arm is record-only and decided before the rewrite call",
            settleRegion.contains("if (streamed) {") &&
                settleRegion.contains("return text to record(\"recorded-streamed\", findings)") &&
                settleRegion.indexOf("if (streamed)") < settleRegion.indexOf("reviewRewrite(")
        )
        val (shipMarkup, recMarkup) = NovaChat.quietReviewSettle(
            "I sent the guide and saved the notes. [[options: Yes | No]]", false
        )
        check(
            "vc115 F7: an [[options:]] answer is rewrite-ineligible — stored clean and structurally intact, catch recorded",
            rewriteCalls == 4 &&
                shipMarkup == "I sent the guide and saved the notes. [[options: Yes | No]]" &&
                recMarkup != null && recMarkup.optString("action") == "recorded-markup"
        )
        val (shipAtt, recAtt) = NovaChat.quietReviewSettle(
            "Done — I sent it and saved it.\n\n[Attachment: report.pdf]", false
        )
        check(
            "vc115 F7: an attachment-suffix answer is rewrite-ineligible — recorded, not rewritten",
            rewriteCalls == 4 && shipAtt.contains("[Attachment: report.pdf]") &&
                recAtt != null && recAtt.optString("action") == "recorded-markup"
        )
        NovaChat.reviewRewriter = null

        // ---------- eligibility wiring (source pins) ----------
        // vc115 freeze re-pin (2026-11-21): the chain's appends
        // take their turn context first (vc110/vc111) — the three
        // opt-in strings are pinned in the chain's ctx-carrying
        // form. The opt-in SET is unchanged: exactly the same
        // three brain-answer roads.
        check(
            "vc115 wiring: exactly the three brain-answer roads opt in (specialist, local engine, cloud terminal)",
            chatSrc.split("reviewEligible = true").size - 1 == 3 &&
                chatSrc.contains("appendNovaWithSteps(ctx, cleanSpec, reveal = true, reviewEligible = true)") &&
                chatSrc.contains("appendNovaWithSteps(ctx, cleanAns, reveal = true, reviewEligible = true)") &&
                chatSrc.contains("appendNovaWithSteps(ctx, prefix + honestyPass(ctx, userText, settledText), reveal = true, reviewEligible = true)")
        )
        check(
            "vc115 wiring: the settle append defaults the flag OFF — canned and door landings never reach the pass",
            chatSrc.contains("reviewEligible: Boolean = false")
        )

        // ---------- F10: the annotation is gone ----------
        var srcOffenders = 0
        srcDir.listFiles()?.forEach { f ->
            if (f.isFile && (f.name.endsWith(".kt") || f.name.endsWith(".java"))) {
                val t = f.readText(Charsets.UTF_8)
                if (t.contains("My review - automatic") || t.contains("Shown anyway") || t.contains("withGoldfish")) {
                    srcOffenders++
                }
            }
        }
        check(
            "vc115 F10: source census — the annotation strings and the annotating wrapper are absent from the whole source tree",
            srcOffenders == 0 && !egmSrc.contains("withGoldfish") && !chatSrc.contains("withGoldfish")
        )
        check(
            "vc115 F10: the backstage doors stand in their place (reviewFindings at the funnel + the settle pass)",
            egmSrc.contains("fun reviewFindings") &&
                chatSrc.contains("NovaEgm.reviewFindings(text, NovaSteps.turnEvidence(NovaSteps.currentOwnerKey()))") &&
                chatSrc.contains("internal fun quietReviewSettle")
        )
        // The render path reads named fields only: no renderer
        // may read the record's "review" key (the field is
        // inert data behind the header door).
        val mainSrc = File(srcDir, "NovaMainActivity.kt").readText(Charsets.UTF_8)
        check(
            "vc115 record: messageView never reads a \"review\" key — the record field is inert in render",
            !mainSrc.contains("optJSONObject(\"review\")") && !mainSrc.contains("optString(\"review\")")
        )

        println("VC115-REVIEW: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
