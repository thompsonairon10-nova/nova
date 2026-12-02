package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Vc116CabinetLabelsFixture — host proof for vc116 (the
 * cabinet), Track E suite 1: tiered record labels.
 *
 * Drives the shipped pure core exactly as shipped:
 * NovaCabinet (derived / stored / stale labels, the stamp
 * rule, the demoted ride), NovaImport.mergeMemories (the
 * label round-trip), NovaPermanentBudget.repromote (the
 * stale-label drop, through the live store seam, in the
 * Vc108PermanentBudgetFixture mould), the NovaContext
 * standing renderers (byte-identity for an all-standing
 * store), NovaCabinetFiling.parseFiling (the parser caps
 * the brief pins here — the label/record caps live in the
 * filing parser), and the shipped documents (the stale-text
 * pin against the cabinet's replacement wording).
 *
 *  C1 labels land on a record and survive reparse + import.
 *  C2 parser caps (filing extraction shape).
 *  C3 staleness: a text edit stales the label; re-promotion
 *     drops a stale label.
 *  C4 the demoted ride: capped block, newest first, counted
 *     overflow; standing renderers byte-identical to vc108.
 *  C5 derived labels: short records store nothing.
 *  C6 stale-text pin on memory-and-documents.md + the docs
 *     census (37 files on the prepared base; re-pinned to 40
 *     at the vc116 freeze — see the C6 section for the reason).
 *
 * Usage: Vc116CabinetLabelsFixture <tempdir> <treeRoot>
 */
object Vc116CabinetLabelsFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, ok: Boolean, detail: Any? = "") {
        if (ok) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    private fun finish() {
        println("VC116-CABINET-LABELS: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    private fun treeRoot(args: Array<String>): File? {
        val candidates = ArrayList<File>()
        for (a in args) {
            candidates.add(File(a))
            candidates.add(File(a, "tree"))
        }
        candidates.add(File("."))
        candidates.add(File("tree"))
        for (cand in candidates) {
            if (File(cand, "project/src/com/nova/agent/NovaContext.kt").isFile) return cand
        }
        return null
    }

    private fun rec(id: String, text: String, ts: Long): JSONObject =
        JSONObject().put("id", id).put("text", text).put("ts", ts)

    @JvmStatic
    fun main(args: Array<String>) {
        c1Section()
        c2Section()
        c3Section(args)
        c4Section()
        c5Section()
        c6Section(args)
        finish()
    }

    // ---------- C1: labels on a record ----------

    private fun c1Section() {
        val text = "Cabinet label record about the workshop ventilation plan. " +
            "detail ".repeat(120) // > 600 chars, so both tiers may be stored
        check("c1.fixture-text-is-over-600", text.length > 600, text.length)
        val r = rec("c1-rec", text, 1000L)
        NovaCabinet.stampLabels(r, "Workshop ventilation plan", "Overview of the ventilation plan for the workshop, in full.")
        check("c1.stamp-stores-l0-l1-lsrc",
            r.optString("l0", "") == "Workshop ventilation plan" &&
                r.optString("l1", "") == "Overview of the ventilation plan for the workshop, in full." &&
                r.has("lsrc"),
            r.toString())
        check("c1.lsrc-is-the-text-hash",
            r.optString("lsrc", "") == NovaSkills.sha256Hex(text), r.optString("lsrc", ""))
        check("c1.storedL0-serves-the-model-label",
            NovaCabinet.storedL0(r) == "Workshop ventilation plan" && NovaCabinet.l0Of(r) == "Workshop ventilation plan" &&
                !NovaCabinet.labelStale(r))
        val reparsed = JSONObject(r.toString())
        check("c1.reparse-preserves-labels",
            reparsed.optString("l0", "") == "Workshop ventilation plan" &&
                reparsed.optString("l1", "") == "Overview of the ventilation plan for the workshop, in full." &&
                reparsed.optString("lsrc", "") == NovaSkills.sha256Hex(text))
        val fresh = JSONArray()
        val imported = JSONArray().put(JSONObject(r.toString()))
        val merged = NovaImport.mergeMemories(fresh, imported)
        var kept: JSONObject? = null
        for (i in 0 until fresh.length()) {
            val row = fresh.optJSONObject(i) ?: continue
            if (row.optString("id", "") == "c1-rec") kept = row
        }
        check("c1.import-merge-preserves-l0-l1-lsrc",
            merged.added == 1 && kept != null &&
                kept!!.optString("l0", "") == "Workshop ventilation plan" &&
                kept!!.optString("l1", "") == "Overview of the ventilation plan for the workshop, in full." &&
                kept!!.optString("lsrc", "") == NovaSkills.sha256Hex(text),
            "added=${merged.added} kept=$kept")
    }

    // ---------- C2: parser caps ----------

    private fun c2Section() {
        val facts = JSONArray()
        for (i in 0 until 15) facts.put("Fact $i " + "f".repeat(400))
        val decisions = JSONArray()
        for (i in 0 until 10) decisions.put("Decision $i " + "d".repeat(400))
        val raw = JSONObject()
            .put("l0", "L".repeat(200))
            .put("l1", "O".repeat(900))
            .put("facts", facts)
            .put("decisions", decisions)
            .toString()
        val ext = NovaCabinetFiling.parseFiling(raw)
        check("c2.oversized-reply-parses", ext != null)
        check("c2.l0-capped-at-120",
            ext != null && ext.l0.length <= NovaCabinet.L0_CAP && ext.l0.length == 120,
            ext?.l0?.length)
        check("c2.l1-capped-at-600",
            ext != null && ext.l1.length <= NovaCabinet.L1_CAP && ext.l1.length == 600,
            ext?.l1?.length)
        check("c2.facts-capped-12-at-300",
            ext != null && ext.facts.size == 12 && ext.facts.all { it.length <= 300 },
            ext?.facts?.size)
        check("c2.decisions-capped-8-at-300",
            ext != null && ext.decisions.size == 8 && ext.decisions.all { it.length <= 300 },
            ext?.decisions?.size)
        check("c2.garbage-is-null",
            NovaCabinetFiling.parseFiling("not json at all") == null &&
                NovaCabinetFiling.parseFiling("") == null &&
                NovaCabinetFiling.parseFiling(null) == null)
        check("c2.empty-extraction-is-null (refusal)",
            NovaCabinetFiling.parseFiling("""{"l0":"","l1":"","facts":[],"decisions":[]}""") == null)
    }

    // ---------- C3: staleness + re-promotion drop ----------

    private fun c3Section(args: Array<String>) {
        val text = "Staleness record body. " + "body ".repeat(150) // > 600 chars
        val r = rec("c3-rec", text, 1000L)
        NovaCabinet.stampLabels(r, "Original label", "Original overview")
        check("c3.fresh-label-is-valid",
            NovaCabinet.storedL0(r) == "Original label" && !NovaCabinet.labelStale(r))
        val newText = "Edited record body, entirely different. " + "edit ".repeat(150)
        r.put("text", newText)
        check("c3.text-edit-stales-the-label",
            NovaCabinet.storedL0(r) == null && NovaCabinet.labelStale(r),
            "stored=${NovaCabinet.storedL0(r)} stale=${NovaCabinet.labelStale(r)}")
        check("c3.l0Of-falls-back-to-derived",
            NovaCabinet.l0Of(r) == NovaCabinet.derivedL0(newText), NovaCabinet.l0Of(r))

        // Re-promotion through the live store seam (the
        // Vc108PermanentBudgetFixture fa3 mould): a demoted
        // record carrying a stale label is re-promoted with
        // the label dropped, not carried back into standing.
        val tmp = File(args.getOrNull(0) ?: "/tmp")
        NovaStore.initForAccount(File(tmp, "c3world"), "fx116labels")
        val live = NovaStore.store().optJSONArray("memories")
            ?: JSONArray().also { NovaStore.store().put("memories", it) }
        val demoted = rec("c3-promote", text, 2000L)
        demoted.put("standing", false)
        NovaCabinet.stampLabels(demoted, "Stale label", "Stale overview")
        demoted.put("text", newText) // the edit that stales it
        live.put(demoted)
        check("c3.demoted-record-label-is-stale-before-repromote",
            NovaCabinet.labelStale(demoted) && !demoted.optBoolean("standing", true))
        check("c3.repromote-flips-standing",
            NovaPermanentBudget.repromote("c3-promote") &&
                demoted.optBoolean("standing", false))
        check("c3.repromote-drops-the-stale-label",
            !demoted.has("l0") && !demoted.has("l1") && !demoted.has("lsrc"),
            demoted.toString())
    }

    // ---------- C4: the demoted ride ----------

    private fun c4Section() {
        val mems = JSONArray()
        fun labelOf(i: Int): String = "Demoted label $i " + "L".repeat(80)
        for (i in 0 until 30) {
            val text = "Demoted record $i " + "body ".repeat(60) // > 240 chars
            val r = rec("c4-m$i", text, 1000L + i * 1000L)
            r.put("standing", false)
            NovaCabinet.stampLabels(r, labelOf(i), null)
            mems.put(r)
        }
        val ride = NovaCabinet.demotedRide(mems, null)
        check("c4.ride-at-or-under-2000",
            ride.text.length <= NovaCabinet.DEMOTED_RIDE_CAP && ride.text.isNotEmpty(),
            ride.text.length)
        check("c4.ride-header-is-the-filed-away-line",
            ride.text.startsWith(
                "\n\nFiled away (demoted from standing memory — still on file; search finds them and asking pulls one back):"
            ),
            ride.text.take(120))
        check("c4.ride-names-newest-first",
            ride.text.contains("\n— " + labelOf(29)) &&
                ride.text.indexOf(labelOf(29)) in 0 until ride.text.indexOf(labelOf(28)),
            "named=${ride.namedIds.size}")
        check("c4.ride-overflow-is-counted",
            ride.overflow > 0 && ride.overflow == 30 - ride.namedIds.size &&
                ride.text.contains("…and ${ride.overflow} more on file"),
            "overflow=${ride.overflow} named=${ride.namedIds.size}")
        check("c4.named-label-chars-are-l0-plus-prefix",
            ride.namedLabelChars["c4-m29"] == labelOf(29).length + 3,
            ride.namedLabelChars["c4-m29"])

        // Goals ride in the same block, newest first across
        // both arrays; a done goal never rides.
        val oneMem = JSONArray().put(
            rec("c4-one", "A demoted memory text", 100L).put("standing", false)
        )
        val goals = JSONArray()
            .put(JSONObject().put("id", "c4-g1").put("text", "Demoted goal text").put("done", false).put("ts", 200L).put("standing", false))
            .put(JSONObject().put("id", "c4-g2").put("text", "Done goal text").put("done", true).put("ts", 300L).put("standing", false))
        val ride2 = NovaCabinet.demotedRide(oneMem, goals)
        check("c4.demoted-goal-rides-newest-first-done-goal-excluded",
            ride2.text.contains("\n— Demoted goal text") &&
                ride2.text.contains("\n— A demoted memory text") &&
                !ride2.text.contains("Done goal text") &&
                ride2.text.indexOf("Demoted goal text") < ride2.text.indexOf("A demoted memory text"),
            ride2.text)

        val standing = JSONArray()
            .put(rec("c4-s1", "Standing one", 1L))
            .put(rec("c4-s2", "Standing two", 2L))
        val emptyRide = NovaCabinet.demotedRide(standing, null)
        check("c4.all-standing-store-rides-empty",
            emptyRide.text == "" && emptyRide.overflow == 0 && emptyRide.namedIds.isEmpty(),
            emptyRide.text)

        // The standing renderers are untouched by the
        // cabinet: an all-standing fixture store renders
        // exactly the vc108 strings (the
        // Vc108PermanentBudgetFixture fa2 expectations).
        val memsVc108 = JSONArray()
            .put(rec("a", "Alpha fact", 1L))
            .put(rec("b", "Beta fact", 2L))
        check("c4.standing-memories-byte-identical-to-vc108",
            NovaContext.standingMemoriesText(memsVc108) == "\n\nMemories:\n- Alpha fact\n- Beta fact",
            NovaContext.standingMemoriesText(memsVc108))
        val goalsVc108 = JSONArray()
            .put(JSONObject().put("id", "ga").put("text", "Goal one").put("done", false).put("ts", 1L))
            .put(JSONObject().put("id", "gb").put("text", "Goal done").put("done", true).put("ts", 2L))
        check("c4.standing-goals-byte-identical-to-vc108",
            NovaContext.standingGoalsText(goalsVc108) == "\n\nGoals & reminders:\n- Goal one",
            NovaContext.standingGoalsText(goalsVc108))
    }

    // ---------- C5: derived labels ----------

    private fun c5Section() {
        val shortText = "A short record that needs no stored label."
        val short = rec("c5-short", shortText, 1L)
        NovaCabinet.stampLabels(short, "Model label", "Model overview")
        check("c5.short-record-stores-no-label-keys",
            !short.has("l0") && !short.has("l1") && !short.has("lsrc"), short.toString())
        check("c5.short-record-l0Of-is-its-text",
            NovaCabinet.l0Of(short) == shortText, NovaCabinet.l0Of(short))

        val midText = "M".repeat(300) // single line, 240 < length <= 600
        val mid = rec("c5-mid", midText, 2L)
        NovaCabinet.stampLabels(mid, "Label for the mid record", "Overview that must not store")
        check("c5.mid-record-stores-l0-and-lsrc",
            mid.optString("l0", "") == "Label for the mid record" &&
                mid.optString("lsrc", "") == NovaSkills.sha256Hex(midText) &&
                NovaCabinet.storedL0(mid) == "Label for the mid record",
            mid.toString())
        check("c5.mid-record-stores-no-l1", !mid.has("l1"), mid.toString())

        val multiText = "First line of the record\n" + "second line ".repeat(30)
        check("c5.derived-l0-is-the-first-line",
            NovaCabinet.derivedL0(multiText) == "First line of the record" &&
                NovaCabinet.l0Of(rec("c5-multi", multiText, 3L)) == "First line of the record",
            NovaCabinet.derivedL0(multiText))
        check("c5.derived-l0-of-single-line-is-its-head",
            NovaCabinet.derivedL0(midText) == midText.take(NovaCabinet.L0_CAP))
    }

    // ---------- C6: stale-text pin + docs census ----------

    private fun c6Section(args: Array<String>) {
        val root = treeRoot(args)
        check("c6.tree-root-found", root != null)
        if (root == null) return
        val docFile = File(root, "project/assets/docs/memory-and-documents.md")
        check("c6.memory-and-documents-present", docFile.isFile, docFile.path)
        if (!docFile.isFile) return
        val doc = docFile.readText(Charsets.UTF_8)
        check("c6.doc-names-the-cabinet-section", doc.contains("Tiered labels — the cabinet"))
        check("c6.doc-names-chatSummaryRead", doc.contains("chatSummaryRead"))
        check("c6.doc-names-session-filing", doc.contains("session-filing"))
        // The flat claims this build replaced — exact
        // substrings verified present in the vc118-A base
        // doc (read from that tree's
        // project/assets/docs/memory-and-documents.md) and
        // gone from this tree's doc:
        //  - the old conversations pass description,
        //  - the old past-results unbounded-match wording,
        //  - the old facts-only conversion wording.
        check("c6.stale-conversations-pass-wording-gone",
            !doc.contains("searched by title first, then"))
        check("c6.stale-past-results-wording-gone",
            !doc.contains("by the stored output's own words, newest first. A hit"))
        check("c6.stale-facts-only-conversion-wording-gone",
            !doc.contains("Each fact in the summary is"))
        val docsDir = File(root, "project/assets/docs")
        val mdCount = docsDir.listFiles()?.count { it.isFile && it.name.endsWith(".md") } ?: -1
        // FREEZE RE-PIN (vc116 freeze, 2026-11-21): the pin was
        // written as 37 on vc116's prepared base (vc118-A). The
        // freeze base (the vc111 chain) carries three more shipped
        // documents from chartered growth after that base —
        // chat.md (vc128), book.md (vc129), soul.md (vc133) — so
        // the census on this base is 40, re-derived by counting
        // project/assets/docs/*.md in the frozen tree. vc116
        // itself adds no document (the design's census rule: the
        // cabinet is described inside memory-and-documents.md).
        // The assertion's substance — the shipped docs set is
        // exactly the counted set, no silent additions — is
        // unchanged.
        check("c6.docs-census-is-40", mdCount == 40, mdCount)
    }
}
