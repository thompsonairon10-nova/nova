package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject

/**
 * StepsFixture — host proof for the episode model and the PC
 * step-frame boundary translation (panel Blockers, re-roll):
 *  - a protocol-of-record frame {step, text, kind:start} opens
 *    a running step with the step name as its title;
 *  - a bare {kind:done} frame settles that running step;
 *  - a {kind:failed} frame settles it as failed;
 *  - a rich frame keeps label/path/adds/dels/site/sites;
 *  - vc75 (owner orders 2026-11-18): thinking WITH text reaches
 *    the persisted episode record (snapshotEpisodes) in order,
 *    settled (open=false in the JSON, full text); text-less
 *    thinking is excluded and snapshotJson stays steps-only;
 *  - the live files tally counts edited steps.
 */
object StepsFixture {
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
        // --- spec-shaped frames ---
        NovaSteps.beginTurn()
        val open = NovaSteps.emitRemote(
            JSONObject()
                .put("type", "step").put("job", "j1")
                .put("step", "Reading Nova.ps1")
                .put("text", "C:\\Users\\Watson\\NovaCLI\\Nova.ps1")
                .put("kind", "start").put("ts", 1700000000000L)
        )
        check("spec frame opens a running step", open.state == "running")
        check("spec frame title is the step name", open.title == "Reading Nova.ps1")
        check("spec frame detail is the text", open.detail.contains("Nova.ps1"))
        check("spec frame origin is pc", open.origin == "pc")

        val settled = NovaSteps.emitRemote(
            JSONObject().put("type", "step").put("job", "j1").put("kind", "done")
        )
        check("bare done frame settles the same step", settled === open && open.state == "done")
        check("no extra step was created", NovaSteps.steps().size == 1)

        val open2 = NovaSteps.emitRemote(
            JSONObject().put("type", "step").put("job", "j1").put("step", "Running the build").put("kind", "step")
        )
        NovaSteps.emitRemote(JSONObject().put("type", "step").put("job", "j1").put("kind", "failed"))
        check("failed frame settles as fail", open2.state == "fail")

        // vc58 (D5/D9, panel M1): a queued-notice text riding a
        // STEP-typed frame (not only a task frame) must never
        // become step content — on the create path or the
        // named-step update path. The text is content-filtered
        // at emitRemote's door.
        val noticeText = "Task done - the answer is queued for your phone (via tunnel)."
        val noticeStep = NovaSteps.emitRemote(
            JSONObject().put("type", "step").put("job", "j2").put("step", "Compiling")
                .put("text", noticeText).put("kind", "start")
        )
        check("notice text on a step frame is not step detail", !noticeStep.detail.contains("queued"))
        NovaSteps.emitRemote(
            JSONObject().put("type", "step").put("job", "j2").put("step", "Compiling")
                .put("text", noticeText).put("kind", "step")
        )
        check("notice text on a named-step update is not step detail", !noticeStep.detail.contains("queued"))

        // vc58 (panel): step dedupe keys on the FRAME's identity
        // — a re-sent frame (identical, ts included) collapses
        // into its step; a genuine repeat of the same action
        // (later ts) is its own step and shows.
        val cmdFrame = JSONObject().put("type", "step").put("job", "j3")
            .put("step", "Running terminal").put("text", "ls").put("kind", "start").put("ts", 1700000005000L)
        val firstCmd = NovaSteps.emitRemote(cmdFrame)
        val resentCmd = NovaSteps.emitRemote(cmdFrame)
        check("re-sent identical frame collapses into its step", resentCmd === firstCmd)
        val repeatCmd = NovaSteps.emitRemote(
            JSONObject().put("type", "step").put("job", "j3")
                .put("step", "Running terminal").put("text", "ls").put("kind", "start").put("ts", 1700000009000L)
        )
        check("genuine repeat with a later ts shows as its own step", repeatCmd !== firstCmd)

        // --- rich frames ---
        val rich = NovaSteps.emitRemote(
            JSONObject()
                .put("label", "Searching GitHub").put("detail", "llama.cpp android build")
                .put("site", "github")
                .put("sites", org.json.JSONArray().put("github.com/ggerganov/llama.cpp"))
                .put("state", "done")
        )
        check("rich frame keeps its title", rich.title == "Searching GitHub")
        check("rich frame keeps the site", rich.site == "github")
        check("rich frame keeps sites", rich.sites.size == 1)
        check("rich frame state settles", rich.state == "done")
        val richJson = rich.toJson()
        check("site survives serialization", richJson.optString("site") == "github")

