package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * RecentRecordFixture — vc211 §C (owner order, 2026-11-30:
 * "she should remember everything — never forgetting
 * what she did or say").
 *
 *  C1  The digest names her recent chats: his last words
 *      and hers, from the conversation record.
 *  C2  The ACTIVE chat is excluded — its words ride the
 *      conversation itself.
 *  C3  Sessions ride newest first, capped at
 *      MAX_SESSIONS, with earlier chats named as standing
 *      in the cabinet.
 *  C4  Her deeds ride from the actions ring, newest
 *      first, capped at MAX_DEEDS.
 *  C5  The whole digest never exceeds DIGEST_CAP.
 *  C6  No record stands → the digest is empty (no empty
 *      claim in a first-ever chat).
 *  C7  The records the digest reads already file at
 *      birth: the cabinet's ONE index enumerates the
 *      chats store and the journal rings as nodes
 *      (structural auto-file — no save step).
 *  C8  The memory law is untouched: the digest core
 *      reads chats + actions only — it never reads or
 *      writes the memories store.
 *
 * Usage: RecentRecordFixture <tempdir> <tree-root>
 */
object RecentRecordFixture {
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

    private fun chat(id: String, title: String, vararg msgs: Triple<String, String, Long>): JSONObject {
        val arr = JSONArray()
        for ((kind, text, ts) in msgs) {
            arr.put(JSONObject().put("kind", kind).put("text", text).put("ts", ts))
        }
        return JSONObject().put("id", id).put("title", title).put("messages", arr)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val now = 1764600000000L
        val chats = JSONArray()
            .put(chat("c-first", "First chat", Triple("user", "the first ever ask", 500L), Triple("nova", "the first ever answer", 501L)))
            .put(chat("c-old", "Old chat", Triple("user", "an older ask", 1000L), Triple("nova", "an older answer", 1001L)))
            .put(chat("c-mid", "Middle chat", Triple("user", "fix the export please", 5000L), Triple("nova", "the export now lands in Downloads", 5001L)))
            .put(chat("c-new", "Newest chat", Triple("user", "what did we do yesterday", 9000L), Triple("nova", "we shipped the build", 9001L)))
            .put(chat("c-active", "Active chat", Triple("user", "the live ask", 9500L), Triple("nova", "the live answer", 9501L)))
        val actions = JSONArray()
            .put(JSONObject().put("text", "Everything export written").put("status", "done").put("ts", 8000L))
            .put(JSONObject().put("text", "Filed a cabinet note").put("status", "done").put("ts", 8500L))

        val digest = NovaRecentRecord.digest(chats, actions, "c-active", now)

        // ---- C1: her recent words ride ----
        check("C1 the digest names a recent chat's exchange",
            digest.contains("Middle chat") && digest.contains("fix the export please") &&
                digest.contains("the export now lands in Downloads"), digest.take(300))
        check("C1 the digest says whose words are whose",
            digest.contains("he said") && digest.contains("you said"))

        // ---- C2: the active chat is excluded ----
        check("C2 the active chat is excluded",
            !digest.contains("the live ask") && !digest.contains("Active chat"), digest.take(300))

        // ---- C3: recency + session cap ----
        val newestAt = digest.indexOf("Newest chat")
        val middleAt = digest.indexOf("Middle chat")
        check("C3 sessions ride newest first", newestAt >= 0 && middleAt > newestAt,
            "newest=$newestAt middle=$middleAt")
        check("C3 the chat past the cap is cut and named as standing",
            !digest.contains("the first ever ask") && digest.contains("stand whole in your cabinet"),
            digest.takeLast(200))

        // ---- C4: her deeds ----
        check("C4 her deeds ride, newest first",
            digest.contains("What you did lately:") &&
                digest.indexOf("Filed a cabinet note") in 1 until digest.indexOf("Everything export written"),
            digest.takeLast(300))

        // ---- C5: the bound ----
        val fat = JSONArray()
        for (i in 1..8) {
            fat.put(chat("c$i", "Chat $i",
                Triple("user", "u".repeat(400), 1000L + i), Triple("nova", "n".repeat(600), 1001L + i)))
        }
        val fatActions = JSONArray()
        for (i in 1..12) fatActions.put(JSONObject().put("text", "deed $i " + "d".repeat(200)).put("status", "done"))
        val fatDigest = NovaRecentRecord.digest(fat, fatActions, "", now)
        check("C5 the digest never exceeds its cap", fatDigest.length <= NovaRecentRecord.DIGEST_CAP,
            "len=${fatDigest.length}")

        // ---- C6: no record, no claim ----
        check("C6 empty record reads empty",
            NovaRecentRecord.digest(JSONArray(), JSONArray(), "", now).isEmpty())
        check("C6 null record reads empty",
            NovaRecentRecord.digest(null, null, "", now).isEmpty())

        // ---- C7: records file at birth (structural) ----
        val storeRoot = JSONObject()
            .put("chats", chats)
            .put("journal", JSONArray().put(
                JSONObject().put("ts", 7000L).put("kind", "export").put("stage", "run").put("text", "export ran")))
            .put("actions", actions)
        val tmp = File(args[0]).apply { mkdirs() }
        val index = NovaCabinetHome.buildIndex(tmp, storeRoot)
        val nodes = index.optJSONArray("nodes")
        var chatNodes = 0
        var journeyNodes = 0
        for (i in 0 until (nodes?.length() ?: 0)) {
            val n = nodes!!.optJSONObject(i) ?: continue
            when (n.optString("section", "")) {
                "chats" -> chatNodes++
                "journey" -> journeyNodes++
            }
        }
        check("C7 every chat stands as a cabinet node at birth", chatNodes == 5, "chatNodes=$chatNodes")
        check("C7 her journal stands as a cabinet node at birth", journeyNodes >= 1, "journeyNodes=$journeyNodes")

        // ---- C8: the memory law is untouched ----
        val coreSrc = File(root, "project/src/com/nova/agent/NovaRecentRecord.kt").readText(Charsets.UTF_8)
        check("C8 the digest core never touches the memories store",
            !coreSrc.contains("\"memories\"") && !coreSrc.contains("addMemory") && !coreSrc.contains("standingMemories"))
        val ctxSrc = File(root, "project/src/com/nova/agent/NovaContext.kt").readText(Charsets.UTF_8)
        check("C8 the digest is wired into the prompt assembly",
            ctxSrc.contains("NovaRecentRecord.digest"))

        println("RECENT-RECORD: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
