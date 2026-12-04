// ConnectorsFixture — vc206 (Section C): the ten new
// connections proven at their seams.
//   vc210 AMENDMENT (2026-11-30, owner's order — Google
//   doors out): the Gmail / Google Calendar / Google Drive
//   doors are removed whole; this fixture now pins their
//   ABSENCE at every seam they stood on, and the standing
//   seven of the vc206 ten at theirs.
//   Census: 16 tiles; the Business group renders from the
//     tile list; every new tile's state delegates to its
//     door (source); doc = "" for all ten (asset freeze);
//     disconnect stands for the eight credential doors and
//     is null for the two driving doors.
//   Doors: the OAuth engine's verify parsers read each
//     service's real answer shape (truth tables); a failed
//     verify yields no identity.
//   Tools: each tool's census is read+write disjoint; the
//     cap table gates writes under the connector's own id
//     and reads under nothing; NovaGate carries the eight
//     new caps; the tool registry tails carry the eight in
//     ALL_TOOL_NAMES order.
// Run: ConnectorsFixture <tempdir> <treeRoot>

package com.nova.agent

import java.io.File

private var failures = 0
private var checks = 0

private fun ok(cond: Boolean, label: String) {
    checks++
    if (cond) println("  PASS  $label")
    else { failures++; println("  FAIL  $label") }
}

