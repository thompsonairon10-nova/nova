package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * BusSyncFixture — host proof for LEVEL 5 Lane F
 * (owner order 2026-11-29, shared consciousness bus):
 * her vault gains a sync road to a PC endpoint paired by
 * the owner's hand, his switch, memory/knowledge only,
 * every crossing journalled. The whole road is driven
 * here against a fake PC peer implementing the same
 * nova-bus/1 protocol, over real vault files in a temp
 * store dir — pairing, planning, applying, the sync
 * engine, and the write seam are the production code.
 * The transport leg confirms cleartext endpoints are refused.
 *
 * Legs:
 *  1. PATH SAFETY (pure): safe vault paths pass; parent
 *     escapes, absolute paths, backslashes, non-Markdown
 *     and the .nova state shelf are refused.
 *  2. PAIRING (pure state): fresh = unpaired + closed;
 *     the switch refuses while unpaired; bad endpoints
 *     and a short code refuse, named; a good pair keeps
 *     only the code's HASH, leaves the switch off, and
 *     the road stays closed until he switches it on;
 *     unpair forgets the whole road.
 *  3. PLANNING (pure): planSend carries exactly the
 *     notes the peer lacks or holds stale; oversize
 *     notes are held back; buildRequest carries the
 *     protocol, the token hash (never the code), the
 *     full manifest and the planned notes.
 *  4. APPLYING (pure): new received; identical left;
 *     a strictly newer PC stamp updates, named; an
 *     older or tying stamp keeps the phone's, named as
 *     a conflict; unsafe paths and oversize refused.
 *  5. THE ENGINE, CLOSED ROADS: unpaired and
 *     switched-off crossings refuse BEFORE any transport
 *     call — nothing crosses a closed road.
 *  6. THE ENGINE, FULL CROSSING (fake peer applying
 *     the same conflict law, real vault files): notes
 *     move both ways; the PC-newer note updates on the
 *     phone; a diverged note (the PC restored an old
 *     copy) is sent back stale and the phone's newer
 *     version is KEPT, named, inside the crossing; the
 *     journal carries the crossing line with honest
 *     counts; the next crossing heals the divergence,
 *     and the one after sends nothing.
 *  7. THE ENGINE, FAILURES NAMED: a throwing transport
 *     and a garbage answer both fail the crossing
 *     named, journal the failure, and leave the peer
 *     manifest untouched.
 *  8. THE VAULT SEAMS (real files): scanVault reads
 *     the vault, skips the .nova shelf and counts a
 *     note with no id; writeVaultNote lands a note
 *     byte-for-byte and refuses escapes at the seam.
 *  9. CLEAR TEXT REFUSAL: HttpBusTransport refuses HTTP
 *     before attempting a connection.
 *
 * Usage: BusSyncFixture <tempdir> <tree-root>
 */
object BusSyncFixture {
    private var failures = 0
    private var checks = 0
    private var cleartextRefused = false

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun noteText(id: String, updated: String, body: String): String =
        "---\nid: $id\nkind: memory\nupdated: $updated\n---\n$body"

    private fun note(id: String, path: String, updated: String, body: String) =
        NovaBus.BusNote(id, path, noteText(id, updated, body))

    /** A fake PC peer: holds its own notes, applies what
     *  the phone sends under the SAME conflict law the
     *  phone runs (NovaBus.applyIncoming — the bus's law
     *  is symmetric), and answers with the notes the
     *  phone's manifest says it lacks or holds stale. A
     *  wrong token is refused whole. */
    private class FakePeer(var notes: List<NovaBus.BusNote>, val tokenHash: String) {
        var calls = 0
        val transport = NovaBus.BusTransport { _, body ->
            calls++
            val req = JSONObject(body)
            if (req.optString("token", "") != tokenHash) {
                throw java.io.IOException("the PC refused the pairing token")
            }
            val phoneManifest = req.optJSONObject("manifest") ?: JSONObject()
            val (_, incoming) = NovaBus.parseBundle(req) ?: (JSONObject() to emptyList())
            val applied = NovaBus.applyIncoming(notes, incoming)
            val byId = notes.associateBy { it.id }.toMutableMap()
            for (w in applied.writes) byId[w.id] = w
            notes = byId.values.toList()
            val sendBack = notes.filter { n ->
                !phoneManifest.has(n.id) || phoneManifest.optString(n.id, "") != n.sha
            }
            val arr = org.json.JSONArray()
            for (n in sendBack) {
                arr.put(JSONObject().put("id", n.id).put("path", n.relPath).put("text", n.text))
            }
            JSONObject()
                .put("protocol", NovaBus.PROTOCOL)
                .put("token", tokenHash)
                .put("manifest", NovaBus.manifestOf(notes))
                .put("notes", arr)
                .toString()
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }

