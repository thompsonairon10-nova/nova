package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * Vc92RenderFixture — host proof for vc92 / v15.5.5 Lane A
 * (rendering), from the owner's screenshots. PROVENANCE
 * (owner, 2026-11-19 00:03 EST): the screenshots were taken
 * on v15.5.2 (vc89), NOT on the vc91 base — so every fix
 * below was first verified against this base, and the pins
 * record the verdict:
 *
 *  Fix 1 — THE DECIDING STEP: LIVE in base. The dispatch
 *  emitted its step with type "model" / icon "brain"
 *  (NovaChat), which slipped past NovaStepsView's
 *  brain-only render exclusion and rendered per turn
 *  wearing the MODEL tag (toolNameFor's brain/model
 *  branch). Fixed at both ends: the emit and its settle
 *  legs are deleted from NovaChat, the render gate now
 *  excludes "model" beside "brain", and the MODEL tag is
 *  deleted from toolNameFor. The one surviving "Deciding"
 *  string in NovaChat — the "Deciding model: …" line — is
 *  proven journal-only below (it sits inside a
 *  NovaJournal.write call; the journal is a store ring,
 *  never a thread-render path).
 *
 *  Fix 2 — THINKING RENDERS WHOLE: LIVE in base, two roots.
 *  (a) Pipeline: NovaSteps.thought() trimmed every streamed
 *  fragment and joined fragments with "\n" — token-streamed
 *  reasoning landed one fragment per line with its spaces
 *  stripped (the photographed collapsed column, stray "/"
 *  fragments standing alone as lines). thought() now
 *  appends verbatim, exactly as the brain legs accumulate
 *  answer text. (b) Layout: the thinking body was added
 *  with the WRAP_CONTENT default inside a column that
 *  carried no layout params — its width was not the thread
 *  width by construction. Both now pin MATCH_PARENT
 *  through the width-spec seams.
 *
 *  Fix 3 — NO "null" THINKING: LIVE as a hole in base — a
 *  literal-"null" reasoning write would land, persist and
 *  fold to a tab (the cleanStepTitle defect family, on the
 *  thinking side). Guarded at the source (thought() never
 *  writes it, snapshotEpisodes never persists it) and at
 *  the render (thinkingWordsFor reads it as no words).
 *
 *  Fix 8 — THE LOGO NEVER COVERS TEXT: LIVE in base. The
 *  floating logo is a root-level overlay; the thread's
 *  ScrollView had clipToPadding = false, so scrolled text
 *  painted through the whole top padding band under the
 *  logo, and chatTopInset()'s sum (image height + 22dp)
 *  ignored the logo's 52dp top margin and its centred
 *  offset inside its 1.5x box — short of the image's
 *  bottom on wide screens even at rest. Fixed: the thread
 *  clips to its padding, and the inset is computed from
 *  the placement's own geometry through the
 *  NovaLayoutState seams. The logo's place and size are
 *  untouched (pinned below). What remains device-provable
 *  is named in LANE-REPORT.md.
 *
 * Usage: Vc92RenderFixture <tempdir> <treeRoot>
 */
object Vc92RenderFixture {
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
        val root = File(args[1])
        fun src(name: String): String =
            File(root, "project/src/com/nova/agent/$name").readText()
        val chat = src("NovaChat.kt")
        val stepsSrc = src("NovaSteps.kt")
        val stepBox = src("NovaStepsView.kt")
        val act = src("NovaMainActivity.kt")

