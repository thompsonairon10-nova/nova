package com.nova.agent

import java.io.File

/**
 * Vc94ConnectorsFixture — host proof for vc94 Order 12
 * (owner 2026-11-19 07:47 EST, "Build everything"): ALL
 * connectors are REMOVED except AgentMail.
 *
 * vc118-B gate-expectation correction, pre-freeze (the
 * vc118-B charter, STEERING part 5): the registry grows to
 * NINE tiles — AgentMail plus the eight chartered
 * connectors; GitHub and Plaid return in NEW form on NEW
 * vault fields (their vc94-era values stay unread). The
 * pins below stand at the new membership; the vc94 truths
 * that remain true (the Google machinery gone, the removed
 * routes gone, AgentMail entire) are pinned unchanged.
 *
 * Pins:
 *  (a) The registry contains the nine of vc118-B — the
 *      TILES parsed from NovaConnectors.kt are exactly
 *      [agentmail, github, plaid, spotify, dropbox, zoom,
 *      instagram, facebook, messenger], and
 *      assets/connectors/ holds exactly the nine docs.
 *  (b) No removed connector is reachable from any door:
 *      no gmail/plaid/google* screen routes, no Google chat
 *      door or google_workspace tool (schemas, executor,
 *      brain registrations, dispatch, worker subset), no
 *      removed vault slots, and the Google machinery files
 *      (NovaGooglePhone.kt, NovaGoogleDrive.kt) do not ship.
 *  (c) AgentMail stands entire: its tile, its Settings ›
 *      Email page, its chat setup door, its doc.
 *  (d) Her documents name AgentMail as the one connector
 *      (docs/connectors.md + the docs index line), and the
 *      operating contract's tool list carries no
 *      google_workspace.
 *
 * What this does NOT prove: the pages as rendered on his
 * phone — his tap is the device gate.
 *
 * Usage: Vc94ConnectorsFixture <tempdir> <treeRoot>
 */
object Vc94ConnectorsFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val treeRoot = File(args[1])
        val agentDir = File(treeRoot, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(agentDir, name)
            return if (f.isFile) f.readText() else ""
        }
        val connectorsKt = src("NovaConnectors.kt")
        val act = src("NovaMainActivity.kt")
        val doors = src("NovaChatDoors.kt")
        val brains = src("NovaBrains.kt")
        val chat = src("NovaChat.kt")
        val vault = src("NovaVault.kt")

        // ---------- (a) the nine of vc118-B ----------
        val tileIds = Regex("""Tile\("([^"]+)"""").findAll(connectorsKt).map { it.groupValues[1] }.toList()
        check("(a) the registry contains the nine of vc118-B (AgentMail + the eight chartered connectors)", tileIds == listOf("agentmail", "github", "plaid", "spotify", "dropbox", "zoom", "instagram", "facebook", "messenger"))
        // vc139 RE-PIN, pre-freeze: the connector docs' home
        // is contracts/connectors/ in the documents tree.
        val connDocs = File(treeRoot, "project/assets/docs/contracts/connectors").listFiles()
            ?.filter { it.name.endsWith(".md") }?.map { it.name }?.toSet() ?: emptySet()
        check("(a) assets/connectors holds exactly the nine docs of vc118-B", connDocs == setOf("agentmail.md", "github.md", "plaid.md", "spotify.md", "dropbox.md", "zoom.md", "instagram.md", "facebook.md", "messenger.md"))
        check("(a) no NO_DOOR catalogue remains in the registry", !connectorsKt.contains("NO_DOOR"))

        // ---------- (b) no removed door reachable ----------
        check(
            "(b) no removed-connector screen routes remain",
            listOf("\"gmail\" ->", "\"plaid\" ->", "\"googlecal\" ->", "\"googledrive\" ->", "\"googlesheets\" ->", "\"googledocs\" ->")
                .none { act.contains(it) }
        )
        check(
            "(b) the Google chat door and google_workspace tool are gone (schemas, executor, registrations, dispatch, worker subset)",
            !doors.contains("fun runGoogleTool") && !doors.contains("fun toolOaGoogle") &&
                !doors.contains("fun toolGGoogle") && !doors.contains("fun googleDoor") &&
                !brains.contains("toolOaGoogle()") && !brains.contains("toolGGoogle()") &&
                !chat.contains("\"google_workspace\" -> {") && !chat.contains("\"google_workspace\" -> allowed")
        )
        check(
            // vc118-B correction: github/plaid stand in NEW form — the slot
            // ids return mapped to NEW backing fields (githubKey/plaidKey);
            // the vc94-era plaid slot ids (plaidclient/plaidsecret) and the
            // whole Google/provider slot set stay gone.
            "(b) the removed vault slots stay gone (vc94's Google/provider set + the vc94-era plaid slot ids); github/plaid stand only in their vc118-B new form on new fields",
            listOf("\"googleclient\" to", "\"googlesecret\" to", "\"googletokens\" to",
                "\"googleandroid\" to", "\"gmailapp\" to", "\"googlemail\" to", "\"googlepass\" to",
                "\"plaidclient\" to", "\"plaidsecret\" to",
                "\"google\" to", "\"openrouter\" to", "\"abliteration\" to", "\"parasail\" to",
                "\"bailian\" to", "\"custom-endpoint\" to", "\"openai\" to", "\"anthropic\" to",
                "\"nova-router\" to").none { vault.contains(it) } &&
                vault.contains("\"agentmail\" to \"agentMailKey\"") &&
                vault.contains("\"github\" to \"githubKey\"") &&
                vault.contains("\"plaid\" to \"plaidKey\"")
        )
        check(
            "(b) the Google machinery files do not ship",
            !File(agentDir, "NovaGooglePhone.kt").exists() && !File(agentDir, "NovaGoogleDrive.kt").exists()
        )

        // ---------- (c) AgentMail stands ----------
        check(
            "(c) AgentMail's surfaces stand — tile state seam, Settings page, chat door, FirstRun door",
            connectorsKt.contains("NovaSettingsEmail.doorState()") &&
                File(agentDir, "NovaSettingsEmail.kt").exists() &&
                File(agentDir, "NovaAgentMailCard.kt").exists() &&
                doors.contains("NovaAgentMailDoor.postCard()") &&
                src("NovaFirstRun.kt").contains("agentmail")
        )

        // ---------- (d) documents ----------
        // vc139 RE-PIN, pre-freeze: connectors.md lives at
        // contracts/; the index is the documentation map.
        val connectorsDoc = File(treeRoot, "project/assets/docs/contracts/connectors.md")
            .takeIf { it.isFile }?.readText() ?: ""
        val indexDoc = File(treeRoot, "project/assets/docs/documentation-map.md")
            .takeIf { it.isFile }?.readText() ?: ""
        check(
            // vc118-B correction: the documents now name the nine-connector
            // set on the one platform pattern; the vc94 "exactly ONE" claim
            // was deleted from connectors.md, not footnoted.
            "(d) her documents name the nine-connector set of vc118-B (AgentMail + eight), the one-connector claim deleted",
            connectorsDoc.contains("nine connectors") && connectorsDoc.contains("AgentMail") &&
                !connectorsDoc.contains("exactly ONE") &&
                indexDoc.contains("AgentMail + eight")
        )
        val contract = File(treeRoot, "project/assets/nova-contract.txt")
            .takeIf { it.isFile }?.readText() ?: ""
        check(
            "(d) the operating contract's tool lists carry no google_workspace",
            !contract.contains("google_workspace")
        )

        println("Vc94ConnectorsFixture: $failures FAILURES")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