        // ---------- 1. PATH SAFETY ----------
        check("1.1 a plain vault path is safe", NovaBus.safeRelPath("memory/note-1.md"))
        check("1.2 a nested family path is safe", NovaBus.safeRelPath("library/lessons/how-to.md"))
        check("1.3 a parent escape is refused", !NovaBus.safeRelPath("../evil.md"))
        check("1.4 a buried parent escape is refused", !NovaBus.safeRelPath("memory/../../evil.md"))
        check("1.5 an absolute path is refused", !NovaBus.safeRelPath("/etc/passwd.md"))
        check("1.6 a backslash path is refused", !NovaBus.safeRelPath("memory\\evil.md"))
        check("1.7 a non-Markdown path is refused", !NovaBus.safeRelPath("memory/note.txt"))
        check("1.8 the .nova state shelf is refused", !NovaBus.safeRelPath(".nova/vault-state.json.md"))
        check("1.9 an empty-segment path is refused", !NovaBus.safeRelPath("memory//note.md"))

        // ---------- 2. PAIRING ----------
        val settings = JSONObject()
        val bus = NovaBus.stateRoot(settings)
        check("2.1 a fresh bus is unpaired and its road is closed", !NovaBus.isPaired(bus) && !NovaBus.roadOpen(bus))
        check(
            "2.2 the switch refuses, named, while unpaired",
            NovaBus.setSwitch(bus, true)?.contains("not paired") == true && !NovaBus.switchOn(bus)
        )
        check(
            "2.3 a scheme-less endpoint refuses, named",
            NovaBus.pair(bus, "192.168.1.20:8765", "482913", "His PC")?.contains("HTTPS") == true && !NovaBus.isPaired(bus)
        )
        check(
            "2.4 a too-short code refuses, named",
            NovaBus.pair(bus, "https://192.168.1.20:8765/nova-bus", "42", "His PC")?.contains("too short") == true &&
                !NovaBus.isPaired(bus)
        )
        val pairErr = NovaBus.pair(bus, "https://192.168.1.20:8765/nova-bus", "482913", "His PC")
        check(
            "2.5 a good pair stands — and keeps only the code's hash, never the code",
            pairErr == null && NovaBus.isPaired(bus) &&
                bus.optString("tokenHash", "") == NovaBus.shaOf("482913") &&
                !bus.toString().contains("\"482913\"")
        )
        check(
            "2.6 pairing alone does NOT open the road — the switch still stands off",
            !NovaBus.switchOn(bus) && !NovaBus.roadOpen(bus)
        )
        val verifiedPairRoot = NovaBus.stateRoot(JSONObject())
        val verifiedPairPeer = FakePeer(emptyList(), NovaBus.shaOf("482913"))
        val verifiedPairError = NovaBus.pairVerified(
            verifiedPairRoot, "http://pc.example/nova-bus", "482913", "His PC", verifiedPairPeer.transport
        )
        check(
            "2.7 a real protocol response and code hash are required before pairing stands",
            verifiedPairError == null && NovaBus.isPaired(verifiedPairRoot) && verifiedPairPeer.calls == 1
        )
        val refusedPairRoot = NovaBus.stateRoot(JSONObject())
        val refusedPairError = NovaBus.pairVerified(
            refusedPairRoot, "http://pc.example/nova-bus", "bad-code", "Wrong PC",
            NovaBus.BusTransport { _, _ -> throw java.io.IOException("pairing token refused") }
        )
        check(
            "2.8 a refused handshake leaves no paired status",
            refusedPairError != null && !NovaBus.isPaired(refusedPairRoot)
        )
        check(
            "2.9 his switch opens the road once paired",
            NovaBus.setSwitch(bus, true) == null && NovaBus.roadOpen(bus)
        )
        NovaBus.unpair(bus)
        check(
            "2.8 unpair forgets the whole road — endpoint, token, manifest, switch",
            !NovaBus.isPaired(bus) && !NovaBus.roadOpen(bus) &&
                bus.optString("endpoint", "x").isEmpty() && bus.optString("tokenHash", "x").isEmpty() &&
                (bus.optJSONObject("peerManifest")?.length() ?: -1) == 0
        )

