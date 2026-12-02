package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * SystemResetFixture — host proof for the system reset
 * button (owner's design, 2026-11-27): one button resets
 * the app to first-install state EXCEPT documents and
 * rules, which are fenced off BY CONSTRUCTION — the reset
 * door (NovaSystemReset) names only reset-list stores.
 *
 * Legs:
 *  (i)   a seeded reset-list store returns to first-install
 *        values after the reset runs (settings picks,
 *        voice/appearance picks, session + job state);
 *  (ii)  EVERY never-touch store stands byte-identical
 *        after the reset (each seeded with sentinel
 *        content, reset run, bytes compared) — store keys
 *        (laws, journal, memories, credentials, rule
 *        stores) and files (vault notes, laws notes,
 *        rollback saves, snapshots sidecars);
 *  (iii) the reset door's source never references a
 *        never-touch writer (source pin, comments
 *        stripped);
 *  (iv)  the rules/manner sub-keys INSIDE settings survive
 *        verbatim while every pick around them re-seeds;
 *  (v)   wiring: the Data controls page carries the armed
 *        two-tap reset button routing to the door; the
 *        door journals after the reset and confirms in
 *        chat through the standing doors.
 *
 * Usage: SystemResetFixture <tempdir> <treeRoot>
 */
object SystemResetFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else { failures++; println("FAIL $name") }
    }

    private fun stripComments(src: String): String {
        val out = StringBuilder()
        var i = 0
        var depth = 0
        var lineComment = false
        while (i < src.length) {
            val c = src[i]
            val n = if (i + 1 < src.length) src[i + 1] else ' '
            when {
                lineComment -> { if (c == '\n') { lineComment = false; out.append(c) }; i++ }
                depth > 0 -> {
                    if (c == '/' && n == '*') { depth++; i += 2 }
                    else if (c == '*' && n == '/') { depth--; i += 2 }
                    else i++
                }
                c == '/' && n == '/' -> { lineComment = true; i += 2 }
                c == '/' && n == '*' -> { depth = 1; i += 2 }
                else -> { out.append(c); i++ }
            }
        }
        return out.toString()
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(if (args.size >= 2) args[1] else args[0])
        val srcDir = File(root, "project/src/com/nova/agent")
        check("T0 src tree exists", srcDir.isDirectory)
        if (!srcDir.isDirectory) {
            println("SystemResetFixture: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        fun codeOf(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) stripComments(f.readText()) else ""
        }

        // ---------- (iii) the by-construction fence (source pin) ----------
        val door = codeOf("NovaSystemReset.kt")
        check("(iii) the reset door exists", door.isNotEmpty())
        val neverTouchWriters = listOf(
            "NovaLawsRegistry", "NovaMemoryVault", "NovaVaultNotes", "NovaVaultLibrary",
            "NovaCabinet", "NovaCredStore", "NovaAutoReply", "NovaAgentPerms",
            "NovaGate", "NovaBook", "NovaLearn", "NovaLearning"
        )
        for (w in neverTouchWriters) {
            check("(iii) the reset door never references $w", !door.contains(w))
        }
        check("(iii) the reset door never names the journal store keys",
            !door.contains("\"journal\"") && !door.contains("\"laws\"") &&
                !door.contains("\"memories\"") && !door.contains("\"credEntries\""))
        check("(iii) the reset door names only its reset file families",
            NovaSystemResetCore.RESET_FILE_DIRS == listOf("archive/tool-results"))

        // ---------- (v) wiring ----------
        val more = codeOf("NovaSettingsMore.kt")
        check("(v) Data controls carries the System reset button",
            more.contains("\"Reset the system\"") && more.contains("\"System reset\""))
        check("(v) the button is two-tap armed (arm, then Yes/Cancel)",
            more.contains("resetArmed = true") && more.contains("\"Yes, reset\"") && more.contains("\"Cancel\""))
        check("(v) the confirm routes to the reset door",
            more.contains("NovaSystemReset.runReset()"))
        check("(v) the door journals after the reset and confirms in chat",
            door.contains("NovaJournal.write(\"system\", \"reset\"") &&
                door.contains("NovaChat.surfaceNote(NovaSystemResetCore.CONFIRMATION_LINE)"))
        check("(v) the confirmation says documents and rules stand untouched",
            NovaSystemResetCore.CONFIRMATION_LINE.contains("documents and your rules stand untouched"))

        // ---------- behaviour: seed, reset, compare ----------
        val tmp = File(args[0], "systemreset").apply { mkdirs() }
        NovaStore.initForAccount(File(tmp, "acct"), "acct")
        val storeDir = NovaStore.currentFile()!!.parentFile!!
        val r = NovaStore.store()
        val s = NovaStore.settings()

        // Reset-list seeds (changed away from first-install).
        s.put("userName", "Sentinel Name"); s.put("theme", "light")
        s.put("voiceURI", "sentinel-voice"); s.put("provider", "sentinel-provider")
        s.put("chatAccent", "#123456")
        r.put("chats", JSONArray().put(JSONObject().put("id", "c1").put("title", "sentinel chat")))
        r.put("cronJobs", JSONArray().put(JSONObject().put("id", "j1")))
        r.put("composerDrafts", JSONObject().put("c1", "sentinel draft"))
        r.put("feedsCache", JSONObject().put("x", "sentinel"))
        r.put("activeChat", "c1")
        // Rules/manner sub-keys inside settings (never-touch).
        s.put("approvals", JSONObject().put("automation", "never").put("purchases", "ask"))
        s.put("autoReplyRules", JSONObject().put("masterOn", true).put("sentinel", "rules"))
        // MERGE LEG (screen-reset lane, 2026-11-27): the
        // owner's wall mechanics (Part 4) — a rules sub-key
        // of the same family, seeded with his sentinel text.
        s.put("wallMechanics", JSONObject().put("blocked-generic", "SENTINEL WALL MECHANICS"))
        s.put("selfDriveLive", true); s.put("showWorkLive", false)
        // Never-touch root keys, sentinel-seeded.
        val neverKeys = listOf("laws", "lawLog", "journal", "actions", "memories", "goals",
            "people", "reminders", "novaCalendar", "mdDocs", "bookCustomers",
            "agentPerms", "agentPermLog", "credEntries", "logins", "watchdogLog", "skills")
        for (k in neverKeys) r.put(k, JSONArray().put(JSONObject().put("sentinel", "keep-$k")))
        NovaStore.saveNow()
        val neverBefore = neverKeys.associateWith { r.get(it).toString() }
        val approvalsBefore = s.getJSONObject("approvals").toString()
        val autoReplyBefore = s.getJSONObject("autoReplyRules").toString()
        val wallBefore = s.getJSONObject("wallMechanics").toString()

        // Never-touch files, sentinel-seeded.
        fun seedFile(rel: String, body: String): File {
            val f = File(storeDir, rel); f.parentFile?.mkdirs(); f.writeText(body); return f
        }
        val neverFiles = listOf(
            seedFile("vault/memories/note1.md", "SENTINEL VAULT NOTE"),
            seedFile("vault/laws/law1.md", "SENTINEL LAW NOTE"),
            seedFile("vault/.nova/vault-state.json", "{\"version\":1,\"sentinel\":true}"),
            seedFile("snapshots/111.json", "{\"sentinel\":\"rollback save\"}"),
            seedFile("snapshot-pins.json", "[111]"),
            seedFile("archive/journal/summary.json", "{\"sentinel\":\"journal\"}")
        )
        val neverFileBytes = neverFiles.associateWith { it.readBytes().toList() }
        // Reset-list file family.
        seedFile("archive/tool-results/c1/result.txt", "SENTINEL SESSION FILE")

        // Run the reset core exactly as the door runs it.
        val resetNames = NovaSystemResetCore.resetRoot(r, NovaStore.settingsDefaults())
        val filesRemoved = NovaSystemResetCore.resetFiles(storeDir)
        NovaStore.saveNow()

        // ---------- (i) reset-list returns to first-install ----------
        val d = NovaStore.settingsDefaults()
        check("(i) settings picks return to first-install values",
            NovaStore.settings().optString("userName") == d.optString("userName") &&
                NovaStore.settings().optString("theme") == d.optString("theme") &&
                NovaStore.settings().optString("provider") == d.optString("provider") &&
                NovaStore.settings().optString("voiceURI") == d.optString("voiceURI") &&
                NovaStore.settings().optString("chatAccent") == d.optString("chatAccent"))
        check("(i) session state is gone and activeChat re-seeds to main",
            !r.has("chats") && r.optString("activeChat") == "main")
        check("(i) job state is gone", !r.has("cronJobs") && !r.has("jobCards"))
        check("(i) drafts and caches are gone", !r.has("composerDrafts") && !r.has("feedsCache"))
        check("(i) the reset reports the keys it reset",
            resetNames.contains("settings") && resetNames.contains("chats") && resetNames.contains("cronJobs"))
        check("(i) session tool-result files are cleared", filesRemoved == 1 &&
            !File(storeDir, "archive/tool-results").exists())

        // ---------- (iv) rules inside settings survive ----------
        check("(iv) the approvals matrix survives verbatim",
            NovaStore.settings().getJSONObject("approvals").toString() == approvalsBefore)
        check("(iv) the auto-reply rules survive verbatim",
            NovaStore.settings().getJSONObject("autoReplyRules").toString() == autoReplyBefore)
        check("(iv) the owner's wall mechanics survive verbatim (merge leg, Part 4)",
            NovaStore.settings().getJSONObject("wallMechanics").toString() == wallBefore)
        check("(iv) the manner switches survive",
            NovaStore.settings().optBoolean("selfDriveLive") == true &&
                NovaStore.settings().has("showWorkLive") && !NovaStore.settings().optBoolean("showWorkLive"))

        // ---------- (ii) never-touch stands byte-identical ----------
        for (k in neverKeys) {
            check("(ii) never-touch store key stands identical: $k",
                r.has(k) && r.get(k).toString() == neverBefore[k])
        }
        for ((f, bytes) in neverFileBytes) {
            check("(ii) never-touch file stands byte-identical: ${f.relativeTo(storeDir).path}",
                f.isFile && f.readBytes().toList() == bytes)
        }

        println("SystemResetFixture: " + if (failures == 0) "ALL PASS" else "$failures FAILURES")
        kotlin.system.exitProcess(if (failures == 0) 0 else 1)
    }
}
