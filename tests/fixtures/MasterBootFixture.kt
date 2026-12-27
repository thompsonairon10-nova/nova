package com.nova.agent

import java.io.File
import java.security.MessageDigest

/**
 * MasterBootFixture — the master-prompt boot seam, MODERNIZED
 * 2026-12-22 to the current tree.
 *
 * Evolution of record (c8019d6, 2026-12-05: "Align Nova prompts
 * with Soul and remove master prompt"): the MASTER PROMPT left
 * the assembly — NovaContext carries no MASTER_ASSET, no
 * promptHead seam, and the assembled prompt opens on the
 * AUTHORITY CORE + her soul-aligned identity. The carried
 * master-record.md asset stands as a READ-ONLY DOCUMENT of
 * record (the generated document catalog serves it through the
 * bundled read-only road; no boot assembly consumes it). The
 * former master-head assertions stand below as RETIREMENT
 * PINS; the ACTIVE seams keep real coverage:
 *  - the Docs mirror: the bundled walk lists the master as a
 *    document, served read-only (no edit field, no save
 *    action);
 *  - her Soul stands at its pin;
 *  - the permanent budget stands at its vc214 re-derived
 *    value (RP-214-1).
 *
 * Usage: MasterBootFixture <tempdir> <tree-root>
 */
object MasterBootFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, ok: Boolean, detail: Any? = "") {
        if (ok) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it) }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args.getOrElse(1) { "." })
        val asset = File(root, "project/assets/docs/master-record.md")

        // ---------- the master prompt is retired from the assembly (c8019d6) ----------
        val ctxSrc = File(root, "project/src/com/nova/agent/NovaContext.kt").readText()
        check("master.prompt-retired-no-asset-seat",
            !ctxSrc.contains("MASTER_ASSET") && !ctxSrc.contains("docs/master-record.md"),
            "NovaContext carries no master asset seat")
        check("master.prompt-retired-no-head-seam",
            !ctxSrc.contains("promptHead") && !ctxSrc.contains("masterText"),
            "no promptHead seam stands in the assembly")
        check("master.prompt-retired-assembly-opens-on-authority-core",
            ctxSrc.contains("sb.append(NovaDocRewrite.AUTHORITY_CORE)") &&
                ctxSrc.indexOf("sb.append(NovaDocRewrite.AUTHORITY_CORE)") ==
                ctxSrc.indexOf("sb.append(", ctxSrc.indexOf("fun gov(")),
            "the assembly opens on the AUTHORITY CORE")

        // ---------- the master document stands, served read-only ----------
        check("asset.exists", asset.isFile)
        if (asset.isFile) {
            val sha = sha256(asset.readBytes())
            check("asset.sha256==catalog.sha256",
                sha == "1d8caecc27701e18602e6a1bf8bf02fc5c769c308015c91ebfbe9961325fe8a2", sha)
        }
        val catalogSrc = File(root, "project/src/com/nova/agent/NovaGeneratedDocumentCatalog.kt").readText()
        check("asset.served-by-catalog",
            catalogSrc.contains("\"project/assets/docs/master-record.md\""),
            "the generated document catalog serves the master document")

        // ---------- the Docs mirror (bundled walk + read-only road) ----------
        val docsDir = File(root, "project/assets/docs")
        val walked = mutableListOf<String>()
        fun walk(dir: File, prefix: String) {
            for (e in dir.listFiles()?.sortedBy { it.name } ?: emptyList()) {
                val path = if (prefix.isEmpty()) e.name else "$prefix/${e.name}"
                if (e.isDirectory) walk(e, path)
                else if (e.name.endsWith(".md")) walked.add(path)
            }
        }
        walk(docsDir, "")
        check("docs.walk-lists-the-master", "master-record.md" in walked, walked.toString())
        val screens2 = File(root, "project/src/com/nova/agent/NovaScreens2.kt").readText()
        val bundledStart = screens2.indexOf("if (arg.startsWith(\"bundled:\"))")
        val bundledEnd = screens2.indexOf("if (arg.isEmpty())", bundledStart)
        val bundledBranch = if (bundledStart >= 0 && bundledEnd > bundledStart) screens2.substring(bundledStart, bundledEnd) else ""
        check("docs.bundled-branch-found", bundledBranch.isNotEmpty())
        check("docs.bundled-branch-reads-the-asset",
            bundledBranch.contains("NovaContext.assetText(act, \"docs/\$name\")"))
        check("docs.bundled-branch-is-read-only",
            !bundledBranch.contains("styledInput") && !bundledBranch.contains("actionButton"),
            "no edit field and no save action in the bundled branch")

        // ---------- the Soul stands at its pin ----------
        val soul = File(root, "project/assets/docs/prompts/soul.md")
        check("soul.pin", soul.isFile &&
            sha256(soul.readBytes()) == "0d92978ae6a2f02deaf746b3fa535894bc17a987168c67df427e04a2de8e1bb3")

        // ---------- the budget stands at the re-derived value ----------
        check("budget.re-derived-98350 (RP-214-1, vc214)", NovaPermanentBudget.BUDGET_CHARS == 98_350,
            NovaPermanentBudget.BUDGET_CHARS)

        println("MASTER-BOOT: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
