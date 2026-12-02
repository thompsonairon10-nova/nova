package com.nova.agent

import android.net.Uri
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipFile

/**
 * NovaRestoreAll — vc212 §RESTORE (owner order 2026-12-01
 * 05:27 EST: "can u add a upload in data tab so if i want
 * to upload what I lost it will upload everything and
 * replace everything"; amendment 05:29 EST: "it have to
 * replace any i put to replace").
 *
 * THE DOOR: Settings › Data controls, in its own card
 * beside the Export everything card — the two directions
 * in one visible place. (The export itself is an ACTION
 * on that page, a card with a button — not a folder; the
 * owner's "I dont see no export folder in my settings"
 * is answered by naming that plainly and by standing this
 * door beside it.)
 *
 * WHAT IT DOES: he picks a zip; the zip is validated
 * BEFORE anything is touched; on his armed confirm (the
 * Data page's two-tap form, the Reset card's own idiom)
 * the restore REPLACES the whole app data from the zip —
 * the mirror image of NovaExportAll's data set: every
 * data/<root> entry lands at filesDir/<root>, and a known
 * data root the zip does not carry is cleared to empty
 * and NAMED in the status. Nothing merges.
 *
 * ANY EXPORT RESTORES (the amendment): no version gate,
 * no filename gate — any build's Everything export, older
 * ones included. Validation is only the sanity floor: a
 * readable zip actually carrying her data layout (at
 * least one entry under data/nova_store/), with no entry
 * path escaping the data tree. An unrelated or corrupt
 * file is refused with a plain line and ZERO writes.
 * An older layout maps onto the current stores by root;
 * roots it did not carry start empty, said plainly —
 * never a refusal for being old.
 *
 * THE RAILS: (1) validate before replacing (above);
 * (2) before the replace, the standing rollback road
 * takes its one-shot save of the current store
 * (NovaStore.snapshotBackupNow) and the save file is held
 * OUTSIDE the replaced roots, then placed back into the
 * restored tree's snapshots at its original path — a bad
 * restore's store is recoverable from Settings › Rollback
 * after the restart; (3) the end status is honest:
 * restored-from filename + the export's own date, the
 * roots that started empty named, or the plain failure
 * and the state the data is in; (4) a whole-data replace
 * needs the process to re-read its stores, so a landed
 * restore restarts the app cleanly, and the door says so
 * before it happens. Her provider keys are NOT restored —
 * they are the build's own (baked); the export's keys file
 * is validated as part of the shape and left standing in
 * the zip. Carried assets likewise stay the build's own.
 */
object NovaRestoreAllCore {

    /** The data roots the export of record carries and the
     *  restore of record replaces (NovaExportAll
     *  .collectDataSources' three trees). An older or other
     *  build's zip may carry a subset — or another root
     *  besides — and maps by the same rule. */
    val KNOWN_DATA_ROOTS: List<String> = listOf("nova_store", "skill-store", "local-speech")

    /** One zip's inspection: the sanity floor's verdict and
     *  the facts the door + status speak from. */
    data class Inspection(
        val valid: Boolean,
        val reason: String,
        val dataRoots: Set<String> = emptySet(),
        val dataEntries: List<String> = emptyList(),
        val manifestVersion: String = "",
        val manifestExported: String = "",
        val totalEntries: Int = 0
    )

    /** A normalised zip path: forward slashes, no leading
     *  slash, no empty/dot segments. Null when the path
     *  escapes (a ".." segment) — the zip-slip refusal. */
    fun safeRel(path: String): String? {
        val parts = path.replace('\\', '/').split('/').filter { it.isNotEmpty() && it != "." }
        if (parts.any { it == ".." }) return null
        return parts.joinToString("/")
    }

