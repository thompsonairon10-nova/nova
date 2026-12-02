package com.nova.agent

import java.io.File

/**
 * ASSIST FACE fixture (owner order 2026-11-21 20:37 EST): pins
 * the working assistant face the default-assistant role always
 * promised and never had.
 *
 *  - the declarations of record stand (the manifest's three
 *    services + the voice-interaction xml, supportsAssist=true
 *    — now true in behaviour, not only on paper);
 *  - the session's callback surface: BOTH onHandleAssist forms,
 *    onHandleScreenshot, onAssistStructureFailure, the intake
 *    handoff, and no finish inside onShow ahead of the assist
 *    check (the v11.6 defect: the session finished on show and
 *    the payload had nowhere to land);
 *  - the pure reader (NovaAssistRead) driven directly: text
 *    before descriptions, display order, consecutive duplicates
 *    collapsed, the node / character / line bounds, extras
 *    folded in, an empty screen reading as unreadable;
 *  - the compositions verbatim: the visible send body, the
 *    screenshot's attachment name, and the plain empty notes
 *    for every reason — the unreadable rule's form;
 *  - the door's honesty pins (NovaAssistIntake): delivery is
 *    NovaChat.sendUser / surfaceNote and nothing else; the
 *    intake writes NOTHING to her store; the postbox exists;
 *    no voiceConversation anywhere in the new machinery (the
 *    latch still rises only from a genuine voice surface);
 *  - the face's drain hooks in NovaMainActivity (buildFace +
 *    onNewIntent family, beside the vc117 share funnel);
 *  - the documents carry the face (voice.md, data-and-privacy).
 *
 * Usage: AssistFaceFixture <tempdir> <tree> <apk>
 */
object AssistFaceFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun checkEq(name: String, actual: Any?, expected: Any?) {
        if (actual == expected) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name — expected [$expected] but was [$actual]")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        val apk = File(args[2])
        fun src(rel: String) = File(tree, rel).readText()

        val manifest = src("project/AndroidManifest.xml")
        val voiceXml = src("project/res/xml/voice_interaction_service.xml")
        val session = src("project/src/com/nova/agent/NovaVoiceSessionService.java")
        val intake = src("project/src/com/nova/agent/NovaAssistIntake.kt")
        val reader = src("project/src/com/nova/agent/NovaAssistRead.kt")
        val act = src("project/src/com/nova/agent/NovaMainActivity.kt")
        val voiceDoc = src("project/assets/docs/product/voice.md")
        val privacyDoc = src("project/assets/docs/security/data-and-privacy.md")

        // ---------- the declarations of record ----------
        check(
            "assistface: the manifest declares the voice interaction service with BIND_VOICE_INTERACTION and its meta-data",
            manifest.contains(".NovaVoiceInteractionService") &&
                manifest.contains("android.permission.BIND_VOICE_INTERACTION") &&
                manifest.contains("android.service.voice.VoiceInteractionService") &&
                manifest.contains("@xml/voice_interaction_service")
        )
        check(
            "assistface: the manifest declares the session service and the recognition service",
            manifest.contains(".NovaVoiceSessionService") && manifest.contains(".NovaRecognitionService")
        )
        check(
            "assistface: voice_interaction_service.xml names the session + recognition services, supportsAssist=true",
            voiceXml.contains("com.nova.agent.NovaVoiceSessionService") &&
                voiceXml.contains("com.nova.agent.NovaRecognitionService") &&
                voiceXml.contains("android:supportsAssist=\"true\"")
        )
        check(
            "assistface: the prepared proof exists and is non-empty",
            apk.exists() && apk.length() > 0
        )

