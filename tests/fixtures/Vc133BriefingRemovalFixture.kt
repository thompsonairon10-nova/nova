package com.nova.agent

import java.io.File

/**
 * Vc133BriefingRemovalFixture — host proof for vc133 (REMOVE
 * THE AUTOMATIC DAY BRIEFING; INSPECTION-AND-DESIGN.md §7,
 * legs 1–7 as narrowed by the OWNER NARROWING of
 * 2026-11-20 20:41 EST):
 *
 *  D2 REVERSED — the weather machinery STAYS: NovaWeather.kt
 *  / NovaWeatherDevice.kt remain in the tree, dormant with
 *  no briefing reader; the weather value types (Weather /
 *  WeatherState / WeatherSource / dayKey) are re-homed from
 *  NovaBriefing.kt into NovaWeather.kt by the code track.
 *  SUPERSEDED (cleanup Class 5, owner order 2026-11-24 —
 *  "the held items are settled: weather machinery OUT"):
 *  the machinery is REMOVED entire and leg (7) is re-pinned
 *  to assert the removal; the D2 text above stands as the
 *  record of how the machinery survived vc133.
 *  D1 REVERSED — phone-core.txt's standing watch over the
 *  owner's goals and ideas STAYS; no leg here asserts its
 *  removal.
 *
 * Legs:
 *  (1) Removal census — NovaBriefing.kt and
 *      NovaBriefingDoor.kt absent from project/src; the
 *      composed strings ("maybeShowBriefing",
 *      "Here's your day", "Needs your eye:",
 *      "Your goals, still in play:", "On your agenda:")
 *      absent from all production source; the identifier
 *      "NovaBriefing" absent from all production source;
 *      the store key "\"briefing\"" has no reader in
 *      production source (it stands as inert leftover
 *      state, named in the fence — hazard H5).
 *  (2) Trigger absence + H1 — NovaChat.kt contains no
 *      "Briefing" reference; in NovaChat.kt source order
 *      the head-of-turn block still runs, in order,
 *      relayPendingNotifications() before
 *      surfaceReminderFollowUps() before
 *      NovaCron.reconcileOnOpen (the block survives; the
 *      briefing step is gone).
 *  (3) Filing intactness (the protected path) — the
 *      NovaChat localRoute idea/goal writers stand by
 *      their load-bearing lines; NovaChatDoors.runTabsTool
 *      stands with its source:"nova" shape;
 *      NovaContext's "Tab truth" passage stands;
 *      NovaContext standingGoalsText stands and rides.
 *  (4) Funnel intactness (H3/H4) — NovaLink still
 *      journals check outcomes through recordOutcome;
 *      the roster settle logAction lines stand in
 *      NovaChat.kt; the NovaJournal actions ring stands;
 *      NovaChat's appendMessage signature and its "nova"
 *      Goldfish funnel stand.
 *  (5) Notification boundary — NovaReminderPlanner
 *      .planDueReminders stands; NovaChat
 *      .syncPlannedReminders stands and still reads
 *      goals and ideas.
 *  (6) Documents — phone-core.txt no longer contains
 *      "Her day briefing is that duty in daily form" nor
 *      "the owner's day briefing"; the chief-of-staff
 *      paragraph still carries the four mandate phrases
 *      (the BriefingFixture §4 pins, re-homed here when
 *      that fixture retired with its subject);
 *      phone-core.txt carries the D6 provenance statement
 *      ("carried from the work itself"); assets/docs
 *      holds exactly 40 files including soul.md; soul.md
 *      carries his Soul's own opening line (RP-99-B,
 *      vc191: the owner's Soul superseded the template
 *      soul and its helpfulness line) and no "Muse"
 *      in any capitalisation.
 *  (7) Weather REMOVED (cleanup Class 5 re-pin, owner
 *      order 2026-11-24, superseding D2) — NovaWeather.kt
 *      and NovaWeatherDevice.kt are absent from
 *      project/src; NovaContext.kt carries the wiring
 *      under its honest name (wirePrefetchCaches) with
 *      NovaFeedsDevice.prefetch kept and no weather
 *      prefetch (hazard H2).
 *
 * The store is not touched: every leg reads the shipped
 * sources and documents as files — the house pattern for
 * source-census fixtures (Vc129BookFixture's B6(e) scan
 * precedent). With the composer and the door deleted
 * there is no code path left to drive, so host proof is
 * this census; the on-device leg (a first send of a day
 * posts nothing before the owner's message; a failed PC
 * check never appears in chat) is DEVICE PROOF PENDING
 * in the fence (design §7.1.7).
 *
 * Usage: Vc133BriefingRemovalFixture <tempdir> <treeRoot>
 * (a single argument is also accepted and read as treeRoot)
 */
