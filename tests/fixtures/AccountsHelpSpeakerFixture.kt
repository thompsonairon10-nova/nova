package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * AccountsHelpSpeakerFixture — host proof for the BUILD 94
 * accounts + help + speaker lane (owner orders 2026-11-28):
 *
 *  P. THE PAIR — an account is its email + phone number:
 *     the same pair resolves to the same account; a
 *     different number on a held email is a MISMATCH; an
 *     unseen email is NEW; one email is never duplicated.
 *  F. FRESH START — a new pair's account is a different
 *     account with no store file of the first account's
 *     data (its partition starts empty).
 *  C. THE CODE LIFECYCLE — issue → verify OK; single-use
 *     (reuse reads NONE); wrong refused with attempts
 *     counting down; the fifth wrong attempt EXHAUSTS;
 *     an expired code reads EXPIRED; a re-issue replaces;
 *     the book holds the code's HASH only — the fixture's
 *     own code value never appears in the book's JSON.
 *     (Fixture codes live inside this test only; no real
 *     code is ever printed or stored by the lane.)
 *  M. MIGRATION — a pre-pair account (no number) resolves
 *     MIGRATION for its email + an entered number, binds
 *     it at sign-in, and stands EXACT afterwards, its
 *     record (name, PIN) whole; a bound pair never
 *     silently rebinds.
 *  H. HELP & SUPPORT — the support payload: his address,
 *     the description first, the build line and the
 *     device line under it; the chat phrasing seam
 *     (problem after the trigger, before it, trigger-only
 *     asks, and non-asks falling through).
 *  W. WIRING — the Help page sends through the one seam
 *     with the mailto door under it; the chat door routes
 *     to the same seam; the gate carries the code render
 *     with the issue/verify/bind legs.
 *  S. THE SPEAKER — the read target is her LAST message
 *     only; a tap while speaking is a STOP, never a start;
 *     the speak door is serialized under its owner lock
 *     and the stop stamp reaches the synthesis leg.
 *
 * Usage: AccountsHelpSpeakerFixture <tempdir> <treeRoot>
 */
object AccountsHelpSpeakerFixture {