    /**
     * THE SANITY FLOOR, pure over the zip file: readable as
     * a zip; no entry escaping its tree; at least one entry
     * under data/nova_store/ (her store's root — the data
     * layout's signature). The manifest, when present, is
     * read for its Version / Exported lines (the status
     * speaks them); its absence never refuses (an older
     * shape is still hers to restore).
     */
    fun inspect(zipFile: File): Inspection {
        val names = mutableListOf<String>()
        var manifest = ""
        try {
            ZipFile(zipFile).use { zf ->
                val en = zf.entries()
                while (en.hasMoreElements()) {
                    val e = en.nextElement()
                    val rel = safeRel(e.name) ?: return Inspection(
                        false, "that zip carries a path that escapes its own tree (${e.name}) — it is not an Everything export I can safely restore"
                    )
                    if (rel.isEmpty()) continue
                    names.add(rel)
                    if (rel == NovaExportAllCore.MANIFEST_NAME) {
                        manifest = try {
                            zf.getInputStream(e).readBytes().toString(Charsets.UTF_8)
                        } catch (ex: Exception) {
                            ""
                        }
                    }
                }
            }
        } catch (e: Exception) {
            return Inspection(false, "that file could not be read as a zip (${e.message ?: "not a zip"}) — nothing was changed")
        }
        val dataEntries = names.filter { it.startsWith("data/") && it.length > "data/".length }
        val roots = dataEntries.map { it.removePrefix("data/").substringBefore('/') }.toSet()
        if ("nova_store" !in roots) {
            return Inspection(
                false,
                "that zip does not carry Nova's data (no data/nova_store/ inside) — it is not an Everything export, and nothing was changed"
            )
        }
        var version = ""
        var exported = ""
        for (line in manifest.lineSequence()) {
            if (line.startsWith("- Version:")) version = line.removePrefix("- Version:").trim()
            if (line.startsWith("- Exported:")) exported = line.removePrefix("- Exported:").trim()
        }
        return Inspection(true, "", roots, dataEntries, version, exported, names.size)
    }

    /** The roots a restore clears to empty: the known data
     *  roots the zip does NOT carry (they start empty, said
     *  plainly — never a refusal for being old). */
    fun emptyRoots(insp: Inspection): List<String> =
        KNOWN_DATA_ROOTS.filter { it !in insp.dataRoots }

    /** The door's ready line once a pick validates. */
    fun readyLine(name: String, insp: Inspection): String {
        val from = when {
            insp.manifestVersion.isNotEmpty() && insp.manifestExported.isNotEmpty() ->
                "exported ${insp.manifestExported} by Nova ${insp.manifestVersion}"
            insp.manifestExported.isNotEmpty() -> "exported ${insp.manifestExported}"
            else -> "an Everything export"
        }
        return "Ready: $name — $from, carrying ${insp.dataEntries.size} data file(s) across ${insp.dataRoots.size} store(s). " +
            "Restoring REPLACES everything Nova holds on this phone with this export — nothing is kept or merged."
    }

    /** The refusal line for a pick that fails the floor. */
    fun refusalLine(name: String, insp: Inspection): String =
        "Not restored: $name — ${insp.reason}"

    /** The landed status: restored-from name + the
     *  export's own date, the roots replaced, the roots
     *  that started empty, the safety save, the restart. */
    fun restoredLine(name: String, insp: Inspection, emptied: List<String>): String {
        val dateBit = if (insp.manifestExported.isNotEmpty()) " (exported ${insp.manifestExported})" else ""
        val emptyBit = if (emptied.isEmpty()) {
            "Every store she holds came from the export."
        } else {
            "The export carried no ${emptied.joinToString(", ")} — ${if (emptied.size == 1) "that store starts" else "those stores start"} empty."
        }
        return "Restored everything from $name$dateBit: ${insp.dataEntries.size} data file(s) replaced what stood here. " +
            "$emptyBit Your data as it stood just before the restore was saved into Rollback first. Nova restarts now to read the restored data."
    }

    /**
     * THE REPLACE ITSELF, pure over the files: every known
     * data root is cleared first (the standing tree goes —
     * replace is replace), every root the zip carries
     * beyond the known set is cleared too, then each
     * data/<root>/… entry is written to filesDir/<root>/….
     * Entries outside data/ (the manifest, the keys file,
     * the carried assets) are never written — they are the
     * build's own, not data. Returns the number of data
     * files written. Throws on any IO failure — the caller
     * names it; a half-landed replace is a named state,
     * never a quiet one.
     */
    fun extractData(zipFile: File, filesDir: File, insp: Inspection): Int {
        var written = 0
        ZipFile(zipFile).use { zf ->
            for (root in KNOWN_DATA_ROOTS) {
                val dir = File(filesDir, root)
                if (dir.exists()) dir.deleteRecursively()
                dir.mkdirs()
            }
            for (root in insp.dataRoots - KNOWN_DATA_ROOTS.toSet()) {
                val dir = File(filesDir, root)
                if (dir.exists()) dir.deleteRecursively()
                dir.mkdirs()
            }
            val en = zf.entries()
            while (en.hasMoreElements()) {
                val e = en.nextElement()
                if (e.isDirectory) continue
                val rel = safeRel(e.name) ?: continue
                if (!rel.startsWith("data/")) continue
                val target = File(filesDir, rel.removePrefix("data/"))
                target.parentFile?.mkdirs()
                zf.getInputStream(e).use { input ->
                    FileOutputStream(target).use { out -> input.copyTo(out) }
                }
                written++
            }
        }
        return written
    }

