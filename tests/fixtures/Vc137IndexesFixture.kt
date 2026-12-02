package com.nova.agent

import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipFile
import org.json.JSONObject

/**
 * Vc137IndexesFixture — host proof for the vc137 FREEZE
 * (129/15.5.37, on vc115's frozen base): the eleven
 * verified reference index shelves move inside her, on
 * their own leg (INSPECTION-AND-DESIGN §§2-5, §7), and
 * the fallback-audit fix set lands beside them.
 *
 * FREEZE ADAPTATION (2026-11-21, pre-freeze, of record):
 * this fixture was written in Phase 2 against a base
 * carrying vc136's coding-database (KB) leg. The freeze
 * base has NO KB leg — the database is vc136's own
 * freeze later — so: the cargo is the eleven shelves of
 * the freeze charter (the Phase 2 four + aiml, databases,
 * security, embedded, networking, web, ios); every KB
 * leg is REMOVED and replaced by (a) the source-marker
 * separation leg (each library's marker is its own) and
 * (b) a composition pin proving the KB leg's ABSENCE on
 * this base with its umbrella slot named for vc136; the
 * byte table is the freeze table recorded from the
 * files/ originals (INDEXES-SHA256-TABLE-FREEZE.txt);
 * the prompt pins are re-derived from the freeze's own
 * shipped texts (the NovaContext block stands after the
 * SOURCE block — there is no database block on this
 * base — and carries the Amendment 5 silence redraw:
 * an ordinary miss is quiet, a failed library setup is
 * announced); the documents census is 41 on this base
 * (indexes.md the one addition; coding-database.md
 * arrives with vc136 and takes it to 42); and a fixset
 * section pins the audit fix set's pure seams + source
 * shapes. No Phase 2 check was relaxed: every surviving
 * leg stands verbatim or stronger.
 *
 * Sections (design §7 leg groups):
 *  shape   — the built bundle (build-out/build/
 *            nova-indexes.zip): member set exact (the 185
 *            verbatim files under indexes/<shelf>/ + the
 *            generated master INDEX.md + MANIFEST.json),
 *            MANIFEST per-shelf counts/totals/hash table
 *            recomputed, the bundle's SHA-256 == the
 *            generated NovaIndexesPin, the pin's
 *            versionCode == MANIFEST == the manifest's.
 *  bytes   — the charter's core proof, two hops, no hop
 *            trusted: every tree/indexes file's SHA-256 ==
 *            the lane table recorded from the files/
 *            originals (INDEXES-SHA256-TABLE-FREEZE.txt at
 *            the lane root), and every bundle member's
 *            bytes byte-identical to its tree file.
 *            Honest-marker pins ride the same leg: the
 *            BugsInPy per-entry "not in the dataset
 *            metadata" marker, the work index's exactly-27
 *            disagreement headings, the functional
 *            model-id line in vc101.md intact, the Android
 *            index's no-USE-IT line, the BugsInPy
 *            501-record reconciliation line.
 *  scan    — one find per shelf by the §5.4 road,
 *            mechanically (grep the shelf's INDEX.md, open
 *            the one entry, read its verdict), over an
 *            extracted-shape copy of the bundle — eleven
 *            shelves — plus the master-index leg.
 *  miss    — a nonsense token hits nothing in any shelf;
 *            the silence-redraw prompt texts pinned in
 *            all three placements (a miss is nothing and
 *            stays quiet; a failed setup is announced).
 *  extract — the leg's pure seams (isSafeIndexesPath
 *            prefix rule; indexesMarkerText /
 *            indexesMarkerCurrent grammar: current / stale
 *            / sha-mismatch / absent / corrupt / missing
 *            trailing colon; the source marker not current
 *            against the indexes pin and vice versa) +
 *            the glue's source shape (verify-before-unpack,
 *            raw copyEntry, marker last, journalled
 *            refusal, exactly two call sites in NovaLinux
 *            + the umbrella pass's third in NovaSelfHeal;
 *            the KB leg absent on this base, its slot
 *            named). The glue takes an Android Context —
 *            pinned at source shape here, proven on
 *            device, never faked on host (vc125 mould).
 *  wiring  — the prompt pins of design §5: the
 *            NovaContext block present immediately after
 *            the source block, the LOCAL_SCOPE twin, the
 *            phone-core Area 7 sentence — verbatim
 *            substring pins.
 *  fixset  — the fallback-audit fix set's legs: the
 *            umbrella pass (present in NovaSelfHeal, leg
 *            order payload -> source -> [vc136 KB slot]
 *            -> indexes -> blueprint re-register; called
 *            from proceedSignedIn's activity right after
 *            preUpdateGuard; the source leg also standing
 *            before its witness in runDeviceChecks), the
 *            setup-failure seam's truth table (#10), the
 *            ERNIE provenance migration drives (#13), the
 *            Plaid relogin seam's truth table (#12), the
 *            source-shape pins for #6 (the specialist
 *            caller's serving note), #7a/#7b (the router
 *            gate on the sync + image legs), #8 (restore
 *            chooses verified snapshots only), #9 (an
 *            unparseable snapshot body refuses whole),
 *            #14 (reregisterAll stands), the source-
 *            witness wording split, and the Termux purge's
 *            fixture half (no com.termux in NovaFirstRun;
 *            rerootCwd's new behaviour driven pure).
 *  budget  — bundle raw <= 1 MB (design §8); per-shelf
 *            counts/bytes printed for the fence; the
 *            41-document census of this base.
 *  namescan+gates — the name-rule scan (D3 shape:
 *            functional muse-* identifiers exempt, the
 *            cargo never edited) over tree/indexes + the
 *            new shipped document: zero hits; the bundle
 *            re-checked against the G4 signer shapes and
 *            the G1 headline detectors (the generator is
 *            the gate of record; this leg re-proves the
 *            bundle the fixture inspects).
 *  apk     — the shipped bundle inside the staged APK
 *            hashes to the pin.
 *
 * Usage: Vc137IndexesFixture [tmpDir] [treeRoot] [apkPath]
 */
object Vc137IndexesFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, ok: Boolean, detail: Any? = "") {
        checks++
        if (ok) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    private val SHELVES = listOf(
        "aiml-failure-index", "android-failure-index",
        "bugsinpy-index", "cs-failure-index",
        "databases-failure-index", "embedded-failure-index",
        "ios-failure-index", "networking-failure-index",
        "nova-work-index", "security-failure-index",
        "web-failure-index"
    )
    private val SHELF_COUNTS = mapOf(
        "aiml-failure-index" to 11, "android-failure-index" to 11,
        "bugsinpy-index" to 19, "cs-failure-index" to 11,
        "databases-failure-index" to 11,
        "embedded-failure-index" to 11, "ios-failure-index" to 10,
        "networking-failure-index" to 11, "nova-work-index" to 68,
        "security-failure-index" to 11, "web-failure-index" to 11
    )

