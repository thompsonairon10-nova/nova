package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * SisterPanelFixture — Level 5 Lane F, the Sister panel +
 * speaker-mark piece (owner spec 2026-11-29 09:20–09:22
 * EST). Proves the conversation law against the REAL
 * vault seams (NovaBus.scanVault / writeVaultNote over
 * real files) and the REAL bus pairing state:
 *
 *  1. a message's note shape (write-once identity from
 *     its timestamp + speaker, frontmatter the bus reads);
 *  2. the thread read back through the vault: order,
 *     speakers, bodies byte-for-byte, frontmatter gone;
 *  3. filtering: only sister-folder notes with parseable
 *     names are messages — anything else never renders;
 *  4. append discipline (speaker fence, blank refusal,
 *     lands readable);
 *  5. surfacing: Sister's messages surface in thread
 *     order, Nova's never do, and the ledger makes each
 *     surface exactly once;
 *  6. live = the bus road open, through the real pair /
 *     switch state machine;
 *  7. SOURCE NEEDLES for the face law the JVM cannot
 *     run: the chat renderer's sister branch carries the
 *     one name tag and Nova's branch carries none; the
 *     panel opens/closes/scrolls as specced; the chat
 *     bar's tap closes it; the dot + chip read live.
 *
 * Verdict idiom matches the lane's other fixtures.
 */
object SisterPanelFixture {

    private var checks = 0
    private var failures = 0

