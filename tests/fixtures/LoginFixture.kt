package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * LoginFixture — host proof for the multi-account login
 * (fences F-L + F-M; NovaLoginLogic + the NovaStore account
 * partition):
 *  - gate decision: no accounts → CREATE_FIRST; accounts +
 *    no session → PICKER; session → UNLOCKED; sign-out → PICKER;
 *  - account creation + profile round-trip (edit → serialize →
 *    reload → honoured);
 *  - PIN: PBKDF2 verify (right passes, wrong fails), salt
 *    differs across two setups of the SAME PIN, and account
 *    A's PIN does NOT open account B (per-account gate);
 *  - backoff: repeated failures arm a wait; the wait expires
 *    (no permanent lockout — the correct PIN then passes);
 *  - switching: beginSwitch clears the session and returns the
 *    target as a pending gate; the target is NOT signed in
 *    until its own PIN passes;
 *  - ADOPTION: a legacy vc56-lineage store file is MOVED into
 *    the first account's partition and reads back as that
 *    account's data; the legacy path is gone afterwards and a
 *    second adoption (for a later account) cannot happen;
 *  - TWO-ACCOUNT ISOLATION on the real NovaStore: data written
 *    under A (a chat, a memory, a provider key, a setting, the
 *    link secret) is ABSENT under B, B's own data is absent
 *    under A, and A's data is intact on return;
 *  - biometric: STRUCTURAL ONLY — the harness has no
 *    fingerprint hardware or Android biometric service, so what
 *    is proved here is the offer rule (API level + manager
 *    code + per-account flag). The framework prompt itself is
 *    device-gate only and is named as such in close-login.md.
 *
 * Usage: LoginFixture <tempdir> [<tree-root>]
 * (vc99: the tree root is passed by the battery runner so the
 * source-reading sections — sweep, legacy door, reseal — always
 * read the shipped tree, never a cwd-relative guess; see the
 * CORRECTION at the srcDir resolution in main().)
 */
object LoginFixture {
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
        val dir = File(args[0])
        dir.mkdirs()

        // ---------- gate decision + creation ----------
        val reg = NovaLoginLogic.freshRegistry()
        check("no accounts → CREATE_FIRST", NovaLoginLogic.gate(reg) == NovaLoginLogic.Gate.CREATE_FIRST)
        val a = NovaLoginLogic.createAccount(reg, "  Airon Test ", "airon@example.com", "1234", 1, true, 1700000000000L, "fxa001")
        check("create A returns an account, name trimmed", a != null && a.optString("name") == "Airon Test")
        check("accounts exist, no session → PICKER", NovaLoginLogic.gate(reg) == NovaLoginLogic.Gate.PICKER)
        check(
            "create refuses blank name / bad email / bad PIN",
            NovaLoginLogic.createAccount(reg, " ", "x@y.zz", "1234", 0, false, 1L, "bad001") == null &&
                NovaLoginLogic.createAccount(reg, "N", "not-an-email", "1234", 0, false, 1L, "bad002") == null &&
                NovaLoginLogic.createAccount(reg, "N", "n@x.zz", "12", 0, false, 1L, "bad003") == null &&
                NovaLoginLogic.accounts(reg).length() == 1
        )
        val b = NovaLoginLogic.createAccount(reg, "Bee Test", "bee@example.com", "9876", 3, false, 1700000001000L, "fxb002")!!
        val aId = a!!.optString("id")
        val bId = b.optString("id")

        // ---------- PIN verify + per-account gate ----------
        check("wrong PIN fails for A", !NovaLoginLogic.attemptPin(reg, aId, "0000", 1700000002000L).ok)
        check(
            "A's PIN does not open B (per-account gate)",
            !NovaLoginLogic.attemptPin(reg, bId, "1234", 1700000003000L).ok
        )
        check("B's own PIN opens B", NovaLoginLogic.attemptPin(reg, bId, "9876", 1700000004000L).ok)
        check("right PIN opens A", NovaLoginLogic.attemptPin(reg, aId, "1234", 1700000005000L).ok)
        // The production wrapper (NovaAccounts.attemptPin) sets
        // the session on a passed gate; the logic layer keeps
        // the two steps separate so the fixture does the same.
        NovaLoginLogic.signIn(reg, aId)
        check("session is A after sign-in", NovaLoginLogic.sessionId(reg) == aId &&
            NovaLoginLogic.gate(reg) == NovaLoginLogic.Gate.UNLOCKED)
        NovaLoginLogic.signOut(reg)
        check("sign-out → PICKER, session cleared", NovaLoginLogic.gate(reg) == NovaLoginLogic.Gate.PICKER &&
            NovaLoginLogic.sessionId(reg) == "")

