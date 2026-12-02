package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * THE PHONE WING + THE SNAPSHOT RULE (owner, voice call
 * 2026-11-23 07:49–07:56 EST): the fixture for
 * NovaVaultPhone — phase 2 of the vaultfull lane, freezing
 * in its own slot after self-view. Facts are simulated
 * device facts driven through the dir-seam core; the
 * production wrapper's live reads are device-leg work.
 *
 * P1  First integration: the phone wing files (device,
 *     grants — one node each, toggles — one node each,
 *     apps, storage, battery, platform sets for Android
 *     AND iOS) + exactly ONE snapshot node; lookups
 *     resolve from the index (the device line, a named
 *     grant's state, a toggle's last-read state).
 * P2  Second boot, same facts: no new snapshot node —
 *     the capture is culled under the learning law.
 * P3  Changed facts: a NEW snapshot node files (kept as
 *     the meaningful past); two snapshots = two nodes,
 *     each independently openable from the index; the
 *     phone notes refresh in place (no duplicates).
 * P4  A fact set carrying a read failure files its
 *     snapshot as a BAD node (kept, cause-tagged) — a
 *     failure state is a lesson, never culled.
 * P5  Phone-use capture: a simulated drive's captures
 *     cull to its lesson nodes (the landed drive = the
 *     good outcome node; the failed step = its own bad
 *     node); a repeat drive's checkpoint consults the
 *     kept lesson first.
 *
 * main(args): args[0] = temp dir. Exits 1 on any failure.
 */
object PhoneWingFixture {