    private fun sha256Hex(bytes: ByteArray): String {
        val d = MessageDigest.getInstance("SHA-256").digest(bytes)
        return d.joinToString("") { "%02x".format(it) }
    }

    private fun loadBundle(tree: File): Map<String, ByteArray>? {
        val bundleFile = File(tree, "build-out/build/nova-indexes.zip")
        check("shape.bundle-built", bundleFile.isFile, bundleFile.path)
        if (!bundleFile.isFile) return null
        val members = LinkedHashMap<String, ByteArray>()
        ZipFile(bundleFile).use { z ->
            for (e in z.entries()) {
                members[e.name] = z.getInputStream(e).readBytes()
            }
        }
        return members
    }

    // ---------- shape ----------

    private fun shapeSection(
        tree: File, members: Map<String, ByteArray>
    ): Set<String> {
        val bundleFile = File(tree, "build-out/build/nova-indexes.zip")
        val bundleBytes = bundleFile.readBytes()
        check(
            "shape.bundle-sha==pin (the shipped bundle hashes to NovaIndexesPin)",
            sha256Hex(bundleBytes) == NovaIndexesPin.SHA256,
            sha256Hex(bundleBytes)
        )
        check(
            "shape.pin-delegation (NovaLinuxCore.INDEXES_SHA256 IS the generated pin)",
            NovaLinuxCore.INDEXES_SHA256 == NovaIndexesPin.SHA256
        )
        // The expected verbatim set, from the tree itself.
        val verbatimNames = sortedSetOf<String>()
        for (shelf in SHELVES) {
            val dir = File(tree, "indexes/$shelf")
            val files = dir.listFiles()?.filter { it.isFile }
                ?.map { it.name }?.sorted() ?: emptyList()
            check(
                "shape.shelf-count $shelf (the set of record)",
                files.size == SHELF_COUNTS[shelf],
                "${files.size} != ${SHELF_COUNTS[shelf]}"
            )
            for (f in files) verbatimNames.add("indexes/$shelf/$f")
        }
        check("shape.verbatim-total (185 files)", verbatimNames.size == 185,
            verbatimNames.size)
        val expected = verbatimNames +
            setOf("indexes/INDEX.md", "indexes/MANIFEST.json")
        check(
            "shape.member-set (187 = 185 verbatim + master INDEX + MANIFEST)",
            members.keys == expected,
            "extra=${members.keys - expected} missing=${expected - members.keys}"
        )
        // MANIFEST recomputed.
        val manifest = try {
            JSONObject(String(members["indexes/MANIFEST.json"]!!, Charsets.UTF_8))
        } catch (e: Exception) {
            check("shape.manifest-parses", false, e.message)
            return verbatimNames
        }
        check(
            "shape.manifest-total",
            manifest.optInt("files_total", -1) == 185,
            manifest.optInt("files_total", -1)
        )
        val shelvesObj = manifest.optJSONObject("shelves")
        var shelvesOk = shelvesObj != null
        if (shelvesObj != null) {
            for (shelf in SHELVES) {
                val so = shelvesObj.optJSONObject(shelf)
                val wantFiles = SHELF_COUNTS[shelf]
                val wantBytes = verbatimNames
                    .filter { it.startsWith("indexes/$shelf/") }
                    .sumOf { members[it]!!.size }
                if (so == null || so.optInt("files", -1) != wantFiles ||
                    so.optInt("raw_bytes", -1) != wantBytes
                ) shelvesOk = false
            }
        }
        check("shape.manifest-shelves (counts + raw bytes per shelf)", shelvesOk)
        check(
            "shape.manifest-raw-total",
            manifest.optInt("raw_total", -1) ==
                verbatimNames.sumOf { members[it]!!.size },
            manifest.optInt("raw_total", -1)
        )
        val table = manifest.optJSONObject("sha256")
        var tableOk = table != null
        if (table != null) {
            for (name in verbatimNames) {
                if (table.optString(name, "") != sha256Hex(members[name]!!)) {
                    tableOk = false
                }
            }
        }
        check("shape.manifest-sha-table (every verbatim member)", tableOk)
        val contentHash = MessageDigest.getInstance("SHA-256")
        for (name in verbatimNames.sorted()) contentHash.update(members[name]!!)
        check(
            "shape.manifest-content-sha (verbatim bytes in sorted-path order)",
            manifest.optString("content_sha256", "") ==
                contentHash.digest().joinToString("") { "%02x".format(it) }
        )
        val manifestXml = File(tree, "project/AndroidManifest.xml")
            .readText(Charsets.UTF_8)
        val vcInManifest = Regex("versionCode=\"(\\d+)\"")
            .find(manifestXml)?.groupValues?.get(1)?.toIntOrNull()
        check(
            "shape.pin-version==manifest==MANIFEST",
            vcInManifest != null &&
                vcInManifest == NovaIndexesPin.VERSION_CODE &&
                manifest.optInt("versionCode", -1) == NovaIndexesPin.VERSION_CODE,
            "manifest=$vcInManifest pin=${NovaIndexesPin.VERSION_CODE}"
        )
        // The generated master index names all eleven shelves.
        val master = String(members["indexes/INDEX.md"]!!, Charsets.UTF_8)
        check(
            "shape.master-index (names all eleven shelves + the scan rule)",
            SHELVES.all { master.contains(it) } &&
                master.contains("scanned, never") &&
                master.contains("grep the shelf's INDEX.md"),
            ""
        )
        return verbatimNames
    }

    // ---------- bytes: the two-hop byte-diff ----------

