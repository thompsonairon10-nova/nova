package com.nova.agent

import android.view.ViewGroup
import android.widget.LinearLayout

/**
 * NovaSettingsMaus — vc218 (build 126, Maus Build A): the
 * OpenMausBot door on the Settings › Link page, rendered
 * below NovaLink's own sections (NovaSettingsLink calls
 * [section]). The charter's door, whole:
 *
 *  - pair by pasting the pairing link (fork F5: no new
 *    manifest scheme in Build A — the link is pasted here,
 *    never tapped into her from outside);
 *  - status in plain words, through NovaMausLink's one
 *    status seam, and a check he can trigger;
 *  - the designated-bot pick (the room's lines go to that
 *    bot; the Chief by default, named by the first check);
 *  - TWO switches, never merged: "Maus in the group" (the
 *    seat) and "Maus as a work road" (Build B's road — the
 *    switch stands now so the door is whole; Build A
 *    builds no work-road machinery behind it);
 *  - the standing host approvals, each answered in HIS
 *    words typed here (or in the room) — the door sends
 *    exactly what he typed, nothing composed;
 *  - the interrupt (his STOP's road to a live host thread)
 *    and unpair, which forgets the endpoint, the bot and
 *    the vault token entire.
 *
 * Pairing alone opens nothing: both switches stand as they
 * were (off, on a fresh pair), and a switch cannot open an
 * unpaired road (NovaBus's rule, carried whole).
 */
object NovaSettingsMaus {

    /** Page state held on the object so it survives the
     *  refresh a failed pair triggers (the NovaSettingsLink
     *  rescue idiom): his pasted link is never retyped, and
     *  a refusal shows verbatim. */
    private var pairMessage: String = ""
    private var pairDraft: String = ""
    private var switchMessage: String = ""
    private var fleetDraft: List<NovaMausLink.Bot> = emptyList()
    private var fleetMessage: String = ""

    fun section(act: NovaMainActivity, inner: LinearLayout, refresh: () -> Unit) {
        NovaScreens.section(act, inner, "OpenMausBot — Maus in the group")
        NovaScreens.mutedText(
            act, inner,
            "OpenMausBot is the bot host on your computer. Paired, Maus takes a seat in your group chat: a line to the room is the message to the PC, and the host's replies land in the room as Maus. The only credential on this road is the host's own device token, held in Nova's vault — the host holds no keys of hers."
        )

        // ---------- Status ----------
        val status = NovaUi.text(act, NovaMausLink.statusText(act), 13.5f, act.theme.text)
        inner.addView(status)
        NovaScreens.actionButton(act, inner, "Check now") {
            status.text = "Checking the connection…"
            NovaMausLink.checkNow(act) { _, _ ->
                act.runOnUiThread { refresh() }
            }
        }

        if (NovaMausLink.paired()) {
            pairedSection(act, inner, refresh, status)
        } else {
            unpairedSection(act, inner, refresh)
        }
    }

    // ---------- not paired ----------

    private fun unpairedSection(act: NovaMainActivity, inner: LinearLayout, refresh: () -> Unit) {
        NovaScreens.section(act, inner, "Pair with OpenMausBot")
        NovaScreens.bodyText(
            act, inner,
            "On the computer, OpenMausBot's Remote access shows a pairing link (or a QR of it). Paste the link here — the pairing is done from the paste; the one-time credential in it is spent the moment it redeems, and the device token it returns is stored only in Nova's vault."
        )
        if (pairMessage.isNotEmpty()) {
            NovaScreens.bodyText(act, inner, pairMessage)
        }
        val input = NovaScreens.styledInput(act)
        input.hint = "Paste the openmausbot://pair link here"
        input.setText(pairDraft)
        val inputLp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        inputLp.bottomMargin = NovaUi.dp(act, NovaTheme.Spacing.SM)
        inner.addView(input, inputLp)
        NovaScreens.actionButton(act, inner, "Pair with this link") {
            val raw = input.text.toString()
            pairDraft = raw
            pairMessage = "Pairing…"
            refresh()
            Thread {
                val (ok, report) = try {
                    NovaMausLink.pairFromLink(act, raw)
                } catch (e: Exception) {
                    false to "The pairing itself failed: ${e.message ?: "unknown"}."
                }
                act.runOnUiThread {
                    pairMessage = if (ok) "" else report
                    if (ok) {
                        pairDraft = ""
                        NovaMausLink.checkNow(act, null)
                    }
                    refresh()
                }
            }.start()
        }
        NovaScreens.mutedText(
            act, inner,
            "A link that names only the relay road cannot pair in this build — its end-to-end session is one Nova does not yet speak, and the door will say so rather than pretend. Pair while this phone can reach the computer directly: over your tailnet, or at home on the same Wi-Fi."
        )
    }

    // ---------- paired ----------

