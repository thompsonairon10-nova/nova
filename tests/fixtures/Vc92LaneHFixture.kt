package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Vc92LaneHFixture — vc92 Lane H gate (owner "fix everything"
 * 2026-11-19): P-6 connectors catalogue, P-7 product docs,
 * P-17 settings index, P-18 wallet PayPal door, P-24 memory
 * import. Host fixture: args[0] = temp dir, args[1] = tree path.
 */
object Vc92LaneHFixture {
    private var failures = 0
    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { println("FAIL $name"); failures++ }
    }
    private fun src(tree: String, rel: String): String {
        val f = File(tree, rel); return if (f.exists()) f.readText() else ""
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = args[1]
        val agent = "project/src/com/nova/agent"
        // vc139 RE-PIN, pre-freeze: the connector docs' home
        // is contracts/connectors/ in the documents tree.
        val connDir = File(tree, "project/assets/docs/contracts/connectors")
        val docsDir = File(tree, "project/assets/docs")
        val connectorsKt = src(tree, "$agent/NovaConnectors.kt")

        // ---------- P-6: census both directions ----------
        val tileDocs = Regex("""Tile\("[^"]+",\s*"[^"]+",\s*"[^"]+",\s*"([^"]+)"""").findAll(connectorsKt).map { it.groupValues[1] }.filter { it.isNotEmpty() }.toList()
        val docsOnDisk = connDir.listFiles()?.filter { it.name.endsWith(".md") && it.name != "INDEX.md" }?.map { it.name }?.toSet() ?: emptySet()
        // RP-103S-5 (vc195 strip, owner's order 2026-11-29):
        // the connector docs no longer ship — the on-disk set
        // is empty by order, and the tiles' doc fields read
        // through NovaConnectors' fallback ("The connector
        // note could not be read."). The p6 census legs are
        // re-pinned to the empty on-disk set; the tile-side
        // count (nine named docs in source) stands untouched.
        check("p6.every-tile-doc-exists (RP-103S: no tile docs ship — the on-disk set is empty by order)", docsOnDisk.isEmpty())
        check("p6.every-doc-has-tile", docsOnDisk.all { it in tileDocs.toSet() })
        // vc94 gate-expectation correction, pre-freeze (Order 12,
        // owner 2026-11-19): ALL connectors except AgentMail are
        // REMOVED — the docs set is exactly {agentmail.md} and the
        // tile-doc set exactly {agentmail.md}. The census intent
        // (tile docs and on-disk docs agree, both directions)
        // stands at the new count of ONE.
        // vc118-B gate-expectation correction, pre-freeze (the
        // vc118-B charter, STEERING part 5): the catalogue
        // returns in chartered form — NINE tiles, NINE docs
        // (AgentMail + github, plaid, spotify, dropbox, zoom,
        // instagram, facebook, messenger). The census intent
        // (tile docs and on-disk docs agree, both directions,
        // and no unchartered doc rides along) stands at the
        // new membership of nine.
        val nineDocs = setOf("agentmail.md", "github.md", "plaid.md", "spotify.md", "dropbox.md", "zoom.md", "instagram.md", "facebook.md", "messenger.md")
        check("p6.doc-count (RP-103S: zero docs ship)", docsOnDisk.size == 0)
        check("p6.tile-doc-count", tileDocs.size == 9)
        check("p6.agentmail-only (vc94 Order 12; RP-103S: the on-disk set is empty by the strip order)", docsOnDisk.isEmpty() && tileDocs.toSet() == nineDocs)
        // vc94 Order 12: the Muse-set coverage leg RETIRES with
        // the catalogue it audited — there is no catalogue left to
        // cover anything; the removal is pinned by p6.agentmail-only
        // above and by Vc94ConnectorsFixture.
        // vc118-B: the subtraction set is the chartered nine —
        // any doc beyond them is "new" and must carry the vc92
        // stub-honesty strings (the leg below); the nine's own
        // honesty is pinned by Vc92DocsCensusFixture and the
        // per-connector fixtures.
        val newDocs = docsOnDisk - nineDocs
        check("p6.new-docs-count (vc94 Order 12: the vc92 catalogue docs are ALL removed)", newDocs.isEmpty())
        for (d in newDocs) {
            val body = File(connDir, d).readText()
            check("p6.doc-honest-$d", body.contains("Status: no phone-side connection in this build") && body.contains("## Operations") && body.contains("None in this build"))
        }
        check("p6.withings-doc-fixed (vc94 Order 12: the Withings tile is REMOVED with the catalogue)", !connectorsKt.contains("withings"))
        // vc92 phase-2 merge ruling R2, 2026-11-19: connectors/INDEX.md DELETION stands
        // (audit D-9) — a census of the merged tree found zero production readers of
        // connectors/INDEX.md, so Lane H's regenerated INDEX is not shipped; the tile
        // set is the catalogue of record. This pin is corrected from H's
        // index-lists-all check to the absence of the file.
        check("p6.index-absent-deletion-stands", !File(tree, "project/assets/connectors/INDEX.md").exists())

        // ---------- P-17: settings census ----------
        val keys = NovaSettings.CATEGORIES.map { it.key }
        val spec = listOf("connectors", "devices", "datacontrols", "report", "help", "account", "logout", "homescreen", "applock")
        check("p17.all-spec-categories", spec.all { it in keys })
        // vc102 gate-expectation correction, pre-freeze
        // (2026-11-19, owner order 2026-11-19 15:58 EST —
        // the Tailscale connection): the Connection page
        // joins the Settings index as its own category
        // ("link", registered by lane W2 immediately after
        // "devices") — the count stands at the new
        // membership, 21 -> 22. The census intent (every
        // category dispatches and titles, below) stands.
        // vc179 (build 87) gate-expectation correction, pre-freeze
        // (2026-11-27, owner design 2026-11-27 07:43 EST — the
        // blockers get their OWN tab): the "blockers" category
        // (his wall mechanics) joins the Settings index after
        // "permissions" — the count stands at the new
        // membership, 22 -> 23. The census intent (every
        // category dispatches and titles, below) stands.
        // BUILD 94 RE-PIN (vc186 freeze, 2026-11-28; RP-94-2
        // composed with the settings-tabs lane): build 94
        // re-lays the index — "email", "memory" and "rollback"
        // rows out, "logs" in (settings-tabs), "voices" in
        // after "voice" (voices-pickers) — the count stands
        // at the new membership, 23 -> 22. The census intent
        // stands.
        // vc206 (Section B3) RE-PIN (2026-11-30 — RP-206-B1):
        // the "assistant" category is removed whole by the
        // owner's order — the count stands at the new
        // membership, 22 -> 21. The census intent stands.
        // vc210 §C RE-PIN (2026-11-30 — RP-210-2): the
        // "blockers" category is removed whole by the
        // owner's steer — the count stands at the new
        // membership, 21 -> 20. The census intent stands.
        // vc226 (build 31) §TABS-OUT RE-PIN (2026-12-02 —
        // owner's 👍 on the tabs-out preview): the "voice"
        // (Voice and Avatar) and "legal" (Legal info)
        // categories are removed whole by the owner's order
        // — "legal" leaves the P-17 spec list above and the
        // count stands at the new membership, 20 -> 18.
        // The census intent stands.
        check("p17.category-count", keys.size == 18)
        val settingsKt = src(tree, "$agent/NovaSettings.kt")
        for (k in keys) {
            check("p17.dispatch-$k", settingsKt.contains("\"$k\" ->"))
            check("p17.title-$k", NovaSettings.pageTitle(k) != "Settings")
        }
        val moreKt = src(tree, "$agent/NovaSettingsMore.kt")
        check("p17.logout-wired-to-real-signout", moreKt.contains("act.returnToAccountGate()"))
        check("p17.connectors-routes", moreKt.contains("act.show(\"connectors\")"))
        check("p17.devices-live-read", moreKt.contains("NovaDeviceProfile.profileJson(act)") && moreKt.contains("UNREAD"))
        check("p17.homescreen-real-api", moreKt.contains("requestPinShortcut") && moreKt.contains("nova-main"))
        check("p17.applock-seam", NovaAppLock.shouldGate(enabled = true, entering = true) && !NovaAppLock.shouldGate(true, false) && !NovaAppLock.shouldGate(false, true))
        check("p17.applock-gates-in-activity", src(tree, "$agent/NovaMainActivity.kt").contains("NovaAppLock.enabled(filesDir, NovaAccounts.sessionId())"))
        check("p17.datacontrols-export-wired", moreKt.contains("NovaStore.exportStateJson()"))
        // vc139 RE-PIN, pre-freeze: tree branches (product/ + security/).
        // RP-103S-5 (vc195 strip): the help/legal documents no
        // longer ship; the Help & Legal pages render their
        // missing-text fallback (NovaSettingsMore.docPage).
        // The leg is re-pinned to the absence so the docs
        // cannot silently return.
        check("p17.help-legal-docs-exist (RP-103S: absent by the strip order — the pages fall back)", !File(docsDir, "product/help-and-support.md").exists() && !File(docsDir, "security/legal.md").exists())

        // ---------- P-18: wallet ----------
        val walletKt = src(tree, "$agent/NovaSettingsWallet.kt")
        val vaultKt = src(tree, "$agent/NovaVault.kt")
        check("p18.paypal-door", walletKt.contains("Door(\"paypal\", \"PayPal\", \"paypal\""))
        check("p18.paypal-vault-slot", vaultKt.contains("\"paypal\" to \"payPalKey\"") && NovaVault.fieldFor("paypal") == "payPalKey" && NovaVault.slotLabel("paypal") == "PayPal")
        check("p18.paypal-only", walletKt.contains("\"PayPal\"") && listOf("Stripe", "Link", "Shop Pay").none { walletKt.contains("\"$it\"") })
        check("p18.truth-text", walletKt.contains("no payment can be charged from the phone in this build"))
        check("p18.paypal-capture-kind", src(tree, "$agent/NovaChatDoors.kt").contains("\"paypal\", \"pay pal\", \"paypal key\" -> \"paypal\""))

        // ---------- P-24: import seam ----------
        val exportShape = JSONObject()
            .put("memories", JSONArray().put(JSONObject().put("id", "m1").put("text", "Likes tea").put("ts", 5L)))
            .put("chats", JSONArray().put(JSONObject().put("id", "c1").put("title", "T").put("messages", JSONArray().put(JSONObject().put("role", "user").put("text", "hi")))))
            .toString()
        val parsed = NovaImport.parseExport(exportShape)
        check("p24.parse-export-shape", parsed.root != null && parsed.error.isEmpty())
        val mems = JSONArray()
        val r1 = NovaImport.mergeMemories(mems, parsed.root!!.optJSONArray("memories"))
        check("p24.roundtrip-memory", r1.added == 1 && mems.length() == 1 && mems.optJSONObject(0).optString("text") == "Likes tea")
        val r2 = NovaImport.mergeMemories(mems, parsed.root!!.optJSONArray("memories"))
        check("p24.dedupe-memory", r2.added == 0 && r2.skipped == 1 && mems.length() == 1)
        val chats = JSONArray()
        val r3 = NovaImport.mergeChats(chats, parsed.root!!.optJSONArray("chats"))
        val r4 = NovaImport.mergeChats(chats, parsed.root!!.optJSONArray("chats"))
        check("p24.roundtrip-chats", r3.added == 1 && r4.added == 0 && chats.length() == 1)
        val corrupt = NovaImport.parseExport("{not json")
        check("p24.corrupt-refused-named", corrupt.root == null && corrupt.error.contains("not a Nova export"))
        val shapeless = NovaImport.parseExport("{\"foo\":1}")
        check("p24.shapeless-refused-named", shapeless.root == null && shapeless.error.contains("neither a memories list nor a chats list"))
        val stamped = JSONObject(NovaImport.stampExport(exportShape, "acctA"))
        check("p24.cross-account-refused", NovaImport.accountGuard(stamped, "acctB").contains("different account"))
        check("p24.same-account-ok", NovaImport.accountGuard(stamped, "acctA").isEmpty())
        check("p24.unstamped-ok-current-only", NovaImport.accountGuard(JSONObject(exportShape), "acctB").isEmpty())
        val memPage = src(tree, "$agent/NovaSettingsMemory.kt")
        check("p24.snapshot-before-import", memPage.indexOf("snapshotBackupNow()") in 0 until memPage.indexOf("mergeMemories").coerceAtLeast(1) || (memPage.contains("snapshotBackupNow()") && memPage.indexOf("snapshotBackupNow()") < memPage.indexOf("NovaImport.merge")))
        check("p24.export-through-exportStateJson", memPage.contains("exportBody()") && moreKt.contains("NovaStore.exportStateJson()"))
        check("p24.import-pick-wired", src(tree, "$agent/NovaMainActivity.kt").contains("IMPORT_PICK_REQUEST") && src(tree, "$agent/NovaMainActivity.kt").contains("NovaSettingsMemory.runImport"))

        // ---------- P-7: product docs ----------
        // vc139 RE-PIN, pre-freeze (the documents tree): the
        // census is the set of RELATIVE paths under docs/,
        // walked recursively.
        val docNames = docsDir.walkTopDown().filter { it.isFile && it.name.endsWith(".md") }.map { it.relativeTo(docsDir).path.replace(File.separatorChar, '/') }.toSet()
        // vc93 gate-expectation correction, pre-freeze
        // (2026-11-19, Lane B6): the bundled docs set grew
        // by exactly one file in vc93 — the owner's
        // AAA-grade engineering standard ships inside the
        // app (engineering-standard.md, indexed in index.md).
        // The vc92 final set stands plus that one addition.
        // vc94 gate-expectation correction, pre-freeze
        // (2026-11-19, Order 5): the set grows by exactly
        // one more — the local brain's personality document
        // (local-personality.md, indexed in index.md), the
        // owner's chartered separate document that only the
        // local models use. The set's exactness — the pin's
        // intent — stands at the new membership.
        // vc94 gate-expectation correction, pre-freeze
        // (2026-11-19, documents sharpening 2): the picker
        // gained its component document in this build
        // (models-and-picker.md, indexed in index.md) — the
        // set grows by exactly that one.
        // vc94 gate-expectation correction, pre-freeze
        // (2026-11-19, Order 15 + the documents law): the
        // Feeds component, rebuilt in this build, gains its
        // own component document (feeds.md, indexed in
        // index.md) — the set grows by exactly that one.
        // vc96 gate-expectation correction, pre-freeze
        // (2026-11-19, Change E + the component-documents
        // law): NovaLog, the new logging component, gains
        // its own component document (logging.md, indexed
        // in index.md) — the set grows by exactly that one.
        // vc97 gate-expectation correction, pre-freeze
        // (2026-11-19, Items 2+3 + the component-documents
        // law): the snapshot store and export door gain
        // their component document (snapshots-and-exports.md,
        // indexed in index.md) — the set grows by exactly
        // that one.
        // vc98 gate-expectation correction, pre-freeze
        // (2026-11-19, the three loops of record + the
        // documents law): the debugging, app-building and
        // coding components gain their documents
        // (debugging.md, app-building.md, coding-loop.md,
        // each indexed in index.md) — the set grows by
        // exactly those three.
        // vc99 gate-expectation correction, pre-freeze
        // (2026-11-19, owner's premium-themes spec + the
        // documents law): the themes component gains its
        // own component document (themes.md, indexed in
        // index.md) — the set grows by exactly that one,
        // 28 -> 29.
        // vc100 gate-expectation correction, pre-freeze
        // (2026-11-19, owner order "Add all of this to
        // the last build" + the documents law): her IDE
        // face gains its own component document (ide.md,
        // indexed in index.md) — the set grows by exactly
        // that one, 29 -> 30.
        // vc101 gate-expectation correction, pre-freeze
        // (2026-11-19, owner orders 2026-11-19 15:29/15:39
        // EST "Make a router… call the router nova" + the
        // documents law): the Nova router gains its own
        // component document (router.md, indexed in
        // index.md) — the set grows by exactly that one,
        // 30 -> 31.
        // vc102 gate-expectation correction, pre-freeze
        // (2026-11-19, owner order 2026-11-19 15:58 EST —
        // the Tailscale connection + the documents law):
        // the connection gains its own component document
        // (connection.md, indexed in index.md) — the set
        // grows by exactly that one, 31 -> 32. (The lane
        // brief's "30 -> 31" was written against the
        // vc100-era count; the vc101-frozen tree already
        // carries router.md, so the true step is 31 -> 32.)
        // vc103 gate-expectation correction, pre-freeze
        // (2026-11-19, owner orders 2026-11-19 17:00 EST —
        // the Bluetooth toggle fix — and 17:08 EST — Scope
        // A, her own direct route): the phone-settings
        // component gains its first document
        // (phone-settings.md — no shipped doc covered
        // phone_settings before this build) and the direct
        // route gains its own (direct-route.md), both
        // indexed in index.md — the set grows by exactly
        // those two, 32 -> 34.
        // vc104 gate-expectation correction, pre-freeze
        // (2026-11-19, owner device report 2026-11-19
        // 18:22 EST — the terminal's missing command line —
        // + the documents law): the terminal component
        // gains its first document (terminal.md, indexed
        // in index.md) — the set grows by exactly that
        // one, 34 -> 35.
        // vc105 gate-expectation correction, pre-freeze
        // (2026-11-19, owner amendment 2026-11-19
        // 19:00–19:10 EST — the steps form amended — +
        // ruling R1 of the vc105 inspection: the steps /
        // thinking component gains its OWN document,
        // steps-and-thinking.md, indexed in index.md; no
        // shipped steps/thinking component doc existed
        // before this build) — the set grows by exactly
        // that one, 35 -> 36.
        // vc107 gate-expectation correction, pre-freeze
        // (2026-11-19, owner Amendment 1 20:01 EST — the
        // terminal panel removed entire): terminal.md is
        // RETIRED with the panel and linux.md is created
        // for the inside-Linux builder, both indexed —
        // the set stays exactly 36, one-for-one.
        // vc109 gate-expectation correction, pre-freeze
        // (2026-11-20, the chartered image door + the
        // documents law): the image door gains its own
        // component document (image-generation.md,
        // indexed in index.md) — the set grows by exactly
        // that one, 36 -> 37. The set's exactness — the
        // pin's intent — stands at the new membership.
        // vc128 gate-expectation correction, pre-freeze
        // (2026-11-20, owner charter 2026-11-20 10:44 EST
        // — she can change what's inside her chat — + the
        // documents law): the chat component gains its
        // OWN document, chat.md, indexed in index.md —
        // the set grows by exactly that one, 37 -> 38.
        // The set's exactness — the pin's intent — stands
        // at the new membership.
        // vc129 gate-expectation correction, pre-freeze
        // (2026-11-20, the Book build + the documents law):
        // the Book component gains its own document
        // (book.md, indexed in index.md) — the set grows by
        // exactly that one, 37 -> 38.
        // vc129: re-pinned to the five-tab set — the Book joins TAB_IDS after feeds (design §12); the behaviour asserted is unchanged.
        // vc129-freeze re-pin (merge of the two lanes):
        // both documents land on the merged tree — the
        // set is the union, 37 -> 39 (chat.md + book.md).
        // The set's exactness — the pin's intent — stands
        // at the new membership.
        // vc133 gate-expectation correction, pre-freeze
        // (2026-11-20, vc133 charter — her soul document
        // ships in the set + the documents law): soul.md
        // joins the set (indexed in index.md) — the set
        // grows by exactly that one, 39 -> 40. The set's
        // exactness — the pin's intent — stands at the new
        // membership.
        // vc137 gate-expectation correction, pre-freeze
        // (2026-11-21, vc137 charter — her reference
        // indexes ship inside her): indexes.md joins the
        // set (indexed in index.md) — the set grows by
        // exactly that one, 40 -> 41. The set's exactness
        // — the pin's intent — stands at the new
        // membership.
        // vc139 RE-PIN, pre-freeze (the documents tree): the
        // final set is the tree's 61 relative paths; the index
        // is the documentation map, which names every document
        // in "(path)" entry form — including itself, so the
        // old self-exclusion lapses with its reason gone.
        // vc141 re-pin (pre-freeze, 2026-11-21, vc141 documentation
        // sweep charter): the final set gains architecture/layers.md,
        // the sweep's layer view — 62 documents; the map names it in
        // entry form at its Architecture entry.
        // BUILD 61 RE-PIN (pre-freeze, 2026-11-23, the chartered
        // CLI-Anything build): the final set gains product/cli-hub.md,
        // the CLI-Hub's product document — 63 documents; the map
        // names it in entry form at its CLI-Hub entry.
        // BUILD 64 RE-PIN (pre-freeze, 2026-11-23, the chartered
        // Slot 64 build): the final set gains the Slot 64 document
        // set — architecture/slot-64-non-folding-job-routing.md,
        // architecture/slot-64-concurrency-and-leases.md and
        // quality/slot-64-routing-and-display-verification.md —
        // 66 documents; the map names each in entry form at its
        // Architecture and Quality entries.
        // BUILD 68 (vc160) RE-PIN (pre-freeze, 2026-11-24, this
        // freeze's charter — Slot 65): the final set gains
        // architecture/slot-65-autonomous-browser-driver.md —
        // 71 documents; the map names it in entry form at its
        // Architecture entry.
        // BUILD 73 (vc165) RE-PIN (pre-freeze, 2026-11-25, under
        // parent sign-off SO-DOC-1 — the combined freeze): the
        // final set gains product/html-engine.md — 72 documents;
        // the map names it in entry form.
        val expectedDocs = setOf(
            "agents.md", "documentation-map.md",
            "architecture/direct-route.md", "architecture/layers.md", "architecture/linux.md",
            "architecture/memory-and-documents.md", "architecture/migrations-and-retention.md",
            "architecture/rl-and-training.md", "architecture/router.md",
            "architecture/slot-64-concurrency-and-leases.md",
            "architecture/slot-64-non-folding-job-routing.md",
            "architecture/slot-65-autonomous-browser-driver.md",
            "architecture/state-and-lifecycle.md", "architecture/workers-and-roster.md",
            "contracts/connectors.md", "contracts/memory-import.md",
            "contracts/tool-contracts.md", "contracts/ui-and-event-contracts.md",
            "contracts/connectors/agentmail.md", "contracts/connectors/dropbox.md",
            "contracts/connectors/facebook.md", "contracts/connectors/github.md",
            "contracts/connectors/instagram.md", "contracts/connectors/messenger.md",
            "contracts/connectors/plaid.md", "contracts/connectors/spotify.md",
            "contracts/connectors/zoom.md",
            "decisions/decisions.md",
            "operations/bootstrap-and-updates.md", "operations/logging.md",
            "operations/routines-and-proactive.md", "operations/self-healing-and-recovery.md",
            "operations/snapshots-and-exports.md",
            "product/autonomous-reply.md",
            "product/book-skills-docs.md", "product/book.md", "product/browser.md",
            "product/chat.md", "product/cli-hub.md", "product/connection.md", "product/documents-home.md",
            "product/feeds.md", "product/help-and-support.md", "product/html-engine.md", "product/ide.md",
            "product/image-generation.md", "product/link.md", "product/models-and-picker.md",
            "product/monitor.md", "product/phone-settings.md", "product/steps-and-thinking.md",
            "product/themes.md", "product/updates.md", "product/voice.md", "product/wallet.md",
            "prompts/local-personality.md", "prompts/soul.md",
            "quality/app-building.md", "quality/unified-loop.md",
            "quality/engineering-standard.md", "quality/evals-and-benchmarks.md",
            "quality/indexes.md", "quality/slot-64-routing-and-display-verification.md",
            "quality/suite-map.md",
            "security/configuration-inventory.md", "security/data-and-privacy.md",
            "security/legal.md", "security/permissions-and-sandboxing.md",
            // BUILD 65 CENSUS RE-DERIVATION (2026-11-23, pre-freeze):
            // the full-app build's four documents join the set.
            "coding-database.md",
            "operations/device-proofs.md", "product/self-maintenance.md"
        )
        // RP-103S-5 (vc195 strip, owner's order 2026-11-29):
        // the shipped documents set is exactly one document —
        // prompts/soul.md. The of-record set literal above
        // stands as the pre-strip census; this leg pins the
        // stripped set so no document rides back silently.
        // VC210 §A RE-PIN (RP-210-8, 2026-11-30): the set
        // gains exactly one document by the owner's order —
        // his Master Record at its Core Boot / Docs seat
        // (master-record.md). Nothing else rides back.
        check("p7.final-set-exact (RP-103S + vc210 §A: prompts/soul.md + master-record.md)", docNames == setOf("prompts/soul.md", "master-record.md"))
        val indexMd = src(tree, "project/assets/docs/documentation-map.md")
        // Unified loop re-pin (2026-11-21): the map names every document
        // in BACKTICKED form (the parent's verify_docs_map form decision,
        // 2026-11-21), so the entry form this leg looks for is (`path`)
        // — the leg's intent is unchanged (the map lists the final set).
        // The set itself moves 62 -> 61: debugging.md + coding-loop.md
        // are replaced by the one quality/unified-loop.md.
        // Owner's acceptance detail (2026-11-21 17:13 EST): the owner's
        // checker must read referenced == existing - 1 — the map does
        // not backtick-name ITSELF (its self-entry stays in the plain
        // form it shipped with, (documentation-map.md)); every other
        // document is named in the backticked form. This leg follows
        // that form exactly.
        // RP-103S-5: the p7.index-lists-final-set and
        // p7.index-has-muse-map legs RETIRE with their subject
        // — the documentation map no longer ships. The absence
        // is pinned instead so the map cannot silently return.
        check("p7.index-absent (RP-103S: the documentation map no longer ships)", indexMd.isEmpty())

        println(if (failures == 0) "VC92-LANE-H: ALL PASS" else "VC92-LANE-H: $failures FAILURES")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
