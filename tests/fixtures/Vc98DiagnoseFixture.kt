package com.nova.agent

import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import org.json.JSONArray
import org.json.JSONObject

/**
 * Vc98DiagnoseFixture — host proof for vc98 (owner order
 * 2026-11-19 13:21 EST): her repair flow rebuilt to the
 * owner's ten-step debugging loop (NovaDiagnose sessions,
 * Lane W1; wiring into NovaSelfHeal.runManagementPass,
 * Lane W2; patch-form amendment, Lane W8).
 *
 *  (a) TORN-STATE diagnosis at the NovaDiagnose level: a
 *      foreign store whose bytes move between reads (a
 *      writer thread rewriting it non-atomically, the
 *      sister-process shape). The session records symptom +
 *      baseline (the baseline take defers over moving bytes:
 *      snapshot id null + the honest note, never a silent
 *      skip), the cheap checks land in the session JSON in
 *      order, the torn-write cause is CONFIRMED via the
 *      settle-test shape (NovaSelfHeal.storeUnparseableSettled
 *      reads false while bytes move), the damaged-store
 *      cause is RULED OUT by the same test, NO fix is
 *      recorded (deferred / report-only — the evidence chain
 *      ends "reported, not attempted"), and the on-disk
 *      session JSON gains each step's section as the loop
 *      runs (checks → causes → tests → rootCause; the fix /
 *      verify / sideEffects sections stay absent).
 *  (b) FALSE-CAUSE diagnosis at the NovaDiagnose level: a
 *      healthy divergent store; damaged-store is ranked
 *      FIRST and its test rules it out (the store parses);
 *      healthy-divergent is confirmed; NO repair runs and
 *      the store file is byte-identical at the end; the
 *      chartered report shape is asserted section by
 *      section, in order. PLUS the pass-level leg (per
 *      W2's flag): runManagementPass over a purely
 *      healthy-divergent store starts NO session and
 *      repairs nothing (the no-noise rule).
 *  (c) REAL REPAIR through runManagementPass: a damaged,
 *      settled store — its on-disk settings leg destroyed
 *      (the vc96 settings-lost staging), which vc96's
 *      warrant law answers with the approved settings-only
 *      repair (managementStoreRepair's SETTINGS_REPAIRED
 *      route; a whole-store restore is correctly NOT
 *      warranted over a parseable non-bare store). The pass
 *      repairs it inside a session: the session record's
 *      fix section holds the patch text verbatim (procedure
 *      + keys + source snapshot ids, per W8 — the Rollback
 *      net's ids, a different facility), and NO fix
 *      snapshot stands (the session's own snapshots were
 *      removed by the owner's word, 2026-11-26; the
 *      snapshot legs of this fixture are re-pinned at their
 *      checks), verify lists checked + the named unverified, the
 *      side-effect diff names the changed settings keys,
 *      and session.report() is appended to the pass's
 *      report. iterate() then links a follow-up session
 *      (previousId) and leaves the old record byte-untouched.
 *
 * Staging idiom: Vc96SelfHealFixture / Vc97SnapshotFixture
 * (real NovaStore accounts over a temp dir, a loaded "home"
 * store for the journal, foreign storeDirs for the
 * dir-based legs, drain-and-repin for the staged disk body).
 *
 * Usage: Vc98DiagnoseFixture <tempdir> <treeRoot>
 */
object Vc98DiagnoseFixture {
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

    private var dir: File = File(".")
    private var scratchId: String = ""

    private fun journalHas(kind: String, stage: String, needle: String): Boolean {
        val entries = NovaJournal.entries()
        for (i in 0 until entries.length()) {
            val e = entries.optJSONObject(i) ?: continue
            if (e.optString("kind") == kind && e.optString("stage") == stage &&
                e.optString("text").contains(needle)
            ) return true
        }
        return false
    }

    private fun storeBody(userName: String, memoryText: String): String =
        JSONObject()
            .put("settings", JSONObject().put("userName", userName).put("novaName", "Nova"))
            .put("memories", JSONArray().put(JSONObject().put("text", memoryText)))
            .put("transcript", JSONArray()).put("goals", JSONArray())
            .put("ideas", JSONArray()).put("journal", JSONArray())
            .toString()

