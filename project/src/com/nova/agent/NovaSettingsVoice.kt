package com.nova.agent

import android.widget.LinearLayout

/**
 * NovaSettingsVoice — the Voice and Avatar settings page
 * (vc88 CHANGE 29, owner order 2026-11-18 15:52 EST).
 *
 * The page itself is a RESTORATION: a Voice & avatar page
 * stood in Settings until vc73 Amendment 13 deleted every
 * Settings page, and the vc80 restoration brought the other
 * categories back without it — while the voice call kept
 * reading the voice pick its list used to write (settings
 * voiceURI / voiceName). Change 29 restores the page as the "voice"
 * category in NovaSettings (its own page, like every
 * category) and gives it the speaking-speed control the
 * order names.
 *
 * The speed control follows this page family's existing
 * idiom — plain NovaScreens buttons, no new widget system:
 * a current-speed line, a "Speak faster" action button and
 * a "Speak slower" secondary button. Both write the SAME
 * store key the chat door writes (NovaVoice.SPEED_KEY,
 * settings "voiceSpeed") through the SAME pure step
 * (NovaVoice.speedStep, clamped 0.5×–2.0×), and the page
 * re-renders through [refresh] so the line always shows
 * the stored value. The stored rate is the one a speech
 * engine applies at speak time (vc90 ships none — the
 * in-chat voice call is removed, Change 3a — so the control
 * maintains the remembered value).
 *
 * BUILD 93 STRIP: her ONLY voice is ElevenLabs, served
 * from her Linux (Bella by default, the free shelf below
 * is the pick). The platform "Speaking voice" list that
 * stood here is CUT entire with the platform engine — no
 * phone-engine seat remains anywhere. The page keeps: the
 * "Hear her voice" button (now a test line through the one
 * speak door, NovaVoiceStack.speak), the ElevenLabs free
 * shelf, the "Read her messages aloud" gate, and speaking
 * speed. The interrupt and wake-word switches that stood
 * in the Talk-back section are removed with their owners'
 * cuts (barge-in and the wake word go with the call).
 *
 * BUILD 94: the free shelf LEAVES this page entire — it
 * stands in its own Settings page, the Voices tab
 * (NovaSettingsVoices), where each voice carries a sample
 * and a tap switches her voice. This page keeps:
 * hear-her-voice, the read-aloud gate, and speaking speed.
 */
object NovaSettingsVoice {

    // A3-9: the "Hear her voice" result lives in this slot and
    // renders directly under its button (the setSpeed pattern:
    // set the slot, then refresh()) — never appended at the
    // bottom of the page, and a repeat tap replaces the line
    // instead of stacking another copy.
    var hearStatus: String = ""
    var voiceStackStatus: String = ""

