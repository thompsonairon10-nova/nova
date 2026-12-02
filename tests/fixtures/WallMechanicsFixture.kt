package com.nova.agent

import java.io.File

/**
 * WallMechanicsFixture — host proof for HIS WALL MECHANICS
 * (owner design 2026-11-27 07:37 EST, count corrected 07:40
 * EST: one entry per blocker she has, not five fixed slots).
 *
 * Legs:
 *  A. a written entry steers ITS blocker's blocked response:
 *     the composed pivot directive (the turn's instructions)
 *     carries his mechanics for that blocker and the generic
 *     duty line is GONE — while ANOTHER blocker's directive
 *     keeps its generic, untouched, with no leak of his text;
 *  B. an unwritten entry keeps its blocker's generic
 *     (empty store = the shipped directive, byte-for-byte);
 *  C. the store stands on the rules side: seeded from the
 *     census (one entry per NovaPivot wall + the canned kinds),
 *     persisted in NovaStore settings beside the other rules
 *     stores, and a sentinel entry survives the removal of
 *     chat-state keys (the reset shape this leg can drive
 *     host-side; byte-survival against the merged reset
 *     fixture is the coordinator's re-proof);
 *  D. edits journal: writing an entry through the store's
 *     writer produces a NovaJournal entry naming the blocker;
 *  E. the chat door grammar: write / clear / status parse,
 *     unknown blockers and ordinary chat fall through.
 *
 * Usage: WallMechanicsFixture <tempdir> <tree-root>
 */
object WallMechanicsFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private val SENTINEL = "SENTINEL-MECHANICS-7f3a: first check the thing he handed me twice, then say the one road plainly"

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val dir = File(args[0])

        // ---------- A: a written entry steers its own blocker ----------
        val entries = NovaWallMechanics.withEntry(
            NovaWallMechanics.entriesFromJson(null), "permission-denied", SENTINEL
        )
        val steered = NovaTurnWall.pivotDirective(NovaTurnWall.PERMISSION_DENIED, "permission denied", entries)
        check("A1 steered directive exists", steered != null)
        check("A2 his mechanics are in the blocker's instructions", steered!!.contains(SENTINEL))
        check("A3 the entry is framed as steering, not a script", steered.contains("follow them in my own words"))
        check("A4 the generic duty line is GONE for that blocker", !steered.contains("Pivot duty:"))
        val other = NovaTurnWall.pivotDirective(NovaTurnWall.LINUX_NOT_SET_UP, "linux isn't set up", entries)
        check("A5 another blocker's directive keeps its generic duty", other != null && other.contains("Pivot duty:"))
        check("A6 his text does not leak into another blocker", other != null && !other.contains(SENTINEL))

        // ---------- B: unwritten keeps the generic ----------
        val empty = NovaWallMechanics.entriesFromJson(null)
        val genericNow = NovaTurnWall.pivotDirective(NovaTurnWall.PERMISSION_DENIED, "permission denied", empty)
        val genericShipped = NovaTurnWall.pivotDirective(NovaTurnWall.PERMISSION_DENIED, "permission denied")
        check("B1 empty store directive is the shipped generic, byte-for-byte", genericNow == genericShipped)
        check("B2 no steering without a written entry", NovaWallMechanics.steeringFor("permission-denied", empty) == null)
        check("B3 mixed store: written steers, unwritten generic (per-blocker)", run {
            val mixed = NovaWallMechanics.withEntry(empty, "linux-not-set-up", SENTINEL)
            val a = NovaTurnWall.pivotDirective(NovaTurnWall.LINUX_NOT_SET_UP, "linux isn't set up", mixed)
            val b = NovaTurnWall.pivotDirective(NovaTurnWall.PERMISSION_DENIED, "permission denied", mixed)
            a != null && a.contains(SENTINEL) && b != null && b.contains("Pivot duty:") && !b.contains(SENTINEL)
        })

        // ---------- C: rules-side store, seeded from the census ----------
        check(
            "C1 census covers every NovaPivot wall",
            NovaPivot.Wall.values().all { NovaWallMechanics.blockerIdForWall(it) in NovaWallMechanics.BLOCKER_IDS }
        )
        check(
            "C2 census = pivot walls + the four canned kinds",
            NovaWallMechanics.BLOCKERS.size == NovaPivot.Wall.values().size + 24
        )
        check(
            "C3 seeded entries: one per censused blocker, all empty by default",
            empty.keys.toList() == NovaWallMechanics.BLOCKER_IDS && empty.values.all { it.isEmpty() }
        )
        check(
            "C4 canned kinds key to their own entries",
            NovaWallMechanics.blockerIdForKind(NovaTurnWall.LINUX_SETTING_UP, null) == "linux-setting-up" &&
                NovaWallMechanics.blockerIdForKind(NovaTurnWall.APPROVAL_REFUSED, null) == "approval-refused" &&
                NovaWallMechanics.blockerIdForKind(NovaTurnWall.BLOCKED, null) == "blocked-generic"
        )
        val storeSrc = File(root, "project/src/com/nova/agent/NovaWallMechanics.kt").readText()
        check("C5 store lives in NovaStore settings (the rules stores' home)", storeSrc.contains("NovaStore.settings().optJSONObject(STORE_KEY)"))
        check("C6 store key is wallMechanics", NovaWallMechanics.STORE_KEY == "wallMechanics")
        check("C7 store declares its rules-side standing", storeSrc.contains("RULES SIDE"))

        // Behaviour: write through the writer into a real store
        // file, strip chat-state keys (a reset's shape), re-read.
        NovaStore.init(dir)
        NovaWallMechanics.saveEntry("permission-denied", SENTINEL)
        check("C8 writer lands the entry in the store", NovaWallMechanics.loadEntries()["permission-denied"] == SENTINEL)
        val rootJson = NovaStore.store()
        rootJson.put("chats", org.json.JSONArray())
        rootJson.put("messages", org.json.JSONArray())
        // Simulate a system reset's removals: chat state goes,
        // the settings object (the rules side) is never touched.
        rootJson.remove("chats")
        rootJson.remove("messages")
        NovaStore.saveNow()
        check(
            "C9 sentinel entry survives chat-state removal (rules side stands)",
            NovaWallMechanics.entriesFromJson(NovaStore.settings().optJSONObject(NovaWallMechanics.STORE_KEY))["permission-denied"] == SENTINEL
        )
        check(
            "C10 the entry sits under settings, beside approvals/autoReplyRules' home",
            NovaStore.settings().has(NovaWallMechanics.STORE_KEY)
        )

        // ---------- D: edits journal ----------
        val before = NovaJournal.entries().length()
        NovaWallMechanics.saveEntry("linux-not-set-up", SENTINEL)
        val entriesAfter = NovaJournal.entries()
        var found = false
        for (i in 0 until entriesAfter.length()) {
            val o = entriesAfter.optJSONObject(i) ?: continue
            if (o.optString("kind") == "wall-mechanics" && o.optString("stage") == "linux-not-set-up") found = true
        }
        check("D1 writing an entry produces a journal entry", entriesAfter.length() > before && found)
        check("D2 the journal line names the act, never his text", run {
            var clean = true
            for (i in 0 until entriesAfter.length()) {
                val o = entriesAfter.optJSONObject(i) ?: continue
                if (o.optString("kind") == "wall-mechanics" && o.optString("text").contains(SENTINEL)) clean = false
            }
            clean
        })

        // ---------- E: the chat door grammar ----------
        check(
            "E1 chat write parses",
            NovaWallMechanics.parseChatCommand("wall mechanics permission-denied: $SENTINEL") ==
                NovaWallMechanics.ChatCommand.SetEntry("permission-denied", SENTINEL)
        )
        check(
            "E2 chat clear parses",
            NovaWallMechanics.parseChatCommand("wall mechanics permission-denied: clear") ==
                NovaWallMechanics.ChatCommand.ClearEntry("permission-denied")
        )
        check(
            "E3 bare ask is status",
            NovaWallMechanics.parseChatCommand("wall mechanics") == NovaWallMechanics.ChatCommand.Status
        )
        check(
            "E4 unknown blocker falls through",
            NovaWallMechanics.parseChatCommand("wall mechanics no-such-blocker: hi") == NovaWallMechanics.ChatCommand.None
        )
        check(
            "E5 ordinary chat falls through",
            NovaWallMechanics.parseChatCommand("what is the wall mechanics of this") == NovaWallMechanics.ChatCommand.None
        )

        // ---------- F: the Blockers tab + pad ----------
        check(
            "F1 the Blockers tab is a peer tab, second after Permissions",
            NovaSettings.CATEGORIES.size > 1 &&
                NovaSettings.CATEGORIES[0].key == "permissions" &&
                NovaSettings.CATEGORIES[1].key == "blockers" &&
                NovaSettings.CATEGORIES[1].label == "Blockers"
        )
        val settingsSrc = File(root, "project/src/com/nova/agent/NovaSettings.kt").readText()
        check("F2 the tab page lists every censused blocker by name", settingsSrc.contains("for (b in NovaWallMechanics.BLOCKERS)"))
        check("F3 the tab routes to its own page", settingsSrc.contains("\"blockers\" -> blockersPage(act, inner, refresh)"))
        check(
            "F4 the pad carries Save, Reset and Delete",
            settingsSrc.contains("NovaWallMechanics.saveEntry(padBlocker.id, input.text.toString().trim())") &&
                settingsSrc.contains("val generic = NovaWallMechanics.genericFor(padBlocker.id)") && settingsSrc.contains("input.setText(generic)") &&
                settingsSrc.contains("NovaWallMechanics.saveEntry(padBlocker.id, \"\")")
        )
        // Save writes ONLY that blocker's entry.
        val two = NovaWallMechanics.withEntry(
            NovaWallMechanics.withEntry(empty, "linux-not-set-up", SENTINEL), "permission-denied", "OTHER-TEXT"
        )
        val twoJson = NovaWallMechanics.entriesToJson(two).getJSONObject("entries")
        val oneJson = NovaWallMechanics.entriesToJson(
            NovaWallMechanics.withEntry(empty, "linux-not-set-up", SENTINEL)
        ).getJSONObject("entries")
        check(
            "F5 saving one blocker leaves another's entry byte-identical",
            twoJson.getString("linux-not-set-up") == oneJson.getString("linux-not-set-up") &&
                twoJson.getString("permission-denied") == "OTHER-TEXT"
        )
        // Reset restores the original saying for that blocker.
        check(
            "F6 reset text is the blocker's original generic saying (pivot road)",
            NovaWallMechanics.genericFor("permission-denied") ==
                NovaPivot.compose("The wall, named in one line.", null, NovaPivot.alternativesFor(NovaPivot.Wall.PERMISSION_DENIED))
        )
        check(
            "F7 reset text is the blocker's original generic saying (canned kind)",
            NovaWallMechanics.genericFor("linux-setting-up") == NovaTurnWall.reportFor(NovaTurnWall.LINUX_SETTING_UP)
        )
        check(
            "F8 the pad shows his text when written, the original until then",
            NovaWallMechanics.padTextFor("permission-denied", two) == "OTHER-TEXT" &&
                NovaWallMechanics.padTextFor("permission-denied", empty) == NovaWallMechanics.genericFor("permission-denied")
        )
        // Delete removes his entry; the generic stands again.
        val deleted = NovaWallMechanics.withEntry(two, "permission-denied", "")
        check(
            "F9 delete takes his version out entirely",
            !NovaWallMechanics.isWritten(deleted, "permission-denied") &&
                NovaWallMechanics.steeringFor("permission-denied", deleted) == null
        )
        check(
            "F10 after delete the blocker's directive is the shipped generic again",
            NovaTurnWall.pivotDirective(NovaTurnWall.PERMISSION_DENIED, "permission denied", deleted) == genericShipped
        )

        if (failures == 0) {
            println("WALLMECHANICS FIXTURE: ALL PASS")
        } else {
            println("WALLMECHANICS FIXTURE: $failures FAIL")
            kotlin.system.exitProcess(1)
        }
    }
}
