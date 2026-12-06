package com.nova.agent

import org.json.JSONArray
import java.io.File

/**
 * Vc108ToolLoadingFixture — host proof for vc108 Leg 4
 * (TOOL LOADING, LEG4-INSPECTION.md §2/§3/§4):
 *
 *  V1 the valve fires and heals: a PLANNING round's scripted
 *      reach for sms (known, unsent) classifies KNOWN_UNSENT;
 *      firing the valve returns the valve text, writes the
 *      journal line and latches the turn — the next round's
 *      array is all 27, and sms then classifies SENT (it would
 *      execute through its unchanged dispatch branch).
 *  V2 unknown stays unknown: removed names (sendToPC,
 *      write_file, google_workspace, consult_self) and a
 *      nonsense name classify UNKNOWN even against the full
 *      set, the refusal text is byte-identical to its pre-vc108
 *      form plus vc109's chartered generate_image clause (the
 *      byte-pin below carries the new sentence verbatim), and
 *      classification alone never opens the latch.
 *  V3 the latch holds: with it open every seat sends 19 on
 *      every form; resetToolValve (the runTurn head call)
 *      closes it and the next turn's first round is narrowed
 *      again.
 *  V4 per-form parity: for each router seat, the OA array, the
 *      Gemini declarations and the Anthropic array carry the
 *      identical name set, in the shipped array order; the five
 *      construction sites build through the selector (source
 *      pins — the pre-vc108 literal chains are gone).
 *  V5 seat coverage (the charter's pin): each seat's set covers
 *      the tools its own scenario fixtures exercise — WORKING /
 *      PLANNING carry shell (Vc81ShellToolFixture,
 *      Vc107LinuxFixture), PHONE carries phone_batch
 *      (BatchFixture, Vc86OfferedFixture), VOICE carries speak
 *      (the speak-latch path), LOCAL carries the LFM3 gate's
 *      exercise tools minus the inspection's named phone_batch
 *      exception (pinned deliberately absent, with its reason),
 *      WORKER is exactly executeWorkerTool's read-only subset.
 *      The executors below the advertising layer are NOT
 *      narrowed (dispatch-branch source pins).
 *  V6 the worker door is sealed: under the worker sent set,
 *      every executable worker tool classifies SENT (an allowed
 *      call can never valve), and a call outside the set meets
 *      the worker gate refusal in executeWorkerTool BEFORE
 *      executeTool's else (source pin) — the latch is never set
 *      from the worker door.
 *  V7 the budget pin: TOOLS_BUDGET_CHARS is 17,500 (re-derived
 *      vc118-A, see the ruling note below) and every seat's OA
 *      array fits it; the full set is the only array past it,
 *      and only with the latch open.
 *  V8 voice workshop honesty: on the VOICE seat, shell is
 *      KNOWN_UNSENT — the valve path, never a silent absence.
 *  V9 aliases: bash / exec / linuxRunCommand resolve to shell
 *      for sent-set membership — SENT on seats carrying shell,
 *      KNOWN_UNSENT (never UNKNOWN) on seats without it.
 *  Plus the fat trim: the 19 descriptions sum to this build's
 *  pinned figure (the inspection's figure is 10,316, from
 *  drafted texts the inspection did not carry — only its
 *  per-tool targets and keep/cut lists; the vc108 reproduction
 *  follows those, keeps every §4-protected clause, and lands
 *  at 11,024 for the 18; vc109 adds the 19th tool,
 *  generate_image, whose description is new — no pre-trim
 *  length exists — and is pinned at its measured 507 chars,
 *  for a 19-description sum of 11,531), every pre-existing
 *  description is shorter than its pre-trim length, and the
 *  full OA array is smaller than its pre-trim 22,066 chars.
 *  Plus the local set: NovaBrains.localToolDeclarations
 *  carries exactly the LOCAL seat's three declarations in the
 *  drill's text-call form, and NovaFallback composes them into
 *  the local system prompt only when the tool route is open
 *  (source pin; byte-identical while dark).
 *
 * vc118-A correction, pre-freeze (Track M, full AgentMail;
 * design §2 + track-b-mail §2.4): the census grows by six —
 * email_list, email_read, email_search, email_send,
 * email_reply, email_draft appended after generate_image
 * (19 -> 25). Seat sets per §2.4: PLANNING/VOICE/WORKER gain
 * the read trio; WORKING gains all six; LOCAL gains none;
 * PHONE gains five — email_draft is OFF PHONE under §2.4's
 * named first cut, applied on Track M's Phase 2 measurement
 * (mail OA measured exactly on host: list 701, read 429,
 * search 542, send 880, reply 631, draft 1,192; six sum
 * 4,375). The DESC sum re-pins at 13,264 (11,531 + the six
 * measured descriptions 282/208/274/374/258/337 = 1,733).
 * BUDGET RULING (coordinator, at integration, pre-freeze,
 * on Track M's exact measurements): WORKING's vc109 array
 * measured 12,842; with all six chartered mail tools it
 * measures 17,223 — over the old 14,000, which was itself
 * derived from the pre-mail census. The coordinator ruled
 * the budget re-derived to 17,500 on that measurement
 * rather than cutting chartered tools off the WORKING seat
 * (LANE-REGISTER.md carries the ruling); PHONE keeps the
 * design's named cut (email_draft off). The V7 checks below
 * stand at full strength against the re-derived constant.
 *
 * vc128 correction, pre-freeze (chartered — she can change
 * what's inside her chat; INSPECTION-AND-DESIGN.md §5.6 +
 * §7 E13): the census grows by exactly one — edit_chat_message,
 * the 26th tool, appended LAST in ALL_TOOL_NAMES. Seat sets
 * per §5.6: TOOL_CORE gains it (carrying PLANNING + WORKING),
 * PHONE and VOICE gain it explicitly, LOCAL gains it (with
 * the design's named caveat: the on-device tool-call gate
 * re-run for the LOCAL leg is DEVICE PROOF PENDING — see
 * Vc128ChatEditFixture's E9 LOCAL leg), WORKER does NOT
 * (workers are not a seat he talks to; the worker executor
 * gains no branch). Every pin below that is mechanically
 * coupled to the census (the name list, the PLANNING size,
 * the LOCAL declarations + its OA band, the description
 * sum and the full-array band) moves with it, at the same
 * strength, each recorded at its pin; the new tool's own
 * description and OA form are measured from its landed
 * declaration (NovaChatEdit.toolOaEditChatMessage) rather
 * than pinned to a figure this fixture cannot know before
 * the implementation lands.
 * vc129 correction, pre-freeze (in-build, design §11 B13):
 * the census grows by exactly one — book, the 26th tool on
 * this base, appended LAST in ALL_TOOL_NAMES. Seat sets per
 * §6.2: book joins the universal core (PLANNING / WORKING
 * by construction), PHONE and VOICE explicitly, LOCAL with
 * its named caveat; WORKER does NOT gain it (roster workers
 * do not keep his book). The mechanically coupled pins move
 * with it, each recorded at its pin below: the census list,
 * the per-seat expected sets, the full-set counts (25 ->
 * 26), the PLANNING narrowed size (14 -> 15), the budget
 * constant pin (re-derived on the widened book schema's
 * measurement — see the V7 pin), the description sum (book
 * is new in this build, pinned at its measured length like
 * the mail descriptions), the full-array band, and the
 * LOCAL declarations / OA-size pins.
 * vc129-freeze merge: both corrections stand on the merged
 * tree — the census is 27 (edit_chat_message 26th, book
 * 27th and last); every seat set below is the union of the
 * two lanes' sets, recorded at its pin.
 *
 * Usage: Vc108ToolLoadingFixture <tempdir> <treeRoot>
 */