        val edit = NovaSteps.emitRemote(
            JSONObject().put("label", "Editing Nova.ps1").put("path", "C:\\Users\\Watson\\NovaCLI\\Nova.ps1")
                .put("adds", 12).put("dels", 3).put("state", "done")
        )
        check("rich frame keeps the direct path", edit.target.endsWith("Nova.ps1"))
        val (files, adds, dels) = NovaSteps.liveFilesSummary()
        check("live files tally counts the edit", files == 1 && adds == 12 && dels == 3)

        // --- vc75: thinking with text persists, settled ---
        // GATE-EXPECTATION CORRECTION (pre-freeze): the two
        // persisted-record checks below pinned the OLD law
        // (thinking never persisted). Owner orders 2026-11-18
        // (vc75 WORK DISPLAY; folds-and-stays 07:48 EST)
        // supersede it: snapshotEpisodes() includes thinking
        // episodes in order (open=false in the JSON, full
        // text), text-less thinking excluded; snapshotJson()
        // stays steps-only.
        NovaSteps.beginThinking()
        NovaSteps.thought("deciding the next tool")
        val liveKinds = NovaSteps.liveEpisodes()
        var liveHasThinking = false
        var liveThinkingOpen = false
        for (i in 0 until liveKinds.length()) {
            val e = liveKinds.optJSONObject(i) ?: continue
            if (e.optString("kind") == "thinking") {
                liveHasThinking = true
                liveThinkingOpen = e.optBoolean("open", false)
            }
        }
        check("live stream shows the open thinking box", liveHasThinking)
        check("vc75: the live thinking episode is still open before the snapshot", liveThinkingOpen)
        val persisted = NovaSteps.snapshotEpisodes()
        var persistedThinking: JSONObject? = null
        for (i in 0 until persisted.length()) {
            val e = persisted.optJSONObject(i) ?: continue
            if (e.optString("kind") == "thinking") persistedThinking = e
        }
        check("vc75: persisted record now includes the thinking episode (folds and stays)", persistedThinking != null)
        check(
            "vc75: the persisted thinking episode is settled — open=false in the JSON, full text kept",
            persistedThinking?.optBoolean("open", true) == false &&
                persistedThinking?.optString("text") == "deciding the next tool"
        )
        check(
            "vc75: persisted record holds the steps plus the one text-carrying thinking episode",
            persisted.length() == NovaSteps.steps().size + 1
        )
        val stepsOnly = NovaSteps.snapshotJson()
        var stepsOnlyHasThinking = false
        for (i in 0 until stepsOnly.length()) {
            if (stepsOnly.optJSONObject(i)?.optString("kind") == "thinking") stepsOnlyHasThinking = true
        }
        check(
            "vc75: snapshotJson stays steps-only",
            !stepsOnlyHasThinking && stepsOnly.length() == NovaSteps.steps().size
        )

        // --- Update-2: named frames settle/update in place (FREEZE-U1 residual 1) ---
        NovaSteps.beginTurn()
        val named = NovaSteps.emitRemote(
            JSONObject()
                .put("type", "step").put("job", "j2")
                .put("step", "Running the build")
                .put("text", "compiling")
                .put("kind", "start").put("ts", 1700000001000L)
        )
        val upd = NovaSteps.emitRemote(
            JSONObject()
                .put("type", "step").put("job", "j2")
                .put("step", "Running the build")
                .put("text", "linking")
                .put("kind", "step").put("ts", 1700000002000L)
        )
        check("named step frame updates in place", upd === named && named.detail == "linking" && NovaSteps.steps().size == 1)
        val namedDone = NovaSteps.emitRemote(
            JSONObject()
                .put("type", "step").put("job", "j2")
                .put("step", "Running the build")
                .put("kind", "done").put("ts", 1700000003000L)
        )
        check("named done frame settles the named step", namedDone === named && named.state == "done" && NovaSteps.steps().size == 1)

