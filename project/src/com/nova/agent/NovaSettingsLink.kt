package com.nova.agent

import android.view.ViewGroup
import android.widget.LinearLayout

/**
 * NovaSettingsLink — vc102 / v15.5.15: the Settings ›
 * Connection page. The standing switch for her connection to
 * the owner's computer, cloned from NovaSettingsEmail's page
 * shape: a held status line every surface agrees on (through
 * NovaLink's one status seam), a check he can trigger, and
 * the pairing door.
 *
 * Pairing is by QR code (owner order 2026-11-19 16:00 EST):
 * the computer shows the pairing code, she scans it with
 * NovaLinkScan, and pairing completes from the scan alone —
 * he types nothing. The paste-a-code field and the
 * read-a-code-from-a-photo button on this page are the
 * RESCUE for a scan that cannot happen (camera refused,
 * glare on the screen) — the same NOVA1- code, carried
 * another way; they are not the pairing flow.
 *
 * Honest status is the standard here: this connection rides
 * his Tailscale app (she has no VPN of her own), and the pair
 * is proven only when his phone actually reaches his PC —
 * NovaLink.statusText says no more than the last check found.
 *
 * Dispatch contract: NovaSettingsLink.linkPage(act, inner,
 * refresh) — same shape as the sibling settings pages.
 */
object NovaSettingsLink {

    /** The last rescue-code attempt's failure reason, shown
     *  verbatim on the re-render after a failed pair (the
     *  NovaSettingsKeys in-memory status idiom: page state
     *  held on the object so it survives refresh()). */
    private var rescueMessage: String = ""

    /** What he pasted into the rescue field, kept across the
     *  refresh a failed pair triggers so he never retypes it. */
    private var rescueDraft: String = ""

    fun linkPage(act: NovaMainActivity, inner: LinearLayout, refresh: () -> Unit) {
        NovaScreens.mutedText(
            act, inner,
            "One connection: Nova on this phone to Nova on your computer. This page is the standing switch — the live state, a check you can run, and the pairing door."
        )

        // ---------- Status ----------
        NovaScreens.section(act, inner, "Status")
        val status = NovaUi.text(act, NovaLink.statusText(act), 13.5f, act.theme.text)
        inner.addView(status)
        NovaScreens.actionButton(act, inner, "Check now") {
            status.text = "Checking the connection…"
            NovaLink.checkNow(act) { _, _ ->
                act.runOnUiThread { refresh() }
            }
        }

        if (NovaLink.paired()) {
            pairedSection(act, inner, refresh, status)
        } else {
            unpairedSection(act, inner, refresh)
        }

        // ---------- OpenMausBot (vc218, Maus Build A) ----------
        // The second computer road on this page: the Maus
        // host and its group seat (NovaMausLink/NovaMausSeat),
        // with its own pairing, its own two switches, and its
        // own honesty — nothing here borrows NovaLink's state.
        NovaSettingsMaus.section(act, inner, refresh)

        // ---------- Honest status ----------
        NovaScreens.section(act, inner, "How this connection works")
        NovaScreens.mutedText(
            act, inner,
            "This connection rides your Tailscale app — Nova has no VPN of her own."
        )
        NovaScreens.mutedText(
            act, inner,
            "If Tailscale is off or signed out, or Nova is shut out by Tailscale's per-app routing, she cannot reach your computer — and she will say so here, plainly."
        )
        NovaScreens.mutedText(
            act, inner,
            "The pair is proven only when this phone actually reaches your computer. Nothing on this page claims more than the last check found."
        )
    }

    // ---------- paired ----------

