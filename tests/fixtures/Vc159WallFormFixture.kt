package com.nova.agent

import java.io.File

/**
 * Vc159WallFormFixture — host proof for BUILD 67, item 1:
 * NO RAW SYSTEM TEXT + the wall-loop stop (charter:
 * nova-67-charter/DEFECT-raw-system-text-wall-loop.md;
 * design: the lane's DESIGN.md item 1).
 *
 *  A1  THE CHARTER LEG: a simulated unanswered-probe turn —
 *      the wall report for LINUX_NO_ANSWER over the owner's
 *      own pasted result — renders ONE plain wall line in
 *      her words plus the next step: no "What the system
 *      said", no quoted tool text, no code fence, no raw
 *      detail anywhere in the form.
 *  A2  a detail carrying code/system text never reaches the
 *      form for any kind; the worked-into form keeps her
 *      self-blame prefix and still quotes nothing.
 *  A3  NO PARK (SO-168-2, vc168 freeze; owner order
 *      2026-11-25 18:12 EST): the park is deleted entire —
 *      a census over production source finds no "Still
 *      parked" line and no parkLineFor anywhere, and
 *      NovaChat carries no park call site (no parking
 *      write, no isParked settle, no his-word clearing, no
 *      funnel refusal); a wall settles with its one report
 *      and a second ask on the same probe runs it fresh,
 *      settling with the same report — never a park line.
 *  A4  RETIRED at vc168 with the park it pinned (his-word
 *      clearing: no park stands, so nothing is left for a
 *      word to clear; the re-ask simply runs, per A3).
 *  A5  the road that stands: every wall kind's report
 *      renders in her own words — one line, the wall named,
 *      nothing quoted, no park line in any of them.
 *  A6  the self-watch fault: an answer carrying the retired
 *      quoted form faults WALL_NARRATION_REPEAT; a full wall
 *      narration over a PARKED kind faults; the park line
 *      itself and a first-hit report over no park do not.
 *  A7  SO-168-1 (vc168 freeze): the generic BLOCKED kind
 *      carries its own missingThingFor arm — the kind's
 *      named missing piece is real ("a way through that
 *      block"), never the else fallback ("that block
 *      cleared", the stale line of Episodes 28/29); census:
 *      the fallback is unreachable from every one of the
 *      12 kind constants. (The arm's park-line consumer is
 *      deleted at the same freeze by SO-168-2; the table
 *      stands as the kinds' named pieces of record.)
 */
object Vc159WallFormFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean, detail: Any? = "") {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        val tree = File(args[1])
        dir.mkdirs()
        File(dir, "nova_store").mkdirs()
        NovaStore.init(dir)

        // ---------- A1: the charter leg ----------
        val pastedResult = "Not run: her Linux hasn't answered yet. That is the one thing missing."
        val report = NovaTurnWall.reportFor(NovaTurnWall.LINUX_NO_ANSWER, pastedResult)
        check("A1 the wall report names the wall in her own words (one plain line)",
            report.contains("I stopped on that one:") &&
                (report.contains("hasn't answered") || report.contains("didn't answer")), report)
        check("A1 the report carries NO quoted system text (no \"What the system said\", no quoted detail)",
            !report.contains("What the system said") && !report.contains("“$pastedResult”") && !report.contains(pastedResult), report)
        check("A1 the report is one line with no code fence",
            !report.contains("\n") && !report.contains("```"), report)
        check("A1 the report names the next step (the re-ask)",
            report.contains("Ask me"), report)

        // ---------- A2: hostile detail, every kind ----------
        val hostile = "```bash\nrm -rf / --no-preserve-root\n``` {\"error\":\"raw-system-payload\"}"
        for (kind in listOf(
            NovaTurnWall.LINUX_NOT_SET_UP, NovaTurnWall.LINUX_SETUP_FAILED,
            NovaTurnWall.ACCESSIBILITY_OFF, NovaTurnWall.PERMISSION_DENIED,
            NovaTurnWall.BLOCKED, NovaTurnWall.IMAGE_NO_ROUTE
        )) {
            val r = NovaTurnWall.reportFor(kind, hostile, workedInto = true)
            check("A2 kind $kind: no code fence, no raw payload, self-blame prefix stands",
                !r.contains("```") && !r.contains("raw-system-payload") && !r.contains("rm -rf") &&
                    r.startsWith("I kept going into a wall on that one"), r)
        }