        // ---------- salt differs across setups of the same PIN ----------
        val reg2 = NovaLoginLogic.freshRegistry()
        val s1 = NovaLoginLogic.createAccount(reg2, "One", "one@x.zz", "5555", 0, false, 1L, "s10001")!!
        val s2 = NovaLoginLogic.createAccount(reg2, "Two", "two@x.zz", "5555", 0, false, 2L, "s20002")!!
        check(
            "same PIN, different salt AND different hash across setups",
            s1.optString("salt") != s2.optString("salt") && s1.optString("pinHash") != s2.optString("pinHash")
        )
        check(
            "stored record never contains the PIN itself",
            !s1.toString().contains("\"5555\"") && s1.optString("pinHash").length >= 32
        )

        // ---------- backoff: armed, then expires (never a brick) ----------
        val reg3 = NovaLoginLogic.freshRegistry()
        val c = NovaLoginLogic.createAccount(reg3, "Cee", "cee@x.zz", "1111", 0, false, 10L, "c30003")!!
        val cId = c.optString("id")
        var t = 100_000L
        repeat(3) { NovaLoginLogic.attemptPin(reg3, cId, "2222", t); t += 100 }
        val armed = NovaLoginLogic.attemptPin(reg3, cId, "1111", t)
        check("after 3 failures a backoff wait is armed (even the correct PIN waits)", !armed.ok && armed.waitMs > 0)
        val later = NovaLoginLogic.attemptPin(reg3, cId, "1111", t + 61_000L)
        check("backoff expires (≤60 s) and the correct PIN then passes — no permanent lockout", later.ok)

        // ---------- switching demands the target gate ----------
        NovaLoginLogic.signIn(reg, aId)
        val pending = NovaLoginLogic.beginSwitch(reg, bId)
        check(
            "beginSwitch clears the session and returns the target as pending gate",
            pending == bId && NovaLoginLogic.sessionId(reg) == "" &&
                NovaLoginLogic.gate(reg) == NovaLoginLogic.Gate.PICKER
        )
        check("target is NOT unlocked by the switch itself", NovaLoginLogic.gate(reg) != NovaLoginLogic.Gate.UNLOCKED)
        check("wrong PIN at the switch gate keeps B locked", !NovaLoginLogic.attemptPin(reg, bId, "1234", 1700000010000L).ok &&
            NovaLoginLogic.sessionId(reg) == "")
        NovaLoginLogic.attemptPin(reg, bId, "9876", 1700000011000L)
        NovaLoginLogic.signIn(reg, bId)
        check("target's own PIN completes the switch", NovaLoginLogic.sessionId(reg) == bId)
        check("switching to the current account is a no-op", NovaLoginLogic.beginSwitch(reg, bId) == null &&
            NovaLoginLogic.sessionId(reg) == bId)

        // ---------- profile round-trip ----------
        check("profile edit applies", NovaLoginLogic.updateProfile(reg, bId, "Bee Renamed", "bee2@example.com", 5))
        val reloaded = JSONObject(reg.toString())
        val bBack = NovaLoginLogic.account(reloaded, bId)!!
        check(
            "edit → serialize → reload → honoured (name, email, avatar colour)",
            bBack.optString("name") == "Bee Renamed" && bBack.optString("email") == "bee2@example.com" &&
                bBack.optInt("avatarColor") == 5
        )
        check(
            "profile edit refuses blank name / bad email and changes nothing",
            !NovaLoginLogic.updateProfile(reg, bId, " ", "bee2@example.com", 5) &&
                !NovaLoginLogic.updateProfile(reg, bId, "Bee", "nope", 5) &&
                NovaLoginLogic.account(reg, bId)!!.optString("name") == "Bee Renamed"
        )

