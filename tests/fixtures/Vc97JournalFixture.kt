package com.nova.agent

import java.io.File

/**
 * Vc97JournalFixture — host proof for vc97 Items 1 + 5 (Lane W1):
 * NovaLog's in-app error journal and its collapsed summary, plus
 * the NovaErrorJournal read path.
 *
 * The journal is driven exactly as production drives it —
 * NovaLog.init(archiveHome) (the call NovaStore.init /
 * initForAccount make, pointing at <storeDir>/archive) followed
 * by NovaLog.w(where, throwable) — over real temp files, and the
 * read path is driven through NovaErrorJournal's dir-based seam
 * on the same store dirs. No Android Context anywhere: NovaLog
 * is pure Java and its system-log write is guarded, so the host
 * stub's Log is a safe no-op beside the journal assertions.
 *
 * Cases:
 *  0. UNINITIALISED: w() before any init never throws and
 *     journals nothing; the read path over a store with no
 *     journal reads empty / zero / "" — never an exception.
 *  1. COLLAPSE: repeated identical failures fold into ONE
 *     summary entry (count, firstSeen, lastSeen; sample = the
 *     first full line, never overwritten; newest = the latest
 *     line); digit-differing messages collapse (digits → #);
 *     a different exception class or a different where stays a
 *     distinct key; raw lines land in raw.log in the
 *     epoch/where/line tab shape; messages flatten to one line
 *     and cap at 300 chars.
 *  2. READ API: countFor / countToday (scoped + unscoped) /
 *     topFailures / summaryLine return the journal's truth.
 *  3. RAW ROLL: past 256 KB the raw segment rolls to
 *     raw-archive-<ts>.log (at most 2 kept); summary counts
 *     survive the roll and the first occurrence's sample
 *     survives with them.
 *  4. KEY CAP: the 301st+ distinct key evicts
 *     least-recently-seen keys into the single __folded__
 *     aggregate — the entry count holds at 300, the folded
 *     counts are preserved, and the grand total never drops.
 *  5. SOURCE GREPS: NovaStore's two NovaLog.init calls (init +
 *     initForAccount, at <storeDir>/archive) and NovaSelfHeal's
 *     journal line in its management-report composition.
 *
 * Usage: Vc97JournalFixture <tempdir> <srcdir>
 */
