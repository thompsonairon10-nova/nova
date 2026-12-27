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

        // ---- B. the hands routing, the vc206 truth ----
        // vc206 (B1): the privileged helper's direct road is removed
        // whole — directCarried answers false for every kind, the
        // quiet plan travels the screen roads, and the manner ask
        // never lifts on a direct-up witness (no direct road can be up).
        check("B1 hands directCarried answers false for every kind (vc206: no direct road stands)",
            kinds.all { !NovaPhoneHands.directCarried(it) } &&
                !NovaPhoneHands.directCarried("location") &&
                !NovaPhoneHands.directCarried("dnd"),
            "api=$kinds")
        check("B2 sameRoadNote(hotspot) stays gone (its special note left with the direct road)",
            NovaPhoneHands.sameRoadNote("hotspot") == null)
        check("B3 sameRoadNote(location) stands", NovaPhoneHands.sameRoadNote("location") != null)
        check("B4 sameRoadNote(dnd) stands", NovaPhoneHands.sameRoadNote("dnd") != null)
        val quietPlan = NovaPhoneHands.routePlan("hotspot", NovaPhoneHands.Manner.QUIET)
        check("B5 quiet hotspot plan travels the screen roads (vc206)",
            quietPlan == listOf("quick settings tile", "settings screen"), "plan=$quietPlan")
        val livePlan = NovaPhoneHands.routePlan("hotspot", NovaPhoneHands.Manner.LIVE)
        check("B6 live hotspot plan carries no direct road",
            !livePlan.contains("direct"), "plan=$livePlan")
        check("B7 the manner ask stands for hotspot when the road is down and unchosen",
            NovaPhoneHands.mannerAskNeeded("hotspot", false, false, false))
        check("B8 the manner ask still stands with a direct-up witness (no direct road can be up, vc206)",
            NovaPhoneHands.mannerAskNeeded("hotspot", true, false, false))
        check("B9 the manner ask lifts for a chosen manner",
            !NovaPhoneHands.mannerAskNeeded("hotspot", false, true, false) &&
                !NovaPhoneHands.mannerAskNeeded("hotspot", false, false, true))

        // ---- C. the helper is removed (vc206/vc208 retirement pins) ----
        check("C1 NovaDirectLink is absent from the shipped sources (vc206/vc208)",
            !File(tree, "project/src/com/nova/agent/NovaDirectLink.java").isFile())
        check("C2 the helper pill/sentence/downLine seams are absent from Settings and PhoneTools",
            !src(tree, "project/src/com/nova/agent/NovaSettings.kt").contains("NovaDirectLink.") &&
                !src(tree, "project/src/com/nova/agent/NovaPhoneTools.kt").contains("NovaDirectLink."))

        // ---- D. the server is removed (vc206/vc208 retirement pins) ----
        check("D1 NovaDirectServer is absent from the shipped sources (vc206/vc208)",
            !File(tree, "project/src/com/nova/agent/NovaDirectServer.java").isFile())

        // ---- E. the surfaces carry no helper seam (vc206/vc208) ----
        check("E1 no shipped source calls into NovaDirectLink (the helper seam is gone)",
            !src(tree, "project/src/com/nova/agent/NovaSettings.kt").contains("NovaDirectLink.settingsPill()") &&
                !src(tree, "project/src/com/nova/agent/NovaSettings.kt").contains("NovaDirectLink.settingsSentence()") &&
                !src(tree, "project/src/com/nova/agent/NovaPhoneTools.kt").contains("NovaDirectLink.downLine()"))
        val bridge = src(tree, "project/src/com/nova/agent/NovaBridge.java")
        check("E2 the bridge's stale hotspot note is corrected",
            !bridge.contains("whose direct leg cannot"))
        // vc206: the direct leg left with the helper — the bridge
        // carries no TetheringManager note and no stale direct note.
        check("E3 the bridge carries no direct-leg note (the leg left with the helper, vc206)",
            !bridge.contains("TetheringManager leg") && !bridge.contains("whose direct leg cannot"))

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
