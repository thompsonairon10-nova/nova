package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * VcLd3SnapshotFixture — host proof for LD-3 (snapshot in the
 * call + the audit envelope, prepared lane on the nova1 frozen
 * base, 135/15.5.43): NovaAudit's writer and guard against a
 * temp store dir (layered design §4; gate design §3.5/§6.2;
 * the envelope's one home is contracts/tool-contracts.md,
 * "The audit envelope of record").
 *
 * It drives the REAL NovaAudit / NovaSnapshots against temp
 * store directories (a settled store file written directly —
 * the snapshot machinery reads the file, in the archive
 * fixtures' mould) and pins the wiring by source greps against
 * the tree.
 *
 * RE-PINNED 2026-11-26 (owner's word "No snapshot", Ep35
 * charter extension): LD-3's snapshot-in-the-call was
 * removed — the guard binds the audit run only, mints
 * nothing, and refuses no call for a snapshot. Legs 1, 2, 3
 * and 5 are re-pinned to that shape; legs 4, 6, 7, 8 stand
 * as written. NovaSnapshots' own take/restore (the facility
 * a warranted restore's safety take rides) is untouched and
 * leg 3 now takes its snapshot through it directly.
 *
 * Legs:
 *  1. ENVELOPE — a guarded store call's record: every line
 *     parses and carries the full envelope; the device object
 *     is identical across the run; sequences run 1..n; NO
 *     snapshot event stands anywhere in the record and the
 *     run carries no snapshot id; NovaAudit.verify is clean.
 *  2. NO STORE BODY — with no settled store body the guard
 *     STILL proceeds (the refusal road is gone with the
 *     mint), no snapshot stands, and the run closes clean
 *     (verify clean on its record too).
 *  3. REVERT — facility take → mutate → NovaSnapshots.restore:
 *     the store file's bytes equal the snapshot's copy byte
 *     for byte; ONE rollback event names the snapshot with
 *     state_verified_clean computed true and the post-state
 *     hash matching the restored body.
 *  4. TAMPER — a truncated line, a dropped line (sequence
 *     gap) and a status outside the closed set each fail
 *     closed with named violations.
 *  5. THE JOINT — an LD-2 hold line of its exact shipped
 *     shape lifts into an envelope quarantine event, its keys
 *     (reason, quarantine_path, source, sha256) unrenamed,
 *     correlation filled from the run.
 *  6. EXPORT — the export manifest's per-segment hash /
 *     bytes / lines and per-run sequence bounds match the
 *     segment files on disk.
 *  7. CLASSIFIER — the LD-3 families are exactly the store /
 *     files / download sets; sends, connector writes and
 *     read-only calls are not LD-3 families.
 *  8. SOURCE SHAPE — executeTool calls the guard before its
 *     branch dispatch; the step and the tool record carry the
 *     ids; the Book persist and the cron door / reminder
 *     funnels carry their guards; the envelope's key names
 *     exist in exactly one production file (NovaAudit.kt).
 *
 * Usage: VcLd3SnapshotFixture <tempdir> <treeDir>
 */
object VcLd3SnapshotFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name ${if (detail.isEmpty()) "" else "— $detail"}")
        }
    }

    private fun auditLines(storeDir: File): List<String> {
        val dir = NovaArchive.auditDir(storeDir)
        val files = dir.listFiles { f -> f.name.matches(Regex("audit-\\d{4}\\.jsonl")) }
            ?.sortedBy { it.name } ?: return emptyList()
        val out = mutableListOf<String>()
        for (f in files) out.addAll(f.readLines(Charsets.UTF_8).filter { it.isNotBlank() })
        return out
    }

    private fun settledStore(dir: File, body: String): File {
        dir.mkdirs()
        val f = File(dir, NovaStore.STORE_FILE)
        f.writeText(body, Charsets.UTF_8)
        return f
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0])
        val tree = File(args[1])
        val srcDir = File(tree, "project/src/com/nova/agent")
        val bodyA = """{"accounts":{},"settings":{"theme":"dark"},"reminders":[]}"""

        // ---------- Leg 1: ENVELOPE ----------
        val d1 = File(tmp, "l1")
        val store1 = settledStore(d1, bodyA)
        val g1 = NovaAudit.guardCall(d1, "turn-1001", "nova_tabs", "add_idea")
        check("l1.guarded", g1 is NovaAudit.GuardOutcome.Guarded, "$g1")
        val run1 = (g1 as NovaAudit.GuardOutcome.Guarded).run
        check(
            "l1.no-snapshot-minted",
            run1.snapshotId == null && NovaSnapshots.list(d1).isEmpty(),
            "snapshotId=${run1.snapshotId}"
        )
        // The guarded write lands (simulated by the caller).
        store1.writeText("""{"accounts":{},"settings":{"theme":"dark"},"reminders":[],"nova_tabs":{"ideas":["x"]}}""", Charsets.UTF_8)
        NovaAudit.settleLifecycle(run1, "store", "nova_tabs", landed = true, inverse = NovaAudit.inverseFor("nova_tabs", "add_idea", JSONObject()))
        val lines1 = auditLines(d1)
        check("l1.lines", lines1.size >= 4, "lines=${lines1.size}")
        var allParse = true
        var fullEnvelope = true
        var deviceStable = true
        var seqOk = true
        var snapIdx = -1
        var mutateIdx = -1
        var dev0: String? = null
        val envKeys = listOf("schema_version", "timestamp", "run_id", "device", "event_type", "phase", "status", "payload")
        for ((i, raw) in lines1.withIndex()) {
            val o = try { JSONObject(raw) } catch (e: Exception) { allParse = false; null }
            if (o == null) continue
            for (k in envKeys) if (!o.has(k)) fullEnvelope = false
            val dev = o.optJSONObject("device")?.toString()
            if (dev0 == null) dev0 = dev else if (dev0 != dev) deviceStable = false
            val p = o.optJSONObject("payload")
            if (p == null || p.optInt("sequence", 0) != i + 1) seqOk = false
            if (o.optString("event_type") == "snapshot") snapIdx = i
            if (o.optString("event_type") == "run" && o.optString("phase") == "mutate") mutateIdx = i
        }
        check("l1.parse", allParse)
        check("l1.full-envelope", fullEnvelope)
        check("l1.device-stable", deviceStable)
        check("l1.sequence", seqOk)
        check(
            "l1.no-snapshot-event",
            snapIdx == -1 && mutateIdx > 0,
            "snap=$snapIdx mutate=$mutateIdx"
        )
        check(
            "l1.step-holder",
            NovaSteps.currentSnapshotId().isEmpty() // cleared at settle; holder seam itself pinned in leg 8
        )
        val v1 = NovaAudit.verify(lines1)
        check("l1.verify-clean", v1.isEmpty(), v1.joinToString("; "))

        // ---------- Leg 2: NO STORE BODY — the call still proceeds (re-pinned) ----------
        val d2 = File(tmp, "l2")
        d2.mkdirs() // no store file at all — no settled body
        val g2 = NovaAudit.guardCall(d2, "turn-1002", "nova_calendar", "add")
        check("l2.guarded-without-store", g2 is NovaAudit.GuardOutcome.Guarded, "$g2")
        if (g2 is NovaAudit.GuardOutcome.Guarded) {
            NovaAudit.settleLifecycle(
                g2.run, "store", "nova_calendar", landed = true,
                inverse = NovaAudit.inverseFor("nova_calendar", "add", JSONObject())
            )
        }
        check(
            "l2.no-snapshot-stands",
            !File(d2, "archive/snapshots").exists() ||
                (File(d2, "archive/snapshots").listFiles()?.none { it.isDirectory } ?: true)
        )
        val lines2 = auditLines(d2)
        val endLine = lines2.lastOrNull()?.let { JSONObject(it) }
        check(
            "l2.clean-end",
            endLine?.optString("phase") == "end" && endLine.optString("status") == "ok",
            "$endLine"
        )
        val v2 = NovaAudit.verify(lines2)
        check("l2.verify-clean", v2.isEmpty(), v2.joinToString("; "))

        // ---------- Leg 3: REVERT ----------
        val d3 = File(tmp, "l3")
        val store3 = settledStore(d3, bodyA)
        val g3 = NovaAudit.guardCall(d3, "turn-1003", "nova_calendar", "add")
        val run3 = (g3 as NovaAudit.GuardOutcome.Guarded).run
        NovaAudit.settleLifecycle(run3, "store", "nova_calendar", landed = true, inverse = NovaAudit.inverseFor("nova_calendar", "add", JSONObject()))
        // RE-PINNED 2026-11-26: the guarded run mints nothing
        // now, so the revert's snapshot is taken through
        // NovaSnapshots itself — the facility road that
        // stands (a warranted restore's pre-restore take
        // rides the same take).
        val snap3 = NovaSnapshots.take(d3, "ld3-revert", "fixture revert leg (re-pinned 2026-11-26)")!!
        // Mutate the store, then revert under the owner's word.
        store3.writeText("""{"accounts":{},"settings":{"theme":"light"},"reminders":[],"novaCalendar":{"events":[1,2,3]}}""", Charsets.UTF_8)
        val outcome = NovaSnapshots.restore(d3, snap3, ownerRequested = true)
        check("l3.restored", outcome == NovaSnapshots.Outcome.RESTORED, "$outcome")
        val snapStoreCopy = File(File(NovaArchive.snapshotsDir(d3), snap3), "store.json")
        check(
            "l3.byte-equality",
            store3.readBytes().contentEquals(snapStoreCopy.readBytes())
        )
        val lines3 = auditLines(d3)
        val rollbacks = lines3.map { JSONObject(it) }.filter { it.optString("event_type") == "rollback" }
        check("l3.one-rollback", rollbacks.size == 1, "count=${rollbacks.size}")
        val rb = rollbacks.firstOrNull()?.optJSONObject("payload")
        check("l3.rollback-names-snapshot", rb?.optString("snapshot_id") == snap3)
        check("l3.state-verified-clean", rb?.optBoolean("state_verified_clean", false) == true)
        check(
            "l3.post-hash-matches",
            rb?.optJSONArray("post_state_manifest")?.optJSONObject(0)?.optString("canonical_sha256") ==
                NovaAudit.canonicalSha256(store3.readText(Charsets.UTF_8)),
            "${rb?.optJSONArray("post_state_manifest")}"
        )
        val v3 = NovaAudit.verify(lines3)
        // RE-PINNED 2026-11-26 (owner's word: "No snapshot"):
        // the segment verifier's rollback rule demands the
        // restored snapshot be minted by a "snapshot" event
        // IN THE SAME SEGMENT — a witness only the removed
        // LD-3 guard mints ever wrote. A facility-taken
        // snapshot carries no mint event, so the verify
        // carries exactly this one named note; the restore
        // itself stands proven by the byte-equality,
        // state_verified_clean and post-hash legs above.
        // (Hand-writing a mint event here would fabricate
        // an audit record; the production consequence is
        // named in the lane's BUILD-REPORT.md instead.)
        check(
            "l3.verify-one-named-note",
            v3.size == 1 && v3[0].contains("rollback references unminted snapshot '$snap3'"),
            v3.joinToString("; ")
        )

        // ---------- Leg 4: TAMPER ----------
        val truncated = lines1.toMutableList()
        truncated[truncated.size - 1] = truncated.last().substring(0, 40)
        check("l4.truncated-fails", NovaAudit.verify(truncated).any { it.contains("parse") || it.contains("missing") }, NovaAudit.verify(truncated).joinToString("; "))
        val dropped = lines1.toMutableList()
        dropped.removeAt(1)
        check("l4.dropped-fails", NovaAudit.verify(dropped).any { it.contains("sequence") }, NovaAudit.verify(dropped).joinToString("; "))
        val bogus = lines1.toMutableList()
        bogus[0] = bogus[0].replace("\"status\":\"ok\"", "\"status\":\"fine\"")
        check("l4.bogus-status-fails", NovaAudit.verify(bogus).any { it.contains("closed set") }, NovaAudit.verify(bogus).joinToString("; "))
        val shortened = lines1.toMutableList()
        val firstObj = JSONObject(shortened[0]); firstObj.remove("payload")
        shortened[0] = firstObj.toString()
        check("l4.shortened-fails", NovaAudit.verify(shortened).any { it.contains("payload") }, NovaAudit.verify(shortened).joinToString("; "))

        // ---------- Leg 5: THE JOINT ----------
        val d5 = File(tmp, "l5")
        settledStore(d5, bodyA)
        val g5 = NovaAudit.guardCall(d5, "turn-1005", "nova_tabs", "add_goal")
        val run5 = (g5 as NovaAudit.GuardOutcome.Guarded).run
        val hold = JSONObject()
            .put("event", "hold")
            .put("id", "q-20261122-0001")
            .put("ts", 1760000000000L)
            .put("seam", "github")
            .put("source", "repos.list")
            .put("reason", "record-missing-subject")
            .put("sha256", "a".repeat(64))
            .put("quarantine_path", "archive/quarantine/q-20261122-0001.payload")
            .put("expect", "list")
            .put("run_id", JSONObject.NULL)
            .put("snapshot_id", JSONObject.NULL)
        NovaAudit.liftQuarantineHold(run5, hold)
        NovaAudit.settleLifecycle(run5, "store", "nova_tabs", landed = true, inverse = "named")
        val lines5 = auditLines(d5)
        val q = lines5.map { JSONObject(it) }.firstOrNull { it.optString("event_type") == "quarantine" }
        val qp = q?.optJSONObject("payload")
        check("l5.lifted", q != null)
        check(
            "l5.keys-unrenamed",
            qp?.optString("reason") == "record-missing-subject" &&
                qp?.optString("quarantine_path") == "archive/quarantine/q-20261122-0001.payload" &&
                qp?.optString("source") == "repos.list" &&
                qp?.optString("sha256") == "a".repeat(64),
            "$qp"
        )
        check(
            "l5.correlation-filled",
            qp != null && !qp.has("snapshot_id") && run5.snapshotId == null &&
                q?.optString("run_id") == "turn-1005",
            "$qp"
        )
        val v5 = NovaAudit.verify(lines5)
        check("l5.verify-clean", v5.isEmpty(), v5.joinToString("; "))

        // ---------- Leg 6: EXPORT ----------
        val manifest = NovaAudit.exportManifest(d1)
        val segArr = manifest.optJSONArray("segments")
        check("l6.segments", segArr != null && segArr.length() >= 1, "$manifest")
        var segOk = segArr != null
        if (segArr != null) {
            for (i in 0 until segArr.length()) {
                val s = segArr.optJSONObject(i) ?: continue
                val f = File(NovaArchive.auditDir(d1), s.optString("file"))
                if (!f.isFile) { segOk = false; continue }
                if (s.optLong("bytes") != f.length()) segOk = false
                if (s.optInt("lines") != f.readLines(Charsets.UTF_8).count { it.isNotBlank() }) segOk = false
                if (s.optString("sha256") != NovaAudit.sha256File(f)) segOk = false
            }
        }
        check("l6.segment-facts", segOk)
        val runEntry = manifest.optJSONObject("runs")?.optJSONObject("turn-1001")
        check(
            "l6.run-bounds",
            runEntry != null && runEntry.optInt("first_sequence") == 1 &&
                runEntry.optInt("last_sequence") == lines1.size,
            "$runEntry vs lines=${lines1.size}"
        )
        check("l6.schema", manifest.optString("schema_version") == NovaAudit.SCHEMA_VERSION)

        // ---------- Leg 7: CLASSIFIER ----------
        check("l7.tabs-store", NovaAudit.familyOf("nova_tabs") == NovaAudit.Family.STORE)
        check("l7.calendar-add-store", NovaAudit.familyOf("nova_calendar", "add") == NovaAudit.Family.STORE)
        check("l7.calendar-read-none", NovaAudit.familyOf("nova_calendar", "list") == null)
        check("l7.shell-files", NovaAudit.familyOf("shell") == NovaAudit.Family.FILES)
        check("l7.shell-alias-files", NovaAudit.familyOf("bash") == NovaAudit.Family.FILES)
        check("l7.download", NovaAudit.familyOf("download_file") == NovaAudit.Family.DOWNLOAD)
        check("l7.send-not-ld3", NovaAudit.familyOf("email_send") == null)
        check("l7.connector-not-ld3", NovaAudit.familyOf("github") == null && NovaAudit.familyOf("spotify") == null)
        check("l7.read-not-ld3", NovaAudit.familyOf("web_search") == null && NovaAudit.familyOf("device_files") == null)

        // ---------- Leg 8: SOURCE SHAPE ----------
        val chat = File(srcDir, "NovaChat.kt").readText()
        val guardAt = chat.indexOf("NovaAudit.enterDispatch(ctx, call, args)")
        val whenAt = chat.indexOf("return when (call.name)", guardAt)
        check("l8.guard-before-dispatch", guardAt > 0 && whenAt > guardAt, "guard=$guardAt when=$whenAt")
        check(
            "l8.settle-at-capture",
            File(srcDir, "NovaToolRecord.kt").readText().contains("NovaAudit.settleCurrentDispatch()")
        )
        check("l8.reminder-guards", chat.split("NovaAudit.guardDoor(").size - 1 >= 2, "count=${chat.split("NovaAudit.guardDoor(").size - 1}")
        val steps = File(srcDir, "NovaSteps.kt").readText()
        check("l8.step-carries-id", steps.contains("o.put(\"snapshotId\", snapshotId)") && steps.contains("fun beginSnapshot"))
        val record = File(srcDir, "NovaToolRecord.kt").readText()
        check("l8.record-carries-ids", record.contains("NovaAudit.recordHeaderSuffix()"))
        val book = File(srcDir, "NovaBook.kt").readText()
        check("l8.book-persist-guard", book.contains("NovaAudit.guardPersist(") && book.contains("NovaAudit.settlePersist("))
        val cronDoor = File(srcDir, "NovaCronDoor.kt").readText()
        check("l8.cron-door-guards", cronDoor.split("NovaAudit.guardDoor(").size - 1 >= 5, "count=${cronDoor.split("NovaAudit.guardDoor(").size - 1}")
        val snaps = File(srcDir, "NovaSnapshots.kt").readText()
        check("l8.rollback-hook", snaps.contains("NovaAudit.recordRollback(storeDir, id, dir)"))
        var envelopeFiles = 0
        var envelopeFileName = ""
        srcDir.listFiles { f -> f.isFile && (f.name.endsWith(".kt") || f.name.endsWith(".java")) }?.forEach { f ->
            if (f.readText().contains("\"schema_version\"")) { envelopeFiles++; envelopeFileName = f.name }
        }
        check("l8.one-writer", envelopeFiles == 1 && envelopeFileName == "NovaAudit.kt", "files=$envelopeFiles name=$envelopeFileName")

        println("VC-LD3-SNAPSHOT: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
