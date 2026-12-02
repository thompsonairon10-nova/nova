package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * SelfMaintainFixture — host proof for the SELF-MAINTENANCE
 * lane (Master Law Book 1.0 Part 5; preparation 2026-11-23,
 * DESIGN.md in the lane record).
 *
 * The design's first question — can she compile her full
 * source on the phone — is answered NO in DESIGN §1 from
 * shipped artifacts (her pipeline refuses her own package by
 * name; the carried library excludes the generated files the
 * module references, the baked-key data twin among them; her
 * project needs AAR/R machinery her pipeline does not carry;
 * the full module does not fit the device's memory). This
 * fixture pins the workflow that ships instead:
 *
 *  M1  record round-trip + build-id monotonicity
 *  M2  closure: a closed pure-core change computes CLOSED
 *      with the exact set (same-package reference followed)
 *  M3  closure: a change importing a generated name
 *      (NovaBakedKeyData) computes OPEN_WALL naming it; a
 *      third-party import names itself too
 *  M4  the composed compile script carries her payload's real
 *      tool paths, the shipped −Xmx512M cap, and the DONE
 *      grammar (the runner then compiles M2's synthetic closed
 *      set for real at that cap — the leg's host proof)
 *  M5  harness scaffold: package derivation inside
 *      com.nova.built.selfmaintain.*; an id outside the
 *      grammar derives nothing
 *  M6  own-package refusal: com.nova.agent (and a sub-package)
 *      refused; a built-namespace target is not
 *  M7  the signing record is a constant: a tampered record
 *      fails validation; SIGNED / FROZEN statuses fail it too
 *  M8  preservation: the library hash is unchanged by work in
 *      a working copy; a record whose settle hash differs
 *      fails validation
 *  M9  gates: a planted provider-key shape is named by
 *      file + detector, its value never printed; signer
 *      material (an entry name, a concrete key body) fails;
 *      the core's own source is clean under its own scan;
 *      the name rule hits prose and spares meta/muse-ember
 *  M10 coherence: a change prepared against a stale library
 *      is named; a true change is silent; the diff
 *      regenerates byte-identically and shows the edit
 *  M11 delivery text names the candidate kind + the wall and
 *      carries no code (NovaAppBuild's D-2 guard)
 *  M12 census: a true working copy is silent against its map;
 *      a file edited behind its map is named
 *
 * Usage: SelfMaintainFixture <tempdir> <treeRoot>
 */
object SelfMaintainFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else {
            failures++
            println("FAIL $name")
        }
    }

    private fun write(root: File, rel: String, text: String): File {
        val f = File(root, rel)
        f.parentFile?.mkdirs()
        f.writeText(text, Charsets.UTF_8)
        return f
    }

    /** The synthetic carried library: two pure cores (one
     *  referencing the other by name, same package), one file
     *  importing a generated name, one importing a third-party
     *  package — plus an INDEX.md in the shipped census form,
     *  generated from the files' real hashes. */
    private fun syntheticLibrary(dir: File): File {
        val lib = File(dir, "lib")
        write(
            lib, "com/nova/agent/PureCore.kt",
            "package com.nova.agent\n\nimport java.io.File\n\n" +
                "object PureCore {\n    fun probe(f: File): String = Helper.describe(f.name)\n}\n"
        )
        write(
            lib, "com/nova/agent/Helper.kt",
            "package com.nova.agent\n\nobject Helper {\n    fun describe(s: String): String = \"helper:\" + s\n}\n"
        )
        write(
            lib, "com/nova/agent/UsesGenerated.kt",
            "package com.nova.agent\n\nimport com.nova.agent.NovaBakedKeyData\n\n" +
                "object UsesGenerated {\n    fun key(): String = NovaBakedKeyData.KEY\n}\n"
        )
        write(
            lib, "com/nova/agent/UsesGson.kt",
            "package com.nova.agent\n\nimport com.google.gson.Gson\n\n" +
                "object UsesGson {\n    fun make(): Gson = Gson()\n}\n"
        )
        // INDEX.md in the shipped form: path | bytes | lines | sha256 | header
        // (INDEX.md's own row is presence-only — "-" — as in the shipped index.)
        val hashes = NovaSelfMaintain.treeHashes(lib)
        val sb = StringBuilder("# synthetic library index\n\n")
        sb.append("INDEX.md | 0 | 0 | - | synthetic\n")
        for ((path, sha) in hashes) {
            val f = File(lib, path)
            val bytes = f.length()
            val lines = f.readText(Charsets.UTF_8).lines().size
            sb.append(path).append(" | ").append(bytes).append(" | ")
                .append(lines).append(" | ").append(sha).append(" | synthetic\n")
        }
        write(lib, "INDEX.md", sb.toString())
        return lib
    }

    private fun baseRecord(
        buildId: String = "sm-20261123-001",
        libHash: String = "abc123",
        status: String = "CANDIDATE_SOURCE_ONLY",
        candidateKind: String = "SOURCE_PACKAGE",
        candidatePackage: String = "",
        verdict: String = "OPEN_WALL",
        unresolved: List<Pair<String, String>> = listOf("com.nova.agent.NovaBakedKeyData" to "com/nova/agent/UsesGenerated.kt")
    ): NovaSelfMaintain.Record = NovaSelfMaintain.Record(
        buildId = buildId,
        openedAt = "2026-11-23T16:20:00",
        settledAt = "2026-11-23T16:31:00",
        baseVersionCode = 155,
        baseVersionName = "15.5.63",
        sourceMarker = "155:deadbeef:",
        libraryHashAtOpen = libHash,
        libraryHashAtSettle = libHash,
        changeSourceKind = "diagnosis",
        changeSourceRef = "diag-0001",
        changeSourceText = "the probe named the wall instead of settling",
        changes = listOf(
            NovaSelfMaintain.Change(
                "com/nova/agent/PureCore.kt", "a".repeat(64), "b".repeat(64), "PureCore.kt.diff"
            )
        ),
        compileVerdict = verdict,
        compileFiles = listOf("com/nova/agent/Helper.kt", "com/nova/agent/PureCore.kt"),
        compileUnresolved = unresolved,
        secretFindings = emptyList(),
        signerFindings = emptyList(),
        nameFindings = emptyList(),
        censusProblems = emptyList(),
        candidateKind = candidateKind,
        candidatePath = "candidate/candidate.zip",
        candidateSha = "c".repeat(64),
        candidatePackage = candidatePackage,
        candidateKeyFingerprint = "",
        status = status
    )

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0])
        val tree = File(args[1])
        tmp.mkdirs()
        val lib = syntheticLibrary(File(tmp, "synthetic"))

        // ---- M1: record round-trip + build ids ----
        run {
            val rec = baseRecord()
            val back = NovaSelfMaintain.Record.fromJson(rec.toJson())
            check("M1 round-trip", back == rec)
            check("M1 valid record validates clean", NovaSelfMaintain.validateRecord(rec.toJson()).isEmpty())
            val records = File(tmp, "records")
            listOf("sm-20261123-001", "sm-20261123-003", "sm-20261122-009", "notes").forEach {
                File(records, it).mkdirs()
            }
            check("M1 next id", NovaSelfMaintain.nextBuildId(records, "20261123") == "sm-20261123-004")
            check("M1 first id of a day", NovaSelfMaintain.nextBuildId(records, "20261124") == "sm-20261124-001")
            check("M1 seq", NovaSelfMaintain.buildSeq("sm-20261123-004") == 4)
        }

        // ---- M2: closed closure ----
        run {
            val c = NovaSelfMaintain.closureFor(lib, listOf("com/nova/agent/PureCore.kt"))
            check("M2 closed", c.closed)
            check(
                "M2 exact set",
                c.files == listOf("com/nova/agent/Helper.kt", "com/nova/agent/PureCore.kt")
            )
            check("M2 no unresolved", c.unresolved.isEmpty())
        }

        // ---- M3: open closures name their walls ----
        run {
            val g = NovaSelfMaintain.closureFor(lib, listOf("com/nova/agent/UsesGenerated.kt"))
            check("M3 generated name opens the wall", !g.closed)
            check(
                "M3 generated name named",
                g.unresolved.any { it.first == "com.nova.agent.NovaBakedKeyData" && it.second == "com/nova/agent/UsesGenerated.kt" }
            )
            val t = NovaSelfMaintain.closureFor(lib, listOf("com/nova/agent/UsesGson.kt"))
            check("M3 third-party opens the wall", !t.closed)
            check("M3 third-party named", t.unresolved.any { it.first == "com.google.gson.Gson" })
        }

        // ---- M4: the compile script's load-bearing lines ----
        run {
            val s = NovaSelfMaintain.compileScript("sm-20261123-001", "/data/home/selfmaintain/sm-20261123-001/work")
            check("M4 tools path", s.contains("opt/android"))
            check("M4 platform jar", s.contains("platforms/android-35/android.jar"))
            check("M4 compiler jar", s.contains("kotlin/lib/kotlin-compiler.jar"))
            check("M4 shipped cap", s.contains("-Xmx512M"))
            check("M4 daemon off", s.contains("-Dkotlin.daemon.enabled=false"))
            check("M4 list input", s.contains("compile-list.txt"))
            check("M4 DONE grammar", s.contains("DONE exit=0") && s.contains("DONE exit=1"))
        }

        // ---- M5: harness scaffold ----
        run {
            val files = NovaSelfMaintain.harnessProjectFiles(
                "sm-20261123-004", "15.5.63", listOf("head line"), null
            )
            check("M5 files produced", files != null)
            if (files != null) {
                val manifest = files["AndroidManifest.xml"] ?: ""
                check(
                    "M5 package inside the built namespace",
                    manifest.contains("package=\"com.nova.built.selfmaintain.sm20261123004\"")
                )
                check("M5 versionCode is the seq", manifest.contains("android:versionCode=\"4\""))
                check(
                    "M5 marker shape",
                    (files["nova-apk.project"] ?: "").contains("shape=selfmaintain-candidate")
                )
                check(
                    "M5 harness source present",
                    files.keys.any { it.endsWith("MainActivity.kt") }
                )
            }
            check("M5 bad id derives nothing", NovaSelfMaintain.harnessPackageFor("../evil") == null)
            check("M5 short date derives nothing", NovaSelfMaintain.harnessPackageFor("sm-2026112-004") == null)
            check(
                "M5 smoke variant composes the reflective call",
                NovaSelfMaintain.harnessActivitySource(
                    "com.nova.built.selfmaintain.sm20261123004", "sm-20261123-004",
                    listOf("h"), "com.nova.agent.PureCore.probe"
                ).contains("Class.forName(\"com.nova.agent.PureCore\")")
            )
        }

        // ---- M6: own-package refusal ----
        run {
            check("M6 own package refused", NovaSelfMaintain.refuseOwnPackage("com.nova.agent") != null)
            check("M6 own sub-package refused", NovaSelfMaintain.refuseOwnPackage("com.nova.agent.lab") != null)
            check("M6 built namespace allowed", NovaSelfMaintain.refuseOwnPackage("com.nova.built.selfmaintain.sm1") == null)
            check("M6 other apps allowed", NovaSelfMaintain.refuseOwnPackage("com.example.app") == null)
        }

        // ---- M7: the signing record + status fence ----
        run {
            val rec = baseRecord()
            val tampered = JSONObject(rec.toJson().toString())
            tampered.put("signingRecord", "Signed by Nova herself on-device.")
            check(
                "M7 tampered signing record refused",
                NovaSelfMaintain.validateRecord(tampered).any { it.contains("signing record") }
            )
            val frozen = JSONObject(rec.toJson().toString())
            frozen.put("status", "FROZEN")
            check(
                "M7 FROZEN refused",
                NovaSelfMaintain.validateRecord(frozen).any { it.contains("status") }
            )
            val signed = JSONObject(rec.toJson().toString())
            signed.put("status", "SIGNED")
            check(
                "M7 SIGNED refused",
                NovaSelfMaintain.validateRecord(signed).any { it.contains("status") }
            )
            val ownPkg = JSONObject(rec.toJson().toString())
            ownPkg.put("candidatePackage", "com.nova.agent")
            check(
                "M7 own-package candidate refused",
                NovaSelfMaintain.validateRecord(ownPkg).any { it.contains("own package") }
            )
        }

        // ---- M8: preservation ----
        run {
            val before = NovaSelfMaintain.treeHash(lib)
            val work = File(tmp, "workcopy")
            lib.copyRecursively(work, overwrite = true)
            val edited = File(work, "com/nova/agent/PureCore.kt")
            edited.writeText(edited.readText(Charsets.UTF_8) + "\n// a prepared change\n", Charsets.UTF_8)
            check("M8 library hash unchanged by working-copy work", NovaSelfMaintain.treeHash(lib) == before)
            val bad = JSONObject(baseRecord(libHash = before).toJson().toString())
            bad.put("libraryHashAtSettle", "0".repeat(64))
            check(
                "M8 moved library fails validation",
                NovaSelfMaintain.validateRecord(bad).any { it.contains("preservation") }
            )
        }

        // ---- M9: the gates ----
        run {
            val key = "sk-or-" + "Ab3dEf5hIjKlMnOpQrStUvWx"
            val findings = NovaSelfMaintain.secretFindings(
                mapOf("com/nova/agent/Leaky.kt" to "package com.nova.agent\n\nval k = \"$key\"\n")
            )
            check("M9 secret named", findings.any { it.contains("OpenRouter API key") && it.contains("Leaky.kt") })
            check("M9 value never printed", findings.none { it.contains(key) })

            val dirty = File(tmp, "dirtywork")
            write(dirty, "com/nova/agent/Ok.kt", "package com.nova.agent\n")
            write(dirty, "stolen.keystore", "not a real keystore")
            val body = "-----BEGIN " + "PRIVATE KEY-----\n" +
                "MIIEvwIBADANBgkqhkiG9w0BAQEFAASC".repeat(3) + "\n-----END " + "PRIVATE KEY-----\n"
            write(dirty, "com/nova/agent/Body.kt", "package com.nova.agent\n\nval b = \"\"\"\n$body\"\"\"\n")
            val sf = NovaSelfMaintain.signerFindings(dirty)
            check("M9 signer entry named", sf.any { it.contains("stolen.keystore") })
            check("M9 key body named", sf.any { it.contains("Body.kt") })

            // The core's own source under its own scan: the
            // needle is composed from fragments, so no concrete
            // body stands in it.
            val coreFile = File(tree, "project/src/com/nova/agent/NovaSelfMaintain.kt")
            val coreDir = File(tmp, "corescan")
            write(coreDir, "NovaSelfMaintain.kt", coreFile.readText(Charsets.UTF_8))
            check("M9 core clean under its own signer scan", NovaSelfMaintain.signerFindings(coreDir).isEmpty())

            val prose = NovaSelfMaintain.nameRuleFindings(
                mapOf("A.kt" to "package com.nova.agent\n// written by Claude\n")
            )
            check("M9 name rule hits prose", prose.size == 1 && prose[0].contains("A.kt:2"))
            val functional = NovaSelfMaintain.nameRuleFindings(
                mapOf("B.kt" to "package com.nova.agent\nval head = \"meta/muse-ember\"\n")
            )
            check("M9 name rule spares functional names", functional.isEmpty())
        }

        // ---- M10: coherence + diff ----
        run {
            val work = File(tmp, "coherence-work")
            lib.copyRecursively(work, overwrite = true)
            val target = "com/nova/agent/PureCore.kt"
            val beforeText = File(lib, target).readText(Charsets.UTF_8)
            val afterText = beforeText.replace("\"helper:\"", "\"helper v2:\"")
            // afterText differs only if Helper's text changed — edit PureCore itself:
            val editedText = beforeText.replace("Helper.describe(f.name)", "Helper.describe(f.name).uppercase()")
            File(work, target).writeText(editedText, Charsets.UTF_8)
            val change = NovaSelfMaintain.Change(
                path = target,
                beforeSha = NovaSelfMaintain.sha256Hex(beforeText.toByteArray(Charsets.UTF_8)),
                afterSha = NovaSelfMaintain.sha256Hex(editedText.toByteArray(Charsets.UTF_8)),
                diffName = "PureCore.kt.diff"
            )
            check(
                "M10 true change is coherent",
                NovaSelfMaintain.changeCoherenceProblems(lib, work, listOf(change)).isEmpty()
            )
            val stale = change.copy(beforeSha = "0".repeat(64))
            check(
                "M10 stale before-hash named",
                NovaSelfMaintain.changeCoherenceProblems(lib, work, listOf(stale))
                    .any { it.contains("before-hash") }
            )
            val d1 = NovaSelfMaintain.unifiedDiff(target, beforeText, editedText)
            val d2 = NovaSelfMaintain.unifiedDiff(target, beforeText, editedText)
            check("M10 diff regenerates byte-identically", d1 == d2)
            check(
                "M10 diff shows the edit",
                d1.contains("-") && d1.lines().any { it.startsWith("+") && it.contains("uppercase()") } &&
                    d1.lines().any { it.startsWith("-") && it.contains("Helper.describe") }
            )
            check("M10 unused var quiet", afterText.isNotEmpty())
        }

        // ---- M11: delivery text ----
        run {
            val rec = baseRecord()
            val text = NovaSelfMaintain.deliveryText(rec)
            check("M11 names the kind", text.contains("candidate source package"))
            check("M11 names the wall", text.contains("NovaBakedKeyData"))
            check("M11 no code in delivery", NovaAppBuild.chatCodeFindings(text).isEmpty())
            val apkRec = baseRecord(
                status = "CANDIDATE_READY", candidateKind = "TEST_APK",
                candidatePackage = "com.nova.built.selfmaintain.sm20261123001",
                verdict = "CLOSED_PASS", unresolved = emptyList()
            )
            check("M11 apk record validates", NovaSelfMaintain.validateRecord(apkRec.toJson()).isEmpty())
            check(
                "M11 apk delivery names the test package",
                NovaSelfMaintain.deliveryText(apkRec).contains("candidate test package")
            )
        }

        // ---- M12: census ----
        run {
            check("M12 true copy is silent", NovaSelfMaintain.censusProblems(lib).isEmpty())
            val corrupt = File(tmp, "corruptlib")
            lib.copyRecursively(corrupt, overwrite = true)
            val f = File(corrupt, "com/nova/agent/Helper.kt")
            f.writeText(f.readText(Charsets.UTF_8) + "\n// edited behind the map\n", Charsets.UTF_8)
            check(
                "M12 edited file named by the census",
                NovaSelfMaintain.censusProblems(corrupt).any { it.contains("Helper.kt") }
            )
        }

        println(if (failures == 0) "SELF-MAINTAIN: ALL PASS" else "SELF-MAINTAIN: $failures FAILURE(S)")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