object Vc133BriefingRemovalFixture {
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

    private lateinit var tree: File
    private lateinit var project: File
    private lateinit var srcDir: File

    private fun src(name: String): String {
        val f = File(srcDir, name)
        return if (f.isFile) f.readText(Charsets.UTF_8) else ""
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        tree = File(if (args.size >= 2) args[1] else args[0])
        project = File(tree, "project")
        srcDir = File(project, "src/com/nova/agent")
        check("T0 src tree exists at project/src/com/nova/agent/", srcDir.isDirectory)
        if (!srcDir.isDirectory) {
            println("VC133-BRIEFING-REMOVAL: $checks checks, $failures failures")
            kotlin.system.exitProcess(1)
        }

        // Every production source file (.kt + .java), read
        // once for the census legs.
        val prodFiles = File(project, "src").walkTopDown()
            .filter { it.isFile && (it.extension == "kt" || it.extension == "java") }
            .toList()
        val prodText = prodFiles.joinToString("\n") { it.readText(Charsets.UTF_8) }
        check("T0 production sources were read for the census", prodFiles.isNotEmpty(), "files=${prodFiles.size}")

        val chat = src("NovaChat.kt")
        val doors = src("NovaChatDoors.kt")
        val context = src("NovaContext.kt")
        check("T0 the intactness subjects exist (NovaChat / NovaChatDoors / NovaContext)",
            chat.isNotEmpty() && doors.isNotEmpty() && context.isNotEmpty())

        leg1RemovalCensus(prodText)
        leg2TriggerAbsence(chat)
        leg3FilingIntactness(chat, doors, context)
        leg4FunnelIntactness(chat)
        leg5NotificationBoundary(chat)
        leg6Documents()
        leg7WeatherRemoved(context)

        println("VC133-BRIEFING-REMOVAL: $checks checks, $failures failures")
        if (failures > 0) {
            println("VC133-BRIEFING-REMOVAL: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC133-BRIEFING-REMOVAL FIXTURE: ALL PASS")
    }

    // ---------- (1) removal census ----------

    private fun leg1RemovalCensus(prodText: String) {
        check("(1) NovaBriefing.kt is absent from project/src",
            !File(srcDir, "NovaBriefing.kt").exists())
        check("(1) NovaBriefingDoor.kt is absent from project/src",
            !File(srcDir, "NovaBriefingDoor.kt").exists())
        for (s in listOf(
            "maybeShowBriefing", "Here's your day", "Needs your eye:",
            "Your goals, still in play:", "On your agenda:"
        )) {
            check("(1) the composed string \"$s\" is absent from all production source",
                !prodText.contains(s))
        }
        check("(1) the identifier \"NovaBriefing\" is absent from all production source",
            !prodText.contains("NovaBriefing"))
        check("(1) the store key \"briefing\" (quoted) has no reader in production source",
            !prodText.contains("\"briefing\""))
    }

    // ---------- (2) trigger absence + H1 ----------

    private fun leg2TriggerAbsence(chat: String) {
        check("(2) NovaChat.kt contains no \"Briefing\" reference",
            !chat.contains("Briefing"))
        // The head-of-turn CALLS (the indented call lines in
        // sendUser — the fun definitions elsewhere in the
        // file are not the seat this leg orders).
        val relayAt = chat.indexOf("\n        relayPendingNotifications()")
        val followAt = chat.indexOf("\n        surfaceReminderFollowUps()")
        val cronAt = chat.indexOf("NovaCron.reconcileOnOpen")
        check("(2) H1: the head-of-turn block survives in order — relay, then reminder follow-ups, then cron reconcile",
            relayAt >= 0 && followAt > relayAt && cronAt > followAt,
            "relay=$relayAt follow=$followAt cron=$cronAt")
    }

    // ---------- (3) filing intactness ----------

    private fun leg3FilingIntactness(chat: String, doors: String, context: String) {
        check("(3) NovaChat.localRoute stands (the deterministic filing door)",
            chat.contains("private fun localRoute(text: String): Boolean"))
        check("(3) the idea writer stands: the ^idea pattern, the ideas[] write and its confirmation",
            chat.contains("^idea[:") &&
                chat.contains("store.put(\"ideas\", it)") &&
                chat.contains("Saved to your Ideas:"))
        check("(3) the goal writer stands: the ^(my goal is|goal pattern, the goals[] write and its confirmation",
            chat.contains("^(my goal is|goal[:") &&
                chat.contains("store.put(\"goals\", it)") &&
                chat.contains("Saved to your Goals:"))
        check("(3) NovaChatDoors.runTabsTool stands (the model-tool filing door)",
            doors.contains("fun runTabsTool(args: JSONObject): String"))
        check("(3) runTabsTool still files with source \"nova\" into the ideas/goals arrays",
            doors.contains(".put(\"source\", \"nova\")") &&
                doors.contains("val key = if (isIdea) \"ideas\" else \"goals\""))
        check("(3) NovaContext's \"Tab truth\" passage stands",
            context.contains("Tab truth (never break this): you CAN and DO save to his Ideas and Goals tabs") &&
                context.contains("Your OWN ideas you file straight into the Ideas tab with the nova_tabs tool (add_idea)") &&
                context.contains("Your ideas are not posted into his chat thread"))
        check("(3) NovaContext standingGoalsText stands and still rides the prompt",
            context.contains("fun standingGoalsText(goals: JSONArray?): String") &&
                context.contains("standingGoalsText(store.optJSONArray(\"goals\"))"))
    }

    // ---------- (4) funnel intactness ----------

    private fun leg4FunnelIntactness(chat: String) {
        val link = src("NovaLink.kt")
        check("(4) NovaLink.recordOutcome stands (the PC check's outcome seam)",
            link.contains("private fun recordOutcome(ok: Boolean, result: String, verified: Boolean?)"))
        check("(4) NovaLink still journals check outcomes (recordOutcome's logAction + the direct failed line)",
            link.contains("if (ok) \"PC link check: \$result\" else \"PC link check failed: \$result\"") &&
                link.contains("NovaJournal.logAction(\"PC link check failed: \$result\", \"failed\")"))
        check("(4) the roster settle logAction lines stand in NovaChat.kt (done + failed)",
            chat.contains("NovaJournal.logAction(\"Roster worker \${r.name}\", \"done\")") &&
                chat.contains("NovaJournal.logAction(\"Roster worker \${r.name}\", \"failed\")"))
        val journal = src("NovaJournal.kt")
        check("(4) the NovaJournal actions ring stands (logAction + actions() + the 200 cap)",
            journal.contains("fun logAction(text: String, status: String)") &&
                journal.contains("fun actions(): JSONArray") &&
                journal.contains("private const val ACTIONS_CAP = 200") &&
                journal.contains("root.optJSONArray(\"actions\")"))
        // vc111 FREEZE CORRECTION, pre-freeze (2026-11-21): the
        // signature gains vc111's chartered E2 parameter —
        // appendMessage's optional chatId (defaulted null, every
        // existing 3-arg call site unchanged) is how a turn's
        // appends land in its OWN chat under the parallel model.
        // The pin is re-pointed at the composed signature at the
        // same strength; the funnel assertions below are
        // untouched.
        // vc115 FREEZE CORRECTION, pre-freeze (2026-11-21):
        // vc115's chartered removal deletes the annotating funnel
        // call (NovaEgm.withGoldfish) entire. The funnel at this
        // same home is now the backstage record-only pass — the
        // check still runs on every "nova" append, its findings
        // go to her journal, and the stored text is never
        // altered. The pin is re-pointed at the composed funnel
        // at the same strength; the signature assertion is
        // untouched.
        check("(4) NovaChat appendMessage signature stands, with its \"nova\" funnel (H3) — backstage since vc115",
            chat.contains("fun appendMessage(kind: String, text: String, extra: JSONObject? = null, chatId: String? = null): JSONObject") &&
                chat.contains("if (kind == \"nova\" && (extra == null || !extra.has(\"review\")))") &&
                chat.contains("backstageReviewRecord(text)"))
    }

    // ---------- (5) notification boundary ----------

    private fun leg5NotificationBoundary(chat: String) {
        val planner = src("NovaReminderPlanner.kt")
        check("(5) NovaReminderPlanner.planDueReminders stands",
            planner.contains("fun planDueReminders("))
        check("(5) NovaChat.syncPlannedReminders stands",
            chat.contains("fun syncPlannedReminders()") &&
                chat.contains("NovaReminderPlanner.planDueReminders("))
        check("(5) syncPlannedReminders still reads goals and ideas",
            chat.contains("store.optJSONArray(\"goals\")") &&
                chat.contains("store.optJSONArray(\"ideas\")"))
    }

    // ---------- (6) documents ----------

    private fun leg6Documents() {
        val coreFile = File(project, "assets/phone-core.txt")
        val coreText = if (coreFile.isFile) coreFile.readText(Charsets.UTF_8) else ""
        check("(6) phone-core.txt exists", coreText.isNotEmpty())
        check("(6) phone-core.txt no longer carries the chief-of-staff briefing sentence (A1)",
            !coreText.contains("Her day briefing is that duty in daily form"))
        check("(6) phone-core.txt no longer carries the Area 2 day-briefing clause (A2)",
            !coreText.contains("the owner's day briefing"))

        // The mandate paragraph, extracted exactly as the
        // retired BriefingFixture §4 extracted it (the
        // marker to the next blank line) — its four pins
        // are re-homed here so they stay pinned.
        val marker = "Chief of staff — her standing mandate (owner order, 2026-11-17)"
        fun paragraph(text: String): String {
            val i = text.indexOf(marker)
            if (i < 0) return ""
            val end = text.indexOf("\n\n", i)
            return text.substring(i, if (end < 0) text.length else end)
        }
        val corePara = paragraph(coreText)
        check("(6) the mandate paragraph stands in phone-core.txt", corePara.isNotEmpty())
        check("(6) the mandate carries its load-bearing phrases (re-homed BriefingFixture §4 pins)",
            corePara.contains("She does not merely answer") &&
                corePara.contains("manages, organizes, remembers, researches, solves, and acts on the owner's behalf") &&
                corePara.contains("brings the owner what matters before they have to ask for it") &&
                corePara.contains("still waits for the owner's word"))
        check("(6) no Muse branding in the mandate paragraph (re-homed BriefingFixture §4 pin)",
            !corePara.contains("Muse"))
        check("(6) phone-core.txt carries the D6 idea-provenance statement",
            coreText.contains("carried from the work itself"))

        val docsDir = File(project, "assets/docs")
        // vc139 RE-PIN, pre-freeze (the documents tree): the
        // census is recursive over the tree — 61 .md files
        // (59 maintained + the 2 generated surfaces).
        val docFiles = docsDir.walkTopDown().filter { it.isFile && it.name.endsWith(".md") }.map { it.name }.toList()
        // vc137 gate-expectation correction, pre-freeze (2026-11-21,
        // vc137 charter): the set grows by vc137's indexes.md — 40 -> 41.
        // vc141 RE-PIN, pre-freeze (2026-11-21, vc141 documentation
        // sweep charter): the census is 62 — the sweep lands
        // architecture/layers.md as a maintained document; the 61 pin
        // is the vc139 base's truth, stale here by vc141's own charter.
        // Unified loop re-pin (2026-11-21): the census is 61 — the
        // loop build replaces quality/debugging.md +
        // quality/coding-loop.md with the one quality/unified-loop.md
        // (59 maintained + the 2 generated surfaces).
        // Build 58 re-pin (pre-freeze, 2026-11-23): the census is 62
        // — product/autonomous-reply.md lands as a maintained
        // document with this freeze's autonomous-reply scope
        // (60 maintained + the 2 generated surfaces).
        // Build 61 re-pin (pre-freeze, 2026-11-23): the census is 63
        // — product/cli-hub.md lands as a maintained document
        // with this freeze's CLI-Anything scope
        // (61 maintained + the 2 generated surfaces).
        // Build 64 re-pin (pre-freeze, 2026-11-23): the census is 66
        // — the Slot 64 document set lands as maintained documents
        // with this freeze's concurrency scope
        // (64 maintained + the 2 generated surfaces).
        // Build 65 re-pin (pre-freeze, 2026-11-23): the census is 70
        // — the full-app build's four documents land as maintained
        // documents (68 maintained + the 2 generated surfaces).
        // Build 68 (vc160) re-pin (pre-freeze, 2026-11-24): the census
        // is 71 — Slot 65's architecture/slot-65-autonomous-browser-
        // driver.md lands as a maintained document (69 maintained +
        // the 2 generated surfaces).
        check("(6) assets/docs tree contains exactly 72 documents (build 58: the tree census; build 61 re-pin: product/cli-hub.md lands; build 64 re-pin: the three Slot 64 documents land; build 65 re-pin: the full-app build's four documents land; build 68 re-pin: the Slot 65 document lands; build 73 re-pin: product/html-engine.md lands)",
            docFiles.size == 72, "count=${docFiles.size}")
        check("(6) assets/docs includes soul.md", "soul.md" in docFiles)
        val soulFile = File(docsDir, "prompts/soul.md")
        val soulText = if (soulFile.isFile) soulFile.readText(Charsets.UTF_8) else ""
        // RP-99-B (parent sign-off, vc191 freeze, 2026-11-29):
        // the helpfulness-line pin pointed at the TEMPLATE
        // soul ("Be genuinely helpful, not performatively
        // helpful"). The owner's own Soul superseded the
        // template by his order and now stands in soul.md
        // verbatim; the pin re-points to his Soul's own
        // opening line. His words never change to fit a pin.
        check("(6) soul.md carries his Soul's own opening line (RP-99-B)",
            soulText.contains("You are Nova. Not just an app"))
        check("(6) soul.md carries no \"Muse\" in any capitalisation (the standing name gate's word form)",
            !Regex("(?i)\\bmuse\\b").containsMatchIn(soulText))
    }

    // ---------- (7) weather removed (cleanup Class 5) ----------

    private fun leg7WeatherRemoved(context: String) {
        check("(7) NovaWeather.kt is REMOVED from project/src (cleanup Class 5 — owner order 2026-11-24, superseding D2)",
            !File(srcDir, "NovaWeather.kt").exists())
        check("(7) NovaWeatherDevice.kt is REMOVED from project/src (cleanup Class 5, 2026-11-24)",
            !File(srcDir, "NovaWeatherDevice.kt").exists())
        check("(7) NovaContext carries the wiring as wirePrefetchCaches (H2)",
            context.contains("wirePrefetchCaches"))
        check("(7) the wiring no longer prefetches any weather cache (NovaWeatherDevice.prefetch gone)",
            !context.contains("NovaWeatherDevice.prefetch"))
        check("(7) the wiring still prefetches the feeds cache (NovaFeedsDevice.prefetch kept, H2)",
            context.contains("NovaFeedsDevice.prefetch"))
    }
}
