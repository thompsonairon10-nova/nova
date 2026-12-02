package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * vc151 (build 59, the phone-power build) — the helper-best
 * pins: hotspot promoted into the direct kinds on the
 * helper-best audit's verdict, the helper's down-state named
 * in outcomes and on the Settings surface, and the Appium
 * knowledge filing into her vault library under the
 * point-and-learn law. Host legs only — the fixture proves
 * the wiring, the routing and the filing; the device legs
 * (the helper started from the phone alone, the hotspot flip
 * read back on the phone) are named in the build's freeze
 * report as DEVICE PROOF PENDING.
 *
 * Args: [0] scratch dir, [1] tree root.
 */
object HelperBestFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, ok: Boolean, detail: String = "") {
        if (ok) { passes++; println("PASS $name") }
        else { failures++; println("FAIL $name :: $detail") }
    }

    private fun src(tree: File, rel: String): String =
        File(tree, rel).readText(Charsets.UTF_8)

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0]); tmp.mkdirs()
        val tree = File(args[1])

        // ---- A. hotspot is a direct kind; the set is exact ----
        check("A1 hotspot is a direct kind", NovaDirectApi.isDirectKind("hotspot"))
        val kinds = NovaDirectApi.DIRECT_KINDS.toSet()
        check(
            "A2 the direct kinds are exactly the six",
            kinds == setOf("bluetooth", "wifi", "data", "nfc", "airplane", "hotspot"),
            "got $kinds"
        )
        check("A3 location is NOT a direct kind (its road is the settings layer)",
            !NovaDirectApi.isDirectKind("location"))
        check("A4 dnd is NOT a direct kind", !NovaDirectApi.isDirectKind("dnd"))

        // ---- B. the hands routing carries hotspot ----
        check("B1 hands directCarried matches the api's direct kinds",
            kinds.all { NovaPhoneHands.directCarried(it) } &&
                !NovaPhoneHands.directCarried("location") &&
                !NovaPhoneHands.directCarried("dnd"),
            "api=$kinds")
        check("B2 sameRoadNote(hotspot) is gone (it has a real road now)",
            NovaPhoneHands.sameRoadNote("hotspot") == null)
        check("B3 sameRoadNote(location) stands", NovaPhoneHands.sameRoadNote("location") != null)
        check("B4 sameRoadNote(dnd) stands", NovaPhoneHands.sameRoadNote("dnd") != null)
        val quietPlan = NovaPhoneHands.routePlan("hotspot", NovaPhoneHands.Manner.QUIET)
        check("B5 quiet hotspot plan starts on the direct road",
            quietPlan.firstOrNull() == "direct", "plan=$quietPlan")
        val livePlan = NovaPhoneHands.routePlan("hotspot", NovaPhoneHands.Manner.LIVE)
        check("B6 live hotspot plan carries no direct road",
            !livePlan.contains("direct"), "plan=$livePlan")
        check("B7 the manner ask stands for hotspot when direct is down and unchosen",
            NovaPhoneHands.mannerAskNeeded("hotspot", false, false, false))
        check("B8 the manner ask lifts for hotspot when direct is up",
            !NovaPhoneHands.mannerAskNeeded("hotspot", true, false, false))

        // ---- C. the helper's down-state, named (host: disarmed) ----
        check("C1 downLine names the disarmed state on host",
            NovaDirectLink.downLine() ==
                "The helper is off — the direct route is not armed, so no direct road ran.",
            "got '${NovaDirectLink.downLine()}'")
        check("C2 the Settings pill reads OFF on host",
            NovaDirectLink.settingsPill() == "OFF", "got '${NovaDirectLink.settingsPill()}'")
        check("C3 the Settings sentence names the off state on host",
            NovaDirectLink.settingsSentence().startsWith("Her helper is off"),
            "got '${NovaDirectLink.settingsSentence()}'")

        // ---- D. source legs: the server's hotspot road ----
        val server = src(tree, "project/src/com/nova/agent/NovaDirectServer.java")
        check("D1 the server carries toggleHotspot", server.contains("toggleHotspot"))
        check("D2 the tethering request is built by reflection",
            server.contains("TetheringManager\$TetheringRequest\$Builder"))
        check("D3 the entitlement UI is suppressed", server.contains("setShouldShowEntitlementUi"))
        check("D4 the entitlement check is exempted", server.contains("setExemptFromEntitlementCheck"))
        check("D5 off travels stopTethering", server.contains("stopTethering"))
        check("D6 state is read via isSoftApEnabled", server.contains("isSoftApEnabled"))
        check("D7 the context is rebased to the shell package",
            server.contains("createPackageContext(\"com.android.shell\""))
        check("D8 the start callback is awaited on a bounded latch",
            server.contains("CountDownLatch") &&
                server.contains("await(TETHER_CALLBACK_WAIT_SEC, TimeUnit.SECONDS)") &&
                server.contains("TETHER_CALLBACK_WAIT_SEC = 10L"))

        // ---- E. source legs: the link and the surfaces ----
        val link = src(tree, "project/src/com/nova/agent/NovaDirectLink.java")
        check("E1 the link carries downLine", link.contains("public static String downLine()"))
        check("E2 the link carries settingsSentence", link.contains("public static String settingsSentence()"))
        check("E3 the link carries settingsPill", link.contains("public static String settingsPill()"))
        val settings = src(tree, "project/src/com/nova/agent/NovaSettings.kt")
        check("E4 Settings carries the Her helper section", settings.contains("\"Her helper\""))
        check("E5 Settings reads the helper pill live", settings.contains("NovaDirectLink.settingsPill()"))
        check("E6 Settings reads the helper sentence live", settings.contains("NovaDirectLink.settingsSentence()"))
        val tools = src(tree, "project/src/com/nova/agent/NovaPhoneTools.kt")
        check("E7 phoneSettingsSet names the helper down-line",
            tools.contains("NovaDirectLink.downLine()"))
        val bridge = src(tree, "project/src/com/nova/agent/NovaBridge.java")
        check("E8 the bridge's stale hotspot note is corrected",
            !bridge.contains("whose direct leg cannot"))
        check("E9 the bridge names the TetheringManager leg",
            bridge.contains("TetheringManager leg"))

        // ---- F. Appium knowledge: the facts + the filing ----
        val factsJson = JSONObject(
            File(tree, "project/assets/vault-library-facts.json").readText(Charsets.UTF_8)
        )
        val ka = factsJson.optJSONArray("knowledge")
        check("F1 the facts carry the knowledge section, five nodes",
            ka != null && ka.length() == 5, "len=${ka?.length()}")
        val knowledge = ArrayList<NovaVaultLibrary.KnowFact>()
        if (ka != null) {
            for (i in 0 until ka.length()) {
                val o = ka.getJSONObject(i)
                knowledge.add(
                    NovaVaultLibrary.KnowFact(
                        o.getString("title"), o.getString("slug"), o.getString("family"),
                        o.getString("l0"), o.getString("body"), o.getString("source")
                    )
                )
            }
        }
        check("F2 every node names its source",
            knowledge.all { it.source == "appium/appium" },
            "sources=${knowledge.map { it.source }}")
        check("F3 the families split three tools / two skills",
            knowledge.count { it.family == "tools" } == 3 &&
                knowledge.count { it.family == "skills" } == 2,
            "families=${knowledge.map { it.family }}")
        check("F4 every node carries substance (l0 + a real body)",
            knowledge.all { it.l0.length > 40 && it.body.length > 200 },
            "lens=${knowledge.map { it.body.length }}")

        // File them into a migrated, empty vault and read back.
        val storeDir = File(tmp, "store"); storeDir.mkdirs()
        val root = JSONObject()
            .put("memories", JSONArray()).put("goals", JSONArray())
            .put("people", JSONArray()).put("chats", JSONArray())
            .put("mdDocs", JSONArray())
        NovaMemoryVault.migrate(storeDir, root)
        val facts = NovaVaultLibrary.Facts(
            emptyList(), emptyList(), emptyList(), emptyList(), emptyList(),
            null, "", "", knowledge
        )
        val report = NovaVaultLibrary.ingestAt(storeDir, facts, 1763832000000L)
        val notes = NovaVaultNotes.scanFolder(storeDir, "library")
        val know = notes.filter { it.id.startsWith("lib-know-") }
        check("F5 five knowledge notes filed", know.size == 5,
            "ids=${know.map { it.id }}")
        check("F6 the ids are the five slugs",
            know.map { it.id }.toSet() == setOf(
                "lib-know-appium-what-it-is", "lib-know-appium-webdriver-protocol",
                "lib-know-appium-uiautomator2-driver", "lib-know-appium-session-capabilities",
                "lib-know-appium-mapping-to-nova"
            ), "ids=${know.map { it.id }}")
        check("F7 tools-family nodes file under library/tools",
            know.filter { it.id.endsWith("what-it-is") || it.id.endsWith("webdriver-protocol") || it.id.endsWith("uiautomator2-driver") }
                .all { it.relPath.contains("/tools/") },
            "paths=${know.map { it.relPath }}")
        check("F8 skills-family nodes file under library/skills",
            know.filter { it.id.endsWith("session-capabilities") || it.id.endsWith("mapping-to-nova") }
                .all { it.relPath.contains("/skills/") },
            "paths=${know.map { it.relPath }}")
        val mapping = know.firstOrNull { it.id == "lib-know-appium-mapping-to-nova" }
        check("F9 the mapping node states the boundary in its body",
            mapping != null && mapping.body.contains("must not model herself") &&
                mapping.body.contains("Source: appium/appium") &&
                mapping.body.contains("nothing from the source was run"),
            "body head=${mapping?.body?.take(120)}")
        val index = notes.firstOrNull { it.id == "lib-index" }
        check("F10 the library root note names the knowledge wing",
            index != null && index.body.contains("Knowledge: 5 pointed-material nodes"),
            "index=${index?.body?.take(200)}")
        check("F11 the ingest report agrees with disk",
            report.notes == notes.size, "report=${report.notes} disk=${notes.size}")
        check("F12 the exact wing counts are unmoved by the knowledge filing",
            notes.count { it.id.startsWith("lib-tool-") } == 0 &&
                notes.count { it.id.startsWith("lib-skill-") } == 0,
            "tools=${notes.count { it.id.startsWith("lib-tool-") }} skills=${notes.count { it.id.startsWith("lib-skill-") }}")

        println("HELPER-BEST: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
