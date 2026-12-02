package com.nova.agent

import java.io.File

/**
 * Vc111TurnFixture — host proof for vc111 (NO QUEUE PRISON:
 * steer, stop, side work; owner report 2026-11-19 22:59 EST)
 * composed with the vc110 per-turn latch as ONE object
 * (composition contract, workers/track-vc110-composition.md).
 *
 * What is pinned, and why each pin exists:
 *
 *  - THE STOP MATCHER (NovaStopTrigger.match, Track A1's pure
 *    grammar): the owner's halts fire — bare stop, punctuated
 *    and capitalised forms, the prefix shapes, and his real
 *    screenshot sentence ("I want u to stop this action
 *    alert", the message that queued behind the work it was
 *    meant to stop) — and the tasks/negations/errands never
 *    fire: a job shape is the cron door's, a negation is not
 *    a halt, an errand is not a halt, and a stop word buried
 *    in a longer sentence (or past the contains rule's
 *    10-word bound) is an ordinary message.
 *
 *  - THE DERIVATION (NovaBrains.routerKindFor, contract
 *    §4.1): VOICE beats everything; PHONE next; tool
 *    activity escalates any class to WORKING; the tool-free
 *    arm reads the latched class — WORK plans (PLANNING),
 *    TALK takes the talk road (RouterKind.TALK; the road was
 *    named CHAT when this fixture was written — vc110's
 *    freeze renamed it, and the vc111 freeze re-pins the
 *    name here, contract §5.3 R-1; same ERNIE seat).
 *
 *  - THE LATCH (NovaTurnClassifier, as built in
 *    NovaTurnContext.kt): the scheduled-job origin marker —
 *    the literal curly-quote prefix NovaWorkService builds —
 *    latches WORK; ordinary text latches TALK. Origin-marker
 *    rule only, no scoring.
 *
 *  - THE WIRING (source pins on NovaChat.kt): the stop door
 *    sits in sendInternal before the slash doors, guarded to
 *    owner sends (!machine); a running turn's steer append
 *    exists; the two shipped queue notices are GONE and the
 *    two lane-truth notices stand in their place; busy and
 *    queuedText are derived registry getters with no var
 *    backing; sendUserQueued exists as the machine door and
 *    carries no steer append; the loop-head steer drain sits
 *    before the prune block (source order); the stopped
 *    append writes the "state":"stopped" transcript marker;
 *    NovaWorkService.java sends through sendUserQueued twice
 *    and sendUser zero times.
 *
 *  - THE REGISTRY (unit-level, NovaTurnRegistry): a created
 *    context waits PENDING in its chat's FIFO; one RUNNING
 *    turn per chat (claim resolves through runningTurnFor,
 *    the claim latches the class); pending order is FIFO and
 *    oldestPendingText reads the oldest PENDING text across
 *    chats; a stop on a context is a plain flag set on that
 *    context alone; markSettled releases the chat's byChat
 *    slot so the next pending context can claim.
 *
 *  - THE E-LOCKS' PRESENCE: NovaStore.mutate call sites in
 *    NovaChat.kt and NovaChatDoors.kt (E1/E8); NovaArchive's
 *    indexLock stands (E9).
 *
 * Usage: Vc111TurnFixture <tempdir> <treeRoot>
 */
