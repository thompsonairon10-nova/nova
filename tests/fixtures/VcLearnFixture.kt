package com.nova.agent

import com.nova.agent.NovaLearn
import com.nova.agent.NovaSkills
import java.io.File

/**
 * POINT-AND-LEARN (owner, 2026-11-22 11:03 EST — "Can you
 * make her gain knowledge on what she read where I point
 * her to"), with the knowledge-packs rider (11:04 EST) and
 * the three-levels LAW stamp (11:07 EST, clarified 11:09
 * EST). The fixture for the LEARN lane's preparation build.
 *
 * L1  A point files a knowledge note: the recogniser
 *     claims an explicit read point; the filing writes one
 *     note in the vault's knowledge folder with the source
 *     named, the fingerprints standing (lsrc and
 *     distillSha over the body, sourceSha over the read),
 *     and the cabinet tiers set (L0 stored; L1 stored
 *     above the length threshold).
 * L2  A later on-topic lookup consults the note at the
 *     memory tier and cites it: the stage hit names the
 *     learned knowledge and its source; the follow-up
 *     read returns the body with the "Learned from"
 *     citation line.
 * L3  Re-pointing updates, never duplicates: the same
 *     read again is UNCHANGED (file bytes untouched); a
 *     changed read is UPDATED in place — still exactly
 *     one note for the source.
 * L4  A pointed repo is learned, never run: the review's
 *     distillation files with its safety labels and
 *     verdict line carried verbatim; a verdictless review
 *     files nothing; and a source census of NovaLearn.kt
 *     proves the mechanism holds no running seam at all
 *     (Level 3 cannot be reached from this file).
 * L5  The owner's edit wins: a hand-edited note body
 *     survives a re-distillation of a changed source
 *     (OWNER_EDIT_KEPT), byte for byte, and his text is
 *     what retrieval serves.
 * L6  A mention is not a point: questions about a link,
 *     look/report asks, narrative mentions and bare topic
 *     words claim nothing; the positive controls (a bare
 *     repo link is vc117's claim, not this grammar's)
 *     hold.
 * L7  Packs: a pack-directed point files into the named
 *     pack; the pack note's index lists the note; the
 *     stage hit names the pack; the startup seed stands
 *     the four named packs with the ten Computer Science
 *     pointer notes (sources carried-index:*, no
 *     re-distillation) and re-seeds as UNCHANGED; the
 *     Trading pack carries its boundary header.
 * L8  Proposals — a point by approval: a proposed source
 *     may not be read (mayRead false) and its filing is
 *     refused at the filing door itself; his approval
 *     flips both.
 *
 * main(args): args[0] = a temp dir to build in, args[1] =
 * the tree root (for the source census). The final line
 * is the count line; the process exits 1 on any failure.
 */
object VcLearnFixture {

    private var passes = 0
    private var failures = 0

    private fun check(name: String, ok: Boolean, detail: String = "") {
        if (ok) {
            passes++
            println("  PASS $name")
        } else {
            failures++
            println("  FAIL $name${if (detail.isNotEmpty()) " — $detail" else ""}")
        }
    }

    private fun sha(text: String): String = NovaSkills.sha256Hex(text)

    private const val NOW = 1795219200000L // 2026-11-22

    /** A storeDir with a migrated vault standing — the
     *  marker is the vault's own: .nova/vault-state.json
     *  at version 1. */
    private fun storeWithVault(scratch: File, name: String): File {
        val storeDir = File(scratch, name).apply { mkdirs() }
        val stateDir = File(File(storeDir, "vault"), ".nova").apply { mkdirs() }
        File(stateDir, "vault-state.json").writeText("{\"version\":1}", Charsets.UTF_8)
        return storeDir
    }

    private val LONG_BODY: String = buildString {
        append("Structured concurrency means child work lives and dies with its parent scope. ")
        append("A coroutine launched in a scope is cancelled when the scope ends, so leaks come from escaping the scope, not from forgetting a handle. ")
        append("The page's method: name the scope first, launch inside it, and let cancellation do the cleanup. ")
        append("Exceptions in a child cancel the parent unless a supervisor scope stands between them.")
    }

    // ---------- L1 ----------