    private fun bytesSection(
        tree: File,
        members: Map<String, ByteArray>,
        verbatimNames: Set<String>
    ) {
        // Hop 1: tree files against the table the fence
        // recorded from the files/ originals.
        val tableFile = File(tree.parentFile, "INDEXES-SHA256-TABLE-FREEZE.txt")
        check(
            "bytes.table-present (the fence's table from the originals)",
            tableFile.isFile, tableFile.path
        )
        if (tableFile.isFile) {
            val table = HashMap<String, String>()
            for (line in tableFile.readLines(Charsets.UTF_8)) {
                if (line.isBlank()) continue
                val cut = line.indexOf("  ")
                if (cut > 0) {
                    table[line.substring(cut).trim()] = line.substring(0, cut)
                }
            }
            check("bytes.table-total (185 originals)", table.size == 185,
                table.size)
            val badHop1 = verbatimNames.filter { name ->
                val rel = name.removePrefix("indexes/")
                val f = File(tree, name)
                !f.isFile || table[rel] != sha256Hex(f.readBytes())
            }
            check(
                "bytes.hop1 (tree copy == files/ original, all 185)",
                badHop1.isEmpty(), badHop1
            )
        }
        // Hop 2: bundle members against the tree files.
        val badHop2 = verbatimNames.filter { name ->
            val f = File(tree, name)
            !f.isFile || members[name]?.contentEquals(f.readBytes()) != true
        }
        check(
            "bytes.hop2 (bundle member == tree file, all 185)",
            badHop2.isEmpty(), badHop2
        )
        // Honest-marker pins (belt on the braces).
        fun memberText(name: String): String =
            String(members[name]!!, Charsets.UTF_8)
        check(
            "bytes.marker-bugsinpy (the per-entry dataset marker stands)",
            memberText("indexes/bugsinpy-index/pandas.md")
                .contains("not in the dataset metadata")
        )
        val disagreements = memberText("indexes/nova-work-index/disagreements.md")
        check(
            "bytes.marker-disagreements (exactly 27 headings, unresolved)",
            disagreements.split("\n").count { it.startsWith("## ") } == 27,
            disagreements.split("\n").count { it.startsWith("## ") }
        )
        val vc101Lines = memberText("indexes/nova-work-index/vc101.md")
            .split("\n")
        check(
            "bytes.marker-model-id (vc101.md's functional id line intact)",
            vc101Lines.size > 2 && vc101Lines[2].contains("meta/muse-ember") &&
                vc101Lines[2].contains("meta/muse-spark-1.3"),
            vc101Lines.getOrNull(2)
        )
        check(
            "bytes.marker-no-use-it (the Android index's line intact)",
            memberText("indexes/android-failure-index/INDEX.md")
                .contains("No phone-side source earned USE IT")
        )
        check(
            "bytes.marker-501 (the BugsInPy reconciliation line intact)",
            memberText("indexes/bugsinpy-index/INDEX.md")
                .contains("501 bug records across 17 projects")
        )
    }

    // ---------- scan: one find per shelf, by the road ----------

    private fun scanSection(
        tmpDir: File, members: Map<String, ByteArray>
    ) {
        val root = File(tmpDir, "shape")
        for ((name, bytes) in members) {
            val out = File(root, name)
            out.parentFile?.mkdirs()
            out.writeBytes(bytes)
        }
        fun shelfIndex(shelf: String): List<String> =
            File(root, "indexes/$shelf/INDEX.md")
                .readText(Charsets.UTF_8).split("\n")
        fun grep(lines: List<String>, token: String): List<String> =
            lines.filter { it.contains(token) }

        // (a) BugsInPy: index line for pandas #1; slice the
        // entry at its ## heading; the Fix touches line
        // quotes verbatim.
        val aHits = grep(shelfIndex("bugsinpy-index"), "test_not_string")
        check(
            "scan.bugsinpy-index (test_not_string -> the pandas #1 line)",
            aHits.any { it.contains("pandas #1") }, aHits
        )
        val pandas = File(root, "indexes/bugsinpy-index/pandas.md")
            .readText(Charsets.UTF_8).split("\n")
        val start = pandas.indexOfFirst { it.trim() == "## pandas-1" }
        check("scan.bugsinpy-heading (## pandas-1 present)", start >= 0)
        if (start >= 0) {
            val slice = ArrayList<String>()
            for (i in start + 1 until pandas.size) {
                if (pandas[i].startsWith("## ")) break
                slice.add(pandas[i])
            }
            val sliceText = slice.joinToString("\n")
            check(
                "scan.bugsinpy-slice (the entry, and only the entry)",
                sliceText.contains("pandas/core/dtypes/common.py") &&
                    sliceText.contains("test_not_string") &&
                    !sliceText.contains("## pandas-2"),
                sliceText.take(120)
            )
        }
        // (b) Nova-work: the vc133 line; the entry's
        // heading quotes verbatim.
        val bHits = grep(shelfIndex("nova-work-index"), "vc133")
        check(
            "scan.work-index (vc133 -> its build line + pointer)",
            bHits.any { it.contains("vc133") && it.contains("vc133.md") },
            bHits
        )
        val vc133 = File(root, "indexes/nova-work-index/vc133.md")
            .readText(Charsets.UTF_8)
        check(
            "scan.work-entry (vc133.md's heading, verbatim)",
            vc133.lineSequence().firstOrNull() ==
                "# vc133 / code 120 — the auto-update fix + the soul document (frozen 2026-11-20)",
            vc133.lineSequence().firstOrNull()
        )
        // (c) Android: MobileDev-Bench's line carries its
        // verdict; the entry carries a Verdict section.
        val cHits = grep(shelfIndex("android-failure-index"), "MobileDev-Bench")
        check(
            "scan.android-index (MobileDev-Bench -> TAKE THE KNOW)",
            cHits.any { it.contains("TAKE THE KNOW") }, cHits
        )
        val mdb = File(root, "indexes/android-failure-index/mobiledev-bench.md")
            .readText(Charsets.UTF_8)
        check(
            "scan.android-entry (verdict section present)",
            mdb.contains("## Verdict") &&
                mdb.substringAfter("## Verdict").contains("TAKE THE KNOW")
        )
        // (d) CS: QuixBugs' line carries USE IT; the
        // entry's verdict quotes verbatim.
        val dHits = grep(shelfIndex("cs-failure-index"), "QuixBugs")
        check(
            "scan.cs-index (QuixBugs -> USE IT)",
            dHits.any { it.contains("USE IT") }, dHits
        )
        val quix = File(root, "indexes/cs-failure-index/quixbugs.md")
            .readText(Charsets.UTF_8)
        check(
            "scan.cs-entry (the verdict, verbatim)",
            quix.contains("## Verdict") &&
                quix.substringAfter("## Verdict").contains("**USE IT**")
        )
        // (e)-(k) The freeze's seven added shelves, same
        // road: the shelf index's line for the named source
        // carries (or points at) its verdict; the entry's
        // own verdict line quotes verbatim. Entry verdict
        // lines on these shelves stand in the bullet form
        // "- **Verdict: ...**" (web keeps a ## Verdict
        // section) — pinned as they stand, never normalised.
        val eHits = grep(shelfIndex("aiml-failure-index"), "AIFaultBench")
        check(
            "scan.aiml-index (AIFaultBench -> TAKE THE KNOW)",
            eHits.any { it.contains("TAKE THE KNOW") }, eHits
        )
        check(
            "scan.aiml-entry (the verdict, verbatim)",
            File(root, "indexes/aiml-failure-index/aifaultbench.md")
                .readText(Charsets.UTF_8)
                .contains("**Verdict:** **TAKE THE KNOW**")
        )
        val fHits = grep(shelfIndex("databases-failure-index"), "SQLancer")
        check(
            "scan.databases-index (SQLancer -> TAKE THE KNOW)",
            fHits.any { it.contains("TAKE THE KNOW") }, fHits
        )
        check(
            "scan.databases-entry (the verdict, verbatim)",
            File(root, "indexes/databases-failure-index/sqlancer-impact.md")
                .readText(Charsets.UTF_8)
                .contains("**Verdict: TAKE THE KNOW**")
        )
        val gHits = grep(shelfIndex("embedded-failure-index"), "IoTPwnBench")
        check(
            "scan.embedded-index (IoTPwnBench -> TAKE THE KNOW)",
            gHits.any { it.contains("TAKE THE KNOW") }, gHits
        )
        check(
            "scan.embedded-entry (the verdict, verbatim)",
            File(root, "indexes/embedded-failure-index/iotpwnbench.md")
                .readText(Charsets.UTF_8)
                .contains("**Verdict: TAKE THE KNOW**")
        )
        val hHits = grep(shelfIndex("ios-failure-index"), "SWE-rebench V2")
        check(
            "scan.ios-index (SWE-rebench V2 -> TAKE THE KNOW)",
            hHits.any { it.contains("TAKE THE KNOW") }, hHits
        )
        check(
            "scan.ios-entry (the verdict, verbatim)",
            File(root, "indexes/ios-failure-index/swe-rebench-v2.md")
                .readText(Charsets.UTF_8)
                .contains("**Verdict: TAKE THE KNOW**")
        )
        val iHits = grep(shelfIndex("networking-failure-index"), "SWE-Bench 5G")
        check(
            "scan.networking-index (SWE-Bench 5G -> its line + entry pointer)",
            iHits.any { it.contains("210 validated") } &&
                shelfIndex("networking-failure-index")
                    .any { it.contains("swe-bench-5g.md") },
            iHits
        )
        check(
            "scan.networking-entry (the verdict, verbatim)",
            File(root, "indexes/networking-failure-index/swe-bench-5g.md")
                .readText(Charsets.UTF_8)
                .contains("**Verdict: TAKE THE KNOW**")
        )
        val jHits = grep(shelfIndex("security-failure-index"), "Vul4J")
        check(
            "scan.security-index (Vul4J -> USE IT, the shelf's one)",
            jHits.any { it.contains("USE IT") }, jHits
        )
        check(
            "scan.security-entry (the verdict, verbatim)",
            File(root, "indexes/security-failure-index/vul4j.md")
                .readText(Charsets.UTF_8)
                .contains("**Verdict: USE IT**")
        )
        val kHits = grep(shelfIndex("web-failure-index"), "BugsJS")
        check(
            "scan.web-index (BugsJS -> TAKE THE KNOW)",
            kHits.any { it.contains("TAKE THE KNOW") }, kHits
        )
        val bugsjs = File(root, "indexes/web-failure-index/bugsjs.md")
            .readText(Charsets.UTF_8)
        check(
            "scan.web-entry (the verdict, verbatim)",
            bugsjs.contains("## Verdict") &&
                bugsjs.substringAfter("## Verdict").contains("**TAKE THE KNOW**")
        )
    }

