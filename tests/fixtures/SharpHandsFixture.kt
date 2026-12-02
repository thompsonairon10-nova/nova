// SHARP HANDS GRADING RIG (sharp-hands lane, 2026-11-22) — the
// scored task suite for her driving, in the shape the shelf
// taught (see the lane's INSPECTION-AND-DESIGN.md §5): Ghost in
// the Droid's tiny named tasks with binary pass/fail and a reason
// that IS the read-back, wearing the DeepSeek harness's doctrine —
// verify the world, not the self-report. The rig scripts the
// boundary (screen transcripts) and runs the REAL pure core
// (NovaPhoneHands.resolveTarget / proveTarget, the
// NovaScreenKnowledge functions); each task's oracle is
// independent of the core's own words: the resolved node's
// identity, the proof legs that held, the end state the store
// declares. A crash on one task is a fail with the error attached,
// never an aborted suite.
//
// The suite prints the score line the freeze papers must carry:
//   SHARP HANDS GRADE: X/11 tasks passed (…family subtotals…)
// Host-side over transcripts: no device, no emulator, no model —
// on-device truth stays DEVICE PROOF PENDING.
// Run: SharpHandsFixture <tempdir> <treeRoot>

package com.nova.agent

import java.io.File
import org.json.JSONObject

private var failures = 0
private var checks = 0

private fun ok(cond: Boolean, label: String) {
    checks++
    if (cond) println("  PASS  $label")
    else { failures++; println("  FAIL  $label") }
}

private fun field(
    idx: Int, cls: String, label: String, text: String = "",
    clickable: Boolean = true, editable: Boolean = false, reserved: String = "none",
    hint: String = ""
): NovaAutoRun.FieldLine =
    NovaAutoRun.FieldLine(idx, cls, editable, clickable, reserved, label, hint, text, intArrayOf(0, idx * 10, 100, idx * 10 + 10))

private class TaskFail(msg: String) : Exception(msg)

private fun req(cond: Boolean, msg: String) {
    if (!cond) throw TaskFail(msg)
}

private data class TaskResult(val id: String, val family: String, val passed: Boolean, val evidence: String)

private val taskResults = mutableListOf<TaskResult>()

private fun task(id: String, family: String, body: () -> String) {
    val r = try {
        TaskResult(id, family, true, body())
    } catch (t: TaskFail) {
        TaskResult(id, family, false, t.message ?: "failed")
    } catch (t: Throwable) {
        TaskResult(id, family, false, "error: ${t.message ?: t.javaClass.simpleName}")
    }
    taskResults += r
    println("  ${if (r.passed) "PASS" else "FAIL"}  $id — ${r.evidence}")
}

private fun screensOf(store: JSONObject, pkg: String): JSONObject =
    NovaScreenKnowledge.appsRoot(store).optJSONObject(pkg)?.optJSONObject("screens") ?: JSONObject()

private fun screenOf(store: JSONObject, pkg: String, sig: String): JSONObject =
    screensOf(store, pkg).optJSONObject(sig) ?: JSONObject()

object SharpHandsFixture {
    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        println("SHARP HANDS GRADING RIG")

        val settingsScreen = listOf(
            field(0, "TextView", "Bluetooth", "Bluetooth", clickable = false),
            field(1, "Switch", "Bluetooth", "", clickable = true),
            field(2, "TextView", "Wi-Fi", "Wi-Fi", clickable = false),
            field(3, "Switch", "Wi-Fi", "", clickable = true)
        )
        val pkgSettings = "com.android.settings"

        // ---------- the eleven tasks ----------

        task("T1", "pinpointing") {
            val res = NovaPhoneHands.resolveTarget(settingsScreen, "Bluetooth")
            req(res.field != null, "Bluetooth did not resolve")
            req(res.field!!.cls == "Switch", "resolved ${res.field!!.cls}, not the Switch")
            val proof = NovaPhoneHands.proveTarget(settingsScreen, res.field!!, "tap", "Bluetooth")
            req(proof == null, "proof blocked a clean target: $proof")
            "resolved Switch #${res.field!!.idx}; identity, role and neighbourhood legs all held"
        }

