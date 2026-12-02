package com.nova.agent

import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import org.json.JSONArray
import org.json.JSONObject

/**
 * Vc96SelfHealFixture — host proof for vc96 Defect C
 * (workers/C-VERDICT.md, the code verdict on the owner's
 * 09:14 restore-style heal report under shipped v15.5.7):
 * a valid, loadable store file that failed only the
 * settings leg of the disk-health test could be restored
 * over by the management pass (unconditionally) and by
 * the background pass (bare root), a rewrite-from-memory
 * could be REPORTED as a restore, a file caught
 * mid-receiver-write could be restored over, and the
 * Defect 2 ledger re-posted standing defects on every
 * in-process activity recreate because installReporter
 * reset it on every NovaSelfHeal.start() call.
 *
 * The cases drive the landed fix's own seams — the shared
 * restore predicate (NovaSelfHeal.storeRestoreWarranted),
 * the extracted management repair
 * (NovaSelfHeal.managementStoreRepair + RepairOutcome),
 * the torn-read settle check (unparseableSettled /
 * storeUnparseableSettled) and the once-per-process
 * reporter install — over temp partitions staged in the
 * Vc94Defect3Fixture idiom (real NovaSelfHeal /
 * NovaRecovery / NovaSelfWatch seams, per-case accounts,
 * journal + pass-result + report-queue assertions).
 * Verdict cases 2, 3 and 6 FAIL against the shipped
 * v15.5.7 code (the reproduction); all pass post-fix.
 *
 *  1. HEALTHY DIVERGENCE, BOTH PASSES: a store file that
 *     parses + passes settings integrity with a stale
 *     manifest checksum and a verified backup standing is
 *     re-baselined only — zero restores, the divergent
 *     payload stands, no restore label in the management
 *     result. (Passes pre-fix — the regression negative.)
 *  2. THE REPRODUCTION: a parseable store file whose
 *     on-disk settings object was removed, the live root
 *     non-bare, a marker transcript entry in the file, a
 *     verified backup present. The management repair is
 *     settings-only (SETTINGS_REPAIRED, driven directly
 *     AND through runManagementPass), the marker survives,
 *     the report never claims
 *     "MANIFEST_MISMATCH via restore-from-verified-backup";
 *     the background pass on the same staging journals
 *     drift only.
 *  3. OUTCOME LABELLING: managementStoreRepair driven
 *     directly — healthy again → REWROTE_FROM_MEMORY;
 *     settings-lost / non-bare → SETTINGS_REPAIRED;
 *     settled unparseable → RESTORED.
 *  4. GENUINELY UNPARSEABLE + VERIFIED BACKUP: the
 *     approved restore still lands in both passes and
 *     the management report names it (guard against
 *     over-correction by the shared predicate).
 *  5. TORN READ: the pure settle seam (moving bytes →
 *     not settled; two agreeing unparseable samples →
 *     settled; parses by the second read → not settled),
 *     plus the live leg — a store file being actively
 *     rewritten by a helper thread (the sister-process
 *     receivers' non-atomic write shape) reads unsettled
 *     and the background pass defers its restore.
 *  6. LEDGER RE-POST (Q3 REPRODUCTION): one standing
 *     overlay defect posts exactly once; a second
 *     NovaSelfHeal.start() (activity-recreate simulation)
 *     does not reset the telling — the identical snapshot
 *     posts nothing, a count-only change posts nothing,
 *     clearing posts exactly one cleared line, returning
 *     posts exactly once more.
 *  7. NON-STORE COVERED FILE: a second covered file's
 *     divergence restores nothing in either pass; the
 *     background pass reports it unrepairable; the
 *     management pass goes ask-first and takes no action.
 *
 * Staging compromises, named rather than faked:
 *  - Case 1's "file bytes unchanged" is asserted as
 *    payload survival (the divergent settings value and
 *    marker stand in memory and on disk, no restore
 *    stage fired): the journal lives in the store root,
 *    so a heal pass legitimately appends journal entries
 *    that a later save persists — literal byte equality
 *    across a pass is not a property this system offers,
 *    and no existing fixture asserts it either.
 *  - Case 3's REWROTE_FROM_MEMORY report composition
 *    cannot be staged live through runManagementPass:
 *    the health flip it names happens BETWEEN the pass's
 *    diagnose and repair loops, and no seam interposes
 *    there (a file healthy at diagnose time is
 *    re-baselined and never diagnosed; a thread racing
 *    the loops would be nondeterministic). The outcome
 *    itself is driven live through the exact seam the
 *    pass calls, and the pass's composition from that
 *    outcome is pinned at source. The SETTINGS_REPAIRED
 *    composition IS proven live, in case 2's pass.
 *  - Case 4's background restore lands through
 *    checkStore's store-rollback (bare root + last good
 *    save): checkStore is the background pass's first
 *    responder for an unparseable file — a non-bare root
 *    is rewritten from memory there and never reaches
 *    the manifest branch — so the bare-root staging is
 *    the honest background shape (the SelfHealFixture
 *    precedent). The manifest-branch restore on
 *    unparseable bytes is proven through the management
 *    pass here and the direct seam in case 3.
 *  - Case 5's live leg stages a pre-processed quarantine
 *    aside (the partition's heal state.json, in its
 *    production shape) so checkStore — whose
 *    damage-after-load branch fires only when no
 *    quarantine aside exists — leaves the torn file to
 *    the manifest leg under test. Its post-stop settled
 *    check reads standing torn bytes from a probe file
 *    no machinery owns: the live process's own save
 *    traffic can land a valid save on the store file
 *    inside the seam's settle window (in production
 *    that traffic is why the guard defers — the safe
 *    direction), so the store file is not a controlled
 *    input for the seam's contract; the not-rolled-back
 *    check runs on the as-stopped store bytes first.
 *  - Case 6 primes NovaSelfHeal.start() once BEFORE the
 *    fake reporter is installed: the first start in a
 *    process legitimately installs the production
 *    reporter once (and resets the then-empty ledger);
 *    the recreate under test is the SECOND call, which
 *    post-fix must neither reinstall nor reset. The
 *    reporter-identity pin makes the pre-fix failure
 *    legible (pre-fix the second start replaces the fake
 *    AND wipes the ledger).
 *
 * Usage: Vc96SelfHealFixture <tempdir> <treeRoot>
 */
