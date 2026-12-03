package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * RoomAdditionsFixture — BUILD 31 room additions host
 * proof (owner-approved whole by his tap "Put all four
 * in 31", 2026-12-02 21:17 EST):
 *
 *  - §ROOM-APPROVALS (the answer cores both doors share,
 *    NovaOpenCodeSeat.answerPermissionCore /
 *    answerQuestionCore over a fake transport): a
 *    standing permission ask answered once crosses the
 *    exact reply and CLEARS the standing record — a
 *    second answer (the other door's tap on the same
 *    ask) fails named "no longer stands pending", so an
 *    ask settles exactly once, everywhere. A question
 *    ask answered with the picked option label crosses
 *    and clears the same way. A bad reply value is
 *    refused before any crossing.
 *  - §ROOM-JOBBOARD (NovaRoomJobs, pure): a job stands
 *    on start, one card per job, simultaneous jobs stand
 *    together; settle removes exactly its own job;
 *    settling twice is a no-op; run binding returns its
 *    own jobs once; a job past the wall is swept at read.
 *  - §ROOM-MUTE (NovaGroupChat): the record round-trips
 *    (mutedSpeakers over the room's own settings root);
 *    with the gate installed, a muted member's line does
 *    NOT land on the room floor while his own line and
 *    an unmuted member's line land; a muted OpenCode
 *    arrival does not land; the DM folder is NOT gated
 *    (NovaGroupDm.append lands the muted member's DM
 *    line — its work and its DM continue); the bus
 *    floor-arrival gate holds a muted speaker's group
 *    note and passes others.
 *  - WIRING (source pins): the room renders the board,
 *    the ask cards and the quiet switches; NovaChat
 *    registers jobs at the fan-out and settles them at
 *    the absorbs; the bus sync write carries the mute
 *    gate.
 *
 * Usage: RoomAdditionsFixture <tempdir> <laneRoot>
 */
object RoomAdditionsFixture {

    private var failures = 0

    private fun ok(cond: Boolean, name: String) {
        if (cond) println("PASS: $name") else {
            println("FAIL: $name")
            failures++
        }
    }

    private class AskTransport : NovaOpenCodeLink.OpenCodeTransport {
        val posts = ArrayList<Pair<String, String>>()
        override fun request(
            method: String, baseUrl: String, path: String, token: String, body: String?
        ): NovaOpenCodeLink.Reply {
            if (method == "POST") posts.add(path to (body ?: ""))
            return NovaOpenCodeLink.Reply(200, "{}")
        }
    }

    private fun askRoot(): JSONObject {
        val perm = JSONObject()
            .put("id", "perm-1")
            .put("sessionId", "sess-1")
            .put("permission", "bash")
            .put("patterns", JSONArray().put("ls"))
        val question = JSONObject()
            .put("id", "q-1")
            .put("sessionId", "sess-1")
            .put(
                "questions",
                JSONArray().put(
                    JSONObject()
                        .put("header", "Scope")
                        .put("question", "Which files?")
                        .put("options", JSONArray().put("Only the parser").put("The whole tree"))
                )
            )
        return JSONObject()
            .put("paired", true)
            .put("origin", "http://pc.test:4096")
            .put("sessionId", "sess-1")
            .put("pendingPerms", JSONArray().put(perm))
            .put("pendingQuestions", JSONArray().put(question))
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val scratch = File(args[0])
        val tree = File(args[1])

        approvalsLegs()
        jobBoardLegs()
        muteLegs(scratch)
        wiringPins(tree)

        if (failures > 0) {
            println("RoomAdditionsFixture: $failures FAILURE(S)")
            kotlin.system.exitProcess(1)
        }
        println("RoomAdditionsFixture: ALL PASS")
    }

    private fun approvalsLegs() {
        println("-- §ROOM-APPROVALS: one ask, two doors, settles exactly once --")
        val root = askRoot()
        val wire = AskTransport()
        ok(NovaOpenCodeLink.permsOf(root).size == 1 && NovaOpenCodeLink.questionsOf(root).size == 1,
            "the standing record holds one perm ask and one question ask (both doors read it)")

        val bad = NovaOpenCodeSeat.answerPermissionCore(root, "tok", wire, "perm-1", "maybe")
        ok(!bad.first && wire.posts.isEmpty(), "a reply outside the three answers is refused before any crossing")

        val first = NovaOpenCodeSeat.answerPermissionCore(root, "tok", wire, "perm-1", "once")
        ok(first.first, "the room door's answer crosses")
        ok(wire.posts.any { it.first.contains("/permission/perm-1/reply") && it.second.contains("\"once\"") },
            "the exact reply crossed to the ask's own reply door")
        ok(NovaOpenCodeLink.permsOf(root).isEmpty(), "the standing record clears on the answer")
        val second = NovaOpenCodeSeat.answerPermissionCore(root, "tok", wire, "perm-1", "reject")
        ok(!second.first && second.second.contains("no longer stands pending"),
            "the other door's tap on the settled ask fails NAMED (no double-ask, no stale ask)")

        val q = NovaOpenCodeSeat.answerQuestionCore(root, "tok", wire, "q-1", listOf("Only the parser"))
        ok(q.first, "the question answer (the picked option label) crosses")
        ok(wire.posts.any { it.first.contains("/question/q-1/reply") && it.second.contains("Only the parser") },
            "the picked label crossed verbatim as the answer")
        ok(NovaOpenCodeLink.questionsOf(root).isEmpty(), "the question record clears on the answer")
        val q2 = NovaOpenCodeSeat.answerQuestionCore(root, "tok", wire, "q-1", listOf("The whole tree"))
        ok(!q2.first && q2.second.contains("no longer stands pending"),
            "the settled question ask fails named at the second door too")
    }

    private fun jobBoardLegs() {
        println("-- §ROOM-JOBBOARD --")
        val j1 = NovaRoomJobs.start("nova", "check the build", 1_000L)
        val j2 = NovaRoomJobs.start("opencode", "run the tests", 1_100L)
        val live = NovaRoomJobs.liveJobs(1_200L)
        ok(live.size == 2 && live[0].member == "nova" && live[1].member == "opencode",
            "simultaneous jobs stand side by side, oldest first")
        NovaRoomJobs.bindRun("run-1", listOf(j1))
        ok(NovaRoomJobs.jobsForRun("run-1") == listOf(j1), "a run's binding returns exactly its own jobs")
        ok(NovaRoomJobs.jobsForRun("run-1").isEmpty(), "the binding is consumed by the settle read")
        val settled = NovaRoomJobs.settle(j1)
        ok(settled != null && settled.member == "nova", "settle removes exactly its own job")
        ok(NovaRoomJobs.settle(j1) == null, "settling twice is a no-op, never an error")
        ok(NovaRoomJobs.liveJobs(1_300L).map { it.id } == listOf(j2), "the other job still stands")
        ok(NovaRoomJobs.liveJobs(1_100L + NovaRoomJobs.WALL_MS + 1).isEmpty(),
            "a job past the board's wall is swept at read (no card pins over a dead job)")
    }

    private fun muteLegs(scratch: File) {
        println("-- §ROOM-MUTE --")
        val settings = JSONObject().put(
            "groupRoom.v1",
            JSONObject().put("muted", JSONArray().put("opencode").put("agent-researcher"))
        )
        ok(NovaGroupChat.mutedSpeakers(settings) == setOf("opencode", "agent-researcher"),
            "the room's own record round-trips (per member, persistent)")
        ok(NovaGroupChat.mutedSpeakers(JSONObject()).isEmpty(), "no record reads as nobody muted")

        val dir = File(scratch, "mute-vault")
        dir.mkdirs()
        val previous = NovaGroupChat.muteProvider
        NovaGroupChat.muteProvider = { setOf("agent-researcher", "opencode") }
        try {
            ok(NovaGroupChat.append(dir, "you", "his line", 1000L), "his own line always lands")
            ok(!NovaGroupChat.append(dir, "agent-researcher", "muted answer", 2000L),
                "a muted member's line does NOT land on the room floor")
            ok(NovaGroupChat.append(dir, "nova", "her line", 3000L), "an unmuted member's line lands")
            ok(!NovaGroupChat.appendOpenCodeArrival(dir, "muted arrival", 4000L),
                "a muted OpenCode arrival does not land on the floor")
            val floor = NovaGroupChat.thread(dir)
            ok(floor.map { it.speaker } == listOf("you", "nova"),
                "the floor holds exactly the unmuted lines")
            ok(NovaGroupDm.append(dir, "agent-researcher", "agent-researcher", "dm line still lands", 5000L),
                "the muted member's DM thread still lands (mute is the floor's gate only)")
        } finally {
            NovaGroupChat.muteProvider = previous
        }

        val muted = setOf("pc")
        ok(NovaGroupChat.floorArrivalMuted("group/m-100-pc.md", muted),
            "a muted PC floor note is held at the sync's write door")
        ok(!NovaGroupChat.floorArrivalMuted("group/m-100-nova.md", muted),
            "an unmuted member's floor note passes")
        ok(!NovaGroupChat.floorArrivalMuted("group-dm-agent-x/m-100-pc.md", muted),
            "a DM-folder note is never the floor's business")
    }

    private fun wiringPins(tree: File) {
        println("-- wiring (source pins) --")
        val srcDir = File(tree, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        ok(File(srcDir, "NovaRoomJobs.kt").isFile, "NovaRoomJobs.kt stands in the tree")
        val act = src("NovaMainActivity.kt")
        ok(act.contains("NovaRoomJobs.liveJobs("), "the room renders the board at its top")
        ok(act.contains("renderRoomAsks("), "the room renders the standing asks in place")
        ok(act.contains("NovaOpenCodeSeat.answerPermission(this, askId, reply)"),
            "the room's perm answers cross through the seat's own shell (the Settings door's core)")
        ok(act.contains("groupRoom.v1"), "the quiet switches write the room's own record")
        val chat = src("NovaChat.kt")
        ok(chat.contains("NovaRoomJobs.start(") && chat.contains("NovaRoomJobs.bindRun("),
            "NovaChat puts jobs on the board at the fan-out and binds them to their run")
        ok(chat.contains("NovaRoomJobs.jobsForRun(run.id)"), "the absorbs settle the run's jobs")
        ok(chat.contains("floorArrivalMuted("), "the bus sync's write door carries the mute gate")
        val group = src("NovaGroupChat.kt")
        ok(group.contains("fun mutedSpeakers(") && group.contains("muteProvider"),
            "the mute record + gate seam stand in NovaGroupChat")
    }
}