object Vc97JournalFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun journalDir(storeDir: File): File =
        File(File(storeDir, "archive"), "journal")

    private fun rawLines(storeDir: File): List<String> {
        val f = File(journalDir(storeDir), "raw.log")
        if (!f.isFile) return emptyList()
        val text = f.readText(Charsets.UTF_8)
        if (text.isEmpty()) return emptyList()
        return text.trimEnd('\n').split("\n")
    }

    private fun archives(storeDir: File): List<File> =
        journalDir(storeDir).listFiles { _, name ->
            name.startsWith("raw-archive-") && name.endsWith(".log")
        }?.toList() ?: emptyList()

    private fun entry(storeDir: File, where: String, cls: String): NovaErrorJournal.Entry? =
        NovaErrorJournal.summary(storeDir).firstOrNull { it.where == where && it.key.contains(cls) }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        val srcDir = File(args[1])

        // ---------- 0. uninitialised: never throws, journals nothing ----------
        // (First in main: NovaLog's journal dir is process-static
        // and this JVM has not init'd it yet — the exact pre-init
        // state every early caller runs in.)
        var preInitThrew = false
        try {
            NovaLog.w("pre-init", RuntimeException("early 42"))
        } catch (t: Throwable) {
            preInitThrew = true
        }
        check("uninitialised w() never throws", !preInitThrew)
        val nowhere = File(dir, "nowhere")
        check(
            "read path over a store with no journal reads empty / zero / blank line",
            NovaErrorJournal.summary(nowhere).isEmpty() &&
                NovaErrorJournal.countFor(nowhere, "net") == 0L &&
                NovaErrorJournal.countToday(nowhere) == 0L &&
                NovaErrorJournal.topFailures(nowhere, 3).isEmpty() &&
                NovaErrorJournal.summaryLine(nowhere) == ""
        )

        // ---------- 1. collapse: repeats, digits, distinct keys ----------
        val storeA = File(dir, "storeA")
        NovaLog.init(File(storeA, "archive"))
        NovaLog.w("net", RuntimeException("boom 123"))
        NovaLog.w("net", RuntimeException("boom 456"))
        NovaLog.w("net", RuntimeException("boom 789"))
        val raw1 = rawLines(storeA)
        check("raw lines land in raw.log (3 writes = 3 lines)", raw1.size == 3)
        val parts = if (raw1.isNotEmpty()) raw1[0].split("\t") else emptyList()
        check(
            "raw line shape is <epochMs>\\t<where>\\t<Class>: <msg>",
            parts.size == 3 && (parts[0].toLongOrNull() ?: 0L) > 0L &&
                parts[1] == "net" && parts[2] == "RuntimeException: boom 123"
        )
        val sumA1 = NovaErrorJournal.summary(storeA)
        check("digit-differing repeats collapse to ONE summary entry", sumA1.size == 1)
        val e1 = sumA1.firstOrNull()
        check(
            "collapsed entry: count 3, sample = first full line, newest = latest line",
            e1 != null && e1.count == 3L &&
                e1.sample == "RuntimeException: boom 123" &&
                e1.newest == "RuntimeException: boom 789"
        )
        check(
            "collapsed entry: key is where|class|digit-normalized message, firstSeen <= lastSeen, both stamped",
            e1 != null && e1.key == "net|RuntimeException|boom ###" &&
                e1.firstSeen > 0L && e1.lastSeen >= e1.firstSeen
        )
        NovaLog.w("net", IllegalStateException("boom 123"))
        NovaLog.w("db", RuntimeException("boom 123"))
        check(
            "distinct keys stay distinct (exception class differs; where differs)",
            NovaErrorJournal.summary(storeA).size == 3
        )

        // ---------- 2. read API truth ----------
        check(
            "countFor sums per where across classes",
            NovaErrorJournal.countFor(storeA, "net") == 4L &&
                NovaErrorJournal.countFor(storeA, "db") == 1L &&
                NovaErrorJournal.countFor(storeA, "absent") == 0L
        )
        check(
            "countToday: unscoped total and per-where scopes",
            NovaErrorJournal.countToday(storeA) == 5L &&
                NovaErrorJournal.countToday(storeA, "net") == 4L &&
                NovaErrorJournal.countToday(storeA, "db") == 1L
        )
        val top1 = NovaErrorJournal.topFailures(storeA, 1)
        check(
            "topFailures(1) is the most repeated failure (net RuntimeException ×3)",
            top1.size == 1 && top1[0].where == "net" && top1[0].count == 3L &&
                top1[0].key.contains("RuntimeException")
        )
        check(
            "topFailures(10) returns every distinct key",
            NovaErrorJournal.topFailures(storeA, 10).size == 3
        )
        val line = NovaErrorJournal.summaryLine(storeA)
        check(
            "summaryLine says the count today and the most repeated failure",
            line.contains("5 failures logged today") && line.contains("most repeated: net ×3")
        )
        NovaLog.w("net", RuntimeException("boom 999"))
        val e1b = entry(storeA, "net", "RuntimeException")
        check(
            "sample is never overwritten by a later occurrence; newest + count move",
            e1b != null && e1b.sample == "RuntimeException: boom 123" &&
                e1b.newest == "RuntimeException: boom 999" && e1b.count == 4L
        )
        NovaLog.w("flat", RuntimeException("line1\nline2\tend"))
        val rawFlat = rawLines(storeA)
        check(
            "a message with newline/tab flattens into exactly one raw line",
            rawFlat.size == 7 && rawFlat.last().split("\t").size == 3 &&
                rawFlat.last().contains("line1 line2 end")
        )
        NovaLog.w("long", RuntimeException("x".repeat(400)))
        val eLong = entry(storeA, "long", "RuntimeException")
        check(
            "message text caps at 300 chars in the journal line",
            eLong != null && eLong.newest.length == "RuntimeException: ".length + 300
        )

        // ---------- 3. raw roll at the cap ----------
        val storeB = File(dir, "storeB")
        NovaLog.init(File(storeB, "archive"))
        val rollMsg = "roll failure " + "x".repeat(160) + " 42"
        repeat(1400) { NovaLog.w("roll", RuntimeException(rollMsg)) }
        check(
            "raw.log rolled past 256 KB into raw-archive-<ts>.log segments (1..2 kept)",
            archives(storeB).size in 1..2
        )
        val eRoll1 = entry(storeB, "roll", "RuntimeException")
        check(
            "summary counts survive the roll (1400 occurrences, one key)",
            eRoll1 != null && eRoll1.count == 1400L &&
                NovaErrorJournal.summary(storeB).size == 1
        )
        check(
            "the first occurrence's sample survives the roll",
            eRoll1 != null && eRoll1.sample == "RuntimeException: $rollMsg"
        )
        check(
            "a fresh raw.log segment is live after the roll",
            File(journalDir(storeB), "raw.log").isFile
        )
        repeat(1400) { NovaLog.w("roll", RuntimeException(rollMsg)) }
        val eRoll2 = entry(storeB, "roll", "RuntimeException")
        check(
            "second roll: at most 2 archives kept, counts still whole (2800)",
            archives(storeB).size == 2 && eRoll2 != null && eRoll2.count == 2800L
        )

        // ---------- 4. summary key cap: eviction folds, totals preserved ----------
        val storeC = File(dir, "storeC")
        NovaLog.init(File(storeC, "archive"))
        for (i in 0 until 305) {
            NovaLog.w("cap$i", RuntimeException("unique failure"))
        }
        val sumC = NovaErrorJournal.summary(storeC)
        check("summary holds at the 300-key cap after 305 distinct keys", sumC.size == 300)
        val folded = sumC.firstOrNull { it.key == NovaErrorJournal.FOLDED_KEY }
        check(
            "evicted keys fold into the single __folded__ aggregate (6 folds for 305 keys at cap 300)",
            folded != null && folded.count == 6L
        )
        check(
            "no count is lost to eviction: all entries together still total 305",
            sumC.sumOf { it.count } == 305L
        )
        check(
            "the newest key is never its own eviction victim",
            NovaErrorJournal.countFor(storeC, "cap304") == 1L
        )
        check(
            "__folded__ never answers as a top failure",
            NovaErrorJournal.topFailures(storeC, 300).none { it.key == NovaErrorJournal.FOLDED_KEY } &&
                NovaErrorJournal.topFailures(storeC, 300).size == 299
        )

        // ---------- 5. init(null) is a safe no-op; the journal keeps working ----------
        var nullInitThrew = false
        try {
            NovaLog.init(null)
            NovaLog.w("postnull", RuntimeException("still safe 1"))
        } catch (t: Throwable) {
            nullInitThrew = true
        }
        check(
            "init(null) never throws and the live journal keeps appending",
            !nullInitThrew && NovaErrorJournal.countFor(storeC, "postnull") == 1L
        )

        // ---------- 6. source greps: the wiring of record ----------
        val storeText = File(srcDir, "com/nova/agent/NovaStore.kt").readText(Charsets.UTF_8)
        check(
            "NovaStore.init points NovaLog at <storeDir>/archive",
            storeText.contains("NovaLog.init(File(dir, \"archive\"))")
        )
        check(
            "NovaStore.initForAccount points NovaLog at the account store's archive",
            storeText.contains("NovaLog.init(File(it, \"archive\"))")
        )
        val healText = File(srcDir, "com/nova/agent/NovaSelfHeal.kt").readText(Charsets.UTF_8)
        check(
            "NovaSelfHeal's management report composes the journal line via NovaErrorJournal.summaryLine",
            healText.contains("NovaErrorJournal.summaryLine(partition)") &&
                healText.contains("Error journal: ")
        )
        val logText = File(srcDir, "com/nova/agent/NovaLog.java").readText(Charsets.UTF_8)
        check(
            "NovaLog keeps the system-log write beside the journal",
            logText.contains("android.util.Log.w(\"Nova\"")
        )

        println("VC97-JOURNAL: $checks checks, $failures failures")
        if (failures > 0) {
            println("VC97-JOURNAL: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC97-JOURNAL: ALL PASS")
    }
}
