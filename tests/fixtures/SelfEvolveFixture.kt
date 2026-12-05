package com.nova.agent

import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.File
import java.util.zip.ZipInputStream

/**
 * SelfEvolveFixture — host proof for the SELF-EVOLUTION
 * lane (Level 5, owner order 2026-11-29): the crossing road
 * over a settled self-maintenance run, and the verification
 * of the package that crosses back. The owner's standard —
 * everything works, not just knowledge embedded — is the
 * fixture's shape: a real self-authored change is prepared
 * with the shipped self-maintenance core over a synthetic
 * carried library, the crossing is composed whole (desk-form
 * hashes, the worker's own schema scan), and the runner then
 * hands the composed submission to the REAL desk worker and
 * judges the test-signed package it gets back.
 *
 *  X1  the desk tree hash: form + order-independence, and
 *      the directory form against the pair form
 *  X2  layout translation: the carried roots map into the
 *      desk's tree; bundle furniture never does
 *  X3  legs: a closed passed run reads PASS; an open wall
 *      reduces its unresolved imports to the desk's simple
 *      names; findings fail the gates leg
 *  X4  crossing refusals, each named: an unsettled run, a
 *      gated run, an open wall outside the known residents,
 *      a change adding a file the base does not hold, a
 *      change outside the carried roots
 *  X5  compose end-to-end: the build request carries the
 *      desk's exact fields and hash bindings; the source
 *      package is the resulting tree (projection + change,
 *      furniture excluded, deterministic); the request
 *      passes the worker's schema mirror clean
 *  X6  the vault journal: a change files into the rewrites
 *      journal with before/after + cause (inline and
 *      snapshot forms); a road event files beside it
 *  X7  the return verdict's legs, each named: wrong signer,
 *      unsigned, wrong package, a code that does not
 *      advance, a versionName without the crossing's stamp,
 *      and every receipt binding
 *  X8  the certificate reader over REAL package bytes (the
 *      runner supplies a test-signed package + its measured
 *      fingerprint + a wrong-signer variant): the v2/v3
 *      signing-block read and the v1 fallback agree with
 *      the toolchain's own measurement, and the full
 *      verifyReturn verdict over real facts is VERIFIED
 *      for the right package and refused for the wrong one
 *  X9  the boundary in the new sources themselves: no key
 *      material handling, no signing invocation, no install
 *      road in the lane's two files
 *  X10 the pipeline (Part 5 as named stages): a settled,
 *      preserved, composed, validated, reported run reads
 *      DONE at every stage and DELIVER stands; a failed
 *      gates leg blocks at TEST and halts delivery; an
 *      unwitnessed preservation blocks at PRESERVE; the
 *      build report in her own words carries the boundary
 *      sentence and the two-layer sort
 *  X11 the self-build road's pieces: the manifest stamp
 *      (exactly-once, the worker's semantics), the composed
 *      build script (the shared toolchain's env contract,
 *      the DONE grammar, the shape refusals by name, no
 *      signing step anywhere in it), the hand-off facts
 *      parse. The runner then RUNS the script over the
 *      staged project (X5's two changes: one source, one
 *      UI) and judges the real unsigned package it produces
 *  X12 the two layers of self-redoing: source, resources
 *      and the manifest are COMPILED; documents, laws,
 *      knowledge, texts and her Linux tools are IN_PLACE —
 *      and an in-place change is refused at the crossing by
 *      name, routed to the roads that redo it in place
 *
 * Usage: SelfEvolveFixture <tempdir> <treeRoot>
 *        [signedApk expectedFingerprint wrongApk v1Apk]
 * The fixture also writes the composed submission
 * (<tempdir>/submission/request.json + source-package.zip)
 * and the pristine projection (<tempdir>/base-projection/)
 * for the runner's desk-worker leg.
 */
object SelfEvolveFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else {
            failures++
            println("FAIL $name")
        }
    }

    private fun checkEq(name: String, want: Any?, got: Any?) {
        if (want == got) println("PASS $name") else {
            failures++
            println("FAIL $name — want <$want> got <$got>")
        }
    }

    private fun sha(s: String): String =
        NovaSelfMaintain.sha256Hex(s.toByteArray(Charsets.UTF_8))

    private fun write(f: File, text: String) {
        f.parentFile?.mkdirs()
        f.writeText(text)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val scratch = File(args[0]).apply { mkdirs() }
        val treeRoot = File(args[1])

        // ---------- the synthetic carried library ----------
        val lib = File(scratch, "library")
        val manifestText = """<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.nova.agent" android:versionCode="188" android:versionName="15.5.96">
    <application android:label="Nova">
        <activity android:name=".MainActivity" android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
"""
        val tinyText = """package com.nova.agent

class NovaTiny {
    fun one(): Int = 1
}
"""
        val helperBefore = """package com.nova.agent

class NovaHelper {
    fun greet(): String = "value " + NovaTiny().one()
}
"""
        val helperAfter = """package com.nova.agent

class NovaHelper {
    fun greet(): String = "evolved value " + NovaTiny().one()
}
"""
        val stringsText = """<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">Nova</string>
</resources>
"""
        val stringsAfter = """<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">Nova Evolved</string>
</resources>
"""
        write(File(lib, "AndroidManifest.xml"), manifestText)
        write(File(lib, "com/nova/agent/NovaTiny.kt"), tinyText)
        write(File(lib, "com/nova/agent/NovaHelper.kt"), helperBefore)
        write(File(lib, "res/values/strings.xml"), stringsText)
        write(File(lib, "INDEX.md"), "# her map of the library\n")
        write(File(lib, "SOURCE-MARKER.txt"), "188:placeholder:")

        // The prepared working copy (the door's prepare form:
        // only the changed files, library-relative). TWO
        // changes ride this run: one source change (the
        // helper's greeting) and one UI change (the app's
        // name string) — the self-build fixture bar.
        val work = File(scratch, "work")
        write(File(work, "com/nova/agent/NovaHelper.kt"), helperAfter)
        write(File(work, "res/values/strings.xml"), stringsAfter)
        val diffText = NovaSelfMaintain.unifiedDiff(
            "com/nova/agent/NovaHelper.kt", helperBefore, helperAfter
        )
        val stringsDiffText = NovaSelfMaintain.unifiedDiff(
            "res/values/strings.xml", stringsText, stringsAfter
        )

        fun record(
            status: String = "CANDIDATE_SOURCE_ONLY",
            compileVerdict: String = "CLOSED_SET",
            unresolved: List<Pair<String, String>> = emptyList(),
            secret: List<String> = emptyList(),
            census: List<String> = emptyList(),
            changes: List<NovaSelfMaintain.Change> = listOf(
                NovaSelfMaintain.Change(
                    "com/nova/agent/NovaHelper.kt",
                    sha(helperBefore), sha(helperAfter),
                    "com_nova_agent_NovaHelper.kt.diff"
                ),
                NovaSelfMaintain.Change(
                    "res/values/strings.xml",
                    sha(stringsText), sha(stringsAfter),
                    "res_values_strings.xml.diff"
                )
            )
        ): NovaSelfMaintain.Record {
            val libHash = NovaSelfMaintain.treeHash(lib)
            return NovaSelfMaintain.Record(
                buildId = "sm-20261129-001",
                openedAt = "2026-11-29 06:40",
                settledAt = "2026-11-29 06:41",
                baseVersionCode = 188,
                baseVersionName = "15.5.96",
                sourceMarker = "188:fixture:",
                libraryHashAtOpen = libHash,
                libraryHashAtSettle = libHash,
                changeSourceKind = "creator",
                changeSourceRef = "fixture",
                changeSourceText = "make the helper greet with the evolved value",
                changes = changes,
                compileVerdict = compileVerdict,
                compileFiles = listOf("com/nova/agent/NovaHelper.kt", "com/nova/agent/NovaTiny.kt"),
                compileUnresolved = unresolved,
                secretFindings = secret,
                signerFindings = emptyList(),
                nameFindings = emptyList(),
                censusProblems = census,
                candidateKind = "SOURCE_PACKAGE",
                candidatePath = "",
                candidateSha = "",
                candidatePackage = "",
                candidateKeyFingerprint = "",
                status = status
            )
        }

        // ---------- X1: the desk tree hash ----------
        run {
            val h1 = NovaSelfEvolve.deskTreeHash(mapOf("b.txt" to sha("2"), "a.txt" to sha("1")))
            val h2 = NovaSelfEvolve.deskTreeHash(mapOf("a.txt" to sha("1"), "b.txt" to sha("2")))
            checkEq("X1.hash.orderIndependent", h1, h2)
            val manual = NovaSelfMaintain.sha256Hex(
                "a.txt\u0000${sha("1")}\nb.txt\u0000${sha("2")}\n".toByteArray(Charsets.UTF_8)
            )
            checkEq("X1.hash.form", manual, h1)
            val dirHash = NovaSelfEvolve.deskTreeHashOfDir(lib) { it }
            val pairHash = NovaSelfEvolve.deskTreeHash(
                mapOf(
                    "AndroidManifest.xml" to sha(manifestText),
                    "com/nova/agent/NovaTiny.kt" to sha(tinyText),
                    "com/nova/agent/NovaHelper.kt" to sha(helperBefore),
                    "res/values/strings.xml" to sha(stringsText),
                    "INDEX.md" to sha("# her map of the library\n"),
                    "SOURCE-MARKER.txt" to sha("188:placeholder:")
                )
            )
            checkEq("X1.hash.dirForm", pairHash, dirHash)
        }

        // ---------- X2: layout translation ----------
        checkEq("X2.manifest", "project/AndroidManifest.xml", NovaSelfEvolve.treePathFor("AndroidManifest.xml"))
        checkEq("X2.src", "project/src/com/nova/agent/NovaHelper.kt", NovaSelfEvolve.treePathFor("com/nova/agent/NovaHelper.kt"))
        checkEq("X2.res", "project/res/values/strings.xml", NovaSelfEvolve.treePathFor("res/values/strings.xml"))
        checkEq("X2.index", null, NovaSelfEvolve.treePathFor("INDEX.md"))
        checkEq("X2.marker", null, NovaSelfEvolve.treePathFor("SOURCE-MARKER.txt"))
        checkEq("X2.outside", null, NovaSelfEvolve.treePathFor("docs/notes.md"))
        checkEq("X2.rebuildId", "rb-20261129-001", NovaSelfEvolve.rebuildIdFor("sm-20261129-001"))
        checkEq("X2.versionTail", "+rb.001", NovaSelfEvolve.versionTailFor("rb-20261129-001"))

        // ---------- X3: legs ----------
        run {
            val legs = NovaSelfEvolve.legsFor(record())
            checkEq("X3.closed.compile", "PASS", legs.compileLeg)
            checkEq("X3.closed-pass.compile", "PASS", NovaSelfEvolve.legsFor(record(compileVerdict = "CLOSED_PASS")).compileLeg)
            checkEq("X3.closed.gates", "PASS", legs.gatesLeg)
            checkEq("X3.closed.coherence", "PASS", legs.coherenceLeg)
            val open = NovaSelfEvolve.legsFor(
                record(
                    compileVerdict = "OPEN_WALL",
                    unresolved = listOf("com.nova.agent.NovaSourcePin" to "com.nova.agent.NovaChat")
                )
            )
            checkEq("X3.open.compile", "OPEN_WALL", open.compileLeg)
            checkEq("X3.open.unresolved", listOf("NovaSourcePin"), open.unresolvedNames)
            val gated = NovaSelfEvolve.legsFor(record(secret = listOf("NovaHelper.kt: key shape")))
            checkEq("X3.gated.gates", "FAIL", gated.gatesLeg)
        }

        // ---------- X4: crossing refusals ----------
        run {
            val good = record()
            check(
                "X4.good.composes",
                NovaSelfEvolve.crossingProblems(good, good.toJson()).isEmpty()
            )
            // A settled record whose signing record was
            // tampered with: validateRecord's forgery check is
            // the leg that must refuse it.
            val forged = record().toJson()
            forged.put("signingRecord", "tampered")
            val forgedProblems = NovaSelfEvolve.crossingProblems(
                NovaSelfMaintain.Record.fromJson(forged), forged
            )
            check("X4.forged.refused", forgedProblems.any { it.contains("does not validate") })
            val gated = record(status = "FAILED_GATES", secret = listOf("NovaHelper.kt: key shape"))
            check(
                "X4.unsettled.refused",
                NovaSelfEvolve.crossingProblems(gated, gated.toJson()).any { it.contains("has not settled") }
            )
            val outside = record(
                compileVerdict = "OPEN_WALL",
                unresolved = listOf("com.example.Foreign" to "com.nova.agent.NovaHelper")
            )
            check(
                "X4.openWallOutside.refused",
                NovaSelfEvolve.crossingProblems(outside, outside.toJson())
                    .any { it.contains("outside the desk's known residents") && it.contains("Foreign") }
            )
            val resident = record(
                compileVerdict = "OPEN_WALL",
                unresolved = listOf("com.nova.agent.NovaSourcePin" to "com.nova.agent.NovaChat")
            )
            check(
                "X4.openWallResident.composes",
                NovaSelfEvolve.crossingProblems(resident, resident.toJson()).isEmpty()
            )
            val newFile = record(
                changes = listOf(
                    NovaSelfMaintain.Change("com/nova/agent/NovaNew.kt", "", sha("x"), "n.diff")
                )
            )
            check(
                "X4.newFile.refused",
                NovaSelfEvolve.crossingProblems(newFile, newFile.toJson())
                    .any { it.contains("adds a file her base does not hold") }
            )
            val outsideRoots = record(
                changes = listOf(
                    NovaSelfMaintain.Change("docs/notes.md", sha("a"), sha("b"), "n.diff")
                )
            )
            check(
                "X4.outsideRoots.refused",
                NovaSelfEvolve.crossingProblems(outsideRoots, outsideRoots.toJson())
                    .any { it.contains("outside the carried roots") }
            )
        }

        // ---------- X5: compose end-to-end ----------
        val rec = record()
        val pkg = NovaSelfEvolve.resultingTreePackage(lib, work, rec.changes)
        val libraryHash = NovaSelfEvolve.libraryDeskHash(lib)
        val recordSha = sha(rec.toJson().toString(2))
        val request = NovaSelfEvolve.composeBuildRequest(
            rec, recordSha, libraryHash, pkg,
            NovaSelfEvolve.sha256Hex(pkg.zipBytes),
            mapOf(
                "com/nova/agent/NovaHelper.kt" to sha(diffText),
                "res/values/strings.xml" to sha(stringsDiffText)
            )
        )
        run {
            checkEq("X5.protocol", "nova-build-request/1", request.optString("protocol"))
            checkEq("X5.rebuildId", "rb-20261129-001", request.optString("rebuild_id"))
            checkEq("X5.run", "sm-20261129-001", request.optString("selfmaintain_run"))
            val base = request.optJSONObject("base")
            checkEq("X5.base.vc", 188, base?.optInt("version_code"))
            checkEq("X5.base.marker", "188:$libraryHash:", base?.optString("library_marker"))
            checkEq("X5.base.libHash", libraryHash, base?.optString("library_tree_sha256"))
            checkEq("X5.proposed", 189, request.optInt("proposed_version_code"))
            val sp = request.optJSONObject("source_package")
            checkEq("X5.sp.bytes", pkg.zipBytes.size, sp?.optInt("bytes"))
            checkEq("X5.sp.sha", NovaSelfEvolve.sha256Hex(pkg.zipBytes), sp?.optString("sha256"))
            checkEq("X5.sp.tree", pkg.treeSha256, sp?.optString("tree_sha256"))
            val cs = sp?.optJSONArray("change_set")?.optJSONObject(0)
            checkEq("X5.cs.path", "project/src/com/nova/agent/NovaHelper.kt", cs?.optString("path"))
            checkEq("X5.cs.before", sha(helperBefore), cs?.optString("before_sha256"))
            checkEq("X5.cs.after", sha(helperAfter), cs?.optString("after_sha256"))
            checkEq("X5.cs.diff", sha(diffText), cs?.optString("diff_sha256"))
            val cs2 = sp?.optJSONArray("change_set")?.optJSONObject(1)
            checkEq("X5.cs2.path", "project/res/values/strings.xml", cs2?.optString("path"))
            checkEq("X5.cs2.before", sha(stringsText), cs2?.optString("before_sha256"))
            checkEq("X5.cs2.after", sha(stringsAfter), cs2?.optString("after_sha256"))
            checkEq("X5.cs2.diff", sha(stringsDiffText), cs2?.optString("diff_sha256"))
            val ev = request.optJSONObject("on_phone_evidence")
            checkEq("X5.ev.compile", "PASS", ev?.optString("compile_leg"))
            checkEq("X5.ev.record", recordSha, ev?.optString("record_sha256"))
            checkEq("X5.mode", "unsigned-only", request.optJSONObject("requested")?.optString("build_mode"))
            check(
                "X5.schemaMirror",
                NovaSelfEvolve.buildRequestProblems(request, pkg).isEmpty()
            )
            // The package itself: extract and judge its entries.
            val entries = LinkedHashMap<String, ByteArray>()
            ZipInputStream(ByteArrayInputStream(pkg.zipBytes)).use { zin ->
                while (true) {
                    val e = zin.nextEntry ?: break
                    entries[e.name] = zin.readBytes()
                }
            }
            checkEq(
                "X5.zip.entries",
                setOf(
                    "project/AndroidManifest.xml",
                    "project/res/values/strings.xml",
                    "project/src/com/nova/agent/NovaHelper.kt",
                    "project/src/com/nova/agent/NovaTiny.kt"
                ),
                entries.keys
            )
            checkEq(
                "X5.zip.changedBytes", helperAfter,
                entries["project/src/com/nova/agent/NovaHelper.kt"]?.toString(Charsets.UTF_8)
            )
            checkEq(
                "X5.zip.uiChangedBytes", stringsAfter,
                entries["project/res/values/strings.xml"]?.toString(Charsets.UTF_8)
            )
            checkEq(
                "X5.zip.treeHash", pkg.treeSha256,
                NovaSelfEvolve.deskTreeHash(entries.mapValues { NovaSelfEvolve.sha256Hex(it.value) })
            )
            val pkg2 = NovaSelfEvolve.resultingTreePackage(lib, work, rec.changes)
            check("X5.zip.deterministic", pkg.zipBytes.contentEquals(pkg2.zipBytes))
            // The pristine projection (the runner's base tree).
            val projection = File(scratch, "base-projection")
            for ((path, bytes) in entries) {
                if (path == "project/src/com/nova/agent/NovaHelper.kt") continue
                if (path == "project/res/values/strings.xml") continue
                write(File(projection, path), bytes.toString(Charsets.UTF_8))
            }
            write(File(projection, "project/src/com/nova/agent/NovaHelper.kt"), helperBefore)
            write(File(projection, "project/res/values/strings.xml"), stringsText)
            checkEq(
                "X5.projection.hash", libraryHash,
                NovaSelfEvolve.deskTreeHashOfDir(projection) { it }
            )
            // The submission the runner hands to the real desk worker.
            val submission = File(scratch, "submission").apply { mkdirs() }
            File(submission, "request.json").writeText(request.toString(2))
            File(submission, "source-package.zip").writeBytes(pkg.zipBytes)
            // The self-build staging (the runner's self-build
            // leg): the desk project/ folder's contents (the
            // script's project root — manifest at its root)
            // with BOTH changes laid over it and the manifest
            // stamped by the core's own stamp — the exact
            // staging the door performs in her Linux.
            val sbProject = File(scratch, "selfbuild-project")
            val projInner = File(projection, "project")
            projInner.walkTopDown().forEach { f ->
                if (f.isFile) {
                    val rel = f.relativeTo(projInner).invariantSeparatorsPath
                    write(File(sbProject, rel), f.readText())
                }
            }
            write(File(sbProject, "src/com/nova/agent/NovaHelper.kt"), helperAfter)
            write(File(sbProject, "res/values/strings.xml"), stringsAfter)
            val stamped = NovaSelfEvolve.stampedManifest(manifestText, 189, "15.5.96+rb.001")
            check("X5.selfbuild.stampStands", stamped != null)
            if (stamped != null) {
                write(File(sbProject, "AndroidManifest.xml"), stamped)
            }
            File(scratch, "self-build.sh").writeText(NovaSelfEvolve.selfBuildScript("Nova"))
        }

        // ---------- X6: the vault journal ----------
        run {
            val storeDir = File(scratch, "store").apply { mkdirs() }
            val big = "x".repeat(30_000)
            val bigAfter = "y".repeat(30_000)
            val ids = NovaSelfEvolve.fileChangeJournal(
                storeDir, "sm-20261129-001",
                "make the helper greet with the evolved value", "creator",
                listOf(
                    Triple("com/nova/agent/NovaHelper.kt", helperBefore, helperAfter),
                    Triple("com/nova/agent/NovaBig.kt", big, bigAfter)
                ),
                1_764_000_000_000L
            )
            checkEq("X6.journal.count", 2, ids.size)
            val vault = File(storeDir, "vault")
            val notes = File(vault, "rewrites").walkTopDown()
                .filter { it.isFile && it.name.endsWith(".md") && !it.path.contains("snapshots") }
                .toList()
            checkEq("X6.journal.notes", 2, notes.size)
            val small = notes.firstOrNull { it.readText().contains("NovaHelper") }
            check("X6.journal.filed", small != null)
            if (small != null) {
                val body = small.readText()
                check("X6.journal.kind", body.contains("code-change"))
                check("X6.journal.cause", body.contains("make the helper greet with the evolved value"))
                check("X6.journal.beforeSha", body.contains("Before-Sha: ${sha(helperBefore)}"))
                check("X6.journal.afterSha", body.contains("After-Sha: ${sha(helperAfter)}"))
                check("X6.journal.inline", body.contains("## Before") && body.contains("evolved value"))
            }
            val snaps = File(vault, "rewrites/snapshots")
            check(
                "X6.journal.snapshots",
                snaps.isDirectory && (snaps.listFiles()?.size ?: 0) == 2
            )
            val roadId = NovaSelfEvolve.fileRoadJournal(
                storeDir, "crossing", "rb-20261129-001",
                "Crossing: rb-20261129-001", "composed", "creator", "Crossing body", 1_764_000_100_000L
            )
            check("X6.road.filed", roadId.startsWith("crossing-"))
        }

        // ---------- X7: the return verdict's legs ----------
        run {
            val crossing = NovaSelfEvolve.Crossing(
                rebuildId = "rb-20261129-001", buildId = "sm-20261129-001",
                composedAt = "2026-11-29 06:45", baseVersionCode = 188,
                baseVersionName = "15.5.96", requestSha256 = "r", sourcePackageSha256 = "s",
                sourcePackageBytes = 1, resultingTreeSha256 = "t", libraryTreeSha256 = "l",
                compileLeg = "PASS", status = "AWAITING_RETURN",
                returnedApkSha256 = "", verdictProblems = emptyList()
            )
            val good = NovaSelfEvolve.ReturnFacts(
                certSha256 = NovaRecovery.LINEAGE_CERT_SHA256,
                packageName = "com.nova.agent", versionCode = 189,
                versionName = "15.5.96+rb.001", apkSha256 = "apksha", receipt = null,
                apkSignatureVerified = true
            )
            check("X7.good.verified", NovaSelfEvolve.verifyReturn(good, crossing, 188).isEmpty())
            check(
                "X7.wrongSigner",
                NovaSelfEvolve.verifyReturn(good.copy(certSha256 = "ab".repeat(32)), crossing, 188)
                    .any { it.contains("not her lineage") }
            )
            check(
                "X7.unsigned",
                NovaSelfEvolve.verifyReturn(good.copy(certSha256 = null), crossing, 188)
                    .any { it.contains("no readable signing certificate") }
            )
            check(
                "X7.packageNameNoLongerBlocksReturn",
                NovaSelfEvolve.verifyReturn(good.copy(packageName = "com.example.other"), crossing, 188).isEmpty()
            )
            check(
                "X7.staleCode",
                NovaSelfEvolve.verifyReturn(good.copy(versionCode = 188), crossing, 188)
                    .any { it.contains("does not advance") }
            )
            check(
                "X7.wrongTail",
                NovaSelfEvolve.verifyReturn(good.copy(versionName = "15.5.97"), crossing, 188)
                    .any { it.contains("does not carry this crossing's stamp") }
            )
            val receipt = JSONObject()
                .put("protocol", "nova-signing/1")
                .put("receipt_type", "signing")
                .put("rebuild_id", "rb-20261129-001")
                .put("signed_apk_sha256", "apksha")
                .put("signer_cert_sha256", NovaRecovery.LINEAGE_CERT_SHA256)
                .put("version_code", 189)
            check(
                "X7.receipt.good",
                NovaSelfEvolve.verifyReturn(good.copy(receipt = receipt), crossing, 188).isEmpty()
            )
            val badReceipt = JSONObject(receipt.toString()).put("signed_apk_sha256", "other")
            check(
                "X7.receipt.hashMismatch",
                NovaSelfEvolve.verifyReturn(good.copy(receipt = badReceipt), crossing, 188)
                    .any { it.contains("receipt's signed-package hash") }
            )
        }

        // ---------- X8: the certificate reader over real bytes ----------
        if (args.size >= 6) {
            val signedApk = File(args[2])
            val expectedFp = args[3]
            val wrongApk = File(args[4])
            val v1Apk = File(args[5])
            val signedBytes = signedApk.readBytes()
            checkEq("X8.cert.v2v3", expectedFp, NovaSelfEvolve.signerCertSha256(signedBytes))
            checkEq("X8.cert.v1", expectedFp, NovaSelfEvolve.signerCertSha256(v1Apk.readBytes()))
            val wrongFp = NovaSelfEvolve.signerCertSha256(wrongApk.readBytes())
            check("X8.cert.wrongDiffers", wrongFp != null && wrongFp != expectedFp)
            checkEq(
                "X8.cert.unsigned", null,
                NovaSelfEvolve.signerCertSha256(pkg.zipBytes)
            )
            val crossing = NovaSelfEvolve.Crossing(
                rebuildId = "rb-20261129-001", buildId = "sm-20261129-001",
                composedAt = "2026-11-29 06:45", baseVersionCode = 188,
                baseVersionName = "15.5.96", requestSha256 = "r", sourcePackageSha256 = "s",
                sourcePackageBytes = 1, resultingTreeSha256 = "t", libraryTreeSha256 = "l",
                compileLeg = "PASS", status = "AWAITING_RETURN",
                returnedApkSha256 = "", verdictProblems = emptyList()
            )
            // The runner's packages are HER self-built
            // package, test-signed: package com.nova.agent,
            // code 189, name 15.5.96+rb.001 (the runner
            // asserts the badging itself before passing the
            // files in).
            val facts = NovaSelfEvolve.ReturnFacts(
                certSha256 = NovaSelfEvolve.signerCertSha256(signedBytes),
                packageName = "com.nova.agent", versionCode = 189,
                versionName = "15.5.96+rb.001",
                apkSha256 = NovaSelfEvolve.sha256Hex(signedBytes), receipt = null,
                // This fixture isolates the verdict logic; the device door
                // independently proves this flag through apksigner first.
                apkSignatureVerified = true
            )
            check(
                "X8.verdict.verified",
                NovaSelfEvolve.verifyReturn(facts, crossing, 188, expectedFp).isEmpty()
            )
            val wrongFacts = facts.copy(
                certSha256 = NovaSelfEvolve.signerCertSha256(wrongApk.readBytes()),
                apkSha256 = NovaSelfEvolve.sha256Hex(wrongApk.readBytes())
            )
            check(
                "X8.verdict.wrongSignerRefused",
                NovaSelfEvolve.verifyReturn(wrongFacts, crossing, 188, expectedFp)
                    .any { it.contains("not her lineage") }
            )
        }

        // ---------- X10: the pipeline (Part 5 as named stages) ----------
        run {
            val legs = NovaSelfEvolve.legsFor(rec)
            val preservation = NovaSelfEvolve.Preservation(
                preservedAt = "2026-11-29 06:50",
                runningVersionCode = 188,
                runningVersionName = "15.5.96",
                libraryTreeSha256 = NovaSelfMaintain.treeHash(lib),
                libraryDeskSha256 = libraryHash,
                runsOnRecord = 1,
                previousCrossing = ""
            )
            check("X10.preservation.clean", NovaSelfEvolve.preservationProblems(preservation).isEmpty())
            val crossing = NovaSelfEvolve.Crossing(
                rebuildId = "rb-20261129-001", buildId = "sm-20261129-001",
                composedAt = "2026-11-29 06:51", baseVersionCode = 188,
                baseVersionName = "15.5.96",
                requestSha256 = NovaSelfEvolve.sha256Hex(request.toString(2).toByteArray()),
                sourcePackageSha256 = NovaSelfEvolve.sha256Hex(pkg.zipBytes),
                sourcePackageBytes = pkg.zipBytes.size,
                resultingTreeSha256 = pkg.treeSha256,
                libraryTreeSha256 = libraryHash,
                compileLeg = "PASS", status = "AWAITING_RETURN",
                returnedApkSha256 = "", verdictProblems = emptyList()
            )
            val stages = NovaSelfEvolve.pipelineStages(
                rec, legs, preservation, crossing, emptyList(), true
            )
            checkEq(
                "X10.stages.order",
                NovaSelfEvolve.PIPELINE_STAGES, stages.map { it.name }
            )
            check(
                "X10.stages.allDone",
                stages.all { it.state == "DONE" }
            )
            val gatedLegs = NovaSelfEvolve.legsFor(record(secret = listOf("NovaHelper.kt: key shape")))
            val gatedStages = NovaSelfEvolve.pipelineStages(
                record(), gatedLegs, preservation, null, emptyList(), false
            )
            val testStage = gatedStages.first { it.name == "TEST" }
            val deliverStage = gatedStages.first { it.name == "DELIVER" }
            checkEq("X10.gated.testBlocked", "BLOCKED", testStage.state)
            checkEq("X10.gated.deliverBlocked", "BLOCKED", deliverStage.state)
            check("X10.gated.deliverNamesTest", deliverStage.detail.contains("TEST"))
            val unwitnessed = preservation.copy(libraryTreeSha256 = "", libraryDeskSha256 = "")
            val presStages = NovaSelfEvolve.pipelineStages(
                rec, legs, unwitnessed, crossing, emptyList(), true
            )
            checkEq(
                "X10.unwitnessed.preserveBlocked", "BLOCKED",
                presStages.first { it.name == "PRESERVE" }.state
            )
            val report = NovaSelfEvolve.pipelineReportText(rec, crossing, preservation, legs)
            check("X10.report.boundary", report.contains("I did not sign this"))
            check("X10.report.layerSort", report.contains("compiled code, the layer that lands only as an installed update"))
            check("X10.report.inPlaceNamed", report.contains("Nothing in this run is in-place material"))
            check(
                "X10.report.bothChanges",
                report.contains("com/nova/agent/NovaHelper.kt") &&
                    report.contains("res/values/strings.xml")
            )
            check("X10.report.preservedNamed", report.contains("code 188"))
            check("X10.report.crossingNamed", report.contains("rb-20261129-001"))
        }

        // ---------- X11: the self-build road's pieces ----------
        run {
            val stamped = NovaSelfEvolve.stampedManifest(manifestText, 189, "15.5.96+rb.001")
            check("X11.stamp.stands", stamped != null)
            if (stamped != null) {
                check("X11.stamp.vc", stamped.contains("android:versionCode=\"189\""))
                check("X11.stamp.vn", stamped.contains("android:versionName=\"15.5.96+rb.001\""))
                check("X11.stamp.pkgKept", stamped.contains("package=\"com.nova.agent\""))
            }
            checkEq(
                "X11.stamp.noVersionName", null,
                NovaSelfEvolve.stampedManifest("<manifest package=\"com.x\" android:versionCode=\"1\"/>", 2, "v")
            )
            checkEq(
                "X11.stamp.twiceRefused", null,
                NovaSelfEvolve.stampedManifest(
                    "<manifest android:versionCode=\"1\" android:versionCode=\"2\" android:versionName=\"a\"/>", 3, "v"
                )
            )
            val script = NovaSelfEvolve.selfBuildScript("Nova")
            for (needle in listOf(
                "APK_TOOLS_BIN", "APK_TOOLS_HOME", "aapt2", "K2JVMCompiler",
                "com.android.tools.r8.D8", "zipalign", "DONE exit=0", "DONE exit=1",
                "Nova-UNSIGNED.apk", "handoff-facts.txt", "crossing-source.zip",
                "Jetpack Compose", "AAR libraries", "native (JNI)"
            )) {
                check("X11.script.has.$needle", script.contains(needle))
            }
            for (absent in listOf("apksigner", "keystore", "jarsigner")) {
                check("X11.script.absent.$absent", !script.contains(absent))
            }
            val facts = NovaSelfEvolve.handoffFacts(
                "app=Nova\npackage=com.nova.agent\nversionCode=189\nversionName=15.5.96+rb.001\n" +
                    "file=Nova-UNSIGNED.apk\nstamp=unsigned\nsha256=abc123\nbytes=4242\n"
            )
            checkEq("X11.facts.package", "com.nova.agent", facts["package"])
            checkEq("X11.facts.sha", "abc123", facts["sha256"])
            checkEq("X11.facts.bytes", "4242", facts["bytes"])
        }

        // ---------- X12: the two layers of self-redoing ----------
        run {
            checkEq("X12.source.compiled", NovaSelfEvolve.Layer.COMPILED, NovaSelfEvolve.layerFor("com/nova/agent/NovaHelper.kt"))
            checkEq("X12.res.compiled", NovaSelfEvolve.Layer.COMPILED, NovaSelfEvolve.layerFor("res/values/strings.xml"))
            checkEq("X12.manifest.compiled", NovaSelfEvolve.Layer.COMPILED, NovaSelfEvolve.layerFor("AndroidManifest.xml"))
            checkEq("X12.doc.inPlace", NovaSelfEvolve.Layer.IN_PLACE, NovaSelfEvolve.layerFor("docs/master-law-book.md"))
            checkEq("X12.vault.inPlace", NovaSelfEvolve.Layer.IN_PLACE, NovaSelfEvolve.layerFor("vault/knowledge/trading.md"))
            checkEq("X12.tool.inPlace", NovaSelfEvolve.Layer.IN_PLACE, NovaSelfEvolve.layerFor("tools/nova-helper.sh"))
            checkEq("X12.unknown.compiled", NovaSelfEvolve.Layer.COMPILED, NovaSelfEvolve.layerFor("assets/blob.bin"))
            val inPlace = record(
                changes = listOf(
                    NovaSelfMaintain.Change("docs/notes.md", sha("a"), sha("b"), "n.diff")
                )
            )
            check(
                "X12.crossing.refusesInPlace",
                NovaSelfEvolve.crossingProblems(inPlace, inPlace.toJson())
                    .any { it.contains("in-place layer") && it.contains("do not cross") }
            )
        }

        // ---------- X9: the boundary in the new sources ----------
        run {
            val core = File(treeRoot, "project/src/com/nova/agent/NovaSelfEvolve.kt")
            val door = File(treeRoot, "project/src/com/nova/agent/NovaSelfEvolveDoor.kt")
            if (core.isFile && door.isFile) {
                val text = core.readText() + "\n" + door.readText()
                for (token in listOf("KeyStore", "apksigner", "PackageInstaller", "ACTION_INSTALL_PACKAGE", "Signature(")) {
                    check("X9.absent.$token", !text.contains(token))
                }
            } else {
                check("X9.sources.present", false)
            }
        }

        println(if (failures == 0) "ALL PASS" else "$failures FAILURES")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
