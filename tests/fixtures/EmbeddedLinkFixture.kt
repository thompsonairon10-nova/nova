package com.nova.agent

import java.io.File
import java.util.Base64
import org.json.JSONObject
import kotlin.system.exitProcess

/**
 * BUILD 29 LEG 6 — EMBEDDED LINKS, AUTOMATIC LINK-UP
 * (owner order 2026-12-02 15:19 EST: "Embedded the links
 * so it automatically link up").
 *
 * Proven here, against fake ports only (in-memory
 * transports; NO sockets):
 *  - the recognizer: each pairing shape classifies to
 *    its door with its payload verbatim; near-misses and
 *    prose stay unclassified (they keep the chat road);
 *  - the manifest carries NO scheme registration for
 *    the removed door (build 30 took it out whole), the
 *    share filter stands, and NO app-link path claim
 *    stands for the OpenCode connect path (the honest
 *    non-claim);
 *  - a shared OpenCode connect link redeems through the
 *    OpenCode pair core: token + origin only; a spent
 *    code's report names that codes work once;
 *  - the wiring: the activity takes VIEW links and
 *    shared text through the recognizer and routes each
 *    found link to its own door's acceptIncoming.
 */
object EmbeddedLinkFixture {
    private var checks = 0
    private var failures = 0

    private fun ok(cond: Boolean, name: String) {
        checks++
        if (cond) println("  ok $name") else { failures++; println("  FAIL $name") }
    }

    private fun src(tree: File, rel: String): String {
        val f = File(tree, rel)
        return if (f.isFile) f.readText() else ""
    }

    // ---------- fakes ----------

    private class IntakeOcVault : NovaOpenCodeLink.TokenVault {
        var held: String = ""
        override fun store(token: String): Boolean { held = token; return true }
        override fun read(): String = held
        override fun remove() { held = "" }
    }

    private class IntakeOcTransport(var redeemCode: Int = 200, var redeemBody: String = "") :
        NovaOpenCodeLink.OpenCodeTransport {
        val requests = ArrayList<String>()
        override fun request(method: String, origin: String, path: String, token: String, body: String?): NovaOpenCodeLink.Reply {
            requests.add("$method $origin$path auth=${token.isNotEmpty()}")
            if (path.startsWith("/auth/connect/")) return NovaOpenCodeLink.Reply(redeemCode, redeemBody)
            return NovaOpenCodeLink.Reply(404, "{}")
        }
    }

    private fun b64url(text: String): String =
        Base64.getUrlEncoder().withoutPadding().encodeToString(text.toByteArray(Charsets.UTF_8))

    private val MAUS_LINK: String by lazy {
        val endpoints = b64url("""[{"url":"http://maus-pc.example:8810","kind":"lan","priority":0}]""")
        "openmausbot://pair?address=maus-pc.example%3A8810&token=FIXTURECREDENTIAL0001" +
            "&name=Fixture%20PC&hosts=maus-pc.example&endpoints=$endpoints" +
            "&secretKey=FIXTURESECRETKEY_invented_0123456789"
    }

    private val OC_ORIGIN = "http://harlem-pc.ts.net:49374"
    private val OC_CODE = "ocpairCODE123invented"
    private val OC_LINK = "$OC_ORIGIN/auth/connect/$OC_CODE"
    private val OC_TOKEN = "oct_FIXTURETOKEN_invented_0123456789abcdef"

    // ---------- sections ----------

    private fun classifyChecks() {
        println("== the recognizer ==")
        ok(NovaLinkIntake.classify(MAUS_LINK) == null, "a Maus pairing link no longer classifies — the door is out (build 30), it stays chat text")
        val o = NovaLinkIntake.classify(OC_LINK)
        ok(o != null && o.door == NovaLinkIntake.Door.OPENCODE && o.payload == OC_LINK, "an OpenCode connect link classifies to the OpenCode door, verbatim")
        val oTls = NovaLinkIntake.classify("https://tunnel.example/auth/connect/$OC_CODE")
        ok(oTls != null && oTls.door == NovaLinkIntake.Door.OPENCODE, "an https (tunnel) connect link classifies the same")
        val t = NovaLinkIntake.classify("NOVA1-FIXTURECODE0123456789")
        ok(t != null && t.door == NovaLinkIntake.Door.TAILSCALE, "a NOVA1- code classifies to the Tailscale door")
        ok(NovaLinkIntake.classify("  $OC_LINK  ")?.door == NovaLinkIntake.Door.OPENCODE, "a shared link with share-sheet whitespace still classifies (trimmed)")
        ok(NovaLinkIntake.classify("hello, how are you") == null, "plain chat text does not classify")
        ok(NovaLinkIntake.classify("openmausbot://other?x=1") == null, "no openmausbot shape classifies at all (build 30)")
        ok(NovaLinkIntake.classify("look at this: $OC_LINK — wild") == null, "a link buried in prose does not classify (the whole-text rule — it stays a chat message)")
        ok(NovaLinkIntake.classify("http://harlem-pc.ts.net:49374/settings") == null, "another page on the same origin does not classify")
        ok(NovaLinkIntake.classify(OC_CODE) == null, "a bare OpenCode code does not classify (opaque — the door's field reads it against a standing origin)")
        ok(NovaLinkIntake.classify("") == null, "empty text does not classify")
    }

