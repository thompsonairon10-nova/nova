package com.nova.agent

import java.io.File

/**
 * Vc107TargetFixture — host proof for vc107 / v15.5.20, the
 * target-level pins (W4 lane; INSPECTION-AND-DESIGN §2 +
 * track-b-target-census §§2–3, §7).
 *
 * vc107 drops targetSdkVersion 35 → 28 so Nova can run her
 * inside Linux (the W^X door). Every Build.VERSION.SDK_INT
 * site in the tree is DEVICE-driven and does not move; what
 * moves is the OS behaviour the platform keys off the app's
 * TARGET. This fixture pins the CODE PATHS that behaviour
 * flows through, host-side, in the Vc104 source-shape idiom.
 *
 * DEVICE PROOF PENDING — said plainly, here and in every
 * check name that touches an OS answer: no check in this
 * file claims what Android 17 will actually answer for a
 * target-28 app. The pins prove the app ASKS / REQUESTS /
 * PADS the way the census requires; the OS answers
 * themselves (POST_NOTIFICATIONS granted-by-default +
 * user-off readback, the photos-leg grant, single bottom
 * clearance on screen, exact-by-target alarms firing on
 * time, background FGS starts) are proven only on the
 * owner's phone, fresh-install AND update-in-place
 * (track-b C-19).
 *
 * Pins:
 *  M   Manifest end state: minSdk 26 / targetSdk 28, and
 *      the declarations the target-28 regimes ride on
 *      (POST_NOTIFICATIONS, the media trio, exact alarm,
 *      FGS + specialUse) all still declared.
 *  C-1 POST_NOTIFICATIONS (BLOCKING): no runtime request
 *      for POST_NOTIFICATIONS is reachable when the app's
 *      targetSdk ≤ 32, from ANY seat — the Settings page's
 *      1002 request, MainActivity's ask-once dispatch, and
 *      NovaBridge.notify()'s ask() — and every state read
 *      (Settings row, NovaNotify.permissionGranted,
 *      NovaBridge phoneState, NovaFirstRun's door) reads
 *      the platform state honestly at target ≤ 32:
 *      granted-by-default, with the owner's system-level
 *      off read as off via areNotificationsEnabled().
 *      A request fired at target ≤ 32 is the no-UI
 *      instant-deny shape vc102 killed in the PermDoor
 *      seat; a checkSelfPermission-only read at target 28
 *      risks reporting granted-by-default notifications
 *      as denied and suppressing every post.
 *  C-2 Photos leg (BLOCKING): NovaPhoneTools.filesPhotos
 *      selects its permission by the DEVICE's regime via
 *      NovaReachCore.mediaPermFor — BUILD 53 RE-PIN,
 *      pre-delivery (2026-11-23; gate-expectation fence,
 *      reason + sign-off in the lane's FENCE-RECORD.md):
 *      the original target-first selection WAS the defect
 *      (linuxaccess RC-1) — her target is pinned at 28, so
 *      the target-gated pick always chose
 *      READ_EXTERNAL_STORAGE, which Android 13+ cannot
 *      grant at all, and the leg stood permanently blocked
 *      while claiming it had asked. The chartered fix
 *      (owner's placement word 2026-11-22 22:43 EST) picks
 *      by the device: SDK >= 33 -> READ_MEDIA_IMAGES (with
 *      the partial-access leg), below -> the legacy
 *      READ_EXTERNAL_STORAGE.
 *  C-9 Edge-to-edge (BLOCKING, visual on device): ONE
 *      owner for the bottom inset. At target 28 the
 *      framework's decor-fits layout owns the nav-bar
 *      clearance, so the insets wiring must feed
 *      NovaInsets.bottomClearance a system bottom of 0 —
 *      the manual clearance keeps only the IME leg. At
 *      target ≥ 35 (edge-to-edge enforced) the manual
 *      leg owns it again. The gate lives in the WIRING
 *      (NovaMainActivity's listener, NovaLogin's gate
 *      listener); NovaInsets' law itself stays pure,
 *      target-blind, max-never-sum. POST-PANEL GEOMETRY
 *      (W3b, the owner's 20:01 amendment): the terminal
 *      dock that also consumed this decision is deleted
 *      entire in vc107, so there is no dock leg to pin —
 *      the surfaces below (face column, drawer, Her
 *      overlay) are the whole post-panel set.
 *  C-6 Exact alarms: the schedule decision in all four
 *      receiver sites stays `device ≥ 31 &&
 *      canScheduleExactAlarms()` → setExactAndAllowWhileIdle
 *      with the inexact fallback standing. The manager's
 *      answer is the target-sensitive half: at target 28
 *      it returns true by target, so these paths produce
 *      ungranted-exact alarms with NO grant check anywhere
 *      (no checkSelfPermission(SCHEDULE_EXACT_ALARM)
 *      exists in any of these files).
 *  C-7 Foreground service: NovaWorkService's five
 *      starters keep the device-≥26 startForegroundService
 *      form with refusals reported (never hidden), the
 *      typed startForeground stays device-≥34-only with
 *      the plain form beneath it, and the receiver
 *      background starters (link check, cron, catch-up
 *      wake) still hand to it. At target 28 the OS-side
 *      background-start and type regimes lift; the code
 *      paths above are what they flow through.
 *  D   Direct-route regression guard: no vc103
 *      NovaDirect* file reads
 *      applicationInfo.targetSdkVersion (or
 *      applicationInfo at all) — the drop must not move
 *      the direct route; NovaDirectAdb still hands the
 *      DEVICE api to libadb-android.
 *
 * Usage: Vc107TargetFixture <tempdir> <treeRoot> — any arg
 * may be the tree root, the project dir, or the agent
 * source dir; the production sources are located from the
 * first arg that resolves (the Vc104 idiom). With no
 * resolvable root the source legs are SKIPPED and said so.
 */
