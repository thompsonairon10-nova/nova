package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * Ep35FixFixture — host proof for the EPISODE 35 FIX lane
 * (2026-11-26: build 78 "keeps on closing" ~10 s after open;
 * the owner's own discriminator, run live on 78: idle she
 * stays running and does NOT crash — when he TYPES, the turn
 * starts, then it stops: "she's hitting something").
 *
 * Settled cause (two read-only audits, nova-ep35-audit +
 * nova-ep35-audit2): her local brain is in-process JNI —
 * NovaLocalBrain loads libnova_llama.so and calls
 * nativeGenerate on a background executor, loading a 508 MiB
 * GGUF per generate on his ~3.6 GB Galaxy A16. A native fault
 * is a signal, not a Throwable: the process dies, Android
 * shows the "app has a bug" dialog, her Java crash recorder
 * writes nothing, and the next start reports "did not shut
 * down cleanly (recorded crashes: 0)". First door: a plain
 * TYPED turn that falls back to the local leg (NovaChat →
 * NovaFallback.engineAnswer → NovaBridge.localBrainStart);
 * the cron-reconcile path reaches the same leg unprompted.
 *
 * The fix, all inside the choke point every door funnels
 * through (NovaLocalBrain) plus its two pure seams:
 *  G — THE HEADROOM GATE (NovaLocalBrain.headroomRefusal,
 *      pure): priced on the model's real bytes against the
 *      moment's free memory (≈1.5× peak, from the observed
 *      59 MB idle → ~800 MB working), a class rule (a model
 *      over half of total RAM never runs), a starving floor,
 *      and unreadable-memory-fits-nothing. No model names.
 *  B — THE BREADCRUMB (NovaRecovery's heal-dir marker, pure):
 *      written before the native call, cleared when it
 *      returns; a standing marker at an unclean start is
 *      consumed into the named native-death record line.
 *  R — THE REASON FLOW (NovaFallback.noteGateRefusal /
 *      takeGateRefusal, pure): a gate refusal's plain
 *      sentence is recorded off the FAILED job and consumed
 *      once by fbUnavailableText, so the exhausted-chain
 *      answer names the true reason.
 *  S — THE WIRING (source pins over the tree passed as
 *      args[1]): the gate + single flight + breadcrumb stand
 *      at every door, the typed-turn chain reaches the gated
 *      leg end to end, and the door census holds — no file
 *      outside NovaBridge / NovaLfm3Runner calls a generate
 *      door, and no file but NovaLocalBrain loads the engine.
 *      Run against the pristine vc170 tree, the new-wiring
 *      pins (S1–S10) fail: that is the red-on-base proof.
 *  N — NO SNAPSHOTS (the charter extension, owner's word
 *      2026-11-26 06:08 EST "Do it", on his "No snapshot"):
 *      a guarded call, a build-loop job and a diagnosis each
 *      run end to end and create ZERO snapshots; the take
 *      census leaves no qualified NovaSnapshots.take call
 *      anywhere in production — the facility's one standing
 *      take is its own unqualified pre-restore safety take
 *      inside NovaSnapshots (N4a/N4b);
 *      the cadence gate and the LD-3 mints are gone from the
 *      source; her carried work-loop text (in
 *      quality/unified-loop.md, between the OF-RECORD
 *      markers) matches the owner's of-record file
 *      (args[2]) byte for byte; no carried doc still names
 *      the removed snapshot steps. On the pristine vc170
 *      tree every N check fails: the red-on-base proof.
 *  D — ROLLBACK FULL DETAILS (owner order 2026-11-26: the
 *      approved form): every save's detail view renders the
 *      eight fields its record holds and marks the missing
 *      ones "not recorded" (D1); last-done derives from the
 *      journal inside the save's own body (D2); an archive
 *      snapshot's belongs-to derives from its recorded name
 *      family (D3); the Rollback list carries a save's
 *      why/belongs from the snapshot-meta sidecar recorded
 *      at save time, and deleting the save drops its meta
 *      (D4); the pages + store wiring is pinned by source
 *      (D5). On the pristine vc170 tree the D5 pins fail:
 *      the red-on-base proof.
 */
object Ep35FixFixture {

    private var pass = 0
    private var fail = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            pass++
            println("PASS: $name")
        } else {
            fail++
            println("FAIL: $name")
        }
    }

    private fun check(name: String, cond: Boolean, detail: String) {
        if (cond) {
            pass++
            println("PASS: $name")
        } else {
            fail++
            println("FAIL: $name — $detail")
        }
    }

    // The shipped ladder pin's real bytes (NovaLocalModels).
    private const val LADDER = 532_517_120L
    // His phone class: ~3.6 GiB total as MemoryInfo reports it,
    // ~1.4 GB free at rest (his Running services shot).
    private const val HIS_TOTAL = 3_900_000_000L
    private const val HIS_FREE_REST = 1_400_000_000L
    private const val NEED_LADDER = LADDER + LADDER / 2 // 798,775,680

    private fun gateSection() {
        // His phone, at rest, the ladder model: the designed
        // use — allowed.
        check("G1 his phone at rest allows the ladder model",
            NovaLocalBrain.headroomRefusal(HIS_TOTAL, HIS_FREE_REST, LADDER) == null)
        // His phone under load (the fatal morning's shape: a
        // due job + her Linux + the heal pass): refused, with
        // the moment sentence.
        val loaded = NovaLocalBrain.headroomRefusal(HIS_TOTAL, 500_000_000L, LADDER)
        check("G2 loaded moment refuses the ladder model",
            loaded != null && loaded.contains("right now") && loaded.contains("free memory"),
            "got: $loaded")
        // The boundary itself: exactly enough free memory is
        // enough; one byte less is a refusal.
        check("G3a free == need allows",
            NovaLocalBrain.headroomRefusal(HIS_TOTAL, NEED_LADDER, LADDER) == null)
        check("G3b free == need - 1 refuses",
            NovaLocalBrain.headroomRefusal(HIS_TOTAL, NEED_LADDER - 1, LADDER) != null)
        // The class rule: the 4B pin's bytes on his phone —
        // refused by class whatever the moment says.
        val cls = NovaLocalBrain.headroomRefusal(HIS_TOTAL, HIS_FREE_REST, 2_740_937_888L)
        check("G4 a model over half of total RAM is refused by class",
            cls != null && cls.contains("bigger than this phone can carry"),
            "got: $cls")
        // A roomy phone carries the ladder model easily, and
        // the 2B under a genuinely free moment.
        check("G5 roomy phone allows the ladder model",
            NovaLocalBrain.headroomRefusal(8_589_934_592L, 5_000_000_000L, LADDER) == null)
        check("G6 roomy phone + free moment allows the 2B",
            NovaLocalBrain.headroomRefusal(8_589_934_592L, 5_000_000_000L, 1_280_835_840L) == null)
        // Unreadable memory fits nothing (the fbRamFit rule).
        val unread = NovaLocalBrain.headroomRefusal(0L, 0L, LADDER)
        check("G7a unreadable total refuses",
            unread != null && unread.contains("couldn't read"), "got: $unread")
        check("G7b unreadable free refuses",
            NovaLocalBrain.headroomRefusal(HIS_TOTAL, 0L, LADDER) != null)
        // The starving floor: even a small model does not
        // start when the system is already starving.
        check("G8 the 256 MiB floor refuses a small model on a starving phone",
            NovaLocalBrain.headroomRefusal(HIS_TOTAL, 200_000_000L, 100_000_000L) != null)
        // No file, no load: the gate never speaks for a
        // missing model — the caller's own failure names it.
        check("G9 zero/negative model bytes are not the gate's refusal",
            NovaLocalBrain.headroomRefusal(HIS_TOTAL, HIS_FREE_REST, 0L) == null &&
                NovaLocalBrain.headroomRefusal(HIS_TOTAL, HIS_FREE_REST, -5L) == null)
        // The LiteRT pin class on his phone: over half of
        // total RAM — refused by class, matching the house
        // 8 GB band for that tier (fbRamFit).
        check("G10 the 2.6 GB LiteRT pin is refused by class on his phone",
            NovaLocalBrain.headroomRefusal(HIS_TOTAL, HIS_FREE_REST, 2_588_147_712L) != null)
        // Same bytes, same verdict, any phone: a big phone
        // with a starving moment still refuses the ladder.
        check("G11 a starving moment refuses on a big phone too",
            NovaLocalBrain.headroomRefusal(12_884_901_888L, 300_000_000L, LADDER) != null)
    }

    private fun breadcrumbSection(scratch: File) {
        val heal = File(scratch, "heal")
        heal.mkdirs()
        val marker = File(heal, NovaRecovery.NATIVE_MARKER_FILE)
        check("B1 no marker -> no record, even at an unclean start",
            NovaRecovery.consumeNativeGenerateMarker(heal, true) == null)
        NovaRecovery.noteNativeGenerateStart(heal, "Qwen3.5-0.8B-Q4_K_M.gguf", "text", 1_000L)
        check("B2 a generate start writes the marker",
            marker.isFile && marker.readText(Charsets.UTF_8).contains("Qwen3.5-0.8B-Q4_K_M.gguf"))
        NovaRecovery.noteNativeGenerateEnd(heal)
        check("B3 a returned generate clears the marker",
            !marker.exists() && NovaRecovery.consumeNativeGenerateMarker(heal, true) == null)
        // A generate in flight at a clean backgrounding: the
        // marker is a leftover, cleared without a record.
        NovaRecovery.noteNativeGenerateStart(heal, "Qwen3.5-0.8B-Q4_K_M.gguf", "text", 2_000L)
        check("B4 a clean start clears a standing marker silently",
            NovaRecovery.consumeNativeGenerateMarker(heal, false) == null && !marker.exists())
        // The death itself: marker standing at an unclean
        // start becomes the named record, once.
        NovaRecovery.noteNativeGenerateStart(heal, "Qwen3.5-0.8B-Q4_K_M.gguf", "text", 3_000L)
        val line = NovaRecovery.consumeNativeGenerateMarker(heal, true)
        check("B5 an unclean start converts the marker into the named record",
            line != null && line.contains("Qwen3.5-0.8B-Q4_K_M.gguf") &&
                line.contains("text door") && line.contains("native crash") &&
                !marker.exists(),
            "got: $line")
        check("B6 the record is never carried twice",
            NovaRecovery.consumeNativeGenerateMarker(heal, true) == null)
        // A corrupt marker still names the road — no model or
        // door is invented for it.
        marker.writeText("not json {", Charsets.UTF_8)
        val corrupt = NovaRecovery.consumeNativeGenerateMarker(heal, true)
        check("B7 a corrupt marker still names the road, inventing nothing",
            corrupt != null && corrupt.contains("native crash") &&
                !corrupt.contains("Qwen") && !marker.exists(),
            "got: $corrupt")
        // The line's generic form (no marker fields at all).
        val generic = NovaRecovery.nativeDeathLine("", "")
        check("B8 the generic line names the road without a model",
            generic.contains("on-phone brain") && generic.contains("native crash"))
    }

    private fun reasonSection() {
        check("R1 nothing recorded -> nothing spoken",
            NovaFallback.takeGateRefusal(System.currentTimeMillis()) == null)
        NovaFallback.noteGateRefusal("My on-phone brain is too heavy for this phone right now.")
        val now = System.currentTimeMillis()
        check("R2 a fresh refusal is spoken once",
            NovaFallback.takeGateRefusal(now) ==
                "My on-phone brain is too heavy for this phone right now.")
        check("R3 and only once",
            NovaFallback.takeGateRefusal(now) == null)
        NovaFallback.noteGateRefusal("stale refusal")
        check("R4 a stale refusal (past two minutes) is never spoken",
            NovaFallback.takeGateRefusal(now + 121_000L) == null)
    }

    private fun src(tree: File, name: String): String =
        File(tree, "project/src/com/nova/agent/$name").readText(Charsets.UTF_8)

    private fun sourceSection(args: Array<String>) {
        val tree = File(args.getOrElse(1) { "." })
        val brain = src(tree, "NovaLocalBrain.java")
        val recovery = src(tree, "NovaRecovery.kt")
        val heal = src(tree, "NovaSelfHeal.kt")
        val fallback = src(tree, "NovaFallback.kt")
        val bridge = src(tree, "NovaBridge.java")
        val runner = src(tree, "NovaLfm3Runner.kt")
        val gate = src(tree, "NovaLfm3ToolcallGate.kt")
        val chat = src(tree, "NovaChat.kt")

        check("S1 the gate + refusal prefix stand in NovaLocalBrain",
            brain.contains("headroomRefusal") && brain.contains("TOO_HEAVY_PREFIX"))
        check("S2 every engine door passes the gate (generate, native jobs, probe)",
            brain.contains("gateRefusal(fileBytes(modelPath), fileName(modelPath))") &&
                brain.contains("gateRefusal(modelBytes, fileName(modelPath))") &&
                brain.contains("gateRefusal(fileBytes(mmprojPath), fileName(mmprojPath))"))
        check("S3 the single flight serialises the native section",
            brain.contains("new Semaphore(1)") &&
                brain.split("NATIVE_FLIGHT.acquire()").size - 1 >= 3)
        check("S4 the breadcrumb wraps the native calls",
            brain.contains("breadcrumbStart(modelPath, litert ? \"litert-text\" : \"text\")") &&
                brain.contains("breadcrumbStart(modelPath, door)") &&
                brain.contains("breadcrumbStart(mmprojPath, \"probe\")") &&
                brain.contains("noteNativeGenerateStart") && brain.contains("noteNativeGenerateEnd"))
        check("S5 NovaRecovery carries the breadcrumb machinery",
            recovery.contains("NATIVE_MARKER_FILE") &&
                recovery.contains("noteNativeGenerateStart") &&
                recovery.contains("noteNativeGenerateEnd") &&
                recovery.contains("consumeNativeGenerateMarker") &&
                recovery.contains("nativeDeathLine"))
        check("S6 NovaSelfHeal converts the marker at start + arms the brain",
            heal.contains("consumeNativeGenerateMarker") &&
                heal.contains("\"native-generate-death\"") &&
                heal.contains("NovaLocalBrain.setBreadcrumbDir") &&
                heal.contains("NovaLocalBrain.armContext"))
        check("S7 NovaFallback flows the refusal reason to the exhausted answer",
            fallback.contains("NovaLocalBrain.TOO_HEAVY_PREFIX") &&
                fallback.contains("noteGateRefusal") && fallback.contains("takeGateRefusal"))
        check("S8 the bridge door arms the gate + breadcrumb",
            bridge.contains("NovaLocalBrain.armContext(activity)") &&
                bridge.contains("NovaLocalBrain.setBreadcrumbDir"))
        check("S9 the runner door arms the gate + breadcrumb",
            runner.contains("NovaLocalBrain.armContext(ctx)") &&
                runner.contains("NovaLocalBrain.setBreadcrumbDir"))
        // The typed turn, end to end (the owner's live
        // discriminator): NovaChat's typed-turn legs call
        // engineAnswer; engineAnswer and the toolcall gate
        // enter through the bridge door; the runner's doors
        // land in the same gated engine class.
        check("S10 the typed-turn chain reaches the gated leg end to end",
            chat.split("NovaFallback.engineAnswer(").size - 1 >= 2 &&
                fallback.contains("bridge.localBrainStart(") &&
                gate.contains("bridge.localBrainStart(") &&
                runner.contains("brain.startGenerate(") &&
                runner.contains("brain.startImageGenerate(") &&
                runner.contains("brain.startAudioGenerate(") &&
                runner.contains("brain.startSpeechGenerate(") &&
                runner.contains("brain.startDecide("))
        // The door census: outside NovaLocalBrain itself,
        // exactly two files call a generate door, and exactly
        // one file loads the engine library.
        val srcDir = File(tree, "project/src/com/nova/agent")
        val doorCallers = mutableSetOf<String>()
        var libLoaders = 0
        srcDir.listFiles()?.forEach { f ->
            if (!f.isFile) return@forEach
            val t = try { f.readText(Charsets.UTF_8) } catch (e: Exception) { return@forEach }
            if (f.name != "NovaLocalBrain.java" &&
                (t.contains(".startGenerate(") || t.contains(".startImageGenerate(") ||
                    t.contains(".startAudioGenerate(") || t.contains(".startSpeechGenerate(") ||
                    t.contains(".startDecide("))
            ) doorCallers.add(f.name)
            if (t.contains("System.loadLibrary(\"nova_llama\")")) libLoaders++
        }
        check("S11 the door census holds (bridge + runner only; one engine loader)",
            doorCallers == setOf("NovaBridge.java", "NovaLfm3Runner.kt") && libLoaders == 1,
            "callers=$doorCallers loaders=$libLoaders")
    }

    private fun settledStore(dir: File) {
        dir.mkdirs()
        File(dir, NovaStore.STORE_FILE).writeText(
            """{"accounts":{},"settings":{}}""", Charsets.UTF_8
        )
    }

    private fun noSnapSection(scratch: File, args: Array<String>) {
        // ---------- N1: a guarded CALL creates nothing ----------
        val callDir = File(scratch, "n1-call")
        settledStore(callDir)
        val g = NovaAudit.guardCall(callDir, "turn-n1", "nova_calendar", "add")
        check("N1a a guarded store call proceeds (no snapshot refusal)",
            g is NovaAudit.GuardOutcome.Guarded, "$g")
        if (g is NovaAudit.GuardOutcome.Guarded) {
            NovaAudit.settleLifecycle(
                g.run, "store", "nova_calendar", landed = true,
                inverse = NovaAudit.inverseFor("nova_calendar", "add", JSONObject())
            )
            check("N1b the call's run carries no snapshot id", g.run.snapshotId == null)
        }
        check("N1c the call created ZERO snapshots", NovaSnapshots.list(callDir).isEmpty())
        val gd = NovaAudit.guardDoor(callDir, "cron-fixture")
        check("N1d the cron-door guard proceeds snapshot-free",
            gd is NovaAudit.GuardOutcome.Guarded && NovaSnapshots.list(callDir).isEmpty())
        if (gd is NovaAudit.GuardOutcome.Guarded) NovaAudit.settleDoor(gd.run, "cron-fixture", "none")
        val gp = NovaAudit.guardPersist(callDir, "book-fixture")
        check("N1e the Book persist guard proceeds snapshot-free",
            gp is NovaAudit.GuardOutcome.Guarded && NovaSnapshots.list(callDir).isEmpty())
        if (gp is NovaAudit.GuardOutcome.Guarded) NovaAudit.settlePersist(gp.run, "book-fixture")
        val gdl = NovaAudit.guardCall(callDir, "turn-n1b", "download_file", "")
        check("N1f a guarded download proceeds snapshot-free",
            gdl is NovaAudit.GuardOutcome.Guarded && NovaSnapshots.list(callDir).isEmpty())
        if (gdl is NovaAudit.GuardOutcome.Guarded) {
            NovaAudit.settleLifecycle(gdl.run, "file", "download_file", landed = true, inverse = "delete the landed file")
        }

        // ---------- N2: a JOB (a build-loop run) creates nothing ----------
        val jobDir = File(scratch, "n2-job")
        settledStore(jobDir)
        val env = NovaBuildLoop.Env(
            "15.5.78 (code 170)", "Android 17 (API 37)", 37,
            "Fixture Phone", "arm64-v8a", listOf("arm64-v8a")
        )
        val rec = NovaBuildLoop.start(jobDir, "run-ep35-n2", "batch", "Fixture job", env, emptyList())
        check("N2a the job's build record starts", rec != null)
        if (rec != null) {
            rec.recordPlan(
                listOf(
                    NovaBuildLoop.Check("tap", "Open"),
                    NovaBuildLoop.Check("readScreen", "Results")
                )
            )
            val s1 = rec.recordStep("tap", "Open", "PASS", "opened")
            val s2 = rec.recordStep("readScreen", "Results", "PASS", "read")
            rec.finish(
                "done", "fixture",
                listOf(
                    NovaBuildLoop.ActionOutcome("tap", "Open", "PASS"),
                    NovaBuildLoop.ActionOutcome("readScreen", "Results", "PASS")
                )
            )
            check("N2b every step records NO snapshot, with the standing note",
                s1.snapshotId == null && s2.snapshotId == null &&
                    s1.snapshotNote.contains("removed from the loop") &&
                    s2.snapshotNote.contains("removed from the loop"),
                "s1=${s1.snapshotId}/${s1.snapshotNote}")
            check("N2c the job created ZERO snapshots", NovaSnapshots.list(jobDir).isEmpty())
        }

        // ---------- N3: a DIAGNOSIS creates nothing ----------
        val diagDir = File(scratch, "n3-diag")
        settledStore(diagDir)
        val session = NovaDiagnose.start(
            diagDir,
            NovaDiagnose.Symptom(
                errorText = "fixture symptom",
                failingStep = "fixture step",
                appVersion = "versionCode 170",
                osVersion = "Android 17 (API 37)",
                deviceLabel = "Fixture Phone"
            )
        )
        check("N3a the diagnosis session starts", session != null)
        if (session != null) {
            session.rankCauses(
                listOf(NovaDiagnose.Cause("c1", "Fixture cause", 90, 60, "predicts the fixture outcome"))
            )
            val t = session.beginTest("c1")
            if (t != null) session.endTest(t, "fixture result", listOf("fixture log"), "confirmed")
            session.concludeRootCause("c1", listOf("fixture evidence"))
            session.recordFix("fixture fix", "patch: fixture")
            session.verify(listOf("fixture checked"), listOf("fixture unverified"))
            session.recordSideEffects(listOf("settings.fixture changed"))
            check("N3b the diagnosis created ZERO snapshots", NovaSnapshots.list(diagDir).isEmpty())
            val sj = JSONObject(NovaDiagnose.sessionFile(diagDir, session.id)!!.readText(Charsets.UTF_8))
            val test0 = sj.optJSONArray("tests")?.optJSONObject(0)
            check("N3c every snapshot field stands null with the standing note",
                sj.isNull("baselineSnapshotId") &&
                    sj.optString("baselineSnapshotNote") == NovaDiagnose.NO_SNAPSHOT_NOTE &&
                    test0 != null && test0.isNull("preSnapshotId") && test0.isNull("postSnapshotId") &&
                    test0.optString("preSnapshotNote") == NovaDiagnose.NO_SNAPSHOT_NOTE &&
                    sj.optJSONObject("fix")?.isNull("snapshotId") == true &&
                    sj.optJSONObject("verify")?.isNull("snapshotId") == true &&
                    sj.optJSONObject("sideEffects")?.isNull("snapshotId") == true)
        }

        // ---------- N4: the take census ----------
        val tree = File(args.getOrElse(1) { "." })
        val srcDir = File(tree, "project/src/com/nova/agent")
        val takeFiles = mutableSetOf<String>()
        srcDir.listFiles()?.forEach { f ->
            if (f.isFile && (f.name.endsWith(".kt") || f.name.endsWith(".java"))) {
                val t = try { f.readText(Charsets.UTF_8) } catch (e: Exception) { "" }
                if (t.contains("NovaSnapshots.take(")) takeFiles.add(f.name)
            }
        }
        // RE-PINNED 2026-11-26 (fixture debug, same day): the
        // census as first written expected NovaSnapshots.kt
        // itself in the set, but the facility's own standing
        // take is UNQUALIFIED inside NovaSnapshots (same
        // object) — the qualified-form census is empty, and
        // the standing take is pinned directly by N4b.
        check("N4a no production file calls NovaSnapshots.take — loop/job/call creation stopped at the root",
            takeFiles.isEmpty(), "files=$takeFiles")
        check("N4b the facility's one standing take is its own pre-restore safety take",
            src(tree, "NovaSnapshots.kt").contains("val preId = take(") &&
                src(tree, "NovaSnapshots.kt").contains("\"pre-restore snapshot before restoring"))

        // ---------- N5: her carried work-loop text, byte for byte ----------
        val ofRecordPath = args.getOrElse(2) {
            "/home/hatch/workspace/nova-unified-loop/WORK-LOOP-OF-RECORD.md"
        }
        val ofRecord = try { File(ofRecordPath).readText(Charsets.UTF_8) } catch (e: Exception) { "" }
        val hisText = ofRecord.split("\n---\n").getOrNull(1)?.trim('\n') ?: ""
        val unified = try {
            File(tree, "project/assets/docs/quality/unified-loop.md").readText(Charsets.UTF_8)
        } catch (e: Exception) { "" }
        val carriedText = unified
            .substringAfter("<!-- WORK-LOOP-OF-RECORD:BEGIN -->", "")
            .substringBefore("<!-- WORK-LOOP-OF-RECORD:END -->", "")
            .trim('\n')
        check("N5 her carried work-loop text matches the owner's of-record text byte for byte",
            hisText.isNotEmpty() && carriedText == hisText,
            "his=${hisText.length} chars, carried=${carriedText.length} chars")

        // ---------- N6: no carried doc names the removed steps ----------
        val snapsDoc = try {
            File(tree, "project/assets/docs/operations/snapshots-and-exports.md").readText(Charsets.UTF_8)
        } catch (e: Exception) { "" }
        val appBuilding = try {
            File(tree, "project/assets/docs/quality/app-building.md").readText(Charsets.UTF_8)
        } catch (e: Exception) { "" }
        check("N6 no carried doc still names the removed snapshot steps",
            !unified.contains("Three snapshots per run") &&
                !snapsDoc.contains("snapshots THREE times per job run") &&
                !appBuilding.contains("three run snapshots (beginning, middle, end)") &&
                !appBuilding.contains("run-start snapshot every multi-step run already takes"))

        // ---------- N7: the removed machinery is gone from the source ----------
        val harness = src(tree, "NovaLoopHarness.kt")
        val audit = src(tree, "NovaAudit.kt")
        check("N7 the cadence gate and the LD-3 mints are gone from the source",
            !harness.contains("fun snapshotPoint") &&
                !audit.contains("fun mintStoreSnapshot") &&
                !audit.contains("fun mintFilesSnapshot") &&
                !audit.contains("fun mintDownloadSnapshot") &&
                !audit.contains("mintStoreSnapshot(run"))
    }

    private fun detailsSection(scratch: File, args: Array<String>) {
        // ---------- D1: the form itself ----------
        val bare = NovaSaveDetails.rollbackFields(
            why = null, belongs = null, lastDone = null,
            savedLine = "2026-11-26 6:00 AM", pinned = false,
            sizeLine = "100 KB", totalLine = "1.0 MB", count = 3
        )
        val labels = NovaSaveDetails.lines(bare).map { it.first }
        check("D1a the form carries the eight approved fields in order",
            labels == listOf(
                "What it is", "Why taken", "Belongs to", "Last done",
                "Saved", "Restoring does", "Keeping it", "Lives in"
            ),
            "$labels")
        val bareRender = NovaSaveDetails.render(bare)
        check("D1b a save whose record holds nothing renders not recorded, never invented",
            bareRender.contains("Why taken — not recorded") &&
                bareRender.contains("Belongs to — not recorded") &&
                bareRender.contains("Last done — not recorded"))
        val full = NovaSaveDetails.rollbackFields(
            why = "automatic save — taken when my store changed and was saved",
            belongs = "the nova_tabs call (audit run r1)",
            lastDone = "Pinned a rollback save",
            savedLine = "2026-11-26 6:00 AM", pinned = true,
            sizeLine = "100 KB", totalLine = "1.0 MB", count = 3
        )
        val fullRender = NovaSaveDetails.render(full)
        check("D1c recorded fields render as recorded; a pinned save's keeping line names the pin",
            fullRender.contains("Why taken — automatic save") &&
                fullRender.contains("Belongs to — the nova_tabs call") &&
                fullRender.contains("Last done — Pinned a rollback save") &&
                fullRender.contains("Pinned — the automatic cleanup never takes it"))

        // ---------- D2: last done, from the save's own body ----------
        val bodyWithJournal =
            """{"journal":[{"ts":1,"kind":"a","stage":"s","text":"first thing"},{"ts":2,"kind":"b","stage":"t","text":"last thing done"}]}"""
        check("D2a last done derives from the save body's own journal tail",
            NovaSaveDetails.lastDoneFromBody(bodyWithJournal) == "last thing done")
        check("D2b a body with no journal yields not recorded (null)",
            NovaSaveDetails.lastDoneFromBody("""{"settings":{}}""") == null &&
                NovaSaveDetails.lastDoneFromBody("not json") == null &&
                NovaSaveDetails.lastDoneFromBody(null) == null)

        // ---------- D3: archive belongs-to derivations ----------
        check("D3 archive belongs-to derives from the recorded name family",
            NovaSaveDetails.archiveBelongs("auto-run-7-beginning", "run start") ==
                "the multi-step job run run-7" &&
                NovaSaveDetails.archiveBelongs("ld3-shell", "snapshot-in-call (LD-3)")
                    ?.contains("guarded call") == true &&
                NovaSaveDetails.archiveBelongs("diagnosis-baseline", "x")
                    ?.contains("diagnosis session") == true &&
                NovaSaveDetails.archiveBelongs("pre-restore", "pre-restore snapshot before restoring abc")
                    ?.contains("restore it safety-netted") == true &&
                NovaSaveDetails.archiveBelongs("some-other-name", "x") == null)

        // ---------- D4: the meta sidecar round-trips ----------
        val d4 = File(scratch, "d4-store")
        val snapsDir = File(d4, "snapshots")
        snapsDir.mkdirs()
        File(snapsDir, "1000.json").writeText("""{"journal":[]}""", Charsets.UTF_8)
        File(snapsDir, "2000.json").writeText("""{"journal":[]}""", Charsets.UTF_8)
        NovaStore.recordSaveMetaIn(
            d4, 2000L,
            "explicit backup — taken through the backup door",
            "the shell call (audit run r9)"
        )
        val list = NovaStore.snapshotsIn(d4)
        val e2000 = list.firstOrNull { it.optLong("ts") == 2000L }
        val e1000 = list.firstOrNull { it.optLong("ts") == 1000L }
        check("D4a a save recorded at save time carries its why + belongs on the Rollback list",
            e2000?.optString("why") == "explicit backup — taken through the backup door" &&
                e2000?.optString("belongs") == "the shell call (audit run r9)")
        check("D4b a save with no meta carries neither field (the form says not recorded)",
            e1000 != null && !e1000.has("why") && !e1000.has("belongs"))
        NovaStore.deleteSnapshotIn(d4, 2000L)
        check("D4c deleting a save drops its meta with it",
            !NovaStore.saveMetaIn(d4).has("2000"))

        // ---------- D5: the wiring, pinned by source ----------
        val tree = File(args.getOrElse(1) { "." })
        check("D5 the pages render the form and the store records at save time (source pins)",
            src(tree, "NovaSettingsRollback.kt").contains("NovaSaveDetails.rollbackFields") &&
                src(tree, "NovaScreens.kt").contains("NovaSaveDetails.archiveFields") &&
                src(tree, "NovaStore.kt").contains("snapshot-meta.json") &&
                src(tree, "NovaStore.kt").contains("recordSaveMetaIn"))
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val scratch = File(args.getOrElse(0) { "." })
        scratch.mkdirs()
        gateSection()
        breadcrumbSection(scratch)
        reasonSection()
        sourceSection(args)
        noSnapSection(scratch, args)
        detailsSection(scratch, args)
        println("Ep35FixFixture: $pass passed, $fail failed")
        if (fail > 0) kotlin.system.exitProcess(1)
    }
}
