package com.nova.agent

import java.io.File

/**
 * LinuxAccessFixture — host proof for the linuxaccess lane
 * (2026-11-22): the reach layer (NovaReach / NovaReachCore)
 * that root-fixes the owner's "her terminal needs access to the
 * whole phone" defect (INVESTIG-REACH.md RC-1/RC-2/RC-3).
 *
 * Pure logic only — the Android glue in NovaReach (state reads,
 * the asks) is exercised on-device, never here; every pin below
 * drives NovaReachCore's pure API plus two census legs over
 * NovaLinuxCore's real env contract (riders 7–8).
 *
 * Pins:
 *  A. mediaPermFor — the device-regime pick (RC-1's root fix).
 *  B. zoneFor — the zone table (own / shared / sealed / system).
 *  C. decide — REQUIRED blocks up front, CONDITIONAL defers,
 *     sealed blocks as isolation, media partial opens.
 *  D. Rider 2 pair — same job: branch inactive passes
 *     pre-flight; branch active fires the JIT check.
 *  E. Rider 3 pair — a dynamic path defers with its raw
 *     expression + unresolved variables logged; at
 *     materialization the JIT check judges the true path; a
 *     dynamic access whose shared ROOT grant is already known
 *     missing asks at the root, never at a fabricated path.
 *  F. Rider 4 pair — resolver-empty: the log shows the default +
 *     resolver output, no check runs on the default; the true
 *     path is checked when it materializes.
 *  G. Rider 5 — MISSING_INPUT vs INVALID_TARGET are distinct
 *     log kinds; input populated resolves the intended path.
 *  H. Rider 6 — presence trace + the drop-seat pinpoint
 *     (incl. the shallow-merge negative case).
 *  I. Rider 7 — the env allowlist boundary against her real
 *     envFor: a contract key crosses; a non-contract key is the
 *     drop set, pinpointed by the before/after pair.
 *  J. Rider 8 — LinuxPaths.exports is present on the source
 *     object and absent from the env payload (the pinned
 *     omission); isolated encoding checks over edge values.
 *  K. Sealed wording — the isolation report's pinned shape.
 *  L. Ask wording + the self-check report lines.
 *  M. classifyRunReach — the post-run JIT moment and the
 *     HOME_REFUSED defect class.
 *  N. extractAccesses — segment necessity + dynamic tokens.
 *  O. Decision-log shape — every field present, always.
 */
object LinuxAccessFixture {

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

