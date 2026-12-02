package com.nova.agent

import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipFile

/**
 * Vc125SourceFixture — host proof for vc125: she carries her
 * complete app source inside her Linux, for failure diagnosis
 * (INSPECTION-AND-DESIGN §§1.4, 3, 4, 7).
 *
 * Pure-core legs only, in the parity battery's mould: every
 * check drives NovaLinuxCore's / NovaSelfHeal's pure seams
 * against synthetic inputs, plus source-shape pins over the
 * shipped tree (the extraction glue itself takes an Android
 * Context; the host shims carry no Context / AssetManager —
 * see the extraction section's note and Track D's REPORT.md
 * investigation 3 — so the glue leg is pinned at source shape
 * here and proven on device, never faked on host).
 *
 * Contract names (coordinator's pin contract, lane register
 * step-3): the bundle is assets/nova-source.zip; its SHA-256
 * and versionCode are stamped by build.sh into the GENERATED
 * NovaSourcePin (build-out/gen), never into a bundled file;
 * NovaLinuxCore.SOURCE_SHA256 delegates to that pin. The
 * source marker is ".source-marker" in the linux root and
 * carries "<versionCode>:<sha256>:" (design §1.4).
 *
 * Sections:
 *  paths   — NovaLinuxCore.isSafeSourcePath: the source/
 *            prefix rule (accept source/…; refuse "..",
 *            absolute, backslash, non-source prefix).
 *  marker  — sourceMarkerText / sourceMarkerCurrent
 *            round-trip; stale version and sha-mismatch
 *            refusals; NovaSelfHeal.sourceMarkerProblem's
 *            witness cases.
 *  index   — NovaLinuxCore.sourceIndexProblems against a
 *            synthetic INDEX + actual hash map: clean,
 *            missing file, hash mismatch, unlisted file,
 *            and INDEX's own presence-only row.
 *  realindex — vc137 freeze addition (2026-11-21): the
 *            REAL generated INDEX.md from the built
 *            bundle (build-out/build/nova-source.zip) fed
 *            to the same witness against the bundle's own
 *            bytes: the shipped index verifies clean
 *            against the shipped bundle, one tampered
 *            entry is named, and the bundle's SHA-256 ==
 *            the generated NovaSourcePin. (The synthetic
 *            legs above stand unchanged; this leg closes
 *            the gap between the grammar's proof and the
 *            shipped artifact's.)
 *  pins    — the generated pin's shape + the extraction
 *            glue's source-shape pins (raw copyEntry, never
 *            the payload's adapting writeEntry; marker last;
 *            refusal on a sha mismatch).
 *
 * Usage: Vc125SourceFixture [tmpDir] [treeRoot]
 * (treeRoot optional; the pins section is SKIPPED and said
 * so when no tree resolves.)
 */
object Vc125SourceFixture {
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

    private fun sha256Hex(text: String): String {
        val d = MessageDigest.getInstance("SHA-256")
            .digest(text.toByteArray(Charsets.UTF_8))
        return d.joinToString("") { "%02x".format(it) }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = args.getOrNull(1)?.let { File(it) }
            ?.takeIf { File(it, "project/src/com/nova/agent/NovaLinux.kt").isFile }

        pathsSection()
        markerSection()
        indexSection()
        realIndexSection(tree)
        pinsSection(tree)
        extractSection(args.getOrNull(0)?.let { File(it) })

        if (failures > 0) {
            println("Vc125SourceFixture: $failures FAILURES of $checks checks")
            kotlin.system.exitProcess(1)
        }
        println("Vc125SourceFixture: ALL PASS ($checks checks)")
    }

    // ---------- paths: the source/ prefix rule ----------