object ConnectorsFixture {
    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }

        val newIds = listOf("youtube", "x", "tiktok", "whatsapp", "linkedin", "slack", "notion")
        val tooled = listOf("youtube", "x", "linkedin", "slack", "notion")
        val googleIds = listOf("gmail", "gcal", "gdrive")

        println("== tile census ==")
        ok(NovaConnectors.TILES.size == 16, "16 tiles enumerated (9 standing + 7 of the vc206 ten) [vc210 amendment]")
        ok(NovaConnectors.TILES.map { it.id }.containsAll(newIds), "all seven standing new tiles stand")
        ok(NovaConnectors.TILES.none { it.id in googleIds }, "the three Google tiles are GONE (vc210 amendment)")
        ok(NovaConnectors.TILES.filter { it.group == "Business" }.map { it.id } == listOf("linkedin", "slack", "notion"), "the Business group renders from the tiles (LinkedIn, Slack, Notion)")
        ok(NovaConnectors.TILES.filter { it.id in newIds }.all { it.doc == "" }, "all seven standing new tiles carry doc = \"\" (the asset freeze)")
        ok(NovaConnectors.TILES.filter { it.id in tooled }.all { it.disconnect != null }, "the five credential doors carry their disconnect")
        ok(NovaConnectors.TILES.first { it.id == "tiktok" }.disconnect == null && NovaConnectors.TILES.first { it.id == "whatsapp" }.disconnect == null, "the driving doors hold no credential (disconnect null)")
        ok(newIds.all { NovaConnectors.DESCRIPTIONS[it]?.isNotEmpty() == true }, "every new tile has its plain-words description")
        ok(newIds.all { NovaConnectors.TILE_COLORS.containsKey(it) }, "every new tile has its brand colour")
        ok(NovaConnectors.DESCRIPTIONS["tiktok"]!!.contains("driver is not shipped") && NovaConnectors.DESCRIPTIONS["whatsapp"]!!.contains("driver is not shipped"), "TikTok and WhatsApp are not presented as connected without shipped drivers")
        val tiktokSrc = src("NovaSettingsTikTok.kt")
        val whatsappSrc = src("NovaSettingsWhatsApp.kt")
        ok(tiktokSrc.contains("fun doorState(appInstalled: Boolean, accessibilityOn: Boolean): String = \"NOT_CONNECTED\"") &&
            whatsappSrc.contains("fun doorState(appInstalled: Boolean, accessibilityOn: Boolean): String = \"NOT_CONNECTED\""), "both app-driving doors remain disconnected until their drivers ship")
        ok(whatsappSrc.contains("connectorId = \"whatsapp\""), "WhatsApp card resolves its own connector tile")
        ok(googleIds.none { NovaConnectors.DESCRIPTIONS.containsKey(it) || NovaConnectors.TILE_COLORS.containsKey(it) }, "no Google description or brand colour remains (vc210 amendment)")

        println("== door verify parsers (truth tables) ==")
        // vc210 amendment: the three Google doors' verify
        // parsers are gone with their door files — pinned
        // as source absence in the wiring section below.
        val yt = NovaSettingsYouTube.SPEC.parseVerify(200, """{"items":[{"snippet":{"title":"Harlem's Channel"}}]}""")
        ok(yt.ok && yt.identity == "Harlem's Channel", "YouTube verify reads the channel title")
        ok(!NovaSettingsYouTube.SPEC.parseVerify(200, """{"items":[]}""").ok, "YouTube verify fails honestly when no channel answers")
        val x = NovaSettingsX.SPEC.parseVerify(200, """{"data":{"username":"harlem","name":"Harlem"}}""")
        ok(x.ok && x.identity == "@harlem", "X verify reads the account as @username")
        val li = NovaSettingsLinkedIn.SPEC.parseVerify(200, """{"name":"Harlem T","email":"h@example.com"}""")
        ok(li.ok && li.identity == "Harlem T", "LinkedIn verify reads the userinfo name")
        ok(NovaOAuthDoorEngine.providerMessage("""{"error_description":"nope"}""") == "nope", "provider error text extracts plainly")

        println("== tool censuses + caps ==")
        val tools = listOf(
            Triple("youtube", NovaToolYouTube.READ_OPS to NovaToolYouTube.WRITE_OPS, NovaToolYouTube.ALL_OPS),
            Triple("x", NovaToolX.READ_OPS to NovaToolX.WRITE_OPS, NovaToolX.ALL_OPS),
            Triple("linkedin", NovaToolLinkedIn.READ_OPS to NovaToolLinkedIn.WRITE_OPS, NovaToolLinkedIn.ALL_OPS),
            Triple("slack", NovaToolSlack.READ_OPS to NovaToolSlack.WRITE_OPS, NovaToolSlack.ALL_OPS),
            Triple("notion", NovaToolNotion.READ_OPS to NovaToolNotion.WRITE_OPS, NovaToolNotion.ALL_OPS)
        )
        for ((id, rw, all) in tools) {
            val (reads, writes) = rw
            ok(reads.intersect(writes).isEmpty() && all == reads + writes, "$id: read/write censuses disjoint, ALL = read + write")
            ok(writes.all { capOf(id, it) == id } && reads.all { capOf(id, it) == null }, "$id: writes gate under its own cap, reads under none")
        }
        ok(NovaGate.CAPS.map { it.first }.containsAll(tooled), "NovaGate carries the five standing new caps")
        ok(googleIds.none { gid -> NovaGate.CAPS.map { c -> c.first }.contains(gid) }, "NovaGate carries NO Google cap (vc210 amendment)")
        ok(NovaConnectorTools.CONNECTOR_TOOLS.takeLast(5) == tooled, "CONNECTOR_TOOLS tail = the five, in order")
        ok(googleIds.none { NovaConnectorTools.CONNECTOR_TOOLS.contains(it) }, "CONNECTOR_TOOLS carries no Google tool (vc210 amendment)")
        ok(NovaConnectorTools.NAMES.keys.containsAll(newIds), "display names cover all seven standing")
        ok(googleIds.none { NovaConnectorTools.NAMES.containsKey(it) }, "no Google display name remains (vc210 amendment)")
        ok(NovaConnectorCard.SPECS.keys.containsAll(newIds), "chat cards stand for all seven standing")
        ok(googleIds.none { NovaConnectorCard.SPECS.containsKey(it) }, "no Google chat card remains (vc210 amendment)")
        ok(NovaBrains.ALL_TOOL_NAMES.subList(34, 39) == tooled &&
            NovaBrains.ALL_TOOL_NAMES.subList(27, 34) == listOf("github", "plaid", "spotify", "dropbox", "zoom", "instagram", "facebook"),
            "ALL_TOOL_NAMES carries the five contiguously after the seven, in order [vc211: the connector block's tail is positions 34-38; the list's absolute tail is bus_sync — marketing, once appended after it, is OUT whole (§J, RP-211-8)]")
        ok(googleIds.none { NovaBrains.ALL_TOOL_NAMES.contains(it) }, "ALL_TOOL_NAMES carries no Google tool (vc210 amendment)")

        println("== wiring (source) ==")
        val chat = src("NovaChat.kt")
        ok(chat.contains("\"youtube\", \"x\", \"linkedin\", \"slack\", \"notion\" ->"), "the chat dispatch carries the five standing tools")
        ok(!chat.contains("NovaToolGmail") && !chat.contains("NovaToolGoogleCalendar") && !chat.contains("NovaToolGoogleDrive"), "the chat dispatch carries NO Google tool (vc210 amendment)")
        val connectors = src("NovaConnectors.kt")
        ok(!connectors.contains("NovaSettingsGmail") && !connectors.contains("NovaSettingsGoogleCalendar") && !connectors.contains("NovaSettingsGoogleDrive"), "the detail page dispatches to NO Google door (vc210 amendment)")
        ok(src("NovaSettingsGmail.kt").isEmpty() && src("NovaSettingsGoogleCalendar.kt").isEmpty() && src("NovaSettingsGoogleDrive.kt").isEmpty(), "the three Google door files are GONE (vc210 amendment)")
        ok(src("NovaToolGmail.kt").isEmpty() && src("NovaToolGoogleCalendar.kt").isEmpty() && src("NovaToolGoogleDrive.kt").isEmpty(), "the three Google tool files are GONE (vc210 amendment)")
        ok(connectors.contains("\"notion\" -> { NovaSettingsNotion.page"), "the detail page dispatches to the Notion door")
        val baked = src("NovaBakedClients.kt")
        ok(listOf("youtube", "x").all { baked.contains("\"$it\"") }, "the baked client ids cover the two standing OAuth newcomers")
        ok(NovaBakedClients.CLIENT_IDS.containsAll(listOf("youtube", "x")) && googleIds.none { NovaBakedClients.CLIENT_IDS.contains(it) }, "CLIENT_IDS carries no Google id (vc210 amendment)")
        val oauth = src("NovaOAuth.kt")
        ok(oauth.contains("extraTokenParams"), "the OAuth platform carries the confidential-client road (LinkedIn)")

        println("CONNECTORS: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    private fun capOf(id: String, op: String): String? = when (id) {
        "youtube" -> NovaToolYouTube.capFor(op)
        "x" -> NovaToolX.capFor(op)
        "linkedin" -> NovaToolLinkedIn.capFor(op)
        "slack" -> NovaToolSlack.capFor(op)
        else -> NovaToolNotion.capFor(op)
    }
}