object Vc108ToolLoadingFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun oaNames(arr: JSONArray): List<String> {
        val out = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            out.add(arr.getJSONObject(i).getJSONObject("function").optString("name"))
        }
        return out
    }

    private fun gNames(arr: JSONArray): List<String> {
        val out = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            out.add(arr.getJSONObject(i).optString("name"))
        }
        return out
    }

    private fun anthropicNames(arr: JSONArray): List<String> {
        val out = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            out.add(arr.getJSONObject(i).optString("name"))
        }
        return out
    }

    /** True when [names] appears in ALL_TOOL_NAMES order (selection never reorders). */
    private fun inShippedOrder(names: List<String>): Boolean {
        val idx = names.map { NovaBrains.ALL_TOOL_NAMES.indexOf(it) }
        return idx.none { it < 0 } && idx == idx.sorted()
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        val tree = if (args.size > 1) File(args[1]) else File(".")
        val srcDir = File(tree, "project/src/com/nova/agent")
        val brainsSrc = File(srcDir, "NovaBrains.kt").readText(Charsets.UTF_8)
        val chatSrc = File(srcDir, "NovaChat.kt").readText(Charsets.UTF_8)
        // vc212 (RP-212-5): the NovaFallback.kt source load is out with
        // its only consumers — the local-wiring legs retired below.

        // ---------- the census of names ----------
        // vc109 gate-expectation correction, pre-freeze
        // (2026-11-20, the chartered image door): the census
        // grows by exactly one — generate_image, the 19th
        // tool, appended LAST in ALL_TOOL_NAMES (its position
        // fixes its array position on every form). The
        // census intent (the shipped order, whole) stands at
        // the new membership.
        // vc118-A correction, pre-freeze (Track M): the census
        // grows by the six mail tools, appended after
        // generate_image in the ruled order — 19 -> 25.
        // vc128 correction, pre-freeze (chartered, §7 E13):
        // the census grows by exactly one more —
        // edit_chat_message, appended LAST — 25 -> 26.
        // vc129 correction, pre-freeze (see the header): the
        // census grows by exactly one — book appended LAST
        // (25 -> 26); the shipped order of the 25 is untouched.
        // vc129-freeze merge: both appends land — 25 -> 27,
        // edit_chat_message then book (book last); the shipped
        // order of the 25 is untouched.
        // vc118-B freeze correction, pre-freeze (this freeze):
        // the census grows by the seven connector tools,
        // appended after book in the merged order — 27 -> 34.
        // Messenger gains NO tool.
        // PHONE HANDS correction, pre-freeze (2026-11-21,
        // the chartered phone-hands build): the census grows
        // by exactly one — phone_hands, appended LAST after
        // facebook — 34 -> 35; the shipped order of the 34
        // is untouched.
        // SELF-VIEW correction, pre-freeze (2026-11-23,
        // build 60, the chartered self-view build): the
        // census grows by exactly one — self_view, appended
        // LAST after phone_hands — 35 -> 36; the shipped
        // order of the 35 is untouched.
        // CLI-ANYTHING correction, pre-freeze (2026-11-23,
        // build 61, the chartered CLI-Anything build): the
        // census grows by exactly one — cli_hub, appended
        // LAST after self_view — 36 -> 37; the shipped
        // order of the 36 is untouched.
        // SNAGA correction, pre-freeze (2026-11-23,
        // build 63, the chartered Snaga build): the census
        // grows by exactly one — snaga_bridge, appended
        // LAST after cli_hub — 37 -> 38; the shipped order
        // of the 37 is untouched.
        // FULL-APP FREEZE correction, pre-freeze (2026-11-23,
        // build 65): the census grows by exactly five — the
        // merged landing order's tools, appended in order
        // after snaga_bridge: rewrite_doc, self_drive,
        // build_project, self_maintain, nova_update —
        // 38 -> 43; the shipped order of the 38 is untouched.
        // BUILD 68 (vc160) FREEZE RE-PIN (2026-11-24, pre-freeze;
        // parent sign-off SO-2 in ~/workspace/nova-slot65/SIGN-OFFS.md):
        // the census grows by exactly one — browser_job (Slot 65),
        // appended after nova_update — 43 -> 44; the shipped order
        // of the 43 is untouched.
        // BUILD 101 (vc193) FREEZE RE-PIN (2026-11-29, pre-bake;
        // parent grant in the vc193 freeze packet): the census
        // grows by exactly two — build_app + verify_signed_app
        // (Lane C, the full APK road), appended after browser_job
        // in that order — 44 -> 46; the shipped order of the 44
        // is untouched. Both join TOOL_CORE in production, so
        // PLANNING (26 -> 28) and WORKING (32 -> 34) gain them
        // by construction in the seat sets below.
        // BUILD 102 (vc194) FREEZE RE-PIN (2026-11-29;
        // parent grant in the vc194 freeze packet — RP-A-1):
        // the census grows by exactly five — invoke_subagent,
        // define_subagent, manage_subagents, swarm,
        // run_workflow (Sister set Lane A), appended after
        // verify_signed_app in that order — 46 -> 51; the
        // shipped order of the 46 is untouched. The five join
        // PLANNING (28 -> 33) and WORKING (34 -> 39) in the
        // seat sets below.
        // BUILD 103 (vc195) FREEZE RE-PIN (2026-11-29;
        // parent grant in the vc195 freeze packet — RP-B-1):
        // the census grows by exactly four — call_mcp_tool,
        // read_resource, list_resources, search_marketplace
        // (Sister set Lane B), appended after run_workflow in
        // that order — 51 -> 55; the shipped order of the 51
        // is untouched. The four join PLANNING (33 -> 37) and
        // WORKING (39 -> 43) in the seat sets below.
        // BUILD 104 (vc196) FREEZE RE-PIN (2026-11-29;
        // parent grant in the vc196 freeze packet — RP-104-2):
        // the census grows by exactly one — self_evolve
        // (Lane G, self-evolution), appended after
        // search_marketplace — 55 -> 56; the shipped order
        // of the 55 is untouched. self_evolve joins
        // PLANNING (37 -> 38) and WORKING (43 -> 44) via
        // TOOL_CORE in the seat sets below.
        // BUILD 107 (vc199) FREEZE RE-PIN (2026-11-30;
        // parent grant in the vc199 freeze packet — RP-107-2):
        // the census grows by exactly two — adversarial_verify
        // + bus_sync (Lane F, the swarm gate + the bus),
        // appended after self_evolve — 56 -> 58; the shipped
        // order of the 56 is untouched. The two join
        // PLANNING (38 -> 40) and WORKING (44 -> 46) in the
        // seat sets below.
        // BUILD 109 (vc201) FREEZE RE-PIN (2026-11-30;
        // parent grant in the vc201 freeze packet — RP-M-2):
        // the census grows by exactly one — marketing
        // (the marketing engine), appended after bus_sync —
        // 58 -> 59; the shipped order of the 58 is untouched.
        // marketing joins PLANNING (40 -> 41) and WORKING
        // (46 -> 47) via TOOL_CORE in the seat sets below.
        // vc206 (Section C) FREEZE RE-PIN (2026-11-30 —
        // RP-206-C2): the eight new connector tools join
        // the census at the connector block, after the
        // seven — 59 -> 67; the shipped order of the 59 is
        // untouched (the eight are contiguous, in
        // CONNECTOR_TOOLS order).
        check(
            "census: ALL_TOOL_NAMES is the 64, in the shipped array order [vc218 §ENGINE-WIRING (F1): 63 -> 64, engines appended at the end (standing append rule); RP-211-8's 63 superseded]",
            NovaBrains.ALL_TOOL_NAMES == listOf(
                "download_file", "phone_batch", "shell", "nova_calendar", "nova_tabs",
                "skill_shelf", "messenger", "sms", "call_phone", "contacts",
                "device_calendar", "notifications", "phone_settings", "apps",
                "device_files", "web_fetch", "web_search", "speak", "generate_image",
                "email_list", "email_read", "email_search", "email_send", "email_reply", "email_draft",
                "edit_chat_message",
                "book",
                "github", "plaid", "spotify", "dropbox", "zoom", "instagram", "facebook",
                "youtube", "x", "linkedin", "slack", "notion",
                "phone_hands", "self_view", "cli_hub", "snaga_bridge",
                "rewrite_doc", "self_drive", "build_project", "self_maintain", "nova_update",
                "browser_job", "build_app", "verify_signed_app",
                "invoke_subagent", "define_subagent", "manage_subagents", "swarm", "run_workflow",
                "call_mcp_tool", "read_resource", "list_resources", "search_marketplace",
                "self_evolve",
                "adversarial_verify", "bus_sync",
                "engines"
            )
        )
        check(
            "census: the full OA array is all 64 in order (the pre-vc108 array, kept whole for the latch)",
            oaNames(NovaBrains.allOaTools()) == NovaBrains.ALL_TOOL_NAMES &&
                gNames(NovaBrains.allGTools()) == NovaBrains.ALL_TOOL_NAMES
        )

        // ---------- per-seat sets (§2.3 of the inspection) ----------
        // vc128: TOOL_CORE gains edit_chat_message (§5.6 —
        // the seat answer: every seat he can talk to must be
        // able to obey the instruction), which carries it
        // onto PLANNING and WORKING here.
        // vc129: book joins the universal core (§6.2 — the
        // book is kept from plain chat), so PLANNING and
        // WORKING below gain it by construction.
        // vc152 (build 60, self-view): self_view joins
        // TOOL_CORE (the lane's design — the core set every
        // seat carries), which carries it onto PLANNING and
        // WORKING here by construction.
        // vc153 (build 61, CLI-Anything): cli_hub joins
        // TOOL_CORE (the design §5.2 — the core set every
        // seat carries), which carries it onto PLANNING and
        // WORKING here by construction.
        // vc155 (build 63, Snaga): snaga_bridge joins
        // TOOL_CORE (the Q3 design — the workshop's third
        // door, carried onto PLANNING and WORKING here by
        // construction).
        // BUILD 65 (the full app): TOOL_CORE gains rewrite_doc,
        // build_project and self_maintain (their registrations
        // join the core, so every seat carries them).
        // BUILD 101 (vc193): build_app + verify_signed_app join
        // TOOL_CORE (Lane C — the road's tools ride every seat's
        // core), carried onto PLANNING and WORKING here by
        // construction.
        val core = setOf("web_search", "web_fetch", "shell", "device_files", "speak", "edit_chat_message", "book", "self_view", "cli_hub", "snaga_bridge", "rewrite_doc", "build_project", "self_maintain", "build_app", "verify_signed_app", "self_evolve")
        val expected = mapOf(
            // vc118-A: PLANNING gains the mail read trio
            // (track-b-mail §2.4).
            // PHONE HANDS (2026-11-21): PLANNING gains
            // phone_settings + phone_hands — the chat-seat
            // defect of record (a plain chat turn could not
            // touch the phone) cured at the seat.
            // BUILD 65: PLANNING gains self_drive (the
            // self-drive registration).
            // BUILD 68 (vc160): PLANNING gains browser_job beside
            // self_drive (the Slot 65 registration; SO-2).
            // BUILD 102 (vc194): PLANNING gains Lane A's five
            // (sub-agents + workflows ride the deciding seat;
            // RP-A-2).
            // BUILD 103 (vc195): PLANNING gains Lane B's four
            // (the MCP client + marketplace ride the deciding
            // seat; RP-B-2).
            // BUILD 104 (vc196): PLANNING gains self_evolve
            // in TOOL_CORE (the core set above; RP-104-2).
            // BUILD 107 (vc199): PLANNING gains Lane F's two
            // (the swarm gate + the bus ride the deciding
            // seat; RP-107-2).
            // BUILD 109 (vc201): PLANNING gains marketing
            // in TOOL_CORE (the core set above; RP-M-3).
            NovaBrains.ToolSeat.PLANNING to core + setOf(
                "nova_tabs", "skill_shelf", "nova_calendar", "contacts", "device_calendar", "notifications",
                "email_list", "email_read", "email_search",
                "phone_settings", "phone_hands",
                "self_drive", "browser_job",
                "invoke_subagent", "define_subagent", "manage_subagents", "swarm", "run_workflow",
                "call_mcp_tool", "read_resource", "list_resources", "search_marketplace",
                "adversarial_verify", "bus_sync",
                // vc218 §ENGINE-WIRING (F1): the engines door
                // rides the deciding seats, as in production.
                "engines"
            ),
            // vc109 gate-expectation correction, pre-freeze
            // (2026-11-20, the chartered image door): WORKING
            // gains generate_image (12 -> 13) — the tool's
            // seat home, per the design §1.1; every other
            // seat's set below is unchanged.
            // vc118-A: WORKING gains all six mail tools (§2.4).
            // PHONE HANDS (2026-11-21): WORKING gains
            // phone_settings + phone_hands, same cure.
            // BUILD 65: WORKING gains nova_update (defect 9's
            // registration — WORKING only, by its fence) and
            // self_drive.
            // BUILD 68 (vc160): WORKING gains browser_job beside
            // self_drive (the Slot 65 registration; SO-2).
            // BUILD 102 (vc194): WORKING gains Lane A's five,
            // as on PLANNING above (RP-A-3).
            // BUILD 103 (vc195): WORKING gains Lane B's four,
            // as on PLANNING above (RP-B-3).
            // BUILD 104 (vc196): WORKING gains self_evolve
            // in TOOL_CORE, as on PLANNING above (RP-104-2).
            // BUILD 107 (vc199): WORKING gains Lane F's two,
            // as on PLANNING above (RP-107-2).
            // BUILD 109 (vc201): WORKING gains marketing
            // in TOOL_CORE, as on PLANNING above (RP-M-4).
            NovaBrains.ToolSeat.WORKING to core + setOf(
                "download_file", "nova_update", "nova_calendar", "nova_tabs", "skill_shelf", "contacts", "notifications", "sms", "generate_image",
                "email_list", "email_read", "email_search", "email_send", "email_reply", "email_draft",
                "phone_settings", "phone_hands",
                "self_drive", "browser_job",
                "invoke_subagent", "define_subagent", "manage_subagents", "swarm", "run_workflow",
                "call_mcp_tool", "read_resource", "list_resources", "search_marketplace",
                "adversarial_verify", "bus_sync",
                // vc218 §ENGINE-WIRING (F1): as on PLANNING above.
                "engines"
            ),
            // vc118-A: PHONE gains five mail tools — email_draft
            // is OFF this seat under §2.4's named first cut
            // (applied on Track M's measurement; the valve
            // covers the reach).
            // vc128: PHONE gains edit_chat_message explicitly
            // (§5.6 — its set is an explicit list, not
            // core-derived).
            // vc129: PHONE gains book explicitly (§6.2).
            // PHONE HANDS (2026-11-21): PHONE gains
            // phone_hands explicitly (its set is an explicit
            // list, not core-derived).
            NovaBrains.ToolSeat.PHONE to setOf(
                "web_search", "device_files", "speak", "phone_batch", "phone_settings", "apps",
                "notifications", "contacts", "sms", "call_phone", "device_calendar",
                "email_list", "email_read", "email_search", "email_send", "email_reply",
                "edit_chat_message",
                "book",
                "phone_hands"
            ),
            // vc118-A: VOICE gains the mail read trio (§2.4).
            // vc128: VOICE gains edit_chat_message explicitly
            // (§5.6 — the seat voice sessions will run on).
            // vc129: VOICE gains book explicitly (§6.2).
            // PHONE HANDS (2026-11-21): VOICE gains
            // phone_hands explicitly, same form.
            // BUILD 65: VOICE gains self_drive (a spoken
            // "open the video tab and…" lands in-session).
            NovaBrains.ToolSeat.VOICE to setOf(
                "speak", "web_search", "web_fetch", "nova_calendar", "device_calendar", "contacts",
                "call_phone", "sms", "notifications", "phone_settings", "phone_hands", "nova_tabs",
                "self_drive",
                "email_list", "email_read", "email_search",
                "edit_chat_message",
                "book"
            ),
            // vc212 (RP-212-5): the seat map's LOCAL entry is out —
            // ToolSeat.LOCAL is deleted with the local brain. The real
            // download_file / skill_shelf / speak tools stand in the
            // 63-tool layer, untouched.
            // vc118-A: WORKER gains the mail read trio (§2.4) —
            // advertised AND allowed at the worker door.
            NovaBrains.ToolSeat.WORKER to setOf(
                "contacts", "device_files", "device_calendar", "notifications", "sms", "messenger", "nova_calendar",
                "email_list", "email_read", "email_search"
            )
        )
        for ((seat, want) in expected) {
            check(
                "seat $seat: toolNamesForSeat is the inspection's set (${want.size} tools)",
                NovaBrains.toolNamesForSeat(seat, fullSet = false) == want
            )
            check(
                "seat $seat: the OA array carries exactly the set, in shipped order",
                oaNames(NovaBrains.oaToolsForSeat(seat, fullSet = false)).toSet() == want &&
                    inShippedOrder(oaNames(NovaBrains.oaToolsForSeat(seat, fullSet = false)))
            )
            check(
                "seat $seat: fullSet sends all 64 regardless of seat",
                NovaBrains.toolNamesForSeat(seat, fullSet = true) == NovaBrains.ALL_TOOL_NAMES.toSet() &&
                    oaNames(NovaBrains.oaToolsForSeat(seat, fullSet = true)) == NovaBrains.ALL_TOOL_NAMES
            )
        }
        check(
            "core: phone_batch is NOT in the universal core (absent from PLANNING, WORKING, VOICE)",
            listOf(
                NovaBrains.ToolSeat.PLANNING, NovaBrains.ToolSeat.WORKING,
                NovaBrains.ToolSeat.VOICE
            ).none { "phone_batch" in NovaBrains.toolNamesForSeat(it, fullSet = false) }
        )
        check(
            "PHONE exceptions named: shell and web_fetch are out of the PHONE set, web_search stays",
            "shell" !in NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.PHONE, fullSet = false) &&
                "web_fetch" !in NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.PHONE, fullSet = false) &&
                "web_search" in NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.PHONE, fullSet = false)
        )
        check(
            "seat mapping: toolSeatFor maps the router kinds onto their seats (vc110 re-pin: the fifth kind, CHAT renamed TALK, maps onto the PLANNING tool seat — the talk round advertises the planning set; vc118-A re-pin was CHAT; vc110 Amendment 4 re-pin: reasoning seat added per owner order 2026-11-20 09:43 EST — the sixth kind, REASONING, also maps onto the PLANNING tool seat)",
            NovaBrains.toolSeatFor(NovaBrains.CallShape.PLANNING) == NovaBrains.ToolSeat.PLANNING &&
                NovaBrains.toolSeatFor(NovaBrains.CallShape.WORKING) == NovaBrains.ToolSeat.WORKING &&
                NovaBrains.toolSeatFor(NovaBrains.CallShape.PHONE) == NovaBrains.ToolSeat.PHONE &&
                NovaBrains.toolSeatFor(NovaBrains.CallShape.VOICE) == NovaBrains.ToolSeat.VOICE &&
                NovaBrains.toolSeatFor(NovaBrains.CallShape.TALK) == NovaBrains.ToolSeat.PLANNING &&
                NovaBrains.toolSeatFor(NovaBrains.CallShape.REASONING) == NovaBrains.ToolSeat.PLANNING
        )

        // ---------- V7: the budget pin ----------
        // vc129 correction, pre-freeze (see the header):
        // the budget was re-derived to 19,100 on the book
        // build's measured WORKING seat (18,856 with the
        // shipped schema); Track G's declaration widening +
        // description trim landed WORKING at 19,082, inside
        // the standing constant — it does not move again.
        // vc129-freeze re-pin (budget step, measured on the
        // merged build's classes): both lanes' tools sit
        // together — WORKING measures 20,616 OA chars, over
        // both standing constants (19,000 / 19,100) — so the
        // budget is re-derived by the vc129 rule (measured
        // maximum + 250, rounded to the nearest 50):
        // 20,616 + 250 = 20,866 -> 20,850.
        // vc118-B freeze re-pin (budget step, measured on
        // this tree's classes at freeze): with all seven
        // connectors connected, WORKING measures 41,433 OA
        // chars (the nothing-connected 20,775 of this base +
        // the connected union's measured 20,658 = the seven
        // connector OA forms' 20,651 + 7 array commas; the
        // same delta measured on PLANNING) — over the
        // standing 20,850 — so the budget is re-derived by
        // the same vc129 rule (measured maximum + 250,
        // rounded to the nearest 50):
        // 41,433 + 250 = 41,683 -> 41,700. The
        // nothing-connected seats keep this base's figures
        // and fit the standing budget discipline;
        // the all-connected check below pins the connected
        // seats against the same budget.
        // PHONE HANDS re-pin (2026-11-21, pre-freeze): the
        // budget is re-derived on this build's measured
        // all-connected WORKING maximum 44,508 (phone_hands
        // + phone_settings on the chat seats) by the same
        // vc129 rule — 44,508 + 250 = 44,758 -> 44,750; the
        // dated derivation stands beside the constant.
        check(
            // CHAT-RENDER FREEZE RE-PIN (2026-11-22, pre-freeze): re-derived again by the same vc129 rule on this freeze's measured all-connected WORKING seat 41,828 (the TURN GATE's mandated sentence in device_files's description): 41,828 + 250 = 42,078 -> 42,100.
            // PHONE HANDS FREEZE RE-PIN (2026-11-22, pre-freeze): re-derived again by the same vc129 rule on this freeze's measured all-connected WORKING seat (Vc108 readout at this freeze; phone_hands joins PLANNING/WORKING/PHONE/VOICE, phone_settings joins PLANNING/WORKING, on the chat-render base): maximum + 250, rounded to the nearest 50.
            // BUILD 73 (vc165) FREEZE RE-PIN (2026-11-25, pre-bake; parent sign-off SO-165-1): re-derived again by the same vc129 rule on this freeze's measured all-connected WORKING seat, 61,191 (GitHub full power, set 4 of the combined build): 61,191 + 250 = 61,441 -> 61,450.
            // BUILD 101 (vc193) FREEZE RE-PIN (2026-11-29, parent authorization — BLOCKER 2 grant of record): re-derived again by the same vc129 rule on this freeze's measured all-connected WORKING seat, 64,624 (Lane C's build_app + verify_signed_app join TOOL_CORE/WORKING): 64,624 + 250 = 64,874 -> 64,850. The parent resolves the budget by re-derivation, NOT by trimming tool descriptions.
            // BUILD 102 (vc194) FREEZE RE-PIN (2026-11-29, parent grant — RP-A-6): re-derived again by the same vc129 rule on this freeze's measured all-connected WORKING seat, 68,489 (Lane A's five tools join PLANNING + WORKING): 68,489 + 250 = 68,739 -> 68,750. The parent resolves the budget by re-derivation, NOT by trimming tool descriptions.
            // BUILD 103 (vc195) FREEZE RE-PIN (2026-11-29, parent grant — RP-B-6): re-derived again by the same vc129 rule on this freeze's measured all-connected WORKING seat, 71,274 (Lane B's four tools join PLANNING + WORKING): 71,274 + 250 = 71,524 -> 71,500.
            // BUILD 109 (vc201) FREEZE RE-PIN (2026-11-30, parent grant — RP-M-6): re-derived again by the same vc129 rule on this freeze's measured all-connected WORKING seat, 82,032 (the marketing engine's one tool joins TOOL_CORE + PLANNING + WORKING): 82,032 + 250 = 82,282 -> 82,300. The parent resolves the budget by re-derivation, NOT by trimming tool descriptions.
            // vc206 (Section C) FREEZE RE-PIN (2026-11-30 — RP-206-C6): re-derived again by the same vc129 rule on this freeze's measured all-connected WORKING seat, 92,485 (Section C's eight new connector tools on the fifteen-connector seam): 92,485 + 250 = 92,735 -> 92,750. The parent resolves the budget by re-derivation, NOT by trimming tool descriptions.
            "V7 budget: TOOLS_BUDGET_CHARS is 84,050 (OA form; re-derived vc218 (§ENGINE-WIRING) on the measured all-connected WORKING seat, 83,798 — vc129 rule: maximum + 250, rounded to the nearest 50; the engines door joins the roster + the deciding seats; the vc211 figure 82,950 superseded)",
            NovaBrains.TOOLS_BUDGET_CHARS == 84_050
        )
        for ((seat, _) in expected) {
            val len = NovaBrains.oaToolsForSeat(seat, fullSet = false).toString().length
            println("INFO seat $seat OA array chars (post-trim): $len")
            check("V7 budget: seat $seat's OA array fits TOOLS_BUDGET_CHARS", len <= NovaBrains.TOOLS_BUDGET_CHARS)
        }
        // vc118-B (new check, same V7 pin): with ALL seven
        // connectors connected through the fixture seam, the
        // two seats that carry connector tools (PLANNING,
        // WORKING) grow past their nothing-connected sizes
        // and still fit the re-derived budget.
        // vc206 (Section C): the seam now connects ALL
        // FIFTEEN connector tools — the all-connected worst
        // case this budget is derived on grew by the eight
        // new doors, and the measurement must carry them
        // or the budget certifies a case that no longer
        // exists (RP-206-C3).
        NovaConnectorTools.connectedOverrideForTests = {
            NovaConnectorTools.CONNECTOR_TOOLS.toSet()
        }
        for (seat in listOf(NovaBrains.ToolSeat.PLANNING, NovaBrains.ToolSeat.WORKING)) {
            val len = NovaBrains.oaToolsForSeat(seat, fullSet = false).toString().length
            println("INFO seat $seat OA array chars (all-connected): $len")
            check(
                "V7 budget: seat $seat's ALL-CONNECTED OA array fits TOOLS_BUDGET_CHARS (vc118-B)",
                len <= NovaBrains.TOOLS_BUDGET_CHARS
            )
        }
        NovaConnectorTools.connectedOverrideForTests = null
        val fullLen = NovaBrains.allOaTools().toString().length
        println("INFO full OA array chars (post-trim): $fullLen")
        check(
            "V7 budget: the full set is the only array past the budget, and only as the latch's exception",
            fullLen > NovaBrains.TOOLS_BUDGET_CHARS
        )

        // ---------- V4: per-form parity + the five sites ----------
        // vc130 FREEZE RE-POINT (2026-11-21, parent sign-off
        // in FREEZE-REPORT §re-pins; fence §6a): the Anthropic
        // wire form was removed entire with its provider
        // (vc130 §3), so the parity legs run over the TWO
        // surviving forms (OA + Gemini). The anthropicTools()
        // call sites that stood here blocked the joint
        // fixture compile on this base; the form's absence
        // is pinned below instead of its parity.
        for (kind in NovaBrains.CallShape.values()) {
            val seat = NovaBrains.toolSeatFor(kind)
            val want = NovaBrains.toolNamesForSeat(seat, fullSet = false)
            val viaStash = NovaBrains.withCallShape(kind) {
                Pair(
                    oaNames(NovaBrains.oaToolsHere()).toSet(),
                    gNames(NovaBrains.gToolsHere()).toSet()
                )
            }
            check(
                "V4 parity: seat $kind — OA and Gemini arrays carry the identical set",
                viaStash.first == want && viaStash.second == want
            )
            val viaLatch = NovaBrains.withCallShape(kind) {
                NovaBrains.withToolValve(true) {
                    Pair(
                        oaNames(NovaBrains.oaToolsHere()),
                        gNames(NovaBrains.gToolsHere())
                    )
                }
            }
            check(
                "V4 parity: seat $kind with the latch open — both forms carry all 64",
                viaLatch.first == NovaBrains.ALL_TOOL_NAMES &&
                    viaLatch.second == NovaBrains.ALL_TOOL_NAMES
            )
        }
        check(
            "V4 sites: both OA construction sites build through oaToolsHere()",
            brainsSrc.split("oaToolsHere()").size - 1 >= 3 &&
                brainsSrc.contains("if (withTools) body.put(\"tools\", oaToolsHere())")
        )
        check(
            "V4 sites: both Gemini construction sites build through gToolsHere() inside the functionDeclarations wrapper",
            brainsSrc.split("gToolsHere()").size - 1 >= 3 &&
                brainsSrc.contains("JSONObject().put(\"functionDeclarations\", gToolsHere())")
        )
        check(
            "V4 sites: the pre-vc108 literal 18-put chains are gone from the request builders",
            !brainsSrc.contains("body.put(\"tools\", JSONArray().put(toolOaDownload())") &&
                !brainsSrc.contains("put(\"functionDeclarations\", JSONArray().put(toolGDownload())")
        )
        check(
            "V4 sites: the Anthropic wire form is gone entire (vc130 removal — no anthropicTools, no anthropicBody)",
            !brainsSrc.contains("anthropicTools()") && !brainsSrc.contains("fun anthropicBody")
        )

        // ---------- the valve: V1, V2, V3, V8, V9 ----------
        // vc111 RE-RULE (2026-11-20; coordinator-approved
        // pre-freeze fixture re-ruling ii-1): the E4 holder
        // move — composition contract section 2.5 deletes the
        // NovaChat valve globals in the same build that moves
        // them onto NovaTurnContext, so fixtures follow the
        // holder. This section now drives ONE NovaTurnContext
        // instance (ctx) through its as-built API
        // (resetToolValve(), noteSentToolNames(Set,
        // RouterKind), fireToolValve(String), toolValveOpen,
        // sentToolNames, turnToolSeatKind) instead of the
        // deleted NovaChat globals, and the two wiring source
        // checks below are re-pinned to the shipped ctx.
        // forms (NovaBrains.withToolValve(ctx.toolValveOpen)
        // and NovaBrains.classifyToolCall(call.name,
        // ctx.sentToolNames)). The valve BEHAVIOUR pins keep
        // their intent unchanged.
        val ctx = NovaTurnContext(
            turnId = "vc108-valve-turn",
            chatId = "vc108-valve-chat",
            accountGeneration = 0,
            accountScope = "",
            origin = TurnOrigin.OWNER,
            userText = "vc108 valve exercise",
            spokenInput = false,
            attachment = null
        )
        val storeDir = File(dir, "store")
        storeDir.mkdirs()
        NovaStore.init(storeDir)

        val planningSet = NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.PLANNING, fullSet = false)
        val workingSet = NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.WORKING, fullSet = false)
        val voiceSet = NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.VOICE, fullSet = false)
        val workerSet = NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.WORKER, fullSet = false)

        // V1 — fires and heals.
        ctx.resetToolValve()
        ctx.noteSentToolNames(planningSet, NovaBrains.CallShape.PLANNING)
        check(
            "V1: a PLANNING round's reach for sms classifies KNOWN_UNSENT",
            NovaBrains.classifyToolCall("sms", ctx.sentToolNames) == NovaBrains.ToolCallClass.KNOWN_UNSENT
        )
        check("V1: the latch is closed before the reach", !ctx.toolValveOpen)
        val valveText = ctx.fireToolValve("sms")
        check(
            "V1: firing returns the valve result text (not an executor result, not a failure)",
            valveText == NovaBrains.valveResultText("sms") &&
                valveText.startsWith("Valve: sms is a real tool but was not in this round's tool set, so it was not run.") &&
                valveText.contains("The full tool set rides the next round of this turn")
        )
        check("V1: firing latches the turn's valve open", ctx.toolValveOpen)
        val journal = NovaJournal.entries()
        var valveJournalled = false
        for (i in 0 until journal.length()) {
            val e = journal.getJSONObject(i)
            if (e.optString("stage") == "tool-valve" && e.optString("text").contains("sms") &&
                e.optString("text").contains("planning")
            ) {
                valveJournalled = true
            }
        }
        check("V1: the firing wrote the tool-valve journal line (seat + tool named)", valveJournalled)
        check(
            "V1: the next round's set is the full set, and the re-called sms now classifies SENT (it executes)",
            NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.PLANNING, ctx.toolValveOpen) ==
                NovaBrains.ALL_TOOL_NAMES.toSet() &&
                NovaBrains.classifyToolCall(
                    "sms",
                    NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.PLANNING, ctx.toolValveOpen)
                ) == NovaBrains.ToolCallClass.SENT
        )
        check(
            "V1: the sms dispatch branch itself is unchanged (the executor was never narrowed)",
            chatSrc.contains("\"sms\" -> NovaPhoneTools.runSmsTool(args)")
        )

        // V3 — the latch holds for the turn, clears on the next.
        check(
            "V3: with the latch open, a later round on another seat still sends all 64 (no re-narrowing mid-turn)",
            oaNames(NovaBrains.oaToolsForSeat(NovaBrains.ToolSeat.VOICE, ctx.toolValveOpen)) ==
                NovaBrains.ALL_TOOL_NAMES &&
                gNames(NovaBrains.gToolsForSeat(NovaBrains.ToolSeat.WORKING, ctx.toolValveOpen)) ==
                NovaBrains.ALL_TOOL_NAMES
        )
        ctx.resetToolValve()
        check(
            "V3: resetToolValve (runTurn's head) closes the latch — the next turn's first round is narrowed again",
            !ctx.toolValveOpen &&
                // vc128: PLANNING's narrowed set grows 14 -> 15
                // with edit_chat_message in TOOL_CORE (§5.6).
                // vc129-freeze merge: book in TOOL_CORE grows
                // it once more, 15 -> 16 (the pin below).
                // PHONE HANDS (2026-11-21): PLANNING gains
                // phone_settings + phone_hands, 16 -> 18.
                // SELF-VIEW (2026-11-23, build 60): self_view
                // in TOOL_CORE grows it once more, 18 -> 19.
                // CLI-ANYTHING (2026-11-23, build 61): cli_hub
                // in TOOL_CORE grows it once more, 19 -> 20.
                // SNAGA (2026-11-23, build 63): snaga_bridge
                // in TOOL_CORE grows it once more, 20 -> 21.
                // BUILD 65 (the full app): rewrite_doc,
                // build_project and self_maintain join
                // TOOL_CORE and self_drive joins PLANNING,
                // growing it once more, 21 -> 25.
                // BUILD 68 (vc160) (2026-11-24, SO-2): browser_job
                // joins PLANNING beside self_drive, growing it
                // once more, 25 -> 26.
                // BUILD 101 (vc193) FREEZE RE-PIN (2026-11-29,
                // parent grant 3 — the Vc108 census re-pin):
                // build_app + verify_signed_app join TOOL_CORE,
                // growing it once more, 26 -> 28. (This leg's
                // stale 26 was one of the freeze's 17 run-1
                // failures, grouped under BLOCKER 1; the pin
                // moves with the granted census.)
                // BUILD 102 (vc194) FREEZE RE-PIN (2026-11-29,
                // parent grant — RP-A-4): Lane A's five tools
                // join PLANNING, growing it once more, 28 -> 33.
                // BUILD 103 (vc195) FREEZE RE-PIN (2026-11-29,
                // parent grant — RP-B-4): Lane B's four tools
                // join PLANNING, growing it once more, 33 -> 37.
                // BUILD 104 (vc196) FREEZE RE-PIN (2026-11-29,
                // parent grant — RP-104-2): self_evolve joins
                // TOOL_CORE, growing it once more, 37 -> 38.
                // BUILD 107 (vc199) FREEZE RE-PIN (2026-11-30,
                // parent grant — RP-107-2): Lane F's two join
                // PLANNING, growing it once more, 38 -> 40.
                // BUILD 109 (vc201) FREEZE RE-PIN (2026-11-30,
                // parent grant — RP-M-5): marketing joins
                // TOOL_CORE, growing PLANNING once more, 40 -> 41.
                // VC211 §J RE-PIN (2026-11-30 — RP-211-8):
                // marketing is OUT whole, leaving TOOL_CORE and
                // PLANNING once more, 41 -> 40.
                // VC218 §ENGINE-WIRING RE-PIN (2026-12-02):
                // the engines door joins PLANNING (the deciding
                // seats), growing it once more, 40 -> 41.
                oaNames(NovaBrains.oaToolsForSeat(NovaBrains.ToolSeat.PLANNING, ctx.toolValveOpen)).size == 41
        )
        check(
            "V3 wiring: runTurn clears the valve at the turn's head, beside the voice state",
            chatSrc.contains("resetToolValve()") &&
                chatSrc.contains("NovaBrains.withToolValve(ctx.toolValveOpen)")
        )

        // V2 — unknown stays unknown.
        ctx.resetToolValve()
        for (ghost in listOf("sendToPC", "write_file", "google_workspace", "consult_self", "definitely_not_a_tool")) {
            check(
                "V2: \"$ghost\" classifies UNKNOWN against a narrowed set AND against the full set",
                NovaBrains.classifyToolCall(ghost, planningSet) == NovaBrains.ToolCallClass.UNKNOWN &&
                    NovaBrains.classifyToolCall(ghost, NovaBrains.ALL_TOOL_NAMES.toSet()) ==
                    NovaBrains.ToolCallClass.UNKNOWN
            )
        }
        check("V2: classification alone never opens the latch", !ctx.toolValveOpen)
        check(
            // vc109 gate-expectation correction, pre-freeze
            // (2026-11-20, the chartered image door): the
            // refusal gains exactly one clause — ", and
            // generate_image to make a picture" — after the
            // speak clause, taken verbatim from the landed
            // NovaChat.UNKNOWN_TOOL_REFUSAL; the rest of the
            // sentence is byte-unchanged from its pre-vc108
            // form, and the byte-pin stands at the new text.
            // PHONE HANDS correction, pre-freeze (2026-11-21,
            // the chartered phone-hands build), same form:
            // the refusal gains exactly one tail clause —
            // ", and phone_hands to work the phone's screen
            // with her hands" — after the generate_image
            // clause; the vc86-pinned list segment and the
            // rest of the sentence are byte-unchanged, and
            // the byte-pin stands at the new text.
            // SELF-VIEW correction, pre-freeze (2026-11-23,
            // build 60, the chartered self-view build), same
            // form: the refusal gains exactly one tail clause
            // — ", and self_view to look at her own screen
            // and change her own settings" — after the
            // phone_hands clause; the rest of the sentence is
            // byte-unchanged, and the byte-pin stands at the
            // new text.
            // SNAGA correction, pre-freeze (2026-11-23,
            // build 63, the chartered Snaga build), same
            // form: the refusal gains exactly one tail clause
            // — ", and snaga_bridge to create a new tool in
            // her own registry when no shipped tool fits" —
            // after the self_view clause; the rest of the
            // sentence is byte-unchanged, and the byte-pin
            // stands at the new text.
            // BUILD 65 RE-PIN (2026-11-23, pre-freeze): the refusal
            // gains the self-drive build's tail clause — ", and
            // self_drive to drive my own app's interface" — taken
            // verbatim from the shipped constant (the §6
            // registration; nova-contract.txt carries the same
            // string).
            "V2: the unknown-tool refusal is byte-identical to its pre-vc108 form plus vc109's chartered generate_image clause, the phone-hands tail clause, the self-view tail clause, the snaga tail clause and the self-drive tail clause",
            NovaChat.UNKNOWN_TOOL_REFUSAL.replace("%s", "sendToPC") ==
                "Unknown tool: sendToPC. Work tools on this phone are phone_batch, shell, nova_calendar, nova_tabs, download_file, skill_shelf, messenger, sms, call_phone, contacts, device_calendar, notifications, phone_settings, apps and device_files — plus web_search and web_fetch for the web, and speak to say a text aloud on this phone, and generate_image to make a picture, and phone_hands to work the phone's screen with her hands, and self_view to look at her own screen and change her own settings, and snaga_bridge to create a new tool in her own registry when no shipped tool fits, and self_drive to drive my own app's interface. There is no PC tool in this build — all work runs on this phone."
        )
        check(
            "V2 wiring: executeTool's else splits on classifyToolCall — KNOWN_UNSENT fires the valve, else the refusal",
            chatSrc.contains("NovaBrains.classifyToolCall(call.name, ctx.sentToolNames)") &&
                chatSrc.contains("NovaBrains.ToolCallClass.KNOWN_UNSENT") &&
                chatSrc.contains("fireToolValve(NovaBrains.resolveToolName(call.name))") &&
                chatSrc.contains("UNKNOWN_TOOL_REFUSAL.replace(\"%s\", call.name)")
        )

        // V8 — voice workshop honesty.
        check(
            "V8: on the VOICE seat a shell reach is the valve's case (KNOWN_UNSENT), never a silent absence or an unknown",
            NovaBrains.classifyToolCall("shell", voiceSet) == NovaBrains.ToolCallClass.KNOWN_UNSENT &&
                NovaBrains.valveResultText("shell").startsWith("Valve: shell is a real tool")
        )

        // V9 — aliases resolve to shell for membership.
        check(
            "V9: bash / exec / linuxRunCommand resolve to shell",
            NovaBrains.resolveToolName("bash") == "shell" &&
                NovaBrains.resolveToolName("exec") == "shell" &&
                NovaBrains.resolveToolName("linuxRunCommand") == "shell" &&
                NovaBrains.resolveToolName("sms") == "sms"
        )
        check(
            "V9: an alias is SENT on seats carrying shell (no false valve fire)",
            NovaBrains.classifyToolCall("bash", workingSet) == NovaBrains.ToolCallClass.SENT &&
                NovaBrains.classifyToolCall("exec", planningSet) == NovaBrains.ToolCallClass.SENT
        )
        check(
            "V9: an alias on a seat without shell is KNOWN_UNSENT (the valve's case), never UNKNOWN",
            NovaBrains.classifyToolCall("bash", voiceSet) == NovaBrains.ToolCallClass.KNOWN_UNSENT
        )

        // ---------- V5: seat coverage ----------
        check(
            "V5: WORKING and PLANNING carry shell (Vc81ShellToolFixture / Vc107LinuxFixture exercise it)",
            "shell" in workingSet && "shell" in planningSet
        )
        check(
            "V5: PHONE carries phone_batch (BatchFixture / Vc86OfferedFixture exercise it)",
            "phone_batch" in NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.PHONE, fullSet = false)
        )
        // vc111 RE-RULE (2026-11-20; owner amendment
        // 2026-11-19 22:45 EST — dictation is not
        // conversation; composition ruling C-5 deleted the
        // speak latch write): the pin that stood here asserted
        // chatSrc.contains("turnVoiceConversation = true") —
        // a speak call latching the turn onto the VOICE seat.
        // That behaviour is removed by ruling, so the pin is
        // re-ruled to its protective intent inverted: VOICE
        // still carries speak, and the speak branch must write
        // NO latch — its region of NovaChat (the "speak"
        // branch, up to the reaction branch) contains no
        // voiceConversation = true assignment in either its
        // shipped global form or its per-context form.
        // (vc111 freeze, 2026-11-21: carried over vc110's
        // freeze form of the pin — "turnContext?.
        // voiceConversation = true" — contract §5.3 R-4.)
        val speakRegion = chatSrc.substringAfter("\"speak\" -> {").substringBefore("REACTION_TOOL_NAME ->")
        check(
            "V5: VOICE carries speak, and RE-RULED 2026-11-20 — the speak branch writes NO voice latch (no voiceConversation = true assignment in the speak branch region; composition ruling C-5)",
            "speak" in voiceSet && speakRegion.isNotEmpty() &&
                !speakRegion.contains("voiceConversation = true") &&
                !speakRegion.contains("turnVoiceConversation = true")
        )
        // vc212 (RP-212-5): the two V5 LOCAL legs retire with the seat
        // (the LFM3 gate's exercise set + the phone_batch exception —
        // both were statements about a seat that no longer exists).
        check(
            "V5: WORKER is exactly executeWorkerTool's read-only subset (source-pinned refusal set)",
            workerSet == setOf(
                "contacts", "device_files", "device_calendar", "notifications", "sms", "messenger", "nova_calendar",
                "email_list", "email_read", "email_search"
            ) && chatSrc.contains("is not in the worker's read-only tool subset")
        )
        check(
            "V5 (vc118): WORKING carries all six mail tools; PLANNING / VOICE / WORKER carry exactly the read trio",
            NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.WORKING, fullSet = false)
                .containsAll(setOf("email_list", "email_read", "email_search", "email_send", "email_reply", "email_draft")) &&
                listOf(NovaBrains.ToolSeat.PLANNING, NovaBrains.ToolSeat.VOICE, NovaBrains.ToolSeat.WORKER).all { seat ->
                    val s = NovaBrains.toolNamesForSeat(seat, fullSet = false)
                    s.containsAll(setOf("email_list", "email_read", "email_search")) &&
                        "email_send" !in s && "email_reply" !in s && "email_draft" !in s
                }
        )
        check(
            "V5 (vc118): PHONE carries five mail tools and email_draft is OFF it — §2.4's named first cut, applied on measurement and pinned (the valve covers the reach)",
            NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.PHONE, fullSet = false).let { s ->
                s.containsAll(setOf("email_list", "email_read", "email_search", "email_send", "email_reply")) &&
                    "email_draft" !in s
            }
        )
        check(
            // vc128 (§5.6, the seat answer): the edit tool is
            // on every seat he can talk to — PLANNING and
            // WORKING through TOOL_CORE, PHONE / VOICE
            // explicitly — and deliberately NOT on
            // WORKER (workers are not a seat he talks to, and
            // executeWorkerTool gains no branch for it).
            // vc212 (RP-212-5): LOCAL leaves the list with the seat.
            "V5 (vc128): edit_chat_message is on PLANNING / WORKING / PHONE / VOICE and absent from WORKER",
            listOf(
                NovaBrains.ToolSeat.PLANNING, NovaBrains.ToolSeat.WORKING, NovaBrains.ToolSeat.PHONE,
                NovaBrains.ToolSeat.VOICE
            ).all { "edit_chat_message" in NovaBrains.toolNamesForSeat(it, fullSet = false) } &&
                "edit_chat_message" !in workerSet
        )
        check(
            "V5: the executors below the advertising layer are not narrowed (dispatch branches stand)",
            chatSrc.contains("\"phone_batch\" -> NovaChatDoors.runAutomationBatch") &&
                chatSrc.contains("\"device_files\" -> NovaPhoneTools.runDeviceFilesTool(args)") &&
                chatSrc.contains("\"web_search\" -> {") &&
                chatSrc.contains("\"speak\" -> {")
        )

        // ---------- V6: the worker door is sealed ----------
        check(
            "V6: under the worker sent set, every tool a worker may execute classifies SENT (an allowed call can never valve)",
            workerSet.all {
                NovaBrains.classifyToolCall(it, workerSet) == NovaBrains.ToolCallClass.SENT
            }
        )
        // vc111 HOLDER-MOVE MIGRATION (2026-11-20, F1 battery
        // stage; same pattern as re-ruling ii-1 above): the
        // sent set moved onto NovaTurnContext with the valve
        // (composition contract section 2.5), so the worker
        // door no longer assigns a NovaChat global — it swaps
        // the CONTENTS of ctx.sentToolNames (clear + addAll
        // of the WORKER set) around its delegations and
        // restores them the same way (clear + addAll of
        // prevSentToolNames) in its finally. The pin's intent
        // (swap to the WORKER set, restore afterwards) is
        // unchanged; only the holder's form is re-pinned to
        // the shipped ctx. restore line.
        check(
            "V6 wiring: the worker door swaps the sent set to the WORKER set around its delegations and restores it",
            chatSrc.contains("NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.WORKER, fullSet = false)") &&
                chatSrc.contains("ctx.sentToolNames.addAll(prevSentToolNames)")
        )
        // BUILD 144 GATE CORRECTION: both needles re-bind to the
        // shipped shapes, neither truth changed. (i) The
        // one-line sendSync needle drifted when the worker send
        // grew its withPick wrapper (the call now opens on its
        // own line, arguments on the next) — the pin was already
        // red on the untouched base for this needle. (ii) Build
        // 144's agent road branches the seat at this one send:
        // WORKING for a staffed agent, WORKER for every other
        // run of the loop — the worker road still sends under
        // the WORKER seat through the same plain sendSync door.
        check(
            "V6 wiring: the worker loop sends under the WORKER tool seat, through the plain sendSync door",
            chatSrc.contains("if (agent) NovaBrains.ToolSeat.WORKING else NovaBrains.ToolSeat.WORKER") &&
                chatSrc.contains("system, msgs, withTools = true,")
        )

        // ---------- the local set — RETIRED (vc212, RP-212-5) ----------
        // The whole section (the LOCAL declarations census, the
        // small-window OA budget band, the NovaFallback wiring legs)
        // pinned the local brain's tool seat: NovaBrains
        // .localToolDeclarations, ToolSeat.LOCAL and NovaFallback are
        // deleted whole by the local-brain leg. The absence itself is
        // pinned by LocalBrainAbsenceFixture; the real download_file /
        // skill_shelf / speak tools stand in the 63-tool layer and are
        // pinned by the seat censuses above.

        // ---------- the fat trim ----------
        // vc128: the 26th tool's description + OA form are
        // measured from its landed declaration (the header
        // note carries the reason) — the sum and full-array
        // pins below subtract them back out, so the 25
        // pre-existing pins stand at their exact strength.
        val editDesc = NovaChatEdit.toolOaEditChatMessage().getJSONObject("function").optString("description")
        val editOaLen = NovaChatEdit.toolOaEditChatMessage().toString().length
        println("INFO edit_chat_message description chars (measured from the landed declaration): ${editDesc.length}")
        println("INFO edit_chat_message OA form chars (measured): $editOaLen")
        val descs = listOf(
            "download_file" to NovaBrains.DOWNLOAD_DESC,
            "phone_batch" to NovaChatDoors.BATCH_DESC,
            "shell" to NovaChatDoors.SHELL_DESC,
            "nova_calendar" to NovaChatDoors.CALENDAR_TOOL_DESC,
            "nova_tabs" to NovaBrains.TABS_DESC,
            "skill_shelf" to NovaBrains.SKILL_SHELF_DESC,
            "messenger" to NovaMessenger.MESSENGER_TOOL_DESC,
            "sms" to NovaPhoneTools.SMS_DESC,
            "call_phone" to NovaPhoneTools.CALL_DESC,
            "contacts" to NovaPhoneTools.CONTACTS_DESC,
            "device_calendar" to NovaPhoneTools.DEVICE_CALENDAR_DESC,
            "notifications" to NovaPhoneTools.NOTIFICATIONS_DESC,
            "phone_settings" to NovaPhoneTools.PHONE_SETTINGS_DESC,
            "apps" to NovaPhoneTools.APPS_DESC,
            "device_files" to NovaPhoneTools.DEVICE_FILES_DESC,
            "web_fetch" to NovaWeb.WEB_FETCH_DESC,
            "web_search" to NovaWeb.WEB_SEARCH_DESC,
            // SO-93-3 re-pin (parent, 2026-11-27, build 93 / the voice strip): NovaSpeech deleted with the phone engine voice; the speak description now stands on the surviving door, NovaVoiceStack.
            "speak" to NovaVoiceStack.SPEAK_DESC,
            // vc109: the 19th tool's description (NovaImage).
            "generate_image" to NovaImage.IMAGE_DESC,
            // vc118-A: the six mail tools' descriptions
            // (NovaMail) — new in this build, pinned at their
            // measured lengths in the loop below.
            "email_list" to NovaMail.EMAIL_LIST_DESC,
            "email_read" to NovaMail.EMAIL_READ_DESC,
            "email_search" to NovaMail.EMAIL_SEARCH_DESC,
            "email_send" to NovaMail.EMAIL_SEND_DESC,
            "email_reply" to NovaMail.EMAIL_REPLY_DESC,
            "email_draft" to NovaMail.EMAIL_DRAFT_DESC,
            // vc128: the 26th tool's description (NovaChatEdit),
            // measured from its OA declaration above.
            "edit_chat_message" to editDesc,
            // vc129: the book tool's description (NovaBook)
            // — 27th on the merged tree.
            "book" to NovaBook.BOOK_DESC
        )
        // Pre-trim lengths as measured on the vc107 base (this
        // fixture's own extraction; the inspection's stick read
        // 14,049 in total, this extraction 14,138 — the pin is
        // per-tool SHORTER plus the post-trim sum band).
        val before = mapOf(
            "download_file" to 340, "phone_batch" to 1674, "shell" to 1742,
            "nova_calendar" to 502, "nova_tabs" to 511, "skill_shelf" to 1033,
            "messenger" to 1041, "sms" to 592, "call_phone" to 452,
            "contacts" to 275, "device_calendar" to 738, "notifications" to 811,
            "phone_settings" to 995, "apps" to 803, "device_files" to 1174,
            "web_fetch" to 644, "web_search" to 384, "speak" to 427
        )
        var descSum = 0
        for ((name, desc) in descs) {
            descSum += desc.length
            if (name == "book") {
                // vc129: book's description is NEW in this
                // build — no pre-trim length exists — pinned
                // at its measured 324 chars (the widened
                // schema's description trim landed it there;
                // Track G's budget measurement).
                check(
                    "trim: book's description is new in vc129, pinned at its measured 324 chars (no pre-trim length exists)",
                    desc.length == 324
                )
            } else if (name.startsWith("email_")) {
                // vc118-A: the mail descriptions are NEW in
                // this build — no pre-trim length exists — so
                // each is pinned at its measured length
                // (host-measured from the landed NovaMail.kt:
                // list 282, read 208, search 274, send 374,
                // reply 258, draft 337).
                val measured = mapOf(
                    "email_list" to 282, "email_read" to 208, "email_search" to 274,
                    "email_send" to 374, "email_reply" to 258, "email_draft" to 337
                )
                check(
                    "trim: $name's description is new in vc118, pinned at its measured ${measured[name]} chars (no pre-trim length exists)",
                    desc.length == measured[name]
                )
            } else if (name == "edit_chat_message") {
                // vc128: edit_chat_message is NEW in vc128 —
                // no pre-trim length exists. Its pin is the
                // OA/Gemini parity on the one shared
                // description (the house pattern: both
                // builders carry the same description text),
                // measured from the landed declarations.
                check(
                    "trim: edit_chat_message's description is new in vc128, shared verbatim by its OA and Gemini declarations (${desc.length} chars, measured)",
                    desc.isNotEmpty() &&
                        NovaChatEdit.toolGEditChatMessage().optString("description") == desc
                )
            } else if (name == "device_files") {
                // CHAT-RENDER FREEZE RE-PIN (2026-11-22,
                // gate-expectation correction, pre-freeze):
                // the TURN GATE's mandated sentence (289
                // chars, the owner's gate text) was ADDED to
                // this description by his order — it now
                // measures 1,207, past its pre-trim 1,174, so
                // the shorter-than form no longer applies;
                // like the other by-order descriptions it is
                // pinned at its measured length instead.
                check(
                    "trim: device_files's description carries the turn gate's mandated sentence, pinned at its measured 1207 chars (chat-render re-pin: the gate sentence of 289 chars added by the owner's order over its 139 measure of 918; no shorter-than form applies)",
                    desc.length == 1207
                )
            } else if (name == "phone_settings") {
                // BUILD 59 FREEZE RE-PIN (2026-11-23,
                // gate-expectation correction, pre-freeze):
                // the phone-power build's chartered sentences
                // (the rooted-permission roads for airplane
                // and location; Bluetooth's adapter road) grew
                // this description past its pre-trim 995, so
                // the shorter-than form no longer applies; in
                // the same build it was budget-trimmed to keep
                // the WORKING seat's all-connected OA array
                // under TOOLS_BUDGET_CHARS (45,012 measured
                // against the 45,050 cap at this freeze), and
                // like the other by-order descriptions it is
                // pinned at its measured length instead.
                check(
                    "trim: phone_settings's description carries the phone-power roads, budget-trimmed and pinned at its measured 1077 chars (build 59 re-pin: chartered growth over its pre-trim 995, trimmed back to fit the tools budget; no shorter-than form applies)",
                    desc.length == 1077
                )
            } else if (name == "generate_image") {
                // vc109 gate-expectation correction,
                // pre-freeze (2026-11-20): generate_image is
                // NEW in vc109 — it has no pre-trim length to
                // be shorter than, so its pin is its measured
                // length instead (507 chars, measured from
                // the landed NovaImage.kt).
                // sixpick re-pin (2026-11-21): the six-pick
                // redesign rewrote the description's walk
                // sentences (the Image pick's walk, edits on
                // the same walk minus the free road) — its
                // measured length is now 540 chars, measured
                // from the landed NovaImage.kt.
                // ROUTER-DELETION RE-PIN (owner, 2026-11-25):
                // the deletion rewrote the walk sentences
                // again (the one model's chain; edits on the
                // same chain skipping the free Recraft road) —
                // its measured length was 519 chars then.
                // FINAL-SHAPE RE-PIN (owner, 2026-11-27):
                // NovaImage.kt is restored byte-identical to
                // the shipped vc174 file — IMAGE_DESC is
                // vc174's text again and its measured length
                // is back at 540 chars, measured from the
                // landed NovaImage.kt.
                check(
                    "trim: generate_image's description is new in vc109, pinned at its measured 540 chars (sixpick re-pin: was 507 before the Image pick rewrite; router-deletion re-pin (2026-11-25): was 540 before the one-chain rewrite, 519 under it; final-shape re-pin (2026-11-27): 540 again with the vc174 restore; no pre-trim length exists)",
                    desc.length == 540
                )
            } else if (name == "download_file") {
                // SO-161-6 (parent sign-off, pre-freeze,
                // 2026-11-24): build 69's item 4 (downloads
                // to her side) REWROTE this description to
                // name her own downloads folder — it measures
                // 422 chars, past its pre-trim 340 (the
                // shipped vc160 text measured 329), so the
                // shorter-than form no longer applies; like
                // the other by-order descriptions it is
                // pinned at its measured length instead.
                check(
                    "trim: download_file's description carries the downloads-to-her-side wording, pinned at its measured 422 chars (SO-161-6 re-pin: item 4's chartered rewrite over its shipped 329; no shorter-than form applies)",
                    desc.length == 422
                )
            } else {
                check(
                    "trim: $name's description is shorter than its pre-trim ${before[name]} chars (now ${desc.length})",
                    desc.length < (before[name] ?: Int.MAX_VALUE)
                )
            }
        }
        println("INFO descriptions sum (post-trim): $descSum")
        check(
            // vc109 gate-expectation correction, pre-freeze
            // (2026-11-20): the sum grows by exactly the new
            // tool's description — 11,024 (the 18, above) +
            // 507 (generate_image, measured) = 11,531 — and
            // the tight band moves with it at the same width.
            // vc129-freeze re-pin (budget step): the merged
            // 27-tool descSum measures 14,258 (13,264 + edit
            // 670 + book 324); subtracting the measured edit
            // description back out leaves 13,588 — exactly
            // the quantity vc129's copy of this pin asserted
            // directly (the 25 at 13,264 plus book's 324), so
            // vc129's band transfers whole at its exact
            // offsets (-138 / +212, width 350).
            // sixpick re-pin (2026-11-21): the Image pick
            // rewrite grew generate_image's description by
            // a measured 33 chars (507 -> 540, above), so
            // the sum measures 14,495 and the quantity
            // below 13,825; vc129's band moves by the same
            // measured 33 at the same width (350).
            // chat-render freeze re-pin (2026-11-22,
            // pre-freeze): the TURN GATE's mandated sentence
            // grew device_files's description by a measured
            // 289 chars (918 -> 1,207, above), so the sum
            // measures 14,784 and the quantity below 14,114;
            // the band moves by the same measured 289 at the
            // same width (350).
            // PHONE HANDS FREEZE RE-PIN (2026-11-22,
            // pre-freeze): phone_settings' description
            // grows by its chartered manner + relay
            // sentences (prepared lane 2026-11-21: 636 ->
            // 905, still under its pre-trim 995), so the sum
            // measures 15,053 and the quantity below 14,383;
            // the band moves by the same measured 269 at
            // the same width (350).
            // BUILD 59 FREEZE RE-PIN (2026-11-23,
            // pre-freeze): the phone-power build's
            // phone_settings growth (905 -> 1,077 measured,
            // the chartered roads' sentences budget-trimmed
            // to fit the tools cap, above) moves the sum to
            // 15,229 measured and the quantity below to
            // 14,559; the band moves by the same measured
            // 176 at the same width (350).
            // BUILD 69 FREEZE RE-PIN (2026-11-24,
            // pre-freeze, parent sign-off SO-161-6): item
            // 4's download_file description rewrite (the
            // shipped 329 -> 422 measured, the
            // downloads-to-her-side wording, above) moves
            // the sum to 15,322 measured and the quantity
            // below to 14,652; the band moves by the same
            // measured 93 at the same width (350).
            "trim: the 27 descriptions sum to this build's figure, pinned tight (descSum 15,322 measured; the pin below subtracts the measured edit description back out, leaving the 25 plus book at 14,652 — vc129's band at its exact offsets, moved +33 by the sixpick Image-desc rewrite, +289 by the chat-render gate sentence, +269 by the phone-hands manner sentences, +176 by the phone-power build's phone_settings growth and +93 by build 69's download_file rewrite)",
            (descSum - editDesc.length) in 14_333..14_683 // SO-93-3 re-pin (parent, 2026-11-27): +23 = the exact length delta of the build-93 speak description (397 → 420 chars)
        )
        check(
            // vc109 gate-expectation correction, pre-freeze
            // (2026-11-20): the full array grows by exactly
            // the new tool's OA form — vc108's frozen 19,657
            // + 1,013 (the generate_image OA object at 1,012
            // chars + its array comma) = 20,670 expected —
            // and the band moves at the same width; the
            // 19-tool array still lands under the 18-tool
            // pre-trim 22,066.
            // vc129-freeze re-pin (budget step): the merged
            // full OA array measures 28,444 at 27 tools;
            // subtracting edit_chat_message's measured OA
            // form + its comma leaves 26,910 — exactly the
            // full-array quantity vc129's copy of this pin
            // asserted directly (its 26-tool full array), so
            // vc129's band transfers whole at its exact
            // offsets (-410 / +390, width 800).
            // vc118-B freeze re-pin (pre-freeze, this freeze):
            // the full array grows by exactly the seven
            // connector OA forms — measured at vc118-B Phase 2
            // (github 3,658 + plaid 2,075 + spotify 4,638 +
            // dropbox 2,926 + zoom 2,758 + instagram 2,461 +
            // facebook 2,135 = 20,651) plus 7 array commas =
            // 20,658 over this base's 27-tool array (28,603,
            // from the fixture's measured 34-tool readout
            // less the same 20,658 delta), landing at 49,261
            // at 34 tools, measured by this fixture at
            // freeze; the band moves with it at vc129's exact
            // offsets (-410 / +390, width 800).
            // chat-render freeze re-pin (2026-11-22,
            // pre-freeze): the same gate sentence grows the
            // full array by a measured 395 (the description
            // rides the array's forms), landing at 49,656
            // measured by this fixture at freeze; the band
            // moves with it at vc129's exact offsets
            // (-410 / +390, width 800).
            // PHONE HANDS FREEZE RE-PIN (2026-11-22,
            // pre-freeze): the full array grows by
            // phone_hands' OA form and its comma (1,663,
            // the delta the lane's full-array fix measured)
            // and by phone_settings' manner growth (269,
            // above) — landing at 51,588 measured by this
            // fixture at this freeze over 35 tools; the
            // band moves with it at vc129's exact offsets
            // (-410 / +390, width 800).
            // BUILD 59 FREEZE NOTE (2026-11-23, pre-freeze):
            // the phone-power build's phone_settings growth
            // (budget-trimmed, above) lands the full array
            // at 51,802 measured by this fixture at this
            // freeze — inside the standing band, which
            // therefore does not move.
            // BUILD 60 FREEZE RE-PIN (2026-11-23, pre-freeze):
            // the full array grows by exactly self_view's OA
            // form and its comma (2,001, the delta this
            // fixture measures between the phone-power base's
            // 51,802 and this tree) — landing at 53,803
            // measured by this fixture at this freeze over
            // 36 tools; the band moves with it at vc129's
            // exact offsets (-624 / +176, width 800).
            // BUILD 61 FREEZE RE-PIN (2026-11-23, pre-freeze):
            // the full array grows by exactly cli_hub's OA
            // form and its comma (1,127, the delta this
            // fixture measures between build 60's 53,803 and
            // this tree) — landing at 54,930 measured by this
            // fixture at this freeze over 37 tools; the band
            // moves with it at the same offsets (-624 / +176,
            // width 800).
            // BUILD 63 FREEZE RE-PIN (2026-11-23, pre-freeze):
            // the full array grows by exactly snaga_bridge's
            // OA form and its comma (2,473, the delta this
            // fixture measures between build 61's 54,930 and
            // this tree) — landing at 57,403 measured by this
            // fixture at this freeze over 38 tools; the band
            // moves with it at the same offsets (-624 / +176,
            // width 800).
            // BUILD 65 FREEZE RE-PIN (2026-11-23, pre-freeze):
            // the full array grows by the five new tools' OA
            // forms net of trims (1,618, the delta this fixture
            // measures between build 63's 57,403 and this tree)
            // — landing at 59,021 measured by this fixture at
            // this freeze over 43 tools; the band moves with it
            // at the same offsets (-624 / +176, width 800).
            // (The band's first build-65 reading, 59,021, was
            // measured against an allOaTools() that ended at
            // rewrite_doc — the four later declarations missing
            // from the latch's full array, a defect this fixture
            // caught at registration and the freeze root-fixed
            // in NovaBrains; the number of record is the
            // completed array's.)
            // BUILD 68 (vc160) FREEZE RE-PIN (2026-11-24,
            // pre-freeze — the finisher step under slot65
            // SO-2's owed trim-band re-pin, parent-ruled):
            // the full array grows by exactly browser_job's
            // OA form and its comma (1,103, the delta this
            // fixture measures between build 67's 65,452 and
            // this tree) — landing at 66,555 measured by this
            // fixture at this freeze over 44 tools; the band
            // moves with it at the same offsets (-624 / +176,
            // width 800). (The Slot 65 lane registered
            // browser_job in ALL_TOOL_NAMES, the dispatch arms
            // and the seat sets but never appended its builder
            // to allOaTools()/allGTools(); battery run 2 of
            // this freeze caught it — the Class-C family,
            // vc108's full-array legs among them — and the
            // freeze root-fixed it in NovaBrains. The band's
            // run-2 pass against the incomplete 43-tool array
            // was spurious; the number of record is the
            // completed array's, and this re-pin is taken from
            // that run's measurement after the full-array
            // legs passed on the corrected array.)
                        // BUILD 73 (vc165) FREEZE RE-PIN (2026-11-25,
            // pre-freeze — the pre-granted Vc108 band re-pin,
            // measured on the merged tree at this freeze):
            // the full array grows by the GitHub full-power
            // OA growth (1,426, the delta this fixture
            // measures between vc129's 66,555 and this tree)
            // — landing at 67,981 measured by this fixture
            // at this freeze over 44 tools; the band moves
            // with it at the same offsets (-624 / +176,
            // width 800).
            // BUILD 101 (vc193) FREEZE RE-PIN (2026-11-29,
            // parent authorization — BLOCKER 2 companion, as
            // the lane packeted it): the full array grows by
            // exactly the two new tools' OA forms + commas
            // (3,433, the delta this fixture measures between
            // build 73's 67,981 and this tree) — landing at
            // 71,414 measured by this fixture at this freeze
            // over 46 tools; the band moves with it at the
            // same offsets (-624 / +176, width 800).
            // BUILD 102 (vc194) FREEZE RE-PIN (2026-11-29,
            // parent grant — RP-A-5): the full array grows by
            // Lane A's five OA forms + commas (3,865, the delta
            // this fixture measures between build 101's 71,414
            // and this tree) — landing at 75,279 measured by
            // this fixture at this freeze over 51 tools; the
            // band moves with it at the same offsets
            // (-624 / +176, width 800).
            // BUILD 103 (vc195) FREEZE RE-PIN (2026-11-29,
            // parent grant — RP-B-5): the full array grows by
            // Lane B's four OA forms + commas (2,785, the delta
            // this fixture measures between build 102's 75,279
            // and this tree) — landing at 78,064 measured by
            // this fixture at this freeze over 55 tools; the
            // band moves with it at the same offsets
            // (-624 / +176, width 800).
            // BUILD 107 (vc199) FREEZE RE-PIN (2026-11-30,
            // parent grant — RP-107-2): the full array grows
            // by exactly Lane F's two OA forms and their
            // commas (2,590, the delta this fixture measures
            // between build 106's 79,894 and this tree) —
            // landing at 82,484 measured by this fixture at
            // this freeze over 58 tools; the band moves with
            // it at the same offsets (-624 / +176, width 800).
            // BUILD 109 (vc201) FREEZE RE-PIN (2026-11-30,
            // parent grant — RP-M-7): the full array grows
            // by exactly the marketing engine's one OA form
            // and its comma (6,338, the delta this fixture
            // measures between build 108's 82,484 and this
            // tree) — landing at 88,822 measured by this
            // fixture at this freeze over 59 tools; the band
            // moves with it at the same offsets
            // (-624 / +176, width 800).
            // vc206 (Section C) FREEZE RE-PIN (2026-11-30,
            // parent grant — RP-206-C7): the full array grows
            // by exactly Section C's eight OA forms and their
            // commas (10,453, the delta this fixture measures
            // between build 109's 88,822 and this tree) —
            // landing at 99,275 measured by this fixture at
            // this freeze over 67 tools; the band moves with
            // it at the same offsets (-624 / +176, width 800).
            // vc209 FREEZE RE-PIN (2026-11-30, RP-209-2): the
            // full array grows by exactly the build_app tool
            // description + its two stamp parameter
            // descriptions naming the hers mode (508, the
            // delta this fixture measures between build 116's
            // 99,275 and this tree) — landing at 99,783
            // measured by this fixture at this freeze over 67
            // tools; the band moves with it at the same
            // offsets (-624 / +176, width 800).
            "trim: the full OA array at 64 tools (90,588 measured: vc211’s 89,472 + the engines tool’s OA form and its comma, 1,116; band at vc129’s exact offsets, moved +1,116 — the valve’s full set is the named budget exception) [vc218 §ENGINE-WIRING]",
            fullLen in 89_964..90_764
        )
        check(
            "trim: protected clauses survive — the batch alarm law and the device_files retrieval steer are verbatim",
            NovaChatDoors.BATCH_DESC.contains("sets a REAL ringing alarm in the phone's Clock app") &&
                NovaPhoneTools.DEVICE_FILES_DESC.contains(
                    "use this instead of listing directory after directory to hunt for something"
                ) &&
                NovaWeb.WEB_FETCH_DESC.contains("12,000") &&
                NovaPhoneTools.DEVICE_FILES_DESC.contains("16 KB") &&
                NovaChatDoors.SHELL_DESC.contains("120 seconds")
        )

        if (failures > 0) {
            println("Vc108ToolLoadingFixture: $failures FAILURES of $checks checks")
            kotlin.system.exitProcess(1)
        }
        println("Vc108ToolLoadingFixture: ALL PASS ($checks checks)")
    }
}