    private fun pathsSection() {
        val accept = listOf(
            "source/INDEX.md",
            "source/AndroidManifest.xml",
            "source/res/values/strings.xml",
            "source/res/drawable/ic_step_book.xml",
            "source/com/nova/agent/NovaLinux.kt",
            "source/com/nova/agent/NovaBridge.java"
        )
        for (p in accept) {
            check("paths.accept $p", NovaLinuxCore.isSafeSourcePath(p))
        }
        val refuse = listOf(
            "" to "empty",
            "source" to "the bare prefix, no entry under it",
            "source/" to "the bare prefix with slash, no entry under it",
            "source/../usr/bin/bash" to "climbs out with ..",
            "source/com/../../etc/passwd" to "climbs out mid-path",
            "source/com/nova/agent/.." to "trailing ..",
            "source/./com/nova/agent/NovaLinux.kt" to "a . segment",
            "source//com/nova/agent/NovaLinux.kt" to "an empty segment",
            "/source/com/nova/agent/NovaLinux.kt" to "absolute",
            "/data/data/com.nova.agent/files/linux/source/com/nova/agent/NovaLinux.kt" to "absolute device path",
            "source\\com\\nova\\agent\\NovaLinux.kt" to "backslash separators",
            "source/com/nova\\agent/NovaLinux.kt" to "a backslash mid-path",
            "usr/bin/bash" to "the payload's prefix, not the source prefix",
            "home/notes.txt" to "her home, not the source prefix",
            "com/nova/agent/NovaLinux.kt" to "no prefix at all",
            "sourcery/com/nova/agent/NovaLinux.kt" to "a near-miss prefix",
            "Source/com/nova/agent/NovaLinux.kt" to "the prefix is case-exact"
        )
        for ((p, why) in refuse) {
            check("paths.refuse ($why) $p", !NovaLinuxCore.isSafeSourcePath(p))
        }
    }

    // ---------- marker: text, currency, the SelfHeal witness ----------

    private fun markerSection() {
        val vc = 119
        val sha = sha256Hex("vc125 fixture bundle")
        val otherSha = sha256Hex("some other bundle")

        val text = NovaLinuxCore.sourceMarkerText(vc, sha)
        check(
            "marker.text-grammar (<versionCode>:<sha256>:)",
            text == "$vc:$sha:", text
        )
        check(
            "marker.round-trip (the written marker reads current)",
            NovaLinuxCore.sourceMarkerCurrent(text, vc, sha)
        )
        check(
            "marker.round-trip-tolerates-the-file-form (trailing newline / spaces)",
            NovaLinuxCore.sourceMarkerCurrent(text + "\n", vc, sha) &&
                NovaLinuxCore.sourceMarkerCurrent("  $text  ", vc, sha)
        )
        check(
            "marker.stale-version-refused (an older build's marker is not current)",
            !NovaLinuxCore.sourceMarkerCurrent(
                NovaLinuxCore.sourceMarkerText(vc - 1, sha), vc, sha
            )
        )
        check(
            "marker.future-version-refused (a newer build's marker is not this build's)",
            !NovaLinuxCore.sourceMarkerCurrent(
                NovaLinuxCore.sourceMarkerText(vc + 1, sha), vc, sha
            )
        )
        check(
            "marker.sha-mismatch-refused (right version, wrong bundle)",
            !NovaLinuxCore.sourceMarkerCurrent(
                NovaLinuxCore.sourceMarkerText(vc, otherSha), vc, sha
            )
        )
        check(
            "marker.absent-and-garbage-refused",
            !NovaLinuxCore.sourceMarkerCurrent(null, vc, sha) &&
                !NovaLinuxCore.sourceMarkerCurrent("", vc, sha) &&
                !NovaLinuxCore.sourceMarkerCurrent("not a marker", vc, sha) &&
                !NovaLinuxCore.sourceMarkerCurrent("$vc:$sha", vc, sha)
        )
        check(
            "marker.payload-grammar-is-not-source-currency (the payload marker's version word never reads as a source versionCode)",
            !NovaLinuxCore.sourceMarkerCurrent(
                "${NovaLinuxCore.PAYLOAD_VERSION}:${NovaLinuxCore.PAYLOAD_SHA256}:0:0:0",
                vc, sha
            )
        )

        // The SelfHeal witness (design §1.4/§4.4): "" when the
        // library is current; a named problem otherwise — the
        // problem text is what a pending report carries, so
        // each failure mode must name itself distinctly.
        check(
            "witness.current-is-silent",
            NovaSelfHeal.sourceMarkerProblem(text, vc, sha).isEmpty(),
            NovaSelfHeal.sourceMarkerProblem(text, vc, sha)
        )
        val missing = NovaSelfHeal.sourceMarkerProblem(null, vc, sha)
        check(
            "witness.absent-marker-named",
            missing.isNotEmpty() && missing.contains("no", ignoreCase = true) ||
                missing.contains("missing", ignoreCase = true) ||
                missing.contains("absent", ignoreCase = true),
            missing
        )
        val stale = NovaSelfHeal.sourceMarkerProblem(
            NovaLinuxCore.sourceMarkerText(vc - 1, sha), vc, sha
        )
        check(
            "witness.stale-version-named (the marker's version and the running version both readable)",
            stale.isNotEmpty() && stale.contains((vc - 1).toString()) &&
                stale.contains(vc.toString()),
            stale
        )
        val wrongSha = NovaSelfHeal.sourceMarkerProblem(
            NovaLinuxCore.sourceMarkerText(vc, otherSha), vc, sha
        )
        check(
            "witness.sha-mismatch-named (distinct from the stale problem)",
            wrongSha.isNotEmpty() && wrongSha != stale,
            wrongSha
        )
    }

