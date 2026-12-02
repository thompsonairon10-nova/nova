package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * Vc94Defect3Fixture — host proof for vc94 Defect 3
 * (coordinator's Evidence update 2, 2026-11-19): the
 * MANIFEST_MISMATCH on nova_state_v1.json and the automatic
 * update rollback that fired on a counted-not-observed
 * "crash loop" after the owner installed vc93 over vc92.
 *
 *  U. UPGRADE: vc92-shaped state (reconstructed from
 *     NovaStore's documented shape + the migration code's
 *     account-partition layout), a vc92-era manifest left
 *     stale by a tail write, the installer-killed marker —
 *     then vc94's first-start path (preUpdateGuardAt +
 *     passes): no fault, no rollback, the update accepted,
 *     settings / setup progress / data carried forward.
 *  A. NORMAL WRITE: a store write is manifest-tracked as
 *     it lands (hook), and a following check pass yields
 *     NO mismatch fault.
 *  B. BYTE FLIP: one byte flipped outside any write path
 *     yields MANIFEST_MISMATCH + the approved repair
 *     (restore-from-verified-backup), self-test passed.
 *  C. HEALTHY-BUT-UNBASELINED: a live file that parses and
 *     passes integrity but diverges from the manifest is
 *     re-baselined, never restored over.
 *  D(iii). MANUAL ROLLBACK: the Rollback page's own path
 *     (NovaStore.restoreSnapshotFrom) lands and is never
 *     dressed as a health-check response; the page's source
 *     posts its own short note and never composes the
 *     automatic line.
 *  E(ii). RECORDED CRASHES: three recorded crashes inside
 *     the window reach the threshold; the rollback fires
 *     and its report names the count and the window.
 *  I(i). INSTALL-AND-RELAUNCH (run last — it starts the
 *     heal thread): marker unclean from the install pattern,
 *     ZERO recorded crashes, a pending update — NO update
 *     rollback, NO crash-loop recovery; the update settles
 *     as accepted and post-update state survives.
 *
 * Usage: Vc94Defect3Fixture <tempdir> <treeRoot>
 */
object Vc94Defect3Fixture {
    private var failures = 0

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

