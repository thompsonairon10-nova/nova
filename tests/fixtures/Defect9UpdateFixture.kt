package com.nova.agent

import java.io.ByteArrayInputStream
import java.io.File
import java.security.MessageDigest

/**
 * Defect9UpdateFixture — host proof for defect 9's update road
 * (preparation lane 2026-11-23; DESIGN.md in ~/workspace/nova-defect9/).
 * The acceptance gate, at the seams fakes can prove:
 *
 *  E  The engine road: a fake transport serves a fake update;
 *     NovaBigDownload fetches it and publishes it into a SHARED
 *     staging dir; the bytes + SHA-256 are read back FROM THE
 *     STAGED FILE and match. A hash mismatch fails terminal and
 *     publishes NOTHING; a short stream interrupts and stages
 *     NOTHING.
 *  J  The judge: her package + newer = OK; wrong package, same/
 *     older version, unreadable = refused, in plain words.
 *  L  The ledger state machine: supersede-at-start clears the
 *     slot; stage → offer → reconcile-pending (marker STILL
 *     empty — never pre-marked) → reconcile-verified (staged file
 *     + install copy deleted, re-list empty, marker filled at
 *     the verify moment the caller passed in).
 *  C  The cleanup key: locked before proof, locked with a mere
 *     stage, unlocked only by the reconcile-filled marker; the
 *     drive goals carry their scope + safety lines verbatim.
 *  G  Source pins: the seats the design named stand in the tree
 *     (reconcile beside the update guard, the door's staging
 *     seat, the tool's registration + dispatch, the FAILED
 *     branch's partial deletion).
 *
 * The device legs (real install, Chrome drive, on-screen verify)
 * are named in the lane's FINAL-REPORT — not faked here.
 *
 * Usage: Defect9UpdateFixture <tempdir> <treeRoot>
 */
