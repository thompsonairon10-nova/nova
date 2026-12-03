package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * SELF-MAINTENANCE (build 65 freeze, Master Law Book Part 5):
 * the self_maintain tool's executor — the NovaSnaga mould
 * (a gated Linux-job door over a pure core). The pure core is
 * [NovaSelfMaintain]: closure, gates, harness derivation,
 * record validation, report + delivery text. This door owns
 * only the live seams: the store/files, the NovaGate
 * "automation" ask on the mutating actions (prepare / build —
 * the snaga create/invoke precedent; inspect / status / list
 * are reads and ungated), the Linux jobs that run the core's
 * composed compile script (DONE-grammar read-back), and the
 * harness candidate through the shipped build_project road.
 *
 * The boundary is the core's machinery and stands here too:
 * a change naming her own package refuses the whole prepare
 * before anything is filed; no output type here is an APK of
 * Nova; the candidate is a com.nova.built.selfmaintain.*
 * harness or a source package; the lineage key is never
 * touched — there is no key code path in this file.
 *
 * Failure lead: "SelfMaintain: " (the dispatch settles on it,
 * the snaga mould).
 */
object NovaSelfMaintainDoor {

    private const val WAIT_MS: Long = 280_000L
    private const val POLL_MS: Long = 3_000L

    const val SELF_MAINTAIN_DESC =
        "Run her self-maintenance workflow (Master Law Book Part 5) over the source she carries: prepare a change set against her carried library (the library itself is never written), test it — a closed-set compile in her Linux plus the secrets / signer-shape / name-rule gates — and deliver a candidate: a test package under com.nova.built.selfmaintain.* that installs BESIDE her, or a source package for the workshop. Actions: inspect (her library + runs on record), prepare (args: source_kind, source_ref, source_text, changes = [{path, text}]), build (args: id, candidate = source|apk), status (args: id), list. Prepare and build ask his approval (automation); the reads do not. She can never build or sign HERSELF with this: no action produces an APK of Nova or touches her lineage key — a change naming her own package refuses the whole prepare."

    /** The self_maintain tool in the OpenAI shape. */
    fun oaSelfMaintainTool(): JSONObject = JSONObject()
        .put("type", "function")
        .put(
            "function", JSONObject()
                .put("name", "self_maintain")
                .put("description", SELF_MAINTAIN_DESC)
                .put(
                    "parameters", JSONObject()
                        .put("type", "object")
                        .put(
                            "properties", JSONObject()
                                .put("action", JSONObject().put("type", "string").put("description", "inspect, prepare, build, status or list."))
                                .put("id", JSONObject().put("type", "string").put("description", "The run's build id (build / status; empty = the latest)."))
                                .put("source_kind", JSONObject().put("type", "string").put("description", "Prepare only: diagnosis, lesson or creator — what opened the run."))
                                .put("source_ref", JSONObject().put("type", "string").put("description", "Prepare only: the opening source's reference (a diagnosis id, a lesson name)."))
                                .put("source_text", JSONObject().put("type", "string").put("description", "Prepare only: the opening source's words, recorded verbatim."))
                                .put(
                                    "changes", JSONObject().put("type", "array")
                                        .put(
                                            "items", JSONObject().put("type", "object")
                                                .put(
                                                    "properties", JSONObject()
                                                        .put("path", JSONObject().put("type", "string").put("description", "The file's path relative to her carried source root."))
                                                        .put("text", JSONObject().put("type", "string").put("description", "The file's full new text."))
                                                )
                                                .put("required", JSONArray().put("path").put("text"))
                                        )
                                        .put("description", "Prepare only: the change set.")
                                )
                                .put("candidate", JSONObject().put("type", "string").put("description", "Build only: source (default) or apk (the harness test package)."))
                        )
                        .put("required", JSONArray().put("action"))
                )
        )