    private fun l1PointFilesNote(scratch: File) {
        println("L1 — a point files a knowledge note")
        val storeDir = storeWithVault(scratch, "l1")
        val point = NovaLearn.pointOf("read https://example.com/coroutines-guide", false)
        check("recogniser claims the read point", point != null && point.kind == NovaLearn.PointKind.READ)
        check("the point names the source", point?.source == "https://example.com/coroutines-guide")
        val outcome = NovaLearn.fileDistillation(
            storeDir, "https://example.com/coroutines-guide",
            "Kotlin coroutines — structured concurrency in one page",
            "An overview of scopes, cancellation and supervisor scopes.",
            LONG_BODY, "the full text of the coroutines guide as read",
            pack = null, partial = false, basis = NovaLearn.Basis.POINTED, now = NOW
        )
        check("the filing lands", outcome == NovaLearn.FileOutcome.FILED, "$outcome")
        val notes = NovaLearn.allNotes(storeDir)
        check("exactly one knowledge note stands", notes.size == 1, "${notes.size}")
        val n = notes.firstOrNull()
        if (n == null) return
        check("the note lives in the knowledge folder", n.relPath.startsWith("knowledge/"), n.relPath)
        check("the note is unpacked", n.pack == null)
        check("the source is named", n.props["source"] == "https://example.com/coroutines-guide")
        check("lsrc stamps the body", n.props["lsrc"] == sha(n.body))
        check("distillSha stamps the body as written", n.props["distillSha"] == sha(n.body))
        check(
            "sourceSha stamps the read",
            n.props["sourceSha"] == sha("the full text of the coroutines guide as read")
        )
        check("the stored L0 serves", n.l0 == "Kotlin coroutines — structured concurrency in one page", n.l0)
        check("the L1 is stored above the threshold", n.l1.startsWith("An overview of scopes"), n.l1)
        check("the identity is the source", n.id == NovaLearn.noteIdFor(NovaLearn.sourceIdOf("https://example.com/coroutines-guide")))
    }

    // ---------- L2 ----------

    private fun l2RetrievalCites(scratch: File) {
        println("L2 — a later lookup consults the note and cites it")
        val storeDir = storeWithVault(scratch, "l2")
        NovaLearn.fileDistillation(
            storeDir, "https://example.com/coroutines-guide",
            "Kotlin coroutines — structured concurrency in one page",
            "An overview of scopes, cancellation and supervisor scopes.",
            LONG_BODY, "the full text of the coroutines guide as read",
            pack = null, partial = false, basis = NovaLearn.Basis.POINTED, now = NOW
        )
        val stage = NovaLearn.knowledgeStage(storeDir)
        val hit = stage("structured concurrency")
        check("the stage hits at the memory tier", hit != null && hit.stage.name == "MEMORY")
        check("the hit names the learned knowledge", hit?.detail?.contains("From her learned knowledge") == true, hit?.detail ?: "")
        check("the hit names the source", hit?.detail?.contains("https://example.com/coroutines-guide") == true, hit?.detail ?: "")
        check("an off-topic query misses", stage("photosynthesis") == null)
        val read = hit?.let { NovaLearn.knowledgeRead(storeDir, it.ref) }
        check("the follow-up read returns the body", read?.contains("Structured concurrency means") == true)
        check(
            "the follow-up read cites where she learned it",
            read?.contains("Learned from https://example.com/coroutines-guide") == true,
            read?.takeLast(160) ?: ""
        )
    }

    // ---------- L3 ----------

    private fun l3RepointUpdates(scratch: File) {
        println("L3 — re-pointing updates, never duplicates")
        val storeDir = storeWithVault(scratch, "l3")
        NovaLearn.fileDistillation(
            storeDir, "https://example.com/shifting-page",
            "A page that changes", "", "Version one of the distilled body.",
            "source text v1", pack = null, partial = false, basis = NovaLearn.Basis.POINTED, now = NOW
        )
        val note = NovaLearn.allNotes(storeDir).single()
        val bytesBefore = note.file.readBytes()
        val again = NovaLearn.fileDistillation(
            storeDir, "https://example.com/shifting-page",
            "A page that changes", "", "Version one of the distilled body.",
            "source text v1", pack = null, partial = false, basis = NovaLearn.Basis.POINTED, now = NOW + 1000
        )
        check("the same read again is UNCHANGED", again == NovaLearn.FileOutcome.UNCHANGED, "$again")
        check("the file bytes are untouched", note.file.readBytes().contentEquals(bytesBefore))
        val updated = NovaLearn.fileDistillation(
            storeDir, "https://example.com/shifting-page",
            "A page that changes", "", "Version two of the distilled body, revised.",
            "source text v2", pack = null, partial = false, basis = NovaLearn.Basis.POINTED, now = NOW + 2000
        )
        check("a changed read is UPDATED", updated == NovaLearn.FileOutcome.UPDATED, "$updated")
        val notes = NovaLearn.allNotes(storeDir)
        check("still exactly one note for the source", notes.size == 1, "${notes.size}")
        check("the updated body stands", notes.single().body.contains("Version two"))
        // A re-point through a differently-spelled URL of
        // the same identity finds the same note.
        val folded = NovaLearn.fileDistillation(
            storeDir, "HTTPS://Example.COM:443/shifting-page/#part",
            "A page that changes", "", "Version two of the distilled body, revised.",
            "source text v2", pack = null, partial = false, basis = NovaLearn.Basis.POINTED, now = NOW + 3000
        )
        check("the folded URL identity is the same note (UNCHANGED)", folded == NovaLearn.FileOutcome.UNCHANGED, "$folded")
        check("no duplicate was minted", NovaLearn.allNotes(storeDir).size == 1)
    }

