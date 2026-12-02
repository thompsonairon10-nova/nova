package com.nova.agent

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Vc89NotifyIconFixture — host proof for vc89 Change 13
 * (owner order, 2026-11-18 17:41 EST): HIS LOGO ON HER
 * NOTIFICATIONS, not the (i). Every notification builder in
 * the tree carried the generic android.R.drawable
 * .ic_dialog_info as its small icon; the six sites this lane
 * owns now carry his mark — the vector silhouette
 * (res/drawable/ic_nova_notify.xml: bold N + orbit ring +
 * star, white on transparent, 24dp viewport) as the small
 * icon and the real logo (res/drawable-nodpi/nova_logo.png,
 * a byte copy of assets/nova-logo.png — the asset already
 * has a transparent background, verified by its RGBA alpha)
 * as the large icon. The seventh site, NovaBridge.java, was
 * closed by the coordinator with the same by-name form.
 *
 * RE-PIN (pre-freeze, coordinator sign-off, vc89 build run 1):
 * the first landing referenced R.drawable.* directly and
 * build run 1 went red at kotlinc — this pipeline generates
 * NO app R class (aapt2 link runs without --java; only the
 * library R classes are generated), and the whole tree
 * resolves its own resources BY NAME via getIdentifier.
 * The pins below therefore assert the by-name form
 * (getIdentifier("ic_nova_notify" / "nova_logo", or
 * NovaNotify's notifySmallIcon/notifyLargeIcon helpers that
 * wrap exactly that lookup). The pinned INTENT is unchanged:
 * his logo drawable is the small icon, the real logo the
 * large icon, at every site.
 *
 * RE-PIN (cleanup Class 4 — logo dedupe, 2026-11-24): the
 * drawable copy of the logo (res/drawable-nodpi/nova_logo.png,
 * byte-identical to the asset) is REMOVED; the asset of
 * record (project/assets/nova-logo.png) is the single copy.
 * The large-icon legs below therefore assert the new form:
 * every site sets its large icon from the real logo decoded
 * through the shared loader NovaUi.logoBitmap (NovaNotify's
 * notifyLargeIcon wraps it; the Java sites call
 * NovaUi.INSTANCE.logoBitmap). The small icon's by-name
 * drawable form is untouched. The pinned INTENT is unchanged:
 * his mark is the small icon, the real logo the large icon,
 * at every site.
 *
 * RE-PIN (notification-logo fix, owner order 2026-11-26
 * 06:33 EST): "Remove the logo on the right and keep the
 * left." The large icon comes off EVERY notification; the
 * small icon (his mark, on the left) is the only icon. Leg
 * (c) therefore flips from presence to ABSENCE: every owned
 * site sets no large icon, NovaNotify's notifyLargeIcon
 * helper is removed with its callers, and a whole-tree
 * census pins that no src file calls setLargeIcon at all.
 * Legs (a), (b)'s small-icon half, (d) and (e) stand as
 * pinned. The pinned INTENT is changed by the owner's
 * word: his mark on the left only, nothing on the right.
 *
 * Pins:
 *  (a) No "ic_dialog_info" remains in the six owned files
 *      (NovaNotify.kt x2 sites, NovaWorkService.java,
 *      NovaCronReceiver.java, NovaBlueprintReceiver.java,
 *      NovaReminderReceiver.java), and no file in the whole
 *      src tree carries it (NovaBridge.java included — the
 *      coordinator's edit landed before this re-pin).
 *  (b) Each owned site sets the small icon to his mark,
 *      resolved by name (NovaNotify: exactly 2 sites via its
 *      helpers; each Java receiver/service: exactly 1 inline
 *      getIdentifier site).
 *  (c) Each owned site sets NO large icon (notification-logo
 *      re-pin, 2026-11-26): no right-side logo picture on any
 *      notification; the small icon is the only icon.
 *  (d) project/res/drawable/ic_nova_notify.xml exists,
 *      parses as XML with a <vector> root at a 24 viewport,
 *      and carries the N paths, the orbit-ring arc and the
 *      star, in white (#FFFFFF) on transparent.
 *  (e) The logo of record (project/assets/nova-logo.png)
 *      exists and is a PNG; the former drawable copy
 *      (project/res/drawable-nodpi/nova_logo.png) is GONE
 *      (Class 4 dedupe, 2026-11-24).
 *
 * What this does NOT prove: how the shade renders the mark
 * on the owner's phone — his eyeball is the device gate.
 *
 * Usage: Vc89NotifyIconFixture <tempdir> <treeRoot>
 * (a single argument is also accepted and read as treeRoot)
 */
object Vc89NotifyIconFixture {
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
            println("Vc89NotifyIconFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }

        val owned = linkedMapOf(
            "NovaNotify.kt" to 2,
            "NovaWorkService.java" to 1,
            "NovaCronReceiver.java" to 1,
            "NovaBlueprintReceiver.java" to 1,
            "NovaReminderReceiver.java" to 1
        )

        // ---------- (a)+(b)+(c) the six owned sites ----------
        // vc89 re-pin (see header): the by-name form. NovaNotify
        // routes both sites through its notifySmallIcon /
        // notifyLargeIcon helpers (each wrapping one
        // getIdentifier lookup); the Java sites inline the
        // lookup on the setSmallIcon / setLargeIcon line.
        for ((name, sites) in owned) {
            val f = File(srcDir, name)
            check("T1 $name exists", f.isFile)
            if (!f.isFile) continue
            val text = f.readText()
            check("(a) $name carries NO ic_dialog_info", !text.contains("ic_dialog_info"))
            if (name == "NovaNotify.kt") {
                val small = Regex("""\.setSmallIcon\(notifySmallIcon\(""").findAll(text).count()
                check("(b) $name sets the small icon via notifySmallIcon at $sites site(s) (found: $small)", small == sites)
                val large = Regex("""\.setLargeIcon\(""").findAll(text).count()
                check("(c) $name sets NO large icon — the right-side logo is off (found: $large) (notification-logo re-pin, 2026-11-26)", large == 0)
                check(
                    "(b) $name's helper resolves the mark by name; the notifyLargeIcon helper is removed (notification-logo re-pin, 2026-11-26)",
                    text.contains("getIdentifier(\"ic_nova_notify\", \"drawable\", ctx.packageName)") &&
                        !text.contains("notifyLargeIcon") &&
                        !text.contains("getIdentifier(\"nova_logo\"")
                )
            } else {
                val small = text.lines().count { it.contains(".setSmallIcon(") && it.contains("getIdentifier(\"ic_nova_notify\"") }
                check("(b) $name sets the small icon to his mark by name at $sites site(s) (found: $small)", small == sites)
                val large = text.lines().count { it.contains(".setLargeIcon(") }
                check("(c) $name sets NO large icon — the right-side logo is off (found: $large) (notification-logo re-pin, 2026-11-26)", large == 0)
            }
        }

        // ---------- (a) whole-tree census: NO file may remain ----------
        val offenders = mutableListOf<String>()
        srcDir.walkTopDown().filter { it.isFile && (it.extension == "kt" || it.extension == "java") }.forEach { f ->
            if (f.readText().contains("ic_dialog_info")) offenders.add(f.name)
        }
        check(
            "(a) no src file still carries ic_dialog_info (offenders: $offenders)",
            offenders.isEmpty()
        )
        val largeIconOffenders = mutableListOf<String>()
        srcDir.walkTopDown().filter { it.isFile && (it.extension == "kt" || it.extension == "java") }.forEach { f ->
            if (f.readText().contains(".setLargeIcon(")) largeIconOffenders.add(f.name)
        }
        check(
            "(c) no src file calls setLargeIcon anywhere (offenders: $largeIconOffenders) (notification-logo re-pin, 2026-11-26)",
            largeIconOffenders.isEmpty()
        )
        val bridgeText = File(srcDir, "NovaBridge.java").readText()
        check(
            "(b) NovaBridge.java sets its small icon to his mark by name (coordinator's site)",
            bridgeText.lines().count { it.contains(".setSmallIcon(") && it.contains("getIdentifier(\"ic_nova_notify\"") } == 1
        )

        // ---------- (d) the vector silhouette ----------
        val vectorFile = File(root, "project/res/drawable/ic_nova_notify.xml")
        check("(d) project/res/drawable/ic_nova_notify.xml exists", vectorFile.isFile)
        if (vectorFile.isFile) {
            val text = vectorFile.readText()
            val doc = try {
                DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(vectorFile)
            } catch (e: Exception) {
                null
            }
            check("(d) the drawable parses as XML", doc != null)
            check("(d) the root is a <vector>", doc?.documentElement?.tagName == "vector")
            check(
                "(d) the viewport is 24x24 at 24dp",
                text.contains("android:viewportWidth=\"24\"") && text.contains("android:viewportHeight=\"24\"") &&
                    text.contains("android:width=\"24dp\"") && text.contains("android:height=\"24dp\"")
            )
            check("(d) the N is drawn (left stem path)", text.contains("M7.8,7.2 h2.2 v9.6 h-2.2 Z"))
            check("(d) the N is drawn (diagonal path)", text.contains("M10,7.2 h1.9 L14,14.9 v1.9 h-1.9 L10,9.1 Z"))
            check("(d) the N is drawn (right stem path)", text.contains("M14,7.2 h2.2 v9.6 h-2.2 Z"))
            check("(d) the orbit ring is drawn (tilted elliptical arc)", text.contains("A10.6,4.6 -18"))
            check("(d) the 4-point star is drawn at the ring's top-right", text.contains("M20.5,1.6 L21.1,3.2 L22.7,3.8"))
            check(
                "(d) the mark is white (#FFFFFF) on transparent — an alpha silhouette",
                text.contains("#FFFFFF") && !text.contains("#FF000000") && !text.contains("ic_dialog")
            )
        }

        // ---------- (e) the logo of record ----------
        // Class 4 dedupe (2026-11-24): the asset is the ONLY
        // copy; the byte-identical drawable copy is removed.
        val logoRes = File(root, "project/res/drawable-nodpi/nova_logo.png")
        val logoAsset = File(root, "project/assets/nova-logo.png")
        check("(e) the duplicate drawable copy is removed (project/res/drawable-nodpi/nova_logo.png absent)", !logoRes.exists())
        check("(e) the logo of record (project/assets/nova-logo.png) exists", logoAsset.isFile)
        if (logoAsset.isFile) {
            val assetBytes = logoAsset.readBytes()
            check(
                "(e) the logo of record is a PNG (magic bytes)",
                assetBytes.size > 8 && assetBytes[0] == 0x89.toByte() && assetBytes[1] == 'P'.code.toByte() &&
                    assetBytes[2] == 'N'.code.toByte() && assetBytes[3] == 'G'.code.toByte()
            )
        }

        if (failures > 0) {
            println("Vc89NotifyIconFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("Vc89NotifyIconFixture: ALL PASS")
    }
}