    // ---------- index: the bundle's own manifest, verified ----------

    /**
     * One synthetic INDEX in the generated INDEX.md's row
     * shape (design §1.5: path, bytes, line count, SHA-256,
     * header line — pipe-separated, the generated INDEX.md's
     * own shape (gates/gen_source_bundle.py); the synthetic
     * rows below were reconciled to that shipped format at
     * integration, pre-freeze — a harness mechanic, the
     * checks unchanged). INDEX.md's
     * own row is PRESENCE-ONLY: its hash column is "-", since
     * the index cannot hash itself.
     */
    private fun indexText(rows: List<String>): String =
        rows.joinToString("\n", postfix = "\n")

    private fun indexSection() {
        val fooPath = "source/com/nova/agent/NovaFoo.kt"
        val barPath = "source/com/nova/agent/NovaBar.java"
        val fooBody = "package com.nova.agent\n\n/** Foo. */\nobject NovaFoo\n"
        val barBody = "package com.nova.agent;\n\n/** Bar. */\nclass NovaBar {}\n"
        val fooSha = sha256Hex(fooBody)
        val barSha = sha256Hex(barBody)

        fun row(path: String, body: String, sha: String) =
            "$path | ${body.toByteArray(Charsets.UTF_8).size} | ${body.count { it == '\n' }} | $sha | fixture header"

        val cleanIndex = indexText(
            listOf(
                row(fooPath, fooBody, fooSha),
                row(barPath, barBody, barSha),
                "source/INDEX.md | - | - | - | this index"
            )
        )
        val cleanActual = mapOf(fooPath to fooSha, barPath to barSha)

        check(
            "index.clean (a faithful index + tree reports no problems)",
            NovaLinuxCore.sourceIndexProblems(cleanIndex, cleanActual).isEmpty(),
            NovaLinuxCore.sourceIndexProblems(cleanIndex, cleanActual)
        )
        check(
            "index.own-row-is-presence-only (INDEX.md in the actual map, unhashed by the index, is not a problem; its absence is)",
            NovaLinuxCore.sourceIndexProblems(
                cleanIndex, cleanActual + ("source/INDEX.md" to sha256Hex("the index itself"))
            ).isEmpty() &&
                NovaLinuxCore.sourceIndexProblems(cleanIndex, cleanActual)
                    .none { it.contains("INDEX.md") }
        )
        val missing = NovaLinuxCore.sourceIndexProblems(
            cleanIndex, mapOf(fooPath to fooSha)
        )
        check(
            "index.missing-file-named (indexed but not on disk)",
            missing.any { it.contains("NovaBar.java") }, missing
        )
        val mismatch = NovaLinuxCore.sourceIndexProblems(
            cleanIndex,
            mapOf(fooPath to fooSha, barPath to sha256Hex("tampered bar"))
        )
        check(
            "index.hash-mismatch-named (on disk but not the indexed bytes)",
            mismatch.any { it.contains("NovaBar.java") }, mismatch
        )
        val unlisted = NovaLinuxCore.sourceIndexProblems(
            cleanIndex,
            cleanActual + ("source/com/nova/agent/NovaExtra.kt" to sha256Hex("extra"))
        )
        check(
            "index.unlisted-file-named (on disk but not in the index)",
            unlisted.any { it.contains("NovaExtra.kt") }, unlisted
        )
        val empty = NovaLinuxCore.sourceIndexProblems("", emptyMap())
        check(
            "index.empty-index-is-a-problem (a bundle with no usable index never verifies clean)",
            empty.isNotEmpty(), empty
        )
    }

    // ---------- realindex: the shipped bundle's own INDEX ----------

