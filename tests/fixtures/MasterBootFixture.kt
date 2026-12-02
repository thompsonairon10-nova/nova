package com.nova.agent

import java.io.File
import java.security.MessageDigest

// VC210 §A — THE MASTER RECORD AS CORE BOOT fixture (owner
// order 2026-11-30: his Master Heart & Knowledge Record
// rides as Core Boot Context — "loads first on every turn;
// mirrored read-only in Docs/").
//
// What stands proven here:
//   - the embedded asset is his document BYTE-IDENTICAL
//     (SHA-256 equality against his file of record, not a
//     hope);
//   - the prompt head the assembly forms is the document
//     itself plus the block separator, and nothing when the
//     document did not load;
//   - in NovaContext.assemblePrompt the head append stands
//     BEFORE the AUTHORITY_CORE append — the master is the
//     first block of the assembled prompt, every turn;
//   - the Docs mirror: the asset lives under assets/docs/,
//     where the documents page's bundled walk lists it and
//     its "bundled:" road opens it read-only (text render,
//     no edit affordance in that branch);
//   - the Soul asset still stands at its pin;
//   - the permanent budget stands at its vc214 re-derived
//     value (RP-214-1; vc210 RP-210-1 and vc211 RP-211-11
//     before it).
//
// Usage: MasterBootFixture <tempdir> <tree-root> [owner-file]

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
        val ownerFile = File(
            args.getOrElse(2) {
                System.getProperty("user.home") +
                    "/workspace/your_files/Nova-Master-Heart-and-Knowledge-Record.md"
            }
        )
        val asset = File(root, "project/assets/docs/master-record.md")

        // ---------- the asset is his document, byte-identical ----------
        check("asset.exists", asset.isFile)
        check("owner-file.exists", ownerFile.isFile, ownerFile.path)
        if (asset.isFile && ownerFile.isFile) {
            val assetBytes = asset.readBytes()
            val ownerBytes = ownerFile.readBytes()
            check("asset.sha256==owner.sha256", sha256(assetBytes) == sha256(ownerBytes),
                "asset=${sha256(assetBytes)} owner=${sha256(ownerBytes)}")
            check("asset.bytes==owner.bytes", assetBytes.contentEquals(ownerBytes),
                "asset=${assetBytes.size}B owner=${ownerBytes.size}B")
        }
        check("asset.seat", NovaContext.MASTER_ASSET == "docs/master-record.md", NovaContext.MASTER_ASSET)

        // ---------- the head the assembly forms ----------
        val masterText = if (asset.isFile) asset.readText(Charsets.UTF_8) else ""
        check("head.is-document-plus-separator", NovaContext.promptHead(masterText) == masterText + "\n\n")
        check("head.empty-load-forms-nothing", NovaContext.promptHead("") == "")
        check("head.starts-with-the-document",
            NovaContext.promptHead(masterText).startsWith(masterText.lineSequence().first()))

        // ---------- the head stands first in the assembly ----------
        val ctxSrc = File(root, "project/src/com/nova/agent/NovaContext.kt").readText()
        val headAt = ctxSrc.indexOf("sb.append(promptHead(masterText(ctx)))")
        val coreAt = ctxSrc.indexOf("sb.append(NovaDocRewrite.AUTHORITY_CORE)")
        check("assembly.head-append-present", headAt >= 0)
        check("assembly.head-before-authority-core", headAt >= 0 && coreAt > headAt,
            "head=$headAt core=$coreAt")
        val assembleAt = ctxSrc.indexOf("private fun assemblePrompt")
        check("assembly.head-inside-assemblePrompt", headAt > assembleAt, "head=$headAt assemble=$assembleAt")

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
            sha256(soul.readBytes()) == "5f8372a2d978bcf40c98506a6c2c503efb9934318d612e654e702e551e8b2df0")

        // ---------- the budget stands at the re-derived value ----------
        check("budget.re-derived-98350 (RP-214-1, vc214)", NovaPermanentBudget.BUDGET_CHARS == 98_350,
            NovaPermanentBudget.BUDGET_CHARS)

        println("MASTER-BOOT: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