object Vc96SelfHealFixture {
    private var failures = 0

    private var dir: File = File(".")
    private var root: File = File(".")
    private var scratchId: String = ""

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun journalHas(stage: String, needle: String): Boolean {
        val entries = NovaJournal.entries()
        for (i in 0 until entries.length()) {
            val e = entries.optJSONObject(i) ?: continue
            if (e.optString("kind") == "selfheal" && e.optString("stage") == stage &&
                e.optString("text").contains(needle)
            ) return true
        }
        return false
    }

    private fun stagesOf(rep: JSONObject): Set<String> {
        val out = mutableSetOf<String>()
        val arr = rep.optJSONArray("actions") ?: return out
        for (i in 0 until arr.length()) {
            arr.optJSONObject(i)?.optString("stage")?.let { out.add(it) }
        }
        return out
    }

    private fun diagnosedText(loop: JSONObject): String {
        val arr = loop.optJSONArray("diagnosed") ?: return ""
        return (0 until arr.length()).joinToString(" ") { arr.optString(it) }
    }

    private fun repairedText(loop: JSONObject): String {
        val arr = loop.optJSONArray("repaired") ?: return ""
        return (0 until arr.length()).joinToString(" ") { arr.optString(it) }
    }

    private fun needsAttentionText(loop: JSONObject): String {
        val arr = loop.optJSONArray("needsAttention") ?: return ""
        return (0 until arr.length()).joinToString(" ") { arr.optString(it) }
    }

    private fun transcriptHas(marker: String): Boolean {
        val tx = NovaStore.store().optJSONArray("transcript") ?: return false
        for (i in 0 until tx.length()) {
            if (tx.optJSONObject(i)?.optString("text")?.contains(marker) == true) return true
        }
        return false
    }

    private fun memoriesHas(text: String): Boolean {
        val mems = NovaStore.store().optJSONArray("memories") ?: return false
        for (i in 0 until mems.length()) {
            if (mems.optJSONObject(i)?.optString("text")?.contains(text) == true) return true
        }
        return false
    }

    /** The Vc92/Vc94 host seam: real store/manifest probes,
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

    private class FakeReporter : NovaSelfWatch.Reporter {
        val healedLines = mutableListOf<String>()
        val defectLines = mutableListOf<String>()
        override fun healed(text: String) { healedLines.add(text) }
        override fun defect(text: String) { defectLines.add(text) }
    }

    private class FakeSteps : NovaSelfWatch.StepsSeam {
        val settleCalls = mutableListOf<List<String>>()
        var drainCalls = 0
        override fun settleRunningSteps(ids: List<String>): List<String> {
            settleCalls.add(ids)
            return ids
        }
        override fun drainStaleEpisodes(): Boolean {
            drainCalls++
            return true
        }
    }

    private fun newAccount(tag: String, email: String, salt: String): String {
        val reg = NovaAccounts.reg()
        val acct = NovaLoginLogic.createAccount(
            reg, tag, email, "1234", 0, false, 1700000005000L, salt
        )!!
        NovaLoginLogic.signIn(reg, acct.optString("id"))
        return acct.optString("id")
    }

    /** A throwaway account the settings-lost staging
     *  switches through, so the switch-back's save of the
     *  outgoing account can never overwrite the staged
     *  on-disk bytes (the Vc94Defect3Fixture staging
     *  discipline: the staged file is written while a
     *  DIFFERENT account is loaded, then loaded by
     *  switching to it — a load never saves). */
    private fun scratch(): String {
        if (scratchId.isEmpty()) {
            scratchId = newAccount("Scratch Sam", "sam96@example.com", "fx96scratch")
        }
        return scratchId
    }

    /** A live account carrying data, a landed explicit
     *  snapshot and a refreshed recovery manifest — the
     *  verified backup every restore case stands on. */
    private fun stageLiveWithBackup(
        tag: String, email: String, salt: String, userName: String, memoryText: String
    ): String {
        val id = newAccount(tag, email, salt)
        NovaStore.switchToAccount(dir, id)
        NovaStore.settings().put("userName", userName)
        NovaStore.store().optJSONArray("memories")
            ?.put(JSONObject().put("text", memoryText))
        NovaStore.saveNow()
        check("setup $tag: explicit snapshot lands (the verified backup)", NovaStore.snapshotBackupNow())
        NovaSelfHeal.refreshRecoveryManifest(dir)
        return id
    }

