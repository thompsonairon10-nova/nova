package com.nova.agent

import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout

/**
 * NovaSettingsVoices — the VOICES tab (build 94, owner
 * order 2026-11-28 05:48–05:49 EST): the ElevenLabs free
 * shelf in its OWN Settings page, named "Voices".
 *
 * The shelf stood inside Voice and Avatar until this
 * build; it leaves that page entire (the page keeps
 * hear-her-voice, the read-aloud gate and speaking speed)
 * and stands here, unchanged in content: exactly the 21
 * premade voices of NovaElevenLabs.FREE_VOICES, ids
 * untouched, ElevenLabs otherwise not touched — no key
 * handling changes, no voice list changes.
 *
 * Each voice row carries the owner's two asks:
 *  - a SAMPLE control: tapping it plays a short sample
 *    line in THAT voice (NovaElevenLabs.sampleLine),
 *    synthesized through the SAME Linux ElevenLabs road
 *    the speaker uses (NovaVoiceStack.speakInVoice →
 *    NovaElevenLabs.speakAs → the one nova_eleven.py leg).
 *    There is no second road. A sample failure is named
 *    honestly on this page (the failure word stands in
 *    [sampleStatus] under the shelf) — never silent, and
 *    never covered by a substitute voice.
 *  - the voice itself is the switch: tapping the voice's
 *    name makes it hers — the write is the standing pick
 *    (NovaElevenLabs.VOICE_ID_KEY, the same store the
 *    speaker reads), saved now, then the page re-renders
 *    from the store. The current pick is marked
 *    "her voice now". A sample NEVER writes the pick.
 */
object NovaSettingsVoices {

    // The sample result line's slot (the hearStatus pattern
    // of the Voice page): set by the sample leg, rendered
    // under the shelf, replaced by the next sample — never
    // stacked.
    var sampleStatus: String = ""

    fun voicesPage(act: NovaMainActivity, inner: LinearLayout, refresh: () -> Unit) {
        NovaScreens.bodyText(
            act, inner,
            "Her ElevenLabs voices — every one serves on your plan. Hear a sample of a voice first, then tap the voice itself to make it hers. She speaks Bella until another is picked."
        )
        NovaScreens.section(act, inner, "Her voices")
        val pickedId = NovaElevenLabs.voiceId()
        for (voice in NovaElevenLabs.FREE_VOICES) {
            voiceRow(act, inner, voice, voice.id == pickedId, refresh)
        }
        if (sampleStatus.isNotEmpty()) {
            NovaScreens.mutedText(act, inner, sampleStatus)
        }
        NovaScreens.mutedText(
            act, inner,
            "Her voice is ElevenLabs, served from her Linux — when her Linux is down a sample cannot play, and the page says so instead of borrowing another voice. There is no other voice."
        )
    }

    /** One shelf row: the voice's name at the left (the
     *  tap that switches her voice to it; the standing pick
     *  marked "her voice now"), the Sample control at the
     *  right (the tap that hears that voice first) — the
     *  section-slot-row idiom of the Providers page. */
    private fun voiceRow(
        act: NovaMainActivity,
        parent: LinearLayout,
        voice: NovaElevenLabs.FreeVoice,
        picked: Boolean,
        refresh: () -> Unit
    ) {
        val row = LinearLayout(act)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        row.setPadding(NovaUi.dp(act, 4), NovaUi.dp(act, 6), NovaUi.dp(act, 4), NovaUi.dp(act, 6))
        row.minimumHeight = NovaUi.dp(act, 48)
        val label = voice.name + if (picked) " — her voice now" else ""
        val name = NovaUi.text(act, label, 14.5f, act.theme.text, bold = picked)
        name.setPadding(NovaUi.dp(act, 4), NovaUi.dp(act, 6), NovaUi.dp(act, 8), NovaUi.dp(act, 6))
        name.setOnClickListener { pickVoice(voice.id, refresh) }
        row.addView(name, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val sample = NovaUi.text(act, "Sample", 13f, NovaTheme.primary(), bold = true)
        sample.setPadding(NovaUi.dp(act, 8), NovaUi.dp(act, 6), NovaUi.dp(act, 8), NovaUi.dp(act, 6))
        sample.setOnClickListener { playSample(act, voice, refresh) }
        row.addView(sample)
        parent.addView(row)
    }

    /** The switch write: the speak road's standing voice-id
     *  store (NovaElevenLabs.VOICE_ID_KEY), saved now, then
     *  the page re-renders from the store — the Voice page's
     *  standing discipline, so a failed write never displays
     *  as a success. */
    fun pickVoice(id: String, refresh: () -> Unit) {
        try {
            NovaStore.settings().put(NovaElevenLabs.VOICE_ID_KEY, id)
            NovaStore.saveNow()
            NovaJournal.logAction("ElevenLabs voice picked from the Voices tab in Settings", "done")
        } catch (e: Exception) {
            // The re-render still shows the stored value.
        }
        refresh()
    }

    /** One sample: the sample line in THAT voice, through
     *  the one speak road, on a background thread (the
     *  hear-her-voice pattern). The outcome stands in
     *  [sampleStatus] — the played voice named on success,
     *  the failure word named on failure; nothing is
     *  silent and no other voice covers a failure. */
    private fun playSample(act: NovaMainActivity, voice: NovaElevenLabs.FreeVoice, refresh: () -> Unit) {
        sampleStatus = "Playing ${voice.name}'s sample…"
        refresh()
        val ctx = act.applicationContext
        Thread {
            val engine = NovaVoiceStack.speakInVoice(ctx, NovaElevenLabs.sampleLine(voice), voice.id)
            sampleStatus = if (engine != null) {
                "That was ${voice.name}."
            } else {
                "${voice.name}'s sample could not play — ${NovaElevenLabs.lastError ?: "her ElevenLabs voice could not serve"}. No other voice was used."
            }
            try {
                act.runOnUiThread { refresh() }
            } catch (e: Exception) {
            }
        }.start()
    }
}