    private fun manifestChecks(tree: File) {
        println("== the manifest ==")
        val manifest = src(tree, "project/AndroidManifest.xml")
        ok(manifest.isNotEmpty(), "the manifest reads from the tree")
        ok(!manifest.contains("openmausbot"),
            "no openmausbot scheme registration stands in the manifest (build 30)")
        ok(manifest.contains("android.intent.action.SEND") && manifest.contains("text/plain"),
            "the share-sheet filter stands (the OpenCode + NOVA1- embedded road)")
        ok(!manifest.contains("auth/connect"),
            "no app-link claim stands for the OpenCode connect path (arbitrary origin — the honest non-claim)")
    }

    private fun opencodeRedeemChecks() {
        println("== a shared OpenCode link redeems ==")
        val transport = IntakeOcTransport(200, """{"token":"$OC_TOKEN"}""")
        val vault = IntakeOcVault()
        val root = JSONObject()
        val found = NovaLinkIntake.classify(OC_LINK)!!
        val (okPair, report) = NovaOpenCodeLink.pairCore(root, found.payload, transport, vault)
        ok(okPair, "the shared link pairs through the OpenCode core ($report)")
        ok(vault.held == OC_TOKEN, "the session token lands in the vault")
        ok(!root.toString().contains(OC_TOKEN), "the token stands nowhere in the root record (token + origin only)")
        ok(root.optString("origin", "") == OC_ORIGIN, "the origin the link named is what stands")

        val spentTransport = IntakeOcTransport(401, "{}")
        val spentVault = IntakeOcVault()
        val (okSpent, spentReport) = NovaOpenCodeLink.pairCore(JSONObject(), OC_LINK, spentTransport, spentVault)
        ok(!okSpent && spentReport.contains("work once"), "a spent code names itself: codes work once, in the report")
        ok(spentVault.held.isEmpty(), "a spent code stores nothing")
    }

    private fun wiringPins(tree: File) {
        println("== the wiring (source pins) ==")
        val base = "project/src/com/nova/agent"
        val act = src(tree, "$base/NovaMainActivity.kt")
        ok(!act.contains("takePairLink"), "no tapped-link VIEW intake stands in the activity (build 30)")
        ok(act.contains("NovaLinkIntake.classify("), "shared text and tapped links run through the recognizer")
        ok(act.contains("deliverSharedTextNow(sharedText)"), "a warm share takes the classifying delivery, not the bare chat road")
        ok(act.contains("NovaSettingsOpenCode.acceptIncoming(this, found.payload)"), "a found OpenCode link routes to the OpenCode door")
        ok(act.contains("NovaSettingsLink.acceptIncomingCode(found.payload)"), "a found NOVA1- code routes to the Tailscale door")
        val oc = src(tree, "$base/NovaSettingsOpenCode.kt")
        ok(oc.contains("fun acceptIncoming(") && oc.contains("redeem(act, raw)"), "the OpenCode door redeems an incoming link on arrival")
        val link = src(tree, "$base/NovaSettingsLink.kt")
        ok(link.contains("fun acceptIncomingCode(raw: String)"), "the Tailscale door stands an incoming code in its field")
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args.getOrElse(1) { "" })
        classifyChecks()
        manifestChecks(tree)
        opencodeRedeemChecks()
        wiringPins(tree)
        println("EmbeddedLinkFixture: ${if (failures == 0) "ALL PASS" else "FAILURES"} ($checks checks, $failures failures)")
        if (failures > 0) exitProcess(1)
    }
}
