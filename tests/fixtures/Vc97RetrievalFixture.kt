package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Vc97RetrievalFixture — host proof for vc97 Item 4 (owner
 * order 2026-11-19 12:07 EST: "it didn't search memory first"):
 * NovaRetrieval's staged lookup consults MEMORY → ARCHIVE →
 * EXPORT_INDEX → STORAGE, stops at the first hit, and touches
 * storage ONLY when no earlier stage answers.
 *
 * It drives the REAL production stage implementations
 * (NovaRetrieval.productionStages — dir-based over a real temp
 * store dir laid out exactly per the DESIGN-VC97 archive
 * contract: <storeDir>/nova_state_v1.json, archive/journal/
 * summary.json, archive/snapshots/index.json, archive/
 * exports.json) with a counting STORAGE stage over a real temp
 * storage dir, plus the pure resolve() core directly:
 *
 *  (a) answer in MEMORY → MEMORY hit, probe = [MEMORY],
 *      storage never invoked;
 *  (b) answer only in an EXPORTED snapshot (exports.json) →
 *      EXPORT_INDEX hit, probe = [MEMORY, ARCHIVE,
 *      EXPORT_INDEX], storage never invoked, hit names where
 *      the export went and what it holds;
 *  (c) answer in the in-app snapshot index → ARCHIVE hit,
 *      probe = [MEMORY, ARCHIVE], storage never invoked;
 *  (c2) answer in the journal summary.json (Item 5: summaries
 *      are what search reads) → ARCHIVE hit via the summary
 *      leg, storage never invoked;
 *  (d) answer only in storage → all four stages probed in
 *      charter order, STORAGE hit, storage invoked once;
 *  (e) total miss → null, all four stages probed in order;
 *  (f) pure-core legs: Stage declaration order IS the charter
 *      order; a blank query touches no stage; resolve stops at
 *      the first hit even when a later stage would also hit;
 *  (g) source greps: NovaPhoneTools wires device_files
 *      "search" through NovaRetrieval.resolve with the storage
 *      walk as its STORAGE stage, and both provider schemas
 *      carry the "search" action.
 *
 * Usage: Vc97RetrievalFixture <tempdir> <srcdir>
 * (<srcdir> = the tree's project/src, for the source greps.)
 */
object Vc97RetrievalFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun write(f: File, body: String) {
        f.parentFile?.mkdirs()
        f.writeText(body, Charsets.UTF_8)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        val srcDir = if (args.size > 1) File(args[1]) else File("project/src")

        // ---------- the world: one store dir + one storage dir ----------
        val storeDir = File(dir, "store")
        val archiveDir = File(storeDir, "archive")
        val storageDir = File(dir, "storage")
        storageDir.mkdirs()

        // MEMORY source: the store file. Tokens are unique per
        // stage so no stage can answer another stage's case.
        write(
            File(storeDir, NovaStore.STORE_FILE),
            JSONObject()
                .put(
                    "memories", JSONArray().put(
                        JSONObject().put("id", "fx-mem-1")
                            .put("text", "The amberfalcon build lives in the workshop folder")
                            .put("ts", 1L)
                    )
                )
                .put(
                    "actions", JSONArray().put(
                        JSONObject().put("text", "Built the amberfalcon prototype").put("status", "done").put("ts", 2L)
                    )
                )
                .toString()
        )
        // ARCHIVE source 1: journal summary (Item 5 shape).
        write(
            File(archiveDir, "journal/summary.json"),
            JSONObject().put(
                "entries", JSONArray().put(
                    JSONObject()
                        .put("key", "build|IllegalStateException|plumotter failed")
                        .put("where", "build")
                        .put("sample", "IllegalStateException: plumotter failed at step 3")
                        .put("newest", "IllegalStateException: plumotter failed at step 9")
                        .put("count", 4L)
                        .put("firstSeen", 10L)
                        .put("lastSeen", 20L)
                )
            ).toString()
        )
        // ARCHIVE source 2: snapshot index.
        write(
            File(archiveDir, "snapshots/index.json"),
            JSONObject().put(
                "entries", JSONArray().put(
                    JSONObject()
                        .put("id", "1000-velvetbadger")
                        .put("ts", 1000L)
                        .put("name", "velvetbadger checkpoint")
                        .put("reason", "run start")
                        .put("bytes", 123L)
                )
            ).toString()
        )
        // EXPORT_INDEX source: an exported snapshot only.
        write(
            File(archiveDir, "exports.json"),
            JSONObject().put(
                "entries", JSONArray().put(
                    JSONObject()
                        .put("ts", 2000L)
                        .put("kind", "snapshot")
                        .put("name", "nova-snapshot-cobaltquokka-2000.zip")
                        .put("displayName", "cobaltquokka snapshot")
                        .put("relativePath", "Download/Nova-Exports/nova-snapshot-cobaltquokka-2000.zip")
                        .put("holds", "snapshot: cobaltquokka build state, store + 3 working files")
                        .put("bytes", 456L)
                )
            ).toString()
        )
        // STORAGE source: a real file whose name is the token.
        write(File(storageDir, "onyxheron-notes.txt"), "the onyxheron notes\n")

        // Counting STORAGE stage: a real name search over the
        // temp storage dir (the production walk lives in
        // NovaPhoneTools behind Android roots; here the seam is
        // driven with the same contract — name substring, first
        // match — and the invocation count is the proof).
        var storageCalls = 0
        val storage: (String) -> NovaRetrieval.Hit? = { q ->
            storageCalls++
            val needle = q.lowercase()
            val found = storageDir.walkTopDown().firstOrNull {
                it.isFile && it.name.lowercase().contains(needle)
            }
            found?.let {
                NovaRetrieval.Hit(
                    NovaRetrieval.Stage.STORAGE, it.name, it.absolutePath, it.absolutePath
                )
            }
        }
        val stages = NovaRetrieval.productionStages(storeDir, storage)
        fun probeRun(q: String): Pair<NovaRetrieval.Hit?, List<NovaRetrieval.Stage>> {
            val probed = mutableListOf<NovaRetrieval.Stage>()
            val hit = NovaRetrieval.resolve(q, stages) { probed.add(it) }
            return hit to probed
        }

        val order = listOf(
            NovaRetrieval.Stage.MEMORY, NovaRetrieval.Stage.ARCHIVE,
            NovaRetrieval.Stage.EXPORT_INDEX, NovaRetrieval.Stage.STORAGE
        )

        // ---------- (f) pure-core legs ----------
        check(
            "Stage declaration order is the charter order (MEMORY, ARCHIVE, EXPORT_INDEX, STORAGE)",
            NovaRetrieval.Stage.values().toList() == order
        )
        run {
            val probed = mutableListOf<NovaRetrieval.Stage>()
            val hit = NovaRetrieval.resolve("   ", stages) { probed.add(it) }
            check("blank query resolves to null and touches no stage", hit == null && probed.isEmpty())
        }
        run {
            var lateCalls = 0
            val both = mapOf(
                NovaRetrieval.Stage.MEMORY to { _: String ->
                    NovaRetrieval.Hit(NovaRetrieval.Stage.MEMORY, "mem", "mem")
                },
                NovaRetrieval.Stage.STORAGE to { _: String ->
                    lateCalls++
                    NovaRetrieval.Hit(NovaRetrieval.Stage.STORAGE, "sto", "sto")
                }
            )
            val probed = mutableListOf<NovaRetrieval.Stage>()
            val hit = NovaRetrieval.resolve("anything", both) { probed.add(it) }
            check(
                "resolve stops at the first hit: MEMORY wins, STORAGE lambda never invoked",
                hit?.stage == NovaRetrieval.Stage.MEMORY && lateCalls == 0 &&
                    probed == listOf(NovaRetrieval.Stage.MEMORY)
            )
        }

        // ---------- (a) answer in memory ----------
        storageCalls = 0
        val (hitA, probeA) = probeRun("amberfalcon")
        check("(a) memory answer resolves as a MEMORY hit", hitA?.stage == NovaRetrieval.Stage.MEMORY)
        check("(a) probe shows MEMORY only", probeA == listOf(NovaRetrieval.Stage.MEMORY))
        check("(a) storage untouched", storageCalls == 0)
        check(
            "(a) hit carries the memory text",
            hitA?.detail?.contains("amberfalcon") == true
        )

        // ---------- (b) answer only in an exported snapshot ----------
        storageCalls = 0
        val (hitB, probeB) = probeRun("cobaltquokka")
        check(
            "(b) exported-snapshot answer resolves as an EXPORT_INDEX hit",
            hitB?.stage == NovaRetrieval.Stage.EXPORT_INDEX
        )
        check(
            "(b) probe order is MEMORY, ARCHIVE, EXPORT_INDEX",
            probeB == order.take(3)
        )
        check("(b) storage untouched", storageCalls == 0)
        check(
            "(b) hit names where the export went (relativePath)",
            hitB?.ref == "Download/Nova-Exports/nova-snapshot-cobaltquokka-2000.zip"
        )
        check(
            "(b) hit says what the export holds",
            hitB?.detail?.contains("cobaltquokka build state") == true
        )

        // ---------- (c) answer in the in-app snapshot index ----------
        storageCalls = 0
        val (hitC, probeC) = probeRun("velvetbadger")
        check(
            "(c) snapshot-index answer resolves as an ARCHIVE hit",
            hitC?.stage == NovaRetrieval.Stage.ARCHIVE
        )
        check("(c) probe order is MEMORY, ARCHIVE", probeC == order.take(2))
        check("(c) storage untouched", storageCalls == 0)
        check("(c) hit carries the snapshot id as its ref", hitC?.ref == "1000-velvetbadger")

        // ---------- (c2) answer in the journal summary ----------
        storageCalls = 0
        val (hitC2, probeC2) = probeRun("plumotter")
        check(
            "(c2) journal-summary answer resolves as an ARCHIVE hit",
            hitC2?.stage == NovaRetrieval.Stage.ARCHIVE
        )
        check("(c2) probe order is MEMORY, ARCHIVE", probeC2 == order.take(2))
        check("(c2) storage untouched", storageCalls == 0)
        check(
            "(c2) hit is the summary leg (sample line + repeat count, summaries are what search reads)",
            hitC2?.ref == "journal/summary.json" && (hitC2?.detail ?: "").contains("seen 4 times")
        )

        // ---------- (d) answer only in storage ----------
        storageCalls = 0
        val (hitD, probeD) = probeRun("onyxheron")
        check(
            "(d) storage-only answer resolves as a STORAGE hit",
            hitD?.stage == NovaRetrieval.Stage.STORAGE
        )
        check("(d) all four stages consulted in charter order, storage last", probeD == order)
        check("(d) storage invoked exactly once", storageCalls == 1)
        check(
            "(d) hit names the real storage file",
            hitD?.ref == File(storageDir, "onyxheron-notes.txt").absolutePath
        )

        // ---------- (e) total miss ----------
        storageCalls = 0
        val (hitE, probeE) = probeRun("ghosttokenzz")
        check("(e) total miss resolves to null", hitE == null)
        check("(e) all four stages consulted in charter order before the miss", probeE == order)
        check("(e) storage invoked exactly once", storageCalls == 1)

        // ---------- (g) source greps: the production wiring ----------
        val phoneToolsFile = File(srcDir, "com/nova/agent/NovaPhoneTools.kt")
        check("NovaPhoneTools.kt present for the grep proofs", phoneToolsFile.exists())
        val phoneTools = if (phoneToolsFile.exists()) phoneToolsFile.readText(Charsets.UTF_8) else ""
        check(
            "device_files \"search\" is wired through NovaRetrieval.resolve",
            phoneTools.contains("NovaRetrieval.resolve(query, stages)")
        )
        check(
            "the storage walk enters only as NovaRetrieval.liveStages' STORAGE stage",
            phoneTools.contains("NovaRetrieval.liveStages(storeDir)") &&
                phoneTools.contains("storageNameSearch(q, roots)")
        )
        check(
            "both provider schemas carry the \"search\" action",
            phoneTools.contains("oaEnum(\"photos\", \"files\", \"read_text\", \"search\")") &&
                phoneTools.contains("gEnum(\"photos\", \"files\", \"read_text\", \"search\")")
        )
        val retrievalFile = File(srcDir, "com/nova/agent/NovaRetrieval.kt")
        check("NovaRetrieval.kt present for the grep proofs", retrievalFile.exists())
        val retrieval = if (retrievalFile.exists()) retrievalFile.readText(Charsets.UTF_8) else ""
        check(
            "NovaRetrieval consults Stage.values() in order and stops at the first hit",
            retrieval.contains("for (stage in Stage.values())") &&
                retrieval.contains("if (hit != null) return hit")
        )

        if (failures == 0) {
            println("VC97 RETRIEVAL FIXTURE: ALL PASS")
        } else {
            println("VC97 RETRIEVAL FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
