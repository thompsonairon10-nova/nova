package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * DeliverFixture — DEFECT-FIX lane, Track 1 (2026-11-22;
 * design of record: TRACK-1-DELIVERY.md §5 legs 1–6).
 * Host proof for the delivery fix's PURE seams, in the
 * VcChatRenderFixture idiom (@JvmStatic main, PASS/FAIL
 * prints, lane-root arg for source pins):
 *
 *  1. NovaMark.codeBlocks / visibleTextExcluding — fenced
 *     html block, fenced kotlin block, inline-only,
 *     unterminated fence (streaming), two blocks one message;
 *     elided text + block list exact; parse behaviour pinned
 *     unchanged (visibleText of markup).
 *  2. NovaDeliver.storeFor / mimeFor routing table —
 *     apk / html / pdf / txt / unknown / no-extension, and
 *     the Documents-when-named exception.
 *  3. Shell-delta over synthetic indexes — new html file
 *     detected; modified source/ file excluded; toolchain-dir
 *     change excluded; over-cap file excluded WITH reason
 *     (named in overCap); empty delta → no candidates;
 *     changed file detected; deleted file never a candidate.
 *  4. claimGuard truth table — claim + matching VERIFIED
 *     receipt → clean; claim + no receipt → finding; claim +
 *     FAILED receipt → finding; claim naming Documents with
 *     the receipt in Downloads → finding (location mismatch);
 *     no claim → clean; "I saved the draft in the app"
 *     (non-storage claim) → clean.
 *  5. Receipt JSON round-trip + the fileRecord discipline:
 *     a fake publisher (temp dir, the NovaArchive fixture's
 *     fake-Publisher pattern) mints VERIFIED only through
 *     NovaDeliver.receiptFromReadBack; a corrupted byte →
 *     FAILED, the read-back hash catches it; an unknown
 *     state word in a rider parses as FAILED, never VERIFIED.
 *  6. §3.2 eligibility legs, NovaDeliver-side pure helpers
 *     ONLY (NovaChat.showsMessageActions / deleteMessage are
 *     coordinator seams — see IMPL-1-DELIVERY.md A/B; the
 *     fixture pins the helpers their bodies delegate to):
 *     messageActionsEligible user+nova true, note false;
 *     deleteEligibility busy / reveal / missing / ok;
 *     removeMessageById removes exactly the target, riders
 *     die with it, a published file on disk is untouched.
 *  7. Source pins — the verified publisher carries the
 *     IS_PENDING + read-back discipline; the htmlCard WebView
 *     follows the engine recipe (no JavascriptInterface,
 *     allowFileAccess=false, domStorage on — BUILD 73 re-pin,
 *     SO-165-3); the install
 *     card calls the existing installDownloadedApk road.
 *
 * NOT proven here (device legs, TRACK-1 §5): the preview
 * rendering/usable on the handset, MediaStore visibility in
 * his Files app, the system installer completing, scroll
 * behaviour with a live WebView in the thread.
 *
 * Usage: DeliverFixture [tempdir] [laneRoot]
 */
object DeliverFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) { passes++; println("PASS $name") }
        else { failures++; println("FAIL $name") }
    }

    /** The fake verified publisher (leg 5): writes the bytes
     *  into a temp dir under the display name — flipping one
     *  byte first when [corrupt] — then reads the file back
     *  and mints its receipt ONLY through
     *  NovaDeliver.receiptFromReadBack, exactly as the
     *  production MediaStore publisher does. */
    private class FakeVerifiedPublisher(val dir: File, val corrupt: Boolean) : NovaDeliver.VerifiedPublisher {
        override fun publish(src: File, name: String, mime: String, store: NovaDeliver.Store): NovaDeliver.Receipt {
            val bytes = src.readBytes()
            return publishBytes(bytes, name, mime, store)
        }

        override fun publishBytes(bytes: ByteArray, name: String, mime: String, store: NovaDeliver.Store): NovaDeliver.Receipt {
            dir.mkdirs()
            val written = if (corrupt && bytes.isNotEmpty()) {
                val b = bytes.copyOf()
                b[0] = (b[0] + 1).toByte()
                b
            } else bytes
            val f = File(dir, name)
            f.writeBytes(written)
            val readBack = f.readBytes()
            return NovaDeliver.receiptFromReadBack(
                name, mime, store, f.absolutePath,
                bytes.size.toLong(), NovaDeliver.sha256Hex(bytes), readBack
            )
        }
    }

    private fun verified(name: String, store: NovaDeliver.Store): NovaDeliver.Receipt =
        NovaDeliver.Receipt(name, NovaDeliver.mimeFor(name), 100, "ab12", "content://x/$name", store, NovaDeliver.State.VERIFIED)

    private fun failed(name: String, store: NovaDeliver.Store): NovaDeliver.Receipt =
        NovaDeliver.failedReceipt(name, NovaDeliver.mimeFor(name), store, "boom")

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args.getOrNull(0) ?: "/tmp/deliver-fixture").apply { mkdirs() }
        val lane = args.firstOrNull { File(it, "project/src/com/nova/agent/NovaDeliver.kt").exists() }
            ?: "/home/hatch/workspace/nova-defectfix/tree"

        // ---------- 1. NovaMark seams ----------
        val htmlMsg = "Here is your calculator:\n```html\n<html><body>1+1</body></html>\n```\nTap a button to try it."
        val htmlBlocks = NovaMark.codeBlocks(htmlMsg)
        check("1a html fence: exactly one block", htmlBlocks.size == 1)
        check("1b html fence: lang + source exact",
            htmlBlocks[0].lang == "html" && htmlBlocks[0].text == "<html><body>1+1</body></html>")
        check("1c html fence: NovaDeliver sees the single html block",
            NovaDeliver.singleHtmlBlock(htmlMsg)?.text == "<html><body>1+1</body></html>")
        check("1d elision: bubble text without the html block",
            NovaMark.visibleTextExcluding(htmlMsg) { NovaDeliver.isHtmlBlock(it) } ==
                "Here is your calculator:\n\nTap a button to try it.")

        val ktMsg = "The fix:\n```kotlin\nval x = 1\n```\nDone."
        val ktBlocks = NovaMark.codeBlocks(ktMsg)
        check("1e kotlin fence: one block, lang kept, not html",
            ktBlocks.size == 1 && ktBlocks[0].lang == "kotlin" && !NovaDeliver.isHtmlBlock(ktBlocks[0]))

        val inlineMsg = "Use `x = 1` inline here."
        check("1f inline-only: no blocks", NovaMark.codeBlocks(inlineMsg).isEmpty())
        check("1g inline-only: elision changes nothing visible",
            NovaMark.visibleTextExcluding(inlineMsg) { true } == NovaMark.visibleText(inlineMsg))

        val streamingMsg = "Working:\n```kotlin\nval a = 1"
        val streamBlocks = NovaMark.codeBlocks(streamingMsg)
        check("1h unterminated fence: rest is one block",
            streamBlocks.size == 1 && streamBlocks[0].text == "val a = 1")

        val twoMsg = "First:\n```kotlin\nval a = 1\n```\nSecond:\n```python\nprint(2)\n```\nEnd."
        check("1i two blocks: both listed in order",
            NovaMark.codeBlocks(twoMsg).map { it.lang } == listOf("kotlin", "python"))
        check("1j two blocks: eliding index 0 keeps block 2's source visible",
            NovaMark.visibleTextExcluding(twoMsg, 0).contains("print(2)") &&
                !NovaMark.visibleTextExcluding(twoMsg, 0).contains("val a = 1"))
        check("1k two blocks: eliding by predicate removes both",
            !NovaMark.visibleTextExcluding(twoMsg) { true }.contains("val a = 1") &&
                !NovaMark.visibleTextExcluding(twoMsg) { true }.contains("print(2)"))
        check("1l parse unchanged: visibleText strips markup as shipped",
            NovaMark.visibleText("**bold** and `code`") == "bold and code")

        // ---------- 2. Routing table ----------
        check("2a mime apk", NovaDeliver.mimeFor("app.apk") == "application/vnd.android.package-archive")
        check("2b mime html", NovaDeliver.mimeFor("page.html") == "text/html" && NovaDeliver.mimeFor("page.htm") == "text/html")
        check("2c mime pdf", NovaDeliver.mimeFor("doc.pdf") == "application/pdf")
        check("2d mime txt", NovaDeliver.mimeFor("notes.txt") == "text/plain")
        check("2e mime unknown", NovaDeliver.mimeFor("blob.zzz") == "application/octet-stream")
        check("2f mime no extension", NovaDeliver.mimeFor("README") == "application/octet-stream")
        check("2g store: apk → Downloads", NovaDeliver.storeFor("app.apk", NovaDeliver.mimeFor("app.apk")) == NovaDeliver.Store.DOWNLOADS)
        check("2h store: html → Downloads", NovaDeliver.storeFor("page.html", "text/html") == NovaDeliver.Store.DOWNLOADS)
        check("2i store: record naming Documents → Documents",
            NovaDeliver.storeFor("page.html", "text/html", "Documents") == NovaDeliver.Store.DOCUMENTS)
        check("2j store: record naming Downloads → Downloads",
            NovaDeliver.storeFor("page.html", "text/html", "Downloads") == NovaDeliver.Store.DOWNLOADS)

        // ---------- 3. Shell-delta ----------
        fun stamp(path: String, size: Long, mtime: Long) = NovaDeliver.FileStamp(path, size, mtime)
        val before: ShellIndex = mapOf(
            "notes.txt" to stamp("notes.txt", 10, 100),
            "source/NovaMark.kt" to stamp("source/NovaMark.kt", 500, 100),
            "toolchain/bin/cc" to stamp("toolchain/bin/cc", 900, 100),
            "gone.txt" to stamp("gone.txt", 5, 100),
            "big.bin" to stamp("big.bin", 10, 100)
        )
        val after: ShellIndex = mapOf(
            "notes.txt" to stamp("notes.txt", 10, 100),
            "source/NovaMark.kt" to stamp("source/NovaMark.kt", 700, 200),
            "toolchain/bin/cc" to stamp("toolchain/bin/cc", 950, 200),
            "calculator-3d.html" to stamp("calculator-3d.html", 12408, 300),
            "big.bin" to stamp("big.bin", NovaDeliver.SHELL_DELTA_MAX_FILE_BYTES + 1, 200)
        )
        val d = NovaDeliver.delta(before, after)
        check("3a delta: new html file detected",
            d.candidates.map { it.path } == listOf("calculator-3d.html"))
        check("3b delta: modified source/ file excluded", d.candidates.none { it.path.startsWith("source/") })
        check("3c delta: toolchain change excluded", d.candidates.none { it.path.startsWith("toolchain/") })
        check("3d delta: over-cap file excluded with reason (named in overCap)",
            d.overCap == listOf("big.bin") && d.candidates.none { it.path == "big.bin" })
        check("3e delta: empty delta → no candidates",
            NovaDeliver.delta(before, before).candidates.isEmpty() &&
                NovaDeliver.delta(before, before).overCap.isEmpty())
        val changed = NovaDeliver.delta(
            mapOf("a.txt" to stamp("a.txt", 10, 100)),
            mapOf("a.txt" to stamp("a.txt", 10, 200))
        )
        check("3f delta: mtime-only change is a candidate", changed.candidates.map { it.path } == listOf("a.txt"))
        check("3g delta: deleted file never a candidate",
            NovaDeliver.delta(before, before - "gone.txt").candidates.isEmpty())
        check("3h exclusions: jobs/ + indexes/ + .git pinned",
            NovaDeliver.isExcludedPath("jobs/shell-1.log") &&
                NovaDeliver.isExcludedPath("indexes/cs/x.md") &&
                NovaDeliver.isExcludedPath(".git/HEAD") &&
                !NovaDeliver.isExcludedPath("work/calculator-3d.html"))

        // ---------- 4. claimGuard truth table ----------
        val claim = "I've saved calculator-3d.html to your Documents."
        check("4a claim + matching VERIFIED receipt (Documents) → clean",
            NovaDeliver.claimGuard(claim, listOf(verified("calculator-3d.html", NovaDeliver.Store.DOCUMENTS))).isEmpty())
        check("4b claim + no receipt → finding",
            NovaDeliver.claimGuard(claim, emptyList()).isNotEmpty())
        check("4c claim + FAILED receipt → finding",
            NovaDeliver.claimGuard(claim, listOf(failed("calculator-3d.html", NovaDeliver.Store.DOCUMENTS))).isNotEmpty())
        check("4d claim Documents + receipt in Downloads → finding (location mismatch)",
            NovaDeliver.claimGuard(claim, listOf(verified("calculator-3d.html", NovaDeliver.Store.DOWNLOADS))).isNotEmpty())
        check("4e claim for a DIFFERENT file + verified receipt → finding",
            NovaDeliver.claimGuard(claim, listOf(verified("other.html", NovaDeliver.Store.DOCUMENTS))).isNotEmpty())
        check("4f no claim → clean",
            NovaDeliver.claimGuard("Here is the calculator — tap a button to try it.", emptyList()).isEmpty())
        check("4g non-storage claim ('I saved the draft in the app') → clean",
            NovaDeliver.claimGuard("I saved the draft in the app.", emptyList()).isEmpty())
        check("4h install claim + no receipt → finding",
            NovaDeliver.claimGuard("I've installed the app for you.", emptyList()).isNotEmpty())
        check("4i Downloads claim + Downloads receipt → clean",
            NovaDeliver.claimGuard(
                "I've saved report.pdf to your Downloads.",
                listOf(verified("report.pdf", NovaDeliver.Store.DOWNLOADS))
            ).isEmpty())

        // ---------- 5. Receipt round-trip + fake publisher ----------
        val r0 = verified("calculator-3d.html", NovaDeliver.Store.DOCUMENTS)
        val r1 = NovaDeliver.receiptFromJson(NovaDeliver.receiptJson(r0))
        check("5a receipt JSON round-trip",
            r1 != null && r1.name == r0.name && r1.bytes == r0.bytes && r1.sha256 == r0.sha256 &&
                r1.locator == r0.locator && r1.store == r0.store && r1.state == NovaDeliver.State.VERIFIED)
        val tampered = NovaDeliver.receiptJson(r0).put("state", "SAVED-ISH")
        check("5b unknown state word parses FAILED, never VERIFIED",
            NovaDeliver.receiptFromJson(tampered)?.state == NovaDeliver.State.FAILED)

        val pubDir = File(tmp, "pub").apply { mkdirs() }
        val srcFile = File(tmp, "calculator-3d.html")
        srcFile.writeText("<html><body>1+1</body></html>", Charsets.UTF_8)
        val good = FakeVerifiedPublisher(pubDir, corrupt = false)
            .publish(srcFile, "calculator-3d.html", "text/html", NovaDeliver.Store.DOWNLOADS)
        check("5c fake publisher: honest copy → VERIFIED",
            good.state == NovaDeliver.State.VERIFIED && good.locator == File(pubDir, "calculator-3d.html").absolutePath &&
                good.sha256 == NovaDeliver.sha256Hex(srcFile.readBytes()))
        val bad = FakeVerifiedPublisher(pubDir, corrupt = true)
            .publish(srcFile, "calculator-3d.html", "text/html", NovaDeliver.Store.DOWNLOADS)
        check("5d fake publisher: corrupted byte → FAILED (read-back hash catches it)",
            bad.state == NovaDeliver.State.FAILED && bad.locator.isEmpty())
        val viaBytes = FakeVerifiedPublisher(pubDir, corrupt = false)
            .publishBytes("<html>hi</html>".toByteArray(Charsets.UTF_8), "page.html", "text/html", NovaDeliver.Store.DOWNLOADS)
        check("5e publishBytes road → VERIFIED", viaBytes.state == NovaDeliver.State.VERIFIED)
        check("5f deliveryLine: VERIFIED names the folder; FAILED never reads as success",
            NovaDeliver.deliveryLine(good).startsWith("Saved calculator-3d.html to Downloads") &&
                NovaDeliver.deliveryLine(bad).contains("failed") &&
                !NovaDeliver.deliveryLine(bad).startsWith("Saved"))

        // ---------- 6. §3.2 eligibility (NovaDeliver-side pure helpers) ----------
        check("6a actions: nova + user eligible, note not",
            NovaDeliver.messageActionsEligible("nova") && NovaDeliver.messageActionsEligible("user") &&
                !NovaDeliver.messageActionsEligible("note") && !NovaDeliver.messageActionsEligible(""))
        check("6b delete eligibility truth table",
            NovaDeliver.deleteEligibility(busy = true, isRevealTarget = false, exists = true) == "busy" &&
                NovaDeliver.deleteEligibility(busy = false, isRevealTarget = true, exists = true) == "reveal" &&
                NovaDeliver.deleteEligibility(busy = false, isRevealTarget = false, exists = false) == "missing" &&
                NovaDeliver.deleteEligibility(busy = false, isRevealTarget = false, exists = true) == "ok")

        val published = File(tmp, "published.html")
        published.writeText("<html>kept</html>", Charsets.UTF_8)
        val msgs = JSONArray()
            .put(JSONObject().put("id", "m1").put("kind", "user").put("text", "hi"))
            .put(JSONObject().put("id", "m2").put("kind", "nova").put("text", "done")
                .put("deliver", NovaDeliver.receiptJson(good)))
            .put(JSONObject().put("id", "m3").put("kind", "note").put("text", "note"))
        check("6c removeMessageById: missing id removes nothing",
            !NovaDeliver.removeMessageById(msgs, "nope") && msgs.length() == 3)
        check("6d removeMessageById: removes exactly the target, riders die with it",
            NovaDeliver.removeMessageById(msgs, "m2") && msgs.length() == 2 &&
                (0 until msgs.length()).none { msgs.optJSONObject(it)?.optString("id") == "m2" } &&
                (0 until msgs.length()).none { msgs.optJSONObject(it)?.has("deliver") == true })
        check("6e delete never touches the published file",
            published.isFile && published.readText(Charsets.UTF_8) == "<html>kept</html>")

        // ---------- 7. Source pins ----------
        fun src(rel: String): String = File(lane, rel).let { if (it.isFile) it.readText(Charsets.UTF_8) else "" }
        val deliverSrc = src("project/src/com/nova/agent/NovaDeliver.kt")
        val htmlCardSrc = src("project/src/com/nova/agent/NovaHtmlCard.kt")
        val cardsSrc = src("project/src/com/nova/agent/NovaCards.kt")
        check("7a publisher: IS_PENDING dance + receiptFromReadBack mint present",
            deliverSrc.contains("IS_PENDING") && deliverSrc.contains("receiptFromReadBack"))
        check("7b htmlCard sandbox: no JavascriptInterface anywhere",
            !htmlCardSrc.contains("addJavascriptInterface"))
        // BUILD 73 (vc165) FREEZE RE-PIN (2026-11-25, pre-bake;
        // parent sign-off SO-165-3): 7c re-pinned to the engine
        // recipe — set 3's Episode-18 fix deliberately stands
        // domStorageEnabled = true in NovaHtmlCard (DOM storage
        // off was a named root cause of dead interactive pages);
        // file/content access stay off. Same class as SO-ENG-1.
        check("7c htmlCard sandbox: file/content access off + domStorage on (engine recipe)",
            htmlCardSrc.contains("allowFileAccess = false") &&
                htmlCardSrc.contains("allowContentAccess = false") &&
                htmlCardSrc.contains("domStorageEnabled = true") &&
                htmlCardSrc.contains("javaScriptEnabled = true"))
        check("7d install card calls the existing install road",
            cardsSrc.contains("NovaChatDoors.installDownloadedApk(apkName)"))
        check("7e htmlFileName: title slug, fallback page-<ts>",
            NovaDeliver.htmlFileName("<html><head><title>Calculator 3D!</title></head></html>", 42) == "calculator-3d.html" &&
                NovaDeliver.htmlFileName("<html><body>x</body></html>", 42) == "page-42.html")

        println("DeliverFixture: $passes PASS, $failures FAIL")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
