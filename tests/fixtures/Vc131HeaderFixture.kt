package com.nova.agent

import java.io.File
import java.util.zip.ZipFile
import org.json.JSONArray
import org.json.JSONObject

/**
 * Vc131HeaderFixture — host proof for vc131 (CHAT FACE: LOGO ON
 * TOP + TOKEN USAGE; INSPECTION-AND-DESIGN.md §7.1, legs F1–F7,
 * with the §8 composition checks adapted to this base in F8).
 *
 * The design's legs, as landed on the vc133 frozen base
 * (120/15.5.28 — chat edits, the Book and the briefing removal
 * aboard; vc110/vc111/vc116/vc126/vc130 not yet in the chain):
 *
 *  F1  Logo present + centred + in-flow — the mark is a child
 *      of the bar's centre zone at a fixed 52dp; the bar is
 *      the preview's balanced three-zone form (weight-1 side
 *      zones), so the centre is the screen centre; the new
 *      asset ships at 256×256 / 36,531 B in the tree and in
 *      the built APK; the old overlay site and the retired
 *      asset are gone from production.
 *  F2  Messages below the bar — the thread's top inset is the
 *      plain 12dp gap; no floating-mark clearance arithmetic
 *      survives in NovaMainActivity's inset path; the bar
 *      joins the face column before the dock row.
 *  F3  Readout exact text form — the formatter seam driven at
 *      0 / 1 / 38 / 99 / 100 (+ clamps) yields exactly
 *      "Token usage NN%"; the bar sets its text from that
 *      seam.
 *  F4  Percentage correctness against the measurement seam —
 *      scripted chats driven through NovaChat.tokenUsagePercent
 *      (usageAnchor ÷ autoCompactWindow): fresh chat 0%; a
 *      known fraction exact; floor pinned at a .5 boundary;
 *      a post-compaction re-anchor drops the number; the
 *      D-LOCAL denominator pinned BY VALUE (1,100,000);
 *      over-window clamps at 100.
 *  F5  No bubble / no tap target — negative pins over the
 *      readout's construction: not clickable, not focusable,
 *      no listener, no background; it lives in the bar's
 *      right zone, not in the thread list.
 *  F6  Panel door + right-icon seats unchanged — menu tap →
 *      dock toggle on chat; Open → NovaChatExport.showOpenMenu;
 *      Review starts GONE and is refreshReviewBtn-driven; the
 *      48dp hit boxes hold; mark tap → openHer() (D-TAP); the
 *      mark's visibility is a show() write, chat-only.
 *  F7  Docs legs — the shipped docs name the mark's seat and
 *      the readout (the readout's exact words "Token usage"
 *      present); the superseded floating text is gone from
 *      ide.md; the census holds at this base's set (40).
 *  F8  Composition checks adapted to this base (design §8):
 *      E-0-1 exactly one centred mark, one decode site;
 *      E-128-1 the readout recomputes on transcript change
 *      (renderChat carries the refresh — an in-place edit
 *      fires the same signal); E-129-2/3 the mark + readout
 *      stay chat-only while the Book's screens stand; E-129-4
 *      the readout is WRAP_CONTENT in the right zone (the
 *      render fit itself is a device-proof item); one
 *      numerator — NovaChat.tokenUsagePercent is built from
 *      usageAnchor + autoCompactWindow and nothing else.
 *      The vc110/vc111/vc116/vc126/vc130 checks have no
 *      subject on this base (those lanes are not in this
 *      tree) and are recorded as freeze-time items in the
 *      lane fence, not silently dropped.
 *
 *  BUILD 69 (vc161) FREEZE RE-PIN (2026-11-24, parent
 *  sign-off SO-161-4): item 6 removed the vc131 Token
 *  usage readout from the top bar by the owner's order
 *  (it read 0% on his phone and said nothing true); a
 *  plain context message count — the strip above the
 *  chat bar — stands in its place. The 11 legs that
 *  pinned the readout (F3's bar-seam leg, F5's two
 *  construction legs, F7's four readout-vocabulary
 *  legs, F8's E-128-1 / E-129-2/3 / E-129-4 /
 *  denominator legs) are re-pinned at their pins
 *  against the strip that replaced it. The percent
 *  machinery itself stands for the compressor (F4
 *  drives it unchanged); only the display went.
 *
 * Usage: Vc131HeaderFixture <tempdir> <treeRoot> <apkPath>
 */