    private fun journalTextContains(needle: String): Boolean {
        val entries = NovaJournal.entries()
        for (i in 0 until entries.length()) {
            val e = entries.optJSONObject(i) ?: continue
            if (e.optString("text").contains(needle)) return true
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

    /** The Vc92 fixture's host seam: real store/manifest
     *  probes, honestly stubbed device-only probes. */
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

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        val root = File(args[1])
        val t0 = 1_700_000_100_000L

        // ---------- U. UPGRADE from vc92-shaped state ----------
        val uId = newAccount("Upgrade Uma", "uma@example.com", "fxuma")
        val uFile = NovaStore.accountFile(dir, uId)
        uFile.parentFile?.mkdirs()
        // The state vc92 left on disk: settings with setup
        // still in progress, a transcript, a memory — the
        // documented nova_state_v1 shape.
        val vc92Body = JSONObject()
            .put(
                "settings", JSONObject()
                    .put("userName", "Airon").put("novaName", "Nova")
                    .put("provider", "local")
                    .put("firstRunDone", false).put("firstRunState", "door:keys")
            )
            .put("transcript", JSONArray().put(JSONObject().put("role", "user").put("text", "vc92 chat")))
            .put("memories", JSONArray().put(JSONObject().put("text", "vc92 memory")))
            .put("goals", JSONArray()).put("ideas", JSONArray()).put("journal", JSONArray())
        uFile.writeText(vc92Body.toString(), Charsets.UTF_8)
        NovaStore.switchToAccount(dir, uId)
        val uPartition = uFile.parentFile!!
        val uHeal = NovaSelfHeal.healDir(dir)
        // vc92's last verified-good pass recorded the manifest…
        NovaSelfHeal.refreshRecoveryManifest(dir)
        // …then vc92 kept writing (setup progress) — a tail
        // write its manifest never recorded. No write-time
        // hook exists yet in this process: this is vc92's
        // build behaviour, staged faithfully.
        NovaStore.settings().put("firstRunState", "door:keys-step2")
        NovaStore.saveNow()
        check(
            "upgrade staging: the vc92 tail write leaves the recorded manifest stale",
            NovaRecovery.verifyManifest(uPartition, NovaRecovery.readManifest(uHeal)!!)
                .any { it.relPath == NovaStore.STORE_FILE }
        )
        // The marker the installer left: old build killed
        // mid-run (state "running"), unclean entries inside
        // the window, NO recorded crashes.
        val nowU = System.currentTimeMillis()
        File(uHeal, NovaRecovery.MARKER_FILE).writeText(
            JSONObject().put("state", "running").put("ts", nowU - 1_000L)
                .put("uncleanHistory", JSONArray().put(nowU - 2_000L).put(nowU - 1_000L))
                .put("crashHistory", JSONArray()).toString(),
            Charsets.UTF_8
        )
        NovaRecovery.noteVersionStart(uHeal, 92, nowU - 120_000L)
        // vc94's first start on the new version.
        val isUpdate = NovaSelfHeal.preUpdateGuardAt(dir, 94)
        check("upgrade: first start on the new versionCode is detected as an update", isUpdate)
        check(
            "upgrade: the pre-update snapshot is taken and pending before data changes",
            NovaRecovery.pendingUpdateSnapshot(uHeal).isNotEmpty()
        )
        val repU = NovaSelfHeal.runChecks(dir)
        check(
            "upgrade: NO rollback fires on healthy state — the update is accepted",
            "update-accepted" in stagesOf(repU) && "update-rollback" !in stagesOf(repU) &&
                NovaRecovery.pendingUpdateSnapshot(uHeal).isEmpty()
        )
        check(
            "upgrade: no manifest fault was journalled for the store file",
            !journalHas("manifest-fault", NovaStore.STORE_FILE)
        )
        check(
            "upgrade: settings, in-progress setup and data carried forward intact",
            NovaStore.settings().optString("userName") == "Airon" &&
                NovaStore.settings().optString("firstRunState") == "door:keys-step2" &&
                (NovaStore.store().optJSONArray("memories")?.length() ?: 0) >= 1 &&
                (NovaStore.store().optJSONArray("transcript")?.length() ?: 0) >= 1
        )
        check(
            "upgrade: the manifest verifies clean after the first pass",
            NovaRecovery.verifyManifest(uPartition, NovaRecovery.readManifest(uHeal)!!).isEmpty()
        )
        val mgmtU = NovaSelfHeal.runManagementPass(dir, selfTestSeam = HostSeam(dir))
        check(
            "upgrade: the management pass diagnoses NO fault on the upgraded state",
            (mgmtU.optJSONArray("diagnosed")?.length() ?: 0) == 0
        )

        // ---------- A. normal write is tracked as it lands ----------
        NovaStore.settings().put("userName", "Airon T")
        NovaStore.saveNow()
        check(
            "(a) a normal store write is manifest-tracked at write time — verify clean BEFORE any pass",
            NovaRecovery.verifyManifest(uPartition, NovaRecovery.readManifest(uHeal)!!).isEmpty()
        )
        val repA = NovaSelfHeal.runChecks(dir)
        check(
            "(a) normal write + check pass yields NO mismatch fault and nothing unrepairable",
            !journalHas("manifest-fault", NovaStore.STORE_FILE) &&
                (0 until (repA.optJSONArray("unrepairable")?.length() ?: 0)).none {
                    repA.optJSONArray("unrepairable")!!.optString(it).contains(NovaStore.STORE_FILE)
                }
        )

        // ---------- B. out-of-band byte flip ----------
        val bId = newAccount("Byte Bea", "bea@example.com", "fxbea")
        NovaStore.switchToAccount(dir, bId)
        NovaStore.settings().put("userName", "Bea Backup")
        NovaStore.store().optJSONArray("memories")
            ?.put(JSONObject().put("text", "B memory"))
        NovaStore.saveNow()
        check("setup B: explicit snapshot lands", NovaStore.snapshotBackupNow())
        NovaSelfHeal.refreshRecoveryManifest(dir)
        val bFile = NovaStore.currentFile()!!
        val bBody = bFile.readText(Charsets.UTF_8)
        // vc96 staging hardening (2026-11-19, expectation
        // unchanged): vc96's torn-read guard restores only
        // SETTLED damage, and the store's save thread ticks
        // every 400 ms while its dirty flag stands — a tick
        // landing inside the repair's settle window writes
        // the healthy in-memory root over the flipped bytes
        // and the repair honestly defers (seen 1-in-6
        // standalone and in battery-2). Drain two ticks so
        // the staging's own save traffic is flushed, then
        // flip LAST and run the pass immediately.
        Thread.sleep(900)
        // One structural byte flipped outside any write path.
        bFile.writeText("#" + bBody.substring(1), Charsets.UTF_8)
        val loopB = NovaSelfHeal.runManagementPass(dir, selfTestSeam = HostSeam(dir))
        check(
            "(b) the byte flip yields a diagnosed MANIFEST_MISMATCH",
            journalHas("management-diagnosis", "MANIFEST_MISMATCH")
        )
        check(
            "(b) the approved repair restores from the verified backup and the self-test passes",
            (loopB.optJSONArray("repaired")?.length() ?: 0) >= 1 &&
                loopB.optBoolean("selfTestPassed", false) &&
                NovaStore.settings().optString("userName") == "Bea Backup" &&
                try {
                    JSONObject(bFile.readText(Charsets.UTF_8)); true
                } catch (e: Exception) {
                    false
                }
        )
        check(
            "(b) the report names the approved procedure it ran",
            loopB.optString("report", "").contains("restore-from-verified-backup")
        )

        // ---------- C. healthy-but-unbaselined → re-baselined ----------
        val cId = newAccount("Baseline Cee", "cee@example.com", "fxcee")
        val cFile = NovaStore.accountFile(dir, cId)
        cFile.parentFile?.mkdirs()
        val cBody1 = JSONObject()
            .put("settings", JSONObject().put("userName", "Cee One").put("novaName", "Nova"))
            .put("memories", JSONArray()).put("transcript", JSONArray())
            .put("goals", JSONArray()).put("ideas", JSONArray()).put("journal", JSONArray())
        val cBody2 = JSONObject()
            .put(
                "settings", JSONObject().put("userName", "Cee Two").put("novaName", "Nova")
                    .put("firstRunState", "door:done")
            )
            .put("memories", JSONArray().put(JSONObject().put("text", "newer receiver-era memory")))
            .put("transcript", JSONArray()).put("goals", JSONArray())
            .put("ideas", JSONArray()).put("journal", JSONArray())
        // The live file holds the NEWER healthy state; the
        // manifest still records the older body — the file
        // was never baselined at its current bytes.
        cFile.writeText(cBody2.toString(), Charsets.UTF_8)
        val cPartition = cFile.parentFile!!
        val cHeal = File(cPartition, "selfheal").apply { mkdirs() }
        NovaRecovery.writeManifest(
            cHeal,
            JSONObject().put(
                "files",
                JSONObject().put(
                    NovaStore.STORE_FILE,
                    JSONObject()
                        .put("sha256", NovaRecovery.sha256Hex(cBody1.toString().toByteArray(Charsets.UTF_8)))
                        .put("bytes", cBody1.toString().length)
                )
            )
        )
        NovaStore.switchToAccount(dir, cId)
        check(
            "(c) staging: the manifest disagrees with the healthy live file before the pass",
            NovaRecovery.verifyManifest(cPartition, NovaRecovery.readManifest(cHeal)!!)
                .any { it.relPath == NovaStore.STORE_FILE }
        )
        val repC = NovaSelfHeal.runChecks(dir)
        check(
            "(c) the healthy live file is RE-BASELINED, named as such in the pass",
            "manifest-rebaseline" in stagesOf(repC)
        )
        check(
            "(c) NOT restored over: the newer state stands intact",
            NovaStore.settings().optString("userName") == "Cee Two" &&
                (NovaStore.store().optJSONArray("memories")?.length() ?: 0) == 1 &&
                NovaStore.store().optJSONArray("memories")!!.optJSONObject(0)
                    .optString("text") == "newer receiver-era memory"
        )
        check(
            "(c) nothing unrepairable is named for the store file, and the manifest now verifies",
            (0 until (repC.optJSONArray("unrepairable")?.length() ?: 0)).none {
                repC.optJSONArray("unrepairable")!!.optString(it).contains(NovaStore.STORE_FILE)
            } && NovaRecovery.verifyManifest(cPartition, NovaRecovery.readManifest(cHeal)!!).isEmpty()
        )
        val mgmtC = NovaSelfHeal.runManagementPass(dir, selfTestSeam = HostSeam(dir))
        check(
            "(c) the management pass does not diagnose the re-baselined file as damage",
            !diagnosedText(mgmtC).contains("MANIFEST_MISMATCH")
        )

        // ---------- D(iii). manual rollback keeps its own name ----------
        val dId = newAccount("Manual Dee", "dee@example.com", "fxdee")
        NovaStore.switchToAccount(dir, dId)
        val dPartition = NovaStore.currentFile()!!.parentFile!!
        val dHeal = NovaSelfHeal.healDir(dir)
        NovaStore.settings().put("userName", "Dee Pre")
        NovaStore.saveNow()
        NovaSelfHeal.refreshRecoveryManifest(dir)
        NovaRecovery.noteVersionStart(dHeal, 93, t0)
        NovaRecovery.noteVersionStart(dHeal, 94, t0 + 1_000L)
        val dSnaps = File(dPartition, "snapshots").apply { mkdirs() }
        val preD = File(dSnaps, "1950000000000.json")
        preD.writeText(NovaStore.exportStateJson(), Charsets.UTF_8)
        NovaRecovery.notePreUpdateSnapshot(dHeal, dSnaps, preD, 93)
        NovaStore.settings().put("userName", "Dee Post")
        NovaStore.saveNow()
        // The owner's path — exactly what the Rollback page's
        // confirm button runs.
        val okD = NovaStore.restoreSnapshotFrom(dPartition, 1950000000000L)
        check(
            "(iii) the manual restore lands through the page's own engine",
            okD && NovaStore.settings().optString("userName") == "Dee Pre"
        )
        val repD = NovaSelfHeal.runChecks(dir)
        check(
            "(iii) the manual restore is never dressed as a health-check response",
            "update-rollback" !in stagesOf(repD) &&
                !journalTextContains("did not pass my health checks")
        )
        val rbText = File(root, "project/src/com/nova/agent/NovaSettingsRollback.kt")
            .readText(Charsets.UTF_8)
        check(
            "(iii) the Rollback page posts its OWN short note and never composes the automatic line",
            rbText.contains("Rolled back to your") &&
                rbText.contains("NovaStore.restoreSnapshot(act, ts)") &&
                !rbText.contains("updateRollbackReportLine") &&
                !rbText.contains("did not pass my health checks")
        )

        // ---------- E(ii). recorded crashes → rollback, evidence named ----------
        val evHeal = File(dir, "evidenceheal")
        val e1 = NovaRecovery.onStart(evHeal, t0)
        val e2 = NovaRecovery.onStart(evHeal, t0 + 1_000L, t0 + 1_000L)
        val e3 = NovaRecovery.onStart(evHeal, t0 + 2_000L, t0 + 2_000L)
        val e4 = NovaRecovery.onStart(evHeal, t0 + 3_000L, t0 + 3_000L)
        check(
            "(ii) three recorded crashes inside the window reach the threshold",
            !e1.unclean && e2.crashesInWindow == 1 && e3.crashesInWindow == 2 &&
                e4.crashesInWindow == 3 && e4.safeRecovery
        )
        val reason = NovaSelfHeal.updateRollbackReason(true, false, e4.crashesInWindow)
        check(
            "(ii) the rollback reason names its evidence — count and window, not a bare label",
            reason.contains("3 recorded crashes") && reason.contains("10-minute window")
        )
        val loopLineE = NovaRecovery.crashLoopReportLine(e4, "1950000001000")
        check(
            "(ii) the crash-loop report line's count is the recorded-crash count",
            loopLineE.contains("crashed 3 times inside") && loopLineE.contains("10 minutes")
        )
        val eId = newAccount("Evidence Ee", "ee@example.com", "fxee")
        NovaStore.switchToAccount(dir, eId)
        val ePartition = NovaStore.currentFile()!!.parentFile!!
        val eHeal = NovaSelfHeal.healDir(dir)
        NovaStore.settings().put("userName", "Ee Pre")
        NovaStore.saveNow()
        NovaSelfHeal.refreshRecoveryManifest(dir)
        NovaRecovery.noteVersionStart(eHeal, 93, t0)
        NovaRecovery.noteVersionStart(eHeal, 94, t0 + 1_000L)
        val eSnaps = File(ePartition, "snapshots").apply { mkdirs() }
        val preE = File(eSnaps, "1950000001000.json")
        preE.writeText(NovaStore.exportStateJson(), Charsets.UTF_8)
        NovaRecovery.notePreUpdateSnapshot(eHeal, eSnaps, preE, 93)
        NovaStore.settings().put("userName", "Ee Bad")
        NovaStore.saveNow()
        val lineE = NovaSelfHeal.rollbackToPreUpdateSnapshot(dir, reason)
        check(
            "(ii) the rollback fires on recorded-crash evidence and the report names count + window",
            lineE != null && lineE.contains("3 recorded crashes") &&
                lineE.contains("10-minute window") &&
                NovaStore.settings().optString("userName") == "Ee Pre" &&
                NovaRecovery.pendingUpdateSnapshot(eHeal).isEmpty()
        )

        // ---------- I(i). install-and-relaunch: NO rollback ----------
        // (Last: start() arms the heal thread for this process.)
        val iId = newAccount("Install Ivy", "ivy@example.com", "fxivy")
        NovaStore.switchToAccount(dir, iId)
        val iPartition = NovaStore.currentFile()!!.parentFile!!
        val iHeal = NovaSelfHeal.healDir(dir)
        NovaStore.settings().put("userName", "Ivy Post")
        NovaStore.saveNow()
        NovaSelfHeal.refreshRecoveryManifest(dir)
        NovaRecovery.noteVersionStart(iHeal, 93, t0)
        NovaRecovery.noteVersionStart(iHeal, 94, t0 + 1_000L)
        val iSnaps = File(iPartition, "snapshots").apply { mkdirs() }
        val preI = File(iSnaps, "1950000002000.json")
        val preIBody = JSONObject(NovaStore.exportStateJson())
        preIBody.optJSONObject("settings")?.put("userName", "Ivy Pre")
        preI.writeText(preIBody.toString(), Charsets.UTF_8)
        NovaRecovery.notePreUpdateSnapshot(iHeal, iSnaps, preI, 93)
        // The install pattern: the previous run's marker is
        // left "running" (installer force-stop — no clean
        // exit, no onDestroy), unclean entries inside the
        // window, and NO crash record anywhere.
        val nowI = System.currentTimeMillis()
        File(iHeal, NovaRecovery.MARKER_FILE).writeText(
            JSONObject().put("state", "running").put("ts", nowI - 1_000L)
                .put("uncleanHistory", JSONArray().put(nowI - 2_000L).put(nowI - 1_000L))
                .put("crashHistory", JSONArray()).toString(),
            Charsets.UTF_8
        )
        NovaSelfHeal.start(dir)
        val repI = NovaSelfHeal.runChecks(dir)
        check(
            "(i) install-and-relaunch with zero recorded crashes: NO update rollback fires",
            "update-rollback" !in stagesOf(repI) && !journalHas("update-rollback", "")
        )
        check(
            "(i) no crash-loop recovery fires and no crash-loop line is journalled",
            "crashloop-recovery" !in stagesOf(repI) && !journalHas("crashloop-recovery", "")
        )
        check(
            "(i) post-update state survives — nothing was rolled back to the pre-update save",
            NovaStore.settings().optString("userName") == "Ivy Post"
        )
        check(
            "(i) the pending update settles as ACCEPTED on the healthy state",
            NovaRecovery.pendingUpdateSnapshot(iHeal).isEmpty() &&
                journalHas("update-accepted", "passed my health checks")
        )

        if (failures > 0) {
            println("VC94 DEFECT3 FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC94 DEFECT3 FIXTURE: ALL PASS")
    }
}