    private fun realIndexSection(tree: File?) {
        if (tree == null) {
            println("SKIP realindex (no tree root resolved)")
            return
        }
        val bundleFile = File(tree, "build-out/build/nova-source.zip")
        check(
            "realindex.bundle-built (build-out/build/nova-source.zip)",
            bundleFile.isFile, bundleFile.path
        )
        if (!bundleFile.isFile) return
        fun sha(bytes: ByteArray): String =
            MessageDigest.getInstance("SHA-256").digest(bytes)
                .joinToString("") { "%02x".format(it) }
        check(
            "realindex.bundle-sha==pin (the shipped source bundle hashes to NovaSourcePin)",
            sha(bundleFile.readBytes()) == NovaSourcePin.SHA256,
            sha(bundleFile.readBytes())
        )
        // The actual map in the production witness's own
        // form (NovaSelfHeal.checkSourceLibrary): paths
        // relative to the source root — the zip's "source/"
        // entry prefix stripped — with INDEX.md itself
        // presence-only ("-"), exactly as the device walk
        // builds it.
        val actual = LinkedHashMap<String, String>()
        var indexText: String? = null
        ZipFile(bundleFile).use { z ->
            for (e in z.entries()) {
                val bytes = z.getInputStream(e).readBytes()
                val rel = e.name.removePrefix("source/")
                if (rel == "INDEX.md") {
                    actual[rel] = "-"
                    indexText = String(bytes, Charsets.UTF_8)
                } else {
                    actual[rel] = sha(bytes)
                }
            }
        }
        check("realindex.index-present (source/INDEX.md rides the bundle)",
            indexText != null)
        if (indexText == null) return
        val problems = NovaLinuxCore.sourceIndexProblems(indexText!!, actual)
        check(
            "realindex.clean (the shipped index verifies against the shipped bundle)",
            problems.isEmpty(), problems.take(5)
        )
        val victim = actual.keys.firstOrNull {
            it != "INDEX.md" && it.endsWith(".kt")
        } ?: actual.keys.firstOrNull { it != "INDEX.md" }
        if (victim != null) {
            val tampered = LinkedHashMap(actual)
            tampered[victim] = sha256Hex("tampered bytes")
            val named = NovaLinuxCore.sourceIndexProblems(indexText!!, tampered)
            check(
                "realindex.tamper-named (one flipped entry is named by the witness)",
                named.any { it.contains(victim) },
                named.take(5)
            )
        }
    }

    // ---------- pins: the generated pin + the glue's shape ----------

