package com.nova.agent

import java.io.File

/**
 * EmojiMannerFixture — vc211 §H (owner's order, 2026-11-30
 * 20:30 EST: "add the emoji how you does").
 *
 * The check of record first: her chat ALREADY carries a
 * reaction mechanism (F-AB, 2026-11-16) — the
 * [[react:<emoji>]] directive at a reply's head becomes a
 * reaction badge on the owner's message (stored as the
 * message's "reaction" rider, rendered by the face). §H
 * invents no mechanism; it widens the TEACHING in the
 * standing seat (NovaChat.REACTION_PROMPT, appended to the
 * assembled prompt in runTurn and to the local brain's
 * system) to her builder's register.
 *
 *  H1 the guidance: the directive form + the occasions
 *     (a joke, a win, a plan, good news; a hard moment
 *     gets care, never celebration).
 *  H2 the in-message manner: natural + sparing, a
 *     playful nod, at most one, never decoration spam.
 *  H3 the plain zones: never inside code, diffs, records
 *     or error reports.
 *  H4 the mechanism stands in the tree (source legs):
 *     the directive parse + the badge write in NovaChat,
 *     the "reaction" rider in the face's scalar riders.
 *
 * Host-compiled against the production classes; run by
 * the vc211 lane runner.
 */
object EmojiMannerFixture {

    private var failures = 0

    private fun check(name: String, ok: Boolean, detail: Any? = null) {
        if (ok) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name ${detail ?: ""}")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val p = NovaChat.REACTION_PROMPT

        // ---- H1: the reaction guidance + occasions ----
        check("H1 the directive form is taught",
            p.contains("[[react:<emoji>]]") && p.contains("reaction badge on HIS message"), p.take(120))
        check("H1 the occasions are named, hard moments get care",
            p.contains("a joke, a win, a plan coming together, good news") &&
                p.contains("a hard moment gets a caring one, never a celebration"))
        check("H1 at most one, most replies carry none",
            p.contains("At most one per reply") && p.contains("most replies carry none"))

        // ---- H2: the in-message manner ----
        check("H2 her own messages carry the same sparing hand",
            p.contains("In your own messages, use emoji the same way") &&
                p.contains("naturally and sparingly") && p.contains("a playful nod") &&
                p.contains("never decoration spam"), p.take(200))

        // ---- H3: the plain zones ----
        check("H3 code, diffs, records and error reports stay plain",
            p.contains("never inside code, diffs, records or error reports"))

        // ---- H4: the mechanism stands ----
        val root = if (args.size > 1) args[1] else ""
        val chatSrc = File(root, "project/src/com/nova/agent/NovaChat.kt")
        val faceSrc = File(root, "project/src/com/nova/agent/NovaMainActivity.kt")
        if (root.isEmpty() || !chatSrc.isFile || !faceSrc.isFile) {
            println("SKIP H4 source legs: production source tree not readable from the harness host")
        } else {
            val chat = chatSrc.readText()
            val face = faceSrc.readText()
            check("H4 the badge write stands in NovaChat (the reaction lands on his message)",
                chat.contains("m.put(\"reaction\", emoji)"))
            check("H4 the face carries the reaction rider",
                face.contains("\"reaction\"") && face.contains("MESSAGE_SCALAR_RIDERS"))
            check("H4 the teaching rides the assembly (vc212: the local assembly is gone with the local brain; one assembly stands)",
                chat.contains("REACTION_PROMPT"))
        }

        println(if (failures == 0) "EmojiMannerFixture: ALL PASS" else "EmojiMannerFixture: $failures FAILURES")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