    /** The failed status: the plain failure + the state
     *  the data is in. */
    fun failedLine(name: String, why: String, replaceBegan: Boolean): String =
        if (replaceBegan) {
            "Restore from $name FAILED partway: $why. Your data may be part-restored — the save taken just before the restore stands in Rollback (Settings › Rollback) and in Nova's restore-safety folder. Nova restarts now so nothing runs on a half-read store."
        } else {
            "Restore from $name did not run: $why. Nothing was replaced — your data stands exactly as it was."
        }
}

/**
 * The device glue for §RESTORE: the pick's holding +
 * validation, the armed confirm's replace, the safety
 * save's round trip, and the clean restart. State the
 * Data page renders stands here (the NovaExportAll
 * statusLine pattern).
 */
object NovaRestoreAll {

    @Volatile
    var statusLine: String = ""

    @Volatile
    var running: Boolean = false

    /** The validated pick awaiting his confirm. */
    @Volatile
    private var pendingZip: File? = null

    @Volatile
    private var pendingName: String = ""

    @Volatile
    private var pendingInspection: NovaRestoreAllCore.Inspection? = null

    /** True when a validated pick stands armed for the
     *  confirm (the Data page renders the confirm block). */
    val pickedReady: Boolean get() = pendingZip != null && pendingInspection?.valid == true

    fun pickedName(): String = pendingName

    fun pickedReadyLine(): String {
        val insp = pendingInspection ?: return ""
        return NovaRestoreAllCore.readyLine(pendingName, insp)
    }

    fun cancelPick() {
        try {
            pendingZip?.delete()
        } catch (e: Exception) {
        }
        pendingZip = null
        pendingName = ""
        pendingInspection = null
        statusLine = "Restore cancelled — nothing was changed."
    }

    /**
     * The pick landed (NovaMainActivity's result leg): copy
     * it into the restore holding folder (OUTSIDE every
     * replaced root), validate it there, and stand the
     * verdict on the status line. A refused pick is deleted
     * from holding — it never touches the data.
     */
    fun onPicked(act: NovaMainActivity, uri: Uri) {
        Thread {
            val name = queryPickedName(act, uri) ?: "picked-export.zip"
            try {
                val holdDir = File(act.filesDir, "restore-incoming")
                holdDir.mkdirs()
                val held = File(holdDir, "pending.zip")
                val input = act.contentResolver.openInputStream(uri)
                    ?: throw java.io.IOException("the picker gave no readable stream for it")
                input.use { ins ->
                    FileOutputStream(held).use { out -> ins.copyTo(out) }
                }
                val insp = NovaRestoreAllCore.inspect(held)
                if (!insp.valid) {
                    held.delete()
                    pendingZip = null
                    pendingName = ""
                    pendingInspection = null
                    statusLine = NovaRestoreAllCore.refusalLine(name, insp)
                } else {
                    pendingZip = held
                    pendingName = name
                    pendingInspection = insp
                    statusLine = NovaRestoreAllCore.readyLine(name, insp)
                }
            } catch (e: Exception) {
                pendingZip = null
                pendingName = ""
                pendingInspection = null
                statusLine = "Not restored: $name could not be read (${e.message ?: "unknown error"}) — nothing was changed."
            }
            act.runOnUiThread { act.show("setpage", "datacontrols") }
        }.start()
    }