    private fun pinsSection(tree: File?) {
        check(
            "pin.sha-shape (the generated pin carries a full SHA-256)",
            NovaSourcePin.SHA256.matches(Regex("[0-9a-f]{64}")),
            NovaSourcePin.SHA256
        )
        check(
            "pin.delegation (NovaLinuxCore.SOURCE_SHA256 IS the generated pin — one source of truth)",
            NovaLinuxCore.SOURCE_SHA256 == NovaSourcePin.SHA256
        )
        check(
            "pin.version-shape (the pin's versionCode is a real, post-vc124 code)",
            NovaSourcePin.VERSION_CODE > 118, NovaSourcePin.VERSION_CODE
        )
        check(
            "pin.asset-and-marker-names (design §1.4)",
            NovaLinuxCore.SOURCE_ASSET == "nova-source.zip" &&
                NovaLinuxCore.SOURCE_MARKER_NAME == ".source-marker",
            "${NovaLinuxCore.SOURCE_ASSET} / ${NovaLinuxCore.SOURCE_MARKER_NAME}"
        )

        if (tree == null) {
            println("SKIP pins.source-shape (no tree root resolved)")
            return
        }
        val linuxSrc = File(tree, "project/src/com/nova/agent/NovaLinux.kt")
            .readText(Charsets.UTF_8)
        val legStart = linuxSrc.indexOf("fun ensureSourceInstalled")
        check("pins.leg-exists (NovaLinux.ensureSourceInstalled)", legStart >= 0)
        if (legStart < 0) return
        // The leg's body: from its declaration to the next
        // top-level declaration in the glue object.
        val legEnd = linuxSrc.indexOf("\n    fun ", legStart + 10)
            .let { if (it < 0) linuxSrc.length else it }
        val leg = linuxSrc.substring(legStart, legEnd)
        // Memory build 52 re-pin (the S3 root fix): the leg's
        // filesystem core moved into the pure seam
        // NovaLinuxCore.extractSourceBundleAt — stage, verify,
        // swap — and the glue delegates to it. The shape pins
        // now aim at the SEAM's body, where the work is, plus
        // one delegation pin on the glue.
        val seamStart = linuxSrc.indexOf("fun extractSourceBundleAt")
        check("pins.seam-exists (NovaLinuxCore.extractSourceBundleAt)", seamStart >= 0)
        if (seamStart < 0) return
        val seamEnd = listOf(
            linuxSrc.indexOf("\n    fun ", seamStart + 10),
            linuxSrc.indexOf("\n    // ----------", seamStart + 10)
        ).filter { it > 0 }.minOrNull() ?: linuxSrc.length
        val seam = linuxSrc.substring(seamStart, seamEnd)
        check(
            "pins.glue-delegates (the shipped leg runs the seam and reads currency through it)",
            leg.contains("extractSourceBundleAt") &&
                linuxSrc.contains("NovaLinuxCore.sourceInstalledAt("),
            "the glue must delegate to the staged seam (extraction in the leg, currency in its sibling helper)"
        )
        check(
            "pins.leg-verifies-before-unpacking (the pinned sha is checked before any entry is written)",
            seam.indexOf("MessageDigest") >= 0 &&
                seam.indexOf("MessageDigest") < seam.indexOf("ZipInputStream"),
            "sha check must precede extraction"
        )
        check(
            "pins.leg-writes-raw (source entries ride copyEntry — the adapting writeEntry never touches her source, design §1.3)",
            seam.contains("copyEntry") && !seam.contains("writeEntry"),
            "writeEntry in the source leg would adaptText her own code"
        )
        check(
            "pins.leg-prefix-rule (every entry must satisfy the source/ prefix rule)",
            seam.contains("isSafeSourcePath"),
            "the leg must refuse an escaping or unexpected entry"
        )
        check(
            "pins.leg-marker-last (the marker is written after the swap, as the payload leg's discipline)",
            seam.indexOf("SOURCE_MARKER_NAME") > seam.indexOf("renameTo"),
            "marker write must follow the swap"
        )
        check(
            "pins.leg-witnessed-not-fatal (a failed source leg journals; it does not throw setup away)",
            leg.contains("NovaJournal") || leg.contains("journal"),
            "the leg must journal its failure (design §1.4)"
        )
        if (tree != null) {
            val manifest = File(tree, "project/AndroidManifest.xml")
                .readText(Charsets.UTF_8)
            val vcInManifest = Regex("versionCode=\"(\\d+)\"")
                .find(manifest)?.groupValues?.get(1)?.toIntOrNull()
            check(
                "pin.version-matches-manifest (the pin's code is the build's code)",
                vcInManifest != null && vcInManifest == NovaSourcePin.VERSION_CODE,
                "manifest=$vcInManifest pin=${NovaSourcePin.VERSION_CODE}"
            )
        }
    }

    // ---------- extract: the staged seam, on a real filesystem ----------
    // Memory build 52 (the S3 root fix, INVESTIG-SOURCEPATH
    // §3): the state machine the shipped fixture could never
    // see — no ordering of failure or interruption leaves an
    // empty tree under a current marker, and no failure
    // destroys a standing library.

