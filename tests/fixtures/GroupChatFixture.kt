// GroupChatFixture — vc206 (Section E): the group chat
// proven at its seams.
//   Thread: lines land in the vault's group/ folder via
//     the bus note machinery and read back in order;
//     other folders' notes never render as group lines.
//   PC seat HONEST: append(pc) is refused by construction
//     (a pc line can only arrive over the bus); the seat
//     reads not-connected until paired + switch on, and
//     its state line says so plainly.
//   Participants + labels: You/Nova/PC + her shapes; a
//     fixed colour per speaker (stable across calls,
//     distinct across the three standing seats); every
//     name resolves for rendering.
//   Fan-out task: carries the ask + the thread's latest
//     lines (agent-to-agent context).
//   Face (source): the labelled "Group" tab beside the
//     share button; the sheet's own composer; every row
//     rendered through nameFor + colorFor; NovaChat's
//     fan-out + settle absorption stand; the main chat +
//     Sister panel forms are untouched by this surface
//     (their fixtures pass unedited — the standing
//     battery carries them).
// Run: GroupChatFixture <tempdir> <treeRoot>

package com.nova.agent

import org.json.JSONObject
import java.io.File

private var failures = 0
private var checks = 0

private fun ok(cond: Boolean, label: String) {
    checks++
    if (cond) println("  PASS  $label")
    else { failures++; println("  FAIL  $label") }
}

object GroupChatFixture {
    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        val storeDir = File(dir, "vault")
        storeDir.mkdirs()

        println("== the thread (vault group/ notes) ==")
        ok(NovaGroupChat.append(storeDir, "you", "first word", 1000L), "his line lands")
        ok(NovaGroupChat.append(storeDir, "nova", "answering", 2000L), "Nova's line lands")
        ok(NovaGroupChat.append(storeDir, "agent-researcher", "agent line", 3000L), "an agent's line lands under its slug")
        ok(!NovaGroupChat.append(storeDir, "pc", "faked pc line", 4000L), "a PC line can NEVER be authored on the phone (refused by construction)")
        ok(!NovaGroupChat.append(storeDir, "nova", "   ", 5000L), "blank lines are refused")
        // A note in another folder of the same vault is not a group line.
        NovaBus.writeVaultNote(storeDir, NovaBus.BusNote(
            "foreign-m-6000-nova", "sister/m-6000-nova.md",
            "---\nid: foreign-m-6000-nova\nupdated: 1970-01-01T00:00:00Z\n---\nother thread line\n"
        ))
        val thread = NovaGroupChat.thread(storeDir)
        ok(thread.size == 3, "the group thread reads back exactly its own 3 lines (the foreign-folder note stays in its folder)")
        ok(thread.map { it.speaker } == listOf("you", "nova", "agent-researcher"), "lines read back in order, speakers intact")
        ok(thread[0].text == "first word" && thread[2].text == "agent line", "line texts survive the note round trip")

        println("== the PC seat's honesty ==")
        ok(!NovaGroupChat.pcConnected(JSONObject()), "an empty bus state reads NOT connected")
        ok(NovaGroupChat.pcStateLine(JSONObject()).contains("not connected"), "the state line says not-connected plainly")
        ok(NovaGroupChat.pcStateLine(JSONObject()).contains("posts nothing"), "the state line says it posts nothing until then")
        val pairedOff = JSONObject().put("busSync.v1", JSONObject().put("paired", true).put("switchOn", false))
        ok(!NovaGroupChat.pcConnected(pairedOff), "paired but switch OFF still reads not connected")
        val pairedOn = JSONObject().put("busSync.v1", JSONObject().put("paired", true).put("switchOn", true))
        ok(NovaGroupChat.pcConnected(pairedOn), "paired + switch on reads connected")

        println("== participants, names, colours ==")
        val shapes = listOf(
            NovaSubAgents.Shape("agent-researcher", "Researcher", "research", "docs"),
            NovaSubAgents.Shape("agent-nova-group-seat", NovaGroupChat.NOVA_SEAT_NAME, "group", "seat")
        )
        val roster = NovaGroupChat.participants(shapes)
        ok(roster.map { it.id } == listOf("you", "nova", "pc", "agent-researcher"), "the roster: You, Nova, PC, her agents (Nova's seat is not double-listed)")
        ok(NovaGroupChat.nameFor("nova", shapes) == "Nova" && NovaGroupChat.nameFor("agent-researcher", shapes) == "Researcher", "every speaker resolves to a display name")
        ok(NovaGroupChat.colorFor("nova") == NovaGroupChat.colorFor("nova"), "a speaker's colour is fixed (stable across calls)")
        val three = setOf(NovaGroupChat.colorFor("you"), NovaGroupChat.colorFor("nova"), NovaGroupChat.colorFor("pc"))
        ok(three.size == 3, "the three standing seats wear distinct colours")
        ok(NovaGroupChat.colorFor("agent-researcher") == NovaGroupChat.colorFor("agent-researcher"), "an agent's colour is fixed by its slug")

        println("== fan-out ==")
        val task = NovaGroupChat.fanOutTask("what should we build next?", thread, shapes)
        ok(task.contains("what should we build next?"), "the fan-out task carries his ask")
        ok(task.contains("first word") && task.contains("agent line"), "the fan-out task carries the thread's latest lines (agent-to-agent context)")
        val researchTask = NovaGroupChat.specialistTask(task, "Researcher", "research")
        val groupTask = NovaGroupChat.specialistTask(task, "Nova", "conversation lead")
        ok(researchTask != groupTask && researchTask.contains("research specialty"), "each room seat receives a distinct specialty assignment")

        println("== the face (source) ==")
        val main = src("NovaMainActivity.kt")
        // vc218 re-pin: the labelled Group tab stood in the
        // top bar until vc213 §ICONS (build 121) moved it —
        // by the owner's word — into the share (Open) menu as
        // its Group row, reaching the same toggle through
        // toggleGroupPanelDoor(). These legs pin the CURRENT
        // shipped form (they failed identically on the vc217
        // base; TabsRestoreFixture pins the same truth).
        ok(main.contains("toggleGroupPanelDoor()"), "the group sheet's door stands in the activity (toggleGroupPanelDoor)")
        val export = src("NovaChatExport.kt")
        ok(export.contains("buildOpenMenuRows") && export.contains("Group"), "the Group row stands inside the share (Open) menu's rows")
        ok(main.contains("fun openGroupPanel()") && main.contains("fun closeGroupPanel()"), "the sheet opens + hides (tab toggle; swipe-down in its build)")
        ok(main.contains("NovaChat.postGroupMessage(text)"), "the sheet's own composer posts through the fan-out road")
        ok(main.contains("NovaGroupChat.nameFor(m.speaker, shapes)") && main.contains("NovaGroupChat.colorFor(m.speaker)"), "every group line renders labelled + coloured (avatar + name)")
        val chat = src("NovaChat.kt")
        ok(chat.contains("fun postGroupMessage(text: String)"), "the fan-out road stands in NovaChat")
        ok(chat.contains("absorbGroupRun(run)"), "settled answers absorb into the group thread")
        ok(chat.contains("ensureGroupNovaSeat()"), "Nova's own seat is ensured through the standing shape road")
        ok(chat.contains("NovaGroupChat.specialistTask(task, s.name, s.division)"), "unaddressed room fan-out assigns each agent its own specialty")

        println("GROUPCHAT: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