        // ---------- A3: NO PARK (SO-168-2) ----------
        val prodSrc = File(tree, "project/src")
        val srcFiles = prodSrc.walkTopDown()
            .filter { it.isFile && (it.name.endsWith(".kt") || it.name.endsWith(".java")) }.toList()
        check("A3 census: production source is read for the census (files found)",
            srcFiles.size > 100, "files=${srcFiles.size}")
        check("A3 census: no \"Still parked\" line exists anywhere in production source",
            srcFiles.none { it.readText().contains("Still parked") })
        check("A3 census: parkLineFor exists nowhere in production source (the renderer is deleted)",
            srcFiles.none { it.readText().contains("parkLineFor") })
        val novaChat = File(tree, "project/src/com/nova/agent/NovaChat.kt").readText()
        for (site in listOf(
            "WallPark.note(", "WallPark.isParked", "WallPark.clearedBy",
            "parkedKindForTool", "refusalTextFor", "wallParkWrite", "wallParkOf("
        )) {
            check("A3 NovaChat carries no park call site: $site", !novaChat.contains(site))
        }
        check("A3 the wall settle still takes the report road (reportFor stands in NovaChat)",
            novaChat.contains("NovaTurnWall.reportFor("))
        val secondAsk = NovaTurnWall.reportFor(
            NovaTurnWall.kindFor(pastedResult) ?: "", pastedResult)
        check("A3 a second ask on the same probe settles with the wall's own report, fresh — never a park line",
            secondAsk == report && !secondAsk.contains("Still parked"), secondAsk)

        // ---------- A4: RETIRED at vc168 (SO-168-2) ----------
        // His-word park clearing stood here. The park is
        // deleted entire; nothing stands for a word to
        // clear, and the re-ask simply runs (A3). No legs.

        // ---------- A5: the report road, every kind ----------
        for (kind in listOf(
            NovaTurnWall.LINUX_NOT_SET_UP, NovaTurnWall.LINUX_SETUP_FAILED,
            NovaTurnWall.LINUX_ENGINE_KILLED, NovaTurnWall.LINUX_SETTING_UP,
            NovaTurnWall.LINUX_NO_ANSWER, NovaTurnWall.ACCESSIBILITY_OFF,
            NovaTurnWall.HANDS_UNBOUND, NovaTurnWall.PERMISSION_DENIED,
            NovaTurnWall.PERMISSION_NOT_GRANTED, NovaTurnWall.APPROVAL_REFUSED,
            NovaTurnWall.BLOCKED, NovaTurnWall.IMAGE_NO_ROUTE
        )) {
            val r = NovaTurnWall.reportFor(kind, "a plain tool detail")
            // The invariant is the road's, not one opening
            // phrase: IMAGE_NO_ROUTE's report opens with its
            // own sentence ("The router still can't run —"),
            // so no common prefix is asserted — one line, her
            // words, no fence, and no park line in any kind.
            check("A5 kind $kind: the report renders in her words, one line, no park line",
                r.isNotBlank() && !r.contains("\n") &&
                    !r.contains("```") && !r.contains("Still parked"), r)
        }

        // ---------- A6: the self-watch fault ----------
        val quoted = NovaSelfWatch.inspectWallNarration(
            "I stopped on that one. What the system said: “Not run: her Linux hasn't answered yet”",
            emptySet()
        )
        check("A6 the retired quoted form faults WALL_NARRATION_REPEAT",
            quoted.any { it.name == NovaSelfWatch.FAULT_WALL_NARRATION_REPEAT }, quoted.toString())
        val repeat = NovaSelfWatch.inspectWallNarration(
            NovaTurnWall.reportFor(NovaTurnWall.LINUX_NO_ANSWER, pastedResult),
            setOf(NovaTurnWall.LINUX_NO_ANSWER)
        )
        check("A6 a full wall narration over a PARKED kind faults",
            repeat.any { it.name == NovaSelfWatch.FAULT_WALL_NARRATION_REPEAT }, repeat.toString())
        check("A6 a first-hit report with no park standing does not fault",
            NovaSelfWatch.inspectWallNarration(
                NovaTurnWall.reportFor(NovaTurnWall.LINUX_NO_ANSWER, pastedResult), emptySet()
            ).isEmpty())

        // ---------- A7: SO-168-1 — the BLOCKED arm ----------
        check("A7 the BLOCKED kind's named missing piece is its own arm (a way through that block)",
            NovaTurnWall.WallPark.missingThingFor(NovaTurnWall.BLOCKED) == "a way through that block",
            NovaTurnWall.WallPark.missingThingFor(NovaTurnWall.BLOCKED))
        for (kind in listOf(
            NovaTurnWall.LINUX_NOT_SET_UP, NovaTurnWall.LINUX_SETUP_FAILED,
            NovaTurnWall.LINUX_ENGINE_KILLED, NovaTurnWall.LINUX_SETTING_UP,
            NovaTurnWall.LINUX_NO_ANSWER, NovaTurnWall.ACCESSIBILITY_OFF,
            NovaTurnWall.HANDS_UNBOUND, NovaTurnWall.PERMISSION_DENIED,
            NovaTurnWall.PERMISSION_NOT_GRANTED, NovaTurnWall.APPROVAL_REFUSED,
            NovaTurnWall.BLOCKED, NovaTurnWall.IMAGE_NO_ROUTE
        )) {
            check("A7 census kind $kind: missingThingFor names a real piece, never the else fallback",
                NovaTurnWall.WallPark.missingThingFor(kind) != "that block cleared",
                NovaTurnWall.WallPark.missingThingFor(kind))
        }

        println("VC159 WALLFORM SUMMARY: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
