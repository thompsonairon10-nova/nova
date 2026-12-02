package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * CabinetOrderFixture — vc214 amendment §CABINET-ORDER
 * (owner order, 2026-12-01 14:35 EST: "it should start
 * uptop first — all the times today i have to scroll all
 * the way to the bottom"): every cabinet list reads
 * TOP-DOWN FROM THE NEWEST.
 *
 * Host proof of the presentation seam
 * (NovaCabinetHome.newestFirst) over synthetic index
 * records: dated entries come back newest first; entries
 * sharing a stamp keep their standing order; the filing
 * read (nodesOf) is untouched — the records and their
 * order on disk stand as they were; and the cabinet page's
 * section board (SECTIONS) keeps its standing order — this
 * leg governs entries inside lists, not the board. A
 * source-shape leg pins the page applying the seam.
 *
 * Usage: CabinetOrderFixture <tempdir> <laneRoot>
 */
object CabinetOrderFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun nodeJson(id: String, section: String, created: Long): JSONObject =
        JSONObject()
            .put("id", id).put("section", section)
            .put("l0", "Entry $id").put("l1", "").put("l2", "")
            .put("hand", "hers").put("created", created).put("changed", created)
            .put("links", JSONArray()).put("pinned", false)

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])

        // A section's entries as filed: oldest first on disk.
        val index = JSONObject().put(
            "nodes",
            JSONArray()
                .put(nodeJson("j-old", "journey", 1000L))
                .put(nodeJson("j-mid", "journey", 3000L))
                .put(nodeJson("j-new", "journey", 5000L))
                .put(nodeJson("j-tie-a", "journey", 4000L))
                .put(nodeJson("j-tie-b", "journey", 4000L))
        )
        val filed = NovaCabinetHome.nodesOf(index)
        check(
            "cabinet.filing-order-untouched",
            filed.map { it.id } == listOf("j-old", "j-mid", "j-new", "j-tie-a", "j-tie-b")
        )
        val reading = NovaCabinetHome.newestFirst(filed)
        check(
            "cabinet.newest-first",
            reading.map { it.id } == listOf("j-new", "j-tie-a", "j-tie-b", "j-mid", "j-old")
        )
        check(
            "cabinet.ties-keep-standing-order",
            reading.indexOfFirst { it.id == "j-tie-a" } < reading.indexOfFirst { it.id == "j-tie-b" }
        )

        // The board itself is not reordered: the sections
        // stand in their standing order.
        check(
            "cabinet.board-order-standing",
            NovaCabinetHome.SECTIONS == listOf(
                "memory", "goals", "people", "chats", "laws",
                "journey", "watchdog", "memorylog", "rollback",
                "lessons", "knowledge", "library", "inhand", "gaps"
            )
        )

        // The page applies the seam to its section lists.
        val pageSrc = File(root, "project/src/com/nova/agent/NovaCabinetPage.kt").readText()
        check(
            "cabinet.page-applies-seam",
            pageSrc.contains("NovaCabinetHome.newestFirst(nodes)")
        )

        if (failures == 0) {
            println("CABINETORDER FIXTURE: ALL PASS")
        } else {
            println("CABINETORDER FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
