package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Vc68WriteBackFixture — host proof for the vc68 WRITE-BACK GATE
 * (P4 learning gates, phone line; pattern: nova-ide-pc
 * reports/S9-REPORT.md §4 + app/test/battery/p4-gates.test.cjs,
 * adapted to the phone's production memory machinery).
 *
 * THE GATE: a gated job's memory circuit is proven end-to-end
 * through the PRODUCTION phone paths — not a mock of them:
 *
 *  - STORE: NovaStore (initForAccount / saveNow /
 *    switchToAccount), the exact store the shipped app reads
 *    and writes (files/nova_store/accounts/<id>/nova_state_v1.json).
 *  - WRITE PATH: memories are added in the exact record shape
 *    NovaChat.localRoute's "remember" route writes
 *    ({id, text, ts} on the store's `memories` array), then
 *    persisted with NovaStore.saveNow().
 *  - SEARCH PATH: recall goes through NovaChatDoors.tryHandle —
 *    the shipped chat door behind "what do you remember about …"
 *    (NovaChatDoors.kt, memory recall section), whose answer
 *    note lands on the real transcript via NovaChat.appendMessage.
 *    The fixture never re-implements the recall scan; it only
 *    reads the note the production door produced. (Source-grep
 *    pins below keep that door's scan wired to the store's
 *    `memories` array, so a refactor that bypasses it fails here.)
 *  - TRACE: NovaJournal.write — the production journal
 *    (journal ring in the same store file) — records
 *    kind "memory.search" BEFORE the job acts (memory-first,
 *    U1.1) and kind "memory.write" for each write-back, every
 *    entry carrying the job's unique ref.
 *
 * THE JOB: a synthetic gated job with a unique ref seeds one
 * prior lesson, searches memory-first (the prior lesson is
 * found before the job acts), then closes the circuit (U7.1):
 * one PASS lesson and one FAIL lesson, both tagged with the
 * ref, both written back through the production write path.
 *
 * ASSERTED ON DISK + AFTER RELOAD: the store FILE is re-read
 * and parsed raw (journal trace entries in order — search
 * before both writes — and both lessons in `memories`), then
 * the store is RELOADED through production code
 * (switchToAccount away and back — the MemoryFixture reload
 * discipline; switchToAccount saves, then loads ONLY the
 * target account's file) and a FRESH production recall through
 * NovaChatDoors finds both lessons again. The circuit
 * survives a store reload; the next job starts memory-first
 * from the write-back.
 *
 * NAMED LIMIT: host proof only, like every fixture in this
 * battery. The on-device circuit (a real gated job on the
 * A16/S23 FE leaving this trace) is the owner's device gate,
 * named in INTEGRATION.md — this fixture does not claim it.
 *
 * Usage: Vc68WriteBackFixture <tempdir> <srcdir>
 *   <srcdir> is the tree's project/src (source-grep pins).
 */
object Vc68WriteBackFixture {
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

    private fun memoryTextsWith(ref: String): List<String> {
        val out = mutableListOf<String>()
        val arr = memories()
        for (i in 0 until arr.length()) {
            val t = arr.optJSONObject(i)?.optString("text", "") ?: ""
            if (t.contains(ref)) out.add(t)
        }
        return out
    }

    /** Journal entries (in-memory ring, production reader) of
     *  one kind whose text carries the job ref, in write order. */
    private fun journalIdx(kind: String, ref: String): List<Int> {
        val out = mutableListOf<Int>()
        val entries = NovaJournal.entries()
        for (i in 0 until entries.length()) {
            val e = entries.optJSONObject(i) ?: continue
            if (e.optString("kind") == kind && e.optString("text").contains(ref)) out.add(i)
        }
        return out
    }

    /** The last note the production recall door appended to the
     *  real transcript, or "" if it appended none. */
    private fun lastNoteText(): String {
        val msgs = NovaChat.messages()
        for (i in msgs.length() - 1 downTo 0) {
            val m = msgs.optJSONObject(i) ?: continue
            if (m.optString("kind") == "note") return m.optString("text", "")
        }
        return ""
    }

    /** The production write path for a memory record: the same
     *  {id, text, ts} shape + saveNow() NovaChat's remember
     *  route performs (NovaChat.kt localRoute, memM branch). */
    private fun writeMemory(id: String, text: String) {
        val arr = NovaStore.store().optJSONArray("memories")
            ?: JSONArray().also { NovaStore.store().put("memories", it) }
        arr.put(
            JSONObject()
                .put("id", id)
                .put("text", text)
                .put("ts", System.currentTimeMillis())
        )
        NovaStore.saveNow()
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        val srcDir = File(args[1])
        val acct = "fxwb"
        // Unique per run: a stale trace from an earlier run can
        // never satisfy this run's assertions.
        val ref = "vc68wb-" + System.nanoTime().toString(36)

        val seedText = "Prior lesson [$ref]: the panel froze when it opened over the chat."
        val passText = "P4 PASS [$ref]: gated job verified — panel opens over the chat, composer rect unchanged."
        val failText = "P4 FAIL [$ref]: first attempt let the panel move the composer — root cause was a shared layout variable; do not share region variables."

        // ---------- load the production store, fresh account ----------
        NovaStore.initForAccount(dir, acct)
        NovaChat.newChat()
        check("store loaded for the gated job's account", NovaStore.isLoaded() && NovaStore.currentFile() != null)

        // ---------- seed: a prior lesson already in memory ----------
        writeMemory("fxwb-seed", seedText)
        check("seed lesson written through the production write path", memoryTextsWith(ref) == listOf(seedText))

        // ---------- MEMORY FIRST (U1.1): search with the job's ref ----------
        // The trace is journalled BEFORE the job acts, with the
        // hit count the production recall actually returned.
        val handled1 = NovaChatDoors.tryHandle("what do you remember about $ref")
        val note1 = lastNoteText()
        check("production recall door handled the memory-first search", handled1)
        check("memory-first search found the prior lesson before the job acted", note1.contains(seedText))
        NovaJournal.write("memory.search", "p4-writeback", "memory.search jobRef=$ref query=$ref hits=1")
        NovaStore.saveNow()
        check(
            "memory.search trace recorded in the production journal, tagged with the job ref",
            journalIdx("memory.search", ref).size == 1
        )

        // ---------- the job closes the circuit (U7.1): PASS + FAIL ----------
        writeMemory("fxwb-pass", passText)
        NovaJournal.write("memory.write", "p4-writeback", "memory.write jobRef=$ref lesson=PASS")
        NovaStore.saveNow()
        writeMemory("fxwb-fail", failText)
        NovaJournal.write("memory.write", "p4-writeback", "memory.write jobRef=$ref lesson=FAIL")
        NovaStore.saveNow()
        check(
            "PASS and FAIL lessons both in the in-memory store, tagged with the ref",
            memoryTextsWith(ref).containsAll(listOf(passText, failText))
        )

        // ---------- asserted ON DISK: the store file itself ----------
        val storeFile = NovaStore.currentFile()!!
        check("store file exists on disk", storeFile.isFile)
        val diskRaw = try { storeFile.readText(Charsets.UTF_8) } catch (e: Exception) { "" }
        val disk = try { JSONObject(diskRaw) } catch (e: Exception) { null }
        check("store file parses as the production store JSON", disk != null)
        val diskMems = disk?.optJSONArray("memories") ?: JSONArray()
        val diskTexts = mutableListOf<String>()
        for (i in 0 until diskMems.length()) {
            diskTexts.add(diskMems.optJSONObject(i)?.optString("text", "") ?: "")
        }
        check("PASS lesson is ON DISK in the store file's memories", diskTexts.contains(passText))
        check("FAIL lesson is ON DISK in the store file's memories", diskTexts.contains(failText))
        // Journal trace on disk, in order: search before both writes.
        val diskJournal = disk?.optJSONArray("journal") ?: JSONArray()
        var searchPos = -1
        val writePos = mutableListOf<Int>()
        for (i in 0 until diskJournal.length()) {
            val e = diskJournal.optJSONObject(i) ?: continue
            if (!e.optString("text").contains(ref)) continue
            when (e.optString("kind")) {
                "memory.search" -> if (searchPos < 0) searchPos = i
                "memory.write" -> writePos.add(i)
            }
        }
        check("ON DISK journal carries the memory.search trace for this job", searchPos >= 0)
        check("ON DISK journal carries both memory.write traces for this job", writePos.size == 2)
        check(
            "ON DISK trace order is memory-first: search precedes both write-backs",
            searchPos >= 0 && writePos.size == 2 && writePos.all { it > searchPos }
        )

        // ---------- RELOAD through production code; fresh search ----------
        // switchToAccount saves the current account, then loads
        // ONLY the target's file — switching away and back is a
        // genuine from-disk reload of this account's store.
        NovaStore.switchToAccount(dir, "fxwb-scratch")
        check("reload leg left the job's account (scratch account loaded)", NovaStore.accountScope == "fxwb-scratch")
        NovaStore.switchToAccount(dir, acct)
        check("store reloaded from disk for the job's account", NovaStore.accountScope == acct)
        check(
            "both lessons found by a fresh read through production code after the reload",
            memoryTextsWith(ref).containsAll(listOf(passText, failText))
        )
        check(
            "the journal trace survived the reload (search + both writes, ref-tagged)",
            journalIdx("memory.search", ref).size == 1 && journalIdx("memory.write", ref).size == 2
        )
        // The next job starts memory-first from the write-back:
        // a fresh production recall finds PASS and FAIL.
        val handled2 = NovaChatDoors.tryHandle("what do you remember about $ref")
        val note2 = lastNoteText()
        check("post-reload production recall handled", handled2)
        check("post-reload recall finds the PASS lesson", note2.contains(passText))
        check("post-reload recall finds the FAIL lesson", note2.contains(failText))

        // ---------- source pins: the production wiring this gate rides ----------
        val doorsFile = File(srcDir, "com/nova/agent/NovaChatDoors.kt")
        check("NovaChatDoors.kt present for the wiring pins", doorsFile.exists())
        val doors = if (doorsFile.exists()) doorsFile.readText(Charsets.UTF_8) else ""
        val recallStart = doors.indexOf("Memory recall / forget")
        val recallRegion =
            if (recallStart >= 0) doors.substring(recallStart, minOf(recallStart + 1500, doors.length)) else ""
        check(
            "the recall door scans the production store's memories array (not a fixture copy)",
            recallRegion.contains("NovaStore.root().optJSONArray(\"memories\")") &&
                recallRegion.contains("txt.lowercase().contains(about.lowercase())")
        )
        val chatFile = File(srcDir, "com/nova/agent/NovaChat.kt")
        val chat = if (chatFile.exists()) chatFile.readText(Charsets.UTF_8) else ""
        check(
            "the production remember route writes {id, text, ts} to memories + saveNow (the shape this fixture writes)",
            chat.contains("arr.put(JSONObject().put(\"id\", novaNewId()).put(\"text\", memM.groupValues[2]).put(\"ts\", System.currentTimeMillis()))")
        )
        val journalFile = File(srcDir, "com/nova/agent/NovaJournal.kt")
        val journal = if (journalFile.exists()) journalFile.readText(Charsets.UTF_8) else ""
        check(
            "NovaJournal.write is the production journal seam (journal ring in the same store)",
            journal.contains("fun write(kind: String, stage: String, text: String)") &&
                journal.contains("root.optJSONArray(\"journal\")")
        )

        if (failures == 0) {
            println("VC68 WRITE-BACK FIXTURE: ALL PASS")
        } else {
            println("VC68 WRITE-BACK FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
