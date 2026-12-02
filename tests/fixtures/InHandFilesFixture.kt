package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject

/**
 * InHandFilesFixture — vc211 §B (owner order, 2026-11-30):
 * the files he gives her in chat are HELD — registered in
 * the cabinet's in-hand registry at intake, and re-handed
 * whole for the whole chat.
 *
 *  B1  A stored receipt is registrable; an unstored or
 *      unhashed record is not, and yields no fingerprint.
 *  B2  Registration lands in the standing registry: the
 *      entry stands with its fingerprint at its cabinet
 *      address (store:inHandFiles/<id>), and a re-need
 *      against the same fingerprint resolves HELD_SAME —
 *      no re-pull, no re-ask.
 *  B3  A chat's held files are gathered from its
 *      messages' attachment records (record + files[]),
 *      deduped by store id, in the order given.
 *  B4  The ride re-hands a text file's words (through the
 *      read seam) at any later point in the chat.
 *  B5  A binary file is named honestly by kind — never
 *      quoted as text.
 *  B6  The ride is bounded: never over RIDE_TOTAL_CAP,
 *      and what does not fit is named as standing in the
 *      held store, not dropped silently.
 *  B7  A fileless chat's ride is empty — its prompt is
 *      unchanged.
 *  B8  Source shape: the receipt funnel registers
 *      (NovaAttach.loadPicked → NovaInHandCabinet), and
 *      the ride is wired into NovaContext.
 *
 * Usage: InHandFilesFixture <tempdir> <tree-root>
 */
object InHandFilesFixture {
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

    private fun receipt(id: String, name: String, kind: String, sha: String, size: Long, textTotal: Long): JSONObject =
        JSONObject()
            .put("id", id).put("name", name).put("kind", kind)
            .put("mime", "text/plain").put("size", size)
            .put("sha256", sha).put("stored", true)
            .put("textTotal", textTotal)

    @JvmStatic
    fun main(args: Array<String>) {
        val root = java.io.File(args[1])
        val shaA = "a".repeat(64)
        val shaB = "b".repeat(64)
        val now = 1764500000000L

        // ---- B1: registrability + fingerprint ----
        val recA = receipt("att-1", "bench notes.txt", "text", shaA, 42L, 42L)
        check("B1 a stored receipt is registrable", NovaInHandFiles.registrable(recA))
        val fp = NovaInHandFiles.fingerprintOf(recA, now)
        check("B1 the fingerprint carries size + sha + date",
            fp != null && fp.size == 42L && fp.sha256 == shaA && fp.dateMs == now)
        check("B1 an unstored record is not registrable",
            !NovaInHandFiles.registrable(JSONObject().put("id", "x").put("sha256", shaA)))
        check("B1 an unhashed record yields no fingerprint",
            NovaInHandFiles.fingerprintOf(JSONObject().put("id", "x").put("stored", true), now) == null)

        // ---- B2: registration in the standing registry ----
        val storeRoot = JSONObject().put("inHandFiles", JSONArray())
        val entryId = NovaInHandCabinet.registerPull(
            storeRoot, "bench notes.txt", NovaInHandFiles.registryPath("att-1"),
            fp!!, "chat-one", now
        )
        val entry = NovaInHandCabinet.entry(storeRoot, "bench notes.txt", "attachments/att-1")
        check("B2 the entry stands with its fingerprint",
            entry != null && entry.optString("sha256", "") == shaA && entry.optLong("size", 0L) == 42L)
        check("B2 the cabinet address is the registry address",
            NovaInHandFiles.cabinetAddress(entryId) == "store:inHandFiles/$entryId" && entryId.isNotEmpty())
        check("B2 a re-need with the same fingerprint is HELD_SAME",
            NovaInHandCabinet.resolve(storeRoot, "bench notes.txt", "attachments/att-1", fp) ==
                NovaInHandCabinet.Resolution.HELD_SAME)

        // ---- B3: the chat's held files ----
        val chat = JSONObject().put("id", "chat-one").put("title", "Bench")
        val msgs = JSONArray()
        msgs.put(JSONObject().put("kind", "user").put("text", "here").put("attachment", recA))
        val multi = JSONObject().put("name", "pair").put("files", JSONArray()
            .put(receipt("att-2", "photo.png", "image", shaB, 900L, 0L))
            .put(receipt("att-1", "bench notes.txt", "text", shaA, 42L, 42L)))
        msgs.put(JSONObject().put("kind", "user").put("text", "and these").put("attachment", multi))
        msgs.put(JSONObject().put("kind", "nova").put("text", "got them"))
        chat.put("messages", msgs)
        val held = NovaInHandFiles.heldFilesOf(chat)
        check("B3 held files gathered + deduped by id, in order",
            held.size == 2 && held[0].id == "att-1" && held[1].id == "att-2",
            held.joinToString { it.id })
        check("B3 text vs binary told apart by the receipt's read",
            NovaInHandFiles.textReadable(held[0]) && !NovaInHandFiles.textReadable(held[1]))

        // ---- B4/B5: the ride ----
        val words = "the bench notes say the export lands in Downloads"
        val block = NovaInHandFiles.sessionBlock(chat) { id, cap ->
            if (id == "att-1") words.take(cap) to words.length.toLong() else null
        }
        check("B4 the text file's words ride again later in the chat", block.contains(words), block.take(200))
        check("B4 the block names the hold", block.contains("you hold them in-hand"))
        check("B5 the binary is named by kind, not quoted",
            block.contains("photo.png") && block.contains("not text"), block.take(300))
        check("B5 the binary's bytes are named as standing whole",
            block.contains("stand whole in your held store"))

        // ---- B6: the bound ----
        val bigChat = JSONObject().put("id", "chat-big")
        val bigMsgs = JSONArray()
        for (i in 1..6) {
            bigMsgs.put(JSONObject().put("kind", "user").put("text", "f$i")
                .put("attachment", receipt("att-b$i", "big$i.txt", "text", shaA, 5000L, 5000L)))
        }
        bigChat.put("messages", bigMsgs)
        val bigWords = "x".repeat(5000)
        val bigBlock = NovaInHandFiles.sessionBlock(bigChat) { _, cap -> bigWords.take(cap) to 5000L }
        check("B6 the ride never exceeds its cap", bigBlock.length <= NovaInHandFiles.RIDE_TOTAL_CAP,
            "len=${bigBlock.length}")
        check("B6 the overflow is named, not silent",
            bigBlock.contains("more held file(s)") || bigBlock.contains("stands in your held store"),
            bigBlock.takeLast(160))

        // ---- B7: no files, no block ----
        val bare = JSONObject().put("id", "chat-bare")
            .put("messages", JSONArray().put(JSONObject().put("kind", "user").put("text", "hi")))
        check("B7 a fileless chat's ride is empty",
            NovaInHandFiles.sessionBlock(bare) { _, _ -> null }.isEmpty())

        // ---- B8: source shape ----
        val attachSrc = java.io.File(root, "project/src/com/nova/agent/NovaAttach.kt").readText(Charsets.UTF_8)
        check("B8 the receipt funnel registers held files",
            attachSrc.contains("NovaInHandFiles.fingerprintOf(rec, now)") &&
                attachSrc.contains("NovaInHandCabinet.registerPull"))
        val ctxSrc = java.io.File(root, "project/src/com/nova/agent/NovaContext.kt").readText(Charsets.UTF_8)
        check("B8 the ride is wired into the prompt assembly",
            ctxSrc.contains("NovaInHandFiles.sessionBlock") && ctxSrc.contains("readStoredTextPrefix"))

        println("IN-HAND-FILES: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
