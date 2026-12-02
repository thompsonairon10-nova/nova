package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.File
import java.util.zip.ZipInputStream

/**
 * vc88 Change 12 fixture — owner order 2026-11-18 14:33 EST
 * (amended 14:36 + 14:37 + 14:39 EST): the "Open" menu on the
 * chat page.
 *
 * Pins:
 *  - the header site: the Open button is built in the top
 *    bar's header-right (after the centre frame joins the
 *    bar), wears ic_line_open, and routes to
 *    NovaChatExport.showOpenMenu; show() stands it down off
 *    the chat screen with the two-lines (chat-only) rule;
 *  - the menu census: EXACTLY three rows — Share, Download,
 *    SOUL.md — and NO Upload row anywhere in the export file
 *    (RE-PIN, owner rider 2026-11-21: the Branch row is
 *    removed entire and the SOUL.md row stands in its place;
 *    the Branch census/routing pins below are re-pinned to
 *    the rider's form at their legs);
 *  - each row routes to its real entry: Share ->
 *    NovaScreens.shareCurrentChat, Download -> the
 *    format-choice step (which exports via exportChat),
 *    SOUL.md -> act.show("mddocs", "SOUL.md") — her SOUL.md
 *    document loaded in view;
 *  - the targetFor table for all five choices (PDF / Text /
 *    Markdown / Word -> Downloads with .pdf/.txt/.md/.docx;
 *    Documents -> the Documents folder, as Markdown .md);
 *  - the pure renderers actually run host-side: the
 *    transcript keeps shareChat's shape ("You:" / "Nova:"),
 *    and docxBytes emits a real zip whose word/document.xml
 *    contains the (XML-escaped) transcript text;
 *  - the scrim-dismiss pin: the menu's scrim click closes it.
 *
 * Usage: Vc88OpenMenuFixture <tempdir> <lane-root>
 */
object Vc88OpenMenuFixture {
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
        val tree = File(args[1])
        fun src(rel: String) = File(tree, rel).readText()
        val act = src("project/src/com/nova/agent/NovaMainActivity.kt")
        val exportSrc = src("project/src/com/nova/agent/NovaChatExport.kt")

        // ---------- header site ----------
        val centreIdx = act.indexOf("top.addView(centre")
        val openIdx = act.indexOf("NovaChatExport.showOpenMenu(this)")
        check(
            "vc88 change12: the header Open button is built at the header-right, after the centre frame joins the top bar",
            centreIdx >= 0 && openIdx > centreIdx && act.contains("openBtn = openButton")
        )
        check(
            "vc88 change12: the Open button wears the ic_line_open line glyph and is described as Open",
            act.contains("NovaUi.lineIcon(this, \"ic_line_open\", 15, hdrInk)") &&
                act.contains("openButton.contentDescription = \"Open\"")
        )
        val visIdx = act.indexOf("openBtn?.visibility")
        check(
            "vc88 change12: show() stands the Open button down off the chat screen (the two-lines chat-only rule)",
            visIdx >= 0 && act.substring(visIdx, minOf(visIdx + 160, act.length))
                .contains("NovaFaceLogic.twoLinesVisible(name)")
        )
        check(
            // vc90 gate-expectation correction, pre-freeze
            // (Change 3a): the Call row this check protected is
            // DELETED with the in-chat voice call — the pin
            // inverts to the removal, Share chat untouched.
            // vc94 gate-expectation correction, pre-freeze
            // (Order 8, owner 2026-11-19 07:41 EST): the Share
            // row is DELETED too — "Remove the share button
            // inside the left panel" — so the second leg
            // inverts the same way the Call leg did: the panel
            // renders NO Share action (the standing row is
            // gone, and panelActionRow is deleted with its
            // last caller). The chat screen's own menu Share
            // and the per-message Share are out of this
            // order's scope and stand (pinned in the next
            // check).
            "vc88 change12 / vc90 change3a / vc94 order 8: the panel's Call row AND Share row are DELETED — the panel renders no Share action",
            !src("project/src/com/nova/agent/NovaScreens.kt")
                .contains("act.startCall()") &&
                !src("project/src/com/nova/agent/NovaScreens.kt")
                    .contains("panelActionRow(act, \"ic_line_share\", \"Share chat\") { shareCurrentChat(act) }") &&
                !src("project/src/com/nova/agent/NovaScreens.kt")
                    .contains("private fun panelActionRow")
        )
        check(
            "vc94 order 8: Rename and Delete still render in the panel's chat actions, and the out-of-panel Share doors stand untouched (chat menu Share chat, per-message Share)",
            src("project/src/com/nova/agent/NovaScreens.kt")
                .contains("arrayOf(\"Rename\", \"Clear messages\", \"Compact\", \"Delete\")") &&
                src("project/src/com/nova/agent/NovaMainActivity.kt")
                    .contains("menuRow(\"ic_line_share\", \"⤴\", \"Share chat\") { NovaScreens.shareCurrentChat(this) }") &&
                src("project/src/com/nova/agent/NovaMainActivity.kt")
                    .contains("action(\"Share\")")
        )