object Vc107TargetFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, cond: Boolean, detail: Any? = "") {
        if (cond) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    private fun finish() {
        println("VC107-TARGET: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    /** Substring from the first [from] marker to the next
     *  [to] marker after it (Vc104's region idiom). */
    private fun region(src: String, from: String, to: String): String {
        val a = src.indexOf(from)
        if (a < 0) return ""
        val b = src.indexOf(to, a + from.length)
        return if (b > a) src.substring(a, b) else src.substring(a)
    }

    /** A bounded window starting at [from] (for Java doors
     *  whose next-function marker is not a stable string). */
    private fun window(src: String, from: String, len: Int): String {
        val a = src.indexOf(from)
        if (a < 0) return ""
        return src.substring(a, minOf(src.length, a + len))
    }

    private fun occurrences(src: String, needle: String): Int =
        if (needle.isEmpty()) 0 else src.split(needle).size - 1

    private fun treeRoot(args: Array<String>): File? {
        val candidates = ArrayList<File>()
        for (a in args) {
            candidates.add(File(a))
            candidates.add(File(a, "tree"))
            candidates.add(File(a, "project"))
        }
        candidates.add(File("."))
        candidates.add(File("tree"))
        for (c in candidates) {
            if (File(c, "project/AndroidManifest.xml").isFile) return c
            if (File(c, "AndroidManifest.xml").isFile && c.name == "project") return c.parentFile
        }
        return null
    }

    @JvmStatic
    fun main(args: Array<String>) {
        pureLawSection()
        val root = treeRoot(args)
        if (root == null) {
            println("SKIP source pins: production source tree not readable from the harness host")
            finish()
            return
        }
        val agentDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(agentDir, name)
            return if (f.isFile) f.readText() else ""
        }
        val manifestFile = File(root, "project/AndroidManifest.xml")
        val manifest = if (manifestFile.isFile) manifestFile.readText() else ""
        manifestSection(manifest)
        c1Section(src("NovaSettings.kt"), src("MainActivity.java"), src("NovaNotify.kt"), src("NovaBridge.java"), src("NovaFirstRun.kt"))
        c2Section(src("NovaPhoneTools.kt"), src("NovaReach.kt"))
        c9Section(src("NovaMainActivity.kt"), src("NovaLogin.kt"), src("NovaInsets.kt"))
        c6Section(src("NovaReminderReceiver.java"), src("NovaCronReceiver.java"), src("NovaBlueprintReceiver.java"), src("NovaBridge.java"))
        c7Section(src("NovaWorkService.java"), src("NovaLinkReceiver.java"), src("NovaCronReceiver.java"), src("NovaReminderReceiver.java"), manifest)
        directSection(agentDir, src("NovaDirectAdb.java"))
        finish()
    }

    // ---------- the pure law (compiled production NovaInsets) ----------

    private fun pureLawSection() {
        check(
            "vc107 target C-9 law: NovaInsets.bottomClearance(0, 0) == 0 (no insets, no pad — shipped geometry)",
            NovaInsets.bottomClearance(0, 0) == 0
        )
        check(
            "vc107 target C-9 law: bottomClearance(nav, 0) == nav exactly (the manual leg, when it owns, adds nothing extra)",
            NovaInsets.bottomClearance(126, 0) == 126
        )
        check(
            "vc107 target C-9 law: bottomClearance is the MAX, never the sum (nav 126 + IME 840 -> 840, not 966)",
            NovaInsets.bottomClearance(126, 840) == 840 && NovaInsets.bottomClearance(42, 840) == 840
        )
        check(
            "vc107 target C-9 law: bottomPadding grows the designed base only past it (max(base, clearance))",
            NovaInsets.bottomPadding(126, 0, 72) == 126 && NovaInsets.bottomPadding(42, 0, 72) == 72
        )
    }

    // ---------- M: the manifest end state ----------

    private fun manifestSection(manifest: String) {
        check("vc107 target M: project/AndroidManifest.xml readable", manifest.isNotEmpty())
        check(
            "vc107 target M: uses-sdk pins the drop's end state — minSdkVersion 26 / targetSdkVersion 28, one line",
            manifest.contains("<uses-sdk android:minSdkVersion=\"26\" android:targetSdkVersion=\"28\" />")
        )
        check(
            "vc107 target M: no targetSdkVersion 35 remains in the manifest",
            !manifest.contains("android:targetSdkVersion=\"35\"")
        )
        check(
            "vc107 target M: POST_NOTIFICATIONS stays DECLARED (the regime not applying at 28 is no reason to undeclare it)",
            manifest.contains("<uses-permission android:name=\"android.permission.POST_NOTIFICATIONS\" />")
        )
        check(
            "vc107 target M: the media trio stands — READ_MEDIA_IMAGES + READ_MEDIA_VISUAL_USER_SELECTED + READ_EXTERNAL_STORAGE capped at maxSdkVersion 32 (a DEVICE cap)",
            manifest.contains("<uses-permission android:name=\"android.permission.READ_MEDIA_IMAGES\" />") &&
                manifest.contains("<uses-permission android:name=\"android.permission.READ_MEDIA_VISUAL_USER_SELECTED\" />") &&
                manifest.contains("<uses-permission android:name=\"android.permission.READ_EXTERNAL_STORAGE\" android:maxSdkVersion=\"32\" />")
        )
        check(
            "vc107 target M: SCHEDULE_EXACT_ALARM stays declared (harmless surplus at 28 — C-6's exact-by-target needs no grant)",
            manifest.contains("<uses-permission android:name=\"android.permission.SCHEDULE_EXACT_ALARM\" />")
        )
        check(
            "vc107 target M: FOREGROUND_SERVICE + FOREGROUND_SERVICE_SPECIAL_USE stay declared and NovaWorkService keeps its specialUse type (inert at 28, required again if target ever rises — C-7)",
            manifest.contains("<uses-permission android:name=\"android.permission.FOREGROUND_SERVICE\" />") &&
                manifest.contains("<uses-permission android:name=\"android.permission.FOREGROUND_SERVICE_SPECIAL_USE\" />") &&
                manifest.contains("android:foregroundServiceType=\"specialUse\"")
        )
    }

    // ---------- C-1: POST_NOTIFICATIONS at target 28 ----------

    private fun c1Section(settings: String, mainActivity: String, notify: String, bridge: String, firstRun: String) {
        check(
            "vc107 target C-1: all five notification seats readable (NovaSettings / MainActivity / NovaNotify / NovaBridge / NovaFirstRun)",
            settings.isNotEmpty() && mainActivity.isNotEmpty() && notify.isNotEmpty() && bridge.isNotEmpty() && firstRun.isNotEmpty()
        )

        // The Settings notifications page: its read + its ask.
        val page = region(settings, "fun notificationsPage", "private fun openSystemNotificationSettings")
        check("vc107 target C-1: the Settings notifications page exists", page.isNotEmpty())
        check(
            "vc107 target C-1: the Settings page's granted read is TARGET-aware (applicationInfo.targetSdkVersion consulted on the page)",
            page.contains("applicationInfo.targetSdkVersion")
        )
        check(
            // vc130 FREEZE RE-POINT (2026-11-21; fence §6e): the platform read moved
            // out of the page into NovaSettings.notificationsBlocked() in the
            // reskin — the page calls the helper, and the helper holds the
            // target-aware read. The pin follows the read to its new home.
            "vc107 target C-1: at target <= 32 the Settings row reads the platform state via areNotificationsEnabled() — granted-by-default true, the owner's system-level off read as off (DEVICE PROOF PENDING: the OS answer itself)",
            page.contains("notificationsBlocked(act)") &&
                region(settings, "fun notificationsBlocked", "\n    fun ").contains("areNotificationsEnabled()") &&
                region(settings, "fun notificationsBlocked", "\n    fun ").contains("targetSdkVersion <= 32")
        )
        val idxReq = page.indexOf("requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1002)")
        val guardIdx = maxOf(
            page.lastIndexOf("targetSdkVersion >= 33", idxReq),
            page.lastIndexOf("targetSdkVersion > 32", idxReq)
        )
        check(
            "vc107 target C-1: the page's 1002 POST_NOTIFICATIONS request still exists but sits BEHIND a target >= 33 condition — unreachable at target <= 32, so no no-UI instant-deny request can fire at 28",
            idxReq >= 0 && guardIdx >= 0 && guardIdx < idxReq,
            "req=$idxReq guard=$guardIdx"
        )
        check(
            "vc107 target C-1: the ask button's old device-only gate (!permGranted && SDK_INT >= 33) is gone from the page — device level alone no longer opens the ask at target 28",
            !page.contains("!permGranted && Build.VERSION.SDK_INT >= 33")
        )

        // The ask-once dispatch: the catalogue stands, the
        // dispatch skips POST_NOTIFICATIONS at target <= 32.
        val catalogue = region(mainActivity, "public static final String[] ALL_PERMISSIONS", "};")
        check(
            "vc107 target C-1: ALL_PERMISSIONS still CATALOGUES POST_NOTIFICATIONS (the catalogue is not the ask — the dispatch is)",
            catalogue.contains("Manifest.permission.POST_NOTIFICATIONS")
        )
        val dispatch = region(mainActivity, "public static void requestAllPermissions(Activity a)", "/** The gate")
        check("vc107 target C-1: the ask-once dispatch exists", dispatch.isNotEmpty())
        check(
            "vc107 target C-1: the ask-once dispatch reads the app's targetSdkVersion",
            dispatch.contains("getApplicationInfo().targetSdkVersion")
        )
        check(
            "vc107 target C-1: the dispatch SKIPS POST_NOTIFICATIONS when targetSdkVersion <= 32 (the entry is never added to the request list at 28)",
            dispatch.contains("Manifest.permission.POST_NOTIFICATIONS") &&
                (dispatch.contains("targetSdkVersion <= 32") || dispatch.contains("targetSdkVersion < 33")) &&
                dispatch.contains("continue")
        )

        // NovaNotify's posting gate.
        val granted = region(notify, "private fun permissionGranted", "private fun novaName")
        check("vc107 target C-1: NovaNotify.permissionGranted exists", granted.isNotEmpty())
        check(
            "vc107 target C-1: NovaNotify.permissionGranted is target-aware and its target <= 32 leg reads areNotificationsEnabled() — a granted-by-default phone never suppresses her posts as permission-denied at 28 (DEVICE PROOF PENDING: the OS answer itself)",
            granted.contains("applicationInfo.targetSdkVersion") && granted.contains("areNotificationsEnabled()")
        )
        check(
            "vc107 target C-1: NovaNotify's poster still NEVER asks (its header law stands — no requestPermissions anywhere in NovaNotify)",
            !notify.contains("requestPermissions")
        )

        // NovaBridge: notify()'s ask + the phoneState read.
        val notifyDoor = window(bridge, "public String notify(String title, String text)", 2600)
        check("vc107 target C-1: NovaBridge.notify() exists", notifyDoor.isNotEmpty())
        check(
            "vc107 target C-1: notify()'s POST_NOTIFICATIONS ask is gated on the TARGET regime as well as the device (targetSdkVersion >= 33 in the ask condition) — unreachable at 28",
            notifyDoor.contains("applicationInfo.targetSdkVersion") && notifyDoor.contains("targetSdkVersion >= 33")
        )
        val stateRead = region(bridge, "boolean np = true;", "o.put(\"notifPost\", np);")
        check(
            "vc107 target C-1: phoneState's notifPost read is target-aware — at target <= 32 it reports areNotificationsEnabled(), not a raw checkSelfPermission the platform may answer denied for a granted-by-default app",
            stateRead.contains("targetSdkVersion") && stateRead.contains("areNotificationsEnabled")
        )
        val reminderNote = window(bridge, "NovaReminderReceiver.isScheduled(activity, id)", 1600)
        check(
            "vc107 target C-1: the reminder path's notification note keeps its device >= 33 shape and fires NO ask (note only — the ask seats are the three pinned above)",
            reminderNote.contains("Build.VERSION.SDK_INT >= 33 && !has(Manifest.permission.POST_NOTIFICATIONS)") &&
                reminderNote.contains("Nova's notification permission is off") &&
                !reminderNote.contains("ask(Manifest.permission.POST_NOTIFICATIONS)")
        )

        // NovaFirstRun's notifications door. The pin binds
        // the RECONCILE leg (the live check that completes
        // the door), not doorPrompt's copy: region() takes
        // the FIRST "DOOR_NOTIFICATIONS ->" in the file,
        // which is the prompt text, so the reconcile body
        // is extracted first and the door leg read inside
        // it (W4b repair — the original binding could never
        // pass, whatever the production leg said).
        val reconcile = region(firstRun, "private fun reconcile", "private fun postToSetupChat")
        check("vc107 target C-1: NovaFirstRun.reconcile exists (the first-run door's live check)", reconcile.isNotEmpty())
        val door = region(reconcile, "DOOR_NOTIFICATIONS ->", "DOOR_APPEARANCE")
        check(
            "vc107 target C-1: the first-run notifications door completes at target <= 32 on the platform read (targetSdkVersion + areNotificationsEnabled in the reconcile leg's condition) — a fresh install at 28 never waits on a grant the regime does not use",
            door.contains("targetSdkVersion") && door.contains("areNotificationsEnabled")
        )
    }

    // ---------- C-2: the device_files photos leg ----------

    private fun c2Section(phoneTools: String, reach: String) {
        check("vc107 target C-2: NovaPhoneTools readable", phoneTools.isNotEmpty())
        val leg = region(phoneTools, "private fun filesPhotos", "private fun filesList")
        check("vc107 target C-2: the device_files photos leg exists", leg.isNotEmpty())
        // BUILD 53 RE-PIN (see the header): the pick is the DEVICE's
        // regime through the NovaReach seam — the app's target is
        // never consulted for it (the target-gated pick was RC-1).
        check(
            "vc107 target C-2: the leg's permission selection is the DEVICE-regime seam — filesPhotos picks via NovaReachCore.mediaPermFor(Build.VERSION.SDK_INT)",
            leg.contains("NovaReachCore.mediaPermFor(Build.VERSION.SDK_INT)")
        )
        check(
            "vc107 target C-2: the app's TARGET is never consulted for the pick (no applicationInfo.targetSdkVersion in filesPhotos — the RC-1 dead branch is gone)",
            !leg.contains("applicationInfo.targetSdkVersion")
        )
        check(
            "vc107 target C-2: both selection legs stand in the seam — mediaPermFor: device >= 33 -> READ_MEDIA_IMAGES, below -> READ_EXTERNAL_STORAGE (the legacy leg for pre-33 devices)",
            reach.contains("fun mediaPermFor(sdkInt: Int)") &&
                reach.contains("if (sdkInt >= 33) \"android.permission.READ_MEDIA_IMAGES\"") &&
                reach.contains("\"android.permission.READ_EXTERNAL_STORAGE\"")
        )
        check(
            "vc107 target C-2: the partial-access leg stands — selected-photos access (READ_MEDIA_VISUAL_USER_SELECTED) proceeds and is named, not read as a wall",
            leg.contains("READ_MEDIA_VISUAL_USER_SELECTED") && leg.contains("Partial access")
        )
        check(
            "vc107 target C-2: the selected permission still flows through the one missingPerm door (check + ask + plain naming in the result — DEVICE PROOF PENDING: the grant on Android 17)",
            leg.contains("missingPerm(ctx, perm, \"Photos / media read\")")
        )
    }

    // ---------- C-9: single-owner bottom clearance ----------

    private fun c9Section(mainActivity: String, login: String, insets: String) {
        check(
            "vc107 target C-9: all three insets files readable (NovaMainActivity / NovaLogin / NovaInsets)",
            mainActivity.isNotEmpty() && login.isNotEmpty() && insets.isNotEmpty()
        )
        val listener = region(mainActivity, "root.setOnApplyWindowInsetsListener", "// NO ISLAND ON THE FACE")
        check("vc107 target C-9: the face root's insets listener exists", listener.isNotEmpty())
        check(
            "vc107 target C-9: the listener's API >= 30 leg feeds the manual clearance a system bottom of 0 at target < 35 — the FRAMEWORK owns the nav-bar clearance at 28, the manual leg keeps only the IME (DEVICE PROOF PENDING: the on-screen geometry)",
            listener.contains("sysBottomInset = if (applicationInfo.targetSdkVersion >= 35) sb.bottom else 0")
        )
        check(
            "vc107 target C-9: the listener's pre-30 leg carries the same target gate (no ungated systemWindowInsetBottom reaches the clearance)",
            listener.contains("sysBottomInset = if (applicationInfo.targetSdkVersion >= 35) insets.systemWindowInsetBottom else 0")
        )
        check(
            // RE-PIN (owner rider 1, 2026-11-21 17:27 EST,
            // unified-loop build): the Her overlay is
            // DELETED with her page, so its application of
            // the decision leaves with it — the count is 2
            // (face column + drawer). (History: 3 was the
            // POST-PANEL count — the terminal dock that once
            // consumed this decision was deleted entire in
            // vc107 and owned no fourth application.)
            "vc107 target C-9 (rider-1 re-pin): every full-height surface still takes its bottom from the ONE NovaInsets decision over the gated capture (face column + drawer — exactly 2 bottomClearance(sysBottomInset, imeBottom) applications, no surface re-derives)",
            occurrences(mainActivity, "NovaInsets.bottomClearance(sysBottomInset, imeBottom)") == 2,
            "count=${occurrences(mainActivity, "NovaInsets.bottomClearance(sysBottomInset, imeBottom)")}"
        )
        check(
            "vc107 target C-9: NovaInsets' law itself stays target-blind (no targetSdkVersion in NovaInsets.kt — the single-owner fix lives in the wiring, never in the law)",
            insets.contains("fun bottomClearance(sysBottomInset: Int, imeBottom: Int): Int") && !insets.contains("targetSdkVersion")
        )
        check(
            "vc107 target C-9: the login gate's own listener carries the same target gate on BOTH legs (its bottom padGate leg cannot double-apply at 28 either)",
            login.contains("padGate(sb.top, if (act.applicationInfo.targetSdkVersion >= 35) sb.bottom else 0, ime.bottom)") &&
                login.contains("if (act.applicationInfo.targetSdkVersion >= 35) insets.systemWindowInsetBottom else 0")
        )
    }

    // ---------- C-6: exact alarms at target 28 ----------

    private fun c6Section(reminder: String, cron: String, blueprint: String, bridge: String) {
        check(
            "vc107 target C-6: all four exact-alarm files readable (Reminder / Cron / Blueprint receivers + NovaBridge)",
            reminder.isNotEmpty() && cron.isNotEmpty() && blueprint.isNotEmpty() && bridge.isNotEmpty()
        )
        val gate = "Build.VERSION.SDK_INT >= 31 && am.canScheduleExactAlarms()"
        check(
            "vc107 target C-6: the reminder receiver's BOTH schedule sites (schedule + scheduleWake) keep the device >= 31 && canScheduleExactAlarms() gate into setExactAndAllowWhileIdle — the manager's target-sensitive answer is what flips them exact at 28 (DEVICE PROOF PENDING: a reminder firing on the minute at 28)",
            occurrences(reminder, gate) == 2 && reminder.contains("am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, whenMillis, pi)"),
            "gates=${occurrences(reminder, gate)}"
        )
        check(
            "vc107 target C-6: the cron receiver's scheduleJob keeps the same gate + exact call (ARM_EXACT at 28 without the grant)",
            occurrences(cron, gate) == 1 && cron.contains("am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, whenMillis, pi)")
        )
        check(
            "vc107 target C-6: the blueprint receiver's schedule keeps the same gate + exact call",
            occurrences(blueprint, gate) == 1 && blueprint.contains("am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, whenMillis, pi)")
        )
        check(
            "vc107 target C-6: the inexact fallbacks stand beneath every exact leg (setAndAllowWhileIdle / set) — a manager answer of false still schedules, honestly inexact",
            reminder.contains("am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, whenMillis, pi)") &&
                cron.contains("am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, whenMillis, pi)") &&
                blueprint.contains("am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, whenMillis, pi)")
        )
        val allowed = region(reminder, "public static boolean exactAlarmsAllowed", "// ---------- v12")
        check(
            "vc107 target C-6: exactAlarmsAllowed keeps its shape (device < 31 -> true; else the manager's answer) — at 28 on Android 17 the manager answers true BY TARGET, so the reminder note and the settings door read exact-allowed with no grant",
            allowed.contains("if (Build.VERSION.SDK_INT < 31) return true;") && allowed.contains("am.canScheduleExactAlarms()")
        )
        val settingsDoor = window(bridge, "public String openExactAlarmSettings()", 1400)
        check(
            "vc107 target C-6: NovaBridge's exact-alarm settings door still consults exactAlarmsAllowed (at 28 it answers 'already allowed' before opening any settings page)",
            settingsDoor.contains("NovaReminderReceiver.exactAlarmsAllowed(activity)") &&
                settingsDoor.contains("This Android version does not gate exact alarms")
        )
        check(
            "vc107 target C-6: NO grant check gates exactness anywhere in these files (no checkSelfPermission / has() over SCHEDULE_EXACT_ALARM — exactness rides the manager's target-sensitive answer alone)",
            !reminder.contains("SCHEDULE_EXACT_ALARM)") && !cron.contains("checkSelfPermission") &&
                !blueprint.contains("checkSelfPermission") &&
                !bridge.contains("has(Manifest.permission.SCHEDULE_EXACT_ALARM)") &&
                !bridge.contains("checkSelfPermission(Manifest.permission.SCHEDULE_EXACT_ALARM)")
        )
    }

    // ---------- C-7: foreground service at target 28 ----------

    private fun c7Section(work: String, linkReceiver: String, cronReceiver: String, reminderReceiver: String, manifest: String) {
        check(
            "vc107 target C-7: NovaWorkService + the three receiver starters readable",
            work.isNotEmpty() && linkReceiver.isNotEmpty() && cronReceiver.isNotEmpty() && reminderReceiver.isNotEmpty()
        )
        check(
            "vc107 target C-7: all FIVE starters (start / startPresence / startChatReply / startCronJob / startLinkCheck) keep the device >= 26 startForegroundService form — the call the OS stops restricting at target 28 (DEVICE PROOF PENDING: a background start with the app killed at 28)",
            occurrences(work, "ctx.startForegroundService(i);") == 5 && occurrences(work, "if (Build.VERSION.SDK_INT >= 26)") >= 5,
            "starts=${occurrences(work, "ctx.startForegroundService(i);")}"
        )
        check(
            "vc107 target C-7: every starter reports a refusal instead of hiding it (the NovaWork Log.w refusal lines stand)",
            work.contains("\"work service start refused\"") && work.contains("\"presence service start refused\"") &&
                work.contains("\"chat-reply service start refused\"") && work.contains("\"cron-run service start refused\"") &&
                work.contains("\"link-check service start refused\"")
        )
        val fg = region(work, "private void startForegroundWithLabel", "static void ensureChannel")
        check(
            "vc107 target C-7: startForeground takes the TYPED form only on device >= 34, the plain form beneath it — at 28 no type is required at startForeground and the plain leg is what runs on the owner's phone either way",
            fg.contains("if (Build.VERSION.SDK_INT >= 34)") &&
                fg.contains("startForeground(NOTIFICATION_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);") &&
                fg.contains("startForeground(NOTIFICATION_ID, n);")
        )
        check(
            "vc107 target C-7: the background starters still hand in from the receivers — link check (NovaLinkReceiver), cron (NovaCronReceiver), catch-up wake (NovaReminderReceiver)",
            linkReceiver.contains("NovaWorkService.startLinkCheck(ctx);") &&
                cronReceiver.contains("NovaWorkService.startCronJob(ctx, jobId);") &&
                reminderReceiver.contains("NovaWorkService.start(ctx,")
        )
        check(
            "vc107 target C-7: the manifest keeps the service's specialUse subtype property (inert at 28, part of the type machinery that must stand if target rises)",
            manifest.contains("android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE")
        )
    }

    // ---------- D: the direct route must not move ----------

    private fun directSection(agentDir: File, adb: String) {
        val directFiles = listOf(
            "NovaDirectLink.java", "NovaDirectServer.java", "NovaDirectApi.java",
            "NovaDirectPair.java", "NovaDirectAdb.java", "NovaDirectCert.java",
            "NovaDirectProvider.java", "NovaDirectBoot.java"
        )
        for (name in directFiles) {
            val f = File(agentDir, name)
            val text = if (f.isFile) f.readText() else ""
            check(
                "vc107 target D: $name exists and reads NO target state (no targetSdkVersion, no applicationInfo — the drop does not move the direct route)",
                text.isNotEmpty() && !text.contains("targetSdkVersion") && !text.contains("applicationInfo")
            )
        }
        check(
            "vc107 target D: NovaDirectAdb still hands the DEVICE api to libadb-android (setApi(Build.VERSION.SDK_INT) — device-driven, unchanged at 28)",
            adb.contains("setApi(Build.VERSION.SDK_INT)")
        )
    }
}
