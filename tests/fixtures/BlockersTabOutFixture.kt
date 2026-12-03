package com.nova.agent

import java.io.File

// VC210 §C — BLOCKERS TAB REMOVED fixture (owner steer
// 2026-11-30: "Remove blocker tab").
//
// What stands proven here:
//   - the Settings index carries NO Blockers category —
//     the census reads 20, and no key resolves or titles
//     to a Blockers page;
//   - the page route and the page body are out of
//     NovaSettings (no dispatcher arm, no blockersPage,
//     no pad state);
//   - no pointer text anywhere in NovaSettings sends him
//     to the removed tab;
//   - the machinery the tab edited STANDS untouched: the
//     wall-mechanics census, the master modes and their
//     defaults, the blocker log, the narration path's read
//     of the mechanics, and the Permissions master card
//     that writes the same record.
//
// Usage: BlockersTabOutFixture <tempdir> <tree-root>

object BlockersTabOutFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, ok: Boolean, detail: Any? = "") {
        if (ok) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args.getOrElse(1) { "." })
        val srcDir = File(root, "project/src/com/nova/agent")
        val settings = File(srcDir, "NovaSettings.kt").readText()

        // ---------- the tab is out of the index ----------
        val keys = NovaSettings.CATEGORIES.map { it.key }
        check("cats.count-18", keys.size == 18, keys.size)
        check("cats.no-blockers", "blockers" !in keys, keys.toString())
        check("cats.neighbours-stand", "permissions" in keys && "wallet" in keys)
        check("title.blockers-falls-to-settings", NovaSettings.pageTitle("blockers") == "Settings",
            NovaSettings.pageTitle("blockers"))
        check("title.neighbours-stand", NovaSettings.pageTitle("permissions") == "Permissions" &&
            NovaSettings.pageTitle("logs") == "Logs")

        // ---------- the route and the page are out ----------
        check("route.no-dispatch-arm", !settings.contains("\"blockers\" ->"))
        check("route.no-category-entry", !settings.contains("Category(\"blockers\""))
        check("page.body-out", !settings.contains("fun blockersPage"))
        check("page.state-out", !settings.contains("blockersPadId") && !settings.contains("blockersLogArmed"))
        // The one generated door: the slash registry builds a
        // PAGE command per category from CATEGORIES itself, so
        // the /blockers settings-page command dies with the
        // category — no registry edit stands to make.
        check("route.generated-slash-door-gone", NovaSlashRegistry.bySlash("blockers") == null,
            NovaSlashRegistry.bySlash("blockers")?.target ?: "none")

        // ---------- no pointer sends him to the removed tab ----------
        check("pointers.none-name-the-tab-as-home",
            !settings.contains("in the Blockers tab") && !settings.contains("on its pad in the Blockers tab"))

        // ---------- the machinery stands ----------
        check("machinery.census-stands", NovaWallMechanics.BLOCKERS.isNotEmpty(),
            NovaWallMechanics.BLOCKERS.size)
        check("machinery.master-modes-stand",
            NovaWallMechanics.MASTER_ALL_LOG == "all-log" &&
                NovaWallMechanics.MASTER_PER_BLOCKER == "per-blocker" &&
                NovaWallMechanics.MASTER_ALL_CHAT == "all-chat")
        check("machinery.master-default-is-per-blocker",
            NovaWallMechanics.masterFromJson(null) == NovaWallMechanics.MASTER_PER_BLOCKER,
            NovaWallMechanics.masterFromJson(null))
        check("machinery.record-key-kept", NovaWallMechanics.STORE_KEY == "wallMechanics",
            NovaWallMechanics.STORE_KEY)
        check("machinery.log-stands", File(srcDir, "NovaBlockerLog.kt").readText().contains("object NovaBlockerLog"))
        check("machinery.narration-path-reads-the-mechanics",
            File(srcDir, "NovaTurnWall.kt").readText().contains("NovaWallMechanics"))
        check("machinery.master-card-stands-on-permissions",
            settings.contains("Blockers in chat — the master") &&
                settings.contains("NovaWallMechanics.saveMaster(mode)"))

        println("BLOCKERS-TAB-OUT: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
