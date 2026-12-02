package com.nova.agent

import java.io.File
import org.json.JSONObject

/**
 * Vc118StartFixture — host proof for vc118-A Track E:
 * first-run + the ERNIE Level-A start (owner order
 * 2026-11-20, charter parts 3 + 4 as ruled at 05:37 EST;
 * design INSPECTION-AND-DESIGN.md §§1.6, 1.9; Track A
 * §§6.2, 9; Track C §§7.2–7.4; LANE-REGISTER's coordinator
 * ruling — the Level-A ERNIE mechanism is a fifth
 * RouterKind, CHAT; vc110 renames that kind TALK).
 *
 * What is pinned, and why each pin exists:
 *
 *  - F3 START (Track A §10 F3, re-based on the coordinator's
 *    CHAT ruling in place of vc110's not-yet-built TALK) —
 *    vc110 RE-PIN, pre-freeze: vc110 has now built it, and
 *    the kind is renamed TALK in the chartered form; every
 *    CHAT pin below stands at the same strength under the
 *    TALK name, and the kindFor truth table gains the
 *    turn's class (a plain chat turn is TALK class, a work
 *    turn's tool-free opening round is PLANNING again):
 *    fresh settingsDefaults() seeds provider "nova-router"
 *    and NO provider-key backing field (Track A §6.1 — the
 *    seeds are removed; model fields stay); with a fresh
 *    account store loaded, NovaBrains.pick() ==
 *    (nova-router, nova-router); pick()'s fallback literal
 *    agrees with the seed (source pin); barLabels' router
 *    arm reads full "Nova · ERNIE 5.5 Flash (chat)" / short
 *    "ERNIE 5.5 Flash" (source pin — barLabels needs an
 *    Android Context, so the arm's exact strings are pinned
 *    in source and the pick they label is driven live);
 *    routerSeatModel(TALK) is the ERNIE id; routerKindFor's
 *    full truth table (TALK opening round for a talk turn,
 *    PLANNING for a work turn, WORKING escalation on tool
 *    activity, PHONE and VOICE precedence);
 *    toolSeatFor(TALK) == ToolSeat.PLANNING;
 *    routerSeatName(TALK) == "talk seat (ERNIE)";
 *    routerEntries() leads with the ERNIE talk row and its
 *    ids are exactly routerSeatModels() in order (six
 *    seats now — vc110 Amendment 4 re-pin: reasoning seat
 *    added per owner order 2026-11-20 09:43 EST; was
 *    five); rolesText's router arm names the chat
 *    seat first in its seat sentence (source pin).
 *
 *  - F8 first run (Track A §10 F8): DOORS ==
 *    [agentmail, notifications, appearance]; a legacy
 *    stored state carrying a stale "provider" entry still
 *    completes and never surfaces as the current door;
 *    record() refuses the removed door; the source carries
 *    no DOOR_PROVIDER / PROVIDER_SLOTS.
 *    APPEARANCE RE-PIN (2026-11-25, parent sign-off at the
 *    lane's charter; appearance item 6): the walk's chat
 *    surfacing (doorPrompt / WELCOME_TEXT / COMPLETE_TEXT)
 *    is removed entire — the F8 legs that pinned their
 *    contents now pin their ABSENCE and the walk's silence
 *    (no chat-posting path in NovaFirstRun). The state
 *    machine the walk runs on is untouched.
 *
 *  - F-C7 name capture (Track C §9 F-C7, vc118 door-count
 *    re-pin): seedUserName seeds from the registry name,
 *    never overwrites a set userName, and seeds nothing
 *    (without throwing) on an empty/blank registry name;
 *    the greeting is NOT a door (no DOOR_NAME in
 *    NovaFirstRun source, DOORS has no name entry);
 *    the proceedSignedIn wiring is source-pinned in
 *    NovaMainActivity (the seam call + saveNow + the
 *    threaded maybeRun(act, nameSeeded) entry).
 *    APPEARANCE RE-PIN (2026-11-25, as above): the greeting
 *    the name fed moved to the chat face's regular opening
 *    (NovaUserIconLogic.greetingFor over the account name);
 *    nameGreetingText / NAME_ASK_TEXT / the nameAsked
 *    fallback-ask legs now pin their removal.
 *
 * Usage: Vc118StartFixture <tempdir> <treeRoot>
 */
