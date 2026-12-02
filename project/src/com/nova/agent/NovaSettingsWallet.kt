package com.nova.agent

import android.content.Intent
import android.net.Uri
import android.text.InputType
import android.view.ViewGroup
import android.widget.LinearLayout
import org.json.JSONArray
import org.json.JSONObject

/**
 * NovaSettingsWallet — vc80 (charter 11b + 11c): the two
 * Settings pages T1's NovaSettings dispatch routes to here.
 *
 *  - [walletPage] — WALLET: three named doors, Stripe, Link
 *    and Shop Pay. Each door's connection state is read from
 *    its NovaVault slot (`stripe` / `link` / `shoppay` —
 *    slots the coordinator adds to NovaVault.KEY_SLOTS +
 *    SLOT_LABELS + NovaStore settings defaults; until they
 *    land, every accessor fails closed exactly as an unknown
 *    slot does today: the door reads Not connected and
 *    nothing can be stored). A door reads Connected ONLY
 *    when its slot actually holds a value — never from a
 *    flag, never from a tap.
 *  - [credentialsPage] — SECURE CREDENTIALS: his website
 *    usernames + passwords, on the dormant machinery the S2
 *    survey found: the top-level `logins` array in NovaStore
 *    (seeded empty by ensureTopLevelDefaults, never read
 *    until now) + NovaVault.encryptValue/decryptValue for
 *    the password field. Record shape:
 *    {id, site, url, user, pass: "enc1:…", ts} — the password
 *    is stored ONLY as an enc1: token; a value that cannot
 *    be encrypted is never written (fail closed, the vault's
 *    own rule). Passwords are never journalled, never put
 *    in chat, never logged: journal lines name the site only.
 *
 * THE WALLET SIGN-IN MECHANISM (the strongest real surface
 * in this tree — there is no WebView in the native face
 * at all (vc90 Change 4 removed the one sandboxed preview
 * WebView with NovaAppFlow entire), and there is no
 * Custom Tabs anywhere in src/): the Google Workspace Android leg's
 * shape, cloned not shared —
 *   tap Connect → the service's own sign-in opens via
 *   ACTION_VIEW with redirect_uri =
 *   com.nova.agent:/oauth2redirect and a per-door `state`
 *   (nova-wallet-stripe / -link / -shoppay) → the redirect
 *   lands on the legacy .MainActivity gate, which parses it
 *   with OAuthRedirect and hands it to the NovaBridgeHost
 *   postbox → the bridge fires the NovaEvents
 *   "oauth.result" broadcast (code, state, error) → this
 *   file's one-shot listener consumes ONLY its own door's
 *   state while its own flow is open (the Workspace
 *   state-discrimination rule; foreign or stateless results
 *   are ignored, never stored) → a credential that actually
 *   arrived is stored via NovaVault.storeKey into the
 *   door's slot; an error, an empty return, or an
 *   unencryptable value connects NOTHING.
 * Honest limits (also in the track report): the return
 * channel carries code/state/error only, so what is stored
 * is the value the service returned in the code position —
 * no server-side code exchange is performed or claimed;
 * and none of Stripe / Link / Shop Pay today publishes a
 * consumer sign-in that redirects a token to a third-party
 * app scheme without service-side app registration, so the
 * working door on day one — named as such on the page — is
 * "Enter a key securely instead" (for Stripe, its API key),
 * which routes to the chat secure capture
 * (NovaChatDoors.beginKeyCapture, the vc73 Amendment 13
 * idiom: beginKeyCapture(arg) then act.show("chat")).
 * (vc88 comment correction, Change 4c audit: the former
 * DEPENDENCY note here — keySlotForArg having no wallet
 * kinds — is resolved history: NovaChatDoors.keySlotForArg
 * maps stripe/link/shoppay and NovaVault carries the slots,
 * so the capture routes into them like every other key.)
 */
object NovaSettingsWallet {

    // ---------- Wallet ----------

    private data class Door(
        val slot: String,
        val name: String,
        val state: String,
        val signInUrl: String,
        val captureArg: String,
        val note: String
    )

    private const val REDIRECT_URI = "com.nova.agent:/oauth2redirect"
    private const val FLOW_TTL_MS = 5 * 60 * 1000L