        // ---------- the session's callback surface ----------
        check(
            "assistface: the session overrides the Bundle form of onHandleAssist",
            session.contains("onHandleAssist(Bundle data, AssistStructure assistStructure, AssistContent assistContent)")
        )
        check(
            "assistface: the session overrides the AssistState form of onHandleAssist",
            session.contains("onHandleAssist(AssistState state)")
        )
        check(
            "assistface: the session overrides onHandleScreenshot and onAssistStructureFailure",
            session.contains("onHandleScreenshot(Bitmap bitmap)") &&
                session.contains("onAssistStructureFailure(Throwable failure)")
        )
        check(
            "assistface: the session hands the assembled payload to NovaAssistIntake",
            session.contains("NovaAssistIntake.INSTANCE.accept")
        )
        val onShow = session.substringAfter("public void onShow").substringBefore("@Override", "")
        check(
            "assistface: onShow branches on SHOW_WITH_ASSIST before any finish (the v11.6 finish-on-show defect is gone)",
            onShow.contains("(startFlags & SHOW_WITH_ASSIST) == 0") &&
                onShow.indexOf("SHOW_WITH_ASSIST") >= 0 &&
                onShow.indexOf("finish()") > onShow.indexOf("SHOW_WITH_ASSIST")
        )
        check(
            "assistface: the session assembles with a grace window and a ceiling (no gesture can hang)",
            session.contains("GRACE_MS") && session.contains("CEILING_MS") && session.contains("postDelayed")
        )

        // ---------- the pure reader ----------
        val tree1 = NovaAssistRead.Node(
            null, null,
            listOf(
                NovaAssistRead.Node("  Hello   world ", null),
                NovaAssistRead.Node("Hello world", null),
                NovaAssistRead.Node(null, "Search icon"),
                NovaAssistRead.Node("", null),
                NovaAssistRead.Node(null, null, listOf(NovaAssistRead.Node("Deep text", null)))
            )
        )
        val r1 = NovaAssistRead.read(tree1, "com.example.app", emptyList())
        checkEq(
            "assistface: the reader takes text first, collapses whitespace + consecutive duplicates, keeps display order",
            r1.lines, listOf("Hello world", "Search icon", "Deep text")
        )
        check(
            "assistface: a screen with lines reads as readable, text joined in order",
            r1.readable && r1.text == "Hello world\nSearch icon\nDeep text" && r1.appPackage == "com.example.app"
        )
        val rEmpty = NovaAssistRead.read(null, "com.example.app", emptyList())
        check(
            "assistface: no structure reads as unreadable, with no text",
            !rEmpty.readable && rEmpty.text.isEmpty() && rEmpty.lines.isEmpty()
        )
        val rExtras = NovaAssistRead.read(null, "com.example.app", listOf("Link: https://example.com"))
        check(
            "assistface: assist extras fold in behind the structure and can carry a read on their own",
            rExtras.readable && rExtras.lines == listOf("Link: https://example.com")
        )
        val wide = NovaAssistRead.Node(null, null, (0 until 500).map { NovaAssistRead.Node("line-$it", null) })
        val rWide = NovaAssistRead.read(wide, "pkg", emptyList())
        checkEq(
            "assistface: the node bound holds — 400 nodes walked (the root + 399 children)",
            rWide.lines.size, 399
        )
        val heavy = NovaAssistRead.Node(null, null, (0 until 25).map { NovaAssistRead.Node(String.format("%0300d", it), null) })
        val rHeavy = NovaAssistRead.read(heavy, "pkg", emptyList())
        check(
            "assistface: the character bound holds — 6,000 characters kept, no more",
            rHeavy.lines.size == 20 && rHeavy.text.replace("\n", "").length == 6_000
        )
        val longLine = NovaAssistRead.read(
            NovaAssistRead.Node(null, null, listOf(NovaAssistRead.Node("x".repeat(500), null))), "pkg", emptyList()
        )
        checkEq(
            "assistface: the line bound holds — one line is capped at 300 characters",
            longLine.lines.single().length, 300
        )

