package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * LearnLoopFixture — vc216 FINAL CUT 1, §LEARN-LOOP
 * (charter of record: ~/workspace/nova-vc217/CHARTER.md;
 * the owner's four open questions settled on the charter's
 * recommendations — Q1 explicit signals only, Q2 cap 3
 * lessons / ~600 chars, Q3 supersede-mark only, Q4 no
 * re-keying).
 *
 * Host proof over the cut's pure seams + source legs,
 * covering charter §4 legs 1–7 and 9:
 *  1  THE IMPROVEMENT PROOF — a verified failure on
 *     method M files a BAD lesson with the structured
 *     prefix; the next day's same task surfaces M as an
 *     AVOID line with its count BEFORE any tool call;
 *     method M′ lands verified; the third day ranks M′ as
 *     the METHOD line and M no longer steers. Plus the
 *     adaptation demotion pinned apart from the supersede
 *     road: a BAD lesson whose target has a newer verified
 *     GOOD (another job's key) stops steering.
 *  2  Correction ranking + the Q1 gate's legs.
 *  3  Unverified never steers — including a hand-written
 *     LEGACY node with no Verified line (parses
 *     unverified, kept count only) beside a verified twin.
 *  4  No credentials, no payloads — a step record whose
 *     output carries a credential-shaped string + a screen
 *     blob files lessons naming tool/target/class only;
 *     every written file is scanned for the payload.
 *  5  Restart persistence — the set re-scanned from disk
 *     returns the identical steering set, counts and
 *     use-lines.
 *  6  Consolidation — duplicates merged by supersede
 *     mark, a hand-edited duplicate kept standing, a
 *     CORRECTION duplicate never marked, a GOOD outdated
 *     by two newer verified BADs, the daily gate, the
 *     step budget.
 *  7  Memory-law fences (source legs) — the delta's write
 *     calls name only NovaLearning doors; no filed body
 *     from the new builder carries an `Amends:` line.
 *  9  Settle coverage (source legs) — finishTurnCard's
 *     call site + state gate stand; the pass reads only
 *     card state.
 * Plus the no-touch neighbours byte-identical to the
 * combined base (args[2]).
 *
 * Usage: LearnLoopFixture <tempdir> <laneRoot> <baseRoot>
 */
object LearnLoopFixture {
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

    private fun freshStore(tmp: File, name: String): File {
        val storeDir = File(tmp, name); storeDir.mkdirs()
        File(storeDir, NovaStore.STORE_FILE).writeText("{\"version\":1,\"fixture\":\"$name\"}", Charsets.UTF_8)
        val root = JSONObject()
            .put("memories", JSONArray()).put("goals", JSONArray())
            .put("people", JSONArray()).put("chats", JSONArray())
            .put("mdDocs", JSONArray())
        NovaMemoryVault.migrate(storeDir, root)
        return storeDir
    }

    private fun argsJson(vararg kv: Pair<String, String>): String {
        val o = JSONObject()
        for ((k, v) in kv) o.put(k, v)
        return o.toString()
    }

    /** The daemon's kept counts for a check, as the live
     *  shell computes them onto the card. */
    private fun unverifiedOf(check: NovaLearning.LessonCheck): Int =
        (check.steering + check.nonSteering).count { !it.verified }

    private fun linesOf(
        check: NovaLearning.LessonCheck,
        all: List<NovaLearning.Lesson>
    ): List<String> = NovaDaemon.steeringLines(
        check.steering, NovaLearning.methodCounts(all),
        unverifiedOf(check), check.nonSteering.size
    )

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0]); tmp.mkdirs()
        val root = File(args[1])
        val base = File(args[2])
        fun src(name: String): String =
            File(root, "project/src/com/nova/agent/$name").readText()
        fun baseBytes(name: String): ByteArray =
            File(base, "project/src/com/nova/agent/$name").readBytes()
        fun bytes(name: String): ByteArray =
            File(root, "project/src/com/nova/agent/$name").readBytes()
        fun bodyOf(srcText: String, funName: String): String {
            val at = srcText.indexOf("fun $funName")
            if (at < 0) return ""
            val next = srcText.indexOf("\n    fun ", at + 1)
            return srcText.substring(at, if (next < 0) srcText.length else next)
        }

        val day1 = 1763832000000L
        val day2 = day1 + 86_400_000L
        val day3 = day2 + 86_400_000L
        val day4 = day3 + 86_400_000L
        val day5 = day4 + 86_400_000L

        val job = "patch the data file"
        val jobKey = "daemon job: $job"
        val patchArgs = argsJson("command" to "patch -p1 data.txt < strike-a.patch")
        val sedArgs = argsJson("command" to "sed -i 's/old/new/' data.txt")
        val failOut = "Shell command failed — exit 1. The patch did not apply.\n" +
            "Output (tail):\nhunk 3 FAILED at 218 — the context lines differ"
        val okOut = "Shell command finished — exit 0.\nOutput (tail):\ndone"
        val prefixM = NovaLearning.MethodPrefix("shell", "data.txt", "patch")
        val prefixM2 = NovaLearning.MethodPrefix("shell", "data.txt", "sed")

        // ---------- codec legs (charter §2.1-5) ----------
        run {
            val s = freshStore(tmp, "codec")
            val idV = NovaLearning.recordLesson(
                s, "codec job", NovaLearning.Verdict.GOOD, "tried v", "it landed",
                "verified take", null, NovaLearning.Grade.OUTCOME, "", day1, verified = true
            )
            val idU = NovaLearning.recordLesson(
                s, "codec job", NovaLearning.Verdict.GOOD, "tried u", "it landed",
                "unverified take", null, NovaLearning.Grade.OUTCOME, "", day1
            )
            val all = NovaLearning.allLessons(s)
            check("codec.verified-stamped-from-caller", all.firstOrNull { it.id == idV }?.verified == true)
            check("codec.no-evidence-files-unverified", all.firstOrNull { it.id == idU }?.verified == false)
            val bodyV = NovaVaultNotes.findById(s, "lessons", idV!!)?.body ?: ""
            check("codec.body-carries-the-line", bodyV.contains("Verified: verified"), bodyV)
        }

        // ---------- leg 1: THE IMPROVEMENT PROOF ----------
        val s1 = freshStore(tmp, "s1")
        // Day one: method M fails, verified; the settle
        // files through the daemon's own seams.
        val card1 = NovaDaemon.newCard(job, false, day1)
        val recM = NovaDaemon.stepRecordOf("shell", patchArgs, failOut, true)
        check("1.record-classifies-the-failure", recM != null && recM.failed && recM.kind == "error:shell command failed",
            "$recM")
        check("1.record-keys-target-and-method",
            recM != null && recM.target == "data.txt" && recM.method == "patch", "$recM")
        NovaDaemon.cardNoteStep(card1, recM!!)
        val facts1 = NovaDaemon.stepFactsOf(card1)
        check("1.one-bad-stepfact", facts1.size == 1 && facts1[0].verdict == NovaLearning.Verdict.BAD, "$facts1")
        check("1.stepfact-verified-with-prefix",
            facts1[0].verified && facts1[0].tried == "tool shell on data.txt via patch", "${facts1[0]}")
        check("1.stepfact-names-class-not-payload",
            facts1[0].takeAway.contains("error:shell command failed") && !facts1[0].takeAway.contains("hunk"),
            facts1[0].takeAway)
        NovaLearning.closeJob(
            s1, jobKey, false, job, "route through: shell", "next time, read this lesson first",
            facts1, day1, outcomeVerified = true
        )
        val afterDay1 = NovaLearning.allLessons(s1)
        val badM = afterDay1.firstOrNull {
            it.verdict == NovaLearning.Verdict.BAD && NovaLearning.prefixOf(it.tried) == prefixM
        }
        check("1.bad-lesson-stands-verified-with-prefix", badM != null && badM.verified, "$afterDay1")
        // Walls and refusals are not attempts: they record
        // nothing (RP-216-L4 carried into the pass).
        check("1.wall-records-nothing",
            NovaDaemon.stepRecordOf("shell", patchArgs, "Shell command was killed before it finished — no exit code came back.", true) == null)
        check("1.refusal-records-nothing",
            NovaDaemon.stepRecordOf("shell", patchArgs, NovaLoop.doorClosedText("shell"), true) == null)

        // Day two, before any tool call: the check surfaces
        // M as an AVOID line with its count.
        val checkDay2 = NovaDaemon.retrieveSteering(NovaLearning.allLessons(s1), jobKey, job, emptyList())
        check("1.day2-check-finds-the-bad-lesson", checkDay2.steering.any { it.id == badM!!.id },
            "${checkDay2.steering.map { it.id }}")
        val linesDay2 = linesOf(checkDay2, NovaLearning.allLessons(s1))
        check("1.day2-avoid-line-with-count",
            linesDay2.any { it.startsWith("Failed before:") && it.contains("failed 1× on data.txt") && it.contains("do not repeat without new evidence") },
            "$linesDay2")

        // Day two works M′ on the same target and lands it.
        val card2 = NovaDaemon.newCard(job, false, day2)
        val recM2 = NovaDaemon.stepRecordOf("shell", sedArgs, okOut, false)
        check("1.method2-records-as-success", recM2 != null && !recM2.failed && recM2.method == "sed", "$recM2")
        NovaDaemon.cardNoteStep(card2, recM2!!)
        val facts2 = NovaDaemon.stepFactsOf(card2)
        check("1.method2-stepfact-good-verified",
            facts2.size == 1 && facts2[0].verdict == NovaLearning.Verdict.GOOD && facts2[0].verified, "$facts2")
        NovaLearning.closeJob(
            s1, jobKey, true, job, "route through: shell", "next time, this road landed",
            facts2, day2, outcomeVerified = true
        )
        val afterDay2 = NovaLearning.allLessons(s1)
        check("1.settle-superseded-the-failed-method",
            afterDay2.firstOrNull { it.id == badM!!.id }?.superseded == true,
            "${afterDay2.map { it.id to it.superseded }}")
        val countsAfter = NovaLearning.methodCounts(afterDay2)
        check("1.counts-read-landed-and-failed",
            countsAfter[prefixM2]?.landed == 1 && countsAfter[prefixM]?.failed == 1, "$countsAfter")

        // Day three: M′ ranks as the METHOD line; M no
        // longer steers.
        val checkDay3 = NovaDaemon.retrieveSteering(
            NovaLearning.allLessons(s1), jobKey, job, listOf(prefixM, prefixM2)
        )
        val linesDay3 = linesOf(checkDay3, NovaLearning.allLessons(s1))
        check("1.day3-method-line-ranks-the-landed-method",
            linesDay3.any { it.startsWith("Landed before:") && it.contains("tool shell on data.txt via sed") && it.contains("landed 1×") },
            "$linesDay3")
        check("1.day3-failed-method-no-longer-steers",
            checkDay3.steering.none { NovaLearning.prefixOf(it.tried) == prefixM } &&
                linesDay3.none { it.contains("via patch") },
            "steering=${checkDay3.steering.map { it.tried }} lines=$linesDay3")
        check("1.block-respects-the-cap",
            linesDay3.size <= NovaDaemon.STEERING_MAX_LESSONS + 1 &&
                linesDay3.joinToString("\n").length <= NovaDaemon.STEERING_MAX_CHARS + 80,
            "$linesDay3")

        // The adaptation demotion, apart from supersede: a
        // BAD lesson under ANOTHER job's key, its target
        // since landed by a newer verified GOOD — it stops
        // steering without any supersede mark.
        run {
            val s = freshStore(tmp, "s1-demote")
            NovaLearning.recordLesson(
                s, "daemon job: other words here", NovaLearning.Verdict.BAD,
                NovaLearning.prefixLine("shell", "data.txt", "patch"), "the step failed as error:shell command failed",
                "next time, do not repeat the patch route", NovaLearning.Cause.HERS,
                NovaLearning.Grade.OUTCOME, "", day1, verified = true
            )
            NovaLearning.recordLesson(
                s, "daemon job: another task entirely", NovaLearning.Verdict.GOOD,
                NovaLearning.prefixLine("shell", "data.txt", "sed"), "the step landed",
                "the sed route landed", null, NovaLearning.Grade.OUTCOME, "", day2, verified = true
            )
            val chk = NovaDaemon.retrieveSteering(
                NovaLearning.allLessons(s), "daemon job: a third wording", "a third wording",
                listOf(prefixM, prefixM2)
            )
            check("1.demoted-bad-leaves-steering",
                chk.steering.none { NovaLearning.prefixOf(it.tried) == prefixM } &&
                    chk.nonSteering.any { NovaLearning.prefixOf(it.tried) == prefixM },
                "steering=${chk.steering.map { it.tried }} non=${chk.nonSteering.map { it.tried }}")
            check("1.demoted-not-superseded",
                NovaLearning.allLessons(s).none { it.superseded })
        }

        // ---------- leg 2: correction ranking + the Q1 gate ----------
        run {
            val s = freshStore(tmp, "s2")
            val k = "daemon job: fix the report"
            NovaLearning.recordLesson(
                s, k, NovaLearning.Verdict.BAD, "drafted from memory", "the numbers were off",
                "next time, read the record first", NovaLearning.Cause.HERS,
                NovaLearning.Grade.OUTCOME, "", day1, verified = true
            )
            NovaLearning.recordLesson(
                s, k, NovaLearning.Verdict.GOOD, "read the record", "it landed",
                "next time, the record road lands", null, NovaLearning.Grade.OUTCOME, "", day2, verified = true
            )
            val corrId = NovaLearning.recordLesson(
                s, k, NovaLearning.Verdict.GOOD, "answered from the summary", "he corrected the work",
                "next time, read the record before answering", null,
                NovaLearning.Grade.CORRECTION, "his correction in chat", day3, verified = true
            )
            val chk = NovaLearning.lessonsFor(s, k)
            check("2.correction-ranks-first", chk.steering.firstOrNull()?.grade == NovaLearning.Grade.CORRECTION,
                "${chk.steering.map { it.grade }}")
            NovaLearning.closeJob(s, k, true, "the job", "settled", "next time, landed", emptyList(), day4)
            check("2.success-does-not-supersede-the-correction",
                NovaLearning.allLessons(s).firstOrNull { it.id == corrId }?.superseded == false)
            check("2.newer-correction-supersedes",
                corrId != null && NovaLearning.supersede(s, corrId, "a newer correction", NovaLearning.Grade.CORRECTION, day5))
            // The Q1 gate's legs (settled: explicit signals
            // only; doubt → OUTCOME).
            check("2.gate.text-marker-over-standing-task",
                NovaDaemon.correctionGate("that's wrong — do it this way", prevFailedSameTask = false, hasStandingTask = true) == "text-marker")
            check("2.gate.standing-failed-card-plus-redirect",
                NovaDaemon.correctionGate("try a different way instead", prevFailedSameTask = true, hasStandingTask = true) == "standing-failed-card")
            check("2.gate.no-standing-task-no-fire",
                NovaDaemon.correctionGate("that's wrong — do it this way", prevFailedSameTask = false, hasStandingTask = false) == "")
            check("2.gate.redirect-without-the-failed-card-no-fire",
                NovaDaemon.correctionGate("try a different way instead", prevFailedSameTask = false, hasStandingTask = false) == "")
            check("2.gate.plain-work-no-fire",
                NovaDaemon.correctionGate("please patch the data file", prevFailedSameTask = true, hasStandingTask = true) == "")
            check("2.gate.tone-alone-no-fire",
                NovaDaemon.correctionGate("I am very disappointed with this", prevFailedSameTask = true, hasStandingTask = true) == "")
            // Source legs: the filer stands in the settle,
            // through the standing door, at the grade.
            val daemon = src("NovaDaemon.kt")
            val finish = bodyOf(daemon, "finishJob")
            check("2.filer-files-correction-at-the-settle",
                finish.contains("NovaLearning.Grade.CORRECTION") && finish.contains("recordLesson"),
                finish.take(200))
            check("2.filer-reads-the-rewrite-door-delta",
                finish.contains("rewriteDoorCount") && daemon.contains("rewriteAtOpen"))
        }

        // ---------- leg 3: unverified never steers ----------
        run {
            val s = freshStore(tmp, "s3")
            val k = "daemon job: tune the export"
            NovaLearning.recordLesson(
                s, k, NovaLearning.Verdict.GOOD,
                NovaLearning.prefixLine("shell", "data.txt", "sed"), "the step landed",
                "the sed route landed", null, NovaLearning.Grade.OUTCOME, "", day1, verified = false
            )
            // A hand-written LEGACY node: the pre-125 body
            // form, no Verified line at all.
            val legacyBody = "# $k — good lesson · 2025-11-20\n" +
                "\nTried: ${NovaLearning.prefixLine("shell", "data.txt", "patch")}" +
                "\nHappened: the step landed" +
                "\nTake-away: the legacy patch route landed" +
                "\nGrade: outcome" +
                "\nStatus: standing\n"
            val state = NovaVaultNotes.stateJson(s)
            NovaVaultNotes.fileNote(
                s, state, NovaLearning.LEDGER, NovaLearning.FOLDER, "", "lesson-legacy-0001", "lesson",
                "$k lesson", "$k: the legacy patch route landed",
                "Tried: legacy · Happened: landed", k, legacyBody, day1
            )
            NovaVaultNotes.saveStateJson(s, state)
            val legacy = NovaLearning.allLessons(s).firstOrNull { it.id == "lesson-legacy-0001" }
            check("3.legacy-node-parses", legacy != null, "${NovaLearning.allLessons(s).map { it.id }}")
            check("3.legacy-node-reads-unverified", legacy != null && !legacy.verified)
            // The verified twin of the same content steers.
            NovaLearning.recordLesson(
                s, k, NovaLearning.Verdict.GOOD,
                NovaLearning.prefixLine("shell", "data.txt", "patch"), "the step landed",
                "the legacy patch route landed", null, NovaLearning.Grade.OUTCOME, "", day2, verified = true
            )
            val all = NovaLearning.allLessons(s)
            val chk = NovaDaemon.retrieveSteering(all, k, "tune the export", emptyList())
            val lines = linesOf(chk, all)
            check("3.unverified-kept-count-only",
                lines.any { it.contains("unverified") && it.contains("not steering") } &&
                    lines.count { it.startsWith("Landed before:") } == 1,
                "$lines")
            check("3.verified-twin-steers",
                lines.any { it.startsWith("Landed before:") && it.contains("the legacy patch route landed") },
                "$lines")
            check("3.cap-is-three-lessons",
                NovaDaemon.STEERING_MAX_LESSONS == 3 && NovaDaemon.STEERING_MAX_CHARS == 600)
        }

        // ---------- leg 4: no credentials, no payloads ----------
        run {
            val s = freshStore(tmp, "s4")
            val secret = "sk_live_FIXTURESECRET1234567890"
            val blob = "SCREENBLOB-UNIQUE-TEXT-9871"
            val poisoned = "Shell command failed — exit 1.\nOutput (tail):\n$secret $blob"
            val card = NovaDaemon.newCard("fetch the data file", false, day1)
            val rec = NovaDaemon.stepRecordOf(
                "shell", argsJson("command" to "curl https://example.test/feed -o data.txt"), poisoned, true
            )
            check("4.poisoned-output-still-classifies", rec != null && rec.failed, "$rec")
            NovaDaemon.cardNoteStep(card, rec!!)
            val facts = NovaDaemon.stepFactsOf(card)
            NovaLearning.closeJob(
                s, "daemon job: fetch the data file", false, "fetch the data file",
                "route through: shell", "next time, read this lesson first",
                facts, day1, outcomeVerified = true
            )
            var leaked = false
            var amends = false
            s.walkTopDown().filter { it.isFile }.forEach { f ->
                val text = try { f.readText(Charsets.UTF_8) } catch (e: Exception) { "" }
                if (text.contains(secret) || text.contains(blob)) leaked = true
                if (f.path.contains("lessons") && text.contains("Amends:")) amends = true
            }
            check("4.no-payload-in-any-written-file", !leaked)
            check("4.builder-never-writes-amends", !amends)
            val filed = NovaLearning.allLessons(s)
            check("4.lessons-name-tool-target-class-only",
                filed.any {
                    it.verdict == NovaLearning.Verdict.BAD &&
                        it.tried.contains("tool shell") && it.takeAway.contains("error:shell command failed")
                },
                "${filed.map { it.tried to it.takeAway }}")
        }

        // ---------- leg 5: restart persistence ----------
        run {
            val allA = NovaLearning.allLessons(s1)
            val chkA = NovaDaemon.retrieveSteering(allA, jobKey, job, listOf(prefixM, prefixM2))
            val linesA = linesOf(chkA, allA)
            val useA = NovaLearning.useLines(chkA)
            // Drop every handle: a fresh scan from disk.
            val allB = NovaLearning.allLessons(s1)
            val chkB = NovaDaemon.retrieveSteering(allB, jobKey, job, listOf(prefixM, prefixM2))
            val linesB = linesOf(chkB, allB)
            val useB = NovaLearning.useLines(chkB)
            check("5.identical-steering-set", chkA.steering.map { it.id } == chkB.steering.map { it.id },
                "${chkA.steering.map { it.id }} vs ${chkB.steering.map { it.id }}")
            check("5.identical-counts",
                NovaLearning.methodCounts(allA) == NovaLearning.methodCounts(allB))
            check("5.identical-lines", linesA == linesB, "$linesA vs $linesB")
            check("5.identical-use-lines", useA == useB && useA.isNotEmpty(), "$useA")
        }

        // ---------- leg 6: consolidation ----------
        run {
            val s = freshStore(tmp, "s6")
            val k = "daemon job: sweep the inbox"
            val dupOld = NovaLearning.recordLesson(
                s, k, NovaLearning.Verdict.GOOD, "swept by label", "it landed",
                "next time, sweep by label first", null, NovaLearning.Grade.OUTCOME, "", day1, verified = true
            )
            val dupNew = NovaLearning.recordLesson(
                s, k, NovaLearning.Verdict.GOOD, "swept by label", "it landed",
                "next time, sweep by label first", null, NovaLearning.Grade.OUTCOME, "", day2, verified = true
            )
            val editOld = NovaLearning.recordLesson(
                s, k, NovaLearning.Verdict.GOOD, "swept by hand", "it landed",
                "next time, sweep by hand first", null, NovaLearning.Grade.OUTCOME, "", day1, verified = true
            )
            NovaLearning.recordLesson(
                s, k, NovaLearning.Verdict.GOOD, "swept by hand", "it landed",
                "next time, sweep by hand first", null, NovaLearning.Grade.OUTCOME, "", day3, verified = true
            )
            val corrOld = NovaLearning.recordLesson(
                s, k, NovaLearning.Verdict.GOOD, "his way", "he corrected it",
                "next time, sweep his way", null, NovaLearning.Grade.CORRECTION, "", day1, verified = true
            )
            NovaLearning.recordLesson(
                s, k, NovaLearning.Verdict.GOOD, "his way", "he corrected it",
                "next time, sweep his way", null, NovaLearning.Grade.CORRECTION, "", day2, verified = true
            )
            // A GOOD outlived by two newer verified BADs on
            // its signature.
            val staleGood = NovaLearning.recordLesson(
                s, "daemon job: stale road", NovaLearning.Verdict.GOOD,
                NovaLearning.prefixLine("shell", "data.txt", "patch"), "the step landed",
                "the patch route lands", null, NovaLearning.Grade.OUTCOME, "", day1, verified = true
            )
            NovaLearning.recordLesson(
                s, "daemon job: stale road", NovaLearning.Verdict.BAD,
                NovaLearning.prefixLine("shell", "data.txt", "patch"), "the step failed as error:shell command failed",
                "the patch route failed once", NovaLearning.Cause.HERS, NovaLearning.Grade.OUTCOME, "", day2, verified = true
            )
            NovaLearning.recordLesson(
                s, "daemon job: stale road", NovaLearning.Verdict.BAD,
                NovaLearning.prefixLine("shell", "data.txt", "patch"), "the step failed as error:shell command failed",
                "the patch route failed twice", NovaLearning.Cause.HERS, NovaLearning.Grade.OUTCOME, "", day3, verified = true
            )
            val all = NovaLearning.allLessons(s)
            val plan = NovaDaemon.consolidationPlan(all, setOf(editOld!!), NovaDaemon.CONSOLIDATION_BUDGET)
            check("6.duplicates-merge-newest-stands",
                plan.marks.any { it.first == dupOld } && plan.marks.none { it.first == dupNew } && plan.groupsMerged >= 1,
                "${plan.marks}")
            check("6.hand-edited-duplicate-kept", plan.marks.none { it.first == editOld } && plan.keptUntouchable >= 1,
                "marks=${plan.marks} kept=${plan.keptUntouchable}")
            check("6.correction-duplicate-never-marked", plan.marks.none { it.first == corrOld },
                "${plan.marks}")
            check("6.good-outdated-by-two-verified-bads",
                plan.marks.any { it.first == staleGood && it.second.contains("outdated") }, "${plan.marks}")
            // Apply the plan through the standing door: the
            // marks land as supersede, history kept.
            var marked = 0
            for ((id, byWhat) in plan.marks) {
                val grade = all.firstOrNull { it.id == id }?.grade ?: NovaLearning.Grade.OUTCOME
                if (NovaLearning.supersede(s, id, byWhat, grade, day4)) marked++
            }
            val after = NovaLearning.allLessons(s)
            check("6.marks-land-as-supersede-not-delete",
                marked == plan.marks.size && after.size == all.size &&
                    after.firstOrNull { it.id == dupOld }?.superseded == true &&
                    after.firstOrNull { it.id == dupNew }?.superseded == false,
                "marked=$marked of ${plan.marks.size}; sizes ${all.size}->${after.size}")
            // The daily gate.
            val gateState = JSONObject()
            check("6.daily-gate-open-then-shut",
                NovaDaemon.consolidationDue(gateState, "2026-12-01") &&
                    !NovaDaemon.consolidationDue(
                        gateState.put(NovaDaemon.CONSOLIDATION_DAY_KEY, "2026-12-01"), "2026-12-01"
                    ) &&
                    NovaDaemon.consolidationDue(gateState, "2026-12-02"))
            // The step budget truncates cleanly.
            val sBig = freshStore(tmp, "s6-big")
            for (i in 1..5) {
                NovaLearning.recordLesson(
                    sBig, "daemon job: bulk $i", NovaLearning.Verdict.GOOD, "tried $i", "landed",
                    "bulk take $i", null, NovaLearning.Grade.OUTCOME, "", day1, verified = true
                )
                NovaLearning.recordLesson(
                    sBig, "daemon job: bulk $i", NovaLearning.Verdict.GOOD, "tried $i", "landed",
                    "bulk take $i", null, NovaLearning.Grade.OUTCOME, "", day2, verified = true
                )
            }
            val bigPlan = NovaDaemon.consolidationPlan(NovaLearning.allLessons(sBig), emptySet(), 2)
            check("6.step-budget-truncates-cleanly", bigPlan.marks.size == 2 && bigPlan.truncated,
                "marks=${bigPlan.marks.size} truncated=${bigPlan.truncated}")
            // Source legs: the pass rides the tick, scans
            // the lessons folder only, marks via supersede.
            val daemon = src("NovaDaemon.kt")
            check("6.pass-rides-the-tick", bodyOf(daemon, "tick").contains("consolidationTick"))
            val pass = bodyOf(daemon, "consolidationTick")
            check("6.pass-marks-through-supersede-only",
                pass.contains("NovaLearning.supersede") && pass.contains("consolidationPlan") &&
                    !pass.contains("delete"), pass.take(200))
        }

        // ---------- leg 7: memory-law fences (source legs) ----------
        run {
            val daemon = src("NovaDaemon.kt")
            val finish = bodyOf(daemon, "finishJob")
            val checkFn = bodyOf(daemon, "runLessonCheck")
            val pass = bodyOf(daemon, "consolidationTick")
            val learnBodies = listOf(finish, checkFn, pass).joinToString("\n")
            check("7.writes-name-only-learning-doors",
                finish.contains("NovaLearning.closeJob") && finish.contains("NovaLearning.recordLesson") &&
                    pass.contains("NovaLearning.supersede"),
                "")
            check("7.no-memory-law-doors-in-the-delta",
                !learnBodies.contains("NovaCabinetFiling") && !learnBodies.contains("NovaChatDoors") &&
                    !learnBodies.contains("kind \"memory\"") && !learnBodies.contains("\"memories\"") &&
                    !learnBodies.contains("\"people\""),
                "")
            check("7.no-amends-literal-written",
                !daemon.contains("\"Amends:"))
            check("7.pass-scans-lessons-folder-only",
                bodyOf(daemon, "editedLessonIds").contains("NovaLearning.FOLDER") &&
                    pass.contains("NovaLearning.allLessons"))
            check("7.before-task-check-at-card-open",
                bodyOf(daemon, "ensureCardForTurn").contains("runLessonCheck(jobText)"))
            check("7.context-lines-render-the-stash",
                bodyOf(daemon, "contextLines").contains("steeringLines(") &&
                    !daemon.contains("A finished job like this one taught"))
        }

        // ---------- leg 9: settle coverage (source legs) ----------
        run {
            val chat = src("NovaChat.kt")
            val daemon = src("NovaDaemon.kt")
            val gateAt = chat.indexOf("if (ctx.state == TurnState.RUNNING && !ctx.stale())")
            val callAt = chat.indexOf("NovaDaemon.finishTurnCard(ctx.turnId, !stoppedSettle")
            check("9.finish-call-site-stands-under-the-state-gate", gateAt in 0 until callAt,
                "gate=$gateAt call=$callAt")
            val finish = bodyOf(daemon, "finishJob")
            check("9.pass-reads-only-card-state",
                finish.contains("stepFactsOf(c)") && !finish.contains("NovaChat.") &&
                    !finish.contains("steps = emptyList()"), finish.take(200))
            check("9.use-lines-join-the-journal-path",
                finish.contains("NovaLearning.useLines") && finish.contains("job-finish"))
            check("9.args-reach-the-card-record",
                chat.contains("NovaDaemon.observeToolOutcome(call.name, out, failed, call.argsJson)"))
        }

        // ---------- the neighbours stand byte-identical ----------
        // RE-PIN (parent, final proof road — the RP-216-O5 house
        // precedent): NovaPhoneHands.kt left this list when final
        // cut 2 (§STEPS-INFORMATION, DESIGN §4.1 item 7) landed its
        // ONE ordered seam in that file — runHands' success-settle
        // found fill, diff-verified by the parent as the settle
        // seam only (§STOP-FIX dispatch untouched). §LEARN-LOOP
        // itself never touched the file; the pin's subject — this
        // cut's own delta — stands.
        // RE-PIN (build 31 freeze, RP-31-G1, same house form):
        // NovaGate.kt leaves this list — §GATES-TO-PERMISSIONS
        // (owner's order, 2026-12-02 23:19 EST) landed its ONE
        // ordered seam there (moneyLockStanding + the purchases
        // branches), diff-verified as the money-lock seam only.
        // §LEARN-LOOP never touched the file; the seam stands
        // pinned by GatesToPermissionsFixture. (NovaLogin.kt
        // stays on this list and stays byte-identical — the
        // account lock ships census-only in build 31.)
        // RE-PIN (build 32 freeze, RP-32-G1, same house form):
        // NovaLogin.kt leaves this list — §APPEARANCE-PICK
        // (owner's defect report, 2026-12-03 04:13 EST) landed
        // its ONE ordered seam there (the swatchEdge picked
        // width 2f -> 3.5f + its comment), diff-verified as
        // the pick seam only. §LEARN-LOOP never touched the
        // file; the account lock — the pin's subject — stands
        // untouched, pinned by the scoped check below and by
        // GatesToPermissionsFixture.
        for (untouched in listOf(
            "NovaLoop.kt", "NovaLoopRecovery.kt", "NovaTurnWall.kt",
            "NovaSelfDrive.kt", "NovaAccessibilityService.java",
            "NovaPermState.kt", "NovaAnswerStraight.kt"
        )) {
            check("neighbours.$untouched-untouched", bytes(untouched).contentEquals(baseBytes(untouched)))
        }
        fun loginMinusPickSeam(text: String): String =
            text.replace(Regex("(?m)^ *// vc223 \u00a7APPEARANCE-PICK[^\n]*\n( *//[^\n]*\n)*"), "")
                .replace("ring to 3.5f", "ring to 2f")
                .replace("if (picked) 3.5f else 1f", "if (picked) 2f else 1f")
        check(
            "neighbours.NovaLogin.kt-untouched-outside-the-pick-seam",
            loginMinusPickSeam(String(bytes("NovaLogin.kt"), Charsets.UTF_8)) ==
                loginMinusPickSeam(String(baseBytes("NovaLogin.kt"), Charsets.UTF_8))
        )

        println("LearnLoopFixture: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
