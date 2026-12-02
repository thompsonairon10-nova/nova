package com.nova.agent

import java.io.File

/**
 * vc88 AgentMail fixture — CHANGE 3 and its owner amendments
 * (2026-11-18 13:35–13:43 EST), pinned against the real
 * seams and source shapes.
 *
 * The shape of record: ONE connection state
 * (NovaSettingsEmail.doorState — CONNECTED / KEY_SAVED /
 * NOT_CONNECTED, fail-closed off the vault key + the
 * recorded live verify), THREE surfaces:
 *  - the CHAT SETUP CARD (NovaAgentMailDoor/NovaAgentMailCard)
 *    — where setup happens: "if they need to set it up nova
 *    drives and set it up in her chat with the cards";
 *  - Settings › Email — an ACTIVE SWITCH on the page itself
 *    ("Inside the settings tab for agentmail"): live state +
 *    Connect/Disconnect buttons on the page;
 *  - the Connectors door — reads the same state.
 *
 * Sign-up precision (amendment 2 + its precision): sign-up
 * is a FIRST-SETUP event — "on the first time": the first
 * time the service is set up, if no account exists she
 * takes the sign-up path; from then on the card is
 * connect/sign-in only. His phone's account exists
 * (airon-718@agentmail.to), so his card takes sign-in.
 *
 * Hygiene pins: the card's key field is a masked password
 * field; the card never reads a key back (no plainKey) and
 * never journals (no NovaJournal); the key lands only
 * through NovaSettingsEmail.connectWithKey →
 * NovaVault.storeKey, and the only confirm surface is the
 * masked ••••last4 line.
 *
 * Usage: Vc88AgentMailFixture <tempdir> <lane-root>
 */