    // ---------- miss + fail-soft pins ----------

    private fun missSection(tree: File, tmpDir: File) {
        val nonsense = "zzzqqq-blorp-nonexistent-9876"
        val anyHit = SHELVES.any { shelf ->
            val idx = File(tmpDir, "shape/indexes/$shelf/INDEX.md")
            idx.isFile && idx.readText(Charsets.UTF_8).contains(nonsense)
        }
        check("miss.nonsense-no-hit (fail-soft: no entry, no citation)", !anyHit)

        val src = File(tree, "project/src/com/nova/agent")
        val ctx = File(src, "NovaContext.kt").readText(Charsets.UTF_8)
        val blockStart = ctx.indexOf("Your reference indexes (never break this)")
        check("miss.context-block-present", blockStart >= 0)
        if (blockStart >= 0) {
            val block = ctx.substring(
                blockStart,
                minOf(blockStart + 4000, ctx.length)
            )
            // The Amendment 5 silence redraw, both halves:
            // an ordinary miss is quiet; a failed library
            // setup is announced. (The Phase 2 pin forbade
            // the word "announce" anywhere in the block —
            // superseded by the redraw, which REQUIRES it
            // for the setup case; recorded in the header.)
            check(
                "miss.redrawn (miss quiet, failed setup announced — both halves)",
                block.contains(
                    "An ordinary lookup that finds nothing is nothing" +
                        " — no notice, no announcement"
                ) &&
                    block.contains(
                        "a library of yours that failed to set up or unpack" +
                            " is never silent: that failure is announced," +
                            " in plain words, until it is fixed"
                    ),
                ""
            )
        }
        // vc212 (RP-212-9): the miss.local-twin leg retires with the
        // local seat — LOCAL_SCOPE is deleted whole; the redraw's
        // standing forms are the context + phone-core legs around it.
        val core = File(tree, "project/assets/phone-core.txt")
            .readText(Charsets.UTF_8)
        check(
            "miss.phone-core (Area 7 carries the redraw)",
            core.contains(
                "A lookup that finds nothing is nothing and stays quiet"
            ) &&
                core.contains(
                    "a library of hers that failed to set up or unpack" +
                        " is announced in plain words until it is fixed"
                )
        )
    }

    // ---------- wiring ----------

    private fun wiringSection(tree: File) {
        val src = File(tree, "project/src/com/nova/agent")
        val ctx = File(src, "NovaContext.kt").readText(Charsets.UTF_8)
        check(
            "wiring.context-block (the standing shelves rule rides assemblePrompt)",
            ctx.contains("Your reference indexes (never break this)") &&
                ctx.contains(
                    "you carry eleven verified reference indexes" +
                        " in your Linux at files/linux/indexes"
                ) &&
                ctx.contains("the BugsInPy index of real Python bugs") &&
                ctx.contains("your own work index") &&
                ctx.contains("Never describe an index record you have not read"),
            ""
        )
        check(
            "wiring.context-placement (after the source block, before machinery)",
            ctx.indexOf("Your reference indexes (never break this)") >
                ctx.indexOf("Your own source (never break this)") &&
                ctx.indexOf("Your reference indexes (never break this)") <
                ctx.indexOf("Your own machinery (never break this)"),
            ""
        )
        // vc212 (RP-212-9): the wiring.local-twin leg retires with
        // the local seat — LOCAL_SCOPE is deleted whole; the shelves'
        // standing forms are the context + phone-core legs around it.
        val core = File(tree, "project/assets/phone-core.txt")
            .readText(Charsets.UTF_8)
        check(
            "wiring.phone-core-sentence (Area 7 names the shelves + the road)",
            core.contains(
                "carries eleven verified reference indexes" +
                    " at files/linux/indexes"
            ) &&
                core.contains("the BugsInPy index of real Python bugs") &&
                core.contains("each shelf with its own index of records"),
            ""
        )
        check(
            "wiring.phone-core-placement (the sentence stands after the source sentence)",
            core.indexOf("carries eleven verified reference indexes") >
                core.indexOf("She carries her complete app source inside her Linux"),
            ""
        )
    }

