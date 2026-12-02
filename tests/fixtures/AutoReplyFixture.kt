package com.nova.agent

import java.io.File

/**
 * AutoReplyFixture — host proof for the autonomous-reply lane
 * (owner orders, voice call 2026-11-23 07:11–07:14 EST).
 *
 * Pure core (NovaAutoReplyCore) + the dir-based vault journal
 * (NovaAutoReplyVault over NovaMemoryVault) only — the Android
 * glue (drafting brain call, the listener hook, hands drives)
 * is exercised on-device, never here.
 *
 * Pins:
 *  A. Rule engine — in-rules → REPLY_VIA_ACTION; no reply
 *     action but launchable → REPLY_VIA_HANDS; neither →
 *     UNWORKABLE; out-of-rules → OUT_OF_RULES; never-list →
 *     HELD_NEVER (incl. never beating in-rules, and a content
 *     match on "money"); master off → MASTER_OFF.
 *  B. Allowlist strictness — apps-only, people-only, both,
 *     neither (both empty admits nothing even with master on).
 *  C. Workability words for Settings (action / hands /
 *     unworkable / unknown).
 *  D. Chat-side control — parse grammar; stop-from-chat halts
 *     a reply that would otherwise fire (decide →
 *     applyCommand(Stop) → sendRecheck = MASTER_OFF, no send);
 *     change-from-chat (add person / add never) takes effect
 *     on the NEXT notification's decision; a never added from
 *     chat holds a pending send at recheck.
 *  E. One store, two doors parity — rules edited through the
 *     chat application and through direct (Settings-shape)
 *     edits serialize to identical JSON and re-read equal.
 *  F. Writing-pattern learning — the profile DERIVES markers
 *     from a corpus (length bucket, lowercase-start %,
 *     no-period %, contractions, greeting, sign-off), not just
 *     quotes samples; a drafted reply following the profile
 *     passes followsProfile and one violating it fails; his
 *     correction ("under N words") changes the profile cap
 *     and the next draft's conformance; owner lines outrank
 *     inferred lines in profileLines order and survive a
 *     rebuild with a changed corpus.
 *  G. Vault journal (07:14 shape) — a sent reply = exactly ONE
 *     new vault index line + the verbatim reply filed behind
 *     it (who/app/incoming/sent/when all match); the tab view
 *     (tabJournalLines over readEntries) lists that same line
 *     and opens the same entry; a vault-side deletion of the
 *     note removes it from the tab view on re-read; her vault
 *     index scan/lookup finds the entry by sender and by app;
 *     journal completeness over a sequence of sends.
 *  H. Journal entry body round-trip incl. multi-line texts.
 */
object AutoReplyFixture {

