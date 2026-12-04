package com.nova.agent

import org.json.JSONObject
import java.io.File
import java.util.zip.ZipFile

/**
 * VcGatePromotionFixture — host proof for the GATE BUILD
 * (device-proof gate machinery, prepared lane on the nova1
 * frozen base, 135/15.5.43): the Nova Promotion Gate tool
 * bundle and its pin, the envelope's one statement, the
 * Kotlin family's refusal shape, and this build's own leg
 * manifest against its design (gate design sections 3, 5,
 * 6.4, 7.6, 7.7).
 *
 * The Python tool's behaviour is proven by its own suites
 * (registered beside this fixture as gate-python-suites);
 * this fixture pins the SHIPPED shape: what the build
 * carries, what it refuses to carry, and where decisions
 * may be written.
 *
 * Legs:
 *  1. BUNDLE PIN — the generated bundle (rebuilt here by
 *     the lane's own generator) hashes to exactly
 *     NovaGateToolPin's SHA-256 and VERSION, and the
 *     packaged tool source the generator read is the
 *     tree's tools/promotion-gate.
 *  2. NO REFERENCE SCRIPTS — the bundle carries neither
 *     reference script by name, and no member's text
 *     carries the reference implementation's code markers
 *     (the owner's scripts are the oracle, never shipped).
 *  3. ENVELOPE STATED ONCE — "The audit envelope of
 *     record" stands exactly once across the whole
 *     documents tree, in contracts/tool-contracts.md; no
 *     other document restates the envelope's fixed-order
 *     key list.
 *  4. DOCS LINKS — the documentation map names
 *     operations/device-proofs.md and the document stands.
 *  5. SOURCE SHAPE — decision_recorded is written in
 *     exactly one production file (NovaDeviceProofs.kt);
 *     the checker face (NovaPromotionGate.kt) never
 *     appends to the ledger; the Settings surface shows
 *     the family but never answers a decision; the gate
 *     tool leg and its unavailable state stand in
 *     NovaLinux.
 *  6. LEG MANIFEST — the lane's LEG-MANIFEST.json names
 *     exactly the design's five legs (section 7.7), each
 *     mandatory with required signals and evidence named
 *     and the not_applicable field standing, and every
 *     manifest title matches its design prose leg word
 *     for word (the freeze-time prose/manifest sameness
 *     check, run here on the host).
 *
 * Usage: VcGatePromotionFixture <tempdir> <treeDir>
 */
object VcGatePromotionFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name ${if (detail.isEmpty()) "" else "— $detail"}")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0])
        val tree = File(args[1])
        val srcDir = File(tree, "project/src/com/nova/agent")
        val docsDir = File(tree, "project/assets/docs")
        val laneRoot = tree.parentFile

        // ---- Leg 1: the bundle pin ----
        val bundleOut = File(tmp, "promotion-gate.zip")
        val gen = File(tree, "gates/gen_gate_bundle.py")
        check("l1.generator-stands", gen.isFile, gen.path)
        var genOk = false
        var genLog = ""
        try {
            val pb = ProcessBuilder(
                "python3", gen.absolutePath,
                File(tree, "tools/promotion-gate").absolutePath,
                bundleOut.absolutePath
            )
            pb.redirectErrorStream(true)
            val proc = pb.start()
            genLog = proc.inputStream.bufferedReader(Charsets.UTF_8).readText()
            genOk = proc.waitFor() == 0 && bundleOut.isFile
        } catch (e: Exception) {
            genLog = e.message ?: ""
        }
        check("l1.generator-runs", genOk, genLog.takeLast(300))
        if (genOk) {
            val sha = NovaDeviceProofs.sha256File(bundleOut) ?: ""
            check(
                "l1.pin-matches-bundle",
                sha == NovaGateToolPin.SHA256 && NovaGateToolPin.VERSION.isNotEmpty(),
                "bundle=$sha pin=${NovaGateToolPin.SHA256}"
            )
            val manifest = JSONObject(
                ZipFile(bundleOut).use { z ->
                    z.getInputStream(z.getEntry("promotion-gate/bundle-manifest.json"))
                        .readBytes().toString(Charsets.UTF_8)
                }
            )
            check("l1.manifest-version", manifest.optString("version") == NovaGateToolPin.VERSION,
                manifest.optString("version"))
        }

        // ---- Leg 2: no reference scripts in the bundle ----
        if (bundleOut.isFile) {
            val names = mutableListOf<String>()
            var markerHits = 0
            ZipFile(bundleOut).use { z ->
                val entries = z.entries()
                while (entries.hasMoreElements()) {
                    val e = entries.nextElement()
                    names.add(e.name)
                    if (!e.isDirectory) {
                        val text = z.getInputStream(e).readBytes().toString(Charsets.UTF_8)
                        for (marker in listOf("def verify_audit_log", "class GateReport", "def run_gate")) {
                            if (text.contains(marker)) markerHits++
                        }
                    }
                }
            }
            check(
                "l2.no-reference-names",
                names.none { it.endsWith("verify_promotion_gate.py") || it.endsWith("generate_device_report.py") },
                names.joinToString(",")
            )
            check("l2.no-oracle-code", markerHits == 0, "hits=$markerHits")
        }

        // ---- Leg 3: the envelope is stated once ----
        var envelopeHeads = 0
        var envelopeHome = ""
        var restatements = 0
        docsDir.walkTopDown().filter { it.isFile && it.name.endsWith(".md") }.forEach { f ->
            val text = f.readText(Charsets.UTF_8)
            val rel = f.relativeTo(docsDir).path.replace(File.separatorChar, '/')
            if (text.contains("## The audit envelope of record")) {
                envelopeHeads++
                envelopeHome = rel
            }
            if (rel != "contracts/tool-contracts.md" &&
                text.contains("`schema_version`, `timestamp`, `run_id`")
            ) {
                restatements++
            }
        }
        check("l3.envelope-once", envelopeHeads == 1 && envelopeHome == "contracts/tool-contracts.md",
            "heads=$envelopeHeads home=$envelopeHome")
        check("l3.no-restatement", restatements == 0, "restatements=$restatements")

        // ---- Leg 4: docs links ----
        val map = File(docsDir, "documentation-map.md").readText(Charsets.UTF_8)
        check("l4.map-names-device-proofs", map.contains("operations/device-proofs.md"))
        check("l4.device-proofs-stands", File(docsDir, "operations/device-proofs.md").isFile)

        // ---- Leg 5: source shape — the refusals ----
        val decisionWriters = mutableListOf<String>()
        srcDir.listFiles { f -> f.isFile && f.name.endsWith(".kt") }?.forEach { f ->
            if (f.readText(Charsets.UTF_8).contains("\"decision_recorded\"")) decisionWriters.add(f.name)
        }
        check("l5.one-decision-writer", decisionWriters == listOf("NovaDeviceProofs.kt"),
            decisionWriters.joinToString(","))
        val gateFace = File(srcDir, "NovaPromotionGate.kt").readText(Charsets.UTF_8)
        check("l5.checker-never-writes-ledger", !gateFace.contains("appendEntry") && !gateFace.contains("answerPending"))
        check(
            "l5.report-command-matches-cli",
            gateFace.contains("--json-out ${'$'}{q(reportJsonRelPath)}") &&
                !gateFace.contains("--manifest ${'$'}{q(manifestRelPath)}") &&
                gateFace.contains("reportMarkdownRelPath")
        )
        val screens = File(srcDir, "NovaScreens.kt").readText(Charsets.UTF_8)
        check("l5.settings-read-only", screens.contains("\"Device proofs\"") && !screens.contains("answerPending"))
        check("l5.no-fake-case-producer", screens.contains("does not create verification cases") && screens.contains("no shipped producer for these cases"))
        check("l5.report-reader-matches-cli-schema", screens.contains("optJSONObject(\"gate_result\")") &&
            screens.contains("report.optString(\"decision\", \"HOLD_DO_NOT_PROMOTE\")") && !screens.contains("checker_result"))
        val linux = File(srcDir, "NovaLinux.kt").readText(Charsets.UTF_8)
        check("l5.tool-leg-stands", linux.contains("ensureGateToolInstalled") && linux.contains("GATE_TOOL_UNAVAILABLE"))
        val proofs = File(srcDir, "NovaDeviceProofs.kt").readText(Charsets.UTF_8)
        check("l5.hold-wins-shape", proofs.contains("approval_actor_not_owner") && proofs.contains("SMOKE_PROVEN") && proofs.contains("chain_link_broken"))
        val caseInput = JSONObject().put("case_id", "case-1")
        val boundCase = NovaDeviceProofs.caseInputForStoredManifest(caseInput, JSONObject().put("legs", JSONArray()))
        check("l5.stored-manifest-is-referenced", boundCase.optString("leg_manifest_path") == "leg-manifest.json")
        val inlineCase = JSONObject(caseInput.toString()).put("leg_manifest", JSONObject().put("legs", JSONArray()))
        check("l5.inline-manifest-is-preserved", NovaDeviceProofs.caseInputForStoredManifest(inlineCase, JSONObject()).has("leg_manifest") &&
            !NovaDeviceProofs.caseInputForStoredManifest(inlineCase, JSONObject()).has("leg_manifest_path"))

        // ---- Leg 6: this build's leg manifest ----
        val manifestFile = File(laneRoot, "LEG-MANIFEST.json")
        check("l6.manifest-stands", manifestFile.isFile, manifestFile.path)
        val designFile = File(laneRoot, "INSPECTION-AND-DESIGN.md")
        if (manifestFile.isFile && designFile.isFile) {
            val manifest = JSONObject(manifestFile.readText(Charsets.UTF_8))
            val design = designFile.readText(Charsets.UTF_8)
            // The design's section 7.7 prose legs, numbered 1..5.
            val section = design.substringAfter("### 7.7").substringBefore("\n---")
            val proseLegs = Regex("""(?m)^\d+\.\s""").split(section)
                .drop(1)
                .map { it.replace(Regex("""\s+"""), " ").trim().trimEnd('.').replace("`", "") }
            val legs = manifest.optJSONArray("legs")
            val ids = mutableListOf<String>()
            var shapeOk = legs != null && legs.length() == 5
            var titlesOk = legs != null && proseLegs.size == 5
            if (legs != null) {
                for (i in 0 until legs.length()) {
                    val leg = legs.optJSONObject(i) ?: continue
                    ids.add(leg.optString("id"))
                    if (!leg.optBoolean("mandatory", false)) shapeOk = false
                    if ((leg.optJSONArray("required_signals")?.length() ?: 0) == 0) shapeOk = false
                    if ((leg.optJSONArray("evidence_required")?.length() ?: 0) == 0) shapeOk = false
                    if (!leg.has("not_applicable")) shapeOk = false
                    val title = leg.optString("title").replace(Regex("""\s+"""), " ").trim().trimEnd('.')
                    if (i < proseLegs.size && title != proseLegs[i]) titlesOk = false
                }
            }
            val expectedIds = listOf(
                "gate-tool-version-witness", "gate-nova-v1-device-case",
                "gate-owner-observation", "gate-decision-ledger-export",
                "gate-negative-case-holds"
            )
            check("l6.five-legs-of-record", ids == expectedIds, ids.joinToString(","))
            check("l6.leg-shape", shapeOk, "mandatory/signals/evidence/not_applicable field on all five")
            check("l6.titles-match-design-prose", titlesOk,
                "manifest titles vs INSPECTION-AND-DESIGN.md section 7.7")
        }

        println("VC-GATE-PROMOTION: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
