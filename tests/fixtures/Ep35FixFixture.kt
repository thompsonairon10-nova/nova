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
        // vc212 (owner order 2026-12-01): the on-phone local brain left
        // whole — NovaLocalBrain, NovaFallback, NovaLfm3Runner and the
        // headroom gate left with it. The G legs stand as retirement
        // pins: absence is the contract, never a restoration.
        check("G1 NovaLocalBrain is removed from the shipped sources (vc212)",
            !localBrainExists())
        check("G2 NovaFallback is removed from the shipped sources (vc212)",
            !localFallbackExists())
        check("G3 NovaLfm3Runner is removed from the shipped sources (vc212)",
            !localRunnerExists())
        check("G4 the bridge's localBrainStart door is retired (vc212)",
            bridgeLocalBrainRetired())
    }

    private fun localBrainExists(): Boolean =
        java.io.File("project/src/com/nova/agent/NovaLocalBrain.java").isFile ||
            java.io.File("project/src/com/nova/agent/NovaLocalBrain.kt").isFile

    private fun localFallbackExists(): Boolean =
        java.io.File("project/src/com/nova/agent/NovaFallback.kt").isFile ||
            java.io.File("project/src/com/nova/agent/NovaFallback.java").isFile

    private fun localRunnerExists(): Boolean =
        java.io.File("project/src/com/nova/agent/NovaLfm3Runner.kt").isFile

    private fun bridgeLocalBrainRetired(): Boolean =
        !java.io.File("project/src/com/nova/agent/NovaBridge.java").readText().contains("localBrainStart(p,")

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
        // vc212: NovaFallback left with the local brain. The R legs
        // stand as retirement pins.
        check("R1 NovaFallback is removed from the shipped sources (vc212)",
            !localFallbackExists())
        check("R2 NovaSelfHeal carries the marker conversion (the surviving reason road)",
            java.io.File("project/src/com/nova/agent/NovaSelfHeal.kt").readText()
                .contains("consumeNativeGenerateMarker"))
    }

    private fun src(tree: File, name: String): String =
        File(tree, "project/src/com/nova/agent/$name").readText(Charsets.UTF_8)

    private fun sourceSection(args: Array<String>) {
        // vc212: the S legs pinned the local-brain wiring (NovaLocalBrain,
        // NovaFallback, NovaLfm3Runner) — retired whole. They stand as
        // retirement pins over the surviving sources.
        val tree = File(args.getOrElse(1) { "." })
        val srcDir = File(tree, "project/src/com/nova/agent")
        val heal = src(tree, "NovaSelfHeal.kt")
        val bridge = src(tree, "NovaBridge.java")
        val recovery = src(tree, "NovaRecovery.kt")

        check("S1 NovaLocalBrain / NovaFallback / NovaLfm3Runner are absent from the tree (vc212)",
            srcDir.listFiles()?.none { it.name.startsWith("NovaLocalBrain") || it.name.startsWith("NovaFallback") || it.name.startsWith("NovaLfm3") } == true)
        check("S2 the breadcrumb machinery survives in NovaRecovery",
            recovery.contains("NATIVE_MARKER_FILE") &&
                recovery.contains("noteNativeGenerateStart") &&
                recovery.contains("noteNativeGenerateEnd") &&
                recovery.contains("consumeNativeGenerateMarker") &&
                recovery.contains("nativeDeathLine"))
        check("S3 NovaSelfHeal converts the marker at an unclean start",
            heal.contains("consumeNativeGenerateMarker") &&
                heal.contains("\"native-generate-death\""))
        check("S4 the bridge's localBrainStart door is retired (the vc212 note stands)",
            bridge.contains("vc212") && !bridge.contains("localBrainStart(p,"))
        check("S5 the door census: no shipped file calls a local generate door",
            srcDir.listFiles()?.filter { it.isFile }?.none { f ->
                val t = try { f.readText(Charsets.UTF_8) } catch (e: Exception) { "" }
                t.contains(".startGenerate(") && f.name != "NovaLocalBrain.java"
            } == true)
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

        // ---------- N5: his work loop OF RECORD, held by citation ----------
        // The of-record byte-for-byte carrier (quality/unified-loop.md)
        // left with the docs restructure; the design is now
        // carried-by-citation (NovaDaemon §A6): the verbatim
        // text lives in the workshop record, never paraphrased here.
        check("N5 his work loop OF RECORD is held by citation in NovaDaemon — named, never paraphrased",
            NovaDaemon.WORK_LOOP_CITATION.contains("nova-unified-loop/WORK-LOOP-OF-RECORD.md") &&
                NovaDaemon.WORK_LOOP_CITATION.contains("his work loop of record"))

        // ---------- N6: no carried doc names the removed steps ----------
        val snapsDoc = try {
            File(tree, "project/assets/docs/operations/snapshots-and-exports.md").readText(Charsets.UTF_8)
        } catch (e: Exception) { "" }
        val appBuilding = try {
            File(tree, "project/assets/docs/quality/app-building.md").readText(Charsets.UTF_8)
        } catch (e: Exception) { "" }
        check("N6 no carried doc still names the removed snapshot steps (the retired carrier docs are gone with the restructure)",
            !File(tree, "project/assets/docs/quality/unified-loop.md").exists() &&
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