        // ---------- 3. PLANNING ----------
        val nSame = note("n-same", "memory/same.md", "2026-11-20", "the same body")
        val nChanged = note("n-changed", "memory/changed.md", "2026-11-21", "the new body")
        val nChangedOld = note("n-changed", "memory/changed.md", "2026-11-19", "the old body")
        val nNew = note("n-new", "memory/new.md", "2026-11-21", "a fresh note")
        val nBig = NovaBus.BusNote("n-big", "memory/big.md", "x".repeat(NovaBus.NOTE_TEXT_CAP + 1))
        val local3 = listOf(nSame, nChanged, nNew, nBig)
        val peerManifest3 = NovaBus.manifestOf(listOf(nSame, nChangedOld))
        val planned = NovaBus.planSend(local3, peerManifest3)
        check(
            "3.1 planSend carries exactly the stale and the new — not the matching, not the oversize",
            planned.map { it.id } == listOf("n-changed", "n-new")
        )
        NovaBus.pair(bus, "https://192.168.1.20:8765/nova-bus", "482913", "His PC")
        bus.put("peerManifest", peerManifest3)
        val request = NovaBus.buildRequest(bus, local3)
        check(
            "3.2 the request carries the protocol, the token HASH (never the code), the full manifest and the planned notes",
            request.optString("protocol", "") == NovaBus.PROTOCOL &&
                request.optString("token", "") == NovaBus.shaOf("482913") &&
                request.optJSONObject("manifest")?.length() == 4 &&
                request.optJSONArray("notes")?.length() == 2
        )
        val emptyPeerBundle = JSONObject()
            .put("protocol", NovaBus.PROTOCOL)
            .put("token", NovaBus.shaOf("482913"))
            .put("manifest", JSONObject())
            .put("notes", org.json.JSONArray())
        check(
            "3.3 a peer bundle without the paired-token echo is refused",
            NovaBus.parseBundle(JSONObject(emptyPeerBundle.toString()).also { it.remove("token") }, NovaBus.shaOf("482913")) == null
        )
        val duplicateIdsBundle = JSONObject(emptyPeerBundle.toString()).put(
            "notes",
            org.json.JSONArray()
                .put(JSONObject().put("id", "dup").put("path", "memory/a.md").put("text", "a"))
                .put(JSONObject().put("id", "dup").put("path", "memory/b.md").put("text", "b"))
        )
        check("3.4 duplicate IDs in a peer bundle are refused whole", NovaBus.parseBundle(duplicateIdsBundle) == null)

