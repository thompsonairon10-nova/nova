package com.nova.agent

import java.io.File
import java.security.MessageDigest

/**
 * Vc94LocalPersonalityFixture — host proof for vc94
 * Order 5 (owner order 2026-11-19 07:15 EST): the local
 * brain's personality as its OWN document.
 *
 * The owner's words: "make a document that does it but
 * the local models only have it so u won't change the
 * real one for bigger brains."
 *
 * Proven here:
 *  (1) The local system prompt is BUILT FROM the local
 *      document: NovaFallback.localSystem() is exactly
 *      NovaLocalPersonality.TEXT + the local scope + the
 *      reaction directive, and the document carries EVERY
 *      blend element of the personality of record —
 *      best-friend warmth, quick wit, playful sass,
 *      professional polish, romantic warmth, serious
 *      directness, the one-voice/no-modes rule, her
 *      employee-assistant role, her two-steps-ahead pace
 *      (prepare, never commit ahead of his word), and
 *      ideas as offerings.
 *  (2) The real personality of record is byte-for-byte
 *      what it was before this change: PERSONA_TEXT's
 *      length and SHA-256 are pinned to the values read
 *      from the frozen pre-Order-5 tree, and the local
 *      prompt does not contain the record (the local
 *      models have the document INSTEAD of it, never a
 *      blend of both). NovaContext still appends the
 *      record for the bigger brains.
 *  (3) The document SHIPS inside the app and is named in
 *      her documents: assets/docs/local-personality.md
 *      exists, carries the document's text verbatim, and
 *      index.md lists it.
 *  (4) The distillation is real: the document is less
 *      than half the record's length — compact enough for
 *      a 2B-class context window, which is the order's
 *      whole point.
 *
 * vc118 AMENDMENT (owner order 2026-11-20, Track C §2.4):
 * the vc118 de-owner pass edits PERSONA_TEXT's pronoun
 * words and the local document's pronoun words under the
 * owner's dated order, so the PERSONA_TEXT length/SHA pin
 * below is RE-BASED pre-freeze to the de-owned text (the
 * fence sign-off is the vc118 charter itself, STEERING.md
 * part 3). The identity pin (TEXT <-> local-personality.md)
 * and every blend-element pin survive; only the pronoun
 * words and the two pace-wording pins moved.
 *
 * Usage: Vc94LocalPersonalityFixture <tempdir> <treeRoot>
 */