        // ---------- PIN change is per-account ----------
        check("PIN change refuses a wrong current PIN", !NovaLoginLogic.changePin(reg, bId, "0000", "4321"))
        check("PIN change with the current PIN works", NovaLoginLogic.changePin(reg, bId, "9876", "4321"))
        check(
            "old PIN fails, new PIN passes, A's PIN untouched",
            !NovaLoginLogic.attemptPin(reg, bId, "9876", 1700000020000L).ok &&
                NovaLoginLogic.attemptPin(reg, bId, "4321", 1700000021000L).ok &&
                NovaLoginLogic.attemptPin(reg, aId, "1234", 1700000022000L).ok
        )

        // ---------- biometric offer rule (STRUCTURAL ONLY) ----------
        check(
            "biometric offered only when API 29+ + manager SUCCESS + account flag on (structural)",
            NovaLoginLogic.biometricOffered(29, 0, true) &&
                !NovaLoginLogic.biometricOffered(28, 0, true) &&
                !NovaLoginLogic.biometricOffered(34, 11, true) &&
                !NovaLoginLogic.biometricOffered(34, 0, false)
        )
        check(
            "biometric flag is per-account",
            NovaLoginLogic.account(reg, aId)!!.optBoolean("biometric") &&
                !NovaLoginLogic.account(reg, bId)!!.optBoolean("biometric")
        )

        // ---------- adoption of the lineage legacy store ----------
        val legacySettings = JSONObject()
            .put("userName", "Legacy Owner")
            .put("googleKey", "enc1:LEGACYTOKEN")
            .put("linkSecret", "legacy-link-secret")
        val legacyRoot = JSONObject()
            .put("settings", legacySettings)
            .put("chats", JSONArray().put(JSONObject().put("id", "legacy-chat").put("title", "Old chat")))
            .put("memories", JSONArray().put(JSONObject().put("text", "legacy memory").put("ts", 1L)))
        val legacyFile = File(File(dir, NovaStore.STORE_DIR), NovaStore.STORE_FILE)
        legacyFile.parentFile?.mkdirs()
        legacyFile.writeText(legacyRoot.toString())
        check("adoption moves the legacy store into A's partition",
            NovaLoginLogic.adoptLegacyStore(dir, aId))
        check("legacy path is gone after adoption (nothing left for a later account to see)",
            !legacyFile.exists() && NovaStore.accountFile(dir, aId).exists())
        check("a second adoption (for B) cannot happen — no legacy file remains",
            !NovaLoginLogic.adoptLegacyStore(dir, bId))

        // ---------- two-account isolation on the real NovaStore ----------
        NovaStore.initForAccount(dir, aId)
        check("A loads the adopted store (scope = A)", NovaStore.accountScope == aId)
        check(
            "adopted data is A's: setting + key + link secret + chat + memory",
            NovaStore.settings().optString("userName") == "Legacy Owner" &&
                NovaStore.settings().optString("googleKey") == "enc1:LEGACYTOKEN" &&
                NovaStore.settings().optString("linkSecret") == "legacy-link-secret" &&
                (NovaStore.store().optJSONArray("chats")?.length() ?: 0) == 1 &&
                (NovaStore.store().optJSONArray("memories")?.length() ?: 0) == 1
        )
        // More data under A, through the store's own shape.
        NovaStore.store().optJSONArray("goals")!!.put(JSONObject().put("text", "A goal"))
        NovaStore.settings().put("orKey", "enc1:AKEY")
        NovaStore.saveNow()

        NovaStore.switchToAccount(dir, bId)
        check("B's scope loads", NovaStore.accountScope == bId)
        check(
            "B sees NOTHING of A: no setting, no keys, no link secret, no chat, no memory, no goal",
            NovaStore.settings().optString("userName") == "" &&
                NovaStore.settings().optString("googleKey") == "" &&
                NovaStore.settings().optString("orKey") == "" &&
                NovaStore.settings().optString("linkSecret") == "" &&
                (NovaStore.store().optJSONArray("chats")?.length() ?: 0) == 0 &&
                (NovaStore.store().optJSONArray("memories")?.length() ?: 0) == 0 &&
                (NovaStore.store().optJSONArray("goals")?.length() ?: 0) == 0
        )
        NovaStore.settings().put("userName", "Bee Only")
        NovaStore.store().optJSONArray("memories")!!.put(JSONObject().put("text", "B memory").put("ts", 2L))
        NovaStore.saveNow()