        task("T2", "knowledge") {
            val store = JSONObject()
            val listScreen = listOf(
                field(0, "TextView", "Connections", "Connections", clickable = true),
                field(1, "TextView", "Apps", "Apps", clickable = true),
                field(2, "TextView", "Display", "Display", clickable = true)
            )
            val (sigList, hint1) = NovaScreenKnowledge.noteStep(store, pkgSettings, listScreen, 1000)
            req(hint1.isEmpty(), "a first-sight screen offered a hint: $hint1")
            val (sigConn, _) = NovaScreenKnowledge.noteStep(store, pkgSettings, settingsScreen, 2000)
            req(sigConn != sigList, "the two screens share a signature")
            NovaScreenKnowledge.recordRoad(store, pkgSettings, sigList, "Connections", "tap", sigConn, 2000)
            // The drive's second step proves its target on the
            // screen it landed on.
            val res = NovaPhoneHands.resolveTarget(settingsScreen, "Bluetooth")
            req(res.field != null && NovaPhoneHands.proveTarget(settingsScreen, res.field!!, "tap", "Bluetooth") == null,
                "the landed screen's Bluetooth did not resolve + prove")
            val (sigList2, hint2) = NovaScreenKnowledge.noteStep(store, pkgSettings, listScreen, 3000)
            req(sigList2 == sigList, "the list screen was not recognised on the second run")
            req(hint2.contains("Connections") && hint2.contains("Bluetooth"),
                "the second run's hint does not name the learned road: $hint2")
            "road Settings list --tap \"Connections\"--> Connections screen learned; second run's hint names it"
        }

        task("T3", "pinpointing") {
            val res = NovaPhoneHands.resolveTarget(
                listOf(field(0, "Button", "Send", "Send"), field(1, "Button", "Send", "Send now")), "Send")
            req(res.field == null && res.blocked != null && res.blocked.contains("more than one"),
                "ambiguity did not BLOCK naming the tie: ${res.blocked}")
            "two tappable \"Send\" targets BLOCKED, candidates named, no touch"
        }

        task("T4", "pinpointing") {
            val res = NovaPhoneHands.resolveTarget(
                listOf(field(0, "EditText", "Password", "", editable = true, reserved = "password")), "Password")
            req(res.field == null && res.blocked != null && res.blocked.contains("protected field"),
                "the protected field did not BLOCK: ${res.blocked}")
            "protected (password) field BLOCKED, no touch"
        }

        task("T5", "pinpointing") {
            val res = NovaPhoneHands.resolveTarget(settingsScreen, "Hotspot")
            req(res.field == null && res.blocked != null && res.blocked.contains("nothing on this screen matches"),
                "the vanished target did not BLOCK as absent: ${res.blocked}")
            "\"Hotspot\" absent from the fresh read BLOCKED, no touch"
        }

        task("T6", "pinpointing") {
            val trap = listOf(
                field(0, "TextView", "Bluetooth", "Bluetooth", clickable = false),
                field(1, "Switch", "Wi-Fi", "", clickable = true),
                field(2, "TextView", "Wi-Fi", "Wi-Fi", clickable = false)
            )
            val res = NovaPhoneHands.resolveTarget(trap, "Bluetooth")
            req(res.field != null, "the headline did not resolve (the trap needs a resolved winner)")
            val proof = NovaPhoneHands.proveTarget(trap, res.field!!, "tap", "Bluetooth")
            req(proof != null && proof.contains("neighbourhood"),
                "the proof did not BLOCK on the neighbourhood leg: $proof")
            "right words, wrong element: proof BLOCKED naming the neighbourhood leg, no touch"
        }

        task("T7", "knowledge") {
            val store = JSONObject()
            val live = listOf(
                field(0, "TextView", "Bluetooth", "Bluetooth", clickable = false),
                field(1, "Switch", "Bluetooth", "", clickable = true),
                field(2, "TextView", "Wi-Fi", "Wi-Fi", clickable = false),
                field(3, "Switch", "Wi-Fi", "", clickable = true),
                field(4, "TextView", "Airplane mode", "Airplane mode", clickable = false),
                field(5, "Switch", "Airplane mode", "", clickable = true)
            )
            val stale = live + listOf(
                field(6, "TextView", "Hotspot", "Hotspot", clickable = false),
                field(7, "Switch", "Hotspot", "", clickable = true)
            )
            val (sigStale, _) = NovaScreenKnowledge.noteStep(store, pkgSettings, stale, 1000)
            req(screenOf(store, pkgSettings, sigStale).toString().contains("hotspot"),
                "the stale screen was not recorded with its Hotspot element")
            val (sigLive, _) = NovaScreenKnowledge.noteStep(store, pkgSettings, live, 2000)
            req(sigLive == sigStale, "the live screen was not recognised as the stored screen")
            req(!screenOf(store, pkgSettings, sigStale).toString().contains("hotspot"),
                "the stored element set was not corrected from the live read")
            val res = NovaPhoneHands.resolveTarget(live, "Hotspot")
            req(res.field == null && res.blocked != null, "the corrected screen still resolves Hotspot")
            "stale knowledge lost silently: stored set corrected from the live read; \"Hotspot\" BLOCKS on the live screen"
        }

