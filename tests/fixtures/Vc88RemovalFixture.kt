package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * vc88 Change 6 fixture — owner order 2026-11-18 13:53 EST:
 * "delete the task knowledge and i just keep cron job."
 * The scheduled-tasks / tracked-items layer is OUT —
 * surface, store, knowledge category. ONE scheduling
 * mechanism remains: cron jobs (NovaCron). The reminder
 * system, which rode the tracked store, is severed onto
 * its own reminders[] array (the coordinator's b-lite
 * severance, named in the fence): reminder rows survive
 * the upgrade whole; everything else in the layer does
 * not.
 *
 * Pinned here:
 *  - BEHAVIOUR, against a pre-written LEGACY store file:
 *    after NovaStore.init, "tracked" and "tasks" are gone
 *    from the root; a legacy tracked reminder row is in
 *    reminders[] with its receiver fields (status/fireAt)
 *    merged; a legacy tracked DELIVERY row is nowhere; a
 *    legacy reminders[] row gained the fields its tracked
 *    twin carried; the cronJobs array is untouched.
 *  - CENSUS (source): no show("tracked") / show("tasks")
 *    route anywhere; no trackedPage; the furniture
 *    dispatch has no tasks kind and no tracked fallthrough;
 *    NovaChat writes no "tasks" array; the rulebook's
 *    `tracking` tool row is gone from nova-systems.md.
 *  - CRON UNTOUCHED: NovaCron still reads its own keys.
 *
 * Usage: Vc88RemovalFixture <tempdir> <lane-root>
 */
object Vc88RemovalFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        val tree = File(args[1])
        fun src(rel: String) = File(tree, rel).readText()

        // ---------- behaviour: the legacy store migration ----------
        val storeDir = File(dir, "nova_store")
        storeDir.mkdirs()
        val legacy = JSONObject()
        legacy.put(
            "tracked", JSONArray()
                .put(
                    JSONObject().put("id", "rem-1").put("type", "reminder").put("text", "Dentist")
                        .put("status", "scheduled").put("fireAt", 1893456000000L).put("ts", 42L)
                )
                .put(
                    JSONObject().put("id", "pkg-1").put("type", "delivery").put("text", "A parcel")
                        .put("status", "open").put("ts", 43L)
                )
                .put(
                    JSONObject().put("id", "rem-2").put("type", "reminder").put("text", "Call Sam")
                        .put("status", "scheduled").put("fireAt", 1893542400000L).put("ts", 44L)
                )
        )
        legacy.put(
            "reminders", JSONArray()
                .put(JSONObject().put("id", "rem-2").put("text", "Call Sam").put("when", 1893542400000L).put("done", false))
        )
        legacy.put("tasks", JSONArray().put(JSONObject().put("id", "t1").put("text", "Old task")))
        legacy.put(
            "cronJobs", JSONArray()
                .put(JSONObject().put("id", "job-1").put("schedule", "0 9 * * *").put("task", "morning").put("enabled", true))
        )
        File(storeDir, "nova_state_v1.json").writeText(legacy.toString())

        NovaStore.init(dir)
        val root = NovaStore.root()
        check(
            "vc88 change6: the tracked + tasks keys are GONE from the loaded store",
            !root.has("tracked") && !root.has("tasks")
        )
        val rems = root.optJSONArray("reminders") ?: JSONArray()
        val byId = HashMap<String, JSONObject>()
        for (i in 0 until rems.length()) {
            val o = rems.optJSONObject(i) ?: continue
            byId[o.optString("id")] = o
        }
        check(
            "vc88 change6: the legacy tracked reminder row migrated into reminders[] whole (status + fireAt ride)",
            byId["rem-1"]?.optString("status") == "scheduled" && byId["rem-1"]?.optLong("fireAt") == 1893456000000L
        )
        check(
            "vc88 change6: the pre-existing reminders[] row MERGED its tracked twin's receiver fields (type/status/fireAt)",
            byId["rem-2"]?.optString("type") == "reminder" &&
                byId["rem-2"]?.optString("status") == "scheduled" &&
                byId["rem-2"]?.optLong("fireAt") == 1893542400000L
        )
        check(
            "vc88 change6: the tracked DELIVERY row did NOT migrate — the layer is gone, not renamed",
            !byId.containsKey("pkg-1")
        )
        check(
            "vc88 change6: cron jobs are untouched by the removal (their own keys, their own engine)",
            (root.optJSONArray("cronJobs")?.length() ?: 0) == 1 &&
                root.optJSONArray("cronJobs")?.optJSONObject(0)?.optString("id") == "job-1"
        )

        // ---------- census (source) ----------
        val act = src("project/src/com/nova/agent/NovaMainActivity.kt")
        val screens = src("project/src/com/nova/agent/NovaScreens.kt")
        val screens2 = src("project/src/com/nova/agent/NovaScreens2.kt")
        val chat = src("project/src/com/nova/agent/NovaChat.kt")
        check(
            "vc88 change6 census: no show(\"tracked\") / show(\"tasks\") route survives anywhere",
            !act.contains("show(\"tracked\")") && !act.contains("\"tracked\" ->") && !act.contains("\"tasks\" ->") &&
                !screens.contains("act.show(\"tracked\")") && !screens2.contains("act.show(\"tracked\")") &&
                !screens2.contains("act.show(\"tasks\")")
        )
        check(
            "vc88 change6 census: the Tracked page function is gone",
            !screens2.contains("fun trackedPage")
        )
        check(
            "vc88 change6 census: the furniture dispatch has no tasks kind and no tracked fallthrough",
            !screens.contains("\"tasks\" -> \"tasks\"") && !screens.contains("else -> \"tracked\"")
        )
        check(
            "vc88 change6 census: NovaChat keeps no tasks array (the task:/todo: save route is removed)",
            !chat.contains("optJSONArray(\"tasks\")") && !chat.contains("Saved to your Tasks")
        )
        check(
            // vc92 gate correction, pre-freeze (owner fix-everything
            // order 2026-11-19 + audit D-2): the rulebook itself is
            // deleted, so the tracking-row pin is re-pinned to the
            // book's absence — the row is gone with its only carrier.
            "vc92 census: the rulebook no longer ships (assets/nova-systems.md deleted, vc92 + audit D-2)",
            !File(tree, "project/assets/nova-systems.md").exists()
        )
        check(
            "vc88 change6: the reminder system's own doors read reminders[] (receiver + calendar pings severed, not deleted)",
            src("project/src/com/nova/agent/NovaReminderReceiver.java").contains("optJSONArray(\"reminders\")") &&
                src("project/src/com/nova/agent/NovaCalendarDoor.kt").contains("optJSONArray(\"reminders\")")
        )
        check(
            "vc88 change6: cron's engine still reads its own job keys (the one scheduling mechanism)",
            src("project/src/com/nova/agent/NovaCron.kt").contains("cronJobs")
        )

        if (failures > 0) {
            println("VC88-REMOVAL: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC88-REMOVAL: ALL PASS")
    }
}
