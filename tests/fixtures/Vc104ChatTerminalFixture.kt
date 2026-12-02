package com.nova.agent

import java.io.File

/**
 * Vc104ChatTerminalFixture — host proof for vc104 Scope B
 * (a command the owner puts in chat with the explicit
 * `/term` marker runs in her terminal, shown in chat in
 * the steps LAW form).
 *
 * vc107 REWRITE (pre-freeze, design §6 — one leg set):
 * the panel and NovaPermDoor are DELETED in vc107; the
 * /term door now runs DIRECTLY on the inside engine
 * (NovaLinux) from NovaChatDoors, owning its own
 * one-at-a-time slot, its tracked cwd and its settle.
 * The PermDoor legs are replaced by NovaLinux ladder
 * legs (READY gate on NovaLinux.currentState, the
 * ladder's userText + builderNarration + the Linux pivot
 * on a not-ready settle); the panel-session legs die
 * with the panel (their subject is deleted — recorded
 * in W6's report); the matcher legs and the busy/caps
 * legs stand verbatim from vc104/vc106.
 *
 * Two halves, in the house idiom:
 *  1. PURE legs against the production NovaTermTrigger
 *     matcher (compiled from the real source — no mirror):
 *     marked forms are RUN with the verbatim remainder
 *     (multi-line preserved), a bare / whitespace-only
 *     marker is HOW_TO, and every unmarked or neighbouring
 *     shape is NOT_A_COMMAND.
 *  2. SOURCE-SHAPE legs reading the production files: the
 *     sendUser intercept sits in the slash block before the
 *     transcript append; the chat door (vc107 form) carries
 *     the busy refusal, the shipped step mould and NO
 *     NovaGate; its gate is the NovaLinux ladder (READY or
 *     the ladder speaks); it owns the one-at-a-time slot
 *     (chatTermJobId), submits via NovaLinux under a
 *     term-<seq> id with the tracked cwd, honours the
 *     door-local clear/help words, never offers the nova
 *     hook, polls bounded (SHELL_POLL_MS / SHELL_WAIT_MS)
 *     and settles exactly once through settleChatTermJob
 *     (a timed-out poll hands the job to watchChatTermJob,
 *     the settle owner of record); runShellTool's dispatch
 *     names and gate stand untouched.
 *
 * Usage: Vc104ChatTerminalFixture [args…] — any arg may be
 * the tree root, the source root (…/com/nova/agent's parent
 * chain in either layout) or the agent source dir; the
 * production sources are located from the first arg that
 * resolves. With no resolvable root the source legs are
 * SKIPPED and said so (the Vc66InsetsFixture idiom).
 *
 * Compile with the production NovaTermTrigger.kt alongside.
 */