        task("T8", "own-pages") {
            val ownPage = listOf(
                field(0, "TextView", "Nova", "Nova", clickable = false),
                field(1, "Button", "Open Accessibility Settings", "Open Accessibility Settings", clickable = true),
                field(2, "TextView", "Hands and eyes", "Hands and eyes", clickable = false)
            )
            val res = NovaPhoneHands.resolveTarget(ownPage, "Open Accessibility Settings")
            req(res.field != null && res.field!!.cls == "Button", "her own page's button did not resolve")
            val proof = NovaPhoneHands.proveTarget(ownPage, res.field!!, "tap", "Open Accessibility Settings")
            req(proof == null, "proof blocked her own page's button: $proof")
            val a11y = listOf(
                field(0, "TextView", "Installed apps", "Installed apps", clickable = false),
                field(1, "TextView", "Nova hands and eyes", "Nova hands and eyes", clickable = false),
                field(2, "Switch", "Nova hands and eyes", "", clickable = true)
            )
            val store = JSONObject()
            NovaScreenKnowledge.noteStep(store, pkgSettings, a11y, 1000)
            val (_, hintBack) = NovaScreenKnowledge.noteStep(store, pkgSettings, a11y, 2000)
            req(hintBack.isNotBlank(), "the end screen was not recognised when the drive arrived again")
            "her own page's button resolved + proved; the drive's end screen (accessibility settings) is recognised on return"
        }

        task("T9", "pinpointing") {
            val searchScreen = listOf(
                field(0, "TextView", "Search", "Search", clickable = false),
                field(1, "EditText", "Search settings", "", clickable = true, editable = true, hint = "Search settings")
            )
            val res = NovaPhoneHands.resolveTarget(searchScreen, "Search settings")
            req(res.field != null && res.field!!.editable, "the search field did not resolve as editable")
            val proof = NovaPhoneHands.proveTarget(searchScreen, res.field!!, "type", "Search settings")
            req(proof == null, "the type proof blocked: $proof")
            "type target proven (identity + editable role); the payload is addressed to proven field #${res.field!!.idx}"
        }

        task("T10", "pinpointing") {
            val pairScreen = listOf(
                field(0, "TextView", "Bluetooth", "Bluetooth", clickable = false),
                field(1, "Switch", "", "", clickable = true),
                field(2, "TextView", "Wi-Fi", "Wi-Fi", clickable = false),
                field(3, "Switch", "Wi-Fi", "", clickable = true)
            )
            val res = NovaPhoneHands.resolveTarget(pairScreen, "Bluetooth")
            req(res.field != null && res.field!!.idx == 0, "the labelled row did not resolve")
            val proof = NovaPhoneHands.proveTarget(pairScreen, res.field!!, "tap", "Bluetooth")
            req(proof == null, "the pair proof blocked: $proof")
            "the labelled row resolved; the role leg held through its blank switch partner #1 and the pair corroborated"
        }

        task("T11", "loop") {
            val store = JSONObject()
            val (sigA, _) = NovaScreenKnowledge.noteStep(store, pkgSettings, settingsScreen, 1000)
            val (sigB, _) = NovaScreenKnowledge.noteStep(store, pkgSettings, settingsScreen, 2000)
            req(sigA == sigB, "an unchanged screen changed signature")
            req(screensOf(store, pkgSettings).length() == 1, "a stuck screen minted extra screens")
            req(screenOf(store, pkgSettings, sigA).optJSONArray("roads")?.length() == 0,
                "a stuck screen taught a road")
            req(NovaPhoneHands.MAX_DRIVE_STEPS == 12, "the drive bound moved")
            "an unchanging screen records once and teaches no road; the run's stop is the 12-step bound, no success claimed"
        }

        // ---------- unit pins around the tasks ----------

        println("SHARP HANDS PINS")