    private fun bundleZip(dir: File, name: String, entries: List<Pair<String, String>>): File {
        val f = File(dir, name)
        java.util.zip.ZipOutputStream(java.io.BufferedOutputStream(f.outputStream())).use { zos ->
            for ((path, body) in entries) {
                zos.putNextEntry(java.util.zip.ZipEntry(path))
                zos.write(body.toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }
        }
        return f
    }

    private fun fileSha(f: File): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        f.inputStream().buffered().use { input ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buf)
                if (n < 0) break
                digest.update(buf, 0, n)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun extractSection(tempRoot: File?) {
        if (tempRoot == null) {
            println("SKIP extract.* (no temp dir argument)")
            return
        }
        val work = File(tempRoot, "vc125-extract")
        work.mkdirs()
        val newEntries = listOf(
            "source/INDEX.md" to "# index\n",
            "source/com/nova/agent/A.kt" to "class A\n",
            "source/com/nova/agent/B.kt" to "class B\n"
        )
        val zip = bundleZip(work, "bundle.zip", newEntries)
        val sha = fileSha(zip)

        fun seedOld(root: File) {
            val src = File(root, "source")
            src.mkdirs()
            File(src, "INDEX.md").writeText("# old index\n", Charsets.UTF_8)
            File(src, "Old.kt").writeText("class Old\n", Charsets.UTF_8)
            File(root, NovaLinuxCore.SOURCE_MARKER_NAME)
                .writeText(NovaLinuxCore.sourceMarkerText(141, "oldsha"), Charsets.UTF_8)
        }

        // 1. Upgrade refresh completes: the new tree stands,
        // the old-only file is gone, the marker names the
        // new build, and currency reads true.
        val r1 = File(work, "r1").apply { mkdirs() }
        seedOld(r1)
        val o1 = NovaLinuxCore.extractSourceBundleAt(zip, r1, 142, sha)
        check("extract.upgrade-completes",
            o1.ok && File(r1, "source/com/nova/agent/A.kt").isFile &&
                !File(r1, "source/Old.kt").exists() &&
                File(r1, NovaLinuxCore.SOURCE_MARKER_NAME).readText(Charsets.UTF_8) ==
                NovaLinuxCore.sourceMarkerText(142, sha) &&
                NovaLinuxCore.sourceInstalledAt(r1, 142, sha),
            "outcome=$o1")

        // 2. A bundle that fails MID-EXTRACTION (its sha is
        // honest for the corrupted bytes, so verification
        // passes and the failure lands inside the unpack —
        // bytes flipped inside an entry's compressed data)
        // leaves the standing library byte-for-byte intact
        // and the marker unmoved — never empty, never half-new.
        val full = bundleZip(work, "full.zip", newEntries + ("source/com/nova/agent/C.kt" to "class C\n"))
        val corruptBytes = full.readBytes()
        val mid = corruptBytes.size / 2
        for (i in mid until minOf(mid + 48, corruptBytes.size)) {
            corruptBytes[i] = (corruptBytes[i] + 1).toByte()
        }
        val trunc = File(work, "trunc.zip").apply { writeBytes(corruptBytes) }
        val truncSha = fileSha(trunc)
        val r2 = File(work, "r2").apply { mkdirs() }
        seedOld(r2)
        val o2 = NovaLinuxCore.extractSourceBundleAt(trunc, r2, 142, truncSha)
        check("extract.interrupted-keeps-the-old-library",
            !o2.ok && File(r2, "source/Old.kt").readText(Charsets.UTF_8) == "class Old\n" &&
                File(r2, NovaLinuxCore.SOURCE_MARKER_NAME).readText(Charsets.UTF_8) ==
                NovaLinuxCore.sourceMarkerText(141, "oldsha") &&
                !File(r2, "source/com/nova/agent/A.kt").exists(),
            "outcome=$o2")

        // 3. Marker current but the tree GONE reads NOT
        // installed (defect D1), and a leg run restores the
        // full library from the bundle.
        val r3 = File(work, "r3").apply { mkdirs() }
        File(r3, NovaLinuxCore.SOURCE_MARKER_NAME)
            .writeText(NovaLinuxCore.sourceMarkerText(142, sha), Charsets.UTF_8)
        check("extract.marker-current-tree-gone-is-not-installed",
            !NovaLinuxCore.sourceInstalledAt(r3, 142, sha))
        val o3 = NovaLinuxCore.extractSourceBundleAt(zip, r3, 142, sha)
        check("extract.tree-gone-restores",
            o3.ok && NovaLinuxCore.sourceInstalledAt(r3, 142, sha),
            "outcome=$o3")

        // 4. A checksum refusal leaves everything untouched.
        val r4 = File(work, "r4").apply { mkdirs() }
        seedOld(r4)
        val o4 = NovaLinuxCore.extractSourceBundleAt(zip, r4, 142, "0".repeat(64))
        check("extract.checksum-refusal-leaves-everything",
            !o4.ok && o4.refusal == "checksum" &&
                File(r4, "source/Old.kt").isFile &&
                File(r4, NovaLinuxCore.SOURCE_MARKER_NAME).readText(Charsets.UTF_8) ==
                NovaLinuxCore.sourceMarkerText(141, "oldsha"),
            "outcome=$o4")

        // 5. An interrupted swap converges: staging junk and
        // a standing aside, no library — the run lands a
        // complete library and cleans both.
        val r5 = File(work, "r5").apply { mkdirs() }
        File(r5, ".source-staging").mkdirs()
        File(r5, ".source-staging/junk.txt").writeText("junk", Charsets.UTF_8)
        File(r5, ".source-old").mkdirs()
        File(r5, ".source-old/Old.kt").writeText("class Old\n", Charsets.UTF_8)
        val o5 = NovaLinuxCore.extractSourceBundleAt(zip, r5, 142, sha)
        check("extract.interrupted-swap-converges",
            o5.ok && NovaLinuxCore.sourceInstalledAt(r5, 142, sha) &&
                !File(r5, ".source-staging").exists() && !File(r5, ".source-old").exists(),
            "outcome=$o5")
    }
}