    /** The verdict's Q1a staging (the Vc94 case-C pattern,
     *  extended): the account first stands live with a
     *  verified backup; its on-disk body is then rewritten
     *  — while a scratch account is loaded, so no save can
     *  clobber it — with the settings object REMOVED and a
     *  marker transcript entry added; switching back loads
     *  that body (transcript + memories non-bare, marker in
     *  memory and on disk) while the disk bytes stay
     *  settings-lost and the manifest stays stale. */
    private fun stageSettingsLost(
        tag: String, email: String, salt: String, userName: String, marker: String
    ): String {
        val id = stageLiveWithBackup(tag, email, salt, userName, "baseline memory $tag")
        val staged = JSONObject(NovaStore.exportStateJson())
        staged.remove("settings")
        val tx = staged.optJSONArray("transcript")
            ?: JSONArray().also { staged.put("transcript", it) }
        tx.put(JSONObject().put("role", "user").put("text", marker))
        NovaStore.switchToAccount(dir, scratch())
        NovaStore.accountFile(dir, id).writeText(staged.toString(), Charsets.UTF_8)
        NovaStore.switchToAccount(dir, id)
        NovaLoginLogic.signIn(NovaAccounts.reg(), id)
        // Re-pin the staged bytes: the store's async save
        // thread (woken by an earlier case's journal writes)
        // could otherwise land the loaded root — settings
        // defaults and all — over the staged file in the
        // window between the load and the pass under test.
        // The re-pinned bytes are the exact body the load
        // just read, so memory and disk stay consistent.
        NovaStore.accountFile(dir, id).writeText(staged.toString(), Charsets.UTF_8)
        // Drain the save thread, then pin a final time
        // (2026-11-19, battery-hardening): the save thread
        // ticks every 400 ms while its dirty flag stands,
        // and the sign-in above sets it — one tick landing
        // after the re-pin writes the healthy loaded root
        // over the staged bytes, and the pass under test
        // then honestly sees a healthy file and repairs
        // nothing (seen 1-in-6 standalone). 900 ms spans
        // two ticks; the final pin lands after the flush,
        // and nothing sets the flag again before the pass.
        Thread.sleep(900)
        NovaStore.accountFile(dir, id).writeText(staged.toString(), Charsets.UTF_8)
        return id
    }

    /** The preconditions every settings-lost case stands
     *  on, asserted at the staging itself: the disk file
     *  parses but fails the settings leg, the live root is
     *  non-bare, the shared predicate does NOT warrant a
     *  whole-store restore, the marker is on disk and a
     *  verified backup stands. */
    private fun checkSettingsLostStaging(label: String, marker: String) {
        val f = NovaStore.currentFile()!!
        val disk = try {
            JSONObject(f.readText(Charsets.UTF_8))
        } catch (e: Exception) {
            null
        }
        check(
            "$label staging: the on-disk store parses but its settings object is gone",
            disk != null && NovaRecovery.settingsLost(disk)
        )
        check(
            "$label staging: the live root is non-bare and the shared predicate does NOT warrant a restore",
            !NovaSelfHeal.storeRootBare() && !NovaSelfHeal.storeRestoreWarranted(f)
        )
        check(
            "$label staging: the marker entry is in the on-disk file and a verified backup stands",
            f.readText(Charsets.UTF_8).contains(marker) &&
                NovaRecovery.newestVerifiedSnapshot(
                    NovaSelfHeal.healDir(dir), File(f.parentFile, "snapshots")
                ).file != null
        )
    }

    /** The Vc94 case-C staging: the live file holds the
     *  NEWER healthy body (settings intact, divergent
     *  values, a marker entry); the manifest still records
     *  the older body; a checksum-registered snapshot of
     *  the older body stands as the verified backup. */
    private fun stageHealthyDivergent(
        tag: String, email: String, salt: String,
        oldName: String, newName: String, marker: String
    ): String {
        val id = newAccount(tag, email, salt)
        val file = NovaStore.accountFile(dir, id)
        file.parentFile?.mkdirs()
        val partition = file.parentFile!!
        val heal = File(partition, "selfheal").apply { mkdirs() }
        val oldBody = JSONObject()
            .put("settings", JSONObject().put("userName", oldName).put("novaName", "Nova"))
            .put("memories", JSONArray()).put("transcript", JSONArray())
            .put("goals", JSONArray()).put("ideas", JSONArray()).put("journal", JSONArray())
        val newBody = JSONObject()
            .put(
                "settings", JSONObject().put("userName", newName).put("novaName", "Nova")
            )
            .put("memories", JSONArray().put(JSONObject().put("text", "divergent memory $tag")))
            .put(
                "transcript",
                JSONArray().put(JSONObject().put("role", "user").put("text", marker))
            )
            .put("goals", JSONArray()).put("ideas", JSONArray()).put("journal", JSONArray())
        file.writeText(newBody.toString(), Charsets.UTF_8)
        val snaps = File(partition, "snapshots").apply { mkdirs() }
        val snap = File(snaps, "1700000009000.json")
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
        check(
            "$tag staging: the manifest disagrees with the healthy live file and the backup verifies",
            NovaRecovery.verifyManifest(partition, NovaRecovery.readManifest(heal)!!)
                .any { it.relPath == NovaStore.STORE_FILE } &&
                NovaRecovery.snapshotVerifies(heal, snap)
        )
        return id
    }