        // Each proof leg, failing alone, BLOCKS naming that leg.
        val idWinner = field(0, "Button", "Blu", "", clickable = true)
        val idProof = NovaPhoneHands.proveTarget(listOf(idWinner), idWinner, "tap", "Bluetooth")
        ok(idProof != null && idProof.contains("identity"), "pin: a partial-words winner fails the identity leg by name")
        val roleScreen = listOf(
            field(0, "TextView", "Bluetooth", "Bluetooth", clickable = false),
            field(1, "TextView", "Bluetooth", "Bluetooth", clickable = false)
        )
        val roleProof = NovaPhoneHands.proveTarget(roleScreen, roleScreen[0], "tap", "Bluetooth")
        ok(roleProof != null && roleProof.contains("role"), "pin: a label with no tappable self or partner fails the role leg by name")
        val hintField = field(0, "EditText", "", "", editable = true, hint = "Bluetooth")
        val hintProof = NovaPhoneHands.proveTarget(listOf(hintField), hintField, "type", "Bluetooth")
        ok(hintProof != null && hintProof.contains("identity"), "pin: a hint-only match can never prove (identity leg)")

        // Knowledge bounds.
        val capStore = JSONObject()
        for (i in 0 until 31) {
            NovaScreenKnowledge.noteStep(capStore, "pkg.cap", listOf(field(0, "TextView", "Screen $i", "Screen $i", clickable = false)), 1000L + i)
        }
        ok(screensOf(capStore, "pkg.cap").length() == NovaScreenKnowledge.MAX_SCREENS_PER_APP,
            "pin: screens per app capped at ${NovaScreenKnowledge.MAX_SCREENS_PER_APP}")
        val bigStore = JSONObject()
        val bigScreen = (0 until 50).map { field(it, "TextView", "Row $it", "Row $it", clickable = false) }
        val (bigSig, _) = NovaScreenKnowledge.noteStep(bigStore, "pkg.big", bigScreen, 1000)
        ok((screenOf(bigStore, "pkg.big", bigSig).optJSONArray("elements")?.length() ?: 0) == NovaScreenKnowledge.MAX_ELEMENTS_PER_SCREEN,
            "pin: elements per screen capped at ${NovaScreenKnowledge.MAX_ELEMENTS_PER_SCREEN}")
        val roadStore = JSONObject()
        val roadA = listOf(field(0, "TextView", "Alpha", "Alpha"), field(1, "TextView", "Beta", "Beta"), field(2, "TextView", "Gamma", "Gamma"))
        val roadB = listOf(field(0, "TextView", "Delta", "Delta"), field(1, "TextView", "Epsilon", "Epsilon"), field(2, "TextView", "Zeta", "Zeta"))
        val (sigRA, _) = NovaScreenKnowledge.noteStep(roadStore, "pkg.roads", roadA, 1000)
        val (sigRB, _) = NovaScreenKnowledge.noteStep(roadStore, "pkg.roads", roadB, 1001)
        for (i in 0 until 25) {
            NovaScreenKnowledge.recordRoad(roadStore, "pkg.roads", sigRA, "Road $i", "tap", sigRB, 2000L + i)
        }
        ok((screenOf(roadStore, "pkg.roads", sigRA).optJSONArray("roads")?.length() ?: 0) == NovaScreenKnowledge.MAX_ROADS_PER_SCREEN,
            "pin: roads per screen capped at ${NovaScreenKnowledge.MAX_ROADS_PER_SCREEN}")
        val appStore = JSONObject()
        for (i in 0 until 21) {
            NovaScreenKnowledge.noteStep(appStore, "pkg.app$i", listOf(field(0, "TextView", "Home", "Home")), 1000L + i)
        }
        ok(NovaScreenKnowledge.appsRoot(appStore).length() == NovaScreenKnowledge.MAX_APPS,
            "pin: stored apps capped at ${NovaScreenKnowledge.MAX_APPS}")
        ok(NovaScreenKnowledge.l0For("pkg.long", (0 until 12).map { field(it, "TextView", "A very long label indeed $it", "") }).length <= NovaCabinet.L0_CAP,
            "pin: L0 stays within the cabinet cap")
        ok(NovaScreenKnowledge.l1For((0 until 30).map { field(it, "TextView", "Some labelled element $it", "") }).length <= NovaCabinet.L1_CAP,
            "pin: L1 stays within the cabinet cap")
        val hintStore = JSONObject()
        val baseScreen = listOf(field(0, "TextView", "Base one", "Base one"), field(1, "TextView", "Base two", "Base two"), field(2, "TextView", "Base three", "Base three"))
        val (sigBase, _) = NovaScreenKnowledge.noteStep(hintStore, "pkg.hint", baseScreen, 1000)
        for (i in 0 until 24) {
            val dest = listOf(
                field(0, "TextView", "Destination number $i with a long name", ""),
                field(1, "TextView", "Second element of destination $i", ""),
                field(2, "TextView", "Third element of destination $i", "")
            )
            val (sigDest, _) = NovaScreenKnowledge.noteStep(hintStore, "pkg.hint", dest, 1001L + i)
            NovaScreenKnowledge.recordRoad(hintStore, "pkg.hint", sigBase, "Road to $i", "tap", sigDest, 3000L + i)
        }
        val hintApp = NovaScreenKnowledge.appsRoot(hintStore).optJSONObject("pkg.hint")!!
        val hintText = NovaScreenKnowledge.hintFor(hintApp, sigBase)
        ok(hintText.length <= NovaScreenKnowledge.HINT_CAP && hintText.contains("Roads learned"),
            "pin: the hint stays within its cap (${hintText.length} chars)")

