package com.nova.agent

import java.io.File

/**
 * vc88 Change 13 fixture — owner order 2026-11-18 14:38 EST:
 * "Set as default assistant".
 *
 * The service half has shipped since v11.6 (manifest pins
 * below); the defect was the missing NATIVE Settings entry —
 * the only requestAssistantRole caller was the legacy JS
 * bridge, dead in the native face. Pins:
 *  - the Settings index carries the "assistant" category
 *    ("Set as default assistant"), pageTitle and the page()
 *    dispatch branch route to it;
 *  - the pure seams' tables: assistantState (sdk 28 ->
 *    unsupported regardless; 29+ held/available/unsupported)
 *    and assistantTapRoute (available -> role-intent;
 *    held/unsupported -> default-apps-settings);
 *  - the page's machinery in source: RoleManager read
 *    (isRoleAvailable / isRoleHeld), createRequestRoleIntent
 *    + ROLE_ASSISTANT fired with
 *    NovaMainActivity.ASSISTANT_ROLE_REQUEST, and the
 *    ACTION_MANAGE_DEFAULT_APPS_SETTINGS fallback;
 *  - the onActivityResult hook re-renders the assistant page
 *    when it is showing, so the standing line is fresh when
 *    Android's role dialog closes;
 *  - the manifest half of record: NovaVoiceInteractionService
 *    with BIND_VOICE_INTERACTION + the VoiceInteractionService
 *    action + the android.voice_interaction meta-data, and
 *    voice_interaction_service.xml naming the session +
 *    recognition services with supportsAssist=true.
 *
 * Usage: Vc88AssistantFixture <tempdir> <lane-root>
 */
object Vc88AssistantFixture {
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
        val settings = src("project/src/com/nova/agent/NovaSettings.kt")
        val act = src("project/src/com/nova/agent/NovaMainActivity.kt")
        val manifest = src("project/AndroidManifest.xml")
        val voiceXml = src("project/res/xml/voice_interaction_service.xml")

        // ---------- the Settings entry exists and routes ----------
        check(
            "vc88 change13: CATEGORIES contains the \"Set as default assistant\" category with key \"assistant\"",
            NovaSettings.CATEGORIES.any { it.key == "assistant" && it.label == "Set as default assistant" }
        )
        check(
            "vc88 change13: pageTitle names the assistant page",
            NovaSettings.pageTitle("assistant") == "Set as default assistant"
        )
        check(
            "vc88 change13: page() dispatches \"assistant\" to assistantPage",
            settings.contains("\"assistant\" -> assistantPage(act, inner, refresh)")
        )

        // ---------- assistantState table ----------
        check(
            "vc88 change13: assistantState — sdk 28 is unsupported regardless of the role flags",
            NovaSettings.assistantState(28, roleAvailable = true, roleHeld = true) == "unsupported" &&
                NovaSettings.assistantState(28, roleAvailable = false, roleHeld = false) == "unsupported"
        )
        check(
            "vc88 change13: assistantState — 29+ held wins, available next, neither is unsupported",
            NovaSettings.assistantState(29, roleAvailable = true, roleHeld = true) == "held" &&
                NovaSettings.assistantState(29, roleAvailable = false, roleHeld = true) == "held" &&
                NovaSettings.assistantState(29, roleAvailable = true, roleHeld = false) == "available" &&
                NovaSettings.assistantState(35, roleAvailable = false, roleHeld = false) == "unsupported"
        )

        // ---------- assistantTapRoute table ----------
        check(
            "vc88 change13: assistantTapRoute — available fires the role intent; held/unsupported go to default-apps settings",
            NovaSettings.assistantTapRoute("available") == "role-intent" &&
                NovaSettings.assistantTapRoute("held") == "default-apps-settings" &&
                NovaSettings.assistantTapRoute("unsupported") == "default-apps-settings"
        )

        // ---------- the page's machinery (source pins) ----------
        check(
            "vc88 change13: the page reads the standing state from RoleManager (ROLE_SERVICE, isRoleAvailable / isRoleHeld)",
            settings.contains("Context.ROLE_SERVICE") && settings.contains("isRoleAvailable(RoleManager.ROLE_ASSISTANT)") &&
                settings.contains("isRoleHeld(RoleManager.ROLE_ASSISTANT)")
        )
        check(
            "vc88 change13: the button fires createRequestRoleIntent(ROLE_ASSISTANT) with ASSISTANT_ROLE_REQUEST",
            settings.contains("createRequestRoleIntent(RoleManager.ROLE_ASSISTANT)") &&
                settings.contains("act.startActivityForResult(intent, NovaMainActivity.ASSISTANT_ROLE_REQUEST)")
        )
        check(
            "vc88 change13: the fallback door is Android's default-apps settings (ACTION_MANAGE_DEFAULT_APPS_SETTINGS)",
            settings.contains("android.provider.Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS") &&
                settings.contains("assistantTapRoute(state)")
        )
        check(
            "vc88 change13: the primary button is labeled \"Set as default assistant\" (the held state offers the settings door instead)",
            settings.contains("\"Set as default assistant\"") && settings.contains("\"Change in default apps settings\"")
        )

        // ---------- the result hook refreshes the page ----------
        // vc88 gate alignment, pre-freeze: the refresh passes the key
        // through settingsPageKey (variable form) — the literal form
        // is barred by UiFlat F-B3's vc73 rule (no literal setpage
        // doors); the pinned behaviour (re-render the assistant page
        // on the role result) is unchanged.
        check(
            "vc88 change13: onActivityResult re-renders the assistant page when it is the page showing",
            act.contains("settingsPageKey == \"assistant\"") &&
                act.contains("show(\"setpage\", settingsPageKey)")
        )

        // ---------- manifest half of record (shipped since v11.6) ----------
        check(
            "vc88 change13: the manifest declares NovaVoiceInteractionService with BIND_VOICE_INTERACTION",
            manifest.contains(".NovaVoiceInteractionService") &&
                manifest.contains("android.permission.BIND_VOICE_INTERACTION")
        )
        check(
            "vc88 change13: the service carries the VoiceInteractionService action and the android.voice_interaction meta-data",
            manifest.contains("android.service.voice.VoiceInteractionService") &&
                manifest.contains("android:name=\"android.voice_interaction\"") &&
                manifest.contains("@xml/voice_interaction_service")
        )
        check(
            "vc88 change13: voice_interaction_service.xml names the session + recognition services, supportsAssist=true",
            voiceXml.contains("com.nova.agent.NovaVoiceSessionService") &&
                voiceXml.contains("com.nova.agent.NovaRecognitionService") &&
                voiceXml.contains("android:supportsAssist=\"true\"")
        )

        if (failures > 0) {
            println("VC88-ASSISTANT: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC88-ASSISTANT: ALL PASS")
    }
}