    private fun sessionJson(storeDir: File, id: String): JSONObject =
        JSONObject(NovaDiagnose.sessionFile(storeDir, id)!!.readText(Charsets.UTF_8))

    private fun symptom(error: String) = NovaDiagnose.Symptom(
        errorText = error,
        failingStep = "management pass: store repair",
        appVersion = "versionCode 98",
        osVersion = "Android 17 (API 37)",
        deviceLabel = "Fixture Phone"
    )

    /** The Vc96 host seam: real store/manifest probes,
     *  honestly stubbed device-only probes. */
    private class HostSeam(val dir: File) : NovaRecovery.SelfTestSeam {
        override fun storeParsesAndVerifies(): Boolean {
            val f = NovaStore.currentFile() ?: return false
            if (!f.exists()) return false
            val parses = try {
                JSONObject(f.readText(Charsets.UTF_8)); true
            } catch (e: Exception) {
                false
            }
            if (!parses) return false
            val heal = NovaSelfHeal.healDir(dir)
            val manifest = NovaRecovery.readManifest(heal) ?: return true
            return NovaRecovery.verifyManifest(f.parentFile, manifest)
                .none { it.relPath == NovaStore.STORE_FILE }
        }
        override fun promptAssembles(): Boolean = true
        override fun stepsSettleSynthetic(): Boolean = true
        override fun settingsReadBack(): Boolean = NovaStore.settings().has("novaName")
        override fun sealedPartitionsUntouched(): Boolean = true
    }

    private fun newAccount(tag: String, email: String, salt: String): String {
        val reg = NovaAccounts.reg()
        val acct = NovaLoginLogic.createAccount(
            reg, tag, email, "1234", 0, false, 1700000005000L, salt
        )!!
        NovaLoginLogic.signIn(reg, acct.optString("id"))
        return acct.optString("id")
    }

    private fun scratch(): String {
        if (scratchId.isEmpty()) {
            scratchId = newAccount("Scratch Sal", "sal98@example.com", "fx98scratch")
        }
        return scratchId
    }

    private fun transcriptHas(marker: String): Boolean {
        val tx = NovaStore.store().optJSONArray("transcript") ?: return false
        for (i in 0 until tx.length()) {
            if (tx.optJSONObject(i)?.optString("text")?.contains(marker) == true) return true
        }
        return false
    }