    // ---------- L4 ----------

    private fun l4RepoLearnedNeverRun(scratch: File, treeRoot: String) {
        println("L4 — a pointed repo is learned, never run")
        val storeDir = storeWithVault(scratch, "l4")
        val review = """
            1 What it is
            A small Kotlin library for parsing cron expressions.
            2 What it does
            It parses a cron string into a schedule and answers the next fire time.
            3 If you ran or installed it
            Not run — not known: nothing was run or installed; the read was read-only.
            4 Safety read
            Read in the source: no network calls in the library sources.
            Not run — not known: its test suite was not run.
            5 What it's worth to you
            The next-fire computation is the piece worth taking.
            Read: 41 files listed, 12 read in full, the rest sampled.
            Verdict: TAKE THE KNOW — the schedule math is worth taking into her own code.
        """.trimIndent()
        val outcome = NovaLearn.fileFromRepoReview(storeDir, "github.com/example/cronlib", review, NOW)
        check("the review files a note", outcome == NovaLearn.FileOutcome.FILED, "$outcome")
        val n = NovaLearn.allNotes(storeDir).singleOrNull()
        check("the note names the repo as its source", n?.props?.get("source") == "github.com/example/cronlib")
        check("the note carries the what-it-is part", n?.body?.contains("What it is: A small Kotlin library") == true, n?.body ?: "")
        check("the safety label rides verbatim", n?.body?.contains("Read in the source: no network calls") == true)
        check("the not-run label rides verbatim", n?.body?.contains("Not run — not known:") == true)
        check("the verdict line rides verbatim", n?.body?.contains("Verdict: TAKE THE KNOW") == true)
        check("the coverage line rides verbatim", n?.body?.contains("Read: 41 files listed") == true)
        val unfinished = NovaLearn.fileFromRepoReview(
            storeDir, "github.com/example/other",
            "Review unfinished — stopped at manifests. No verdict yet.", NOW
        )
        check("a verdictless review files nothing", unfinished == null)
        check("still exactly one note", NovaLearn.allNotes(storeDir).size == 1)
        // The no-running census: the mechanism's own source
        // holds no process, shell or tool seam at all.
        val src = File(treeRoot, "project/src/com/nova/agent/NovaLearn.kt").readText(Charsets.UTF_8)
        for (token in listOf("ProcessBuilder", "Runtime.getRuntime", "NovaLinux.", "runShellTool", "exec(")) {
            check("NovaLearn.kt holds no '$token'", !src.contains(token))
        }
    }

    // ---------- L5 ----------

    private fun l5OwnerEditWins(scratch: File) {
        println("L5 — the owner's edit wins")
        val storeDir = storeWithVault(scratch, "l5")
        NovaLearn.fileDistillation(
            storeDir, "https://example.com/editable",
            "An editable note", "", "Her distillation of the page.",
            "source v1", pack = null, partial = false, basis = NovaLearn.Basis.POINTED, now = NOW
        )
        val note = NovaLearn.allNotes(storeDir).single()
        // His hand in the vault: the body is replaced in
        // place, the frontmatter left as it stood (the
        // label is now stale by the cabinet's law).
        val text = note.file.readText(Charsets.UTF_8)
        val edited = text.replace("Her distillation of the page.", "His corrected version of the facts.")
        note.file.writeText(edited, Charsets.UTF_8)
        val outcome = NovaLearn.fileDistillation(
            storeDir, "https://example.com/editable",
            "An editable note", "", "Her NEW distillation of the changed page.",
            "source v2", pack = null, partial = false, basis = NovaLearn.Basis.POINTED, now = NOW + 5000
        )
        check("the re-distillation is OWNER_EDIT_KEPT", outcome == NovaLearn.FileOutcome.OWNER_EDIT_KEPT, "$outcome")
        val after = NovaLearn.allNotes(storeDir).single()
        check("his body stands byte for byte", after.body == "His corrected version of the facts.", after.body)
        check("the source fingerprint still moved", after.props["sourceSha"] == sha("source v2"))
        val hit = NovaLearn.knowledgeStage(storeDir)("corrected version")
        check("retrieval serves his text", hit != null && hit.detail.contains("His corrected version"))
    }

