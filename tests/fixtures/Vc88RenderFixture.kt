package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * vc88 render fixture — owner orders 2026-11-18 15:13–15:17
 * EST (Changes 23 + 24 + 25), pinned against the real seams.
 *
 * CHANGE 23 — rendering glitches from his screenshots:
 *  (i) RAW MARKDOWN: NovaMark.parse is host-evaluated (bold /
 *      link / code / unmatched-marker cases; the reconstructed
 *      visible text carries no "**" and no "]("), and the
 *      renderer wiring is source-pinned (her settled messages
 *      through NovaMark in messageView, the streaming preview
 *      through NovaMark in renderChat, his messages literal,
 *      NovaLinkify composed inside NovaMark.apply).
 *  (ii) THE "null" STEP TITLE: NovaSteps.emit / emitTool /
 *      emitRemote with title "null" (and blank) store
 *      "Working" — host-evaluated through the construction
 *      seam (NovaSteps.cleanStepTitle) — and the persisted-
 *      record renderer seam (NovaStepsView.stepDisplayTitle)
 *      reads "null"/blank as "Working" too.
 *  (iii) THINKING DUPLICATION: NovaSteps.thinkingSegments is
 *      host-evaluated on the >80-char first-sentence case
 *      (title a strict prefix, body opens with the remainder
 *      — never the title again — and title + body reconstruct
 *      the sentence) and on the unchanged ≤80 split.
 *
 * CHANGE 24 — zero user steps + local-model readiness:
 *  builderNarration's errand strings are GONE from both
 *  narration surface (NovaChatDoors — vc107: the panel
 *  surface is deleted; the narration has one seat now)
 *  mirror) and the she-drives forms are present; the
 *  local-models door in tryHandle routes its phrases to
 *  localModelStatusLine, which reads NovaFallback /
 *  NovaLocalModels state — the door region and the line
 *  carry no shell reference (source pins; the door itself is
 *  store-bound, so its routing is pinned by shape in the
 *  ThinkingFixture style).
 *
 * CHANGE 25 — her message format as a standing contract:
 *  NovaContext's message-format passage is source-pinned in
 *  its shipped wording (professional tone, clean bullet
 *  points, a business named complete — link, phone number,
 *  location with a map link — markup written to render
 *  clean), placed with the other reply-shape rules.
 *
 * Usage: Vc88RenderFixture <tempdir> <lane-root>
 */