    private val DOORS = listOf(
        Door(
            "stripe", "Stripe", "nova-wallet-stripe",
            "https://dashboard.stripe.com/login", "stripe",
            "Stripe connects tools like Nova with an API key (in your Stripe dashboard: Developers › API keys). The secure key entry below is the path that works today; Connect is here for Stripe's sign-in return when Stripe is set up to hand Nova a token back."
        ),
        Door(
            "link", "Link", "nova-wallet-link",
            "https://link.com/", "link",
            "Link is Stripe's saved-payment sign-in. It does not hand tokens to other apps today, so this door reads Connected only if a credential ever arrives through Nova's app link or is entered securely below."
        ),
        Door(
            "shoppay", "Shop Pay", "nova-wallet-shoppay",
            "https://shop.app/", "shop pay",
            "Shop Pay is Shopify's checkout sign-in. It does not hand tokens to other apps today, so this door reads Connected only if a credential ever arrives through Nova's app link or is entered securely below."
        ),
        // vc92 Lane H (P-18, 2026-11-19): the fourth door — PayPal,
        // mirroring the three shipped doors exactly (own state,
        // own sign-in URL, own vault slot, secure key entry).
        Door(
            "paypal", "PayPal", "nova-wallet-paypal",
            "https://www.paypal.com/signin", "paypal",
            "PayPal is a saved-payment sign-in. It does not hand tokens to other apps today, so this door reads Connected only if a credential ever arrives through Nova's app link or is entered securely below."
        )
    )

    // Page state, held on the object so it survives the
    // refresh() re-render (the renderMemories G14 idiom).
    private var walletStatus: MutableMap<String, String> = mutableMapOf()
    private var walletAct: NovaMainActivity? = null
    private var walletRefresh: (() -> Unit)? = null

    // The one open sign-in flow, if any. A flow is a door's
    // slot + its start time + its one-shot oauth.result
    // listener; it ends on its own result, on a restart, or
    // by going stale past FLOW_TTL_MS.
    private var flowSlot: String = ""
    private var flowStartedAt: Long = 0L
    private var flowListener: ((String, Array<out Any?>) -> Unit)? = null

    /** Connected = the door's vault slot actually holds a
     *  value (the NovaConnectors keySaved idiom). An unknown
     *  slot reads as not connected — fail closed. */
    private fun connected(slot: String): Boolean =
        NovaVault.plainKey(slot).isNotEmpty()

    /** vc130: the Settings index pill's reader — how many of
     *  the four doors are connected, through the SAME
     *  [connected] read the page renders (one shared reader,
     *  so the pill and the page can never disagree). */
    fun connectedCount(): Int = DOORS.count { connected(it.slot) }

    private fun endFlow() {
        flowListener?.let { NovaEvents.listeners.remove(it) }
        flowListener = null
        flowSlot = ""
        flowStartedAt = 0L
    }

    private fun sayStatus(slot: String, msg: String) {
        walletStatus[slot] = msg
        val act = walletAct
        val refresh = walletRefresh
        if (act != null && refresh != null) {
            // A3-5: the stored refresh is an unconditional
            // navigation to this page — fire it ONLY while the
            // Wallet page is actually showing, so an OAuth
            // return landing after the user has gone elsewhere
            // cannot yank them back here. The line itself is
            // safe in walletStatus for the next visit either way.
            if (act.screen == "setpage" && act.settingsPageKey == "wallet") {
                act.runOnUiThread { refresh() }
            } else {
                // The flow has ended away from the page: drop
                // the page-scoped callbacks instead of retaining
                // the activity and a stale navigation for the
                // process lifetime.
                walletAct = null
                walletRefresh = null
            }
        }
    }