        // ---------- fix 1: the deciding / planner-model step ----------
        check(
            "vc92 fix 1 (RIDER 2 label correction 2026-11-22): the record-machinery gate stepRendersInThread excludes BOTH planner/model spellings - \"model\" and \"brain\" steps never pass the gate (machinery only; Rider 2: nothing renders into the chat)",
            !NovaStepsView.stepRendersInThread("model") &&
                !NovaStepsView.stepRendersInThread("brain")
        )
        check(
            "vc92 fix 1 (RIDER 2 label correction 2026-11-22): real tool steps still pass the record-machinery gate - tool, edit, terminal, search, step, pc",
            NovaStepsView.stepRendersInThread("tool") &&
                NovaStepsView.stepRendersInThread("edit") &&
                NovaStepsView.stepRendersInThread("terminal") &&
                NovaStepsView.stepRendersInThread("search") &&
                NovaStepsView.stepRendersInThread("step") &&
                NovaStepsView.stepRendersInThread("pc")
        )
        check(
            "vc92 fix 1: planner/model steps wear no icon either",
            !NovaStepsView.stepShowsIcon("model", "brain") &&
                !NovaStepsView.stepShowsIcon("brain", "brain") &&
                NovaStepsView.stepShowsIcon("tool", "terminal")
        )
        // The thread census, driven through the same gate
        // episodesView itself applies: a record carrying a
        // deciding step, an answering step, a local-brain
        // step and one real tool step renders ONLY the tool
        // step — no step, no header, no tag for the rest.
        val record = JSONArray()
            .put(JSONObject().put("kind", "step").put("id", "s1").put("type", "model").put("icon", "brain").put("title", "Deciding").put("detail", "Planning this turn"))
            .put(JSONObject().put("kind", "step").put("id", "s2").put("type", "model").put("icon", "brain").put("title", "Answering").put("detail", "Your pick"))
            .put(JSONObject().put("kind", "step").put("id", "s3").put("type", "model").put("icon", "brain").put("title", "Local brain is answering").put("detail", "On this phone"))
            .put(JSONObject().put("kind", "step").put("id", "s4").put("type", "tool").put("icon", "search").put("title", "Searching the web").put("detail", "the query"))
        val renderedTitles = ArrayList<String>()
        val renderedTags = ArrayList<String>()
        for (i in 0 until record.length()) {
            val e = record.optJSONObject(i) ?: continue
            if (e.optString("kind") == "step" && NovaStepsView.stepRendersInThread(e.optString("type"))) {
                renderedTitles.add(e.optString("title"))
                renderedTags.add(NovaStepsView.toolNameFor(e.optString("type"), e.optString("icon")))
            }
        }
        check(
            "vc92 fix 1 (RIDER 2 label correction 2026-11-22): the record-machinery census over a mixed record - the gate admits ONLY the real tool step",
            renderedTitles == listOf("Searching the web")
        )
        check(
            "vc92 fix 1: no rendered step wears the MODEL tag — and toolNameFor has no MODEL output for the brain/model pair itself",
            renderedTags.none { it == "MODEL" } &&
                NovaStepsView.toolNameFor("model", "brain") != "MODEL" &&
                NovaStepsView.toolNameFor("brain", "model") != "MODEL"
        )
        check(
            "vc92 fix 1: the MODEL tag string is deleted from the renderer entire",
            !stepBox.contains("\"MODEL\"")
        )
        check(
            "vc92 fix 1: the deciding emit is deleted from NovaChat at the source — no title literal, no detail literal, no dispatchStep plumbing",
            !chat.contains("\"Deciding\"") && !chat.contains("\"Planning this turn\"") &&
                !chat.contains("dispatchStep")
        )
        // The 3376 string: internal-only, proven — its sole
        // occurrence sits inside a NovaJournal.write call
        // (the journal is a capped store ring read back for
        // status answers; it is never rendered as a thread
        // episode or message).
        val iDecidingModel = chat.indexOf("\"Deciding model:")
        check(
            "vc92 fix 1: the surviving \"Deciding model:\" line is journal-only — it sits inside a NovaJournal.write call, not a step emit or a thread append",
            iDecidingModel > 0 &&
                chat.substring(maxOf(0, iDecidingModel - 300), iDecidingModel).contains("NovaJournal.write(") &&
                !chat.contains("NovaSteps.emit(\n                        \"model\", \"brain\",\n                        \"Deciding model:")
        )