    /** The self_maintain tool in the Google shape. */
    fun gSelfMaintainTool(): JSONObject = JSONObject()
        .put("name", "self_maintain")
        .put("description", SELF_MAINTAIN_DESC)
        .put(
            "parameters", JSONObject()
                .put("type", "object")
                .put(
                    "properties", JSONObject()
                        .put("action", JSONObject().put("type", "STRING").put("description", "inspect, prepare, build, status or list."))
                        .put("id", JSONObject().put("type", "STRING").put("description", "The run's build id (build / status; empty = the latest)."))
                        .put("source_kind", JSONObject().put("type", "STRING").put("description", "Prepare only: diagnosis, lesson or creator."))
                        .put("source_ref", JSONObject().put("type", "STRING").put("description", "Prepare only: the opening source's reference."))
                        .put("source_text", JSONObject().put("type", "STRING").put("description", "Prepare only: the opening source's words, recorded verbatim."))
                        .put(
                            "changes", JSONObject().put("type", "ARRAY")
                                .put(
                                    "items", JSONObject().put("type", "OBJECT")
                                        .put(
                                            "properties", JSONObject()
                                                .put("path", JSONObject().put("type", "STRING").put("description", "Library-relative path."))
                                                .put("text", JSONObject().put("type", "STRING").put("description", "The file's full new text."))
                                        )
                                        .put("required", JSONArray().put("path").put("text"))
                                )
                                .put("description", "Prepare only: the change set.")
                        )
                        .put("candidate", JSONObject().put("type", "STRING").put("description", "Build only: source (default) or apk."))
                )
                .put("required", JSONArray().put("action"))
        )

    fun execute(args: JSONObject): String {
        val ctx = try {
            NovaChat.appCtx
        } catch (e: Exception) {
            return "SelfMaintain: no app context stands for the self-maintenance door — nothing was run."
        }
        return when (args.optString("action", "").trim().lowercase()) {
            "inspect" -> inspect(ctx)
            "prepare" -> prepare(ctx, args)
            "build" -> build(ctx, args)
            "status" -> status(ctx, args)
            "list" -> list(ctx)
            else -> "SelfMaintain: name the action — inspect, prepare, build, status or list."
        }
    }

    // ---------- shared seats ----------

    private fun recordsDir(ctx: android.content.Context): File =
        File(ctx.filesDir, NovaSelfMaintain.RECORDS_NAME).apply { mkdirs() }

    private fun workRoot(ctx: android.content.Context): File =
        File(NovaLinux.homePath(ctx), NovaSelfMaintain.WORK_NAME)

    private fun recordFile(ctx: android.content.Context, buildId: String): File =
        File(File(recordsDir(ctx), buildId), "record.json")

    private fun loadRecord(ctx: android.content.Context, buildId: String): NovaSelfMaintain.Record? {
        val f = recordFile(ctx, buildId)
        if (!f.isFile) return null
        return try {
            NovaSelfMaintain.Record.fromJson(JSONObject(f.readText()))
        } catch (e: Exception) {
            null
        }
    }

    private fun saveRecord(ctx: android.content.Context, rec: NovaSelfMaintain.Record) {
        val f = recordFile(ctx, rec.buildId)
        f.parentFile?.mkdirs()
        f.writeText(rec.toJson().toString(2))
    }

    private fun gate(label: String): String? {
        val turnCtx = NovaTurnRegistry.current()
        val verdict = NovaGate.awaitApproval(
            "automation",
            "You asked me to run a self-maintenance step in my Linux on your phone: “$label”",
            stopRequested = { turnCtx?.stopRequested == true }
        )
        return when {
            verdict == NovaGate.Verdict.ALLOW -> null
            verdict == NovaGate.Verdict.DENY_STOPPED ->
                "SelfMaintain: stopped at the gate — you stopped the turn while the approval ask was waiting, so nothing was run."
            else -> "SelfMaintain: not approved — ${NovaGate.refusalText(verdict, "Phone automation")}. Nothing was run."
        }
    }

    private fun library(ctx: android.content.Context): File = NovaLinux.sourceDir(ctx)

    private fun markerText(ctx: android.content.Context): String {
        val lib = library(ctx)
        val marker = File(lib, "SOURCE-MARKER.txt")
        return if (marker.isFile) marker.readText().trim() else ""
    }