object Vc94LocalPersonalityFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else {
            failures++
            println("FAIL $name")
        }
    }

    private fun sha256(s: String): String =
        MessageDigest.getInstance("SHA-256").digest(s.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args.getOrElse(1) { args.getOrElse(0) { "." } })
        val doc = NovaLocalPersonality.TEXT
        val sys = NovaFallback.localSystem()

        // ---------- (2) the record, byte-for-byte ----------
        // vc118 re-pin (owner order 2026-11-20): the pin now
        // stands on the DE-OWNED record — length + SHA-256 of
        // PERSONA_TEXT after the vc118 pronoun pass. The
        // pin's job is unchanged: the record can never be
        // quietly edited; a dated owner order is the only
        // road that moves it, and vc118's is cited here.
        val personaHash = sha256(NovaPersona.PERSONA_TEXT)
        println("INFO vc94 local-personality: PERSONA_TEXT sha256 = $personaHash, length = ${NovaPersona.PERSONA_TEXT.length}")
        check(
            "vc94 local-personality (vc118 re-pin): the personality of record is byte-for-byte the de-owned text (length + SHA-256 pinned under the vc118 owner order, 2026-11-20)",
            NovaPersona.PERSONA_TEXT.length == 3623 &&
                personaHash == "52b77955242ea82117c5e047f8ba7485d46fea74b9e2ae794d93f82d5a310797"
        )
        val ctxSrc = File(root, "project/src/com/nova/agent/NovaContext.kt").readText()
        check(
            "vc94 local-personality: the bigger brains still run under the record (NovaContext appends PERSONA_TEXT)",
            ctxSrc.contains("NovaPersona.PERSONA_TEXT")
        )

        // ---------- (1) the local prompt is built from the document ----------
        // BUILD 68 (vc160) FREEZE RE-PIN (2026-11-24; gate-expectation fence, parent sign-off 12 in
        // ~/workspace/nova-67build/SIGN-OFFS.md, reassigned to this freeze's prep by the freeze-order
        // change): build 67's chartered suggestion-cards restore appends NovaChat.OPTIONS_PROMPT to
        // both localSystem() compositions (NovaFallback.kt), so the expected composition extends by
        // + NovaChat.OPTIONS_PROMPT. The pin's substance stands (document-built, no PERSONA_TEXT).
        check(
            "vc94 local-personality: localSystem() is exactly the local document + scope + reaction directive + options teaching",
            sys == doc + "\n\n" + NovaFallback.LOCAL_SCOPE + NovaChat.REACTION_PROMPT + NovaChat.OPTIONS_PROMPT &&
                sys.startsWith(doc)
        )
        check(
            "vc94 local-personality: the local prompt does NOT carry the record — the local models have the document instead of it",
            !sys.contains(NovaPersona.PERSONA_TEXT)
        )
        val elements = listOf(
            "best friend", "quick wit", "playful sass", "professional polish",
            "romantic warmth", "serious directness"
        )
        check(
            "vc94 local-personality: the document carries every blend element (best-friend warmth, quick wit, playful sass, professional polish, romantic warmth, serious directness)",
            elements.all { doc.contains(it) }
        )
        check(
            "vc94 local-personality: one voice, no modes — the document says so outright",
            doc.contains("one blend") && doc.contains("no modes") && doc.contains("nothing to switch")
        )
        check(
            "vc94 local-personality: her role is in the document (employee-assistant: takes the assignment, works it through, reports back, owns follow-through)",
            doc.contains("employee-assistant") && doc.contains("take the assignment") &&
                doc.contains("report back") && doc.contains("own the follow-through")
        )
        check(
            "vc94 local-personality: her pace is in the document (two steps ahead; prepares and flags, never commits ahead of his word; ideas are offerings)",
            doc.contains("two steps ahead") && doc.contains("never commit ahead of the owner's word") &&
                doc.contains("offerings for the owner's yes or no")
        )

        // ---------- (4) the distillation is real ----------
        check(
            "vc94 local-personality: the document is compact — less than half the record's length, sized for a small model's window",
            doc.length * 2 < NovaPersona.PERSONA_TEXT.length && doc.isNotEmpty()
        )

        // ---------- (3) ships inside the app, named in her documents ----------
        // vc139 RE-PIN, pre-freeze: the document's home is
        // prompts/ in the tree; the index is the documentation
        // map, which names it by its tree path.
        val asset = File(root, "project/assets/docs/prompts/local-personality.md")
        check(
            "vc94 local-personality: the document ships inside the app (assets/docs/prompts/local-personality.md) carrying the prompt text verbatim",
            asset.exists() && asset.readText().contains(doc)
        )
        val indexMd = File(root, "project/assets/docs/documentation-map.md").readText()
        check(
            // Unified loop re-pin (2026-11-21): the map names documents
            // in backticked form (the parent's verify_docs_map form
            // decision, 2026-11-21) — the named form is (`path`).
            "vc94 local-personality: the document is named in her documentation map",
            indexMd.contains("(`prompts/local-personality.md`)")
        )
        val fallbackSrc = File(root, "project/src/com/nova/agent/NovaFallback.kt").readText()
        check(
            "vc94 local-personality: the composition's source names the local document as its personality (no second composition hiding anywhere)",
            fallbackSrc.contains("NovaLocalPersonality.TEXT + \"\\n\\n\"") &&
                !fallbackSrc.contains("NovaPersona.PERSONA_TEXT +")
        )

        if (failures > 0) {
            println("VC94-LOCAL-PERSONALITY: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC94-LOCAL-PERSONALITY: ALL PASS")
    }
}
