package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * Vc80SettingsFixture — the vc80 (Settings & Setup) gate.
 *
 * Successor to Vc73SettingsOutFixture (retired pre-freeze with
 * the owner's vc80 order: Settings was deleted by vc73
 * Amendment 13 and is restored in full by vc80 — the OUT pins
 * are superseded, not satisfied). This fixture pins the
 * RESTORED truth:
 *  - the Settings shell: index of categories, each its own
 *    page, routes live, Settings a non-root screen;
 *  - the seven pages present with their machinery (Gate modes
 *    via NovaGate.setMode only; the three named Wallet doors;
 *    the vault slots + store seeds the doors stand on);
 *  - the first-run setup machine (pure core, driven here);
 *  - the AgentMail verify parser (never fake-connected);
 *  - the vc80 notification truth table (whole-app rule; the
 *    5-arg vc60 table unchanged);
 *  - the pasted-secrets law: an ordinary paste BURNS and a
 *    secure tab rises; entry through a capture is not a paste.
 *
 * Host fixture: args[0] = temp dir, args[1] = tree path.
 */
object Vc80SettingsFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else {
            println("FAIL $name")
            failures++
        }
    }

    private fun src(tree: String, rel: String): String {
        val f = File(tree, rel)
        return if (f.exists()) f.readText() else ""
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0]); dir.mkdirs()
        val tree = args[1]
        val agent = "project/src/com/nova/agent"

        // ---------- Settings shell census ----------
        val settings = src(tree, "$agent/NovaSettings.kt")
        val act = src(tree, "$agent/NovaMainActivity.kt")
        val screens = src(tree, "$agent/NovaScreens.kt")
        check("shell.file-exists", settings.isNotEmpty())
        check("shell.object-shape", settings.contains("object NovaSettings") && settings.contains("fun index(") && settings.contains("fun page(") && settings.contains("fun pageTitle("))
        check("shell.routes-live", act.contains("\"settings\" ->") && act.contains("NovaSettings.index(") && act.contains("\"setpage\" ->") && act.contains("NovaSettings.page("))
        // vc88 gate-expectation correction, pre-freeze (owner order 2026-11-18 14:38 EST, Change 13): the "Set as default assistant" category joins the index — the order is now the 8-key list ending "email", "assistant".
        // vc88 gate-expectation correction, pre-freeze (owner order 2026-11-18 15:52 EST, Change 29): the "Voice and Avatar" category is restored (deleted in vc73, not restored by vc80) as the index's last entry, carrying the speaking-speed control — the order is now the 9-key list ending "assistant", "voice".
        // vc90 gate-expectation correction, pre-freeze (owner orders 2026-11-18 20:51 + 20:53 EST, Changes 5 + 6): the "Memory" and "Rollback" categories join the Settings index as its last two entries — the audit found NO Settings page over the memories[] store and NO Rollback page in the vc89 tree (both pages were deleted in vc73 Amendment 13; the store machinery shipped on). The Memory page (NovaSettingsMemory) delegates to the one shipped renderer (NovaSettings2.renderMemories — no duplicate); the Rollback page (NovaSettingsRollback) renders over NovaStore's shipped snapshot API. The order is now the 11-key list ending "voice", "memory", "rollback".
        // vc92 gate-expectation correction, pre-freeze (owner "fix everything" 2026-11-19 00:27 EST, Lane H P-17): the ten remaining categories of the owner's 2026-11-16 Settings spec join the index, each with a real NovaSettingsMore page — the order is now the 21-key list ending "connectors".."logout". The 11-key pin is superseded, not satisfied.
        // vc102 gate-expectation correction, pre-freeze (owner order 2026-11-19 15:58 EST — the Tailscale connection): the "link" category (her Connection page, NovaSettingsLink) joins the index immediately after "devices", mirroring the exact position lane W2 lands in NovaSettings.CATEGORIES — the order is now the 22-key list with "link" between "devices" and "datacontrols". The 21-key pin is superseded, not satisfied.
        // vc179 (build 87) gate-expectation correction, pre-freeze (owner design 2026-11-27 07:43 EST — the blockers get their OWN tab): the "blockers" category (his wall mechanics, NovaWallMechanics) joins the Settings index immediately after "permissions" — the order is now the 23-key list with "blockers" between "permissions" and "wallet". The 22-key pin is superseded, not satisfied.
        // BUILD 94 RE-PIN (vc186 freeze, 2026-11-28; RP-94S-1 +
        // RP-94-1 composed): the settings-tabs lane takes the
        // "email", "memory" and "rollback" rows out and puts
        // "logs" in after "voice" (23 -> 21), and the
        // voices-pickers lane puts "voices" immediately after
        // "voice" (21 -> 22). The composed order of record:
        check("shell.categories-order", NovaSettings.CATEGORIES.map { it.key } == listOf("permissions", "blockers", "wallet", "credentials", "notifications", "appearance", "keys", "assistant", "voice", "voices", "logs", "connectors", "devices", "link", "datacontrols", "report", "help", "legal", "account", "homescreen", "applock", "logout"))
        // vc118-A gate-expectation correction, pre-freeze (Track P; charter amendment 2026-11-20 02:57 EST + design §1.6/§6.2): the "keys" category is renamed "Provider & model" — the internal key stays "keys", the API-keys page is deleted entire, and the picker page stands in its real estate. The pin's claim (the keys category titles to its own page) stands under the new name.
        check("shell.pageTitle-keys", NovaSettings.pageTitle("keys") == "Providers API") // FINAL-FORM RE-PIN (2026-11-22, tab build freeze): the surface is renamed "Providers API" (owner, 05:24 EST) — was "Provider & model"
        check("shell.pageTitle-alias", NovaSettings.pageTitle("approvals") == "Permissions")
        check("shell.pageTitle-unknown", NovaSettings.pageTitle("nonsense") == "Settings")
        check("shell.dispatch-wallet", settings.split("NovaSettingsWallet.walletPage(").size - 1 == 1 && settings.split("NovaSettingsWallet.credentialsPage(").size - 1 == 1)
        // BUILD 94 RE-PIN (vc186 freeze, 2026-11-28; RP-94S-2):
        // AgentMail's page moves to the Connectors tab — the
        // NovaSettingsEmail.emailPage( call now lives in
        // NovaSettingsMore.connectorsPage, and this dispatcher's
        // sibling for it is the connectorsPage route (the
        // "email" route lands there too). The leg's claim (the
        // dispatcher's page siblings stand) is unchanged.
        check("shell.dispatch-siblings", settings.contains("NovaSettingsLook.appearancePage(") && settings.contains("NovaSettingsMore.connectorsPage(") && settings.contains("NovaSettingsPicker.pickerPage("))
        check("shell.perms-via-gate-only", settings.contains("NovaGate.setMode(") && !settings.contains("put(\"approvals\""))
        check("shell.notif-rule-sentence", settings.contains("show only when you are NOT in the app"))
        check("shell.menu-row", act.contains("menuRow(\"ic_step_wrench\", \"⚙\", \"Settings\")"))
        check("shell.panel-gear-door", screens.contains("panelCircleButton(act, \"ic_step_wrench\")"))
        // RE-PIN (owner rider 1, 2026-11-21 17:27 EST,
        // unified-loop build): the avatar call site in
        // NovaScreens was her identity pane's — DELETED
        // with her page; the pin inverts to its absence.
        // (NovaSettingsLook's own avatar site stands in its
        // own file, untouched.)
        check("shell.avatar-call-site (rider-1 removal form): no her-page avatar call site stands in NovaScreens", !screens.contains("novaLogoMark(act, NovaSettingsLook.avatarDp())"))
        // vc92 gate correction, pre-freeze (2026-11-19, Lane E + audit inspection §3):
        // the activity's NovaTheme.tabGlow() call site lived in renderTabs(), which
        // Lane E deleted at the root (its tabBar was never assigned, so it always
        // no-opped). ThemeFixture N1b (vc92 form) already pins the surviving truth —
        // the activity calls no tabGlow directly and the glow lives in the panel via
        // NovaUi.tabGlowHalo — so this pin is re-pointed to that same truth.
        // vc205 (RP-113-6 pre-freeze re-pin, 2026-11-30): the
        // panel row that wore the halo is DELETED with the TABS
        // section (owner order), so no NovaUi.tabGlowHalo call
        // site stands anywhere in the face; the token + primitive
        // stand DEFINED (NovaTheme.tabGlow / NovaUi.tabGlowHalo),
        // uncalled. The leg re-pins to that truth; the activity
        // half stands verbatim.
        check("shell.glow-wired (vc205 form): no tabGlowHalo call site stands in the panel (the TABS rows are deleted); the activity calls no tabGlow directly", !act.contains("NovaTheme.tabGlow()") && !screens.contains("NovaUi.tabGlowHalo("))
        check("shell.firstrun-hook", act.contains("NovaFirstRun.maybeRun(this, nameSeeded)"))
        check("shell.notify-writers", act.contains("NovaNotify.onAppForegrounded()") && act.contains("NovaNotify.onAppBackgrounded()"))

        // ---------- Pages census ----------
        val wallet = src(tree, "$agent/NovaSettingsWallet.kt")
        // vc92 gate-expectation correction, pre-freeze (owner "fix everything" 2026-11-19, Lane H P-18): the wallet gains the fourth door, PayPal — the pin now names all four doors.
        check("wallet.three-named-doors", wallet.contains("\"Stripe\"") && wallet.contains("\"Link\"") && wallet.contains("\"Shop Pay\"") && wallet.contains("\"PayPal\"") && wallet.contains("fun walletPage("))
        check("wallet.credentials-machinery", wallet.contains("fun credentialsPage(") && wallet.contains("encryptValue") && wallet.contains("decryptValue"))
        val look = src(tree, "$agent/NovaSettingsLook.kt")
        check("look.page", look.contains("fun appearancePage(") && look.contains("fun avatarDp()") && look.contains("optInt(\"avatarSize\", 44)"))
        check("look.three-way-dark-white-system", look.contains("setTheme(\"light\"") && look.contains("setTheme(\"dark\"") && look.contains("setTheme(\"system\"")) // vc88 Change 9 re-pin (gate-expectation correction, pre-freeze, owner order 2026-11-18 14:09 + 14:16 EST): the Appearance page offers the three-way pick of record — Dark / White / System (the System leg is restored); the vc87 light/dark-only pin is superseded
        // vc118-A gate-expectation correction, pre-freeze (Track P; charter amendment 2026-11-20 02:57 EST): the API-keys page (NovaSettingsKeys) is DELETED entire — every provider-key door/field with it — and NovaSettingsPicker stands in its place: a pick surface only, carrying NO key-entry machinery (no beginKeyCapture, no storeKey). The old pin asserted the key doors' presence; the chartered truth is their absence, pinned here in the same seat.
        val keys = src(tree, "$agent/NovaSettingsKeys.kt")
        val picker = src(tree, "$agent/NovaSettingsPicker.kt")
        check("keys.page (vc118 form: the keys page is deleted; the picker page stands in its place with no key-entry surface)", keys.isEmpty() && picker.contains("fun pickerPage(") && picker.contains("OpenAI") && picker.contains("Anthropic") && !picker.contains("beginKeyCapture") && !picker.contains("NovaVault.storeKey"))
        val email = src(tree, "$agent/NovaSettingsEmail.kt")
        check("email.door-only", email.contains("fun emailPage(") && email.contains("api.agentmail.to/v0/inboxes") && email.contains("NovaVault.storeKey(SLOT") && email.contains("const val SLOT = \"agentmail\"")) // vc87 union re-pin: the token IS stored in the secure vault — via NovaVault.storeKey(SLOT) with SLOT = "agentmail"; the storeKey("agentmail") literal never existed in this file
        val connectors = src(tree, "$agent/NovaConnectors.kt")
        check("email.tile-registered", connectors.contains("\"agentmail\""))
        val brains = src(tree, "$agent/NovaBrains.kt")
        // vc130 FREEZE RE-PIN (2026-11-21; fence §6g — the endpoint census follows the
        // provider world): both direct-provider endpoints are GONE from NovaBrains —
        // OpenAI and Anthropic were removed as providers (router law amendment) and
        // every leg rides the one OpenRouter door. The leg census now pins that door
        // and the two removals.
        check("brains.new-legs", brains.contains("https://openrouter.ai/api/v1/chat/completions") && !brains.contains("api.openai.com/v1/chat/completions") && !brains.contains("api.anthropic.com/v1/messages"))
        val work = src(tree, "$agent/NovaWorkService.java")
        check("workservice.widened", work.contains("getAppForeground()"))

        // ---------- Vault slots + store seeds census ----------
        val vault = src(tree, "$agent/NovaVault.kt")
        check("vault.vc80-slots",
            // vc118-A re-pin, pre-freeze (owner order 2026-11-20 — baked keys; Track A §6.1): the provider
            // slots (openai/anthropic/google/openrouter/abliteration/parasail/bailian/custom-endpoint/
            // nova-router) are REMOVED from KEY_SLOTS — their keys are built in. The kept service slots
            // stand exactly: agentmail, stripe, link, shoppay, paypal, pc-link.
            vault.contains("\"agentmail\" to \"agentMailKey\"") && vault.contains("\"stripe\" to \"stripeKey\"") &&
                vault.contains("\"link\" to \"linkKey\"") && vault.contains("\"shoppay\" to \"shopPayKey\"") &&
                vault.contains("\"paypal\" to \"payPalKey\"") && vault.contains("\"pc-link\" to \"pcLinkSecret\"") &&
                !vault.contains("\"openai\" to") && !vault.contains("\"anthropic\" to") &&
                !vault.contains("\"google\" to") && !vault.contains("\"nova-router\" to"))
        val store = src(tree, "$agent/NovaStore.kt")
        check("store.vc80-seeds",
            // vc130 FREEZE RE-PIN (2026-11-21; fence §6g): the openaiModel/anthropicModel
            // seed pins are retired with their providers — the seeds are no longer
            // planted (the keys survive only as the migration's read-and-clear list).
            // The four standing seeds keep their pins.
            store.contains("\"theme\", \"dark\"") && store.contains("\"avatarSize\", 44") &&
                store.contains("\"firstRunDone\", false") && store.contains("\"agentmailVerified\", false") &&
                !store.contains("\"openaiModel\", \"gpt-4o\"") && !store.contains("\"anthropicModel\", \"claude-sonnet-4-20250514\""))

        // ---------- Store behaviour on a fresh account ----------
        val accounts = File(dir, "accounts"); accounts.mkdirs()
        NovaStore.initForAccount(accounts, "vc80acct")
        check("store.fresh-theme-dark", NovaStore.settings().optString("theme", "") == "dark")
        check("store.fresh-avatar-44", NovaStore.settings().optInt("avatarSize", 0) == 44)
        check("store.fresh-firstrun-open", !NovaStore.settings().optBoolean("firstRunDone", true))

        // ---------- First-run machine (pure core) ----------
        // vc118-A gate-expectation correction, pre-freeze (owner order 2026-11-20 — baked keys; design §1.6 + Track A §9.3): the provider door is REMOVED from NovaFirstRun.DOORS — her brain is built in, so there is no key errand to walk. The walk is now three doors and starts at agentmail; the pins below are re-based on that order (the same machine, the same one-shot/terminal discipline — only the door set changed). The legacy-state behaviour (a stale "provider" entry still completes) is pinned by Vc118StartFixture F8.
        val s = JSONObject()
        check("firstrun.fresh-current", NovaFirstRun.currentDoor(s) == "agentmail" && !NovaFirstRun.isComplete(s))
        check("firstrun.begin-presents", NovaFirstRun.begin(s, 1000L) == "agentmail" && NovaFirstRun.doorState(s, "agentmail") == NovaFirstRun.PRESENTED)
        check("firstrun.begin-one-shot", NovaFirstRun.begin(s, 2000L) == "agentmail" && NovaFirstRun.doorState(s, "agentmail") == NovaFirstRun.PRESENTED)
        check("firstrun.skip-advances", NovaFirstRun.record(s, "agentmail", NovaFirstRun.SKIPPED) == "notifications" && NovaFirstRun.doorState(s, "agentmail") == NovaFirstRun.SKIPPED)
        val resumed = JSONObject(s.toString())
        check("firstrun.resume-after-death", NovaFirstRun.currentDoor(resumed) == "notifications" && NovaFirstRun.doorState(resumed, "agentmail") == NovaFirstRun.SKIPPED)
        check("firstrun.terminal-not-rewritten", NovaFirstRun.record(s, "agentmail", NovaFirstRun.DONE) == "notifications" && NovaFirstRun.doorState(s, "agentmail") == NovaFirstRun.SKIPPED)
        NovaFirstRun.record(s, "notifications", NovaFirstRun.SKIPPED)
        check("firstrun.completes", NovaFirstRun.record(s, "appearance", NovaFirstRun.DONE) == null && s.optBoolean("firstRunDone", false) && NovaFirstRun.isComplete(s))
        val s3 = JSONObject()
        check("firstrun.unknown-refused", NovaFirstRun.record(s3, "bogus", NovaFirstRun.DONE) == "agentmail" && NovaFirstRun.currentDoor(s3) == "agentmail")

        // ---------- AgentMail verify parser ----------
        val okRes = NovaSettingsEmail.parseVerifyResponse(200, "{\"inboxes\":[{\"address\":\"fixture@agentmail.to\"}]}")
        check("agentmail.ok-names-inbox", okRes.ok && okRes.address == "fixture@agentmail.to")
        val unRes = NovaSettingsEmail.parseVerifyResponse(401, "{}")
        check("agentmail.401-honest", !unRes.ok && unRes.reason.contains("401"))
        check("agentmail.empty-not-connected", !NovaSettingsEmail.parseVerifyResponse(200, "{\"inboxes\":[]}").ok)
        check("agentmail.garbage-not-connected", !NovaSettingsEmail.parseVerifyResponse(200, "not json").ok)

        // ---------- Notification truth table (vc80) ----------
        check("notify.app-foreground-suppresses", !NovaNotify.shouldPost(true, true, null, "c1", false, true) && NovaNotify.suppressionReason(true, true, null, "c1", false, true) == "app-foreground")
        check("notify.other-chat-in-app-suppresses", !NovaNotify.shouldPost(true, true, "c2", "c1", false, true))
        check("notify.background-posts", NovaNotify.shouldPost(true, true, null, "c1", false, false))
        check("notify.precedence-off-first", NovaNotify.suppressionReason(false, true, null, "c1", false, true) == "notifications-off")
        check("notify.precedence-blank-before-app", NovaNotify.suppressionReason(true, true, null, "c1", true, true) == "blank-reply")
        check("notify.five-arg-table-unchanged", !NovaNotify.shouldPost(true, true, "c1", "c1", false) && NovaNotify.suppressionReason(true, true, "c2", "c1", false) == null)

        // ---------- Pasted-secrets law: burn + secure tab ----------
        val orKey = "sk-or-abcdefgh12345678"
        val burn1 = NovaChatDoors.intake(orKey)
        check("burn.routable-handled", burn1.handled && burn1.notes.any { it.contains("BURNED") })
        check("burn.routable-no-buffer", !NovaChatDoors.intakeHasPending())
        check("burn.routable-tab-up", NovaChatDoors.secureTabHasPending() && NovaChatDoors.secureTab()?.slot == "" && NovaChatDoors.secureTab()?.fromBurn == true && NovaChatDoors.secureTab()?.providerBurn == true)
        check("burn.routable-redacted-only", !burn1.textToStore.contains(orKey) && burn1.notes.none { it.contains("Saved to the secure credentials store") })
        val entry = NovaChatDoors.intake("sk-or-xyzxyzxyzxyzxyzxyz")
        check("burn.entry-is-not-a-paste", entry.notes.any { it.contains("built in") } && entry.notes.none { it.contains("BURNED") } && !NovaChatDoors.keyCaptureHasPending())
        val slack = "xoxb-123456789012-abcdefghijkl"
        val burn2 = NovaChatDoors.intake(slack)
        check("burn.unroutable-burns", burn2.handled && burn2.notes.any { it.contains("BURNED") } && NovaChatDoors.secureTab()?.slot == "" && NovaChatDoors.secureTab()?.fromBurn == true)
        NovaChatDoors.secureTabSave("")
        check("tab.save-empty-keeps-tab", NovaChatDoors.secureTabHasPending())
        NovaChatDoors.secureTabDismiss()
        val burn3 = NovaChatDoors.intake(slack)
        check("tab.dismiss-then-reburns", !NovaChatDoors.secureTabHasPending() || burn3.notes.any { it.contains("BURNED") })
        NovaChatDoors.secureTabDismiss()
        NovaChatDoors.beginKeyCapture("stripe")
        check("key.wallet-arg-maps", NovaChatDoors.secureTab()?.slot == "stripe" && NovaChatDoors.secureTab()?.fromBurn == false)
        NovaChatDoors.intake("cancel")
        check("key.cancel-drops", !NovaChatDoors.keyCaptureHasPending())
        NovaChatDoors.beginKeyCapture("openai")
        check("key.openai-arg-maps", NovaChatDoors.secureTab()?.slot == "" && NovaChatDoors.secureTabHasPending())
        NovaChatDoors.intake("cancel")
        NovaChatDoors.beginKeyCapture("openrouter")
        check("key.capture-tab-up", NovaChatDoors.secureTabHasPending() && NovaChatDoors.secureTab()?.fromBurn == false)
        NovaChatDoors.intake("cancel")

        if (failures == 0) println("VC80 SETTINGS FIXTURE: ALL PASS") else println("VC80 SETTINGS FIXTURE: $failures FAILURES")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