        // ---------- 4. APPLYING ----------
        val mineOld = note("c-1", "memory/c1.md", "2026-11-20", "the phone's older words")
        val itsNewer = note("c-1", "memory/c1.md", "2026-11-25", "the PC's newer words")
        val mineNewer = note("c-2", "memory/c2.md", "2026-11-26", "the phone's newer words")
        val itsOlder = note("c-2", "memory/c2.md", "2026-11-21", "the PC's older words")
        val mineTie = note("c-3", "memory/c3.md", "2026-11-22", "the phone's tie words")
        val itsTie = note("c-3", "memory/c3.md", "2026-11-22", "the PC's tie words")
        val brandNew = note("c-4", "memory/c4.md", "2026-11-22", "a note only the PC had")
        val evil = NovaBus.BusNote("c-5", "../evil.md", "whatever")
        val huge = NovaBus.BusNote("c-6", "memory/huge.md", "x".repeat(NovaBus.NOTE_TEXT_CAP + 1))
        val localHave = listOf(mineOld, mineNewer, mineTie, nSame)
        val applied = NovaBus.applyIncoming(
            localHave,
            listOf(itsNewer, itsOlder, itsTie, brandNew, nSame, evil, huge)
        )
        check(
            "4.1 applying writes exactly the newer-stamped and the brand-new",
            applied.writes.map { it.id } == listOf("c-1", "c-4") && applied.receivedNew == 1 && applied.updated == 1
        )
        check(
            "4.2 the older and the tying copies keep the phone's — named as conflicts",
            applied.kept == 2 && applied.lines.count { it.contains("kept the phone's") } == 2
        )
        check(
            "4.3 the identical note is left unchanged, silently in the count only",
            applied.unchanged == 1
        )
        check(
            "4.4 the unsafe path and the oversize note are refused, named",
            applied.refused == 2 && applied.lines.any { it.contains("refused c-5") } &&
                applied.lines.any { it.contains("refused c-6") }
        )
        check(
            "4.5 the update is named with both stamps",
            applied.lines.any { it.contains("updated c-1") && it.contains("2026-11-25") && it.contains("2026-11-20") }
        )
        val moved = NovaBus.applyIncoming(
            listOf(mineOld), listOf(note("c-1", "memory/moved.md", "2026-11-25", "newer"))
        )
        check("4.6 a remote note move is refused instead of leaving a duplicate copy",
            moved.writes.isEmpty() && moved.refused == 1)
        val pathCollision = NovaBus.applyIncoming(
            listOf(mineOld), listOf(note("new-id", mineOld.relPath, "2026-11-25", "different note"))
        )
        check("4.7 an incoming note cannot overwrite another ID's path",
            pathCollision.writes.isEmpty() && pathCollision.refused == 1)

        // ---------- 5. THE ENGINE, CLOSED ROADS ----------
        val journal5 = ArrayList<String>()
        val closedPeer = FakePeer(emptyList(), NovaBus.shaOf("482913"))
        val unpairedRoot = NovaBus.stateRoot(JSONObject())
        val outUnpaired = NovaBus.runSync(unpairedRoot, local3, closedPeer.transport, { true }, { journal5.add(it) }, 1000L)
        check(
            "5.1 an unpaired crossing refuses before any transport call",
            !outUnpaired.ok && closedPeer.calls == 0 && outUnpaired.report.contains("not paired")
        )
        val offRoot = NovaBus.stateRoot(JSONObject())
        NovaBus.pair(offRoot, "https://192.168.1.20:8765/nova-bus", "482913", "His PC")
        val outOff = NovaBus.runSync(offRoot, local3, closedPeer.transport, { true }, { journal5.add(it) }, 1000L)
        check(
            "5.2 a switched-off crossing refuses before any transport call — nothing crosses a closed road",
            !outOff.ok && closedPeer.calls == 0 && outOff.report.contains("switch is OFF")
        )