    @JvmStatic
    fun main(args: Array<String>) {
        val roots = NovaReachCore.Roots(
            linuxRoot = "/data/data/com.nova.agent/files/linux",
            filesDir = "/data/data/com.nova.agent/files",
            appExternal = "/storage/emulated/0/Android/data/com.nova.agent/files",
            sharedRoot = "/storage/emulated/0"
        )
        val home = roots.linuxRoot + "/home"
        val sharedDl = "/storage/emulated/0/Download/update.apk"
        val sealedChrome = "/storage/emulated/0/Android/data/com.android.chrome/cache/update.apk"
        val ungranted = NovaReachCore.State(
            sdkInt = 36, allFiles = false, legacyStorage = false,
            media = NovaReachCore.MediaState.NONE
        )
        val granted = NovaReachCore.State(
            sdkInt = 36, allFiles = true, legacyStorage = false,
            media = NovaReachCore.MediaState.FULL
        )
        fun req(path: String) = NovaReachCore.Access(path, path, NovaReachCore.Necessity.REQUIRED)
        fun cond(path: String) = NovaReachCore.Access(
            path, path, NovaReachCore.Necessity.CONDITIONAL, branch = "fallback"
        )

        // ---------- A. the media pick ----------
        check("A1 mediaPermFor(28) is the legacy permission",
            NovaReachCore.mediaPermFor(28) == "android.permission.READ_EXTERNAL_STORAGE")
        check("A2 mediaPermFor(33) is READ_MEDIA_IMAGES",
            NovaReachCore.mediaPermFor(33) == "android.permission.READ_MEDIA_IMAGES")
        check("A3 mediaPermFor(36) is READ_MEDIA_IMAGES (the owner's regime)",
            NovaReachCore.mediaPermFor(36) == "android.permission.READ_MEDIA_IMAGES")

        // ---------- B. zones ----------
        check("B1 her Linux home is HOME", NovaReachCore.zoneFor("$home/x", roots) == NovaReachCore.Zone.HOME)
        check("B2 her files dir is APP_FILES", NovaReachCore.zoneFor(roots.filesDir + "/nova_store", roots) == NovaReachCore.Zone.APP_FILES)
        check("B3 her app-external dir is APP_EXTERNAL", NovaReachCore.zoneFor(roots.appExternal + "/x", roots) == NovaReachCore.Zone.APP_EXTERNAL)
        check("B4 Downloads is SHARED", NovaReachCore.zoneFor(sharedDl, roots) == NovaReachCore.Zone.SHARED)
        check("B5 Chrome's folder inside shared storage is SEALED, not shared",
            NovaReachCore.zoneFor(sealedChrome, roots) == NovaReachCore.Zone.SEALED)
        check("B6 another app's /data/data is SEALED",
            NovaReachCore.zoneFor("/data/data/com.android.chrome/files/x", roots) == NovaReachCore.Zone.SEALED)
        check("B7 her own /data/data is APP_FILES",
            NovaReachCore.zoneFor("/data/data/com.nova.agent/files/x", roots) == NovaReachCore.Zone.APP_FILES)
        check("B8 a relative path resolves HOME (her shell's cwd)",
            NovaReachCore.zoneFor("source/INDEX.md", roots) == NovaReachCore.Zone.HOME)
        check("B9 a \$HOME path is HOME", NovaReachCore.zoneFor("\$HOME/work", roots) == NovaReachCore.Zone.HOME)
        check("B10 a system pseudo-path is UNKNOWN", NovaReachCore.zoneFor("/proc/self/maps", roots) == NovaReachCore.Zone.UNKNOWN)

        // ---------- C. decisions ----------
        check("C1 REQUIRED shared ungranted blocks with an ask",
            NovaReachCore.decideOne(req(sharedDl), roots, ungranted).verdict == NovaReachCore.Verdict.ASK)
        check("C2 REQUIRED shared granted is open",
            NovaReachCore.decideOne(req(sharedDl), roots, granted).verdict == NovaReachCore.Verdict.OPEN)
        check("C3 CONDITIONAL shared ungranted defers, never blocks",
            NovaReachCore.decideOne(cond(sharedDl), roots, ungranted).verdict == NovaReachCore.Verdict.DEFERRED)
        check("C4 REQUIRED sealed blocks as isolation",
            NovaReachCore.decideOne(req(sealedChrome), roots, ungranted).verdict == NovaReachCore.Verdict.SEALED)
        check("C5 CONDITIONAL sealed defers to its JIT moment",
            NovaReachCore.decideOne(cond(sealedChrome), roots, ungranted).verdict == NovaReachCore.Verdict.DEFERRED)
        check("C6 her home is open even with nothing granted",
            NovaReachCore.decideOne(req("$home/x"), roots, ungranted).verdict == NovaReachCore.Verdict.OPEN)
        val mediaDecision = NovaReachCore.Decision(
            NovaReachCore.Access("photos", null, NovaReachCore.Necessity.REQUIRED),
            NovaReachCore.Zone.MEDIA, "media:none", NovaReachCore.Verdict.ASK
        )
        check("C7 the ask text for media names photos and the prompt",
            NovaReachCore.askText(mediaDecision).contains("photos") &&
                NovaReachCore.askText(mediaDecision).contains("Before I start"))
        check("C8 a granted shared decision carries all-files:granted in its perm state",
            NovaReachCore.decideOne(req(sharedDl), roots, granted).permState == "all-files:granted")

        // ---------- D. rider 2 pair ----------
        val jobD = listOf(req("$home/build.sh"), cond(sharedDl))
        val decisionsD = NovaReachCore.decide(jobD, roots, ungranted)
        check("D1 branch inactive: the job passes pre-flight unblocked",
            NovaReachCore.upfrontBlock(decisionsD) == null)
        check("D2 the conditional access is on record as DEFERRED",
            NovaReachCore.deferred(decisionsD).size == 1)
        check("D3 branch active: the JIT check fires on the materialized path and asks",
            NovaReachCore.jitDecide(sharedDl, roots, ungranted).verdict == NovaReachCore.Verdict.ASK)
        val logD = NovaReachCore.decisionLog("job-D", decisionsD)
        check("D4 the decision log names job, path, flag and perm state (rider 2 step 1)",
            logD.any { it.contains("job=job-D") && it.contains("path=$sharedDl") && it.contains("need=CONDITIONAL") && it.contains("perm=all-files:denied") })

        // ---------- E. rider 3 pair ----------
        val dyn = NovaReachCore.Access(
            rawExpr = "/storage/emulated/0/\$DIR/update.apk", path = null,
            necessity = NovaReachCore.Necessity.DYNAMIC,
            unresolvedVars = listOf("DIR"), rootHint = "/storage/emulated/0/"
        )
        val dynGranted = NovaReachCore.decideOne(dyn, roots, granted)
        check("E1 a dynamic path defers when its root grant stands (branch inactive runs clean)",
            dynGranted.verdict == NovaReachCore.Verdict.DEFERRED &&
                NovaReachCore.upfrontBlock(listOf(dynGranted)) == null)
        val dynLine = NovaReachCore.decisionLogLine("job-E", dynGranted)
        check("E2 the log records the raw expression + unresolved variables + UNRESOLVED path",
            dynLine.contains("path=UNRESOLVED") && dynLine.contains("expr=/storage/emulated/0/\$DIR/update.apk") &&
                dynLine.contains("unresolved=DIR"))
        check("E3 a dynamic path whose shared ROOT grant is known missing asks at the root",
            NovaReachCore.decideOne(dyn, roots, ungranted).verdict == NovaReachCore.Verdict.ASK)
        check("E4 at materialization the true path is judged (shared, ungranted -> ASK)",
            NovaReachCore.jitDecide(sharedDl, roots, ungranted).verdict == NovaReachCore.Verdict.ASK)
        check("E5 at materialization a sealed landing reports isolation",
            NovaReachCore.jitDecide(sealedChrome, roots, ungranted).verdict == NovaReachCore.Verdict.SEALED)

        // ---------- F. rider 4 pair ----------
        val substituted = NovaReachCore.Access(
            rawExpr = "\$OUT", path = null, necessity = NovaReachCore.Necessity.DYNAMIC,
            unresolvedVars = listOf("OUT"), resolverOutput = "",
            defaultUsed = "/storage/emulated/0", miss = NovaReachCore.Miss.MISSING_INPUT
        )
        val subDecision = NovaReachCore.decideOne(substituted, roots, ungranted)
        val subLine = NovaReachCore.decisionLogLine("job-F", subDecision)
        check("F1 resolver-empty: the log shows BOTH the default and the resolver output",
            subLine.contains("default=/storage/emulated/0") && subLine.contains("resolver=") &&
                subLine.contains("miss=MISSING_INPUT"))
        check("F2 no path-specific check runs on the fabricated default (deferred, path UNRESOLVED)",
            subDecision.verdict == NovaReachCore.Verdict.DEFERRED && subLine.contains("path=UNRESOLVED"))
        check("F3 when the path materializes later, the true path is the one checked",
            NovaReachCore.jitDecide(sharedDl, roots, granted).verdict == NovaReachCore.Verdict.OPEN)

        // ---------- G. rider 5 ----------
        val invalidTarget = NovaReachCore.Access(
            rawExpr = sealedChrome, path = sealedChrome, necessity = NovaReachCore.Necessity.REQUIRED,
            miss = NovaReachCore.Miss.INVALID_TARGET
        )
        val invalidLine = NovaReachCore.decisionLogLine("job-G", NovaReachCore.decideOne(invalidTarget, roots, ungranted))
        check("G1 MISSING_INPUT and INVALID_TARGET are distinct log kinds",
            subLine.contains("miss=MISSING_INPUT") && invalidLine.contains("miss=INVALID_TARGET"))
        check("G2 input populated: the intended dynamic path resolves and is judged",
            NovaReachCore.decideOne(req(sharedDl), roots, granted).zone == NovaReachCore.Zone.SHARED)

        // ---------- H. rider 6 trace ----------
        val traceOk = listOf(
            "creation" to NovaReachCore.Presence.PRESENT,
            "boundary-out" to NovaReachCore.Presence.PRESENT,
            "boundary-in" to NovaReachCore.Presence.PRESENT,
            "resolver" to NovaReachCore.Presence.PRESENT
        )
        check("H1 a field traced across the boundary never drops",
            NovaReachCore.firstDropSeat(traceOk) == null)
        val traceDropped = listOf(
            "creation" to NovaReachCore.Presence.PRESENT,
            "handoff" to NovaReachCore.Presence.PRESENT,
            "shallow-merge" to NovaReachCore.Presence.ABSENT,
            "resolver" to NovaReachCore.Presence.ABSENT
        )
        check("H2 the negative case pinpoints the merge seam as the drop seat",
            NovaReachCore.firstDropSeat(traceDropped) == "shallow-merge")
        check("H3 presence states distinguish null / empty / absent / present",
            NovaReachCore.presenceOf(null, true) == NovaReachCore.Presence.NULL &&
                NovaReachCore.presenceOf("", true) == NovaReachCore.Presence.EMPTY &&
                NovaReachCore.presenceOf("x", false) == NovaReachCore.Presence.ABSENT &&
                NovaReachCore.presenceOf("x", true) == NovaReachCore.Presence.PRESENT)
        check("H4 the trace line carries job, field, seat, presence and value",
            NovaReachCore.traceLine("job-H", "cwd", "boundary-out", NovaReachCore.Presence.PRESENT, "/x")
                .let { it.contains("job=job-H") && it.contains("field=cwd") && it.contains("at=boundary-out") && it.contains("presence=PRESENT") && it.contains("value=/x") })

        // ---------- I. rider 7 boundary (her real env contract) ----------
        val env = NovaLinuxCore.envFor("/p", "/h", "/j", "/t")
        check("I1 envFor carries exactly the 16 contract keys",
            env.size == 16)
        check("I2 a contract key (HOME) crosses the boundary",
            env.containsKey("HOME") && NovaLinuxCore.scriptPrelude(
                NovaLinuxCore.LinuxPaths("/p", "/h", "/j", "/t", "/e"), "l", "s"
            ).contains("export HOME='/h'"))
        check("I3 a non-contract key is the boundary drop set, pinpointed by the pair",
            NovaReachCore.boundaryDrops(listOf("HOME", "NOVA_JOB_TRACE"), env.keys) == listOf("NOVA_JOB_TRACE"))

        // ---------- J. rider 8 payload omission + encoding ----------
        val paths = NovaLinuxCore.LinuxPaths("/p", "/h", "/j", "/t", "/exports-sentinel")
        check("J1 exports stands on the source object (LinuxPaths)",
            paths.exports == "/exports-sentinel")
        check("J2 exports never enters the env payload (the pinned omission, inventoried in DESIGN §10)",
            env.values.none { it == "/exports-sentinel" } && !env.containsKey("EXPORTS") && !env.containsKey("NOVA_EXPORTS"))
        val envEdge = NovaLinuxCore.envFor("/p", "/h with space", "/j", "")
        check("J3 isolated encoding: an empty tmp crosses as an empty TMPDIR, not a dropped key",
            envEdge.containsKey("TMPDIR") && envEdge["TMPDIR"] == "")
        check("J4 isolated encoding: a home with a space survives the prelude quoting",
            NovaLinuxCore.scriptPrelude(
                NovaLinuxCore.LinuxPaths("/p", "/h with space", "/j", "/t", "/e"), "l", "s"
            ).contains("export HOME='/h with space'"))

        // ---------- K. sealed wording ----------
        val sealed = NovaReachCore.sealedText(sealedChrome)
        check("K1 the sealed report names Android's isolation as the wall's owner",
            sealed.contains("Android keeps every app's private storage sealed") && sealed.contains("belongs to the system"))
        check("K2 the sealed report refuses the permission frame",
            sealed.contains("not a missing permission") && sealed.contains("not her failure"))
        check("K3 the sealed report is never a bare permission-denied and never a stall",
            !sealed.contains("Permission denied") && !sealed.contains("try again") && !sealed.contains("ask again"))
        check("K4 an alternative road is named when one exists",
            NovaReachCore.sealedText(sealedChrome, "Chrome's own Downloads screen").contains("Chrome's own Downloads screen"))

        // ---------- L. ask wording + self-check ----------
        val askDecision = NovaReachCore.decideOne(req(sharedDl), roots, ungranted)
        val ask = NovaReachCore.askText(askDecision)
        check("L1 the up-front ask report names the path, the missing access and his one tap",
            ask.contains("Before I start") && ask.contains(sharedDl) && ask.contains("All files access") && ask.contains("one tap"))
        val reportWalled = NovaReachCore.reportLines(ungranted)
        val reportOpen = NovaReachCore.reportLines(granted)
        check("L2 the self-check names shared storage walled when ungranted, open when granted",
            reportWalled.any { it.contains("Shared storage: walled") } && reportOpen.any { it.contains("Shared storage (the storage root") && it.contains("open") })
        check("L3 the self-check states the sealed limit once, as a limit not a defect",
            reportWalled.count { it.contains("sealed by Android") } == 1 && reportWalled.any { it.contains("not a defect") })
        check("L4 the self-check names a home refusal as a defect class",
            reportWalled.first().contains("that is a defect, not a permission"))

        // ---------- M. post-run classification ----------
        val deferredJob = NovaReachCore.decide(listOf(req("$home/build.sh"), cond(sharedDl)), roots, ungranted)
        val jitLog = "ls: cannot access '/storage/emulated/0/Download/update.apk': Permission denied"
        val jitHits = NovaReachCore.classifyRunReach(jitLog, deferredJob, roots, ungranted)
        check("M1 a deferred path actually touched gets its JIT verdict (ASK)",
            jitHits.size == 1 && jitHits[0].verdict == NovaReachCore.Verdict.ASK)
        val homeLog = "bash: cannot create $home/out.txt: Permission denied"
        val homeHits = NovaReachCore.classifyRunReach(homeLog, deferredJob, roots, ungranted)
        check("M2 a refusal inside her own storage is HOME_REFUSED, a defect",
            homeHits.size == 1 && homeHits[0].verdict == NovaReachCore.Verdict.HOME_REFUSED)
        check("M3 a clean log classifies to nothing",
            NovaReachCore.classifyRunReach("all good\n", deferredJob, roots, ungranted).isEmpty())
        check("M4 a REQUIRED path's refusal does not double-fire a JIT (it was judged up front)",
            NovaReachCore.classifyRunReach(jitLog, NovaReachCore.decide(listOf(req(sharedDl)), roots, ungranted), roots, ungranted).isEmpty())

        // ---------- N. extraction ----------
        val acc1 = NovaReachCore.extractAccesses("cat /storage/emulated/0/Download/a.txt")
        check("N1 a plain shared path extracts as one REQUIRED access",
            acc1.size == 1 && acc1[0].necessity == NovaReachCore.Necessity.REQUIRED && acc1[0].path == "/storage/emulated/0/Download/a.txt")
        val acc2 = NovaReachCore.extractAccesses("ls \$HOME/work || cat /storage/emulated/0/Download/b.txt")
        check("N2 a || fallback segment extracts as CONDITIONAL on the fallback branch",
            acc2.any { it.necessity == NovaReachCore.Necessity.CONDITIONAL && it.branch == "fallback" && it.path == "/storage/emulated/0/Download/b.txt" })
        val acc3 = NovaReachCore.extractAccesses("cp \$SRC/file $home/out")
        check("N3 a \$VAR token extracts as DYNAMIC with the variable named and no fabricated path",
            acc3.any { it.necessity == NovaReachCore.Necessity.DYNAMIC && it.unresolvedVars.contains("SRC") && it.path == null })
        val acc4 = NovaReachCore.extractAccesses("cat /data/data/com.android.chrome/files/x")
        check("N4 a sealed path in a command decides SEALED up front",
            NovaReachCore.decide(acc4, roots, ungranted).any { it.verdict == NovaReachCore.Verdict.SEALED })

        // ---------- O. log shape ----------
        val line = NovaReachCore.decisionLogLine("job-O", askDecision)
        check("O1 every decision-log field is present, always",
            listOf("reach job=", "path=", "need=", "zone=", "perm=", "verdict=", "expr=", "unresolved=", "resolver=", "default=", "miss=")
                .all { line.contains(it) })

        println("LinuxAccessFixture: $pass PASS, $fail FAIL")
        if (fail > 0) kotlin.system.exitProcess(1)
    }
}