object Vc118StartFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else {
            failures++
            println("FAIL $name")
        }
    }

    private fun src(root: File, rel: String): String {
        val f = File(root, rel)
        return if (f.exists()) f.readText() else ""
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0]); dir.mkdirs()
        val root = File(args.getOrElse(1) { "." })
        val agent = "project/src/com/nova/agent"
        val brainsSrc = src(root, "$agent/NovaBrains.kt")
        val storeSrc = src(root, "$agent/NovaStore.kt")
        val firstRunSrc = src(root, "$agent/NovaFirstRun.kt")
        val mainSrc = src(root, "$agent/NovaMainActivity.kt")

        val ernie = "baidu/ernie-5.5-flash-preview:free"

        // ================= F3 — START defaults =================
        val defaults = NovaStore.settingsDefaults()
        check(
            "vc118 F3: fresh settingsDefaults seeds provider == nova-router (Track A §9.1)",
            defaults.optString("provider", "") == "nova-router"
        )
        check(
            "vc118 F3: routerModel still seeds nova-router, so the fresh pick is (nova-router, nova-router)",
            defaults.optString("routerModel", "") == "nova-router"
        )
        val removedKeySeeds = listOf(
            "googleKey", "orKey", "ablKey", "parasailKey", "bailianKey",
            "customEndpointKey", "openaiKey", "anthropicKey", "novaRouterKey"
        )
        check(
            "vc118 F3: settingsDefaults seeds NONE of the nine removed provider-key backing fields (Track A §6.1)",
            removedKeySeeds.none { defaults.has(it) }
        )
        check(
            // vc130 FREEZE RE-PIN (2026-11-21; fence §6g): the surviving
            // providers' MODEL fields stay seeded; the removed providers'
            // fields (ablModel / openaiModel / anthropicModel) are no longer
            // seeded — they survive only as the migration's read-and-clear list.
            "vc118 F3: the provider MODEL fields stay seeded for the surviving providers only (a pick is still the user's — only key seeds were removed; the removed providers' fields are unseeded, vc130)",
            listOf("googleModel", "orModel").all { defaults.has(it) } &&
                listOf("ablModel", "openaiModel", "anthropicModel").none { defaults.has(it) }
        )
        check(
            "vc118 F3: source — NovaStore seeds the router default and no d.put seed names a removed key field",
            storeSrc.contains("d.put(\"provider\", \"nova-router\")") &&
                removedKeySeeds.none { storeSrc.contains("d.put(\"$it\"") }
        )

        // A fresh account store: pick() over the real defaults.
        NovaStore.initForAccount(dir, "vc118start")
        check(
            "vc118 F3: fresh account store — pick() == (nova-router, nova-router)",
            NovaBrains.pick() == ("nova-router" to "nova-router")
        )
        check(
            "vc118 F3: pick()'s fallback literal agrees with the seed (source pin — the two must never disagree)",
            brainsSrc.contains("s.optString(\"provider\", \"nova-router\")")
        )
        check(
            "vc118 F3: barLabels picks arm — the start face is the Main primary: full \"Nova · MiniMax M3.1 Flash (main)\", short \"MiniMax M3.1 Flash\" (sixpick re-pin (2026-11-21): the start face follows the approved six-pick fill — MiniMax heads Main; was the nova1 Planning & Code face)",
            brainsSrc.contains("\"Nova · \${pickSlotFriendly(primary)} (main)\" to pickSlotFriendly(primary)")
        )

        // ================= F3 — the TALK seat (vc110: was CHAT) =================
        check(
            // ROUTER-DELETION RE-PIN (owner, 2026-11-25): the
            // Hands arm (Astra heads AUTOMATION) is retired
            // with the section; the one section's equivalents
            // stand — Ember heads MAIN and ERNIE stands fifth.
            "vc118 F3: Ember heads the one pick — pickSlot(MAIN, 0) == meta/muse-ember (tab-freeze re-pin (2026-11-22): owner riders 07:42 GLM head superseded 07:45 by Astra head; was ERNIE under the sixpick re-pin (2026-11-21); ERNIE also stands at Main slot 5, GLM heading Main per the 07:46 EST rider; router-deletion re-pin (2026-11-25): the Hands arm retired with the router — the one section's head and fifth slot stand)",
            NovaBrains.pickSlot(NovaBrains.Pick.MAIN, 0) == "meta/muse-ember" &&
                NovaBrains.pickSlot(NovaBrains.Pick.MAIN, 4) == ernie
        )
        check(
            "vc118 F3: the picks display as \"Main\" / \"Image\" (tab-freeze re-pin (2026-11-22): the AUTOMATION section is named Hands wherever the owner sees it — owner, 2026-11-22 05:12 EST; was \"Automation\" under the sixpick re-pin (2026-11-21); router-deletion re-pin (2026-11-25): the Hands name retired with the section; final-shape re-pin (2026-11-27): the Voice name retired with its pick — the standing picks' names stand)",
            NovaBrains.pickDisplayName(NovaBrains.Pick.MAIN) == "Main" &&
                NovaBrains.pickDisplayName(NovaBrains.Pick.IMAGE) == "Image"
        )
        check(
            "vc118 F3: toolSeatFor(TALK) == ToolSeat.PLANNING (the talk round advertises the planning tool set; vc110 re-pin: was CHAT)",
            NovaBrains.toolSeatFor(NovaBrains.CallShape.TALK) == NovaBrains.ToolSeat.PLANNING
        )
        check(
            // FREEZE-FIX RE-PIN C (parent sign-off, 2026-11-22; gate-expectation
            // fence — see FIX-REPORT.md): the sixpick pin below expected the
            // AUTOMATION seat's ERNIE primary. The owner's 07:45 EST order
            // renamed the seat Hands and headed it by Astra
            // (openai/gpt-6.2-astra) — the same head the pickSlot leg above
            // already pins. Production follows the order; the pin missed it.
            "vc118 F3: pickPlan(MAIN, key present) is the Ember primary — the one section's head (meta/muse-ember); with no key it is null (nothing dispatches) (sixpick re-pin (2026-11-21): was nova1Plan(AUTOMATION); freeze-fix re-pin C (2026-11-22): was the ERNIE primary, superseded by the owner's 07:45 EST Hands order; router-deletion re-pin (2026-11-25): the AUTOMATION arm retired with the router — the plan seam reads the one section)",
            NovaBrains.pickPlan(NovaBrains.Pick.MAIN, keyPresent = true) == "meta/muse-ember" &&
                NovaBrains.pickPlan(NovaBrains.Pick.MAIN, keyPresent = false) == null
        )
        // routerKindFor — the full truth table.
        // vc111 chartered fixture update (2026-11-20):
        // routerKindFor gained its 4th input — the turn's
        // latched class (composition contract §4.1). Every
        // row of this truth table passes a latched class,
        // verified row by row against the derivation before
        // this edit: the class decides ONLY the tool-free
        // arm, and TALK's tool-free arm is the shipped talk
        // arm — so TALK reproduces every pinned row exactly
        // (opening round TALK, tool activity WORKING, PHONE
        // and VOICE precedence unchanged). (vc111 freeze,
        // 2026-11-21: the enum as built on this chain is
        // NovaBrains.TurnClass and the road is RouterKind.TALK
        // — vc110's freeze renamed CHAT→TALK; contract §5.3
        // R-1/R-2.)
        check(
            "vc118 F3: kindFor truth table — the opening round of a TALK turn (no voice, no phone batch, no tool activity) is TALK (vc110 re-pin: vc118-A's CHAT opening, now class-scoped)",
            NovaBrains.callShapeFor(voiceConversation = false, hasPhoneBatch = false, hasToolActivity = false, turnClass = NovaBrains.TurnClass.TALK) == NovaBrains.CallShape.TALK
        )
        check(
            "vc118 F3: kindFor truth table — the opening round of a WORK turn is PLANNING (vc110: the work opening the sort restores)",
            NovaBrains.callShapeFor(voiceConversation = false, hasPhoneBatch = false, hasToolActivity = false, turnClass = NovaBrains.TurnClass.WORK) == NovaBrains.CallShape.PLANNING
        )
        check(
            "vc118 F3: kindFor truth table — tool activity escalates the round to WORKING (from either class)",
            NovaBrains.callShapeFor(voiceConversation = false, hasPhoneBatch = false, hasToolActivity = true, turnClass = NovaBrains.TurnClass.TALK) == NovaBrains.CallShape.WORKING &&
                NovaBrains.callShapeFor(voiceConversation = false, hasPhoneBatch = false, hasToolActivity = true, turnClass = NovaBrains.TurnClass.WORK) == NovaBrains.CallShape.WORKING
        )
        check(
            "vc118 F3: kindFor truth table — PHONE precedence: a phone batch is PHONE with and without tool activity",
            NovaBrains.callShapeFor(voiceConversation = false, hasPhoneBatch = true, hasToolActivity = false, turnClass = NovaBrains.TurnClass.TALK) == NovaBrains.CallShape.PHONE &&
                NovaBrains.callShapeFor(voiceConversation = false, hasPhoneBatch = true, hasToolActivity = true, turnClass = NovaBrains.TurnClass.WORK) == NovaBrains.CallShape.PHONE
        )
        check(
            "vc118 F3: kindFor truth table — VOICE precedence over everything (voice + phone batch + tool activity is VOICE)",
            NovaBrains.callShapeFor(voiceConversation = true, hasPhoneBatch = false, hasToolActivity = false, turnClass = NovaBrains.TurnClass.TALK) == NovaBrains.CallShape.VOICE &&
                NovaBrains.callShapeFor(voiceConversation = true, hasPhoneBatch = true, hasToolActivity = true, turnClass = NovaBrains.TurnClass.WORK) == NovaBrains.CallShape.VOICE
        )
        // (vc110 Amendment 4 re-pin: reasoning seat added per owner order 2026-11-20 09:43 EST)
        check(
            // ROUTER-DELETION RE-PIN (owner, 2026-11-25): the
            // Hands arm of this check (AUTOMATION five, Astra
            // head) is retired with the section; the one
            // section's equivalents stand — Main is five with
            // ERNIE fifth and Ember at its head (pickSlot 0).
            "vc118 F3: Main is five with ERNIE fifth (Ember heads it since the owner's router ruling, 2026-11-24 18:09 EST — the pinned facts here are the size and the fifth slot; the head was GLM under the tab-freeze re-pins (2026-11-22): Main floor rider 07:46 EST + Hands floor riders 07:42/07:45 EST; was four/four under the sixpick re-pin (2026-11-21)); the one section's head is Ember (router-deletion re-pin, 2026-11-25: the Hands arm retired with the router)",
            NovaBrains.pickChain(NovaBrains.Pick.MAIN).size == 5 &&
                NovaBrains.pickChain(NovaBrains.Pick.MAIN)[4] == ernie &&
                NovaBrains.pickSlot(NovaBrains.Pick.MAIN, 0) == "meta/muse-ember"
        )
        check(
            // FINAL-SHAPE RE-PIN (owner, 2026-11-27): the
            // distinct-id list is the four standing picks' ids
            // in pick order MAIN, VIDEO, IMAGE, AUDIO — Main's
            // five, Video adds Muse Video + Recraft, Image
            // adds Muse Image, Audio unset adds none; MiMo
            // leaves with the Voice pick.
            "vc118 F3: routerEntries carries the picks' distinct ids, Main first (sixpick re-pin (2026-11-21): was the two chains' entries; router-deletion re-pin (2026-11-25): the standing sections' ids only; final-shape re-pin (2026-11-27): the four standing picks' ids in order)",
            NovaBrains.routerEntries().first().id == "meta/muse-ember" &&
                NovaBrains.routerEntries().first().name.contains("Main") &&
                NovaBrains.routerEntries().map { it.id } ==
                    listOf("meta/muse-ember", "z-ai/glm-5.3-flash", "minimax/minimax-m3.1-flash", "openai/gpt-6-sol", ernie, "meta/muse-video", "recraft/recraft-v4.1-flash-v2:free", "meta/muse-image") &&
                NovaBrains.routerEntries().all { it.provider == "nova-router" }
        )
        check(
            "vc118 F3: rolesText's picks arm names the Main pick first (source pin; sixpick re-pin (2026-11-21): was the nova1 Planning & Code sentence; vc162 Phase 2 re-pin (2026-11-24): Main's line no longer claims code — the Code seat carries it, owner's router ruling; router-deletion re-pin (2026-11-25): the line names the one model for everything, code included; final-shape re-pin (2026-11-27): the line is the new Main line — everything but video, image and audio)",
            brainsSrc.contains("Main (everything but video, image and audio — chat, coding and debugging, driving this phone, her background jobs, research and scheduled work):") &&
                brainsSrc.contains("pickChain(Pick.MAIN)")
        )

        // ================= F8 — first run, three doors =================
        check(
            "vc118 F8: DOORS == [agentmail, notifications, appearance] (Track A §9.3)",
            NovaFirstRun.DOORS == listOf("agentmail", "notifications", "appearance") &&
                NovaFirstRun.DOORS == listOf(NovaFirstRun.DOOR_AGENTMAIL, NovaFirstRun.DOOR_NOTIFICATIONS, NovaFirstRun.DOOR_APPEARANCE)
        )
        // Legacy state: a pre-vc118 store whose firstRunState
        // still carries the removed provider door.
        val legacyState = JSONObject()
            .put("startedAt", 123L).put("chatId", "")
            .put(
                "doors", JSONObject()
                    .put("provider", "pending")
                    .put("agentmail", "done")
                    .put("notifications", "done")
                    .put("appearance", "done")
            )
        val legacy = JSONObject()
            .put("firstRunDone", true)
            .put("firstRunState", legacyState.toString())
        check(
            "vc118 F8: a legacy state with provider:pending still completes — currentDoor/isComplete iterate DOORS only, no migration",
            NovaFirstRun.isComplete(legacy) && NovaFirstRun.currentDoor(legacy) == null
        )
        val legacyOpen = JSONObject()
            .put("firstRunDone", false)
            .put("firstRunState", legacyState.toString())
        check(
            "vc118 F8: the stale provider entry never surfaces as the current door (the walk starts at agentmail's successors)",
            NovaFirstRun.currentDoor(legacyOpen) == null &&
                NovaFirstRun.doorState(legacyOpen, "provider") == NovaFirstRun.PENDING
        )
        val legacyMid = JSONObject()
            .put("firstRunDone", false)
            .put(
                "firstRunState", JSONObject()
                    .put("startedAt", 123L).put("chatId", "")
                    .put(
                        "doors", JSONObject()
                            .put("provider", "pending")
                            .put("agentmail", "pending")
                            .put("notifications", "pending")
                            .put("appearance", "pending")
                    )
                    .toString()
            )
        check(
            "vc118 F8: record() refuses the removed provider door and the walk still completes over the three real doors",
            NovaFirstRun.record(legacyMid, "provider", NovaFirstRun.DONE) == "agentmail" &&
                NovaFirstRun.record(legacyMid, "agentmail", NovaFirstRun.DONE) == "notifications" &&
                NovaFirstRun.record(legacyMid, "notifications", NovaFirstRun.DONE) == "appearance" &&
                NovaFirstRun.record(legacyMid, "appearance", NovaFirstRun.DONE) == null &&
                NovaFirstRun.isComplete(legacyMid)
        )
        check(
            // APPEARANCE RE-PIN (parent sign-off, 2026-11-25; gate-expectation
            // fence — the appearance build's item 6): the first-run walk's
            // CHAT SURFACING is removed entire (owner, 2026-11-24 14:11 EST —
            // "NovaFirstRun's whole deal is in settings"; AppearanceIconFixture
            // item 6). doorPrompt / WELCOME_TEXT / COMPLETE_TEXT no longer
            // exist to pin — what is pinned instead is their ABSENCE plus the
            // walk's silence: NovaFirstRun carries no chat-posting path at
            // all. The state-machine legs above (DOORS / record / currentDoor)
            // stand untouched at full strength — the walk still runs, it
            // just never speaks into a chat. Was: doorPrompt's three numbered
            // doors + the welcome text's contents.
            "vc118 F8: the walk's chat surfacing is GONE — no doorPrompt, no WELCOME_TEXT, no COMPLETE_TEXT, and no chat-posting call anywhere in NovaFirstRun (appearance item 6 re-pin, 2026-11-25)",
            !firstRunSrc.contains("doorPrompt") &&
                !firstRunSrc.contains("WELCOME_TEXT") &&
                !firstRunSrc.contains("COMPLETE_TEXT") &&
                !firstRunSrc.contains("NovaChat.") &&
                !firstRunSrc.contains("postCard(")
        )
        check(
            "vc118 F8: source — NovaFirstRun carries no DOOR_PROVIDER and no PROVIDER_SLOTS",
            !firstRunSrc.contains("DOOR_PROVIDER") && !firstRunSrc.contains("PROVIDER_SLOTS")
        )

        // ================= F-C7 — name capture =================
        val seed1 = JSONObject().put("userName", "")
        check(
            "vc118 F-C7: seeding — an empty userName takes the registry name and reports the seed",
            NovaFirstRun.seedUserName(seed1, "Sam Example") && seed1.optString("userName", "") == "Sam Example"
        )
        val seed2 = JSONObject().put("userName", "Sam")
        check(
            "vc118 F-C7: seeding — a set userName is NEVER overwritten by the registry name",
            !NovaFirstRun.seedUserName(seed2, "Samuel Example") && seed2.optString("userName", "") == "Sam"
        )
        val seed3 = JSONObject().put("userName", "")
        check(
            "vc118 F-C7: seeding — an empty or blank registry name seeds nothing and does not throw",
            !NovaFirstRun.seedUserName(seed3, "") && !NovaFirstRun.seedUserName(seed3, "   ") &&
                seed3.optString("userName", "") == ""
        )
        val seed4 = JSONObject()
        check(
            "vc118 F-C7: seeding — a settings object with no userName key at all still seeds",
            NovaFirstRun.seedUserName(seed4, "Jo Example") && seed4.optString("userName", "") == "Jo Example"
        )
        check(
            // APPEARANCE RE-PIN (parent sign-off, 2026-11-25; appearance
            // item 6): the name GREETING moved from the walk's chat post to
            // the chat face's regular opening — NovaUserIconLogic.greetingFor
            // composes "What can I help with, <account name>?" and
            // NovaMainActivity's opening banner shows it (the account's own
            // name field, never the seeded settings copy — AppearanceIconFixture
            // item 6 pins the seam end to end). nameGreetingText /
            // NAME_ASK_TEXT / the nameAsked fallback-ask machinery are
            // REMOVED with the surfacing; the seeding legs above stand.
            "vc118 F-C7: the greeting lives at the chat face now — greetingFor names the account, and the walk's greeting/ask members are gone (appearance item 6 re-pin, 2026-11-25)",
            NovaUserIconLogic.greetingFor("Sam Example") == "What can I help with, Sam Example?" &&
                NovaUserIconLogic.greetingFor("") == "What can I help with?" &&
                mainSrc.contains("NovaUserIconLogic.greetingFor(") &&
                !firstRunSrc.contains("nameGreetingText") &&
                !firstRunSrc.contains("NAME_ASK_TEXT") &&
                !firstRunSrc.contains("nameAsked") &&
                !firstRunSrc.contains("markNameAsked")
        )
        check(
            "vc118 F-C7: the greeting is not a door — no DOOR_NAME exists and DOORS carries no name entry",
            !firstRunSrc.contains("DOOR_NAME") && NovaFirstRun.DOORS.none { it.contains("name") }
        )
        check(
            "vc118 F-C7: wiring (source pin) — proceedSignedIn calls the seam with the session account's registry name, saves when it seeds, and threads the fact into maybeRun",
            mainSrc.contains("NovaFirstRun.seedUserName(") &&
                mainSrc.contains("NovaAccounts.sessionAccount()?.optString(\"name\", \"\")") &&
                mainSrc.contains("if (nameSeeded) NovaStore.saveNow()") &&
                mainSrc.contains("NovaFirstRun.maybeRun(this, nameSeeded)")
        )

        if (failures > 0) {
            println("VC118-START: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC118-START: ALL PASS")
    }
}