        // ---------- menu census: Share / Download / SOUL.md / the speaker row ----------
        // RE-PIN (owner rider 2026-11-21): the menu loses the
        // Branch row entirely and gains a SOUL.md row in its
        // place. The census stays three rows; the third row's
        // identity and route change. The branch machinery
        // itself (branchChat / branchAndNote) stands door-less
        // — its seam legs live in Vc94BranchFixture.
        // RE-PIN (read-messages lane, owner order 2026-11-27
        // 02:39 EST, from his screenshot of this menu: "i need
        // a speaker icon inside the share tab speak all her
        // messages out loud"): the menu gains a FOURTH row —
        // the speaker row (ic_line_speaker), routing to
        // NovaMessageRead.toggle. The census moves 3 -> 4;
        // the three vc88 rows' identities and routes are
        // unchanged, and their legs below stand as pinned.
        val rowsStart = exportSrc.indexOf("fun buildOpenMenuRows")
        val rowsEnd = exportSrc.indexOf("fun showFormatChoices")
        val rows = if (rowsStart >= 0 && rowsEnd > rowsStart) exportSrc.substring(rowsStart, rowsEnd) else ""
        check(
            "vc88 change12 + read-messages 2026-11-27: the menu has EXACTLY four rows",
            rows.isNotEmpty() && rows.split("menuRow(act, card,").size - 1 == 4
        )
        check(
            "vc88 change12: the three rows are Share, Download and SOUL.md (rider: no Branch row); the fourth is the speaker row",
            rows.contains("\"Share\"") && rows.contains("\"Download\"") && rows.contains("\"SOUL.md\"") &&
                !rows.contains("\"Branch\"") && rows.contains("\"ic_line_speaker\"")
        )
        check(
            "vc88 change12: there is NO Upload row (or Upload anything) in the export file",
            !exportSrc.contains("Upload")
        )
        check(
            "vc88 change12: the rows wear the approved line icons (share reuses ic_line_share; SOUL.md wears the heart; the speaker row wears ic_line_speaker)",
            rows.contains("\"ic_line_share\"") && rows.contains("\"ic_line_download\"") &&
                rows.contains("\"ic_line_heart\"") && rows.contains("\"ic_line_speaker\"")
        )
        check(
            "read-messages 2026-11-27: the speaker row routes to NovaMessageRead.toggle (speak all her messages / stop)",
            rows.contains("NovaMessageRead.toggle(act)")
        )