        // --- vc59 (F9): the thinking episode lifecycle at the seam ---
        // The production order (both brain routes, vc59): the
        // turn's brain step emits FIRST, the thinking episode
        // opens at the round's head and stays open across the
        // brain call — an episode opened before an emit is
        // folded by that emit in the same call stack, which is
        // how the shipped local route lost its box before any
        // render could paint it.
        fun openThinkingCount(): Int {
            val eps = NovaSteps.liveEpisodes()
            var n = 0
            for (i in 0 until eps.length()) {
                val e = eps.optJSONObject(i) ?: continue
                if (e.optString("kind") == "thinking" && e.optBoolean("open", false)) n++
            }
            return n
        }
        NovaSteps.beginTurn()
        NovaSteps.emit("brain", "brain", "Answering with fixture", "model")
        NovaSteps.beginThinking()
        check("vc59 F9: exactly one open thinking episode while she thinks", openThinkingCount() == 1)
        val liveNow = NovaSteps.liveEpisodes()
        check(
            "vc59 F9: the open thinking episode sits at the current end of the live stream",
            liveNow.length() > 0 && liveNow.optJSONObject(liveNow.length() - 1)?.optString("kind") == "thinking" &&
                liveNow.optJSONObject(liveNow.length() - 1)?.optBoolean("open", false) == true
        )
        NovaSteps.beginThinking()
        check("vc59 F9: thinking again never stacks a second open box", openThinkingCount() == 1)
        NovaSteps.finishTurn()
        check("vc59 F9: the box is gone the moment the reply lands (turn end folds it)", openThinkingCount() == 0)
        val snapAfterThinking = NovaSteps.snapshotEpisodes()
        var snapHasThinking = false
        for (i in 0 until snapAfterThinking.length()) {
            if (snapAfterThinking.optJSONObject(i)?.optString("kind") == "thinking") snapHasThinking = true
        }
        check("vc59 F9: a thinking turn still persists steps only — no thinking trail", !snapHasThinking && snapAfterThinking.length() == NovaSteps.steps().size)

        // --- vc60 G4: brain rows wear no icon; no star fallback ---
        check("vc60 G4: brain step shows no icon", !NovaStepsView.stepShowsIcon("brain", "brain"))
        check("vc60 G4: brain step shows no icon whatever icon it carries", !NovaStepsView.stepShowsIcon("brain", "spark"))
        check(
            "vc60 G4: tool/pc/search/step rows keep their icons",
            NovaStepsView.stepShowsIcon("tool", "terminal") && NovaStepsView.stepShowsIcon("pc", "pc") &&
                NovaStepsView.stepShowsIcon("search", "search") && NovaStepsView.stepShowsIcon("step", "monitor")
        )
        check("vc60 G4: unmapped glyph is empty — no star can fall back in", NovaUi.iconGlyph("definitely-unmapped") == "")
        check("vc60 G4: mapped glyphs unchanged (brain keeps its thinking-header glyph)", NovaUi.iconGlyph("brain") == "🧠" && NovaUi.iconGlyph("terminal") == "⌨")

        // --- vc60 G9: first-content fold, PC limit, no-thinking turns, one phase definition ---
        // (a) first-content fold: the sink's foldThinking() at the
        // first visible delta closes the episode; steps unaffected.
        NovaSteps.beginTurn()
        NovaSteps.emit("brain", "brain", "Answering with fixture", "model")
        NovaSteps.beginThinking()
        check("vc60 G9: isThinkingPhase true while the episode is open", NovaSteps.isThinkingPhase() && openThinkingCount() == 1)
        val stepsBeforeFold = NovaSteps.steps().size
        NovaSteps.foldThinking()
        check("vc60 G9: first-content fold closes the episode", !NovaSteps.isThinkingPhase() && openThinkingCount() == 0)
        check("vc60 G9: the fold leaves the steps unaffected", NovaSteps.steps().size == stepsBeforeFold && stepsBeforeFold == 1)
        // Phase callback fires on actual transitions only.
        var phaseFires = 0
        NovaSteps.onThinkingPhaseChanged = { phaseFires++ }
        NovaSteps.beginThinking()
        check("vc60 G9: phase callback fires on open (transition)", phaseFires == 1 && NovaSteps.isThinkingPhase())
        NovaSteps.beginThinking()
        check("vc60 G9: re-opening over an open episode is no new transition", phaseFires == 1 && NovaSteps.isThinkingPhase())
        NovaSteps.finishTurn()
        check("vc60 G9: phase callback fires on finishTurn fold", phaseFires == 2 && !NovaSteps.isThinkingPhase())
        NovaSteps.foldThinking()
        check("vc60 G9: folding an already-folded episode fires nothing", phaseFires == 2)
        NovaSteps.onThinkingPhaseChanged = null
        // (b) PC limit: emitRemote creates NO thinking episode.
        NovaSteps.beginTurn()
        NovaSteps.emitRemote(JSONObject().put("type", "step").put("job", "j9").put("step", "Working").put("kind", "start"))
        check("vc60 G9: PC route creates no thinking episode", !NovaSteps.isThinkingPhase() && openThinkingCount() == 0 && NovaSteps.steps().size == 1)
        // (c) no-thinking turn: a step emit alone stays boxless throughout.
        NovaSteps.beginTurn()
        check("vc60 G9: a fresh turn is not a thinking phase", !NovaSteps.isThinkingPhase() && openThinkingCount() == 0)
        NovaSteps.emit("tool", "terminal", "Running a tool", "ls")
        check("vc60 G9: a step-only turn stays at open count 0", !NovaSteps.isThinkingPhase() && openThinkingCount() == 0)