        // ---------- fix 2: thinking renders whole ----------
        // The pipeline seam round-trip: a known reasoning
        // string, fed as the fragments a streaming provider
        // actually sends, must accumulate byte-identical —
        // spaces, the slash, and the embedded newline all
        // preserved, no separator injected, nothing trimmed.
        val fragments = listOf(
            "The user wants", " a calculator", " app — first", " I check",
            " the builder", " on this phone.", "\nThen I write", " the code",
            " / verify", " it lands."
        )
        val known = fragments.joinToString("")
        NovaSteps.beginTurn()
        NovaSteps.beginThinking()
        for (f in fragments) NovaSteps.thought(f)
        var episodeText: String? = null
        val liveEps = NovaSteps.liveEpisodes()
        for (i in 0 until liveEps.length()) {
            val e = liveEps.optJSONObject(i) ?: continue
            if (e.optString("kind") == "thinking") episodeText = e.optString("text")
        }
        check(
            "vc92 fix 2: a known reasoning string round-trips BYTE-IDENTICAL through thought() fed as stream fragments",
            episodeText == known
        )
        check(
            "vc92 fix 2: no fragment-per-line collapse — the accumulated text has exactly the reasoning's own single newline, never one per fragment",
            episodeText != null && episodeText.count { it == '\n' } == 1 &&
                !episodeText.contains("wants\na") && !episodeText.contains("phone.\nThen I write the code\n")
        )
        // A whitespace-only fragment BETWEEN words is part of
        // the stream (the space between two streamed words)
        // and survives verbatim.
        NovaSteps.beginTurn()
        NovaSteps.beginThinking()
        NovaSteps.thought("Hello")
        NovaSteps.thought(" ")
        NovaSteps.thought("world")
        var helloText: String? = null
        val helloEps = NovaSteps.liveEpisodes()
        for (i in 0 until helloEps.length()) {
            val e = helloEps.optJSONObject(i) ?: continue
            if (e.optString("kind") == "thinking") helloText = e.optString("text")
        }
        check(
            "vc92 fix 2: a mid-stream whitespace fragment is preserved — \"Hello\" + \" \" + \"world\" accumulates as \"Hello world\"",
            helloText == "Hello world"
        )
        check(
            "vc92 fix 2: thought() appends verbatim — the old trim-and-newline-join expression is deleted from NovaSteps",
            stepsSrc.contains("th.text += text") && !stepsSrc.contains("text.trim() else")
        )
        // Layout: the width specs are MATCH_PARENT
        // (ViewGroup.LayoutParams.MATCH_PARENT == -1), and
        // the views are built with them.
        check(
            "vc92 fix 2: the thinking body and the episodes column take the FULL thread width — both width specs are MATCH_PARENT",
            NovaStepsView.thinkingBodyWidthSpec() == -1 &&
                NovaStepsView.episodesColumnWidthSpec() == -1
        )
        check(
            "vc92 fix 2: the views are built at that width — the column carries its MATCH_PARENT params and the body is added with the width spec, single-line off so it wraps",
            stepBox.contains("col.layoutParams = LinearLayout.LayoutParams(") &&
                stepBox.contains("episodesColumnWidthSpec(), LinearLayout.LayoutParams.WRAP_CONTENT") &&
                stepBox.contains("thinkingBodyWidthSpec(), LinearLayout.LayoutParams.WRAP_CONTENT") &&
                stepBox.contains("body.setSingleLine(false)")
        )
        check(
            "vc92 fix 2: a long reasoning renders as wrapped multi-word lines — the typewriter seam hands the renderer the whole continuous text (full text at full reveal, literal prefixes on the way)",
            NovaSteps.thinkingRevealPrefix(known, NovaSteps.thinkingRevealDurationMs(known)) == known &&
                known.split("\n").all { line -> line.split(" ").size >= 3 }
        )