        // ---------- each row routes to its real entry ----------
        check(
            "vc88 change12: Share routes to NovaScreens.shareCurrentChat",
            rows.contains("NovaScreens.shareCurrentChat(act)")
        )
        check(
            "vc88 change12: Download routes to the format-choice step",
            rows.contains("showFormatChoices(act, card)")
        )
        check(
            "vc88 change12 (rider form): SOUL.md routes to her SOUL.md document in view — the mddocs screen over the standing mdDoc",
            rows.contains("act.show(\"mddocs\", \"SOUL.md\")")
        )
        val fmtStart = exportSrc.indexOf("fun showFormatChoices")
        val fmtEnd = exportSrc.indexOf("private fun menuRow")
        val fmt = if (fmtStart >= 0 && fmtEnd > fmtStart) exportSrc.substring(fmtStart, fmtEnd) else ""
        check(
            "vc88 change12: the format step lists FORMAT_CHOICES, exports the tapped choice, and carries a Back row",
            fmt.contains("for (choice in FORMAT_CHOICES)") && fmt.contains("exportChat(act, choice)") &&
                fmt.contains("\"Back\"") && fmt.contains("buildOpenMenuRows(act, card)")
        )

        // ---------- targetFor table (all five choices) ----------
        check(
            "vc88 change12: targetFor PDF -> Downloads/.pdf",
            NovaChatExport.targetFor("PDF") == (".pdf" to "Downloads")
        )
        check(
            "vc88 change12: targetFor Text -> Downloads/.txt",
            NovaChatExport.targetFor("Text") == (".txt" to "Downloads")
        )
        check(
            "vc88 change12: targetFor Markdown -> Downloads/.md",
            NovaChatExport.targetFor("Markdown") == (".md" to "Downloads")
        )
        check(
            "vc88 change12: targetFor Word -> Downloads/.docx",
            NovaChatExport.targetFor("Word") == (".docx" to "Downloads")
        )
        check(
            "vc88 change12: targetFor Documents -> Documents folder, as a Markdown (.md) document",
            NovaChatExport.targetFor("Documents") == (".md" to "Documents")
        )
        check(
            "vc88 change12: the choice census and labels are the owner's exact five",
            NovaChatExport.FORMAT_CHOICES == listOf("PDF", "Text", "Markdown", "Word", "Documents") &&
                NovaChatExport.FORMAT_CHOICES.map { NovaChatExport.formatLabel(it) } ==
                listOf("PDF", "Text (.txt)", "Markdown (.md)", "Word (.docx)", "Documents")
        )
        check(
            "vc88 change12: mime + file name follow the target (Documents keeps the .md name)",
            NovaChatExport.mimeFor(".pdf") == "application/pdf" &&
                NovaChatExport.mimeFor(".docx").contains("wordprocessingml") &&
                NovaChatExport.exportFileName("Nova chat", "PDF") == "Nova chat.pdf" &&
                NovaChatExport.exportFileName("Nova chat", "Documents") == "Nova chat.md"
        )

        // ---------- transcript + docx actually run ----------
        val transcript = NovaChatExport.transcriptText(
            "Fixture chat",
            listOf(
                "user" to "Hello there",
                "nova" to "Hi — ready when you are.",
                "note" to "a note kind never exports as a line",
                "user" to ""
            )
        )
        check(
            "vc88 change12: the transcript keeps shareChat's shape (title line, You:/Nova: blocks, other kinds skipped)",
            transcript.startsWith("Fixture chat — Nova chat\n\n") &&
                transcript.contains("You: Hello there\n\n") &&
                transcript.contains("Nova: Hi — ready when you are.\n\n") &&
                !transcript.contains("a note kind never exports")
        )
        val chatObj = JSONObject()
            .put("title", "Json chat")
            .put(
                "messages",
                JSONArray()
                    .put(JSONObject().put("kind", "user").put("text", "from json"))
                    .put(JSONObject().put("kind", "nova").put("text", "json reply"))
            )
        check(
            "vc88 change12: transcriptFor reads a stored chat object into the same shape",
            NovaChatExport.transcriptFor(chatObj)
                .contains("You: from json\n\n") &&
                NovaChatExport.transcriptFor(chatObj).contains("Nova: json reply\n\n")
        )
        check(
            "vc88 change12: exports are key-hiding scanned (NovaSecrets.scan rides the transcript seam)",
            exportSrc.contains("NovaSecrets.scan(sb.toString()).redacted")
        )
        val docxTranscript = "Title line\nYou: A <b> & \"quoted\" line\nNova: plain reply"
        val zipNames = mutableListOf<String>()
        var documentXml = ""
        ZipInputStream(ByteArrayInputStream(NovaChatExport.docxBytes(docxTranscript))).use { zip ->
            while (true) {
                val e = zip.nextEntry ?: break
                zipNames.add(e.name)
                if (e.name == "word/document.xml") {
                    documentXml = zip.readBytes().toString(Charsets.UTF_8)
                }
            }
        }
        check(
            "vc88 change12: docxBytes emits a real OOXML zip ([Content_Types].xml, _rels/.rels, word/document.xml)",
            zipNames.contains("[Content_Types].xml") && zipNames.contains("_rels/.rels") &&
                zipNames.contains("word/document.xml")
        )
        check(
            "vc88 change12: word/document.xml contains the transcript text, XML-escaped, one paragraph per line",
            documentXml.contains("Title line") && documentXml.contains("plain reply") &&
                documentXml.contains("A &lt;b&gt; &amp; &quot;quoted&quot; line") &&
                !documentXml.contains("A <b>") &&
                documentXml.split("<w:p").size - 1 >= 3
        )
        check(
            "vc88 change12: wrapText wraps on word boundaries and preserves blank lines (the PDF line source)",
            NovaChatExport.wrapText("one two three four", 7) == listOf("one two", "three", "four") &&
                NovaChatExport.wrapText("a\n\nb", 10) == listOf("a", "", "b")
        )