object Vc88AgentMailFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        fun src(rel: String) = File(tree, rel).readText()

        // ---------- the one state ----------
        check(
            "vc88 door: no key and no verify reads NOT_CONNECTED (the Connect state)",
            NovaSettingsEmail.doorState(keySaved = false, verified = false) == "NOT_CONNECTED"
        )
        check(
            "vc88 door: a saved-but-unverified key reads KEY_SAVED — never shown as Connected",
            NovaSettingsEmail.doorState(keySaved = true, verified = false) == "KEY_SAVED"
        )
        check(
            "vc88 door: key + recorded live verify reads CONNECTED",
            NovaSettingsEmail.doorState(keySaved = true, verified = true) == "CONNECTED"
        )
        check(
            "vc88 door: the state is fail-closed — a verify record with NO key saved reads NOT_CONNECTED, never Connected",
            NovaSettingsEmail.doorState(keySaved = false, verified = true) == "NOT_CONNECTED"
        )

        // ---------- first setup / path choice ----------
        check(
            "vc88 setup: first setup is exactly no-key AND setup-never-done",
            NovaAgentMailDoor.isFirstSetup(keySaved = false, setupDone = false) &&
                !NovaAgentMailDoor.isFirstSetup(keySaved = true, setupDone = false) &&
                !NovaAgentMailDoor.isFirstSetup(keySaved = false, setupDone = true) &&
                !NovaAgentMailDoor.isFirstSetup(keySaved = true, setupDone = true)
        )
        check(
            "vc88 setup: sign-up is a FIRST-SETUP event only — first setup with no account takes SIGNUP; every other case takes SIGNIN (his phone: account exists, sign-in)",
            NovaAgentMailDoor.pathFor(firstSetup = true, hasAccount = false) == "SIGNUP" &&
                NovaAgentMailDoor.pathFor(firstSetup = true, hasAccount = true) == "SIGNIN" &&
                NovaAgentMailDoor.pathFor(firstSetup = false, hasAccount = false) == "SIGNIN" &&
                NovaAgentMailDoor.pathFor(firstSetup = false, hasAccount = true) == "SIGNIN"
        )

        // ---------- the card's step rows, both paths ----------
        // (Pinned to the shipped stepRows table: phases are
        // idle|path|key|signup|connecting|connected|failed,
        // states done|live|fail|todo.)
        val pathAsk = NovaAgentMailDoor.stepRows("", "path", "", keySaved = false)
        check(
            "vc88 card (first setup, path undecided): one live row — the account check itself",
            pathAsk.size == 1 && pathAsk[0].second == "live"
        )
        val signinAsk = NovaAgentMailDoor.stepRows("SIGNIN", "key", "", keySaved = false)
        check(
            "vc88 card (sign-in): the account-check row NAMES the path taken and is done; the key row is live; verify waits",
            signinAsk.size == 3 &&
                signinAsk[0].second == "done" && signinAsk[0].first.contains("sign-in path") &&
                signinAsk[1].second == "live" && signinAsk[2].second == "todo"
        )
        val signupOpening = NovaAgentMailDoor.stepRows("SIGNUP", "signup", "", keySaved = false)
        check(
            "vc88 card (sign-up, first setup): the path row names sign-up, and the live step is creating the account on AgentMail's own page (the step only the service can take)",
            signupOpening.size == 4 &&
                signupOpening[0].first.contains("sign-up path (first setup)") &&
                signupOpening[1].first == "Create the account on AgentMail's page" && signupOpening[1].second == "live"
        )
        val verifying = NovaAgentMailDoor.stepRows("SIGNIN", "connecting", "", keySaved = true)
        check(
            "vc88 card: with the key in her store the key row is done and the verify row is live",
            verifying[1].second == "done" && verifying[2].second == "live"
        )
        val connected = NovaAgentMailDoor.stepRows("SIGNIN", "connected", "airon-718@agentmail.to", keySaved = true)
        check(
            "vc88 card: the connected state names the verified inbox and every row is done",
            connected.size == 4 && connected.all { it.second == "done" } &&
                connected[3].first == "Connected — airon-718@agentmail.to"
        )
        val connectedSignup = NovaAgentMailDoor.stepRows("SIGNUP", "connected", "airon-718@agentmail.to", keySaved = true)
        check(
            "vc88 card (sign-up path): the connected state reads the same — account-created row done, inbox named",
            connectedSignup.size == 5 && connectedSignup.all { it.second == "done" } &&
                connectedSignup[1].first == "Create the account on AgentMail's page" &&
                connectedSignup[4].first == "Connected — airon-718@agentmail.to"
        )
        val failed = NovaAgentMailDoor.stepRows("SIGNIN", "failed", "", keySaved = true)
        check(
            "vc88 card: a failed verify marks the verify row fail and NO row claims Connected — never a fake Connected state",
            failed[2].second == "fail" && failed.none { it.first.startsWith("Connected") }
        )

        // ---------- source shapes: three surfaces, one state ----------
        val card = src("project/src/com/nova/agent/NovaAgentMailCard.kt")
        val email = src("project/src/com/nova/agent/NovaSettingsEmail.kt")
        val settings = src("project/src/com/nova/agent/NovaConnectors.kt")
        val doors = src("project/src/com/nova/agent/NovaChatDoors.kt")
        val main = src("project/src/com/nova/agent/NovaMainActivity.kt")
        val firstRun = src("project/src/com/nova/agent/NovaFirstRun.kt")
        check(
            "vc88 surfaces: card, Settings page and Connectors door all read the ONE state truth — vc88 verify re-pin (gate-expectation correction, pre-freeze, Change 3, owner orders 2026-11-18 13:35–13:43 EST): the Settings page defines doorState() and the Connectors door calls it; the card composes the SAME state from the seam's own inputs (isConnected/keySaved — doorState() is doorState(keySaved(), isConnected())), never a second state",
            card.contains("NovaSettingsEmail.isConnected()") && card.contains("NovaSettingsEmail.keySaved()") &&
                email.contains("fun doorState()") &&
                settings.contains("NovaSettingsEmail.doorState()")
        )
        check(
            "vc88 surfaces: the Settings Email page is an ACTIVE SWITCH — its Connect button fires the chat setup card and returns to chat; Disconnect lives on the page",
            email.contains("NovaAgentMailDoor.postCard()") && email.contains("act.show(\"chat\")") &&
                email.contains("fun disconnect()")
        )
        check(
            // APPEARANCE RE-PIN (parent sign-off, 2026-11-25; appearance
            // item 6): first run no longer fires the card into a chat — the
            // walk's whole chat surfacing is removed (owner, 2026-11-24:
            // "NovaFirstRun's whole deal is in settings"). The card's roads
            // that stand are pinned at full strength in the legs around this
            // one (the Settings page's Connect button fires it; asking in
            // chat routes to it); the walk keeps the agentmail DOOR in its
            // state machine and posts nothing. Was: firstRun.contains(
            // postCard) — the removed surfacing.
            "vc88 surfaces: asking in chat routes to the setup card; first run keeps the agentmail door but fires NOTHING into chat (appearance item 6 re-pin, 2026-11-25)",
            doors.contains("NovaAgentMailDoor.postCard()") && !firstRun.contains("NovaAgentMailDoor.postCard()") &&
                firstRun.contains("DOOR_AGENTMAIL")
        )
        check(
            "vc88 surfaces: the card rides her messages — messageView renders the agentMailCard rider in BOTH the note and the nova branch",
            main.split("\"agentMailCard\"").size - 1 >= 2 && main.contains("NovaAgentMailCard.cardView")
        )
        check(
            "vc88 connect: the card drives the REAL door — connect goes through connectWithKey → NovaVault.storeKey, and the sign-up step opens AgentMail's own page",
            card.contains("NovaSettingsEmail.connectWithKey") &&
                email.contains("NovaVault.storeKey(SLOT") &&
                card.contains("https://agentmail.to")
        )
        check(
            "vc88 hygiene: the key field is masked, the card never reads a key back and never journals, and the only confirm is the masked ••••last4 line",
            card.contains("TYPE_TEXT_VARIATION_PASSWORD") &&
                !card.contains("plainKey") && !card.contains("NovaJournal") &&
                card.contains("••••")
        )

        if (failures > 0) {
            println("VC88-AGENTMAIL: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC88-AGENTMAIL: ALL PASS")
    }
}
