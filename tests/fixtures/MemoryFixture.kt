package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * MemoryFixture — host proof for G14 (vc60): the owner's Memory
 * hand-controls + timestamped saves / rollback orders
 * (2026-11-14: ADD / EDIT / DELETE by hand, timestamped
 * snapshots + rollback; device verdict on vc59: no edit, no
 * delete, rollback doesn't work, saves/memories show no
 * date+time, saves carry no delete).
 *
 * It drives the REAL store paths host-side, exactly as
 * SelfHealFixture drives NovaStore (initForAccount /
 * switchToAccount, real file, real saveNow, real snapshot
 * files), through the dir-based seams NovaStore grew for this
 * gate (snapshotsIn / restoreSnapshotFrom / deleteSnapshotIn /
 * snapshotNow — the Context APIs delegate to them; the host
 * harness cannot construct an Android Context):
 *  - MUTATE: add A, saveNow, snapshotNow → exactly 1 snapshot,
 *    its file exists, parses, and holds A.
 *  - EDIT + ADD: A → A2 with an `updated` stamp, plus B,
 *    saveNow, snapshotNow → 2 snapshots, newest first, the
 *    newest body holding A2 + B.
 *  - TIMESTAMPS: every memory record (store + both snapshot
 *    files) has ts > 0; the edited record has updated >= ts;
 *    every snapshot entry has ts > 0 and bytes > 0.
 *  - ROLLBACK: restoreSnapshotFrom(first) → the store is
 *    exactly [A] in RAM AND re-read from the on-disk file, and
 *    a pre-rollback snapshot exists whose body contains B
 *    (rollback is reversible — the forced pre-rollback write).
 *  - SNAPSHOT DELETE: deleteSnapshotIn true → file gone, list
 *    shrinks; restoring the deleted save now returns false;
 *    deleting it again returns false.
 *  - AUTOMATIC DISCIPLINE REGRESSION: on a fresh account, two
 *    different-body saveNow calls inside one minute produce
 *    exactly ONE automatic snapshot (the minute gate is
 *    intact — the automatic path did not become
 *    snapshot-per-save).
 *  - SOURCE GREPS: the renderer's date line, the edit stamp,
 *    the inline (not append-to-end) edit handler, the
 *    rollback page's deleteSnapshot call, and NovaStore's
 *    seams + pre-rollback write. (Inline PLACEMENT on screen
 *    is not host-provable; the device gate in
 *    work/investigate-memory.md §6 is the final gate.)
 *
 * Usage: MemoryFixture <tempdir> <srcdir>
 */
object MemoryFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun memories(): JSONArray =
        NovaStore.store().optJSONArray("memories") ?: JSONArray()

    private fun memoryById(id: String): JSONObject? {
        val arr = memories()
        for (i in 0 until arr.length()) {
            val m = arr.optJSONObject(i) ?: continue
            if (m.optString("id", "") == id) return m
        }
        return null
    }

    private fun snapshotBody(storeDir: File, ts: Long): JSONObject? {
        val f = File(File(storeDir, "snapshots"), "$ts.json")
        if (!f.exists()) return null
        return try {
            JSONObject(f.readText(Charsets.UTF_8))
        } catch (e: Exception) {
            null
        }
    }

    private fun bodyHasMemoryText(body: JSONObject, text: String): Boolean {
        val arr = body.optJSONArray("memories") ?: return false
        for (i in 0 until arr.length()) {
            if (arr.optJSONObject(i)?.optString("text") == text) return true
        }
        return false
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        val srcDir = File(args[1])

        // ---------- mutate: add A, save, explicit snapshot ----------
        NovaStore.initForAccount(dir, "fxmem")
        val storeDir = NovaStore.currentFile()!!.parentFile!!
        val t1 = System.currentTimeMillis()
        memories().put(JSONObject().put("id", "fx-a").put("text", "A").put("ts", t1))
        NovaStore.saveNow()
        NovaStore.snapshotNow()
        val snaps1 = NovaStore.snapshotsIn(storeDir)
        check("one snapshot after add A + saveNow + snapshotNow", snaps1.size == 1)
        val firstTs = if (snaps1.isNotEmpty()) snaps1[0].optLong("ts") else 0L
        check("first snapshot entry ts > 0", firstTs > 0)
        check("first snapshot entry bytes > 0", snaps1.isNotEmpty() && snaps1[0].optLong("bytes") > 0)
        val firstBody = snapshotBody(storeDir, firstTs)
        check("first snapshot file exists and parses", firstBody != null)
        check(
            "first snapshot body holds exactly memory A",
            firstBody != null && (firstBody.optJSONArray("memories")?.length() ?: 0) == 1 &&
                bodyHasMemoryText(firstBody, "A")
        )

        // ---------- edit A (stamp updated) + add B, snapshot again ----------
        val a = memoryById("fx-a")
        check("memory A present for the edit", a != null)
        a?.put("text", "A2")
        a?.put("updated", System.currentTimeMillis())
        memories().put(JSONObject().put("id", "fx-b").put("text", "B").put("ts", System.currentTimeMillis()))
        NovaStore.saveNow()
        NovaStore.snapshotNow()
        val snaps2 = NovaStore.snapshotsIn(storeDir)
        check("two snapshots after edit + add B + snapshotNow", snaps2.size == 2)
        check(
            "snapshots listed newest first",
            snaps2.size == 2 && snaps2[0].optLong("ts") > snaps2[1].optLong("ts")
        )
        check("oldest snapshot is still the first one", snaps2.size == 2 && snaps2[1].optLong("ts") == firstTs)
        val newestTs = if (snaps2.isNotEmpty()) snaps2[0].optLong("ts") else 0L
        val newestBody = snapshotBody(storeDir, newestTs)
        check(
            "newest snapshot body holds A2 + B",
            newestBody != null && (newestBody.optJSONArray("memories")?.length() ?: 0) == 2 &&
                bodyHasMemoryText(newestBody, "A2") && bodyHasMemoryText(newestBody, "B")
        )

        // ---------- timestamp assertions ----------
        var storeTsOk = memories().length() == 2
        for (i in 0 until memories().length()) {
            val m = memories().optJSONObject(i) ?: continue
            if (m.optLong("ts") <= 0) storeTsOk = false
        }
        check("every store memory record has ts > 0", storeTsOk)
        val edited = memoryById("fx-a")
        check(
            "edited record carries updated >= ts",
            edited != null && edited.optLong("updated", 0) >= edited.optLong("ts") && edited.optLong("updated", 0) > 0
        )
        var snapEntriesOk = snaps2.size == 2
        for (s in snaps2) {
            if (s.optLong("ts") <= 0 || s.optLong("bytes") <= 0) snapEntriesOk = false
        }
        check("every snapshot entry has ts > 0 and bytes > 0", snapEntriesOk)
        var snapBodiesTsOk = true
        for (s in snaps2) {
            val body = snapshotBody(storeDir, s.optLong("ts")) ?: continue
            val arr = body.optJSONArray("memories") ?: continue
            for (i in 0 until arr.length()) {
                if ((arr.optJSONObject(i)?.optLong("ts") ?: 0) <= 0) snapBodiesTsOk = false
            }
        }
        check("every memory record in both snapshot files has ts > 0", snapBodiesTsOk)

        // ---------- rollback to the first snapshot ----------
        val restored = NovaStore.restoreSnapshotFrom(storeDir, firstTs)
        check("restoreSnapshotFrom(first) returns true", restored)
        check(
            "in-RAM store after rollback is exactly [A]",
            memories().length() == 1 && memories().optJSONObject(0)?.optString("text") == "A"
        )
        val diskBody = try {
            JSONObject(NovaStore.currentFile()!!.readText(Charsets.UTF_8))
        } catch (e: Exception) {
            null
        }
        val diskMems = diskBody?.optJSONArray("memories")
        check(
            "on-disk store file after rollback is exactly [A] (restore persisted, not just RAM)",
            diskMems != null && diskMems.length() == 1 && diskMems.optJSONObject(0)?.optString("text") == "A"
        )
        val snapsAfterRollback = NovaStore.snapshotsIn(storeDir)
        var preRollbackFound = false
        for (s in snapsAfterRollback) {
            val body = snapshotBody(storeDir, s.optLong("ts")) ?: continue
            if (bodyHasMemoryText(body, "B")) preRollbackFound = true
        }
        check(
            "a pre-rollback snapshot exists whose body contains B (rollback is reversible)",
            preRollbackFound
        )
        check(
            "rollback added exactly the pre-rollback snapshot",
            snapsAfterRollback.size == snaps2.size + 1
        )

        // ---------- snapshot delete ----------
        val countBeforeDelete = NovaStore.snapshotsIn(storeDir).size
        check("deleteSnapshotIn(first) returns true", NovaStore.deleteSnapshotIn(storeDir, firstTs))
        check(
            "deleted snapshot file is gone",
            !File(File(storeDir, "snapshots"), "$firstTs.json").exists()
        )
        check(
            "snapshot list shrinks by one after delete",
            NovaStore.snapshotsIn(storeDir).size == countBeforeDelete - 1
        )
        check(
            "restoring a deleted snapshot returns false",
            !NovaStore.restoreSnapshotFrom(storeDir, firstTs)
        )
        check(
            "deleting the same snapshot again returns false",
            !NovaStore.deleteSnapshotIn(storeDir, firstTs)
        )

        // ---------- automatic discipline regression (fresh account) ----------
        NovaStore.switchToAccount(dir, "fxmem-auto")
        val autoDir = NovaStore.currentFile()!!.parentFile!!
        memories().put(JSONObject().put("id", "fx-x").put("text", "X").put("ts", System.currentTimeMillis()))
        NovaStore.saveNow()
        memories().put(JSONObject().put("id", "fx-y").put("text", "Y").put("ts", System.currentTimeMillis()))
        NovaStore.saveNow()
        check(
            "two different-body saveNow calls inside one minute = exactly one automatic snapshot",
            NovaStore.snapshotsIn(autoDir).size == 1
        )

        // ---------- source-grep proofs ----------
        val settings2File = File(srcDir, "com/nova/agent/NovaSettings2.kt")
        check("NovaSettings2.kt present for the grep proofs", settings2File.exists())
        val settings2 = if (settings2File.exists()) settings2File.readText(Charsets.UTF_8) else ""
        val renderStart = settings2.indexOf("fun renderMemories")
        // vc73 Amendment 12: memoryPage was deleted with Settings;
        // renderMemories is now NovaSettings2's last function, so the
        // region runs to end of file when the old delimiter is absent.
        val renderEnd = if (renderStart >= 0) settings2.indexOf("fun memoryPage", renderStart).let { if (it >= 0) it else settings2.length } else -1
        val renderRegion =
            if (renderStart >= 0 && renderEnd > renderStart) settings2.substring(renderStart, renderEnd) else ""
        check("renderMemories region found", renderRegion.isNotEmpty())
        check(
            "renderMemories renders a memory date+time via fmtTs applied to the memory ts",
            renderRegion.contains("fmtTs(m.optLong(\"ts\"))")
        )
        check(
            "renderMemories renders the edited stamp via fmtTs(updated)",
            renderRegion.contains("fmtTs(updated)")
        )
        check(
            "edit save stamps updated = now",
            renderRegion.contains("put(\"updated\", System.currentTimeMillis())")
        )
        check(
            "edit save secret-scans like Add (NovaSecrets.scan in renderMemories, twice: add + edit)",
            renderRegion.split("NovaSecrets.scan").size - 1 >= 2
        )
        val editHandlerStart = renderRegion.indexOf("edit.setOnClickListener")
        val editHandlerEnd =
            if (editHandlerStart >= 0) renderRegion.indexOf("row.addView(edit)", editHandlerStart) else -1
        val editHandler =
            if (editHandlerStart >= 0 && editHandlerEnd > editHandlerStart) {
                renderRegion.substring(editHandlerStart, editHandlerEnd)
            } else {
                ""
            }
        check(
            "edit handler only arms state (sets editingId) — it no longer appends the editor to the page end",
            editHandler.isNotEmpty() && editHandler.contains("editingId = id") && !editHandler.contains("addView")
        )
        // Memory build 52 re-pin (pre-freeze correction; the
        // memory law restructured the page — records group
        // under day tabs and every deletion routes through
        // the vault seam, owner's orders 2026-11-22 18:46 +
        // 20:38 EST): the editor half of the original pin
        // stands exactly as written (the editor is still
        // built and added inline in render order); the
        // delete Yes now hands the armed id to the vault
        // seam, which resolves it by id — the guarantee the
        // old pin protected (deletion by id, never by stale
        // index) stands, one seam down.
        check(
            "editor is drawn inline during render under the armed memory (editingId == id, editor added in render order)",
            renderRegion.contains("editingId == id") && renderRegion.contains("inner.addView(editor)")
        )
        check(
            "delete Yes resolves the record by id at tap time (through the vault seam)",
            renderRegion.contains("armedDeleteId") &&
                renderRegion.contains("deleteMemoryById")
        )
        val rollbackStart = settings2.indexOf("fun rollbackPage")
        val rollbackEnd = if (rollbackStart >= 0) settings2.indexOf("fun accountPage", rollbackStart) else -1
        val rollbackRegion =
            if (rollbackStart >= 0 && rollbackEnd > rollbackStart) settings2.substring(rollbackStart, rollbackEnd) else ""
        // vc73 Amendment 12 (W9 item 4): the rollback PAGE is deleted
        // with Settings, but the snapshot machinery is KEPT — its live
        // door is NovaSelfHeal's recovery (it reads the snapshot store
        // and restores the newest good snapshot). The page pins below
        // are replaced by the absence pin + the consumer pin; the
        // NovaStore machinery pins that follow stand as they were.
        check("rollbackPage is GONE from NovaSettings2 (deleted with Settings)", rollbackRegion.isEmpty())
        check(
            "the snapshot machinery's live consumer stands: NovaSelfHeal reads the store's snapshots and restores the newest good one",
            File(srcDir, "com/nova/agent/NovaSelfHeal.kt").readText(Charsets.UTF_8)
                .let { it.contains("newestGoodSnapshot") && it.contains("installMigratedState") }
        )
        val storeFile = File(srcDir, "com/nova/agent/NovaStore.kt")
        check("NovaStore.kt present for the grep proofs", storeFile.exists())
        val storeText = if (storeFile.exists()) storeFile.readText(Charsets.UTF_8) else ""
        check(
            "NovaStore carries the dir-based seams + snapshotNow + the Context deleteSnapshot",
            storeText.contains("fun snapshotsIn(") && storeText.contains("fun restoreSnapshotFrom(") &&
                storeText.contains("fun deleteSnapshotIn(") && storeText.contains("fun snapshotNow()") &&
                storeText.contains("fun deleteSnapshot(")
        )
        val restoreStart = storeText.indexOf("fun restoreSnapshotFrom(")
        val restoreRegion =
            if (restoreStart >= 0) {
                storeText.substring(restoreStart, minOf(restoreStart + 2200, storeText.length))
            } else {
                ""
            }
        // BUILD 79 FREEZE RE-PIN (vc171, 2026-11-26; gate-expectation fence,
        // parent sign-off SO-171-2 named in FREEZE-PREP-REPORT.md): the probe
        // follows the call's current form. The Episode 35 rollback-details set
        // gave forceSnapshot its why argument — the pre-rollback take now
        // records "taken so a rollback could be undone" into the snapshot-meta
        // sidecar as it is written — so the call stands multi-line with the
        // why as its third argument. The leg's intent is unchanged and the
        // probe is strengthened, not relaxed: the call must stand BEFORE the
        // swap AND carry its recorded why.
        val preIdx = restoreRegion.indexOf("forceSnapshot(")
        val swapIdx = restoreRegion.indexOf("root = state")
        check(
            "restoreSnapshotFrom force-writes the pre-rollback snapshot BEFORE swapping root",
            preIdx >= 0 && swapIdx > preIdx &&
                restoreRegion.contains("taken so a rollback could be undone")
        )
        check(
            "restoreSnapshotFrom refreshes the snapshot bookkeeping after restore",
            restoreRegion.contains("lastSnapshotBody = root.toString()") &&
                restoreRegion.contains("lastSnapshotAt = System.currentTimeMillis()")
        )

        // ---------- memory build 52: the snapshot byte cap ----------
        // Nine ~9 MB bodies: the whole-store snapshot stack
        // must stay within SNAPSHOT_CAP_BYTES (64 MB) while
        // the 100-count cap also holds, and the newest
        // snapshot must still restore.
        NovaStore.switchToAccount(dir, "fxmem-cap")
        val capDir = NovaStore.currentFile()!!.parentFile!!
        val pad = "x".repeat(9 * 1024 * 1024)
        var capOk = true
        for (i in 1..9) {
            // Each round REPLACES the record set, so every
            // snapshot body is ~9 MB (accumulating rounds
            // would make the newest snapshot alone exceed
            // the cap — that shape is the floor leg below).
            val mems = memories()
            while (mems.length() > 0) mems.remove(0)
            mems.put(JSONObject().put("id", "cap-$i").put("text", pad + i).put("ts", System.currentTimeMillis()))
            NovaStore.saveNow()
            if (!NovaStore.snapshotBackupNow()) capOk = false
        }
        val capSnaps = NovaStore.snapshotsIn(capDir)
        val capBytes = File(capDir, "snapshots").listFiles()?.sumOf { it.length() } ?: 0L
        check(
            "snapshot byte cap: 9 x ~9MB bodies keep the stack within the cap and the count cap",
            capOk && capBytes <= NovaStore.SNAPSHOT_CAP_BYTES && capSnaps.size in 6..7 && capSnaps.size <= 100
        )
        check(
            "snapshot byte cap: the newest snapshot still restores",
            capSnaps.isNotEmpty() && NovaStore.restoreSnapshotFrom(capDir, capSnaps.first().optLong("ts"))
        )
        // The floor: a single snapshot larger than the whole
        // cap is KEPT — the newest always survives, so the
        // stack never prunes itself to nothing.
        NovaStore.switchToAccount(dir, "fxmem-floor")
        val floorDir = NovaStore.currentFile()!!.parentFile!!
        val floorSnapDir = File(floorDir, "snapshots").apply { mkdirs() }
        val futureTs = System.currentTimeMillis() + 86_400_000L
        File(floorSnapDir, "$futureTs.json").writeBytes(ByteArray(70 * 1024 * 1024) { 'y'.code.toByte() })
        NovaStore.snapshotBackupNow()
        check(
            "snapshot floor: the newest survives even when it alone exceeds the cap",
            NovaStore.snapshotsIn(floorDir).any { it.optLong("ts") == futureTs }
        )

        if (failures == 0) {
            println("MEMORY FIXTURE: ALL PASS")
        } else {
            println("MEMORY FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