        // --- vc60 G16: alignment with the frozen vc54 reference package ---
        // (a) Every step wears its tool's icon: steps emitted with
        // the catch-all icon "generic" (voice notes, option picks)
        // still resolve to a real line icon — the mic for a voice
        // note, a tap for an option pick, the wrench otherwise —
        // while a mapped icon wins over the type, and a genuinely
        // unmapped non-generic name still falls through to null
        // (the renderer's emoji-glyph fallback is untouched).
        check("vc60 G16: a voice-note step (generic icon) wears the mic", NovaStepsView.stepIconResFor("voicenote", "generic") == "ic_line_mic")
        check("vc60 G16: an option-pick step (generic icon) wears the tap", NovaStepsView.stepIconResFor("option", "generic") == "ic_step_tap")
        check("vc60 G16: any other generic step still wears an icon", NovaStepsView.stepIconResFor("mystery", "generic") == "ic_step_wrench")
        check("vc60 G16: a mapped icon wins over its type", NovaStepsView.stepIconResFor("tool", "terminal") == "ic_step_terminal")
        check("vc60 G16: a mapped type rescues an unmapped icon", NovaStepsView.stepIconResFor("search", "definitely-unmapped") == "ic_step_search")
        check("vc60 G16: an unmapped non-generic step keeps the glyph fallback (null res)", NovaStepsView.stepIconResFor("mystery", "definitely-unmapped") == null)
        check("vc60 G16: the G4 brain gate still wins over the icon lookup", !NovaStepsView.stepShowsIcon("brain", "generic"))
        // (b) A tool landing folds the open thinking episode —
        // through emit AND emitTool, not only through an explicit
        // foldThinking() (the reference model's own fold points).
        NovaSteps.beginTurn()
        NovaSteps.beginThinking()
        val foldedByEmit = NovaSteps.emit("tool", "terminal", "First tool", "ls")
        check("vc60 G16: emit folds the open thinking episode", !NovaSteps.isThinkingPhase() && openThinkingCount() == 0 && NovaSteps.steps().contains(foldedByEmit))
        NovaSteps.beginThinking()
        NovaSteps.emitTool("pc", "monitor", "PC tool", target = "C:\\work\\a.txt", origin = "pc")
        check("vc60 G16: emitTool folds the open thinking episode", !NovaSteps.isThinkingPhase() && openThinkingCount() == 0)
        // (c) Steps stay in the order the work actually happened,
        // in the step list and in the live episode stream alike.
        check(
            "vc60 G16: steps keep actual work order",
            NovaSteps.steps().map { it.title } == listOf("First tool", "PC tool")
        )
        val liveOrder = NovaSteps.liveEpisodes()
        val liveTitles = mutableListOf<String>()
        for (i in 0 until liveOrder.length()) {
            val e = liveOrder.optJSONObject(i) ?: continue
            if (e.optString("kind") == "step") liveTitles.add(e.optString("title"))
        }
        check("vc60 G16: the live episode stream keeps actual work order", liveTitles == listOf("First tool", "PC tool"))
        check("vc60 G16: a PC step keeps its direct full path", NovaSteps.steps()[1].target == "C:\\work\\a.txt" && NovaSteps.steps()[1].origin == "pc")
        // (d) Documents, sites and terminal lines a step collects
        // survive into its persisted JSON (the row and the detail
        // sheet both read these arrays).
        val readStep = NovaSteps.emitTool("tool", "folder", "Reading", target = "/sdcard/Docs/a.pdf")
        readStep.addDoc("a.pdf")
        readStep.addSite("example.com/a")
        readStep.termLine("page 1 ok")
        val readJson = readStep.toJson()
        check("vc60 G16: named documents survive serialization", readJson.optJSONArray("docs")?.optString(0) == "a.pdf")
        check("vc60 G16: opened sites survive serialization", readJson.optJSONArray("sites")?.optString(0) == "example.com/a")
        check("vc60 G16: terminal lines survive serialization", readJson.optJSONArray("termLines")?.optString(0) == "page 1 ok")
        // (e) The live files-changed tally counts LOCAL edit steps
        // too, from the first edit, summing across steps (a step
        // carrying only dels still counts as a changed file).
        NovaSteps.beginTurn()
        check("vc60 G16: a fresh turn tallies no changed files", NovaSteps.liveFilesSummary() == Triple(0, 0, 0))
        val editOne = NovaSteps.emitTool("tool", "code", "Editing one", target = "/x/One.kt")
        editOne.adds = 5
        editOne.dels = 2
        check("vc60 G16: the tally counts from the first edit", NovaSteps.liveFilesSummary() == Triple(1, 5, 2))
        val editTwo = NovaSteps.emitTool("tool", "code", "Editing two", target = "/x/Two.kt")
        editTwo.dels = 3
        check("vc60 G16: the tally sums across edit steps (dels-only counts)", NovaSteps.liveFilesSummary() == Triple(2, 5, 5))
        // (f) Plain chat with no action produces no steps and
        // persists none.
        NovaSteps.beginTurn()
        check("vc60 G16: a no-action turn has no steps", NovaSteps.steps().isEmpty() && NovaSteps.snapshotEpisodes().length() == 0)