    // ---------- L6 ----------

    private fun l6MentionIsNotPoint() {
        println("L6 — a mention is not a point")
        val mentions = listOf(
            "what does this link say? https://example.com/x",
            "check this out https://example.com/x",
            "look at this https://example.com/x",
            "is https://github.com/example/cronlib safe?",
            "I read on https://example.com/x that the release slipped",
            "learn kotlin",
            "read my mind",
            "what should I read about history?"
        )
        for (m in mentions) {
            check("no point in: $m", NovaLearn.pointOf(m, false) == null, "${NovaLearn.pointOf(m, false)}")
        }
        check(
            "a bare repo link is not this grammar's claim",
            NovaLearn.pointOf("https://github.com/example/cronlib", false) == null
        )
        val positives = listOf(
            "read https://example.com/x" to "https://example.com/x",
            "learn from https://example.com/y" to "https://example.com/y",
            "study https://github.com/example/cronlib" to "https://github.com/example/cronlib",
            "read notes.md" to "notes.md"
        )
        for ((m, src) in positives) {
            val p = NovaLearn.pointOf(m, false)
            check("a point in: $m", p != null && p.kind == NovaLearn.PointKind.READ && p.source == src, "$p")
        }
        val pointed = NovaLearn.pointOf("propose sources for History", false)
        check("a proposal ask is recognised", pointed != null && pointed.kind == NovaLearn.PointKind.PROPOSE && pointed.subject == "History", "$pointed")
        val created = NovaLearn.pointOf("add a pack called Gardening", false)
        check("a pack command is recognised", created != null && created.kind == NovaLearn.PointKind.PACK_CREATE && created.pack == "Gardening", "$created")
        val approve = NovaLearn.pointOf("yes read them", false)
        check("an approval form is recognised", approve != null && approve.kind == NovaLearn.PointKind.APPROVE)
        check(
            "a demonstrative without an attachment is no point",
            NovaLearn.pointOf("read this", false) == null
        )
        check(
            "a demonstrative with an attachment is a point",
            NovaLearn.pointOf("read this", true)?.source == "this"
        )
    }

    // ---------- L7 ----------

    private fun l7Packs(scratch: File) {
        println("L7 — knowledge packs")
        val storeDir = storeWithVault(scratch, "l7")
        val p = NovaLearn.pointOf("add https://example.com/set-theory to the math pack", false)
        check("the pack-directed point is recognised", p != null && p.kind == NovaLearn.PointKind.READ && p.pack == "math", "$p")
        val outcome = NovaLearn.fileDistillation(
            storeDir, "https://example.com/set-theory",
            "Set theory basics", "", "Sets, unions, intersections and what belongs where.",
            "the set theory page as read", pack = "Math", partial = false,
            basis = NovaLearn.Basis.POINTED, now = NOW
        )
        check("the filing lands", outcome == NovaLearn.FileOutcome.FILED, "$outcome")
        val n = NovaLearn.allNotes(storeDir).single()
        check("the note lives in the pack", n.pack == "math" && n.relPath.startsWith("packs/math/"), n.relPath)
        val packMd = File(File(storeDir, "vault/packs/math"), "pack.md")
        check("the pack note stands", packMd.isFile)
        val packText = if (packMd.isFile) packMd.readText(Charsets.UTF_8) else ""
        check("the pack index lists the note", packText.contains("[[packs/math/") && packText.contains("Set theory basics"), packText.takeLast(200))
        val hit = NovaLearn.knowledgeStage(storeDir)("set theory")
        check("the stage hit names the pack", hit?.detail?.contains("pack: Math") == true, hit?.detail ?: "")

        // The startup seed: the four named packs + the CS
        // pointer notes; a re-seed changes nothing.
        val seeded = storeWithVault(scratch, "l7-seed")
        NovaLearn.startupSeed(seeded, NOW)
        val packs = NovaLearn.packs(seeded)
        check(
            "the four named packs stand",
            packs.keys == setOf("computer-science", "history", "math", "trading"),
            "${packs.keys}"
        )
        val seedNotes = NovaLearn.allNotes(seeded).filter { it.pack == "computer-science" }
        check("ten CS pointer notes stand", seedNotes.size == 10, "${seedNotes.size}")
        check(
            "every seed note points at a carried index",
            seedNotes.all { (it.props["source"] ?: "").startsWith("carried-index:") }
        )
        check(
            "a seed note is a pointer, not a re-distillation",
            seedNotes.all { it.body.contains("POINTS") && it.body.contains("No index content is copied") }
        )
        val trading = File(File(seeded, "vault/packs/trading"), "pack.md").readText(Charsets.UTF_8)
        check("the Trading pack carries its boundary header", trading.contains("Knowing is not trading."))
        val countBefore = NovaLearn.allNotes(seeded).size
        NovaLearn.startupSeed(seeded, NOW + 1000)
        check("a re-seed mints nothing new", NovaLearn.allNotes(seeded).size == countBefore)
    }