    private fun today(): String =
        SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())

    private fun nowText(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())

    // ---------- inspect (ungated read) ----------

    private fun inspect(ctx: android.content.Context): String {
        val lib = library(ctx)
        if (!lib.isDirectory) {
            return "Her carried source library is not installed on this phone yet — it lands with her Linux setup, and the self-maintenance workflow opens from it. Nothing was read."
        }
        val files = lib.walkTopDown().filter { it.isFile }.toList()
        val hash = try {
            NovaSelfMaintain.treeHash(lib)
        } catch (e: Exception) {
            "(unreadable: ${e.message ?: "no reason given"})"
        }
        val recs = recordsDir(ctx).listFiles()?.filter { it.isDirectory }?.size ?: 0
        return buildString {
            append("Her carried source library stands at ").append(lib.absolutePath)
            append(" — ").append(files.size).append(" files, tree hash ").append(hash).append(".")
            val m = markerText(ctx)
            if (m.isNotEmpty()) append(" Marker: ").append(m.replace("\n", "; ")).append(".")
            append(" Self-maintenance runs on record: ").append(recs).append(".")
            append(" The workflow prepares changes against this library, tests them in a closed compile, and delivers a candidate test package (com.nova.built.selfmaintain.*) or a source package — never a build of Nova herself.")
        }
    }

    // ---------- prepare (gated) ----------

    private fun prepare(ctx: android.content.Context, args: JSONObject): String {
        val kind = args.optString("source_kind", "creator").trim().ifEmpty { "creator" }
        val ref = args.optString("source_ref", "").trim()
        val text = args.optString("source_text", "").trim()
        val changesArr = args.optJSONArray("changes")
        if (changesArr == null || changesArr.length() == 0) {
            return "SelfMaintain: a prepare names at least one change (path + full new text) — nothing was filed."
        }
        val lib = library(ctx)
        if (!lib.isDirectory) {
            return "SelfMaintain: her carried source library is not installed — a run opens from it, so nothing was filed."
        }
        // Parse + the own-package refusal BEFORE anything is
        // filed (the core's M6: a refused prepare files
        // nothing).
        val parsed = ArrayList<Pair<String, String>>()
        for (i in 0 until changesArr.length()) {
            val c = changesArr.optJSONObject(i) ?: continue
            val path = c.optString("path", "").trim()
            val newText = c.optString("text", "")
            if (path.isEmpty()) return "SelfMaintain: a change carried no path — nothing was filed."
            NovaSelfMaintain.refuseOwnPackage(
                NovaSelfMaintain.packageOf(newText),
                NovaGateSwitches.standing(NovaGateSwitchesCore.OWN_PACKAGE)
            )?.let {
                return "SelfMaintain: $it Nothing was filed."
            }
            if (path.startsWith("/") || path.split('/').any { it == ".." || it.isEmpty() }) {
                return "SelfMaintain: the change path “$path” is not a safe library-relative path — nothing was filed."
            }
            parsed.add(path to newText)
        }
        gate("prepare a self-maintenance change set (${parsed.size} file(s))")?.let { return it }

        val buildId = NovaSelfMaintain.nextBuildId(recordsDir(ctx), today())
        val work = File(workRoot(ctx), buildId).apply { mkdirs() }
        val libHash = NovaSelfMaintain.treeHash(lib)
        val changeRecs = ArrayList<NovaSelfMaintain.Change>()
        val changedTexts = LinkedHashMap<String, String>()
        val journalChanges = ArrayList<Triple<String, String, String>>()
        for ((path, newText) in parsed) {
            val before = File(lib, path)
            val beforeText = if (before.isFile) before.readText() else ""
            journalChanges.add(Triple(path, beforeText, newText))
            val target = File(work, path)
            target.parentFile?.mkdirs()
            target.writeText(newText)
            val diffName = path.replace('/', '_') + ".diff"
            File(File(recordsDir(ctx), buildId), diffName).apply {
                parentFile?.mkdirs()
                writeText(NovaSelfMaintain.unifiedDiff(path, beforeText, newText))
            }
            changeRecs.add(
                NovaSelfMaintain.Change(
                    path,
                    if (before.isFile) NovaSelfMaintain.sha256Hex(beforeText.toByteArray()) else "",
                    NovaSelfMaintain.sha256Hex(newText.toByteArray()),
                    diffName
                )
            )
            changedTexts[path] = newText
        }
        val closure = NovaSelfMaintain.closureFor(lib, parsed.map { it.first })
        val secretHits = NovaSelfMaintain.secretFindings(changedTexts)
        val signer = NovaSelfMaintain.signerFindings(work)
        val names = NovaSelfMaintain.nameRuleFindings(changedTexts)
        val coherence = NovaSelfMaintain.changeCoherenceProblems(lib, work, changeRecs)
        val pkgInfo = try {
            ctx.packageManager.getPackageInfo(ctx.packageName, 0)
        } catch (e: Exception) {
            null
        }
        val rec = NovaSelfMaintain.Record(
            buildId = buildId,
            openedAt = nowText(),
            settledAt = "",
            baseVersionCode = pkgInfo?.longVersionCode?.toInt() ?: -1,
            baseVersionName = pkgInfo?.versionName ?: "",
            sourceMarker = markerText(ctx),
            libraryHashAtOpen = libHash,
            libraryHashAtSettle = "",
            changeSourceKind = kind,
            changeSourceRef = ref,
            changeSourceText = text,
            changes = changeRecs,
            compileVerdict = if (closure.closed) "CLOSED_SET" else "OPEN_WALL",
            compileFiles = closure.files,
            compileUnresolved = closure.unresolved,
            secretFindings = secretHits,
            signerFindings = signer,
            nameFindings = names,
            censusProblems = coherence,
            candidateKind = "",
            candidatePath = "",
            candidateSha = "",
            candidatePackage = "",
            candidateKeyFingerprint = "",
            status = if (secretHits.isEmpty() && signer.isEmpty() && names.isEmpty() && coherence.isEmpty()) {
                "PREPARED"
            } else {
                "FAILED_GATES"
            }
        )
        saveRecord(ctx, rec)
        NovaJournal.logAction("Self-maintenance run $buildId prepared (${changeRecs.size} change(s), closure ${rec.compileVerdict})", "done")
        // SELF-EVOLUTION (Level 5, owner order 2026-11-29):
        // every self-authored change is journaled in the
        // vault — the same rewrites journal the document
        // rewrites file into — with before/after + the run's
        // cause, never silent: a filing failure is named in
        // this reply, not skipped quietly.
        val journalLine = try {
            val sd = NovaStore.currentFile()?.parentFile
            if (sd == null) {
                " The vault journal could not be reached (her document store is not reachable), so this change set stands unjournaled — named here, not hidden."
            } else {
                NovaSelfEvolve.fileChangeJournal(sd, buildId, text, kind, journalChanges, System.currentTimeMillis())
                try {
                    NovaJournal.write("self-evolve", kind, "run $buildId changes journaled in the vault (${journalChanges.size} change(s))")
                } catch (e: Exception) {
                    // The vault notes on disk are the record;
                    // the store ring is a courtesy line.
                }
                ""
            }
        } catch (e: Exception) {
            " The vault journal filing failed (${e.message ?: "no reason given"}), so this change set stands unjournaled — named here, not hidden."
        }
        return buildString {
            append("Prepared self-maintenance run ").append(buildId).append(": ")
            append(changeRecs.size).append(" change(s) filed as a working copy beside her library (the library itself untouched, hash ").append(libHash.take(12)).append("…). ")
            if (closure.closed) {
                append("The compile set is CLOSED — ").append(closure.files.size).append(" file(s) resolve from what she carries. ")
            } else {
                append("The compile set is OPEN — unresolved references she cannot reach: ")
                append(closure.unresolved.joinToString(", ") { "${it.first} (from ${it.second})" }).append(". ")
            }
            val gateFindings = secretHits + signer + names + coherence
            if (gateFindings.isEmpty()) {
                append("The gates are clean (secrets, signer shape, the name rule, coherence). ")
            } else {
                append("Gate findings stand against this run: ").append(gateFindings.joinToString("; ")).append(". ")
            }
            append("Say build with this run's id to test it.")
            append(journalLine)
        }
    }

    // ---------- build (gated) ----------

    private fun build(ctx: android.content.Context, args: JSONObject): String {
        val buildId = args.optString("id", "").trim()
            .ifEmpty { latestId(ctx) ?: "" }
        if (buildId.isEmpty()) return "SelfMaintain: no prepared run stands to build — prepare one first."
        var rec = loadRecord(ctx, buildId)
            ?: return "SelfMaintain: no record stands for run “$buildId”."
        if (rec.status == "FAILED_GATES") {
            return "SelfMaintain: run $buildId carries gate findings (${(rec.secretFindings + rec.signerFindings + rec.nameFindings + rec.censusProblems).joinToString("; ")}) — a gated run does not build. Prepare a clean change set."
        }
        gate("build self-maintenance run $buildId")?.let { return it }
        val lib = library(ctx)
        val work = File(workRoot(ctx), buildId)

        if (rec.compileVerdict == "OPEN_WALL") {
            // The source package is the deliverable.
            val zip = File(File(recordsDir(ctx), buildId), "candidate-source.zip")
            zipWork(work, zip)
            rec = rec.copy(
                settledAt = nowText(),
                libraryHashAtSettle = NovaSelfMaintain.treeHash(lib),
                candidateKind = "SOURCE_PACKAGE",
                candidatePath = zip.absolutePath,
                candidateSha = NovaSelfMaintain.sha256File(zip),
                status = "CANDIDATE_SOURCE_ONLY"
            )
            saveRecord(ctx, rec)
            return settleText(rec)
        }

        // CLOSED set: run the core's composed compile script
        // as a Linux job and read back its DONE grammar.
        val script = NovaSelfMaintain.compileScript(buildId, work.absolutePath)
        val scriptFile = File(work, "compile.sh")
        scriptFile.writeText(script)
        val jobId = "selfmaintain-$buildId"
        val sent = try {
            NovaLinux.submitTermCommand(ctx, "bash compile.sh", work.absolutePath, jobId)
        } catch (e: Exception) {
            -1
        }
        if (sent <= 0) {
            return "SelfMaintain: her Linux didn't accept the compile job — ${NovaLinux.lastSendRefusal ?: "no reason carried"}. The run stays prepared; nothing was built."
        }
        val deadline = System.currentTimeMillis() + WAIT_MS
        var tail = ""
        var doneOk: Boolean? = null
        while (System.currentTimeMillis() < deadline) {
            if (NovaTurnRegistry.current()?.stopRequested == true) {
                return "Self-maintenance run $buildId: the compile job is still running in her Linux (job $jobId) — it was not killed; ask for its status and I'll read the job's own words."
            }
            try {
                Thread.sleep(POLL_MS)
            } catch (e: InterruptedException) {
                break
            }
            val outcome = try {
                NovaLinux.pollTerm(ctx, jobId)
            } catch (e: Exception) {
                null
            }
            if (outcome != null && outcome.state != NovaLinuxCore.TermState.RUNNING) {
                tail = try {
                    NovaLinux.readTermLogTail(ctx, jobId)
                } catch (e: Exception) {
                    ""
                }
                doneOk = tail.lineSequence().any { it.trim() == "DONE exit=0" }
                break
            }
        }
        if (doneOk == null) {
            return "Self-maintenance run $buildId: the compile job outlasted the wait and keeps running in her Linux (job $jobId) — it was not killed and will not be re-submitted; ask for its status and I'll read the job's own words."
        }
        if (doneOk != true) {
            rec = rec.copy(
                settledAt = nowText(),
                libraryHashAtSettle = NovaSelfMaintain.treeHash(lib),
                compileVerdict = "CLOSED_FAIL",
                status = "FAILED_COMPILE"
            )
            saveRecord(ctx, rec)
            val stepLine = tail.lineSequence().firstOrNull { it.startsWith("step ") } ?: "the compile job's log names no failing step"
            return "SelfMaintain: run $buildId failed its compile — $stepLine. The full log rides with the run's record; the running app and the library are untouched."
        }

        // Compile passed. The candidate: the harness test APK
        // through the shipped build_project road, when asked;
        // otherwise the source package of the tested set.
        val wantApk = args.optString("candidate", "source").trim().lowercase() == "apk"
        if (wantApk) {
            val harness = NovaSelfMaintain.harnessProjectFiles(
                buildId, rec.baseVersionName, NovaSelfMaintain.reportHead(rec), null
            ) ?: return "SelfMaintain: the harness derivation refused run $buildId — no candidate was assembled."
            val projectName = "selfmaintain-$buildId"
            val projectDir = File(NovaLinux.homePath(ctx), projectName)
            for ((rel, content) in harness) {
                val f = File(projectDir, rel)
                f.parentFile?.mkdirs()
                f.writeText(content)
            }
            val out = NovaChatDoors.buildProjectTool(
                JSONObject().put("project", projectName)
            )
            val pkg = NovaSelfMaintain.harnessPackageFor(buildId) ?: ""
            // The builder's verified success carries the
            // APK's SHA-256 read from the file itself; its
            // settings write names the APK it published.
            val built = out.contains("SHA-256")
            val apkName = if (built) {
                try {
                    NovaStore.settings().optString("linuxLastApk", "")
                } catch (e: Exception) {
                    ""
                }
            } else {
                ""
            }
            rec = rec.copy(
                settledAt = nowText(),
                libraryHashAtSettle = NovaSelfMaintain.treeHash(lib),
                compileVerdict = "CLOSED_PASS",
                candidateKind = "TEST_APK",
                candidatePath = apkName.ifEmpty { projectName },
                candidatePackage = pkg,
                status = if (built) "CANDIDATE_READY" else "FAILED_ASSEMBLE"
            )
            saveRecord(ctx, rec)
            return if (rec.status == "CANDIDATE_READY") {
                settleText(rec) + " Builder's words: " + out
            } else {
                "SelfMaintain: run $buildId compiled, but its candidate did not assemble — the builder said: $out The record stands as FAILED_ASSEMBLE."
            }
        }
        val zip = File(File(recordsDir(ctx), buildId), "candidate-source.zip")
        zipWork(work, zip)
        rec = rec.copy(
            settledAt = nowText(),
            libraryHashAtSettle = NovaSelfMaintain.treeHash(lib),
            compileVerdict = "CLOSED_PASS",
            candidateKind = "SOURCE_PACKAGE",
            candidatePath = zip.absolutePath,
            candidateSha = NovaSelfMaintain.sha256File(zip),
            status = "CANDIDATE_READY"
        )
        saveRecord(ctx, rec)
        return settleText(rec)
    }

    private fun settleText(rec: NovaSelfMaintain.Record): String {
        val text = NovaSelfMaintain.deliveryText(rec)
        // Step 9's guard (DESIGN §2): the delivery text passes
        // the no-code-in-chat check before it ships.
        val findings = NovaAppBuild.chatCodeFindings(text)
        return if (findings.isEmpty()) {
            text
        } else {
            "Self-maintenance build ${rec.buildId} settled as ${rec.candidateKind} (status ${rec.status}); its delivery text was held by the no-code guard, so the plain summary stands: the full report is in the run's record."
        }
    }

    private fun zipWork(work: File, zip: File) {
        zip.parentFile?.mkdirs()
        ZipOutputStream(zip.outputStream().buffered()).use { out ->
            work.walkTopDown().filter { it.isFile }.forEach { f ->
                out.putNextEntry(ZipEntry(f.relativeTo(work).path))
                f.inputStream().use { it.copyTo(out) }
                out.closeEntry()
            }
        }
    }

    // ---------- status / list (ungated reads) ----------

    private fun latestId(ctx: android.content.Context): String? =
        recordsDir(ctx).listFiles()?.filter { it.isDirectory }?.map { it.name }?.maxOrNull()

    private fun status(ctx: android.content.Context, args: JSONObject): String {
        val buildId = args.optString("id", "").trim()
            .ifEmpty { latestId(ctx) ?: "" }
        if (buildId.isEmpty()) return "No self-maintenance runs stand on record."
        val f = recordFile(ctx, buildId)
        if (!f.isFile) return "No record stands for run “$buildId”."
        val rec = loadRecord(ctx, buildId) ?: return "The record for run “$buildId” does not parse."
        // validateRecord judges SETTLED records (its legal
        // statuses are final statuses); a mid-flight record
        // reports its state without the forgery check.
        val problems = if (rec.settledAt.isEmpty()) {
            emptyList()
        } else {
            try {
                NovaSelfMaintain.validateRecord(
                    JSONObject(f.readText()),
                    NovaGateSwitches.standing(NovaGateSwitchesCore.OWN_PACKAGE)
                )
            } catch (e: Exception) {
                listOf("the record does not parse: ${e.message ?: "no reason given"}")
            }
        }
        val report = NovaSelfMaintain.renderReport(rec)
        return if (problems.isEmpty()) {
            report
        } else {
            report + "\nRecord validation: " + problems.joinToString("; ") + "."
        }
    }

    private fun list(ctx: android.content.Context): String {
        val dirs = recordsDir(ctx).listFiles()?.filter { it.isDirectory }?.sortedBy { it.name }
            ?: return "No self-maintenance runs stand on record."
        if (dirs.isEmpty()) return "No self-maintenance runs stand on record."
        return dirs.joinToString("\n") { d ->
            val rec = loadRecord(ctx, d.name)
            if (rec != null) {
                "${rec.buildId} — ${rec.status.ifEmpty { "PREPARED" }} — ${rec.changes.size} change(s), opened ${rec.openedAt}"
            } else {
                "${d.name} — (record unreadable)"
            }
        }
    }
}
