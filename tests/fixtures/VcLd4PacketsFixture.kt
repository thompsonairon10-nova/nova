package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * VcLd4PacketsFixture — host proof for LD-4 (snapshot
 * packets: sends, connector writes, purchases; prepared lane
 * on the nova1 frozen base, 135/15.5.43). The rule's one home
 * is contracts/tool-contracts.md ("Snapshot packets — sends,
 * connector writes, purchases"); NovaPackets is its only
 * implementation.
 *
 * It drives the REAL NovaPackets seam against a temp store
 * (NovaStore initialised for a fixture account, in the Vc97 /
 * VcLd2 mould), composes send payloads with NovaMail's own
 * body builder, folds the audit lifecycles through the
 * carried NovaAudit writer's verify, and pins the production
 * wiring by source greps against the tree.
 *
 * Legs:
 *  1. SEND PACKET — a packet minted over the exact body
 *     NovaMail.buildSendBody(...).toString() carries the
 *     payload byte-identical, the recipients, draft_id where
 *     one exists (a stated null where none does), and
 *     payload_sha256 == SHA-256 of that string; the verdict
 *     line appends without touching the mint line.
 *  2. NO PACKET, NO TRANSPORT — transportAllowed is false
 *     for an unknown id, a mint-only packet, a denied packet,
 *     a settled packet, and a tampered packet; true exactly
 *     for minted + ALLOW + unsettled. Source pins: every
 *     transport site stands behind a transportAllowed check
 *     in its file, after its mint (Messenger + Instagram are
 *     the driven sends; Facebook has no send site to pin and
 *     carries no mint).
 *  3. THE HASH IS THE PAYLOAD THAT LEFT — the fixture's body
 *     is the executor's own builder output; source pins:
 *     each mail leg hands the one payload string to both the
 *     mint and callMail.
 *  4. CONNECTOR WRITES — writeAllowed false with no packet;
 *     a null prior body refuses and no packet file stands; a
 *     captured prior body (including a 404 absence body)
 *     mints a packet whose hash covers the FULL body, whose
 *     cap/truncation flags stand at their policy values, and
 *     which carries exactly one of inverse /
 *     compensating_action — the per-op tables pinned whole
 *     over the five tools' own censuses, with a prior read
 *     named for every census write.
 *  5. PURCHASE INTENT — a minted intent carries merchant,
 *     amount (and the "not stated at this point" form when
 *     no figure stands), wallet surface, approval id and the
 *     cancel/refund path, and stands on disk BEFORE any
 *     verdict line exists; source pin: judgeAsk's paymentish
 *     branch mints before its purchases ask and passes the
 *     intent's approval id as the ask id.
 *  6. THE AUDIT JOINT — the send / connector / purchase
 *     lifecycles emitted through the seam produce audit lines
 *     NovaAudit.verify accepts with no violations, packet_id
 *     riding the run payloads, no snapshot_id claimed, no
 *     sandbox/egress claims.
 *  7. CLASSIFIER — familyOf names exactly the LD-4 sets from
 *     the tools' own censuses and excludes all reads, draft
 *     create/update/delete, Plaid's non-remove ops, FB/IG
 *     publishing actions, and every other tool family.
 *  8. TOOL-RECORD FILING — a capture on a thread with a
 *     settled packet appends " pkt=<id>" to the record
 *     header and the id resolves to the packet file; an
 *     unbound capture is byte-identical to the base form.
 *
 * Usage: VcLd4PacketsFixture <tempdir> <treeDir>
 * (source pins read the tree's project/src/com/nova/agent).
 */
object VcLd4PacketsFixture {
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
        val dir = File(args[0])
        dir.mkdirs()
        val srcDir = File(File(args[1], "project/src"), "com/nova/agent")
        fun src(name: String): String = File(srcDir, name).readText()

        NovaStore.initForAccount(dir, "fxld4")
        val storeDir = NovaStore.currentFile()!!.parentFile!!
        val packetsDir = NovaArchive.packetsDir(storeDir)

        // ---------- leg 1: send packet ----------
        val body = NovaMail.buildSendBody(
            listOf("a@example.com"), listOf("c@example.com"), emptyList(), "Hi there", "Body text"
        ).toString()
        val begin1 = NovaPackets.beginSend(
            storeDir, "email_send", "agentmail",
            listOf("a@example.com", "c@example.com"), body, "messages", null
        )
        check("send: begin is ready over a loaded store", begin1 is NovaPackets.Begin.Ready)
        val g1 = (begin1 as NovaPackets.Begin.Ready).guard
        val f1 = NovaPackets.packetFile(storeDir, g1.packetId)
        check("send: packet file stands at the canonical path", f1.isFile && f1.parentFile == packetsDir)
        val view1 = NovaPackets.readPacket(storeDir, g1.packetId)
        check("send: packet folds", view1 != null)
        check("send: kind is send", view1?.kind == "send")
        check("send: payload byte-identical", view1?.mint?.optString("payload", "") == body)
        check(
            "send: payload hash is the payload's SHA-256",
            view1?.mint?.optString("payload_sha256", "") == NovaPackets.sha256Hex(body)
        )
        check("send: payload re-verifies intact", view1?.payloadIntact == true)
        check(
            "send: recipients carried",
            view1?.mint?.optJSONArray("recipients")?.length() == 2 &&
                view1?.mint?.optJSONArray("recipients")?.optString(0) == "a@example.com"
        )
        check("send: draft_id a stated null where none exists", view1 != null && view1.mint.isNull("draft_id"))
        check("send: gate cap carried", view1?.mint?.optString("gate_cap", "") == "messages")
        val mintLine1 = f1.readLines()[0]
        NovaPackets.recordSendVerdict(g1, NovaGate.Verdict.ALLOW)
        val lines1 = f1.readLines()
        check("send: verdict appends without touching the mint line", lines1.size == 2 && lines1[0] == mintLine1)
        check(
            "send: verdict line carries the verdict",
            JSONObject(lines1[1]).optString("event", "") == "gate_verdict" &&
                JSONObject(lines1[1]).optString("verdict", "") == "ALLOW"
        )
        // A draft-born send carries its draft id.
        val beginD = NovaPackets.beginSend(
            storeDir, "email_draft", "agentmail", listOf("a@example.com"), body, "messages", "draft-77"
        )
        val gD = (beginD as NovaPackets.Begin.Ready).guard
        check(
            "send: draft_id carried where one exists",
            NovaPackets.readPacket(storeDir, gD.packetId)?.mint?.optString("draft_id", "") == "draft-77"
        )
        NovaPackets.recordSendVerdict(gD, NovaGate.Verdict.DENY_OWNER)
        NovaPackets.settleSend(gD, NovaGate.Verdict.DENY_OWNER, fired = false, ok = false, resultText = null, compensatingAction = "send a correction")

        // ---------- leg 2: no packet, no transport ----------
        check("transport: unknown id folds to null", NovaPackets.readPacket(storeDir, "pkt-0-0") == null)
        check("transport: null view never allowed", !NovaPackets.transportAllowed(null as NovaPackets.PacketView?))
        check("transport: minted + ALLOW + unsettled is allowed", NovaPackets.transportAllowed(g1))
        val beginMintOnly = NovaPackets.beginSend(storeDir, "sms", "sms", listOf("+15550001"), "{}", "callsTexts", null)
        val gMintOnly = (beginMintOnly as NovaPackets.Begin.Ready).guard
        check("transport: mint-only (no verdict) refused", !NovaPackets.transportAllowed(gMintOnly))
        NovaPackets.settleSend(gMintOnly, NovaGate.Verdict.GATE_ERROR, fired = false, ok = false, resultText = null, compensatingAction = null)
        val beginDenied = NovaPackets.beginSend(storeDir, "sms", "sms", listOf("+15550001"), "{}", "callsTexts", null)
        val gDenied = (beginDenied as NovaPackets.Begin.Ready).guard
        NovaPackets.recordSendVerdict(gDenied, NovaGate.Verdict.DENY_OWNER)
        check("transport: denied packet refused", !NovaPackets.transportAllowed(gDenied))
        NovaPackets.settleSend(gDenied, NovaGate.Verdict.DENY_OWNER, fired = false, ok = false, resultText = null, compensatingAction = null)
        // Tamper: rewrite the payload under a standing ALLOW.
        val beginT = NovaPackets.beginSend(storeDir, "email_send", "agentmail", listOf("a@example.com"), body, "messages", null)
        val gT = (beginT as NovaPackets.Begin.Ready).guard
        NovaPackets.recordSendVerdict(gT, NovaGate.Verdict.ALLOW)
        check("transport: untampered ALLOW packet allowed", NovaPackets.transportAllowed(gT))
        val fT = NovaPackets.packetFile(storeDir, gT.packetId)
        val tampered = fT.readText().replace("Body text", "Forged text")
        fT.writeText(tampered)
        val viewT = NovaPackets.readPacket(storeDir, gT.packetId)
        check("transport: tampered payload fails re-verification", viewT?.payloadIntact == false)
        check("transport: tampered packet refused", !NovaPackets.transportAllowed(gT))
        NovaPackets.settleSend(gT, NovaGate.Verdict.ALLOW, fired = false, ok = false, resultText = null, compensatingAction = null)
        // Settle leg 1's send fired+ok; a settled packet never fires again.
        NovaPackets.settleSend(g1, NovaGate.Verdict.ALLOW, fired = true, ok = true, resultText = "message_id=m1 thread_id=t1", compensatingAction = "send a correction — a sent email cannot be unsent")
        check("transport: settled packet refused", !NovaPackets.transportAllowed(g1))
        val viewSettled = NovaPackets.readPacket(storeDir, g1.packetId)
        check("transport: outcome line stands", viewSettled?.settled == true)
        // Source pins: the transport sites stand behind the check.
        val mailText = src("NovaMail.kt")
        val phoneText = src("NovaPhoneTools.kt")
        val messengerText = src("NovaMessenger.kt")
        val instagramText = src("NovaInstagram.kt")
        val facebookText = src("NovaFacebook.kt")
        check("pin: mail mints and checks", mailText.contains("NovaPackets.beginSend(") && mailText.contains("NovaPackets.transportAllowed(guard)"))
        check("pin: phone tools mint and check", phoneText.contains("NovaPackets.beginSend(") && phoneText.contains("NovaPackets.transportAllowed(guard)"))
        check("pin: messenger mints and checks", messengerText.contains("NovaPackets.beginSend(") && messengerText.contains("NovaPackets.transportAllowed(guard)"))
        check("pin: instagram mints and checks", instagramText.contains("NovaPackets.beginSend(") && instagramText.contains("NovaPackets.transportAllowed(guard)"))
        check("pin: facebook has no send site and no mint", !facebookText.contains("NovaPackets.beginSend("))

        // ---------- leg 3: the hash is the payload that left ----------
        check(
            "pin: send hands the one payload to mint and transport",
            mailText.contains("val payload = buildSendBody(to, cc, bcc, subject, text).toString()") &&
                mailText.contains("callMail(\"POST\", inboxPath(address) + \"/messages/send\", payload)")
        )
        check(
            "pin: reply hands the one payload to mint and transport",
            mailText.contains("val payload = body.toString()") &&
                mailText.contains("\"/messages/\" + encodeSegment(messageId) + \"/reply\", payload)")
        )
        check(
            "pin: draft-send packets the composed draft record",
            mailText.contains("val payload = payloadObj.toString()") &&
                mailText.contains("\"/drafts/\" + encodeSegment(draftId) + \"/send\"")
        )

        // ---------- leg 4: connector writes ----------
        check("write: null view never allowed", !NovaPackets.writeAllowed(null as NovaPackets.PacketView?))
        val filesBefore = packetsDir.listFiles()?.size ?: 0
        val beginNull = NovaPackets.beginConnectorWrite(
            storeDir, "github", "update_issue", "target", null,
            NovaToolGithub.inverseFor("update_issue"), NovaToolGithub.compensatingFor("update_issue")
        )
        check("write: null prior body refuses the begin", beginNull is NovaPackets.Begin.Failed)
        check("write: refused begin files no packet", (packetsDir.listFiles()?.size ?: 0) == filesBefore)
        val begin404 = NovaPackets.beginConnectorWrite(
            storeDir, "github", "write_file", "owner/repo contents/a.txt",
            NovaPackets.PriorRead("{\"message\":\"Not Found\"}", 404),
            NovaToolGithub.inverseFor("write_file"), NovaToolGithub.compensatingFor("write_file")
        )
        check("write: a 404 absence body is a captured prior state", begin404 is NovaPackets.Begin.Ready)
        val g404 = (begin404 as NovaPackets.Begin.Ready).guard
        val view404 = NovaPackets.readPacket(storeDir, g404.packetId)
        check("write: absence packet carries its status", view404?.mint?.optInt("prior_state_status", 0) == 404)
        check("write: absence packet's prior re-verifies", view404?.priorIntact == true)
        check("write: captured packet allows the write", NovaPackets.writeAllowed(g404))
        NovaPackets.settleConnectorWrite(g404, fired = true, ok = true, resultText = "File a.txt written")
        check("write: settled packet refuses a second landing", !NovaPackets.writeAllowed(g404))
        // The cap: a prior body past the cap is stored capped,
        // hashed over the FULL body, and still allows the write
        // (the full-body hash is the evidence then).
        val bigBody = "x".repeat(NovaPackets.PRIOR_STATE_CAP_CHARS + 5000)
        val beginBig = NovaPackets.beginConnectorWrite(
            storeDir, "dropbox", "upload", "Dropbox /big.bin",
            NovaPackets.PriorRead(bigBody, 200),
            NovaToolDropbox.inverseFor("upload"), NovaToolDropbox.compensatingFor("upload")
        )
        val gBig = (beginBig as NovaPackets.Begin.Ready).guard
        val viewBig = NovaPackets.readPacket(storeDir, gBig.packetId)
        check("write: truncation flag stands", viewBig?.mint?.optBoolean("prior_truncated", false) == true)
        check(
            "write: stored prior is capped at the policy value",
            viewBig?.mint?.optString("prior_state", "")?.length == NovaPackets.PRIOR_STATE_CAP_CHARS
        )
        check(
            "write: hash covers the full body",
            viewBig?.mint?.optString("prior_state_sha256", "") == NovaPackets.sha256Hex(bigBody)
        )
        check("write: truncated prior still allows (hash is evidence)", NovaPackets.writeAllowed(gBig))
        NovaPackets.settleConnectorWrite(gBig, fired = true, ok = true, resultText = "Uploaded")
        // Exactly one road back, per op, over the five censuses —
        // and a prior read named for every census write.
        var roadsOk = true
        var roadsDetail = ""
        for (op in NovaToolGithub.WRITE_OPS) {
            val one = (NovaToolGithub.inverseFor(op) != null) xor (NovaToolGithub.compensatingFor(op) != null)
            if (!one) { roadsOk = false; roadsDetail = "github/$op" }
        }
        check("roads: every GitHub write names exactly one road back", roadsOk, roadsDetail)
        roadsOk = true; roadsDetail = ""
        for (op in NovaToolSpotify.WRITE_OPS) {
            val one = (NovaToolSpotify.inverseFor(op.name) != null) xor (NovaToolSpotify.compensatingFor(op.name) != null)
            if (!one) { roadsOk = false; roadsDetail = "spotify/${op.name}" }
        }
        check("roads: every Spotify write names exactly one road back", roadsOk, roadsDetail)
        roadsOk = true; roadsDetail = ""
        for (op in NovaToolDropbox.WRITE_OPS) {
            val one = (NovaToolDropbox.inverseFor(op.wire) != null) xor (NovaToolDropbox.compensatingFor(op.wire) != null)
            if (!one) { roadsOk = false; roadsDetail = "dropbox/${op.wire}" }
        }
        check("roads: every Dropbox write names exactly one road back", roadsOk, roadsDetail)
        roadsOk = true; roadsDetail = ""
        for (op in NovaToolZoom.WRITE_OPERATIONS) {
            val one = (NovaToolZoom.inverseFor(op) != null) xor (NovaToolZoom.compensatingFor(op) != null)
            if (!one) { roadsOk = false; roadsDetail = "zoom/$op" }
        }
        check("roads: every Zoom write names exactly one road back", roadsOk, roadsDetail)
        check(
            "roads: Plaid's item_remove names its compensating action and no inverse",
            NovaToolPlaid.inverseFor("item_remove") == null && NovaToolPlaid.compensatingFor("item_remove") != null
        )
        // A minted packet carries exactly one of the two keys.
        check(
            "write: mint carries inverse xor compensating_action",
            (view404?.mint?.has("inverse") ?: false) xor (view404?.mint?.has("compensating_action") ?: false)
        )
        // Prior-read coverage: GitHub + Spotify name a read for
        // every census write (full synthetic args).
        val ghArgs = JSONObject()
            .put("owner", "o").put("repo", "r").put("number", 3)
            .put("path", "a/b.txt").put("gist_id", "g1").put("kind", "star")
        var priorOk = true
        var priorDetail = ""
        for (op in NovaToolGithub.WRITE_OPS) {
            if (NovaToolGithub.priorPathFor(op, ghArgs) == null) { priorOk = false; priorDetail = "github/$op" }
        }
        check("prior: every GitHub write names its prior read", priorOk, priorDetail)
        val spArgs = JSONObject()
            .put("playlist_id", "p1").put("kind", "track").put("id", "t1")
        priorOk = true; priorDetail = ""
        for (op in NovaToolSpotify.WRITE_OPS) {
            if (NovaToolSpotify.priorReadOpFor(op, spArgs) == null) { priorOk = false; priorDetail = "spotify/${op.name}" }
        }
        check("prior: every Spotify write names its prior read", priorOk, priorDetail)
        // Source pins: the remaining tools capture before dispatch.
        val dropboxText = src("NovaToolDropbox.kt")
        val dropboxRegion = dropboxText.substringAfter("fun runDropboxTool")
        check(
            "pin: dropbox captures before its write dispatch",
            dropboxRegion.indexOf("priorReadFor(op, args)") >= 0 &&
                dropboxRegion.indexOf("priorReadFor(op, args)") < dropboxRegion.indexOf("when (op)")
        )
        val zoomText = src("NovaToolZoom.kt")
        var zoomOk = true
        for (op in NovaToolZoom.WRITE_OPERATIONS) {
            if (!zoomText.contains("beginPacket(\"$op\"")) zoomOk = false
        }
        check("pin: every Zoom write op stands behind its packet begin", zoomOk)
        val plaidText = src("NovaToolPlaid.kt")
        val itemRemoveRegion = plaidText.substringAfter("private fun runItemRemove").substringBefore("fun inverseFor")
        check(
            "pin: plaid reads the item before removing it",
            itemRemoveRegion.indexOf("\"/item/get\"") >= 0 &&
                itemRemoveRegion.indexOf("\"/item/get\"") < itemRemoveRegion.indexOf("\"/item/remove\"")
        )
        val githubText = src("NovaToolGithub.kt")
        check(
            "pin: github captures before execute",
            githubText.indexOf("beginConnectorWrite") >= 0 &&
                githubText.indexOf("beginConnectorWrite") < githubText.indexOf("execute(op, args, record)")
        )
        val spotifyText = src("NovaToolSpotify.kt")
        check(
            "pin: spotify captures before its write call",
            spotifyText.indexOf("beginConnectorWrite") >= 0 &&
                spotifyText.indexOf("beginConnectorWrite") < spotifyText.indexOf("call(req, rec.at)")
        )

        // ---------- leg 5: purchase intent ----------
        check("amount: dollar figure read", NovaPackets.amountIn("Pay $12.99 now") == "\$12.99")
        check("amount: suffixed figure read", NovaPackets.amountIn("Total 25 dollars") == "25 dollars")
        check("amount: USD figure read", NovaPackets.amountIn("Total: 12.99 USD") == "12.99 USD")
        check("amount: no figure names none", NovaPackets.amountIn("Buy the thing") == null)
        val beginP = NovaPackets.beginPurchaseIntent(storeDir, "com.shop.app Checkout", "\$12.99", "com.shop.app")
        check("purchase: begin is ready", beginP is NovaPackets.Begin.Ready)
        val gP = (beginP as NovaPackets.Begin.Ready).guard
        val fP = NovaPackets.packetFile(storeDir, gP.packetId)
        check("purchase: intent stands on disk before any verdict", fP.isFile && fP.readLines().size == 1)
        val viewP = NovaPackets.readPacket(storeDir, gP.packetId)
        check("purchase: merchant carried", viewP?.mint?.optString("merchant", "") == "com.shop.app Checkout")
        check("purchase: amount carried", viewP?.mint?.optString("amount", "") == "\$12.99")
        check("purchase: amount_stated stands true", viewP?.mint?.optBoolean("amount_stated", false) == true)
        check("purchase: wallet surface carried", viewP?.mint?.optString("wallet_surface", "") == "com.shop.app")
        check("purchase: approval id is the guard's ask id", viewP?.mint?.optString("approval_id", "") == gP.approvalId && gP.approvalId.startsWith("ask-pkt-"))
        check(
            "purchase: cancel/refund path named before approval",
            viewP?.mint?.optString("cancel_refund_path", "") == NovaPackets.CANCEL_REFUND_PATH
        )
        NovaPackets.recordPurchaseVerdict(gP, NovaGate.Verdict.ALLOW)
        check("purchase: verdict appends after the intent", fP.readLines().size == 2)
        val beginP2 = NovaPackets.beginPurchaseIntent(storeDir, "com.shop.app", null, "com.shop.app")
        val gP2 = (beginP2 as NovaPackets.Begin.Ready).guard
        val viewP2 = NovaPackets.readPacket(storeDir, gP2.packetId)
        check(
            "purchase: unstated amount says so plainly",
            viewP2?.mint?.optString("amount", "") == "not stated at this point" &&
                viewP2?.mint?.optBoolean("amount_stated", true) == false
        )
        NovaPackets.recordPurchaseVerdict(gP2, NovaGate.Verdict.DENY_OWNER)
        val autoText = src("NovaAutoRun.kt")
        val paymentishRegion = autoText.substringAfter("val paymentish")
        // SO-179-2 re-pin 2026-11-27 (parent grant at the vc179 bake):
        // build 87's Part 2 appended the stop predicate to every gate
        // ask, so the purchases ask now carries it as the fourth
        // argument; the mint-before-ask order and the ask-id binding
        // (third argument) stand unchanged.
        check(
            "pin: judgeAsk mints the intent before the purchases ask, ask id bound",
            paymentishRegion.indexOf("beginPurchaseIntent") >= 0 &&
                paymentishRegion.indexOf("beginPurchaseIntent") < paymentishRegion.indexOf("NovaGate.awaitApproval") &&
                paymentishRegion.contains("NovaGate.awaitApproval(cap, label, guard.approvalId, { run.isStopRequested() })")
        )

        // ---------- leg 6: the audit joint ----------
        val auditDir = NovaArchive.auditDir(storeDir)
        val auditLines = (auditDir.listFiles { f -> f.name.endsWith(".jsonl") } ?: emptyArray())
            .sortedBy { it.name }
            .flatMap { it.readLines() }
            .filter { it.isNotBlank() }
        check("audit: lines stand in the audit stream", auditLines.isNotEmpty())
        val violations = NovaAudit.verify(auditLines)
        check("audit: verify accepts the packet lifecycles", violations.isEmpty(), violations.take(3).joinToString("; "))
        check("audit: packet_id rides the run payloads", auditLines.any { it.contains("\"packet_id\"") })
        check("audit: no snapshot_id claimed", auditLines.none { it.contains("\"snapshot_id\"") })
        check("audit: no sandbox or egress claims", auditLines.none { it.contains("egress") || it.contains("sandbox") })
        check("audit: every packet run ended", auditLines.count { it.contains("\"run.end\"") } >= 6)

        // ---------- leg 7: classifier ----------
        check("class: mail send", NovaPackets.familyOf("email_send", "send") == NovaPackets.Family.SEND)
        check("class: mail reply", NovaPackets.familyOf("email_reply", "reply") == NovaPackets.Family.SEND)
        check("class: draft send", NovaPackets.familyOf("email_draft", "send") == NovaPackets.Family.SEND)
        check("class: draft create excluded", NovaPackets.familyOf("email_draft", "create") == null)
        check("class: draft update excluded", NovaPackets.familyOf("email_draft", "update") == null)
        check("class: draft delete excluded", NovaPackets.familyOf("email_draft", "delete") == null)
        check("class: sms send", NovaPackets.familyOf("sms", "send") == NovaPackets.Family.SEND)
        check("class: sms non-send excluded", NovaPackets.familyOf("sms", "read") == null)
        check("class: call place", NovaPackets.familyOf("call_phone", "place") == NovaPackets.Family.SEND)
        check("class: call non-place excluded", NovaPackets.familyOf("call_phone", "end") == null)
        check("class: messenger send", NovaPackets.familyOf("messenger", "send") == NovaPackets.Family.SEND)
        check("class: instagram dm send", NovaPackets.familyOf("instagram", "dm_send") == NovaPackets.Family.SEND)
        check("class: instagram publishing excluded", NovaPackets.familyOf("instagram", "post") == null)
        check("class: facebook is not a family", NovaPackets.familyOf("facebook", "post_profile") == null)
        var classOk = true
        var classDetail = ""
        for (op in NovaToolGithub.READ_OPS) {
            if (NovaPackets.familyOf("github", op) != null) { classOk = false; classDetail = "github/$op" }
        }
        for (op in NovaToolGithub.WRITE_OPS) {
            if (NovaPackets.familyOf("github", op) != NovaPackets.Family.CONNECTOR_WRITE) { classOk = false; classDetail = "github/$op" }
        }
        check("class: github follows its census", classOk, classDetail)
        classOk = true; classDetail = ""
        for (op in NovaToolSpotify.READ_OPS) {
            if (NovaPackets.familyOf("spotify", op.name) != null) { classOk = false; classDetail = "spotify/${op.name}" }
        }
        for (op in NovaToolSpotify.WRITE_OPS) {
            if (NovaPackets.familyOf("spotify", op.name) != NovaPackets.Family.CONNECTOR_WRITE) { classOk = false; classDetail = "spotify/${op.name}" }
        }
        check("class: spotify follows its census", classOk, classDetail)
        classOk = true; classDetail = ""
        for (op in NovaToolDropbox.READ_OPS) {
            if (NovaPackets.familyOf("dropbox", op.wire) != null) { classOk = false; classDetail = "dropbox/${op.wire}" }
        }
        for (op in NovaToolDropbox.WRITE_OPS) {
            if (NovaPackets.familyOf("dropbox", op.wire) != NovaPackets.Family.CONNECTOR_WRITE) { classOk = false; classDetail = "dropbox/${op.wire}" }
        }
        check("class: dropbox follows its census", classOk, classDetail)
        classOk = true; classDetail = ""
        for (op in NovaToolZoom.READ_OPERATIONS) {
            if (NovaPackets.familyOf("zoom", op) != null) { classOk = false; classDetail = "zoom/$op" }
        }
        for (op in NovaToolZoom.WRITE_OPERATIONS) {
            if (NovaPackets.familyOf("zoom", op) != NovaPackets.Family.CONNECTOR_WRITE) { classOk = false; classDetail = "zoom/$op" }
        }
        check("class: zoom follows its census", classOk, classDetail)
        classOk = true; classDetail = ""
        for (spec in NovaToolPlaid.OP_TABLE) {
            val want = if (spec.name == "item_remove") NovaPackets.Family.CONNECTOR_WRITE else null
            if (NovaPackets.familyOf("plaid", spec.name) != want) { classOk = false; classDetail = "plaid/${spec.name}" }
        }
        check("class: plaid is item_remove only", classOk, classDetail)
        check("class: unknown tools are not a family", NovaPackets.familyOf("shell", "run") == null && NovaPackets.familyOf("file_write", "write") == null)

        // ---------- leg 8: tool-record filing ----------
        val beginR = NovaPackets.beginSend(storeDir, "email_send", "agentmail", listOf("a@example.com"), body, "messages", null)
        val gR = (beginR as NovaPackets.Begin.Ready).guard
        NovaPackets.recordSendVerdict(gR, NovaGate.Verdict.ALLOW)
        NovaPackets.settleSend(gR, NovaGate.Verdict.ALLOW, fired = true, ok = true, resultText = "message_id=m9", compensatingAction = null)
        check(
            "record: capture lands",
            NovaToolRecord.write(storeDir, "chatfx", "callfx1", "email_send", "the result text")
        )
        val recFile = NovaToolRecord.recordFile(storeDir, "chatfx", "callfx1")
        val header = recFile.readLines().firstOrNull() ?: ""
        check("record: header carries the packet suffix", header.contains(" pkt=${gR.packetId}"), header)
        check(
            "record: header id resolves to the packet file",
            NovaPackets.packetFile(storeDir, gR.packetId).isFile
        )
        NovaPackets.clearRecordId()
        check(
            "record: unbound capture lands",
            NovaToolRecord.write(storeDir, "chatfx", "callfx2", "email_send", "the result text")
        )
        val header2 = NovaToolRecord.recordFile(storeDir, "chatfx", "callfx2").readLines().firstOrNull() ?: ""
        check(
            "record: unbound header is the base form",
            header2.startsWith("#!nova-tool-record v1 tool=email_send") && header2.contains(" chars=") && !header2.contains("pkt="),
            header2
        )

        // ---------- fail-closed boundary ----------
        check(
            "boundary: no store loaded is unguarded, never a refusal",
            NovaPackets.beginSend(null, "email_send", "agentmail", listOf("a@example.com"), body, "messages", null) is NovaPackets.Begin.Unguarded &&
                NovaPackets.beginConnectorWrite(null, "github", "update_issue", "t", NovaPackets.PriorRead("{}", 200), null, "c") is NovaPackets.Begin.Unguarded &&
                NovaPackets.beginPurchaseIntent(null, "m", null, "s") is NovaPackets.Begin.Unguarded
        )
        check(
            "boundary: a mint never overwrites a standing packet",
            !NovaPackets.writeMint(storeDir, NovaPackets.sendMintLine(g1.packetId, "run-x", "email_send", "agentmail", listOf("a@example.com"), body, "messages", null))
        )

        println("VcLd4PacketsFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
