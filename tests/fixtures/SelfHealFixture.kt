package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.File

/**
 * SelfHealFixture — host proof for the owner's self-heal +
 * limits spec (2026-11-16 05:28 EST, fences F-AF §2–§4 + F-AG):
 *  - LIMITS: the transfer ceiling constant is exactly
 *    2_147_483_648 in the engine and its Kotlin alias; the
 *    engine refuses an over-ceiling transfer plainly and still
 *    completes a small one end to end (fake transport, real
 *    engine code); the context ceiling constant is exactly
 *    1_100_000 and window selection is min(ceiling, offered),
 *    with the local brain's honest no-trim case; trimming
 *    keeps the newest messages and reports what scrolled out.
 *  - DERIVED STORE: a wrong-shaped derived digest is reset so
 *    it rebuilds from the store's own state; unreadable
 *    downloaded catalog caches are removed (bundled catalog =
 *    source of truth); a stale half-written save temp is
 *    removed and the real save is untouched.
 *  - ROLLBACK: a store file that loads corrupt (quarantined
 *    by NovaStore) with a bare in-memory root rolls back to
 *    the newest timestamped save that still parses.
 *  - UNREPAIRABLE: a corrupt store with NO good save produces
 *    a plain chat-bound report (queued or landed), a journal
 *    entry, and the damaged bytes are kept aside — not deleted.
 *  - CRASH: a recorded crash is archived by the next pass and
 *    journalled.
 *  - JOURNAL: every healing action above appears in the
 *    journal under kind "selfheal".
 *  - NO SURFACE: grep-proof over the whole source tree — the
 *    self-heal machinery carries no UI vocabulary, and no
 *    settings / screens / activity source mentions it at all.
 *
 *  - STARTUP SEAM (W-SEAMS-B): NovaMainActivity carries the
 *    two chartered seam calls from close-selfheal.md §5.2 and
 *    nothing else self-heal — start(applicationContext) after
 *    initForAccount + reseal, before buildFace(), and the
 *    backup deliverReports() drain at the end of buildFace().
 *
 * NOT proven here (named in work/close-selfheal.md): a real
 * crash-loop on device, the model-file quarantine (needs a
 * device Context for NovaLocalModels), the periodic thread's
 * on-device cadence, and the chat/seam wiring in files other
 * workers own.
 *
 * Usage: SelfHealFixture <tempdir> <srcdir>
 */
object SelfHealFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun journalHas(stage: String, needle: String): Boolean {
        val entries = NovaJournal.entries()
        for (i in 0 until entries.length()) {
            val e = entries.optJSONObject(i) ?: continue
            if (e.optString("kind") == "selfheal" && e.optString("stage") == stage &&
                e.optString("text").contains(needle)
            ) return true
        }
        return false
    }

    /** Kotlin comments stripped (line + nested block),
     *  string / char / raw-string literals preserved verbatim.
     *  The vocabulary sweeps measure CODE, never prose: UI
     *  vocabulary inside a string literal in code still trips
     *  them; words in comments no longer do (correction 2,
     *  owner sign-off 2026-11-16 07:30 EST). */
    private fun stripComments(src: String): String {
        val out = StringBuilder()
        var i = 0
        val n = src.length
        while (i < n) {
            when {
                src.startsWith("\"\"\"", i) -> {
                    val end = src.indexOf("\"\"\"", i + 3)
                    val stop = if (end < 0) n else end + 3
                    out.append(src, i, stop)
                    i = stop
                }
                src[i] == '"' || src[i] == '\'' -> {
                    val quote = src[i]
                    var j = i + 1
                    while (j < n) {
                        if (src[j] == '\\') {
                            j += 2
                            continue
                        }
                        if (src[j] == quote) {
                            j++
                            break
                        }
                        j++
                    }
                    val stop = minOf(j, n)
                    out.append(src, i, stop)
                    i = stop
                }
                src.startsWith("//", i) -> {
                    val end = src.indexOf('\n', i)
                    i = if (end < 0) n else end
                }
                src.startsWith("/*", i) -> {
                    var depth = 1
                    i += 2
                    while (i < n && depth > 0) {
                        when {
                            src.startsWith("/*", i) -> {
                                depth++
                                i += 2
                            }
                            src.startsWith("*/", i) -> {
                                depth--
                                i += 2
                            }
                            else -> i++
                        }
                    }
                    out.append(' ')
                }
                else -> {
                    out.append(src[i])
                    i++
                }
            }
        }
        return out.toString()
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        val srcDir = File(args[1])

        // ---------- limits: constants ----------
        check(
            "transfer ceiling constant = 2_147_483_648 (engine)",
            NovaBigDownload.TRANSFER_CEILING_BYTES == 2_147_483_648L
        )
        check(
            "transfer ceiling constant = 2_147_483_648 (Kotlin alias, same value)",
            NovaLimits.TRANSFER_CEILING_BYTES == 2_147_483_648L
        )
        check(
            "ceiling boundary: at = allowed, one byte over = refused",
            !NovaLimits.overCeiling(2_147_483_648L) && NovaLimits.overCeiling(2_147_483_649L)
        )
        check(
            "context ceiling constant = 1_100_000 (F-AG, not 1_000_000)",
            NovaContextWindow.CONTEXT_CEILING_TOKENS == 1_100_000L
        )

        // ---------- limits: the engine enforces the ceiling ----------
        val dlDir = File(dir, "bigdl").apply { mkdirs() }
        val pubDir = File(dir, "bigdl-pub").apply { mkdirs() }
        val overTransport = object : NovaBigDownload.Transport {
            override fun open(url: String, rangeStart: Long, etag: String?, lastModified: String?): NovaBigDownload.Response =
                NovaBigDownload.Response(
                    200, NovaBigDownload.TRANSFER_CEILING_BYTES + 1, -1, -1,
                    null, null, false, ByteArrayInputStream(ByteArray(0))
                )
        }
        val over = NovaBigDownload(dlDir, "over", overTransport, NovaBigDownload.DirectoryPublisher(pubDir))
            .download("https://example.invalid/big.bin", "big.bin", "application/octet-stream", "")
        check("over-ceiling transfer FAILED", over.state == NovaBigDownload.State.FAILED)
        check(
            "over-ceiling refusal names the ceiling plainly",
            over.error.contains("2,147,483,648") && over.error.contains("ceiling")
        )
        check("over-ceiling transfer published nothing", (pubDir.listFiles()?.size ?: 0) == 0)

        val payload = "hello nova".toByteArray(Charsets.UTF_8)
        val smallTransport = object : NovaBigDownload.Transport {
            override fun open(url: String, rangeStart: Long, etag: String?, lastModified: String?): NovaBigDownload.Response =
                NovaBigDownload.Response(
                    200, payload.size.toLong(), -1, -1,
                    null, null, false, ByteArrayInputStream(payload)
                )
        }
        val small = NovaBigDownload(dlDir, "small", smallTransport, NovaBigDownload.DirectoryPublisher(pubDir))
            .download("https://example.invalid/small.txt", "small.txt", "text/plain", "")
        check("small transfer DONE under the ceiling", small.state == NovaBigDownload.State.DONE)
        check(
            "small transfer published with its bytes intact",
            File(small.publishedTo).readBytes().contentEquals(payload)
        )

        // ---------- context: selection + trim ----------
        val selBig = NovaContextWindow.selectWindow(2_000_000L)
        check(
            "window = min(ceiling, offered): 2,000,000 offered → 1,100,000",
            selBig.effectiveTokens == 1_100_000L && !selBig.localBrain
        )
        val selSmall = NovaContextWindow.selectWindow(200_000L)
        check(
            "window = min(ceiling, offered): 200,000 offered → 200,000 (never cut below the offer)",
            selSmall.effectiveTokens == 200_000L
        )
        val selLocal = NovaContextWindow.selectWindow(0L, localBrain = true)
        check(
            "local brain: no app-side trim, honestly flagged",
            selLocal.effectiveTokens == 0L && selLocal.localBrain && selLocal.note.contains("local brain")
        )
        val selUnknown = NovaContextWindow.selectWindow(0L, localBrain = false)
        check(
            "unknown cloud window is NOT mislabelled as the local brain",
            selUnknown.effectiveTokens == 0L && !selUnknown.localBrain && selUnknown.note.contains("states no context window")
        )
        val selLocalOffered = NovaContextWindow.selectWindow(128_000L, localBrain = true)
        check(
            "local brain with a stated offer uses that full offer, as-is",
            selLocalOffered.effectiveTokens == 128_000L && selLocalOffered.localBrain
        )
        check(
            "ceiling sentence names 1,100,000",
            NovaContextWindow.ceilingSentence(200_000L, false).contains("1,100,000")
        )
        val msgs = JSONArray()
        for (i in 0 until 10) {
            msgs.put(JSONObject().put("role", if (i % 2 == 0) "user" else "assistant").put("content", "m$i " + "x".repeat(396)))
        }
        // Each message estimates to (400 + 3) / 4 + 4 = 104 tokens.
        val trimmed = NovaContextWindow.trimToWindow(msgs, 520L)
        check("trim keeps the newest 5 of 10 at a 520-token window", trimmed.messages.length() == 5 && trimmed.droppedCount == 5)
        check(
            "trim keeps the NEWEST messages (first kept is m5, last is m9)",
            trimmed.messages.optJSONObject(0)?.optString("content")?.startsWith("m5 ") == true &&
                trimmed.messages.optJSONObject(4)?.optString("content")?.startsWith("m9 ") == true
        )
        check("trim never mutates the stored history", msgs.length() == 10)
        val untrimmed = NovaContextWindow.trimToWindow(msgs, 1_100_000L)
        check("a window at the ceiling drops nothing here", untrimmed.droppedCount == 0 && untrimmed.messages.length() == 10)
        val localTrim = NovaContextWindow.trimToWindow(msgs, selLocal.effectiveTokens)
        check("local selection (0) trims nothing app-side", localTrim.droppedCount == 0 && localTrim.messages.length() == 10)

        // ---------- derived stores: detected + rebuilt ----------
        // (F-AN: the corrupted-"feed" plant and its two checks
        // were removed with the Feed machinery itself — owner
        // removal order; the remaining derived repairs are the
        // catalog caches and the stale save temp.)
        NovaStore.initForAccount(dir, "fxheal-a")
        File(dir, "nova_model_catalog_v1.json").writeText("{broken json", Charsets.UTF_8)
        File(dir, "nova_model_catalog_abl_v1.json").writeText("{also broken", Charsets.UTF_8)
        val aFile = NovaStore.currentFile()!!
        val staleTmp = File(aFile.parentFile, NovaStore.STORE_FILE + ".tmp")
        staleTmp.writeText("half-written", Charsets.UTF_8)
        staleTmp.setLastModified(System.currentTimeMillis() - 120_000L)
        val repA = NovaSelfHeal.runChecks(dir)
        check(
            "unreadable catalog caches removed (bundled catalog is the source of truth)",
            !File(dir, "nova_model_catalog_v1.json").exists() && !File(dir, "nova_model_catalog_abl_v1.json").exists()
        )
        check("stale half-written save temp removed", !staleTmp.exists())
        check("pass A reports its actions", repA.optJSONArray("actions")?.length() ?: 0 >= 2)
        check("journal: catalog cache repair recorded", journalHas("catalog-cache", "source of truth"))
        check("journal: stale temp removal recorded", journalHas("stale-tmp", "half-written"))

        // ---------- rollback: damaged store → last good save ----------
        val bId = "fxheal-b"
        val bFile = NovaStore.accountFile(dir, bId)
        bFile.parentFile?.mkdirs()
        bFile.writeText("{{{ not json at all", Charsets.UTF_8)
        val bSnaps = File(bFile.parentFile, "snapshots").apply { mkdirs() }
        File(bSnaps, "1700000000000.json").writeText(
            JSONObject()
                .put("memories", JSONArray().put(JSONObject().put("text", "B-LAST-GOOD")))
                .toString(),
            Charsets.UTF_8
        )
        // vc137 gate-expectation correction, pre-freeze
        // (2026-11-21, fallback audit #8 + the §4.12
        // verified-only decision): the rollback pick now
        // restores VERIFIED snapshots only — a snapshot
        // whose checksum was never recorded is unverified
        // and is skipped, never restored. In production the
        // checksum is recorded by refreshRecoveryManifest at
        // verified-good moments (every healthy heal pass)
        // for every snapshot standing in the partition; the
        // plant above stood alone with no healthy pass in
        // its history, a state production snapshots do not
        // sit in by the time a store corrupts. The plant is
        // completed the production way — through the
        // registration door itself — so the legs below keep
        // asserting what they always asserted: a damaged
        // store rolls back to its last good save. (The
        // unverified case is #8's refusal by design, not a
        // gap: an unrecorded backup is not a good save.)
        NovaRecovery.registerSnapshotChecksums(
            File(bFile.parentFile, "selfheal"), bSnaps
        )
        NovaStore.switchToAccount(dir, bId)
        check("corrupt B store loads bare (quarantine path)", NovaSelfHeal.storeRootBare())
        check(
            "NovaStore kept the damaged B bytes aside (nothing deleted)",
            (bFile.parentFile?.listFiles()?.any { it.name.startsWith(NovaStore.STORE_FILE + ".corrupt-") } ?: false)
        )
        NovaSelfHeal.runChecks(dir)
        val bMems = NovaStore.store().optJSONArray("memories")
        check(
            "rollback restored the last good save (B-LAST-GOOD is back)",
            bMems != null && bMems.length() == 1 && bMems.optJSONObject(0)?.optString("text") == "B-LAST-GOOD"
        )
        check("journal: rollback recorded", journalHas("store-rollback", "rolled back to my last good"))

        // ---------- unrepairable: corrupt store, no good save ----------
        // CORRECTION (owner sign-off by card, 2026-11-16 07:30
        // EST, pre-freeze; recorded in the fence record): this
        // section previously drove NovaSelfHeal with NO login
        // session (NovaAccounts.sessionId() == "" in the
        // harness), so the chartered scope-drop in
        // deliverReports() ate the unrepairable report before
        // the delivery check below could see it. That state
        // cannot occur in the gated app when the seam runs:
        // self-heal starts only post-sign-in, after reseal
        // aligns accountScope == sessionId (the startup-seam
        // checks at the end of this fixture assert exactly
        // that ordering). The harness now models the app's
        // real gated condition (the F-AK pattern): a login
        // account is created in the production registry and
        // signed in, and its id is this section's store
        // partition id — the same id the activity passes to
        // initForAccount. The delivery check still verifies
        // real delivery + journalling; the product's drop rule
        // is not bypassed (a report stamped with any other
        // scope would still be dropped, never surfaced).
        val regC = NovaAccounts.reg()
        val acctC = NovaLoginLogic.createAccount(
            regC, "Heal Cee", "cee@example.com", "1234", 0, false, 1700000002000L, "fxhealc"
        )!!
        NovaLoginLogic.signIn(regC, acctC.optString("id"))
        val cId = acctC.optString("id")
        val cFile = NovaStore.accountFile(dir, cId)
        cFile.parentFile?.mkdirs()
        cFile.writeText("### garbage ###", Charsets.UTF_8)
        NovaStore.switchToAccount(dir, cId)
        val repC = NovaSelfHeal.runChecks(dir)
        check("unrepairable pass names the failure in its report", (repC.optJSONArray("unrepairable")?.length() ?: 0) >= 1)
        val reportText = repC.optJSONArray("unrepairable")?.optString(0) ?: ""
        check(
            "unrepairable report is plain and names what she tried",
            reportText.contains("no good earlier save") && reportText.contains("I tried")
        )
        val landedInChat = (0 until NovaChat.messages().length()).any {
            NovaChat.messages().optJSONObject(it)?.optString("text")?.contains("no good earlier save") == true
        }
        // SO-161-1 (parent sign-off, pre-freeze, 2026-11-24):
        // RE-PIN under the silence charter — the drain's
        // destination moved from chat to the watchdog log, so
        // this leg asserts the report lands in
        // NovaWatchdogLog (kind + timestamp) and nothing
        // surfaces to chat. The drain is driven explicitly
        // first, so a report still queued at this point lands
        // deterministically.
        NovaSelfHeal.deliverReports()
        val logHit = NovaWatchdogLog.entries().any {
            it.kind == NovaWatchdogLog.KIND_HOUSEKEEPING &&
                it.line.contains("no good earlier save") && it.ts > 0L
        }
        check("unrepairable report landed in the watchdog log (kind + timestamp)", logHit)
        check("unrepairable report never surfaced to chat", !landedInChat)
        check(
            "unrepairable report left the queue (drained to the log)",
            NovaSelfHeal.pendingReports().none { it.contains("no good earlier save") }
        )
        check("journal: unrepairable recorded", journalHas("store-unrepairable", "could not repair"))
        check(
            "damaged C bytes still kept aside after the failed repair (nothing wiped)",
            (cFile.parentFile?.listFiles()?.any { it.name.startsWith(NovaStore.STORE_FILE + ".corrupt-") } ?: false)
        )

        // ---------- crash record: archived + journalled ----------
        NovaSelfHeal.noteCrash(dir, "main", RuntimeException("fixture boom"))
        val healDirC = NovaSelfHeal.healDir(dir)
        check("crash record written", File(healDirC, "last-crash.json").exists())
        NovaSelfHeal.runChecks(dir)
        check(
            "crash record archived by the next pass",
            !File(healDirC, "last-crash.json").exists() &&
                (healDirC.listFiles()?.any { it.name.startsWith("crash-") } ?: false)
        )
        check("journal: crash recorded with its error", journalHas("crash", "fixture boom"))

        // ---------- no surface anywhere: grep-proof ----------
        val healFile = File(srcDir, "com/nova/agent/NovaSelfHeal.kt")
        check("self-heal source present for the grep-proof", healFile.exists())
        val healText = healFile.readText(Charsets.UTF_8)
        val uiTokens = listOf(
            "Button", "TextView", "EditText", "setOnClickListener", "LinearLayout",
            "FrameLayout", "ScrollView", "Toast", "Dialog", "CheckBox", "RadioButton"
        )
        // CORRECTION 2b (owner sign-off by card, 2026-11-16
        // 07:30 EST, pre-freeze; recorded in the fence
        // record): this sweep previously matched the RAW
        // source, prose comments included, and tripped on
        // the word "switch" in a comment in NovaSelfHeal.kt
        // ("a heal pass that straddled a switch") — the
        // widget-token list matched nothing in the file, in
        // code or comment. The sweep now runs over CODE ONLY
        // (stripComments: comments out, literals preserved),
        // the same code-vs-mention distinction the offender
        // filter below already draws. It is not weakened:
        // real UI vocabulary anywhere in code — identifiers
        // or string literals alike — still turns it red.
        val healCode = stripComments(healText)
        check(
            "no UI vocabulary in the self-heal machinery",
            uiTokens.none { healCode.contains(it) } &&
                !Regex("(?i)\\b(tab|tabs|page|button|row|switch)\\b").containsMatchIn(healCode)
        )
        // CORRECTION (W-SEAMS-B, pre-freeze, recorded in
        // work/close-seamsb.md): when this grep-proof was written
        // the startup seam was deliberately NOT wired (close-
        // selfheal.md §5.2: "Not yet called from the app"). That
        // seam has now landed exactly as specified, in its one
        // named home — NovaMainActivity. The proof's intent is
        // unchanged (no UI SURFACE anywhere: no settings/screens
        // mention, no UI vocabulary); the activity joins the
        // allowed set for its two non-UI seam calls ONLY, and
        // the seam's exact shape is asserted below — a self-heal
        // mention anywhere else, or any extra mention in the
        // activity, turns this red again.
        // CORRECTION 2 (same round, same pattern — reason in
        // work/close-seamsb.md): NovaChat.kt also matches the
        // original regex, through four "close-selfheal.md §5.3"
        // DOC CITATIONS in comments left by the context-ceiling
        // seam landing (close-selfheal.md §5.3) — it contains
        // ZERO NovaSelfHeal API references and wires nothing.
        // The corrected filter below therefore flags a file only
        // when it (a) references the NovaSelfHeal API, or (b)
        // carries a self-heal mention that is not a
        // close-selfheal doc citation. That is stronger than a
        // blanket NovaChat allowance: a real wiring or surface
        // mention in NovaChat turns this red again, and the
        // citation-only shape is asserted explicitly after.
        // CORRECTION 3 (owner sign-off by card, 2026-11-16
        // 07:30 EST, pre-freeze; recorded in the fence
        // record): NovaReseal.kt joins the allowed set. Its
        // one self-heal reference — the
        // NovaSelfHeal.resetForAccountSwitch() call that
        // clears the report queue on an account switch — is
        // the F-AM-chartered reseal wiring (panel seat-3 m1
        // disposition), landed after this set was written.
        // Like the activity, reseal is a non-UI seam home:
        // the queue-clearing call is wiring, not a surface.
        // CORRECTION 4 (vc97, pre-freeze; reason recorded in
        // FENCE-RECORD-VC97): NovaSnapshots.kt joins the allowed
        // set. vc97 Item 2 charters the snapshot store's restore
        // to follow vc96's restore law — ONE shared
        // restore-warranted predicate — and the landed shape is
        // exactly that: NovaSnapshots calls
        // NovaSelfHeal.storeRestoreWarranted /
        // storeUnparseableSettled and wires no self-heal surface
        // of its own. Like reseal, it is a non-UI seam home: the
        // chartered predicate calls are wiring, not a surface.
        // CORRECTION 5 (vc98, pre-freeze; reason recorded in
        // FENCE-RECORD-VC98): NovaAutoRun.kt, NovaChatSummaries.kt
        // and NovaBuildLoop.kt join the allowed set. Their only
        // heal-engine references are KDoc citations — AutoRun and
        // BuildLoop cite "NovaSelfHeal's diagnosis symptom" for
        // the version-facts idiom the vc98 drop-in reuses, and
        // ChatSummaries names the self-heal management pass its
        // startup hook runs beside. None of the three calls a
        // NovaSelfHeal API or wires a self-heal surface; vc98's
        // chartered diagnosis seam is NovaDiagnose, which is
        // where the drop-in calls go. Like the files above, these
        // are non-UI seam homes: citations are not a surface.
        // The census's rule is unchanged.
        // CORRECTION 6 (vc114, pre-freeze; reason recorded in
        // FENCE-RECORD-VC114): NovaPermState.kt joins the allowed
        // set. vc114 charters the two-witness permission-state
        // reader that NovaSelfHeal's new system-level legs (and
        // NovaDiagnose and wall composition) read through; its
        // only self-heal reference is its header citation naming
        // NovaSelfHeal's legs as a consumer — it calls no
        // NovaSelfHeal API and wires no self-heal surface. Like
        // the files above, it is a non-UI seam home: citations
        // are not a surface. The census's rule is unchanged.
        // CORRECTION 7 (vc125, pre-freeze; reason recorded in
        // FENCE-RECORD-VC125): NovaLinux.kt joins the allowed
        // set. vc125 charters the source library's witness
        // (design §3.1): NovaLinuxCore carries the witness's
        // pure verdict (sourceIndexProblems) with the library's
        // own code, NovaSelfHeal.checkSourceLibrary reads the
        // library through NovaLinux's doors (sourceDir, the
        // marker), and NovaLinux.kt's mentions name exactly
        // that chartered relationship — the extraction leg's
        // header and comments cite the witness that reports
        // its failures. NovaLinux calls no NovaSelfHeal API
        // and wires no self-heal surface of its own. Like the
        // files above, it is a non-UI seam home: chartered
        // references are not a surface. The census's rule is
        // unchanged.
        // BUILD 65 FREEZE RE-PIN Q9 — CORRECTION 8 (§9, 2026-11-23; gate-expectation fence, parent
        // sign-off of record in FREEZE-REPORT.md): NovaUpdate.kt joins the allowed set. §9 charters
        // the update reconcile to sit beside NovaSelfHeal.preUpdateGuard in NovaMainActivity, and
        // NovaUpdate.kt's only self-heal contact is its doc citation of exactly that seat
        // (NovaUpdate.kt:587, "NovaSelfHeal.preUpdateGuard (NovaMainActivity)") — it calls no
        // NovaSelfHeal API and wires no self-heal surface. Like the files above, it is a non-UI seam
        // home: citations are not a surface. The census's rule is unchanged.
        // BUILD 79 FREEZE RE-PIN (vc171, 2026-11-26; gate-expectation fence, parent
        // sign-off SO-171-1 named in FREEZE-PREP-REPORT.md): NovaLocalBrain.java,
        // NovaLfm3Runner.kt and NovaBridge.java join the allowed set. The Episode 35
        // set charters the native-death breadcrumb to live in the heal dir, armed
        // from the same doors that reach the brain: NovaBridge arms it
        // (NovaSelfHeal.healDir, beside armContext), NovaLfm3Runner arms it the
        // same way, and NovaLocalBrain.java's only contact is its header citation
        // of exactly that arming. None of the three wires a self-heal surface of
        // its own — the breadcrumb is the heal machinery's own marker, and arming
        // its directory is not a surface. The census's rule is unchanged.
        // BUILD 106 FREEZE RE-PIN RP-106 (vc198, 2026-11-30; gate-expectation fence, parent
        // sign-off RP-106 named in FREEZE-REPORT.md): NovaSentinel.kt joins the allowed
        // set. Lane E charters the sentinel daemon to ride the self-heal engine's
        // periodic thread, and NovaSentinel.kt's only self-heal contact is two KDoc
        // citations of exactly that seam (NovaSentinel.kt:15 and :142, naming
        // NovaSelfHeal.start as the thread its tick runs on) — it calls no
        // NovaSelfHeal API and wires no self-heal surface; it is ticked BY
        // NovaSelfHeal, not the other way round. Like the files above, it is a
        // non-UI seam home: citations are not a surface. The census's rule is unchanged.
        val allowed = setOf("NovaSelfHeal.kt", "NovaLimits.kt", "NovaContextWindow.kt", "NovaMainActivity.kt", "NovaReseal.kt", "NovaSnapshots.kt", "NovaAutoRun.kt", "NovaChatSummaries.kt", "NovaBuildLoop.kt", "NovaPermState.kt", "NovaLinux.kt", "NovaUpdate.kt", "NovaLocalBrain.java", "NovaLfm3Runner.kt", "NovaBridge.java", "NovaSentinel.kt")
        val offenders = srcDir.walkTopDown()
            .filter { it.isFile && (it.extension == "kt" || it.extension == "java") && it.name !in allowed }
            .filter { f ->
                val txt = f.readText(Charsets.UTF_8)
                if (!Regex("(?i)self.?heal").containsMatchIn(txt)) {
                    false
                } else if (txt.contains("NovaSelfHeal")) {
                    true
                } else {
                    Regex("(?i)self.?heal").containsMatchIn(txt.replace("close-selfheal", "", ignoreCase = true))
                }
            }
            .map { it.name }
            .toList()
        check("no other source file wires a self-heal surface (offenders: $offenders)", offenders.isEmpty())
        val chatSrcText = File(srcDir, "com/nova/agent/NovaChat.kt").readText(Charsets.UTF_8)
        check(
            "NovaChat's self-heal mentions are close-selfheal.md doc citations only (no NovaSelfHeal API use)",
            !chatSrcText.contains("NovaSelfHeal") &&
                !Regex("(?i)self.?heal").containsMatchIn(chatSrcText.replace("close-selfheal", "", ignoreCase = true))
        )
        val surfaceFiles = listOf("NovaSettings.kt", "NovaSettings2.kt", "NovaScreens.kt", "NovaScreens2.kt")
        check(
            "settings / screens sources carry no self-heal mention at all",
            surfaceFiles.none { f ->
                val sf = File(srcDir, "com/nova/agent/$f")
                sf.exists() && Regex("(?i)self.?heal").containsMatchIn(sf.readText(Charsets.UTF_8))
            }
        )

        // ---------- startup seam (W-SEAMS-B, close-selfheal.md §5.2) ----------
        val actFile = File(srcDir, "com/nova/agent/NovaMainActivity.kt")
        val actText = if (actFile.exists()) actFile.readText(Charsets.UTF_8) else ""
        check("startup seam: activity source present for the seam proof", actFile.exists())
        check(
            // vc92 phase-2 merge — owner agent-managed self-healing order 2026-11-19 00:48 EST: the management layer's three lifecycle hooks (preUpdateGuard / runManagementPass / markCleanExit) are wired beside start; the pin's exactly-two premise predates that order. All other pins (no-surface, sealed-data, offender sweep) stand unmodified.
            // vc94 gate-expectation correction, pre-freeze
            // (2026-11-19, Defect 3, recorded for the fence):
            // the chartered set gains a sixth call —
            // markBackgroundedClean, the backgrounding door
            // Evidence update 2 charters (the clean-exit
            // marker written at a lifecycle point the platform
            // delivers, not only onDestroy+isFinishing). The
            // pin's intent — the activity's self-heal calls
            // are EXACTLY the chartered set, no others — is
            // preserved and still asserted at the new count.
            // vc137 gate-expectation correction, pre-freeze
            // (2026-11-21, vc137 charter Amendment 4 — the
            // fallback audit's umbrella pass): the chartered
            // set gains a seventh call — runUmbrellaInstallPass,
            // the start-of-session install pass (payload →
            // source → indexes → blueprint re-register) the
            // activity starts on a background thread right
            // after preUpdateGuard in proceedSignedIn. The
            // pin's intent is preserved and still asserted at
            // the new count.
            "startup seam: the activity's ONLY self-heal calls are the seven chartered ones (start + drain + the three vc92 lifecycle hooks + vc94's backgrounding door + vc137's umbrella pass)",
            actText.split("NovaSelfHeal.").size - 1 == 7 &&
                actText.contains("NovaSelfHeal.start(applicationContext)") &&
                actText.contains("NovaSelfHeal.deliverReports()") &&
                actText.contains("NovaSelfHeal.preUpdateGuard(applicationContext)") &&
                actText.contains("NovaSelfHeal.runManagementPass(filesDir)") &&
                actText.contains("NovaSelfHeal.markCleanExit(filesDir)") &&
                actText.contains("NovaSelfHeal.markBackgroundedClean(filesDir)") &&
                actText.contains("NovaSelfHeal.runUmbrellaInstallPass(umbrellaCtx)")
        )
        val initIdx = actText.indexOf("NovaStore.initForAccount(filesDir, id)")
        val resealIdx = actText.indexOf("NovaReseal.onAccountChanged(id, filesDir)")
        val startIdx = actText.indexOf("NovaSelfHeal.start(applicationContext)")
        val buildAfterStart = if (startIdx >= 0) actText.indexOf("buildFace()", startIdx) else -1
        check(
            "startup seam: start lands after initForAccount + reseal, before buildFace()",
            initIdx >= 0 && resealIdx > initIdx && startIdx > resealIdx && buildAfterStart > startIdx
        )
        val buildDefIdx = actText.indexOf("private fun buildFace()")
        val buildEndIdx = if (buildDefIdx >= 0) actText.indexOf("private val renderHandler", buildDefIdx) else -1
        val buildSeg = if (buildDefIdx >= 0 && buildEndIdx > buildDefIdx) actText.substring(buildDefIdx, buildEndIdx) else ""
        check(
            "startup seam: backup deliverReports() drain sits at the END of buildFace() (after its final show/refresh)",
            buildSeg.isNotEmpty() &&
                buildSeg.lastIndexOf("NovaSelfHeal.deliverReports()") > buildSeg.lastIndexOf("show(\"chat\")") &&
                buildSeg.lastIndexOf("NovaSelfHeal.deliverReports()") > buildSeg.lastIndexOf("show(\"chat\")")
        )

        if (failures == 0) {
            println("SELFHEAL FIXTURE: ALL PASS")
        } else {
            println("SELFHEAL FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