object Vc111TurnFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else {
            failures++
            println("FAIL $name")
        }
    }

    private fun src(root: File, rel: String): String {
        val f = File(root, rel)
        return if (f.exists()) f.readText() else ""
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args.getOrElse(1) { args.getOrElse(0) { "." } })
        val agent = "project/src/com/nova/agent"
        val chatSrc = src(root, "$agent/NovaChat.kt")
        val doorsSrc = src(root, "$agent/NovaChatDoors.kt")
        val archiveSrc = src(root, "$agent/NovaArchive.kt")
        val workSrc = src(root, "$agent/NovaWorkService.java")

        // ---------- the stop matcher: positives ----------
        check(
            "vc111 stop: bare \"stop\" is a stop command",
            NovaStopTrigger.match("stop") == NovaStopTrigger.Result.STOP
        )
        check(
            "vc111 stop: \"stop.\" (trailing punctuation stripped) is a stop command",
            NovaStopTrigger.match("stop.") == NovaStopTrigger.Result.STOP
        )
        check(
            "vc111 stop: \"Stop!\" (case + punctuation normalised) is a stop command",
            NovaStopTrigger.match("Stop!") == NovaStopTrigger.Result.STOP
        )
        check(
            "vc111 stop: \"stop this\" (exact whole-message shape) is a stop command",
            NovaStopTrigger.match("stop this") == NovaStopTrigger.Result.STOP
        )
        check(
            "vc111 stop: \"stop what you're doing\" (prefix shape) is a stop command",
            NovaStopTrigger.match("stop what you're doing") == NovaStopTrigger.Result.STOP
        )
        check(
            "vc111 stop: the owner's real sentence — \"I want u to stop this action alert\" (contains shape, 8 words) is a stop command",
            NovaStopTrigger.match("I want u to stop this action alert") == NovaStopTrigger.Result.STOP
        )
        check(
            "vc111 stop: \"i want you to stop\" (ends with a bounded stop) is a stop command",
            NovaStopTrigger.match("i want you to stop") == NovaStopTrigger.Result.STOP
        )

        // ---------- the stop matcher: negatives ----------
        check(
            "vc111 stop: \"stop the backup job\" is NOT a stop command (a job shape — the cron door's)",
            NovaStopTrigger.match("stop the backup job") == NovaStopTrigger.Result.NOT_A_COMMAND
        )
        check(
            "vc111 stop: \"don't stop\" is NOT a stop command (negation wins over every rule)",
            NovaStopTrigger.match("don't stop") == NovaStopTrigger.Result.NOT_A_COMMAND
        )
        check(
            "vc111 stop: \"never stop\" is NOT a stop command (negation)",
            NovaStopTrigger.match("never stop") == NovaStopTrigger.Result.NOT_A_COMMAND
        )
        check(
            "vc111 stop: \"stop by the store\" is NOT a stop command (errand shape)",
            NovaStopTrigger.match("stop by the store") == NovaStopTrigger.Result.NOT_A_COMMAND
        )
        check(
            "vc111 stop: an ordinary message carrying stop mid-sentence — \"we need to stop climate change\" — is NOT a stop command",
            NovaStopTrigger.match("we need to stop climate change") == NovaStopTrigger.Result.NOT_A_COMMAND
        )
        check(
            "vc111 stop: a contains shape past the 10-word bound is NOT a stop command (15 words)",
            NovaStopTrigger.match("i really really want you to please stop this thing right now today ok friend") == NovaStopTrigger.Result.NOT_A_COMMAND
        )

        // ---------- the derivation: routerKindFor, 4 inputs ----------
        check(
            "vc111 derivation: VOICE beats all — voice + phone batch + tool activity, WORK class, is VOICE",
            NovaBrains.callShapeFor(voiceConversation = true, hasPhoneBatch = true, hasToolActivity = true, turnClass = NovaBrains.TurnClass.WORK) == NovaBrains.CallShape.VOICE
        )
        check(
            "vc111 derivation: PHONE next — phone batch + tool activity, WORK class, is PHONE (not WORKING)",
            NovaBrains.callShapeFor(voiceConversation = false, hasPhoneBatch = true, hasToolActivity = true, turnClass = NovaBrains.TurnClass.WORK) == NovaBrains.CallShape.PHONE
        )
        check(
            "vc111 derivation: PHONE tool-free — phone batch, TALK class, is PHONE",
            NovaBrains.callShapeFor(voiceConversation = false, hasPhoneBatch = true, hasToolActivity = false, turnClass = NovaBrains.TurnClass.TALK) == NovaBrains.CallShape.PHONE
        )
        check(
            "vc111 derivation: WORK + tool activity is WORKING (escalation)",
            NovaBrains.callShapeFor(voiceConversation = false, hasPhoneBatch = false, hasToolActivity = true, turnClass = NovaBrains.TurnClass.WORK) == NovaBrains.CallShape.WORKING
        )
        check(
            "vc111 derivation: WORK tool-free is PLANNING (the class decides the tool-free arm)",
            NovaBrains.callShapeFor(voiceConversation = false, hasPhoneBatch = false, hasToolActivity = false, turnClass = NovaBrains.TurnClass.WORK) == NovaBrains.CallShape.PLANNING
        )
        check(
            "vc111 derivation: TALK tool-free is TALK (vc111 freeze re-pin: was CHAT — vc110's freeze renamed the talk road CHAT→TALK; same ERNIE seat, contract §5.3 R-1)",
            NovaBrains.callShapeFor(voiceConversation = false, hasPhoneBatch = false, hasToolActivity = false, turnClass = NovaBrains.TurnClass.TALK) == NovaBrains.CallShape.TALK
        )
        check(
            "vc111 derivation: TALK + tool activity is WORKING (escalation is class-blind)",
            NovaBrains.callShapeFor(voiceConversation = false, hasPhoneBatch = false, hasToolActivity = true, turnClass = NovaBrains.TurnClass.TALK) == NovaBrains.CallShape.WORKING
        )

        // ---------- the latch: NovaTurnClassifier ----------
        val cronText = "Scheduled job \u201CBackup\u201D: run the backup"
        check(
            "vc111 latch: the cron marker is the literal curly-quote prefix NovaWorkService builds (\"Scheduled job \" + U+201C)",
            NovaTurnClassifier.CRON_MARKER == "Scheduled job \u201C"
        )
        check(
            "vc111 latch: a scheduled-job text carries the origin marker",
            NovaTurnClassifier.isCronOrigin(cronText)
        )
        check(
            "vc111 latch: a scheduled-job text latches WORK",
            NovaTurnClassifier.classFor(cronText) == NovaBrains.TurnClass.WORK
        )
        check(
            "vc111 latch: ordinary text carries no marker and latches TALK",
            !NovaTurnClassifier.isCronOrigin("hello, what is on my calendar today") &&
                NovaTurnClassifier.classFor("hello, what is on my calendar today") == NovaBrains.TurnClass.TALK
        )

        // ---------- source pins: NovaChat wiring ----------
        val sendInternalIdx = chatSrc.indexOf("private fun sendInternal")
        val stopDoorIdx = if (sendInternalIdx >= 0) chatSrc.indexOf("NovaStopTrigger.match(text)", sendInternalIdx) else -1
        val slashIdx = if (sendInternalIdx >= 0) chatSrc.indexOf("SLASH DISPATCH", sendInternalIdx) else -1
        check(
            "vc111 wiring: the stop door is seated in sendInternal before the slash doors, guarded to owner sends (!machine)",
            sendInternalIdx >= 0 && stopDoorIdx > sendInternalIdx && slashIdx > stopDoorIdx &&
                chatSrc.contains("if (!machine && NovaStopTrigger.match(text) == NovaStopTrigger.Result.STOP)")
        )
        check(
            "vc111 wiring: the steer append exists — a running turn's steerInbox takes the send's stored text",
            chatSrc.contains("steerInbox.add(SteerEntry(intake.textToStore")
        )
        check(
            "vc111 wiring: the old hygiene notice text is ABSENT (\"This chat has grown heavy, so I'm compacting it first — your message is queued…\")",
            !chatSrc.contains("This chat has grown heavy, so I'm compacting it first — your message is queued and I'll pick it up the moment the fold finishes.")
        )
        check(
            "vc111 wiring: the old busy notice text is ABSENT (\"I'm still working on your last message — this one's queued…\")",
            !chatSrc.contains("I'm still working on your last message — this one's queued and I'll pick it up the moment I finish.")
        )
        check(
            "vc111 wiring: the new compacting-lane notice is present (lane truth, not a queue promise)",
            chatSrc.contains("This chat has grown heavy — I'm compacting it first, and your message will be picked up as soon as the fold lands.")
        )
        check(
            // BUILD 64 FREEZE RE-PIN (pre-freeze, 2026-11-23, parent
            // sign-off of record at this freeze's dispatch): this pin
            // named a steer-notice wording that was never the shipped
            // text — it fails identically on the untouched 153 base
            // (pre-existing staleness, not a regression of the
            // concurrent lane). The shipped wording, kept
            // byte-identical by the Slot 64 rebase, is what the pin
            // now names.
            "vc111 wiring: the steer notice is present (\"Got it — bending what I'm doing to include that.\")",
            chatSrc.contains("Got it — bending what I'm doing to include that.")
        )
        check(
            "vc111 wiring: busy is a derived registry getter with no var backing",
            chatSrc.contains("val busy: Boolean get() = NovaTurnRegistry.anyRunning()") &&
                !chatSrc.contains("var busy")
        )
        check(
            "vc111 wiring: queuedText is a derived registry getter with no var backing",
            chatSrc.contains("val queuedText: String? get() = NovaTurnRegistry.oldestPendingText()") &&
                !chatSrc.contains("var queuedText")
        )
        val qStart = chatSrc.indexOf("fun sendUserQueued")
        val qEnd = if (qStart >= 0) chatSrc.indexOf("private fun sendInternal", qStart) else -1
        val qRegion = if (qStart >= 0 && qEnd > qStart) chatSrc.substring(qStart, qEnd) else ""
        check(
            "vc111 wiring: sendUserQueued exists as the machine door (machine = true) and its region contains no steer append",
            qRegion.contains("sendInternal(text, null, machine = true") && !qRegion.contains("steerInbox")
        )
        val steerIdx = chatSrc.indexOf("val steerBatch: List<SteerEntry>")
        val pruneIdx = if (steerIdx >= 0) chatSrc.indexOf("pruneStaleToolResultsDetailed(msgs", steerIdx) else -1
        check(
            "vc111 wiring: the loop-head steer drain sits before the prune block (source order)",
            steerIdx >= 0 && pruneIdx > steerIdx
        )
        check(
            "vc111 wiring: the stopped append writes the \"state\":\"stopped\" transcript marker",
            chatSrc.contains("if (stopped) extra.put(\"state\", \"stopped\")")
        )
        check(
            "vc111 wiring: NovaWorkService.java sends through sendUserQueued twice and sendUser zero times",
            workSrc.split(".sendUserQueued(").size - 1 == 2 && !workSrc.contains(".sendUser(")
        )

        // ---------- the registry, unit-level ----------
        val gen = NovaChat.accountGeneration()
        val scope = NovaStore.accountScope
        val chatA = "vc111-fixture-chat-a"
        val chatB = "vc111-fixture-chat-b"
        val c1 = NovaTurnRegistry.create(chatA, gen, scope, TurnOrigin.OWNER, cronText, false, null)
        val c2 = NovaTurnRegistry.create(chatA, gen, scope, TurnOrigin.OWNER, "second pending message", false, null)
        val c3 = NovaTurnRegistry.create(chatB, gen, scope, TurnOrigin.OWNER, "ordinary hello", false, null)
        check(
            "vc111 registry: a created context waits PENDING in its chat's FIFO, in creation order, and nextPending reads the oldest",
            c1.state == TurnState.PENDING &&
                NovaTurnRegistry.pendingFor(chatA) == listOf(c1, c2) &&
                NovaTurnRegistry.nextPending(chatA) == c1
        )
        check(
            "vc111 registry: oldestPendingText reads the oldest PENDING text across chats",
            NovaTurnRegistry.oldestPendingText() == cronText
        )
        check(
            "vc111 registry: no turn is RUNNING before a claim (runningTurnFor is null)",
            NovaTurnRegistry.runningTurnFor(chatA) == null && !NovaTurnRegistry.anyRunning()
        )
        NovaTurnRegistry.markClaimed(c1)
        check(
            "vc111 registry: one RUNNING turn per chat — the claim resolves through runningTurnFor, leaves the FIFO, and latches the class (cron text → WORK)",
            c1.state == TurnState.RUNNING &&
                NovaTurnRegistry.runningTurnFor(chatA) == c1 &&
                c1.turnClass == NovaBrains.TurnClass.WORK &&
                NovaTurnRegistry.pendingFor(chatA) == listOf(c2) &&
                NovaTurnRegistry.nextPending(chatA) == c2
        )
        check(
            "vc111 registry: oldestPendingText advances to the next PENDING text once the oldest is claimed",
            NovaTurnRegistry.oldestPendingText() == "second pending message"
        )
        c1.stopRequested = true
        check(
            "vc111 registry: a stop on a context is a plain flag set on that context alone (the running resolution reads it; the pending context is untouched)",
            NovaTurnRegistry.runningTurnFor(chatA)?.stopRequested == true && !c2.stopRequested
        )
        NovaTurnRegistry.markSettled(c1)
        check(
            "vc111 registry: markSettled releases byChat — the chat has no running turn, the settled context leaves the registry, the pending FIFO survives",
            NovaTurnRegistry.runningTurnFor(chatA) == null &&
                c1.state == TurnState.SETTLED &&
                !NovaTurnRegistry.allContexts().contains(c1) &&
                NovaTurnRegistry.pendingFor(chatA) == listOf(c2)
        )
        NovaTurnRegistry.markClaimed(c2)
        val c2Claimed = NovaTurnRegistry.runningTurnFor(chatA) == c2 && c2.turnClass == NovaBrains.TurnClass.TALK
        NovaTurnRegistry.markSettled(c2)
        NovaTurnRegistry.markSettled(c3)
        check(
            "vc111 registry: the next pending context claims after a settle and latches its own class (ordinary text → TALK)",
            c2Claimed
        )
        check(
            "vc111 registry: after every context settles, nothing is pending or running and both chats' FIFOs are empty",
            !NovaTurnRegistry.anyPending() && !NovaTurnRegistry.anyRunning() &&
                NovaTurnRegistry.pendingFor(chatA).isEmpty() && NovaTurnRegistry.pendingFor(chatB).isEmpty()
        )

        // ---------- the E-locks' presence ----------
        check(
            "vc111 locks: NovaStore.mutate call sites exist in NovaChat.kt (E1/E8 wraps)",
            chatSrc.contains("NovaStore.mutate {")
        )
        check(
            "vc111 locks: NovaStore.mutate call sites exist in NovaChatDoors.kt (E8 wraps)",
            doorsSrc.contains("NovaStore.mutate {")
        )
        check(
            "vc111 locks: NovaArchive's indexLock stands and guards its sections (E9)",
            archiveSrc.contains("private val indexLock") && archiveSrc.contains("synchronized(indexLock)")
        )

        if (failures > 0) {
            println("VC111-TURN: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC111-TURN: ALL PASS")
    }
}