    // ---------- extraction: pure seams + the glue's shape ----------

    private fun extractSection(tree: File) {
        val accept = listOf(
            "indexes/INDEX.md", "indexes/MANIFEST.json",
            "indexes/bugsinpy-index/INDEX.md",
            "indexes/nova-work-index/vc133.md",
            "indexes/cs-failure-index/quixbugs.md",
            "indexes/security-failure-index/vul4j.md",
            "indexes/ios-failure-index/INDEX.md"
        )
        for (p in accept) {
            check("extract.accept $p", NovaLinuxCore.isSafeIndexesPath(p))
        }
        val refuse = listOf(
            "" to "empty",
            "indexes" to "the bare prefix",
            "indexes/" to "the bare prefix with slash",
            "indexes/../kb/python.jsonl" to "climbs out with ..",
            "indexes/./bugsinpy-index/INDEX.md" to "a . segment",
            "indexes//bugsinpy-index/INDEX.md" to "an empty segment",
            "/indexes/bugsinpy-index/INDEX.md" to "absolute",
            "indexes\\bugsinpy-index\\INDEX.md" to "backslash separators",
            "kb/python.jsonl" to "another library's prefix, not the indexes prefix",
            "source/INDEX.md" to "the source library's prefix, not the indexes prefix",
            "INDEXES/bugsinpy-index/INDEX.md" to "the prefix is case-exact",
            "home/notes.txt" to "her home, not the indexes prefix"
        )
        for ((p, why) in refuse) {
            check(
                "extract.refuse ($why) $p",
                !NovaLinuxCore.isSafeIndexesPath(p)
            )
        }

        val vc = NovaIndexesPin.VERSION_CODE
        val sha = NovaIndexesPin.SHA256
        val otherSha = sha256Hex("some other bundle".toByteArray(Charsets.UTF_8))
        val text = NovaLinuxCore.indexesMarkerText(vc, sha)
        check(
            "extract.marker-grammar (<versionCode>:<sha256>:)",
            text == "$vc:$sha:", text
        )
        check(
            "extract.marker-round-trip",
            NovaLinuxCore.indexesMarkerCurrent(text, vc, sha) &&
                NovaLinuxCore.indexesMarkerCurrent(text + "\n", vc, sha)
        )
        check(
            "extract.marker-stale+future-refused",
            !NovaLinuxCore.indexesMarkerCurrent(
                NovaLinuxCore.indexesMarkerText(vc - 1, sha), vc, sha
            ) && !NovaLinuxCore.indexesMarkerCurrent(
                NovaLinuxCore.indexesMarkerText(vc + 1, sha), vc, sha
            )
        )
        check(
            "extract.marker-sha-mismatch-refused",
            !NovaLinuxCore.indexesMarkerCurrent(
                NovaLinuxCore.indexesMarkerText(vc, otherSha), vc, sha
            )
        )
        check(
            "extract.marker-absent-garbage-refused",
            !NovaLinuxCore.indexesMarkerCurrent(null, vc, sha) &&
                !NovaLinuxCore.indexesMarkerCurrent("", vc, sha) &&
                !NovaLinuxCore.indexesMarkerCurrent("not a marker", vc, sha) &&
                !NovaLinuxCore.indexesMarkerCurrent("$vc:$sha", vc, sha)
        )
        check(
            "extract.source-marker-not-indexes-currency (each leg's pin is its own)",
            NovaLinuxCore.SOURCE_SHA256 != NovaIndexesPin.SHA256 &&
                !NovaLinuxCore.indexesMarkerCurrent(
                    NovaLinuxCore.sourceMarkerText(
                        vc, NovaLinuxCore.SOURCE_SHA256
                    ),
                    vc, sha
                ) &&
                !NovaLinuxCore.sourceMarkerCurrent(
                    text, vc, NovaLinuxCore.SOURCE_SHA256
                )
        )
        check(
            "extract.payload-grammar-not-indexes-currency",
            !NovaLinuxCore.indexesMarkerCurrent(
                "${NovaLinuxCore.PAYLOAD_VERSION}:${NovaLinuxCore.PAYLOAD_SHA256}:0:0:0",
                vc, sha
            )
        )
        check(
            "extract.pin-shape (the generated pin carries a full SHA-256)",
            NovaIndexesPin.SHA256.matches(Regex("[0-9a-f]{64}")),
            NovaIndexesPin.SHA256
        )
        check(
            "extract.names (design §2)",
            NovaLinuxCore.INDEXES_ASSET == "nova-indexes.zip" &&
                NovaLinuxCore.INDEXES_MARKER_NAME == ".indexes-marker" &&
                NovaLinuxCore.INDEXES_NAME == "indexes",
            "${NovaLinuxCore.INDEXES_ASSET} / ${NovaLinuxCore.INDEXES_MARKER_NAME}"
        )

        val linuxSrc = File(tree, "project/src/com/nova/agent/NovaLinux.kt")
            .readText(Charsets.UTF_8)
        val legStart = linuxSrc.indexOf("fun ensureIndexesInstalled")
        check(
            "extract.leg-exists (NovaLinux.ensureIndexesInstalled)",
            legStart >= 0
        )
        if (legStart >= 0) {
            val legEnd = linuxSrc.indexOf("\n    private fun chmodTree", legStart)
                .let { if (it < 0) linuxSrc.length else it }
            val leg = linuxSrc.substring(legStart, legEnd)
            check(
                "extract.leg-verifies-before-unpacking",
                leg.indexOf("INDEXES_SHA256") >= 0 &&
                    leg.indexOf("INDEXES_SHA256") < leg.indexOf("copyEntry"),
                "sha check must precede extraction"
            )
            check(
                "extract.leg-writes-raw (entries ride copyEntry, never the adapting writeEntry)",
                leg.contains("copyEntry") && !leg.contains("writeEntry"),
                ""
            )
            check(
                "extract.leg-prefix-rule",
                leg.contains("isSafeIndexesPath"), ""
            )
            check(
                "extract.leg-marker-last",
                leg.indexOf("INDEXES_MARKER_NAME") > leg.indexOf("copyEntry"),
                "marker write must follow extraction"
            )
            check(
                "extract.leg-witnessed-not-fatal (a failed leg journals; setup is never thrown away)",
                leg.contains("NovaJournal") && leg.contains("lastIndexesError"),
                ""
            )
            val callSites = Regex("ensureIndexesInstalled\\(ctx\\)")
                .findAll(linuxSrc).count()
            check(
                "extract.call-sites (the leg rides the job submit + the setup flow)",
                callSites == 2, callSites
            )
            // The umbrella pass is the leg's third caller,
            // in NovaSelfHeal (the fixset section pins the
            // pass whole).
            val healSrc = File(tree, "project/src/com/nova/agent/NovaSelfHeal.kt")
                .readText(Charsets.UTF_8)
            val umbrellaSites = Regex("ensureIndexesInstalled\\(ctx\\)")
                .findAll(healSrc).count()
            check(
                "extract.umbrella-call-site (the pass runs the indexes leg)",
                umbrellaSites == 1, umbrellaSites
            )
            // Composition pin: the coding-database (KB) leg
            // does NOT exist on this base — it is vc136's
            // own freeze; its umbrella slot stands named in
            // NovaSelfHeal for that freeze to fill.
            // BUILD 65 RE-PIN (2026-11-23, pre-freeze): vc136
            // LANDS at this freeze — the leg exists, the
            // umbrella calls it in the named seat, and the pin
            // inverts to the landed form (the KB bundle's own
            // sha lives in the generated NovaKbPin, not a
            // KB_SHA256 literal in NovaLinux).
            check(
                "extract.kb-leg-landed (build 65: vc136's KB leg stands in NovaLinux and the umbrella calls it in its seat)",
                linuxSrc.contains("fun ensureKbInstalled") &&
                    healSrc.contains("NovaLinux.ensureKbInstalled(ctx)"),
                ""
            )
        }
    }

