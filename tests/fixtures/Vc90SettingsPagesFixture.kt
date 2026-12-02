package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Vc90SettingsPagesFixture — host proof for vc90 Changes 5
 * and 6 (owner orders 2026-11-18 20:51 + 20:53 EST): a
 * Memory page and a Rollback page in Settings, each its own
 * page, over the machinery that already shipped.
 *
 * THE AUDITS (of record): in the shipped vc89 tree the
 * Settings index carried NEITHER page. Change 5: the memory
 * hand controls (add / edit / delete / save) live in ONE
 * shipped renderer — NovaSettings2.renderMemories, the Her
 * page Identity › Memory card's surface — and the Settings
 * wrapper that also called it was cut in vc73 Amendment 13.
 * vc90 restores the wrapper (NovaSettingsMemory) delegating
 * to that same renderer over the same store; no duplicate.
 * Change 6: NovaStore's snapshot machinery shipped complete
 * and page-shaped (snapshots / deleteSnapshot /
 * restoreSnapshot — restore force-snapshots the current
 * body first, so a rollback is itself reversible) but no
 * page existed; vc90 adds NovaSettingsRollback over it.
 *
 * Pins:
 *  (a) Wiring (source, comments stripped): both categories
 *      registered, both dispatcher branches, both page
 *      titles + aliases; the Memory page DELEGATES to
 *      renderMemories (no second implementation); the
 *      delegated renderer carries the working controls
 *      (Edit save, Delete confirm, Add — each saveNow);
 *      the Rollback page calls the shipped snapshot API.
 *  (b) Memory store behaviour — the exact operations the
 *      renderer performs, driven through NovaStore: an
 *      add-shaped save persists to the on-disk body; an
 *      edit-shaped save sticks on a fresh re-read; a
 *      delete-shaped save removes it; and a save lands as
 *      a timestamped snapshot (the Rollback net carries
 *      every Settings edit).
 *  (c) Rollback behaviour: a snapshot appears in the list
 *      with a date+time stamp (stampLine round-trips to the
 *      same minute); the list is newest-first; delete
 *      removes exactly that save (and reports false when
 *      absent); picking a save restores that save's state;
 *      the restore writes a pre-rollback snapshot of the
 *      pre-restore state (reversible).
 *  (d) Pure seams: NovaSettingsRollback.stampLine format
 *      and sizeLine bands.
 *
 * What this does NOT prove: the pages as rendered on his
 * phone — his eyeball is the device gate.
 *
 * Usage: Vc90SettingsPagesFixture <tempdir> <treeRoot>
 */
object Vc90SettingsPagesFixture {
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
            println("Vc90SettingsPagesFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        fun codeOf(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) stripComments(f.readText()) else ""
        }

