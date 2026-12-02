package com.nova.agent

import android.content.Intent
import android.widget.LinearLayout

/**
 * NovaSettingsWhatsApp — vc206 (Section C): the WhatsApp
 * connector's registration door. A STATE door in one small
 * file, in the AgentMail pattern's shape but NOT its kind —
 * the Instagram door's form (NovaSettingsInstagram), for the
 * same reason:
 *
 *  - SLOT-LESS. WhatsApp's road on this phone is Nova driving
 *    the WhatsApp app itself — there is no honest owner-token
 *    API road for a personal account (the WhatsApp Business
 *    Platform serves registered businesses messaging their
 *    customers through Meta's cloud, not a token its owner
 *    can hand his own assistant for his own chats), so
 *    this door holds NO vault slot and NO credential, and
 *    no API door is faked for it.
 *  - [doorState] is a TWO-STATE truth over live machinery —
 *    CONNECTED when the driving road is live (the app is
 *    installed AND Nova's accessibility service is on),
 *    NOT_CONNECTED otherwise. The tri-state collapses
 *    honestly: there is no KEY_SAVED for a credential that
 *    does not exist.
 *  - App presence resolves through the bridge's NOTFOUND
 *    presence check on the canonical package id
 *    (com.whatsapp; the business build
 *    com.ss.android.ugc.trill is accepted too).
 */
object NovaSettingsWhatsApp {

    const val APP_NAME = "WhatsApp"
    const val PACKAGE = "com.whatsapp"
    const val PACKAGE_ALT = "com.whatsapp.w4b"

    // ---------- the two-state truth (pure seam, fixture-pinned) ----------

    fun doorState(appInstalled: Boolean, accessibilityOn: Boolean): String =
        if (appInstalled && accessibilityOn) "CONNECTED" else "NOT_CONNECTED"

    fun statusLine(appInstalled: Boolean, accessibilityOn: Boolean): String = when {
        appInstalled && accessibilityOn -> "Connected — Nova drives WhatsApp in its own app"
        !appInstalled -> "Not connected — WhatsApp is not installed"
        else -> "Not connected — accessibility is off; the setup card turns it on"
    }

    // ---------- live state (fail-safe: any exception → NOT_CONNECTED) ----------

    private fun accessibilityOn(): Boolean = try {
        NovaAccessibilityService.isEnabled()
    } catch (e: Exception) {
        false
    }

    fun appInstalled(): Boolean = try {
        val b = NovaBridgeHost.bridge ?: return false
        !(b.appInstalled(PACKAGE) ?: "").startsWith("NOTFOUND") ||
            !(b.appInstalled(PACKAGE_ALT) ?: "").startsWith("NOTFOUND")
    } catch (e: Exception) {
        false
    }

    fun doorState(): String = try {
        doorState(appInstalled(), accessibilityOn())
    } catch (e: Exception) {
        "NOT_CONNECTED"
    }

    fun statusText(): String = try {
        statusLine(appInstalled(), accessibilityOn())
    } catch (e: Exception) {
        "Not connected — WhatsApp is not installed"
    }

    fun isConnected(): Boolean = doorState() == "CONNECTED"

    // ---------- the page ----------

    fun page(act: NovaMainActivity, inner: LinearLayout, refresh: () -> Unit) {
        NovaScreens.mutedText(
            act, inner,
            "One door: WhatsApp — driven in its own app on this phone. WhatsApp offers no honest owner-token API road for a personal account, so there is no credential to save here and none is asked for: Nova works WhatsApp the way she works Messenger — on screen, in the app itself, where what is visible is what she can read and do. Foreground only, visible only; a login wall is a stop, never something she works around."
        )
        NovaScreens.section(act, inner, "Status")
        NovaScreens.bodyText(act, inner, statusText())
        if (!appInstalled()) {
            NovaScreens.secondaryButton(act, inner, "Open WhatsApp in the store") {
                try {
                    act.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("market://details?id=$PACKAGE")))
                } catch (e: Exception) {
                    NovaChat.surfaceNote("The store would not open just now.")
                }
            }
        }
    }

    val CARD_SPEC: CardSpec = CardSpec(
        connectorId = "tiktok",
        title = "WhatsApp",
        subtitle = "His WhatsApp, driven in its own app on this phone",
        steps = listOf(
            "WhatsApp installed on this phone",
            "Nova's accessibility on — her hands in the app",
            "Nova drives WhatsApp on screen"
        ),
        doorState = { doorState() },
        statusText = { statusText() },
        onConnect = { _, _ ->
            if (isConnected()) NovaConnectorCard.markConnected("WhatsApp — driven in its app")
            else NovaConnectorCard.markFailed(statusText())
        }
    )
}