    // ---------- the fix set (fallback audit, Amendment 4) ----------

    private fun fixsetSection(tree: File) {
        val src = File(tree, "project/src/com/nova/agent")
        fun text(name: String): String =
            File(src, name).readText(Charsets.UTF_8)
        val heal = text("NovaSelfHeal.kt")
        val brains = text("NovaBrains.kt")
        val chat = text("NovaChat.kt")

        // The umbrella pass (audit §U + #1/#2/#14): present,
        // legs in order, the KB slot named between the
        // builder kit leg and the indexes leg.
        // vc140 FREEZE RE-PIN (2026-11-21, pre-freeze, reason
        // at the pin): the order pin moves to source ->
        // payload -> builder kit -> [KB slot] -> indexes ->
        // blueprint — vc140's §12.3 reorder (owner order
        // 2026-11-21 09:33 EST: her source lands first in
        // the pass; the builder kit leg joins the pass
        // after the payload). Chartered as vc140 fence
        // item 8; the same order is pinned independently
        // by Vc140BuilderSetupFixture leg 10.
        val uStart = heal.indexOf("fun runUmbrellaInstallPass")
        check("fixset.umbrella-exists", uStart >= 0)
        if (uStart >= 0) {
            val u = heal.substring(uStart, minOf(uStart + 6000, heal.length))
            val iSource = u.indexOf("NovaLinux.ensureSourceInstalled(ctx)")
            val iPayload = u.indexOf("NovaLinux.ensureInstalled(ctx)")
            val iKit = u.indexOf("NovaLinux.ensureBuilderSetup(ctx)")
            // BUILD 65 RE-PIN (as above): the slot is filled —
            // the order leg reads the landed call in the slot's
            // seat, between the builder kit and the indexes.
            val iSlot = u.indexOf("NovaLinux.ensureKbInstalled(ctx)")
            val iIndexes = u.indexOf("NovaLinux.ensureIndexesInstalled(ctx)")
            val iBlueprint = u.indexOf("NovaBlueprintReceiver.reregisterAll(ctx)")
            check(
                "fixset.umbrella-order (source -> payload -> builder kit -> KB leg (build 65: landed in the slot) -> indexes -> blueprint)",
                iSource >= 0 && iPayload > iSource && iKit > iPayload &&
                    iSlot > iKit && iIndexes > iSlot && iBlueprint > iIndexes,
                "s=$iSource p=$iPayload kit=$iKit slot=$iSlot i=$iIndexes b=$iBlueprint"
            )
        }
        // Called from the signed-in path right after the
        // pre-update guard, on a background thread.
        val activity = text("NovaMainActivity.kt")
        check(
            "fixset.umbrella-call-site (proceedSignedIn, after preUpdateGuard)",
            activity.indexOf("runUmbrellaInstallPass") >
                activity.indexOf("preUpdateGuard") &&
                activity.contains("Thread { NovaSelfHeal.runUmbrellaInstallPass"),
            ""
        )
        // The source leg also stands before its witness in
        // the device checks (the notice flood's trigger fix).
        check(
            "fixset.source-leg-in-checks (runDeviceChecks installs before it witnesses)",
            heal.contains("appCtx?.let { NovaLinux.ensureSourceInstalled(it) }"),
            ""
        )
        // The witness wording split: a library never
        // extracted says exactly that, in its own words.
        check(
            "fixset.witness-split (no-index-on-disk wording stands)",
            heal.contains(
                "no source index on disk — her source library" +
                    " has not been extracted on this phone"
            ),
            ""
        )

        // #10: the setup-failure seam's truth table.
        fun status(running: Boolean, exit: Int?): NovaLinuxCore.StatusFile =
            NovaLinuxCore.StatusFile(
                running, 1_000L, exit, "nova.apk", "DONE"
            )
        check(
            "fixset.10-stands (DONE + exit!=0, nothing newer)",
            NovaLinuxCore.setupFailureStands(status(false, 1), 2_000L, 0L, 0L)
        )
        check(
            "fixset.10-marker-supersedes (a newer payload marker heals the record)",
            !NovaLinuxCore.setupFailureStands(status(false, 1), 2_000L, 3_000L, 0L)
        )
        check(
            "fixset.10-probe-supersedes (a newer healthy probe heals the record)",
            !NovaLinuxCore.setupFailureStands(status(false, 1), 2_000L, 0L, 3_000L)
        )
        check(
            "fixset.10-clean-exit-never-stands",
            !NovaLinuxCore.setupFailureStands(status(false, 0), 2_000L, 0L, 0L)
        )
        check(
            "fixset.10-running-and-absent-never-stand",
            !NovaLinuxCore.setupFailureStands(status(true, null), 2_000L, 0L, 0L) &&
                !NovaLinuxCore.setupFailureStands(null, 2_000L, 0L, 0L) &&
                !NovaLinuxCore.setupFailureStands(status(false, null), 2_000L, 0L, 0L)
        )

        // #13: the ERNIE provenance migration, driven.
        val upgrade = JSONObject().put("provider", "openrouter")
        check(
            "fixset.13-upgrade (inherited openrouter start -> the router, seeded)",
            NovaBrains.migrateInheritedProviderStart(upgrade) &&
                upgrade.optString("provider") == "nova-router" &&
                upgrade.optString("providerProvenance") == "seed" &&
                !NovaBrains.migrateInheritedProviderStart(upgrade),
            upgrade.toString()
        )
        val owned = JSONObject()
            .put("provider", "openrouter").put("providerProvenance", "owner")
        check(
            "fixset.13-owner-untouched (an owner's own pick is never migrated)",
            !NovaBrains.migrateInheritedProviderStart(owned) &&
                owned.optString("provider") == "openrouter",
            owned.toString()
        )
        val seeded = JSONObject()
            .put("provider", "nova-router").put("providerProvenance", "seed")
        check(
            "fixset.13-seed-untouched",
            !NovaBrains.migrateInheritedProviderStart(seeded)
        )
        val routerNoProv = JSONObject().put("provider", "nova-router")
        check(
            "fixset.13-router-restamped (already the router: provenance stamped)",
            NovaBrains.migrateInheritedProviderStart(routerNoProv) &&
                routerNoProv.optString("providerProvenance") == "seed"
        )

        // #12: the Plaid relogin classifier's truth table.
        check(
            "fixset.12-http (401 / 403 name a dead Item token)",
            NovaSettingsPlaid.itemLoginRequired(401, "") &&
                NovaSettingsPlaid.itemLoginRequired(403, "")
        )
        check(
            "fixset.12-codes (the two error codes name it)",
            NovaSettingsPlaid.itemLoginRequired(
                400, "{\"error_code\":\"ITEM_LOGIN_REQUIRED\"}"
            ) &&
                NovaSettingsPlaid.itemLoginRequired(
                    400, "{\"error_code\":\"INVALID_ACCESS_TOKEN\"}"
                )
        )
        check(
            "fixset.12-other-failures-do-not",
            !NovaSettingsPlaid.itemLoginRequired(
                400, "{\"error_code\":\"RATE_LIMIT_EXCEEDED\"}"
            ) &&
                !NovaSettingsPlaid.itemLoginRequired(500, "") &&
                !NovaSettingsPlaid.itemLoginRequired(200, "")
        )

        // #6: the specialist caller records the serving
        // note beside the flag (the fallback leg is the
        // other, older site — exactly two in NovaChat).
        // vc212 (RP-212-10): the fixset.6-specialist-note leg retires
        // with the local brain — noteServingLocal and both
        // local-answer sites it counted are deleted whole.
        // #7a: the router sync leg refuses when the router
        // cannot run.
        val srs = brains.indexOf("fun sendRouterSync")
        check(
            "fixset.7a-router-sync-gated",
            srs >= 0 && brains.substring(
                srs, minOf(srs + 2000, brains.length)
            ).contains("routerCanRun()"),
            ""
        )
        // #7b: the image leg carries the same gate, with
        // the fixture seam the only exemption.
        check(
            "fixset.7b-image-gated",
            text("NovaImage.kt").contains(
                "imageKeyOverride == null && !NovaBrains.routerCanRun()"
            ),
            ""
        )
        // #8: the newest-good walk chooses verified
        // snapshots only.
        val ngs = heal.indexOf("fun newestGoodSnapshot")
        check(
            "fixset.8-verified-only (newestGoodSnapshot routes through snapshotVerifies)",
            ngs >= 0 && heal.substring(
                ngs, minOf(ngs + 3000, heal.length)
            ).contains("NovaRecovery.snapshotVerifies"),
            ""
        )
        // #9: an unparseable snapshot body refuses the
        // whole restore, journalled as a refusal.
        val snaps = text("NovaSnapshots.kt")
        check(
            "fixset.9-unparseable-refuses-whole",
            snaps.contains("snapshot-refused") &&
                snaps.contains("does not parse"),
            ""
        )
        // #14: the re-registration door stands public.
        check(
            "fixset.14-reregisterAll (the blueprint door stands)",
            text("NovaBlueprintReceiver.java")
                .contains("public static void reregisterAll"),
            ""
        )
        // Termux purge, fixture half: the dead-package
        // literal is gone from NovaFirstRun entire and
        // stands exactly once in production code (the
        // payload's BAKED_PREFIX datum in NovaLinux); the
        // migration's re-root behaves as rewritten.
        val firstRun = text("NovaFirstRun.kt")
        check(
            "fixset.termux-purged (no com.termux in NovaFirstRun; one datum in NovaLinux)",
            !firstRun.contains("com.termux") &&
                Regex("com\\.termux").findAll(text("NovaLinux.kt"))
                    .count() == 1,
            ""
        )
        check(
            "fixset.reroot (inside the Linux home stands; anything else re-roots)",
            NovaVc107Migration.rerootCwd(
                "/x/linux/home/proj", "/x/linux/home"
            ) == "/x/linux/home/proj" &&
                NovaVc107Migration.rerootCwd(
                    "/x/linux/home", "/x/linux/home"
                ) == "/x/linux/home" &&
                NovaVc107Migration.rerootCwd(
                    "/data/data/com.termux/files/home", "/x/linux/home"
                ) == "/x/linux/home" &&
                NovaVc107Migration.rerootCwd("", "/x/linux/home") ==
                "/x/linux/home",
            ""
        )
    }

