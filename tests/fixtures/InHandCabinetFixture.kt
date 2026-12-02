package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject

/**
 * THE CABINET BUILD — the fixture for NovaInHandCabinet,
 * the in-hand registry (owner, 2026-11-24): a file she
 * pulls is a held file — copy's fingerprint (size /
 * checksum / date) kept at a cabinet address; re-needing
 * it is a fingerprint check, never a new search; a
 * changed fingerprint is re-pulled with the change noted.
 * The registry lives in the store, so a held file survives
 * across chats — the registry carries no chat scope.
 *
 * H1  A pull registers: entry stands with its fingerprint
 *     and its cabinet address (store:inHandFiles/<id>).
 * H2  A re-need against the same fingerprint resolves
 *     HELD_SAME — no new search, no re-pull.
 * H3  A changed source resolves CHANGED; noteChange takes
 *     the new fingerprint and writes the change (from/to
 *     checksums and sizes) into the entry's change log.
 * H4  A missing source resolves MISSING; an unknown label
 *     resolves UNKNOWN.
 * H5  A re-pull of the same label + path updates the one
 *     entry in place — the registry never holds duplicates
 *     of one held file, and its change log survives.
 * H6  His drop removes the entry.
 *
 * main(args): args[0] = temp dir (unused; the registry is
 * store-shaped). Exits 1 on any failure.
 */
object InHandCabinetFixture {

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
        val root = JSONObject().put("inHandFiles", JSONArray())
        val t1 = 1764000000000L
        val v1 = "the file as first pulled".toByteArray(Charsets.UTF_8)
        val v2 = "the file, edited since".toByteArray(Charsets.UTF_8)
        val fp1 = NovaInHandCabinet.fingerprintOf(v1, t1)
        val fp2 = NovaInHandCabinet.fingerprintOf(v2, t1 + 1000)

        // ---- H1: a pull registers ----
        val id = NovaInHandCabinet.registerPull(root, "bench notes", "files/bench.txt", fp1, "chat-one", t1)
        val e1 = NovaInHandCabinet.entry(root, "bench notes", "files/bench.txt")
        check("H1 a pull registers with its fingerprint", id.isNotEmpty() && e1 != null &&
            e1.optString("sha256", "") == fp1.sha256 && e1.optLong("size", 0L) == fp1.size &&
            e1.optLong("date", 0L) == t1)
        check("H1 the fingerprint is a real checksum of the bytes",
            fp1.sha256.length == 64 && fp1.sha256 != fp2.sha256 && fp1.size == v1.size.toLong())

        // ---- H2: same fingerprint = held ----
        check("H2 a re-need with the same fingerprint is HELD_SAME",
            NovaInHandCabinet.resolve(root, "bench notes", "files/bench.txt",
                NovaInHandCabinet.fingerprintOf(v1, t1 + 5000)) == NovaInHandCabinet.Resolution.HELD_SAME)

        // ---- H3: changed fingerprint = re-pull, change noted ----
        check("H3 a changed source resolves CHANGED",
            NovaInHandCabinet.resolve(root, "bench notes", "files/bench.txt", fp2) ==
                NovaInHandCabinet.Resolution.CHANGED)
        check("H3 noteChange takes the new fingerprint and logs the change",
            NovaInHandCabinet.noteChange(root, "bench notes", "files/bench.txt", fp2, t1 + 2000) &&
                NovaInHandCabinet.entry(root, "bench notes", "files/bench.txt")?.optString("sha256", "") == fp2.sha256)
        val changes = NovaInHandCabinet.entry(root, "bench notes", "files/bench.txt")?.optJSONArray("changes")
        check("H3 the change log names from/to checksums and sizes",
            changes != null && changes.length() == 1 &&
                changes.getJSONObject(0).optString("fromSha", "") == fp1.sha256 &&
                changes.getJSONObject(0).optString("toSha", "") == fp2.sha256 &&
                changes.getJSONObject(0).optLong("fromSize", 0L) == fp1.size &&
                changes.getJSONObject(0).optLong("toSize", 0L) == fp2.size)
        check("H3 after the re-pull the held fingerprint resolves HELD_SAME again",
            NovaInHandCabinet.resolve(root, "bench notes", "files/bench.txt", fp2) ==
                NovaInHandCabinet.Resolution.HELD_SAME)

        // ---- H4: missing / unknown ----
        check("H4 a missing source resolves MISSING",
            NovaInHandCabinet.resolve(root, "bench notes", "files/bench.txt", null) ==
                NovaInHandCabinet.Resolution.MISSING)
        check("H4 an unknown label resolves UNKNOWN",
            NovaInHandCabinet.resolve(root, "never pulled", "files/none.txt", fp1) ==
                NovaInHandCabinet.Resolution.UNKNOWN)

        // ---- H5: re-pull updates in place ----
        val id2 = NovaInHandCabinet.registerPull(root, "bench notes", "files/bench.txt", fp1, "chat-two", t1 + 3000)
        check("H5 a re-pull updates the one entry (no duplicate, log kept)",
            id2 == id && NovaInHandCabinet.entries(root).size == 1 &&
                (NovaInHandCabinet.entry(root, "bench notes", "files/bench.txt")?.optJSONArray("changes")?.length() ?: 0) == 1)

        // ---- H6: his drop ----
        check("H6 his drop removes the entry",
            NovaInHandCabinet.drop(root, id) && NovaInHandCabinet.entries(root).isEmpty())

        println("InHandCabinetFixture: $passes passed, $failures failed")
        if (failures > 0) System.exit(1)
    }
}
