package com.nova.agent

import java.io.File

/**
 * BlankReturnFixture — host proof for the blank-return lane
 * (2026-11-23): the owner's device report — "That screen goes
 * blank when I come out of settings — inside Nova's" — and the
 * same morning's reopen report (first reopen: chat up EMPTY,
 * logo only; second reopen: everything back).
 *
 * THE MECHANISM (named from NovaMainActivity.kt, frozen 153):
 * the chat thread is ONE standing RecyclerView (Stage B),
 * created and attached to chatHost exactly once by
 * ensureChatRecycler(), whose first line early-returns when
 * the instance exists; the field is never nulled. But show()'s
 * leave-chat leg called chatHost.removeAllViews() on EVERY
 * navigation away from chat — detaching the standing surface.
 * On return, show("chat") made the (now empty) host VISIBLE
 * and renderChat() reconciled into the DETACHED view through
 * the early return: no crash, no error, a blank chat. Nothing
 * in the tree ever re-attached it (chatHost is named in this
 * one file only; one addView site in it). The only recovery
 * was activity recreation — process death, finish+relaunch,
 * or onResume's theme recreate() — which is precisely the
 * owner's "second reopen showed everything": the first reopen
 * resumed the same activity (blank persists), the second
 * recreated it (fresh attach). Both reports, one defect.
 *
 * THE FIX: show()'s chatHost leg is visibility-only — the
 * host hides off-chat and shows on chat; navigation never
 * detaches the standing surface. The clear was the screenBox
 * pattern (pages rebuilt per navigation) misapplied to a
 * surface that is never rebuilt.
 *
 * This fixture pins:
 *  1. A state-machine simulation of the OLD control flow,
 *     proving it blanks on the first return and never
 *     recovers without recreation (the defect witness), and
 *     of the NEW flow, proving every chat landing renders —
 *     Settings round trips, sub-page chains, tab hops,
 *     self-refreshes, 25 deterministic round trips — with
 *     the surface created exactly once and never detached.
 *  2. Source pins over NovaMainActivity.kt: the destructive
 *     call exists ONLY inside ensureChatRecycler's creation
 *     block (immediately before the single addView), the
 *     visibility-only leg stands in show(), the field is
 *     never nulled, the return render path is intact, and
 *     no other source file names chatHost at all.
 *
 * Usage: BlankReturnFixture <tempdir> <treeRoot>
 */
object BlankReturnFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else {
            failures++
            println("FAIL $name")
        }
    }

    /** The shipped control flow, modelled at the attachment
     *  seam: [detachOnLeave] is the ONLY difference between
     *  the defective build (true) and the fixed one (false).
     *  ensure() mirrors ensureChatRecycler: early return when
     *  the standing instance exists; create+attach otherwise. */
    private class Surface(private val detachOnLeave: Boolean) {
        var created = 0
        var attached = false
        var hostVisible = false
        fun ensure() {
            if (created > 0) return // chatRecycler?.let { return it }
            created++
            attached = true
        }
        fun show(name: String) {
            if (name == "chat") {
                hostVisible = true
                ensure() // renderChat()'s call
            } else {
                if (detachOnLeave) attached = false // chatHost.removeAllViews()
                hostVisible = false
            }
        }
        /** What the owner sees on the chat screen: the host is
         *  up AND the thread surface is attached inside it. */
        fun chatRendered(): Boolean = hostVisible && attached
        /** Activity recreation: a fresh activity starts with
         *  no standing instance (the field dies with it). */
        fun recreate() {
            created = 0
            attached = false
            hostVisible = false
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val mainSrc = File(root, "project/src/com/nova/agent/NovaMainActivity.kt").readText()

        // ---- 1. Simulation: the defect witness (old flow) ----
        run {
            val s = Surface(detachOnLeave = true)
            s.show("chat")
            check("witness: old flow renders the first chat", s.chatRendered())
            s.show("settings")
            s.show("chat")
            check("witness: old flow BLANKS on the first return from Settings", !s.chatRendered())
            // No in-activity trigger recovers it: more
            // navigation, self-refreshes, tab hops — all render
            // into the detached view.
            listOf("chats", "chat", "chat", "goals", "chat", "settings", "setpage", "settings", "chat")
                .forEach { s.show(it) }
            check("witness: old flow never recovers inside the activity", !s.chatRendered())
            // Recreation is the only door back — the owner's
            // second reopen.
            s.recreate()
            s.show("chat")
            check("witness: old flow renders again only after recreation", s.chatRendered())
        }

        // ---- 2. Simulation: the fixed flow ----
        run {
            val s = Surface(detachOnLeave = false)
            s.show("chat")
            check("fixed: cold start renders", s.chatRendered())
            s.show("settings"); s.show("chat")
            check("fixed: Settings round trip renders", s.chatRendered())
            // His real Settings wandering: index -> category -> index -> back.
            listOf("settings", "setpage", "settings", "chat").forEach { s.show(it) }
            check("fixed: Settings sub-page chain renders on return", s.chatRendered())
            listOf("chats", "chat", "goals", "chat", "feeds", "chat", "book", "chat").forEach { s.show(it) }
            check("fixed: tab hops render on every return", s.chatRendered())
            s.show("chat"); s.show("chat")
            check("fixed: chat self-refresh renders", s.chatRendered())
            val tours = listOf("settings", "chats", "goals", "search", "people", "ideas", "feeds", "book")
            var allRendered = true
            repeat(25) { i ->
                s.show(tours[i % tours.size]); s.show("chat")
                if (!s.chatRendered()) allRendered = false
            }
            check("fixed: 25 deterministic round trips all render", allRendered)
            check("fixed: the standing surface is created exactly once (no churn)", s.created == 1)
            check("fixed: the surface is never detached after creation", s.attached)
        }

        // ---- 3. Source pins over NovaMainActivity.kt ----
        val clearCall = "chatHost.removeAllViews()"
        val clearCount = mainSrc.split(clearCall).size - 1
        check("pin: exactly one chatHost.removeAllViews() in the file (the creation leg)", clearCount == 1)

        val ensureIdx = mainSrc.indexOf("private fun ensureChatRecycler")
        val clearIdx = mainSrc.indexOf(clearCall)
        val addIdx = mainSrc.indexOf("chatHost.addView(recycler")
        val assignIdx = mainSrc.indexOf("chatRecycler = recycler")
        check(
            "pin: the one clear sits inside ensureChatRecycler, immediately ahead of the single addView and the field assignment",
            ensureIdx >= 0 && clearIdx > ensureIdx && addIdx > clearIdx && assignIdx > addIdx
        )
        check(
            "pin: exactly one chatHost.addView(recycler) — the creation attach",
            mainSrc.split("chatHost.addView(recycler").size - 1 == 1
        )
        check(
            "pin: show()'s chatHost leg is visibility-only (VISIBLE on chat, GONE elsewhere)",
            mainSrc.contains("chatHost.visibility = if (name == \"chat\") View.VISIBLE else View.GONE")
        )
        check(
            "pin: chatRecycler is never nulled (the standing instance lives for the activity)",
            !mainSrc.contains("chatRecycler = null")
        )
        check(
            "pin: ensureChatRecycler still early-returns on the standing instance",
            mainSrc.contains("chatRecycler?.let { return it }")
        )
        run {
            val renderIdx = mainSrc.indexOf("private fun renderChat()")
            val ensureCallIdx = mainSrc.indexOf("ensureChatRecycler()", renderIdx)
            check(
                "pin: renderChat still obtains the surface through ensureChatRecycler (the return render path)",
                renderIdx >= 0 && ensureCallIdx > renderIdx
            )
        }
        check(
            "pin: show()'s chat branch still calls renderChat() on landing",
            mainSrc.contains("\"chat\" -> {") && mainSrc.contains("renderChat()")
        )
        run {
            // chatHost is this file's alone: no other source
            // can detach, hide or re-attach the surface behind
            // the fix's back.
            val srcDir = File(root, "project/src")
            val others = srcDir.walkTopDown()
                .filter { it.isFile && (it.extension == "kt" || it.extension == "java") }
                .filter { it.name != "NovaMainActivity.kt" }
                .filter { it.readText().contains("chatHost") }
                .toList()
            check("pin: no other source file names chatHost", others.isEmpty())
        }

        if (failures > 0) {
            println("BLANK-RETURN: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("BLANK-RETURN: ALL PASS")
    }
}