    private fun pairedSection(
        act: NovaMainActivity,
        inner: LinearLayout,
        refresh: () -> Unit,
        status: android.widget.TextView
    ) {
        NovaScreens.section(act, inner, "Your computer")
        val host = NovaLink.endpointHost()
        val port = NovaLink.endpointPort()
        NovaScreens.bodyText(
            act, inner,
            if (host.isNotEmpty()) "Paired with $host:$port" else "Paired with your computer on port $port"
        )
        NovaScreens.secondaryButton(act, inner, "Check connection") {
            status.text = "Checking the connection…"
            NovaLink.checkNow(act) { _, _ ->
                act.runOnUiThread { refresh() }
            }
        }
        if (NovaLink.isConnected()) {
            NovaScreens.secondaryButton(act, inner, "Disconnect") {
                NovaLink.disconnect()
                refresh()
            }
        } else {
            NovaScreens.actionButton(act, inner, "Connect") {
                status.text = "Connecting…"
                NovaLink.checkNow(act) { _, _ ->
                    act.runOnUiThread { refresh() }
                }
            }
        }
        NovaScreens.section(act, inner, "Unpair")
        NovaScreens.mutedText(
            act, inner,
            "Unpairing forgets your computer and the pairing secret on this phone. You can pair again any time by scanning the code your computer shows."
        )
        NovaScreens.dangerButton(act, inner, "Unpair") {
            unpair()
            refresh()
        }
    }

    /** Forget the pairing entire: the link state fields are
     *  cleared, the pairing secret leaves the vault, and the
     *  store is saved before the page re-renders unpaired. */
    private fun unpair() {
        try {
            NovaLink.disconnect()
        } catch (e: Exception) {
            // Forgetting the pairing stands even if dropping
            // the held connection trips.
        }
        try {
            val s = NovaStore.settings()
            s.put("linkPaired", false)
            s.put("linkHost", "")
            s.put("linkPort", 0)
            s.put("linkVerified", false)
        } catch (e: Exception) {
            // The vault removal below still runs; a store that
            // cannot be written cannot be faked as unpaired.
        }
        NovaVault.removeKey("pc-link")
        try {
            NovaStore.saveNow()
        } catch (e: Exception) {
        }
        rescueMessage = ""
        rescueDraft = ""
    }

    // ---------- not paired: scan first, rescue below ----------

    private fun unpairedSection(act: NovaMainActivity, inner: LinearLayout, refresh: () -> Unit) {
        NovaScreens.section(act, inner, "Pair with your computer")
        NovaScreens.bodyText(
            act, inner,
            "Your computer shows a pairing code. Scan it here and the pairing is done — you type nothing, and there is no form to fill in."
        )
        NovaScreens.actionButton(act, inner, "Scan the pairing code") {
            NovaLinkScan.start(act)
        }

        // The rescue: the same NOVA1- code, carried another
        // way, for when a live scan cannot happen.
        NovaScreens.section(act, inner, "Rescue — if scanning does not work")
        NovaScreens.mutedText(
            act, inner,
            "If the camera was refused, or the code on the screen will not scan, use one of these instead. They take the same pairing code — the scan above is still the way pairing is meant to happen."
        )
        if (rescueMessage.isNotEmpty()) {
            NovaScreens.bodyText(act, inner, rescueMessage)
        }
        val input = NovaScreens.styledInput(act)
        input.hint = "Paste the NOVA1- code here"
        input.setText(rescueDraft)
        val inputLp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        inputLp.bottomMargin = NovaUi.dp(act, NovaTheme.Spacing.SM)
        inner.addView(input, inputLp)
        NovaScreens.actionButton(act, inner, "Pair with this code") {
            val raw = input.text.toString()
            rescueDraft = raw
            val result = NovaLink.pairFromCode(act, raw)
            if (result.ok) {
                rescueMessage = ""
                rescueDraft = ""
                NovaLink.checkNow(act, null)
            } else {
                // The parser's own reason, shown verbatim.
                rescueMessage = result.reason
            }
            refresh()
        }
        NovaScreens.secondaryButton(act, inner, "Read the code from a photo") {
            NovaLinkScan.startPhotoPick(act)
        }
    }
}