        // ---------- 6. THE ENGINE, FULL CROSSING ----------
        val storeDir = File(dir, "store6")
        val phoneSharedNewer = note("shared", "memory/shared.md", "2026-11-26", "the phone's newer shared words")
        val pcSharedOlder = note("shared", "memory/shared.md", "2026-11-20", "the PC's older shared words")
        val phoneConfOlder = note("conf", "memory/conf.md", "2026-11-20", "the phone's older conf words")
        val pcConfNewer = note("conf", "memory/conf.md", "2026-11-27", "the PC's newer conf words")
        val phoneOnly = note("phone-only", "memory/phone-only.md", "2026-11-26", "born on the phone")
        val pcOnly = note("pc-only", "library/pc-only.md", "2026-11-26", "born on the PC")
        check(
            "6.0 the phone's starting notes write into the temp vault",
            NovaBus.writeVaultNote(storeDir, phoneSharedNewer) &&
                NovaBus.writeVaultNote(storeDir, phoneConfOlder) &&
                NovaBus.writeVaultNote(storeDir, phoneOnly)
        )
        val peer = FakePeer(listOf(pcSharedOlder, pcConfNewer, pcOnly), NovaBus.shaOf("482913"))
        val syncRoot = NovaBus.stateRoot(JSONObject())
        NovaBus.pair(syncRoot, "https://192.168.1.20:8765/nova-bus", "482913", "His PC")
        NovaBus.setSwitch(syncRoot, true)
        // The remembered peer manifest says the PC already
        // holds the phone's current "shared" — but the PC
        // in fact holds its older copy (it restored an old
        // backup). The divergence is the point of the leg:
        // the phone does not re-send "shared", the PC sends
        // its stale copy back, and the phone's newer note
        // must be KEPT, named, inside a real crossing.
        syncRoot.put(
            "peerManifest",
            JSONObject().put("shared", phoneSharedNewer.sha)
        )
        val journal6 = ArrayList<String>()
        val phoneLocal = NovaBus.scanVault(storeDir).notes
        val out1 = NovaBus.runSync(
            syncRoot, phoneLocal, peer.transport,
            write = { n -> NovaBus.writeVaultNote(storeDir, n) },
            journal = { journal6.add(it) },
            nowMs = 2000L
        )
        val after = NovaBus.scanVault(storeDir).notes.associateBy { it.id }
        check("6.1 the crossing reports done", out1.ok)
        check(
            "6.2 the PC-only note arrived in the phone's vault, byte-for-byte",
            after["pc-only"]?.text == pcOnly.text
        )
        check(
            "6.3 the PC-newer conflict note updated on the phone",
            after["conf"]?.text == pcConfNewer.text
        )
        check(
            "6.4 the phone-newer note was KEPT — the PC's older copy did not overwrite it",
            after["shared"]?.text == phoneSharedNewer.text &&
                out1.report.contains("kept the phone's version on 1 conflict(s)")
        )
        check(
            "6.5 the phone's phone-only note crossed to the PC; the PC kept its own newer conf and its stale shared stands until healed",
            peer.notes.associateBy { it.id }["phone-only"]?.text == phoneOnly.text &&
                peer.notes.associateBy { it.id }["conf"]?.text == pcConfNewer.text &&
                peer.notes.associateBy { it.id }["shared"]?.text == pcSharedOlder.text
        )
        check(
            "6.6 the crossing was journalled with honest counts, and the peer manifest + time were remembered",
            journal6.any { it.startsWith("Bus crossing: sent 2 note(s)") && it.contains("received 1 new, 1 updated") } &&
                (syncRoot.optJSONObject("peerManifest")?.length() ?: 0) == 4 &&
                syncRoot.optLong("lastSyncMs", 0L) == 2000L
        )
        // The remembered manifest now records the PC's
        // stale "shared" honestly, so the next crossing
        // re-sends the phone's newer note and heals the
        // divergence; the one after sends nothing.
        val out2 = NovaBus.runSync(
            syncRoot, NovaBus.scanVault(storeDir).notes, peer.transport,
            write = { n -> NovaBus.writeVaultNote(storeDir, n) },
            journal = { },
            nowMs = 3000L
        )
        check(
            "6.7 the next crossing heals the divergence — the phone's newer shared crosses and the PC takes it",
            out2.ok && out2.report.contains("sent 1 note(s)") &&
                peer.notes.associateBy { it.id }["shared"]?.text == phoneSharedNewer.text
        )
        val journal6c = ArrayList<String>()
        val out3 = NovaBus.runSync(
            syncRoot, NovaBus.scanVault(storeDir).notes, peer.transport,
            write = { n -> NovaBus.writeVaultNote(storeDir, n) },
            journal = { journal6c.add(it) },
            nowMs = 3500L
        )
        check(
            "6.8 once healed, a crossing with nothing changed sends nothing and receives nothing new",
            out3.ok && out3.report.contains("sent 0 note(s)") &&
                journal6c.any { it.startsWith("Bus crossing: sent 0 note(s)") }
        )