    private var pass = 0
    private var fail = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) { pass++; println("PASS: $name") } else { fail++; println("FAIL: $name") }
    }

    private fun notif(
        pkg: String = "com.example.chat", app: String = "ChatApp",
        sender: String = "Ada Lovelace", text: String = "are we still on for lunch?",
        canReply: Boolean = true, launchable: Boolean = true
    ) = NovaAutoReplyCore.Notif(pkg, app, sender, text, canReply, launchable)

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args[0])
        val storeDir = File(tmp, "store")
        storeDir.mkdirs()

        val base = NovaAutoReplyCore.Rules(
            masterOn = true,
            apps = listOf("com.example.chat"),
            people = listOf("Ada Lovelace"),
            neverLines = listOf("money")
        )

        // ---- A. rule engine ----
        check("A1 in-rules with reply action -> REPLY_VIA_ACTION",
            NovaAutoReplyCore.decide(base, notif()) == NovaAutoReplyCore.Decision.REPLY_VIA_ACTION)
        check("A2 in-rules, no reply action, launchable -> REPLY_VIA_HANDS",
            NovaAutoReplyCore.decide(base, notif(canReply = false)) == NovaAutoReplyCore.Decision.REPLY_VIA_HANDS)
        check("A3 in-rules, no road -> UNWORKABLE",
            NovaAutoReplyCore.decide(base, notif(canReply = false, launchable = false)) == NovaAutoReplyCore.Decision.UNWORKABLE)
        check("A4 stranger -> OUT_OF_RULES",
            NovaAutoReplyCore.decide(base, notif(sender = "Grace Hopper")) == NovaAutoReplyCore.Decision.OUT_OF_RULES)
        check("A5 other app -> OUT_OF_RULES",
            NovaAutoReplyCore.decide(base, notif(pkg = "com.other", app = "Other")) == NovaAutoReplyCore.Decision.OUT_OF_RULES)
        check("A6 never content (money in text) -> HELD_NEVER",
            NovaAutoReplyCore.decide(base, notif(text = "can you send me money for the bill?")) == NovaAutoReplyCore.Decision.HELD_NEVER)
        check("A7 never beats in-rules (sender on never line)",
            NovaAutoReplyCore.decide(base.copy(neverLines = listOf("ada")), notif()) == NovaAutoReplyCore.Decision.HELD_NEVER)
        check("A8 master off -> MASTER_OFF even for in-rules",
            NovaAutoReplyCore.decide(base.copy(masterOn = false), notif()) == NovaAutoReplyCore.Decision.MASTER_OFF)
        check("A9 neverMatch names the matched line",
            NovaAutoReplyCore.neverMatch(base, notif(text = "about the money")) == "money")

        // ---- B. allowlist strictness ----
        val appsOnly = NovaAutoReplyCore.Rules(masterOn = true, apps = listOf("com.example.chat"))
        check("B1 apps-only admits any sender in that app",
            NovaAutoReplyCore.decide(appsOnly, notif(sender = "Anyone")) == NovaAutoReplyCore.Decision.REPLY_VIA_ACTION)
        val peopleOnly = NovaAutoReplyCore.Rules(masterOn = true, people = listOf("Ada Lovelace"))
        check("B2 people-only admits her in any app",
            NovaAutoReplyCore.decide(peopleOnly, notif(pkg = "com.other", app = "Other")) == NovaAutoReplyCore.Decision.REPLY_VIA_ACTION)
        check("B3 people-only refuses a stranger",
            NovaAutoReplyCore.decide(peopleOnly, notif(sender = "Grace Hopper")) == NovaAutoReplyCore.Decision.OUT_OF_RULES)
        val neither = NovaAutoReplyCore.Rules(masterOn = true)
        check("B4 both lists empty admits nothing (master on alone authorizes nothing)",
            NovaAutoReplyCore.decide(neither, notif()) == NovaAutoReplyCore.Decision.OUT_OF_RULES)
        check("B5 person match is case/space-insensitive",
            NovaAutoReplyCore.personMatches("  ada   lovelace ", listOf("Ada Lovelace")))

        // ---- C. workability words ----
        check("C1 workability action", NovaAutoReplyCore.workability(true, false) == NovaAutoReplyCore.Workability.WORKABLE_ACTION)
        check("C2 workability hands", NovaAutoReplyCore.workability(false, true) == NovaAutoReplyCore.Workability.WORKABLE_HANDS)
        check("C3 workability unworkable", NovaAutoReplyCore.workability(false, false) == NovaAutoReplyCore.Workability.UNWORKABLE)
        check("C4 workability unknown", NovaAutoReplyCore.workability(null, false) == NovaAutoReplyCore.Workability.UNKNOWN)
        check("C5 unworkable line names UNWORKABLE plainly",
            NovaAutoReplyCore.workabilityLine(NovaAutoReplyCore.Workability.UNWORKABLE, "ChatApp").contains("UNWORKABLE"))

        // ---- D. chat-side control ----
        check("D1 parse stop", NovaAutoReplyCore.parseChatCommand("stop auto reply") is NovaAutoReplyCore.ChatCommand.Stop)
        check("D2 parse start", NovaAutoReplyCore.parseChatCommand("Turn on auto reply.") is NovaAutoReplyCore.ChatCommand.Start)
        check("D3 parse allow", (NovaAutoReplyCore.parseChatCommand("auto reply allow Grace Hopper") as? NovaAutoReplyCore.ChatCommand.AddPerson)?.name == "Grace Hopper")
        check("D4 parse never", (NovaAutoReplyCore.parseChatCommand("auto reply: never passwords") as? NovaAutoReplyCore.ChatCommand.AddNever)?.line == "passwords")
        check("D5 parse style", (NovaAutoReplyCore.parseChatCommand("my writing style: keep it short") as? NovaAutoReplyCore.ChatCommand.AddStyleNote)?.note == "keep it short")
        check("D6 ordinary chat is not a command", NovaAutoReplyCore.parseChatCommand("what did ada say?") is NovaAutoReplyCore.ChatCommand.None)
        // Stop-from-chat halts a reply that would otherwise fire:
        val wouldFire = NovaAutoReplyCore.decide(base, notif())
        check("D7 pre-stop decision would fire", wouldFire == NovaAutoReplyCore.Decision.REPLY_VIA_ACTION)
        val stopped = NovaAutoReplyCore.applyCommand(base, NovaAutoReplyCore.parseChatCommand("stop auto reply"))
        check("D8 stop-from-chat -> sendRecheck MASTER_OFF (pending send halts)",
            NovaAutoReplyCore.sendRecheck(stopped, notif()) == NovaAutoReplyCore.Decision.MASTER_OFF)
        // Change-from-chat takes effect on the next notification:
        val widened = NovaAutoReplyCore.applyCommand(base, NovaAutoReplyCore.parseChatCommand("auto reply allow Grace Hopper"))
        check("D9 add-person from chat -> her next notification is in rules",
            NovaAutoReplyCore.decide(widened, notif(sender = "Grace Hopper")) == NovaAutoReplyCore.Decision.REPLY_VIA_ACTION)
        val neverAdded = NovaAutoReplyCore.applyCommand(base, NovaAutoReplyCore.parseChatCommand("auto reply: never lunch"))
        check("D10 never added from chat holds the pending send at recheck",
            NovaAutoReplyCore.sendRecheck(neverAdded, notif()) == NovaAutoReplyCore.Decision.HELD_NEVER)
        // Removing the only named person from a PEOPLE-ONLY rule
        // set leaves no populated list — nothing is in rules.
        // (With apps still named, the app list alone would admit
        // by design: every populated list must admit, an emptied
        // list constrains nothing.)
        val removed = NovaAutoReplyCore.applyCommand(peopleOnly, NovaAutoReplyCore.parseChatCommand("auto reply remove Ada Lovelace"))
        check("D11 remove-person from chat -> next notification out of rules",
            NovaAutoReplyCore.decide(removed, notif()) == NovaAutoReplyCore.Decision.OUT_OF_RULES)
        check("D11b with apps still named, removal leaves the app rule standing (by design)",
            NovaAutoReplyCore.decide(NovaAutoReplyCore.applyCommand(base, NovaAutoReplyCore.ChatCommand.RemovePerson("Ada Lovelace")), notif(sender = "Anyone")) == NovaAutoReplyCore.Decision.REPLY_VIA_ACTION)

        // ---- E. one store, two doors parity ----
        val viaChat = NovaAutoReplyCore.applyCommand(
            NovaAutoReplyCore.applyCommand(base, NovaAutoReplyCore.ChatCommand.AddPerson("Grace Hopper")),
            NovaAutoReplyCore.ChatCommand.AddNever("passwords")
        )
        val viaSettings = base.copy(
            people = listOf("Ada Lovelace", "Grace Hopper"),
            neverLines = listOf("money", "passwords")
        )
        check("E1 chat edits and Settings edits serialize identically",
            NovaAutoReplyCore.rulesToJson(viaChat).toString() == NovaAutoReplyCore.rulesToJson(viaSettings).toString())
        check("E2 rules JSON round-trips",
            NovaAutoReplyCore.rulesFromJson(NovaAutoReplyCore.rulesToJson(viaChat)) == viaChat)
        check("E3 status line reflects the shared state",
            NovaAutoReplyCore.statusLine(stopped).contains("OFF") &&
                NovaAutoReplyCore.statusLine(base).contains("ON"))

        // ---- F. writing-pattern learning ----
        val corpus = listOf(
            "hey sounds good, see you at 7 thanks again",
            "hey yep that works for me thanks again",
            "hey ok i'll be there in 10 thanks again",
            "hey perfect, let's do it thanks again"
        )
        val profile = NovaAutoReplyCore.deriveProfile(corpus)
        check("F1 profile derives sample count + length", profile.sampleCount == 4 && profile.lengthBucket == "medium")
        check("F2 profile derives lowercase-start habit", profile.lowercaseStartPct == 100)
        check("F3 profile derives no-period habit", profile.noPeriodPct == 100)
        check("F4 profile derives greeting", profile.greeting == "hey")
        check("F5 profile derives sign-off", profile.signOff == "thanks again")
        val goodDraft = "hey yep, see you then thanks again"
        check("F6 a draft following the profile passes", NovaAutoReplyCore.followsProfile(goodDraft, profile))
        val badDraft = "I am writing to formally confirm our meeting at seven o'clock this evening and I look forward to seeing you there at the venue."
        check("F7 a draft violating length/sign-off/casing fails", !NovaAutoReplyCore.followsProfile(badDraft, profile))
        val prompt1 = NovaAutoReplyCore.draftPrompt(notif(), emptyList(), corpus)
        check("F8 draft prompt carries derived markers (not only samples)",
            prompt1.contains("INFERRED:") && prompt1.contains("thanks again"))
        // His correction changes the next draft:
        val corrected = NovaAutoReplyCore.deriveProfile(corpus, listOf("keep replies under 5 words"))
        check("F9 correction sets the length cap", corrected.lengthCapWords == 5)
        check("F10 corrected profile rejects the previously-good long draft",
            !NovaAutoReplyCore.followsProfile(goodDraft, corrected))
        check("F11 corrected profile accepts a short draft under the cap",
            NovaAutoReplyCore.followsProfile("yep ok thanks again", corrected))
        val prompt2 = NovaAutoReplyCore.draftPrompt(notif(), listOf("keep replies under 5 words"), corpus)
        check("F12 correction rides in the next draft prompt, before inferred lines",
            prompt2.indexOf("OWNER: keep replies under 5 words") in 0 until prompt2.indexOf("INFERRED:"))
        // Owner lines outrank inferred and survive a rebuild:
        val lines1 = NovaAutoReplyCore.profileLines(profile, listOf("never use emojis"), listOf("I run a food truck"))
        check("F13 owner + owner-about lines come before inferred lines",
            lines1[0] == "OWNER: never use emojis" && lines1[1].startsWith("OWNER-ABOUT:") && lines1[2].startsWith("INFERRED:"))
        val rebuilt = NovaAutoReplyCore.deriveProfile(listOf("Completely different formal writing here."))
        val lines2 = NovaAutoReplyCore.profileLines(rebuilt, listOf("never use emojis"), listOf("I run a food truck"))
        check("F14 owner lines survive a rebuild over a changed corpus, still first",
            lines2[0] == "OWNER: never use emojis" && lines2[1].startsWith("OWNER-ABOUT:"))

        // ---- G. vault journal: index lines, one record, two doors ----
        val e1 = NovaAutoReplyCore.JournalEntry(
            id = NovaAutoReplyVault.entryId(1_700_000_000_000L, "Ada Lovelace", "yep, see you at 7"),
            stage = "sent", who = "Ada Lovelace", app = "ChatApp", pkg = "com.example.chat",
            incoming = "are we still on for lunch?", sent = "yep, see you at 7", whenMs = 1_700_000_000_000L
        )
        val f1 = NovaAutoReplyVault.writeEntry(storeDir, e1)
        check("G1 sent reply writes exactly one vault note", f1 != null && f1.isFile)
        val entries1 = NovaAutoReplyVault.readEntries(storeDir)
        check("G2 the tab's reader returns that one entry", entries1.size == 1)
        check("G3 fields match verbatim (who/app/incoming/sent/when)",
            entries1.single().let {
                it.who == e1.who && it.app == e1.app && it.pkg == e1.pkg &&
                    it.incoming == e1.incoming && it.sent == e1.sent && it.whenMs == e1.whenMs && it.stage == "sent"
            })
        val indexLines = NovaAutoReplyVault.indexLines(storeDir)
        check("G4 exactly one new vault index line for the entry",
            indexLines.size == 1 && indexLines.single().contains(NovaAutoReplyCore.indexLine(e1)))
        val tabLines = NovaAutoReplyCore.tabJournalLines(entries1)
        check("G5 tab journal view lists the same index line",
            tabLines.size == 1 && tabLines.single() == NovaAutoReplyCore.indexLine(e1))
        check("G6 index line is short (<= L0 cap) and names who/app",
            tabLines.single().length <= NovaCabinet.L0_CAP && tabLines.single().contains("Ada Lovelace") && tabLines.single().contains("ChatApp"))
        check("G7 vault lookup finds the entry by sender",
            NovaAutoReplyCore.lookup(entries1, "ada lovelace").size == 1)
        check("G8 vault lookup finds the entry by app",
            NovaAutoReplyCore.lookup(entries1, "chatapp").size == 1)
        // A second send, then completeness:
        val e2 = e1.copy(
            id = NovaAutoReplyVault.entryId(1_700_000_100_000L, "Ada Lovelace", "on my way"),
            sent = "on my way", incoming = "where are you?", whenMs = 1_700_000_100_000L
        )
        NovaAutoReplyVault.writeEntry(storeDir, e2)
        val entries2 = NovaAutoReplyVault.readEntries(storeDir)
        check("G9 journal completeness — both sent texts verbatim, in order",
            NovaAutoReplyCore.journalCovers(entries2, listOf("yep, see you at 7", "on my way")))
        check("G10 index now carries both lines", NovaAutoReplyVault.indexLines(storeDir).size == 2)
        // Vault-side deletion governs the tab:
        val dir = File(NovaMemoryVault.rootDir(storeDir), NovaAutoReplyVault.KIND)
        val files = dir.listFiles()?.toList() ?: emptyList()
        check("G11 two note files on disk", files.size == 2)
        val victim = files.first { it.readText(Charsets.UTF_8).contains("yep, see you at 7") }
        victim.delete()
        NovaMemoryVault.rebuildIndex(storeDir, org.json.JSONObject())
        val entries3 = NovaAutoReplyVault.readEntries(storeDir)
        check("G12 vault-side deletion removes the entry from the tab view on re-read",
            entries3.size == 1 && entries3.single().sent == "on my way")
        check("G13 the deleted entry's line is gone from the index too",
            NovaAutoReplyVault.indexLines(storeDir).none { it.contains("yep, see you at 7") })
        check("G14 no orphan: lookup by sender now finds only the surviving entry",
            NovaAutoReplyCore.lookup(entries3, "ada").single().sent == "on my way")

        // ---- H. body round-trip ----
        val multi = e1.copy(incoming = "line one\nline two?", sent = "ok\nsee you then")
        val parsed = NovaAutoReplyCore.entryFromBody(multi.id, NovaAutoReplyCore.entryBody(multi))
        check("H1 multi-line incoming/sent round-trip verbatim",
            parsed != null && parsed.incoming == multi.incoming && parsed.sent == multi.sent)

        println("AUTOREPLY FIXTURE: pass=$pass fail=$fail")
        if (fail > 0) kotlin.system.exitProcess(1)
    }
}
