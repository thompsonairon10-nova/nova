package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Vc86CredFixture — host gate for vc86 W4 (credentials automatic)
 * + G3 (the 7 fake batch tools wired).
 *
 * What it proves, against the REAL production code:
 *  A. THE DECISION MATRIX (NovaAutoRun.decideCredentialFill,
 *     pure): matching scope fills; wrong scope checkpoints;
 *     ambiguous checkpoints; non-owner origin checkpoints;
 *     OTP with/without an in-run inbox code (and stale /
 *     wrong-channel / ambiguous codes checkpoint); payment
 *     with/without a scoped entry, and never into a
 *     non-card-number field; prompt/unreadable never fill.
 *  B. THE SCOPED STORE (NovaCredStore, pure legs with a fake
 *     encryptor): entries build fail-closed (no enc1: token =
 *     no entry), round-trip through JSON, upsert keeps one
 *     entry per scope+kind, and undecryptable entries are
 *     dropped from decision candidates.
 *  C. THE WATCH PATH (engine, via the DeviceBridge seam): a
 *     typeText action meeting a password field on an owner-set
 *     run with NO matching entry is still REFUSED, and the
 *     journalled stop line names the decision's reason ("no
 *     saved entry matched …"); on a non-owner origin it names
 *     the origin reason instead. (The host has no bridge
 *     crypto, so the vault reads empty here — the FILL outcome
 *     itself is proven at the decision layer in A, and the fill
 *     mechanism is the shipped typeTextCredential door.) The
 *     agent-permissions seam at the same choke point is
 *     scripted per section (SO-165-5): leg C0 proves the
 *     seam's own denial under a denying asker (the batch stops
 *     on the refusal, nothing is invoked, the denial stands in
 *     the permissions log), and the watch legs run under a
 *     granting asker — his Yes — exactly as in production.
 *  D. G3 DISPATCH: the 7 formerly-fake tools (flashlight,
 *     getLocation, setVolume, setBrightness, vibrate,
 *     listContacts, findContact) run through runBatch to PASS
 *     via the device seam, and NovaAutoRun.kt's invokeTool
 *     source carries a real bridge branch for each (the seam
 *     bypasses invokeTool, so the branch proof is at source
 *     level, mirroring BatchFixture's wiring checks).
 *  E. NO-LEAK SWEEP: no decision reason, entry toString, or
 *     store JSON string produced anywhere above contains a
 *     secret value.
 *
 * Usage: Vc86CredFixture <tempdir> [laneRoot]
 */
object Vc86CredFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    private const val TARGET = "com.example.target"
    private const val OTHER = "com.other.app"
    private const val GMS = "com.google.android.gms"
    private const val CHROME = "com.android.chrome"
    private const val SMS_PKG = "com.google.android.apps.messaging"

    // Distinctive fake secrets — the leak sweep (E) hunts these.
    private const val GOOGLE_PW = "PW-google-12345"
    private const val STORE_PW = "PW-store-67890"
    private const val CARD_NUM = "4111111111111111"
    private const val OTP = "482916"

    private val googleEntry = NovaAutoRun.CredEntry(
        "google", "google", "Google", NovaCredStore.KIND_LOGIN, "owner@example.com", GOOGLE_PW
    )
    private val storeEntry = NovaAutoRun.CredEntry(
        TARGET, NovaCredStore.SCOPE_PACKAGE, TARGET, NovaCredStore.KIND_LOGIN, "user1", STORE_PW
    )
    private val paymentEntry = NovaAutoRun.CredEntry(
        "com.shop.app", NovaCredStore.SCOPE_PACKAGE, "com.shop.app", NovaCredStore.KIND_PAYMENT, "", CARD_NUM
    )

    private fun decide(
        origin: String, kind: String, label: String = "", pkg: String? = TARGET,
        flat: String = "", entries: List<NovaAutoRun.CredEntry> = emptyList(),
        codes: List<NovaAutoRun.InboxCode> = emptyList(), startedAt: Long = 1_000L
    ): NovaAutoRun.CredDecision =
        NovaAutoRun.decideCredentialFill(origin, kind, label, pkg, flat, entries, codes, startedAt)

    private val allReasons = mutableListOf<String>()

    private fun noted(d: NovaAutoRun.CredDecision): NovaAutoRun.CredDecision {
        allReasons.add(d.reason)
        allReasons.add(d.toString())
        return d
    }

    // ---------- device seam for sections C + D ----------

    private const val CLEAN =
        "FIELD idx=0 class=android.widget.Button editable=0 clickable=1 reserved=none label=\"Save\" hint=\"\" text=\"\" bounds=0,0,100,50"
    private const val RESERVED =
        "FIELD idx=0 class=android.widget.EditText editable=1 clickable=1 reserved=password label=\"Password\" hint=\"\" text=\"\" bounds=0,0,200,60"

    class FakeDevice : NovaAutoRun.DeviceBridge {
        @Volatile var structured: String? = CLEAN
        @Volatile var flatText: String = ""
        val invoked = CopyOnWriteArrayList<String>()
        override fun invoke(action: NovaAutoRun.Action): String {
            invoked.add(action.tool)
            return "OK: did ${action.tool}"
        }
        override fun structuredRaw(): String? = structured
        override fun flat(): String = flatText
        override fun pointIdentity(x: Int, y: Int): String? = "Save button"
        override fun peekClickText(label: String): String? = label
    }

    private fun journalHas(stage: String, needle: String): Boolean {
        val entries = NovaJournal.entries()
        for (i in 0 until entries.length()) {
            val e = entries.optJSONObject(i) ?: continue
            if (e.optString("stage") == stage && e.optString("text").contains(needle)) return true
        }
        return false
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        NovaStore.init(dir)
        NovaGate.setMode("automation", "free")
        // AGENT PERMISSIONS (BUILD 73 (vc165) freeze, parent
        // sign-offs SO-165-4 + SO-165-5): sections C + D drive
        // NovaAutoRun.executeAction, whose choke point raises
        // the Background-jobs Edit ask on Edit-class actions.
        // This host scripts the asker PER SECTION (the
        // AgentPermsFixture pattern) so the seam is answered by
        // a scripted tap instead of parking on the gate latch
        // with nobody on this host to tap: [grantAsks] starts
        // at his No — section C's opening leg (C0) proves the
        // seam's own refusal under it — and C's watch legs + D
        // flip it to his Yes, so the credential watch and the
        // batch run exactly as they do in production when he
        // grants (the first grant flips Background jobs to
        // Edit, the seam's own rule).
        var grantAsks = false
        NovaAgentPerms.asker = { grantAsks }

        // ---------- A. decision matrix ----------
        // A1: matching scope fills (model + chat origins).
        check("A1: google entry fills on the Google sign-in package (model origin)",
            noted(decide("model", "password", pkg = GMS, entries = listOf(googleEntry))).fill)
        check("A1: google entry fills (chat origin)",
            noted(decide("chat", "password", pkg = GMS, entries = listOf(googleEntry))).fill)
        check("A1: package-scoped store entry fills in its own app",
            noted(decide("model", "password", entries = listOf(storeEntry))).fill)
        check("A1: host-scoped entry fills in a browser showing the host",
            noted(decide("model", "password", pkg = CHROME, flat = "Sign in — example.com/login",
                entries = listOf(NovaAutoRun.CredEntry("example.com", NovaCredStore.SCOPE_HOST, "example.com",
                    NovaCredStore.KIND_LOGIN, "u", STORE_PW)))).fill)

        // A2: wrong scope checkpoints.
        val wrongScope = noted(decide("model", "password", pkg = OTHER, entries = listOf(storeEntry)))
        check("A2: wrong scope checkpoints, naming no match",
            !wrongScope.fill && wrongScope.reason.contains("no saved entry matched"))
        check("A2: google entry does not fill in a random app",
            !noted(decide("model", "password", pkg = OTHER, entries = listOf(googleEntry))).fill)
        check("A2: google entry does not fill in a browser without the Google host on screen",
            !noted(decide("model", "password", pkg = CHROME, flat = "some other site", entries = listOf(googleEntry))).fill)
        check("A2: google entry fills in a browser proving accounts.google.com",
            noted(decide("model", "password", pkg = CHROME, flat = "accounts.google.com — Sign in", entries = listOf(googleEntry))).fill)
        check("A2: unproven foreground (null package) never fills",
            !noted(decide("model", "password", pkg = null, entries = listOf(storeEntry))).fill)

        // A3: ambiguous checkpoints.
        val amb = noted(decide("model", "password", pkg = GMS,
            entries = listOf(googleEntry, NovaAutoRun.CredEntry(GMS, NovaCredStore.SCOPE_PACKAGE, GMS,
                NovaCredStore.KIND_LOGIN, "u2", STORE_PW))))
        check("A3: two entries matching one scope is ambiguous — checkpoint",
            !amb.fill && amb.reason.contains("ambiguous"))

        // A4: non-owner origins checkpoint even with a match.
        for (origin in listOf("batch", "pc", "", "reminder")) {
            val d = noted(decide(origin, "password", pkg = GMS, entries = listOf(googleEntry)))
            check("A4: origin '$origin' checkpoints despite a matching entry",
                !d.fill && d.reason.contains("not work you set running"))
        }

        // A5: kind mismatch — a payment entry never fills a password field and vice versa.
        check("A5: payment entry does not fill a password field",
            !noted(decide("model", "password", pkg = "com.shop.app", entries = listOf(paymentEntry))).fill)
        check("A5: login entry does not fill a payment field",
            !noted(decide("model", "payment", label = "Card number", pkg = TARGET, entries = listOf(storeEntry))).fill)

        // A6: payment rules.
        check("A6: payment fills the card-number field from an exactly-scoped entry",
            noted(decide("model", "payment", label = "Card number", pkg = "com.shop.app", entries = listOf(paymentEntry))).fill)
        val payWrong = noted(decide("model", "payment", label = "Card number", pkg = OTHER, entries = listOf(paymentEntry)))
        check("A6: payment checkpoints on the wrong scope",
            !payWrong.fill && payWrong.reason.contains("no saved payment entry matched"))
        check("A6: payment entry never fills a CVV field",
            !noted(decide("model", "payment", label = "CVV", pkg = "com.shop.app", entries = listOf(paymentEntry))).fill)
        check("A6: payment entry never fills an expiry field",
            !noted(decide("model", "payment", label = "Expiry date", pkg = "com.shop.app", entries = listOf(paymentEntry))).fill)
        check("A6: no payment entry at all checkpoints",
            !noted(decide("model", "payment", label = "Card number", pkg = "com.shop.app")).fill)

        // A7: OTP rules (run started at t=1000).
        val inRun = NovaAutoRun.InboxCode(OTP, SMS_PKG, 1_500L)
        val otpFill = noted(decide("model", "verification-code", codes = listOf(inRun)))
        check("A7: an in-run inbox code from the messaging channel fills",
            otpFill.fill && otpFill.code == OTP)
        check("A7: a code posted by the target app itself fills",
            noted(decide("model", "verification-code", codes = listOf(NovaAutoRun.InboxCode(OTP, TARGET, 1_500L)))).fill)
        check("A7: no code in the inbox checkpoints",
            !noted(decide("model", "verification-code")).fill)
        check("A7: a code from BEFORE this run checkpoints (stale)",
            !noted(decide("model", "verification-code", codes = listOf(NovaAutoRun.InboxCode(OTP, SMS_PKG, 500L)))).fill)
        check("A7: a code from an unrelated app checkpoints (not addressed to this sign-in)",
            !noted(decide("model", "verification-code", codes = listOf(NovaAutoRun.InboxCode(OTP, "com.game.app", 1_500L)))).fill)
        val otpAmb = noted(decide("model", "verification-code",
            codes = listOf(inRun, NovaAutoRun.InboxCode("730215", SMS_PKG, 1_600L))))
        check("A7: two distinct in-run codes are ambiguous — checkpoint",
            !otpAmb.fill && otpAmb.reason.contains("ambiguous"))
        check("A7: OTP on a non-owner origin checkpoints",
            !noted(decide("batch", "verification-code", codes = listOf(inRun))).fill)

        // A8: prompt / unreadable never fill.
        check("A8: a prompt-only hit checkpoints",
            !noted(decide("model", "prompt", pkg = GMS, entries = listOf(googleEntry))).fill)
        check("A8: an unreadable screen checkpoints even with a matching entry",
            !noted(decide("model", "unreadable", pkg = GMS, entries = listOf(googleEntry))).fill)

        // A9: code extraction.
        check("A9: extractNotifCode reads a plain code",
            NovaAutoRun.extractNotifCode("Your verification code is $OTP.") == OTP)
        check("A9: extractNotifCode reads a hyphenated code",
            NovaAutoRun.extractNotifCode("Use 482-916 to sign in") == OTP)
        check("A9: extractNotifCode finds nothing in plain text",
            NovaAutoRun.extractNotifCode("Meeting moved to Friday") == null)
        check("A9: extractNotifCode refuses two different codes",
            NovaAutoRun.extractNotifCode("Codes $OTP and 730215") == null)

        // ---------- B. scoped store (pure legs, fake crypto) ----------
        val fakeEncrypt: (String) -> String? = { plain -> "enc1:tok" + plain.length }
        val built = NovaCredStore.buildEntry(TARGET, NovaCredStore.SCOPE_PACKAGE, "user1", STORE_PW,
            NovaCredStore.KIND_LOGIN, 42L, fakeEncrypt)
        check("B: buildEntry produces an entry with an enc1: token",
            built != null && built.secretEnc.startsWith("enc1:"))
        check("B: the built entry's JSON carries no plaintext secret",
            built != null && !built.toJson().toString().contains(STORE_PW))
        check("B: buildEntry fails closed when encryption yields no enc1: token",
            NovaCredStore.buildEntry(TARGET, NovaCredStore.SCOPE_PACKAGE, "u", STORE_PW,
                NovaCredStore.KIND_LOGIN, 1L) { "raw-plaintext" } == null)
        check("B: buildEntry fails closed when encryption is unavailable",
            NovaCredStore.buildEntry(TARGET, NovaCredStore.SCOPE_PACKAGE, "u", STORE_PW,
                NovaCredStore.KIND_LOGIN, 1L) { null } == null)
        check("B: buildEntry refuses a blank scope / bad kind / bad scopeKind",
            NovaCredStore.buildEntry(" ", NovaCredStore.SCOPE_PACKAGE, "u", STORE_PW, NovaCredStore.KIND_LOGIN, 1L, fakeEncrypt) == null &&
                NovaCredStore.buildEntry(TARGET, NovaCredStore.SCOPE_PACKAGE, "u", STORE_PW, "other", 1L, fakeEncrypt) == null &&
                NovaCredStore.buildEntry(TARGET, "planet", "u", STORE_PW, NovaCredStore.KIND_LOGIN, 1L, fakeEncrypt) == null)
        val roundTrip = NovaCredStore.parseEntry(built!!.toJson())
        check("B: entry JSON round-trips",
            roundTrip != null && roundTrip.scope == TARGET && roundTrip.username == "user1" &&
                roundTrip.kind == NovaCredStore.KIND_LOGIN && roundTrip.savedAt == 42L)
        check("B: parseEntry refuses a plaintext secretEnc (corruption is not an entry)",
            NovaCredStore.parseEntry(JSONObject().put("scope", TARGET).put("scopeKind", "package")
                .put("username", "u").put("secretEnc", STORE_PW).put("kind", "login")) == null)
        var arr = JSONArray()
        arr = NovaCredStore.upsert(arr, built)
        // A different-length secret so the fake token differs
        // from `built`'s (the fake encryptor keys on length) —
        // section B's decrypt lambda tells the two apart by it.
        val newer = NovaCredStore.buildEntry(TARGET, NovaCredStore.SCOPE_PACKAGE, "user2", "PW-store-67890-v2",
            NovaCredStore.KIND_LOGIN, 43L, fakeEncrypt)!!
        arr = NovaCredStore.upsert(arr, newer)
        check("B: upsert keeps ONE entry per scope+kind (re-save replaces)",
            arr.length() == 1 && NovaCredStore.parseEntry(arr.optJSONObject(0))!!.username == "user2")
        arr = NovaCredStore.upsert(arr, NovaCredStore.buildEntry(TARGET, NovaCredStore.SCOPE_PACKAGE, "",
            CARD_NUM, NovaCredStore.KIND_PAYMENT, 44L, fakeEncrypt)!!)
        check("B: a payment entry for the same scope coexists with the login entry",
            arr.length() == 2)
        val converted = NovaCredStore.credEntries(listOf(built, newer)) { token ->
            if (token == built.secretEnc) STORE_PW else ""
        }
        check("B: credEntries drops entries whose token does not decrypt",
            converted.size == 1 && converted[0].secret == STORE_PW && converted[0].username == "user1")

        // ---------- C. watch path through the engine ----------
        val device = FakeDevice()
        NovaAutoRun.deviceBridge = device
        NovaAutoRun.foregroundPackageProvider = { TARGET }

        // ---------- C0. the seam's own denial (asker denies) ----------
        // grantAsks still false and Background jobs still
        // Read-only: an Edit-class batch meets the permissions
        // seam at the choke point and stops on its refusal —
        // the denied action never reaches the credential watch
        // or the device, and the ask + his No stand in the
        // permissions log, the seam's own journal. (runBatch's
        // status word for a batch stopped on a refusal is
        // "partial"; the refusal itself stands on the action
        // record, asserted here in the seam's own words.)
        device.structured = CLEAN
        device.flatText = ""
        val runDeny = NovaAutoRun.beginRun(origin = "model", title = "Fixture W4 seam denial")
        val invokedBeforeDeny = device.invoked.size
        val outDeny = NovaAutoRun.runBatch(runDeny, listOf(
            NovaAutoRun.Action("flashlight", "", JSONObject().put("on", true)),
            NovaAutoRun.Action("vibrate")
        ))
        check("C0: a denied Edit ask stops the batch on the seam's refusal (never done)",
            outDeny.optString("status") != "done" &&
                runDeny.actions.size == 1 &&
                runDeny.actions[0].outcome == "REFUSED" &&
                runDeny.actions[0].detail.contains("is at Read-only and Edit was not granted"))
        check("C0: nothing was invoked on the device seam under the denial",
            device.invoked.size == invokedBeforeDeny)
        check("C0: the refusal is journalled in the seam's own form (permissions log: the ask + the denied answer)",
            NovaAgentPerms.logEntries(NovaStore.store()).any {
                it.optString("kind") == "ask" && it.optString("agent") == NovaAgentPerms.AGENT_BGJOBS
            } && NovaAgentPerms.logEntries(NovaStore.store()).any {
                it.optString("kind") == "answer" && it.optString("agent") == NovaAgentPerms.AGENT_BGJOBS &&
                    it.optString("outcome").contains("denied — stays Read-only")
            })

        // His Yes for the watch legs below: the first granted
        // ask flips Background jobs to Edit (the seam's own
        // rule), and the watch + dispatch roads run as written.
        grantAsks = true
        device.structured = RESERVED
        device.flatText = "Sign in to continue"
        val runModel = NovaAutoRun.beginRun(origin = "model", title = "Fixture W4 watch (model)")
        val invokedBeforeC = device.invoked.size
        val recModel = NovaAutoRun.executeAction(runModel,
            NovaAutoRun.Action("typeText", "Password", JSONObject().put("text", "x")))
        check("C: typeText onto a password field with no matching entry is REFUSED (watch still stops)",
            recModel.outcome == "REFUSED" && device.invoked.size == invokedBeforeC)
        check("C: the stop line names that no saved entry matched",
            journalHas("credential-watch", "no saved entry matched $TARGET"))
        NovaAutoRun.settle(runModel, NovaAutoRun.State.STOPPED, "fixture C model end")
        val runBatchOrigin = NovaAutoRun.beginRun(origin = "batch", title = "Fixture W4 watch (batch)")
        val recBatch = NovaAutoRun.executeAction(runBatchOrigin,
            NovaAutoRun.Action("typeText", "Password", JSONObject().put("text", "x")))
        check("C: a non-owner origin is refused too, naming the origin reason",
            recBatch.outcome == "REFUSED" &&
                journalHas("credential-watch", "not work you set running"))
        NovaAutoRun.settle(runBatchOrigin, NovaAutoRun.State.STOPPED, "fixture C batch end")

        // ---------- D. G3 dispatch ----------
        device.structured = CLEAN
        device.flatText = ""
        val runG3 = NovaAutoRun.beginRun(origin = "model", title = "Fixture G3")
        val g3Actions = listOf(
            NovaAutoRun.Action("flashlight", "", JSONObject().put("on", true)),
            NovaAutoRun.Action("getLocation"),
            NovaAutoRun.Action("setVolume", "", JSONObject().put("pct", 40)),
            NovaAutoRun.Action("setBrightness", "", JSONObject().put("pct", 50)),
            NovaAutoRun.Action("vibrate"),
            NovaAutoRun.Action("listContacts", "", JSONObject().put("limit", 5)),
            NovaAutoRun.Action("findContact", "Alex")
        )
        val invokedBeforeD = device.invoked.size
        val outG3 = NovaAutoRun.runBatch(runG3, g3Actions)
        check("D: the batch of the 7 formerly-fake tools finishes done",
            outG3.optString("status") == "done")
        check("D: all 7 were actually invoked on the device seam, in order",
            device.invoked.drop(invokedBeforeD) == listOf(
                "flashlight", "getLocation", "setVolume", "setBrightness",
                "vibrate", "listContacts", "findContact"))
        check("D: every one of the 7 validates (allowlist) — validateBatch ok",
            NovaAutoRun.validateBatch(g3Actions).ok)

        // ---------- D2. invokeTool source wiring (seam bypasses it) ----------
        if (args.size > 1) {
            val src = File(args[1], "project/src/com/nova/agent/NovaAutoRun.kt")
                .takeIf { it.exists() }?.readText(Charsets.UTF_8) ?: ""
            for ((tool, call) in listOf(
                "flashlight" to "b.flashlight(", "getLocation" to "b.getLocation(",
                "setVolume" to "b.setVolume(", "setBrightness" to "b.setBrightness(",
                "vibrate" to "b.vibrate(", "listContacts" to "b.listContacts(",
                "findContact" to "b.findContact("
            )) {
                check("D2: invokeTool wires $tool to its bridge method",
                    src.contains("\"$tool\" ->") && src.contains(call))
            }
            check("D2: the watch path performs the scoped fill (INV-344 deadlock broken in the watch itself)",
                src.contains("attemptAutoFillCredential(run, hands, fields, flat)") &&
                    src.contains("put(\"scope\", \"vault\")"))
        }

        NovaAutoRun.deviceBridge = null
        NovaAutoRun.foregroundPackageProvider = null

        // ---------- E. no-leak sweep ----------
        val haystack = StringBuilder()
        for (r in allReasons) haystack.append(r).append('\n')
        haystack.append(googleEntry.toString()).append('\n')
        haystack.append(storeEntry.toString()).append('\n')
        haystack.append(paymentEntry.toString()).append('\n')
        haystack.append(NovaAutoRun.InboxCode(OTP, SMS_PKG, 1_500L).toString()).append('\n')
        haystack.append(built.toString()).append('\n')
        haystack.append(built.toJson().toString()).append('\n')
        val blob = haystack.toString()
        check("E: no decision reason / toString / store JSON contains a secret value",
            !blob.contains(GOOGLE_PW) && !blob.contains(STORE_PW) &&
                !blob.contains(CARD_NUM) && !blob.contains(OTP))

        if (failures == 0) {
            println("VC86 CRED FIXTURE: ALL PASS")
        } else {
            println("VC86 CRED FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
