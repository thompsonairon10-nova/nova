package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * DOC-REWRITE + LAWMAKING (owner, 2026-11-23 15:25 EST:
 * "Make it that she can rewrite all her documents all
 * layers"; amendment 15:27 EST: "Change it now that she
 * can law"): the fixture for NovaDocRewrite.
 *
 * R1  Standing layer: a rewrite persists across a restart
 *     (the store body round-trips through its file; the
 *     vault reads are disk-fresh) and governs — the store
 *     body, the vault mirror file and the reconcile ledger
 *     line all carry the new text.
 * R2  Bundled layer: a rewrite of the library mirror node
 *     persists and is the effective text.
 * R3  Governing layer: the baseline governs until an
 *     override stands; after a rewrite the override is
 *     what the assembly seam returns, across a restart.
 * R4  Vault layer: a lesson note's body rewrites under
 *     its own laws.
 * R5  The journal: one entry per rewrite with document,
 *     layer, trigger, cause, before/after shas — text in
 *     full under the cap, snapshot files above it.
 * R6  Rank: an owner correction overrides her amendment
 *     on contact, and the document stands correction-held
 *     against her next lawmaking attempt.
 * R7  Refusals: a machinery file presented as a document
 *     refuses (source path, a .kt name, the journal family
 *     itself, a rename-shaped target).
 * R8  Lawmaking: a lesson-driven self-amendment persists
 *     and governs, journaled with the lesson named; a
 *     superseded lesson makes no law.
 * R9  The rank core is unreachable: no registry entry
 *     names it, an amendment aimed at it refuses even on
 *     his word (his road to rank is a workshop build), and
 *     the compiled core stands in the module.
 * R10 A bundled-mirror rewrite survives the library
 *     generator's re-ingest (EDIT_KEPT — her text stands).
 * R11 Baseline-moved reconciliation: a rewrite made
 *     against baseline A still governs after the baseline
 *     becomes B; the divergence is journaled, not silent;
 *     an unmoved baseline reports nothing.
 *
 * main(args): args[0] = temp dir. Exits 1 on any failure.
 */
object DocRewriteFixture {

    private var passes = 0
    private var failures = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        if (cond) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name ${if (detail.isNotEmpty()) "— $detail" else ""}")
        }
    }

    private fun sha(text: String): String = NovaVaultNotes.sha(text)

    /** A settled store: the store file on disk, the root
     *  body in hand, the vault migrated from it (the
     *  LearningLawFixture mould). */
    private fun freshStore(tmp: File, name: String, docBodies: Map<String, String>): Pair<File, JSONObject> {
        val storeDir = File(tmp, name); storeDir.mkdirs()
        File(storeDir, NovaStore.STORE_FILE).writeText("{\"version\":1,\"fixture\":\"$name\"}", Charsets.UTF_8)
        val mdDocs = JSONArray()
        for (n in NovaMemoryVault.DOC_NAMES) {
            mdDocs.put(JSONObject().put("name", n).put("body", docBodies[n] ?: "# $n\n\nbaseline $n"))
        }
        val root = JSONObject()
            .put("memories", JSONArray()).put("goals", JSONArray())
            .put("people", JSONArray()).put("chats", JSONArray())
            .put("mdDocs", mdDocs)
        NovaMemoryVault.migrate(storeDir, root)
        return storeDir to root
    }

    /** The restart: the store body round-trips through its
     *  file and is re-parsed; every vault read below is a
     *  fresh disk read by the seams' own construction. */
    private fun restart(storeDir: File, root: JSONObject): JSONObject {
        val f = File(storeDir, NovaStore.STORE_FILE)
        f.writeText(root.toString(), Charsets.UTF_8)
        return JSONObject(f.readText(Charsets.UTF_8))
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0]); tmp.mkdirs()
        val now = 1763832000000L
        val ow = NovaDocRewrite.Trigger.OWNER_WORD

        // ---------- R1: standing ----------
        val rulesBase = "# Rules\n\nRULES BASELINE: answer straight."
        val rulesNew = "# Rules\n\nRULES AMENDED: answer straight, and name the source."
        val (s1, root1) = freshStore(tmp, "s1", mapOf("RULES.md" to rulesBase))
        val r1 = NovaDocRewrite.rewrite(s1, root1, "standing:RULES.md", rulesNew, ow, "his word in chat", "", now)
        check("R1 standing rewrite lands", r1.ok, r1.reason)
        val root1r = restart(s1, root1)
        val eff1 = NovaDocRewrite.effectiveText(s1, root1r, "standing:RULES.md") { rulesBase }
        check("R1 standing rewrite persists + governs after restart", eff1.text == rulesNew, eff1.text.take(60))
        check(
            "R1 vault mirror carries the new text",
            File(NovaMemoryVault.rootDir(s1), "RULES.md").readText(Charsets.UTF_8) == rulesNew
        )
        val ledger1 = NovaVaultNotes.stateJson(s1).optJSONObject("ledger")?.optJSONObject("doc:RULES.md")
        check("R1 reconcile ledger agrees", ledger1?.optString("bodySha") == sha(rulesNew), "$ledger1")

        // ---------- R2 + R10 + R11: bundled ----------
        val chatBase = "# Chat\n\nBUNDLED BASELINE A: the chat document."
        val chatNew = "# Chat\n\nBUNDLED AMENDED: the chat document, rewritten by her hand."
        val (s2, root2) = freshStore(tmp, "s2", emptyMap())
        val factsA = NovaVaultLibrary.Facts(
            documents = listOf(NovaVaultLibrary.DocFact("product", "chat.md", chatBase)),
            skills = emptyList(), tools = emptyList(), languages = emptyList(),
            layouts = emptyList(), codeAreas = null, payloadVersion = "fx", payloadSha = "fx"
        )
        NovaVaultLibrary.ingestAt(s2, factsA, now)
        val effPre = NovaDocRewrite.effectiveText(s2, root2, "bundled:product/chat.md") { chatBase }
        check("R2 mirror serves the baseline before any rewrite", effPre.text == chatBase, effPre.text.take(60))
        val r2 = NovaDocRewrite.rewrite(s2, root2, "bundled:product/chat.md", chatNew, ow, "his word in chat", "", now)
        check("R2 bundled rewrite lands", r2.ok, r2.reason)
        val eff2 = NovaDocRewrite.effectiveText(s2, root2, "bundled:product/chat.md") { chatBase }
        check("R2 bundled rewrite persists + governs", eff2.text == chatNew, eff2.text.take(60))
        // R11 first half: the baseline has NOT moved yet.
        val movedNone = NovaDocRewrite.baselineMoved(s2, mapOf("bundled:product/chat.md" to chatBase), now)
        check("R11 unmoved baseline reports nothing", movedNone.isEmpty(), "$movedNone")
        // R10: the generator re-ingests the same facts; her text stands.
        val rep2 = NovaVaultLibrary.ingestAt(s2, factsA, now + 1000)
        val eff2b = NovaDocRewrite.effectiveText(s2, root2, "bundled:product/chat.md") { chatBase }
        check("R10 re-ingest keeps her rewrite (EDIT_KEPT)", rep2.editKept >= 1 && eff2b.text == chatNew,
            "editKept=${rep2.editKept} eff=${eff2b.text.take(60)}")
        // R11: the baseline moves to B; her text still governs, loudly.
        val chatBaseB = "# Chat\n\nBUNDLED BASELINE B: the chat document, revised in the workshop."
        val moved = NovaDocRewrite.baselineMoved(s2, mapOf("bundled:product/chat.md" to chatBaseB), now + 2000)
        val eff2c = NovaDocRewrite.effectiveText(s2, root2, "bundled:product/chat.md") { chatBaseB }
        check("R11 moved baseline named", moved == listOf("bundled:product/chat.md"), "$moved")
        check("R11 her text still governs over the moved baseline", eff2c.text == chatNew, eff2c.text.take(60))
        check(
            "R11 the divergence is journaled",
            NovaDocRewrite.journal(s2).any { it.target == "bundled:product/chat.md" && it.layer == "reconcile" }
        )

        // ---------- R3: governing ----------
        val gateBase = "GATE BASELINE: answer straight by default."
        val gateNew = "GATE AMENDED: answer straight, and say what you checked."
        val (s3, root3) = freshStore(tmp, "s3", emptyMap())
        check(
            "R3 baseline governs before any override",
            NovaDocRewrite.governingText(s3, "turn-gate", gateBase) == gateBase
        )
        val r3 = NovaDocRewrite.rewrite(s3, root3, "governing:turn-gate", gateNew, ow, "his word in chat", "", now)
        check("R3 governing rewrite lands", r3.ok, r3.reason)
        check(
            "R3 the override governs the next assembly, across a restart",
            NovaDocRewrite.governingText(s3, "turn-gate", gateBase) == gateNew
        )

        // ---------- R4: vault (a lesson note) ----------
        val (s4, root4) = freshStore(tmp, "s4", emptyMap())
        val lessonId = NovaLearning.recordLesson(
            s4, "fixture job", NovaLearning.Verdict.GOOD, "tried the direct road",
            "it landed", "next time, take the direct road first", null,
            NovaLearning.Grade.OUTCOME, "", now
        )
        check("R4 lesson filed", lessonId != null)
        val lessonFound = NovaVaultNotes.findById(s4, "lessons", lessonId ?: "")
        val lessonNew = (lessonFound?.body ?: "") + "\nAmended by her rewrite: the direct road is now the first road."
        val r4 = NovaDocRewrite.rewrite(s4, root4, "vault:lessons/$lessonId", lessonNew, ow, "his word in chat", "", now)
        check("R4 vault rewrite lands", r4.ok, r4.reason)
        check(
            "R4 vault rewrite persists",
            NovaVaultNotes.findById(s4, "lessons", lessonId ?: "")?.body == lessonNew
        )
        // A lesson's grade is not body text: flipping it refuses.
        val flipped = lessonNew.replace("Grade: outcome", "Grade: correction", ignoreCase = true)
        val r4b = NovaDocRewrite.rewrite(s4, root4, "vault:lessons/$lessonId", flipped, ow, "his word in chat", "", now)
        check("R4 a grade flip refuses", !r4b.ok && flipped != lessonNew, r4b.reason)

        // ---------- R5: the journal ----------
        val j1 = NovaDocRewrite.journal(s1)
        val e1 = j1.firstOrNull { it.target == "standing:RULES.md" }
        check("R5 journal entry exists for the standing rewrite", e1 != null)
        check(
            "R5 journal carries layer/trigger/before-after",
            e1 != null && e1.layer == "standing" && e1.trigger == "owner-word" &&
                e1.beforeSha == sha(rulesBase) && e1.afterSha == sha(rulesNew) && e1.inline,
            "$e1"
        )
        check(
            "R5 journal body holds the before/after text in full",
            NovaVaultNotes.findById(s1, "rewrites", e1?.journalId ?: "")?.body?.contains(rulesNew) == true
        )
        // Above the cap: snapshot files carry the pair.
        val bigBase = "# Memory\n\nMEMORY BASELINE."
        val bigNew = "# Memory\n\n" + "MEMORY AMENDED LINE. ".repeat(3000)
        val (s5, root5) = freshStore(tmp, "s5", mapOf("MEMORY.md" to bigBase))
        val r5 = NovaDocRewrite.rewrite(s5, root5, "standing:MEMORY.md", bigNew, ow, "his word in chat", "", now)
        val e5 = NovaDocRewrite.journal(s5).firstOrNull { it.target == "standing:MEMORY.md" }
        val snapDir = File(File(NovaMemoryVault.rootDir(s5), "rewrites"), "snapshots")
        check(
            "R5 above the cap, snapshots carry the pair",
            r5.ok && e5 != null && !e5.inline &&
                File(snapDir, "${e5.journalId}-after.md").readText(Charsets.UTF_8) == bigNew &&
                File(snapDir, "${e5.journalId}-before.md").readText(Charsets.UTF_8) == bigBase,
            "ok=${r5.ok} inline=${e5?.inline}"
        )

        // ---------- R8 + R6 + R9: lawmaking, rank, repeal ----------
        val (s6, root6) = freshStore(tmp, "s6", emptyMap())
        val lawLesson = NovaLearning.recordLesson(
            s6, "diagnosis job", NovaLearning.Verdict.BAD, "guessed what a name meant",
            "the guess was wrong and cost a turn", "next time, check what a name is before acting on it",
            NovaLearning.Cause.HERS, NovaLearning.Grade.OUTCOME, "", now
        )
        check("R8 the indicting lesson filed", lawLesson != null)
        val nameNew = "NAME RULE, AS AMENDED BY HER LAW: check what a name is before acting on it."
        val r8 = NovaDocRewrite.amendFromLesson(s6, root6, lawLesson ?: "", "governing:name-rule", nameNew, now)
        check("R8 lesson-driven self-amendment lands", r8.ok, r8.reason)
        check(
            "R8 the amendment governs",
            NovaDocRewrite.governingText(s6, "name-rule", "NAME BASELINE") == nameNew
        )
        val e8 = NovaDocRewrite.journal(s6).firstOrNull { it.target == "governing:name-rule" }
        check(
            "R8 the journal names the lesson; the report line speaks it",
            e8 != null && e8.trigger == "self-amendment" && e8.lessonId == lawLesson &&
                NovaDocRewrite.reportLine(e8).startsWith("Law amended: governing:name-rule"),
            "$e8"
        )
        // A superseded lesson makes no law.
        val staleLesson = NovaLearning.recordLesson(
            s6, "diagnosis job", NovaLearning.Verdict.BAD, "took the long road",
            "it cost an hour", "next time, take the short road", NovaLearning.Cause.HERS,
            NovaLearning.Grade.OUTCOME, "", now + 10
        )
        NovaLearning.supersede(s6, staleLesson ?: "", "a later success on the road", NovaLearning.Grade.OUTCOME, now + 20)
        val r8b = NovaDocRewrite.amendFromLesson(s6, root6, staleLesson ?: "", "governing:self-view", "X", now + 30)
        check("R8 a superseded lesson makes no law", !r8b.ok, r8b.reason)
        // R6: his correction lands over her amendment, on contact.
        val hisText = "NAME RULE, AS SET BY HIS WORD: his reading of a name is the reading."
        val r6 = NovaDocRewrite.rewrite(s6, root6, "governing:name-rule", hisText, ow, "no — his word, verbatim", "", now + 40)
        check("R6 his correction lands over her amendment", r6.ok, r6.reason)
        check(
            "R6 the effective text is his",
            NovaDocRewrite.governingText(s6, "name-rule", "NAME BASELINE") == hisText
        )
        // And the document now stands correction-held against her initiative.
        val lawLesson2 = NovaLearning.recordLesson(
            s6, "diagnosis job", NovaLearning.Verdict.BAD, "acted on a name again",
            "wrong again", "next time, ask him what the name means", NovaLearning.Cause.HERS,
            NovaLearning.Grade.OUTCOME, "", now + 50
        )
        val r6b = NovaDocRewrite.amendFromLesson(s6, root6, lawLesson2 ?: "", "governing:name-rule", "HER TEXT AGAIN", now + 60)
        check("R6 correction-held: her next amendment refuses", !r6b.ok, r6b.reason)
        check(
            "R6 his text still governs after her refused attempt",
            NovaDocRewrite.governingText(s6, "name-rule", "NAME BASELINE") == hisText
        )
        // R9: rank is unreachable.
        val r9 = NovaDocRewrite.rewrite(s6, root6, "governing:rank", "RANK, AS SHE WOULD HAVE IT", ow, "his word in chat", "", now)
        check("R9 an amendment aimed at rank refuses — no such document", !r9.ok, r9.reason)
        check(
            "R9 the authority core stands compiled, outside the registry",
            NovaDocRewrite.AUTHORITY_CORE.contains("outranks") && "rank" !in NovaDocRewrite.GOVERNING_BLOCKS
        )

        // ---------- R7: machinery presented as a document refuses ----------
        val (s7, root7) = freshStore(tmp, "s7", emptyMap())
        check(
            "R7 a source-library path refuses",
            !NovaDocRewrite.rewrite(s7, root7, "source:linux/source/NovaChat.kt", "X", ow, "his word", "", now).ok
        )
        check(
            "R7 a .kt name refuses",
            !NovaDocRewrite.rewrite(s7, root7, "standing:NovaChat.kt", "X", ow, "his word", "", now).ok
        )
        check(
            "R7 the journal family refuses as a target",
            !NovaDocRewrite.rewrite(s7, root7, "vault:rewrites/rewrite-0000000000", "X", ow, "his word", "", now).ok
        )
        check(
            "R7 a path escape refuses",
            !NovaDocRewrite.rewrite(s7, root7, "bundled:../NovaChat.kt", "X", ow, "his word", "", now).ok
        )
        check(
            "R7 refusals file nothing",
            NovaDocRewrite.journal(s7).isEmpty()
        )

        println("DocRewriteFixture: $passes passed, $failures failed")
        if (failures > 0) System.exit(1)
    }
}