        // ---------- fix 3: no "null" thinking ----------
        check(
            "vc92 fix 3: thinkingTextCounts — null, blank and the literal \"null\" carry no reasoning; real words do",
            !NovaSteps.thinkingTextCounts(null) &&
                !NovaSteps.thinkingTextCounts("") &&
                !NovaSteps.thinkingTextCounts("   ") &&
                !NovaSteps.thinkingTextCounts("null") &&
                !NovaSteps.thinkingTextCounts(" null ") &&
                NovaSteps.thinkingTextCounts("weighing the options")
        )
        NovaSteps.beginTurn()
        NovaSteps.thought("null")
        check(
            "vc92 fix 3: a null-reasoning write creates NO episode at all",
            NovaSteps.liveEpisodes().length() == 0
        )
        NovaSteps.beginTurn()
        NovaSteps.beginThinking()
        NovaSteps.thought("null")
        NovaSteps.thought("")
        NovaSteps.thought("   ")
        NovaSteps.foldThinking()
        val nullRecord = NovaSteps.snapshotEpisodes()
        check(
            "vc92 fix 3: a null-reasoning turn persists ZERO thinking episodes — no tab can fold out of it",
            nullRecord.length() == 0
        )
        // The answer is unaffected: the same turn's real step
        // still emits, settles and snapshots exactly as
        // before.
        NovaSteps.beginTurn()
        NovaSteps.beginThinking()
        NovaSteps.thought("null")
        val realStep = NovaSteps.emit("tool", "search", "Searching the web", "the query")
        realStep.done()
        val mixedRecord = NovaSteps.snapshotEpisodes()
        var mixedThinking = 0
        var mixedSteps = 0
        for (i in 0 until mixedRecord.length()) {
            val e = mixedRecord.optJSONObject(i) ?: continue
            if (e.optString("kind") == "thinking") mixedThinking++
            if (e.optString("kind") == "step") mixedSteps++
        }
        check(
            "vc92 fix 3: the null-reasoning turn's answer path is unaffected — its real step snapshots settled, and no thinking episode rides with it",
            mixedThinking == 0 && mixedSteps == 1 &&
                NovaSteps.snapshotJson().length() == 1
        )
        // Render guard: a persisted record an older build
        // already wrote — text the literal "null", or a JSON
        // null — reads as NO words and renders NONE finished,
        // in either feed.
        val nullLiteralEp = JSONObject().put("kind", "thinking").put("id", "th-null").put("open", false).put("text", "null")
        val nullJsonEp = JSONObject().put("kind", "thinking").put("id", "th-jsonnull").put("open", false).put("text", JSONObject.NULL)
        val realEp = JSONObject().put("kind", "thinking").put("id", "th-real").put("open", false).put("text", "weighing the options")
        check(
            "vc92 fix 3: the render guard — a \"null\" or JSON-null thinking record has no words and renders NONE (no tab), while a real record still folds to its tab",
            NovaStepsView.thinkingWordsFor(nullLiteralEp) == "" &&
                NovaStepsView.thinkingWordsFor(nullJsonEp) == "" &&
                NovaStepsView.thinkingWordsFor(realEp) == "weighing the options" &&
                NovaStepsView.thinkingRenderState(nullLiteralEp, live = true, expandedKeys = emptySet()) == "NONE" &&
                NovaStepsView.thinkingRenderState(nullLiteralEp, live = false, expandedKeys = setOf("th-null")) == "NONE" &&
                NovaStepsView.thinkingRenderState(nullJsonEp, live = false, expandedKeys = emptySet()) == "NONE" &&
                NovaStepsView.thinkingRenderState(realEp, live = false, expandedKeys = emptySet()) == "FOLDED"
        )
        check(
            "vc92 fix 3: the renderer reads thinking words ONLY through the guard — thinkingOpen and the episode render-state both go through thinkingWordsFor",
            stepBox.contains("val words = thinkingWordsFor(e)") &&
                stepBox.contains("thinkingWordsFor(e).isNotEmpty()")
        )