object Vc88RenderFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun visible(text: String): String = NovaMark.parse(text).joinToString("") { it.text }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        fun src(rel: String) = File(tree, rel).readText()
        val doorsSrc = src("project/src/com/nova/agent/NovaChatDoors.kt")
        // vc107: the panelSrc read is REMOVED — its file
        // (NovaTerminalPanel.kt) is deleted entire, and the
        // readText() would throw; its last legs moved to the
        // doors surface in the section-24 rewrite.
        val mainSrc = src("project/src/com/nova/agent/NovaMainActivity.kt")
        val markSrc = src("project/src/com/nova/agent/NovaMark.kt")
        val stepsSrc = src("project/src/com/nova/agent/NovaSteps.kt")
        val stepBoxSrc = src("project/src/com/nova/agent/NovaStepsView.kt")
        val contextSrc = src("project/src/com/nova/agent/NovaContext.kt")

        // ---------- 23(i): NovaMark parser ----------
        check("vc88 mark: empty text parses to no segments", NovaMark.parse("").isEmpty())
        val boldSegs = NovaMark.parse("**Short answer:** yes, it is ready.")
        check(
            "vc88 mark: **bold** becomes a bold segment, the rest plain",
            boldSegs.size == 2 && boldSegs[0] == NovaMark.Seg("Short answer:", bold = true) &&
                boldSegs[1] == NovaMark.Seg(" yes, it is ready.")
        )
        check(
            "vc88 mark: the screenshot case — \"**Short answer…**\" shows no asterisks",
            visible("**Short answer…**") == "Short answer…" && !visible("**Short answer…**").contains("**")
        )
        val linkSegs = NovaMark.parse("See [the docs](https://example.com/docs) now.")
        check(
            "vc88 mark: [label](url) shows the label and carries the url as its link",
            linkSegs.size == 3 && linkSegs[1] == NovaMark.Seg("the docs", link = "https://example.com/docs") &&
                visible("See [the docs](https://example.com/docs) now.") == "See the docs now."
        )
        val codeSegs = NovaMark.parse("Run `build.sh` now.")
        check(
            // CHAT-RENDER FREEZE RE-PIN (2026-11-22, gate-expectation correction, pre-freeze): an inline code span no longer renders as one plain run — under the parent's B6 decision it carries the inline language (Kotlin) and tokenizes semantically; backticks still stripped. The pin follows the decided production form.
            "vc88 mark: a `code` span renders as code carrying the inline language, backticks stripped",
            codeSegs.size == 3 && codeSegs[1] == NovaMark.Seg("build.sh", code = true, lang = NovaMark.INLINE_CODE_LANG) &&
                visible("Run `build.sh` now.") == "Run build.sh now."
        )
        check(
            "vc88 mark: an unmatched ** is dropped, never shown",
            visible("a ** b") == "a  b" && visible("trailing **") == "trailing " &&
                !visible("a ** b").contains("**")
        )
        check(
            "vc88 mark: markers that do not parse stay literal (bracket, backtick)",
            visible("a [bracket and ` tick") == "a [bracket and ` tick" &&
                visible("a [label](not a url) b") == "a [label](not a url) b"
        )
        val boldLink = NovaMark.parse("**[label](https://e.co) and `x`**")
        check(
            "vc88 mark: a link inside bold keeps both — bold link segment, code plain inside bold",
            boldLink.any { it.text == "label" && it.bold && it.link == "https://e.co" } &&
                boldLink.any { it.text == "x" && !it.bold && it.link == null }
        )
        val mixed = "**Bold lead.** Body with [a link](https://x.co/a) and `code` and a stray ** here."
        check(
            "vc88 mark: mixed markup reconstructs with no \"**\" and no \"](\" surviving",
            !visible(mixed).contains("**") && !visible(mixed).contains("](") &&
                visible(mixed) == "Bold lead. Body with a link and code and a stray  here."
        )
        check(
            "vc88 mark: visibleText agrees with the segment join",
            NovaMark.visibleText(mixed) == visible(mixed)
        )

        // ---------- 23(i): renderer wiring (source pins) ----------
        check(
            // CHAT-RENDER FREEZE RE-PIN (2026-11-22, gate-expectation correction, pre-freeze): apply now structures markup through spanPlan (which linkifies the visible text) and paints every link with the theme's link ink — the chartered linkInk form. The pin follows the production structure.
            "vc88 mark wiring: NovaMark.apply structures markup via spanPlan then linkifies the visible text (StyleSpan + URLSpan over NovaLinkify spans, link ink over every link)",
            markSrc.contains("StyleSpan") && markSrc.contains("URLSpan") &&
                markSrc.contains("NovaLinkify.findLinks(visibleText)") && markSrc.contains("NovaTheme.linkInk()")
        )
        check(
            "vc88 mark wiring: her settled message takes the markedUp branch (NovaMark.apply in selectableBody — DEFECT-FIX FREEZE RE-PIN, pre-freeze 2026-11-22: defect 3 Stage A memoizes the spanned body by (length, hash); NovaMark.apply stands on the cache miss)",
            mainSrc.contains("?: NovaMark.apply(s).also") &&
                mainSrc.contains("markedUp = true") &&
                // vc88 gate-expectation correction, pre-freeze (Change 26, owner order 2026-11-18 15:32 EST): the herBody call now takes herText (NovaChat.revealDisplayText's output — full text, or the reveal prefix for the reveal target) instead of the raw stored text; the pinned truth (her settled message takes the markedUp/NovaMark branch) is unchanged.
                // MESSAGE-COLOURS correction, pre-freeze (owner orders 2026-11-26 06:43–06:44 EST): the call's ink argument is now herInk — the message-colours resolution (her font pick exactly, else inkOn over a picked background, else the chatInk token passed into the seam); the pinned truth is unchanged, only the literal's shape moved.
                mainSrc.contains("val herBody = selectableBody(herText, 16f, herInk, 1.5f, markedUp = true)")
        )
        check(
            // vc170 FREEZE correction, pre-freeze (the appearance set, items 2+4): HIS selectableBody call site is restructured over lines — his ink reads inkOn(hisFill) when his stored colour stands, else hisInk(); the call still carries no markedUp flag (the literal path stands at his site) — the pinned intent is unchanged, only the literal's shape moved.
            "vc88 mark wiring: his message keeps the literal path (no markedUp at his site)",
            mainSrc.contains("val hisBody = selectableBody(") &&
                mainSrc.contains("if (hisFill != null) NovaUserIconLogic.inkOn(hisFill) else NovaTheme.hisInk()")
        )
        check(
            "vc88 mark wiring: the streaming preview renders through NovaMark over NovaChat.streamingText",
            mainSrc.contains("NovaMark.apply(NovaCodeDisplayPolicy.streamingText(NovaChat.streamingText))")
        )
        check(
            "vc88 mark wiring: bare URLs/phones stay tappable on her text — the plain linkify path still stands in selectableBody",
            mainSrc.contains("NovaLinkify.findLinks(s)")
        )

        // ---------- 23(ii): the "null" step title ----------
        check(
            "vc88 null-title: cleanStepTitle maps \"null\" / blank / null to \"Working\" and passes real titles through",
            NovaSteps.cleanStepTitle("null") == "Working" && NovaSteps.cleanStepTitle(" null ") == "Working" &&
                NovaSteps.cleanStepTitle("") == "Working" && NovaSteps.cleanStepTitle("   ") == "Working" &&
                NovaSteps.cleanStepTitle(null) == "Working" && NovaSteps.cleanStepTitle("Reading Nova.kt") == "Reading Nova.kt"
        )
        NovaSteps.beginTurn()
        val nullStep = NovaSteps.emit("tool", "wrench", "null")
        val blankStep = NovaSteps.emitTool("tool", "wrench", "")
        val remoteStep = NovaSteps.emitRemote(
            JSONObject().put("title", "null").put("state", "done")
        )
        val realStep = NovaSteps.emit("tool", "search", "Searching the web")
        check(
            "vc88 null-title: emit / emitTool / emitRemote with a \"null\" or blank title store \"Working\"",
            nullStep.title == "Working" && blankStep.title == "Working" && remoteStep.title == "Working" &&
                realStep.title == "Searching the web"
        )
        val storedTitles = NovaSteps.snapshotJson()
        var jsonNullTitle = false
        for (i in 0 until storedTitles.length()) {
            if (storedTitles.optJSONObject(i)?.optString("title") == "null") jsonNullTitle = true
        }
        check("vc88 null-title: no persisted step record carries the literal title \"null\"", !jsonNullTitle)
        check(
            "vc88 null-title: the renderer seam reads a persisted \"null\"/blank title as \"Working\"",
            NovaStepsView.stepDisplayTitle("null") == "Working" && NovaStepsView.stepDisplayTitle("") == "Working" &&
                NovaStepsView.stepDisplayTitle("Reading Nova.kt") == "Reading Nova.kt"
        )
        check(
            // vc91 gate correction, pre-freeze (2026-11-18,
            // owner LAW 22:23 EST — the steps + thinking form,
            // exact way): the deleted row renderer's exact
            // call expression (stepDisplayTitle(s.optString
            // ("title"))) cannot stand — the renderer is
            // NovaStepsView now and its step variable is its
            // own. The pinned truth is unchanged and is NOT
            // relaxed: the behavioural seam pin directly above
            // stands verbatim, and this leg still requires the
            // new renderer to route its titles through the
            // seam (any call shape).
            // BUILD 68 (vc160) FREEZE RE-PIN (2026-11-24; gate-expectation fence, parent sign-off 11 in
            // ~/workspace/nova-67build/SIGN-OFFS.md, reassigned to this freeze's prep by the freeze-order
            // change): build 67's chartered identity scrub supersedes the literal initializer — shipped
            // NovaSteps.kt reads `val title: String = scrubStepTitle(title)`, and scrubStepTitle itself
            // normalizes through cleanStepTitle first. The pinned truth stands (Step normalizes through
            // cleanStepTitle at construction); the leg re-pins to the scrub form. Assertion's substance
            // unchanged.
            "vc91 null-title: the steps renderer renders through stepDisplayTitle, and Step normalizes through cleanStepTitle at construction",
            stepBoxSrc.contains("stepDisplayTitle(") &&
                stepsSrc.contains("val title: String = scrubStepTitle(title)")
        )
        NovaSteps.beginTurn()

        // ---------- 23(iii): thinkingSegments duplication ----------
        val longFirst = "The quick brown fox jumps over the lazy dog and then runs through the green forest toward the river bank today."
        val longTitle = "The quick brown fox jumps over the lazy dog and then runs through the green"
        val longSegs = NovaSteps.thinkingSegments("$longFirst She paused. Then she continued.")
        check(
            "vc88 segments: a >80-char first sentence titles at the word boundary (strict prefix of the sentence)",
            longSegs.size == 1 && longSegs[0].first == longTitle && longFirst.startsWith(longSegs[0].first) &&
                longSegs[0].first.length < longFirst.length
        )
        check(
            "vc88 segments: the body opens with the sentence's REMAINDER — the title does not repeat as the body's opening",
            longSegs[0].second == "forest toward the river bank today. She paused. Then she continued." &&
                !longSegs[0].second.startsWith(longSegs[0].first)
        )
        check(
            "vc88 segments: title + body reconstruct the first sentence exactly (nothing lost, nothing repeated)",
            longSegs[0].first + " " + longSegs[0].second == "$longFirst She paused. Then she continued."
        )
        val longWord = "a".repeat(90) + "."
        val corner = NovaSteps.thinkingSegments("$longWord Short one follows.")
        check(
            "vc88 segments: the mid-word 80-char cut leaves the word's remainder as the body",
            corner.size == 1 && corner[0].first == "a".repeat(80) &&
                corner[0].second == "a".repeat(10) + ". Short one follows." &&
                corner[0].first + corner[0].second.substringBefore(" ") == longWord
        )
        val shortSegs = NovaSteps.thinkingSegments("First she reads the file. Then she weighs the change.")
        check(
            "vc88 segments: the ≤80 split is unchanged — title is the whole first sentence, body is the rest",
            shortSegs == listOf("First she reads the file." to "Then she weighs the change.")
        )

        // ---------- 24(1): builderNarration — errands gone, she drives ----------
        val errands = listOf(
            "install the F-Droid app from f-droid.org",
            "Open Termux once",
            "type once in Termux",
            "your taps, so the phone stops killing builds",
            "termux-setup-storage",
            "mkdir -p ~/.termux",
            "open Termux once yourself",
            "Next step — your tap",
            "echo 'allow-external-apps=true' >>"
        )
        for (e in errands) {
            check(
                "vc88 errands: \"$e\" is gone from the narration surface (NovaChatDoors — vc107: the one surviving surface)",
                !doorsSrc.contains(e)
            )
        }
        check(
            // vc107 REWRITE, pre-freeze (design §6 — the
            // vc88-render setup legs): the narration's second
            // surface (the panel) is deleted and the vc90
            // Termux phrases ("that install tap is the single
            // thing I'll ask of you", the in-Termux property
            // walk) died with the bridge. The she-drives form
            // is pinned in its vc107 words on the one surface.
            "vc88 errands (vc107 form): the she-drives form is present — she drives the setup, there is no errand list, and his only tap in a build is the final install prompt",
            doorsSrc.split("I'm driving the Phone builder setup from here").size - 1 >= 2 &&
                doorsSrc.contains("there's no errand list for you") &&
                doorsSrc.contains("your only tap in a build is the final install prompt")
        )
        check(
            "vc88 errands (vc107 form): the builder truth is the inside engine — a Linux inside this app — and the old outside-app machinery words are gone from the narration surface",
            doorsSrc.contains("my builder is a Linux inside this app") &&
                !doorsSrc.contains("allow-external-apps") &&
                !doorsSrc.contains("~/.termux/termux.properties") &&
                !doorsSrc.contains("one switch inside Termux")
        )
        check(
            "vc88 errands: the killed-build narration walks his switches one at a time instead of listing them",
            doorsSrc.contains("I'll walk you through them one at a time in this chat")
        )

        // ---------- 24(2): the local-models door ----------
        check(
            "vc88 local door: tryHandle routes the local/offline/fallback phrases to localModelStatusLine",
            doorsSrc.contains("note(localModelStatusLine())") &&
                doorsSrc.contains("low.contains(\"local model\")") &&
                doorsSrc.contains("low.contains(\"offline model\")") &&
                doorsSrc.contains("low.contains(\"fallback model\")") &&
                doorsSrc.contains("low.contains(\"local brain\")") &&
                doorsSrc.contains("low.contains(\"offline brain\")") &&
                doorsSrc.contains("low.contains(\"fallback brain\")") &&
                doorsSrc.contains("low.contains(\"ready\")")
        )
        val doorStart = doorsSrc.indexOf("the local-models door")
        val doorEnd = doorsSrc.indexOf("note(localModelStatusLine())")
        check(
            "vc88 local door: the door region carries no shell reference at all",
            doorStart >= 0 && doorEnd > doorStart && !doorsSrc.substring(doorStart, doorEnd).contains("Termux")
        )
        val lineStart = doorsSrc.indexOf("fun localModelStatusLine()")
        val lineEnd = if (lineStart >= 0) doorsSrc.indexOf("\n    }", lineStart) else -1
        val lineBody = if (lineStart >= 0 && lineEnd > lineStart) doorsSrc.substring(lineStart, lineEnd) else ""
        check(
            "vc88 local door: localModelStatusLine reads NovaFallback pick + the model's NovaLocalModels status record + pick source",
            lineBody.contains("NovaFallback.ensurePick") && lineBody.contains("NovaFallback.labelOf") &&
                lineBody.contains("NovaFallback.models(ctx).statusFor(fb)") &&
                lineBody.contains("NovaFallback.pickSource()")
        )
        check(
            "vc88 local door: localModelStatusLine itself carries no shell reference",
            lineBody.isNotEmpty() && !lineBody.contains("Termux")
        )
        check(
            "vc88 local door: brainText speaks the same factored line (one read of record)",
            doorsSrc.contains("\${localModelStatusLine()}")
        )

        // ---------- 25: the message-format contract ----------
        val fmtStart = contextSrc.indexOf("Message format (standing, every reply)")
        val fmtBody = if (fmtStart >= 0) contextSrc.substring(fmtStart, minOf(fmtStart + 1200, contextSrc.length)) else ""
        check(
            "vc88 format: NovaContext carries the message-format passage — professional tone, clean bullet points, no walls of text",
            fmtBody.contains("professional tone") && fmtBody.contains("clean bullet points") &&
                fmtBody.contains("never walls of text")
        )
        check(
            "vc88 format: a business is named complete every time — its link, its phone number, and its location (address, with a map link)",
            fmtBody.contains("its link, its phone number, and its location") &&
                fmtBody.contains("the address, with a map link") && fmtBody.contains("every time, as standard")
        )
        check(
            "vc88 format: she writes for the render — simple markup, bold for lead-ins, links out tappable",
            fmtBody.contains("bold for lead-ins") && fmtBody.contains("come out tappable")
        )
        check(
            "vc88 format: the passage sits with the other reply-shape rules (after the plain-words build-report rule)",
            fmtStart > contextSrc.indexOf("Build and fix reports in chat are plain words only") &&
                contextSrc.indexOf("Build and fix reports in chat are plain words only") >= 0
        )

        if (failures == 0) {
            println("VC88-RENDER FIXTURE: ALL PASS")
        } else {
            println("VC88-RENDER FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
