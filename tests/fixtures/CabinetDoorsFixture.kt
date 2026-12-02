package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * BUILD 94 — CABINET DOORS (items 14–17; owner's words,
 * 2026-11-28): the fixture for NovaCabinetDoors + the
 * send-to-vault door + the rollback auto-save core.
 *
 * A1  THE DOOR MAP: every category in the cabinet's REAL
 *     section list (NovaCabinetHome.SECTIONS) carries all
 *     four doors — EDIT, DELETE, ADD ENTRY, SEND TO VAULT.
 * A2  TIME AND DATE ON EVERYTHING: over a populated index,
 *     every entry row's rendered line carries its stamp
 *     (date + time, house form) — checked per node, across
 *     every seeded section.
 * A3  THE INTERVAL STORE: the default is one hour; a set
 *     below the 30-minute floor is clamped to the floor
 *     (never stored under it); choices round up; the value
 *     round-trips through intervalSec.
 * A4  THE DUE MATHS: never-saved is due; a full interval
 *     past is due; inside the interval is not; next-fire
 *     is last + interval, or a breath from now when due.
 * A5  THE AUTO-SAVE PASS over the loaded store: when due
 *     it takes a REAL rollback save (the store's snapshot
 *     machinery), the save's recorded why marks it an
 *     auto-save, the last-save stamp lands, an immediate
 *     second pass is not due, and a pass one interval
 *     later lands again.
 * A6  SEND TO VAULT: a populated category files every
 *     entry into the vault (kind "cabinet", folder
 *     cabinet/<section>/), the entries themselves unmoved;
 *     the rollback send files the standing saves; an empty
 *     category sends zero.
 * A7  THE RESET PLACEMENT: the auto-save rule's settings
 *     key stands in the reset's preserved set, and a reset
 *     carries the rule across while a plain pick returns
 *     to defaults.
 * A8  THE PAGE'S SHAPE (source legs, the RollbackRestore
 *     precedent): rows render through the stamp door; the
 *     send-to-vault door stands in the section render; the
 *     rollback head line arms the restore confirm; the
 *     interval choices render from the core's list; the
 *     manifest carries the auto-save receiver.
 * A9  THE SAVE'S NOTE: setSaveNote rewrites a save's
 *     recorded why and leaves its stored body untouched.
 *
 * main(args): args[0] = temp dir, args[1] = lane root.
 * Exits 1 on any failure.
 */