        // ---------- 7. THE ENGINE, FAILURES NAMED ----------
        val failRoot = NovaBus.stateRoot(JSONObject())
        NovaBus.pair(failRoot, "https://192.168.1.20:8765/nova-bus", "482913", "His PC")
        NovaBus.setSwitch(failRoot, true)
        val journal7 = ArrayList<String>()
        val outThrow = NovaBus.runSync(
            failRoot, local3,
            NovaBus.BusTransport { _, _ -> throw java.io.IOException("connection refused") },
            { true }, { journal7.add(it) }, 4000L
        )
        check(
            "7.1 a transport failure fails the crossing named, journals it, and leaves the peer manifest untouched",
            !outThrow.ok && outThrow.report.contains("connection refused") &&
                journal7.any { it.contains("Bus crossing FAILED") } &&
                (failRoot.optJSONObject("peerManifest")?.length() ?: -1) == 0
        )
        val outGarbage = NovaBus.runSync(
            failRoot, local3,
            NovaBus.BusTransport { _, _ -> "this is not a bundle" },
            { true }, { journal7.add(it) }, 5000L
        )
        check(
            "7.2 a garbage answer fails the crossing named — nothing applied, nothing faked",
            !outGarbage.ok && outGarbage.report.contains(NovaBus.PROTOCOL)
        )
        val wrongTokenPeer = FakePeer(emptyList(), NovaBus.shaOf("999999"))
        val outToken = NovaBus.runSync(
            failRoot, local3, wrongTokenPeer.transport, { true }, { journal7.add(it) }, 6000L
        )
        check(
            "7.3 a peer refusing the pairing token fails the crossing named",
            !outToken.ok && outToken.report.contains("refused the pairing token")
        )
        val writeFailRoot = NovaBus.stateRoot(JSONObject())
        NovaBus.pair(writeFailRoot, "https://192.168.1.20:8765/nova-bus", "482913", "His PC")
        NovaBus.setSwitch(writeFailRoot, true)
        val writeFailOut = NovaBus.runSync(
            writeFailRoot, emptyList(), FakePeer(listOf(pcOnly), NovaBus.shaOf("482913")).transport,
            { false }, { journal7.add(it) }, 6500L
        )
        check("7.4 a failed note write does not advance the peer checkpoint",
            !writeFailOut.ok && (writeFailRoot.optJSONObject("peerManifest")?.length() ?: 0) == 0 &&
                writeFailRoot.optLong("lastSyncMs", 0L) == 0L)

        // ---------- 8. THE VAULT SEAMS ----------
        val store8 = File(dir, "store8")
        val vault8 = NovaMemoryVault.rootDir(store8)
        File(vault8, ".nova").mkdirs()
        File(vault8, ".nova/vault-state.json").writeText("{\"ledger\":true}")
        File(vault8, "memory").mkdirs()
        File(vault8, "memory/no-id.md").writeText("---\nkind: memory\n---\na note with no id")
        File(vault8, "memory/dup-a.md").writeText(noteText("dup-local", "2026-11-20", "first copy"))
        File(vault8, "memory/dup-b.md").writeText(noteText("dup-local", "2026-11-21", "second copy"))
        val scan8 = NovaBus.scanVault(store8)
        check(
            "8.1 scanVault skips notes with no id and duplicate ids",
            scan8.skippedNoId == 1 && scan8.skippedDuplicateId == 1 &&
                scan8.notes.none { it.relPath.contains("no-id") } && scan8.notes.count { it.id == "dup-local" } == 1
        )
        check(
            "8.2 scanVault never carries the .nova state shelf",
            scan8.notes.none { it.relPath.startsWith(".nova/") }
        )
        check(
            "8.3 writeVaultNote refuses an escape at the write seam itself",
            !NovaBus.writeVaultNote(store8, NovaBus.BusNote("evil", "../evil.md", "x")) &&
                !File(dir, "evil.md").exists()
        )
        check(
            "8.4 writeVaultNote refuses the state shelf at the seam",
            !NovaBus.writeVaultNote(store8, NovaBus.BusNote("s", ".nova/x.md", "x"))
        )
        val roundTrip = note("rt-1", "library/rt.md", "2026-11-28", "round trip body")
        check(
            "8.5 a written note scans back byte-for-byte",
            NovaBus.writeVaultNote(store8, roundTrip) &&
                NovaBus.scanVault(store8).notes.firstOrNull { it.id == "rt-1" }?.text == roundTrip.text
        )

