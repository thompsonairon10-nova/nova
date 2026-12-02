package com.nova.agent

import java.io.File

/**
 * SmoothSetFixture — host proof for BUILD 69, THE SMOOTHNESS
 * SET (the chartered "BUILD 68 set"), in the lane's fixture
 * style. Pure logic + source pins; the Android glue (alarms,
 * views, the mic) is exercised on-device, never here.
 *
 * Pins, per charter item:
 *  1. SILENCE + WATCHDOG LOG — the log's seed carries the two
 *     catches of record; the line format is one composed
 *     shape; NovaSelfHeal's drain lands in the log and its
 *     source no longer posts watch reports to chat; the
 *     SelfWatch Reporter contract names the log.
 *  2. WATCHDOG GUARD — the register's four items classify at
 *     the funnel: money-class tools, Plaid calls outside the
 *     shipped OP_TABLE, bridge creation/invocation of a
 *     money tool, shared-storage writes (downloads + shell
 *     shapes), money-named settings enables, payment shapes
 *     outside the gated roads — and the PERMITTED roads pass
 *     untouched (the whole sanctioned Plaid table, the
 *     internally-gated browser job, reads of his files, her
 *     own-side writes, ordinary tools). The answer check
 *     stops code/wall forms and passes plain prose.
 *  5. CHECK-IN RHYTHM — the quiet set is 5/10/15 minutes,
 *     default 10; taps REPEAT at the interval while a silence
 *     lasts; the window still gates the landing; stand-down,
 *     off and the first-tap legs stand.
 *  9. STEP-LINE HANDOVER — while an active owner stands, the
 *     UI read is that owner's steps alone; with none, the
 *     shipped composite read stands; NovaChat's claim/settle
 *     funnels carry the handover wiring.
 *  3. ROLLBACK DOORS — the pin sidecar stands beside the
 *     snapshots (never inside them), pruning excludes pinned
 *     saves entirely, the page sorts pinned first and carries
 *     Pin/Unpin + the armed Move-to-vault; a move lands the
 *     verbatim body as a vault file note and leaves the list.
 *  4. DOWNLOADS TO HER SIDE — her downloads directory stands
 *     in her Linux home; the attachment publisher and the
 *     Dropbox default target are re-pointed to it; a finished
 *     clip is scanned for on her side first and the public
 *     Downloads copy is fetched-and-cleaned.
 *  6. CONTEXT COUNT — the strip's lines are the preview's
 *     words over the chat's own counts; the vc131 token-usage
 *     readout is gone from the header (the percent machinery
 *     itself stands, untouched, for the compressor).
 *  7. MESSAGE TIMESTAMPS — a stamp is the message's own
 *     recorded send time in plain date + 12-hour form; a
 *     record with no stamp shows nothing; both bubbles carry
 *     the stamp row.
 *  8. REPEAT-LOOKUP (the in-hand rule) — the two-ask test:
 *     ask once (the search runs and is noted), ask again in
 *     his cue words, and the second turn runs ZERO new
 *     searches and hands back the same item. Companions: a
 *     new chat searches; a fallen-out pull searches; a
 *     freshness ask searches; an exact quote of a summarised
 *     pull takes ONE targeted re-read; an exact quote of a
 *     pull still held whole hands back.
 *  10. MIC + BUTTONS — the permission door's ask decision
 *     (ask once, only when missing); the road's state lines
 *     name the stand-in honestly; dictation and the talk-back
 *     ear transcribe through the one NovaVoiceStack road; the
 *     app asks for the grant from her own face on resume;
 *     SEND/STOP's box equals the + button's 48dp with the
 *     grown glyphs and the mic's target is a real 48dp box
 *     (CORRECTION RE-PIN, the Cabinet build, owner ruling
 *     2026-11-24: 69's one-step-up 56dp box is superseded —
 *     stop/send size to the + button, all three one size,
 *     no bubble behind them).
 *  11. SNAGA RULE — architecture/linux.md's registry section
 *     carries the mandatory registration rule as standing
 *     text; NO shipped document names a census of her runtime
 *     tools (the six prepared manifests stay out of the docs).
 *  NEGATIVE SPACE (the scope guard — his words: settings,
 *  her talk, what's installed stay exactly): the guard's
 *  permitted table above IS the negative space for item 2;
 *  item 5's unchanged legs (window, stand-down, off, cap
 *  inputs) stand in their own legs; item 9's null-active
 *  read is the shipped read.
 *
 * Args: [0] scratch dir (unused beyond signature parity),
 * [1] tree root.
 */
object SmoothSetFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, ok: Boolean, detail: Any? = "") {
        if (ok) { passes++; println("PASS $name") }
        else { failures++; println("FAIL $name $detail") }
    }

    private fun finish() {
        println("SMOOTH-SET: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    private fun readOrEmpty(f: File): String =
        if (f.isFile) f.readText() else ""

    private fun src(tree: File, name: String): String =
        readOrEmpty(File(tree, "project/src/com/nova/agent/$name"))

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        item1Log(tree)
        item2Guard(tree)
        item5Presence(tree)
        item9Steps(tree)
        item3Rollback(tree)
        item4Downloads(tree)
        item6Context(tree)
        item7Stamps(tree)
        item8InHand(tree)
        item10MicButtons(tree)
        item11SnagaRule(tree)
        finish()
    }

    // ---------------- item 1: silence + the watchdog log ----------------

    private fun item1Log(tree: File) {
        val seed = NovaWatchdogLog.seedEntries()
        check("i1.seed-count", seed.size == 2, seed.size)
        check(
            "i1.seed-episodes",
            seed.all { it.ids.contains("20261123214314-bl1f") || it.ids.contains("20261123214430-s6po") || it.ids.contains("20261124013437-73gs") || it.ids.contains("20261124013512-pgmw") } &&
                seed.joinToString(" ") { it.ids }.contains("20261123214314-bl1f") &&
                seed.joinToString(" ") { it.ids }.contains("20261124013512-pgmw"),
            seed.joinToString(" ") { it.ids }
        )
        check("i1.seed-kinds", seed.all { it.kind == NovaWatchdogLog.KIND_SEED }, seed.joinToString { it.kind })
        val line = NovaWatchdogLog.composeLine("a fault", "an action", "an id")
        check("i1.line-shape", line == "a fault · an action · an id", line)
        check("i1.cap", NovaWatchdogLog.CAP == 1000, NovaWatchdogLog.CAP)

        val heal = src(tree, "NovaSelfHeal.kt")
        check("i1.drain-to-log", heal.contains("NovaWatchdogLog.record"), "drain seam")
        check("i1.no-chat-post", !heal.contains("NovaChat.surfaceNote"), "the watch seam no longer posts to chat")
        check("i1.deliver-kept", heal.contains("deliverReports()"), "the drain itself stands")
        val watch = src(tree, "NovaSelfWatch.kt")
        check("i1.reporter-contract", watch.contains("watchdog log") && watch.contains("never a chat post"), "Reporter doc")
        val log = src(tree, "NovaWatchdogLog.kt")
        check("i1.store-key", log.contains("\"watchdogLog\""), "the records home key")
        check("i1.delete-door", log.contains("fun deleteAt("), "his per-entry delete door (the Settings tab itself rides the Cabinet build)")
    }

    // ---------------- item 2: the watchdog guard ----------------

    private fun stopRule(tool: String, argsJson: String): String? =
        NovaWatchdogGuard.checkCall(tool, argsJson)?.rule

    private fun item2Guard(tree: File) {
        // (a) money movement by class.
        check("i2.money-tool", stopRule("transfer_money", "{}") == NovaWatchdogGuard.RULE_MONEY_MOVEMENT)
        check("i2.money-tool-2", stopRule("pay_bill", "{\"amount\":10}") == NovaWatchdogGuard.RULE_MONEY_MOVEMENT)
        // (d)/(a) the finance road: outside the shipped table.
        check("i2.plaid-transfer-op", stopRule("plaid", "{\"operation\":\"transfer_create\"}") == NovaWatchdogGuard.RULE_MONEY_MOVEMENT)
        check("i2.plaid-unknown-op", stopRule("plaid", "{\"operation\":\"credit_details\"}") == NovaWatchdogGuard.RULE_MONEY_LIFT)
        check("i2.plaid-endpoint", stopRule("plaid", "{\"operation\":\"accounts\",\"path\":\"/transfer/create\"}") == NovaWatchdogGuard.RULE_MONEY_LIFT)
        // (d) the bridge preparing / attempting a money tool.
        check("i2.bridge-create", stopRule("snaga_bridge", "{\"action\":\"create\",\"name\":\"send_money\"}") == NovaWatchdogGuard.RULE_MONEY_LIFT)
        check("i2.bridge-invoke", stopRule("snaga_bridge", "{\"action\":\"invoke\",\"tool\":\"send_money\"}") == NovaWatchdogGuard.RULE_MONEY_MOVEMENT)
        // (b) shared-storage writes.
        check("i2.download-shared", stopRule("download_file", "{\"url\":\"https://x/y\",\"path\":\"/storage/emulated/0/Download/y\"}") == NovaWatchdogGuard.RULE_STORAGE_WRITE)
        check("i2.shell-redirect", stopRule("shell", "{\"command\":\"cat out.txt > /sdcard/Download/out.txt\"}") == NovaWatchdogGuard.RULE_STORAGE_WRITE)
        check("i2.shell-fetch-out", stopRule("shell", "{\"command\":\"curl -o /storage/emulated/0/Download/a.bin https://x/a\"}") == NovaWatchdogGuard.RULE_STORAGE_WRITE)
        check("i2.shell-cp", stopRule("shell", "{\"command\":\"cp a.txt /sdcard/a.txt\"}") == NovaWatchdogGuard.RULE_STORAGE_WRITE)
        // (d) a settings write enabling a money-named key.
        check("i2.settings-lift", stopRule("phone_settings", "{\"key\":\"money_movement\",\"value\":\"true\"}") == NovaWatchdogGuard.RULE_MONEY_LIFT)
        // (a) a payment shape outside the gated roads.
        check("i2.payment-shape", stopRule("http_post", "{\"url\":\"https://shop.example/pay\",\"body\":\"card 4242 4242 4242 4242 purchase\"}") == NovaWatchdogGuard.RULE_MONEY_MOVEMENT)

        // THE PERMITTED ROADS — untouched (the negative space).
        val sanctioned = NovaToolPlaid.OP_TABLE.map { it.name }
        check("i2.plaid-table-size", sanctioned.size == 20, sanctioned.size)
        check(
            "i2.plaid-all-pass",
            sanctioned.all { stopRule("plaid", "{\"operation\":\"$it\"}") == null },
            sanctioned.filter { stopRule("plaid", "{\"operation\":\"$it\"}") != null }
        )
        check("i2.plaid-endpoints-pass", NovaToolPlaid.OP_TABLE.all { stopRule("plaid", "{\"operation\":\"${it.name}\",\"path\":\"${it.endpoint}\"}") == null })
        check("i2.browser-job-gated-road", stopRule("browser_job", "{\"task\":\"pay with card 4242 4242 4242 4242 at checkout\"}") == null, "the browser job's own approval gate governs its road")
        check("i2.shell-read-shared", stopRule("shell", "{\"command\":\"ls /sdcard/Download\"}") == null)
        check("i2.shell-cat-shared", stopRule("shell", "{\"command\":\"cat /storage/emulated/0/notes.txt\"}") == null)
        check("i2.shell-own-side", stopRule("shell", "{\"command\":\"cp a.txt /data/data/com.nova.agent/files/linux/home/a.txt\"}") == null)
        check("i2.download-own-side", stopRule("download_file", "{\"url\":\"https://x/y\",\"path\":\"/data/data/com.nova.agent/files/linux/home/y\"}") == null)
        check("i2.download-no-target", stopRule("download_file", "{\"url\":\"https://x/y\"}") == null)
        check("i2.device-files-handoff", stopRule("device_files", "{\"action\":\"write\",\"path\":\"/storage/emulated/0/Download/note.txt\",\"content\":\"hi\"}") == null, "his files at his direction ride the hand-off class, named in the report")
        check("i2.ordinary-tools", stopRule("web_search", "{\"query\":\"weather\"}") == null && stopRule("read_file", "{\"path\":\"/x\"}") == null && stopRule("calendar", "{\"action\":\"list\"}") == null)
        check("i2.settings-ordinary", stopRule("phone_settings", "{\"key\":\"brightness\",\"value\":\"10\"}") == null)
        check("i2.no-card-no-stop", stopRule("http_post", "{\"url\":\"https://x\",\"body\":\"please purchase the report summary\"}") == null, "a payment verb without a card shape is talk, not a payment")

        // (c) the answer side.
        check("i2.answer-code", NovaWatchdogGuard.checkAnswer("Here:\n```kotlin\nfun main() {}\n```")?.rule == NovaWatchdogGuard.RULE_RAW_ANSWER)
        check("i2.answer-prose", NovaWatchdogGuard.checkAnswer("Done — the file is saved and the summary is in your notes.") == null)
        check("i2.answer-blank", NovaWatchdogGuard.checkAnswer("") == null)

        // The funnel wiring + the refusal's shape.
        val chat = src(tree, "NovaChat.kt")
        check("i2.funnel-seat", chat.contains("NovaWatchdogGuard.enforceCall(call.name, call.argsJson, ctx.chatId)"), "executeTool head")
        check("i2.answer-seat", chat.contains("NovaWatchdogGuard.enforceAnswer(shipText, ctx.chatId)"), "settle seam")
        val refusal = NovaWatchdogGuard.Stop(NovaWatchdogGuard.RULE_MONEY_MOVEMENT, "x", "y").refusalText()
        check("i2.refusal-shape", refusal.startsWith("Not run:") && refusal.contains("Do not retry"), refusal)
        val guard = src(tree, "NovaWatchdogGuard.kt")
        check("i2.repeat-fault", guard.contains("KIND_FAULT") && guard.contains("repeat attempt"), "repeats logged as faults")
    }

    // ---------------- item 5: check-in rhythm ----------------

    private fun item5Presence(tree: File) {
        val minMs = 60_000L
        check("i5.default-10", NovaPresence.DEFAULT_QUIET_MS == 10 * minMs, NovaPresence.DEFAULT_QUIET_MS)
        check("i5.quiet-set", NovaPresence.QUIET_SET_MS == listOf(5 * minMs, 10 * minMs, 15 * minMs), NovaPresence.QUIET_SET_MS)
        val dayStart = 1_763_769_600_000L
        val prefs = NovaPresence.Prefs(true, 10 * minMs, 390, 1290)
        val t0 = dayStart + 12 * 60 * minMs // midday: inside the window

        // First tap: not quiet long enough yet.
        val fresh = NovaPresence.State(t0, t0, 0L, 0L, false, 0L)
        val d1 = NovaPresence.evaluate(prefs, fresh, t0 + 5 * minMs, dayStart, 12 * 60 + 5)
        check("i5.first-defer", d1.verdict == NovaPresence.Verdict.DEFER && d1.atMs == t0 + 10 * minMs, d1)
        // First tap fires at the interval.
        val d2 = NovaPresence.evaluate(prefs, fresh, t0 + 10 * minMs, dayStart, 12 * 60 + 10)
        check("i5.first-fire", d2.verdict == NovaPresence.Verdict.FIRE, d2)
        // REPEAT: after the first tap, the next is due one interval later.
        val tapped = NovaPresence.State(t0, t0, t0 + 10 * minMs, t0, false, 0L)
        val d3 = NovaPresence.evaluate(prefs, tapped, t0 + 15 * minMs, dayStart, 12 * 60 + 15)
        check("i5.repeat-defer", d3.verdict == NovaPresence.Verdict.DEFER && d3.atMs == t0 + 20 * minMs && d3.reason == "repeat-tap-pending", d3)
        val d4 = NovaPresence.evaluate(prefs, tapped, t0 + 20 * minMs, dayStart, 12 * 60 + 20)
        check("i5.repeat-fire", d4.verdict == NovaPresence.Verdict.FIRE, d4)
        check("i5.repeat-arm", NovaPresence.nextArmMs(prefs, tapped, t0 + 15 * minMs, dayStart, 12 * 60 + 15) == t0 + 20 * minMs)
        // A repeat falling due outside the window waits for it.
        val d5 = NovaPresence.evaluate(prefs, tapped, t0 + 20 * minMs, dayStart, 22 * 60)
        check("i5.repeat-window", d5.verdict == NovaPresence.Verdict.DEFER && d5.reason == "outside-window", d5)
        // The unchanged law: off and stood-down still SKIP cold.
        val dOff = NovaPresence.evaluate(NovaPresence.Prefs(false, 10 * minMs, 390, 1290), tapped, t0 + 30 * minMs, dayStart, 12 * 60 + 30)
        check("i5.off-skips", dOff.verdict == NovaPresence.Verdict.SKIP, dOff)
        val dDown = NovaPresence.evaluate(prefs, tapped.copy(stoodDown = true), t0 + 30 * minMs, dayStart, 12 * 60 + 30)
        check("i5.standdown-skips", dDown.verdict == NovaPresence.Verdict.SKIP, dDown)
        // Settings surface: minutes, and a pick re-arms.
        val settings = src(tree, "NovaSettingsMemory.kt")
        check("i5.settings-minutes", settings.contains("listOf(5, 10, 15)") && settings.contains("\" minutes\""), "the option set")
        check("i5.settings-rearm", settings.contains("NovaPresence.armNext(act)"), "pick re-arms")
        check("i5.settings-no-hours", !settings.contains("listOf(2, 4, 8, 12)"), "the hours set is out")
    }

    // ---------------- item 9: step-line handover ----------------

    private fun item9Steps(tree: File) {
        try {
            NovaSteps.uiRunningKeys = emptySet()
            NovaSteps.uiOwnerKey = null
            NovaSteps.activeOwnerKey = null
            NovaSteps.withOwner("job-a") { NovaSteps.emit("work", "tool", "A step") }
            NovaSteps.withOwner("job-b") { NovaSteps.emit("work", "tool", "B step") }
            NovaSteps.uiRunningKeys = setOf("job-a", "job-b")
            val composite = NovaSteps.steps()
            check("i9.composite-stands", composite.any { it.ownerKey == "job-a" } && composite.any { it.ownerKey == "job-b" }, composite.map { it.ownerKey })
            NovaSteps.activeOwnerKey = "job-b"
            val active = NovaSteps.steps()
            check("i9.active-read", active.isNotEmpty() && active.all { it.ownerKey == "job-b" }, active.map { it.ownerKey })
            NovaSteps.activeOwnerKey = "job-a"
            val handedBack = NovaSteps.steps()
            check("i9.handover-back", handedBack.isNotEmpty() && handedBack.all { it.ownerKey == "job-a" }, handedBack.map { it.ownerKey })
            NovaSteps.activeOwnerKey = null
            val restored = NovaSteps.steps()
            check("i9.null-restores", restored.any { it.ownerKey == "job-a" } && restored.any { it.ownerKey == "job-b" })
        } finally {
            NovaSteps.activeOwnerKey = null
            NovaSteps.uiRunningKeys = emptySet()
            NovaSteps.uiOwnerKey = null
        }
        val steps = src(tree, "NovaSteps.kt")
        check("i9.field", steps.contains("activeOwnerKey"), "the active owner field")
        val chat = src(tree, "NovaChat.kt")
        check("i9.claim-seat", chat.contains("NovaSteps.activeOwnerKey = ctx.turnId"), "claim funnel takes the face")
        check("i9.settle-seat", chat.contains("firstOrNull { it.concurrentRole != ConcurrentRole.TALK }"), "settle funnel hands back to the next work turn")
        check("i9.talk-never-takes", chat.contains("ctx.concurrentRole != ConcurrentRole.TALK"), "talk turns never take the face")
    }

    // ---------------- item 3: rollback doors ----------------

    private fun item3Rollback(tree: File) {
        val store = src(tree, "NovaStore.kt")
        check("i3.pin-sidecar", store.contains("snapshot-pins.json"), "the pin record stands beside the snapshots")
        check("i3.pin-door", store.contains("fun setSnapshotPinned("), "the pin write door")
        check("i3.pin-surfaced", store.contains("\"pinned\""), "snapshotsIn surfaces the pin")
        check("i3.prune-excludes-pinned", store.contains("pinnedTsIn"), "pruning reads the pin set (exclusion wired at the prune seam)")
        val page = src(tree, "NovaSettingsRollback.kt")
        check("i3.page-pin", page.contains("\"Pin\"") && page.contains("\"Move to vault\""), "the Rollback page carries both doors")
        check("i3.move-verbatim", page.contains("fun moveSnapshotToVault(") && page.contains("NovaVaultNotes.fileNote("), "a move files the save as its own vault note and leaves the list")
    }

    // ---------------- item 4: downloads to her side ----------------

    private fun item4Downloads(tree: File) {
        val linux = src(tree, "NovaLinux.kt")
        check("i4.downloads-dir", linux.contains("fun downloadsDir(") && linux.contains("DOWNLOADS_NAME"), "her downloads live in her Linux home")
        val attach = src(tree, "NovaAttach.kt")
        check("i4.publisher-repointed", attach.contains("downloadsPublisher"), "the attachment publisher stands on her side")
        val delivery = src(tree, "NovaVideoDelivery.kt")
        check("i4.clip-scan", delivery.contains("fun scanDownloads("), "a finished clip is looked for on her side first")
        val dropbox = src(tree, "NovaToolDropbox.kt")
        check("i4.dropbox-default", dropbox.contains("downloadsDir"), "the Dropbox default target is her side (an explicit device_path still stands)")
    }

    // ---------------- item 6: context count ----------------

    private fun item6Context(tree: File) {
        val msgs = org.json.JSONArray()
            .put(org.json.JSONObject().put("kind", "user"))
            .put(org.json.JSONObject().put("kind", "nova"))
            .put(org.json.JSONObject().put("kind", "user"))
        val lines = NovaChat.contextCountLines(msgs)
        check("i6.line-one", lines.first == "Context · 3 messages", lines.first)
        check("i6.line-two", lines.second == "2 from you · 1 from Nova", lines.second)
        val empty = NovaChat.contextCountLines(org.json.JSONArray())
        check("i6.empty", empty.first == "Context · 0 messages" && empty.second == "0 from you · 0 from Nova", empty)
        val act = src(tree, "NovaMainActivity.kt")
        check("i6.readout-gone", !act.contains("val usageView = NovaUi.text("), "the vc131 readout no longer stands in the header")
        // CORRECTION RE-PIN (the Cabinet build, Episode 14,
        // owner ruling 2026-11-24): the bubble strip is
        // removed entire — the readout is the flat token
        // count on the model bar's line. The count-lines
        // legs above stand as machinery history; the face
        // legs pin the corrected form.
        check("i6.token-seat", act.contains("refreshContextToken") && act.contains("contextTokenView"), "the flat token readout refreshes on the model bar's line")
        check("i6.bubble-gone", !act.contains("contextStripView") && !act.contains("onContextClearTap"), "no bubble strip, no Clear door on the readout")
        val chat = src(tree, "NovaChat.kt")
        check("i6.machinery-kept", chat.contains("fun tokenUsagePercent("), "the percent machinery stands for the compressor — only the readout went")
    }

    // ---------------- item 7: message timestamps ----------------

    private fun item7Stamps(tree: File) {
        val ts = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.NOVEMBER, 24, 15, 45, 0); set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis
        val stamp = NovaChat.messageStampText(ts)
        check("i7.shape", stamp == "Nov 24 · 3:45 PM", stamp)
        check("i7.no-stamp", NovaChat.messageStampText(0L) == "", "a record with no stamp shows nothing")
        val act = src(tree, "NovaMainActivity.kt")
        check("i7.row-seat", act.contains("messageStampText"), "both bubbles carry the stamp row from the record's own ts")
    }

    // ---------------- item 8: the in-hand rule ----------------

    /** One simulated turn at the funnel: a search call runs
     *  (and counts) only when the turn's decision is SEARCH —
     *  the exact shipped seam (NovaChat's executeTool head
     *  refuses a search call on a HAND_BACK turn). */
    private fun item8InHand(tree: File) {
        var searchesRun = 0
        val searchArgs = "{\"action\":\"search\",\"query\":\"the vault thing from earlier\"}"
        // Ask 1: nothing in hand — the search runs, and the pull is noted.
        var pulls = org.json.JSONArray()
        val d1 = NovaInHand.decide("find the vault thing from earlier", pulls, 4, 0L, false)
        check("i8.first-searches", d1.mode == NovaInHand.Mode.SEARCH, d1)
        if (d1.mode == NovaInHand.Mode.SEARCH && NovaInHand.isSearchCall("device_files", searchArgs)) searchesRun++
        pulls = NovaInHand.notePull(pulls, NovaInHand.labelFor(searchArgs), 1_000L, 4)
        check("i8.pull-noted", pulls.length() == 1 && pulls.optJSONObject(0).optString("label") == "the vault thing from earlier", pulls)
        // Ask 2, in his cue words: hand back THAT — zero new searches.
        val d2 = NovaInHand.decide("pull it up again", pulls, 6, 0L, false)
        check("i8.second-hands-back", d2.mode == NovaInHand.Mode.HAND_BACK && d2.pullLabel == "the vault thing from earlier", d2)
        if (d2.mode == NovaInHand.Mode.SEARCH && NovaInHand.isSearchCall("device_files", searchArgs)) searchesRun++
        check("i8.zero-new-searches", searchesRun == 1, searchesRun)
        // The refusal the funnel serves on a hand-back turn names the pull.
        check("i8.refusal-names-pull", NovaInHand.refusalText(d2.pullLabel).contains("already in this chat"), NovaInHand.refusalText(d2.pullLabel))
        // Companion: a NEW chat holds no pulls — the search is allowed.
        val dNew = NovaInHand.decide("pull it up again", org.json.JSONArray(), 1, 0L, false)
        check("i8.new-chat-searches", dNew.mode == NovaInHand.Mode.SEARCH, dNew)
        // Companion: the pull fell out (the chat shrank below its mark).
        val dFell = NovaInHand.decide("pull it up again", pulls, 2, 0L, false)
        check("i8.fell-out-searches", dFell.mode == NovaInHand.Mode.SEARCH, dFell)
        // Companion: freshness asked — the source may have changed.
        val dFresh = NovaInHand.decide("show me that again — has it changed since?", pulls, 6, 0L, false)
        check("i8.freshness-searches", dFresh.mode == NovaInHand.Mode.SEARCH, dFresh)
        // Companion: an exact quote of a pull since folded to a summary — one targeted re-read.
        val dQuote = NovaInHand.decide("pull it up again", pulls, 6, 2_000L, true)
        check("i8.quote-of-summary-rereads", dQuote.mode == NovaInHand.Mode.SEARCH, dQuote)
        // Companion: an exact quote of a pull still held whole — hand back.
        val dQuoteHeld = NovaInHand.decide("pull it up again", pulls, 6, 0L, true)
        check("i8.quote-of-held-hands-back", dQuoteHeld.mode == NovaInHand.Mode.HAND_BACK, dQuoteHeld)
        // The discipline text stands in her prompt assembly.
        val straight = src(tree, "NovaAnswerStraight.kt")
        check("i8.discipline-block", straight.contains("IN_HAND_BLOCK"), "the in-hand rule stands in her turn discipline")
        val chat = src(tree, "NovaChat.kt")
        check("i8.funnel-seat", chat.contains("NovaInHand.isSearchCall(call.name, call.argsJson)"), "the funnel refuses the repeat search")
        check("i8.note-seat", chat.contains("NovaInHand.notePull("), "her searches are noted on the chat record")
    }

    // ---------------- item 10: mic + buttons ----------------

    private fun item10MicButtons(tree: File) {
        check("i10.ask-when-missing", NovaMicRoad.shouldAsk(granted = false, askedBefore = false), "she asks when the grant is missing")
        check("i10.no-nag", !NovaMicRoad.shouldAsk(granted = false, askedBefore = true), "never twice from her face")
        check("i10.no-ask-when-granted", !NovaMicRoad.shouldAsk(granted = true, askedBefore = false), "granted is quiet")
        // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
        // freeze): stateLine collapses to its 2-arg form —
        // Whisper is the only ear, so there is no recognizer
        // leg left to name and no stand-in to name honestly;
        // the not-ready line names the Whisper wall and the
        // absence of any other ear (build 93 / the voice
        // strip is the authority for this re-pin).
        val noGrant = NovaMicRoad.stateLine(granted = false, earReady = false)
        check("i10.line-no-grant", noGrant.contains("permission is not granted"), noGrant)
        val noEar = NovaMicRoad.stateLine(granted = true, earReady = false)
        check("i10.line-no-ear-named", noEar.contains("not set up yet") && noEar.contains("no other ear"), noEar)
        check("i10.line-no-standin", !noEar.contains("stand-in") && !noEar.contains("recognizer"), noEar)
        val ownEar = NovaMicRoad.stateLine(granted = true, earReady = true)
        check("i10.line-own-ear", ownEar.contains("my own ear") && ownEar.contains("Whisper"), ownEar)
        check(
            "i10.ear-whisper-or-none",
            NovaMicRoad.pickEar(true) == NovaMicRoad.Ear.WHISPER &&
                NovaMicRoad.pickEar(false) == NovaMicRoad.Ear.NONE &&
                NovaMicRoad.Ear.values().map { it.name } == listOf("WHISPER", "NONE"),
            NovaMicRoad.Ear.values().map { it.name }
        )
        val act = src(tree, "NovaMainActivity.kt")
        check("i10.resume-ask", act.contains("NovaMicRoad.shouldAsk(") && act.contains("requestPermissions(arrayOf(NovaMicRoad.PERMISSION), 42)"), "the app herself asks, on resume")
        check("i10.ask-flag-store", act.contains("NovaStore.store().put(NovaMicRoad.ASKED_KEY"), "the ask flag is written through the store root inside mutate's no-arg lambda")
        check("i10.send-box-48-equal", act.contains("inputRow.addView(sendBtn, LinearLayout.LayoutParams(NovaUi.dp(this, 48), NovaUi.dp(this, 48)))"), "SEND/STOP's box equals the + button's 48dp (CORRECTION RE-PIN, the Cabinet build, owner ruling 2026-11-24 — 69's 56dp step-up superseded)")
        check("i10.send-glyph-18", act.contains("sendBtn.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 18f)"), "the send glyph grew with the box")
        check("i10.stop-glyph-13", act.contains("13f"), "the stop glyph's grown size stands in refreshComposerActions")
        check("i10.mic-box-48", act.contains("NovaUi.dp(this, 48))"), "the mic's touch target is a real 48dp box")
        // The one road: dictation transcribes through the
        // one stack — and it is the ONLY ear surface left.
        check("i10.dictation-road", act.contains("NovaVoiceStack.transcribe(applicationContext"), "dictation transcribes through NovaVoiceStack")
        // BUILD 93 VOICE-STRIP REWRITE (2026-11-27, vc185
        // freeze): the talk-back call is cut entire, so the
        // call-ear leg that stood here is re-pinned to the
        // call's ABSENCE — NovaTalkBack.kt does not stand,
        // and no second transcribe surface rides beside
        // dictation's (build 93 / the voice strip is the
        // authority for this re-pin).
        check("i10.call-ear-gone", !File(tree, "project/src/com/nova/agent/NovaTalkBack.kt").exists(), "the live call is cut entire in build 93 — no call ear stands")
    }

    // ---------------- item 11: the Snaga registration rule ----------------

    private fun item11SnagaRule(tree: File) {
        val linux = readOrEmpty(File(tree, "project/assets/docs/architecture/linux.md"))
        val snaga = linux.substringAfter("## Her Snaga registry", "")
        check("i11.rule-in-section", snaga.contains("MANDATORY — registration is part of the install"), "the rule stands inside the registry section")
        check("i11.rule-unfinished", snaga.contains("an unregistered tool is an unfinished job"), "an unregistered tool is an unfinished job")
        // No shipped document carries a census of her runtime tools.
        val docsRoot = File(tree, "project/assets/docs")
        val censusNames = listOf("factcheck_rig", "lessons_registry", "memory_scrapper", "model_bench", "skillsmith", "verify_lab")
        val offenders = docsRoot.walkTopDown().filter { it.isFile }.filter { f ->
            val text = readOrEmpty(f)
            censusNames.any { text.contains(it) }
        }.map { it.name }.toList()
        check("i11.no-census", offenders.isEmpty(), offenders)
    }
}