    // ---------- L8 ----------

    private fun l8Proposals(scratch: File) {
        println("L8 — proposals: a point by approval")
        val storeDir = storeWithVault(scratch, "l8")
        NovaLearn.recordProposals(
            storeDir, "History",
            listOf("A people's history" to "https://example.com/peoples-history"),
            NOW
        )
        check("the proposal stands as proposed", NovaLearn.pendingProposals(storeDir).size == 1)
        check(
            "an unapproved source may not be read",
            !NovaLearn.mayRead(storeDir, "https://example.com/peoples-history", directlyPointed = false)
        )
        check(
            "a directly pointed source may always be read",
            NovaLearn.mayRead(storeDir, "https://example.com/peoples-history", directlyPointed = true)
        )
        val refused = NovaLearn.fileDistillation(
            storeDir, "https://example.com/peoples-history",
            "A people's history", "", "A distillation that must never land.",
            "the page as read", pack = "History", partial = false,
            basis = NovaLearn.Basis.APPROVED_PROPOSAL, now = NOW
        )
        check("the filing door refuses the unapproved source", refused == NovaLearn.FileOutcome.REFUSED_UNAPPROVED, "$refused")
        check("nothing was filed", NovaLearn.allNotes(storeDir).isEmpty())
        val approved = NovaLearn.approveProposals(storeDir)
        check("his approval flips the proposal", approved.size == 1 && approved[0].subject == "History")
        check(
            "an approved source may be read",
            NovaLearn.mayRead(storeDir, "https://example.com/peoples-history", directlyPointed = false)
        )
        val filed = NovaLearn.fileDistillation(
            storeDir, "https://example.com/peoples-history",
            "A people's history", "", "The distilled account, filed after approval.",
            "the page as read", pack = "History", partial = false,
            basis = NovaLearn.Basis.APPROVED_PROPOSAL, now = NOW
        )
        check("the approved filing lands in the pack", filed == NovaLearn.FileOutcome.FILED, "$filed")
        check("the note stands in the History pack", NovaLearn.allNotes(storeDir).singleOrNull()?.pack == "history")
        val parsed = NovaLearn.parseProposals(
            "Here are candidates:\n```nova-sources\nA Title | https://example.com/a\n```\n"
        )
        check("the proposal block parses", parsed == listOf("A Title" to "https://example.com/a"), "$parsed")
        val dist = NovaLearn.parseDistillation(
            "Report.\n```nova-learn\nl0: A line\nl1: An overview\n---\nThe body of the distillation.\n```\n"
        )
        check(
            "the distillation block parses",
            dist != null && dist.l0 == "A line" && dist.body == "The body of the distillation." && !dist.partial,
            "$dist"
        )
        check("a reply without the block parses to nothing", NovaLearn.parseDistillation("just a report") == null)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val scratch = File(args[0]).apply { mkdirs() }
        val treeRoot = args[1]
        println("VcLearnFixture — point-and-learn + knowledge packs")
        l1PointFilesNote(scratch)
        l2RetrievalCites(scratch)
        l3RepointUpdates(scratch)
        l4RepoLearnedNeverRun(scratch, treeRoot)
        l5OwnerEditWins(scratch)
        l6MentionIsNotPoint()
        l7Packs(scratch)
        l8Proposals(scratch)
        println("VCLEARN: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