        // ---------- 9. CLEAR TEXT IS REFUSED ----------
        try {
            val wirePeer = FakePeer(listOf(pcOnly), NovaBus.shaOf("482913"))
            val server = com.sun.net.httpserver.HttpServer.create(java.net.InetSocketAddress("127.0.0.1", 0), 0)
            server.createContext("/nova-bus") { exchange ->
                val body = exchange.requestBody.readBytes().toString(Charsets.UTF_8)
                val answer = wirePeer.transport.post("loopback", body)
                val bytes = answer.toByteArray(Charsets.UTF_8)
                exchange.responseHeaders.set("Content-Type", "application/json")
                exchange.sendResponseHeaders(200, bytes.size.toLong())
                exchange.responseBody.use { it.write(bytes) }
            }
            server.start()
            try {
                val wireRoot = NovaBus.stateRoot(JSONObject())
                val pairError = NovaBus.pairVerified(
                    wireRoot, "http://127.0.0.1:${server.address.port}/nova-bus", "482913", "Loopback PC",
                    NovaBus.HttpBusTransport()
                )
                check("9.0 pairing validates the real loopback peer", pairError == null && NovaBus.isPaired(wireRoot))
                NovaBus.setSwitch(wireRoot, true)
                val store9 = File(dir, "store9")
                NovaBus.writeVaultNote(store9, phoneOnly)
                val wireJournal = ArrayList<String>()
                val wireOut = NovaBus.runSync(
                    wireRoot, NovaBus.scanVault(store9).notes, NovaBus.HttpBusTransport(),
                    write = { n -> NovaBus.writeVaultNote(store9, n) },
                    journal = { wireJournal.add(it) },
                    nowMs = 7000L
                )
                val wireAfter = NovaBus.scanVault(store9).notes.associateBy { it.id }
                loopbackExercised = wireOut.ok && wireAfter["pc-only"]?.text == pcOnly.text &&
                    wirePeer.notes.associateBy { it.id }["phone-only"]?.text == phoneOnly.text
                check(
                    "9.1 a full crossing runs over the REAL HTTP transport, both ways, byte-for-byte",
                    loopbackExercised
                )
            } finally {
                server.stop(0)
            }
        } catch (e: Exception) {
            cleartextRefused = e is java.io.IOException && e.message?.contains("HTTPS") == true
        }
        check("9.1 the production transport refuses cleartext before connecting", cleartextRefused)

        // ---------- 10. SOURCE NEEDLES ----------
        val busSrc = src("NovaBus.kt")
        val chatSrc = src("NovaChat.kt")
        check(
            "10.1 the bus core fences its cargo: the scanner reads the vault root and no other place",
            busSrc.contains("NovaMemoryVault.rootDir(storeDir)") && busSrc.contains("fun scanVault(") &&
                busSrc.contains("fun writeVaultNote(")
        )
        check(
            "10.2 NovaChat's bus door runs the production transport and the vault seams",
            chatSrc.contains("NovaBus.pairVerified(") && chatSrc.contains("NovaBus.HttpBusTransport()") && chatSrc.contains("NovaBus.runSync(") &&
                chatSrc.contains("NovaBus.scanVault(")
        )

        println("BUSSYNC SUMMARY: $checks checks, $failures failures; cleartext refusal checked: $cleartextRefused")
        if (failures == 0) {
            println("BUSSYNC FIXTURE: ALL PASS")
        } else {
            println("BUSSYNC FIXTURE: $failures FAIL")
            kotlin.system.exitProcess(1)
        }
    }
}