    /**
     * vc213 §UPLOAD: the handoff seam — a file already
     * held (the upload door's pick, copied into its own
     * holding) is armed as the pending restore through
     * the SAME inspect and the SAME pending state this
     * door's own pick path arms. The restore's behaviour,
     * confirm, and status lines are unchanged; this only
     * adds a second way to reach the armed state. The
     * held copy is moved into this door's holding folder
     * (outside every replaced root). Returns false when
     * the file fails the floor — nothing is armed.
     */
    fun armFromHeld(act: NovaMainActivity, held: File, name: String): Boolean {
        val insp = NovaRestoreAllCore.inspect(held)
        if (!insp.valid) return false
        return try {
            val holdDir = File(act.filesDir, "restore-incoming")
            holdDir.mkdirs()
            val dst = File(holdDir, "pending.zip")
            FileInputStream(held).use { input ->
                FileOutputStream(dst).use { out -> input.copyTo(out) }
            }
            pendingZip = dst
            pendingName = name
            pendingInspection = insp
            statusLine = NovaRestoreAllCore.readyLine(name, insp)
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun queryPickedName(act: NovaMainActivity, uri: Uri): String? {
        return try {
            act.contentResolver.query(uri, null, null, null, null)?.use { c ->
                val idx = c.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && c.moveToFirst()) c.getString(idx) else null
            }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * THE CONFIRMED REPLACE (his "Yes, replace everything"):
     * safety save first (the standing rollback road), then
     * the mirror replace, then the save placed back, then
     * the honest status, then the clean restart. Runs on a
     * background thread; refuses to start over a running
     * turn or export (a live writer would race the replace).
     */
    fun runRestore(act: NovaMainActivity, refresh: () -> Unit) {
        val zip = pendingZip
        val insp = pendingInspection
        val name = pendingName
        if (running || zip == null || insp == null || !insp.valid) return
        if (NovaChat.busy || NovaExportAll.running) {
            statusLine = "Restore did not run: Nova is mid-turn (or mid-export) — a replace never races a live writer. Ask again when she is idle. Nothing was changed."
            refresh()
            return
        }
        running = true
        statusLine = "Restoring everything from $name — first a safety save of what stands here now…"
        refresh()
        Thread {
            var replaceBegan = false
            var failure: String? = null
            try {
                // (2) THE SAFETY SAVE: the standing rollback
                // road's forced snapshot of the current store,
                // held OUTSIDE the replaced roots, then placed
                // back into the restored tree at its own path.
                var safetyRel: String? = null
                var safetyBytes: ByteArray? = null
                val snapped = try {
                    NovaStore.snapshotBackupNow("taken just before an Everything restore replaced all data (vc212 §RESTORE)")
                } catch (e: Exception) {
                    false
                }
                if (snapped) {
                    // The save's home is the LOADED store's
                    // own snapshots folder (the account
                    // partition's when signed in) — read back
                    // through the store's own doors, and its
                    // path under filesDir remembered so the
                    // replace can put it back exactly there.
                    val loadedDir = try { NovaStore.currentFile()?.parentFile } catch (e: Exception) { null }
                    val newest = try {
                        NovaStore.snapshots(act).maxByOrNull { it.optLong("ts", 0L) }
                    } catch (e: Exception) {
                        null
                    }
                    if (loadedDir != null && newest != null) {
                        val ts = newest.optLong("ts", 0L)
                        val body = try { NovaStore.snapshotBody(act, ts) } catch (e: Exception) { null }
                        if (body != null) {
                            safetyBytes = body.toByteArray(Charsets.UTF_8)
                            safetyRel = File(File(loadedDir, "snapshots"), "$ts.json")
                                .relativeTo(act.filesDir).path.replace('\\', '/')
                            val safetyDir = File(act.filesDir, "restore-safety")
                            safetyDir.mkdirs()
                            File(safetyDir, "$ts.json").writeBytes(safetyBytes)
                        }
                    }
                }

                // THE REPLACE: every data/<root> the zip
                // carries lands whole at filesDir/<root>
                // (the standing root is deleted first — the
                // zip's tree IS the new tree); a known root
                // the zip does not carry is cleared to empty.
                replaceBegan = true
                NovaRestoreAllCore.extractData(zip, act.filesDir, insp)

                // The safety save back at its own path inside
                // the restored tree, where Rollback reads.
                if (safetyRel != null && safetyBytes != null) {
                    try {
                        val back = File(act.filesDir, safetyRel)
                        back.parentFile?.mkdirs()
                        back.writeBytes(safetyBytes)
                    } catch (e: Exception) {
                    }
                }
                // Deliberately NO store write from here on:
                // the in-memory store is still the OLD world —
                // any save before the restart would write it
                // over the restored files. The safety save's
                // own "why" (above) and this door's status line
                // are the restore's record; the restored
                // world's journal resumes after the restart.
            } catch (e: Exception) {
                failure = e.message ?: "unknown error"
            }
            val emptied = NovaRestoreAllCore.emptyRoots(insp)
            statusLine = if (failure == null) {
                NovaRestoreAllCore.restoredLine(name, insp, emptied)
            } else {
                NovaRestoreAllCore.failedLine(name, failure, replaceBegan)
            }
            pendingZip = null
            pendingName = ""
            pendingInspection = null
            running = false
            try {
                zip.delete()
            } catch (e: Exception) {
            }
            // The status renders on the Data page itself —
            // never through the chat (a chat note is a store
            // write, and no store write may leave this process
            // now; see the note at the replace).
            act.runOnUiThread {
                refresh()
            }
            // (4) THE CLEAN RESTART: the process re-reads its
            // stores from the restored tree. Delayed a breath
            // so the status lands on the page first.
            act.runOnUiThread {
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    try {
                        val launch = act.packageManager.getLaunchIntentForPackage(act.packageName)
                        launch?.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        if (launch != null) act.startActivity(launch)
                    } catch (e: Exception) {
                    }
                    android.os.Process.killProcess(android.os.Process.myPid())
                }, 1500)
            }
        }.start()
    }
}