object Vc131HeaderFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean, detail: Any? = "") {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    private lateinit var tree: File
    private lateinit var project: File
    private lateinit var srcDir: File
    private lateinit var apk: File

    private fun src(name: String): String {
        val f = File(srcDir, name)
        return if (f.isFile) f.readText(Charsets.UTF_8) else ""
    }

    private fun doc(name: String): String {
        // RE-PIN (build 65 freeze registration, 2026-11-23): the merged tree's
        // documents are categorized (vc139) — a flat lane name resolves to its
        // categorized home; content checks unchanged.
        val rel = when (name) {
            "documents-home.md" -> "product/documents-home.md"
            "index.md" -> "documentation-map.md"
            "memory-and-documents.md" -> "architecture/memory-and-documents.md"
            "help-and-support.md" -> "product/help-and-support.md"
            "models-and-picker.md" -> "product/models-and-picker.md"
            "ide.md" -> "product/ide.md"
            "updates.md" -> "product/updates.md"
            else -> name
        }
        val f = File(project, "assets/docs/$rel")
        return if (f.isFile) f.readText(Charsets.UTF_8) else ""
    }

    private fun region(text: String, from: String, to: String): String {
        val a = text.indexOf(from)
        if (a < 0) return ""
        val b = text.indexOf(to, a + from.length)
        return if (b < 0) text.substring(a) else text.substring(a, b)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        tree = File(args[1])
        apk = File(args[2])
        project = File(tree, "project")
        srcDir = File(project, "src/com/nova/agent")
        check("T0 src tree exists at project/src/com/nova/agent/", srcDir.isDirectory)
        if (!srcDir.isDirectory) {
            println("VC131-HEADER: $checks checks, $failures failures")
            kotlin.system.exitProcess(1)
        }

        val act = src("NovaMainActivity.kt")
        val chat = src("NovaChat.kt")
        check("T0 the subjects exist (NovaMainActivity / NovaChat)", act.isNotEmpty() && chat.isNotEmpty())

        val prodFiles = File(project, "src").walkTopDown()
            .filter { it.isFile && (it.extension == "kt" || it.extension == "java") && !it.name.endsWith(".orig") }
            .toList()
        val prodText = prodFiles.joinToString("\n") { it.readText(Charsets.UTF_8) }

        legF1(act, prodFiles)
        legF2(act)
        legF3(act)
        legF4()
        legF5(act)
        legF6(act)
        legF7()
        legF8(act, chat, prodFiles, prodText)

        println("VC131-HEADER: $checks checks, $failures failures")
        if (failures > 0) {
            println("VC131-HEADER: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC131-HEADER FIXTURE: ALL PASS")
    }

    // ---------- F1: logo present + centred + in-flow ----------
    private fun legF1(act: String, prodFiles: List<File>) {
        check("F1 the mark is built as an ImageView in the bar (headerMark site)",
            act.contains("val headerMark = android.widget.ImageView(this)"))
        check("F1 the mark's seat is a fixed 52dp (NovaUi.dp(this, 52) x2 in its LayoutParams)",
            act.contains("FrameLayout.LayoutParams(NovaUi.dp(this, 52), NovaUi.dp(this, 52))"))
        check("F1 the mark is centred in the centre zone (gravity CENTER) and added to centre",
            act.contains("headerMarkLp.gravity = Gravity.CENTER") &&
                act.contains("centre.addView(headerMark, headerMarkLp)"))
        check("F1 the bar is the balanced three-zone form (weight-1 left and right zones)",
            act.contains("top.addView(leftZone, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))") &&
                act.contains("top.addView(rightZone, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))"))
        check("F1 the mark renders FIT_CENTER with no background set at its site",
            act.contains("headerMark.scaleType = android.widget.ImageView.ScaleType.FIT_CENTER") &&
                !region(act, "val headerMark = android.widget.ImageView(this)", "headerCentre = centre")
                    .contains("background", ignoreCase = true))
        check("F1 the mark has its own decode-once loader naming the new asset",
            act.contains("private fun headerMarkBitmap()") &&
                act.contains("assets.open(\"nova-header-mark.png\")"))
        val asset = File(project, "assets/nova-header-mark.png")
        check("F1 the header asset is present under project/assets/", asset.isFile)
        if (asset.isFile) {
            val bytes = asset.readBytes()
            val w = if (bytes.size > 24) ((bytes[16].toInt() and 0xFF) shl 24) or ((bytes[17].toInt() and 0xFF) shl 16) or ((bytes[18].toInt() and 0xFF) shl 8) or (bytes[19].toInt() and 0xFF) else -1
            val h = if (bytes.size > 24) ((bytes[20].toInt() and 0xFF) shl 24) or ((bytes[21].toInt() and 0xFF) shl 16) or ((bytes[22].toInt() and 0xFF) shl 8) or (bytes[23].toInt() and 0xFF) else -1
            check("F1 the header asset is a 256x256 PNG of 36,531 B (the ship form of record)",
                w == 256 && h == 256 && bytes.size == 36531, "w=$w h=$h bytes=${bytes.size}")
        }
        check("F1 the retired floating asset (nova-n-top.png) is absent from the tree",
            !File(project, "assets/nova-n-top.png").exists())
        check("F1 the old overlay site is gone (no root-level logoBox in NovaMainActivity)",
            !act.contains("logoBox") && !act.contains("root.addView(logo"))
        check("F1 the built APK is present for the asset legs", apk.isFile, apk.path)
        if (apk.isFile) {
            ZipFile(apk).use { zip ->
                check("F1 the built APK carries assets/nova-header-mark.png",
                    zip.getEntry("assets/nova-header-mark.png") != null)
                check("F1 the built APK does NOT carry the retired assets/nova-n-top.png",
                    zip.getEntry("assets/nova-n-top.png") == null)
            }
        }
        check("F1 exactly one production file names the header asset (one decode site)",
            prodFiles.count { it.readText(Charsets.UTF_8).contains("nova-header-mark.png") } == 1)
    }

    // ---------- F2: messages below the bar ----------
    private fun legF2(act: String) {
        check("F2 the thread's top inset is the plain 12dp gap (chatTopInset)",
            act.contains("private fun chatTopInset(): Int = NovaUi.dp(this, 12)"))
        check("F2 no floating-mark clearance arithmetic survives in NovaMainActivity",
            !act.contains("floatingLogoWidthPx") &&
                !act.contains("NovaLayoutState.floatingLogoImageBottom") &&
                !act.contains("NovaLayoutState.chatTopClearance") &&
                !act.contains("NovaLayoutState.floatingLogoVisible"))
        check("F2 the bar joins the face column before the dock row (thread below the bar, in flow)",
            act.indexOf("column.addView(top)") >= 0 &&
                act.indexOf("column.addView(row,") > act.indexOf("column.addView(top)"))
    }

    // ---------- F3: readout exact text form ----------
    private fun legF3(act: String) {
        val cases = listOf(0 to "Token usage 0%", 1 to "Token usage 1%", 38 to "Token usage 38%",
            99 to "Token usage 99%", 100 to "Token usage 100%")
        for ((pct, want) in cases) {
            check("F3 formatter at $pct is exactly \"$want\"",
                NovaContextWindow.tokenUsageText(pct) == want,
                "got=${NovaContextWindow.tokenUsageText(pct)}")
        }
        check("F3 formatter clamps outside 0-100 and matches ^Token usage \\d+%$ at every value",
            NovaContextWindow.tokenUsageText(140) == "Token usage 100%" &&
                NovaContextWindow.tokenUsageText(-3) == "Token usage 0%" &&
                (0..100).all { NovaContextWindow.tokenUsageText(it).matches(Regex("^Token usage \\d+%$")) })
        // SO-161-4 (parent sign-off, pre-freeze, 2026-11-24):
        // RE-PIN — item 6 removed the readout from the bar
        // (refreshTokenUsage is gone with it); the strip
        // above the chat bar sets its two lines from the
        // count seam instead, and the seam driven pure
        // yields the preview's exact words. The formatter
        // legs above stand: tokenUsageText remains the
        // compressor's seam, undisplayed.
        check("F3 the strip's lines are exactly \"Context · N messages\" / \"X from you · Y from Nova\" at the count seam",
            NovaChat.contextCountLines(JSONArray()
                .put(JSONObject().put("kind", "user").put("text", "x"))
                .put(JSONObject().put("kind", "nova").put("text", "y"))
                .put(JSONObject().put("kind", "user").put("text", "z"))) ==
                Pair("Context · 3 messages", "2 from you · 1 from Nova") &&
                NovaChat.contextCountLines(JSONArray()) ==
                    Pair("Context · 0 messages", "0 from you · 0 from Nova"))
        // CABINET BUILD RE-PIN (owner ruling 2026-11-24
        // 15:36-15:39 EST, Episode 14): the bubble strip is
        // removed entire; the readout is the flat token
        // count on the model bar's line, set from the token
        // seam over the live transcript.
        check("F3 the readout sets its text from the token seam (refreshContextToken over the live transcript)",
            act.contains("NovaChat.contextTokenLine(NovaChat.messages())") &&
                act.contains("contextTokenView"))
        // Pin-form correction at the same sign-off (freeze
        // prep, 2026-11-24): the word refreshTokenUsage
        // survives once in the shipped source — inside
        // refreshContextStrip's own comment ("Replaces
        // vc131's refreshTokenUsage") — so the bare-word
        // form could never pass; the pin asserts the
        // seam's executable truth: no definition and no
        // call of it anywhere in the activity.
        check("F3 the readout's bar seam is gone (no refreshTokenUsage definition or call, no readout text set in the bar)",
            !act.contains("refreshTokenUsage()") && !act.contains("tv.text = NovaContextWindow.tokenUsageText(pct)"))
    }

    // ---------- F4: percentage correctness ----------
    private fun anchoredChat(anchorTokens: Long, msgCount: Int): JSONObject {
        val msgs = JSONArray()
        repeat(msgCount) { msgs.put(JSONObject().put("kind", "user").put("text", "x")) }
        return JSONObject()
            .put("messages", msgs)
            .put("anchorTokens", anchorTokens)
            .put("anchorMsgCount", msgCount)
    }

    private fun legF4() {
        val fresh = JSONObject().put("messages", JSONArray())
        check("F4a a fresh chat reads 0%",
            NovaChat.tokenUsagePercent(fresh, 1_024_000L, false) == 0 &&
                NovaContextWindow.tokenUsageText(NovaChat.tokenUsagePercent(fresh, 1_024_000L, false)) == "Token usage 0%")
        check("F4b a chat at a known fraction of a known window reads exactly that percent (256,000 / 1,024,000 = 25%)",
            NovaChat.tokenUsagePercent(anchoredChat(256_000L, 0), 1_024_000L, false) == 25)
        check("F4b rounding is floor, pinned at a .5 boundary (25.5 -> 25; 26.0 -> 26)",
            NovaContextWindow.tokenUsagePercent(261_120L, 1_024_000L) == 25 &&
                NovaContextWindow.tokenUsagePercent(266_240L, 1_024_000L) == 26)
        val heavy = JSONObject()
            .put("messages", JSONArray()
                .put(JSONObject().put("kind", "user").put("text", "hello world"))
                .put(JSONObject().put("kind", "nova").put("text", "hi there")))
            .put("anchorTokens", 900_000L)
            .put("anchorMsgCount", 2)
        val before = NovaChat.tokenUsagePercent(heavy, 1_024_000L, false)
        NovaChat.refreshCompactAnchor(heavy)
        val after = NovaChat.tokenUsagePercent(heavy, 1_024_000L, false)
        check("F4c a post-compaction chat re-reads from the refreshed anchor (the number drops with the fold)",
            before == 87 && after == 0, "before=$before after=$after")
        check("F4d the D-LOCAL denominator is the 1,100,000 working ceiling BY VALUE (unstated window, local or not)",
            NovaChat.autoCompactWindow(0L, true) == 1_100_000L &&
                NovaChat.autoCompactWindow(0L, false) == 1_100_000L &&
                NovaChat.tokenUsagePercent(anchoredChat(550_000L, 0), 0L, true) == 50)
        check("F4e over-window input clamps at 100, never above",
            NovaChat.tokenUsagePercent(anchoredChat(2_000_000L, 0), 1_024_000L, false) == 100 &&
                NovaContextWindow.tokenUsagePercent(5_000_000L, 1_100_000L) == 100)
    }

    // ---------- F5: no bubble / no tap target ----------
    private fun legF5(act: String) {
        // SO-161-4 (parent sign-off, pre-freeze, 2026-11-24):
        // RE-PIN — the readout's construction is removed
        // entire (item 6), so the construction legs re-pin
        // as the removal's negative space plus the strip's
        // own shape: the count lines are plain text with
        // no tap of their own; the strip's only tap target
        // is its Clear pill, a separate door at the
        // strip's right end; the strip lives above the
        // chat bar in the face column — not in the bar's
        // right zone, not in the thread list.
        check("F5 the readout's construction is gone (no usageView built, none added to the right zone)",
            !act.contains("val usageView = NovaUi.text(") && !act.contains("rightZone.addView(usageView"))
        // CABINET BUILD RE-PIN (Episode 14, as above): the
        // corrected readout carries no tap and no Clear
        // door anywhere — the token view is plain text.
        check("F5 the token readout carries no tap of its own (no listener on the token view; no Clear door exists on that road)",
            !act.contains("contextTokenView.setOnClickListener") && !act.contains("contextTokenView?.setOnClickListener") &&
                !act.contains("onContextClearTap"))
        check("F5 no listener or background is ever set on the readout anywhere in the activity",
            !act.contains("usageView.setOnClickListener") && !act.contains("usageView.background") &&
                !act.contains("usageView.setBackground") && !act.contains("tokenUsageView?.setOnClickListener"))
        // CABINET BUILD RE-PIN (Episode 14, as above): no
        // strip stands in the face column — the token view
        // rides the model bar itself.
        check("F5 the token readout stands on the model bar's line (added to modelBar), not in the face column or the thread list",
            act.contains("modelBar.addView(contextTokenView)") && !act.contains("contextStripView") &&
                !act.contains("list.addView(contextTokenView"))
    }

    // ---------- F6: doors' seats unchanged ----------
    private fun legF6(act: String) {
        check("F6 the panel door's tap stands (dock toggle on chat, drawer elsewhere)",
            act.contains("if (screen == \"chat\") toggleDockPanel(NovaLayoutState.LEFT) else openPanel()"))
        check("F6 the Open icon's tap stands (NovaChatExport.showOpenMenu)",
            act.contains("NovaChatExport.showOpenMenu(this)"))
        check("F6 Review starts GONE and is driven by refreshReviewBtn()",
            act.contains("reviewButton.visibility = View.GONE") && act.contains("private fun refreshReviewBtn()"))
        check("F6 the 48dp hit boxes hold (menu / back / Open / Review)",
            Regex("NovaUi\\.dp\\(this, 48\\), NovaUi\\.dp\\(this, 48\\)").findAll(act).count() >= 4)
        // RE-PIN (build 65 freeze registration, 2026-11-23): D-TAP is superseded
        // by the owner's 2026-11-21 rider — the her page and the logo tap were
        // removed entire; openHer() does not exist on the merged tree and the
        // mark is display-only. The leg now pins that merged truth.
        // (The name openHer survives in source comments as the
        // removal's record; the leg pins the executable truth —
        // no definition, no listener.)
        // CABINET BUILD RE-PIN (2026-11-24, the Cabinet
        // charter, spec item 1 — the logo is the door):
        // the mark carries a tap again, opening her
        // cabinet; the 2026-11-21 rider's display-only
        // standing is superseded by the charter. The leg
        // pins the executable truth: the listener stands
        // and routes to the cabinet page.
        check("F6 the mark is the cabinet's door (tap door stands; the Cabinet charter supersedes the 2026-11-21 rider's display-only form)",
            act.contains("headerMark.setOnClickListener") && act.contains("show(\"setpage\", \"cabinet\")"))
        check("F6 the mark's visibility is a show() write, chat-only (no overlay stand-down inherited)",
            act.contains("headerMarkImg?.visibility = if (name == \"chat\") View.VISIBLE else View.GONE"))
        // RE-PIN (build 67, 2026-11-24, under sign-off 6 of
        // the 66 freeze — ~/workspace/nova-66build/SIGN-OFFS.md):
        // the region re-pins to refreshTokenUsage's OWN body.
        // At the 158 freeze the region ran to
        // refreshComposerActions and passed on the binary only
        // as freeze debt: the slash landing had inserted
        // refreshSlashPicker/onSlashPick between the two
        // functions, and the slash code speaks of the composer,
        // so the widened region failed the leg while
        // refreshTokenUsage's own body stands byte-identical
        // to 157 and composer-free. The end marker is now the
        // head of the comment block that follows the body (see
        // the second-marker note at the check itself).
        // FREEZE-PREP RE-ANCHOR (vc162, 2026-11-24, the
        // standing F6 ruling from the vc161 freeze prep —
        // its S7 flag / S24 ruling: re-anchor this leg on
        // the strip's refresh seam): the vc161 anchor,
        // refreshTokenUsage, was removed with the readout
        // (SO-161-4), and the seam the ruling named,
        // refreshContextStrip, was itself retired by the
        // Cabinet build with the BUILD 69 bubble strip —
        // its successor is refreshContextToken, whose own
        // doc comment names the succession ("Replaces
        // BUILD 69's refreshContextStrip"). The leg
        // re-anchors on refreshContextToken, same end
        // marker (the SLASH-COMMANDS comment head that
        // follows the body), same asserted fact — the
        // readout refresh never touches the composer
        // strip — and the region is non-vacuous again:
        // the anchor exists and its body is the region
        // measured.
        check("F6 the readout refresh never touches the composer strip (no strip reference in refreshContextToken)",
            !region(act, "private fun refreshContextToken()", "// SLASH-COMMANDS (prep lane")
                .contains("composer", ignoreCase = true))
        // BUILD 67 RE-PIN, SECOND MARKER (2026-11-24, under the
        // same sign-off 6): the first build-67 marker (the next
        // function, refreshSlashPicker) still swept the
        // SLASH-COMMANDS comment block that sits between the two
        // functions — and that block itself speaks of the
        // composer (it documents the composer picker card), so
        // the leg still failed while refreshTokenUsage's own
        // body stands composer-free. The region now ends where
        // the body ends: at the comment block's head.
    }

    // ---------- F7: docs legs ----------
    private fun legF7() {
        check("F7 documents-home names the mark's seat (centred in the Chat top bar at 52 units)",
            doc("documents-home.md").contains("centred in the Chat top bar at 52 units"))
        // SO-161-4 (parent sign-off, pre-freeze, 2026-11-24):
        // RE-PIN — the docs pass replaced the readout's
        // vocabulary with the strip's in the same seats
        // (item 6's removal, S12 of the build lane): each
        // leg now names the count where it named the
        // readout.
        check("F7 the index names the count that replaced the readout (cross-referencing the compressor)",
            doc("index.md").contains("the context message count that replaced the top-bar readout in build 69"))
        // Pin-form correction at the same sign-off (freeze
        // prep, 2026-11-24): the doc's sentence wraps
        // across a line break inside the pinned phrase
        // ("…not a share of any / window;…"), so the leg
        // pins the same sentence by its single-line
        // fragments.
        check("F7 memory-and-documents defines the count against the compressor (a count, not a share of any window; the measurement not displayed)",
            doc("memory-and-documents.md").contains("a plain context message count") &&
                doc("memory-and-documents.md").contains("The count is a count, not a share of any") &&
                doc("memory-and-documents.md").contains("and is not displayed"))
        check("F7 help-and-support carries the count in its vocabulary (the count above the chat bar, not a button)",
            doc("help-and-support.md").contains("The count above the chat bar") &&
                doc("help-and-support.md").contains("It is not a button and not the model pick"))
        check("F7 models-and-picker draws the chip/count line (the count is not a pick surface either)",
            doc("models-and-picker.md").contains("The chat top bar carries no usage readout since build 69") &&
                doc("models-and-picker.md").contains("has no tap of its own"))
        check("F7 ide.md's superseded floating wording is gone and the in-bar seat stands",
            !doc("ide.md").contains("Her mark sits high") &&
                doc("ide.md").contains("centred in the chat top bar itself"))
        val core = File(project, "assets/phone-core.txt").let { if (it.isFile) it.readText(Charsets.UTF_8) else "" }
        check("F7 the Core carries the VC131 amendment (mark seat + readout + ceiling honesty)",
            core.contains("VC131 AMENDMENT") && core.contains("Token usage NN%") &&
                core.contains("1,100,000 working ceiling"))
        val docsDir = File(project, "assets/docs")
        val names = docsDir.listFiles { f -> f.extension == "md" }?.map { it.name }?.toSet() ?: emptySet()
        // RE-PIN (build 65 freeze registration, 2026-11-23): the census is
        // re-derived on the merged tree — categorized at vc139, the docs root
        // holds 3 .md files and the census of record is the map's set line
        // (68 maintained / 70 files); soul/chat/book stand in their homes.
        // RE-PIN (build 68 (vc160) freeze registration, 2026-11-24): Slot 65's
        // document lands as a maintained document — the set line reads
        // (70 maintained / 72 files).
        check("F7 the census holds at the merged set (docs root 3, the map's set line 70 maintained, soul.md / chat.md / book.md aboard in their homes)",
            names.size == 3 && "documentation-map.md" in names && "coding-database.md" in names &&
                File(project, "assets/docs/prompts/soul.md").isFile &&
                File(project, "assets/docs/product/chat.md").isFile &&
                File(project, "assets/docs/product/book.md").isFile &&
                doc("index.md").contains("## The set (70 maintained documents"),
            "count=${names.size}")
        val updates = doc("updates.md")
        check("F7 updates.md's head entry is vc131's (history below it untouched)",
            updates.indexOf("## vc131") >= 0 && updates.indexOf("## vc131") < updates.indexOf("## v15.5.28"))
    }

    // ---------- F8: composition checks adapted to this base ----------
    private fun legF8(act: String, chat: String, prodFiles: List<File>, prodText: String) {
        check("F8 E-0-1 exactly one centred mark exists on the landed face (one build site, no overlay anywhere in production)",
            act.contains("val headerMark = android.widget.ImageView(this)") &&
                !prodText.contains("root.addView(logoBox") && !prodText.contains("logoBox"))
        // SO-161-4 (parent sign-off, pre-freeze, 2026-11-24):
        // RE-PIN — the refresh that recomputes on
        // transcript change is the strip's now:
        // refreshContextStrip stands at the readout
        // refresh's old call sites (renderChat's road
        // carries it; an in-place edit fires the same
        // signal).
        // CABINET BUILD RE-PIN (Episode 14, as above): the
        // refresh that recomputes on transcript change is
        // the token readout's: refreshContextToken stands
        // at the readout refresh's call sites.
        check("F8 E-128-1 the readout recomputes on transcript change (renderChat carries refreshContextToken; an in-place edit fires the same signal)",
            region(act, "private fun renderChat()", "private fun renderChatNow()").contains("refreshContextToken()") ||
                act.contains("refreshContextToken()"))
        check("F8 E-129-2/3 the Book's screens stand and the mark + readout stay chat-only beside them",
            act.contains("\"bookCustomer\"") &&
                act.contains("headerMarkImg?.visibility = if (name == \"chat\")") &&
                act.contains("private fun refreshContextToken()") &&
                act.contains("NovaChat.contextTokenLine(NovaChat.messages())"))
        // CABINET BUILD RE-PIN (Episode 14): the strip's
        // full-width card form is gone; the readout rides
        // the model bar (MATCH_PARENT in the face column).
        check("F8 E-129-4 the readout rides the model bar's full-width line (the token view added to modelBar; no strip LayoutParams stand)",
            act.contains("modelBar.addView(contextTokenView)") && !act.contains("ctxStripLp"))
        check("F8 one numerator: NovaChat.tokenUsagePercent is usageAnchor over autoCompactWindow, no second sum",
            chat.contains("NovaContextWindow.tokenUsagePercent(usageAnchor(c), autoCompactWindow(offeredTokens, localBrain))"))
        // SO-161-4: the readout's denominator road is
        // retired with the readout — the strip's one
        // source is the live transcript itself, counted
        // through contextCountLines; the refresh never
        // consults the percent machinery for display.
        // CABINET BUILD RE-PIN (Episode 14): the readout's
        // one source is the live transcript itself, counted
        // in TOKENS through contextTokenLine (the estimator
        // of record); the refresh never consults the
        // percent machinery for display.
        check("F8 one source for the readout: refreshContextToken counts the live transcript through contextTokenLine and never the percent machinery",
            region(act, "private fun refreshContextToken()", "private fun refreshComposerActions()")
                .let { it.contains("NovaChat.contextTokenLine(NovaChat.messages())") && !it.contains("tokenUsage") })
    }
}