    @JvmStatic
    fun main(args: Array<String>) {
        dir = File(args[0])
        dir.mkdirs()
        root = File(args[1])

        // ---------- 1. healthy divergence, both passes ----------
        run {
            stageHealthyDivergent(
                "Case1 Bg", "c1bg@example.com", "fx96c1bg",
                "C1 Old", "C1 Divergent", "VC96-C1-MARKER"
            )
            val f = NovaStore.currentFile()!!
            val rep = NovaSelfHeal.runChecks(dir)
            check(
                "case1 bg: healthy divergence is re-baselined only — no restore, no rollback",
                "manifest-rebaseline" in stagesOf(rep) &&
                    "manifest-restore" !in stagesOf(rep) && "store-rollback" !in stagesOf(rep)
            )
            check(
                "case1 bg: the divergent payload stands — divergent settings + marker intact in memory and on disk",
                NovaStore.settings().optString("userName") == "C1 Divergent" &&
                    transcriptHas("VC96-C1-MARKER") &&
                    f.readText(Charsets.UTF_8).contains("VC96-C1-MARKER") &&
                    f.readText(Charsets.UTF_8).contains("C1 Divergent")
            )
        }
        run {
            stageHealthyDivergent(
                "Case1 Mgmt", "c1mgmt@example.com", "fx96c1mgmt",
                "C1M Old", "C1M Divergent", "VC96-C1M-MARKER"
            )
            val f = NovaStore.currentFile()!!
            val loop = NovaSelfHeal.runManagementPass(dir, selfTestSeam = HostSeam(dir))
            check(
                "case1 mgmt: the healthy divergent store is never diagnosed as damage",
                (loop.optJSONArray("diagnosed")?.length() ?: 0) == 0
            )
            check(
                "case1 mgmt: nothing is repaired and no restore label appears anywhere in the result",
                (loop.optJSONArray("repaired")?.length() ?: 0) == 0 &&
                    !loop.toString().contains("restore-from-verified-backup")
            )
            check(
                "case1 mgmt: the divergent payload stands after the management pass",
                NovaStore.settings().optString("userName") == "C1M Divergent" &&
                    f.readText(Charsets.UTF_8).contains("VC96-C1M-MARKER")
            )
        }

        // ---------- 2. THE reproduction: settings-lost, non-bare ----------
        run {
            val marker = "VC96-C2BG-MARKER keep me byte for byte"
            stageSettingsLost("Case2 Bg", "c2bg@example.com", "fx96c2bg", "C2 Bg Backup", marker)
            checkSettingsLostStaging("case2 bg", marker)
            val rep = NovaSelfHeal.runChecks(dir)
            check(
                "case2 bg: the background pass journals drift only — no restore, no rollback, no settings action",
                journalHas("manifest-drift", "live data intact") &&
                    "manifest-restore" !in stagesOf(rep) && "store-rollback" !in stagesOf(rep) &&
                    "settings-restore" !in stagesOf(rep)
            )
            check(
                "case2 bg: the marker survives the background pass in memory and on disk",
                transcriptHas(marker) &&
                    NovaStore.currentFile()!!.readText(Charsets.UTF_8).contains(marker)
            )
        }
        run {
            val marker = "VC96-C2D-MARKER keep me byte for byte"
            stageSettingsLost("Case2 Direct", "c2d@example.com", "fx96c2direct", "C2 Direct Backup", marker)
            checkSettingsLostStaging("case2 direct", marker)
            val outcome = NovaSelfHeal.managementStoreRepair(dir)
            check(
                "case2 direct: managementStoreRepair returns SETTINGS_REPAIRED (never a whole-store restore)",
                outcome == NovaSelfHeal.RepairOutcome.SETTINGS_REPAIRED
            )
            val diskAfter = try {
                JSONObject(NovaStore.currentFile()!!.readText(Charsets.UTF_8))
            } catch (e: Exception) {
                null
            }
            check(
                "case2 direct: the marker survives byte-for-byte and the settings are back from the verified backup",
                NovaStore.currentFile()!!.readText(Charsets.UTF_8).contains(marker) &&
                    transcriptHas(marker) && diskAfter != null &&
                    !NovaRecovery.settingsLost(diskAfter) &&
                    diskAfter.optJSONObject("settings")?.optString("userName") == "C2 Direct Backup"
            )
        }
        run {
            val marker = "VC96-C2P-MARKER keep me byte for byte"
            stageSettingsLost("Case2 Pass", "c2p@example.com", "fx96c2pass", "C2 Pass Backup", marker)
            checkSettingsLostStaging("case2 pass", marker)
            // The case-4 lock hold, for the same race: the
            // staging's drain-and-repin ends before the pass,
            // but the pass's own diagnosis session journals
            // (saveSoon) at every step, and one save-thread
            // tick landing before the repair leg rewrites the
            // staged settings-lost bytes with the healthy
            // loaded root — the repair then honestly lands as
            // a rewrite-from-memory and the settings-only
            // entry below flakes (seen ~1-in-2 standalone).
            // Holding the store's own lock across the pass
            // parks that tick until the repair has read the
            // staged bytes; see the case-4 staging note.
            val loop = synchronized(NovaStore) {
                NovaSelfHeal.runManagementPass(dir, selfTestSeam = HostSeam(dir))
            }
            check(
                "case2 mgmt: the pass repairs through the settings-only procedure (repair-recoverable-data), not the restore",
                repairedText(loop).contains(NovaRecovery.PROC_REPAIR_RECOVERABLE_DATA) &&
                    !repairedText(loop).contains("restore-from-verified-backup")
            )
            check(
                "case2 mgmt: the report never claims MANIFEST_MISMATCH via restore-from-verified-backup",
                !loop.optString("report", "")
                    .contains("MANIFEST_MISMATCH via restore-from-verified-backup")
            )
            check(
                "case2 mgmt: the marker survives the pass and the post-repair self-test passes",
                NovaStore.currentFile()!!.readText(Charsets.UTF_8).contains(marker) &&
                    transcriptHas(marker) && loop.optBoolean("selfTestPassed", false)
            )
        }

        // ---------- 3. outcome labelling (the extracted seam) ----------
        run {
            stageLiveWithBackup("Case3 Healthy", "c3h@example.com", "fx96c3healthy", "C3 Healthy", "c3 healthy memory")
            check(
                "case3: a store healthy again by repair time yields REWROTE_FROM_MEMORY",
                NovaSelfHeal.managementStoreRepair(dir) == NovaSelfHeal.RepairOutcome.REWROTE_FROM_MEMORY
            )
        }
        run {
            val marker = "VC96-C3-MARKER"
            stageSettingsLost("Case3 Settings", "c3s@example.com", "fx96c3settings", "C3 Settings Backup", marker)
            checkSettingsLostStaging("case3", marker)
            check(
                "case3: a settings-lost / non-bare store yields SETTINGS_REPAIRED",
                NovaSelfHeal.managementStoreRepair(dir) == NovaSelfHeal.RepairOutcome.SETTINGS_REPAIRED
            )
        }
        run {
            stageLiveWithBackup("Case3 Unparseable", "c3u@example.com", "fx96c3unpars", "C3 Backup", "c3 backup memory")
            // Drain-and-restage (the case-2 pattern): a save
            // still in flight from staging could otherwise land
            // over the torn bytes inside the repair's settle
            // window and flip the outcome to REWROTE/DEFERRED —
            // a fixture race, seen once in standalone runs
            // (2026-11-19). The torn bytes are staged LAST,
            // after the drain, so the repair reads them settled.
            Thread.sleep(300)
            NovaStore.currentFile()!!.writeText("{{{ settled garbage, not json", Charsets.UTF_8)
            val outcome = NovaSelfHeal.managementStoreRepair(dir)
            val parsesAfter = try {
                JSONObject(NovaStore.currentFile()!!.readText(Charsets.UTF_8)); true
            } catch (e: Exception) {
                false
            }
            check(
                "case3: a settled unparseable store yields RESTORED and the backup's state stands",
                outcome == NovaSelfHeal.RepairOutcome.RESTORED && parsesAfter &&
                    NovaStore.settings().optString("userName") == "C3 Backup" &&
                    memoriesHas("c3 backup memory")
            )
        }
        run {
            // The composed-entry pin (see the header: the
            // diagnose→repair flip cannot be staged live).
            // The SETTINGS_REPAIRED composition is proven
            // live in case 2's pass; this pin holds the pass
            // to composing EVERY entry from the seam's
            // outcome, the restore label reserved to RESTORED.
            val healSrc = File(root, "project/src/com/nova/agent/NovaSelfHeal.kt")
                .readText(Charsets.UTF_8)
            check(
                "case3: the management pass composes its repaired entries from managementStoreRepair's outcome — rewrite entry carries no restore label",
                healSrc.contains("val outcome = managementStoreRepair(filesDir)") &&
                    healSrc.contains("via rewrite-from-memory (the file was healthy again by repair time; nothing was restored over)") &&
                    healSrc.contains("RepairOutcome.SETTINGS_REPAIRED ->") &&
                    healSrc.contains("RepairOutcome.RESTORED ->")
            )
        }

        // ---------- 4. genuinely unparseable + verified backup ----------
        run {
            stageLiveWithBackup("Case4 Mgmt", "c4m@example.com", "fx96c4mgmt", "C4 Backup", "c4 backup memory")
            val f = NovaStore.currentFile()!!
            // Drain-and-stage-last, then hold the store's own
            // lock across the staged write + the pass (the
            // case-2 drain discipline, extended for the vc98
            // session wiring): the store's save thread ticks
            // every 400 ms while its dirty flag stands and
            // writes the healthy in-memory root over the file,
            // and the diagnosis session the pass now opens
            // sets that flag at every step (each session step
            // journals, and NovaJournal.write calls saveSoon)
            // across settle waits and snapshot takes that span
            // several ticks — so a bare writeText here was
            // overwritten before the repair leg read it, and
            // the pass honestly met a healthy-again file and
            // rewrote it from memory instead of restoring.
            // The 900 ms drain flushes the staging traffic's
            // own pending save while the file is still the
            // healthy staged body; the corrupt bytes are then
            // written LAST, inside synchronized(NovaStore):
            // saveNow is @Synchronized on the NovaStore
            // object, so a save-thread tick during the pass
            // parks on that monitor until the pass returns —
            // the pass thread's own saves re-enter the same
            // monitor freely — and the staged corruption
            // deterministically persists until the repair leg
            // reads it. No production behaviour changes: the
            // lock is the store's own, held only around this
            // fixture's staging + pass.
            Thread.sleep(900)
            val loop = synchronized(NovaStore) {
                f.writeText("### corrupted bytes ###", Charsets.UTF_8)
                NovaSelfHeal.runManagementPass(dir, selfTestSeam = HostSeam(dir))
            }
            check(
                "case4 mgmt: the unparseable store is diagnosed MANIFEST_MISMATCH",
                diagnosedText(loop).contains("MANIFEST_MISMATCH") &&
                    journalHas("management-diagnosis", "MANIFEST_MISMATCH")
            )
            check(
                "case4 mgmt: the approved restore lands, the self-test passes and the report names the restore",
                repairedText(loop).contains("restore-from-verified-backup") &&
                    loop.optString("report", "")
                        .contains("MANIFEST_MISMATCH via restore-from-verified-backup") &&
                    loop.optBoolean("selfTestPassed", false) &&
                    NovaStore.settings().optString("userName") == "C4 Backup" &&
                    memoriesHas("c4 backup memory")
            )
            check(
                "case4 mgmt: the store file parses again after the restore",
                try {
                    JSONObject(f.readText(Charsets.UTF_8)); true
                } catch (e: Exception) {
                    false
                }
            )
        }
        run {
            // Bare-root staging (the SelfHealFixture shape):
            // the corrupt bytes are the account's file BEFORE
            // its first load, so the load quarantines them
            // and the root stands bare; a checksum-registered
            // snapshot stands as the verified backup.
            val id = newAccount("Case4 Bare", "c4bare@example.com", "fx96c4bare")
            val f = NovaStore.accountFile(dir, id)
            f.parentFile?.mkdirs()
            f.writeText("{{{ not json at all", Charsets.UTF_8)
            val partition = f.parentFile!!
            val heal = File(partition, "selfheal").apply { mkdirs() }
            val snaps = File(partition, "snapshots").apply { mkdirs() }
            val snapBody = JSONObject()
                .put("settings", JSONObject().put("userName", "C4 Bare Backup").put("novaName", "Nova"))
                .put(
                    "memories",
                    JSONArray().put(JSONObject().put("text", "c4 bare backup memory"))
                )
                .put("transcript", JSONArray()).put("goals", JSONArray())
                .put("ideas", JSONArray()).put("journal", JSONArray())
            val snap = File(snaps, "1700000008000.json")
            snap.writeText(snapBody.toString(), Charsets.UTF_8)
            NovaRecovery.registerSnapshotChecksums(heal, snaps)
            NovaStore.switchToAccount(dir, id)
            check(
                "case4 bg staging: the corrupt file loads bare (quarantine path) with a verified backup standing",
                NovaSelfHeal.storeRootBare() && NovaRecovery.snapshotVerifies(heal, snap)
            )
            val rep = NovaSelfHeal.runChecks(dir)
            check(
                "case4 bg: the background pass restores the last good save — backup settings + memory stand",
                "store-rollback" in stagesOf(rep) &&
                    NovaStore.settings().optString("userName") == "C4 Bare Backup" &&
                    memoriesHas("c4 bare backup memory")
            )
            check(
                "case4 bg: the store file parses again after the restore",
                try {
                    JSONObject(f.readText(Charsets.UTF_8)); true
                } catch (e: Exception) {
                    false
                }
            )
        }

        // ---------- 5. torn read: the settle seam ----------
        run {
            check(
                "case5 pure: bytes still moving between samples are NOT settled (no restore may fire)",
                !NovaSelfHeal.unparseableSettled(
                    NovaSelfHeal.FileSample(100L, 1_000L, false),
                    NovaSelfHeal.FileSample(140L, 2_000L, false)
                )
            )
            check(
                "case5 pure: two agreeing unparseable samples ARE settled damage",
                NovaSelfHeal.unparseableSettled(
                    NovaSelfHeal.FileSample(100L, 1_000L, false),
                    NovaSelfHeal.FileSample(100L, 1_000L, false)
                )
            )
            check(
                "case5 pure: a file that parses by the second read is NOT settled",
                !NovaSelfHeal.unparseableSettled(
                    NovaSelfHeal.FileSample(100L, 1_000L, false),
                    NovaSelfHeal.FileSample(100L, 1_000L, true)
                ) &&
                    !NovaSelfHeal.unparseableSettled(
                        NovaSelfHeal.FileSample(100L, 1_000L, true),
                        NovaSelfHeal.FileSample(100L, 1_000L, false)
                    )
            )
        }
        run {
            stageLiveWithBackup("Case5 Torn", "c5@example.com", "fx96c5torn", "C5 Backup", "c5 backup memory")
            // Live-only state the verified backup does NOT
            // hold: a restore would visibly roll it back.
            NovaStore.settings().put("userName", "C5 Live")
            NovaStore.store().optJSONArray("memories")
                ?.put(JSONObject().put("text", "c5 live-only memory"))
            NovaStore.saveNow()
            NovaSelfHeal.refreshRecoveryManifest(dir)
            val f = NovaStore.currentFile()!!
            val partition = f.parentFile!!
            // A pre-processed quarantine aside (see header):
            // checkStore leaves a file with an aside standing
            // to the manifest leg under test.
            val aside = File(partition, NovaStore.STORE_FILE + ".corrupt-1700000000001.json")
            aside.writeText("earlier torn bytes, kept aside", Charsets.UTF_8)
            val heal = File(partition, "selfheal").apply { mkdirs() }
            File(heal, "state.json").writeText(
                JSONObject().put("processed", JSONArray().put(aside.name)).toString(),
                Charsets.UTF_8
            )
            // The receivers' write shape: a direct,
            // non-atomic rewrite of the store file itself,
            // torn bytes whose length keeps moving.
            val writing = AtomicBoolean(true)
            val writer = Thread(Runnable {
                var n = 0
                while (writing.get()) {
                    try {
                        f.writeText("{" + "x".repeat(20 + (n % 400)), Charsets.UTF_8)
                    } catch (e: Exception) {
                    }
                    n++
                    try {
                        // 1 ms, not 10: on this throttled VM a
                        // 10 ms cycle can be starved for a whole
                        // 200 ms settle window under battery load
                        // (battery-1, 2026-11-19: the deferral
                        // leg went red when the writer never got
                        // scheduled between the pass's samples).
                        Thread.sleep(1)
                    } catch (e: InterruptedException) {
                        break
                    }
                }
            })
            writer.isDaemon = true
            writer.start()
            Thread.sleep(60)
            check(
                "case5 live: storeUnparseableSettled is false while the file is being actively rewritten",
                !NovaSelfHeal.storeUnparseableSettled(f)
            )
            val rep = NovaSelfHeal.runChecks(dir)
            writing.set(false)
            writer.join(2_000)
            check(
                "case5 live: the background pass defers the restore while bytes are moving — deferred journalled, no restore fired",
                journalHas("manifest-restore-deferred", "still moving") &&
                    "manifest-restore" !in stagesOf(rep) && "store-rollback" !in stagesOf(rep)
            )
            // The not-rolled-back read runs FIRST, on the
            // bytes exactly as the stopped writer left them:
            // torn bytes or the pass's own live save both pass;
            // the backup-only state (a restore) fails.
            val after = try {
                JSONObject(f.readText(Charsets.UTF_8))
            } catch (e: Exception) {
                null
            }
            check(
                "case5 live: the file was NOT rolled back to the backup (torn bytes stand, or live memory rewrote them — never the backup-only state)",
                after == null ||
                    (after.optJSONArray("memories")?.toString()?.contains("c5 live-only memory") == true)
            )
            check(
                // The seam's contract, isolated on a probe file
                // no machinery owns. Re-staging the torn bytes
                // on the STORE file itself is not a controlled
                // input: the live process's own save traffic
                // (journal appends, debounced saves) can land a
                // valid save inside the seam's 200 ms window —
                // standalone runs went red 5/6 that way, and in
                // production that same traffic is exactly why
                // the guard DEFERS rather than restores (safe
                // direction). Standing torn bytes on an unowned
                // file must read settled, deterministically.
                "case5 live: standing torn bytes on an unowned probe file read as settled unparseable",
                run {
                    val probe = File(partition, "case5-settled-probe.json")
                    probe.writeText("{ torn bytes, standing still", Charsets.UTF_8)
                    val settled = NovaSelfHeal.storeUnparseableSettled(probe)
                    probe.delete()
                    settled
                }
            )
        }

        // ---------- 6. ledger re-post (the Q3 reproduction) ----------
        run {
            // A generic overlay culprit (never the exempt
            // floating logo): one fault per overlay, however
            // many messages it crosses; its identity is the
            // fault name + the overlay id, so a count change
            // alone is the same standing defect.
            fun overlaySnap(crossed: Int): NovaSelfWatch.Snapshot {
                val msgs = (1..crossed).map {
                    NovaSelfWatch.ViewSnap(
                        "msg-$it", "message", NovaSelfWatch.Bounds(24, 300, 1032, 700)
                    )
                }
                return NovaSelfWatch.Snapshot(
                    turnId = "turn-96",
                    threadWidthPx = 1056,
                    viewport = NovaSelfWatch.Bounds(0, 200, 1056, 1800),
                    messages = msgs,
                    overlays = listOf(
                        NovaSelfWatch.ViewSnap(
                            "her-sheet", "floating", NovaSelfWatch.Bounds(800, 600, 1040, 760)
                        )
                    ),
                    children = msgs,
                    thinkingTabsInTurn = 1,
                    thinkingEpisodeIds = listOf("th-1"),
                    steps = listOf(NovaSelfWatch.StepSnap("st-1", "Reading the file", "done")),
                    turnEnded = true
                )
            }
            fun healthySnap(): NovaSelfWatch.Snapshot =
                overlaySnap(2).copy(overlays = emptyList())

            // Prime the once-per-process install (see the
            // header): the first start installs the
            // production reporter; everything after it is
            // the recreate behaviour under test.
            NovaSelfHeal.start(dir)
            val fake = FakeReporter()
            NovaSelfWatch.installReporter(fake)
            val steps = FakeSteps()
            val first = NovaSelfWatch.runPass(overlaySnap(2), steps)
            check(
                "case6: one standing overlay defect posts exactly once",
                first.defects.size == 1 && fake.defectLines.size == 1 &&
                    fake.defectLines[0].contains("OCCLUDING_OVERLAY") && fake.healedLines.isEmpty()
            )
            // The activity-recreate simulation: start()
            // re-enters inside the same process.
            NovaSelfHeal.start(dir)
            check(
                "case6: the recreate does not reinstall the reporter (the telling session survives start() re-entry)",
                NovaSelfWatch.reporter === fake
            )
            NovaSelfWatch.runPass(overlaySnap(2), steps)
            check(
                "case6: the identical snapshot after a recreate posts nothing new",
                fake.defectLines.size == 1
            )
            val recounted = NovaSelfWatch.runPass(overlaySnap(3), steps)
            check(
                "case6: the same fault with only its count changed (2 → 3 crossed messages) posts nothing new",
                fake.defectLines.size == 1 &&
                    recounted.faults.singleOrNull()?.count == 3
            )
            NovaSelfWatch.runPass(healthySnap(), steps)
            check(
                "case6: when the fault clears, exactly one cleared line posts, naming the same defect",
                fake.defectLines.size == 2 &&
                    fake.defectLines[1].contains("OCCLUDING_OVERLAY") &&
                    fake.defectLines[1].contains("not there any more")
            )
            NovaSelfWatch.runPass(overlaySnap(2), steps)
            check(
                "case6: when the fault returns, exactly one new post",
                fake.defectLines.size == 3 &&
                    fake.defectLines[2].contains("OCCLUDING_OVERLAY") &&
                    !fake.defectLines[2].contains("not there any more")
            )
        }

        // ---------- 7. non-store covered file divergence ----------
        run {
            // Let the heal thread primed in case 6 finish its
            // first pass (it runs over case 5's settled
            // partition) before this case stages partitions
            // whose manifests a stray pass-end refresh could
            // otherwise re-record mid-staging.
            Thread.sleep(1_500)
            // Staged twice (background / management): each
            // pass's own end-of-pass manifest refresh would
            // re-baseline the divergence for the other.
            fun stageCovered(tag: String, email: String, salt: String): File {
                val id = newAccount(tag, email, salt)
                NovaStore.switchToAccount(dir, id)
                NovaStore.settings().put("userName", tag)
                NovaStore.saveNow()
                val partition = NovaStore.currentFile()!!.parentFile!!
                val note = File(partition, "documents-note.txt")
                note.writeText("owner document bytes", Charsets.UTF_8)
                NovaSelfHeal.refreshRecoveryManifest(dir)
                note.writeText("tampered document bytes", Charsets.UTF_8)
                val faults = NovaRecovery.verifyManifest(
                    partition, NovaRecovery.readManifest(NovaSelfHeal.healDir(dir))!!
                )
                check(
                    "$tag staging: the manifest faults on the covered non-store file only",
                    faults.any { it.relPath == "documents-note.txt" } &&
                        faults.none { it.relPath == NovaStore.STORE_FILE }
                )
                return note
            }
            stageCovered("Case7 Bg", "c7bg@example.com", "fx96c7bg")
            val rep = NovaSelfHeal.runChecks(dir)
            val unrepairable = rep.optJSONArray("unrepairable")
            check(
                "case7 bg: the background pass reports the non-store divergence unrepairable and restores nothing",
                (0 until (unrepairable?.length() ?: 0)).any {
                    unrepairable!!.optString(it).contains("documents-note.txt")
                } &&
                    "manifest-restore" !in stagesOf(rep) && "store-rollback" !in stagesOf(rep)
            )
            check(
                "case7 bg: the store itself is untouched by the non-store fault",
                NovaStore.settings().optString("userName") == "Case7 Bg"
            )
            val note = stageCovered("Case7 Mgmt", "c7mgmt@example.com", "fx96c7mgmt")
            val loop = NovaSelfHeal.runManagementPass(dir, selfTestSeam = HostSeam(dir))
            check(
                "case7 mgmt: the fault is diagnosed but takes the ask-first branch — authorization requested, nothing repaired",
                diagnosedText(loop).contains("MANIFEST_MISMATCH") &&
                    needsAttentionText(loop).contains("authorization requested") &&
                    (loop.optJSONArray("repaired")?.length() ?: 0) == 0
            )
            check(
                "case7 mgmt: the covered file's bytes are exactly as tampered — no action was taken",
                note.readText(Charsets.UTF_8) == "tampered document bytes"
            )
            check(
                "case7 mgmt: the ask-first request was queued for the report door or journalled",
                NovaSelfHeal.pendingReports().any { it.contains("ask-first") } ||
                    journalHas("management-ask", "ask-first")
            )
        }

        if (failures > 0) {
            println("VC96-SELFHEAL: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC96-SELFHEAL: ALL PASS")
    }
}