        // ---------- (a) wiring ----------
        val settings = codeOf("NovaSettings.kt")
        val memPage = codeOf("NovaSettingsMemory.kt")
        val rbPage = codeOf("NovaSettingsRollback.kt")
        val renderer = codeOf("NovaSettings2.kt")
        // SO-94-1 (parent sign-off, vc186 freeze, 2026-11-28):
        // RE-PIN — build 94 item 6 takes the Memory and
        // Rollback ROWS out of the Settings index (the Cabinet
        // loses nothing; the routes below still land on the
        // Cabinet page at their sections). The two presence
        // pins invert to absence pins; every neighbouring leg
        // stands untouched.
        check("(a) Settings index carries NO Memory category row (build 94)", !settings.contains("Category(\"memory\", \"Memory\""))
        check("(a) Settings index carries NO Rollback category row (build 94)", !settings.contains("Category(\"rollback\", \"Rollback\""))
        // SO-162-1 (parent sign-off, pre-freeze, 2026-11-24):
        // RE-PIN — the Cabinet charter (spec items 1+5)
        // re-points both doors to NovaCabinetPage.cabinetPage
        // at the matching section; the old page files still
        // exist and the neighboring legs below (titles,
        // aliases, the delegated renderer, the rollback page
        // over the snapshot API) stand untouched. Dispatcher
        // literal only; the asserted routing facts are
        // preserved — memory and rollback still land on
        // their pages, now the Cabinet page at their
        // sections.
        check("(a) dispatcher routes memory to the Cabinet page at its Memory section", settings.contains("NovaCabinetPage.cabinetPage(act, inner, \"memory\", refresh)"))
        check("(a) dispatcher routes rollback to the Cabinet page at its Rollback section", settings.contains("NovaCabinetPage.cabinetPage(act, inner, \"rollback\", refresh)"))
        check("(a) Memory page title", NovaSettings.pageTitle("memory") == "Memory")
        check("(a) Memory alias resolves to the same page", NovaSettings.pageTitle("memories") == "Memory")
        check("(a) Rollback page title", NovaSettings.pageTitle("rollback") == "Rollback")
        check("(a) Rollback alias resolves to the same page", NovaSettings.pageTitle("restore") == "Rollback")
        check("(a) the Memory page delegates to the ONE shipped renderer (no duplicate)",
            memPage.contains("NovaSettings2.renderMemories(act, inner, refresh)"))
        check("(a) the delegated renderer carries Edit-save, Delete-confirm and Add over saveNow",
            renderer.contains("\"Save memory\"") && renderer.contains("\"Yes, delete\"") &&
                renderer.contains("NovaStore.saveNow()") && renderer.contains("fun renderMemories("))
        check("(a) the Rollback page renders over the shipped snapshot API",
            rbPage.contains("NovaStore.snapshots(act)") && rbPage.contains("NovaStore.restoreSnapshot(act, ts)") &&
                rbPage.contains("NovaStore.deleteSnapshot(act, ts)"))

        // ---------- store setup ----------
        val tmp = File(args[0], "vc90pages").apply { mkdirs() }
        NovaStore.initForAccount(File(tmp, "acct"), "acct")
        val dir = NovaStore.currentFile()!!.parentFile!!
        fun diskBody(): JSONObject = JSONObject(NovaStore.currentFile()!!.readText())
        fun diskMemories(): JSONArray =
            if (NovaStore.currentFile()!!.exists()) diskBody().optJSONArray("memories") ?: JSONArray() else JSONArray()
        fun addMemory(text: String): String {
            // The renderer's add, verbatim in shape: scan is a
            // no-op for these plain fixture texts.
            val id = novaNewId()
            val arr = NovaStore.store().optJSONArray("memories") ?: JSONArray().also { NovaStore.store().put("memories", it) }
            arr.put(JSONObject().put("id", id).put("text", text).put("ts", System.currentTimeMillis()))
            NovaStore.saveNow()
            return id
        }

        // ---------- (b) memory store behaviour ----------
        val idA = addMemory("alpha — the first memory")
        check("(b) add saves to the on-disk body (Settings page and chat doors share this store)",
            diskMemories().length() == 1 && diskMemories().optJSONObject(0)?.optString("text")?.contains("alpha") == true)
        check("(b) the add landed as a timestamped snapshot (the Rollback net carries it)",
            NovaStore.snapshotsIn(dir).isNotEmpty())
        // The renderer's edit, verbatim in shape.
        run {
            val arr = NovaStore.store().optJSONArray("memories") ?: JSONArray()
            for (j in 0 until arr.length()) {
                val cand = arr.optJSONObject(j) ?: continue
                if (cand.optString("id", "") == idA) {
                    cand.put("text", "alpha — edited in Settings")
                    cand.put("updated", System.currentTimeMillis())
                }
            }
            NovaStore.saveNow()
        }
        check("(b) edit saves and sticks on a fresh re-read of the disk body",
            diskMemories().optJSONObject(0)?.optString("text") == "alpha — edited in Settings" &&
                (diskMemories().optJSONObject(0)?.optLong("updated", 0) ?: 0) > 0)
        val idB = addMemory("beta — the second memory")
        // The renderer's delete, verbatim in shape.
        run {
            val arr = NovaStore.store().optJSONArray("memories") ?: JSONArray()
            var idx = -1
            for (j in 0 until arr.length()) {
                if (arr.optJSONObject(j)?.optString("id", "") == idA) { idx = j; break }
            }
            if (idx >= 0) arr.remove(idx)
            NovaStore.saveNow()
        }
        check("(b) delete removes exactly that memory from the disk body",
            diskMemories().length() == 1 && diskMemories().optJSONObject(0)?.optString("id") == idB)