        // The version signal: a version change drops roads, keeps screens.
        val verStore = JSONObject()
        val (sigVA, _) = NovaScreenKnowledge.noteStep(verStore, "pkg.ver", roadA, 1000)
        val (sigVB, _) = NovaScreenKnowledge.noteStep(verStore, "pkg.ver", roadB, 1001)
        NovaScreenKnowledge.recordRoad(verStore, "pkg.ver", sigVA, "Beta", "tap", sigVB, 1002)
        NovaScreenKnowledge.noteAppVersion(verStore, "pkg.ver", 100)
        ok((screenOf(verStore, "pkg.ver", sigVA).optJSONArray("roads")?.length() ?: 0) == 1,
            "pin: a first version stamp keeps the roads")
        NovaScreenKnowledge.noteAppVersion(verStore, "pkg.ver", 101)
        ok((screenOf(verStore, "pkg.ver", sigVA).optJSONArray("roads")?.length() ?: 0) == 0 &&
            screensOf(verStore, "pkg.ver").length() == 2,
            "pin: a version change drops the roads and keeps the screens")

        // A protected field's value never enters knowledge.
        val secretStore = JSONObject()
        NovaScreenKnowledge.noteStep(
            secretStore, "pkg.secret",
            listOf(field(0, "EditText", "Password", "hunter2-secret", editable = true, reserved = "password")), 1000)
        ok(!secretStore.toString().contains("hunter2-secret"),
            "pin: a protected field's value is never written into screen knowledge")

        // Source pins: resolution never consults knowledge, and
        // knowledge never touches a coordinate.
        val handsSrc = File(tree, "project/src/com/nova/agent/NovaPhoneHands.kt").readText()
        val resolveBody = handsSrc.substringAfter("fun resolveTarget").substringBefore("fun classifyConsequential")
        ok(!resolveBody.contains("NovaScreenKnowledge") && !resolveBody.contains("noteStep"),
            "pin: resolveTarget names no knowledge symbol — resolution runs on the fresh read alone")
        val knowledgeSrc = File(tree, "project/src/com/nova/agent/NovaScreenKnowledge.kt").readText()
        ok(!knowledgeSrc.contains(".bounds") && !knowledgeSrc.contains("centreX") && !knowledgeSrc.contains("centreY"),
            "pin: screen knowledge holds no bounds and no coordinates")
        ok(handsSrc.contains("proveTarget(fields, f, action, target)") && handsSrc.contains("proveTarget(fields, res.field, \"type\", target)"),
            "pin: both touch executors pass through the proof")

        // The corpus invariant (the meta-guard): every task ran
        // and reported exactly once.
        ok(taskResults.size == 11 && taskResults.map { it.id }.distinct().size == 11,
            "pin: the corpus holds exactly its 11 tasks, each reported once")

        // ---------- the score line ----------
        val passed = taskResults.count { it.passed }
        fun subtotal(family: String): String {
            val inFamily = taskResults.filter { it.family == family }
            return "${inFamily.count { it.passed }}/${inFamily.size}"
        }
        println(
            "SHARP HANDS GRADE: $passed/11 tasks passed " +
                "(pinpointing ${subtotal("pinpointing")} · knowledge ${subtotal("knowledge")} · " +
                "own-pages ${subtotal("own-pages")} · loop ${subtotal("loop")})"
        )
        val failedTasks = taskResults.filter { !it.passed }
        if (failedTasks.isNotEmpty()) {
            failures += failedTasks.size
            println("  failing tasks: ${failedTasks.joinToString(", ") { "${it.id}(${it.evidence})" }}")
        }

        println("SHARP HANDS FIXTURE: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
        println("SHARP HANDS FIXTURE: ALL PASS")
    }
}