    fun voicePage(act: NovaMainActivity, inner: LinearLayout, refresh: () -> Unit) {
        val s = NovaStore.settings()
        val current = NovaVoice.clampRate(
            s.optDouble(NovaVoice.SPEED_KEY, NovaVoice.DEFAULT_SPEED)
        )
        NovaScreens.bodyText(
            act, inner,
            "Her speaking voice, and how fast she speaks. She has ONE voice — ElevenLabs, served from her Linux — and her voice is picked in the Voices tab (Bella until another is picked there). The speed below is the rate she actually speaks at. When her Linux is down her voice cannot serve, and she says so instead of borrowing another voice — there is no other voice."
        )
        NovaScreens.actionButton(act, inner, "Hear her voice") {
            hearStatus = "Speaking\u2026"
            refresh()
            val ctx = act.applicationContext
            Thread {
                val engine = NovaVoiceStack.speak(ctx, "This is my voice, at the speed you have set for me.")
                hearStatus = if (engine != null) {
                    "That was her ElevenLabs voice, served from her Linux."
                } else {
                    "She could not speak just now — ${NovaElevenLabs.lastError ?: "her ElevenLabs voice could not serve"}. There is no other voice to hear."
                }
                try {
                    act.runOnUiThread { refresh() }
                } catch (e: Exception) {
                }
            }.start()
        }
        if (hearStatus.isNotEmpty()) {
            NovaScreens.mutedText(act, inner, hearStatus)
        }
        // BUILD 94: the free shelf that stood here (the
        // "Her real voice" section) is REMOVED entire — it
        // stands now in the Voices tab (NovaSettingsVoices),
        // its own Settings page, with a sample on every
        // voice. The pick still writes the same standing
        // store (NovaElevenLabs.VOICE_ID_KEY) from there.
        // Read-messages lane (owner order 2026-11-27 02:37
        // EST, form his 02:39 EST): the GATE for the speaker
        // row in the chat's Open menu ("Speak her
        // messages"). The row is the door; this switch is
        // only its gate — it stands ON until he turns it
        // off, and off means the row starts nothing (and a
        // reading in flight stops). It gates nothing else:
        // not the voice pick in the Voices tab.
        NovaScreens.switchRow(
            act, inner,
            "Read her messages aloud",
            "The speaker row in the chat's share menu: tap it and she reads all her messages in the open conversation aloud, in this voice. Turn this off and that row starts nothing.",
            NovaMessageRead.gateOn()
        ) { on ->
            setTalkSwitch(NovaMessageRead.GATE_KEY, on, refresh)
            if (!on) NovaMessageRead.stop()
        }
        NovaScreens.section(act, inner, "Speaking speed")
        NovaScreens.bodyText(
            act, inner,
            "Speaking speed: " + NovaVoice.speedLabel(current) +
                if (current == NovaVoice.DEFAULT_SPEED) " — the normal pace." else "."
        )
        NovaScreens.actionButton(act, inner, "Speak faster") {
            setSpeed(NovaVoice.speedStep(current, 1), refresh)
        }
        NovaScreens.secondaryButton(act, inner, "Speak slower") {
            setSpeed(NovaVoice.speedStep(current, -1), refresh)
        }
        NovaScreens.mutedText(
            act, inner,
            "Saying \u201cspeak faster\u201d or \u201cspeak slower\u201d in chat does the same thing. The speed is remembered, and the speech engine applies it on the next thing she says."
        )
        // The voice stack's honest state line (Whisper is
        // her only ear; ElevenLabs served from her Linux is
        // her only voice). The Talk-back section that stood
        // here is gone entire (build 93): the calls switch
        // and first-call note went when NovaTalkBack was
        // deleted, and the interrupt (bargeInOn) and
        // wake-word (wakeWordOn) rows were removed with
        // their owners' cuts.
        NovaScreens.mutedText(act, inner, NovaVoiceStack.statusLine(act.applicationContext))
        // ElevenLabs (build 93): her speaking road's own
        // truth, beside the hearing stack's line — ElevenLabs
        // served from her Linux, her only voice, named as
        // what it is. The pick itself stands in the Voices
        // tab (and in the Providers tab's Voice section, as
        // the typed id).
        NovaScreens.mutedText(
            act, inner,
            NovaElevenLabs.servingLine(
                NovaElevenLabs.keyBaked(),
                NovaVoiceStack.record(act.applicationContext).installed,
                NovaElevenLabs.voiceId()
            ) + " Pick her voice in the Voices tab."
        )
        NovaScreens.secondaryButton(act, inner, "Set up her voice stack") {
            voiceStackStatus = NovaVoiceStack.deployAndSetup(act)
            refresh()
        }
        if (voiceStackStatus.isNotEmpty()) {
            NovaScreens.mutedText(act, inner, voiceStackStatus)
        }
        // LIVE-SWITCHES BUILD (2026-11-26): the self-drive
        // manner switch that stood here ("Driving her own
        // app") is REMOVED from this page — it has nothing to
        // do with voice. It stands now on the Permissions
        // page ("On your phone" — "Drive her app live"),
        // beside the phone-hands manner switch and the
        // accessibility grant door, on its OWN setting
        // (NovaSelfDrive.MANNER_KEY) exactly as built: the
        // owner's two-switch design of record (his
        // correction, 2026-11-26 20:01 EST) keeps the two
        // roads' manners as two switches, never merged.
    }

    /** The one write for this page's talk-back switches —
     *  saved now, then the page re-renders from the store,
     *  so a failed write never displays as a success (this
     *  page's own rule). (The self-drive manner switch that
     *  also wrote through here moved to the Permissions
     *  page at the live-switches build, 2026-11-26, and
     *  writes through NovaSelfDrive.setSavedLive now.) */
    private fun setTalkSwitch(key: String, on: Boolean, refresh: () -> Unit) {
        try {
            NovaStore.settings().put(key, on)
            NovaStore.saveNow()
            NovaJournal.logAction("Setting $key set to $on in Settings", "done")
        } catch (e: Exception) {
            // The re-render still shows the stored value.
        }
        refresh()
    }

    /** The one write on this page: the shared voiceSpeed
     *  key, saved now — the re-render below (through
     *  [refresh]) shows the stored value, so a failed write
     *  never displays as a success. */
    private fun setSpeed(next: Double, refresh: () -> Unit) {
        try {
            NovaStore.settings().put(NovaVoice.SPEED_KEY, next)
            NovaStore.saveNow()
            NovaJournal.logAction("Speaking speed set to ${NovaVoice.speedLabel(next)} in Settings", "done")
        } catch (e: Exception) {
            // The re-render still shows the stored value.
        }
        refresh()
    }
}