    private fun check(name: String, ok: Boolean) {
        checks++
        if (ok) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        dir.mkdirs()
        val store = File(dir, "store")

        // ---------- 1. NOTE SHAPE ----------
        val n1 = NovaSister.noteFor(NovaSister.SPEAKER_SISTER, 1_700_000_000_000L, "First from Sister.")
        check(
            "1.1 a sister message's note identity is write-once from ts + speaker",
            n1.id == "sister-m-1700000000000-sister" && n1.relPath == "sister/m-1700000000000-sister.md"
        )
        check(
            "1.2 the note carries the frontmatter the bus reads (id + updated)",
            NovaMemoryVault.parseNote(n1.text)?.props?.get("id") == n1.id &&
                NovaMemoryVault.parseNote(n1.text)?.props?.containsKey("updated") == true
        )
        check(
            "1.3 the note path passes the bus's own path law",
            NovaBus.safeRelPath(n1.relPath)
        )

        // ---------- 2. THREAD THROUGH THE REAL VAULT ----------
        val mNova = NovaSister.noteFor(NovaSister.SPEAKER_NOVA, 1_700_000_100_000L, "Nova's reply — no tag anywhere.")
        val mSis2 = NovaSister.noteFor(NovaSister.SPEAKER_SISTER, 1_700_000_200_000L, "Second from Sister, with **markup** kept raw in the store.")
        check(
            "2.1 all three notes land through the bus's write seam",
            NovaBus.writeVaultNote(store, mSis2) && NovaBus.writeVaultNote(store, n1) && NovaBus.writeVaultNote(store, mNova)
        )
        val thread = NovaSister.thread(store)
        check(
            "2.2 the thread reads back in timestamp order regardless of write order",
            thread.map { it.ts } == listOf(1_700_000_000_000L, 1_700_000_100_000L, 1_700_000_200_000L)
        )
        check(
            "2.3 speakers read back true",
            thread.map { it.speaker } == listOf("sister", "nova", "sister")
        )
        check(
            "2.4 bodies come back byte-for-byte, frontmatter stripped",
            thread[0].text == "First from Sister." &&
                thread[1].text == "Nova's reply — no tag anywhere." &&
                thread[2].text == "Second from Sister, with **markup** kept raw in the store."
        )

        // ---------- 3. FILTERING ----------
        val stray = NovaBus.BusNote("keep-1", "keep.md", "---\nid: keep-1\nupdated: 2026-01-01T00:00:00Z\n---\nordinary memory")
        val badName = NovaBus.BusNote("sister-m-x", "sister/m-notats-nova.md", "---\nid: sister-m-x\n---\nnot a message")
        val badSpeaker = NovaBus.BusNote("sister-m-y", "sister/m-1700000300000-cat.md", "---\nid: sister-m-y\n---\nnot a message")
        val filtered = NovaSister.threadFromNotes(listOf(stray, badName, badSpeaker, n1))
        check(
            "3.1 only parseable sister-folder notes are messages",
            filtered.size == 1 && filtered[0].noteId == n1.id
        )
        val sameTs = NovaSister.threadFromNotes(
            listOf(
                NovaSister.noteFor(NovaSister.SPEAKER_SISTER, 5_000L, "b"),
                NovaSister.noteFor(NovaSister.SPEAKER_NOVA, 5_000L, "a")
            )
        )
        check(
            "3.2 same-millisecond messages order stably by note id",
            sameTs.map { it.speaker } == listOf("nova", "sister")
        )

        // ---------- 4. APPEND DISCIPLINE ----------
        val store4 = File(dir, "store4")
        check(
            "4.1 append refuses a speaker who is neither Nova nor Sister",
            !NovaSister.append(store4, "cat", "hello", 9_000L)
        )
        check(
            "4.2 append refuses a blank message",
            !NovaSister.append(store4, NovaSister.SPEAKER_NOVA, "   ", 9_000L)
        )
        check(
            "4.3 a lawful append lands and reads back in the thread",
            NovaSister.append(store4, NovaSister.SPEAKER_SISTER, "landed", 9_500L) &&
                NovaSister.thread(store4).map { it.text } == listOf("landed")
        )

        // ---------- 5. SURFACING ----------
        val surfaced = ArrayList<NovaSister.Msg>()
        val v0 = NovaSister.threadVersion
        val ledger1 = NovaSister.surface(store, emptySet()) { surfaced.add(it) }
        check(
            "5.1 surfacing hands over Sister's messages only, in thread order",
            surfaced.map { it.text } == listOf("First from Sister.", "Second from Sister, with **markup** kept raw in the store.")
        )
        check(
            "5.2 the ledger names exactly the surfaced notes",
            ledger1 == surfaced.map { it.noteId }.toSet()
        )
        val surfaced2 = ArrayList<NovaSister.Msg>()
        val ledger2 = NovaSister.surface(store, ledger1) { surfaced2.add(it) }
        check(
            "5.3 a second pass surfaces nothing twice",
            surfaced2.isEmpty() && ledger2 == ledger1
        )
        check(
            "5.4 the thread version moved only when something surfaced",
            NovaSister.threadVersion > v0
        )

        // ---------- 6. LIVE = THE ROAD OPEN ----------
        val busRoot = NovaBus.stateRoot(JSONObject())
        check("6.1 unpaired is not live", !NovaSister.isLive(busRoot))
        NovaBus.pair(busRoot, "http://192.0.2.10:8710/nova-bus", "482913", "Desk PC")
        check("6.2 paired with the switch still off is not live", !NovaSister.isLive(busRoot))
        NovaBus.setSwitch(busRoot, true)
        check("6.3 paired + switch on is live", NovaSister.isLive(busRoot))
        NovaBus.setSwitch(busRoot, false)
        check("6.4 switch off closes live again", !NovaSister.isLive(busRoot))

        // ---------- 7. SOURCE NEEDLES (the face law) ----------
        val act = src("NovaMainActivity.kt")
        val chat = src("NovaChat.kt")
        val sis = src("NovaSister.kt")
        val mvStart = act.indexOf("private fun messageView")
        val mvEnd = act.indexOf("private fun addStampRow", startIndex = if (mvStart >= 0) mvStart else 0)
        val mv = if (mvStart >= 0 && mvEnd > mvStart) act.substring(mvStart, mvEnd) else ""
        val sisBranch = mv.indexOf("kind == \"sister\"")
        val elseBranch = mv.indexOf("else ->", startIndex = if (sisBranch >= 0) sisBranch else 0)
        check(
            "7.1 the chat renderer has a sister branch, before Nova's own branch",
            mv.isNotEmpty() && sisBranch >= 0 && elseBranch > sisBranch
        )
        check(
            "7.2 the sister branch carries the one name tag",
            sisBranch >= 0 && mv.substring(sisBranch, if (elseBranch > sisBranch) elseBranch else mv.length)
                .contains("NovaSister.SISTER_NAME")
        )
        check(
            "7.3 Nova's own branch carries NO name tag (the mark law)",
            elseBranch >= 0 && !mv.substring(elseBranch).contains("SISTER_NAME")
        )
        check(
            "7.4 the one spelling of her name lives in NovaSister",
            sis.contains("const val SISTER_NAME = \"Sister\"")
        )
        check(
            "7.5 the panel's door: header icon at the top right, described as the Sister conversation",
            act.contains("sisterHost.contentDescription = \"Sister conversation\"") &&
                act.contains("rightZone.addView(sisterHost")
        )
        check(
            "7.6 the panel docks in the chat column above the chat bar",
            act.contains("cc.addView(sPanel")
        )
        check(
            "7.7 opening the panel puts the keyboard away and stands at the last message",
            act.contains("private fun openSisterPanel()") &&
                act.contains("hideSoftInputFromWindow") &&
                act.contains("scroll.fullScroll(View.FOCUS_DOWN)")
        )
        check(
            "7.8 the chat bar's tap is the keyboard's alone: focusComposer closes the panel",
            act.substring(act.indexOf("private fun focusComposer()"), act.indexOf("private fun openSisterPanel()"))
                .contains("closeSisterPanel()")
        )
        check(
            "7.9 a swipe down on the panel closes it",
            act.contains("ACTION_UP") && act.contains("sScroll.scrollY == 0") && act.contains("closeSisterPanel()")
        )
        check(
            "7.10 the green dot and the chip by the step pill read live in the chrome tick",
            act.contains("NovaSister.isLive(NovaBus.busRoot())") &&
                act.contains("sisterDot?.visibility") && act.contains("sisterChip?.visibility")
        )
        check(
            "7.11 the panel carries no tab, strip or handle of its own (no click door inside it)",
            !act.substring(act.indexOf("val sPanel = LinearLayout"), act.indexOf("cc.addView(sPanel"))
                .contains("setOnClickListener")
        )
        check(
            "7.12 a successful crossing surfaces her arrivals into the chat as kind sister",
            chat.contains("if (outcome.ok) surfaceSisterArrivals()") &&
                chat.contains("appendMessage(\"sister\", msg.text)")
        )

        println("SISTERPANEL SUMMARY: $checks checks, $failures failures")
        if (failures == 0) {
            println("SISTERPANEL FIXTURE: ALL PASS")
        } else {
            println("SISTERPANEL FIXTURE: $failures FAIL")
            kotlin.system.exitProcess(1)
        }
    }
}
