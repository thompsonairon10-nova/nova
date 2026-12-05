package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * THE CABINET BUILD — the fixture for NovaCabinetHome, the
 * one place for everything she keeps (owner, 2026-11-24).
 *
 * C1  Migration counts: every existing store's before
 *     count equals its after count (the laws source is the
 *     one honest exception — an empty registry is SEEDED,
 *     0 -> 12, and the seed is the migration's own act).
 * C2  Tiers at birth: after migration, every node in the
 *     one index is tiered (an L0 label and an L2 address);
 *     there is no untiered piece.
 * C3  Records auto-file: watchdog lines, journal lines and
 *     rollback saves stand as cabinet nodes with NO filing
 *     call — the index over the live stores is the filing.
 * C4  Memories don't auto-file (the standing memory law,
 *     untouched): a chat carrying an unsaved fact yields
 *     NO memory node; the same chat filed on his word
 *     through NovaCabinetFiling yields its memory nodes.
 * C5  His hand in every section: write / edit / delete
 *     doors land in memory, journey, watchdog, knowledge
 *     and the gaps list; his entries carry his hand.
 * C6  The cull guard: his entries are never cullable, hers
 *     are; a simulated end-of-job cull leaves his records
 *     byte-identical.
 * C7  One index, scan-then-open: a scan finds a node by
 *     its label without opening any body; openNode opens
 *     exactly the one body asked for.
 * C8  Both-way links: two records naming each other stand
 *     linked in both directions in the index's link map.
 * C9  Scope guard (his words: the build "will keep all
 *     the app settings and how she talks to me and what
 *     she installed in her"): the settings/personality
 *     corner of the store is byte-identical after
 *     migration and after every door act in this fixture.
 * C10 The names rule on the home itself: the creator
 *     stamp names the owner with time and date, in the
 *     settled form.
 *
 * main(args): args[0] = temp dir. Exits 1 on any failure.
 */
object CabinetFixture {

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

    private fun rec(id: String, text: String, ts: Long, hand: String = ""): JSONObject {
        val r = JSONObject().put("id", id).put("text", text).put("ts", ts)
        if (hand.isNotEmpty()) r.put("hand", hand)
        return r
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0]); tmp.mkdirs()
        val now = 1764000000000L
        val storeDir = File(tmp, "store"); storeDir.mkdirs()
        File(storeDir, NovaStore.STORE_FILE).writeText("{\"version\":1}", Charsets.UTF_8)

        // The scope-guard corner: settings + personality,
        // serialized once here and compared byte-for-byte
        // at the end (C9).
        val settings = JSONObject()
            .put("voiceName", "Her Voice")
            .put("routerOn", true)
            .put("quietMs", 600000L)
        val root = JSONObject()
            .put("memories", JSONArray())
            .put("goals", JSONArray())
            .put("people", JSONArray())
            .put("chats", JSONArray())
            .put("journal", JSONArray())
            .put("watchdogLog", JSONArray())
            .put("settings", settings)
            .put("soul", "She talks the way she talks; this line is hers.")
        val guardedBefore = settings.toString() + "|" + root.optString("soul", "")

        // Seed the existing stores as they stand in the
        // shipped app.
        val mems = root.getJSONArray("memories")
        mems.put(rec("m-hers", "Her note about the workshop shelf", now - 3000))
        mems.put(rec("m-his", "His note: the blue mug is his", now - 2000, "his"))
        mems.getJSONObject(0).put("links", JSONArray().put("m-his"))
        mems.getJSONObject(1).put("links", JSONArray().put("m-hers"))
        root.getJSONArray("goals").put(rec("g1", "Finish the cabinet build", now - 1000))
        root.getJSONArray("people").put(
            JSONObject().put("id", "p1").put("name", "Workshop Friend")
                .put("text", "Runs the bench next door").put("ts", now - 900)
        )
        root.getJSONArray("chats").put(
            JSONObject().put("id", "c1").put("title", "Morning talk")
                .put("text", "").put("ts", now - 800)
        )
        val journal = root.getJSONArray("journal")
        journal.put(JSONObject().put("ts", now - 700).put("kind", "job").put("stage", "done").put("text", "A job ran and settled"))
        journal.put(JSONObject().put("ts", now - 600).put("kind", "chat-filing").put("stage", "filed").put("text", "A chat was filed on his word"))
        journal.put(JSONObject().put("ts", now - 500).put("kind", "memory").put("stage", "prune").put("text", "A memory was pruned"))
        val wd = root.getJSONArray("watchdogLog")
        wd.put(JSONObject().put("ts", now - 400).put("kind", "stop").put("line", "Watchdog stopped a forbidden action"))
        wd.put(JSONObject().put("ts", now - 300).put("kind", "selfwatch-healed").put("line", "Watchdog healed a stuck step"))
        val snapsDir = File(storeDir, "snapshots"); snapsDir.mkdirs()
        File(snapsDir, "${now - 200}.json").writeText("{\"state\":\"one\"}", Charsets.UTF_8)
        File(snapsDir, "${now - 100}.json").writeText("{\"state\":\"two\"}", Charsets.UTF_8)
        NovaStore.setPinnedIn(storeDir, now - 100, true)

        NovaMemoryVault.migrate(storeDir, root)
        val counts = NovaCabinetHome.migrate(storeDir, root, now)
        val index = NovaCabinetHome.buildIndex(storeDir, root)
        val nodes = NovaCabinetHome.nodesOf(index)
        val bySection = nodes.groupBy { it.section }

        // ---- C1: migration counts ----
        val lawCount = counts.firstOrNull { it.source == "laws" }
        check(
            "C1 counts match before/after (laws seed excepted)",
            counts.filter { it.source != "laws" }.all { it.before == it.after } &&
                lawCount != null && lawCount.before == 0 && lawCount.after == 12,
            counts.joinToString { "${it.source}:${it.before}->${it.after}" }
        )
        val idx = NovaCabinetHome.indexCounts(index)
        check(
            "C1 the one index carries every section's count",
            (idx["memory"] ?: 0) == 2 && (idx["goals"] ?: 0) == 1 && (idx["people"] ?: 0) == 1 &&
                (idx["chats"] ?: 0) == 1 && (idx["journey"] ?: 0) == 3 && (idx["memorylog"] ?: 0) == 2 &&
                (idx["watchdog"] ?: 0) == 2 && (idx["rollback"] ?: 0) == 2 && (idx["laws"] ?: 0) == 12,
            // RP-100-2 (owner's order, build 100 freeze, 2026-11-29):
            // the count stands back at 12 — the Master Law Book node the
            // law-book build added (12 -> 13 at vc191) is removed with
            // the book itself; the Laws section is the 12 registry laws
            // again, and the registry's own count stands at 12 as before.
            idx.toString()
        )

        // ---- C2: tiers at birth ----
        check(
            "C2 every node tiered at birth",
            nodes.isNotEmpty() && nodes.all { NovaCabinetHome.isTiered(it.l0, it.l2) },
            "untiered: " + nodes.filter { !NovaCabinetHome.isTiered(it.l0, it.l2) }.map { it.id }
        )

        // ---- C3: records auto-file (no filing call made) ----
        check(
            "C3 records stand as nodes on indexing alone",
            (bySection["watchdog"]?.size ?: 0) == 2 && (bySection["journey"]?.size ?: 0) == 3 &&
                (bySection["rollback"]?.size ?: 0) == 2,
            bySection.mapValues { it.value.size }.toString()
        )
        check(
            "C3 a pinned save stands pinned in the index",
            bySection["rollback"]?.any { it.pinned } == true
        )

        // ---- C4: memories don't auto-file ----
        val chat = JSONObject().put("id", "c-unfiled").put("title", "Unfiled talk").put("messages", JSONArray()
            .put(JSONObject().put("role", "user").put("text", "The spare key hangs by the door").put("ts", now - 50))
            .put(JSONObject().put("role", "assistant").put("text", "Noted for now").put("ts", now - 40)))
        root.getJSONArray("chats").put(chat)
        val idxBeforeFiling = NovaCabinetHome.buildIndex(storeDir, root)
        check(
            "C4 an unsaved chat fact is NOT a memory node",
            NovaCabinetHome.nodesOf(idxBeforeFiling).none { it.section == "memory" && it.l0.contains("spare key") }
        )
        val provider = NovaCabinetFiling.FilingProvider { _, _ ->
            """{"l0":"Door chat","l1":"Overview","facts":["The spare key hangs by the door"],"decisions":["Keep it there"]}"""
        }
        val filed = NovaCabinetFiling.fileChatDetailed(root, chat, provider)
        val idxAfterFiling = NovaCabinetHome.buildIndex(storeDir, root)
        check(
            "C4 filed on his word, the fact IS a memory node",
            filed.outcome == NovaCabinetFiling.FilingOutcome.FILED &&
                NovaCabinetHome.nodesOf(idxAfterFiling).any { it.section == "memory" && it.l0.contains("spare key") },
            filed.outcome.toString()
        )

        val failedChat = JSONObject().put("id", "c-persist-fail").put("title", "Storage failure")
            .put("messages", JSONArray()
                .put(JSONObject().put("id", "u-persist-fail").put("kind", "user").put("text", "Keep the blue key here"))
                .put(JSONObject().put("id", "n-persist-fail").put("kind", "nova").put("text", "I will remember")))
        val failedBefore = failedChat.toString()
        val memoriesBeforeFailedSave = root.getJSONArray("memories").length()
        val failed = NovaCabinetFiling.fileChatDetailed(
            root, failedChat,
            NovaCabinetFiling.FilingProvider { _, _ ->
                """{"l0":"Storage failure","l1":"","facts":["Keep the blue key here"],"decisions":[]}"""
            },
            NovaCabinetFiling.FilingPersistence { false }
        )
        check(
            "C4 failed persistence rolls back memory and coverage",
            failed.outcome == NovaCabinetFiling.FilingOutcome.BLOCKED_PERSISTENCE &&
                failedChat.toString() == failedBefore &&
                root.getJSONArray("memories").length() == memoriesBeforeFailedSave,
            "outcome=${failed.outcome}, cabinet=${failedChat.optJSONObject("cabinet")}, memories=${root.getJSONArray("memories").length()}"
        )

        // ---- C5: his hand in every section ----
        val memCountBefore = root.getJSONArray("memories").length()
        val wMem = NovaCabinetHome.hisWrite(storeDir, root, "memory", "", "His hand wrote this memory", now + 1)
        check("C5 his write lands in memory, under his hand", wMem != null && wMem.hand == "his" &&
            root.getJSONArray("memories").length() == memCountBefore + 1)
        fun memText(id: String): String {
            val arr = root.getJSONArray("memories")
            for (k in 0 until arr.length()) {
                if (arr.getJSONObject(k).optString("id", "") == id) return arr.getJSONObject(k).optString("text", "")
            }
            return ""
        }
        check("C5 his edit lands", wMem != null &&
            NovaCabinetHome.hisEdit(storeDir, root, wMem, "His hand edited this memory", now + 2) &&
            memText(wMem.id) == "His hand edited this memory")
        val wJ = NovaCabinetHome.hisWrite(storeDir, root, "journey", "", "He walked the bench himself", now + 3)
        check("C5 his write lands in the journey log", wJ != null &&
            (0 until root.getJSONArray("journal").length()).any {
                val e = root.getJSONArray("journal").getJSONObject(it)
                e.optString("text", "") == "He walked the bench himself" && e.optString("hand", "") == "his"
            })
        val wW = NovaCabinetHome.hisWrite(storeDir, root, "watchdog", "", "He checked the watchdog himself", now + 4)
        check("C5 his write lands in the watchdog log", wW != null &&
            (0 until root.getJSONArray("watchdogLog").length()).any {
                val e = root.getJSONArray("watchdogLog").getJSONObject(it)
                e.optString("line", "") == "He checked the watchdog himself" && e.optString("hand", "") == "his"
            })
        val wG = NovaCabinetHome.hisWrite(storeDir, root, "gaps", "Study the frame road", "Frames across the whole video", now + 5)
        check("C5 his write lands on the gaps list", wG != null &&
            NovaStudyRoads.gaps(root).any { it.optString("hand", "") == "his" })
        val wK = NovaCabinetHome.hisWrite(storeDir, root, "knowledge", "Bench note", "His own bench note, in his words", now + 6)
        check("C5 his write lands in knowledge", wK != null &&
            NovaLearn.allNotes(storeDir).any { it.props["source"]?.startsWith("owner:") == true })

        // ---- C6: the cull guard ----
        val hisNode = NovaCabinetHome.nodesOf(NovaCabinetHome.buildIndex(storeDir, root))
            .firstOrNull { it.section == "memory" && it.id == wMem?.id }
        val hersNode = NovaCabinetHome.nodesOf(NovaCabinetHome.buildIndex(storeDir, root))
            .firstOrNull { it.section == "memory" && it.id == "m-hers" }
        check("C6 his entries are never cullable, hers are",
            hisNode != null && !NovaCabinetHome.cullable(hisNode) &&
                hersNode != null && NovaCabinetHome.cullable(hersNode))
        val hisBytesBefore = root.getJSONArray("memories").getJSONObject(1).toString()
        // A simulated end-of-job cull: every cullable memory
        // record is struck; his must stand byte-identical.
        val memArr = root.getJSONArray("memories")
        var i = memArr.length() - 1
        while (i >= 0) {
            val r = memArr.getJSONObject(i)
            if (NovaCabinetHome.cullableRecord(r)) memArr.remove(i)
            i--
        }
        check("C6 his record survives a cull byte-identical",
            (0 until memArr.length()).any {
                memArr.getJSONObject(it).optString("id", "") == "m-his" &&
                    memArr.getJSONObject(it).toString() == hisBytesBefore
            })

        // ---- C7: scan-then-open over the one index ----
        val idxNow = NovaCabinetHome.buildIndex(storeDir, root)
        val found = NovaCabinetHome.scan(idxNow, "blue mug")
        check("C7 scan finds by label, bodies unopened",
            found.any { it.id == "m-his" } && found.all { it.l2.isNotEmpty() })
        val body = found.firstOrNull { it.id == "m-his" }?.let { NovaCabinetHome.openNode(storeDir, root, it) }
        check("C7 openNode opens the one body", body?.contains("blue mug") == true, body ?: "null")

        // ---- C8: both-way links ----
        val linkMap = NovaCabinetHome.linksBothWays(NovaCabinetHome.nodesOf(idxNow))
        check("C8 links stand in both directions",
            linkMap["m-hers"]?.contains("m-his") == true && linkMap["m-his"]?.contains("m-hers") == true,
            linkMap.toString())

        // ---- his delete door ----
        val delTarget = NovaCabinetHome.nodesOf(NovaCabinetHome.buildIndex(storeDir, root))
            .firstOrNull { it.section == "memory" && it.id == wMem?.id }
        check("C5 his delete lands", delTarget != null && NovaCabinetHome.hisDelete(storeDir, root, delTarget) &&
            (0 until root.getJSONArray("memories").length()).none {
                root.getJSONArray("memories").getJSONObject(it).optString("id", "") == wMem?.id
            })

        // ---- C9: scope guard ----
        val guardedAfter = root.getJSONObject("settings").toString() + "|" + root.optString("soul", "")
        check("C9 settings + personality byte-identical", guardedBefore == guardedAfter)

        // ---- C10: the creator stamp ----
        val stamp = NovaCabinetHome.stampLine(now)
        check("C10 creator line names the owner, with time and date",
            NovaCabinetHome.creatorLine(now) == "Creator: Airon D Thompson. Aka harlem · $stamp" &&
                stamp.matches(Regex("[A-Z][a-z]{2} \\d{1,2}, \\d{4} · \\d{1,2}:\\d{2} [AP]M")),
            NovaCabinetHome.creatorLine(now))

        println("CabinetFixture: $passes passed, $failures failed")
        if (failures > 0) System.exit(1)
    }
}