        // --- vc62 J4: PC-route step loss paths (RC-S1/S2/S3) ---
        // Clean slate: a full freeze consumes every piece of
        // remote bookkeeping the sections above accumulated.
        NovaSteps.freezeRemote()
        NovaSteps.beginTurn()
        // (S1) The latch race at the model level: wire steps
        // emitted while the busy-gated latch was never set must
        // still freeze onto their result — ownership is content
        // (remoteTouched + the wire id set), not the latch.
        NovaSteps.remoteActive = false
        NovaSteps.emitRemote(
            JSONObject().put("type", "step").put("job", "j4").put("step", "Race step one").put("kind", "start").put("ts", 1700000100000L)
        )
        NovaSteps.emitRemote(
            JSONObject().put("type", "step").put("job", "j4").put("step", "Race step two").put("kind", "start").put("ts", 1700000101000L)
        )
        check("vc62 J4 RC-S1: wire frames mark remoteTouched even with the latch unset", NovaSteps.remoteTouched)
        check("vc62 J4 RC-S1: step frames are counted for the per-job journal record", NovaSteps.remoteFramesReceived == 2)
        check(
            "vc62 J4 RC-S1: the freeze predicate fires on content + touch with the latch unset (the race case)",
            NovaSteps.shouldFreezeRemote(NovaSteps.hasRemoteSteps(), NovaSteps.remoteActive, NovaSteps.remoteTouched) && !NovaSteps.remoteActive
        )
        check("vc62 J4 RC-S1: content alone does not freeze — a dispatch step with no wire behind it is not remote content", !NovaSteps.shouldFreezeRemote(true, false, false))
        check("vc62 J4 RC-S1: a latch alone does not freeze a frame-less job", !NovaSteps.shouldFreezeRemote(false, true, true))
        val raceFrozen = NovaSteps.collectRemoteForResult()
        val raceTitles = mutableListOf<String>()
        for (i in 0 until raceFrozen.length()) raceTitles.add(raceFrozen.optJSONObject(i)?.optString("title") ?: "")
        check("vc62 J4 RC-S1: the drain attaches both raced steps, in order", raceTitles == listOf("Race step one", "Race step two"))
        check("vc62 J4 RC-S1: the drain leaves no wire steps live and clears the touch", !NovaSteps.hasRemoteSteps() && !NovaSteps.remoteTouched && NovaSteps.steps().isEmpty())
        // (S1b) A phone turn's own dispatch step (origin "pc",
        // emitted locally) is NOT wire-owned: the drain must
        // never steal it from its turn's snapshot.
        NovaSteps.beginTurn()
        val dispatchStep = NovaSteps.emitTool("pc", "monitor", "Sending work to your PC", origin = "pc")
        dispatchStep.done("Sent to your PC")
        check("vc62 J4 RC-S1: a phone dispatch step is not wire-owned remote content", !NovaSteps.hasRemoteSteps())
        check("vc62 J4 RC-S1: the drain never steals a phone turn's dispatch step", NovaSteps.collectRemoteForResult().length() == 0 && NovaSteps.steps().size == 1)
        NovaSteps.beginTurn()
        // (S2) beginTurn protection: an in-flight PC stream's
        // steps are snapshotted into the protected stash, never
        // silently discarded, and attach exactly once.
        NovaSteps.emitRemote(
            JSONObject().put("type", "step").put("job", "j4").put("step", "Protected PC step").put("kind", "start").put("ts", 1700000200000L)
        )
        NovaSteps.beginTurn()
        check("vc62 J4 RC-S2: beginTurn clears the live list", NovaSteps.steps().isEmpty())
        check("vc62 J4 RC-S2: the in-flight PC step was protected, not dropped", NovaSteps.hasProtectedRemoteSteps() && NovaSteps.hasRemoteSteps())
        val prot = NovaSteps.takeProtectedRemoteSnapshot()
        check(
            "vc62 J4 RC-S2: the protected snapshot holds the step exactly once",
            prot != null && prot.length() == 1 && prot.optJSONObject(0)?.optString("title") == "Protected PC step"
        )
        check("vc62 J4 RC-S2: the stash is consumed by the take (exactly once)", NovaSteps.takeProtectedRemoteSnapshot() == null && !NovaSteps.hasRemoteSteps())
        // (S2b) When no note takes the stash first, the result
        // drain collects it — ahead of steps that arrived after
        // the intervening turn, in the order the work happened.
        NovaSteps.emitRemote(
            JSONObject().put("type", "step").put("job", "j4").put("step", "Stashed PC step").put("kind", "start").put("ts", 1700000300000L)
        )
        NovaSteps.beginTurn()
        NovaSteps.emitRemote(
            JSONObject().put("type", "step").put("job", "j4").put("step", "Post-turn PC step").put("kind", "start").put("ts", 1700000301000L)
        )
        val mergedFrozen = NovaSteps.collectRemoteForResult()
        val mergedTitles = mutableListOf<String>()
        for (i in 0 until mergedFrozen.length()) mergedTitles.add(mergedFrozen.optJSONObject(i)?.optString("title") ?: "")
        check("vc62 J4 RC-S2: the result drain merges the stash ahead of later live steps", mergedTitles == listOf("Stashed PC step", "Post-turn PC step"))
        // (S3) Result-bundled steps: a payload carrying steps
        // with no prior frames yields those steps in the frozen
        // record, through the emitRemote-equivalent seam; a
        // bundled thinking entry creates NO episode (G9).
        NovaSteps.freezeRemote()
        NovaSteps.beginTurn()
        val bundle = JSONArray()
            .put(
                JSONObject().put("kind", "step").put("type", "tool").put("icon", "terminal")
                    .put("title", "Bundled build step").put("detail", "compiled from the result payload")
                    .put("state", "done").put("target", "C:\\work\\build.log").put("ts", 1700000400000L)
            )
            .put(JSONObject().put("kind", "thinking").put("text", "must never ingest"))
        val ingested = NovaSteps.ingestResultSteps(bundle)
        check("vc62 J4 RC-S3: the result bundle ingests its step (thinking entries skipped — G9)", ingested == 1)
        check("vc62 J4 RC-S3: bundled steps become wire-owned content", NovaSteps.hasRemoteSteps() && NovaSteps.remoteTouched)
        val bundleFrozen = NovaSteps.collectRemoteForResult()
        check(
            "vc62 J4 RC-S3: the frozen record holds the bundled step, settled, with its PC path",
            bundleFrozen.length() == 1 && bundleFrozen.optJSONObject(0)?.optString("title") == "Bundled build step" &&
                bundleFrozen.optJSONObject(0)?.optString("state") == "done" &&
                bundleFrozen.optJSONObject(0)?.optString("target") == "C:\\work\\build.log"
        )
        check("vc62 J4 RC-S3: no thinking episode was created by the bundle", openThinkingCount() == 0 && !NovaSteps.isThinkingPhase())