    private var pass = 0
    private var fail = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            pass++
            println("PASS $name")
        } else {
            fail++
            println("FAIL $name")
        }
    }

    private fun codeOf(root: File, rel: String): String {
        val text = File(root, rel).readText()
        val noBlock = text.replace(Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL), " ")
        return noBlock.lines().joinToString("\n") { line ->
            val idx = line.indexOf("//")
            if (idx >= 0) line.substring(0, idx) else line
        }
    }

    private val SRC = "project/src/com/nova/agent"

    // ---------- P + F. the pair, and the fresh start ----------

    private fun pairSection(dir: File) {
        val reg = NovaLoginLogic.freshRegistry()
        val a = NovaLoginLogic.createAccount(
            reg, "Pair One", "one@example.com", "1234", 0, false,
            1700000100000L, "pair01", "+1 (555) 010-2030"
        )!!
        val aId = a.optString("id")
        check(
            "P1: the record carries the pair (email + normalized phone)",
            a.optString("email") == "one@example.com" &&
                a.optString("phone") == "15550102030"
        )
        check(
            "P2: the same pair resolves EXACT to the same account",
            NovaLoginLogic.resolvePair(reg, "one@example.com", "15550102030") ==
                NovaLoginLogic.PairStand.EXACT &&
                NovaLoginLogic.accountByEmail(reg, "ONE@example.com")?.optString("id") == aId
        )
        check(
            "P3: the same email with a different number is a MISMATCH",
            NovaLoginLogic.resolvePair(reg, "one@example.com", "15559998888") ==
                NovaLoginLogic.PairStand.MISMATCH
        )
        check(
            "P4: an unseen email is a NEW pair",
            NovaLoginLogic.resolvePair(reg, "two@example.com", "15550102030") ==
                NovaLoginLogic.PairStand.NEW
        )
        check(
            "P5: one email is never duplicated — a second create under it refuses",
            NovaLoginLogic.createAccount(
                reg, "Copy", "one@example.com", "1234", 0, false,
                1700000101000L, "pair02", "15559998888"
            ) == null
        )
        val b = NovaLoginLogic.createAccount(
            reg, "Pair Two", "two@example.com", "9876", 1, false,
            1700000102000L, "pair03", "15559998888"
        )!!
        check(
            "F1: a new pair is a DIFFERENT account",
            b.optString("id") != aId &&
                NovaLoginLogic.resolvePair(reg, "two@example.com", "15559998888") ==
                NovaLoginLogic.PairStand.EXACT
        )
        check(
            "F2: FRESH START — the new pair's store partition holds no file (nothing of the first account's rides in)",
            !NovaStore.accountFile(dir, b.optString("id")).exists()
        )
        check(
            "F3: phone identity is digits-only (spacing and + are presentation)",
            NovaLoginLogic.normalizePhone("+1 (555) 010-2030") == "15550102030" &&
                NovaLoginLogic.validPhone("+1 (555) 010-2030") &&
                !NovaLoginLogic.validPhone("123")
        )
    }

    // ---------- C. the code lifecycle ----------

    private fun codeSection() {
        val book = NovaSignInCode.freshBook()
        val key = NovaSignInCode.pairKey("one@example.com", "+1 (555) 010-2030")
        val t0 = 1700000200000L
        // Fixture codes: invented for this test only.
        NovaSignInCode.issue(book, key, "483920", t0)
        check(
            "C1: the book holds the code's hash only — the value itself is nowhere in it",
            !book.toString().contains("483920") &&
                book.toString().contains(NovaSignInCode.hashOf("483920"))
        )
        check(
            "C2: the right code verifies",
            NovaSignInCode.verify(book, key, "483920", t0 + 1000) == NovaSignInCode.Verdict.OK
        )
        check(
            "C3: SINGLE-USE — the same code again reads NONE",
            NovaSignInCode.verify(book, key, "483920", t0 + 2000) == NovaSignInCode.Verdict.NONE
        )
        NovaSignInCode.issue(book, key, "112233", t0)
        check(
            "C4: a wrong code is refused and spends an attempt",
            NovaSignInCode.verify(book, key, "999999", t0 + 1000) == NovaSignInCode.Verdict.WRONG &&
                NovaSignInCode.attemptsLeft(book, key, t0 + 1000) == NovaSignInCode.MAX_ATTEMPTS - 1
        )
        var last = NovaSignInCode.Verdict.WRONG
        repeat(NovaSignInCode.MAX_ATTEMPTS - 1) {
            last = NovaSignInCode.verify(book, key, "999999", t0 + 2000)
        }
        check(
            "C5: the fifth wrong attempt EXHAUSTS the code — even the right code is then refused",
            last == NovaSignInCode.Verdict.EXHAUSTED &&
                NovaSignInCode.verify(book, key, "112233", t0 + 3000) == NovaSignInCode.Verdict.NONE
        )
        NovaSignInCode.issue(book, key, "654321", t0)
        check(
            "C6: an expired code reads EXPIRED (10-minute life)",
            NovaSignInCode.verify(book, key, "654321", t0 + NovaSignInCode.TTL_MS + 1) ==
                NovaSignInCode.Verdict.EXPIRED
        )
        NovaSignInCode.issue(book, key, "111111", t0)
        NovaSignInCode.issue(book, key, "222222", t0)
        check(
            "C7: asking again REPLACES the code — the old one dies, the new one verifies",
            NovaSignInCode.verify(book, key, "111111", t0 + 1000) == NovaSignInCode.Verdict.WRONG &&
                NovaSignInCode.verify(book, key, "222222", t0 + 1000) == NovaSignInCode.Verdict.OK
        )
        check(
            "C8: a code is 6 digits, always",
            NovaSignInCode.newCode().length == NovaSignInCode.CODE_DIGITS &&
                NovaSignInCode.newCode().all { it.isDigit() }
        )
    }

    // ---------- M. the migration leg ----------

    private fun migrationSection() {
        val reg = NovaLoginLogic.freshRegistry()
        // His shape: an account created before the pair —
        // name + email + PIN, NO phone on the record.
        val a = NovaLoginLogic.createAccount(
            reg, "Harlem Shape", "harlem@example.com", "2468", 2, false,
            1700000300000L, "mig001"
        )!!
        val aId = a.optString("id")
        check(
            "M1: a numberless account resolves MIGRATION for its email + an entered number",
            (!a.has("phone") || a.optString("phone").isEmpty()) &&
                NovaLoginLogic.resolvePair(reg, "harlem@example.com", "15557654321") ==
                NovaLoginLogic.PairStand.MIGRATION
        )
        check(
            "M2: the entered number binds at sign-in",
            NovaLoginLogic.bindPhone(reg, aId, "+1 555 765 4321") &&
                a.optString("phone") == "15557654321"
        )
        check(
            "M3: after the bind the pair stands EXACT — the same account, not a new one",
            NovaLoginLogic.resolvePair(reg, "harlem@example.com", "15557654321") ==
                NovaLoginLogic.PairStand.EXACT &&
                NovaLoginLogic.accountByEmail(reg, "harlem@example.com")?.optString("id") == aId
        )
        check(
            "M4: the account's data is whole — its PIN still opens it after the bind",
            NovaLoginLogic.attemptPin(reg, aId, "2468", 1700000301000L).ok
        )
        check(
            "M5: a bound pair never silently rebinds to a different number",
            !NovaLoginLogic.bindPhone(reg, aId, "15550000000") &&
                a.optString("phone") == "15557654321"
        )
    }

    // ---------- H. the support payload + phrasing ----------

    private fun helpSection() {
        check(
            "H1: the support address is his",
            NovaSupportMail.SUPPORT_ADDRESS == "thompsonairon10@gmail.com"
        )
        val body = NovaSupportMail.supportBody(
            "The speaker talks over itself.", "15.5.94", 186L, "Samsung SM-A166U", "17"
        )
        check(
            "H2: the body is the words first, then the build line and the device line under them",
            body.startsWith("The speaker talks over itself.") &&
                body.contains("Build: Nova v15.5.94 (186)") &&
                body.contains("Device: Samsung SM-A166U · Android 17")
        )
        check(
            "H3: the subject names the build",
            NovaSupportMail.supportSubject("15.5.94") == "Nova support — v15.5.94"
        )
        check(
            "H4: the chat seam takes the problem after the trigger",
            NovaSupportMail.problemFrom("email Airon: the speaker stacks over itself") ==
                "the speaker stacks over itself"
        )
        check(
            "H5: and before it",
            NovaSupportMail.problemFrom("the speaker stacks over itself — email Airon") ==
                "the speaker stacks over itself"
        )
        check(
            "H6: a trigger with no problem reads as an ask (empty), not a send",
            NovaSupportMail.problemFrom("email Airon") == ""
        )
        check(
            "H7: a non-ask falls through (null)",
            NovaSupportMail.problemFrom("what's the weather tomorrow") == null
        )
    }

    // ---------- W. the wiring ----------

    private fun wiringSection(root: File) {
        val more = codeOf(root, "$SRC/NovaSettingsMore.kt")
        val helpStart = more.indexOf("fun helpPage")
        val help = if (helpStart >= 0) more.substring(helpStart) else ""
        check(
            "W1: the Help page sends through the one support seam",
            help.contains("NovaSupportMail.sendSupport(act, words)")
        )
        check(
            "W2: the plain door stands under it — a mailto to the same address",
            help.contains("\"Write from your own email\"") &&
                help.contains("mailto:\" + NovaSupportMail.SUPPORT_ADDRESS")
        )
        check(
            "W3: the page carries the describe box",
            help.contains("Describe what's wrong")
        )
        val doors = codeOf(root, "$SRC/NovaChatDoors.kt")
        check(
            "W4: the chat door routes through the same phrasing seam and the same send",
            doors.contains("NovaSupportMail.problemFrom(t)") &&
                doors.contains("NovaSupportMail.sendSupport(ctx, problem)")
        )
        val login = codeOf(root, "$SRC/NovaLogin.kt")
        check(
            "W5: the gate carries the code sign-in render",
            login.contains("fun renderCodeSignIn") &&
                login.contains("\"code\" -> renderCodeSignIn(act, onSignedIn)")
        )
        check(
            "W6: the code door issues, verifies, binds (migration) and signs in",
            login.contains("NovaSignInCodes.issue(em, ph, code)") &&
                login.contains("NovaSignInCodes.verify(em, ph, entered)") &&
                login.contains("NovaAccounts.bindPhone(id, ph)") &&
                login.contains("NovaAccounts.signInWithCode(id)")
        )
        // BUILD 95: the mail road left (868a776 removed NovaMail) —
        // the code door issues the code and files the named
        // mail-not-sent blocker, never a silent send.
        check(
            "W7: the code door files the named mail-not-sent blocker (no mail road stands, BUILD 95)",
            login.contains("NovaSignInCodes.issue(em, ph, code)") &&
                login.contains("\"mail-not-sent\"") &&
                login.contains("no mail service is connected on this phone any more")
        )
        check(
            "W8: the picker carries the email-code door",
            login.contains("\"Sign in with an email code\"")
        )
    }

    // ---------- S. the speaker ----------

    private fun speakerSection(root: File) {
        val convo = listOf(
            "nova" to "First answer.",
            "user" to "ok",
            "nova" to "Second answer.",
            "nova" to "   ",
            "user" to "and then?"
        )
        check(
            "S1: the read target is her LAST message only — never from the top",
            NovaMessageRead.lastHerMessage(convo) == "Second answer."
        )
        check(
            "S2: no message of hers reads as no target",
            NovaMessageRead.lastHerMessage(listOf("user" to "hi")) == null &&
                NovaMessageRead.lastHerMessage(emptyList()) == null
        )
        check(
            "S3: a tap while speaking is a STOP; a tap while silent is a START — no third outcome",
            NovaMessageRead.tapAction(true) == NovaMessageRead.TapAction.STOP &&
                NovaMessageRead.tapAction(false) == NovaMessageRead.TapAction.START
        )
        val reader = codeOf(root, "$SRC/NovaMessageRead.kt")
        check(
            "S4: the reader reads the last message of the open chat, through the tap seam",
            reader.contains("lastHerMessage(pairsOf(NovaChat.activeChat()))") &&
                reader.contains("tapAction(speaking) == TapAction.STOP")
        )
        val stack = codeOf(root, "$SRC/NovaVoiceStack.kt")
        check(
            "S5: the speak door is single-owner — every utterance serialized under its lock",
            stack.contains("synchronized(speakLock)")
        )
        check(
            "S6: every stop bumps the stamp the synthesis leg reads",
            stack.contains("stopStamp++") && stack.contains("fun playbackStamp()")
        )
        val eleven = codeOf(root, "$SRC/NovaElevenLabs.kt")
        check(
            "S7: the synthesis leg abandons a stopped utterance — no orphan chunks after a stop",
            eleven.contains("NovaVoiceStack.playbackStamp() != stamp")
        )
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args.getOrElse(0) { "/tmp" })
        dir.mkdirs()
        val root = File(args.getOrElse(1) { "." })
        pairSection(dir)
        codeSection()
        migrationSection()
        helpSection()
        wiringSection(root)
        speakerSection(root)
        println("AccountsHelpSpeakerFixture: $pass passed, $fail failed")
        if (fail > 0) kotlin.system.exitProcess(1)
    }
}