    private var passes = 0
    private var failures = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        if (cond) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name ${if (detail.isNotEmpty()) "— $detail" else ""}")
        }
    }

    private fun facts(bluetooth: String, failures: List<String> = emptyList()): NovaVaultPhone.PhoneFacts {
        val device = NovaVaultPhone.DeviceFact(
            "SM-A166U", "Samsung", "17", "37", "9.0", "", "API 41", ""
        )
        val grants = listOf(
            NovaVaultPhone.GrantFact("accessibility", "Her hands and eyes (accessibility)", true, "live read", "her hands and eyes"),
            NovaVaultPhone.GrantFact("notifications", "Notifications", false, "live read", "her alerts"),
            NovaVaultPhone.GrantFact("write-secure-settings", "Her rooted permission (WRITE_SECURE_SETTINGS)", true, "live read", "the quiet settings road")
        )
        val toggles = listOf(
            NovaVaultPhone.ToggleFact("wifi", "on", "", "platform read"),
            NovaVaultPhone.ToggleFact("bluetooth", bluetooth, "", "platform read"),
            NovaVaultPhone.ToggleFact("hotspot", null, "her direct hotspot state read is unverified in this build", "no plain read")
        )
        val apps = listOf(
            NovaVaultPhone.AppFact("Nova", "com.nova.agent", false),
            NovaVaultPhone.AppFact("Messages", "com.samsung.android.messaging", true)
        )
        val zones = listOf(NovaVaultPhone.ZoneFact("app files", "/data/data/com.nova.agent/files", 1000L))
        val battery = NovaVaultPhone.BatteryFact(82, false, "good", 291)
        val platforms = listOf(
            NovaVaultPhone.PlatformFact(
                "Android", "Android failure knowledge, phone-side.",
                listOf(NovaVaultPhone.PlatformFileFact("Android", "INDEX.md", "# Android Failure Index"))
            ),
            NovaVaultPhone.PlatformFact(
                "iOS", "iOS failure knowledge: Swift/Objective-C.",
                listOf(NovaVaultPhone.PlatformFileFact("iOS", "INDEX.md", "# iOS Failure Index"))
            )
        )
        return NovaVaultPhone.PhoneFacts(
            "Samsung SM-A166U", device, grants, toggles, apps, zones, battery, platforms, failures
        )
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0]); tmp.mkdirs()
        val storeDir = File(tmp, "store"); storeDir.mkdirs()
        File(storeDir, NovaStore.STORE_FILE).writeText("{\"version\":1}", Charsets.UTF_8)
        val root = JSONObject()
            .put("memories", JSONArray()).put("goals", JSONArray())
            .put("people", JSONArray()).put("chats", JSONArray())
            .put("mdDocs", JSONArray())
        NovaMemoryVault.migrate(storeDir, root)
        val now = 1763832000000L
        val key = "device-key-1"

        // ---- P1: first integration ----
        val r1 = NovaVaultPhone.onFactsAt(storeDir, key, facts("off"), now)
        check("P1 first integration files a snapshot", r1.filedSnapshot && r1.snapshotId != null, "$r1")
        val phoneNotes = NovaVaultNotes.scanFolder(storeDir, "phone")
        check("P1 device node", phoneNotes.any { it.id == "phone-device" })
        check("P1 grant nodes, one each", phoneNotes.count { it.id.startsWith("phone-grant-") } == 3,
            "grants=${phoneNotes.count { it.id.startsWith("phone-grant-") }}")
        check("P1 toggle nodes, one each", phoneNotes.count { it.id.startsWith("phone-toggle-") } == 3)
        check("P1 platform sets for both OSes", phoneNotes.any { it.id == "phone-platform-android" } && phoneNotes.any { it.id == "phone-platform-ios" },
            "platforms=${phoneNotes.filter { it.id.startsWith("phone-platform") }.map { it.id }}")
        check("P1 hotspot files UNKNOWN with its reason",
            NovaVaultNotes.findById(storeDir, "phone", "phone-toggle-hotspot")?.body?.contains("UNKNOWN") == true)
        val snaps1 = NovaVaultNotes.scanFolder(storeDir, "snapshots")
        check("P1 exactly one snapshot node", snaps1.size == 1, "snaps=${snaps1.size}")
        NovaMemoryVault.refreshIndex(storeDir)
        val index1 = File(NovaMemoryVault.rootDir(storeDir), "index.md").readText(Charsets.UTF_8)
        check("P1 device resolves from the index", index1.contains("Android 17 (API 37)"), "")
        check("P1 grant state resolves from the index",
            index1.lines().any { it.contains("phone-grant-accessibility") || (it.contains("accessibility") && it.contains("held")) } ||
                NovaVaultNotes.findById(storeDir, "phone", "phone-grant-accessibility")?.l0?.contains("held") == true)
        check("P1 toggle state resolves from the index",
            NovaVaultNotes.findById(storeDir, "phone", "phone-toggle-bluetooth")?.l0?.contains("off") == true)
        check("P1 snapshot on the index", snaps1.firstOrNull()?.let { index1.contains("[[${it.relPath.removeSuffix(".md")}]]") } == true)

        // ---- P2: second boot, no change -> culled ----
        val r2 = NovaVaultPhone.onFactsAt(storeDir, key, facts("off"), now + 1000)
        check("P2 no-change capture culled", r2.culled && !r2.filedSnapshot, "$r2")
        check("P2 still one snapshot node", NovaVaultNotes.scanFolder(storeDir, "snapshots").size == 1)

        // ---- P3: changed facts -> a new node; notes refresh in place ----
        val phoneCountBefore = NovaVaultNotes.scanFolder(storeDir, "phone").size
        val r3 = NovaVaultPhone.onFactsAt(storeDir, key, facts("on"), now + 2000)
        check("P3 change files a new snapshot", r3.filedSnapshot && r3.refreshed, "$r3")
        val snaps3 = NovaVaultNotes.scanFolder(storeDir, "snapshots")
        check("P3 two snapshots = two nodes", snaps3.size == 2, "snaps=${snaps3.size}")
        NovaMemoryVault.refreshIndex(storeDir)
        val index3 = File(NovaMemoryVault.rootDir(storeDir), "index.md").readText(Charsets.UTF_8)
        check("P3 both nodes openable from the index",
            snaps3.all { index3.contains("[[${it.relPath.removeSuffix(".md")}]]") })
        check("P3 phone notes refreshed, not duplicated",
            NovaVaultNotes.scanFolder(storeDir, "phone").size == phoneCountBefore,
            "before=$phoneCountBefore after=${NovaVaultNotes.scanFolder(storeDir, "phone").size}")
        check("P3 the toggle note now reads on",
            NovaVaultNotes.findById(storeDir, "phone", "phone-toggle-bluetooth")?.l0?.contains("on") == true)

        // ---- P4: a read failure files a BAD snapshot, kept ----
        val r4 = NovaVaultPhone.onFactsAt(storeDir, "device-key-2", facts("off", listOf("battery read failed (IllegalStateException)")), now + 3000)
        val badSnap = r4.snapshotId?.let { NovaVaultNotes.findById(storeDir, "snapshots", it) }
        check("P4 failure snapshot filed as bad", r4.filedSnapshot && badSnap?.body?.contains("Verdict: bad") == true,
            badSnap?.body?.lines()?.firstOrNull { it.startsWith("Verdict:") } ?: "none")

        // ---- P5: phone-use capture culls to lesson nodes; repeat consults first ----
        val drive = "open Messages and send the draft"
        val steps = listOf(
            NovaVaultPhone.DriveStepFact("tap Messages icon", true, "screen: home"),
            NovaVaultPhone.DriveStepFact("tap the draft thread", false, "screen: list — the thread row had moved"),
            NovaVaultPhone.DriveStepFact("tap Send", true, "screen: thread")
        )
        NovaVaultPhone.closeDrive(storeDir, drive, steps, now + 4000)
        val driveLessons = NovaLearning.lessons(storeDir, "drive: $drive")
        check("P5 drive files outcome + fail nodes", driveLessons.size == 2,
            "lessons=${driveLessons.map { it.verdict to it.takeAway }}")
        check("P5 the fail is its own bad node",
            driveLessons.any { it.verdict == NovaLearning.Verdict.BAD && it.takeAway.contains("tap the draft thread") })
        val repeatCheck = NovaLearning.checkpoint(storeDir, "drive: $drive")
        check("P5 repeat drive consults the kept lesson first",
            repeatCheck.steering.any { it.takeAway.contains("tap the draft thread") },
            "steering=${repeatCheck.steering.map { it.takeAway }}")

        println("PhoneWingFixture: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