    @JvmStatic
    fun main(args: Array<String>) {
        dir = File(args[0])
        dir.mkdirs()

        // ---------- setup: a loaded "home" store (the journal's home) ----------
        NovaStore.initForAccount(dir, "fx98home")
        NovaStore.settings().put("userName", "Diag Home")
        NovaStore.saveNow()
        check("setup: the home store is loaded and its file stands", NovaStore.currentFile()!!.isFile)

        // ---------- (a) torn-state diagnosis ----------
        run {
            val bDir = File(dir, "torn-store").apply { mkdirs() }
            val bStore = File(bDir, NovaStore.STORE_FILE)
            bStore.writeText("{ torn bytes, first write", Charsets.UTF_8)
            val writing = AtomicBoolean(true)
            val writer = Thread(Runnable {
                var n = 0
                while (writing.get()) {
                    try {
                        bStore.writeText("{" + "x".repeat(20 + (n % 400)), Charsets.UTF_8)
                    } catch (e: Exception) {
                    }
                    n++
                    try {
                        Thread.sleep(1)
                    } catch (e: InterruptedException) {
                        break
                    }
                }
            })
            writer.isDaemon = true
            writer.start()
            Thread.sleep(60)

            val session = NovaDiagnose.start(bDir, symptom("store would not parse"))
            check("vc98 diag (a): the session starts over moving bytes", session != null)
            val s = session!!
            val afterStart = sessionJson(bDir, s.id)
            check(
                "vc98 diag (a): symptom + baseline recorded at start — NO baseline snapshot (RE-PINNED 2026-11-26, owner's word \"No snapshot\": id null + the standing removal note, over moving bytes or settled), and no later section stands yet",
                afterStart.optJSONObject("symptom")?.optString("errorText") == "store would not parse" &&
                    afterStart.isNull("baselineSnapshotId") &&
                    afterStart.optString("baselineSnapshotNote").contains("removed from the loop") &&
                    s.baselineSnapshot == null && s.baselineNote.contains("removed from the loop") &&
                    !afterStart.has("rootCause") && !afterStart.has("fix")
            )
            s.recordCheapChecks(
                listOf(
                    NovaDiagnose.Check("store file parses", "the store file on disk parses as a JSON store", "does not parse", false),
                    NovaDiagnose.Check("bytes settled between reads", "two samples agree", "bytes still moving between reads", false)
                )
            )
            val afterChecks = sessionJson(bDir, s.id)
            val cc = afterChecks.optJSONArray("cheapChecks")
            check(
                "vc98 diag (a): the cheap checks land in the session JSON, in the order they were recorded",
                cc != null && cc.length() == 2 &&
                    cc.optJSONObject(0)?.optString("name") == "store file parses" &&
                    cc.optJSONObject(1)?.optString("name") == "bytes settled between reads" &&
                    !afterChecks.has("rootCause")
            )
            s.rankCauses(
                listOf(
                    NovaDiagnose.Cause("damaged-store", "Damaged store — settled bytes are corrupt", 90, 60, "the file stays unparseable across the settle double-read"),
                    NovaDiagnose.Cause("torn-write", "Torn write — read while a write was landing", 70, 95, "the settle double-read sees the bytes move"),
                    NovaDiagnose.Cause("healthy-divergent", "Healthy divergent store", 5, 80, "no repair runs")
                )
            )
            val afterRank = sessionJson(bDir, s.id)
            val rankedArr = afterRank.optJSONArray("causes")
            check(
                "vc98 diag (a): the causes are stored ranked (probability desc, then testEase desc)",
                rankedArr != null && rankedArr.length() == 3 &&
                    rankedArr.optJSONObject(0)?.optString("id") == "damaged-store" &&
                    rankedArr.optJSONObject(1)?.optString("id") == "torn-write" &&
                    (afterRank.optJSONArray("tests")?.length() ?: -1) == 0
            )
            // The settle test IS the test for both causes,
            // run one at a time while the bytes still move.
            val settledWhileMoving = NovaSelfHeal.storeUnparseableSettled(bStore)
            val tornTest = s.beginTest("torn-write")
            check("vc98 diag (a): beginTest returns a test id for the torn-write cause", tornTest != null)
            s.endTest(
                tornTest!!,
                "the bytes were still moving across the settle double-read (settled=$settledWhileMoving) — a write was in flight",
                listOf("settle probe while writing: storeUnparseableSettled=$settledWhileMoving"),
                "confirmed"
            )
            val damagedTest = s.beginTest("damaged-store")
            s.endTest(
                damagedTest!!,
                "the file does not parse but its bytes have not settled, so settled corruption is not proven",
                listOf("settle probe while writing: storeUnparseableSettled=$settledWhileMoving"),
                "ruled-out"
            )
            writing.set(false)
            writer.join(2_000)
            check(
                "vc98 diag (a): the settle-test shape holds — bytes moving read NOT settled, so torn-write is the confirmable cause",
                !settledWhileMoving
            )
            val afterTests = sessionJson(bDir, s.id)
            val testsArr = afterTests.optJSONArray("tests")
            var tornVerdict = ""
            var damagedVerdict = ""
            var deferredNotesOk = testsArr != null
            if (testsArr != null) {
                for (i in 0 until testsArr.length()) {
                    val t = testsArr.optJSONObject(i) ?: continue
                    if (t.optString("causeId") == "torn-write") tornVerdict = t.optString("verdict")
                    if (t.optString("causeId") == "damaged-store") damagedVerdict = t.optString("verdict")
                    if (!t.isNull("preSnapshotId") || t.optString("preSnapshotNote").isEmpty() ||
                        !t.isNull("postSnapshotId") || t.optString("postSnapshotNote").isEmpty()
                    ) deferredNotesOk = false
                }
            }
            check(
                "vc98 diag (a): torn-write CONFIRMED and damaged-store RULED OUT by their tests; each test's snapshot fields stand null + note (owner's 2026-11-26 removal — no test takes one)",
                tornVerdict == "confirmed" && damagedVerdict == "ruled-out" && deferredNotesOk &&
                    s.causes.first { it.id == "torn-write" }.verdict == "confirmed" &&
                    s.causes.first { it.id == "damaged-store" }.verdict == "ruled-out"
            )
            s.concludeRootCause(
                "torn-write",
                listOf(
                    "symptom: store would not parse",
                    "test: bytes moved between reads — the settle double-read never agreed",
                    "reported, not attempted"
                )
            )
            val afterRoot = sessionJson(bDir, s.id)
            check(
                "vc98 diag (a): the root cause lands — and NO fix is recorded (deferred / report-only: no fix, verify or side-effects section stands)",
                afterRoot.optJSONObject("rootCause")?.optString("causeId") == "torn-write" &&
                    afterRoot.optJSONObject("rootCause")?.optJSONArray("evidenceChain")
                        ?.optString(2) == "reported, not attempted" &&
                    !afterRoot.has("fix") && !afterRoot.has("verify") && !afterRoot.has("sideEffects") &&
                    s.patch.isEmpty() && s.fixSnapshot == null
            )
            val reportLines = s.report().lines()
            check(
                "vc98 diag (a): report() renders the chartered sections in order and its Fix line records that none was attempted",
                reportLines.size == 7 &&
                    reportLines[0].startsWith("Diagnosis: store would not parse (management pass: store repair)") &&
                    reportLines[1].startsWith("Causes, ranked:") &&
                    reportLines[2].startsWith("Tests:") &&
                    reportLines[3].startsWith("Root cause: Torn write") &&
                    reportLines[4] == "Fix: none recorded" &&
                    reportLines[5].startsWith("Verified: not verified yet") &&
                    reportLines[6].startsWith("Side effects: none seen")
            )
            check(
                "vc98 diag (a): the session's steps are journalled (kind diagnosis: start, cheap-checks, root-cause)",
                journalHas("diagnosis", "start", s.id) &&
                    journalHas("diagnosis", "cheap-checks", s.id) &&
                    journalHas("diagnosis", "root-cause", s.id)
            )
        }

        // ---------- (b) false-cause diagnosis ----------
        run {
            val cDir = File(dir, "falsecause-store").apply { mkdirs() }
            val cStore = File(cDir, NovaStore.STORE_FILE)
            cStore.writeText(storeBody("Divergent Dan", "divergent memory"), Charsets.UTF_8)
            val bytesBefore = cStore.readBytes()

            val session = NovaDiagnose.start(cDir, symptom("the store file no longer matches its manifest checksum"))
            check("vc98 diag (b): the session starts over the healthy divergent store", session != null)
            val s = session!!
            check(
                "vc98 diag (b): NO baseline snapshot over the settled healthy store either (RE-PINNED 2026-11-26, owner's word \"No snapshot\": null id + the standing note, and the store holds no snapshot)",
                s.baselineSnapshot == null &&
                    s.baselineNote == NovaDiagnose.NO_SNAPSHOT_NOTE &&
                    NovaSnapshots.list(cDir).isEmpty()
            )
            s.recordCheapChecks(
                listOf(
                    NovaDiagnose.Check("store file parses", "the store file on disk parses as a JSON store", "parses", true),
                    NovaDiagnose.Check("store disk healthy", "parses and settings pass integrity", "healthy on disk", true),
                    NovaDiagnose.Check("vc96 restore warrant", "warrant stays false for a healthy file", "false", true)
                )
            )
            // Damaged-store ranked FIRST, on purpose.
            s.rankCauses(
                listOf(
                    NovaDiagnose.Cause("damaged-store", "Damaged store — settled bytes are corrupt", 90, 60, "the file stays unparseable across the settle double-read and the warrant is true"),
                    NovaDiagnose.Cause("healthy-divergent", "Healthy divergent store — diverged but good, newer state", 85, 80, "NO repair — the file parses and passes integrity and the warrant stays false"),
                    NovaDiagnose.Cause("torn-write", "Torn write — read while a write was landing", 15, 95, "the settle double-read sees the bytes move")
                )
            )
            check(
                "vc98 diag (b): damaged-store stands ranked FIRST, as staged",
                s.causes.firstOrNull()?.id == "damaged-store"
            )
            val parses = try {
                JSONObject(cStore.readText(Charsets.UTF_8)); true
            } catch (e: Exception) {
                false
            }
            val damagedTest = s.beginTest("damaged-store")
            s.endTest(
                damagedTest!!,
                "the store file parses at test time, so the settled bytes are not corrupt",
                listOf("parse probe: parses=$parses"),
                "ruled-out"
            )
            val healthyTest = s.beginTest("healthy-divergent")
            s.endTest(
                healthyTest!!,
                "the file parses and passes integrity and the vc96 restore warrant is false — this divergence is healthy, newer state",
                listOf("parse probe: parses=$parses; warrant=false"),
                "confirmed"
            )
            s.concludeRootCause(
                "healthy-divergent",
                listOf(
                    "symptom: the store file no longer matches its manifest checksum",
                    "test: the store parses — damaged store ruled out",
                    "test: parses + integrity + warrant false — healthy divergent confirmed",
                    "reported, not attempted"
                )
            )
            val after = sessionJson(cDir, s.id)
            check(
                "vc98 diag (b): the first-ranked cause (damaged store) is RULED OUT by its test and healthy-divergent is CONFIRMED; the tests took NO snapshots (owner's 2026-11-26 removal — null pre/post ids + the standing note)",
                s.causes.first { it.id == "damaged-store" }.verdict == "ruled-out" &&
                    s.causes.first { it.id == "healthy-divergent" }.verdict == "confirmed" &&
                    s.tests.all {
                        it.preSnapshotId == null && it.postSnapshotId == null &&
                            it.preSnapshotNote == NovaDiagnose.NO_SNAPSHOT_NOTE
                    } &&
                    after.optJSONObject("rootCause")?.optString("causeId") == "healthy-divergent"
            )
            check(
                "vc98 diag (b): NO repair ran — no fix section stands, and the store file is byte-identical at the end",
                !after.has("fix") && cStore.readBytes().contentEquals(bytesBefore)
            )
            val lines = s.report().lines()
            check(
                "vc98 diag (b): report() section order, asserted section by section (Diagnosis / Causes ranked with damaged first + ruled-out / Tests / Root cause healthy-divergent / Fix none / Verified / Side effects)",
                lines.size == 7 &&
                    lines[0].startsWith("Diagnosis: the store file no longer matches its manifest checksum") &&
                    lines[1].startsWith("Causes, ranked: 1. Damaged store") &&
                    lines[1].contains("ruled-out") &&
                    lines[1].contains("2. Healthy divergent store") && lines[1].contains("confirmed") &&
                    lines[2].startsWith("Tests:") && lines[2].contains("the store file parses at test time") &&
                    lines[3].startsWith("Root cause: Healthy divergent store") &&
                    lines[4] == "Fix: none recorded" &&
                    lines[5].startsWith("Verified: not verified yet") &&
                    lines[6] == "Side effects: none seen"
            )
        }

        // ---------- (b2) pass-level: a purely healthy-divergent store starts NO session ----------
        run {
            val id = newAccount("Case B2", "b2@example.com", "fx98b2")
            val file = NovaStore.accountFile(dir, id)
            file.parentFile?.mkdirs()
            val partition = file.parentFile!!
            val heal = File(partition, "selfheal").apply { mkdirs() }
            val oldBody = JSONObject()
                .put("settings", JSONObject().put("userName", "B2 Old").put("novaName", "Nova"))
                .put("memories", JSONArray()).put("transcript", JSONArray())
                .put("goals", JSONArray()).put("ideas", JSONArray()).put("journal", JSONArray())
            val newBody = JSONObject()
                .put("settings", JSONObject().put("userName", "B2 Divergent").put("novaName", "Nova"))
                .put("memories", JSONArray().put(JSONObject().put("text", "divergent memory b2")))
                .put(
                    "transcript",
                    JSONArray().put(JSONObject().put("role", "user").put("text", "VC98-B2-MARKER"))
                )
                .put("goals", JSONArray()).put("ideas", JSONArray()).put("journal", JSONArray())
            file.writeText(newBody.toString(), Charsets.UTF_8)
            val snaps = File(partition, "snapshots").apply { mkdirs() }
            val snap = File(snaps, "1700000011000.json")
            snap.writeText(oldBody.toString(), Charsets.UTF_8)
            NovaRecovery.registerSnapshotChecksums(heal, snaps)
            NovaRecovery.writeManifest(
                heal,
                JSONObject().put(
                    "files",
                    JSONObject().put(
                        NovaStore.STORE_FILE,
                        JSONObject()
                            .put("sha256", NovaRecovery.sha256Hex(oldBody.toString().toByteArray(Charsets.UTF_8)))
                            .put("bytes", oldBody.toString().length)
                    )
                )
            )
            NovaStore.switchToAccount(dir, id)
            val loop = NovaSelfHeal.runManagementPass(dir, selfTestSeam = HostSeam(dir))
            val diagDir = NovaDiagnose.diagnosesDir(partition)
            check(
                "vc98 diag (b2): the pass over a purely healthy-divergent store starts NO session (no diagnoses dir entries) — the no-noise rule",
                !diagDir.isDirectory || (diagDir.listFiles()?.isEmpty() != false)
            )
            check(
                "vc98 diag (b2): the pass diagnoses nothing, repairs nothing, and appends no session report",
                (loop.optJSONArray("diagnosed")?.length() ?: 0) == 0 &&
                    (loop.optJSONArray("repaired")?.length() ?: 0) == 0 &&
                    !loop.optString("report", "").contains("Diagnosis:")
            )
            check(
                "vc98 diag (b2): the divergent payload stands after the pass",
                NovaStore.settings().optString("userName") == "B2 Divergent" &&
                    file.readText(Charsets.UTF_8).contains("VC98-B2-MARKER")
            )
        }

        // ---------- (c) real repair through runManagementPass ----------
        run {
            // Stage live with a verified backup (the Vc96
            // stageLiveWithBackup shape).
            val id = newAccount("Case C", "c98@example.com", "fx98c")
            NovaStore.switchToAccount(dir, id)
            NovaStore.settings().put("userName", "Vc98 Backup")
            NovaStore.store().optJSONArray("memories")
                ?.put(JSONObject().put("text", "baseline memory case c"))
            NovaStore.saveNow()
            check("vc98 diag (c) setup: explicit snapshot lands (the verified backup)", NovaStore.snapshotBackupNow())
            NovaSelfHeal.refreshRecoveryManifest(dir)
            val partition = NovaStore.currentFile()!!.parentFile!!
            val heal = NovaSelfHeal.healDir(dir)

            // Destroy the on-disk settings leg (the Vc96
            // settings-lost staging, drain-and-repin).
            val marker = "VC98-C-MARKER keep me"
            val staged = JSONObject(NovaStore.exportStateJson())
            staged.remove("settings")
            val tx = staged.optJSONArray("transcript")
                ?: JSONArray().also { staged.put("transcript", it) }
            tx.put(JSONObject().put("role", "user").put("text", marker))
            NovaStore.switchToAccount(dir, scratch())
            NovaStore.accountFile(dir, id).writeText(staged.toString(), Charsets.UTF_8)
            NovaStore.switchToAccount(dir, id)
            NovaLoginLogic.signIn(NovaAccounts.reg(), id)
            NovaStore.accountFile(dir, id).writeText(staged.toString(), Charsets.UTF_8)
            Thread.sleep(900)
            // Save-thread hold (the Vc96 case4 mechanism, W12,
            // transferred at integration — staging only, no
            // expectation changed): the final staged write and
            // the whole pass run inside synchronized(NovaStore)
            // — saveNow is @Synchronized on NovaStore, so the
            // 400 ms save ticks park on the monitor until the
            // pass returns while the pass's own saves re-enter
            // freely. Without the hold, a tick rewrites the
            // in-memory root over the staged damage during the
            // session's settle waits and the repair leg meets a
            // healthy file (the baseline flake W12 recorded
            // against this staging).
            var preFixBytes = ByteArray(0)
            var newestVerifiedStem: String? = null
            lateinit var loop: JSONObject
            synchronized(NovaStore) {
                NovaStore.accountFile(dir, id).writeText(staged.toString(), Charsets.UTF_8)
                val storeFile = NovaStore.currentFile()!!
                preFixBytes = storeFile.readBytes()
                val stagedDisk = try {
                    JSONObject(String(preFixBytes, Charsets.UTF_8))
                } catch (e: Exception) {
                    null
                }
                check(
                    "vc98 diag (c) staging: the on-disk store is damaged + settled (parses, settings leg gone, bytes stable across reads) and vc96's whole-store warrant correctly stays false — the approved repair is the settings-only route",
                    stagedDisk != null && NovaRecovery.settingsLost(stagedDisk) &&
                        storeFile.readBytes().contentEquals(preFixBytes) &&
                        !NovaSelfHeal.storeRestoreWarranted(storeFile) &&
                        NovaRecovery.newestVerifiedSnapshot(heal, File(partition, "snapshots")).file != null
                )
                // The source snapshot ids W8's patch will name,
                // computed BEFORE the pass (the pass's own repair
                // saves can register newer snapshots afterwards —
                // the patch names the newest verified at diagnosis
                // time, which is this set).
                newestVerifiedStem = File(partition, "snapshots").listFiles()
                    ?.filter { it.isFile && it.name.endsWith(".json") && NovaRecovery.snapshotVerifies(heal, it) }
                    ?.maxByOrNull { it.name }?.name?.removeSuffix(".json")
                loop = NovaSelfHeal.runManagementPass(dir, selfTestSeam = HostSeam(dir))
            }
            val repairedText = (0 until (loop.optJSONArray("repaired")?.length() ?: 0))
                .joinToString(" ") { loop.optJSONArray("repaired")!!.optString(it) }
            check(
                "vc98 diag (c): the pass repairs through the approved settings-only procedure and the marker + backup settings stand",
                repairedText.contains(NovaRecovery.PROC_REPAIR_RECOVERABLE_DATA) &&
                    !repairedText.contains("restore-from-verified-backup") &&
                    transcriptHas(marker) &&
                    NovaStore.settings().optString("userName") == "Vc98 Backup" &&
                    loop.optBoolean("selfTestPassed", false)
            )

            // The session the pass opened, on disk.
            val diagFiles = NovaDiagnose.diagnosesDir(partition).listFiles()
                ?.filter { it.isFile && it.name.endsWith(".json") } ?: emptyList()
            check("vc98 diag (c): exactly one diagnosis session stands for the pass", diagFiles.size == 1)
            val sessionId = diagFiles.firstOrNull()?.name?.removeSuffix(".json") ?: ""
            val rec = if (sessionId.isNotEmpty()) sessionJson(partition, sessionId) else JSONObject()
            val fix = rec.optJSONObject("fix")
            val patch = fix?.optString("patch") ?: ""
            // Gate-expectation correction (coordinator,
            // pre-freeze; reason in FENCE-RECORD-VC98): the
            // patch-procedure expectation below names
            // PROC_REPAIR_RECOVERABLE_DATA — the branch the
            // repair actually runs for this settings-lost
            // shape — not the restore literal this fixture
            // first pinned. W12's chartered root fix made the
            // session's patch text name the branch the
            // diagnosed state selects (the coding loop's patch
            // form: the patch records the fix that will be
            // attempted); the old literal and Vc96 case2's
            // negative pin were mutually contradictory over
            // the same pass shape. The assertion's intent —
            // the patch names, verbatim, the procedure the
            // pass runs — stands at the corrected value.
            check(
                "vc98 diag (c): the session's fix section holds the patch text verbatim — procedure + keys + source snapshot ids (W8 patch form)",
                fix != null && patch.contains("patch (reviewable, smallest fix") &&
                    patch.contains("procedure: MANIFEST_MISMATCH via " + NovaRecovery.PROC_REPAIR_RECOVERABLE_DATA) &&
                    patch.contains("keys set:") && patch.contains(NovaStore.STORE_FILE) &&
                    patch.contains("concluded root cause: settings-leg") &&
                    newestVerifiedStem != null &&
                    patch.contains("newest checksum-verified snapshot $newestVerifiedStem") &&
                    patch.contains("newest checksum-verified snapshot whose own settings are clean $newestVerifiedStem")
            )
            val loaded = if (sessionId.isNotEmpty()) NovaDiagnose.load(partition, sessionId) else null
            check(
                "vc98 diag (c): load() round-trips the session — root cause settings-leg, patch verbatim, and NO fix snapshot id (RE-PINNED 2026-11-26, owner's word \"No snapshot\")",
                loaded != null && loaded.rootCause == "settings-leg" &&
                    loaded.patch == patch && loaded.fixSnapshot == null &&
                    rec.optJSONObject("rootCause")?.optString("causeId") == "settings-leg"
            )
            check(
                "vc98 diag (c): NO fix snapshot stands (owner's 2026-11-26 removal) — the fix section's snapshotId is null with the standing note, and no diagnosis snapshot was created for the session; the patch text is the change record",
                fix != null && fix.isNull("snapshotId") &&
                    fix.optString("snapshotNote") == NovaDiagnose.NO_SNAPSHOT_NOTE &&
                    NovaSnapshots.list(partition).none { it.name.startsWith("diagnosis-") }
            )
            val verify = rec.optJSONObject("verify")
            val checkedArr = verify?.optJSONArray("checked")
            val unverifiedArr = verify?.optJSONArray("unverified")
            check(
                "vc98 diag (c): verify lists what was checked (the four post-repair store probes) + the named unverified, exactly as chartered",
                checkedArr != null && checkedArr.length() == 4 &&
                    checkedArr.optString(0).startsWith("store file parses after the repair phase") &&
                    unverifiedArr != null && unverifiedArr.length() == 2 &&
                    unverifiedArr.optString(0) == "her face and chat surfaces" &&
                    unverifiedArr.optString(1) == "device-only state"
            )
            val diffArr = rec.optJSONObject("sideEffects")?.optJSONArray("diff")
            val diffLines = (0 until (diffArr?.length() ?: 0)).map { diffArr!!.optString(it) }
            check(
                "vc98 diag (c): the side-effect diff names the changed settings keys (settings.<key> changed — settings.userName among them)",
                diffLines.isNotEmpty() &&
                    diffLines.all { it.startsWith("settings.") && it.endsWith(" changed") } &&
                    diffLines.contains("settings.userName changed")
            )
            check(
                "vc98 diag (c): session.report() is appended to the pass's report (the pass report ends with the session's own report, patch included verbatim)",
                loaded != null && loop.optString("report", "").contains(loaded.report()) &&
                    loop.optString("report", "").contains("patch: $patch")
            )

            // ---------- iterate(): the follow-up session links back, history untouched ----------
            val oldBytes = NovaDiagnose.sessionFile(partition, sessionId)!!.readBytes()
            val followUp = loaded?.let {
                NovaDiagnose.iterate(partition, it, symptom("follow-up: re-check the repaired store"))
            }
            check(
                "vc98 diag (c): iterate() starts a follow-up session linked by previousId, recorded in its JSON",
                followUp != null && followUp.id != sessionId && followUp.previousId == sessionId &&
                    sessionJson(partition, followUp.id).optString("previousId") == sessionId
            )
            check(
                "vc98 diag (c): iterate() leaves the old record byte-untouched (history stands)",
                NovaDiagnose.sessionFile(partition, sessionId)!!.readBytes().contentEquals(oldBytes)
            )
        }

        println("VC98-DIAGNOSE: $checks checks, $failures failures")
        if (failures > 0) {
            println("VC98-DIAGNOSE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC98-DIAGNOSE: ALL PASS")
    }
}