object CabinetDoorsFixture {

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

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0]); tmp.mkdirs()
        val lane = File(args[1])
        val now = 1795900000000L

        // ---------- A1: the door map over the real list ----------
        check("A1.sections-14", NovaCabinetHome.SECTIONS.size == 14,
            "sections=${NovaCabinetHome.SECTIONS}")
        val four = setOf(
            NovaCabinetDoors.Door.EDIT, NovaCabinetDoors.Door.DELETE,
            NovaCabinetDoors.Door.ADD_ENTRY, NovaCabinetDoors.Door.SEND_TO_VAULT
        )
        for (s in NovaCabinetHome.SECTIONS) {
            check("A1.doors-$s", NovaCabinetDoors.doors(s) == four,
                "doors=${NovaCabinetDoors.doors(s)}")
        }
        check("A1.unknown-section-none", NovaCabinetDoors.doors("nope").isEmpty())

        // ---------- A3: the interval store ----------
        val r3 = JSONObject()
        check("A3.default-hour", NovaCabinetDoors.intervalSec(r3) == 3600L,
            "got ${NovaCabinetDoors.intervalSec(r3)}")
        check("A3.floor-clamps-set", NovaCabinetDoors.setIntervalSec(r3, 900L) == 1800L)
        check("A3.floor-stored", NovaCabinetDoors.intervalSec(r3) == 1800L,
            "stored ${NovaCabinetDoors.intervalSec(r3)}")
        check("A3.choice-exact", NovaCabinetDoors.setIntervalSec(r3, 7200L) == 7200L)
        check("A3.choice-rounds-up", NovaCabinetDoors.setIntervalSec(r3, 5000L) == 7200L,
            "got ${NovaCabinetDoors.intervalSec(r3)}")
        check("A3.top-clamps", NovaCabinetDoors.setIntervalSec(r3, 999999L) == 86400L)
        check("A3.choices-floor-first",
            NovaCabinetDoors.INTERVAL_CHOICES_SEC.first() == NovaCabinetDoors.MIN_INTERVAL_SEC &&
                NovaCabinetDoors.INTERVAL_CHOICES_SEC.all { it >= 1800L })

        // ---------- A4: the due maths ----------
        check("A4.never-due", NovaCabinetDoors.isDue(0L, 3600L, now))
        check("A4.full-interval-due", NovaCabinetDoors.isDue(now - 3600_000L, 3600L, now))
        check("A4.inside-not-due", !NovaCabinetDoors.isDue(now - 1000L, 3600L, now))
        check("A4.nextfire-last-plus", NovaCabinetDoors.nextFireMs(now - 1000L, 3600L, now) == now - 1000L + 3600_000L)
        check("A4.nextfire-first", NovaCabinetDoors.nextFireMs(0L, 3600L, now) == now + 3600_000L)
        check("A4.nextfire-due-soon", NovaCabinetDoors.nextFireMs(now - 7200_000L, 3600L, now) == now + 5000L)

        // ---------- a populated store for A2 / A6 / A9 ----------
        val storeDir = File(tmp, "store"); storeDir.mkdirs()
        File(storeDir, NovaStore.STORE_FILE).writeText("{\"version\":1}", Charsets.UTF_8)
        val root = JSONObject()
        root.put("memories", JSONArray().put(
            JSONObject().put("id", "m1").put("text", "A memory stands here").put("ts", now - 5000)))
        root.put("goals", JSONArray().put(
            JSONObject().put("id", "g1").put("text", "A goal stands here").put("ts", now - 4000)))
        root.put("chats", JSONArray().put(
            JSONObject().put("id", "c1").put("title", "A chat").put("text", "chat body").put("ts", now - 3000)))
        root.put("journal", JSONArray().put(
            JSONObject().put("ts", now - 2000).put("kind", "cabinet").put("stage", "x").put("text", "A journal line")))
        val wd = JSONArray().put(JSONObject().put("ts", now - 1500).put("kind", "catch").put("line", "A watchdog line"))
        root.put(NovaWatchdogLog.STORE_KEY, wd)
        root.put(NovaInHandCabinet.REGISTRY_KEY, JSONArray().put(
            JSONObject().put("id", "ih1").put("label", "held-file.txt").put("path", "/x/held-file.txt").put("ts", now - 1000)))
        root.put(NovaStudyRoads.GAPS_KEY, JSONArray().put(
            JSONObject().put("id", "gap1").put("problem", "A thing to learn").put("ts", now - 500)))
        // A rollback save standing in the store's own shape.
        val snapsDir = File(storeDir, "snapshots"); snapsDir.mkdirs()
        val saveTs = now - 60000L
        File(snapsDir, "$saveTs.json").writeText("{\"version\":1,\"seeded\":true}", Charsets.UTF_8)

        val index = NovaCabinetHome.buildIndex(storeDir, root)
        val nodes = NovaCabinetHome.nodesOf(index)

        // ---------- A2: time and date on everything ----------
        var stamped = 0
        var unstamped = 0
        for (n in nodes) {
            if (n.created <= 0L) continue
            val line = NovaCabinetDoors.rowLine(n.l0, n.hand, n.created)
            if (line.contains(NovaCabinetHome.stampLine(n.created))) stamped++ else unstamped++
        }
        check("A2.rows-stamped", stamped >= 8 && unstamped == 0,
            "stamped=$stamped unstamped=$unstamped nodes=${nodes.size}")
        val sectionsWithNodes = nodes.map { it.section }.toSet()
        for (s in listOf("memory", "goals", "chats", "journey", "watchdog", "memorylog", "rollback", "inhand", "gaps")) {
            check("A2.section-present-$s", s in sectionsWithNodes)
        }

        // ---------- A6: send to vault ----------
        val memCount = nodes.count { it.section == "memory" }
        val sentMem = NovaCabinetRecords.sendCategoryToVault(storeDir, root, "memory", now)
        check("A6.memory-count", sentMem == memCount && sentMem >= 1, "sent=$sentMem of $memCount")
        val cabinetNotes = NovaMemoryVault.scanKind(storeDir, "cabinet")
        check("A6.notes-stand", cabinetNotes.isNotEmpty() &&
            cabinetNotes.any { it.relPath.startsWith("cabinet/") && it.id.contains("cabinet-memory-") },
            "notes=${cabinetNotes.map { it.relPath }}")
        check("A6.entries-unmoved",
            (root.optJSONArray("memories")?.length() ?: 0) == 1)
        val sentRb = NovaCabinetRecords.sendCategoryToVault(storeDir, root, "rollback", now)
        check("A6.rollback-sends-save", sentRb == 1, "sent=$sentRb")
        check("A6.save-unmoved", File(snapsDir, "$saveTs.json").isFile)
        check("A6.empty-sends-zero",
            NovaCabinetRecords.sendCategoryToVault(storeDir, root, "people", now) == 0)

        // ---------- A9: the save's note ----------
        val bodyBefore = File(snapsDir, "$saveTs.json").readText(Charsets.UTF_8)
        check("A9.note-set", NovaCabinetRecords.setSaveNote(storeDir, saveTs, "before the big change"))
        val saveAfter = NovaStore.snapshotsIn(storeDir).firstOrNull { it.optLong("ts", 0L) == saveTs }
        check("A9.why-stands", saveAfter?.optString("why", "") == "before the big change",
            "why=${saveAfter?.optString("why", "")}")
        check("A9.body-untouched", File(snapsDir, "$saveTs.json").readText(Charsets.UTF_8) == bodyBefore)
        check("A9.missing-save-refused", !NovaCabinetRecords.setSaveNote(storeDir, 424242L, "x"))

        // ---------- A7: the reset placement ----------
        check("A7.preserved-names-key",
            NovaCabinetDoors.SETTINGS_KEY in NovaSystemResetCore.PRESERVED_SETTINGS_KEYS)
        val r7 = JSONObject()
        r7.put("settings", JSONObject()
            .put("rollbackAutoSave", JSONObject().put("intervalSec", 7200L).put("lastAutoSaveAt", 123L))
            .put("voiceName", "Some Pick"))
        NovaSystemResetCore.resetRoot(r7, JSONObject())
        val afterSettings = r7.optJSONObject("settings")
        check("A7.rule-carried", afterSettings?.optJSONObject("rollbackAutoSave")?.optLong("intervalSec", 0L) == 7200L,
            "settings=$afterSettings")
        check("A7.pick-reset", afterSettings?.has("voiceName") != true)

        // ---------- A5: the auto-save pass on the loaded store ----------
        NovaStore.initForAccount(File(tmp, "acct"), "acct")
        val liveRoot = NovaStore.store()
        val liveDir = NovaStore.currentFile()!!.parentFile!!
        val savesBefore = NovaStore.snapshotsIn(liveDir).size
        check("A5.first-due-lands", NovaCabinetDoors.performAutoSaveIfDue(liveRoot, now))
        val savesAfter = NovaStore.snapshotsIn(liveDir)
        check("A5.save-count-grew", savesAfter.size == savesBefore + 1,
            "before=$savesBefore after=${savesAfter.size}")
        val newest = savesAfter.maxByOrNull { it.optLong("ts", 0L) }
        check("A5.marked-auto", newest?.optString("why", "")?.startsWith("auto-save") == true,
            "why=${newest?.optString("why", "")}")
        check("A5.last-stamped", NovaCabinetDoors.lastAutoSaveAt(liveRoot) == now)
        check("A5.second-not-due", !NovaCabinetDoors.performAutoSaveIfDue(liveRoot, now + 1000L))
        check("A5.interval-later-due", NovaCabinetDoors.performAutoSaveIfDue(liveRoot, now + 3600_000L))
        val journal = liveRoot.optJSONArray("journal")
        var journalMarked = false
        if (journal != null) {
            for (i in 0 until journal.length()) {
                val e = journal.optJSONObject(i) ?: continue
                if (e.optString("kind", "") == "rollback" &&
                    e.optString("text", "").contains("auto-save", ignoreCase = true)) journalMarked = true
            }
        }
        check("A5.journalled", journalMarked)

        // ---------- A8: the page's shape (source legs) ----------
        val pageSrc = File(lane, "project/src/com/nova/agent/NovaCabinetPage.kt").readText(Charsets.UTF_8)
        check("A8.rows-via-stamp-door", pageSrc.contains("NovaCabinetDoors.rowLine("))
        check("A8.send-door-in-section", pageSrc.contains("renderSendToVaultDoor"))
        check("A8.headline-arms-restore", pageSrc.contains("armedRestoreId = \"rollback-\$ts\""))
        check("A8.confirm-names-save", pageSrc.contains("Tap again to roll back to this save"))
        check("A8.interval-choices-render", pageSrc.contains("NovaCabinetDoors.INTERVAL_CHOICES_SEC"))
        check("A8.add-entry-save-now", pageSrc.contains("snapshotBackupNow"))
        val manifest = File(lane, "project/AndroidManifest.xml").readText(Charsets.UTF_8)
        check("A8.manifest-receiver", manifest.contains(".NovaRollbackReceiver") &&
            manifest.contains("com.nova.agent.ROLLBACK_AUTOSAVE"))

        println("CabinetDoorsFixture: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