        // --- vc62 PANEL-FIX (func R3): streamed-running +
        // bundled-settled overlap collapses to ONE row ---
        // The streamed copy is running with no detail yet and
        // its own ts; the bundled copy of the SAME step is
        // settled, detail filled, with a different ts. Neither
        // state, detail nor ts may mint a second row: the
        // settled copy wins on the running step in place.
        NovaSteps.freezeRemote()
        NovaSteps.beginTurn()
        NovaSteps.emitRemote(
            JSONObject().put("type", "step").put("job", "j5").put("step", "Overlap build step")
                .put("path", "C:\\work\\overlap.log").put("kind", "start").put("ts", 1700000500000L)
        )
        check("vc62 PANEL-FIX R3: the streamed copy opens one running row", NovaSteps.steps().size == 1 && NovaSteps.steps()[0].state == "running")
        val overlapBundle = JSONArray()
            .put(
                JSONObject().put("kind", "step").put("type", "tool").put("icon", "terminal")
                    .put("title", "Overlap build step").put("detail", "compiled ok")
                    .put("state", "done").put("target", "C:\\work\\overlap.log").put("ts", 1700000509000L)
            )
        val overlapIngested = NovaSteps.ingestResultSteps(overlapBundle)
        check("vc62 PANEL-FIX R3: the bundled settled copy is ingested", overlapIngested == 1)
        check("vc62 PANEL-FIX R3: streamed + bundled copies collapse to one row (no running ghost)", NovaSteps.steps().size == 1)
        check(
            "vc62 PANEL-FIX R3: the settled state and its filled detail win on that row",
            NovaSteps.steps()[0].state == "done" && NovaSteps.steps()[0].detail == "compiled ok"
        )
        val overlapFrozen = NovaSteps.collectRemoteForResult()
        check(
            "vc62 PANEL-FIX R3: the frozen record holds the single settled row",
            overlapFrozen.length() == 1 && overlapFrozen.optJSONObject(0)?.optString("state") == "done"
        )