    /**
     * Open the service's own sign-in (ACTION_VIEW) with
     * Nova's app link as the redirect and this door's state,
     * and arm the one-shot, state-discriminated return
     * listener. Stores ONLY a credential that actually
     * arrives on the return; every other outcome — error,
     * empty return, encryption failure — connects nothing
     * and says so.
     */
    private fun beginConnect(act: NovaMainActivity, door: Door) {
        val now = System.currentTimeMillis()
        if (flowSlot == door.slot && now - flowStartedAt < FLOW_TTL_MS) {
            sayStatus(door.slot, "${door.name} sign-in is already open — finish it in the browser, or wait a few minutes and tap Connect again.")
            return
        }
        endFlow()
        flowSlot = door.slot
        flowStartedAt = now
        val listenerRef = arrayOfNulls<(String, Array<out Any?>) -> Unit>(1)
        val listener: (String, Array<out Any?>) -> Unit = { event, args ->
            if (event == "oauth.result") {
                val code = args.getOrNull(0) as? String
                val state = args.getOrNull(1) as? String
                val error = args.getOrNull(2) as? String
                // STATE DISCRIMINATION (the Workspace rule):
                // only this door's state, only while this
                // door's flow is open. Anything else is not
                // ours and is never stored.
                if (state == door.state && flowSlot == door.slot) {
                    NovaEvents.listeners.remove(listenerRef[0])
                    endFlow()
                    val credential = code ?: ""
                    when {
                        !error.isNullOrEmpty() -> {
                            NovaJournal.logAction("Wallet sign-in did not finish (${door.name}): $error — nothing connected", "failed")
                            sayStatus(door.slot, "${door.name} sign-in did not finish: $error. Nothing was connected.")
                        }
                        credential.isEmpty() -> {
                            NovaJournal.logAction("Wallet sign-in returned no credential (${door.name}) — nothing connected", "failed")
                            sayStatus(door.slot, "${door.name} sign-in returned no credential — nothing was connected.")
                        }
                        NovaVault.storeKey(door.slot, credential) -> {
                            NovaJournal.logAction("Wallet connected (${door.name}) — the credential returned by sign-in was saved encrypted", "done")
                            NovaChat.surfaceNote("${door.name} connected — the credential the sign-in returned is saved encrypted in the vault.")
                            sayStatus(door.slot, "Connected — the credential from sign-in is saved encrypted (••••${NovaVault.keyLast4(door.slot)}).")
                        }
                        else -> {
                            NovaJournal.logAction("Wallet sign-in returned a credential (${door.name}) that could not be encrypted — NOT saved, nothing connected", "failed")
                            sayStatus(door.slot, "${door.name} answered, but its credential could not be encrypted on this phone — it was NOT saved. Nothing was connected.")
                        }
                    }
                }
            }
        }
        listenerRef[0] = listener
        flowListener = listener
        NovaEvents.listeners.add(listener)
        val url = Uri.parse(door.signInUrl).buildUpon()
            .appendQueryParameter("redirect_uri", REDIRECT_URI)
            .appendQueryParameter("state", door.state)
            .build().toString()
        try {
            act.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            NovaJournal.logAction("Wallet sign-in opened (${door.name})", "done")
            sayStatus(door.slot, "Opened ${door.name} sign-in in your browser — approve there, and when the service hands Nova a credential back through her app link it lands here, encrypted. Nova never sees your ${door.name} password.")
        } catch (e: Exception) {
            endFlow()
            NovaJournal.logAction("Wallet sign-in could not open (${door.name})", "failed")
            sayStatus(door.slot, "Could not open ${door.name} sign-in: ${e.message}")
        }
    }