        // ---------- the compositions, verbatim ----------
        val reading = NovaAssistRead.Reading("com.example.app", listOf("Hi there"), "Hi there", true)
        checkEq(
            "assistface: the visible send names the app and shows the whole read",
            NovaAssistRead.composeSendText("Messages", reading, screenshotDropped = false),
            "[Called up as your assistant from Messages]\n\nWhat's on that screen:\nHi there"
        )
        checkEq(
            "assistface: a dropped screenshot is said plainly in the send, never silently held back",
            NovaAssistRead.composeSendText("Messages", reading, screenshotDropped = true),
            "[Called up as your assistant from Messages]\n\nWhat's on that screen:\nHi there" +
                "\n\n(The screenshot from that screen was too large to keep, so it isn't attached.)"
        )
        checkEq(
            "assistface: a kept screenshot rides under its plain name",
            NovaAssistRead.screenshotName("Messages"), "Screenshot — Messages"
        )
        checkEq(
            "assistface: the switch-off note is plain and keeps nothing",
            NovaAssistRead.composeEmptyNote(NovaAssistRead.EmptyReason.SWITCH_OFF, "Messages"),
            "You called me up as your assistant, but I couldn't read that screen — " +
                "screen sharing is off for me in the assistant settings, so nothing " +
                "from it reached me, and nothing was kept."
        )
        checkEq(
            "assistface: the gave-nothing note names the app",
            NovaAssistRead.composeEmptyNote(NovaAssistRead.EmptyReason.GAVE_NOTHING, "Messages"),
            "You called me up from Messages, but I couldn't read anything on " +
                "that screen — it handed me no text. Nothing from it was kept."
        )
        checkEq(
            "assistface: the gave-nothing note without an app names none",
            NovaAssistRead.composeEmptyNote(NovaAssistRead.EmptyReason.GAVE_NOTHING, ""),
            "You called me up as your assistant, but I couldn't read anything " +
                "on that screen — no text came with the call. Nothing from it was kept."
        )
        checkEq(
            "assistface: the failed note names the app",
            NovaAssistRead.composeEmptyNote(NovaAssistRead.EmptyReason.FAILED, "Messages"),
            "You called me up from Messages, but reading that screen failed " +
                "before any text reached me. Nothing from it was kept."
        )
        checkEq(
            "assistface: the failed note without an app names none",
            NovaAssistRead.composeEmptyNote(NovaAssistRead.EmptyReason.FAILED, ""),
            "You called me up as your assistant, but reading that screen failed " +
                "before any text reached me. Nothing from it was kept."
        )

        // ---------- the door's honesty pins ----------
        check(
            "assistface: the intake delivers through the unified send path and the note door, nothing else",
            intake.contains("NovaChat.sendUser") && intake.contains("NovaChat.surfaceNote")
        )
        check(
            "assistface: the intake composes through the pure reader (one composition of record)",
            intake.contains("NovaAssistRead.composeSendText") && intake.contains("NovaAssistRead.composeEmptyNote")
        )
        check(
            "assistface: the intake writes NOTHING to her store — what is kept is what the delivered message shows",
            !intake.contains("NovaStore")
        )
        check(
            "assistface: the postbox stands (held for the face, deleted on delivery)",
            intake.contains("nova-assist-postbox.json") && intake.contains("fun deliverPending") &&
                intake.contains("fun hasPending")
        )
        check(
            "assistface: no voiceConversation anywhere in the new machinery — the latch is untouched by this face",
            !intake.contains("voiceConversation") && !reader.contains("voiceConversation") &&
                !session.contains("voiceConversation")
        )
        check(
            "assistface: the face drains the postbox (buildFace + onNewIntent family)",
            act.contains("deliverPendingAssist()") && act.contains("NovaAssistIntake.hasPending(this)") &&
                act.contains("NovaAssistIntake.deliverPending(this)")
        )

        // ---------- the documents carry the face ----------
        check(
            "assistface: voice.md carries the assistant face and the called-up send",
            voiceDoc.contains("assistant face", ignoreCase = true) &&
                voiceDoc.contains("[Called up as your assistant from")
        )
        check(
            "assistface: data-and-privacy.md carries the screen-content rules",
            privacyDoc.contains("Screen content") && privacyDoc.contains("Use screen and app data")
        )

        if (failures > 0) {
            println("ASSIST-FACE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("ASSIST-FACE: ALL PASS")
    }
}