    private fun pairedSection(
        act: NovaMainActivity,
        inner: LinearLayout,
        refresh: () -> Unit,
        status: android.widget.TextView
    ) {
        val root = NovaMausLink.mausRoot()

        // The two switches — never merged.
        NovaScreens.section(act, inner, "The roads")
        if (switchMessage.isNotEmpty()) {
            NovaScreens.bodyText(act, inner, switchMessage)
        }
        NovaScreens.switchRow(
            act, inner,
            "Maus in the group",
            "The seat: lines to the group room cross to the host, and its replies land in the room as Maus.",
            NovaMausLink.seatOn(root)
        ) { on ->
            val refusal = NovaMausLink.setSeat(NovaMausLink.mausRoot(), on)
            if (refusal == null) {
                NovaMausLink.saveMaus()
                NovaMausLink.journalMaus("switch", NovaMausLink.switchJournalLine("group seat", on))
                NovaJournal.logAction("Maus group seat switch ${if (on) "ON" else "OFF"}", "done")
                switchMessage = ""
            } else {
                switchMessage = refusal
            }
            refresh()
        }
        NovaScreens.switchRow(
            act, inner,
            "Maus as a work road",
            "The heavy room: her bot engine may deploy and run work through the host. That machinery is Build B — this switch stands ready for it and opens nothing yet.",
            NovaMausLink.workOn(root)
        ) { on ->
            val refusal = NovaMausLink.setWork(NovaMausLink.mausRoot(), on)
            if (refusal == null) {
                NovaMausLink.saveMaus()
                NovaMausLink.journalMaus("switch", NovaMausLink.switchJournalLine("work road", on))
                NovaJournal.logAction("Maus work road switch ${if (on) "ON" else "OFF"}", "done")
                switchMessage = ""
            } else {
                switchMessage = refusal
            }
            refresh()
        }

        // The designated bot.
        NovaScreens.section(act, inner, "Who the room talks to")
        val botName = root.optString("botName", "")
        NovaScreens.bodyText(
            act, inner,
            if (botName.isNotEmpty()) "The room's lines go to $botName."
            else "No bot is designated yet — a check names the Chief by default."
        )
        if (fleetMessage.isNotEmpty()) {
            NovaScreens.bodyText(act, inner, fleetMessage)
        }
        NovaScreens.secondaryButton(act, inner, "Read the fleet") {
            fleetMessage = "Reading the fleet…"
            refresh()
            Thread {
                val bots = try {
                    NovaMausLink.fetchBots(NovaMausLink.HttpMausTransport())
                } catch (e: Exception) {
                    null
                }
                act.runOnUiThread {
                    if (bots == null) {
                        fleetMessage = "The fleet did not answer — check the connection first."
                        fleetDraft = emptyList()
                    } else {
                        fleetMessage = "Tap a bot to designate it:"
                        fleetDraft = bots
                    }
                    refresh()
                }
            }.start()
        }
        for (bot in fleetDraft) {
            val label = if (bot.chief) "${bot.name} (Chief of Staff)" else bot.name
            NovaScreens.secondaryButton(act, inner, label) {
                NovaMausLink.setDesignated(NovaMausLink.mausRoot(), bot.id, bot.name)
                NovaMausLink.saveMaus()
                NovaMausLink.journalMaus(
                    "designated",
                    NovaMausLink.crossingLine("door", "Harlem designated ${bot.name} as the bot the room talks to.")
                )
                fleetDraft = emptyList()
                fleetMessage = ""
                refresh()
            }
        }

        // Standing approvals — answered in his words only.
        val approvals = NovaMausSeat.approvalsOf(root)
        if (approvals.isNotEmpty()) {
            NovaScreens.section(act, inner, "Maus is asking — your call")
            NovaScreens.mutedText(
                act, inner,
                "The host raised these approvals. Nothing answers them but you: type your answer and it crosses verbatim."
            )
            for (a in approvals) {
                NovaScreens.bodyText(act, inner, a.prompt.ifEmpty { "An approval from ${a.botId}." })
                val answerInput = NovaScreens.styledInput(act)
                answerInput.hint = "Your answer, in your words"
                val aLp = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                aLp.bottomMargin = NovaUi.dp(act, NovaTheme.Spacing.SM)
                inner.addView(answerInput, aLp)
                NovaScreens.actionButton(act, inner, "Send my answer") {
                    val words = answerInput.text.toString()
                    Thread {
                        val (ok, report) = try {
                            NovaMausSeat.answerApproval(act, a.cardId, words)
                        } catch (e: Exception) {
                            false to "The answer itself failed: ${e.message ?: "unknown"}."
                        }
                        act.runOnUiThread {
                            if (!ok) pairMessage = report
                            refresh()
                        }
                    }.start()
                }
            }
        }

        // STOP's road + unpair.
        NovaScreens.section(act, inner, "Stop and unpair")
        NovaScreens.secondaryButton(act, inner, "Interrupt Maus's thread") {
            status.text = "Interrupting…"
            Thread {
                try {
                    NovaMausSeat.interrupt(act)
                } catch (e: Exception) {
                }
                act.runOnUiThread { refresh() }
            }.start()
        }
        NovaScreens.mutedText(
            act, inner,
            "Unpairing forgets the computer, the designated bot and the device token on this phone. The host keeps its own device list — revoke Nova there too, from its Remote access settings, for a clean break."
        )
        NovaScreens.dangerButton(act, inner, "Unpair") {
            NovaMausLink.unpair()
            pairMessage = ""
            pairDraft = ""
            switchMessage = ""
            fleetDraft = emptyList()
            fleetMessage = ""
            refresh()
        }
    }
}