object Defect9UpdateFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, ok: Boolean, detail: Any? = "") {
        if (ok) { passes++; println("PASS $name") }
        else { failures++; println("FAIL $name $detail") }
    }

    private fun finish() {
        println("DEFECT9-UPDATE: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    private fun sha256Hex(bytes: ByteArray): String {
        val md = MessageDigest.getInstance("SHA-256")
        return NovaBigDownload.toHex(md.digest(bytes))
    }

    private fun sha256Hex(f: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        f.inputStream().use { inp ->
            val buf = ByteArray(64 * 1024)
            var n: Int
            while (inp.read(buf).also { n = it } != -1) md.update(buf, 0, n)
        }
        return NovaBigDownload.toHex(md.digest())
    }

    /** A fake transport serving [bytes] whole (200), or claiming
     *  [claimedTotal] while delivering fewer (the short stream). */
    private class FakeTransport(val bytes: ByteArray, val claimedTotal: Long = -1) : NovaBigDownload.Transport {
        override fun open(url: String, rangeStart: Long, etag: String?, lastModified: String?): NovaBigDownload.Response {
            val body = if (claimedTotal > 0) bytes.copyOf(bytes.size / 2) else bytes
            val len = if (claimedTotal > 0) claimedTotal else bytes.size.toLong()
            return NovaBigDownload.Response(
                200, len, -1, -1, "\"fake-etag\"", null, true,
                ByteArrayInputStream(body)
            )
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0]); tmp.mkdirs()
        val tree = File(args[1])

        // ---------------------------------------------------- E: the engine road
        val payload = ByteArray(300_000) { (it % 251).toByte() }
        val payloadSha = sha256Hex(payload)
        val staging = File(tmp, "staging"); staging.mkdirs()
        val work = File(tmp, "work"); work.mkdirs()

        val engine = NovaBigDownload(work, "fx1", FakeTransport(payload), NovaBigDownload.DirectoryPublisher(staging))
        val st = engine.download("https://example.invalid/Nova-v15.5.99-baked.apk", "Nova-v15.5.99-baked.apk", "application/vnd.android.package-archive", payloadSha)
        check("E1 engine DONE on a clean fake fetch", st.state == NovaBigDownload.State.DONE, st.state)
        val stagedFile = File(staging, "Nova-v15.5.99-baked.apk")
        check("E2 the file landed in SHARED staging", stagedFile.isFile)
        check("E3 staged byte count read back", stagedFile.length() == payload.size.toLong(), stagedFile.length())
        check("E4 staged SHA-256 read back from the staged file", sha256Hex(stagedFile) == payloadSha)
        check("E5 the private partial was removed after publish", !File(work, "fx1.part").exists())

        // Hash mismatch: terminal, publishes nothing.
        val staging2 = File(tmp, "staging2"); staging2.mkdirs()
        val work2 = File(tmp, "work2"); work2.mkdirs()
        val engine2 = NovaBigDownload(work2, "fx2", FakeTransport(payload), NovaBigDownload.DirectoryPublisher(staging2))
        val st2 = engine2.download("https://example.invalid/x.apk", "x.apk", "application/vnd.android.package-archive", "0".repeat(64))
        check("E6 hash mismatch is a terminal FAILED", st2.state == NovaBigDownload.State.FAILED, st2.state)
        check("E7 hash mismatch published NOTHING to staging", (staging2.list()?.size ?: -1) == 0, staging2.list()?.toList())
        check("E8 hash mismatch deleted the bad partial (nothing behind)", !File(work2, "fx2.part").exists())

        // Short stream: interrupted, stages nothing.
        val staging3 = File(tmp, "staging3"); staging3.mkdirs()
        val work3 = File(tmp, "work3"); work3.mkdirs()
        val engine3 = NovaBigDownload(work3, "fx3", FakeTransport(payload, claimedTotal = payload.size.toLong()), NovaBigDownload.DirectoryPublisher(staging3))
        val st3 = engine3.download("https://example.invalid/y.apk", "y.apk", "application/vnd.android.package-archive", "")
        check("E9 short stream is INTERRUPTED, not done", st3.state == NovaBigDownload.State.INTERRUPTED, st3.state)
        check("E10 short stream staged NOTHING", (staging3.list()?.size ?: -1) == 0, staging3.list()?.toList())

        // ---------------------------------------------------- J: the judge
        // The judge now carries the signer dimension (the two
        // signer witnesses must match); the version/package legs
        // ride the same-signer default and the signer legs are new.
        val SIG_A = "aa11223344556677889900112233445566778899001122334455667788990011"
        val SIG_B = "bb11223344556677889900112233445566778899001122334455667788990011"
        check("J1 her package + newer + same signer is OK",
            NovaUpdateCore.judgeStaged(144, "com.nova.agent", 145, SIG_A, SIG_A) == NovaUpdateCore.Judge.OK)
        check("J2 wrong package refused",
            NovaUpdateCore.judgeStaged(144, "com.someone.else", 145, SIG_A, SIG_A) == NovaUpdateCore.Judge.WRONG_PACKAGE)
        check("J3 same version refused (could never install)",
            NovaUpdateCore.judgeStaged(144, "com.nova.agent", 144, SIG_A, SIG_A) == NovaUpdateCore.Judge.NOT_NEWER)
        check("J4 older version refused",
            NovaUpdateCore.judgeStaged(144, "com.nova.agent", 143, SIG_A, SIG_A) == NovaUpdateCore.Judge.NOT_NEWER)
        check("J5 unreadable archive refused",
            NovaUpdateCore.judgeStaged(144, "", -1, SIG_A, SIG_A) == NovaUpdateCore.Judge.UNREADABLE)
        check("J6 a signer mismatch is its own named refusal",
            NovaUpdateCore.judgeStaged(144, "com.nova.agent", 145, SIG_A, SIG_B) == NovaUpdateCore.Judge.WRONG_SIGNER)
        check("J7 an unreadable signer (either side) is refused unreadable",
            NovaUpdateCore.judgeStaged(144, "com.nova.agent", 145, SIG_A, null) == NovaUpdateCore.Judge.UNREADABLE &&
                NovaUpdateCore.judgeStaged(144, "com.nova.agent", 145, null, SIG_A) == NovaUpdateCore.Judge.UNREADABLE &&
                NovaUpdateCore.judgeStaged(144, "com.nova.agent", 145, "", SIG_A) == NovaUpdateCore.Judge.UNREADABLE)
        check("J8 the signer refusal speaks plainly",
            NovaUpdateCore.judgeRefusal(NovaUpdateCore.Judge.WRONG_SIGNER, 145, 144).contains("same certificate"))
        check("J9 refusals speak plainly",
            NovaUpdateCore.judgeRefusal(NovaUpdateCore.Judge.NOT_NEWER, 143, 144).contains("not newer") &&
                NovaUpdateCore.judgeRefusal(NovaUpdateCore.Judge.WRONG_PACKAGE, 145, 144).contains("not a Nova update"))

        // ---------------------------------------------------- L: the ledger machine
        var ledger = NovaUpdateCore.Ledger()
        val stagedRec = NovaUpdateCore.Staged("Nova-v15.5.99-baked.apk", 145, "15.5.99", payloadSha, payload.size.toLong(), "https://example.invalid/Nova-v15.5.99-baked.apk", 1000L)
        ledger = NovaUpdateCore.onStaged(ledger, stagedRec)
        check("L1 a judged file takes the slot", ledger.staged?.versionCode == 145)
        check("L2 the marker is EMPTY with a mere stage (never pre-marked)", ledger.roadProof == null)

        // Supersede-at-start: a new fetch clears the old stage first.
        val (beginActs, cleared) = NovaUpdateCore.beginFetch(ledger)
        check("L3 beginFetch orders the old staged file deleted",
            beginActs.contains(NovaUpdateCore.Act.DELETE_STAGED) && cleared.staged == null)

        ledger = NovaUpdateCore.onStaged(cleared, stagedRec)
        ledger = NovaUpdateCore.onInstallOffered(ledger, 2000L)
        check("L4 the offer is recorded, marker still empty",
            ledger.installOfferedAtMs == 2000L && ledger.roadProof == null)

        // Reconcile while NOT installed: pending, nothing deleted, no marker.
        val (pendActs, pendLedger) = NovaUpdateCore.reconcile(144, ledger, 3000L)
        check("L5 reconcile-pending deletes nothing and marks nothing",
            pendActs == listOf(NovaUpdateCore.ReconcileAct.NOTE_PENDING) && pendLedger.staged != null && pendLedger.roadProof == null)

        // Apply a real reconcile to real files: stage a real file +
        // a real install copy, then verify installed >= staged.
        val realStaging = File(tmp, "realstaging"); realStaging.mkdirs()
        val realStaged = File(realStaging, stagedRec.fileName); realStaged.writeBytes(payload)
        val exportsDir = File(tmp, "exports"); exportsDir.mkdirs()
        val installCopy = File(exportsDir, "nova-install.apk"); installCopy.writeBytes(payload)
        val (verActs, verLedger) = NovaUpdateCore.reconcile(145, ledger, 4000L)
        check("L6 reconcile-verified orders staged + install-copy deletion and the marker",
            verActs.contains(NovaUpdateCore.ReconcileAct.DELETE_STAGED) &&
                verActs.contains(NovaUpdateCore.ReconcileAct.DELETE_INSTALL_COPY) &&
                verActs.contains(NovaUpdateCore.ReconcileAct.MARK_ROAD_PROOF) &&
                verActs.contains(NovaUpdateCore.ReconcileAct.CLEAR_STAGED), verActs)
        // The glue applies DELETE_STAGED / DELETE_INSTALL_COPY to the
        // real dirs (mirrored here exactly as NovaUpdate.applyActs does).
        for (a in verActs) when (a) {
            NovaUpdateCore.ReconcileAct.DELETE_STAGED -> realStaged.delete()
            NovaUpdateCore.ReconcileAct.DELETE_INSTALL_COPY -> installCopy.delete()
            else -> {}
        }
        check("L7 after the verified reconcile the staging re-list is EMPTY",
            (realStaging.list()?.size ?: -1) == 0, realStaging.list()?.toList())
        check("L8 the install copy is gone too", !installCopy.exists())
        check("L9 the marker is filled AT VERIFY TIME (the caller's now)",
            verLedger.roadProof?.versionCode == 145 && verLedger.roadProof?.verifiedAtMs == 4000L,
            verLedger.roadProof)
        check("L10 the slot is cleared after proof", verLedger.staged == null)

        // Terminal failure leaves the (already cleared) slot empty.
        val failed = NovaUpdateCore.onFetchFailed(cleared, "boom")
        check("L11 a failed fetch's ledger holds nothing staged", failed.staged == null && failed.lastOutcome.contains("left nothing behind"))

        // Ledger JSON round-trip.
        val round = NovaUpdateCore.ledgerFromJson(NovaUpdateCore.ledgerToJson(verLedger))
        check("L12 ledger JSON round-trips", round == verLedger, round)

        // ---------------------------------------------------- C: the cleanup key
        check("C1 cleanup locked on a fresh ledger", !NovaUpdateCore.cleanupUnlocked(NovaUpdateCore.Ledger()))
        check("C2 cleanup locked with a stage but no proof", !NovaUpdateCore.cleanupUnlocked(ledger.copy(roadProof = null)))
        check("C3 cleanup unlocked ONLY behind the filled marker", NovaUpdateCore.cleanupUnlocked(verLedger))
        check("C4 the refusal names the unproven road", NovaUpdateCore.cleanupRefusal(NovaUpdateCore.Ledger()).contains("has not proven itself"))
        check("C5 the Downloads goal carries its deletion scope",
            NovaUpdateCore.CLEANUP_GOAL_DOWNLOADS.contains("starts with \"Nova-\"") &&
                NovaUpdateCore.CLEANUP_GOAL_DOWNLOADS.contains("ends with \".apk\"") &&
                NovaUpdateCore.CLEANUP_GOAL_DOWNLOADS.contains("Do not delete, open, or rename anything else"))
        check("C6 the storage goal: cache only, data never",
            NovaUpdateCore.CLEANUP_GOAL_STORAGE.contains("Clear cache") &&
                NovaUpdateCore.CLEANUP_GOAL_STORAGE.contains("Never tap \"Clear storage\" or \"Clear data\""))
        check("C7 her update file-name scope",
            NovaUpdateCore.isHerUpdateFileName("Nova-v15.5.44-baked.apk") &&
                NovaUpdateCore.isHerUpdateFileName("Nova-v15.5.52-baked.apk") &&
                !NovaUpdateCore.isHerUpdateFileName("holiday-photo.jpg") &&
                !NovaUpdateCore.isHerUpdateFileName("SomeOtherApp.apk") &&
                !NovaUpdateCore.isHerUpdateFileName("Nova-notes.txt"))
        val status = NovaUpdateCore.statusLine(verLedger, emptyList())
        check("C8 status speaks the proven road", status.contains("has proven itself"), status)

        // ---------------------------------------------------- G: source pins
        fun src(rel: String): String = try { File(tree, rel).readText() } catch (e: Exception) { "" }
        val mainAct = src("project/src/com/nova/agent/NovaMainActivity.kt")
        check("G1 the reconcile sits beside the update guard",
            mainAct.contains("NovaSelfHeal.preUpdateGuard(applicationContext)") &&
                mainAct.contains("NovaUpdate.reconcileOnStart(applicationContext)"))
        val doors = src("project/src/com/nova/agent/NovaChatDoors.kt")
        check("G2 the install door finds staging",
            doors.contains("NovaUpdateCore.STAGING_DIR_NAME") && doors.contains("inStaging"))
        val brains = src("project/src/com/nova/agent/NovaBrains.kt")
        check("G3 the tool is registered (names, seat, both forms)",
            brains.contains("\"nova_update\"") && brains.contains("toolOaNovaUpdate()") && brains.contains("toolGNovaUpdate()"))
        val chat = src("project/src/com/nova/agent/NovaChat.kt")
        check("G4 the dispatch arm stands", chat.contains("\"nova_update\" ->") && chat.contains("NovaUpdate.runUpdateTool"))
        val upd = src("project/src/com/nova/agent/NovaUpdate.kt")
        check("G5 the cleanup modes refuse through the core's key",
            upd.contains("NovaUpdateCore.cleanupUnlocked") && upd.contains("NovaUpdateCore.cleanupRefusal"))
        check("G6 the terminal-failure branch deletes the partial + meta",
            upd.contains("engine.partialFile().delete()") && upd.contains("ENGINE_ID.meta"))
        val glueSection = upd.substringAfter("\nobject NovaUpdate {", "")
        check("G7 the marker's only writer is the reconcile transition (the glue never constructs it)",
            glueSection.isNotEmpty() && !glueSection.contains("RoadProof(") && glueSection.contains("NovaUpdateCore.reconcile"))

        finish()
    }
}
