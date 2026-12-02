// DaemonMatchFixture — vc212 amendment §DAEMON-MATCH
// (owner order 2026-12-01 06:39 EST: "You fix the way it
// supposed to be", on the vc212 freeze report's two named
// gaps in the daemon match table): the embedded Master
// Record (Layer 3) names "tracking messages and goals" as
// the daemon's work; the restored 118 form gave those
// duties no daemon home. The amendment gives them real
// homes in NovaDaemon (A9/A10):
//   A9 messages: a tick with new arrivals files a daemon
//     journal line naming counts + correspondents +
//     handling state (standing / relayed / left the
//     shade) + the auto-reply watch's standing state; a
//     second tick over the same inbox files NOTHING (the
//     track state remembers); the daemon never replies —
//     the watch's master state is only NAMED, and its
//     default OFF stands.
//   A10 goals: a tick reads the goals state — new +
//     completed progress since the last tick is
//     journaled; a due/overdue goal is journaled AND
//     surfaces through the standing check-in road
//     (NovaPresence.collectFollowUps reads the daemon's
//     due set, NovaDaemon.dueGoalFollowUps, and its own
//     goals block skips what the daemon set already
//     carries — one voice per goal).
//   Wiring (source): the tick drives trackTick; the
//     journal kinds are the daemon's own; the presence
//     road reads the daemon set.
// Run: DaemonMatchFixture <tempdir> <treeRoot>

package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

private var failures = 0
private var checks = 0

private fun ok(cond: Boolean, label: String) {
    checks++
    if (cond) println("  PASS  $label")
    else { failures++; println("  FAIL  $label") }
}

object DaemonMatchFixture {
    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        val now = 1_800_000_000_000L

        println("== A9 tracking messages ==")
        val inbox = JSONArray()
            .put(JSONObject().put("dkey", "m1").put("app", "Messages").put("title", "Wife")
                .put("text", "running late").put("relayed", false).put("gone", false))
            .put(JSONObject().put("dkey", "m2").put("app", "Messages").put("title", "Wife")
                .put("text", "home soon").put("relayed", true).put("gone", false))
            .put(JSONObject().put("dkey", "m3").put("app", "Gmail").put("title", "Bank")
                .put("text", "statement ready").put("relayed", false).put("gone", true))
        val mState = JSONObject()
        val t1 = NovaDaemon.trackMessages(inbox, mState, watchMasterOn = false)
        ok(t1.newCount == 3 && t1.line != null, "a tick with new arrivals tracks all three")
        ok(t1.line!!.contains("Wife") && t1.line.contains("Bank"), "the track names the correspondents")
        ok(t1.line.contains("1 standing") && t1.line.contains("1 relayed to him") && t1.line.contains("1 left the shade"),
            "the track names each one's handling state")
        ok(t1.line.contains("auto-reply watch is OFF"), "the track names the watch's standing state (default OFF stands)")
        val t2 = NovaDaemon.trackMessages(inbox, mState, watchMasterOn = false)
        ok(t2.line == null && t2.newCount == 0, "a second tick over the same inbox files nothing new")
        inbox.put(JSONObject().put("dkey", "m4").put("app", "Messages").put("title", "Wife")
            .put("text", "outside").put("relayed", false).put("gone", false))
        val t3 = NovaDaemon.trackMessages(inbox, mState, watchMasterOn = true)
        ok(t3.newCount == 1 && t3.line!!.contains("auto-reply watch is ON"),
            "a later arrival tracks alone, and an ON watch is named — never widened by the daemon")
        ok(NovaDaemon.trackMessages(null, JSONObject(), false).line == null, "no inbox, no track line — nothing invented")

        println("== A10 tracking goals ==")
        val goals = JSONArray()
            .put(JSONObject().put("id", "g1").put("text", "Call the AI caller vendor").put("done", false)
                .put("dueAt", now - 60_000L))
            .put(JSONObject().put("id", "g2").put("text", "Water the plants").put("done", false))
            .put(JSONObject().put("id", "g3").put("text", "Old finished thing").put("done", true))
        val gState = JSONObject()
        val g1 = NovaDaemon.trackGoals(goals, gState, now)
        val g1line = g1.line ?: ""
        ok(g1line.contains("2 active") && g1line.contains("2 new since the last tick"),
            "the first tick journals the active set + the new progress")
        ok(g1line.contains("Call the AI caller vendor") && g1line.contains("surfaced through the check-in road"),
            "the due goal is journaled as due and marked surfaced")
        ok(g1.due.size == 1 && g1.due[0].source == "goal" && g1.due[0].line.contains("Call the AI caller vendor"),
            "the due set carries the goal for the check-in road")
        val g2 = NovaDaemon.trackGoals(goals, gState, now)
        ok(g2.line == null, "an unchanged goals state files nothing new")
        ok(g2.due.size == 1, "the due set still carries the standing due goal for the check-in road")
        goals.getJSONObject(0).put("done", true)
        val g3 = NovaDaemon.trackGoals(goals, gState, now)
        ok(g3.line != null && g3.line!!.contains("1 completed since the last tick"),
            "a completion since the last tick is journaled as progress")
        ok(g3.due.isEmpty(), "a completed goal leaves the due set")
        val dueOnly = NovaDaemon.dueGoalFollowUps(goals, now)
        ok(dueOnly.isEmpty(), "dueGoalFollowUps: nothing due, nothing surfaced")
        goals.getJSONObject(1).put("dueAt", now - 1L)
        ok(NovaDaemon.dueGoalFollowUps(goals, now).size == 1, "dueGoalFollowUps: a newly-due goal surfaces")

        println("== wiring (source) ==")
        val daemon = src("NovaDaemon.kt")
        ok(daemon.contains("fun trackTick") && daemon.contains("trackTick(ctx)"), "the daemon tick drives the tracking pass")
        ok(daemon.contains("\"message-track\"") && daemon.contains("\"goal-track\""), "the tracks file as daemon journal records in the standing form")
        ok(daemon.contains("NovaAutoReply.loadRules().masterOn"), "the watch's state is read, never set, by the daemon")
        ok(!daemon.contains("masterOn = true") && !daemon.contains("decide("), "the daemon never turns the watch on and never decides a reply (TRACKING ONLY)")
        val presence = src("NovaPresence.kt")
        ok(presence.contains("NovaDaemon.dueGoalFollowUps"), "the standing check-in road reads the daemon's due set")
        ok(presence.contains("if (key == \"goals\" && due <= nowMs) continue"), "the check-in's own goals block skips what the daemon set carries — one voice per goal")

        println("DAEMONMATCH: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