        NovaStore.switchToAccount(dir, aId)
        check(
            "back under A: A's data intact, B's data absent",
            NovaStore.settings().optString("userName") == "Legacy Owner" &&
                NovaStore.settings().optString("orKey") == "enc1:AKEY" &&
                (NovaStore.store().optJSONArray("memories")?.length() ?: 0) == 1 &&
                NovaStore.store().optJSONArray("memories")!!.optJSONObject(0).optString("text") == "legacy memory" &&
                (NovaStore.store().optJSONArray("goals")?.length() ?: 0) == 1
        )
        NovaStore.switchToAccount(dir, bId)
        check(
            "back under B: B's data intact, A's still absent",
            NovaStore.settings().optString("userName") == "Bee Only" &&
                (NovaStore.store().optJSONArray("memories")?.length() ?: 0) == 1 &&
                NovaStore.store().optJSONArray("memories")!!.optJSONObject(0).optString("text") == "B memory" &&
                NovaStore.settings().optString("googleKey") == ""
        )

        // vc73: the Firebase leg sections (config honesty,
        // PKCE + auth URL, session parse, linking shape,
        // firebase-bound account shape) are RETIRED with the
        // removed Google/Firebase setup (owner order
        // 2026-11-18) — NovaFirebaseLogic no longer exists.
        // The account / PIN / adoption sections above and the
        // sweep + reseal sections below are live and unchanged.

        // ---------- sweep: no real-looking config in the tree ----------
        // A Firebase API key looks like "AIza" + 35 key chars; a
        // Google client ID like 12 digits + "-" + 32 chars +
        // ".apps.googleusercontent.com". Neither may exist in
        // the production sources — the build ships NO config.
        val srcDir = listOfNotNull(
            // vc99 CORRECTION, pre-freeze (battery-1 root cause,
            // finisher W10): the tree under test is now passed
            // EXPLICITLY as args[1] by the battery runner, like
            // every other source-reading fixture. Before this
            // correction the resolution was cwd-relative with a
            // hardcoded fallback to the stale vc6x lane
            // (workspace/nova-muse-look): whenever the battery
            // JVM's working directory was not the tree root,
            // File("project/src") missed and the sweep / legacy-
            // door / reseal sections silently tested that stale
            // lane's files instead of the shipped tree — its
            // MainActivity.java still carries the WebView body
            // vc69 deleted and its NovaReseal.kt still carries
            // the Workspace leg vc94 Order 12 removed, which is
            // exactly battery-1's two Login failures. The stale
            // fallback is REMOVED, not merely demoted: a gate
            // that can silently read another lane's sources is
            // worse than a SKIP. The assertions below are
            // unchanged and now always read the shipped tree.
            if (args.size > 1) File(args[1], "project/src") else null,
            // vc69 T9 fence F-T9-2b: the tree UNDER TEST first
            // (the battery runs from the tree root, so project/src
            // is the shipped source).
            File("project/src"),
            // Lane-root invocation (the battery launched from
            // the lane directory, one level above the tree).
            File("tree/project/src")
        ).firstOrNull { it.isDirectory }
        if (srcDir != null) {
            println("INFO production source tree under test: ${srcDir.path}")
        }
        if (srcDir != null) {
            val keyPat = Regex("AIza[0-9A-Za-z_-]{35}")
            val clientPat = Regex("[0-9]{12}-[a-z0-9]{32}\\.apps\\.googleusercontent\\.com")
            var hits = 0
            srcDir.walkTopDown().filter { it.isFile && (it.extension == "kt" || it.extension == "java") }.forEach { f ->
                val text = f.readText()
                if (keyPat.containsMatchIn(text) || clientPat.containsMatchIn(text)) hits++
            }
            check("sweep: no real-looking Firebase API key or Google client ID in production sources", hits == 0)
        } else {
            println("SKIP sweep: production source tree not readable from the harness host")
        }

