package com.nova.agent

import java.io.File

/**
 * GreetingCenteredFixture — host proof for §GREETING-CENTERED
 * (build 149; owner's order 2026-12-07 12:57 EST: "What can I
 * help u with Harlem should be in the middle of the screen for
 * every new session"; the look settled by him on the preview
 * nova-greeting-centered-preview, build ordered 13:19 EST).
 *
 * The rule: on every fresh/new session the greeting ("What can
 * I help with, <account name>?" — the name read from his account
 * record at stand time, never hard-coded) stands CENTERED IN
 * THE MIDDLE OF THE SCREEN. The seams, all in NovaMainActivity's
 * opening face:
 *  - the banner takes the chat column's full height while it
 *    stands (weight 1 in the chat column; it is GONE off the
 *    opening, so a running chat's measure is untouched);
 *  - the thread host yields its weight for exactly the
 *    opening's life and takes it back at the first message
 *    (refreshOpeningFace drives both from NovaOpeningFace's
 *    one state);
 *  - inside the banner, the greeting stands in its own
 *    weight-1 middle host, centred in it — the "Nova AI" name
 *    stays at the top of the banner and his icon keeps its
 *    settled seat below the greeting, last in the banner;
 *  - the first message retires the whole face exactly as
 *    before (bannerShown is NovaOpeningFace's pure rule).
 *
 * Pins are source pins on the shipped seams plus pure pins on
 * NovaOpeningFace.state and the greeting text (the assembly
 * itself needs an Android Context and cannot run host-side —
 * the same limit the sibling opening-face fixtures record).
 *
 * Usage: GreetingCenteredFixture <tempdir> <tree-root>
 */
object GreetingCenteredFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, ok: Boolean, detail: Any? = "") {
        if (ok) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    private fun treeRoot(args: Array<String>): File? {
        val candidates = ArrayList<File>()
        for (a in args) {
            candidates.add(File(a))
            candidates.add(File(a, "tree"))
        }
        for (c in candidates) {
            if (File(c, "project/src/com/nova/agent/NovaMainActivity.kt").isFile) return c
        }
        return null
    }

    @JvmStatic
    fun main(args: Array<String>) {
        // ---- pure pins: the greeting text and the face rule ----
        check(
            "gc.greeting-reads-the-account-name",
            NovaUserIconLogic.greetingFor("Fixture Person") == "What can I help with, Fixture Person?"
        )
        check(
            "gc.greeting-no-name-is-plain",
            NovaUserIconLogic.greetingFor("") == "What can I help with?"
        )
        check(
            "gc.banner-shows-on-a-fresh-session",
            NovaOpeningFace.state(onChat = true, chatEmpty = true).bannerShown
        )
        check(
            "gc.banner-retires-at-the-first-message",
            !NovaOpeningFace.state(onChat = true, chatEmpty = false).bannerShown &&
                !NovaOpeningFace.state(onChat = false, chatEmpty = true).bannerShown
        )

        // ---- source pins on the shipped seams ----
        val root = treeRoot(args)
        if (root == null) {
            println("SKIP gc source legs: production source tree not readable from the harness host")
            println("GREETING-CENTERED: $passes passed, $failures failed")
            if (failures > 0) kotlin.system.exitProcess(1)
            return
        }
        val src = File(root, "project/src/com/nova/agent/NovaMainActivity.kt").readText()

        val midSeg = src.substringAfter("val obMid = android.widget.FrameLayout(this)", "")
            .substringBefore("ob.addView(obMid")
        check(
            "gc.greeting-centred-in-its-middle-host",
            midSeg.isNotEmpty() && midSeg.contains("obMid.addView(") && midSeg.contains("Gravity.CENTER"),
            "the greeting is not centred in a middle host"
        )
        check(
            "gc.middle-host-carries-the-banners-weight",
            src.contains("ob.addView(obMid, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))"),
            "the middle host does not take the banner's spare height"
        )
        check(
            "gc.greeting-no-longer-sits-under-the-name",
            !src.contains("ob.addView(obGreeting)"),
            "the greeting is still added straight under the name"
        )
        check(
            "gc.banner-takes-the-columns-full-height",
            src.contains("cc.addView(ob, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))"),
            "the banner does not fill the chat column while it stands"
        )
        check(
            "gc.thread-yields-and-is-restored",
            src.contains("val w = if (face.bannerShown) 0f else 1f"),
            "the thread host does not yield its weight for the opening"
        )
        check(
            "gc.name-above-icon-below-greeting-between",
            src.indexOf("ob.addView(obName)") in 0 until src.indexOf("ob.addView(obMid") &&
                src.indexOf("ob.addView(obTopRow, obTopLp)") > src.indexOf("ob.addView(obMid"),
            "the banner's order moved: name / middle host / icon row"
        )
        check(
            "gc.greeting-still-derived-at-stand-time",
            src.contains("openingGreeting?.text = NovaUserIconLogic.greetingFor("),
            "the greeting text is no longer read from the account record"
        )
        check(
            "gc.retirement-seam-unchanged",
            src.contains("openingBanner?.visibility = if (face.bannerShown) View.VISIBLE else View.GONE"),
            "the banner's retirement render moved"
        )

        println("GREETING-CENTERED: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
