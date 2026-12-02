package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * BUILD 94 — CABINET DOORS, the base-compilable half: the
 * hisWrite / hisEdit / hisDelete extensions and the
 * rollback restore road, driven ONLY through symbols that
 * stand on the pristine vc185 base — so this fixture
 * compiles on the base and its new-door legs FAIL there
 * (the doors did not exist), while the standing-door legs
 * pass on both (controls).
 *
 * B1  CHATS: write lands, edit rewrites, delete removes.
 * B2  LESSONS + LIBRARY: his write files a vault note of
 *     the section's kind; his edit rewrites the note body.
 * B3  IN HAND: his write registers a real file he names;
 *     his edit renames its label; the fingerprint stands
 *     untouched by the edit.
 * B4  THE LOG RINGS: his edit rewrites a journey line and
 *     a watchdog line, in place, his hand stamped.
 * B5  ROLLBACK (control): a save restores through the
 *     cabinet's door, and where she stood is itself saved
 *     first (the restore is reversible from the same list).
 * B6  MEMORY (control): the standing write/edit/delete
 *     doors still land exactly as before.
 *
 * main(args): args[0] = temp dir. Exits 1 on any failure.
 */
object CabinetDoorsBaseFixture {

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

    private fun nodeOf(storeDir: File, root: JSONObject, section: String, id: String) =
        NovaCabinetHome.nodesOf(NovaCabinetHome.buildIndex(storeDir, root))
            .firstOrNull { it.section == section && it.id == id }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0]); tmp.mkdirs()
        val now = 1795900000000L
        val storeDir = File(tmp, "store"); storeDir.mkdirs()
        File(storeDir, NovaStore.STORE_FILE).writeText("{\"version\":1}", Charsets.UTF_8)
        val root = JSONObject()

        // ---------- B1: chats ----------
        val chatNode = NovaCabinetHome.hisWrite(storeDir, root, "chats", "A chat he names", "the chat's words", now)
        check("B1.write", chatNode != null)
        if (chatNode != null) {
            check("B1.edit", NovaCabinetHome.hisEdit(storeDir, root, chatNode, "rewritten words", now + 1))
            val rec = root.optJSONArray("chats")?.optJSONObject(0)
            check("B1.edit-landed", rec?.optString("text", "") == "rewritten words" &&
                rec?.optString("hand", "") == NovaCabinetHome.HAND_HIS)
            check("B1.delete", NovaCabinetHome.hisDelete(storeDir, root, chatNode))
            check("B1.delete-landed", (root.optJSONArray("chats")?.length() ?: -1) == 0)
        }

        // ---------- B2: lessons + library ----------
        val lessonNode = NovaCabinetHome.hisWrite(storeDir, root, "lessons", "A lesson he teaches", "the lesson's body", now)
        check("B2.lesson-write", lessonNode != null, "node=$lessonNode")
        if (lessonNode != null) {
            val found = nodeOf(storeDir, root, "lessons", lessonNode.id)
            check("B2.lesson-indexed", found != null)
            if (found != null) {
                check("B2.lesson-edit", NovaCabinetHome.hisEdit(storeDir, root, found, "the lesson, rewritten by him", now + 1))
                val body = NovaCabinetHome.openNode(storeDir, root, found) ?: ""
                check("B2.lesson-edit-landed", body.contains("the lesson, rewritten by him"), "body=$body")
            }
        }
        val libNode = NovaCabinetHome.hisWrite(storeDir, root, "library", "A library piece", "the piece's body", now)
        check("B2.library-write", libNode != null)
        if (libNode != null) {
            val found = nodeOf(storeDir, root, "library", libNode.id)
            check("B2.library-indexed", found != null)
            if (found != null) {
                check("B2.library-edit", NovaCabinetHome.hisEdit(storeDir, root, found, "the piece, rewritten", now + 1))
                val body = NovaCabinetHome.openNode(storeDir, root, found) ?: ""
                check("B2.library-edit-landed", body.contains("the piece, rewritten"), "body=$body")
            }
        }

        // ---------- B3: in hand ----------
        val held = File(tmp, "held-note.txt")
        held.writeText("a file he hands her", Charsets.UTF_8)
        val ihNode = NovaCabinetHome.hisWrite(storeDir, root, "inhand", "held-note", held.absolutePath, now)
        check("B3.write", ihNode != null)
        if (ihNode != null) {
            val entries = NovaInHandCabinet.entries(root)
            check("B3.registered", entries.size == 1 && entries[0].optString("sha256", "").isNotEmpty())
            val shaBefore = entries.getOrNull(0)?.optString("sha256", "") ?: ""
            check("B3.edit", NovaCabinetHome.hisEdit(storeDir, root, ihNode, "renamed label", now + 1))
            val after = NovaInHandCabinet.entries(root).getOrNull(0)
            check("B3.edit-landed", after?.optString("label", "") == "renamed label" &&
                after?.optString("sha256", "") == shaBefore && shaBefore.isNotEmpty())
        }
        check("B3.missing-file-refused",
            NovaCabinetHome.hisWrite(storeDir, root, "inhand", "ghost", File(tmp, "no-such-file.bin").absolutePath, now) == null)

        // ---------- B4: the log rings ----------
        root.put("journal", JSONArray().put(
            JSONObject().put("ts", now - 100).put("kind", "deed").put("stage", "x").put("text", "a journey line")))
        val wdArr = JSONArray().put(JSONObject().put("ts", now - 90).put("kind", "catch").put("line", "a watchdog line"))
        root.put(NovaWatchdogLog.STORE_KEY, wdArr)
        val journeyNode = nodeOf(storeDir, root, "journey",
            NovaCabinetHome.nodesOf(NovaCabinetHome.buildIndex(storeDir, root)).firstOrNull { it.section == "journey" }?.id ?: "")
        check("B4.journey-node", journeyNode != null)
        if (journeyNode != null) {
            check("B4.journey-edit", NovaCabinetHome.hisEdit(storeDir, root, journeyNode, "the line, corrected by him", now + 1))
            val e = root.optJSONArray("journal")?.optJSONObject(0)
            check("B4.journey-edit-landed", e?.optString("text", "") == "the line, corrected by him" &&
                e?.optString("hand", "") == NovaCabinetHome.HAND_HIS)
        }
        val wdNode = NovaCabinetHome.nodesOf(NovaCabinetHome.buildIndex(storeDir, root)).firstOrNull { it.section == "watchdog" }
        check("B4.watchdog-node", wdNode != null)
        if (wdNode != null) {
            check("B4.watchdog-edit", NovaCabinetHome.hisEdit(storeDir, root, wdNode, "the catch, corrected by him", now + 1))
            val e = root.optJSONArray(NovaWatchdogLog.STORE_KEY)?.optJSONObject(0)
            check("B4.watchdog-edit-landed", e?.optString("line", "") == "the catch, corrected by him")
        }

        // ---------- B6: memory control ----------
        val memNode = NovaCabinetHome.hisWrite(storeDir, root, "memory", "", "a memory of his", now)
        check("B6.write", memNode != null)
        if (memNode != null) {
            check("B6.edit", NovaCabinetHome.hisEdit(storeDir, root, memNode, "a memory, edited", now + 1))
            check("B6.delete", NovaCabinetHome.hisDelete(storeDir, root, memNode))
        }

        // ---------- B5: rollback restore (control) ----------
        NovaStore.initForAccount(File(tmp, "acct"), "acct")
        val liveDir = NovaStore.currentFile()!!.parentFile!!
        val liveRoot = NovaStore.store()
        liveRoot.put("memories", JSONArray().put(
            JSONObject().put("id", "rm1").put("text", "state at save time").put("ts", now)))
        NovaStore.saveNow()
        NovaStore.snapshotNow()
        val saves = NovaStore.snapshotsIn(liveDir)
        check("B5.save-stands", saves.isNotEmpty())
        if (saves.isNotEmpty()) {
            val ts = saves.maxOf { it.optLong("ts", 0L) }
            liveRoot.put("memories", JSONArray().put(
                JSONObject().put("id", "rm2").put("text", "state after the save").put("ts", now + 10)))
            NovaStore.saveNow()
            val countBefore = NovaStore.snapshotsIn(liveDir).size
            check("B5.restore", NovaCabinetRecords.restoreSave(liveDir, ts))
            val restoredText = NovaStore.store().optJSONArray("memories")?.optJSONObject(0)?.optString("text", "") ?: ""
            check("B5.restored-body", restoredText == "state at save time", "text=$restoredText")
            check("B5.reversible", NovaStore.snapshotsIn(liveDir).size > countBefore,
                "before=$countBefore after=${NovaStore.snapshotsIn(liveDir).size}")
        }

        println("CabinetDoorsBaseFixture: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
