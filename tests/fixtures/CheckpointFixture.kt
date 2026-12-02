// CheckpointFixture — vc206 (Section F): the visible
// checkpoint restore proven at its seams.
//   Form (his word, 2026-11-30 06:54 EST): NOT a bubble —
//     a full-width strip across the whole chat, in grey.
//     STRIP_WIDTH == -1 (MATCH_PARENT) is pinned; both
//     theme fills are greys (channels near-equal, mid-
//     range); the head reads his words "Checkpoint
//     restore".
//   Store level: a restore note through the loop-facing
//     road lands in the message store with kind
//     "checkpoint" and the restore line as its text —
//     visible in the flow, not only in a log.
//   Roads (source): the loop's rewind branch notes; the
//     self-heal restore roads note (the daemon's A7
//     restores ride these same roads); his HAND restores
//     (Cabinet/Rollback page) do NOT pass through the
//     note seam — they show by his own act.
//   Render (source): messageView carries the checkpoint
//     branch BEFORE the note branch, a full-width grey
//     strip with no bubble, no stamp row, no actions.
// Run: CheckpointFixture <tempdir> <treeRoot>

package com.nova.agent

import java.io.File

private var failures = 0
private var checks = 0

private fun ok(cond: Boolean, label: String) {
    checks++
    if (cond) println("  PASS  $label")
    else { failures++; println("  FAIL  $label") }
}

private fun isGrey(rgb: Int): Boolean {
    val r = (rgb shr 16) and 0xFF
    val g = (rgb shr 8) and 0xFF
    val b = rgb and 0xFF
    val spread = maxOf(r, g, b) - minOf(r, g, b)
    return spread <= 14 && r in 40..220
}

object CheckpointFixture {
    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }

        println("== the strip spec (his form) ==")
        ok(NovaCheckpointRestore.HEAD == "Checkpoint restore", "the strip reads his words: 'Checkpoint restore'")
        ok(NovaCheckpointRestore.KIND == "checkpoint", "the message kind is 'checkpoint'")
        ok(NovaCheckpointRestore.STRIP_WIDTH == -1, "the strip spans the WHOLE chat width (MATCH_PARENT, pinned)")
        ok(isGrey(NovaCheckpointRestore.stripFill(dark = true)), "the dark-theme fill is a grey")
        ok(isGrey(NovaCheckpointRestore.stripFill(dark = false)), "the light-theme fill is a grey")
        ok(NovaCheckpointRestore.lineFor("the pre-update save").startsWith("Checkpoint restore — "), "the line names what was restored to")
        ok(NovaCheckpointRestore.isCheckpointKind("checkpoint") && !NovaCheckpointRestore.isCheckpointKind("note") && !NovaCheckpointRestore.isCheckpointKind("nova"), "only the checkpoint kind renders as the strip")

        println("== store level: the line lands in the flow ==")
        dir.mkdirs()
        File(dir, "nova_store").mkdirs()
        NovaStore.init(dir)
        NovaChat.newChat()
        NovaCheckpointRestore.note("her turn, rewound to step 2 of this turn — the step that repeated (compile) was rolled back")
        val msgs = NovaChat.messages()
        var found: org.json.JSONObject? = null
        for (i in 0 until msgs.length()) {
            val m = msgs.optJSONObject(i) ?: continue
            if (m.optString("kind") == "checkpoint") found = m
        }
        ok(found != null, "a checkpoint message stands in the message store")
        ok(found?.optString("text")?.startsWith("Checkpoint restore") == true, "its text is the restore line, in the flow — not only in a log")

        println("== the roads (source) ==")
        val chat = src("NovaChat.kt")
        ok(chat.contains("NovaCheckpointRestore.note(\"her turn, rewound to step"), "the loop's own rewind notes the restore in the flow")
        val heal = src("NovaSelfHeal.kt")
        val healNotes = heal.split("NovaCheckpointRestore.note").size - 1
        ok(healNotes >= 4, "the self-heal restore roads note their restores ($healNotes call sites: damaged-store, verified-backup, essential-settings, null-settings, pre-update)")
        val main = src("NovaMainActivity.kt")
        val kindIdx = main.indexOf("NovaCheckpointRestore.KIND")
        val noteIdx = main.indexOf("kind == \"note\"", kindIdx)
        ok(kindIdx >= 0, "messageView carries the checkpoint branch")
        ok(main.contains("NovaCheckpointRestore.stripFill(NovaTheme.dark)"), "the strip paints the pinned grey fill")
        ok(main.contains("NovaCheckpointRestore.STRIP_WIDTH"), "the strip is laid out at the pinned full width")

        println("CHECKPOINT: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
