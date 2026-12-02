package com.nova.agent

import java.io.File

/**
 * NotifyNoLargeIconFixture — host proof for the notification-logo
 * fix (owner order, 2026-11-26 06:33 EST, over his notification
 * shade screenshot): "Remove the logo on the right and keep the
 * left." Every Nova notification carries NO right-side large
 * picture — the left app icon (his mark, the small icon) only.
 * This supersedes the large-icon half of vc89 Change 13
 * (2026-11-18), which had put the real logo on the right of
 * every notification; the small-icon half of vc89 stands.
 *
 * The census is over EVERY notification poster in the tree,
 * found by census of the source (Notification.Builder /
 * NotificationCompat.Builder constructions + notify() /
 * startForeground posts), not from memory:
 *  - NovaNotify.kt — chat-reply post + card-waiting post
 *  - NovaWorkService.java — the foreground "running in the
 *    background" / working notification
 *  - NovaCronReceiver.java — scheduled-job alerts
 *  - NovaBlueprintReceiver.java — blueprint alerts
 *  - NovaReminderReceiver.java — reminder alerts
 *  - NovaBridge.java — bridge-posted notifications
 *  - NovaWakeWord.kt — the wake-word listening foreground
 *    notification (never carried a large icon; pinned so it
 *    never gains one)
 *    (BUILD 93 RE-PIN, 2026-11-27: the voice strip deletes
 *    NovaWakeWord.kt entire with the live call, by the
 *    owner's word — its poster leg leaves the census below
 *    and is replaced by an absence pin: the file is gone,
 *    so it can post nothing, large icon or otherwise.
 *    Build 93 / the voice strip is the authority for this
 *    re-pin. Every other poster leg stands as it was.)
 *
 * Pins, per poster class and for the whole tree:
 *  (a) the poster still builds and posts a notification and
 *      still sets its small icon (the left icon is KEPT);
 *  (b) the poster carries NO .setLargeIcon( call — no
 *      right-side large picture is attached;
 *  (c) whole-tree: no source file under project/src carries
 *      .setLargeIcon(, a BigPictureStyle, or the removed
 *      notifyLargeIcon helper — the large-icon road is gone,
 *      not merely unused at the known sites.
 *
 * What this does NOT prove: how the shade renders on the
 * owner's phone — his eyeball is the device gate.
 *
 * Usage: NotifyNoLargeIconFixture <tempdir> <treeRoot>
 * (a single argument is also accepted and read as treeRoot)
 */
object NotifyNoLargeIconFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(if (args.size >= 2) args[1] else args[0])
        val srcDir = File(root, "project/src/com/nova/agent")
        check("T0 src tree exists at project/src/com/nova/agent/", srcDir.isDirectory)
        if (!srcDir.isDirectory) {
            println("NotifyNoLargeIconFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }

        val posters = linkedMapOf(
            "NovaNotify.kt" to "chat-reply + card-waiting posts",
            "NovaWorkService.java" to "background-running foreground notification",
            "NovaCronReceiver.java" to "scheduled-job alerts",
            "NovaBlueprintReceiver.java" to "blueprint alerts",
            "NovaReminderReceiver.java" to "reminder alerts",
            "NovaBridge.java" to "bridge-posted notifications"
        )

        // BUILD 93 RE-PIN (2026-11-27): NovaWakeWord.kt stood
        // in the poster census above as the wake-word
        // listening foreground notification. The voice strip
        // deletes that file entire with the live call (the
        // owner's word), so the leg re-pins to the new truth:
        // the file is ABSENT — it posts no notification and
        // can never gain a large icon. Build 93 / the voice
        // strip is the authority for this re-pin.
        check(
            "T1 NovaWakeWord.kt is ABSENT (build 93 form): the wake-word poster left with the live call in the voice strip — it posts nothing",
            !File(srcDir, "NovaWakeWord.kt").isFile
        )

        for ((name, posterClass) in posters) {
            val f = File(srcDir, name)
            check("T1 $name exists ($posterClass)", f.isFile)
            if (!f.isFile) continue
            val text = f.readText()
            check(
                "(a) $name still builds a notification ($posterClass)",
                text.contains("Notification.Builder") || text.contains("NotificationCompat.Builder")
            )
            check(
                "(a) $name still sets its small icon — the left icon is kept ($posterClass)",
                text.contains(".setSmallIcon(")
            )
            val large = text.lines().count { it.contains(".setLargeIcon(") }
            check(
                "(b) $name attaches NO large icon — no right-side logo ($posterClass) (found: $large)",
                large == 0
            )
        }

        // ---------- (c) whole-tree census ----------
        val largeOffenders = mutableListOf<String>()
        val pictureOffenders = mutableListOf<String>()
        val helperOffenders = mutableListOf<String>()
        srcDir.walkTopDown().filter { it.isFile && (it.extension == "kt" || it.extension == "java") }.forEach { f ->
            val t = f.readText()
            if (t.contains(".setLargeIcon(")) largeOffenders.add(f.name)
            if (t.contains("BigPictureStyle")) pictureOffenders.add(f.name)
            if (t.contains("notifyLargeIcon")) helperOffenders.add(f.name)
        }
        check("(c) no src file calls setLargeIcon (offenders: $largeOffenders)", largeOffenders.isEmpty())
        check("(c) no src file builds a BigPictureStyle (offenders: $pictureOffenders)", pictureOffenders.isEmpty())
        check("(c) the notifyLargeIcon helper is gone with its callers (offenders: $helperOffenders)", helperOffenders.isEmpty())

        if (failures > 0) {
            println("NotifyNoLargeIconFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("NotifyNoLargeIconFixture: ALL PASS")
    }
}