    // ---------- budget ----------

    private fun budgetSection(
        tree: File, members: Map<String, ByteArray>
    ) {
        val rawTotal = members.values.sumOf { it.size }
        check(
            "budget.raw<=1MB (design §8)",
            rawTotal <= 1024 * 1024, "$rawTotal B"
        )
        for (shelf in SHELVES) {
            val files = members.keys.count {
                it.startsWith("indexes/$shelf/")
            }
            val bytes = members.entries
                .filter { it.key.startsWith("indexes/$shelf/") }
                .sumOf { it.value.size }
            println("INDEXES-CENSUS $shelf: $files files, $bytes B")
        }
        println(
            "INDEXES-CENSUS total: ${members.size} members, bundle raw $rawTotal B"
        )
        val docs = File(tree, "project/assets/docs")
        check(
            // vc139 RE-PIN, pre-freeze (the documents tree): the
            // census is recursive — 61 .md files; indexes.md
            // lives at quality/; the count statement lives in
            // the documentation map ("(59 documents)" = the
            // maintained set it indexes).
            // vc141 FREEZE RE-PIN, pre-freeze (2026-11-21, vc141
            // freeze charter): the census is 62 — the sweep lands
            // architecture/layers.md as a maintained document, and
            // the map's set statement now reads "(60 maintained
            // documents".
            // Unified loop re-pin (2026-11-21): the census is 61 and
            // the map's set statement reads "(59 maintained documents"
            // — the loop build replaces quality/debugging.md +
            // quality/coding-loop.md with the one
            // quality/unified-loop.md.
            // Build 58 re-pin (pre-freeze, 2026-11-23): the census
            // is 62 and the map's set statement reads "(60
            // maintained documents" — product/autonomous-reply.md
            // lands as a maintained document with this freeze's
            // autonomous-reply scope.
            // Build 61 re-pin (pre-freeze, 2026-11-23): the census
            // is 63 and the map's set statement reads "(61
            // maintained documents" — product/cli-hub.md lands
            // as a maintained document with this freeze's
            // CLI-Anything scope.
            // Build 64 re-pin (pre-freeze, 2026-11-23): the census
            // is 66 and the map's set statement reads "(64
            // maintained documents" — the Slot 64 document set
            // lands as maintained documents with this freeze's
            // concurrency scope.
            // RP-100-6 (owner's order, build 100 freeze,
            // 2026-11-29): the census is 71 and the map's set
            // statement reads "(69 maintained documents" — the
            // law book document (governing/master-law-book.md)
            // is removed from the app with the book itself.
            // RP-103S-3 (vc195 strip, owner's order 2026-11-29):
            // the documents library no longer ships at all —
            // the census is 1 (prompts/soul.md alone; the Soul
            // is one of the five things that ride). The indexes
            // bundle this fixture is named for is generated
            // from the tree's indexes/ and is untouched.
            // VC210 §A RE-PIN (RP-210-8, 2026-11-30): the
            // owner's Master Record takes its ordered Docs
            // seat (assets/docs/master-record.md) — the census
            // is 2 (the Soul + the master). The library stays
            // stripped; the indexes bundle is untouched.
            "budget.docs-census (2 documents in the tree on this base — prompts/soul.md + the Master Record, vc210 §A)",
            docs.walkTopDown().count { it.isFile && it.name.endsWith(".md") } == 2 &&
                File(docs, "prompts/soul.md").isFile && File(docs, "master-record.md").isFile,
            ""
        )
    }