        // ---------- fix 8: the logo never covers text ----------
        check(
            // BUILD 65 RE-PIN (2026-11-23, pre-freeze; parent
            // sign-off — vc131's stale pins): vc131 retires the
            // floating mark entire and deletes its geometry seams
            // (floatingLogoImageBottom, chatTopClearance) with it;
            // her mark sits in the chat top bar in the flow and
            // chatTopInset() is the plain 12dp gap. The leg now
            // guards the removal in the layout core's source; the
            // in-bar truth is pinned by Vc131HeaderFixture.
            "vc92 fix 8 (build-65 form): the floating-logo geometry seams are REMOVED entire (vc131) — no floatingLogoImageBottom, no chatTopClearance in NovaLayoutState",
            !src("NovaLayout.kt").contains("fun floatingLogoImageBottom(") &&
                !src("NovaLayout.kt").contains("fun chatTopClearance(")
        )
        check(
            // BUILD 65 RE-PIN (as above): the clearance seam is
            // gone; what the values composed is now the plain
            // 12dp gap chatTopInset() returns — pinned at the
            // shipped function below.
            "vc92 fix 8 (build-65 form): the clearance is the plain 12dp gap — chatTopInset() is NovaUi.dp(this, 12) and nothing else",
            act.contains("private fun chatTopInset(): Int = NovaUi.dp(this, 12)")
        )
        val iInset = act.indexOf("private fun chatTopInset()")
        val iInsetEnd = if (iInset >= 0) act.indexOf("private fun", iInset + 10) else -1
        val insetRegion = if (iInset >= 0 && iInsetEnd > iInset) act.substring(iInset, iInsetEnd) else ""
        check("vc92 fix 8 (vc94 form): chatTopInset region located", insetRegion.isNotEmpty())
        check(
            // vc93 gate-expectation correction, pre-freeze
            // (2026-11-19, Lane B6, recorded for the fence):
            // Lane B1's A2-6 repair put the header buttons in
            // 48dp hit containers, growing the top bar, and
            // production chatTopInset's headerBottom
            // composition was corrected 48 -> 64dp to keep
            // the vc92 logo clearance exact. Only the
            // header-height component changes here; the vc92
            // clearance GEOMETRY pins above (logo image
            // bottom, clearance values) stand exactly.
            // vc94 gate-expectation correction, pre-freeze
            // (2026-11-19, Defect 1, recorded for the fence):
            // the geometry composition moved from
            // chatTopInset() (list padding) to
            // chatLogoReservePx() (the thread-host reserve) —
            // the owner's Defect-1 order makes the clearance
            // structural, a viewport bound instead of
            // scrollable padding. The same seams compose it
            // (52dp margin, header bottom = inset + 64dp) with
            // a gap of 0; the 12dp breathing gap stays in
            // chatTopInset() as the list's own padding.
            // vc94 gate-expectation correction, pre-freeze
            // (2026-11-19, Order 13, recorded for the fence):
            // the reserve form above was superseded by the
            // owner's correction before freeze — messages
            // flowing underneath the floating logo is the
            // intended behaviour, the thread layout does not
            // change, and the clearance is the shipped list-
            // padding form again: the SAME seams compose
            // chatTopInset (52dp margin, header bottom =
            // inset + 64dp) with the 12dp gap, and no reserve
            // function remains in the activity.
            // BUILD 65 RE-PIN (as above): the composition the
            // vc94 form pinned is deleted with the seams; the
            // merged chatTopInset region is the one-line plain
            // gap, and no thread reserve remains (that half of
            // the old leg stands unchanged).
            "vc92 fix 8 (build-65 form): chatTopInset is the plain 12dp gap in one line — no seam composition, and no thread reserve remains",
            insetRegion.contains("NovaUi.dp(this, 12)") &&
                !insetRegion.contains("floatingLogoImageBottom") &&
                !insetRegion.contains("chatTopClearance") &&
                !act.contains("private fun chatLogoReservePx") &&
                !act.contains("tlp.topMargin = reserve")
        )
        check(
            "vc92 fix 8: the thread clips to its padding — scrolled text can never paint into the cleared band under the logo",
            // Build 54 freeze re-pin P-5 (parent sign-off
            // 2026-11-23, FENCE-RECORD): location only — the
            // clip assignment now lives on the standing
            // RecyclerView in ensureChatRecycler.
            act.contains("recycler.clipToPadding = true") &&
                !act.contains("recycler.clipToPadding = false")
        )
        check(
            // vc93 gate-expectation correction, pre-freeze
            // (2026-11-19, Lane B6): the width formula now
            // lives in the floatingLogoWidthPx() seam (fix
            // 8's own geometry reads it from there); the
            // settled place/size truth is unchanged and the
            // formula is pinned at the seam.
            // vc94 gate-expectation correction, pre-freeze
            // (2026-11-19, Defect 1, recorded for the fence):
            // the owner's Defect-1 order changes the settled
            // size itself — the box is the mark (no 1.5x
            // glowSize square; the halo it sized was deleted
            // in vc90) and the width is the small size of
            // record at the same seam. Place is unchanged:
            // root-level, top-centre, 52dp top margin.
            // nova-underlogo gate-expectation correction,
            // pre-freeze (2026-11-21, recorded for the fence):
            // the width term follows the size of record's
            // change to 56dp under the owner's STEPS + HEADER
            // DISPLAY law (2026-11-21 18:50 EST); the place
            // pins stand unchanged.
            // BUILD 65 RE-PIN (2026-11-23, pre-freeze; parent
            // sign-off — vc131's stale pins): the floating
            // placement is deleted entire with the mark's move
            // into the bar. The leg now pins the merged form:
            // the mark is built as an in-bar ImageView at 52dp,
            // and none of the floating placement survives.
            "vc92 fix 8 (build-65 form): the mark stands in the chat top bar at 52dp — no root-level floating placement survives",
            act.contains("val headerMark = android.widget.ImageView(this)") &&
                !act.contains("root.addView(logoBox, logoBoxLp)") &&
                !act.contains("logoBoxLp") &&
                !act.contains("fun floatingLogoWidthPx(): Int =")
        )

        NovaSteps.beginTurn()
        if (failures > 0) {
            println("VC92 RENDER FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC92 RENDER FIXTURE: ALL PASS")
    }
}