        // --- vc62 PANEL-FIX (func R2): local completions take
        // a NON-DRAINING snapshot — wire steps stay for their
        // result drain ---
        NovaSteps.freezeRemote()
        NovaSteps.beginTurn()
        NovaSteps.emitRemote(
            JSONObject().put("type", "step").put("job", "j6").put("step", "Wire step stays").put("kind", "start").put("ts", 1700000600000L)
        )
        NovaSteps.emit("tool", "terminal", "Local door step", "ls")
        val localSnap = NovaSteps.takeLocalSnapshot()
        check(
            "vc62 PANEL-FIX R2: the local snapshot holds only the local step",
            localSnap != null && localSnap.length() == 1 && localSnap.optJSONObject(0)?.optString("title") == "Local door step"
        )
        check(
            "vc62 PANEL-FIX R2: the wire step stays live and wire-owned after the local snapshot",
            NovaSteps.steps().size == 1 && NovaSteps.steps()[0].title == "Wire step stays" && NovaSteps.hasRemoteSteps() && NovaSteps.remoteTouched
        )
        val wireAfterLocal = NovaSteps.collectRemoteForResult()
        check(
            "vc62 PANEL-FIX R2: the result drain still collects the wire step afterwards",
            wireAfterLocal.length() == 1 && wireAfterLocal.optJSONObject(0)?.optString("title") == "Wire step stays" && NovaSteps.steps().isEmpty()
        )
        NovaSteps.emitRemote(
            JSONObject().put("type", "step").put("job", "j6").put("step", "Wire only step").put("kind", "start").put("ts", 1700000601000L)
        )
        check(
            "vc62 PANEL-FIX R2: a wire-only live list yields a null local snapshot and keeps the wire step",
            NovaSteps.takeLocalSnapshot() == null && NovaSteps.steps().size == 1 && NovaSteps.hasRemoteSteps()
        )
        NovaSteps.collectRemoteForResult()

        // vc73 Amendment 12 (W6 §5/§7): the panel-classification
        // truth table, the workTurn record sections and the
        // NovaWorkStrip helper sections are EXCISED with their
        // subjects — NovaSteps.isPanelClassified and NovaWorkPanel
        // died with the work panel (Amendment 9), the workTurn sink
        // was removed by this sweep (nothing read the record), and
        // NovaWorkStrip was deleted with the panel. The live step
        // machinery above (incl. the wire-step R2 legs) is unchanged.
        NovaSteps.beginTurn()

        if (failures > 0) {
            println("STEPS FIXTURES: $failures FAILURE(S)")
            kotlin.system.exitProcess(1)
        }
        println("STEPS FIXTURES: ALL PASS")
    }
}