object Vc104ChatTerminalFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, cond: Boolean, detail: Any? = "") {
        if (cond) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    private fun finish() {
        println("VC104-CHAT-TERMINAL: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        matcherSection()
        sourceSection(args)
        finish()
    }

    // ---------- 1. the pure trigger matcher ----------

    private fun expectRun(name: String, raw: String, command: String) {
        val m = NovaTermTrigger.match(raw)
        check(
            name,
            m.kind == NovaTermTrigger.Kind.RUN && m.command == command,
            "kind=${m.kind} command=<${m.command}>"
        )
    }

    private fun expectKind(name: String, raw: String, kind: NovaTermTrigger.Kind) {
        val m = NovaTermTrigger.match(raw)
        check(name, m.kind == kind, "kind=${m.kind} command=<${m.command}>")
    }

    private fun matcherSection() {
        // RUN forms: the marker in both shapes, any case,
        // the remainder verbatim (multi-line preserved).
        expectRun("matcher run: '/term ls -la' runs 'ls -la'", "/term ls -la", "ls -la")
        expectRun("matcher run: '/term:ls -la' (colon, no space) runs 'ls -la'", "/term:ls -la", "ls -la")
        expectRun("matcher run: '/term: ls -la' (colon + space) runs 'ls -la'", "/term: ls -la", "ls -la")
        expectRun("matcher run: mixed-case marker '/TeRm ls -la' runs", "/TeRm ls -la", "ls -la")
        expectRun("matcher run: command case preserved '/term: PWD' runs 'PWD'", "/term: PWD", "PWD")
        expectRun(
            "matcher run: multi-line remainder preserved '/term echo hi\\npwd'",
            "/term echo hi\npwd", "echo hi\npwd"
        )
        expectRun(
            "matcher run: multi-line colon remainder preserved",
            "/term:echo one\necho two", "echo one\necho two"
        )
        expectRun(
            "matcher run: the command's internal spacing is verbatim '/term echo  hi'",
            "/term echo  hi", "echo  hi"
        )
        expectRun("matcher run: leading whitespace on the line is trimmed first", "  /term ls", "ls")

        // HOW_TO: the bare marker, in any dress.
        expectKind("matcher how-to: '/term' alone", "/term", NovaTermTrigger.Kind.HOW_TO)
        expectKind("matcher how-to: '/TERM' alone (case-insensitive)", "/TERM", NovaTermTrigger.Kind.HOW_TO)
        expectKind("matcher how-to: '/term ' (trailing space)", "/term ", NovaTermTrigger.Kind.HOW_TO)
        expectKind("matcher how-to: '/term   ' (only whitespace after)", "/term   ", NovaTermTrigger.Kind.HOW_TO)
        expectKind("matcher how-to: '/term:' alone", "/term:", NovaTermTrigger.Kind.HOW_TO)
        expectKind("matcher how-to: '/term:   ' (only whitespace after colon)", "/term:   ", NovaTermTrigger.Kind.HOW_TO)
        expectKind("matcher how-to: '  /term  ' (padded bare marker)", "  /term  ", NovaTermTrigger.Kind.HOW_TO)

        // NOT_A_COMMAND: unmarked lines and every neighbour
        // fall through byte-identical — none is claimed.
        expectKind("matcher not: 'ls -la' (unmarked command-like)", "ls -la", NovaTermTrigger.Kind.NOT_A_COMMAND)
        expectKind("matcher not: 'turn bluetooth off' (prose command)", "turn bluetooth off", NovaTermTrigger.Kind.NOT_A_COMMAND)
        expectKind("matcher not: '/model' (slash neighbour)", "/model", NovaTermTrigger.Kind.NOT_A_COMMAND)
        expectKind("matcher not: '/key' (slash neighbour)", "/key", NovaTermTrigger.Kind.NOT_A_COMMAND)
        expectKind("matcher not: '/key openrouter' (slash neighbour with arg)", "/key openrouter", NovaTermTrigger.Kind.NOT_A_COMMAND)
        expectKind("matcher not: '/compress' (slash neighbour)", "/compress", NovaTermTrigger.Kind.NOT_A_COMMAND)
        expectKind("matcher not: '/systems' (slash neighbour)", "/systems", NovaTermTrigger.Kind.NOT_A_COMMAND)
        expectKind("matcher not: 'idea: x' (prefix route)", "idea: x", NovaTermTrigger.Kind.NOT_A_COMMAND)
        expectKind("matcher not: 'call mom' (phone-command door's line)", "call mom", NovaTermTrigger.Kind.NOT_A_COMMAND)
        expectKind("matcher not: '/terminal x' (longer word is not the marker)", "/terminal x", NovaTermTrigger.Kind.NOT_A_COMMAND)
        expectKind("matcher not: '/ term x' (space after the slash)", "/ term x", NovaTermTrigger.Kind.NOT_A_COMMAND)
        expectKind("matcher not: '/termx ls' (marker must end at space/colon)", "/termx ls", NovaTermTrigger.Kind.NOT_A_COMMAND)
        expectKind("matcher not: 'term ls' (no slash)", "term ls", NovaTermTrigger.Kind.NOT_A_COMMAND)
        expectKind("matcher not: ordinary prose mentioning the terminal", "please run ls for me in the terminal", NovaTermTrigger.Kind.NOT_A_COMMAND)
        expectKind("matcher not: empty line", "", NovaTermTrigger.Kind.NOT_A_COMMAND)
    }

    // ---------- 2. source-shape legs ----------

    private fun agentDir(args: Array<String>): File? {
        val candidates = ArrayList<File>()
        for (a in args) {
            candidates.add(File(a, "project/src/com/nova/agent"))
            candidates.add(File(a, "src/com/nova/agent"))
            candidates.add(File(a, "com/nova/agent"))
            candidates.add(File(a))
        }
        candidates.add(File("project/src/com/nova/agent"))
        candidates.add(File("tree/project/src/com/nova/agent"))
        for (c in candidates) {
            if (File(c, "NovaChat.kt").isFile) return c
        }
        return null
    }

    private fun region(src: String, from: String, to: String): String {
        val a = src.indexOf(from)
        if (a < 0) return ""
        val b = src.indexOf(to, a + from.length)
        return if (b > a) src.substring(a, b) else src.substring(a)
    }

    private fun sourceSection(args: Array<String>) {
        val dir = agentDir(args)
        if (dir == null) {
            println("SKIP source pins: production source tree not readable from the harness host")
            return
        }
        fun src(name: String): String {
            val f = File(dir, name)
            return if (f.isFile) f.readText() else ""
        }
        val chatSrc = src("NovaChat.kt")
        val doorsSrc = src("NovaChatDoors.kt")
        val triggerSrc = src("NovaTermTrigger.kt")
        check(
            "source: the three surviving production files readable at the given root (vc107: NovaTerminalPanel.kt is DELETED — its absence is pinned by vc107-removal-check)",
            chatSrc.isNotEmpty() && doorsSrc.isNotEmpty() && triggerSrc.isNotEmpty() &&
                !File(dir, "NovaTerminalPanel.kt").exists()
        )
        check(
            "source: the trigger matcher is Android-free (no android import)",
            !triggerSrc.contains("import android") && triggerSrc.contains("object NovaTermTrigger")
        )

        // The intercept: in the slash block, beside /model
        // (vc118-A re-pin: the /key arm is removed entire),
        // before the transcript append.
        val idxTrigger = chatSrc.indexOf("NovaTermTrigger.match(text)")
        val idxKey = chatSrc.indexOf("== \"/model\"")
        val idxSystems = chatSrc.indexOf("NovaSystemsDoor.isDoor")
        val idxAppend = chatSrc.indexOf("appendMessage(\"user\", intake.textToStore")
        check(
            "source: sendUser consults the trigger matcher in the slash block (after /model, before /systems — vc118-A: the /key arm is removed)",
            idxKey >= 0 && idxTrigger > idxKey && idxSystems > idxTrigger,
            "key=$idxKey trigger=$idxTrigger systems=$idxSystems"
        )
        check(
            "source: the intercept returns before the transcript append (the line is never stored, never reaches the brain)",
            idxTrigger >= 0 && idxAppend > idxTrigger,
            "trigger=$idxTrigger append=$idxAppend"
        )
        val slashRegion = if (idxTrigger >= 0 && idxSystems > idxTrigger) chatSrc.substring(idxTrigger, idxSystems) else ""
        check(
            "source: HOW_TO posts her how-to note via surfaceNote and RUN calls the chat door",
            slashRegion.contains("NovaTermTrigger.Kind.HOW_TO") && slashRegion.contains("surfaceNote(") &&
                slashRegion.contains("NovaTermTrigger.Kind.RUN") &&
                slashRegion.contains("NovaChatDoors.runChatTerminal(")
        )

        // The chat door (vc107 form: NovaChatDoors.runChatTerminal
        // + its worker body, up to the phone-command section).
        val door = region(doorsSrc, "fun runChatTerminal", "// ---------- direct phone commands")
        check("source: the chat door exists in NovaChatDoors", door.isNotEmpty())
        // vc111 RE-RULE (2026-11-20; coordinator-approved
        // pre-freeze fixture re-ruling ii-2): chartered
        // behaviour change — the /term door runs mid-turn as
        // a side job (B5 section 3), so the busy refusal the
        // pin below asserted is removed by charter. The pin
        // is re-pinned to the vc111 truth, keeping its
        // protective intent (the door's mid-turn behaviour
        // is pinned, not unpinned): within the
        // runChatTerminal region of NovaChatDoors.kt the
        // refusal text is ABSENT, NovaChat.busy is ABSENT,
        // and the door's owner stamp withOwner("door-term")
        // is PRESENT.
        check(
            "source: RE-RULED 2026-11-20 — the /term door runs mid-turn as a side job: no busy refusal in the door region (refusal text and NovaChat.busy absent), owner-stamped door-term",
            !door.contains("I'm in the middle of something") && !door.contains("NovaChat.busy") &&
                door.contains("withOwner(\"door-term\")")
        )
        check(
            "source: the door emits the shipped terminal-step mould (tool/terminal, label, firstLine, her tell)",
            door.contains("NovaSteps.emit(\"tool\", \"terminal\", label, firstLine") &&
                door.contains("in the terminal on your phone now.")
        )
        check(
            "source: the door carries its completion via noteWithIdleSteps",
            door.contains("NovaChat.noteWithIdleSteps")
        )
        check(
            "source: NO NovaGate in the door path (no awaitApproval, no gateAsk — the engine ladder only, per the vc107 door law)",
            !door.contains("awaitApproval") && !door.contains("gateAsk")
        )
        check(
            "source: NO NovaPermDoor anywhere in the door (the door is deleted entire in vc107)",
            !door.contains("NovaPermDoor") && !doorsSrc.contains("NovaPermDoor")
        )
        check(
            "source: the door mints no thinking episode",
            !door.contains("beginThinking")
        )
        check(
            "source: the engine gate is the NovaLinux ladder — READY or nothing is submitted",
            door.contains("NovaLinux.currentState(ctx)") &&
                door.contains("state != NovaLinuxCore.BuilderState.READY")
        )
        check(
            "source: a not-ready settle speaks the ladder's own line + builderNarration, with the Linux pivot appended",
            door.contains("NovaLinuxCore.userText(state)") && door.contains("builderNarration(state)") &&
                door.contains("linuxPivotWall(state)")
        )
        check(
            "source: the door owns its one-at-a-time slot (chatTermJobId) — a held slot refuses, never queues",
            door.contains("chatTermJobId != null") &&
                door.contains("a terminal command is still running — commands run one at a time here, and nothing waits in a queue")
        )
        check(
            "source: submit goes to NovaLinux under a term-<seq> id with the tracked cwd",
            door.contains("NovaLinux.submitTermCommand(ctx, command, cwd, jobId)") &&
                door.contains("\"term-\" + chatTermSeq.incrementAndGet()")
        )
        check(
            "source: the door honours the door-local words before any gate (clear / help, the shipped help text)",
            door.contains("\"clear\"") && door.contains("\"help\"") && door.contains("CHAT_TERM_HELP_TEXT")
        )
        check(
            "source: the nova hook is NOT offered to chat lines (no hook call in the door)",
            !door.contains("novaModeHook") && !door.contains("hook(act, cmd)")
        )
        check(
            "source: the door's poll is the bounded runShellTool pattern (SHELL_POLL_MS / SHELL_WAIT_MS, NovaLinux.pollTerm)",
            door.contains("NovaLinux.pollTerm(ctx, jobId)") && door.contains("SHELL_POLL_MS") && door.contains("SHELL_WAIT_MS")
        )
        check(
            "source: settle frees the slot exactly once, by job-id match, in settleChatTermJob (shared by the poll and the watcher)",
            door.split("settleChatTermJob(ctx, jobId)").size - 1 >= 2 &&
                door.contains("if (chatTermJobId == jobId) chatTermJobId = null")
        )
        check(
            "source: output lines ride the step (termLine) and the note reuses shellResultText — no forked 4000 cap in the door",
            door.contains("step.termLine(line)") && door.contains("shellResultText(outcome, tail)") &&
                !door.contains("4000")
        )
        check(
            "source: the timeout leg reports still-running, not killed, and hands the job to the watcher (the settle owner of record)",
            door.contains("Still running after") && door.contains("not killed") &&
                door.contains("watchChatTermJob(ctx, jobId)")
        )
        check(
            "source: help text truth — the refusal is named, no 'waits' wording (vc107 CHAT_TERM_HELP_TEXT)",
            doorsSrc.contains("a new command is refused while one is running") &&
                !doorsSrc.contains("a new command waits until the running one settles")
        )

        // runShellTool: untouched — dispatch names + gate.
        val shell = region(doorsSrc, "fun runShellTool", "fun runChatTerminal")
        check(
            "source: runShellTool stands with its NovaGate automation ask first",
            shell.contains("gateAsk(") && shell.contains("\"automation\"")
        )
        // vc111 re-pin 2026-11-20: B3's stop race added the third argument — gateAsk delegates as awaitApproval(cap, label, stopRequested) (shipped NovaChatDoors.kt:3316-3317).
        check(
            "source: the gate seam itself is intact (gateAsk still delegates to NovaGate.awaitApproval)",
            doorsSrc.contains("NovaGate.awaitApproval(cap, label, stopRequested)")
        )
        check(
            "source: the shell dispatch names still route to runShellTool in NovaChat",
            chatSrc.contains("\"bash\", \"shell\", \"exec\", \"linuxRunCommand\" -> NovaChatDoors.runShellTool(args)")
        )
    }
}