        // ---------- legacy door gate (panel seat-3 Blocker B1) ----------
        // The exported legacy .MainActivity historically built a
        // full WebView + live bridge with no account gate. Source
        // shape: every entry passes the gate BEFORE any surface
        // is built; a genuine OAuth redirect is delivered through
        // the NovaBridgeHost postbox; anything else bounces to
        // the native face; the face drains a stashed result at
        // buildFace.
        if (srcDir != null) {
            val legacy = File(srcDir, "com/nova/agent/MainActivity.java").readText()
            check(
                // vc69 T9 fence F-T9-2 (pre-freeze expectation
                // correction, reason: the gated WebView body this
                // check ordered against is DELETED — the gate now
                // stands with no surface behind it at all, a
                // strictly stronger form of the same claim):
                "legacy door: onCreate gates and finishes, and no WebView surface exists behind the gate (vc69 trampoline)",
                legacy.contains("gateEntry(getIntent())") &&
                    !legacy.contains("android.webkit") && !legacy.contains("new WebView") &&
                    !legacy.contains("loadUrl(") && !legacy.contains("setContentView(")
            )
            check(
                "legacy door: OAuth redirect delivered via the NovaBridgeHost postbox",
                legacy.contains("NovaBridgeHost.INSTANCE.deliverOAuth")
            )
            check(
                "legacy door: non-redirect entries bounce to the native face",
                legacy.contains("new Intent(this, NovaMainActivity.class)")
            )
            check(
                "legacy door: onNewIntent is gated the same way",
                legacy.contains("gateEntry(intent)")
            )
            val host = File(srcDir, "com/nova/agent/NovaBridgeHost.kt").readText()
            check(
                "postbox: deliver + stash + drain all exist on NovaBridgeHost",
                host.contains("fun deliverOAuth") && host.contains("fun drainPendingOAuth") &&
                    host.contains("pendingOAuth")
            )
            val face = File(srcDir, "com/nova/agent/NovaMainActivity.kt").readText()
            check(
                "postbox: the face drains a stashed redirect at buildFace",
                face.contains("NovaBridgeHost.drainPendingOAuth()")
            )
        } else {
            println("SKIP legacy door: production source tree not readable from the harness host")
        }

        // ---------- account-transition seals (panel seat-3 M1/m1/m3) ----------
        if (srcDir != null) {
            val reseal = File(srcDir, "com/nova/agent/NovaReseal.kt").readText()
            check(
                // vc94 gate-expectation correction, pre-freeze
                // (Order 12): the Workspace leg of the reseal is
                // REMOVED with the Google connector — there is no
                // Workspace pending key or flow flag to clear.
                // The pin inverts to the calls' absence; the other
                // reseal legs stand below.
                "mirror guard (seat-3 M1) / vc94 Order 12: reseal carries NO Workspace leg — the Google connector is removed entire",
                !reseal.contains("NovaGooglePhone.pendingKey") &&
                    !reseal.contains("NovaGooglePhone.resetForAccountSwitch()")
            )
            check(
                "self-heal queue (seat-3 m1): reseal clears queued reports on transition",
                reseal.contains("NovaSelfHeal.resetForAccountSwitch()")
            )
            check(
                "work-service label (seat-3 m3): reseal stops a running/labelled work service on transition",
                reseal.contains("NovaWorkService.stop(c)")
            )
            // vc73: the seat-3 M1 Firebase-guard mirror check is
            // retired with NovaFirebase.kt (removed Google setup).
            val heal = File(srcDir, "com/nova/agent/NovaSelfHeal.kt").readText()
            check(
                "self-heal queue (seat-3 m1): reports are scope-stamped at queue time and dropped on scope mismatch at delivery",
                heal.contains("PendingReport(NovaStore.accountScope, text)") &&
                    heal.contains("entry.scope != session") &&
                    heal.contains("fun resetForAccountSwitch()")
            )
        }

        if (failures == 0) {
            println("LOGIN FIXTURE: ALL PASS")
        } else {
            println("LOGIN FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
