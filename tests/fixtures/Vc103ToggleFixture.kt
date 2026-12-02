package com.nova.agent

import java.io.File

/**
 * Vc103ToggleFixture — host proof for vc103 / v15.5.16
 * (charter §3 fixtures + INSPECTION-AND-DESIGN §4; owner
 * device report 2026-11-19 17:00 EST: "turn Bluetooth off"
 * failed end-to-end on his Galaxy A16 — the tile route ran
 * its bounded attempts and the Settings route ran, and the
 * state still read ON; Scope A ordered the same day,
 * 17:08 EST: her own direct route, built in).
 *
 * Machinery level only, against RECORDED SHAPES. No check
 * here claims device proof: DEVICE PROOF PENDING over
 * everything this fixture exercises.
 *
 * Seams used (named honestly, per the lane brief):
 *  - The panel shapes are faked at the SAME seam the
 *    production engine reads the screen through: a recorded
 *    node tree standing in for the accessibility window,
 *    searched with the production matcher's semantics
 *    (case-insensitive substring over text +
 *    contentDescription, first match wins — findByText) and
 *    the production switch-near-label walk (the label node,
 *    its ancestors up to 4, their subtrees, first checkable —
 *    switchStateNear's walk), extended with the actuating
 *    half vc103 adds (click that switch).
 *  - The route-order engine below is a fixture-local model
 *    of the chartered order (direct → tile → Settings →
 *    honest BLOCKED, state re-read before every actuation
 *    and verified after, attempts bounded at 3 on the tile
 *    route). There is NO NovaDirectLink seam in the frozen
 *    tree this fixture was written against — the direct leg
 *    is faked at this same screen seam (a fake helper whose
 *    up/down/fails state the cases set), and the production
 *    wiring is pinned by the W1/W2 lanes' own fixtures.
 *  - Production coupling that DOES exist in the frozen tree
 *    is pinned directly: PhoneControlSpec's table (the 7
 *    kinds, Bluetooth's single tile synonym — the thinnest
 *    table, Track B's finding) and the shipped documents
 *    this build lands (phone-settings.md, direct-route.md,
 *    updates.md, index.md), including the hotspot honesty
 *    wording: with the raw-binder leg unverified in-build,
 *    hotspot is NOT on the direct route.
 *
 * Cases (INSPECTION-AND-DESIGN §4):
 *  (a) One UI detail-panel shape: tap opens the panel → the
 *      next step toggles the panel's own switch → the
 *      system re-read verifies.
 *  (b) Plain-toggle tile shape: behaviour unchanged.
 *  (c) No-matching-control panel: recovery re-open on the
 *      next bounded attempt, then the honest BLOCKED with
 *      its evidence.
 *  (d) Route order: helper up → the direct route is taken
 *      and NAMED in the success text; helper absent → the
 *      tapping routes; direct attempted but failed → fall
 *      through to tapping with the failure evidence
 *      preserved, then BLOCKED.
 *  (e) Hotspot honesty: with the raw-binder leg unverified,
 *      hotspot never claims the direct route — even with
 *      the helper up it travels the tapping routes, and its
 *      success text does not name the direct route.
 *
 * Usage: Vc103ToggleFixture <tempdir> <treeRoot>
 */
