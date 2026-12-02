package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject

/**
 * THE CABINET BUILD — the fixture for NovaStudyRoads, the
 * study loop for expanding her mind (owner, 2026-11-24):
 * exact problem -> cabinet first -> the road -> the lesson
 * distilled into the cabinet -> used -> filed, with the
 * cross-check before a learned fix rides a build, and the
 * gaps list studied in her quiet time.
 *
 * S1  Every road's plan starts at the cabinet and ends
 *     crosscheck -> distill -> use -> file.
 * S2  The GitHub road carries the repo law in its plan:
 *     clone + read only, nothing runs without his
 *     separate word.
 * S3  The YouTube road carries transcript PLUS frames
 *     across the whole video, timestamp-aligned.
 * S4  The frame plan is seek-don't-play and whole: it
 *     covers the first and last seconds, densifies around
 *     screen changes, and is deterministic — the same
 *     input gives the same plan, every time.
 * S5  The cross-check truth table: two agreeing sources
 *     ride; one primary source rides; fighting sources
 *     block; a lone non-primary source and an empty set
 *     are insufficient.
 * S6  The gaps list: an open gap is added once (no
 *     duplicates), the oldest open gap is next, closing
 *     marks it studied with its lesson named, his edit
 *     and delete doors land.
 *
 * main(args): args[0] = temp dir (unused; the gaps list is
 * store-shaped). Exits 1 on any failure.
 */
object StudyRoadsFixture {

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

    @JvmStatic
    fun main(args: Array<String>) {
        val problem = "SSLException: Unsupported or unrecognized SSL message"

        // ---- S1: every road starts at the cabinet ----
        for (road in NovaStudyRoads.Road.values()) {
            val plan = NovaStudyRoads.planFor(problem, road)
            check("S1 the ${road.name} road starts at the cabinet and ends filed",
                plan.firstOrNull()?.kind == "cabinet" &&
                    plan.takeLast(4).map { it.kind } == listOf("crosscheck", "distill", "use", "file"),
                plan.map { it.kind }.toString())
        }

        // ---- S2: the repo law rides the GitHub plan ----
        val gh = NovaStudyRoads.planFor(problem, NovaStudyRoads.Road.GITHUB)
        check("S2 the GitHub plan carries the repo law",
            gh.any { it.kind == "repo-law" && it.text.contains("Nothing from a clone is run") })

        // ---- S3: the YouTube road sees the whole video ----
        val yt = NovaStudyRoads.planFor("a build walkthrough", NovaStudyRoads.Road.YOUTUBE)
        check("S3 the YouTube plan reads transcript + frames, aligned",
            yt.any { it.kind == "transcript" } && yt.any { it.kind == "frames" } &&
                yt.any { it.kind == "align" })

        // ---- S4: the frame plan ----
        val plan = NovaStudyRoads.framePlan(600, listOf(120, 305))
        check("S4 the frame plan covers the whole video",
            plan.first() == 0 && plan.last() == 599 && plan.contains(30) && plan.contains(570))
        check("S4 sampling densifies at screen changes",
            plan.contains(119) && plan.contains(120) && plan.contains(121) &&
                plan.contains(304) && plan.contains(305) && plan.contains(306))
        check("S4 the frame plan is deterministic and sorted",
            plan == NovaStudyRoads.framePlan(600, listOf(120, 305)) && plan == plan.sorted())
        check("S4 an empty video plans no frames", NovaStudyRoads.framePlan(0, listOf(1)).isEmpty())
        val win = NovaStudyRoads.transcriptWindow(120, 600)
        check("S4 a frame's transcript window brackets it", win.first == 115 && win.last == 130)

        // ---- S5: the cross-check truth table ----
        check("S5 two agreeing sources ride",
            NovaStudyRoads.crossCheck(listOf(
                NovaStudyRoads.Source(false, "pin the version"),
                NovaStudyRoads.Source(false, "pin the version"))) == NovaStudyRoads.CrossVerdict.RIDES)
        check("S5 one primary source rides",
            NovaStudyRoads.crossCheck(listOf(
                NovaStudyRoads.Source(true, "pin the version"))) == NovaStudyRoads.CrossVerdict.RIDES)
        check("S5 fighting sources block",
            NovaStudyRoads.crossCheck(listOf(
                NovaStudyRoads.Source(false, "pin the version"),
                NovaStudyRoads.Source(true, "upgrade everything"))) == NovaStudyRoads.CrossVerdict.BLOCKED_FIGHT)
        check("S5 a lone non-primary source is insufficient",
            NovaStudyRoads.crossCheck(listOf(
                NovaStudyRoads.Source(false, "pin the version"))) == NovaStudyRoads.CrossVerdict.INSUFFICIENT)
        check("S5 no sources is insufficient",
            NovaStudyRoads.crossCheck(emptyList()) == NovaStudyRoads.CrossVerdict.INSUFFICIENT)

        // ---- S6: the gaps list ----
        val root = JSONObject().put("studyGaps", JSONArray())
        val now = 1764000000000L
        val g1 = NovaStudyRoads.addGap(root, "why the daemon dispatch breaks", "web", now)
        val g1again = NovaStudyRoads.addGap(root, "why the daemon dispatch breaks", "web", now + 1)
        val g2 = NovaStudyRoads.addGap(root, "frame sampling on long videos", "youtube", now + 2, "his")
        check("S6 an open gap is added once", g1 != null && g1again == g1 &&
            NovaStudyRoads.gaps(root).size == 2 && g2 != null)
        check("S6 the oldest open gap is next",
            NovaStudyRoads.nextGap(root)?.optString("id", "") == g1)
        check("S6 closing marks it studied, lesson named",
            g1 != null && NovaStudyRoads.closeGap(root, g1, "lesson:daemon-dispatch", now + 3) &&
                NovaStudyRoads.gaps(root).first { it.optString("id", "") == g1 }
                    .optString("status", "") == "studied" &&
                NovaStudyRoads.nextGap(root)?.optString("id", "") == g2)
        check("S6 his edit and delete doors land on the gaps list",
            g2 != null && NovaStudyRoads.editGap(root, g2, "frame sampling, densified", now + 4) &&
                NovaStudyRoads.gaps(root).first { it.optString("id", "") == g2 }
                    .optString("problem", "") == "frame sampling, densified" &&
                NovaStudyRoads.removeGap(root, g2) &&
                NovaStudyRoads.gaps(root).none { it.optString("id", "") == g2 })

        println("StudyRoadsFixture: $passes passed, $failures failed")
        if (failures > 0) System.exit(1)
    }
}