        // ---------- save + note pins ----------
        check(
            "vc88 change12: saving rides MediaStore with the IS_PENDING dance and both public folders",
            exportSrc.contains("MediaStore.Files.getContentUri(\"external\")") &&
                exportSrc.contains("IS_PENDING") &&
                exportSrc.contains("Environment.DIRECTORY_DOWNLOADS") &&
                exportSrc.contains("Environment.DIRECTORY_DOCUMENTS")
        )
        check(
            "vc88 change12: after saving she says where it landed, in the chat (NovaChat.surfaceNote)",
            exportSrc.contains("NovaChat.surfaceNote(\"Saved this chat as \$name — it's in your \$dirName folder.\")")
        )
        check(
            "vc88 change12: the pre-29 leg refuses honestly without the storage permission (NovaAttach's wording)",
            exportSrc.contains("needs the storage ") && exportSrc.contains("nothing was published.")
        )

        // ---------- scrim dismiss ----------
        check(
            "vc88 change12: the menu's scrim dismisses on outside tap (scrim click closes the menu)",
            exportSrc.contains("scrim.setOnClickListener { closeOpenMenu() }")
        )

        // ---------- the three new drawables ----------
        // RE-PIN (cleanup lane, parent SIGN-OFF #1, 2026-11-24): ic_line_branch
        // was removed from this leg and from res/drawable in the same change.
        // Reason: the drawable is unreferenced anywhere in source (no menu row
        // wears it — change12 itself pins "no Branch row" above); its removal
        // is the chartered cleanup, granted by name pre-freeze.
        for (icon in listOf("ic_line_share", "ic_line_download", "ic_line_open")) {
            val xml = File(tree, "project/res/drawable/$icon.xml")
            val text = if (xml.exists()) xml.readText() else ""
            check(
                "vc88 change12: $icon.xml exists in the ic_line_share style (24dp viewport, transparent fill, black stroke 2, round caps)",
                text.contains("android:viewportWidth=\"24\"") &&
                    text.contains("android:fillColor=\"@android:color/transparent\"") &&
                    text.contains("android:strokeColor=\"#FF000000\"") &&
                    text.contains("android:strokeWidth=\"2\"") &&
                    text.contains("android:strokeLineCap=\"round\"")
            )
        }
        check(
            "vc88 change12: ic_line_branch.xml is REMOVED (cleanup Sign-off #1, 2026-11-24 — unreferenced drawable, chartered cleanup)",
            !File(tree, "project/res/drawable/ic_line_branch.xml").exists()
        )

        if (failures > 0) {
            println("VC88-OPENMENU: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC88-OPENMENU: ALL PASS")
    }
}