object Vc103ToggleFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else {
            failures++
            println("FAIL $name")
        }
    }

    // ---------- the recorded screen (the accessibility seam, faked) ----------

    private class Node(
        val text: String = "",
        val desc: String = "",
        val checkable: Boolean = false,
        var checked: Boolean = false,
        val children: MutableList<Node> = mutableListOf(),
        var parent: Node? = null,
        /** What tapping this node does to the fake world. */
        var onTap: (() -> Unit)? = null
    ) {
        fun add(child: Node): Node {
            child.parent = this
            children.add(child)
            return child
        }
    }

    /** Production findByText semantics: pre-order DFS,
     *  case-insensitive substring over text + contentDescription. */
    private fun findByText(node: Node, needle: String): Node? {
        val n = needle.lowercase()
        if (node.text.lowercase().contains(n) || node.desc.lowercase().contains(n)) return node
        for (c in node.children) {
            val f = findByText(c, needle)
            if (f != null) return f
        }
        return null
    }

    private fun findCheckable(node: Node, depth: Int): Node? {
        if (depth > 12) return null
        if (node.checkable) return node
        for (c in node.children) {
            val f = findCheckable(c, depth + 1)
            if (f != null) return f
        }
        return null
    }

    /** switchStateNear's walk: the label node, its ancestors
     *  up to 4, their subtrees, first checkable. */
    private fun switchNear(root: Node, needles: List<String>): Node? {
        var label: Node? = null
        for (needle in needles) {
            label = findByText(root, needle)
            if (label != null) break
        }
        if (label == null) return null
        var cur: Node? = label
        var up = 0
        while (cur != null && up <= 4) {
            val chk = findCheckable(cur, 0)
            if (chk != null) return chk
            cur = cur.parent
            up++
        }
        return null
    }

    // ---------- the fake world ----------

    private class World(
        /** The system state, read back exactly as stateOf reads it. */
        val state: MutableMap<String, Boolean>,
        /** The screen currently showing (the accessibility root). */
        var screen: Node,
        /** The fake direct helper: null = not running. */
        var helperUp: Boolean = false,
        var directFails: Boolean = false,
        /** Kinds the direct route carries in this build. Hotspot
         *  is absent: its raw-binder leg is unverified (L7). */
        val directKinds: Set<String> = setOf("wifi", "bluetooth", "airplane", "data", "nfc")
    ) {
        /** The Quick Settings screen each tile attempt starts
         *  from (the engine re-opens it per attempt). */
        val homeScreen: Node = screen
        var tileTaps = 0
        var panelOpens = 0
        var directAttempts = 0
        val evidence = mutableListOf<String>()

        fun stateOf(kind: String): Boolean? = state[kind]

        /** The direct leg: set against the system, or fail honestly. */
        fun directSet(kind: String, want: Boolean): Boolean {
            directAttempts++
            if (directFails) {
                evidence.add("direct route failed for $kind (helper answered with an error)")
                return false
            }
            state[kind] = want
            return true
        }
    }

    private data class Outcome(val ok: Boolean, val text: String)

    /**
     * The chartered route order, modelled at machinery level:
     * (1) direct when the helper runs and the kind rides it;
     * (2) the tile route — bounded at 3, state re-read before
     * every tap, the screen READ after every tap (a showing
     * detail panel's own switch is toggled, never a blind
     * re-tap); (3) the honest BLOCKED carrying the evidence.
     */
    private fun setKind(w: World, kind: String, want: Boolean, label: String): Outcome {
        if (w.stateOf(kind) == want) {
            return Outcome(true, "$label is already ${if (want) "on" else "off"} (state read back).")
        }
        // (1) the direct route
        if (w.helperUp && kind in w.directKinds) {
            if (w.directSet(kind, want)) {
                val back = w.stateOf(kind)
                if (back == want) {
                    return Outcome(
                        true,
                        "$label turned ${if (want) "on" else "off"} via the direct route (state read back: ${if (back == true) "on" else "off"})."
                    )
                }
                w.evidence.add("direct route set $kind but the re-read did not verify")
            }
            // fall through to tapping, evidence preserved
        }
        // (2) the tile route, bounded
        val needles = listOf(label)
        var attempts = 0
        while (attempts < 3) {
            if (w.stateOf(kind) == want) break // re-read before every actuation
            attempts++
            w.screen = w.homeScreen // recovery re-open of Quick Settings
            val tile = findByText(w.screen, label)
                ?: return Outcome(false, blockedText(w, kind, attempts))
            w.tileTaps++
            tile.onTap?.invoke()
            // READ THE SCREEN after the tap, before judging it:
            // a detail panel for the kind may be what opened.
            val panelSwitch = switchNear(w.screen, needles)
            if (panelSwitch != null && w.stateOf(kind) != want) {
                panelSwitch.checked = !panelSwitch.checked
                w.state[kind] = panelSwitch.checked
            }
            if (w.stateOf(kind) == want) {
                return Outcome(
                    true,
                    "$label turned ${if (want) "on" else "off"} via the Quick Settings tile route (state read back: ${if (want) "on" else "off"})."
                )
            }
            // no matching control / state unmoved: the next
            // bounded attempt re-opens and re-locates.
        }
        return Outcome(false, blockedText(w, kind, attempts))
    }

    private fun blockedText(w: World, kind: String, attempts: Int): String {
        val last = w.stateOf(kind)
        val ev = if (w.evidence.isEmpty()) "" else " " + w.evidence.joinToString("; ") + "."
        return "BLOCKED: I could not turn $kind ${if (last == true) "off" else "on"} — " +
            "tile attempts used: $attempts of 3; the state as last re-read is ${if (last == true) "on" else "off"}.$ev"
    }

    // ---------- recorded shapes ----------

    /** (a) One UI detail-panel shape: the tile tap opens a
     *  panel carrying the device list and its OWN switch;
     *  the tile itself never toggles. */
    private fun detailPanelWorld(): World {
        val state = mutableMapOf("bluetooth" to true)
        lateinit var world: World
        val qs = Node(text = "Quick Settings")
        val tile = qs.add(Node(text = "Bluetooth", desc = "Bluetooth"))
        tile.onTap = {
            world.panelOpens++
            val panel = Node(text = "Bluetooth")
            val row = panel.add(Node(text = "Bluetooth"))
            val sw = row.add(Node(checkable = true, checked = true))
            sw.onTap = { }
            panel.add(Node(text = "Galaxy Buds"))
            panel.add(Node(text = "Galaxy Watch"))
            world.screen = panel
        }
        world = World(state, qs)
        return world
    }

    /** (b) Plain-toggle tile shape: the tap toggles directly. */
    private fun plainTileWorld(): World {
        val state = mutableMapOf("bluetooth" to true)
        lateinit var world: World
        val qs = Node(text = "Quick Settings")
        val tile = qs.add(Node(text = "Bluetooth", desc = "Bluetooth"))
        tile.onTap = { world.state["bluetooth"] = !(world.state["bluetooth"] ?: false) }
        world = World(state, qs)
        return world
    }

    /** (c) A panel with NO matching control: the tap opens a
     *  panel carrying the kind's label and a device list, but
     *  no switch for the kind anywhere in the label's
     *  neighbourhood (the near-label walk finds no checkable). */
    private fun noControlPanelWorld(): World {
        val state = mutableMapOf("bluetooth" to true)
        lateinit var world: World
        val qs = Node(text = "Quick Settings")
        val tile = qs.add(Node(text = "Bluetooth", desc = "Bluetooth"))
        tile.onTap = {
            world.panelOpens++
            val panel = Node(text = "")
            panel.add(Node(text = "Bluetooth"))
            panel.add(Node(text = "No devices found"))
            panel.add(Node(text = "Galaxy Buds — disconnected"))
            world.screen = panel
        }
        world = World(state, qs)
        return world
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args.getOrElse(1) { args.getOrElse(0) { "." } })

        // ---------- production coupling: PhoneControlSpec ----------
        check(
            "vc103 toggle: PhoneControlSpec carries exactly the 7 kinds",
            PhoneControlSpec.kinds().toList() ==
                listOf("wifi", "bluetooth", "airplane", "data", "hotspot", "nfc", "location")
        )
        check(
            "vc103 toggle: bluetooth's tile table is the single synonym (Track B: the thinnest table)",
            PhoneControlSpec.synonymsFor("bluetooth")?.toList() == listOf("Bluetooth")
        )
        check(
            "vc103 toggle: bluetooth's display name and settings action stand",
            PhoneControlSpec.displayNameFor("bluetooth") == "Bluetooth" &&
                PhoneControlSpec.settingsActionFor("bluetooth") == "android.settings.BLUETOOTH_SETTINGS"
        )

        // ---------- (a) the One UI detail-panel shape ----------
        run {
            val w = detailPanelWorld()
            val out = setKind(w, "bluetooth", false, "Bluetooth")
            check("vc103 toggle (a): the detail-panel shape verifies by re-read", out.ok && w.stateOf("bluetooth") == false)
            check("vc103 toggle (a): the tap opened the panel exactly once before the switch was worked", w.panelOpens == 1 && w.tileTaps == 1)
            check("vc103 toggle (a): success is the tile route's, not the direct route's", !out.text.contains("direct route"))
        }

        // ---------- (b) the plain-toggle tile shape ----------
        run {
            val w = plainTileWorld()
            val out = setKind(w, "bluetooth", false, "Bluetooth")
            check("vc103 toggle (b): the plain-toggle shape behaves as before (one tap, verified)", out.ok && w.tileTaps == 1 && w.stateOf("bluetooth") == false)
            val back = setKind(w, "bluetooth", true, "Bluetooth")
            check("vc103 toggle (b): and back on again, verified", back.ok && w.stateOf("bluetooth") == true)
        }

        // ---------- (c) the no-matching-control panel ----------
        run {
            val w = noControlPanelWorld()
            val out = setKind(w, "bluetooth", false, "Bluetooth")
            check("vc103 toggle (c): no matching control settles BLOCKED, never a success", !out.ok && out.text.startsWith("BLOCKED"))
            check("vc103 toggle (c): recovery re-opened across the bounded attempts (3 of 3)", w.tileTaps == 3 && w.panelOpens == 3)
            check(
                "vc103 toggle (c): the BLOCKED carries its evidence (attempts + last re-read state)",
                out.text.contains("tile attempts used: 3 of 3") && out.text.contains("last re-read is on")
            )
            check("vc103 toggle (c): the state never moved and was never claimed moved", w.stateOf("bluetooth") == true)
        }

        // ---------- (d) route order ----------
        run {
            val w = detailPanelWorld()
            w.helperUp = true
            val out = setKind(w, "bluetooth", false, "Bluetooth")
            check("vc103 toggle (d): helper up → the direct route does the work (no tap at all)", out.ok && w.directAttempts == 1 && w.tileTaps == 0)
            check("vc103 toggle (d): the direct success NAMES the direct route", out.text.contains("via the direct route"))
        }
        run {
            val w = detailPanelWorld()
            w.helperUp = false
            val out = setKind(w, "bluetooth", false, "Bluetooth")
            check("vc103 toggle (d): helper absent → the tapping routes carry it", out.ok && w.directAttempts == 0 && w.tileTaps == 1)
        }
        run {
            val w = noControlPanelWorld()
            w.helperUp = true
            w.directFails = true
            val out = setKind(w, "bluetooth", false, "Bluetooth")
            check("vc103 toggle (d): direct fails → falls through to tapping, then BLOCKED", !out.ok && w.directAttempts == 1 && w.tileTaps == 3)
            check(
                "vc103 toggle (d): the direct failure's evidence is preserved in the final text",
                out.text.contains("direct route failed for bluetooth")
            )
        }
        run {
            val w = detailPanelWorld()
            w.helperUp = true
            w.directFails = true
            val out = setKind(w, "bluetooth", false, "Bluetooth")
            check("vc103 toggle (d): direct fails but tapping lands it → success, and not the direct route's name", out.ok && !out.text.contains("via the direct route"))
        }

        // ---------- (e) hotspot honesty ----------
        run {
            val state = mutableMapOf("hotspot" to false)
            lateinit var world: World
            val qs = Node(text = "Quick Settings")
            val tile = qs.add(Node(text = "Mobile Hotspot", desc = "Mobile Hotspot"))
            tile.onTap = { world.state["hotspot"] = !(world.state["hotspot"] ?: false) }
            world = World(state, qs)
            world.helperUp = true
            val out = setKind(world, "hotspot", true, "Mobile Hotspot")
            check("vc103 toggle (e): hotspot with the helper up still travels the tapping routes", out.ok && world.directAttempts == 0 && world.tileTaps == 1)
            check("vc103 toggle (e): hotspot's success never claims the direct route", !out.text.contains("direct route"))
        }
        run {
            // W1's report of record: Location's toggle is refused
            // on the direct route too (no shell route in the
            // evidence) — it travels the tapping routes.
            val state = mutableMapOf("location" to true)
            lateinit var world: World
            val qs = Node(text = "Quick Settings")
            val tile = qs.add(Node(text = "Location", desc = "Location"))
            tile.onTap = { world.state["location"] = !(world.state["location"] ?: false) }
            world = World(state, qs)
            world.helperUp = true
            val out = setKind(world, "location", false, "Location")
            check("vc103 toggle (e): location with the helper up also travels the tapping routes", out.ok && world.directAttempts == 0 && world.tileTaps == 1)
            check("vc103 toggle (e): location's success never claims the direct route", !out.text.contains("direct route"))
        }

        // ---------- the shipped documents this build lands ----------
        val docsDir = File(root, "project/assets/docs")
        // vc139 RE-PIN, pre-freeze: tree branches (product/ + architecture/).
        val phoneSettings = File(docsDir, "product/phone-settings.md").let { if (it.isFile) it.readText() else "" }
        val directRoute = File(docsDir, "architecture/direct-route.md").let { if (it.isFile) it.readText() else "" }
        check("vc103 toggle docs: phone-settings.md ships", phoneSettings.isNotEmpty())
        check("vc103 toggle docs: direct-route.md ships (Fork A — the bridge ships in vc103)", directRoute.isNotEmpty())
        check(
            "vc103 toggle docs: phone-settings.md names the direct route as route 1 and hotspot on the tapping routes",
            phoneSettings.contains("her direct route") && phoneSettings.contains("Hotspot") &&
                phoneSettings.lowercase().contains("hotspot stays on the tapping routes")
        )
        check(
            "vc103 toggle docs: direct-route.md states the reboot physics and the best-effort self-restart as UNVERIFIED",
            directRoute.contains("dies at reboot") && directRoute.contains("WRITE_SECURE_SETTINGS") &&
                directRoute.contains("UNVERIFIED")
        )
        check(
            "vc103 toggle docs: no shipped vc103 doc claims the self-restart leg is proven",
            !phoneSettings.contains("self-restart works") && !directRoute.contains("self-restart works") &&
                !directRoute.contains("restart is proven")
        )

        if (failures > 0) {
            println("VC103-TOGGLE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC103-TOGGLE: ALL PASS")
    }
}