        // ---------- (d) pure seams ----------
        // RE-PIN (build 66, 2026-11-23 — owner's word
        // 23:00 EST: the Rollback page's times are "not
        // military time", real time instead): stampLine's
        // form changes yyyy-MM-dd HH:mm → yyyy-MM-dd
        // h:mm a (12-hour with AM/PM), display only. The
        // two standing legs re-pin to the new form, and
        // the third leg is the charter's own: AM/PM
        // present and no 24-hour hour, against the known
        // probe timestamp.
        val stampFmt = SimpleDateFormat("yyyy-MM-dd h:mm a", Locale.US)
        val probeTs = 1763000000000L
        check("(d) stampLine renders the house date+time format",
            NovaSettingsRollback.stampLine(probeTs).matches(Regex("""\d{4}-\d{2}-\d{2} \d{1,2}:\d{2} [AP]M""")))
        check("(d) stampLine round-trips to the same minute",
            stampFmt.parse(NovaSettingsRollback.stampLine(probeTs))!!.time / 60000 == probeTs / 60000)
        val rendered = NovaSettingsRollback.stampLine(probeTs)
        val hourPart = rendered.substringAfter(' ').substringBefore(':').toIntOrNull()
        check("(d) stampLine shows AM/PM and a 12-hour hour (build 66): $rendered",
            (rendered.endsWith(" AM") || rendered.endsWith(" PM")) &&
                hourPart != null && hourPart in 1..12)
        check("(d) sizeLine bands",
            NovaSettingsRollback.sizeLine(512) == "512 B" &&
                NovaSettingsRollback.sizeLine(2048) == "2 KB" &&
                NovaSettingsRollback.sizeLine(3L * 1024 * 1024) == "3.0 MB")

        // ---------- (c) rollback behaviour ----------
        // State B is on disk now (beta only). Snapshot it,
        // then move to state C and snapshot again.
        NovaStore.snapshotNow()
        val snapsB = NovaStore.snapshotsIn(dir)
        val tsB = snapsB.maxOf { it.optLong("ts") }
        check("(c) a save appears in the list with its timestamp", tsB > 0 && snapsB.any { it.optLong("ts") == tsB })
        addMemory("gamma — the third state")
        NovaStore.snapshotNow()
        val snapsC = NovaStore.snapshotsIn(dir)
        val tsC = snapsC.maxOf { it.optLong("ts") }
        check("(c) the list grows with each distinct save and stays newest-first",
            snapsC.size > snapsB.size && tsC > tsB &&
                snapsC.zipWithNext().all { (a, b) -> a.optLong("ts") >= b.optLong("ts") })
        check("(c) delete removes exactly that save",
            NovaStore.deleteSnapshotIn(dir, tsC) &&
                NovaStore.snapshotsIn(dir).none { it.optLong("ts") == tsC } &&
                !File(File(dir, "snapshots"), "$tsC.json").exists())
        check("(c) deleting an absent save reports false", !NovaStore.deleteSnapshotIn(dir, tsC))
        val countBeforeRestore = NovaStore.snapshotsIn(dir).size
        check("(c) picking a save restores that save's state",
            NovaStore.restoreSnapshotFrom(dir, tsB) &&
                NovaStore.store().optJSONArray("memories")?.length() == 1 &&
                NovaStore.store().optJSONArray("memories")?.optJSONObject(0)?.optString("text")?.contains("beta") == true)
        val snapsAfter = NovaStore.snapshotsIn(dir)
        val newestBody = File(File(dir, "snapshots"), "${snapsAfter.maxOf { it.optLong("ts") }}.json").readText()
        check("(c) the restore first saved the pre-restore state (rollback is reversible)",
            snapsAfter.size >= countBeforeRestore && newestBody.contains("gamma"))

        println("Vc90SettingsPagesFixture: " + if (failures == 0) "ALL PASS" else "$failures FAILURES")
        kotlin.system.exitProcess(if (failures == 0) 0 else 1)
    }
}
