package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * RollbackRestoreFixture — host proof for the rollback
 * restore lane (Episode 46, owner screenshot + words
 * 2026-11-26 23:25–23:28 EST: "How i supposed to
 * Rollback" / "that's what I need").
 *
 * THE DEFECT: the Cabinet's rollback log
 * (NovaCabinetPage.renderRollback — the page his
 * screenshot shows, "In the vault" section and all)
 * listed every save with PIN · MOVE TO VAULT · DELETE
 * SAVE and NO restore action anywhere, and none of the
 * approved full-details form (owner order 2026-11-26,
 * the eight fields of NovaSaveDetails). The store's
 * restore machinery stood shipped the whole time
 * (NovaStore.restoreSnapshotFrom — the same road the
 * Settings Rollback page confirms into); the cabinet
 * log simply never wired a door to it.
 *
 * THE FIX this fixture pins:
 *  (a) WIRING (source, comments stripped): the cabinet
 *      page carries a Restore door on the rollback rows,
 *      armed-confirmed in the form's own plain words,
 *      routing to NovaCabinetRecords.restoreSave; the
 *      records door routes to the standing machinery
 *      (NovaStore.restoreSnapshotFrom) — not a stub, not
 *      a second engine; the page renders the details
 *      form's lines per save; PIN / MOVE / DELETE stand
 *      unchanged beside it.
 *  (b) RESTORE BEHAVIOUR, through the cabinet door
 *      itself: restoring an older save returns the store
 *      to that save's state; the restore first saves the
 *      pre-restore state (a rollback is reversible from
 *      the same list); restoring an absent save reports
 *      false and changes nothing.
 *  (c) THE DETAILS FORM: the eight lines render in the
 *      approved order for a cabinet save; a field the
 *      record holds renders recorded (a snapshot's why,
 *      a last-done derived from the journal inside a
 *      save's own body); a field the record does not
 *      hold renders "not recorded" — never invented.
 *  (d) THE STANDING DOORS UNCHANGED, through
 *      NovaCabinetRecords: pin stands the save at the
 *      top of the log's list; delete removes exactly
 *      that save and reports false when absent; move
 *      files the save into the vault whole and out of
 *      the list.
 *
 * What this does NOT prove: the page as rendered on his
 * phone — his eyeball is the device gate.
 *
 * Usage: RollbackRestoreFixture <tempdir> <treeRoot>
 */
object RollbackRestoreFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    private fun stripComments(src: String): String {
        val out = StringBuilder()
        var i = 0
        var depth = 0
        var lineComment = false
        while (i < src.length) {
            val c = src[i]
            val n = if (i + 1 < src.length) src[i + 1] else ' '
            when {
                lineComment -> {
                    if (c == '\n') { lineComment = false; out.append(c) }
                    i++
                }
                depth > 0 -> {
                    if (c == '/' && n == '*') { depth++; i += 2 }
                    else if (c == '*' && n == '/') { depth--; i += 2 }
                    else i++
                }
                c == '/' && n == '/' -> { lineComment = true; i += 2 }
                c == '/' && n == '*' -> { depth = 1; i += 2 }
                else -> { out.append(c); i++ }
            }
        }
        return out.toString()
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(if (args.size >= 2) args[1] else args[0])
        val srcDir = File(root, "project/src/com/nova/agent")
        check("T0 src tree exists at project/src/com/nova/agent/", srcDir.isDirectory)
        if (!srcDir.isDirectory) {
            println("RollbackRestoreFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        fun codeOf(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) stripComments(f.readText()) else ""
        }

        // ---------- (a) wiring ----------
        val page = codeOf("NovaCabinetPage.kt")
        val records = codeOf("NovaCabinetRecords.kt")
        check("(a) the cabinet rollback rows carry a Restore door",
            page.contains("\"Restore this save\""))
        check("(a) the Restore door routes to the cabinet records door",
            page.contains("NovaCabinetRecords.restoreSave(storeDir, ts)"))
        check("(a) restore is armed-confirmed in plain words before it lands",
            page.contains("\"Tap again to roll back to this save\"") &&
                page.contains("fields.restoringDoes"))
        check("(a) the records door rides the standing restore machinery (no second engine)",
            records.contains("NovaStore.restoreSnapshotFrom(storeDir, ts)"))
        check("(a) every save renders the full-details form's lines",
            page.contains("NovaCabinetRecords.rollbackSaveFields(storeDir, save") &&
                page.contains("NovaSaveDetails.lines(fields)"))
        check("(a) PIN / MOVE TO VAULT / DELETE stand unchanged beside Restore",
            page.contains("\"Pin\"") && page.contains("\"Unpin\"") &&
                page.contains("\"Move to vault\"") && page.contains("\"Delete save\"") &&
                page.contains("NovaCabinetRecords.setSavePinned(storeDir, ts") &&
                page.contains("NovaCabinetRecords.moveSaveToVault(storeDir, ts") &&
                page.contains("NovaCabinetRecords.deleteSave(storeDir, ts)"))

        // ---------- store setup (Vc90's seeding, verbatim in shape) ----------
        val tmp = File(args[0], "rollbackrestore").apply { mkdirs() }
        NovaStore.initForAccount(File(tmp, "acct"), "acct")
        val dir = NovaStore.currentFile()!!.parentFile!!
        fun addMemory(text: String) {
            val arr = NovaStore.store().optJSONArray("memories") ?: JSONArray().also { NovaStore.store().put("memories", it) }
            arr.put(JSONObject().put("id", "m-${arr.length()}").put("text", text).put("ts", System.currentTimeMillis()))
            NovaStore.saveNow()
        }
        fun memoryTexts(): List<String> {
            val arr = NovaStore.store().optJSONArray("memories") ?: return emptyList()
            return (0 until arr.length()).map { arr.optJSONObject(it)?.optString("text") ?: "" }
        }

        addMemory("beta — the state to roll back to")
        NovaStore.snapshotNow()
        val savesB = NovaCabinetRecords.rollbackSaves(dir)
        val tsB = savesB.maxOf { it.optLong("ts") }
        check("(b) a save stands in the cabinet log's list", tsB > 0 && savesB.any { it.optLong("ts") == tsB })
        addMemory("gamma — the later state")
        NovaStore.snapshotNow()
        val savesC = NovaCabinetRecords.rollbackSaves(dir)
        val tsC = savesC.maxOf { it.optLong("ts") }
        check("(b) the list grows newest-first", tsC > tsB && savesC.first().optLong("ts") == tsC)

        // ---------- (c) the details form ----------
        run {
            val saveB = savesC.first { it.optLong("ts") == tsB }
            val total = savesC.sumOf { it.optLong("bytes", 0L) }
            val fields = NovaCabinetRecords.rollbackSaveFields(dir, saveB, total, savesC.size)
            val lines = NovaSaveDetails.lines(fields)
            check("(c) the form renders exactly eight lines", lines.size == 8)
            check("(c) the eight lines stand in the approved order",
                lines.map { it.first } == listOf(
                    "What it is", "Why taken", "Belongs to", "Last done",
                    "Saved", "Restoring does", "Keeping it", "Lives in"
                ))
            check("(c) Saved renders the save's own stamp",
                fields.savedLine == NovaCabinetHome.stampLine(tsB) && fields.savedLine.isNotEmpty())
            check("(c) Restoring does names the swap and the saved-first undo",
                fields.restoringDoes.contains("swaps my whole store back") &&
                    fields.restoringDoes.contains("saved first"))
            check("(c) a recorded why renders recorded, not 'not recorded'",
                saveB.optString("why", "").isNotEmpty() &&
                    lines.first { it.first == "Why taken" }.second == saveB.optString("why"))
            // A save whose body carries a journal: last-done
            // derives from the save's own record.
            val jts = tsB + 777_000L
            val jbody = JSONObject()
                .put("journal", JSONArray().put(
                    JSONObject().put("ts", jts).put("kind", "action")
                        .put("stage", "done").put("text", "built the thing he asked for")
                ))
                .toString()
            File(File(dir, "snapshots"), "$jts.json").writeText(jbody, Charsets.UTF_8)
            val jsave = JSONObject().put("ts", jts).put("bytes", jbody.length.toLong()).put("pinned", false)
            val jfields = NovaCabinetRecords.rollbackSaveFields(dir, jsave, total, savesC.size)
            check("(c) last-done derives from the journal inside the save's own body",
                jfields.lastDone == "built the thing he asked for")
            File(File(dir, "snapshots"), "$jts.json").delete()
            // A bare save — no sidecar meta, no journal in
            // its body: the unrecorded fields say so.
            val bts = tsB + 888_000L
            val bbody = JSONObject().put("memories", JSONArray()).toString()
            File(File(dir, "snapshots"), "$bts.json").writeText(bbody, Charsets.UTF_8)
            val bsave = JSONObject().put("ts", bts).put("bytes", bbody.length.toLong()).put("pinned", false)
            val blines = NovaSaveDetails.lines(NovaCabinetRecords.rollbackSaveFields(dir, bsave, total, savesC.size))
            check("(c) an unrecorded why renders 'not recorded'",
                blines.first { it.first == "Why taken" }.second == NovaSaveDetails.NOT_RECORDED)
            check("(c) an unrecorded belongs renders 'not recorded'",
                blines.first { it.first == "Belongs to" }.second == NovaSaveDetails.NOT_RECORDED)
            check("(c) a body with no journal renders last-done 'not recorded'",
                blines.first { it.first == "Last done" }.second == NovaSaveDetails.NOT_RECORDED)
            File(File(dir, "snapshots"), "$bts.json").delete()
        }

        // ---------- (b) restore behaviour through the cabinet door ----------
        val countBeforeRestore = NovaCabinetRecords.rollbackSaves(dir).size
        check("(b) restoring an older save through the cabinet door lands",
            NovaCabinetRecords.restoreSave(dir, tsB))
        check("(b) the store stands at the restored save's state",
            memoryTexts().size == 1 && memoryTexts()[0].contains("beta"))
        val savesAfter = NovaCabinetRecords.rollbackSaves(dir)
        val newestBody = File(File(dir, "snapshots"), "${savesAfter.maxOf { it.optLong("ts") }}.json").readText()
        check("(b) the restore first saved the pre-restore state (rollback is reversible)",
            savesAfter.size >= countBeforeRestore && newestBody.contains("gamma"))
        check("(b) restoring an absent save reports false",
            !NovaCabinetRecords.restoreSave(dir, tsB + 999_999_999L))
        check("(b) the failed restore changed nothing",
            memoryTexts().size == 1 && memoryTexts()[0].contains("beta"))

        // ---------- (d) the standing doors unchanged ----------
        check("(d) pin stands the save at the top of the log's list",
            NovaCabinetRecords.setSavePinned(dir, tsB, true) &&
                NovaCabinetRecords.rollbackSaves(dir).first().optLong("ts") == tsB &&
                NovaCabinetRecords.rollbackSaves(dir).first().optBoolean("pinned", false))
        check("(d) unpin returns the save to its place",
            NovaCabinetRecords.setSavePinned(dir, tsB, false) &&
                NovaCabinetRecords.rollbackSaves(dir).none { it.optBoolean("pinned", false) })
        run {
            val before = NovaCabinetRecords.rollbackSaves(dir).map { it.optLong("ts") }.toSet()
            val moved = NovaCabinetRecords.moveSaveToVault(dir, tsC, System.currentTimeMillis())
            val after = NovaCabinetRecords.rollbackSaves(dir).map { it.optLong("ts") }.toSet()
            val inVault = try { NovaMemoryVault.scanKind(dir, "rollback").size } catch (e: Exception) { 0 }
            check("(d) move files the save into the vault whole and out of the list",
                moved && tsC !in after && before.size == after.size + 1 && inVault >= 1)
        }
        check("(d) delete removes exactly that save",
            NovaCabinetRecords.deleteSave(dir, tsB) &&
                NovaCabinetRecords.rollbackSaves(dir).none { it.optLong("ts") == tsB } &&
                !File(File(dir, "snapshots"), "$tsB.json").exists())
        check("(d) deleting an absent save reports false", !NovaCabinetRecords.deleteSave(dir, tsB))

        println("RollbackRestoreFixture: " + if (failures == 0) "ALL PASS" else "$failures FAILURES")
        kotlin.system.exitProcess(if (failures == 0) 0 else 1)
    }
}
