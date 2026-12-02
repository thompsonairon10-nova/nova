package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * Vc91StepsLawFixture — host proof for vc91 / v15.5.4, the
 * steps + thinking form of record (owner LAW 2026-11-18
 * 22:23 EST, "This is law exact way" — spec in
 * ~/workspace/nova-vc93/STEERING.md, look of record in
 * thinking-and-steps-preview.html).
 *
 * The old renderer object is deleted root-and-branch and
 * replaced by NovaStepsView; every pin below reads the NEW
 * object's pure seams (the same functions the renderer
 * itself calls) plus the NovaSteps model:
 *  - the steps dropdown header text is exactly "Working"
 *    in every state (HEADER_TEXT) — SUPERSEDED by the
 *    vc105 amendment (owner, 2026-11-19 19:00–19:10 EST,
 *    final word "That's it"): the header now NAMES the
 *    deed (NovaSteps.headerPhraseFor; G1 below). The
 *    vc91 pins that do not touch the header stand as
 *    written;
 *  - every tool she uses gets its own step carrying the
 *    tool's NAME (toolNameFor — the seven preview names,
 *    and a non-empty name for every other icon/type the
 *    old icon table knows) and a TELL line in her voice
 *    (Step.tell, persisted through toJson, read back
 *    through stepTell);
 *  - dependency installs render inside the terminal step
 *    as progress bars (depBarFor): downloading N% reads N,
 *    queued reads 0, a size-only or finished line reads a
 *    full bar — and no state text ever carries the word
 *    the law bans from the steps surface;
 *  - an edit step's diff renders as editor rows
 *    (editorRows): dual line-number counters from 1, kinds
 *    ctx/add/del, code text without its diff marker;
 *  - the blue status bar is the files-changed bar and the
 *    diff index (filesBarText — "1 file changed +A −D" /
 *    "N files changed +A −D" with the U+2212 minus;
 *    filesSummaryFor over a steps record, agreeing with
 *    the model's live tally);
 *  - file-type badges (fileBadgeFor): kt → K/kotlin,
 *    md → MD/md, apk → APK/apk, unknown → null;
 *  - the thinking tables stand in their vc90 form
 *    (open → BODY/HEADER_ONLY, finished + text → FOLDED,
 *    reopened → BODY, finished no-text → NONE, settled
 *    open → NONE) and the typewriter runs at the FAST
 *    preview pace (10 ms per char: 100 chars == 1000 ms,
 *    prefix monotonic);
 *  - NO-"done" / NO-check census: no seam output on the
 *    steps surface (tool names, tell lines, the files bar,
 *    dep-bar state texts, the header) contains the banned
 *    word or a checkmark glyph;
 *  - the brain exclusion stands: brain steps never render
 *    in the thread and wear no icon.
 *
 * Usage: Vc91StepsLawFixture <tempdir> <treeRoot>
 * (args accepted for battery-shape parity; the pins are
 * pure-seam and need no files.)
 */
object Vc91StepsLawFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    /** The icons the old stepIconRes table knows (plus the
     *  catch-alls and the vc91 tool words). */
    private val KNOWN_ICONS = listOf(
        "folder", "file", "code", "book", "terminal", "shell",
        "keyboard", "typeText", "package", "build", "photo",
        "image", "mail", "download", "upload", "monitor",
        "screen", "search", "web", "clock", "wait", "wrench",
        "tool", "automation", "shield", "gate", "lock", "link",
        "pc", "phone", "tap", "clickText", "swipe", "eye",
        "readScreen", "apps", "openApp", "call", "calendar",
        "location", "pin", "video", "edit", "write", "memory",
        "read", "generic", "brain", "model"
    )

    private val KNOWN_TYPES = listOf(
        "tool", "search", "step", "pc", "brain", "model",
        "download", "edit", "memory", "package", "read",
        "voicenote", "option", "reminder", "mystery"
    )

    @JvmStatic
    fun main(args: Array<String>) {
        // ---------- the header ----------
        // vc105 GATE CORRECTION G1, pre-freeze (sign-off of
        // record: the owner's 2026-11-19 19:00–19:10 EST
        // amendment, final word "That's it", + the vc105
        // charter): the vc91 fixed-word rule ("the header
        // says Working in every state", HEADER_TEXT) is
        // SUPERSEDED — the header names exactly what she is
        // doing, changing with the work. The const is
        // deleted; the pin becomes the headerPhraseFor
        // pins (full chain in Vc105FadeFixture N1). The
        // absence of the deleted const is pinned at the
        // source leg in the Order 6 section below, where
        // the renderer source is already read.
        check(
            "vc105 G1: the header names the current step's doing phrase (running step)",
            NovaSteps.headerPhraseFor(
                listOf(
                    JSONObject().put("kind", "step").put("type", "tool").put("icon", "code")
                        .put("title", "Wrote the app screen").put("state", "running")
                        .put("doing", "Writing the app screen")
                )
            ) == "Writing the app screen"
        )
        check(
            "vc105 G1: at rest the header keeps the last step's phrase (no step running — the last step heads it)",
            NovaSteps.headerPhraseFor(
                listOf(
                    JSONObject().put("kind", "step").put("type", "tool").put("icon", "terminal")
                        .put("title", "Running the builder").put("state", "done")
                        .put("doing", "Running the builder")
                )
            ) == "Running the builder"
        )
        check(
            // RE-PIN (build 67, 2026-11-24; parent sign-off
            // listed in the lane FINAL-REPORT): the leg's last
            // fall is no longer the tool-name — the owner's
            // report of 2026-11-24 00:04 EST retires tool
            // identity from the step line; the header falls to
            // the kind's DOING-WORD ("Working in my Linux").
            "vc105 G1: the header NEVER says \"Working\" — a step whose title fallback would produce it is refused to the doing-word leg (build 67 form)",
            NovaSteps.headerPhraseFor(
                listOf(
                    JSONObject().put("kind", "step").put("type", "tool").put("icon", "terminal")
                        .put("title", "").put("state", "running")
                )
            ) == "Working in my Linux"
        )

        // ---------- every tool, named ----------
        check(
            "vc91 law: a terminal step is named TERMINAL",
            NovaStepsView.toolNameFor("tool", "terminal") == "TERMINAL"
        )
        check(
            "vc91 law: a web search step is named WEB SEARCH",
            NovaStepsView.toolNameFor("search", "search") == "WEB SEARCH"
        )
        check(
            "vc91 law: a document read step is named READ",
            NovaStepsView.toolNameFor("tool", "folder") == "READ"
        )
        check(
            "vc91 law: a download step is named DOWNLOAD",
            NovaStepsView.toolNameFor("download", "download") == "DOWNLOAD"
        )
        check(
            "vc91 law: an edit step is named EDIT",
            NovaStepsView.toolNameFor("tool", "code") == "EDIT"
        )
        check(
            "vc91 law: a memory step is named MEMORY",
            NovaStepsView.toolNameFor("memory", "memory") == "MEMORY"
        )
        check(
            "vc91 law: a package step is named PACKAGE",
            NovaStepsView.toolNameFor("tool", "package") == "PACKAGE"
        )
        val sweptNames = mutableSetOf<String>()
        var everyNamed = true
        for (type in KNOWN_TYPES) {
            for (icon in KNOWN_ICONS) {
                val n = NovaStepsView.toolNameFor(type, icon)
                if (n.isBlank()) everyNamed = false
                sweptNames.add(n)
            }
        }
        check(
            "vc91 law: toolNameFor never returns an empty name — every icon/type the old icon table knows wears a tool name",
            everyNamed
        )
        check(
            "vc91 law: the seven preview tool names all occur across the icon/type sweep",
            sweptNames.containsAll(
                listOf("TERMINAL", "WEB SEARCH", "READ", "DOWNLOAD", "EDIT", "MEMORY", "PACKAGE")
            )
        )

        // ---------- every step tells, and the tell persists ----------
        NovaSteps.beginTurn()
        val tellOne = "I'm making sure the builder is ready on your phone."
        val termStep = NovaSteps.emit(
            "tool", "terminal", "Running the builder", "build calculator --release", tell = tellOne
        )
        check(
            "vc91 law: emit carries the tell onto the step and into its persisted JSON (\"tell\")",
            termStep.tell == tellOne && termStep.toJson().optString("tell") == tellOne
        )
        check(
            "vc91 law: stepTell reads the tell back from the step's record",
            NovaStepsView.stepTell(termStep.toJson()) == tellOne
        )
        val tellTwo = "I'm writing the calculator screen — watch the code change in the editor."
        val editStep = NovaSteps.emitTool(
            "tool", "code", "Wrote the app screen",
            target = "/data/data/com.termux/files/home/calculator/app/Main.kt", tell = tellTwo
        )
        check(
            "vc91 law: emitTool carries the tell the same way (toJson + stepTell round-trip)",
            editStep.toJson().optString("tell") == tellTwo &&
                NovaStepsView.stepTell(editStep.toJson()) == tellTwo
        )
        check(
            "vc91 law: a step record with no tell reads as an empty tell (no invented line)",
            NovaStepsView.stepTell(JSONObject().put("kind", "step").put("title", "Quiet step")) == ""
        )
        val persisted = NovaSteps.snapshotJson()
        var persistedTell = ""
        for (i in 0 until persisted.length()) {
            val o = persisted.optJSONObject(i) ?: continue
            if (o.optString("title") == "Running the builder") persistedTell = NovaStepsView.stepTell(o)
        }
        check(
            "vc91 law: the tell survives the turn snapshot — a settled message keeps its tell lines",
            persistedTell == tellOne
        )
        NovaSteps.beginTurn()

        // ---------- dependency bars inside the terminal step ----------
        val depPct = NovaStepsView.depBarFor("appcompat · downloading 62% · 1.2 MB")
        check(
            "vc91 law: a downloading dep line reads its percent (appcompat at 62%)",
            depPct != null && depPct.name == "appcompat" && depPct.pct == 62
        )
        val depPctBare = NovaStepsView.depBarFor("kotlin-stdlib · downloading 62%")
        check(
            "vc91 law: a downloading dep line with no size segment still reads its percent",
            depPctBare != null && depPctBare.name == "kotlin-stdlib" && depPctBare.pct == 62
        )
        val depQueued = NovaStepsView.depBarFor("material · queued")
        check(
            "vc91 law: a queued dep reads an empty bar (0%) under its name",
            depQueued != null && depQueued.name == "material" && depQueued.pct == 0
        )
        val depSizeOnly = NovaStepsView.depBarFor("kotlin-stdlib · 1.4 MB")
        check(
            "vc91 law: a size-only dep line reads a full bar (100%) — its install has landed",
            depSizeOnly != null && depSizeOnly.name == "kotlin-stdlib" && depSizeOnly.pct == 100
        )
        val depFinished = NovaStepsView.depBarFor("appcompat · done · 1.2 MB")
        check(
            "vc91 law: a finished dep line reads a full bar and its state text never carries the banned word",
            depFinished != null && depFinished.pct == 100 &&
                !depFinished.stateText.contains("done", ignoreCase = true)
        )
        check(
            "vc91 law: plain terminal output is not a dep bar (the command, its exit line, a build log line)",
            NovaStepsView.depBarFor("build calculator --release") == null &&
                NovaStepsView.depBarFor("Exit: 0 — builder is live") == null &&
                NovaStepsView.depBarFor("compiling the app screen") == null
        )

        // ---------- editor rows: the diff, numbered ----------
        val diff = JSONArray()
            .put("  fun onDigit(d: String) {")
            .put("+ display.text = ExpressionParser.appendDigit(display.text.toString(), d)")
            .put("- display.text = display.text.toString() + d")
            .put("  }")
        val rows = NovaStepsView.editorRows(diff)
        check(
            "vc91 law: editorRows numbers a mixed ctx/add/del diff on dual counters from 1 (ctx 1, add 2, del 2, ctx 3)",
            rows.size == 4 &&
                rows[0].num == 1 && rows[1].num == 2 && rows[2].num == 2 && rows[3].num == 3
        )
        check(
            "vc91 law: editorRows kinds follow the diff markers (ctx, add, del, ctx)",
            rows.size == 4 &&
                rows[0].kind == "ctx" && rows[1].kind == "add" &&
                rows[2].kind == "del" && rows[3].kind == "ctx"
        )
        check(
            "vc91 law: editorRows text is the code itself, marker stripped",
            rows.size == 4 &&
                rows[0].text == "fun onDigit(d: String) {" &&
                rows[1].text == "display.text = ExpressionParser.appendDigit(display.text.toString(), d)" &&
                rows[2].text == "display.text = display.text.toString() + d" &&
                rows[3].text == "}"
        )
        check(
            "vc91 law: an empty diff renders no editor rows",
            NovaStepsView.editorRows(JSONArray()).isEmpty()
        )

        // ---------- the blue files bar + diff index summary ----------
        check(
            "vc91 law: the files bar reads singular for one file — \"1 file changed +148 −0\" (U+2212 minus)",
            NovaStepsView.filesBarText(1, 148, 0) == "1 file changed +148 −0"
        )
        check(
            "vc91 law: the files bar reads plural and sums — \"2 files changed +201 −3\"",
            NovaStepsView.filesBarText(2, 201, 3) == "2 files changed +201 −3"
        )
        check(
            "vc91 law: the files bar's minus is U+2212, never an ASCII hyphen",
            NovaStepsView.filesBarText(1, 1, 1).contains('−') &&
                !NovaStepsView.filesBarText(1, 1, 1).contains('-')
        )
        val record = JSONArray()
            .put(JSONObject().put("kind", "step").put("title", "Wrote the app screen").put("adds", 148).put("dels", 0))
            .put(JSONObject().put("kind", "step").put("title", "Wrote the maths engine").put("adds", 53).put("dels", 3))
            .put(JSONObject().put("kind", "step").put("title", "Running the builder"))
            .put(JSONObject().put("kind", "thinking").put("text", "weighing the build"))
        check(
            "vc91 law: filesSummaryFor counts only count-carrying steps and sums their lines (2 files, +201, −3)",
            NovaStepsView.filesSummaryFor(record) == Triple(2, 201, 3)
        )
        val delsOnly = JSONArray()
            .put(JSONObject().put("kind", "step").put("title", "Trimmed a file").put("dels", 4))
        check(
            "vc91 law: a dels-only step still counts as a changed file in the summary",
            NovaStepsView.filesSummaryFor(delsOnly) == Triple(1, 0, 4) &&
                NovaStepsView.filesSummaryFor(JSONArray()) == Triple(0, 0, 0)
        )
        NovaSteps.beginTurn()
        val tallyOne = NovaSteps.emitTool("tool", "code", "Editing one", target = "/x/One.kt", tell = "Editing the first file.")
        tallyOne.adds = 5
        tallyOne.dels = 2
        val tallyTwo = NovaSteps.emitTool("tool", "code", "Editing two", target = "/x/Two.kt", tell = "Editing the second file.")
        tallyTwo.dels = 3
        check(
            "vc91 law: filesSummaryFor over the live snapshot agrees with the model's own tally",
            NovaStepsView.filesSummaryFor(NovaSteps.snapshotJson()) == NovaSteps.liveFilesSummary() &&
                NovaSteps.liveFilesSummary() == Triple(2, 5, 5)
        )
        NovaSteps.beginTurn()

        // ---------- file-type badges ----------
        check(
            "vc91 law: a Kotlin file wears the K badge (kotlin)",
            NovaStepsView.fileBadgeFor("Main.kt") == ("K" to "kotlin")
        )
        check(
            "vc91 law: a markdown file wears the MD badge (md)",
            NovaStepsView.fileBadgeFor("BUILD-NOTES.md") == ("MD" to "md")
        )
        check(
            "vc91 law: an apk wears the APK badge (apk)",
            NovaStepsView.fileBadgeFor("calculator.apk") == ("APK" to "apk")
        )
        check(
            "vc91 law: the badge reads the extension off a full path",
            NovaStepsView.fileBadgeFor("/data/data/com.termux/files/home/calculator/app/ExpressionParser.kt") == ("K" to "kotlin")
        )
        check(
            "vc91 law: an unknown extension — and a name with none — wear no badge (null)",
            NovaStepsView.fileBadgeFor("archive.zzz") == null &&
                NovaStepsView.fileBadgeFor("noext") == null
        )

        // ---------- the thinking tables (vc90 form stands) ----------
        check(
            "vc91 law: thinkingBoxState — open renders BODY with text expanded, HEADER_ONLY shut or wordless",
            NovaStepsView.thinkingBoxState(true, true, true) == "BODY" &&
                NovaStepsView.thinkingBoxState(true, true, false) == "HEADER_ONLY" &&
                NovaStepsView.thinkingBoxState(true, false, true) == "HEADER_ONLY"
        )
        check(
            "vc91 law: thinkingBoxState — finished with text folds to the slim tab (FOLDED), BODY when reopened; finished wordless is NONE",
            NovaStepsView.thinkingBoxState(false, true, false) == "FOLDED" &&
                NovaStepsView.thinkingBoxState(false, true, true) == "BODY" &&
                NovaStepsView.thinkingBoxState(false, false, true) == "NONE" &&
                NovaStepsView.thinkingBoxState(false, false, false) == "NONE"
        )
        check(
            "vc91 law: the live-box gate stands — thinkingEpisodeRenders is live && open",
            NovaStepsView.thinkingEpisodeRenders(live = true, open = true) &&
                !NovaStepsView.thinkingEpisodeRenders(live = true, open = false) &&
                !NovaStepsView.thinkingEpisodeRenders(live = false, open = true) &&
                !NovaStepsView.thinkingEpisodeRenders(live = false, open = false)
        )
        check(
            "vc91 law: thinkingEpisodeExpanded — an open episode defaults expanded and a toggle shuts it; a finished episode's toggle is its reopen state",
            NovaStepsView.thinkingEpisodeExpanded(true, false) &&
                !NovaStepsView.thinkingEpisodeExpanded(true, true) &&
                !NovaStepsView.thinkingEpisodeExpanded(false, false) &&
                NovaStepsView.thinkingEpisodeExpanded(false, true)
        )
        check(
            "vc91 law: thinkingRenderState — open + live is BODY/HEADER_ONLY; finished + text is FOLDED, BODY reopened, in either feed",
            NovaStepsView.thinkingRenderState(live = true, open = true, hasText = true, expanded = true) == "BODY" &&
                NovaStepsView.thinkingRenderState(live = true, open = true, hasText = true, expanded = false) == "HEADER_ONLY" &&
                NovaStepsView.thinkingRenderState(live = true, open = false, hasText = true, expanded = false) == "FOLDED" &&
                NovaStepsView.thinkingRenderState(live = false, open = false, hasText = true, expanded = false) == "FOLDED" &&
                NovaStepsView.thinkingRenderState(live = false, open = false, hasText = true, expanded = true) == "BODY"
        )
        check(
            "vc91 law: thinkingRenderState — finished without text is NONE, and a settled record never shows a live (open) box",
            NovaStepsView.thinkingRenderState(live = true, open = false, hasText = false, expanded = true) == "NONE" &&
                NovaStepsView.thinkingRenderState(live = false, open = true, hasText = true, expanded = true) == "NONE"
        )
        val epOpen = JSONObject().put("kind", "thinking").put("id", "th-91").put("open", true).put("text", "weighing the build")
        val epShut = JSONObject().put("kind", "thinking").put("id", "th-91").put("open", false).put("text", "weighing the build")
        check(
            "vc91 law: thinkingRenderState (episode form) — the toggle set resolves per episode, open and finished alike",
            NovaStepsView.thinkingRenderState(epOpen, live = true, expandedKeys = emptySet()) == "BODY" &&
                NovaStepsView.thinkingRenderState(epOpen, live = true, expandedKeys = setOf("th-91")) == "HEADER_ONLY" &&
                NovaStepsView.thinkingRenderState(epShut, live = true, expandedKeys = emptySet()) == "FOLDED" &&
                NovaStepsView.thinkingRenderState(epShut, live = false, expandedKeys = emptySet()) == "FOLDED" &&
                NovaStepsView.thinkingRenderState(epShut, live = false, expandedKeys = setOf("th-91")) == "BODY"
        )

        // ---------- the typewriter at the fast preview pace ----------
        check(
            "vc91 law: the typewriter pace is the fast preview pace — 10 ms per character",
            NovaSteps.THINKING_TYPEWRITER_CHAR_MS == 10L
        )
        check(
            "vc91 law: 100 characters reveal in exactly 1000 ms",
            NovaSteps.thinkingRevealDurationMs("x".repeat(100)) == 1000L &&
                NovaSteps.thinkingRevealDurationMs("") == 0L
        )
        check(
            "vc91 law: the 6 s cap still binds a long thought at the fast pace",
            NovaSteps.thinkingRevealDurationMs("x".repeat(1_000)) == 6_000L
        )
        val thought = "He wants a calculator app built, so first I check the builder on this phone."
        var monotonic = true
        var literalPrefix = true
        var prev = ""
        var elapsed = 0L
        val dur = NovaSteps.thinkingRevealDurationMs(thought)
        while (elapsed <= dur) {
            val p = NovaSteps.thinkingRevealPrefix(thought, elapsed)
            if (!p.startsWith(prev)) monotonic = false
            if (!thought.startsWith(p)) literalPrefix = false
            prev = p
            elapsed += 37L
        }
        check(
            "vc91 law: the typed prefix is monotonic and always a literal prefix, landing on the full text at the duration",
            monotonic && literalPrefix &&
                NovaSteps.thinkingRevealPrefix(thought, dur) == thought &&
                NovaSteps.thinkingRevealPrefix(thought, 0L) == ""
        )
        check(
            "vc91 law: mid-reveal shows exactly the elapsed share (50 of 100 chars at 500 ms)",
            NovaSteps.thinkingRevealPrefix("x".repeat(100), 500L).length == 50
        )

        // ---------- the standing seams: titles, icons, thread gate ----------
        check(
            "vc91 law: stepDisplayTitle stands — a persisted \"null\"/blank title reads \"Working\", real titles pass through",
            NovaStepsView.stepDisplayTitle("null") == "Working" &&
                NovaStepsView.stepDisplayTitle("") == "Working" &&
                NovaStepsView.stepDisplayTitle("Reading Nova.kt") == "Reading Nova.kt"
        )
        check(
            "vc91 law (RIDER 2 label correction 2026-11-22): the brain exclusion stands in the record-machinery gate - stepRendersInThread excludes brain, every other type passes the gate; the machinery stands as her internal record and (Rider 2) never renders into the chat",
            !NovaStepsView.stepRendersInThread("brain") &&
                NovaStepsView.stepRendersInThread("tool") &&
                NovaStepsView.stepRendersInThread("edit") &&
                NovaStepsView.stepRendersInThread("terminal") &&
                NovaStepsView.stepRendersInThread("search") &&
                NovaStepsView.stepRendersInThread("step") &&
                NovaStepsView.stepRendersInThread("pc")
        )
        check(
            "vc91 law: brain steps wear no icon; tool steps keep theirs (the G4 gate stands)",
            !NovaStepsView.stepShowsIcon("brain", "brain") &&
                !NovaStepsView.stepShowsIcon("brain", "generic") &&
                NovaStepsView.stepShowsIcon("tool", "terminal")
        )
        // vc172 FREEZE RE-PIN (2026-11-26, the owner's order
        // of 18:06 EST: "The thinking needs a icon where it
        // shows up top underneath the logo"): the brain cell
        // of this table moved — ("brain","brain") resolves to
        // ic_step_think, the thought mark the pill wears. The
        // thinking-icon lane re-pinned StepsFeed SF8,
        // Episode34 D2c/D2e and Star J3 to the same order;
        // this leg's brain cell is re-pinned here at the
        // freeze, every other cell verbatim. The thread gate
        // stands untouched (the leg above: stepShowsIcon
        // still excludes brain — the mark lives in the pill
        // only), and the star cell still resolves to null.
        check(
            "vc91 law: the icon table stands — generic steps resolve per type, mapped icons win, unmapped non-generic keeps the glyph fallback, no star anywhere",
            NovaStepsView.stepIconResFor("voicenote", "generic") == "ic_line_mic" &&
                NovaStepsView.stepIconResFor("option", "generic") == "ic_step_tap" &&
                NovaStepsView.stepIconResFor("mystery", "generic") == "ic_step_wrench" &&
                NovaStepsView.stepIconResFor("tool", "terminal") == "ic_step_terminal" &&
                NovaStepsView.stepIconResFor("search", "definitely-unmapped") == "ic_step_search" &&
                NovaStepsView.stepIconResFor("mystery", "definitely-unmapped") == null &&
                NovaStepsView.stepIconResFor("brain", "brain") == "ic_step_think" &&
                NovaStepsView.stepIconResFor("step", "spark") == null
        )

        // ---------- the banned-word / checkmark census ----------
        // vc105 GATE CORRECTION G2, pre-freeze (sign-off as
        // at G1): the census's header leg added the deleted
        // HEADER_TEXT const; it now adds headerPhraseFor
        // outputs for representative step sets (running with
        // doing; settled; title-fallback; tool-tag last
        // resort) — the census itself stands, and the doing
        // phrases enter its surface.
        val surfaceOutputs = mutableListOf<String>()
        surfaceOutputs.add(
            NovaSteps.headerPhraseFor(
                listOf(
                    JSONObject().put("kind", "step").put("type", "tool").put("icon", "code")
                        .put("title", "Wrote the app screen").put("state", "running")
                        .put("doing", "Writing the app screen")
                )
            )
        )
        surfaceOutputs.add(
            NovaSteps.headerPhraseFor(
                listOf(
                    JSONObject().put("kind", "step").put("type", "tool").put("icon", "terminal")
                        .put("title", "Running the builder").put("state", "done")
                        .put("doing", "Running the builder")
                )
            )
        )
        surfaceOutputs.add(
            NovaSteps.headerPhraseFor(
                listOf(
                    JSONObject().put("kind", "step").put("type", "tool").put("icon", "folder")
                        .put("title", "Reading the build notes").put("state", "done")
                )
            )
        )
        surfaceOutputs.add(
            NovaSteps.headerPhraseFor(
                listOf(
                    JSONObject().put("kind", "step").put("type", "tool").put("icon", "terminal")
                        .put("title", "").put("state", "running")
                )
            )
        )
        surfaceOutputs.addAll(sweptNames)
        surfaceOutputs.add(NovaStepsView.stepTell(termStep.toJson()))
        surfaceOutputs.add(NovaStepsView.stepTell(editStep.toJson()))
        surfaceOutputs.add(NovaStepsView.filesBarText(1, 148, 0))
        surfaceOutputs.add(NovaStepsView.filesBarText(2, 201, 3))
        for (bar in listOf(depPct, depPctBare, depQueued, depSizeOnly, depFinished)) {
            if (bar != null) surfaceOutputs.add(bar.stateText)
        }
        check(
            "vc91 law: no steps-surface output carries the banned word — tool names, tells, the files bar, dep state texts, the header",
            surfaceOutputs.none { it.contains("done", ignoreCase = true) }
        )
        check(
            "vc91 law: no steps-surface output carries a checkmark glyph (✓ / ✔)",
            surfaceOutputs.none { it.contains("✓") || it.contains("✔") }
        )

        // ---------- vc94 Order 6: no separator lines between step rows ----------
        // Owner, 2026-11-19 07:33 EST: "You see the lines
        // that separate remove the lines so it won't look
        // separated." The renderer is Android-view code, so
        // the proof is at the source seam: stepRowView builds
        // NO divider element (no hairline view under a row),
        // while every step still renders, the header still
        // heads the panel, and the inside pieces (terminal /
        // editor blocks, the files-changed status bar) keep
        // their boxes — the LAW form stands, minus the
        // row-separator hairlines.
        val stepsViewSrc = File(
            args.getOrElse(1) { args.getOrElse(0) { "." } },
            "project/src/com/nova/agent/NovaStepsView.kt"
        ).readText()
        val rowFn = stepsViewSrc.substringAfter("private fun stepRowView").substringBefore("private fun stepBadgeView")
        check(
            "vc94 order 6: the step-row renderer emits no divider/separator element (no divider view constructed or added in stepRowView; the hairline token is gone from the renderer)",
            !rowFn.contains("val divider") && !rowFn.contains("addView(divider") &&
                !stepsViewSrc.contains("t.hairline")
        )
        check(
            // vc105 GATE CORRECTION G3, pre-freeze (sign-off
            // as at G1): the vc94 Order 6 source-shape pin
            // read the row loop's literal vc104 form
            // ("for (s in steps) wrap.addView(stepRowView
            // (act, s))"). The loop stands, but rows now
            // route through the fade seam (RECORD builds
            // bare; GONE is not built; FADING wraps in
            // FadeHost), so the literal string is gone. The
            // pin is re-pinned to the fade-aware shape: the
            // loop over steps, the phase seam consulted,
            // the bare row add standing inside it, and the
            // status bar built from the same episodes (its
            // add now rides the bar/fade legs, so the build
            // call is pinned, not the add call). Its sibling
            // no-divider check above stands VERBATIM.
            //
            // CORRECTION (vc112, pre-freeze): authority —
            // the vc112 charter + the owner's 2026-11-19
            // 23:26 EST folded-at-rest amendment and the
            // vc112 design Q2 / resting-state sections.
            // vc112 deliberately changed the loop shape the
            // vc105 pin greps for: dropdownView now iterates
            // steps.withIndex() and, in LIVE / LIVE_ORPHAN /
            // TRANSITIONAL modes, skips every step except
            // NovaSteps.liveStepIndex's pick, so the bare
            // "for (s in steps)" literal is gone. The
            // property is unchanged and is re-pinned here at
            // equal strength to the vc112 shape: (a) the
            // loop still renders rows through stepRowView
            // under the stepFadePhase seam incl. FadeHost,
            // (b) RECORD still builds every step bare
            // through the same loop (its branch stands
            // before the live gate), (c) the gate consults
            // liveStepIndex only outside RECORD, and (d)
            // the inside pieces (terminal block, editor
            // blocks, status bar) still stand.
            "vc105 G3 (vc94 order 6): every step still renders through the vc112 withIndex row loop (RECORD builds every step bare; LIVE/LIVE_ORPHAN/TRANSITIONAL build only liveStepIndex's pick under the stepFadePhase/FadeHost seam) and the inside pieces keep their boxes (terminal + editor blocks, status bar all stand)",
            stepsViewSrc.contains("for ((idx, s) in steps.withIndex())") &&
                stepsViewSrc.contains("when (NovaSteps.stepFadePhase") &&
                stepsViewSrc.contains("NovaSteps.stepFadePhase") &&
                stepsViewSrc.contains("FadeHost(act, scale)") &&
                stepsViewSrc.contains("wrap.addView(stepRowView(act, s))") &&
                stepsViewSrc.contains("if (mode == \"RECORD\")") &&
                stepsViewSrc.contains("val gateLive = mode == \"LIVE\" || mode == \"LIVE_ORPHAN\" || mode == \"TRANSITIONAL\"") &&
                stepsViewSrc.contains("val liveIdx = if (gateLive) NovaSteps.liveStepIndex(steps, nowMs) else -1") &&
                stepsViewSrc.contains("if (gateLive && idx != liveIdx) continue") &&
                stepsViewSrc.indexOf("if (mode == \"RECORD\")") >= 0 &&
                stepsViewSrc.indexOf("if (mode == \"RECORD\")") <
                    stepsViewSrc.indexOf("if (gateLive && idx != liveIdx) continue") &&
                rowFn.contains("terminalBlockView(act, term)") &&
                rowFn.contains("editorBlockView(act, s)") &&
                stepsViewSrc.contains("statusBarView(act, episodes, summary.first")
        )
        check(
            "vc105 G1: the deleted HEADER_TEXT const is gone from the renderer (no fixed-word header remains to resurrect)",
            !stepsViewSrc.contains("HEADER_TEXT")
        )

        if (failures > 0) {
            println("VC91 STEPS-LAW FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC91 STEPS-LAW FIXTURE: ALL PASS")
    }
}