    // ---------- name scan + gate re-checks ----------

    private fun nameSection(
        tree: File, members: Map<String, ByteArray>
    ) {
        val functional = Regex("muse-[a-z0-9]+([.\\-][a-z0-9]+)*")
        val token = Regex("\\bmuse\\b", RegexOption.IGNORE_CASE)
        fun hitsIn(text: String): Boolean =
            token.containsMatchIn(
                functional.replace(text, "").replace("Muse Image", "")
            )
        val targets = ArrayList<File>()
        for (shelf in SHELVES) {
            targets.addAll(
                File(tree, "indexes/$shelf").listFiles() ?: emptyArray()
            )
        }
        // vc139 RE-PIN, pre-freeze: tree branch (quality/).
        targets.add(File(tree, "project/assets/docs/quality/indexes.md"))
        val hits = targets.filter { it.isFile && hitsIn(it.readText(Charsets.UTF_8)) }
            .map { it.name }
        check(
            "namescan.zero (shelf sources + the new document, D3 shape)",
            hits.isEmpty(), hits
        )
        // G4 re-check over the bundle: no signer-material
        // names, no workshop signing identifiers, no
        // concrete private-key body anywhere.
        val signerName = members.keys.any { name ->
            listOf(".keystore", ".jks", ".p12", ".pem")
                .any { name.lowercase().contains(it) }
        }
        var g4Hit = signerName
        for ((_, bytes) in members) {
            val t = String(bytes, Charsets.UTF_8)
            if (t.contains("debug.keystore") || t.contains("androiddebugkey") ||
                t.contains("-----BEGIN")
            ) g4Hit = true
        }
        check("gates.g4-recheck (signer scan over the bundle)", !g4Hit)
        // G1 headline detectors re-checked over the bundle.
        val g1 = listOf(
            Regex("sk-or-[A-Za-z0-9_\\-]{16,}"),
            Regex("gh[pousr]_[A-Za-z0-9]{30,}"),
            Regex("AIza[0-9A-Za-z_\\-]{35}"),
            Regex("(AKIA|ASIA)[0-9A-Z]{16}")
        )
        var g1Hit = false
        for ((_, bytes) in members) {
            val t = String(bytes, Charsets.UTF_8)
            if (g1.any { it.containsMatchIn(t) }) g1Hit = true
        }
        check("gates.g1-recheck (headline key shapes over the bundle)", !g1Hit)
    }

    // ---------- apk ----------

    private fun apkSection(apkPath: String?) {
        if (apkPath == null) {
            println("SKIP apk.bundle-sha (no apk argument)")
            return
        }
        val apk = File(apkPath)
        check("apk.staged", apk.isFile, apkPath)
        if (!apk.isFile) return
        ZipFile(apk).use { z ->
            val e = z.getEntry("assets/nova-indexes.zip")
            check("apk.bundle-present", e != null)
            if (e != null) {
                check(
                    "apk.bundle-sha==pin",
                    sha256Hex(z.getInputStream(e).readBytes()) ==
                        NovaIndexesPin.SHA256
                )
            }
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmpDir = args.getOrNull(0)?.let { File(it) } ?: File("/tmp")
        val tree = args.getOrNull(1)?.let { File(it) }
            ?.takeIf { File(it, "indexes/bugsinpy-index/INDEX.md").isFile }
        if (tree == null) {
            println("Vc137IndexesFixture: FAIL — tree root not resolved (arg 2)")
            kotlin.system.exitProcess(1)
        }
        tmpDir.mkdirs()
        val members = loadBundle(tree)
        if (members == null) {
            println("Vc137IndexesFixture: FAIL — bundle missing")
            kotlin.system.exitProcess(1)
        }
        val verbatimNames = shapeSection(tree, members)
        bytesSection(tree, members, verbatimNames)
        scanSection(tmpDir, members)
        missSection(tree, tmpDir)
        wiringSection(tree)
        extractSection(tree)
        fixsetSection(tree)
        budgetSection(tree, members)
        nameSection(tree, members)
        apkSection(args.getOrNull(2))

        if (failures > 0) {
            println("Vc137IndexesFixture: $failures FAILURES of $checks checks")
            kotlin.system.exitProcess(1)
        }
        println("Vc137IndexesFixture: ALL PASS ($checks checks)")
    }
}