    fun walletPage(act: NovaMainActivity, inner: LinearLayout, refresh: () -> Unit) {
        walletAct = act
        walletRefresh = refresh
        NovaScreens.mutedText(
            act, inner,
            "Four doors: Stripe, Link, Shop Pay and PayPal. These are sign-in doors: Connect opens the service's own sign-in — you approve there, and a token (never your password for the service) is what comes back to Nova and lands in her encrypted vault. A door reads Connected only when a token is actually saved in its slot. The truth about paying: no payment can be charged from the phone in this build — there is no payment-method retrieval and no checkout payment here; these doors hold a sign-in credential, nothing more."
        )
        // vc130 (the approved Wallet form): each door is its
        // own card — name + status pill in the head, the
        // state line, the note, and the door's buttons inside
        // the card. The truth line above the cards stands
        // verbatim: no payment can be charged from the phone
        // in this build.
        for (door in DOORS) {
            val isConnected = connected(door.slot)
            val card = NovaScreens.v14Card(act, inner)
            val head = LinearLayout(act)
            head.orientation = LinearLayout.HORIZONTAL
            head.gravity = android.view.Gravity.CENTER_VERTICAL
            val lt = NovaUi.text(act, door.name, 15f, act.theme.text)
            head.addView(lt, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            head.addView(
                NovaScreens.pillView(
                    act,
                    if (isConnected) "CONNECTED" else "NOT CONNECTED",
                    if (isConnected) NovaScreens.PillTone.ON else NovaScreens.PillTone.OFF
                )
            )
            card.addView(head)
            NovaScreens.bodyText(
                act, card,
                if (isConnected) "Connected — a credential is saved (••••${NovaVault.keyLast4(door.slot)}), encrypted in the vault on this account."
                else "Not connected."
            )
            NovaScreens.mutedText(act, card, door.note)
            walletStatus[door.slot]?.takeIf { it.isNotEmpty() }?.let {
                NovaScreens.bodyText(act, card, it)
            }
            if (isConnected) {
                NovaScreens.dangerButton(act, card, "Disconnect ${door.name}") {
                    NovaVault.removeKey(door.slot)
                    NovaJournal.logAction("Wallet disconnected (${door.name}) — the saved credential was removed", "done")
                    walletStatus[door.slot] = "Disconnected — the saved ${door.name} credential was removed from the vault."
                    refresh()
                }
                NovaScreens.secondaryButton(act, card, "Replace with a key entered securely") {
                    NovaChatDoors.beginKeyCapture(door.captureArg)
                    act.show("chat")
                }
            } else {
                NovaScreens.actionButton(act, card, "Connect ${door.name}") {
                    beginConnect(act, door)
                }
                NovaScreens.secondaryButton(act, card, "Enter a key securely instead") {
                    // The chat secure capture (vc73 Amendment
                    // 13 idiom, as the GitHub/Plaid doors call
                    // it): Nova asks in chat, the pasted value
                    // is saved encrypted under its slot with a
                    // masked confirmation. Wallet kinds need
                    // the keySlotForArg extension specced in
                    // the track report before the capture can
                    // route to this door's slot.
                    NovaChatDoors.beginKeyCapture(door.captureArg)
                    act.show("chat")
                }
            }
        }
    }

    // ---------- Secure credentials ----------

    // Inline-control state (the renderMemories G14 idiom):
    // held on the object across refresh() re-renders, keyed
    // by the record's id, never its render index; the editor
    // / confirm draws DURING the render directly under its
    // row.
    private var credEditingId: String = ""
    private var credArmedDeleteId: String = ""
    private var credShownIds: MutableSet<String> = mutableSetOf()
    private var credStatus: String = ""

    /** A3-27 (definition half): re-mask every revealed
     *  credential. Lane B1 calls this from show() whenever
     *  navigation lands somewhere other than the credentials
     *  page, so a password shown on one visit never renders
     *  in plain text on the next. */
    fun clearCredShown() {
        credShownIds.clear()
    }

    /** The logins array, with ids backfilled: records are
     *  keyed by id everywhere below, so a record that somehow
     *  has none gets one here (and the store is saved once). */
    private fun logins(): JSONArray {
        val arr = NovaStore.store().optJSONArray("logins")
            ?: JSONArray().also { NovaStore.store().put("logins", it) }
        var changed = false
        for (i in 0 until arr.length()) {
            val rec = arr.optJSONObject(i) ?: continue
            if (rec.optString("id", "").isEmpty()) {
                rec.put("id", novaNewId())
                changed = true
            }
        }
        if (changed) NovaStore.saveNow()
        return arr
    }

    private fun findLogin(arr: JSONArray, id: String): JSONObject? {
        for (j in 0 until arr.length()) {
            val cand = arr.optJSONObject(j) ?: continue
            if (cand.optString("id", "") == id) return cand
        }
        return null
    }

    fun credentialsPage(act: NovaMainActivity, inner: LinearLayout, refresh: () -> Unit) {
        // vc130 (the approved credentials form): the intro
        // is a card, each login is a card, and the add form
        // is a card — content and handlers unchanged.
        val introCard = NovaScreens.v14Card(act, inner)
        NovaScreens.mutedText(
            act, introCard,
            "Your website logins, kept in Nova's encrypted store on this phone. Passwords are saved only encrypted (never in plain text, never in chat, never in the journal) and shown masked — tap Show on a row to read one. This is a store you can look up and copy from; Nova does not fill other apps' sign-in forms from it automatically."
        )
        if (credStatus.isNotEmpty()) {
            NovaScreens.bodyText(act, inner, credStatus)
        }
        val arr = logins()
        if (arr.length() == 0) {
            NovaScreens.mutedText(act, inner, "No logins saved yet. Add the first one below.")
        }
        for (i in 0 until arr.length()) {
            val rec = arr.optJSONObject(i) ?: continue
            val id = rec.optString("id", "")
            val site = rec.optString("site", "")
            val url = rec.optString("url", "")
            val user = rec.optString("user", "")
            val passToken = rec.optString("pass", "")
            val card = NovaScreens.v14Card(act, inner)
            NovaScreens.bodyText(act, card, site.ifEmpty { "(no site name)" }, 15f)
            if (url.isNotEmpty()) NovaScreens.mutedText(act, card, url)
            NovaScreens.bodyText(act, card, "Username: ${if (user.isNotEmpty()) user else "—"}")
            val shown = id.isNotEmpty() && credShownIds.contains(id)
            if (shown) {
                val plain = NovaVault.decryptValue(passToken)
                NovaScreens.bodyText(
                    act, inner,
                    "Password: ${if (plain.isNotEmpty()) plain else "(saved encrypted — it cannot be read back right now)"}"
                )
            } else {
                NovaScreens.bodyText(act, card, "Password: ••••••••")
            }
            val row = LinearLayout(act)
            row.orientation = LinearLayout.HORIZONTAL
            val showBtn = NovaScreens.styledButton(act)
            showBtn.text = if (shown) "Hide" else "Show"
            showBtn.setOnClickListener {
                if (id.isNotEmpty()) {
                    if (shown) credShownIds.remove(id) else credShownIds.add(id)
                    refresh()
                }
            }
            row.addView(showBtn)
            val editBtn = NovaScreens.styledButton(act)
            editBtn.text = "Edit"
            editBtn.setOnClickListener {
                credEditingId = id
                credArmedDeleteId = ""
                refresh()
            }
            row.addView(editBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { leftMargin = NovaUi.dp(act, 8) })
            val delBtn = NovaScreens.styledButton(act)
            delBtn.text = "Delete"
            delBtn.setOnClickListener {
                credArmedDeleteId = id
                credEditingId = ""
                refresh()
            }
            row.addView(delBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { leftMargin = NovaUi.dp(act, 8) })
            card.addView(row)
            if (id.isNotEmpty() && credEditingId == id) {
                val siteIn = NovaScreens.styledInput(act)
                siteIn.hint = "Site name"
                siteIn.setText(site)
                siteIn.setTextColor(act.theme.text)
                card.addView(siteIn)
                val urlIn = NovaScreens.styledInput(act)
                urlIn.hint = "URL (optional)"
                urlIn.setText(url)
                urlIn.setTextColor(act.theme.text)
                card.addView(urlIn)
                val userIn = NovaScreens.styledInput(act)
                userIn.hint = "Username"
                userIn.setText(user)
                userIn.setTextColor(act.theme.text)
                card.addView(userIn)
                val passIn = NovaScreens.styledInput(act)
                passIn.hint = "New password (leave blank to keep the saved one)"
                passIn.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                passIn.setTextColor(act.theme.text)
                card.addView(passIn)
                val editRow = LinearLayout(act)
                editRow.orientation = LinearLayout.HORIZONTAL
                val save = NovaScreens.styledButton(act)
                save.text = "Save login"
                save.setOnClickListener {
                    val newSite = siteIn.text.toString().trim()
                    if (newSite.isEmpty()) {
                        credStatus = "A site name is needed — nothing was changed."
                        refresh()
                        return@setOnClickListener
                    }
                    val target = findLogin(logins(), id) ?: return@setOnClickListener
                    val newPass = passIn.text.toString()
                    if (newPass.isNotEmpty()) {
                        val enc = NovaVault.encryptValue(newPass)
                        if (enc == null) {
                            credStatus = "That password could not be encrypted, so NOTHING was changed — the saved login is exactly as it was."
                            refresh()
                            return@setOnClickListener
                        }
                        target.put("pass", enc)
                    }
                    target.put("site", newSite)
                    target.put("url", urlIn.text.toString().trim())
                    target.put("user", userIn.text.toString().trim())
                    NovaStore.saveNow()
                    NovaJournal.logAction("Edited a saved login ($newSite)", "done")
                    credStatus = "Saved — the login for $newSite was updated."
                    credEditingId = ""
                    refresh()
                }
                editRow.addView(save)
                val cancelEdit = NovaScreens.styledButton(act)
                cancelEdit.text = "Cancel"
                cancelEdit.setOnClickListener {
                    credEditingId = ""
                    refresh()
                }
                editRow.addView(cancelEdit, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { leftMargin = NovaUi.dp(act, 8) })
                card.addView(editRow)
            }
            if (id.isNotEmpty() && credArmedDeleteId == id) {
                NovaScreens.bodyText(act, card, "Delete the login for $site? This cannot be undone from here.")
                val confirmRow = LinearLayout(act)
                confirmRow.orientation = LinearLayout.HORIZONTAL
                val yes = NovaScreens.styledButton(act)
                yes.text = "Yes, delete"
                yes.setOnClickListener {
                    val a = logins()
                    var idx = -1
                    for (j in 0 until a.length()) {
                        if (a.optJSONObject(j)?.optString("id", "") == credArmedDeleteId) { idx = j; break }
                    }
                    if (idx >= 0) a.remove(idx)
                    NovaStore.saveNow()
                    NovaJournal.logAction("Deleted a saved login ($site)", "done")
                    credStatus = "Deleted — the login for $site was removed."
                    credArmedDeleteId = ""
                    credShownIds.remove(id)
                    refresh()
                }
                confirmRow.addView(yes)
                val no = NovaScreens.styledButton(act)
                no.text = "Cancel"
                no.setOnClickListener {
                    credArmedDeleteId = ""
                    refresh()
                }
                confirmRow.addView(no, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { leftMargin = NovaUi.dp(act, 8) })
                card.addView(confirmRow)
            }
        }
        val addCard = NovaScreens.v14Card(act, inner)
        NovaScreens.bodyText(act, addCard, "Add a login", 15f)
        val siteIn = NovaScreens.styledInput(act)
        siteIn.hint = "Site name (e.g. GitHub)"
        siteIn.setTextColor(act.theme.text)
        siteIn.setHintTextColor(act.theme.muted)
        addCard.addView(siteIn)
        val urlIn = NovaScreens.styledInput(act)
        urlIn.hint = "URL (optional, e.g. https://github.com/login)"
        urlIn.setTextColor(act.theme.text)
        urlIn.setHintTextColor(act.theme.muted)
        addCard.addView(urlIn)
        val userIn = NovaScreens.styledInput(act)
        userIn.hint = "Username"
        userIn.setTextColor(act.theme.text)
        userIn.setHintTextColor(act.theme.muted)
        addCard.addView(userIn)
        val passIn = NovaScreens.styledInput(act)
        passIn.hint = "Password"
        passIn.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        passIn.setTextColor(act.theme.text)
        passIn.setHintTextColor(act.theme.muted)
        addCard.addView(passIn)
        NovaScreens.actionButton(act, addCard, "Save login") {
            val site = siteIn.text.toString().trim()
            val user = userIn.text.toString().trim()
            val pass = passIn.text.toString()
            if (site.isEmpty() || pass.isEmpty()) {
                credStatus = "A site name and a password are both needed — nothing was saved."
                refresh()
                return@actionButton
            }
            val enc = NovaVault.encryptValue(pass)
            if (enc == null) {
                credStatus = "That password could not be encrypted, so it was NOT saved. Nothing was written."
                refresh()
                return@actionButton
            }
            val a = logins()
            a.put(
                JSONObject()
                    .put("id", novaNewId())
                    .put("site", site)
                    .put("url", urlIn.text.toString().trim())
                    .put("user", user)
                    .put("pass", enc)
                    .put("ts", System.currentTimeMillis())
            )
            NovaStore.saveNow()
            NovaJournal.logAction("Saved a login ($site)", "done")
            credStatus = "Saved — the login for $site is in the encrypted store."
            refresh()
        }
    }
}
